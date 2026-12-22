<?php
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b10.php
 * Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)
 * ============================================================================
 */

declare(strict_types=1);

class Barang
{
    private string $kode;
    private string $nama;
    private string $kategori;
    private int $harga;
    private int $stok;

    public static function formatRupiah(int $nominal): string
    {
        if ($nominal === 0) return "0";
        $negatif = $nominal < 0;
        $teks = (string)abs($nominal);
        $hasil = "";
        $hitung = 0;
        for ($i = strlen($teks) - 1; $i >= 0; $i--) {
            $hasil = $teks[$i] . $hasil;
            $hitung++;
            if ($hitung % 3 === 0 && $i > 0) $hasil = "." . $hasil;
        }
        return $negatif ? "-" . $hasil : $hasil;
    }

    public function __construct(string $kode, string $nama, string $kategori, int $harga, int $stok)
    {
        $this->kode = $kode;
        $this->nama = $nama;
        $this->kategori = $kategori;
        $this->harga = max(0, $harga);
        $this->stok = max(0, $stok);
    }

    public function getKode(): string { return $this->kode; }
    public function getNama(): string { return $this->nama; }
    public function getKategori(): string { return $this->kategori; }
    public function getHarga(): int { return $this->harga; }
    public function getStok(): int { return $this->stok; }
    public function setStok(int $stokBaru): void { if ($stokBaru >= 0) $this->stok = $stokBaru; }
    public function isStokCukup(int $kuantitas): bool { return $kuantitas > 0 && $kuantitas <= $this->stok; }
    public function kurangiStok(int $kuantitas): void { if ($this->isStokCukup($kuantitas)) $this->stok -= $kuantitas; }
    public function getJenisSubclass(): string { return "Barang"; }

    public function tampilkanBaris(int $noUrut): void
    {
        printf(
            "| %2d | %-6s | %-40s | %-18s | %-17s | Rp %9s | %4d |\n",
            $noUrut, $this->kode, $this->nama, $this->kategori,
            $this->getJenisSubclass(), self::formatRupiah($this->harga), $this->stok
        );
    }

    public function tampilkanDetail(): void
    {
        echo "Kode            : {$this->kode}\n";
        echo "Nama            : {$this->nama}\n";
        echo "Kategori        : {$this->kategori}\n";
        echo "Harga           : Rp " . self::formatRupiah($this->harga) . " (Stok: {$this->stok})\n";
    }
}

class BarangKonsumsi extends Barang
{
    private string $tanggalKadaluarsa;

    public function __construct(string $kode, string $nama, string $kategori, int $harga, int $stok, string $tanggalKadaluarsa)
    {
        parent::__construct($kode, $nama, $kategori, $harga, $stok);
        $this->tanggalKadaluarsa = $tanggalKadaluarsa;
    }

    public function getTanggalKadaluarsa(): string { return $this->tanggalKadaluarsa; }

    public function isMendekatiKadaluarsa(int $sisaHariAmbang): bool
    {
        $tglExp = DateTimeImmutable::createFromFormat("!d-m-Y", $this->tanggalKadaluarsa);
        $err = DateTimeImmutable::getLastErrors();
        if ($tglExp === false || ($err !== false && ($err['warning_count'] > 0 || $err['error_count'] > 0))) {
            return false;
        }
        $hariIni = new DateTimeImmutable("today");
        $sisaHari = (int)$hariIni->diff($tglExp)->format("%r%a");
        return $sisaHari <= $sisaHariAmbang;
    }

    public function getJenisSubclass(): string { return "BarangKonsumsi"; }

    public function tampilkanDetail(): void
    {
        parent::tampilkanDetail();
        echo "Tgl. Kadaluarsa : {$this->tanggalKadaluarsa}\n";
        if ($this->isMendekatiKadaluarsa(30)) {
            echo "[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!\n";
        }
    }
}

class BarangRumahTangga extends Barang
{
    private const KONDISI_VALID = ["BAIK", "RUSAK_RINGAN", "RUSAK_BERAT"];
    private string $kondisiKemasan;

    public function __construct(string $kode, string $nama, string $kategori, int $harga, int $stok, string $kondisiKemasan)
    {
        parent::__construct($kode, $nama, $kategori, $harga, $stok);
        $this->kondisiKemasan = in_array($kondisiKemasan, self::KONDISI_VALID, true) ? $kondisiKemasan : "BAIK";
    }

    public function getKondisiKemasan(): string { return $this->kondisiKemasan; }

    public function setKondisiKemasan(string $kondisi): void
    {
        if (in_array($kondisi, self::KONDISI_VALID, true)) {
            $this->kondisiKemasan = $kondisi;
        }
    }

    public function getJenisSubclass(): string { return "BarangRumahTangga"; }

    public function tampilkanDetail(): void
    {
        parent::tampilkanDetail();
        echo "Kondisi Kemasan : {$this->kondisiKemasan}\n";
    }
}

class ItemBelanja
{
    private Barang $barang;
    private int $kuantitas;

    public function __construct(Barang $barang, int $kuantitas)
    {
        $this->barang = $barang;
        $this->kuantitas = max(0, $kuantitas);
    }

    public function getBarang(): Barang { return $this->barang; }
    public function getKuantitas(): int { return $this->kuantitas; }
    public function hitungSubtotal(): int { return $this->barang->getHarga() * $this->kuantitas; }

    public function tampilkanBarisItem(int $noUrut): void
    {
        printf(
            "%d. %-40s x %3d @ Rp %7s = Rp %9s\n",
            $noUrut, $this->barang->getNama(), $this->kuantitas,
            Barang::formatRupiah($this->barang->getHarga()),
            Barang::formatRupiah($this->hitungSubtotal())
        );
    }
}

class Transaksi
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM = "Versi 3b10";
    private const NAMA_MAHASISWA = "Budi Santoso";
    private const NPM_MAHASISWA = "22081010099";
    private const KELAS_MAHASISWA = "IF-26-PBO";

    private string $noTransaksi;
    /** @var ItemBelanja[] */
    private array $daftarItem = [];
    private int $uangBayar = 0;

    public function __construct(string $noTransaksi) { $this->noTransaksi = $noTransaksi; }
    public function getNoTransaksi(): string { return $this->noTransaksi; }
    public function getUangBayar(): int { return $this->uangBayar; }
    public function setUangBayar(int $nominal): void { $this->uangBayar = max(0, $nominal); }
    public function isKeranjangKosong(): bool { return count($this->daftarItem) === 0; }

    public function tambahItem(Barang $barang, int $kuantitas): bool
    {
        if ($kuantitas <= 0) return false;
        $totalQty = $kuantitas;
        foreach ($this->daftarItem as $item) {
            if ($item->getBarang() === $barang) $totalQty += $item->getKuantitas();
        }
        if (!$barang->isStokCukup($totalQty)) return false;
        $this->daftarItem[] = new ItemBelanja($barang, $kuantitas);
        return true;
    }

    public function hitungTotalTagihan(): int
    {
        $total = 0;
        foreach ($this->daftarItem as $item) $total += $item->hitungSubtotal();
        return $total;
    }

    public function isPembayaranCukup(): bool { return !$this->isKeranjangKosong() && $this->uangBayar >= $this->hitungTotalTagihan(); }
    public function hitungKembalian(): int
    {
        $total = $this->hitungTotalTagihan();
        return $this->uangBayar >= $total ? $this->uangBayar - $total : 0;
    }

    public function prosesPelunasan(): void
    {
        if (!$this->isPembayaranCukup()) return;
        foreach ($this->daftarItem as $item) $item->getBarang()->kurangiStok($item->getKuantitas());
    }

    public function cetakRingkasanKeranjang(): void
    {
        echo "\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):\n" . str_repeat("-", 78) . "\n";
        foreach ($this->daftarItem as $i => $item) $item->tampilkanBarisItem($i + 1);
        echo str_repeat("-", 78) . "\n";
        echo "TOTAL TAGIHAN BELANJA : Rp " . Barang::formatRupiah($this->hitungTotalTagihan()) . "\n";
    }

    public function cetakStruk(): void
    {
        echo "\n" . str_repeat("=", 78) . "\n";
        echo "                    STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
        echo str_repeat("=", 78) . "\n";
        echo "No. Transaksi         : {$this->noTransaksi}\n";
        echo "Waktu Transaksi       : 30/11/2026 14:00 WIB\n";
        echo str_repeat("-", 78) . "\n";
        foreach ($this->daftarItem as $i => $item) $item->tampilkanBarisItem($i + 1);
        echo str_repeat("-", 78) . "\n";
        echo "Total Tagihan         : Rp " . Barang::formatRupiah($this->hitungTotalTagihan()) . "\n";
        echo "Uang Dibayar          : Rp " . Barang::formatRupiah($this->uangBayar) . "\n";
        echo "Uang Kembalian        : Rp " . Barang::formatRupiah($this->hitungKembalian()) . "\n";
        echo str_repeat("=", 78) . "\n";
    }

    public function eksporNotaBerkas(string $namaBerkas): void
    {
        $out = str_repeat("=", 78) . "\n"
            . "                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n"
            . "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n"
            . str_repeat("=", 78) . "\n"
            . "No. Transaksi         : {$this->noTransaksi}\n"
            . "Waktu Transaksi       : 30/11/2026 14:00 WIB\n"
            . "Kasir / Engine        : PBO " . self::VERSI_PROGRAM . " (Pewarisan: BarangKonsumsi & BarangRumahTangga)\n"
            . "Identitas             : " . self::NAMA_PENGEMBANG . " | " . self::NAMA_MAHASISWA . " (" . self::NPM_MAHASISWA . " / " . self::KELAS_MAHASISWA . ")\n"
            . str_repeat("-", 78) . "\n"
            . sprintf("%-40s| %3s | %-12s | %-13s\n", "Nama Barang", "Qty", "Harga", "Subtotal")
            . str_repeat("-", 78) . "\n";
        foreach ($this->daftarItem as $item) {
            $b = $item->getBarang();
            $out .= sprintf(
                "%-40s| %3d | Rp %9s | Rp %10s\n",
                $b->getNama(), $item->getKuantitas(),
                Barang::formatRupiah($b->getHarga()), Barang::formatRupiah($item->hitungSubtotal())
            );
        }
        $out .= str_repeat("-", 78) . "\n"
            . "Total Tagihan         : Rp " . Barang::formatRupiah($this->hitungTotalTagihan()) . "\n"
            . "Uang Dibayar          : Rp " . Barang::formatRupiah($this->uangBayar) . "\n"
            . "Uang Kembalian        : Rp " . Barang::formatRupiah($this->hitungKembalian()) . "\n"
            . str_repeat("=", 78) . "\n"
            . "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n"
            . "                      Terima Kasih Atas Kunjungan Anda!\n";
        if (@file_put_contents($namaBerkas, $out) !== false) {
            echo "[INFO] Nota resmi berhasil diekspor ke '{$namaBerkas}'\n";
        } else {
            echo "[PERINGATAN] Gagal menulis nota ke berkas '{$namaBerkas}'.\n";
        }
    }
}

class Kasir
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM = "Versi 3b10";
    private const NAMA_MAHASISWA = "Budi Santoso";
    private const NPM_MAHASISWA = "22081010099";
    private const KELAS_MAHASISWA = "IF-26-PBO";

    private string $prefixTransaksi;
    /** @var Barang[] */
    private array $etalase = [];
    private int $totalPelanggan = 0;
    private int $totalOmset = 0;

    public function __construct(string $prefixTransaksi)
    {
        $this->prefixTransaksi = $prefixTransaksi;
        $this->inisialisasiKatalog();
    }

    private function inisialisasiKatalog(): void
    {
        $this->etalase = [
            new BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "BAIK"),
            new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "15-06-2027"),
            new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"),
            new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "05-12-2026"),
        ];
    }

    private function bacaBilanganBulat(string $prompt): ?int
    {
        while (true) {
            echo $prompt;
            $line = fgets(STDIN);
            if ($line === false) return null;
            $trimmed = trim($line);
            if (preg_match('/^-?\d+$/', $trimmed)) return (int)$trimmed;
            echo "[GALAT] Input harus berupa bilangan bulat!\n";
        }
    }

    public function tampilkanHeaderProgram(): void
    {
        echo str_repeat("=", 80) . "\n";
        echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)\n";
        echo "        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)\n";
        echo "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        echo str_repeat("=", 80) . "\n";
        echo "Identitas Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        echo str_repeat("-", 80) . "\n";
        echo "Identitas Mahasiswa  :\n";
        echo "Nama          : " . self::NAMA_MAHASISWA . "\n";
        echo "NPM           : " . self::NPM_MAHASISWA . "\n";
        echo "Kelas         : " . self::KELAS_MAHASISWA . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        echo str_repeat("-", 80) . "\n";
    }

    public function tampilkanFooterProgram(): void
    {
        echo str_repeat("=", 80) . "\n";
        echo "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
        echo "         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.\n";
        echo "Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        echo "Mahasiswa  : " . self::NAMA_MAHASISWA . " | NPM: " . self::NPM_MAHASISWA . " | Kelas: " . self::KELAS_MAHASISWA . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        echo str_repeat("=", 80) . "\n";
    }

    public function tampilkanDetailKatalog(): void
    {
        echo "\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override tampilkanDetail):\n" . str_repeat("-", 80) . "\n";
        foreach ($this->etalase as $b) {
            $b->tampilkanDetail();
            echo str_repeat("-", 80) . "\n";
        }
    }

    public function tampilkanTabelEtalase(): void
    {
        echo "\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):\n" . str_repeat("-", 114) . "\n";
        echo "| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |\n";
        echo str_repeat("-", 114) . "\n";
        foreach ($this->etalase as $i => $b) $b->tampilkanBaris($i + 1);
        echo str_repeat("-", 114) . "\n";
    }

    public function prosesSatuPelanggan(int $noUrut): int
    {
        echo "\n>>> MEMULAI TRANSAKSI KONSUMEN #{$noUrut} <<<\n";
        $trx = new Transaksi(sprintf("%s%03d", $this->prefixTransaksi, $noUrut));

        while (true) {
            $this->tampilkanTabelEtalase();
            $pilihan = $this->bacaBilanganBulat("Pilih Nomor Barang (1-" . count($this->etalase) . ") atau 0 untuk Selesai: ");
            if ($pilihan === null) return 0;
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
            $qty = $this->bacaBilanganBulat("Masukkan Kuantitas Beli untuk [{$target->getNama()}]: ");
            if ($qty === null) return 0;
            if ($qty <= 0) {
                echo "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }
            if (!$trx->tambahItem($target, $qty)) {
                echo "[GALAT] Stok tidak mencukupi! Sisa stok [{$target->getNama()}] adalah {$target->getStok()}.\n";
                continue;
            }
            echo "[OK] {$qty} unit [{$target->getNama()}] berhasil dimasukkan ke keranjang belanja.\n";
        }

        $trx->cetakRingkasanKeranjang();
        while (true) {
            $bayar = $this->bacaBilanganBulat("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            if ($bayar === null) return 0;
            if ($bayar < 0) {
                echo "[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.\n";
                continue;
            }
            $trx->setUangBayar($bayar);
            if ($trx->isPembayaranCukup()) break;
            $kekurangan = $trx->hitungTotalTagihan() - $trx->getUangBayar();
            echo "[PERINGATAN] Uang kurang sebesar Rp " . Barang::formatRupiah($kekurangan) . "! Silakan bayar pas atau lebih.\n";
        }

        $trx->prosesPelunasan();
        $trx->cetakStruk();
        $trx->eksporNotaBerkas("struk_" . $trx->getNoTransaksi() . ".txt");
        return $trx->hitungTotalTagihan();
    }

    public function tampilkanRekapitulasiShift(): void
    {
        echo "\n" . str_repeat("=", 80) . "\n";
        echo "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n";
        echo str_repeat("=", 80) . "\n";
        echo "Total Pelanggan Terlayani : {$this->totalPelanggan} Orang\n";
        echo "Total Omset Penjualan     : Rp " . Barang::formatRupiah($this->totalOmset) . "\n";
        echo "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n" . str_repeat("-", 91) . "\n";
        echo "| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |\n";
        echo str_repeat("-", 91) . "\n";
        foreach ($this->etalase as $i => $b) {
            printf("| %2d | %-6s | %-40s | %-18s | %9d |\n",
                $i + 1, $b->getKode(), $b->getNama(), $b->getKategori(), $b->getStok());
        }
        echo str_repeat("-", 91) . "\n";
    }

    public function jalankanShift(): void
    {
        $this->tampilkanHeaderProgram();
        $this->tampilkanDetailKatalog();
        while (true) {
            $this->totalPelanggan++;
            $this->totalOmset += $this->prosesSatuPelanggan($this->totalPelanggan);
            $lanjut = $this->bacaBilanganBulat("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
            if ($lanjut !== 1) break;
        }
        $this->tampilkanRekapitulasiShift();
        $this->tampilkanFooterProgram();
    }
}

$kasir = new Kasir("TRX261130-");
$kasir->jalankanShift();
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main -> Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *         -> tampilkanDetailKatalog() [uji @Override tampilkanDetail()]
 *         -> Loop Shift -> prosesSatuPelanggan() -> rekapitulasi & footer.
 *
 * 2. Catatan Teknis Pewarisan (Inheritance):
 *    - Subclass mewarisi seluruh method publik & perilaku superclass 'Barang'.
 *    - Konstruktor subclass wajib memanggil konstruktor induk (super / base)
 *      lebih dulu agar atribut privat induk terinisialisasi sempurna.
 *    - Upcasting: koleksi bertipe 'Barang' dapat menyimpan 'BarangKonsumsi' dan
 *      'BarangRumahTangga' tanpa perlu mengubah 'ItemBelanja' atau 'Transaksi'.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh perintah lain sebelum pemanggilan konstruktor induk (super/base).
 *    - Mengakses langsung atribut 'private' milik superclass dari subclass
 *      (seharusnya lewat getter seperti getHarga() atau getNama()).
 * ============================================================================
 */
