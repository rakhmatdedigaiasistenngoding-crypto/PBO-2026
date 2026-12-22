<?php
// region HEADER & DOKUMENTASI VERSI 3d30
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d30 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d30.php
 * Versi Program : Versi 3d30 (Multiple Interfaces: implements Diskonable, Cetakable)
 *
 * Deskripsi & Evolusi dari Versi 3d10 & 3d20 ke Versi 3d30:
 * Di PHP 8.4 (sama seperti Java), sebuah class hanya boleh mewarisi 1 superclass
 * (`extends`), tetapi boleh menandatangani BANYAK kontrak interface sekaligus
 * (`implements Diskonable, Cetakable`). Pada Versi 3d30, fondasi `abstract class`
 * (3d10) dan `StrategiPromo` (3d20) diperluas dengan dua *Capability Interface*:
 * 1. `interface Diskonable`:
 *    - Kontrak entitas yang memiliki besaran potongan dan harga setelah diskon:
 *      `hitungNominalDiskon()`, `hitungHargaSetelahDiskon()`, `getLabelDiskon()`.
 * 2. `interface Cetakable`:
 *    - Kontrak entitas lintas hierarki yang mampu memformat ringkasan teks dirinya
 *      dan mencetak ke layar: `formatTeksCetak()`, `cetakKeKonsol()`.
 * 3. Multiple Interfaces di Entitas Inti:
 *    - `abstract class Barang implements Diskonable, Cetakable`
 *    - `abstract class Pelanggan implements Cetakable`
 *    - `class ItemBelanja implements Cetakable`
 *    - `class Transaksi implements Diskonable, Cetakable`
 *      (`hitungNominalDiskon()` = `$potonganPromo + $potonganPoin`;
 *       `hitungHargaSetelahDiskon()` = `hitungTotalAkhir()`).
 * 4. Polimorfisme Berbasis Interface pada `Kasir`:
 *    - `cetakDokumenCetakable(Cetakable $objekCetak)` menerima beragam objek
 *      lintas hierarki (`Barang`, `Pelanggan`, `ItemBelanja`, `Transaksi`).
 *    - `hitungTotalPotensiDiskonEtalase()` mengiterasi kontrak `Diskonable`.
 *    - `array $riwayatTransaksi` menyimpan histori faktur sepanjang shift.
 * 5. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG07 : Teh Celup Melati Kotak 25s (BarangKonsumsi, DISKON 20%)
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, LAYAK)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (BarangRumahTangga, TIDAK LAYAK)
 *
 * Standar Penamaan Internasional (PHP-FIG PSR-1 / PSR-12):
 * - Interface / Class : PascalCase (`Diskonable`, `Cetakable`, `StrategiPromo`)
 * - Method / Properti : camelCase (`hitungNominalDiskon`, `formatTeksCetak`)
 * - Konstanta Class   : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `TANGGAL_REFERENSI`)
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di C++, tidak ada kata kunci `interface`; konsepnya dimodelkan memakai
 *   class dengan pure virtual function (`virtual int fn() = 0;`) dan multiple
 *   inheritance (`class Transaksi : public Diskonable, public Cetakable`).
 * - Di PHP 8.4, `extends` dibatasi tunggal demi menghindari *Diamond Problem*,
 *   sedangkan `implements Diskonable, Cetakable` aman untuk banyak kontrak.
 * ============================================================================
 */
// endregion

declare(strict_types=1);

// region MULAI LOGIKA PROGRAM UTAMA

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

/**
 * Kontrak entitas yang memiliki kemampuan perhitungan diskon (ISP: terpisah
 * dari kemampuan cetak agar entitas non-diskon tidak dipaksa memilikinya).
 */
interface Diskonable
{
    public function hitungNominalDiskon(): int;

    public function hitungHargaSetelahDiskon(): int;

    public function getLabelDiskon(): string;
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkapnya ke konsol secara seragam.
 */
interface Cetakable
{
    public function formatTeksCetak(): string;

    public function cetakKeKonsol(): void;
}

/**
 * Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
 * secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
 */
interface StrategiPromo
{
    public function getNamaPromo(): string;

    public function getDeskripsiPromo(): string;

    /** @param ItemBelanja[] $daftarItem */
    public function hitungPotonganPromo(array $daftarItem, int $totalTagihan): int;
}

class PromoNormal implements StrategiPromo
{
    public function getNamaPromo(): string
    {
        return "Tanpa Promo";
    }

    public function getDeskripsiPromo(): string
    {
        return "Harga normal setelah diskon kondisi produk";
    }

    /** @param ItemBelanja[] $daftarItem */
    public function hitungPotonganPromo(array $daftarItem, int $totalTagihan): int
    {
        return 0;
    }
}

class PromoJumatBerkah implements StrategiPromo
{
    public function getNamaPromo(): string
    {
        return "Promo Jumat Berkah";
    }

    public function getDeskripsiPromo(): string
    {
        return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
    }

    /** @param ItemBelanja[] $daftarItem */
    public function hitungPotonganPromo(array $daftarItem, int $totalTagihan): int
    {
        if ($totalTagihan < 30000) {
            return 0;
        }
        $subtotalEligible = 0;
        foreach ($daftarItem as $item) {
            if (!($item instanceof ItemBelanja)) {
                continue;
            }
            $kategori = $item->getBarang()->getKategori();
            if (strcasecmp($kategori, "Sembako") === 0 || strcasecmp($kategori, "Minuman") === 0) {
                $subtotalEligible += $item->hitungSubtotal();
            }
        }
        return min($totalTagihan, intdiv($subtotalEligible * 10, 100));
    }
}

class PromoHariRaya implements StrategiPromo
{
    public function getNamaPromo(): string
    {
        return "Promo Hari Raya";
    }

    public function getDeskripsiPromo(): string
    {
        return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
    }

    /** @param ItemBelanja[] $daftarItem */
    public function hitungPotonganPromo(array $daftarItem, int $totalTagihan): int
    {
        if ($totalTagihan >= 75000) {
            return min($totalTagihan, 10000);
        }
        return 0;
    }
}

class PromoBundling implements StrategiPromo
{
    public function getNamaPromo(): string
    {
        return "Promo Bundling";
    }

    public function getDeskripsiPromo(): string
    {
        return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama";
    }

    /** @param ItemBelanja[] $daftarItem */
    public function hitungPotonganPromo(array $daftarItem, int $totalTagihan): int
    {
        if ($totalTagihan <= 0) {
            return 0;
        }
        // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
        $qtyPerSku = [];
        foreach ($daftarItem as $item) {
            if (!($item instanceof ItemBelanja)) {
                continue;
            }
            $kode = strtoupper($item->getBarang()->getKode());
            $qtyPerSku[$kode] = ($qtyPerSku[$kode] ?? 0) + $item->getKuantitas();
        }
        $totalPotongan = 0;
        foreach ($qtyPerSku as $qty) {
            if ($qty >= 3) {
                $totalPotongan += intdiv($qty, 3) * 2500;
            }
        }
        return min($totalTagihan, $totalPotongan);
    }
}

// ============================================================================
// HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE
// ============================================================================

abstract class Barang implements Diskonable, Cetakable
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

    // Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass.
    abstract public function isLayakJual(): bool;

    abstract public function hitungHargaJual(): int;

    abstract public function getLabelStatusJual(): string;

    abstract public function getJenisSubclass(): string;

    abstract public function getInfoKhusus(): string;

    // Implementasi kontrak interface Diskonable pada induk abstrak Barang.
    public function hitungNominalDiskon(): int
    {
        return max(0, $this->harga - $this->hitungHargaJual());
    }

    public function hitungHargaSetelahDiskon(): int
    {
        return $this->hitungHargaJual();
    }

    public function getLabelDiskon(): string
    {
        return $this->getLabelStatusJual();
    }

    // Implementasi kontrak interface Cetakable pada induk abstrak Barang.
    public function formatTeksCetak(): string
    {
        return "[{$this->kode}] {$this->nama}"
            . " | Harga Jual: Rp " . self::formatRupiah($this->hitungHargaJual())
            . " | Stok: {$this->stok}"
            . " | Status: " . $this->getLabelStatusJual();
    }

    public function cetakKeKonsol(): void
    {
        $this->tampilkanDetail();
    }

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

    public function getTanggalKadaluarsa(): string
    {
        return $this->tanggalKadaluarsa;
    }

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

    public function isLayakJual(): bool
    {
        return $this->stok > 0 && $this->hitungSisaHari() >= 0;
    }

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

    public function getJenisSubclass(): string
    {
        return "BarangKonsumsi";
    }

    public function getInfoKhusus(): string
    {
        return "[Info Konsumsi | Exp: {$this->tanggalKadaluarsa}]";
    }

    public function tampilkanDetail(): void
    {
        echo "[Konsumsi] {$this->kode} - {$this->nama}\n";
        echo "Harga Normal    : Rp " . self::formatRupiah($this->harga)
            . " | Harga Jual: Rp " . self::formatRupiah($this->hitungHargaJual())
            . " | Stok: {$this->stok}\n";
        echo "Tgl. Kadaluarsa : {$this->tanggalKadaluarsa}"
            . " | Status Jual: " . $this->getLabelStatusJual()
            . " | Diskonable: -Rp " . self::formatRupiah($this->hitungNominalDiskon()) . "\n";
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

    public function getKondisiKemasan(): string
    {
        return $this->kondisiKemasan;
    }

    public function setKondisiKemasan(string $kondisi): void
    {
        if (self::isKondisiValid($kondisi)) {
            $this->kondisiKemasan = $kondisi;
        }
    }

    public function isLayakJual(): bool
    {
        return $this->stok > 0 && $this->kondisiKemasan !== "RUSAK_BERAT";
    }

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

    public function getJenisSubclass(): string
    {
        return "BarangRumahTangga";
    }

    public function getInfoKhusus(): string
    {
        return "[Info Rumah Tangga | Kemasan: {$this->kondisiKemasan}]";
    }

    public function tampilkanDetail(): void
    {
        echo "[Rumah Tangga] {$this->kode} - {$this->nama}\n";
        echo "Harga Normal    : Rp " . self::formatRupiah($this->harga)
            . " | Harga Jual: Rp " . self::formatRupiah($this->hitungHargaJual())
            . " | Stok: {$this->stok}\n";
        echo "Kondisi Kemasan : {$this->kondisiKemasan}"
            . " | Status Jual: " . $this->getLabelStatusJual()
            . " | Diskonable: -Rp " . self::formatRupiah($this->hitungNominalDiskon()) . "\n";
        if ($this->kondisiKemasan === "RUSAK_RINGAN") {
            echo "[PROMO] Kemasan rusak ringan: otomatis diskon 15%!\n";
        } elseif ($this->kondisiKemasan === "RUSAK_BERAT") {
            echo "[DITOLAK] Kemasan rusak berat, dilarang dijual!\n";
        }
    }
}

// ============================================================================
// HIERARKI 2: ABSTRACT PELANGGAN IMPLEMENTS CETAKABLE
// ============================================================================

abstract class Pelanggan implements Cetakable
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

    abstract public function getJenisPelanggan(): string;

    abstract public function hitungPoinBaru(int $totalBelanja): int;

    abstract public function prosesPoinBelanja(int $totalBelanja): int;

    abstract public function tampilkanInfo(): void;

    public function getRingkasanStatus(): string
    {
        return "{$this->namaPelanggan} [" . $this->getJenisPelanggan() . "]";
    }

    // Implementasi interface Cetakable pada Pelanggan.
    public function formatTeksCetak(): string
    {
        return $this->getRingkasanStatus();
    }

    public function cetakKeKonsol(): void
    {
        $this->tampilkanInfo();
    }
}

class PelangganReguler extends Pelanggan
{
    public function __construct(string $idPelanggan, string $namaPelanggan)
    {
        parent::__construct($idPelanggan, $namaPelanggan);
    }

    public function getJenisPelanggan(): string
    {
        return "Reguler";
    }

    public function hitungPoinBaru(int $totalBelanja): int
    {
        return 0;
    }

    public function prosesPoinBelanja(int $totalBelanja): int
    {
        return 0;
    }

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

    public function __construct(string $idPelanggan, string $namaPelanggan, string $noMember, int $poinAwal = 0)
    {
        parent::__construct($idPelanggan, $namaPelanggan);
        $this->noMember = $noMember;
        $this->poin = max(0, $poinAwal);
    }

    public function getNoMember(): string { return $this->noMember; }
    public function getPoin(): int { return $this->poin; }

    public function redeemPoin(int $jumlahPoin): int
    {
        if ($jumlahPoin <= 0 || $jumlahPoin < self::MIN_REDEEM_POIN || $jumlahPoin > $this->poin) {
            return 0;
        }
        $this->poin -= $jumlahPoin;
        return $jumlahPoin;
    }

    public function getJenisPelanggan(): string
    {
        return "Member";
    }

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
        return "{$this->namaPelanggan} [Member: {$this->noMember}"
            . " | Saldo Poin: " . Barang::formatRupiah($this->poin) . " poin]";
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
// ITEMBELANJA (CETAKABLE) & TRANSAKSI (MULTIPLE INTERFACES: DISKONABLE, CETAKABLE)
// ============================================================================

class ItemBelanja implements Cetakable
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

    public function hitungSubtotal(): int
    {
        return $this->barang->hitungHargaJual() * $this->kuantitas;
    }

    public function formatTeksCetak(): string
    {
        return $this->barang->getNama() . " x {$this->kuantitas} = Rp "
            . Barang::formatRupiah($this->hitungSubtotal());
    }

    public function cetakKeKonsol(): void
    {
        echo $this->formatTeksCetak() . "\n";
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

class Transaksi implements Diskonable, Cetakable
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3d30";
    private const namaMahasiswa   = "Budi Santoso";
    private const npmMahasiswa    = "22081010099";
    private const kelasMahasiswa  = "IF-26-PBO";

    private string $noTransaksi;
    private ?Pelanggan $pelanggan;
    /** @var ItemBelanja[] */
    private array $daftarItem = [];
    private StrategiPromo $strategiPromo;
    private int $potonganPromo = 0;
    private int $poinDitukar = 0;
    private int $potonganPoin = 0;
    private int $uangBayar = 0;
    private int $poinDidapat = 0;

    public function __construct(string $noTransaksi, ?Pelanggan $pelanggan)
    {
        $this->noTransaksi = $noTransaksi;
        $this->pelanggan = $pelanggan;
        $this->strategiPromo = new PromoNormal();
    }

    /** @param Barang[] $etalase */
    public static function cariBarangByKode(string $kodeBarang, array $etalase): ?Barang
    {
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
        $baris = [];
        $baris[] = "Total Belanja         : Rp " . Barang::formatRupiah($this->hitungTotalTagihan());
        if ($this->potonganPromo > 0) {
            $baris[] = "Promo (" . $this->strategiPromo->getNamaPromo() . "): -Rp "
                . Barang::formatRupiah($this->potonganPromo);
        } else {
            $baris[] = "Promo (" . $this->strategiPromo->getNamaPromo() . "): Rp 0";
        }
        if ($this->poinDitukar > 0) {
            $baris[] = "Redeem Poin ({$this->poinDitukar} pt) : -Rp "
                . Barang::formatRupiah($this->potonganPoin);
        }
        $baris[] = "Total Diskon Faktur   : -Rp " . Barang::formatRupiah($this->hitungNominalDiskon())
            . " [" . $this->getLabelDiskon() . "]";
        $baris[] = "Total Tagihan Akhir   : Rp " . Barang::formatRupiah($this->hitungTotalAkhir());
        $baris[] = "Uang Dibayar          : Rp " . Barang::formatRupiah($this->uangBayar);
        $baris[] = "Uang Kembalian        : Rp " . Barang::formatRupiah($this->hitungKembalian());
        $baris[] = "Poin Transaksi Ini    : +" . Barang::formatRupiah($this->poinDidapat) . " poin";
        if ($this->pelanggan !== null) {
            $baris[] = "Status Pelanggan      : " . $this->pelanggan->getRingkasanStatus();
        }
        return $baris;
    }

    public function getNoTransaksi(): string { return $this->noTransaksi; }
    public function getPelanggan(): ?Pelanggan { return $this->pelanggan; }
    public function getStrategiPromo(): StrategiPromo { return $this->strategiPromo; }
    public function getPotonganPromo(): int { return $this->potonganPromo; }
    public function getPoinDitukar(): int { return $this->poinDitukar; }
    public function getPotonganPoin(): int { return $this->potonganPoin; }
    public function getUangBayar(): int { return $this->uangBayar; }

    public function setUangBayar(int $nominal): void
    {
        $this->uangBayar = ($nominal >= 0) ? $nominal : 0;
    }

    public function isKeranjangKosong(): bool
    {
        return count($this->daftarItem) === 0;
    }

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

    /** @param Barang[]|null $etalase */
    public function tambahItem(Barang|string $barangAtauKode, int $kuantitas = 1, ?array $etalase = null): bool
    {
        if (is_string($barangAtauKode)) {
            if ($etalase === null) {
                return false;
            }
            $target = self::cariBarangByKode($barangAtauKode, $etalase);
            if ($target === null) {
                return false;
            }
            return $this->tambahItem($target, $kuantitas);
        }
        if ($kuantitas <= 0 || !$barangAtauKode->isLayakJual()) {
            return false;
        }
        $totalQtyBarangIni = $kuantitas + $this->hitungQtyDiKeranjang($barangAtauKode);
        if (!$barangAtauKode->isStokCukup($totalQtyBarangIni)) {
            return false;
        }
        $this->daftarItem[] = new ItemBelanja($barangAtauKode, $kuantitas);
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

    public function terapkanStrategiPromo(?StrategiPromo $strategi): int
    {
        $this->strategiPromo = $strategi ?? new PromoNormal();
        $totalTagihan = $this->hitungTotalTagihan();
        $potongan = $this->strategiPromo->hitungPotonganPromo($this->daftarItem, $totalTagihan);
        $this->potonganPromo = max(0, min($totalTagihan, $potongan));
        return $this->potonganPromo;
    }

    public function hitungTotalSetelahPromo(): int
    {
        return max(0, $this->hitungTotalTagihan() - $this->potonganPromo);
    }

    public function terapkanRedeemPoin(int $jumlahPoin): int
    {
        if (!($this->pelanggan instanceof PelangganMember)) {
            return 0;
        }
        if ($jumlahPoin <= 0 || $jumlahPoin > $this->hitungTotalAkhir()) {
            return 0;
        }
        $potongan = $this->pelanggan->redeemPoin($jumlahPoin);
        if ($potongan > 0) {
            $this->poinDitukar += $jumlahPoin;
            $this->potonganPoin += $potongan;
        }
        return $potongan;
    }

    public function hitungTotalAkhir(): int
    {
        return max(0, $this->hitungTotalSetelahPromo() - $this->potonganPoin);
    }

    // Implementasi kontrak Multiple Interface 1: Diskonable.
    public function hitungNominalDiskon(): int
    {
        return $this->potonganPromo + $this->potonganPoin;
    }

    public function hitungHargaSetelahDiskon(): int
    {
        return $this->hitungTotalAkhir();
    }

    public function getLabelDiskon(): string
    {
        if ($this->hitungNominalDiskon() === 0) {
            return "NORMAL";
        }
        if ($this->potonganPromo > 0 && $this->potonganPoin > 0) {
            return $this->strategiPromo->getNamaPromo() . " + Redeem {$this->poinDitukar} poin";
        }
        if ($this->potonganPromo > 0) {
            return $this->strategiPromo->getNamaPromo();
        }
        return "Redeem {$this->poinDitukar} poin";
    }

    // Implementasi kontrak Multiple Interface 2: Cetakable.
    public function formatTeksCetak(): string
    {
        $namaPlg = ($this->pelanggan !== null) ? $this->pelanggan->getNamaPelanggan() : "-";
        return "[{$this->noTransaksi}] {$namaPlg}"
            . " | Akhir: Rp " . Barang::formatRupiah($this->hitungTotalAkhir())
            . " | Diskon: Rp " . Barang::formatRupiah($this->hitungNominalDiskon())
            . " (" . $this->getLabelDiskon() . ")";
    }

    public function cetakKeKonsol(): void
    {
        $this->cetakStruk();
    }

    public function isPembayaranCukup(): bool
    {
        return count($this->daftarItem) > 0 && $this->uangBayar >= $this->hitungTotalAkhir();
    }

    public function hitungKembalian(): int
    {
        $totalAkhir = $this->hitungTotalAkhir();
        return ($this->uangBayar >= $totalAkhir) ? ($this->uangBayar - $totalAkhir) : 0;
    }

    public function prosesPelunasan(): void
    {
        if (!$this->isPembayaranCukup()) {
            return;
        }
        foreach ($this->daftarItem as $item) {
            $item->getBarang()->kurangiStok($item->getKuantitas());
        }
        if ($this->pelanggan !== null) {
            $this->poinDidapat = $this->pelanggan->prosesPoinBelanja($this->hitungTotalAkhir());
        }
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
        echo "\n";
        echo str_repeat("=", 82) . "\n";
        echo "                    STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
        echo str_repeat("=", 82) . "\n";
        echo "No. Transaksi         : {$this->noTransaksi}\n";
        echo "Waktu Transaksi       : 01/12/2026 11:00 WIB\n";
        if ($this->pelanggan !== null) {
            echo "Pelanggan             : " . $this->pelanggan->getNamaPelanggan()
                . " (" . $this->pelanggan->getJenisPelanggan() . ")\n";
        }
        echo str_repeat("-", 82) . "\n";
        foreach ($this->daftarItem as $i => $item) {
            $item->tampilkanBarisItem($i + 1);
            echo "   " . $item->getBarang()->getInfoKhusus() . "\n";
        }
        echo str_repeat("-", 82) . "\n";
        foreach ($this->buatRingkasanPembayaran() as $baris) {
            echo $baris . "\n";
        }
        echo str_repeat("=", 82) . "\n";
    }

    public function eksporNotaBerkas(string $namaBerkas): void
    {
        $barisNota = [
            "==================================================================================",
            "                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
            "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
            "==================================================================================",
            "No. Transaksi         : {$this->noTransaksi}",
            "Waktu Transaksi       : 01/12/2026 11:00 WIB",
            "Kasir / Engine        : PBO " . self::VERSI_PROGRAM . " (Multiple Interfaces: Diskonable & Cetakable)",
            "Identitas             : " . self::NAMA_PENGEMBANG . " | " . self::namaMahasiswa
                . " (" . self::npmMahasiswa . " / " . self::kelasMahasiswa . ")",
            "----------------------------------------------------------------------------------",
            sprintf("%-44s| %3s | %-12s | %-13s", "Nama Barang", "Qty", "Harga", "Subtotal"),
            "----------------------------------------------------------------------------------",
        ];
        foreach ($this->daftarItem as $item) {
            $b = $item->getBarang();
            $barisNota[] = sprintf(
                "%-44s| %3d | Rp %9s | Rp %10s",
                $b->getNama(),
                $item->getKuantitas(),
                Barang::formatRupiah($b->hitungHargaJual()),
                Barang::formatRupiah($item->hitungSubtotal())
            );
            $barisNota[] = "   " . $b->getInfoKhusus();
        }
        $barisNota[] = "----------------------------------------------------------------------------------";
        foreach ($this->buatRingkasanPembayaran() as $baris) {
            $barisNota[] = $baris;
        }
        $barisNota[] = "==================================================================================";
        $barisNota[] = "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.";
        $barisNota[] = "                      Terima Kasih Atas Kunjungan Anda!";

        $hasil = @file_put_contents($namaBerkas, implode("\n", $barisNota) . "\n");
        if ($hasil === false) {
            echo "[PERINGATAN] Gagal menulis nota ke berkas '{$namaBerkas}'.\n";
            return;
        }
        echo "[INFO] Nota resmi berhasil diekspor ke '{$namaBerkas}'\n";
    }
}

// ============================================================================
// KASIR CONTROLLER (POLIMORFISME INTERFACE: CETAKABLE, DISKONABLE, STRATEGIPROMO)
// ============================================================================

class Kasir
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3d30";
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
    /** @var StrategiPromo[] */
    private array $daftarPromo = [];
    /** @var Transaksi[] */
    private array $riwayatTransaksi = [];
    private int $totalPelangganTerlayani = 0;
    private int $totalOmsetShift = 0;
    /** @var string[] */
    private array $antrianToken = [];

    public function __construct(string $prefixTransaksi)
    {
        $this->prefixTransaksi = $prefixTransaksi;
        $this->inisialisasiKatalog();
        $this->inisialisasiPelanggan();
        $this->inisialisasiPromo();
    }

    // 4 produk baseline Versi 3d30: Diskon 20%, Layak (Rumah Tangga), Layak (Konsumsi), & Rusak Berat.
    private function inisialisasiKatalog(): void
    {
        $this->etalase = [
            new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "08-12-2026"),
            new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK"),
            new BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "15-08-2027"),
            new BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25, "RUSAK_BERAT"),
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

    private function inisialisasiPromo(): void
    {
        $this->daftarPromo = [
            new PromoNormal(),
            new PromoJumatBerkah(),
            new PromoHariRaya(),
            new PromoBundling(),
        ];
    }

    // Polymorphic Helper Method: menerima objek apa pun yang mengimplementasikan Cetakable.
    public function cetakDokumenCetakable(?Cetakable $objekCetak): void
    {
        if ($objekCetak !== null) {
            $objekCetak->cetakKeKonsol();
        }
    }

    // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit.
    public function hitungTotalPotensiDiskonEtalase(): int
    {
        $totalPotensi = 0;
        foreach ($this->etalase as $itemDiskon) {
            if ($itemDiskon instanceof Diskonable) {
                $totalPotensi += $itemDiskon->hitungNominalDiskon();
            }
        }
        return $totalPotensi;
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
        echo "\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ";
        $pilihan = 0;
        return $this->bacaBilanganBulat($pilihan) === self::INPUT_VALID && $pilihan === 1;
    }

    private function cetakGarisPemisah(string $karakter, int $panjang): void
    {
        echo str_repeat($karakter, $panjang) . "\n";
    }

    public function tampilkanHeaderProgram(): void
    {
        $this->cetakGarisPemisah("=", 82);
        echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3d30)\n";
        echo "      PBO ENGINE: MULTIPLE INTERFACES (IMPLEMENTS DISKONABLE, CETAKABLE)\n";
        echo "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        $this->cetakGarisPemisah("=", 82);
        echo "Identitas Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        $this->cetakGarisPemisah("-", 82);
        echo "Identitas Mahasiswa  :\n";
        echo "Nama          : " . self::namaMahasiswa . "\n";
        echo "NPM           : " . self::npmMahasiswa . "\n";
        echo "Kelas         : " . self::kelasMahasiswa . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        $this->cetakGarisPemisah("-", 82);
    }

    public function tampilkanFooterProgram(): void
    {
        $this->cetakGarisPemisah("=", 82);
        echo "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
        echo "         Program Kasir 3d30 Selesai Dieksekusi dengan Bersih & Tertib.\n";
        echo "Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        echo "Mahasiswa  : " . self::namaMahasiswa . " | NPM: " . self::npmMahasiswa
            . " | Kelas: " . self::kelasMahasiswa . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        $this->cetakGarisPemisah("=", 82);
    }

    public function tampilkanDetailKatalog(): void
    {
        echo "\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:\n";
        $this->cetakGarisPemisah("-", 82);
        foreach ($this->etalase as $b) {
            $this->cetakDokumenCetakable($b);
            echo "Ringkasan Cetak : " . $b->formatTeksCetak() . "\n";
            $this->cetakGarisPemisah("-", 82);
        }
        echo "[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp "
            . Barang::formatRupiah($this->hitungTotalPotensiDiskonEtalase()) . "\n";
    }

    public function tampilkanDaftarPelanggan(): void
    {
        echo "\nDAFTAR PELANGGAN TERDAFTAR:\n";
        $this->cetakGarisPemisah("-", 69);
        echo "| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |\n";
        $this->cetakGarisPemisah("-", 69);
        foreach ($this->daftarPelanggan as $i => $p) {
            printf("| %2d ", $i + 1);
            $this->cetakDokumenCetakable($p);
        }
        $this->cetakGarisPemisah("-", 69);
    }

    public function tampilkanTabelEtalase(): void
    {
        echo "\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):\n";
        $this->cetakGarisPemisah("-", 118);
        echo "| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |\n";
        $this->cetakGarisPemisah("-", 118);
        foreach ($this->etalase as $i => $b) {
            $b->tampilkanBaris($i + 1);
        }
        $this->cetakGarisPemisah("-", 118);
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
        $this->tambahKeTransaksiDenganGuard($trx, $target, 1, "(Cepat 1 Unit) ");
        return true;
    }

    private function tanganiModeScanSku(Transaksi $trx): bool
    {
        echo "Masukkan Kode SKU Barang (misal BRG07): ";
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
        $this->tambahKeTransaksiDenganGuard($trx, $target, $qty, "(Scan SKU " . $target->getKode() . ") ");
        return true;
    }

    private function tanganiPemilihanStrategiPromo(Transaksi $trx): bool
    {
        $pilihan = 0;
        $jumlahPromo = count($this->daftarPromo);
        while (true) {
            echo "\n";
            $this->cetakGarisPemisah("-", 82);
            echo "PILIH STRATEGI PROMO TRANSAKSI:\n";
            for ($i = 0; $i < $jumlahPromo; $i++) {
                $p = $this->daftarPromo[$i];
                printf("  %d. %-19s - %s\n", $i + 1, $p->getNamaPromo(), $p->getDeskripsiPromo());
            }
            echo "Pilih Strategi Promo (1-{$jumlahPromo}): ";
            $statusPromo = $this->bacaBilanganBulat($pilihan);
            if ($statusPromo === self::INPUT_EOF) {
                return false;
            }
            if ($statusPromo === self::INPUT_INVALID || $pilihan < 1 || $pilihan > $jumlahPromo) {
                echo "[GALAT] Pilihan promo tidak valid! Masukkan angka 1-{$jumlahPromo}.\n";
                continue;
            }
            $dipilih = $this->daftarPromo[$pilihan - 1];
            $potongan = $trx->terapkanStrategiPromo($dipilih);
            echo "[PROMO] " . $dipilih->getNamaPromo() . " diterapkan: -Rp "
                . Barang::formatRupiah($potongan) . ". Total setelah promo: Rp "
                . Barang::formatRupiah($trx->hitungTotalSetelahPromo()) . "\n";
            return true;
        }
    }

    private function tanganiRedeemPoinMember(Transaksi $trx, Pelanggan $pelangganDipilih): bool
    {
        if (!($pelangganDipilih instanceof PelangganMember)) {
            return true;
        }
        if ($pelangganDipilih->getPoin() < PelangganMember::MIN_REDEEM_POIN || $trx->hitungTotalSetelahPromo() <= 0) {
            return true;
        }
        $jmlPoin = 0;
        while (true) {
            echo "\n[REDEEM POIN] Saldo Anda "
                . Barang::formatRupiah($pelangganDipilih->getPoin())
                . " poin (min " . Barang::formatRupiah(PelangganMember::MIN_REDEEM_POIN)
                . " poin, 1 poin = Rp 1). Masukkan poin ditukar (0 = lewati): ";
            $statusRedeem = $this->bacaBilanganBulat($jmlPoin);
            if ($statusRedeem === self::INPUT_EOF) {
                return false;
            }
            if ($statusRedeem === self::INPUT_INVALID) {
                echo "[GALAT] Jumlah poin harus bilangan bulat!\n";
                continue;
            }
            if ($jmlPoin === 0) {
                echo "[INFO] Penukaran poin dilewati.\n";
                return true;
            }
            if ($jmlPoin < 0) {
                echo "[GALAT] Jumlah poin tidak boleh negatif!\n";
                continue;
            }
            if ($jmlPoin < PelangganMember::MIN_REDEEM_POIN) {
                echo "[GALAT] Penukaran poin minimal "
                    . Barang::formatRupiah(PelangganMember::MIN_REDEEM_POIN) . " poin!\n";
                continue;
            }
            if ($jmlPoin > $pelangganDipilih->getPoin()) {
                echo "[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: "
                    . Barang::formatRupiah($pelangganDipilih->getPoin()) . " poin.\n";
                continue;
            }
            if ($jmlPoin > $trx->hitungTotalSetelahPromo()) {
                echo "[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
                    . Barang::formatRupiah($trx->hitungTotalSetelahPromo()) . "!\n";
                continue;
            }
            $potongan = $trx->terapkanRedeemPoin($jmlPoin);
            echo "[OK] Berhasil menukar " . Barang::formatRupiah($jmlPoin)
                . " poin (-Rp " . Barang::formatRupiah($potongan)
                . "). Total tagihan akhir: Rp " . Barang::formatRupiah($trx->hitungTotalAkhir()) . "\n";
            return true;
        }
    }

    public function prosesSatuPelanggan(int $noUrutTransaksi): int
    {
        echo "\n>>> MEMULAI TRANSAKSI KONSUMEN #{$noUrutTransaksi} <<<\n";
        $pelangganDipilih = $this->pilihPelanggan();
        if ($pelangganDipilih === null) {
            return 0;
        }
        echo "[INFO] Melayani: " . $pelangganDipilih->formatTeksCetak() . "\n";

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

        if (!$this->tanganiPemilihanStrategiPromo($trx)) {
            return 0;
        }

        if (!$this->tanganiRedeemPoinMember($trx, $pelangganDipilih)) {
            return 0;
        }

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
            $kekurangan = $trx->hitungTotalAkhir() - $trx->getUangBayar();
            echo "[PERINGATAN] Uang kurang sebesar Rp " . Barang::formatRupiah($kekurangan) . "! Silakan bayar pas atau lebih.\n";
        }

        $trx->prosesPelunasan();
        $this->riwayatTransaksi[] = $trx;
        $this->cetakDokumenCetakable($trx);
        $trx->eksporNotaBerkas("struk_" . $trx->getNoTransaksi() . ".txt");

        return $trx->hitungTotalAkhir();
    }

    public function tampilkanRekapitulasiShift(): void
    {
        echo "\n";
        $this->cetakGarisPemisah("=", 82);
        echo "   LAPORAN REKAPITULASI SHIFT KASIR, AUDIT DISKONABLE & CETAKABLE\n";
        $this->cetakGarisPemisah("=", 82);
        echo "Total Pelanggan Terlayani : {$this->totalPelangganTerlayani} Orang\n";
        echo "Total Omset Penjualan     : Rp " . Barang::formatRupiah($this->totalOmsetShift) . "\n";

        echo "\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):\n";
        $totalDiskonShift = 0;
        foreach ($this->riwayatTransaksi as $t) {
            echo " - " . $t->formatTeksCetak() . "\n";
            $totalDiskonShift += $t->hitungNominalDiskon();
        }
        echo "Total Diskon Transaksi Shift   : Rp " . Barang::formatRupiah($totalDiskonShift) . "\n";
        echo "Potensi Diskon Unit Etalase    : Rp "
            . Barang::formatRupiah($this->hitungTotalPotensiDiskonEtalase()) . "\n";

        echo "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
        $this->cetakGarisPemisah("-", 95);
        echo "| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |\n";
        $this->cetakGarisPemisah("-", 95);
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
        $this->cetakGarisPemisah("-", 95);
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
// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3d30 PHP
 * ============================================================================
 * 1. Mengapa `extends` Tunggal, tetapi `implements` Boleh Jamak:
 *    - Pewarisan class (`extends`) membawa implementasi dan state sehingga
 *      pewarisan ganda berisiko memicu konflik ambiguitas (*Diamond Problem*).
 *    - Interface (`Diskonable`, `Cetakable`) hanya mendefinisikan kontrak
 *      perilaku, sehingga sebuah class bebas menandatangani banyak interface
 *      sekaligus (`class Transaksi implements Diskonable, Cetakable`).
 *
 * 2. Interface Segregation Principle (ISP):
 *    - `Pelanggan` dan `ItemBelanja` tidak memiliki logika diskon produk, maka
 *      keduanya cukup mengimplementasikan `Cetakable` tanpa dipaksa mengisi
 *      method milik `Diskonable`.
 *    - Sebaliknya, `Barang` dan `Transaksi` membutuhkan kedua kemampuan
 *      tersebut, sehingga keduanya mengimplementasikan `Diskonable, Cetakable`.
 *
 * 3. Polimorfisme Lintas Hierarki via Parameter Interface:
 *    - Method `Kasir::cetakDokumenCetakable(?Cetakable $objekCetak)` mampu
 *      memproses `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi`
 *      walaupun keempatnya tidak berbagi superclass yang sama.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mengubah visibilitas method implementasi interface menjadi `protected`
 *      atau `private` -> memicu fatal error PHP *"Access level must be public"*.
 *    - Menyamakan total diskon `Transaksi` hanya dengan `$potonganPromo`, padahal
 *      `hitungNominalDiskon()` pada faktur harus menjumlahkan `$potonganPromo + $potonganPoin`.
 * ============================================================================
 */
// endregion
