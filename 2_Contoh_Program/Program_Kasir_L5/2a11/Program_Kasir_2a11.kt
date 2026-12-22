/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi Kotlin
 * Bahasa       : Kotlin 2.1.0 (Komparasi Baseline C++)
 * Target UI    : Jetpack Compose (Aplikasi Android Modern & Desktop Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a11:
 * Melanjutkan Versi 2a10 (prosedur dekoratif tanpa parameter), pada Versi 2a11
 * kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
 * 1. Prosedur Dinamis 'cetakGarisPemisah(karakter: Char = '=', panjang: Int = 65)':
 *    Tidak lagi kaku 65 karakter; pemanggil bisa menentukan simbol dan panjang
 *    garis secara fleksibel lewat Default Parameter Value ala C++.
 * 2. Prosedur Berparameter Data 'tampilkanEtalase(...)':
 *    Blok perulangan pencetakan daftar produk dipindahkan keluar dari 'main()'
 *    ke prosedur terisolasi yang menerima 4 array paralel secara langsung.
 * 3. Prosedur Header & Footer Berparameter Identitas:
 *    'tampilkanHeaderProgram(...)' dan 'tampilkanFooterProgram(...)' menerima
 *    data identitas pengembang, versi, serta watermark biodata mahasiswa.
 * 4. Arsitektur Multi-Session POS & Clean Main:
 *    Fungsi 'main()' kini lebih ramping karena logika tampilan etalase sudah
 *    didelegasikan ke prosedur berparameter. Pencetakan nota struk sengaja
 *    masih diletakkan di 'main()' sebagai baseline pembanding bagi mahasiswa.
 *
 * Naming Conventions (Kotlin Official Coding Conventions - Aturan 4.3):
 * - Nama File Sumber     : 'PascalCase' / mengikuti konvensi proyek kasus,
 *                          contoh: Program_Kasir_2a11.kt.
 * - Fungsi / Prosedur    : 'camelCase' diawali kata kerja (verb),
 *                          contoh: cetakGarisPemisah(), tampilkanEtalase().
 * - Variabel & Parameter : 'camelCase' deskriptif ('val' untuk nilai tetap,
 *                          'var' untuk nilai berubah), contoh: totalTagihanAkhir.
 * - Konstanta Kompilasi  : 'UPPER_SNAKE_CASE' memakai 'const val' di top-level,
 *                          contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * *Catatan Kompromi Aturan 12: 5 variabel identitas template (namaPengembang,
 *  namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) memakai
 *  'camelCase' agar seragam di seluruh 9 bahasa pemrograman.*
 *
 * JEMBATAN PEMAHAMAN KOTLIN vs C++ (ATURAN 13):
 * 1. Top-Level Functions (Tanpa Pembungkus Class):
 *    Mirip dengan C++, Kotlin TIDAK memaksa fungsi 'main()' maupun prosedur
 *    pembantu dibungkus di dalam 'class'! Kita cukup menulis 'fun main()' dan
 *    prosedur lain langsung di tingkat teratas file (top-level). Di versi 2a11
 *    ini kita masih murni memakai pendekatan prosedural (BELUM OOP).
 * 2. Padanan Perintah I/O, Tipe Data, & Array:
 *    - 'println()' / 'print()' di Kotlin = 'cout <<' di C++.
 *    - 'readlnOrNull()' di Kotlin = pembacaan baris dari 'cin' di C++.
 *    - 'Unit' (tidak ditulis eksplisit) di Kotlin = tipe kembalian 'void' C++.
 *    - 'val' = variabel read-only (mirip 'const' C++), 'var' = variabel mutable.
 *    - 'Array<String>' & 'IntArray' di Kotlin otomatis membawa properti '.size',
 *      sehingga kita TIDAK butuh parameter 'jumlahMaster' seperti di C++
 *      (yang mengalami array-to-pointer decay).
 * 3. Default Parameters & String Template:
 *    Sama seperti C++, Kotlin mendukung nilai default langsung di parameter
 *    fungsi ('karakter: Char = '=''). Untuk menggabung teks, Kotlin punya
 *    String Template '$variabel' yang lebih ringkas daripada '<<' berantai.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh program dosen ini murni berupa baseline kasir netral:
 * - Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
 *   BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
 *   BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
 * - Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
 *   dan dilengkapi sendiri oleh mahasiswa.
 *
 * TUGAS MAHASISWA (RINGKASAN):
 * 1. Perluas master etalase menjadi tepat 10 barang acak dari 20 produk master.
 * 2. Lengkapi 2 atribut yang hilang (stok bertipe Int & satuan bertipe String
 *    dengan akhiran NPM masing-masing).
 * 3. Perbarui prosedur etalase menjadi 7 kolom, pindahkan pencetakan struk ke
 *    prosedur berparameter mandiri, serta lengkapi prosedur audit stok kritis
 *    dan reset keranjang sesuai modul soal Versi 2a11.
 * 4. Terapkan skema diskon NPM (5% ganjil / 10% genap jika total >= Rp 100.000).
 * 5. Isi variabel identitas template pada Header & Footer terminal.
 * ============================================================================
 */

import kotlin.system.exitProcess // Aturan 21: Menghentikan program dengan exit code tertentu (padanan return 1 di main C++)

// Konstanta compile-time di level paket (Aturan 4.3: UPPER_SNAKE_CASE)
const val JUMLAH_MASTER = 4
const val MAX_KERANJANG = 10

// ============================================================================
// DEKLARASI PROSEDUR BERPARAMETER DOSEN (TOP-LEVEL FUNCTIONS)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas dengan simbol dan panjang kustom.
 * Sama seperti C++, Kotlin mendukung Default Arguments langsung pada parameter.
 */
fun cetakGarisPemisah(karakter: Char = '=', panjang: Int = 65) {
    // Aturan 21: 'String.repeat()' mengulang karakter sebanyak 'panjang' tanpa loop manual
    println(karakter.toString().repeat(panjang))
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
 * Parameter di Kotlin bersifat read-only ('val' secara otomatis), sehingga aman
 * dari perubahan tak sengaja di dalam tubuh fungsi (mirip 'const string&' C++).
 */
fun tampilkanHeaderProgram(
    namaPengembang: String,
    namaMahasiswa: String,
    npmMahasiswa: String,
    kelasMahasiswa: String,
    versiProgram: String
) {
    cetakGarisPemisah('=', 75)
    println("             SISTEM KASIR WARUNG MAKMUR JAYA ($versiProgram)")
    println("     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)")
    cetakGarisPemisah('=', 75)
    // Watermark Identitas Template (Aturan 12)
    println("Pengembang : $namaPengembang")
    println("Versi      : $versiProgram")
    println("Kelas      : $kelasMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Mahasiswa  : $namaMahasiswa")
    println("Status     : Baseline Master V2a11 (Prosedural Menuju PBO)")
    cetakGarisPemisah('-', 75)
    println()
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak daftar inventaris produk 5 kolom dengan menerima array paralel.
 * Bandingkan dengan C++: Kotlin memakai 'kode.indices' (rentang 0..kode.size-1)
 * dan tidak memerlukan parameter tambahan 'jumlahMaster'.
 */
fun tampilkanEtalase(
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray
) {
    println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    // Aturan 21: 'padEnd(n)' (rata kiri) & 'padStart(n)' (rata kanan) adalah
    // padanan bawaan Kotlin untuk 'left << setw(n)' dan 'right << setw(n)' di C++.
    println(
        "No".padEnd(4) +
            "Kode".padEnd(10) +
            "Nama Barang".padEnd(26) +
            "Kategori".padEnd(16) +
            "Harga Satuan".padStart(15)
    )
    cetakGarisPemisah('-', 75)

    for (i in kode.indices) {
        println(
            (i + 1).toString().padEnd(4) +
                kode[i].padEnd(10) +
                nama[i].padEnd(26) +
                kategori[i].padEnd(16) +
                "Rp ".padStart(8) +
                harga[i].toString().padEnd(7)
        )
    }

    cetakGarisPemisah('-', 75)
}

/**
 * Prosedur 4: tampilkanFooterProgram
 * Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
 */
fun tampilkanFooterProgram(
    namaPengembang: String,
    namaMahasiswa: String,
    npmMahasiswa: String,
    kelasMahasiswa: String,
    versiProgram: String
) {
    println()
    cetakGarisPemisah('=', 75)
    println("                  TERIMA KASIH ATAS KUNJUNGAN ANDA")
    println("             Barang yang sudah dibeli tidak dapat ditukar")
    println("            kecuali ada perjanjian retur maksimal 1x24 jam")
    println("                dengan menyertakan struk transaksi sah.")
    cetakGarisPemisah('=', 75)
    println("Pengembang   : $namaPengembang ($versiProgram)")
    println("Mahasiswa    : $namaMahasiswa (NPM: $npmMahasiswa)")
    println("Kelas        : $kelasMahasiswa")
    println("Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan")
    cetakGarisPemisah('=', 75)
}

/**
 * Fungsi Utilitas Input: bacaAngkaOrExit
 * Meniru perilaku 'cin >> target' + 'cin.ignore()' di C++:
 * membaca token bilangan bulat dari baris input, membuang sisa baris jika bukan
 * angka bulat, serta langsung keluar dengan exitProcess(1) saat EOF.
 */
fun bacaAngkaOrExit(tokenBuffer: ArrayDeque<String>): Int {
    while (true) {
        while (tokenBuffer.isEmpty()) {
            // Aturan 21: 'readlnOrNull()' mengembalikan null saat aliran input habis (EOF)
            val baris = readlnOrNull() ?: exitProcess(1)
            val potongan = baris.split(' ', '\t', '\r').filter { it.isNotEmpty() }
            tokenBuffer.addAll(potongan)
        }

        val token = tokenBuffer.removeFirst()
        // Aturan 21: 'toIntOrNull()' mengubah teks ke Int secara aman tanpa melempar exception
        val angka = token.toIntOrNull()
        if (angka != null) {
            return angka
        }

        // Kosongkan sisa token di baris yang sama (padanan cin.ignore sampai '\n')
        tokenBuffer.clear()
        print("[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ")
    }
}

// ============================================================================
// FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
// ============================================================================
fun main() {
    // Penyangga token input untuk meniru aliran 'cin >>' secara presisi
    val tokenBuffer = ArrayDeque<String>()

    // ====================================================================
    // 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
    // ====================================================================
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 2a11"

    // Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
    // 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
    // 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
    // 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
    // 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
    // *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
    val kodeBarang = arrayOf("BRG08", "BRG01", "BRG18", "BRG15")
    val namaBarang = arrayOf(
        "Susu Kental Manis",
        "Beras Ramos 5kg",
        "Garam Dapur Beryodium",
        "Pewangi Pakaian Segar"
    )
    val kategoriBarang = arrayOf("Minuman", "Sembako", "Bumbu Dapur", "Perlengkapan")
    val hargaBarang    = intArrayOf(12500, 75000, 4000, 16000)

    // Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
    val namaKasir      = namaPengembang
    val waktuTransaksi = "2026-11-09 10:30:00"

    // Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
    var totalPelangganShift = 0
    var totalOmsetShift     = 0

    // Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)

    // ====================================================================
    // 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // ====================================================================
    var lanjutSesi = 0

    do {
        // Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
        val keranjangIndexBarang = IntArray(MAX_KERANJANG)
        val keranjangQty         = IntArray(MAX_KERANJANG)
        val keranjangSubtotal    = IntArray(MAX_KERANJANG)
        var jumlahItemKeranjang  = 0

        println(">>> MEMULAI TRANSAKSI PELANGGAN KE-${totalPelangganShift + 1} <<<")
        println("Waktu Sistem : $waktuTransaksi")
        cetakGarisPemisah('-', 75)

        // Panggil Prosedur Berparameter: kirim array paralel ke tampilkanEtalase()
        tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang)

        // Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
        var lanjutBelanja = 1
        while (lanjutBelanja == 1) {
            if (jumlahItemKeranjang >= MAX_KERANJANG) {
                println("[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal $MAX_KERANJANG item)!")
                break
            }

            print("\nPilih Nomor Barang (1 - $JUMLAH_MASTER) : ")
            var nomorPilihan = bacaAngkaOrExit(tokenBuffer)

            // Menu Guarding: tolak pilihan di luar 1..JUMLAH_MASTER
            while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                print("[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai $JUMLAH_MASTER : ")
                nomorPilihan = bacaAngkaOrExit(tokenBuffer)
            }

            val indexDipilih = nomorPilihan - 1
            print("Masukkan Jumlah Kuantitas Beli : ")
            var qtyBeli = bacaAngkaOrExit(tokenBuffer)

            // Validasi Kuantitas Positif (>= 1)
            while (qtyBeli <= 0) {
                print("[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ")
                qtyBeli = bacaAngkaOrExit(tokenBuffer)
            }

            // Simpan entri ke array keranjang
            val subtotalItem = hargaBarang[indexDipilih] * qtyBeli
            keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih
            keranjangQty[jumlahItemKeranjang]         = qtyBeli
            keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem
            jumlahItemKeranjang++

            println("-> Berhasil ditambahkan: ${namaBarang[indexDipilih]} ($qtyBeli unit) = Rp $subtotalItem")

            // Konfirmasi tambah item lagi
            print("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ")
            lanjutBelanja = bacaAngkaOrExit(tokenBuffer)

            while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                print("[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ")
                lanjutBelanja = bacaAngkaOrExit(tokenBuffer)
            }
        }

        // Kalkulasi Total Belanja & Ringkasan Pembayaran
        var totalBelanjaKotor = 0
        for (i in 0 until jumlahItemKeranjang) {
            totalBelanjaKotor += keranjangSubtotal[i]
        }

        // Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
        val diskonBelanja     = 0
        val totalTagihanAkhir = totalBelanjaKotor - diskonBelanja

        println()
        cetakGarisPemisah('=', 75)
        println("RINGKASAN PEMBAYARAN KONSUMEN")
        cetakGarisPemisah('-', 75)
        println("Total Belanja Kotor".padEnd(28) + ": Rp $totalBelanjaKotor")
        println("Diskon Belanja".padEnd(28)      + ": Rp $diskonBelanja")
        println("Total Tagihan Akhir".padEnd(28) + ": Rp $totalTagihanAkhir")
        cetakGarisPemisah('-', 75)

        // Pembayaran Tunai & Validasi Underpayment
        print("Masukkan Uang Pembayaran Tunai : Rp ")
        var uangBayar = bacaAngkaOrExit(tokenBuffer)

        while (uangBayar < totalTagihanAkhir) {
            val selisihKurang = totalTagihanAkhir - uangBayar
            println("[Peringatan]: Uang pembayaran kurang sebesar Rp $selisihKurang!")
            print("Masukkan kembali uang tunai yang mencukupi : Rp ")
            uangBayar = bacaAngkaOrExit(tokenBuffer)
        }

        val uangKembalian = uangBayar - totalTagihanAkhir
        println("Uang Kembalian Konsumen          : Rp $uangKembalian")
        println()

        // Cetak Nota Struk Belanja (baseline masih di main sebagai pembanding)
        cetakGarisPemisah('=', 75)
        println("                           WARUNG MAKMUR JAYA")
        println("                      NOTA RESMI PENJUALAN RITEL")
        println("Waktu Transaksi : $waktuTransaksi")
        println("Kasir Bertugas  : $namaKasir")
        cetakGarisPemisah('-', 75)
        println(
            "No".padEnd(4) +
                "Nama Barang".padEnd(26) +
                "Qty".padEnd(8) +
                "Harga".padStart(14) +
                "Subtotal".padStart(18)
        )
        cetakGarisPemisah('-', 75)

        for (i in 0 until jumlahItemKeranjang) {
            val idx = keranjangIndexBarang[i]
            println(
                (i + 1).toString().padEnd(4) +
                    namaBarang[idx].padEnd(26) +
                    keranjangQty[i].toString().padEnd(8) +
                    "Rp ".padStart(7) +
                    hargaBarang[idx].toString().padEnd(7) +
                    "Rp ".padStart(7) +
                    keranjangSubtotal[i].toString().padEnd(11)
            )
        }
        cetakGarisPemisah('-', 75)
        println("Total Tagihan Akhir".padEnd(38)   + ": Rp $totalTagihanAkhir")
        println("Uang Pembayaran Tunai".padEnd(38) + ": Rp $uangBayar")
        println("Uang Kembalian".padEnd(38)        + ": Rp $uangKembalian")
        cetakGarisPemisah('=', 75)
        println()

        // Akumulasi Statistik Shift Kasir
        totalPelangganShift++
        totalOmsetShift += totalTagihanAkhir

        // Konfirmasi Pelanggan Berikutnya
        print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ")
        lanjutSesi = bacaAngkaOrExit(tokenBuffer)

        while (lanjutSesi != 1 && lanjutSesi != 0) {
            print("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ")
            lanjutSesi = bacaAngkaOrExit(tokenBuffer)
        }
        println()

    } while (lanjutSesi == 1)

    // ====================================================================
    // 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
    // ====================================================================
    cetakGarisPemisah('=', 75)
    println("                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR")
    println("                            WARUNG MAKMUR JAYA")
    println("                       Penanggung Jawab : $namaKasir")
    println("                       Waktu Penutupan  : $waktuTransaksi")
    cetakGarisPemisah('=', 75)
    println("Jumlah Pelanggan Dilayani".padEnd(28) + ": $totalPelangganShift Transaksi")
    println("Total Omset Penjualan".padEnd(28)     + ": Rp $totalOmsetShift")
    println("Status Operasional Kasir".padEnd(28)  + ": SHIFT SELESAI (KASIR RESMI DITUTUP)")
    cetakGarisPemisah('=', 75)

    // Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *      -> [Inisialisasi Token Buffer, Identitas Aturan 12, & 4 Data Master Paralel]
 *      -> [Panggil tampilkanHeaderProgram(...)]
 *      -> [do { Reset Buffer Keranjang -> Panggil tampilkanEtalase(...)
 *               -> Loop Input Item & Menu Guarding -> Kalkulasi Total
 *               -> Validasi Pembayaran Tunai -> Cetak Nota Struk
 *               -> Akumulasi Shift -> Cek lanjutSesi == 1 }]
 *      -> [Cetak Laporan Rekapitulasi Shift Harian]
 *      -> [Panggil tampilkanFooterProgram(...)]
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & MEKANISME RUNTIME KOTLIN vs C++ (ATURAN 21 & 13):
 *    - kotlin.system.exitProcess(1) :
 *      Di C++, fungsi 'main()' bertipe 'int' sehingga cukup menulis 'return 1;'
 *      untuk menandai keluar dengan error. Di Kotlin, 'main()' bertipe 'Unit'
 *      (sepadan 'void'), sehingga penghentian proses dengan kode status 1
 *      dilakukan melalui 'exitProcess(1)'.
 *    - readlnOrNull() & toIntOrNull() (Null-Safety Kotlin) :
 *      Berbeda dari C++ yang memodifikasi flag state pada objek 'cin', Kotlin
 *      memakai sistem tipe Nullable ('String?' dan 'Int?'). Operator Elvis
 *      '?:' menangani kasus EOF secara elegan dalam satu baris ekspresi aman.
 *    - padEnd() / padStart() vs <iomanip> C++ :
 *      C++ memakai manipulator stream persisten ('left', 'right', 'setfill')
 *      yang wajib direset manual agar tidak bocor ke baris berikutnya. Kotlin
 *      memformat langsung pada instance String ('padEnd'/'padStart'), jadi
 *      sama sekali bebas risiko kebocoran state antar sesi transaksi!
 *    - Array<String> vs IntArray (Optimasi Memori JVM) :
 *      'IntArray' di Kotlin dikompilasi menjadi array primitif 'int[]' di JVM
 *      (hemat RAM tanpa boxing ke objek Integer), sedangkan 'Array<String>'
 *      menyimpan referensi teks. Keduanya memiliki properti '.size' bawaan.
 *
 * 3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
 *    - Saat ini 4 atribut produk masih terpisah menjadi 4 array paralel
 *      (kodeBarang, namaBarang, kategoriBarang, hargaBarang) dan prosedur
 *      'tampilkanEtalase()' harus menerima keempat argumen tersebut.
 *    - Pada seri 3a nanti, data dan perilaku tersebut akan disatukan menjadi
 *      objek terstruktur, sehingga daftar argumen panjang tidak lagi diperlukan.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai 'val' untuk variabel penghitung/akumulator yang nilainya berubah
 *      (seperti 'totalPelangganShift' atau 'lanjutSesi') -> error kompilasi;
 *      gunakan 'var' untuk variabel dinamis dan 'val' untuk data tetap.
 *    - Memakai 'readln()' tanpa 'OrNull' saat pengujian otomatis berbasis file/pipe:
 *      ketika EOF tercapai, 'readln()' melempar 'ReadAfterEOFException' bukan
 *      keluar dengan status rapi.
 *    - Lupa mereset 'jumlahItemKeranjang = 0' di awal perulangan 'do-while',
 *      menyebabkan keranjang pelanggan ke-1 terbawa ke pelanggan ke-2.
 *    - Memanggil prosedur tanpa memperhatikan urutan dan tipe parameter formal.
 * ============================================================================
 */
