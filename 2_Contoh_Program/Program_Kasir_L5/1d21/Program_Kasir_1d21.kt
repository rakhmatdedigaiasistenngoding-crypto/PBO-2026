/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi Kotlin
 * Bahasa       : Kotlin (kotlinc 2.1.0 / JVM)
 * Target UI    : Jetpack Compose (Aplikasi Modern Android / Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d21:
 * Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
 * kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
 * 1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
 *    biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
 * 2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
 *    'while (lanjutBelanja != 1 && lanjutBelanja != 0)' untuk menolak angka
 *    selain 1 dan 0 secara berulang hingga valid.
 * 3. Mempertahankan validasi kuantitas positif ('while (qtyInput <= 0)') dan
 *    validasi pembayaran kurang ('while (uangBayar < totalTagihanAkhir)').
 * 4. Menjaga keamanan aliran input ('Scanner') terhadap input non-numerik dan EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - KOTLIN CODING CONVENTIONS):
 * - Variabel lokal, parameter & fungsi : camelCase (contoh: lanjutBelanja,
 *   nomorPilihan, totalBelanjaKotor, bacaAngka).
 * - Konstanta compile-time / lokal     : UPPER_SNAKE_CASE untuk konstanta angka
 *   konfigurasi (contoh: JUMLAH_MASTER, MAX_KERANJANG, BATAS_DISKON).
 * - Nama Class/Object (mulai Versi 3a) : PascalCase (belum dipakai di versi ini).
 * - Kompromi Template Aturan 12 vs 4.3 : Variabel identitas template
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *   sengaja ditulis dalam camelCase memakai kata kunci 'val' (read-only), agar
 *   konsisten sebagai slot biodata siap-isi lintas 9 bahasa (Aturan 12) dan
 *   mudah dikenali pemula dibanding UPPER_SNAKE_CASE (Aturan 4.3).
 *
 * CATATAN PARADIGMA & KOMPARASI C++ (ATURAN 2 & 13):
 * - Berbeda dengan Java dan C# yang memaksa kode dibungkus 'class', Kotlin
 *   membolehkan fungsi top-level 'fun main()' dan 'fun bacaAngka(...)' langsung
 *   di luar class—persis seperti 'int main()' di C++! Program ini masih 100%
 *   PROSEDURAL (belum memakai Class atau Object OOP!).
 * - Padanan I/O C++ -> Kotlin:
 *   * 'cout << ... << endl' di C++  == 'println(...)' di Kotlin.
 *   * 'cout << ...' tanpa newline   == 'print(...)' di Kotlin.
 *   * 'left << setw(n)' (<iomanip>) == 'String.format("%-ns", ...)' di Kotlin.
 *   * 'cin >> var' di C++           == 'Scanner(System.`in`).nextInt()' di Kotlin.
 *   * 'const' di C++                == 'val' (immutable/read-only) di Kotlin.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
 *   (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
 */

import java.util.Scanner         // Aturan 21: Pustaka pembaca input token dari JVM (padanan 'cin' di C++)
import kotlin.system.exitProcess // Aturan 21: Fungsi standar Kotlin untuk keluar dari proses JVM dengan exit code tertentu

/**
 * Fungsi prosedural pembantu untuk membaca bilangan bulat dari terminal secara aman.
 * Mengembalikan: 1 jika valid, 0 jika input non-numerik, -1 jika EOF tercapai.
 * Catatan C++: Kotlin tidak memiliki pass-by-reference 'int&', jadi kita kirim
 * 'IntArray' ukuran 1 agar nilai angka hasil parsing bisa ditulis ke elemen [0].
 */
fun bacaAngka(inputScanner: Scanner, targetNilai: IntArray): Int {
    if (!inputScanner.hasNext()) {
        return -1 // Stream input habis / EOF (padanan cin.eof() di C++)
    }
    if (inputScanner.hasNextInt()) {
        targetNilai[0] = inputScanner.nextInt()
        return 1
    }
    // Buang token salah & sisa barisnya agar loop validasi tidak macet (padanan cin.clear + cin.ignore)
    inputScanner.next()
    if (inputScanner.hasNextLine()) {
        inputScanner.nextLine()
    }
    return 0
}

fun main() {
    // Aturan 21: 'in' adalah kata kunci Kotlin (untuk loop 'for (x in list)'), sehingga
    // properti Java 'System.in' wajib diapit backtick: System.`in`
    val inputScanner = Scanner(System.`in`)
    val bufferAngka = IntArray(1) // Wadah penampung nilai integer dari bacaAngka

    // ========================================================================
    // 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
    // ========================================================================
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 1d21"

    // ========================================================================
    // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    // ========================================================================
    // Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
    val JUMLAH_MASTER = 4 // 'val' adalah variabel read-only (mirip 'const' di C++)

    // Matriks 2D [Kode SKU, Nama Produk, Kategori] untuk 4 barang master acak
    val katalogBarang = arrayOf(
        arrayOf("BRG06", "Kopi Bubuk Mantap", "Minuman"),       // No. 6 (Genap)
        arrayOf("BRG17", "Kecap Manis Kental", "Bumbu Dapur"),  // No. 17 (Ganjil)
        arrayOf("BRG04", "Telur Ayam Negeri", "Sembako"),       // No. 4 (Genap)
        arrayOf("BRG09", "Mie Instan Kari Ayam", "Makanan")     // No. 9 (Ganjil)
    )

    // Array 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan katalogBarang
    val hargaBarang = intArrayOf(
        11000, // Harga BRG06 - Kopi Bubuk Mantap
        11500, // Harga BRG17 - Kecap Manis Kental
        28000, // Harga BRG04 - Telur Ayam Negeri
        3500   // Harga BRG09 - Mie Instan Kari Ayam
    )

    // ========================================================================
    // 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR ($versiProgram)")
    println("Praktikum Pemrograman Berorientasi Objek 2026/2027")
    println("----------------------------------------------------------------------")
    println("PENGEMBANG      : $namaPengembang")
    println("KELAS           : $kelasMahasiswa")
    println("NPM             : $npmMahasiswa")
    println("NAMA MAHASISWA  : $namaMahasiswa")
    println("======================================================================")
    println()

    // ========================================================================
    // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    // ========================================================================
    println("DAFTAR PRODUK PILIHAN DI ETALASE:")
    println("----------------------------------------------------------------------")
    // Aturan 21: String.format("%-ns", ...) meratakan teks ke kiri (padanan 'left << setw(n)' di C++)
    println(String.format("%-4s%-8s%-24s%-14s%s", "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan"))
    println("----------------------------------------------------------------------")

    for (i in 0 until JUMLAH_MASTER) {
        println(
            String.format(
                "%-4d%-8s%-24s%-14sRp %d",
                i + 1,
                katalogBarang[i][0],
                katalogBarang[i][1],
                katalogBarang[i][2],
                hargaBarang[i]
            )
        )
    }
    println("----------------------------------------------------------------------")
    println("[Info]: $JUMLAH_MASTER Produk berhasil dimuat ke etalase secara otomatis.")
    println()

    // ========================================================================
    // 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
    // ========================================================================
    // Pakai array statis (buffer 10 item untuk template dosen; belum pakai MutableList/class)
    val MAX_KERANJANG = 10
    val keranjangPilihan = IntArray(MAX_KERANJANG)
    val keranjangQty     = IntArray(MAX_KERANJANG)
    val subtotalItem     = IntArray(MAX_KERANJANG)

    var jumlahItemTerpilih = 0 // 'var' berarti nilainya bisa berubah selama transaksi
    var lanjutBelanja = 1      // Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

    println("--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---")
    while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG) {
        print("Pilih Nomor Barang di Etalase (1-$JUMLAH_MASTER) : ")
        val statusPilihan = bacaAngka(inputScanner, bufferAngka)
        if (statusPilihan == -1) {
            println("\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai.")
            inputScanner.close()
            exitProcess(1) // Aturan 21: Keluar dengan exit code 1 saat terjadi EOF fatal
        } else if (statusPilihan == 0) {
            println("[Peringatan]: Pilihan nomor barang harus berupa angka!\n")
        } else {
            val nomorPilihan = bufferAngka[0]
            if (nomorPilihan in 1..JUMLAH_MASTER) {
                val idx = nomorPilihan - 1

                // Validasi kuantitas positif via 'while' loop: tolak 0 atau minus
                var qtyInput = 0
                while (qtyInput <= 0) {
                    print("Jumlah Beli ${katalogBarang[idx][1]} : ")
                    val statusQty = bacaAngka(inputScanner, bufferAngka)
                    if (statusQty == -1) {
                        println("\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas.")
                        inputScanner.close()
                        exitProcess(1)
                    } else if (statusQty == 0) {
                        qtyInput = 0
                        println("[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!")
                    } else {
                        qtyInput = bufferAngka[0]
                        if (qtyInput <= 0) {
                            println("[Peringatan]: Kuantitas harus minimal 1!")
                        }
                    }
                }

                // Simpan pilihan barang & kuantitas yang valid ke keranjang statis
                keranjangPilihan[jumlahItemTerpilih] = idx
                keranjangQty[jumlahItemTerpilih] = qtyInput
                jumlahItemTerpilih++

                // Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
                if (jumlahItemTerpilih < MAX_KERANJANG) {
                    print("Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ")
                    val statusLanjut = bacaAngka(inputScanner, bufferAngka)
                    if (statusLanjut == -1) {
                        println("\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu.")
                        inputScanner.close()
                        exitProcess(1)
                    } else if (statusLanjut == 0) {
                        lanjutBelanja = -1 // Paksa masuk Menu Guarding agar user input ulang
                    } else {
                        lanjutBelanja = bufferAngka[0]
                    }

                    // Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
                    while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                        print("[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ")
                        val statusGuard = bacaAngka(inputScanner, bufferAngka)
                        if (statusGuard == -1) {
                            println("\n[Peringatan]: Input berakhir (EOF) pada validasi menu.")
                            inputScanner.close()
                            exitProcess(1)
                        } else if (statusGuard == 0) {
                            lanjutBelanja = -1
                        } else {
                            lanjutBelanja = bufferAngka[0]
                        }
                    }
                    println()
                } else {
                    println("[Info]: Batas maksimum buffer keranjang ($MAX_KERANJANG item) telah tercapai!")
                    lanjutBelanja = 0
                    println()
                }
            } else {
                println("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n")
            }
        }
    }

    println("[Info]: Pengisian keranjang belanja selesai. Total $jumlahItemTerpilih jenis barang dipilih.")
    println()

    // ========================================================================
    // 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
    // ========================================================================
    val BATAS_DISKON = 100000
    val PERSEN_DISKON = 5

    var totalBelanjaKotor = 0
    for (j in 0 until jumlahItemTerpilih) {
        val idx = keranjangPilihan[j]
        subtotalItem[j] = hargaBarang[idx] * keranjangQty[j]
        totalBelanjaKotor += subtotalItem[j]
    }

    var diskonBelanja = 0
    if (totalBelanjaKotor >= BATAS_DISKON) {
        // Pakai aritmetika integer agar presisi tanpa galat pembulatan float
        diskonBelanja = (totalBelanjaKotor * PERSEN_DISKON) / 100
    }
    val totalTagihanAkhir = totalBelanjaKotor - diskonBelanja

    // ========================================================================
    // 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
    // ========================================================================
    println("======================================================================")
    println("Total Tagihan Kotor   : Rp $totalBelanjaKotor")
    println("Potongan Diskon (5%)  : Rp $diskonBelanja")
    println("Total Tagihan Akhir   : Rp $totalTagihanAkhir")
    println("======================================================================")

    var uangBayar = -1
    print("Masukkan Uang Tunai   : Rp ")
    var statusBayar = bacaAngka(inputScanner, bufferAngka)
    while (statusBayar != 1) {
        if (statusBayar == -1) {
            println("\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran.")
            inputScanner.close()
            exitProcess(1)
        }
        print("[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp ")
        statusBayar = bacaAngka(inputScanner, bufferAngka)
    }
    uangBayar = bufferAngka[0]

    // Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
    while (uangBayar < totalTagihanAkhir) {
        val uangKurang = totalTagihanAkhir - uangBayar
        println("[Peringatan]: Uang pembayaran kurang Rp $uangKurang! Total tagihan: Rp $totalTagihanAkhir")
        print("Silakan masukkan nominal uang yang mencukupi: Rp ")
        val statusLunas = bacaAngka(inputScanner, bufferAngka)
        if (statusLunas == -1) {
            println("\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran.")
            inputScanner.close()
            exitProcess(1)
        } else if (statusLunas == 0) {
            uangBayar = 0 // Reset ke 0 agar loop kurang bayar meminta nominal valid
            println("[Peringatan]: Nominal harus berupa angka bulat!")
        } else {
            uangBayar = bufferAngka[0]
        }
    }

    val uangKembalian = uangBayar - totalTagihanAkhir
    println()

    // ========================================================================
    // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
    // ========================================================================
    println("======================================================================")
    println("                     STRUK PEMBELIAN KONSUMEN")
    println("                       WARUNG MAKMUR JAYA")
    println("                    Kasir : $namaPengembang")
    println("======================================================================")
    println(String.format("%-4s%-24s%-16s%-6s%s", "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal"))
    println("----------------------------------------------------------------------")

    for (j in 0 until jumlahItemTerpilih) {
        val idx = keranjangPilihan[j]
        println(
            String.format(
                "%-4d%-24sRp %-13d%-6dRp %d",
                j + 1,
                katalogBarang[idx][1],
                hargaBarang[idx],
                keranjangQty[j],
                subtotalItem[j]
            )
        )
    }

    println("----------------------------------------------------------------------")
    println(String.format("%-28s: Rp %d", "Total Belanja Kotor", totalBelanjaKotor))
    println(String.format("%-28s: Rp %d", "Diskon Belanja (5%)", diskonBelanja))
    println(String.format("%-28s: Rp %d", "Total Tagihan Akhir", totalTagihanAkhir))
    println("----------------------------------------------------------------------")
    println(String.format("%-28s: Rp %d", "Uang Tunai Diserahkan", uangBayar))
    println(String.format("%-28s: Rp %d", "Uang Kembalian", uangKembalian))
    println("======================================================================")
    println()

    // ========================================================================
    // 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    println("======================================================================")
    println("PROGRAM TRANSAKSI SELESAI ($versiProgram)")
    println("Data transaksi ini divalidasi dan dioperasikan oleh:")
    println("Pengembang : $namaPengembang")
    println("Mahasiswa  : $namaMahasiswa ($npmMahasiswa) - Kelas $kelasMahasiswa")
    println("======================================================================")

    inputScanner.close() // Tutup resource Scanner sebelum program selesai
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Identitas & 4 Data Master] -> [Cetak Header Identitas]
 *    -> [Cetak Etalase via 'for']
 *    -> [Loop Keranjang: while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)]
 *         |-> [Input Nomor Barang (1-4) + Guard Input Non-Numerik/EOF]
 *         |-> [Validasi Kuantitas: while (qtyInput <= 0)]
 *         |-> [Simpan Item ke Array Keranjang Statis]
 *         |-> [Fast-Key 1/0 + Menu Guarding: while (lanjutBelanja != 1 && lanjutBelanja != 0)]
 *    -> [Akumulasi Total Kotor & Diskon 5% (>= Rp 100.000)]
 *    -> [Validasi Kurang Bayar: while (uangBayar < totalTagihanAkhir)]
 *    -> [Cetak Struk Belanja via 'for'] -> [Cetak Footer Identitas] -> [Selesai]
 *
 * 2. CATATAN TEKNIS & KOMPARASI DENGAN C++ PADA VERSI 1d21:
 *    - Tanpa Pembungkus Class (Mirip C++): Di Kotlin, fungsi 'fun main()' dapat
 *      berdiri langsung di tingkat file (top-level), mirip dengan 'int main()'
 *      di C++. Saat dikompilasi ke JVM oleh 'kotlinc', compiler otomatis
 *      membungkusnya ke kelas bayangan 'Program_Kasir_1d21Kt' di balik layar.
 *    - 'val' vs 'var' & Type Inference: Kotlin membedakan tegas variabel tetap
 *      ('val', mirip 'const' di C++) dan variabel yang boleh diubah ('var').
 *      Tipe data seperti 'Int' dan 'String' tetap statically typed (ketat seperti
 *      C++), hanya saja otomatis ditebak oleh compiler dari nilai awalnya.
 *    - String Template '$variabel': Di C++ kita merangkai teks dengan banyak
 *      operator '<<'; di Kotlin cukup menyisipkan '$namaVariabel' atau
 *      '${ekspresi}' langsung di dalam string.
 *
 * 3. DEEP-DIVE PUSTAKA & FITUR BARU YANG DIGUNAKAN (ATURAN 21):
 *    - java.util.Scanner & System.`in` : Kotlin di atas JVM berbagi ekosistem
 *      pustaka dengan Java. Karena 'in' adalah keyword resmi Kotlin (misal
 *      pada 'for (j in 0 until n)'), akses ke field Java 'System.in' wajib
 *      dibungkus backtick (`in`) agar tidak dianggap syntax error.
 *    - IntArray : Array primitif khusus bilangan bulat di JVM (setara 'int[]'
 *      di C++/Java), lebih hemat memori dibanding 'Array<Int>' karena tidak
 *      melakukan boxing objek Integer.
 *    - kotlin.system.exitProcess(1) : Wrapper portabel Kotlin untuk menghentikan
 *      runtime dengan exit code 1 (setara 'return 1;' dari 'main()' di C++).
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Jebakan Logika De Morgan pada Menu Guarding: Menulis
 *      'while (lanjutBelanja != 1 || lanjutBelanja != 0)' (operator OR '||')
 *      membuat kondisi selalu benar, sehingga program terjebak selamanya.
 *    - Lupa Backtick pada System.`in` : Menulis 'Scanner(System.in)' tanpa
 *      backtick akan langsung ditolak compiler kotlinc dengan error syntax.
 *    - Salah batas 'for' loop: Di Kotlin, '0..JUMLAH_MASTER' bersifat inklusif
 *      (0 s/d 4 = 5 iterasi!), sedangkan '0 until JUMLAH_MASTER' berhenti di
 *      indeks 3 (sama seperti 'i < JUMLAH_MASTER' di C++).
 * ============================================================================
 */
