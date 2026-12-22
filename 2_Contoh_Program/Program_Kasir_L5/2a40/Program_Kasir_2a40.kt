/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a40 (Manajemen Stok Dinamis di RAM, isStokCukup, & Clean Main) - Edisi Kotlin
 * Bahasa       : Kotlin 2.1.0 (JVM - Paradigma Prosedural Modular Top-Level)
 * Target UI    : Jetpack Compose (Aplikasi Modern Android & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
 * Versi 2a40 melengkapi arsitektur Clean Main dari Versi 2a30 dengan kontrol
 * stok dinamis di memori kerja (RAM) sebelum melangkah ke File I/O (Seri 2b) dan OOP (Seri 3a):
 * 1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
 *    Menambahkan array paralel `stokBarang` (IntArray) di RAM yang nilainya berkurang
 *    secara real-time setelah setiap transaksi dinyatakan lunas.
 * 2. Defensive Stock Guarding via Predikat `isStokCukup(...)`:
 *    Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
 *    sebelum barang diizinkan masuk ke buffer keranjang belanja.
 * 3. Two-Phase Commit via `kurangiStokMaster(...)`:
 *    Validasi stok berlangsung saat pilih barang (check phase), sedangkan mutasi
 *    pengurangan array stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
 * 4. Audit Sisa Stok Akhir Shift:
 *    Prosedur `cetakLaporanRekapitulasi(...)` menampilkan sisa stok seluruh produk
 *    master serta menandai item dengan stok kritis (<= 10 unit).
 * 5. Clean Main Architecture (<= 35 Baris):
 *    Fungsi `main()` tetap ringkas sebagai konduktor orkestrasi tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3 & 12):
 * - Official Kotlin Coding Conventions menganjurkan `camelCase` untuk fungsi top-level
 *   dan variabel lokal (`isStokCukup`, `layaniTransaksiPelanggan`), `UPPER_SNAKE_CASE`
 *   untuk konstanta compile-time `const val` (`BATAS_STOK_KRITIS`), serta `PascalCase`
 *   untuk nama Class saat nanti memasuki modul PBO (Seri 3a).
 * - Catatan Kompromi Aturan 12 vs 4.3: Lima konstanta template identitas
 *   (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *   mempertahankan `camelCase` agar seragam lintas bahasa dan mudah diisi mahasiswa.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Sama seperti C++, Kotlin mengizinkan fungsi top-level (`fun main()`, `fun isStokCukup()`)
 *   ditulis langsung tanpa membungkusnya ke dalam `class`! Ini berbeda dengan Java/C#
 *   yang memaksa fungsi masuk ke dalam wrapper class.
 * - `println(...)` dan `print(...)` di Kotlin adalah padanan langsung dari `cout <<`
 *   di C++, sedangkan `String.format` (`.format(...)`) menggantikan manipulator `<iomanip>`.
 * - Kotlin memakai `IntArray` (primitif `int[]` JVM) yang bersifat reference-to-array,
 *   sehingga mutasi di `kurangiStokMaster()` berefek langsung seperti pointer array C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program acuan dosen ini sengaja hanya memuat:
 * - 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
 * - Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
 *   tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
 * ============================================================================
 */

import java.util.Scanner // First-Intro: memanfaatkan Scanner JVM untuk membaca token stdin secara aman (padanan cin di C++)

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
// ============================================================================
const val namaPengembang = "Rakhmat Dedi G"
const val namaMahasiswa  = "Budi Santoso"
const val npmMahasiswa   = "22081010099"
const val kelasMahasiswa = "IF-26-PBO"
const val versiProgram   = "Versi 2a40"

// Konstanta batas ambang stok kritis untuk audit akhir shift (Safety Stock)
const val BATAS_STOK_KRITIS = 10

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (UNIT PROCEDURES)
// ============================================================================

/**
 * Prosedur cetakGarisPemisah
 * Tipe kembalian `Unit` pada Kotlin setara dengan `void` di C++/Java (boleh tidak ditulis).
 */
fun cetakGarisPemisah(karakter: Char, panjang: Int) {
    for (i in 0 until panjang) {
        print(karakter)
    }
    println()
}

/**
 * Prosedur tampilkanHeaderProgram
 * Menampilkan spanduk toko dan identitas lengkap (Aturan 12) di awal sesi.
 */
fun tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80)
    println("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA")
    println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetakGarisPemisah('=', 80)
    println("MODUL PEMBELAJARAN : $versiProgram (Manajemen Stok Dinamis di RAM & Clean Main)")
    println("PENGEMBANG BASELINE: $namaPengembang")
    println("IDENTITAS KASIR    : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
    println("STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM")
    cetakGarisPemisah('-', 80)
}

/**
 * Prosedur tampilkanFooterProgram
 * Menampilkan penutup shift operasional dan watermark identitas di akhir layar.
 */
fun tampilkanFooterProgram() {
    cetakGarisPemisah('=', 80)
    println("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP")
    println("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!")
    cetakGarisPemisah('=', 80)
    println("Pengembang : $namaPengembang ($versiProgram)")
    println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
    println("Status     : Shift Kasir Selesai & Database Buffer Dikosongkan")
    cetakGarisPemisah('=', 80)
}

/**
 * Prosedur tampilkanEtalase
 * Menampilkan katalog master 6 kolom lengkap dengan sisa stok RAM terkini.
 */
fun tampilkanEtalase(kode: Array<String>, nama: Array<String>, kategori: Array<String>,
                     harga: IntArray, stok: IntArray, jumlahMaster: Int) {
    println()
    cetakGarisPemisah('-', 80)
    println("                      KATALOG ETALASE PRODUK TOKO AKTIF")
    cetakGarisPemisah('-', 80)
    println("%-4s%-9s%-29s%-20s%6s%12s".format("No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga (Rp)"))
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahMaster) {
        println("%-4d%-9s%-29s%-20s%6d%12d".format(i + 1, kode[i], nama[i], kategori[i], stok[i], harga[i]))
    }
    cetakGarisPemisah('-', 80)
}

// ============================================================================
// BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
// ============================================================================

fun hitungSubtotal(harga: Int, kuantitas: Int): Int {
    return harga * kuantitas
}

fun hitungKembalian(totalTagihan: Int, uangBayar: Int): Int {
    return uangBayar - totalTagihan
}

fun dapatkanWaktuSistem(): String {
    return "16-11-2026 10:30:00"
}

/**
 * Prosedur kurangiStokMaster (INTI MODUL V2a40: STATE MUTATION DI RAM)
 * Parameter `stokMaster: IntArray` menunjuk ke array asli di heap JVM,
 * sehingga pengurangan elemen langsung memutasi `stokBarang` milik `main()`.
 */
fun kurangiStokMaster(stokMaster: IntArray, keranjangIndeks: IntArray, keranjangQty: IntArray, jumlahItem: Int) {
    for (i in 0 until jumlahItem) {
        val idx = keranjangIndeks[i]
        stokMaster[idx] -= keranjangQty[i]
    }
}

// ============================================================================
// BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
// ============================================================================

fun isPilihanValid(pilihan: Int, jumlahMaster: Int): Boolean {
    return (pilihan >= 1 && pilihan <= jumlahMaster)
}

fun isKuantitasValid(kuantitas: Int): Boolean {
    return (kuantitas > 0)
}

// Predikat V2a40: memastikan kuantitas beli tidak melampaui stok riil di RAM
fun isStokCukup(stokTersedia: Int, kuantitasBeli: Int): Boolean {
    return (kuantitasBeli <= stokTersedia)
}

fun isUangKurang(totalTagihan: Int, uangBayar: Int): Boolean {
    return (uangBayar < totalTagihan)
}

fun isKonfirmasiValid(pilihan: Int): Boolean {
    return (pilihan == 0 || pilihan == 1)
}

/**
 * Fungsi bacaAngkaAman
 * Membaca bilangan bulat dari Scanner secara aman terhadap input huruf maupun EOF.
 * Menggunakan `IntArray(1)` dan `BooleanArray(1)` sebagai padanan `int&` & `bool&` C++.
 */
fun bacaAngkaAman(input: Scanner, hasil: IntArray, isEof: BooleanArray): Boolean {
    isEof[0] = false
    if (!input.hasNext()) {
        isEof[0] = true
        hasil[0] = -1
        return false
    }
    if (input.hasNextInt()) {
        hasil[0] = input.nextInt()
        return true
    }
    input.next() // Buang token non-numerik terlebih dahulu
    if (input.hasNextLine()) {
        input.nextLine() // Bersihkan sisa baris invalid (setara cin.ignore di C++)
    }
    hasil[0] = -1
    return false
}

// ============================================================================
// BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
// ============================================================================

fun cetakLaporanRekapitulasi(totalPelanggan: Int, totalOmset: Int, waktuTutup: String,
                             kode: Array<String>, nama: Array<String>, stok: IntArray, jumlahMaster: Int) {
    println()
    cetakGarisPemisah('=', 80)
    println("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR")
    println("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT")
    cetakGarisPemisah('=', 80)
    println("%-35s: %s WIB".format("Waktu Penutupan Kasir", waktuTutup))
    println("%-35s: %s (Kasir Shift Pagi)".format("Operator Kasir Bertugas", namaMahasiswa))
    println("%-35s: %d Orang".format("Total Pelanggan Dilayani", totalPelanggan))
    println("%-35s: Rp %d".format("Total Omset Penjualan Bersih", totalOmset))
    cetakGarisPemisah('-', 80)
    if (totalPelanggan > 0) {
        val rataRata = totalOmset / totalPelanggan
        println("%-35s: Rp %d".format("Rata-rata Transaksi / Pelanggan", rataRata))
    } else {
        println("%-35s: Rp 0".format("Rata-rata Transaksi / Pelanggan"))
    }
    println("%-35s: BALANCE / COCOK SESUAI SISTEM".format("Status Kas Laci Transaksi"))
    cetakGarisPemisah('-', 80)
    println("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:")
    for (i in 0 until jumlahMaster) {
        val statusKritis = if (stok[i] <= BATAS_STOK_KRITIS) " [STATUS: STOK KRITIS!]" else ""
        println("- %s: %-27s: Sisa %d unit%s".format(kode[i], nama[i], stok[i], statusKritis))
    }
    cetakGarisPemisah('=', 80)
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
// ============================================================================

fun layaniTransaksiPelanggan(input: Scanner, noPelanggan: Int, kode: Array<String>, nama: Array<String>,
                             kategori: Array<String>, harga: IntArray, stok: IntArray, jumlahMaster: Int): Int {
    println()
    cetakGarisPemisah('=', 80)
    println("                   PELAYANAN TRANSAKSI KONSUMEN #$noPelanggan")
    cetakGarisPemisah('=', 80)

    val kapasitasKeranjang = 10
    val keranjangIndeks   = IntArray(kapasitasKeranjang)
    val keranjangQty      = IntArray(kapasitasKeranjang)
    val keranjangSubtotal = IntArray(kapasitasKeranjang)
    var jumlahItemKeranjang = 0
    var tambahBarangLagi = 1
    val angkaOut = IntArray(1)
    val eofOut = BooleanArray(1)

    do {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster)

        var pilihanNomor: Int
        var kuantitasBeli: Int
        var idx: Int
        var stokTersedia: Int

        while (true) {
            do {
                print("Pilih Nomor Barang (1 - $jumlahMaster): ")
                if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                    return 0
                }
                pilihanNomor = angkaOut[0]
                if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
                    println("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.")
                }
            } while (!isPilihanValid(pilihanNomor, jumlahMaster))

            idx = pilihanNomor - 1
            var qtyDiKeranjang = 0
            for (i in 0 until jumlahItemKeranjang) {
                if (keranjangIndeks[i] == idx) {
                    qtyDiKeranjang += keranjangQty[i]
                }
            }
            stokTersedia = stok[idx] - qtyDiKeranjang
            if (stokTersedia <= 0) {
                println("[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.")
                continue
            }
            break
        }

        while (true) {
            print("Masukkan Kuantitas Pembelian (unit > 0): ")
            if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                return 0
            }
            kuantitasBeli = angkaOut[0]
            if (!isKuantitasValid(kuantitasBeli)) {
                println("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.")
                continue
            }
            if (!isStokCukup(stokTersedia, kuantitasBeli)) {
                println("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: $stokTersedia unit. Silakan ulangi.")
                continue
            }
            break
        }

        // Check Phase selesai: simpan ke keranjang lokal (stok master belum dikurangi sebelum bayar)
        val subtotal = hitungSubtotal(harga[idx], kuantitasBeli)
        keranjangIndeks[jumlahItemKeranjang]   = idx
        keranjangQty[jumlahItemKeranjang]      = kuantitasBeli
        keranjangSubtotal[jumlahItemKeranjang] = subtotal
        jumlahItemKeranjang++

        println(">> ${nama[idx]} ($kuantitasBeli unit) berhasil ditambahkan ke keranjang.")

        if (jumlahItemKeranjang < kapasitasKeranjang) {
            do {
                print("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ")
                if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                    tambahBarangLagi = 0
                    break
                }
                tambahBarangLagi = angkaOut[0]
                if (!isKonfirmasiValid(tambahBarangLagi)) {
                    println("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).")
                }
            } while (!isKonfirmasiValid(tambahBarangLagi))
        } else {
            println("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).")
            tambahBarangLagi = 0
        }
    } while (tambahBarangLagi == 1)

    var totalTagihanBersih = 0
    for (i in 0 until jumlahItemKeranjang) {
        totalTagihanBersih += keranjangSubtotal[i]
    }

    println()
    cetakGarisPemisah('-', 80)
    println("TOTAL TAGIHAN BELANJA PELANGGAN #$noPelanggan : Rp $totalTagihanBersih")
    cetakGarisPemisah('-', 80)

    var uangBayar: Int
    do {
        print("Masukkan Nominal Uang Bayar Tunai (Rp): ")
        if (!bacaAngkaAman(input, angkaOut, eofOut)) {
            if (eofOut[0]) {
                return 0
            }
            uangBayar = 0
        } else {
            uangBayar = angkaOut[0]
        }
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            val selisihKurang = totalTagihanBersih - uangBayar
            println("[PERINGATAN] Uang pembayaran kurang sebesar Rp $selisihKurang! Transaksi belum dapat diselesaikan.")
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar))

    // Commit Phase: pembayaran sah & lunas -> mutasi array stok master di RAM!
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang)

    val uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar)
    val waktuTransaksi = dapatkanWaktuSistem()

    println()
    cetakGarisPemisah('=', 80)
    println("                    STRUK BELANJA WARUNG MAKMUR JAYA")
    println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetakGarisPemisah('-', 80)
    println("%-20s: TRX-%s%s-%03d".format("No. Transaksi",
            waktuTransaksi.substring(0, 2), waktuTransaksi.substring(3, 5), noPelanggan))
    println("%-20s: %s WIB".format("Waktu Transaksi", waktuTransaksi))
    println("%-20s: %s (Shift Pagi)".format("Kasir Melayani", namaMahasiswa))
    cetakGarisPemisah('-', 80)
    println("%-4s%-38s%-8s%-14s%14s".format("No", "Nama Barang", "Qty", "Harga (Rp)", "Subtotal (Rp)"))
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahItemKeranjang) {
        val idx = keranjangIndeks[i]
        println("%-4d%-38s%-8d%-14d%14d".format(i + 1, nama[idx], keranjangQty[i], harga[idx], keranjangSubtotal[i]))
    }

    cetakGarisPemisah('-', 80)
    println("%-64s%14d".format("TOTAL TAGIHAN BERSIH", totalTagihanBersih))
    println("%-64s%14d".format("UANG BAYAR TUNAI", uangBayar))
    println("%-64s%14d".format("UANG KEMBALIAN", uangKembalian))
    cetakGarisPemisah('=', 80)
    println("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:")
    println("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).")
    println("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.")
    println("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.")
    cetakGarisPemisah('=', 80)

    return totalTagihanBersih
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

fun main() {
    val jumlahMaster = 4
    val kodeBarang     = arrayOf("BRG04", "BRG19", "BRG10", "BRG13")
    val namaBarang     = arrayOf("Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g")
    val kategoriBarang = arrayOf("Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji")
    val hargaBarang    = intArrayOf(28500, 13000, 27000, 3500)
    val stokBarang     = intArrayOf(15, 30, 12, 85) // Array stok dinamis di RAM
    var totalPelangganDilayani = 0
    var totalOmsetHarian = 0
    var lanjutSesiKasir = 1
    val input = Scanner(System.`in`)
    val angkaOut = IntArray(1)
    val eofOut = BooleanArray(1)

    tampilkanHeaderProgram()
    do {
        totalPelangganDilayani++
        totalOmsetHarian += layaniTransaksiPelanggan(input, totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, jumlahMaster)
        do {
            print("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
            if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                lanjutSesiKasir = 0
                break
            }
            lanjutSesiKasir = angkaOut[0]
            if (!isKonfirmasiValid(lanjutSesiKasir)) {
                println("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).")
            }
        } while (!isKonfirmasiValid(lanjutSesiKasir))
    } while (lanjutSesiKasir == 1)

    cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, jumlahMaster)
    tampilkanFooterProgram()
    input.close()
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
 *    [Titik Masuk: fun main()]
 *          │
 *          ├──> Inisialisasi 4 Produk Master & stokBarang (IntArray) di Heap JVM
 *          ├──> tampilkanHeaderProgram() (Cetak identitas Aturan 12)
 *          │
 *          └──> [PERULANGAN MULTI-SESI KASIR (do-while)]:
 *                    │
 *                    ├──> totalPelangganDilayani++
 *                    ├──> layaniTransaksiPelanggan(..., stokBarang, jumlahMaster)
 *                    │         ├──> tampilkanEtalase() -> Tampilkan sisa stok real-time
 *                    │         ├──> Validasi nomor + kuantitas > 0 + isStokCukup()
 *                    │         ├──> Simpan ke buffer keranjang lokal (Check Phase)
 *                    │         ├──> Validasi bayar tunai via isUangKurang()
 *                    │         ├──> kurangiStokMaster() -> Mutasi stok di RAM (Commit Phase)
 *                    │         ├──> Cetak struk via String.format()
 *                    │         └──> RETURN totalTagihanBersih ke main()
 *                    │
 *                    ├──> totalOmsetHarian += tagihanSesi
 *                    └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
 *          │
 *          ├──> cetakLaporanRekapitulasi(..., stokBarang, ...) -> Audit stok akhir shift
 *          ├──> tampilkanFooterProgram()
 *          └──> [Selesai: input.close() & program berakhir normal]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE):
 *    - Mengapa `val stokBarang = intArrayOf(...)` Tetap Bisa Berubah Isinya?
 *      Di Kotlin, `val` mengikat referensi variabel agar tidak bisa di-assign ke
 *      array baru (`stokBarang = intArrayOf(...)` dilarang), TETAPI elemen di dalam
 *      array tetap mutable (`stokBarang[idx] -= ...`). Konsep ini mirip dengan
 *      `int * const ptr` di C++!
 *    - `IntArray` vs `Array<Int>`:
 *      `IntArray` dikompilasi ke array primitif `int[]` JVM (hemat memori, tanpa boxing),
 *      sedangkan `Array<Int>` membungkus tiap angka ke objek `Integer`. Untuk data angka
 *      kasir, `IntArray` jauh lebih efisien dan setara langsung dengan `int[]` di C++/Java.
 *    - Backtick Escape pada `System.`in``:
 *      Karena `in` adalah kata kunci (keyword) perulangan di Kotlin (`for (i in 0..3)`),
 *      mengakses field statis `System.in` milik Java wajib dibungkus tanda backtick
 *      menjadi `System.`in``.
 *    - Penanganan Error Fatal di Kotlin:
 *      Jika pada versi lanjut (misal Seri 2b File I/O) terjadi error fatal yang
 *      mengharuskan proses berhenti dengan kode keluar 1, Kotlin menyediakan
 *      `kotlin.system.exitProcess(1)` sebagai padanan `return 1` / `exit(1)` di C++.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menulis `System.in` tanpa backtick:
 *      Compiler `kotlinc` langsung gagal kompilasi karena `in` dianggap operator `in`
 *      Kotlin, bukan nama field Java.
 *    - Menyangka `val` membuat isi array menjadi immutable/read-only:
 *      Pemula sering kaget saat `kurangiStokMaster` tetap bisa mengubah isi `val stokBarang`.
 *      `val` hanya mengunci referensi variabelnya, bukan isi elemen di memori RAM.
 *    - Jebakan `Scanner.nextLine()` sesudah `hasNextInt() == false`:
 *      Sama seperti di Java, `nextInt()` menyisakan `\n` di buffer. Selalu panggil
 *      `input.next()` lebih dulu untuk membuang token huruf sebelum `input.nextLine()`.
 */
