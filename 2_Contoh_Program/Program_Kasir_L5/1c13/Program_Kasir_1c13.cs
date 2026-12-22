/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c13 (Pre-Condition Validation: Panjang Karakter 4 Digit)
 * Bahasa       : C# (Kompatibel C# 5 / .NET Framework 4.8 csc.exe)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise Desktop & Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c13:
 * Program ini adalah evolusi dari Versi 1c12 (Normalisasi Huruf).
 * Pada Versi 1c12, sistem sudah bisa menangani input huruf kecil ("b002").
 * Namun, muncul kasus human error baru: kasir mengetik kode terlalu pendek
 * (misal "B2") atau terlalu panjang (misal "B00002").
 *
 * FOKUS PEMBELAJARAN (DEFENSIVE PROGRAMMING & GUARD CLAUSE):
 * Pada versi 1c13 ini, kita menerapkan prinsip "Pre-Condition Validation":
 * Sebelum melakukan normalisasi dan mencari data di matriks inventaris,
 * program memeriksa panjang karakter kode input terlebih dahulu (`Length == 4`).
 * Jika panjangnya bukan 4 karakter, program langsung menolak di awal
 * (Early Exit / Guard Clause) dengan pesan error yang informatif.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - C# / .NET):
 * Mengacu pada Microsoft .NET Framework Design Guidelines:
 * 1. Nama Class & Method          : `PascalCase` (contoh: `Program_Kasir_1c13`
 *    mengikuti penamaan berkas versi, serta `CetakHeader`, `CetakKatalog`,
 *    `ProsesValidasiDanCariProduk`).
 * 2. Variabel lokal & parameter   : `camelCase` (contoh: `inputKasir`,
 *    `kodeNormal`, `barangString`).
 * 3. Konstanta (`const`)          : `PascalCase` di standar resmi .NET
 *    (contoh: `JumlahBarang`, `PanjangKodeWajib`).
 * [Catatan Kompromi Aturan 12 vs Aturan 4.3]:
 * Khusus lima identifier identitas template wajib (`namaPengembang`,
 * `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`), kode
 * ini sengaja menggunakan `camelCase` alih-alih `PascalCase` agar identik
 * secara presisi di seluruh implementasi lintas 9 bahasa.
 *
 * TRANSISI KONSEPTUAL MENUJU PBO (ATURAN 13 - KOMPARASI C++):
 * - Seperti Java, sintaks C# 5 mewajibkan entry point `static void Main()`
 *   berada di dalam blok `class Program_Kasir_1c13 { ... }`, berbeda dengan
 *   C++ yang membolehkan `int main()` berdiri bebas tanpa class.
 * - Meski ada pembungkus `class`, kode ini MASIH murni prosedural (belum
 *   membuat objek/instansiasi Class PBO).
 * - Perbandingan istilah transisi menuju PBO (mulai Versi 3a nanti):
 *   * Variabel bebas (`barangString`, `barangInt`) -> kelak menjadi *Field/Property*
 *     saat membungkus data milik sebuah Object/Class.
 *   * Prosedur `static` (`ProsesValidasiDanCariProduk`) -> kelak menjadi *Method*
 *     ketika menempel sebagai perilaku milik sebuah Object/Class.
 *
 * BATASAN KETAT PEDAGOGI & MISSING CODE (ATURAN 9):
 * - BELUM menggunakan perulangan (`for` / `while` / `do-while`).
 * - BELUM menggunakan Object/Instansiasi PBO murni.
 * - Kompatibel penuh dengan compiler C# 5 (`csc.exe` v4.8): TIDAK memakai
 *   fitur C# 6+ seperti interpolasi string `$"..."` atau `=>` expression body.
 * - Contoh dosen dibatasi pada 3 produk pertama (`B001` s.d. `B003`) tanpa
 *   atribut pelengkap ukuran dan stok (sengaja dikosongkan agar mahasiswa
 *   melengkapi matriks serta atribut tambahan secara mandiri).
 */

using System;               // Pustaka inti .NET, menyediakan tipe dasar string/int serta Console.WriteLine()
using System.Globalization; // Pustaka lokalisasi .NET, menyediakan CultureInfo.InvariantCulture untuk konversi huruf aman

class Program_Kasir_1c13
{
    // ========================================================================
    // KONSTANTA ATURAN & IDENTITAS TEMPLATE WAJIB (ATURAN 12)
    // ========================================================================
    const int JumlahBarang = 3;
    const int PanjangKodeWajib = 4;

    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1c13";

    // ========================================================================
    // PROSEDUR PEMBANTU (PROSEDURAL TANPA LOOP & TANPA OOP)
    // ========================================================================

    // Mencetak Header resmi beserta watermark identitas di awal eksekusi terminal
    // Di C#, `Console.WriteLine(...)` adalah padanan langsung dari `cout << ... << endl;` di C++.
    static void CetakHeader()
    {
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        Console.WriteLine("Modul Praktikum: Pre-Condition Validation 4 Digit & Normalisasi SKU");
        Console.WriteLine("Pengembang     : " + namaPengembang);
        Console.WriteLine("======================================================================");
        Console.WriteLine("[IDENTITAS MAHASISWA]");
        Console.WriteLine("Kelas : " + kelasMahasiswa);
        Console.WriteLine("NPM   : " + npmMahasiswa);
        Console.WriteLine("Nama  : " + namaMahasiswa);
        Console.WriteLine("======================================================================");
    }

    // Mencetak Footer penutup beserta watermark verifikasi identitas di akhir eksekusi
    static void CetakFooter()
    {
        Console.WriteLine("======================================================================");
        Console.WriteLine("[VERIFIKASI TUGAS MAHASISWA]");
        Console.WriteLine("Program diselesaikan oleh : " + namaMahasiswa);
        Console.WriteLine("NPM                       : " + npmMahasiswa);
        Console.WriteLine("Kelas                     : " + kelasMahasiswa);
        Console.WriteLine("Pengembang Modul          : " + namaPengembang + " (" + versiProgram + ")");
        Console.WriteLine("======================================================================");
    }

    // Menampilkan katalog 3 barang master secara sekuensial (tanpa perulangan)
    static void CetakKatalog(string[,] barangString, int[,] barangInt)
    {
        Console.WriteLine("\n=== [C#] DATA BARANG WARUNG MAKMUR JAYA ===");
        Console.WriteLine(string.Format("1. [{0}] {1} ({2}) - Rp {3}",
            barangString[0, 0], barangString[0, 1], barangString[0, 2], barangInt[0, 0]));
        Console.WriteLine(string.Format("2. [{0}] {1} ({2}) - Rp {3}",
            barangString[1, 0], barangString[1, 1], barangString[1, 2], barangInt[1, 0]));
        Console.WriteLine(string.Format("3. [{0}] {1} ({2}) - Rp {3}",
            barangString[2, 0], barangString[2, 1], barangString[2, 2], barangInt[2, 0]));
        Console.WriteLine("======================================================================");
    }

    // Memvalidasi format panjang 4 karakter (Guard Clause), menormalisasi, lalu mencari SKU
    static void ProsesValidasiDanCariProduk(string labelSimulasi,
                                            string inputKasir,
                                            string[,] barangString,
                                            int[,] barangInt)
    {
        Console.WriteLine("\n[" + labelSimulasi + "]");
        Console.WriteLine("INPUT KODE BARANG : " + inputKasir);

        // TAHAP 1: GUARD CLAUSE / PRE-CONDITION VALIDATION
        // Cek panjang string dulu sebelum capek-capek normalisasi dan cari di matriks.
        // Analoginya seperti satpam di pintu depan: kalau panjang tiket bukan 4 digit, langsung stop!
        // Berbeda dengan C++ `.length()`, di C# panjang string adalah properti `.Length` (PascalCase, tanpa kurung).
        if (inputKasir.Length != PanjangKodeWajib)
        {
            Console.WriteLine("STATUS VALIDASI   : [GAGAL!]");
            Console.WriteLine("PESAN ERROR       : Format Kode Barang Tidak Valid! Panjang karakter harus tepat 4 digit (Contoh: B001, B002).");
            Console.WriteLine("                    Panjang yang Anda masukkan: " + inputKasir.Length + " karakter.");
            Console.WriteLine("----------------------------------------------------------------------");
            return; // Early Exit: langsung hentikan prosedur ini agar tidak lanjut ke pencarian
        }

        Console.WriteLine("STATUS VALIDASI   : [LOLOS! Tepat 4 Karakter]");

        // TAHAP 2: NORMALISASI TEKS KE HURUF KAPITAL (UPPERCASE)
        // Berbeda dengan C++ yang memakai std::transform, C# punya `.ToUpper(CultureInfo.InvariantCulture)`
        // agar hasil kapitalisasi konsisten lintas pengaturan wilayah/bahasa sistem operasi.
        string kodeNormal = inputKasir.ToUpper(CultureInfo.InvariantCulture);

        Console.WriteLine("HASIL NORMALISASI : " + kodeNormal);

        // TAHAP 3: PERCABANGAN PENCARIAN SKU DI MATRIKS 2D (TANPA LOOP)
        // Seperti std::string di C++, tipe `string` di C# mendukung operator `==` untuk membandingkan isi teks.
        if (kodeNormal == barangString[0, 0])
        {
            Console.WriteLine("STATUS            : Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK    :");
            Console.WriteLine("- Kode     : " + barangString[0, 0]);
            Console.WriteLine("- Nama     : " + barangString[0, 1] + " (" + barangString[0, 2] + ")");
            Console.WriteLine("- Kategori : " + barangString[0, 3]);
            Console.WriteLine("- Harga    : Rp " + barangInt[0, 0]);
        }
        else if (kodeNormal == barangString[1, 0])
        {
            Console.WriteLine("STATUS            : Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK    :");
            Console.WriteLine("- Kode     : " + barangString[1, 0]);
            Console.WriteLine("- Nama     : " + barangString[1, 1] + " (" + barangString[1, 2] + ")");
            Console.WriteLine("- Kategori : " + barangString[1, 3]);
            Console.WriteLine("- Harga    : Rp " + barangInt[1, 0]);
        }
        else if (kodeNormal == barangString[2, 0])
        {
            Console.WriteLine("STATUS            : Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK    :");
            Console.WriteLine("- Kode     : " + barangString[2, 0]);
            Console.WriteLine("- Nama     : " + barangString[2, 1] + " (" + barangString[2, 2] + ")");
            Console.WriteLine("- Kategori : " + barangString[2, 3]);
            Console.WriteLine("- Harga    : Rp " + barangInt[2, 0]);
        }
        else
        {
            Console.WriteLine("STATUS            : [GAGAL] Barang TIDAK Ditemukan!");
            Console.WriteLine("Pesan             : Kode '" + kodeNormal + "' tidak terdaftar di sistem warung!");
        }

        Console.WriteLine("----------------------------------------------------------------------");
    }

    // ========================================================================
    // ENTRY POINT UTAMA (MAIN)
    // ========================================================================
    static void Main()
    {
        // 1. Inisialisasi Matriks Teks 2D (Rectangular Array C#): 3 barang x 4 kolom [Kode, Nama, Merk, Kategori]
        string[,] barangString = new string[JumlahBarang, 4] {
            {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"},
            {"B002", "Gula Pasir", "Gulaku", "Sembako"},
            {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}
        };

        // 2. Inisialisasi Matriks Angka 2D: 3 barang x 1 kolom [Harga]
        int[,] barangInt = new int[JumlahBarang, 1] {
            {75000},
            {18000},
            {28000}
        };

        // 3. Cetak Header Identitas & Katalog Produk Awal
        CetakHeader();
        CetakKatalog(barangString, barangInt);

        // 4. Simulasi 1 (Negative Test): Input terlalu pendek -> ditolak Guard Clause
        ProsesValidasiDanCariProduk(
            "SIMULASI 1: Pengujian Validasi Format Salah",
            "B2",
            barangString,
            barangInt
        );

        // 5. Simulasi 2 (Positive Test): Input huruf kecil 4 digit -> lolos, normalisasi ke "B002", ketemu!
        ProsesValidasiDanCariProduk(
            "SIMULASI 2: Pengujian Validasi Lolos & Normalisasi",
            "b002",
            barangString,
            barangInt
        );

        // 6. Cetak Footer Verifikasi Identitas
        CetakFooter();
    }
}

/*
 ============================================================================
 LAMPIRAN: FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      |--> Cetak Header Identitas (Rakhmat Dedi G, Budi Santoso, 22081010099, IF-26-PBO)
      |--> Inisialisasi Matriks 2D string[3, 4] & int[3, 1]
      |--> Cetak Katalog 3 Barang Master (B001 Rp 75000, B002 Rp 18000, B003 Rp 28000)
      |--> [Simulasi 1] Input = "B2"
      |      '--> Guard Clause: Length == 2 != 4 -> [GAGAL!] Early Return
      |--> [Simulasi 2] Input = "b002"
      |      |--> Guard Clause: Length == 4 -> [LOLOS!]
      |      |--> Normalisasi : ToUpper(CultureInfo.InvariantCulture) -> "B002"
      |      '--> Percabangan : cocok barangString[1, 0] -> Cetak Gula Pasir (Rp 18000)
      |--> Cetak Footer Verifikasi Tugas Mahasiswa
      '--> Selesai Main() (Exit Code 0) ---> [Selesai Program]

 2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
    - `System.Globalization.CultureInfo.InvariantCulture`:
      Namespace `System.Globalization` mengatur budaya/bahasa saat memproses
      teks dan angka. Memanggil `ToUpper(CultureInfo.InvariantCulture)` memastikan
      aturan huruf besar ASCII tetap seragam di komputer dengan setting region apa
      pun (mencegah bug budaya seperti Turkish-I).
    - `string.Length` & Rectangular Array `string[,]`:
      Di C#, `Length` adalah properti pada `string` yang mengembalikan jumlah
      karakter UTF-16 secara langsung dalam O(1). Matriks 2D sejati di C# memakai
      koma di dalam kurung siku (`string[3, 4]` dan akses `barangString[i, j]`),
      berbeda dengan C++/Java yang memakai dua kurung siku (`[i][j]`).
    - Kompatibilitas C# 5 (`csc.exe` v4.8) & File Encoding:
      Program sengaja memakai `string.Format(...)` dan konkatenasi `+` (bukan
      `$"..."` yang baru hadir di C# 6). Jika suatu saat menulis berkas di versi
      lanjutan, gunakan `new System.Text.UTF8Encoding(false)` agar bebas BOM dan
      `Environment.Exit(1)` bila terjadi error fatal.
    - Komparasi Sintaks C++ vs C# (Aturan 13):
      * Output: C# memakai `Console.WriteLine()`, C++ memakai `cout << ... << endl;`.
      * Entry point: C# memakai `static void Main()` (huruf M besar) di dalam class,
        sedangkan C++ memakai `int main()` (huruf m kecil) di luar class.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis `inputKasir.Length()` pakai tanda kurung atau huruf kecil `.length`,
      yang memicu error kompilasi di C#.
    - Mengakses matriks `string[,]` memakai `barangString[0][0]` alih-alih
      `barangString[0, 0]`, karena di C# `[0][0]` adalah syntax *jagged array*.
    - Memakai fitur C# modern seperti `$"..."` atau `=>` saat mengkompilasi
      memakai `csc.exe` .NET Framework 4.8 (C# 5), yang langsung ditolak compiler.
    - Menulis `static void main()` dengan huruf `m` kecil; C# bersifat case-sensitive
      dan mewajibkan `Main` diawali huruf kapital!
 ============================================================================
*/
