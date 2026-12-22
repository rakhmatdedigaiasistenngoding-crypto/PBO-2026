<?php
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c20 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c20.php
 * Versi Program : Versi 3c20 (Polimorfisme Dinamis: Method Overriding & Dynamic Dispatch)
 *
 * Deskripsi & Evolusi dari Versi 3c10 ke Versi 3c20:
 * Pada Versi 3c20 ini, fokus berpindah dari simulasi Overloading (statis) ke
 * Polimorfisme Dinamis (Method Overriding & Dynamic Method Dispatch saat runtime):
 * 1. Kontrak Polimorfik pada Superclass `Barang`:
 *    - `isLayakJual()`     : aturan dasar (stok > 0).
 *    - `hitungHargaJual()` : aturan dasar (mengembalikan harga normal).
 * 2. Override pada `BarangKonsumsi` (referensi tanggal shift: 01-12-2026):
 *    - Jika sudah lewat kedaluwarsa (`sisaHari < 0`), `isLayakJual()` = false.
 *    - Jika mendekati kedaluwarsa (`0 <= sisaHari <= 14`), `hitungHargaJual()`
 *      memberi diskon obral cepat 20% (`intdiv($this->harga * 80, 100)`).
 * 3. Override pada `BarangRumahTangga`:
 *    - Jika kemasan `RUSAK_BERAT`, `isLayakJual()` = false.
 *    - Jika kemasan `RUSAK_RINGAN`, `hitungHargaJual()` memberi diskon 15%
 *      (`intdiv($this->harga * 85, 100)`).
 * 4. Pemanggilan Polimorfik tanpa `instanceof`:
 *    - `ItemBelanja::hitungSubtotal()` memanggil `$this->barang->hitungHargaJual()`.
 *    - `Transaksi::tambahItem()` memanggil `$target->isLayakJual()`.
 * 5. Katalog Master Dosen (4 Produk Uji Skenario Lengkap):
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg      (BarangKonsumsi, LAYAK, Rp 68.000)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg     (BarangKonsumsi, DISKON 20%, Rp 22.400)
 *    - BRG16 : Sampo Rambut Anti Ketombe 160 ml   (BarangRumahTangga, DISKON 15%, Rp 20.400)
 *    - BRG09 : Air Mineral Galon 19 L             (BarangKonsumsi, TIDAK LAYAK / Expired)
 *
 * Komparasi Singkat dengan C++ / Java:
 * - Di PHP 8+, semua method non-`final` bersifat virtual secara default (mirip Java)
 *   sehingga pemanggilan lewat tipe `Barang` otomatis melakukan dynamic dispatch
 *   ke implementasi subclass-nya, dan pemanggilan superclass memakai `parent::`.
 * - PHP 8.3 memperkenalkan atribut `#[\Override]`, namun method overriding murni
 *   tanpa atribut tetap berlaku lintas seluruh versi PHP 8.x.
 *
 * Standar Penamaan Internasional (PHP-FIG PSR-1 / PSR-12):
 * - Class : PascalCase (`BarangKonsumsi`, `BarangRumahTangga`, `ItemBelanja`)
 * - Method/Properti : camelCase (`isLayakJual`, `hitungHargaJual`, `getLabelStatusJual`)
 * - Konstanta Class : UPPER_SNAKE_CASE (`RUPIAH_PER_POIN`, `TANGGAL_REFERENSI`)
 * ============================================================================
 */

declare(strict_types=1);

// ============================================================================
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA (DYNAMIC DISPATCH)
// ============================================================================

class Barang
{
    protected string $kode;
    protected string $nama;
    protected string $kategori;
    protected int $harga;
    protected int $stok;

    public static function formatRupiah(int $nominal): string
    {
        if ($nominal === 0) {
            return "0";
        }
        $negatif = $nominal < 0;
        $teksAngka = (string)($negatif ? -$nominal : $nominal);
        $hasilTerbalik = "";
        $penghitungDigit = 0;

        for ($i = strlen($teksAngka) - 1; $i >= 0; $i--) {
            $hasilTerbalik .= $teksAngka[$i];
            $penghitungDigit++;
            if ($penghitungDigit % 3 === 0 && $i > 0) {
                $hasilTerbalik .= ".";
            }
        }
        $hasil = strrev($hasilTerbalik);
        return $negatif ? ("-" . $hasil) : $hasil;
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

    // KONTRAK POLIMORFIK #1: Apakah produk ini boleh dijual? (akan di-override subclass)
    public function isLayakJual(): bool
    {
        return $this->stok > 0;
    }

    // KONTRAK POLIMORFIK #2: Berapa harga jual aktual produk ini? (akan di-override subclass)
    public function hitungHargaJual(): int
    {
        return $this->harga;
    }

    // KONTRAK POLIMORFIK #3: Label status penjualan pada tabel etalase
    public function getLabelStatusJual(): string
    {
        return $this->isLayakJual() ? "LAYAK" : "TIDAK LAYAK";
    }

    public function getJenisSubclass(): string { return "Barang"; }

    public function tampilkanBaris(int $noUrut): void
    {
        printf(
            "| %2d | %-6s | %-44s | %-17s | Rp %9s | %4d | %-11s |\n",
            $noUrut,
            $this->kode,
            $this->nama,
            $this->getJenisSubclass(),
            self::formatRupiah($this->hitungHargaJual()),
            $this->stok,
            $this->getLabelStatusJual()
        );
    }

    public function tampilkanDetail(): void
    {
        echo "Kode            : {$this->kode}\n";
        echo "Nama            : {$this->nama}\n";
        echo "Kategori        : {$this->kategori}\n";
        echo "Harga Normal    : Rp " . self::formatRupiah($this->harga)
            . " | Harga Jual: Rp " . self::formatRupiah($this->hitungHargaJual())
            . " | Stok: {$this->stok}\n";
    }
}

class BarangKonsumsi extends Barang
{
    // Tanggal referensi deterministik sesuai tanggal shift agar paritas 9 bahasa identik
    public const TANGGAL_REFERENSI = "2026-12-01";

    private string $tanggalKadaluarsa;

    public function __construct(
        string $kode,
        string $nama,
        string $kategori,
        int $harga,
        int $stok,
        string $tanggalKadaluarsa
    ) {
        parent::__construct($kode, $nama, $kategori, $harga, $stok);
        $this->tanggalKadaluarsa = $tanggalKadaluarsa;
    }

    public function getTanggalKadaluarsa(): string { return $this->tanggalKadaluarsa; }

    public function hitungSisaHari(): int
    {
        $tz = new DateTimeZone("UTC");
        $tglExp = DateTimeImmutable::createFromFormat("!d-m-Y", $this->tanggalKadaluarsa, $tz);
        if ($tglExp === false) {
            return PHP_INT_MAX;
        }
        $errors = DateTimeImmutable::getLastErrors();
        if (is_array($errors) && ($errors["warning_count"] > 0 || $errors["error_count"] > 0)) {
            return PHP_INT_MAX;
        }
        $referensi = new DateTimeImmutable(self::TANGGAL_REFERENSI, $tz);
        return (int)$referensi->diff($tglExp)->format("%r%a");
    }

    public function isMendekatiKadaluarsa(int $sisaHariAmbang): bool
    {
        $sisa = $this->hitungSisaHari();
        return $sisa >= 0 && $sisa <= $sisaHariAmbang;
    }

    // Override POLIMORFIK: Tidak layak jual jika stok habis ATAU sudah lewat kadaluarsa (< 0 hari)
    public function isLayakJual(): bool
    {
        return parent::isLayakJual() && $this->hitungSisaHari() >= 0;
    }

    // Override POLIMORFIK: Diskon obral cepat 20% jika masih layak & sisa hari <= 14
    public function hitungHargaJual(): int
    {
        if ($this->isLayakJual() && $this->hitungSisaHari() <= 14) {
            return intdiv($this->harga * 80, 100);
        }
        return $this->harga;
    }

    public function getLabelStatusJual(): string
    {
        if (!$this->isLayakJual()) {
            return "TIDAK LAYAK";
        }
        if ($this->hitungSisaHari() <= 14) {
            return "DISKON 20%";
        }
        return "LAYAK";
    }

    public function getJenisSubclass(): string { return "BarangKonsumsi"; }

    public function tampilkanDetail(): void
    {
        echo "[Konsumsi] {$this->kode} - {$this->nama}\n";
        echo "Harga Normal    : Rp " . self::formatRupiah($this->harga)
            . " | Harga Jual: Rp " . self::formatRupiah($this->hitungHargaJual())
            . " | Stok: {$this->stok}\n";
        echo "Tgl. Kadaluarsa : {$this->tanggalKadaluarsa} | Status Jual: " . $this->getLabelStatusJual() . "\n";
        if (!$this->isLayakJual()) {
            echo "[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!\n";
        } elseif ($this->isMendekatiKadaluarsa(14)) {
            echo "[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!\n";
        }
    }
}

class BarangRumahTangga extends Barang
{
    private string $kondisiKemasan;

    private static function isKondisiValid(string $kondisi): bool
    {
        return in_array($kondisi, ["BAIK", "RUSAK_RINGAN", "RUSAK_BERAT"], true);
    }

    // Constructor Overload tetap dipertahankan dari 3c10
    public function __construct(
        string $kode,
        string $nama,
        string $kategori,
        int $harga,
        int $stok,
        string $kondisiKemasan = "BAIK"
    ) {
        parent::__construct($kode, $nama, $kategori, $harga, $stok);
        $this->kondisiKemasan = self::isKondisiValid($kondisiKemasan) ? $kondisiKemasan : "BAIK";
    }

    public function getKondisiKemasan(): string { return $this->kondisiKemasan; }

    public function setKondisiKemasan(string $kondisi): void
    {
        if (self::isKondisiValid($kondisi)) {
            $this->kondisiKemasan = $kondisi;
        }
    }

    // Override POLIMORFIK: Kemasan RUSAK_BERAT tidak layak dijual ke konsumen
    public function isLayakJual(): bool
    {
        return parent::isLayakJual() && $this->kondisiKemasan !== "RUSAK_BERAT";
    }

    // Override POLIMORFIK: Kemasan RUSAK_RINGAN mendapat potongan harga 15%
    public function hitungHargaJual(): int
    {
        if ($this->kondisiKemasan === "RUSAK_RINGAN") {
            return intdiv($this->harga * 85, 100);
        }
        return $this->harga;
    }

    public function getLabelStatusJual(): string
    {
        if (!$this->isLayakJual()) {
            return "TIDAK LAYAK";
        }
        if ($this->kondisiKemasan === "RUSAK_RINGAN") {
            return "DISKON 15%";
        }
        return "LAYAK";
    }

    public function getJenisSubclass(): string { return "BarangRumahTangga"; }

    public function tampilkanDetail(): void
    {
        echo "[Rumah Tangga] {$this->kode} - {$this->nama}\n";
        echo "Harga Normal    : Rp " . self::formatRupiah($this->harga)
            . " | Harga Jual: Rp " . self::formatRupiah($this->hitungHargaJual())
            . " | Stok: {$this->stok}\n";
        echo "Kondisi Kemasan : {$this->kondisiKemasan} | Status Jual: " . $this->getLabelStatusJual() . "\n";
        if ($this->kondisiKemasan === "RUSAK_RINGAN") {
            echo "[PROMO] Kemasan rusak ringan: otomatis diskon 15%!\n";
        } elseif ($this->kondisiKemasan === "RUSAK_BERAT") {
            echo "[DITOLAK] Kemasan rusak berat, dilarang dijual!\n";
        }
    }
}

// ============================================================================
// HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

class Pelanggan
{
    protected string $idPelanggan;
    protected string $namaPelanggan;

    public function __construct(string $idPelanggan, string $namaPelanggan)
    {
        $this->idPelanggan = $idPelanggan;
        $this->namaPelanggan = $namaPelanggan;
    }

    public function getIdPelanggan(): string { return $this->idPelanggan; }
    public function getNamaPelanggan(): string { return $this->namaPelanggan; }
    public function getJenisPelanggan(): string { return "Pelanggan"; }
    public function hitungPoinBaru(int $totalBelanja): int { return 0; }
    public function prosesPoinBelanja(int $totalBelanja): int { return 0; }

    public function getRingkasanStatus(): string
    {
        return "{$this->namaPelanggan} [" . $this->getJenisPelanggan() . "]";
    }

    public function tampilkanInfo(): void
    {
        echo "{$this->idPelanggan} | {$this->namaPelanggan} | Tipe: " . $this->getJenisPelanggan() . "\n";
    }
}

class PelangganReguler extends Pelanggan
{
    public function getJenisPelanggan(): string { return "Reguler"; }
    public function hitungPoinBaru(int $totalBelanja): int { return 0; }

    public function tampilkanInfo(): void
    {
        printf(
            "| %-8s | %-16s | %-10s | %-14s | %10s |\n",
            $this->idPelanggan,
            $this->namaPelanggan,
            "Reguler",
            "-",
            "0 poin"
        );
    }
}

class PelangganMember extends Pelanggan
{
    public const RUPIAH_PER_POIN = 100;
    public const MIN_REDEEM_POIN = 1000;

    private string $noMember;
    private int $poin;

    public function __construct(
        string $idPelanggan,
        string $namaPelanggan,
        string $noMember,
        int $poinAwal = 0
    ) {
        parent::__construct($idPelanggan, $namaPelanggan);
        $this->noMember = $noMember;
        $this->poin = max(0, $poinAwal);
    }

    public function getNoMember(): string { return $this->noMember; }
    public function getPoin(): int { return $this->poin; }
    public function getJenisPelanggan(): string { return "Member"; }

    public function hitungPoinBaru(int $totalBelanja): int
    {
        return intdiv(max(0, $totalBelanja), self::RUPIAH_PER_POIN);
    }

    public function prosesPoinBelanja(int $totalBelanja): int
    {
        $poinBaru = $this->hitungPoinBaru($totalBelanja);
        $this->poin += $poinBaru;
        return $poinBaru;
    }

    public function getRingkasanStatus(): string
    {
        return "{$this->namaPelanggan} [Member: {$this->noMember} | Saldo Poin: " . Barang::formatRupiah($this->poin) . " poin]";
    }

    public function tampilkanInfo(): void
    {
        printf(
            "| %-8s | %-16s | %-10s | %-14s | %5s poin |\n",
            $this->idPelanggan,
            $this->namaPelanggan,
            "Member",
            $this->noMember,
            Barang::formatRupiah($this->poin)
        );
    }
}

// ============================================================================
// ITEMBELANJA & TRANSAKSI (DYNAMIC DISPATCH TANPA INSTANCEOF)
// ============================================================================

class ItemBelanja
{
    private Barang $barang;
    private int $kuantitas;

    public function __construct(Barang $barang, int $kuantitas)
    {
        $this->barang = $barang;
        $this->kuantitas = max(1, $kuantitas);
    }

    public function getBarang(): Barang { return $this->barang; }
    public function getKuantitas(): int { return $this->kuantitas; }

    // Memanggil hitungHargaJual() secara polimorfik — otomatis terdiskon jika berlaku!
    public function hitungSubtotal(): int
    {
        return $this->barang->hitungHargaJual() * $this->kuantitas;
    }

    public function tampilkanBarisItem(int $noUrut): void
    {
        printf(
            "%d. %-42s x %3d @ Rp %7s = Rp %9s\n",
            $noUrut,
            $this->barang->getNama(),
            $this->kuantitas,
            Barang::formatRupiah($this->barang->hitungHargaJual()),
            Barang::formatRupiah($this->hitungSubtotal())
        );
    }
}

class Transaksi
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3c20";
    private const namaMahasiswa   = "Budi Santoso";
    private const npmMahasiswa    = "22081010099";
    private const kelasMahasiswa  = "IF-26-PBO";

    private string $noTransaksi;
    private Pelanggan $pelanggan;
    /** @var ItemBelanja[] */
    private array $daftarItem = [];
    private int $uangBayar = 0;
    private int $poinDidapat = 0;

    public function __construct(string $noTransaksi, Pelanggan $pelanggan)
    {
        $this->noTransaksi = $noTransaksi;
        $this->pelanggan = $pelanggan;
    }

    /** @param Barang[]|null $etalase */
    public static function cariBarangByKode(?string $kodeBarang, ?array $etalase): ?Barang
    {
        if ($kodeBarang === null || $etalase === null) {
            return null;
        }
        $kodeNormal = trim($kodeBarang);
        foreach ($etalase as $b) {
            if ($b instanceof Barang && strcasecmp($b->getKode(), $kodeNormal) === 0) {
                return $b;
            }
        }
        return null;
    }

    /** @return string[] */
    private function buatRingkasanPembayaran(): array
    {
        return [
            "Total Tagihan         : Rp " . Barang::formatRupiah($this->hitungTotalTagihan()),
            "Uang Dibayar          : Rp " . Barang::formatRupiah($this->uangBayar),
            "Uang Kembalian        : Rp " . Barang::formatRupiah($this->hitungKembalian()),
            "Poin Transaksi Ini    : +" . Barang::formatRupiah($this->poinDidapat) . " poin",
            "Status Pelanggan      : " . $this->pelanggan->getRingkasanStatus(),
        ];
    }

    public function getNoTransaksi(): string { return $this->noTransaksi; }
    public function getUangBayar(): int { return $this->uangBayar; }
    public function setUangBayar(int $nominal): void { $this->uangBayar = $nominal >= 0 ? $nominal : 0; }
    public function isKeranjangKosong(): bool { return count($this->daftarItem) === 0; }

    public function hitungQtyDiKeranjang(Barang $barang): int
    {
        $total = 0;
        foreach ($this->daftarItem as $item) {
            if ($item->getBarang() === $barang) {
                $total += $item->getKuantitas();
            }
        }
        return $total;
    }

    // Cek isLayakJual() secara polimorfik sebelum memeriksa stok!
    /** @param Barang[]|null $etalase */
    public function tambahItem(Barang|string $target, int $kuantitas = 1, ?array $etalase = null): bool
    {
        if (is_string($target)) {
            $barangDitemukan = self::cariBarangByKode($target, $etalase);
            if ($barangDitemukan === null) {
                return false;
            }
            return $this->tambahItem($barangDitemukan, $kuantitas);
        }

        if ($kuantitas <= 0) {
            return false;
        }
        if (!$target->isLayakJual()) {
            return false;
        }
        $totalQtyBarangIni = $kuantitas + $this->hitungQtyDiKeranjang($target);
        if (!$target->isStokCukup($totalQtyBarangIni)) {
            return false;
        }
        $this->daftarItem[] = new ItemBelanja($target, $kuantitas);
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
        return count($this->daftarItem) > 0 && $this->uangBayar >= $this->hitungTotalTagihan();
    }

    public function hitungKembalian(): int
    {
        $total = $this->hitungTotalTagihan();
        return $this->uangBayar >= $total ? ($this->uangBayar - $total) : 0;
    }

    public function prosesPelunasan(): void
    {
        if (!$this->isPembayaranCukup()) {
            return;
        }
        foreach ($this->daftarItem as $item) {
            $item->getBarang()->kurangiStok($item->getKuantitas());
        }
        $this->poinDidapat = $this->pelanggan->prosesPoinBelanja($this->hitungTotalTagihan());
    }

    public function cetakRingkasanKeranjang(): void
    {
        echo "\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):\n";
        echo str_repeat("-", 82) . "\n";
        foreach ($this->daftarItem as $i => $item) {
            $item->tampilkanBarisItem($i + 1);
        }
        echo str_repeat("-", 82) . "\n";
        echo "TOTAL TAGIHAN BELANJA : Rp " . Barang::formatRupiah($this->hitungTotalTagihan()) . "\n";
    }

    public function cetakStruk(): void
    {
        echo "\n" . str_repeat("=", 82) . "\n";
        echo "                    STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
        echo str_repeat("=", 82) . "\n";
        echo "No. Transaksi         : {$this->noTransaksi}\n";
        echo "Waktu Transaksi       : 01/12/2026 11:00 WIB\n";
        echo "Pelanggan             : {$this->pelanggan->getNamaPelanggan()} ({$this->pelanggan->getJenisPelanggan()})\n";
        echo str_repeat("-", 82) . "\n";
        foreach ($this->daftarItem as $i => $item) {
            $item->tampilkanBarisItem($i + 1);
        }
        echo str_repeat("-", 82) . "\n";
        foreach ($this->buatRingkasanPembayaran() as $baris) {
            echo $baris . "\n";
        }
        echo str_repeat("=", 82) . "\n";
    }

    public function eksporNotaBerkas(string $namaBerkas): void
    {
        $out = [];
        $out[] = "==================================================================================";
        $out[] = "                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN";
        $out[] = "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung";
        $out[] = "==================================================================================";
        $out[] = "No. Transaksi         : {$this->noTransaksi}";
        $out[] = "Waktu Transaksi       : 01/12/2026 11:00 WIB";
        $out[] = "Kasir / Engine        : PBO " . self::VERSI_PROGRAM . " (Polimorfisme Dinamis: Dynamic Dispatch)";
        $out[] = "Identitas             : " . self::NAMA_PENGEMBANG . " | " . self::namaMahasiswa . " (" . self::npmMahasiswa . " / " . self::kelasMahasiswa . ")";
        $out[] = "----------------------------------------------------------------------------------";
        $out[] = sprintf("%-44s| %3s | %-12s | %-13s", "Nama Barang", "Qty", "Harga", "Subtotal");
        $out[] = "----------------------------------------------------------------------------------";
        foreach ($this->daftarItem as $item) {
            $b = $item->getBarang();
            $out[] = sprintf(
                "%-44s| %3d | Rp %9s | Rp %10s",
                $b->getNama(),
                $item->getKuantitas(),
                Barang::formatRupiah($b->hitungHargaJual()),
                Barang::formatRupiah($item->hitungSubtotal())
            );
        }
        $out[] = "----------------------------------------------------------------------------------";
        foreach ($this->buatRingkasanPembayaran() as $baris) {
            $out[] = $baris;
        }
        $out[] = "==================================================================================";
        $out[] = "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.";
        $out[] = "                      Terima Kasih Atas Kunjungan Anda!";
        if (@file_put_contents($namaBerkas, implode("\n", $out) . "\n") === false) {
            echo "[PERINGATAN] Gagal menulis nota ke berkas '{$namaBerkas}'.\n";
            return;
        }
        echo "[INFO] Nota resmi berhasil diekspor ke '{$namaBerkas}'\n";
    }
}

// ============================================================================
// KASIR CONTROLLER
// ============================================================================

class Kasir
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3c20";
    private const namaMahasiswa   = "Budi Santoso";
    private const npmMahasiswa    = "22081010099";
    private const kelasMahasiswa  = "IF-26-PBO";

    private const INPUT_VALID   = 1;
    private const INPUT_INVALID = 0;
    private const INPUT_EOF     = -1;

    private string $prefixTransaksi;
    /** @var Barang[] */
    private array $etalase = [];
    /** @var Pelanggan[] */
    private array $daftarPelanggan = [];
    private int $totalPelangganTerlayani = 0;
    private int $totalOmsetShift = 0;
    /** @var string[] */
    private array $antrianToken = [];

    public function __construct(string $prefixTransaksi)
    {
        $this->prefixTransaksi = $prefixTransaksi;
        $this->inisialisasiKatalog();
        $this->inisialisasiPelanggan();
    }

    // 4 barang baseline mewakili: Normal, Diskon Dekat Kadaluarsa, Diskon Rusak Ringan, & Expired
    private function inisialisasiKatalog(): void
    {
        $this->etalase = [
            new BarangKonsumsi("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25, "15-10-2027"),
            new BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "10-12-2026"),
            new BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25, "RUSAK_RINGAN"),
            new BarangKonsumsi("BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "01-11-2026"),
        ];
    }

    private function inisialisasiPelanggan(): void
    {
        $this->daftarPelanggan = [
            new PelangganReguler("PLG-01", "Ibu Sari"),
            new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
            new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
        ];
    }

    private function buatNomorTransaksi(int $urutan): string
    {
        return sprintf("%s%03d", $this->prefixTransaksi, $urutan);
    }

    private function bacaBilanganBulat(int &$hasil): int
    {
        while (count($this->antrianToken) === 0) {
            $baris = fgets(STDIN);
            if ($baris === false) {
                return self::INPUT_EOF;
            }
            $tokens = preg_split('/\s+/', trim($baris), -1, PREG_SPLIT_NO_EMPTY);
            if (is_array($tokens)) {
                foreach ($tokens as $t) {
                    $this->antrianToken[] = $t;
                }
            }
        }
        $teks = array_shift($this->antrianToken);
        if (preg_match('/^[+-]?\d+$/', $teks) === 1) {
            $hasil = (int)$teks;
            return self::INPUT_VALID;
        }
        $this->antrianToken = [];
        return self::INPUT_INVALID;
    }

    private function bacaTokenTeks(): ?string
    {
        while (count($this->antrianToken) === 0) {
            $baris = fgets(STDIN);
            if ($baris === false) {
                return null;
            }
            $tokens = preg_split('/\s+/', trim($baris), -1, PREG_SPLIT_NO_EMPTY);
            if (is_array($tokens)) {
                foreach ($tokens as $t) {
                    $this->antrianToken[] = $t;
                }
            }
        }
        return array_shift($this->antrianToken);
    }

    private function konfirmasiLanjutSesi(): bool
    {
        echo "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
        $pilihan = 0;
        return $this->bacaBilanganBulat($pilihan) === self::INPUT_VALID && $pilihan === 1;
    }

    public function tampilkanHeaderProgram(): void
    {
        echo str_repeat("=", 82) . "\n";
        echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c20)\n";
        echo "     PBO ENGINE: POLIMORFISME DINAMIS (@OVERRIDE & DYNAMIC METHOD DISPATCH)\n";
        echo "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        echo str_repeat("=", 82) . "\n";
        echo "Identitas Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        echo str_repeat("-", 82) . "\n";
        echo "Identitas Mahasiswa  :\n";
        echo "Nama          : " . self::namaMahasiswa . "\n";
        echo "NPM           : " . self::npmMahasiswa . "\n";
        echo "Kelas         : " . self::kelasMahasiswa . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        echo str_repeat("-", 82) . "\n";
    }

    public function tampilkanFooterProgram(): void
    {
        echo str_repeat("=", 82) . "\n";
        echo "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
        echo "         Program Kasir 3c20 Selesai Dieksekusi dengan Bersih & Tertib.\n";
        echo "Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        echo "Mahasiswa  : " . self::namaMahasiswa . " | NPM: " . self::npmMahasiswa . " | Kelas: " . self::kelasMahasiswa . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        echo str_repeat("=", 82) . "\n";
    }

    public function tampilkanDetailKatalog(): void
    {
        echo "\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):\n";
        echo str_repeat("-", 82) . "\n";
        foreach ($this->etalase as $b) {
            $b->tampilkanDetail();
            echo str_repeat("-", 82) . "\n";
        }
    }

    public function tampilkanDaftarPelanggan(): void
    {
        echo "\nDAFTAR PELANGGAN TERDAFTAR:\n";
        echo str_repeat("-", 69) . "\n";
        echo "| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |\n";
        echo str_repeat("-", 69) . "\n";
        foreach ($this->daftarPelanggan as $i => $p) {
            printf("| %2d ", $i + 1);
            $p->tampilkanInfo();
        }
        echo str_repeat("-", 69) . "\n";
    }

    public function tampilkanTabelEtalase(): void
    {
        echo "\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):\n";
        echo str_repeat("-", 118) . "\n";
        echo "| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |\n";
        echo str_repeat("-", 118) . "\n";
        foreach ($this->etalase as $i => $b) {
            $b->tampilkanBaris($i + 1);
        }
        echo str_repeat("-", 118) . "\n";
    }

    private function pilihPelanggan(): ?Pelanggan
    {
        $pilihan = 0;
        while (true) {
            $this->tampilkanDaftarPelanggan();
            echo "Pilih Nomor Pelanggan (1-" . count($this->daftarPelanggan) . "): ";
            $status = $this->bacaBilanganBulat($pilihan);
            if ($status === self::INPUT_EOF) {
                return null;
            }
            if ($status === self::INPUT_INVALID || $pilihan < 1 || $pilihan > count($this->daftarPelanggan)) {
                echo "[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-" . count($this->daftarPelanggan) . ".\n";
                continue;
            }
            return $this->daftarPelanggan[$pilihan - 1];
        }
    }

    private function tambahKeTransaksiDenganGuard(Transaksi $trx, Barang $target, int $qty, string $prefixOk): bool
    {
        if (!$target->isLayakJual()) {
            echo "[GALAT] Produk [" . $target->getNama() . "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
            return false;
        }
        if (!$trx->tambahItem($target, $qty)) {
            echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama() . "] adalah " . $target->getStok() . ".\n";
            return false;
        }
        echo "[OK] {$prefixOk}{$qty} unit [" . $target->getNama() . "] @ Rp "
            . Barang::formatRupiah($target->hitungHargaJual())
            . " berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

    private function tanganiModeCepatSatuUnit(Transaksi $trx): bool
    {
        $pilihan = 0;
        echo "Pilih Nomor Barang Cepat 1 Unit (1-" . count($this->etalase) . "): ";
        $status = $this->bacaBilanganBulat($pilihan);
        if ($status === self::INPUT_EOF) {
            return false;
        }
        if ($status === self::INPUT_INVALID || $pilihan < 1 || $pilihan > count($this->etalase)) {
            echo "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan " . count($this->etalase) . ".\n";
            return true;
        }
        $target = $this->etalase[$pilihan - 1];
        if (!$target->isLayakJual()) {
            echo "[GALAT] Produk [" . $target->getNama() . "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
            return true;
        }
        if (!$trx->tambahItem($target)) {
            echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama() . "] adalah " . $target->getStok() . ".\n";
            return true;
        }
        echo "[OK] (Overload 1 Unit) 1 unit [" . $target->getNama() . "] @ Rp "
            . Barang::formatRupiah($target->hitungHargaJual())
            . " berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

    private function tanganiModeScanSku(Transaksi $trx): bool
    {
        echo "Masukkan Kode SKU Barang (misal BRG01): ";
        $kodeSku = $this->bacaTokenTeks();
        if ($kodeSku === null) {
            return false;
        }
        $target = Transaksi::cariBarangByKode($kodeSku, $this->etalase);
        if ($target === null) {
            echo "[GALAT] Kode barang '{$kodeSku}' tidak ditemukan di etalase!\n";
            return true;
        }
        if (!$target->isLayakJual()) {
            echo "[GALAT] Produk [" . $target->getNama() . "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
            return true;
        }
        $qty = 0;
        echo "Masukkan Kuantitas Beli: ";
        $statusQty = $this->bacaBilanganBulat($qty);
        if ($statusQty === self::INPUT_EOF) {
            return false;
        }
        if ($statusQty === self::INPUT_INVALID || $qty <= 0) {
            echo "[GALAT] Kuantitas harus bilangan bulat positif!\n";
            return true;
        }
        if (!$trx->tambahItem($kodeSku, $qty, $this->etalase)) {
            echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama() . "] adalah " . $target->getStok() . ".\n";
            return true;
        }
        echo "[OK] (Overload Scan SKU " . $target->getKode() . ") {$qty} unit [" . $target->getNama() . "] @ Rp "
            . Barang::formatRupiah($target->hitungHargaJual())
            . " berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

    public function prosesSatuPelanggan(int $noUrutTransaksi): int
    {
        echo "\n>>> MEMULAI TRANSAKSI KONSUMEN #{$noUrutTransaksi} <<<\n";
        $pelangganDipilih = $this->pilihPelanggan();
        if ($pelangganDipilih === null) {
            return 0;
        }
        echo "[INFO] Melayani: " . $pelangganDipilih->getRingkasanStatus() . "\n";

        $trx = new Transaksi($this->buatNomorTransaksi($noUrutTransaksi), $pelangganDipilih);
        $pilihan = 0;
        $qty = 0;
        $bayar = 0;

        while (true) {
            $this->tampilkanTabelEtalase();
            echo "Pilih Nomor Barang (1-" . count($this->etalase) . "), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ";

            $statusPilihan = $this->bacaBilanganBulat($pilihan);
            if ($statusPilihan === self::INPUT_EOF) {
                return 0;
            }
            if ($statusPilihan === self::INPUT_INVALID) {
                echo "[GALAT] Pilihan tidak valid! Masukkan angka bulat.\n";
                continue;
            }

            if ($pilihan === 0) {
                if ($trx->isKeranjangKosong()) {
                    echo "[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.\n";
                    continue;
                }
                break;
            }

            if ($pilihan === 9) {
                if (!$this->tanganiModeCepatSatuUnit($trx)) {
                    return 0;
                }
                continue;
            }

            if ($pilihan === 8) {
                if (!$this->tanganiModeScanSku($trx)) {
                    return 0;
                }
                continue;
            }

            if ($pilihan < 1 || $pilihan > count($this->etalase)) {
                echo "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan " . count($this->etalase) . ".\n";
                continue;
            }

            $target = $this->etalase[$pilihan - 1];
            if (!$target->isLayakJual()) {
                echo "[GALAT] Produk [" . $target->getNama() . "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
                continue;
            }

            echo "Masukkan Kuantitas Beli untuk [" . $target->getNama() . "]: ";

            $statusQty = $this->bacaBilanganBulat($qty);
            if ($statusQty === self::INPUT_EOF) {
                return 0;
            }
            if ($statusQty === self::INPUT_INVALID || $qty <= 0) {
                echo "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }

            $this->tambahKeTransaksiDenganGuard($trx, $target, $qty, "");
        }

        $trx->cetakRingkasanKeranjang();

        while (true) {
            echo "\nMasukkan Uang Tunai Pembayaran (Rp): ";
            $statusBayar = $this->bacaBilanganBulat($bayar);
            if ($statusBayar === self::INPUT_EOF) {
                return 0;
            }
            if ($statusBayar === self::INPUT_INVALID) {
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
            echo "[PERINGATAN] Uang kurang sebesar Rp " . Barang::formatRupiah($kekurangan) . "! Silakan bayar pas atau lebih.\n";
        }

        $trx->prosesPelunasan();
        $trx->cetakStruk();
        $trx->eksporNotaBerkas("struk_" . $trx->getNoTransaksi() . ".txt");

        return $trx->hitungTotalTagihan();
    }

    public function tampilkanRekapitulasiShift(): void
    {
        echo "\n" . str_repeat("=", 82) . "\n";
        echo "       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN\n";
        echo str_repeat("=", 82) . "\n";
        echo "Total Pelanggan Terlayani : {$this->totalPelangganTerlayani} Orang\n";
        echo "Total Omset Penjualan     : Rp " . Barang::formatRupiah($this->totalOmsetShift) . "\n";
        echo "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
        echo str_repeat("-", 95) . "\n";
        echo "| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |\n";
        echo str_repeat("-", 95) . "\n";
        foreach ($this->etalase as $i => $b) {
            printf(
                "| %2d | %-6s | %-44s | %-18s | %9d |\n",
                $i + 1,
                $b->getKode(),
                $b->getNama(),
                $b->getKategori(),
                $b->getStok()
            );
        }
        echo str_repeat("-", 95) . "\n";
        $this->tampilkanDaftarPelanggan();
    }

    public function jalankanShift(): void
    {
        $this->tampilkanHeaderProgram();
        $this->tampilkanDetailKatalog();
        do {
            $this->totalPelangganTerlayani++;
            $this->totalOmsetShift += $this->prosesSatuPelanggan($this->totalPelangganTerlayani);
        } while ($this->konfirmasiLanjutSesi());
        $this->tampilkanRekapitulasiShift();
        $this->tampilkanFooterProgram();
    }
}

$kasir = new Kasir("TRX261201-");
$kasir->jalankanShift();

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Perbedaan Overloading (3c10) vs Overriding & Dynamic Dispatch (3c20):
 *    - Overloading (3c10) menyelesaikan perilaku berdasarkan parameter saat panggilan.
 *    - Dynamic Dispatch (3c20) menyelesaikan `isLayakJual()` dan `hitungHargaJual()`
 *      saat runtime sesuai objek nyata (`BarangKonsumsi` vs `BarangRumahTangga`).
 *
 * 2. Kenapa `TANGGAL_REFERENSI` Memakai `DateTimeImmutable` dengan `DateTimeZone("UTC")`:
 *    - Menetapkan zona waktu UTC secara eksplisit menghindari selisih jam/hari
 *      akibat timezone lokal atau DST, sehingga `diff()->format("%r%a")` menghasilkan
 *      selisih hari kalender Gregorian yang deterministik dan identik dengan Java.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memanggil `$this->isLayakJual()` secara tidak sengaja saat seharusnya memanggil
 *      `parent::isLayakJual()` di dalam subclass -> menyebabkan rekursi tak terbatas!
 *    - Lupa mengganti `$this->barang->getHarga()` menjadi `$this->barang->hitungHargaJual()`
 *      di `ItemBelanja::hitungSubtotal()`, sehingga diskon dinamis tidak terhitung.
 * ============================================================================
 */
