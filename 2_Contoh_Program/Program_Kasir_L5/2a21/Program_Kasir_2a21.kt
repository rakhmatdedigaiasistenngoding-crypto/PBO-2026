/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi Kotlin
 * Bahasa       : Kotlin (kotlinc 2.1.0 / JVM)
 * Target UI    : Jetpack Compose (Aplikasi Mobile & Desktop Modern Android)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a21:
 * Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
 * pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
 * menggantikan ekspresi logika mentah yang panjang di dalam 'main()':
 * 1. Pengenalan Fungsi Predikat ('Boolean'):
 *    Fungsi yang mengevaluasi kondisi tertentu dan hanya mengembalikan nilai
 *    kebenaran logika: 'true' (benar) atau 'false' (salah).
 * 2. Tiga Fungsi Predikat Baseline Dosen:
 *    a. isPilihanValid(pilihan: Int, jumlahMaster: Int): Boolean
 *       Memastikan nomor produk berada di rentang etalase yang tersedia.
 *    b. isKuantitasValid(kuantitas: Int): Boolean
 *       Memastikan jumlah pembelian minimal 1 unit.
 *    c. isUangKurang(totalTagihan: Int, uangBayar: Int): Boolean
 *       Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
 * 3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
 *    - Prosedur dekoratif (Unit): cetakGarisPemisah, tampilkanHeaderProgram,
 *      tampilkanFooterProgram, tampilkanEtalase (5 kolom).
 *    - Fungsi kalkulasi & waktu: hitungSubtotal, hitungKembalian,
 *      dapatkanWaktuSistem ("16-11-2026 10:30:00").
 * 4. Arsitektur Multi-Session POS: Tetap menggunakan perulangan 'do-while'
 *    untuk melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.
 *
 * JEMBATAN PEMAHAMAN C++ KE KOTLIN (ATURAN 13):
 * - Top-Level Functions (Tanpa Class Pembungkus): Sama seperti C++, Kotlin
 *   mengizinkan kita menulis fungsi 'fun' secara langsung di tingkat file tanpa
 *   harus membungkusnya di dalam 'class' (berbeda dengan Java). Pada versi
 *   ini program BELUM memakai konsep PBO/OOP; semua fungsi murni prosedural.
 * - Tipe Return 'Unit' vs 'void': Di C++ prosedur tidak mengembalikan nilai
 *   menggunakan kata kunci 'void'. Di Kotlin, prosedur secara implisit
 *   mengembalikan 'Unit' sehingga tipe kembaliannya tidak perlu ditulis.
 * - Tipe Data Logika: Di C++ ditulis 'bool', sedangkan di Kotlin ditulis
 *   'Boolean' (huruf B kapital).
 * - Output Konsol & Default Parameter: 'println(...)' adalah padanan
 *   'cout << ... << endl', sedangkan 'System.err.println(...)' memetakan
 *   'cerr << ...' di C++. Kotlin juga mendukung default parameter seperti
 *   'karakter: Char = '='' persis seperti gaya C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh acuan dosen ini hanya menampilkan:
 * - Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
 *   non-sekuensial baru.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
 *   mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).
 *
 * ============================================================================
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - KOTLIN OFFICIAL)
 * ============================================================================
 * Berdasarkan Kotlin Coding Conventions (JetBrains):
 * 1. Fungsi ('fun'), parameter, dan variabel lokal ('val'/'var') menggunakan
 *    'camelCase' (contoh: 'tampilkanEtalase', 'pilihanNomor'). Khusus fungsi
 *    predikat wajib diawali auxiliary verb seperti 'is...', 'has...', atau
 *    'can...' (contoh: 'isPilihanValid', 'isKuantitasValid', 'isUangKurang').
 * 2. Konstanta kompilasi atau ukuran tetap menggunakan 'UPPER_SNAKE_CASE'
 *    (contoh: 'JUMLAH_MASTER', 'MAX_KERANJANG').
 * 3. Nama file memakai 'PascalCase' atau snake-case proyek ('Program_Kasir_2a21.kt').
 *    Catatan Kompromi Aturan 12 vs 4.3: Variabel template identitas wajib
 *    ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *    'versiProgram') tetap ditulis dalam 'camelCase' agar konsisten dengan
 *    kontrak template lintas-bahasa (Aturan 12).
 * ============================================================================
 */

import java.util.Scanner       // Pustaka JVM untuk membaca aliran input keyboard (padanan 'cin' C++)
import kotlin.system.exitProcess // Fungsi resmi Kotlin untuk keluar proses dengan status kode (padanan 'return 1' main C++)

// ============================================================================
// DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
// ============================================================================

/**
 * Predikat 1: isPilihanValid
 * Mengecek apakah nomor menu produk masuk rentang 1..jumlahMaster.
 * Return: true jika valid, false jika di luar jangkauan etalase.
 */
fun isPilihanValid(pilihan: Int, jumlahMaster: Int): Boolean {
    // Mengembalikan hasil ekspresi logika Boolean secara langsung
    return (pilihan >= 1 && pilihan <= jumlahMaster)
}

/**
 * Predikat 2: isKuantitasValid
 * Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
 * Return: true jika kuantitas > 0, false jika 0 atau negatif.
 */
fun isKuantitasValid(kuantitas: Int): Boolean {
    return (kuantitas > 0)
}

/**
 * Predikat 3: isUangKurang
 * Mengecek apakah nominal uang tunai pelanggan masih di bawah total tagihan.
 * Return: true jika uangBayar < totalTagihan (belum lunas), false jika cukup/lebih.
 */
fun isUangKurang(totalTagihan: Int, uangBayar: Int): Boolean {
    return (uangBayar < totalTagihan)
}

// ============================================================================
// DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN (Tipe Kembalian Unit)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas visual konsol sesuai karakter dan panjang yang diminta.
 * Mendukung default argument persis seperti fungsi C++.
 */
fun cetakGarisPemisah(karakter: Char = '=', panjang: Int = 65) {
    // String.repeat() di Kotlin membuat pengulangan karakter jauh lebih ringkas daripada loop manual
    println(karakter.toString().repeat(panjang))
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
 */
fun tampilkanHeaderProgram(
    namaPengembang: String,
    namaMahasiswa: String,
    npmMahasiswa: String,
    kelasMahasiswa: String,
    versiProgram: String
) {
    cetakGarisPemisah('=', 65)
    println("             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)")
    println("  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding")
    cetakGarisPemisah('=', 65)
    println("Pengembang : $namaPengembang")
    println("Mahasiswa  : $namaMahasiswa (NPM: $npmMahasiswa)")
    println("Kelas      : $kelasMahasiswa")
    println("Versi      : $versiProgram (Baseline Prosedural Menuju PBO)")
    cetakGarisPemisah('-', 65)
    println()
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
 */
fun tampilkanFooterProgram(
    namaPengembang: String,
    namaMahasiswa: String,
    npmMahasiswa: String,
    kelasMahasiswa: String,
    versiProgram: String
) {
    println()
    cetakGarisPemisah('=', 65)
    println("                  STATUS SESI KASIR TELAH DITUTUP")
    cetakGarisPemisah('=', 65)
    println("Pengembang : $namaPengembang")
    println("Mahasiswa  : $namaMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Kelas      : $kelasMahasiswa")
    println("Status     : Sesi Shift Kasir Berakhir dengan Aman ($versiProgram)")
    cetakGarisPemisah('=', 65)
}

/**
 * Prosedur 4: tampilkanEtalase (Katalog Produk 5 Kolom Baseline)
 * Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
 */
fun tampilkanEtalase(
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    jumlahMaster: Int
) {
    println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    cetakGarisPemisah('-', 83)
    // String.format() mengatur lebar kolom tabel persis seperti setw() di <iomanip> C++
    println(String.format("%-4s%-10s%-26s%-20s%23s", "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan"))
    cetakGarisPemisah('-', 83)

    for (i in 0 until jumlahMaster) {
        println(String.format("%-4d%-10s%-26s%-20s%17s%6d", i + 1, kode[i], nama[i], kategori[i], "Rp ", harga[i]))
    }
    cetakGarisPemisah('-', 83)
    println()
}

// ============================================================================
// DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal
 * Mengalikan harga satuan dengan kuantitas beli untuk mendapatkan subtotal item.
 */
fun hitungSubtotal(harga: Int, kuantitas: Int): Int {
    return harga * kuantitas
}

/**
 * Fungsi 2: hitungKembalian
 * Menghitung sisa uang kembalian pelanggan dari selisih bayar dan tagihan.
 */
fun hitungKembalian(totalTagihan: Int, uangBayar: Int): Int {
    return uangBayar - totalTagihan
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Mengembalikan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
fun dapatkanWaktuSistem(): String {
    return "16-11-2026 10:30:00"
}

// ============================================================================
// PROSEDUR PEMBANTU INPUT AMAN & TAMPILAN STRUK (MODULARITAS 2a21)
// ============================================================================

/**
 * Fungsi Utilitas: bacaBilanganBulat
 * Membaca angka bulat dari Scanner secara aman (menangani EOF dan input huruf).
 */
fun bacaBilanganBulat(
    scanner: Scanner,
    prompt: String,
    pesanEof: String,
    pesanNonNumerik: String
): Int {
    while (true) {
        print(prompt)
        // Jika stream input habis (EOF), cetak error ke stderr dan hentikan program dengan kode 1
        if (!scanner.hasNext()) {
            System.err.println()
            System.err.println(pesanEof)
            scanner.close()
            exitProcess(1)
        }
        if (scanner.hasNextInt()) {
            return scanner.nextInt()
        }
        // Buang token non-angka dan sisa baris agar scanner tetap sinkron
        scanner.next()
        if (scanner.hasNextLine()) {
            scanner.nextLine()
        }
        println(pesanNonNumerik)
    }
}

/**
 * Fungsi Utilitas: bacaKonfirmasiBiner
 * Memastikan input hanya bernilai 1 atau 0 untuk konfirmasi menu cepat.
 */
fun bacaKonfirmasiBiner(
    scanner: Scanner,
    prompt: String,
    pesanEof: String,
    pesanTidakValid: String
): Int {
    while (true) {
        val nilai = bacaBilanganBulat(scanner, prompt, pesanEof, pesanTidakValid)
        if (nilai == 1 || nilai == 0) {
            println()
            return nilai
        }
        println(pesanTidakValid)
    }
}

/**
 * Prosedur Pencetak Struk Nota Belanja Fisik Konsumen
 * Memisahkan detail tampilan struk agar fungsi main() tetap ringkas dan fokus.
 */
fun cetakStrukTransaksi(
    waktuTransaksi: String,
    namaMahasiswa: String,
    npmMahasiswa: String,
    namaBarang: Array<String>,
    hargaBarang: IntArray,
    keranjangIndexMaster: IntArray,
    keranjangKuantitas: IntArray,
    keranjangSubtotal: IntArray,
    jumlahItemKeranjang: Int,
    totalBelanjaKotor: Int,
    totalTagihanBersih: Int,
    uangPembayaran: Int,
    uangKembalian: Int
) {
    println()
    cetakGarisPemisah('-', 65)
    println("                            WARUNG MAKMUR JAYA")
    println("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    println("                   (Seputaran Kampus Teknokrat Indonesia)")
    cetakGarisPemisah('-', 65)
    println("Waktu Transaksi : $waktuTransaksi")
    println("Kasir Bertugas  : $namaMahasiswa ($npmMahasiswa)")
    cetakGarisPemisah('-', 65)
    println(String.format("%-4s%-26s%14s%6s%15s", "No.", "Nama Barang", "Harga Satuan", "Qty", "Subtotal"))
    cetakGarisPemisah('-', 65)

    for (i in 0 until jumlahItemKeranjang) {
        val idx = keranjangIndexMaster[i]
        println(
            String.format(
                "%-4s%-26s%8s%6d%6d%9s%6d",
                "${i + 1}.",
                namaBarang[idx],
                "Rp ",
                hargaBarang[idx],
                keranjangKuantitas[i],
                "Rp ",
                keranjangSubtotal[i]
            )
        )
    }

    cetakGarisPemisah('-', 65)
    println(String.format("%-48s: Rp %d", "Total Belanja Kotor", totalBelanjaKotor))
    println(String.format("%-48s: Rp %d", "TOTAL TAGIHAN BERSIH", totalTagihanBersih))
    cetakGarisPemisah('-', 65)
    println(String.format("%-48s: Rp %d", "Uang Tunai Diterima", uangPembayaran))
    println(String.format("%-48s: Rp %d", "Uang Kembalian", uangKembalian))
    cetakGarisPemisah('=', 65)
    println("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA")
    println("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)")
    cetakGarisPemisah('-', 65)
    println("INFORMASI & KEBIJAKAN TOKO:")
    println("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).")
    println("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.")
    cetakGarisPemisah('=', 65)
    println()
}

// ============================================================================
// FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
// ============================================================================

fun main() {
    // ------------------------------------------------------------------------
    // 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
    // ------------------------------------------------------------------------
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 2a21"

    // ------------------------------------------------------------------------
    // 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
    // ------------------------------------------------------------------------
    val JUMLAH_MASTER = 4
    val kodeBarang = arrayOf("BRG05", "BRG08", "BRG17", "BRG02")
    val namaBarang = arrayOf(
        "Gula Pasir Kristal 1 kg",
        "Susu UHT Cokelat 1 L",
        "Sabun Mandi Cair 450 ml",
        "Beras RojoLele Super 5 kg"
    )
    val kategoriBarang = arrayOf("Sembako", "Minuman", "Perlengkapan", "Sembako")
    val hargaBarang    = intArrayOf(17500, 18000, 22000, 68000)

    // Kata 'in' adalah keyword di Kotlin, sehingga System.in wajib diapit backtick (`in`)
    val scanner = Scanner(System.`in`)

    // ------------------------------------------------------------------------
    // 3. Variabel Akumulator Sesi Kasir Harian
    // ------------------------------------------------------------------------
    var totalPelangganDilayani = 0
    var totalOmsetHarian = 0
    var lanjutSesiKasir = 1

    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)

    // ------------------------------------------------------------------------
    // 4. Perulangan Multi-Session Kasir (do-while Loop)
    // ------------------------------------------------------------------------
    do {
        totalPelangganDilayani++

        // Buffer keranjang belanja di-reset bersih setiap awal sesi pelanggan
        val MAX_KERANJANG = 50
        val keranjangIndexMaster = IntArray(MAX_KERANJANG)
        val keranjangKuantitas   = IntArray(MAX_KERANJANG)
        val keranjangSubtotal    = IntArray(MAX_KERANJANG)
        var jumlahItemKeranjang = 0

        val waktuTransaksi = dapatkanWaktuSistem()

        println(">>> MEMULAI TRANSAKSI PELANGGAN KE-$totalPelangganDilayani <<<")
        println("Waktu Sistem : $waktuTransaksi")
        cetakGarisPemisah('-', 65)

        tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER)

        // --------------------------------------------------------------------
        // 5. Input Item Belanja Pelanggan dengan Predikat Guarding
        // --------------------------------------------------------------------
        var tambahBarangLagi = 1

        while (tambahBarangLagi == 1) {
            if (jumlahItemKeranjang >= MAX_KERANJANG) {
                println(">> [INFO]: Kapasitas keranjang sesi ini sudah penuh ($MAX_KERANJANG item).")
                break
            }

            // Guarding nomor barang menggunakan fungsi predikat isPilihanValid()
            var pilihanNomor: Int
            while (true) {
                val inputPilihan = bacaBilanganBulat(
                    scanner,
                    "Pilih Nomor Barang (1 - $JUMLAH_MASTER) : ",
                    ">> [ERROR]: Aliran input berakhir (EOF) saat memilih barang.",
                    ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai $JUMLAH_MASTER."
                )
                if (isPilihanValid(inputPilihan, JUMLAH_MASTER)) {
                    pilihanNomor = inputPilihan
                    break
                }
                println(">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai $JUMLAH_MASTER.")
            }

            // Guarding kuantitas menggunakan fungsi predikat isKuantitasValid()
            var kuantitasBeli: Int
            while (true) {
                val inputKuantitas = bacaBilanganBulat(
                    scanner,
                    "Masukkan Jumlah Kuantitas Beli : ",
                    ">> [ERROR]: Aliran input berakhir (EOF) saat mengisi kuantitas.",
                    ">> [PERINGATAN]: Kuantitas minimal 1 unit!"
                )
                if (isKuantitasValid(inputKuantitas)) {
                    kuantitasBeli = inputKuantitas
                    break
                }
                println(">> [PERINGATAN]: Kuantitas minimal 1 unit!")
            }

            // Hitung subtotal lewat fungsi hitungSubtotal() lalu catat ke buffer
            val indexTerpilih = pilihanNomor - 1
            val subtotalItem = hitungSubtotal(hargaBarang[indexTerpilih], kuantitasBeli)

            keranjangIndexMaster[jumlahItemKeranjang] = indexTerpilih
            keranjangKuantitas[jumlahItemKeranjang]   = kuantitasBeli
            keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem
            jumlahItemKeranjang++

            println(">> Item berhasil ditambahkan: $kuantitasBeli x Rp ${hargaBarang[indexTerpilih]} = Rp $subtotalItem")
            println()

            // Konfirmasi apakah pelanggan menambah item lagi (1 / 0)
            tambahBarangLagi = bacaKonfirmasiBiner(
                scanner,
                "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
                ">> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi belanja.",
                ">> [PERINGATAN]: Ketik 1 untuk tambah, atau 0 jika selesai."
            )
        }

        // --------------------------------------------------------------------
        // 6. Kalkulasi Total Tagihan Sesi (Baseline Dosen Tanpa Diskon)
        // --------------------------------------------------------------------
        var totalBelanjaKotor = 0
        for (i in 0 until jumlahItemKeranjang) {
            totalBelanjaKotor += keranjangSubtotal[i]
        }
        val totalTagihanBersih = totalBelanjaKotor

        println("Total Belanja Kotor                             : Rp $totalBelanjaKotor")
        println("TOTAL TAGIHAN BERSIH                            : Rp $totalTagihanBersih")
        cetakGarisPemisah('-', 65)

        // --------------------------------------------------------------------
        // 7. Pembayaran Tunai & Guarding Uang Kurang via isUangKurang()
        // --------------------------------------------------------------------
        var uangPembayaran: Int
        while (true) {
            val inputBayar = bacaBilanganBulat(
                scanner,
                "Masukkan Uang Tunai Pembayaran (Rp) : ",
                ">> [ERROR]: Aliran input berakhir (EOF) saat memasukkan pembayaran.",
                ">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!"
            )
            if (!isUangKurang(totalTagihanBersih, inputBayar)) {
                uangPembayaran = inputBayar
                break
            }
            val selisihKurang = totalTagihanBersih - inputBayar
            println(">> [PERINGATAN]: Uang pembayaran kurang Rp $selisihKurang! Silakan bayar ulang.")
        }

        val uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran)

        // --------------------------------------------------------------------
        // 8. Cetak Struk & Akumulasi Omset Harian
        // --------------------------------------------------------------------
        cetakStrukTransaksi(
            waktuTransaksi, namaMahasiswa, npmMahasiswa,
            namaBarang, hargaBarang,
            keranjangIndexMaster, keranjangKuantitas, keranjangSubtotal,
            jumlahItemKeranjang, totalBelanjaKotor, totalTagihanBersih,
            uangPembayaran, uangKembalian
        )

        totalOmsetHarian += totalTagihanBersih

        // Konfirmasi lanjut ke sesi pelanggan berikutnya atau tutup shift kasir
        lanjutSesiKasir = bacaKonfirmasiBiner(
            scanner,
            "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
            ">> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi sesi kasir.",
            ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir."
        )

    } while (lanjutSesiKasir == 1)

    scanner.close()

    // ------------------------------------------------------------------------
    // 9. Laporan Rekapitulasi Shift Kasir & Footer Program
    // ------------------------------------------------------------------------
    cetakGarisPemisah('=', 65)
    println("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR")
    cetakGarisPemisah('=', 65)
    println("Waktu Penutupan Shift       : ${dapatkanWaktuSistem()}")
    println("Kasir Bertugas              : $namaMahasiswa (NPM: $npmMahasiswa)")
    println("Jumlah Pelanggan Dilayani   : $totalPelangganDilayani Transaksi")
    println("Total Omset Penjualan Bersih: Rp $totalOmsetHarian")
    cetakGarisPemisah('=', 65)

    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi template identitas Aturan 12 dan 4 item master
     baseline ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - tampilkanHeaderProgram() mencetak identitas pengembang dan mahasiswa.
   - Loop 'do-while' menjalankan sesi transaksi per pelanggan:
     * Buffer keranjang di-reset lokal di awal sesi agar tidak bocor antar sesi.
     * tampilkanEtalase() mencetak katalog 5 kolom memakai String.format().
     * Input nomor barang, kuantitas, dan uang bayar divalidasi oleh predikat
       'isPilihanValid()', 'isKuantitasValid()', dan 'isUangKurang()'.
     * 'hitungSubtotal()' dan 'hitungKembalian()' menghitung nilai transaksi.
     * 'cetakStrukTransaksi()' mencetak nota ritel lengkap; omset ditambahkan.
   - Saat kasir memilih '0', laporan rekapitulasi shift dan footer dicetak.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
   - Top-Level Functions & 'Unit' di Kotlin:
     Di balik layar JVM, kotlinc otomatis membungkus fungsi tingkat file ke
     class bayangan 'Program_Kasir_2a21Kt', sehingga programmer tetap bisa
     menulis kode prosedural bersih seperti di C++ tanpa boilerplate class.
   - 'System.`in`' dan Backtick Identifier:
     Kata 'in' dipakai Kotlin untuk iterasi ('for (i in 0 until n)') dan
     pengecekan rentang. Untuk memanggil properti Java bernama 'in', Kotlin
     menyediakan sintaks backtick (`in`).
   - 'val' vs 'var' & 'IntArray' vs 'Array<String>':
     'val' berarti referensi immutable (mirip 'const' lokal), sedangkan 'var'
     bisa diubah nilainya. 'IntArray' menyimpan int primitif JVM tanpa overhead
     boxing (lebih hemat memori daripada 'Array<Int>', setara 'int[]' di C++).
   - 'kotlin.system.exitProcess(1)':
     Menghentikan JVM secara eksplisit dengan status exit 1 ketika aliran stdin
     berakhir (EOF), setara dengan 'return 1;' pada fungsi main() C++.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menulis 'System.in' tanpa backtick: Compiler akan menolak karena 'in'
     dianggap keyword operator Kotlin.
   - Memakai 'Array<Int>' untuk array besar padahal cukup 'IntArray': Menyebabkan
     auto-boxing Integer yang lebih boros memori di JVM.
   - Lupa bahwa parameter fungsi Kotlin bersifat 'val' (immutable): Mahasiswa
     yang terbiasa memodifikasi parameter nilai di C++ akan mendapat error
     kompilasi jika mencoba mengubah parameter langsung di dalam fungsi Kotlin.
   - Menggunakan '..' alih-alih 'until' pada loop indeks array:
     '0..jumlahMaster' mengikutsertakan indeks akhir 'jumlahMaster' sehingga
     memicu 'ArrayIndexOutOfBoundsException'. Gunakan '0 until jumlahMaster'.
*/
