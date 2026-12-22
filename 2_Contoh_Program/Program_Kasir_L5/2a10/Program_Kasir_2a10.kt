/*
 * ============================================================================
 * NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni Unit & Timestamp)
 * BAHASA        : Kotlin (kotlinc-jvm 2.1.0)
 * PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
 * ============================================================================
 * DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
 * 1. Modularisasi Awal (Prosedur Murni / Unit Tanpa Nilai Kembali):
 *    Pada versi 1d30 seluruh kode masih menumpuk di dalam main(). Mulai
 *    versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
 *    prosedur mandiri: cetakGarisPemisah(), tampilkanHeaderProgram(), dan
 *    tampilkanFooterProgram(). Logika transaksi inti masih berada di main()
 *    karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
 * 2. Jejak Waktu Transaksi (Timestamp ISO-8601):
 *    Memperkenalkan variabel String waktuTransaksi ("YYYY-MM-DD HH:mm:ss")
 *    pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
 * 3. Pondasi Seri 1d yang Dipertahankan:
 *    - Array paralel statis 4 item contoh dosen (kodeBarang, namaBarang,
 *      kategoriBarang, hargaBarang).
 *    - Keranjang belanja multi-sesi pelanggan (do-while) & rekap omset harian.
 *    - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
 * 4. Metode Missing Code (Aturan 9):
 *    Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
 *    menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
 *    mahasiswa pada tugas mandiri.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Kotlin Coding Conventions (JetBrains):
 *   * Nama file bebas (tidak wajib sama dengan nama class), fungsi/prosedur,
 *     dan variabel lokal memakai camelCase (misal: kodeBarang,
 *     tampilkanHeaderProgram, totalKotor).
 *   * Konstanta compile-time (`const val`) memakai UPPER_SNAKE_CASE (misal:
 *     NAMA_TOKO, MAX_KERANJANG, BATAS_DISKON).
 *   * Jika kelak memakai Class/Object (mulai Versi 3a), namanya wajib PascalCase.
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima konstanta template identitas (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap ditulis dalam camelCase
 *   walaupun memakai `const val`. Ini adalah kompromi disengaja demi
 *   keseragaman template watermark Aturan 12 lintas 9 bahasa.
 *
 * KOMPARASI PARADIGMA & SINTAKS DENGAN C++ (ATURAN 13):
 * - Sama seperti C++, Kotlin mendukung top-level function (`fun main()`) dan
 *   prosedur bebas di luar class! Berbeda dengan Java yang memaksa pembungkus
 *   `class`, di Kotlin prosedur `cetakGarisPemisah()` dapat ditulis langsung di
 *   level file seperti fungsi `void` di C++ (di Kotlin tipe kembalian kosong
 *   disebut `Unit` dan boleh tidak ditulis).
 * - `println()` dan `String.format()` di Kotlin adalah padanan dari
 *   `std::cout` + `<iomanip>` di C++, sedangkan `Scanner(System.`in`)`
 *   berfungsi sebagai padanan `std::cin`.
 * ============================================================================
 */

import java.util.Scanner           // Pustaka input terminal (padanan std::cin di C++)
import kotlin.system.exitProcess   // Penghenti proses dengan kode exit (padanan return 1 di C++)

// ============================================================================
// KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
// `const val` di Kotlin adalah padanan `const` global C++ (nilai disematkan
// saat kompilasi / compile-time constant dan tidak bisa diubah saat runtime).
// ============================================================================
const val namaPengembang: String = "Rakhmat Dedi G"
const val namaMahasiswa: String  = "Budi Santoso"
const val npmMahasiswa: String   = "22081010099"
const val kelasMahasiswa: String = "IF-26-PBO"
const val versiProgram: String   = "Versi 2a10"

const val NAMA_TOKO: String      = "WARUNG MAKMUR JAYA"
const val JUMLAH_BARANG: Int     = 4        // Tepat 4 item contoh baseline dosen
const val MAX_KERANJANG: Int     = 20       // Kapasitas maksimal baris keranjang per sesi
const val BATAS_DISKON: Long     = 100000L  // Tipe Long = padanan `long long` C++
const val PERSEN_DISKON: Double  = 0.10
const val LEBAR_GARIS: Int       = 65       // Panjang standar garis pembatas terminal

// ============================================================================
// DEKLARASI PROSEDUR MURNI (Unit / void) BASELINE DOSEN
// Analogi Gen-Z: Prosedur `fun` tanpa nilai balik (Unit) itu seperti tombol
// "preset" atau "shortcut". Cukup tulis template tampilannya sekali, lalu
// panggil namanya kapan saja tanpa copy-paste `println()` berulang-ulang!
// ============================================================================

// Prosedur utilitas untuk mencetak garis pemisah horizontal sepanjang 65 karakter
fun cetakGarisPemisah() {
    // String.repeat() di Kotlin jauh lebih praktis dibanding std::setfill('-') + setw di C++.
    println("-".repeat(LEBAR_GARIS))
}

// Prosedur visual untuk menampilkan banner pembuka & watermark identitas (Header)
fun tampilkanHeaderProgram() {
    val garisTebal = "=".repeat(LEBAR_GARIS)
    println(garisTebal)
    println("            SISTEM KASIR $NAMA_TOKO ($versiProgram)")
    println("   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi")
    println(garisTebal)
    println("Pengembang : $namaPengembang")
    println("Mahasiswa  : $namaMahasiswa (NPM: $npmMahasiswa) - Kelas: $kelasMahasiswa")
    cetakGarisPemisah()
}

// Prosedur visual untuk menampilkan penutup, aturan garansi, & watermark akhir (Footer)
fun tampilkanFooterProgram() {
    val garisTebal = "=".repeat(LEBAR_GARIS)
    println()
    println(garisTebal)
    println("        TERIMA KASIH TELAH BERBELANJA DI $NAMA_TOKO")
    println("      Struk ini merupakan bukti sah transaksi belanja Anda.")
    println("       Barang rusak dapat ditukar maksimal 1x24 jam sejak")
    println("             waktu transaksi yang tertera pada struk.")
    println(garisTebal)
    println("$versiProgram | Pengembang: $namaPengembang")
    println("Dicetak oleh: $namaMahasiswa (NPM: $npmMahasiswa) | Kelas: $kelasMahasiswa")
    println(garisTebal)
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// Di C++ ditulis `int main()`, sedangkan di Kotlin ditulis `fun main()`.
// ============================================================================
fun main() {
    // Backtick pada `in` wajib dipakai karena `in` adalah kata kunci (keyword) di Kotlin
    val scanner = Scanner(System.`in`)

    // 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
    tampilkanHeaderProgram()

    // 2. Data master inventaris warung memakai 4 array paralel (urutan acak ganjil-genap)
    //    `arrayOf` & `longArrayOf` (padanan array statis C++) berisi data tepat 4 item.
    val kodeBarang = arrayOf(
        "BRG05", "BRG14", "BRG03", "BRG20"
    )
    val namaBarang = arrayOf(
        "Tepung Terigu Segitiga",
        "Deterjen Bubuk Bersih",
        "Minyak Goreng Sawit 1L",
        "Air Mineral Galon 19L"
    )
    val kategoriBarang = arrayOf(
        "Sembako",
        "Perlengkapan Rumah",
        "Sembako",
        "Minuman"
    )
    val hargaBarang = longArrayOf(
        13000L, 19500L, 35000L, 20000L
    )

    // Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
    val waktuTransaksi = "2026-11-09 10:30:00"

    // Akumulator rekapitulasi harian lintas sesi pelanggan (`var` = variabel dapat berubah)
    var nomorSesi = 0
    var totalPelanggan = 0
    var totalOmsetHarian = 0L
    var lanjutSesi = 1

    // 3. Perulangan Multi-Sesi POS (do-while): minimal melayani 1 pelanggan
    do {
        nomorSesi++

        // Buffer keranjang lokal per sesi: selalu di-reset baru (bernilai 0) tiap sesi
        val keranjangPilihan = IntArray(MAX_KERANJANG)
        val keranjangQty = IntArray(MAX_KERANJANG)
        val subtotalItem = LongArray(MAX_KERANJANG)
        var jumlahItem = 0

        // Tampilkan etalase produk warung memakai perulangan for (rentang `0 until JUMLAH_BARANG`)
        println()
        println("=== ETALASE PRODUK $NAMA_TOKO (SESI #$nomorSesi) ===")
        cetakGarisPemisah()
        // String.format("%-5s", ...) adalah padanan std::left << std::setw(5) di C++
        println(String.format("%-5s%-8s%-25s%-20s%7s",
            "No.", "Kode", "Nama Produk", "Kategori", "Harga"))
        cetakGarisPemisah()

        for (i in 0 until JUMLAH_BARANG) {
            println(String.format("%-5s%-8s%-25s%-20sRp %6d",
                "${i + 1}.",
                kodeBarang[i],
                namaBarang[i],
                kategoriBarang[i],
                hargaBarang[i]))
        }
        cetakGarisPemisah()

        // 4. Perulangan entri barang ke keranjang belanja (while)
        var lanjutBelanja = 1
        println()
        println("--- Input Belanjaan Kasir (Sesi #$nomorSesi) ---")

        while (lanjutBelanja == 1 && jumlahItem < MAX_KERANJANG) {
            print("Pilih Nomor Barang (1-$JUMLAH_BARANG) : ")
            if (!scanner.hasNext()) {
                // Aliran input habis (EOF): keluar dengan kode error 1 (padanan `return 1;` C++)
                exitProcess(1)
            }
            if (!scanner.hasNextInt()) {
                // Konsumsi token salah & sisa baris (padanan cin.clear() + cin.ignore() C++)
                scanner.next()
                if (scanner.hasNextLine()) {
                    scanner.nextLine()
                }
                println("[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!")
                continue
            }
            val nomorPilihan = scanner.nextInt()

            // Validasi rentang nomor menu agar indeks array tidak keluar batas (IndexOutOfBounds)
            if (nomorPilihan < 1 || nomorPilihan > JUMLAH_BARANG) {
                println("[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai $JUMLAH_BARANG.")
                continue
            }

            val indeksProduk = nomorPilihan - 1
            var qtyInput = 0
            print("Masukkan Kuantitas        : ")
            while (true) {
                if (!scanner.hasNext()) {
                    exitProcess(1)
                }
                if (!scanner.hasNextInt()) {
                    scanner.next()
                    if (scanner.hasNextLine()) {
                        scanner.nextLine()
                    }
                    println("[Peringatan]: Kuantitas pembelian minimal 1 unit!")
                    print("Masukkan Kuantitas        : ")
                    continue
                }
                qtyInput = scanner.nextInt()
                if (qtyInput <= 0) {
                    println("[Peringatan]: Kuantitas pembelian minimal 1 unit!")
                    print("Masukkan Kuantitas        : ")
                    continue
                }
                break
            }

            // Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
            keranjangPilihan[jumlahItem] = indeksProduk
            keranjangQty[jumlahItem] = qtyInput
            subtotalItem[jumlahItem] = hargaBarang[indeksProduk] * qtyInput
            jumlahItem++

            println("[Berhasil]: ${qtyInput}x ${namaBarang[indeksProduk]} masuk ke keranjang!")

            // Cek apakah kapasitas buffer keranjang masih tersedia
            if (jumlahItem < MAX_KERANJANG) {
                println()
                print("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ")
                while (true) {
                    if (!scanner.hasNext()) {
                        exitProcess(1)
                    }
                    if (!scanner.hasNextInt()) {
                        scanner.next()
                        if (scanner.hasNextLine()) {
                            scanner.nextLine()
                        }
                        println("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).")
                        print("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ")
                        continue
                    }
                    lanjutBelanja = scanner.nextInt()
                    if (lanjutBelanja != 1 && lanjutBelanja != 0) {
                        println("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).")
                        print("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ")
                        continue
                    }
                    break
                }
            } else {
                println("[Info]: Kapasitas keranjang penuh ($MAX_KERANJANG item).")
                lanjutBelanja = 0
            }
        }

        // 5. Akumulasi total kotor & evaluasi diskon belanja
        var totalKotor = 0L
        for (i in 0 until jumlahItem) {
            totalKotor += subtotalItem[i]
        }

        var diskon = 0L
        if (totalKotor >= BATAS_DISKON) {
            diskon = (totalKotor * PERSEN_DISKON).toLong()
        }
        val totalAkhir = totalKotor - diskon

        println()
        println("Total Tagihan Akhir : Rp $totalAkhir")

        // 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
        var uangBayar = 0L
        print("Masukkan Uang Pembayaran (Rp) : ")
        while (true) {
            if (!scanner.hasNext()) {
                exitProcess(1)
            }
            if (!scanner.hasNextLong()) {
                scanner.next()
                if (scanner.hasNextLine()) {
                    scanner.nextLine()
                }
                println("[Peringatan]: Nominal uang tidak valid! Masukkan angka.")
                print("Masukkan Uang Pembayaran (Rp) : ")
                continue
            }
            uangBayar = scanner.nextLong()
            if (uangBayar < totalAkhir) {
                println("[Peringatan]: Uang pembayaran kurang Rp ${totalAkhir - uangBayar}! Silakan masukkan nominal yang cukup.")
                print("Masukkan Uang Pembayaran (Rp) : ")
                continue
            }
            break
        }

        val kembalian = uangBayar - totalAkhir

        // Perbarui rekapitulasi harian setelah transaksi sah lunas
        totalPelanggan++
        totalOmsetHarian += totalAkhir

        // 7. Cetak Struk Pembelian Konsumen (lengkap dengan waktuTransaksi)
        val garisTebal = "=".repeat(LEBAR_GARIS)
        println()
        println(garisTebal)
        println("                     STRUK PEMBELIAN KONSUMEN")
        println("                       $NAMA_TOKO")
        println(garisTebal)
        println("No. Sesi        : #$nomorSesi")
        println("Waktu Transaksi : $waktuTransaksi")
        println("Kasir Bertugas  : $namaMahasiswa (NPM: $npmMahasiswa)")
        cetakGarisPemisah()

        for (i in 0 until jumlahItem) {
            val idx = keranjangPilihan[i]
            println(String.format("%-3s%-24s%3d x Rp %6d = Rp %7d",
                "${i + 1}.",
                namaBarang[idx],
                keranjangQty[i],
                hargaBarang[idx],
                subtotalItem[i]))
        }
        cetakGarisPemisah()

        println(String.format("%-50s: Rp %8d", "Total Belanja Kotor", totalKotor))
        println(String.format("%-50s: Rp %8d", "Diskon Belanja (10% jika >= Rp 100000)", diskon))
        cetakGarisPemisah()
        println(String.format("%-50s: Rp %8d", "Total Tagihan Akhir", totalAkhir))
        println(String.format("%-50s: Rp %8d", "Uang Pembayaran", uangBayar))
        println(String.format("%-50s: Rp %8d", "Uang Kembalian", kembalian))
        println(garisTebal)

        // 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
        println()
        print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ")
        while (true) {
            if (!scanner.hasNext()) {
                exitProcess(1)
            }
            if (!scanner.hasNextInt()) {
                scanner.next()
                if (scanner.hasNextLine()) {
                    scanner.nextLine()
                }
                println("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).")
                print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ")
                continue
            }
            lanjutSesi = scanner.nextInt()
            if (lanjutSesi != 1 && lanjutSesi != 0) {
                println("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).")
                print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ")
                continue
            }
            break
        }

    } while (lanjutSesi == 1)

    // 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
    println()
    cetakGarisPemisah()
    println("              REKAPITULASI PENJUALAN HARIAN KASIR")
    cetakGarisPemisah()
    println(String.format("%-45s: %d transaksi", "Total Pelanggan Dilayani", totalPelanggan))
    println(String.format("%-45s: Rp %d", "Total Omset Penjualan Harian", totalOmsetHarian))
    cetakGarisPemisah()

    // 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
    tampilkanFooterProgram()

    scanner.close()
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai: fun main()]
 *       |
 *       v
 *    Panggil tampilkanHeaderProgram() -> Cetak banner + identitas Aturan 12
 *       |
 *       v
 *    Inisialisasi 4 array paralel (kodeBarang, namaBarang, kategoriBarang,
 *    hargaBarang) + waktuTransaksi + accumulator harian (totalPelanggan, omset)
 *       |
 *       v
 *    +-> [Loop Sesi Pelanggan: do-while (lanjutSesi == 1)]
 *    |      |-> Buat ulang IntArray/LongArray keranjang sesi (otomatis 0)
 *    |      |-> Cetak tabel etalase 4 item via loop 'for (i in 0 until ...)'
 *    |      |-> [Loop Keranjang: while (lanjutBelanja == 1)]
 *    |      |      |-> Input & validasi nomor barang (1..4) via Scanner
 *    |      |      |-> Input & validasi kuantitas (minimal 1)
 *    |      |      |-> Hitung subtotalItem & konfirmasi tambah barang (1/0)
 *    |      |-> Akumulasi totalKotor -> Evaluasi diskon 10% (>= 100000)
 *    |      |-> [Loop Pembayaran: while (uangBayar < totalAkhir)]
 *    |      |-> Hitung kembalian & tambah totalPelanggan + totalOmsetHarian
 *    |      |-> Cetak Struk Belanja lengkap dengan waktuTransaksi
 *    |      |-> Konfirmasi lanjut sesi berikutnya (1/0)
 *    +------+
 *       | (lanjutSesi == 0)
 *       v
 *    Cetak Rekapitulasi Penjualan Harian Kasir
 *       |
 *       v
 *    Panggil tampilkanFooterProgram() -> Cetak garansi 1x24 jam + identitas
 *       |
 *       v
 *    [Selesai: scanner.close()]
 *
 * 2. PENDALAMAN PUSTAKA & KOMPARASI DENGAN C++:
 *    - Top-Level Function & `Unit` vs `void` (C++):
 *      Seperti C++, Kotlin tidak memaksa pembungkus `class` pada pemrograman
 *      prosedural. Di balik layar, compiler `kotlinc` mengemas fungsi top-level
 *      tersebut ke dalam class sintetis JVM (`Program_Kasir_2a10Kt`), sehingga
 *      tetap bersih bagi pemula tanpa mengekspos sintaks OOP sebelum waktunya.
 *    - `val` vs `var` (Immutability First):
 *      `val` mirip `const` lokal (read-only), sedangkan `var` untuk variabel
 *      yang nilainya berubah (seperti `nomorSesi` atau `totalOmsetHarian`).
 *      Untuk konstanta tingkat file dipakai `const val`.
 *    - String Template (`$namaVariabel` / `${ekspresi}`):
 *      Menyisipkan variabel langsung di dalam string tanpa operator `<<`
 *      seperti `std::cout << ...` di C++ maupun `+` berulang di Java.
 *    - `LongArray` / `IntArray` vs `Array<Long>`:
 *      `IntArray` dan `LongArray` memetakan langsung ke array primitif JVM
 *      (`int[]`, `long[]`) tanpa boxing overhead, setara efisiensi memorinya
 *      dengan array C++.
 *    - `kotlin.system.exitProcess(1)` vs `return 1;` di `main()` C++:
 *      Karena `fun main()` di Kotlin mengembalikan `Unit` (`void`), status
 *      exit error (kode 1 saat EOF) dikirim melalui `exitProcess(1)`.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa memakai backtick pada `System.`in``:
 *      Kata `in` merupakan keyword perulangan di Kotlin (`for (i in 0..3)`),
 *      sehingga `System.in` tanpa backtick langsung ditolak compiler.
 *    - Memakai rentang `0..JUMLAH_BARANG` alih-alih `0 until JUMLAH_BARANG`:
 *      Operator `..` bersifat inklusif (0, 1, 2, 3, 4 -> total 5 iterasi!),
 *      yang akan memicu `ArrayIndexOutOfBoundsException` di indeks 4.
 *    - Lupa `.toLong()` saat mengalikan `totalKotor * PERSEN_DISKON`:
 *      Perkalian `Long * Double` menghasilkan `Double`, sehingga harus
 *      dikonversi eksplisit ke `Long` agar sesuai tipe `diskon` (mirip
 *      `static_cast<long long>(...)` di C++).
 * ============================================================================
 */
