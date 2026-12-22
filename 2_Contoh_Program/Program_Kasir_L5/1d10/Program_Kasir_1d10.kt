/*
 * ============================================================================
 * NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
 * BAHASA         : Kotlin (kotlinc-jvm 2.1.0)
 * PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
 * ============================================================================
 *
 * DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
 * ----------------------------------------------------------------------------
 * Pada versi sebelumnya (1c40), kita sudah memakai percabangan untuk memilih
 * produk, menghitung diskon, dan memproses metode bayar. Namun, daftar etalase
 * serta baris item belanja masih dicetak manual per indeks ([0], [1], dst).
 * Kalau produk bertambah jadi 20, kode bakal panjang berulang dan rawan bug!
 *
 * Di Versi 1d10 ini, kita menerapkan prinsip DRY (Don't Repeat Yourself)
 * memakai perulangan terhitung (Counted Loop: for / range `0 until N`):
 *   1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
 *   2. Otomatisasi input keranjang tetap (KAPASITAS_KERANJANG = 2) via for-loop.
 *   3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
 *   4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
 *   5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.
 *
 * CATATAN ATURAN 9 (THE MISSING CODE METHOD):
 * ----------------------------------------------------------------------------
 * Contoh program dosen ini sengaja hanya memuat 4 barang master acak
 * (BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
 * dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
 * pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * ----------------------------------------------------------------------------
 * Mengacu pada Official Kotlin Coding Conventions (JetBrains):
 *   - UPPER_SNAKE_CASE : Konstanta compile-time `const val` di level top-level
 *                        (contoh: JUMLAH_BARANG, KAPASITAS_KERANJANG).
 *   - camelCase        : Variabel lokal (`val`/`var`), array, parameter, &
 *                        nama fungsi top-level (contoh: katalogBarang, hargaBarang,
 *                        hitungTotalKeranjang).
 *   - PascalCase       : Disiapkan khusus untuk nama Class saat memasuki materi
 *                        OOP murni pada Versi 3a mendatang.
 *
 * Kompromi Penamaan Konstanta Template Aturan 12 vs Aturan 4.3:
 *   Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap memakai camelCase agar
 *   seragam lintas 9 bahasa dan langsung dikenali sebagai slot biodata.
 *
 * KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
 * ----------------------------------------------------------------------------
 *   - Struktur Bahasa vs Paradigma: Seperti C++, Kotlin mengizinkan fungsi
 *     `main()` dan fungsi pembantu ditulis langsung di level file (top-level
 *     functions) TANPA pembungkus `class`! Berbeda dengan Java atau C# yang
 *     secara sintaksis memaksa semua kode masuk ke dalam blok `class`.
 *   - Output terminal: `println(...)` dan `print(...)` adalah padanan langsung
 *     dari `cout << ... << endl` dan `cout << ...` di C++, sementara
 *     `System.err.println(...)` adalah padanan dari `cerr << ... << endl`.
 *   - Tipe data: `Long` di Kotlin (64-bit) setara dengan `long long` di C++,
 *     sedangkan `Int` (32-bit) setara dengan `int`.
 *   - Transisi istilah PBO: array `katalogBarang` dan fungsi `tampilkanEtalase()`
 *     yang masih berdiri bebas di level file ini kelak dibungkus menjadi
 *     *Property/Atribut* dan *Method* milik objek pada versi PBO (3a).
 * ============================================================================
 */

import java.util.Scanner           // Pustaka pembaca token input dari stdin (padanan std::cin di C++)
import kotlin.system.exitProcess   // Fungsi standar Kotlin untuk menghentikan JVM dengan exit code tertentu

// ============================================================================
// KONSTANTA KONFIGURASI SISTEM (UPPER_SNAKE_CASE)
// `const val` di Kotlin adalah padanan `const` global pada C++.
// ============================================================================
const val JUMLAH_BARANG = 4               // Jumlah barang master acak pada baseline dosen
const val KAPASITAS_KERANJANG = 2         // Kapasitas tetap item belanja yang diproses for-loop
const val BATAS_MIN_DISKON = 100000L      // Ambang batas diskon 5% dalam tipe Long (64-bit)
const val PERSEN_DISKON = 5               // Besaran diskon standar 5% sesuai spesifikasi 1d10

// ============================================================================
// FUNGSI UTAMA (ENTRY POINT PROGRAM)
// ============================================================================
fun main() {
    // ------------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    //    Variabel template ini wajib tampil di Header & Footer terminal.
    // ------------------------------------------------------------------------
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 1d10"

    // ------------------------------------------------------------------------
    // 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - ARRAY 2D & 1D)
    //    Kolom matriks katalogBarang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
    // ------------------------------------------------------------------------
    val katalogBarang: Array<Array<String>> = arrayOf(
        arrayOf("BRG02", "Gula Pasir Putih",       "Sembako"),
        arrayOf("BRG05", "Tepung Terigu Segitiga", "Sembako"),
        arrayOf("BRG20", "Air Mineral Galon",      "Minuman"),
        arrayOf("BRG07", "Teh Celup Melati",       "Minuman")
    )
    val hargaBarang: LongArray = longArrayOf(
        18000L, // BRG02
        13000L, // BRG05
        20000L, // BRG20
        8000L   // BRG07
    )

    // Array paralel untuk menyimpan pilihan indeks barang, kuantitas, dan subtotal tiap slot keranjang
    val keranjangPilihan = IntArray(KAPASITAS_KERANJANG)
    val keranjangQty     = IntArray(KAPASITAS_KERANJANG)
    val subtotalItem     = LongArray(KAPASITAS_KERANJANG)

    // Keyword `in` di Kotlin merupakan kata kunci loop, sehingga `System.in` wajib di-escape pakai backtick (`in`)
    Scanner(System.`in`).use { scanner ->
        // --------------------------------------------------------------------
        // 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
        // --------------------------------------------------------------------
        tampilkanHeader(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
        tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_BARANG)

        // --------------------------------------------------------------------
        // 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
        // --------------------------------------------------------------------
        if (!prosesInputKeranjang(scanner, katalogBarang, JUMLAH_BARANG, KAPASITAS_KERANJANG,
                                  keranjangPilihan, keranjangQty)) {
            scanner.close()
            exitProcess(1) // Keluar dengan exit code 1 bila input gagal/EOF (padanan `return 1` di C++)
        }

        // --------------------------------------------------------------------
        // 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
        // --------------------------------------------------------------------
        val totalBelanjaKotor = hitungTotalKeranjang(
            hargaBarang, keranjangPilihan, keranjangQty, subtotalItem, KAPASITAS_KERANJANG
        )

        // Aritmetika integer Long agar kalkulasi diskon 5% bebas galat pembulatan floating-point
        val diskonBelanja: Long = if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
            (totalBelanjaKotor * PERSEN_DISKON) / 100L
        } else {
            0L
        }
        val totalTagihanAkhir = totalBelanjaKotor - diskonBelanja

        // --------------------------------------------------------------------
        // 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
        // --------------------------------------------------------------------
        println("\n--- PROSES PEMBAYARAN TUNAI ---")
        println("Total Belanja Kotor       : ${formatRupiah(totalBelanjaKotor)}")
        println("Diskon Belanja ($PERSEN_DISKON%)       : ${formatRupiah(diskonBelanja)}")
        println("Total Tagihan Akhir       : ${formatRupiah(totalTagihanAkhir)}")

        val outUangBayar = LongArray(1) // Penampung nilai keluaran (padanan parameter referensi `long long&` di C++)
        if (!bacaNominalAman(scanner, "Masukkan Uang Tunai (Rp)  : ", outUangBayar)) {
            scanner.close()
            exitProcess(1)
        }
        val uangBayar = outUangBayar[0]

        if (uangBayar < 0L) {
            System.err.println("[Error]: Uang tunai tidak boleh bernilai negatif.")
            scanner.close()
            exitProcess(1)
        }
        if (uangBayar < totalTagihanAkhir) {
            println("[Info]: Uang tunai kurang sebesar ${formatRupiah(totalTagihanAkhir - uangBayar)}.")
        }

        val uangKembalian = uangBayar - totalTagihanAkhir

        // --------------------------------------------------------------------
        // 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
        // --------------------------------------------------------------------
        tampilkanStruk(katalogBarang, hargaBarang, keranjangPilihan, keranjangQty,
                       subtotalItem, KAPASITAS_KERANJANG, namaPengembang,
                       totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
                       uangBayar, uangKembalian)
        tampilkanFooter(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
    }
}

// ============================================================================
// IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
// ============================================================================

// Memformat bilangan bulat menjadi format mata uang Indonesia, misal 116000 -> "Rp 116.000"
fun formatRupiah(nominal: Long): String {
    val negatif = nominal < 0L
    val nilaiAbs = if (negatif) -nominal else nominal
    val angkaStr = nilaiAbs.toString() // Konversi Long ke String (padanan `std::to_string` di C++)
    val terformat = StringBuilder()    // Buffer mutable agar penyisipan karakter di loop efisien
    val panjang = angkaStr.length

    // Counted loop `0 until panjang`: berjalan dari 0 hingga (panjang - 1) agar bebas Off-By-One Error
    for (i in 0 until panjang) {
        terformat.append(angkaStr[i])
        val sisaDigit = panjang - 1 - i
        if (sisaDigit > 0 && sisaDigit % 3 == 0) {
            terformat.append('.')
        }
    }

    val prefix = if (negatif) "Rp -" else "Rp "
    return prefix + terformat.toString()
}

// Membaca masukan bertipe Int dengan pengaman non-numerik dan EOF agar program tidak pernah hang
fun bacaAngkaAman(scanner: Scanner, prompt: String, outNilai: IntArray): Boolean {
    print(prompt) // `print` tanpa newline agar kursor input tetap sebaris dengan prompt
    if (!scanner.hasNext()) {
        System.err.println("\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca.")
        return false
    }
    val token = scanner.next() // Membaca 1 token dipisah spasi/newline (identik dengan `cin >>` di C++)
    val parsed = token.toIntOrNull() // Mengembalikan null jika token bukan angka bulat (tanpa melempar exception)
    if (parsed == null) {
        System.err.println("[Error]: Input tidak valid! Harap masukkan angka bulat.")
        return false
    }
    outNilai[0] = parsed
    return true
}

// Membaca masukan bertipe Long (nominal uang) secara aman terhadap non-numerik dan EOF
fun bacaNominalAman(scanner: Scanner, prompt: String, outNilai: LongArray): Boolean {
    print(prompt)
    if (!scanner.hasNext()) {
        System.err.println("\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca.")
        return false
    }
    val token = scanner.next()
    val parsed = token.toLongOrNull()
    if (parsed == null) {
        System.err.println("[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.")
        return false
    }
    outNilai[0] = parsed
    return true
}

// Mencetak Header awal program lengkap dengan identitas Aturan 12
fun tampilkanHeader(namaPengembang: String,
                    namaMahasiswa: String,
                    npmMahasiswa: String,
                    kelasMahasiswa: String,
                    versiProgram: String) {
    val garisSamaDengan = "=".repeat(70) // Fungsi bawaan String.repeat() (padanan `setfill('=') << setw(70)` di C++)
    println(garisSamaDengan)
    println("WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram")
    println("Pengembang : $namaPengembang")
    println("Programmer : $namaMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Kelas      : $kelasMahasiswa")
    println(garisSamaDengan)
}

// Menelusuri array katalogBarang menggunakan for-loop (konsep DRY: tulis pola 1x, ulang N kali)
fun tampilkanEtalase(katalogBarang: Array<Array<String>>,
                     hargaBarang: LongArray,
                     jumlahBarang: Int) {
    val garisStrip = "-".repeat(70)

    println("\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---")
    println(garisStrip)
    // `String.format("%-Ns", ...)` meratakan teks ke kiri selebar N karakter (padanan `left << setw(N)` di C++)
    println(String.format("%-4s%-8s%-26s%-14s%-18s",
            "No", "Kode", "Nama Produk", "Kategori", "Harga"))
    println(garisStrip)

    for (i in 0 until jumlahBarang) {
        println(String.format("%-4d%-8s%-26s%-14s%-18s",
                (i + 1),
                katalogBarang[i][0],
                katalogBarang[i][1],
                katalogBarang[i][2],
                formatRupiah(hargaBarang[i])))
    }

    println(garisStrip)
    println("[Info]: $jumlahBarang produk berhasil dimuat ke etalase secara otomatis via for-loop.")
}

// Mengumpulkan pilihan barang & kuantitas pelanggan sebanyak kapasitasKeranjang via for-loop
fun prosesInputKeranjang(scanner: Scanner,
                         katalogBarang: Array<Array<String>>,
                         jumlahBarang: Int,
                         kapasitasKeranjang: Int,
                         keranjangPilihan: IntArray,
                         keranjangQty: IntArray): Boolean {
    println("\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: $kapasitasKeranjang ITEM BELANJA) ---")

    val bufferInput = IntArray(1)
    for (j in 0 until kapasitasKeranjang) {
        val promptPilih = "Pilih Nomor Barang ke-${j + 1} (1-$jumlahBarang) : "
        if (!bacaAngkaAman(scanner, promptPilih, bufferInput)) {
            return false
        }
        val nomorPilihan = bufferInput[0]
        if (nomorPilihan < 1 || nomorPilihan > jumlahBarang) {
            System.err.println("[Error]: Nomor barang $nomorPilihan di luar rentang menu (1-$jumlahBarang).")
            return false
        }

        val idx = nomorPilihan - 1 // Konversi nomor menu (mulai 1) ke indeks array Kotlin (mulai 0)
        keranjangPilihan[j] = idx

        val promptQty = "Jumlah Beli ${katalogBarang[idx][1]} : "
        if (!bacaAngkaAman(scanner, promptQty, bufferInput)) {
            return false
        }
        val qty = bufferInput[0]
        if (qty <= 0) {
            System.err.println("[Error]: Jumlah beli harus lebih besar dari 0.")
            return false
        }
        keranjangQty[j] = qty
    }

    return true
}

// Menghitung subtotal tiap item keranjang sekaligus mengakumulasi totalBelanjaKotor via for-loop
fun hitungTotalKeranjang(hargaBarang: LongArray,
                         keranjangPilihan: IntArray,
                         keranjangQty: IntArray,
                         subtotalItem: LongArray,
                         kapasitasKeranjang: Int): Long {
    var totalBelanjaKotor = 0L // `var` karena nilainya berubah (mutable accumulator); wajib mulai dari 0!

    for (j in 0 until kapasitasKeranjang) {
        val idx = keranjangPilihan[j]
        subtotalItem[j] = keranjangQty[j].toLong() * hargaBarang[idx]
        totalBelanjaKotor += subtotalItem[j] // Operator += menambah nilai accumulator di tiap iterasi
    }

    return totalBelanjaKotor
}

// Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang
fun tampilkanStruk(katalogBarang: Array<Array<String>>,
                   hargaBarang: LongArray,
                   keranjangPilihan: IntArray,
                   keranjangQty: IntArray,
                   subtotalItem: LongArray,
                   kapasitasKeranjang: Int,
                   namaKasir: String,
                   totalBelanjaKotor: Long,
                   diskonBelanja: Long,
                   totalTagihanAkhir: Long,
                   uangBayar: Long,
                   uangKembalian: Long) {
    val garisSamaDengan = "=".repeat(70)
    val garisStrip = "-".repeat(70)

    println("\n$garisSamaDengan")
    println("                     STRUK PEMBELIAN KONSUMEN")
    println("                       WARUNG MAKMUR JAYA")
    println("                    Kasir : $namaKasir")
    println(garisSamaDengan)
    println(String.format("%-4s%-26s%-16s%-6s%-18s",
            "No", "Nama Produk", "Harga", "Qty", "Subtotal"))
    println(garisStrip)

    for (j in 0 until kapasitasKeranjang) {
        val idx = keranjangPilihan[j]
        println(String.format("%-4d%-26s%-16s%-6d%-18s",
                (j + 1),
                katalogBarang[idx][1],
                formatRupiah(hargaBarang[idx]),
                keranjangQty[j],
                formatRupiah(subtotalItem[j])))
    }

    println(garisStrip)
    println("Total Belanja Kotor       : ${formatRupiah(totalBelanjaKotor)}")
    println("Diskon Belanja ($PERSEN_DISKON%)       : ${formatRupiah(diskonBelanja)}")
    println("Total Tagihan Akhir       : ${formatRupiah(totalTagihanAkhir)}")
    println(garisStrip)
    println("Uang Tunai Diserahkan     : ${formatRupiah(uangBayar)}")
    println("Uang Kembalian            : ${formatRupiah(uangKembalian)}")
    println(garisSamaDengan)
}

// Mencetak Footer penutup program dengan seluruh identitas Aturan 12
fun tampilkanFooter(namaPengembang: String,
                    namaMahasiswa: String,
                    npmMahasiswa: String,
                    kelasMahasiswa: String,
                    versiProgram: String) {
    val garisSamaDengan = "=".repeat(70)
    println("\n$garisSamaDengan")
    println("PROGRAM TRANSAKSI SELESAI ($versiProgram)")
    println("Terima kasih atas kunjungan Anda di Warung Makmur Jaya!")
    println("Pengembang      : $namaPengembang")
    println("Dikerjakan oleh : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa")
    println(garisSamaDengan)
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
 *    [Mulai di fun main()]
 *       |--> Inisialisasi konstanta, identitas Aturan 12, & array katalog 4 barang
 *       |--> tampilkanHeader()      : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
 *       |--> tampilkanEtalase()     : for (i in 0 until 4) cetak 4 barang acak otomatis
 *       |--> prosesInputKeranjang() : for (j in 0 until 2) input pilihan & qty + validasi EOF/range
 *       |--> hitungTotalKeranjang() : for (j in 0 until 2) hitung subtotalItem[j] & akumulasi total
 *       |--> Evaluasi Diskon        : totalBelanjaKotor >= 100.000 ? diskon 5% : 0
 *       |--> Input Uang Bayar       : bacaNominalAman() + hitung uangKembalian
 *       |--> tampilkanStruk()       : for (j in 0 until 2) cetak item struk + ringkasan bayar
 *       |--> tampilkanFooter()      : Cetak penutup & watermark identitas lengkap
 *    [Selesai normal (exit 0) / exitProcess(1) bila error]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA C++ (ATURAN 13)
 *    a) Perulangan `for (i in 0 until N)` di Kotlin:
 *       - Tidak memakai sintaks 3-bagian gaya C++ (`for (int i = 0; i < N; i++)`).
 *       - `0 until N` menghasilkan rentang setengah terbuka `[0, N)` sehingga batas
 *         atas `N` otomatis dikecualikan—mengurangi risiko Off-By-One Error!
 *    b) `toIntOrNull()` / `toLongOrNull()` & Null Safety:
 *       - Berbeda dengan Java yang melempar exception `NumberFormatException` atau
 *         C++ yang men-set `cin.fail()`, Kotlin menyediakan konversi aman yang
 *         mengembalikan `null` bila token input bukan angka.
 *    c) `IntArray` & `LongArray` vs `Array<Int>`:
 *       - `IntArray` dan `LongArray` dikompilasi menjadi array primitif JVM (`int[]`,
 *         `long[]`) yang ringan tanpa overhead *autoboxing* objek `Integer`/`Long`.
 *    d) `String.repeat(70)` & String Template (`$variabel`, `${ekspresi}`):
 *       - Menggantikan `setfill('=') << setw(70)` dan rantai operator `<<` pada C++,
 *         membuat kode cetak header/struk jauh lebih ringkas dan mudah dibaca.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
 *    a) Tertukar `0..N` vs `0 until N`:
 *       `0..4` di Kotlin bersifat inklusif (`0, 1, 2, 3, 4` -> 5 elemen!), sedangkan
 *       `0 until 4` berhenti di `3` (`0, 1, 2, 3`). Memakai `0..jumlahBarang` akan
 *       memicu `ArrayIndexOutOfBoundsException`!
 *    b) Lupa Backtick pada `System.\`in\``:
 *       `in` adalah keyword di Kotlin (dipakai di `for (x in ...)`). Memanggil
 *       `System.in` tanpa backtick akan ditolak oleh compiler `kotlinc`.
 *    c) Mencoba Mengubah Variabel `val`:
 *       `val` bersifat read-only (immutable reference). Variabel accumulator seperti
 *       `totalBelanjaKotor` wajib dideklarasikan dengan `var`.
 *    d) Lupa `.toLong()` Saat Mengalikan `Int` Besar:
 *       Mengalikan dua `Int` yang hasilnya melebihi 2,14 miliar akan *overflow*
 *       sebelum sempat disimpan ke `Long`. Biasakan konversi salah satu operand ke
 *       `.toLong()` terlebih dahulu.
 * ============================================================================
 */
