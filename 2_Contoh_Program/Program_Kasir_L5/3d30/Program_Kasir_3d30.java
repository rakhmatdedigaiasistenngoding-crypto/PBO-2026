// region HEADER & DOKUMENTASI VERSI 3d30
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d30 (JAVA)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d30.java
 * Versi Program : Versi 3d30 (Multiple Interfaces: implements Diskonable, Cetakable)
 *
 * Deskripsi & Evolusi dari Versi 3d10 & 3d20 ke Versi 3d30:
 * Di Java, sebuah class hanya boleh mewarisi 1 superclass (`extends`), tetapi
 * boleh menandatangani BANYAK kontrak interface sekaligus (`implements A, B`).
 * Pada Versi 3d30, kontrak `abstract class` (3d10) dan `StrategiPromo` (3d20)
 * diperluas dengan dua *Capability Interface* independen lintas hierarki:
 * 1. `interface Diskonable`:
 *    - Kontrak untuk entitas yang memiliki besaran potongan dan harga akhir:
 *      `hitungNominalDiskon()`, `hitungHargaSetelahDiskon()`, `getLabelDiskon()`.
 * 2. `interface Cetakable`:
 *    - Kontrak untuk entitas yang mampu memformat ringkasan teks dirinya dan
 *      mencetak ke layar: `formatTeksCetak()`, `cetakKeKonsol()`.
 * 3. Multiple Interfaces di Entitas Inti:
 *    - `abstract class Barang implements Diskonable, Cetakable`
 *    - `abstract class Pelanggan implements Cetakable`
 *    - `class ItemBelanja implements Cetakable`
 *    - `class Transaksi implements Diskonable, Cetakable`
 *      (`hitungNominalDiskon()` = `potonganPromo + potonganPoin`;
 *       `hitungHargaSetelahDiskon()` = `hitungTotalAkhir()`).
 * 4. Polimorfisme Berbasis Interface pada `Kasir`:
 *    - `cetakDokumenCetakable(Cetakable objekCetak)` menerima beragam objek
 *      lintas hierarki (`Barang`, `Pelanggan`, `ItemBelanja`, `Transaksi`).
 *    - `hitungTotalPotensiDiskonEtalase()` mengiterasi koleksi bertipe `Diskonable`.
 *    - `List<Transaksi> riwayatTransaksi` menyimpan histori faktur sepanjang shift.
 * 5. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG07 : Teh Celup Melati Kotak 25s (BarangKonsumsi, DISKON 20%)
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, LAYAK)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (BarangRumahTangga, TIDAK LAYAK)
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - `extends` (tunggal) vs `implements A, B` (ganda): kamu tetap punya satu
 *   keluarga induk, tapi bisa mengantongi SIM A (`Diskonable`), SIM C (`Cetakable`),
 *   dan kartu perpus sekaligus tanpa bentrok hierarki (*Interface Segregation*).
 *
 * Standar Penamaan Internasional (Oracle Java Code Conventions):
 * - Interface / Class : PascalCase (`Diskonable`, `Cetakable`, `StrategiPromo`)
 * - Method / Atribut  : camelCase (`hitungNominalDiskon`, `formatTeksCetak`)
 * - Konstanta         : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `TANGGAL_REFERENSI`)
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di C++, tidak ada kata kunci `interface`; konsepnya dimodelkan memakai
 *   class dengan pure virtual function (`virtual int fn() = 0;`) dan multiple
 *   inheritance (`class Transaksi : public Diskonable, public Cetakable`).
 * - Di Java, `extends` dibatasi tunggal demi keamanan hierarki (menghindari
 *   *Diamond Problem*), sedangkan `implements A, B` aman untuk banyak kontrak.
 * ============================================================================
 */
// endregion

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

// region MULAI LOGIKA PROGRAM UTAMA

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

/**
 * Kontrak entitas yang memiliki kemampuan perhitungan diskon (ISP: terpisah
 * dari kemampuan cetak agar entitas non-diskon tidak dipaksa memilikinya).
 */
interface Diskonable {
    int hitungNominalDiskon();
    int hitungHargaSetelahDiskon();
    String getLabelDiskon();
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkapnya ke konsol secara seragam.
 */
interface Cetakable {
    String formatTeksCetak();
    void cetakKeKonsol();
}

/**
 * Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
 * secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
 */
interface StrategiPromo {
    String getNamaPromo();
    String getDeskripsiPromo();
    int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan);
}

class PromoNormal implements StrategiPromo {
    @Override
    public String getNamaPromo() {
        return "Tanpa Promo";
    }

    @Override
    public String getDeskripsiPromo() {
        return "Harga normal setelah diskon kondisi produk";
    }

    @Override
    public int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
        return 0;
    }
}

class PromoJumatBerkah implements StrategiPromo {
    @Override
    public String getNamaPromo() {
        return "Promo Jumat Berkah";
    }

    @Override
    public String getDeskripsiPromo() {
        return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
    }

    @Override
    public int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
        if (daftarItem == null || totalTagihan < 30000) {
            return 0;
        }
        int subtotalEligible = 0;
        for (ItemBelanja item : daftarItem) {
            if (item == null || item.getBarang() == null) {
                continue;
            }
            String kategori = item.getBarang().getKategori();
            if ("Sembako".equalsIgnoreCase(kategori) || "Minuman".equalsIgnoreCase(kategori)) {
                subtotalEligible += item.hitungSubtotal();
            }
        }
        return Math.min(totalTagihan, (subtotalEligible * 10) / 100);
    }
}

class PromoHariRaya implements StrategiPromo {
    @Override
    public String getNamaPromo() {
        return "Promo Hari Raya";
    }

    @Override
    public String getDeskripsiPromo() {
        return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
    }

    @Override
    public int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
        if (totalTagihan >= 75000) {
            return Math.min(totalTagihan, 10000);
        }
        return 0;
    }
}

class PromoBundling implements StrategiPromo {
    @Override
    public String getNamaPromo() {
        return "Promo Bundling";
    }

    @Override
    public String getDeskripsiPromo() {
        return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama";
    }

    @Override
    public int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
        if (daftarItem == null || totalTagihan <= 0) {
            return 0;
        }
        // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
        Map<String, Integer> qtyPerSku = new LinkedHashMap<>();
        for (ItemBelanja item : daftarItem) {
            if (item == null || item.getBarang() == null) {
                continue;
            }
            String kode = item.getBarang().getKode().toUpperCase(Locale.ROOT);
            qtyPerSku.put(kode, qtyPerSku.getOrDefault(kode, 0) + item.getKuantitas());
        }
        int totalPotongan = 0;
        for (int qty : qtyPerSku.values()) {
            if (qty >= 3) {
                totalPotongan += (qty / 3) * 2500;
            }
        }
        return Math.min(totalTagihan, totalPotongan);
    }
}

// ============================================================================
// HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE
// ============================================================================

abstract class Barang implements Diskonable, Cetakable {
    protected String kode;
    protected String nama;
    protected String kategori;
    protected int harga;
    protected int stok;

    // Utilitas format ribuan titik ala Indonesia (lihat Program_Kasir_3c30.java)
    protected static String formatRupiah(long nominal) {
        if (nominal == 0) {
            return "0";
        }
        boolean negatif = nominal < 0;
        String teksAngka = Long.toUnsignedString(negatif ? -nominal : nominal);
        StringBuilder hasilTerbalik = new StringBuilder();
        int penghitungDigit = 0;

        for (int i = teksAngka.length() - 1; i >= 0; i--) {
            hasilTerbalik.append(teksAngka.charAt(i));
            penghitungDigit++;
            if (penghitungDigit % 3 == 0 && i > 0) {
                hasilTerbalik.append('.');
            }
        }
        String hasil = hasilTerbalik.reverse().toString();
        return negatif ? ("-" + hasil) : hasil;
    }

    public Barang(String kode, String nama, String kategori, int harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = Math.max(0, harga);
        this.stok = Math.max(0, stok);
    }

    public String getKode() { return this.kode; }
    public String getNama() { return this.nama; }
    public String getKategori() { return this.kategori; }
    public int getHarga() { return this.harga; }
    public int getStok() { return this.stok; }

    public void setStok(int stokBaru) {
        if (stokBaru >= 0) {
            this.stok = stokBaru;
        }
    }

    public boolean isStokCukup(int kuantitas) {
        return kuantitas > 0 && kuantitas <= this.stok;
    }

    public void kurangiStok(int kuantitas) {
        if (isStokCukup(kuantitas)) {
            this.stok -= kuantitas;
        }
    }

    // Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass
    public abstract boolean isLayakJual();
    public abstract int hitungHargaJual();
    public abstract String getLabelStatusJual();
    public abstract String getJenisSubclass();
    public abstract String getInfoKhusus();

    // Implementasi kontrak interface Diskonable pada induk abstrak Barang
    @Override
    public int hitungNominalDiskon() {
        return Math.max(0, this.harga - hitungHargaJual());
    }

    @Override
    public int hitungHargaSetelahDiskon() {
        return hitungHargaJual();
    }

    @Override
    public String getLabelDiskon() {
        return getLabelStatusJual();
    }

    // Implementasi kontrak interface Cetakable pada induk abstrak Barang
    @Override
    public String formatTeksCetak() {
        return "[" + this.kode + "] " + this.nama
                + " | Harga Jual: Rp " + formatRupiah(hitungHargaJual())
                + " | Stok: " + this.stok
                + " | Status: " + getLabelStatusJual();
    }

    @Override
    public void cetakKeKonsol() {
        tampilkanDetail();
    }

    public void tampilkanBaris(int noUrut) {
        System.out.printf(Locale.ROOT,
                "| %2d | %-6s | %-44s | %-17s | Rp %9s | %4d | %-11s |%n",
                noUrut,
                this.kode,
                this.nama,
                getJenisSubclass(),
                formatRupiah(hitungHargaJual()),
                this.stok,
                getLabelStatusJual());
    }

    public void tampilkanDetail() {
        System.out.println("Kode            : " + this.kode);
        System.out.println("Nama            : " + this.nama);
        System.out.println("Kategori        : " + this.kategori);
        System.out.println("Harga Normal    : Rp " + formatRupiah(this.harga)
                + " | Harga Jual: Rp " + formatRupiah(hitungHargaJual())
                + " | Stok: " + this.stok);
    }
}

class BarangKonsumsi extends Barang {
    public static final LocalDate TANGGAL_REFERENSI = LocalDate.of(2026, 12, 1);

    private String tanggalKadaluarsa;

    public BarangKonsumsi(String kode, String nama, String kategori, int harga, int stok, String tanggalKadaluarsa) {
        super(kode, nama, kategori, harga, stok);
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    public String getTanggalKadaluarsa() {
        return this.tanggalKadaluarsa;
    }

    public long hitungSisaHari() {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ROOT);
            LocalDate tglExp = LocalDate.parse(this.tanggalKadaluarsa, formatter);
            return ChronoUnit.DAYS.between(TANGGAL_REFERENSI, tglExp);
        } catch (DateTimeParseException e) {
            return Long.MAX_VALUE;
        }
    }

    public boolean isMendekatiKadaluarsa(int sisaHariAmbang) {
        long sisa = hitungSisaHari();
        return sisa >= 0 && sisa <= sisaHariAmbang;
    }

    @Override
    public boolean isLayakJual() {
        return this.stok > 0 && hitungSisaHari() >= 0;
    }

    @Override
    public int hitungHargaJual() {
        if (isLayakJual() && hitungSisaHari() <= 14) {
            return (this.harga * 80) / 100;
        }
        return this.harga;
    }

    @Override
    public String getLabelStatusJual() {
        if (!isLayakJual()) {
            return "TIDAK LAYAK";
        }
        if (hitungSisaHari() <= 14) {
            return "DISKON 20%";
        }
        return "LAYAK";
    }

    @Override
    public String getJenisSubclass() {
        return "BarangKonsumsi";
    }

    @Override
    public String getInfoKhusus() {
        return "[Info Konsumsi | Exp: " + this.tanggalKadaluarsa + "]";
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("[Konsumsi] " + this.kode + " - " + this.nama);
        System.out.println("Harga Normal    : Rp " + formatRupiah(this.harga)
                + " | Harga Jual: Rp " + formatRupiah(hitungHargaJual())
                + " | Stok: " + this.stok);
        System.out.println("Tgl. Kadaluarsa : " + this.tanggalKadaluarsa
                + " | Status Jual: " + getLabelStatusJual()
                + " | Diskonable: -Rp " + formatRupiah(hitungNominalDiskon()));
        if (!isLayakJual()) {
            System.out.println("[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!");
        } else if (isMendekatiKadaluarsa(14)) {
            System.out.println("[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!");
        }
    }
}

class BarangRumahTangga extends Barang {
    private String kondisiKemasan;

    private static boolean isKondisiValid(String kondisi) {
        return "BAIK".equals(kondisi)
                || "RUSAK_RINGAN".equals(kondisi)
                || "RUSAK_BERAT".equals(kondisi);
    }

    public BarangRumahTangga(String kode, String nama, String kategori, int harga, int stok, String kondisiKemasan) {
        super(kode, nama, kategori, harga, stok);
        this.kondisiKemasan = isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
    }

    public BarangRumahTangga(String kode, String nama, String kategori, int harga, int stok) {
        this(kode, nama, kategori, harga, stok, "BAIK");
    }

    public String getKondisiKemasan() {
        return this.kondisiKemasan;
    }

    public void setKondisiKemasan(String kondisi) {
        if (isKondisiValid(kondisi)) {
            this.kondisiKemasan = kondisi;
        }
    }

    @Override
    public boolean isLayakJual() {
        return this.stok > 0 && !"RUSAK_BERAT".equals(this.kondisiKemasan);
    }

    @Override
    public int hitungHargaJual() {
        if ("RUSAK_RINGAN".equals(this.kondisiKemasan)) {
            return (this.harga * 85) / 100;
        }
        return this.harga;
    }

    @Override
    public String getLabelStatusJual() {
        if (!isLayakJual()) {
            return "TIDAK LAYAK";
        }
        if ("RUSAK_RINGAN".equals(this.kondisiKemasan)) {
            return "DISKON 15%";
        }
        return "LAYAK";
    }

    @Override
    public String getJenisSubclass() {
        return "BarangRumahTangga";
    }

    @Override
    public String getInfoKhusus() {
        return "[Info Rumah Tangga | Kemasan: " + this.kondisiKemasan + "]";
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("[Rumah Tangga] " + this.kode + " - " + this.nama);
        System.out.println("Harga Normal    : Rp " + formatRupiah(this.harga)
                + " | Harga Jual: Rp " + formatRupiah(hitungHargaJual())
                + " | Stok: " + this.stok);
        System.out.println("Kondisi Kemasan : " + this.kondisiKemasan
                + " | Status Jual: " + getLabelStatusJual()
                + " | Diskonable: -Rp " + formatRupiah(hitungNominalDiskon()));
        if ("RUSAK_RINGAN".equals(this.kondisiKemasan)) {
            System.out.println("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!");
        } else if ("RUSAK_BERAT".equals(this.kondisiKemasan)) {
            System.out.println("[DITOLAK] Kemasan rusak berat, dilarang dijual!");
        }
    }
}

// ============================================================================
// HIERARKI 2: ABSTRACT PELANGGAN IMPLEMENTS CETAKABLE
// ============================================================================

abstract class Pelanggan implements Cetakable {
    protected String idPelanggan;
    protected String namaPelanggan;

    public Pelanggan(String idPelanggan, String namaPelanggan) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
    }

    public String getIdPelanggan() { return this.idPelanggan; }
    public String getNamaPelanggan() { return this.namaPelanggan; }

    public abstract String getJenisPelanggan();
    public abstract int hitungPoinBaru(int totalBelanja);
    public abstract int prosesPoinBelanja(int totalBelanja);
    public abstract void tampilkanInfo();

    public String getRingkasanStatus() {
        return this.namaPelanggan + " [" + getJenisPelanggan() + "]";
    }

    // Implementasi interface Cetakable pada Pelanggan
    @Override
    public String formatTeksCetak() {
        return getRingkasanStatus();
    }

    @Override
    public void cetakKeKonsol() {
        tampilkanInfo();
    }
}

class PelangganReguler extends Pelanggan {
    public PelangganReguler(String idPelanggan, String namaPelanggan) {
        super(idPelanggan, namaPelanggan);
    }

    @Override
    public String getJenisPelanggan() {
        return "Reguler";
    }

    @Override
    public int hitungPoinBaru(int totalBelanja) {
        return 0;
    }

    @Override
    public int prosesPoinBelanja(int totalBelanja) {
        return 0;
    }

    @Override
    public void tampilkanInfo() {
        System.out.printf(Locale.ROOT, "| %-8s | %-16s | %-10s | %-14s | %10s |%n",
                this.idPelanggan, this.namaPelanggan, "Reguler", "-", "0 poin");
    }
}

class PelangganMember extends Pelanggan {
    public static final int RUPIAH_PER_POIN = 100;
    public static final int MIN_REDEEM_POIN = 1000;

    private String noMember;
    private int poin;

    public PelangganMember(String idPelanggan, String namaPelanggan, String noMember, int poinAwal) {
        super(idPelanggan, namaPelanggan);
        this.noMember = noMember;
        this.poin = Math.max(0, poinAwal);
    }

    public PelangganMember(String idPelanggan, String namaPelanggan, String noMember) {
        this(idPelanggan, namaPelanggan, noMember, 0);
    }

    public String getNoMember() { return this.noMember; }
    public int getPoin() { return this.poin; }

    public int redeemPoin(int jumlahPoin) {
        if (jumlahPoin <= 0 || jumlahPoin < MIN_REDEEM_POIN || jumlahPoin > this.poin) {
            return 0;
        }
        this.poin -= jumlahPoin;
        return jumlahPoin;
    }

    @Override
    public String getJenisPelanggan() {
        return "Member";
    }

    @Override
    public int hitungPoinBaru(int totalBelanja) {
        return Math.max(0, totalBelanja) / RUPIAH_PER_POIN;
    }

    @Override
    public int prosesPoinBelanja(int totalBelanja) {
        int poinBaru = hitungPoinBaru(totalBelanja);
        this.poin += poinBaru;
        return poinBaru;
    }

    @Override
    public String getRingkasanStatus() {
        return this.namaPelanggan + " [Member: " + this.noMember
                + " | Saldo Poin: " + Barang.formatRupiah(this.poin) + " poin]";
    }

    @Override
    public void tampilkanInfo() {
        System.out.printf(Locale.ROOT, "| %-8s | %-16s | %-10s | %-14s | %5s poin |%n",
                this.idPelanggan, this.namaPelanggan, "Member", this.noMember, Barang.formatRupiah(this.poin));
    }
}

// ============================================================================
// ITEMBELANJA (CETAKABLE) & TRANSAKSI (MULTIPLE INTERFACES: DISKONABLE, CETAKABLE)
// ============================================================================

class ItemBelanja implements Cetakable {
    private Barang barang;
    private int kuantitas;

    public ItemBelanja(Barang barang, int kuantitas) {
        this.barang = barang;
        this.kuantitas = Math.max(1, kuantitas);
    }

    public Barang getBarang() { return this.barang; }
    public int getKuantitas() { return this.kuantitas; }

    public int hitungSubtotal() {
        if (this.barang == null) {
            return 0;
        }
        return this.barang.hitungHargaJual() * this.kuantitas;
    }

    @Override
    public String formatTeksCetak() {
        if (this.barang == null) {
            return "-";
        }
        return this.barang.getNama() + " x " + this.kuantitas
                + " = Rp " + Barang.formatRupiah(hitungSubtotal());
    }

    @Override
    public void cetakKeKonsol() {
        System.out.println(formatTeksCetak());
    }

    public void tampilkanBarisItem(int noUrut) {
        if (this.barang == null) {
            return;
        }
        System.out.printf(Locale.ROOT,
                "%d. %-42s x %3d @ Rp %7s = Rp %9s%n",
                noUrut,
                this.barang.getNama(),
                this.kuantitas,
                Barang.formatRupiah(this.barang.hitungHargaJual()),
                Barang.formatRupiah(hitungSubtotal()));
    }
}

class Transaksi implements Diskonable, Cetakable {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3d30";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private String noTransaksi;
    private Pelanggan pelanggan;
    private List<ItemBelanja> daftarItem;
    private StrategiPromo strategiPromo;
    private int potonganPromo;
    private int poinDitukar;
    private int potonganPoin;
    private int uangBayar;
    private int poinDidapat;

    public Transaksi(String noTransaksi, Pelanggan pelanggan) {
        this.noTransaksi = noTransaksi;
        this.pelanggan = pelanggan;
        this.daftarItem = new ArrayList<>();
        this.strategiPromo = new PromoNormal();
        this.potonganPromo = 0;
        this.poinDitukar = 0;
        this.potonganPoin = 0;
        this.uangBayar = 0;
        this.poinDidapat = 0;
    }

    public static Barang cariBarangByKode(String kodeBarang, List<Barang> etalase) {
        if (kodeBarang == null || etalase == null) {
            return null;
        }
        String kodeNormal = kodeBarang.trim();
        for (Barang b : etalase) {
            if (b != null && b.getKode().equalsIgnoreCase(kodeNormal)) {
                return b;
            }
        }
        return null;
    }

    private List<String> buatRingkasanPembayaran() {
        List<String> baris = new ArrayList<>();
        baris.add("Total Belanja         : Rp " + Barang.formatRupiah(hitungTotalTagihan()));
        if (this.potonganPromo > 0) {
            baris.add("Promo (" + this.strategiPromo.getNamaPromo() + "): -Rp "
                    + Barang.formatRupiah(this.potonganPromo));
        } else {
            baris.add("Promo (" + this.strategiPromo.getNamaPromo() + "): Rp 0");
        }
        if (this.poinDitukar > 0) {
            baris.add("Redeem Poin (" + this.poinDitukar + " pt) : -Rp "
                    + Barang.formatRupiah(this.potonganPoin));
        }
        baris.add("Total Diskon Faktur   : -Rp " + Barang.formatRupiah(hitungNominalDiskon())
                + " [" + getLabelDiskon() + "]");
        baris.add("Total Tagihan Akhir   : Rp " + Barang.formatRupiah(hitungTotalAkhir()));
        baris.add("Uang Dibayar          : Rp " + Barang.formatRupiah(this.uangBayar));
        baris.add("Uang Kembalian        : Rp " + Barang.formatRupiah(hitungKembalian()));
        baris.add("Poin Transaksi Ini    : +" + Barang.formatRupiah(this.poinDidapat) + " poin");
        if (this.pelanggan != null) {
            baris.add("Status Pelanggan      : " + this.pelanggan.getRingkasanStatus());
        }
        return baris;
    }

    public String getNoTransaksi() { return this.noTransaksi; }
    public Pelanggan getPelanggan() { return this.pelanggan; }
    public StrategiPromo getStrategiPromo() { return this.strategiPromo; }
    public int getPotonganPromo() { return this.potonganPromo; }
    public int getPoinDitukar() { return this.poinDitukar; }
    public int getPotonganPoin() { return this.potonganPoin; }
    public int getUangBayar() { return this.uangBayar; }

    public void setUangBayar(int nominal) {
        this.uangBayar = (nominal >= 0) ? nominal : 0;
    }

    public boolean isKeranjangKosong() {
        return this.daftarItem.isEmpty();
    }

    public int hitungQtyDiKeranjang(Barang barang) {
        int total = 0;
        for (ItemBelanja item : this.daftarItem) {
            if (item.getBarang() == barang) {
                total += item.getKuantitas();
            }
        }
        return total;
    }

    public boolean tambahItem(Barang barang, int kuantitas) {
        if (barang == null || kuantitas <= 0 || !barang.isLayakJual()) {
            return false;
        }
        int totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(barang);
        if (!barang.isStokCukup(totalQtyBarangIni)) {
            return false;
        }
        this.daftarItem.add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public boolean tambahItem(Barang barang) {
        return tambahItem(barang, 1);
    }

    public boolean tambahItem(String kodeBarang, int kuantitas, List<Barang> etalase) {
        Barang target = cariBarangByKode(kodeBarang, etalase);
        if (target == null) {
            return false;
        }
        return tambahItem(target, kuantitas);
    }

    public int hitungTotalTagihan() {
        int total = 0;
        for (ItemBelanja item : this.daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public int terapkanStrategiPromo(StrategiPromo strategi) {
        this.strategiPromo = (strategi != null) ? strategi : new PromoNormal();
        int totalTagihan = hitungTotalTagihan();
        int potongan = this.strategiPromo.hitungPotonganPromo(this.daftarItem, totalTagihan);
        this.potonganPromo = Math.max(0, Math.min(totalTagihan, potongan));
        return this.potonganPromo;
    }

    public int hitungTotalSetelahPromo() {
        return Math.max(0, hitungTotalTagihan() - this.potonganPromo);
    }

    public int terapkanRedeemPoin(int jumlahPoin) {
        if (!(this.pelanggan instanceof PelangganMember)) {
            return 0;
        }
        if (jumlahPoin <= 0 || jumlahPoin > hitungTotalAkhir()) {
            return 0;
        }
        PelangganMember member = (PelangganMember) this.pelanggan;
        int potongan = member.redeemPoin(jumlahPoin);
        if (potongan > 0) {
            this.poinDitukar += jumlahPoin;
            this.potonganPoin += potongan;
        }
        return potongan;
    }

    public int hitungTotalAkhir() {
        return Math.max(0, hitungTotalSetelahPromo() - this.potonganPoin);
    }

    // Implementasi kontrak Multiple Interface 1: Diskonable
    @Override
    public int hitungNominalDiskon() {
        return this.potonganPromo + this.potonganPoin;
    }

    @Override
    public int hitungHargaSetelahDiskon() {
        return hitungTotalAkhir();
    }

    @Override
    public String getLabelDiskon() {
        if (hitungNominalDiskon() == 0) {
            return "NORMAL";
        }
        if (this.potonganPromo > 0 && this.potonganPoin > 0) {
            return this.strategiPromo.getNamaPromo() + " + Redeem " + this.poinDitukar + " poin";
        }
        if (this.potonganPromo > 0) {
            return this.strategiPromo.getNamaPromo();
        }
        return "Redeem " + this.poinDitukar + " poin";
    }

    // Implementasi kontrak Multiple Interface 2: Cetakable
    @Override
    public String formatTeksCetak() {
        String namaPlg = (this.pelanggan != null) ? this.pelanggan.getNamaPelanggan() : "-";
        return "[" + this.noTransaksi + "] " + namaPlg
                + " | Akhir: Rp " + Barang.formatRupiah(hitungTotalAkhir())
                + " | Diskon: Rp " + Barang.formatRupiah(hitungNominalDiskon())
                + " (" + getLabelDiskon() + ")";
    }

    @Override
    public void cetakKeKonsol() {
        cetakStruk();
    }

    public boolean isPembayaranCukup() {
        return !this.daftarItem.isEmpty() && this.uangBayar >= hitungTotalAkhir();
    }

    public int hitungKembalian() {
        int totalAkhir = hitungTotalAkhir();
        return (this.uangBayar >= totalAkhir) ? (this.uangBayar - totalAkhir) : 0;
    }

    public void prosesPelunasan() {
        if (!isPembayaranCukup()) {
            return;
        }
        for (ItemBelanja item : this.daftarItem) {
            if (item.getBarang() != null) {
                item.getBarang().kurangiStok(item.getKuantitas());
            }
        }
        if (this.pelanggan != null) {
            this.poinDidapat = this.pelanggan.prosesPoinBelanja(hitungTotalAkhir());
        }
    }

    public void cetakRingkasanKeranjang() {
        System.out.println("\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):");
        System.out.println("-".repeat(82));
        for (int i = 0; i < this.daftarItem.size(); i++) {
            this.daftarItem.get(i).tampilkanBarisItem(i + 1);
        }
        System.out.println("-".repeat(82));
        System.out.println("TOTAL TAGIHAN BELANJA : Rp " + Barang.formatRupiah(hitungTotalTagihan()));
    }

    public void cetakStruk() {
        System.out.println();
        System.out.println("=".repeat(82));
        System.out.println("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        System.out.println("=".repeat(82));
        System.out.println("No. Transaksi         : " + this.noTransaksi);
        System.out.println("Waktu Transaksi       : 01/12/2026 11:00 WIB");
        if (this.pelanggan != null) {
            System.out.println("Pelanggan             : " + this.pelanggan.getNamaPelanggan()
                    + " (" + this.pelanggan.getJenisPelanggan() + ")");
        }
        System.out.println("-".repeat(82));
        for (int i = 0; i < this.daftarItem.size(); i++) {
            ItemBelanja item = this.daftarItem.get(i);
            item.tampilkanBarisItem(i + 1);
            if (item.getBarang() != null) {
                System.out.println("   " + item.getBarang().getInfoKhusus());
            }
        }
        System.out.println("-".repeat(82));
        for (String baris : buatRingkasanPembayaran()) {
            System.out.println(baris);
        }
        System.out.println("=".repeat(82));
    }

    public void eksporNotaBerkas(String namaBerkas) {
        try (PrintWriter berkas = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(namaBerkas), StandardCharsets.UTF_8))) {
            berkas.print("==================================================================================\n");
            berkas.print("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n");
            berkas.print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n");
            berkas.print("==================================================================================\n");
            berkas.print("No. Transaksi         : " + this.noTransaksi + "\n");
            berkas.print("Waktu Transaksi       : 01/12/2026 11:00 WIB\n");
            berkas.print("Kasir / Engine        : PBO " + VERSI_PROGRAM
                    + " (Multiple Interfaces: Diskonable & Cetakable)\n");
            berkas.print("Identitas             : " + NAMA_PENGEMBANG + " | "
                    + namaMahasiswa + " (" + npmMahasiswa + " / " + kelasMahasiswa + ")\n");
            berkas.print("----------------------------------------------------------------------------------\n");
            berkas.printf(Locale.ROOT, "%-44s| %3s | %-12s | %-13s\n",
                    "Nama Barang", "Qty", "Harga", "Subtotal");
            berkas.print("----------------------------------------------------------------------------------\n");
            for (ItemBelanja item : this.daftarItem) {
                Barang b = item.getBarang();
                if (b == null) {
                    continue;
                }
                berkas.printf(Locale.ROOT, "%-44s| %3d | Rp %9s | Rp %10s\n",
                        b.getNama(),
                        item.getKuantitas(),
                        Barang.formatRupiah(b.hitungHargaJual()),
                        Barang.formatRupiah(item.hitungSubtotal()));
                berkas.print("   " + b.getInfoKhusus() + "\n");
            }
            berkas.print("----------------------------------------------------------------------------------\n");
            for (String baris : buatRingkasanPembayaran()) {
                berkas.print(baris + "\n");
            }
            berkas.print("==================================================================================\n");
            berkas.print("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n");
            berkas.print("                      Terima Kasih Atas Kunjungan Anda!\n");
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal menulis nota ke berkas '" + namaBerkas + "'.");
            return;
        }
        System.out.println("[INFO] Nota resmi berhasil diekspor ke '" + namaBerkas + "'");
    }
}

// ============================================================================
// KASIR CONTROLLER (POLIMORFISME INTERFACE: CETAKABLE, DISKONABLE, STRATEGIPROMO)
// ============================================================================

class Kasir {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3d30";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private static final int INPUT_VALID   = 1;
    private static final int INPUT_INVALID = 0;
    private static final int INPUT_EOF     = -1;

    private String prefixTransaksi;
    private List<Barang> etalase;
    private List<Pelanggan> daftarPelanggan;
    private List<StrategiPromo> daftarPromo;
    private List<Transaksi> riwayatTransaksi;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;
    private Scanner scanner;

    public Kasir(String prefixTransaksi) {
        this.prefixTransaksi = prefixTransaksi;
        this.etalase = new ArrayList<>();
        this.daftarPelanggan = new ArrayList<>();
        this.daftarPromo = new ArrayList<>();
        this.riwayatTransaksi = new ArrayList<>();
        this.totalPelangganTerlayani = 0;
        this.totalOmsetShift = 0;
        this.scanner = new Scanner(System.in);
        inisialisasiKatalog();
        inisialisasiPelanggan();
        inisialisasiPromo();
    }

    // 4 produk baseline Versi 3d30: Diskon 20%, Layak (Rumah Tangga), Layak (Konsumsi), & Rusak Berat
    private void inisialisasiKatalog() {
        this.etalase.clear();
        this.etalase.add(new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s",
                "Minuman", 7500, 50, "08-12-2026"));
        this.etalase.add(new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g",
                "Perlengkapan Rumah", 19500, 35, "BAIK"));
        this.etalase.add(new BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg",
                "Sembako", 28000, 50, "15-08-2027"));
        this.etalase.add(new BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml",
                "Perlengkapan Mandi", 24000, 25, "RUSAK_BERAT"));
    }

    private void inisialisasiPelanggan() {
        this.daftarPelanggan.clear();
        this.daftarPelanggan.add(new PelangganReguler("PLG-01", "Ibu Sari"));
        this.daftarPelanggan.add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        this.daftarPelanggan.add(new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"));
    }

    private void inisialisasiPromo() {
        this.daftarPromo.clear();
        this.daftarPromo.add(new PromoNormal());
        this.daftarPromo.add(new PromoJumatBerkah());
        this.daftarPromo.add(new PromoHariRaya());
        this.daftarPromo.add(new PromoBundling());
    }

    // Polymorphic Helper Method: menerima objek apa pun yang mengimplementasikan Cetakable
    public void cetakDokumenCetakable(Cetakable objekCetak) {
        if (objekCetak != null) {
            objekCetak.cetakKeKonsol();
        }
    }

    // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit
    public int hitungTotalPotensiDiskonEtalase() {
        int totalPotensi = 0;
        for (Diskonable itemDiskon : this.etalase) {
            if (itemDiskon != null) {
                totalPotensi += itemDiskon.hitungNominalDiskon();
            }
        }
        return totalPotensi;
    }

    private String buatNomorTransaksi(int urutan) {
        return String.format(Locale.ROOT, "%s%03d", this.prefixTransaksi, urutan);
    }

    private int bacaBilanganBulat(int[] hasil) {
        if (!this.scanner.hasNext()) {
            return INPUT_EOF;
        }
        if (this.scanner.hasNextInt()) {
            hasil[0] = this.scanner.nextInt();
            return INPUT_VALID;
        }
        this.scanner.next();
        if (this.scanner.hasNextLine()) {
            this.scanner.nextLine();
        }
        return INPUT_INVALID;
    }

    private String bacaTokenTeks() {
        if (!this.scanner.hasNext()) {
            return null;
        }
        return this.scanner.next().trim();
    }

    private boolean konfirmasiLanjutSesi() {
        System.out.print("\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ");
        int[] bufferInput = new int[1];
        if (bacaBilanganBulat(bufferInput) != INPUT_VALID) {
            return false;
        }
        return bufferInput[0] == 1;
    }

    private void cetakGarisPemisah(char karakter, int panjang) {
        System.out.println(String.valueOf(karakter).repeat(panjang));
    }

    public void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 82);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3d30)");
        System.out.println("      PBO ENGINE: MULTIPLE INTERFACES (IMPLEMENTS DISKONABLE, CETAKABLE)");
        System.out.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        cetakGarisPemisah('=', 82);
        System.out.println("Identitas Pengembang : " + NAMA_PENGEMBANG);
        cetakGarisPemisah('-', 82);
        System.out.println("Identitas Mahasiswa  :");
        System.out.println("Nama          : " + namaMahasiswa);
        System.out.println("NPM           : " + npmMahasiswa);
        System.out.println("Kelas         : " + kelasMahasiswa);
        System.out.println("Versi Program : " + VERSI_PROGRAM);
        cetakGarisPemisah('-', 82);
    }

    public void tampilkanFooterProgram() {
        cetakGarisPemisah('=', 82);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3d30 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang : " + NAMA_PENGEMBANG);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
        System.out.println("Versi Program : " + VERSI_PROGRAM);
        cetakGarisPemisah('=', 82);
    }

    public void tampilkanDetailKatalog() {
        System.out.println("\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:");
        cetakGarisPemisah('-', 82);
        for (Barang b : this.etalase) {
            cetakDokumenCetakable(b);
            System.out.println("Ringkasan Cetak : " + b.formatTeksCetak());
            cetakGarisPemisah('-', 82);
        }
        System.out.println("[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp "
                + Barang.formatRupiah(hitungTotalPotensiDiskonEtalase()));
    }

    public void tampilkanDaftarPelanggan() {
        System.out.println("\nDAFTAR PELANGGAN TERDAFTAR:");
        cetakGarisPemisah('-', 69);
        System.out.println("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
        cetakGarisPemisah('-', 69);
        for (int i = 0; i < this.daftarPelanggan.size(); i++) {
            System.out.printf(Locale.ROOT, "| %2d ", (i + 1));
            cetakDokumenCetakable(this.daftarPelanggan.get(i));
        }
        cetakGarisPemisah('-', 69);
    }

    public void tampilkanTabelEtalase() {
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
        cetakGarisPemisah('-', 118);
        System.out.println("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |");
        cetakGarisPemisah('-', 118);
        for (int i = 0; i < this.etalase.size(); i++) {
            this.etalase.get(i).tampilkanBaris(i + 1);
        }
        cetakGarisPemisah('-', 118);
    }

    private Pelanggan pilihPelanggan() {
        int[] bufferInput = new int[1];
        while (true) {
            tampilkanDaftarPelanggan();
            System.out.print("Pilih Nomor Pelanggan (1-" + this.daftarPelanggan.size() + "): ");
            int status = bacaBilanganBulat(bufferInput);
            if (status == INPUT_EOF) {
                return null;
            }
            if (status == INPUT_INVALID || bufferInput[0] < 1 || bufferInput[0] > this.daftarPelanggan.size()) {
                System.out.println("[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-"
                        + this.daftarPelanggan.size() + ".");
                continue;
            }
            return this.daftarPelanggan.get(bufferInput[0] - 1);
        }
    }

    private boolean tambahKeTransaksiDenganGuard(Transaksi trx, Barang target, int qty, String prefixOk) {
        if (!target.isLayakJual()) {
            System.out.println("[GALAT] Produk [" + target.getNama()
                    + "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!");
            return false;
        }
        if (!trx.tambahItem(target, qty)) {
            System.out.println("[GALAT] Stok tidak mencukupi! Sisa stok [" + target.getNama()
                    + "] adalah " + target.getStok() + ".");
            return false;
        }
        System.out.println("[OK] " + prefixOk + qty + " unit [" + target.getNama()
                + "] @ Rp " + Barang.formatRupiah(target.hitungHargaJual())
                + " berhasil dimasukkan ke keranjang belanja.");
        return true;
    }

    private boolean tanganiModeCepatSatuUnit(Transaksi trx) {
        int[] bufferInput = new int[1];
        System.out.print("Pilih Nomor Barang Cepat 1 Unit (1-" + this.etalase.size() + "): ");
        int status = bacaBilanganBulat(bufferInput);
        if (status == INPUT_EOF) {
            return false;
        }
        if (status == INPUT_INVALID || bufferInput[0] < 1 || bufferInput[0] > this.etalase.size()) {
            System.out.println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                    + this.etalase.size() + ".");
            return true;
        }
        Barang target = this.etalase.get(bufferInput[0] - 1);
        tambahKeTransaksiDenganGuard(trx, target, 1, "(Cepat 1 Unit) ");
        return true;
    }

    private boolean tanganiModeScanSku(Transaksi trx) {
        System.out.print("Masukkan Kode SKU Barang (misal BRG07): ");
        String kodeSku = bacaTokenTeks();
        if (kodeSku == null) {
            return false;
        }
        Barang target = Transaksi.cariBarangByKode(kodeSku, this.etalase);
        if (target == null) {
            System.out.println("[GALAT] Kode barang '" + kodeSku + "' tidak ditemukan di etalase!");
            return true;
        }
        if (!target.isLayakJual()) {
            System.out.println("[GALAT] Produk [" + target.getNama()
                    + "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!");
            return true;
        }
        int[] bufferInput = new int[1];
        System.out.print("Masukkan Kuantitas Beli: ");
        int statusQty = bacaBilanganBulat(bufferInput);
        if (statusQty == INPUT_EOF) {
            return false;
        }
        if (statusQty == INPUT_INVALID || bufferInput[0] <= 0) {
            System.out.println("[GALAT] Kuantitas harus bilangan bulat positif!");
            return true;
        }
        int qty = bufferInput[0];
        tambahKeTransaksiDenganGuard(trx, target, qty, "(Scan SKU " + target.getKode() + ") ");
        return true;
    }

    private boolean tanganiPemilihanStrategiPromo(Transaksi trx) {
        int[] bufferInput = new int[1];
        while (true) {
            System.out.println();
            cetakGarisPemisah('-', 82);
            System.out.println("PILIH STRATEGI PROMO TRANSAKSI:");
            for (int i = 0; i < this.daftarPromo.size(); i++) {
                StrategiPromo p = this.daftarPromo.get(i);
                System.out.printf(Locale.ROOT, "  %d. %-19s - %s%n",
                        (i + 1), p.getNamaPromo(), p.getDeskripsiPromo());
            }
            System.out.print("Pilih Strategi Promo (1-" + this.daftarPromo.size() + "): ");
            int statusPromo = bacaBilanganBulat(bufferInput);
            if (statusPromo == INPUT_EOF) {
                return false;
            }
            if (statusPromo == INPUT_INVALID || bufferInput[0] < 1 || bufferInput[0] > this.daftarPromo.size()) {
                System.out.println("[GALAT] Pilihan promo tidak valid! Masukkan angka 1-"
                        + this.daftarPromo.size() + ".");
                continue;
            }
            StrategiPromo dipilih = this.daftarPromo.get(bufferInput[0] - 1);
            int potongan = trx.terapkanStrategiPromo(dipilih);
            System.out.println("[PROMO] " + dipilih.getNamaPromo() + " diterapkan: -Rp "
                    + Barang.formatRupiah(potongan)
                    + ". Total setelah promo: Rp " + Barang.formatRupiah(trx.hitungTotalSetelahPromo()));
            return true;
        }
    }

    private boolean tanganiRedeemPoinMember(Transaksi trx, Pelanggan pelangganDipilih) {
        if (!(pelangganDipilih instanceof PelangganMember)) {
            return true;
        }
        PelangganMember member = (PelangganMember) pelangganDipilih;
        if (member.getPoin() < PelangganMember.MIN_REDEEM_POIN || trx.hitungTotalSetelahPromo() <= 0) {
            return true;
        }
        int[] bufferInput = new int[1];
        while (true) {
            System.out.print("\n[REDEEM POIN] Saldo Anda "
                    + Barang.formatRupiah(member.getPoin())
                    + " poin (min " + Barang.formatRupiah(PelangganMember.MIN_REDEEM_POIN)
                    + " poin, 1 poin = Rp 1). Masukkan poin ditukar (0 = lewati): ");
            int statusRedeem = bacaBilanganBulat(bufferInput);
            if (statusRedeem == INPUT_EOF) {
                return false;
            }
            if (statusRedeem == INPUT_INVALID) {
                System.out.println("[GALAT] Jumlah poin harus bilangan bulat!");
                continue;
            }
            int jmlPoin = bufferInput[0];
            if (jmlPoin == 0) {
                System.out.println("[INFO] Penukaran poin dilewati.");
                return true;
            }
            if (jmlPoin < 0) {
                System.out.println("[GALAT] Jumlah poin tidak boleh negatif!");
                continue;
            }
            if (jmlPoin < PelangganMember.MIN_REDEEM_POIN) {
                System.out.println("[GALAT] Penukaran poin minimal "
                        + Barang.formatRupiah(PelangganMember.MIN_REDEEM_POIN) + " poin!");
                continue;
            }
            if (jmlPoin > member.getPoin()) {
                System.out.println("[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: "
                        + Barang.formatRupiah(member.getPoin()) + " poin.");
                continue;
            }
            if (jmlPoin > trx.hitungTotalSetelahPromo()) {
                System.out.println("[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
                        + Barang.formatRupiah(trx.hitungTotalSetelahPromo()) + "!");
                continue;
            }
            int potongan = trx.terapkanRedeemPoin(jmlPoin);
            System.out.println("[OK] Berhasil menukar " + Barang.formatRupiah(jmlPoin)
                    + " poin (-Rp " + Barang.formatRupiah(potongan)
                    + "). Total tagihan akhir: Rp " + Barang.formatRupiah(trx.hitungTotalAkhir()));
            return true;
        }
    }

    public int prosesSatuPelanggan(int noUrutTransaksi) {
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi + " <<<");
        Pelanggan pelangganDipilih = pilihPelanggan();
        if (pelangganDipilih == null) {
            return 0;
        }
        System.out.println("[INFO] Melayani: " + pelangganDipilih.formatTeksCetak());

        Transaksi trx = new Transaksi(buatNomorTransaksi(noUrutTransaksi), pelangganDipilih);
        int[] bufferInput = new int[1];

        while (true) {
            tampilkanTabelEtalase();
            System.out.print("Pilih Nomor Barang (1-" + this.etalase.size()
                    + "), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ");

            int statusPilihan = bacaBilanganBulat(bufferInput);
            if (statusPilihan == INPUT_EOF) {
                return 0;
            }
            if (statusPilihan == INPUT_INVALID) {
                System.out.println("[GALAT] Pilihan tidak valid! Masukkan angka bulat.");
                continue;
            }
            int pilihan = bufferInput[0];

            if (pilihan == 0) {
                if (trx.isKeranjangKosong()) {
                    System.out.println("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
                    continue;
                }
                break;
            }

            if (pilihan == 9) {
                if (!tanganiModeCepatSatuUnit(trx)) {
                    return 0;
                }
                continue;
            }

            if (pilihan == 8) {
                if (!tanganiModeScanSku(trx)) {
                    return 0;
                }
                continue;
            }

            if (pilihan < 1 || pilihan > this.etalase.size()) {
                System.out.println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                        + this.etalase.size() + ".");
                continue;
            }

            Barang target = this.etalase.get(pilihan - 1);
            if (!target.isLayakJual()) {
                System.out.println("[GALAT] Produk [" + target.getNama()
                        + "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!");
                continue;
            }

            System.out.print("Masukkan Kuantitas Beli untuk [" + target.getNama() + "]: ");
            int statusQty = bacaBilanganBulat(bufferInput);
            if (statusQty == INPUT_EOF) {
                return 0;
            }
            if (statusQty == INPUT_INVALID || bufferInput[0] <= 0) {
                System.out.println("[GALAT] Kuantitas harus bilangan bulat positif!");
                continue;
            }
            tambahKeTransaksiDenganGuard(trx, target, bufferInput[0], "");
        }

        trx.cetakRingkasanKeranjang();

        if (!tanganiPemilihanStrategiPromo(trx)) {
            return 0;
        }

        if (!tanganiRedeemPoinMember(trx, pelangganDipilih)) {
            return 0;
        }

        while (true) {
            System.out.print("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            int statusBayar = bacaBilanganBulat(bufferInput);
            if (statusBayar == INPUT_EOF) {
                return 0;
            }
            if (statusBayar == INPUT_INVALID) {
                System.out.println("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.");
                continue;
            }
            int bayar = bufferInput[0];

            if (bayar < 0) {
                System.out.println("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.");
                continue;
            }

            trx.setUangBayar(bayar);
            if (trx.isPembayaranCukup()) {
                break;
            }

            int kekurangan = trx.hitungTotalAkhir() - trx.getUangBayar();
            System.out.println("[PERINGATAN] Uang kurang sebesar Rp " + Barang.formatRupiah(kekurangan)
                    + "! Silakan bayar pas atau lebih.");
        }

        trx.prosesPelunasan();
        this.riwayatTransaksi.add(trx);
        cetakDokumenCetakable(trx);
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");

        return trx.hitungTotalAkhir();
    }

    public void tampilkanRekapitulasiShift() {
        System.out.println();
        cetakGarisPemisah('=', 82);
        System.out.println("   LAPORAN REKAPITULASI SHIFT KASIR, AUDIT DISKONABLE & CETAKABLE");
        cetakGarisPemisah('=', 82);
        System.out.println("Total Pelanggan Terlayani : " + this.totalPelangganTerlayani + " Orang");
        System.out.println("Total Omset Penjualan     : Rp " + Barang.formatRupiah(this.totalOmsetShift));

        System.out.println("\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):");
        int totalDiskonShift = 0;
        for (Transaksi t : this.riwayatTransaksi) {
            System.out.println(" - " + t.formatTeksCetak());
            totalDiskonShift += t.hitungNominalDiskon();
        }
        System.out.println("Total Diskon Transaksi Shift   : Rp " + Barang.formatRupiah(totalDiskonShift));
        System.out.println("Potensi Diskon Unit Etalase    : Rp "
                + Barang.formatRupiah(hitungTotalPotensiDiskonEtalase()));

        System.out.println("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        cetakGarisPemisah('-', 95);
        System.out.println("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |");
        cetakGarisPemisah('-', 95);
        for (int i = 0; i < this.etalase.size(); i++) {
            Barang b = this.etalase.get(i);
            System.out.printf(Locale.ROOT,
                    "| %2d | %-6s | %-44s | %-18s | %9d |%n",
                    (i + 1), b.getKode(), b.getNama(), b.getKategori(), b.getStok());
        }
        cetakGarisPemisah('-', 95);
        tampilkanDaftarPelanggan();
    }

    public void jalankanShift() {
        tampilkanHeaderProgram();
        tampilkanDetailKatalog();
        do {
            this.totalPelangganTerlayani++;
            this.totalOmsetShift += prosesSatuPelanggan(this.totalPelangganTerlayani);
        } while (konfirmasiLanjutSesi());
        tampilkanRekapitulasiShift();
        tampilkanFooterProgram();
    }
}

public class Program_Kasir_3d30 {
    public static void main(String[] args) {
        Kasir kasir = new Kasir("TRX261201-");
        kasir.jalankanShift();
    }
}
// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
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
 *    - Method `Kasir.cetakDokumenCetakable(Cetakable objekCetak)` mampu
 *      memproses `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi`
 *      walaupun keempatnya tidak berbagi superclass yang sama (selain `Object`).
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa menambahkan kata kunci `public` saat meng-override method dari
 *      interface (semua method interface di Java otomatis bersifat `public`).
 *    - Menyamakan total diskon `Transaksi` hanya dengan `potonganPromo`, padahal
 *      `hitungNominalDiskon()` pada faktur harus menjumlahkan `potonganPromo + potonganPoin`.
 * ============================================================================
 */
// endregion
