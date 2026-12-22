/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi C#
 * Bahasa       : C# 5 (.NET Framework 4.8 csc.exe - Komparasi Sintaks Baseline C++)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise Software & Desktop Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya naik level untuk melayani
 * TRANSAKSI JAMAK (Multi-Item Shopping Cart) memakai ALOKASI SLOT STATIS
 * (Slot Belanja 1 dan Slot Belanja 2) tanpa perulangan.
 *
 * 💡 MENGAPA MENGGUNAKAN SLOT STATIS TANPA LOOP?
 * Materi Perulangan (Looping: for/while/do-while) baru akan dipelajari di
 * Seri 1d. Tanpa looping, cara menampung lebih dari 1 barang dalam satu struk
 * adalah menyiapkan beberapa wadah variabel terpisah (Slot 1 & Slot 2), lalu
 * memproses pencocokan kode dan perkalian subtotalnya secara berurutan.
 * Pendekatan ini sengaja dibuat agar kamu merasakan langsung betapa repotnya
 * menyalin logika yang sama berkali-kali—supaya nanti di Seri 1d kamu makin
 * paham mengapa looping itu penyelamat hidup programmer!
 *
 * 💡 FORMULA BISNIS VERSI 1c30:
 * 1. Subtotal Slot = Jumlah Beli (qty) * Harga Satuan (harga)
 * 2. Total Tagihan = subtotal1 + subtotal2
 *
 * 💡 STRUKTUR DATA & PARADIGMA (PROSEDURAL TANPA OOP & TANPA LOOP):
 * - Tetap memakai matriks 2D homogen dari Versi 1b1:
 *   * string[,] barangString (3x4) : Matriks teks [Kode, Nama, Merk, Kategori]
 *   * int[,] barangInt (3x1)       : Matriks angka [Harga]
 * - Berbeda dengan C++ yang bisa menulis `int main()` langsung, C# mewajibkan
 *   titik masuk `static void Main()` berada di dalam wadah `class Program_Kasir_1c30`.
 *   Meski memakai kata kunci `class`, program ini MASIH PROSEDURAL MURNI (belum
 *   membuat objek/OOP).
 * - Pencocokan Kode Barang menggunakan `if - else if - else` dengan operator `==`
 *   (di C#, `string` mendukung `==` untuk membandingkan isi teks seperti C++).
 * - Kompatibilitas C# 5: Pemformatan string memakai penggabungan `+` atau
 *   `string.Format(...)`, bukan fitur C# 6+ seperti interpolasi string.
 * - Aturan 13 (Transisi Terminologi Menuju PBO):
 *   Variabel lokal seperti `nama1` atau `harga1` di sini masih berdiri sendiri
 *   secara prosedural; nanti di Seri 3a variabel semacam ini akan dibungkus
 *   menjadi *Atribut / Property* milik sebuah objek.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - MICROSOFT .NET GUIDELINES):
 * 1. Nama File & Class: PascalCase (secara resmi .NET memakai PascalCase tanpa
 *                       underscore, namun untuk proyek modul kasus ini disepakati
 *                       format Program_Kasir_1c30.cs agar seragam lintas bahasa).
 * 2. Method           : PascalCase (contoh: `Main()`, `WriteLine()`, `Format()`),
 *                       berbeda dari Java/Kotlin yang memakai `camelCase` (`main()`).
 * 3. Variabel Lokal   : camelCase (contoh: barangString, pilihanKode1, totalTagihan).
 * 4. Konstanta        : Menurut Microsoft .NET Guidelines (Aturan 4.3), konstanta
 *                       (`const`) lazimnya memakai PascalCase (misal: MaxItem).
 *                       Namun khusus 5 variabel identitas template Aturan 12
 *                       (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa,
 *                       versiProgram), penamaan sengaja dikompromikan ke camelCase
 *                       agar seragam di seluruh template tugas mahasiswa lintas bahasa.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 */

using System; // Mengimpor namespace System (berisi kelas Console dan Environment; padanan `#include <iostream>` di C++)

class Program_Kasir_1c30 { // Wadah wajib sintaks C# (masih prosedural murni, belum OOP; di C++ cukup `int main()`)

    // Method `Main` berhuruf kapital awal (PascalCase) adalah titik masuk program C#.
    // Jika suatu saat perlu berhenti dengan kode error fatal, gunakan `Environment.Exit(1)`.
    static void Main() {
        // ========================================================================
        // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
        // ========================================================================
        // Kata kunci `const` di C# mengunci nilai literal string pada waktu kompilasi
        // (padanan `const string` di C++). Kompromi Aturan 12 vs 4.3: pakai camelCase.
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1c30";

        // ========================================================================
        // 2. HEADER TERMINAL (AWAL EKSEKUSI)
        // ========================================================================
        // `Console.WriteLine(...)` adalah padanan langsung dari `cout << ... << endl` di C++.
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        Console.WriteLine("Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal");
        Console.WriteLine("======================================================================");
        Console.WriteLine("[IDENTITAS PENGEMBANG & MAHASISWA]");
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Nama       : " + namaMahasiswa);
        Console.WriteLine("======================================================================");

        // ========================================================================
        // 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
        // ========================================================================
        // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
        // Di C#, array 2D persegi panjang (rectangular array) memakai tanda koma `[,]`.
        string[,] barangString = new string[3, 4] {
            { "B001", "Beras Maknyuss", "Maknyuss", "Sembako" },
            { "B002", "Gula Pasir", "Gulaku", "Sembako" },
            { "B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako" }
        };

        // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
        int[,] barangInt = new int[3, 1] {
            { 75000 },
            { 18000 },
            { 28000 }
        };

        // ========================================================================
        // 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
        // ========================================================================
        // Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
        // Memakai `string.Format` atau operator `+` agar 100% kompatibel dengan compiler C# 5.
        Console.WriteLine("\nDAFTAR PRODUK PILIHAN DI ETALASE:");
        Console.WriteLine(string.Format("1. [{0}] {1} ({2}) - Rp {3}",
            barangString[0, 0], barangString[0, 1], barangString[0, 2], barangInt[0, 0]));
        Console.WriteLine(string.Format("2. [{0}] {1} ({2}) - Rp {3}",
            barangString[1, 0], barangString[1, 1], barangString[1, 2], barangInt[1, 0]));
        Console.WriteLine(string.Format("3. [{0}] {1} ({2}) - Rp {3}",
            barangString[2, 0], barangString[2, 1], barangString[2, 2], barangInt[2, 0]));
        Console.WriteLine("======================================================================");

        // ========================================================================
        // 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
        // ========================================================================
        Console.WriteLine("\n[MEMULAI PENGISIAN KERANJANG BELANJA]");

        // ------------------------------------------------------------------------
        // --- SLOT BELANJA 1 ---
        // ------------------------------------------------------------------------
        string pilihanKode1 = "B001"; // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
        int qty1 = 2;                 // Simulasi jumlah beli = 2

        // Variabel penampung data Slot 1 (diinisialisasi awal agar aman dari galat CS0165)
        string nama1 = "Barang Tidak Ditemukan";
        string merk1 = "-";
        int harga1 = 0;
        int subtotal1 = 0;

        // Pencocokan kode barang Slot 1 memakai rantai percabangan if-else if.
        // Komparasi C++: Akses elemen 2D di C# memakai `[baris, kolom]` bukan `[baris][kolom]`.
        if (pilihanKode1 == barangString[0, 0]) {
            nama1 = barangString[0, 1];
            merk1 = barangString[0, 2];
            harga1 = barangInt[0, 0];
        } else if (pilihanKode1 == barangString[1, 0]) {
            nama1 = barangString[1, 1];
            merk1 = barangString[1, 2];
            harga1 = barangInt[1, 0];
        } else if (pilihanKode1 == barangString[2, 0]) {
            nama1 = barangString[2, 1];
            merk1 = barangString[2, 2];
            harga1 = barangInt[2, 0];
        } else {
            // Jalur pengaman defensif jika kode produk tidak terdaftar di katalog
            nama1 = "Barang Tidak Ditemukan";
            merk1 = "-";
            harga1 = 0;
        }

        // Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
        if (qty1 > 0) {
            subtotal1 = qty1 * harga1;
        }

        Console.WriteLine("--- Slot Belanja 1 Ditambahkan ---");
        Console.WriteLine("Item      : [" + pilihanKode1 + "] " + nama1 + " (" + merk1 + ")");
        Console.WriteLine("Harga     : Rp " + harga1);
        Console.WriteLine("Kuantitas : " + qty1);
        Console.WriteLine("Subtotal  : Rp " + subtotal1);

        // ------------------------------------------------------------------------
        // --- SLOT BELANJA 2 ---
        // ------------------------------------------------------------------------
        string pilihanKode2 = "B002"; // Simulasi kasir memilih Kode B002 (Gula Pasir)
        int qty2 = 3;                 // Simulasi jumlah beli = 3

        // Variabel penampung data Slot 2
        string nama2 = "Barang Tidak Ditemukan";
        string merk2 = "-";
        int harga2 = 0;
        int subtotal2 = 0;

        // Pencocokan kode barang Slot 2 (salinan logika yang sama untuk slot berbeda)
        if (pilihanKode2 == barangString[0, 0]) {
            nama2 = barangString[0, 1];
            merk2 = barangString[0, 2];
            harga2 = barangInt[0, 0];
        } else if (pilihanKode2 == barangString[1, 0]) {
            nama2 = barangString[1, 1];
            merk2 = barangString[1, 2];
            harga2 = barangInt[1, 0];
        } else if (pilihanKode2 == barangString[2, 0]) {
            nama2 = barangString[2, 1];
            merk2 = barangString[2, 2];
            harga2 = barangInt[2, 0];
        } else {
            nama2 = "Barang Tidak Ditemukan";
            merk2 = "-";
            harga2 = 0;
        }

        // Hitung subtotal Slot 2
        if (qty2 > 0) {
            subtotal2 = qty2 * harga2;
        }

        Console.WriteLine("\n--- Slot Belanja 2 Ditambahkan ---");
        Console.WriteLine("Item      : [" + pilihanKode2 + "] " + nama2 + " (" + merk2 + ")");
        Console.WriteLine("Harga     : Rp " + harga2);
        Console.WriteLine("Kuantitas : " + qty2);
        Console.WriteLine("Subtotal  : Rp " + subtotal2);

        // ========================================================================
        // 6. AKUMULASI GRAND TOTAL BELANJA
        // ========================================================================
        int totalTagihan = subtotal1 + subtotal2;

        // ========================================================================
        // 7. CETAK STRUK BELANJA KASIR TERPADU
        // ========================================================================
        Console.WriteLine("\n======================================================================");
        Console.WriteLine("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ");
        Console.WriteLine("======================================================================");
        Console.WriteLine("Kasir : " + namaPengembang);
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("1. " + nama1 + " (" + merk1 + ")");
        Console.WriteLine("   " + qty1 + " x Rp " + harga1 + " = Rp " + subtotal1);
        Console.WriteLine("2. " + nama2 + " (" + merk2 + ")");
        Console.WriteLine("   " + qty2 + " x Rp " + harga2 + " = Rp " + subtotal2);
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("TOTAL TAGIHAN KESELURUHAN : Rp " + totalTagihan);
        Console.WriteLine("======================================================================");
        Console.WriteLine("Terima kasih telah berbelanja di Warung Makmur Jaya!");

        // ========================================================================
        // 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
        // ========================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("[VERIFIKASI TUGAS & IDENTITAS]");
        Console.WriteLine("Versi Program             : " + versiProgram);
        Console.WriteLine("Pengembang Template       : " + namaPengembang);
        Console.WriteLine("Program diselesaikan oleh : " + namaMahasiswa);
        Console.WriteLine("NPM                       : " + npmMahasiswa);
        Console.WriteLine("Kelas                     : " + kelasMahasiswa);
        Console.WriteLine("======================================================================");
        // Method `Main` bertipe `void` selesai dengan exit code 0 secara otomatis.
        // Bila terjadi error fatal (misal pada skenario File I/O di Seri 2b), gunakan
        // `Environment.Exit(1);` dan `new System.Text.UTF8Encoding(false)` agar file bebas BOM.
    }
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai static void Main()]
      ├──> Inisialisasi const string identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi matriks string[,] barangString & int[,] barangInt
      ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
      ├──> [Slot 1] Cocokkan kode "B001" via == ──► subtotal1 = 2 * 75000 = 150000
      ├──> [Slot 2] Cocokkan kode "B002" via == ──► subtotal2 = 3 * 18000 = 54000
      ├──> [Total] Akumulasi Grand Total: totalTagihan = 150000 + 54000 = 204000
      ├──> Cetak Struk Transaksi Belanja Warung Makmur Jaya
      ├──> Cetak Footer Verifikasi Tugas & Identitas (Aturan 12)
      └──> [Selesai normal dengan exit code 0]

 2. BEDAH MENDALAM PUSTAKA & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `using System;` (Padanan `#include <iostream>` & `using namespace std;`):
      Membuka akses langsung ke kelas inti .NET seperti `Console`, `String`, dan
      `Environment` tanpa harus menuliskan prefix `System.Console.WriteLine(...)`.
    - Matriks Persegi Panjang `string[,]` vs Jagged Array `string[][]`:
      Di C++ (`string a[3][4]`) dan C# (`string[,] a`), seluruh baris dialokasikan
      sebagai satu blok memori persegi panjang yang rata (*contiguous rectangular
      array*), diakses dengan `barangString[baris, kolom]`. Ini berbeda dengan
      Java/Kotlin (`String[][]`) yang sebenarnya berupa array dari array (*jagged*).
    - Mengapa Memakai `+` dan `string.Format(...)` di C# 5?
      Kompilator `csc.exe` bawaan .NET Framework 4.8 hanya mendukung spesifikasi
      bahasa hingga C# 5. Fitur interpolasi string (`$"..."`), expression body (`=>`),
      dan deklarasi `out` sebaris baru hadir di C# 6/7 ke atas sehingga akan gagal
      kompilasi di C# 5. Pemakaian `string.Format("{0}", x)` dan `+` menjamin kode
      berjalan mulus di lingkungan .NET 4.8 maupun .NET modern.
    - Alokasi Slot Statis vs Duplikasi Kode:
      Blok Slot 1 dan Slot 2 memiliki struktur percabangan kembar. Jika toko harus
      melayani 10 slot, menyalin kode secara manual sangat rawan bug. Itulah sebabnya
      Seri 1d memperkenalkan perulangan dan Seri 2a memperkenalkan fungsi/prosedur
      (prinsip DRY - Don't Repeat Yourself).

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Struktur File     : C++ `int main()` bebas tanpa class; C# & Java wajib
                          membungkus `Main()` / `main()` di dalam `class`.
    - Penamaan Entry    : C++ `main()`, Java `main()`, Kotlin `main()`, sedangkan C#
                          memakai huruf kapital awal `Main()` (PascalCase).
    - Akses Matriks 2D  : C++ `barangString[0][0]` $\rightarrow$ C# `barangString[0, 0]`.
    - Perbandingan Teks : C# `==` pada `string` membandingkan isi teks seperti C++
                          `std::string`, tidak seperti Java yang wajib `.equals()`.
    - Output Terminal   : `cout << ... << endl;` (C++) $\rightarrow$ `Console.WriteLine(...);` (C#).

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Menulis `barangString[0][0]` pada Tipe `string[,]`**:
      Kompilator C# akan langsung menolak karena array persegi panjang `[,]` wajib
      diakses dengan koma `[0, 0]`, bukan dua kurung siku terpisah.
    - **Menulis `main()` Huruf Kecil di C#**:
      Jika ditulis `static void main()`, `csc.exe` gagal menemukan entry point (`CS5001`).
    - **Memakai Sintaks C# 6+ di Kompilator C# 5 (`csc.exe` 4.8)**:
      Menulis interpolasi string atau `=>` pada `csc.exe` v4.8 langsung memicu error
      kompilasi sintaks.
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Salah mengetik `subtotal2 = qty2 * harga1;` saat menyalin blok Slot 1 ke Slot 2.
 ============================================================================
*/
