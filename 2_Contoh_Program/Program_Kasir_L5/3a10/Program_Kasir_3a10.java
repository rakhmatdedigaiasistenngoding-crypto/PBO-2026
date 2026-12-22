/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10 (JAVA)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.java
 * Versi Program : Versi 3a10 (Java OpenJDK 21)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tersebar di
 * 5 array paralel terpisah (kode[], nama[], kategori[], harga[], stok[]).
 * Kini seluruh karakteristik dan perilaku produk dibungkus ke dalam satu
 * entitas mandiri: Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & Data Hiding via Class `Barang`:
 *    Membungkus 5 atribut privat (kode, nama, kategori, harga, stok) agar
 *    tidak bisa dimanipulasi sembarangan dari luar class.
 * 2. Konstruktor Berparameter (Parameterized Constructor):
 *    Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat getKode(), getNama(), getKategori(), getHarga(),
 *    getStok(), serta menjaga nilai stok via setStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
 *    isStokCukup(), kurangiStok(), dan tampilkanBaris().
 * 5. Koleksi Objek Berbasis `List<Barang>` / `ArrayList<Barang>`:
 *    Menggantikan array paralel dengan satu koleksi objek dinamis serta
 *    memanfaatkan reference semantics bawaan Java untuk mutasi stok in-place.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai daftar pembantu
 *    prosedural sebelum dekomposisi objek transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (< 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan method main() yang ringkas sebagai orkestrator tingkat tinggi.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding - Aturan 13):
 * - Pembungkus Class Wajib: Di C++, fungsi bebas (free function) bisa berdiri
 *   di luar class; di Java, seluruh kode wajib berada di dalam class (`Program_Kasir_3a10`),
 *   sedangkan cetak biru entitas produk ditulis sebagai `class Barang` pendamping
 *   di berkas yang sama (tanpa titik koma `;` setelah kurung kurawal tutup `}`!).
 * - Value vs Reference Semantics: Di C++, `Barang target = etalase[i]` akan
 *   MENYALIN objek kecuali diberi `&` (`Barang& target`). Di Java, variabel
 *   bertipe class (`Barang target = etalase.get(i)`) SELALU menyimpan referensi
 *   ke objek asli di Heap, jadi perubahan stok langsung mengenai barang aslinya!
 * - Koleksi Dinamis: `List<Barang>` / `ArrayList<Barang>` di Java adalah padanan
 *   langsung dari `std::vector<Barang>` di C++.
 * - Output & Pemformatan: `System.out.println()` / `String.format()` di Java
 *   adalah padanan dari `std::cout <<` dan `<iomanip>` (`setw`/`left`/`right`) di C++.
 * - Pointer vs Referensi `this`: C++ memakai `this->kode` (operator panah),
 *   sedangkan Java memakai `this.kode` (operator titik).
 * - Transisi Terminologi PBO: Variabel mandiri -> Atribut/Field milik objek;
 *   Prosedur/Fungsi bebas -> Method perilaku milik Class.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File & Class : PascalCase / PascalCase_Underscore (Barang, Program_Kasir_3a10)
 * - Methods      : camelCase (isStokCukup, kurangiStok, jalankanSesiTransaksi)
 * - Constants    : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
 * - Variables    : camelCase (totalPelanggan, totalOmset, namaBerkasStruk)
 * Standar ini mengacu pada Oracle Java Code Conventions agar kode mudah dibaca
 * tim developer di seluruh dunia karena jenis identifier langsung terlihat dari hurufnya.
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Sesuai Oracle Java Code Conventions (Aturan 4.3), konstanta sistem memakai
 * UPPER_SNAKE_CASE. Namun khusus identitas template mahasiswa di main()
 * (namaMahasiswa, npmMahasiswa, kelasMahasiswa), penamaannya sengaja memakai
 * camelCase agar 100% patuh terhadap kontrak nama variabel template pada Aturan 12.
 * ============================================================================
 */

import java.io.FileOutputStream;   // [Baru 3a10] Stream biner untuk menulis berkas ke disk dengan kontrol encoding eksplisit
import java.io.IOException;
import java.io.OutputStreamWriter; // [Baru 3a10] Jembatan pengubah karakter Unicode menjadi byte UTF-8
import java.io.PrintWriter;        // [Baru 3a10] Penulis teks dengan method println() yang menyamakan EOL platform
import java.nio.charset.StandardCharsets; // [Baru 3a10] Konstanta standar UTF_8 tanpa risiko typo nama charset
import java.util.ArrayList;        // [Baru 3a10] Implementasi list dinamis di Heap (padanan std::vector di C++)
import java.util.List;             // [Baru 3a10] Interface kontrak koleksi berurutan agar kode lebih fleksibel
import java.util.Scanner;

// ============================================================================
// BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
// ============================================================================

// [Baru 3a10] Blueprint objek Barang; hanya 1 class boleh 'public' per file .java, sehingga Barang memakai akses paket
class Barang {
    // [Baru 3a10] 'private' mengunci data agar tidak bisa diacak-acak langsung dari luar class (Data Hiding)
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

    // Konstruktor berparameter: dipanggil otomatis saat 'new Barang(...)' dieksekusi di memori Heap
    public Barang(String kode, String nama, String kategori, int harga, int stok) {
        // [Baru 3a10] 'this.' menunjuk atribut milik objek ini sendiri agar tidak tertukar dengan parameter
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = Math.max(0, harga); // [Baru 3a10] Guarding via Math.max(): harga anti-minus (padanan std::max C++)
        this.stok = Math.max(0, stok);   // Guarding: stok awal minimal 0 unit
    }

    // Accessor Methods (Getters): jalur resmi membaca atribut privat secara aman (read-only)
    public String getKode() { return this.kode; }
    public String getNama() { return this.nama; }
    public String getKategori() { return this.kategori; }
    public int getHarga() { return this.harga; }
    public int getStok() { return this.stok; }

    // Mutator Method (Setter Terproteksi): satu-satunya pintu mengubah stok dengan validasi aman
    public void setStok(int stokBaru) {
        if (stokBaru >= 0) {
            this.stok = stokBaru;
        } else {
            System.out.println("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!");
        }
    }

    // Instance Behavior Methods: logika cek & potong stok kini jadi tanggung jawab objek Barang sendiri
    public boolean isStokCukup(int kuantitas) {
        return kuantitas > 0 && kuantitas <= this.stok;
    }

    public void kurangiStok(int kuantitas) {
        if (this.isStokCukup(kuantitas)) {
            this.stok -= kuantitas; // Mutasi langsung pada state internal objek ini di Heap
        }
    }

    // Delegasi cetak baris tabel: objek tahu cara memformat tampilannya sendiri secara simetris
    public void tampilkanBaris(int noUrut) {
        System.out.println(String.format("| %2d | %-6s | %-32s | %-18s | Rp %9s | %4d |",
                noUrut, this.kode, this.nama, this.kategori,
                Program_Kasir_3a10.formatAngkaRibuan(this.harga), this.stok));
    }
}

public class Program_Kasir_3a10 {

    // Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
    private static final int LEBAR_GARIS_UTAMA   = 80;
    private static final int LEBAR_TABEL_ETALASE = 93;
    private static final int LEBAR_TABEL_REKAP   = 97;
    private static final int LEBAR_STRUK         = 60;
    private static final int BATAS_STOK_KRITIS   = 10;

    // ========================================================================
    // UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
    // ========================================================================

    public static String formatAngkaRibuan(long nominal) {
        boolean negatif = (nominal < 0);
        long nilaiAbsolut = negatif ? -nominal : nominal;
        String strNominal = Long.toString(nilaiAbsolut);
        StringBuilder hasil = new StringBuilder();
        int hitung = 0;

        for (int i = strNominal.length() - 1; i >= 0; i--) {
            hasil.insert(0, strNominal.charAt(i));
            hitung++;
            if (hitung % 3 == 0 && i > 0) {
                hasil.insert(0, '.');
            }
        }
        return negatif ? ("-" + hasil.toString()) : hasil.toString();
    }

    public static String formatRupiah(long nominal) {
        return "Rp " + formatAngkaRibuan(nominal);
    }

    public static void cetakGarisPemisah(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        System.out.println(sb.toString());
    }

    // ========================================================================
    // BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
    // ========================================================================

    public static void tampilkanHeaderProgram(String namaPengembang, String namaMahasiswa,
                                              String npmMahasiswa, String kelasMahasiswa,
                                              String versiProgram) {
        cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)");
        System.out.println("          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS");
        System.out.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026");
        cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
        System.out.println("Identitas Pengembang : " + namaPengembang);
        cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
        System.out.println("Identitas Mahasiswa  :");
        System.out.println("Nama          : " + namaMahasiswa);
        System.out.println("NPM           : " + npmMahasiswa);
        System.out.println("Kelas         : " + kelasMahasiswa);
        System.out.println("Versi Program : " + versiProgram);
        cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
    }

    public static void tampilkanFooterProgram(String namaPengembang, String namaMahasiswa,
                                              String npmMahasiswa, String kelasMahasiswa,
                                              String versiProgram) {
        System.out.println();
        cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang    : " + namaPengembang);
        System.out.println("Mahasiswa     : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
        System.out.println("Versi Program : " + versiProgram);
        cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    }

    public static List<Barang> inisialisasiEtalaseToko() {
        // [Baru 3a10] Satu koleksi List<Barang> menggantikan 5 array paralel lama
        List<Barang> etalase = new ArrayList<Barang>(4);

        // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
        etalase.add(new Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50));
        etalase.add(new Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30));
        etalase.add(new Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70));
        etalase.add(new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100));
        return etalase;
    }

    public static void tampilkanEtalase(List<Barang> etalase) {
        System.out.println();
        System.out.println("DAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
        cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
        System.out.println("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
        cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);

        for (int i = 0; i < etalase.size(); i++) {
            // Delegasi: setiap objek Barang mencetak baris tabelnya sendiri
            etalase.get(i).tampilkanBaris(i + 1);
        }
        cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
    }

    // ========================================================================
    // BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
    // ========================================================================

    private static void bersihkanTokenSalah(Scanner scanner) {
        if (scanner.hasNext()) {
            scanner.next();
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
        }
    }

    public static int hitungQtyDiKeranjang(List<Integer> keranjangIndeks, List<Integer> keranjangQty, int idxBarang) {
        int total = 0;
        for (int i = 0; i < keranjangIndeks.size(); i++) {
            if (keranjangIndeks.get(i) == idxBarang) {
                total += keranjangQty.get(i);
            }
        }
        return total;
    }

    public static String buatNomorTransaksi(int noPelanggan) {
        return String.format("TRX261117-%03d", noPelanggan);
    }

    public static void cetakRingkasanKeranjang(List<Barang> etalase, List<Integer> keranjangIndeks,
                                               List<Integer> keranjangQty, List<Integer> keranjangSubtotal,
                                               int totalTagihan) {
        System.out.println();
        System.out.println("RINGKASAN KERANJANG BELANJA:");
        cetakGarisPemisah('-', 74);
        for (int i = 0; i < keranjangIndeks.size(); i++) {
            Barang item = etalase.get(keranjangIndeks.get(i));
            System.out.println(String.format("%d. %-32s x %3d @ %-10s = %s",
                    i + 1, item.getNama(), keranjangQty.get(i),
                    formatRupiah(item.getHarga()), formatRupiah(keranjangSubtotal.get(i))));
        }
        cetakGarisPemisah('-', 74);
        System.out.println("TOTAL TAGIHAN BELANJA : " + formatRupiah(totalTagihan));
    }

    private static String ulangKarakter(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        return sb.toString();
    }

    public static void tulisIsiStruk(PrintWriter out, String nomorTransaksi, String kasirBertugas,
                                     List<Barang> etalase, List<Integer> keranjangIndeks,
                                     List<Integer> keranjangQty, List<Integer> keranjangSubtotal,
                                     int totalTagihan, int uangBayar, int uangKembalian) {
        String garisSama = ulangKarakter('=', LEBAR_STRUK);
        String garisStrip = ulangKarakter('-', LEBAR_STRUK);

        out.println(garisSama);
        out.println("          STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        out.println("     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton");
        out.println(garisSama);
        out.println("No. Transaksi : " + nomorTransaksi);
        out.println("Kasir         : " + kasirBertugas);
        out.println(garisStrip);
        out.println("Rincian Belanja:");

        for (int i = 0; i < keranjangIndeks.size(); i++) {
            Barang item = etalase.get(keranjangIndeks.get(i));
            out.println((i + 1) + ". " + item.getNama());
            out.println(String.format("   %d x %-11s = %s",
                    keranjangQty.get(i), formatRupiah(item.getHarga()), formatRupiah(keranjangSubtotal.get(i))));
        }

        out.println(garisStrip);
        out.println("Total Tagihan : " + formatRupiah(totalTagihan));
        out.println("Uang Dibayar  : " + formatRupiah(uangBayar));
        out.println("Uang Kembalian: " + formatRupiah(uangKembalian));
        out.println(garisSama);
        out.println("Terima kasih telah berbelanja di Warung Makmur Jaya!");
        out.println("Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026");
        out.println(garisSama);
    }

    public static void eksporStrukKeBerkas(String namaBerkasStruk, String nomorTransaksi,
                                           String kasirBertugas, List<Barang> etalase,
                                           List<Integer> keranjangIndeks, List<Integer> keranjangQty,
                                           List<Integer> keranjangSubtotal, int totalTagihan,
                                           int uangBayar, int uangKembalian) {
        try (PrintWriter berkas = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(namaBerkasStruk, false), StandardCharsets.UTF_8))) {
            tulisIsiStruk(berkas, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
                    keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian);
            berkas.flush();
            System.out.println("[INFO] Nota resmi berhasil diekspor ke '" + namaBerkasStruk + "'");
        } catch (IOException e) {
            System.out.println("[PERINGATAN] Gagal membuat berkas struk '" + namaBerkasStruk + "'.");
        }
    }

    public static int prosesPembayaranTunai(int totalTagihan, Scanner scanner) {
        while (true) {
            System.out.print("Masukkan Uang Tunai Pembayaran (Rp): ");
            if (!scanner.hasNext()) {
                return totalTagihan;
            }
            if (!scanner.hasNextInt()) {
                bersihkanTokenSalah(scanner);
                System.out.println("[PERINGATAN] Nominal pembayaran harus berupa angka!");
                continue;
            }
            int uangBayar = scanner.nextInt();
            if (uangBayar < totalTagihan) {
                int selisihKurang = totalTagihan - uangBayar;
                System.out.println("[PERINGATAN] Uang kurang sebesar " + formatRupiah(selisihKurang)
                        + "! Silakan bayar pas atau lebih.");
                continue;
            }
            return uangBayar;
        }
    }

    // ========================================================================
    // BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
    // ========================================================================

    public static int jalankanSesiTransaksi(int noPelanggan, List<Barang> etalase,
                                            String kasirBertugas, Scanner scanner) {
        System.out.println();
        System.out.println(">>> MEMULAI TRANSAKSI KONSUMEN #" + noPelanggan + " <<<");

        // Daftar pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
        List<Integer> keranjangIndeks = new ArrayList<Integer>();
        List<Integer> keranjangQty = new ArrayList<Integer>();
        List<Integer> keranjangSubtotal = new ArrayList<Integer>();
        int jumlahProduk = etalase.size();

        while (true) {
            tampilkanEtalase(etalase);
            System.out.print("Pilih Nomor Barang (1-" + jumlahProduk + ") atau 0 untuk Selesai: ");
            if (!scanner.hasNext()) {
                break;
            }
            if (!scanner.hasNextInt()) {
                bersihkanTokenSalah(scanner);
                System.out.println("[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-" + jumlahProduk + ".");
                continue;
            }
            int pilihan = scanner.nextInt();

            if (pilihan == 0) {
                if (keranjangIndeks.isEmpty()) {
                    System.out.println("[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.");
                    continue;
                }
                break;
            }

            if (pilihan < 1 || pilihan > jumlahProduk) {
                System.out.println("[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-" + jumlahProduk + ".");
                continue;
            }

            int idxBarang = pilihan - 1;
            // [Baru 3a10] Referensi objek Java menunjuk langsung ke objek asli di dalam etalase (no copy!)
            Barang target = etalase.get(idxBarang);

            System.out.print("Masukkan Kuantitas Beli untuk [" + target.getNama() + "]: ");
            if (!scanner.hasNext()) {
                break;
            }
            if (!scanner.hasNextInt()) {
                bersihkanTokenSalah(scanner);
                System.out.println("[PERINGATAN] Kuantitas harus berupa angka bulat positif!");
                continue;
            }
            int qtyBeli = scanner.nextInt();

            if (qtyBeli <= 0) {
                System.out.println("[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.");
                continue;
            }

            int qtySudahDiKeranjang = hitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang);
            if (!target.isStokCukup(qtySudahDiKeranjang + qtyBeli)) {
                int sisaEfektif = target.getStok() - qtySudahDiKeranjang;
                System.out.println("[GALAT] Stok tidak mencukupi! Sisa stok [" + target.getNama()
                        + "] adalah " + sisaEfektif + ".");
                continue;
            }

            keranjangIndeks.add(idxBarang);
            keranjangQty.add(qtyBeli);
            keranjangSubtotal.add(target.getHarga() * qtyBeli);
            System.out.println("[OK] " + qtyBeli + " unit [" + target.getNama()
                    + "] berhasil dimasukkan ke keranjang belanja.");
        }

        if (keranjangIndeks.isEmpty()) {
            return 0;
        }

        int totalTagihan = 0;
        for (int sub : keranjangSubtotal) {
            totalTagihan += sub;
        }

        cetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan);
        int uangBayar = prosesPembayaranTunai(totalTagihan, scanner);
        int uangKembalian = uangBayar - totalTagihan;

        // Mutasi stok in-place langsung pada objek di Heap
        for (int i = 0; i < keranjangIndeks.size(); i++) {
            Barang target = etalase.get(keranjangIndeks.get(i));
            target.kurangiStok(keranjangQty.get(i));
        }

        String nomorTransaksi = buatNomorTransaksi(noPelanggan);
        String namaBerkasStruk = "struk_" + nomorTransaksi + ".txt";

        System.out.println();
        PrintWriter konsolWriter = new PrintWriter(System.out, true);
        tulisIsiStruk(konsolWriter, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
                keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian);
        eksporStrukKeBerkas(namaBerkasStruk, nomorTransaksi, kasirBertugas, etalase,
                keranjangIndeks, keranjangQty, keranjangSubtotal,
                totalTagihan, uangBayar, uangKembalian);
        return totalTagihan;
    }

    public static int konfirmasiPelangganBerikutnya(Scanner scanner) {
        while (true) {
            System.out.println();
            System.out.print("Apakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
            if (!scanner.hasNext()) {
                return 0;
            }
            if (!scanner.hasNextInt()) {
                bersihkanTokenSalah(scanner);
                System.out.println("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.");
                continue;
            }
            int pilihan = scanner.nextInt();
            if (pilihan == 0 || pilihan == 1) {
                return pilihan;
            }
            System.out.println("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).");
        }
    }

    public static void cetakLaporanRekapitulasiShift(int totalPelanggan, int totalOmset, List<Barang> etalase) {
        System.out.println();
        cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
        System.out.println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
        System.out.println("Total Pelanggan Terlayani : " + totalPelanggan + " Orang");
        System.out.println("Total Omset Penjualan     : " + formatRupiah(totalOmset));
        System.out.println();
        System.out.println("STATUS SISA STOK PADA OBJEK ETALASE:");
        cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
        System.out.println("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |");
        cetakGarisPemisah('-', LEBAR_TABEL_REKAP);

        for (int i = 0; i < etalase.size(); i++) {
            Barang item = etalase.get(i);
            String statusStok = (item.getStok() <= BATAS_STOK_KRITIS) ? "STOK KRITIS" : "Aman";
            System.out.println(String.format("| %2d | %-6s | %-32s | %-18s | %9d | %-11s |",
                    i + 1, item.getKode(), item.getNama(), item.getKategori(), item.getStok(), statusStok));
        }
        cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
    }

    // ========================================================================
    // BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
    // ========================================================================

    public static void main(String[] args) {
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 3a10";

        tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
        List<Barang> etalase = inisialisasiEtalaseToko();

        int totalPelanggan = 0;
        int totalOmset = 0;
        int lanjutSesi = 1;

        try (Scanner scanner = new Scanner(System.in)) {
            do {
                totalPelanggan++;
                totalOmset += jalankanSesiTransaksi(totalPelanggan, etalase, namaPengembang, scanner);
                lanjutSesi = konfirmasiPelangganBerikutnya(scanner);
            } while (lanjutSesi == 1);
        }

        cetakLaporanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan identitas pengembang & template mahasiswa, mencetak Header,
 *      lalu memanggil inisialisasiEtalaseToko() untuk menginstansiasi 4 objek
 *      `Barang` ke dalam `List<Barang> etalase`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan lewat jalankanSesiTransaksi():
 *      * Menampilkan etalase dengan mendelegasikan cetak ke `etalase.get(i).tampilkanBaris()`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan kecukupan
 *        stok langsung melalui method objek `target.isStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar nominal >= total tagihan.
 *      * Memotong stok objek asli di Heap lewat `target.kurangiStok(qty)`.
 *      * Mencetak struk ke terminal dan mengekspor nota ke `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS) dan
 *      tampilkanFooterProgram() menutup program dengan tertib.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21):
 *    - `java.util.List` & `java.util.ArrayList` (`List<Barang>`):
 *      Berbeda dengan array statis Java (`Barang[]`) yang ukurannya tetap sejak
 *      dibuat, `ArrayList` otomatis memperbesar kapasitasnya di memori Heap saat
 *      `.add()` dipanggil (padanan `std::vector` di C++). Penulisan `List<Barang>`
 *      di sisi kiri mengikuti prinsip "program to an interface" di industri Java.
 *    - `class Barang`, `private`, & `public` (Enkapsulasi & Data Hiding):
 *      Seluruh 5 atribut (`kode`, `nama`, `kategori`, `harga`, `stok`) dikunci
 *      dengan `private` agar kode luar (seperti `main`) tidak dapat menembak
 *      `target.stok = -99;`, melainkan harus melewati `setStok()` atau
 *      `kurangiStok()` yang memiliki pengaman (Guarding).
 *    - Konstruktor & Referensi `this.`:
 *      Konstruktor `Barang(...)` dipanggil saat operator `new` mengalokasikan objek
 *      baru di Heap. Berbeda dengan C++ yang memakai pointer panah `this->kode`,
 *      di Java `this` adalah referensi objek sehingga akses atribut memakai titik
 *      (`this.kode`).
 *    - Reference Semantics Bawaan Java vs C++ (`Barang target = etalase.get(i)`):
 *      Di C++, `Barang target = etalase[i]` tanpa `&` menyalin seluruh isi objek
 *      (Value Semantics). Sebaliknya di Java, seluruh variabel objek sejatinya
 *      berisi alamat referensi menuju objek di Heap, sehingga `target.kurangiStok()`
 *      otomatis mengubah stok objek asli di dalam `etalase` secara in-place.
 *    - `Math.max(0, stok)` & `StandardCharsets.UTF_8` + `PrintWriter`:
 *      `Math.max` menjaga nilai awal tidak negatif (padanan `std::max` C++),
 *      sedangkan `PrintWriter(new OutputStreamWriter(new FileOutputStream(...), StandardCharsets.UTF_8))`
 *      menjamin berkas `.txt` selalu UTF-8 murni tanpa BOM dan memakai `println()`
 *      yang konsisten dengan `std::ofstream` C++.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `public class Barang` di File `Program_Kasir_3a10.java`:
 *      Compiler `javac` mewajibkan nama `public class` sama persis dengan nama
 *      berkas. Class tambahan di berkas yang sama cukup ditulis `class Barang`.
 *    - Menutup `PrintWriter(System.out)` dengan `try-with-resources`:
 *      HATI-HATI! Jika `konsolWriter` yang membungkus `System.out` ditutup lewat
 *      `close()`, maka `System.out` ikut tertutup permanen sehingga output
 *      pelanggan kedua dan rekapitulasi tidak akan tampil di layar!
 *    - Membaca Token Salah pada `Scanner` dengan `nextLine()` Langsung:
 *      Saat `!scanner.hasNextInt()`, kursor masih berada sebelum whitespace/newline
 *      menuju token salah. Panggil `scanner.next()` dulu baru `nextLine()`, jika
 *      tidak bisa memicu infinite loop karena hanya membaca string kosong `""`.
 *    - Lupa Validasi `qty <= 0` Sebelum `isStokCukup()`:
 *      Karena `isStokCukup(0)` mengembalikan `false`, pemeriksaan `qty <= 0` harus
 *      diletakkan lebih awal agar pesan error akurat menyebut kuantitas invalid.
 * ============================================================================
 */
