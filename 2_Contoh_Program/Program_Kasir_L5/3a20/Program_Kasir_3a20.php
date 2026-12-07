<?php
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (PHP)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.php
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam satu class mandiri
 * ('Barang'), sementara keranjang belanja dan pelunasan masih dikerjakan oleh
 * fungsi prosedural biasa di luar class. Pada Versi 3a20 ini, arsitektur sistem
 * berevolusi menjadi PBO kolaboratif penuh (Multi-Class Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dibagi menjadi 3 class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris belanja di keranjang.
 *    - Class 'Transaksi'   : Mengelola seluruh siklus nota, pembayaran, & cetak struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) via Object Handle PHP:
 *    Berbeda dengan C++ yang memakai 'std::shared_ptr<Barang>', di PHP 8 setiap
 *    variabel objek otomatis menyimpan Object Handle yang menunjuk langsung ke
 *    instansiasi objek fisik 'Barang' di memori Zend Engine (bukan salinan!).
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' secara dinamis memakai
 *    array daftar terindeks PHP ('private array $daftarItem').
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja::hitungSubtotal()' meminta harga dari '$this->barang->getHarga()'.
 *    - 'Transaksi::hitungTotalTagihan()' menjumlahkan '$item->hitungSubtotal()'.
 *    - 'Transaksi::prosesPelunasan()' memerintahkan '$barang->kurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
 *    Fungsi main() tetap super ramping karena logika bisnis didelegasikan ke objek.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions - PHP-FIG PSR-1/12):
 * Mengacu pada standar industri PHP modern (PHP-FIG PSR-1 & PSR-12):
 * - Nama Berkas    : PascalCase_Versi -> Program_Kasir_3a20.php
 * - Nama Class     : PascalCase       -> Barang, ItemBelanja, Transaksi
 *   (Alasan: membedakan blueprint tipe objek dari variabel $objek secara langsung)
 * - Method & Fungsi: camelCase        -> getKode, hitungSubtotal, tambahItem
 *   (Alasan: aturan wajib PSR-1 untuk konsistensi method OOP di seluruh ekosistem PHP)
 * - Atribut/Variabel: camelCase       -> $noTransaksi, $daftarItem, $totalOmset
 *   (Alasan: rapi tanpa underscore ganda dan mudah dibaca bersama tanda '$' PHP)
 * - Konstanta      : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: aturan wajib PSR-1 agar nilai baca-saja langsung terlihat mencolok)
 * ============================================================================
 */

// Mengaktifkan mode tipe ketat (Strict Types) pada PHP 8.4 (First-Introduction di Footer).
// Komparasi C++: C++ selalu bertipe statis saat compile; PHP aslinya bertipe dinamis,
// dan declare(strict_types=1) memaksa PHP menolak konversi tipe diam-diam saat memanggil fungsi.
declare(strict_types=1);

// ============================================================================
// KONFIGURASI IDENTITAS & UTILITAS FORMAT (Bukan State Transaksi)
// ============================================================================
// Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
// Di PHP, konstanta global memakai 'const' UPPER_SNAKE_CASE (PSR-1) — setara
// namaMahasiswa, npmMahasiswa, dan kelasMahasiswa pada baseline C++.
// Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
const NAMA_PENGEMBANG = "Rakhmat Dedi G";
const VERSI_PROGRAM   = "Versi 3a20";
const NAMA_MAHASISWA  = "Budi Santoso";
const NPM_MAHASISWA   = "22081010099";
const KELAS_MAHASISWA = "IF-26-PBO";

// Fungsi number_format(angka, desimal, pemisahDesimal, pemisahRibuan) memformat angka
// dengan titik ribuan (contoh: 104000 -> "104.000") tanpa loop manual seperti di C++.
function formatRupiah(int $nominal): string
{
    return number_format((float) $nominal, 0, ',', '.');
}

function cetakGarisPemisah(string $karakter, int $panjang): void
{
    // str_repeat() adalah padanan std::string(panjang, karakter) di C++.
    // Di PHP, perintah 'echo' adalah padanan 'std::cout <<' di C++.
    echo str_repeat($karakter, $panjang) . "\n";
}

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Catatan PBO (Aturan 13): Variabel di dalam class disebut 'Atribut/Property' (state),
// sedangkan fungsi yang melekat pada class disebut 'Method' (behavior).
// Pada PHP 7.4+/8.4, setiap atribut class diberi tipe eksplisit (Typed Properties)
// seperti 'private string $kode', sehingga aman layaknya atribut privat pada C++.

class Barang
{
    private string $kode;
    private string $nama;
    private string $kategori;
    private int $harga;
    private int $stok;

    // Konstruktor di PHP selalu bernama '__construct' dan memakai '$this->' (padanan 'this->' C++).
    public function __construct(string $kode, string $nama, string $kategori, int $harga, int $stok)
    {
        $this->kode = $kode;
        $this->nama = $nama;
        $this->kategori = $kategori;
        $this->harga = max(0, $harga);
        $this->stok = max(0, $stok);
    }

    // Accessor Methods (Getters): mengembalikan nilai atribut privat dengan return type hint ': string/int'
    public function getKode(): string { return $this->kode; }
    public function getNama(): string { return $this->nama; }
    public function getKategori(): string { return $this->kategori; }
    public function getHarga(): int { return $this->harga; }
    public function getStok(): int { return $this->stok; }

    // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
    public function setStok(int $stokBaru): void
    {
        if ($stokBaru >= 0) {
            $this->stok = $stokBaru;
        }
    }

    // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
    public function isStokCukup(int $kuantitas): bool
    {
        return $kuantitas > 0 && $kuantitas <= $this->stok;
    }

    // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
    public function kurangiStok(int $kuantitas): void
    {
        if ($this->isStokCukup($kuantitas)) {
            $this->stok -= $kuantitas;
        }
    }

    // Mencetak satu baris info produk pada tabel etalase
    public function tampilkanBaris(int $noUrut): void
    {
        // Cara baca printf (padanan setw/left/right di C++ <iomanip>):
        // %2d  = integer rata kanan 2 kolom; %-32s = string rata kiri ('-' artinya left) 32 kolom;
        // %9s  = string rata kanan 9 kolom untuk teks nominal Rupiah.
        printf(
            "| %2d | %-6s | %-32s | %-18s | Rp %9s | %4d |\n",
            $noUrut,
            $this->kode,
            $this->nama,
            $this->kategori,
            formatRupiah($this->harga),
            $this->stok
        );
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Komparasi C++ (Aturan 13): Di C++, kita perlu std::shared_ptr<Barang> agar
// ItemBelanja merujuk ke objek fisik Barang di heap (bukan meng-copy).
// Di PHP 8, tipe '?Barang' (nullable object type) otomatis menyimpan Object Handle
// menuju objek Barang asli di memori Zend Engine! Operator '->' dipakai untuk
// memanggil method objek, sedangkan C++ memakai '.' (value) atau '->' (pointer).

class ItemBelanja
{
    private ?Barang $barang;
    private int $kuantitas;

    public function __construct(?Barang $barang, int $kuantitas)
    {
        $this->barang = $barang;
        $this->kuantitas = max(0, $kuantitas);
    }

    public function getBarang(): ?Barang { return $this->barang; }
    public function getKuantitas(): int { return $this->kuantitas; }

    public function setKuantitas(int $kuantitasBaru): void
    {
        if ($kuantitasBaru > 0) {
            $this->kuantitas = $kuantitasBaru;
        }
    }

    // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang
    public function hitungSubtotal(): int
    {
        if ($this->barang === null) {
            return 0;
        }
        return $this->barang->getHarga() * $this->kuantitas;
    }

    // Mencetak 1 baris ringkasan item keranjang belanja
    public function tampilkanBarisItem(int $noUrut): void
    {
        if ($this->barang === null) {
            return;
        }
        printf(
            "%d. %-32s x %3d @ Rp %7s = Rp %9s\n",
            $noUrut,
            $this->barang->getNama(),
            $this->kuantitas,
            formatRupiah($this->barang->getHarga()),
            formatRupiah($this->hitungSubtotal())
        );
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
// menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi
{
    private string $noTransaksi;
    /** @var ItemBelanja[] */
    private array $daftarItem;  // Agregasi dinamis; padanan std::vector<ItemBelanja> di C++
    private int $uangBayar;

    public function __construct(string $noTransaksi)
    {
        $this->noTransaksi = $noTransaksi;
        $this->daftarItem = [];
        $this->uangBayar = 0;
    }

    // Helper privat agar format ringkasan pembayaran di layar & berkas tetap DRY
    private function formatRingkasanPembayaran(): string
    {
        return "Total Tagihan         : Rp " . formatRupiah($this->hitungTotalTagihan()) . "\n"
             . "Uang Dibayar          : Rp " . formatRupiah($this->uangBayar) . "\n"
             . "Uang Kembalian        : Rp " . formatRupiah($this->hitungKembalian()) . "\n";
    }

    public function getNoTransaksi(): string { return $this->noTransaksi; }

    /** @return ItemBelanja[] */
    public function getDaftarItem(): array
    {
        // Array PHP memiliki semantik copy-on-write, sehingga daftar tidak bisa dimutasi langsung dari luar
        return $this->daftarItem;
    }

    public function getUangBayar(): int { return $this->uangBayar; }

    // Menjaga nominal uang bayar agar selalu >= 0
    public function setUangBayar(int $nominal): void
    {
        $this->uangBayar = ($nominal >= 0) ? $nominal : 0;
    }

    public function isKeranjangKosong(): bool
    {
        return empty($this->daftarItem);
    }

    // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
    public function tambahItem(?Barang $barang, int $kuantitas): bool
    {
        if ($barang === null || $kuantitas <= 0) {
            return false;
        }
        $totalQtyBarangIni = $kuantitas;
        foreach ($this->daftarItem as $item) {
            // Operator '===' pada objek mengecek identitas instansi yang sama persis di memori (seperti shared_ptr == C++)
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

    // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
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

    // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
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
        cetakGarisPemisah('-', 70);
        foreach ($this->daftarItem as $i => $item) {
            $item->tampilkanBarisItem($i + 1);
        }
        cetakGarisPemisah('-', 70);
        echo "TOTAL TAGIHAN BELANJA : Rp " . formatRupiah($this->hitungTotalTagihan()) . "\n";
    }

    public function cetakStruk(): void
    {
        echo "\n" . str_repeat('=', 60) . "\n";
        echo "          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
        echo str_repeat('=', 60) . "\n";
        echo "No. Transaksi         : {$this->noTransaksi}\n";
        echo "Waktu Transaksi       : 20/11/2026 14:00 WIB\n";
        cetakGarisPemisah('-', 60);
        foreach ($this->daftarItem as $i => $item) {
            $item->tampilkanBarisItem($i + 1);
        }
        cetakGarisPemisah('-', 60);
        echo $this->formatRingkasanPembayaran();
        echo str_repeat('=', 60) . "\n";
    }

    public function eksporNotaBerkas(string $namaBerkas): void
    {
        $konten  = "========================================================================\n";
        $konten .= "             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n";
        $konten .= "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        $konten .= "========================================================================\n";
        $konten .= "No. Transaksi         : {$this->noTransaksi}\n";
        $konten .= "Waktu Transaksi       : 20/11/2026 14:00 WIB\n";
        $konten .= "Kasir / Engine        : PBO " . VERSI_PROGRAM . " (Barang, ItemBelanja, Transaksi)\n";
        $konten .= "Identitas             : " . NAMA_PENGEMBANG . " | " . NAMA_MAHASISWA
                 . " (" . NPM_MAHASISWA . " / " . KELAS_MAHASISWA . ")\n";
        $konten .= "------------------------------------------------------------------------\n";
        $konten .= sprintf("%-33s| %3s | %-12s | %-13s\n", "Nama Barang", "Qty", "Harga", "Subtotal");
        $konten .= "------------------------------------------------------------------------\n";
        foreach ($this->daftarItem as $item) {
            $b = $item->getBarang();
            if ($b === null) {
                continue;
            }
            $konten .= sprintf(
                "%-33s| %3d | Rp %9s | Rp %10s\n",
                $b->getNama(),
                $item->getKuantitas(),
                formatRupiah($b->getHarga()),
                formatRupiah($item->hitungSubtotal())
            );
        }
        $konten .= "------------------------------------------------------------------------\n";
        $konten .= $this->formatRingkasanPembayaran();
        $konten .= "========================================================================\n";
        $konten .= "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n";
        $konten .= "                    Terima Kasih Atas Kunjungan Anda!\n";

        // file_put_contents() menulis seluruh string ke berkas sekaligus (padanan ofstream C++),
        // operator '@' menekan warning sistem agar pesan gagal bisa ditangani ramah secara terkendali.
        $hasil = @file_put_contents($namaBerkas, $konten);
        if ($hasil === false) {
            echo "[PERINGATAN] Gagal menulis nota ke berkas '{$namaBerkas}'.\n";
            return;
        }
        echo "[INFO] Nota resmi berhasil diekspor ke '{$namaBerkas}'\n";
    }
}

// ============================================================================
// MODUL ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
// ============================================================================

function tampilkanHeaderProgram(): void
{
    cetakGarisPemisah('=', 80);
    echo "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)\n";
    echo "       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)\n";
    echo "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    cetakGarisPemisah('=', 80);
    echo "Identitas Pengembang : " . NAMA_PENGEMBANG . "\n";
    cetakGarisPemisah('-', 80);
    echo "Identitas Mahasiswa  :\n";
    echo "Nama          : " . NAMA_MAHASISWA . "\n";
    echo "NPM           : " . NPM_MAHASISWA . "\n";
    echo "Kelas         : " . KELAS_MAHASISWA . "\n";
    echo "Versi Program : " . VERSI_PROGRAM . "\n";
    cetakGarisPemisah('-', 80);
}

function tampilkanFooterProgram(): void
{
    cetakGarisPemisah('=', 80);
    echo "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
    echo "         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.\n";
    echo "Pengembang : " . NAMA_PENGEMBANG . "\n";
    echo "Mahasiswa  : " . NAMA_MAHASISWA . " | NPM: " . NPM_MAHASISWA
       . " | Kelas: " . KELAS_MAHASISWA . "\n";
    echo "Versi Program : " . VERSI_PROGRAM . "\n";
    cetakGarisPemisah('=', 80);
}

// Inisialisasi tepat 4 barang acak master dosen sebagai array objek Barang
/** @return Barang[] */
function inisialisasiKatalog(): array
{
    return [
        new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30),
        new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25),
        new Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35),
        new Barang("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45),
    ];
}

/** @param Barang[] $etalase */
function tampilkanTabelEtalase(array $etalase): void
{
    echo "\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):\n";
    cetakGarisPemisah('-', 93);
    echo "| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |\n";
    cetakGarisPemisah('-', 93);
    foreach ($etalase as $i => $barang) {
        $barang->tampilkanBaris($i + 1);
    }
    cetakGarisPemisah('-', 93);
}

function buatNomorTransaksi(int $urutan): string
{
    // sprintf('%03d', ...) memformat string tanpa langsung mencetak (padanan std::ostringstream C++)
    return sprintf("TRX261120-%03d", $urutan);
}

// Pembaca input terminal berbasis fgets(STDIN) yang membedakan EOF (null) dari input kosong ("")
function bacaBarisStdin(): ?string
{
    $baris = fgets(STDIN);
    if ($baris === false) {
        return null;
    }
    return trim($baris);
}

// Validasi angka bulat ketat memakai filter_var(..., FILTER_VALIDATE_INT) agar "abc" tidak berubah jadi 0
function parseBilanganBulat(string $teks): ?int
{
    $hasil = filter_var($teks, FILTER_VALIDATE_INT);
    return ($hasil === false) ? null : $hasil;
}

/** @param Barang[] $etalase */
function layaniTransaksiPelanggan(int $noUrutTransaksi, array $etalase): int
{
    echo "\n>>> MEMULAI TRANSAKSI KONSUMEN #{$noUrutTransaksi} <<<\n";
    $trx = new Transaksi(buatNomorTransaksi($noUrutTransaksi));

    // Loop entri produk ke keranjang belanja milik objek Transaksi
    while (true) {
        tampilkanTabelEtalase($etalase);
        echo "Pilih Nomor Barang (1-" . count($etalase) . ") atau 0 untuk Selesai: ";

        $rawPilihan = bacaBarisStdin();
        if ($rawPilihan === null) {
            return 0;
        }
        $pilihan = parseBilanganBulat($rawPilihan);
        if ($pilihan === null) {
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

        if ($pilihan < 1 || $pilihan > count($etalase)) {
            echo "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan " . count($etalase) . ".\n";
            continue;
        }

        $target = $etalase[$pilihan - 1];
        echo "Masukkan Kuantitas Beli untuk [" . $target->getNama() . "]: ";

        $rawQty = bacaBarisStdin();
        if ($rawQty === null) {
            return 0;
        }
        $qty = parseBilanganBulat($rawQty);
        if ($qty === null || $qty <= 0) {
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
        $rawBayar = bacaBarisStdin();
        if ($rawBayar === null) {
            return 0;
        }
        $bayar = parseBilanganBulat($rawBayar);
        if ($bayar === null) {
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
        echo "[PERINGATAN] Uang kurang sebesar Rp " . formatRupiah($kekurangan)
           . "! Silakan bayar pas atau lebih.\n";
    }

    // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
    $trx->prosesPelunasan();
    $trx->cetakStruk();
    $trx->eksporNotaBerkas("struk_" . $trx->getNoTransaksi() . ".txt");

    return $trx->hitungTotalTagihan();
}

function konfirmasiLanjutSesi(): bool
{
    echo "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
    $raw = bacaBarisStdin();
    if ($raw === null) {
        return false;
    }
    return parseBilanganBulat($raw) === 1;
}

/** @param Barang[] $etalase */
function tampilkanRekapitulasiShift(int $totalPelanggan, int $totalOmset, array $etalase): void
{
    echo "\n" . str_repeat('=', 80) . "\n";
    echo "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n";
    echo str_repeat('=', 80) . "\n";
    echo "Total Pelanggan Terlayani : {$totalPelanggan} Orang\n";
    echo "Total Omset Penjualan     : Rp " . formatRupiah($totalOmset) . "\n";
    echo "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
    cetakGarisPemisah('-', 83);
    echo "| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |\n";
    cetakGarisPemisah('-', 83);
    foreach ($etalase as $i => $b) {
        printf(
            "| %2d | %-6s | %-32s | %-18s | %9d |\n",
            $i + 1,
            $b->getKode(),
            $b->getNama(),
            $b->getKategori(),
            $b->getStok()
        );
    }
    cetakGarisPemisah('-', 83);
}

// ============================================================================
// FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
// ============================================================================

function main(): void
{
    tampilkanHeaderProgram();
    $etalase = inisialisasiKatalog();

    $totalPelanggan = 0;
    $totalOmset = 0;

    do {
        $totalPelanggan++;
        $totalOmset += layaniTransaksiPelanggan($totalPelanggan, $etalase);
    } while (konfirmasiLanjutSesi());

    tampilkanRekapitulasiShift($totalPelanggan, $totalOmset, $etalase);
    tampilkanFooterProgram();
}

main();

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> tampilkanHeaderProgram()
 *           -> inisialisasiKatalog() [buat 4 objek Barang di memori Zend Engine]
 *           -> Loop Sesi Kasir (do-while):
 *              a. Instansiasi Transaksi("TRX261120-00N")
 *              b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
 *                 -> $trx->tambahItem($target, $qty)
 *              c. $trx->cetakRingkasanKeranjang() [delegasi ItemBelanja::hitungSubtotal()]
 *              d. Loop Pembayaran: validasi $uangBayar >= hitungTotalTagihan()
 *              e. $trx->prosesPelunasan() [memotong stok objek Barang asli]
 *              f. $trx->cetakStruk() & $trx->eksporNotaBerkas("struk_TRX...txt")
 *           -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *           -> tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis, Komparasi C++, & Deep-Dive Fitur Baru (PHP 8.4):
 *    - Object Handle PHP vs std::shared_ptr<Barang> C++:
 *      * Di C++, passing objek tanpa pointer akan menggandakan objek (by value),
 *        sehingga wajib memakai std::shared_ptr<Barang>.
 *      * Sejak PHP 5 hingga PHP 8.4, setiap variabel objek hanya menyimpan
 *        "Object Identifier / Handle" yang merujuk ke objek asli di tabel objek
 *        Zend Engine (mirip pointer pintar otomatis). Memotong stok lewat
 *        ItemBelanja otomatis memengaruhi objek Barang di dalam array $etalase.
 *      * Sebaliknya, tipe 'array' PHP bersifat Copy-on-Write (disalin saat diubah),
 *        sehingga getDaftarItem() aman mengembalikan $this->daftarItem tanpa merusak
 *        isi keranjang internal milik Transaksi.
 *    - Strict Typing via 'declare(strict_types=1);':
 *      * Secara bawaan PHP bersifat weakly/dynamically typed ("10" bisa otomatis
 *        dianggap int). Dengan strict_types=1, kontrak parameter & return type
 *        ditegakkan ketat saat runtime mendekati disiplin static typing di C++.
 *    - Validasi Input Aman dengan filter_var(..., FILTER_VALIDATE_INT):
 *      * Pada PHP, casting paksa '(int)"abc"' diam-diam menghasilkan angka 0!
 *        Jika dipakai pada menu '0 untuk Selesai', ketikan huruf bisa dianggap 0.
 *      * filter_var($teks, FILTER_VALIDATE_INT) mengembalikan 'false' jika bukan
 *        bilangan bulat valid, menjadi padanan bersih dari gagalnya 'cin >>' +
 *        reset buffer <limits> di C++.
 *    - Isolasi Format String via sprintf() & printf():
 *      * Berbeda dengan manipulator 'setfill' di C++ yang lengket pada std::cout,
 *        sprintf("TRX261120-%03d", $urutan) sepenuhnya stateless dan bebas efek samping.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Melakukan casting '(int)$input' langsung dari fgets(STDIN):
 *      Menyebabkan teks ngawur seperti "halo" atau Enter kosong berubah menjadi 0
 *      sehingga menu langsung checkout! Wajib validasi memakai filter_var().
 *    - Lupa menulis '$this->' saat mengakses atribut/method di dalam class:
 *      Menulis '$stok -= $qty' tanpa '$this->' hanya mengubah variabel lokal baru
 *      yang langsung lenyap saat method selesai.
 *    - Membandingkan dua objek dengan '==' alih-alih '===':
 *      Di PHP, '==' hanya membandingkan apakah isi atribut dua objek sama,
 *      sedangkan '===' memeriksa apakah keduanya benar-benar 1 objek fisik yang sama.
 *    - Lupa pengecekan '=== false' pada fgets(STDIN) dan filter_var():
 *      Input angka "0" bersifat falsy di PHP! Memakai '!$hasil' akan salah
 *      mengira angka 0 adalah error; selalu pakai perbandingan ketat '=== false'.
 *    - Menumpuk seluruh alur transaksi ke dalam blok global tanpa fungsi main():
 *      Melanggar standar modularisasi dan Clean Main Architecture (< 35 baris).
 * ============================================================================
 */
