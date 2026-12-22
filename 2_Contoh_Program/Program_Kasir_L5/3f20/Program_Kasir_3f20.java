// region HEADER & DOKUMENTASI VERSI 3f20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f20 (JAVA)
 * ============================================================================
 * Nama Program  : Program_Kasir_3f20.java
 * Versi Program : Versi 3f20 (Robust Exception Handling: Custom Exception Hierarchy)
 *
 * Deskripsi & Evolusi dari Versi 3f10 ke Versi 3f20:
 * Pada Versi 3e20 dan 3f10, kita sudah memisahkan persistensi ke Repository/DAO
 * CSV serta melindungi input angka dan pembacaan berkas memakai try-catch-finally
 * bawaan Java (NumberFormatException, IOException). Namun pesan error bawaan
 * bahasa tidak memahami aturan bisnis toko ritel: ketika stok kurang, barang
 * kedaluwarsa, poin kurang, atau uang bayar kurang, metode bisnis sebelumnya
 * hanya mengembalikan boolean false atau 0 tanpa konteks angka yang terstruktur.
 * Pada Versi 3f20, kita membangun Hierarki Custom Checked Exception:
 * 1. Induk Hierarki:
 *    - `class KasirException extends Exception` (Checked Exception khusus domain)
 * 2. 4 Subclass Konkret Pembawa Konteks Domain:
 *    - `StokTidakCukupException`        (kodeBarang, diminta, stokTersedia)
 *    - `BarangTidakLayakJualException`  (kodeBarang, statusKelayakan)
 *    - `PoinTidakCukupException`        (poinDiminta, saldoTersedia)
 *    - `PembayaranKurangException`      (tagihanAkhir, uangDibayar, getKekurangan())
 * 3. Kontrak `throws` di Lapisan Domain (Model) vs Multi-Catch di `Kasir` (Controller):
 *    - `Transaksi.tambahItem(...)` throws StokTidakCukupException, BarangTidakLayakJualException
 *    - `PelangganMember.redeemPoin(...)` throws PoinTidakCukupException
 *    - `Transaksi.prosesPelunasan(int)` throws PembayaranKurangException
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
 * Standar Penamaan Internasional (Oracle Java Code Conventions):
 * - Exception / Class / Interface : PascalCase dengan akhiran `Exception`
 *   (`KasirException`, `StokTidakCukupException`, `BarangTidakLayakJualException`).
 * - Method / Atribut              : camelCase (`prosesPelunasan`, `getKekurangan`).
 * - Konstanta                     : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `HEADER_CSV`).
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di C++, kita membuat custom exception dengan mewarisi `std::runtime_error`
 *   (contoh: `class StokTidakCukupException : public KasirException`), tetapi C++
 *   tidak mewajibkan deklarasi `throws` pada tanda tangan fungsi (unchecked).
 * - Di Java, mewarisi `Exception` (bukan `RuntimeException`) menjadikan kelas
 *   tersebut *Checked Exception*: compiler `javac` memaksa method domain
 *   menulis `throws ...` dan memaksa pemanggil (`Kasir`) membungkusnya dalam
 *   blok `try { ... } catch (...)` agar tidak ada error bisnis yang terlewat.
 * ============================================================================
 */
// endregion

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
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
// HIERARKI CUSTOM CHECKED EXCEPTION DOMAIN KASIR (3f20)
// ============================================================================

/**
 * Kelas induk Checked Exception untuk seluruh pelanggaran aturan bisnis kasir.
 * Karena mewarisi `Exception` (bukan `RuntimeException`), compiler Java wajib
 * memastikan pemanggil menangani exception ini melalui `try-catch` atau `throws`.
 */
class KasirException extends Exception {
    public KasirException(String pesan) {
        super(pesan);
    }
}

/**
 * Dilempar saat kuantitas belanja melebihi sisa stok produk yang tersedia.
 */
class StokTidakCukupException extends KasirException {
    private final String kodeBarang;
    private final int diminta;
    private final int stokTersedia;

    public StokTidakCukupException(String kodeBarang, int diminta, int stokTersedia, String pesan) {
        super(pesan);
        this.kodeBarang = kodeBarang;
        this.diminta = diminta;
        this.stokTersedia = stokTersedia;
    }

    public String getKodeBarang() { return this.kodeBarang; }
    public int getDiminta() { return this.diminta; }
    public int getStokTersedia() { return this.stokTersedia; }
}

/**
 * Dilempar saat produk yang hendak dimasukkan ke keranjang sudah kedaluwarsa,
 * kemasan rusak berat, atau stok nol sehingga dilarang dijual.
 */
class BarangTidakLayakJualException extends KasirException {
    private final String kodeBarang;
    private final String statusKelayakan;

    public BarangTidakLayakJualException(String kodeBarang, String statusKelayakan, String pesan) {
        super(pesan);
        this.kodeBarang = kodeBarang;
        this.statusKelayakan = statusKelayakan;
    }

    public String getKodeBarang() { return this.kodeBarang; }
    public String getStatusKelayakan() { return this.statusKelayakan; }
}

/**
 * Dilempar saat member mencoba menukar poin di bawah batas minimal atau
 * melebihi saldo poin aktif miliknya.
 */
class PoinTidakCukupException extends KasirException {
    private final int poinDiminta;
    private final int saldoTersedia;

    public PoinTidakCukupException(int poinDiminta, int saldoTersedia, String pesan) {
        super(pesan);
        this.poinDiminta = poinDiminta;
        this.saldoTersedia = saldoTersedia;
    }

    public int getPoinDiminta() { return this.poinDiminta; }
    public int getSaldoTersedia() { return this.saldoTersedia; }
}

/**
 * Dilempar saat uang tunai pembayaran kurang dari total tagihan akhir faktur.
 */
class PembayaranKurangException extends KasirException {
    private final int tagihanAkhir;
    private final int uangDibayar;

    public PembayaranKurangException(int tagihanAkhir, int uangDibayar, String pesan) {
        super(pesan);
        this.tagihanAkhir = tagihanAkhir;
        this.uangDibayar = uangDibayar;
    }

    public int getTagihanAkhir() { return this.tagihanAkhir; }
    public int getUangDibayar() { return this.uangDibayar; }

    public int getKekurangan() {
        return Math.max(0, this.tagihanAkhir - this.uangDibayar);
    }
}

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

/**
 * Kontrak entitas yang memiliki perhitungan potongan harga dan harga akhir.
 */
interface Diskonable {
    int hitungNominalDiskon();
    int hitungHargaSetelahDiskon();
    String getLabelDiskon();
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkap ke konsol.
 */
interface Cetakable {
    String formatTeksCetak();
    void cetakKeKonsol();
}

/**
 * Kontrak Strategy Pattern agar promo dapat ditukar saat checkout.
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
        // Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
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

    public abstract boolean isLayakJual();
    public abstract int hitungHargaJual();
    public abstract String getLabelStatusJual();
    public abstract String getJenisSubclass();
    public abstract String getInfoKhusus();
    public abstract String getNilaiInfoKhususCsv();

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
            System.out.println("[PERINGATAN] Format tanggal kadaluarsa tidak valid (" + this.tanggalKadaluarsa + "): " + e.getMessage());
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
    public String getNilaiInfoKhususCsv() {
        return this.tanggalKadaluarsa;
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
    public String getNilaiInfoKhususCsv() {
        return this.kondisiKemasan;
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

    /**
     * Menukar poin member dengan potongan Rupiah (1 poin = Rp 1).
     * Melempar PoinTidakCukupException jika jumlah di bawah minimal atau melebihi saldo.
     */
    public int redeemPoin(int jumlahPoin) throws PoinTidakCukupException {
        if (jumlahPoin < MIN_REDEEM_POIN) {
            throw new PoinTidakCukupException(
                    jumlahPoin,
                    this.poin,
                    "Penukaran minimal " + Barang.formatRupiah(MIN_REDEEM_POIN)
                            + " poin (diminta: " + Barang.formatRupiah(jumlahPoin)
                            + " poin, saldo Anda: " + Barang.formatRupiah(this.poin) + " poin).");
        }
        if (jumlahPoin > this.poin) {
            throw new PoinTidakCukupException(
                    jumlahPoin,
                    this.poin,
                    "Saldo poin tidak mencukupi (diminta: " + Barang.formatRupiah(jumlahPoin)
                            + " poin, saldo Anda: " + Barang.formatRupiah(this.poin) + " poin).");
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
// ITEMBELANJA & TRANSAKSI (MULTIPLE INTERFACES + CUSTOM EXCEPTIONS)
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
    private static final String VERSI_PROGRAM   = "Versi 3f20";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";
    public static final String WAKTU_TRANSAKSI_DEFAULT = "01/12/2026 11:00 WIB";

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
    public List<ItemBelanja> getDaftarItem() { return this.daftarItem; }
    public StrategiPromo getStrategiPromo() { return this.strategiPromo; }
    public int getPotonganPromo() { return this.potonganPromo; }
    public int getPoinDitukar() { return this.poinDitukar; }
    public int getPotonganPoin() { return this.potonganPoin; }
    public int getUangBayar() { return this.uangBayar; }
    public int getPoinDidapat() { return this.poinDidapat; }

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

    /**
     * Menambahkan produk ke keranjang sambil menegakkan aturan bisnis melalui
     * Custom Checked Exception (`BarangTidakLayakJualException` & `StokTidakCukupException`).
     */
    public boolean tambahItem(Barang barang, int kuantitas)
            throws StokTidakCukupException, BarangTidakLayakJualException {
        if (barang == null || kuantitas <= 0) {
            return false;
        }
        if (!barang.isLayakJual()) {
            throw new BarangTidakLayakJualException(
                    barang.getKode(),
                    barang.getLabelStatusJual(),
                    "Produk [" + barang.getKode() + " - " + barang.getNama()
                            + "] berstatus " + barang.getLabelStatusJual() + " dan dilarang dijual!");
        }
        int totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(barang);
        if (!barang.isStokCukup(totalQtyBarangIni)) {
            throw new StokTidakCukupException(
                    barang.getKode(),
                    totalQtyBarangIni,
                    barang.getStok(),
                    "Stok [" + barang.getKode() + " - " + barang.getNama()
                            + "] tidak mencukupi (diminta: " + totalQtyBarangIni
                            + ", stok tersedia: " + barang.getStok() + ").");
        }
        this.daftarItem.add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public boolean tambahItem(Barang barang)
            throws StokTidakCukupException, BarangTidakLayakJualException {
        return tambahItem(barang, 1);
    }

    public boolean tambahItem(String kodeBarang, int kuantitas, List<Barang> etalase)
            throws StokTidakCukupException, BarangTidakLayakJualException {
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

    public int terapkanRedeemPoin(int jumlahPoin) throws PoinTidakCukupException {
        if (!(this.pelanggan instanceof PelangganMember)) {
            return 0;
        }
        if (jumlahPoin == 0) {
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

    /**
     * Memvalidasi kecukupan pembayaran sebelum memotong stok dan menambah poin.
     * Melempar PembayaranKurangException jika uang dibayar lebih kecil dari tagihan akhir.
     */
    public void prosesPelunasan(int uangDibayar) throws PembayaranKurangException {
        if (this.daftarItem.isEmpty()) {
            return;
        }
        int totalAkhir = hitungTotalAkhir();
        if (uangDibayar < totalAkhir) {
            int kekurangan = totalAkhir - uangDibayar;
            throw new PembayaranKurangException(
                    totalAkhir,
                    uangDibayar,
                    "Uang dibayar Rp " + Barang.formatRupiah(uangDibayar)
                            + " kurang Rp " + Barang.formatRupiah(kekurangan)
                            + " dari tagihan Rp " + Barang.formatRupiah(totalAkhir) + "!");
        }
        this.uangBayar = uangDibayar;
        for (ItemBelanja item : this.daftarItem) {
            if (item.getBarang() != null) {
                item.getBarang().kurangiStok(item.getKuantitas());
            }
        }
        if (this.pelanggan != null) {
            this.poinDidapat = this.pelanggan.prosesPoinBelanja(totalAkhir);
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
        System.out.println("Waktu Transaksi       : " + WAKTU_TRANSAKSI_DEFAULT);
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
            berkas.print("Waktu Transaksi       : " + WAKTU_TRANSAKSI_DEFAULT + "\n");
            berkas.print("Kasir / Engine        : PBO " + VERSI_PROGRAM
                    + " (Custom Exception Hierarchy: KasirException)\n");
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
// LAPISAN PERSISTENCE: REPOSITORY MASTER & DAO RIWAYAT (TRY-CATCH-FINALLY)
// ============================================================================

interface BarangRepository {
    List<Barang> muatSemua();
    void simpanSemua(List<Barang> daftarBarang);
}

interface PelangganRepository {
    List<Pelanggan> muatSemua();
    void simpanSemua(List<Pelanggan> daftarPelanggan);
}

interface TransaksiDao {
    void simpanTransaksi(Transaksi trx);
    int hitungJumlahTransaksiTersimpan();
    List<String> muatRingkasanRiwayat();
}

class CsvBarangRepository implements BarangRepository {
    private static final String HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";
    private final String pathCsv;

    public CsvBarangRepository(String pathCsv) {
        this.pathCsv = pathCsv;
    }

    private List<Barang> buatSeedAwal() {
        List<Barang> seed = new ArrayList<>();
        seed.add(new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g",
                "Minuman", 18000, 30, "05-12-2026"));
        seed.add(new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g",
                "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"));
        seed.add(new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg",
                "Sembako", 16500, 40, "18-11-2027"));
        seed.add(new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g",
                "Makanan Cepat Saji", 3500, 100, "01-11-2026"));
        return seed;
    }

    private static String bersihkanTeksCsv(String teks) {
        return (teks == null) ? "" : teks.replace(";", ",").trim();
    }

    @Override
    public List<Barang> muatSemua() {
        File berkas = new File(this.pathCsv);
        if (!berkas.exists() || berkas.length() == 0) {
            List<Barang> seed = buatSeedAwal();
            try {
                simpanSemua(seed);
                System.out.println("[RECOVERY] Berkas '" + this.pathCsv + "' belum ada; seed 4 produk baseline dibuat.");
            } finally {
                System.out.println("[FINALLY] Sumber daya pembaca katalog '" + this.pathCsv + "' ditutup dengan aman.");
            }
            return seed;
        }

        List<Barang> hasil = new ArrayList<>();
        BufferedReader pembaca = null;
        int nomorBaris = 0;
        try {
            pembaca = new BufferedReader(
                    new InputStreamReader(new FileInputStream(berkas), StandardCharsets.UTF_8));
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                nomorBaris++;
                String bersih = baris.trim();
                if (bersih.isEmpty() || bersih.startsWith("kode;")) {
                    continue;
                }
                String[] kolom = bersih.split(";", -1);
                if (kolom.length < 7) {
                    System.out.println("[CSV-WARN] Baris #" + nomorBaris
                            + " pada '" + this.pathCsv + "' dilewati (kolom kurang dari 7): " + bersih);
                    continue;
                }
                String kode = kolom[0].trim();
                String nama = kolom[1].trim();
                String kategori = kolom[2].trim();
                int harga;
                int stok;
                try {
                    harga = Integer.parseInt(kolom[3].trim());
                    stok = Integer.parseInt(kolom[4].trim());
                } catch (NumberFormatException e) {
                    System.out.println("[CSV-WARN] Baris #" + nomorBaris
                            + " pada '" + this.pathCsv + "' dilewati (angka harga/stok tidak valid): " + bersih);
                    continue;
                }
                String jenisSubclass = kolom[5].trim();
                String infoKhusus = kolom[6].trim();

                if ("BarangRumahTangga".equalsIgnoreCase(jenisSubclass)
                        || "RUMAH_TANGGA".equalsIgnoreCase(jenisSubclass)) {
                    hasil.add(new BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus));
                } else {
                    hasil.add(new BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus));
                }
            }
        } catch (IOException e) {
            System.out.println("[RECOVERY] Gagal membaca '" + this.pathCsv + "' (" + e.getMessage()
                    + "); memuat seed awal.");
            return buatSeedAwal();
        } finally {
            if (pembaca != null) {
                try {
                    pembaca.close();
                    System.out.println("[FINALLY] Aliran pembaca katalog '" + this.pathCsv + "' ditutup aman.");
                } catch (IOException e) {
                    System.out.println("[CSV-WARN] Gagal menutup aliran pembaca '" + this.pathCsv + "'.");
                }
            }
        }

        if (hasil.isEmpty()) {
            List<Barang> seed = buatSeedAwal();
            simpanSemua(seed);
            System.out.println("[RECOVERY] Tidak ada baris valid di '" + this.pathCsv + "'; seed awal dipulihkan.");
            return seed;
        }
        return hasil;
    }

    @Override
    public void simpanSemua(List<Barang> daftarBarang) {
        if (daftarBarang == null) {
            return;
        }
        try (PrintWriter penulis = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(this.pathCsv, false), StandardCharsets.UTF_8))) {
            penulis.print(HEADER_CSV + "\n");
            for (Barang b : daftarBarang) {
                if (b == null) {
                    continue;
                }
                penulis.print(bersihkanTeksCsv(b.getKode()) + ";"
                        + bersihkanTeksCsv(b.getNama()) + ";"
                        + bersihkanTeksCsv(b.getKategori()) + ";"
                        + b.getHarga() + ";"
                        + b.getStok() + ";"
                        + bersihkanTeksCsv(b.getJenisSubclass()) + ";"
                        + bersihkanTeksCsv(b.getNilaiInfoKhususCsv()) + "\n");
            }
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal menyimpan katalog ke '" + this.pathCsv + "'.");
        }
    }
}

class CsvPelangganRepository implements PelangganRepository {
    private static final String HEADER_CSV = "id;nama;tipe;no_member;poin";
    private final String pathCsv;

    public CsvPelangganRepository(String pathCsv) {
        this.pathCsv = pathCsv;
    }

    private List<Pelanggan> buatSeedAwal() {
        List<Pelanggan> seed = new ArrayList<>();
        seed.add(new PelangganReguler("PLG-01", "Ibu Sari"));
        seed.add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        seed.add(new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0));
        return seed;
    }

    private static String bersihkanTeksCsv(String teks) {
        return (teks == null) ? "" : teks.replace(";", ",").trim();
    }

    @Override
    public List<Pelanggan> muatSemua() {
        File berkas = new File(this.pathCsv);
        if (!berkas.exists() || berkas.length() == 0) {
            List<Pelanggan> seed = buatSeedAwal();
            simpanSemua(seed);
            System.out.println("[RECOVERY] Berkas '" + this.pathCsv + "' belum ada; seed 3 pelanggan dibuat.");
            return seed;
        }

        List<Pelanggan> hasil = new ArrayList<>();
        BufferedReader pembaca = null;
        int nomorBaris = 0;
        try {
            pembaca = new BufferedReader(
                    new InputStreamReader(new FileInputStream(berkas), StandardCharsets.UTF_8));
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                nomorBaris++;
                String bersih = baris.trim();
                if (bersih.isEmpty() || bersih.startsWith("id;")) {
                    continue;
                }
                String[] kolom = bersih.split(";", -1);
                if (kolom.length < 5) {
                    System.out.println("[CSV-WARN] Baris #" + nomorBaris
                            + " pada '" + this.pathCsv + "' dilewati (kolom kurang dari 5).");
                    continue;
                }
                String id = kolom[0].trim();
                String nama = kolom[1].trim();
                String tipe = kolom[2].trim();
                String noMember = kolom[3].trim();
                int poin;
                try {
                    poin = Integer.parseInt(kolom[4].trim());
                } catch (NumberFormatException e) {
                    System.out.println("[CSV-WARN] Baris #" + nomorBaris
                            + " pada '" + this.pathCsv + "' memiliki poin tidak valid; diset 0.");
                    poin = 0;
                }

                if ("Member".equalsIgnoreCase(tipe)) {
                    hasil.add(new PelangganMember(id, nama, noMember, poin));
                } else {
                    hasil.add(new PelangganReguler(id, nama));
                }
            }
        } catch (IOException e) {
            System.out.println("[RECOVERY] Gagal membaca '" + this.pathCsv + "', memuat seed awal.");
            return buatSeedAwal();
        } finally {
            if (pembaca != null) {
                try {
                    pembaca.close();
                } catch (IOException e) {
                    System.out.println("[CSV-WARN] Gagal menutup aliran pembaca '" + this.pathCsv + "'.");
                }
            }
        }

        if (hasil.isEmpty()) {
            List<Pelanggan> seed = buatSeedAwal();
            simpanSemua(seed);
            System.out.println("[RECOVERY] Tidak ada data pelanggan valid; seed awal dipulihkan.");
            return seed;
        }
        return hasil;
    }

    @Override
    public void simpanSemua(List<Pelanggan> daftarPelanggan) {
        if (daftarPelanggan == null) {
            return;
        }
        try (PrintWriter penulis = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(this.pathCsv, false), StandardCharsets.UTF_8))) {
            penulis.print(HEADER_CSV + "\n");
            for (Pelanggan p : daftarPelanggan) {
                if (p == null) {
                    continue;
                }
                String noMember = "-";
                int poin = 0;
                if (p instanceof PelangganMember) {
                    PelangganMember m = (PelangganMember) p;
                    noMember = m.getNoMember();
                    poin = m.getPoin();
                }
                penulis.print(bersihkanTeksCsv(p.getIdPelanggan()) + ";"
                        + bersihkanTeksCsv(p.getNamaPelanggan()) + ";"
                        + bersihkanTeksCsv(p.getJenisPelanggan()) + ";"
                        + bersihkanTeksCsv(noMember) + ";"
                        + poin + "\n");
            }
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal menyimpan data pelanggan ke '" + this.pathCsv + "'.");
        }
    }
}

class CsvTransaksiDao implements TransaksiDao {
    private static final String HEADER_RIWAYAT_CSV =
            "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;"
            + "potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat";
    private static final String HEADER_DETAIL_CSV =
            "no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal";

    private final String pathHeaderCsv;
    private final String pathDetailCsv;

    public CsvTransaksiDao(String pathHeaderCsv, String pathDetailCsv) {
        this.pathHeaderCsv = pathHeaderCsv;
        this.pathDetailCsv = pathDetailCsv;
    }

    private static String bersihkanTeksCsv(String teks) {
        return (teks == null) ? "" : teks.replace(";", ",").trim();
    }

    private static int parseIntAman(String nilai, int nilaiBawaan) {
        try {
            return Integer.parseInt(nilai.trim());
        } catch (NumberFormatException e) {
            System.out.println("[CSV-WARN] Nilai numerik tidak valid di DAO ('" + nilai + "'); memakai nilai bawaan " + nilaiBawaan + ".");
            return nilaiBawaan;
        }
    }

    private boolean perluTulisHeader(String pathBerkas) {
        File berkas = new File(pathBerkas);
        return !berkas.exists() || berkas.length() == 0;
    }

    @Override
    public void simpanTransaksi(Transaksi trx) {
        if (trx == null) {
            return;
        }
        boolean headerBaru = perluTulisHeader(this.pathHeaderCsv);
        boolean detailBaru = perluTulisHeader(this.pathDetailCsv);

        try (PrintWriter penulisHdr = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(this.pathHeaderCsv, true), StandardCharsets.UTF_8))) {
            if (headerBaru) {
                penulisHdr.print(HEADER_RIWAYAT_CSV + "\n");
            }
            Pelanggan p = trx.getPelanggan();
            String idPelanggan = (p != null) ? p.getIdPelanggan() : "-";
            String namaPelanggan = (p != null) ? p.getNamaPelanggan() : "-";
            String namaPromo = (trx.getStrategiPromo() != null)
                    ? trx.getStrategiPromo().getNamaPromo()
                    : "Tanpa Promo";

            penulisHdr.print(bersihkanTeksCsv(trx.getNoTransaksi()) + ";"
                    + bersihkanTeksCsv(Transaksi.WAKTU_TRANSAKSI_DEFAULT) + ";"
                    + bersihkanTeksCsv(idPelanggan) + ";"
                    + bersihkanTeksCsv(namaPelanggan) + ";"
                    + trx.hitungTotalTagihan() + ";"
                    + bersihkanTeksCsv(namaPromo) + ";"
                    + trx.getPotonganPromo() + ";"
                    + trx.getPoinDitukar() + ";"
                    + trx.getPotonganPoin() + ";"
                    + trx.hitungTotalAkhir() + ";"
                    + trx.getUangBayar() + ";"
                    + trx.hitungKembalian() + ";"
                    + trx.getPoinDidapat() + "\n");
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal menulis header transaksi ke '" + this.pathHeaderCsv + "'.");
            return;
        }

        int jumlahBarisDetail = 0;
        try (PrintWriter penulisDet = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(this.pathDetailCsv, true), StandardCharsets.UTF_8))) {
            if (detailBaru) {
                penulisDet.print(HEADER_DETAIL_CSV + "\n");
            }
            for (ItemBelanja item : trx.getDaftarItem()) {
                if (item == null || item.getBarang() == null) {
                    continue;
                }
                Barang b = item.getBarang();
                penulisDet.print(bersihkanTeksCsv(trx.getNoTransaksi()) + ";"
                        + bersihkanTeksCsv(b.getKode()) + ";"
                        + bersihkanTeksCsv(b.getNama()) + ";"
                        + item.getKuantitas() + ";"
                        + b.hitungHargaJual() + ";"
                        + item.hitungSubtotal() + "\n");
                jumlahBarisDetail++;
            }
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal menulis detail item ke '" + this.pathDetailCsv + "'.");
            return;
        }

        System.out.println("[DAO] Transaksi " + trx.getNoTransaksi()
                + " (" + jumlahBarisDetail + " baris detail) disimpan ke "
                + this.pathHeaderCsv + " & " + this.pathDetailCsv + ".");
    }

    @Override
    public int hitungJumlahTransaksiTersimpan() {
        File berkas = new File(this.pathHeaderCsv);
        if (!berkas.exists() || berkas.length() == 0) {
            return 0;
        }
        int jumlah = 0;
        try (BufferedReader pembaca = new BufferedReader(
                new InputStreamReader(new FileInputStream(berkas), StandardCharsets.UTF_8))) {
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                String bersih = baris.trim();
                if (bersih.isEmpty() || bersih.startsWith("no_transaksi;")) {
                    continue;
                }
                jumlah++;
            }
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal membaca jumlah transaksi '" + this.pathHeaderCsv + "': " + e.getMessage());
            return 0;
        }
        return jumlah;
    }

    @Override
    public List<String> muatRingkasanRiwayat() {
        List<String> ringkasan = new ArrayList<>();
        File berkas = new File(this.pathHeaderCsv);
        if (!berkas.exists() || berkas.length() == 0) {
            return ringkasan;
        }
        try (BufferedReader pembaca = new BufferedReader(
                new InputStreamReader(new FileInputStream(berkas), StandardCharsets.UTF_8))) {
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                String bersih = baris.trim();
                if (bersih.isEmpty() || bersih.startsWith("no_transaksi;")) {
                    continue;
                }
                String[] kolom = bersih.split(";", -1);
                if (kolom.length < 13) {
                    continue;
                }
                String noTrx = kolom[0].trim();
                String waktu = kolom[1].trim();
                String idPlg = kolom[2].trim();
                String namaPlg = kolom[3].trim();
                String namaPromo = kolom[5].trim();
                int potPromo = parseIntAman(kolom[6], 0);
                int poinTukar = parseIntAman(kolom[7], 0);
                int totalAkhir = parseIntAman(kolom[9], 0);
                int poinDapat = parseIntAman(kolom[12], 0);

                ringkasan.add("[" + noTrx + " | " + waktu + "] " + namaPlg + " (" + idPlg + ")"
                        + " | Akhir: Rp " + Barang.formatRupiah(totalAkhir)
                        + " | Promo: " + namaPromo + " (-Rp " + Barang.formatRupiah(potPromo) + ")"
                        + " | Redeem: " + poinTukar + " pt | Poin: +" + poinDapat);
            }
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal memuat riwayat dari '" + this.pathHeaderCsv + "'.");
        }
        return ringkasan;
    }
}

// ============================================================================
// KASIR CONTROLLER (MULTI-CATCH CUSTOM EXCEPTION + REPOSITORY + DAO)
// ============================================================================

class Kasir {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3f20";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private static final int INPUT_VALID   = 1;
    private static final int INPUT_INVALID = 0;
    private static final int INPUT_EOF     = -1;

    private final String prefixTransaksi;
    private final BarangRepository barangRepo;
    private final PelangganRepository pelangganRepo;
    private final TransaksiDao transaksiDao;

    private List<Barang> etalase;
    private List<Pelanggan> daftarPelanggan;
    private final List<StrategiPromo> daftarPromo;
    private final List<Transaksi> riwayatTransaksi;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;
    private final Scanner scanner;

    public Kasir(String prefixTransaksi,
                 BarangRepository barangRepo,
                 PelangganRepository pelangganRepo,
                 TransaksiDao transaksiDao) {
        this.prefixTransaksi = prefixTransaksi;
        this.barangRepo = barangRepo;
        this.pelangganRepo = pelangganRepo;
        this.transaksiDao = transaksiDao;

        this.etalase = this.barangRepo.muatSemua();
        this.daftarPelanggan = this.pelangganRepo.muatSemua();
        this.daftarPromo = new ArrayList<>();
        this.riwayatTransaksi = new ArrayList<>();
        this.totalPelangganTerlayani = 0;
        this.totalOmsetShift = 0;
        this.scanner = new Scanner(System.in);
        inisialisasiPromo();
    }

    private void inisialisasiPromo() {
        this.daftarPromo.clear();
        this.daftarPromo.add(new PromoNormal());
        this.daftarPromo.add(new PromoJumatBerkah());
        this.daftarPromo.add(new PromoHariRaya());
        this.daftarPromo.add(new PromoBundling());
    }

    public void cetakDokumenCetakable(Cetakable objekCetak) {
        if (objekCetak != null) {
            objekCetak.cetakKeKonsol();
        }
    }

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

    /**
     * Membaca bilangan bulat dengan try-catch NumberFormatException agar input
     * huruf atau simbol tidak menyebabkan crash (fondasi dari Versi 3f10).
     */
    private int bacaBilanganBulat(int[] hasil) {
        if (!this.scanner.hasNext()) {
            return INPUT_EOF;
        }
        String token = this.scanner.next();
        try {
            hasil[0] = Integer.parseInt(token.trim());
            return INPUT_VALID;
        } catch (NumberFormatException e) {
            if (this.scanner.hasNextLine()) {
                this.scanner.nextLine();
            }
            return INPUT_INVALID;
        }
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
        int status = bacaBilanganBulat(bufferInput);
        if (status != INPUT_VALID) {
            if (status == INPUT_INVALID) {
                System.out.println("[GALAT] Input konfirmasi tidak valid; shift kasir ditutup dengan aman.");
            }
            return false;
        }
        return bufferInput[0] == 1;
    }

    private void cetakGarisPemisah(char karakter, int panjang) {
        System.out.println(String.valueOf(karakter).repeat(panjang));
    }

    public void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 82);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f20)");
        System.out.println("       PBO ENGINE: CUSTOM EXCEPTION HIERARCHY (KASIREXCEPTION & SUBCLASS)");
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
        System.out.println("[DAO INIT] Jumlah transaksi tersimpan di disk: "
                + this.transaksiDao.hitungJumlahTransaksiTersimpan()
                + " | Nomor nota berikutnya: "
                + buatNomorTransaksi(this.transaksiDao.hitungJumlahTransaksiTersimpan() + 1));
    }

    public void tampilkanFooterProgram() {
        cetakGarisPemisah('=', 82);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3f20 Selesai Dieksekusi dengan Bersih & Tertib.");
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

    /**
     * Menangkap Custom Exception secara spesifik (multi-catch) dari `Transaksi.tambahItem`.
     */
    private boolean tambahKeTransaksiDenganGuard(Transaksi trx, Barang target, int qty, String prefixOk) {
        try {
            if (trx.tambahItem(target, qty)) {
                System.out.println("[OK] " + prefixOk + qty + " unit [" + target.getNama()
                        + "] @ Rp " + Barang.formatRupiah(target.hitungHargaJual())
                        + " berhasil dimasukkan ke keranjang belanja.");
                return true;
            }
            return false;
        } catch (BarangTidakLayakJualException e) {
            System.out.println("[GALAT-BarangTidakLayakJualException] " + e.getMessage());
            return false;
        } catch (StokTidakCukupException e) {
            System.out.println("[GALAT-StokTidakCukupException] " + e.getMessage());
            return false;
        }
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
        System.out.print("Masukkan Kode SKU Barang (misal BRG06): ");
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
            tambahKeTransaksiDenganGuard(trx, target, 1, "(Scan SKU " + target.getKode() + ") ");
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
        tambahKeTransaksiDenganGuard(trx, target, bufferInput[0], "(Scan SKU " + target.getKode() + ") ");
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
            if (jmlPoin > trx.hitungTotalSetelahPromo()) {
                System.out.println("[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
                        + Barang.formatRupiah(trx.hitungTotalSetelahPromo()) + "!");
                continue;
            }
            try {
                int potongan = trx.terapkanRedeemPoin(jmlPoin);
                System.out.println("[OK] Berhasil menukar " + Barang.formatRupiah(jmlPoin)
                        + " poin (-Rp " + Barang.formatRupiah(potongan)
                        + "). Total tagihan akhir: Rp " + Barang.formatRupiah(trx.hitungTotalAkhir()));
                return true;
            } catch (PoinTidakCukupException e) {
                System.out.println("[GALAT-PoinTidakCukupException] " + e.getMessage());
            }
        }
    }

    public int prosesSatuPelanggan(int noUrutTransaksi) {
        String kodeNota = buatNomorTransaksi(noUrutTransaksi);
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi
                + " [" + kodeNota + "] <<<");
        Pelanggan pelangganDipilih = pilihPelanggan();
        if (pelangganDipilih == null) {
            return 0;
        }
        System.out.println("[INFO] Melayani: " + pelangganDipilih.formatTeksCetak());

        Transaksi trx = new Transaksi(kodeNota, pelangganDipilih);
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
                tambahKeTransaksiDenganGuard(trx, target, 1, "");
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

            try {
                trx.prosesPelunasan(bayar);
                break;
            } catch (PembayaranKurangException e) {
                System.out.println("[GALAT-PembayaranKurangException] " + e.getMessage());
            }
        }

        this.riwayatTransaksi.add(trx);
        cetakDokumenCetakable(trx);
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");

        // Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
        this.barangRepo.simpanSemua(this.etalase);
        this.pelangganRepo.simpanSemua(this.daftarPelanggan);
        this.transaksiDao.simpanTransaksi(trx);

        return trx.hitungTotalAkhir();
    }

    public void tampilkanRekapitulasiShift() {
        System.out.println();
        cetakGarisPemisah('=', 82);
        System.out.println("   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO RIWAYAT TRANSAKSI");
        cetakGarisPemisah('=', 82);
        System.out.println("Total Pelanggan Terlayani : " + this.totalPelangganTerlayani + " Orang");
        System.out.println("Total Omset Penjualan     : Rp " + Barang.formatRupiah(this.totalOmsetShift));

        System.out.println("\nRINGKASAN TRANSAKSI SHIFT AKTIF:");
        int totalDiskonShift = 0;
        for (Transaksi t : this.riwayatTransaksi) {
            System.out.println(" - " + t.formatTeksCetak());
            totalDiskonShift += t.hitungNominalDiskon();
        }
        System.out.println("Total Diskon Transaksi Shift   : Rp " + Barang.formatRupiah(totalDiskonShift));
        System.out.println("Potensi Diskon Unit Etalase    : Rp "
                + Barang.formatRupiah(hitungTotalPotensiDiskonEtalase()));

        List<String> historiTersimpan = this.transaksiDao.muatRingkasanRiwayat();
        System.out.println("\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO (" + historiTersimpan.size() + " Faktur):");
        for (String barisRiwayat : historiTersimpan) {
            System.out.println(" * " + barisRiwayat);
        }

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
            int noUrutBerikutnya = this.transaksiDao.hitungJumlahTransaksiTersimpan() + 1;
            this.totalPelangganTerlayani++;
            this.totalOmsetShift += prosesSatuPelanggan(noUrutBerikutnya);
        } while (konfirmasiLanjutSesi());
        tampilkanRekapitulasiShift();
        tampilkanFooterProgram();
    }
}

public class Program_Kasir_3f20 {
    public static void main(String[] args) {
        BarangRepository barangRepo = new CsvBarangRepository("katalog_3f20.csv");
        PelangganRepository pelangganRepo = new CsvPelangganRepository("pelanggan_3f20.csv");
        TransaksiDao transaksiDao = new CsvTransaksiDao("riwayat_transaksi_3f20.csv", "detail_item_3f20.csv");
        Kasir kasir = new Kasir("TRX261201-", barangRepo, pelangganRepo, transaksiDao);
        kasir.jalankanShift();
    }
}
// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa Hierarki `KasirException` Mewarisi `Exception` (Checked)?
 *    - Di Java, turunan `Exception` (selain `RuntimeException`) memaksa kontrak
 *      `throws` pada tanda tangan method domain (`Transaksi.tambahItem`,
 *      `PelangganMember.redeemPoin`, `Transaksi.prosesPelunasan`).
 *    - Efeknya: Controller `Kasir` mustahil lupa menangani kasus stok kurang,
 *      produk kedaluwarsa, poin kurang, atau pembayaran kurang saat kompilasi.
 *
 * 2. Pemisahan Tanggung Jawab (Throw di Model, Catch di Controller):
 *    - Model (`Transaksi`, `PelangganMember`) tidak memanggil `System.out.println`
 *      untuk galat bisnis. Ia hanya melempar objek exception berisi data numerik
 *      (mis. `getStokTersedia()`, `getKekurangan()`).
 *    - Controller (`Kasir`) menangkap tiap subclass lewat multi-catch spesifik
 *      dan mencetak format seragam `[GALAT-<NamaException>] <pesan>`.
 *
 * 3. Kolaborasi Checked Exception (Bisnis) & Standard Try-Catch-Finally (I/O):
 *    - `CsvBarangRepository.muatSemua()` mempertahankan pola `try-catch-finally`
 *      eksplisit untuk memulihkan berkas yang hilang (`[RECOVERY]`), melewati baris
 *      CSV korup (`[CSV-WARN]`), serta menjamin pembaca ditutup (`[FINALLY]`).
 *    - `bacaBilanganBulat()` menangkap `NumberFormatException` agar masukan teks
 *      liar seperti `"abc"` tidak menghentikan sesi kasir.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `catch (KasirException e)` (induk) SEBELUM `catch` subclass-nya:
 *      compiler Java akan menolak karena blok subclass menjadi *unreachable code*.
 *    - Menelan exception secara diam-diam (`catch (KasirException e) {}`) tanpa
 *      memberi pesan atau meminta ulang input yang valid dari pengguna.
 *    - Mengembalikan `false` pada method bisnis tanpa membedakan penyebab error
 *      (apakah stok kurang atau produk sudah kedaluwarsa?).
 * ============================================================================
 */
// endregion
