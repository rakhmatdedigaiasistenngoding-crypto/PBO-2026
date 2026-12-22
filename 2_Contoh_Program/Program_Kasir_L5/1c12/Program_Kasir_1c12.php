<?php

/**
 * ============================================================================
 * PROGRAM KASIR WARUNG "MAKMUR JAYA" - VERSI 1C12 (EDISI PHP CLI)
 * ============================================================================
 * Nama Program   : Program_Kasir_1c12.php
 * Versi Program  : Versi 1c12 (Normalisasi Huruf / Case-Insensitive Normalization)
 * Bahasa         : PHP 8.4 CLI (Prosedural / Modular - TANPA Loop & TANPA Class)
 * Target UI      : Laravel / Web POS Enterprise (MVC Native)
 *
 * Evolusi dari Versi Sebelumnya (1c11 -> 1c12):
 * - Pada Versi 1c11, pencocokan kode SKU bersifat kaku (case-sensitive),
 *   sehingga input "b002" gagal menemukan produk "B002".
 * - Pada Versi 1c12, program menerapkan Normalisasi Teks (String Case
 *   Normalization) dengan mengubah seluruh huruf input menjadi KAPITAL
 *   (Uppercase) melalui fungsi bawaan `strtoupper()` terlebih dahulu
 *   sebelum dievaluasi pada rantai percabangan `if - elseif - else`.
 *
 * Aturan Missing Code (Contoh Dosen Terbatas):
 * - Hanya mendemonstrasikan 3 produk awal (B001, B002, B003) dengan atribut
 *   dasar (Kode, Nama, Merk, Kategori, Harga) tanpa atribut unit kemasan/ukuran
 *   maupun jumlah stok agar dilengkapi mahasiswa pada tugas praktikum.
 *
 * Standar Penamaan Internasional (Naming Conventions PHP - PSR-1 / PSR-12 - Aturan 4.3):
 * - Mengacu pada standar industri PHP-FIG (PSR-1 & PSR-12):
 *   * Konstanta memakai `UPPER_SNAKE_CASE` via `define()` / `const`
 *     (contoh: `JUMLAH_BARANG`, `KOLOM_TEKS`, `KOLOM_ANGKA`).
 *   * Variabel lokal (`$barangTeks`, `$inputKasir`, `$kodeNormal`) dan fungsi
 *     prosedural (`normalisasiUppercase`, `tampilkanHeader`) memakai `camelCase`.
 *   * Semua variabel di PHP wajib diawali simbol dolar (`$`).
 * - Catatan Template Aturan 12:
 *   Lima variabel identitas template (`$namaPengembang`, `$namaMahasiswa`,
 *   `$npmMahasiswa`, `$kelasMahasiswa`, `$versiProgram`) mengikuti format
 *   `camelCase` agar konsisten dengan template watermarking lintas 9 bahasa.
 *
 * Catatan Paradigma & Komparasi C++ (Aturan 2 & Aturan 13):
 * - PHP dapat mengeksekusi fungsi prosedural `main()` secara langsung tanpa
 *   harus membungkus kode di dalam `class` (sejalan dengan C++ dan Python,
 *   berbeda dengan Java atau C#).
 * - Jika di C++ keluaran layar memakai `std::cout << ...`, maka di PHP padanannya
 *   adalah perintah `echo` dengan operator penyambung titik (`.`).
 * - PHP menggunakan operator `===` (identik tipe & nilai) agar perbandingan string
 *   lebih aman dibanding `==` yang dapat memicu konversi tipe otomatis (*type juggling*).
 * - Istilah saat ini masih "Variabel" dan "Fungsi/Prosedur" (prosedural),
 *   yang kelak bertransformasi menjadi "Atribut/Property" dan "Method" pada
 *   materi Pemrograman Berorientasi Objek (mulai Versi 3a).
 * ============================================================================
 */

// Fungsi pembantu untuk menormalisasi seluruh huruf string menjadi KAPITAL
function normalisasiUppercase(string $teksAsli): string
{
    // strtoupper() menghasilkan salinan string huruf kapital (tanpa loop manual)
    return strtoupper($teksAsli);
}

// Prosedur untuk mencetak Header identitas & judul aplikasi (Aturan 12)
function tampilkanHeader(
    string $versiProgram,
    string $kelasMahasiswa,
    string $npmMahasiswa,
    string $namaMahasiswa,
    string $namaPengembang
): void {
    // echo adalah padanan cout di C++; karakter "\n" memastikan EOL LF yang konsisten lintas OS
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR " . normalisasiUppercase($versiProgram) . "\n";
    echo "Modul Praktikum : Normalisasi Huruf (Case-Insensitive Normalization)\n";
    echo "Pengembang Modul: " . $namaPengembang . "\n";
    echo "======================================================================\n";
    echo "[IDENTITAS MAHASISWA]\n";
    echo "Kelas : " . $kelasMahasiswa . "\n";
    echo "NPM   : " . $npmMahasiswa . "\n";
    echo "Nama  : " . $namaMahasiswa . "\n";
    echo "======================================================================\n\n";
}

// Prosedur untuk mencetak katalog 3 produk contoh secara manual (tanpa loop)
function tampilkanKatalog(array $barangTeks, array $barangAngka): void
{
    echo "=== [PHP] DATA BARANG WARUNG MAKMUR JAYA ===\n";
    // Akses indeks baris 0..2 secara eksplisit sesuai batasan tanpa perulangan for/foreach
    echo "1. [" . $barangTeks[0][0] . "] " . $barangTeks[0][1]
        . " (" . $barangTeks[0][2] . ") - Rp " . $barangAngka[0][0] . "\n";
    echo "2. [" . $barangTeks[1][0] . "] " . $barangTeks[1][1]
        . " (" . $barangTeks[1][2] . ") - Rp " . $barangAngka[1][0] . "\n";
    echo "3. [" . $barangTeks[2][0] . "] " . $barangTeks[2][1]
        . " (" . $barangTeks[2][2] . ") - Rp " . $barangAngka[2][0] . "\n";
    echo "======================================================================\n\n";
}

// Prosedur untuk mencocokkan kode hasil normalisasi via rantai if - elseif - else
function prosesPencarianBarang(string $kodeNormal, array $barangTeks, array $barangAngka): void
{
    echo "----------------------------------------------------------------------\n";

    // Evaluasi berjenjang memakai operator === (strict equality) pada kode yang sudah kapital
    if ($kodeNormal === $barangTeks[0][0]) {
        echo "STATUS: Barang Ditemukan!\n";
        echo "RINCIAN PRODUK:\n";
        echo "- Kode     : " . $barangTeks[0][0] . "\n";
        echo "- Nama     : " . $barangTeks[0][1] . " (" . $barangTeks[0][2] . ")\n";
        echo "- Kategori : " . $barangTeks[0][3] . "\n";
        echo "- Harga    : Rp " . $barangAngka[0][0] . "\n";
    } elseif ($kodeNormal === $barangTeks[1][0]) {
        echo "STATUS: Barang Ditemukan!\n";
        echo "RINCIAN PRODUK:\n";
        echo "- Kode     : " . $barangTeks[1][0] . "\n";
        echo "- Nama     : " . $barangTeks[1][1] . " (" . $barangTeks[1][2] . ")\n";
        echo "- Kategori : " . $barangTeks[1][3] . "\n";
        echo "- Harga    : Rp " . $barangAngka[1][0] . "\n";
    } elseif ($kodeNormal === $barangTeks[2][0]) {
        echo "STATUS: Barang Ditemukan!\n";
        echo "RINCIAN PRODUK:\n";
        echo "- Kode     : " . $barangTeks[2][0] . "\n";
        echo "- Nama     : " . $barangTeks[2][1] . " (" . $barangTeks[2][2] . ")\n";
        echo "- Kategori : " . $barangTeks[2][3] . "\n";
        echo "- Harga    : Rp " . $barangAngka[2][0] . "\n";
    } else {
        echo "STATUS: [GAGAL] Barang TIDAK Ditemukan!\n";
        echo "Pesan : Kode '" . $kodeNormal . "' tidak terdaftar di sistem warung!\n";
    }
}

// Prosedur untuk mencetak Footer verifikasi identitas di akhir eksekusi (Aturan 12)
function tampilkanFooter(
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $namaPengembang,
    string $versiProgram
): void {
    echo "======================================================================\n";
    echo "[VERIFIKASI TUGAS MAHASISWA]\n";
    echo "Program diselesaikan oleh : " . $namaMahasiswa . "\n";
    echo "NPM                       : " . $npmMahasiswa . "\n";
    echo "Kelas                     : " . $kelasMahasiswa . "\n";
    echo "Template Modul Oleh       : " . $namaPengembang . " (" . $versiProgram . ")\n";
    echo "======================================================================\n";
}

function main(): void
{
    // 1. Variabel Identitas Template Wajib (Aturan 12)
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1c12";

    // 2. Deklarasi dimensi matriks inventaris contoh dosen (3 item, tanpa unit/stok)
    define("JUMLAH_BARANG", 3);
    define("KOLOM_TEKS", 4);  // Kolom: [0] Kode, [1] Nama, [2] Merk, [3] Kategori
    define("KOLOM_ANGKA", 1); // Kolom: [0] Harga

    // Matriks 2D data tekstual produk
    $barangTeks = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ];

    // Matriks 2D data numerik harga produk
    $barangAngka = [
        [75000],
        [18000],
        [28000],
    ];

    // 3. Cetak Header Identitas dan Daftar Katalog Produk
    tampilkanHeader($versiProgram, $kelasMahasiswa, $npmMahasiswa, $namaMahasiswa, $namaPengembang);
    tampilkanKatalog($barangTeks, $barangAngka);

    // 4. Pembacaan Input Kode SKU dengan fgets(STDIN) dan perlindungan EOF / stream kosong
    echo "INPUT KODE BARANG : ";
    $barisInput = fgets(STDIN); // Membaca 1 baris dari STDIN; mengembalikan false jika EOF
    if ($barisInput === false) {
        // Jika eksekusi non-interaktif (stdin kosong / EOF), jangan crash atau hang
        $inputKasir = "";
        echo "(Tidak ada input / EOF)\n";
    } else {
        // Hapus akhiran "\n" lalu "\r" agar aman saat file input berformat CRLF (Windows)
        if (str_ends_with($barisInput, "\n")) {
            $barisInput = substr($barisInput, 0, -1);
        }
        if (str_ends_with($barisInput, "\r")) {
            $barisInput = substr($barisInput, 0, -1);
        }
        $inputKasir = $barisInput;
    }

    // 5. Tahap Normalisasi Teks ke Huruf Kapital (Case-Insensitive Normalization)
    $kodeNormal = normalisasiUppercase($inputKasir);
    echo "HASIL NORMALISASI : " . $kodeNormal . " (Otomatis dikonversi ke Uppercase)\n";

    // 6. Pencocokan Kode Ternormalisasi ke Rantai Percabangan if - elseif - else
    prosesPencarianBarang($kodeNormal, $barangTeks, $barangAngka);

    // 7. Cetak Footer Verifikasi Identitas di Akhir Program
    tampilkanFooter($namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $namaPengembang, $versiProgram);
}

// Titik masuk eksekusi utama CLI PHP dengan penanganan error fatal
try {
    main();
} catch (Throwable $e) {
    fwrite(STDERR, "[ERROR FATAL] Terjadi kegagalan eksekusi: " . $e->getMessage() . "\n");
    exit(1);
}

/**
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *       |-> Inisialisasi identitas Aturan 12 & matriks 2D (`$barangTeks`, `$barangAngka`)
 *       |-> `tampilkanHeader(...)` -> cetak judul Warung Makmur Jaya + identitas
 *       |-> `tampilkanKatalog(...)` -> cetak 3 barang contoh (B001, B002, B003)
 *       |-> Baca `$barisInput` via `fgets(STDIN)` (aman terhadap EOF & karakter `\r`)
 *       |-> `$kodeNormal = normalisasiUppercase($inputKasir)` -> seragamkan ke KAPITAL
 *       |-> `prosesPencarianBarang(...)` -> cek `if - elseif - else` pada `$kodeNormal`
 *       |-> `tampilkanFooter(...)` -> cetak verifikasi penutup
 *    [Selesai / exit code 0]
 *
 * 2. DEEP-DIVE FITUR & PUSTAKA PERDANA & MEKANISME MEMORI:
 *    - `strtoupper(string $string)`:
 *      Fungsi bawaan PHP yang mengonversi seluruh huruf ASCII alfabetik pada string
 *      menjadi huruf besar dan mengembalikan string salinan baru tanpa mengubah
 *      nilai variabel `$inputKasir` asli.
 *    - `fgets(STDIN)` & `str_ends_with()`:
 *      `fgets(STDIN)` adalah cara standar PHP CLI membaca satu baris masukan keyboard
 *      (padanan `std::getline(std::cin, ...)` di C++). Jika stream langsung mencapai
 *      End-Of-File (EOF), `fgets()` mengembalikan boolean `false` sehingga dapat
 *      dideteksi memakai `=== false`. `str_ends_with()` (PHP 8.0+) memeriksa akhiran
 *      `\n` dan `\r` dengan aman tanpa merusak spasi di dalam input.
 *    - Operator Identik `===` vs `==`:
 *      Di PHP, operator `==` dapat melakukan konversi tipe implisit (misal `"001" == "1"`
 *      bisa dievaluasi secara numerik di PHP versi lama). Menggunakan `===` menjamin
 *      pencocokan string secara ketat baik tipe maupun isi karakternya.
 *
 * 3. KOMPARASI SINTAKS LINTAS BAHASA (ATURAN 13):
 *    - C++        : `std::cout << ...`, `std::transform(..., std::toupper)`, `else if`
 *    - PHP        : `echo "..." . "\n";`, `strtoupper($inputKasir)`, `elseif`
 *    - Python     : `print(f"...")`, `input_kasir.upper()`, `elif`
 *    - Java/JS/TS : `inputKasir.toUpperCase()`
 *    - C# / Dart  : `inputKasir.ToUpper()` (C#) / `inputKasir.toUpperCase()` (Dart)
 *    - Kotlin     : `inputKasir.uppercase()`
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menambahkan tanda dolar (`$`) di depan nama variabel PHP.
 *    - Menggunakan operator `+` untuk menggabungkan string (di PHP penyambung string
 *      adalah titik `.`, sedangkan `+` memaksa konversi ke penjumlahan angka).
 *    - Lupa titik koma (`;`) di akhir pernyataan atau lupa tag pembuka `<?php`.
 *    - Memanggil `strtoupper($inputKasir)` tanpa menampung hasilnya ke `$kodeNormal`.
 * ============================================================================
 */
