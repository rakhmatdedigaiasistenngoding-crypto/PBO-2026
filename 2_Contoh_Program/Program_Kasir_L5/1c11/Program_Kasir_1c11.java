/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
 * Bahasa       : Java (OpenJDK 21 LTS)
 * Target UI    : JavaFX (Aplikasi Desktop Enterprise & POS Kasir)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c11:
 * Program ini merupakan lanjutan dari Versi 1b1 (Array 2-Dimensi Homogen).
 * Di Versi 1b1, data inventaris sudah rapi dalam dua matriks terpisah:
 * matriks teks (barangString) dan matriks angka (barangInt).
 * Di Versi 1c11 ini, kasir mulai bisa mencari produk berdasarkan Kode SKU
 * (Stock Keeping Unit) 4 karakter memakai percabangan:
 *   if - else if - else
 *
 * MENGAPA PERCABANGAN DI VERSI INI BERSIFAT "KAKU" (STRICT CASE-SENSITIVE)?
 * Komputer membandingkan string huruf demi huruf berdasarkan kode ASCII biner:
 *   - Huruf kapital 'B' bernilai ASCII 66
 *   - Huruf kecil   'b' bernilai ASCII 98
 * Karena 66 != 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
 * manusia. Konsep strict equality ini sengaja dipelajari sebelum normalisasi
 * huruf otomatis di Versi 1c12.
 *
 * BATASAN PEDAGOGI VERSI 1c11:
 * 1. BELUM menggunakan perulangan (for / while / do-while).
 * 2. BELUM menggunakan konversi huruf besar/kecil (.toUpperCase() / .toLowerCase()).
 * 3. BELUM menggunakan OOP murni (belum membungkus entitas produk ke objek).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja hanya memuat 3 produk master (B001, B002, B003)
 * dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka (Harga).
 * Atribut satuan sengaja dihilangkan agar mahasiswa melengkapinya sesuai
 * instruksi pada dokumen soal.
 *
 * STANDAR PENAMAAN INTERNASIONAL JAVA (NAMING CONVENTIONS - ATURAN 4.3):
 * Mengacu pada Oracle Java Code Conventions:
 * - PascalCase       : wajib untuk nama class (contoh: Program_Kasir_1c11;
 *                      akhiran _1c11 mengikuti standar penomoran versi file).
 * - camelCase        : wajib untuk nama method/prosedur dan variabel lokal
 *                      (contoh: tampilkanHeader, cariBarangDenganKodeKaku, kodeUjiGagal).
 * - UPPER_SNAKE_CASE : wajib untuk konstanta static final
 *                      (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 *
 * CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Konstanta Java idealnya memakai UPPER_SNAKE_CASE. Namun demi keseragaman
 * template watermark identitas lintas 9 bahasa (Aturan 12), lima konstanta
 * identitas (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa,
 * versiProgram) memakai camelCase agar seragam dengan panduan tugas mahasiswa.
 *
 * KOMPARASI BASELINE C++ (ATURAN 13):
 * 1. Pembungkus Class Wajib vs Prosedural Bebas:
 *    Di C++, fungsi main() dan prosedur boleh ditulis langsung di luar class.
 *    Di Java, compiler WAJIB membungkus semua kode dalam `public class ...`.
 *    Meski ada `public class Program_Kasir_1c11`, kita BELUM masuk PBO murni:
 *    method `static` di sini berperan sebagai subprogram prosedural biasa.
 * 2. Output & Perbandingan String:
 *    `System.out.println(...)` adalah padanan `std::cout << ... << std::endl`
 *    di C++. Untuk membandingkan isi teks, Java WAJIB memakai `.equals()`,
 *    bukan `==` (karena `==` di Java hanya membandingkan alamat memori objek!).
 * ============================================================================
 */

public class Program_Kasir_1c11 { // Wadah class wajib di Java (nama class harus sama persis dengan nama file)

    // ========================================================================
    // KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
    // ========================================================================
    private static final int JUMLAH_BARANG = 3; // `static final` adalah padanan `const` di C++ untuk konstanta level class
    private static final int KOLOM_TEKS    = 4; // 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa atribut satuan)
    private static final int KOLOM_ANGKA   = 1; // 0=Harga

    // Lima konstanta identitas resmi (Aturan 12) - tampil di Header & Footer
    private static final String namaPengembang = "Rakhmat Dedi G";
    private static final String namaMahasiswa  = "Budi Santoso";
    private static final String npmMahasiswa   = "22081010099";
    private static final String kelasMahasiswa = "IF-26-PBO";
    private static final String versiProgram   = "Versi 1c11";

    // ========================================================================
    // SUBPROGRAM PROSEDURAL (METHOD STATIC TANPA OBJECT/INSTANCE PBO)
    // ========================================================================

    /**
     * Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
     * Keyword `static` membuat prosedur ini bisa dipanggil langsung dari `main`
     * tanpa perlu membuat objek (`new Program_Kasir_1c11()`) terlebih dahulu.
     */
    private static void tampilkanHeader() {
        // System.out.println() otomatis menambah baris baru seperti `std::endl` di C++
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR (" + versiProgram + ")");
        System.out.println("Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)");
        System.out.println("Pengembang      : " + namaPengembang);
        System.out.println("======================================================================");
        System.out.println("[IDENTITAS MAHASISWA]");
        System.out.println("Kelas : " + kelasMahasiswa);
        System.out.println("NPM   : " + npmMahasiswa);
        System.out.println("Nama  : " + namaMahasiswa);
        System.out.println("======================================================================");
    }

    /**
     * Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
     * Di Java, array 2D (`String[][]`) adalah array of arrays yang menyimpan
     * panjang dimensinya secara otomatis di runtime (berbeda dengan C++).
     */
    private static void tampilkanKatalog(String[][] barangString, int[][] barangInt) {
        System.out.println("\n=== [JAVA] DATA BARANG WARUNG MAKMUR JAYA ===");

        // Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
        System.out.println("1. [" + barangString[0][0] + "] " + barangString[0][1]
                + " (" + barangString[0][2] + ") - Rp " + barangInt[0][0]);

        System.out.println("2. [" + barangString[1][0] + "] " + barangString[1][1]
                + " (" + barangString[1][2] + ") - Rp " + barangInt[1][0]);

        System.out.println("3. [" + barangString[2][0] + "] " + barangString[2][1]
                + " (" + barangString[2][2] + ") - Rp " + barangInt[2][0]);

        System.out.println("======================================================================");
    }

    /**
     * Mencari barang berdasarkan kodeInput memakai percabangan kaku if - else if - else.
     * Pencocokan dilakukan secara strict case-sensitive menggunakan `.equals()`.
     */
    private static void cariBarangDenganKodeKaku(
            String kodeInput,
            String[][] barangString,
            int[][] barangInt
    ) {
        System.out.println("KODE INPUT : " + kodeInput);

        // WAJIB `.equals()` di Java! Membandingkan isi karakter huruf demi huruf (ASCII), bukan alamat memori
        if (kodeInput.equals(barangString[0][0])) {
            System.out.println("STATUS: Barang Ditemukan!");
            System.out.println("RINCIAN PRODUK:");
            System.out.println("- Kode     : " + barangString[0][0]);
            System.out.println("- Nama     : " + barangString[0][1] + " (" + barangString[0][2] + ")");
            System.out.println("- Kategori : " + barangString[0][3]);
            System.out.println("- Harga    : Rp " + barangInt[0][0]);
        } else if (kodeInput.equals(barangString[1][0])) {
            System.out.println("STATUS: Barang Ditemukan!");
            System.out.println("RINCIAN PRODUK:");
            System.out.println("- Kode     : " + barangString[1][0]);
            System.out.println("- Nama     : " + barangString[1][1] + " (" + barangString[1][2] + ")");
            System.out.println("- Kategori : " + barangString[1][3]);
            System.out.println("- Harga    : Rp " + barangInt[1][0]);
        } else if (kodeInput.equals(barangString[2][0])) {
            System.out.println("STATUS: Barang Ditemukan!");
            System.out.println("RINCIAN PRODUK:");
            System.out.println("- Kode     : " + barangString[2][0]);
            System.out.println("- Nama     : " + barangString[2][1] + " (" + barangString[2][2] + ")");
            System.out.println("- Kategori : " + barangString[2][3]);
            System.out.println("- Harga    : Rp " + barangInt[2][0]);
        } else {
            // Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
            System.out.println("STATUS: [GAGAL] Barang TIDAK Ditemukan!");
            System.out.println("ALASAN: Kode '" + kodeInput
                    + "' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!");
        }
    }

    /**
     * Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
     */
    private static void tampilkanFooter() {
        System.out.println("\n======================================================================");
        System.out.println("[VERIFIKASI TUGAS MAHASISWA]");
        System.out.println("Versi Program             : " + versiProgram);
        System.out.println("Pengembang Template       : " + namaPengembang);
        System.out.println("Program diselesaikan oleh : " + namaMahasiswa);
        System.out.println("NPM                       : " + npmMahasiswa);
        System.out.println("Kelas                     : " + kelasMahasiswa);
        System.out.println("======================================================================");
    }

    // ========================================================================
    // ENTRY POINT UTAMA PROGRAM (MAIN)
    // ========================================================================
    public static void main(String[] args) { // Titik awal eksekusi JVM; padanan `int main()` di C++
        // 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
        // Catatan Missing Code: atribut satuan sengaja belum dimasukkan di contoh dosen.
        final String[][] barangString = new String[JUMLAH_BARANG][KOLOM_TEKS];
        barangString[0] = new String[]{"B001", "Beras Maknyuss",      "Maknyuss",     "Sembako"};
        barangString[1] = new String[]{"B002", "Gula Pasir",          "Gulaku",       "Sembako"};
        barangString[2] = new String[]{"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"};

        // 2. Deklarasi & inisialisasi Matriks Angka [Harga]
        final int[][] barangInt = new int[JUMLAH_BARANG][KOLOM_ANGKA];
        barangInt[0][0] = 75000; // Harga B001
        barangInt[1][0] = 18000; // Harga B002
        barangInt[2][0] = 28000; // Harga B003

        // 3. Cetak Header & Identitas Mahasiswa
        tampilkanHeader();

        // 4. Tampilkan Katalog 3 Barang Master
        tampilkanKatalog(barangString, barangInt);

        // 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
        System.out.println("\n[SIMULASI 1: Kasir Menginput Huruf Kecil]");
        final String kodeUjiGagal = "b002";
        cariBarangDenganKodeKaku(kodeUjiGagal, barangString, barangInt);

        // 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
        System.out.println("\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]");
        final String kodeUjiBerhasil = "B002";
        cariBarangDenganKodeKaku(kodeUjiBerhasil, barangString, barangInt);

        // 7. Cetak Footer & Identitas Penutup
        tampilkanFooter();
        // Jika terjadi galat fatal di program Java, terminasi eksplisit memakai `System.exit(1);`.
        // Pada akhir eksekusi normal, JVM otomatis keluar dengan exit code 0.
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
    [Mulai]
      └──> public static void main(String[] args)
            ├──> Alokasi & isi matriks barangString[3][4] & barangInt[3][1]
            ├──> tampilkanHeader() ──> Cetak judul & biodata (Aturan 12)
            ├──> tampilkanKatalog() ─> Cetak 3 produk master secara manual
            ├──> Simulasi 1: kodeUjiGagal = "b002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "b002".equals("B001") ? (false)
            │            ├── "b002".equals("B002") ? (false, karena 'b' != 'B')
            │            ├── "b002".equals("B003") ? (false)
            │            └── Masuk blok else ──> Cetak [GAGAL] Case-Sensitive
            ├──> Simulasi 2: kodeUjiBerhasil = "B002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "B002".equals("B001") ? (false)
            │            └── "B002".equals("B002") ? (true!) ──> Cetak Rincian B002
            ├──> tampilkanFooter() ──> Cetak verifikasi identitas penutup
            └──> Akhir main() ──> JVM keluar dengan status 0 ──> [Selesai]

 2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
    - `java.lang.String` & `.equals()` vs `==`:
      Di C++, `std::string` mendukung operator overloading sehingga `==`
      membandingkan isi karakter. Di Java, `String` adalah objek referensi di
      heap/String Pool dan Java TIDAK mendukung operator overloading. Operator `==`
      di Java hanya mengecek apakah dua variabel menunjuk ke alamat objek yang
      sama, bukan apakah hurufnya sama! Oleh karena itu `.equals()` wajib dipakai
      untuk membandingkan isi teks secara strict case-sensitive.
    - `System.out.println(...)`:
      `System` adalah class bawaan paket `java.lang` (otomatis di-import tanpa
      menulis `import`). `out` adalah objek `PrintStream` statis menuju stdout,
      dan `println` mencetak teks diikuti line separator sistem.
    - `System.exit(1)` (Standar Terminasi Error JVM):
      Berbeda dengan `return 1;` di `int main()` C++, `main` di Java bertipe
      `void`. Jika suatu skenario mengalami kegagalan fatal, Java menggunakan
      `System.exit(1)` untuk mengirim exit code non-nol ke sistem operasi.
    - `final` pada Array & Variabel:
      Keyword `final` di Java mirip `const` di C++ untuk mencegah variabel
      di-assign ulang ke referensi lain.
    - Pemetaan Lintas Bahasa (Apple-to-Apple):
      * C++    : `kodeInput == barangString[0][0]` (prosedural tanpa class)
      * Java   : `kodeInput.equals(barangString[0][0])` (wajib dalam class, static method)
      * Kotlin : `kodeInput == barangString[0][0]` (top-level fun, `==` panggil `.equals()`)
      * C#     : `kodeInput == barangString[0, 0]` (wajib dalam class, `==` overloaded)

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Memakai `==` untuk membandingkan `String` di Java:
      Ini jebakan klasik! Literal `"B002"` kadang kebetulan lolos karena String
      Pool JVM, tetapi input dari keyboard/file (`new String(...)` / `Scanner`)
      pasti menghasilkan alamat memori berbeda sehingga `==` menjadi `false`
      walaupun teksnya sama persis. Selalu biasakan memakai `.equals()`.
    - Nama class tidak sama dengan nama file:
      Karena class bertipe `public class Program_Kasir_1c11`, nama file wajib
      persis `Program_Kasir_1c11.java` (termasuk besar-kecil hurufnya).
    - Memanggil method non-static dari `main`:
      Jika lupa menulis `static` pada `tampilkanHeader()`, compiler `javac` akan
      menolak dengan error: *non-static method cannot be referenced from a
      static context*.
 ============================================================================
*/
