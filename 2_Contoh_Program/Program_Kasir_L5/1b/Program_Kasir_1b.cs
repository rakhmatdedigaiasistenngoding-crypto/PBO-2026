/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : C# (Target Kompatibilitas Penuh C# 5 / .NET Framework 4.8)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise & Desktop Multiplatform)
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
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS C# / .NET):
 * Mengacu pada Microsoft C# Coding Conventions & .NET Framework Guidelines:
 * 1. PascalCase : Wajib untuk nama Class (`Program_Kasir_1b`, di sini memakai
 *                 underscore demi penamaan file tugas) serta nama Method
 *                 (`Main`, `WriteLine`, `Format`).
 * 2. camelCase  : Wajib untuk variabel lokal & array lokal (`kode`, `nama`,
 *                 `harga`), serta konstanta lokal sesuai konvensi Microsoft
 *                 untuk lokal di dalam method (atau `UPPER_SNAKE_CASE` khusus
 *                 `JUMLAH_BARANG` agar selaras dengan C++/Java).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Konstanta `JUMLAH_BARANG` ditulis memakai `UPPER_SNAKE_CASE` agar konsisten
 * secara lintas bahasa dengan baseline C++, sedangkan lima konstanta identitas
 * template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`,
 * `versiProgram`) memakai `camelCase` sebagai kompromi agar seragam di 9 bahasa.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Klarifikasi Wadah Class vs Paradigma Prosedural:
 *   Berbeda dengan C++ yang mengizinkan `int main()` berdiri langsung tanpa
 *   class, C# (khususnya gaya klasik C# 5 untuk pembelajaran terstruktur)
 *   mewajibkan `static void Main()` berada di dalam sebuah `class`. Meski ada
 *   pembungkus `class Program_Kasir_1b`, logika Versi 1b ini MASIH PROSEDURAL
 *   murni (belum membuat objek/instansiasi Class produk).
 * - Padanan Output: `Console.WriteLine(...)` adalah padanan `cout << ... << "\n"`
 *   di C++. Untuk menyisipkan variabel dan elemen array ke dalam teks secara
 *   kompatibel C# 5, kita memakai `string.Format("...{0}...", arg0)` (bukan
 *   interpolasi `$"..."` yang baru hadir di C# 6).
 * - Variabel Array vs Atribut: Array paralel `kode[]`, `nama[]`, `harga[]`
 *   masih berupa variabel lokal di dalam `Main()`. Pada Versi 3a (PBO), data
 *   tiap barang akan disatukan menjadi "Field/Property" di dalam Class produk.
 * - Method vs Fungsi: `Main()` adalah static method di C#, namun di versi ini
 *   berfungsi sebagai titik masuk prosedural seperti `main()` di C++.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 array inti (`kode`, `nama`, `merk`,
 * `kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * array pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

using System; // Mengimpor namespace System (berisi `Console`, `Environment`) — padanan `#include <iostream>` di C++

class Program_Kasir_1b // Wadah class wajib di C# 5; belum dipakai sebagai objek OOP
{
    static void Main() // Titik masuk utama (entry point) program C# (perhatikan `M` kapital pada `Main`)
    {
        // ====================================================================
        // 1. KONSTANTA KAPASITAS & TEMPLATE IDENTITAS (ATURAN 12)
        // ====================================================================
        // `const` di C# mengunci nilai pada saat kompilasi (compile-time constant), mirip `const` di C++.
        const int JUMLAH_BARANG = 3; // Kapasitas tetap array (3 petak memori: indeks 0, 1, dan 2)

        // Lima konstanta identitas memakai camelCase sesuai kompromi Aturan 12.
        const string namaPengembang = "Rakhmat Dedi G"; // Nama pengembang baseline contoh dosen
        const string namaMahasiswa  = "Budi Santoso";   // Template nama mahasiswa (wajib diganti saat tugas)
        const string npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai watermark keaslian
        const string kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
        const string versiProgram   = "Versi 1b";       // Label versi program yang sedang berjalan

        // ====================================================================
        // 2. DEKLARASI ARRAY 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
        // ====================================================================
        // Di C#, array dibuat dengan kata kunci `new tipe[ukuran]` di memori managed heap.
        // Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
        // Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
        string[] kode     = new string[JUMLAH_BARANG]; // Array 1D string untuk menampung Kode SKU tiap barang
        string[] nama     = new string[JUMLAH_BARANG]; // Array 1D string untuk menampung Nama produk
        string[] merk     = new string[JUMLAH_BARANG]; // Array 1D string untuk menampung Merk dagang
        string[] kategori = new string[JUMLAH_BARANG]; // Array 1D string untuk menampung Kategori produk
        int[]    harga    = new int[JUMLAH_BARANG];    // Array 1D int (Int32) untuk Harga satuan rupiah

        // ====================================================================
        // 3. INISIALISASI ELEMEN ARRAY MANUAL PER INDEKS (ZERO-BASED INDEXING)
        // ====================================================================
        // Sama seperti C++, indeks array di C# SELALU dimulai dari 0, bukan 1.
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
        // `Console.WriteLine()` mencetak teks lalu pindah baris (padanan `cout << ... << "\n"` di C++).
        // `string.Format()` menyisipkan argumen ke placeholder `{0}`, `{1}`, dst. (kompatibel penuh C# 5).
        Console.WriteLine("======================================================================");
        Console.WriteLine(string.Format("WARUNG MAKMUR JAYA - SISTEM KASIR ({0})", versiProgram));
        Console.WriteLine("Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [C#]");
        Console.WriteLine(string.Format("Pengembang      : {0}", namaPengembang));
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("[IDENTITAS MAHASISWA]");
        Console.WriteLine(string.Format("Nama  : {0}", namaMahasiswa));
        Console.WriteLine(string.Format("NPM   : {0}", npmMahasiswa));
        Console.WriteLine(string.Format("Kelas : {0}", kelasMahasiswa));
        Console.WriteLine("======================================================================");
        Console.WriteLine(); // Mencetak 1 baris kosong sebagai pemisah visual sebelum daftar barang

        // ====================================================================
        // 5. CETAK DATA BARANG DARI ARRAY PARALEL (MANUAL TANPA LOOPING)
        // ====================================================================
        // Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
        // per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
        Console.WriteLine("=== [C#] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===");
        Console.WriteLine();

        // Cetak Barang pada Indeks [0]
        Console.WriteLine(string.Format("1. [{0}] {1} ({2})", kode[0], nama[0], merk[0]));
        Console.WriteLine(string.Format("   Kategori : {0}", kategori[0]));
        Console.WriteLine(string.Format("   Harga    : Rp {0}", harga[0]));
        Console.WriteLine();

        // Cetak Barang pada Indeks [1]
        Console.WriteLine(string.Format("2. [{0}] {1} ({2})", kode[1], nama[1], merk[1]));
        Console.WriteLine(string.Format("   Kategori : {0}", kategori[1]));
        Console.WriteLine(string.Format("   Harga    : Rp {0}", harga[1]));
        Console.WriteLine();

        // Cetak Barang pada Indeks [2]
        Console.WriteLine(string.Format("3. [{0}] {1} ({2})", kode[2], nama[2], merk[2]));
        Console.WriteLine(string.Format("   Kategori : {0}", kategori[2]));
        Console.WriteLine(string.Format("   Harga    : Rp {0}", harga[2]));
        Console.WriteLine();

        // ====================================================================
        // 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]");
        Console.WriteLine(string.Format("Versi Program             : {0}", versiProgram));
        Console.WriteLine(string.Format("Pengembang Template       : {0}", namaPengembang));
        Console.WriteLine(string.Format("Diselesaikan oleh (Mhs)   : {0}", namaMahasiswa));
        Console.WriteLine(string.Format("NPM                       : {0}", npmMahasiswa));
        Console.WriteLine(string.Format("Kelas                     : {0}", kelasMahasiswa));
        Console.WriteLine("======================================================================");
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
    [.NET CLR memuat class Program_Kasir_1b dan memanggil static void Main()]
       |
       v
    {{Siapkan const JUMLAH_BARANG = 3 serta 5 const identitas:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Alokasi 5 Array 1D paralel di managed heap via keyword `new`:
      kode[3], nama[3], merk[3], kategori[3] (string[]), dan harga[3] (int[])}}
       |
       v
    [Isi elemen array secara sekuensial untuk indeks [0], [1], dan [2]]
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa via Console.WriteLine + string.Format/]
       |
       v
    [/Cetak manual data Barang indeks [0], [1], dan [2] tanpa perulangan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    ([SELESAI]) -> Program selesai normal dengan exit code 0

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Konsep Baru Perdana: Deklarasi Array C# (`string[] nama = new string[3];`):
      Di C#, tanda kurung siku `[]` WAJIB diletakkan tepat setelah tipe data
      (`string[]`), bukan setelah nama variabel seperti di C++ (`string nama[3]`).
      Saat `new int[3]` dijalankan, CLR (.NET Runtime) mengalokasikan memori di
      managed heap dan otomatis mengisi nilai default `0` untuk `int[]` serta
      `null` untuk `string[]`.
    - Properti `.Length` vs `JUMLAH_BARANG`:
      Setiap array C# merupakan turunan `System.Array` yang memiliki properti
      `.Length` (huruf `L` kapital, contoh: `kode.Length` bernilai `3`), berbeda
      dengan Java yang memakai huruf kecil `.length`.
    - Kompatibilitas C# 5 (`csc.exe` v4.8):
      Program ini sengaja memakai `string.Format("...{0}...", x)` dan menghindari
      fitur C# 6+ seperti string interpolation (`$"..."`) atau expression-bodied
      members (`=>`) agar tetap sukses dikompilasi oleh compiler bawaan Windows
      `.NET Framework 4.8` (`csc.exe`).
    - Pustaka `using System;`:
      Membuka namespace inti `System` agar kelas `Console` bisa dipanggil
      langsung tanpa mengetik `System.Console.WriteLine(...)`.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - IndexOutOfRangeException:
      Seperti Java, runtime .NET memeriksa batas indeks array secara ketat.
      Mengakses `harga[3]` pada array berukuran `3` (indeks sah 0..2) akan
      langsung memicu `System.IndexOutOfRangeException` dan menghentikan program.
    - Salah Meletakkan `[]` Ala C++ (`string kode[3];`):
      Di C#, menulis `string kode[3];` langsung ditolak compiler (syntax error).
      Bentuk yang benar adalah `string[] kode = new string[3];`.
    - Huruf Kecil pada `main()`:
      Di C++, fungsi utama ditulis `main()`, tetapi di C# wajib `Main()`
      dengan huruf `M` kapital! Jika ditulis `main()`, compiler `csc.exe` akan
      gagal dengan error CS5001 (Program does not contain a static 'Main' method).
    - Salah Indeks Placeholder di `string.Format`:
      Placeholder selalu dimulai dari `{0}`, `{1}`, `{2}`. Jika menulis `{1}`
      padahal hanya memberi 1 argumen, program akan melempar `FormatException`.
 ============================================================================
*/
