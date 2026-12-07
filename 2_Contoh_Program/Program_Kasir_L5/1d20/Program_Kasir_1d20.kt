/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi Kotlin
 * Bahasa       : Kotlin (kotlinc-jvm 2.1.0)
 * Target UI    : Jetpack Compose (Android & Desktop Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
 * terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
 * EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
 * 1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
 *    kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
 * 2. Validasi kuantitas pembelian ('while (qtyInput <= 0)') agar kasir tidak
 *    lolos menginput angka nol atau negatif.
 * 3. Validasi pembayaran tunai bertingkat ('while (uangBayar < totalTagihanAkhir)')
 *    untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
 * 4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
 * 5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.
 *
 * PEDAGOGICAL DESIGN: MENGAPA BERALIH KE 'while' LOOP?
 * - 'for' loop cocok ketika jumlah putaran PASTI sejak awal (misal mencetak 4
 *   barang di etalase).
 * - 'while' loop wajib dipakai saat jumlah putaran TIDAK BISA DITEBAK di awal,
 *   seperti berapa kali pelanggan merogoh dompet untuk menambah uang yang kurang
 *   atau berapa jenis barang yang ingin dibeli sebelum menekan 'T'.
 *
 * NAMING CONVENTIONS (KOTLIN CODING CONVENTIONS) & KOMPROMI ATURAN 12:
 * - Menurut Kotlin Coding Conventions (JetBrains):
 *   1) Nama package memakai huruf kecil tanpa garis bawah; nama file/class
 *      memakai 'PascalCase' (seperti 'Program_Kasir_1d20.kt').
 *   2) Variabel lokal ('val'/'var') dan fungsi memakai 'camelCase' (contoh:
 *      'jumlahItemTerpilih', 'totalBelanjaKotor', 'uangBayar').
 *   3) Konstanta memakai 'UPPER_SNAKE_CASE' ('JUMLAH_BARANG', 'MAX_KERANJANG').
 * - Catatan Kompromi Aturan 12 vs 4.3: Variabel identitas template
 *   ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') dideklarasikan memakai 'val' (read-only) dengan gaya
 *   'camelCase' sesuai kontrak template Aturan 12 agar konsisten lintas bahasa
 *   dan mudah diisi mahasiswa saat mengerjakan watermark identitas.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Mirip dengan C++ yang memakai fungsi bebas 'int main()', Kotlin juga
 *   mengizinkan penulisan 'fun main()' langsung di level teratas file TANPA
 *   harus dibungkus class (berbeda dengan Java/C# yang mewajibkan class).
 *   Jadi versi 1d20 ini murni PROSEDURAL di dalam 'fun main()'.
 * - Output terminal 'println(...)' dan 'print(...)' di Kotlin adalah padanan
 *   langsung dari 'cout << ... << endl' dan 'cout << ...' di C++.
 * - Deklarasi variabel di Kotlin memakai 'val' (immutable, mirip 'const' di C++)
 *   atau 'var' (mutable), dengan tipe data yang bisa ditulis eksplisit atau
 *   diinferensi otomatis oleh kompilator.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
 * - Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
 *   BRG01, BRG14) dalam urutan non-sekuensial.
 * - Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya secara mandiri pada tugas praktikum.
 * ============================================================================
 */

import kotlin.system.exitProcess // Baru di 1d20: fungsi standar Kotlin untuk keluar program dengan exit code tertentu (padanan 'return 1' di C++)

fun main() {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    // ========================================================================
    // 'val' (value) berarti nilai tetap/read-only (padanan 'const string' di C++).
    val namaPengembang: String = "Rakhmat Dedi G"
    val namaMahasiswa: String  = "Budi Santoso"
    val npmMahasiswa: String   = "22081010099"
    val kelasMahasiswa: String = "IF-26-PBO"
    val versiProgram: String   = "Versi 1d20"

    // ========================================================================
    // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    // ========================================================================
    // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
    // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
    val JUMLAH_BARANG = 4

    // Array 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
    val katalogBarang: Array<Array<String>> = arrayOf(
        arrayOf("BRG03", "Minyak Goreng Sawit", "Sembako"),
        arrayOf("BRG08", "Susu Kental Manis", "Minuman"),
        arrayOf("BRG01", "Beras Ramos", "Sembako"),
        arrayOf("BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga")
    )

    // IntArray paralel untuk harga satuan barang (lebih efisien di JVM daripada Array<Int>)
    val hargaBarang: IntArray = intArrayOf(
        35000, // Harga BRG03 - Minyak Goreng Sawit
        12500, // Harga BRG08 - Susu Kental Manis
        75000, // Harga BRG01 - Beras Ramos
        19500  // Harga BRG14 - Deterjen Bubuk Bersih
    )

    // ========================================================================
    // 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
    // ========================================================================
    // println() mencetak teks + baris baru (padanan 'cout << ... << endl' di C++)
    println("======================================================================")
    println("WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram")
    println("Praktikum Pemrograman Berorientasi Objek 2026/2027")
    println("----------------------------------------------------------------------")
    println("Pengembang : $namaPengembang")
    println("Kelas      : $kelasMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Nama       : $namaMahasiswa")
    println("======================================================================")
    println()

    // ========================================================================
    // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    // ========================================================================
    // 'for (i in 0 until JUMLAH_BARANG)' setara 'for (int i = 0; i < JUMLAH_BARANG; i++)' di C++.
    println("DAFTAR PRODUK PILIHAN DI ETALASE:")
    println("----------------------------------------------------------------------")
    // padEnd(n) meratakan teks ke kiri dengan spasi kanan (padanan 'left << setw(n)' di C++)
    println(
        "No".padEnd(4) +
            "Kode".padEnd(8) +
            "Nama Produk".padEnd(25) +
            "Kategori".padEnd(15) +
            "Harga Satuan"
    )
    println("----------------------------------------------------------------------")

    for (i in 0 until JUMLAH_BARANG) {
        println(
            (i + 1).toString().padEnd(4) +
                katalogBarang[i][0].padEnd(8) +
                katalogBarang[i][1].padEnd(25) +
                katalogBarang[i][2].padEnd(15) +
                "Rp " + hargaBarang[i]
        )
    }
    println("----------------------------------------------------------------------")
    println("[Info]: $JUMLAH_BARANG Produk berhasil dimuat ke etalase secara otomatis.")
    println()

    // ========================================================================
    // 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
    // ========================================================================
    // Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
    // kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
    val MAX_KERANJANG = 10
    val keranjangPilihan = IntArray(MAX_KERANJANG) // Menyimpan indeks barang (0..JUMLAH_BARANG-1)
    val keranjangQty     = IntArray(MAX_KERANJANG) // Menyimpan kuantitas beli per item
    val subtotalItem     = IntArray(MAX_KERANJANG) // Menyimpan subtotal harga per item

    var jumlahItemTerpilih = 0
    var tambahLagi = 'Y'

    println("--- INPUT TRANSAKSI KERANJANG BELANJA ---")
    while ((tambahLagi == 'Y' || tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG)) {
        // print() tanpa 'ln' menjaga kursor tetap di baris yang sama (padanan 'cout << "..."' tanpa endl)
        print("Pilih Nomor Barang di Etalase (1-$JUMLAH_BARANG) : ")

        // Pengaman stream input: readlnOrNull() mengembalikan null saat EOF (baru di 1d20)
        var rawNomor: String? = readlnOrNull()
        while (rawNomor != null && rawNomor.trim().isEmpty()) {
            rawNomor = readlnOrNull()
        }
        if (rawNomor == null) {
            println("\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.")
            break
        }

        // toIntOrNull() mengonversi teks ke Int secara aman tanpa melempar exception jika user ketik huruf
        val parsedNomor: Int? = rawNomor.trim().toIntOrNull()
        if (parsedNomor == null) {
            println("[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.")
            continue
        }
        val nomorPilihan: Int = parsedNomor

        // Cek apakah nomor barang berada pada rentang etalase yang sah
        if (nomorPilihan in 1..JUMLAH_BARANG) {
            val idx = nomorPilihan - 1 // Konversi 1-based user input ke 0-based index array

            // Validasi Kuantitas Positif via 'while' (Sanity Check)
            // Kondisi diuji di awal: selama qtyInput <= 0, kasir dikunci untuk input ulang
            var qtyInput = 0
            while (qtyInput <= 0) {
                print("Jumlah Beli ${katalogBarang[idx][1]} : ")
                var rawQty: String? = readlnOrNull()
                while (rawQty != null && rawQty.trim().isEmpty()) {
                    rawQty = readlnOrNull()
                }
                if (rawQty == null) {
                    println("\n[Info]: Input berakhir (EOF). Transaksi dihentikan.")
                    exitProcess(1) // Keluar paksa dengan exit code 1 (padanan 'return 1;' di main C++)
                }

                val parsedQty: Int? = rawQty.trim().toIntOrNull()
                if (parsedQty == null) {
                    qtyInput = 0
                    println("[Peringatan]: Kuantitas harus berupa angka bulat positif!")
                    continue
                }
                qtyInput = parsedQty
                if (qtyInput <= 0) {
                    println("[Peringatan]: Kuantitas harus minimal 1!")
                }
            }

            // Simpan transaksi item yang valid ke slot aktif keranjang
            keranjangPilihan[jumlahItemTerpilih] = idx
            keranjangQty[jumlahItemTerpilih] = qtyInput
            jumlahItemTerpilih++

            // Tanya konfirmasi tambah barang jika kapasitas buffer masih tersedia
            if (jumlahItemTerpilih < MAX_KERANJANG) {
                print("Tambah barang belanjaan lagi? (Y/T) : ")
                var rawTambah: String? = readlnOrNull()
                while (rawTambah != null && rawTambah.trim().isEmpty()) {
                    rawTambah = readlnOrNull()
                }
                if (rawTambah == null) {
                    println("\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran.")
                    tambahLagi = 'T'
                } else {
                    tambahLagi = rawTambah.trim()[0]
                }
                println()
            } else {
                println("[Info]: Keranjang belanja telah mencapai batas maksimum ($MAX_KERANJANG item)!")
                tambahLagi = 'T'
            }
        } else {
            println("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.")
        }
    }

    // Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
    if (jumlahItemTerpilih == 0) {
        println("[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan.")
        println("======================================================================")
        println("PROGRAM TRANSAKSI SELESAI ($versiProgram)")
        println("Pengembang     : $namaPengembang")
        println("Kasir Bertugas : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa")
        println("======================================================================")
        return
    }

    println("[Info]: Pengisian keranjang belanja selesai. Total $jumlahItemTerpilih jenis barang dipilih.")
    println()

    // ========================================================================
    // 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
    // ========================================================================
    var totalBelanjaKotor = 0 // Accumulator variable untuk menjumlahkan seluruh subtotal
    for (j in 0 until jumlahItemTerpilih) {
        val idx = keranjangPilihan[j]
        subtotalItem[j] = hargaBarang[idx] * keranjangQty[j]
        totalBelanjaKotor += subtotalItem[j]
    }

    // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
    var diskonBelanja = 0
    if (totalBelanjaKotor >= 100000) {
        // .toInt() di Kotlin setara 'static_cast<int>(...)' di C++
        diskonBelanja = (totalBelanjaKotor * 0.05 + 0.5).toInt()
    }
    val totalTagihanAkhir = totalBelanjaKotor - diskonBelanja

    // ========================================================================
    // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
    // ========================================================================
    println("======================================================================")
    println("Total Tagihan Kotor   : Rp $totalBelanjaKotor")
    println("Potongan Diskon (5%)  : Rp $diskonBelanja")
    println("Total Tagihan Akhir   : Rp $totalTagihanAkhir")
    println("======================================================================")

    var uangBayar = 0
    var inputBayarValid = false
    while (!inputBayarValid) {
        print("Masukkan Uang Tunai   : Rp ")
        var rawBayar: String? = readlnOrNull()
        while (rawBayar != null && rawBayar.trim().isEmpty()) {
            rawBayar = readlnOrNull()
        }
        if (rawBayar == null) {
            println("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.")
            exitProcess(1)
        }
        val parsedBayar: Int? = rawBayar.trim().toIntOrNull()
        if (parsedBayar != null) {
            uangBayar = parsedBayar
            inputBayarValid = true
        } else {
            println("[Peringatan]: Nominal uang tunai harus berupa angka!")
        }
    }

    // Selama uang tunai masih kurang dari total tagihan, tolak penyelesaian & tagih ulang
    while (uangBayar < totalTagihanAkhir) {
        val kekurangan = totalTagihanAkhir - uangBayar
        println("[Peringatan]: Uang pembayaran kurang Rp $kekurangan! Total tagihan: Rp $totalTagihanAkhir.")
        print("Silakan masukkan nominal uang yang mencukupi: Rp ")

        var rawBayarUlang: String? = readlnOrNull()
        while (rawBayarUlang != null && rawBayarUlang.trim().isEmpty()) {
            rawBayarUlang = readlnOrNull()
        }
        if (rawBayarUlang == null) {
            println("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.")
            exitProcess(1)
        }
        val parsedBayarUlang: Int? = rawBayarUlang.trim().toIntOrNull()
        if (parsedBayarUlang != null) {
            uangBayar = parsedBayarUlang
        } else {
            uangBayar = 0
            println("[Peringatan]: Nominal uang tunai harus berupa angka!")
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
    println(
        "No".padEnd(4) +
            "Nama Produk".padEnd(25) +
            "Harga Satuan".padEnd(15) +
            "Qty".padEnd(6) +
            "Subtotal"
    )
    println("----------------------------------------------------------------------")

    for (j in 0 until jumlahItemTerpilih) {
        val idx = keranjangPilihan[j]
        println(
            (j + 1).toString().padEnd(4) +
                katalogBarang[idx][1].padEnd(25) +
                ("Rp " + hargaBarang[idx].toString().padEnd(12)) +
                keranjangQty[j].toString().padEnd(6) +
                "Rp " + subtotalItem[j]
        )
    }

    println("----------------------------------------------------------------------")
    println("Total Belanja Kotor".padEnd(29) + ": Rp $totalBelanjaKotor")
    println("Diskon Belanja (5%)".padEnd(29) + ": Rp $diskonBelanja")
    println("Total Tagihan Akhir".padEnd(29) + ": Rp $totalTagihanAkhir")
    println("----------------------------------------------------------------------")
    println("Uang Tunai Diserahkan".padEnd(29) + ": Rp $uangBayar")
    println("Uang Kembalian".padEnd(29) + ": Rp $uangKembalian")
    println("======================================================================")
    println()

    // ========================================================================
    // 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
    // ========================================================================
    println("======================================================================")
    println("PROGRAM TRANSAKSI SELESAI ($versiProgram)")
    println("Terima kasih telah berbelanja di Warung Makmur Jaya!")
    println("Pengembang     : $namaPengembang")
    println("Kasir Bertugas : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa")
    println("======================================================================")
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
 *    [Inisialisasi Identitas & 4 Master Produk]
 *      -> [Cetak Header & Etalase via 'for']
 *      -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
 *           |-- [Validasi Nomor Barang 1..4]
 *           '-- [Loop Validasi Kuantitas 'while (qtyInput <= 0)']
 *      -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
 *      -> [Loop Validasi Pembayaran 'while (uangBayar < totalTagihanAkhir)']
 *      -> [Cetak Struk Belanja via 'for' (sebanyak jumlahItemTerpilih)]
 *      -> [Cetak Footer Identitas & Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU VERSI 1d20 (ATURAN 21):
 *    - 'readlnOrNull()' & 'toIntOrNull()' (Null-Safety Kotlin):
 *      Di C++, ketika 'cin >> int' gagal membaca huruf, stream masuk ke mode
 *      error ('failbit') yang harus direset manual dengan 'cin.clear()' dan
 *      'cin.ignore()'. Kotlin memisahkan bacaan teks mentah dan konversi angka:
 *      1) 'readlnOrNull()' membaca satu baris String, atau mengembalikan 'null'
 *         saat stream berakhir (EOF) sehingga aman tanpa melempar exception.
 *      2) 'toIntOrNull()' mencoba mengonversi teks menjadi 'Int?'; jika pengguna
 *         mengetik huruf, hasilnya cukup 'null' tanpa crash (NumberFormatException).
 *    - 'kotlin.system.exitProcess(1)':
 *      Di C++, fungsi 'main()' bertipe 'int' sehingga cukup memakai 'return 1;'.
 *      Di Kotlin, 'fun main()' bertipe 'Unit' (setara 'void'), sehingga untuk
 *      menghentikan program dengan status error (exit code 1) digunakan fungsi
 *      bawaan 'exitProcess(1)'.
 *    - 'padEnd(n)' vs Sticky Manipulator C++:
 *      C++ memakai 'left << setw(n)' pada stream 'cout' yang menempel terus
 *      (sticky). Di Kotlin, fungsi ekstensi 'String.padEnd(n)' hanya memformat
 *      satu string saja sehingga tidak pernah membocorkan state perataan.
 *    - Transisi Terminologi Prosedural vs PBO (Aturan 13):
 *      Pada Versi 1d20 ini, seluruh data masih berbentuk variabel/array lokal
 *      di dalam fungsi prosedural 'main()'. Nantinya di Versi 3a, data tersebut
 *      akan dibungkus menjadi Atribut/Property dan fungsinya menjadi Method di
 *      dalam Class domain.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai 'readln()' (tanpa 'OrNull') lalu program dijalankan lewat pipe
 *      atau EOF: 'readln()' akan crash melempar 'RuntimeException' saat EOF,
 *      sedangkan 'readlnOrNull()' memungkinkan penanganan EOF secara elegan.
 *    - Lupa memakai '.trim()' sebelum '.toIntOrNull()': spasi tak sengaja di
 *      ujung angka (misal "2 ") akan menyebabkan 'toIntOrNull()' mengembalikan
 *      'null'.
 *    - Mengubah variabel 'val' di dalam loop 'while': nilai yang berubah tiap
 *      putaran seperti 'qtyInput', 'uangBayar', dan 'tambahLagi' WAJIB memakai
 *      kata kunci 'var', bukan 'val'.
 * ============================================================================
 */
