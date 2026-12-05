<?php

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c13 (Pre-Condition Validation: Panjang Karakter 4 Digit)
 * Bahasa       : PHP 8.4 (CLI)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Web & Backend Enterprise)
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
 * Sebelum melakukan normalisasi `strtoupper()` dan mencari data di matriks 2D,
 * program memeriksa panjang karakter kode input terlebih dahulu (`strlen(...) === 4`).
 * Jika panjangnya bukan 4 karakter, program langsung menolak di awal
 * (Early Exit / Guard Clause) dengan pesan error yang informatif.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - PHP):
 * Mengacu pada standar resmi PHP-FIG PSR-1 & PSR-12:
 * 1. Variabel lokal & parameter  : `camelCase` diawali tanda `$`
 *    (contoh: `$inputKasir`, `$kodeNormal`, `$barangString`).
 * 2. Nama fungsi prosedural      : `camelCase` (contoh: `cetakHeader`,
 *    `prosesValidasiDanCariProduk`).
 * 3. Konstanta global            : `UPPER_SNAKE_CASE` (contoh:
 *    `JUMLAH_BARANG`, `PANJANG_KODE_WAJIB`).
 * [Catatan Kompromi Aturan 12 vs Aturan 4.3]:
 * Khusus lima identifier identitas template wajib (`namaPengembang`,
 * `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`), kode
 * ini sengaja menggunakan `camelCase` alih-alih `UPPER_SNAKE_CASE` agar
 * identik secara presisi di seluruh implementasi lintas 9 bahasa.
 *
 * KOMPARASI SINTAKS & TRANSISI MENUJU PBO (ATURAN 13):
 * - Berbeda dengan Java/C# yang mewajibkan file dibungkus di dalam blok class,
 *   PHP (seperti C++) mengizinkan penulisan fungsi prosedural `function main()`
 *   secara langsung tanpa pembungkus objek/class.
 * - PHP bersifat *dynamically typed* sehingga variabel `$barangString` tidak
 *   memerlukan deklarasi tipe data eksplisit seperti di C++.
 * - Perintah `echo ... . PHP_EOL` di PHP adalah padanan langsung dari
 *   `cout << ... << endl` di C++; fungsi `strlen($s)` adalah padanan
 *   `s.length()` di C++; dan `strtoupper($s)` adalah padanan `std::transform`
 *   + `toupper()` di C++.
 * - Pembeda terminologi menuju PBO:
 *   * Variabel bebas (`$barangString`, `$barangInt`) -> kelak menjadi
 *     *Property / Atribut* ketika dibungkus ke dalam Object pada Versi 3a.
 *   * Fungsi prosedural (`prosesValidasiDanCariProduk`) -> kelak menjadi
 *     *Method* ketika menempel sebagai perilaku milik sebuah entitas objek.
 *
 * BATASAN KETAT PEDAGOGI & MISSING CODE (ATURAN 9):
 * - BELUM menggunakan perulangan (`for` / `foreach` / `while` / `do-while`).
 * - BELUM menggunakan Object-Oriented Programming (OOP).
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
const namaMahasiswa  = "Budi Santoso";
const npmMahasiswa   = "22081010099";
const kelasMahasiswa = "IF-26-PBO";
const versiProgram   = "Versi 1c13";

// ============================================================================
// PROSEDUR PEMBANTU (PROSEDURAL TANPA LOOP & TANPA OOP)
// ============================================================================

/**
 * Mencetak Header resmi beserta watermark identitas di awal eksekusi terminal.
 */
function cetakHeader(): void
{
    // Di PHP, echo + PHP_EOL (First-Introduction Aturan 21) setara cout << ... << endl di C++
    echo "======================================================================" . PHP_EOL;
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR " . versiProgram . PHP_EOL;
    echo "Modul Praktikum: Pre-Condition Validation 4 Digit & Normalisasi SKU" . PHP_EOL;
    echo "Pengembang     : " . namaPengembang . PHP_EOL;
    echo "======================================================================" . PHP_EOL;
    echo "[IDENTITAS MAHASISWA]" . PHP_EOL;
    echo "Kelas : " . kelasMahasiswa . PHP_EOL;
    echo "NPM   : " . npmMahasiswa . PHP_EOL;
    echo "Nama  : " . namaMahasiswa . PHP_EOL;
    echo "======================================================================" . PHP_EOL;
}

/**
 * Mencetak Footer penutup beserta watermark verifikasi identitas di akhir eksekusi.
 */
function cetakFooter(): void
{
    echo "======================================================================" . PHP_EOL;
    echo "[VERIFIKASI TUGAS MAHASISWA]" . PHP_EOL;
    echo "Program diselesaikan oleh : " . namaMahasiswa . PHP_EOL;
    echo "NPM                       : " . npmMahasiswa . PHP_EOL;
    echo "Kelas                     : " . kelasMahasiswa . PHP_EOL;
    echo "Pengembang Modul          : " . namaPengembang . " (" . versiProgram . ")" . PHP_EOL;
    echo "======================================================================" . PHP_EOL;
}

/**
 * Menampilkan katalog 3 barang master secara sekuensial (tanpa perulangan).
 */
function cetakKatalog(array $barangString, array $barangInt): void
{
    echo PHP_EOL . "=== [PHP] DATA BARANG WARUNG MAKMUR JAYA ===" . PHP_EOL;
    echo "1. [" . $barangString[0][0] . "] " . $barangString[0][1]
        . " (" . $barangString[0][2] . ") - Rp " . $barangInt[0][0] . PHP_EOL;
    echo "2. [" . $barangString[1][0] . "] " . $barangString[1][1]
        . " (" . $barangString[1][2] . ") - Rp " . $barangInt[1][0] . PHP_EOL;
    echo "3. [" . $barangString[2][0] . "] " . $barangString[2][1]
        . " (" . $barangString[2][2] . ") - Rp " . $barangInt[2][0] . PHP_EOL;
    echo "======================================================================" . PHP_EOL;
}

/**
 * Mencetak rincian produk untuk indeks baris yang cocok tanpa duplikasi kode.
 */
function cetakRincianProduk(array $barangString, array $barangInt, int $indeks): void
{
    echo "STATUS            : Barang Ditemukan!" . PHP_EOL;
    echo "RINCIAN PRODUK    :" . PHP_EOL;
    echo "- Kode     : " . $barangString[$indeks][0] . PHP_EOL;
    echo "- Nama     : " . $barangString[$indeks][1] . " (" . $barangString[$indeks][2] . ")" . PHP_EOL;
    echo "- Kategori : " . $barangString[$indeks][3] . PHP_EOL;
    echo "- Harga    : Rp " . $barangInt[$indeks][0] . PHP_EOL;
}

/**
 * Memvalidasi format panjang 4 karakter (Guard Clause), menormalisasi, lalu mencari SKU.
 */
function prosesValidasiDanCariProduk(
    string $labelSimulasi,
    string $inputKasir,
    array $barangString,
    array $barangInt
): void {
    echo PHP_EOL . "[" . $labelSimulasi . "]" . PHP_EOL;
    echo "INPUT KODE BARANG : " . $inputKasir . PHP_EOL;

    // TAHAP 1: GUARD CLAUSE / PRE-CONDITION VALIDATION
    // Pakai strlen() (First-Introduction Aturan 21; padanan .length() di C++) & operator identik !==.
    // Analoginya seperti satpam di pintu depan: kalau panjang tiket bukan 4 digit, langsung stop!
    $panjangInput = strlen($inputKasir); // Mengukur panjang string dalam byte dengan kompleksitas O(1)
    if ($panjangInput !== PANJANG_KODE_WAJIB) {
        echo "STATUS VALIDASI   : [GAGAL!]" . PHP_EOL;
        echo "PESAN ERROR       : Format Kode Barang Tidak Valid! Panjang karakter harus tepat 4 digit (Contoh: B001, B002)." . PHP_EOL;
        echo "                    Panjang yang Anda masukkan: " . $panjangInput . " karakter." . PHP_EOL;
        echo "----------------------------------------------------------------------" . PHP_EOL;
        return; // Early Exit: hentikan prosedur sekarang agar tidak lanjut ke pencarian
    }

    echo "STATUS VALIDASI   : [LOLOS! Tepat 4 Karakter]" . PHP_EOL;

    // TAHAP 2: NORMALISASI TEKS KE HURUF KAPITAL (UPPERCASE)
    // Di PHP, strtoupper() langsung mengonversi seluruh teks (lebih praktis dibanding std::transform C++).
    $kodeNormal = strtoupper($inputKasir);
    echo "HASIL NORMALISASI : " . $kodeNormal . PHP_EOL;

    // TAHAP 3: PERCABANGAN PENCARIAN SKU DI MATRIKS ARRAY 2D (TANPA LOOP)
    // Gunakan perbandingan ketat (===) agar tipe data dan nilai dicek presisi tanpa type juggling.
    if ($kodeNormal === $barangString[0][0]) {
        cetakRincianProduk($barangString, $barangInt, 0);
    } elseif ($kodeNormal === $barangString[1][0]) {
        cetakRincianProduk($barangString, $barangInt, 1);
    } elseif ($kodeNormal === $barangString[2][0]) {
        cetakRincianProduk($barangString, $barangInt, 2);
    } else {
        echo "STATUS            : [GAGAL] Barang TIDAK Ditemukan!" . PHP_EOL;
        echo "Pesan             : Kode '" . $kodeNormal . "' tidak terdaftar di sistem warung!" . PHP_EOL;
    }

    echo "----------------------------------------------------------------------" . PHP_EOL;
}

// ============================================================================
// ENTRY POINT UTAMA (MAIN)
// ============================================================================

function main(): void
{
    // 1. Inisialisasi Matriks Teks 2D: 3 barang x 4 kolom [Kode, Nama, Merk, Kategori]
    $barangString = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ];

    // 2. Inisialisasi Matriks Angka 2D: 3 barang x 1 kolom [Harga]
    $barangInt = [
        [75000],
        [18000],
        [28000],
    ];

    // 3. Cetak Header Identitas & Katalog Produk Awal
    cetakHeader();
    cetakKatalog($barangString, $barangInt);

    // 4. Simulasi 1 (Negative Test): Input terlalu pendek -> ditolak Guard Clause
    prosesValidasiDanCariProduk(
        "SIMULASI 1: Pengujian Validasi Format Salah",
        "B2",
        $barangString,
        $barangInt
    );

    // 5. Simulasi 2 (Positive Test): Input huruf kecil 4 digit -> lolos, normalisasi ke "B002", ketemu!
    prosesValidasiDanCariProduk(
        "SIMULASI 2: Pengujian Validasi Lolos & Normalisasi",
        "b002",
        $barangString,
        $barangInt
    );

    // 6. Cetak Footer Verifikasi Identitas
    cetakFooter();
}

try {
    main();
} catch (Throwable $e) {
    fwrite(STDERR, "[ERROR FATAL] Terjadi kegagalan tak terduga: " . $e->getMessage() . PHP_EOL);
    exit(1);
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      |--> Cetak Header Identitas (Rakhmat Dedi G, Budi Santoso, 22081010099, IF-26-PBO)
      |--> Inisialisasi Matriks Array 2D $barangString[3][4] & $barangInt[3][1]
      |--> Cetak Katalog 3 Barang Master (B001 Rp 75000, B002 Rp 18000, B003 Rp 28000)
      |--> [Simulasi 1] Input = "B2"
      |      '--> Guard Clause: strlen("B2") === 2 !== 4 -> [GAGAL!] Early Return
      |--> [Simulasi 2] Input = "b002"
      |      |--> Guard Clause: strlen("b002") === 4 -> [LOLOS!]
      |      |--> Normalisasi : strtoupper("b002") -> "B002"
      |      '--> Percabangan : cocok $barangString[1][0] -> Cetak Gula Pasir (Rp 18000)
      |--> Cetak Footer Verifikasi Tugas Mahasiswa
      '--> Selesai normal exit code 0 (atau exit(1) bila gagal fatal) ---> [Selesai]

 2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
    - Fungsi Bawaan `strlen(string $string): int`:
      Di Zend Engine (runtime PHP 8.4), struct `zend_string` menyimpan field `len`
      secara langsung di memori, sehingga `strlen()` mengembalikan panjang byte string
      dalam waktu O(1). Catatan penting: `strlen()` menghitung *byte*, bukan jumlah
      karakter multi-byte UTF-8 (untuk teks Unicode non-ASCII dipakai `mb_strlen()`).
      Untuk kode SKU alfanumerik ASCII (`B001`), `strlen()` tepat dan paling cepat.
    - Perbandingan Ketat `===` dan `!==` vs `==` dan `!=`:
      PHP memiliki fitur *type juggling* pada operator `==`. Menggunakan `===` dan `!==`
      memastikan nilai dan tipe data sama persis tanpa konversi diam-diam. Ini sangat
      penting di kasus SKU seperti `"0001"` vs `"1"` agar tidak dianggap sama.
    - Konstanta `PHP_EOL` & Penggabungan String (`.`):
      Berbeda dengan C++ yang memakai `<<` di `cout <<` dan `+` pada `std::string`,
      PHP menggunakan operator titik (`.`) untuk menggabungkan teks dan `PHP_EOL` agar
      karakter akhir baris menyesuaikan sistem operasi (Windows `\r\n`, Linux `\n`).
    - Fungsi `strtoupper()` vs `std::transform` C++:
      Di PHP, `strtoupper($inputKasir)` bersifat non-destruktif (mengembalikan string baru
      tanpa mengubah `$inputKasir` asli) dan bekerja langsung pada seluruh string.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa menulis tanda dolar `$` di depan nama variabel (`inputKasir` alih-alih
      `$inputKasir`), yang menyebabkan error konstanta tidak terdefinisi di PHP 8.4.
    - Menggunakan operator `+` untuk menggabungkan string (padahal `+` di PHP khusus
      penjumlahan aritmetika; penggabungan teks wajib memakai titik `.`).
    - Menulis `else if` terpisah lalu salah blok atau lupa kurung kurawal; di PHP
      penulisan yang sesuai PSR-12 adalah `elseif` (digabung).
    - Memakai `==` alih-alih `===` saat membandingkan kode SKU atau panjang karakter.
    - Mencoba memanggil `$inputKasir.length()` seperti di Java/C++ (di PHP wajib
      memakai fungsi `strlen($inputKasir)`).
 ============================================================================
*/
