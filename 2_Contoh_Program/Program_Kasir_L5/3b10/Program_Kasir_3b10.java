/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (JAVA)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b10.java
 * Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)
 *
 * Deskripsi & Evolusi dari Versi 3a30 ke Versi 3b10:
 * Pada Versi 3a30, seluruh alur layanan kasir sudah menggunakan arsitektur
 * Pure OOP Orchestration dengan 4 class: Barang, ItemBelanja, Transaksi,
 * dan Kasir. Namun semua produk masih diperlakukan seragam sebagai 'Barang'.
 *
 * Pada Versi 3b10 ini, kita menerapkan pilar kedua PBO yaitu PEWARISAN
 * (INHERITANCE):
 * 1. Superclass 'Barang' (Induk):
 *    Menyimpan 5 atribut umum produk (kode, nama, kategori, harga, stok) yang
 *    tetap bervisibilitas 'private' (penggunaan 'protected' baru masuk di 3b20).
 *    Menyediakan method 'tampilkanDetail()' yang siap di-override oleh subclass.
 * 2. Subclass 1 'BarangKonsumsi extends Barang':
 *    Menambahkan atribut privat 'tanggalKadaluarsa' (String "dd-mm-yyyy"),
 *    memanggil konstruktor induk lewat 'super(...)', menyediakan method
 *    'isMendekatiKadaluarsa(int sisaHariAmbang)', serta meng-@Override
 *    'tampilkanDetail()'.
 * 3. Subclass 2 'BarangRumahTangga extends Barang':
 *    Menambahkan atribut privat 'kondisiKemasan' ("BAIK", "RUSAK_RINGAN",
 *    "RUSAK_BERAT"), memanggil 'super(...)', menyediakan setter tervalidasi
 *    'setKondisiKemasan(String)', serta meng-@Override 'tampilkanDetail()'.
 * 4. Upcasting & Polimorfisme Implisit:
 *    'ItemBelanja' dan 'Transaksi' TIDAK diubah sama sekali dari Versi 3a30!
 *    Variabel bertipe 'Barang' dapat menampung objek 'BarangKonsumsi' maupun
 *    'BarangRumahTangga' secara otomatis (upcasting).
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code):
 *    - BRG19 : Cairan Pencuci Piring Jeruk Nipis 750 ml (BarangRumahTangga, BAIK)
 *    - BRG07 : Teh Celup Melati Kotak 25s               (BarangKonsumsi, 15-06-2027)
 *    - BRG15 : Sabun Mandi Batang 85 g                  (BarangRumahTangga, RUSAK_RINGAN)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g           (BarangKonsumsi, 05-12-2026)
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Oracle Java Code Conventions resmi:
 * - Nama Class & Berkas : PascalCase -> BarangKonsumsi, BarangRumahTangga
 * - Method & Atribut    : camelCase  -> tanggalKadaluarsa, kondisiKemasan, isMendekatiKadaluarsa
 * - Konstanta           : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 * ============================================================================
 */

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
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

// ============================================================================
// SUPERCLASS: BARANG (INDUK ENTITAS PRODUK TOKO)
// ============================================================================
// Seluruh atribut tetap 'private' di 3b10. Subclass mengakses nilai induk
// melalui getter publik seperti getNama(), getHarga(), dan getStok().

class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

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

    // Nama jenis class untuk kolom Subclass di tabel etalase
    public String getJenisSubclass() {
        return "Barang";
    }

    public void tampilkanBaris(int noUrut) {
        System.out.printf(Locale.ROOT,
                "| %2d | %-6s | %-40s | %-18s | %-17s | Rp %9s | %4d |%n",
                noUrut,
                this.kode,
                this.nama,
                this.kategori,
                getJenisSubclass(),
                formatRupiah(this.harga),
                this.stok);
    }

    // Method dasar yang akan di-@Override oleh subclass (BarangKonsumsi & BarangRumahTangga)
    public void tampilkanDetail() {
        System.out.println("Kode            : " + this.kode);
        System.out.println("Nama            : " + this.nama);
        System.out.println("Kategori        : " + this.kategori);
        System.out.println("Harga           : Rp " + formatRupiah(this.harga) + " (Stok: " + this.stok + ")");
    }
}

// ============================================================================
// SUBCLASS 1: BARANGKONSUMSI (EXTENDS BARANG)
// ============================================================================
// Komparasi C++:
// - Di C++, pewarisan ditulis: 'class BarangKonsumsi : public Barang'
// - Di Java, pewarisan menggunakan kata kunci: 'extends Barang'

class BarangKonsumsi extends Barang {
    private String tanggalKadaluarsa; // Format: "dd-MM-yyyy"

    public BarangKonsumsi(String kode, String nama, String kategori, int harga, int stok, String tanggalKadaluarsa) {
        // Wajib menjadi baris PERTAMA konstruktor subclass: meneruskan argumen ke Barang
        super(kode, nama, kategori, harga, stok);
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    public String getTanggalKadaluarsa() {
        return this.tanggalKadaluarsa;
    }

    // Mengecek apakah sisa hari menuju tanggal kedaluwarsa <= sisaHariAmbang
    public boolean isMendekatiKadaluarsa(int sisaHariAmbang) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ROOT);
            LocalDate tglExp = LocalDate.parse(this.tanggalKadaluarsa, formatter);
            long sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), tglExp);
            return sisaHari <= sisaHariAmbang;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    @Override
    public String getJenisSubclass() {
        return "BarangKonsumsi";
    }

    @Override
    public void tampilkanDetail() {
        // Memanggil implementasi tampilkanDetail() milik superclass Barang
        super.tampilkanDetail();
        System.out.println("Tgl. Kadaluarsa : " + this.tanggalKadaluarsa);
        if (isMendekatiKadaluarsa(30)) {
            System.out.println("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!");
        }
    }
}

// ============================================================================
// SUBCLASS 2: BARANGRUMAHTANGGA (EXTENDS BARANG)
// ============================================================================

class BarangRumahTangga extends Barang {
    private String kondisiKemasan; // "BAIK", "RUSAK_RINGAN", atau "RUSAK_BERAT"

    private static boolean isKondisiValid(String kondisi) {
        return "BAIK".equals(kondisi)
                || "RUSAK_RINGAN".equals(kondisi)
                || "RUSAK_BERAT".equals(kondisi);
    }

    public BarangRumahTangga(String kode, String nama, String kategori, int harga, int stok, String kondisiKemasan) {
        super(kode, nama, kategori, harga, stok);
        this.kondisiKemasan = isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
    }

    public String getKondisiKemasan() {
        return this.kondisiKemasan;
    }

    // Setter tervalidasi: hanya menerima BAIK, RUSAK_RINGAN, atau RUSAK_BERAT
    public void setKondisiKemasan(String kondisi) {
        if (isKondisiValid(kondisi)) {
            this.kondisiKemasan = kondisi;
        }
    }

    @Override
    public String getJenisSubclass() {
        return "BarangRumahTangga";
    }

    @Override
    public void tampilkanDetail() {
        super.tampilkanDetail();
        System.out.println("Kondisi Kemasan : " + this.kondisiKemasan);
    }
}

// ============================================================================
// CLASS 3: ITEMBELANJA (TIDAK BERUBAH DARI VERSI 3a30 — BUKTI UPCASTING!)
// ============================================================================

class ItemBelanja {
    private Barang barang; // Menerima Barang, BarangKonsumsi, maupun BarangRumahTangga
    private int kuantitas;

    public ItemBelanja(Barang barang, int kuantitas) {
        this.barang = barang;
        this.kuantitas = Math.max(0, kuantitas);
    }

    public Barang getBarang() { return this.barang; }
    public int getKuantitas() { return this.kuantitas; }

    public void setKuantitas(int kuantitasBaru) {
        if (kuantitasBaru > 0) {
            this.kuantitas = kuantitasBaru;
        }
    }

    public int hitungSubtotal() {
        if (this.barang == null) {
            return 0;
        }
        return this.barang.getHarga() * this.kuantitas;
    }

    public void tampilkanBarisItem(int noUrut) {
        if (this.barang == null) {
            return;
        }
        System.out.printf(Locale.ROOT,
                "%d. %-40s x %3d @ Rp %7s = Rp %9s%n",
                noUrut,
                this.barang.getNama(),
                this.kuantitas,
                Barang.formatRupiah(this.barang.getHarga()),
                Barang.formatRupiah(hitungSubtotal()));
    }
}

// ============================================================================
// CLASS 4: TRANSAKSI (TIDAK BERUBAH DARI VERSI 3a30 — POLIMORFISME IMPLISIT)
// ============================================================================

class Transaksi {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3b10";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private String noTransaksi;
    private List<ItemBelanja> daftarItem;
    private int uangBayar;

    public Transaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
        this.daftarItem = new ArrayList<>();
        this.uangBayar = 0;
    }

    private List<String> buatRingkasanPembayaran() {
        List<String> baris = new ArrayList<>();
        baris.add("Total Tagihan         : Rp " + Barang.formatRupiah(hitungTotalTagihan()));
        baris.add("Uang Dibayar          : Rp " + Barang.formatRupiah(this.uangBayar));
        baris.add("Uang Kembalian        : Rp " + Barang.formatRupiah(hitungKembalian()));
        return baris;
    }

    public String getNoTransaksi() { return this.noTransaksi; }

    public List<ItemBelanja> getDaftarItem() {
        return Collections.unmodifiableList(this.daftarItem);
    }

    public int getUangBayar() { return this.uangBayar; }

    public void setUangBayar(int nominal) {
        this.uangBayar = (nominal >= 0) ? nominal : 0;
    }

    public boolean isKeranjangKosong() {
        return this.daftarItem.isEmpty();
    }

    public boolean tambahItem(Barang barang, int kuantitas) {
        if (barang == null || kuantitas <= 0) {
            return false;
        }
        int totalQtyBarangIni = kuantitas;
        for (ItemBelanja item : this.daftarItem) {
            if (item.getBarang() == barang) {
                totalQtyBarangIni += item.getKuantitas();
            }
        }
        if (!barang.isStokCukup(totalQtyBarangIni)) {
            return false;
        }
        this.daftarItem.add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public int hitungTotalTagihan() {
        int total = 0;
        for (ItemBelanja item : this.daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public boolean isPembayaranCukup() {
        return !this.daftarItem.isEmpty() && this.uangBayar >= hitungTotalTagihan();
    }

    public int hitungKembalian() {
        int total = hitungTotalTagihan();
        return (this.uangBayar >= total) ? (this.uangBayar - total) : 0;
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
    }

    public void cetakRingkasanKeranjang() {
        System.out.println("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        System.out.println("-".repeat(78));
        for (int i = 0; i < this.daftarItem.size(); i++) {
            this.daftarItem.get(i).tampilkanBarisItem(i + 1);
        }
        System.out.println("-".repeat(78));
        System.out.println("TOTAL TAGIHAN BELANJA : Rp " + Barang.formatRupiah(hitungTotalTagihan()));
    }

    public void cetakStruk() {
        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        System.out.println("=".repeat(78));
        System.out.println("No. Transaksi         : " + this.noTransaksi);
        System.out.println("Waktu Transaksi       : 30/11/2026 14:00 WIB");
        System.out.println("-".repeat(78));
        for (int i = 0; i < this.daftarItem.size(); i++) {
            this.daftarItem.get(i).tampilkanBarisItem(i + 1);
        }
        System.out.println("-".repeat(78));
        for (String baris : buatRingkasanPembayaran()) {
            System.out.println(baris);
        }
        System.out.println("=".repeat(78));
    }

    public void eksporNotaBerkas(String namaBerkas) {
        try (PrintWriter berkas = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(namaBerkas), StandardCharsets.UTF_8))) {
            berkas.print("==============================================================================\n");
            berkas.print("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n");
            berkas.print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n");
            berkas.print("==============================================================================\n");
            berkas.print("No. Transaksi         : " + this.noTransaksi + "\n");
            berkas.print("Waktu Transaksi       : 30/11/2026 14:00 WIB\n");
            berkas.print("Kasir / Engine        : PBO " + VERSI_PROGRAM
                    + " (Pewarisan: BarangKonsumsi & BarangRumahTangga)\n");
            berkas.print("Identitas             : " + NAMA_PENGEMBANG + " | "
                    + namaMahasiswa + " (" + npmMahasiswa + " / " + kelasMahasiswa + ")\n");
            berkas.print("------------------------------------------------------------------------------\n");
            berkas.printf(Locale.ROOT, "%-40s| %3s | %-12s | %-13s\n",
                    "Nama Barang", "Qty", "Harga", "Subtotal");
            berkas.print("------------------------------------------------------------------------------\n");
            for (ItemBelanja item : this.daftarItem) {
                Barang b = item.getBarang();
                if (b == null) {
                    continue;
                }
                berkas.printf(Locale.ROOT, "%-40s| %3d | Rp %9s | Rp %10s\n",
                        b.getNama(),
                        item.getKuantitas(),
                        Barang.formatRupiah(b.getHarga()),
                        Barang.formatRupiah(item.hitungSubtotal()));
            }
            berkas.print("------------------------------------------------------------------------------\n");
            for (String baris : buatRingkasanPembayaran()) {
                berkas.print(baris + "\n");
            }
            berkas.print("==============================================================================\n");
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
// CLASS 5: KASIR (CONTROLLER DENGAN KATALOG SUBCLASS UPCASTING)
// ============================================================================

class Kasir {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3b10";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private static final int INPUT_VALID   = 1;
    private static final int INPUT_INVALID = 0;
    private static final int INPUT_EOF     = -1;

    private String prefixTransaksi;
    private List<Barang> etalase;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;
    private Scanner scanner;

    public Kasir(String prefixTransaksi) {
        this.prefixTransaksi = prefixTransaksi;
        this.etalase = new ArrayList<>();
        this.totalPelangganTerlayani = 0;
        this.totalOmsetShift = 0;
        this.scanner = new Scanner(System.in);
        inisialisasiKatalog();
    }

    // Inisialisasi 4 produk acak non-sekuensial (upcasting Subclass -> Barang)
    private void inisialisasiKatalog() {
        this.etalase.clear();
        Barang b1 = new BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml",
                "Perlengkapan Rumah", 14000, 45, "BAIK");
        Barang b2 = new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s",
                "Minuman", 7500, 50, "15-06-2027");
        Barang b3 = new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g",
                "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN");
        Barang b4 = new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g",
                "Makanan Cepat Saji", 3500, 100, "05-12-2026");

        this.etalase.add(b1);
        this.etalase.add(b2);
        this.etalase.add(b3);
        this.etalase.add(b4);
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

    private boolean konfirmasiLanjutSesi() {
        System.out.print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        int[] bufferInput = new int[1];
        if (bacaBilanganBulat(bufferInput) != INPUT_VALID) {
            return false;
        }
        return bufferInput[0] == 1;
    }

    private void cetakGarisPemisah(char karakter, int panjang) {
        System.out.println(String.valueOf(karakter).repeat(panjang));
    }

    public String getPrefixTransaksi() { return this.prefixTransaksi; }

    public List<Barang> getEtalase() {
        return Collections.unmodifiableList(this.etalase);
    }

    public int getTotalPelangganTerlayani() { return this.totalPelangganTerlayani; }
    public int getTotalOmsetShift() { return this.totalOmsetShift; }

    public void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 80);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)");
        System.out.println("        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)");
        System.out.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        cetakGarisPemisah('=', 80);
        System.out.println("Identitas Pengembang : " + NAMA_PENGEMBANG);
        cetakGarisPemisah('-', 80);
        System.out.println("Identitas Mahasiswa  :");
        System.out.println("Nama          : " + namaMahasiswa);
        System.out.println("NPM           : " + npmMahasiswa);
        System.out.println("Kelas         : " + kelasMahasiswa);
        System.out.println("Versi Program : " + VERSI_PROGRAM);
        cetakGarisPemisah('-', 80);
    }

    public void tampilkanFooterProgram() {
        cetakGarisPemisah('=', 80);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang : " + NAMA_PENGEMBANG);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
        System.out.println("Versi Program : " + VERSI_PROGRAM);
        cetakGarisPemisah('=', 80);
    }

    public void tampilkanDetailKatalog() {
        System.out.println("\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override tampilkanDetail):");
        cetakGarisPemisah('-', 80);
        for (Barang b : this.etalase) {
            b.tampilkanDetail();
            cetakGarisPemisah('-', 80);
        }
    }

    public void tampilkanTabelEtalase() {
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
        cetakGarisPemisah('-', 114);
        System.out.println("| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |");
        cetakGarisPemisah('-', 114);
        for (int i = 0; i < this.etalase.size(); i++) {
            this.etalase.get(i).tampilkanBaris(i + 1);
        }
        cetakGarisPemisah('-', 114);
    }

    public int prosesSatuPelanggan(int noUrutTransaksi) {
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi + " <<<");
        Transaksi trx = new Transaksi(buatNomorTransaksi(noUrutTransaksi));
        int[] bufferInput = new int[1];

        while (true) {
            tampilkanTabelEtalase();
            System.out.print("Pilih Nomor Barang (1-" + this.etalase.size() + ") atau 0 untuk Selesai: ");

            int statusPilihan = bacaBilanganBulat(bufferInput);
            if (statusPilihan == INPUT_EOF) {
                return 0;
            }
            if (statusPilihan == INPUT_INVALID) {
                System.out.println("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.");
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

            if (pilihan < 1 || pilihan > this.etalase.size()) {
                System.out.println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                        + this.etalase.size() + ".");
                continue;
            }

            Barang target = this.etalase.get(pilihan - 1);
            System.out.print("Masukkan Kuantitas Beli untuk [" + target.getNama() + "]: ");

            int statusQty = bacaBilanganBulat(bufferInput);
            if (statusQty == INPUT_EOF) {
                return 0;
            }
            if (statusQty == INPUT_INVALID) {
                System.out.println("[GALAT] Kuantitas harus bilangan bulat positif!");
                continue;
            }
            int qty = bufferInput[0];

            if (qty <= 0) {
                System.out.println("[GALAT] Kuantitas harus bilangan bulat positif!");
                continue;
            }

            if (!trx.tambahItem(target, qty)) {
                System.out.println("[GALAT] Stok tidak mencukupi! Sisa stok [" + target.getNama()
                        + "] adalah " + target.getStok() + ".");
                continue;
            }

            System.out.println("[OK] " + qty + " unit [" + target.getNama()
                    + "] berhasil dimasukkan ke keranjang belanja.");
        }

        trx.cetakRingkasanKeranjang();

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

            int kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
            System.out.println("[PERINGATAN] Uang kurang sebesar Rp " + Barang.formatRupiah(kekurangan)
                    + "! Silakan bayar pas atau lebih.");
        }

        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");

        return trx.hitungTotalTagihan();
    }

    public void tampilkanRekapitulasiShift() {
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        cetakGarisPemisah('=', 80);
        System.out.println("Total Pelanggan Terlayani : " + this.totalPelangganTerlayani + " Orang");
        System.out.println("Total Omset Penjualan     : Rp " + Barang.formatRupiah(this.totalOmsetShift));
        System.out.println("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        cetakGarisPemisah('-', 91);
        System.out.println("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |");
        cetakGarisPemisah('-', 91);
        for (int i = 0; i < this.etalase.size(); i++) {
            Barang b = this.etalase.get(i);
            System.out.printf(Locale.ROOT,
                    "| %2d | %-6s | %-40s | %-18s | %9d |%n",
                    (i + 1), b.getKode(), b.getNama(), b.getKategori(), b.getStok());
        }
        cetakGarisPemisah('-', 91);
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

// ============================================================================
// KELAS UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
// ============================================================================

public class Program_Kasir_3b10 {
    public static void main(String[] args) {
        Kasir kasir = new Kasir("TRX261130-");
        kasir.jalankanShift();
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> new Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *           -> tampilkanDetailKatalog() [uji @Override tampilkanDetail()]
 *           -> Loop Shift -> prosesSatuPelanggan() -> rekapitulasi & footer.
 *
 * 2. Catatan Teknis Pewarisan (Inheritance):
 *    - Keyword 'extends' mewariskan seluruh method publik & perilaku 'Barang'.
 *    - Baris pertama konstruktor subclass WAJIB memanggil 'super(...)' agar
 *      atribut privat di superclass terinisialisasi lebih dulu.
 *    - Upcasting: 'List<Barang> etalase' menyimpan 'BarangKonsumsi' dan
 *      'BarangRumahTangga' tanpa perlu mengubah 'ItemBelanja' atau 'Transaksi'.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh perintah lain sebelum 'super(...)' di konstruktor subclass
 *      (akan ditolak oleh compiler Java).
 *    - Mengakses langsung 'this.harga' padahal di superclass 'Barang' bersifat
 *      'private' (harus lewat 'super.getHarga()' atau 'getHarga()').
 * ============================================================================
 */
