<?php
declare(strict_types=1);

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : PHP 8.4 CLI (Prosedural Modular - Komparasi C++ Baseline)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Web & Backend Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a30 (EVOLUSI DARI VERSI 2a21):
 * Pada Versi 2a21, validasi sudah dipisahkan ke fungsi predikat boolean.
 * Namun fungsi main() masih "gemuk" (bloated main) karena menampung detail
 * perulangan keranjang, pembayaran, pencetakan struk, dan rekapitulasi shift.
 * Pada Versi 2a30, kita menerapkan prinsip industri CLEAN MAIN ARCHITECTURE
 * dan Separation of Concerns (SoC):
 * 1. Fungsi Orkestrasi Sesi Mandiri:
 *    - layaniTransaksiPelanggan(...) : int
 *      Membungkus seluruh siklus belanja 1 pelanggan (tampil etalase, input
 *      keranjang dengan predikat guarding, pembayaran tunai, cetak struk) lalu
 *      mengembalikan (return) nominal total tagihan bersih ke main().
 * 2. Prosedur Rekapitulasi Terisolasi:
 *    - cetakLaporanRekapitulasi(...) : void
 *      Memisahkan laporan penutupan shift kasir dari fungsi main().
 * 3. Clean Main Routine (<= 35 Baris):
 *    - Fungsi main() bertindak murni sebagai konduktor tingkat tinggi.
 * 4. Paradigma Prosedural Modular:
 *    - Seluruh solusi masih memakai fungsi bebas dan array di RAM (BELUM
 *      memakai OOP/class/objek atau operasi berkas permanen).
 *
 * NAMING CONVENTIONS & KOMPARASI C++ (PHP-FIG PSR-1/PSR-12 - ATURAN 4.3 & 13):
 * - Standar Resmi PHP (PSR-1 & PSR-12):
 *   * Variabel & fungsi/method memakai camelCase (contoh: hitungSubtotal).
 *   * Konstanta memakai UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER, MAX_KERANJANG).
 *   * Nama Class (mulai Versi 3a) memakai PascalCase / StudlyCaps.
 *   * Berkas murni PHP tidak memakai tag penutup `?>` di akhir file (PSR-12).
 * - Catatan Kompromi Kontrak Identitas (Aturan 12 vs PSR-1):
 *   * Secara konvensi PSR-1, konstanta lazim ditulis UPPER_SNAKE_CASE. Khusus
 *     lima identitas wajib Aturan 12 (namaPengembang, namaMahasiswa,
 *     npmMahasiswa, kelasMahasiswa, versiProgram), penamaan dipertahankan
 *     dalam camelCase agar seragam di seluruh 9 bahasa saat verifikasi.
 * - Perbandingan Sintaks dengan C++:
 *   * C++ memakai cout << ... << endl; sedangkan PHP memakai echo "...\n";.
 *   * C++ memakai cin >> var; sedangkan PHP CLI membaca baris via fgets(STDIN).
 *   * Seluruh variabel di PHP diawali tanda `$` (sigil) dan array PHP bersifat
 *     dinamis tanpa deklarasi ukuran tetap seperti array statis C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Program contoh dosen ini memuat tepat 4 produk acak non-sekuensial:
 *   1. BRG09 - Kopi Bubuk Robusta Lampung 250 g (Rp 22500)
 *   2. BRG12 - Mie Instan Goreng Spesial 85 g   (Rp 3500)
 *   3. BRG01 - Beras Ramos Pandan Wangi 5 kg    (Rp 72500)
 *   4. BRG16 - Pasta Gigi Herbal                (Rp 12500)
 * - Atribut persediaan gudang dan ukuran kemasan sengaja dihilangkan agar
 *   dilengkapi mahasiswa pada tugas modifikasi (10 produk acak).
 */

// ============================================================================
# IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
// ============================================================================
// Pakai const camelCase agar seragam dengan kontrak Aturan 12 & langsung terbaca di seluruh fungsi tanpa 'global'
const namaPengembang = 'Rakhmat Dedi G';
const namaMahasiswa  = 'Budi Santoso';
const npmMahasiswa   = '22081010099';
const kelasMahasiswa = 'IF-26-PBO';
const versiProgram   = 'Versi 2a30';

// ============================================================================
// SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN ('void')
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis horizontal dengan karakter dan panjang fleksibel.
 */
function cetakGarisPemisah(string $karakter = '=', int $panjang = 74): void
{
    // str_repeat() mengulang karakter secara instan tanpa perlu manipulator setfill seperti C++
    echo str_repeat($karakter, $panjang) . "\n";
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
 */
function tampilkanHeaderProgram(): void
{
    cetakGarisPemisah('=', 74);
    echo '             SISTEM KASIR WARUNG MAKMUR JAYA (' . versiProgram . ")\n"; // echo: padanan cout << di C++
    echo "     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture\n";
    cetakGarisPemisah('=', 74);
    echo 'Pengembang : ' . namaPengembang . "\n";
    echo 'Mahasiswa  : ' . namaMahasiswa . ' (NPM: ' . npmMahasiswa . ")\n";
    echo 'Kelas      : ' . kelasMahasiswa . "\n";
    echo 'Status     : Baseline Reference ' . versiProgram . " (Prosedural Modular)\n";
    cetakGarisPemisah('-', 74);
    echo "\n";
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12.
 */
function tampilkanFooterProgram(): void
{
    echo "\n";
    cetakGarisPemisah('=', 74);
    echo "                    STATUS SESI KASIR TELAH DITUTUP\n";
    cetakGarisPemisah('=', 74);
    echo 'Pengembang : ' . namaPengembang . "\n";
    echo 'Mahasiswa  : ' . namaMahasiswa . "\n";
    echo 'NPM        : ' . npmMahasiswa . "\n";
    echo 'Kelas      : ' . kelasMahasiswa . "\n";
    echo 'Versi      : ' . versiProgram . " - Sesi Shift Kasir Berakhir dengan Aman\n";
    cetakGarisPemisah('=', 74);
}

/**
 * Prosedur 4: tampilkanEtalase
 * Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi.
 */
function tampilkanEtalase(array $kode, array $nama, array $kategori, array $harga, int $jumlahMaster): void
{
    echo "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:\n";
    cetakGarisPemisah('-', 83);
    // sprintf(%-Ns / %Ns) adalah padanan presisi dari setw() + left/right di C++ tanpa mengubah state stream global
    echo sprintf("%-4s%-8s%-35s%-21s%15s\n", 'No', 'Kode', 'Nama Barang', 'Kategori', 'Harga Satuan');
    cetakGarisPemisah('-', 83);

    for ($i = 0; $i < $jumlahMaster; $i++) {
        $hargaTeks = 'Rp ' . $harga[$i];
        echo sprintf("%-4d%-8s%-35s%-21s%15s\n", $i + 1, $kode[$i], $nama[$i], $kategori[$i], $hargaTeks);
    }

    cetakGarisPemisah('-', 83);
    echo "\n";
}

/**
 * Prosedur 5: cetakStrukBelanja
 * Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas.
 */
function cetakStrukBelanja(
    array $nama,
    array $harga,
    array $keranjangIndex,
    array $keranjangQty,
    array $keranjangSubtotal,
    int $jumlahItem,
    int $totalTagihan,
    int $uangBayar,
    int $uangKembalian,
    string $waktuTransaksi
): void {
    echo "\n";
    cetakGarisPemisah('-', 74);
    echo "                            WARUNG MAKMUR JAYA\n";
    echo "      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    echo "                   (Seputaran Kampus Teknokrat Indonesia)\n";
    cetakGarisPemisah('-', 74);
    echo "Waktu Transaksi : {$waktuTransaksi}\n";
    echo 'Kasir Bertugas  : ' . namaMahasiswa . ' (' . npmMahasiswa . ")\n";
    cetakGarisPemisah('-', 74);
    echo sprintf("%-4s%-35s%14s%6s%15s\n", 'No.', 'Nama Barang', 'Harga Satuan', 'Qty', 'Subtotal');
    cetakGarisPemisah('-', 74);

    for ($i = 0; $i < $jumlahItem; $i++) {
        $idx = $keranjangIndex[$i];
        $nomorStr = ($i + 1) . '.';
        $hargaStr = 'Rp ' . $harga[$idx];
        $subStr   = 'Rp ' . $keranjangSubtotal[$i];
        echo sprintf("%-4s%-35s%14s%6d%15s\n", $nomorStr, $nama[$idx], $hargaStr, $keranjangQty[$i], $subStr);
    }

    cetakGarisPemisah('-', 74);
    echo sprintf("%-48s: Rp %d\n", 'Total Belanja Kotor', $totalTagihan);
    echo sprintf("%-48s: Rp %d\n", 'TOTAL TAGIHAN BERSIH', $totalTagihan);
    cetakGarisPemisah('-', 74);
    echo sprintf("%-48s: Rp %d\n", 'Uang Tunai Diterima', $uangBayar);
    echo sprintf("%-48s: Rp %d\n", 'Uang Kembalian', $uangKembalian);
    cetakGarisPemisah('=', 74);
    echo "              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA\n";
    echo "      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)\n";
    cetakGarisPemisah('-', 74);
    echo "INFORMASI & KEBIJAKAN TOKO:\n";
    echo "1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).\n";
    echo "2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.\n";
    cetakGarisPemisah('=', 74);
    echo "\n";
}

/**
 * Prosedur 6: cetakLaporanRekapitulasi
 * Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari.
 */
function cetakLaporanRekapitulasi(int $totalPelanggan, int $totalOmset, string $waktuTutup): void
{
    cetakGarisPemisah('=', 74);
    echo "               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR\n";
    cetakGarisPemisah('=', 74);
    echo "Waktu Penutupan Shift       : {$waktuTutup}\n";
    echo 'Kasir Bertugas              : ' . namaMahasiswa . ' (NPM: ' . npmMahasiswa . ")\n";
    echo "Jumlah Pelanggan Dilayani   : {$totalPelanggan} Orang\n";
    echo "Total Omset Penjualan Bersih: Rp {$totalOmset}\n";
    cetakGarisPemisah('=', 74);
}

// ============================================================================
// SUBPROGRAM FUNGSI KALKULASI & UTILITAS ('return value')
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal
 * Menghitung subtotal per item belanja (harga satuan x kuantitas).
 */
function hitungSubtotal(int $harga, int $kuantitas): int
{
    return $harga * $kuantitas;
}

/**
 * Fungsi 2: hitungKembalian
 * Menghitung uang kembalian pelanggan (uang bayar - total tagihan).
 */
function hitungKembalian(int $totalTagihan, int $uangBayar): int
{
    return $uangBayar - $totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Menyediakan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
function dapatkanWaktuSistem(): string
{
    return '16-11-2026 10:30:00';
}

// ============================================================================
// SUBPROGRAM FUNGSI VALIDASI PREDIKAT ('bool')
// ============================================================================

/**
 * Fungsi Predikat 1: isPilihanValid
 * Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
 */
function isPilihanValid(int $pilihan, int $jumlahMaster): bool
{
    return ($pilihan >= 1 && $pilihan <= $jumlahMaster);
}

/**
 * Fungsi Predikat 2: isKuantitasValid
 * Memastikan kuantitas barang bernilai positif (> 0).
 */
function isKuantitasValid(int $kuantitas): bool
{
    return ($kuantitas > 0);
}

/**
 * Fungsi Predikat 3: isUangKurang
 * Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
 */
function isUangKurang(int $totalTagihan, int $uangBayar): bool
{
    return ($uangBayar < $totalTagihan);
}

/**
 * Fungsi Predikat 4: isKonfirmasiValid
 * Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
 */
function isKonfirmasiValid(int $konfirmasi): bool
{
    return ($konfirmasi === 1 || $konfirmasi === 0);
}

// ============================================================================
// HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
// ============================================================================

/**
 * Helper: bacaBilanganBulat
 * Membaca integer dari STDIN via fgets(STDIN); mengembalikan null jika stream mencapai EOF.
 */
function bacaBilanganBulat(string $prompt, string $pesanErrorNonAngka): ?int
{
    while (true) {
        echo $prompt;
        $baris = fgets(STDIN); // fgets(STDIN): membaca satu baris penuh hingga '\n' atau false saat EOF
        if ($baris === false) {
            return null;
        }
        $teks = trim($baris);
        if ($teks === '') {
            continue;
        }
        // filter_var(..., FILTER_VALIDATE_INT) menolak huruf secara ketat; tidak seperti (int)"abc" yang diam-diam jadi 0
        $hasil = filter_var($teks, FILTER_VALIDATE_INT);
        if ($hasil !== false) {
            return $hasil;
        }
        echo $pesanErrorNonAngka . "\n";
    }
}

/**
 * Helper: bacaKonfirmasi
 * Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf atau EOF.
 */
function bacaKonfirmasi(string $prompt, string $pesanError): int
{
    while (true) {
        $nilai = bacaBilanganBulat($prompt, $pesanError);
        if ($nilai === null) {
            echo "\n";
            return 0;
        }
        if (isKonfirmasiValid($nilai)) {
            echo "\n";
            return $nilai;
        }
        echo $pesanError . "\n";
    }
}

// ============================================================================
// FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
// ============================================================================

/**
 * Fungsi Orkestrasi: layaniTransaksiPelanggan
 * Mengelola seluruh alur belanja 1 pelanggan secara mandiri dan terisolasi,
 * lalu mengembalikan (return) nominal tagihan bersih ke main() untuk diakumulasi.
 */
function layaniTransaksiPelanggan(
    int $nomorPelanggan,
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    int $jumlahMaster
): int {
    // Keranjang lokal: otomatis kosong setiap fungsi dipanggil agar data pelanggan sebelumnya tidak bocor
    $maxKeranjang      = 50;
    $keranjangIndex    = [];
    $keranjangQty      = [];
    $keranjangSubtotal = [];

    $waktuTransaksi = dapatkanWaktuSistem();
    echo ">>> MEMULAI TRANSAKSI PELANGGAN KE-{$nomorPelanggan} <<<\n";
    echo "Waktu Sistem : {$waktuTransaksi}\n";
    cetakGarisPemisah('-', 74);

    tampilkanEtalase($kode, $nama, $kategori, $harga, $jumlahMaster);

    $tambahBarangLagi = 1;
    while ($tambahBarangLagi === 1) {
        $pesanErrorPilihan = ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai {$jumlahMaster}.";
        while (true) {
            $pilihanNomor = bacaBilanganBulat("Pilih Nomor Barang (1 - {$jumlahMaster}) : ", $pesanErrorPilihan);
            if ($pilihanNomor === null) {
                return 0;
            }
            if (isPilihanValid($pilihanNomor, $jumlahMaster)) {
                break;
            }
            echo $pesanErrorPilihan . "\n";
        }

        $pesanErrorQty = '>> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!';
        while (true) {
            $kuantitasBeli = bacaBilanganBulat('Masukkan Jumlah Kuantitas Beli : ', $pesanErrorQty);
            if ($kuantitasBeli === null) {
                return 0;
            }
            if (isKuantitasValid($kuantitasBeli)) {
                break;
            }
            echo $pesanErrorQty . "\n";
        }

        $idx          = $pilihanNomor - 1;
        $subtotalItem = hitungSubtotal($harga[$idx], $kuantitasBeli);
        if (count($keranjangIndex) < $maxKeranjang) {
            $keranjangIndex[]    = $idx;
            $keranjangQty[]      = $kuantitasBeli;
            $keranjangSubtotal[] = $subtotalItem;
        }

        echo ">> Item berhasil ditambahkan: {$kuantitasBeli} x Rp {$harga[$idx]} = Rp {$subtotalItem}\n\n";

        $tambahBarangLagi = bacaKonfirmasi(
            'Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ',
            '>> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai.'
        );
    }

    $totalBelanjaKotor  = (int) array_sum($keranjangSubtotal);
    $totalTagihanBersih = $totalBelanjaKotor;

    echo "Total Belanja Kotor                             : Rp {$totalBelanjaKotor}\n";
    echo "TOTAL TAGIHAN BERSIH                            : Rp {$totalTagihanBersih}\n";
    cetakGarisPemisah('-', 74);

    while (true) {
        $uangPembayaran = bacaBilanganBulat(
            'Masukkan Uang Tunai Pembayaran (Rp) : ',
            '>> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!'
        );
        if ($uangPembayaran === null) {
            return 0;
        }
        if (!isUangKurang($totalTagihanBersih, $uangPembayaran)) {
            break;
        }
        $selisihKurang = $totalTagihanBersih - $uangPembayaran;
        echo ">> [PERINGATAN]: Uang pembayaran kurang Rp {$selisihKurang}! Silakan bayar ulang.\n";
    }

    $uangKembalian = hitungKembalian($totalTagihanBersih, $uangPembayaran);
    cetakStrukBelanja(
        $nama, $harga, $keranjangIndex, $keranjangQty, $keranjangSubtotal,
        count($keranjangIndex), $totalTagihanBersih, $uangPembayaran, $uangKembalian, $waktuTransaksi
    );

    return $totalTagihanBersih;
}

// ============================================================================
// FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
// ============================================================================

function main(): void
{
    // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
    $JUMLAH_MASTER  = 4;
    $kodeBarang     = ['BRG09', 'BRG12', 'BRG01', 'BRG16'];
    $namaBarang     = ['Kopi Bubuk Robusta Lampung 250 g', 'Mie Instan Goreng Spesial 85 g', 'Beras Ramos Pandan Wangi 5 kg', 'Pasta Gigi Herbal'];
    $kategoriBarang = ['Minuman', 'Makanan Cepat Saji', 'Sembako', 'Perlengkapan Rumah'];
    $hargaBarang    = [22500, 3500, 72500, 12500];
    $totalPelanggan = 0;
    $totalOmset     = 0;

    // 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan
    tampilkanHeaderProgram();
    do {
        $totalPelanggan++;
        $totalOmset += layaniTransaksiPelanggan($totalPelanggan, $kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang, $JUMLAH_MASTER);
        $lanjutKasir = bacaKonfirmasi('[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ', '>> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.');
    } while (!feof(STDIN) && isKonfirmasiValid($lanjutKasir) && $lanjutKasir === 1);

    // 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
    cetakLaporanRekapitulasi($totalPelanggan, $totalOmset, dapatkanWaktuSistem());
    tampilkanFooterProgram();
}

try {
    main();
} catch (Throwable $errorFatal) {
    fwrite(STDERR, '>> [ERROR FATAL]: ' . $errorFatal->getMessage() . "\n");
    exit(1);
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi 4 data produk master acak dan akumulator harian
     ($totalPelanggan, $totalOmset), lalu memanggil tampilkanHeaderProgram().
   - Perulangan do-while menjalankan orkestrasi multi-pelanggan: setiap sesi
     menaikkan $totalPelanggan dan memanggil layaniTransaksiPelanggan().
   - layaniTransaksiPelanggan() membuat array keranjang lokal bersih, memanggil
     tampilkanEtalase(), memvalidasi input menu/qty/bayar via fungsi predikat
     boolean (isPilihanValid, isKuantitasValid, isUangKurang, isKonfirmasiValid),
     mencetak nota lewat cetakStrukBelanja(), dan mengembalikan tagihan bersih.
   - Setelah kasir memilih 0 (Tutup Kasir) atau stream EOF, cetakLaporanRekapitulasi()
     dan tampilkanFooterProgram() menutup shift kasir secara rapi.

2. CATATAN TEKNIS, PEMBEDA BAHASA & DEEP-DIVE FITUR PERDANA:
   - Clean Main Architecture & Separation of Concerns (SoC):
     Fungsi main() dijaga tetap ramping (<= 35 baris) agar bertindak murni
     sebagai konduktor alur bisnis, bukan tempat menumpuk detail teknis input.
   - declare(strict_types=1) & Type Hinting PHP 8.4:
     Mengaktifkan mode tipe ketat pada pemanggilan fungsi sehingga jika argumen
     yang dikirim bukan tipe yang diharapkan (misal string dikirim ke parameter
     int), PHP langsung melempar TypeError alih-alih mengonversi diam-diam.
   - fgets(STDIN) & filter_var(..., FILTER_VALIDATE_INT) vs C++ cin >>:
     Di C++, cin >> var akan masuk ke failbit saat diberi huruf dan mewajibkan
     cin.clear() + cin.ignore(). Di PHP CLI, fgets(STDIN) membaca seluruh baris
     hingga '\n' (atau mengembalikan false saat EOF). Pemakaian filter_var()
     penting karena casting manual (int)"abc" di PHP menghasilkan 0 secara
     diam-diam, sedangkan filter_var() mengembalikan false bila bukan bilangan bulat.
   - Strict Comparison (`===` / `!==`) & `feof(STDIN)`:
     PHP menganggap `0 == false` bernilai true pada perbandingan longgar (`==`).
     Oleh karena itu pengecekan nilai kembalian `filter_var` dan `isKonfirmasiValid`
     WAJIB memakai operator identik (`===` dan `!==`).
   - Explicit EOL `"\n"` vs `PHP_EOL`:
     Menggunakan `"\n"` secara eksplisit menjamin keluaran terminal berformat LF
     identik dengan kontrak lintas platform walaupun dieksekusi di Windows.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Memakai `(int)trim(fgets(STDIN))` tanpa `filter_var`, sehingga input huruf
     seperti `"abc"` berubah menjadi `0` dan langsung dianggap perintah keluar `0`!
   - Menggunakan perbandingan longgar `if ($hasil == false)` pada hasil
     `filter_var("0", FILTER_VALIDATE_INT)`: angka `0` akan salah dianggap gagal!
   - Mengakses variabel global di dalam fungsi PHP tanpa kata kunci `global`
     atau `const` (identitas `const` di atas langsung terbaca di semua scope).
   - Memakai `PHP_EOL` atau menutup tag `?>` yang berisiko menyisipkan spasi
     atau `\r\n` tak diinginkan pada output CLI.
*/
