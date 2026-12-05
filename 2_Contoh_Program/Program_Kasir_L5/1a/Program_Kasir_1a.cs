/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1a (Prototype Variabel Tunggal Sekuensial)
 * Bahasa       : C# (C# 5 / .NET Framework 4.8 `csc.exe`)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Desktop & Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1A:
 * Ini adalah titik start paling dasar (level 0 menuju PBO) untuk belajar
 * bagaimana komputer menyimpan dan menampilkan data menggunakan variabel
 * tunggal secara sekuensial (berurutan dari atas ke bawah).
 * - Belum ada Array / List.
 * - Belum ada Percabangan (if / switch).
 * - Belum ada Perulangan (for / while / do-while).
 * - Belum ada method tambahan, File I/O, maupun Class model OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS C# / .NET):
 * Mengacu pada Microsoft .NET C# Coding Conventions:
 * 1. PascalCase       : Wajib dipakai untuk nama Class, Namespace, dan Method
 *                       (contoh: `Program_Kasir_1a`, `Main`, `WriteLine`).
 *                       Perhatikan `Main()` di C# diawali huruf `M` kapital!
 * 2. camelCase        : Dipakai untuk variabel lokal & parameter method
 *                       (contoh: `nama1`, `harga1`, `merk2`).
 * 3. PascalCase / UPPER_SNAKE_CASE : Menurut panduan Microsoft, konstanta
 *                       `const` lazim memakai `PascalCase` (misal: `MaxItem`),
 *                       meski sebagian tim juga memakai `UPPER_SNAKE_CASE`.
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut Microsoft Guidelines, konstanta (`const`) di C# lazim
 * ditulis dengan PascalCase (misal: `NamaPengembang`). Namun, pada program ini
 * variabel identitas template (`namaPengembang`, `namaMahasiswa`,
 * `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) sengaja ditulis memakai
 * `camelCase` sebagai kompromi agar selaras dan konsisten dengan Aturan 12
 * lintas seluruh bahasa pemrograman (C++, Java, Python, JS, TS, PHP, C#,
 * Kotlin, dan Dart).
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - `using System;` vs `#include <iostream>`: Di C#, perintah `using System;`
 *   berfungsi mirip `#include <iostream>` + `using namespace std;` di C++,
 *   yaitu membuka akses langsung ke class dasar .NET seperti `Console`.
 * - Pembungkus Class vs Prosedural Bebas: Seperti Java (dan berbeda dari C++),
 *   C# 5 mewajibkan titik masuk `static void Main()` berada di dalam sebuah
 *   `class` (`class Program_Kasir_1a`), meskipun alur di dalamnya masih murni
 *   prosedural sekuensial dan belum menggunakan objek OOP.
 * - Output Terminal & Pemformatan C# 5: `Console.WriteLine(...)` adalah
 *   padanan dari `cout << ... << "\n"` di C++. Karena target compiler adalah
 *   C# 5 (`csc.exe` v4.8), kita memakai `string.Format("{0}", ...)` atau
 *   operator `+` (bukan sintaks `$"..."` yang baru ada di C# 6).
 * - Tipe Data: C# bersifat statically-typed seperti C++. Kata kunci `string`
 *   (huruf `s` kecil) adalah alias dari `System.String`, dan `int` adalah
 *   alias dari `System.Int32`.
 * - Variabel vs Atribut & Fungsi vs Method: Pada Versi 1a ini, `nama1`, `harga1`,
 *   dsb masih berstatus "Variabel" lokal di dalam `Main()`. Nanti di Versi 3a
 *   (PBO), data tersebut menjadi "Atribut" (Field/Property) di dalam Class
 *   produk, dan `Main()` resmi disebut "Method" karena menempel pada Class.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Program contoh dosen ini sengaja dibatasi hanya memuat 3 barang contoh
 * (Beras Ramos, Minyak Goreng, Mie Instan) dengan 4 atribut inti per barang
 * (`nama`, `merk`, `kategori`, `harga`). Atribut pelengkap seperti satuan,
 * stok, dan ukuran sengaja DIHILANGKAN agar mahasiswa berlatih menganalisis
 * kebutuhan data, memilih tipe data yang tepat, serta melengkapinya dengan
 * penamaan variabel unik berakhiran NPM pada tugas mandiri.
 */

using System; // Catatan First-Introduction (Aturan 21): Membuka namespace `System` agar class `Console` dan `Environment` bisa dipanggil langsung

class Program_Kasir_1a // Di C# 5, seluruh kode harus berada di dalam wadah `class`; belum berarti kita sudah memakai OOP murni
{
    // Titik masuk utama (entry point) program C#; huruf `M` pada `Main` wajib kapital (PascalCase)
    static void Main()
    {
        // ====================================================================
        // 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
        // ====================================================================
        // Kata kunci `const` di C# membuat nilai variabel bersifat read-only pada waktu kompilasi (mirip `const` di C++).
        const string namaPengembang = "Rakhmat Dedi G"; // Identitas pengembang template/baseline dosen
        const string namaMahasiswa  = "Budi Santoso";   // Template nama lengkap mahasiswa (wajib diganti saat tugas)
        const string npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai penanda keaslian karya
        const string kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
        const string versiProgram   = "Versi 1a";       // Label versi program yang sedang dieksekusi

        // ====================================================================
        // 2. DEKLARASI & INISIALISASI DATA BARANG (VARIABEL TUNGGAL SEKUENSIAL)
        // ====================================================================
        // Karena belum memakai Array maupun Class OOP, setiap data barang harus
        // disiapkan satu per satu seperti mengisi laci terpisah di memori RAM.

        // --- Barang 1: Beras Ramos ---
        string nama1     = "Beras Ramos"; // `string` (huruf kecil) menyimpan teks; padanan `std::string` di C++
        string merk1     = "Maknyuss";    // Menyimpan teks merk dagang produk ke-1
        string kategori1 = "Sembako";     // Menyimpan kategori produk ke-1
        int    harga1    = 75000;         // Tipe `int` (System.Int32) pas untuk harga rupiah bulat (Rp 75.000)

        // --- Barang 2: Minyak Goreng ---
        string nama2     = "Minyak Goreng"; // Variabel mandiri terpisah untuk nama produk ke-2
        string merk2     = "Bimoli";        // Merk dagang produk ke-2
        string kategori2 = "Sembako";       // Kategori produk ke-2
        int    harga2    = 18000;           // Harga produk ke-2 dalam satuan rupiah (Rp 18.000)

        // --- Barang 3: Mie Instan ---
        string nama3     = "Mie Instan"; // Variabel mandiri terpisah untuk nama produk ke-3
        string merk3     = "Indomie";    // Merk dagang produk ke-3
        string kategori3 = "Makanan";    // Kategori produk ke-3
        int    harga3    = 3000;         // Harga produk ke-3 dalam satuan rupiah (Rp 3.000)

        // [Catatan Missing Code]: Variabel satuan, stok, dan ukuran sengaja belum
        // dibuat di contoh dosen agar menjadi tantangan analisis bagi mahasiswa.

        // ====================================================================
        // 3. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
        // ====================================================================
        // `Console.WriteLine()` mencetak teks lalu pindah baris (padanan `cout << ... << "\n"` di C++).
        // `string.Format()` menyisipkan argumen berurutan ke placeholder `{0}`, `{1}`, dst. (kompatibel penuh C# 5).
        Console.WriteLine("======================================================================");
        Console.WriteLine(string.Format("WARUNG MAKMUR JAYA - SISTEM KASIR ({0})", versiProgram));
        Console.WriteLine("Modul Praktikum : Variabel Tunggal Sekuensial Primitif [C#]");
        Console.WriteLine(string.Format("Pengembang      : {0}", namaPengembang));
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("[IDENTITAS MAHASISWA]");
        Console.WriteLine(string.Format("Nama  : {0}", namaMahasiswa));
        Console.WriteLine(string.Format("NPM   : {0}", npmMahasiswa));
        Console.WriteLine(string.Format("Kelas : {0}", kelasMahasiswa));
        Console.WriteLine("======================================================================");
        Console.WriteLine(); // Mencetak 1 baris kosong sebagai pemisah visual

        // ====================================================================
        // 4. CETAK DAFTAR DATA BARANG SECARA SEKUENSIAL (TANPA LOOP)
        // ====================================================================
        // Karena belum belajar perulangan (for/while), tiap barang dicetak manual satu per satu.
        Console.WriteLine("=== [C#] DATA BARANG WARUNG MAKMUR JAYA ===");
        Console.WriteLine();

        // Cetak Barang 1
        Console.WriteLine(string.Format("1. {0} ({1})", nama1, merk1));
        Console.WriteLine(string.Format("   Kategori : {0}", kategori1));
        Console.WriteLine(string.Format("   Harga    : Rp {0}", harga1));
        Console.WriteLine();

        // Cetak Barang 2
        Console.WriteLine(string.Format("2. {0} ({1})", nama2, merk2));
        Console.WriteLine(string.Format("   Kategori : {0}", kategori2));
        Console.WriteLine(string.Format("   Harga    : Rp {0}", harga2));
        Console.WriteLine();

        // Cetak Barang 3
        Console.WriteLine(string.Format("3. {0} ({1})", nama3, merk3));
        Console.WriteLine(string.Format("   Kategori : {0}", kategori3));
        Console.WriteLine(string.Format("   Harga    : Rp {0}", harga3));
        Console.WriteLine();

        // ====================================================================
        // 5. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]");
        Console.WriteLine(string.Format("Versi Program             : {0}", versiProgram));
        Console.WriteLine(string.Format("Pengembang Template       : {0}", namaPengembang));
        Console.WriteLine(string.Format("Diselesaikan oleh (Mhs)   : {0}", namaMahasiswa));
        Console.WriteLine(string.Format("NPM                       : {0}", npmMahasiswa));
        Console.WriteLine(string.Format("Kelas                     : {0}", kelasMahasiswa));
        Console.WriteLine("======================================================================");

        // Method `Main()` bertipe `void`, sehingga saat selesai dijalankan runtime
        // .NET otomatis mengembalikan exit code 0 ke Sistem Operasi. Untuk keluar
        // paksa saat error fatal di versi lanjut, C# memakai `Environment.Exit(1);`.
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
    [CLR .NET memuat class Program_Kasir_1a dan menjalankan static void Main()]
       |
       v
    {{Siapkan konstanta identitas Aturan 12:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Alokasi memori & inisialisasi 3 set variabel tunggal sekuensial:
      Barang 1 (nama1..harga1), Barang 2 (nama2..harga2), Barang 3 (nama3..harga3)}}
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via Console.WriteLine/]
       |
       v
    [/Cetak rincian Barang 1, Barang 2, dan Barang 3 secara berurutan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [Main() selesai -> CLR mengembalikan exit code 0 ke Sistem Operasi]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - `using System;` & Arsitektur CLR (.NET Framework 4.8):
      Mirip dengan peran `#include` + `using namespace` di C++, direktif
      `using System;` mengimpor namespace inti .NET sehingga kita cukup menulis
      `Console.WriteLine(...)` (bukan `System.Console.WriteLine(...)`). Compiler
      `csc.exe` mengompilasi file `.cs` menjadi berkas `.exe` berisi MSIL
      (Microsoft Intermediate Language) yang dijalankan oleh CLR (Common
      Language Runtime).
    - Mengapa `string.Format("{0}", ...)` dan Bukan `$"..."` (C# 5 Compatibility):
      Compiler bawaan Windows (`csc.exe` v4.8) mendukung standar bahasa hingga
      C# 5. Fitur String Interpolation (`$"..."`) serta expression-bodied
      member (`=>`) baru diperkenalkan di C# 6+, sehingga akan memicu error
      kompilasi pada `csc.exe` v4.8. Penggunaan `string.Format("{0} ({1})", a, b)`
      atau penggabungan `+` dijamin 100% kompatibel di C# 5 maupun .NET modern.
      Untuk skenario I/O berkas di versi lanjut (Versi 2b+), penulisan UTF-8
      bebas 3-byte BOM pada C# menggunakan `new System.Text.UTF8Encoding(false)`.
    - `const string` vs `final` (Java) & `const` (C++):
      Di C#, `const` hanya boleh diisi nilai yang sudah pasti saat kompilasi
      (seperti literal teks `"Versi 1a"` atau angka), dan nilainya ditanam
      langsung oleh compiler. Untuk keluar dengan status gagal fatal pada versi
      lanjut, C# menggunakan `Environment.Exit(1);` (setara `return 1;` di C++).
    - Kompromi Penamaan `const` Identitas (Aturan 12 vs Aturan 4.3):
      Konstanta C# menurut panduan Microsoft lazim memakai `PascalCase`, tetapi
      kelima konstanta identitas di program ini memakai `camelCase` agar
      seragam dengan Aturan 12 di seluruh 9 bahasa proyek PBO 2026.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis `static void main()` dengan `m` huruf kecil (kebiasaan C++/Java):
      C# bersifat case-sensitive dan mewajibkan `Main` berhuruf `M` kapital,
      jika salah akan memicu error CS5001 (`Program does not contain a static
      'Main' method suitable for an entry point`).
    - Memakai fitur C# 6+ seperti `$"Rp {harga1}"` atau `out int x` saat
      mengompilasi dengan `csc.exe` v4.8 (C# 5): akan gagal kompilasi CS1056/CS8026.
    - Salah indeks placeholder pada `string.Format`: placeholder harus mulai
      dari `{0}`, `{1}`, `{2}`, dan jumlah argumen di belakangnya minimal harus
      mencapai indeks tertinggi yang dipakai (jika tidak, terjadi `FormatException`).
    - Lupa titik koma (`;`) atau tertukar kutip tunggal `'...'` (khusus 1 `char`)
      dengan kutip ganda `"..."` (khusus `string`).
 ============================================================================
*/
