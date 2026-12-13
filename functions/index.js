/**
 * Cloud Functions **Gen1** server verifikasi laporan Pengingat Sholat —
 * sengaja Gen1 agar tetap bisa di paket **Spark (gratis)**: Gen2 dan
 * Secret Manager mewajibkan Blaze. Kunci privat server disimpan sebagai
 * functions config (`server.key`, diset dengan
 * `firebase functions:config:set server.key="$(cat kunci.txt)"` sebelum deploy).
 *
 * Endpoint (melalui Firebase Hosting rewrite /v1/**):
 *   GET  /v1/pubkey                  -> kunci publik server (base64 X.509 SPKI)
 *   POST /v1/reports (body laporan)  -> 200 tanda terima bertanda tangan server di
 *                                       Firestore (koleksi receipts, rantai di meta/receiptChain),
 *                                       400 format salah, 422 tanda tangan tidak sah,
 *                                       429 kuota harian kunci ini habis, 500 kunci belum diset
 *   GET  /v1/status?thumb=&head=     -> tanda terima terakhir yang cocok, atau 404
 *
 * Batasan free-tier yang dijaga di kode ini: body maks 64 KiB, maks
 * MAX_REPORTS_PER_KEY_PER_DAY laporan per sidik jari kunci per hari
 * (UTC) agar satu kunci tidak menghabiskan kuota tulis Firestore harian.
 * Deploy: firebase deploy --only functions,hosting,firestore:rules
 */
const functions = require("firebase-functions");
const admin = require("firebase-admin");
const crypto = require("crypto");
const verify = require("./src/verify");

admin.initializeApp();
const db = admin.firestore();

/** Batas anti-abuse per kunci penanda tangan per hari UTC (kuota tulis gratis ~20 rb/hari). */
const MAX_REPORTS_PER_KEY_PER_DAY = 500;
const MAX_BODY_BYTES = 64 * 1024;

function loadServerPrivateKey() {
  const b64 = functions.config().server && functions.config().server.key;
  if (!b64) return null;
  try {
    return crypto.createPrivateKey({
      key: Buffer.from(String(b64).trim(), "base64"),
      format: "der",
      type: "pkcs8",
    });
  } catch (_) {
    return null;
  }
}

function serverPublicKeyB64(privateKey) {
  return crypto
    .createPublicKey(privateKey)
    .export({ format: "der", type: "spki" })
    .toString("base64");
}

function routeOf(req) {
  const path = req.path || "/";
  const idx = path.lastIndexOf("/v1/");
  return idx >= 0 ? path.slice(idx) : path;
}

function readBody(req) {
  if (req.rawBody && req.rawBody.length > 0) {
    return req.rawBody.toString("utf8");
  }
  if (typeof req.body === "string") return req.body;
  if (req.body && typeof req.body === "object") return JSON.stringify(req.body);
  return "";
}

function send(res, code, text) {
  res.status(code).type("text/plain; charset=utf-8").send(text);
}

function startOfUtcDayMs(nowMs) {
  const d = new Date(nowMs);
  return Date.UTC(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate());
}

/** Hitung receipt kunci ini hari ini (UTC); biaya baca kecil karena dibatasi limit+1. */
async function countToday(thumbprint, nowMs) {
  const snap = await db
    .collection("receipts")
    .where("thumbprint", "==", thumbprint)
    .where("receivedAtMs", ">=", startOfUtcDayMs(nowMs))
    .limit(MAX_REPORTS_PER_KEY_PER_DAY + 1)
    .get();
  return snap.size;
}

/**
 * Catat tanda terima pada log berantai Firestore secara transaksional:
 * seq naik monoton, chainHash = SHA256(prevHash | core).
 */
async function appendReceipt(report, privateKey, publicKeyB64, reportSha256) {
  const metaRef = db.doc("meta/receiptChain");
  return db.runTransaction(async (tx) => {
    const metaSnap = await tx.get(metaRef);
    const meta = metaSnap.exists ? metaSnap.data() : {};
    const seq = (Number.isFinite(meta.seq) ? meta.seq : 0) + 1;
    const prevHash = typeof meta.lastHash === "string" ? meta.lastHash : "0".repeat(64);
    const receivedAt = Date.now();
    const thumb = verify.thumbprint(report.pub);
    const draft = {
      thumbprint: thumb,
      journalHead: report.journalHead,
      start: report.start,
      end: report.end,
      receivedAt,
      seq,
      serverPublicKeyB64: publicKeyB64,
    };
    const signed = verify.signReceipt(draft, privateKey);
    const core = [
      seq,
      receivedAt,
      thumb,
      report.journalHead,
      report.start,
      report.end,
      reportSha256,
      signed.signature,
    ].join("|");
    const chainHash = verify.sha256Hex(`${prevHash}|${core}`);
    tx.set(db.doc(`receipts/${seq}`), {
      seq,
      receivedAtMs: receivedAt,
      thumbprint: thumb,
      journalHead: report.journalHead,
      startDayKey: report.start,
      endDayKey: report.end,
      reportSha256,
      receiptSignature: signed.signature,
      chainHash,
    });
    tx.set(metaRef, { seq, lastHash: chainHash, updatedAt: receivedAt }, { merge: true });
    return signed;
  });
}

exports.verifyApi = functions.https.onRequest(async (req, res) => {
  const route = routeOf(req);

  if (route === "/v1/pubkey") {
    if (req.method !== "GET") return send(res, 405, "method not allowed");
    const key = loadServerPrivateKey();
    if (!key) return send(res, 500, "kunci server belum dikonfigurasi");
    return send(res, 200, serverPublicKeyB64(key));
  }

  if (route === "/v1/reports") {
    if (req.method !== "POST") return send(res, 405, "method not allowed");
    const key = loadServerPrivateKey();
    if (!key) return send(res, 500, "kunci server belum dikonfigurasi");
    const text = readBody(req);
    if (Buffer.byteLength(text, "utf8") > MAX_BODY_BYTES) {
      return send(res, 413, "body too large");
    }
    let report;
    try {
      report = verify.parseReport(text);
    } catch (e) {
      return send(res, 400, `format laporan tidak dikenali: ${e.message}`);
    }
    if (!verify.verifyReportSignature(report)) {
      return send(res, 422, "tanda tangan laporan tidak sah");
    }
    try {
      const now = Date.now();
      const thumb = verify.thumbprint(report.pub);
      if ((await countToday(thumb, now)) >= MAX_REPORTS_PER_KEY_PER_DAY) {
        return send(
          res,
          429,
          "kuota laporan gratis harian untuk kunci ini habis; coba lagi besok (UTC)",
        );
      }
      const reportSha256 = verify.sha256Hex(text.trim());
      const signed = await appendReceipt(
        report,
        key,
        serverPublicKeyB64(key),
        reportSha256,
      );
      return send(res, 200, verify.encodeReceipt(signed));
    } catch (e) {
      console.error("appendReceipt gagal", e);
      return send(res, 500, "gagal mencatat tanda terima");
    }
  }

  if (route === "/v1/status") {
    if (req.method !== "GET") return send(res, 405, "method not allowed");
    const key = loadServerPrivateKey();
    if (!key) return send(res, 500, "kunci server belum dikonfigurasi");
    const thumb = String(req.query.thumb || "");
    const head = String(req.query.head || "");
    try {
      const snap = await db
        .collection("receipts")
        .where("thumbprint", "==", thumb)
        .orderBy("seq", "desc")
        .limit(20)
        .get();
      const doc = snap.docs.map((d) => d.data()).find((r) => r.journalHead === head);
      if (!doc) {
        return send(res, 404, "tidak ada tanda terima untuk thumb/head tersebut");
      }
      const receipt = {
        thumbprint: doc.thumbprint,
        journalHead: doc.journalHead,
        start: doc.startDayKey,
        end: doc.endDayKey,
        receivedAt: doc.receivedAtMs,
        seq: doc.seq,
        signature: doc.receiptSignature,
        serverPublicKeyB64: serverPublicKeyB64(key),
      };
      return send(res, 200, verify.encodeReceipt(receipt));
    } catch (e) {
      console.error("status gagal", e);
      return send(res, 500, "gagal membaca status");
    }
  }

  return send(res, 404, "endpoint tidak ditemukan");
});
