/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi Java
 * Bahasa       : Java (OpenJDK 21)
 * Target UI    : JavaFX (Desktop Enterprise / Point of Sales)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
 * terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
 * EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
 * 1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
 *    kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
 * 2. Validasi kuantitas pembelian ('while (qtyInput <= 0)') agar kasir tidak
 *    lolos menginput angka nol atau negatif.
 * 3. Validasi pembayaran tunai bertingkat ('while (uangBayar < totalTagihanAkhir)')
 *    untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
 * 4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
 * 5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.
 *
 * PEDAGOGICAL DESIGN: MENGAPA BERALIH KE 'while' LOOP?
 * - 'for' loop cocok ketika jumlah putaran PASTI sejak awal (misal mencetak 4
 *   barang di etalase).
 * - 'while' loop wajib dipakai saat jumlah putaran TIDAK BISA DITEBAK di awal,
 *   seperti berapa kali pelanggan merogoh dompet untuk menambah uang yang kurang
 *   atau berapa jenis barang yang ingin dibeli sebelum menekan 'T'.
 *
 * NAMING CONVENTIONS (ORACLE JAVA CODE CONVENTIONS) & KOMPROMI ATURAN 12:
 * - Menurut Oracle Java Code Conventions:
 *   1) Nama Class memakai 'PascalCase' (seperti 'Program_Kasir_1d20' mengikuti
 *      aturan penamaan berkas proyek).
 *   2) Variabel lokal dan method memakai 'camelCase' (contoh: 'jumlahItemTerpilih',
 *      'totalBelanjaKotor', 'uangBayar') agar konsisten dan mudah dibaca.
 *   3) Konstanta memakai 'UPPER_SNAKE_CASE' dengan modifier 'final' (contoh:
 *      'JUMLAH_BARANG', 'MAX_KERANJANG').
 * - Catatan Kompromi Aturan 12 vs 4.3: Variabel identitas template
 *   ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') dideklarasikan memakai 'final String' dengan gaya 'camelCase'
 *   mengikuti kontrak nama template Aturan 12 agar seragam lintas 9 bahasa dan
 *   langsung dikenali mahasiswa saat mengisi watermark identitas.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Di C++, kita bisa langsung menulis fungsi 'main()' secara bebas tanpa
 *   pembungkus class. Di Java, struktur bahasa MEWAJIBKAN seluruh kode berada
 *   di dalam 'public class Program_Kasir_1d20' (harus sama dengan nama file).
 *   Walaupun ada kata kunci 'class', paradigma versi 1d20 ini MASIH PROSEDURAL
 *   murni di dalam 'main()' (belum membuat objek/instansiasi OOP).
 * - Output terminal 'System.out.println(...)' dan 'System.out.print(...)' adalah
 *   padanan langsung dari 'cout << ... << endl' dan 'cout << ...' di C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
 * - Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
 *   BRG01, BRG14) dalam urutan non-sekuensial.
 * - Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya secara mandiri pada tugas praktikum.
 * ============================================================================
 */

import java.util.Scanner; // Pustaka standar Java untuk membaca input stream terminal (padanan 'cin' di C++)

public class Program_Kasir_1d20 {
    public static void main(String[] args) {
        // Membuat objek Scanner untuk membaca masukan dari keyboard/stdin (padanan 'std::cin' di C++)
        Scanner scanner = new Scanner(System.in);

        // ====================================================================
        // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
        // ====================================================================
        // 'final' di Java setara dengan 'const' di C++: nilai tidak dapat diubah setelah diinisialisasi.
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 1d20";

        // ====================================================================
        // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
        // ====================================================================
        // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
        // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
        final int JUMLAH_BARANG = 4;

        // Matriks Array 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
        // Pada Java, tipe array String[][] bersifat fixed-size mirip array C++ 'string[4][3]'.
        String[][] katalogBarang = {
            {"BRG03", "Minyak Goreng Sawit", "Sembako"},
            {"BRG08", "Susu Kental Manis", "Minuman"},
            {"BRG01", "Beras Ramos", "Sembako"},
            {"BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga"}
        };

        // Array 1D paralel untuk harga satuan barang (dalam Rupiah)
        int[] hargaBarang = {
            35000, // Harga BRG03 - Minyak Goreng Sawit
            12500, // Harga BRG08 - Susu Kental Manis
            75000, // Harga BRG01 - Beras Ramos
            19500  // Harga BRG14 - Deterjen Bubuk Bersih
        };

        // ====================================================================
        // 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
        // ====================================================================
        // System.out.println() mencetak teks + baris baru (padanan 'cout << ... << endl' di C++)
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        System.out.println("Praktikum Pemrograman Berorientasi Objek 2026/2027");
        System.out.println("----------------------------------------------------------------------");
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Nama       : " + namaMahasiswa);
        System.out.println("======================================================================");
        System.out.println();

        // ====================================================================
        // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
        // ====================================================================
        // 'for' tetap ideal di sini karena jumlah master etalase sudah pasti = 4.
        System.out.println("DAFTAR PRODUK PILIHAN DI ETALASE:");
        System.out.println("----------------------------------------------------------------------");
        // String.format("%-4s", ...) meratakan teks ke kiri (padanan 'left << setw(4)' di C++ <iomanip>)
        System.out.println(String.format("%-4s%-8s%-25s%-15s%s",
                "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan"));
        System.out.println("----------------------------------------------------------------------");

        for (int i = 0; i < JUMLAH_BARANG; i++) {
            System.out.println(String.format("%-4d%-8s%-25s%-15sRp %d",
                    (i + 1),
                    katalogBarang[i][0],
                    katalogBarang[i][1],
                    katalogBarang[i][2],
                    hargaBarang[i]));
        }
        System.out.println("----------------------------------------------------------------------");
        System.out.println("[Info]: " + JUMLAH_BARANG + " Produk berhasil dimuat ke etalase secara otomatis.");
        System.out.println();

        // ====================================================================
        // 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
        // ====================================================================
        // Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
        // kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
        final int MAX_KERANJANG = 10;
        int[] keranjangPilihan = new int[MAX_KERANJANG]; // Menyimpan indeks barang (0..JUMLAH_BARANG-1)
        int[] keranjangQty     = new int[MAX_KERANJANG]; // Menyimpan kuantitas beli per item
        int[] subtotalItem     = new int[MAX_KERANJANG]; // Menyimpan subtotal harga per item

        int jumlahItemTerpilih = 0;
        char tambahLagi = 'Y';

        System.out.println("--- INPUT TRANSAKSI KERANJANG BELANJA ---");
        while ((tambahLagi == 'Y' || tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG)) {
            int nomorPilihan = 0;
            // System.out.print() tidak pindah baris agar kursor tetap sejajar (padanan 'cout << "..."' tanpa endl)
            System.out.print("Pilih Nomor Barang di Etalase (1-" + JUMLAH_BARANG + ") : ");

            // Pengaman stream input: cek EOF via hasNext() & validasi angka via hasNextInt() (baru di 1d20)
            if (!scanner.hasNext()) {
                System.out.println("\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.");
                break;
            }
            if (!scanner.hasNextInt()) {
                scanner.next(); // Buang token bukan angka agar tidak memicu infinite loop (mirip cin.clear + ignore)
                System.out.println("[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.");
                continue;
            }
            nomorPilihan = scanner.nextInt();

            // Cek apakah nomor barang berada pada rentang etalase yang sah
            if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_BARANG) {
                int idx = nomorPilihan - 1; // Konversi 1-based user input ke 0-based index array

                // Validasi Kuantitas Positif via 'while' (Sanity Check)
                // Kondisi diuji di awal: selama qtyInput <= 0, kasir dikunci untuk input ulang
                int qtyInput = 0;
                while (qtyInput <= 0) {
                    System.out.print("Jumlah Beli " + katalogBarang[idx][1] + " : ");
                    if (!scanner.hasNext()) {
                        System.out.println("\n[Info]: Input berakhir (EOF). Transaksi dihentikan.");
                        scanner.close();
                        System.exit(1); // Keluar dengan kode error 1 (padanan 'return 1' di main C++)
                    }
                    if (!scanner.hasNextInt()) {
                        scanner.next(); // Bersihkan token huruf yang nyangkut di buffer Scanner
                        qtyInput = 0;
                        System.out.println("[Peringatan]: Kuantitas harus berupa angka bulat positif!");
                        continue;
                    }
                    qtyInput = scanner.nextInt();
                    if (qtyInput <= 0) {
                        System.out.println("[Peringatan]: Kuantitas harus minimal 1!");
                    }
                }

                // Simpan transaksi item yang valid ke slot aktif keranjang
                keranjangPilihan[jumlahItemTerpilih] = idx;
                keranjangQty[jumlahItemTerpilih] = qtyInput;
                jumlahItemTerpilih++;

                // Tanya konfirmasi tambah barang jika kapasitas buffer masih tersedia
                if (jumlahItemTerpilih < MAX_KERANJANG) {
                    System.out.print("Tambah barang belanjaan lagi? (Y/T) : ");
                    if (!scanner.hasNext()) {
                        System.out.println("\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran.");
                        tambahLagi = 'T';
                    } else {
                        tambahLagi = scanner.next().charAt(0); // Ambil karakter pertama dari token input
                    }
                    System.out.println();
                } else {
                    System.out.println("[Info]: Keranjang belanja telah mencapai batas maksimum ("
                            + MAX_KERANJANG + " item)!");
                    tambahLagi = 'T';
                }
            } else {
                System.out.println("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.");
            }
        }

        // Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
        if (jumlahItemTerpilih == 0) {
            System.out.println("[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan.");
            System.out.println("======================================================================");
            System.out.println("PROGRAM TRANSAKSI SELESAI (" + versiProgram + ")");
            System.out.println("Pengembang     : " + namaPengembang);
            System.out.println("Kasir Bertugas : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
            System.out.println("======================================================================");
            scanner.close();
            return;
        }

        System.out.println("[Info]: Pengisian keranjang belanja selesai. Total "
                + jumlahItemTerpilih + " jenis barang dipilih.");
        System.out.println();

        // ====================================================================
        // 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
        // ====================================================================
        int totalBelanjaKotor = 0; // Accumulator variable untuk menjumlahkan seluruh subtotal
        for (int j = 0; j < jumlahItemTerpilih; j++) {
            int idx = keranjangPilihan[j];
            subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
            totalBelanjaKotor += subtotalItem[j];
        }

        // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
        int diskonBelanja = 0;
        if (totalBelanjaKotor >= 100000) {
            // Casting eksplisit '(int)' di Java setara 'static_cast<int>(...)' di C++
            diskonBelanja = (int) (totalBelanjaKotor * 0.05 + 0.5);
        }
        int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        // ====================================================================
        // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("Total Tagihan Kotor   : Rp " + totalBelanjaKotor);
        System.out.println("Potongan Diskon (5%)  : Rp " + diskonBelanja);
        System.out.println("Total Tagihan Akhir   : Rp " + totalTagihanAkhir);
        System.out.println("======================================================================");

        int uangBayar = 0;
        boolean inputBayarValid = false;
        while (!inputBayarValid) {
            System.out.print("Masukkan Uang Tunai   : Rp ");
            if (!scanner.hasNext()) {
                System.out.println("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                scanner.close();
                System.exit(1);
            }
            if (scanner.hasNextInt()) {
                uangBayar = scanner.nextInt();
                inputBayarValid = true;
            } else {
                scanner.next();
                System.out.println("[Peringatan]: Nominal uang tunai harus berupa angka!");
            }
        }

        // Selama uang tunai masih kurang dari total tagihan, tolak penyelesaian & tagih ulang
        while (uangBayar < totalTagihanAkhir) {
            int kekurangan = totalTagihanAkhir - uangBayar;
            System.out.println("[Peringatan]: Uang pembayaran kurang Rp " + kekurangan
                    + "! Total tagihan: Rp " + totalTagihanAkhir + ".");
            System.out.print("Silakan masukkan nominal uang yang mencukupi: Rp ");

            if (!scanner.hasNext()) {
                System.out.println("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                scanner.close();
                System.exit(1);
            }
            if (scanner.hasNextInt()) {
                uangBayar = scanner.nextInt();
            } else {
                scanner.next();
                uangBayar = 0;
                System.out.println("[Peringatan]: Nominal uang tunai harus berupa angka!");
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
        System.out.println(String.format("%-4s%-25s%-15s%-6s%s",
                "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal"));
        System.out.println("----------------------------------------------------------------------");

        for (int j = 0; j < jumlahItemTerpilih; j++) {
            int idx = keranjangPilihan[j];
            System.out.println(String.format("%-4d%-25sRp %-12d%-6dRp %d",
                    (j + 1),
                    katalogBarang[idx][1],
                    hargaBarang[idx],
                    keranjangQty[j],
                    subtotalItem[j]));
        }

        System.out.println("----------------------------------------------------------------------");
        System.out.println(String.format("%-29s: Rp %d", "Total Belanja Kotor", totalBelanjaKotor));
        System.out.println(String.format("%-29s: Rp %d", "Diskon Belanja (5%)", diskonBelanja));
        System.out.println(String.format("%-29s: Rp %d", "Total Tagihan Akhir", totalTagihanAkhir));
        System.out.println("----------------------------------------------------------------------");
        System.out.println(String.format("%-29s: Rp %d", "Uang Tunai Diserahkan", uangBayar));
        System.out.println(String.format("%-29s: Rp %d", "Uang Kembalian", uangKembalian));
        System.out.println("======================================================================");
        System.out.println();

        // ====================================================================
        // 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("PROGRAM TRANSAKSI SELESAI (" + versiProgram + ")");
        System.out.println("Terima kasih telah berbelanja di Warung Makmur Jaya!");
        System.out.println("Pengembang     : " + namaPengembang);
        System.out.println("Kasir Bertugas : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
        System.out.println("======================================================================");

        scanner.close();
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
 *    [Inisialisasi Identitas & 4 Master Produk]
 *      -> [Cetak Header & Etalase via 'for']
 *      -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
 *           |-- [Validasi Nomor Barang 1..4]
 *           '-- [Loop Validasi Kuantitas 'while (qtyInput <= 0)']
 *      -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
 *      -> [Loop Validasi Pembayaran 'while (uangBayar < totalTagihanAkhir)']
 *      -> [Cetak Struk Belanja via 'for' (sebanyak jumlahItemTerpilih)]
 *      -> [Cetak Footer Identitas & Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU VERSI 1d20 (ATURAN 21):
 *    - 'java.util.Scanner' ('hasNext()', 'hasNextInt()', 'next()'):
 *      Berbeda dengan C++ yang memakai objek global 'std::cin' dan 'cin.clear()',
 *      Java memisahkan pembacaan token terstruktur melalui kelas 'Scanner'.
 *      Pemanggilan 'hasNext()' mengecek apakah masih ada token tersisa sebelum EOF
 *      (End-Of-File), sedangkan 'hasNextInt()' mengintip token berikutnya tanpa
 *      mengambilnya untuk memastikan token tersebut valid bertipe integer. Jika
 *      bukan angka, 'scanner.next()' dipanggil untuk membuang token salah tersebut
 *      dari antrean buffer agar loop 'while' tidak macet (infinite loop).
 *    - 'System.exit(1)':
 *      Di C++, fungsi 'main()' bertipe 'int' sehingga cukup menulis 'return 1;'
 *      untuk mengirim sinyal gagal ke sistem operasi. Di Java, 'main()' bertipe
 *      'void', sehingga kode keluar (exit status) non-nol wajib dikirim lewat
 *      'System.exit(1)'.
 *    - 'String.format("%-29s", ...)' vs Sticky Manipulator C++:
 *      Pada C++, 'cout << left << setw(29)' bersifat STICKY (menempel terus ke
 *      baris output berikutnya sampai di-reset). Di Java, 'String.format' hanya
 *      memformat satu string lokal saja tanpa mengubah state global 'System.out',
 *      sehingga jauh lebih aman dari kebocoran perataan kolom.
 *    - Transisi Terminologi Prosedural vs PBO (Aturan 13):
 *      Meskipun file ini memakai 'public class Program_Kasir_1d20' karena aturan
 *      kompilator Java, variabel seperti 'katalogBarang' dan 'hargaBarang' masih
 *      berfungsi sebagai variabel lokal prosedural di dalam 'main()'. Pada
 *      Versi 3a nanti, data tersebut akan diangkat menjadi Atribut/Field dan
 *      perilakunya menjadi Method di dalam Class domain terpisah.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menulis 'scanner.nextInt()' lalu langsung 'scanner.nextLine()' tanpa
 *      membersihkan sisa newline: karakter '\n' yang tertinggal akan langsung
 *      terbaca sebagai string kosong. Memakai 'scanner.next()' menghindari jebakan
 *      tersebut karena 'next()' otomatis melewati whitespace & baris baru.
 *    - Menaruh titik koma setelah kondisi while: 'while (qtyInput <= 0);'
 *      akan menciptakan loop kosong tanpa akhir (hang).
 *    - Membandingkan string atau karakter dengan cara keliru: di Java, 'char'
 *      primitif ('Y', 'T') dibandingkan dengan '==', sedangkan 'String' wajib
 *      memakai '.equals(...)'.
 * ============================================================================
 */
