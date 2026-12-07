/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi Java
 * Bahasa       : Java (OpenJDK 21 - Komparasi Baseline C++)
 * Target UI    : JavaFX (Aplikasi Desktop POS & Backend Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a11:
 * Melanjutkan Versi 2a10 (prosedur 'void' dekoratif tanpa parameter), pada
 * Versi 2a11 kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
 * 1. Prosedur Dinamis 'cetakGarisPemisah(char karakter, int panjang)':
 *    Tidak lagi kaku 65 karakter; pemanggil bisa menentukan simbol dan panjang
 *    garis sesuai kebutuhan tabel (ditambah method overloading untuk default).
 * 2. Prosedur Berparameter Data 'tampilkanEtalase(...)':
 *    Blok perulangan pencetakan daftar produk dipindahkan keluar dari 'main()'
 *    ke prosedur terisolasi yang menerima 4 array paralel secara langsung.
 * 3. Prosedur Header & Footer Berparameter Identitas:
 *    'tampilkanHeaderProgram(...)' dan 'tampilkanFooterProgram(...)' menerima
 *    data identitas pengembang, versi, serta watermark biodata mahasiswa.
 * 4. Arsitektur Multi-Session POS & Clean Main:
 *    Method 'main()' kini lebih ramping karena logika tampilan etalase sudah
 *    didelegasikan ke prosedur berparameter. Pencetakan nota struk sengaja
 *    masih diletakkan di 'main()' sebagai baseline pembanding bagi mahasiswa.
 *
 * Naming Conventions (Oracle Java Code Conventions - Aturan 4.3):
 * - Nama Class           : 'PascalCase', harus sama persis dengan nama file,
 *                          contoh: Program_Kasir_2a11.
 * - Nama Method/Prosedur : 'camelCase' diawali kata kerja (verb),
 *                          contoh: cetakGarisPemisah(), tampilkanEtalase().
 * - Variabel Lokal       : 'camelCase' deskriptif, contoh: totalTagihanAkhir.
 * - Konstanta Tetap      : 'UPPER_SNAKE_CASE' dengan keyword 'final',
 *                          contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * *Catatan Kompromi Aturan 12: 5 variabel identitas template (namaPengembang,
 *  namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) memakai
 *  'camelCase' agar seragam di seluruh 9 bahasa pemrograman.*
 *
 * JEMBATAN PEMAHAMAN JAVA vs C++ (ATURAN 13):
 * 1. Struktur Pembungkus Class vs Prosedural Murni:
 *    Di C++, fungsi 'main()' dan prosedur bisa ditulis bebas di luar class.
 *    Di Java, aturan sintaks mewajibkan semua kode dibungkus di dalam
 *    'public class Program_Kasir_2a11 { ... }'. Meski memakai keyword 'class',
 *    kita BELUM menerapkan PBO murni! Semua subprogram masih memakai 'static'
 *    agar bekerja layaknya prosedur/fungsi prosedural biasa di C++.
 * 2. Padanan Perintah I/O & Array:
 *    - 'System.out.println()' / 'printf()' di Java = 'cout <<' + '<iomanip>' C++.
 *    - 'Scanner' di Java = 'cin >>' di C++.
 *    - Array Java ('String[]', 'int[]') adalah objek cerdas yang menyimpan
 *      panjangnya sendiri via '.length', sehingga kita TIDAK perlu mengirim
 *      parameter 'jumlahMaster' terpisah seperti di C++ (array-to-pointer decay).
 * 3. Default Parameter vs Method Overloading:
 *    C++ mendukung nilai default langsung di parameter prosedur, sedangkan Java
 *    menggunakan teknik Method Overloading (dua method bernama sama dengan
 *    daftar parameter berbeda).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh program dosen ini murni berupa baseline kasir netral:
 * - Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
 *   BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
 *   BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
 * - Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
 *   dan dilengkapi sendiri oleh mahasiswa.
 *
 * TUGAS MAHASISWA (RINGKASAN):
 * 1. Perluas master etalase menjadi tepat 10 barang acak dari 20 produk master.
 * 2. Lengkapi 2 atribut yang hilang (stok bertipe int & satuan bertipe String
 *    dengan akhiran NPM masing-masing).
 * 3. Perbarui prosedur etalase menjadi 7 kolom, pindahkan pencetakan struk ke
 *    prosedur berparameter mandiri, serta lengkapi prosedur audit stok kritis
 *    dan reset keranjang sesuai modul soal Versi 2a11.
 * 4. Terapkan skema diskon NPM (5% ganjil / 10% genap jika total >= Rp 100.000).
 * 5. Isi variabel identitas template pada Header & Footer terminal.
 * ============================================================================
 */

import java.util.Scanner; // Aturan 21: Pustaka pembaca input terminal (padanan 'cin' di C++)

public class Program_Kasir_2a11 {

    // ========================================================================
    // DEKLARASI PROSEDUR BERPARAMETER DOSEN (STATIC VOID = PROSEDUR)
    // ========================================================================

    /**
     * Prosedur 1a: cetakGarisPemisah (Versi Penuh)
     * Mencetak garis pembatas dengan simbol dan panjang kustom.
     * Catatan Java: 'String.repeat()' (hadir sejak Java 11) jauh lebih ringkas,
     * namun loop 'for' juga tetap valid dan sejalan dengan logika C++.
     */
    public static void cetakGarisPemisah(char karakter, int panjang) {
        StringBuilder garis = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            garis.append(karakter);
        }
        System.out.println(garis.toString());
    }

    /**
     * Prosedur 1b: cetakGarisPemisah (Method Overloading - Default)
     * Pengganti default parameter C++ ('=' dan 65) karena Java tidak memiliki
     * fitur default parameter pada deklarasi method.
     */
    public static void cetakGarisPemisah() {
        cetakGarisPemisah('=', 65);
    }

    /**
     * Prosedur 2: tampilkanHeaderProgram
     * Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
     * Di Java, tipe 'String' bersifat immutable (tidak bisa diubah isinya),
     * sehingga aman dilewatkan langsung tanpa butuh modifier 'const &' ala C++.
     */
    public static void tampilkanHeaderProgram(String namaPengembang,
                                              String namaMahasiswa,
                                              String npmMahasiswa,
                                              String kelasMahasiswa,
                                              String versiProgram) {
        cetakGarisPemisah('=', 75);
        System.out.println("             SISTEM KASIR WARUNG MAKMUR JAYA (" + versiProgram + ")");
        System.out.println("     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)");
        cetakGarisPemisah('=', 75);
        // Watermark Identitas Template (Aturan 12)
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Versi      : " + versiProgram);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Mahasiswa  : " + namaMahasiswa);
        System.out.println("Status     : Baseline Master V2a11 (Prosedural Menuju PBO)");
        cetakGarisPemisah('-', 75);
        System.out.println();
    }

    /**
     * Prosedur 3: tampilkanEtalase
     * Mencetak daftar inventaris produk 5 kolom dengan menerima array paralel.
     * Bandingkan dengan C++: di Java kita langsung membaca 'kode.length' tanpa
     * perlu parameter 'int jumlahMaster' tambahan.
     */
    public static void tampilkanEtalase(String[] kode,
                                        String[] nama,
                                        String[] kategori,
                                        int[] harga) {
        System.out.println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        // Aturan 21: 'printf' memakai format '%-Ns' (rata kiri) & '%Ns' (rata kanan),
        // sepadan dengan 'left << setw(N)' dan 'right << setw(N)' di <iomanip> C++.
        System.out.printf("%-4s%-10s%-26s%-16s%15s%n",
                "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan");
        cetakGarisPemisah('-', 75);

        for (int i = 0; i < kode.length; i++) {
            System.out.printf("%-4d%-10s%-26s%-16s%8s%-7d%n",
                    (i + 1), kode[i], nama[i], kategori[i], "Rp ", harga[i]);
        }

        cetakGarisPemisah('-', 75);
    }

    /**
     * Prosedur 4: tampilkanFooterProgram
     * Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
     */
    public static void tampilkanFooterProgram(String namaPengembang,
                                              String namaMahasiswa,
                                              String npmMahasiswa,
                                              String kelasMahasiswa,
                                              String versiProgram) {
        System.out.println();
        cetakGarisPemisah('=', 75);
        System.out.println("                  TERIMA KASIH ATAS KUNJUNGAN ANDA");
        System.out.println("             Barang yang sudah dibeli tidak dapat ditukar");
        System.out.println("            kecuali ada perjanjian retur maksimal 1x24 jam");
        System.out.println("                dengan menyertakan struk transaksi sah.");
        cetakGarisPemisah('=', 75);
        System.out.println("Pengembang   : " + namaPengembang + " (" + versiProgram + ")");
        System.out.println("Mahasiswa    : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        System.out.println("Kelas        : " + kelasMahasiswa);
        System.out.println("Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan");
        cetakGarisPemisah('=', 75);
    }

    /**
     * Fungsi Utilitas Input: bacaAngkaOrExit
     * Padanan 'bacaAngka(int& target)' di C++. Karena Java melempar parameter
     * primitif secara pass-by-value (tidak ada 'int&'), fungsi ini mengembalikan
     * nilai int secara langsung, dan memanggil System.exit(1) jika stream EOF.
     */
    public static int bacaAngkaOrExit(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            if (!scanner.hasNext()) {
                scanner.close();
                System.exit(1);
            }
            // Buang token salah beserta sisa barisnya (padanan cin.clear + cin.ignore)
            scanner.next();
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            System.out.print("[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ");
        }
        return scanner.nextInt();
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
    // ========================================================================
    public static void main(String[] args) {
        // Inisialisasi objek Scanner untuk membaca input dari keyboard (System.in)
        Scanner scanner = new Scanner(System.in);

        // ====================================================================
        // 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
        // ====================================================================
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 2a11";

        // Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
        // 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
        // 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
        // 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
        // 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
        // *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
        final int JUMLAH_MASTER = 4;

        String[] kodeBarang     = {"BRG08", "BRG01", "BRG18", "BRG15"};
        String[] namaBarang     = {
            "Susu Kental Manis",
            "Beras Ramos 5kg",
            "Garam Dapur Beryodium",
            "Pewangi Pakaian Segar"
        };
        String[] kategoriBarang = {"Minuman", "Sembako", "Bumbu Dapur", "Perlengkapan"};
        int[] hargaBarang       = {12500, 75000, 4000, 16000};

        // Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
        String namaKasir      = namaPengembang;
        String waktuTransaksi = "2026-11-09 10:30:00";

        // Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
        int totalPelangganShift = 0;
        int totalOmsetShift     = 0;

        // Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
        tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        // ====================================================================
        // 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
        // ====================================================================
        int lanjutSesi = 0;

        do {
            // Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
            final int MAX_KERANJANG = 10;
            int[] keranjangIndexBarang = new int[MAX_KERANJANG];
            int[] keranjangQty         = new int[MAX_KERANJANG];
            int[] keranjangSubtotal    = new int[MAX_KERANJANG];
            int jumlahItemKeranjang    = 0;

            System.out.println(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + (totalPelangganShift + 1) + " <<<");
            System.out.println("Waktu Sistem : " + waktuTransaksi);
            cetakGarisPemisah('-', 75);

            // Panggil Prosedur Berparameter: kirim array paralel ke tampilkanEtalase()
            tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang);

            // Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
            int lanjutBelanja = 1;
            while (lanjutBelanja == 1) {
                if (jumlahItemKeranjang >= MAX_KERANJANG) {
                    System.out.println("[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal "
                            + MAX_KERANJANG + " item)!");
                    break;
                }

                System.out.print("\nPilih Nomor Barang (1 - " + JUMLAH_MASTER + ") : ");
                int nomorPilihan = bacaAngkaOrExit(scanner);

                // Menu Guarding: tolak pilihan di luar 1..JUMLAH_MASTER
                while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                    System.out.print("[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai "
                            + JUMLAH_MASTER + " : ");
                    nomorPilihan = bacaAngkaOrExit(scanner);
                }

                int indexDipilih = nomorPilihan - 1;
                System.out.print("Masukkan Jumlah Kuantitas Beli : ");
                int qtyBeli = bacaAngkaOrExit(scanner);

                // Validasi Kuantitas Positif (>= 1)
                while (qtyBeli <= 0) {
                    System.out.print("[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ");
                    qtyBeli = bacaAngkaOrExit(scanner);
                }

                // Simpan entri ke array keranjang
                int subtotalItem = hargaBarang[indexDipilih] * qtyBeli;
                keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
                keranjangQty[jumlahItemKeranjang]         = qtyBeli;
                keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
                jumlahItemKeranjang++;

                System.out.println("-> Berhasil ditambahkan: " + namaBarang[indexDipilih]
                        + " (" + qtyBeli + " unit) = Rp " + subtotalItem);

                // Konfirmasi tambah item lagi
                System.out.print("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ");
                lanjutBelanja = bacaAngkaOrExit(scanner);

                while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                    System.out.print("[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ");
                    lanjutBelanja = bacaAngkaOrExit(scanner);
                }
            }

            // Kalkulasi Total Belanja & Ringkasan Pembayaran
            int totalBelanjaKotor = 0;
            for (int i = 0; i < jumlahItemKeranjang; i++) {
                totalBelanjaKotor += keranjangSubtotal[i];
            }

            // Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
            int diskonBelanja     = 0;
            int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

            System.out.println();
            cetakGarisPemisah('=', 75);
            System.out.println("RINGKASAN PEMBAYARAN KONSUMEN");
            cetakGarisPemisah('-', 75);
            System.out.printf("%-28s: Rp %d%n", "Total Belanja Kotor", totalBelanjaKotor);
            System.out.printf("%-28s: Rp %d%n", "Diskon Belanja", diskonBelanja);
            System.out.printf("%-28s: Rp %d%n", "Total Tagihan Akhir", totalTagihanAkhir);
            cetakGarisPemisah('-', 75);

            // Pembayaran Tunai & Validasi Underpayment
            System.out.print("Masukkan Uang Pembayaran Tunai : Rp ");
            int uangBayar = bacaAngkaOrExit(scanner);

            while (uangBayar < totalTagihanAkhir) {
                int selisihKurang = totalTagihanAkhir - uangBayar;
                System.out.println("[Peringatan]: Uang pembayaran kurang sebesar Rp " + selisihKurang + "!");
                System.out.print("Masukkan kembali uang tunai yang mencukupi : Rp ");
                uangBayar = bacaAngkaOrExit(scanner);
            }

            int uangKembalian = uangBayar - totalTagihanAkhir;
            System.out.println("Uang Kembalian Konsumen          : Rp " + uangKembalian);
            System.out.println();

            // Cetak Nota Struk Belanja (baseline masih di main sebagai pembanding)
            cetakGarisPemisah('=', 75);
            System.out.println("                           WARUNG MAKMUR JAYA");
            System.out.println("                      NOTA RESMI PENJUALAN RITEL");
            System.out.println("Waktu Transaksi : " + waktuTransaksi);
            System.out.println("Kasir Bertugas  : " + namaKasir);
            cetakGarisPemisah('-', 75);
            System.out.printf("%-4s%-26s%-8s%14s%18s%n",
                    "No", "Nama Barang", "Qty", "Harga", "Subtotal");
            cetakGarisPemisah('-', 75);

            for (int i = 0; i < jumlahItemKeranjang; i++) {
                int idx = keranjangIndexBarang[i];
                System.out.printf("%-4d%-26s%-8d%7s%-7d%7s%-11d%n",
                        (i + 1),
                        namaBarang[idx],
                        keranjangQty[i],
                        "Rp ",
                        hargaBarang[idx],
                        "Rp ",
                        keranjangSubtotal[i]);
            }
            cetakGarisPemisah('-', 75);
            System.out.printf("%-38s: Rp %d%n", "Total Tagihan Akhir", totalTagihanAkhir);
            System.out.printf("%-38s: Rp %d%n", "Uang Pembayaran Tunai", uangBayar);
            System.out.printf("%-38s: Rp %d%n", "Uang Kembalian", uangKembalian);
            cetakGarisPemisah('=', 75);
            System.out.println();

            // Akumulasi Statistik Shift Kasir
            totalPelangganShift++;
            totalOmsetShift += totalTagihanAkhir;

            // Konfirmasi Pelanggan Berikutnya
            System.out.print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ");
            lanjutSesi = bacaAngkaOrExit(scanner);

            while (lanjutSesi != 1 && lanjutSesi != 0) {
                System.out.print("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ");
                lanjutSesi = bacaAngkaOrExit(scanner);
            }
            System.out.println();

        } while (lanjutSesi == 1);

        // ====================================================================
        // 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
        // ====================================================================
        cetakGarisPemisah('=', 75);
        System.out.println("                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
        System.out.println("                            WARUNG MAKMUR JAYA");
        System.out.println("                       Penanggung Jawab : " + namaKasir);
        System.out.println("                       Waktu Penutupan  : " + waktuTransaksi);
        cetakGarisPemisah('=', 75);
        System.out.printf("%-28s: %d Transaksi%n", "Jumlah Pelanggan Dilayani", totalPelangganShift);
        System.out.printf("%-28s: Rp %d%n", "Total Omset Penjualan", totalOmsetShift);
        System.out.printf("%-28s: %s%n", "Status Operasional Kasir", "SHIFT SELESAI (KASIR RESMI DITUTUP)");
        cetakGarisPemisah('=', 75);

        // Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        scanner.close();
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *      -> [Inisialisasi Scanner, Identitas Aturan 12, & 4 Data Master Paralel]
 *      -> [Panggil tampilkanHeaderProgram(...)]
 *      -> [do { Reset Buffer Keranjang -> Panggil tampilkanEtalase(...)
 *               -> Loop Input Item & Menu Guarding -> Kalkulasi Total
 *               -> Validasi Pembayaran Tunai -> Cetak Nota Struk
 *               -> Akumulasi Shift -> Cek lanjutSesi == 1 }]
 *      -> [Cetak Laporan Rekapitulasi Shift Harian]
 *      -> [Panggil tampilkanFooterProgram(...) -> Tutup Scanner]
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & MEKANISME MEMORI JAVA vs C++ (ATURAN 21 & 13):
 *    - java.util.Scanner :
 *      Berbeda dengan 'cin' C++ yang langsung tersedia via <iostream>, Java
 *      membungkus pembacaan aliran byte 'System.in' ke dalam objek Scanner.
 *      Metode 'hasNextInt()' melakukan lookahead token bertipe bilangan bulat
 *      tanpa membuang aliran input bila tipe salah, mirip '!(cin >> target)'.
 *    - System.out.printf() & Format Specifier :
 *      Di C++ kita harus mereset state stream 'cout << left << setfill(' ')'
 *      agar format tidak bocor ke baris lain. Di Java, 'printf("%-26s", ...)'
 *      hanya berlaku per pemanggilan fungsi sehingga aman dari kebocoran format!
 *      Penanda '%n' menghasilkan newline lintas platform secara konsisten.
 *    - Array Object di JVM vs Array Decay di C++ :
 *      Di Java, 'String[] kode' dan 'int[] harga' adalah objek di Heap yang
 *      menyimpan properti '.length'. Prosedur 'tampilkanEtalase()' cukup
 *      menerima 4 array tanpa butuh parameter kelima 'jumlahMaster'.
 *    - Pass-by-Value pada Tipe Primitif :
 *      Java tidak memiliki referensi '&' ala C++ ('int& target'). Oleh karena
 *      itu 'bacaAngkaOrExit()' mengembalikan 'int' hasil bacaan secara langsung
 *      dan memanggil 'System.exit(1)' jika stream mencapai End-Of-File (EOF).
 *
 * 3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
 *    - Saat ini 4 atribut produk masih terpisah menjadi 4 array paralel
 *      (kodeBarang[], namaBarang[], kategoriBarang[], hargaBarang[]) dan
 *      prosedur 'tampilkanEtalase()' harus menerima keempat argumen tersebut.
 *    - Pada seri 3a nanti, data dan perilaku tersebut akan disatukan menjadi
 *      objek utuh, sehingga daftar argumen panjang tidak lagi diperlukan.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Nama file harus sama persis dengan nama 'public class'
 *      ('Program_Kasir_2a11.java' wajib berisi 'public class Program_Kasir_2a11').
 *    - Lupa keyword 'static' pada prosedur pembantu: method non-static tidak
 *      dapat dipanggil langsung dari dalam 'public static void main()'.
 *    - Memanggil 'scanner.nextLine()' setelah 'scanner.nextInt()' tanpa
 *      membersihkan sisa newline atau tanpa 'hasNextInt()' dapat membuat input
 *      terlewati atau memicu 'InputMismatchException'.
 *    - Lupa mereset 'jumlahItemKeranjang = 0' pada setiap awal iterasi
 *      'do-while', menyebabkan item pelanggan ke-1 ikut terbawa ke pelanggan ke-2.
 * ============================================================================
 */
