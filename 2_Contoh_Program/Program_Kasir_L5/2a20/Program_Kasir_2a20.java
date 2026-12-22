/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi Java
 * Bahasa       : Java (OpenJDK 21 / Enterprise Backend & Desktop POS)
 * Target UI    : JavaFX (Aplikasi Kasir Desktop Modern Berbasis MVC)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
 * dengan memisahkan Prosedur (void) dan Fungsi Berpenilai Kembali (return value) serta
 * mengambil waktu sistem secara otomatis:
 * 1. Pemisahan Prosedur (void) vs Fungsi Berpenilai Kembali (return value):
 *    - Prosedur (static void) dipakai untuk aksi tampilan/efek samping seperti
 *      tampilkanHeaderProgram(), cetakGarisPemisah(), tampilkanEtalase(),
 *      cetakLaporanRekapitulasi(), dan tampilkanFooterProgram().
 *    - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
 *      a. hitungSubtotal(int harga, int kuantitas) -> int
 *      b. hitungKembalian(int totalTagihan, int uangBayar) -> int
 *      c. dapatkanWaktuSistem() -> String (format Indonesia: dd-MM-yyyy HH:mm:ss)
 * 2. Clean Main Orchestrator:
 *    Method main() tidak lagi menghitung perkalian/pengurangan nominal secara terbuka,
 *    melainkan mendelegasikannya ke fungsi modular dan mengorkestrasi sesi multi-pelanggan.
 * 3. Klarifikasi Paradigma vs C++ (Aturan 13):
 *    - Di C++, fungsi dan prosedur bisa berdiri bebas di luar class. Sebaliknya, sintaks
 *      Java MEWAJIBKAN seluruh kode dibungkus di dalam 'public class Program_Kasir_2a20'.
 *    - Meskipun memakai kata kunci 'class', pada versi 2a20 kita BELUM menerapkan PBO
 *      (belum membuat objek/instansiasi dengan 'new Program_Kasir_2a20()'). Semua subprogram
 *      bersifat 'static' layaknya prosedur dan fungsi prosedural murni di C++.
 *    - Kelak di Seri 3a, variabel lokal di sini akan berevolusi menjadi Atribut/Field dan
 *      subprogram static akan berubah menjadi Method milik objek nyata.
 *
 * STANDAR PENAMAAN INTERNASIONAL (ORACLE JAVA CODE CONVENTIONS - NAMING CONVENTIONS):
 * 1. Nama Class       : PascalCase (UpperCamelCase) sesuai nama berkas, contoh: Program_Kasir_2a20.
 * 2. Method & Fungsi  : camelCase diawali kata kerja (verb), contoh: hitungSubtotal().
 * 3. Variabel & Param : camelCase deskriptif, contoh: totalTagihanAkhir, uangBayar.
 * 4. Konstanta Static : UPPER_SNAKE_CASE dengan 'static final', contoh: JUMLAH_MASTER.
 * 5. Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs 4.3):
 *    Variabel konstanta identitas Aturan 12 (namaPengembang, namaMahasiswa,
 *    npmMahasiswa, kelasMahasiswa, versiProgram) sengaja memakai gaya camelCase
 *    (bukan UPPER_SNAKE_CASE) agar konsisten dengan kontrak template identitas
 *    lintas bahasa dan mudah dikenali mahasiswa saat mengisi biodata.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
 *   BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
 *   BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
 * - Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
 *   dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
 * - Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
 *   prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
 * ============================================================================
 */

import java.time.LocalDateTime; // Pustaka Java 8+ untuk membaca tanggal & jam lokal sistem (padanan modern <ctime> C++)
import java.time.format.DateTimeFormatter; // Pemformat pola tanggal/jam agar aman tanpa bocor state seperti std::setfill di C++
import java.util.Locale; // Menjamin format angka standar netral (Locale.ROOT) bebas efek lokal regional
import java.util.Scanner; // Pembaca input terminal interaktif (padanan std::cin di C++)

public class Program_Kasir_2a20 {

    // ========================================================================
    // DEKLARASI PROSEDUR MODULAR (STATIC VOID - EFEK SAMPING TAMPILAN)
    // ========================================================================

    /**
     * Prosedur 1: cetakGarisPemisah
     * Mencetak garis pembatas antarmuka secara dinamis agar kode rapi (DRY).
     * Catatan C++: Java tidak mendukung default parameter seperti C++
     * (char karakter = '='), sehingga nilai parameter wajib dikirim saat dipanggil.
     */
    public static void cetakGarisPemisah(char karakter, int panjang) {
        // String.valueOf(karakter).repeat(panjang) tersedia sejak Java 11 (jauh lebih ringkas dari loop manual)
        System.out.println(String.valueOf(karakter).repeat(panjang));
    }

    /**
     * Prosedur 2: tampilkanHeaderProgram
     * Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
     * Padanan C++: System.out.println(...) menggantikan std::cout << ... << std::endl.
     */
    public static void tampilkanHeaderProgram(String namaPengembang,
                                              String namaMahasiswa,
                                              String npmMahasiswa,
                                              String kelasMahasiswa,
                                              String versiProgram) {
        cetakGarisPemisah('=', 75);
        System.out.println("             SISTEM KASIR WARUNG MAKMUR JAYA (" + versiProgram + ")");
        System.out.println("    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem");
        cetakGarisPemisah('=', 75);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Nama       : " + namaMahasiswa);
        System.out.println("Status     : Baseline Dosen " + versiProgram + " (Prosedural Modular)");
        cetakGarisPemisah('-', 75);
        System.out.println();
    }

    /**
     * Prosedur 3: tampilkanEtalase
     * Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
     * Komparasi C++: Berbeda dari C++ yang array-nya mengalami 'decay' ke pointer,
     * array Java adalah objek dengan properti '.length', namun 'jumlahMaster' tetap
     * dikirim sebagai batas tampilan agar signature identik dengan baseline C++.
     */
    public static void tampilkanEtalase(String[] kode,
                                        String[] nama,
                                        String[] kategori,
                                        int[] harga,
                                        int jumlahMaster) {
        System.out.println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        // String.format("%-4s", ...) menggantikan manipulator left + setw(4) di <iomanip> C++
        System.out.println(String.format(Locale.ROOT, "%-4s%-10s%-26s%-16s%14s",
                "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan"));
        cetakGarisPemisah('-', 75);

        for (int i = 0; i < jumlahMaster; i++) {
            System.out.println(String.format(Locale.ROOT, "%-4d%-10s%-26s%-16s%6s%8d",
                    (i + 1), kode[i], nama[i], kategori[i], "Rp ", harga[i]));
        }
        cetakGarisPemisah('-', 75);
    }

    /**
     * Prosedur 4: cetakLaporanRekapitulasi
     * Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
     */
    public static void cetakLaporanRekapitulasi(String namaPengembang,
                                                String waktuPenutupan,
                                                int totalPelangganShift,
                                                int totalOmsetShift) {
        cetakGarisPemisah('=', 75);
        System.out.println("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
        System.out.println("                         WARUNG MAKMUR JAYA");
        cetakGarisPemisah('-', 75);
        System.out.println(String.format(Locale.ROOT, "%-28s: %s", "Penanggung Jawab Kasir", namaPengembang));
        System.out.println(String.format(Locale.ROOT, "%-28s: %s", "Waktu Penutupan Shift", waktuPenutupan));
        System.out.println(String.format(Locale.ROOT, "%-28s: %d Transaksi", "Jumlah Pelanggan Dilayani", totalPelangganShift));
        System.out.println(String.format(Locale.ROOT, "%-28s: Rp %d", "Total Omset Penjualan", totalOmsetShift));
        System.out.println(String.format(Locale.ROOT, "%-28s: SHIFT SELESAI (KASIR RESMI DITUTUP)", "Status Operasional Kasir"));
        cetakGarisPemisah('=', 75);
    }

    /**
     * Prosedur 5: tampilkanFooterProgram
     * Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
     */
    public static void tampilkanFooterProgram(String namaPengembang,
                                              String namaMahasiswa,
                                              String npmMahasiswa,
                                              String kelasMahasiswa,
                                              String versiProgram) {
        System.out.println();
        cetakGarisPemisah('=', 75);
        System.out.println("               TERIMA KASIH ATAS KUNJUNGAN ANDA");
        System.out.println("          Barang yang sudah dibeli dapat ditukar dalam");
        System.out.println("             waktu maksimal 1x24 jam dengan struk sah.");
        cetakGarisPemisah('-', 75);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Nama       : " + namaMahasiswa);
        System.out.println("Versi      : " + versiProgram + " (Sesi Kasir Berakhir Aman)");
        cetakGarisPemisah('=', 75);
    }

    // ========================================================================
    // DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
    // ========================================================================

    /**
     * Fungsi 1: hitungSubtotal (Pure Function)
     * Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
     */
    public static int hitungSubtotal(int harga, int kuantitas) {
        return harga * kuantitas;
    }

    /**
     * Fungsi 2: hitungKembalian (Pure Function)
     * Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
     */
    public static int hitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    /**
     * Fungsi 3: dapatkanWaktuSistem
     * Membaca jam sistem komputer melalui LocalDateTime.now() dan memformatnya
     * ke pola Indonesia: dd-MM-yyyy HH:mm:ss (jauh lebih ringkas dibanding struct tm di C++).
     */
    public static String dapatkanWaktuSistem() {
        LocalDateTime waktuSekarang = LocalDateTime.now();
        DateTimeFormatter pemformat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return waktuSekarang.format(pemformat);
    }

    /**
     * Fungsi Pembantu: bacaAngka
     * Membaca bilangan bulat dari Scanner secara aman (padanan defensif untuk std::cin >>).
     * Bila stream input terputus (EOF) atau bukan bilangan bulat, program keluar dengan exit code 1.
     */
    public static int bacaAngka(Scanner inputScanner) {
        if (!inputScanner.hasNextInt()) {
            System.err.println("[Error Fatal]: Input harus berupa bilangan bulat atau aliran input berakhir!");
            System.exit(1);
        }
        return inputScanner.nextInt();
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ORCHESTRATOR)
    // ========================================================================
    public static void main(String[] args) {
        // --------------------------------------------------------------------
        // 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
        // --------------------------------------------------------------------
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 2a20";

        // --------------------------------------------------------------------
        // 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
        // --------------------------------------------------------------------
        // Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
        // 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
        // 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
        // 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
        // 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
        final int JUMLAH_MASTER = 4;

        String[] kodeBarang     = {"BRG03", "BRG14", "BRG07", "BRG20"};
        String[] namaBarang     = {
            "Minyak Goreng Sawit",
            "Deterjen Bubuk Bersih",
            "Teh Celup Melati",
            "Air Mineral Galon"
        };
        String[] kategoriBarang = {"Sembako", "Perlengkapan", "Minuman", "Minuman"};
        int[] hargaBarang       = {35000, 19500, 8000, 20000};

        // Objek Scanner membungkus System.in (sepadan dengan std::cin di C++)
        Scanner inputScanner = new Scanner(System.in);

        // Akumulator rekapitulasi shift kasir lintas sesi
        int totalPelangganShift = 0;
        int totalOmsetShift = 0;
        int lanjutSesi = 0;

        // Tampilkan Header pembuka program beserta identitas Aturan 12
        tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        // --------------------------------------------------------------------
        // 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
        // --------------------------------------------------------------------
        do {
            // Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
            final int MAX_KERANJANG = 20;
            int[] keranjangIndexBarang = new int[MAX_KERANJANG];
            int[] keranjangQty         = new int[MAX_KERANJANG];
            int[] keranjangSubtotal    = new int[MAX_KERANJANG];
            int jumlahItemKeranjang    = 0;

            String waktuTransaksi = dapatkanWaktuSistem();

            System.out.println(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + (totalPelangganShift + 1) + " <<<");
            System.out.println("Waktu Sistem : " + waktuTransaksi);
            cetakGarisPemisah('-', 75);

            tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

            // Pengisian keranjang dinamis ('while' loop)
            int lanjutBelanja = 1;
            while (lanjutBelanja == 1) {
                if (jumlahItemKeranjang >= MAX_KERANJANG) {
                    System.out.println("[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal "
                            + MAX_KERANJANG + " item)!");
                    break;
                }

                System.out.print("\nPilih Nomor Barang (1 - " + JUMLAH_MASTER + ") : ");
                int nomorPilihan = bacaAngka(inputScanner);

                // Menu Guarding: Pastikan nomor barang valid dalam rentang 1..JUMLAH_MASTER
                while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                    System.out.print("[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai "
                            + JUMLAH_MASTER + " : ");
                    nomorPilihan = bacaAngka(inputScanner);
                }

                int indexDipilih = nomorPilihan - 1;
                System.out.print("Masukkan Jumlah Kuantitas Beli : ");
                int qtyBeli = bacaAngka(inputScanner);

                // Menu Guarding: Pastikan kuantitas minimal 1 unit
                while (qtyBeli <= 0) {
                    System.out.print("[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ");
                    qtyBeli = bacaAngka(inputScanner);
                }

                // Delegasikan perhitungan subtotal ke fungsi hitungSubtotal() (bukan rumus terbuka)
                int subtotalItem = hitungSubtotal(hargaBarang[indexDipilih], qtyBeli);

                keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
                keranjangQty[jumlahItemKeranjang]         = qtyBeli;
                keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
                jumlahItemKeranjang++;

                System.out.println(">> Item berhasil ditambahkan: " + namaBarang[indexDipilih]
                        + " (" + qtyBeli + " x Rp " + hargaBarang[indexDipilih]
                        + ") = Rp " + subtotalItem);

                System.out.print("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ");
                lanjutBelanja = bacaAngka(inputScanner);

                while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                    System.out.print("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ");
                    lanjutBelanja = bacaAngka(inputScanner);
                }
            }

            // Hitung total kotor dari akumulasi keranjang
            int totalBelanjaKotor = 0;
            for (int i = 0; i < jumlahItemKeranjang; i++) {
                totalBelanjaKotor += keranjangSubtotal[i];
            }

            // Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
            int diskonBelanja = 0;
            int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

            System.out.println();
            cetakGarisPemisah('=', 75);
            System.out.println("RINGKASAN PEMBAYARAN KONSUMEN");
            cetakGarisPemisah('-', 75);
            System.out.println(String.format(Locale.ROOT, "%-28s: Rp %d", "Total Belanja Kotor", totalBelanjaKotor));
            System.out.println(String.format(Locale.ROOT, "%-28s: Rp %d", "Diskon Belanja", diskonBelanja));
            System.out.println(String.format(Locale.ROOT, "%-28s: Rp %d", "Total Tagihan Akhir", totalTagihanAkhir));
            cetakGarisPemisah('-', 75);

            // Pembayaran tunai & validasi uang kurang via 'while' loop
            System.out.print("Masukkan Uang Pembayaran Tunai : Rp ");
            int uangBayar = bacaAngka(inputScanner);

            while (uangBayar < totalTagihanAkhir) {
                int selisihKurang = totalTagihanAkhir - uangBayar;
                System.out.println("[Peringatan]: Uang pembayaran kurang sebesar Rp " + selisihKurang + "!");
                System.out.print("Masukkan kembali uang tunai yang mencukupi : Rp ");
                uangBayar = bacaAngka(inputScanner);
            }

            // Delegasikan perhitungan kembalian ke fungsi hitungKembalian()
            int uangKembalian = hitungKembalian(totalTagihanAkhir, uangBayar);
            System.out.println("Uang Kembalian Konsumen          : Rp " + uangKembalian);
            System.out.println();

            // Cetak nota struk belanja sesi ini
            cetakGarisPemisah('=', 75);
            System.out.println("                      WARUNG MAKMUR JAYA");
            System.out.println("                 NOTA RESMI PENJUALAN RITEL");
            System.out.println("Waktu Transaksi : " + waktuTransaksi);
            System.out.println("Kasir Bertugas  : " + namaMahasiswa + " (" + npmMahasiswa + ")");
            cetakGarisPemisah('-', 75);
            System.out.println(String.format(Locale.ROOT, "%-4s%-26s%-8s%14s%18s",
                    "No", "Nama Barang", "Qty", "Harga", "Subtotal"));
            cetakGarisPemisah('-', 75);

            for (int i = 0; i < jumlahItemKeranjang; i++) {
                int idx = keranjangIndexBarang[i];
                System.out.println(String.format(Locale.ROOT, "%-4d%-26s%-8d%6s%8d%7s%11d",
                        (i + 1), namaBarang[idx], keranjangQty[i], "Rp ", hargaBarang[idx], "Rp ", keranjangSubtotal[i]));
            }
            cetakGarisPemisah('-', 75);
            System.out.println(String.format(Locale.ROOT, "%-38s: Rp %d", "Total Tagihan Akhir", totalTagihanAkhir));
            System.out.println(String.format(Locale.ROOT, "%-38s: Rp %d", "Uang Pembayaran Tunai", uangBayar));
            System.out.println(String.format(Locale.ROOT, "%-38s: Rp %d", "Uang Kembalian", uangKembalian));
            cetakGarisPemisah('=', 75);
            System.out.println();

            // Akumulasi statistik shift kasir
            totalPelangganShift++;
            totalOmsetShift += totalTagihanAkhir;

            System.out.print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ");
            lanjutSesi = bacaAngka(inputScanner);

            while (lanjutSesi != 1 && lanjutSesi != 0) {
                System.out.print("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ");
                lanjutSesi = bacaAngka(inputScanner);
            }
            System.out.println();

        } while (lanjutSesi == 1);

        // Tutup resource Scanner dengan rapi sebelum program berakhir
        inputScanner.close();

        // --------------------------------------------------------------------
        // 4. PENUTUPAN SHIFT & FOOTER PROGRAM
        // --------------------------------------------------------------------
        cetakLaporanRekapitulasi(namaPengembang, dapatkanWaktuSistem(), totalPelangganShift, totalOmsetShift);
        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
 *    [Mulai]
 *      -> tampilkanHeaderProgram(...)
 *      -> do {
 *           reset keranjang sesi lokal -> dapatkanWaktuSistem() -> tampilkanEtalase(...)
 *           -> while (lanjutBelanja == 1) { input + menu guarding -> hitungSubtotal(...) }
 *           -> hitung total kotor & validasi bayar tunai -> hitungKembalian(...)
 *           -> cetak nota belanja -> akumulasi totalPelangganShift & totalOmsetShift
 *         } while (lanjutSesi == 1)
 *      -> cetakLaporanRekapitulasi(...)
 *      -> tampilkanFooterProgram(...)
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA BARU (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    a. java.time.LocalDateTime & java.time.format.DateTimeFormatter:
 *       - Paket java.time (diperkenalkan sejak Java 8) menggantikan kelas lawas
 *         java.util.Date/Calendar yang rawan bug (seperti indeks bulan dari 0 dan
 *         tahun dari 1900 layaknya struct tm di C++).
 *       - LocalDateTime.now() mengambil tanggal dan waktu lokal dari jam OS secara
 *         immutable (aman untuk multithreading), lalu DateTimeFormatter memformatnya
 *         menjadi String pola "dd-MM-yyyy HH:mm:ss" tanpa efek samping global.
 *       - Perhatian huruf besar/kecil pola: 'MM' = Bulan (01-12), sedangkan 'mm' = Menit!
 *    b. String.format(Locale.ROOT, ...) vs <iomanip> C++:
 *       - Di C++, setw() dan left/right bersifat stateful pada stream std::cout
 *         sehingga jika lupa reset dengan setfill(' '), tabel berikutnya ikut rusak.
 *       - Di Java, String.format() bersifat stateless (tidak mengubah status System.out),
 *         memakai penanda %-26s (rata kiri 26 karakter) dan %14s (rata kanan 14 karakter).
 *    c. String.valueOf(karakter).repeat(panjang):
 *       - Fitur modern sejak Java 11 untuk mengulang karakter secara cepat di memori
 *         menggunakan internal array byte, menggantikan perulangan for manual.
 *
 * 3. PROSEDUR (VOID) VS FUNGSI BERPENILAI KEMBALI & KOMPARASI C++ (ATURAN 13):
 *    - Prosedur (static void) melakukan aksi cetak ke System.out dan tidak bisa
 *      disarangkan sebagai argumen fungsi lain.
 *    - Fungsi berpenilai kembali (static int / static String) mengembalikan nilai
 *      via 'return'. Contoh penyarangan: dapatkanWaktuSistem() dipanggil langsung
 *      di dalam argumen cetakLaporanRekapitulasi(...).
 *    - Pembungkus 'public class Program_Kasir_2a20' adalah syarat sintaks Java, bukan
 *      penerapan PBO (seluruh method memakai 'static' layaknya fungsi bebas C++).
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Salah menulis pola waktu "dd-mm-yyyy" (huruf 'm' kecil semua), yang membuat
 *      Java mencetak angka MENIT di posisi BULAN! Wajib "dd-MM-yyyy HH:mm:ss".
 *    - Lupa menambahkan kata kunci 'static' pada prosedur/fungsi baru, menyebabkan
 *      error kompilasi "non-static method cannot be referenced from a static context".
 *    - Nama file tidak sama persis dengan nama public class (Program_Kasir_2a20.java).
 *    - Memakai Scanner.nextInt() tanpa mengecek hasNextInt() saat aliran input kosong,
 *      yang memicu exception tanpa pesan kesalahan yang jelas.
 * ============================================================================
 */
