/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: switch-case) - Edisi C#
 * Bahasa       : C# (.NET Framework 4.8 / Kompatibel C# 5)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise Desktop & Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c20:
 * Pada versi ini, kita belajar struktur PERCABANGAN MULTI-ARAH yang super ngebut:
 * `switch - case - break - default` berbasis Nomor Urut Menu (Integer: 1, 2, 3...).
 *
 * 💡 MENGAPA SWITCH-CASE DIPAKAI DI VERSI INI?
 * 1. Di seri 1c1, kita memakai `if-else` untuk mencocokkan kode SKU teks (`"B002"`),
 *    karena C++ baseline menolak `std::string` di dalam `switch`.
 * 2. Di Versi 1c20 ini, input kasir berupa BILANGAN BULAT (`int`).
 *    Seluruh bahasa (termasuk C++ dan C#) mendukung penuh `switch` untuk angka
 *    bulat karena compiler dapat mengoptimasikannya menjadi Jump Table O(1)!
 * 3. Keunikan C#: C# melarang *implicit fall-through* di setiap blok `case` maupun
 *    `default` yang berisi pernyataan — `break;` wajib ditulis agar tidak error compile!
 *
 * 💡 STRUKTUR DATA & KOMPARASI C++ (ATURAN 13 - PROSEDURAL TANPA OOP & TANPA LOOP):
 * - Di C++, `int main()` dapat berdiri langsung di luar class. Pada C# 5 (.NET 4.8),
 *   sintaks mewajibkan method `static void Main()` berada di dalam sebuah class
 *   pembungkus (`class Program_Kasir_1c20`). Namun di versi ini kita BELUM memakai
 *   konsep PBO murni (belum ada instansiasi objek atau atribut instans).
 * - Memakai Jagged Array 2D (`string[][]` dan `int[][]`) agar akses indeks
 *   `barangString[baris][kolom]` konsisten dengan C++ (`barangString[3][4]`).
 * - Rumus pemetaan koordinat: `indeksBaris = nomorMenu - 1` (Menu 1 -> Baris 0).
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - MICROSOFT .NET GUIDELINES):
 * 1. Nama File & Class : PascalCase dengan pemisah underscore agar seragam lintas
 *                        seri (`Program_Kasir_1c20.cs` -> `class Program_Kasir_1c20`).
 * 2. Method / Fungsi   : `PascalCase` (`Main`, `Console.WriteLine`, `string.Format`) —
 *                        berbeda dengan C++/Java/Kotlin yang memakai `camelCase`.
 * 3. Variabel Lokal    : `camelCase` (contoh: `barangString`, `pilihanNomor1`).
 * 4. Konstanta (`const`): Menurut Microsoft .NET Guidelines (Aturan 4.3), konstanta
 *                        lazimnya memakai `PascalCase` (misal: `MaxBarang`). Namun khusus
 *                        variabel identitas template Aturan 12 (`namaPengembang`,
 *                        `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`),
 *                        penamaan sengaja dikompromikan ke `camelCase` agar seragam
 *                        di seluruh template tugas mahasiswa lintas bahasa.
 *
 * 💡 BATASAN KETAT PEDAGOGI & KOMPATIBILITAS C# 5:
 * Program ini SENGAJA BELUM MENGGUNAKAN LOOPING (`for`/`foreach`/`while`/`do-while`)
 * dan BELUM MENGGUNAKAN OOP (Class/Object entitas terpisah). Seluruh format teks
 * memakai `string.Format(...)` / operator `+` agar kompatibel penuh dengan compiler
 * C# 5 (`csc.exe` .NET Framework 4.8) tanpa fitur C# 6+ (`$"..."` atau `=>`).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal (`case 1` s.d. `case 3`) tanpa
 * atribut tambahan seperti ukuran, stok, maupun satuan produk. Mahasiswa bertugas
 * memperluas matriks, melengkapi atribut yang dihilangkan, dan menambah cabang `case`.
 */

using System; // Padanan `#include <iostream>` & `using namespace std;` di C++ untuk akses `Console`

class Program_Kasir_1c20 {
    // Di C#, `static void Main()` (huruf M besar) adalah titik masuk eksekusi (padanan `int main()` di C++).
    static void Main() {
        // ====================================================================
        // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
        // ====================================================================
        // `const string` di C# sama dengan `const string` di C++ (nilai tetap saat kompilasi).
        // (Kompromi Aturan 12 vs 4.3: pakai camelCase sesuai nama template wajib).
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1c20";

        // ====================================================================
        // 2. HEADER TERMINAL (AWAL EKSEKUSI)
        // ====================================================================
        // `Console.WriteLine(...)` adalah padanan `cout << ... << endl;` di C++ untuk cetak layar + baris baru.
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        Console.WriteLine("Modul Praktikum: Menu Pilihan Cepat via ID Angka (Switch-Case)");
        Console.WriteLine("======================================================================");
        Console.WriteLine("[IDENTITAS PENGEMBANG & MAHASISWA]");
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Nama       : " + namaMahasiswa);
        Console.WriteLine("======================================================================");

        // ====================================================================
        // 3. DEKLARASI & INISIALISASI MATRIKS 2-DIMENSI (JAGGED ARRAY)
        // ====================================================================
        // Di C#, `string[][]` (Jagged Array) adalah array berisi array, sehingga tiap baris
        // diinisialisasi dengan `new string[] { ... }` (padanan `string barangString[3][4]` di C++).
        string[][] barangString = new string[][] {
            new string[] { "B001", "Beras Maknyuss", "Maknyuss", "Sembako" },
            new string[] { "B002", "Gula Pasir", "Gulaku", "Sembako" },
            new string[] { "B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako" }
        };

        // Matriks Angka: 3 baris produk x 1 kolom angka [Harga]
        int[][] barangInt = new int[][] {
            new int[] { 75000 },
            new int[] { 18000 },
            new int[] { 28000 }
        };

        // ====================================================================
        // 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
        // ====================================================================
        // Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
        // Memakai `string.Format("{0} ...", ...)` standar C# 5 (pengganti berantai `<<` pada `cout` di C++).
        Console.WriteLine("\n=== [C#] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===");
        Console.WriteLine(string.Format("1. {0} ({1}) - Rp {2}", barangString[0][1], barangString[0][2], barangInt[0][0]));
        Console.WriteLine(string.Format("2. {0} ({1}) - Rp {2}", barangString[1][1], barangString[1][2], barangInt[1][0]));
        Console.WriteLine(string.Format("3. {0} ({1}) - Rp {2}", barangString[2][1], barangString[2][2], barangInt[2][0]));
        Console.WriteLine("===================================================");

        // ====================================================================
        // 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
        // ====================================================================
        int pilihanNomor1 = 2; // Simulasi kasir menekan angka 2 (Gula Pasir)
        Console.WriteLine("\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]");
        Console.WriteLine("NOMOR MENU DIPILIH : " + pilihanNomor1);

        // `switch - case - break - default` di C# mengevaluasi nilai integer diskrit lalu lompat ke case cocok.
        switch (pilihanNomor1) {
            case 1:
                // Menu 1 dipetakan ke baris indeks 0 (1 - 1 = 0)
                Console.WriteLine("STATUS: Barang Ditemukan via Switch-Case!");
                Console.WriteLine("RINCIAN PRODUK:");
                Console.WriteLine("- Nomor Urut : 1");
                Console.WriteLine("- Kode SKU   : " + barangString[0][0]);
                Console.WriteLine(string.Format("- Nama       : {0} ({1})", barangString[0][1], barangString[0][2]));
                Console.WriteLine("- Kategori   : " + barangString[0][3]);
                Console.WriteLine("- Harga      : Rp " + barangInt[0][0]);
                break; // Wajib ada! Di C#, lupa `break;` langsung memicu error kompilasi CS0163

            case 2:
                // Menu 2 dipetakan ke baris indeks 1 (2 - 1 = 1)
                Console.WriteLine("STATUS: Barang Ditemukan via Switch-Case!");
                Console.WriteLine("RINCIAN PRODUK:");
                Console.WriteLine("- Nomor Urut : 2");
                Console.WriteLine("- Kode SKU   : " + barangString[1][0]);
                Console.WriteLine(string.Format("- Nama       : {0} ({1})", barangString[1][1], barangString[1][2]));
                Console.WriteLine("- Kategori   : " + barangString[1][3]);
                Console.WriteLine("- Harga      : Rp " + barangInt[1][0]);
                break;

            case 3:
                // Menu 3 dipetakan ke baris indeks 2 (3 - 1 = 2)
                Console.WriteLine("STATUS: Barang Ditemukan via Switch-Case!");
                Console.WriteLine("RINCIAN PRODUK:");
                Console.WriteLine("- Nomor Urut : 3");
                Console.WriteLine("- Kode SKU   : " + barangString[2][0]);
                Console.WriteLine(string.Format("- Nama       : {0} ({1})", barangString[2][1], barangString[2][2]));
                Console.WriteLine("- Kategori   : " + barangString[2][3]);
                Console.WriteLine("- Harga      : Rp " + barangInt[2][0]);
                break;

            default:
                // Jalur pengaman otomatis jika angka di luar 1..3 (C# juga mewajibkan `break;` di blok default!)
                Console.WriteLine("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!");
                Console.WriteLine("PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d. 3).");
                break;
        }

        Console.WriteLine("---------------------------------------------------");

        // ====================================================================
        // 6. SIMULASI 2: KASIR MEMILIH NOMOR MENU SALAH (NOMOR 99 -> DEFAULT)
        // ====================================================================
        int pilihanNomor2 = 99; // Simulasi salah input angka 99 yang tidak ada di papan menu
        Console.WriteLine("\n[SIMULASI 2: Kasir Memilih Nomor Menu Salah]");
        Console.WriteLine("NOMOR MENU DIPILIH : " + pilihanNomor2);

        switch (pilihanNomor2) {
            case 1:
                Console.WriteLine(string.Format("STATUS: Barang Ditemukan ({0})!", barangString[0][1]));
                break;
            case 2:
                Console.WriteLine(string.Format("STATUS: Barang Ditemukan ({0})!", barangString[1][1]));
                break;
            case 3:
                Console.WriteLine(string.Format("STATUS: Barang Ditemukan ({0})!", barangString[2][1]));
                break;
            default:
                // Karena 99 tidak cocok dengan case 1, 2, maupun 3, CLR langsung lompat ke blok default
                Console.WriteLine("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!");
                Console.WriteLine(string.Format("PESAN : Nomor {0} di luar jangkauan menu warung (1 s.d. 3)!", pilihanNomor2));
                break;
        }

        // ====================================================================
        // 7. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
        // ====================================================================
        Console.WriteLine("\n======================================================================");
        Console.WriteLine("[VERIFIKASI TUGAS & IDENTITAS]");
        Console.WriteLine("Versi Program             : " + versiProgram);
        Console.WriteLine("Pengembang Template       : " + namaPengembang);
        Console.WriteLine("Program diselesaikan oleh : " + namaMahasiswa);
        Console.WriteLine("NPM                       : " + npmMahasiswa);
        Console.WriteLine("Kelas                     : " + kelasMahasiswa);
        Console.WriteLine("======================================================================");

        // Catatan: `Main()` bertipe `void` sehingga selesai dengan exit code 0 secara otomatis.
        // Bila terjadi kegagalan fatal pada operasi runtime, gunakan `Environment.Exit(1);`.
    }
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai static void Main()]
      ├──> Inisialisasi `const string` identitas Aturan 12 & cetak Header Terminal
      ├──> Alokasi Jagged Array `barangString` dan `barangInt` di Managed Heap .NET
      ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3 via `string.Format`
      ├──> [Simulasi 1] Evaluasi `switch (2)` ──► Lompat langsung ke `case 2`
      │     ├──> Akses baris indeks `(2 - 1 = 1)`: Gula Pasir (Rp 18000)
      │     └──> `break;` ──► Wajib ada di C#, langsung keluar dari blok `switch`
      ├──> [Simulasi 2] Evaluasi `switch (99)` ──► Tidak ada `case` yang cocok
      │     └──> Masuk ke blok `default:` ──► Cetak pesan error defensif & `break;`
      └──> Cetak Footer Verifikasi Identitas (Aturan 12) ──► [Selesai, exit code 0]

 2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `using System;` & `Console.WriteLine(...)`:
      Namespace `System` menyediakan kelas dasar .NET seperti `Console` dan `String`.
      `Console.WriteLine()` menulis teks ke standar output terminal berikut karakter
      baris baru (padanan `std::cout << ... << std::endl` di C++).
    - `string.Format(...)` vs String Interpolation (`$"..."`):
      Pada C# 5 (`.NET Framework 4.8` / `csc.exe`), string interpolation `$"..."` belum
      tersedia (baru hadir di C# 6). Oleh karena itu, kita memakai `string.Format("{0}", ...)`
      berbasis indeks placeholder `{0}`, `{1}`, `{2}` yang aman dan kompatibel di semua versi C#.
    - Jagged Array (`string[][]`) vs Rectangular Array (`string[,]`):
      C# memiliki dua jenis array 2D: `string[,]` (persegi panjang, mirip C++) dan `string[][]`
      (Jagged Array, mirip Java/Kotlin). Kita memakai `string[][]` agar sintaks akses
      `barangString[baris][kolom]` tetap seragam lintas bahasa.
    - Keamanan `switch - case` di C#:
      Berbeda dari C++ dan Java yang membiarkan kode "bocor" diam-diam jika lupa `break;`,
      compiler C# langsung menolak kompilasi (`CS0163: Control cannot fall through`) bila ada
      blok `case` atau `default` non-kosong yang tidak ditutup `break;` atau `return;`.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
    - C++, Java, C#, PHP, JS, TS, Dart : Memakai `switch`, `case`, `break`, `default`.
    - Kotlin                           : Memakai ekspresi modern `when (pilihan) { 1 -> ... else -> ... }`.
    - Python                           : Memakai `match-case` (Python 3.10+) atau `if-elif-else`.
    - Cetak Layar                      : `cout << x << endl;` (C++) ↔ `Console.WriteLine(x);` (C#).
    - Entry Point                      : `int main()` (C++) ↔ `static void Main()` (C#).

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Memakai `$"..."` di Compiler C# 5 (`csc.exe` v4.8)**:
      Akan memicu compile error karena interpolasi `$` baru ada di C# 6+. Gunakan `string.Format` atau `+`.
    - **Menulis `static void main()` dengan `m` Huruf Kecil**:
      C# bersifat case-sensitive dan mewajibkan `Main()` dengan huruf `M` kapital!
    - **Lupa `break;` pada Blok `default:`**:
      Di C++, `break;` di akhir `default:` bersifat opsional; di C#, lupa `break;` pada
      `default:` tetap menyebabkan compile error CS0163.
    - **Lupa `new string[]` Saat Inisialisasi Jagged Array**:
      Menulis `{ { "B001", ... } }` tanpa `new string[]` di setiap baris hanya berlaku pada
      array `string[,]`, bukan `string[][]`.
 ============================================================================
*/
