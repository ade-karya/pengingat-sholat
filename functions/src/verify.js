/**
 * Logika murni verifikasi laporan & tanda terima (tanpa Firebase).
 *
 * Format kanonik laporan dan receipt HARUS sama persis dengan aplikasi
 * Android (SignedReportCodec / ReceiptCodec) — tes unit di kedua sisi
 * mengunci literal yang sama. Fungsi di sini hanya memakai crypto
 * bawaan Node, sehingga bisa diuji dengan `npm test` tanpa emulator.
 */
const crypto = require("crypto");

const REPORT_BEGIN = "-----BEGIN SHOLATKU REPORT-----";
const REPORT_END = "-----END SHOLATKU REPORT-----";
const RECEIPT_BEGIN = "-----BEGIN SHOLATKU RECEIPT-----";
const RECEIPT_END = "-----END SHOLATKU RECEIPT-----";

function sha256Hex(data) {
  const buf = Buffer.isBuffer(data) ? data : Buffer.from(String(data), "utf8");
  return crypto.createHash("sha256").update(buf).digest("hex");
}

/** data: string kanonik. key: KeyObject privat EC. Mengembalikan base64 DER ECDSA. */
function signBase64(data, privateKey) {
  return crypto.sign("sha256", Buffer.from(data, "utf8"), privateKey).toString("base64");
}

function verifyBase64(data, signatureB64, publicKey) {
  try {
    return crypto.verify(
      "sha256",
      Buffer.from(data, "utf8"),
      publicKey,
      Buffer.from(signatureB64, "base64"),
    );
  } catch (_) {
    return false;
  }
}

function publicKeyFromB64(pubB64) {
  return crypto.createPublicKey({
    key: Buffer.from(pubB64, "base64"),
    format: "der",
    type: "spki",
  });
}

function thumbprint(pubB64) {
  return sha256Hex(Buffer.from(pubB64, "base64")).slice(0, 16);
}

/** Urutan field ini dikunci oleh tes di aplikasi — jangan diubah. */
function canonicalReport(r) {
  return [
    "v1",
    String(r.generatedAt),
    r.start,
    r.end,
    String(r.total),
    String(r.verifiedMosque),
    String(r.recorded),
    String(r.witnessed),
    String(r.qadha),
    String(r.clockSuspect),
    String(r.legacy),
    String(r.amalan),
    String(r.xp),
    String(r.streakNow),
    String(r.bestStreak),
    String(r.journalSize),
    r.journalHead,
    r.journalVerified ? "1" : "0",
  ].join("|");
}

function requireFields(json) {
  const stringFields = ["start", "end", "journalHead", "sig", "pub"];
  for (const f of stringFields) {
    if (typeof json[f] !== "string" || json[f].trim() === "") {
      throw new Error(`kolom ${f} kosong`);
    }
  }
  const numberFields = [
    "generatedAt", "total", "verifiedMosque", "recorded", "witnessed",
    "qadha", "clockSuspect", "legacy", "amalan", "xp", "streakNow",
    "bestStreak", "journalSize",
  ];
  for (const f of numberFields) {
    if (!Number.isFinite(Number(json[f]))) {
      throw new Error(`kolom ${f} bukan angka`);
    }
  }
  return {
    generatedAt: Number(json.generatedAt),
    start: json.start,
    end: json.end,
    total: Number(json.total),
    verifiedMosque: Number(json.verifiedMosque),
    recorded: Number(json.recorded),
    witnessed: Number(json.witnessed),
    qadha: Number(json.qadha),
    clockSuspect: Number(json.clockSuspect),
    legacy: Number(json.legacy),
    amalan: Number(json.amalan),
    xp: Number(json.xp),
    streakNow: Number(json.streakNow),
    bestStreak: Number(json.bestStreak),
    journalSize: Number(json.journalSize),
    journalHead: json.journalHead,
    journalVerified: Number(json.journalVerified) === 1,
    sig: json.sig,
    pub: json.pub,
  };
}

/** Parse blok laporan (marker boleh dikelilingi teks lain). Melempar Error bila format salah. */
function parseReport(text) {
  if (typeof text !== "string" || text.trim() === "") {
    throw new Error("body kosong");
  }
  let body = text;
  const begin = body.indexOf(REPORT_BEGIN);
  const end = body.indexOf(REPORT_END);
  if (begin >= 0 && end > begin) {
    body = body.slice(begin + REPORT_BEGIN.length, end);
  }
  let json;
  try {
    json = JSON.parse(body.trim());
  } catch (_) {
    throw new Error("bukan JSON laporan yang dikenali");
  }
  if (json.v !== 1) {
    throw new Error("bukan laporan v1");
  }
  return requireFields(json);
}

function verifyReportSignature(report) {
  try {
    const pub = publicKeyFromB64(report.pub);
    return verifyBase64(canonicalReport(report), report.sig, pub);
  } catch (_) {
    return false;
  }
}

/** Urutan field ini dikunci oleh tes di aplikasi — jangan diubah. */
function canonicalReceipt(r) {
  return [
    "v1",
    r.thumbprint,
    r.journalHead,
    r.start,
    r.end,
    String(r.receivedAt),
    String(r.seq),
  ].join("|");
}

/** draft: {thumbprint, journalHead, start, end, receivedAt, seq, serverPublicKeyB64} */
function signReceipt(draft, privateKey) {
  const signature = signBase64(canonicalReceipt(draft), privateKey);
  return { ...draft, signature };
}

function encodeReceipt(r) {
  const json = {
    v: 1,
    thumb: r.thumbprint,
    head: r.journalHead,
    start: r.start,
    end: r.end,
    receivedAt: r.receivedAt,
    seq: r.seq,
    sig: r.signature,
    pub: r.serverPublicKeyB64,
  };
  return `${RECEIPT_BEGIN}\n${JSON.stringify(json)}\n${RECEIPT_END}`;
}

module.exports = {
  REPORT_BEGIN,
  REPORT_END,
  RECEIPT_BEGIN,
  RECEIPT_END,
  sha256Hex,
  signBase64,
  verifyBase64,
  publicKeyFromB64,
  thumbprint,
  canonicalReport,
  parseReport,
  verifyReportSignature,
  canonicalReceipt,
  signReceipt,
  encodeReceipt,
};
