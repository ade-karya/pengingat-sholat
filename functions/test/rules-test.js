/**
 * Uji firestore.rules gabungan (riau-education + ledger Pengingat Sholat)
 * di Firestore emulator: `npm run test:rules` dijalankan lewat
 * `firebase emulators:exec --only firestore "npm --prefix functions run test:rules"`.
 */
const assert = require("assert");
const crypto = require("crypto");
const fs = require("fs");
const path = require("path");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");
const {
  getFirestore,
  doc,
  setDoc,
  updateDoc,
  deleteDoc,
  getDoc,
  writeBatch,
  serverTimestamp,
} = require("firebase/firestore");

const GENESIS = "0".repeat(64);

function sha256Hex(s) {
  return crypto.createHash("sha256").update(s, "utf8").digest("hex");
}
function core(f) {
  return [
    f.seq, f.receivedAtMs, f.thumbprint, f.journalHead,
    f.startDayKey, f.endDayKey, f.reportSha256, f.prevHash,
  ].join("|");
}
function chainHash(f) {
  return sha256Hex(`${f.prevHash}|${core(f)}`);
}
function receipt(seq, prevHash) {
  const f = {
    seq,
    receivedAtMs: 1800000000000 + seq * 1000,
    thumbprint: "abcd1234ef567890",
    journalHead: "a".repeat(64),
    startDayKey: "2026-12-07",
    endDayKey: "2026-12-13",
    reportSha256: "b".repeat(64),
    prevHash,
  };
  return { ...f, chainHash: chainHash(f) };
}

async function main() {
  const rulesPath = path.join(__dirname, "..", "..", "firestore.rules");
  const testEnv = await initializeTestEnvironment({
    projectId: "demo-riau",
    firestore: {
      rules: fs.readFileSync(rulesPath, "utf8"),
      host: "127.0.0.1",
      port: 8080,
    },
  });

  // Tanpa autentikasi (jalur aplikasi Fase 4): ledger tetap bisa ditulis
  // secara struktural, tetapi tidak bisa diubah/dicabang sesuka hati.
  const anon = testEnv.unauthenticatedContext();
  const db = anon.firestore();

  const r1 = receipt(1, GENESIS);
  const batch1 = writeBatch(db);
  batch1.set(doc(db, "receipts", "1"), { ...r1, serverAt: serverTimestamp(), reportText: "x".repeat(700) });
  batch1.set(doc(db, "meta", "receiptChain"), {
    seq: 1, lastHash: r1.chainHash, updatedAt: serverTimestamp(),
  });
  await assertSucceeds(batch1.commit());
  console.log("ok: receipt #1 + meta (bootstrap) diterima");

  const r2 = receipt(2, r1.chainHash);
  const batch2 = writeBatch(db);
  batch2.set(doc(db, "receipts", "2"), { ...r2, serverAt: serverTimestamp(), reportText: "y".repeat(700) });
  batch2.set(doc(db, "meta", "receiptChain"), {
    seq: 2, lastHash: r2.chainHash, updatedAt: serverTimestamp(),
  });
  await assertSucceeds(batch2.commit());
  console.log("ok: receipt #2 menyambung rantai diterima");

  // Imutabilitas: update & delete ditolak.
  await assertFails(updateDoc(doc(db, "receipts", "1"), { chainHash: "c".repeat(64) }));
  console.log("ok: update receipt ditolak");
  await assertFails(deleteDoc(doc(db, "receipts", "1")));
  console.log("ok: delete receipt ditolak");

  // prevHash salah untuk seq berikutnya ditolak.
  const wrongPrev = receipt(3, "d".repeat(64));
  await assertFails(setDoc(doc(db, "receipts", "3"), {
    ...wrongPrev, serverAt: serverTimestamp(), reportText: "z".repeat(700),
  }));
  console.log("ok: prevHash putus ditolak");

  // Meta tidak boleh lompat seq.
  await assertFails(updateDoc(doc(db, "meta", "receiptChain"), {
    seq: 99, lastHash: "e".repeat(64), updatedAt: serverTimestamp(),
  }));
  console.log("ok: meta lompat seq ditolak");

  // Aturan existing Riau Education tetap: tanpa auth dilarang, dengan auth boleh.
  await assertFails(getDoc(doc(db, "users", "someone", "backups", "b1")));
  console.log("ok: users/backups tanpa auth tetap ditolak");
  const authCtx = testEnv.authenticatedContext("user-1");
  const authDb = authCtx.firestore();
  await assertSucceeds(setDoc(doc(authDb, "users", "user-1", "backups", "b1"), { v: 1 }));
  console.log("ok: users/backups dengan auth tetap diterima");

  await testEnv.cleanup();
  console.log("RULES-TEST PASS");
}

main().catch((e) => {
  console.error("RULES-TEST FAIL", e);
  process.exit(1);
});
