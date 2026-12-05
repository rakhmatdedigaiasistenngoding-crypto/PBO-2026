<?php
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.php
 * Versi Program : Versi 3a10 (Adaptasi PHP 8.4 CLI dari Baseline C++)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tercerai-berai
 * dalam 5 array paralel terpisah ($kode[], $nama[], $kategori[], $harga[],
 * $stok[]). Kini seluruh karakteristik dan perilaku produk dibungkus ke
 * dalam satu entitas mandiri: Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & Data Hiding via Class `Barang`:
 *    Membungkus 5 properti privat bertipe ketat ($kode, $nama, $kategori,
 *    $harga, $stok) agar tidak bisa dimanipulasi sembarangan dari luar class.
 * 2. Konstruktor Berparameter (__construct):
 *    Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat getKode(), getNama(), getKategori(), getHarga(),
 *    getStok(), serta menjaga nilai stok via setStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
 *    isStokCukup(), kurangiStok(), dan tampilkanBaris().
 * 5. Koleksi Objek Berbasis Array of Objects (`Barang[]`) & Handle Semantics:
 *    Menggantikan 5 array paralel dengan satu koleksi objek serta memanfaatkan
 *    object handle semantics PHP 8 sehingga mutasi stok terjadi in-place.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai array pembantu
 *    prosedural di luar class sebelum dekomposisi transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (<= 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan fungsi main() yang ringkas sebagai orkestrator tingkat tinggi.
 *
 * Komparasi Edukatif Sintaks PHP vs C++ (Aturan 13 - Baseline Learning):
 * - Output Terminal (`echo` / `printf` vs `cout <<`):
 *   Di C++, tabel rapi membutuhkan `cout << left << setw(32) << nama`.
 *   Di PHP, kita memakai `echo` untuk teks polos dan `printf("%-32s", $nama)`
 *   atau `sprintf()` untuk menghasilkan kolom rapi yang identik byte-for-byte.
 * - Value vs Reference Semantics (`$target = $etalase[$i]` vs `Barang& target`):
 *   Di C++, menyalin elemen `Barang target = etalase[i];` membuat duplikat
 *   objek di Stack sehingga butuh `Barang& target` agar stok asli berubah.
 *   Di PHP 8, variabel objek menyimpan *object handle* menuju objek di Heap,
 *   sehingga `$target->kurangiStok()` langsung memotong stok objek asli di
 *   dalam `$etalase` tanpa perlu tanda `&`.
 * - Operator Akses Anggota (`->` vs `.` & `this->`):
 *   Di C++, `this->stok` dipakai di dalam class sedangkan di luar dipakai titik
 *   (`item.getStok()`). Di PHP, tanda titik (`.`) dipakai untuk menggabung
 *   string, sehingga akses anggota objek SELALU memakai panah tunggal `->`
 *   (`$this->stok`, `$item->getStok()`).
 * - Konstruktor (`__construct` vs Nama Class):
 *   Di C++ nama konstruktor wajib sama dengan nama class (`Barang(...)`). Di
 *   PHP konstruktor memakai magic method `public function __construct(...)`.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name    : Program_Kasir_3a10.php (PascalCase dengan pemisah underscore)
 * - Class Name   : PascalCase (Barang)
 * - Methods/Func : camelCase (isStokCukup, kurangiStok, jalankanSesiTransaksi)
 * - Constants    : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
 * - Variables    : camelCase diawali `$` ($totalPelanggan, $totalOmset)
 * Standar ini mengacu pada PHP-FIG PSR-1 & PSR-12 Coding Style Guide.
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Sesuai Aturan 4.3 (PSR-1/12), konstanta sistem/bisnis memakai `const`
 * berformat UPPER_SNAKE_CASE. Sedangkan identitas template mahasiswa di
 * main() ($namaMahasiswa, $npmMahasiswa, $kelasMahasiswa) sengaja berbentuk
 * variabel camelCase agar 100% selaras baik dengan standar PSR-12 maupun
 * kontrak nama variabel template pada Aturan 12.
 * ============================================================================
 */

declare(strict_types=1); // [Baru 3a10] Mengaktifkan strict typing agar validasi tipe parameter seketat C++

// Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
const LEBAR_GARIS_UTAMA   = 80;
const LEBAR_TABEL_ETALASE = 93;
const LEBAR_TABEL_REKAP   = 97;
const LEBAR_STRUK         = 60;
const BATAS_STOK_KRITIS   = 10;

// ============================================================================
// UTILITAS PEMFORMATAN ANGKA, ANTARMUKA KONSOL, & PEMBACAAN INPUT CLI
// ============================================================================

function formatAngkaRibuan(int $nominal): string {
    $negatif = ($nominal < 0);
    $nilaiAbsolut = $negatif ? -$nominal : $nominal;
    $strNominal = (string)$nilaiAbsolut;
    $hasil = "";
    $hitung = 0;

    for ($i = strlen($strNominal) - 1; $i >= 0; $i--) {
        $hasil = $strNominal[$i] . $hasil;
        $hitung++;
        if ($hitung % 3 === 0 && $i > 0) {
            $hasil = "." . $hasil;
        }
    }
    return $negatif ? ("-" . $hasil) : $hasil;
}

function formatRupiah(int $nominal): string {
    return "Rp " . formatAngkaRibuan($nominal);
}

function cetakGarisPemisah(string $karakter, int $panjang): void {
    // str_repeat() di PHP adalah padanan langsung string(panjang, karakter) di C++
    echo str_repeat($karakter, $panjang) . "\n";
}

function bacaBarisInput(string $prompt): ?string {
    echo $prompt;
    $baris = fgets(STDIN); // Membaca 1 baris penuh dari stream STDIN CLI
    if ($baris === false) {
        return null; // Menandai kondisi EOF (padanan cin.eof() di C++)
    }
    return trim($baris);
}

function parseBilanganBulat(string $raw): ?int {
    // Memastikan string murni bilangan bulat (menolak teks kosong, huruf, maupun desimal)
    if (preg_match('/^[+-]?\d+$/', $raw) !== 1) {
        return null;
    }
    return (int)$raw;
}

// ============================================================================
// BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
// ============================================================================

// [Baru 3a10] Kata kunci 'class' mendefinisikan blueprint objek Barang secara utuh
class Barang {
    private string $kode;     // [Baru 3a10] 'private' + type hint mengunci atribut dari akses luar (Data Hiding)
    private string $nama;
    private string $kategori;
    private int $harga;
    private int $stok;

    // [Baru 3a10] Magic method '__construct' otomatis berjalan saat 'new Barang(...)' dipanggil
    public function __construct(string $kode, string $nama, string $kategori, int $harga, int $stok) {
        // [Baru 3a10] '$this->' merujuk atribut objek aktif (padanan pointer 'this->' di C++)
        $this->kode = $kode;
        $this->nama = $nama;
        $this->kategori = $kategori;
        $this->harga = max(0, $harga); // Guarding: harga barang tidak mungkin minus
        $this->stok = max(0, $stok);   // Guarding: stok awal minimal 0 unit
    }

    // Accessor Methods (Getters): protokol baca aman tanpa membuka akses tulis langsung
    public function getKode(): string {
        return $this->kode;
    }

    public function getNama(): string {
        return $this->nama;
    }

    public function getKategori(): string {
        return $this->kategori;
    }

    public function getHarga(): int {
        return $this->harga;
    }

    public function getStok(): int {
        return $this->stok;
    }

    // Mutator Method (Setter Terproteksi): pintu resmi mengubah stok dengan validasi anti-negatif
    public function setStok(int $stokBaru): void {
        if ($stokBaru >= 0) {
            $this->stok = $stokBaru;
        } else {
            echo "[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!\n";
        }
    }

    // Instance Behavior Methods: objek mengecek dan memotong stok miliknya sendiri
    public function isStokCukup(int $kuantitas): bool {
        return $kuantitas > 0 && $kuantitas <= $this->stok;
    }

    public function kurangiStok(int $kuantitas): void {
        if ($this->isStokCukup($kuantitas)) {
            $this->stok -= $kuantitas; // Mutasi langsung pada state internal objek ini
        }
    }

    // Delegasi cetak baris tabel: objek tahu cara merapikan tampilannya sendiri (printf padanan setw C++)
    public function tampilkanBaris(int $noUrut): void {
        printf(
            "| %2d | %-6s | %-32s | %-18s | Rp %9s | %4d |\n",
            $noUrut,
            $this->kode,
            $this->nama,
            $this->kategori,
            formatAngkaRibuan($this->harga),
            $this->stok
        );
    }
}

// ============================================================================
// BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
// ============================================================================

function tampilkanHeaderProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)\n";
    echo "          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS\n";
    echo "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    echo "                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    echo "Identitas Pengembang : {$namaPengembang}\n";
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
    echo "Identitas Mahasiswa  :\n";
    echo "Nama          : {$namaMahasiswa}\n";
    echo "NPM           : {$npmMahasiswa}\n";
    echo "Kelas         : {$kelasMahasiswa}\n";
    echo "Versi Program : {$versiProgram}\n";
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
}

function tampilkanFooterProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    echo "\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    echo "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
    echo "         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.\n";
    echo "Pengembang    : {$namaPengembang}\n";
    echo "Mahasiswa     : {$namaMahasiswa} | NPM: {$npmMahasiswa} | Kelas: {$kelasMahasiswa}\n";
    echo "Versi Program : {$versiProgram}\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
}

/**
 * @return Barang[]
 */
function inisialisasiEtalaseToko(): array {
    // [Baru 3a10] Satu wadah array of Barang objects menggantikan 5 array paralel lama
    // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
    return [
        new Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50),
        new Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30),
        new Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70),
        new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100),
    ];
}

/**
 * @param Barang[] $etalase
 */
function tampilkanEtalase(array $etalase): void {
    echo "\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):\n";
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
    echo "| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |\n";
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);

    foreach ($etalase as $i => $item) {
        // Delegasi: setiap objek Barang mencetak baris tabelnya sendiri
        $item->tampilkanBaris($i + 1);
    }
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
}

// ============================================================================
// BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
// ============================================================================

/**
 * @param int[] $keranjangIndeks
 * @param int[] $keranjangQty
 */
function hitungQtyDiKeranjang(array $keranjangIndeks, array $keranjangQty, int $idxBarang): int {
    $total = 0;
    foreach ($keranjangIndeks as $i => $idxItem) {
        if ($idxItem === $idxBarang) {
            $total += $keranjangQty[$i];
        }
    }
    return $total;
}

function buatNomorTransaksi(int $noPelanggan): string {
    // sprintf '%03d' membentuk zero-padding 3 digit (padanan setfill('0') + setw(3) di C++)
    return sprintf("TRX261117-%03d", $noPelanggan);
}

/**
 * @param Barang[] $etalase
 * @param int[]    $keranjangIndeks
 * @param int[]    $keranjangQty
 * @param int[]    $keranjangSubtotal
 */
function cetakRingkasanKeranjang(
    array $etalase,
    array $keranjangIndeks,
    array $keranjangQty,
    array $keranjangSubtotal,
    int $totalTagihan
): void {
    echo "\nRINGKASAN KERANJANG BELANJA:\n";
    cetakGarisPemisah('-', 74);
    foreach ($keranjangIndeks as $i => $idxBarang) {
        $item = $etalase[$idxBarang];
        printf(
            "%d. %-32s x %3d @ %-10s = %s\n",
            $i + 1,
            $item->getNama(),
            $keranjangQty[$i],
            formatRupiah($item->getHarga()),
            formatRupiah($keranjangSubtotal[$i])
        );
    }
    cetakGarisPemisah('-', 74);
    echo "TOTAL TAGIHAN BELANJA : " . formatRupiah($totalTagihan) . "\n";
}

/**
 * @param Barang[] $etalase
 * @param int[]    $keranjangIndeks
 * @param int[]    $keranjangQty
 * @param int[]    $keranjangSubtotal
 */
function bangunIsiStruk(
    string $nomorTransaksi,
    string $kasirBertugas,
    array $etalase,
    array $keranjangIndeks,
    array $keranjangQty,
    array $keranjangSubtotal,
    int $totalTagihan,
    int $uangBayar,
    int $uangKembalian
): string {
    $garisSama = str_repeat('=', LEBAR_STRUK);
    $garisStrip = str_repeat('-', LEBAR_STRUK);

    $isi = $garisSama . "\n";
    $isi .= "          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
    $isi .= "     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton\n";
    $isi .= $garisSama . "\n";
    $isi .= "No. Transaksi : {$nomorTransaksi}\n";
    $isi .= "Kasir         : {$kasirBertugas}\n";
    $isi .= $garisStrip . "\n";
    $isi .= "Rincian Belanja:\n";

    foreach ($keranjangIndeks as $i => $idxBarang) {
        $item = $etalase[$idxBarang];
        $isi .= ($i + 1) . ". " . $item->getNama() . "\n";
        $isi .= sprintf(
            "   %d x %-11s = %s\n",
            $keranjangQty[$i],
            formatRupiah($item->getHarga()),
            formatRupiah($keranjangSubtotal[$i])
        );
    }

    $isi .= $garisStrip . "\n";
    $isi .= "Total Tagihan : " . formatRupiah($totalTagihan) . "\n";
    $isi .= "Uang Dibayar  : " . formatRupiah($uangBayar) . "\n";
    $isi .= "Uang Kembalian: " . formatRupiah($uangKembalian) . "\n";
    $isi .= $garisSama . "\n";
    $isi .= "Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    $isi .= "Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    $isi .= $garisSama . "\n";
    return $isi;
}

function eksporStrukKeBerkas(string $namaBerkasStruk, string $isiStruk): void {
    // Mode 'wb' memastikan penulisan berkas binary-safe dengan EOL '\n' (LF) murni lintas OS
    $berkas = @fopen($namaBerkasStruk, 'wb');
    if ($berkas === false) {
        echo "[PERINGATAN] Gagal membuat berkas struk '{$namaBerkasStruk}'.\n";
        return;
    }

    fwrite($berkas, $isiStruk);
    fflush($berkas);
    fclose($berkas);
    echo "[INFO] Nota resmi berhasil diekspor ke '{$namaBerkasStruk}'\n";
}

function prosesPembayaranTunai(int $totalTagihan): int {
    while (true) {
        $rawBayar = bacaBarisInput("Masukkan Uang Tunai Pembayaran (Rp): ");
        if ($rawBayar === null) {
            return $totalTagihan;
        }
        $uangBayar = parseBilanganBulat($rawBayar);
        if ($uangBayar === null) {
            echo "[PERINGATAN] Nominal pembayaran harus berupa angka!\n";
            continue;
        }
        if ($uangBayar < $totalTagihan) {
            $selisihKurang = $totalTagihan - $uangBayar;
            echo "[PERINGATAN] Uang kurang sebesar " . formatRupiah($selisihKurang)
                . "! Silakan bayar pas atau lebih.\n";
            continue;
        }
        return $uangBayar;
    }
}

// ============================================================================
// BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
// ============================================================================

/**
 * @param Barang[] $etalase
 */
function jalankanSesiTransaksi(int $noPelanggan, array $etalase, string $kasirBertugas): int {
    echo "\n>>> MEMULAI TRANSAKSI KONSUMEN #{$noPelanggan} <<<\n";

    // Struktur pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
    $keranjangIndeks = [];
    $keranjangQty = [];
    $keranjangSubtotal = [];
    $jumlahProduk = count($etalase);

    while (true) {
        tampilkanEtalase($etalase);
        $rawPilihan = bacaBarisInput("Pilih Nomor Barang (1-{$jumlahProduk}) atau 0 untuk Selesai: ");
        if ($rawPilihan === null) {
            break;
        }

        $pilihan = parseBilanganBulat($rawPilihan);
        if ($pilihan === null) {
            echo "[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-{$jumlahProduk}.\n";
            continue;
        }

        if ($pilihan === 0) {
            if (empty($keranjangIndeks)) {
                echo "[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.\n";
                continue;
            }
            break;
        }

        if ($pilihan < 1 || $pilihan > $jumlahProduk) {
            echo "[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-{$jumlahProduk}.\n";
            continue;
        }

        $idxBarang = $pilihan - 1;
        // [Baru 3a10] Di PHP 8, variabel objek memegang handle ke objek asli di Heap (mirip Barang& C++)
        $target = $etalase[$idxBarang];

        $rawQty = bacaBarisInput("Masukkan Kuantitas Beli untuk [" . $target->getNama() . "]: ");
        if ($rawQty === null) {
            break;
        }

        $qtyBeli = parseBilanganBulat($rawQty);
        if ($qtyBeli === null) {
            echo "[PERINGATAN] Kuantitas harus berupa angka bulat positif!\n";
            continue;
        }

        if ($qtyBeli <= 0) {
            echo "[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.\n";
            continue;
        }

        $qtySudahDiKeranjang = hitungQtyDiKeranjang($keranjangIndeks, $keranjangQty, $idxBarang);
        if (!$target->isStokCukup($qtySudahDiKeranjang + $qtyBeli)) {
            $sisaEfektif = $target->getStok() - $qtySudahDiKeranjang;
            echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama()
                . "] adalah {$sisaEfektif}.\n";
            continue;
        }

        $keranjangIndeks[] = $idxBarang;
        $keranjangQty[] = $qtyBeli;
        $keranjangSubtotal[] = $target->getHarga() * $qtyBeli;
        echo "[OK] {$qtyBeli} unit [" . $target->getNama()
            . "] berhasil dimasukkan ke keranjang belanja.\n";
    }

    if (empty($keranjangIndeks)) {
        return 0;
    }

    $totalTagihan = array_sum($keranjangSubtotal);
    cetakRingkasanKeranjang($etalase, $keranjangIndeks, $keranjangQty, $keranjangSubtotal, $totalTagihan);
    $uangBayar = prosesPembayaranTunai($totalTagihan);
    $uangKembalian = $uangBayar - $totalTagihan;

    // Mutasi stok in-place langsung pada objek Barang di Heap melalui object handle
    foreach ($keranjangIndeks as $i => $idxBarang) {
        $target = $etalase[$idxBarang];
        $target->kurangiStok($keranjangQty[$i]);
    }

    $nomorTransaksi = buatNomorTransaksi($noPelanggan);
    $namaBerkasStruk = "struk_{$nomorTransaksi}.txt";
    $isiStruk = bangunIsiStruk(
        $nomorTransaksi,
        $kasirBertugas,
        $etalase,
        $keranjangIndeks,
        $keranjangQty,
        $keranjangSubtotal,
        $totalTagihan,
        $uangBayar,
        $uangKembalian
    );

    echo "\n" . $isiStruk;
    eksporStrukKeBerkas($namaBerkasStruk, $isiStruk);
    return $totalTagihan;
}

function konfirmasiPelangganBerikutnya(): int {
    while (true) {
        $rawPilihan = bacaBarisInput("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        if ($rawPilihan === null) {
            return 0;
        }
        $pilihan = parseBilanganBulat($rawPilihan);
        if ($pilihan === null) {
            echo "[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.\n";
            continue;
        }
        if ($pilihan === 0 || $pilihan === 1) {
            return $pilihan;
        }
        echo "[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).\n";
    }
}

/**
 * @param Barang[] $etalase
 */
function cetakLaporanRekapitulasiShift(int $totalPelanggan, int $totalOmset, array $etalase): void {
    echo "\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    echo "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    echo "Total Pelanggan Terlayani : {$totalPelanggan} Orang\n";
    echo "Total Omset Penjualan     : " . formatRupiah($totalOmset) . "\n";
    echo "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
    echo "| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |\n";
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);

    foreach ($etalase as $i => $item) {
        $statusStok = ($item->getStok() <= BATAS_STOK_KRITIS) ? "STOK KRITIS" : "Aman";
        printf(
            "| %2d | %-6s | %-32s | %-18s | %9d | %-11s |\n",
            $i + 1,
            $item->getKode(),
            $item->getNama(),
            $item->getKategori(),
            $item->getStok(),
            $statusStok
        );
    }
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
}

// ============================================================================
// BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
// ============================================================================

function main(): void {
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 3a10";

    tampilkanHeaderProgram($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram);
    $etalase = inisialisasiEtalaseToko();

    $totalPelanggan = 0;
    $totalOmset = 0;
    $lanjutSesi = 1;

    do {
        $totalPelanggan++;
        $totalOmset += jalankanSesiTransaksi($totalPelanggan, $etalase, $namaPengembang);
        $lanjutSesi = konfirmasiPelangganBerikutnya();
    } while ($lanjutSesi === 1);

    cetakLaporanRekapitulasiShift($totalPelanggan, $totalOmset, $etalase);
    tampilkanFooterProgram($namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram);
}

main();

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan identitas developer & template identitas mahasiswa,
 *      mencetak Header Program, lalu memanggil inisialisasiEtalaseToko()
 *      untuk melahirkan 4 objek `Barang` ke dalam array `$etalase`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan melalui fungsi
 *      jalankanSesiTransaksi():
 *      * Menampilkan etalase lewat delegasi `$item->tampilkanBaris($i + 1)`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan
 *        kecukupan stok langsung pada objek lewat `$target->isStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar tidak kurang dari tagihan.
 *      * Memotong stok objek secara langsung di memori Heap lewat method
 *        `$target->kurangiStok($qty)`.
 *      * Mencetak struk ke terminal dan mengekspornya ke `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS) dan
 *      tampilkanFooterProgram() menutup eksekusi program dengan tertib.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21 & Aturan 13):
 *    - `declare(strict_types=1);` & Typed Properties (`private string $kode;`):
 *      Sejak PHP 7.4/8.x, properti di dalam class dapat diberi tipe eksplisit
 *      layaknya `private string kode;` di C++ atau Java. Bersama `strict_types=1`,
 *      PHP menolak pengiriman tipe data yang keliru (misal string ke parameter `int`).
 *    - `class Barang`, `private`, `public`, & `__construct(...)`:
 *      Berbeda dengan C++ yang memakai nama class untuk konstruktor, PHP wajib
 *      menggunakan magic method `public function __construct(...)`. Seluruh
 *      properti privat hanya boleh diakses melalui getter/setter dan method perilaku.
 *    - Object Handle Semantics (`$target = $etalase[$idxBarang]`) vs C++ (`Barang&`):
 *      Di C++, array/vector menyimpan objek langsung secara value, sehingga
 *      menulis `Barang target = etalase[i]` menyalin objek dan butuh `&` agar
 *      mutasi stok mengenai objek asli. Di PHP 8, variabel objek bukan berisi
 *      salinan fisik objek melainkan *object identifier/handle* ke Heap. Bahkan
 *      saat `$etalase` dikirim sebagai `array $etalase` (by value), perubahan
 *      lewat `$target->kurangiStok()` langsung mengubah stok objek di `main()`.
 *    - `fgets(STDIN)` + `preg_match('/^[+-]?\d+$/', ...)` vs `cin >>`:
 *      Di PHP CLI, `fgets(STDIN)` membaca satu baris utuh dan mengembalikan
 *      `false` saat EOF (padanan `cin.eof()`). Karena PHP tidak memiliki
 *      `cin.ignore()`, memvalidasi input memakai `trim()` dan regex integer
 *      menghindari bug klasik `is_numeric("1.5")` atau `(int)"abc" === 0`.
 *    - `fopen($nama, 'wb')` & `fwrite()` / `fflush()` / `fclose()`:
 *      Mode `'wb'` menjamin berkas struk `.txt` ditulis bersih (truncate)
 *      dengan baris baru `\n` (LF) tanpa konversi CRLF otomatis.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai Titik `.` Alih-alih Panah `->` untuk Memanggil Method Objek:
 *      Kesalahan paling sering mahasiswa yang baru pindah dari C++/Java/Python!
 *      Di PHP, `target.getNama()` adalah sintaks penggabungan string (concat),
 *      bukan akses objek. Wajib memakai `$target->getNama()`.
 *    - Lupa `$this->` di Dalam Method Class `Barang`:
 *      Menulis `$stok -= $kuantitas;` tanpa `$this->` hanya mengubah variabel
 *      lokal di dalam method dan TIDAK pernah memotong stok milik objek!
 *    - Menggunakan `(int)$raw` Tanpa Validasi Angka Lebih Dulu:
 *      Di PHP, `(int)"abc"` diam-diam berubah menjadi `0` (seolah-olah user
 *      memilih menu `0` Selesai!). Validasi `parseBilanganBulat()` wajib
 *      dipasang sebelum konversi `(int)`.
 *    - Menyerobot Urutan Validasi `qty <= 0` vs `isStokCukup($qty)`:
 *      Karena `isStokCukup(0)` mengembalikan `false`, validasi `$qtyBeli <= 0`
 *      harus diperiksa lebih dulu agar pesan errornya akurat.
 * ============================================================================
 */
