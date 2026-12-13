/**
 * Uji ujung-ke-ujung melawan Firebase Emulator Suite (hosting :5000):
 * pubkey -> POST fixture laporan Kotlin -> receipt -> status -> tamper 422.
 * Jalankan lewat: firebase emulators:exec --only functions,firestore,hosting \
 *   --project demo-pengingat-sholat "node test/emulator-check.js"
 * Memerlukan functions/.runtimeconfig.json berisi server.key (lihat README) dan fixture di
 * ../app/build/server-fixture-report.txt (dibuat tes unit aplikasi).
 */
const fs = require("fs");
const path = require("path");

const BASE = process.env.VERIFY_BASE_URL || "http://127.0.0.1:5000";

async function main() {
  const fixturePath = path.join(__dirname, "..", "..", "app", "build", "server-fixture-report.txt");
  const fixture = fs.readFileSync(fixturePath, "utf8");
  console.log("fixture:", fixturePath);

  const pubRes = await fetch(`${BASE}/v1/pubkey`);
  const pub = (await pubRes.text()).trim();
  console.log("pubkey HTTP", pubRes.status, pub.slice(0, 40) + "...");
  if (pubRes.status !== 200 || pub.length < 40) throw new Error("pubkey gagal");

  const postRes = await fetch(`${BASE}/v1/reports`, {
    method: "POST",
    headers: { "content-type": "text/plain; charset=utf-8" },
    body: fixture,
  });
  const receiptText = await postRes.text();
  console.log("POST reports HTTP", postRes.status);
  console.log(receiptText);
  if (postRes.status !== 200) throw new Error("POST fixture ditolak");

  const thumb = /"thumb":"([^"]+)"/.exec(receiptText)[1];
  const head = /"head":"([^"]+)"/.exec(receiptText)[1];
  const statusRes = await fetch(
    `${BASE}/v1/status?thumb=${encodeURIComponent(thumb)}&head=${encodeURIComponent(head)}`,
  );
  console.log("status HTTP", statusRes.status);
  if (statusRes.status !== 200) throw new Error("status lookup gagal");

  const tampered = fixture.replace('"total":20', '"total":99');
  const tamperRes = await fetch(`${BASE}/v1/reports`, {
    method: "POST",
    headers: { "content-type": "text/plain; charset=utf-8" },
    body: tampered,
  });
  console.log("tampered HTTP", tamperRes.status, (await tamperRes.text()).trim());
  if (tamperRes.status !== 422) throw new Error("laporan diubah harus 422");

  console.log("EMULATOR-CHECK PASS");
}

main().catch((e) => {
  console.error("EMULATOR-CHECK FAIL", e);
  process.exit(1);
});
