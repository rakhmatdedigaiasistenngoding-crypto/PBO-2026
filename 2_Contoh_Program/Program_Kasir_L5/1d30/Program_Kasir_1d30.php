<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d30 (Sesi Kasir Berulang via 'do-while' & Rekapitulasi Shift) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Server-Side Scripting & Web POS Backbone)
 * Target UI    : Laravel / MVC Web-Based POS (Aplikasi Kasir Berbasis Web)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari transaksi
 * tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
 * 1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
 *    'do { ... } while ($lanjutSesi == 1);' agar kasir minimal melayani 1
 *    pelanggan sebelum ditanya apakah ingin lanjut ke pelanggan berikutnya.
 * 2. Melakukan State Reset di awal setiap putaran 'do' sehingga keranjang,
 *    subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
 * 3. Menyediakan akumulator harian ($totalPelanggan & $totalPendapatanKasir)
 *    di luar loop 'do-while' untuk mencetak Laporan Rekapitulasi Tutup Shift.
 * 4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
 *    tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (PHP-FIG PSR-1 & PSR-12):
 * - Variabel lokal, parameter, dan fungsi pembantu : camelCase (mis. $totalPelanggan)
 * - Konstanta global / batas bisnis                : UPPER_SNAKE_CASE (mis. MAX_KERANJANG)
 * - Catatan kompromi penamaan Aturan 12 vs PSR-12:
 *   Variabel template identitas ($namaPengembang, $namaMahasiswa, $npmMahasiswa,
 *   $kelasMahasiswa, $versiProgram) memakai gaya camelCase sesuai kontrak wajib
 *   Aturan 12 agar siap langsung diisi oleh mahasiswa.
 *
 * JEMBATAN PEMAHAMAN C++ KE PHP (ATURAN 13):
 * - Variabel Dollar ($): Di C++, variabel ditulis 'int lanjutSesi = 0;'. Di PHP,
 *   setiap variabel WAJIB diawali tanda '$' ('$lanjutSesi = 0;') dan bertipe dinamis.
 * - Output Terminal: 'echo' dan 'sprintf()' di PHP adalah padanan dari
 *   'cout <<' dan 'setw()' di C++ untuk mencetak teks serta meratakan kolom tabel.
 * - Input Terminal: 'fgets(STDIN)' membaca satu baris input dari konsol (padanan
 *   dari 'cin >>' di C++) dan mengembalikan 'false' saat aliran input mencapai EOF.
 * - Pembagian Bulat: Di C++, 'total * 5 / 100' otomatis bulat. Di PHP, operator
 *   '/' bisa menghasilkan float, jadi kita memakai 'intdiv($total * 5, 100)'.
 * - Perulangan 'do-while': PHP mendukung sintaks 'do { ... } while ($lanjutSesi == 1);'
 *   yang identik persis dengan C++, lengkap dengan titik koma ';' di akhir.
 * - Paradigma Prosedural: Fungsi pembantu di file ini (mis. formatRupiah,
 *   cetakStruk) masih subprogram prosedural independen, bukan Method objek OOP.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
 *   (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang MAX_KERANJANG = 10.
 * - Atribut stok gudang dan ukuran/satuan kemasan sengaja dihilangkan agar
 *   dilengkapi mahasiswa menjadi 10 barang pilihan dengan akhiran NPM.
 * ============================================================================
 */

// ============================================================================
// KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
// ============================================================================
const JUMLAH_MASTER = 4;
const MAX_KERANJANG = 10;

// Variabel template identitas wajib Aturan 12 (silakan isi sesuai data mahasiswa)
$namaPengembang = "Rakhmat Dedi G";
$namaMahasiswa  = "Budi Santoso";
$npmMahasiswa   = "22081010099";
$kelasMahasiswa = "IF-26-PBO";
$versiProgram   = "Versi 1d30";

// ============================================================================
// SUBPROGRAM PROSEDURAL PEMBANTU (NON-OOP)
// ============================================================================

/**
 * Memformat angka nominal bulat menjadi string pemisah ribuan bertitik (mis. 97.850).
 */
function formatRupiah(int $nominal): string
{
    // number_format bawaan PHP langsung mengatur 0 desimal, ',' desimal, '.' pemisah ribuan
    return number_format($nominal, 0, ',', '.');
}

/**
 * Membaca bilangan bulat dari STDIN secara defensif terhadap input non-numerik dan EOF.
 * Mengembalikan false apabila aliran input mencapai End-Of-File (EOF) agar loop aman.
 */
function bacaAngkaAman(string $prompt, int &$hasil): bool
{
    while (true) {
        echo $prompt;
        // fgets(STDIN) membaca 1 baris dari terminal & mengembalikan false jika EOF (First-Intro 1d30)
        $baris = fgets(STDIN);
        if ($baris === false) {
            return false;
        }

        $teks = trim($baris);
        // preg_match mengecek pola bilangan bulat bertanda agar input huruf/desimal langsung ditolak
        if (preg_match('/^[+-]?\d+$/', $teks) === 1) {
            $hasil = (int) $teks;
            return true;
        }

        echo "[Peringatan]: Input harus berupa angka bulat yang valid!\n";
    }
}

/**
 * Meminta pilihan biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
 * Mengembalikan false jika aliran input mencapai EOF.
 */
function konfirmasiBinerAman(string $prompt, string $pesanSalah, int &$hasil): bool
{
    if (!bacaAngkaAman($prompt, $hasil)) {
        return false;
    }

    // Pengaman Menu (Menu Guarding) memakai hukum De Morgan: != 1 && != 0 (identik dengan C++)
    while ($hasil != 1 && $hasil != 0) {
        echo $pesanSalah . "\n";
        if (!bacaAngkaAman($prompt, $hasil)) {
            return false;
        }
    }

    return true;
}

/**
 * Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi.
 */
function tampilkanHeader(): void
{
    global $versiProgram, $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa;

    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30\n";
    echo "Versi Program : {$versiProgram}\n";
    echo "Pengembang    : {$namaPengembang}\n";
    echo "Programmer    : {$namaMahasiswa}\n";
    echo "NPM           : {$npmMahasiswa}\n";
    echo "Kelas         : {$kelasMahasiswa}\n";
    echo "======================================================================\n";
    echo "\n";
}

/**
 * Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'.
 */
function tampilkanEtalase(array $katalog, array $harga, int $jumlahItem): void
{
    echo "DAFTAR PRODUK PILIHAN DI ETALASE:\n";
    echo "----------------------------------------------------------------------\n";
    // sprintf("%-4s", ...) meratakan teks ke kiri (padanan left << setw(4) di C++)
    echo sprintf("%-4s%-8s%-24s%-20s%s\n", "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan");
    echo "----------------------------------------------------------------------\n";

    for ($i = 0; $i < $jumlahItem; $i++) {
        $hargaFmt = "Rp " . formatRupiah($harga[$i]);
        echo sprintf(
            "%-4d%-8s%-24s%-20s%s\n",
            $i + 1,
            $katalog[$i][0],
            $katalog[$i][1],
            $katalog[$i][2],
            $hargaFmt
        );
    }

    echo "----------------------------------------------------------------------\n";
    echo "[Info]: {$jumlahItem} Produk berhasil dimuat ke etalase.\n";
    echo "\n";
}

/**
 * Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian.
 */
function cetakStruk(
    array $katalog,
    array $harga,
    array $keranjangPilihan,
    array $keranjangQty,
    array $subtotalItem,
    int $jumlahItemTerpilih,
    int $totalKotor,
    int $diskon,
    int $totalAkhir,
    int $uangBayar,
    int $uangKembalian,
    int $nomorPelanggan
): void {
    global $namaPengembang;

    echo "======================================================================\n";
    echo "                     STRUK PEMBELIAN KONSUMEN\n";
    echo "                       WARUNG MAKMUR JAYA\n";
    echo "                    Kasir : {$namaPengembang}\n";
    echo "======================================================================\n";
    echo sprintf("%-4s%-24s%-16s%-6s%s\n", "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal");
    echo "----------------------------------------------------------------------\n";

    for ($j = 0; $j < $jumlahItemTerpilih; $j++) {
        $idx = $keranjangPilihan[$j];
        echo sprintf(
            "%-4d%-24sRp %-13s%-6dRp %s\n",
            $j + 1,
            $katalog[$idx][1],
            formatRupiah($harga[$idx]),
            $keranjangQty[$j],
            formatRupiah($subtotalItem[$j])
        );
    }

    echo "----------------------------------------------------------------------\n";
    $labelDiskon = $diskon > 0 ? "Diskon Belanja (5%)" : "Diskon Belanja (0%)";
    echo sprintf("%-28s: Rp %s\n", "Total Belanja Kotor", formatRupiah($totalKotor));
    echo sprintf("%-28s: Rp %s\n", $labelDiskon, formatRupiah($diskon));
    echo sprintf("%-28s: Rp %s\n", "Total Tagihan Akhir", formatRupiah($totalAkhir));
    echo "----------------------------------------------------------------------\n";
    echo sprintf("%-28s: Rp %s\n", "Uang Tunai Diserahkan", formatRupiah($uangBayar));
    echo sprintf("%-28s: Rp %s\n", "Uang Kembalian", formatRupiah($uangKembalian));
    echo "======================================================================\n";
    echo "[Info]: Transaksi Pelanggan ke-{$nomorPelanggan} berhasil diselesaikan.\n";
    echo "\n";
}

/**
 * Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12.
 */
function tampilkanRekapDanFooter(int $totalPelanggan, int $totalPendapatanKasir): void
{
    global $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram;

    echo "======================================================================\n";
    echo "             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR\n";
    echo "                         WARUNG MAKMUR JAYA\n";
    echo "                    Penanggung Jawab : {$namaPengembang}\n";
    echo "======================================================================\n";
    echo sprintf("%-28s: %d Transaksi\n", "Jumlah Pelanggan Dilayani", $totalPelanggan);
    echo sprintf("%-28s: Rp %s\n", "Total Omset / Pendapatan", formatRupiah($totalPendapatanKasir));
    echo sprintf("%-28s: %s\n", "Status Operasional Kasir", "SHIFT SELESAI (KASIR RESMI DITUTUP)");
    echo "======================================================================\n";
    echo "\n";

    echo "======================================================================\n";
    echo "PROGRAM KASIR SELESAI DITUTUP\n";
    echo "Rekapitulasi penjualan harian telah tersimpan dan diverifikasi.\n";
    echo "Versi Program   : {$versiProgram}\n";
    echo "Pengembang      : {$namaPengembang}\n";
    echo "Dikerjakan oleh : {$namaMahasiswa} ({$npmMahasiswa}) - Kelas: {$kelasMahasiswa}\n";
    echo "======================================================================\n";
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// ============================================================================
function main(): void
{
    // 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
    $katalogBarang = [
        ["BRG11", "Sabun Mandi Antiseptik", "Perlengkapan Rumah"],
        ["BRG16", "Saus Sambal Pedas", "Bumbu Dapur"],
        ["BRG13", "Pasta Gigi Herbal", "Perlengkapan Rumah"],
        ["BRG10", "Biskuit Kelapa Gurih", "Makanan"],
    ];
    $hargaBarang = [5000, 8500, 14500, 9000];

    // 2. Akumulator Harian di luar loop 'do-while' agar nilainya bertahan antar-sesi
    $totalPelanggan = 0;
    $totalPendapatanKasir = 0;
    $lanjutSesi = 0;
    $eofTerdeteksi = false;

    tampilkanHeader();

    // 3. Siklus Sesi Multi-Pelanggan berbasis Post-Condition Loop ('do-while')
    do {
        // State Reset: wajib bersihkan variabel transaksi di awal tiap putaran biar struk tak bocor
        $keranjangPilihan = array_fill(0, MAX_KERANJANG, 0);
        $keranjangQty = array_fill(0, MAX_KERANJANG, 0);
        $subtotalItem = array_fill(0, MAX_KERANJANG, 0);
        $jumlahItemTerpilih = 0;
        $lanjutBelanja = 1;
        $totalBelanjaKotor = 0;
        $diskonBelanja = 0;
        $totalTagihanAkhir = 0;
        $uangBayar = 0;
        $uangKembalian = 0;

        $nomorSesi = $totalPelanggan + 1;
        echo "======================================================================\n";
        echo "SESI TRANSAKSI KASIR - PELANGGAN KE-{$nomorSesi}\n";
        echo "======================================================================\n";

        tampilkanEtalase($katalogBarang, $hargaBarang, JUMLAH_MASTER);

        // Input keranjang dinamis dengan pengaman menu 1/0 & batas buffer array
        echo "--- INPUT TRANSAKSI PEMBELIAN ---\n";
        while ($lanjutBelanja == 1 && $jumlahItemTerpilih < MAX_KERANJANG) {
            $pilihanMenu = 0;
            if (!bacaAngkaAman("Pilih Nomor Barang (1-4) : ", $pilihanMenu)) {
                $eofTerdeteksi = true;
                break;
            }

            if ($pilihanMenu < 1 || $pilihanMenu > JUMLAH_MASTER) {
                echo "[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai " . JUMLAH_MASTER . ".\n\n";
                continue;
            }

            $idx = $pilihanMenu - 1;
            $qtyInput = 0;
            while ($qtyInput <= 0) {
                if (!bacaAngkaAman("Jumlah Beli " . $katalogBarang[$idx][1] . " : ", $qtyInput)) {
                    $eofTerdeteksi = true;
                    break;
                }
                if ($qtyInput <= 0) {
                    echo "[Peringatan]: Kuantitas harus minimal 1!\n";
                }
            }
            if ($eofTerdeteksi) {
                break;
            }

            $keranjangPilihan[$jumlahItemTerpilih] = $idx;
            $keranjangQty[$jumlahItemTerpilih] = $qtyInput;
            $jumlahItemTerpilih++;

            if ($jumlahItemTerpilih < MAX_KERANJANG) {
                if (!konfirmasiBinerAman(
                    "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ",
                    "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai.",
                    $lanjutBelanja
                )) {
                    $eofTerdeteksi = true;
                    break;
                }
                echo "\n";
            } else {
                echo "[Info]: Kapasitas maksimum keranjang (" . MAX_KERANJANG . " item) tercapai.\n\n";
                $lanjutBelanja = 0;
            }
        }

        if ($eofTerdeteksi || $jumlahItemTerpilih == 0) {
            break;
        }

        // Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
        for ($j = 0; $j < $jumlahItemTerpilih; $j++) {
            $idx = $keranjangPilihan[$j];
            $subtotalItem[$j] = $hargaBarang[$idx] * $keranjangQty[$j];
            $totalBelanjaKotor += $subtotalItem[$j];
        }
        if ($totalBelanjaKotor >= 100000) {
            // intdiv() melakukan pembagian bilangan bulat murni tanpa sisa desimal (First-Intro 1d30)
            $diskonBelanja = intdiv($totalBelanjaKotor * 5, 100);
        }
        $totalTagihanAkhir = $totalBelanjaKotor - $diskonBelanja;

        // Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
        echo "======================================================================\n";
        $labelPotongan = $diskonBelanja > 0 ? "Potongan Diskon (5%)" : "Potongan Diskon (0%)";
        echo sprintf("%-22s: Rp %s\n", "Total Tagihan Kotor", formatRupiah($totalBelanjaKotor));
        echo sprintf("%-22s: Rp %s\n", $labelPotongan, formatRupiah($diskonBelanja));
        echo sprintf("%-22s: Rp %s\n", "Total Tagihan Akhir", formatRupiah($totalTagihanAkhir));
        echo "======================================================================\n";

        if (!bacaAngkaAman("Masukkan Uang Tunai   : Rp ", $uangBayar)) {
            break;
        }
        while ($uangBayar < $totalTagihanAkhir) {
            $uangKurang = $totalTagihanAkhir - $uangBayar;
            echo "[Peringatan]: Uang pembayaran kurang Rp " . formatRupiah($uangKurang)
                . "! Total tagihan: Rp " . formatRupiah($totalTagihanAkhir) . "\n";
            if (!bacaAngkaAman("Silakan masukkan nominal uang yang mencukupi: Rp ", $uangBayar)) {
                $eofTerdeteksi = true;
                break;
            }
        }
        if ($eofTerdeteksi) {
            break;
        }

        $uangKembalian = $uangBayar - $totalTagihanAkhir;
        echo "\n";

        // Cetak struk & akumulasikan ke laporan harian
        $totalPelanggan++;
        $totalPendapatanKasir += $totalTagihanAkhir;
        cetakStruk(
            $katalogBarang,
            $hargaBarang,
            $keranjangPilihan,
            $keranjangQty,
            $subtotalItem,
            $jumlahItemTerpilih,
            $totalBelanjaKotor,
            $diskonBelanja,
            $totalTagihanAkhir,
            $uangBayar,
            $uangKembalian,
            $totalPelanggan
        );

        // Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
        echo "----------------------------------------------------------------------\n";
        if (!konfirmasiBinerAman(
            "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
            "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!",
            $lanjutSesi
        )) {
            break;
        }
        echo "\n";
    } while ($lanjutSesi == 1); // Wajib diakhiri titik koma ';' pada sintaks do-while PHP

    tampilkanRekapDanFooter($totalPelanggan, $totalPendapatanKasir);
}

main();

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
 *      -> [Cetak Header Identitas Aturan 12]
 *      -> DO {
 *           [State Reset Variabel Sesi]
 *           -> [Tampilkan Etalase via 'for']
 *           -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
 *           -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
 *           -> [Validasi Pembayaran Kurang via 'while']
 *           -> [Cetak Struk & Akumulasi $totalPelanggan / $totalPendapatanKasir]
 *           -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
 *         } WHILE ($lanjutSesi == 1);
 *      -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
 *      -> [SELESAI]
 *
 * 2. CATATAN TEKNIS & PEMBEDA ANTAR BAHASA (ATURAN 13 & 21):
 *    - Pembacaan STDIN via 'fgets(STDIN)' & Validasi 'preg_match()':
 *      Jika langsung memakai '(int) trim(fgets(STDIN))', input huruf seperti
 *      'abc' diam-diam diubah PHP menjadi 0 (silent type juggling). Dengan
 *      memeriksa regex '/^[+-]?\d+$/' terlebih dahulu dan mengecek '$baris === false'
 *      untuk EOF, fungsi bacaAngkaAman() dapat menolak huruf maupun menghentikan
 *      loop secara aman saat pipe input selesai.
 *    - Fungsi 'intdiv()' untuk Pembagian Bulat:
 *      Berbeda dengan C++ yang otomatis membulatkan pembagian antar-integer,
 *      operator '/' di PHP mengembalikan float bila ada sisa bagi. Memakai
 *      'intdiv($totalBelanjaKotor * 5, 100)' menjamin hasil selalu integer murni.
 *    - Pass-by-Reference ('int &$hasil') pada Parameter Fungsi:
 *      Tanda '&' pada parameter '$hasil' mirip dengan 'long long& hasil' di C++,
 *      sehingga fungsi pembantu dapat langsung mengisi variabel milik pemanggil
 *      sambil mengembalikan nilai boolean status sukses/EOF.
 *    - Perbandingan 'do-while' Lintas Bahasa:
 *      * PHP / C++ / Java / C# / JS / TS / Kotlin / Dart: punya sintaks native
 *        'do { ... } while (kondisi);'.
 *      * Python: tidak punya 'do-while', sehingga memakai 'while True: ... break'.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menulis tanda '$' di depan nama variabel (mis. menulis 'lanjutSesi'
 *      tanpa '$'), yang memicu ParseError atau dianggap konstanta tak terdefinisi.
 *    - Lupa titik koma (;) setelah '} while ($lanjutSesi == 1);' yang memicu
 *      syntax error pada parser PHP.
 *    - Menaruh '$totalPelanggan = 0;' di dalam blok 'do', sehingga hitungan
 *      pelanggan terus ter-reset dan rekap shift selalu mencatat 1 transaksi.
 *    - Memakai operator OR ('||') pada Menu Guarding:
 *      'while ($lanjutSesi != 1 || $lanjutSesi != 0)' selalu bernilai true!
 *      Gunakan AND ('&&') sesuai hukum De Morgan.
 *    - Menggunakan '(int) fgets(STDIN)' tanpa memeriksa '=== false', sehingga
 *      skrip terjebak infinite loop saat menerima sinyal End-Of-File (EOF).
 * ============================================================================
 */
