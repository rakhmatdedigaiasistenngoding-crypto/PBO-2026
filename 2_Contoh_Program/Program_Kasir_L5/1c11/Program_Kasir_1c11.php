<?php

declare(strict_types=1); // Mengaktifkan strict typing untuk parameter fungsi di PHP 8.4

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
 * Bahasa       : PHP 8.4 CLI (Prosedural Modular Tanpa Class OOP)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Web & Backend Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c11:
 * Program ini merupakan kelanjutan dari Versi 1b1 (Array 2-Dimensi Homogen).
 * Pada Versi 1b1, kita sudah menyusun data inventaris ke dalam dua matriks
 * terpisah: matriks teks ($barangString) dan matriks angka ($barangInt).
 * Pada Versi 1c11 ini, kasir mulai bisa mencari produk berdasarkan Kode SKU
 * (Stock Keeping Unit) 4 karakter menggunakan percabangan:
 *   if - elseif - else
 *
 * MENGAPA PERCABANGAN DI VERSI INI BERSIFAT "KAKU" (STRICT CASE-SENSITIVE)?
 * Komputer membandingkan teks huruf demi huruf berdasarkan nilai kode ASCII:
 *   - Huruf kapital 'B' bernilai ASCII 66
 *   - Huruf kecil   'b' bernilai ASCII 98
 * Karena 66 !== 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
 * manusia. Konsep strict equality (`===`) ini sengaja didemonstrasikan sebelum
 * mahasiswa mempelajari normalisasi huruf otomatis di Versi 1c12.
 *
 * BATASAN PEDAGOGI VERSI 1c11:
 * 1. BELUM menggunakan perulangan (for / while / do-while / foreach).
 * 2. BELUM menggunakan fungsi pengubah huruf besar/kecil (strtoupper / strtolower).
 * 3. BELUM menggunakan Class / Object (PBO murni baru dimulai di Versi 3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja hanya menyediakan 3 data barang master (B001, B002,
 * B003) dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka
 * (Harga). Atribut satuan (serta atribut pengembangan seperti ukuran & stok)
 * sengaja dihilangkan agar mahasiswa melengkapinya sesuai instruksi soal.
 *
 * STANDAR PENAMAAN INTERNASIONAL PHP (NAMING CONVENTIONS - ATURAN 4.3 / PSR-1 & PSR-12):
 * - camelCase        : standar PHP-FIG untuk nama fungsi dan variabel lokal
 *                      (contoh: $kodeUjiGagal, tampilkanHeader, $barangString).
 * - UPPER_SNAKE_CASE : digunakan untuk konstanta konfigurasi tingkat skrip
 *                      (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 * - PascalCase       : disiapkan khusus untuk nama Class saat masuk PBO (Versi 3a).
 *
 * CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12):
 * Lima variabel identitas template ($namaPengembang, $namaMahasiswa,
 * $npmMahasiswa, $kelasMahasiswa, $versiProgram) menggunakan gaya camelCase
 * yang sudah selaras sekaligus dengan PHP-FIG PSR dan template lintas 9 bahasa.
 *
 * KOMPARASI BASELINE C++ (ATURAN 13):
 * - Setiap variabel di PHP wajib diawali simbol `$` (contoh: `$kodeInput`),
 *   sedangkan di C++ variabel ditulis langsung tanpa simbol awalan (`kodeInput`).
 * - Perintah `echo "...\n";` di PHP adalah padanan langsung dari
 *   `std::cout << ... << std::endl;` (atau `cout`) pada C++.
 * - PHP bersifat dynamically typed (kecuali type hint pada parameter fungsi
 *   dengan `declare(strict_types=1)`), berbeda dengan C++ yang statically typed.
 * - Untuk membandingkan string secara ketat di PHP, wajib memakai operator `===`
 *   (identik nilai dan tipe) agar terhindar dari jebakan *type juggling* PHP,
 *   sebagai padanan operator `==` milik `std::string` di C++.
 * ============================================================================
 */

// ============================================================================
// KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
// ============================================================================
const JUMLAH_BARANG = 3; // Contoh dosen dibatasi 3 produk awal (Missing Code)
const KOLOM_TEKS    = 4; // Kolom: 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa satuan)
const KOLOM_ANGKA   = 1; // Kolom: 0=Harga

// ============================================================================
// SUBPROGRAM PROSEDURAL (TANPA CLASS OOP)
// ============================================================================

/**
 * Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
 * Di paradigma prosedural, fungsi independen seperti ini disebut prosedur/fungsi,
 * berbeda dengan Method yang menempel di dalam Class pada PBO nanti.
 */
function tampilkanHeader(
    string $versiProgram,
    string $namaPengembang,
    string $kelasMahasiswa,
    string $npmMahasiswa,
    string $namaMahasiswa
): void {
    // `echo` dengan tanda kutip ganda `"..."` memproses variabel dan karakter `\n` (padanan `std::cout` di C++)
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR ({$versiProgram})\n";
    echo "Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)\n";
    echo "Pengembang      : {$namaPengembang}\n";
    echo "======================================================================\n";
    echo "[IDENTITAS MAHASISWA]\n";
    echo "Kelas : {$kelasMahasiswa}\n";
    echo "NPM   : {$npmMahasiswa}\n";
    echo "Nama  : {$namaMahasiswa}\n";
    echo "======================================================================\n";
}

/**
 * Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
 * Di PHP, array 2D bersarang cukup diterima dengan type hint `array` karena
 * struktur matriks PHP dinamis (tidak butuh ukuran kolom statis seperti C++).
 *
 * @param array<int, array<int, string>> $barangString
 * @param array<int, array<int, int>>    $barangInt
 */
function tampilkanKatalog(array $barangString, array $barangInt): void
{
    echo "\n=== [PHP] DATA BARANG WARUNG MAKMUR JAYA ===\n";

    // Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
    echo "1. [{$barangString[0][0]}] {$barangString[0][1]} ({$barangString[0][2]}) - Rp {$barangInt[0][0]}\n";
    echo "2. [{$barangString[1][0]}] {$barangString[1][1]} ({$barangString[1][2]}) - Rp {$barangInt[1][0]}\n";
    echo "3. [{$barangString[2][0]}] {$barangString[2][1]} ({$barangString[2][2]}) - Rp {$barangInt[2][0]}\n";

    echo "======================================================================\n";
}

/**
 * Mencari barang berdasarkan $kodeInput memakai percabangan kaku if - elseif - else.
 * Pencocokan dilakukan apa adanya (strict case-sensitive) tanpa normalisasi huruf.
 *
 * @param array<int, array<int, string>> $barangString
 * @param array<int, array<int, int>>    $barangInt
 */
function cariBarangDenganKodeKaku(string $kodeInput, array $barangString, array $barangInt): void
{
    echo "KODE INPUT : {$kodeInput}\n";

    // Operator `===` memastikan nilai string dan tipe datanya cocok persis (sama seperti std::string == di C++)
    if ($kodeInput === $barangString[0][0]) {
        echo "STATUS: Barang Ditemukan!\n";
        echo "RINCIAN PRODUK:\n";
        echo "- Kode     : {$barangString[0][0]}\n";
        echo "- Nama     : {$barangString[0][1]} ({$barangString[0][2]})\n";
        echo "- Kategori : {$barangString[0][3]}\n";
        echo "- Harga    : Rp {$barangInt[0][0]}\n";
    } elseif ($kodeInput === $barangString[1][0]) {
        echo "STATUS: Barang Ditemukan!\n";
        echo "RINCIAN PRODUK:\n";
        echo "- Kode     : {$barangString[1][0]}\n";
        echo "- Nama     : {$barangString[1][1]} ({$barangString[1][2]})\n";
        echo "- Kategori : {$barangString[1][3]}\n";
        echo "- Harga    : Rp {$barangInt[1][0]}\n";
    } elseif ($kodeInput === $barangString[2][0]) {
        echo "STATUS: Barang Ditemukan!\n";
        echo "RINCIAN PRODUK:\n";
        echo "- Kode     : {$barangString[2][0]}\n";
        echo "- Nama     : {$barangString[2][1]} ({$barangString[2][2]})\n";
        echo "- Kategori : {$barangString[2][3]}\n";
        echo "- Harga    : Rp {$barangInt[2][0]}\n";
    } else {
        // Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
        echo "STATUS: [GAGAL] Barang TIDAK Ditemukan!\n";
        echo "ALASAN: Kode '{$kodeInput}' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!\n";
    }
}

/**
 * Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
 */
function tampilkanFooter(
    string $versiProgram,
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa
): void {
    echo "\n======================================================================\n";
    echo "[VERIFIKASI TUGAS MAHASISWA]\n";
    echo "Versi Program             : {$versiProgram}\n";
    echo "Pengembang Template       : {$namaPengembang}\n";
    echo "Program diselesaikan oleh : {$namaMahasiswa}\n";
    echo "NPM                       : {$npmMahasiswa}\n";
    echo "Kelas                     : {$kelasMahasiswa}\n";
    echo "======================================================================\n";
}

// ============================================================================
// ENTRY POINT UTAMA PROGRAM (MAIN)
// ============================================================================
function main(): void
{
    // Variabel template identitas resmi (Aturan 12) - tampil di Header & Footer
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1c11";

    // 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
    // Catatan Missing Code: atribut satuan sengaja belum dimasukkan di contoh dosen.
    $barangString = [
        ["B001", "Beras Maknyuss",      "Maknyuss",     "Sembako"],
        ["B002", "Gula Pasir",          "Gulaku",       "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ];

    // 2. Deklarasi & inisialisasi Matriks Angka [Harga]
    $barangInt = [
        [75000], // Harga B001
        [18000], // Harga B002
        [28000], // Harga B003
    ];

    // 3. Cetak Header & Identitas Mahasiswa
    tampilkanHeader($versiProgram, $namaPengembang, $kelasMahasiswa, $npmMahasiswa, $namaMahasiswa);

    // 4. Tampilkan Katalog 3 Barang Master
    tampilkanKatalog($barangString, $barangInt);

    // 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
    echo "\n[SIMULASI 1: Kasir Menginput Huruf Kecil]\n";
    $kodeUjiGagal = "b002";
    cariBarangDenganKodeKaku($kodeUjiGagal, $barangString, $barangInt);

    // 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
    echo "\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]\n";
    $kodeUjiBerhasil = "B002";
    cariBarangDenganKodeKaku($kodeUjiBerhasil, $barangString, $barangInt);

    // 7. Cetak Footer & Identitas Penutup
    tampilkanFooter($versiProgram, $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa);
}

// Menjalankan main() dengan pengaman exception agar kegagalan fatal keluar dengan exit(1)
try {
    main();
} catch (\Throwable $err) {
    fwrite(STDERR, "[ERROR FATAL] Kegagalan runtime tak terduga: " . $err->getMessage() . "\n");
    exit(1);
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
    [Mulai]
      └──> main()
            ├──> Inisialisasi array 2D $barangString[3][4] & $barangInt[3][1]
            ├──> tampilkanHeader() ──> Cetak judul & biodata (Aturan 12)
            ├──> tampilkanKatalog() ─> Cetak 3 produk master secara manual
            ├──> Simulasi 1: $kodeUjiGagal = "b002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "b002" === "B001" ? (False)
            │            ├── "b002" === "B002" ? (False, karena 'b' !== 'B')
            │            ├── "b002" === "B003" ? (False)
            │            └── Masuk blok else ──> Cetak [GAGAL] Case-Sensitive
            ├──> Simulasi 2: $kodeUjiBerhasil = "B002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "B002" === "B001" ? (False)
            │            └── "B002" === "B002" ? (True!) ──> Cetak Rincian B002
            ├──> tampilkanFooter() ──> Cetak verifikasi identitas penutup
            └──> Exit code 0 ──> [Selesai]

 2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
    - `declare(strict_types=1);`:
      Secara bawaan, PHP melakukan konversi tipe otomatis (*type coercion*).
      Dengan `declare(strict_types=1);` di baris paling atas, PHP memaksa
      argumen fungsi (`string`, `array`, `void`) mengikuti tipe yang diminta
      sehingga disiplin tipenya mendekati compiler C++.
    - `echo "...\n"` vs `std::cout << ... << std::endl`:
      `echo` adalah konstruksi bahasa PHP (bukan fungsi biasa) untuk menulis
      teks ke output standar (`STDOUT`). Penggunaan `"\n"` eksplisit menjamin
      baris baru berstandar LF (`\n`) konsisten lintas sistem operasi (Windows/Linux).
    - String Interpolation `{$variabel}`:
      Di dalam tanda kutip ganda `"..."`, PHP otomatis mengganti `{$nama}`
      dengan isi variabelnya. Di dalam tanda kutip tunggal `'...'`, teks
      dicetak mentah apa adanya tanpa interpolasi.
    - Pemetaan Perbandingan String Lintas Bahasa:
      * C++       : `kodeInput == barangString[0][0]` (`std::string` overload `==`)
      * PHP/JS/TS : `$kodeInput === $barangString[0][0]` (strict identity operator)
      * Python    : `kode_input == barang_string[0][0]`

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Memakai `==` alih-alih `===` saat membandingkan string di PHP:
      Operator `==` di PHP melakukan *type juggling* (misal `"001" == "1"` atau
      string ilmiah tertentu bisa dianggap sama!). Untuk kode SKU, wajib `===`.
    - Lupa menulis tanda `$` di depan nama variabel:
      Di PHP, `kodeInput` tanpa `$` akan dianggap konstanta tak terdefinisi dan
      memicu `Error: Undefined constant` di PHP 8.4 (berbeda dengan C++ yang
      tidak memakai `$`).
    - Salah memilih tanda kutip tunggal `'...'` saat menyisipkan `\n` atau `$var`:
      Menulis `echo 'KODE: $kodeInput\n';` akan mencetak tulisan literal `$kodeInput\n`
      ke layar. Gunakan tanda kutip ganda `"..."` jika ingin interpolasi dan `\n`.
    - Memakai `PHP_EOL` saat butuh output deterministik `\n`:
      Di Windows, `PHP_EOL` menghasilkan `\r\n` (CRLF), sedangkan skrip lintas
      platform atau file standar Unix umumnya mengharapkan `\n` (LF).
 ============================================================================
*/
