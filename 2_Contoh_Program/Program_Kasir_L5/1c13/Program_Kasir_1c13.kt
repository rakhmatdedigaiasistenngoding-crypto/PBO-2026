/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c13 (Pre-Condition Validation: Panjang Karakter 4 Digit)
 * Bahasa       : Kotlin (kotlinc 2.1.0 / JVM)
 * Target UI    : Jetpack Compose (Aplikasi Modern Android & Multiplatform)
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
 * program memeriksa panjang karakter kode input terlebih dahulu (`length == 4`).
 * Jika panjangnya bukan 4 karakter, program langsung menolak di awal
 * (Early Exit / Guard Clause) dengan pesan error yang informatif.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - KOTLIN):
 * Mengacu pada Official Kotlin Coding Conventions (JetBrains):
 * 1. Variabel lokal & parameter   : `camelCase` (contoh: `inputKasir`,
 *    `kodeNormal`, `barangString`).
 * 2. Nama fungsi top-level        : `camelCase` (contoh: `cetakHeader`,
 *    `prosesValidasiDanCariProduk`).
 * 3. Konstanta (`const val`)      : `UPPER_SNAKE_CASE` (contoh: `JUMLAH_BARANG`,
 *    `PANJANG_KODE_WAJIB`).
 * [Catatan Kompromi Aturan 12 vs Aturan 4.3]:
 * Khusus lima identifier identitas template wajib (`namaPengembang`,
 * `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`), kode
 * ini sengaja menggunakan `camelCase` alih-alih `UPPER_SNAKE_CASE` agar
 * identik secara presisi di seluruh implementasi lintas 9 bahasa.
 *
 * TRANSISI KONSEPTUAL MENUJU PBO (ATURAN 13 - KOMPARASI C++):
 * - Mirip seperti C++, Kotlin mengizinkan fungsi top-level `fun main()` berdiri
 *   langsung di dalam file tanpa harus dibungkus dalam blok `class` (berbeda
 *   dengan Java/C#). Jadi struktur prosedural Kotlin terasa sangat mirip C++!
 * - Meski belum memakai OOP murni, perhatikan pembeda istilah menuju Versi 3a:
 *   * Variabel bebas (`barangString`, `barangInt`) -> kelak menjadi *Property/Field*
 *     ketika sudah dibungkus ke dalam sebuah Class/Object.
 *   * Fungsi prosedural (`prosesValidasiDanCariProduk`) -> kelak menjadi *Method*
 *     ketika menempel sebagai perilaku milik sebuah Class.
 *
 * BATASAN KETAT PEDAGOGI & MISSING CODE (ATURAN 9):
 * - BELUM menggunakan perulangan (`for` / `while` / `do-while`).
 * - BELUM menggunakan Class / Object OOP.
 * - Contoh dosen dibatasi pada 3 produk pertama (`B001` s.d. `B003`) tanpa
 *   atribut pelengkap ukuran dan stok (sengaja dikosongkan agar mahasiswa
 *   melengkapi matriks serta atribut tambahan secara mandiri).
 */

import java.util.Locale // Pustaka JVM untuk lokalisasi teks netral (Locale.ROOT) saat mengubah huruf kapital

// ============================================================================
// KONSTANTA ATURAN & IDENTITAS TEMPLATE WAJIB (ATURAN 12)
// ============================================================================
const val JUMLAH_BARANG = 3
const val PANJANG_KODE_WAJIB = 4

const val namaPengembang = "Rakhmat Dedi G"
const val namaMahasiswa  = "Budi Santoso"
const val npmMahasiswa   = "22081010099"
const val kelasMahasiswa = "IF-26-PBO"
const val versiProgram   = "Versi 1c13"

// ============================================================================
// PROSEDUR PEMBANTU (PROSEDURAL TANPA LOOP & TANPA OOP)
// ============================================================================

// Mencetak Header resmi beserta watermark identitas di awal eksekusi terminal
// Di Kotlin, `println(...)` adalah padanan praktis dari `cout << ... << endl;` di C++.
fun cetakHeader() {
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram")
    println("Modul Praktikum: Pre-Condition Validation 4 Digit & Normalisasi SKU")
    println("Pengembang     : $namaPengembang")
    println("======================================================================")
    println("[IDENTITAS MAHASISWA]")
    println("Kelas : $kelasMahasiswa")
    println("NPM   : $npmMahasiswa")
    println("Nama  : $namaMahasiswa")
    println("======================================================================")
}

// Mencetak Footer penutup beserta watermark verifikasi identitas di akhir eksekusi
fun cetakFooter() {
    println("======================================================================")
    println("[VERIFIKASI TUGAS MAHASISWA]")
    println("Program diselesaikan oleh : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("Pengembang Modul          : $namaPengembang ($versiProgram)")
    println("======================================================================")
}

// Menampilkan katalog 3 barang master secara sekuensial (tanpa perulangan)
fun cetakKatalog(barangString: Array<Array<String>>, barangInt: Array<IntArray>) {
    println("\n=== [KOTLIN] DATA BARANG WARUNG MAKMUR JAYA ===")
    println("1. [${barangString[0][0]}] ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}")
    println("2. [${barangString[1][0]}] ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}")
    println("3. [${barangString[2][0]}] ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}")
    println("======================================================================")
}

// Memvalidasi format panjang 4 karakter (Guard Clause), menormalisasi, lalu mencari SKU
fun prosesValidasiDanCariProduk(
    labelSimulasi: String,
    inputKasir: String,
    barangString: Array<Array<String>>,
    barangInt: Array<IntArray>
) {
    println("\n[$labelSimulasi]")
    println("INPUT KODE BARANG : $inputKasir")

    // TAHAP 1: GUARD CLAUSE / PRE-CONDITION VALIDATION
    // Cek panjang string dulu sebelum capek-capek normalisasi dan cari di matriks.
    // Analoginya seperti satpam di pintu depan: kalau panjang tiket bukan 4 digit, langsung stop!
    // Berbeda dengan C++ yang memakai method `.length()`, di Kotlin panjang String adalah properti `.length`.
    if (inputKasir.length != PANJANG_KODE_WAJIB) {
        println("STATUS VALIDASI   : [GAGAL!]")
        println("PESAN ERROR       : Format Kode Barang Tidak Valid! Panjang karakter harus tepat 4 digit (Contoh: B001, B002).")
        println("                    Panjang yang Anda masukkan: ${inputKasir.length} karakter.")
        println("----------------------------------------------------------------------")
        return // Early Exit: langsung hentikan prosedur ini agar tidak lanjut ke pencarian
    }

    println("STATUS VALIDASI   : [LOLOS! Tepat 4 Karakter]")

    // TAHAP 2: NORMALISASI TEKS KE HURUF KAPITAL (UPPERCASE)
    // Di Kotlin modern (1.5+), `.uppercase(Locale.ROOT)` menggantikan `.toUpperCase()` yang sudah deprecated.
    // Bandingkan dengan C++ yang harus memanggil std::transform + std::toupper per karakter!
    val kodeNormal = inputKasir.uppercase(Locale.ROOT)

    println("HASIL NORMALISASI : $kodeNormal")

    // TAHAP 3: PERCABANGAN PENCARIAN SKU DI MATRIKS 2D (TANPA LOOP)
    // Di Kotlin (seperti C++ std::string), operator `==` aman dipakai membandingkan isi String!
    if (kodeNormal == barangString[0][0]) {
        println("STATUS            : Barang Ditemukan!")
        println("RINCIAN PRODUK    :")
        println("- Kode     : ${barangString[0][0]}")
        println("- Nama     : ${barangString[0][1]} (${barangString[0][2]})")
        println("- Kategori : ${barangString[0][3]}")
        println("- Harga    : Rp ${barangInt[0][0]}")
    } else if (kodeNormal == barangString[1][0]) {
        println("STATUS            : Barang Ditemukan!")
        println("RINCIAN PRODUK    :")
        println("- Kode     : ${barangString[1][0]}")
        println("- Nama     : ${barangString[1][1]} (${barangString[1][2]})")
        println("- Kategori : ${barangString[1][3]}")
        println("- Harga    : Rp ${barangInt[1][0]}")
    } else if (kodeNormal == barangString[2][0]) {
        println("STATUS            : Barang Ditemukan!")
        println("RINCIAN PRODUK    :")
        println("- Kode     : ${barangString[2][0]}")
        println("- Nama     : ${barangString[2][1]} (${barangString[2][2]})")
        println("- Kategori : ${barangString[2][3]}")
        println("- Harga    : Rp ${barangInt[2][0]}")
    } else {
        println("STATUS            : [GAGAL] Barang TIDAK Ditemukan!")
        println("Pesan             : Kode '$kodeNormal' tidak terdaftar di sistem warung!")
    }

    println("----------------------------------------------------------------------")
}

// ============================================================================
// ENTRY POINT UTAMA (MAIN)
// ============================================================================
fun main() {
    // 1. Inisialisasi Matriks Teks 2D: 3 barang x 4 kolom [Kode, Nama, Merk, Kategori]
    val barangString = arrayOf(
        arrayOf("B001", "Beras Maknyuss", "Maknyuss", "Sembako"),
        arrayOf("B002", "Gula Pasir", "Gulaku", "Sembako"),
        arrayOf("B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako")
    )

    // 2. Inisialisasi Matriks Angka 2D: 3 barang x 1 kolom [Harga]
    // `intArrayOf` membuat array primitif `int[]` (bukan boxed `Integer[]`), lebih hemat memori!
    val barangInt = arrayOf(
        intArrayOf(75000),
        intArrayOf(18000),
        intArrayOf(28000)
    )

    // 3. Cetak Header Identitas & Katalog Produk Awal
    cetakHeader()
    cetakKatalog(barangString, barangInt)

    // 4. Simulasi 1 (Negative Test): Input terlalu pendek -> ditolak Guard Clause
    prosesValidasiDanCariProduk(
        "SIMULASI 1: Pengujian Validasi Format Salah",
        "B2",
        barangString,
        barangInt
    )

    // 5. Simulasi 2 (Positive Test): Input huruf kecil 4 digit -> lolos, normalisasi ke "B002", ketemu!
    prosesValidasiDanCariProduk(
        "SIMULASI 2: Pengujian Validasi Lolos & Normalisasi",
        "b002",
        barangString,
        barangInt
    )

    // 6. Cetak Footer Verifikasi Identitas
    cetakFooter()
}

/*
 ============================================================================
 LAMPIRAN: FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      |--> Cetak Header Identitas (Rakhmat Dedi G, Budi Santoso, 22081010099, IF-26-PBO)
      |--> Inisialisasi Matriks 2D barangString[3][4] & barangInt[3][1]
      |--> Cetak Katalog 3 Barang Master (B001 Rp 75000, B002 Rp 18000, B003 Rp 28000)
      |--> [Simulasi 1] Input = "B2"
      |      '--> Guard Clause: length == 2 != 4 -> [GAGAL!] Early Return
      |--> [Simulasi 2] Input = "b002"
      |      |--> Guard Clause: length == 4 -> [LOLOS!]
      |      |--> Normalisasi : uppercase(Locale.ROOT) -> "B002"
      |      '--> Percabangan : cocok barangString[1][0] -> Cetak Gula Pasir (Rp 18000)
      |--> Cetak Footer Verifikasi Tugas Mahasiswa
      '--> Selesai fun main() (Exit Code 0) ---> [Selesai Program]

 2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
    - `String.length` (Properti Kotlin) & `Locale.ROOT`:
      Berbeda dengan C++ `.length()` atau Java `.length()` yang berupa fungsi,
      `length` pada `String` di Kotlin adalah *property* (getter otomatis) sehingga
      dipanggil tanpa tanda kurung `()`. Sementara `uppercase(Locale.ROOT)` dari
      pustaka standar Kotlin + `java.util.Locale` menjamin konversi huruf kapital
      bersifat independen terhadap locale sistem operasi.
    - `arrayOf(...)` & `intArrayOf(...)`:
      Di Kotlin, tipe array adalah class generik `Array<T>`. Khusus bilangan bulat,
      `intArrayOf(...)` menghasilkan `IntArray` (setara `int[]` primitif di JVM/C++)
      tanpa overhead objek pembungkus `Integer`.
    - Teknik Guard Clause / Early Exit:
      Pola `if (inputKasir.length != PANJANG_KODE_WAJIB) { ... return }` menjaga
      kedalaman indentasi tetap datar. Pada kondisi kegagalan fatal di versi lanjut,
      Kotlin dapat memanggil `kotlin.system.exitProcess(1)` untuk exit code non-nol.
    - Komparasi Sintaks C++ vs Kotlin (Aturan 13):
      * Output: `println("...")` dengan String Template `$var` / `${expr}` jauh lebih
        ringkas dibanding `cout << "..." << var << endl;` di C++.
      * Perbandingan String: `==` di Kotlin membandingkan nilai teks (setara `.equals()`),
        sedangkan di C++ `std::string` juga memakai `==`.
      * Tipe Data: Kotlin mendukung *type inference* (`val kodeNormal = ...`), mirip
        `auto` di C++ modern, namun tetap bersifat *statically typed*.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis `inputKasir.length()` dengan tanda kurung seperti di C++/Java, yang
      langsung menghasilkan error kompilasi `Function invocation 'length()' expected`.
    - Memakai `.toUpperCase()` tanpa parameter; pada Kotlin 2.1.0 fungsi lama ini
      sudah *deprecated* dan memicu warning compiler.
    - Mencoba mengubah nilai variabel yang dideklarasikan dengan `val` (read-only);
      jika nilainya perlu diubah nanti, gunakan `var`.
    - Mengakses String template `$barangString[0][0]` tanpa kurung kurawal; jika ada
      indeks atau properti (`.length`, `[0][0]`), wajib ditulis `${...}`!
 ============================================================================
*/
