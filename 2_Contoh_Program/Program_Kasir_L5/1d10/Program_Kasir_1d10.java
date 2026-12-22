/*
 * ============================================================================
 * NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
 * BAHASA         : Java (OpenJDK 21 LTS)
 * PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
 * ============================================================================
 *
 * DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
 * ----------------------------------------------------------------------------
 * Pada versi sebelumnya (1c40), kita sudah mempraktikkan percabangan untuk
 * memilih barang, menghitung diskon, dan memilih metode bayar. Namun, daftar
 * etalase dan rincian isi keranjang masih dicetak manual per indeks ([0], [1],
 * dst). Kalau nanti ada 20 barang, kode bakal penuh copy-paste dan rawan typo!
 *
 * Di Versi 1d10 ini, kita menerapkan prinsip DRY (Don't Repeat Yourself)
 * memakai perulangan terhitung (Counted Loop: for):
 *   1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
 *   2. Otomatisasi input keranjang tetap (KAPASITAS_KERANJANG = 2) via for-loop.
 *   3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
 *   4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
 *   5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.
 *
 * CATATAN ATURAN 9 (THE MISSING CODE METHOD):
 * ----------------------------------------------------------------------------
 * Contoh program dosen ini sengaja hanya memuat 4 barang master acak
 * (BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
 * dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
 * pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * ----------------------------------------------------------------------------
 * Mengacu pada Oracle Java Code Conventions & Google Java Style Guide:
 *   - PascalCase       : Nama Class (contoh: Program_Kasir_1d10; mengikuti
 *                        penamaan file proyek PBO 2026 untuk versi seri 1d10).
 *   - UPPER_SNAKE_CASE : Konstanta `static final` di level class
 *                        (contoh: JUMLAH_BARANG, KAPASITAS_KERANJANG).
 *   - camelCase        : Variabel lokal, array, parameter, & nama method statis
 *                        (contoh: katalogBarang, hargaBarang, hitungTotalKeranjang).
 *
 * Kompromi Penamaan Konstanta Template Aturan 12 vs Aturan 4.3:
 *   Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap memakai camelCase agar
 *   seragam lintas 9 bahasa dan langsung dikenali sebagai slot biodata.
 *
 * KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
 * ----------------------------------------------------------------------------
 *   - Di C++, fungsi `main()` dan helper (`tampilkanEtalase`, dll) dapat berdiri
 *     bebas tanpa pembungkus class. Di Java, compiler MEWAJIBKAN semua kode
 *     berada di dalam blok `public class Program_Kasir_1d10 { ... }` yang
 *     namanya harus sama persis dengan nama file `.java`.
 *   - Meski memakai kata kunci `class`, di Versi 1d10 kita BELUM menerapkan PBO
 *     murni (belum ada class `Barang` atau `new Barang(...)`); seluruh fungsi
 *     masih berstatus `static` (prosedural modular).
 *   - Output terminal: `System.out.print()` / `System.out.println()` dan
 *     `System.err.println()` adalah padanan langsung dari `cout <<` dan `cerr <<`
 *     di C++.
 *   - Transisi istilah PBO: variabel array `katalogBarang` yang sekarang lokal
 *     di `main()` kelak menjadi *Atribut/Field* di dalam Class, sedangkan subprogram
 *     prosedural `tampilkanEtalase()` kelak menjadi *Method* milik objek.
 * ============================================================================
 */

import java.util.Scanner; // Pustaka untuk membaca input token dari keyboard/stdin (padanan std::cin di C++)

public class Program_Kasir_1d10 {

    // ========================================================================
    // KONSTANTA KONFIGURASI SISTEM (UPPER_SNAKE_CASE)
    // `static final` di Java adalah padanan `const` global pada C++.
    // ========================================================================
    private static final int JUMLAH_BARANG = 4;               // Jumlah barang master acak pada baseline dosen
    private static final int KAPASITAS_KERANJANG = 2;         // Kapasitas tetap item belanja yang diproses for-loop
    private static final long BATAS_MIN_DISKON = 100000L;     // Ambang batas diskon; `long` di Java padanan `long long` C++
    private static final int PERSEN_DISKON = 5;               // Besaran diskon standar 5% sesuai spesifikasi 1d10

    // ========================================================================
    // FUNGSI UTAMA (ENTRY POINT PROGRAM)
    // ========================================================================
    public static void main(String[] args) {
        // --------------------------------------------------------------------
        // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
        //    Variabel template ini wajib tampil di Header & Footer terminal.
        // --------------------------------------------------------------------
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 1d10";

        // --------------------------------------------------------------------
        // 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - ARRAY 2D & 1D)
        //    Kolom matriks katalogBarang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
        // --------------------------------------------------------------------
        final String[][] katalogBarang = {
            {"BRG02", "Gula Pasir Putih",       "Sembako"},
            {"BRG05", "Tepung Terigu Segitiga", "Sembako"},
            {"BRG20", "Air Mineral Galon",      "Minuman"},
            {"BRG07", "Teh Celup Melati",       "Minuman"}
        };
        final long[] hargaBarang = {
            18000L, // BRG02
            13000L, // BRG05
            20000L, // BRG20
            8000L   // BRG07
        };

        // Array paralel untuk menyimpan pilihan indeks barang, kuantitas, dan subtotal tiap slot keranjang
        int[] keranjangPilihan = new int[KAPASITAS_KERANJANG];
        int[] keranjangQty     = new int[KAPASITAS_KERANJANG];
        long[] subtotalItem    = new long[KAPASITAS_KERANJANG];

        // Scanner dibungkus try-with-resources agar stream tertutup rapi saat selesai normal
        try (Scanner scanner = new Scanner(System.in)) {
            // ----------------------------------------------------------------
            // 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
            // ----------------------------------------------------------------
            tampilkanHeader(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
            tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_BARANG);

            // ----------------------------------------------------------------
            // 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
            // ----------------------------------------------------------------
            if (!prosesInputKeranjang(scanner, katalogBarang, JUMLAH_BARANG, KAPASITAS_KERANJANG,
                                      keranjangPilihan, keranjangQty)) {
                scanner.close();
                System.exit(1); // Keluar dengan kode error non-zero (padanan `return 1` di C++)
            }

            // ----------------------------------------------------------------
            // 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
            // ----------------------------------------------------------------
            long totalBelanjaKotor = hitungTotalKeranjang(
                hargaBarang, keranjangPilihan, keranjangQty, subtotalItem, KAPASITAS_KERANJANG
            );

            // Aritmetika integer `long` agar hasil diskon 5% bebas galat pembulatan floating-point
            long diskonBelanja = 0L;
            if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
                diskonBelanja = (totalBelanjaKotor * PERSEN_DISKON) / 100L;
            }
            long totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

            // ----------------------------------------------------------------
            // 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
            // ----------------------------------------------------------------
            System.out.println("\n--- PROSES PEMBAYARAN TUNAI ---");
            System.out.println("Total Belanja Kotor       : " + formatRupiah(totalBelanjaKotor));
            System.out.println("Diskon Belanja (" + PERSEN_DISKON + "%)       : " + formatRupiah(diskonBelanja));
            System.out.println("Total Tagihan Akhir       : " + formatRupiah(totalTagihanAkhir));

            long[] outUangBayar = new long[1]; // Array 1 elemen sebagai penampung pass-by-reference (padanan `long long&` di C++)
            if (!bacaNominalAman(scanner, "Masukkan Uang Tunai (Rp)  : ", outUangBayar)) {
                scanner.close();
                System.exit(1);
            }
            long uangBayar = outUangBayar[0];

            if (uangBayar < 0L) {
                System.err.println("[Error]: Uang tunai tidak boleh bernilai negatif.");
                scanner.close();
                System.exit(1);
            }
            if (uangBayar < totalTagihanAkhir) {
                System.out.println("[Info]: Uang tunai kurang sebesar "
                        + formatRupiah(totalTagihanAkhir - uangBayar) + ".");
            }

            long uangKembalian = uangBayar - totalTagihanAkhir;

            // ----------------------------------------------------------------
            // 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
            // ----------------------------------------------------------------
            tampilkanStruk(katalogBarang, hargaBarang, keranjangPilihan, keranjangQty,
                           subtotalItem, KAPASITAS_KERANJANG, namaPengembang,
                           totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
                           uangBayar, uangKembalian);
            tampilkanFooter(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
        }
    }

    // ========================================================================
    // IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
    // ========================================================================

    // Membuat garis pemisah sepanjang N karakter (padanan `setfill(c) << setw(n) << ""` di C++)
    private static String ulangKarakter(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder(panjang); // StringBuilder jauh lebih hemat memori daripada `+` di dalam loop
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        return sb.toString();
    }

    // Memformat bilangan bulat menjadi format mata uang Indonesia, misal 116000 -> "Rp 116.000"
    private static String formatRupiah(long nominal) {
        boolean negatif = (nominal < 0L);
        long nilaiAbs = negatif ? -nominal : nominal;
        String angkaStr = Long.toString(nilaiAbs); // Mengubah angka ke String (padanan `std::to_string` di C++)
        StringBuilder terformat = new StringBuilder();
        int panjang = angkaStr.length();

        // Loop dari digit paling kiri ke kanan; sisipkan titik tiap sisa digit kelipatan 3
        for (int i = 0; i < panjang; i++) {
            terformat.append(angkaStr.charAt(i));
            int sisaDigit = panjang - 1 - i;
            if (sisaDigit > 0 && sisaDigit % 3 == 0) {
                terformat.append('.');
            }
        }

        return (negatif ? "Rp -" : "Rp ") + terformat.toString();
    }

    // Membaca masukan bertipe int dengan pengaman non-numerik dan EOF agar program tidak crash
    private static boolean bacaAngkaAman(Scanner scanner, String prompt, int[] outNilai) {
        System.out.print(prompt); // `print` tanpa newline agar kursor tetap di baris yang sama dengan prompt
        if (!scanner.hasNext()) {
            System.err.println("\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca.");
            return false;
        }
        String token = scanner.next(); // Mengambil 1 token dipisah spasi/newline (identik dengan `cin >>` di C++)
        try {
            outNilai[0] = Integer.parseInt(token); // Konversi teks ke int; melempar NumberFormatException jika bukan angka
            return true;
        } catch (NumberFormatException e) {
            System.err.println("[Error]: Input tidak valid! Harap masukkan angka bulat.");
            return false;
        }
    }

    // Membaca masukan bertipe long (nominal uang) secara aman terhadap non-numerik dan EOF
    private static boolean bacaNominalAman(Scanner scanner, String prompt, long[] outNilai) {
        System.out.print(prompt);
        if (!scanner.hasNext()) {
            System.err.println("\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca.");
            return false;
        }
        String token = scanner.next();
        try {
            outNilai[0] = Long.parseLong(token);
            return true;
        } catch (NumberFormatException e) {
            System.err.println("[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.");
            return false;
        }
    }

    // Mencetak Header awal program lengkap dengan identitas Aturan 12
    private static void tampilkanHeader(String namaPengembang,
                                        String namaMahasiswa,
                                        String npmMahasiswa,
                                        String kelasMahasiswa,
                                        String versiProgram) {
        String garisSamaDengan = ulangKarakter('=', 70);
        System.out.println(garisSamaDengan);
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Programmer : " + namaMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println(garisSamaDengan);
    }

    // Menelusuri array katalogBarang menggunakan for-loop (konsep DRY: tulis pola 1x, ulang N kali)
    private static void tampilkanEtalase(String[][] katalogBarang,
                                         long[] hargaBarang,
                                         int jumlahBarang) {
        String garisStrip = ulangKarakter('-', 70);

        System.out.println("\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---");
        System.out.println(garisStrip);
        // `String.format("%-Ns")` meratakan teks ke kiri selebar N karakter (padanan `left << setw(N)` di C++)
        System.out.println(String.format("%-4s%-8s%-26s%-14s%-18s",
                "No", "Kode", "Nama Produk", "Kategori", "Harga"));
        System.out.println(garisStrip);

        // Counted loop: berjalan dari indeks 0 sampai (jumlahBarang - 1) agar terhindar dari Off-By-One Error
        for (int i = 0; i < jumlahBarang; i++) {
            System.out.println(String.format("%-4d%-8s%-26s%-14s%-18s",
                    (i + 1),
                    katalogBarang[i][0],
                    katalogBarang[i][1],
                    katalogBarang[i][2],
                    formatRupiah(hargaBarang[i])));
        }

        System.out.println(garisStrip);
        System.out.println("[Info]: " + jumlahBarang
                + " produk berhasil dimuat ke etalase secara otomatis via for-loop.");
    }

    // Mengumpulkan pilihan barang & kuantitas pelanggan sebanyak kapasitasKeranjang via for-loop
    private static boolean prosesInputKeranjang(Scanner scanner,
                                                String[][] katalogBarang,
                                                int jumlahBarang,
                                                int kapasitasKeranjang,
                                                int[] keranjangPilihan,
                                                int[] keranjangQty) {
        System.out.println("\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: "
                + kapasitasKeranjang + " ITEM BELANJA) ---");

        int[] bufferInput = new int[1];
        for (int j = 0; j < kapasitasKeranjang; j++) {
            String promptPilih = "Pilih Nomor Barang ke-" + (j + 1)
                    + " (1-" + jumlahBarang + ") : ";
            if (!bacaAngkaAman(scanner, promptPilih, bufferInput)) {
                return false;
            }
            int nomorPilihan = bufferInput[0];
            if (nomorPilihan < 1 || nomorPilihan > jumlahBarang) {
                System.err.println("[Error]: Nomor barang " + nomorPilihan
                        + " di luar rentang menu (1-" + jumlahBarang + ").");
                return false;
            }

            int idx = nomorPilihan - 1; // Konversi nomor menu (mulai 1) ke indeks array Java (mulai 0)
            keranjangPilihan[j] = idx;

            String promptQty = "Jumlah Beli " + katalogBarang[idx][1] + " : ";
            if (!bacaAngkaAman(scanner, promptQty, bufferInput)) {
                return false;
            }
            int qty = bufferInput[0];
            if (qty <= 0) {
                System.err.println("[Error]: Jumlah beli harus lebih besar dari 0.");
                return false;
            }
            keranjangQty[j] = qty;
        }

        return true;
    }

    // Menghitung subtotal tiap item keranjang sekaligus mengakumulasi totalBelanjaKotor via for-loop
    private static long hitungTotalKeranjang(long[] hargaBarang,
                                             int[] keranjangPilihan,
                                             int[] keranjangQty,
                                             long[] subtotalItem,
                                             int kapasitasKeranjang) {
        long totalBelanjaKotor = 0L; // Accumulator variable: wajib diinisialisasi 0 sebelum loop!

        for (int j = 0; j < kapasitasKeranjang; j++) {
            int idx = keranjangPilihan[j];
            subtotalItem[j] = (long) keranjangQty[j] * hargaBarang[idx];
            totalBelanjaKotor += subtotalItem[j]; // Operator += menambah nilai accumulator di tiap iterasi
        }

        return totalBelanjaKotor;
    }

    // Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang
    private static void tampilkanStruk(String[][] katalogBarang,
                                       long[] hargaBarang,
                                       int[] keranjangPilihan,
                                       int[] keranjangQty,
                                       long[] subtotalItem,
                                       int kapasitasKeranjang,
                                       String namaKasir,
                                       long totalBelanjaKotor,
                                       long diskonBelanja,
                                       long totalTagihanAkhir,
                                       long uangBayar,
                                       long uangKembalian) {
        String garisSamaDengan = ulangKarakter('=', 70);
        String garisStrip = ulangKarakter('-', 70);

        System.out.println("\n" + garisSamaDengan);
        System.out.println("                     STRUK PEMBELIAN KONSUMEN");
        System.out.println("                       WARUNG MAKMUR JAYA");
        System.out.println("                    Kasir : " + namaKasir);
        System.out.println(garisSamaDengan);
        System.out.println(String.format("%-4s%-26s%-16s%-6s%-18s",
                "No", "Nama Produk", "Harga", "Qty", "Subtotal"));
        System.out.println(garisStrip);

        for (int j = 0; j < kapasitasKeranjang; j++) {
            int idx = keranjangPilihan[j];
            System.out.println(String.format("%-4d%-26s%-16s%-6d%-18s",
                    (j + 1),
                    katalogBarang[idx][1],
                    formatRupiah(hargaBarang[idx]),
                    keranjangQty[j],
                    formatRupiah(subtotalItem[j])));
        }

        System.out.println(garisStrip);
        System.out.println("Total Belanja Kotor       : " + formatRupiah(totalBelanjaKotor));
        System.out.println("Diskon Belanja (" + PERSEN_DISKON + "%)       : " + formatRupiah(diskonBelanja));
        System.out.println("Total Tagihan Akhir       : " + formatRupiah(totalTagihanAkhir));
        System.out.println(garisStrip);
        System.out.println("Uang Tunai Diserahkan     : " + formatRupiah(uangBayar));
        System.out.println("Uang Kembalian            : " + formatRupiah(uangKembalian));
        System.out.println(garisSamaDengan);
    }

    // Mencetak Footer penutup program dengan seluruh identitas Aturan 12
    private static void tampilkanFooter(String namaPengembang,
                                        String namaMahasiswa,
                                        String npmMahasiswa,
                                        String kelasMahasiswa,
                                        String versiProgram) {
        String garisSamaDengan = ulangKarakter('=', 70);
        System.out.println("\n" + garisSamaDengan);
        System.out.println("PROGRAM TRANSAKSI SELESAI (" + versiProgram + ")");
        System.out.println("Terima kasih atas kunjungan Anda di Warung Makmur Jaya!");
        System.out.println("Pengembang      : " + namaPengembang);
        System.out.println("Dikerjakan oleh : " + namaMahasiswa + " (" + npmMahasiswa
                + ") - Kelas: " + kelasMahasiswa);
        System.out.println(garisSamaDengan);
    }
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
 *    [Mulai di public static void main()]
 *       |--> Inisialisasi konstanta, identitas Aturan 12, & array katalog 4 barang
 *       |--> tampilkanHeader()      : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
 *       |--> tampilkanEtalase()     : for (i = 0 .. 3) cetak 4 barang acak otomatis
 *       |--> prosesInputKeranjang() : for (j = 0 .. 1) baca pilihan & qty + validasi EOF/range
 *       |--> hitungTotalKeranjang() : for (j = 0 .. 1) hitung subtotalItem[j] & akumulasi total
 *       |--> Evaluasi Diskon        : totalBelanjaKotor >= 100.000 ? diskon 5% : 0
 *       |--> Input Uang Bayar       : bacaNominalAman() + hitung uangKembalian
 *       |--> tampilkanStruk()       : for (j = 0 .. 1) cetak item struk + ringkasan bayar
 *       |--> tampilkanFooter()      : Cetak penutup & watermark identitas lengkap
 *    [Selesai normal (exit code 0) / System.exit(1) bila error]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA C++ (ATURAN 13)
 *    a) `java.util.Scanner`:
 *       - `Scanner(System.in)` membaca byte dari standard input dan memecahnya
 *         berdasarkan delimiter whitespace (spasi, tab, newline), mirip `std::cin >>`
 *         di C++.
 *       - Untuk menghindari jebakan newline tersisa milik `scanner.nextInt()`, kode
 *         ini membaca token teks lewat `scanner.next()` lalu mem-parsing via
 *         `Integer.parseInt()` / `Long.parseLong()` di blok `try-catch`.
 *    b) `String.format("%-Ns", ...)` vs `<iomanip>` C++:
 *       - Di C++, `std::left` dan `std::setfill('=')` bersifat persisten dan harus
 *         di-reset manual dengan `copyfmt()`. Di Java, `String.format` bersifat
 *         stateless (hanya berlaku untuk string hasil panggilan itu saja), sehingga
 *         format kolom tidak pernah "bocor" ke baris cetak berikutnya.
 *    c) `StringBuilder` untuk Perulangan String:
 *       - String di Java bersifat *immutable* (tidak bisa diubah di tempat). Jika
 *         menggabungkan karakter memakai `+` di dalam loop, JVM membuat objek
 *         String baru tiap iterasi. `StringBuilder` menyediakan buffer mutable O(n).
 *    d) Simulasi Pass-by-Reference (`int[] outNilai`):
 *       - Java selalu mengirim parameter secara *pass-by-value* (tidak punya
 *         `int&` seperti C++). Agar subprogram bisa mengembalikan status `boolean`
 *         sekaligus mengisi nilai input, kita menitipkan nilai pada array 1 elemen.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
 *    a) `ArrayIndexOutOfBoundsException`:
 *       Jika loop ditulis `for (int i = 0; i <= JUMLAH_BARANG; i++)`, Java akan
 *       langsung menghentikan program dengan exception saat menyentuh indeks 4
 *       (lebih aman daripada C++ yang silent Undefined Behavior, namun tetap fatal).
 *    b) Nama File Tidak Sama dengan Nama `public class`:
 *       Jika file bernama `Program_Kasir_1d10.java`, nama class publik wajib
 *       `Program_Kasir_1d10`. Jika beda 1 huruf saja, `javac` menolak kompilasi.
 *    c) Mencampur `nextInt()` dan `nextLine()` pada `Scanner`:
 *       `nextInt()` menyisakan karakter `\n` di buffer. Dengan pola `scanner.hasNext()`
 *       + `scanner.next()`, perilaku tetap sinkron saat input dipisah spasi atau baris.
 *    d) Pembagian Integer Saat Menghitung Diskon:
 *       Menulis `(5 / 100) * totalBelanjaKotor` akan menghasilkan `0` karena `5 / 100`
 *       pada tipe bulat bernilai `0`! Selalu kalikan dulu baru bagi: `(total * 5) / 100L`.
 * ============================================================================
 */
