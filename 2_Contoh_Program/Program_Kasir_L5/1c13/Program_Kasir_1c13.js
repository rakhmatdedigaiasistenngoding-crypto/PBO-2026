/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c13 (Pre-Condition Validation: Panjang Karakter 4 Digit)
 * Bahasa       : JavaScript (Node.js v24)
 * Target UI    : React (Web) / Electron (Desktop) / React Native (Mobile)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c13:
 * Program ini adalah evolusi dari Versi 1c12 (Normalisasi Huruf).
 * Pada Versi 1c12, sistem sudah bisa menangani input huruf kecil ("b002").
 * Namun, muncul kasus human error baru: kasir mengetik kode terlalu pendek
 * (misal "B2") atau terlalu panjang (misal "B00002").
 *
 * FOKUS PEMBELAJARAN (DEFENSIVE PROGRAMMING & GUARD CLAUSE):
 * Pada versi 1c13 ini, kita menerapkan prinsip "Pre-Condition Validation":
 * Sebelum melakukan normalisasi dan mencari data di matriks inventaris,
 * program memeriksa panjang karakter kode input terlebih dahulu (`length === 4`).
 * Jika panjangnya bukan 4 karakter, program langsung menolak di awal
 * (Early Exit / Guard Clause) dengan pesan error yang informatif.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - JAVASCRIPT):
 * Mengacu pada Airbnb JavaScript Style Guide & MDN Web Docs:
 * 1. Variabel lokal & parameter  : `camelCase`
 *    (contoh: `inputKasir`, `kodeNormal`, `barangString`, `barangInt`).
 * 2. Nama fungsi prosedural      : `camelCase`
 *    (contoh: `cetakHeader`, `prosesValidasiDanCariProduk`, `main`).
 * 3. Konstanta konfigurasi global: `UPPER_SNAKE_CASE`
 *    (contoh: `JUMLAH_BARANG`, `PANJANG_KODE_WAJIB`).
 * [Catatan Kompromi Aturan 12 vs Aturan 4.3]:
 * Khusus lima identifier identitas template wajib (`namaPengembang`,
 * `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`), kode
 * ini sengaja menggunakan `camelCase` alih-alih `UPPER_SNAKE_CASE` agar
 * identik secara presisi di seluruh implementasi lintas 9 bahasa.
 *
 * TRANSISI KONSEPTUAL MENUJU PBO (ATURAN 13 - KOMPARASI C++):
 * - Seperti C++ yang langsung mengeksekusi fungsi `int main()` tanpa perlu
 *   membungkusnya ke dalam `class`, JavaScript prosedural juga dapat menuliskan
 *   fungsi pembantu dan entry point `main()` secara langsung di level modul.
 * - Perintah `console.log()` di JavaScript adalah padanan langsung dari
 *   `cout << ... << endl;` di C++, sementara deklarasi `const` di JS bersifat
 *   dynamically typed (berbeda dari `const string` yang statically typed di C++).
 * - Meski belum memakai OOP murni, perhatikan pembeda istilah berikut:
 *   * Variabel bebas (`barangString`, `barangInt`) -> kelak menjadi *Atribut/Field*
 *     ketika sudah dibungkus ke dalam Object/Class pada Versi 3a.
 *   * Fungsi prosedural (`prosesValidasiDanCariProduk`) -> kelak menjadi *Method*
 *     ketika menempel sebagai perilaku milik sebuah Class.
 *
 * BATASAN KETAT PEDAGOGI & MISSING CODE (ATURAN 9):
 * - BELUM menggunakan perulangan (`for` / `while` / `do-while`).
 * - BELUM menggunakan Class / Object OOP.
 * - Contoh dosen dibatasi pada 3 produk pertama (`B001` s.d. `B003`) tanpa
 *   atribut pelengkap seperti ukuran dan stok (sengaja dikosongkan agar
 *   mahasiswa melengkapi matriks serta atribut tambahan secara mandiri).
 */

// ============================================================================
// KONSTANTA ATURAN & IDENTITAS TEMPLATE WAJIB (ATURAN 12)
// ============================================================================
const JUMLAH_BARANG = 3;
const PANJANG_KODE_WAJIB = 4;

const namaPengembang = "Rakhmat Dedi G";
const namaMahasiswa = "Budi Santoso";
const npmMahasiswa = "22081010099";
const kelasMahasiswa = "IF-26-PBO";
const versiProgram = "Versi 1c13";

// ============================================================================
// PROSEDUR PEMBANTU (PROSEDURAL TANPA LOOP & TANPA OOP)
// ============================================================================

// Mencetak Header resmi beserta watermark identitas di awal eksekusi terminal
function cetakHeader() {
    console.log("======================================================================");
    console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR ${versiProgram}`);
    console.log("Modul Praktikum: Pre-Condition Validation 4 Digit & Normalisasi SKU");
    console.log(`Pengembang     : ${namaPengembang}`);
    console.log("======================================================================");
    console.log("[IDENTITAS MAHASISWA]");
    console.log(`Kelas : ${kelasMahasiswa}`);
    console.log(`NPM   : ${npmMahasiswa}`);
    console.log(`Nama  : ${namaMahasiswa}`);
    console.log("======================================================================");
}

// Mencetak Footer penutup beserta watermark verifikasi identitas di akhir eksekusi
function cetakFooter() {
    console.log("======================================================================");
    console.log("[VERIFIKASI TUGAS MAHASISWA]");
    console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
    console.log(`NPM                       : ${npmMahasiswa}`);
    console.log(`Kelas                     : ${kelasMahasiswa}`);
    console.log(`Pengembang Modul          : ${namaPengembang} (${versiProgram})`);
    console.log("======================================================================");
}

// Menampilkan katalog 3 barang master secara sekuensial (tanpa perulangan)
function cetakKatalog(barangString, barangInt) {
    console.log("\n=== [JAVASCRIPT] DATA BARANG WARUNG MAKMUR JAYA ===");
    console.log(`1. [${barangString[0][0]}] ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}`);
    console.log(`2. [${barangString[1][0]}] ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}`);
    console.log(`3. [${barangString[2][0]}] ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}`);
    console.log("======================================================================");
}

// Memvalidasi format panjang 4 karakter (Guard Clause), menormalisasi, lalu mencari SKU
function prosesValidasiDanCariProduk(labelSimulasi, inputKasir, barangString, barangInt) {
    console.log(`\n[${labelSimulasi}]`);
    console.log(`INPUT KODE BARANG : ${inputKasir}`);

    // TAHAP 1: GUARD CLAUSE / PRE-CONDITION VALIDATION
    // Cek panjang string dulu sebelum capek-capek normalisasi dan cari di matriks.
    // Analoginya seperti satpam di pintu depan: kalau panjang tiket bukan 4 digit, langsung stop!
    if (inputKasir.length !== PANJANG_KODE_WAJIB) {
        console.log("STATUS VALIDASI   : [GAGAL!]");
        console.log("PESAN ERROR       : Format Kode Barang Tidak Valid! Panjang karakter harus tepat 4 digit (Contoh: B001, B002).");
        console.log(`                    Panjang yang Anda masukkan: ${inputKasir.length} karakter.`);
        console.log("----------------------------------------------------------------------");
        return; // Early Exit: langsung hentikan prosedur ini agar tidak lanjut ke pencarian
    }

    console.log("STATUS VALIDASI   : [LOLOS! Tepat 4 Karakter]");

    // TAHAP 2: NORMALISASI TEKS KE HURUF KAPITAL (UPPERCASE)
    // Di JavaScript, String memiliki method `.toUpperCase()` bawaan (berbeda dari C++ yang memakai std::transform).
    const kodeNormal = inputKasir.toUpperCase();

    console.log(`HASIL NORMALISASI : ${kodeNormal}`);

    // TAHAP 3: PERCABANGAN PENCARIAN SKU DI MATRIKS 2D (TANPA LOOP)
    if (kodeNormal === barangString[0][0]) {
        console.log("STATUS            : Barang Ditemukan!");
        console.log("RINCIAN PRODUK    :");
        console.log(`- Kode     : ${barangString[0][0]}`);
        console.log(`- Nama     : ${barangString[0][1]} (${barangString[0][2]})`);
        console.log(`- Kategori : ${barangString[0][3]}`);
        console.log(`- Harga    : Rp ${barangInt[0][0]}`);
    } else if (kodeNormal === barangString[1][0]) {
        console.log("STATUS            : Barang Ditemukan!");
        console.log("RINCIAN PRODUK    :");
        console.log(`- Kode     : ${barangString[1][0]}`);
        console.log(`- Nama     : ${barangString[1][1]} (${barangString[1][2]})`);
        console.log(`- Kategori : ${barangString[1][3]}`);
        console.log(`- Harga    : Rp ${barangInt[1][0]}`);
    } else if (kodeNormal === barangString[2][0]) {
        console.log("STATUS            : Barang Ditemukan!");
        console.log("RINCIAN PRODUK    :");
        console.log(`- Kode     : ${barangString[2][0]}`);
        console.log(`- Nama     : ${barangString[2][1]} (${barangString[2][2]})`);
        console.log(`- Kategori : ${barangString[2][3]}`);
        console.log(`- Harga    : Rp ${barangInt[2][0]}`);
    } else {
        console.log("STATUS            : [GAGAL] Barang TIDAK Ditemukan!");
        console.log(`Pesan             : Kode '${kodeNormal}' tidak terdaftar di sistem warung!`);
    }

    console.log("----------------------------------------------------------------------");
}

// ============================================================================
// ENTRY POINT UTAMA (MAIN)
// ============================================================================
function main() {
    // 1. Inisialisasi Matriks Teks 2D: 3 barang x 4 kolom [Kode, Nama, Merk, Kategori]
    const barangString = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"]
    ];

    // 2. Inisialisasi Matriks Angka 2D: 3 barang x 1 kolom [Harga]
    const barangInt = [
        [75000],
        [18000],
        [28000]
    ];

    // Memastikan ukuran matriks konsisten dengan konstanta batas jumlah barang
    if (barangString.length !== JUMLAH_BARANG || barangInt.length !== JUMLAH_BARANG) {
        throw new Error("Ukuran matriks inventaris tidak sesuai dengan JUMLAH_BARANG.");
    }

    // 3. Cetak Header Identitas & Katalog Produk Awal
    cetakHeader();
    cetakKatalog(barangString, barangInt);

    // 4. Simulasi 1 (Negative Test): Input terlalu pendek -> ditolak Guard Clause
    prosesValidasiDanCariProduk(
        "SIMULASI 1: Pengujian Validasi Format Salah",
        "B2",
        barangString,
        barangInt
    );

    // 5. Simulasi 2 (Positive Test): Input huruf kecil 4 digit -> lolos, normalisasi ke "B002", ketemu!
    prosesValidasiDanCariProduk(
        "SIMULASI 2: Pengujian Validasi Lolos & Normalisasi",
        "b002",
        barangString,
        barangInt
    );

    // 6. Cetak Footer Verifikasi Identitas
    cetakFooter();
}

try {
    main();
} catch (err) {
    console.error("Error fatal:", err);
    process.exitCode = 1;
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      |--> Eksekusi main() dengan blok try-catch pengaman exit code
      |--> Cetak Header Identitas (Rakhmat Dedi G, Budi Santoso, 22081010099, IF-26-PBO)
      |--> Inisialisasi Matriks 2D Array barangString & barangInt
      |--> Cetak Katalog 3 Barang Master (B001 Rp 75000, B002 Rp 18000, B003 Rp 28000)
      |--> [Simulasi 1] Input = "B2"
      |      '--> Guard Clause: inputKasir.length === 2 !== 4 -> [GAGAL!] Early Return
      |--> [Simulasi 2] Input = "b002"
      |      |--> Guard Clause: inputKasir.length === 4 -> [LOLOS!]
      |      |--> Normalisasi : inputKasir.toUpperCase() -> "B002"
      |      '--> Percabangan : cocok barangString[1][0] -> Cetak Gula Pasir (Rp 18000)
      |--> Cetak Footer Verifikasi Tugas Mahasiswa
      '--> Selesai sinkron ---> [Selesai Program]

 2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
    - Properti `String.prototype.length` pada JavaScript:
      Berbeda dengan C++ yang memanggil fungsi `inputKasir.length()`, di JavaScript
      `.length` adalah properti yang membaca panjang unit kode UTF-16 string dalam O(1).
    - Operator Strict Equality (`===` / `!==`):
      JavaScript bersifat dynamically typed. Memakai `===` / `!==` sangat krusial
      untuk mencegah *type coercion* (misal `"4" == 4` bernilai true, sedangkan
      `"4" === 4` bernilai false yang jauh lebih aman).
    - Eksekusi Sinkron & Pengaman `try-catch` (`process.exitCode = 1`):
      Karena Versi 1c13 menjalankan simulasi non-interaktif tanpa input terminal,
      program berjalan sinkron di dalam `main()` tanpa mengimpor `node:readline/promises`.
      Penggunaan `process.exitCode = 1` pada blok `catch` memastikan status gagal
      dilaporkan rapi tanpa memotong buffer stdout.
    - Komparasi Lintas Bahasa (Aturan 13):
      C++ memakai `cout << ... << endl;` dan `std::transform`, sedangkan JavaScript
      memakai `console.log()` dengan template literal backtick (`` `${variabel}` ``)
      dan method `.toUpperCase()` yang mengembalikan string baru (immutable).

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis `inputKasir.length()` dengan tanda kurung sehingga memicu runtime error
      `TypeError: inputKasir.length is not a function`.
    - Mengira `.toUpperCase()` mengubah variabel `inputKasir` secara langsung tanpa
      menyimpan nilai kembaliannya ke variabel baru (`kodeNormal`).
    - Memakai operator `=` (assignment) alih-alih `===` di dalam kondisi `if`.
 ============================================================================
*/
