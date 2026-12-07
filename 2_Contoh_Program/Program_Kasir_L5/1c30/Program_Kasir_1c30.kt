/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi Kotlin
 * Bahasa       : Kotlin 2.1.0 (JVM - Komparasi Sintaks dari Baseline C++)
 * Target UI    : Jetpack Compose (Aplikasi Modern Android / Desktop)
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
 *   * barangString (3x4) : Array<Array<String>> [Kode, Nama, Merk, Kategori]
 *   * barangInt (3x1)    : Array<IntArray> [Harga]
 * - Sama seperti C++, Kotlin mengizinkan fungsi top-level `fun main()` berdiri
 *   langsung tanpa harus dibungkus `class` (berbeda dengan Java & C# yang wajib
 *   memakai wadah `class` pembungkus). Program ini masih PROSEDURAL MURNI!
 * - Pencocokan Kode Barang menggunakan `if - else if - else` dengan operator `==`.
 *   Di Kotlin, `==` pada `String` membandingkan isi teks (otomatis memanggil
 *   `.equals()` secara null-safe), sehingga terasa natural seperti `std::string` di C++.
 * - Aturan 13 (Transisi Terminologi Menuju PBO):
 *   Variabel lokal seperti `nama1` atau `harga1` di sini masih berdiri sendiri
 *   secara prosedural; nanti di Seri 3a variabel semacam ini akan dibungkus
 *   menjadi *Atribut / Property* milik sebuah objek.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - KOTLIN CODING CONVENTIONS):
 * 1. Nama File     : PascalCase (secara resmi Kotlin menyarankan ProgramKasir.kt,
 *                    namun proyek modul kasus ini memakai pemisah underscore
 *                    Program_Kasir_1c30.kt agar konsisten lintas 9 bahasa).
 * 2. Variabel/Fungsi: camelCase (contoh: barangString, pilihanKode1, totalTagihan).
 * 3. Konstanta     : Menurut Kotlin Coding Conventions (Aturan 4.3), konstanta
 *                    compile-time (`const val`) lazimnya memakai UPPER_SNAKE_CASE
 *                    (misal: MAX_ITEM). Namun khusus 5 variabel identitas template
 *                    Aturan 12 (namaPengembang, namaMahasiswa, npmMahasiswa,
 *                    kelasMahasiswa, versiProgram), penamaan sengaja memakai
 *                    camelCase (`val` lokal) agar seragam di seluruh template
 *                    tugas mahasiswa lintas bahasa.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 */

// Kotlin otomatis mengimpor paket kotlin.* dan kotlin.io.* (termasuk println, String, arrayOf),
// sehingga tidak butuh `#include <iostream>` atau `#include <string>` seperti C++.
// Catatan: Untuk keluar dengan kode error fatal, Kotlin menyediakan `kotlin.system.exitProcess(1)`.

fun main() { // Fungsi top-level prosedural tanpa pembungkus class (sama ringkasnya dengan `int main()` di C++)
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Kata kunci `val` (value / read-only) adalah padanan `const` lokal di C++
    // agar nilai variabel tidak bisa diubah ulang setelah diinisialisasi.
    // (Kompromi Aturan 12 vs 4.3: pakai camelCase sesuai nama template wajib).
    val namaPengembang: String = "Rakhmat Dedi G"
    val namaMahasiswa: String  = "Budi Santoso"
    val npmMahasiswa: String   = "22081010099"
    val kelasMahasiswa: String = "IF-26-PBO"
    val versiProgram: String   = "Versi 1c30"

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    // `println(...)` adalah padanan `cout << ... << endl` di C++.
    // String template `$versiProgram` menyisipkan isi variabel langsung ke dalam teks.
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram")
    println("Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal")
    println("======================================================================")
    println("[IDENTITAS PENGEMBANG & MAHASISWA]")
    println("Pengembang : $namaPengembang")
    println("Kelas      : $kelasMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Nama       : $namaMahasiswa")
    println("======================================================================")

    // ========================================================================
    // 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    // Di Kotlin, matriks dibuat dengan fungsi bawaan `arrayOf(...)` bersarang.
    val barangString: Array<Array<String>> = arrayOf(
        arrayOf("B001", "Beras Maknyuss", "Maknyuss", "Sembako"),
        arrayOf("B002", "Gula Pasir", "Gulaku", "Sembako"),
        arrayOf("B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako")
    )

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
    // `intArrayOf(...)` menyimpan primitif `int[]` JVM (lebih hemat memori daripada Array<Int>).
    val barangInt: Array<IntArray> = arrayOf(
        intArrayOf(75000),
        intArrayOf(18000),
        intArrayOf(28000)
    )

    // ========================================================================
    // 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
    // ========================================================================
    // Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
    println("\nDAFTAR PRODUK PILIHAN DI ETALASE:")
    println("1. [${barangString[0][0]}] ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}")
    println("2. [${barangString[1][0]}] ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}")
    println("3. [${barangString[2][0]}] ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}")
    println("======================================================================")

    // ========================================================================
    // 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
    // ========================================================================
    println("\n[MEMULAI PENGISIAN KERANJANG BELANJA]")

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 1 ---
    // ------------------------------------------------------------------------
    val pilihanKode1: String = "B001" // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
    val qty1: Int = 2                 // Simulasi jumlah beli = 2

    // Kata kunci `var` (variable / mutable) dipakai karena nilainya akan diisi ulang
    // oleh cabang `if - else if` di bawah (berbeda dengan `val` yang bersifat tetap).
    var nama1: String = "Barang Tidak Ditemukan"
    var merk1: String = "-"
    var harga1: Int = 0
    var subtotal1: Int = 0

    // Pencocokan kode barang Slot 1 memakai rantai percabangan if-else if.
    // Komparasi C++: Di Kotlin, `==` membandingkan isi teks seperti `std::string` C++.
    if (pilihanKode1 == barangString[0][0]) {
        nama1 = barangString[0][1]
        merk1 = barangString[0][2]
        harga1 = barangInt[0][0]
    } else if (pilihanKode1 == barangString[1][0]) {
        nama1 = barangString[1][1]
        merk1 = barangString[1][2]
        harga1 = barangInt[1][0]
    } else if (pilihanKode1 == barangString[2][0]) {
        nama1 = barangString[2][1]
        merk1 = barangString[2][2]
        harga1 = barangInt[2][0]
    } else {
        // Jalur pengaman defensif jika kode produk tidak terdaftar di katalog
        nama1 = "Barang Tidak Ditemukan"
        merk1 = "-"
        harga1 = 0
    }

    // Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
    if (qty1 > 0) {
        subtotal1 = qty1 * harga1
    }

    println("--- Slot Belanja 1 Ditambahkan ---")
    println("Item      : [$pilihanKode1] $nama1 ($merk1)")
    println("Harga     : Rp $harga1")
    println("Kuantitas : $qty1")
    println("Subtotal  : Rp $subtotal1")

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 2 ---
    // ------------------------------------------------------------------------
    val pilihanKode2: String = "B002" // Simulasi kasir memilih Kode B002 (Gula Pasir)
    val qty2: Int = 3                 // Simulasi jumlah beli = 3

    // Variabel penampung data Slot 2
    var nama2: String = "Barang Tidak Ditemukan"
    var merk2: String = "-"
    var harga2: Int = 0
    var subtotal2: Int = 0

    // Pencocokan kode barang Slot 2 (salinan logika yang sama untuk slot berbeda)
    if (pilihanKode2 == barangString[0][0]) {
        nama2 = barangString[0][1]
        merk2 = barangString[0][2]
        harga2 = barangInt[0][0]
    } else if (pilihanKode2 == barangString[1][0]) {
        nama2 = barangString[1][1]
        merk2 = barangString[1][2]
        harga2 = barangInt[1][0]
    } else if (pilihanKode2 == barangString[2][0]) {
        nama2 = barangString[2][1]
        merk2 = barangString[2][2]
        harga2 = barangInt[2][0]
    } else {
        nama2 = "Barang Tidak Ditemukan"
        merk2 = "-"
        harga2 = 0
    }

    // Hitung subtotal Slot 2
    if (qty2 > 0) {
        subtotal2 = qty2 * harga2
    }

    println("\n--- Slot Belanja 2 Ditambahkan ---")
    println("Item      : [$pilihanKode2] $nama2 ($merk2)")
    println("Harga     : Rp $harga2")
    println("Kuantitas : $qty2")
    println("Subtotal  : Rp $subtotal2")

    // ========================================================================
    // 6. AKUMULASI GRAND TOTAL BELANJA
    // ========================================================================
    val totalTagihan: Int = subtotal1 + subtotal2

    // ========================================================================
    // 7. CETAK STRUK BELANJA KASIR TERPADU
    // ========================================================================
    println("\n======================================================================")
    println("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ")
    println("======================================================================")
    println("Kasir : $namaPengembang")
    println("----------------------------------------------------------------------")
    println("1. $nama1 ($merk1)")
    println("   $qty1 x Rp $harga1 = Rp $subtotal1")
    println("2. $nama2 ($merk2)")
    println("   $qty2 x Rp $harga2 = Rp $subtotal2")
    println("----------------------------------------------------------------------")
    println("TOTAL TAGIHAN KESELURUHAN : Rp $totalTagihan")
    println("======================================================================")
    println("Terima kasih telah berbelanja di Warung Makmur Jaya!")

    // ========================================================================
    // 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    println("======================================================================")
    println("[VERIFIKASI TUGAS & IDENTITAS]")
    println("Versi Program             : $versiProgram")
    println("Pengembang Template       : $namaPengembang")
    println("Program diselesaikan oleh : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("======================================================================")
    // Program selesai normal (exit code 0). Bila terjadi galat fatal di skenario I/O,
    // gunakan `kotlin.system.exitProcess(1)` agar OS menerima exit code 1.
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai fun main()]
      ├──> Inisialisasi val identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi matriks Array<Array<String>> barangString & Array<IntArray> barangInt
      ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
      ├──> [Slot 1] Cocokkan kode "B001" via == ──► subtotal1 = 2 * 75000 = 150000
      ├──> [Slot 2] Cocokkan kode "B002" via == ──► subtotal2 = 3 * 18000 = 54000
      ├──> [Total] Akumulasi Grand Total: totalTagihan = 150000 + 54000 = 204000
      ├──> Cetak Struk Transaksi Belanja Warung Makmur Jaya
      ├──> Cetak Footer Verifikasi Tugas & Identitas (Aturan 12)
      └──> [Selesai normal dengan exit code 0]

 2. BEDAH MENDALAM PUSTAKA & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `val` vs `var` di Kotlin:
      `val` (*value*) mengunci referensi variabel agar *read-only* (sepadan dengan
      `const` lokal di C++ atau `final` di Java). `var` (*variable*) mengizinkan
      nilai diubah ulang (*mutable*). Membiasakan `val` secara default mencegah bug
      perubahan nilai yang tidak disengaja.
    - `arrayOf(...)` dan `intArrayOf(...)`:
      Tidak seperti C++ (`int a[3][1] = {{75000}, ...}`) atau Java (`new int[][]`),
      Kotlin tidak memakai kurung kurawal `{...}` untuk literal array karena kurung
      kurawal di Kotlin dicadangkan untuk blok lambda. Sebagai gantinya, Kotlin
      menyediakan fungsi pabrik standar `arrayOf()` dan `intArrayOf()` (yang di
      JVM dikompilasi menjadi array primitif `int[]` tanpa *boxing* ke `Integer`).
    - String Template (`$var` dan `${ekspresi}`):
      Alih-alih menggabungkan banyak tanda `+` atau `<<`, Kotlin menyisipkan
      variabel langsung ke dalam string dengan awalan `$`. Untuk akses elemen array
      seperti `barangString[0][0]`, wajib memakai kurung kurawal `${barangString[0][0]}`.
    - Alokasi Slot Statis vs Duplikasi Kode:
      Blok Slot 1 dan Slot 2 memiliki struktur percabangan kembar. Masalah duplikasi
      kode ini nanti diselesaikan di Seri 1d dengan perulangan dan di Seri 2a dengan
      fungsi/prosedur (prinsip DRY - Don't Repeat Yourself).

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Struktur File     : C++ `int main()` dan Kotlin `fun main()` sama-sama bebas
                          tanpa pembungkus `class`; Java & C# wajib memakai `class`.
    - Deklarasi Tipe    : C++ `int qty1 = 2;` (tipe di kiri) $\rightarrow$ Kotlin
                          `val qty1: Int = 2` (nama di kiri, tipe di kanan setelah `:`).
    - Perbandingan Teks : Keduanya memakai `==` untuk membandingkan isi teks
                          (`std::string` di C++ dan `String` di Kotlin), berbeda
                          dari Java yang wajib memakai `.equals()`.
    - Exit Fatal        : C++ `return 1;` di `main()` $\rightarrow$ Kotlin memakai
                          `kotlin.system.exitProcess(1)`.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Lupa Kurung Kurawal pada String Template Array**:
      Menulis `"$barangString[0][0]"` hanya mencetak alamat objek array diikuti teks
      `"[0][0]"`. Wajib menulis `"${barangString[0][0]}"`.
    - **Mencoba Mengubah Nilai Variabel `val`**:
      Jika `nama1` dideklarasikan sebagai `val`, pengisian ulang di dalam blok `if`
      akan langsung gagal kompilasi (`Val cannot be reassigned`).
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Salah mengetik `subtotal2 = qty2 * harga1;` saat menyalin logika Slot 1 ke Slot 2.
    - **Memakai Kurung Kurawal `{...}` untuk Isi Array**:
      Menulis `val x = {"A", "B"}` di Kotlin akan dianggap fungsi lambda, bukan array!
 ============================================================================
*/
