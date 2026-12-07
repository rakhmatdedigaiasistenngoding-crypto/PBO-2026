/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
 * Bahasa       : JavaScript (Node.js v24 ES Module, Prosedural)
 * Target UI    : React (Web) / React Native (Mobile) / Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c11:
 * Program ini merupakan kelanjutan dari Versi 1b1 (Array 2-Dimensi Homogen).
 * Pada Versi 1b1, kita sudah menyusun data inventaris ke dalam dua matriks
 * terpisah: matriks teks (barangString) dan matriks angka (barangInt).
 * Pada Versi 1c11 ini, kasir mulai bisa mencari produk berdasarkan Kode SKU
 * (Stock Keeping Unit) 4 karakter menggunakan percabangan:
 *   if - else if - else
 *
 * MENGAPA PERCABANGAN DI VERSI INI BERSIFAT "KAKU" (STRICT CASE-SENSITIVE)?
 * Komputer membandingkan teks huruf demi huruf berdasarkan nilai kode ASCII/UTF-16:
 *   - Huruf kapital 'B' bernilai desimal 66
 *   - Huruf kecil   'b' bernilai desimal 98
 * Karena 66 != 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
 * manusia. Konsep strict equality ini sengaja didemonstrasikan sebelum
 * mahasiswa mempelajari normalisasi huruf otomatis di Versi 1c12.
 *
 * BATASAN PEDAGOGI VERSI 1c11:
 * 1. BELUM menggunakan perulangan (for / while / do-while).
 * 2. BELUM menggunakan fungsi konversi huruf besar/kecil otomatis.
 * 3. BELUM menggunakan Class / Object (PBO murni baru dimulai di Versi 3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja hanya menyediakan 3 data barang master (B001, B002,
 * B003) dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka
 * (Harga). Atribut satuan (serta atribut pengembangan seperti ukuran & stok)
 * sengaja dihilangkan agar mahasiswa melengkapinya sesuai instruksi soal.
 *
 * STANDAR PENAMAAN INTERNASIONAL JAVASCRIPT (NAMING CONVENTIONS - ATURAN 4.3):
 * Mengacu pada Airbnb JavaScript & MDN Style Guide:
 * - camelCase        : digunakan untuk variabel, parameter, dan nama fungsi
 *                      (contoh: kodeUjiGagal, tampilkanHeader, main()).
 * - UPPER_SNAKE_CASE : digunakan untuk konstanta konfigurasi statis tingkat modul
 *                      (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 * - PascalCase       : disiapkan untuk nama Class saat memasuki materi PBO murni.
 *
 * CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Sesuai Aturan 4.3, konstanta modul di JS lazim memakai UPPER_SNAKE_CASE.
 * Namun demi konsistensi template watermark identitas lintas 9 bahasa
 * (Aturan 12), lima konstanta identitas (namaPengembang, namaMahasiswa,
 * npmMahasiswa, kelasMahasiswa, versiProgram) memakai gaya camelCase agar
 * seragam dengan panduan tugas mahasiswa di semua varian bahasa.
 *
 * KOMPARASI BASELINE C++ (ATURAN 13):
 * 1. Fungsi Output: `console.log()` di JavaScript adalah padanan dari
 *    `std::cout << ... << std::endl;` di C++ karena otomatis mencetak baris baru.
 * 2. Tipe Data Dinamis: Berbeda dengan C++ yang mewajibkan deklarasi tipe
 *    seperti `const std::string` atau `const int`, JavaScript bertipe dinamis
 *    sehingga cukup memakai `const` atau `let` tanpa menuliskan tipe datanya.
 * 3. Perbandingan String: Operator `===` (strict equality) di JavaScript
 *    membandingkan tipe dan isi karakter secara langsung, sepadan dengan `==`
 *    pada `std::string` di C++.
 * ============================================================================
 */

// ============================================================================
// KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
// ============================================================================
const JUMLAH_BARANG = 3; // Contoh dosen dibatasi 3 produk awal (Missing Code)
const KOLOM_TEKS = 4;    // Kolom: 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa satuan)
const KOLOM_ANGKA = 1;   // Kolom: 0=Harga

// Konstanta template identitas resmi (Aturan 12) - tampil di Header & Footer
const namaPengembang = "Rakhmat Dedi G";
const namaMahasiswa = "Budi Santoso";
const npmMahasiswa = "22081010099";
const kelasMahasiswa = "IF-26-PBO";
const versiProgram = "Versi 1c11";

// ============================================================================
// SUBPROGRAM PROSEDURAL (TANPA CLASS OOP)
// ============================================================================

/**
 * Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
 * Di paradigma prosedural, fungsi independen seperti ini berdiri mandiri,
 * sedangkan di PBO kelak akan berubah menjadi Method di dalam sebuah Class.
 */
function tampilkanHeader() {
  console.log("======================================================================"); // Padanan std::cout << ... << std::endl
  console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR (${versiProgram})`); // Template literal `${...}` menggantikan operator << C++
  console.log("Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)");
  console.log(`Pengembang      : ${namaPengembang}`);
  console.log("======================================================================");
  console.log("[IDENTITAS MAHASISWA]");
  console.log(`Kelas : ${kelasMahasiswa}`);
  console.log(`NPM   : ${npmMahasiswa}`);
  console.log(`Nama  : ${namaMahasiswa}`);
  console.log("======================================================================");
}

/**
 * Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
 * @param {string[][]} barangString - Matriks teks produk 2D.
 * @param {number[][]} barangInt - Matriks angka harga 2D.
 */
function tampilkanKatalog(barangString, barangInt) {
  console.log("\n=== [JAVASCRIPT] DATA BARANG WARUNG MAKMUR JAYA ===");

  // Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
  console.log(
    `1. [${barangString[0][0]}] ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}`
  );

  console.log(
    `2. [${barangString[1][0]}] ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}`
  );

  console.log(
    `3. [${barangString[2][0]}] ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}`
  );

  console.log("======================================================================");
}

/**
 * Mencari barang berdasarkan kodeInput memakai percabangan kaku if - else if - else.
 * Pencocokan dilakukan apa adanya (strict case-sensitive) tanpa normalisasi huruf.
 * @param {string} kodeInput - Kode SKU yang dicari.
 * @param {string[][]} barangString - Matriks teks produk 2D.
 * @param {number[][]} barangInt - Matriks angka harga 2D.
 */
function cariBarangDenganKodeKaku(kodeInput, barangString, barangInt) {
  console.log(`KODE INPUT : ${kodeInput}`);

  // Operator === (strict equality) memeriksa kesamaan tipe dan karakter demi karakter (UTF-16/ASCII)
  if (kodeInput === barangString[0][0]) {
    console.log("STATUS: Barang Ditemukan!");
    console.log("RINCIAN PRODUK:");
    console.log(`- Kode     : ${barangString[0][0]}`);
    console.log(`- Nama     : ${barangString[0][1]} (${barangString[0][2]})`);
    console.log(`- Kategori : ${barangString[0][3]}`);
    console.log(`- Harga    : Rp ${barangInt[0][0]}`);
  } else if (kodeInput === barangString[1][0]) {
    console.log("STATUS: Barang Ditemukan!");
    console.log("RINCIAN PRODUK:");
    console.log(`- Kode     : ${barangString[1][0]}`);
    console.log(`- Nama     : ${barangString[1][1]} (${barangString[1][2]})`);
    console.log(`- Kategori : ${barangString[1][3]}`);
    console.log(`- Harga    : Rp ${barangInt[1][0]}`);
  } else if (kodeInput === barangString[2][0]) {
    console.log("STATUS: Barang Ditemukan!");
    console.log("RINCIAN PRODUK:");
    console.log(`- Kode     : ${barangString[2][0]}`);
    console.log(`- Nama     : ${barangString[2][1]} (${barangString[2][2]})`);
    console.log(`- Kategori : ${barangString[2][3]}`);
    console.log(`- Harga    : Rp ${barangInt[2][0]}`);
  } else {
    // Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
    console.log("STATUS: [GAGAL] Barang TIDAK Ditemukan!");
    console.log(
      `ALASAN: Kode '${kodeInput}' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!`
    );
  }
}

/**
 * Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
 */
function tampilkanFooter() {
  console.log("\n======================================================================");
  console.log("[VERIFIKASI TUGAS MAHASISWA]");
  console.log(`Versi Program             : ${versiProgram}`);
  console.log(`Pengembang Template       : ${namaPengembang}`);
  console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
  console.log(`NPM                       : ${npmMahasiswa}`);
  console.log(`Kelas                     : ${kelasMahasiswa}`);
  console.log("======================================================================");
}

// ============================================================================
// ENTRY POINT UTAMA PROGRAM (MAIN)
// ============================================================================
function main() {
  // 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
  // Catatan Missing Code: atribut satuan sengaja belum dimasukkan di contoh dosen.
  const barangString = [
    ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
    ["B002", "Gula Pasir", "Gulaku", "Sembako"],
    ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
  ];

  // 2. Deklarasi & inisialisasi Matriks Angka [Harga]
  const barangInt = [
    [75000], // Harga B001
    [18000], // Harga B002
    [28000], // Harga B003
  ];

  // Validasi defensif dimensi matriks agar sinkron dengan konstanta konfigurasi
  if (
    barangString.length !== JUMLAH_BARANG ||
    barangInt.length !== JUMLAH_BARANG ||
    barangString[0].length !== KOLOM_TEKS ||
    barangInt[0].length !== KOLOM_ANGKA
  ) {
    throw new Error("Dimensi matriks inventaris tidak sesuai konfigurasi.");
  }

  // 3. Cetak Header & Identitas Mahasiswa
  tampilkanHeader();

  // 4. Tampilkan Katalog 3 Barang Master
  tampilkanKatalog(barangString, barangInt);

  // 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
  console.log("\n[SIMULASI 1: Kasir Menginput Huruf Kecil]");
  const kodeUjiGagal = "b002";
  cariBarangDenganKodeKaku(kodeUjiGagal, barangString, barangInt);

  // 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
  console.log("\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]");
  const kodeUjiBerhasil = "B002";
  cariBarangDenganKodeKaku(kodeUjiBerhasil, barangString, barangInt);

  // 7. Cetak Footer & Identitas Penutup
  tampilkanFooter();
}

// Jalankan main() dan tangkap error fatal agar exit code menjadi 1 tanpa memutus buffer stdout
try {
  main();
} catch (err) {
  console.error("[FATAL ERROR] Eksekusi program gagal:", err);
  process.exitCode = 1;
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
    [Mulai]
      └──> main() (dibungkus try-catch tingkat modul)
            ├──> Inisialisasi matriks barangString (3x4) & barangInt (3x1)
            ├──> tampilkanHeader() ──> Cetak judul & biodata (Aturan 12)
            ├──> tampilkanKatalog() ─> Cetak 3 produk master secara manual
            ├──> Simulasi 1: kodeUjiGagal = "b002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "b002" === "B001" ? (False)
            │            ├── "b002" === "B002" ? (False, karena 'b' != 'B')
            │            ├── "b002" === "B003" ? (False)
            │            └── Masuk blok else ──> Cetak [GAGAL] Case-Sensitive
            ├──> Simulasi 2: kodeUjiBerhasil = "B002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "B002" === "B001" ? (False)
            │            └── "B002" === "B002" ? (True!) ──> Cetak Rincian B002
            ├──> tampilkanFooter() ──> Cetak verifikasi identitas penutup
            └──> Selesai normal (exitCode 0) / jika catch -> process.exitCode = 1

 2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
    - Eksekusi Sinkron Tanpa Pustaka Eksternal:
      Karena Versi 1c11 berjalan non-interaktif (simulasi kode uji langsung),
      program berjalan sinkron di dalam `main()` tanpa mengimpor `node:readline`,
      sepadan dengan `int main()` pada C++. Pada Node.js v24, file `.js` dengan
      blok `try { main(); } catch (err) { ... }` menjaga exit code tetap bersih.
    - `const` pada Array di JavaScript:
      Mendeklarasikan `const barangString = [...]` mencegah variabel menunjuk
      ke array lain, namun isi elemen di dalamnya tetap bisa diubah jika tidak
      dibekukan. Di C++, `const std::string[][]` benar-benar mengunci isi elemen.
    - Pemetaan Lintas Bahasa (Apple-to-Apple):
      * C++        : `kodeInput == barangString[0][0]` (`std::string`, statically typed)
      * JavaScript : `kodeInput === barangString[0][0]` (strict equality, dynamically typed)
      * TypeScript : `kodeInput === barangString[0][0]` (strict equality + cek tipe statis)
      * Dart       : `kodeInput == barangString[0][0]` (value equality + null safety)

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Memakai `==` alih-alih `===`:
      Di JavaScript, `==` melakukan konversi tipe otomatis (*loose equality*)
      yang sering menimbulkan hasil tak terduga. Gunakan `===` untuk perbandingan
      yang tegas dan akurat.
    - Menulis deklarasi tipe TypeScript (seperti `: string` atau `: void`) di file `.js`:
      JavaScript murni di Node.js tidak mengenali anotasi tipe TS sehingga akan
      langsung memicu `SyntaxError`.
    - Lupa memakai *backtick* (`` `...` ``) pada template literal `${variabel}`:
      kutip ganda `"..."` atau kutip tunggal `'...'` akan mencetak teks `${variabel}`
      apa adanya tanpa interpolasi.
 ============================================================================
*/
