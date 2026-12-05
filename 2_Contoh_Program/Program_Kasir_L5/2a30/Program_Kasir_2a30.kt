/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : Kotlin (JVM 2.1.0 - Komparasi Baseline C++)
 * Target UI    : Jetpack Compose (Aplikasi Modern Android & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a30 (EVOLUSI DARI VERSI 2a21):
 * Pada Versi 2a21, kita sudah memisahkan logika validasi ke fungsi predikat boolean.
 * Namun fungsi main() masih "gemuk" (bloated main) karena menampung detail
 * perulangan keranjang belanja, pembayaran, pencetakan struk, dan rekapitulasi.
 * Pada Versi 2a30, kita menerapkan prinsip industri CLEAN MAIN ARCHITECTURE
 * dan Separation of Concerns (SoC):
 * 1. Fungsi Orkestrasi Sesi Mandiri:
 *    - layaniTransaksiPelanggan(...) -> Int
 *      Membungkus seluruh siklus belanja 1 pelanggan (tampil etalase, input
 *      keranjang dengan predikat guarding, pembayaran tunai, cetak struk) lalu
 *      mengembalikan (return) nominal total tagihan bersih ke main().
 * 2. Prosedur Rekapitulasi Terisolasi:
 *    - cetakLaporanRekapitulasi(...) -> Unit
 *      Memisahkan laporan penutupan shift kasir dari fungsi main().
 * 3. Clean Main Routine (<= 35 Baris):
 *    - fun main() bertindak murni sebagai konduktor tingkat tinggi (inisialisasi
 *      data, header, loop sesi, rekapitulasi, footer).
 * 4. Paradigma Prosedural Modular (BELUM OOP):
 *    - Mirip dengan C++, Kotlin mendukung top-level functions tanpa pembungkus
 *      class sehingga seluruh alur masih murni prosedural modular di RAM (BELUM
 *      membuat cetakan objek bisnis maupun operasi berkas permanen).
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - KOTLIN OFFICIAL):
 * - Nama File Program: PascalCase (Program_Kasir_2a30.kt mengikuti konvensi versi proyek).
 * - Fungsi predikat boolean: camelCase diawali kata tanya (isPilihanValid,
 *   isKuantitasValid, isUangKurang, isKonfirmasiValid).
 * - Fungsi aksi & komputasi: camelCase diawali kata kerja (hitungSubtotal,
 *   layaniTransaksiPelanggan, cetakLaporanRekapitulasi).
 * - Konstanta compile-time umum: UPPER_SNAKE_CASE dengan 'const val' (contoh: MAX_KERANJANG).
 * - Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Kotlin Coding Conventions):
 *   Berdasarkan Kotlin Coding Conventions, konstanta top-level 'const val' lazim
 *   memakai UPPER_SNAKE_CASE. Namun khusus lima identitas wajib Aturan 12
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram),
 *   penamaan dipertahankan dalam camelCase agar seragam lintas 9 bahasa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Program contoh dosen ini memuat tepat 4 produk acak non-sekuensial:
 *   1. BRG09 - Kopi Bubuk Robusta Lampung 250 g (Rp 22500)
 *   2. BRG12 - Mie Instan Goreng Spesial 85 g   (Rp 3500)
 *   3. BRG01 - Beras Ramos Pandan Wangi 5 kg    (Rp 72500)
 *   4. BRG16 - Pasta Gigi Herbal                (Rp 12500)
 * - Atribut jumlah persediaan gudang dan ukuran kemasan sengaja dihilangkan
 *   untuk dilengkapi mahasiswa pada tugas modifikasi (10 produk acak).
 */

import java.util.Scanner // Padanan #include <iostream> (cin): kelas JVM pembaca token stdin secara aman

// ============================================================================
// IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
// ============================================================================
// Di C++ memakai 'const string'; di Kotlin memakai 'const val' untuk konstanta teks compile-time
const val namaPengembang = "Rakhmat Dedi G"
const val namaMahasiswa  = "Budi Santoso"
const val npmMahasiswa   = "22081010099"
const val kelasMahasiswa = "IF-26-PBO"
const val versiProgram   = "Versi 2a30"

// ============================================================================
// SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN ('Unit')
// ============================================================================
// Komparasi C++ (Aturan 13): 'void' di C++ berpadanan dengan 'Unit' di Kotlin (boleh tidak ditulis).

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis horizontal dengan karakter dan panjang fleksibel.
 * Sama seperti C++, Kotlin mendukung default parameter langsung di deklarasi fungsi.
 */
fun cetakGarisPemisah(karakter: Char = '=', panjang: Int = 74) {
    // karakter.toString().repeat(panjang) adalah idiom Kotlin pengganti setfill/setw di C++
    println(karakter.toString().repeat(panjang))
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
 */
fun tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 74)
    // println() di Kotlin adalah padanan langsung dari 'cout << ... << endl;' di C++
    println("             SISTEM KASIR WARUNG MAKMUR JAYA ($versiProgram)")
    println("     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture")
    cetakGarisPemisah('=', 74)
    println("Pengembang : $namaPengembang")
    println("Mahasiswa  : $namaMahasiswa (NPM: $npmMahasiswa)")
    println("Kelas      : $kelasMahasiswa")
    println("Status     : Baseline Reference $versiProgram (Prosedural Modular)")
    cetakGarisPemisah('-', 74)
    println()
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12.
 */
fun tampilkanFooterProgram() {
    println()
    cetakGarisPemisah('=', 74)
    println("                    STATUS SESI KASIR TELAH DITUTUP")
    cetakGarisPemisah('=', 74)
    println("Pengembang : $namaPengembang")
    println("Mahasiswa  : $namaMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Kelas      : $kelasMahasiswa")
    println("Versi      : $versiProgram - Sesi Shift Kasir Berakhir dengan Aman")
    cetakGarisPemisah('=', 74)
}

/**
 * Prosedur 4: tampilkanEtalase
 * Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi.
 */
fun tampilkanEtalase(kode: Array<String>, nama: Array<String>, kategori: Array<String>, harga: IntArray, jumlahMaster: Int) {
    println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    cetakGarisPemisah('-', 83)
    // String.format() menyamakan lebar kolom (%-4s rata kiri, %15s rata kanan) seperti setw() di C++
    println(String.format("%-4s%-8s%-35s%-21s%15s", "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan"))
    cetakGarisPemisah('-', 83)

    for (i in 0 until jumlahMaster) {
        println(String.format("%-4d%-8s%-35s%-21s%15s", i + 1, kode[i], nama[i], kategori[i], "Rp ${harga[i]}"))
    }
    cetakGarisPemisah('-', 83)
    println()
}

/**
 * Prosedur 5: cetakStrukBelanja
 * Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas.
 */
fun cetakStrukBelanja(
    nama: Array<String>,
    harga: IntArray,
    keranjangIndex: IntArray,
    keranjangQty: IntArray,
    keranjangSubtotal: IntArray,
    jumlahItem: Int,
    totalTagihan: Int,
    uangBayar: Int,
    uangKembalian: Int,
    waktuTransaksi: String
) {
    println()
    cetakGarisPemisah('-', 74)
    println("                            WARUNG MAKMUR JAYA")
    println("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    println("                   (Seputaran Kampus Teknokrat Indonesia)")
    cetakGarisPemisah('-', 74)
    println("Waktu Transaksi : $waktuTransaksi")
    println("Kasir Bertugas  : $namaMahasiswa ($npmMahasiswa)")
    cetakGarisPemisah('-', 74)
    println(String.format("%-4s%-35s%14s%6s%15s", "No.", "Nama Barang", "Harga Satuan", "Qty", "Subtotal"))
    cetakGarisPemisah('-', 74)

    for (i in 0 until jumlahItem) {
        val idx = keranjangIndex[i]
        println(String.format("%-4s%-35s%14s%6d%15s", "${i + 1}.", nama[idx], "Rp ${harga[idx]}", keranjangQty[i], "Rp ${keranjangSubtotal[i]}"))
    }
    cetakGarisPemisah('-', 74)
    println(String.format("%-48s: Rp %d", "Total Belanja Kotor", totalTagihan))
    println(String.format("%-48s: Rp %d", "TOTAL TAGIHAN BERSIH", totalTagihan))
    cetakGarisPemisah('-', 74)
    println(String.format("%-48s: Rp %d", "Uang Tunai Diterima", uangBayar))
    println(String.format("%-48s: Rp %d", "Uang Kembalian", uangKembalian))
    cetakGarisPemisah('=', 74)
    println("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA")
    println("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)")
    cetakGarisPemisah('-', 74)
    println("INFORMASI & KEBIJAKAN TOKO:")
    println("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).")
    println("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.")
    cetakGarisPemisah('=', 74)
    println()
}

/**
 * Prosedur 6: cetakLaporanRekapitulasi
 * Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari.
 */
fun cetakLaporanRekapitulasi(totalPelanggan: Int, totalOmset: Int, waktuTutup: String) {
    cetakGarisPemisah('=', 74)
    println("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR")
    cetakGarisPemisah('=', 74)
    println("Waktu Penutupan Shift       : $waktuTutup")
    println("Kasir Bertugas              : $namaMahasiswa (NPM: $npmMahasiswa)")
    println("Jumlah Pelanggan Dilayani   : $totalPelanggan Orang")
    println("Total Omset Penjualan Bersih: Rp $totalOmset")
    cetakGarisPemisah('=', 74)
}

// ============================================================================
// SUBPROGRAM FUNGSI KALKULASI & UTILITAS ('return value')
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal
 * Menghitung subtotal per item belanja (harga satuan x kuantitas).
 */
fun hitungSubtotal(harga: Int, kuantitas: Int): Int = harga * kuantitas

/**
 * Fungsi 2: hitungKembalian
 * Menghitung uang kembalian pelanggan (uang bayar - total tagihan).
 */
fun hitungKembalian(totalTagihan: Int, uangBayar: Int): Int = uangBayar - totalTagihan

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Menyediakan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
fun dapatkanWaktuSistem(): String = "16-11-2026 10:30:00"

// ============================================================================
// SUBPROGRAM FUNGSI VALIDASI PREDIKAT ('Boolean')
// ============================================================================
// Catatan Aturan 13: Tipe logika di C++ adalah 'bool', sedangkan di Kotlin memakai 'Boolean' (huruf B besar).

/**
 * Fungsi Predikat 1: isPilihanValid
 * Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
 */
fun isPilihanValid(pilihan: Int, jumlahMaster: Int): Boolean = (pilihan in 1..jumlahMaster)

/**
 * Fungsi Predikat 2: isKuantitasValid
 * Memastikan kuantitas barang bernilai positif (> 0).
 */
fun isKuantitasValid(kuantitas: Int): Boolean = (kuantitas > 0)

/**
 * Fungsi Predikat 3: isUangKurang
 * Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
 */
fun isUangKurang(totalTagihan: Int, uangBayar: Int): Boolean = (uangBayar < totalTagihan)

/**
 * Fungsi Predikat 4: isKonfirmasiValid
 * Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
 */
fun isKonfirmasiValid(konfirmasi: Int): Boolean = (konfirmasi == 1 || konfirmasi == 0)

// ============================================================================
// HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
// ============================================================================

/**
 * Helper: bacaKonfirmasi
 * Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf/EOF.
 */
fun bacaKonfirmasi(input: Scanner, prompt: String, pesanError: String): Int {
    while (true) {
        // print() tanpa 'ln' sama seperti 'cout <<' tanpa 'endl' di C++
        print(prompt)
        if (!input.hasNext()) {
            // EOF tercapai (stdin ditutup): hentikan loop dengan nilai 0 agar program tidak hang
            println()
            return 0
        }
        if (input.hasNextInt()) {
            val konfirmasi = input.nextInt()
            if (isKonfirmasiValid(konfirmasi)) {
                println()
                return konfirmasi
            }
        } else {
            // Buang token non-angka dan sisa baris (padanan cin.clear() + cin.ignore() C++)
            input.next()
            if (input.hasNextLine()) {
                input.nextLine()
            }
        }
        println(pesanError)
    }
}

// ============================================================================
// FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
// ============================================================================

/**
 * Fungsi Orkestrasi: layaniTransaksiPelanggan
 * Mengelola seluruh alur belanja 1 pelanggan secara mandiri dan terisolasi,
 * lalu mengembalikan (return) nominal tagihan bersih ke main() untuk diakumulasi.
 */
fun layaniTransaksiPelanggan(
    input: Scanner,
    nomorPelanggan: Int,
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    jumlahMaster: Int
): Int {
    // Buffer keranjang lokal: otomatis segar/bersih tiap kali fungsi sesi ini dipanggil
    val maxKeranjang = 50
    val keranjangIndex    = IntArray(maxKeranjang)
    val keranjangQty      = IntArray(maxKeranjang)
    val keranjangSubtotal = IntArray(maxKeranjang)
    var jumlahItem = 0

    val waktuTransaksi = dapatkanWaktuSistem()
    println(">>> MEMULAI TRANSAKSI PELANGGAN KE-$nomorPelanggan <<<")
    println("Waktu Sistem : $waktuTransaksi")
    cetakGarisPemisah('-', 74)

    tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster)

    var tambahBarangLagi = 1
    while (tambahBarangLagi == 1) {
        var pilihanNomor = 0
        var kuantitasBeli = 0

        // 1. Validasi pilihan nomor produk via fungsi predikat isPilihanValid
        while (true) {
            print("Pilih Nomor Barang (1 - $jumlahMaster) : ")
            if (!input.hasNext()) {
                return 0
            }
            if (input.hasNextInt()) {
                pilihanNomor = input.nextInt()
                if (isPilihanValid(pilihanNomor, jumlahMaster)) {
                    break
                }
            } else {
                input.next()
                if (input.hasNextLine()) {
                    input.nextLine()
                }
            }
            println(">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai $jumlahMaster.")
        }

        // 2. Validasi kuantitas beli via fungsi predikat isKuantitasValid
        while (true) {
            print("Masukkan Jumlah Kuantitas Beli : ")
            if (!input.hasNext()) {
                return 0
            }
            if (input.hasNextInt()) {
                kuantitasBeli = input.nextInt()
                if (isKuantitasValid(kuantitasBeli)) {
                    break
                }
            } else {
                input.next()
                if (input.hasNextLine()) {
                    input.nextLine()
                }
            }
            println(">> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!")
        }

        // 3. Hitung subtotal item dan simpan ke keranjang lokal
        val idx = pilihanNomor - 1
        val subtotalItem = hitungSubtotal(harga[idx], kuantitasBeli)
        if (jumlahItem < maxKeranjang) {
            keranjangIndex[jumlahItem]    = idx
            keranjangQty[jumlahItem]      = kuantitasBeli
            keranjangSubtotal[jumlahItem] = subtotalItem
            jumlahItem++
        }

        println(">> Item berhasil ditambahkan: $kuantitasBeli x Rp ${harga[idx]} = Rp $subtotalItem")
        println()

        tambahBarangLagi = bacaKonfirmasi(
            input,
            "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
            ">> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai."
        )
    }

    // Hitung total belanja kotor (baseline dosen belum ada diskon)
    var totalBelanjaKotor = 0
    for (i in 0 until jumlahItem) {
        totalBelanjaKotor += keranjangSubtotal[i]
    }
    val totalTagihanBersih = totalBelanjaKotor

    println("Total Belanja Kotor                             : Rp $totalBelanjaKotor")
    println("TOTAL TAGIHAN BERSIH                            : Rp $totalTagihanBersih")
    cetakGarisPemisah('-', 74)

    // Loop validasi uang pembayaran via fungsi predikat isUangKurang
    var uangPembayaran = 0
    while (true) {
        print("Masukkan Uang Tunai Pembayaran (Rp) : ")
        if (!input.hasNext()) {
            return 0
        }
        if (input.hasNextInt()) {
            uangPembayaran = input.nextInt()
            if (!isUangKurang(totalTagihanBersih, uangPembayaran)) {
                break
            }
            val selisihKurang = totalTagihanBersih - uangPembayaran
            println(">> [PERINGATAN]: Uang pembayaran kurang Rp $selisihKurang! Silakan bayar ulang.")
        } else {
            input.next()
            if (input.hasNextLine()) {
                input.nextLine()
            }
            println(">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!")
        }
    }

    val uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran)
    cetakStrukBelanja(
        nama, harga, keranjangIndex, keranjangQty, keranjangSubtotal,
        jumlahItem, totalTagihanBersih, uangPembayaran, uangKembalian, waktuTransaksi
    )

    return totalTagihanBersih
}

// ============================================================================
// FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
// ============================================================================

fun main() {
    // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
    val jumlahMaster = 4
    val kodeBarang     = arrayOf("BRG09", "BRG12", "BRG01", "BRG16")
    val namaBarang     = arrayOf("Kopi Bubuk Robusta Lampung 250 g", "Mie Instan Goreng Spesial 85 g", "Beras Ramos Pandan Wangi 5 kg", "Pasta Gigi Herbal")
    val kategoriBarang = arrayOf("Minuman", "Makanan Cepat Saji", "Sembako", "Perlengkapan Rumah")
    val hargaBarang    = intArrayOf(22500, 3500, 72500, 12500)
    // System.`in` memakai backtick karena 'in' adalah keyword perulangan milik Kotlin
    val input = Scanner(System.`in`)
    var totalPelanggan = 0
    var totalOmset = 0
    var lanjutKasir: Int

    // 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan
    tampilkanHeaderProgram()
    do {
        totalPelanggan++
        totalOmset += layaniTransaksiPelanggan(input, totalPelanggan, kodeBarang, namaBarang, kategoriBarang, hargaBarang, jumlahMaster)
        lanjutKasir = bacaKonfirmasi(
            input,
            "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
            ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir."
        )
    } while (isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1)

    // 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem())
    tampilkanFooterProgram()
    input.close()
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi 4 data master produk, Scanner stdin, dan akumulator shift.
   - tampilkanHeaderProgram() mencetak identitas pengembang, mahasiswa, dan kelas.
   - Loop do-while menjalankan layaniTransaksiPelanggan() untuk tiap pelanggan:
     menyiapkan keranjang lokal bersih, menampilkan etalase, memvalidasi menu/qty/bayar
     dengan predikat boolean, mencetak struk, lalu mengembalikan total tagihan bersih.
   - Saat kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasi() dan
     tampilkanFooterProgram() menutup shift kasir dengan aman.

2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE KOTLIN VS C++):
   - Top-Level Functions vs Wadah Class (Aturan 13.2 & 13.3):
     Berbeda dengan Java/C# yang memaksa kode masuk ke dalam class, Kotlin
     mengizinkan fungsi dan konstanta ditulis langsung di level file (top-level),
     persis seperti C++. Karena belum ada cetakan entitas bisnis, variabel masih
     berstatus variabel biasa (belum menjadi atribut/property objek) dan fungsi
     masih berstatus subprogram bebas (belum menjadi method milik objek).
   - Pustaka java.util.Scanner & Escaping `in` (Aturan 21):
     Karena Kotlin berjalan di atas JVM, kita dapat memanfaatkan java.util.Scanner.
     Kata kunci 'in' di Kotlin dipakai untuk range/loop (contoh: 1..jumlahMaster),
     sehingga field System.in milik Java harus dibungkus backtick: System.`in`.
   - IntArray vs Array<Int> & Single-Expression Function:
     Kotlin menyediakan IntArray (intArrayOf) yang dikompilasi menjadi primitive int[]
     di JVM agar hemat memori, serta sintaks '= ekspresi' untuk fungsi predikat ringkas.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menulis System.in tanpa backtick (`in`), yang langsung ditolak compiler Kotlin.
   - Menggunakan readln() tanpa readlnOrNull() saat diuji skrip otomatis (EOF), yang
     memicu ReadAfterEOFException ketika aliran stdin ditutup.
   - Menumpuk logika keranjang belanja di dalam fun main() sehingga melanggar batas
     Clean Main Architecture (<= 35 baris non-komentar).
   - Mendeklarasikan array keranjang di level file (global) sehingga sisa belanjaan
     pelanggan pertama terbawa ke pelanggan kedua.
*/
