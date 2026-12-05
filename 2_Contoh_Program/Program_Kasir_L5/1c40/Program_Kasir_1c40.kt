/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi Kotlin
 * Bahasa       : Kotlin (JVM 2.1.0, Statically Typed, Null-Safe & Concise)
 * Target UI    : Jetpack Compose (Aplikasi Mobile Android Modern)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c40:
 * Melanjutkan Versi 1c30 (keranjang statis multi-item), pada Versi 1c40 ini
 * sistem kasir berevolusi menangani LOGIKA BISNIS FINANSIAL LENGKAP sebelum
 * masuk ke materi Perulangan (Looping) di Versi 1d:
 * 1. Evaluasi Diskon Belanja menggunakan percabangan rentang (if-else).
 * 2. Pemilihan Metode Pembayaran diskrit menggunakan ekspresi 'when' (padanan
 *    modern 'switch-case' di C++) beserta penentuan Biaya Admin.
 * 3. Operasi aritmetika tipe data campuran (Int dan Double) dengan pembulatan
 *    presisi .roundToInt() dari pustaka kotlin.math.
 * 4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - JETBRAINS):
 * Menurut panduan resmi Kotlin Coding Conventions dari JetBrains:
 * 1. Variabel lokal, properti, dan fungsi WAJIB memakai 'camelCase' (contoh:
 *    barangString, totalBelanjaKotor, biayaAdmin, uangKembalian).
 * 2. Nama Class/Object (nanti di Versi 3a) memakai 'PascalCase'.
 * 3. Konstanta tingkat atas (const val) memakai 'UPPER_SNAKE_CASE' (contoh:
 *    BATAS_MIN_DISKON). Catatan Kompromi Aturan 12 vs 4.3: Variabel identitas
 *    template (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa,
 *    versiProgram) sengaja memakai 'camelCase' agar seragam lintas 9 bahasa dan
 *    mudah disunting mahasiswa sebagai bagian template Aturan 12.
 * 4. Selalu prioritaskan 'val' (immutable/read-only) ketimbang 'var' (mutable)
 *    bila nilainya tidak pernah diubah setelah inisialisasi.
 *
 * KLARIFIKASI PARADIGMA & KOMPARASI C++ (ATURAN 13):
 * - Top-Level main(): Sama seperti C++ yang punya fungsi bebas int main(),
 *   Kotlin mengizinkan penulisan 'fun main()' langsung di luar class (berbeda
 *   dengan Java/C# yang memaksa membungkusnya di dalam class). Namun di versi
 *   1c40 ini kita tetap murni prosedural tanpa membuat objek/class OOP.
 * - Output Terminal: 'println()' di Kotlin adalah padanan ringkas dari
 *   'cout << ... << endl;' di C++.
 * - String Equality & Template: Sama seperti C++, Kotlin memakai '==' untuk
 *   membandingkan isi String (structural equality). Kotlin juga mendukung
 *   String Template ("Rp $harga1") yang lebih ringkas dibanding rantai '<<' C++.
 * - Transisi Terminologi PBO: Data lokal di dalam fun main() saat ini masih
 *   berupa VARIABEL independen; di Versi 3a nanti berubah menjadi ATRIBUT milik
 *   objek, dan blok logika dipecah menjadi fungsi (Versi 2a) lalu METHOD (3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja dibatasi pada:
 * - 3 produk master (B001, B002, B003) tanpa atribut kemasan, ukuran, & stok.
 * - Keranjang statis 2 slot belanja (Slot 1 & Slot 2).
 * - Diskon tunggal (>= Rp 100.000 mendapat 5%) & 2 opsi metode bayar (Tunai, QRIS).
 * Mahasiswa wajib melengkapi inventaris, menambahkan atribut yang dihilangkan,
 * memperluas slot belanja, membuat diskon bertingkat (10% / 5% / 0%), menambah
 * metode Transfer Bank & Kartu Debit, serta validasi uang bayar kurang.
 */

import kotlin.math.roundToInt // [BARU 1c40 - Aturan 21] Pustaka matematika standar Kotlin untuk pembulatan Double ke Int terdekat

fun main() {
    // ========================================================================
    // 0. WATERMARKING IDENTITAS & KONSTANTA BISNIS (ATURAN 12)
    // ========================================================================
    // Variabel template identitas resmi untuk Header & Footer terminal
    // Keyword 'val' di Kotlin mengunci referensi agar tidak berubah (mirip const di C++)
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 1c40"

    // Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE sesuai konvensi konstanta)
    val BATAS_MIN_DISKON  = 100000
    val TARIF_DISKON_5    = 0.05
    val BIAYA_ADMIN_TUNAI = 0
    val BIAYA_ADMIN_QRIS  = 1000

    // ========================================================================
    // 1. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI HOMOGEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom atribut dasar
    // Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
    // (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
    val barangString: Array<Array<String>> = arrayOf(
        arrayOf("B001", "Beras Maknyuss", "Maknyuss", "Sembako"),
        arrayOf("B002", "Gula Pasir", "Gulaku", "Sembako"),
        arrayOf("B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako")
    )

    // Matriks Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
    val barangInt: Array<IntArray> = arrayOf(
        intArrayOf(75000),
        intArrayOf(18000),
        intArrayOf(28000)
    )

    // ========================================================================
    // 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
    // ========================================================================
    // println() mencetak teks plus baris baru (padanan cout << ... << endl di C++)
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram (EDISI KOTLIN)")
    println("Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja")
    println("Pengembang / Kasir Resmi : $namaPengembang")
    println("======================================================================")
    println("[IDENTITAS MAHASISWA]")
    println("Kelas : $kelasMahasiswa")
    println("NPM   : $npmMahasiswa")
    println("Nama  : $namaMahasiswa")
    println("======================================================================")

    // ========================================================================
    // 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
    // ========================================================================
    // Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
    // matriks diakses manual via indeks [0], [1], dan [2].
    println("\nDAFTAR PRODUK PILIHAN DI ETALASE:")
    println("1. [${barangString[0][0]}] ${barangString[0][1]} (${barangString[0][2]}) [${barangString[0][3]}] - Rp ${barangInt[0][0]}")
    println("2. [${barangString[1][0]}] ${barangString[1][1]} (${barangString[1][2]}) [${barangString[1][3]}] - Rp ${barangInt[1][0]}")
    println("3. [${barangString[2][0]}] ${barangString[2][1]} (${barangString[2][2]}) [${barangString[2][3]}] - Rp ${barangInt[2][0]}")
    println("======================================================================")

    // ========================================================================
    // 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
    // ========================================================================
    println("\n[MEMULAI PENGISIAN KERANJANG BELANJA]")

    // --- Slot Belanja 1 ---
    val pilihanKode1 = "B001" // Simulasi input non-interaktif: Beras Maknyuss
    val qty1         = 2      // Membeli 2 item

    var nama1  = "Barang Tidak Ditemukan"
    var merk1  = "-"
    var harga1 = 0

    if (pilihanKode1 == barangString[0][0]) {
        nama1  = barangString[0][1]
        merk1  = barangString[0][2]
        harga1 = barangInt[0][0]
    } else if (pilihanKode1 == barangString[1][0]) {
        nama1  = barangString[1][1]
        merk1  = barangString[1][2]
        harga1 = barangInt[1][0]
    } else if (pilihanKode1 == barangString[2][0]) {
        nama1  = barangString[2][1]
        merk1  = barangString[2][2]
        harga1 = barangInt[2][0]
    }

    val subtotal1 = qty1 * harga1 // 2 * 75000 = 150000

    println("--- Slot Belanja 1 Ditambahkan ---")
    println("Item     : [$pilihanKode1] $nama1 ($merk1)")
    println("Harga    : Rp $harga1")
    println("Kuantitas: $qty1")
    println("Subtotal : Rp $subtotal1")

    // --- Slot Belanja 2 ---
    val pilihanKode2 = "B002" // Simulasi input non-interaktif: Gula Pasir
    val qty2         = 3      // Membeli 3 item

    var nama2  = "Barang Tidak Ditemukan"
    var merk2  = "-"
    var harga2 = 0

    if (pilihanKode2 == barangString[0][0]) {
        nama2  = barangString[0][1]
        merk2  = barangString[0][2]
        harga2 = barangInt[0][0]
    } else if (pilihanKode2 == barangString[1][0]) {
        nama2  = barangString[1][1]
        merk2  = barangString[1][2]
        harga2 = barangInt[1][0]
    } else if (pilihanKode2 == barangString[2][0]) {
        nama2  = barangString[2][1]
        merk2  = barangString[2][2]
        harga2 = barangInt[2][0]
    }

    val subtotal2 = qty2 * harga2 // 3 * 18000 = 54000

    println("\n--- Slot Belanja 2 Ditambahkan ---")
    println("Item     : [$pilihanKode2] $nama2 ($merk2)")
    println("Harga    : Rp $harga2")
    println("Kuantitas: $qty2")
    println("Subtotal : Rp $subtotal2")

    // ========================================================================
    // 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
    // ========================================================================
    // Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
    // batas minimum (range >= 100.000), sistem langsung memotong 5%.
    val totalBelanjaKotor = subtotal1 + subtotal2 // 150000 + 54000 = 204000
    val persenDiskon: Double

    if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
        persenDiskon = TARIF_DISKON_5
    } else {
        persenDiskon = 0.0
    }

    // [BARU 1c40 - Aturan 21] .roundToInt() membulatkan Double ke Int terdekat (setara static_cast<int>(round(...)) di C++)
    val nominalDiskon      = (totalBelanjaKotor * persenDiskon).roundToInt()
    val totalSetelahDiskon = totalBelanjaKotor - nominalDiskon // 204000 - 10200 = 193800

    // ========================================================================
    // 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (WHEN EXPRESSION)
    // ========================================================================
    // Di Kotlin tidak ada keyword 'switch'; sebagai gantinya ada 'when' yang
    // lebih aman karena tidak perlu menulis 'break' di setiap cabang!
    val metodePembayaran = 2 // Simulasi pelanggan memilih metode 2 (QRIS)
    var namaMetode       = ""
    var biayaAdmin       = 0

    when (metodePembayaran) { // [BARU 1c40 - Aturan 21] Padanan switch-case C++ di Kotlin, otomatis berhenti setelah cabang cocok
        1 -> {                // [BARU 1c40 - Aturan 21] Cabang opsi 1: pembayaran tunai bebas biaya layanan
            namaMetode = "Tunai (Cash)"
            biayaAdmin = BIAYA_ADMIN_TUNAI
        }
        2 -> {
            namaMetode = "QRIS (Dompet Digital)"
            biayaAdmin = BIAYA_ADMIN_QRIS
        }
        else -> {             // [BARU 1c40 - Aturan 21] Pengganti 'default:' di C++ untuk menangkap opsi tidak dikenal
            namaMetode = "Metode Tidak Valid"
            biayaAdmin = 0
        }
    }

    // ========================================================================
    // 7. KALKULASI TOTAL TAGIHAN AKHIR (GRAND TOTAL) & UANG KEMBALIAN
    // ========================================================================
    val totalTagihanAkhir = totalSetelahDiskon + biayaAdmin // 193800 + 1000 = 194800
    val uangBayar         = 200000                          // Simulasi uang diterima dari pelanggan
    val uangKembalian     = uangBayar - totalTagihanAkhir   // 200000 - 194800 = 5200

    // ========================================================================
    // 8. CETAK STRUK BELANJA LENGKAP & FOOTER IDENTITAS (ATURAN 12)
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
    println("TOTAL BELANJA KOTOR       : Rp $totalBelanjaKotor")
    println("POTONGAN DISKON (${(persenDiskon * 100).roundToInt()}%)      : -Rp $nominalDiskon")
    println("TOTAL SETELAH DISKON      : Rp $totalSetelahDiskon")
    println("METODE PEMBAYARAN         : $namaMetode")
    println("BIAYA LAYANAN / ADMIN     : +Rp $biayaAdmin")
    println("----------------------------------------------------------------------")
    println("TOTAL TAGIHAN AKHIR       : Rp $totalTagihanAkhir")
    println("UANG DITERIMA             : Rp $uangBayar")
    println("UANG KEMBALIAN            : Rp $uangKembalian")
    println("======================================================================")
    println("Terima kasih telah berbelanja di Warung Makmur Jaya!")
    println("======================================================================")
    println("[VERIFIKASI TUGAS MAHASISWA]")
    println("Program diselesaikan oleh : $namaMahasiswa")
    println("NPM                       : $npmMahasiswa")
    println("Kelas                     : $kelasMahasiswa")
    println("Versi Program             : $versiProgram")
    println("Pengembang Baseline       : $namaPengembang")
    println("======================================================================")
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai fun main()]
      +--> Inisialisasi identitas Aturan 12 & konstanta tarif bisnis (val)
      +--> Inisialisasi matriks 2D barangString & barangInt
      +--> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
      +--> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
      +--> [Slot 1] Cocokkan B001 -> qty1=2 x 75000 = subtotal1 (150000)
      +--> [Slot 2] Cocokkan B002 -> qty2=3 x 18000 = subtotal2 (54000)
      +--> Akumulasi totalBelanjaKotor = 204000
      +--> [if-else] Cek >= 100000 -> persenDiskon = 0.05 -> nominalDiskon = 10200
      +--> totalSetelahDiskon = 193800
      +--> [when] Metode 2 (QRIS) -> biayaAdmin = 1000
      +--> totalTagihanAkhir = 194800 -> uangKembalian = 200000 - 194800 = 5200
      +--> Cetak Struk Belanja & Footer Verifikasi Identitas
      +--> [Selesai]

 2. DEEP-DIVE PUSTAKA & KONSEP BARU (ATURAN 21):
    a) Pustaka kotlin.math & Extension Function .roundToInt():
       - Asal: Paket standar multiplatform Kotlin ('kotlin.math').
       - Cara kerja di memori: Perkalian Int * Double menghasilkan nilai Double
         IEEE 754 yang berpotensi memiliki galat pecahan biner tipis (misal
         10199.999999999998). Jika langsung memakai '.toInt()', angka di
         belakang koma dipotong paksa (truncation) menjadi 10199! Fungsi
         '.roundToInt()' membulatkan ke bilangan bulat terdekat terlebih dahulu
         sehingga hasilnya akurat 10200.
       - Perbandingan C++: Padanan dari 'static_cast<int>(round(...))' di <cmath>.
    b) Ekspresi 'when' vs 'switch-case' di C++:
       - Kotlin mengganti 'switch-case' dengan 'when'. Setiap cabang memakai
         panah '->' dan otomatis selesai setelah dieksekusi (bebas bug lupa
         menulis 'break;' / fall-through seperti di C++ atau Java).
       - Cabang default di C++ ('default:') ditulis sebagai 'else ->' di Kotlin.
    c) Kebersihan Output Terminal (println):
       - println() selalu mengeluarkan baris baru dan tidak menyimpan state
         formatting global yang bisa bocor ke baris berikutnya.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Mencoba memakai sintaks 'switch (metodePembayaran) { case 1: ... }' di
      Kotlin! Compiler Kotlin akan menolak karena Kotlin memakai 'when'.
    - Menulis pembagian integer '5 / 100' untuk tarif diskon: hasilnya '0'
      karena Int dibagi Int menghasilkan Int. Selalu pakai '0.05' atau '5.0 / 100.0'.
    - Memakai '.toInt()' langsung pada hasil perkalian Double tanpa '.roundToInt()',
      yang berisiko selisih Rp 1 akibat representasi biner IEEE 754.
    - Menulis '$barangString[0][0]' tanpa kurung kurawal di String Template!
      Untuk elemen array/ekspresi kompleks, WAJIB bungkus dengan '${...}'.
 ============================================================================
*/
