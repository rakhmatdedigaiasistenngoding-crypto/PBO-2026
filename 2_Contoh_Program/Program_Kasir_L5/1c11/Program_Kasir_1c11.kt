/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
 * Bahasa       : Kotlin (JVM 2.1.0)
 * Target UI    : Jetpack Compose (Aplikasi Android Modern & Multiplatform)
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
 * Komputer membandingkan string huruf demi huruf berdasarkan kode ASCII biner:
 *   - Huruf kapital 'B' bernilai ASCII 66
 *   - Huruf kecil   'b' bernilai ASCII 98
 * Karena 66 != 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
 * manusia. Konsep strict equality ini sengaja dipelajari sebelum normalisasi
 * huruf otomatis di Versi 1c12.
 *
 * BATASAN PEDAGOGI VERSI 1c11:
 * 1. BELUM menggunakan perulangan (for / while / do-while).
 * 2. BELUM menggunakan fungsi normalisasi huruf (.uppercase() / .lowercase()).
 * 3. BELUM menggunakan Class / Object PBO (murni prosedural top-level function).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja hanya memuat 3 produk master (B001, B002, B003)
 * dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka (Harga).
 * Atribut satuan sengaja dihilangkan agar mahasiswa melengkapinya sesuai
 * instruksi pada dokumen soal.
 *
 * STANDAR PENAMAAN INTERNASIONAL KOTLIN (NAMING CONVENTIONS - ATURAN 4.3):
 * Mengacu pada Official Kotlin Coding Conventions:
 * - camelCase        : digunakan untuk nama fungsi/prosedur, parameter, dan
 *                      variabel lokal (`val` / `var`), contoh: `kodeUjiGagal`,
 *                      `tampilkanHeader`, `cariBarangDenganKodeKaku`.
 * - UPPER_SNAKE_CASE : digunakan untuk konstanta top-level `const val`
 *                      (contoh: `JUMLAH_BARANG`, `KOLOM_TEKS`, `KOLOM_ANGKA`).
 * - PascalCase       : disiapkan untuk nama Class/Object saat masuk materi PBO.
 *
 * CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Konstanta top-level Kotlin idealnya memakai UPPER_SNAKE_CASE. Namun demi
 * konsistensi template watermark identitas lintas 9 bahasa (Aturan 12), lima
 * konstanta identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 * `kelasMahasiswa`, `versiProgram`) memakai gaya camelCase agar seragam dengan
 * panduan tugas mahasiswa.
 *
 * KOMPARASI BASELINE C++ (ATURAN 13):
 * 1. Top-Level Function Tanpa Class (Mirip C++, Berbeda dari Java/C#):
 *    Kotlin mengizinkan penulisan `fun main()` dan fungsi prosedural langsung
 *    di level file seperti C++, sehingga mahasiswa tidak "dipaksa" menulis
 *    pembungkus `class` seperti di Java atau C#.
 * 2. Structural Equality `==` yang Cerdas:
 *    Di Java, `==` membandingkan alamat memori sehingga wajib `.equals()`.
 *    Di Kotlin, operator `==` otomatis diterjemahkan menjadi pemanggilan
 *    `.equals()` yang aman terhadap `null` (mirip nyamannya `==` di C++).
 * 3. Output Terminal:
 *    `println(...)` di Kotlin adalah padanan `std::cout << ... << std::endl`
 *    di C++, dan mendukung String Template `$variabel` atau `${ekspresi}`.
 * ============================================================================
 */

// ============================================================================
// KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
// ============================================================================
private const val JUMLAH_BARANG = 3 // `const val` adalah konstanta compile-time Kotlin (padanan `const int` C++)
private const val KOLOM_TEKS    = 4 // 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa atribut satuan)
private const val KOLOM_ANGKA   = 1 // 0=Harga

// Lima konstanta identitas resmi (Aturan 12) - tampil di Header & Footer
private const val namaPengembang = "Rakhmat Dedi G"
private const val namaMahasiswa  = "Budi Santoso"
private const val npmMahasiswa   = "22081010099"
private const val kelasMahasiswa = "IF-26-PBO"
private const val versiProgram   = "Versi 1c11"

// ============================================================================
// SUBPROGRAM PROSEDURAL (TOP-LEVEL FUNCTION TANPA CLASS OOP)
// ============================================================================

/**
 * Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
 * Di paradigma prosedural Kotlin, fungsi top-level tanpa nilai balik
 * otomatis bertipe `Unit` (padanan `void` di C++ dan Java).
 */
fun tampilkanHeader() {
    // `println()` mencetak teks + baris baru; `$versiProgram` adalah String Template Kotlin
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR ($versiProgram)")
    println("Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)")
    println("Pengembang      : $namaPengembang")
    println("======================================================================")
    println("[IDENTITAS MAHASISWA]")
    println("Kelas : $kelasMahasiswa")
    println("NPM   : $npmMahasiswa")
    println("Nama  : $namaMahasiswa")
    println("======================================================================")
}

/**
 * Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
 * Di Kotlin, matriks angka memakai `IntArray` agar primitif `int[]` tidak kena
 * overhead boxing `Integer[]` di JVM.
 */
fun tampilkanKatalog(barangString: Array<Array<String>>, barangInt: Array<IntArray>) {
    println("\n=== [KOTLIN] DATA BARANG WARUNG MAKMUR JAYA ===")

    // Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
    println("1. [${barangString[0][0]}] ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}")
    println("2. [${barangString[1][0]}] ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}")
    println("3. [${barangString[2][0]}] ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}")

    println("======================================================================")
}

/**
 * Mencari barang berdasarkan kodeInput memakai percabangan kaku if - else if - else.
 * Operator `==` di Kotlin mengecek kesamaan nilai karakter secara strict case-sensitive.
 */
fun cariBarangDenganKodeKaku(
    kodeInput: String,
    barangString: Array<Array<String>>,
    barangInt: Array<IntArray>
) {
    println("KODE INPUT : $kodeInput")

    // Operator `==` di Kotlin otomatis memanggil `.equals()` (cek isi teks byte-by-byte, bukan alamat memori)
    if (kodeInput == barangString[0][0]) {
        println("STATUS: Barang Ditemukan!")
        println("RINCIAN PRODUK:")
        println("- Kode     : ${barangString[0][0]}")
        println("- Nama     : ${barangString[0][1]} (${barangString[0][2]})")
        println("- Kategori : ${barangString[0][3]}")
        println("- Harga    : Rp ${barangInt[0][0]}")
    } else if (kodeInput == barangString[1][0]) {
        println("STATUS: Barang Ditemukan!")
        println("RINCIAN PRODUK:")
        println("- Kode     : ${barangString[1][0]}")
        println("- Nama     : ${barangString[1][1]} (${barangString[1][2]})")
        println("- Kategori : ${barangString[1][3]}")
        println("- Harga    : Rp ${barangInt[1][0]}")
    } else if (kodeInput == barangString[2][0]) {
        println("STATUS: Barang Ditemukan!")
        println("RINCIAN PRODUK:")
        println("- Kode     : ${barangString[2][0]}")
        println("- Nama     : ${barangString[2][1]} (${barangString[2][2]})")
        println("- Kategori : ${barangString[2][3]}")
        println("- Harga    : Rp ${barangInt[2][0]}")
    } else {
        // Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
        println("STATUS: [GAGAL] Barang TIDAK Ditemukan!")
        println("ALASAN: Kode '$kodeInput' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!")
    }
}

/**
 * Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
 */
fun tampilkanFooter() {
    println("\n======================================================================")
    println("[VERIFIKASI TUGAS MAHASISWA]")
    println("Versi Program             : $versiProgram")
    println("Pengembang Template       : $namaPengembang")
    println("Program diselesaikan oleh : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("======================================================================")
}

// ============================================================================
// ENTRY POINT UTAMA PROGRAM (MAIN)
// ============================================================================
fun main() { // Entry point modern Kotlin tanpa parameter `args` & tanpa pembungkus class
    // 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
    // `arrayOf(...)` membuat Array 2D Kotlin; atribut satuan sengaja belum dimasukkan (Missing Code).
    val barangString: Array<Array<String>> = Array(JUMLAH_BARANG) { Array(KOLOM_TEKS) { "" } }
    barangString[0] = arrayOf("B001", "Beras Maknyuss",      "Maknyuss",     "Sembako")
    barangString[1] = arrayOf("B002", "Gula Pasir",          "Gulaku",       "Sembako")
    barangString[2] = arrayOf("B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako")

    // 2. Deklarasi & inisialisasi Matriks Angka [Harga] menggunakan IntArray primitif
    val barangInt: Array<IntArray> = Array(JUMLAH_BARANG) { IntArray(KOLOM_ANGKA) }
    barangInt[0][0] = 75000 // Harga B001
    barangInt[1][0] = 18000 // Harga B002
    barangInt[2][0] = 28000 // Harga B003

    // 3. Cetak Header & Identitas Mahasiswa
    tampilkanHeader()

    // 4. Tampilkan Katalog 3 Barang Master
    tampilkanKatalog(barangString, barangInt)

    // 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
    println("\n[SIMULASI 1: Kasir Menginput Huruf Kecil]")
    val kodeUjiGagal = "b002" // `val` bersifat immutable (nilai tidak bisa diubah ulang seperti `const` lokal)
    cariBarangDenganKodeKaku(kodeUjiGagal, barangString, barangInt)

    // 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
    println("\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]")
    val kodeUjiBerhasil = "B002"
    cariBarangDenganKodeKaku(kodeUjiBerhasil, barangString, barangInt)

    // 7. Cetak Footer & Identitas Penutup
    tampilkanFooter()
    // Catatan: jika terjadi galat fatal di Kotlin, gunakan `kotlin.system.exitProcess(1)`
    // untuk mengembalikan exit code 1 ke sistem operasi. Eksekusi normal berakhir dengan 0.
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
    [Mulai]
      └──> fun main()
            ├──> Inisialisasi matriks barangString[3][4] & barangInt[3][1]
            ├──> tampilkanHeader() ──> Cetak judul & biodata (Aturan 12)
            ├──> tampilkanKatalog() ─> Cetak 3 produk master secara manual
            ├──> Simulasi 1: kodeUjiGagal = "b002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "b002" == "B001" ? (false)
            │            ├── "b002" == "B002" ? (false, karena 'b' != 'B')
            │            ├── "b002" == "B003" ? (false)
            │            └── Masuk blok else ──> Cetak [GAGAL] Case-Sensitive
            ├──> Simulasi 2: kodeUjiBerhasil = "B002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "B002" == "B001" ? (false)
            │            └── "B002" == "B002" ? (true!) ──> Cetak Rincian B002
            ├──> tampilkanFooter() ──> Cetak verifikasi identitas penutup
            └──> Akhir fun main() ──> Exit code 0 ──> [Selesai]

 2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
    - `kotlin.String` & Perbandingan `==` (Structural) vs `===` (Referential):
      Di balik layar JVM, Kotlin tetap memakai objek `java.lang.String`. Namun
      compiler `kotlinc` mengompile `a == b` menjadi pemanggilan aman
      `Intrinsics.areEqual(a, b)` yang memanggil `.equals()` tanpa risiko
      `NullPointerException`. Jika ingin mengecek alamat memori (seperti `==` di
      Java), Kotlin menyediakan operator `===`.
    - `IntArray` vs `Array<Int>`:
      `Array<Int>` di JVM berubah menjadi `Integer[]` (boxed objects), sedangkan
      `IntArray` (`intArrayOf(...)`) langsung dikompilasi menjadi array primitif
      `int[]` yang lebih hemat RAM dan setara performanya dengan `int[][]` Java.
    - `val` vs `const val`:
      `const val` nilainya harus diketahui saat kompilasi (compile-time constant)
      dan hanya boleh di top-level/object untuk tipe primitif & String. `val`
      adalah referensi read-only yang nilainya ditentukan saat runtime (mirip
      `final` di Java).
    - `kotlin.system.exitProcess(1)`:
      Fungsi standar Kotlin untuk menghentikan proses JVM dengan kode status
      error tertentu (exit code 1), padanan dari `System.exit(1)` di Java.
    - Pemetaan Lintas Bahasa (Apple-to-Apple):
      * C++    : `kodeInput == barangString[0][0]` (top-level `int main()`)
      * Kotlin : `kodeInput == barangString[0][0]` (top-level `fun main()`)
      * Java   : `kodeInput.equals(barangString[0][0])` (wajib dalam class)
      * C#     : `kodeInput == barangString[0, 0]` (wajib dalam class)

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Tertukar `===` dengan `==` di Kotlin:
      Pemula yang berasal dari JavaScript/PHP sering mengira `===` di Kotlin
      adalah strict equality isi teks. Padahal di Kotlin, `===` justru mengecek
      kesamaan alamat referensi objek di memori! Untuk isi String, selalu pakai `==`.
    - Lupa tanda kurung kurawal `${...}` pada String Template array:
      Menulis `"$barangString[0][0]"` hanya mencetak alamat objek `barangString`
      diikuti teks literal `"[0][0]"`. Akses elemen array atau properti di dalam
      string wajib dibungkus kurung kurawal: `"${barangString[0][0]}"`.
    - Tertukar `val` dengan `var`:
      Jika mencoba mengubah ulang isi variabel `val kodeUji = "b002"`, compiler
      Kotlin akan menolak dengan pesan *Val cannot be reassigned*.
 ============================================================================
*/
