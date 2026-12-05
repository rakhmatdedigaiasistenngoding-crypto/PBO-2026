<?php
declare(strict_types=1); // Mengaktifkan pemeriksaan tipe ketat PHP 8.4 agar sedisiplin C++

/*
 * ============================================================================
 * NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
 * BAHASA         : PHP 8.4 CLI (Varian Prosedural Terstruktur)
 * PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
 * ============================================================================
 *
 * DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
 * ----------------------------------------------------------------------------
 * Pada versi sebelumnya (1c40), kita sudah belajar percabangan untuk memilih
 * barang, menghitung diskon, dan memproses metode pembayaran. Namun, proses
 * mencetak daftar etalase dan merinci isi keranjang masih ditulis manual baris
 * demi baris per nomor indeks ([0], [1], [2], dst). Bayangkan kalau ada 20
 * barang—kode kita bakal penuh copy-paste yang bikin capek saat maintenance!
 *
 * Di Versi 1d10 ini, kita naik level dengan menerapkan prinsip DRY
 * (Don't Repeat Yourself) memakai perulangan terhitung (Counted Loop: for):
 *   1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
 *   2. Otomatisasi input keranjang tetap (KAPASITAS_KERANJANG = 2) via for-loop.
 *   3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
 *   4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
 *   5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.
 *
 * CATATAN ATURAN 9 (THE MISSING CODE METHOD):
 * ----------------------------------------------------------------------------
 * Contoh program dosen ini sengaja hanya memuat 4 barang master acak
 * (BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
 * dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
 * pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * ----------------------------------------------------------------------------
 * Mengacu pada PHP-FIG PSR-1 & PSR-12 (Basic & Extended Coding Style):
 *   - UPPER_SNAKE_CASE : Konstanta sistem level global (`const`)
 *                        (contoh: JUMLAH_BARANG, KAPASITAS_KERANJANG).
 *   - camelCase        : Variabel lokal (`$hargaBarang`), parameter fungsi,
 *                        dan nama fungsi prosedural (`hitungTotalKeranjang`).
 *   - PascalCase       : Disiapkan khusus untuk nama Class saat masuk ke materi
 *                        OOP murni pada Versi 3a mendatang.
 *
 * Keselarasan Identitas Template Aturan 12:
 *   Variabel identitas template Aturan 12 (`$namaPengembang`, `$namaMahasiswa`,
 *   `$npmMahasiswa`, `$kelasMahasiswa`, `$versiProgram`) memakai camelCase
 *   sehingga sekaligus patuh pada PSR-12 maupun pola seragam lintas bahasa.
 *
 * KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
 * ----------------------------------------------------------------------------
 *   - C++ sebagai tolok ukur (baseline):
 *     * Output terminal: `echo` di PHP adalah padanan `cout <<` di C++,
 *       sedangkan `fwrite(STDERR, ...)` setara dengan `cerr <<` di C++.
 *     * Input terminal: `fgets(STDIN)` membaca satu baris teks dari keyboard/pipe
 *       (padanan `cin >>` pada C++ yang dilengkapi pengaman tipe & EOF).
 *     * Tipe data: PHP secara bawaan bersifat dynamically typed, namun dengan
 *       `declare(strict_types=1)` dan type hint (`int`, `string`, `array`) di
 *       PHP 8.4, kita mendapat pengamanan tipe yang mirip dengan C++ & C# 5.
 *     * Struktur Bahasa vs Paradigma: Sama seperti C++, PHP bisa langsung
 *       menulis `function main()` dan subprogram lain secara prosedural tanpa
 *       pembungkus class (berbeda dengan Java atau C# 5 yang mewajibkan class).
 *     * Transisi Istilah PBO: Variabel/array yang berdiri bebas di sini nantinya
 *       berubah menjadi Atribut/Property di dalam Class, sedangkan fungsi
 *       prosedural seperti `tampilkanEtalase()` menjadi Method milik objek.
 * ============================================================================
 */

// ============================================================================
// KONSTANTA KONFIGURASI SISTEM (UPPER_SNAKE_CASE - PSR-1)
// ============================================================================
const JUMLAH_BARANG = 4;         // Jumlah barang master acak pada baseline dosen
const KAPASITAS_KERANJANG = 2;   // Kapasitas tetap item belanja yang diproses for-loop
const BATAS_MIN_DISKON = 100000; // Ambang minimum total kotor agar berhak mendapat diskon
const PERSEN_DISKON = 5;         // Besaran diskon standar 5% sesuai spesifikasi 1d10

// ============================================================================
// IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
// ============================================================================

/**
 * Memformat bilangan bulat menjadi format mata uang Indonesia, misal 116000 -> "Rp 116.000".
 */
function formatRupiah(int $nominal): string
{
    $negatif = ($nominal < 0);
    $angkaStr = (string)$nominal; // Konversi int ke string (padanan to_string() di C++)
    if ($negatif) {
        $angkaStr = substr($angkaStr, 1); // Lepas tanda '-' sementara sebelum menyisipkan titik ribuan
    }

    $panjang = strlen($angkaStr);
    $terformat = '';

    // Loop dari digit paling kiri ke kanan; sisipkan titik jika sisa digit kelipatan 3
    for ($i = 0; $i < $panjang; $i++) {
        $terformat .= $angkaStr[$i]; // Operator `.=` di PHP menyambung string (padanan `+=` pada std::string C++)
        $sisaDigit = $panjang - 1 - $i;
        if ($sisaDigit > 0 && $sisaDigit % 3 === 0) {
            $terformat .= '.';
        }
    }

    return ($negatif ? 'Rp -' : 'Rp ') . $terformat;
}

/**
 * Membaca masukan int dengan pengaman non-numerik dan EOF agar program tidak hang.
 */
function bacaAngkaAman(string $prompt): ?int
{
    echo $prompt;
    fflush(STDOUT); // Memaksa buffer stdout tampil di layar sebelum menunggu input fgets(STDIN)

    while (true) {
        $baris = fgets(STDIN); // Membaca satu baris dari STDIN; mengembalikan false jika EOF
        if ($baris === false) {
            fwrite(
                STDERR,
                "\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca.\n"
            );
            return null;
        }

        $potongan = trim($baris);
        if ($potongan !== '') {
            break;
        }
    }

    // Validasi ketat format bilangan bulat bertanda (menolak huruf, desimal, atau overflow 64-bit)
    $nilai = filter_var($potongan, FILTER_VALIDATE_INT);
    if ($nilai === false) {
        fwrite(STDERR, "[Error]: Input tidak valid! Harap masukkan angka bulat.\n");
        return null;
    }

    return $nilai;
}

/**
 * Membaca masukan nominal uang (int) secara aman terhadap non-numerik dan EOF.
 */
function bacaNominalAman(string $prompt): ?int
{
    echo $prompt;
    fflush(STDOUT);

    while (true) {
        $baris = fgets(STDIN);
        if ($baris === false) {
            fwrite(
                STDERR,
                "\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca.\n"
            );
            return null;
        }

        $potongan = trim($baris);
        if ($potongan !== '') {
            break;
        }
    }

    $nilai = filter_var($potongan, FILTER_VALIDATE_INT);
    if ($nilai === false) {
        fwrite(STDERR, "[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.\n");
        return null;
    }

    return $nilai;
}

/**
 * Mencetak Header awal program lengkap dengan identitas Aturan 12.
 */
function tampilkanHeader(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    $garisGanda = str_repeat('=', 70); // Mengulang karakter '=' 70x (padanan setfill('=') << setw(70) di C++)
    echo $garisGanda . "\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR {$versiProgram}\n";
    echo "Pengembang : {$namaPengembang}\n";
    echo "Programmer : {$namaMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo $garisGanda . "\n";
}

/**
 * Menelusuri array katalogBarang menggunakan for-loop (konsep DRY: tulis pola 1x, ulang N kali).
 *
 * @param array<int, array<int, string>> $katalogBarang
 * @param array<int, int>                $hargaBarang
 */
function tampilkanEtalase(array $katalogBarang, array $hargaBarang, int $jumlahBarang): void
{
    $garisTipis = str_repeat('-', 70);
    echo "\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---\n";
    echo $garisTipis . "\n";
    // str_pad(..., STR_PAD_RIGHT) meratakan kolom ke kiri dengan spasi (padanan left << setw(N) di C++)
    echo str_pad('No', 4, ' ', STR_PAD_RIGHT)
        . str_pad('Kode', 8, ' ', STR_PAD_RIGHT)
        . str_pad('Nama Produk', 26, ' ', STR_PAD_RIGHT)
        . str_pad('Kategori', 14, ' ', STR_PAD_RIGHT)
        . str_pad('Harga', 18, ' ', STR_PAD_RIGHT) . "\n";
    echo $garisTipis . "\n";

    // Counted loop: berjalan dari indeks 0 sampai ($jumlahBarang - 1) agar terhindar dari Off-By-One Error
    for ($i = 0; $i < $jumlahBarang; $i++) {
        echo str_pad((string)($i + 1), 4, ' ', STR_PAD_RIGHT)
            . str_pad($katalogBarang[$i][0], 8, ' ', STR_PAD_RIGHT)
            . str_pad($katalogBarang[$i][1], 26, ' ', STR_PAD_RIGHT)
            . str_pad($katalogBarang[$i][2], 14, ' ', STR_PAD_RIGHT)
            . str_pad(formatRupiah($hargaBarang[$i]), 18, ' ', STR_PAD_RIGHT) . "\n";
    }

    echo $garisTipis . "\n";
    echo "[Info]: {$jumlahBarang} produk berhasil dimuat ke etalase secara otomatis via for-loop.\n";
}

/**
 * Mengumpulkan pilihan barang & kuantitas pelanggan sebanyak $kapasitasKeranjang via for-loop.
 * Parameter `$keranjangPilihan` & `$keranjangQty` memakai pass-by-reference (`&`) agar array asli terisi.
 *
 * @param array<int, array<int, string>> $katalogBarang
 * @param array<int, int>                $keranjangPilihan
 * @param array<int, int>                $keranjangQty
 */
function prosesInputKeranjang(
    array $katalogBarang,
    int $jumlahBarang,
    int $kapasitasKeranjang,
    array &$keranjangPilihan,
    array &$keranjangQty
): bool {
    echo "\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: {$kapasitasKeranjang} ITEM BELANJA) ---\n";

    for ($j = 0; $j < $kapasitasKeranjang; $j++) {
        $promptPilih = 'Pilih Nomor Barang ke-' . ($j + 1) . " (1-{$jumlahBarang}) : ";
        $nomorPilihan = bacaAngkaAman($promptPilih);
        if ($nomorPilihan === null) {
            return false;
        }

        if ($nomorPilihan < 1 || $nomorPilihan > $jumlahBarang) {
            fwrite(
                STDERR,
                "[Error]: Nomor barang {$nomorPilihan} di luar rentang menu (1-{$jumlahBarang}).\n"
            );
            return false;
        }

        $idx = $nomorPilihan - 1; // Konversi nomor menu (mulai 1) ke indeks array PHP (mulai 0)
        $keranjangPilihan[$j] = $idx;

        $promptQty = 'Jumlah Beli ' . $katalogBarang[$idx][1] . ' : ';
        $qty = bacaAngkaAman($promptQty);
        if ($qty === null) {
            return false;
        }

        if ($qty <= 0) {
            fwrite(STDERR, "[Error]: Jumlah beli harus lebih besar dari 0.\n");
            return false;
        }

        $keranjangQty[$j] = $qty;
    }

    return true;
}

/**
 * Menghitung subtotal tiap item keranjang sekaligus mengakumulasi $totalBelanjaKotor via for-loop.
 *
 * @param array<int, int> $hargaBarang
 * @param array<int, int> $keranjangPilihan
 * @param array<int, int> $keranjangQty
 * @param array<int, int> $subtotalItem
 */
function hitungTotalKeranjang(
    array $hargaBarang,
    array $keranjangPilihan,
    array $keranjangQty,
    array &$subtotalItem,
    int $kapasitasKeranjang
): int {
    $totalBelanjaKotor = 0; // Accumulator variable: wajib diinisialisasi 0 sebelum loop!

    for ($j = 0; $j < $kapasitasKeranjang; $j++) {
        $idx = $keranjangPilihan[$j];
        $subtotalItem[$j] = $keranjangQty[$j] * $hargaBarang[$idx];
        $totalBelanjaKotor += $subtotalItem[$j]; // Operator += menambah nilai accumulator di tiap iterasi
    }

    return $totalBelanjaKotor;
}

/**
 * Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang.
 *
 * @param array<int, array<int, string>> $katalogBarang
 * @param array<int, int>                $hargaBarang
 * @param array<int, int>                $keranjangPilihan
 * @param array<int, int>                $keranjangQty
 * @param array<int, int>                $subtotalItem
 */
function tampilkanStruk(
    array $katalogBarang,
    array $hargaBarang,
    array $keranjangPilihan,
    array $keranjangQty,
    array $subtotalItem,
    int $kapasitasKeranjang,
    string $namaKasir,
    int $totalBelanjaKotor,
    int $diskonBelanja,
    int $totalTagihanAkhir,
    int $uangBayar,
    int $uangKembalian
): void {
    $garisGanda = str_repeat('=', 70);
    $garisTipis = str_repeat('-', 70);

    echo "\n{$garisGanda}\n";
    echo "                     STRUK PEMBELIAN KONSUMEN\n";
    echo "                       WARUNG MAKMUR JAYA\n";
    echo "                    Kasir : {$namaKasir}\n";
    echo "{$garisGanda}\n";
    echo str_pad('No', 4, ' ', STR_PAD_RIGHT)
        . str_pad('Nama Produk', 26, ' ', STR_PAD_RIGHT)
        . str_pad('Harga', 16, ' ', STR_PAD_RIGHT)
        . str_pad('Qty', 6, ' ', STR_PAD_RIGHT)
        . str_pad('Subtotal', 18, ' ', STR_PAD_RIGHT) . "\n";
    echo "{$garisTipis}\n";

    for ($j = 0; $j < $kapasitasKeranjang; $j++) {
        $idx = $keranjangPilihan[$j];
        echo str_pad((string)($j + 1), 4, ' ', STR_PAD_RIGHT)
            . str_pad($katalogBarang[$idx][1], 26, ' ', STR_PAD_RIGHT)
            . str_pad(formatRupiah($hargaBarang[$idx]), 16, ' ', STR_PAD_RIGHT)
            . str_pad((string)$keranjangQty[$j], 6, ' ', STR_PAD_RIGHT)
            . str_pad(formatRupiah($subtotalItem[$j]), 18, ' ', STR_PAD_RIGHT) . "\n";
    }

    echo "{$garisTipis}\n";
    echo 'Total Belanja Kotor       : ' . formatRupiah($totalBelanjaKotor) . "\n";
    echo 'Diskon Belanja (' . PERSEN_DISKON . '%)       : ' . formatRupiah($diskonBelanja) . "\n";
    echo 'Total Tagihan Akhir       : ' . formatRupiah($totalTagihanAkhir) . "\n";
    echo "{$garisTipis}\n";
    echo 'Uang Tunai Diserahkan     : ' . formatRupiah($uangBayar) . "\n";
    echo 'Uang Kembalian            : ' . formatRupiah($uangKembalian) . "\n";
    echo "{$garisGanda}\n";
}

/**
 * Mencetak Footer penutup program dengan seluruh identitas Aturan 12.
 */
function tampilkanFooter(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    $garisGanda = str_repeat('=', 70);
    echo "\n{$garisGanda}\n";
    echo "PROGRAM TRANSAKSI SELESAI ({$versiProgram})\n";
    echo "Terima kasih atas kunjungan Anda di Warung Makmur Jaya!\n";
    echo "Pengembang      : {$namaPengembang}\n";
    echo "Dikerjakan oleh : {$namaMahasiswa} ({$npmMahasiswa}) - Kelas: {$kelasMahasiswa}\n";
    echo "{$garisGanda}\n";
}

// ============================================================================
// FUNGSI UTAMA (ENTRY POINT PROGRAM)
// ============================================================================
function main(): void
{
    // ------------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    //    Variabel template ini wajib tampil di Header & Footer terminal.
    // ------------------------------------------------------------------------
    $namaPengembang = 'Rakhmat Dedi G';
    $namaMahasiswa = 'Budi Santoso';
    $npmMahasiswa = '22081010099';
    $kelasMahasiswa = 'IF-26-PBO';
    $versiProgram = 'Versi 1d10';

    // ------------------------------------------------------------------------
    // 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - ARRAY 2D & 1D)
    //    Kolom matriks $katalogBarang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
    // ------------------------------------------------------------------------
    $katalogBarang = [
        ['BRG02', 'Gula Pasir Putih',       'Sembako'],
        ['BRG05', 'Tepung Terigu Segitiga', 'Sembako'],
        ['BRG20', 'Air Mineral Galon',      'Minuman'],
        ['BRG07', 'Teh Celup Melati',       'Minuman'],
    ];
    $hargaBarang = [
        18000, // BRG02
        13000, // BRG05
        20000, // BRG20
        8000,  // BRG07
    ];

    // Array paralel untuk menyimpan pilihan indeks barang, kuantitas, dan subtotal tiap slot keranjang
    $keranjangPilihan = array_fill(0, KAPASITAS_KERANJANG, 0);
    $keranjangQty = array_fill(0, KAPASITAS_KERANJANG, 0);
    $subtotalItem = array_fill(0, KAPASITAS_KERANJANG, 0);

    // ------------------------------------------------------------------------
    // 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
    // ------------------------------------------------------------------------
    tampilkanHeader($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram);
    tampilkanEtalase($katalogBarang, $hargaBarang, JUMLAH_BARANG);

    // ------------------------------------------------------------------------
    // 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
    // ------------------------------------------------------------------------
    if (!prosesInputKeranjang(
        $katalogBarang,
        JUMLAH_BARANG,
        KAPASITAS_KERANJANG,
        $keranjangPilihan,
        $keranjangQty
    )) {
        exit(1); // Keluar dengan kode error non-zero (padanan return 1 di main C++)
    }

    // ------------------------------------------------------------------------
    // 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
    // ------------------------------------------------------------------------
    $totalBelanjaKotor = hitungTotalKeranjang(
        $hargaBarang,
        $keranjangPilihan,
        $keranjangQty,
        $subtotalItem,
        KAPASITAS_KERANJANG
    );

    // Evaluasi diskon: pakai intdiv() agar pembagian bulat 100% bebas galat float (padanan `/` int C++)
    $diskonBelanja = 0;
    if ($totalBelanjaKotor >= BATAS_MIN_DISKON) {
        $diskonBelanja = intdiv($totalBelanjaKotor * PERSEN_DISKON, 100);
    }
    $totalTagihanAkhir = $totalBelanjaKotor - $diskonBelanja;

    // ------------------------------------------------------------------------
    // 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
    // ------------------------------------------------------------------------
    echo "\n--- PROSES PEMBAYARAN TUNAI ---\n";
    echo 'Total Belanja Kotor       : ' . formatRupiah($totalBelanjaKotor) . "\n";
    echo 'Diskon Belanja (' . PERSEN_DISKON . '%)       : ' . formatRupiah($diskonBelanja) . "\n";
    echo 'Total Tagihan Akhir       : ' . formatRupiah($totalTagihanAkhir) . "\n";

    $uangBayar = bacaNominalAman('Masukkan Uang Tunai (Rp)  : ');
    if ($uangBayar === null) {
        exit(1);
    }
    if ($uangBayar < 0) {
        fwrite(STDERR, "[Error]: Uang tunai tidak boleh bernilai negatif.\n");
        exit(1);
    }
    if ($uangBayar < $totalTagihanAkhir) {
        echo '[Info]: Uang tunai kurang sebesar '
            . formatRupiah($totalTagihanAkhir - $uangBayar) . ".\n";
    }

    $uangKembalian = $uangBayar - $totalTagihanAkhir;

    // ------------------------------------------------------------------------
    // 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
    // ------------------------------------------------------------------------
    tampilkanStruk(
        $katalogBarang,
        $hargaBarang,
        $keranjangPilihan,
        $keranjangQty,
        $subtotalItem,
        KAPASITAS_KERANJANG,
        $namaPengembang,
        $totalBelanjaKotor,
        $diskonBelanja,
        $totalTagihanAkhir,
        $uangBayar,
        $uangKembalian
    );
    tampilkanFooter($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram);
}

main();

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
 *    [Mulai]
 *       |--> Inisialisasi konstanta, identitas Aturan 12, & array katalog 4 barang
 *       |--> tampilkanHeader()  : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
 *       |--> tampilkanEtalase() : for ($i = 0 .. 3) cetak 4 barang acak otomatis
 *       |--> prosesInputKeranjang() : for ($j = 0 .. 1) input pilihan & qty + validasi EOF/range
 *       |--> hitungTotalKeranjang() : for ($j = 0 .. 1) hitung $subtotalItem[$j] & akumulasi total
 *       |--> Evaluasi Diskon    : $totalBelanjaKotor >= 100.000 ? diskon 5% : 0
 *       |--> Input Uang Bayar   : bacaNominalAman() + hitung $uangKembalian
 *       |--> tampilkanStruk()   : for ($j = 0 .. 1) cetak item struk + ringkasan bayar
 *       |--> tampilkanFooter()  : Cetak penutup & watermark identitas lengkap
 *    [Selesai (exit code 0)]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA BAHASA (ATURAN 13)
 *    a) `fgets(STDIN)` & `fwrite(STDERR, ...)` vs `cin`/`cerr` C++:
 *       - PHP CLI menyediakan konstanta stream bawaan `STDIN`, `STDOUT`, dan
 *         `STDERR`. `fgets(STDIN)` membaca input hingga karakter newline `\n`
 *         atau mengembalikan boolean `false` jika mencapai akhir stream (EOF).
 *       - Pemakaian perbandingan identik `=== false` dan `=== null` wajib di
 *         PHP karena perbandingan longgar (`==`) menganggap `0 == false` bernilai
 *         benar—yang bisa salah mengira input angka `0` sebagai error EOF!
 *    b) `filter_var($potongan, FILTER_VALIDATE_INT)` vs `cin >> int`:
 *       - Fungsi `(int)$teks` di PHP bersifat terlalu permisif: `(int)"12abc"`
 *         menghasilkan `12` tanpa error! Dengan `filter_var(..., FILTER_VALIDATE_INT)`,
 *         hanya string bilangan bulat murni dalam rentang integer 64-bit yang
 *         diterima, persis seperti validasi ketat `bacaAngkaAman` pada C++.
 *    c) Pass-by-Value vs Pass-by-Reference (`&$keranjangPilihan`) pada Array PHP:
 *       - Berbeda dengan C++ (atau C# 5) di mana array yang dikirim ke fungsi
 *         otomatis menunjuk memori asli, array di PHP memakai mekanisme
 *         Copy-on-Write (disalin saat diubah). Karena itu parameter array yang
 *         diisi di dalam fungsi wajib diberi simbol `&` (reference).
 *    d) `intdiv()` vs `/` pada C++ dan C# 5:
 *       - Operator `/` di PHP dapat menghasilkan `float` jika hasil bagi tidak
 *         habis dibagi. `intdiv()` menjamin hasil bertipe `int` murni tanpa
 *         pembulatan pecahan biner IEEE-754 (setara `/` integer di C++ & C# 5).
 *    e) `str_pad()` & EOL `"\n"` Eksplisit:
 *       - `str_pad($teks, $lebar, ' ', STR_PAD_RIGHT)` meratakan kolom secara
 *         lokal tanpa mengubah state stream global seperti `setw()` di C++.
 *       - Di Windows, konstanta `PHP_EOL` menghasilkan `\r\n`, sehingga kita
 *         memakai literal `"\n"` secara eksplisit agar output antar-OS seragam
 *         (dan jika nanti menulis berkas di versi 2b, gunakan mode `"wb"` + `"\n"`).
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
 *    a) Lupa Operator `&` pada Parameter Array Output:
 *       Menulis `function prosesInputKeranjang(..., array $keranjangPilihan)`
 *       tanpa `&` membuat array di `main()` tetap bernilai `[0, 0]` setelah
 *       fungsi selesai!
 *    b) Memakai `==` Alih-Alih `===` Saat Cek Return Value:
 *       Karena PHP melakukan type juggling pada `==`, mengecek `if ($qty == null)`
 *       akan bernilai benar saat `$qty = 0`! Selalu gunakan `===` untuk cek
 *       `null` atau `false`.
 *    c) Mengira `(int)"abc"` Akan Error:
 *       Di PHP, casting `(int)"abc"` diam-diam menghasilkan `0` tanpa warning.
 *       Gunakan `filter_var(..., FILTER_VALIDATE_INT)` untuk validasi input user.
 *    d) Off-By-One Error & Lupa Offset Indeks Menu:
 *       Menu etalase bernomor `1..4`, sedangkan indeks array PHP dimulai dari `0..3`.
 *       Selalu kurangi 1 (`$nomorPilihan - 1`) dan batasi loop dengan `< $jumlahBarang`.
 * ============================================================================
 */
