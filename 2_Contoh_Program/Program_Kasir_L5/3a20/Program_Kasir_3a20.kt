/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.kt
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam satu class mandiri
 * ('Barang'), sementara keranjang belanja dan pelunasan masih dikerjakan oleh
 * fungsi prosedural biasa di luar class transaksi. Pada Versi 3a20 ini,
 * arsitektur Kotlin berevolusi menjadi PBO kolaboratif penuh (Multi-Class
 * Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dibagi menjadi 3 class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris belanja di keranjang.
 *    - Class 'Transaksi'   : Mengelola seluruh siklus nota, pembayaran, & cetak struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) dengan Null-Safety Kotlin:
 *    Berbeda dengan C++ yang memakai smart pointer (std::shared_ptr<Barang>),
 *    di Kotlin setiap referensi class menunjuk objek fisik di Heap JVM yang
 *    dikelola Garbage Collector (GC) dan dilindungi oleh tipe non-nullable.
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' secara dinamis memakai
 *    MutableList<ItemBelanja> sebagai properti privat.
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja.hitungSubtotal()' meminta harga dari 'barang.getHarga()'.
 *    - 'Transaksi.hitungTotalTagihan()' menjumlahkan 'item.hitungSubtotal()'.
 *    - 'Transaksi.prosesPelunasan()' memerintahkan 'barang.kurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
 *    Fungsi main() tetap super ramping karena logika bisnis didelegasikan ke objek.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada JetBrains Kotlin Coding Conventions resmi:
 * - Nama File & Class : PascalCase       -> Program_Kasir_3a20.kt, Barang, ItemBelanja, Transaksi
 *   (Alasan: membedakan blueprint tipe/class dari instansi objek dan variabel lokal)
 * - Fungsi & Properti : camelCase        -> getKode, hitungSubtotal, tambahItem, noTransaksi
 *   (Alasan: menandai perilaku/atribut agar selaras dengan konvensi ekosistem JVM)
 * - Konstanta         : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: sinyal visual kuat bahwa nilai bersifat compile-time constant 'const val')
 * ============================================================================
 */

import java.io.File        // Representasi berkas & helper I/O ringkas (padanan std::ofstream di C++)
import java.io.IOException // Menangkap error sistem berkas saat gagal menulis nota ke disk
import java.util.Locale    // Menjaga pemformatan String.format tetap konsisten lintas OS (Locale.ROOT)
import java.util.Scanner   // Pembaca token masukan dari aliran terminal (padanan std::cin di C++)
import kotlin.math.max     // Fungsi nilai maksimum bawaan Kotlin (padanan std::max di C++)

// ============================================================================
// KONFIGURASI IDENTITAS & UTILITAS FORMAT (Bukan State Transaksi)
// ============================================================================
// Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
// Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
const val NAMA_PENGEMBANG: String = "Rakhmat Dedi G"
const val VERSI_PROGRAM: String   = "Versi 3a20"
const val namaMahasiswa: String   = "Budi Santoso"
const val npmMahasiswa: String    = "22081010099"
const val kelasMahasiswa: String  = "IF-26-PBO"

private val scanner: Scanner = Scanner(System.`in`)
private const val INPUT_VALID: Int   = 1
private const val INPUT_INVALID: Int = 0
private const val INPUT_EOF: Int     = -1

// Utilitas pemformat angka Rupiah dengan pemisah ribuan titik (contoh: 104000 -> "104.000")
fun formatRupiah(nominal: Long): String {
    if (nominal == 0L) {
        return "0"
    }
    val negatif = nominal < 0L
    val teksAngka = if (negatif) {
        if (nominal == Long.MIN_VALUE) "9223372036854775808" else (-nominal).toString()
    } else {
        nominal.toString()
    }
    val hasilTerbalik = StringBuilder()
    var penghitungDigit = 0

    for (i in teksAngka.length - 1 downTo 0) {
        hasilTerbalik.append(teksAngka[i])
        penghitungDigit++
        if (penghitungDigit % 3 == 0 && i > 0) {
            hasilTerbalik.append('.')
        }
    }
    val hasil = hasilTerbalik.reverse().toString()
    return if (negatif) "-$hasil" else hasil
}

fun cetakGarisPemisah(karakter: Char, panjang: Int) {
    println(karakter.toString().repeat(panjang))
}

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Komparasi C++ (Aturan 13):
// - Kotlin bersifat statically typed seperti C++, tetapi mendukung type inference
//   lewat 'val' (read-only/immutabel) dan 'var' (dapat diubah/mutabel).
// - Primary constructor di header class membuat deklarasi jauh lebih ringkas
//   dibanding daftar inisialisasi (: kode(kode)) pada C++.

class Barang(
    private val kode: String,
    private val nama: String,
    private val kategori: String,
    hargaAwal: Int,
    stokAwal: Int
) {
    private val harga: Int = max(0, hargaAwal)
    private var stok: Int = max(0, stokAwal)

    // Accessor Methods (Getters)
    fun getKode(): String = kode
    fun getNama(): String = nama
    fun getKategori(): String = kategori
    fun getHarga(): Int = harga
    fun getStok(): Int = stok

    // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
    fun setStok(stokBaru: Int) {
        if (stokBaru >= 0) {
            stok = stokBaru
        }
    }

    // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
    fun isStokCukup(kuantitas: Int): Boolean {
        return kuantitas > 0 && kuantitas <= stok
    }

    // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
    fun kurangiStok(kuantitas: Int) {
        if (isStokCukup(kuantitas)) {
            stok -= kuantitas
        }
    }

    // Mencetak satu baris info produk pada tabel etalase (padanan cout + setw di C++)
    fun tampilkanBaris(noUrut: Int) {
        println(String.format(
            Locale.ROOT,
            "| %2d | %-6s | %-32s | %-18s | Rp %9s | %4d |",
            noUrut,
            kode,
            nama,
            kategori,
            formatRupiah(harga.toLong()),
            stok
        ))
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Komparasi C++ (Aturan 13):
// - Di C++, kita memakai std::shared_ptr<Barang> agar objek tidak tersalin
//   secara nilai (by-value) dan selalu harus dicek 'if (!barang)'.
// - Di Kotlin, 'barang: Barang' (tanpa tanda '?') adalah referensi NON-NULLABLE
//   menuju objek asli di Heap JVM. Tidak butuh operator panah '->', cukup '.'!

class ItemBelanja(
    private val barang: Barang,
    kuantitasAwal: Int
) {
    private var kuantitas: Int = max(0, kuantitasAwal)

    fun getBarang(): Barang = barang
    fun getKuantitas(): Int = kuantitas

    fun setKuantitas(kuantitasBaru: Int) {
        if (kuantitasBaru > 0) {
            kuantitas = kuantitasBaru
        }
    }

    // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang
    fun hitungSubtotal(): Int {
        return barang.getHarga() * kuantitas
    }

    // Mencetak 1 baris ringkasan item keranjang belanja
    fun tampilkanBarisItem(noUrut: Int) {
        println(String.format(
            Locale.ROOT,
            "%d. %-32s x %3d @ Rp %7s = Rp %9s",
            noUrut,
            barang.getNama(),
            kuantitas,
            formatRupiah(barang.getHarga().toLong()),
            formatRupiah(hitungSubtotal().toLong())
        ))
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
// menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi(private val noTransaksi: String) {
    private val daftarItem: MutableList<ItemBelanja> = mutableListOf() // Agregasi dinamis (padanan std::vector)
    private var uangBayar: Int = 0

    // Helper privat (tidak terekspos ke luar class) agar cetak layar & berkas tetap DRY
    private fun buatRingkasanPembayaran(): List<String> {
        return listOf(
            "Total Tagihan         : Rp ${formatRupiah(hitungTotalTagihan().toLong())}",
            "Uang Dibayar          : Rp ${formatRupiah(uangBayar.toLong())}",
            "Uang Kembalian        : Rp ${formatRupiah(hitungKembalian().toLong())}"
        )
    }

    fun getNoTransaksi(): String = noTransaksi

    // Mengembalikan List read-only (.toList()) agar isi keranjang tidak dimodifikasi sembarangan dari luar
    fun getDaftarItem(): List<ItemBelanja> = daftarItem.toList()

    fun getUangBayar(): Int = uangBayar

    // Menjaga nominal uang bayar agar selalu >= 0
    fun setUangBayar(nominal: Int) {
        uangBayar = if (nominal >= 0) nominal else 0
    }

    fun isKeranjangKosong(): Boolean = daftarItem.isEmpty()

    // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
    fun tambahItem(barang: Barang, kuantitas: Int): Boolean {
        if (kuantitas <= 0) {
            return false
        }
        var totalQtyBarangIni = kuantitas
        for (item in daftarItem) {
            // Operator '===' mengecek kesamaan alamat referensi objek di Heap (bukan isi equals)
            if (item.getBarang() === barang) {
                totalQtyBarangIni += item.getKuantitas()
            }
        }
        if (!barang.isStokCukup(totalQtyBarangIni)) {
            return false
        }
        daftarItem.add(ItemBelanja(barang, kuantitas))
        return true
    }

    // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
    fun hitungTotalTagihan(): Int {
        var total = 0
        for (item in daftarItem) {
            total += item.hitungSubtotal()
        }
        return total
    }

    fun isPembayaranCukup(): Boolean {
        return daftarItem.isNotEmpty() && uangBayar >= hitungTotalTagihan()
    }

    fun hitungKembalian(): Int {
        val total = hitungTotalTagihan()
        return if (uangBayar >= total) (uangBayar - total) else 0
    }

    // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
    fun prosesPelunasan() {
        if (!isPembayaranCukup()) {
            return
        }
        for (item in daftarItem) {
            item.getBarang().kurangiStok(item.getKuantitas())
        }
    }

    fun cetakRingkasanKeranjang() {
        println("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):")
        cetakGarisPemisah('-', 70)
        for (i in daftarItem.indices) {
            daftarItem[i].tampilkanBarisItem(i + 1)
        }
        cetakGarisPemisah('-', 70)
        println("TOTAL TAGIHAN BELANJA : Rp ${formatRupiah(hitungTotalTagihan().toLong())}")
    }

    fun cetakStruk() {
        println()
        cetakGarisPemisah('=', 60)
        println("          STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        cetakGarisPemisah('=', 60)
        println("No. Transaksi         : $noTransaksi")
        println("Waktu Transaksi       : 20/11/2026 14:00 WIB")
        cetakGarisPemisah('-', 60)
        for (i in daftarItem.indices) {
            daftarItem[i].tampilkanBarisItem(i + 1)
        }
        cetakGarisPemisah('-', 60)
        for (baris in buatRingkasanPembayaran()) {
            println(baris)
        }
        cetakGarisPemisah('=', 60)
    }

    fun eksporNotaBerkas(namaBerkas: String) {
        try {
            // Extension '.use { ... }' menutup PrintWriter otomatis meski terjadi error (padanan RAII C++)
            File(namaBerkas).printWriter(Charsets.UTF_8).use { berkas ->
                berkas.println("========================================================================")
                berkas.println("             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN")
                berkas.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
                berkas.println("========================================================================")
                berkas.println("No. Transaksi         : $noTransaksi")
                berkas.println("Waktu Transaksi       : 20/11/2026 14:00 WIB")
                berkas.println("Kasir / Engine        : PBO $VERSI_PROGRAM (Barang, ItemBelanja, Transaksi)")
                berkas.println("Identitas             : $NAMA_PENGEMBANG | $namaMahasiswa ($npmMahasiswa / $kelasMahasiswa)")
                berkas.println("------------------------------------------------------------------------")
                berkas.println(String.format(Locale.ROOT, "%-33s| %3s | %-12s | %-13s",
                    "Nama Barang", "Qty", "Harga", "Subtotal"))
                berkas.println("------------------------------------------------------------------------")
                for (item in daftarItem) {
                    val b = item.getBarang()
                    berkas.println(String.format(
                        Locale.ROOT,
                        "%-33s| %3d | Rp %9s | Rp %10s",
                        b.getNama(),
                        item.getKuantitas(),
                        formatRupiah(b.getHarga().toLong()),
                        formatRupiah(item.hitungSubtotal().toLong())
                    ))
                }
                berkas.println("------------------------------------------------------------------------")
                for (baris in buatRingkasanPembayaran()) {
                    berkas.println(baris)
                }
                berkas.println("========================================================================")
                berkas.println("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.")
                berkas.println("                    Terima Kasih Atas Kunjungan Anda!")
            }
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.")
            return
        }

        println("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'")
    }
}

// ============================================================================
// MODUL ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
// ============================================================================
// Komparasi C++ (Aturan 13):
// Sama seperti C++, Kotlin mengizinkan top-level function (tampilkanHeaderProgram,
// main, dll) berada langsung di luar class tanpa pembungkus class utama seperti Java.

fun tampilkanHeaderProgram() {
    // println() di Kotlin adalah padanan langsung dari std::cout << ... << "\n" di C++
    cetakGarisPemisah('=', 80)
    println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)")
    println("       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)")
    println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    cetakGarisPemisah('=', 80)
    println("Identitas Pengembang : $NAMA_PENGEMBANG")
    cetakGarisPemisah('-', 80)
    println("Identitas Mahasiswa  :")
    println("Nama          : $namaMahasiswa")
    println("NPM           : $npmMahasiswa")
    println("Kelas         : $kelasMahasiswa")
    println("Versi Program : $VERSI_PROGRAM")
    cetakGarisPemisah('-', 80)
}

fun tampilkanFooterProgram() {
    cetakGarisPemisah('=', 80)
    println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
    println("         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.")
    println("Pengembang : $NAMA_PENGEMBANG")
    println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
    println("Versi Program : $VERSI_PROGRAM")
    cetakGarisPemisah('=', 80)
}

// Inisialisasi tepat 4 barang acak master dosen ke MutableList<Barang>
fun inisialisasiKatalog(): MutableList<Barang> {
    return mutableListOf(
        Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30),
        Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25),
        Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35),
        Barang("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45)
    )
}

fun tampilkanTabelEtalase(etalase: List<Barang>) {
    println("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):")
    cetakGarisPemisah('-', 93)
    println("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |")
    cetakGarisPemisah('-', 93)
    for (i in etalase.indices) {
        etalase[i].tampilkanBaris(i + 1)
    }
    cetakGarisPemisah('-', 93)
}

fun buatNomorTransaksi(urutan: Int): String {
    return "TRX261120-" + urutan.toString().padStart(3, '0')
}

// Pembaca bilangan bulat aman: meniru perilaku cin >> + bersihkanInputRusak() di C++
private fun bacaBilanganBulat(hasil: IntArray): Int {
    if (!scanner.hasNext()) {
        return INPUT_EOF
    }
    if (scanner.hasNextInt()) {
        hasil[0] = scanner.nextInt()
        return INPUT_VALID
    }
    scanner.next()
    if (scanner.hasNextLine()) {
        scanner.nextLine()
    }
    return INPUT_INVALID
}

fun layaniTransaksiPelanggan(noUrutTransaksi: Int, etalase: List<Barang>): Int {
    println("\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi <<<")
    val trx = Transaksi(buatNomorTransaksi(noUrutTransaksi))
    val bufferInput = IntArray(1)

    // Loop entri produk ke keranjang belanja milik objek Transaksi
    while (true) {
        tampilkanTabelEtalase(etalase)
        print("Pilih Nomor Barang (1-${etalase.size}) atau 0 untuk Selesai: ")

        val statusPilihan = bacaBilanganBulat(bufferInput)
        if (statusPilihan == INPUT_EOF) {
            return 0
        }
        if (statusPilihan == INPUT_INVALID) {
            println("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.")
            continue
        }
        val pilihan = bufferInput[0]

        if (pilihan == 0) {
            if (trx.isKeranjangKosong()) {
                println("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.")
                continue
            }
            break
        }

        if (pilihan < 1 || pilihan > etalase.size) {
            println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${etalase.size}.")
            continue
        }

        val target = etalase[pilihan - 1]
        print("Masukkan Kuantitas Beli untuk [${target.getNama()}]: ")

        val statusQty = bacaBilanganBulat(bufferInput)
        if (statusQty == INPUT_EOF) {
            return 0
        }
        if (statusQty == INPUT_INVALID) {
            println("[GALAT] Kuantitas harus bilangan bulat positif!")
            continue
        }
        val qty = bufferInput[0]

        if (qty <= 0) {
            println("[GALAT] Kuantitas harus bilangan bulat positif!")
            continue
        }

        if (!trx.tambahItem(target, qty)) {
            println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
            continue
        }

        println("[OK] $qty unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.")
    }

    trx.cetakRingkasanKeranjang()

    // Loop guarding pembayaran tunai hingga nominal uang cukup
    while (true) {
        print("\nMasukkan Uang Tunai Pembayaran (Rp): ")
        val statusBayar = bacaBilanganBulat(bufferInput)
        if (statusBayar == INPUT_EOF) {
            return 0
        }
        if (statusBayar == INPUT_INVALID) {
            println("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.")
            continue
        }
        val bayar = bufferInput[0]

        if (bayar < 0) {
            println("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.")
            continue
        }

        trx.setUangBayar(bayar)
        if (trx.isPembayaranCukup()) {
            break
        }

        val kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar()
        println("[PERINGATAN] Uang kurang sebesar Rp ${formatRupiah(kekurangan.toLong())}! Silakan bayar pas atau lebih.")
    }

    // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
    trx.prosesPelunasan()
    trx.cetakStruk()
    trx.eksporNotaBerkas("struk_${trx.getNoTransaksi()}.txt")

    return trx.hitungTotalTagihan()
}

fun konfirmasiLanjutSesi(): Boolean {
    print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
    val bufferInput = IntArray(1)
    if (bacaBilanganBulat(bufferInput) != INPUT_VALID) {
        return false
    }
    return bufferInput[0] == 1
}

fun tampilkanRekapitulasiShift(totalPelanggan: Int, totalOmset: Int, etalase: List<Barang>) {
    println()
    cetakGarisPemisah('=', 80)
    println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
    cetakGarisPemisah('=', 80)
    println("Total Pelanggan Terlayani : $totalPelanggan Orang")
    println("Total Omset Penjualan     : Rp ${formatRupiah(totalOmset.toLong())}")
    println("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
    cetakGarisPemisah('-', 83)
    println("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |")
    cetakGarisPemisah('-', 83)
    for (i in etalase.indices) {
        val b = etalase[i]
        println(String.format(
            Locale.ROOT,
            "| %2d | %-6s | %-32s | %-18s | %9d |",
            (i + 1), b.getKode(), b.getNama(), b.getKategori(), b.getStok()
        ))
    }
    cetakGarisPemisah('-', 83)
}

// ============================================================================
// FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
// ============================================================================
fun main() {
    tampilkanHeaderProgram()
    val etalase = inisialisasiKatalog()

    var totalPelanggan = 0
    var totalOmset = 0

    do {
        totalPelanggan++
        totalOmset += layaniTransaksiPelanggan(totalPelanggan, etalase)
    } while (konfirmasiLanjutSesi())

    tampilkanRekapitulasiShift(totalPelanggan, totalOmset, etalase)
    tampilkanFooterProgram()
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> tampilkanHeaderProgram()
 *           -> inisialisasiKatalog() [buat 4 objek Barang ke MutableList<Barang>]
 *           -> Loop Sesi Kasir (do-while):
 *              a. Instansiasi Transaksi("TRX261120-00N")
 *              b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
 *                 -> trx.tambahItem(Barang, qty)
 *              c. trx.cetakRingkasanKeranjang() [delegasi ItemBelanja.hitungSubtotal()]
 *              d. Loop Pembayaran: validasi uangBayar >= hitungTotalTagihan()
 *              e. trx.prosesPelunasan() [memotong stok objek Barang asli di Heap]
 *              f. trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *           -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *           -> tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pustaka & Pembeda Kotlin vs C++):
 *    - Null-Safety & Referensi Objek vs std::shared_ptr<Barang>:
 *      * Di C++, ItemBelanja wajib memakai std::shared_ptr<Barang> agar merujuk
 *        objek asli di heap serta butuh pemeriksaan 'if (!barang)' dari null.
 *      * Di Kotlin, setiap class disimpan sebagai referensi di Heap JVM (otomatis
 *        dibersihkan Garbage Collector), dan tipe 'Barang' tanpa tanda '?'
 *        menjamin pada level kompilasi bahwa referensi TIDAK PERNAH bernilai null.
 *    - Referential Equality ('===') vs Structural Equality ('=='):
 *      * Di Kotlin, '==' memanggil '.equals()' (membandingkan isi), sedangkan
 *        '===' membandingkan apakah dua variabel menunjuk ke satu objek fisik
 *        yang sama persis di memori (identik dengan membandingkan alamat pointer).
 *    - List vs MutableList & Enkapsulasi .toList():
 *      * 'MutableList<ItemBelanja>' memungkinkan tambahItem() menambah item secara
 *        dinamis, sedangkan getDaftarItem() mengembalikan salinan List read-only
 *        (.toList()) agar isi keranjang terlindungi dari perubahan pihak luar.
 *    - Extension '.use { ... }' pada File.printWriter(Charsets.UTF_8):
 *      * Berfungsi sebagai blok try-with-resources yang otomatis menutup berkas
 *        setelah selesai menulis, setara dengan RAII std::ofstream di C++.
 *    - Top-Level Function vs Java Class Wrapper:
 *      * Kotlin tidak memaksa 'main()' dibungkus ke dalam class, sehingga struktur
 *        orkestratornya sangat mirip dengan C++ yang mengizinkan fungsi bebas.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menggunakan 'listOf()' alih-alih 'mutableListOf()' untuk daftarItem:
 *      'listOf()' menghasilkan list baca-saja sehingga tidak memiliki method .add().
 *    - Menulis '==' alih-alih '===' saat ingin mengecek identitas objek di Heap:
 *      jika nantinya ada dua objek berbeda dengan isi mirip, '==' bisa menipu.
 *    - Lupa melewatkan 'Charsets.UTF_8' atau Locale.ROOT pada String.format:
 *      pemformatan angka '%,d' bisa berubah menjadi koma/titik tergantung bahasa OS.
 *    - Memanggil scanner.nextLine() langsung setelah hasNextInt() == false tanpa
 *      membuang token salah dengan scanner.next() dapat memicu loop tak berujung.
 * ============================================================================
 */
