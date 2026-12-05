/**
 * ============================================================================
 * PROGRAM KASIR WARUNG "MAKMUR JAYA" - VERSI 1C12
 * ============================================================================
 * Nama Program   : Program_Kasir_1c12.cs
 * Versi Program  : Versi 1c12 (Normalisasi Huruf / Case-Insensitive Normalization)
 * Paradigma      : Prosedural / Modular (TANPA Loop & TANPA PBO/Objek Domain)
 * Kompatibilitas : C# 5 (.NET Framework 4.8 csc.exe)
 *
 * Evolusi dari Versi Sebelumnya (1c11 -> 1c12):
 * - Pada Versi 1c11, pencocokan kode SKU bersifat kaku (case-sensitive),
 *   sehingga input "b002" gagal menemukan produk "B002".
 * - Pada Versi 1c12, program menerapkan Normalisasi Teks (String Case
 *   Normalization) dengan mengubah seluruh huruf input menjadi KAPITAL
 *   (Uppercase) terlebih dahulu sebelum dievaluasi pada rantai percabangan
 *   `if - else if - else`.
 *
 * Aturan Missing Code (Contoh Dosen Terbatas):
 * - Hanya mendemonstrasikan 3 produk awal (B001, B002, B003) dengan atribut
 *   dasar (Kode, Nama, Merk, Kategori, Harga) tanpa atribut unit kemasan/ukuran
 *   maupun jumlah stok agar dilengkapi mahasiswa pada tugas praktikum.
 *
 * Standar Penamaan Internasional (Naming Conventions C# - Microsoft .NET Guidelines):
 * - Nama class, method/prosedur, dan konstanta menggunakan `PascalCase` pada
 *   standar umum .NET; namun demi konsistensi materi lintas 9 bahasa pada versi
 *   prosedural awal, nama fungsi pembantu (`normalisasiUppercase`, `tampilkanHeader`,
 *   dll.) serta variabel lokal mengikuti `camelCase` dan konstanta dimensi
 *   memakai `UPPER_SNAKE_CASE` (`JUMLAH_BARANG`, `KOLOM_TEKS`, `KOLOM_ANGKA`).
 * - Catatan Kompromi Template Aturan 12 vs Aturan 4.3:
 *   Lima variabel identitas template (`namaPengembang`, `namaMahasiswa`,
 *   `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) dideklarasikan sebagai
 *   `const string` namun tetap memakai `camelCase` demi keseragaman template
 *   watermarking lintas 9 bahasa pemrograman.
 *
 * Catatan Paradigma & Komparasi C++ (Aturan 2 & Aturan 13):
 * - Seperti Java, C# 5 mewajibkan titik masuk `static void Main()` dibungkus di
 *   dalam sebuah `class`, berbeda dengan C++ yang dapat mengeksekusi fungsi
 *   `main()` bebas secara langsung.
 * - Meski ada `class Program_Kasir_1c12`, versi ini BELUM menerapkan PBO murni
 *   (hanya memakai prosedur/fungsi `static` secara prosedural).
 * - Perintah `Console.WriteLine(...)` dan `Console.Write(...)` di C# merupakan
 *   padanan langsung dari `std::cout << ...` di C++.
 * - Istilah saat ini masih "Variabel" dan "Fungsi/Prosedur" (prosedural), yang
 *   kelak bertransformasi menjadi "Atribut/Field" dan "Method" objek di Versi 3a.
 * ============================================================================
 */

using System;    // Namespace inti .NET untuk Console I/O (Console.WriteLine, Console.ReadLine)
using System.IO; // Namespace I/O untuk penanganan pengecualian aliran input (IOException)

class Program_Kasir_1c12
{
    // Fungsi pembantu untuk menormalisasi seluruh huruf string menjadi KAPITAL
    // Di C++ perlu std::transform + std::toupper, di C# cukup panggil .ToUpper()!
    static string normalisasiUppercase(string teksAsli)
    {
        // String di C# bersifat immutable (tidak dapat diubah di tempat), mengembalikan string baru
        return teksAsli.ToUpper();
    }

    // Prosedur untuk mencetak Header identitas & judul aplikasi (Aturan 12)
    static void tampilkanHeader(
        string versiProgram,
        string kelasMahasiswa,
        string npmMahasiswa,
        string namaMahasiswa,
        string namaPengembang
    )
    {
        // Console.WriteLine() bekerja seperti std::cout << "..." << "\n" di C++
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR " + normalisasiUppercase(versiProgram));
        Console.WriteLine("Modul Praktikum : Normalisasi Huruf (Case-Insensitive Normalization)");
        Console.WriteLine("Pengembang Modul: " + namaPengembang);
        Console.WriteLine("======================================================================");
        Console.WriteLine("[IDENTITAS MAHASISWA]");
        Console.WriteLine("Kelas : " + kelasMahasiswa);
        Console.WriteLine("NPM   : " + npmMahasiswa);
        Console.WriteLine("Nama  : " + namaMahasiswa);
        Console.WriteLine("======================================================================");
        Console.WriteLine();
    }

    // Prosedur untuk mencetak katalog 3 produk contoh secara manual (tanpa loop)
    static void tampilkanKatalog(string[,] barangTeks, int[,] barangAngka)
    {
        Console.WriteLine("=== [C#] DATA BARANG WARUNG MAKMUR JAYA ===");
        // Akses indeks matriks 2D persegi panjang [baris, kolom] secara eksplisit tanpa loop
        Console.WriteLine(string.Format(
            "1. [{0}] {1} ({2}) - Rp {3}",
            barangTeks[0, 0], barangTeks[0, 1], barangTeks[0, 2], barangAngka[0, 0]
        ));
        Console.WriteLine(string.Format(
            "2. [{0}] {1} ({2}) - Rp {3}",
            barangTeks[1, 0], barangTeks[1, 1], barangTeks[1, 2], barangAngka[1, 0]
        ));
        Console.WriteLine(string.Format(
            "3. [{0}] {1} ({2}) - Rp {3}",
            barangTeks[2, 0], barangTeks[2, 1], barangTeks[2, 2], barangAngka[2, 0]
        ));
        Console.WriteLine("======================================================================");
        Console.WriteLine();
    }

    // Prosedur untuk mencocokkan kode hasil normalisasi via rantai if - else if - else
    static void prosesPencarianBarang(
        string kodeNormal,
        string[,] barangTeks,
        int[,] barangAngka
    )
    {
        Console.WriteLine("----------------------------------------------------------------------");

        // Operator == pada tipe string di C# otomatis membandingkan isi teks (seperti C++)
        if (kodeNormal == barangTeks[0, 0])
        {
            Console.WriteLine("STATUS: Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK:");
            Console.WriteLine("- Kode     : " + barangTeks[0, 0]);
            Console.WriteLine("- Nama     : " + barangTeks[0, 1] + " (" + barangTeks[0, 2] + ")");
            Console.WriteLine("- Kategori : " + barangTeks[0, 3]);
            Console.WriteLine("- Harga    : Rp " + barangAngka[0, 0]);
        }
        else if (kodeNormal == barangTeks[1, 0])
        {
            Console.WriteLine("STATUS: Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK:");
            Console.WriteLine("- Kode     : " + barangTeks[1, 0]);
            Console.WriteLine("- Nama     : " + barangTeks[1, 1] + " (" + barangTeks[1, 2] + ")");
            Console.WriteLine("- Kategori : " + barangTeks[1, 3]);
            Console.WriteLine("- Harga    : Rp " + barangAngka[1, 0]);
        }
        else if (kodeNormal == barangTeks[2, 0])
        {
            Console.WriteLine("STATUS: Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK:");
            Console.WriteLine("- Kode     : " + barangTeks[2, 0]);
            Console.WriteLine("- Nama     : " + barangTeks[2, 1] + " (" + barangTeks[2, 2] + ")");
            Console.WriteLine("- Kategori : " + barangTeks[2, 3]);
            Console.WriteLine("- Harga    : Rp " + barangAngka[2, 0]);
        }
        else
        {
            Console.WriteLine("STATUS: [GAGAL] Barang TIDAK Ditemukan!");
            Console.WriteLine("Pesan : Kode '" + kodeNormal + "' tidak terdaftar di sistem warung!");
        }
    }

    // Prosedur untuk mencetak Footer verifikasi identitas di akhir eksekusi (Aturan 12)
    static void tampilkanFooter(
        string namaMahasiswa,
        string npmMahasiswa,
        string kelasMahasiswa,
        string namaPengembang,
        string versiProgram
    )
    {
        Console.WriteLine("======================================================================");
        Console.WriteLine("[VERIFIKASI TUGAS MAHASISWA]");
        Console.WriteLine("Program diselesaikan oleh : " + namaMahasiswa);
        Console.WriteLine("NPM                       : " + npmMahasiswa);
        Console.WriteLine("Kelas                     : " + kelasMahasiswa);
        Console.WriteLine("Template Modul Oleh       : " + namaPengembang + " (" + versiProgram + ")");
        Console.WriteLine("======================================================================");
    }

    static void Main()
    {
        // 1. Variabel Identitas Template Wajib (Aturan 12)
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1c12";

        // 2. Deklarasi dimensi matriks inventaris contoh dosen (3 item, tanpa unit/stok)
        const int JUMLAH_BARANG = 3;
        const int KOLOM_TEKS    = 4; // Kolom: [0] Kode, [1] Nama, [2] Merk, [3] Kategori
        const int KOLOM_ANGKA   = 1; // Kolom: [0] Harga

        // Matriks 2D persegi panjang (rectangular array [baris, kolom]) data tekstual
        string[,] barangTeks = new string[JUMLAH_BARANG, KOLOM_TEKS]
        {
            {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"},
            {"B002", "Gula Pasir", "Gulaku", "Sembako"},
            {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}
        };

        // Matriks 2D data numerik harga produk
        int[,] barangAngka = new int[JUMLAH_BARANG, KOLOM_ANGKA]
        {
            {75000},
            {18000},
            {28000}
        };

        // 3. Cetak Header Identitas dan Daftar Katalog Produk
        tampilkanHeader(versiProgram, kelasMahasiswa, npmMahasiswa, namaMahasiswa, namaPengembang);
        tampilkanKatalog(barangTeks, barangAngka);

        // 4. Pembacaan Input Kode SKU dengan perlindungan EOF / stream kosong
        string inputKasir = "";
        Console.Write("INPUT KODE BARANG : ");
        try
        {
            string barisMasukan = Console.ReadLine();
            if (barisMasukan == null)
            {
                // Jika eksekusi non-interaktif (stdin kosong / EOF), jangan crash atau hang
                Console.WriteLine("(Tidak ada input / EOF)");
            }
            else
            {
                inputKasir = barisMasukan.TrimEnd('\r');
            }
        }
        catch (IOException galatIo)
        {
            Console.Error.WriteLine("[ERROR] Gagal membaca input terminal: " + galatIo.Message);
            Environment.Exit(1);
        }

        // 5. Tahap Normalisasi Teks ke Huruf Kapital (Case-Insensitive Normalization)
        string kodeNormal = normalisasiUppercase(inputKasir);
        Console.WriteLine("HASIL NORMALISASI : " + kodeNormal + " (Otomatis dikonversi ke Uppercase)");

        // 6. Pencocokan Kode Ternormalisasi ke Rantai Percabangan if - else if - else
        prosesPencarianBarang(kodeNormal, barangTeks, barangAngka);

        // 7. Cetak Footer Verifikasi Identitas di Akhir Program
        tampilkanFooter(namaMahasiswa, npmMahasiswa, kelasMahasiswa, namaPengembang, versiProgram);
    }
}

/**
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *       |-> Inisialisasi identitas Aturan 12 & matriks 2D (`barangTeks`, `barangAngka`)
 *       |-> `tampilkanHeader(...)` -> cetak judul Warung Makmur Jaya + identitas
 *       |-> `tampilkanKatalog(...)` -> cetak 3 barang contoh (B001, B002, B003)
 *       |-> Baca `inputKasir` via `Console.ReadLine()` (aman terhadap EOF & `\r`)
 *       |-> `kodeNormal = normalisasiUppercase(inputKasir)` -> seragamkan ke KAPITAL
 *       |-> `prosesPencarianBarang(...)` -> cek `if - else if - else` pada `kodeNormal`
 *       |-> `tampilkanFooter(...)` -> cetak verifikasi penutup
 *    [Selesai / Exit Code 0]
 *
 * 2. DEEP-DIVE PUSTAKA PERDANA & MEKANISME MEMORI:
 *    - `string.ToUpper()` di .NET CLR:
 *      Mengembalikan objek `string` BARU di managed heap karena `string` di C#
 *      bersifat *immutable* (tidak dapat diubah di tempat seperti `std::string` di
 *      C++). Oleh karena itu nilai kembaliannya wajib ditampung ke `kodeNormal`.
 *    - Rectangular Array `string[,]` vs Jagged Array `string[][]`:
 *      C# menyediakan array 2D sejati `string[,]` yang menempati blok memori
 *      kontigu (rapat) dan diakses dengan koma `[baris, kolom]`, berbeda dari
 *      C++ `barangTeks[baris][kolom]` maupun Java `String[][]`.
 *    - `Console.ReadLine()` & EOF:
 *      Saat stream masukan berakhir (`EOF`), `Console.ReadLine()` mengembalikan
 *      `null` secara aman tanpa melempar eksepsi.
 *    - Kompatibilitas C# 5:
 *      Seluruh pemformatan teks memakai `string.Format(...)` dan penggabungan `+`
 *      agar lolos kompilasi pada `csc.exe` v4.8 (tanpa interpolasi `$"..."` C# 6).
 *
 * 3. KOMPARASI SINTAKS LINTAS BAHASA (ATURAN 13):
 *    - C++        : `std::cout << ...` | `std::transform(..., ::toupper)` | `barangTeks[i][j]`
 *    - C#         : `Console.WriteLine(...)` | `teks.ToUpper()` | `barangTeks[i, j]`
 *    - Java       : `System.out.println(...)` | `teks.toUpperCase(Locale.ROOT)` | `barangTeks[i][j]`
 *    - Kotlin     : `println(...)` | `teks.uppercase()` | `barangTeks[i][j]`
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menggunakan kurung siku ganda `barangTeks[0][0]` pada tipe `string[,]`,
 *      yang memicu error kompilasi CS0022 pada C#.
 *    - Menggunakan interpolasi string `$"..."` atau `=>` saat kompilasi memakai
 *      compiler legacy `csc.exe` (.NET Framework 4.x / C# 5).
 *    - Memanggil `inputKasir.ToUpper()` tanpa menyimpannya ke variabel baru dan
 *      tetap memeriksa `inputKasir` pada kondisi `if - else if`.
 * ============================================================================
 */
