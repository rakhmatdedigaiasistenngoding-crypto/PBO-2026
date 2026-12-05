/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: when / switch-case) - Edisi Kotlin
 * Bahasa       : Kotlin (Adaptasi dari Baseline C++)
 * Target UI    : Jetpack Compose (Modern Android Application)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c20:
 * Pada versi ini, kita belajar struktur PERCABANGAN MULTI-ARAH yang super ngebut
 * berbasis Nomor Urut Menu (Integer: 1, 2, 3...).
 * Di C++/Java/C#, struktur ini ditulis dengan `switch - case - break - default`.
 * Di Kotlin, padanan modernnya adalah ekspresi `when (...) { ... else -> ... }`!
 *
 * 💡 MENGAPA `when` DI KOTLIN LEBIH AMAN DARI `switch-case` C++?
 * 1. Di C++, jika kita lupa menulis `break;`, program akan mengalami *fall-through bug*
 *    (bocor ke `case` di bawahnya). Di Kotlin, `when` OTOMATIS berhenti setelah
 *    satu cabang cocok — tidak butuh `break;`!
 * 2. Input kasir berupa bilangan bulat (`Int`), sehingga cabang `1 ->`, `2 ->`, `3 ->`
 *    langsung dipetakan ke indeks matriks tanpa rantai `if - else if` yang panjang.
 *
 * 💡 STRUKTUR DATA & KOMPARASI C++ (ATURAN 13 - PROSEDURAL TANPA OOP & TANPA LOOP):
 * - Mirip C++ (`int main()`), Kotlin mendukung *Top-Level Function* `fun main()`,
 *   sehingga kita bisa menulis fungsi utama langsung tanpa pembungkus `class` wajib
 *   seperti pada Java atau C# 5. Namun kita tetap berada pada paradigma prosedural
 *   (BELUM membuat blueprint objek PBO).
 * - Tetap memakai matriks 2D homogen dari Versi 1b1:
 *   * `barangString` (`Array<Array<String>>`) : 3 baris x 4 kolom teks [Kode, Nama, Merk, Kategori]
 *   * `barangInt` (`Array<Array<Int>>`)       : 3 baris x 1 kolom angka [Harga]
 * - Rumus pemetaan koordinat: `indeksBaris = nomorMenu - 1` (Menu 1 -> Baris 0).
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - JETBRAINS KOTLIN CONVENTIONS):
 * 1. Nama File         : PascalCase dengan pemisah underscore agar seragam lintas
 *                        seri (`Program_Kasir_1c20.kt`).
 * 2. Variabel & Fungsi : `camelCase` (contoh: `barangString`, `pilihanNomor1`, `main`).
 * 3. Konstanta (`val`) : Menurut Kotlin Coding Conventions (Aturan 4.3), konstanta
 *                        compile-time (`const val`) lazimnya memakai `UPPER_SNAKE_CASE`
 *                        (misal: `MAX_BARANG`). Namun khusus variabel identitas template
 *                        Aturan 12 (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 *                        `kelasMahasiswa`, `versiProgram`), penamaan sengaja dikompromikan
 *                        ke `camelCase` agar seragam lintas bahasa dan disimpan via `val`.
 *
 * 💡 BATASAN KETAT PEDAGOGI:
 * Program ini SENGAJA BELUM MENGGUNAKAN LOOPING (`for`/`while`/`do-while`) dan
 * BELUM MENGGUNAKAN OOP (Class/Object PBO murni).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal (cabang `1` s.d. `3`) tanpa
 * atribut tambahan seperti ukuran, stok, maupun satuan produk. Mahasiswa bertugas
 * memperluas array 2D, melengkapi atribut yang dihilangkan, dan menambah cabang `when`.
 */

// Di Kotlin, `fun main()` adalah titik masuk eksekusi tanpa perlu pembungkus class (mirip `int main()` di C++).
fun main() {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Kata kunci `val` (read-only) di Kotlin adalah padanan `const` di C++ agar nilainya tidak dapat diubah.
    // (Kompromi Aturan 12 vs 4.3: pakai camelCase sesuai nama template wajib).
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 1c20"

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    // `println(...)` adalah padanan `cout << ... << endl;` di C++ (otomatis tersedia tanpa `#include`).
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram")
    println("Modul Praktikum: Menu Pilihan Cepat via ID Angka (Switch-Case)")
    println("======================================================================")
    println("[IDENTITAS PENGEMBANG & MAHASISWA]")
    println("Pengembang : $namaPengembang")
    println("Kelas      : $kelasMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Nama       : $namaMahasiswa")
    println("======================================================================")

    // ========================================================================
    // 3. DEKLARASI & INISIALISASI MATRIKS 2-DIMENSI (3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Di Kotlin, matriks 2D dibuat memakai fungsi `arrayOf(arrayOf(...))` (padanan `string[3][4]` di C++).
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    val barangString: Array<Array<String>> = arrayOf(
        arrayOf("B001", "Beras Maknyuss", "Maknyuss", "Sembako"),
        arrayOf("B002", "Gula Pasir", "Gulaku", "Sembako"),
        arrayOf("B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako")
    )

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga]
    val barangInt: Array<Array<Int>> = arrayOf(
        arrayOf(75000),
        arrayOf(18000),
        arrayOf(28000)
    )

    // ========================================================================
    // 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
    // ========================================================================
    // Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
    // Fitur String Template `${...}` di Kotlin menggantikan berantai `<<` pada `cout` di C++.
    println("\n=== [KOTLIN] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===")
    println("1. ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}")
    println("2. ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}")
    println("3. ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}")
    println("===================================================")

    // ========================================================================
    // 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
    // ========================================================================
    val pilihanNomor1 = 2 // Simulasi kasir menekan angka 2 (Gula Pasir)
    println("\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]")
    println("NOMOR MENU DIPILIH : $pilihanNomor1")

    // `when (pilihanNomor1)` di Kotlin adalah padanan `switch (pilihanNomor1)` di C++.
    // Setiap cabang memakai tanda panah `->`, dan `else` berperan sebagai `default:` di C++.
    when (pilihanNomor1) {
        1 -> {
            // Menu 1 dipetakan ke baris indeks 0 (1 - 1 = 0)
            println("STATUS: Barang Ditemukan via Switch-Case!")
            println("RINCIAN PRODUK:")
            println("- Nomor Urut : 1")
            println("- Kode SKU   : ${barangString[0][0]}")
            println("- Nama       : ${barangString[0][1]} (${barangString[0][2]})")
            println("- Kategori   : ${barangString[0][3]}")
            println("- Harga      : Rp ${barangInt[0][0]}")
            // Tidak perlu `break`! Kotlin otomatis keluar dari blok `when` setelah cabang ini selesai.
        }

        2 -> {
            // Menu 2 dipetakan ke baris indeks 1 (2 - 1 = 1)
            println("STATUS: Barang Ditemukan via Switch-Case!")
            println("RINCIAN PRODUK:")
            println("- Nomor Urut : 2")
            println("- Kode SKU   : ${barangString[1][0]}")
            println("- Nama       : ${barangString[1][1]} (${barangString[1][2]})")
            println("- Kategori   : ${barangString[1][3]}")
            println("- Harga      : Rp ${barangInt[1][0]}")
        }

        3 -> {
            // Menu 3 dipetakan ke baris indeks 2 (3 - 1 = 2)
            println("STATUS: Barang Ditemukan via Switch-Case!")
            println("RINCIAN PRODUK:")
            println("- Nomor Urut : 3")
            println("- Kode SKU   : ${barangString[2][0]}")
            println("- Nama       : ${barangString[2][1]} (${barangString[2][2]})")
            println("- Kategori   : ${barangString[2][3]}")
            println("- Harga      : Rp ${barangInt[2][0]}")
        }

        else -> {
            // Padanan blok `default:` di C++ sebagai jalur pengaman jika angka di luar 1..3
            println("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!")
            println("PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d. 3).")
        }
    }

    println("---------------------------------------------------")

    // ========================================================================
    // 6. SIMULASI 2: KASIR MEMILIH NOMOR MENU SALAH (NOMOR 99 -> ELSE/DEFAULT)
    // ========================================================================
    val pilihanNomor2 = 99 // Simulasi salah input angka 99 yang tidak ada di papan menu
    println("\n[SIMULASI 2: Kasir Memilih Nomor Menu Salah]")
    println("NOMOR MENU DIPILIH : $pilihanNomor2")

    when (pilihanNomor2) {
        1 -> println("STATUS: Barang Ditemukan (${barangString[0][1]})!")
        2 -> println("STATUS: Barang Ditemukan (${barangString[1][1]})!")
        3 -> println("STATUS: Barang Ditemukan (${barangString[2][1]})!")
        else -> {
            // Karena 99 tidak cocok dengan 1, 2, maupun 3, eksekusi langsung masuk ke `else ->`
            println("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!")
            println("PESAN : Nomor $pilihanNomor2 di luar jangkauan menu warung (1 s.d. 3)!")
        }
    }

    // ========================================================================
    // 7. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    println("\n======================================================================")
    println("[VERIFIKASI TUGAS & IDENTITAS]")
    println("Versi Program             : $versiProgram")
    println("Pengembang Template       : $namaPengembang")
    println("Program diselesaikan oleh : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("======================================================================")

    // Catatan: `fun main()` di Kotlin bertipe `Unit` (mirip `void`, tidak memakai `return 0`).
    // Jika suatu saat perlu keluar paksa dengan kode error fatal, panggil `kotlin.system.exitProcess(1)`.
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai fun main()]
      ├──> Inisialisasi `val` identitas Aturan 12 & cetak Header Terminal
      ├──> Alokasi array 2D `barangString` dan `barangInt` via `arrayOf(...)`
      ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3
      ├──> [Simulasi 1] Evaluasi `when (2)` ──► Lompat langsung ke cabang `2 ->`
      │     ├──> Akses baris indeks `(2 - 1 = 1)`: Gula Pasir (Rp 18000)
      │     └──> Keluar otomatis dari blok `when` (tanpa perlu `break`)
      ├──> [Simulasi 2] Evaluasi `when (99)` ──► Tidak ada cabang yang cocok
      │     └──> Masuk ke cabang `else ->` ──► Cetak pesan error defensif
      └──> Cetak Footer Verifikasi Identitas (Aturan 12) ──► [Selesai, exit code 0]

 2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `kotlin.io.println(...)` & String Template (`$var` / `${expr}`):
      Paket `kotlin.io` dimuat otomatis tanpa `import` manual. String template `$`
      memungkinkan penyisipan variabel atau elemen array `${barangString[0][1]}` langsung
      di dalam tanda kutip ganda, membuat kode jauh lebih ringkas daripada operator `+`
      atau rantai `<<` di C++.
    - Arsitektur `when` di Memori JVM:
      Untuk nilai integer rapat (1, 2, 3), compiler `kotlinc` mengompilasi `when` menjadi
      bytecode `tableswitch` di JVM (O(1) Jump Table), sama cepatnya dengan `switch` C++!
      Keunggulan Kotlin: *zero fall-through* sehingga cabang tidak pernah bocor ke cabang
      berikutnya meski tanpa kata kunci `break`.
    - `val` vs `var`:
      `val` (*value*) bersifat read-only (hanya bisa di-assign sekali), sedangkan `var`
      (*variable*) dapat diubah nilainya. Menggunakan `val` secara default mencegah bug
      perubahan data tidak disengaja.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
    - C++, Java, C#, PHP, JS, TS, Dart : Memakai `switch`, `case`, `break`, `default`.
    - Kotlin                           : Memakai `when (pilihan) { 1 -> ... else -> ... }`.
    - Python                           : Memakai `match-case` (Python 3.10+) atau `if-elif-else`.
    - Cetak Layar                      : `cout << x << endl;` (C++) ↔ `println(x)` (Kotlin).
    - Konstanta Lokal                  : `const string` (C++) ↔ `val` (Kotlin).

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Menulis `switch` atau `default:` di Kotlin**:
      Kotlin tidak mengenal keyword `switch`, `case`, maupun `default`. Gunakan `when`
      dengan operator panah `->` dan cabang penutup `else ->`.
    - **Lupa Kurung Kurawal `{ ... }` pada Cabang Multi-Baris**:
      Jika sebuah cabang `1 ->` menjalankan lebih dari satu baris kode (misalnya 6 baris
      `println`), seluruh baris tersebut WAJIB dibungkus kurung kurawal `{ ... }`.
    - **Memakai `$barangString[0][1]` Tanpa `{}`**:
      Jika mengakses elemen array di dalam string template, wajib memakai kurung kurawal:
      `${barangString[0][1]}`. Tanpa `{}`, Kotlin hanya mencetak alamat array diikuti `[0][1]`.
    - **Off-by-One Error**:
      Nomor menu dimulai dari `1`, sedangkan indeks array dimulai dari `0` (`nomorMenu - 1`).
 ============================================================================
*/
