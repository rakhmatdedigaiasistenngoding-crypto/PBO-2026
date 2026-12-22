/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1a (Prototype Variabel Tunggal Sekuensial)
 * Bahasa       : Kotlin (kotlinc-jvm 2.1.0)
 * Target UI    : Jetpack Compose (Aplikasi Android & Multiplatform Modern)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1A:
 * Ini adalah titik start paling dasar (level 0 menuju PBO) untuk belajar
 * bagaimana komputer menyimpan dan menampilkan data menggunakan variabel
 * tunggal secara sekuensial (berurutan dari atas ke bawah).
 * - Belum ada Array / List.
 * - Belum ada Percabangan (if / when).
 * - Belum ada Perulangan (for / while / do-while).
 * - Belum ada fungsi tambahan, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS KOTLIN):
 * Mengacu pada Official Kotlin Coding Conventions (JetBrains):
 * 1. camelCase        : Dipakai untuk nama variabel lokal (`val`/`var`),
 *                       parameter, dan nama fungsi (contoh: `main`, `nama1`,
 *                       `harga1`, `merk2`).
 * 2. PascalCase       : Dipakai untuk nama Class/Object/Interface saat nanti
 *                       masuk ke materi PBO (Versi 3a).
 * 3. UPPER_SNAKE_CASE : Standar resmi Kotlin untuk konstanta `const val` di
 *                       level top-level atau companion object (contoh:
 *                       `MAX_ITEM`, `PAJAK_PPN`).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut konvensi JetBrains, konstanta (`const val`) lazim
 * ditulis memakai UPPER_SNAKE_CASE. Namun, pada program ini variabel identitas
 * template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`,
 * `versiProgram`) ditulis memakai `val` lokal dengan `camelCase` sebagai
 * kompromi agar selaras dan konsisten dengan Aturan 12 lintas seluruh 9 bahasa.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Tanpa Pembungkus Class (Mirip C++): Berbeda dengan Java dan C# yang
 *   mewajibkan class sejak awal, Kotlin mengizinkan fungsi `fun main()` berdiri
 *   langsung di tingkat teratas (top-level) secara prosedural, sama persis
 *   seperti `int main()` di C++!
 * - Output Terminal & String Template: Fungsi `println(...)` adalah padanan
 *   dari `cout << ... << "\n"` di C++. Kotlin menyediakan fitur String Template
 *   (`"$nama1"`) sehingga kita tidak perlu mengetik operator `<<` atau `+`
 *   berulang kali.
 * - Tipe Data & Type Inference: Kotlin tetap statically-typed seperti C++,
 *   namun mendukung Type Inference (compiler otomatis menebak tipe data dari
 *   nilainya), dan tipe bilangan bulat ditulis `Int` (huruf `I` kapital).
 * - `val` vs `const`: Kata kunci `val` (value) di Kotlin membuat variabel
 *   bersifat read-only (hanya bisa diisi satu kali, mirip `const` lokal di
 *   C++), sedangkan `var` (variable) boleh diubah nilainya.
 * - Variabel vs Atribut & Fungsi vs Method: Di Versi 1a ini, `nama1`, `harga1`,
 *   dsb berstatus "Variabel" biasa di dalam fungsi prosedural `main()`. Nanti
 *   di Versi 3a (PBO), variabel tersebut menjadi "Atribut" (Property) dan
 *   fungsi di dalam class menjadi "Method".
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Program contoh dosen ini sengaja dibatasi hanya memuat 3 barang contoh
 * (Beras Ramos, Minyak Goreng, Mie Instan) dengan 4 atribut inti per barang
 * (`nama`, `merk`, `kategori`, `harga`). Atribut pelengkap seperti satuan,
 * stok, dan ukuran sengaja DIHILANGKAN agar mahasiswa berlatih menganalisis
 * kebutuhan data, memilih tipe data yang tepat, serta melengkapinya dengan
 * penamaan variabel unik berakhiran NPM pada tugas mandiri.
 */

// Catatan First-Introduction (Aturan 21): Paket `kotlin.io` (berisi `println`)
// serta tipe dasar `String` dan `Int` sudah otomatis tersedia secara default
// di Kotlin tanpa perlu menulis baris `import` atau `#include` seperti di C++.

fun main() { // Titik masuk utama (entry point) Kotlin; berdiri bebas di top-level layaknya `int main()` di C++
    // ========================================================================
    // 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
    // ========================================================================
    // Kata kunci `val` mengunci referensi variabel menjadi read-only (tidak bisa di-assign ulang).
    val namaPengembang: String = "Rakhmat Dedi G" // Identitas pengembang template/baseline dosen
    val namaMahasiswa: String  = "Budi Santoso"   // Template nama lengkap mahasiswa (wajib diganti saat tugas)
    val npmMahasiswa: String   = "22081010099"    // Template NPM mahasiswa sebagai penanda keaslian karya
    val kelasMahasiswa: String = "IF-26-PBO"      // Template kelas praktikum mahasiswa
    val versiProgram: String   = "Versi 1a"       // Label versi program yang sedang dieksekusi

    // ========================================================================
    // 2. DEKLARASI & INISIALISASI DATA BARANG (VARIABEL TUNGGAL SEKUENSIAL)
    // ========================================================================
    // Karena belum memakai Array/List maupun Class OOP, setiap data barang
    // disiapkan satu per satu secara eksplisit dengan `val` dan tipe data jelas.

    // --- Barang 1: Beras Ramos ---
    val nama1: String     = "Beras Ramos" // Tipe ditulis setelah nama variabel (`nama: Tipe`), bukan di depan seperti C++
    val merk1: String     = "Maknyuss"    // Menyimpan teks merk dagang produk ke-1
    val kategori1: String = "Sembako"     // Menyimpan kategori produk ke-1
    val harga1: Int       = 75000         // `Int` (I kapital) adalah bilangan bulat 32-bit untuk harga rupiah (Rp 75.000)

    // --- Barang 2: Minyak Goreng ---
    val nama2: String     = "Minyak Goreng" // Variabel mandiri terpisah untuk nama produk ke-2
    val merk2: String     = "Bimoli"        // Merk dagang produk ke-2
    val kategori2: String = "Sembako"       // Kategori produk ke-2
    val harga2: Int       = 18000           // Harga produk ke-2 dalam satuan rupiah (Rp 18.000)

    // --- Barang 3: Mie Instan ---
    val nama3: String     = "Mie Instan" // Variabel mandiri terpisah untuk nama produk ke-3
    val merk3: String     = "Indomie"    // Merk dagang produk ke-3
    val kategori3: String = "Makanan"    // Kategori produk ke-3
    val harga3: Int       = 3000         // Harga produk ke-3 dalam satuan rupiah (Rp 3.000)

    // [Catatan Missing Code]: Variabel satuan, stok, dan ukuran sengaja belum
    // dibuat di contoh dosen agar menjadi tantangan analisis bagi mahasiswa.

    // ========================================================================
    // 3. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    // ========================================================================
    // `println()` mencetak teks dan pindah baris otomatis (padanan `cout << ... << "\n"` di C++).
    // Tanda `$namaVariabel` di dalam tanda kutip disebut String Template (nilai variabel disisipkan langsung).
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR ($versiProgram)")
    println("Modul Praktikum : Variabel Tunggal Sekuensial Primitif [Kotlin]")
    println("Pengembang      : $namaPengembang")
    println("----------------------------------------------------------------------")
    println("[IDENTITAS MAHASISWA]")
    println("Nama  : $namaMahasiswa")
    println("NPM   : $npmMahasiswa")
    println("Kelas : $kelasMahasiswa")
    println("======================================================================")
    println() // Mencetak 1 baris kosong sebagai pemisah visual

    // ========================================================================
    // 4. CETAK DAFTAR DATA BARANG SECARA SEKUENSIAL (TANPA LOOP)
    // ========================================================================
    // Karena belum belajar perulangan (for/while), tiap barang dicetak manual satu per satu.
    println("=== [Kotlin] DATA BARANG WARUNG MAKMUR JAYA ===")
    println()

    // Cetak Barang 1
    println("1. $nama1 ($merk1)")
    println("   Kategori : $kategori1")
    println("   Harga    : Rp $harga1")
    println()

    // Cetak Barang 2
    println("2. $nama2 ($merk2)")
    println("   Kategori : $kategori2")
    println("   Harga    : Rp $harga2")
    println()

    // Cetak Barang 3
    println("3. $nama3 ($merk3)")
    println("   Kategori : $kategori3")
    println("   Harga    : Rp $harga3")
    println()

    // ========================================================================
    // 5. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
    // ====================================================================
    println("======================================================================")
    println("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]")
    println("Versi Program             : $versiProgram")
    println("Pengembang Template       : $namaPengembang")
    println("Diselesaikan oleh (Mhs)   : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("======================================================================")

    // Fungsi `main()` mengembalikan `Unit` (setara `void`) secara implisit dan
    // mengakhiri proses JVM dengan exit code 0. Untuk keluar paksa saat error fatal
    // di versi lanjut, Kotlin menggunakan `kotlin.system.exitProcess(1)`.
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [JVM menjalankan top-level fun main() via class pembangkitan Program_Kasir_1aKt]
       |
       v
    {{Siapkan variabel read-only (val) identitas Aturan 12:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Alokasi & inisialisasi 3 set variabel tunggal sekuensial (String & Int):
      Barang 1 (nama1..harga1), Barang 2 (nama2..harga2), Barang 3 (nama3..harga3)}}
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa menggunakan println & String Template/]
       |
       v
    [/Cetak rincian Barang 1, Barang 2, dan Barang 3 secara berurutan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [fun main() selesai -> JVM mengembalikan exit code 0 ke Sistem Operasi]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Top-Level `fun main()` & Kompilasi ke Bytecode JVM:
      Meskipun kita tidak menulis `class` secara manual seperti di Java/C#,
      compiler `kotlinc` tetap membungkus fungsi top-level `main()` ke dalam
      sebuah class JVM bernama `Program_Kasir_1aKt` di dalam file `.jar`. Jadi
      secara penulisan sebersih C++, namun tetap berjalan lintas platform di JVM.
      Untuk menghentikan program dengan kode error pada skenario fatal, Kotlin
      menyediakan `kotlin.system.exitProcess(1)` (pembungkus `System.exit(1)`).
    - String Template (`$variabel` dan `${ekspresi}`):
      Di C++ kita memakai `cout << a << b`, sedangkan di Java memakai `"a" + b`.
      Kotlin mempermudah keterbacaan lewat String Template: cukup awali nama
      variabel dengan simbol `$` di dalam kutip ganda (misal: `"Rp $harga1"`).
      Di balik layar, compiler Kotlin mengubahnya menjadi `StringBuilder` atau
      `invokedynamic` yang efisien di JVM.
    - Deklarasi Tipe Pascal (`nama: Tipe`) & Type Inference:
      Berbeda dari gaya C++/Java (`String nama1`), Kotlin menempatkan tipe
      data setelah titik dua (`val nama1: String`). Penulisan tipe secara
      eksplisit di Versi 1a ini bertujuan melatih kepekaan tipe data pemula,
      walaupun Kotlin sebenarnya bisa menebaknya otomatis (`val nama1 = "..."`).
    - `val` vs `var` & Tidak Wajib Titik Koma (`;`):
      Kotlin mendorong immutability: gunakan `val` jika nilai tidak berubah,
      dan `var` jika nilai perlu diperbarui (misal nanti saat menghitung total
      keranjang). Titik koma `;` di akhir baris bersifat opsional dan secara
      idiomatik tidak ditulis di Kotlin.
    - Kompromi `val` Template Identitas (Aturan 12 vs Aturan 4.3):
      Konstanta compile-time Kotlin (`const val`) memakai `UPPER_SNAKE_CASE`.
      Lima identitas di dalam `main()` memakai `val` bertipe `camelCase` agar
      seragam dengan Aturan 12 di seluruh 9 bahasa.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis tipe data di depan variabel (`String nama1 = ...`) atau memakai
      huruf kecil `int` (seperti di C++/Java): di Kotlin harus `val nama1: String`
      dan `Int` (huruf `I` kapital).
    - Mencoba mengubah nilai variabel `val` setelah diisi (misal `harga1 = 80000;`):
      compiler akan menolak dengan error `Val cannot be reassigned`.
    - Lupa menambahkan huruf `$` saat ingin mencetak nilai variabel di dalam
      string, sehingga yang tercetak di layar malah kata `"nama1"` secara literal.
    - Salah menyisipkan spasi di sekitar titik dua atau lupa kutip ganda `"..."`
      untuk tipe `String` (kutip tunggal `'...'` hanya untuk 1 karakter `Char`).
    - Lupa flag `-include-runtime` saat kompilasi `kotlinc`: tanpa flag ini,
      `.jar` hasil kompilasi tidak menyertakan Kotlin standard library dan akan
      gagal dengan `NoClassDefFoundError` saat dijalankan via `java -jar`.
 ============================================================================
*/
