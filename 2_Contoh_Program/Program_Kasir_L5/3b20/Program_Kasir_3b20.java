/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b20 (JAVA)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b20.java
 * Versi Program : Versi 3b20 (Pewarisan Lanjut: protected & Hierarki Pelanggan)
 *
 * Deskripsi & Evolusi dari Versi 3b10 ke Versi 3b20:
 * Pada Versi 3b10, atribut superclass 'Barang' masih bersifat 'private',
 * sehingga subclass harus selalu memanggil getter induk. Pada Versi 3b20 ini:
 * 1. Upgrade Visibilitas 'protected' (#) pada Superclass 'Barang':
 *    Atribut kode, nama, kategori, harga, dan stok diubah menjadi 'protected'
 *    agar 'BarangKonsumsi' & 'BarangRumahTangga' dapat mengaksesnya langsung
 *    via 'this.nama' atau 'this.harga' tanpa perlu memanggil getter induk.
 * 2. Hierarki Pewarisan Kedua ('Pelanggan'):
 *    - Superclass 'Pelanggan' (protected idPelanggan, protected namaPelanggan).
 *    - Subclass 'PelangganReguler extends Pelanggan': non-member, 0 poin.
 *    - Subclass 'PelangganMember extends Pelanggan': menyimpan noMember & poin;
 *      setiap total belanja Rp 100 mendapat 1 poin (totalBelanja / 100).
 * 3. Integrasi Polimorfik pada 'Transaksi' & 'Kasir':
 *    'Transaksi' menyimpan referensi 'Pelanggan' (upcasting) dan otomatis
 *    memproses penambahan poin saat transaksi lunas.
 * 4. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Berbeda dari 3b10):
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g         (BarangRumahTangga, BAIK)
 *    - BRG03 : Gula Pasir Kristal Putih 1 kg           (BarangKonsumsi, 20-08-2027)
 *    - BRG20 : Pembersih Lantai Karbol Wangi 780 ml    (BarangRumahTangga, RUSAK_RINGAN)
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g        (BarangKonsumsi, 15-12-2026)
 *
 * Standar Penamaan Internasional (Oracle Java Code Conventions):
 * - Class : PascalCase (PelangganReguler, PelangganMember)
 * - Method/Atribut : camelCase (idPelanggan, hitungPoinBaru, prosesPoinBelanja)
 * - Konstanta : UPPER_SNAKE_CASE (RUPIAH_PER_POIN, MIN_REDEEM_POIN)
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
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA (MODIFIER PROTECTED)
// ============================================================================

class Barang {
    // Keyword 'protected': dapat diakses langsung oleh class ini dan seluruh subclass-nya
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

    public String getJenisSubclass() {
        return "Barang";
    }

    public void tampilkanBaris(int noUrut) {
        System.out.printf(Locale.ROOT,
                "| %2d | %-6s | %-44s | %-18s | %-17s | Rp %9s | %4d |%n",
                noUrut,
                this.kode,
                this.nama,
                this.kategori,
                getJenisSubclass(),
                formatRupiah(this.harga),
                this.stok);
    }

    public void tampilkanDetail() {
        System.out.println("Kode            : " + this.kode);
        System.out.println("Nama            : " + this.nama);
        System.out.println("Kategori        : " + this.kategori);
        System.out.println("Harga           : Rp " + formatRupiah(this.harga) + " (Stok: " + this.stok + ")");
    }
}

class BarangKonsumsi extends Barang {
    private String tanggalKadaluarsa;

    public BarangKonsumsi(String kode, String nama, String kategori, int harga, int stok, String tanggalKadaluarsa) {
        super(kode, nama, kategori, harga, stok);
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    public String getTanggalKadaluarsa() {
        return this.tanggalKadaluarsa;
    }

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
        // Mengakses langsung atribut protected milik superclass Barang (this.kode, this.nama, this.harga, this.stok)
        System.out.println("[Konsumsi] " + this.kode + " - " + this.nama);
        System.out.println("Kategori        : " + this.kategori
                + " | Harga: Rp " + formatRupiah(this.harga) + " | Stok: " + this.stok);
        System.out.println("Tgl. Kadaluarsa : " + this.tanggalKadaluarsa);
        if (isMendekatiKadaluarsa(30)) {
            System.out.println("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!");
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

    public String getKondisiKemasan() {
        return this.kondisiKemasan;
    }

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
        // Mengakses langsung atribut protected milik superclass Barang
        System.out.println("[Rumah Tangga] " + this.kode + " - " + this.nama);
        System.out.println("Kategori        : " + this.kategori
                + " | Harga: Rp " + formatRupiah(this.harga) + " | Stok: " + this.stok);
        System.out.println("Kondisi Kemasan : " + this.kondisiKemasan);
    }
}

// ============================================================================
// HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

class Pelanggan {
    protected String idPelanggan;
    protected String namaPelanggan;

    public Pelanggan(String idPelanggan, String namaPelanggan) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
    }

    public String getIdPelanggan() { return this.idPelanggan; }
    public String getNamaPelanggan() { return this.namaPelanggan; }

    public String getJenisPelanggan() {
        return "Pelanggan";
    }

    public int hitungPoinBaru(int totalBelanja) {
        return 0;
    }

    public int prosesPoinBelanja(int totalBelanja) {
        return 0;
    }

    public String getRingkasanStatus() {
        return this.namaPelanggan + " [" + getJenisPelanggan() + "]";
    }

    public void tampilkanInfo() {
        System.out.println(this.idPelanggan + " | " + this.namaPelanggan + " | Tipe: " + getJenisPelanggan());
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

    public String getNoMember() { return this.noMember; }
    public int getPoin() { return this.poin; }

    @Override
    public String getJenisPelanggan() {
        return "Member";
    }

    // Aturan bisnis: setiap total belanja Rp 100 mendapat 1 poin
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
// ITEMBELANJA & TRANSAKSI (UPCASTING BARANG & PELANGGAN)
// ============================================================================

class ItemBelanja {
    private Barang barang;
    private int kuantitas;

    public ItemBelanja(Barang barang, int kuantitas) {
        this.barang = barang;
        this.kuantitas = Math.max(0, kuantitas);
    }

    public Barang getBarang() { return this.barang; }
    public int getKuantitas() { return this.kuantitas; }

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
                "%d. %-44s x %3d @ Rp %7s = Rp %9s%n",
                noUrut,
                this.barang.getNama(),
                this.kuantitas,
                Barang.formatRupiah(this.barang.getHarga()),
                Barang.formatRupiah(hitungSubtotal()));
    }
}

class Transaksi {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3b20";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private String noTransaksi;
    private Pelanggan pelanggan;
    private List<ItemBelanja> daftarItem;
    private int uangBayar;
    private int poinDidapat;

    public Transaksi(String noTransaksi, Pelanggan pelanggan) {
        this.noTransaksi = noTransaksi;
        this.pelanggan = pelanggan;
        this.daftarItem = new ArrayList<>();
        this.uangBayar = 0;
        this.poinDidapat = 0;
    }

    private List<String> buatRingkasanPembayaran() {
        List<String> baris = new ArrayList<>();
        baris.add("Total Tagihan         : Rp " + Barang.formatRupiah(hitungTotalTagihan()));
        baris.add("Uang Dibayar          : Rp " + Barang.formatRupiah(this.uangBayar));
        baris.add("Uang Kembalian        : Rp " + Barang.formatRupiah(hitungKembalian()));
        baris.add("Poin Transaksi Ini    : +" + Barang.formatRupiah(this.poinDidapat) + " poin");
        if (this.pelanggan != null) {
            baris.add("Status Pelanggan      : " + this.pelanggan.getRingkasanStatus());
        }
        return baris;
    }

    public String getNoTransaksi() { return this.noTransaksi; }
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
        if (this.pelanggan != null) {
            this.poinDidapat = this.pelanggan.prosesPoinBelanja(hitungTotalTagihan());
        }
    }

    public void cetakRingkasanKeranjang() {
        System.out.println("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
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
        System.out.println("Waktu Transaksi       : 30/11/2026 14:00 WIB");
        if (this.pelanggan != null) {
            System.out.println("Pelanggan             : " + this.pelanggan.getNamaPelanggan()
                    + " (" + this.pelanggan.getJenisPelanggan() + ")");
        }
        System.out.println("-".repeat(82));
        for (int i = 0; i < this.daftarItem.size(); i++) {
            this.daftarItem.get(i).tampilkanBarisItem(i + 1);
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
            berkas.print("Waktu Transaksi       : 30/11/2026 14:00 WIB\n");
            berkas.print("Kasir / Engine        : PBO " + VERSI_PROGRAM
                    + " (Pewarisan protected & Hierarki Pelanggan)\n");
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
                        Barang.formatRupiah(b.getHarga()),
                        Barang.formatRupiah(item.hitungSubtotal()));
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
// KASIR CONTROLLER (ETALASE BARANG + DAFTAR PELANGGAN)
// ============================================================================

class Kasir {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3b20";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private static final int INPUT_VALID   = 1;
    private static final int INPUT_INVALID = 0;
    private static final int INPUT_EOF     = -1;

    private String prefixTransaksi;
    private List<Barang> etalase;
    private List<Pelanggan> daftarPelanggan;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;
    private Scanner scanner;

    public Kasir(String prefixTransaksi) {
        this.prefixTransaksi = prefixTransaksi;
        this.etalase = new ArrayList<>();
        this.daftarPelanggan = new ArrayList<>();
        this.totalPelangganTerlayani = 0;
        this.totalOmsetShift = 0;
        this.scanner = new Scanner(System.in);
        inisialisasiKatalog();
        inisialisasiPelanggan();
    }

    // 4 barang acak non-sekuensial (berbeda dari 3a30 & 3b10)
    private void inisialisasiKatalog() {
        this.etalase.clear();
        this.etalase.add(new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g",
                "Perlengkapan Rumah", 19500, 35, "BAIK"));
        this.etalase.add(new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg",
                "Sembako", 16500, 40, "20-08-2027"));
        this.etalase.add(new BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml",
                "Perlengkapan Rumah", 13000, 30, "RUSAK_RINGAN"));
        this.etalase.add(new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g",
                "Minuman", 18000, 30, "15-12-2026"));
    }

    private void inisialisasiPelanggan() {
        this.daftarPelanggan.clear();
        this.daftarPelanggan.add(new PelangganReguler("PLG-01", "Ibu Sari"));
        this.daftarPelanggan.add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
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

    public void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 82);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b20)");
        System.out.println("        PBO ENGINE: PROTECTED & HIERARKI PELANGGAN (REGULER VS MEMBER)");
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
        System.out.println("         Program Kasir 3b20 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang : " + NAMA_PENGEMBANG);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
        System.out.println("Versi Program : " + VERSI_PROGRAM);
        cetakGarisPemisah('=', 82);
    }

    public void tampilkanDetailKatalog() {
        System.out.println("\nINSPEKSI DETAIL SUBCLASS (AKSES ATRIBUT PROTECTED INDUK):");
        cetakGarisPemisah('-', 82);
        for (Barang b : this.etalase) {
            b.tampilkanDetail();
            cetakGarisPemisah('-', 82);
        }
    }

    public void tampilkanDaftarPelanggan() {
        System.out.println("\nDAFTAR PELANGGAN TERDAFTAR (HIERARKI PELANGGAN):");
        cetakGarisPemisah('-', 69);
        System.out.println("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
        cetakGarisPemisah('-', 69);
        for (int i = 0; i < this.daftarPelanggan.size(); i++) {
            System.out.printf(Locale.ROOT, "| %2d ", (i + 1));
            this.daftarPelanggan.get(i).tampilkanInfo();
        }
        cetakGarisPemisah('-', 69);
    }

    public void tampilkanTabelEtalase() {
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
        cetakGarisPemisah('-', 118);
        System.out.println("| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |");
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

    public int prosesSatuPelanggan(int noUrutTransaksi) {
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi + " <<<");
        Pelanggan pelangganDipilih = pilihPelanggan();
        if (pelangganDipilih == null) {
            return 0;
        }
        System.out.println("[INFO] Melayani: " + pelangganDipilih.getRingkasanStatus());

        Transaksi trx = new Transaksi(buatNomorTransaksi(noUrutTransaksi), pelangganDipilih);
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
            if (statusQty == INPUT_INVALID || bufferInput[0] <= 0) {
                System.out.println("[GALAT] Kuantitas harus bilangan bulat positif!");
                continue;
            }
            int qty = bufferInput[0];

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
        cetakGarisPemisah('=', 82);
        System.out.println("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN");
        cetakGarisPemisah('=', 82);
        System.out.println("Total Pelanggan Terlayani : " + this.totalPelangganTerlayani + " Orang");
        System.out.println("Total Omset Penjualan     : Rp " + Barang.formatRupiah(this.totalOmsetShift));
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

public class Program_Kasir_3b20 {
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
 *           -> tampilkanDetailKatalog() -> Loop Shift (pilihPelanggan -> Transaksi)
 *           -> prosesPelunasan() [kurangi stok + prosesPoinBelanja()]
 *           -> tampilkanRekapitulasiShift() -> tampilkanFooterProgram().
 *
 * 2. Catatan Teknis 'protected' vs 'private':
 *    - Atribut 'protected' pada superclass dapat diakses langsung oleh subclass
 *      via 'this.namaAtribut' tanpa harus melewati method getter.
 *    - Namun dari luar hierarki (seperti 'ItemBelanja' / 'Transaksi'), tetap
 *      biasakan memakai getter publik untuk menjaga abstraksi antarkelas.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menggunakan operator modulo '%' untuk menghitung poin alih-alih '/'
 *      (seharusnya totalBelanja / 100, bukan totalBelanja % 100).
 *    - Lupa memanggil super(idPelanggan, namaPelanggan) di baris pertama
 *      konstruktor PelangganReguler maupun PelangganMember.
 * ============================================================================
 */
