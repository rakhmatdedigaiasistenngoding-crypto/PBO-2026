/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi Java
 * Bahasa       : Java (OpenJDK 21)
 * Target UI    : JavaFX (Aplikasi Kasir Desktop Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d21:
 * Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
 * kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
 * 1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
 *    biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
 * 2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
 *    'while (lanjutBelanja != 1 && lanjutBelanja != 0)' untuk menolak angka
 *    selain 1 dan 0 secara berulang hingga valid.
 * 3. Mempertahankan validasi kuantitas positif ('while (qtyInput <= 0)') dan
 *    validasi pembayaran kurang ('while (uangBayar < totalTagihanAkhir)').
 * 4. Menjaga keamanan aliran input ('Scanner') terhadap input non-numerik dan EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ORACLE JAVA CONVENTIONS):
 * - Variabel lokal & method/parameter  : camelCase (contoh: lanjutBelanja,
 *   nomorPilihan, totalBelanjaKotor, bacaAngka).
 * - Konstanta ukuran/konfigurasi ('final'): UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER,
 *   MAX_KERANJANG, BATAS_DISKON).
 * - Nama Class                         : PascalCase (atau sesuai nama file tugas).
 * - Kompromi Template Aturan 12 vs 4.3 : Variabel identitas template
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *   sengaja ditulis dalam camelCase meskipun bertipe 'final String', agar
 *   konsisten sebagai slot biodata siap-isi lintas 9 bahasa (Aturan 12) dan
 *   mudah dikenali pemula dibanding UPPER_SNAKE_CASE (Aturan 4.3).
 *
 * CATATAN PARADIGMA & KOMPARASI C++ (ATURAN 2 & 13):
 * - Aturan sintaks Java mewajibkan setiap kode dibungkus dalam sebuah class
 *   ('public class Program_Kasir_1d21'), berbeda dengan C++ yang bisa langsung
 *   menulis fungsi 'int main()' di luar class. Namun, di Versi 1d21 ini kita
 *   BELUM memakai konsep PBO/OOP (belum ada pembuatan objek dari model produk
 *   atau kasir); method 'main' dan 'bacaAngka' dipakai murni secara PROSEDURAL!
 * - Padanan I/O C++ -> Java:
 *   * 'cout << ... << endl' di C++  == 'System.out.println(...)' di Java.
 *   * 'cout << ...' tanpa newline   == 'System.out.print(...)' di Java.
 *   * 'left << setw(n)' (<iomanip>) == 'System.out.printf("%-ns", ...)' di Java.
 *   * 'cin >> var' di C++           == 'Scanner.nextInt()' di Java.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
 *   (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
 */

import java.util.Scanner; // Aturan 21: Pustaka utilitas pembaca aliran input terminal (padanan 'cin' di C++)

public class Program_Kasir_1d21 {

    /**
     * Prosedur pembantu untuk membaca bilangan bulat dari terminal secara aman.
     * Mengembalikan: 1 jika valid, 0 jika input non-numerik, -1 jika EOF tercapai.
     * Catatan C++: Java tidak punya pass-by-reference primitif (int&), jadi kita
     * kirim array 1 elemen 'int[] targetNilai' agar nilainya bisa diubah dari dalam.
     */
    static int bacaAngka(Scanner inputScanner, int[] targetNilai) {
        if (!inputScanner.hasNext()) {
            return -1; // Stream input habis / EOF (padanan cin.eof() di C++)
        }
        if (inputScanner.hasNextInt()) {
            targetNilai[0] = inputScanner.nextInt();
            return 1;
        }
        // Bersihkan token non-numerik dan sisa barisnya agar tidak infinite loop (padanan cin.clear + cin.ignore)
        inputScanner.next();
        if (inputScanner.hasNextLine()) {
            inputScanner.nextLine();
        }
        return 0;
    }

    public static void main(String[] args) {
        // Inisialisasi objek Scanner sekali saja untuk membaca stdin selama program berjalan
        Scanner inputScanner = new Scanner(System.in);
        int[] bufferAngka = new int[1]; // Wadah penampung hasil bacaAngka

        // ====================================================================
        // 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
        // ====================================================================
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 1d21";

        // ====================================================================
        // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
        // ====================================================================
        // Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
        final int JUMLAH_MASTER = 4; // 'final' di Java adalah padanan 'const' di C++

        // Matriks 2D [Kode SKU, Nama Produk, Kategori] untuk 4 barang master acak
        String[][] katalogBarang = {
            {"BRG06", "Kopi Bubuk Mantap", "Minuman"},       // No. 6 (Genap)
            {"BRG17", "Kecap Manis Kental", "Bumbu Dapur"},  // No. 17 (Ganjil)
            {"BRG04", "Telur Ayam Negeri", "Sembako"},       // No. 4 (Genap)
            {"BRG09", "Mie Instan Kari Ayam", "Makanan"}     // No. 9 (Ganjil)
        };

        // Array 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan katalogBarang
        int[] hargaBarang = {
            11000, // Harga BRG06 - Kopi Bubuk Mantap
            11500, // Harga BRG17 - Kecap Manis Kental
            28000, // Harga BRG04 - Telur Ayam Negeri
            3500   // Harga BRG09 - Mie Instan Kari Ayam
        };

        // ====================================================================
        // 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR (" + versiProgram + ")");
        System.out.println("Praktikum Pemrograman Berorientasi Objek 2026/2027");
        System.out.println("----------------------------------------------------------------------");
        System.out.println("PENGEMBANG      : " + namaPengembang);
        System.out.println("KELAS           : " + kelasMahasiswa);
        System.out.println("NPM             : " + npmMahasiswa);
        System.out.println("NAMA MAHASISWA  : " + namaMahasiswa);
        System.out.println("======================================================================");
        System.out.println();

        // ====================================================================
        // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
        // ====================================================================
        System.out.println("DAFTAR PRODUK PILIHAN DI ETALASE:");
        System.out.println("----------------------------------------------------------------------");
        // Aturan 21: System.out.printf memformat lebar kolom rata kiri ('%-ns'), padanan 'left << setw(n)' di C++
        System.out.printf("%-4s%-8s%-24s%-14s%s%n", "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan");
        System.out.println("----------------------------------------------------------------------");

        for (int i = 0; i < JUMLAH_MASTER; i++) {
            System.out.printf("%-4d%-8s%-24s%-14sRp %d%n",
                (i + 1),
                katalogBarang[i][0],
                katalogBarang[i][1],
                katalogBarang[i][2],
                hargaBarang[i]
            );
        }
        System.out.println("----------------------------------------------------------------------");
        System.out.println("[Info]: " + JUMLAH_MASTER + " Produk berhasil dimuat ke etalase secara otomatis.");
        System.out.println();

        // ====================================================================
        // 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
        // ====================================================================
        // Pakai array statis (buffer 10 item untuk template dosen; belum pakai ArrayList/class)
        final int MAX_KERANJANG = 10;
        int[] keranjangPilihan = new int[MAX_KERANJANG];
        int[] keranjangQty     = new int[MAX_KERANJANG];
        int[] subtotalItem     = new int[MAX_KERANJANG];

        int jumlahItemTerpilih = 0;
        int lanjutBelanja = 1; // Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

        System.out.println("--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---");
        while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG) {
            System.out.print("Pilih Nomor Barang di Etalase (1-" + JUMLAH_MASTER + ") : ");
            int statusPilihan = bacaAngka(inputScanner, bufferAngka);
            if (statusPilihan == -1) {
                System.out.println("\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai.");
                inputScanner.close();
                System.exit(1); // Aturan 21: Hentikan JVM dengan exit code 1 saat terjadi error fatal EOF
            } else if (statusPilihan == 0) {
                System.out.println("[Peringatan]: Pilihan nomor barang harus berupa angka!\n");
            } else {
                int nomorPilihan = bufferAngka[0];
                if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_MASTER) {
                    int idx = nomorPilihan - 1;

                    // Validasi kuantitas positif via 'while' loop: tolak 0 atau minus
                    int qtyInput = 0;
                    while (qtyInput <= 0) {
                        System.out.print("Jumlah Beli " + katalogBarang[idx][1] + " : ");
                        int statusQty = bacaAngka(inputScanner, bufferAngka);
                        if (statusQty == -1) {
                            System.out.println("\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas.");
                            inputScanner.close();
                            System.exit(1);
                        } else if (statusQty == 0) {
                            qtyInput = 0;
                            System.out.println("[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!");
                        } else {
                            qtyInput = bufferAngka[0];
                            if (qtyInput <= 0) {
                                System.out.println("[Peringatan]: Kuantitas harus minimal 1!");
                            }
                        }
                    }

                    // Simpan pilihan barang & kuantitas yang valid ke keranjang statis
                    keranjangPilihan[jumlahItemTerpilih] = idx;
                    keranjangQty[jumlahItemTerpilih] = qtyInput;
                    jumlahItemTerpilih++;

                    // Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
                    if (jumlahItemTerpilih < MAX_KERANJANG) {
                        System.out.print("Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ");
                        int statusLanjut = bacaAngka(inputScanner, bufferAngka);
                        if (statusLanjut == -1) {
                            System.out.println("\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu.");
                            inputScanner.close();
                            System.exit(1);
                        } else if (statusLanjut == 0) {
                            lanjutBelanja = -1; // Paksa masuk Menu Guarding agar user input ulang
                        } else {
                            lanjutBelanja = bufferAngka[0];
                        }

                        // Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
                        while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                            System.out.print("[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ");
                            int statusGuard = bacaAngka(inputScanner, bufferAngka);
                            if (statusGuard == -1) {
                                System.out.println("\n[Peringatan]: Input berakhir (EOF) pada validasi menu.");
                                inputScanner.close();
                                System.exit(1);
                            } else if (statusGuard == 0) {
                                lanjutBelanja = -1;
                            } else {
                                lanjutBelanja = bufferAngka[0];
                            }
                        }
                        System.out.println();
                    } else {
                        System.out.println("[Info]: Batas maksimum buffer keranjang (" + MAX_KERANJANG + " item) telah tercapai!");
                        lanjutBelanja = 0;
                        System.out.println();
                    }
                } else {
                    System.out.println("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n");
                }
            }
        }

        System.out.println("[Info]: Pengisian keranjang belanja selesai. Total " + jumlahItemTerpilih + " jenis barang dipilih.");
        System.out.println();

        // ====================================================================
        // 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
        // ====================================================================
        final int BATAS_DISKON = 100000;
        final int PERSEN_DISKON = 5;

        int totalBelanjaKotor = 0;
        for (int j = 0; j < jumlahItemTerpilih; j++) {
            int idx = keranjangPilihan[j];
            subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
            totalBelanjaKotor += subtotalItem[j];
        }

        int diskonBelanja = 0;
        if (totalBelanjaKotor >= BATAS_DISKON) {
            // Pakai aritmetika integer agar presisi tanpa galat pembulatan float
            diskonBelanja = (totalBelanjaKotor * PERSEN_DISKON) / 100;
        }
        int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        // ====================================================================
        // 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("Total Tagihan Kotor   : Rp " + totalBelanjaKotor);
        System.out.println("Potongan Diskon (5%)  : Rp " + diskonBelanja);
        System.out.println("Total Tagihan Akhir   : Rp " + totalTagihanAkhir);
        System.out.println("======================================================================");

        int uangBayar = -1;
        System.out.print("Masukkan Uang Tunai   : Rp ");
        int statusBayar = bacaAngka(inputScanner, bufferAngka);
        while (statusBayar != 1) {
            if (statusBayar == -1) {
                System.out.println("\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran.");
                inputScanner.close();
                System.exit(1);
            }
            System.out.print("[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp ");
            statusBayar = bacaAngka(inputScanner, bufferAngka);
        }
        uangBayar = bufferAngka[0];

        // Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
        while (uangBayar < totalTagihanAkhir) {
            int uangKurang = totalTagihanAkhir - uangBayar;
            System.out.println("[Peringatan]: Uang pembayaran kurang Rp " + uangKurang + "! Total tagihan: Rp " + totalTagihanAkhir);
            System.out.print("Silakan masukkan nominal uang yang mencukupi: Rp ");
            int statusLunas = bacaAngka(inputScanner, bufferAngka);
            if (statusLunas == -1) {
                System.out.println("\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran.");
                inputScanner.close();
                System.exit(1);
            } else if (statusLunas == 0) {
                uangBayar = 0; // Reset ke 0 agar loop kurang bayar meminta nominal valid
                System.out.println("[Peringatan]: Nominal harus berupa angka bulat!");
            } else {
                uangBayar = bufferAngka[0];
            }
        }

        int uangKembalian = uangBayar - totalTagihanAkhir;
        System.out.println();

        // ====================================================================
        // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("                     STRUK PEMBELIAN KONSUMEN");
        System.out.println("                       WARUNG MAKMUR JAYA");
        System.out.println("                    Kasir : " + namaPengembang);
        System.out.println("======================================================================");
        System.out.printf("%-4s%-24s%-16s%-6s%s%n", "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal");
        System.out.println("----------------------------------------------------------------------");

        for (int j = 0; j < jumlahItemTerpilih; j++) {
            int idx = keranjangPilihan[j];
            System.out.printf("%-4d%-24sRp %-13d%-6dRp %d%n",
                (j + 1),
                katalogBarang[idx][1],
                hargaBarang[idx],
                keranjangQty[j],
                subtotalItem[j]
            );
        }

        System.out.println("----------------------------------------------------------------------");
        System.out.printf("%-28s: Rp %d%n", "Total Belanja Kotor", totalBelanjaKotor);
        System.out.printf("%-28s: Rp %d%n", "Diskon Belanja (5%)", diskonBelanja);
        System.out.printf("%-28s: Rp %d%n", "Total Tagihan Akhir", totalTagihanAkhir);
        System.out.println("----------------------------------------------------------------------");
        System.out.printf("%-28s: Rp %d%n", "Uang Tunai Diserahkan", uangBayar);
        System.out.printf("%-28s: Rp %d%n", "Uang Kembalian", uangKembalian);
        System.out.println("======================================================================");
        System.out.println();

        // ====================================================================
        // 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("PROGRAM TRANSAKSI SELESAI (" + versiProgram + ")");
        System.out.println("Data transaksi ini divalidasi dan dioperasikan oleh:");
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas " + kelasMahasiswa);
        System.out.println("======================================================================");

        inputScanner.close(); // Tutup resource Scanner dengan rapi sebelum program berakhir
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Identitas & 4 Data Master] -> [Cetak Header Identitas]
 *    -> [Cetak Etalase via 'for']
 *    -> [Loop Keranjang: while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)]
 *         |-> [Input Nomor Barang (1-4) + Guard Input Non-Numerik/EOF]
 *         |-> [Validasi Kuantitas: while (qtyInput <= 0)]
 *         |-> [Simpan Item ke Array Keranjang Statis]
 *         |-> [Fast-Key 1/0 + Menu Guarding: while (lanjutBelanja != 1 && lanjutBelanja != 0)]
 *    -> [Akumulasi Total Kotor & Diskon 5% (>= Rp 100.000)]
 *    -> [Validasi Kurang Bayar: while (uangBayar < totalTagihanAkhir)]
 *    -> [Cetak Struk Belanja via 'for'] -> [Cetak Footer Identitas] -> [Selesai]
 *
 * 2. CATATAN TEKNIS & KOMPARASI DENGAN C++ PADA VERSI 1d21:
 *    - Pass-by-Reference vs Reference Array: Di C++, 'bacaAngka(int& targetNilai)'
 *      bisa langsung mengubah variabel pemanggil. Di Java, semua parameter
 *      primitif dikirim secara pass-by-value (salinan nilai), sehingga kita
 *      memakai 'int[] targetNilai' (array 1 elemen di heap) agar nilai hasil
 *      bacaan dapat dituliskan kembali ke pemanggil tanpa membuat class wrapper.
 *    - String Concatenation & Format: Operator '+' di Java langsung merangkai
 *      teks dan angka secara aman, sedangkan 'System.out.printf' tidak bersifat
 *      sticky seperti 'cout << left' di C++ (format berlaku lokal per pemanggilan).
 *    - Wajib Bungkus Class: Walaupun ada 'public class Program_Kasir_1d21', seluruh
 *      method masih bertipe 'static' dan berparadigma prosedural (bukan PBO).
 *
 * 3. DEEP-DIVE PUSTAKA & FITUR BARU YANG DIGUNAKAN (ATURAN 21):
 *    - java.util.Scanner : Pustaka parser teks berbasis token (memecah input
 *      berdasarkan spasi/newline). 'hasNextInt()' mengintip token berikutnya tanpa
 *      melempar InputMismatchException, jauh lebih aman daripada langsung memanggil
 *      'nextInt()'. Setelah 'next()' membuang token salah, 'nextLine()' membuang
 *      sisa karakter pada baris yang sama (identik dengan 'cin.ignore' di C++).
 *    - System.out.printf & '%n' : '%n' menghasilkan karakter pemisah baris sesuai
 *      OS (CRLF di Windows, LF di Linux/macOS), sehingga konsisten dengan 'println()'.
 *    - System.exit(1) : Memberitahu sistem operasi (dan test harness) bahwa
 *      eksekusi JVM berhenti tidak normal (kode keluar 1) akibat EOF mendadak.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Jebakan Logika De Morgan pada Menu Guarding: Menulis
 *      'while (lanjutBelanja != 1 || lanjutBelanja != 0)' (memakai OR '||' bukan
 *      AND '&&'). Kondisi itu selalu bernilai true sehingga program macet!
 *    - Lupa membuang token invalid di Scanner: Jika 'hasNextInt()' bernilai false
 *      lalu tidak memanggil 'next()', token huruf yang sama akan dibaca ulang
 *      terus-menerus di iterasi 'while' berikutnya (infinite loop).
 *    - Menyamakan nama class dengan nama file: Di Java, 'public class' wajib
 *      sama persis huruf besar-kecilnya dengan nama file ('Program_Kasir_1d21.java').
 * ============================================================================
 */
