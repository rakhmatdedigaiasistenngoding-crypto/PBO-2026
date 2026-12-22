/**
 * ============================================================================
 * PROGRAM KASIR WARUNG "MAKMUR JAYA" - VERSI 1C12
 * ============================================================================
 * Nama Program   : Program_Kasir_1c12.kt
 * Versi Program  : Versi 1c12 (Normalisasi Huruf / Case-Insensitive Normalization)
 * Paradigma      : Prosedural / Modular (TANPA Loop & TANPA PBO/Objek Domain)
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
 * Standar Penamaan Internasional (Naming Conventions Kotlin - Kotlin Coding Conventions):
 * - Nama berkas proyek mengikuti konvensi penamaan modul (`Program_Kasir_1c12.kt`).
 * - Konstanta kompilasi (`const val`) memakai `UPPER_SNAKE_CASE`
 *   (contoh: `JUMLAH_BARANG`, `KOLOM_TEKS`, `KOLOM_ANGKA`).
 * - Variabel lokal (`val`/`var`), parameter, dan fungsi top-level memakai `camelCase`
 *   (contoh: `barangTeks`, `inputKasir`, `kodeNormal`, `normalisasiUppercase`).
 * - Catatan Kompromi Template Aturan 12 vs Aturan 4.3:
 *   Lima variabel identitas template (`namaPengembang`, `namaMahasiswa`,
 *   `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) dideklarasikan sebagai
 *   `val` (immutable) namun tetap memakai `camelCase` (bukan `UPPER_SNAKE_CASE`)
 *   demi keseragaman template watermarking lintas 9 bahasa pemrograman.
 *
 * Catatan Paradigma & Komparasi C++ (Aturan 2 & Aturan 13):
 * - Seperti C++, Kotlin mendukung fungsi `main()` dan fungsi pembantu tingkat atas
 *   (top-level functions) secara langsung tanpa perlu membungkusnya ke dalam
 *   class seperti Java atau C#.
 * - Perintah `println(...)` dan `print(...)` di Kotlin adalah padanan ringkas dari
 *   `std::cout << ...` di C++.
 * - Istilah saat ini masih "Variabel" dan "Fungsi/Prosedur" (prosedural), yang
 *   kelak bertransformasi menjadi "Atribut/Property" dan "Method" di Versi 3a.
 * ============================================================================
 */

import kotlin.system.exitProcess // Fungsi standar Kotlin untuk menghentikan program dengan kode keluar tertentu

// Konstanta dimensi matriks contoh dosen (top-level compile-time constant)
private const val JUMLAH_BARANG = 3
private const val KOLOM_TEKS = 4  // Kolom: [0] Kode, [1] Nama, [2] Merk, [3] Kategori
private const val KOLOM_ANGKA = 1 // Kolom: [0] Harga

// Fungsi pembantu untuk menormalisasi seluruh huruf string menjadi KAPITAL
// Di C++ perlu std::transform + std::toupper, di Kotlin cukup panggil .uppercase()!
fun normalisasiUppercase(teksAsli: String): String {
    // String di Kotlin (berjalan di atas JVM) bersifat immutable, mengembalikan String baru
    return teksAsli.uppercase()
}

// Prosedur untuk mencetak Header identitas & judul aplikasi (Aturan 12)
fun tampilkanHeader(
    versiProgram: String,
    kelasMahasiswa: String,
    npmMahasiswa: String,
    namaMahasiswa: String,
    namaPengembang: String
) {
    // println() di Kotlin merupakan padanan langsung std::cout << "..." << "\n" di C++
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR ${normalisasiUppercase(versiProgram)}")
    println("Modul Praktikum : Normalisasi Huruf (Case-Insensitive Normalization)")
    println("Pengembang Modul: $namaPengembang")
    println("======================================================================")
    println("[IDENTITAS MAHASISWA]")
    println("Kelas : $kelasMahasiswa")
    println("NPM   : $npmMahasiswa")
    println("Nama  : $namaMahasiswa")
    println("======================================================================")
    println()
}

// Prosedur untuk mencetak katalog 3 produk contoh secara manual (tanpa loop)
fun tampilkanKatalog(barangTeks: Array<Array<String>>, barangAngka: Array<IntArray>) {
    println("=== [KOTLIN] DATA BARANG WARUNG MAKMUR JAYA ===")
    // Akses indeks baris 0..2 secara eksplisit tanpa perulangan for/while
    println("1. [${barangTeks[0][0]}] ${barangTeks[0][1]} (${barangTeks[0][2]}) - Rp ${barangAngka[0][0]}")
    println("2. [${barangTeks[1][0]}] ${barangTeks[1][1]} (${barangTeks[1][2]}) - Rp ${barangAngka[1][0]}")
    println("3. [${barangTeks[2][0]}] ${barangTeks[2][1]} (${barangTeks[2][2]}) - Rp ${barangAngka[2][0]}")
    println("======================================================================")
    println()
}

// Prosedur untuk mencocokkan kode hasil normalisasi via rantai if - else if - else
fun prosesPencarianBarang(
    kodeNormal: String,
    barangTeks: Array<Array<String>>,
    barangAngka: Array<IntArray>
) {
    println("----------------------------------------------------------------------")

    // Berbeda dengan Java yang butuh .equals(), operator == pada String Kotlin
    // otomatis membandingkan isi nilai teks (seperti std::string di C++)
    if (kodeNormal == barangTeks[0][0]) {
        println("STATUS: Barang Ditemukan!")
        println("RINCIAN PRODUK:")
        println("- Kode     : ${barangTeks[0][0]}")
        println("- Nama     : ${barangTeks[0][1]} (${barangTeks[0][2]})")
        println("- Kategori : ${barangTeks[0][3]}")
        println("- Harga    : Rp ${barangAngka[0][0]}")
    } else if (kodeNormal == barangTeks[1][0]) {
        println("STATUS: Barang Ditemukan!")
        println("RINCIAN PRODUK:")
        println("- Kode     : ${barangTeks[1][0]}")
        println("- Nama     : ${barangTeks[1][1]} (${barangTeks[1][2]})")
        println("- Kategori : ${barangTeks[1][3]}")
        println("- Harga    : Rp ${barangAngka[1][0]}")
    } else if (kodeNormal == barangTeks[2][0]) {
        println("STATUS: Barang Ditemukan!")
        println("RINCIAN PRODUK:")
        println("- Kode     : ${barangTeks[2][0]}")
        println("- Nama     : ${barangTeks[2][1]} (${barangTeks[2][2]})")
        println("- Kategori : ${barangTeks[2][3]}")
        println("- Harga    : Rp ${barangAngka[2][0]}")
    } else {
        println("STATUS: [GAGAL] Barang TIDAK Ditemukan!")
        println("Pesan : Kode '$kodeNormal' tidak terdaftar di sistem warung!")
    }
}

// Prosedur untuk mencetak Footer verifikasi identitas di akhir eksekusi (Aturan 12)
fun tampilkanFooter(
    namaMahasiswa: String,
    npmMahasiswa: String,
    kelasMahasiswa: String,
    namaPengembang: String,
    versiProgram: String
) {
    println("======================================================================")
    println("[VERIFIKASI TUGAS MAHASISWA]")
    println("Program diselesaikan oleh : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("Template Modul Oleh       : $namaPengembang ($versiProgram)")
    println("======================================================================")
}

fun main() {
    // 1. Variabel Identitas Template Wajib (Aturan 12)
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 1c12"

    // 2. Matriks 2D Inventaris Contoh Dosen (3 item x 4 teks, 3 item x 1 harga)
    val barangTeks: Array<Array<String>> = Array(JUMLAH_BARANG) { Array(KOLOM_TEKS) { "" } }
    barangTeks[0] = arrayOf("B001", "Beras Maknyuss", "Maknyuss", "Sembako")
    barangTeks[1] = arrayOf("B002", "Gula Pasir", "Gulaku", "Sembako")
    barangTeks[2] = arrayOf("B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako")

    val barangAngka: Array<IntArray> = Array(JUMLAH_BARANG) { IntArray(KOLOM_ANGKA) }
    barangAngka[0][0] = 75000
    barangAngka[1][0] = 18000
    barangAngka[2][0] = 28000

    // 3. Cetak Header Identitas dan Daftar Katalog Produk
    tampilkanHeader(versiProgram, kelasMahasiswa, npmMahasiswa, namaMahasiswa, namaPengembang)
    tampilkanKatalog(barangTeks, barangAngka)

    // 4. Pembacaan Input Kode SKU dengan perlindungan EOF / stream kosong via readlnOrNull()
    print("INPUT KODE BARANG : ")
    val inputKasir: String = try {
        val barisMasukan = readlnOrNull()
        if (barisMasukan == null) {
            // Jika eksekusi non-interaktif (stdin kosong / EOF), jangan crash atau hang
            println("(Tidak ada input / EOF)")
            ""
        } else {
            barisMasukan.trimEnd('\r')
        }
    } catch (galatIo: Exception) {
        System.err.println("[ERROR] Gagal membaca input terminal: ${galatIo.message}")
        exitProcess(1)
    }

    // 5. Tahap Normalisasi Teks ke Huruf Kapital (Case-Insensitive Normalization)
    val kodeNormal = normalisasiUppercase(inputKasir)
    println("HASIL NORMALISASI : $kodeNormal (Otomatis dikonversi ke Uppercase)")

    // 6. Pencocokan Kode Ternormalisasi ke Rantai Percabangan if - else if - else
    prosesPencarianBarang(kodeNormal, barangTeks, barangAngka)

    // 7. Cetak Footer Verifikasi Identitas di Akhir Program
    tampilkanFooter(namaMahasiswa, npmMahasiswa, kelasMahasiswa, namaPengembang, versiProgram)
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
 *       |-> Baca `inputKasir` via `readlnOrNull()` (aman terhadap EOF & `\r`)
 *       |-> `kodeNormal = normalisasiUppercase(inputKasir)` -> seragamkan ke KAPITAL
 *       |-> `prosesPencarianBarang(...)` -> cek `if - else if - else` pada `kodeNormal`
 *       |-> `tampilkanFooter(...)` -> cetak verifikasi penutup
 *    [Selesai / Exit Code 0]
 *
 * 2. DEEP-DIVE PUSTAKA PERDANA & MEKANISME MEMORI:
 *    - `String.uppercase()` (Kotlin 1.5+):
 *      Fungsi ekstensi standar Kotlin yang menggantikan `.toUpperCase()` (sudah
 *      deprecated) dengan standar locale-agnostic (`Locale.ROOT` di JVM). Karena
 *      `String` di JVM bersifat *immutable*, fungsi ini mengembalikan instance
 *      `String` baru tanpa mengubah nilai `inputKasir` aslinya.
 *    - `readlnOrNull()` vs `readln()`:
 *      `readln()` akan melempar `ReadAfterEOFException` apabila stream input kosong
 *      (EOF), sedangkan `readlnOrNull()` mengembalikan tipe *nullable* (`String?`)
 *      bernilai `null` yang aman ditangani secara eksplisit untuk test otomatis.
 *    - `Array<IntArray>` vs `Array<Array<Int>>`:
 *      `IntArray` memetakan langsung tipe primitif `int[]` di JVM tanpa *boxing*
 *      menjadi objek `Integer`, sehingga hemat memori dan selaras dengan `int[][]`
 *      pada C++ maupun Java.
 *
 * 3. KOMPARASI SINTAKS LINTAS BAHASA (ATURAN 13):
 *    - C++        : `std::cout << ...` | `std::transform(..., ::toupper)` | `std::getline`
 *    - Kotlin     : `println(...)` | `teks.uppercase()` | `readlnOrNull()`
 *    - Java       : `System.out.println(...)` | `teks.toUpperCase(Locale.ROOT)` | `BufferedReader`
 *    - C#         : `Console.WriteLine(...)` | `teks.ToUpper()` | `Console.ReadLine()`
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai fungsi lama `.toUpperCase()` yang memunculkan peringatan *deprecation*
 *      pada compiler Kotlin modern (`kotlinc 2.x`).
 *    - Memakai `readln()` tanpa memeriksa EOF saat diuji dengan input piping/kosong,
 *      yang menyebabkan aplikasi langsung berhenti dengan exception runtime.
 *    - Lupa memakai `val kodeNormal` hasil konversi di dalam blok `if - else if`,
 *      tetapi masih membandingkan `inputKasir` yang belum dinormalisasi.
 * ============================================================================
 */
