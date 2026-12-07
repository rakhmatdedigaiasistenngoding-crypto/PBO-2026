/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : C# (Kompatibel C# 5 / .NET Framework 4.8 csc.exe)
 * Target UI    : WPF / .NET MAUI / Blazor (Desktop Enterprise & Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa Array
 * 1-Dimensi yang terpisah (Parallel Arrays: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, array-array sejenis tersebut digabungkan menjadi DUA buah
 * Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang homogen:
 *   1. barangString[3, 3] -> Matriks teks [Baris Barang, Kolom Atribut Teks]
 *   2. barangInt[3, 1]    -> Matriks angka [Baris Barang, Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI & KOMPATIBILITAS C# 5 (VERSI 1b1):
 * - Program ini MASIH berparadigma prosedural/modular dan BELUM memakai konsep
 *   PBO murni (instansiasi objek / Model entitas) maupun perulangan (looping).
 * - Kode ditulis mematuhi standar **C# 5** (tidak memakai fitur C# 6+ seperti
 *   string interpolation `$"..."`, expression-bodied `=>`, atau inline `out`)
 *   agar berjalan mulus di compiler `csc.exe` v4.8 maupun versi .NET terbaru.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Microsoft .NET Framework Design Guidelines:
 *   1. PascalCase : Wajib untuk nama Class (`Program_Kasir_1b1` memakai garis
 *                   bawah khusus mengikuti penamaan file kasus), nama Method/
 *                   Prosedur (`CetakHeaderIdentitas`, `CetakBarisBarang`, `Main`),
 *                   serta konstanta level class (`JumlahBarang`, `KolomTeks`,
 *                   `KolomAngka`).
 *   2. camelCase  : Wajib untuk variabel lokal dan parameter fungsi (`barangString`,
 *                   `barangInt`, `nomorUrut`, `indeksBaris`).
 * - Catatan Kompromi Penamaan (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 *   `kelasMahasiswa`, `versiProgram`) dideklarasikan sebagai `const string` lokal
 *   dengan gaya `camelCase` demi mematuhi kontrak template Aturan 12 dan
 *   menjaga konsistensi lintas bahasa pemrograman.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Pembungkus Class vs Prosedural: Berbeda dengan C++ yang mengizinkan `int main()`
 *   berdiri di luar class, C# 5 mewajibkan seluruh kode dibungkus di dalam `class`
 *   (`class Program_Kasir_1b1`), walau belum memakai konsep PBO (hanya prosedur `static`).
 * - Output Terminal: `Console.WriteLine(...)` di C# adalah padanan dari
 *   `cout << ... << endl;` di C++.
 * - Notasi Koordinat Matriks: C# memiliki tipe *Rectangular Array* sejati
 *   `string[,]` dan `int[,]` yang diakses dengan koma `[baris, kolom]`, bukan
 *   `[baris][kolom]` seperti pada C++ atau Java.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

using System; // Aturan 21: Mengimpor namespace System (berisi Console untuk I/O terminal, setara #include <iostream> di C++)

class Program_Kasir_1b1 // Aturan 13 & 21: Pembungkus class wajib di C# walau logika masih prosedural
{
    // Konstanta ukuran matriks (PascalCase sesuai Microsoft .NET Naming Guidelines)
    private const int JumlahBarang = 3; // Aturan 21: `const` menentukan nilai tetap sejak waktu kompilasi
    private const int KolomTeks = 3;    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
    private const int KolomAngka = 1;   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

    /**
     * Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
     * Catatan Transisi PBO (Aturan 13): Pada paradigma prosedural, fungsi `static`
     * seperti ini berfungsi sebagai "Prosedur"; pada PBO nanti akan menjadi "Method" objek.
     */
    static void CetakHeaderIdentitas(string versiProgram,
                                     string namaPengembang,
                                     string kelasMahasiswa,
                                     string npmMahasiswa,
                                     string namaMahasiswa)
    {
        Console.WriteLine("======================================================================"); // Aturan 21: `Console.WriteLine` setara `cout << ... << endl` di C++
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1");
        Console.WriteLine("Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)");
        Console.WriteLine("======================================================================");
        Console.WriteLine("[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]");
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Versi      : " + versiProgram);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Nama       : " + namaMahasiswa);
        Console.WriteLine("======================================================================");
    }

    /**
     * Prosedur untuk mencetak satu baris data barang menggunakan koordinat [baris, kolom].
     * Rectangular Array C# (`string[,]` & `int[,]`) tidak membutuhkan ukuran kolom pada
     * deklarasi parameter fungsi seperti di C++, karena CLR menyimpan metadata dimensi.
     */
    static void CetakBarisBarang(int nomorUrut,
                                 string[,] barangString,
                                 int[,] barangInt,
                                 int indeksBaris)
    {
        // Akses koordinat ganda C# 5: [indeksBaris, 0] = Nama, [indeksBaris, 1] = Merk
        // Menggunakan string.Format() agar 100% kompatibel dengan compiler C# 5
        Console.WriteLine(string.Format("\n{0}. {1} ({2})",
            nomorUrut,
            barangString[indeksBaris, 0],
            barangString[indeksBaris, 1]));
        // [indeksBaris, 2] = Kategori
        Console.WriteLine("   Kategori : " + barangString[indeksBaris, 2]);
        // [indeksBaris, 0] pada matriks angka = Harga Barang
        Console.WriteLine("   Harga    : Rp " + barangInt[indeksBaris, 0]);
    }

    /**
     * Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12).
     */
    static void CetakFooterIdentitas(string versiProgram,
                                     string namaPengembang,
                                     string kelasMahasiswa,
                                     string npmMahasiswa,
                                     string namaMahasiswa)
    {
        Console.WriteLine("\n======================================================================");
        Console.WriteLine("[VERIFIKASI TUGAS MAHASISWA]");
        Console.WriteLine("Program diselesaikan oleh : " + namaMahasiswa);
        Console.WriteLine("NPM                       : " + npmMahasiswa);
        Console.WriteLine("Kelas                     : " + kelasMahasiswa);
        Console.WriteLine("Pengembang Modul          : " + namaPengembang);
        Console.WriteLine("Versi Program             : " + versiProgram);
        Console.WriteLine("======================================================================");
    }

    static void Main() // Aturan 21: Titik masuk utama program C# (PascalCase, padanan `int main()` di C++)
    {
        // ====================================================================
        // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
        // ====================================================================
        // Variabel template ini wajib tampil di Header & Footer agar mahasiswa
        // cukup mengganti nilai biodatanya pada satu tempat yang rapi.
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1b1";

        // ====================================================================
        // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
        // ====================================================================
        // Analogi Gen-Z: Bayangkan dua sheet Excel terpisah. Karena C# bersifat
        // statically-typed & homogen (satu wadah array hanya boleh satu tipe data),
        // kita memisahkan "kotak bekal teks" (`string[,]`) dan "kotak bekal angka" (`int[,]`).
        // Kelak di Versi 3a (PBO), dua kotak terpisah ini akan disatukan ke dalam
        // satu cetak biru Object agar data satu entitas tidak terbelah lagi.
        string[,] barangString = new string[JumlahBarang, KolomTeks]; // Aturan 21: Rectangular Array teks [baris, kolom]
        int[,] barangInt = new int[JumlahBarang, KolomAngka];         // Aturan 21: Rectangular Array angka [baris, kolom]

        // ====================================================================
        // 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS, KOLOM])
        // ====================================================================
        // --- Baris 0: Beras Ramos ---
        barangString[0, 0] = "Beras Ramos";
        barangString[0, 1] = "Maknyuss";
        barangString[0, 2] = "Sembako";
        barangInt[0, 0]    = 75000;

        // --- Baris 1: Gula Pasir Putih ---
        barangString[1, 0] = "Gula Pasir Putih";
        barangString[1, 1] = "Gulaku";
        barangString[1, 2] = "Sembako";
        barangInt[1, 0]    = 18000;

        // --- Baris 2: Mie Goreng Spesial ---
        barangString[2, 0] = "Mie Goreng Spesial";
        barangString[2, 1] = "Indomie";
        barangString[2, 2] = "Makanan";
        barangInt[2, 0]    = 3000;

        // ====================================================================
        // 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
        // ====================================================================
        CetakHeaderIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa);

        Console.WriteLine("\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===");

        // Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
        CetakBarisBarang(1, barangString, barangInt, 0);
        CetakBarisBarang(2, barangString, barangInt, 1);
        CetakBarisBarang(3, barangString, barangInt, 2);

        CetakFooterIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa);
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> Runtime CLR/.NET memanggil Program_Kasir_1b1.Main()
            ├──> Inisialisasi 5 konstanta lokal identitas template (Aturan 12)
            ├──> Alokasi 2 rectangular array homogen: barangString[3, 3] & barangInt[3, 1]
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris, kolom]
            ├──> Panggil CetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil CetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil CetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> Akhir method Main() ───> [Selesai Eksekusi dengan exit code 0]

 2. CATATAN TEKNIS & ARSITEKTUR MEMORI C# (RECTANGULAR ARRAY VS JAGGED ARRAY):
    - Mengapa C# memakai `string[,]` dan `[baris, kolom]` alih-alih `[][]`?
      C# membedakan dua struktur matriks:
      1) **Rectangular Array** (`string[,]`): Satu blok memori persegi panjang yang
         berurutan (Row-Major Order) di Managed Heap, sangat mirip tata letak memori
         matriks C++ `string[3][3]`, dengan akses `[baris, kolom]`.
      2) **Jagged Array** (`string[][]`): Array berisi referensi array lain (seperti
         Java) yang tiap barisnya harus dialokasikan satu per satu.
      Rectangular Array dipilih pada Versi 1b1 agar seluruh sel tabel 3x3 langsung
      teralokasi seragam dalam satu perintah tanpa perlu perulangan!
    - Mengapa memakai `string.Format()` dan `+` (Standar C# 5)?
      Compiler `csc.exe` bawaan .NET Framework 4.8 mendukung hingga versi bahasa
      C# 5. Fitur *String Interpolation* (`$"..."`) baru diperkenalkan di C# 6,
      sehingga `string.Format("{0}...", arg)` menjamin kode terkompilasi bersih di
      lingkungan Windows klasik maupun .NET modern.
    - Jembatan Menuju PBO & Ekosistem WPF / .NET MAUI / Blazor:
      Variabel `barangString` dan `barangInt` hari ini kelak digabungkan menjadi
      Properti Class pada Versi 3a, lalu diikat ke `DataGrid` pada antarmuka
      **WPF / .NET MAUI / Blazor** melalui mekanisme Data Binding di Versi 4a.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis `[baris][kolom]` pada Rectangular Array `string[,]`:
      Compiler C# akan menolak `barangString[0][0]` dengan error `"Cannot apply
      indexing with [] to an expression of type 'string[*,*]'"`. Pastikan selalu
      memakai tanda koma: `barangString[0, 0]`.
    - Memakai Sintaks C# 6+ di Compiler C# 5 (`csc.exe` v4.8):
      Menulis `$"Harga: {harga}"` atau `static void Main() => ...` akan memicu
      compile error pada `csc.exe` bawaan .NET Framework 4.8.
    - Penulisan `main()` dengan Huruf Kecil:
      Berbeda dari C++ dan Java yang memakai `main`, titik masuk C# WAJIB diawali
      huruf kapital: `Main()` (PascalCase).
    - Tertukar Koordinat `[kolom, baris]` -> `IndexOutOfRangeException`:
      Mengakses indeks baris >= 3 (misal `barangString[3, 0]`) akan menghentikan
      program saat runtime dengan `IndexOutOfRangeException`.
 ============================================================================
*/
