/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b10.kt
 * Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)
 *
 * Catatan Edukasi Kotlin:
 * - Di Kotlin, class & method bersifat 'final' secara default. Agar dapat
 *   diwarisi/di-override, superclass 'Barang' dan methodnya wajib memakai 'open'.
 * ============================================================================
 */

import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.Scanner

open class Barang(
    private val kode: String,
    private val nama: String,
    private val kategori: String,
    hargaAwal: Int,
    stokAwal: Int
) {
    private val harga: Int = maxOf(0, hargaAwal)
    private var stok: Int = maxOf(0, stokAwal)

    companion object {
        fun formatRupiah(nominal: Long): String {
            if (nominal == 0L) return "0"
            val negatif = nominal < 0
            val teks = kotlin.math.abs(nominal).toString()
            val sb = StringBuilder()
            var hitung = 0
            for (i in teks.length - 1 downTo 0) {
                sb.append(teks[i])
                hitung++
                if (hitung % 3 == 0 && i > 0) sb.append('.')
            }
            val hasil = sb.reverse().toString()
            return if (negatif) "-$hasil" else hasil
        }
    }

    fun getKode(): String = kode
    fun getNama(): String = nama
    fun getKategori(): String = kategori
    fun getHarga(): Int = harga
    fun getStok(): Int = stok
    fun setStok(stokBaru: Int) { if (stokBaru >= 0) stok = stokBaru }
    fun isStokCukup(kuantitas: Int): Boolean = kuantitas in 1..stok
    fun kurangiStok(kuantitas: Int) { if (isStokCukup(kuantitas)) stok -= kuantitas }
    open fun getJenisSubclass(): String = "Barang"

    fun tampilkanBaris(noUrut: Int) {
        println(String.format(
            Locale.ROOT,
            "| %2d | %-6s | %-40s | %-18s | %-17s | Rp %9s | %4d |",
            noUrut, kode, nama, kategori, getJenisSubclass(), formatRupiah(harga.toLong()), stok
        ))
    }

    open fun tampilkanDetail() {
        println("Kode            : $kode")
        println("Nama            : $nama")
        println("Kategori        : $kategori")
        println("Harga           : Rp ${formatRupiah(harga.toLong())} (Stok: $stok)")
    }
}

class BarangKonsumsi(
    kode: String,
    nama: String,
    kategori: String,
    harga: Int,
    stok: Int,
    private val tanggalKadaluarsa: String
) : Barang(kode, nama, kategori, harga, stok) {

    fun getTanggalKadaluarsa(): String = tanggalKadaluarsa

    fun isMendekatiKadaluarsa(sisaHariAmbang: Int): Boolean {
        return try {
            val fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ROOT)
            val tglExp = LocalDate.parse(tanggalKadaluarsa, fmt)
            ChronoUnit.DAYS.between(LocalDate.now(), tglExp) <= sisaHariAmbang
        } catch (_: DateTimeParseException) {
            false
        }
    }

    override fun getJenisSubclass(): String = "BarangKonsumsi"

    override fun tampilkanDetail() {
        super.tampilkanDetail()
        println("Tgl. Kadaluarsa : $tanggalKadaluarsa")
        if (isMendekatiKadaluarsa(30)) {
            println("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!")
        }
    }
}

class BarangRumahTangga(
    kode: String,
    nama: String,
    kategori: String,
    harga: Int,
    stok: Int,
    kondisiAwal: String
) : Barang(kode, nama, kategori, harga, stok) {

    private var kondisiKemasan: String = if (isKondisiValid(kondisiAwal)) kondisiAwal else "BAIK"

    companion object {
        private fun isKondisiValid(kondisi: String): Boolean =
            kondisi == "BAIK" || kondisi == "RUSAK_RINGAN" || kondisi == "RUSAK_BERAT"
    }

    fun getKondisiKemasan(): String = kondisiKemasan

    fun setKondisiKemasan(kondisi: String) {
        if (isKondisiValid(kondisi)) kondisiKemasan = kondisi
    }

    override fun getJenisSubclass(): String = "BarangRumahTangga"

    override fun tampilkanDetail() {
        super.tampilkanDetail()
        println("Kondisi Kemasan : $kondisiKemasan")
    }
}

class ItemBelanja(private val barang: Barang, private val kuantitas: Int) {
    fun getBarang(): Barang = barang
    fun getKuantitas(): Int = kuantitas
    fun hitungSubtotal(): Int = barang.getHarga() * maxOf(0, kuantitas)

    fun tampilkanBarisItem(noUrut: Int) {
        println(String.format(
            Locale.ROOT,
            "%d. %-40s x %3d @ Rp %7s = Rp %9s",
            noUrut, barang.getNama(), kuantitas,
            Barang.formatRupiah(barang.getHarga().toLong()),
            Barang.formatRupiah(hitungSubtotal().toLong())
        ))
    }
}

class Transaksi(private val noTransaksi: String) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3b10"
        private const val NAMA_MAHASISWA = "Budi Santoso"
        private const val NPM_MAHASISWA = "22081010099"
        private const val KELAS_MAHASISWA = "IF-26-PBO"
    }

    private val daftarItem = mutableListOf<ItemBelanja>()
    private var uangBayar = 0

    fun getNoTransaksi(): String = noTransaksi
    fun getUangBayar(): Int = uangBayar
    fun setUangBayar(nominal: Int) { uangBayar = maxOf(0, nominal) }
    fun isKeranjangKosong(): Boolean = daftarItem.isEmpty()

    fun tambahItem(barang: Barang, kuantitas: Int): Boolean {
        if (kuantitas <= 0) return false
        var totalQty = kuantitas
        for (item in daftarItem) {
            if (item.getBarang() === barang) totalQty += item.getKuantitas()
        }
        if (!barang.isStokCukup(totalQty)) return false
        daftarItem.add(ItemBelanja(barang, kuantitas))
        return true
    }

    fun hitungTotalTagihan(): Int = daftarItem.sumOf { it.hitungSubtotal() }
    fun isPembayaranCukup(): Boolean = !isKeranjangKosong() && uangBayar >= hitungTotalTagihan()
    fun hitungKembalian(): Int {
        val total = hitungTotalTagihan()
        return if (uangBayar >= total) uangBayar - total else 0
    }

    fun prosesPelunasan() {
        if (!isPembayaranCukup()) return
        for (item in daftarItem) item.getBarang().kurangiStok(item.getKuantitas())
    }

    fun cetakRingkasanKeranjang() {
        println("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):")
        println("-".repeat(78))
        daftarItem.forEachIndexed { idx, item -> item.tampilkanBarisItem(idx + 1) }
        println("-".repeat(78))
        println("TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(hitungTotalTagihan().toLong())}")
    }

    fun cetakStruk() {
        println("\n" + "=".repeat(78))
        println("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        println("=".repeat(78))
        println("No. Transaksi         : $noTransaksi")
        println("Waktu Transaksi       : 30/11/2026 14:00 WIB")
        println("-".repeat(78))
        daftarItem.forEachIndexed { idx, item -> item.tampilkanBarisItem(idx + 1) }
        println("-".repeat(78))
        println("Total Tagihan         : Rp ${Barang.formatRupiah(hitungTotalTagihan().toLong())}")
        println("Uang Dibayar          : Rp ${Barang.formatRupiah(uangBayar.toLong())}")
        println("Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian().toLong())}")
        println("=".repeat(78))
    }

    fun eksporNotaBerkas(namaBerkas: String) {
        val sb = StringBuilder()
        sb.append("=".repeat(78)).append('\n')
        sb.append("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
        sb.append("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
        sb.append("=".repeat(78)).append('\n')
        sb.append("No. Transaksi         : $noTransaksi\n")
        sb.append("Waktu Transaksi       : 30/11/2026 14:00 WIB\n")
        sb.append("Kasir / Engine        : PBO $VERSI_PROGRAM (Pewarisan: BarangKonsumsi & BarangRumahTangga)\n")
        sb.append("Identitas             : $NAMA_PENGEMBANG | $NAMA_MAHASISWA ($NPM_MAHASISWA / $KELAS_MAHASISWA)\n")
        sb.append("-".repeat(78)).append('\n')
        sb.append(String.format(Locale.ROOT, "%-40s| %3s | %-12s | %-13s\n", "Nama Barang", "Qty", "Harga", "Subtotal"))
        sb.append("-".repeat(78)).append('\n')
        for (item in daftarItem) {
            val b = item.getBarang()
            sb.append(String.format(
                Locale.ROOT, "%-40s| %3d | Rp %9s | Rp %10s\n",
                b.getNama(), item.getKuantitas(),
                Barang.formatRupiah(b.getHarga().toLong()),
                Barang.formatRupiah(item.hitungSubtotal().toLong())
            ))
        }
        sb.append("-".repeat(78)).append('\n')
        sb.append("Total Tagihan         : Rp ${Barang.formatRupiah(hitungTotalTagihan().toLong())}\n")
        sb.append("Uang Dibayar          : Rp ${Barang.formatRupiah(uangBayar.toLong())}\n")
        sb.append("Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian().toLong())}\n")
        sb.append("=".repeat(78)).append('\n')
        sb.append("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
        sb.append("                      Terima Kasih Atas Kunjungan Anda!\n")
        try {
            File(namaBerkas).writeText(sb.toString(), Charsets.UTF_8)
            println("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'")
        } catch (_: Exception) {
            println("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.")
        }
    }
}

class Kasir(private val prefixTransaksi: String) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3b10"
        private const val NAMA_MAHASISWA = "Budi Santoso"
        private const val NPM_MAHASISWA = "22081010099"
        private const val KELAS_MAHASISWA = "IF-26-PBO"
    }

    private val etalase = mutableListOf<Barang>()
    private val scanner = Scanner(System.`in`)
    private var totalPelanggan = 0
    private var totalOmset = 0

    init {
        inisialisasiKatalog()
    }

    private fun inisialisasiKatalog() {
        etalase.clear()
        etalase.add(BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "BAIK"))
        etalase.add(BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "15-06-2027"))
        etalase.add(BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"))
        etalase.add(BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "05-12-2026"))
    }

    private fun bacaBilanganBulat(prompt: String): Int? {
        while (true) {
            print(prompt)
            if (!scanner.hasNext()) return null
            if (scanner.hasNextInt()) return scanner.nextInt()
            scanner.next()
            println("[GALAT] Input harus berupa bilangan bulat!")
        }
    }

    fun tampilkanHeaderProgram() {
        println("=".repeat(80))
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)")
        println("        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)")
        println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
        println("=".repeat(80))
        println("Identitas Pengembang : $NAMA_PENGEMBANG")
        println("-".repeat(80))
        println("Identitas Mahasiswa  :")
        println("Nama          : $NAMA_MAHASISWA")
        println("NPM           : $NPM_MAHASISWA")
        println("Kelas         : $KELAS_MAHASISWA")
        println("Versi Program : $VERSI_PROGRAM")
        println("-".repeat(80))
    }

    fun tampilkanFooterProgram() {
        println("=".repeat(80))
        println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        println("         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.")
        println("Pengembang : $NAMA_PENGEMBANG")
        println("Mahasiswa  : $NAMA_MAHASISWA | NPM: $NPM_MAHASISWA | Kelas: $KELAS_MAHASISWA")
        println("Versi Program : $VERSI_PROGRAM")
        println("=".repeat(80))
    }

    fun tampilkanDetailKatalog() {
        println("\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override tampilkanDetail):")
        println("-".repeat(80))
        for (b in etalase) {
            b.tampilkanDetail()
            println("-".repeat(80))
        }
    }

    fun tampilkanTabelEtalase() {
        println("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):")
        println("-".repeat(114))
        println("| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |")
        println("-".repeat(114))
        etalase.forEachIndexed { idx, b -> b.tampilkanBaris(idx + 1) }
        println("-".repeat(114))
    }

    fun prosesSatuPelanggan(noUrut: Int): Int {
        println("\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrut <<<")
        val trx = Transaksi(String.format(Locale.ROOT, "%s%03d", prefixTransaksi, noUrut))
        while (true) {
            tampilkanTabelEtalase()
            val pilihan = bacaBilanganBulat("Pilih Nomor Barang (1-${etalase.size}) atau 0 untuk Selesai: ") ?: return 0
            if (pilihan == 0) {
                if (trx.isKeranjangKosong()) {
                    println("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.")
                    continue
                }
                break
            }
            if (pilihan !in 1..etalase.size) {
                println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${etalase.size}.")
                continue
            }
            val target = etalase[pilihan - 1]
            val qty = bacaBilanganBulat("Masukkan Kuantitas Beli untuk [${target.getNama()}]: ") ?: return 0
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
        while (true) {
            val bayar = bacaBilanganBulat("\nMasukkan Uang Tunai Pembayaran (Rp): ") ?: return 0
            if (bayar < 0) {
                println("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.")
                continue
            }
            trx.setUangBayar(bayar)
            if (trx.isPembayaranCukup()) break
            val kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar()
            println("[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan.toLong())}! Silakan bayar pas atau lebih.")
        }
        trx.prosesPelunasan()
        trx.cetakStruk()
        trx.eksporNotaBerkas("struk_${trx.getNoTransaksi()}.txt")
        return trx.hitungTotalTagihan()
    }

    fun tampilkanRekapitulasiShift() {
        println("\n" + "=".repeat(80))
        println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
        println("=".repeat(80))
        println("Total Pelanggan Terlayani : $totalPelanggan Orang")
        println("Total Omset Penjualan     : Rp ${Barang.formatRupiah(totalOmset.toLong())}")
        println("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
        println("-".repeat(91))
        println("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |")
        println("-".repeat(91))
        etalase.forEachIndexed { idx, b ->
            println(String.format(Locale.ROOT, "| %2d | %-6s | %-40s | %-18s | %9d |",
                idx + 1, b.getKode(), b.getNama(), b.getKategori(), b.getStok()))
        }
        println("-".repeat(91))
    }

    fun jalankanShift() {
        tampilkanHeaderProgram()
        tampilkanDetailKatalog()
        while (true) {
            totalPelanggan++
            totalOmset += prosesSatuPelanggan(totalPelanggan)
            val lanjut = bacaBilanganBulat("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
            if (lanjut != 1) break
        }
        tampilkanRekapitulasiShift()
        tampilkanFooterProgram()
    }
}

fun main() {
    val kasir = Kasir("TRX261130-")
    kasir.jalankanShift()
}
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main -> Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *         -> tampilkanDetailKatalog() [uji @Override tampilkanDetail()]
 *         -> Loop Shift -> prosesSatuPelanggan() -> rekapitulasi & footer.
 *
 * 2. Catatan Teknis Pewarisan (Inheritance):
 *    - Subclass mewarisi seluruh method publik & perilaku superclass 'Barang'.
 *    - Konstruktor subclass wajib memanggil konstruktor induk (super / base)
 *      lebih dulu agar atribut privat induk terinisialisasi sempurna.
 *    - Upcasting: koleksi bertipe 'Barang' dapat menyimpan 'BarangKonsumsi' dan
 *      'BarangRumahTangga' tanpa perlu mengubah 'ItemBelanja' atau 'Transaksi'.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh perintah lain sebelum pemanggilan konstruktor induk (super/base).
 *    - Mengakses langsung atribut 'private' milik superclass dari subclass
 *      (seharusnya lewat getter seperti getHarga() atau getNama()).
 * ============================================================================
 */
