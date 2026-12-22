<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a40 (Manajemen Stok Dinamis di RAM, isStokCukup, & Clean Main) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Backend Web POS, API Kasir, & Enterprise Scripting)
 * Target UI    : Laravel / MVC Native (Aplikasi Web POS & REST API)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
 * Versi 2a40 melengkapi arsitektur Clean Main dari Versi 2a30 dengan mekanisme
 * manajemen stok dinamis di memori kerja (RAM) sebelum melangkah ke operasi
 * berkas permanen (Seri 2b) dan paradigma OOP murni (Seri 3a):
 * 1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
 *    Menambahkan array paralel `$stokBarang` di memori utama yang nilainya
 *    berkurang secara real-time setelah setiap transaksi dinyatakan lunas.
 * 2. Defensive Stock Guarding via Predikat `isStokCukup(...)`:
 *    Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
 *    sebelum barang diizinkan masuk ke buffer keranjang belanja.
 * 3. Two-Phase Commit via `kurangiStokMaster(...)`:
 *    Validasi stok dilakukan saat pilih barang (check phase), sedangkan mutasi
 *    pengurangan array stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
 * 4. Audit Sisa Stok Akhir Shift:
 *    Prosedur `cetakLaporanRekapitulasi(...)` kini menampilkan sisa stok seluruh
 *    produk master serta menandai item dengan stok kritis (<= 10 unit).
 * 5. Clean Main Architecture (<= 35 Baris):
 *    Fungsi `main()` tetap ringkas sebagai konduktor orkestrasi tingkat tinggi,
 *    masih murni prosedural/modular (BELUM memakai Class OOP).
 *
 * NAMING CONVENTIONS (STANDAR PENAMAAN INTERNASIONAL - ATURAN 4.3 & 12):
 * - Mengacu pada PHP-FIG PSR-1 & PSR-12, nama fungsi dan variabel lokal wajib
 *   menggunakan `camelCase` (contoh: `isStokCukup`, `layaniTransaksiPelanggan`),
 *   sedangkan konstanta menggunakan `UPPER_SNAKE_CASE` (contoh: `BATAS_STOK_KRITIS`).
 * - Lima variabel identitas template (`$namaPengembang`, `$namaMahasiswa`,
 *   `$npmMahasiswa`, `$kelasMahasiswa`, `$versiProgram`) mengikuti gaya
 *   `camelCase` agar seragam dengan template lintas bahasa pada Aturan 12.
 *
 * KOMPARASI SINTAKS PHP VS C++ (ATURAN 13):
 * - Output Terminal: `echo` dan `printf(...)` di PHP adalah padanan langsung dari
 *   `cout <<` dan manipulator `<iomanip>` (`setw`, `left`, `right`) di C++.
 * - Pass-by-Value vs Pass-by-Reference Array (`array &$stok`): Di C++, array
 *   otomatis dikirim sebagai alamat memori (pointer decay). Sebaliknya di PHP,
 *   array dikirim secara Copy-on-Write (salinan nilai)! Oleh karena itu kita WAJIB
 *   menulis simbol `&` pada `array &$stokMaster` agar mutasi stok menembus ke `main()`.
 * - Strict Typing: `declare(strict_types=1);` menegakkan kontrak tipe parameter
 *   dan return value seketat compiler C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program acuan dosen ini sengaja hanya memuat:
 * - 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
 * - Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
 *   tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
 * ============================================================================
 */

declare(strict_types=1);

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
// ============================================================================
$namaPengembang = "Rakhmat Dedi G";
$namaMahasiswa  = "Budi Santoso";
$npmMahasiswa   = "22081010099";
$kelasMahasiswa = "IF-26-PBO";
$versiProgram   = "Versi 2a40";

// First-Intro: Konstanta batas ambang stok kritis untuk audit akhir shift (Safety Stock)
const BATAS_STOK_KRITIS = 10;

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/**
 * Mencetak garis pembatas horizontal sepanjang n kolom (padanan loop cout di C++).
 */
function cetakGarisPemisah(string $karakter = "=", int $panjang = 80): void {
    echo str_repeat($karakter, $panjang) . "\n";
}

/**
 * Menampilkan spanduk toko dan identitas lengkap (Aturan 12) di awal sesi.
 */
function tampilkanHeaderProgram(): void {
    global $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram;
    cetakGarisPemisah("=", 80);
    echo "           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA\n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    echo "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah("=", 80);
    echo "MODUL PEMBELAJARAN : {$versiProgram} (Manajemen Stok Dinamis di RAM & Clean Main)\n";
    echo "PENGEMBANG BASELINE: {$namaPengembang}\n";
    echo "IDENTITAS KASIR    : {$namaMahasiswa} | NPM: {$npmMahasiswa} | Kelas: {$kelasMahasiswa}\n";
    echo "STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM\n";
    cetakGarisPemisah("-", 80);
}

/**
 * Menampilkan penutup shift operasional dan watermark identitas di akhir layar.
 */
function tampilkanFooterProgram(): void {
    global $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram;
    cetakGarisPemisah("=", 80);
    echo "           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP\n";
    echo "      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!\n";
    cetakGarisPemisah("=", 80);
    echo "Pengembang : {$namaPengembang} ({$versiProgram})\n";
    echo "Mahasiswa  : {$namaMahasiswa} | NPM: {$npmMahasiswa} | Kelas: {$kelasMahasiswa}\n";
    echo "Status     : Shift Kasir Selesai & Database Buffer Dikosongkan\n";
    cetakGarisPemisah("=", 80);
}

/**
 * Menampilkan katalog master produk 6 kolom lengkap dengan sisa stok real-time di RAM.
 */
function tampilkanEtalase(array $kode, array $nama, array $kategori, array $harga, array $stok, int $jumlahMaster): void {
    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "                      KATALOG ETALASE PRODUK TOKO AKTIF\n";
    cetakGarisPemisah("-", 80);
    // Specifier `%-...s` dan `%...s` menggantikan `left << setw(...)` dan `right << setw(...)` di C++
    printf("%-4s%-9s%-29s%-20s%6s%12s\n", "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga (Rp)");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < $jumlahMaster; $i++) {
        printf("%-4d%-9s%-29s%-20s%6d%12d\n", ($i + 1), $kode[$i], $nama[$i], $kategori[$i], $stok[$i], $harga[$i]);
    }
    cetakGarisPemisah("-", 80);
}

// ============================================================================
// BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
// ============================================================================

function hitungSubtotal(int $harga, int $kuantitas): int {
    return $harga * $kuantitas;
}

function hitungKembalian(int $totalTagihan, int $uangBayar): int {
    return $uangBayar - $totalTagihan;
}

function dapatkanWaktuSistem(): string {
    return "16-11-2026 10:30:00";
}

/**
 * First-Intro: Mutasi array stok master secara in-place menggunakan pass-by-reference (`&$stokMaster`).
 * Tanpa simbol `&`, PHP menyalin array sehingga pengurangan tidak berdampak ke `$stokBarang` di `main()`.
 */
function kurangiStokMaster(array &$stokMaster, array $keranjangIndeks, array $keranjangQty, int $jumlahItem): void {
    for ($i = 0; $i < $jumlahItem; $i++) {
        $idx = $keranjangIndeks[$i];
        $stokMaster[$idx] -= $keranjangQty[$i];
    }
}

// ============================================================================
// BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
// ============================================================================

function isPilihanValid(int $pilihan, int $jumlahMaster): bool {
    return ($pilihan >= 1 && $pilihan <= $jumlahMaster);
}

function isKuantitasValid(int $kuantitas): bool {
    return ($kuantitas > 0);
}

/**
 * First-Intro: Predikat overselling guard untuk memastikan kuantitas beli <= stok tersedia.
 */
function isStokCukup(int $stokTersedia, int $kuantitasBeli): bool {
    return ($kuantitasBeli <= $stokTersedia);
}

function isUangKurang(int $totalTagihan, int $uangBayar): bool {
    return ($uangBayar < $totalTagihan);
}

function isKonfirmasiValid(int $pilihan): bool {
    return ($pilihan === 0 || $pilihan === 1);
}

/**
 * First-Intro: Penjaga input STDIN via `fgets(STDIN)` & `preg_match` yang kebal huruf dan EOF.
 * Menggunakan parameter referensi `&$hasil` dan `&$isEof` persis seperti `int& hasil, bool& isEof` di C++.
 */
function bacaAngkaAman(string $prompt, int &$hasil, bool &$isEof): bool {
    $isEof = false;
    if ($prompt !== "") {
        echo $prompt;
    }
    $line = fgets(STDIN); // First-Intro: baca satu baris penuh dari STDIN secara aman
    if ($line === false) {
        $isEof = true;
        $hasil = 0;
        return false;
    }
    $trimmed = trim($line);
    if (preg_match('/^-?\d+$/', $trimmed) === 1) { // First-Intro: validasi integer bertanda via regex
        $hasil = (int)$trimmed;
        return true;
    }
    $hasil = -1;
    return false;
}

// ============================================================================
// BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
// ============================================================================

/**
 * Mencetak omset harian, rata-rata transaksi, dan audit sisa stok seluruh produk di RAM.
 */
function cetakLaporanRekapitulasi(
    int $totalPelanggan,
    int $totalOmset,
    string $waktuTutup,
    array $kode,
    array $nama,
    array $stok,
    int $jumlahMaster
): void {
    global $namaMahasiswa;
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR\n";
    echo "       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT\n";
    cetakGarisPemisah("=", 80);
    printf("%-35s: %s WIB\n", "Waktu Penutupan Kasir", $waktuTutup);
    printf("%-35s: %s\n", "Operator Kasir Bertugas", "{$namaMahasiswa} (Kasir Shift Pagi)");
    printf("%-35s: %d Orang\n", "Total Pelanggan Dilayani", $totalPelanggan);
    printf("%-35s: Rp %d\n", "Total Omset Penjualan Bersih", $totalOmset);
    cetakGarisPemisah("-", 80);
    if ($totalPelanggan > 0) {
        $rataRata = intdiv($totalOmset, $totalPelanggan); // Pembagian integer murni setara `/` int di C++
        printf("%-35s: Rp %d\n", "Rata-rata Transaksi / Pelanggan", $rataRata);
    } else {
        printf("%-35s: Rp 0\n", "Rata-rata Transaksi / Pelanggan");
    }
    printf("%-35s: %s\n", "Status Kas Laci Transaksi", "BALANCE / COCOK SESUAI SISTEM");
    cetakGarisPemisah("-", 80);
    echo "AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:\n";
    for ($i = 0; $i < $jumlahMaster; $i++) {
        $statusKritis = ($stok[$i] <= BATAS_STOK_KRITIS) ? " [STATUS: STOK KRITIS!]" : "";
        printf("- %s: %-27s: Sisa %d unit%s\n", $kode[$i], $nama[$i], $stok[$i], $statusKritis);
    }
    cetakGarisPemisah("=", 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
// ============================================================================

/**
 * Mengelola satu siklus transaksi konsumen dengan Two-Phase Commit di RAM.
 * Parameter `&$stok` diteruskan by-reference agar mutasi dari kurangiStokMaster() tembus ke main().
 */
function layaniTransaksiPelanggan(
    int $noPelanggan,
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    array &$stok,
    int $jumlahMaster
): int {
    global $namaMahasiswa;
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                   PELAYANAN TRANSAKSI KONSUMEN #{$noPelanggan}\n";
    cetakGarisPemisah("=", 80);

    // Buffer keranjang lokal: otomatis dialokasikan ulang & bersih untuk setiap pelanggan
    $kapasitasKeranjang = 10;
    $keranjangIndeks = [];
    $keranjangQty = [];
    $keranjangSubtotal = [];
    $tambahBarangLagi = 1;

    do {
        tampilkanEtalase($kode, $nama, $kategori, $harga, $stok, $jumlahMaster);

        $pilihanNomor = 0;
        $kuantitasBeli = 0;
        $idx = -1;
        $stokTersedia = 0;

        // Pilih barang dengan guarding nomor etalase & cek apakah stok tersedia masih ada
        while (true) {
            do {
                $isEof = false;
                $ok = bacaAngkaAman("Pilih Nomor Barang (1 - {$jumlahMaster}): ", $pilihanNomor, $isEof);
                if (!$ok && $isEof) {
                    return 0;
                }
                if (!isPilihanValid($pilihanNomor, $jumlahMaster)) {
                    echo "[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.\n";
                }
            } while (!isPilihanValid($pilihanNomor, $jumlahMaster));

            $idx = $pilihanNomor - 1;
            $qtyDiKeranjang = 0;
            for ($i = 0; $i < count($keranjangIndeks); $i++) {
                if ($keranjangIndeks[$i] === $idx) {
                    $qtyDiKeranjang += $keranjangQty[$i];
                }
            }
            $stokTersedia = $stok[$idx] - $qtyDiKeranjang;
            if ($stokTersedia <= 0) {
                echo "[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.\n";
                continue;
            }
            break;
        }

        // Input kuantitas dengan double guarding: harus > 0 DAN tidak melebihi stok tersedia
        while (true) {
            $isEof = false;
            $ok = bacaAngkaAman("Masukkan Kuantitas Pembelian (unit > 0): ", $kuantitasBeli, $isEof);
            if (!$ok && $isEof) {
                return 0;
            }
            if (!isKuantitasValid($kuantitasBeli)) {
                echo "[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.\n";
                continue;
            }
            if (!isStokCukup($stokTersedia, $kuantitasBeli)) {
                echo "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: {$stokTersedia} unit. Silakan ulangi.\n";
                continue;
            }
            break;
        }

        // Catat ke keranjang lokal (Check Phase selesai; stok master belum dikurangi sebelum bayar!)
        $subtotal = hitungSubtotal($harga[$idx], $kuantitasBeli);
        $keranjangIndeks[]   = $idx;
        $keranjangQty[]      = $kuantitasBeli;
        $keranjangSubtotal[] = $subtotal;

        echo ">> {$nama[$idx]} ({$kuantitasBeli} unit) berhasil ditambahkan ke keranjang.\n";

        if (count($keranjangIndeks) < $kapasitasKeranjang) {
            do {
                $isEof = false;
                $ok = bacaAngkaAman("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ", $tambahBarangLagi, $isEof);
                if (!$ok && $isEof) {
                    $tambahBarangLagi = 0;
                    break;
                }
                if (!isKonfirmasiValid($tambahBarangLagi)) {
                    echo "[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).\n";
                }
            } while (!isKonfirmasiValid($tambahBarangLagi));
        } else {
            echo "\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).\n";
            $tambahBarangLagi = 0;
        }
    } while ($tambahBarangLagi === 1);

    $totalTagihanBersih = array_sum($keranjangSubtotal);

    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "TOTAL TAGIHAN BELANJA PELANGGAN #{$noPelanggan} : Rp {$totalTagihanBersih}\n";
    cetakGarisPemisah("-", 80);

    // Proses pembayaran tunai dengan guarding uang kurang
    $uangBayar = 0;
    do {
        $isEof = false;
        $ok = bacaAngkaAman("Masukkan Nominal Uang Bayar Tunai (Rp): ", $uangBayar, $isEof);
        if (!$ok) {
            if ($isEof) {
                return 0;
            }
            $uangBayar = 0;
        }
        if (isUangKurang($totalTagihanBersih, $uangBayar)) {
            $selisihKurang = $totalTagihanBersih - $uangBayar;
            echo "[PERINGATAN] Uang pembayaran kurang sebesar Rp {$selisihKurang}! Transaksi belum dapat diselesaikan.\n";
        }
    } while (isUangKurang($totalTagihanBersih, $uangBayar));

    // Commit Phase: pembayaran sah & lunas -> mutasi stok master toko di memori RAM!
    kurangiStokMaster($stok, $keranjangIndeks, $keranjangQty, count($keranjangIndeks));

    $uangKembalian = hitungKembalian($totalTagihanBersih, $uangBayar);
    $waktuTransaksi = dapatkanWaktuSistem();

    // Cetak nota struk belanja (specifier `%03d` menggantikan `setw(3) << setfill('0')` di C++)
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                    STRUK BELANJA WARUNG MAKMUR JAYA\n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    echo "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah("-", 80);
    printf("%-20s: TRX-%s%s-%03d\n", "No. Transaksi", substr($waktuTransaksi, 0, 2), substr($waktuTransaksi, 3, 2), $noPelanggan);
    printf("%-20s: %s WIB\n", "Waktu Transaksi", $waktuTransaksi);
    printf("%-20s: %s\n", "Kasir Melayani", "{$namaMahasiswa} (Shift Pagi)");
    cetakGarisPemisah("-", 80);
    printf("%-4s%-38s%-8s%-14s%14s\n", "No", "Nama Barang", "Qty", "Harga (Rp)", "Subtotal (Rp)");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < count($keranjangIndeks); $i++) {
        $idx = $keranjangIndeks[$i];
        printf("%-4d%-38s%-8d%-14d%14d\n", ($i + 1), $nama[$idx], $keranjangQty[$i], $harga[$idx], $keranjangSubtotal[$i]);
    }

    cetakGarisPemisah("-", 80);
    printf("%-64s%14d\n", "TOTAL TAGIHAN BERSIH", $totalTagihanBersih);
    printf("%-64s%14d\n", "UANG BAYAR TUNAI", $uangBayar);
    printf("%-64s%14d\n", "UANG KEMBALIAN", $uangKembalian);
    cetakGarisPemisah("=", 80);
    echo "INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:\n";
    echo "1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).\n";
    echo "2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.\n";
    echo "3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.\n";
    cetakGarisPemisah("=", 80);

    return $totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

function main(): void {
    $jumlahMaster = 4;
    $kodeBarang     = ["BRG04", "BRG19", "BRG10", "BRG13"];
    $namaBarang     = ["Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g"];
    $kategoriBarang = ["Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji"];
    $hargaBarang    = [28500, 13000, 27000, 3500];
    $stokBarang     = [15, 30, 12, 85]; // First-Intro: array stok dinamis di RAM
    $totalPelangganDilayani = 0;
    $totalOmsetHarian = 0;
    $lanjutSesiKasir = 1;

    tampilkanHeaderProgram();
    do {
        $totalPelangganDilayani++;
        $totalOmsetHarian += layaniTransaksiPelanggan($totalPelangganDilayani, $kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang, $stokBarang, $jumlahMaster);
        do {
            $isEof = false;
            $ok = bacaAngkaAman("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", $lanjutSesiKasir, $isEof);
            if (!$ok && $isEof) {
                $lanjutSesiKasir = 0;
                break;
            }
            if (!isKonfirmasiValid($lanjutSesiKasir)) {
                echo "[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n";
            }
        } while (!isKonfirmasiValid($lanjutSesiKasir));
    } while ($lanjutSesiKasir === 1);

    cetakLaporanRekapitulasi($totalPelangganDilayani, $totalOmsetHarian, dapatkanWaktuSistem(), $kodeBarang, $namaBarang, $stokBarang, $jumlahMaster);
    tampilkanFooterProgram();
}

try {
    main();
} catch (Throwable $err) {
    fwrite(STDERR, "[FATAL ERROR] Kegagalan sistem tidak terduga: " . $err->getMessage() . "\n");
    exit(1);
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          │
 *          ├──> Inisialisasi 4 Produk Master & $stokBarang[] di Memori RAM
 *          ├──> tampilkanHeaderProgram() (Cetak identitas Aturan 12)
 *          │
 *          └──> [PERULANGAN MULTI-SESI KASIR (do-while)]:
 *                    │
 *                    ├──> $totalPelangganDilayani++
 *                    ├──> layaniTransaksiPelanggan(..., &$stokBarang, $jumlahMaster)
 *                    │         ├──> tampilkanEtalase() -> Tampilkan sisa stok real-time
 *                    │         ├──> Validasi pilihan + kuantitas > 0 + isStokCukup()
 *                    │         ├──> Simpan ke buffer keranjang lokal (Check Phase)
 *                    │         ├──> Validasi bayar tunai via isUangKurang()
 *                    │         ├──> kurangiStokMaster() -> Mutasi stok di RAM (Commit Phase)
 *                    │         ├──> Cetak struk dengan specifier %03d
 *                    │         └──> RETURN $totalTagihanBersih ke main()
 *                    │
 *                    ├──> $totalOmsetHarian += $tagihanSesi
 *                    └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
 *          │
 *          ├──> cetakLaporanRekapitulasi(..., $stokBarang, ...) -> Audit stok akhir shift
 *          ├──> tampilkanFooterProgram()
 *          └──> [Selesai: exit 0 / exit(1) bila error fatal]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE):
 *    - Pass-by-Reference Array di PHP (`array &$stokMaster`) vs C++ (`int stok[]`):
 *      Di C++, array otomatis meluruh menjadi pointer alamat memori saat dikirim ke fungsi.
 *      Di PHP, array menggunakan mekanisme Copy-on-Write (pass-by-value), sehingga perubahan
 *      elemen array di dalam fungsi tidak mengubah array pemanggil kecuali parameter diawali `&`.
 *      Menambahkan `&` pada `$stok` di `layaniTransaksiPelanggan` dan `$stokMaster` di
 *      `kurangiStokMaster` membuat mutasi stok bekerja persis seperti C++.
 *    - Two-Phase Commit in RAM:
 *      Stok master baru dikurangi pada Commit Phase setelah pembayaran tunai valid.
 *      Jika terjadi EOF atau kegagalan bayar, integritas stok RAM tetap terjaga.
 *    - Penanganan `fgets(STDIN)` & `preg_match('/^-?\d+$/', $trimmed)`:
 *      `fgets(STDIN)` mengembalikan `false` saat stream berakhir (EOF), setara `cin.eof()`
 *      di C++. Penggunaan regex `/^-?\d+$/` juga menerima bilangan negatif secara akurat
 *      agar memicu peringatan uang kurang seperti `cin >>` di C++.
 *    - Format Padding `%03d` pada `printf`:
 *      Berbeda dengan `setfill('0')` di C++ yang bersifat persisten pada `cout`,
 *      specifier `%03d` pada `printf` hanya berlaku lokal untuk satu argumen angka itu saja.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menulis `&` pada parameter `array &$stokMaster`:
 *      Program tetap berjalan tanpa error sintaks, tetapi saat transaksi kedua dan audit
 *      akhir shift dimulai, stok barang di RAM kembali utuh (tidak pernah berkurang!).
 *    - Mengandalkan `ctype_digit()` untuk semua input angka:
 *      `ctype_digit("-5000")` menghasilkan `false` karena ada tanda minus `-`, sehingga
 *      perlu `preg_match('/^-?\d+$/', ...)` bila ingin menangani angka negatif persis C++.
 *    - Lupa `global` untuk variabel identitas di dalam fungsi:
 *      Pada PHP, variabel di luar fungsi tidak otomatis terlihat di dalam scope fungsi
 *      (berbeda dengan C++ atau Python read-only global) kecuali dideklarasikan `global`.
 *    - Tidak memeriksa `$line === false` setelah `fgets(STDIN)`:
 *      Saat input pipa berakhir (EOF), `trim(false)` di PHP 8.4 memicu deprecation notice
 *      atau mengulang loop tanpa henti.
 */
