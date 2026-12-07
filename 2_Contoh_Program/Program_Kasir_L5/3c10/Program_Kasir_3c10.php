<?php
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c10 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c10.php
 * Versi Program : Versi 3c10 (Polimorfisme Statis: Simulasi Overloading via Default & Union Types)
 *
 * Deskripsi & Evolusi dari Versi 3b20 ke Versi 3c10:
 * Pada Versi 3c10 ini, kita masuk ke pilar Polimorfisme Statis melalui simulasi
 * Overloading yang idiomatik di PHP 8+:
 * 1. Constructor Overloading via Default Parameters:
 *    - `BarangRumahTangga::__construct(..., string $kondisiKemasan = "BAIK")`
 *      Bisa dipanggil 6 argumen maupun 5 argumen (otomatis `"BAIK"`).
 *    - `PelangganMember::__construct($id, $nama, $noMember, int $poinAwal = 0)`
 *      Bisa dipanggil 4 argumen (member lama) maupun 3 argumen (member baru -> 0).
 * 2. Method Overloading via Union Type & Default Parameters pada `Transaksi::tambahItem`:
 *    - `tambahItem(Barang|string $target, int $kuantitas = 1, ?array $etalase = null): bool`
 *    - Mendukung 3 pola pemanggilan:
 *      (a) `$trx->tambahItem($barang, $qty)`        -> tambah barang + qty eksplisit
 *      (b) `$trx->tambahItem($barang)`              -> mode cepat 1 unit (`$kuantitas = 1`)
 *      (c) `$trx->tambahItem($kode, $qty, $etalase)` -> scan SKU (`is_string($target)`)
 * 3. Katalog Master Dosen (4 Produk Acak Baru Non-Sekuensial):
 *    - BRG02 : Minyak Goreng Sawit 2 L               (BarangKonsumsi, 10-09-2027)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g  (BarangRumahTangga, 5 argumen)
 *    - BRG08 : Susu Kental Manis Putih 370 g         (BarangKonsumsi, 22-11-2026)
 *    - BRG14 : Saus Sambal Ekstra Pedas Botol 335 ml (BarangKonsumsi, 05-06-2027)
 *
 * Komparasi Singkat dengan C++ (Aturan 13):
 * - C++ & Java mendukung native method/constructor overloading dengan mendeklarasikan
 *   beberapa signature bernama sama. PHP TIDAK mengizinkan dua method/konstruktor
 *   bernama sama dalam satu class, sehingga PHP 8 mensimulasikannya memakai Union Type
 *   (`Barang|string`) dan nilai parameter default (`= 1`, `= null`).
 *
 * Standar Penamaan Internasional (PHP-FIG PSR-1 / PSR-12):
 * - Class : PascalCase (`BarangRumahTangga`, `PelangganMember`, `Transaksi`)
 * - Method/Properti : camelCase (`tambahItem`, `cariBarangByKode`, `$poinAwal`)
 * - Konstanta Class : UPPER_SNAKE_CASE (`RUPIAH_PER_POIN`, `MIN_REDEEM_POIN`)
 * ============================================================================
 */

declare(strict_types=1);

// ============================================================================
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA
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

    public function getJenisSubclass(): string { return "Barang"; }

    public function tampilkanBaris(int $noUrut): void
    {
        printf(
            "| %2d | %-6s | %-44s | %-18s | %-17s | Rp %9s | %4d |\n",
            $noUrut,
            $this->kode,
            $this->nama,
            $this->kategori,
            $this->getJenisSubclass(),
            self::formatRupiah($this->harga),
            $this->stok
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

    public function isMendekatiKadaluarsa(int $sisaHariAmbang): bool
    {
        $tglExp = DateTimeImmutable::createFromFormat("!d-m-Y", $this->tanggalKadaluarsa);
        if ($tglExp === false) {
            return false;
        }
        $hariIni = new DateTimeImmutable("today");
        $selisih = (int)$hariIni->diff($tglExp)->format("%r%a");
        return $selisih <= $sisaHariAmbang;
    }

    public function getJenisSubclass(): string { return "BarangKonsumsi"; }

    public function tampilkanDetail(): void
    {
        echo "[Konsumsi] {$this->kode} - {$this->nama}\n";
        echo "Kategori        : {$this->kategori} | Harga: Rp " . self::formatRupiah($this->harga) . " | Stok: {$this->stok}\n";
        echo "Tgl. Kadaluarsa : {$this->tanggalKadaluarsa}\n";
        if ($this->isMendekatiKadaluarsa(30)) {
            echo "[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!\n";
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

    // Simulasi Constructor Overloading di PHP via parameter default:
    // Dapat dipanggil 6 argumen (eksplisit) atau 5 argumen (otomatis $kondisiKemasan = "BAIK").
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

    public function getJenisSubclass(): string { return "BarangRumahTangga"; }

    public function tampilkanDetail(): void
    {
        echo "[Rumah Tangga] {$this->kode} - {$this->nama}\n";
        echo "Kategori        : {$this->kategori} | Harga: Rp " . self::formatRupiah($this->harga) . " | Stok: {$this->stok}\n";
        echo "Kondisi Kemasan : {$this->kondisiKemasan}\n";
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

    // Simulasi Constructor Overloading di PHP via default $poinAwal = 0 (member baru 3 argumen)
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
// ITEMBELANJA & TRANSAKSI (SIMULASI OVERLOADING TAMBAHITEM)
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
    public function hitungSubtotal(): int { return $this->barang->getHarga() * $this->kuantitas; }

    public function tampilkanBarisItem(int $noUrut): void
    {
        printf(
            "%d. %-42s x %3d @ Rp %7s = Rp %9s\n",
            $noUrut,
            $this->barang->getNama(),
            $this->kuantitas,
            Barang::formatRupiah($this->barang->getHarga()),
            Barang::formatRupiah($this->hitungSubtotal())
        );
    }
}

class Transaksi
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3c10";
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

    // Helper pencarian SKU (case-insensitive) — dipakai ulang agar tidak ada duplikasi loop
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

    // SIMULASI METHOD OVERLOADING DI PHP 8+:
    // PHP tidak mengizinkan deklarasi 2 method bernama sama (`tambahItem`).
    // Sebagai gantinya digunakan Union Type (`Barang|string $target`) + parameter opsional:
    //   1) tambahItem($barang, $qty)        -> Barang + qty eksplisit
    //   2) tambahItem($barang)              -> mode cepat 1 unit ($kuantitas = 1)
    //   3) tambahItem($kode, $qty, $etalase) -> scan SKU (is_string($target))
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
        echo "\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):\n";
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
        $out[] = "Kasir / Engine        : PBO " . self::VERSI_PROGRAM . " (Polimorfisme Statis: Overloading)";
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
                Barang::formatRupiah($b->getHarga()),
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
// KASIR CONTROLLER (ETALASE, PELANGGAN & MODE INPUT OVERLOADING)
// ============================================================================

class Kasir
{
    private const NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const VERSI_PROGRAM   = "Versi 3c10";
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

    // 4 barang acak baru non-sekuensial (BRG17 memakai simulasi Overload 5 argumen!)
    private function inisialisasiKatalog(): void
    {
        $this->etalase = [
            new BarangKonsumsi("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-09-2027"),
            new BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40),
            new BarangKonsumsi("BRG08", "Susu Kental Manis Putih 370 g", "Minuman", 12500, 45, "22-11-2026"),
            new BarangKonsumsi("BRG14", "Saus Sambal Ekstra Pedas Botol 335 ml", "Bumbu Dapur", 15000, 35, "05-06-2027"),
        ];
    }

    private function inisialisasiPelanggan(): void
    {
        $this->daftarPelanggan = [
            new PelangganReguler("PLG-01", "Ibu Sari"),
            new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
            // Simulasi Overload 3 argumen untuk member baru (otomatis poinAwal = 0)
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
        echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c10)\n";
        echo "        PBO ENGINE: POLIMORFISME STATIS (METHOD & CONSTRUCTOR OVERLOADING)\n";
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
        echo "         Program Kasir 3c10 Selesai Dieksekusi dengan Bersih & Tertib.\n";
        echo "Pengembang : " . self::NAMA_PENGEMBANG . "\n";
        echo "Mahasiswa  : " . self::namaMahasiswa . " | NPM: " . self::npmMahasiswa . " | Kelas: " . self::kelasMahasiswa . "\n";
        echo "Versi Program : " . self::VERSI_PROGRAM . "\n";
        echo str_repeat("=", 82) . "\n";
    }

    public function tampilkanDetailKatalog(): void
    {
        echo "\nINSPEKSI DETAIL SUBCLASS (TERMASUK HASIL CONSTRUCTOR OVERLOAD):\n";
        echo str_repeat("-", 82) . "\n";
        foreach ($this->etalase as $b) {
            $b->tampilkanDetail();
            echo str_repeat("-", 82) . "\n";
        }
    }

    public function tampilkanDaftarPelanggan(): void
    {
        echo "\nDAFTAR PELANGGAN TERDAFTAR (CONSTRUCTOR OVERLOAD MEMBER BARU):\n";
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
        echo "\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):\n";
        echo str_repeat("-", 118) . "\n";
        echo "| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |\n";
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

    // Menangani mode [9]: Overload tambahItem(Barang) -> otomatis 1 unit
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
        // Panggil simulasi OVERLOAD #2 (1 argumen -> kuantitas default = 1)
        if (!$trx->tambahItem($target)) {
            echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama() . "] adalah " . $target->getStok() . ".\n";
            return true;
        }
        echo "[OK] (Overload 1 Unit) 1 unit [" . $target->getNama() . "] berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

    // Menangani mode [8]: Overload tambahItem(string $kode, int $qty, array $etalase)
    private function tanganiModeScanSku(Transaksi $trx): bool
    {
        echo "Masukkan Kode SKU Barang (misal BRG02): ";
        $kodeSku = $this->bacaTokenTeks();
        if ($kodeSku === null) {
            return false;
        }
        $target = Transaksi::cariBarangByKode($kodeSku, $this->etalase);
        if ($target === null) {
            echo "[GALAT] Kode barang '{$kodeSku}' tidak ditemukan di etalase!\n";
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
        // Panggil simulasi OVERLOAD #3 (berbasis string SKU)
        if (!$trx->tambahItem($kodeSku, $qty, $this->etalase)) {
            echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama() . "] adalah " . $target->getStok() . ".\n";
            return true;
        }
        echo "[OK] (Overload Scan SKU " . $target->getKode() . ") {$qty} unit [" . $target->getNama() . "] berhasil dimasukkan ke keranjang belanja.\n";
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
            echo "Masukkan Kuantitas Beli untuk [" . $target->getNama() . "]: ";

            $statusQty = $this->bacaBilanganBulat($qty);
            if ($statusQty === self::INPUT_EOF) {
                return 0;
            }
            if ($statusQty === self::INPUT_INVALID || $qty <= 0) {
                echo "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }

            // Panggil simulasi OVERLOAD #1 (Barang + kuantitas eksplisit)
            if (!$trx->tambahItem($target, $qty)) {
                echo "[GALAT] Stok tidak mencukupi! Sisa stok [" . $target->getNama() . "] adalah " . $target->getStok() . ".\n";
                continue;
            }

            echo "[OK] {$qty} unit [" . $target->getNama() . "] berhasil dimasukkan ke keranjang belanja.\n";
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
 * 1. Rangkuman Alur Eksekusi & Simulasi Overloading di PHP 8:
 *    - Constructor Overload: Parameter default (`string $kondisiKemasan = "BAIK"`,
 *      `int $poinAwal = 0`) memungkinkan pemanggilan fleksibel 5/6 atau 3/4 argumen.
 *    - Method Overload: `tambahItem(Barang|string $target, int $kuantitas = 1, ?array $etalase = null)`
 *      memadukan Union Type PHP 8 dan default parameter untuk melayani 3 bentuk panggilan.
 *
 * 2. Istilah "Overloading" di PHP vs Java/C++:
 *    - Di manual PHP, istilah "Overloading" merujuk ke magic method dinamis (`__call`,
 *      `__get`), BUKAN static polymorphism seperti C++/Java. Untuk mensimulasikan
 *      method overloading statis secara aman dengan `strict_types=1`, pendekatan
 *      Union Type + Default Parameter adalah praktik terbaik PHP modern.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mendeklarasikan dua `function tambahItem(...)` di class yang sama -> error fatal
 *      `Cannot redeclare Transaksi::tambahItem()`.
 *    - Lupa `declare(strict_types=1)` sehingga tipe argumen diam-diam terkonversi
 *      secara implisit (type juggling) saat memanggil `tambahItem`.
 * ============================================================================
 */
