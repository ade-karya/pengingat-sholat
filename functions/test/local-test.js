/**
 * Tes lokal logika verifikasi (tanpa Firebase/emulator): `npm test`.
 * Mengunci format kanonik yang sama dengan aplikasi Android dan
 * server referensi lama (literal "a" x64 pada tes aplikasi).
 */
const assert = require("assert");
const crypto = require("crypto");
const verify = require("../src/verify");

const draft = {
  generatedAt: 1800000000000,
  start: "2026-12-07",
  end: "2026-12-13",
  total: 20,
  verifiedMosque: 6,
  recorded: 10,
  witnessed: 2,
  qadha: 1,
  clockSuspect: 1,
  legacy: 0,
  amalan: 14,
  xp: 260,
  streakNow: 5,
  bestStreak: 12,
  journalSize: 42,
  journalHead: "a".repeat(64),
  journalVerified: true,
};

const expectedCanonical =
  "v1|1800000000000|2026-12-07|2026-12-13|20|6|10|2|1|1|0|14|260|5|12|42|" +
  "a".repeat(64) +
  "|1";
assert.strictEqual(verify.canonicalReport(draft), expectedCanonical);
console.log("ok: canonical laporan cocok dengan aplikasi");

function makeKeyPair() {
  return crypto.generateKeyPairSync("ec", { namedCurve: "P-256" });
}

const client = makeKeyPair();
const pubB64 = client.publicKey.export({ format: "der", type: "spki" }).toString("base64");
const report = {
  ...draft,
  sig: verify.signBase64(verify.canonicalReport(draft), client.privateKey),
  pub: pubB64,
};
assert.strictEqual(verify.verifyReportSignature(report), true);
console.log("ok: tanda tangan laporan terverifikasi");

assert.strictEqual(
  verify.verifyReportSignature({ ...report, total: 35 }),
  false,
);
console.log("ok: laporan diubah ditolak");

// Parse dari teks blok seperti yang dikirim aplikasi.
const text = [
  verify.REPORT_BEGIN,
  JSON.stringify({ v: 1, ...report }),
  verify.REPORT_END,
].join("\n");
const parsed = verify.parseReport(text);
assert.strictEqual(verify.verifyReportSignature(parsed), true);
console.log("ok: parse blok laporan utuh");

assert.throws(() => verify.parseReport("bukan laporan"), /dikenali|v1/);
assert.throws(() => verify.parseReport(JSON.stringify({ v: 2 })), /v1/);
console.log("ok: format salah ditolak");

// Receipt: tanda tangan server atas draft, verifikasi dengan kunci publik server.
const server = makeKeyPair();
const serverPubB64 = server.publicKey
  .export({ format: "der", type: "spki" })
  .toString("base64");
const receipt = verify.signReceipt(
  {
    thumbprint: verify.thumbprint(report.pub),
    journalHead: report.journalHead,
    start: report.start,
    end: report.end,
    receivedAt: 1800000100000,
    seq: 7,
    serverPublicKeyB64: serverPubB64,
  },
  server.privateKey,
);
const serverPubKey = verify.publicKeyFromB64(serverPubB64);
assert.strictEqual(
  verify.verifyBase64(verify.canonicalReceipt(receipt), receipt.signature, serverPubKey),
  true,
);
assert.strictEqual(
  verify.verifyBase64(
    verify.canonicalReceipt({ ...receipt, seq: 8 }),
    receipt.signature,
    serverPubKey,
  ),
  false,
);
console.log("ok: tanda tangan receipt terverifikasi & tahan ubah");

assert.strictEqual(typeof verify.encodeReceipt(receipt), "string");
assert.ok(verify.encodeReceipt(receipt).includes(verify.RECEIPT_BEGIN));
console.log("ok: encode receipt");

console.log("LOCAL-TEST PASS");
