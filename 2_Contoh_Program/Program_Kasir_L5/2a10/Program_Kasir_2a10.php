<?php
/*
 * ============================================================================
 * NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni void & Timestamp)
 * BAHASA        : PHP 8.4 CLI (Command Line Interface)
 * PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
 * ============================================================================
 * DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
 * 1. Modularisasi Awal (Prosedur Murni void Tanpa Nilai Kembali):
 *    Pada versi 1d30 seluruh kode masih menumpuk di dalam main(). Mulai
 *    versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
 *    prosedur mandiri: tampilkanHeaderProgram(), cetakGarisPemisah(), dan
 *    tampilkanFooterProgram(). Logika transaksi inti masih berada di main()
 *    karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
 * 2. Jejak Waktu Transaksi (Timestamp ISO-8601):
 *    Memperkenalkan variabel string $waktuTransaksi ("YYYY-MM-DD HH:mm:ss")
 *    pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
 * 3. Pondasi Seri 1d yang Dipertahankan:
 *    - Array paralel statis 4 item contoh dosen ($kodeBarang, $namaBarang,
 *      $kategoriBarang, $hargaBarang).
 *    - Keranjang belanja multi-sesi pelanggan (do-while) & rekap omset harian.
 *    - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
 * 4. Metode Missing Code (Aturan 9):
 *    Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
 *    menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
 *    mahasiswa pada tugas mandiri.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada PHP-FIG PSR-1 & PSR-12 (PHP Standards Recommendations):
 *   * Fungsi prosedural & variabel lokal memakai camelCase (misal:
 *     $kodeBarang, tampilkanHeaderProgram, $totalKotor).
 *   * Konstanta bisnis/konfigurasi memakai UPPER_SNAKE_CASE (misal:
 *     NAMA_TOKO, MAX_KERANJANG, BATAS_DISKON) tanpa awalan tanda '$'.
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima konstanta template identitas (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap ditulis dalam camelCase.
 *   Ini adalah kompromi disengaja demi keseragaman template watermark
 *   Aturan 12 lintas 9 bahasa agar mudah diisi mahasiswa.
 * ============================================================================
 */

// ============================================================================
// KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
// Komparasi C++: Di PHP, 'const' global otomatis terbaca oleh seluruh fungsi
// tanpa perlu kata kunci 'global', dan tidak menggunakan awalan simbol '$'.
// ============================================================================
const namaPengembang = "Rakhmat Dedi G";
const namaMahasiswa  = "Budi Santoso";
const npmMahasiswa   = "22081010099";
const kelasMahasiswa = "IF-26-PBO";
const versiProgram   = "Versi 2a10";

const NAMA_TOKO      = "WARUNG MAKMUR JAYA";
const JUMLAH_BARANG  = 4;       // Tepat 4 item contoh baseline dosen
const MAX_KERANJANG  = 20;      // Kapasitas maksimal baris keranjang per sesi
const BATAS_DISKON   = 100000;  // Belanja >= Rp 100.000 dapat diskon 10%
const PERSEN_DISKON  = 0.10;
const LEBAR_GARIS    = 65;      // Panjang standar garis pembatas terminal

// ============================================================================
// DEKLARASI PROSEDUR MURNI (void) BASELINE DOSEN
// Komparasi C++:
// - Di C++, kata kunci 'void' ditulis di depan nama prosedur. Di PHP 8,
//   semua fungsi diawali 'function' dan penanda void ditulis di belakang
//   daftar parameter (': void') sebagai return type declaration.
// - Catatan Terminologi (Aturan 13): Di tahap prosedural ini, subprogram
//   independen disebut Fungsi/Prosedur (belum menjadi Method karena belum
//   berada di dalam Class OOP).
// ============================================================================

// Prosedur utilitas untuk mencetak garis pemisah horizontal sepanjang 65 karakter
function cetakGarisPemisah(): void
{
    // Komparasi C++: str_repeat('-', 65) menggantikan setfill('-') + setw(65).
    echo str_repeat("-", LEBAR_GARIS) . "\n";
}

// Prosedur visual untuk menampilkan banner pembuka & watermark identitas (Header)
function tampilkanHeaderProgram(): void
{
    $garisSama = str_repeat("=", LEBAR_GARIS);
    echo $garisSama . "\n";
    // Operator titik (.) di PHP berfungsi menyambung string (padanan '<<' di C++).
    echo "            SISTEM KASIR " . NAMA_TOKO . " (" . versiProgram . ")\n";
    echo "   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi\n";
    echo $garisSama . "\n";
    echo "Pengembang : " . namaPengembang . "\n";
    echo "Mahasiswa  : " . namaMahasiswa
        . " (NPM: " . npmMahasiswa . ") - Kelas: " . kelasMahasiswa . "\n";
    cetakGarisPemisah();
}

// Prosedur visual untuk menampilkan penutup, aturan garansi, & watermark akhir (Footer)
function tampilkanFooterProgram(): void
{
    $garisSama = str_repeat("=", LEBAR_GARIS);
    echo "\n";
    echo $garisSama . "\n";
    echo "        TERIMA KASIH TELAH BERBELANJA DI " . NAMA_TOKO . "\n";
    echo "      Struk ini merupakan bukti sah transaksi belanja Anda.\n";
    echo "       Barang rusak dapat ditukar maksimal 1x24 jam sejak\n";
    echo "             waktu transaksi yang tertera pada struk.\n";
    echo $garisSama . "\n";
    echo versiProgram . " | Pengembang: " . namaPengembang . "\n";
    echo "Dicetak oleh: " . namaMahasiswa
        . " (NPM: " . npmMahasiswa . ") | Kelas: " . kelasMahasiswa . "\n";
    echo $garisSama . "\n";
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// Komparasi C++: PHP dapat menjalankan kode langsung di luar fungsi, namun kita
// membungkus alur utama ke dalam function main() lalu memanggil main(); di akhir
// file agar arsitekturnya sejajar dengan C++ baseline.
// ============================================================================
function main(): void
{
    // 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
    tampilkanHeaderProgram();

    // 2. Data master inventaris warung memakai 4 array paralel (urutan acak ganjil-genap)
    //    Komparasi C++: PHP bertipe dinamis; deklarasi variabel wajib diawali '$'.
    $kodeBarang = [
        "BRG05", "BRG14", "BRG03", "BRG20"
    ];
    $namaBarang = [
        "Tepung Terigu Segitiga",
        "Deterjen Bubuk Bersih",
        "Minyak Goreng Sawit 1L",
        "Air Mineral Galon 19L"
    ];
    $kategoriBarang = [
        "Sembako",
        "Perlengkapan Rumah",
        "Sembako",
        "Minuman"
    ];
    $hargaBarang = [
        13000, 19500, 35000, 20000
    ];

    // Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
    $waktuTransaksi = "2026-11-09 10:30:00";

    // Akumulator rekapitulasi harian lintas sesi pelanggan
    $nomorSesi        = 0;
    $totalPelanggan   = 0;
    $totalOmsetHarian = 0;
    $lanjutSesi       = 1;

    // 3. Perulangan Multi-Sesi POS (do-while): minimal melayani 1 pelanggan
    //    Komparasi C++: Sintaks do { ... } while (...) di PHP identik dengan C++.
    do {
        $nomorSesi++;

        // Buffer keranjang lokal per sesi: selalu di-reset ke array kosong agar data
        // pembeli sebelumnya tidak bocor ke sesi pelanggan berikutnya.
        $keranjangPilihan = [];
        $keranjangQty     = [];
        $subtotalItem     = [];
        $jumlahItem       = 0;

        // Tampilkan etalase produk warung memakai perulangan for
        echo "\n=== ETALASE PRODUK " . NAMA_TOKO . " (SESI #" . $nomorSesi . ") ===\n";
        cetakGarisPemisah();
        // printf() memformat kolom lebar tetap: '%-Ns' rata kiri, '%Ns' rata kanan
        // (padanan std::left/std::right + std::setw(N) pada std::cout C++).
        printf("%-5s%-8s%-25s%-20s%7s\n", "No.", "Kode", "Nama Produk", "Kategori", "Harga");
        cetakGarisPemisah();

        for ($i = 0; $i < JUMLAH_BARANG; $i++) {
            printf(
                "%-5s%-8s%-25s%-20sRp %6d\n",
                ($i + 1) . ".",
                $kodeBarang[$i],
                $namaBarang[$i],
                $kategoriBarang[$i],
                $hargaBarang[$i]
            );
        }
        cetakGarisPemisah();

        // 4. Perulangan entri barang ke keranjang belanja (while)
        $lanjutBelanja = 1;
        echo "\n--- Input Belanjaan Kasir (Sesi #" . $nomorSesi . ") ---\n";

        while ($lanjutBelanja === 1 && $jumlahItem < MAX_KERANJANG) {
            echo "Pilih Nomor Barang (1-" . JUMLAH_BARANG . ") : ";
            fflush(STDOUT);
            // fgets(STDIN) membaca 1 baris input terminal (padanan std::cin >> di C++).
            $baris = fgets(STDIN);
            while ($baris !== false && trim($baris) === "") {
                $baris = fgets(STDIN);
            }
            if ($baris === false) {
                exit(1);  // Keluar dengan kode error 1 jika stream input terputus (EOF)
            }

            $inputTrim = trim($baris);
            // Wajib cek pola integer! Di PHP, (int)"abc" bernilai 0 tanpa error.
            if (preg_match('/^[+-]?\d+$/', $inputTrim) !== 1) {
                echo "[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!\n";
                continue;
            }
            $nomorPilihan = (int) $inputTrim;

            // Validasi rentang nomor menu agar indeks array tidak keluar batas
            if ($nomorPilihan < 1 || $nomorPilihan > JUMLAH_BARANG) {
                echo "[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai "
                    . JUMLAH_BARANG . ".\n";
                continue;
            }

            $indeksProduk = $nomorPilihan - 1;
            $qtyInput     = 0;
            echo "Masukkan Kuantitas        : ";
            fflush(STDOUT);
            while (true) {
                $baris = fgets(STDIN);
                while ($baris !== false && trim($baris) === "") {
                    $baris = fgets(STDIN);
                }
                if ($baris === false) {
                    exit(1);
                }
                $qtyTrim = trim($baris);
                $qtyInput = (preg_match('/^[+-]?\d+$/', $qtyTrim) === 1) ? (int) $qtyTrim : 0;
                if ($qtyInput > 0) {
                    break;
                }
                echo "[Peringatan]: Kuantitas pembelian minimal 1 unit!\n";
                echo "Masukkan Kuantitas        : ";
                fflush(STDOUT);
            }

            // Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
            $keranjangPilihan[$jumlahItem] = $indeksProduk;
            $keranjangQty[$jumlahItem]     = $qtyInput;
            $subtotalItem[$jumlahItem]     = $hargaBarang[$indeksProduk] * $qtyInput;
            $jumlahItem++;

            echo "[Berhasil]: " . $qtyInput . "x " . $namaBarang[$indeksProduk]
                . " masuk ke keranjang!\n";

            // Cek apakah kapasitas buffer keranjang masih tersedia
            if ($jumlahItem < MAX_KERANJANG) {
                echo "\nTambah barang lagi? (1 = Ya, 0 = Selesai) : ";
                fflush(STDOUT);
                while (true) {
                    $baris = fgets(STDIN);
                    while ($baris !== false && trim($baris) === "") {
                        $baris = fgets(STDIN);
                    }
                    if ($baris === false) {
                        exit(1);
                    }
                    $menuTrim = trim($baris);
                    $lanjutBelanja = (preg_match('/^[+-]?\d+$/', $menuTrim) === 1)
                        ? (int) $menuTrim
                        : -1;
                    if ($lanjutBelanja === 1 || $lanjutBelanja === 0) {
                        break;
                    }
                    echo "[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n";
                    echo "Tambah barang lagi? (1 = Ya, 0 = Selesai) : ";
                    fflush(STDOUT);
                }
            } else {
                echo "[Info]: Kapasitas keranjang penuh (" . MAX_KERANJANG . " item).\n";
                $lanjutBelanja = 0;
            }
        }

        // 5. Akumulasi total kotor & evaluasi diskon belanja
        $totalKotor = 0;
        for ($i = 0; $i < $jumlahItem; $i++) {
            $totalKotor += $subtotalItem[$i];
        }

        $diskon = 0;
        if ($totalKotor >= BATAS_DISKON) {
            $diskon = (int) ($totalKotor * PERSEN_DISKON);
        }
        $totalAkhir = $totalKotor - $diskon;

        echo "\nTotal Tagihan Akhir : Rp " . $totalAkhir . "\n";

        // 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
        $uangBayar = 0;
        echo "Masukkan Uang Pembayaran (Rp) : ";
        fflush(STDOUT);
        while (true) {
            $baris = fgets(STDIN);
            while ($baris !== false && trim($baris) === "") {
                $baris = fgets(STDIN);
            }
            if ($baris === false) {
                exit(1);
            }
            $bayarTrim = trim($baris);
            if (preg_match('/^[+-]?\d+$/', $bayarTrim) !== 1) {
                echo "[Peringatan]: Nominal uang tidak valid! Masukkan angka.\n";
                echo "Masukkan Uang Pembayaran (Rp) : ";
                fflush(STDOUT);
                continue;
            }
            $uangBayar = (int) $bayarTrim;
            if ($uangBayar >= $totalAkhir) {
                break;
            }
            echo "[Peringatan]: Uang pembayaran kurang Rp " . ($totalAkhir - $uangBayar)
                . "! Silakan masukkan nominal yang cukup.\n";
            echo "Masukkan Uang Pembayaran (Rp) : ";
            fflush(STDOUT);
        }

        $kembalian = $uangBayar - $totalAkhir;

        // Perbarui rekapitulasi harian setelah transaksi sah lunas
        $totalPelanggan++;
        $totalOmsetHarian += $totalAkhir;

        // 7. Cetak Struk Pembelian Konsumen (lengkap dengan $waktuTransaksi)
        $garisSama = str_repeat("=", LEBAR_GARIS);
        echo "\n";
        echo $garisSama . "\n";
        echo "                     STRUK PEMBELIAN KONSUMEN\n";
        echo "                       " . NAMA_TOKO . "\n";
        echo $garisSama . "\n";
        echo "No. Sesi        : #" . $nomorSesi . "\n";
        echo "Waktu Transaksi : " . $waktuTransaksi . "\n";
        echo "Kasir Bertugas  : " . namaMahasiswa . " (NPM: " . npmMahasiswa . ")\n";
        cetakGarisPemisah();

        for ($i = 0; $i < $jumlahItem; $i++) {
            $idx = $keranjangPilihan[$i];
            printf(
                "%-3s%-24s%3d x Rp %6d = Rp %7d\n",
                ($i + 1) . ".",
                $namaBarang[$idx],
                $keranjangQty[$i],
                $hargaBarang[$idx],
                $subtotalItem[$i]
            );
        }
        cetakGarisPemisah();

        printf("%-50s: Rp %8d\n", "Total Belanja Kotor", $totalKotor);
        printf("%-50s: Rp %8d\n", "Diskon Belanja (10% jika >= Rp 100000)", $diskon);
        cetakGarisPemisah();
        printf("%-50s: Rp %8d\n", "Total Tagihan Akhir", $totalAkhir);
        printf("%-50s: Rp %8d\n", "Uang Pembayaran", $uangBayar);
        printf("%-50s: Rp %8d\n", "Uang Kembalian", $kembalian);
        echo $garisSama . "\n";

        // 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
        echo "\nLayani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ";
        fflush(STDOUT);
        while (true) {
            $baris = fgets(STDIN);
            while ($baris !== false && trim($baris) === "") {
                $baris = fgets(STDIN);
            }
            if ($baris === false) {
                exit(1);
            }
            $sesiTrim = trim($baris);
            $lanjutSesi = (preg_match('/^[+-]?\d+$/', $sesiTrim) === 1)
                ? (int) $sesiTrim
                : -1;
            if ($lanjutSesi === 1 || $lanjutSesi === 0) {
                break;
            }
            echo "[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n";
            echo "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ";
            fflush(STDOUT);
        }
    } while ($lanjutSesi === 1);

    // 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
    echo "\n";
    cetakGarisPemisah();
    echo "              REKAPITULASI PENJUALAN HARIAN KASIR\n";
    cetakGarisPemisah();
    printf("%-45s: %d transaksi\n", "Total Pelanggan Dilayani", $totalPelanggan);
    printf("%-45s: Rp %d\n", "Total Omset Penjualan Harian", $totalOmsetHarian);
    cetakGarisPemisah();

    // 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
    tampilkanFooterProgram();
}

// Memanggil fungsi utama sebagai titik masuk eksekusi program
main();

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai: main()]
 *       |
 *       v
 *    Panggil tampilkanHeaderProgram() -> Cetak banner + identitas Aturan 12
 *       |
 *       v
 *    Inisialisasi 4 array paralel ($kodeBarang, $namaBarang, $kategoriBarang,
 *    $hargaBarang) + $waktuTransaksi + accumulator harian
 *       |
 *       v
 *    +-> [Loop Sesi Pelanggan: do ... while ($lanjutSesi === 1)]
 *    |      |-> Reset array keranjang sesi ($keranjangPilihan, qty, subtotal)
 *    |      |-> Cetak tabel etalase 4 item via loop 'for' + printf()
 *    |      |-> [Loop Keranjang: while ($lanjutBelanja === 1)]
 *    |      |      |-> Input & validasi nomor barang (1..4) via fgets + preg_match
 *    |      |      |-> Input & validasi kuantitas (minimal 1)
 *    |      |      |-> Simpan ke array & konfirmasi tambah barang (1/0)
 *    |      |-> Akumulasi $totalKotor -> Evaluasi diskon 10% (>= 100000)
 *    |      |-> [Loop Pembayaran: while true hingga $uangBayar >= $totalAkhir]
 *    |      |-> Hitung kembalian & tambah $totalPelanggan + $totalOmsetHarian
 *    |      |-> Cetak Struk Belanja lengkap dengan $waktuTransaksi
 *    |      |-> Konfirmasi lanjut sesi berikutnya (1/0)
 *    +------+
 *       | ($lanjutSesi === 0)
 *       v
 *    Cetak Rekapitulasi Penjualan Harian Kasir
 *       |
 *       v
 *    Panggil tampilkanFooterProgram() -> Cetak garansi 1x24 jam + identitas
 *       |
 *       v
 *    [Selesai]
 *
 * 2. PENDALAMAN PUSTAKA & KARAKTERISTIK BAHASA PHP 8.4 CLI:
 *    - Tag Pembuka `<?php` & Mode CLI (`STDIN` / `STDOUT`):
 *      Setiap berkas PHP wajib diawali `<?php`. Pada eksekusi terminal (CLI),
 *      PHP otomatis menyediakan konstanta stream `STDIN` dan `STDOUT`, sehingga
 *      `fgets(STDIN)` membaca masukan satu baris hingga `\n` (mengembalikan
 *      `false` saat EOF).
 *    - `printf()` & `str_repeat()` vs Manipulator `<iomanip>` C++:
 *      `printf("%-25s", $teks)` mengatur lebar 25 karakter rata kiri secara
 *      lokal dalam satu panggilan tanpa mengubah state stream global, berbeda
 *      dengan `std::left` / `std::setfill` di C++ yang menetap pada `std::cout`.
 *    - Pembandingan Ketat (`===`) & Jebakan Type Juggling:
 *      PHP secara bawaan bersifat longgar (contoh: `"0" == ""` di versi lama
 *      atau `(int)"abc" === 0`). Oleh karena itu, kode ini memakai operator
 *      identik `===` (cek nilai sekaligus tipe data) dan `preg_match('/^[+-]?\d+$/', ...)`
 *      sebelum melakukan casting `(int)`.
 *    - Return Type `: void` pada PHP Modern:
 *      Menulis `: void` di akhir deklarasi fungsi memberitahu runtime PHP 8.4
 *      bahwa prosedur tidak boleh mengembalikan nilai apa pun (selaras dengan
 *      `void` pada C++).
 *    - Catatan File I/O EOL (Untuk Persiapan Versi 2b):
 *      Jika kelak menulis berkas `.csv`/`.txt` di Windows, gunakan mode biner
 *      `"wb"` pada `fopen()` dan akhiri baris secara eksplisit dengan `"\n"`
 *      agar tidak terkonversi menjadi CRLF atau disisipi BOM.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menulis tanda `$` di depan nama variabel:
 *      PHP menganggap nama tanpa `$` sebagai konstanta, bukan variabel lokal.
 *    - Menggunakan operator `+` untuk menggabungkan string:
 *      Di PHP, `+"teks"` mencoba menjumlahkan angka; penggabungan teks wajib
 *      memakai titik (`.`), misalnya `"Rp " . $harga`.
 *    - Langsung memakai `(int) fgets(STDIN)` tanpa validasi teks:
 *      Input huruf `"abc"` akan diam-diam berubah menjadi `0` dan tidak
 *      membedakan antara input salah dengan input angka `0` (keluar sesi).
 *    - Lupa memakai `trim()` pada hasil `fgets(STDIN)`:
 *      Hasil `fgets()` masih mengandung karakter newline `"\n"` atau `"\r\n"`
 *      di ujung string.
 * ============================================================================
 */
