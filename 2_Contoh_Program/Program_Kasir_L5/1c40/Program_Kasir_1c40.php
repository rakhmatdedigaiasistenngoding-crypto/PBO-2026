<?php
declare(strict_types=1);

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Dynamically Typed, Scripting Language)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Berbasis Web)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c40:
 * Melanjutkan Versi 1c30 (keranjang statis multi-item), pada Versi 1c40 ini
 * sistem kasir berevolusi menangani LOGIKA BISNIS FINANSIAL LENGKAP sebelum
 * masuk ke materi Perulangan (Looping) di Versi 1d:
 * 1. Evaluasi Diskon Belanja menggunakan percabangan rentang (if-else).
 * 2. Pemilihan Metode Pembayaran diskrit menggunakan percabangan multi-arah
 *    (switch - case - break - default) beserta penentuan Biaya Admin.
 * 3. Operasi aritmetika tipe data campuran (int dan float) dengan pembulatan
 *    presisi round() serta type casting eksplisit (int).
 * 4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (PHP-FIG PSR-1 & PSR-12):
 * 1. Variabel lokal & fungsi wajib memakai 'camelCase' (contoh: $barangString,
 *    $totalBelanjaKotor, $biayaAdmin, $uangKembalian, function main()).
 * 2. Konstanta murni wajib memakai 'UPPER_SNAKE_CASE' (contoh:
 *    BATAS_MIN_DISKON, TARIF_DISKON_5, BIAYA_ADMIN_QRIS).
 * 3. Nama Class nanti pada Versi 3a wajib memakai 'PascalCase'.
 * 4. Variabel identitas template Aturan 12 ($namaPengembang, $namaMahasiswa,
 *    $npmMahasiswa, $kelasMahasiswa, $versiProgram) langsung selaras dengan
 *    PSR-1/12 'camelCase' dan siap diubah nilainya oleh mahasiswa.
 *
 * KLARIFIKASI PARADIGMA & KOMPARASI DENGAN BASELINE C++ (ATURAN 13):
 * - Output Terminal: Perintah echo "..." . "\n"; di PHP CLI adalah padanan
 *   dari cout << ... << endl; di C++ (titik '.' berfungsi menyambung string).
 * - Tipe Data Dinamis: Variabel PHP selalu diawali tanda '$' tanpa deklarasi
 *   tipe eksplisit di depan nama variabel (Dynamically Typed), berbeda dengan
 *   C++ yang Statically Typed (const string, int, double).
 * - Struktur Prosedural: Seperti C++, PHP dapat langsung mendefinisikan
 *   function main() secara prosedural tanpa wajib membungkus kode dalam
 *   sebuah class (berbeda dengan Java atau C#).
 * - Transisi Terminologi PBO: Seluruh data saat ini masih berupa VARIABEL lokal
 *   independen (belum menjadi ATRIBUT milik objek), dan blok main() masih
 *   berupa FUNGSI prosedural (belum menjadi METHOD di dalam sebuah Class).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja dibatasi pada:
 * - 3 produk master (B001, B002, B003) tanpa atribut kemasan, ukuran, & stok.
 * - Keranjang statis 2 slot belanja (Slot 1 & Slot 2).
 * - Diskon tunggal (>= Rp 100.000 mendapat 5%) & 2 opsi metode bayar (Tunai, QRIS).
 * Mahasiswa wajib melengkapi inventaris, menambahkan atribut yang dihilangkan
 * (dengan akhiran NPM masing-masing), memperluas slot belanja, membuat diskon
 * bertingkat (10% / 5% / 0%), menambah metode Transfer Bank & Kartu Debit, serta
 * validasi uang bayar kurang.
 */

// Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE sesuai PSR-1 & PSR-12)
const BATAS_MIN_DISKON = 100000;
const TARIF_DISKON_5 = 0.05;
const BIAYA_ADMIN_TUNAI = 0;
const BIAYA_ADMIN_QRIS = 1000;

/**
 * Titik masuk utama program kasir prosedural Versi 1c40.
 */
function main(): void
{
    // ========================================================================
    // 0. WATERMARKING IDENTITAS MAHASISWA & PENGEMBANG (ATURAN 12)
    // ========================================================================
    // Variabel template identitas resmi untuk Header & Footer terminal
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1c40";

    // ========================================================================
    // 1. MASTER DATA INVENTARIS (ARRAY 2-DIMENSI HOMOGEN)
    // ========================================================================
    // Array Teks: 3 baris produk x 4 kolom atribut dasar
    // Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
    // (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
    $barangString = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ];

    // Array Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
    $barangInt = [
        [75000],
        [18000],
        [28000],
    ];

    // ========================================================================
    // 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
    // ========================================================================
    // Padanan cout << ... << endl; pada C++ memakai echo dengan "\n" eksplisit
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR " . $versiProgram . " (EDISI PHP)\n";
    echo "Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja\n";
    echo "Pengembang / Kasir Resmi : " . $namaPengembang . "\n";
    echo "======================================================================\n";
    echo "[IDENTITAS MAHASISWA]\n";
    echo "Kelas : " . $kelasMahasiswa . "\n";
    echo "NPM   : " . $npmMahasiswa . "\n";
    echo "Nama  : " . $namaMahasiswa . "\n";
    echo "======================================================================\n";

    // ========================================================================
    // 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
    // ========================================================================
    // Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
    // array diakses manual via indeks [0], [1], dan [2].
    echo "\nDAFTAR PRODUK PILIHAN DI ETALASE:\n";
    echo "1. [" . $barangString[0][0] . "] " . $barangString[0][1]
        . " (" . $barangString[0][2] . ") [" . $barangString[0][3]
        . "] - Rp " . $barangInt[0][0] . "\n";
    echo "2. [" . $barangString[1][0] . "] " . $barangString[1][1]
        . " (" . $barangString[1][2] . ") [" . $barangString[1][3]
        . "] - Rp " . $barangInt[1][0] . "\n";
    echo "3. [" . $barangString[2][0] . "] " . $barangString[2][1]
        . " (" . $barangString[2][2] . ") [" . $barangString[2][3]
        . "] - Rp " . $barangInt[2][0] . "\n";
    echo "======================================================================\n";

    // ========================================================================
    // 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
    // ========================================================================
    echo "\n[MEMULAI PENGISIAN KERANJANG BELANJA]\n";

    // --- Slot Belanja 1 ---
    $pilihanKode1 = "B001"; // Simulasi input non-interaktif: Beras Maknyuss
    $qty1         = 2;      // Membeli 2 item

    $nama1  = "Barang Tidak Ditemukan";
    $merk1  = "-";
    $harga1 = 0;

    if ($pilihanKode1 === $barangString[0][0]) {
        $nama1  = $barangString[0][1];
        $merk1  = $barangString[0][2];
        $harga1 = $barangInt[0][0];
    } elseif ($pilihanKode1 === $barangString[1][0]) {
        $nama1  = $barangString[1][1];
        $merk1  = $barangString[1][2];
        $harga1 = $barangInt[1][0];
    } elseif ($pilihanKode1 === $barangString[2][0]) {
        $nama1  = $barangString[2][1];
        $merk1  = $barangString[2][2];
        $harga1 = $barangInt[2][0];
    }

    $subtotal1 = $qty1 * $harga1; // 2 * 75000 = 150000

    echo "--- Slot Belanja 1 Ditambahkan ---\n";
    echo "Item     : [" . $pilihanKode1 . "] " . $nama1 . " (" . $merk1 . ")\n";
    echo "Harga    : Rp " . $harga1 . "\n";
    echo "Kuantitas: " . $qty1 . "\n";
    echo "Subtotal : Rp " . $subtotal1 . "\n";

    // --- Slot Belanja 2 ---
    $pilihanKode2 = "B002"; // Simulasi input non-interaktif: Gula Pasir
    $qty2         = 3;      // Membeli 3 item

    $nama2  = "Barang Tidak Ditemukan";
    $merk2  = "-";
    $harga2 = 0;

    if ($pilihanKode2 === $barangString[0][0]) {
        $nama2  = $barangString[0][1];
        $merk2  = $barangString[0][2];
        $harga2 = $barangInt[0][0];
    } elseif ($pilihanKode2 === $barangString[1][0]) {
        $nama2  = $barangString[1][1];
        $merk2  = $barangString[1][2];
        $harga2 = $barangInt[1][0];
    } elseif ($pilihanKode2 === $barangString[2][0]) {
        $nama2  = $barangString[2][1];
        $merk2  = $barangString[2][2];
        $harga2 = $barangInt[2][0];
    }

    $subtotal2 = $qty2 * $harga2; // 3 * 18000 = 54000

    echo "\n--- Slot Belanja 2 Ditambahkan ---\n";
    echo "Item     : [" . $pilihanKode2 . "] " . $nama2 . " (" . $merk2 . ")\n";
    echo "Harga    : Rp " . $harga2 . "\n";
    echo "Kuantitas: " . $qty2 . "\n";
    echo "Subtotal : Rp " . $subtotal2 . "\n";

    // ========================================================================
    // 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
    // ========================================================================
    // Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
    // batas minimum (range >= 100.000), sistem langsung memotong 5%.
    $totalBelanjaKotor = $subtotal1 + $subtotal2; // 150000 + 54000 = 204000
    $persenDiskon      = 0.0;

    if ($totalBelanjaKotor >= BATAS_MIN_DISKON) {
        $persenDiskon = TARIF_DISKON_5;
    } else {
        $persenDiskon = 0.0;
    }

    // [BARU 1c40 - Aturan 21] round() membulatkan hasil float ke bilangan terdekat sebelum casting (int)
    $nominalDiskon      = (int) round($totalBelanjaKotor * $persenDiskon);
    $totalSetelahDiskon = $totalBelanjaKotor - $nominalDiskon; // 204000 - 10200 = 193800

    // ========================================================================
    // 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (SWITCH-CASE)
    // ========================================================================
    // Mengapa pakai switch-case, bukan if-else? Karena opsi metode bayar
    // berupa pilihan angka pasti/diskrit (1 atau 2), mirip tombol mesin kasir.
    $metodePembayaran = 2; // Simulasi pelanggan memilih metode 2 (QRIS)
    $namaMetode       = "";
    $biayaAdmin       = 0;

    switch ($metodePembayaran) { // [BARU 1c40 - Aturan 21] Percabangan multi-arah berdasarkan nilai diskrit
        case 1:                  // [BARU 1c40 - Aturan 21] Cabang opsi 1: pembayaran tunai bebas biaya layanan
            $namaMetode = "Tunai (Cash)";
            $biayaAdmin = BIAYA_ADMIN_TUNAI;
            break;               // [BARU 1c40 - Aturan 21] Menghentikan switch agar eksekusi tidak bocor ke case berikutnya
        case 2:
            $namaMetode = "QRIS (Dompet Digital)";
            $biayaAdmin = BIAYA_ADMIN_QRIS;
            break;
        default:                 // [BARU 1c40 - Aturan 21] Penangkap opsi tak dikenal (fallback aman)
            $namaMetode = "Metode Tidak Valid";
            $biayaAdmin = 0;
            break;
    }

    // ========================================================================
    // 7. KALKULASI TOTAL TAGIHAN AKHIR (GRAND TOTAL) & UANG KEMBALIAN
    // ========================================================================
    $totalTagihanAkhir = $totalSetelahDiskon + $biayaAdmin; // 193800 + 1000 = 194800
    $uangBayar         = 200000;                            // Simulasi uang diterima dari pelanggan
    $uangKembalian     = $uangBayar - $totalTagihanAkhir;   // 200000 - 194800 = 5200

    // ========================================================================
    // 8. CETAK STRUK BELANJA LENGKAP & FOOTER IDENTITAS (ATURAN 12)
    // ========================================================================
    $persenTampil = (int) round($persenDiskon * 100);

    echo "\n======================================================================\n";
    echo "            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              \n";
    echo "======================================================================\n";
    echo "Kasir : " . $namaPengembang . "\n";
    echo "----------------------------------------------------------------------\n";
    echo "1. " . $nama1 . " (" . $merk1 . ")\n";
    echo "   " . $qty1 . " x Rp " . $harga1 . " = Rp " . $subtotal1 . "\n";
    echo "2. " . $nama2 . " (" . $merk2 . ")\n";
    echo "   " . $qty2 . " x Rp " . $harga2 . " = Rp " . $subtotal2 . "\n";
    echo "----------------------------------------------------------------------\n";
    echo "TOTAL BELANJA KOTOR       : Rp " . $totalBelanjaKotor . "\n";
    echo "POTONGAN DISKON (" . $persenTampil . "%)      : -Rp " . $nominalDiskon . "\n";
    echo "TOTAL SETELAH DISKON      : Rp " . $totalSetelahDiskon . "\n";
    echo "METODE PEMBAYARAN         : " . $namaMetode . "\n";
    echo "BIAYA LAYANAN / ADMIN     : +Rp " . $biayaAdmin . "\n";
    echo "----------------------------------------------------------------------\n";
    echo "TOTAL TAGIHAN AKHIR       : Rp " . $totalTagihanAkhir . "\n";
    echo "UANG DITERIMA             : Rp " . $uangBayar . "\n";
    echo "UANG KEMBALIAN            : Rp " . $uangKembalian . "\n";
    echo "======================================================================\n";
    echo "Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    echo "======================================================================\n";
    echo "[VERIFIKASI TUGAS MAHASISWA]\n";
    echo "Program diselesaikan oleh : " . $namaMahasiswa . "\n";
    echo "NPM                       : " . $npmMahasiswa . "\n";
    echo "Kelas                     : " . $kelasMahasiswa . "\n";
    echo "Versi Program             : " . $versiProgram . "\n";
    echo "Pengembang Baseline       : " . $namaPengembang . "\n";
    echo "======================================================================\n";
}

main();

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi konstanta tarif bisnis & identitas Aturan 12
      ├──> Inisialisasi array 2D $barangString & $barangInt (3 produk)
      ├──> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
      ├──> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
      ├──> [Slot 1] Cocokkan B001 -> qty1=2 x 75000 = subtotal1 (150000)
      ├──> [Slot 2] Cocokkan B002 -> qty2=3 x 18000 = subtotal2 (54000)
      ├──> Akumulasi $totalBelanjaKotor = 204000
      ├──> [if-else] Cek >= 100000 -> $persenDiskon = 0.05 -> $nominalDiskon = 10200
      ├──> $totalSetelahDiskon = 193800
      ├──> [switch-case] Metode 2 (QRIS) -> $biayaAdmin = 1000
      ├──> $totalTagihanAkhir = 194800 -> $uangKembalian = 200000 - 194800 = 5200
      ├──> Cetak Struk Belanja & Footer Verifikasi Identitas
      └──> [Selesai main()]

 2. DEEP-DIVE FITUR BARU & PEMBEDA BAHASA (ATURAN 21 & 13):
    a) Fungsi Bawaan round() & Type Casting (int):
       - Tidak seperti C++ yang memerlukan header <cmath> dan static_cast<int>(),
         PHP menyediakan fungsi round() secara bawaan di core engine.
       - Cara kerja di memori: Perkalian int * float menghasilkan nilai bertipe
         float (IEEE 754 64-bit). Karena bilangan desimal seperti 0.05 tidak
         selalu eksak di biner, konversi langsung (int) bisa meleset 1 rupiah
         (misal 10199.9999998 terpotong menjadi 10199). Fungsi round() default
         PHP memakai mode PHP_ROUND_HALF_UP sehingga selaras dengan std::round()
         C++, lalu (int) mengonversinya menjadi integer murni.
    b) Perbandingan switch-case PHP vs C++:
       - Sintaks switch ($variabel) { case ...: break; default: break; } di PHP
         identik dengan C++, namun secara internal switch PHP memakai loose
         comparison (==), sedangkan di dalam blok if kita memakai strict
         comparison (===) untuk pencocokan kode string SKU agar lebih aman.
    c) Konsistensi EOL "\n" (LF) vs PHP_EOL:
       - Penggunaan "\n" eksplisit pada echo memastikan keluaran terminal dan
         berkas selalu konsisten memakai LF (\n) lintas Windows/Linux, sehingga
         identik byte-for-byte dengan baseline C++ di lingkungan uji.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa menulis 'break;' di akhir cabang 'case' pada switch-case! Akibatnya
      terjadi fall-through: case 1 ikut mengeksekusi case 2 dan menimpa nilai
      $biayaAdmin menjadi 1000 padahal pelanggan memilih pembayaran Tunai.
    - Lupa menulis tanda '$' di depan nama variabel PHP (misal menulis
      namaMetode alih-alih $namaMetode) atau salah memakai '+' alih-alih '.'
      untuk menyambung teks (di PHP, '+' khusus penjumlahan angka!).
    - Menulis keyword konstanta 'const' di dalam blok function main(): di PHP,
      'const' hanya valid di level file/class, bukan di dalam fungsi lokal.
    - Lupa mengganti placeholder $namaMahasiswa, $npmMahasiswa, dan
      $kelasMahasiswa saat mengumpulkan tugas.
 ============================================================================
*/
