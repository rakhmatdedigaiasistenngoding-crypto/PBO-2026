/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
 * Bahasa       : C# (Kompatibel C# 5 / .NET Framework 4.8 `csc.exe`)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Enterprise & POS Desktop)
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
 * Komputer membandingkan string huruf demi huruf berdasarkan nilai kode ASCII:
 *   - Huruf kapital 'B' bernilai ASCII 66
 *   - Huruf kecil   'b' bernilai ASCII 98
 * Karena 66 != 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
 * manusia. Konsep strict equality ini sengaja didemonstrasikan sebelum
 * normalisasi huruf otomatis di Versi 1c12.
 *
 * BATASAN PEDAGOGI VERSI 1c11 & KOMPATIBILITAS C# 5:
 * 1. BELUM menggunakan perulangan (for / foreach / while / do-while).
 * 2. BELUM menggunakan fungsi normalisasi huruf (.ToUpper() / .ToLower()).
 * 3. BELUM menggunakan OOP murni (class di sini murni pembungkus struktural).
 * 4. Ditulis murni kompatibel C# 5 (memakai `string.Format` dan blok `{ }`,
 *    tanpa interpolasi `$"..."` atau expression-bodied `=>` dari C# 6+).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja hanya memuat 3 produk master (B001, B002, B003)
 * dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka (Harga).
 * Atribut satuan sengaja dihilangkan agar mahasiswa melengkapinya sesuai
 * instruksi pada dokumen soal.
 *
 * STANDAR PENAMAAN INTERNASIONAL C# (NAMING CONVENTIONS - ATURAN 4.3):
 * Mengacu pada Microsoft .NET C# Coding Conventions:
 * - PascalCase : wajib untuk nama Class, Method/Subprogram, dan konstanta
 *                (contoh: `Program_Kasir_1c11`, `TampilkanHeader`,
 *                `CariBarangDenganKodeKaku`, `JumlahBarang`).
 * - camelCase  : wajib untuk nama parameter dan variabel lokal
 *                (contoh: `kodeInput`, `barangString`, `kodeUjiGagal`).
 *
 * CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Sesuai Microsoft Guidelines, konstanta C# idealnya memakai PascalCase. Namun
 * demi konsistensi template watermark identitas lintas 9 bahasa (Aturan 12),
 * lima konstanta identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 * `kelasMahasiswa`, `versiProgram`) memakai camelCase agar seragam dengan
 * panduan tugas mahasiswa.
 *
 * KOMPARASI BASELINE C++ (ATURAN 13):
 * 1. Pembungkus Class Wajib vs Prosedural Bebas:
 *    Seperti Java, C# mewajibkan `Main()` dan subprogram berada di dalam `class`.
 *    Namun kita BELUM menerapkan PBO murni: semua subprogram memakai keyword
 *    `static` sebagai prosedur biasa tanpa instansiasi objek.
 * 2. Matriks 2D Persegi (`[,]`) & Operator `==`:
 *    C# menyediakan array 2D persegi sejati (`string[,]`) yang diakses dengan
 *    koma `barangString[0, 0]` (berbeda dari `barangString[0][0]` di C++/Java).
 *    Operator `==` pada `string` di C# sudah di-overload untuk membandingkan
 *    isi karakter secara case-sensitive, persis seperti `std::string` di C++.
 * 3. Output Terminal:
 *    `Console.WriteLine(...)` adalah padanan `std::cout << ... << std::endl`.
 * ============================================================================
 */

using System; // Mengimpor namespace dasar .NET agar bisa memakai `Console`, `string`, dan `Environment`

class Program_Kasir_1c11 { // Wadah class wajib di C# (pada versi 1c11 belum menjadi blueprint objek PBO)

    // ========================================================================
    // KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
    // ========================================================================
    private const int JumlahBarang = 3; // Konstanta compile-time (padanan `const int` di C++)
    private const int KolomTeks    = 4; // 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa atribut satuan)
    private const int KolomAngka   = 1; // 0=Harga

    // Lima konstanta identitas resmi (Aturan 12) - tampil di Header & Footer
    private const string namaPengembang = "Rakhmat Dedi G";
    private const string namaMahasiswa  = "Budi Santoso";
    private const string npmMahasiswa   = "22081010099";
    private const string kelasMahasiswa = "IF-26-PBO";
    private const string versiProgram   = "Versi 1c11";

    // ========================================================================
    // SUBPROGRAM PROSEDURAL (METHOD STATIC TANPA OBJECT/INSTANCE PBO)
    // ========================================================================

    /**
     * Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
     * Memakai `string.Format` agar 100% kompatibel dengan compiler C# 5 (`csc.exe`).
     */
    private static void TampilkanHeader() {
        // Console.WriteLine() mencetak baris teks diikuti newline seperti std::endl di C++
        Console.WriteLine("======================================================================");
        Console.WriteLine(string.Format("WARUNG MAKMUR JAYA - SISTEM KASIR ({0})", versiProgram));
        Console.WriteLine("Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)");
        Console.WriteLine(string.Format("Pengembang      : {0}", namaPengembang));
        Console.WriteLine("======================================================================");
        Console.WriteLine("[IDENTITAS MAHASISWA]");
        Console.WriteLine(string.Format("Kelas : {0}", kelasMahasiswa));
        Console.WriteLine(string.Format("NPM   : {0}", npmMahasiswa));
        Console.WriteLine(string.Format("Nama  : {0}", namaMahasiswa));
        Console.WriteLine("======================================================================");
    }

    /**
     * Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
     * Array 2D persegi C# (`string[,]`, `int[,]`) diakses memakai satu pasang
     * kurung siku dipisah koma: `barangString[baris, kolom]`.
     */
    private static void TampilkanKatalog(string[,] barangString, int[,] barangInt) {
        Console.WriteLine("\n=== [C#] DATA BARANG WARUNG MAKMUR JAYA ===");

        // Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
        Console.WriteLine(string.Format("1. [{0}] {1} ({2}) - Rp {3}",
                barangString[0, 0], barangString[0, 1], barangString[0, 2], barangInt[0, 0]));

        Console.WriteLine(string.Format("2. [{0}] {1} ({2}) - Rp {3}",
                barangString[1, 0], barangString[1, 1], barangString[1, 2], barangInt[1, 0]));

        Console.WriteLine(string.Format("3. [{0}] {1} ({2}) - Rp {3}",
                barangString[2, 0], barangString[2, 1], barangString[2, 2], barangInt[2, 0]));

        Console.WriteLine("======================================================================");
    }

    /**
     * Mencari barang berdasarkan kodeInput memakai percabangan kaku if - else if - else.
     * Operator `==` pada tipe `string` di C# membandingkan nilai teks secara strict case-sensitive.
     */
    private static void CariBarangDenganKodeKaku(
        string kodeInput,
        string[,] barangString,
        int[,] barangInt
    ) {
        Console.WriteLine(string.Format("KODE INPUT : {0}", kodeInput));

        // Operator `==` di C# membandingkan karakter secara ordinal (case-sensitive), mirip std::string C++
        if (kodeInput == barangString[0, 0]) {
            Console.WriteLine("STATUS: Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK:");
            Console.WriteLine(string.Format("- Kode     : {0}", barangString[0, 0]));
            Console.WriteLine(string.Format("- Nama     : {0} ({1})", barangString[0, 1], barangString[0, 2]));
            Console.WriteLine(string.Format("- Kategori : {0}", barangString[0, 3]));
            Console.WriteLine(string.Format("- Harga    : Rp {0}", barangInt[0, 0]));
        } else if (kodeInput == barangString[1, 0]) {
            Console.WriteLine("STATUS: Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK:");
            Console.WriteLine(string.Format("- Kode     : {0}", barangString[1, 0]));
            Console.WriteLine(string.Format("- Nama     : {0} ({1})", barangString[1, 1], barangString[1, 2]));
            Console.WriteLine(string.Format("- Kategori : {0}", barangString[1, 3]));
            Console.WriteLine(string.Format("- Harga    : Rp {0}", barangInt[1, 0]));
        } else if (kodeInput == barangString[2, 0]) {
            Console.WriteLine("STATUS: Barang Ditemukan!");
            Console.WriteLine("RINCIAN PRODUK:");
            Console.WriteLine(string.Format("- Kode     : {0}", barangString[2, 0]));
            Console.WriteLine(string.Format("- Nama     : {0} ({1})", barangString[2, 1], barangString[2, 2]));
            Console.WriteLine(string.Format("- Kategori : {0}", barangString[2, 3]));
            Console.WriteLine(string.Format("- Harga    : Rp {0}", barangInt[2, 0]));
        } else {
            // Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
            Console.WriteLine("STATUS: [GAGAL] Barang TIDAK Ditemukan!");
            Console.WriteLine(string.Format(
                "ALASAN: Kode '{0}' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!",
                kodeInput));
        }
    }

    /**
     * Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
     */
    private static void TampilkanFooter() {
        Console.WriteLine("\n======================================================================");
        Console.WriteLine("[VERIFIKASI TUGAS MAHASISWA]");
        Console.WriteLine(string.Format("Versi Program             : {0}", versiProgram));
        Console.WriteLine(string.Format("Pengembang Template       : {0}", namaPengembang));
        Console.WriteLine(string.Format("Program diselesaikan oleh : {0}", namaMahasiswa));
        Console.WriteLine(string.Format("NPM                       : {0}", npmMahasiswa));
        Console.WriteLine(string.Format("Kelas                     : {0}", kelasMahasiswa));
        Console.WriteLine("======================================================================");
    }

    // ========================================================================
    // ENTRY POINT UTAMA PROGRAM (MAIN)
    // ========================================================================
    static void Main() { // Perhatikan huruf kapital 'M' wajib pada `Main()` di C# (berbeda dari `main` di C++/Java/Kotlin)
        // 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
        // Catatan Missing Code: atribut satuan sengaja belum dimasukkan di contoh dosen.
        string[,] barangString = new string[JumlahBarang, KolomTeks] {
            { "B001", "Beras Maknyuss",      "Maknyuss",     "Sembako" },
            { "B002", "Gula Pasir",          "Gulaku",       "Sembako" },
            { "B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako" }
        };

        // 2. Deklarasi & inisialisasi Matriks Angka [Harga]
        int[,] barangInt = new int[JumlahBarang, KolomAngka] {
            { 75000 }, // Harga B001
            { 18000 }, // Harga B002
            { 28000 }  // Harga B003
        };

        // 3. Cetak Header & Identitas Mahasiswa
        TampilkanHeader();

        // 4. Tampilkan Katalog 3 Barang Master
        TampilkanKatalog(barangString, barangInt);

        // 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
        Console.WriteLine("\n[SIMULASI 1: Kasir Menginput Huruf Kecil]");
        string kodeUjiGagal = "b002";
        CariBarangDenganKodeKaku(kodeUjiGagal, barangString, barangInt);

        // 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
        Console.WriteLine("\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]");
        string kodeUjiBerhasil = "B002";
        CariBarangDenganKodeKaku(kodeUjiBerhasil, barangString, barangInt);

        // 7. Cetak Footer & Identitas Penutup
        TampilkanFooter();
        // Catatan: pada skenario error fatal di C#, gunakan `Environment.Exit(1);`
        // dan jika menulis berkas gunakan `new System.Text.UTF8Encoding(false)` agar tanpa BOM.
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
    [Mulai]
      └──> static void Main()
            ├──> Alokasi matriks persegi string[3, 4] & int[3, 1]
            ├──> TampilkanHeader() ──> Cetak judul & biodata (Aturan 12)
            ├──> TampilkanKatalog() ─> Cetak 3 produk master secara manual
            ├──> Simulasi 1: kodeUjiGagal = "b002"
            │      └──> CariBarangDenganKodeKaku()
            │            ├── "b002" == "B001" ? (false)
            │            ├── "b002" == "B002" ? (false, karena 'b' != 'B')
            │            ├── "b002" == "B003" ? (false)
            │            └── Masuk blok else ──> Cetak [GAGAL] Case-Sensitive
            ├──> Simulasi 2: kodeUjiBerhasil = "B002"
            │      └──> CariBarangDenganKodeKaku()
            │            ├── "B002" == "B001" ? (false)
            │            └── "B002" == "B002" ? (true!) ──> Cetak Rincian B002
            ├──> TampilkanFooter() ──> Cetak verifikasi identitas penutup
            └──> Akhir Main() ──> Exit code 0 ──> [Selesai]

 2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
    - `using System;` & `Console.WriteLine(...)`:
      `System` adalah namespace inti .NET CLR yang menampung tipe `Console`,
      `String` (alias `string`), dan `Environment`. `Console.WriteLine` mirip
      `std::cout << ... << std::endl` di C++.
    - `string[,]` (Multidimensional Rectangular Array) vs `string[][]` (Jagged):
      Di C#, `string[,]` mengalokasikan satu blok memori kontigu berukuran tepat
      `baris * kolom` (persis `std::string[3][4]` di C++). Berbeda dengan Java
      yang selalu memakai array of arrays (`String[][]`).
    - Kompatibilitas Compiler C# 5 (`csc.exe` v4.8):
      Compiler bawaan Windows .NET Framework 4.8 hanya mendukung standar C# 5.
      Fitur C# 6+ seperti interpolasi `$"..."` atau expression-bodied `=>`
      akan gagal kompilasi, sehingga `string.Format("{0}", ...)` dan kurung
      kurawal `{ ... }` penuh wajib digunakan agar portabel di lingkungan lab.
    - Terminasi Error & Penulisan Berkas Bebas BOM:
      Untuk keluar dengan kode error fatal, C# memakai `Environment.Exit(1)`.
      Saat menulis berkas `.csv`/`.txt` (di versi File I/O), C# wajib memakai
      `new System.Text.UTF8Encoding(false)` agar tidak menyelipkan 3-byte BOM.
    - Pemetaan Lintas Bahasa (Apple-to-Apple):
      * C++    : `kodeInput == barangString[0][0]` (prosedural tanpa class)
      * C#     : `kodeInput == barangString[0, 0]` (wajib dalam class, `Main` kapital)
      * Java   : `kodeInput.equals(barangString[0][0])` (wajib dalam class)
      * Kotlin : `kodeInput == barangString[0][0]` (top-level `fun main()`)

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis `static void main()` dengan huruf 'm' kecil:
      Di C++/Java/Kotlin fungsi utama bernama `main`, tetapi di C# wajib `Main`
      dengan huruf 'M' kapital. Jika salah, `csc.exe` gagal dengan error
      `CS5001: Program does not contain a static 'Main' method`.
    - Memakai `$"..."` pada compiler `csc.exe` C# 5:
      Mahasiswa yang terbiasa dengan .NET 6/8 sering memakai string interpolation
      `$"Halo {nama}"` yang memicu error syntax di compiler lab C# 5. Gunakan
      `string.Format("Halo {0}", nama)` atau operator `+`.
    - Memakai `barangString[0][0]` pada tipe `string[,]`:
      Array persegi `string[,]` wajib diakses dengan koma `[0, 0]`, bukan dua
      kurung siku terpisah `[0][0]`.
 ============================================================================
*/
