/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c13 (Pre-Condition Validation: Panjang Karakter 4 Digit)
 * Bahasa       : TypeScript (Node.js + tsx v4, Strict Types)
 * Target UI    : React Enterprise (Web) / Next.js POS / Electron (Desktop)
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
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - TYPESCRIPT):
 * Mengacu pada Google TypeScript Style Guide & Airbnb Style Guide:
 * 1. Variabel lokal & parameter  : `camelCase`
 *    (contoh: `inputKasir`, `kodeNormal`, `barangString`, `barangInt`).
 * 2. Nama fungsi prosedural      : `camelCase`
 *    (contoh: `cetakHeader`, `prosesValidasiDanCariProduk`, `main`).
 * 3. Konstanta global/konfigurasi: `UPPER_SNAKE_CASE`
 *    (contoh: `JUMLAH_BARANG`, `PANJANG_KODE_WAJIB`).
 * [Catatan Kompromi Aturan 12 vs Aturan 4.3]:
 * Khusus lima identifier identitas template wajib (`namaPengembang`,
 * `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`), kode
 * ini sengaja menggunakan `camelCase` alih-alih `UPPER_SNAKE_CASE` agar
 * identik secara presisi di seluruh implementasi lintas 9 bahasa.
 *
 * TRANSISI KONSEPTUAL MENUJU PBO (ATURAN 13 - KOMPARASI C++):
 * - Berbeda dari Java/C# yang mewajibkan `class` sejak baris pertama, TypeScript
 *   membolehkan fungsi top-level `main()` secara prosedural mirip `int main()`
 *   pada C++ (dibungkus `async` agar siap dengan I/O Node.js).
 * - Perintah `console.log()` pada TypeScript adalah padanan langsung dari
 *   `cout << ... << endl;` di C++, sedangkan `===` memastikan perbandingan ketat
 *   tanpa konversi tipe otomatis.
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
const JUMLAH_BARANG: number = 3;
const PANJANG_KODE_WAJIB: number = 4;

const namaPengembang: string = "Rakhmat Dedi G";
const namaMahasiswa: string = "Budi Santoso";
const npmMahasiswa: string = "22081010099";
const kelasMahasiswa: string = "IF-26-PBO";
const versiProgram: string = "Versi 1c13";

// ============================================================================
// PROSEDUR PEMBANTU (PROSEDURAL TANPA LOOP & TANPA OOP)
// ============================================================================

// Mencetak Header resmi beserta watermark identitas di awal eksekusi terminal
function cetakHeader(): void {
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
function cetakFooter(): void {
    console.log("======================================================================");
    console.log("[VERIFIKASI TUGAS MAHASISWA]");
    console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
    console.log(`NPM                       : ${npmMahasiswa}`);
    console.log(`Kelas                     : ${kelasMahasiswa}`);
    console.log(`Pengembang Modul          : ${namaPengembang} (${versiProgram})`);
    console.log("======================================================================");
}

// Menampilkan katalog 3 barang master secara sekuensial (tanpa perulangan)
function cetakKatalog(barangString: string[][], barangInt: number[][]): void {
    console.log("\n=== [TYPESCRIPT] DATA BARANG WARUNG MAKMUR JAYA ===");
    console.log(`1. [${barangString[0][0]}] ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}`);
    console.log(`2. [${barangString[1][0]}] ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}`);
    console.log(`3. [${barangString[2][0]}] ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}`);
    console.log("======================================================================");
}

// Memvalidasi format panjang 4 karakter (Guard Clause), menormalisasi, lalu mencari SKU
function prosesValidasiDanCariProduk(
    labelSimulasi: string,
    inputKasir: string,
    barangString: string[][],
    barangInt: number[][]
): void {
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
    // Di TypeScript, tipe `string` punya method `.toUpperCase()` bawaan (berbeda dari C++ yang butuh std::transform).
    const kodeNormal: string = inputKasir.toUpperCase();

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
function main(): void {
    // 1. Inisialisasi Matriks Teks 2D: 3 barang x 4 kolom [Kode, Nama, Merk, Kategori]
    const barangString: string[][] = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"]
    ];

    // 2. Inisialisasi Matriks Angka 2D: 3 barang x 1 kolom [Harga]
    const barangInt: number[][] = [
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
} catch (err: unknown) {
    console.error("Error fatal:", err);
    process.exitCode = 1;
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      |--> Eksekusi main(): void dengan blok try-catch pengaman exit code
      |--> Cetak Header Identitas (Rakhmat Dedi G, Budi Santoso, 22081010099, IF-26-PBO)
      |--> Inisialisasi Matriks 2D string[][] & number[][]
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
    - Properti `string.length` pada TypeScript/JavaScript:
      Sama seperti Dart/C# dan berbeda dengan `std::string::length()` di C++ yang
      berupa fungsi, `.length` pada JS/TS adalah properti read-only bertipe `number`
      yang menyimpan jumlah unit kode UTF-16 dalam O(1).
    - Strict Equality (`===` dan `!==`) serta Static Typing TypeScript:
      Operator `!==` dan `===` membandingkan nilai sekaligus tipe data tanpa koersi
      implisit. Ditambah anotasi `string[][]` dan `number[][]`, TypeScript menangkap
      kesalahan tipe data saat kompilasi/transpilasi sebelum kode dijalankan di Node.js.
    - Eksekusi Sinkron & Pengaman `try-catch` (`process.exitCode = 1`):
      Karena Versi 1c13 menjalankan simulasi non-interaktif tanpa input terminal,
      program tidak memerlukan `node:readline/promises` maupun `async/await`.
      Penggunaan `process.exitCode = 1` pada blok `catch` memastikan status gagal
      dilaporkan rapi tanpa memotong buffer stdout.
    - Komparasi Lintas Bahasa (Aturan 13):
      C++ memakai `cout << ... << endl;` dan `std::transform`, sedangkan TypeScript
      memakai `console.log()` dengan template literal backtick (`` `${variabel}` ``)
      dan method immutable `.toUpperCase()`.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis `inputKasir.length()` dengan tanda kurung seperti C++/Java; di TS/JS
      hal ini langsung memicu error tipe karena `length` adalah `number`, bukan fungsi.
    - Menggunakan operator `==` atau `!=` alih-alih strict `===` / `!==`.
    - Mengubah string dengan memanggil `inputKasir.toUpperCase()` tanpa menampung
      hasilnya ke variabel baru (`kodeNormal`).
 ============================================================================
*/
