<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
 * Bahasa       : PHP 8.4 CLI (Backend Web, REST API POS & Enterprise Scripting)
 * Paradigma    : Prosedural Modular + Array Paralel (BELUM menggunakan Class OOP)
 * Target UI    : Laravel / MVC Native (Aplikasi Web POS & Sistem Kasir Modern)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
 * Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
 * kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
 * pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
 * 1. Persistensi Transaksi (Append Mode File I/O - fopen(..., "ab")):
 *    Setiap transaksi sah yang sudah lunas langsung ditulis ke akhir berkas
 *    'riwayat_transaksi.csv' menggunakan prosedur 'catatRiwayatTransaksiKeCSV()'
 *    tanpa menimpa transaksi pelanggan sebelumnya.
 * 2. Auto-Header CSV Generation:
 *    Program mengecek apakah 'riwayat_transaksi.csv' sudah ada dan berisi data.
 *    Jika belum ada, baris header 11 kolom otomatis ditulis di awal berkas;
 *    jika sudah ada, baris transaksi baru langsung disambung (append) di bawahnya.
 * 3. Itemized Transaction Log (11 Kolom Baseline):
 *    Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
 *    dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
 *    qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
 * 4. Defensive Input & File Guarding:
 *    Melindungi program dari berkas katalog hilang/kosong (exit code 1), pilihan
 *    menu tidak valid, checkout keranjang kosong, kuantitas <= 0, overstock,
 *    serta uang tunai kurang bayar.
 * 5. Clean Main Architecture:
 *    Fungsi 'main()' tetap super ramping (<= 35 baris kode non-komentar) sebagai
 *    orkestrator alur tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (PHP-FIG PSR-1 / PSR-12 NAMING CONVENTIONS - ATURAN 4.3):
 * - camelCase        : digunakan untuk nama fungsi/prosedur dan variabel lokal
 *                      (contoh: 'muatKatalogDariCSV', 'totalTagihanBersih').
 * - UPPER_SNAKE_CASE : standar industri PHP (PSR-1) untuk konstanta global/berkas
 *                      (contoh: 'KAPASITAS_MAX', 'NAMA_BERKAS_KATALOG').
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima variabel template identitas di 'main()' sengaja memakai gaya camelCase
 *   ('$namaPengembang', '$namaMahasiswa', '$npmMahasiswa', '$kelasMahasiswa',
 *   '$versiProgram') agar selaras dengan kontrak template watermarking Aturan 12
 *   sehingga mahasiswa dapat langsung mengedit nilainya tanpa kebingungan.
 *
 * JEMBATAN KOMPARASI SINTAKS PHP VS C++ & TRANSISI KE PBO (ATURAN 13):
 * - Seperti C++, PHP mengizinkan penulisan fungsi prosedural dan 'main()' secara
 *   langsung tanpa membungkus seluruh kode di dalam Class (berbeda dengan Java/C#).
 * - Output terminal di PHP menggunakan 'echo' atau 'printf()', yang merupakan
 *   padanan langsung dari 'cout <<' dan manipulator 'setw()' di C++.
 * - Di PHP, setiap variabel wajib diawali tanda '$' dan array bersifat copy-on-write
 *   (value-type), sehingga prosedur yang mengubah isi array (seperti stok atau
 *   output parameter katalog) wajib memakai tanda '&' (pass-by-reference), persis
 *   seperti pointer/referensi '&' pada C++.
 * - Variabel & array paralel di sini kelak berevolusi menjadi Atribut/Property objek
 *   pada Seri 3a, sedangkan fungsi independen akan menjadi Method di dalam Class.
 *
 * METODE EVALUASI MISSING CODE (ATURAN 9):
 * - Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
 *   (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
 * - Mahasiswa bertugas memperluas katalog menjadi 10 item acak beserta kolom
 *   satuan, menambahkan fitur void item/diskon/audit stok kritis, serta membuat
 *   prosedur pencatatan riwayat 12 kolom berakhiran NPM masing-masing.
 * ============================================================================
 */

declare(strict_types=1); // Aktifkan pemeriksaan tipe data ketat ala statically typed C++

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
// ============================================================================

// Mencetak garis pembatas terminal secara rapi (padanan loop cout << karakter di C++).
function cetakGarisPemisah(string $karakter, int $panjang): void {
    echo str_repeat($karakter, $panjang) . "\n";
}

// Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah Indonesia (contoh: 61500 -> "61.500").
function formatRupiah(int $nominal): string {
    if ($nominal === 0) {
        return "0";
    }
    $negatif = ($nominal < 0);
    $digit = $negatif ? substr((string) $nominal, 1) : (string) $nominal;
    $hasil = "";
    $hitung = 0;

    // Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
    for ($i = strlen($digit) - 1; $i >= 0; $i--) {
        if ($hitung > 0 && $hitung % 3 === 0) {
            $hasil = "." . $hasil;
        }
        $hasil = $digit[$i] . $hasil;
        $hitung++;
    }
    return $negatif ? ("-" . $hasil) : $hasil;
}

// Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
function tampilkanHeaderProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    cetakGarisPemisah("=", 80);
    echo "         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ({$versiProgram})\n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n";
    echo "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    cetakGarisPemisah("-", 80);
    echo "   Pengembang : {$namaPengembang}\n";
    echo "   Mahasiswa  : {$namaMahasiswa}\n";
    echo "   NPM        : {$npmMahasiswa}\n";
    echo "   Kelas      : {$kelasMahasiswa}\n";
    echo "   Versi      : {$versiProgram}\n";
    cetakGarisPemisah("=", 80);
}

// Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
function tampilkanFooterProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI\n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n";
    echo "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    cetakGarisPemisah("-", 80);
    echo "   Pengembang : {$namaPengembang}\n";
    echo "   Mahasiswa  : {$namaMahasiswa}\n";
    echo "   NPM        : {$npmMahasiswa}\n";
    echo "   Kelas      : {$kelasMahasiswa}\n";
    echo "   Versi      : {$versiProgram}\n";
    cetakGarisPemisah("=", 80);
}

// Menampilkan tabel katalog etalase aktif dari array paralel di RAM (tanpa kolom satuan sesuai Missing Code).
function tampilkanEtalase(
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    array $stok,
    int $jumlahMaster
): void {
    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "                     KATALOG ETALASE PRODUK TOKO AKTIF\n";
    cetakGarisPemisah("-", 80);
    // printf("%-5s...") di PHP sejajar dengan cout << left << setw(5) di C++ untuk meratakan kolom tabel.
    printf("%-5s%-7s%-34s%-14s%-7s%-13s\n", "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga Satuan");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < $jumlahMaster; $i++) {
        printf(
            "%-5d%-7s%-34s%-14s%-7dRp %s\n",
            ($i + 1),
            $kode[$i],
            $nama[$i],
            $kategori[$i],
            $stok[$i],
            formatRupiah($harga[$i])
        );
    }
    cetakGarisPemisah("-", 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
// ============================================================================

// Membaca master katalog dari berkas CSV eksternal ke array paralel RAM via referensi (&); return -1 jika gagal buka.
function muatKatalogDariCSV(
    string $namaBerkas,
    array &$kode,
    array &$nama,
    array &$kategori,
    array &$harga,
    array &$stok,
    int $kapasitasMaksimal
): int {
    echo "[INFO SISTEM] Membuka berkas master: {$namaBerkas} ...\n";

    if (!is_file($namaBerkas) || !is_readable($namaBerkas)) {
        echo "[GALAT FATAL] Berkas '{$namaBerkas}' tidak ditemukan atau tidak dapat dibuka!\n";
        return -1;
    }

    $berkas = @fopen($namaBerkas, "rb"); // Padanan std::ifstream di C++ untuk membaca stream byte dari disk
    if ($berkas === false) {
        echo "[GALAT FATAL] Berkas '{$namaBerkas}' tidak ditemukan atau tidak dapat dibuka!\n";
        return -1;
    }

    // Lewati baris pertama (header CSV) agar kata "harga" atau "stok" tidak ikut di-parse menjadi angka.
    $header = fgets($berkas);
    if ($header === false) {
        echo "[PERINGATAN] Berkas master kosong tanpa konten!\n";
        fclose($berkas);
        return 0;
    }

    $jumlah = 0;
    while ($jumlah < $kapasitasMaksimal && ($baris = fgets($berkas)) !== false) {
        $barisBersih = trim($baris, " \t\r\n");
        if ($barisBersih === "") {
            continue;
        }

        // Pecah token koma seperti getline(ss, token, ',') di C++ agar perilaku parsing identik.
        $kolom = explode(",", $barisBersih);
        if (count($kolom) >= 5) {
            $strHarga = trim($kolom[3]);
            $strStok  = trim($kolom[4]);
            if (preg_match('/^[+-]?\d+$/', $strHarga) === 1 && preg_match('/^[+-]?\d+$/', $strStok) === 1) {
                $kode[$jumlah]     = trim($kolom[0]);
                $nama[$jumlah]     = trim($kolom[1]);
                $kategori[$jumlah] = trim($kolom[2]);
                $harga[$jumlah]    = (int) $strHarga;
                $stok[$jumlah]     = (int) $strStok;
                $jumlah++;
            } else {
                echo "[PERINGATAN] Melewati baris katalog tidak valid: {$barisBersih}\n";
            }
        }
    }

    fclose($berkas);
    echo "[INFO SISTEM] Berhasil memuat {$jumlah} produk aktif ke dalam memori kerja (RAM).\n";
    return $jumlah;
}

// Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE ("ab") ke berkas CSV persisten.
function catatRiwayatTransaksiKeCSV(
    string $namaBerkas,
    int $noTransaksi,
    string $waktu,
    array $kodeKeranjang,
    array $namaKeranjang,
    array $kategoriKeranjang,
    array $qtyKeranjang,
    array $hargaKeranjang,
    array $subtotalKeranjang,
    int $jumlahItemKeranjang,
    int $totalTagihan,
    int $uangBayar,
    int $kembalian
): void {
    // Segarkan cache metadata stat PHP agar ukuran berkas selalu akurat di setiap transaksi sesi.
    clearstatcache(true, $namaBerkas);
    // Cek apakah berkas sudah ada dan tidak kosong sebelum menulis agar header CSV tidak tertulis ganda.
    $berkasSudahAda = is_file($namaBerkas) && (filesize($namaBerkas) > 0);

    // Fitur baru 2b20: mode "ab" (Append Binary) setara std::ios::app di C++ dengan EOL murni "\n" di Windows/Linux.
    $berkas = @fopen($namaBerkas, "ab");
    if ($berkas === false) {
        echo "[PERINGATAN SISTEM] Gagal membuka berkas '{$namaBerkas}' untuk mencatat riwayat!\n";
        return;
    }

    // Auto-Header Generation: tulis baris judul 11 kolom hanya ketika berkas baru dibuat atau masih kosong.
    if (!$berkasSudahAda) {
        fwrite(
            $berkas,
            "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,"
            . "harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n"
        );
    }

    // Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $barisCsv = $noTransaksi . ","
            . $waktu . ","
            . $kodeKeranjang[$i] . ","
            . $namaKeranjang[$i] . ","
            . $kategoriKeranjang[$i] . ","
            . $qtyKeranjang[$i] . ","
            . $hargaKeranjang[$i] . ","
            . $subtotalKeranjang[$i] . ","
            . $totalTagihan . ","
            . $uangBayar . ","
            . $kembalian . "\n";
        fwrite($berkas, $barisCsv);
    }

    fflush($berkas); // Paksa buffer RAM langsung tersinkron ke disk (padanan berkas.flush() di C++)
    fclose($berkas);
    echo "[INFO SISTEM] Riwayat transaksi #{$noTransaksi} berhasil disimpan permanen ke berkas '{$namaBerkas}'.\n";
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
// ============================================================================

// Menghitung subtotal harga per baris item belanja.
function hitungSubtotal(int $harga, int $kuantitas): int {
    return $harga * $kuantitas;
}

// Menghitung uang kembalian tunai pelanggan.
function hitungKembalian(int $totalTagihan, int $uangBayar): int {
    return $uangBayar - $totalTagihan;
}

// Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
function dapatkanWaktuSistem(): string {
    return "17-11-2026 10:30:00";
}

// Memastikan nomor menu berada dalam rentang 0 (selesai) sampai $jumlahMaster.
function isPilihanAtauSelesaiValid(int $pilihan, int $jumlahMaster): bool {
    return ($pilihan >= 0 && $pilihan <= $jumlahMaster);
}

// Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
function isKuantitasValid(int $kuantitas): bool {
    return ($kuantitas > 0);
}

// Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
function isStokCukup(int $stokTersedia, int $kuantitasBeli): bool {
    return ($kuantitasBeli <= $stokTersedia);
}

// Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
function isUangKurang(int $totalTagihan, int $uangBayar): bool {
    return ($uangBayar < $totalTagihan);
}

// Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
function isKonfirmasiValid(int $pilihan): bool {
    return ($pilihan === 0 || $pilihan === 1);
}

// Membaca satu input integer secara aman dari STDIN (padanan std::cin + failbit guard di C++).
function bacaAngkaAman(int &$hasil, bool &$isEof): bool {
    $baris = fgets(STDIN); // Membaca 1 baris dari input standar terminal (padanan getline/cin di C++)
    if ($baris === false) {
        $isEof = true;
        return false;
    }
    $isEof = false;
    $bersih = trim($baris);
    if ($bersih !== "" && preg_match('/^[+-]?\d+$/', $bersih) === 1) {
        $hasil = (int) $bersih;
        return true;
    }
    return false;
}

// Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
function konfirmasiLanjutSesi(): bool {
    $pilihan = -1;
    $isEof = false;
    do {
        echo "\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ";
        if (!bacaAngkaAman($pilihan, $isEof)) {
            if ($isEof) {
                return false;
            }
            $pilihan = -1;
        }
        if (!isKonfirmasiValid($pilihan)) {
            echo "[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n";
        }
    } while (!isKonfirmasiValid($pilihan));
    return ($pilihan === 1);
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
// ============================================================================

// Mengurangi sisa stok master di RAM secara in-place menggunakan referensi (&$stokMaster).
function kurangiStokMaster(array &$stokMaster, array $keranjangIndeks, array $keranjangQty, int $jumlahItemKeranjang): void {
    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndeks[$i];
        $stokMaster[$idx] -= $keranjangQty[$i];
    }
}

// Mencetak nota resmi struk belanja ke terminal dengan perataan kolom presisi.
function cetakStrukBelanja(
    int $noPelanggan,
    string $waktuTransaksi,
    string $kasirBertugas,
    array $namaKeranjang,
    array $qtyKeranjang,
    array $hargaKeranjang,
    array $subtotalKeranjang,
    int $jumlahItemKeranjang,
    int $totalTagihanBersih,
    int $uangBayar,
    int $uangKembalian
): void {
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                          NOTA RESMI STRUK BELANJA\n";
    echo "                            WARUNG MAKMUR JAYA\n";
    echo "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung\n";
    cetakGarisPemisah("-", 80);
    echo "Waktu Transaksi : {$waktuTransaksi} WIB\n";
    echo "No. Pelanggan   : #{$noPelanggan}\n";
    echo "Kasir Bertugas  : {$kasirBertugas}\n";
    cetakGarisPemisah("-", 80);
    echo "Rincian Belanja:\n";

    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $barisHarga = "   " . $qtyKeranjang[$i] . " x Rp " . formatRupiah($hargaKeranjang[$i]);
        echo ($i + 1) . ". " . $namaKeranjang[$i] . "\n";
        printf("%-42s= Rp %s\n", $barisHarga, formatRupiah($subtotalKeranjang[$i]));
    }

    cetakGarisPemisah("-", 80);
    printf("%-42s: Rp %s\n", "Total Belanja Kotor", formatRupiah($totalTagihanBersih));
    printf("%-42s: Rp 0\n", "Total Potongan Diskon");
    printf("%-42s: Rp %s\n", "TOTAL TAGIHAN BERSIH", formatRupiah($totalTagihanBersih));
    printf("%-42s: Rp %s\n", "Uang Tunai Diterima", formatRupiah($uangBayar));
    printf("%-42s: Rp %s\n", "Uang Kembalian Tunai", formatRupiah($uangKembalian));
    cetakGarisPemisah("=", 80);
    echo "   Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    echo "   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n";
    cetakGarisPemisah("=", 80);
}

// Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
function cetakLaporanRekapitulasi(
    int $totalPelanggan,
    int $totalOmset,
    string $waktuTutup,
    array $kode,
    array $nama,
    array $stok,
    int $jumlahMaster,
    string $namaBerkasRiwayat
): void {
    // intdiv() di PHP memastikan pembagian bulat seperti operator '/' integer di C++.
    $rataRata = ($totalPelanggan > 0) ? intdiv($totalOmset, $totalPelanggan) : 0;

    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                    LAPORAN REKAPITULASI PENUTUPAN SHIFT\n";
    cetakGarisPemisah("=", 80);
    printf("%-27s: %s WIB\n", "Waktu Penutupan Kasir", $waktuTutup);
    printf("%-27s: %d Orang\n", "Total Pelanggan Dilayani", $totalPelanggan);
    printf("%-27s: Rp %s\n", "Total Omset Penjualan", formatRupiah($totalOmset));
    printf("%-27s: Rp %s\n", "Rata-rata Transaksi", formatRupiah($rataRata));
    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)\n";
    cetakGarisPemisah("-", 80);
    printf("%-5s%-7s%-34s%-11s%-23s\n", "No", "Kode", "Nama Produk", "Sisa Stok", "Status Gudang");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < $jumlahMaster; $i++) {
        $teksStok = $stok[$i] . " unit";
        $statusGudang = ($stok[$i] <= 10) ? "Stok Kritis" : "Stok Aman";
        printf("%-5d%-7s%-34s%-11s%-23s\n", ($i + 1), $kode[$i], $nama[$i], $teksStok, $statusGudang);
    }
    cetakGarisPemisah("-", 80);
    echo "Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '{$namaBerkasRiwayat}'.\n";
    cetakGarisPemisah("=", 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
// ============================================================================

// Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
function layaniTransaksiPelanggan(
    int $noPelanggan,
    array $kode,
    array $nama,
    array $kategori,
    array $harga,
    array &$stok,
    int $jumlahMaster,
    string $namaBerkasRiwayat,
    string $namaKasir
): int {
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                SESI TRANSAKSI KASIR - PELANGGAN #{$noPelanggan}\n";
    cetakGarisPemisah("=", 80);
    tampilkanEtalase($kode, $nama, $kategori, $harga, $stok, $jumlahMaster);

    $kapasitasKeranjang = 20;
    $keranjangIndeks   = [];
    $keranjangKode     = [];
    $keranjangNama     = [];
    $keranjangKategori = [];
    $keranjangQty      = [];
    $keranjangHarga    = [];
    $keranjangSubtotal = [];
    $jumlahItemKeranjang = 0;
    $isEof = false;

    // Loop input produk berulang hingga kasir mengetik 0 (dan keranjang tidak kosong) atau keranjang penuh.
    while ($jumlahItemKeranjang < $kapasitasKeranjang) {
        $pilihanNomor = -1;
        echo "\n>>> Masukkan Nomor Produk Pilihan (1-{$jumlahMaster}, atau 0 untuk Selesai Belanja): ";
        if (!bacaAngkaAman($pilihanNomor, $isEof)) {
            if ($isEof) {
                break;
            }
            $pilihanNomor = -1;
        }

        if (!isPilihanAtauSelesaiValid($pilihanNomor, $jumlahMaster)) {
            echo "[PERINGATAN] Nomor produk tidak valid! Pilih 1-{$jumlahMaster} atau 0 untuk selesai.\n";
            continue;
        }

        if ($pilihanNomor === 0) {
            if ($jumlahItemKeranjang === 0) {
                echo "[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.\n";
                continue;
            }
            break;
        }

        $idx = $pilihanNomor - 1;
        echo "    Nama Barang Dipilih : {$nama[$idx]}\n";
        echo "    Harga Satuan        : Rp " . formatRupiah($harga[$idx]) . "\n";
        echo "    Stok Tersedia       : {$stok[$idx]} unit\n";

        if ($stok[$idx] <= 0) {
            echo "[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.\n";
            continue;
        }

        $kuantitasBeli = 0;
        do {
            echo ">>> Masukkan Jumlah Kuantitas Beli: ";
            if (!bacaAngkaAman($kuantitasBeli, $isEof)) {
                if ($isEof) {
                    return 0;
                }
                $kuantitasBeli = 0;
            }
            if (!isKuantitasValid($kuantitasBeli)) {
                echo "[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.\n";
            } elseif (!isStokCukup($stok[$idx], $kuantitasBeli)) {
                echo "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: {$stok[$idx]} unit. Silakan ulangi.\n";
            }
        } while (!isKuantitasValid($kuantitasBeli) || !isStokCukup($stok[$idx], $kuantitasBeli));

        $subtotal = hitungSubtotal($harga[$idx], $kuantitasBeli);
        $keranjangIndeks[$jumlahItemKeranjang]   = $idx;
        $keranjangKode[$jumlahItemKeranjang]     = $kode[$idx];
        $keranjangNama[$jumlahItemKeranjang]     = $nama[$idx];
        $keranjangKategori[$jumlahItemKeranjang] = $kategori[$idx];
        $keranjangQty[$jumlahItemKeranjang]      = $kuantitasBeli;
        $keranjangHarga[$jumlahItemKeranjang]    = $harga[$idx];
        $keranjangSubtotal[$jumlahItemKeranjang] = $subtotal;
        $jumlahItemKeranjang++;

        echo "    [OK] {$kuantitasBeli} unit {$nama[$idx]} berhasil dimasukkan ke keranjang.\n";
    }

    if ($jumlahItemKeranjang === 0) {
        return 0;
    }

    $totalTagihanBersih = 0;
    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $totalTagihanBersih += $keranjangSubtotal[$i];
    }

    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "                    TOTAL TAGIHAN PEMBELIAN: Rp " . formatRupiah($totalTagihanBersih) . "\n";
    cetakGarisPemisah("-", 80);

    $uangBayar = 0;
    do {
        echo ">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ";
        if (!bacaAngkaAman($uangBayar, $isEof)) {
            if ($isEof) {
                return 0;
            }
            $uangBayar = -1;
        }
        if (isUangKurang($totalTagihanBersih, $uangBayar)) {
            $kekurangan = $totalTagihanBersih - $uangBayar;
            echo "[PERINGATAN] Uang pembayaran tidak mencukupi!\n";
            echo "Kekurangan Uang : Rp " . formatRupiah($kekurangan) . ". Silakan masukkan nominal yang cukup.\n";
        }
    } while (isUangKurang($totalTagihanBersih, $uangBayar));

    $uangKembalian = hitungKembalian($totalTagihanBersih, $uangBayar);
    $waktuTransaksi = dapatkanWaktuSistem();

    // Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
    kurangiStokMaster($stok, $keranjangIndeks, $keranjangQty, $jumlahItemKeranjang);
    cetakStrukBelanja(
        $noPelanggan,
        $waktuTransaksi,
        $namaKasir,
        $keranjangNama,
        $keranjangQty,
        $keranjangHarga,
        $keranjangSubtotal,
        $jumlahItemKeranjang,
        $totalTagihanBersih,
        $uangBayar,
        $uangKembalian
    );
    catatRiwayatTransaksiKeCSV(
        $namaBerkasRiwayat,
        $noPelanggan,
        $waktuTransaksi,
        $keranjangKode,
        $keranjangNama,
        $keranjangKategori,
        $keranjangQty,
        $keranjangHarga,
        $keranjangSubtotal,
        $jumlahItemKeranjang,
        $totalTagihanBersih,
        $uangBayar,
        $uangKembalian
    );

    return $totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
// ============================================================================

function main(): void {
    // Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 2b20";

    $kapasitasMax = 50;
    $namaBerkasKatalog = "katalog_master.csv";
    $namaBerkasRiwayat = "riwayat_transaksi.csv";
    $kode = $nama = $kategori = $harga = $stok = [];

    tampilkanHeaderProgram($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram);

    $jumlahMaster = muatKatalogDariCSV($namaBerkasKatalog, $kode, $nama, $kategori, $harga, $stok, $kapasitasMax);
    if ($jumlahMaster <= 0) {
        echo "[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!\n";
        tampilkanFooterProgram($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram);
        exit(1);
    }

    $totalPelanggan = 0;
    $totalOmset = 0;
    do {
        $totalPelanggan++;
        $totalOmset += layaniTransaksiPelanggan($totalPelanggan, $kode, $nama, $kategori, $harga, $stok, $jumlahMaster, $namaBerkasRiwayat, $namaPengembang);
    } while (konfirmasiLanjutSesi());

    cetakLaporanRekapitulasi($totalPelanggan, $totalOmset, dapatkanWaktuSistem(), $kode, $nama, $stok, $jumlahMaster, $namaBerkasRiwayat);
    tampilkanFooterProgram($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram);
}

main();

/**
 * ============================================================================
 * CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [main()]
 *       |
 *       v
 *    [tampilkanHeaderProgram()] --> Cetak identitas pengembang & mahasiswa
 *       |
 *       v
 *    [muatKatalogDariCSV("katalog_master.csv", ...)]
 *       |--> Gagal / 0 produk --> Cetak galat -> tampilkanFooterProgram() -> exit(1)
 *       +-- Berhasil (> 0)    --> Muat 4 item ke array paralel RAM
 *       v
 *    [Loop do-while Sesi Kasir Multi-Pelanggan]
 *       |--> [layaniTransaksiPelanggan()]
 *       |       |--> Tampilkan etalase produk dari RAM
 *       |       |--> Loop pilih nomor barang (tolak menu invalid & checkout keranjang kosong)
 *       |       |--> Validasi kuantitas (minimal 1 unit & stok cukup)
 *       |       |--> Hitung total & validasi uang tunai (tolak jika kurang)
 *       |       |--> kurangiStokMaster() -> Update stok di RAM via referensi (&)
 *       |       |--> cetakStrukBelanja() -> Tampilkan struk ke terminal
 *       |       +--> catatRiwayatTransaksiKeCSV() -> Append baris ke 'riwayat_transaksi.csv'
 *       |--> Akumulasi $totalOmset
 *       +--> konfirmasiLanjutSesi() (1: Ya / 0: Tutup Kasir)
 *       v
 *    [cetakLaporanRekapitulasi()] & [tampilkanFooterProgram()] --> Selesai (exit code 0)
 *
 * 2. DEEP-DIVE FITUR BARU VERSI 2b20 (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    - fopen($namaBerkas, "ab") (Append Binary Mode di PHP):
 *      Berbeda dengan mode "wb" yang menimpa/mengosongkan berkas dari byte ke-0,
 *      mode "a" / "ab" memposisikan pointer penulisan tepat di akhir berkas (EOF).
 *      Huruf "b" (binary) sangat krusial di Windows agar PHP menulis EOL murni
 *      "\n" (LF) tanpa menerjemahkannya secara diam-diam menjadi "\r\n" (CRLF),
 *      sehingga hash dan ukuran CSV 100% identik dengan acuan C++/Linux.
 *    - Deteksi Auto-Header via clearstatcache() + is_file() + filesize():
 *      PHP menyimpan cache hasil syscall stat() dalam satu proses CLI. Memanggil
 *      'clearstatcache(true, $namaBerkas)' memastikan bahwa pada transaksi pelanggan
 *      #2 dan seterusnya, 'filesize($namaBerkas) > 0' membaca ukuran file terbaru
 *      dari disk sehingga header 11 kolom tidak pernah tertulis ganda.
 *    - Buffer Flushing (fflush() & fclose()):
 *      Operasi fwrite() awalnya masuk ke user-space stream buffer PHP. Memanggil
 *      fflush() dan fclose() mendorong seluruh byte segera ke OS dan melepaskan
 *      lock berkas agar aman dibaca aplikasi lain (mis. Excel / Python Pandas).
 *    - Komparasi Lintas Bahasa (PHP vs C++):
 *      Mode "ab" di PHP setara dengan 'std::ios::app' di C++, mode "a" (newline="\n")
 *      di Python, 'StandardOpenOption.APPEND' di Java, dan 'FileMode.Append' dengan
 *      'UTF8Encoding(false)' di C#.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai Mode "wb" Saat Mencatat Riwayat:
 *      Kesalahan paling fatal adalah membuka file dengan mode "w"/"wb"; akibatnya
 *      transaksi Pelanggan #2 langsung menghapus riwayat Pelanggan #1.
 *    - Lupa Pass-by-Reference (&$stok) pada Fungsi PHP:
 *      Berbeda dengan Java/Python/JS yang otomatis melewatkan array sebagai referensi,
 *      array di PHP menggunakan semantik copy-on-write. Tanpa tanda '&' pada parameter
 *      'array &$stokMaster', pengurangan stok hanya terjadi di salinan lokal dan stok
 *      pada rekapitulasi shift tidak pernah berkurang!
 *    - Lupa clearstatcache() Sebelum filesize():
 *      Tanpa clearstatcache(), PHP dapat mengira ukuran 'riwayat_transaksi.csv'
 *      masih 0 byte setelah transaksi #1, lalu menulis header CSV berulang kali.
 *    - Memakai (int) Cast Tanpa Validasi Angka pada Input Terminal / CSV:
 *      Di PHP, '(int) "abc"' bernilai 0 tanpa error, padahal di C++ 'cin >> int'
 *      memicu failbit dan 'stoi("abc")' melempar exception. Selalu validasi pola
 *      integer dengan regex/filter sebelum mengonversi string menjadi angka.
 * ============================================================================
 */
