/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi Kotlin
 * Bahasa       : Kotlin (JVM 2.1.0 / Modern Android & Multiplatform Development)
 * Target UI    : Jetpack Compose (Aplikasi Kasir Mobile & Desktop Modern)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
 * dengan memisahkan Prosedur (Unit) dan Fungsi Berpenilai Kembali (return value) serta
 * pembangkit waktu sistem secara otomatis:
 * 1. Pemisahan Prosedur (Unit) vs Fungsi Berpenilai Kembali (return value):
 *    - Prosedur (di Kotlin bertipe kembalian Unit yang boleh tidak ditulis) dipakai
 *      untuk aksi tampilan: tampilkanHeaderProgram(), cetakGarisPemisah(),
 *      tampilkanEtalase(), cetakLaporanRekapitulasi(), dan tampilkanFooterProgram().
 *    - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
 *      a. hitungSubtotal(harga: Int, kuantitas: Int): Int
 *      b. hitungKembalian(totalTagihan: Int, uangBayar: Int): Int
 *      c. dapatkanWaktuSistem(): String (format Indonesia: dd-MM-yyyy HH:mm:ss)
 * 2. Clean Main Orchestrator:
 *    Fungsi main() tidak lagi menghitung perkalian/pengurangan nominal secara terbuka,
 *    melainkan mendelegasikannya ke fungsi modular dan mengorkestrasi sesi multi-pelanggan.
 * 3. Klarifikasi Paradigma vs C++ (Aturan 13):
 *    - Sama persis seperti C++, Kotlin mengizinkan deklarasi fungsi dan prosedur
 *      secara langsung di level teratas (top-level functions) TANPA pembungkus class!
 *      Ini berbeda dengan Java/C# yang memaksa membungkus subprogram di dalam class.
 *    - Pada versi 2a20 kita BELUM menerapkan PBO (belum membuat class maupun objek).
 *      Variabel lokal kelak berevolusi menjadi Property dan fungsi bebas kelak menjadi
 *      Method saat memasuki Seri 3a.
 *
 * STANDAR PENAMAAN INTERNASIONAL (JETBRAINS KOTLIN CODING CONVENTIONS - NAMING CONVENTIONS):
 * 1. Fungsi & Prosedur : camelCase diawali kata kerja (verb), contoh: hitungSubtotal().
 * 2. Variabel & Param : camelCase deskriptif dengan val (immutable) / var (mutable).
 * 3. Konstanta Top-Level / Tetap: UPPER_SNAKE_CASE untuk konstanta jumlah batas,
 *    contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * 4. Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs 4.3):
 *    Variabel identitas Aturan 12 (namaPengembang, namaMahasiswa, npmMahasiswa,
 *    kelasMahasiswa, versiProgram) sengaja memakai gaya camelCase (bukan
 *    UPPER_SNAKE_CASE) agar seragam dengan template identitas lintas bahasa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
 *   BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
 *   BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
 * - Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
 *   dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
 * - Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
 *   prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
 * ============================================================================
 */

import java.time.LocalDateTime // Pustaka waktu lokal JVM modern (padanan <ctime> pada C++)
import java.time.format.DateTimeFormatter // Pemformat pola tanggal/jam dd-MM-yyyy HH:mm:ss secara aman
import kotlin.system.exitProcess // Fungsi resmi Kotlin untuk mengakhiri proses dengan exit code non-nol saat error fatal

// ============================================================================
// DEKLARASI PROSEDUR MODULAR (UNIT - EFEK SAMPING TAMPILAN)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas antarmuka secara dinamis agar kode tetap ringkas (DRY).
 * Komparasi C++: Seperti C++, Kotlin mendukung default parameter (karakter: Char = '='),
 * dan tipe kembalian 'Unit' adalah padanan 'void' yang tidak perlu ditulis eksplisit.
 */
fun cetakGarisPemisah(karakter: Char = '=', panjang: Int = 75) {
    // karakter.toString().repeat(panjang) mengulang karakter tanpa loop for manual
    println(karakter.toString().repeat(panjang))
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
 * Komparasi C++: println("...") di Kotlin adalah padanan langsung dari std::cout << "..." << std::endl.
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
    println("    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem")
    cetakGarisPemisah('=', 75)
    println("Pengembang : $namaPengembang")
    println("Kelas      : $kelasMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Nama       : $namaMahasiswa")
    println("Status     : Baseline Dosen $versiProgram (Prosedural Modular)")
    cetakGarisPemisah('-', 75)
    println()
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
 * Komparasi C++: Array Kotlin ('Array<String>', 'IntArray') menyimpan ukuran di '.size'
 * dan tidak mengalami pointer decay seperti array C++, namun 'jumlahMaster' tetap dikirim
 * agar struktur parameter selaras dengan baseline C++.
 */
fun tampilkanEtalase(
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    jumlahMaster: Int
) {
    println("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    // padEnd() = rata kiri (padanan left + setw di C++), padStart() = rata kanan (right + setw)
    println(
        "No".padEnd(4) +
        "Kode".padEnd(10) +
        "Nama Barang".padEnd(26) +
        "Kategori".padEnd(16) +
        "Harga Satuan".padStart(14)
    )
    cetakGarisPemisah('-', 75)

    for (i in 0 until jumlahMaster) {
        println(
            (i + 1).toString().padEnd(4) +
            kode[i].padEnd(10) +
            nama[i].padEnd(26) +
            kategori[i].padEnd(16) +
            "Rp ".padStart(6) +
            harga[i].toString().padStart(8)
        )
    }
    cetakGarisPemisah('-', 75)
}

/**
 * Prosedur 4: cetakLaporanRekapitulasi
 * Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
 */
fun cetakLaporanRekapitulasi(
    namaPengembang: String,
    waktuPenutupan: String,
    totalPelangganShift: Int,
    totalOmsetShift: Int
) {
    cetakGarisPemisah('=', 75)
    println("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR")
    println("                         WARUNG MAKMUR JAYA")
    cetakGarisPemisah('-', 75)
    println("Penanggung Jawab Kasir".padEnd(28) + ": $namaPengembang")
    println("Waktu Penutupan Shift".padEnd(28) + ": $waktuPenutupan")
    println("Jumlah Pelanggan Dilayani".padEnd(28) + ": $totalPelangganShift Transaksi")
    println("Total Omset Penjualan".padEnd(28) + ": Rp $totalOmsetShift")
    println("Status Operasional Kasir".padEnd(28) + ": SHIFT SELESAI (KASIR RESMI DITUTUP)")
    cetakGarisPemisah('=', 75)
}

/**
 * Prosedur 5: tampilkanFooterProgram
 * Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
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
    println("               TERIMA KASIH ATAS KUNJUNGAN ANDA")
    println("          Barang yang sudah dibeli dapat ditukar dalam")
    println("             waktu maksimal 1x24 jam dengan struk sah.")
    cetakGarisPemisah('-', 75)
    println("Pengembang : $namaPengembang")
    println("Kelas      : $kelasMahasiswa")
    println("NPM        : $npmMahasiswa")
    println("Nama       : $namaMahasiswa")
    println("Versi      : $versiProgram (Sesi Kasir Berakhir Aman)")
    cetakGarisPemisah('=', 75)
}

// ============================================================================
// DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal (Pure Function)
 * Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
 */
fun hitungSubtotal(harga: Int, kuantitas: Int): Int {
    return harga * kuantitas
}

/**
 * Fungsi 2: hitungKembalian (Pure Function)
 * Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
 */
fun hitungKembalian(totalTagihan: Int, uangBayar: Int): Int {
    return uangBayar - totalTagihan
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Membaca jam sistem komputer dan memformatnya ke pola Indonesia: dd-MM-yyyy HH:mm:ss.
 */
fun dapatkanWaktuSistem(): String {
    val waktuSekarang = LocalDateTime.now()
    val pemformat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
    return waktuSekarang.format(pemformat)
}

/**
 * Fungsi Pembantu: bacaAngka
 * Membaca token bilangan bulat dari terminal (mendukung input per baris maupun per spasi
 * layaknya std::cin >> di C++). Jika aliran input berakhir (EOF) atau tidak valid,
 * program berhenti aman dengan kode status 1 via exitProcess(1).
 */
fun bacaAngka(bufferToken: ArrayDeque<String>): Int {
    while (bufferToken.isEmpty()) {
        val baris = readlnOrNull()
        if (baris == null) {
            System.err.println("[Error Fatal]: Aliran input berakhir tidak terduga (EOF)!")
            exitProcess(1)
        }
        val potongan = baris.trim().split(Regex("\\s+"))
        for (token in potongan) {
            if (token.isNotEmpty()) {
                bufferToken.addLast(token)
            }
        }
    }
    val token = bufferToken.removeFirst()
    val angka = token.toIntOrNull()
    if (angka == null) {
        System.err.println("[Error Fatal]: Input '$token' bukan bilangan bulat yang valid!")
        exitProcess(1)
    }
    return angka
}

// ============================================================================
// FUNGSI UTAMA (MAIN ORCHESTRATOR)
// ============================================================================
fun main() {
    // ------------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
    // ------------------------------------------------------------------------
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 2a20"

    // ------------------------------------------------------------------------
    // 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
    // ------------------------------------------------------------------------
    // Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
    // 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
    // 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
    // 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
    // 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
    val JUMLAH_MASTER = 4

    val kodeBarang     = arrayOf("BRG03", "BRG14", "BRG07", "BRG20")
    val namaBarang     = arrayOf(
        "Minyak Goreng Sawit",
        "Deterjen Bubuk Bersih",
        "Teh Celup Melati",
        "Air Mineral Galon"
    )
    val kategoriBarang = arrayOf("Sembako", "Perlengkapan", "Minuman", "Minuman")
    val hargaBarang    = intArrayOf(35000, 19500, 8000, 20000)

    // Antrean token lokal untuk pembacaan input interaktif (menggantikan std::cin di C++)
    val bufferToken = ArrayDeque<String>()

    // Akumulator rekapitulasi shift kasir lintas sesi
    var totalPelangganShift = 0
    var totalOmsetShift = 0
    var lanjutSesi = 0

    // Tampilkan Header pembuka program beserta identitas Aturan 12
    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)

    // ------------------------------------------------------------------------
    // 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // ------------------------------------------------------------------------
    do {
        // Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
        val MAX_KERANJANG = 20
        val keranjangIndexBarang = IntArray(MAX_KERANJANG)
        val keranjangQty         = IntArray(MAX_KERANJANG)
        val keranjangSubtotal    = IntArray(MAX_KERANJANG)
        var jumlahItemKeranjang  = 0

        val waktuTransaksi = dapatkanWaktuSistem()

        println(">>> MEMULAI TRANSAKSI PELANGGAN KE-${totalPelangganShift + 1} <<<")
        println("Waktu Sistem : $waktuTransaksi")
        cetakGarisPemisah('-', 75)

        tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER)

        // Pengisian keranjang dinamis ('while' loop)
        var lanjutBelanja = 1
        while (lanjutBelanja == 1) {
            if (jumlahItemKeranjang >= MAX_KERANJANG) {
                println("[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal $MAX_KERANJANG item)!")
                break
            }

            print("\nPilih Nomor Barang (1 - $JUMLAH_MASTER) : ")
            var nomorPilihan = bacaAngka(bufferToken)

            // Menu Guarding: Pastikan nomor barang valid dalam rentang 1..JUMLAH_MASTER
            while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                print("[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai $JUMLAH_MASTER : ")
                nomorPilihan = bacaAngka(bufferToken)
            }

            val indexDipilih = nomorPilihan - 1
            print("Masukkan Jumlah Kuantitas Beli : ")
            var qtyBeli = bacaAngka(bufferToken)

            // Menu Guarding: Pastikan kuantitas minimal 1 unit
            while (qtyBeli <= 0) {
                print("[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ")
                qtyBeli = bacaAngka(bufferToken)
            }

            // Delegasikan perhitungan subtotal ke fungsi hitungSubtotal() (bukan rumus terbuka)
            val subtotalItem = hitungSubtotal(hargaBarang[indexDipilih], qtyBeli)

            keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih
            keranjangQty[jumlahItemKeranjang]         = qtyBeli
            keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem
            jumlahItemKeranjang++

            println(">> Item berhasil ditambahkan: ${namaBarang[indexDipilih]} ($qtyBeli x Rp ${hargaBarang[indexDipilih]}) = Rp $subtotalItem")

            print("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ")
            lanjutBelanja = bacaAngka(bufferToken)

            while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                print("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ")
                lanjutBelanja = bacaAngka(bufferToken)
            }
        }

        // Hitung total kotor dari akumulasi keranjang
        var totalBelanjaKotor = 0
        for (i in 0 until jumlahItemKeranjang) {
            totalBelanjaKotor += keranjangSubtotal[i]
        }

        // Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
        val diskonBelanja = 0
        val totalTagihanAkhir = totalBelanjaKotor - diskonBelanja

        println()
        cetakGarisPemisah('=', 75)
        println("RINGKASAN PEMBAYARAN KONSUMEN")
        cetakGarisPemisah('-', 75)
        println("Total Belanja Kotor".padEnd(28) + ": Rp $totalBelanjaKotor")
        println("Diskon Belanja".padEnd(28) + ": Rp $diskonBelanja")
        println("Total Tagihan Akhir".padEnd(28) + ": Rp $totalTagihanAkhir")
        cetakGarisPemisah('-', 75)

        // Pembayaran tunai & validasi uang kurang via 'while' loop
        print("Masukkan Uang Pembayaran Tunai : Rp ")
        var uangBayar = bacaAngka(bufferToken)

        while (uangBayar < totalTagihanAkhir) {
            val selisihKurang = totalTagihanAkhir - uangBayar
            println("[Peringatan]: Uang pembayaran kurang sebesar Rp $selisihKurang!")
            print("Masukkan kembali uang tunai yang mencukupi : Rp ")
            uangBayar = bacaAngka(bufferToken)
        }

        // Delegasikan perhitungan kembalian ke fungsi hitungKembalian()
        val uangKembalian = hitungKembalian(totalTagihanAkhir, uangBayar)
        println("Uang Kembalian Konsumen          : Rp $uangKembalian")
        println()

        // Cetak nota struk belanja sesi ini
        cetakGarisPemisah('=', 75)
        println("                      WARUNG MAKMUR JAYA")
        println("                 NOTA RESMI PENJUALAN RITEL")
        println("Waktu Transaksi : $waktuTransaksi")
        println("Kasir Bertugas  : $namaMahasiswa ($npmMahasiswa)")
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
                "Rp ".padStart(6) +
                hargaBarang[idx].toString().padStart(8) +
                "Rp ".padStart(7) +
                keranjangSubtotal[i].toString().padStart(11)
            )
        }
        cetakGarisPemisah('-', 75)
        println("Total Tagihan Akhir".padEnd(38) + ": Rp $totalTagihanAkhir")
        println("Uang Pembayaran Tunai".padEnd(38) + ": Rp $uangBayar")
        println("Uang Kembalian".padEnd(38) + ": Rp $uangKembalian")
        cetakGarisPemisah('=', 75)
        println()

        // Akumulasi statistik shift kasir
        totalPelangganShift++
        totalOmsetShift += totalTagihanAkhir

        print("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ")
        lanjutSesi = bacaAngka(bufferToken)

        while (lanjutSesi != 1 && lanjutSesi != 0) {
            print("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ")
            lanjutSesi = bacaAngka(bufferToken)
        }
        println()

    } while (lanjutSesi == 1)

    // ------------------------------------------------------------------------
    // 4. PENUTUPAN SHIFT & FOOTER PROGRAM
    // ------------------------------------------------------------------------
    cetakLaporanRekapitulasi(namaPengembang, dapatkanWaktuSistem(), totalPelangganShift, totalOmsetShift)
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
 *    [Mulai]
 *      -> tampilkanHeaderProgram(...)
 *      -> do {
 *           reset keranjang sesi lokal -> dapatkanWaktuSistem() -> tampilkanEtalase(...)
 *           -> while (lanjutBelanja == 1) { input + menu guarding -> hitungSubtotal(...) }
 *           -> hitung total kotor & validasi bayar tunai -> hitungKembalian(...)
 *           -> cetak nota belanja -> akumulasi totalPelangganShift & totalOmsetShift
 *         } while (lanjutSesi == 1)
 *      -> cetakLaporanRekapitulasi(...)
 *      -> tampilkanFooterProgram(...)
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & FITUR KOTLIN (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    a. java.time.LocalDateTime & DateTimeFormatter di Kotlin JVM:
 *       - Karena Kotlin berjalan di atas JVM, kita langsung dapat memanfaatkan pustaka
 *         standar java.time secara seamless untuk membaca jam lokal dan memformatnya
 *         ke pola Indonesia "dd-MM-yyyy HH:mm:ss" tanpa bocor state ke terminal.
 *    b. String.padEnd() / String.padStart() vs <iomanip> C++:
 *       - Di C++, setw() dan left/right menempel pada stream std::cout (stateful) dan
 *         harus di-reset setelah tabel selesai.
 *       - Di Kotlin, .padEnd(n) dan .padStart(n) langsung mengembalikan String baru dengan
 *         panjang tepat n karakter sehingga sangat bersih, immutable, dan anti-bocor.
 *    c. readlnOrNull(), toIntOrNull(), dan exitProcess(1):
 *       - Kotlin menekankan null-safety: readlnOrNull() mengembalikan null saat EOF,
 *         sedangkan toIntOrNull() mengembalikan null bila input bukan angka bulat.
 *       - Penanganan defensif dengan exitProcess(1) menghentikan proses secara rapi
 *         tanpa melempar stack trace panjang ke pengguna akhir.
 *
 * 3. PROSEDUR (UNIT) VS FUNGSI BERPENILAI KEMBALI & KOMPARASI C++ (ATURAN 13):
 *    - Prosedur di Kotlin mengembalikan 'Unit' (padanan 'void' di C++), digunakan untuk
 *      efek samping ke layar (print/println, setara cout).
 *    - Fungsi berpenilai kembali menuliskan tipe hasil setelah titik dua (': Int', ': String').
 *      Sama seperti C++, Kotlin tidak memaksa pembungkusan fungsi di dalam class pada
 *      tahap prosedural ini (top-level functions).
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Tertukar antara 'val' (nilai tetap/immutable) dan 'var' (nilai dapat diubah);
 *      variabel akumulator seperti totalOmsetShift dan lanjutSesi wajib memakai 'var'.
 *    - Menulis pola format tanggal "dd-mm-yyyy" (huruf m kecil), yang menghasilkan angka
 *      menit di kolom bulan; bulan wajib huruf besar "MM".
 *    - Menggunakan readln() tanpa pengecekan null saat menjalankan skrip otomatis (pipe EOF)
 *      yang bisa memicu RuntimeException alih-alih keluar rapi dengan exitProcess(1).
 * ============================================================================
 */
