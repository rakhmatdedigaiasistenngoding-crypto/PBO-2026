/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi Java
 * Bahasa       : Java (OpenJDK 21 LTS)
 * Target UI    : JavaFX (Aplikasi Kasir Desktop Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a21:
 * Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
 * pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
 * menggantikan ekspresi logika mentah yang panjang di dalam 'main()':
 * 1. Pengenalan Fungsi Predikat ('boolean'):
 *    Subprogram yang mengevaluasi kondisi tertentu dan hanya mengembalikan
 *    nilai kebenaran logika: 'true' (benar) atau 'false' (salah).
 * 2. Tiga Fungsi Predikat Baseline Dosen:
 *    a. isPilihanValid(int pilihan, int jumlahMaster) -> boolean:
 *       Memastikan nomor produk berada di rentang etalase yang tersedia.
 *    b. isKuantitasValid(int kuantitas) -> boolean:
 *       Memastikan jumlah pembelian minimal 1 unit.
 *    c. isUangKurang(int totalTagihan, int uangBayar) -> boolean:
 *       Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
 * 3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
 *    - Prosedur dekoratif: cetakGarisPemisah, tampilkanHeaderProgram,
 *      tampilkanFooterProgram, tampilkanEtalase (5 kolom).
 *    - Fungsi kalkulasi & waktu: hitungSubtotal, hitungKembalian,
 *      dapatkanWaktuSistem ("16-11-2026 10:30:00").
 * 4. Arsitektur Multi-Session POS: Tetap menggunakan perulangan 'do-while'
 *    untuk melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.
 *
 * JEMBATAN PEMAHAMAN C++ KE JAVA (ATURAN 13):
 * - Struktur Pembungkus ('public class'): Berbeda dengan C++ yang bisa
 *   menulis fungsi bebas di luar class, Java MEWAJIBKAN seluruh kode berada
 *   di dalam blok 'public class Program_Kasir_2a21'. Meski ada kata kunci
 *   'class', program ini BELUM memakai konsep PBO/OOP (belum ada objek data);
 *   semua prosedur/fungsi dibuat 'static' agar berfungsi seperti subprogram
 *   prosedural biasa di C++.
 * - Tipe Data Logika: Di C++ ditulis 'bool', sedangkan di Java wajib ditulis
 *   lengkap 'boolean'.
 * - Output Konsol: 'System.out.println(...)' dan 'System.out.print(...)' adalah
 *   padanan dari 'cout << ... << endl' dan 'cout << ...' di C++. Untuk pesan
 *   error fatal (EOF), 'System.err.println(...)' adalah padanan 'cerr << ...'.
 * - Format Tabel: 'System.out.printf(...)' menggantikan manipulator
 *   '<iomanip>' ('setw', 'left', 'right') milik C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh acuan dosen ini hanya menampilkan:
 * - Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
 *   non-sekuensial baru.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
 *   mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).
 *
 * ============================================================================
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ORACLE JAVA)
 * ============================================================================
 * Berdasarkan Oracle Java Code Conventions:
 * 1. Nama Class ('Program_Kasir_2a21') mengikuti konvensi penamaan file proyek
 *    dan umumnya memakai 'PascalCase'.
 * 2. Method / Subprogram & Variabel menggunakan 'camelCase' (contoh:
 *    'tampilkanEtalase', 'pilihanNomor'). Khusus fungsi predikat wajib diawali
 *    auxiliary verb seperti 'is...', 'has...', atau 'can...' (contoh:
 *    'isPilihanValid', 'isKuantitasValid', 'isUangKurang').
 * 3. Konstanta ('static final') umumnya memakai 'UPPER_SNAKE_CASE' (contoh:
 *    'JUMLAH_MASTER', 'MAX_KERANJANG').
 *    Catatan Kompromi Aturan 12 vs 4.3: Variabel template identitas wajib
 *    ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *    'versiProgram') tetap ditulis dalam 'camelCase' agar konsisten dengan
 *    kontrak template lintas-bahasa (Aturan 12).
 * ============================================================================
 */

import java.util.Scanner; // Pustaka standar Java untuk membaca input stream keyboard (padanan 'cin' di C++)

public class Program_Kasir_2a21 {

    // ========================================================================
    // DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
    // ========================================================================

    /**
     * Predikat 1: isPilihanValid
     * Mengecek apakah nomor menu produk masuk rentang 1..jumlahMaster.
     * Return: true jika valid, false jika di luar jangkauan etalase.
     */
    public static boolean isPilihanValid(int pilihan, int jumlahMaster) {
        // Mengembalikan hasil evaluasi boolean secara langsung (simpel & bersih!)
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    /**
     * Predikat 2: isKuantitasValid
     * Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
     * Return: true jika kuantitas > 0, false jika 0 atau negatif.
     */
    public static boolean isKuantitasValid(int kuantitas) {
        return (kuantitas > 0);
    }

    /**
     * Predikat 3: isUangKurang
     * Mengecek apakah nominal uang tunai pelanggan masih di bawah total tagihan.
     * Return: true jika uangBayar < totalTagihan (belum lunas), false jika cukup/lebih.
     */
    public static boolean isUangKurang(int totalTagihan, int uangBayar) {
        return (uangBayar < totalTagihan);
    }

    // ========================================================================
    // DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN ('void')
    // ========================================================================

    /**
     * Prosedur 1: cetakGarisPemisah
     * Mencetak garis pembatas visual konsol sesuai karakter dan panjang yang diminta.
     */
    public static void cetakGarisPemisah(char karakter, int panjang) {
        StringBuilder garis = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            garis.append(karakter);
        }
        // System.out.println() bekerja seperti 'cout << ... << endl' di C++
        System.out.println(garis.toString());
    }

    /**
     * Prosedur 2: tampilkanHeaderProgram
     * Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
     */
    public static void tampilkanHeaderProgram(String namaPengembang,
                                              String namaMahasiswa,
                                              String npmMahasiswa,
                                              String kelasMahasiswa,
                                              String versiProgram) {
        cetakGarisPemisah('=', 65);
        System.out.println("             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)");
        System.out.println("  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding");
        cetakGarisPemisah('=', 65);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("Versi      : " + versiProgram + " (Baseline Prosedural Menuju PBO)");
        cetakGarisPemisah('-', 65);
        System.out.println();
    }

    /**
     * Prosedur 3: tampilkanFooterProgram
     * Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
     */
    public static void tampilkanFooterProgram(String namaPengembang,
                                              String namaMahasiswa,
                                              String npmMahasiswa,
                                              String kelasMahasiswa,
                                              String versiProgram) {
        System.out.println();
        cetakGarisPemisah('=', 65);
        System.out.println("                  STATUS SESI KASIR TELAH DITUTUP");
        cetakGarisPemisah('=', 65);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Mahasiswa  : " + namaMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("Status     : Sesi Shift Kasir Berakhir dengan Aman (" + versiProgram + ")");
        cetakGarisPemisah('=', 65);
    }

    /**
     * Prosedur 4: tampilkanEtalase (Katalog Produk 5 Kolom Baseline)
     * Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
     */
    public static void tampilkanEtalase(String[] kode,
                                        String[] nama,
                                        String[] kategori,
                                        int[] harga,
                                        int jumlahMaster) {
        System.out.println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        cetakGarisPemisah('-', 83);
        // printf memakai format specifier ('-' = rata kiri, angka = lebar kolom), mirip setw() di C++
        System.out.printf("%-4s%-10s%-26s%-20s%23s%n",
                "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan");
        cetakGarisPemisah('-', 83);

        for (int i = 0; i < jumlahMaster; i++) {
            System.out.printf("%-4d%-10s%-26s%-20s%17s%6d%n",
                    (i + 1), kode[i], nama[i], kategori[i], "Rp ", harga[i]);
        }
        cetakGarisPemisah('-', 83);
        System.out.println();
    }

    // ========================================================================
    // DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
    // ========================================================================

    /**
     * Fungsi 1: hitungSubtotal
     * Mengalikan harga satuan dengan kuantitas beli untuk mendapatkan subtotal item.
     */
    public static int hitungSubtotal(int harga, int kuantitas) {
        return harga * kuantitas;
    }

    /**
     * Fungsi 2: hitungKembalian
     * Menghitung sisa uang kembalian pelanggan dari selisih bayar dan tagihan.
     */
    public static int hitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    /**
     * Fungsi 3: dapatkanWaktuSistem
     * Mengembalikan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
     */
    public static String dapatkanWaktuSistem() {
        return "16-11-2026 10:30:00";
    }

    // ========================================================================
    // PROSEDUR PEMBANTU INPUT AMAN & TAMPILAN STRUK (MODULARITAS 2a21)
    // ========================================================================

    /**
     * Fungsi Utilitas: bacaBilanganBulat
     * Membaca bilangan bulat dari Scanner secara aman (menangani EOF dan input non-angka).
     * Padanan dari kombinasi 'cin >> var', 'cin.eof()', dan 'bersihkanBufferInput()' di C++.
     */
    public static int bacaBilanganBulat(Scanner scanner,
                                        String prompt,
                                        String pesanEof,
                                        String pesanNonNumerik) {
        while (true) {
            System.out.print(prompt);
            // Jika aliran input berakhir (EOF), hentikan program dengan exit code 1
            if (!scanner.hasNext()) {
                System.err.println();
                System.err.println(pesanEof);
                scanner.close();
                System.exit(1); // Padanan 'return 1;' di main() C++
            }
            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }
            // Konsumsi token salah dan buang sisa baris agar tidak terjadi infinite loop
            scanner.next();
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            System.out.println(pesanNonNumerik);
        }
    }

    /**
     * Fungsi Utilitas: bacaKonfirmasiBiner
     * Memastikan user hanya mengetik 1 atau 0 untuk konfirmasi menu cepat.
     */
    public static int bacaKonfirmasiBiner(Scanner scanner,
                                          String prompt,
                                          String pesanEof,
                                          String pesanTidakValid) {
        while (true) {
            int nilai = bacaBilanganBulat(scanner, prompt, pesanEof, pesanTidakValid);
            if (nilai == 1 || nilai == 0) {
                System.out.println();
                return nilai;
            }
            System.out.println(pesanTidakValid);
        }
    }

    /**
     * Prosedur Pencetak Struk Nota Belanja Fisik Konsumen
     * Memisahkan detail tampilan struk agar fungsi main() tetap ringkas dan fokus.
     */
    public static void cetakStrukTransaksi(String waktuTransaksi,
                                           String namaMahasiswa,
                                           String npmMahasiswa,
                                           String[] namaBarang,
                                           int[] hargaBarang,
                                           int[] keranjangIndexMaster,
                                           int[] keranjangKuantitas,
                                           int[] keranjangSubtotal,
                                           int jumlahItemKeranjang,
                                           int totalBelanjaKotor,
                                           int totalTagihanBersih,
                                           int uangPembayaran,
                                           int uangKembalian) {
        System.out.println();
        cetakGarisPemisah('-', 65);
        System.out.println("                            WARUNG MAKMUR JAYA");
        System.out.println("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("                   (Seputaran Kampus Teknokrat Indonesia)");
        cetakGarisPemisah('-', 65);
        System.out.println("Waktu Transaksi : " + waktuTransaksi);
        System.out.println("Kasir Bertugas  : " + namaMahasiswa + " (" + npmMahasiswa + ")");
        cetakGarisPemisah('-', 65);
        System.out.printf("%-4s%-26s%14s%6s%15s%n",
                "No.", "Nama Barang", "Harga Satuan", "Qty", "Subtotal");
        cetakGarisPemisah('-', 65);

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndexMaster[i];
            System.out.printf("%-4s%-26s%8s%6d%6d%9s%6d%n",
                    ((i + 1) + "."), namaBarang[idx], "Rp ", hargaBarang[idx],
                    keranjangKuantitas[i], "Rp ", keranjangSubtotal[i]);
        }

        cetakGarisPemisah('-', 65);
        System.out.printf("%-48s: Rp %d%n", "Total Belanja Kotor", totalBelanjaKotor);
        System.out.printf("%-48s: Rp %d%n", "TOTAL TAGIHAN BERSIH", totalTagihanBersih);
        cetakGarisPemisah('-', 65);
        System.out.printf("%-48s: Rp %d%n", "Uang Tunai Diterima", uangPembayaran);
        System.out.printf("%-48s: Rp %d%n", "Uang Kembalian", uangKembalian);
        cetakGarisPemisah('=', 65);
        System.out.println("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA");
        System.out.println("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)");
        cetakGarisPemisah('-', 65);
        System.out.println("INFORMASI & KEBIJAKAN TOKO:");
        System.out.println("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).");
        System.out.println("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.");
        cetakGarisPemisah('=', 65);
        System.out.println();
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
    // ========================================================================

    public static void main(String[] args) {
        // --------------------------------------------------------------------
        // 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
        // --------------------------------------------------------------------
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 2a21";

        // --------------------------------------------------------------------
        // 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
        // --------------------------------------------------------------------
        final int JUMLAH_MASTER = 4;
        final String[] kodeBarang = {"BRG05", "BRG08", "BRG17", "BRG02"};
        final String[] namaBarang = {
            "Gula Pasir Kristal 1 kg",
            "Susu UHT Cokelat 1 L",
            "Sabun Mandi Cair 450 ml",
            "Beras RojoLele Super 5 kg"
        };
        final String[] kategoriBarang = {"Sembako", "Minuman", "Perlengkapan", "Sembako"};
        final int[] hargaBarang       = {17500, 18000, 22000, 68000};

        // Membuka aliran pembacaan keyboard standar (Scanner membungkus System.in)
        Scanner scanner = new Scanner(System.in);

        // --------------------------------------------------------------------
        // 3. Variabel Akumulator Sesi Kasir Harian
        // --------------------------------------------------------------------
        int totalPelangganDilayani = 0;
        int totalOmsetHarian = 0;
        int lanjutSesiKasir = 1;

        tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        // --------------------------------------------------------------------
        // 4. Perulangan Multi-Session Kasir (do-while Loop)
        // --------------------------------------------------------------------
        do {
            totalPelangganDilayani++;

            // Buffer keranjang belanja di-reset bersih setiap awal sesi pelanggan
            final int MAX_KERANJANG = 50;
            int[] keranjangIndexMaster = new int[MAX_KERANJANG];
            int[] keranjangKuantitas   = new int[MAX_KERANJANG];
            int[] keranjangSubtotal    = new int[MAX_KERANJANG];
            int jumlahItemKeranjang = 0;

            String waktuTransaksi = dapatkanWaktuSistem();

            System.out.println(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + totalPelangganDilayani + " <<<");
            System.out.println("Waktu Sistem : " + waktuTransaksi);
            cetakGarisPemisah('-', 65);

            tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

            // ----------------------------------------------------------------
            // 5. Input Item Belanja Pelanggan dengan Predikat Guarding
            // ----------------------------------------------------------------
            int tambahBarangLagi = 1;

            while (tambahBarangLagi == 1) {
                if (jumlahItemKeranjang >= MAX_KERANJANG) {
                    System.out.println(">> [INFO]: Kapasitas keranjang sesi ini sudah penuh (" + MAX_KERANJANG + " item).");
                    break;
                }

                // Guarding nomor barang menggunakan fungsi predikat isPilihanValid()
                int pilihanNomor;
                while (true) {
                    int inputPilihan = bacaBilanganBulat(
                            scanner,
                            "Pilih Nomor Barang (1 - " + JUMLAH_MASTER + ") : ",
                            ">> [ERROR]: Aliran input berakhir (EOF) saat memilih barang.",
                            ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " + JUMLAH_MASTER + "."
                    );
                    if (isPilihanValid(inputPilihan, JUMLAH_MASTER)) {
                        pilihanNomor = inputPilihan;
                        break;
                    }
                    System.out.println(">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " + JUMLAH_MASTER + ".");
                }

                // Guarding kuantitas menggunakan fungsi predikat isKuantitasValid()
                int kuantitasBeli;
                while (true) {
                    int inputKuantitas = bacaBilanganBulat(
                            scanner,
                            "Masukkan Jumlah Kuantitas Beli : ",
                            ">> [ERROR]: Aliran input berakhir (EOF) saat mengisi kuantitas.",
                            ">> [PERINGATAN]: Kuantitas minimal 1 unit!"
                    );
                    if (isKuantitasValid(inputKuantitas)) {
                        kuantitasBeli = inputKuantitas;
                        break;
                    }
                    System.out.println(">> [PERINGATAN]: Kuantitas minimal 1 unit!");
                }

                // Hitung subtotal lewat fungsi hitungSubtotal() lalu catat ke buffer
                int indexTerpilih = pilihanNomor - 1;
                int subtotalItem = hitungSubtotal(hargaBarang[indexTerpilih], kuantitasBeli);

                keranjangIndexMaster[jumlahItemKeranjang] = indexTerpilih;
                keranjangKuantitas[jumlahItemKeranjang]   = kuantitasBeli;
                keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
                jumlahItemKeranjang++;

                System.out.println(">> Item berhasil ditambahkan: " + kuantitasBeli + " x Rp "
                        + hargaBarang[indexTerpilih] + " = Rp " + subtotalItem);
                System.out.println();

                // Konfirmasi apakah pelanggan menambah item lagi (1 / 0)
                tambahBarangLagi = bacaKonfirmasiBiner(
                        scanner,
                        "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
                        ">> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi belanja.",
                        ">> [PERINGATAN]: Ketik 1 untuk tambah, atau 0 jika selesai."
                );
            }

            // ----------------------------------------------------------------
            // 6. Kalkulasi Total Tagihan Sesi (Baseline Dosen Tanpa Diskon)
            // ----------------------------------------------------------------
            int totalBelanjaKotor = 0;
            for (int i = 0; i < jumlahItemKeranjang; i++) {
                totalBelanjaKotor += keranjangSubtotal[i];
            }
            int totalTagihanBersih = totalBelanjaKotor;

            System.out.println("Total Belanja Kotor                             : Rp " + totalBelanjaKotor);
            System.out.println("TOTAL TAGIHAN BERSIH                            : Rp " + totalTagihanBersih);
            cetakGarisPemisah('-', 65);

            // ----------------------------------------------------------------
            // 7. Pembayaran Tunai & Guarding Uang Kurang via isUangKurang()
            // ----------------------------------------------------------------
            int uangPembayaran;
            while (true) {
                int inputBayar = bacaBilanganBulat(
                        scanner,
                        "Masukkan Uang Tunai Pembayaran (Rp) : ",
                        ">> [ERROR]: Aliran input berakhir (EOF) saat memasukkan pembayaran.",
                        ">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!"
                );
                if (!isUangKurang(totalTagihanBersih, inputBayar)) {
                    uangPembayaran = inputBayar;
                    break;
                }
                int selisihKurang = totalTagihanBersih - inputBayar;
                System.out.println(">> [PERINGATAN]: Uang pembayaran kurang Rp " + selisihKurang + "! Silakan bayar ulang.");
            }

            int uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);

            // ----------------------------------------------------------------
            // 8. Cetak Struk & Akumulasi Omset Harian
            // ----------------------------------------------------------------
            cetakStrukTransaksi(waktuTransaksi, namaMahasiswa, npmMahasiswa,
                    namaBarang, hargaBarang,
                    keranjangIndexMaster, keranjangKuantitas, keranjangSubtotal,
                    jumlahItemKeranjang, totalBelanjaKotor, totalTagihanBersih,
                    uangPembayaran, uangKembalian);

            totalOmsetHarian += totalTagihanBersih;

            // Konfirmasi lanjut ke sesi pelanggan berikutnya atau tutup shift kasir
            lanjutSesiKasir = bacaKonfirmasiBiner(
                    scanner,
                    "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
                    ">> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi sesi kasir.",
                    ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir."
            );

        } while (lanjutSesiKasir == 1);

        scanner.close();

        // --------------------------------------------------------------------
        // 9. Laporan Rekapitulasi Shift Kasir & Footer Program
        // --------------------------------------------------------------------
        cetakGarisPemisah('=', 65);
        System.out.println("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR");
        cetakGarisPemisah('=', 65);
        System.out.println("Waktu Penutupan Shift       : " + dapatkanWaktuSistem());
        System.out.println("Kasir Bertugas              : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        System.out.println("Jumlah Pelanggan Dilayani   : " + totalPelangganDilayani + " Transaksi");
        System.out.println("Total Omset Penjualan Bersih: Rp " + totalOmsetHarian);
        cetakGarisPemisah('=', 65);

        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi identitas Aturan 12 dan 4 item master baseline
     ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - tampilkanHeaderProgram() mencetak identitas pengembang dan mahasiswa.
   - Loop 'do-while' menjalankan sesi transaksi per pelanggan:
     * Buffer keranjang di-reset lokal di awal sesi agar bebas kebocoran data.
     * tampilkanEtalase() mencetak katalog 5 kolom memakai System.out.printf().
     * Input nomor barang, kuantitas, dan uang bayar dijaga oleh fungsi predikat
       'isPilihanValid()', 'isKuantitasValid()', dan 'isUangKurang()'.
     * 'hitungSubtotal()' dan 'hitungKembalian()' menghitung nilai transaksi.
     * 'cetakStrukTransaksi()' mencetak nota ritel lengkap; omset diakumulasi.
   - Saat kasir memilih '0', laporan rekapitulasi shift dan footer dicetak.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
   - Tipe Primitif 'boolean' di Java vs 'bool' di C++:
     Di JVM, tipe 'boolean' hanya mengenal 'true' atau 'false' murni (tidak
     bisa dikonversi paksa ke angka 1/0 seperti di C++). Hal ini membuat fungsi
     predikat lebih aman terhadap bug logika tidak disengaja.
   - Pustaka 'java.util.Scanner' & Pembersihan Buffer:
     Berbeda dengan 'cin >>' C++ yang langsung gagal flag-nya, 'Scanner'
     memeriksa token terlebih dahulu lewat 'hasNext()' (deteksi EOF) dan
     'hasNextInt()' (deteksi tipe angka). Jika user mengetik huruf, 'next()'
     mengambil token salah dan 'nextLine()' membuang sisa baris agar loop
     tidak macet.
   - 'System.out.printf()' & Spesifier '%n':
     Berbeda dengan '<iomanip>' di C++ yang mengubah state stream (sehingga
     harus di-reset), 'printf()' bersifat lokal per pemanggilan. Spesifier
     '%n' otomatis menghasilkan pemisah baris standar OS ('\r\n' di Windows).
   - Kata Kunci 'static' & 'final':
     Semua subprogram diberi 'static' agar bisa dipanggil langsung dari 'main()'
     tanpa membuat instance objek (tetap prosedural). Kata kunci 'final'
     adalah padanan 'const' di C++ untuk konstanta agar nilainya tidak berubah.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menulis tipe 'bool' di Java: Compiler akan menolak karena Java memakai
     nama lengkap 'boolean'.
   - Lupa membuang token salah saat '!scanner.hasNextInt()': Jika hanya
     mencetak peringatan tanpa memanggil 'scanner.next()', token huruf tetap
     menggantung di buffer dan memicu infinite loop.
   - Memanggil 'scanner.nextLine()' tepat setelah 'scanner.nextInt()': Sisa
     karakter newline di akhir baris angka akan membuat 'nextLine()' terbaca
     kosong bila tidak hati-hati; solusi aman adalah memeriksa 'hasNextLine()'.
   - Menganggap 'public class Program_Kasir_2a21' sudah berparadigma PBO:
     Padahal di versi 2a21 kita baru memakai class sebagai wadah teknis wajib
     Java, bukan untuk membungkus entitas data menjadi objek.
*/
