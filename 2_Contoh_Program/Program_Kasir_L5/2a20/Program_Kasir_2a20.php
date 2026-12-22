<?php
declare(strict_types=1);

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Command Line Interface - Prosedural Modular)
 * Target UI    : Laravel / MVC Native (Ekosistem Aplikasi Kasir Berbasis Web)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
 * dengan memisahkan prosedur (aksi cetak layar bertipe 'void') dan FUNGSI BERPENILAI
 * KEMBALI (Function with Return Value) serta pembangkit jejak waktu sistem mandiri:
 * 1. Pemisahan Prosedur (void) vs Fungsi Berpenilai Kembali (return value):
 *    - Prosedur (return type ': void') tetap dipakai untuk aksi tampilan/efek samping:
 *      tampilkanHeaderProgram(), cetakGarisPemisah(), tampilkanEtalase(),
 *      cetakLaporanRekapitulasi(), dan tampilkanFooterProgram().
 *    - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
 *      a. hitungSubtotal(int $harga, int $kuantitas): int
 *      b. hitungKembalian(int $totalTagihan, int $uangBayar): int
 *      c. dapatkanWaktuSistem(): string (format Indonesia: dd-mm-yyyy HH:mm:ss)
 * 2. Clean Main Orchestrator:
 *    Fungsi main() tidak lagi menghitung perkalian/pengurangan moneter secara mentah,
 *    melainkan mendelegasikan komputasi ke fungsi modular dan mengorkestrasi sesi
 *    kasir multi-pelanggan.
 * 3. Klarifikasi Paradigma & Komparasi C++ (Aturan 13):
 *    - Sama seperti C++ dan Python, di PHP kita dapat langsung menulis fungsi prosedural
 *      dengan kata kunci 'function' di level skrip TANPA wajib dibungkus ke dalam 'class'
 *      (berbeda dengan Java/C# yang memaksa deklarasi class sejak awal).
 *    - Pada tahap ini kita BELUM menerapkan PBO murni (Object/Class). Variabel yang
 *      berdiri sendiri kelak menjadi Property/Atribut, dan function kelak menjadi Method
 *      saat memasuki Seri 3a.
 *    - Di PHP, seluruh nama variabel wajib diawali tanda dolar '$' (sigil), dan deklarasi
 *      declare(strict_types=1) mengaktifkan pengecekan tipe ketat ala C++.
 *
 * STANDAR PENAMAAN INTERNASIONAL (PHP-FIG PSR-1 / PSR-12 - NAMING CONVENTIONS):
 * 1. Fungsi & Prosedur  : camelCase diawali kata kerja (verb), contoh: hitungSubtotal().
 * 2. Variabel & Parameter: $camelCase deskriptif bertanda '$', contoh: $totalTagihan.
 * 3. Konstanta Global   : UPPER_SNAKE_CASE via define()/const, contoh: JUMLAH_MASTER.
 * 4. Class (Seri 3a+)   : PascalCase / StudlyCaps (contoh kelak di PBO: KasirToko).
 * 5. Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs PSR-12):
 *    Variabel identitas wajib Aturan 12 ($namaPengembang, $namaMahasiswa,
 *    $npmMahasiswa, $kelasMahasiswa, $versiProgram) sengaja memakai gaya camelCase
 *    agar konsisten dengan kontrak template lintas bahasa dan mudah dikenali
 *    mahasiswa saat mengisi biodata.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
 *   BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
 *   BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
 * - Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
 *   dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
 * - Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
 *   prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
 * ============================================================================
 */

// Aturan 21: Mengunci zona waktu ke WIB (Asia/Jakarta) agar date() tidak jatuh ke UTC bawaan php.ini
date_default_timezone_set('Asia/Jakarta');

// Konstanta global memakai UPPER_SNAKE_CASE sesuai standar PSR-1/PSR-12
const JUMLAH_MASTER = 4;
const MAX_KERANJANG = 20;

// ============================================================================
// DEKLARASI PROSEDUR MODULAR (VOID - EFEK SAMPING TAMPILAN)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas antarmuka secara dinamis agar kode tetap ringkas (DRY).
 * str_repeat() menggantikan perulangan 'for' manual pada C++.
 */
function cetakGarisPemisah(string $karakter = '=', int $panjang = 75): void
{
    // Di PHP, 'echo' adalah padanan 'cout <<' di C++; "\n" dipakai eksplisit agar EOL seragam
    echo str_repeat($karakter, $panjang) . "\n";
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
 */
function tampilkanHeaderProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    cetakGarisPemisah('=', 75);
    // Tanda titik '.' di PHP adalah operator penggabung string (padanan '<<' pada string atau '+' di bahasa lain)
    echo "             SISTEM KASIR WARUNG MAKMUR JAYA ({$versiProgram})\n";
    echo "    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem\n";
    cetakGarisPemisah('=', 75);
    echo "Pengembang : {$namaPengembang}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Nama       : {$namaMahasiswa}\n";
    echo "Status     : Baseline Dosen {$versiProgram} (Prosedural Modular)\n";
    cetakGarisPemisah('-', 75);
    echo "\n";
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
 * Catatan komparasi C++: Array PHP (array) menyimpan ukurannya via count(), namun
 * parameter $jumlahMaster tetap dikirim agar identik dengan signature acuan C++.
 */
function tampilkanEtalase(
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    int $jumlahMaster
): void {
    echo "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:\n";
    // sprintf() dengan '%-Ns' (rata kiri) & '%Ns' (rata kanan) adalah padanan langsung left/right + setw() dari <iomanip> C++!
    echo sprintf(
        "%-4s%-10s%-26s%-16s%14s\n",
        'No',
        'Kode',
        'Nama Barang',
        'Kategori',
        'Harga Satuan'
    );
    cetakGarisPemisah('-', 75);

    for ($i = 0; $i < $jumlahMaster; $i++) {
        echo sprintf(
            "%-4d%-10s%-26s%-16s%6s%8d\n",
            $i + 1,
            $kode[$i],
            $nama[$i],
            $kategori[$i],
            'Rp ',
            $harga[$i]
        );
    }
    cetakGarisPemisah('-', 75);
}

/**
 * Prosedur 4: cetakLaporanRekapitulasi
 * Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
 */
function cetakLaporanRekapitulasi(
    string $namaPengembang,
    string $waktuPenutupan,
    int $totalPelangganShift,
    int $totalOmsetShift
): void {
    cetakGarisPemisah('=', 75);
    echo "             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR\n";
    echo "                         WARUNG MAKMUR JAYA\n";
    cetakGarisPemisah('-', 75);
    echo sprintf("%-28s: %s\n", 'Penanggung Jawab Kasir', $namaPengembang);
    echo sprintf("%-28s: %s\n", 'Waktu Penutupan Shift', $waktuPenutupan);
    echo sprintf("%-28s: %d Transaksi\n", 'Jumlah Pelanggan Dilayani', $totalPelangganShift);
    echo sprintf("%-28s: Rp %d\n", 'Total Omset Penjualan', $totalOmsetShift);
    echo sprintf("%-28s: %s\n", 'Status Operasional Kasir', 'SHIFT SELESAI (KASIR RESMI DITUTUP)');
    cetakGarisPemisah('=', 75);
}

/**
 * Prosedur 5: tampilkanFooterProgram
 * Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
 */
function tampilkanFooterProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    echo "\n";
    cetakGarisPemisah('=', 75);
    echo "               TERIMA KASIH ATAS KUNJUNGAN ANDA\n";
    echo "          Barang yang sudah dibeli dapat ditukar dalam\n";
    echo "             waktu maksimal 1x24 jam dengan struk sah.\n";
    cetakGarisPemisah('-', 75);
    echo "Pengembang : {$namaPengembang}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Nama       : {$namaMahasiswa}\n";
    echo "Versi      : {$versiProgram} (Sesi Kasir Berakhir Aman)\n";
    cetakGarisPemisah('=', 75);
}

// ============================================================================
// DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal (Pure Function)
 * Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
 */
function hitungSubtotal(int $harga, int $kuantitas): int
{
    return $harga * $kuantitas;
}

/**
 * Fungsi 2: hitungKembalian (Pure Function)
 * Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
 */
function hitungKembalian(int $totalTagihan, int $uangBayar): int
{
    return $uangBayar - $totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Membaca jam sistem komputer dan memformatnya ke pola Indonesia: dd-mm-yyyy HH:mm:ss.
 * Berbeda dengan C++ (<ctime>) yang memakai tm_mon + 1 dan ostringstream, fungsi
 * bawaan date() PHP langsung merangkai timestamp lokal ke string 2-digit terformat.
 */
function dapatkanWaktuSistem(): string
{
    return date('d-m-Y H:i:s');
}

// ============================================================================
// HELPER INPUT & ORKESTRASI SESI (PADANAN PERILAKU std::cin >> int DI C++)
// ============================================================================

/**
 * Membaca satu bilangan bulat dari STDIN via fgets(STDIN) dengan buffer token
 * agar berperilaku konsisten dengan 'cin >> intVar' di C++. Jika aliran input
 * terputus (EOF), program berhenti dengan kode galat fatal exit(1).
 */
function bacaInteger(array &$tokenBuffer): int
{
    while (true) {
        while (count($tokenBuffer) === 0) {
            // fgets(STDIN) membaca satu baris input dari terminal (padanan getline/cin di C++)
            $baris = fgets(STDIN);
            if ($baris === false) {
                fwrite(STDERR, "[Error Fatal]: Aliran input (STDIN) berakhir tak terduga (EOF).\n");
                exit(1);
            }
            $potongan = preg_split('/\s+/', trim($baris));
            if ($potongan !== false && !($potongan === [''])) {
                foreach ($potongan as $tok) {
                    if ($tok !== '') {
                        $tokenBuffer[] = $tok;
                    }
                }
            }
        }

        $token = array_shift($tokenBuffer);
        $nilaiValid = filter_var($token, FILTER_VALIDATE_INT);
        if ($nilaiValid !== false) {
            return $nilaiValid;
        }
        echo '[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ';
    }
}

/**
 * Menjalankan satu siklus transaksi pelanggan dan mengembalikan total tagihan akhir.
 */
function jalankanSesiTransaksi(
    array $kodeBarang,
    array $namaBarang,
    array $kategoriBarang,
    array $hargaBarang,
    int $nomorPelanggan,
    string $namaMahasiswa,
    string $npmMahasiswa,
    array &$tokenBuffer
): int {
    // Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
    $keranjangIndexBarang = [];
    $keranjangQty = [];
    $keranjangSubtotal = [];

    $waktuTransaksi = dapatkanWaktuSistem();

    echo ">>> MEMULAI TRANSAKSI PELANGGAN KE-{$nomorPelanggan} <<<\n";
    echo "Waktu Sistem : {$waktuTransaksi}\n";
    cetakGarisPemisah('-', 75);

    tampilkanEtalase($kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang, JUMLAH_MASTER);

    // Pengisian keranjang dinamis ('while' loop)
    $lanjutBelanja = 1;
    while ($lanjutBelanja === 1) {
        if (count($keranjangIndexBarang) >= MAX_KERANJANG) {
            echo '[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal ' . MAX_KERANJANG . " item)!\n";
            break;
        }

        echo "\nPilih Nomor Barang (1 - " . JUMLAH_MASTER . ') : ';
        $nomorPilihan = bacaInteger($tokenBuffer);

        // Menu Guarding: Pastikan nomor barang valid dalam rentang 1..JUMLAH_MASTER
        while ($nomorPilihan < 1 || $nomorPilihan > JUMLAH_MASTER) {
            echo '[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai ' . JUMLAH_MASTER . ' : ';
            $nomorPilihan = bacaInteger($tokenBuffer);
        }

        $indexDipilih = $nomorPilihan - 1;
        echo 'Masukkan Jumlah Kuantitas Beli : ';
        $qtyBeli = bacaInteger($tokenBuffer);

        // Menu Guarding: Pastikan kuantitas minimal 1 unit
        while ($qtyBeli <= 0) {
            echo '[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ';
            $qtyBeli = bacaInteger($tokenBuffer);
        }

        // Delegasikan perhitungan subtotal ke fungsi hitungSubtotal() (bukan rumus terbuka)
        $subtotalItem = hitungSubtotal($hargaBarang[$indexDipilih], $qtyBeli);

        $keranjangIndexBarang[] = $indexDipilih;
        $keranjangQty[] = $qtyBeli;
        $keranjangSubtotal[] = $subtotalItem;

        echo ">> Item berhasil ditambahkan: {$namaBarang[$indexDipilih]} "
            . "({$qtyBeli} x Rp {$hargaBarang[$indexDipilih]}) = Rp {$subtotalItem}\n";

        echo 'Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ';
        $lanjutBelanja = bacaInteger($tokenBuffer);

        while ($lanjutBelanja !== 1 && $lanjutBelanja !== 0) {
            echo '[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ';
            $lanjutBelanja = bacaInteger($tokenBuffer);
        }
    }

    // Hitung total kotor dari akumulasi keranjang memakai fungsi bawaan array_sum()
    $totalBelanjaKotor = (int) array_sum($keranjangSubtotal);

    // Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
    $diskonBelanja = 0;
    $totalTagihanAkhir = $totalBelanjaKotor - $diskonBelanja;

    echo "\n";
    cetakGarisPemisah('=', 75);
    echo "RINGKASAN PEMBAYARAN KONSUMEN\n";
    cetakGarisPemisah('-', 75);
    echo sprintf("%-28s: Rp %d\n", 'Total Belanja Kotor', $totalBelanjaKotor);
    echo sprintf("%-28s: Rp %d\n", 'Diskon Belanja', $diskonBelanja);
    echo sprintf("%-28s: Rp %d\n", 'Total Tagihan Akhir', $totalTagihanAkhir);
    cetakGarisPemisah('-', 75);

    // Pembayaran tunai & validasi uang kurang via 'while' loop
    echo 'Masukkan Uang Pembayaran Tunai : Rp ';
    $uangBayar = bacaInteger($tokenBuffer);

    while ($uangBayar < $totalTagihanAkhir) {
        $selisihKurang = $totalTagihanAkhir - $uangBayar;
        echo "[Peringatan]: Uang pembayaran kurang sebesar Rp {$selisihKurang}!\n";
        echo 'Masukkan kembali uang tunai yang mencukupi : Rp ';
        $uangBayar = bacaInteger($tokenBuffer);
    }

    // Delegasikan perhitungan kembalian ke fungsi hitungKembalian()
    $uangKembalian = hitungKembalian($totalTagihanAkhir, $uangBayar);
    echo "Uang Kembalian Konsumen          : Rp {$uangKembalian}\n";
    echo "\n";

    // Cetak nota struk belanja sesi ini
    cetakGarisPemisah('=', 75);
    echo "                      WARUNG MAKMUR JAYA\n";
    echo "                 NOTA RESMI PENJUALAN RITEL\n";
    echo "Waktu Transaksi : {$waktuTransaksi}\n";
    echo "Kasir Bertugas  : {$namaMahasiswa} ({$npmMahasiswa})\n";
    cetakGarisPemisah('-', 75);
    echo sprintf(
        "%-4s%-26s%-8s%14s%18s\n",
        'No',
        'Nama Barang',
        'Qty',
        'Harga',
        'Subtotal'
    );
    cetakGarisPemisah('-', 75);

    $jumlahItemKeranjang = count($keranjangIndexBarang);
    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndexBarang[$i];
        echo sprintf(
            "%-4d%-26s%-8d%6s%8d%7s%11d\n",
            $i + 1,
            $namaBarang[$idx],
            $keranjangQty[$i],
            'Rp ',
            $hargaBarang[$idx],
            'Rp ',
            $keranjangSubtotal[$i]
        );
    }

    cetakGarisPemisah('-', 75);
    echo sprintf("%-38s: Rp %d\n", 'Total Tagihan Akhir', $totalTagihanAkhir);
    echo sprintf("%-38s: Rp %d\n", 'Uang Pembayaran Tunai', $uangBayar);
    echo sprintf("%-38s: Rp %d\n", 'Uang Kembalian', $uangKembalian);
    cetakGarisPemisah('=', 75);
    echo "\n";

    return $totalTagihanAkhir;
}

// ============================================================================
// FUNGSI UTAMA (MAIN ORCHESTRATOR)
// ============================================================================

function main(): void
{
    // --------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
    // --------------------------------------------------------------------
    $namaPengembang = 'Rakhmat Dedi G';
    $namaMahasiswa  = 'Budi Santoso';
    $npmMahasiswa   = '22081010099';
    $kelasMahasiswa = 'IF-26-PBO';
    $versiProgram   = 'Versi 2a20';

    // --------------------------------------------------------------------
    // 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
    // --------------------------------------------------------------------
    // Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
    // 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
    // 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
    // 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
    // 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
    $kodeBarang     = ['BRG03', 'BRG14', 'BRG07', 'BRG20'];
    $namaBarang     = [
        'Minyak Goreng Sawit',
        'Deterjen Bubuk Bersih',
        'Teh Celup Melati',
        'Air Mineral Galon',
    ];
    $kategoriBarang = ['Sembako', 'Perlengkapan', 'Minuman', 'Minuman'];
    $hargaBarang    = [35000, 19500, 8000, 20000];

    // Akumulator rekapitulasi shift kasir lintas sesi
    $totalPelangganShift = 0;
    $totalOmsetShift = 0;
    $lanjutSesi = 0;
    $tokenBuffer = [];

    // Tampilkan Header pembuka program beserta identitas Aturan 12
    tampilkanHeaderProgram(
        $namaPengembang,
        $namaMahasiswa,
        $npmMahasiswa,
        $kelasMahasiswa,
        $versiProgram
    );

    // --------------------------------------------------------------------
    // 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // --------------------------------------------------------------------
    // Sintaks do-while di PHP identik dengan C++, menjamin minimal 1 pelanggan diproses
    do {
        $totalTagihanSesi = jalankanSesiTransaksi(
            $kodeBarang,
            $namaBarang,
            $kategoriBarang,
            $hargaBarang,
            $totalPelangganShift + 1,
            $namaMahasiswa,
            $npmMahasiswa,
            $tokenBuffer
        );

        // Akumulasi statistik shift kasir
        $totalPelangganShift++;
        $totalOmsetShift += $totalTagihanSesi;

        echo 'Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ';
        $lanjutSesi = bacaInteger($tokenBuffer);

        while ($lanjutSesi !== 1 && $lanjutSesi !== 0) {
            echo '[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ';
            $lanjutSesi = bacaInteger($tokenBuffer);
        }
        echo "\n";
    } while ($lanjutSesi === 1);

    // --------------------------------------------------------------------
    // 4. PENUTUPAN SHIFT & FOOTER PROGRAM
    // --------------------------------------------------------------------
    cetakLaporanRekapitulasi(
        $namaPengembang,
        dapatkanWaktuSistem(),
        $totalPelangganShift,
        $totalOmsetShift
    );
    tampilkanFooterProgram(
        $namaPengembang,
        $namaMahasiswa,
        $npmMahasiswa,
        $kelasMahasiswa,
        $versiProgram
    );
}

main();

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
 *    [Mulai]
 *      -> main()
 *      -> tampilkanHeaderProgram(...)
 *      -> do {
 *           jalankanSesiTransaksi(...) -> dapatkanWaktuSistem() -> tampilkanEtalase(...)
 *           -> while ($lanjutBelanja === 1) { input + menu guarding -> hitungSubtotal(...) }
 *           -> hitung total kotor & validasi bayar tunai -> hitungKembalian(...)
 *           -> cetak nota belanja -> akumulasi $totalPelangganShift & $totalOmsetShift
 *         } while ($lanjutSesi === 1)
 *      -> cetakLaporanRekapitulasi(...)
 *      -> tampilkanFooterProgram(...)
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    a. date_default_timezone_set('Asia/Jakarta') & date('d-m-Y H:i:s'):
 *       - Secara bawaan, banyak instalasi PHP CLI memakai zona waktu UTC di php.ini.
 *         Pemanggilan date_default_timezone_set('Asia/Jakarta') menyelaraskan jam
 *         runtime PHP ke WIB (UTC+7) sebelum memanggil date().
 *       - Berbeda dengan C++ (<ctime> + struct tm + ostringstream), date('d-m-Y H:i:s')
 *         di PHP langsung membaca timestamp lokal sistem dan menghasilkan format
 *         tanggal-waktu Indonesia 2 digit (dd-mm-yyyy HH:mm:ss) dalam satu baris.
 *    b. fgets(STDIN) & exit(1):
 *       - PHP awalnya dirancang untuk server web, sehingga pembacaan input terminal
 *         dilakukan lewat stream konstanta STDIN menggunakan fgets(STDIN) (padanan 'cin'
 *         di C++). Jika stdin terputus (mengembalikan false), exit(1) mengakhiri skrip
 *         dengan kode error 1 (padanan 'return 1;' di C++).
 *    c. sprintf('%-Ns' / '%Ns') & declare(strict_types=1):
 *       - sprintf() memformat lebar kolom kiri/kanan secara lokal per baris tanpa
 *         mengubah state global (lebih aman dibanding manipulator cout << setw() di C++).
 *       - declare(strict_types=1) di baris atas memaksa PHP 8.4 memvalidasi tipe
 *         parameter int/string secara ketat seperti compiler C++.
 *
 * 3. PROSEDUR (void) VS FUNGSI BERPENILAI KEMBALI & PASS-BY-REFERENCE (&):
 *    - Di PHP 7.1+, prosedur dapat diberi tipe kembalian ': void' agar tidak boleh
 *      mengembalikan nilai (identik dengan 'void' di C++).
 *    - Fungsi berpenilai kembali (hitungSubtotal, hitungKembalian, dapatkanWaktuSistem)
 *      memiliki return type eksplisit ': int' atau ': string' dan mudah diuji terpisah.
 *    - Perhatikan tanda '&' pada parameter 'array &$tokenBuffer': ini adalah mekanisme
 *      pass-by-reference (identik dengan '&' di C++) agar perubahan antrean token input
 *      di dalam fungsi terbawa keluar ke pemanggilnya.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menulis tanda dolar '$' pada variabel (misal menulis 'totalTagihan' alih-alih
 *      '$totalTagihan'), yang langsung memicu error konstanta tidak terdefinisi di PHP.
 *    - Memakai operator '+' untuk menggabungkan teks (seperti di Python/JS); di PHP,
 *      penggabungan string WAJIB memakai titik '.', sedangkan '+' khusus penjumlahan angka!
 *    - Membandingkan hasil fgets(STDIN) tanpa trim(), sehingga karakter newline ("\n" atau
 *      "\r\n") ikut terbawa dan menggagalkan validasi angka/string.
 *    - Memakai '==' (loose comparison) alih-alih '===' (strict comparison) sehingga string
 *      kosong atau "0abc" bisa dianggap sama dengan angka 0 pada versi PHP lama.
 * ============================================================================
 */
