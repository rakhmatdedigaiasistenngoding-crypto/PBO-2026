<?php
// region HEADER & DOKUMENTASI VERSI 3f20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f20 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3f20.php
 * Versi Program : Versi 3f20 (Robust Exception Handling: Custom Exception Hierarchy)
 *
 * Deskripsi & Evolusi dari Versi 3f10 ke Versi 3f20:
 * Pada Versi 3e20 dan 3f10, kita sudah memisahkan persistensi ke Repository/DAO
 * CSV serta melindungi input angka dan pembacaan berkas memakai try-catch-finally
 * standar. Namun pesan galat bawaan bahasa belum memahami aturan bisnis toko
 * ritel: ketika stok kurang, barang kedaluwarsa, poin kurang, atau uang bayar
 * kurang, metode bisnis sebelumnya hanya mengembalikan boolean false atau 0
 * tanpa konteks angka yang terstruktur.
 * Pada Versi 3f20, kita membangun Hierarki Custom Exception Domain Kasir:
 * 1. Induk Hierarki:
 *    - `class KasirException extends Exception` (Induk exception khusus domain)
 * 2. 4 Subclass Konkret Pembawa Konteks Domain:
 *    - `StokTidakCukupException`        (kodeBarang, diminta, stokTersedia)
 *    - `BarangTidakLayakJualException`  (kodeBarang, statusKelayakan)
 *    - `PoinTidakCukupException`        (poinDiminta, saldoTersedia)
 *    - `PembayaranKurangException`      (tagihanAkhir, uangDibayar, getKekurangan())
 * 3. Kontrak `throw` di Lapisan Domain (Model) vs Multi-Catch di `Kasir`:
 *    - `Transaksi::tambahItem(...)` melempar `StokTidakCukupException` / `BarangTidakLayakJualException`
 *    - `PelangganMember::redeemPoin(...)` melempar `PoinTidakCukupException`
 *    - `Transaksi::prosesPelunasan(int)` melempar `PembayaranKurangException`
 *    - Controller `Kasir` menangkap masing-masing exception secara spesifik lalu
 *      mencetak format konsisten `[GALAT-<NamaException>] <pesan>`.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, DISKON 20%)
 *    - BRG15 : Sabun Mandi Batang 85 g (BarangRumahTangga, DISKON 15%)
 *    - BRG03 : Gula Pasir Kristal Putih 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - Bayangkan kamu lagi bayar QRIS di aplikasi m-banking atau pesan ojol.
 *   Kalau aplikasi cuma menampilkan "Terjadi Kesalahan Sistem", kamu pasti bingung
 *   salahnya di mana. Sebaliknya, kode error spesifik seperti "Saldo Kurang
 *   Rp 15.200" atau "Poin Belum Mencapai Minimum 1.000" bikin masalahnya langsung
 *   jelas! Itulah fungsi Custom Exception (`KasirException` dan 4 subclass-nya).
 * - Kenapa `throw` ditaruh di Domain (`Transaksi` / `PelangganMember`), sedangkan
 *   `multi-catch` ditaruh di Controller (`Kasir`)? Biar tugasnya rapi: lapisan
 *   bisnis fokus menjaga aturan ("transaksi ini melanggar syarat!"), sedangkan
 *   Controller `Kasir` fokus mengatur cara menampilkan pesan galat ke layar dan
 *   meminta input ulang tanpa bikin program crash.
 *
 * Standar Penamaan Internasional (PHP-FIG PSR-1 / PSR-12):
 * - Exception / Class / Interface : PascalCase dengan akhiran `Exception`
 *   (`KasirException`, `StokTidakCukupException`, `BarangTidakLayakJualException`).
 * - Method / Properti             : camelCase (`prosesPelunasan`, `getKekurangan`).
 * - Konstanta Class               : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `HEADER_CSV`).
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di C++, kita membuat custom exception dengan mewarisi `std::runtime_error`
 *   (contoh: `class StokTidakCukupException : public KasirException`), dan
 *   menangkap tiap tipe memakai blok `catch (const Tipe& e)`.
 * - Di PHP 8.4, custom exception mewarisi `Exception` bawaan PHP dan ditangkap
 *   secara polimorfis memakai `catch (StokTidakCukupException $e)`. PHP bersifat
 *   unchecked (tidak memakai kata kunci `throws` pada tanda tangan method).
 * ============================================================================
 */
// endregion

declare(strict_types=1);

// region MULAI LOGIKA PROGRAM UTAMA

// ============================================================================
// HIERARKI CUSTOM EXCEPTION DOMAIN KASIR (3f20)
// ============================================================================

/**
 * Kelas induk Exception untuk seluruh pelanggaran aturan bisnis kasir.
 */
class KasirException extends Exception
{
    public function __construct(string $pesan)
    {
        parent::__construct($pesan);
    }
}

/**
 * Dilempar saat kuantitas belanja melebihi sisa stok produk yang tersedia.
 */
class StokTidakCukupException extends KasirException
{
    private string $kodeBarang;
    private int $diminta;
    private int $stokTersedia;

    public function __construct(string $kodeBarang, int $diminta, int $stokTersedia, string $pesan)
    {
        parent::__construct($pesan);
        $this->kodeBarang = $kodeBarang;
        $this->diminta = $diminta;
        $this->stokTersedia = $stokTersedia;
    }

    public function getKodeBarang(): string { return $this->kodeBarang; }
    public function getDiminta(): int { return $this->diminta; }
    public function getStokTersedia(): int { return $this->stokTersedia; }
}

/**
 * Dilempar saat produk yang hendak dimasukkan ke keranjang sudah kedaluwarsa,
 * kemasan rusak berat, atau stok nol sehingga dilarang dijual.
 */
class BarangTidakLayakJualException extends KasirException
{
    private string $kodeBarang;
    private string $statusKelayakan;

    public function __construct(string $kodeBarang, string $statusKelayakan, string $pesan)
    {
        parent::__construct($pesan);
        $this->kodeBarang = $kodeBarang;
        $this->statusKelayakan = $statusKelayakan;
    }

    public function getKodeBarang(): string { return $this->kodeBarang; }
    public function getStatusKelayakan(): string { return $this->statusKelayakan; }
}

/**
 * Dilempar saat member mencoba menukar poin di bawah batas minimal atau
 * melebihi saldo poin aktif miliknya.
 */
class PoinTidakCukupException extends KasirException
{
    private int $poinDiminta;
    private int $saldoTersedia;

    public function __construct(int $poinDiminta, int $saldoTersedia, string $pesan)
    {
        parent::__construct($pesan);
        $this->poinDiminta = $poinDiminta;
        $this->saldoTersedia = $saldoTersedia;
    }

    public function getPoinDiminta(): int { return $this->poinDiminta; }
    public function getSaldoTersedia(): int { return $this->saldoTersedia; }
}

/**
 * Dilempar saat uang tunai pembayaran kurang dari total tagihan akhir faktur.
 */
class PembayaranKurangException extends KasirException
{
    private int $tagihanAkhir;
    private int $uangDibayar;

    public function __construct(int $tagihanAkhir, int $uangDibayar, string $pesan)
    {
        parent::__construct($pesan);
        $this->tagihanAkhir = $tagihanAkhir;
        $this->uangDibayar = $uangDibayar;
    }

    public function getTagihanAkhir(): int { return $this->tagihanAkhir; }
    public function getUangDibayar(): int { return $this->uangDibayar; }

    public function getKekurangan(): int
    {
        return max(0, $this->tagihanAkhir - $this->uangDibayar);
    }
}

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

interface Diskonable
{
    public function hitungNominalDiskon(): int;

    public function hitungHargaSetelahDiskon(): int;

    public function getLabelDiskon(): string;
}

interface Cetakable
{
    public function formatTeksCetak(): string;

    public function cetakKeKonsol(): void;
}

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
        // Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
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

    abstract public function isLayakJual(): bool;

    abstract public function hitungHargaJual(): int;

    abstract public function getLabelStatusJual(): string;

    abstract public function getJenisSubclass(): string;

    abstract public function getInfoKhusus(): string;

    abstract public function getNilaiInfoKhususCsv(): string;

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

    public function getNilaiInfoKhususCsv(): string
    {
        return $this->tanggalKadaluarsa;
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
        return $kondisi === "BAIK"
            || $kondisi === "RUSAK_RINGAN"
            || $kondisi === "RUSAK_BERAT";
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

    public function getNilaiInfoKhususCsv(): string
    {
        return $this->kondisiKemasan;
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

    /**
     * Menukar poin member dengan potongan Rupiah (1 poin = Rp 1).
     * Melempar PoinTidakCukupException jika jumlah di bawah minimal atau melebihi saldo.
     *
     * @throws PoinTidakCukupException
     */
    public function redeemPoin(int $jumlahPoin): int
    {
        if ($jumlahPoin < self::MIN_REDEEM_POIN) {
            throw new PoinTidakCukupException(
                $jumlahPoin,
                $this->poin,
                "Penukaran minimal " . Barang::formatRupiah(self::MIN_REDEEM_POIN)
                . " poin (diminta: " . Barang::formatRupiah($jumlahPoin)
                . " poin, saldo Anda: " . Barang::formatRupiah($this->poin) . " poin)."
            );
        }
        if ($jumlahPoin > $this->poin) {
            throw new PoinTidakCukupException(
                $jumlahPoin,
                $this->poin,
                "Saldo poin tidak mencukupi (diminta: " . Barang::formatRupiah($jumlahPoin)
                . " poin, saldo Anda: " . Barang::formatRupiah($this->poin) . " poin)."
            );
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
// ITEMBELANJA & TRANSAKSI (MULTIPLE INTERFACES + CUSTOM EXCEPTIONS)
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
        return $this->barang->getNama() . " x " . $this->kuantitas
            . " = Rp " . Barang::formatRupiah($this->hitungSubtotal());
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
    private const VERSI_PROGRAM   = "Versi 3f20";
    private const namaMahasiswa   = "Budi Santoso";
    private const npmMahasiswa    = "22081010099";
    private const kelasMahasiswa  = "IF-26-PBO";
    public const WAKTU_TRANSAKSI_DEFAULT = "01/12/2026 11:00 WIB";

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
    public static function cariBarangByKode(?string $kodeBarang, array $etalase): ?Barang
    {
        if ($kodeBarang === null) {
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
    /** @return ItemBelanja[] */
    public function getDaftarItem(): array { return $this->daftarItem; }
    public function getStrategiPromo(): StrategiPromo { return $this->strategiPromo; }
    public function getPotonganPromo(): int { return $this->potonganPromo; }
    public function getPoinDitukar(): int { return $this->poinDitukar; }
    public function getPotonganPoin(): int { return $this->potonganPoin; }
    public function getUangBayar(): int { return $this->uangBayar; }
    public function getPoinDidapat(): int { return $this->poinDidapat; }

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

    /**
     * Menambahkan produk ke keranjang sambil menegakkan aturan bisnis melalui
     * Custom Exception (`BarangTidakLayakJualException` & `StokTidakCukupException`).
     *
     * @throws StokTidakCukupException
     * @throws BarangTidakLayakJualException
     */
    public function tambahItem(?Barang $barang, int $kuantitas = 1): bool
    {
        if ($barang === null || $kuantitas <= 0) {
            return false;
        }
        if (!$barang->isLayakJual()) {
            throw new BarangTidakLayakJualException(
                $barang->getKode(),
                $barang->getLabelStatusJual(),
                "Produk [" . $barang->getKode() . " - " . $barang->getNama()
                . "] berstatus " . $barang->getLabelStatusJual() . " dan dilarang dijual!"
            );
        }
        $totalQtyBarangIni = $kuantitas + $this->hitungQtyDiKeranjang($barang);
        if (!$barang->isStokCukup($totalQtyBarangIni)) {
            throw new StokTidakCukupException(
                $barang->getKode(),
                $totalQtyBarangIni,
                $barang->getStok(),
                "Stok [" . $barang->getKode() . " - " . $barang->getNama()
                . "] tidak mencukupi (diminta: {$totalQtyBarangIni}"
                . ", stok tersedia: " . $barang->getStok() . ")."
            );
        }
        $this->daftarItem[] = new ItemBelanja($barang, $kuantitas);
        return true;
    }

    /**
     * @param Barang[] $etalase
     * @throws StokTidakCukupException
     * @throws BarangTidakLayakJualException
     */
    public function tambahItemByKode(string $kodeBarang, int $kuantitas, array $etalase): bool
    {
        $target = self::cariBarangByKode($kodeBarang, $etalase);
        if ($target === null) {
            return false;
        }
        return $this->tambahItem($target, $kuantitas);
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

    /** @throws PoinTidakCukupException */
    public function terapkanRedeemPoin(int $jumlahPoin): int
    {
        if (!($this->pelanggan instanceof PelangganMember)) {
            return 0;
        }
        if ($jumlahPoin === 0) {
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

    /**
     * Memvalidasi kecukupan pembayaran sebelum memotong stok dan menambah poin.
     * Melempar PembayaranKurangException jika uang dibayar lebih kecil dari tagihan akhir.
     *
     * @throws PembayaranKurangException
     */
    public function prosesPelunasan(int $uangDibayar): void
    {
        if (count($this->daftarItem) === 0) {
            return;
        }
        $totalAkhir = $this->hitungTotalAkhir();
        if ($uangDibayar < $totalAkhir) {
            $kekurangan = $totalAkhir - $uangDibayar;
            throw new PembayaranKurangException(
                $totalAkhir,
                $uangDibayar,
                "Uang dibayar Rp " . Barang::formatRupiah($uangDibayar)
                . " kurang Rp " . Barang::formatRupiah($kekurangan)
                . " dari tagihan Rp " . Barang::formatRupiah($totalAkhir) . "!"
            );
        }
        $this->uangBayar = $uangDibayar;
        foreach ($this->daftarItem as $item) {
            $item->getBarang()->kurangiStok($item->getKuantitas());
        }
        if ($this->pelanggan !== null) {
            $this->poinDidapat = $this->pelanggan->prosesPoinBelanja($totalAkhir);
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
        echo "Waktu Transaksi       : " . self::WAKTU_TRANSAKSI_DEFAULT . "\n";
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
            "Waktu Transaksi       : " . self::WAKTU_TRANSAKSI_DEFAULT,
            "Kasir / Engine        : PBO " . self::VERSI_PROGRAM . " (Custom Exception Hierarchy: KasirException)",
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
// LAPISAN PERSISTENCE: REPOSITORY MASTER & DAO RIWAYAT (TRY-CATCH-FINALLY)
// ============================================================================

interface BarangRepository
{
    /** @return Barang[] */
    public function muatSemua(): array;

    /** @param Barang[] $daftarBarang */
    public function simpanSemua(array $daftarBarang): void;
}

interface PelangganRepository
{
    /** @return Pelanggan[] */
    public function muatSemua(): array;

    /** @param Pelanggan[] $daftarPelanggan */
    public function simpanSemua(array $daftarPelanggan): void;
}

interface TransaksiDao
{
    public function simpanTransaksi(Transaksi $trx): void;

    public function hitungJumlahTransaksiTersimpan(): int;

    /** @return string[] */
    public function muatRingkasanRiwayat(): array;
}

class CsvBarangRepository implements BarangRepository
{
    private const HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";
    private string $pathCsv;

    public function __construct(string $pathCsv = "katalog_3f20.csv")
    {
        $bersih = trim($pathCsv);
        $this->pathCsv = ($bersih !== "") ? $bersih : "katalog_3f20.csv";
    }

    /** @return Barang[] */
    private function buatSeedAwal(): array
    {
        return [
            new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "05-12-2026"),
            new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"),
            new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "18-11-2027"),
            new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"),
        ];
    }

    private static function bersihkanTeksCsv(?string $teks): string
    {
        return ($teks === null) ? "" : trim(str_replace(";", ",", $teks));
    }

    /** @throws InvalidArgumentException */
    private static function parseIntKetat(string $nilai): int
    {
        $bersih = trim($nilai);
        if (preg_match('/^[+-]?\d+$/', $bersih) !== 1) {
            throw new InvalidArgumentException("Angka tidak valid: {$bersih}");
        }
        return (int)$bersih;
    }

    /** @return Barang[] */
    public function muatSemua(): array
    {
        clearstatcache(true, $this->pathCsv);
        if (!file_exists($this->pathCsv) || (int)@filesize($this->pathCsv) === 0) {
            $seed = $this->buatSeedAwal();
            try {
                $this->simpanSemua($seed);
                echo "[RECOVERY] Berkas '{$this->pathCsv}' belum ada; seed 4 produk baseline dibuat.\n";
            } finally {
                echo "[FINALLY] Sumber daya pembaca katalog '{$this->pathCsv}' ditutup dengan aman.\n";
            }
            return $seed;
        }

        $hasil = [];
        $pembaca = null;
        $nomorBaris = 0;
        try {
            $pembaca = @fopen($this->pathCsv, "rb");
            if ($pembaca === false) {
                throw new RuntimeException("Tidak dapat membuka berkas.");
            }
            $barisPertama = true;
            while (($baris = fgets($pembaca)) !== false) {
                if ($barisPertama) {
                    if (str_starts_with($baris, "\xEF\xBB\xBF")) {
                        $baris = substr($baris, 3);
                    }
                    $barisPertama = false;
                }
                $bersih = trim($baris);
                if ($bersih === "") {
                    continue;
                }
                $nomorBaris++;
                if (str_starts_with($bersih, "kode;")) {
                    continue;
                }
                $kolom = explode(";", $bersih);
                if (count($kolom) < 7) {
                    echo "[CSV-WARN] Baris #{$nomorBaris} pada '{$this->pathCsv}' dilewati (kolom kurang dari 7): {$bersih}\n";
                    continue;
                }
                $kode = trim($kolom[0]);
                $nama = trim($kolom[1]);
                $kategori = trim($kolom[2]);
                try {
                    $harga = self::parseIntKetat($kolom[3]);
                    $stok = self::parseIntKetat($kolom[4]);
                } catch (InvalidArgumentException) {
                    echo "[CSV-WARN] Baris #{$nomorBaris} pada '{$this->pathCsv}' dilewati (angka harga/stok tidak valid): {$bersih}\n";
                    continue;
                }
                $jenisSubclass = trim($kolom[5]);
                $infoKhusus = trim($kolom[6]);

                if (strcasecmp($jenisSubclass, "BarangRumahTangga") === 0
                    || strcasecmp($jenisSubclass, "RUMAH_TANGGA") === 0) {
                    $hasil[] = new BarangRumahTangga($kode, $nama, $kategori, $harga, $stok, $infoKhusus);
                } else {
                    $hasil[] = new BarangKonsumsi($kode, $nama, $kategori, $harga, $stok, $infoKhusus);
                }
            }
        } catch (Throwable $e) {
            echo "[RECOVERY] Gagal membaca '{$this->pathCsv}' (" . $e->getMessage() . "); memuat seed awal.\n";
            return $this->buatSeedAwal();
        } finally {
            if (is_resource($pembaca)) {
                if (@fclose($pembaca)) {
                    echo "[FINALLY] Aliran pembaca katalog '{$this->pathCsv}' ditutup aman.\n";
                } else {
                    echo "[CSV-WARN] Gagal menutup aliran pembaca '{$this->pathCsv}'.\n";
                }
            }
        }

        if (count($hasil) === 0) {
            $seed = $this->buatSeedAwal();
            $this->simpanSemua($seed);
            echo "[RECOVERY] Tidak ada baris valid di '{$this->pathCsv}'; seed awal dipulihkan.\n";
            return $seed;
        }
        return $hasil;
    }

    /** @param Barang[] $daftarBarang */
    public function simpanSemua(array $daftarBarang): void
    {
        $baris = [self::HEADER_CSV];
        foreach ($daftarBarang as $b) {
            if (!($b instanceof Barang)) {
                continue;
            }
            $baris[] = self::bersihkanTeksCsv($b->getKode()) . ";"
                . self::bersihkanTeksCsv($b->getNama()) . ";"
                . self::bersihkanTeksCsv($b->getKategori()) . ";"
                . $b->getHarga() . ";"
                . $b->getStok() . ";"
                . self::bersihkanTeksCsv($b->getJenisSubclass()) . ";"
                . self::bersihkanTeksCsv($b->getNilaiInfoKhususCsv());
        }
        $tulis = @file_put_contents($this->pathCsv, implode("\n", $baris) . "\n");
        if ($tulis === false) {
            echo "[PERINGATAN] Gagal menyimpan katalog ke '{$this->pathCsv}'.\n";
        }
    }
}

class CsvPelangganRepository implements PelangganRepository
{
    private const HEADER_CSV = "id;nama;tipe;no_member;poin";
    private string $pathCsv;

    public function __construct(string $pathCsv = "pelanggan_3f20.csv")
    {
        $bersih = trim($pathCsv);
        $this->pathCsv = ($bersih !== "") ? $bersih : "pelanggan_3f20.csv";
    }

    /** @return Pelanggan[] */
    private function buatSeedAwal(): array
    {
        return [
            new PelangganReguler("PLG-01", "Ibu Sari"),
            new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
            new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0),
        ];
    }

    private static function bersihkanTeksCsv(?string $teks): string
    {
        return ($teks === null) ? "" : trim(str_replace(";", ",", $teks));
    }

    /** @throws InvalidArgumentException */
    private static function parseIntKetat(string $nilai): int
    {
        $bersih = trim($nilai);
        if (preg_match('/^[+-]?\d+$/', $bersih) !== 1) {
            throw new InvalidArgumentException("Angka tidak valid: {$bersih}");
        }
        return (int)$bersih;
    }

    /** @return Pelanggan[] */
    public function muatSemua(): array
    {
        clearstatcache(true, $this->pathCsv);
        if (!file_exists($this->pathCsv) || (int)@filesize($this->pathCsv) === 0) {
            $seed = $this->buatSeedAwal();
            $this->simpanSemua($seed);
            echo "[RECOVERY] Berkas '{$this->pathCsv}' belum ada; seed 3 pelanggan dibuat.\n";
            return $seed;
        }

        $hasil = [];
        $pembaca = null;
        $nomorBaris = 0;
        try {
            $pembaca = @fopen($this->pathCsv, "rb");
            if ($pembaca === false) {
                throw new RuntimeException("Tidak dapat membuka berkas.");
            }
            $barisPertama = true;
            while (($baris = fgets($pembaca)) !== false) {
                if ($barisPertama) {
                    if (str_starts_with($baris, "\xEF\xBB\xBF")) {
                        $baris = substr($baris, 3);
                    }
                    $barisPertama = false;
                }
                $bersih = trim($baris);
                if ($bersih === "") {
                    continue;
                }
                $nomorBaris++;
                if (str_starts_with($bersih, "id;")) {
                    continue;
                }
                $kolom = explode(";", $bersih);
                if (count($kolom) < 5) {
                    echo "[CSV-WARN] Baris #{$nomorBaris} pada '{$this->pathCsv}' dilewati (kolom kurang dari 5).\n";
                    continue;
                }
                $id = trim($kolom[0]);
                $nama = trim($kolom[1]);
                $tipe = trim($kolom[2]);
                $noMember = trim($kolom[3]);
                try {
                    $poin = self::parseIntKetat($kolom[4]);
                } catch (InvalidArgumentException) {
                    echo "[CSV-WARN] Baris #{$nomorBaris} pada '{$this->pathCsv}' memiliki poin tidak valid; diset 0.\n";
                    $poin = 0;
                }

                if (strcasecmp($tipe, "Member") === 0) {
                    $hasil[] = new PelangganMember($id, $nama, $noMember, $poin);
                } else {
                    $hasil[] = new PelangganReguler($id, $nama);
                }
            }
        } catch (Throwable) {
            echo "[RECOVERY] Gagal membaca '{$this->pathCsv}', memuat seed awal.\n";
            return $this->buatSeedAwal();
        } finally {
            if (is_resource($pembaca)) {
                if (!@fclose($pembaca)) {
                    echo "[CSV-WARN] Gagal menutup aliran pembaca '{$this->pathCsv}'.\n";
                }
            }
        }

        if (count($hasil) === 0) {
            $seed = $this->buatSeedAwal();
            $this->simpanSemua($seed);
            echo "[RECOVERY] Tidak ada data pelanggan valid; seed awal dipulihkan.\n";
            return $seed;
        }
        return $hasil;
    }

    /** @param Pelanggan[] $daftarPelanggan */
    public function simpanSemua(array $daftarPelanggan): void
    {
        $baris = [self::HEADER_CSV];
        foreach ($daftarPelanggan as $p) {
            if (!($p instanceof Pelanggan)) {
                continue;
            }
            $noMember = "-";
            $poin = 0;
            if ($p instanceof PelangganMember) {
                $noMember = $p->getNoMember();
                $poin = $p->getPoin();
            }
            $baris[] = self::bersihkanTeksCsv($p->getIdPelanggan()) . ";"
                . self::bersihkanTeksCsv($p->getNamaPelanggan()) . ";"
                . self::bersihkanTeksCsv($p->getJenisPelanggan()) . ";"
                . self::bersihkanTeksCsv($noMember) . ";"
                . $poin;
        }
        $tulis = @file_put_contents($this->pathCsv, implode("\n", $baris) . "\n");
        if ($tulis === false) {
            echo "[PERINGATAN] Gagal menyimpan data pelanggan ke '{$this->pathCsv}'.\n";
        }
    }
}

class CsvTransaksiDao implements TransaksiDao
{
    private const HEADER_RIWAYAT_CSV =
        "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;"
        . "potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat";
    private const HEADER_DETAIL_CSV =
        "no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal";

    private string $pathHeaderCsv;
    private string $pathDetailCsv;

    public function __construct(
        string $pathHeaderCsv = "riwayat_transaksi_3f20.csv",
        string $pathDetailCsv = "detail_item_3f20.csv"
    ) {
        $hdrBersih = trim($pathHeaderCsv);
        $detBersih = trim($pathDetailCsv);
        $this->pathHeaderCsv = ($hdrBersih !== "") ? $hdrBersih : "riwayat_transaksi_3f20.csv";
        $this->pathDetailCsv = ($detBersih !== "") ? $detBersih : "detail_item_3f20.csv";
    }

    private static function bersihkanTeksCsv(?string $teks): string
    {
        return ($teks === null) ? "" : trim(str_replace(";", ",", $teks));
    }

    private static function parseIntAman(string $nilai, int $nilaiBawaan): int
    {
        $bersih = trim($nilai);
        return (preg_match('/^[+-]?\d+$/', $bersih) === 1) ? (int)$bersih : $nilaiBawaan;
    }

    private function perluTulisHeader(string $pathBerkas): bool
    {
        clearstatcache(true, $pathBerkas);
        return !file_exists($pathBerkas) || (int)@filesize($pathBerkas) === 0;
    }

    public function simpanTransaksi(Transaksi $trx): void
    {
        $headerBaru = $this->perluTulisHeader($this->pathHeaderCsv);
        $detailBaru = $this->perluTulisHeader($this->pathDetailCsv);

        $p = $trx->getPelanggan();
        $idPelanggan = ($p !== null) ? $p->getIdPelanggan() : "-";
        $namaPelanggan = ($p !== null) ? $p->getNamaPelanggan() : "-";
        $namaPromo = $trx->getStrategiPromo()->getNamaPromo();

        $outHdr = [];
        if ($headerBaru) {
            $outHdr[] = self::HEADER_RIWAYAT_CSV;
        }
        $outHdr[] = self::bersihkanTeksCsv($trx->getNoTransaksi()) . ";"
            . self::bersihkanTeksCsv(Transaksi::WAKTU_TRANSAKSI_DEFAULT) . ";"
            . self::bersihkanTeksCsv($idPelanggan) . ";"
            . self::bersihkanTeksCsv($namaPelanggan) . ";"
            . $trx->hitungTotalTagihan() . ";"
            . self::bersihkanTeksCsv($namaPromo) . ";"
            . $trx->getPotonganPromo() . ";"
            . $trx->getPoinDitukar() . ";"
            . $trx->getPotonganPoin() . ";"
            . $trx->hitungTotalAkhir() . ";"
            . $trx->getUangBayar() . ";"
            . $trx->hitungKembalian() . ";"
            . $trx->getPoinDidapat();

        if (@file_put_contents($this->pathHeaderCsv, implode("\n", $outHdr) . "\n", FILE_APPEND) === false) {
            echo "[PERINGATAN] Gagal menulis header transaksi ke '{$this->pathHeaderCsv}'.\n";
            return;
        }

        $outDet = [];
        if ($detailBaru) {
            $outDet[] = self::HEADER_DETAIL_CSV;
        }
        $jumlahBarisDetail = 0;
        foreach ($trx->getDaftarItem() as $item) {
            if (!($item instanceof ItemBelanja)) {
                continue;
            }
            $b = $item->getBarang();
            $outDet[] = self::bersihkanTeksCsv($trx->getNoTransaksi()) . ";"
                . self::bersihkanTeksCsv($b->getKode()) . ";"
                . self::bersihkanTeksCsv($b->getNama()) . ";"
                . $item->getKuantitas() . ";"
                . $b->hitungHargaJual() . ";"
                . $item->hitungSubtotal();
            $jumlahBarisDetail++;
        }

        if (@file_put_contents($this->pathDetailCsv, implode("\n", $outDet) . "\n", FILE_APPEND) === false) {
            echo "[PERINGATAN] Gagal menulis detail item ke '{$this->pathDetailCsv}'.\n";
            return;
        }

        echo "[DAO] Transaksi " . $trx->getNoTransaksi()
            . " ({$jumlahBarisDetail} baris detail) disimpan ke "
            . "{$this->pathHeaderCsv} & {$this->pathDetailCsv}.\n";
    }

    public function hitungJumlahTransaksiTersimpan(): int
    {
        clearstatcache(true, $this->pathHeaderCsv);
        if (!file_exists($this->pathHeaderCsv) || (int)@filesize($this->pathHeaderCsv) === 0) {
            return 0;
        }
        $isi = @file_get_contents($this->pathHeaderCsv);
        if ($isi === false) {
            return 0;
        }
        $jumlah = 0;
        $barisList = preg_split('/\r?\n/', $isi);
        if (is_array($barisList)) {
            foreach ($barisList as $idx => $baris) {
                if ($idx === 0 && str_starts_with($baris, "\xEF\xBB\xBF")) {
                    $baris = substr($baris, 3);
                }
                $bersih = trim($baris);
                if ($bersih === "" || str_starts_with($bersih, "no_transaksi;")) {
                    continue;
                }
                $jumlah++;
            }
        }
        return $jumlah;
    }

    /** @return string[] */
    public function muatRingkasanRiwayat(): array
    {
        $ringkasan = [];
        clearstatcache(true, $this->pathHeaderCsv);
        if (!file_exists($this->pathHeaderCsv) || (int)@filesize($this->pathHeaderCsv) === 0) {
            return $ringkasan;
        }
        $isi = @file_get_contents($this->pathHeaderCsv);
        if ($isi === false) {
            echo "[PERINGATAN] Gagal memuat riwayat dari '{$this->pathHeaderCsv}'.\n";
            return $ringkasan;
        }
        $barisList = preg_split('/\r?\n/', $isi);
        if (is_array($barisList)) {
            foreach ($barisList as $idx => $baris) {
                if ($idx === 0 && str_starts_with($baris, "\xEF\xBB\xBF")) {
                    $baris = substr($baris, 3);
                }
                $bersih = trim($baris);
                if ($bersih === "" || str_starts_with($bersih, "no_transaksi;")) {
                    continue;
                }
                $kolom = explode(";", $bersih);
                if (count($kolom) < 13) {
                    continue;
                }
                $noTrx = trim($kolom[0]);
                $waktu = trim($kolom[1]);
                $idPlg = trim($kolom[2]);
                $namaPlg = trim($kolom[3]);
                $namaPromo = trim($kolom[5]);
                $potPromo = self::parseIntAman($kolom[6], 0);
                $poinTukar = self::parseIntAman($kolom[7], 0);
                $totalAkhir = self::parseIntAman($kolom[9], 0);
                $poinDapat = self::parseIntAman($kolom[12], 0);

                $ringkasan[] = "[{$noTrx} | {$waktu}] {$namaPlg} ({$idPlg})"
                    . " | Akhir: Rp " . Barang::formatRupiah($totalAkhir)
                    . " | Promo: {$namaPromo} (-Rp " . Barang::formatRupiah($potPromo) . ")"
                    . " | Redeem: {$poinTukar} pt | Poin: +{$poinDapat}";
            }
        }
        return $ringkasan;
    }
}

// ============================================================================
// KASIR CONTROLLER (MULTI-CATCH CUSTOM EXCEPTION + REPOSITORY + DAO)
// ============================================================================

class Kasir
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3f20";
    private const namaMahasiswa   = "Budi Santoso";
    private const npmMahasiswa    = "22081010099";
    private const kelasMahasiswa  = "IF-26-PBO";

    private const INPUT_VALID   = 1;
    private const INPUT_INVALID = 0;
    private const INPUT_EOF     = -1;

    private string $prefixTransaksi;
    private BarangRepository $barangRepo;
    private PelangganRepository $pelangganRepo;
    private TransaksiDao $transaksiDao;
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

    public function __construct(
        string $prefixTransaksi,
        ?BarangRepository $barangRepo = null,
        ?PelangganRepository $pelangganRepo = null,
        ?TransaksiDao $transaksiDao = null
    ) {
        $this->prefixTransaksi = $prefixTransaksi;
        $this->barangRepo = $barangRepo ?? new CsvBarangRepository();
        $this->pelangganRepo = $pelangganRepo ?? new CsvPelangganRepository();
        $this->transaksiDao = $transaksiDao ?? new CsvTransaksiDao();
        $this->etalase = $this->barangRepo->muatSemua();
        $this->daftarPelanggan = $this->pelangganRepo->muatSemua();
        $this->inisialisasiPromo();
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

    public function cetakDokumenCetakable(?Cetakable $objekCetak): void
    {
        if ($objekCetak !== null) {
            $objekCetak->cetakKeKonsol();
        }
    }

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

    /**
     * Membaca bilangan bulat dengan try-catch agar input huruf atau simbol
     * tidak menyebabkan crash (fondasi dari Versi 3f10).
     */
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
        try {
            if (preg_match('/^[+-]?\d+$/', $teks) !== 1) {
                throw new InvalidArgumentException("Bukan bilangan bulat: {$teks}");
            }
            $hasil = (int)$teks;
            return self::INPUT_VALID;
        } catch (InvalidArgumentException) {
            $this->antrianToken = [];
            return self::INPUT_INVALID;
        }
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
        echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f20)\n";
        echo "       PBO ENGINE: CUSTOM EXCEPTION HIERARCHY (KASIREXCEPTION & SUBCLASS)\n";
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
        $jumlahTersimpan = $this->transaksiDao->hitungJumlahTransaksiTersimpan();
        echo "[DAO INIT] Jumlah transaksi tersimpan di disk: {$jumlahTersimpan}"
            . " | Nomor nota berikutnya: " . $this->buatNomorTransaksi($jumlahTersimpan + 1) . "\n";
    }

    public function tampilkanFooterProgram(): void
    {
        $this->cetakGarisPemisah("=", 82);
        echo "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
        echo "         Program Kasir 3f20 Selesai Dieksekusi dengan Bersih & Tertib.\n";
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

    /**
     * Menangkap Custom Exception secara spesifik (multi-catch) dari `Transaksi::tambahItem`.
     */
    private function tambahKeTransaksiDenganGuard(Transaksi $trx, Barang $target, int $qty, string $prefixOk): bool
    {
        try {
            if ($trx->tambahItem($target, $qty)) {
                echo "[OK] {$prefixOk}{$qty} unit [" . $target->getNama() . "] @ Rp "
                    . Barang::formatRupiah($target->hitungHargaJual())
                    . " berhasil dimasukkan ke keranjang belanja.\n";
                return true;
            }
            return false;
        } catch (BarangTidakLayakJualException $e) {
            echo "[GALAT-BarangTidakLayakJualException] " . $e->getMessage() . "\n";
            return false;
        } catch (StokTidakCukupException $e) {
            echo "[GALAT-StokTidakCukupException] " . $e->getMessage() . "\n";
            return false;
        }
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
        echo "Masukkan Kode SKU Barang (misal BRG06): ";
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
            $this->tambahKeTransaksiDenganGuard($trx, $target, 1, "(Scan SKU " . $target->getKode() . ") ");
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
        $pilihanPromo = 0;
        while (true) {
            echo "\n";
            $this->cetakGarisPemisah("-", 82);
            echo "PILIH STRATEGI PROMO TRANSAKSI:\n";
            foreach ($this->daftarPromo as $i => $p) {
                printf("  %d. %-19s - %s\n", $i + 1, $p->getNamaPromo(), $p->getDeskripsiPromo());
            }
            echo "Pilih Strategi Promo (1-" . count($this->daftarPromo) . "): ";
            $statusPromo = $this->bacaBilanganBulat($pilihanPromo);
            if ($statusPromo === self::INPUT_EOF) {
                return false;
            }
            if ($statusPromo === self::INPUT_INVALID || $pilihanPromo < 1 || $pilihanPromo > count($this->daftarPromo)) {
                echo "[GALAT] Pilihan promo tidak valid! Masukkan angka 1-" . count($this->daftarPromo) . ".\n";
                continue;
            }
            $dipilih = $this->daftarPromo[$pilihanPromo - 1];
            $potongan = $trx->terapkanStrategiPromo($dipilih);
            echo "[PROMO] " . $dipilih->getNamaPromo() . " diterapkan: -Rp "
                . Barang::formatRupiah($potongan)
                . ". Total setelah promo: Rp " . Barang::formatRupiah($trx->hitungTotalSetelahPromo()) . "\n";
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
            echo "\n[REDEEM POIN] Saldo Anda " . Barang::formatRupiah($pelangganDipilih->getPoin())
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
            if ($jmlPoin > $trx->hitungTotalSetelahPromo()) {
                echo "[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
                    . Barang::formatRupiah($trx->hitungTotalSetelahPromo()) . "!\n";
                continue;
            }
            try {
                $potongan = $trx->terapkanRedeemPoin($jmlPoin);
                echo "[OK] Berhasil menukar " . Barang::formatRupiah($jmlPoin)
                    . " poin (-Rp " . Barang::formatRupiah($potongan)
                    . "). Total tagihan akhir: Rp " . Barang::formatRupiah($trx->hitungTotalAkhir()) . "\n";
                return true;
            } catch (PoinTidakCukupException $e) {
                echo "[GALAT-PoinTidakCukupException] " . $e->getMessage() . "\n";
            }
        }
    }

    public function prosesSatuPelanggan(int $noUrutTransaksi): int
    {
        $kodeNota = $this->buatNomorTransaksi($noUrutTransaksi);
        echo "\n>>> MEMULAI TRANSAKSI KONSUMEN #{$noUrutTransaksi} [{$kodeNota}] <<<\n";
        $pelangganDipilih = $this->pilihPelanggan();
        if ($pelangganDipilih === null) {
            return 0;
        }
        echo "[INFO] Melayani: " . $pelangganDipilih->formatTeksCetak() . "\n";

        $trx = new Transaksi($kodeNota, $pelangganDipilih);
        $pilihan = 0;

        while (true) {
            $this->tampilkanTabelEtalase();
            echo "Pilih Nomor Barang (1-" . count($this->etalase)
                . "), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ";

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
                $this->tambahKeTransaksiDenganGuard($trx, $target, 1, "");
                continue;
            }

            $qty = 0;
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

        $bayar = 0;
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

            try {
                $trx->prosesPelunasan($bayar);
                break;
            } catch (PembayaranKurangException $e) {
                echo "[GALAT-PembayaranKurangException] " . $e->getMessage() . "\n";
            }
        }

        $this->riwayatTransaksi[] = $trx;
        $this->cetakDokumenCetakable($trx);
        $trx->eksporNotaBerkas("struk_" . $trx->getNoTransaksi() . ".txt");

        // Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
        $this->barangRepo->simpanSemua($this->etalase);
        $this->pelangganRepo->simpanSemua($this->daftarPelanggan);
        $this->transaksiDao->simpanTransaksi($trx);

        return $trx->hitungTotalAkhir();
    }

    public function tampilkanRekapitulasiShift(): void
    {
        echo "\n";
        $this->cetakGarisPemisah("=", 82);
        echo "   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO RIWAYAT TRANSAKSI\n";
        $this->cetakGarisPemisah("=", 82);
        echo "Total Pelanggan Terlayani : {$this->totalPelangganTerlayani} Orang\n";
        echo "Total Omset Penjualan     : Rp " . Barang::formatRupiah($this->totalOmsetShift) . "\n";

        echo "\nRINGKASAN TRANSAKSI SHIFT AKTIF:\n";
        $totalDiskonShift = 0;
        foreach ($this->riwayatTransaksi as $t) {
            echo " - " . $t->formatTeksCetak() . "\n";
            $totalDiskonShift += $t->hitungNominalDiskon();
        }
        echo "Total Diskon Transaksi Shift   : Rp " . Barang::formatRupiah($totalDiskonShift) . "\n";
        echo "Potensi Diskon Unit Etalase    : Rp " . Barang::formatRupiah($this->hitungTotalPotensiDiskonEtalase()) . "\n";

        $historiTersimpan = $this->transaksiDao->muatRingkasanRiwayat();
        echo "\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO (" . count($historiTersimpan) . " Faktur):\n";
        foreach ($historiTersimpan as $barisRiwayat) {
            echo " * {$barisRiwayat}\n";
        }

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
            $noUrutBerikutnya = $this->transaksiDao->hitungJumlahTransaksiTersimpan() + 1;
            $this->totalPelangganTerlayani++;
            $this->totalOmsetShift += $this->prosesSatuPelanggan($noUrutBerikutnya);
        } while ($this->konfirmasiLanjutSesi());
        $this->tampilkanRekapitulasiShift();
        $this->tampilkanFooterProgram();
    }
}

function main(): void
{
    $barangRepo = new CsvBarangRepository("katalog_3f20.csv");
    $pelangganRepo = new CsvPelangganRepository("pelanggan_3f20.csv");
    $transaksiDao = new CsvTransaksiDao("riwayat_transaksi_3f20.csv", "detail_item_3f20.csv");
    $kasir = new Kasir("TRX261201-", $barangRepo, $pelangganRepo, $transaksiDao);
    $kasir->jalankanShift();
}

main();
// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa Hierarki `KasirException` Mewarisi `Exception` Bawaan PHP?
 *    - Mewarisi `Exception` membuat seluruh error domain dapat dibedakan secara
 *      jelas dari error fatal/runtime (`Error`), serta dapat membawa atribut
 *      konteks numerik seperti `getStokTersedia()` dan `getKekurangan()`.
 *    - Catatan `@throws` pada DocBlock juga mendokumentasikan kontrak exception
 *      untuk IDE dan alat analisis statis (PHPStan/Psalm).
 *
 * 2. Pemisahan Tanggung Jawab (Throw di Model, Catch di Controller):
 *    - Model (`Transaksi`, `PelangganMember`) tidak memanggil `echo` untuk
 *      galat bisnis. Ia hanya melempar objek exception berisi data numerik.
 *    - Controller (`Kasir`) menangkap tiap subclass lewat blok multi-catch
 *      spesifik dan mencetak format seragam `[GALAT-<NamaException>] <pesan>`.
 *
 * 3. Kolaborasi Custom Exception (Bisnis) & Standard Try-Catch-Finally (I/O):
 *    - `CsvBarangRepository::muatSemua()` mempertahankan pola `try-catch-finally`
 *      eksplisit memakai `fopen` / `fclose` untuk memulihkan berkas yang hilang
 *      (`[RECOVERY]`), melewati baris CSV korup (`[CSV-WARN]`), serta menjamin
 *      stream pembaca ditutup aman (`[FINALLY]`).
 *    - `bacaBilanganBulat()` memakai `try-catch` agar masukan teks liar seperti
 *      `"abc"` tidak menghentikan sesi kasir.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `catch (KasirException $e)` (induk) SEBELUM `catch` subclass-nya:
 *      blok subclass di bawahnya menjadi tidak pernah terjangkau (*unreachable*).
 *    - Menelan exception secara diam-diam tanpa memberi pesan atau retry input.
 *    - Mengembalikan `false` pada method bisnis tanpa membedakan penyebab error.
 * ============================================================================
 */
// endregion
