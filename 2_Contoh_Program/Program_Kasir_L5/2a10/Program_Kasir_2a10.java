/*
 * ============================================================================
 * NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni void & Timestamp)
 * BAHASA        : Java (OpenJDK 21 LTS)
 * PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
 * ============================================================================
 * DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
 * 1. Modularisasi Awal (Prosedur Murni / static void Tanpa Nilai Kembali):
 *    Pada versi 1d30 seluruh kode masih menumpuk di dalam main(). Mulai
 *    versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
 *    prosedur mandiri: cetakGarisPemisah(), tampilkanHeaderProgram(), dan
 *    tampilkanFooterProgram(). Logika transaksi inti masih berada di main()
 *    karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
 * 2. Jejak Waktu Transaksi (Timestamp ISO-8601):
 *    Memperkenalkan variabel String waktuTransaksi ("YYYY-MM-DD HH:mm:ss")
 *    pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
 * 3. Pondasi Seri 1d yang Dipertahankan:
 *    - Array paralel statis 4 item contoh dosen (kodeBarang, namaBarang,
 *      kategoriBarang, hargaBarang).
 *    - Keranjang belanja multi-sesi pelanggan (do-while) & rekap omset harian.
 *    - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
 * 4. Metode Missing Code (Aturan 9):
 *    Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
 *    menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
 *    mahasiswa pada tugas mandiri.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Oracle Java Code Conventions:
 *   * Nama Class wajib PascalCase dan sama persis dengan nama file
 *     (Program_Kasir_2a10 -> Program_Kasir_2a10.java).
 *   * Prosedur/method & variabel kerja/lokal memakai camelCase (misal:
 *     kodeBarang, tampilkanHeaderProgram, totalKotor).
 *   * Konstanta bisnis/konfigurasi (`static final`) memakai UPPER_SNAKE_CASE
 *     (misal: NAMA_TOKO, MAX_KERANJANG, BATAS_DISKON) agar mudah dibedakan.
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima konstanta template identitas (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap ditulis dalam camelCase
 *   walaupun bertipe `static final`. Ini adalah kompromi disengaja demi
 *   keseragaman template watermark Aturan 12 lintas 9 bahasa.
 *
 * KOMPARASI PARADIGMA & SINTAKS DENGAN C++ (ATURAN 13):
 * - Di C++, fungsi `main()` dan prosedur `void` bisa berdiri bebas di luar
 *   class. Di Java, compiler MEWAJIBKAN setiap kode berada di dalam sebuah
 *   `class` (`public class Program_Kasir_2a10`), padahal di Versi 2a10 ini kita
 *   BELUM menerapkan PBO/OOP (belum membuat objek/instansiasi class domain).
 * - `System.out.println()` dan `System.out.printf()` di Java adalah padanan
 *   dari `std::cout` + `<iomanip>` di C++, sedangkan `Scanner` adalah padanan
 *   dari `std::cin` untuk membaca masukan terminal.
 * ============================================================================
 */

import java.util.Scanner; // Pustaka pembaca input terminal (padanan std::cin di C++)

public class Program_Kasir_2a10 {

    // ========================================================================
    // KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
    // Di Java, padanan `const` global C++ adalah `private static final` di
    // dalam class pembungkus program. `static` agar bisa diakses langsung oleh
    // prosedur `static` maupun `main()` tanpa membuat objek (new).
    // ========================================================================
    private static final String namaPengembang = "Rakhmat Dedi G";
    private static final String namaMahasiswa  = "Budi Santoso";
    private static final String npmMahasiswa   = "22081010099";
    private static final String kelasMahasiswa = "IF-26-PBO";
    private static final String versiProgram   = "Versi 2a10";

    private static final String NAMA_TOKO      = "WARUNG MAKMUR JAYA";
    private static final int    JUMLAH_BARANG  = 4;       // Tepat 4 item contoh baseline dosen
    private static final int    MAX_KERANJANG  = 20;      // Kapasitas maksimal baris keranjang per sesi
    private static final long   BATAS_DISKON   = 100000L; // Tipe long = padanan `long long` C++
    private static final double PERSEN_DISKON  = 0.10;
    private static final int    LEBAR_GARIS    = 65;      // Panjang standar garis pembatas terminal

    // ========================================================================
    // DEKLARASI PROSEDUR MURNI (void) BASELINE DOSEN
    // Analogi Gen-Z: Prosedur `static void` itu seperti tombol "preset" atau
    // "shortcut". Definisikan template tampilannya sekali, lalu panggil ulang
    // kapan saja tanpa copy-paste baris `System.out.println` berulang-ulang!
    // ========================================================================

    // Prosedur utilitas untuk mencetak garis pemisah horizontal sepanjang 65 karakter
    private static void cetakGarisPemisah() {
        // String.repeat() (fitur Java 11+) jauh lebih ringkas dibanding
        // std::setfill('-') << std::setw(LEBAR_GARIS) << "" di C++.
        System.out.println("-".repeat(LEBAR_GARIS));
    }

    // Prosedur visual untuk menampilkan banner pembuka & watermark identitas (Header)
    private static void tampilkanHeaderProgram() {
        String garisTebal = "=".repeat(LEBAR_GARIS);
        System.out.println(garisTebal);
        System.out.println("            SISTEM KASIR " + NAMA_TOKO
                + " (" + versiProgram + ")");
        System.out.println("   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi");
        System.out.println(garisTebal);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Mahasiswa  : " + namaMahasiswa
                + " (NPM: " + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
        cetakGarisPemisah();
    }

    // Prosedur visual untuk menampilkan penutup, aturan garansi, & watermark akhir (Footer)
    private static void tampilkanFooterProgram() {
        String garisTebal = "=".repeat(LEBAR_GARIS);
        System.out.println();
        System.out.println(garisTebal);
        System.out.println("        TERIMA KASIH TELAH BERBELANJA DI " + NAMA_TOKO);
        System.out.println("      Struk ini merupakan bukti sah transaksi belanja Anda.");
        System.out.println("       Barang rusak dapat ditukar maksimal 1x24 jam sejak");
        System.out.println("             waktu transaksi yang tertera pada struk.");
        System.out.println(garisTebal);
        System.out.println(versiProgram + " | Pengembang: " + namaPengembang);
        System.out.println("Dicetak oleh: " + namaMahasiswa
                + " (NPM: " + npmMahasiswa + ") | Kelas: " + kelasMahasiswa);
        System.out.println(garisTebal);
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ENTRY POINT)
    // Di C++ ditulis `int main()`, sedangkan di Java wajib `public static void main(String[] args)`.
    // ========================================================================
    public static void main(String[] args) {
        // Scanner membaca aliran byte keyboard/pipa (System.in), padanan std::cin C++
        Scanner scanner = new Scanner(System.in);

        // 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
        tampilkanHeaderProgram();

        // 2. Data master inventaris warung memakai 4 array paralel (urutan acak ganjil-genap)
        //    Indeks ke-i di setiap array saling berpasangan mewakili 1 produk yang sama.
        final String[] kodeBarang = {
            "BRG05", "BRG14", "BRG03", "BRG20"
        };
        final String[] namaBarang = {
            "Tepung Terigu Segitiga",
            "Deterjen Bubuk Bersih",
            "Minyak Goreng Sawit 1L",
            "Air Mineral Galon 19L"
        };
        final String[] kategoriBarang = {
            "Sembako",
            "Perlengkapan Rumah",
            "Sembako",
            "Minuman"
        };
        final long[] hargaBarang = {
            13000L, 19500L, 35000L, 20000L
        };

        // Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
        final String waktuTransaksi = "2026-11-09 10:30:00";

        // Akumulator rekapitulasi harian lintas sesi pelanggan
        int  nomorSesi        = 0;
        int  totalPelanggan   = 0;
        long totalOmsetHarian = 0L;
        int  lanjutSesi       = 1;

        // 3. Perulangan Multi-Sesi POS (do-while): minimal melayani 1 pelanggan
        do {
            nomorSesi++;

            // Buffer keranjang lokal per sesi: di Java array `new int[...]` otomatis
            // terinisialisasi bernilai 0, sehingga aman dari data sesi sebelumnya.
            int[]  keranjangPilihan = new int[MAX_KERANJANG];
            int[]  keranjangQty     = new int[MAX_KERANJANG];
            long[] subtotalItem     = new long[MAX_KERANJANG];
            int    jumlahItem       = 0;

            // Tampilkan etalase produk warung memakai perulangan for
            System.out.println();
            System.out.println("=== ETALASE PRODUK " + NAMA_TOKO
                    + " (SESI #" + nomorSesi + ") ===");
            cetakGarisPemisah();
            // System.out.printf("%-5s", ...) adalah padanan std::left << std::setw(5) di C++
            System.out.printf("%-5s%-8s%-25s%-20s%7s%n",
                    "No.", "Kode", "Nama Produk", "Kategori", "Harga");
            cetakGarisPemisah();

            for (int i = 0; i < JUMLAH_BARANG; i++) {
                System.out.printf("%-5s%-8s%-25s%-20sRp %6d%n",
                        (i + 1) + ".",
                        kodeBarang[i],
                        namaBarang[i],
                        kategoriBarang[i],
                        hargaBarang[i]);
            }
            cetakGarisPemisah();

            // 4. Perulangan entri barang ke keranjang belanja (while)
            int lanjutBelanja = 1;
            System.out.println();
            System.out.println("--- Input Belanjaan Kasir (Sesi #" + nomorSesi + ") ---");

            while (lanjutBelanja == 1 && jumlahItem < MAX_KERANJANG) {
                System.out.print("Pilih Nomor Barang (1-" + JUMLAH_BARANG + ") : ");
                if (!scanner.hasNext()) {
                    // Aliran input habis (EOF): keluar dengan kode error 1 (padanan `return 1;` C++)
                    System.exit(1);
                }
                if (!scanner.hasNextInt()) {
                    // Konsumsi token non-angka & sisa baris (padanan cin.clear() + cin.ignore() C++)
                    scanner.next();
                    if (scanner.hasNextLine()) {
                        scanner.nextLine();
                    }
                    System.out.println("[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!");
                    continue;
                }
                int nomorPilihan = scanner.nextInt();

                // Validasi rentang nomor menu agar indeks array tidak keluar batas (ArrayIndexOutOfBounds)
                if (nomorPilihan < 1 || nomorPilihan > JUMLAH_BARANG) {
                    System.out.println("[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai "
                            + JUMLAH_BARANG + ".");
                    continue;
                }

                int indeksProduk = nomorPilihan - 1;
                int qtyInput     = 0;
                System.out.print("Masukkan Kuantitas        : ");
                while (true) {
                    if (!scanner.hasNext()) {
                        System.exit(1);
                    }
                    if (!scanner.hasNextInt()) {
                        scanner.next();
                        if (scanner.hasNextLine()) {
                            scanner.nextLine();
                        }
                        System.out.println("[Peringatan]: Kuantitas pembelian minimal 1 unit!");
                        System.out.print("Masukkan Kuantitas        : ");
                        continue;
                    }
                    qtyInput = scanner.nextInt();
                    if (qtyInput <= 0) {
                        System.out.println("[Peringatan]: Kuantitas pembelian minimal 1 unit!");
                        System.out.print("Masukkan Kuantitas        : ");
                        continue;
                    }
                    break;
                }

                // Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
                keranjangPilihan[jumlahItem] = indeksProduk;
                keranjangQty[jumlahItem]     = qtyInput;
                subtotalItem[jumlahItem]     = hargaBarang[indeksProduk] * qtyInput;
                jumlahItem++;

                System.out.println("[Berhasil]: " + qtyInput + "x " + namaBarang[indeksProduk]
                        + " masuk ke keranjang!");

                // Cek apakah kapasitas buffer keranjang masih tersedia
                if (jumlahItem < MAX_KERANJANG) {
                    System.out.println();
                    System.out.print("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                    while (true) {
                        if (!scanner.hasNext()) {
                            System.exit(1);
                        }
                        if (!scanner.hasNextInt()) {
                            scanner.next();
                            if (scanner.hasNextLine()) {
                                scanner.nextLine();
                            }
                            System.out.println("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                            System.out.print("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                            continue;
                        }
                        lanjutBelanja = scanner.nextInt();
                        if (lanjutBelanja != 1 && lanjutBelanja != 0) {
                            System.out.println("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                            System.out.print("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                            continue;
                        }
                        break;
                    }
                } else {
                    System.out.println("[Info]: Kapasitas keranjang penuh (" + MAX_KERANJANG + " item).");
                    lanjutBelanja = 0;
                }
            }

            // 5. Akumulasi total kotor & evaluasi diskon belanja
            long totalKotor = 0L;
            for (int i = 0; i < jumlahItem; i++) {
                totalKotor += subtotalItem[i];
            }

            long diskon = 0L;
            if (totalKotor >= BATAS_DISKON) {
                diskon = (long) (totalKotor * PERSEN_DISKON);
            }
            long totalAkhir = totalKotor - diskon;

            System.out.println();
            System.out.println("Total Tagihan Akhir : Rp " + totalAkhir);

            // 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
            long uangBayar = 0L;
            System.out.print("Masukkan Uang Pembayaran (Rp) : ");
            while (true) {
                if (!scanner.hasNext()) {
                    System.exit(1);
                }
                if (!scanner.hasNextLong()) {
                    scanner.next();
                    if (scanner.hasNextLine()) {
                        scanner.nextLine();
                    }
                    System.out.println("[Peringatan]: Nominal uang tidak valid! Masukkan angka.");
                    System.out.print("Masukkan Uang Pembayaran (Rp) : ");
                    continue;
                }
                uangBayar = scanner.nextLong();
                if (uangBayar < totalAkhir) {
                    System.out.println("[Peringatan]: Uang pembayaran kurang Rp "
                            + (totalAkhir - uangBayar) + "! Silakan masukkan nominal yang cukup.");
                    System.out.print("Masukkan Uang Pembayaran (Rp) : ");
                    continue;
                }
                break;
            }

            long kembalian = uangBayar - totalAkhir;

            // Perbarui rekapitulasi harian setelah transaksi sah lunas
            totalPelanggan++;
            totalOmsetHarian += totalAkhir;

            // 7. Cetak Struk Pembelian Konsumen (lengkap dengan waktuTransaksi)
            String garisTebal = "=".repeat(LEBAR_GARIS);
            System.out.println();
            System.out.println(garisTebal);
            System.out.println("                     STRUK PEMBELIAN KONSUMEN");
            System.out.println("                       " + NAMA_TOKO);
            System.out.println(garisTebal);
            System.out.println("No. Sesi        : #" + nomorSesi);
            System.out.println("Waktu Transaksi : " + waktuTransaksi);
            System.out.println("Kasir Bertugas  : " + namaMahasiswa
                    + " (NPM: " + npmMahasiswa + ")");
            cetakGarisPemisah();

            for (int i = 0; i < jumlahItem; i++) {
                int idx = keranjangPilihan[i];
                System.out.printf("%-3s%-24s%3d x Rp %6d = Rp %7d%n",
                        (i + 1) + ".",
                        namaBarang[idx],
                        keranjangQty[i],
                        hargaBarang[idx],
                        subtotalItem[i]);
            }
            cetakGarisPemisah();

            System.out.printf("%-50s: Rp %8d%n", "Total Belanja Kotor", totalKotor);
            System.out.printf("%-50s: Rp %8d%n", "Diskon Belanja (10% jika >= Rp 100000)", diskon);
            cetakGarisPemisah();
            System.out.printf("%-50s: Rp %8d%n", "Total Tagihan Akhir", totalAkhir);
            System.out.printf("%-50s: Rp %8d%n", "Uang Pembayaran", uangBayar);
            System.out.printf("%-50s: Rp %8d%n", "Uang Kembalian", kembalian);
            System.out.println(garisTebal);

            // 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
            System.out.println();
            System.out.print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
            while (true) {
                if (!scanner.hasNext()) {
                    System.exit(1);
                }
                if (!scanner.hasNextInt()) {
                    scanner.next();
                    if (scanner.hasNextLine()) {
                        scanner.nextLine();
                    }
                    System.out.println("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                    System.out.print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
                    continue;
                }
                lanjutSesi = scanner.nextInt();
                if (lanjutSesi != 1 && lanjutSesi != 0) {
                    System.out.println("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                    System.out.print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
                    continue;
                }
                break;
            }

        } while (lanjutSesi == 1);

        // 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
        System.out.println();
        cetakGarisPemisah();
        System.out.println("              REKAPITULASI PENJUALAN HARIAN KASIR");
        cetakGarisPemisah();
        System.out.printf("%-45s: %d transaksi%n", "Total Pelanggan Dilayani", totalPelanggan);
        System.out.printf("%-45s: Rp %d%n", "Total Omset Penjualan Harian", totalOmsetHarian);
        cetakGarisPemisah();

        // 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
        tampilkanFooterProgram();

        scanner.close();
    }
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai: main(String[] args)]
 *       |
 *       v
 *    Panggil tampilkanHeaderProgram() -> Cetak banner + identitas Aturan 12
 *       |
 *       v
 *    Inisialisasi 4 array paralel (kodeBarang, namaBarang, kategoriBarang,
 *    hargaBarang) + waktuTransaksi + accumulator harian (totalPelanggan, omset)
 *       |
 *       v
 *    +-> [Loop Sesi Pelanggan: do-while (lanjutSesi == 1)]
 *    |      |-> Buat ulang array keranjang sesi (otomatis bernilai 0 di Java)
 *    |      |-> Cetak tabel etalase 4 item via loop 'for' & System.out.printf
 *    |      |-> [Loop Keranjang: while (lanjutBelanja == 1)]
 *    |      |      |-> Input & validasi nomor barang (1..4) via Scanner
 *    |      |      |-> Input & validasi kuantitas (minimal 1)
 *    |      |      |-> Hitung subtotalItem & konfirmasi tambah barang (1/0)
 *    |      |-> Akumulasi totalKotor -> Evaluasi diskon 10% (>= 100000)
 *    |      |-> [Loop Pembayaran: while (uangBayar < totalAkhir)]
 *    |      |-> Hitung kembalian & tambah totalPelanggan + totalOmsetHarian
 *    |      |-> Cetak Struk Belanja lengkap dengan waktuTransaksi
 *    |      |-> Konfirmasi lanjut sesi berikutnya (1/0)
 *    +------+
 *       | (lanjutSesi == 0)
 *       v
 *    Cetak Rekapitulasi Penjualan Harian Kasir
 *       |
 *       v
 *    Panggil tampilkanFooterProgram() -> Cetak garansi 1x24 jam + identitas
 *       |
 *       v
 *    [Selesai: scanner.close()]
 *
 * 2. PENDALAMAN PUSTAKA & KOMPARASI DENGAN C++:
 *    - Pembungkus `public class Program_Kasir_2a10` (Aturan 13.2):
 *      Berbeda dengan C++ yang mengizinkan prosedur bebas di luar class, JVM
 *      mewajibkan seluruh kode berada dalam class. Kata kunci `static` pada
 *      prosedur `cetakGarisPemisah()` memungkinkan pemanggilan langsung tanpa
 *      membuat objek (`new Program_Kasir_2a10()`), sehingga paradigma di versi
 *      2a10 tetap murni prosedural/terstruktur (belum PBO/OOP).
 *    - `java.util.Scanner` vs `std::cin` (C++):
 *      `Scanner` memecah aliran teks menjadi token berdasarkan spasi/newline,
 *      mirip operator `>>` pada `std::cin`. Jika token bukan angka (`!hasNextInt()`),
 *      kita panggil `scanner.next()` lalu `scanner.nextLine()` untuk membuang
 *      sisa baris yang rusak (setara `cin.clear()` + `cin.ignore()` di C++).
 *    - `System.out.printf` & `%n` vs `std::cout` + `<iomanip>`:
 *      Format `%-25s` meratakan kiri selebar 25 karakter (setara `std::left <<
 *      std::setw(25)`), sedangkan `%7d` meratakan kanan selebar 7 karakter.
 *      Penanda `%n` mencetak newline sesuai OS (identik dengan perilaku `'\n'`
 *      pada mode teks C++ di Windows maupun Linux).
 *    - `String.repeat(n)` (Java 11+):
 *      Menggandakan string tanpa loop manual maupun manipulator `std::setfill`.
 *    - `System.exit(1)` vs `return 1;` di `main()` C++:
 *      Karena `main()` di Java bertipe `void` (tidak mengembalikan `int`),
 *      keluar dengan status error fatal (misalnya EOF pada `stdin`) dilakukan
 *      memakai `System.exit(1)`.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Jebakan `Scanner.hasNextInt()` + `Scanner.nextLine()`:
 *      Setelah `nextInt()`, karakter `\n` masih tersisa di buffer. Jika saat
 *      input salah Anda langsung memanggil `scanner.nextLine()` tanpa
 *      `scanner.next()` terlebih dahulu, `nextLine()` hanya membaca `\n` kosong
 *      dan token salahnya tidak terbuang -> memicu infinite loop!
 *    - Memakai `"\n"` alih-alih `"%n"` di dalam `printf`:
 *      Pada sistem operasi Windows, `println()` menghasilkan CRLF (`\r\n`),
 *      sedangkan `"\n"` di `printf` hanya menghasilkan LF (`\n`). Memakai `%n`
 *      menjaga konsistensi EOL di setiap platform.
 *    - Membuat banyak objek `new Scanner(System.in)` di dalam loop:
 *      Cukup buat SATU `Scanner` di awal `main()` dan tutup di akhir program;
 *      menutup `Scanner(System.in)` di tengah program akan menutup `System.in`
 *      secara permanen sehingga sesi berikutnya gagal membaca input.
 * ============================================================================
 */
