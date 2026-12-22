<?php
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21 (PHP 8.4 CLI)
 * ============================================================================
 * Deskripsi Program:
 * Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
 * Persistence Architecture) berbasis Paradigma Prosedural Modular + Array
 * Paralel (BELUM menggunakan Class OOP).
 *
 * Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
 * 1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
 *    Selain meng-append log transaksi ke 'riwayat_transaksi.csv', setiap sesi
 *    transaksi lunas kini otomatis mengekspor nota resmi individual ke berkas
 *    teks terformat 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
 * 2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
 *    Menggunakan fungsi sprintf("TRX261117-%03d", $noTransaksi) yang bersih
 *    dan terisolasi (padanan std::ostringstream + std::setfill('0') +
 *    std::setw(3) pada C++), tanpa risiko kebocoran manipulator stream.
 * 3. Mode Truncate & Binary EOL Konsisten ("wb" dengan "\n"):
 *    Memastikan berkas struk baru selalu bersih (menimpa jika ID sama) dan
 *    menggunakan akhiran baris '\n' (LF) murni lintas sistem operasi, identik
 *    byte-for-byte dengan C++ (ios::trunc | ios::binary).
 * 4. Missing Code Method (Aturan 9):
 *    Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
 *    (BRG08, BRG17, BRG01, BRG20) tanpa atribut satuan.
 * 5. Arsitektur Clean Main (<= 35 baris non-komentar):
 *    Fungsi main() tetap ringkas dan hanya mengorkestrasi alur tingkat tinggi.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name : Program_Kasir_2b21.php (konvensi penamaan modul kasus proyek)
 * - Functions : camelCase (contoh: eksporStrukKeBerkas, buatNamaBerkasStruk)
 * - Constants : UPPER_SNAKE_CASE (contoh: KAPASITAS_MAX)
 * - Variables : $camelCase (contoh: $totalPelanggan, $totalOmset, $namaBerkas)
 * Standar ini selaras dengan PHP-FIG PSR-1 & PSR-12 Coding Standards.
 *
 * Kompromi Penamaan Konstanta Identitas Template (Aturan 12 vs Aturan 4.3):
 * Sesuai PSR-1, konstanta global memakai UPPER_SNAKE_CASE. Namun khusus 5
 * variabel identitas template Aturan 12 ($namaPengembang, $namaMahasiswa,
 * $npmMahasiswa, $kelasMahasiswa, $versiProgram), digunakan camelCase agar
 * seragam lintas bahasa dan langsung dikenali oleh mahasiswa praktikum.
 *
 * Komparasi Paradigma dengan C++ (Aturan 13):
 * Di PHP CLI kita langsung menulis fungsi prosedural (`function ...`) dan
 * array dinamis tanpa membungkusnya ke dalam Class OOP. Berbeda dengan C++
 * yang *statically typed*, PHP bersifat *dynamically typed* dan setiap nama
 * variabel wajib diawali tanda `$`. Untuk output layar, `echo` di PHP adalah
 * padanan langsung dari `cout <<` di C++.
 * ============================================================================
 */

// ============================================================================
// IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
// ============================================================================
$namaPengembang = "Rakhmat Dedi G";
$namaMahasiswa  = "Budi Santoso";
$npmMahasiswa   = "22081010099";
$kelasMahasiswa = "IF-26-PBO";
$versiProgram   = "Versi 2b21";

// Buffer token stdin untuk meniru perilaku pembacaan angka `cin >>` pada C++
$bufferTokenStdin = [];

// ============================================================================
// BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
// ============================================================================

function cetakGarisPemisah(string $karakter, int $panjang): void
{
    // str_repeat() langsung mengulang karakter tanpa perlu loop for seperti di C++
    echo str_repeat($karakter, $panjang) . "\n";
}

function tampilkanHeaderProgram(): void
{
    global $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram;

    cetakGarisPemisah("=", 80);
    // `echo` di PHP adalah padanan langsung dari `cout <<` pada C++
    echo "     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (" . $versiProgram . ")      \n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n";
    echo "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n";
    cetakGarisPemisah("-", 80);
    echo "   Pengembang : " . $namaPengembang . "\n";
    echo "   Mahasiswa  : " . $namaMahasiswa . "\n";
    echo "   NPM        : " . $npmMahasiswa . "\n";
    echo "   Kelas      : " . $kelasMahasiswa . "\n";
    echo "   Versi      : " . $versiProgram . "\n";
    cetakGarisPemisah("=", 80);
}

function tampilkanFooterProgram(): void
{
    global $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram;

    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI (" . $versiProgram . ")     \n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n";
    echo "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n";
    cetakGarisPemisah("-", 80);
    echo "   Pengembang : " . $namaPengembang . "\n";
    echo "   Mahasiswa  : " . $namaMahasiswa . "\n";
    echo "   NPM        : " . $npmMahasiswa . "\n";
    echo "   Kelas      : " . $kelasMahasiswa . "\n";
    echo "   Versi      : " . $versiProgram . "\n";
    cetakGarisPemisah("=", 80);
}

function dapatkanWaktuSistem(): string
{
    // Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
    return "17-11-2026 10:30:00";
}

function formatRupiah(int $nominal): string
{
    // Mengubah angka bulat menjadi format mata uang Indonesia bertitik (50000 -> "Rp 50.000")
    $strNominal = (string) $nominal;
    $panjang = strlen($strNominal);
    $hasil = "";
    $hitung = 0;

    for ($i = $panjang - 1; $i >= 0; $i--) {
        $hasil = $strNominal[$i] . $hasil;
        $hitung++;
        if ($hitung % 3 === 0 && $i > 0) {
            $hasil = "." . $hasil;
        }
    }
    return "Rp " . $hasil;
}

function formatKodeTransaksi(int $noTransaksi): string
{
    // sprintf("%03d") memberi zero-padding 3 digit (1 -> 001), setara setfill('0') + setw(3) C++
    return sprintf("TRX261117-%03d", $noTransaksi);
}

function buatNamaBerkasStruk(int $noTransaksi): string
{
    // Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
    return "struk_" . formatKodeTransaksi($noTransaksi) . ".txt";
}

/**
 * Membaca satu token integer dari STDIN menggunakan fgets(STDIN).
 * Mengembalikan pasangan [nilaiIntAtauNull, statusEofBool] mirip perilaku `cin >> int` C++.
 */
function bacaTokenIntStdin(): array
{
    global $bufferTokenStdin;

    while (count($bufferTokenStdin) === 0) {
        $baris = fgets(STDIN);
        if ($baris === false) {
            return [null, true];
        }
        $barisBersih = trim($baris);
        if ($barisBersih !== "") {
            $potongan = preg_split('/\s+/', $barisBersih);
            if ($potongan !== false) {
                foreach ($potongan as $item) {
                    $bufferTokenStdin[] = $item;
                }
            }
        }
    }

    $token = array_shift($bufferTokenStdin);
    if (preg_match('/^-?\d+$/', $token) === 1) {
        return [(int) $token, false];
    }

    // Jika input non-numerik, bersihkan sisa baris agar setara getline(cin, junk) di C++
    $bufferTokenStdin = [];
    return [null, false];
}

// ============================================================================
// BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT STREAM - INGESTI)
// ============================================================================

function muatKatalogDariCSV(
    string $namaBerkas,
    array &$kode,
    array &$nama,
    array &$kategori,
    array &$harga,
    array &$stok,
    int $kapasitasMaksimal
): int {
    echo "[INFO SISTEM] Membuka berkas master: " . $namaBerkas . " ...\n";

    if (!file_exists($namaBerkas)) {
        echo "[GALAT FATAL] Berkas '" . $namaBerkas . "' tidak ditemukan atau tidak dapat dibuka!\n";
        return -1;
    }

    $berkas = @fopen($namaBerkas, "rb"); // Membuka aliran baca berkas (padanan std::ifstream C++)
    if ($berkas === false) {
        echo "[GALAT FATAL] Berkas '" . $namaBerkas . "' tidak ditemukan atau tidak dapat dibuka!\n";
        return -1;
    }

    $barisHeader = fgets($berkas);
    if ($barisHeader === false) {
        echo "[PERINGATAN] Berkas master kosong tanpa konten!\n";
        fclose($berkas);
        return 0;
    }

    $jumlah = 0;
    while ($jumlah < $kapasitasMaksimal && ($baris = fgets($berkas)) !== false) {
        $barisBersih = trim($baris);
        if ($barisBersih === "") {
            continue;
        }

        $kolom = explode(",", $barisBersih);
        if (count($kolom) >= 5) {
            $kode[]     = trim($kolom[0]);
            $nama[]     = trim($kolom[1]);
            $kategori[] = trim($kolom[2]);
            $harga[]    = (int) trim($kolom[3]);
            $stok[]     = (int) trim($kolom[4]);
            $jumlah++;
        }
    }

    fclose($berkas);
    echo "[INFO SISTEM] Berhasil memuat " . $jumlah . " produk aktif ke dalam memori kerja (RAM).\n";
    return $jumlah;
}

// ============================================================================
// BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
// ============================================================================

function catatRiwayatTransaksiKeCSV(
    string $namaBerkas,
    int $noTransaksi,
    string $waktu,
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    array $keranjangIndeks,
    array $keranjangQty,
    array $keranjangSubtotal,
    int $jumlahItem,
    int $totalTagihan,
    int $uangBayar,
    int $kembalian
): void {
    // Cek dulu apakah berkas sudah ada agar baris header CSV tidak ditulis dua kali
    $berkasSudahAda = file_exists($namaBerkas);

    // Mode "ab" = append binary (setara ios::app | ios::binary C++) agar EOL tetap "\n" murni
    $berkas = @fopen($namaBerkas, "ab");
    if ($berkas === false) {
        echo "[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '" . $namaBerkas . "' untuk penulisan!\n";
        return;
    }

    if (!$berkasSudahAda) {
        fwrite(
            $berkas,
            "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n"
        );
    }

    for ($i = 0; $i < $jumlahItem; $i++) {
        $idx = $keranjangIndeks[$i];
        $barisCsv = $noTransaksi . ","
            . $waktu . ","
            . $kode[$idx] . ","
            . $nama[$idx] . ","
            . $kategori[$idx] . ","
            . $keranjangQty[$i] . ","
            . $harga[$idx] . ","
            . $keranjangSubtotal[$i] . ","
            . $totalTagihan . ","
            . $uangBayar . ","
            . $kembalian . "\n";
        fwrite($berkas, $barisCsv);
    }

    fflush($berkas);
    fclose($berkas);
    echo "[INFO SISTEM] Riwayat transaksi #" . $noTransaksi . " berhasil disimpan permanen ke berkas '" . $namaBerkas . "'.\n";
}

function eksporStrukKeBerkas(
    string $namaBerkasStruk,
    int $noTransaksi,
    string $waktuTransaksi,
    array $nama,
    array $harga,
    array $keranjangIndeks,
    array $keranjangQty,
    array $keranjangSubtotal,
    int $jumlahItemKeranjang,
    int $totalKotor,
    int $diskon,
    int $totalBersih,
    int $uangBayar,
    int $kembalian
): void {
    global $namaMahasiswa, $kelasMahasiswa;

    // Mode "wb" menimpa berkas lama dan menjaga EOL '\n' murni (padanan ios::trunc | ios::binary C++)
    $berkas = @fopen($namaBerkasStruk, "wb");
    if ($berkas === false) {
        echo "[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '" . $namaBerkasStruk . "'!\n";
        return;
    }

    $kodeTransaksi = formatKodeTransaksi($noTransaksi);

    fwrite($berkas, "================================================================================\n");
    fwrite($berkas, "                          NOTA RESMI STRUK BELANJA                              \n");
    fwrite($berkas, "                            WARUNG MAKMUR JAYA                                  \n");
    fwrite($berkas, "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n");
    fwrite($berkas, "--------------------------------------------------------------------------------\n");
    fwrite($berkas, sprintf("%-20s: %s WIB\n", "Waktu Transaksi", $waktuTransaksi));
    fwrite($berkas, sprintf("%-20s: %s\n", "No. Transaksi", $kodeTransaksi));
    fwrite($berkas, sprintf("%-20s: %s (%s)\n", "Kasir Bertugas", $namaMahasiswa, $kelasMahasiswa));
    fwrite($berkas, "--------------------------------------------------------------------------------\n");
    fwrite($berkas, "Rincian Belanja:\n");

    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndeks[$i];
        $detailQtyHarga = "   " . $keranjangQty[$i] . " x " . formatRupiah($harga[$idx]);
        fwrite($berkas, ($i + 1) . ". " . $nama[$idx] . "\n");
        fwrite($berkas, sprintf("%-41s= %s\n", $detailQtyHarga, formatRupiah($keranjangSubtotal[$i])));
    }

    fwrite($berkas, "--------------------------------------------------------------------------------\n");
    fwrite($berkas, sprintf("%-41s: %s\n", "Total Belanja Kotor", formatRupiah($totalKotor)));
    fwrite($berkas, sprintf("%-41s: %s\n", "Total Potongan Diskon", formatRupiah($diskon)));
    fwrite($berkas, sprintf("%-41s: %s\n", "TOTAL TAGIHAN BERSIH", formatRupiah($totalBersih)));
    fwrite($berkas, sprintf("%-41s: %s\n", "Uang Tunai Diterima", formatRupiah($uangBayar)));
    fwrite($berkas, sprintf("%-41s: %s\n", "Uang Kembalian Tunai", formatRupiah($kembalian)));
    fwrite($berkas, "================================================================================\n");
    fwrite($berkas, "   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
    fwrite($berkas, "   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
    fwrite($berkas, "   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
    fwrite($berkas, "================================================================================\n");

    fflush($berkas);
    fclose($berkas);
    echo "[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '" . $namaBerkasStruk . "'.\n";
}

// ============================================================================
// BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
// ============================================================================

function tampilkanEtalase(
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    array $stok,
    int $jumlahProduk
): void {
    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "                     KATALOG ETALASE PRODUK TOKO AKTIF                          \n";
    cetakGarisPemisah("-", 80);
    // Specifier '%-Ns' (rata kiri) dan '%14s' (rata kanan) adalah padanan left/right + setw di C++
    echo sprintf("%-5s%-7s%-32s%-15s%-7s%14s\n", "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga Satuan");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < $jumlahProduk; $i++) {
        echo sprintf(
            "%-5d%-7s%-32s%-15s%-7d%14s\n",
            $i + 1,
            $kode[$i],
            $nama[$i],
            $kategori[$i],
            $stok[$i],
            formatRupiah($harga[$i])
        );
    }
    cetakGarisPemisah("-", 80);
}

function isNomorProdukValid(int $nomorPilihan, int $jumlahProduk): bool
{
    return $nomorPilihan >= 0 && $nomorPilihan <= $jumlahProduk;
}

function isStokCukup(int $stokTersedia, int $kuantitasBeli): bool
{
    return $kuantitasBeli <= $stokTersedia;
}

function isUangKurang(int $totalTagihan, int $uangBayar): bool
{
    return $uangBayar < $totalTagihan;
}

function isKonfirmasiValid(int $inputPilihan): bool
{
    return $inputPilihan === 0 || $inputPilihan === 1;
}

function hitungSubtotal(int $hargaSatuan, int $kuantitas): int
{
    return $hargaSatuan * $kuantitas;
}

function hitungKembalian(int $totalTagihan, int $uangBayar): int
{
    return $uangBayar - $totalTagihan;
}

function kurangiStokMaster(array &$stok, array $keranjangIndeks, array $keranjangQty, int $jumlahItemKeranjang): void
{
    // Parameter &$stok memakai reference (&) agar pengurangan stok bertahan di memori pemanggil
    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndeks[$i];
        $stok[$idx] -= $keranjangQty[$i];
    }
}

function konfirmasiLanjutSesi(): bool
{
    while (true) {
        echo "\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ";
        [$inputLanjut, $isEof] = bacaTokenIntStdin();
        if ($isEof) {
            return false;
        }
        if ($inputLanjut === null) {
            echo "[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.\n";
            continue;
        }
        if (isKonfirmasiValid($inputLanjut)) {
            return $inputLanjut === 1;
        }
        echo "[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).\n";
    }
}

// ============================================================================
// BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

function cetakLaporanRekapitulasi(
    int $totalPelanggan,
    int $totalOmset,
    string $waktuPenutupan,
    array $kode,
    array $nama,
    array $stok,
    int $jumlahProduk
): void {
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        \n";
    cetakGarisPemisah("=", 80);
    echo sprintf("%-35s: %s WIB\n", "Waktu Penutupan Kasir", $waktuPenutupan);
    echo sprintf("%-35s: %d Orang\n", "Total Pelanggan Dilayani", $totalPelanggan);
    echo sprintf("%-35s: %s\n", "Total Omset Penjualan", formatRupiah($totalOmset));

    // intdiv() melakukan pembagian bulat seperti operator `/` antar int pada C++
    $rataRata = ($totalPelanggan > 0) ? intdiv($totalOmset, $totalPelanggan) : 0;
    echo sprintf("%-35s: %s\n", "Rata-rata Transaksi", formatRupiah($rataRata));

    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  \n";
    cetakGarisPemisah("-", 80);
    echo sprintf("%-5s%-7s%-35s%-13s%-20s\n", "No", "Kode", "Nama Produk", "Sisa Stok", "Status Gudang");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < $jumlahProduk; $i++) {
        $status = ($stok[$i] <= 10) ? "STOK KRITIS!" : "Stok Aman";
        echo sprintf("%-5d%-7s%-35s%-13s%-20s\n", $i + 1, $kode[$i], $nama[$i], $stok[$i] . " unit", $status);
    }
    cetakGarisPemisah("-", 80);
    echo "Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.\n";
    cetakGarisPemisah("=", 80);
}

// ============================================================================
// BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER SESSION)
// ============================================================================

function cetakStrukKeTerminal(
    int $noPelanggan,
    string $waktuTransaksi,
    array $nama,
    array $harga,
    array $keranjangIndeks,
    array $keranjangQty,
    array $keranjangSubtotal,
    int $jumlahItemKeranjang,
    int $totalTagihanKotor,
    int $nilaiDiskon,
    int $totalTagihanBersih,
    int $uangBayar,
    int $uangKembalian
): void {
    global $namaMahasiswa;

    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                          NOTA RESMI STRUK BELANJA                              \n";
    echo "                            WARUNG MAKMUR JAYA                                  \n";
    echo "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n";
    cetakGarisPemisah("-", 80);
    echo sprintf("%-20s: %s WIB\n", "Waktu Transaksi", $waktuTransaksi);
    echo sprintf("%-20s: #%d\n", "No. Pelanggan", $noPelanggan);
    echo sprintf("%-20s: %s\n", "No. Transaksi", formatKodeTransaksi($noPelanggan));
    echo sprintf("%-20s: %s\n", "Kasir Bertugas", $namaMahasiswa);
    cetakGarisPemisah("-", 80);
    echo "Rincian Belanja:\n";

    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndeks[$i];
        $detailQtyHarga = "   " . $keranjangQty[$i] . " x " . formatRupiah($harga[$idx]);
        echo ($i + 1) . ". " . $nama[$idx] . "\n";
        echo sprintf("%-41s= %s\n", $detailQtyHarga, formatRupiah($keranjangSubtotal[$i]));
    }

    cetakGarisPemisah("-", 80);
    echo sprintf("%-41s: %s\n", "Total Belanja Kotor", formatRupiah($totalTagihanKotor));
    echo sprintf("%-41s: %s\n", "Total Potongan Diskon", formatRupiah($nilaiDiskon));
    echo sprintf("%-41s: %s\n", "TOTAL TAGIHAN BERSIH", formatRupiah($totalTagihanBersih));
    echo sprintf("%-41s: %s\n", "Uang Tunai Diterima", formatRupiah($uangBayar));
    echo sprintf("%-41s: %s\n", "Uang Kembalian Tunai", formatRupiah($uangKembalian));
    cetakGarisPemisah("=", 80);
    echo "   Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    echo "   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n";
    cetakGarisPemisah("=", 80);
}

function layaniTransaksiPelanggan(
    int $noPelanggan,
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    array &$stok,
    int $jumlahMaster
): int {
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                SESI TRANSAKSI KASIR - PELANGGAN #" . $noPelanggan . "\n";
    cetakGarisPemisah("=", 80);

    $keranjangIndeks = [];
    $keranjangQty = [];
    $keranjangSubtotal = [];

    while (true) {
        tampilkanEtalase($kode, $nama, $kategori, $harga, $stok, $jumlahMaster);

        echo "\n>>> Masukkan Nomor Produk Pilihan (1-" . $jumlahMaster . ", atau 0 untuk Selesai Belanja): ";
        [$pilihanNomor, $isEof] = bacaTokenIntStdin();
        if ($isEof) {
            return 0;
        }
        if ($pilihanNomor === null) {
            echo "[PERINGATAN] Masukan harus berupa angka numerik!\n";
            continue;
        }

        if (!isNomorProdukValid($pilihanNomor, $jumlahMaster)) {
            echo "[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.\n";
            continue;
        }

        if ($pilihanNomor === 0) {
            if (count($keranjangIndeks) === 0) {
                echo "[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.\n";
                continue;
            }
            break; // Konsumen selesai memilih barang, lanjut ke tahap pembayaran
        }

        $idxBarang = $pilihanNomor - 1;
        echo "    Nama Barang Dipilih : " . $nama[$idxBarang] . "\n";
        echo "    Harga Satuan        : " . formatRupiah($harga[$idxBarang]) . "\n";
        echo "    Stok Tersedia       : " . $stok[$idxBarang] . " unit\n";

        if ($stok[$idxBarang] <= 0) {
            echo "[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.\n";
            continue;
        }

        while (true) {
            echo ">>> Masukkan Jumlah Kuantitas Beli: ";
            [$qtyBeli, $isEof] = bacaTokenIntStdin();
            if ($isEof) {
                return 0;
            }
            if ($qtyBeli === null) {
                echo "[PERINGATAN] Kuantitas harus berupa angka numerik positif!\n";
                continue;
            }
            if ($qtyBeli <= 0) {
                echo "[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.\n";
                continue;
            }
            if (!isStokCukup($stok[$idxBarang], $qtyBeli)) {
                echo "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " . $stok[$idxBarang] . " unit. Silakan ulangi.\n";
                continue;
            }
            break;
        }

        $keranjangIndeks[]   = $idxBarang;
        $keranjangQty[]      = $qtyBeli;
        $keranjangSubtotal[] = hitungSubtotal($harga[$idxBarang], $qtyBeli);

        echo "    [OK] " . $qtyBeli . " unit " . $nama[$idxBarang] . " berhasil dimasukkan ke keranjang.\n";
    }

    $jumlahItemKeranjang = count($keranjangIndeks);
    $totalTagihanKotor = array_sum($keranjangSubtotal);
    $nilaiDiskon = 0;
    $totalTagihanBersih = $totalTagihanKotor - $nilaiDiskon;

    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "                    TOTAL TAGIHAN PEMBELIAN: " . formatRupiah($totalTagihanBersih) . "\n";
    cetakGarisPemisah("-", 80);

    do {
        echo ">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ";
        [$uangBayar, $isEof] = bacaTokenIntStdin();
        if ($isEof) {
            return 0;
        }
        if ($uangBayar === null) {
            echo "[PERINGATAN] Masukan nominal pembayaran harus berupa angka!\n";
            $uangBayar = 0;
            continue;
        }
        if (isUangKurang($totalTagihanBersih, $uangBayar)) {
            $selisihKurang = $totalTagihanBersih - $uangBayar;
            echo "[PERINGATAN] Uang pembayaran tidak mencukupi!\n";
            echo "Kekurangan Uang : " . formatRupiah($selisihKurang) . ". Silakan masukkan nominal yang cukup.\n";
        }
    } while (isUangKurang($totalTagihanBersih, $uangBayar));

    $uangKembalian = hitungKembalian($totalTagihanBersih, $uangBayar);
    kurangiStokMaster($stok, $keranjangIndeks, $keranjangQty, $jumlahItemKeranjang);

    $waktuTransaksi = dapatkanWaktuSistem();
    cetakStrukKeTerminal(
        $noPelanggan, $waktuTransaksi, $nama, $harga, $keranjangIndeks, $keranjangQty,
        $keranjangSubtotal, $jumlahItemKeranjang, $totalTagihanKotor, $nilaiDiskon,
        $totalTagihanBersih, $uangBayar, $uangKembalian
    );

    // Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
    catatRiwayatTransaksiKeCSV(
        "riwayat_transaksi.csv", $noPelanggan, $waktuTransaksi, $kode, $nama, $kategori, $harga,
        $keranjangIndeks, $keranjangQty, $keranjangSubtotal, $jumlahItemKeranjang,
        $totalTagihanBersih, $uangBayar, $uangKembalian
    );

    $namaBerkasStruk = buatNamaBerkasStruk($noPelanggan);
    eksporStrukKeBerkas(
        $namaBerkasStruk, $noPelanggan, $waktuTransaksi, $nama, $harga, $keranjangIndeks,
        $keranjangQty, $keranjangSubtotal, $jumlahItemKeranjang, $totalTagihanKotor,
        $nilaiDiskon, $totalTagihanBersih, $uangBayar, $uangKembalian
    );

    return $totalTagihanBersih;
}

// ============================================================================
// BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ARSITEKTUR ORKESTRATOR TINGKAT TINGGI)
// ============================================================================

function main(): void
{
    $KAPASITAS_MAX = 50;
    $kode = $nama = $kategori = $harga = $stok = [];

    tampilkanHeaderProgram();

    $jumlahMaster = muatKatalogDariCSV("katalog_master.csv", $kode, $nama, $kategori, $harga, $stok, $KAPASITAS_MAX);
    if ($jumlahMaster <= 0) {
        echo "[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!\n";
        tampilkanFooterProgram();
        exit(1); // Keluar dengan kode error 1 (padanan `return 1;` pada main() C++)
    }

    $totalPelanggan = 0;
    $totalOmset = 0;
    do {
        $totalPelanggan++;
        $totalOmset += layaniTransaksiPelanggan($totalPelanggan, $kode, $nama, $kategori, $harga, $stok, $jumlahMaster);
    } while (konfirmasiLanjutSesi());

    cetakLaporanRekapitulasi($totalPelanggan, $totalOmset, dapatkanWaktuSistem(), $kode, $nama, $stok, $jumlahMaster);
    tampilkanFooterProgram();
}

main();

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan 5 array paralel kosong ($kode, $nama, $kategori,
 *      $harga, $stok) dan mencetak spanduk identitas via tampilkanHeaderProgram().
 *    - muatKatalogDariCSV("katalog_master.csv", ...) mengisi data 4 produk
 *      contoh dosen (BRG08, BRG17, BRG01, BRG20) melalui pass-by-reference (&).
 *      Jika berkas hilang atau kosong, tampilkanFooterProgram() dipanggil lalu
 *      skrip keluar dengan exit(1).
 *    - Loop sesi kasir (do-while) memanggil layaniTransaksiPelanggan():
 *      * Menampilkan etalase, memvalidasi nomor menu, stok, dan kuantitas.
 *      * Menjaga pembayaran tunai hingga nominal >= total tagihan.
 *      * Memutasi $stok di RAM, mencetak nota ke terminal, lalu menjalankan Dual
 *        Persistence: append ke 'riwayat_transaksi.csv' dan ekspor nota tunggal
 *        ke 'struk_TRX261117-00N.txt'.
 *    - Setelah kasir memilih tutup shift (0), cetakLaporanRekapitulasi() dan
 *      tampilkanFooterProgram() dicetak sebelum program berakhir normal.
 *
 * 2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21):
 *    - sprintf("TRX261117-%03d", $noTransaksi):
 *      Fungsi format string di PHP yang langsung menghasilkan string baru tanpa
 *      mengubah state global I/O stream. Specifier `%03d` mengisi nol di depan
 *      angka (1 -> "001"), setara std::ostringstream + setfill('0') + setw(3).
 *    - Mode File "wb" & "ab" + Akhiran "\n" Eksplisit:
 *      Huruf 'b' (binary mode) pada fopen() memastikan Windows tidak mengubah
 *      '\n' menjadi '\r\n' (CRLF). Mode "wb" melakukan truncate/timpa berkas
 *      struk tunggal, sedangkan "ab" melakukan append log CSV tanpa menghapus
 *      transaksi pelanggan sebelumnya—menghasilkan file LF murni tanpa BOM.
 *    - fgets(STDIN) untuk Input Terminal CLI:
 *      Membaca baris input dari aliran STDIN standar secara aman di PHP CLI,
 *      dan mengembalikan boolean `false` ketika aliran masukan mencapai EOF.
 *    - Pass-by-Reference (`&$stok`) pada Fungsi PHP:
 *      Berbeda dengan array C++ yang otomatis diteruskan sebagai pointer alamat
 *      memori, array di PHP bersifat copy-on-write (pass-by-value). Oleh sebab
 *      itu, parameter array yang perlu dimodifikasi wajib memakai tanda `&`.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa menambahkan `&` pada parameter `&$stok` di kurangiStokMaster() atau
 *      layaniTransaksiPelanggan(), sehingga stok tampak tidak berkurang di sesi
 *      pelanggan berikutnya maupun pada audit sisa stok akhir shift.
 *    - Menggunakan PHP_EOL alih-alih "\n" saat menulis file di Windows, yang
 *      membuat berkas output berakhiran CRLF sehingga gagal uji parity byte.
 *    - Memakai operator `/` biasa untuk rata-rata transaksi alih-alih `intdiv()`,
 *      yang di PHP bisa menghasilkan bilangan desimal (float).
 *    - Mengakses variabel global di dalam `function` tanpa deklarasi `global`.
 * ============================================================================
 */
