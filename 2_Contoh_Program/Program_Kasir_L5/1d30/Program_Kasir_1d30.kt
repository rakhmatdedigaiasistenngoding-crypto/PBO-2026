/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d30 (Sesi Kasir Berulang via 'do-while' & Rekapitulasi Shift) - Edisi Kotlin
 * Bahasa       : Kotlin 2.1.0 (JVM Runtime)
 * Target UI    : Jetpack Compose (Aplikasi Android & Multiplatform POS Modern)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1D30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari transaksi
 * tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
 * 1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
 *    'do { ... } while (lanjutSesi == 1L)' agar kasir minimal melayani 1
 *    pelanggan sebelum ditanya apakah ingin lanjut ke pelanggan berikutnya.
 * 2. Melakukan State Reset di awal setiap putaran 'do' sehingga keranjang,
 *    subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
 * 3. Menyediakan akumulator harian (totalPelanggan & totalPendapatanKasir)
 *    di luar loop 'do-while' untuk mencetak Laporan Rekapitulasi Tutup Shift.
 * 4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
 *    tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - Kotlin Coding Conventions):
 * - Nama File Program            : PascalCase / TitleCase dengan pemisah sesuai aturan
 *                                  proyek (Program_Kasir_1d30.kt).
 * - Fungsi top-level & variabel  : camelCase (mis. totalPelanggan, formatRupiah).
 * - Konstanta kompilasi (const)  : UPPER_SNAKE_CASE (mis. JUMLAH_MASTER, MAX_KERANJANG).
 * - Catatan kompromi Aturan 12   : Konstanta identitas wajib (namaPengembang,
 *                                  namaMahasiswa, npmMahasiswa, kelasMahasiswa,
 *                                  versiProgram) memakai gaya camelCase sesuai kontrak
 *                                  template Aturan 12 agar seragam dengan soal.
 *
 * JEMBATAN PEMAHAMAN KOTLIN VS C++ (ATURAN 13):
 * - Seperti C++, Kotlin mengizinkan fungsi bebas tingkat atas (top-level 'fun main()')
 *   tanpa wajib membungkus kode dalam sebuah 'class' seperti di Java/C#.
 *   Di Versi 1d30 ini kita tetap 100% prosedural (belum memakai OOP class/object).
 * - 'print()' / 'println()' di Kotlin adalah padanan langsung dari 'cout <<' / 'endl' C++.
 * - 'Scanner(System.`in`)' (atau readln) berfungsi sebagai padanan 'cin >>' di C++
 *   (catatan: 'in' adalah keyword Kotlin sehingga perlu backtick `in` saat memanggil System.`in`).
 * - Tipe nullable 'Long?' di Kotlin menggantikan pola pass-by-reference 'bool + long long&' C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
 *   (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang MAX_KERANJANG = 10.
 * - Atribut stok gudang dan ukuran/satuan kemasan sengaja dihilangkan agar
 *   dilengkapi mahasiswa menjadi 10 barang pilihan dengan variabel berakhiran NPM.
 * ============================================================================
 */

import java.util.Locale               // Mengatur Locale.US agar input angka titik tidak disalahartikan sebagai ribuan
import java.util.Scanner              // Pustaka pembaca aliran input terminal (padanan 'cin' di C++)
import kotlin.system.exitProcess      // Fungsi penghenti proses JVM dengan status kode error (padanan exit() di C++)

// ============================================================================
// KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
// ============================================================================
const val JUMLAH_MASTER = 4
const val MAX_KERANJANG = 10

// Variabel template identitas wajib Aturan 12 (kompromi camelCase sesuai kontrak)
const val namaPengembang = "Rakhmat Dedi G"
const val namaMahasiswa  = "Budi Santoso"
const val npmMahasiswa   = "22081010099"
const val kelasMahasiswa = "IF-26-PBO"
const val versiProgram   = "Versi 1d30"

// ============================================================================
// SUBPROGRAM PROSEDURAL PEMBANTU (TOP-LEVEL FUNCTIONS, NON-OOP)
// ============================================================================

/**
 * Memformat angka nominal bulat menjadi teks pemisah ribuan bertitik (mis. 97.850).
 * Menggunakan StringBuilder agar penyusunan karakter dari belakang tetap hemat memori.
 */
fun formatRupiah(nominal: Long): String {
    val negatif = nominal < 0L
    val nilai = if (negatif) -nominal else nominal
    val mentah = nilai.toString()
    val hasil = StringBuilder() // Penampung digit terbalik sebelum dibalik ulang dengan reverse()
    var hitungDigit = 0

    for (i in mentah.length - 1 downTo 0) { // 'downTo' adalah loop mundur bawaan Kotlin
        if (hitungDigit > 0 && hitungDigit % 3 == 0) {
            hasil.append('.')
        }
        hasil.append(mentah[i])
        hitungDigit++
    }

    val terformat = hasil.reverse().toString()
    return if (negatif) "-$terformat" else terformat
}

/**
 * Membaca bilangan bulat dari Scanner secara defensif terhadap input non-angka & EOF.
 * Mengembalikan null (tipe Long?) jika aliran input mencapai End-Of-File (EOF).
 */
fun bacaAngkaAman(scanner: Scanner, prompt: String): Long? {
    while (true) {
        print(prompt) // Padanan 'cout << prompt' di C++ (tanpa ganti baris)
        if (!scanner.hasNext()) {
            return null // EOF terdeteksi; keluar aman tanpa crash
        }
        if (scanner.hasNextLong()) {
            return scanner.nextLong()
        }
        // Bersihkan token salah dan sisa baris (setara cin.clear() + cin.ignore() di C++)
        scanner.next()
        if (scanner.hasNextLine()) {
            scanner.nextLine()
        }
        println("[Peringatan]: Input harus berupa angka bulat yang valid!")
    }
}

/**
 * Meminta konfirmasi biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
 * Mengembalikan null apabila aliran input mencapai EOF.
 */
fun konfirmasiBinerAman(scanner: Scanner, prompt: String, pesanSalah: String): Long? {
    var hasil = bacaAngkaAman(scanner, prompt) ?: return null // Elvis operator '?:' langsung return jika null
    // Hukum De Morgan: ulangi terus selama nilai bukan 1 DAN bukan 0
    while (hasil != 1L && hasil != 0L) {
        println(pesanSalah)
        hasil = bacaAngkaAman(scanner, prompt) ?: return null
    }
    return hasil
}

/**
 * Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi.
 */
fun tampilkanHeader() {
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30")
    println("Versi Program : $versiProgram")
    println("Pengembang    : $namaPengembang")
    println("Programmer    : $namaMahasiswa")
    println("NPM           : $npmMahasiswa")
    println("Kelas         : $kelasMahasiswa")
    println("======================================================================")
    println()
}

/**
 * Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'.
 * Memakai 'padEnd(N)' sebagai padanan langsung dari 'left << setw(N)' di C++.
 */
fun tampilkanEtalase(katalog: Array<Array<String>>, harga: IntArray, jumlahItem: Int) {
    println("DAFTAR PRODUK PILIHAN DI ETALASE:")
    println("----------------------------------------------------------------------")
    println(
        "No".padEnd(4) +
            "Kode".padEnd(8) +
            "Nama Produk".padEnd(24) +
            "Kategori".padEnd(20) +
            "Harga Satuan"
    )
    println("----------------------------------------------------------------------")

    for (i in 0 until jumlahItem) { // 'until' mengecualikan batas akhir (0..jumlahItem-1)
        println(
            (i + 1).toString().padEnd(4) +
                katalog[i][0].padEnd(8) +
                katalog[i][1].padEnd(24) +
                katalog[i][2].padEnd(20) +
                "Rp ${formatRupiah(harga[i].toLong())}"
        )
    }
    println("----------------------------------------------------------------------")
    println("[Info]: $jumlahItem Produk berhasil dimuat ke etalase.")
    println()
}

/**
 * Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian.
 */
fun cetakStruk(
    katalog: Array<Array<String>>,
    harga: IntArray,
    keranjangPilihan: IntArray,
    keranjangQty: IntArray,
    subtotalItem: LongArray,
    jumlahItemTerpilih: Int,
    totalKotor: Long,
    diskon: Long,
    totalAkhir: Long,
    uangBayar: Long,
    uangKembalian: Long,
    nomorPelanggan: Int
) {
    println("======================================================================")
    println("                     STRUK PEMBELIAN KONSUMEN")
    println("                       WARUNG MAKMUR JAYA")
    println("                    Kasir : $namaPengembang")
    println("======================================================================")
    println(
        "No".padEnd(4) +
            "Nama Produk".padEnd(24) +
            "Harga Satuan".padEnd(16) +
            "Qty".padEnd(6) +
            "Subtotal"
    )
    println("----------------------------------------------------------------------")

    for (j in 0 until jumlahItemTerpilih) {
        val idx = keranjangPilihan[j]
        println(
            (j + 1).toString().padEnd(4) +
                katalog[idx][1].padEnd(24) +
                "Rp ${formatRupiah(harga[idx].toLong()).padEnd(13)}" +
                keranjangQty[j].toString().padEnd(6) +
                "Rp ${formatRupiah(subtotalItem[j])}"
        )
    }

    println("----------------------------------------------------------------------")
    println("${"Total Belanja Kotor".padEnd(28)}: Rp ${formatRupiah(totalKotor)}")
    val labelDiskon = if (diskon > 0L) "Diskon Belanja (5%)" else "Diskon Belanja (0%)"
    println("${labelDiskon.padEnd(28)}: Rp ${formatRupiah(diskon)}")
    println("${"Total Tagihan Akhir".padEnd(28)}: Rp ${formatRupiah(totalAkhir)}")
    println("----------------------------------------------------------------------")
    println("${"Uang Tunai Diserahkan".padEnd(28)}: Rp ${formatRupiah(uangBayar)}")
    println("${"Uang Kembalian".padEnd(28)}: Rp ${formatRupiah(uangKembalian)}")
    println("======================================================================")
    println("[Info]: Transaksi Pelanggan ke-$nomorPelanggan berhasil diselesaikan.")
    println()
}

/**
 * Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12.
 */
fun tampilkanRekapDanFooter(totalPelanggan: Int, totalPendapatanKasir: Long) {
    println("======================================================================")
    println("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR")
    println("                         WARUNG MAKMUR JAYA")
    println("                    Penanggung Jawab : $namaPengembang")
    println("======================================================================")
    println("${"Jumlah Pelanggan Dilayani".padEnd(28)}: $totalPelanggan Transaksi")
    println("${"Total Omset / Pendapatan".padEnd(28)}: Rp ${formatRupiah(totalPendapatanKasir)}")
    println("${"Status Operasional Kasir".padEnd(28)}: SHIFT SELESAI (KASIR RESMI DITUTUP)")
    println("======================================================================")
    println()

    println("======================================================================")
    println("PROGRAM KASIR SELESAI DITUTUP")
    println("Rekapitulasi penjualan harian telah tersimpan dan diverifikasi.")
    println("Versi Program   : $versiProgram")
    println("Pengembang      : $namaPengembang")
    println("Dikerjakan oleh : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa")
    println("======================================================================")
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// ============================================================================
fun main() {
    val scanner = Scanner(System.`in`).apply { useLocale(Locale.US) } // Backtick `in` karena 'in' adalah keyword Kotlin

    try {
        // 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
        val katalogBarang = arrayOf(
            arrayOf("BRG11", "Sabun Mandi Antiseptik", "Perlengkapan Rumah"),
            arrayOf("BRG16", "Saus Sambal Pedas", "Bumbu Dapur"),
            arrayOf("BRG13", "Pasta Gigi Herbal", "Perlengkapan Rumah"),
            arrayOf("BRG10", "Biskuit Kelapa Gurih", "Makanan")
        )
        val hargaBarang = intArrayOf(5000, 8500, 14500, 9000)

        // 2. Akumulator Harian di luar loop 'do-while' agar nilainya bertahan antar-sesi
        var totalPelanggan = 0
        var totalPendapatanKasir = 0L
        var lanjutSesi = 0L
        var eofTerdeteksi = false

        tampilkanHeader()

        // 3. Siklus Sesi Multi-Pelanggan berbasis Post-Condition Loop ('do-while')
        do {
            // State Reset: bersihkan variabel & array transaksi setiap awal sesi pelanggan baru
            val keranjangPilihan = IntArray(MAX_KERANJANG)
            val keranjangQty = IntArray(MAX_KERANJANG)
            val subtotalItem = LongArray(MAX_KERANJANG)
            var jumlahItemTerpilih = 0
            var lanjutBelanja = 1L
            var totalBelanjaKotor = 0L
            var diskonBelanja = 0L
            var totalTagihanAkhir = 0L
            var uangBayar = 0L
            var uangKembalian = 0L

            println("======================================================================")
            println("SESI TRANSAKSI KASIR - PELANGGAN KE-${totalPelanggan + 1}")
            println("======================================================================")

            tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_MASTER)

            // Input keranjang dinamis dengan pengaman menu 1/0 & batas kapasitas array
            println("--- INPUT TRANSAKSI PEMBELIAN ---")
            while (lanjutBelanja == 1L && jumlahItemTerpilih < MAX_KERANJANG) {
                val pilihanMenu = bacaAngkaAman(scanner, "Pilih Nomor Barang (1-4) : ")
                if (pilihanMenu == null) {
                    eofTerdeteksi = true
                    break
                }

                if (pilihanMenu < 1L || pilihanMenu > JUMLAH_MASTER) {
                    println("[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai $JUMLAH_MASTER.\n")
                    continue
                }

                val idx = pilihanMenu.toInt() - 1
                var qtyInput = 0L
                while (qtyInput <= 0L) {
                    val bacaQty = bacaAngkaAman(scanner, "Jumlah Beli ${katalogBarang[idx][1]} : ")
                    if (bacaQty == null) {
                        eofTerdeteksi = true
                        break
                    }
                    qtyInput = bacaQty
                    if (qtyInput <= 0L) {
                        println("[Peringatan]: Kuantitas harus minimal 1!")
                    }
                }
                if (eofTerdeteksi) {
                    break
                }

                keranjangPilihan[jumlahItemTerpilih] = idx
                keranjangQty[jumlahItemTerpilih] = qtyInput.toInt()
                jumlahItemTerpilih++

                if (jumlahItemTerpilih < MAX_KERANJANG) {
                    val konfirmasi = konfirmasiBinerAman(
                        scanner,
                        "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ",
                        "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai."
                    )
                    if (konfirmasi == null) {
                        eofTerdeteksi = true
                        break
                    }
                    lanjutBelanja = konfirmasi
                    println()
                } else {
                    println("[Info]: Kapasitas maksimum keranjang ($MAX_KERANJANG item) tercapai.\n")
                    lanjutBelanja = 0L
                }
            }

            if (eofTerdeteksi || jumlahItemTerpilih == 0) {
                break
            }

            // Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
            for (j in 0 until jumlahItemTerpilih) {
                val idx = keranjangPilihan[j]
                subtotalItem[j] = hargaBarang[idx].toLong() * keranjangQty[j]
                totalBelanjaKotor += subtotalItem[j]
            }
            if (totalBelanjaKotor >= 100000L) {
                diskonBelanja = totalBelanjaKotor * 5L / 100L
            }
            totalTagihanAkhir = totalBelanjaKotor - diskonBelanja

            // Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
            println("======================================================================")
            println("${"Total Tagihan Kotor".padEnd(22)}: Rp ${formatRupiah(totalBelanjaKotor)}")
            val labelPotongan = if (diskonBelanja > 0L) "Potongan Diskon (5%)" else "Potongan Diskon (0%)"
            println("${labelPotongan.padEnd(22)}: Rp ${formatRupiah(diskonBelanja)}")
            println("${"Total Tagihan Akhir".padEnd(22)}: Rp ${formatRupiah(totalTagihanAkhir)}")
            println("======================================================================")

            val bacaBayar = bacaAngkaAman(scanner, "Masukkan Uang Tunai   : Rp ") ?: break
            uangBayar = bacaBayar

            while (uangBayar < totalTagihanAkhir) {
                val uangKurang = totalTagihanAkhir - uangBayar
                println(
                    "[Peringatan]: Uang pembayaran kurang Rp ${formatRupiah(uangKurang)}! " +
                        "Total tagihan: Rp ${formatRupiah(totalTagihanAkhir)}"
                )
                val bacaUlang = bacaAngkaAman(scanner, "Silakan masukkan nominal uang yang mencukupi: Rp ")
                if (bacaUlang == null) {
                    eofTerdeteksi = true
                    break
                }
                uangBayar = bacaUlang
            }
            if (eofTerdeteksi) {
                break
            }

            uangKembalian = uangBayar - totalTagihanAkhir
            println()

            // Cetak struk & akumulasikan ke laporan harian
            totalPelanggan++
            totalPendapatanKasir += totalTagihanAkhir
            cetakStruk(
                katalogBarang, hargaBarang, keranjangPilihan, keranjangQty, subtotalItem,
                jumlahItemTerpilih, totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
                uangBayar, uangKembalian, totalPelanggan
            )

            // Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
            println("----------------------------------------------------------------------")
            val bacaLanjut = konfirmasiBinerAman(
                scanner,
                "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
                "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!"
            ) ?: break
            lanjutSesi = bacaLanjut
            println()
        } while (lanjutSesi == 1L) // Kotlin mendukung 'do-while' native seperti C++ (tanpa wajib ';' di akhir baris)

        tampilkanRekapDanFooter(totalPelanggan, totalPendapatanKasir)
    } catch (ex: Exception) {
        System.err.println("[Error Fatal]: Terjadi kesalahan sistem: ${ex.message}")
        exitProcess(1) // Kembalikan exit code 1 apabila terjadi kegagalan fatal
    } finally {
        scanner.close()
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
 *      -> [Cetak Header Identitas Aturan 12]
 *      -> DO {
 *           [State Reset Array Keranjang & Variabel Sesi]
 *           -> [Tampilkan Etalase via 'for (i in 0 until jumlahItem)']
 *           -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
 *           -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
 *           -> [Validasi Pembayaran Kurang via 'while']
 *           -> [Cetak Struk & Akumulasi totalPelanggan / totalPendapatanKasir]
 *           -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
 *         } WHILE (lanjutSesi == 1L)
 *      -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
 *      -> [SELESAI]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (KOTLIN VS C++ - ATURAN 13 & 21):
 *    - Null-Safety & Tipe 'Long?' + Elvis Operator ('?:'):
 *      Jika C++ membutuhkan dua saluran balik ('bool' return + parameter referensi
 *      'long long&'), Kotlin cukup mengembalikan 'Long?' (nullable). Jika hasil
 *      berupa null (EOF), ekspresi '?: return null' atau '?: break' langsung
 *      menangani kasus gagal secara ringkas dan aman dari NullPointerException.
 *    - Pemanggilan System.`in` & kotlin.system.exitProcess(1):
 *      Kata kunci 'in' dipakai Kotlin untuk loop ('for (i in 0..3)'), sehingga saat
 *      mengakses aliran standar Java 'System.in', kita membungkusnya dengan
 *      backtick (`in`). Sementara 'exitProcess(1)' menghentikan JVM dengan kode
 *      keluar 1 apabila terjadi galat fatal tak terpulihkan.
 *    - String Template ("$variabel") & padEnd(N):
 *      Kotlin menyisipkan nilai variabel langsung di dalam kutip ganda menggunakan
 *      '$' dan meratakan kolom tabel via '.padEnd(N)' tanpa mengubah state stream.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menulis 'System.in' tanpa backtick (`in`), yang memicu syntax error karena
 *      'in' adalah kata kunci tercadang (reserved keyword) di Kotlin.
 *    - Memakai 'val' (immutable) untuk variabel akumulator seperti 'totalPelanggan'
 *      atau 'lanjutSesi' yang nilainya berubah; variabel yang berubah wajib 'var'.
 *    - Lupa melakukan State Reset array/variabel sesi di awal blok 'do', sehingga
 *      data keranjang pelanggan sebelumnya ikut terbawa ke sesi berikutnya.
 *    - Memakai operator '||' pada Menu Guarding ('hasil != 1L || hasil != 0L') yang
 *      selalu bernilai true; selalu gunakan '&&' sesuai hukum De Morgan.
 * ============================================================================
 */
