/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : Java (OpenJDK 21)
 * Target UI    : JavaFX (Aplikasi Kasir Desktop & Enterprise Backend)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa Array
 * 1-Dimensi yang terpisah (Parallel Arrays: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, array-array sejenis tersebut digabungkan menjadi DUA buah
 * Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang homogen:
 *   1. barangString[3][3] -> Matriks teks [Baris Barang][Kolom Atribut Teks]
 *   2. barangInt[3][1]    -> Matriks angka [Baris Barang][Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI (VERSI 1b1):
 * - Program ini MASIH berparadigma prosedural/modular dan BELUM memakai konsep
 *   PBO murni (Object instantiation / Model entitas) maupun perulangan (looping).
 * - Akses elemen dilakukan secara manual melalui koordinat ganda [baris][kolom]
 *   agar mahasiswa memahami cara kerja alamat baris dan kolom pada matriks.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Oracle Java Code Conventions & Google Java Style Guide:
 *   1. PascalCase      : Wajib untuk nama Class (`Program_Kasir_1b1` memakai
 *                        garis bawah khusus mengikuti standar penamaan file kasus).
 *   2. camelCase       : Wajib untuk nama method/prosedur (`cetakHeaderIdentitas`,
 *                        `cetakBarisBarang`) dan variabel lokal (`barangString`,
 *                        `barangInt`, `nomorUrut`, `indeksBaris`).
 *   3. UPPER_SNAKE_CASE: Wajib untuk konstanta bertipe `static final`
 *                        (`JUMLAH_BARANG`, `KOLOM_TEKS`, `KOLOM_ANGKA`).
 * - Catatan Kompromi Penamaan (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 *   `kelasMahasiswa`, `versiProgram`) tetap memakai gaya `camelCase` meskipun
 *   diberi modifier `final`, demi mematuhi kontrak template Aturan 12 serta
 *   menjaga konsistensi lintas bahasa pemrograman.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Pembungkus Class vs Prosedural: Di C++, `int main()` dan prosedur bisa
 *   ditulis bebas di luar class. Di Java, compiler mewajibkan seluruh kode
 *   berada di dalam `public class Program_Kasir_1b1 { ... }`, padahal kita belum
 *   membuat objek PBO (seluruh prosedur masih bertanda `static`).
 * - Output Terminal: `System.out.println(...)` adalah padanan dari `cout << ... << endl;`
 *   pada bahasa C++.
 * - Alokasi Matriks: Java tidak mendeklarasikan ukuran langsung di tipe seperti
 *   `string arr[3][3]` di C++, melainkan mengalokasikan objek matriks di Heap
 *   menggunakan kata kunci `new String[JUMLAH_BARANG][KOLOM_TEKS]`.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

public class Program_Kasir_1b1 { // Aturan 13 & 21: Pembungkus class wajib di Java walau logika masih prosedural

    // Konstanta ukuran matriks (UPPER_SNAKE_CASE sesuai standar konstanta Java)
    private static final int JUMLAH_BARANG = 3; // Aturan 21: `final` setara `const` di C++ (nilai tetap)
    private static final int KOLOM_TEKS = 3;    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
    private static final int KOLOM_ANGKA = 1;   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

    /**
     * Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
     * Catatan Transisi PBO (Aturan 13): Saat berstatus `static`, fungsi ini bekerja
     * layaknya "Prosedur" di C++; kelak di PBO akan menjadi "Method" non-static milik objek.
     */
    public static void cetakHeaderIdentitas(String versiProgram,
                                            String namaPengembang,
                                            String kelasMahasiswa,
                                            String npmMahasiswa,
                                            String namaMahasiswa) {
        System.out.println("======================================================================"); // Aturan 21: `System.out.println` setara `cout << ... << endl` di C++
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1");
        System.out.println("Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)");
        System.out.println("======================================================================");
        System.out.println("[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]");
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Versi      : " + versiProgram);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Nama       : " + namaMahasiswa);
        System.out.println("======================================================================");
    }

    /**
     * Prosedur untuk mencetak satu baris data barang menggunakan koordinat [baris][kolom].
     * Berbeda dengan C++ yang mewajibkan lebar kolom ditulis pada parameter `[][KOLOM_TEKS]`,
     * di Java parameter matriks cukup ditulis `String[][]` dan `int[][]` karena setiap
     * array di Java menyimpan informasi panjangnya sendiri di memori Heap.
     */
    public static void cetakBarisBarang(int nomorUrut,
                                        String[][] barangString,
                                        int[][] barangInt,
                                        int indeksBaris) {
        // Akses koordinat ganda: [indeksBaris][0] = Nama, [indeksBaris][1] = Merk
        System.out.println("\n" + nomorUrut + ". " + barangString[indeksBaris][0]
                + " (" + barangString[indeksBaris][1] + ")");
        // [indeksBaris][2] = Kategori
        System.out.println("   Kategori : " + barangString[indeksBaris][2]);
        // [indeksBaris][0] pada matriks angka = Harga Barang
        System.out.println("   Harga    : Rp " + barangInt[indeksBaris][0]);
    }

    /**
     * Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12).
     */
    public static void cetakFooterIdentitas(String versiProgram,
                                            String namaPengembang,
                                            String kelasMahasiswa,
                                            String npmMahasiswa,
                                            String namaMahasiswa) {
        System.out.println("\n======================================================================");
        System.out.println("[VERIFIKASI TUGAS MAHASISWA]");
        System.out.println("Program diselesaikan oleh : " + namaMahasiswa);
        System.out.println("NPM                       : " + npmMahasiswa);
        System.out.println("Kelas                     : " + kelasMahasiswa);
        System.out.println("Pengembang Modul          : " + namaPengembang);
        System.out.println("Versi Program             : " + versiProgram);
        System.out.println("======================================================================");
    }

    public static void main(String[] args) { // Aturan 21: Titik masuk utama program Java (padanan `int main()` di C++)
        // ====================================================================
        // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
        // ====================================================================
        // Variabel template ini wajib tampil di Header & Footer agar mahasiswa
        // cukup mengganti nilai biodatanya pada satu tempat yang rapi.
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 1b1";

        // ====================================================================
        // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
        // ====================================================================
        // Analogi Gen-Z: Bayangkan dua lembar Excel terpisah. Karena Java bersifat
        // statically-typed & homogen (satu wadah array hanya boleh satu tipe data),
        // kita memisahkan "kotak bekal teks" (String[][]) dan "kotak bekal angka" (int[][]).
        // Kelak di Versi 3a (PBO), dua kotak terpisah ini akan disatukan ke dalam
        // satu cetak biru Object agar data satu entitas tidak terbelah lagi.
        String[][] barangString = new String[JUMLAH_BARANG][KOLOM_TEKS]; // Aturan 21: Alokasi matriks teks di Heap via `new`
        int[][] barangInt = new int[JUMLAH_BARANG][KOLOM_ANGKA];         // Aturan 21: Alokasi matriks angka di Heap via `new`

        // ====================================================================
        // 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS][KOLOM])
        // ====================================================================
        // --- Baris 0: Beras Ramos ---
        barangString[0][0] = "Beras Ramos";
        barangString[0][1] = "Maknyuss";
        barangString[0][2] = "Sembako";
        barangInt[0][0]    = 75000;

        // --- Baris 1: Gula Pasir Putih ---
        barangString[1][0] = "Gula Pasir Putih";
        barangString[1][1] = "Gulaku";
        barangString[1][2] = "Sembako";
        barangInt[1][0]    = 18000;

        // --- Baris 2: Mie Goreng Spesial ---
        barangString[2][0] = "Mie Goreng Spesial";
        barangString[2][1] = "Indomie";
        barangString[2][2] = "Makanan";
        barangInt[2][0]    = 3000;

        // ====================================================================
        // 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
        // ====================================================================
        cetakHeaderIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa);

        System.out.println("\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===");

        // Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
        cetakBarisBarang(1, barangString, barangInt, 0);
        cetakBarisBarang(2, barangString, barangInt, 1);
        cetakBarisBarang(3, barangString, barangInt, 2);

        cetakFooterIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa);
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> JVM memanggil Program_Kasir_1b1.main(String[] args)
            ├──> Inisialisasi 5 konstanta lokal identitas template (Aturan 12)
            ├──> Alokasi 2 matriks 2D di Heap: barangString[3][3] & barangInt[3][1]
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
            ├──> Panggil cetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil cetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil cetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> Akhir method main() ───> [Selesai Eksekusi dengan exit code 0]

 2. CATATAN TEKNIS & ARSITEKTUR MEMORI JAVA (ARRAY OF ARRAYS DI HEAP):
    - Bagaimana cara kerja `String[][]` di JVM dibanding C++?
      Di C++, `string barangString[3][3]` mengalokasikan satu blok memori datar yang
      berurutan (Row-Major Order). Di Java, `new String[3][3]` sebenarnya membuat
      sebuah array luar berisi 3 referensi (baris), di mana masing-masing elemen
      menunjuk ke array 1D tersendiri berukuran 3 kolom di memori Heap ("Array of Arrays").
    - Mengapa seluruh prosedur memakai kata kunci `static`?
      Method `main` di Java bertipe `static` (milik class, bukan milik instans objek).
      Dalam aturan Java, method `static` hanya bisa memanggil prosedur lain secara
      langsung jika prosedur tersebut juga bertanda `static`. Ini adalah jembatan
      pemahaman sebelum mahasiswa melepas `static` saat membuat Object di Versi 3a.
    - Mengapa memakai `String` (S kapital) dan `int` (i kecil)?
      `int` adalah tipe primitif (menyimpan angka langsung), sedangkan `String` adalah
      tipe referensi (Class bawaan dari `java.lang` yang otomatis tersedia tanpa `import`).
    - Jembatan Menuju PBO & Ekosistem JavaFX:
      Variabel identitas, `barangString`, dan `barangInt` hari ini akan berevolusi
      menjadi Atribut/Field milik entitas nyata pada Versi 3a, lalu ditampilkan ke
      tabel visual (`TableView`) pada antarmuka desktop **JavaFX** di Versi 4a.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Tertukar Koordinat `[kolom][baris]` -> `ArrayIndexOutOfBoundsException`:
      Menulis `barangString[2][0]` ketika maksudnya mengakses kolom ke-2 dari baris
      ke-0 (`barangString[0][2]`) akan membaca baris yang keliru, atau langsung memicu
      `ArrayIndexOutOfBoundsException` saat indeks melebihi ukuran baris (misal `[3][0]`).
    - Lupa Alokasi `new` (`NullPointerException`):
      Jika hanya menulis `String[][] barangString;` tanpa `= new String[...][...]`,
      Java akan memicu `NullPointerException` atau gagal kompilasi karena variabel lokal
      belum diinisialisasi.
    - Lupa Menambahkan `static` pada Prosedur Pembantu:
      Menghilangkan `static` pada `cetakBarisBarang` lalu memanggilnya dari `main()`
      akan memicu error kompilasi: `"non-static method cannot be referenced from a static context"`.
    - Nama File Tidak Sama dengan Nama `public class`:
      Di Java, `public class Program_Kasir_1b1` WAJIB disimpan di file bernama persis
      `Program_Kasir_1b1.java` (peka huruf besar-kecil / case-sensitive).
 ============================================================================
*/
