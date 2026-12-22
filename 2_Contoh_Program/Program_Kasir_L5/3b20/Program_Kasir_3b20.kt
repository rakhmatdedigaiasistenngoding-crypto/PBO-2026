/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b20 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b20.kt
 * Versi Program : Versi 3b20 (Pewarisan Lanjut: protected & Hierarki Pelanggan)
 *
 * Standar Penamaan Internasional (Kotlin Coding Conventions - JetBrains):
 * - Keyword pewarisan: 'open class' agar dapat di-extend via ': Barang(...)'.
 * - Keyword 'protected': akses langsung dari subclass ke atribut induk.
 * ============================================================================
 */

import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Collections
import java.util.Locale
import java.util.Scanner
import kotlin.math.max

open class Barang(
    @JvmField protected var kode: String,
    @JvmField protected var nama: String,
    @JvmField protected var kategori: String,
    hargaAwal: Int,
    stokAwal: Int
) {
    @JvmField protected var harga: Int = max(0, hargaAwal)
    @JvmField protected var stok: Int = max(0, stokAwal)

    companion object {
        fun formatRupiah(nominal: Long): String {
            if (nominal == 0L) return "0"
            val negatif = nominal < 0L
            val teksAngka = (if (negatif) -nominal else nominal).toString()
            val sb = StringBuilder()
            var penghitung = 0
            for (i in teksAngka.length - 1 downTo 0) {
                sb.append(teksAngka[i])
                penghitung++
                if (penghitung % 3 == 0 && i > 0) sb.append('.')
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

    fun setStok(stokBaru: Int) {
        if (stokBaru >= 0) stok = stokBaru
    }

    fun isStokCukup(kuantitas: Int): Boolean = kuantitas > 0 && kuantitas <= stok
    fun kurangiStok(kuantitas: Int) { if (isStokCukup(kuantitas)) stok -= kuantitas }
    open fun getJenisSubclass(): String = "Barang"

    fun tampilkanBaris(noUrut: Int) {
        println(
            String.format(
                Locale.ROOT,
                "| %2d | %-6s | %-44s | %-18s | %-17s | Rp %9s | %4d |",
                noUrut, kode, nama, kategori, getJenisSubclass(), formatRupiah(harga.toLong()), stok
            )
        )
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
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ROOT)
            val tglExp = LocalDate.parse(tanggalKadaluarsa, formatter)
            val sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), tglExp)
            sisaHari <= sisaHariAmbang
        } catch (_: DateTimeParseException) {
            false
        }
    }

    override fun getJenisSubclass(): String = "BarangKonsumsi"

    override fun tampilkanDetail() {
        println("[Konsumsi] $kode - $nama")
        println("Kategori        : $kategori | Harga: Rp ${formatRupiah(harga.toLong())} | Stok: $stok")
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
    fun setKondisiKemasan(kondisi: String) { if (isKondisiValid(kondisi)) kondisiKemasan = kondisi }
    override fun getJenisSubclass(): String = "BarangRumahTangga"

    override fun tampilkanDetail() {
        println("[Rumah Tangga] $kode - $nama")
        println("Kategori        : $kategori | Harga: Rp ${formatRupiah(harga.toLong())} | Stok: $stok")
        println("Kondisi Kemasan : $kondisiKemasan")
    }
}

open class Pelanggan(
    @JvmField protected var idPelanggan: String,
    @JvmField protected var namaPelanggan: String
) {
    fun getIdPelanggan(): String = idPelanggan
    fun getNamaPelanggan(): String = namaPelanggan
    open fun getJenisPelanggan(): String = "Pelanggan"
    open fun hitungPoinBaru(totalBelanja: Int): Int = 0
    open fun prosesPoinBelanja(totalBelanja: Int): Int = 0
    open fun getRingkasanStatus(): String = "$namaPelanggan [${getJenisPelanggan()}]"
    open fun tampilkanInfo() { println("$idPelanggan | $namaPelanggan | Tipe: ${getJenisPelanggan()}") }
}

class PelangganReguler(idPelanggan: String, namaPelanggan: String) : Pelanggan(idPelanggan, namaPelanggan) {
    override fun getJenisPelanggan(): String = "Reguler"
    override fun hitungPoinBaru(totalBelanja: Int): Int = 0
    override fun tampilkanInfo() {
        println(String.format(Locale.ROOT, "| %-8s | %-16s | %-10s | %-14s | %10s |",
            idPelanggan, namaPelanggan, "Reguler", "-", "0 poin"))
    }
}

class PelangganMember(
    idPelanggan: String,
    namaPelanggan: String,
    private val noMember: String,
    poinAwal: Int
) : Pelanggan(idPelanggan, namaPelanggan) {

    private var poin: Int = max(0, poinAwal)

    companion object {
        const val RUPIAH_PER_POIN = 100
        const val MIN_REDEEM_POIN = 1000
    }

    fun getNoMember(): String = noMember
    fun getPoin(): Int = poin
    override fun getJenisPelanggan(): String = "Member"
    override fun hitungPoinBaru(totalBelanja: Int): Int = max(0, totalBelanja) / RUPIAH_PER_POIN

    override fun prosesPoinBelanja(totalBelanja: Int): Int {
        val poinBaru = hitungPoinBaru(totalBelanja)
        poin += poinBaru
        return poinBaru
    }

    override fun getRingkasanStatus(): String =
        "$namaPelanggan [Member: $noMember | Saldo Poin: ${Barang.formatRupiah(poin.toLong())} poin]"

    override fun tampilkanInfo() {
        println(String.format(Locale.ROOT, "| %-8s | %-16s | %-10s | %-14s | %5s poin |",
            idPelanggan, namaPelanggan, "Member", noMember, Barang.formatRupiah(poin.toLong())))
    }
}

class ItemBelanja(private val barang: Barang, kuantitasAwal: Int) {
    private val kuantitas: Int = max(0, kuantitasAwal)

    fun getBarang(): Barang = barang
    fun getKuantitas(): Int = kuantitas
    fun hitungSubtotal(): Int = barang.getHarga() * kuantitas

    fun tampilkanBarisItem(noUrut: Int) {
        println(
            String.format(
                Locale.ROOT,
                "%d. %-44s x %3d @ Rp %7s = Rp %9s",
                noUrut, barang.getNama(), kuantitas,
                Barang.formatRupiah(barang.getHarga().toLong()),
                Barang.formatRupiah(hitungSubtotal().toLong())
            )
        )
    }
}

class Transaksi(private val noTransaksi: String, private val pelanggan: Pelanggan) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3b20"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"
    }

    private val daftarItem = ArrayList<ItemBelanja>()
    private var uangBayar = 0
    private var poinDidapat = 0

    private fun buatRingkasanPembayaran(): List<String> = listOf(
        "Total Tagihan         : Rp ${Barang.formatRupiah(hitungTotalTagihan().toLong())}",
        "Uang Dibayar          : Rp ${Barang.formatRupiah(uangBayar.toLong())}",
        "Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian().toLong())}",
        "Poin Transaksi Ini    : +${Barang.formatRupiah(poinDidapat.toLong())} poin",
        "Status Pelanggan      : ${pelanggan.getRingkasanStatus()}"
    )

    fun getNoTransaksi(): String = noTransaksi
    fun getUangBayar(): Int = uangBayar
    fun setUangBayar(nominal: Int) { uangBayar = if (nominal >= 0) nominal else 0 }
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
    fun isPembayaranCukup(): Boolean = daftarItem.isNotEmpty() && uangBayar >= hitungTotalTagihan()
    fun hitungKembalian(): Int {
        val total = hitungTotalTagihan()
        return if (uangBayar >= total) uangBayar - total else 0
    }

    fun prosesPelunasan() {
        if (!isPembayaranCukup()) return
        for (item in daftarItem) item.getBarang().kurangiStok(item.getKuantitas())
        poinDidapat = pelanggan.prosesPoinBelanja(hitungTotalTagihan())
    }

    fun cetakRingkasanKeranjang() {
        println("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):")
        println("-".repeat(82))
        daftarItem.forEachIndexed { i, item -> item.tampilkanBarisItem(i + 1) }
        println("-".repeat(82))
        println("TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(hitungTotalTagihan().toLong())}")
    }

    fun cetakStruk() {
        println()
        println("=".repeat(82))
        println("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        println("=".repeat(82))
        println("No. Transaksi         : $noTransaksi")
        println("Waktu Transaksi       : 30/11/2026 14:00 WIB")
        println("Pelanggan             : ${pelanggan.getNamaPelanggan()} (${pelanggan.getJenisPelanggan()})")
        println("-".repeat(82))
        daftarItem.forEachIndexed { i, item -> item.tampilkanBarisItem(i + 1) }
        println("-".repeat(82))
        for (baris in buatRingkasanPembayaran()) println(baris)
        println("=".repeat(82))
    }

    fun eksporNotaBerkas(namaBerkas: String) {
        try {
            PrintWriter(OutputStreamWriter(FileOutputStream(namaBerkas), StandardCharsets.UTF_8)).use { berkas ->
                berkas.print("==================================================================================\n")
                berkas.print("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
                berkas.print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
                berkas.print("==================================================================================\n")
                berkas.print("No. Transaksi         : $noTransaksi\n")
                berkas.print("Waktu Transaksi       : 30/11/2026 14:00 WIB\n")
                berkas.print("Kasir / Engine        : PBO $VERSI_PROGRAM (Pewarisan protected & Hierarki Pelanggan)\n")
                berkas.print("Identitas             : $NAMA_PENGEMBANG | $namaMahasiswa ($npmMahasiswa / $kelasMahasiswa)\n")
                berkas.print("----------------------------------------------------------------------------------\n")
                berkas.printf(Locale.ROOT, "%-44s| %3s | %-12s | %-13s\n", "Nama Barang", "Qty", "Harga", "Subtotal")
                berkas.print("----------------------------------------------------------------------------------\n")
                for (item in daftarItem) {
                    val b = item.getBarang()
                    berkas.printf(
                        Locale.ROOT, "%-44s| %3d | Rp %9s | Rp %10s\n",
                        b.getNama(), item.getKuantitas(),
                        Barang.formatRupiah(b.getHarga().toLong()),
                        Barang.formatRupiah(item.hitungSubtotal().toLong())
                    )
                }
                berkas.print("----------------------------------------------------------------------------------\n")
                for (baris in buatRingkasanPembayaran()) berkas.print("$baris\n")
                berkas.print("==================================================================================\n")
                berkas.print("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
                berkas.print("                      Terima Kasih Atas Kunjungan Anda!\n")
            }
            println("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'")
        } catch (_: IOException) {
            println("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.")
        }
    }
}

class Kasir(private val prefixTransaksi: String) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3b20"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"

        private const val INPUT_VALID = 1
        private const val INPUT_INVALID = 0
        private const val INPUT_EOF = -1
    }

    private val etalase = ArrayList<Barang>()
    private val daftarPelanggan = ArrayList<Pelanggan>()
    private var totalPelangganTerlayani = 0
    private var totalOmsetShift = 0
    private val scanner = Scanner(System.`in`)

    init {
        inisialisasiKatalog()
        inisialisasiPelanggan()
    }

    private fun inisialisasiKatalog() {
        etalase.clear()
        etalase.add(BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK"))
        etalase.add(BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "20-08-2027"))
        etalase.add(BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_RINGAN"))
        etalase.add(BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "15-12-2026"))
    }

    private fun inisialisasiPelanggan() {
        daftarPelanggan.clear()
        daftarPelanggan.add(PelangganReguler("PLG-01", "Ibu Sari"))
        daftarPelanggan.add(PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200))
    }

    private fun buatNomorTransaksi(urutan: Int): String = String.format(Locale.ROOT, "%s%03d", prefixTransaksi, urutan)

    private fun bacaBilanganBulat(hasil: IntArray): Int {
        if (!scanner.hasNext()) return INPUT_EOF
        if (scanner.hasNextInt()) {
            hasil[0] = scanner.nextInt()
            return INPUT_VALID
        }
        scanner.next()
        if (scanner.hasNextLine()) scanner.nextLine()
        return INPUT_INVALID
    }

    private fun konfirmasiLanjutSesi(): Boolean {
        print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
        val buf = IntArray(1)
        return bacaBilanganBulat(buf) == INPUT_VALID && buf[0] == 1
    }

    private fun pilihPelanggan(): Pelanggan? {
        val buf = IntArray(1)
        while (true) {
            tampilkanDaftarPelanggan()
            print("Pilih Nomor Pelanggan (1-${daftarPelanggan.size}): ")
            val st = bacaBilanganBulat(buf)
            if (st == INPUT_EOF) return null
            if (st == INPUT_INVALID || buf[0] < 1 || buf[0] > daftarPelanggan.size) {
                println("[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-${daftarPelanggan.size}.")
                continue
            }
            return daftarPelanggan[buf[0] - 1]
        }
    }

    fun tampilkanHeaderProgram() {
        println("=".repeat(82))
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b20)")
        println("        PBO ENGINE: PROTECTED & HIERARKI PELANGGAN (REGULER VS MEMBER)")
        println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
        println("=".repeat(82))
        println("Identitas Pengembang : $NAMA_PENGEMBANG")
        println("-".repeat(82))
        println("Identitas Mahasiswa  :")
        println("Nama          : $namaMahasiswa")
        println("NPM           : $npmMahasiswa")
        println("Kelas         : $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        println("-".repeat(82))
    }

    fun tampilkanFooterProgram() {
        println("=".repeat(82))
        println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        println("         Program Kasir 3b20 Selesai Dieksekusi dengan Bersih & Tertib.")
        println("Pengembang : $NAMA_PENGEMBANG")
        println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        println("=".repeat(82))
    }

    fun tampilkanDetailKatalog() {
        println("\nINSPEKSI DETAIL SUBCLASS (AKSES ATRIBUT PROTECTED INDUK):")
        println("-".repeat(82))
        for (b in etalase) {
            b.tampilkanDetail()
            println("-".repeat(82))
        }
    }

    fun tampilkanDaftarPelanggan() {
        println("\nDAFTAR PELANGGAN TERDAFTAR (HIERARKI PELANGGAN):")
        println("-".repeat(69))
        println("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |")
        println("-".repeat(69))
        daftarPelanggan.forEachIndexed { i, p ->
            print(String.format(Locale.ROOT, "| %2d ", i + 1))
            p.tampilkanInfo()
        }
        println("-".repeat(69))
    }

    fun tampilkanTabelEtalase() {
        println("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):")
        println("-".repeat(118))
        println("| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |")
        println("-".repeat(118))
        etalase.forEachIndexed { i, b -> b.tampilkanBaris(i + 1) }
        println("-".repeat(118))
    }

    fun prosesSatuPelanggan(noUrutTransaksi: Int): Int {
        println("\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi <<<")
        val pelanggan = pilihPelanggan() ?: return 0
        println("[INFO] Melayani: ${pelanggan.getRingkasanStatus()}")

        val trx = Transaksi(buatNomorTransaksi(noUrutTransaksi), pelanggan)
        val buf = IntArray(1)

        while (true) {
            tampilkanTabelEtalase()
            print("Pilih Nomor Barang (1-${etalase.size}) atau 0 untuk Selesai: ")
            val stPil = bacaBilanganBulat(buf)
            if (stPil == INPUT_EOF) return 0
            if (stPil == INPUT_INVALID) {
                println("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.")
                continue
            }
            val pilihan = buf[0]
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
            val stQty = bacaBilanganBulat(buf)
            if (stQty == INPUT_EOF) return 0
            if (stQty == INPUT_INVALID || buf[0] <= 0) {
                println("[GALAT] Kuantitas harus bilangan bulat positif!")
                continue
            }
            val qty = buf[0]
            if (!trx.tambahItem(target, qty)) {
                println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
                continue
            }
            println("[OK] $qty unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.")
        }

        trx.cetakRingkasanKeranjang()

        while (true) {
            print("\nMasukkan Uang Tunai Pembayaran (Rp): ")
            val stBayar = bacaBilanganBulat(buf)
            if (stBayar == INPUT_EOF) return 0
            if (stBayar == INPUT_INVALID) {
                println("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.")
                continue
            }
            val bayar = buf[0]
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
        println()
        println("=".repeat(82))
        println("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN")
        println("=".repeat(82))
        println("Total Pelanggan Terlayani : $totalPelangganTerlayani Orang")
        println("Total Omset Penjualan     : Rp ${Barang.formatRupiah(totalOmsetShift.toLong())}")
        println("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
        println("-".repeat(95))
        println("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |")
        println("-".repeat(95))
        etalase.forEachIndexed { i, b ->
            println(String.format(Locale.ROOT, "| %2d | %-6s | %-44s | %-18s | %9d |",
                i + 1, b.getKode(), b.getNama(), b.getKategori(), b.getStok()))
        }
        println("-".repeat(95))
        tampilkanDaftarPelanggan()
    }

    fun jalankanShift() {
        tampilkanHeaderProgram()
        tampilkanDetailKatalog()
        do {
            totalPelangganTerlayani++
            totalOmsetShift += prosesSatuPelanggan(totalPelangganTerlayani)
        } while (konfirmasiLanjutSesi())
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
 *         -> tampilkanDetailKatalog() -> Loop Shift (pilihPelanggan -> Transaksi)
 *         -> prosesPelunasan() [kurangi stok + prosesPoinBelanja()]
 *         -> tampilkanRekapitulasiShift() -> tampilkanFooterProgram().
 *
 * 2. Catatan Teknis Visibilitas 'protected' vs 'private':
 *    - Atribut 'protected' pada superclass dapat diakses langsung oleh subclass
 *      tanpa harus melewati method getter.
 *    - Namun dari luar hierarki (seperti 'ItemBelanja' / 'Transaksi'), tetap
 *      biasakan memakai getter publik untuk menjaga abstraksi antarkelas.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menggunakan operator modulo '%' untuk menghitung poin alih-alih pembagian
 *      bulat '/' (seharusnya totalBelanja / 100, bukan totalBelanja % 100).
 *    - Lupa memanggil konstruktor induk (super / base) di konstruktor
 *      PelangganReguler maupun PelangganMember.
 * ============================================================================
 */
