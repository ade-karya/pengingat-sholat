/**
 * Buat pasangan kunci EC P-256 server dan cetak nilai rahasianya.
 * (Paket Spark/gratis memakai functions:config — Secret Manager wajib Blaze.)
 *
 *   npm run genkey > /tmp/server-key.txt   (jangan commit file itu!)
 *   firebase functions:config:set server.key="$(cat /tmp/server-key.txt)"
 *
 * Untuk emulator lokal, file yang sama dibaca dari functions/.runtimeconfig.json:
 *   {"server":{"key":"<base64>"}}   (file itu di-.gitignore)
 */
const crypto = require("crypto");

const { privateKey, publicKey } = crypto.generateKeyPairSync("ec", {
  namedCurve: "P-256",
});
const privateB64 = privateKey
  .export({ format: "der", type: "pkcs8" })
  .toString("base64");
const publicB64 = publicKey
  .export({ format: "der", type: "spki" })
  .toString("base64");

console.error("Kunci publik server (base64 SPKI, boleh dibagikan):");
console.error(publicB64);
console.error("");
console.error("Nilai server.key berikut adalah RAHASIA — hanya ini yang disimpan sebagai");
console.error("functions config server.key. Salin tepat satu baris base64 di bawah:");
console.log(privateB64);
