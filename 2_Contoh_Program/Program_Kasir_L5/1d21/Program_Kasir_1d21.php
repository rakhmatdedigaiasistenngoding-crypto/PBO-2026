<?php
declare(strict_types=1); // Aturan 21: Mengaktifkan strict typing PHP agar pemeriksaan tipe argumen/return seketat C++

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Pembanding Sintaks C++ Baseline)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Web & Backend Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d21:
 * Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
 * kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
 * 1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
 *    biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
 * 2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
 *    'while ($lanjutBelanja !== 1 && $lanjutBelanja !== 0)' untuk menolak
 *    angka selain 1 dan 0 secara berulang hingga valid.
 * 3. Mempertahankan validasi kuantitas positif ('while ($qtyInput <= 0)') dan
 *    validasi pembayaran kurang ('while ($uangBayar < $totalTagihanAkhir)').
 * 4. Menjaga keamanan aliran input ('fgets(STDIN)') terhadap input non-numerik
 *    dan kondisi EOF (End-Of-File).
 *
 * STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - PHP-FIG PSR-1 & PSR-12):
 * - Konstanta global/modul              : UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER,
 *   MAX_KERANJANG, BATAS_DISKON). Sama seperti konvensi konstanta di C++.
 * - Nama fungsi & variabel lokal        : camelCase (contoh: $lanjutBelanja,
 *   $nomorPilihan, $totalBelanjaKotor, bacaAngka). Selaras dengan gaya C++,
 *   namun setiap variabel PHP wajib diawali simbol sigil '$'.
 * - Nama Class (mulai Versi 3a)         : PascalCase / StudlyCaps (belum dipakai
 *   pada versi prosedural ini).
 * - Kompromi Template Aturan 12 vs 4.3  : Variabel identitas template
 *   ($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa,
 *   $versiProgram) memakai camelCase agar seragam sebagai slot biodata
 *   lintas 9 bahasa pemrograman (Aturan 12).
 *
 * CATATAN PARADIGMA & TRANSISI PBO (ATURAN 2 & 13):
 * - Program ini masih menggunakan paradigma PROSEDURAL (belum memakai Class
 *   atau Object OOP!). Sama seperti C++, PHP mengizinkan penulisan fungsi
 *   prosedural independen ('bacaAngka' dan 'main') tanpa pembungkus class,
 *   berbeda dengan Java yang mewajibkan class sejak baris pertama.
 * - Data disimpan dalam array paralel biasa, bukan properti objek, dan
 *   'bacaAngka' adalah fungsi prosedural murni, bukan method milik objek.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
 *   (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
 * ============================================================================
 */

// Konstanta konfigurasi level file (padanan 'const int' global di C++)
const JUMLAH_MASTER = 4;      // Aturan 21: 'const' mendefinisikan nilai tetap berlingkup global tanpa awalan '$'
const MAX_KERANJANG = 10;
const BATAS_DISKON  = 100000;
const PERSEN_DISKON = 5;

/**
 * Fungsi prosedural pembantu untuk membaca bilangan bulat dari terminal secara aman.
 * Mencegah infinite loop dan silent bug '(int)"huruf" === 0' milik PHP saat
 * pengguna mengetik huruf/simbol atau saat stream EOF tercapai.
 * Komparasi C++: Tanda '&' pada parameter berfungsi pass-by-reference persis seperti 'int&' di C++.
 */
function bacaAngka(int &$targetNilai, bool &$isEof): bool
{
    $baris = fgets(STDIN); // Aturan 21: Membaca 1 baris teks dari konstanta stream STDIN (padanan 'cin' di C++)
    if ($baris === false) {
        $isEof = true;
        return false;
    }

    $isEof = false;
    $teks = trim($baris); // Aturan 21: Membuang spasi, '\r', dan '\n' di awal/akhir string
    if ($teks === '' || preg_match('/^[+-]?[0-9]+$/', $teks) !== 1) { // Aturan 21: Regex memastikan seluruh teks adalah integer valid
        return false;
    }

    $targetNilai = (int)$teks;
    return true;
}

function main(): void
{
    // ========================================================================
    // 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
    // ========================================================================
    // Komparasi C++: Di PHP variabel tidak memerlukan deklarasi tipe ('string') di depannya, cukup simbol '$'
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1d21";

    // ========================================================================
    // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    // ========================================================================
    // Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
    // Matriks 2D [Kode SKU, Nama Produk, Kategori] untuk 4 barang master acak
    // Komparasi C++: Sintaks '[...]' di PHP adalah array dinamis yang berperan mirip array 2D C++
    $katalogBarang = [
        ["BRG06", "Kopi Bubuk Mantap", "Minuman"],       // No. 6 (Genap)
        ["BRG17", "Kecap Manis Kental", "Bumbu Dapur"],  // No. 17 (Ganjil)
        ["BRG04", "Telur Ayam Negeri", "Sembako"],       // No. 4 (Genap)
        ["BRG09", "Mie Instan Kari Ayam", "Makanan"],    // No. 9 (Ganjil)
    ];

    // Array 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan $katalogBarang
    $hargaBarang = [
        11000, // Harga BRG06 - Kopi Bubuk Mantap
        11500, // Harga BRG17 - Kecap Manis Kental
        28000, // Harga BRG04 - Telur Ayam Negeri
        3500,  // Harga BRG09 - Mie Instan Kari Ayam
    ];

    // ========================================================================
    // 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    // Komparasi C++: Perintah 'echo' di PHP adalah padanan langsung dari 'cout <<' di C++
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR ({$versiProgram})\n";
    echo "Praktikum Pemrograman Berorientasi Objek 2026/2027\n";
    echo "----------------------------------------------------------------------\n";
    echo "PENGEMBANG      : {$namaPengembang}\n";
    echo "KELAS           : {$kelasMahasiswa}\n";
    echo "NPM             : {$npmMahasiswa}\n";
    echo "NAMA MAHASISWA  : {$namaMahasiswa}\n";
    echo "======================================================================\n";
    echo "\n";

    // ========================================================================
    // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    // ========================================================================
    // Komparasi C++: sprintf('%-24s', ...) menggantikan 'left << setw(24)' dari pustaka <iomanip> C++
    echo "DAFTAR PRODUK PILIHAN DI ETALASE:\n";
    echo "----------------------------------------------------------------------\n";
    echo sprintf("%-4s%-8s%-24s%-14s%s\n", "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan"); // Aturan 21: sprintf memformat lebar kolom rata kiri ('-') tanpa mengubah state global
    echo "----------------------------------------------------------------------\n";

    for ($i = 0; $i < JUMLAH_MASTER; $i++) {
        echo sprintf(
            "%-4d%-8s%-24s%-14sRp %d\n",
            $i + 1,
            $katalogBarang[$i][0],
            $katalogBarang[$i][1],
            $katalogBarang[$i][2],
            $hargaBarang[$i]
        );
    }

    echo "----------------------------------------------------------------------\n";
    echo "[Info]: " . JUMLAH_MASTER . " Produk berhasil dimuat ke etalase secara otomatis.\n";
    echo "\n";

    // ========================================================================
    // 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
    // ========================================================================
    // Meniru alokasi buffer statis 10 item dari C++ baseline agar konsisten lintas bahasa
    $keranjangPilihan = array_fill(0, MAX_KERANJANG, 0);
    $keranjangQty     = array_fill(0, MAX_KERANJANG, 0);
    $subtotalItem     = array_fill(0, MAX_KERANJANG, 0);

    $jumlahItemTerpilih = 0;
    $lanjutBelanja = 1; // Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

    echo "--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---\n";
    while ($lanjutBelanja === 1 && $jumlahItemTerpilih < MAX_KERANJANG) {
        $nomorPilihan = 0;
        $isEof = false;
        echo "Pilih Nomor Barang di Etalase (1-" . JUMLAH_MASTER . ") : ";

        if (!bacaAngka($nomorPilihan, $isEof)) {
            if ($isEof) {
                echo "\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai.\n";
                exit(1); // Aturan 21: Menghentikan CLI PHP dengan exit code 1 (padanan 'return 1;' di main C++)
            }
            echo "[Peringatan]: Pilihan nomor barang harus berupa angka!\n\n";
        } elseif ($nomorPilihan >= 1 && $nomorPilihan <= JUMLAH_MASTER) {
            // Cek apakah nomor barang berada pada rentang etalase 1..JUMLAH_MASTER
            $idx = $nomorPilihan - 1;

            // Validasi kuantitas positif via 'while' loop: tolak 0 atau minus
            $qtyInput = 0;
            while ($qtyInput <= 0) {
                echo "Jumlah Beli " . $katalogBarang[$idx][1] . " : ";
                if (!bacaAngka($qtyInput, $isEof)) {
                    if ($isEof) {
                        echo "\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas.\n";
                        exit(1);
                    }
                    $qtyInput = 0;
                    echo "[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!\n";
                } elseif ($qtyInput <= 0) {
                    echo "[Peringatan]: Kuantitas harus minimal 1!\n";
                }
            }

            // Simpan pilihan barang & kuantitas valid ke keranjang
            $keranjangPilihan[$jumlahItemTerpilih] = $idx;
            $keranjangQty[$jumlahItemTerpilih]     = $qtyInput;
            $jumlahItemTerpilih++;

            // Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
            if ($jumlahItemTerpilih < MAX_KERANJANG) {
                echo "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ";
                if (!bacaAngka($lanjutBelanja, $isEof)) {
                    if ($isEof) {
                        echo "\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu.\n";
                        exit(1);
                    }
                    $lanjutBelanja = -1; // Paksa masuk Menu Guarding agar user input ulang
                }

                // Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
                while ($lanjutBelanja !== 1 && $lanjutBelanja !== 0) {
                    echo "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ";
                    if (!bacaAngka($lanjutBelanja, $isEof)) {
                        if ($isEof) {
                            echo "\n[Peringatan]: Input berakhir (EOF) pada validasi menu.\n";
                            exit(1);
                        }
                        $lanjutBelanja = -1;
                    }
                }
                echo "\n";
            } else {
                echo "[Info]: Batas maksimum buffer keranjang (" . MAX_KERANJANG . " item) telah tercapai!\n";
                $lanjutBelanja = 0;
                echo "\n";
            }
        } else {
            echo "[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n\n";
        }
    }

    echo "[Info]: Pengisian keranjang belanja selesai. Total {$jumlahItemTerpilih} jenis barang dipilih.\n";
    echo "\n";

    // ========================================================================
    // 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
    // ========================================================================
    $totalBelanjaKotor = 0;
    for ($j = 0; $j < $jumlahItemTerpilih; $j++) {
        $idx = $keranjangPilihan[$j];
        $subtotalItem[$j] = $hargaBarang[$idx] * $keranjangQty[$j];
        $totalBelanjaKotor += $subtotalItem[$j];
    }

    $diskonBelanja = 0;
    if ($totalBelanjaKotor >= BATAS_DISKON) {
        // Pakai intdiv() agar pembagian selalu integer tanpa menjadi float (padanan '/' int di C++)
        $diskonBelanja = intdiv($totalBelanjaKotor * PERSEN_DISKON, 100); // Aturan 21: intdiv() melakukan pembagian bilangan bulat presisi
    }
    $totalTagihanAkhir = $totalBelanjaKotor - $diskonBelanja;

    // ========================================================================
    // 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
    // ========================================================================
    echo "======================================================================\n";
    echo "Total Tagihan Kotor   : Rp {$totalBelanjaKotor}\n";
    echo "Potongan Diskon (5%)  : Rp {$diskonBelanja}\n";
    echo "Total Tagihan Akhir   : Rp {$totalTagihanAkhir}\n";
    echo "======================================================================\n";

    $uangBayar = -1;
    $isEof = false;
    echo "Masukkan Uang Tunai   : Rp ";
    while (!bacaAngka($uangBayar, $isEof)) {
        if ($isEof) {
            echo "\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran.\n";
            exit(1);
        }
        echo "[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp ";
    }

    // Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
    while ($uangBayar < $totalTagihanAkhir) {
        $uangKurang = $totalTagihanAkhir - $uangBayar;
        echo "[Peringatan]: Uang pembayaran kurang Rp {$uangKurang}! Total tagihan: Rp {$totalTagihanAkhir}\n";
        echo "Silakan masukkan nominal uang yang mencukupi: Rp ";
        if (!bacaAngka($uangBayar, $isEof)) {
            if ($isEof) {
                echo "\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran.\n";
                exit(1);
            }
            $uangBayar = 0; // Reset ke 0 agar loop kurang bayar meminta nominal valid
            echo "[Peringatan]: Nominal harus berupa angka bulat!\n";
        }
    }

    $uangKembalian = $uangBayar - $totalTagihanAkhir;
    echo "\n";

    // ========================================================================
    // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
    // ========================================================================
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
            "%-4d%-24sRp %-13d%-6dRp %d\n",
            $j + 1,
            $katalogBarang[$idx][1],
            $hargaBarang[$idx],
            $keranjangQty[$j],
            $subtotalItem[$j]
        );
    }

    echo "----------------------------------------------------------------------\n";
    echo sprintf("%-28s: Rp %d\n", "Total Belanja Kotor", $totalBelanjaKotor);
    echo sprintf("%-28s: Rp %d\n", "Diskon Belanja (5%)", $diskonBelanja);
    echo sprintf("%-28s: Rp %d\n", "Total Tagihan Akhir", $totalTagihanAkhir);
    echo "----------------------------------------------------------------------\n";
    echo sprintf("%-28s: Rp %d\n", "Uang Tunai Diserahkan", $uangBayar);
    echo sprintf("%-28s: Rp %d\n", "Uang Kembalian", $uangKembalian);
    echo "======================================================================\n";
    echo "\n";

    // ========================================================================
    // 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    echo "======================================================================\n";
    echo "PROGRAM TRANSAKSI SELESAI ({$versiProgram})\n";
    echo "Data transaksi ini divalidasi dan dioperasikan oleh:\n";
    echo "Pengembang : {$namaPengembang}\n";
    echo "Mahasiswa  : {$namaMahasiswa} ({$npmMahasiswa}) - Kelas {$kelasMahasiswa}\n";
    echo "======================================================================\n";
}

main();

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Identitas & 4 Data Master] -> [Cetak Header Identitas]
 *    -> [Cetak Etalase via 'for']
 *    -> [Loop Keranjang: while ($lanjutBelanja === 1 && $jumlahItemTerpilih < MAX_KERANJANG)]
 *         |-> [Input Nomor Barang (1-4) + Guard Input Non-Numerik/EOF]
 *         |-> [Validasi Kuantitas: while ($qtyInput <= 0)]
 *         |-> [Simpan Item ke Array Keranjang]
 *         |-> [Fast-Key 1/0 + Menu Guarding: while ($lanjutBelanja !== 1 && $lanjutBelanja !== 0)]
 *    -> [Akumulasi Total Kotor & Diskon 5% (>= Rp 100.000)]
 *    -> [Validasi Kurang Bayar: while ($uangBayar < $totalTagihanAkhir)]
 *    -> [Cetak Struk Belanja via 'for'] -> [Cetak Footer Identitas] -> [Selesai]
 *
 * 2. CATATAN TEKNIS & PEMBEDA PHP VS C++ PADA VERSI 1d21:
 *    - Variabel Bersigil '$' & Penggabungan String: Seluruh variabel PHP
 *      wajib diawali '$' dan penggabungan string memakai operator titik '.'
 *      (bukan '+' atau '<<' seperti di C++). String petik ganda ("...")
 *      mendukung interpolasi langsung seperti "{$namaPengembang}".
 *    - Pembagian Bulat ('intdiv' vs '/'): Sama seperti Python, operator '/'
 *      di PHP dapat menghasilkan float. Fungsi bawaan 'intdiv($a, $b)'
 *      menjamin hasil pembagian selalu integer persis seperti 'int / int' C++.
 *    - Perbandingan Identik ('===' / '!=='): Berbeda dari '==' di C++ yang
 *      membandingkan tipe yang sudah statis, di PHP operator '==' melakukan
 *      type juggling (misal '0 == "abc"' pada PHP versi lama). Menggunakan
 *      '===' dan '!==' membandingkan nilai sekaligus tipe data secara ketat.
 *    - Format Tabel ('sprintf' vs '<iomanip>'): PHP tidak memiliki manipulator
 *      stream sticky seperti 'left << setw(24)'. Fungsi 'sprintf("%-24s", ...)'
 *      memformat teks langsung menjadi string rata kiri yang rapi.
 *
 * 3. DEEP-DIVE FITUR & FUNGSI YANG DIGUNAKAN (ATURAN 21):
 *    - 'declare(strict_types=1);': Menginstruksikan engine Zend PHP 8.4 agar
 *      tidak melakukan konversi tipe diam-diam saat memanggil fungsi.
 *    - 'fgets(STDIN)': Stream 'STDIN' adalah resource I/O standar yang otomatis
 *      terbuka di mode PHP CLI. 'fgets(STDIN)' membaca satu baris dari
 *      keyboard atau pipe hingga newline, dan mengembalikan 'false' saat EOF.
 *    - 'preg_match("/^[+-]?[0-9]+$/", $teks)': Memvalidasi format bilangan
 *      bulat murni menggunakan Regular Expression sebelum casting '(int)'.
 *    - 'exit(1);': Mengakhiri skrip CLI dan mengembalikan status error 1 ke
 *      sistem operasi, setara dengan 'return 1;' pada fungsi 'main()' C++.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Jebakan Casting '(int)"abc"' di PHP: Melakukan '(int)$baris' tanpa
 *      regex validasi akan mengubah huruf "abc" menjadi angka 0! Akibatnya
 *      saat user salah ketik huruf di Menu Guarding, PHP mengira user memilih
 *      0 (Selesai) dan langsung keluar dari keranjang belanja.
 *    - Jebakan Logika De Morgan pada Menu Guarding: Menulis
 *      'while ($lanjutBelanja !== 1 || $lanjutBelanja !== 0)' dengan '||'.
 *      Kondisi itu SELALU benar sehingga terjadi infinite loop! Operator yang
 *      tepat adalah '&&'.
 *    - Menggunakan '==' pada PHP saat membandingkan input string/bool dengan 0:
 *      Selalu pastikan validasi tipe ke 'int' dilakukan lebih dulu, lalu
 *      gunakan operator ketat '!==' / '==='.
 *    - Menutup tag '?>' di akhir file PHP murni: Menurut standar PSR-12, file
 *      PHP tanpa HTML sebaiknya tidak memakai tag penutup '?>' agar tidak ada
 *      spasi/newline liar yang ikut tercetak atau merusak header output.
 * ============================================================================
 */
