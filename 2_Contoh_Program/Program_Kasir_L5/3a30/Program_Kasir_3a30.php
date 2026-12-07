<?php
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.php
 * Versi Program : Versi 3a30 (Manajemen Layanan POS Penuh: Class Kasir / Pure OOP Orchestration)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, sistem sudah memodelkan objek domain 'Barang', 'ItemBelanja',
 * dan 'Transaksi', namun orkestrasi sesi kasir (katalog etalase, loop transaksi,
 * pembacaan input, format Rupiah, header/footer, serta rekapitulasi shift) masih
 * berupa fungsi prosedural bebas di luar class. Pada Versi 3a30 ini, seluruh
 * sistem berevolusi menjadi Pure OOP Orchestration:
 *
 * 1. Penambahan Controller Object ('Class Kasir'):
 *    Sistem kini terdiri dari 4 class kolaboratif penuh tanpa fungsi bebas luar:
 *    - Class 'Barang'      : Entitas master produk toko, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Relasi asosiasi ke objek Barang & kalkulasi subtotal.
 *    - Class 'Transaksi'   : Relasi agregasi ItemBelanja, pelunasan, struk & ekspor.
 *    - Class 'Kasir'       : Controller sesi POS (kelola etalase, shift, & I/O).
 * 2. Pemisahan Public API (+) dan Private Helper Methods (-):
 *    Di PHP 8, method internal seperti 'inisialisasiKatalog()',
 *    'buatNomorTransaksi()', 'bacaBilanganBulat()', 'konfirmasiLanjutSesi()',
 *    dan 'formatRupiah()' diberi visibilitas 'private' agar terenkapsulasi rapi.
 * 3. Shift State Encapsulation:
 *    Status operasional shift ('$prefixTransaksi', '$etalase',
 *    '$totalPelangganTerlayani', '$totalOmsetShift', '$scanner') dibungkus
 *    sebagai properti privat milik objek 'Kasir' yang siap untuk arsitektur MVC.
 * 4. Komparasi C++ (Aturan 13):
 *    - Di C++, kita memakai 'std::shared_ptr<Barang>' dan 'std::vector<Barang>';
 *      di PHP 8, setiap variabel objek otomatis menyimpan Object Handle menuju
 *      objek fisik di memori Zend Engine, dan array terindeks menampung koleksi.
 *    - Stream 'STDIN' dan 'fgets()' + 'filter_var(..., FILTER_VALIDATE_INT)'
 *      menggantikan 'std::cin >>' serta pemulihan stream '<limits>' pada C++.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG11 : Biskuit Kelapa Kaleng 450 g            (Makanan Ringan)     - Rp 25.000 | Stok: 20
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg           (Sembako)            - Rp 12.000 | Stok: 35
 *    - BRG13 : Kecap Manis Botol 600 ml               (Bumbu Dapur)        - Rp 21.000 | Stok: 30
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
 * 6. Ultra-Clean Main Architecture (<= 15 Baris Kode):
 *    Fungsi 'main()' cukup menginstansiasi 'new Kasir("TRX261130-")' dan
 *    memanggil '$mesinKasir->jalankanShift()' tanpa satu pun fungsi bebas luar.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions - PHP-FIG PSR-1/12):
 * Mengacu pada standar industri PHP modern (PHP-FIG PSR-1 & PSR-12):
 * - Nama Berkas    : PascalCase_Versi -> Program_Kasir_3a30.php
 * - Nama Class     : PascalCase       -> Barang, ItemBelanja, Transaksi, Kasir
 *   (Alasan: membedakan blueprint tipe objek dari variabel $objek secara langsung)
 * - Method & Properti: camelCase      -> jalankanShift, prosesSatuPelanggan
 *   (Alasan: aturan wajib PSR-1 untuk konsistensi method OOP ekosistem PHP)
 * - Konstanta      : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: aturan wajib PSR-1 agar konstanta baca-saja langsung terlihat jelas)
 * ============================================================================
 */

declare(strict_types=1);

// ============================================================================
// KONFIGURASI IDENTITAS TAMPILAN (Konstanta Read-Only, Bukan State Transaksi)
// ============================================================================
const NAMA_PENGEMBANG = "Rakhmat Dedi G";
const VERSI_PROGRAM   = "Versi 3a30";
const NAMA_MAHASISWA  = "Budi Santoso";
const NPM_MAHASISWA   = "22081010099";
const KELAS_MAHASISWA = "IF-26-PBO";

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Komparasi C++: Typed Properties PHP 8 ('private string $kode') mewajibkan tipe
// data konsisten di dalam class sebagaimana deklarasi field pada C++.

class Barang
{
    private string $kode;
    private string $nama;
    private string $kategori;
    private int $harga;
    private int $stok;

    public function __construct(string $kode, string $nama, string $kategori, int $harga, int $stok)
    {
        $this->kode = $kode;
        $this->nama = $nama;
        $this->kategori = $kategori;
        $this->harga = max(0, $harga);
        $this->stok = max(0, $stok);
    }

    private function formatRupiah(int $nominal): string
    {
        return number_format((float) $nominal, 0, ',', '.');
    }

    // Accessor Methods (Getters)
    public function getKode(): string { return $this->kode; }
    public function getNama(): string { return $this->nama; }
    public function getKategori(): string { return $this->kategori; }
    public function getHarga(): int { return $this->harga; }
    public function getStok(): int { return $this->stok; }

    // Mutator Method (Setter) dengan penjaga agar stok tidak bernilai negatif
    public function setStok(int $stokBaru): void
    {
        if ($stokBaru >= 0) {
            $this->stok = $stokBaru;
        }
    }

    public function isStokCukup(int $kuantitas): bool
    {
        return $kuantitas > 0 && $kuantitas <= $this->stok;
    }

    public function kurangiStok(int $kuantitas): void
    {
        if ($this->isStokCukup($kuantitas)) {
            $this->stok -= $kuantitas;
        }
    }

    // Mencetak satu baris info produk pada tabel etalase (lebar nama produk 40 karakter)
    public function tampilkanBaris(int $noUrut): void
    {
        printf(
            "| %2d | %-6s | %-40s | %-18s | Rp %9s | %4d |\n",
            $noUrut,
            $this->kode,
            $this->nama,
            $this->kategori,
            $this->formatRupiah($this->harga),
            $this->stok
        );
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Komparasi C++: Di PHP 8, tipe '?Barang' menyimpan Object Handle menuju objek
// Barang asli di Zend Engine tanpa perlu std::shared_ptr<Barang> seperti C++.

class ItemBelanja
{
    private ?Barang $barang;
    private int $kuantitas;

    public function __construct(?Barang $barang, int $kuantitas)
    {
        $this->barang = $barang;
        $this->kuantitas = max(0, $kuantitas);
    }

    private function formatRupiah(int $nominal): string
    {
        return number_format((float) $nominal, 0, ',', '.');
    }

    public function getBarang(): ?Barang { return $this->barang; }
    public function getKuantitas(): int { return $this->kuantitas; }

    public function setKuantitas(int $kuantitasBaru): void
    {
        if ($kuantitasBaru > 0) {
            $this->kuantitas = $kuantitasBaru;
        }
    }

    public function hitungSubtotal(): int
    {
        if ($this->barang === null) {
            return 0;
        }
        return $this->barang->getHarga() * $this->kuantitas;
    }

    // Mencetak 1 baris ringkasan item keranjang belanja (lebar nama 40 karakter)
    public function tampilkanBarisItem(int $noUrut): void
    {
        if ($this->barang === null) {
            return;
        }
        printf(
            "%d. %-40s x %3d @ Rp %7s = Rp %9s\n",
            $noUrut,
            $this->barang->getNama(),
            $this->kuantitas,
            $this->formatRupiah($this->barang->getHarga()),
            $this->formatRupiah($this->hitungSubtotal())
        );
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi mengelola array ItemBelanja (padanan std::vector di C++),
// menghitung total, memvalidasi uang tunai, melunasi stok, & mengekspor nota.

class Transaksi
{
    private string $noTransaksi;
    /** @var ItemBelanja[] */
    private array $daftarItem;
    private int $uangBayar;

    public function __construct(string $noTransaksi)
    {
        $this->noTransaksi = $noTransaksi;
        $this->daftarItem = [];
        $this->uangBayar = 0;
    }

    private function formatRupiah(int $nominal): string
    {
        return number_format((float) $nominal, 0, ',', '.');
    }

    private function cetakGarisPemisah(string $karakter, int $panjang): void
    {
        echo str_repeat($karakter, $panjang) . "\n";
    }

    private function formatRingkasanPembayaran(): string
    {
        return "Total Tagihan         : Rp " . $this->formatRupiah($this->hitungTotalTagihan()) . "\n"
             . "Uang Dibayar          : Rp " . $this->formatRupiah($this->uangBayar) . "\n"
             . "Uang Kembalian        : Rp " . $this->formatRupiah($this->hitungKembalian()) . "\n";
    }

    public function getNoTransaksi(): string { return $this->noTransaksi; }

    /** @return ItemBelanja[] */
    public function getDaftarItem(): array
    {
        return $this->daftarItem;
    }

    public function getUangBayar(): int { return $this->uangBayar; }

    public function setUangBayar(int $nominal): void
    {
        $this->uangBayar = ($nominal >= 0) ? $nominal : 0;
    }

    public function isKeranjangKosong(): bool
    {
        return empty($this->daftarItem);
    }

    public function tambahItem(?Barang $barang, int $kuantitas): bool
    {
        if ($barang === null || $kuantitas <= 0) {
            return false;
        }
        $totalQtyBarangIni = $kuantitas;
        foreach ($this->daftarItem as $item) {
            // Operator '===' memeriksa kesamaan identitas objek fisik di memori
            if ($item->getBarang() === $barang) {
                $totalQtyBarangIni += $item->getKuantitas();
            }
        }
        if (!$barang->isStokCukup($totalQtyBarangIni)) {
            return false;
        }
        $this->daftarItem[] = new ItemBelanja($barang, $kuantitas);
        return true;
    }

    public function hitungTotalTagihan(): int
    {
        $total = 0;
        foreach ($this->daftarItem as $item) {
            $total += $item->hitungSubtotal();
        }
        return $total;
    }

    public function isPembayaranCukup(): bool
    {
        return !empty($this->daftarItem) && $this->uangBayar >= $this->hitungTotalTagihan();
    }

    public function hitungKembalian(): int
    {
        $total = $this->hitungTotalTagihan();
        return ($this->uangBayar >= $total) ? ($this->uangBayar - $total) : 0;
    }

    public function prosesPelunasan(): void
    {
        if (!$this->isPembayaranCukup()) {
            return;
        }
        foreach ($this->daftarItem as $item) {
            $barang = $item->getBarang();
            if ($barang !== null) {
                $barang->kurangiStok($item->getKuantitas());
            }
        }
    }

    public function cetakRingkasanKeranjang(): void
    {
        echo "\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):\n";
        $this->cetakGarisPemisah('-', 78);
        foreach ($this->daftarItem as $i => $item) {
            $item->tampilkanBarisItem($i + 1);
        }
        $this->cetakGarisPemisah('-', 78);
        echo "TOTAL TAGIHAN BELANJA : Rp " . $this->formatRupiah($this->hitungTotalTagihan()) . "\n";
    }

    public function cetakStruk(): void
    {
        echo "\n";
        $this->cetakGarisPemisah('=', 78);
        echo "                    STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
        $this->cetakGarisPemisah('=', 78);
        echo "No. Transaksi         : {$this->noTransaksi}\n";
        echo "Waktu Transaksi       : 30/11/2026 14:00 WIB\n";
        $this->cetakGarisPemisah('-', 78);
        foreach ($this->daftarItem as $i => $item) {
            $item->tampilkanBarisItem($i + 1);
        }
        $this->cetakGarisPemisah('-', 78);
        echo $this->formatRingkasanPembayaran();
        $this->cetakGarisPemisah('=', 78);
    }

    public function eksporNotaBerkas(string $namaBerkas): void
    {
        $konten  = "==============================================================================\n";
        $konten .= "                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n";
        $konten .= "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        $konten .= "==============================================================================\n";
        $konten .= "No. Transaksi         : {$this->noTransaksi}\n";
        $konten .= "Waktu Transaksi       : 30/11/2026 14:00 WIB\n";
        $konten .= "Kasir / Engine        : PBO " . VERSI_PROGRAM . " (Barang, ItemBelanja, Transaksi, Kasir)\n";
        $konten .= "Identitas             : " . NAMA_PENGEMBANG . " | " . NAMA_MAHASISWA
                 . " (" . NPM_MAHASISWA . " / " . KELAS_MAHASISWA . ")\n";
        $konten .= "------------------------------------------------------------------------------\n";
        $konten .= sprintf("%-40s| %3s | %-12s | %-13s\n", "Nama Barang", "Qty", "Harga", "Subtotal");
        $konten .= "------------------------------------------------------------------------------\n";
        foreach ($this->daftarItem as $item) {
            $b = $item->getBarang();
            if ($b === null) {
                continue;
            }
            $konten .= sprintf(
                "%-40s| %3d | Rp %9s | Rp %10s\n",
                $b->getNama(),
                $item->getKuantitas(),
                $this->formatRupiah($b->getHarga()),
                $this->formatRupiah($item->hitungSubtotal())
            );
        }
        $konten .= "------------------------------------------------------------------------------\n";
        $konten .= $this->formatRingkasanPembayaran();
        $konten .= "==============================================================================\n";
        $konten .= "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n";
        $konten .= "                      Terima Kasih Atas Kunjungan Anda!\n";

        $hasil = @file_put_contents($namaBerkas, $konten);
        if ($hasil === false) {
            echo "[PERINGATAN] Gagal menulis nota ke berkas '{$namaBerkas}'.\n";
            return;
        }
        echo "[INFO] Nota resmi berhasil diekspor ke '{$namaBerkas}'\n";
    }
}

// ============================================================================
// CLASS 4: KASIR (CONTROLLER SESI POS & PURE OOP ORCHESTRATION)
// ============================================================================
// Fitur Baru (Aturan 21): Class Kasir bertindak sebagai Controller (pola MVC)
// yang membungkus state shift ($etalase, $totalPelangganTerlayani,
// $totalOmsetShift, $scanner) serta memisahkan Public API vs Private Helpers.

class Kasir
{
    private string $prefixTransaksi;
    /** @var Barang[] */
    private array $etalase;
    private int $totalPelangganTerlayani;
    private int $totalOmsetShift;
    /** @var resource */
    private $scanner;
    private bool $inputEof;

    public function __construct(string $prefixTransaksi)
    {
        $this->prefixTransaksi = $prefixTransaksi;
        $this->etalase = [];
        $this->totalPelangganTerlayani = 0;
        $this->totalOmsetShift = 0;
        $this->scanner = STDIN;
        $this->inputEof = false;
        $this->inisialisasiKatalog();
    }

    // Accessor Methods (Getters)
    public function getPrefixTransaksi(): string { return $this->prefixTransaksi; }

    /** @return Barang[] */
    public function getEtalase(): array { return $this->etalase; }
    public function getTotalPelangganTerlayani(): int { return $this->totalPelangganTerlayani; }
    public function getTotalOmsetShift(): int { return $this->totalOmsetShift; }

    // Private Helper Methods (-) — terenkapsulasi di dalam Class Kasir
    private function inisialisasiKatalog(): void
    {
        $this->etalase = [
            new Barang("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20),
            new Barang("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35),
            new Barang("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30),
            new Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25),
        ];
    }

    private function buatNomorTransaksi(int $urutan): string
    {
        return sprintf("%s%03d", $this->prefixTransaksi, $urutan);
    }

    // Pembaca bilangan bulat aman via fgets($this->scanner) + filter_var(FILTER_VALIDATE_INT)
    private function bacaBilanganBulat(): ?int
    {
        $baris = fgets($this->scanner);
        if ($baris === false) {
            $this->inputEof = true;
            return null;
        }
        $this->inputEof = false;
        $hasil = filter_var(trim($baris), FILTER_VALIDATE_INT);
        return ($hasil === false) ? null : $hasil;
    }

    private function konfirmasiLanjutSesi(): bool
    {
        echo "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
        $pilihan = $this->bacaBilanganBulat();
        return $pilihan === 1;
    }

    private function formatRupiah(int $nominal): string
    {
        return number_format((float) $nominal, 0, ',', '.');
    }

    private function cetakGarisPemisah(string $karakter, int $panjang): void
    {
        echo str_repeat($karakter, $panjang) . "\n";
    }

    // Public Service Methods (+)
    public function tampilkanHeaderProgram(): void
    {
        $this->cetakGarisPemisah('=', 80);
        echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)\n";
        echo "       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)\n";
        echo "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        $this->cetakGarisPemisah('=', 80);
        echo "Identitas Pengembang : " . NAMA_PENGEMBANG . "\n";
        $this->cetakGarisPemisah('-', 80);
        echo "Identitas Mahasiswa  :\n";
        echo "Nama          : " . NAMA_MAHASISWA . "\n";
        echo "NPM           : " . NPM_MAHASISWA . "\n";
        echo "Kelas         : " . KELAS_MAHASISWA . "\n";
        echo "Versi Program : " . VERSI_PROGRAM . "\n";
        $this->cetakGarisPemisah('-', 80);
    }

    public function tampilkanFooterProgram(): void
    {
        $this->cetakGarisPemisah('=', 80);
        echo "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
        echo "         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.\n";
        echo "Pengembang : " . NAMA_PENGEMBANG . "\n";
        echo "Mahasiswa  : " . NAMA_MAHASISWA . " | NPM: " . NPM_MAHASISWA
           . " | Kelas: " . KELAS_MAHASISWA . "\n";
        echo "Versi Program : " . VERSI_PROGRAM . "\n";
        $this->cetakGarisPemisah('=', 80);
    }

    public function tampilkanTabelEtalase(): void
    {
        echo "\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):\n";
        $this->cetakGarisPemisah('-', 101);
        echo "| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |\n";
        $this->cetakGarisPemisah('-', 101);
        foreach ($this->etalase as $i => $barang) {
            $barang->tampilkanBaris($i + 1);
        }
        $this->cetakGarisPemisah('-', 101);
    }

    public function prosesSatuPelanggan(int $noUrutTransaksi): int
    {
        echo "\n>>> MEMULAI TRANSAKSI KONSUMEN #{$noUrutTransaksi} <<<\n";
        $trx = new Transaksi($this->buatNomorTransaksi($noUrutTransaksi));

        // Loop entri produk ke keranjang belanja milik objek Transaksi
        while (true) {
            $this->tampilkanTabelEtalase();
            echo "Pilih Nomor Barang (1-" . count($this->etalase) . ") atau 0 untuk Selesai: ";

            $pilihan = $this->bacaBilanganBulat();
            if ($pilihan === null) {
                if ($this->inputEof) {
                    return 0;
                }
                echo "[GALAT] Nomor produk tidak valid! Masukkan angka bulat.\n";
                continue;
            }

            if ($pilihan === 0) {
                if ($trx->isKeranjangKosong()) {
                    echo "[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.\n";
                    continue;
                }
                break;
            }

            if ($pilihan < 1 || $pilihan > count($this->etalase)) {
                echo "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan " . count($this->etalase) . ".\n";
                continue;
            }

            $target = $this->etalase[$pilihan - 1];
            echo "Masukkan Kuantitas Beli untuk [" . $target->getNama() . "]: ";

            $qty = $this->bacaBilanganBulat();
            if ($qty === null || $qty <= 0) {
                if ($qty === null && $this->inputEof) {
                    return 0;
                }
                echo "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }

            if (!$trx->tambahItem($target, $qty)) {
                echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama()
                   . "] adalah " . $target->getStok() . ".\n";
                continue;
            }

            echo "[OK] {$qty} unit [" . $target->getNama() . "] berhasil dimasukkan ke keranjang belanja.\n";
        }

        $trx->cetakRingkasanKeranjang();

        // Loop guarding pembayaran tunai hingga nominal uang cukup
        while (true) {
            echo "\nMasukkan Uang Tunai Pembayaran (Rp): ";
            $bayar = $this->bacaBilanganBulat();
            if ($bayar === null) {
                if ($this->inputEof) {
                    return 0;
                }
                echo "[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.\n";
                continue;
            }

            if ($bayar < 0) {
                echo "[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.\n";
                continue;
            }

            $trx->setUangBayar($bayar);
            if ($trx->isPembayaranCukup()) {
                break;
            }

            $kekurangan = $trx->hitungTotalTagihan() - $trx->getUangBayar();
            echo "[PERINGATAN] Uang kurang sebesar Rp " . $this->formatRupiah($kekurangan)
               . "! Silakan bayar pas atau lebih.\n";
        }

        // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
        $trx->prosesPelunasan();
        $trx->cetakStruk();
        $trx->eksporNotaBerkas("struk_" . $trx->getNoTransaksi() . ".txt");

        return $trx->hitungTotalTagihan();
    }

    public function tampilkanRekapitulasiShift(): void
    {
        echo "\n";
        $this->cetakGarisPemisah('=', 80);
        echo "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n";
        $this->cetakGarisPemisah('=', 80);
        echo "Total Pelanggan Terlayani : {$this->totalPelangganTerlayani} Orang\n";
        echo "Total Omset Penjualan     : Rp " . $this->formatRupiah($this->totalOmsetShift) . "\n";
        echo "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
        $this->cetakGarisPemisah('-', 91);
        echo "| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |\n";
        $this->cetakGarisPemisah('-', 91);
        foreach ($this->etalase as $i => $b) {
            printf(
                "| %2d | %-6s | %-40s | %-18s | %9d |\n",
                $i + 1,
                $b->getKode(),
                $b->getNama(),
                $b->getKategori(),
                $b->getStok()
            );
        }
        $this->cetakGarisPemisah('-', 91);
    }

    public function jalankanShift(): void
    {
        $this->tampilkanHeaderProgram();
        do {
            $this->totalPelangganTerlayani++;
            $this->totalOmsetShift += $this->prosesSatuPelanggan($this->totalPelangganTerlayani);
        } while ($this->konfirmasiLanjutSesi());
        $this->tampilkanRekapitulasiShift();
        $this->tampilkanFooterProgram();
    }
}

// ============================================================================
// FUNGSI UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
// ============================================================================
function main(): void
{
    $mesinKasir = new Kasir("TRX261130-");
    $mesinKasir->jalankanShift();
}

main();

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> new Kasir("TRX261130-") [__construct memanggil inisialisasiKatalog()]
 *           -> $mesinKasir->jalankanShift()
 *              -> tampilkanHeaderProgram()
 *              -> Loop Sesi Kasir (do-while):
 *                 a. $this->totalPelangganTerlayani++
 *                 b. prosesSatuPelanggan($noUrut) -> buat Transaksi("TRX261130-00N")
 *                 c. Loop Keranjang: tampilkanTabelEtalase() -> validasi input & stok
 *                    -> $trx->tambahItem($target, $qty)
 *                 d. $trx->cetakRingkasanKeranjang() & validasi pembayaran tunai
 *                 e. $trx->prosesPelunasan() [memotong stok objek Barang asli]
 *                 f. $trx->cetakStruk() & $trx->eksporNotaBerkas("struk_TRX...txt")
 *                 g. $this->konfirmasiLanjutSesi()
 *              -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *              -> tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis, Komparasi C++, & Deep-Dive Fitur Baru (PHP 8.4):
 *    - Enkapsulasi Controller ('Class Kasir') vs Fungsi Prosedural Bebas:
 *      * Pada 3a20, fungsi seperti 'inisialisasiKatalog()' dan
 *        'layaniTransaksiPelanggan()' berdiri di luar class. Pada 3a30, seluruh
 *        orkestrasi digabungkan ke 'Class Kasir' dengan pemisahan 'public' (+)
 *        vs 'private' (-), sehingga 'main()' cukup 5 baris saja.
 *    - Enkapsulasi Stream Input ('$this->scanner = STDIN'):
 *      * Di PHP, 'STDIN' adalah resource stream konstan. Menyimpannya sebagai
 *        properti privat '$this->scanner' di dalam 'Kasir' menjaga pemisahan
 *        tanggung jawab I/O sekaligus memudahkan unit test / mocking stream kelak.
 *    - Strict Typing & Validasi Angka Tanpa Efek Samping:
 *      * 'declare(strict_types=1);' menjaga tipe parameter & return value ketat
 *        seperti static typing di C++, sementara 'filter_var(..., FILTER_VALIDATE_INT)'
 *        mencegah input teks "abc" berubah diam-diam menjadi 0 saat di-cast.
 *    - Ekspor Nota dengan LF ('\n') Konsisten:
 *      * Penggabungan string dengan "\n" dan 'file_put_contents()' menjamin
 *        berkas nota ber-EOL LF serta UTF-8 yang identik lintas OS.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memanggil method internal seperti '$this->formatRupiah()' tanpa '$this->':
 *      PHP akan mencari fungsi global bernama 'formatRupiah()' yang sudah tidak
 *      ada lagi pada Pure OOP 3a30 sehingga memicu Fatal Error.
 *    - Lupa memeriksa '=== null' atau '=== false' pada input '0':
 *      di PHP, angka '0' bersifat falsy; memakai '!$pilihan' akan salah mengira
 *      pilihan menu '0' (selesai/tutup) sebagai error!
 *    - Membiarkan fungsi bebas di luar class pada berkas 3a30: melanggar aturan
 *      Pure OOP Orchestration dan batas main() <= 15 baris.
 *    - Menjadikan 'inisialisasiKatalog()' atau 'bacaBilanganBulat()' sebagai
 *      'public': membocorkan detail internal Controller keluar class.
 * ============================================================================
 */
