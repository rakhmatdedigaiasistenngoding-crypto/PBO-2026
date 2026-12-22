/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : Java (OpenJDK 21)
 * Target UI    : JavaFX (Aplikasi Desktop Enterprise & Sistem Kasir POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1B:
 * Pada Versi 1a sebelumnya, kita menyimpan data setiap produk ke dalam variabel
 * tunggal terpisah (nama1, nama2, nama3, dst.). Cara itu bikin kode cepat
 * berantakan kalau jumlah barang bertambah jadi puluhan atau ratusan!
 * Di Versi 1b ini, kita naik level menggunakan struktur data Array 1-Dimensi
 * Paralel (Parallel Arrays) agar data sejenis terkumpul rapi di satu wadah:
 * - Memakai Array 1D paralel: kode[], nama[], merk[], kategori[], harga[].
 * - Pengisian dan pencetakan data masih dilakukan manual per indeks [0], [1],
 *   [2] (BELUM memakai perulangan / looping) agar konsep indeks nol benar-benar
 *   terasa sebelum masuk ke materi loop.
 * - Belum ada Percabangan (if / switch), Input User, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS JAVA):
 * Mengacu pada Oracle Java Code Conventions & Google Java Style Guide:
 * 1. PascalCase       : Wajib untuk nama Class (contoh: `Program_Kasir_1b`,
 *                       di sini memakai underscore hanya demi aturan penamaan
 *                       file tugas Versi 1b; normalnya `ProgramKasir`).
 * 2. camelCase        : Wajib untuk variabel lokal, array lokal, dan nama
 *                       method (contoh: `kode`, `nama`, `harga`, `main`).
 * 3. UPPER_SNAKE_CASE : Wajib untuk konstanta `final` (contoh: `JUMLAH_BARANG`).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut konvensi Java, konstanta `final` ditulis memakai
 * UPPER_SNAKE_CASE (seperti `JUMLAH_BARANG`). Namun, lima konstanta identitas
 * template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`,
 * `versiProgram`) sengaja ditulis memakai `camelCase` sebagai kompromi agar
 * penamaan identitas Aturan 12 seragam di 9 bahasa proyek.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Klarifikasi Wadah Class vs Paradigma Prosedural:
 *   Di C++, fungsi `int main()` bisa berdiri bebas di luar class. Sebaliknya,
 *   Java memaksa seluruh kode berada di dalam `public class Program_Kasir_1b`
 *   karena aturan sintaks compiler `javac`. Meski ada kata kunci `class`,
 *   program Versi 1b ini MASIH BERPARADIGMA PROSEDURAL murni (belum memakai
 *   Class OOP/objek produk; `main` hanya dipakai sebagai titik masuk sekuensial).
 * - Padanan Output: `System.out.println(...)` adalah padanan dari `cout << ... << "\n"`
 *   di C++, sedangkan operator `+` menyambung teks dan nilai array ke String.
 * - Variabel Array vs Atribut: Array paralel `kode[]`, `nama[]`, `harga[]`
 *   masih berupa variabel lokal prosedural di dalam `main`. Pada Versi 3a,
 *   data tiap produk akan disatukan menjadi "Atribut/Field" milik Class produk.
 * - Method vs Fungsi: `main` di Java secara teknis adalah static method milik
 *   class pembungkus, namun di versi ini perannya sama seperti fungsi `main()`
 *   prosedural di C++.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 array inti (`kode`, `nama`, `merk`,
 * `kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * array pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

public class Program_Kasir_1b { // Nama public class di Java wajib sama persis dengan nama file (`Program_Kasir_1b.java`)

    public static void main(String[] args) { // Titik masuk utama (entry point) program Java; JVM mulai mengeksekusi dari sini
        // ====================================================================
        // 1. KONSTANTA KAPASITAS & TEMPLATE IDENTITAS (ATURAN 12)
        // ====================================================================
        // `final` di Java adalah padanan `const` di C++ (nilainya terkunci, tidak bisa diubah lagi).
        final int JUMLAH_BARANG = 3; // Kapasitas tetap array (3 petak memori: indeks 0, 1, dan 2)

        // Lima konstanta identitas memakai camelCase sesuai kompromi Aturan 12.
        final String namaPengembang = "Rakhmat Dedi G"; // Nama pengembang baseline contoh dosen
        final String namaMahasiswa  = "Budi Santoso";   // Template nama mahasiswa (wajib diganti saat tugas)
        final String npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai watermark keaslian
        final String kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
        final String versiProgram   = "Versi 1b";       // Label versi program yang sedang berjalan

        // ====================================================================
        // 2. DEKLARASI ARRAY 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
        // ====================================================================
        // Di Java, array dibuat dengan kata kunci `new TipeData[ukuran]` pada memori heap.
        // Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
        // Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
        String[] kode     = new String[JUMLAH_BARANG]; // Array 1D String untuk menampung Kode SKU tiap barang
        String[] nama     = new String[JUMLAH_BARANG]; // Array 1D String untuk menampung Nama produk
        String[] merk     = new String[JUMLAH_BARANG]; // Array 1D String untuk menampung Merk dagang
        String[] kategori = new String[JUMLAH_BARANG]; // Array 1D String untuk menampung Kategori produk
        int[]    harga    = new int[JUMLAH_BARANG];    // Array 1D int (primitif 32-bit) untuk Harga satuan rupiah

        // ====================================================================
        // 3. INISIALISASI ELEMEN ARRAY MANUAL PER INDEKS (ZERO-BASED INDEXING)
        // ====================================================================
        // Sama seperti C++, indeks array di Java SELALU dimulai dari 0, bukan 1.
        // Jadi kapasitas 3 berarti indeks yang sah hanyalah [0], [1], dan [2].

        // --- Elemen Indeks [0]: Produk ke-1 (Beras Ramos) ---
        kode[0]     = "BRG01";       // Mengisi laci ke-0 pada array `kode`
        nama[0]     = "Beras Ramos"; // Mengisi laci ke-0 pada array `nama`
        merk[0]     = "Maknyuss";    // Mengisi laci ke-0 pada array `merk`
        kategori[0] = "Sembako";     // Mengisi laci ke-0 pada array `kategori`
        harga[0]    = 75000;         // Mengisi laci ke-0 pada array `harga` (Rp 75.000)

        // --- Elemen Indeks [1]: Produk ke-2 (Gula Pasir Putih) ---
        kode[1]     = "BRG02";            // Mengisi laci ke-1 pada array `kode`
        nama[1]     = "Gula Pasir Putih"; // Mengisi laci ke-1 pada array `nama`
        merk[1]     = "Gulaku";           // Mengisi laci ke-1 pada array `merk`
        kategori[1] = "Sembako";          // Mengisi laci ke-1 pada array `kategori`
        harga[1]    = 18000;              // Mengisi laci ke-1 pada array `harga` (Rp 18.000)

        // --- Elemen Indeks [2]: Produk ke-3 (Mie Instan) ---
        kode[2]     = "BRG06";      // Mengisi laci ke-2 pada array `kode`
        nama[2]     = "Mie Instan"; // Mengisi laci ke-2 pada array `nama`
        merk[2]     = "Indomie";    // Mengisi laci ke-2 pada array `merk`
        kategori[2] = "Makanan";    // Mengisi laci ke-2 pada array `kategori`
        harga[2]    = 3000;         // Mengisi laci ke-2 pada array `harga` (Rp 3.000)

        // [Catatan Missing Code]: Array pelengkap (seperti satuan, stok, dan
        // ukuran) sengaja belum dibuat agar menjadi latihan analisis mahasiswa.

        // ====================================================================
        // 4. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
        // ====================================================================
        // `System.out.println()` mencetak teks dan otomatis pindah baris (padanan `cout << ... << "\n"` di C++).
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR (" + versiProgram + ")");
        System.out.println("Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [Java]");
        System.out.println("Pengembang      : " + namaPengembang);
        System.out.println("----------------------------------------------------------------------");
        System.out.println("[IDENTITAS MAHASISWA]");
        System.out.println("Nama  : " + namaMahasiswa);
        System.out.println("NPM   : " + npmMahasiswa);
        System.out.println("Kelas : " + kelasMahasiswa);
        System.out.println("======================================================================");
        System.out.println(); // Mencetak 1 baris kosong sebagai pemisah visual sebelum daftar barang

        // ====================================================================
        // 5. CETAK DATA BARANG DARI ARRAY PARALEL (MANUAL TANPA LOOPING)
        // ====================================================================
        // Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
        // per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
        System.out.println("=== [Java] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===");
        System.out.println();

        // Cetak Barang pada Indeks [0]
        System.out.println("1. [" + kode[0] + "] " + nama[0] + " (" + merk[0] + ")");
        System.out.println("   Kategori : " + kategori[0]);
        System.out.println("   Harga    : Rp " + harga[0]);
        System.out.println();

        // Cetak Barang pada Indeks [1]
        System.out.println("2. [" + kode[1] + "] " + nama[1] + " (" + merk[1] + ")");
        System.out.println("   Kategori : " + kategori[1]);
        System.out.println("   Harga    : Rp " + harga[1]);
        System.out.println();

        // Cetak Barang pada Indeks [2]
        System.out.println("3. [" + kode[2] + "] " + nama[2] + " (" + merk[2] + ")");
        System.out.println("   Kategori : " + kategori[2]);
        System.out.println("   Harga    : Rp " + harga[2]);
        System.out.println();

        // ====================================================================
        // 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]");
        System.out.println("Versi Program             : " + versiProgram);
        System.out.println("Pengembang Template       : " + namaPengembang);
        System.out.println("Diselesaikan oleh (Mhs)   : " + namaMahasiswa);
        System.out.println("NPM                       : " + npmMahasiswa);
        System.out.println("Kelas                     : " + kelasMahasiswa);
        System.out.println("======================================================================");
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [JVM memuat public class Program_Kasir_1b dan memanggil main(String[] args)]
       |
       v
    {{Siapkan konstanta final JUMLAH_BARANG = 3 serta 5 konstanta identitas:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Alokasi 5 Array 1D paralel di memori heap via keyword `new`:
      kode[3], nama[3], merk[3], kategori[3] (String[]), dan harga[3] (int[])}}
       |
       v
    [Isi elemen array secara sekuensial untuk indeks [0], [1], dan [2]]
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa via System.out.println/]
       |
       v
    [/Cetak manual data Barang indeks [0], [1], dan [2] tanpa perulangan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    ([SELESAI]) -> JVM berhenti normal dengan exit code 0

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Konsep Baru Perdana: Deklarasi Array Java (`Tipe[] nama = new Tipe[n]`):
      Berbeda dengan C++ (`string nama[3];`) yang mengalokasikan array statis
      langsung di stack, di Java setiap array adalah objek yang dialokasikan di
      memori Heap melalui kata kunci `new`.
      * Pada `new int[3]`, Java otomatis mengisi semua elemen dengan nilai
        default `0`.
      * Pada `new String[3]`, Java otomatis mengisi semua elemen dengan nilai
        default `null` sampai kita mengisinya secara eksplisit (`kode[0] = "BRG01"`).
    - Penempatan Tanda Kurung Siku (`String[] kode` vs `String kode[]`):
      Java memperbolehkan keduanya, tetapi standar resmi Oracle & industri
      mewajibkan `String[] kode` (kurung siku menempel pada tipe data) agar
      terbaca jelas bahwa tipe variabel tersebut adalah "Array of String".
    - Mengapa Tidak Ada `import` di Versi 1b?:
      Pustaka inti `java.lang.*` (yang berisi `System` dan `String`) otomatis
      diimpor oleh compiler `javac`, berbeda dengan C++ yang mewajibkan
      `#include <iostream>` dan `#include <string>`.
    - Properti `.length` (Sekilas Info):
      Setiap array Java menyimpan panjangnya di properti `.length` (tanpa tanda
      kurung, misalnya `kode.length` bernilai `3`), yang nanti sangat berguna
      saat masuk ke materi perulangan (`for` loop) di Versi 1d10.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - ArrayIndexOutOfBoundsException:
      Berbeda dengan C++ yang bisa mengalami Undefined Behavior diam-diam saat
      mengakses indeks di luar batas, JVM Java melakukan *bounds checking* ketat
      saat runtime. Mengakses `harga[3]` pada array berkapasitas `3` langsung
      menghentikan program dengan `ArrayIndexOutOfBoundsException`.
    - NullPointerException Saat Lupa Mengisi Elemen:
      Jika `nama[2]` belum diisi (`null`) lalu dipanggil method String seperti
      `nama[2].length()`, program akan crash dengan `NullPointerException`.
    - Nama Class Tidak Sama dengan Nama File:
      `public class Program_Kasir_1b` HARUS disimpan di `Program_Kasir_1b.java`.
      Jika nama file diubah (misal ditambah NPM saat tugas), nama `public class`
      di dalam kode wajib ikut disesuaikan!
    - Memakai `const` Alih-alih `final`:
      Kata kunci `const` memang dicadangkan oleh Java, tetapi tidak dipakai!
      Untuk membuat konstanta di Java, gunakan `final`.
 ============================================================================
*/
