<?php
// region HEADER & EDUKASI VERSI 3d20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d20 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d20.php
 * Versi Program : Versi 3d20 (Interface & Strategy Pattern: StrategiPromo)
 *
 * Deskripsi & Evolusi dari Versi 3d10 ke Versi 3d20:
 * Melanjutkan fondasi `abstract class Barang` dan `abstract class Pelanggan`
 * dari Versi 3d10, Versi 3d20 memperkenalkan `interface` dan *Strategy Pattern*:
 * 1. Kontrak `interface StrategiPromo`:
 *    - Mendefinisikan kontrak perilaku murni tanpa properti state:
 *      `getNamaPromo()`, `getDeskripsiPromo()`, dan
 *      `hitungPotonganPromo(array $daftarItem, int $totalTagihan): int`.
 * 2. Empat Implementasi Strategi Konkret (`implements StrategiPromo`):
 *    - `PromoNormal`      : Potongan Rp 0 (harga normal setelah diskon kondisi).
 *    - `PromoJumatBerkah` : Diskon ekstra 10% khusus item kategori "Sembako"
 *                           atau "Minuman" jika total tagihan >= Rp 30.000.
 *    - `PromoHariRaya`    : Potongan langsung Rp 10.000 jika total >= Rp 75.000.
 *    - `PromoBundling`    : Potongan Rp 2.500 per kelipatan 3 unit SKU yang sama.
 * 3. Open-Closed Principle (OCP) pada `Transaksi` & `Kasir`:
 *    - `Transaksi` memegang referensi `StrategiPromo` yang dapat ditukar saat
 *      runtime lewat `terapkanStrategiPromo(StrategiPromo)` sebelum redeem poin.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, LAYAK)
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, Minuman, DISKON 20%)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, DISKON 15%)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Komparasi Singkat dengan C++ (Acuan Dasar):
 * - PHP 8.4 menyediakan kata kunci `interface` dan `implements` secara native
 *   untuk memisahkan kontrak perilaku murni dari pewarisan class (`extends`).
 * - Di C++, tidak ada kata kunci `interface` bawaan; pengembang membuat
 *   *pure virtual class* (semua method `virtual ... = 0;`) lalu mewarisinya
 *   secara publik (`class PromoHariRaya : public StrategiPromo`).
 *
 * Standar Penamaan Internasional (PHP-FIG PSR-1 / PSR-12):
 * - Interface        : PascalCase menggambarkan kontrak (`StrategiPromo`)
 * - Class            : PascalCase kata benda (`PromoNormal`, `PromoJumatBerkah`)
 * - Method/Properti  : camelCase (`terapkanStrategiPromo`, `hitungTotalSetelahPromo`)
 * - Konstanta Class  : UPPER_SNAKE_CASE (`MIN_BELANJA_JUMAT`, `POTONGAN_TETAP`)
 * ============================================================================
 */
// endregion

declare(strict_types=1);

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE & IMPLEMENTASI STRATEGY PATTERN (STRATEGIPROMO)

// FIRST-INTRODUCTION RULE: `interface` di PHP mendefinisikan kontrak method
// publik murni tanpa isi (padanan pure virtual class di C++). Semua method di
// dalam interface wajib bersifat `public` dan tidak memiliki body `{}`.
interface StrategiPromo
{
    public function getNamaPromo(): string;

    public function getDeskripsiPromo(): string;

    /** @param ItemBelanja[] $daftarItem */
    public function hitungPotonganPromo(array $daftarItem, int $totalTagihan): int;
}

// Kata kunci `implements` menandakan kelas ini berjanji memenuhi seluruh method
// yang diminta oleh kontrak `StrategiPromo` (setara `: public StrategiPromo` di C++).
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
    public const MIN_BELANJA_JUMAT = 30000;
    public const PERSEN_DISKON = 10;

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
        if ($totalTagihan < self::MIN_BELANJA_JUMAT) {
            return 0;
        }
        $subtotalEligible = 0;
        foreach ($daftarItem as $item) {
            if (!($item instanceof ItemBelanja)) {
                continue;
            }
            // Gunakan strcasecmp agar pencocokan kategori aman dari perbedaan huruf besar/kecil.
            $kategori = $item->getBarang()->getKategori();
            if (strcasecmp($kategori, "Sembako") === 0 || strcasecmp($kategori, "Minuman") === 0) {
                $subtotalEligible += $item->hitungSubtotal();
            }
        }
        $potongan = intdiv($subtotalEligible * self::PERSEN_DISKON, 100);
        return min($totalTagihan, max(0, $potongan));
    }
}

class PromoHariRaya implements StrategiPromo
{
    public const MIN_BELANJA_HARI_RAYA = 75000;
    public const POTONGAN_TETAP = 10000;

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
        if ($totalTagihan < self::MIN_BELANJA_HARI_RAYA) {
            return 0;
        }
        return min($totalTagihan, self::POTONGAN_TETAP);
    }
}

class PromoBundling implements StrategiPromo
{
    public const KELIPATAN_UNIT = 3;
    public const POTONGAN_PER_PAKET = 2500;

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
            if ($qty >= self::KELIPATAN_UNIT) {
                $totalPotongan += intdiv($qty, self::KELIPATAN_UNIT) * self::POTONGAN_PER_PAKET;
            }
        }
        return min($totalTagihan, max(0, $totalPotongan));
    }
}

// endregion

// region HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA

// Dipertahankan dari Versi 3d10: `abstract class` mencegah `new Barang(...)` langsung.
// Lihat referensi dasar hierarki & abstract method di Program_Kasir_3d10.php Bagian "HIERARKI 1".
abstract class Barang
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

    // Kontrak abstract method wajib diimplementasikan oleh setiap subclass konkret.
    abstract public function isLayakJual(): bool;

    abstract public function hitungHargaJual(): int;

    abstract public function getLabelStatusJual(): string;

    abstract public function getJenisSubclass(): string;

    abstract public function getInfoKhusus(): string;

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
        echo "Kategori        : {$this->kategori}\n";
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
        echo "Kategori        : {$this->kategori}\n";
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

// endregion

// region HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER

abstract class Pelanggan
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
}

class PelangganReguler extends Pelanggan
{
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

// endregion

// region ITEMBELANJA, TRANSAKSI & KASIR CONTROLLER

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
    private const VERSI_PROGRAM   = "Versi 3d20";
    private const namaMahasiswa   = "Budi Santoso";
    private const npmMahasiswa    = "22081010099";
    private const kelasMahasiswa  = "IF-26-PBO";

    private string $noTransaksi;
    private Pelanggan $pelanggan;
    /** @var ItemBelanja[] */
    private array $daftarItem = [];
    // Transaksi bergantung pada kontrak interface StrategiPromo (Loose Coupling), bukan class konkretnya.
    private StrategiPromo $strategiPromo;
    private int $potonganPromo = 0;
    private int $poinDitukar = 0;
    private int $potonganPoin = 0;
    private int $uangBayar = 0;
    private int $poinDidapat = 0;

    public function __construct(string $noTransaksi, Pelanggan $pelanggan)
    {
        $this->noTransaksi = $noTransaksi;
        $this->pelanggan = $pelanggan;
        $this->strategiPromo = new PromoNormal();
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
        $baris = [];
        $baris[] = "Total Belanja         : Rp " . Barang::formatRupiah($this->hitungTotalTagihan());
        $baris[] = "Strategi Promo        : " . $this->strategiPromo->getNamaPromo();
        if ($this->potonganPromo > 0) {
            $baris[] = "Potongan Promo        : -Rp " . Barang::formatRupiah($this->potonganPromo);
            $baris[] = "Total Setelah Promo   : Rp " . Barang::formatRupiah($this->hitungTotalSetelahPromo());
        } else {
            $baris[] = "Potongan Promo        : Rp 0";
        }
        if ($this->poinDitukar > 0) {
            $baris[] = "Redeem Poin ({$this->poinDitukar} pt) : -Rp " . Barang::formatRupiah($this->potonganPoin);
        }
        $baris[] = "Total Tagihan Akhir   : Rp " . Barang::formatRupiah($this->hitungTotalAkhir());
        $baris[] = "Uang Dibayar          : Rp " . Barang::formatRupiah($this->uangBayar);
        $baris[] = "Uang Kembalian        : Rp " . Barang::formatRupiah($this->hitungKembalian());
        $baris[] = "Poin Transaksi Ini    : +" . Barang::formatRupiah($this->poinDidapat) . " poin";
        $baris[] = "Status Pelanggan      : " . $this->pelanggan->getRingkasanStatus();
        return $baris;
    }

    public function getNoTransaksi(): string { return $this->noTransaksi; }
    public function getStrategiPromo(): StrategiPromo { return $this->strategiPromo; }
    public function getPotonganPromo(): int { return $this->potonganPromo; }
    public function getUangBayar(): int { return $this->uangBayar; }
    public function getPoinDitukar(): int { return $this->poinDitukar; }
    public function getPotonganPoin(): int { return $this->potonganPoin; }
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

    // Dynamic dispatch ke implementasi StrategiPromo yang dipilih saat runtime.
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

    public function isPembayaranCukup(): bool
    {
        return count($this->daftarItem) > 0 && $this->uangBayar >= $this->hitungTotalAkhir();
    }

    public function hitungKembalian(): int
    {
        $totalAkhir = $this->hitungTotalAkhir();
        return $this->uangBayar >= $totalAkhir ? ($this->uangBayar - $totalAkhir) : 0;
    }

    public function prosesPelunasan(): void
    {
        if (!$this->isPembayaranCukup()) {
            return;
        }
        foreach ($this->daftarItem as $item) {
            $item->getBarang()->kurangiStok($item->getKuantitas());
        }
        $this->poinDidapat = $this->pelanggan->prosesPoinBelanja($this->hitungTotalAkhir());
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
            echo "   " . $item->getBarang()->getInfoKhusus() . "\n";
        }
        echo str_repeat("-", 82) . "\n";
        foreach ($this->buatRingkasanPembayaran() as $baris) {
            echo $baris . "\n";
        }
        echo str_repeat("=", 82) . "\n";
    }

    // Referensi format ekspor berkas UTF-8: lihat Program_Kasir_3c30.php Bagian "eksporNotaBerkas".
    public function eksporNotaBerkas(string $namaBerkas): void
    {
        $out = [];
        $out[] = "==================================================================================";
        $out[] = "                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN";
        $out[] = "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung";
        $out[] = "==================================================================================";
        $out[] = "No. Transaksi         : {$this->noTransaksi}";
        $out[] = "Waktu Transaksi       : 01/12/2026 11:00 WIB";
        $out[] = "Kasir / Engine        : PBO " . self::VERSI_PROGRAM . " (Interface & Strategy Pattern: StrategiPromo)";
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
            $out[] = "   " . $b->getInfoKhusus();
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

class Kasir
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3d20";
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
    private array $daftarStrategiPromo = [];
    private int $totalPelangganTerlayani = 0;
    private int $totalOmsetShift = 0;
    /** @var string[] */
    private array $antrianToken = [];

    public function __construct(string $prefixTransaksi)
    {
        $this->prefixTransaksi = $prefixTransaksi;
        $this->inisialisasiKatalog();
        $this->inisialisasiPelanggan();
        $this->inisialisasiStrategiPromo();
    }

    // 4 produk baseline Versi 3d20: LAYAK, DISKON 20% (Minuman), DISKON 15%, & TIDAK LAYAK
    private function inisialisasiKatalog(): void
    {
        $this->etalase = [
            new BarangKonsumsi("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30, "20-10-2027"),
            new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "10-12-2026"),
            new BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40, "RUSAK_RINGAN"),
            new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"),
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

    // Daftar strategi promo disimpan polimorfik dalam array StrategiPromo[].
    private function inisialisasiStrategiPromo(): void
    {
        $this->daftarStrategiPromo = [
            new PromoNormal(),
            new PromoJumatBerkah(),
            new PromoHariRaya(),
            new PromoBundling(),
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
        echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3D20)\n";
        echo "        PBO ENGINE: INTERFACE & STRATEGY PATTERN (STRATEGI PROMO)\n";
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
        echo "         Program Kasir 3d20 Selesai Dieksekusi dengan Bersih & Tertib.\n";
        echo "Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        echo "Mahasiswa  : " . self::namaMahasiswa . " | NPM: " . self::npmMahasiswa . " | Kelas: " . self::kelasMahasiswa . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        $this->cetakGarisPemisah("=", 82);
    }

    public function tampilkanDetailKatalog(): void
    {
        echo "\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):\n";
        $this->cetakGarisPemisah("-", 82);
        foreach ($this->etalase as $b) {
            $b->tampilkanDetail();
            $this->cetakGarisPemisah("-", 82);
        }
    }

    public function tampilkanDaftarPelanggan(): void
    {
        echo "\nDAFTAR PELANGGAN TERDAFTAR:\n";
        $this->cetakGarisPemisah("-", 69);
        echo "| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |\n";
        $this->cetakGarisPemisah("-", 69);
        foreach ($this->daftarPelanggan as $i => $p) {
            printf("| %2d ", $i + 1);
            $p->tampilkanInfo();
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
        echo "Masukkan Kode SKU Barang (misal BRG13): ";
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

    // Menampilkan menu strategi promo dan memvalidasi pilihan 1..count($this->daftarStrategiPromo).
    private function tanganiPilihStrategiPromo(Transaksi $trx): bool
    {
        $pilihan = 0;
        $jumlahPromo = count($this->daftarStrategiPromo);
        while (true) {
            echo "\n";
            $this->cetakGarisPemisah("-", 82);
            echo "PILIH STRATEGI PROMO TRANSAKSI:\n";
            for ($i = 0; $i < $jumlahPromo; $i++) {
                $strategi = $this->daftarStrategiPromo[$i];
                printf(
                    "  %d. %-18s - %s\n",
                    $i + 1,
                    $strategi->getNamaPromo(),
                    $strategi->getDeskripsiPromo()
                );
            }
            echo "Pilih Strategi Promo (1-{$jumlahPromo}): ";
            $status = $this->bacaBilanganBulat($pilihan);
            if ($status === self::INPUT_EOF) {
                return false;
            }
            if ($status === self::INPUT_INVALID) {
                echo "[GALAT] Pilihan promo harus berupa angka bulat!\n";
                continue;
            }
            if ($pilihan < 1 || $pilihan > $jumlahPromo) {
                echo "[GALAT] Pilihan promo tidak valid! Masukkan angka 1-{$jumlahPromo}.\n";
                continue;
            }
            $dipilih = $this->daftarStrategiPromo[$pilihan - 1];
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
        if ($pelangganDipilih->getPoin() < PelangganMember::MIN_REDEEM_POIN) {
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
                echo "[GALAT] Poin ditukar tidak boleh melebihi total setelah promo Rp "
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

        if (!$this->tanganiPilihStrategiPromo($trx)) {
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
        $trx->cetakStruk();
        $trx->eksporNotaBerkas("struk_" . $trx->getNoTransaksi() . ".txt");

        return $trx->hitungTotalAkhir();
    }

    public function tampilkanRekapitulasiShift(): void
    {
        echo "\n";
        $this->cetakGarisPemisah("=", 82);
        echo "       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN\n";
        $this->cetakGarisPemisah("=", 82);
        echo "Total Pelanggan Terlayani : {$this->totalPelangganTerlayani} Orang\n";
        echo "Total Omset Penjualan     : Rp " . Barang::formatRupiah($this->totalOmsetShift) . "\n";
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

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program (Versi 3d20):
 *    a. `Kasir` menginisialisasi 4 produk baseline (`BRG13`, `BRG06`, `BRG17`,
 *       `BRG12`), 3 pelanggan, serta daftar 4 objek `StrategiPromo`.
 *    b. Pada setiap sesi transaksi: kasir memilih pelanggan, mengisi keranjang
 *       belanja (via nomor urut, mode cepat 1 unit `[9]`, atau scan SKU `[8]`),
 *       lalu memilih strategi promo (`[1]-[4]`) setelah checkout item (`0`).
 *    c. `Transaksi::terapkanStrategiPromo(...)` memanggil method kontrak
 *       `hitungPotonganPromo($daftarItem, $totalTagihan)` secara polimorfik.
 *    d. Jika pelanggan adalah `PelangganMember` dengan saldo >= 1.000 poin,
 *       redeem poin divalidasi maksimal sebesar `hitungTotalSetelahPromo()`.
 *    e. Pelunasan mengurangi stok, menambah poin member dari `hitungTotalAkhir()`,
 *       mencetak struk ke terminal, dan mengekspor nota resmi `struk_*.txt`.
 *
 * 2. Catatan Teknis & Pembeda Bahasa (`interface` PHP 8.4 vs C++):
 *    - Di PHP 8.4, `interface` dideklarasikan khusus dengan kata kunci `interface`
 *      dan diimplementasikan memakai `implements`. Semua method di dalam
 *      interface wajib bersifat `public` tanpa blok `{}`.
 *    - Di C++, tidak ada kata kunci `interface` terpisah; pengembang memakai
 *      *pure virtual class* (semua method `virtual ... = 0;`) lalu mewarisinya
 *      dengan `: public StrategiPromo`.
 *    - *Strategy Pattern & Open-Closed Principle (OCP)*: `Transaksi` tidak
 *      perlu diubah setiap kali ada event promo baru, karena `Transaksi` hanya
 *      bergantung pada abstraksi `StrategiPromo` (*Loose Coupling*).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mengubah visibilitas method implementasi interface menjadi `private` atau
 *      `protected` -> memicu fatal error *"Access level to ... must be public"*.
 *    - Membandingkan string kategori dengan `===` sensitif huruf besar/kecil
 *      (misalnya `"minuman"` vs `"Minuman"`) -> gunakan `strcasecmp(...)`.
 *    - Membiarkan potongan promo melebihi `totalTagihan` atau mengizinkan
 *      redeem poin melebihi `hitungTotalSetelahPromo()` sehingga total negatif.
 * ============================================================================
 */
// endregion
