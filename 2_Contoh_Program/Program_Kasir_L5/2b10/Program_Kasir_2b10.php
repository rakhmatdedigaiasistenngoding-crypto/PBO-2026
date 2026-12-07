<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Backend POS, Web Architecture, & Enterprise Scripting)
 * Target UI    : Laravel / MVC Native (Aplikasi Web & REST API POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
 * Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
 * & Persistensi Data) dengan memisahkan data produk dari logika program:
 * 1. Pemisahan Logika & Data (Separation of Concerns):
 *    Data master barang tidak lagi di-hardcode di dalam fungsi main(). Seluruh
 *    daftar produk dibaca dari berkas eksternal 'katalog_master.csv'.
 * 2. Ingesti & Deserialisasi Berkas CSV via muatKatalogDariCSV():
 *    Program memeriksa keberadaan berkas via is_file()/is_readable(), membuka
 *    stream via fopen(..., "rb"), melewati baris header dengan fgets(), memecah
 *    token koma dengan explode(",", ...), membersihkan spasi/CRLF dengan trim(),
 *    serta mengonversi harga & stok menjadi integer di memori kerja PHP.
 * 3. Defensive File Guarding & Graceful Termination:
 *    Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
 *    pesan [GALAT FATAL] secara ramah dan berhenti tertib dengan exit(1).
 * 4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
 *    Alur transaksi kasir, validasi stok real-time, mutasi stok via referensi
 *    '&$stok', dan rekapitulasi shift tetap berjalan dengan main() <= 35 baris.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Standar PHP-FIG PSR-1 & PSR-12 menganjurkan:
 *   * camelCase        -> nama fungsi & variabel lokal (muatKatalogDariCSV,
 *                         jumlahMaster) agar konsisten dengan ekosistem Laravel/Symfony.
 *   * UPPER_SNAKE_CASE -> konstanta konfigurasi (KAPASITAS_MAKSIMAL, NAMA_BERKAS_CSV).
 * - Catatan Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):
 *   Konstanta identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) tetap memakai gaya camelCase agar identik
 *   dengan baseline C++ dan mudah dikenali lintas 9 bahasa pemrograman.
 *
 * KOMPARASI SINTAKS PHP VS C++ (ATURAN 13):
 * - Output Terminal: 'echo' dan 'printf()' di PHP adalah padanan langsung
 *   dari 'cout <<' dan manipulator '<iomanip>' ('setw', 'left', 'right') di C++.
 * - Strict Types & Dynamic Variables: Variabel PHP diawali '$' dan bertipe
 *   dinamis, tetapi 'declare(strict_types=1);' + type hint memaksa pemeriksaan
 *   tipe parameter dan return value seketat C++.
 * - Pass-by-Reference (&): Berbeda dari array C++ yang otomatis decay menjadi
 *   pointer, array di PHP bersifat copy-on-write (value type). Kita wajib
 *   menulis 'array &$stok' agar mutasi di fungsi memengaruhi array asli di main().
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
 * dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
 * memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
 * atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
 * diskon paritas NPM, format Rupiah, dan audit stok kritis.
 * ============================================================================
 */

declare(strict_types=1); // Mengaktifkan pemeriksaan tipe ketat PHP 8.4 agar sedisiplin kompilator C++

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
// ============================================================================
const namaPengembang = "Rakhmat Dedi G";
const namaMahasiswa  = "Budi Santoso";
const npmMahasiswa   = "22081010099";
const kelasMahasiswa = "IF-26-PBO";
const versiProgram   = "Versi 2b10";

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/**
 * Prosedur cetakGarisPemisah
 * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
 */
function cetakGarisPemisah(string $karakter, int $panjang): void {
    echo str_repeat($karakter, $panjang) . "\n";
}

/**
 * Prosedur tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta identitas
 * pengembang dan template biodata mahasiswa di awal eksekusi terminal.
 */
function tampilkanHeaderProgram(): void {
    cetakGarisPemisah("=", 80);
    echo "           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA\n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    echo "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah("=", 80);
    echo "MODUL PEMBELAJARAN : " . versiProgram . " (Ingesti Master Katalog CSV & Clean Main)\n";
    echo "PENGEMBANG SISTEM  : " . namaPengembang . "\n";
    echo "OPERATOR MAHASISWA : " . namaMahasiswa . " | NPM: " . npmMahasiswa . " | Kelas: " . kelasMahasiswa . "\n";
    cetakGarisPemisah("-", 80);
}

/**
 * Prosedur tampilkanFooterProgram
 * Mencetak informasi penutup resmi dan watermark identitas di akhir program.
 */
function tampilkanFooterProgram(): void {
    cetakGarisPemisah("=", 80);
    echo "           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP\n";
    echo "      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!\n";
    cetakGarisPemisah("=", 80);
    echo "Versi Modul : " . versiProgram . " | Pengembang: " . namaPengembang . "\n";
    echo "Mahasiswa   : " . namaMahasiswa . " (NPM: " . npmMahasiswa . " | Kelas: " . kelasMahasiswa . ")\n";
    echo "Status      : Shift Kasir Selesai & Database Buffer Dikosongkan\n";
    cetakGarisPemisah("=", 80);
}

/**
 * Prosedur tampilkanEtalase
 * Menampilkan daftar produk aktif hasil pembacaan berkas CSV dalam tabel 6 kolom.
 * Catatan: Kolom satuan/ukuran sengaja dihilangkan (The Missing Code Method).
 */
function tampilkanEtalase(array $kode, array $nama, array $kategori, array $harga, array $stok, int $jumlahMaster): void {
    echo "\n";
    cetakGarisPemisah("-", 80);
    echo "            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)\n";
    cetakGarisPemisah("-", 80);
    // Format printf '%-Ns' (rata kiri) dan '%Ns' (rata kanan) adalah padanan std::left/right + setw(N) di C++
    printf("%-4s%-9s%-34s%-16s%6s%11s\n", "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga (Rp)");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < $jumlahMaster; $i++) {
        printf("%-4d%-9s%-34s%-16s%6d%11d\n", $i + 1, $kode[$i], $nama[$i], $kategori[$i], $stok[$i], $harga[$i]);
    }
    cetakGarisPemisah("-", 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
// ============================================================================

/**
 * Fungsi muatKatalogDariCSV
 * Membuka berkas master katalog CSV, melewati baris header, memecah 5 kolom
 * per baris, mengonversi harga & stok ke integer, dan mengisi array paralel.
 * Mengembalikan:
 * - >= 1 : jumlah produk yang berhasil dimuat ke RAM.
 * - 0    : berkas ada tetapi kosong atau tidak memiliki baris data valid.
 * - -1   : berkas gagal dibuka / tidak ditemukan (Defensive File Guarding).
 */
function muatKatalogDariCSV(
    string $namaBerkas,
    array &$kode,
    array &$nama,
    array &$kategori,
    array &$harga,
    array &$stok,
    int $kapasitasMaksimal
): int {
    // [BARU V2b10] Guarding is_file() + is_readable() sebelum fopen() agar tidak memunculkan warning PHP ke output
    if (!is_file($namaBerkas) || !is_readable($namaBerkas)) {
        return -1;
    }

    // [BARU V2b10] Buka berkas dalam mode baca biner ("rb") agar EOL '\r\n' Windows terbaca konsisten
    $berkas = fopen($namaBerkas, "rb");
    if ($berkas === false) {
        return -1;
    }

    // [BARU V2b10] Baca dan abaikan baris pertama (Header Row: kode,nama,kategori,harga,stok)
    $barisHeader = fgets($berkas);
    if ($barisHeader === false) {
        fclose($berkas);
        return 0; // Berkas benar-benar kosong (0 byte)
    }

    $jumlahTerbaca = 0;
    while (($baris = fgets($berkas)) !== false && $jumlahTerbaca < $kapasitasMaksimal) {
        // Bersihkan UTF-8 BOM (jika ada), spasi, tab, dan '\r\n' dari ujung baris
        $barisBersih = trim(str_replace("\xEF\xBB\xBF", "", $baris));
        if ($barisBersih === "") {
            continue;
        }

        // [BARU V2b10] Pecah baris menjadi array token memakai delimiter koma (padanan stringstream + getline di C++)
        $kolom = explode(",", $barisBersih);
        if (count($kolom) < 5) {
            continue;
        }

        $strHarga = trim($kolom[3]);
        $strStok  = trim($kolom[4]);
        // Validasi format integer sebelum casting (padanan try/catch std::stoi di C++)
        if (preg_match('/^[+-]?\d+$/', $strHarga) !== 1 || preg_match('/^[+-]?\d+$/', $strStok) !== 1) {
            continue;
        }

        $kode[]     = trim($kolom[0]);
        $nama[]     = trim($kolom[1]);
        $kategori[] = trim($kolom[2]);
        $harga[]    = (int)$strHarga;
        $stok[]     = (int)$strStok;
        $jumlahTerbaca++;
    }

    fclose($berkas); // [BARU V2b10] Tutup handle berkas setelah selesai membaca
    return $jumlahTerbaca;
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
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

function buatNomorTransaksi(string $waktuTransaksi, int $noPelanggan): string {
    return sprintf("TRX-%s%s-%03d", substr($waktuTransaksi, 0, 2), substr($waktuTransaksi, 3, 2), $noPelanggan);
}

function isPilihanValid(int $pilihan, int $jumlahMaster): bool {
    return ($pilihan >= 1 && $pilihan <= $jumlahMaster);
}

function isKuantitasValid(int $kuantitas): bool {
    return ($kuantitas > 0);
}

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
 * Fungsi bacaBilanganAman
 * Helper input numerik defensif memakai fgets(STDIN) agar karakter non-angka
 * atau EOF tidak merusak aliran eksekusi CLI.
 */
function bacaBilanganAman(string $labelPrompt, int $nilaiFallback): int {
    echo $labelPrompt;
    $baris = fgets(STDIN);
    if ($baris === false) {
        return $nilaiFallback;
    }
    $bersih = trim($baris);
    if (preg_match('/^[+-]?\d+$/', $bersih) !== 1) {
        return $nilaiFallback;
    }
    return (int)$bersih;
}

function mintaKonfirmasiLanjutSesi(): int {
    $lanjut = -1;
    do {
        $lanjut = bacaBilanganAman("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", -1);
        if (!isKonfirmasiValid($lanjut)) {
            echo "[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n";
        }
    } while (!isKonfirmasiValid($lanjut));
    return $lanjut;
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

function kurangiStokMaster(array &$stokMaster, array $keranjangIndeks, array $keranjangQty, int $jumlahItemKeranjang): void {
    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndeks[$i];
        $stokMaster[$idx] -= $keranjangQty[$i];
    }
}

function cetakLaporanRekapitulasi(
    int $totalPelanggan,
    int $totalOmset,
    string $waktuTutup,
    array $kode,
    array $nama,
    array $stok,
    int $jumlahMaster
): void {
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR\n";
    echo "       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT\n";
    cetakGarisPemisah("=", 80);
    printf("%-35s: %s WIB\n", "Waktu Penutupan Kasir", $waktuTutup);
    printf("%-35s: %s (NPM: %s)\n", "Operator Kasir Bertugas", namaMahasiswa, npmMahasiswa);
    printf("%-35s: %d Orang\n", "Total Pelanggan Dilayani", $totalPelanggan);
    printf("%-35s: Rp %d\n", "Total Omset Penjualan Bersih", $totalOmset);
    cetakGarisPemisah("-", 80);
    // intdiv() melakukan pembagian bilangan bulat seperti operator '/' pada tipe int di C++
    $rataRata = ($totalPelanggan > 0) ? intdiv($totalOmset, $totalPelanggan) : 0;
    printf("%-35s: Rp %d\n", "Rata-rata Transaksi / Pelanggan", $rataRata);
    printf("%-35s: BALANCE / COCOK SESUAI SISTEM\n", "Status Kas Laci Transaksi");
    cetakGarisPemisah("-", 80);
    echo "AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:\n";
    for ($i = 0; $i < $jumlahMaster; $i++) {
        $statusKritis = ($stok[$i] <= 10) ? " [STATUS: STOK KRITIS!]" : "";
        printf("- %s: %-30s : Sisa %d unit%s\n", $kode[$i], $nama[$i], $stok[$i], $statusKritis);
    }
    cetakGarisPemisah("=", 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
// ============================================================================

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
    echo "                   PELAYANAN TRANSAKSI KONSUMEN #" . $noPelanggan . "\n";
    cetakGarisPemisah("=", 80);

    $kapasitasKeranjang = 10;
    $keranjangIndeks = [];
    $keranjangQty = [];
    $keranjangSubtotal = [];
    $jumlahItemKeranjang = 0;
    $tambahBarangLagi = 1;

    do {
        tampilkanEtalase($kode, $nama, $kategori, $harga, $stok, $jumlahMaster);

        $pilihanNomor = 0;
        do {
            $pilihanNomor = bacaBilanganAman("Pilih Nomor Barang (1 - " . $jumlahMaster . "): ", -1);
            if (!isPilihanValid($pilihanNomor, $jumlahMaster)) {
                echo "[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.\n";
            }
        } while (!isPilihanValid($pilihanNomor, $jumlahMaster));

        $idx = $pilihanNomor - 1;

        $kuantitasBeli = 0;
        do {
            $kuantitasBeli = bacaBilanganAman("Masukkan Kuantitas Pembelian (unit > 0): ", -1);
            if (!isKuantitasValid($kuantitasBeli)) {
                echo "[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.\n";
            } elseif (!isStokCukup($stok[$idx], $kuantitasBeli)) {
                echo "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " . $stok[$idx] . " unit. Silakan ulangi.\n";
            }
        } while (!isKuantitasValid($kuantitasBeli) || !isStokCukup($stok[$idx], $kuantitasBeli));

        $subtotal = hitungSubtotal($harga[$idx], $kuantitasBeli);
        $keranjangIndeks[]   = $idx;
        $keranjangQty[]      = $kuantitasBeli;
        $keranjangSubtotal[] = $subtotal;
        $jumlahItemKeranjang++;

        echo ">> " . $nama[$idx] . " (" . $kuantitasBeli . " unit) berhasil ditambahkan ke keranjang.\n";

        if ($jumlahItemKeranjang < $kapasitasKeranjang) {
            do {
                $tambahBarangLagi = bacaBilanganAman("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ", -1);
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
    echo "TOTAL TAGIHAN BELANJA PELANGGAN #" . $noPelanggan . " : Rp " . $totalTagihanBersih . "\n";
    cetakGarisPemisah("-", 80);

    $uangBayar = 0;
    do {
        $uangBayar = bacaBilanganAman("Masukkan Nominal Uang Bayar Tunai (Rp): ", 0);
        if (isUangKurang($totalTagihanBersih, $uangBayar)) {
            $selisihKurang = $totalTagihanBersih - $uangBayar;
            echo "[PERINGATAN] Uang pembayaran kurang sebesar Rp " . $selisihKurang . "! Transaksi belum dapat diselesaikan.\n";
        }
    } while (isUangKurang($totalTagihanBersih, $uangBayar));

    $uangKembalian = hitungKembalian($totalTagihanBersih, $uangBayar);

    // Commit Phase: kurangi stok master di RAM setelah pembayaran sah dan lunas
    kurangiStokMaster($stok, $keranjangIndeks, $keranjangQty, $jumlahItemKeranjang);

    $waktuTransaksi = dapatkanWaktuSistem();
    $nomorTransaksi = buatNomorTransaksi($waktuTransaksi, $noPelanggan);

    // Cetak nota struk pembelian konsumen
    echo "\n";
    cetakGarisPemisah("=", 80);
    echo "                    STRUK BELANJA WARUNG MAKMUR JAYA\n";
    echo "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    echo "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah("-", 80);
    printf("%-20s: %s\n", "No. Transaksi", $nomorTransaksi);
    printf("%-20s: %s WIB\n", "Waktu Transaksi", $waktuTransaksi);
    printf("%-20s: %s (NPM: %s)\n", "Kasir Melayani", namaMahasiswa, npmMahasiswa);
    cetakGarisPemisah("-", 80);
    printf("%-4s%-35s%-8s%-14s%17s\n", "No", "Nama Barang", "Qty", "Harga (Rp)", "Subtotal (Rp)");
    cetakGarisPemisah("-", 80);

    for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
        $idx = $keranjangIndeks[$i];
        printf("%-4d%-35s%-8d%-14d%17d\n", $i + 1, $nama[$idx], $keranjangQty[$i], $harga[$idx], $keranjangSubtotal[$i]);
    }

    cetakGarisPemisah("-", 80);
    printf("%-61s%17d\n", "TOTAL TAGIHAN BERSIH", $totalTagihanBersih);
    printf("%-61s%17d\n", "UANG BAYAR TUNAI", $uangBayar);
    printf("%-61s%17d\n", "UANG KEMBALIAN", $uangKembalian);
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
    $KAPASITAS_MAKSIMAL = 20;
    $kodeBarang = $namaBarang = $kategoriBarang = $hargaBarang = $stokBarang = [];
    $NAMA_BERKAS_CSV = "katalog_master.csv";

    tampilkanHeaderProgram();

    echo "[INFO SISTEM] Membuka berkas master: " . $NAMA_BERKAS_CSV . " ...\n";
    $jumlahMaster = muatKatalogDariCSV($NAMA_BERKAS_CSV, $kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang, $stokBarang, $KAPASITAS_MAKSIMAL);
    if ($jumlahMaster <= 0) {
        echo "[GALAT FATAL] Berkas '" . $NAMA_BERKAS_CSV . "' tidak ditemukan atau kosong!\n";
        tampilkanFooterProgram();
        exit(1); // [BARU V2b10] Terminasi tertib dengan exit code 1 agar OS mendeteksi kegagalan
    }
    echo "[INFO SISTEM] Berhasil memuat " . $jumlahMaster . " produk aktif ke dalam memori kerja (RAM).\n";

    $totalPelangganDilayani = 0;
    $totalOmsetHarian = 0;
    $lanjutSesiKasir = 1;

    do {
        $totalPelangganDilayani++;
        $totalOmsetHarian += layaniTransaksiPelanggan($totalPelangganDilayani, $kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang, $stokBarang, $jumlahMaster);
        $lanjutSesiKasir = mintaKonfirmasiLanjutSesi();
    } while ($lanjutSesiKasir === 1);

    cetakLaporanRekapitulasi($totalPelangganDilayani, $totalOmsetHarian, dapatkanWaktuSistem(), $kodeBarang, $namaBarang, $stokBarang, $jumlahMaster);
    tampilkanFooterProgram();
}

main();

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          |
 *          +--> Inisialisasi Array Paralel Kosong (kode, nama, kategori, harga, stok)
 *          +--> tampilkanHeaderProgram() [Cetak identitas & watermark]
 *          +--> muatKatalogDariCSV("katalog_master.csv", ...)
 *          |         |
 *          |         +--[Berkas Hilang / Kosong (<= 0)]
 *          |         |     +--> Cetak [GALAT FATAL]
 *          |         |     +--> tampilkanFooterProgram()
 *          |         |     +--> exit(1) (Graceful Termination)
 *          |         |
 *          |         +--[Sukses (> 0)]
 *          |               +--> Info jumlah produk termuat ke RAM
 *          |               +--> [DO-WHILE MULTI-SESI KASIR]:
 *          |                         +--> layaniTransaksiPelanggan(...)
 *          |                         |      +--> tampilkanEtalase()
 *          |                         |      +--> Validasi nomor, qty, & stok
 *          |                         |      +--> Validasi pembayaran tunai
 *          |                         |      +--> kurangiStokMaster() via &$stok
 *          |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
 *          |                         |      +--> RETURN $totalTagihanBersih
 *          |                         +--> Akumulasi $totalOmsetHarian
 *          |                         +--> mintaKonfirmasiLanjutSesi()
 *          +--> cetakLaporanRekapitulasi(...) [Audit omset & sisa stok akhir]
 *          +--> tampilkanFooterProgram()
 *          +--> [Selesai Normal: Exit Code 0]
 *
 * 2. DEEP-DIVE PUSTAKA & FUNGSI BARU VS C++ (ATURAN 21):
 *    - fopen($namaBerkas, "rb") & fclose($berkas):
 *      Di C++, kita memakai objek 'std::ifstream' yang berorientasi OOP ringan.
 *      Di PHP prosedural, kita memakai pasangan fungsi 'fopen()' (mengembalikan
 *      resource file pointer) dan 'fclose()' untuk melepas kunci berkas di OS.
 *      Mode "rb" (Read Binary) mencegah translasi newline otomatis agar baris
 *      berakhiran CRLF ('\r\n') Windows maupun LF ('\n') Linux ditangani seragam.
 *    - is_file() & is_readable():
 *      Berbeda dari 'berkas.is_open()' di C++ yang tidak mencetak pesan ke
 *      terminal saat file hilang, 'fopen()' di PHP akan memunculkan PHP Warning
 *      ke stdout/stderr jika file tidak ada. Pemeriksaan 'is_file()' lebih dulu
 *      memastikan perilaku Defensive File Guarding tetap bersih tanpa warning.
 *    - fgets() + explode(",", ...) + trim():
 *      Padanan langsung dari 'std::getline()' dan 'std::stringstream' di C++.
 *      Fungsi 'explode(",", $barisBersih)' memecah string menjadi array terindeks
 *      berdasarkan delimiter koma, lalu 'trim()' membersihkan spasi, '\r', '\n'.
 *    - exit(1):
 *      Di C++, fungsi 'main()' bertipe 'int' sehingga cukup menulis 'return 1;'.
 *      Di PHP CLI, fungsi 'main()' bertipe 'void' sehingga kita memanggil 'exit(1);'
 *      untuk mengirim status kegagalan non-zero ke sistem operasi / test runner.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Simbol Referensi '&' pada Array Stok:
 *      Jika parameter ditulis 'array $stok' tanpa '&', PHP akan menyalin array
 *      saat dimutasi (copy-on-write), sehingga stok yang berkurang di Sesi 1
 *      kembali utuh di Sesi 2! Wajib menulis 'array &$stokMaster'.
 *    - Membagi Integer Memakai Operator '/' Biasa:
 *      Di PHP, '179000 / 2' bernilai float '89500', namun jika tidak habis dibagi
 *      akan muncul angka desimal. Gunakan 'intdiv($totalOmset, $totalPelanggan)'
 *      agar setara dengan pembagian integer C++.
 *    - Lupa Menutup Resource Berkas atau Mengabaikan CRLF:
 *      Tanpa 'trim()', token stok di kolom terakhir masih menyimpan '\r' dari
 *      file CSV Windows sehingga validasi numerik gagal.
 *    - Menutup Tag PHP '?>' di Akhir Berkas:
 *      Sesuai standar PSR-12, berkas PHP murni sebaiknya TIDAK ditutup dengan
 *      '?>' untuk menghindari spasi/newline tak sengaja ikut tercetak ke output.
 */
