/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : Kotlin (JVM - kotlinc 2.1.0)
 * Target UI    : Jetpack Compose (Aplikasi Android & Multiplatform Modern)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa Array
 * 1-Dimensi yang terpisah (Parallel Arrays: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, array-array sejenis tersebut digabungkan menjadi DUA buah
 * Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang homogen:
 *   1. barangString[3][3] -> Matriks teks [Baris Barang][Kolom Atribut Teks]
 *   2. barangInt[3][1]    -> Matriks angka [Baris Barang][Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI (VERSI 1b1):
 * - Program ini MASIH berparadigma prosedural/modular dan BELUM memakai konsep
 *   PBO murni (Object / Model entitas) maupun perulangan (looping).
 * - Akses elemen dilakukan manual melalui koordinat ganda [baris][kolom] agar
 *   mahasiswa paham mekanisme indeks matriks.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Official Kotlin Coding Conventions (JetBrains):
 *   1. camelCase       : Digunakan untuk nama fungsi (`cetakHeaderIdentitas`,
 *                        `cetakBarisBarang`, `main`) serta variabel lokal dan
 *                        parameter (`barangString`, `barangInt`, `indeksBaris`).
 *   2. UPPER_SNAKE_CASE: Digunakan untuk konstanta compile-time `const val`
 *                        (`JUMLAH_BARANG`, `KOLOM_TEKS`, `KOLOM_ANGKA`).
 *   3. PascalCase      : Disiapkan untuk penamaan Class di versi PBO nanti
 *                        (nama file tetap mengikuti standar kasus `Program_Kasir_1b1.kt`).
 * - Catatan Kompromi Penamaan (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 *   `kelasMahasiswa`, `versiProgram`) dideklarasikan dengan `val` bertipe `String`
 *   menggunakan gaya `camelCase` agar selaras dengan kontrak template Aturan 12
 *   dan seragam lintas bahasa pemrograman.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Top-Level Function: Sama seperti C++ yang bisa langsung menulis `int main()`
 *   tanpa membungkusnya di dalam class, Kotlin juga mengizinkan fungsi tingkat atas
 *   `fun main()` dan prosedur pembantu berdiri bebas di luar class (berbeda
 *   dengan Java dan C# yang memaksa fungsi masuk ke dalam pembungkus `class`).
 * - Output Terminal: `println(...)` di Kotlin adalah padanan langsung dari
 *   `cout << ... << endl;` di C++.
 * - String Template: Kotlin mendukung `"$nomorUrut. ${barangString[indeksBaris][0]}"`
 *   yang jauh lebih ringkas daripada merangkai operator `<<` di C++.
 * - Matriks Homogen: Kotlin memakai `Array<Array<String>>` untuk matriks teks dan
 *   `Array<IntArray>` untuk matriks angka primitif agar bebas pembungkusan objek `Integer`.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

// Konstanta compile-time ukuran matriks (UPPER_SNAKE_CASE sesuai konvensi Kotlin)
const val JUMLAH_BARANG = 3 // Aturan 21: `const val` setara `const int` global di C++
const val KOLOM_TEKS = 3    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
const val KOLOM_ANGKA = 1   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

/**
 * Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
 * Catatan Transisi PBO (Aturan 13): Fungsi bebas di level file ini adalah
 * "Prosedur/Subprogram" prosedural; kelak di versi PBO akan menjadi "Method" milik Class.
 */
fun cetakHeaderIdentitas(
    versiProgram: String,
    namaPengembang: String,
    kelasMahasiswa: String,
    npmMahasiswa: String,
    namaMahasiswa: String
) {
    println("======================================================================") // Aturan 21: `println` setara `cout << ... << endl` di C++
    println("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1")
    println("Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)")
    println("======================================================================")
    println("[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]")
    println("Pengembang : $namaPengembang") // Aturan 21: String template `$variabel` menyisipkan nilai langsung ke teks
    println("Versi      : $versiProgram")
    println("Kelas      : $kelasMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Nama       : $namaMahasiswa")
    println("======================================================================")
}

/**
 * Prosedur untuk mencetak satu baris data barang menggunakan koordinat [baris][kolom].
 * Parameter di Kotlin menggunakan notasi `nama: TipeData` (kebalikan dari `TipeData nama` di C++).
 */
fun cetakBarisBarang(
    nomorUrut: Int,
    barangString: Array<Array<String>>,
    barangInt: Array<IntArray>,
    indeksBaris: Int
) {
    // Akses koordinat ganda di dalam String Template wajib memakai kurung kurawal ${...}
    println("\n$nomorUrut. ${barangString[indeksBaris][0]} (${barangString[indeksBaris][1]})")
    // [indeksBaris][2] = Kategori
    println("   Kategori : ${barangString[indeksBaris][2]}")
    // [indeksBaris][0] pada matriks angka = Harga Barang
    println("   Harga    : Rp ${barangInt[indeksBaris][0]}")
}

/**
 * Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12).
 */
fun cetakFooterIdentitas(
    versiProgram: String,
    namaPengembang: String,
    kelasMahasiswa: String,
    npmMahasiswa: String,
    namaMahasiswa: String
) {
    println("\n======================================================================")
    println("[VERIFIKASI TUGAS MAHASISWA]")
    println("Program diselesaikan oleh : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("Pengembang Modul          : $namaPengembang")
    println("Versi Program             : $versiProgram")
    println("======================================================================")
}

fun main() { // Aturan 21: Titik masuk utama program Kotlin (padanan `int main()` di C++)
    // ========================================================================
    // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
    // ========================================================================
    // Kata kunci `val` membuat referensi read-only (tidak bisa diubah ulang).
    val namaPengembang = "Rakhmat Dedi G" // Aturan 21: Type inference Kotlin otomatis mengenali tipe `String`
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 1b1"

    // ========================================================================
    // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
    // ========================================================================
    // Analogi Gen-Z: Bayangkan dua wadah Excel terpisah. Karena Kotlin juga
    // statically-typed & array-nya homogen, data teks (Array<Array<String>>)
    // dan data angka (Array<IntArray>) wajib dipisahkan ke dua matriks berbeda.
    // Kelak di Versi 3a (PBO), dua kotak terpisah ini akan disatukan ke dalam
    // satu cetak biru Object agar data satu entitas tidak terbelah lagi.
    val barangString = Array(JUMLAH_BARANG) { Array(KOLOM_TEKS) { "" } } // Aturan 21: Matriks 2D teks 3x3 nilai awal ""
    val barangInt    = Array(JUMLAH_BARANG) { IntArray(KOLOM_ANGKA) }   // Aturan 21: Matriks 2D integer primitif 3x1 nilai awal 0

    // ========================================================================
    // 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS][KOLOM])
    // ========================================================================
    // --- Baris 0: Beras Ramos ---
    barangString[0][0] = "Beras Ramos"
    barangString[0][1] = "Maknyuss"
    barangString[0][2] = "Sembako"
    barangInt[0][0]    = 75000

    // --- Baris 1: Gula Pasir Putih ---
    barangString[1][0] = "Gula Pasir Putih"
    barangString[1][1] = "Gulaku"
    barangString[1][2] = "Sembako"
    barangInt[1][0]    = 18000

    // --- Baris 2: Mie Goreng Spesial ---
    barangString[2][0] = "Mie Goreng Spesial"
    barangString[2][1] = "Indomie"
    barangString[2][2] = "Makanan"
    barangInt[2][0]    = 3000

    // ========================================================================
    // 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
    // ========================================================================
    cetakHeaderIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa)

    println("\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===")

    // Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
    cetakBarisBarang(1, barangString, barangInt, 0)
    cetakBarisBarang(2, barangString, barangInt, 1)
    cetakBarisBarang(3, barangString, barangInt, 2)

    cetakFooterIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa)
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> Runtime JVM menjalankan fungsi top-level main()
            ├──> Inisialisasi 5 konstanta lokal `val` identitas template (Aturan 12)
            ├──> Alokasi 2 matriks 2D homogen: barangString[3][3] & barangInt[3][1]
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
            ├──> Panggil cetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil cetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil cetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> Akhir fungsi main() ───> [Selesai Eksekusi dengan exit code 0]

 2. CATATAN TEKNIS & ARSITEKTUR MEMORI KOTLIN (JVM & PRIMITIVE INTARRAY):
    - Mengapa memakai `Array<IntArray>` daripada `Array<Array<Int>>`?
      Pada JVM, `Array<Int>` akan membungkus setiap angka `int` ke dalam objek
      `java.lang.Integer` (proses *boxing*) yang memakan memori lebih besar.
      `IntArray` terkompilasi menjadi `int[]` primitif yang ringan, sama seperti
      array `int` di C++ dan Java.
    - Bagaimana Kotlin mengompilasi fungsi tanpa class?
      Meski di kode sumber kita menulis `fun main()` secara prosedural seperti C++,
      compiler `kotlinc` di balik layar membungkus fungsi tingkat atas tersebut ke
      dalam class sintetis bernama `Program_Kasir_1b1Kt` agar tetap bisa dijalankan
      oleh Java Virtual Machine (JVM).
    - Perbedaan `const val` vs `val`:
      `const val` nilainya sudah disematkan sejak waktu kompilasi (compile-time,
      mirip `#define` atau `const int` global di C++), sedangkan `val` lokal di
      dalam `main()` dievaluasi saat program berjalan (runtime read-only).
    - Jembatan Menuju PBO & Ekosistem Jetpack Compose:
      Variabel lokal `barangString` dan `barangInt` hari ini akan berevolusi menjadi
      Properti milik Class pada Versi 3a, lalu diikat ke komponen `LazyColumn` pada
      antarmuka Android **Jetpack Compose** di Versi 4a.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa Kurung Kurawal `${...}` di String Template:
      Menulis `"$barangString[0][0]"` TANPA kurung kurawal akan membuat Kotlin
      hanya membaca `$barangString` sebagai alamat memori objek array, lalu mencetak
      teks literal `"[0][0]"` di belakangnya! Ekspresi indeks wajib ditulis
      `"${barangString[0][0]}"`.
    - Tertukar `val` dan `var` Saat Mengubah Elemen Array:
      Perhatikan bahwa `val barangString` berarti *wadah referensinya* tidak boleh
      diganti ke objek array baru, TETAPI isi sel di dalamnya (`barangString[0][0] = ...`)
      tetap dapat diubah karena elemen array bersifat mutable.
    - Tertukar Koordinat `[kolom][baris]` -> `ArrayIndexOutOfBoundsException`:
      Mengakses indeks baris >= 3 atau indeks kolom di luar ukuran deklarasi
      akan langsung menghentikan program dengan exception runtime.
    - Mencampur Tipe Data ke Satu Matriks:
      Menulis `barangString[0][2] = 75000` akan langsung ditolak oleh compiler
      Kotlin karena `75000` bertipe `Int`, bukan `String`.
 ============================================================================
*/
