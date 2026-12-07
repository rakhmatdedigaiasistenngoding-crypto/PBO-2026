<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: switch-case) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Prosedural Modular tanpa OOP & tanpa Loop)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Web & Backend Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c20:
 * Pada versi ini, kita belajar struktur PERCABANGAN MULTI-ARAH yang super ngebut:
 * `switch - case - break - default` berbasis Nomor Urut Menu (Integer: 1, 2, 3...).
 *
 * 💡 KOMPARASI SINTAKS DENGAN C++ (ATURAN 13 - BASELINE LEARNING):
 * 1. Output Terminal : Perintah `echo ... . "\n";` di PHP adalah padanan langsung
 *    dari `cout << ... << endl;` di C++. Bedanya, PHP menggabungkan teks memakai
 *    operator titik (`.`) alih-alih operator `<<` milik C++.
 * 2. Tipe Data       : C++ bersifat *statically typed* (wajib menulis `string`, `int`),
 *    sedangkan PHP bersifat *dynamically typed* dan setiap variabel wajib diawali
 *    tanda dolar (`$`), contoh: `$pilihanNomor1 = 2;`.
 * 3. Percabangan     : Sintaks `switch - case - break - default` di PHP identik
 *    dengan C++, lengkap dengan kewajiban menulis `break;` agar tidak *fall-through*.
 *    Uniknya, `switch` di PHP juga bisa menerima string (berbeda dengan C++ yang
 *    hanya menerima angka bulat/char/enum).
 * 4. Struktur Program: C++ wajib punya `int main()`, sedangkan PHP bisa mengeksekusi
 *    baris top-level secara langsung. Di sini kita membungkus alur ke `function main()`
 *    lalu memanggil `main();` agar struktur modular tetap rapi tanpa memakai `class` OOP.
 *
 * 💡 STRUKTUR DATA (PROSEDURAL TANPA OOP & TANPA LOOP):
 * Tetap memakai matriks 2D homogen dari Versi 1b1 (array bersarang PHP):
 * - $barangString (3x4) : Matriks teks [Kode, Nama, Merk, Kategori]
 * - $barangInt    (3x1) : Matriks angka [Harga]
 * Rumus pemetaan koordinat: $indeksBaris = $nomorMenu - 1 (Menu 1 -> Baris 0).
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - PHP-FIG PSR-1 / PSR-12):
 * 1. Nama File     : PascalCase dengan pemisah underscore (Program_Kasir_1c20.php).
 * 2. Variabel/Fungsi: `camelCase` (contoh: `$barangString`, `$pilihanNomor1`, `main()`).
 * 3. Konstanta     : Menurut PSR-1/PSR-12, konstanta global memakai `UPPER_SNAKE_CASE`
 *                    (misal: `const MAX_BARANG = 3;`). Namun khusus variabel identitas
 *                    template Aturan 12 (`$namaPengembang`, `$namaMahasiswa`,
 *                    `$npmMahasiswa`, `$kelasMahasiswa`, `$versiProgram`), penamaan
 *                    memakai `camelCase` agar seragam lintas seluruh bahasa pemrograman.
 *
 * 💡 BATASAN KETAT PEDAGOGI:
 * Program ini SENGAJA BELUM MENGGUNAKAN LOOPING (`for`/`while`/`foreach`) dan
 * BELUM MENGGUNAKAN OOP (`class`/`object`).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal (`case 1` s.d. `case 3`) tanpa
 * atribut tambahan seperti ukuran, stok, maupun satuan produk. Mahasiswa bertugas
 * memperluas matriks, melengkapi atribut yang dihilangkan, dan menambah cabang `case`.
 */

function main(): void
{
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Di PHP setiap variabel wajib diawali tanda `$` (sigil). Penamaan memakai
    // camelCase sesuai standar template Aturan 12 & PSR-12.
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1c20";

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    // Operator `.` menyambung string, dan "\n" menjamin EOL LF konsisten lintas OS.
    echo "======================================================================" . "\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR " . $versiProgram . "\n";
    echo "Modul Praktikum: Menu Pilihan Cepat via ID Angka (Switch-Case)" . "\n";
    echo "======================================================================" . "\n";
    echo "[IDENTITAS PENGEMBANG & MAHASISWA]" . "\n";
    echo "Pengembang : " . $namaPengembang . "\n";
    echo "Kelas      : " . $kelasMahasiswa . "\n";
    echo "NPM        : " . $npmMahasiswa . "\n";
    echo "Nama       : " . $namaMahasiswa . "\n";
    echo "======================================================================" . "\n";

    // ========================================================================
    // 3. DEKLARASI & INISIALISASI MATRIKS 2-DIMENSI (3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    $barangString = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ];

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga]
    $barangInt = [
        [75000],
        [18000],
        [28000],
    ];

    // ========================================================================
    // 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
    // ========================================================================
    // Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
    echo "\n=== [PHP] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===" . "\n";
    echo "1. " . $barangString[0][1] . " (" . $barangString[0][2] . ") - Rp " . $barangInt[0][0] . "\n";
    echo "2. " . $barangString[1][1] . " (" . $barangString[1][2] . ") - Rp " . $barangInt[1][0] . "\n";
    echo "3. " . $barangString[2][1] . " (" . $barangString[2][2] . ") - Rp " . $barangInt[2][0] . "\n";
    echo "===================================================" . "\n";

    // ========================================================================
    // 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
    // ========================================================================
    $pilihanNomor1 = 2; // Simulasi kasir menekan angka 2 (Gula Pasir)
    echo "\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]" . "\n";
    echo "NOMOR MENU DIPILIH : " . $pilihanNomor1 . "\n";

    // switch-case mengevaluasi nilai $pilihanNomor1 lalu melompat ke case yang cocok
    switch ($pilihanNomor1) {
        case 1:
            // Menu 1 dipetakan ke baris indeks 0 (1 - 1 = 0)
            echo "STATUS: Barang Ditemukan via Switch-Case!" . "\n";
            echo "RINCIAN PRODUK:" . "\n";
            echo "- Nomor Urut : 1" . "\n";
            echo "- Kode SKU   : " . $barangString[0][0] . "\n";
            echo "- Nama       : " . $barangString[0][1] . " (" . $barangString[0][2] . ")" . "\n";
            echo "- Kategori   : " . $barangString[0][3] . "\n";
            echo "- Harga      : Rp " . $barangInt[0][0] . "\n";
            break; // Wajib ada! Memaksa PHP keluar dari blok switch agar tidak bocor ke case 2

        case 2:
            // Menu 2 dipetakan ke baris indeks 1 (2 - 1 = 1)
            echo "STATUS: Barang Ditemukan via Switch-Case!" . "\n";
            echo "RINCIAN PRODUK:" . "\n";
            echo "- Nomor Urut : 2" . "\n";
            echo "- Kode SKU   : " . $barangString[1][0] . "\n";
            echo "- Nama       : " . $barangString[1][1] . " (" . $barangString[1][2] . ")" . "\n";
            echo "- Kategori   : " . $barangString[1][3] . "\n";
            echo "- Harga      : Rp " . $barangInt[1][0] . "\n";
            break;

        case 3:
            // Menu 3 dipetakan ke baris indeks 2 (3 - 1 = 2)
            echo "STATUS: Barang Ditemukan via Switch-Case!" . "\n";
            echo "RINCIAN PRODUK:" . "\n";
            echo "- Nomor Urut : 3" . "\n";
            echo "- Kode SKU   : " . $barangString[2][0] . "\n";
            echo "- Nama       : " . $barangString[2][1] . " (" . $barangString[2][2] . ")" . "\n";
            echo "- Kategori   : " . $barangString[2][3] . "\n";
            echo "- Harga      : Rp " . $barangInt[2][0] . "\n";
            break;

        default:
            // Jalur pengaman otomatis jika angka di luar 1..3
            echo "STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!" . "\n";
            echo "PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d. 3)." . "\n";
            break;
    }

    echo "---------------------------------------------------" . "\n";

    // ========================================================================
    // 6. SIMULASI 2: KASIR MEMILIH NOMOR MENU SALAH (NOMOR 99 -> DEFAULT)
    // ========================================================================
    $pilihanNomor2 = 99; // Simulasi salah input angka 99 yang tidak ada di papan menu
    echo "\n[SIMULASI 2: Kasir Memilih Nomor Menu Salah]" . "\n";
    echo "NOMOR MENU DIPILIH : " . $pilihanNomor2 . "\n";

    switch ($pilihanNomor2) {
        case 1:
            echo "STATUS: Barang Ditemukan (" . $barangString[0][1] . ")!" . "\n";
            break;
        case 2:
            echo "STATUS: Barang Ditemukan (" . $barangString[1][1] . ")!" . "\n";
            break;
        case 3:
            echo "STATUS: Barang Ditemukan (" . $barangString[2][1] . ")!" . "\n";
            break;
        default:
            // Karena 99 tidak cocok dengan case 1, 2, maupun 3, eksekusi langsung masuk sini
            echo "STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!" . "\n";
            echo "PESAN : Nomor " . $pilihanNomor2 . " di luar jangkauan menu warung (1 s.d. 3)!" . "\n";
            break;
    }

    // ========================================================================
    // 7. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    echo "\n======================================================================" . "\n";
    echo "[VERIFIKASI TUGAS & IDENTITAS]" . "\n";
    echo "Versi Program             : " . $versiProgram . "\n";
    echo "Pengembang Template       : " . $namaPengembang . "\n";
    echo "Program diselesaikan oleh : " . $namaMahasiswa . "\n";
    echo "NPM                       : " . $npmMahasiswa . "\n";
    echo "Kelas                     : " . $kelasMahasiswa . "\n";
    echo "======================================================================" . "\n";
}

// Memanggil fungsi utama main(); keluar dengan exit(1) bila terjadi kegagalan fatal
try {
    main();
} catch (Throwable $errorFatal) {
    fwrite(STDERR, "[FATAL ERROR] Terjadi kegagalan sistem: " . $errorFatal->getMessage() . "\n");
    exit(1);
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi variabel identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi matriks 2D `$barangString` (3x4) dan `$barangInt` (3x1)
      ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3
      ├──> [Simulasi 1] Evaluasi `switch ($pilihanNomor1)` (nilai = 2) ──► Lompat ke `case 2:`
      │     ├──> Akses baris indeks (2 - 1 = 1): Gula Pasir (Rp 18000)
      │     └──> `break;` ──► Langsung keluar dari blok switch
      ├──> [Simulasi 2] Evaluasi `switch ($pilihanNomor2)` (nilai = 99) ──► Tidak cocok 1..3
      │     └──> Masuk ke blok `default:` ──► Cetak pesan error defensif
      ├──> Cetak Footer Verifikasi Identitas (Aturan 12)
      └──> [Selesai dengan exit code 0; atau exit(1) bila gagal fatal]

 2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - Tag Pembuka `<?php` dan Konstruk Bahasa `echo`:
      PHP tidak mewajibkan `#include <iostream>` seperti C++ karena fungsi I/O
      dasar sudah tertanam langsung di *Zend Engine* (runtime PHP). `echo` adalah
      konstruk bahasa (*language construct*, bukan fungsi biasa) untuk mengirim
      teks ke output standar.
    - Operator Penyambung String `.` (Dot Concatenation) vs `<<` C++:
      Di C++, `cout` merangkai output memakai `<<`. Di PHP, simbol `+` khusus
      untuk penjumlahan aritmatika, sedangkan penggabungan teks memakai titik `.`!
      Selain itu, kita menulis `"\n"` secara eksplisit (bukan `PHP_EOL`) agar
      format baris baru di berkas maupun terminal seragam `\n` (LF) di Windows/Linux.
    - `switch - case` di PHP (Loose Comparison `==`):
      Berbeda dengan C++ yang mengompilasi `switch` menjadi *Jump Table* integer
      ketat, `switch` di PHP mengevaluasi setiap `case` menggunakan perbandingan
      longgar (`==`). Mulai PHP 8.0 tersedia pula ekspresi `match ($x)` yang
      memakai perbandingan ketat (`===`) tanpa perlu `break;`.
    - `exit(1);` & `Throwable`:
      Jika terjadi galat fatal di runtime, blok `catch (Throwable $errorFatal)`
      menulis pesan ke `STDERR` dan memanggil `exit(1);` agar OS menerima status
      kegagalan (sama seperti `return 1;` pada `int main()` C++).

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
    - C++, Java, C#, PHP, JS, TS, Dart : Memakai `switch`, `case`, `break`, `default`.
    - Kotlin                           : Memakai ekspresi `when (pilihan) { 1 -> ... else -> ... }`.
    - Python                           : Memakai `match-case` (Python 3.10+) dengan `case _:`.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Fall-Through Bug (Lupa `break;`)**:
      Sama persis seperti C++, jika `break;` lupa ditulis pada `case 1:`, maka
      PHP akan terus mengeksekusi isi `case 2:` di bawahnya!
    - **Lupa Tanda `$` pada Nama Variabel**:
      Menulis `pilihanNomor1 = 2;` tanpa `$` akan memicu *syntax/undefined constant
      error* di PHP.
    - **Memakai Operator `+` untuk Menggabungkan Teks**:
      Menulis `"Harga: " + $harga` akan memicu `TypeError` di PHP 8.x! Gunakan `.`
      (`"Harga: " . $harga`).
    - **Salah Pemetaan Indeks Array (Off-by-One Error)**:
      Nomor menu dimulai dari `1`, sedangkan indeks array PHP dimulai dari `0`.
      Gunakan rumus `$indeksBaris = $nomorMenu - 1`.
 ============================================================================
*/
