/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : Java (OpenJDK 21 - Komparasi Baseline C++)
 * Target UI    : JavaFX (Aplikasi Desktop POS Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a30 (EVOLUSI DARI VERSI 2a21):
 * Pada Versi 2a21, kita sudah memisahkan logika validasi ke fungsi predikat boolean.
 * Namun method main() masih "gemuk" (bloated main) karena menampung detail
 * perulangan keranjang belanja, pembayaran, pencetakan struk, dan rekapitulasi.
 * Pada Versi 2a30, kita menerapkan prinsip industri CLEAN MAIN ARCHITECTURE
 * dan Separation of Concerns (SoC):
 * 1. Fungsi Orkestrasi Sesi Mandiri:
 *    - layaniTransaksiPelanggan(...) -> int
 *      Membungkus seluruh siklus belanja 1 pelanggan (tampil etalase, input
 *      keranjang dengan predikat guarding, pembayaran tunai, cetak struk) lalu
 *      mengembalikan (return) nominal total tagihan bersih ke main().
 * 2. Prosedur Rekapitulasi Terisolasi:
 *    - cetakLaporanRekapitulasi(...) -> void
 *      Memisahkan laporan penutupan shift kasir dari main().
 * 3. Clean Main Routine (<= 35 Baris):
 *    - main() bertindak murni sebagai konduktor tingkat tinggi (inisialisasi data,
 *      header, loop sesi, rekapitulasi, footer).
 * 4. Paradigma Prosedural Modular (BELUM OOP):
 *    - Meskipun sintaks Java mewajibkan wadah 'public class Program_Kasir_2a30',
 *      seluruh subprogram di dalamnya bersifat 'static' (prosedural modular di RAM),
 *      BELUM membuat cetakan objek bisnis maupun operasi berkas permanen.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ORACLE JAVA):
 * - Nama File & Class: PascalCase (Program_Kasir_2a30 mengikuti konvensi penamaan file versi proyek).
 * - Method predikat boolean: camelCase diawali kata tanya (isPilihanValid,
 *   isKuantitasValid, isUangKurang, isKonfirmasiValid).
 * - Method prosedur & komputasi: camelCase diawali kata kerja (hitungSubtotal,
 *   layaniTransaksiPelanggan, cetakLaporanRekapitulasi).
 * - Konstanta umum: UPPER_SNAKE_CASE dengan modifier 'static final' (contoh: MAX_KERANJANG).
 * - Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Oracle Java):
 *   Menurut Oracle Java Code Conventions, konstanta 'static final' lazim memakai
 *   UPPER_SNAKE_CASE. Namun khusus lima identitas wajib Aturan 12 (namaPengembang,
 *   namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram), penamaan sengaja
 *   memakai camelCase agar seragam lintas 9 bahasa saat verifikasi watermark.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Program contoh dosen ini memuat tepat 4 produk acak non-sekuensial:
 *   1. BRG09 - Kopi Bubuk Robusta Lampung 250 g (Rp 22500)
 *   2. BRG12 - Mie Instan Goreng Spesial 85 g   (Rp 3500)
 *   3. BRG01 - Beras Ramos Pandan Wangi 5 kg    (Rp 72500)
 *   4. BRG16 - Pasta Gigi Herbal                (Rp 12500)
 * - Atribut jumlah persediaan gudang dan ukuran kemasan sengaja dihilangkan
 *   untuk dilengkapi mahasiswa pada tugas modifikasi (10 produk acak).
 */

import java.util.Scanner; // Padanan #include <iostream> (cin): kelas pembaca input terminal standar Java

// Komparasi C++ (Aturan 13): C++ bisa langsung menulis fungsi bebas di luar class,
// sedangkan Java WAJIB membungkus semua kode dalam class. Di versi prosedural ini,
// 'public class Program_Kasir_2a30' cuma wadah sintaks (belum jadi objek OOP).
public class Program_Kasir_2a30 {

    // ========================================================================
    // IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
    // ========================================================================
    // Di C++ cukup 'const string'; di Java dipakai 'static final String' agar bisa diakses dari main()
    private static final String namaPengembang = "Rakhmat Dedi G";
    private static final String namaMahasiswa  = "Budi Santoso";
    private static final String npmMahasiswa   = "22081010099";
    private static final String kelasMahasiswa = "IF-26-PBO";
    private static final String versiProgram   = "Versi 2a30";

    // ========================================================================
    // SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN ('void')
    // ========================================================================

    /**
     * Prosedur 1: cetakGarisPemisah
     * Mencetak garis horizontal dengan karakter dan panjang fleksibel.
     * Catatan Java: Tidak ada default parameter seperti C++ (char = '=', int = 74),
     * jadi pemanggil mengirim kedua argumen secara eksplisit.
     */
    static void cetakGarisPemisah(char karakter, int panjang) {
        // String.valueOf(karakter).repeat(panjang) adalah fitur ringkas Java 11+ pengganti setfill/setw C++
        System.out.println(String.valueOf(karakter).repeat(panjang));
    }

    /**
     * Prosedur 2: tampilkanHeaderProgram
     * Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
     */
    static void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 74);
        // System.out.println() adalah padanan langsung dari 'cout << ... << endl;' di C++
        System.out.println("             SISTEM KASIR WARUNG MAKMUR JAYA (" + versiProgram + ")");
        System.out.println("     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture");
        cetakGarisPemisah('=', 74);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("Status     : Baseline Reference " + versiProgram + " (Prosedural Modular)");
        cetakGarisPemisah('-', 74);
        System.out.println();
    }

    /**
     * Prosedur 3: tampilkanFooterProgram
     * Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12.
     */
    static void tampilkanFooterProgram() {
        System.out.println();
        cetakGarisPemisah('=', 74);
        System.out.println("                    STATUS SESI KASIR TELAH DITUTUP");
        cetakGarisPemisah('=', 74);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Mahasiswa  : " + namaMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("Versi      : " + versiProgram + " - Sesi Shift Kasir Berakhir dengan Aman");
        cetakGarisPemisah('=', 74);
    }

    /**
     * Prosedur 4: tampilkanEtalase
     * Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi.
     */
    static void tampilkanEtalase(String[] kode, String[] nama, String[] kategori, int[] harga, int jumlahMaster) {
        System.out.println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        cetakGarisPemisah('-', 83);
        // String.format() memakai specifier printf-style (%-4s rata kiri, %15s rata kanan) sebagai padanan setw() C++
        System.out.println(String.format("%-4s%-8s%-35s%-21s%15s",
                "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan"));
        cetakGarisPemisah('-', 83);

        for (int i = 0; i < jumlahMaster; i++) {
            System.out.println(String.format("%-4d%-8s%-35s%-21s%15s",
                    (i + 1), kode[i], nama[i], kategori[i], ("Rp " + harga[i])));
        }
        cetakGarisPemisah('-', 83);
        System.out.println();
    }

    /**
     * Prosedur 5: cetakStrukBelanja
     * Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas.
     */
    static void cetakStrukBelanja(String[] nama, int[] harga,
                                  int[] keranjangIndex, int[] keranjangQty, int[] keranjangSubtotal,
                                  int jumlahItem, int totalTagihan, int uangBayar, int uangKembalian, String waktuTransaksi) {
        System.out.println();
        cetakGarisPemisah('-', 74);
        System.out.println("                            WARUNG MAKMUR JAYA");
        System.out.println("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("                   (Seputaran Kampus Teknokrat Indonesia)");
        cetakGarisPemisah('-', 74);
        System.out.println("Waktu Transaksi : " + waktuTransaksi);
        System.out.println("Kasir Bertugas  : " + namaMahasiswa + " (" + npmMahasiswa + ")");
        cetakGarisPemisah('-', 74);
        System.out.println(String.format("%-4s%-35s%14s%6s%15s",
                "No.", "Nama Barang", "Harga Satuan", "Qty", "Subtotal"));
        cetakGarisPemisah('-', 74);

        for (int i = 0; i < jumlahItem; i++) {
            int idx = keranjangIndex[i];
            System.out.println(String.format("%-4s%-35s%14s%6d%15s",
                    ((i + 1) + "."), nama[idx], ("Rp " + harga[idx]), keranjangQty[i], ("Rp " + keranjangSubtotal[i])));
        }
        cetakGarisPemisah('-', 74);
        System.out.println(String.format("%-48s: Rp %d", "Total Belanja Kotor", totalTagihan));
        System.out.println(String.format("%-48s: Rp %d", "TOTAL TAGIHAN BERSIH", totalTagihan));
        cetakGarisPemisah('-', 74);
        System.out.println(String.format("%-48s: Rp %d", "Uang Tunai Diterima", uangBayar));
        System.out.println(String.format("%-48s: Rp %d", "Uang Kembalian", uangKembalian));
        cetakGarisPemisah('=', 74);
        System.out.println("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA");
        System.out.println("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)");
        cetakGarisPemisah('-', 74);
        System.out.println("INFORMASI & KEBIJAKAN TOKO:");
        System.out.println("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).");
        System.out.println("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.");
        cetakGarisPemisah('=', 74);
        System.out.println();
    }

    /**
     * Prosedur 6: cetakLaporanRekapitulasi
     * Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari.
     */
    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, String waktuTutup) {
        cetakGarisPemisah('=', 74);
        System.out.println("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR");
        cetakGarisPemisah('=', 74);
        System.out.println("Waktu Penutupan Shift       : " + waktuTutup);
        System.out.println("Kasir Bertugas              : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        System.out.println("Jumlah Pelanggan Dilayani   : " + totalPelanggan + " Orang");
        System.out.println("Total Omset Penjualan Bersih: Rp " + totalOmset);
        cetakGarisPemisah('=', 74);
    }

    // ========================================================================
    // SUBPROGRAM FUNGSI KALKULASI & UTILITAS ('return value')
    // ========================================================================

    /**
     * Fungsi 1: hitungSubtotal
     * Menghitung subtotal per item belanja (harga satuan x kuantitas).
     */
    static int hitungSubtotal(int harga, int kuantitas) {
        return harga * kuantitas;
    }

    /**
     * Fungsi 2: hitungKembalian
     * Menghitung uang kembalian pelanggan (uang bayar - total tagihan).
     */
    static int hitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    /**
     * Fungsi 3: dapatkanWaktuSistem
     * Menyediakan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
     */
    static String dapatkanWaktuSistem() {
        return "16-11-2026 10:30:00";
    }

    // ========================================================================
    // SUBPROGRAM FUNGSI VALIDASI PREDIKAT ('boolean')
    // ========================================================================
    // Catatan Aturan 13: Tipe logika di C++ adalah 'bool', sedangkan di Java ditulis lengkap 'boolean'.

    /**
     * Fungsi Predikat 1: isPilihanValid
     * Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
     */
    static boolean isPilihanValid(int pilihan, int jumlahMaster) {
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    /**
     * Fungsi Predikat 2: isKuantitasValid
     * Memastikan kuantitas barang bernilai positif (> 0).
     */
    static boolean isKuantitasValid(int kuantitas) {
        return (kuantitas > 0);
    }

    /**
     * Fungsi Predikat 3: isUangKurang
     * Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
     */
    static boolean isUangKurang(int totalTagihan, int uangBayar) {
        return (uangBayar < totalTagihan);
    }

    /**
     * Fungsi Predikat 4: isKonfirmasiValid
     * Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
     */
    static boolean isKonfirmasiValid(int konfirmasi) {
        return (konfirmasi == 1 || konfirmasi == 0);
    }

    // ========================================================================
    // HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
    // ========================================================================

    /**
     * Helper: bacaKonfirmasi
     * Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf/EOF.
     */
    static int bacaKonfirmasi(Scanner input, String prompt, String pesanError) {
        while (true) {
            // System.out.print() sama seperti 'cout <<' tanpa 'endl' (kursor tetap di baris yang sama)
            System.out.print(prompt);
            if (!input.hasNext()) {
                // EOF tercapai (aliran stdin ditutup): keluar rapi dengan 0 agar tidak infinite loop
                System.out.println();
                return 0;
            }
            if (input.hasNextInt()) {
                int konfirmasi = input.nextInt();
                if (isKonfirmasiValid(konfirmasi)) {
                    System.out.println();
                    return konfirmasi;
                }
            } else {
                // Buang token huruf dan sisa baris (padanan cin.clear() + cin.ignore() di C++)
                input.next();
                if (input.hasNextLine()) {
                    input.nextLine();
                }
            }
            System.out.println(pesanError);
        }
    }

    // ========================================================================
    // FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
    // ========================================================================

    /**
     * Fungsi Orkestrasi: layaniTransaksiPelanggan
     * Mengelola seluruh alur belanja 1 pelanggan secara mandiri dan terisolasi,
     * lalu mengembalikan (return) nominal tagihan bersih ke main() untuk diakumulasi.
     */
    static int layaniTransaksiPelanggan(Scanner input, int nomorPelanggan, String[] kode, String[] nama,
                                        String[] kategori, int[] harga, int jumlahMaster) {
        // Buffer keranjang lokal: otomatis segar/bersih tiap sesi pelanggan dimulai
        final int MAX_KERANJANG = 50;
        int[] keranjangIndex    = new int[MAX_KERANJANG];
        int[] keranjangQty      = new int[MAX_KERANJANG];
        int[] keranjangSubtotal = new int[MAX_KERANJANG];
        int jumlahItem = 0;

        String waktuTransaksi = dapatkanWaktuSistem();
        System.out.println(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + nomorPelanggan + " <<<");
        System.out.println("Waktu Sistem : " + waktuTransaksi);
        cetakGarisPemisah('-', 74);

        tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster);

        int tambahBarangLagi = 1;
        while (tambahBarangLagi == 1) {
            int pilihanNomor = 0;
            int kuantitasBeli = 0;

            // 1. Validasi pilihan nomor produk via fungsi predikat isPilihanValid
            while (true) {
                System.out.print("Pilih Nomor Barang (1 - " + jumlahMaster + ") : ");
                if (!input.hasNext()) {
                    return 0;
                }
                if (input.hasNextInt()) {
                    pilihanNomor = input.nextInt();
                    if (isPilihanValid(pilihanNomor, jumlahMaster)) {
                        break;
                    }
                } else {
                    input.next();
                    if (input.hasNextLine()) {
                        input.nextLine();
                    }
                }
                System.out.println(">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " + jumlahMaster + ".");
            }

            // 2. Validasi kuantitas beli via fungsi predikat isKuantitasValid
            while (true) {
                System.out.print("Masukkan Jumlah Kuantitas Beli : ");
                if (!input.hasNext()) {
                    return 0;
                }
                if (input.hasNextInt()) {
                    kuantitasBeli = input.nextInt();
                    if (isKuantitasValid(kuantitasBeli)) {
                        break;
                    }
                } else {
                    input.next();
                    if (input.hasNextLine()) {
                        input.nextLine();
                    }
                }
                System.out.println(">> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!");
            }

            // 3. Hitung subtotal item dan simpan ke keranjang lokal
            int idx = pilihanNomor - 1;
            int subtotalItem = hitungSubtotal(harga[idx], kuantitasBeli);
            if (jumlahItem < MAX_KERANJANG) {
                keranjangIndex[jumlahItem]    = idx;
                keranjangQty[jumlahItem]      = kuantitasBeli;
                keranjangSubtotal[jumlahItem] = subtotalItem;
                jumlahItem++;
            }

            System.out.println(">> Item berhasil ditambahkan: " + kuantitasBeli + " x Rp "
                    + harga[idx] + " = Rp " + subtotalItem);
            System.out.println();

            tambahBarangLagi = bacaKonfirmasi(
                    input,
                    "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
                    ">> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai."
            );
        }

        // Hitung total tagihan bersih pelanggan (baseline dosen belum ada diskon)
        int totalBelanjaKotor = 0;
        for (int i = 0; i < jumlahItem; i++) {
            totalBelanjaKotor += keranjangSubtotal[i];
        }
        int totalTagihanBersih = totalBelanjaKotor;

        System.out.println("Total Belanja Kotor                             : Rp " + totalBelanjaKotor);
        System.out.println("TOTAL TAGIHAN BERSIH                            : Rp " + totalTagihanBersih);
        cetakGarisPemisah('-', 74);

        // Loop validasi uang pembayaran via fungsi predikat isUangKurang
        int uangPembayaran = 0;
        while (true) {
            System.out.print("Masukkan Uang Tunai Pembayaran (Rp) : ");
            if (!input.hasNext()) {
                return 0;
            }
            if (input.hasNextInt()) {
                uangPembayaran = input.nextInt();
                if (!isUangKurang(totalTagihanBersih, uangPembayaran)) {
                    break;
                }
                int selisihKurang = totalTagihanBersih - uangPembayaran;
                System.out.println(">> [PERINGATAN]: Uang pembayaran kurang Rp " + selisihKurang + "! Silakan bayar ulang.");
            } else {
                input.next();
                if (input.hasNextLine()) {
                    input.nextLine();
                }
                System.out.println(">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!");
            }
        }

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);
        cetakStrukBelanja(nama, harga, keranjangIndex, keranjangQty, keranjangSubtotal,
                jumlahItem, totalTagihanBersih, uangPembayaran, uangKembalian, waktuTransaksi);

        return totalTagihanBersih;
    }

    // ========================================================================
    // FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
    // ========================================================================

    public static void main(String[] args) {
        // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
        final int JUMLAH_MASTER = 4;
        String[] kodeBarang     = {"BRG09", "BRG12", "BRG01", "BRG16"};
        String[] namaBarang     = {"Kopi Bubuk Robusta Lampung 250 g", "Mie Instan Goreng Spesial 85 g", "Beras Ramos Pandan Wangi 5 kg", "Pasta Gigi Herbal"};
        String[] kategoriBarang = {"Minuman", "Makanan Cepat Saji", "Sembako", "Perlengkapan Rumah"};
        int[] hargaBarang       = {22500, 3500, 72500, 12500};
        Scanner input = new Scanner(System.in);
        int totalPelanggan = 0, totalOmset = 0, lanjutKasir = 1;

        // 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan
        tampilkanHeaderProgram();
        do {
            totalPelanggan++;
            totalOmset += layaniTransaksiPelanggan(input, totalPelanggan, kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);
            lanjutKasir = bacaKonfirmasi(input, "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
                                         ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.");
        } while (isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);

        // 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
        cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem());
        tampilkanFooterProgram();
        input.close();
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() hanya memegang inisialisasi 4 data master produk, Scanner stdin, dan
     akumulator shift harian (totalPelanggan, totalOmset).
   - tampilkanHeaderProgram() mencetak identitas pengembang, mahasiswa, dan kelas.
   - Loop do-while memanggil layaniTransaksiPelanggan() per pelanggan: menyiapkan
     keranjang lokal baru, mencetak etalase, memvalidasi menu/qty/bayar lewat
     fungsi predikat boolean, mencetak struk, lalu mengembalikan total tagihan.
   - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasi() dan
     tampilkanFooterProgram() mencetak laporan akhir shift dan menutup Scanner.

2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE JAVA VS C++):
   - Wadah Class vs Paradigma Prosedural (Aturan 13.2 & 13.3):
     Java mewajibkan seluruh kode berada di dalam class ('public class Program_Kasir_2a30').
     Namun karena semua subprogram memakai modifier 'static' dan tidak ada instansiasi
     objek ('new ...' untuk entitas bisnis), arsitekturnya tetap prosedural modular.
     Istilah 'variabel' di prosedural nantinya menjadi 'atribut/field' saat masuk OOP,
     sedangkan 'fungsi/prosedur static' menjadi 'method' milik objek.
   - Pustaka java.util.Scanner & Pengamanan Input/EOF (Aturan 21):
     Scanner membungkus InputStream System.in dan mem-parsing token teks menjadi int.
     Berbeda dengan C++ (cin >> + cin.ignore), jika input bukan angka maka hasNextInt()
     bernilai false tanpa melempar InputMismatchException; token salah dibuang dengan
     input.next() + nextLine(), sementara !input.hasNext() mencegah program hang di EOF.
   - Pemformatan Tabel: String.format() & String.repeat():
     Di C++, setw() mengubah state cout secara persisten sehingga wajib di-reset ke left.
     Di Java, String.format("%-35s", teks) bersifat stateless per baris sehingga tidak
     pernah bocor antar tabel maupun antar sesi pelanggan.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menutup Scanner lebih dari satu kali atau menutup System.in di dalam subprogram
     sebelum transaksi selesai (menyebabkan NoSuchElementException pada sesi ke-2).
   - Memanggil input.nextInt() langsung tanpa mengecek input.hasNextInt() / hasNext(),
     sehingga program langsung crash saat user mengetik huruf atau saat stdin EOF.
   - Menulis do-while terlalu panjang di main() sehingga melewati batas Clean Main (<= 35 baris).
   - Lupa menginisialisasi ulang array keranjang di dalam layaniTransaksiPelanggan(),
     yang membuat belanjaan pelanggan ke-1 terbawa ke pelanggan ke-2.
*/
