<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Server-Side Scripting & Web Backend POS)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Berbasis Web & Backend)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a21:
 * Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
 * pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
 * menggantikan ekspresi logika mentah yang panjang di dalam fungsi `main()`:
 * 1. Pengenalan Fungsi Predikat (`bool`):
 *    Fungsi yang mengevaluasi kondisi tertentu dan hanya mengembalikan nilai
 *    kebenaran logika: `true` (benar) atau `false` (salah).
 * 2. Tiga Fungsi Predikat Baseline Dosen:
 *    a. isPilihanValid(int $pilihan, int $jumlahMaster): bool
 *       Memastikan nomor produk berada di rentang etalase yang tersedia.
 *    b. isKuantitasValid(int $kuantitas): bool
 *       Memastikan jumlah pembelian minimal 1 unit.
 *    c. isUangKurang(int $totalTagihan, int $uangBayar): bool
 *       Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
 * 3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
 *    - Prosedur dekoratif: cetakGarisPemisah, tampilkanHeaderProgram,
 *      tampilkanFooterProgram, tampilkanEtalase (5 kolom).
 *    - Fungsi kalkulasi & waktu: hitungSubtotal, hitungKembalian,
 *      dapatkanWaktuSistem ("16-11-2026 10:30:00").
 * 4. Arsitektur Multi-Session POS: Tetap menggunakan perulangan `do-while`
 *    untuk melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.
 *
 * JEMBATAN PEMAHAMAN C++ KE PHP (ATURAN 13):
 * - Tipe Data Logika (Boolean): Sama seperti C++, tipe data logika di PHP
 *   ditulis `bool` dengan nilai `true` dan `false`.
 * - Deklarasi Variabel & Tipe Data: Di C++, variabel dideklarasikan dengan tipe
 *   eksplisit (`int total = 0;`). Di PHP, setiap variabel wajib diawali tanda
 *   dolar `$` (`$total = 0;`) dan bertipe dinamis, namun parameter serta return
 *   fungsi tetap bisa diberi Type Declaration (`int`, `string`, `bool`, `void`).
 * - Output & Input Konsol: `echo` dan `sprintf()` di PHP adalah padanan
 *   `cout <<` dan `<iomanip>` (`setw`) di C++. Sementara `fgets(STDIN)`
 *   memadani `std::cin >>` untuk membaca aliran input standar baris demi baris.
 * - Penggabungan String: C++ memakai operator `+` pada `std::string`, sedangkan
 *   PHP memakai operator titik `.` (contoh: `($i + 1) . "."`).
 * - Paradigma Prosedural vs OOP: Pada versi ini program BELUM memakai konsep
 *   Class OOP. Seluruh subprogram di sini adalah Prosedur/Fungsi independen
 *   (bukan Method milik objek).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh acuan dosen ini hanya menampilkan:
 * - Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
 *   non-sekuensial baru.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
 *   mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).
 *
 * ============================================================================
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (PHP-FIG PSR-1 & PSR-12)
 * ============================================================================
 * Berdasarkan PHP-FIG (PHP Framework Interop Group) PSR-1 / PSR-12:
 * 1. Nama fungsi, prosedur, variabel lokal, dan parameter formal menggunakan
 *    `camelCase` (diawali huruf kecil), khususnya fungsi predikat memakai
 *    awalan `is...`, `has...`, atau `can...` (contoh: `isPilihanValid`).
 * 2. Konstanta menggunakan `UPPER_SNAKE_CASE` (contoh: `JUMLAH_MASTER`).
 * 3. Catatan Kompromi Aturan 12 vs 4.3: Variabel template identitas wajib
 *    (`$namaPengembang`, `$namaMahasiswa`, `$npmMahasiswa`, `$kelasMahasiswa`,
 *    `$versiProgram`) tetap ditulis dalam `camelCase` agar konsisten dengan
 *    kontrak template lintas-bahasa (Aturan 12).
 * ============================================================================
 */

declare(strict_types=1); // Mengaktifkan pemeriksaan tipe data ketat pada argumen & return fungsi PHP 8

// ============================================================================
// DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
// ============================================================================

/**
 * Predikat 1: isPilihanValid
 * Mengecek apakah nomor menu produk masuk rentang 1..$jumlahMaster.
 * Return: true jika valid, false jika di luar jangkauan etalase.
 */
function isPilihanValid(int $pilihan, int $jumlahMaster): bool
{
    return ($pilihan >= 1 && $pilihan <= $jumlahMaster);
}

/**
 * Predikat 2: isKuantitasValid
 * Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
 * Return: true jika $kuantitas > 0, false jika 0 atau negatif.
 */
function isKuantitasValid(int $kuantitas): bool
{
    return ($kuantitas > 0);
}

/**
 * Predikat 3: isUangKurang
 * Mengecek apakah nominal uang tunai pelanggan masih di bawah total tagihan.
 * Return: true jika $uangBayar < $totalTagihan (belum lunas), false jika cukup/lebih.
 */
function isUangKurang(int $totalTagihan, int $uangBayar): bool
{
    return ($uangBayar < $totalTagihan);
}

// ============================================================================
// DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN ('void')
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas visual konsol dengan str_repeat() dan EOL "\n" eksplisit.
 */
function cetakGarisPemisah(string $karakter = '=', int $panjang = 65): void
{
    // Gunakan "\n" eksplisit (bukan PHP_EOL) agar EOL tetap konsisten LF lintas OS
    echo str_repeat($karakter, $panjang) . "\n";
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
 */
function tampilkanHeaderProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    cetakGarisPemisah('=', 65);
    echo "             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)\n";
    echo "  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding\n";
    cetakGarisPemisah('=', 65);
    echo "Pengembang : {$namaPengembang}\n";
    echo "Mahasiswa  : {$namaMahasiswa} (NPM: {$npmMahasiswa})\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "Versi      : {$versiProgram} (Baseline Prosedural Menuju PBO)\n";
    cetakGarisPemisah('-', 65);
    echo "\n";
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
 */
function tampilkanFooterProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    echo "\n";
    cetakGarisPemisah('=', 65);
    echo "                  STATUS SESI KASIR TELAH DITUTUP\n";
    cetakGarisPemisah('=', 65);
    echo "Pengembang : {$namaPengembang}\n";
    echo "Mahasiswa  : {$namaMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "Status     : Sesi Shift Kasir Berakhir dengan Aman ({$versiProgram})\n";
    cetakGarisPemisah('=', 65);
}

/**
 * Prosedur 4: tampilkanEtalase (Katalog Produk 5 Kolom Baseline)
 * Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
 */
function tampilkanEtalase(
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    int $jumlahMaster
): void {
    echo "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:\n";
    cetakGarisPemisah('-', 83);
    // sprintf() dengan %- (rata kiri) dan % (rata kanan) memadani std::setw() di C++
    echo sprintf("%-4s%-10s%-26s%-20s%23s\n", 'No', 'Kode', 'Nama Barang', 'Kategori', 'Harga Satuan');
    cetakGarisPemisah('-', 83);

    for ($i = 0; $i < $jumlahMaster; $i++) {
        echo sprintf(
            "%-4d%-10s%-26s%-20s%17s%6d\n",
            $i + 1,
            $kode[$i],
            $nama[$i],
            $kategori[$i],
            'Rp ',
            $harga[$i]
        );
    }

    cetakGarisPemisah('-', 83);
    echo "\n";
}

// ============================================================================
// DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal
 * Mengalikan harga satuan dengan kuantitas beli untuk mendapatkan subtotal item.
 */
function hitungSubtotal(int $harga, int $kuantitas): int
{
    return $harga * $kuantitas;
}

/**
 * Fungsi 2: hitungKembalian
 * Menghitung sisa uang kembalian pelanggan dari selisih bayar dan tagihan.
 */
function hitungKembalian(int $totalTagihan, int $uangBayar): int
{
    return $uangBayar - $totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Mengembalikan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
function dapatkanWaktuSistem(): string
{
    return '16-11-2026 10:30:00';
}

// ============================================================================
// PROSEDUR PEMBANTU INPUT AMAN & TAMPILAN STRUK (MODULARITAS 2a21)
// ============================================================================

/**
 * Fungsi Utilitas: bacaIntegerStdin
 * Membaca 1 baris input angka bulat via fgets(STDIN) dengan pengaman EOF.
 * Jika EOF tercapai, menulis ke STDERR dan keluar dengan exit(1).
 *
 * @return array{0: bool, 1: int} [statusValidInteger, nilaiInteger]
 */
function bacaIntegerStdin(string $prompt, string $pesanEof): array
{
    echo $prompt;
    if (function_exists('fflush')) {
        fflush(STDOUT);
    }

    while (true) {
        $baris = fgets(STDIN); // Membaca satu baris dari aliran input standar (STDIN)
        if ($baris === false) {
            fwrite(STDERR, "\n>> [ERROR]: {$pesanEof}\n");
            exit(1);
        }

        $teks = trim($baris);
        if ($teks === '') {
            // Lewati baris kosong agar perilaku identik dengan operator `cin >>` di C++
            continue;
        }

        // Validasi pola integer murni agar 'abc' atau '12.5' tidak otomatis dikonversi menjadi 0/12
        if (preg_match('/^[+-]?\d+$/', $teks) === 1) {
            return [true, (int) $teks];
        }
        return [false, 0];
    }
}

/**
 * Fungsi Pembantu: bacaKonfirmasiBiner
 * Mengulang input konfirmasi hingga pengguna memasukkan tepat 1 atau 0.
 */
function bacaKonfirmasiBiner(string $prompt, string $pesanPeringatan, string $pesanEof): int
{
    while (true) {
        [$sukses, $nilai] = bacaIntegerStdin($prompt, $pesanEof);
        if ($sukses && ($nilai === 1 || $nilai === 0)) {
            echo "\n";
            return $nilai;
        }
        echo ">> [PERINGATAN]: {$pesanPeringatan}\n";
    }
}

/**
 * Prosedur Pencetak Struk Nota Belanja Fisik Konsumen
 * Memisahkan detail tampilan struk agar fungsi main() tetap ringkas dan fokus.
 */
function cetakStrukTransaksi(
    string $waktuTransaksi,
    string $namaMahasiswa,
    string $npmMahasiswa,
    array $namaBarang,
    array $hargaBarang,
    array $keranjangIndexMaster,
    array $keranjangKuantitas,
    array $keranjangSubtotal,
    int $jumlahItemKeranjang,
    int $totalBelanjaKotor,
    int $totalTagihanBersih,
    int $uangPembayaran,
    int $uangKembalian
): void {
    echo "\n";
    cetakGarisPemisah('-', 65);
    echo "                            WARUNG MAKMUR JAYA\n";
    echo "      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    echo "                   (Seputaran Kampus Teknokrat Indonesia)\n";
    cetakGarisPemisah('-', 65);
    echo "Waktu Transaksi : {$waktuTransaksi}\n";
    echo "Kasir Bertugas  : {$namaMahasiswa} ({$npmMahasiswa})\n";
    cetakGarisPemisah('-', 65);
    echo sprintf("%-4s%-26s%14s%6s%15s\n", 'No.', 'Nama Barang', 'Harga Satuan', 'Qty', 'Subtotal');
    cetakGarisPemisah('-', 65);

    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndexMaster[$i];
        $nomorUrut = ($i + 1) . '.';
        echo sprintf(
            "%-4s%-26s%8s%6d%6d%9s%6d\n",
            $nomorUrut,
            $namaBarang[$idx],
            'Rp ',
            $hargaBarang[$idx],
            $keranjangKuantitas[$i],
            'Rp ',
            $keranjangSubtotal[$i]
        );
    }

    cetakGarisPemisah('-', 65);
    echo sprintf("%-48s: Rp %d\n", 'Total Belanja Kotor', $totalBelanjaKotor);
    echo sprintf("%-48s: Rp %d\n", 'TOTAL TAGIHAN BERSIH', $totalTagihanBersih);
    cetakGarisPemisah('-', 65);
    echo sprintf("%-48s: Rp %d\n", 'Uang Tunai Diterima', $uangPembayaran);
    echo sprintf("%-48s: Rp %d\n", 'Uang Kembalian', $uangKembalian);
    cetakGarisPemisah('=', 65);
    echo "              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA\n";
    echo "      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)\n";
    cetakGarisPemisah('-', 65);
    echo "INFORMASI & KEBIJAKAN TOKO:\n";
    echo "1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).\n";
    echo "2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.\n";
    cetakGarisPemisah('=', 65);
    echo "\n";
}

/**
 * Fungsi Modular Sesi Pelanggan: menjalankan 1 transaksi penuh dan
 * mengembalikan total tagihan bersih ke main() untuk akumulasi omset.
 */
function jalankanSatuSesiPelanggan(
    int $nomorPelanggan,
    array $kodeBarang,
    array $namaBarang,
    array $kategoriBarang,
    array $hargaBarang,
    int $jumlahMaster,
    string $namaMahasiswa,
    string $npmMahasiswa
): int {
    $MAX_KERANJANG = 50;
    // Buffer keranjang dibuat lokal agar otomatis ter-reset bersih di awal sesi
    $keranjangIndexMaster = [];
    $keranjangKuantitas = [];
    $keranjangSubtotal = [];
    $jumlahItemKeranjang = 0;

    $waktuTransaksi = dapatkanWaktuSistem();

    echo ">>> MEMULAI TRANSAKSI PELANGGAN KE-{$nomorPelanggan} <<<\n";
    echo "Waktu Sistem : {$waktuTransaksi}\n";
    cetakGarisPemisah('-', 65);

    tampilkanEtalase($kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang, $jumlahMaster);

    // Input item belanja pelanggan dengan fungsi predikat guarding
    $tambahBarangLagi = 1;

    while ($tambahBarangLagi === 1) {
        if ($jumlahItemKeranjang >= $MAX_KERANJANG) {
            echo ">> [INFO]: Kapasitas keranjang sesi ini sudah penuh ({$MAX_KERANJANG} item).\n";
            break;
        }

        // Guarding nomor barang menggunakan fungsi predikat isPilihanValid()
        while (true) {
            [$sukses, $pilihanNomor] = bacaIntegerStdin(
                "Pilih Nomor Barang (1 - {$jumlahMaster}) : ",
                'Aliran input berakhir (EOF) saat memilih barang.'
            );
            if ($sukses && isPilihanValid($pilihanNomor, $jumlahMaster)) {
                break;
            }
            echo ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai {$jumlahMaster}.\n";
        }

        // Guarding kuantitas menggunakan fungsi predikat isKuantitasValid()
        while (true) {
            [$sukses, $kuantitasBeli] = bacaIntegerStdin(
                'Masukkan Jumlah Kuantitas Beli : ',
                'Aliran input berakhir (EOF) saat mengisi kuantitas.'
            );
            if ($sukses && isKuantitasValid($kuantitasBeli)) {
                break;
            }
            echo ">> [PERINGATAN]: Kuantitas minimal 1 unit!\n";
        }

        // Hitung subtotal lewat fungsi hitungSubtotal() lalu catat ke buffer keranjang
        $indexTerpilih = $pilihanNomor - 1;
        $subtotalItem = hitungSubtotal($hargaBarang[$indexTerpilih], $kuantitasBeli);

        $keranjangIndexMaster[$jumlahItemKeranjang] = $indexTerpilih;
        $keranjangKuantitas[$jumlahItemKeranjang] = $kuantitasBeli;
        $keranjangSubtotal[$jumlahItemKeranjang] = $subtotalItem;
        $jumlahItemKeranjang++;

        echo ">> Item berhasil ditambahkan: {$kuantitasBeli} x Rp "
            . "{$hargaBarang[$indexTerpilih]} = Rp {$subtotalItem}\n\n";

        $tambahBarangLagi = bacaKonfirmasiBiner(
            'Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ',
            'Ketik 1 untuk tambah, atau 0 jika selesai.',
            'Aliran input berakhir (EOF) pada konfirmasi belanja.'
        );
    }

    // Kalkulasi total tagihan sesi (baseline dosen tanpa diskon)
    $totalBelanjaKotor = 0;
    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $totalBelanjaKotor += $keranjangSubtotal[$i];
    }
    $totalTagihanBersih = $totalBelanjaKotor;

    echo "Total Belanja Kotor                             : Rp {$totalBelanjaKotor}\n";
    echo "TOTAL TAGIHAN BERSIH                            : Rp {$totalTagihanBersih}\n";
    cetakGarisPemisah('-', 65);

    // Pembayaran tunai & guarding uang kurang via isUangKurang()
    $uangPembayaran = 0;
    while (true) {
        [$sukses, $uangPembayaran] = bacaIntegerStdin(
            'Masukkan Uang Tunai Pembayaran (Rp) : ',
            'Aliran input berakhir (EOF) saat memasukkan pembayaran.'
        );
        if (!$sukses) {
            echo ">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!\n";
            continue;
        }
        if (!isUangKurang($totalTagihanBersih, $uangPembayaran)) {
            break;
        }
        $selisihKurang = $totalTagihanBersih - $uangPembayaran;
        echo ">> [PERINGATAN]: Uang pembayaran kurang Rp {$selisihKurang}! Silakan bayar ulang.\n";
    }

    $uangKembalian = hitungKembalian($totalTagihanBersih, $uangPembayaran);

    cetakStrukTransaksi(
        $waktuTransaksi,
        $namaMahasiswa,
        $npmMahasiswa,
        $namaBarang,
        $hargaBarang,
        $keranjangIndexMaster,
        $keranjangKuantitas,
        $keranjangSubtotal,
        $jumlahItemKeranjang,
        $totalBelanjaKotor,
        $totalTagihanBersih,
        $uangPembayaran,
        $uangKembalian
    );

    return $totalTagihanBersih;
}

// ============================================================================
// FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
// ============================================================================

function main(): void
{
    // ------------------------------------------------------------------------
    // 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
    // ------------------------------------------------------------------------
    $namaPengembang = 'Rakhmat Dedi G';
    $namaMahasiswa = 'Budi Santoso';
    $npmMahasiswa = '22081010099';
    $kelasMahasiswa = 'IF-26-PBO';
    $versiProgram = 'Versi 2a21';

    // ------------------------------------------------------------------------
    // 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
    // ------------------------------------------------------------------------
    $JUMLAH_MASTER = 4;
    $kodeBarang = ['BRG05', 'BRG08', 'BRG17', 'BRG02'];
    $namaBarang = [
        'Gula Pasir Kristal 1 kg',
        'Susu UHT Cokelat 1 L',
        'Sabun Mandi Cair 450 ml',
        'Beras RojoLele Super 5 kg',
    ];
    $kategoriBarang = ['Sembako', 'Minuman', 'Perlengkapan', 'Sembako'];
    $hargaBarang = [17500, 18000, 22000, 68000];

    // ------------------------------------------------------------------------
    // 3. Variabel Akumulator Sesi Kasir Harian
    // ------------------------------------------------------------------------
    $totalPelangganDilayani = 0;
    $totalOmsetHarian = 0;
    $lanjutSesiKasir = 1;

    tampilkanHeaderProgram(
        $namaPengembang,
        $namaMahasiswa,
        $npmMahasiswa,
        $kelasMahasiswa,
        $versiProgram
    );

    // ------------------------------------------------------------------------
    // 4. Perulangan Multi-Session Kasir (do-while Loop)
    // ------------------------------------------------------------------------
    do {
        $totalPelangganDilayani++;
        $totalOmsetHarian += jalankanSatuSesiPelanggan(
            $totalPelangganDilayani,
            $kodeBarang,
            $namaBarang,
            $kategoriBarang,
            $hargaBarang,
            $JUMLAH_MASTER,
            $namaMahasiswa,
            $npmMahasiswa
        );

        $lanjutSesiKasir = bacaKonfirmasiBiner(
            '[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ',
            'Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.',
            'Aliran input berakhir (EOF) pada konfirmasi sesi kasir.'
        );
    } while ($lanjutSesiKasir === 1);

    // ------------------------------------------------------------------------
    // 5. Laporan Rekapitulasi Shift Kasir & Footer Program
    // ------------------------------------------------------------------------
    cetakGarisPemisah('=', 65);
    echo "               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR\n";
    cetakGarisPemisah('=', 65);
    echo 'Waktu Penutupan Shift       : ' . dapatkanWaktuSistem() . "\n";
    echo "Kasir Bertugas              : {$namaMahasiswa} (NPM: {$npmMahasiswa})\n";
    echo "Jumlah Pelanggan Dilayani   : {$totalPelangganDilayani} Transaksi\n";
    echo "Total Omset Penjualan Bersih: Rp {$totalOmsetHarian}\n";
    cetakGarisPemisah('=', 65);

    tampilkanFooterProgram(
        $namaPengembang,
        $namaMahasiswa,
        $npmMahasiswa,
        $kelasMahasiswa,
        $versiProgram
    );
}

// Memanggil fungsi utama sebagai entry point program CLI
main();

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - PHP mengeksekusi script dari atas ke bawah lalu memanggil fungsi `main()`.
   - `main()` menginisialisasi template identitas Aturan 12 dan 4 item master
     baseline ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - `tampilkanHeaderProgram()` mencetak identitas pengembang dan mahasiswa.
   - Loop `do-while` memanggil `jalankanSatuSesiPelanggan()` per pelanggan:
     * Buffer keranjang dibuat lokal di awal fungsi sehingga bebas kebocoran data.
     * `tampilkanEtalase()` mencetak katalog 5 kolom memakai `sprintf()`.
     * Input nomor barang, kuantitas, dan uang bayar divalidasi oleh fungsi
       predikat `isPilihanValid()`, `isKuantitasValid()`, dan `isUangKurang()`.
     * `hitungSubtotal()` dan `hitungKembalian()` menghitung nilai transaksi.
     * `cetakStrukTransaksi()` mencetak nota ritel lengkap; omset ditambahkan.
   - Saat kasir memilih `0`, laporan rekapitulasi shift dan footer dicetak.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
   - `declare(strict_types=1);` & Tipe `bool`:
     Mode ketat mencegah PHP melakukan konversi tipe otomatis secara diam-diam
     (type juggling) pada argumen/return fungsi. Fungsi predikat bertipe `bool`
     memastikan hasil evaluasi benar-benar `true` atau `false`, selaras dengan C++.
   - `fgets(STDIN)` & `preg_match('/^[+-]?\d+$/', $teks)`:
     Di PHP, `(int)"abc"` akan berubah menjadi `0` tanpa error! Oleh karena itu
     kita memeriksa pola regex terlebih dahulu sebelum cast `(int)` agar perilaku
     validasinya identik dengan `if (cin >> var)` di C++. Saat `fgets(STDIN)`
     mengembalikan `false` (EOF), pesan ditulis ke `STDERR` lalu `exit(1);`.
   - `sprintf()` vs `std::setw()` C++:
     `sprintf("%-26s", $nama)` meratakan teks ke kiri selebar 26 karakter,
     sedangkan `sprintf("%14s", $teks)` meratakan ke kanan tanpa mengubah state
     global stream seperti `cout << left/right` di C++.
   - EOL Eksplisit `"\n"` vs `PHP_EOL`:
     Pada Windows, konstanta `PHP_EOL` bernilai `"\r\n"`. Menggunakan `"\n"` secara
     eksplisit menjamin format output tetap konsisten LF (`\n`) di semua OS.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Memakai `==` alih-alih `===` saat membandingkan string/boolean/EOF:
     Di PHP, `"" == 0` atau `false == 0` bisa berperilaku mengejutkan pada PHP
     versi lama/tertentu, dan `(bool)"0"` bernilai `false`! Selalu gunakan `===`
     untuk mengecek `$baris === false` saat membaca `fgets(STDIN)`.
   - Lupa menulis tanda `$` di depan nama variabel: Menulis `pilihan >= 1` tanpa
     `$` akan menyebabkan `Error: Undefined constant "pilihan"` pada PHP 8.
   - Menutup tag `?>` di akhir file murni PHP: Sesuai standar PSR-12, file yang
     hanya berisi kode PHP sebaiknya tidak diakhiri `?>` agar tidak ada spasi atau
     baris baru tak sengaja yang ikut tercetak ke output.
*/
