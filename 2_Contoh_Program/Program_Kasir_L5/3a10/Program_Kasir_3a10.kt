/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.kt
 * Versi Program : Versi 3a10 (Kotlin 2.1.0 JVM)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tersebar di
 * 5 array paralel terpisah (kode[], nama[], kategori[], harga[], stok[]).
 * Kini seluruh karakteristik dan perilaku produk dibungkus ke dalam satu
 * entitas mandiri: Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & Data Hiding via Class `Barang`:
 *    Membungkus 5 atribut privat (kode, nama, kategori, harga, stok) agar
 *    tidak bisa dimanipulasi sembarangan dari luar class.
 * 2. Primary Constructor & Blok `init`:
 *    Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat getKode(), getNama(), getKategori(), getHarga(),
 *    getStok(), serta menjaga nilai stok via setStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
 *    isStokCukup(), kurangiStok(), dan tampilkanBaris().
 * 5. Koleksi Objek Berbasis `MutableList<Barang>`:
 *    Menggantikan array paralel dengan koleksi dinamis `mutableListOf<Barang>()`
 *    serta memanfaatkan reference semantics bawaan Kotlin untuk mutasi in-place.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai daftar pembantu
 *    prosedural sebelum dekomposisi objek transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (< 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan fungsi main() yang ringkas sebagai orkestrator tingkat tinggi.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding - Aturan 13):
 * - Top-Level Functions: Sama seperti C++, Kotlin mengizinkan fungsi bebas
 *   (`fun main()`, `fun jalankanSesiTransaksi()`) berdiri di luar class,
 *   sedangkan `class Barang` dipakai khusus memodelkan entitas produk (tanpa `;`).
 * - Konstruktor & `init`: C++ memakai konstruktor bertubuh kurung kurawal di
 *   dalam class; Kotlin memisahkan header parameter konstruktor primer dan
 *   logika validasinya ke dalam blok `init { ... }`.
 * - Value vs Reference Semantics: Di C++, `Barang target = etalase[i]`
 *   menyalin objek kecuali memakai `&` (`Barang& target`). Di Kotlin, seluruh
 *   variabel objek (`val target = etalase[idxBarang]`) otomatis berupa
 *   referensi ke objek asli di Heap, jadi mutasi stok selalu in-place!
 * - Koleksi Dinamis: `MutableList<Barang>` (`mutableListOf()`) di Kotlin adalah
 *   padanan langsung dari `std::vector<Barang>` di C++.
 * - Output & String Templates: `println()` dengan `"$var"` di Kotlin adalah
 *   padanan ringkas dari `std::cout <<` di C++.
 * - Transisi Terminologi PBO: Variabel mandiri -> Property/Field milik objek;
 *   Fungsi top-level -> Member Method perilaku milik Class.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name   : Program_Kasir_3a10.kt (PascalCase dengan pemisah underscore)
 * - Class Name  : PascalCase (Barang)
 * - Functions   : camelCase (isStokCukup, kurangiStok, jalankanSesiTransaksi)
 * - Constants   : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
 * - Variables   : camelCase (totalPelanggan, totalOmset, namaBerkasStruk)
 * Standar ini mengacu pada Official Kotlin Coding Conventions agar kode mudah
 * dibaca lintas ekosistem JVM maupun Android modern.
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Sesuai Official Kotlin Coding Conventions (Aturan 4.3), konstanta sistem
 * memakai UPPER_SNAKE_CASE (`const val`). Namun khusus identitas template
 * mahasiswa di main() (namaMahasiswa, npmMahasiswa, kelasMahasiswa),
 * penamaannya sengaja memakai camelCase agar 100% patuh terhadap kontrak
 * nama variabel template pada Aturan 12.
 * ============================================================================
 */

import java.io.FileOutputStream   // [Baru 3a10] Stream biner untuk menulis berkas ke disk
import java.io.IOException        // [Baru 3a10] Kelas pengecualian I/O saat gagal membuat berkas struk
import java.io.OutputStreamWriter // [Baru 3a10] Pengonversi teks Unicode ke aliran byte UTF-8
import java.io.PrintWriter        // [Baru 3a10] Penulis teks berbaris dengan println() sesuai EOL OS
import java.util.Scanner

// Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
const val LEBAR_GARIS_UTAMA   = 80
const val LEBAR_TABEL_ETALASE = 93
const val LEBAR_TABEL_REKAP   = 97
const val LEBAR_STRUK         = 60
const val BATAS_STOK_KRITIS   = 10

// ============================================================================
// UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
// ============================================================================

fun formatAngkaRibuan(nominal: Long): String {
    val negatif = nominal < 0
    val nilaiAbsolut = if (negatif) -nominal else nominal
    val strNominal = nilaiAbsolut.toString()
    val hasil = StringBuilder()
    var hitung = 0

    for (i in strNominal.length - 1 downTo 0) {
        hasil.insert(0, strNominal[i])
        hitung++
        if (hitung % 3 == 0 && i > 0) {
            hasil.insert(0, '.')
        }
    }
    return if (negatif) "-$hasil" else hasil.toString()
}

fun formatRupiah(nominal: Long): String {
    return "Rp ${formatAngkaRibuan(nominal)}"
}

fun cetakGarisPemisah(karakter: Char, panjang: Int) {
    println(karakter.toString().repeat(panjang))
}

// ============================================================================
// BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
// ============================================================================

// [Baru 3a10] Cetak biru entitas Barang dengan Primary Constructor + Data Hiding ('private')
class Barang(
    private val kode: String,
    private val nama: String,
    private val kategori: String,
    hargaAwal: Int,
    stokAwal: Int
) {
    // [Baru 3a10] Atribut internal privat agar tidak bisa diubah sembarangan dari luar class
    private val harga: Int
    private var stok: Int

    // [Baru 3a10] Blok init langsung jalan otomatis setiap kali objek Barang diinstansiasi
    init {
        this.harga = maxOf(0, hargaAwal) // [Baru 3a10] Guarding via maxOf(): padanan std::max() C++
        this.stok = maxOf(0, stokAwal)   // Guarding: stok awal minimal 0 unit
    }

    // Accessor Methods (Getters): membaca data internal objek secara aman
    fun getKode(): String = this.kode
    fun getNama(): String = this.nama
    fun getKategori(): String = this.kategori
    fun getHarga(): Int = this.harga
    fun getStok(): Int = this.stok

    // Mutator Method (Setter Terproteksi): menjaga nilai stok tetap non-negatif
    fun setStok(stokBaru: Int) {
        if (stokBaru >= 0) {
            this.stok = stokBaru
        } else {
            println("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!")
        }
    }

    // Instance Behavior Methods: validasi dan pemotongan stok melekat pada objek
    fun isStokCukup(kuantitas: Int): Boolean {
        return kuantitas > 0 && kuantitas <= this.stok
    }

    fun kurangiStok(kuantitas: Int) {
        if (this.isStokCukup(kuantitas)) {
            this.stok -= kuantitas // Mutasi langsung pada state internal objek ini di Heap
        }
    }

    // Delegasi cetak baris tabel: objek merapikan format tampilannya sendiri
    fun tampilkanBaris(noUrut: Int) {
        println(
            String.format(
                "| %2d | %-6s | %-32s | %-18s | Rp %9s | %4d |",
                noUrut, this.kode, this.nama, this.kategori,
                formatAngkaRibuan(this.harga.toLong()), this.stok
            )
        )
    }
}

// ============================================================================
// BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
// ============================================================================

fun tampilkanHeaderProgram(
    namaPengembang: String, namaMahasiswa: String,
    npmMahasiswa: String, kelasMahasiswa: String, versiProgram: String
) {
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA)
    println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)")
    println("          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS")
    println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    println("                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026")
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA)
    println("Identitas Pengembang : $namaPengembang")
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA)
    println("Identitas Mahasiswa  :")
    println("Nama          : $namaMahasiswa")
    println("NPM           : $npmMahasiswa")
    println("Kelas         : $kelasMahasiswa")
    println("Versi Program : $versiProgram")
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA)
}

fun tampilkanFooterProgram(
    namaPengembang: String, namaMahasiswa: String,
    npmMahasiswa: String, kelasMahasiswa: String, versiProgram: String
) {
    println()
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA)
    println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
    println("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.")
    println("Pengembang    : $namaPengembang")
    println("Mahasiswa     : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
    println("Versi Program : $versiProgram")
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA)
}

fun inisialisasiEtalaseToko(): MutableList<Barang> {
    // [Baru 3a10] Satu koleksi MutableList<Barang> menggantikan 5 array paralel lama
    val etalase = mutableListOf<Barang>()

    // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
    etalase.add(Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50))
    etalase.add(Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30))
    etalase.add(Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70))
    etalase.add(Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100))
    return etalase
}

fun tampilkanEtalase(etalase: List<Barang>) {
    println()
    println("DAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):")
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE)
    println("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |")
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE)

    for (i in etalase.indices) {
        // Delegasi: setiap objek Barang mencetak baris tabelnya sendiri
        etalase[i].tampilkanBaris(i + 1)
    }
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE)
}

// ============================================================================
// BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
// ============================================================================

fun bersihkanTokenSalah(scanner: Scanner) {
    if (scanner.hasNext()) {
        scanner.next()
        if (scanner.hasNextLine()) {
            scanner.nextLine()
        }
    }
}

fun hitungQtyDiKeranjang(keranjangIndeks: List<Int>, keranjangQty: List<Int>, idxBarang: Int): Int {
    var total = 0
    for (i in keranjangIndeks.indices) {
        if (keranjangIndeks[i] == idxBarang) {
            total += keranjangQty[i]
        }
    }
    return total
}

fun buatNomorTransaksi(noPelanggan: Int): String {
    return String.format("TRX261117-%03d", noPelanggan)
}

fun cetakRingkasanKeranjang(
    etalase: List<Barang>, keranjangIndeks: List<Int>,
    keranjangQty: List<Int>, keranjangSubtotal: List<Int>, totalTagihan: Int
) {
    println()
    println("RINGKASAN KERANJANG BELANJA:")
    cetakGarisPemisah('-', 74)
    for (i in keranjangIndeks.indices) {
        val item = etalase[keranjangIndeks[i]]
        println(
            String.format(
                "%d. %-32s x %3d @ %-10s = %s",
                i + 1, item.getNama(), keranjangQty[i],
                formatRupiah(item.getHarga().toLong()), formatRupiah(keranjangSubtotal[i].toLong())
            )
        )
    }
    cetakGarisPemisah('-', 74)
    println("TOTAL TAGIHAN BELANJA : ${formatRupiah(totalTagihan.toLong())}")
}

fun tulisIsiStruk(
    out: PrintWriter, nomorTransaksi: String, kasirBertugas: String,
    etalase: List<Barang>, keranjangIndeks: List<Int>,
    keranjangQty: List<Int>, keranjangSubtotal: List<Int>,
    totalTagihan: Int, uangBayar: Int, uangKembalian: Int
) {
    val garisSama = "=".repeat(LEBAR_STRUK)
    val garisStrip = "-".repeat(LEBAR_STRUK)

    out.println(garisSama)
    out.println("          STRUK PEMBELIAN WARUNG MAKMUR JAYA")
    out.println("     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton")
    out.println(garisSama)
    out.println("No. Transaksi : $nomorTransaksi")
    out.println("Kasir         : $kasirBertugas")
    out.println(garisStrip)
    out.println("Rincian Belanja:")

    for (i in keranjangIndeks.indices) {
        val item = etalase[keranjangIndeks[i]]
        out.println("${i + 1}. ${item.getNama()}")
        out.println(
            String.format(
                "   %d x %-11s = %s",
                keranjangQty[i], formatRupiah(item.getHarga().toLong()), formatRupiah(keranjangSubtotal[i].toLong())
            )
        )
    }

    out.println(garisStrip)
    out.println("Total Tagihan : ${formatRupiah(totalTagihan.toLong())}")
    out.println("Uang Dibayar  : ${formatRupiah(uangBayar.toLong())}")
    out.println("Uang Kembalian: ${formatRupiah(uangKembalian.toLong())}")
    out.println(garisSama)
    out.println("Terima kasih telah berbelanja di Warung Makmur Jaya!")
    out.println("Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026")
    out.println(garisSama)
}

fun eksporStrukKeBerkas(
    namaBerkasStruk: String, nomorTransaksi: String, kasirBertugas: String,
    etalase: List<Barang>, keranjangIndeks: List<Int>,
    keranjangQty: List<Int>, keranjangSubtotal: List<Int>,
    totalTagihan: Int, uangBayar: Int, uangKembalian: Int
) {
    try {
        // [Baru 3a10] .use {} menjamin stream otomatis tertutup aman meski ada error (mirip RAII C++)
        PrintWriter(OutputStreamWriter(FileOutputStream(namaBerkasStruk, false), Charsets.UTF_8)).use { berkas ->
            tulisIsiStruk(
                berkas, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
                keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian
            )
            berkas.flush()
        }
        println("[INFO] Nota resmi berhasil diekspor ke '$namaBerkasStruk'")
    } catch (e: IOException) {
        println("[PERINGATAN] Gagal membuat berkas struk '$namaBerkasStruk'.")
    }
}

fun prosesPembayaranTunai(totalTagihan: Int, scanner: Scanner): Int {
    while (true) {
        print("Masukkan Uang Tunai Pembayaran (Rp): ")
        if (!scanner.hasNext()) {
            return totalTagihan
        }
        if (!scanner.hasNextInt()) {
            bersihkanTokenSalah(scanner)
            println("[PERINGATAN] Nominal pembayaran harus berupa angka!")
            continue
        }
        val uangBayar = scanner.nextInt()
        if (uangBayar < totalTagihan) {
            val selisihKurang = totalTagihan - uangBayar
            println("[PERINGATAN] Uang kurang sebesar ${formatRupiah(selisihKurang.toLong())}! Silakan bayar pas atau lebih.")
            continue
        }
        return uangBayar
    }
}

// ============================================================================
// BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
// ============================================================================

fun jalankanSesiTransaksi(
    noPelanggan: Int, etalase: List<Barang>,
    kasirBertugas: String, scanner: Scanner
): Int {
    println()
    println(">>> MEMULAI TRANSAKSI KONSUMEN #$noPelanggan <<<")

    // Daftar pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
    val keranjangIndeks = mutableListOf<Int>()
    val keranjangQty = mutableListOf<Int>()
    val keranjangSubtotal = mutableListOf<Int>()
    val jumlahProduk = etalase.size

    while (true) {
        tampilkanEtalase(etalase)
        print("Pilih Nomor Barang (1-$jumlahProduk) atau 0 untuk Selesai: ")
        if (!scanner.hasNext()) {
            break
        }
        if (!scanner.hasNextInt()) {
            bersihkanTokenSalah(scanner)
            println("[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-$jumlahProduk.")
            continue
        }
        val pilihan = scanner.nextInt()

        if (pilihan == 0) {
            if (keranjangIndeks.isEmpty()) {
                println("[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.")
                continue
            }
            break
        }

        if (pilihan < 1 || pilihan > jumlahProduk) {
            println("[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-$jumlahProduk.")
            continue
        }

        val idxBarang = pilihan - 1
        // [Baru 3a10] Referensi objek Kotlin menunjuk langsung objek asli di Heap (tanpa kata kunci khusus '&')
        val target = etalase[idxBarang]

        print("Masukkan Kuantitas Beli untuk [${target.getNama()}]: ")
        if (!scanner.hasNext()) {
            break
        }
        if (!scanner.hasNextInt()) {
            bersihkanTokenSalah(scanner)
            println("[PERINGATAN] Kuantitas harus berupa angka bulat positif!")
            continue
        }
        val qtyBeli = scanner.nextInt()

        if (qtyBeli <= 0) {
            println("[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.")
            continue
        }

        val qtySudahDiKeranjang = hitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang)
        if (!target.isStokCukup(qtySudahDiKeranjang + qtyBeli)) {
            val sisaEfektif = target.getStok() - qtySudahDiKeranjang
            println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah $sisaEfektif.")
            continue
        }

        keranjangIndeks.add(idxBarang)
        keranjangQty.add(qtyBeli)
        keranjangSubtotal.add(target.getHarga() * qtyBeli)
        println("[OK] $qtyBeli unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.")
    }

    if (keranjangIndeks.isEmpty()) {
        return 0
    }

    var totalTagihan = 0
    for (sub in keranjangSubtotal) {
        totalTagihan += sub
    }

    cetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan)
    val uangBayar = prosesPembayaranTunai(totalTagihan, scanner)
    val uangKembalian = uangBayar - totalTagihan

    // Mutasi stok in-place langsung pada objek di Heap
    for (i in keranjangIndeks.indices) {
        val target = etalase[keranjangIndeks[i]]
        target.kurangiStok(keranjangQty[i])
    }

    val nomorTransaksi = buatNomorTransaksi(noPelanggan)
    val namaBerkasStruk = "struk_$nomorTransaksi.txt"

    println()
    val konsolWriter = PrintWriter(System.out, true)
    tulisIsiStruk(
        konsolWriter, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
        keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian
    )
    konsolWriter.flush()
    eksporStrukKeBerkas(
        namaBerkasStruk, nomorTransaksi, kasirBertugas, etalase,
        keranjangIndeks, keranjangQty, keranjangSubtotal,
        totalTagihan, uangBayar, uangKembalian
    )
    return totalTagihan
}

fun konfirmasiPelangganBerikutnya(scanner: Scanner): Int {
    while (true) {
        println()
        print("Apakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
        if (!scanner.hasNext()) {
            return 0
        }
        if (!scanner.hasNextInt()) {
            bersihkanTokenSalah(scanner)
            println("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.")
            continue
        }
        val pilihan = scanner.nextInt()
        if (pilihan == 0 || pilihan == 1) {
            return pilihan
        }
        println("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).")
    }
}

fun cetakLaporanRekapitulasiShift(totalPelanggan: Int, totalOmset: Int, etalase: List<Barang>) {
    println()
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA)
    println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA)
    println("Total Pelanggan Terlayani : $totalPelanggan Orang")
    println("Total Omset Penjualan     : ${formatRupiah(totalOmset.toLong())}")
    println()
    println("STATUS SISA STOK PADA OBJEK ETALASE:")
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP)
    println("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |")
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP)

    for (i in etalase.indices) {
        val item = etalase[i]
        val statusStok = if (item.getStok() <= BATAS_STOK_KRITIS) "STOK KRITIS" else "Aman"
        println(
            String.format(
                "| %2d | %-6s | %-32s | %-18s | %9d | %-11s |",
                i + 1, item.getKode(), item.getNama(), item.getKategori(), item.getStok(), statusStok
            )
        )
    }
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP)
}

// ============================================================================
// BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
// ============================================================================

fun main() {
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 3a10"

    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
    val etalase = inisialisasiEtalaseToko()

    var totalPelanggan = 0
    var totalOmset = 0
    var lanjutSesi: Int

    Scanner(System.`in`).use { scanner ->
        do {
            totalPelanggan++
            totalOmset += jalankanSesiTransaksi(totalPelanggan, etalase, namaPengembang, scanner)
            lanjutSesi = konfirmasiPelangganBerikutnya(scanner)
        } while (lanjutSesi == 1)
    }

    cetakLaporanRekapitulasiShift(totalPelanggan, totalOmset, etalase)
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan identitas pengembang & template mahasiswa, mencetak Header,
 *      lalu memanggil inisialisasiEtalaseToko() untuk melahirkan 4 objek `Barang`
 *      ke dalam `MutableList<Barang> etalase`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan via jalankanSesiTransaksi():
 *      * Menampilkan etalase menggunakan delegasi `etalase[i].tampilkanBaris()`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan kecukupan
 *        stok langsung melalui method objek `target.isStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar nominal >= total tagihan.
 *      * Memotong stok objek asli di Heap lewat `target.kurangiStok(qty)`.
 *      * Mencetak struk ke terminal dan mengekspornya ke `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS) dan
 *      tampilkanFooterProgram() menutup program dengan tertib.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21):
 *    - `MutableList<Barang>` & `mutableListOf<Barang>()`:
 *      Berbeda dengan `Array<Barang>` yang ukurannya statis seperti array C,
 *      `MutableList` (di balik layar memakai `ArrayList` JVM) dapat menambah elemen
 *      secara dinamis dengan `.add()`, berfungsi sebagai padanan `std::vector<Barang>`
 *      di C++. Parameter fungsi pembaca cukup menerima `List<Barang>` (read-only view).
 *    - Primary Constructor + Blok `init { ... }` pada `class Barang`:
 *      Kotlin meringkas konstruktor langsung di header class (`class Barang(...)`),
 *      lalu blok `init` bertugas menjalankan logika guarding (`maxOf(0, stokAwal)`)
 *      segera setelah parameter diterima.
 *    - Enkapsulasi Ketat (`private val` / `private var`):
 *      Jika parameter konstruktor ditulis tanpa `private`, Kotlin otomatis
 *      menghasilkan getter/setter publik yang merusak Data Hiding dan berbenturan
 *      dengan method `getKode()`/`setStok()` manual kita. Dengan `private`,
 *      akses dari luar 100% dikunci melewati method protokol resmi.
 *    - Reference Semantics vs Value Semantics (`val target = etalase[idx]`):
 *      Walaupun variabelnya memakai `val` (read-only reference, tidak bisa
 *      diarahkan ke objek lain), isi internal objek `Barang` yang ditunjuk tetap
 *      bisa dimutasi lewat `target.kurangiStok()`. Ini berbeda dari `const Barang&`
 *      di C++ yang melarang mutasi apa pun pada objek yang ditunjuk.
 *    - Ekstensi `.use { ... }` + `OutputStreamWriter(..., Charsets.UTF_8)`:
 *      `.use` adalah mekanisme resource management Kotlin (padanan RAII `std::ofstream`
 *      di C++ maupun `try-with-resources` di Java) yang menjamin stream file ditutup
 *      otomatis selesai blok tanpa kebocoran file descriptor.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menulis `val` / `var` Tanpa `private` di Primary Constructor:
 *      Akan memicu error kompilasi JVM *"Platform declaration clash"* karena
 *      Kotlin otomatis membuat `getKode()` di bytecode yang bentrok dengan
 *      method `fun getKode()` buatan sendiri.
 *    - Mengira `val target` Berarti Objek Tidak Bisa Diubah (`Immutable`):
 *      `val` hanya mengunci referensi variabel agar tidak menunjuk objek lain,
 *      bukan mengunci `private var stok` di dalam objek. State stok tetap bisa
 *      berubah lewat `target.kurangiStok()`.
 *    - Menutup `PrintWriter(System.out)` dengan `.use { ... }`:
 *      Jika `konsolWriter` ditutup dengan `.use`, aliran standar `System.out` akan
 *      mati permanen sehingga transaksi pelanggan kedua tidak tercetak ke konsol!
 *    - Lupa Pemeriksaan `qtyBeli <= 0` Sebelum `isStokCukup()`:
 *      Karena `isStokCukup(0)` mengembalikan `false`, validasi `qtyBeli <= 0` harus
 *      didahulukan agar pesan peringatan konsisten menunjuk kesalahan kuantitas.
 * ============================================================================
 */
