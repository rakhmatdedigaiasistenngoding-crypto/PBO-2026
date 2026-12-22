/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (JAVA)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.java
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam satu class mandiri
 * ('Barang'), sementara keranjang belanja dan pelunasan masih dikerjakan oleh
 * method prosedural biasa di luar class transaksi. Pada Versi 3a20 ini,
 * arsitektur Java berevolusi menjadi PBO kolaboratif penuh (Multi-Class
 * Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dibagi menjadi 3 class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris belanja di keranjang.
 *    - Class 'Transaksi'   : Mengelola seluruh siklus nota, pembayaran, & cetak struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) via Referensi Objek Java:
 *    Berbeda dengan C++ yang harus memakai smart pointer (std::shared_ptr<Barang>),
 *    di Java setiap variabel bertipe 'Barang' otomatis berupa referensi objek ke
 *    memori Heap yang dikelola Garbage Collector (GC).
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' secara dinamis memakai
 *    List<ItemBelanja> / ArrayList<ItemBelanja> sebagai atribut privat.
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja.hitungSubtotal()' meminta harga dari 'barang.getHarga()'.
 *    - 'Transaksi.hitungTotalTagihan()' menjumlahkan 'item.hitungSubtotal()'.
 *    - 'Transaksi.prosesPelunasan()' memerintahkan 'barang.kurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
 *    Method main() tetap super ramping karena logika bisnis didelegasikan ke objek.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Oracle Java Code Conventions resmi:
 * - Nama Berkas & Class : PascalCase       -> Program_Kasir_3a20, Barang, ItemBelanja, Transaksi
 *   (Alasan: langsung membedakan cetak biru tipe/class dari variabel instansi objek)
 * - Method & Atribut    : camelCase        -> getKode, hitungSubtotal, tambahItem, noTransaksi
 *   (Alasan: menandai perilaku/field milik objek agar konsisten di seluruh ekosistem JVM)
 * - Konstanta           : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: penanda visual kuat bahwa nilai bersifat static final baca-saja)
 * ============================================================================
 */

import java.io.FileOutputStream;      // Membuka aliran byte ke berkas fisik di disk (padanan C++ ofstream)
import java.io.IOException;           // Menangani pengecualian I/O saat penulisan berkas gagal
import java.io.OutputStreamWriter;    // Menjembatani karakter teks ke aliran byte dengan encoding UTF-8
import java.io.PrintWriter;           // Penulis teks berformat ke berkas (padanan manipulasi ostream C++)
import java.nio.charset.StandardCharsets; // Konstanta encoding UTF-8 standar agar karakter konsisten lintas OS
import java.util.ArrayList;           // Implementasi list dinamis di Java (padanan std::vector di C++)
import java.util.Collections;         // Utilitas pembungkus koleksi read-only (unmodifiableList)
import java.util.List;                // Interface daftar berurutan untuk mendukung abstraksi & polimorfisme
import java.util.Locale;              // Pengaturan format lokal netral (Locale.ROOT) untuk String.format
import java.util.Scanner;             // Pembaca aliran input terminal (padanan std::cin di C++)

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Komparasi C++ (Aturan 13):
// - Baik C++ maupun Java bersifat statically typed (tipe variabel wajib jelas).
// - Variabel di dalam class disebut 'Atribut/Field', sedangkan fungsi di dalam
//   class disebut 'Method'. Di Java semua method berada di dalam blok class.

class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

    // Konstruktor: menjamin objek Barang lahir dalam kondisi valid (harga/stok >= 0)
    public Barang(String kode, String nama, String kategori, int harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = Math.max(0, harga);
        this.stok = Math.max(0, stok);
    }

    // Accessor Methods (Getters) - di Java tidak memakai keyword 'const' seperti C++
    public String getKode() { return this.kode; }
    public String getNama() { return this.nama; }
    public String getKategori() { return this.kategori; }
    public int getHarga() { return this.harga; }
    public int getStok() { return this.stok; }

    // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
    public void setStok(int stokBaru) {
        if (stokBaru >= 0) {
            this.stok = stokBaru;
        }
    }

    // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
    public boolean isStokCukup(int kuantitas) {
        return kuantitas > 0 && kuantitas <= this.stok;
    }

    // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
    public void kurangiStok(int kuantitas) {
        if (isStokCukup(kuantitas)) {
            this.stok -= kuantitas;
        }
    }

    // Mencetak satu baris info produk pada tabel etalase (padanan cout + setw di C++)
    public void tampilkanBaris(int noUrut) {
        System.out.printf(Locale.ROOT,
                "| %2d | %-6s | %-32s | %-18s | Rp %9s | %4d |%n",
                noUrut,
                this.kode,
                this.nama,
                this.kategori,
                Program_Kasir_3a20.formatRupiah(this.harga),
                this.stok);
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Komparasi C++ (Aturan 13):
// - Di C++, atribut 'barang' butuh std::shared_ptr<Barang> agar menunjuk objek
//   asli di heap dan tidak menyalin objek (pass-by-value).
// - Di Java, tipe non-primitif 'Barang' OTOMATIS menyimpan referensi ke objek di
//   Heap (mirip "link Google Maps" ke barang asli di etalase). Akses membernya
//   cukup memakai titik '.' alih-alih tanda panah '->' seperti pointer C++.

class ItemBelanja {
    private Barang barang; // Referensi asosiasi ke 1 objek Barang fisik di Heap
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

    // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang
    public int hitungSubtotal() {
        if (this.barang == null) {
            return 0;
        }
        return this.barang.getHarga() * this.kuantitas;
    }

    // Mencetak 1 baris ringkasan item keranjang belanja
    public void tampilkanBarisItem(int noUrut) {
        if (this.barang == null) {
            return;
        }
        System.out.printf(Locale.ROOT,
                "%d. %-32s x %3d @ Rp %7s = Rp %9s%n",
                noUrut,
                this.barang.getNama(),
                this.kuantitas,
                Program_Kasir_3a20.formatRupiah(this.barang.getHarga()),
                Program_Kasir_3a20.formatRupiah(hitungSubtotal()));
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
// menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi {
    private String noTransaksi;
    private List<ItemBelanja> daftarItem; // Agregasi dinamis (padanan std::vector<ItemBelanja>)
    private int uangBayar;

    public Transaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
        this.daftarItem = new ArrayList<>();
        this.uangBayar = 0;
    }

    // Helper privat (tidak terekspos ke luar class) agar cetak layar & berkas tetap DRY
    private List<String> buatRingkasanPembayaran() {
        List<String> baris = new ArrayList<>();
        baris.add("Total Tagihan         : Rp " + Program_Kasir_3a20.formatRupiah(hitungTotalTagihan()));
        baris.add("Uang Dibayar          : Rp " + Program_Kasir_3a20.formatRupiah(this.uangBayar));
        baris.add("Uang Kembalian        : Rp " + Program_Kasir_3a20.formatRupiah(hitungKembalian()));
        return baris;
    }

    public String getNoTransaksi() { return this.noTransaksi; }

    // Collections.unmodifiableList menjaga enkapsulasi (padanan const vector& di C++)
    public List<ItemBelanja> getDaftarItem() {
        return Collections.unmodifiableList(this.daftarItem);
    }

    public int getUangBayar() { return this.uangBayar; }

    // Menjaga nominal uang bayar agar selalu >= 0
    public void setUangBayar(int nominal) {
        this.uangBayar = (nominal >= 0) ? nominal : 0;
    }

    public boolean isKeranjangKosong() {
        return this.daftarItem.isEmpty();
    }

    // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
    public boolean tambahItem(Barang barang, int kuantitas) {
        if (barang == null || kuantitas <= 0) {
            return false;
        }
        int totalQtyBarangIni = kuantitas;
        for (ItemBelanja item : this.daftarItem) {
            // Operator '==' pada referensi objek membandingkan alamat objek fisik di Heap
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

    // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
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

    // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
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
        Program_Kasir_3a20.cetakGarisPemisah('-', 70);
        for (int i = 0; i < this.daftarItem.size(); i++) {
            this.daftarItem.get(i).tampilkanBarisItem(i + 1);
        }
        Program_Kasir_3a20.cetakGarisPemisah('-', 70);
        System.out.println("TOTAL TAGIHAN BELANJA : Rp "
                + Program_Kasir_3a20.formatRupiah(hitungTotalTagihan()));
    }

    public void cetakStruk() {
        System.out.println();
        Program_Kasir_3a20.cetakGarisPemisah('=', 60);
        System.out.println("          STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        Program_Kasir_3a20.cetakGarisPemisah('=', 60);
        System.out.println("No. Transaksi         : " + this.noTransaksi);
        System.out.println("Waktu Transaksi       : 20/11/2026 14:00 WIB");
        Program_Kasir_3a20.cetakGarisPemisah('-', 60);
        for (int i = 0; i < this.daftarItem.size(); i++) {
            this.daftarItem.get(i).tampilkanBarisItem(i + 1);
        }
        Program_Kasir_3a20.cetakGarisPemisah('-', 60);
        for (String baris : buatRingkasanPembayaran()) {
            System.out.println(baris);
        }
        Program_Kasir_3a20.cetakGarisPemisah('=', 60);
    }

    public void eksporNotaBerkas(String namaBerkas) {
        // try-with-resources otomatis menutup stream berkas (padanan RAII ofstream di C++)
        try (PrintWriter berkas = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(namaBerkas), StandardCharsets.UTF_8))) {
            berkas.println("========================================================================");
            berkas.println("             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
            berkas.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
            berkas.println("========================================================================");
            berkas.println("No. Transaksi         : " + this.noTransaksi);
            berkas.println("Waktu Transaksi       : 20/11/2026 14:00 WIB");
            berkas.println("Kasir / Engine        : PBO " + Program_Kasir_3a20.VERSI_PROGRAM
                    + " (Barang, ItemBelanja, Transaksi)");
            berkas.println("Identitas             : " + Program_Kasir_3a20.NAMA_PENGEMBANG + " | "
                    + Program_Kasir_3a20.namaMahasiswa + " ("
                    + Program_Kasir_3a20.npmMahasiswa + " / "
                    + Program_Kasir_3a20.kelasMahasiswa + ")");
            berkas.println("------------------------------------------------------------------------");
            berkas.printf(Locale.ROOT, "%-33s| %3s | %-12s | %-13s%n",
                    "Nama Barang", "Qty", "Harga", "Subtotal");
            berkas.println("------------------------------------------------------------------------");
            for (ItemBelanja item : this.daftarItem) {
                Barang b = item.getBarang();
                if (b == null) {
                    continue;
                }
                berkas.printf(Locale.ROOT, "%-33s| %3d | Rp %9s | Rp %10s%n",
                        b.getNama(),
                        item.getKuantitas(),
                        Program_Kasir_3a20.formatRupiah(b.getHarga()),
                        Program_Kasir_3a20.formatRupiah(item.hitungSubtotal()));
            }
            berkas.println("------------------------------------------------------------------------");
            for (String baris : buatRingkasanPembayaran()) {
                berkas.println(baris);
            }
            berkas.println("========================================================================");
            berkas.println("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
            berkas.println("                    Terima Kasih Atas Kunjungan Anda!");
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal menulis nota ke berkas '" + namaBerkas + "'.");
            return;
        }

        System.out.println("[INFO] Nota resmi berhasil diekspor ke '" + namaBerkas + "'");
    }
}

// ============================================================================
// KELAS UTAMA: ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
// ============================================================================
// Komparasi C++ (Aturan 13):
// Di Java, fungsi main() dan helper global wajib dibungkus di dalam sebuah
// 'public class' yang namanya sama persis dengan nama file (.java), walaupun
// statusnya berperan sebagai orkestrator prosedural bagi objek-objek bisnis.

public class Program_Kasir_3a20 {

    // ========================================================================
    // KONFIGURASI IDENTITAS & UTILITAS FORMAT (Bukan State Transaksi)
    // ========================================================================
    // Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
    // Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
    public static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    public static final String VERSI_PROGRAM   = "Versi 3a20";
    public static final String namaMahasiswa   = "Budi Santoso";
    public static final String npmMahasiswa    = "22081010099";
    public static final String kelasMahasiswa  = "IF-26-PBO";

    private static final Scanner scanner = new Scanner(System.in);
    private static final int INPUT_VALID   = 1;
    private static final int INPUT_INVALID = 0;
    private static final int INPUT_EOF     = -1;

    // Utilitas pemformat angka Rupiah dengan pemisah ribuan titik (contoh: 104000 -> "104.000")
    public static String formatRupiah(long nominal) {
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

    public static void cetakGarisPemisah(char karakter, int panjang) {
        // String.valueOf(karakter).repeat(panjang) tersedia sejak Java 11+
        System.out.println(String.valueOf(karakter).repeat(panjang));
    }

    public static void tampilkanHeaderProgram() {
        // System.out.println() adalah padanan langsung dari std::cout << ... << "\n" di C++
        cetakGarisPemisah('=', 80);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)");
        System.out.println("       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)");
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

    public static void tampilkanFooterProgram() {
        cetakGarisPemisah('=', 80);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang : " + NAMA_PENGEMBANG);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
        System.out.println("Versi Program : " + VERSI_PROGRAM);
        cetakGarisPemisah('=', 80);
    }

    // Inisialisasi tepat 4 barang acak master dosen ke Heap via operator 'new'
    public static List<Barang> inisialisasiKatalog() {
        List<Barang> etalase = new ArrayList<>();
        etalase.add(new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30));
        etalase.add(new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25));
        etalase.add(new Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35));
        etalase.add(new Barang("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45));
        return etalase;
    }

    public static void tampilkanTabelEtalase(List<Barang> etalase) {
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
        cetakGarisPemisah('-', 93);
        System.out.println("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
        cetakGarisPemisah('-', 93);
        for (int i = 0; i < etalase.size(); i++) {
            etalase.get(i).tampilkanBaris(i + 1);
        }
        cetakGarisPemisah('-', 93);
    }

    public static String buatNomorTransaksi(int urutan) {
        return String.format(Locale.ROOT, "TRX261120-%03d", urutan);
    }

    // Pembaca bilangan bulat aman: meniru perilaku cin >> + bersihkanInputRusak() di C++
    private static int bacaBilanganBulat(int[] hasil) {
        if (!scanner.hasNext()) {
            return INPUT_EOF;
        }
        if (scanner.hasNextInt()) {
            hasil[0] = scanner.nextInt();
            return INPUT_VALID;
        }
        scanner.next();
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
        return INPUT_INVALID;
    }

    public static int layaniTransaksiPelanggan(int noUrutTransaksi, List<Barang> etalase) {
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi + " <<<");
        Transaksi trx = new Transaksi(buatNomorTransaksi(noUrutTransaksi));
        int[] bufferInput = new int[1];

        // Loop entri produk ke keranjang belanja milik objek Transaksi
        while (true) {
            tampilkanTabelEtalase(etalase);
            System.out.print("Pilih Nomor Barang (1-" + etalase.size() + ") atau 0 untuk Selesai: ");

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

            if (pilihan < 1 || pilihan > etalase.size()) {
                System.out.println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                        + etalase.size() + ".");
                continue;
            }

            Barang target = etalase.get(pilihan - 1);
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

        // Loop guarding pembayaran tunai hingga nominal uang cukup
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
            System.out.println("[PERINGATAN] Uang kurang sebesar Rp " + formatRupiah(kekurangan)
                    + "! Silakan bayar pas atau lebih.");
        }

        // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");

        return trx.hitungTotalTagihan();
    }

    public static boolean konfirmasiLanjutSesi() {
        System.out.print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        int[] bufferInput = new int[1];
        if (bacaBilanganBulat(bufferInput) != INPUT_VALID) {
            return false;
        }
        return bufferInput[0] == 1;
    }

    public static void tampilkanRekapitulasiShift(int totalPelanggan, int totalOmset, List<Barang> etalase) {
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        cetakGarisPemisah('=', 80);
        System.out.println("Total Pelanggan Terlayani : " + totalPelanggan + " Orang");
        System.out.println("Total Omset Penjualan     : Rp " + formatRupiah(totalOmset));
        System.out.println("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        cetakGarisPemisah('-', 83);
        System.out.println("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |");
        cetakGarisPemisah('-', 83);
        for (int i = 0; i < etalase.size(); i++) {
            Barang b = etalase.get(i);
            System.out.printf(Locale.ROOT,
                    "| %2d | %-6s | %-32s | %-18s | %9d |%n",
                    (i + 1), b.getKode(), b.getNama(), b.getKategori(), b.getStok());
        }
        cetakGarisPemisah('-', 83);
    }

    // ========================================================================
    // FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
    // ========================================================================
    public static void main(String[] args) {
        tampilkanHeaderProgram();
        List<Barang> etalase = inisialisasiKatalog();

        int totalPelanggan = 0;
        int totalOmset = 0;

        do {
            totalPelanggan++;
            totalOmset += layaniTransaksiPelanggan(totalPelanggan, etalase);
        } while (konfirmasiLanjutSesi());

        tampilkanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
        tampilkanFooterProgram();
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> tampilkanHeaderProgram()
 *           -> inisialisasiKatalog() [buat 4 objek Barang di Heap ke List<Barang>]
 *           -> Loop Sesi Kasir (do-while):
 *              a. Instansiasi new Transaksi("TRX261120-00N")
 *              b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
 *                 -> trx.tambahItem(Barang, qty)
 *              c. trx.cetakRingkasanKeranjang() [delegasi ItemBelanja.hitungSubtotal()]
 *              d. Loop Pembayaran: validasi uangBayar >= hitungTotalTagihan()
 *              e. trx.prosesPelunasan() [memotong stok objek Barang asli di Heap]
 *              f. trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *           -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *           -> tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pustaka & Pembeda Java vs C++):
 *    - Reference Semantics vs std::shared_ptr<Barang>:
 *      * Di C++, menyimpan 'Barang' by value di dalam ItemBelanja akan membuat
 *        salinan sehingga stok etalase tidak ikut terpotong; itulah sebabnya C++
 *        wajib memakai std::shared_ptr<Barang>.
 *      * Di Java, seluruh variabel bertipe Class ('Barang') otomatis menyimpan
 *        referensi ke alamat objek asli di Heap JVM. Saat objek dimasukkan ke
 *        ArrayList<Barang> dan diikat oleh ItemBelanja, keduanya menunjuk ke
 *        satu objek fisik yang sama, dan Garbage Collector (GC) otomatis
 *        membersihkan memori saat referensi tidak lagi dipakai.
 *    - Collections.unmodifiableList & Interface List<T>:
 *      * Atribut 'daftarItem' memakai tipe interface 'List<ItemBelanja>' dengan
 *        implementasi 'ArrayList<>' (padanan std::vector). Getter mengembalikan
 *        'Collections.unmodifiableList(daftarItem)' agar kode luar tidak bisa
 *        menambah/menghapus item secara ilegal tanpa melalui tambahItem().
 *    - try-with-resources + OutputStreamWriter + StandardCharsets.UTF_8:
 *      * Blok try (...) memastikan PrintWriter dan FileOutputStream otomatis
 *        ditutup begitu selesai (atau saat terjadi IOException), setara dengan
 *        destruktor RAII pada std::ofstream di C++.
 *    - Pembungkusan Class vs Paradigma Prosedural di Main:
 *      * Berbeda dengan C++ yang mengizinkan fungsi bebas di luar class, sintaks
 *        Java memaksa fungsi main() berada di dalam 'public class Program_Kasir_3a20'.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mengira 'ItemBelanja' menyalin objek 'Barang' atau lupa membandingkan
 *      referensi objek dengan '==' pada tambahItem(): untuk membandingkan isi
 *      String pakai '.equals()', tetapi untuk mengecek apakah dua ItemBelanja
 *      merujuk ke instansi Barang fisik yang sama di Heap justru pakai '=='.
 *    - Memanggil method pada variabel objek yang bernilai null tanpa penjagaan:
 *      memicu NullPointerException (padanan segmentation fault di C++).
 *    - Mengandalkan '%,d' pada System.out.printf tanpa kontrol pemisah ribuan:
 *      hasilnya bisa berubah antara ',' dan '.' tergantung Locale OS Windows!
 *      Helper formatRupiah() menjamin pemisah ribuan selalu konsisten titik '.'.
 *    - Lupa mengosongkan token rusak pada Scanner saat hasNextInt() bernilai false:
 *      menyebabkan infinite loop pembacaan input terminal.
 * ============================================================================
 */
