/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (JAVA)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.java
 * Versi Program : Versi 3a30 (Class Kasir / Controller & Pure OOP Orchestration)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, kita sudah memodelkan 3 class domain inti ('Barang',
 * 'ItemBelanja', dan 'Transaksi'), tetapi seluruh alur pelayanan kasir
 * (inisialisasi katalog, loop keranjang, input defensif, penomoran nota,
 * format Rupiah, dan rekapitulasi shift) masih berupa method statis prosedural
 * di dalam kelas utama 'Program_Kasir_3a20'.
 *
 * Pada Versi 3a30 ini, arsitektur Java berevolusi ke PURE OOP ORCHESTRATION:
 * 1. Penambahan Class Pengendali ('Class Kasir' / Controller):
 *    Seluruh method orkestrasi statis luar pada 3a20 dihapus dari kelas utama
 *    dan dipindahkan menjadi method objek di dalam 'Class Kasir'.
 *    Class utama 'Program_Kasir_3a30' kini murni hanya berisi method 'main()'.
 * 2. Pemisahan Visibilitas Method (+ Public API vs - Private Helper):
 *    - Atribut shift ('prefixTransaksi', 'etalase', 'totalPelangganTerlayani',
 *      'totalOmsetShift', 'scanner') dienkapsulasi ketat sebagai field 'private'.
 *    - Layanan utama seperti 'jalankanShift()', 'prosesSatuPelanggan()', dan
 *      'tampilkanRekapitulasiShift()' bersifat 'public' (+).
 *    - Detail internal mesin kasir ('inisialisasiKatalog()', 'buatNomorTransaksi()',
 *      'bacaBilanganBulat()', 'konfirmasiLanjutSesi()', 'formatRupiah()')
 *      dikunci sebagai method 'private' (-) agar tidak dipanggil sembarangan.
 * 3. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG11 : Biskuit Kelapa Kaleng 450 g              (Makanan Ringan)     - Rp 25.000 | Stok: 20
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg             (Sembako)            - Rp 12.000 | Stok: 35
 *    - BRG13 : Kecap Manis Botol 600 ml                 (Bumbu Dapur)        - Rp 21.000 | Stok: 30
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml   (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
 * 4. Ultra-Clean main() Architecture (<= 15 Baris Kode):
 *    Method main() kini ultra-ramping: hanya menginstansiasi objek
 *    'Kasir kasir = new Kasir("TRX261130-");' dan memanggil 'kasir.jalankanShift();'.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Oracle Java Code Conventions resmi:
 * - Nama Berkas & Class : PascalCase       -> Program_Kasir_3a30, Barang, ItemBelanja, Transaksi, Kasir
 *   (Alasan: membedakan cetak biru tipe/class dari variabel instansi objek secara langsung)
 * - Method & Atribut    : camelCase        -> jalankanShift, prosesSatuPelanggan, etalase
 *   (Alasan: menandai perilaku/field milik objek agar konsisten di seluruh ekosistem JVM)
 * - Konstanta           : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM, INPUT_VALID
 *   (Alasan: penanda visual kuat bahwa nilai bersifat static final baca-saja)
 * ============================================================================
 */

import java.io.FileOutputStream;          // Membuka aliran byte ke berkas fisik di disk (padanan C++ ofstream)
import java.io.IOException;               // Menangani pengecualian I/O saat penulisan berkas gagal
import java.io.OutputStreamWriter;        // Menjembatani karakter teks ke aliran byte UTF-8
import java.io.PrintWriter;               // Penulis teks berformat ke berkas (padanan manipulasi ostream C++)
import java.nio.charset.StandardCharsets; // Konstanta encoding UTF-8 standar tanpa BOM lintas OS
import java.util.ArrayList;               // Implementasi list dinamis di Java (padanan std::vector di C++)
import java.util.Collections;             // Utilitas pembungkus koleksi read-only (unmodifiableList)
import java.util.List;                    // Interface daftar berurutan untuk abstraksi & enkapsulasi
import java.util.Locale;                  // Pengaturan format lokal netral (Locale.ROOT) untuk String.format
import java.util.Scanner;                 // Pembaca aliran input terminal (padanan std::cin di C++)

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Komparasi C++:
// - Baik C++ maupun Java bersifat statically typed (tipe variabel wajib jelas).
// - Di Java, setiap class mandiri menyimpan helper privatnya sendiri sehingga
//   tidak bergantung pada method statis global di kelas utama Program_Kasir_3a30.

class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

    // Helper privat agar pemformatan ribuan '.' bebas dari method statis luar & Locale OS
    private static String formatRupiah(long nominal) {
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
                "| %2d | %-6s | %-40s | %-18s | Rp %9s | %4d |%n",
                noUrut,
                this.kode,
                this.nama,
                this.kategori,
                formatRupiah(this.harga),
                this.stok);
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Komparasi C++:
// - Di C++, atribut 'barang' butuh std::shared_ptr<Barang> agar menunjuk objek
//   asli di heap dan tidak menyalin objek (pass-by-value).
// - Di Java, tipe non-primitif 'Barang' OTOMATIS menyimpan referensi ke objek di
//   Heap (dikelola Garbage Collector). Akses membernya cukup memakai titik '.'.

class ItemBelanja {
    private Barang barang; // Referensi asosiasi ke 1 objek Barang fisik di Heap
    private int kuantitas;

    private static String formatRupiah(long nominal) {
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

    // Mencetak 1 baris ringkasan item keranjang belanja (lebar nama = 40 karakter)
    public void tampilkanBarisItem(int noUrut) {
        if (this.barang == null) {
            return;
        }
        System.out.printf(Locale.ROOT,
                "%d. %-40s x %3d @ Rp %7s = Rp %9s%n",
                noUrut,
                this.barang.getNama(),
                this.kuantitas,
                formatRupiah(this.barang.getHarga()),
                formatRupiah(hitungSubtotal()));
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi mengelola wadah nota, kalkulasi tagihan, pelunasan stok,
// cetak struk terminal, dan ekspor berkas nota resmi ber-EOL '\n' (UTF-8).

class Transaksi {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3a30";
    private static final String namaMahasiswa   = "Budi Santoso";
    private static final String npmMahasiswa    = "22081010099";
    private static final String kelasMahasiswa  = "IF-26-PBO";

    private String noTransaksi;
    private List<ItemBelanja> daftarItem; // Agregasi dinamis (padanan std::vector<ItemBelanja>)
    private int uangBayar;

    public Transaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
        this.daftarItem = new ArrayList<>();
        this.uangBayar = 0;
    }

    private static String formatRupiah(long nominal) {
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

    // Helper privat (tidak terekspos ke luar class) agar cetak layar & berkas tetap DRY
    private List<String> buatRingkasanPembayaran() {
        List<String> baris = new ArrayList<>();
        baris.add("Total Tagihan         : Rp " + formatRupiah(hitungTotalTagihan()));
        baris.add("Uang Dibayar          : Rp " + formatRupiah(this.uangBayar));
        baris.add("Uang Kembalian        : Rp " + formatRupiah(hitungKembalian()));
        return baris;
    }

    public String getNoTransaksi() { return this.noTransaksi; }

    // Collections.unmodifiableList menjaga enkapsulasi (padanan const vector& di C++)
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
        System.out.println("-".repeat(78));
        for (int i = 0; i < this.daftarItem.size(); i++) {
            this.daftarItem.get(i).tampilkanBarisItem(i + 1);
        }
        System.out.println("-".repeat(78));
        System.out.println("TOTAL TAGIHAN BELANJA : Rp " + formatRupiah(hitungTotalTagihan()));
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
        // try-with-resources otomatis menutup stream berkas (padanan RAII ofstream di C++)
        // Memakai "\n" eksplisit (bukan println/%n) agar EOL selalu LF bersih lintas OS
        try (PrintWriter berkas = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(namaBerkas), StandardCharsets.UTF_8))) {
            berkas.print("==============================================================================\n");
            berkas.print("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n");
            berkas.print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n");
            berkas.print("==============================================================================\n");
            berkas.print("No. Transaksi         : " + this.noTransaksi + "\n");
            berkas.print("Waktu Transaksi       : 30/11/2026 14:00 WIB\n");
            berkas.print("Kasir / Engine        : PBO " + VERSI_PROGRAM
                    + " (Barang, ItemBelanja, Transaksi, Kasir)\n");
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
                        formatRupiah(b.getHarga()),
                        formatRupiah(item.hitungSubtotal()));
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
// CLASS 4: KASIR (CONTROLLER & PURE OOP ORCHESTRATOR)
// ============================================================================
// Komparasi C++:
// - Seperti di C++, seluruh state operasional shift ('etalase',
//   'totalPelangganTerlayani', 'totalOmsetShift') dan helper privat dikemas
//   di dalam 'Class Kasir' alih-alih menjadi method statis prosedural di kelas main.

class Kasir {
    private static final String NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private static final String VERSI_PROGRAM   = "Versi 3a30";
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

    // Konstruktor: menyiapkan state shift, Scanner (padanan std::cin), & katalog awal
    public Kasir(String prefixTransaksi) {
        this.prefixTransaksi = prefixTransaksi;
        this.etalase = new ArrayList<>();
        this.totalPelangganTerlayani = 0;
        this.totalOmsetShift = 0;
        this.scanner = new Scanner(System.in);
        inisialisasiKatalog();
    }

    // Method privat (-): inisialisasi tepat 4 barang master dosen (Missing Code Baseline)
    private void inisialisasiKatalog() {
        this.etalase.clear();
        this.etalase.add(new Barang("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20));
        this.etalase.add(new Barang("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35));
        this.etalase.add(new Barang("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30));
        this.etalase.add(new Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25));
    }

    // Method privat (-): membentuk nomor transaksi berurutan (misal: TRX261130-001)
    private String buatNomorTransaksi(int urutan) {
        return String.format(Locale.ROOT, "%s%03d", this.prefixTransaksi, urutan);
    }

    // Method privat (-): pembaca bilangan bulat aman (padanan cin >> + clear/ignore di C++)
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

    // Method privat (-): konfirmasi apakah kasir melayani pelanggan berikutnya
    private boolean konfirmasiLanjutSesi() {
        System.out.print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        int[] bufferInput = new int[1];
        if (bacaBilanganBulat(bufferInput) != INPUT_VALID) {
            return false;
        }
        return bufferInput[0] == 1;
    }

    // Method privat (-): pemformat nominal Rupiah dengan pemisah ribuan titik '.'
    private String formatRupiah(long nominal) {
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

    private void cetakGarisPemisah(char karakter, int panjang) {
        System.out.println(String.valueOf(karakter).repeat(panjang));
    }

    // Accessor Methods (Getters) untuk memantau state shift secara aman
    public String getPrefixTransaksi() { return this.prefixTransaksi; }

    public List<Barang> getEtalase() {
        return Collections.unmodifiableList(this.etalase);
    }

    public int getTotalPelangganTerlayani() { return this.totalPelangganTerlayani; }
    public int getTotalOmsetShift() { return this.totalOmsetShift; }

    public void tampilkanHeaderProgram() {
        // System.out.println() adalah padanan langsung dari std::cout << ... << "\n" di C++
        cetakGarisPemisah('=', 80);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)");
        System.out.println("       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)");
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
        System.out.println("         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang : " + NAMA_PENGEMBANG);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
        System.out.println("Versi Program : " + VERSI_PROGRAM);
        cetakGarisPemisah('=', 80);
    }

    public void tampilkanTabelEtalase() {
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
        cetakGarisPemisah('-', 101);
        System.out.println("| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |");
        cetakGarisPemisah('-', 101);
        for (int i = 0; i < this.etalase.size(); i++) {
            this.etalase.get(i).tampilkanBaris(i + 1);
        }
        cetakGarisPemisah('-', 101);
    }

    // Melayani siklus lengkap 1 pelanggan: pilih barang -> bayar -> lunas -> struk
    public int prosesSatuPelanggan(int noUrutTransaksi) {
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi + " <<<");
        Transaksi trx = new Transaksi(buatNomorTransaksi(noUrutTransaksi));
        int[] bufferInput = new int[1];

        // Loop entri produk ke keranjang belanja milik objek Transaksi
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

    public void tampilkanRekapitulasiShift() {
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        cetakGarisPemisah('=', 80);
        System.out.println("Total Pelanggan Terlayani : " + this.totalPelangganTerlayani + " Orang");
        System.out.println("Total Omset Penjualan     : Rp " + formatRupiah(this.totalOmsetShift));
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

    // Orkestrator utama siklus hidup shift kasir (dipanggil langsung dari main)
    public void jalankanShift() {
        tampilkanHeaderProgram();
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
// Komparasi C++:
// Berbeda dengan C++ yang dapat menulis fungsi 'int main()' berdiri bebas di
// luar class, sintaks Java mewajibkan titik masuk 'main()' berada di dalam
// sebuah 'public class' bernama sama dengan nama file ('Program_Kasir_3a30').
// Pada Versi 3a30, class ini murni menjadi peluncur tanpa method prosedural lain!

public class Program_Kasir_3a30 {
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
 *    main() -> new Kasir("TRX261130-") [konstruktor panggil -inisialisasiKatalog()]
 *           -> kasir.jalankanShift():
 *              a. tampilkanHeaderProgram()
 *              b. Loop Shift (do-while):
 *                 - totalPelangganTerlayani++
 *                 - prosesSatuPelanggan(totalPelangganTerlayani):
 *                   * buatNomorTransaksi() -> new Transaksi("TRX261130-00N")
 *                   * Loop keranjang: tampilkanTabelEtalase() + bacaBilanganBulat()
 *                     -> trx.tambahItem(Barang, qty)
 *                   * trx.cetakRingkasanKeranjang()
 *                   * Loop pembayaran: validasi uangBayar >= hitungTotalTagihan()
 *                   * trx.prosesPelunasan() -> memotong stok objek Barang asli di Heap
 *                   * trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *                 - konfirmasiLanjutSesi()
 *              c. tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *              d. tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pure OOP Controller vs C++):
 *    - Pembungkusan Class vs Pure OOP Orchestration:
 *      * Pada Versi 3a20, 'Program_Kasir_3a20' masih menampung banyak method
 *        statis prosedural. Pada Versi 3a30, seluruh logika orkestrasi pindah
 *        ke instansi objek 'Kasir' sehingga kelas utama hanya berisi 'main()'.
 *    - Enkapsulasi State & Method Privat (-) pada Class Kasir:
 *      * 'scanner', 'etalase', 'totalPelangganTerlayani', dan 'totalOmsetShift'
 *        diakses lewat method instansi privat/publik, tidak lagi sebagai
 *        variabel global 'static' yang rawan konflik jika ada > 1 mesin kasir.
 *    - Reference Semantics vs std::shared_ptr<Barang> (C++):
 *      * Variabel 'Barang' di Java otomatis menyimpan referensi objek Heap yang
 *        dikelola Garbage Collector (GC), setara std::shared_ptr<Barang> di C++.
 *    - Konsistensi EOL '\n' pada PrintWriter di Windows:
 *      * Memakai 'berkas.print(... + "\n")' alih-alih 'println()' / '%n'
 *        menjamin file nota memakai EOL LF ('\n') tanpa '\r\n' (CRLF), sehingga
 *        hash SHA-256 nota identik lintas C++, Java, C#, Python, hingga Dart.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai 'println()' atau '%n' saat menulis berkas nota di Windows:
 *      Menyisipkan '\r\n' secara diam-diam sehingga parity byte-per-byte gagal.
 *    - Menaruh method helper statis di dalam 'public class Program_Kasir_3a30':
 *      Melanggar aturan Pure OOP Orchestration karena orkestrasi harus ada di
 *      dalam 'Class Kasir', bukan di kelas peluncur 'main()'.
 *    - Membandingkan referensi objek Barang dengan '.equals()' bawaan atau
 *      menyalin objek baru: pada 'tambahItem()', gunakan '==' untuk memastikan
 *      dua ItemBelanja merujuk ke instansi Barang fisik yang sama di Heap.
 *    - Lupa membuang token rusak dari Scanner saat 'hasNextInt()' bernilai false:
 *      Memicu infinite loop pembacaan input terminal.
 * ============================================================================
 */
