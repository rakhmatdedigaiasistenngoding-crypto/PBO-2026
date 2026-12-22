/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : Kotlin (JVM 2.1.0)
 * Target UI    : Jetpack Compose (Aplikasi Modern Android & Multiplatform)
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
 * - Belum ada Percabangan (if / when), Input User, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS KOTLIN):
 * Mengacu pada Official Kotlin Coding Conventions (JetBrains):
 * 1. camelCase        : Wajib untuk variabel lokal, array lokal, dan fungsi
 *                       (contoh: `kode`, `nama`, `harga`, `main`).
 * 2. PascalCase       : Wajib untuk nama Class saat memasuki materi PBO murni
 *                       pada Versi 3a nanti.
 * 3. UPPER_SNAKE_CASE : Wajib untuk konstanta kapasitas/nilai tetap tingkat
 *                       atas atau konstanta tetap (`JUMLAH_BARANG`).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut konvensi Kotlin, konstanta tetap lazim memakai
 * UPPER_SNAKE_CASE (seperti `JUMLAH_BARANG` di bawah). Namun, lima nilai tetap
 * identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 * `kelasMahasiswa`, `versiProgram`) sengaja ditulis memakai `camelCase` sebagai
 * kompromi agar penamaan identitas Aturan 12 seragam di 9 bahasa proyek.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Klarifikasi Struktur Bahasa vs Paradigma Prosedural:
 *   Sama seperti C++ (`int main()`), Kotlin mengizinkan fungsi `fun main()`
 *   berdiri langsung di tingkat file (top-level function) tanpa harus
 *   dibungkus `class` terlebih dahulu seperti Java atau C#. Program Versi 1b
 *   ini masih berparadigma prosedural murni.
 * - Padanan Output: `println(...)` adalah padanan dari `cout << ... << "\n"` di
 *   C++, dan Kotlin mendukung String Template (`$nama` atau `${kode[0]}`) yang
 *   jauh lebih ringkas dibanding rantai `<<` milik C++.
 * - Variabel Array vs Atribut: Array paralel `kode`, `nama`, `harga` masih
 *   berupa variabel lokal di dalam `main()`. Nanti di Versi 3a (PBO), data tiap
 *   barang akan disatukan menjadi "Property" di dalam sebuah Class produk.
 * - Fungsi vs Method: `fun main()` di sini masih fungsi prosedural bebas,
 *   belum menjadi "Method" milik sebuah objek.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 array inti (`kode`, `nama`, `merk`,
 * `kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * array pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

fun main() { // Titik masuk utama (entry point) program Kotlin; sama seperti `int main()` di C++ tanpa pembungkus class
    // ========================================================================
    // 1. KONSTANTA KAPASITAS & TEMPLATE IDENTITAS (ATURAN 12)
    // ========================================================================
    // `val` (read-only value) di Kotlin adalah padanan `const` di C++ untuk nilai lokal yang tidak diubah lagi.
    val JUMLAH_BARANG = 3 // Kapasitas tetap array (3 petak memori: indeks 0, 1, dan 2)

    // Lima variabel read-only identitas memakai camelCase sesuai kompromi Aturan 12.
    val namaPengembang: String = "Rakhmat Dedi G" // Nama pengembang baseline contoh dosen
    val namaMahasiswa: String  = "Budi Santoso"   // Template nama mahasiswa (wajib diganti saat tugas)
    val npmMahasiswa: String   = "22081010099"    // Template NPM mahasiswa sebagai watermark keaslian
    val kelasMahasiswa: String = "IF-26-PBO"      // Template kelas praktikum mahasiswa
    val versiProgram: String   = "Versi 1b"       // Label versi program yang sedang berjalan

    // ========================================================================
    // 2. DEKLARASI ARRAY 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
    // ========================================================================
    // Di Kotlin, `Array(ukuran) { "" }` membuat array String berukuran tetap 3 dengan isi awal string kosong "".
    // `IntArray(ukuran)` membuat array primitif `int[]` di JVM (hemat memori, padanan `int harga[3]` di C++).
    // Catatan: `val` mengunci referensi array-nya, tetapi ISI elemen di dalamnya (`kode[0] = ...`) tetap bisa diubah!
    val kode     = Array(JUMLAH_BARANG) { "" } // Array 1D String untuk menampung Kode SKU tiap barang
    val nama     = Array(JUMLAH_BARANG) { "" } // Array 1D String untuk menampung Nama produk
    val merk     = Array(JUMLAH_BARANG) { "" } // Array 1D String untuk menampung Merk dagang
    val kategori = Array(JUMLAH_BARANG) { "" } // Array 1D String untuk menampung Kategori produk
    val harga    = IntArray(JUMLAH_BARANG)     // Array 1D primitif Int untuk Harga satuan rupiah (default 0)

    // ========================================================================
    // 3. INISIALISASI ELEMEN ARRAY MANUAL PER INDEKS (ZERO-BASED INDEXING)
    // ========================================================================
    // Sama seperti C++, indeks array di Kotlin SELALU dimulai dari 0, bukan 1.
    // Jadi kapasitas 3 berarti indeks yang sah hanyalah [0], [1], dan [2].

    // --- Elemen Indeks [0]: Produk ke-1 (Beras Ramos) ---
    kode[0]     = "BRG01"       // Mengisi laci ke-0 pada array `kode`
    nama[0]     = "Beras Ramos" // Mengisi laci ke-0 pada array `nama`
    merk[0]     = "Maknyuss"    // Mengisi laci ke-0 pada array `merk`
    kategori[0] = "Sembako"     // Mengisi laci ke-0 pada array `kategori`
    harga[0]    = 75000         // Mengisi laci ke-0 pada array `harga` (Rp 75.000)

    // --- Elemen Indeks [1]: Produk ke-2 (Gula Pasir Putih) ---
    kode[1]     = "BRG02"            // Mengisi laci ke-1 pada array `kode`
    nama[1]     = "Gula Pasir Putih" // Mengisi laci ke-1 pada array `nama`
    merk[1]     = "Gulaku"           // Mengisi laci ke-1 pada array `merk`
    kategori[1] = "Sembako"          // Mengisi laci ke-1 pada array `kategori`
    harga[1]    = 18000              // Mengisi laci ke-1 pada array `harga` (Rp 18.000)

    // --- Elemen Indeks [2]: Produk ke-3 (Mie Instan) ---
    kode[2]     = "BRG06"      // Mengisi laci ke-2 pada array `kode`
    nama[2]     = "Mie Instan" // Mengisi laci ke-2 pada array `nama`
    merk[2]     = "Indomie"    // Mengisi laci ke-2 pada array `merk`
    kategori[2] = "Makanan"    // Mengisi laci ke-2 pada array `kategori`
    harga[2]    = 3000         // Mengisi laci ke-2 pada array `harga` (Rp 3.000)

    // [Catatan Missing Code]: Array pelengkap (seperti satuan, stok, dan
    // ukuran) sengaja belum dibuat agar menjadi latihan analisis mahasiswa.

    // ========================================================================
    // 4. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    // ========================================================================
    // `println()` mencetak teks dan otomatis pindah baris (padanan `cout << ... << "\n"` di C++).
    // Di String Template Kotlin, variabel tunggal memakai `$nama`, sedangkan akses indeks array wajib memakai `${kode[0]}`.
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR ($versiProgram)")
    println("Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [Kotlin]")
    println("Pengembang      : $namaPengembang")
    println("----------------------------------------------------------------------")
    println("[IDENTITAS MAHASISWA]")
    println("Nama  : $namaMahasiswa")
    println("NPM   : $npmMahasiswa")
    println("Kelas : $kelasMahasiswa")
    println("======================================================================")
    println() // Mencetak 1 baris kosong sebagai pemisah visual sebelum daftar barang

    // ========================================================================
    // 5. CETAK DATA BARANG DARI ARRAY PARALEL (MANUAL TANPA LOOPING)
    // ========================================================================
    // Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
    // per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
    println("=== [Kotlin] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===")
    println()

    // Cetak Barang pada Indeks [0]
    println("1. [${kode[0]}] ${nama[0]} (${merk[0]})")
    println("   Kategori : ${kategori[0]}")
    println("   Harga    : Rp ${harga[0]}")
    println()

    // Cetak Barang pada Indeks [1]
    println("2. [${kode[1]}] ${nama[1]} (${merk[1]})")
    println("   Kategori : ${kategori[1]}")
    println("   Harga    : Rp ${harga[1]}")
    println()

    // Cetak Barang pada Indeks [2]
    println("3. [${kode[2]}] ${nama[2]} (${merk[2]})")
    println("   Kategori : ${kategori[2]}")
    println("   Harga    : Rp ${harga[2]}")
    println()

    // ========================================================================
    // 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
    // ========================================================================
    println("======================================================================")
    println("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]")
    println("Versi Program             : $versiProgram")
    println("Pengembang Template       : $namaPengembang")
    println("Diselesaikan oleh (Mhs)   : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("======================================================================")
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [Masuk ke top-level function fun main()]
       |
       v
    {{Siapkan val JUMLAH_BARANG = 3 serta 5 val identitas:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Alokasi 5 Array 1D paralel:
      kode, nama, merk, kategori via Array(3) { "" } dan harga via IntArray(3)}}
       |
       v
    [Isi elemen array secara sekuensial untuk indeks [0], [1], dan [2]]
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa via println + String Template/]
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
    - Konsep Baru Perdana: `Array(n) { "" }` vs `IntArray(n)` & `arrayOfNulls`:
      Di Kotlin, tipe `String` secara default bersifat *non-nullable* (tidak
      boleh bernilai `null`). Oleh karena itu, pembuatan array kosong memakai
      konstruktor `Array(JUMLAH_BARANG) { "" }` agar setiap sel langsung berisi
      teks kosong `""` yang aman dari `NullPointerException`.
      Sementara untuk angka bulat, Kotlin menyediakan `IntArray(n)` (kompilasi
      ke `int[]` primitif JVM) yang bebas overhead *boxing* dibanding `Array<Int>`.
    - String Template dengan Ekspresi (`${kode[0]}`):
      Jika mencetak variabel biasa, cukup tulis `$namaMahasiswa`. Namun jika
      mencetak elemen array seperti `kode[0]`, WAJIB dibungkus kurung kurawal
      `${kode[0]}`! Jika ditulis `$kode[0]`, Kotlin hanya mencetak alamat
      referensi objek array diikuti teks literal `"[0]"`.
    - Mengapa Memakai `val` pada Array, Bukan `var`?:
      `val` mengunci referensi wadah array agar tidak diganti dengan array lain,
      tetapi isi elemen di dalam array (`kode[0] = "BRG01"`) tetap bisa diubah
      karena sifat array di Kotlin adalah *mutable elements, fixed size*.
    - Komparasi dengan C++ (Aturan 13):
      C++ memakai `string nama[3];` sedangkan Kotlin memakai `Array(3) { "" }`.
      Di C++, `string[3]` menempati stack lokal, sedangkan di Kotlin `Array`
      adalah objek di heap JVM dengan pemeriksaan batas indeks otomatis.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa Kurung Kurawal di String Template (`"$harga[0]"`):
      Menulis `"Rp $harga[0]"` akan menghasilkan output aneh seperti
      `Rp [I@1b6d3586[0]`, bukan `Rp 75000`. Wajib tulis `"Rp ${harga[0]}"`!
    - ArrayIndexOutOfBoundsException:
      Mengakses `kode[3]` pada array berkapasitas `3` akan langsung melempar
      `ArrayIndexOutOfBoundsException` saat runtime karena indeks sah adalah 0..2.
    - Salah Memilih `Array<Int>` vs `IntArray`:
      Pemula sering memakai `arrayOfNulls<Int>(3)` lalu bingung harus menulis
      tanda `!!` atau `?` karena tipe elemennya menjadi `Int?` (nullable).
      Memakai `IntArray(3)` dan `Array(3) { "" }` menjaga kode tetap bersih.
    - Memaksa Menambah Titik Koma `;` atau `class` Pembungkus:
      Kotlin tidak mewajibkan `;` di akhir baris dan tidak mewajibkan `class`
      untuk `fun main()`.
 ============================================================================
*/
