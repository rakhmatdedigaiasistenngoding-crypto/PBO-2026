/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c30 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c30.kt
 * Versi Program : Versi 3c30 (Polimorfisme Lanjut: `is` & Smart Cast / Safe Downcasting)
 *
 * Deskripsi & Evolusi dari Versi 3c20 ke Versi 3c30:
 * Melanjutkan dynamic dispatch (3c20), Versi 3c30 mempraktikkan pemeriksaan
 * tipe runtime dengan `is` (setara `instanceof` di Java) sebelum smart cast:
 * 1. Downcasting Produk (`Transaksi.formatInfoKhususSubclass(b: Barang?)`):
 *    - `BarangKonsumsi`    -> `[Info Konsumsi | Exp: <tanggalKadaluarsa>]`
 *    - `BarangRumahTangga` -> `[Info Rumah Tangga | Kemasan: <kondisiKemasan>]`
 *    - Dicetak langsung di bawah setiap item pada struk terminal & nota `.txt`.
 * 2. Downcasting Pelanggan (`Pelanggan` -> `PelangganMember`):
 *    - Menambahkan `PelangganMember.redeemPoin(jumlahPoin: Int)` dengan syarat
 *      minimal 1.000 poin (`MIN_REDEEM_POIN`), `1 poin = Rp 1`.
 *    - `Kasir` & `Transaksi` memakai `is PelangganMember` / `!is PelangganMember`
 *      saat checkout untuk menawarkan penukaran poin langsung, lalu menghitung
 *      perolehan poin baru dari `hitungTotalAkhir()` setelah potongan poin.
 * 3. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG10 : Sirup Marjan Boudoin Cocopandan 460 ml (BarangKonsumsi, DISKON 20%)
 *    - BRG19 : Cairan Pencuci Piring Jeruk Nipis 750 ml (BarangRumahTangga, DISKON 15%)
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, TIDAK LAYAK)
 *
 * Komparasi Singkat dengan Java / C++:
 * - Di Kotlin, pemeriksaan `if (b is BarangKonsumsi)` otomatis memicu *smart cast*
 *   sehingga `b.getTanggalKadaluarsa()` dapat dipanggil langsung tanpa cast manual
 *   `(BarangKonsumsi) b`, sehingga bebas `ClassCastException`.
 * - Pemeriksaan negatif `if (pelanggan !is PelangganMember) return ...` juga
 *   otomatis melakukan smart cast pada baris-baris setelahnya (early return).
 *
 * Standar Penamaan Internasional (Kotlin Coding Conventions - JetBrains):
 * - Class : PascalCase (`BarangKonsumsi`, `BarangRumahTangga`, `PelangganMember`)
 * - Function/Property : camelCase (`redeemPoin`, `formatInfoKhususSubclass`, `hitungTotalAkhir`)
 * - Konstanta : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `TANGGAL_REFERENSI`)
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
import java.util.Locale
import java.util.Scanner
import kotlin.math.max

// ============================================================================
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA
// ============================================================================

open class Barang(
    @JvmField protected var kode: String,
    @JvmField protected var nama: String,
    @JvmField protected var kategori: String,
    hargaAwal: Int,
    stokAwal: Int
) {
    // @JvmField agar bytecode JVM mengekspos field protected langsung ke subclass (konsisten dengan Java/C++)
    @JvmField protected var harga: Int = max(0, hargaAwal)
    @JvmField protected var stok: Int = max(0, stokAwal)

    companion object {
        fun formatRupiah(nominal: Long): String {
            if (nominal == 0L) return "0"
            val negatif = nominal < 0L
            val teksAngka = (if (negatif) -nominal else nominal).toString()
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
    }

    fun getKode(): String = kode
    fun getNama(): String = nama
    fun getKategori(): String = kategori
    fun getHarga(): Int = harga
    fun getStok(): Int = stok

    fun setStok(stokBaru: Int) {
        if (stokBaru >= 0) {
            stok = stokBaru
        }
    }

    fun isStokCukup(kuantitas: Int): Boolean = kuantitas > 0 && kuantitas <= stok

    fun kurangiStok(kuantitas: Int) {
        if (isStokCukup(kuantitas)) {
            stok -= kuantitas
        }
    }

    open fun isLayakJual(): Boolean = stok > 0
    open fun hitungHargaJual(): Int = harga
    open fun getLabelStatusJual(): String = if (isLayakJual()) "LAYAK" else "TIDAK LAYAK"
    open fun getJenisSubclass(): String = "Barang"

    fun tampilkanBaris(noUrut: Int) {
        println(
            String.format(
                Locale.ROOT,
                "| %2d | %-6s | %-44s | %-17s | Rp %9s | %4d | %-11s |",
                noUrut,
                kode,
                nama,
                getJenisSubclass(),
                formatRupiah(hitungHargaJual().toLong()),
                stok,
                getLabelStatusJual()
            )
        )
    }

    open fun tampilkanDetail() {
        println("Kode            : $kode")
        println("Nama            : $nama")
        println("Kategori        : $kategori")
        println(
            "Harga Normal    : Rp ${formatRupiah(harga.toLong())}" +
                " | Harga Jual: Rp ${formatRupiah(hitungHargaJual().toLong())}" +
                " | Stok: $stok"
        )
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

    companion object {
        // Tanggal referensi deterministik sesuai tanggal shift agar paritas 9 bahasa identik
        val TANGGAL_REFERENSI: LocalDate = LocalDate.of(2026, 12, 1)
    }

    fun getTanggalKadaluarsa(): String = tanggalKadaluarsa

    fun hitungSisaHari(): Long {
        return try {
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ROOT)
            val tglExp = LocalDate.parse(tanggalKadaluarsa, formatter)
            ChronoUnit.DAYS.between(TANGGAL_REFERENSI, tglExp)
        } catch (_: DateTimeParseException) {
            Long.MAX_VALUE
        }
    }

    fun isMendekatiKadaluarsa(sisaHariAmbang: Int): Boolean {
        val sisa = hitungSisaHari()
        return sisa in 0L..sisaHariAmbang.toLong()
    }

    override fun isLayakJual(): Boolean = super.isLayakJual() && hitungSisaHari() >= 0L

    override fun hitungHargaJual(): Int {
        if (isLayakJual() && hitungSisaHari() <= 14L) {
            return (harga * 80) / 100
        }
        return harga
    }

    override fun getLabelStatusJual(): String {
        if (!isLayakJual()) {
            return "TIDAK LAYAK"
        }
        if (hitungSisaHari() <= 14L) {
            return "DISKON 20%"
        }
        return "LAYAK"
    }

    override fun getJenisSubclass(): String = "BarangKonsumsi"

    override fun tampilkanDetail() {
        println("[Konsumsi] $kode - $nama")
        println(
            "Harga Normal    : Rp ${formatRupiah(harga.toLong())}" +
                " | Harga Jual: Rp ${formatRupiah(hitungHargaJual().toLong())}" +
                " | Stok: $stok"
        )
        println("Tgl. Kadaluarsa : $tanggalKadaluarsa | Status Jual: ${getLabelStatusJual()}")
        if (!isLayakJual()) {
            println("[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!")
        } else if (isMendekatiKadaluarsa(14)) {
            println("[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!")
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

    constructor(
        kode: String,
        nama: String,
        kategori: String,
        harga: Int,
        stok: Int
    ) : this(kode, nama, kategori, harga, stok, "BAIK")

    companion object {
        private fun isKondisiValid(kondisi: String): Boolean =
            kondisi == "BAIK" || kondisi == "RUSAK_RINGAN" || kondisi == "RUSAK_BERAT"
    }

    fun getKondisiKemasan(): String = kondisiKemasan

    fun setKondisiKemasan(kondisi: String) {
        if (isKondisiValid(kondisi)) {
            kondisiKemasan = kondisi
        }
    }

    override fun isLayakJual(): Boolean = super.isLayakJual() && kondisiKemasan != "RUSAK_BERAT"

    override fun hitungHargaJual(): Int {
        if (kondisiKemasan == "RUSAK_RINGAN") {
            return (harga * 85) / 100
        }
        return harga
    }

    override fun getLabelStatusJual(): String {
        if (!isLayakJual()) {
            return "TIDAK LAYAK"
        }
        if (kondisiKemasan == "RUSAK_RINGAN") {
            return "DISKON 15%"
        }
        return "LAYAK"
    }

    override fun getJenisSubclass(): String = "BarangRumahTangga"

    override fun tampilkanDetail() {
        println("[Rumah Tangga] $kode - $nama")
        println(
            "Harga Normal    : Rp ${formatRupiah(harga.toLong())}" +
                " | Harga Jual: Rp ${formatRupiah(hitungHargaJual().toLong())}" +
                " | Stok: $stok"
        )
        println("Kondisi Kemasan : $kondisiKemasan | Status Jual: ${getLabelStatusJual()}")
        if (kondisiKemasan == "RUSAK_RINGAN") {
            println("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!")
        } else if (kondisiKemasan == "RUSAK_BERAT") {
            println("[DITOLAK] Kemasan rusak berat, dilarang dijual!")
        }
    }
}

// ============================================================================
// HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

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

    open fun tampilkanInfo() {
        println("$idPelanggan | $namaPelanggan | Tipe: ${getJenisPelanggan()}")
    }
}

class PelangganReguler(
    idPelanggan: String,
    namaPelanggan: String
) : Pelanggan(idPelanggan, namaPelanggan) {

    override fun getJenisPelanggan(): String = "Reguler"
    override fun hitungPoinBaru(totalBelanja: Int): Int = 0

    override fun tampilkanInfo() {
        println(
            String.format(
                Locale.ROOT,
                "| %-8s | %-16s | %-10s | %-14s | %10s |",
                idPelanggan, namaPelanggan, "Reguler", "-", "0 poin"
            )
        )
    }
}

class PelangganMember(
    idPelanggan: String,
    namaPelanggan: String,
    private val noMember: String,
    poinAwal: Int
) : Pelanggan(idPelanggan, namaPelanggan) {

    private var poin: Int = max(0, poinAwal)

    constructor(
        idPelanggan: String,
        namaPelanggan: String,
        noMember: String
    ) : this(idPelanggan, namaPelanggan, noMember, 0)

    companion object {
        const val RUPIAH_PER_POIN = 100
        const val MIN_REDEEM_POIN = 1000
    }

    fun getNoMember(): String = noMember
    fun getPoin(): Int = poin

    // Method khusus subclass: menukar poin menjadi potongan tagihan (1 poin = Rp 1)
    fun redeemPoin(jumlahPoin: Int): Int {
        if (jumlahPoin <= 0 || jumlahPoin < MIN_REDEEM_POIN || jumlahPoin > poin) {
            return 0
        }
        poin -= jumlahPoin
        return jumlahPoin
    }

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
        println(
            String.format(
                Locale.ROOT,
                "| %-8s | %-16s | %-10s | %-14s | %5s poin |",
                idPelanggan, namaPelanggan, "Member", noMember, Barang.formatRupiah(poin.toLong())
            )
        )
    }
}

// ============================================================================
// ITEMBELANJA & TRANSAKSI (IS & SAFE DOWNCASTING / SMART CAST)
// ============================================================================

class ItemBelanja(private val barang: Barang, kuantitasAwal: Int) {
    private val kuantitas: Int = max(1, kuantitasAwal)

    fun getBarang(): Barang = barang
    fun getKuantitas(): Int = kuantitas

    fun hitungSubtotal(): Int = barang.hitungHargaJual() * kuantitas

    fun tampilkanBarisItem(noUrut: Int) {
        println(
            String.format(
                Locale.ROOT,
                "%d. %-42s x %3d @ Rp %7s = Rp %9s",
                noUrut,
                barang.getNama(),
                kuantitas,
                Barang.formatRupiah(barang.hitungHargaJual().toLong()),
                Barang.formatRupiah(hitungSubtotal().toLong())
            )
        )
    }
}

class Transaksi(private val noTransaksi: String, private val pelanggan: Pelanggan) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3c30"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"

        fun cariBarangByKode(kodeBarang: String?, etalase: List<Barang>?): Barang? {
            if (kodeBarang == null || etalase == null) return null
            val kodeNormal = kodeBarang.trim()
            for (b in etalase) {
                if (b.getKode().equals(kodeNormal, ignoreCase = true)) {
                    return b
                }
            }
            return null
        }

        // SAFE DOWNCASTING: Periksa tipe runtime dengan `is` sebelum akses method subclass (smart cast)
        fun formatInfoKhususSubclass(b: Barang?): String {
            if (b is BarangKonsumsi) {
                return "[Info Konsumsi | Exp: ${b.getTanggalKadaluarsa()}]"
            }
            if (b is BarangRumahTangga) {
                return "[Info Rumah Tangga | Kemasan: ${b.getKondisiKemasan()}]"
            }
            return "[Info Umum]"
        }
    }

    private val daftarItem = ArrayList<ItemBelanja>()
    private var poinDitukar = 0
    private var potonganPoin = 0
    private var uangBayar = 0
    private var poinDidapat = 0

    private fun buatRingkasanPembayaran(): List<String> {
        val baris = ArrayList<String>()
        baris.add("Total Belanja         : Rp ${Barang.formatRupiah(hitungTotalTagihan().toLong())}")
        if (poinDitukar > 0) {
            baris.add("Redeem Poin ($poinDitukar pt) : -Rp ${Barang.formatRupiah(potonganPoin.toLong())}")
        }
        baris.add("Total Tagihan Akhir   : Rp ${Barang.formatRupiah(hitungTotalAkhir().toLong())}")
        baris.add("Uang Dibayar          : Rp ${Barang.formatRupiah(uangBayar.toLong())}")
        baris.add("Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian().toLong())}")
        baris.add("Poin Transaksi Ini    : +${Barang.formatRupiah(poinDidapat.toLong())} poin")
        baris.add("Status Pelanggan      : ${pelanggan.getRingkasanStatus()}")
        return baris
    }

    fun getNoTransaksi(): String = noTransaksi
    fun getUangBayar(): Int = uangBayar
    fun getPoinDitukar(): Int = poinDitukar
    fun getPotonganPoin(): Int = potonganPoin
    fun setUangBayar(nominal: Int) { uangBayar = if (nominal >= 0) nominal else 0 }
    fun isKeranjangKosong(): Boolean = daftarItem.isEmpty()

    fun hitungQtyDiKeranjang(barang: Barang): Int {
        var total = 0
        for (item in daftarItem) {
            if (item.getBarang() === barang) {
                total += item.getKuantitas()
            }
        }
        return total
    }

    fun tambahItem(barang: Barang, kuantitas: Int): Boolean {
        if (kuantitas <= 0) return false
        if (!barang.isLayakJual()) return false
        val totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(barang)
        if (!barang.isStokCukup(totalQtyBarangIni)) return false
        daftarItem.add(ItemBelanja(barang, kuantitas))
        return true
    }

    fun tambahItem(barang: Barang): Boolean = tambahItem(barang, 1)

    fun tambahItem(kodeBarang: String, kuantitas: Int, etalase: List<Barang>): Boolean {
        val target = cariBarangByKode(kodeBarang, etalase) ?: return false
        return tambahItem(target, kuantitas)
    }

    fun hitungTotalTagihan(): Int = daftarItem.sumOf { it.hitungSubtotal() }

    // SAFE DOWNCASTING: Penukaran poin hanya dilakukan jika pelanggan bertipe PelangganMember
    fun terapkanRedeemPoin(jumlahPoin: Int): Int {
        if (pelanggan !is PelangganMember) {
            return 0
        }
        if (jumlahPoin <= 0 || jumlahPoin > hitungTotalAkhir()) {
            return 0
        }
        val potongan = pelanggan.redeemPoin(jumlahPoin)
        if (potongan > 0) {
            poinDitukar += jumlahPoin
            potonganPoin += potongan
        }
        return potongan
    }

    fun hitungTotalAkhir(): Int = max(0, hitungTotalTagihan() - potonganPoin)

    fun isPembayaranCukup(): Boolean = daftarItem.isNotEmpty() && uangBayar >= hitungTotalAkhir()

    fun hitungKembalian(): Int {
        val totalAkhir = hitungTotalAkhir()
        return if (uangBayar >= totalAkhir) uangBayar - totalAkhir else 0
    }

    fun prosesPelunasan() {
        if (!isPembayaranCukup()) return
        for (item in daftarItem) {
            item.getBarang().kurangiStok(item.getKuantitas())
        }
        poinDidapat = pelanggan.prosesPoinBelanja(hitungTotalAkhir())
    }

    fun cetakRingkasanKeranjang() {
        println("\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):")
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
        println("Waktu Transaksi       : 01/12/2026 11:00 WIB")
        println("Pelanggan             : ${pelanggan.getNamaPelanggan()} (${pelanggan.getJenisPelanggan()})")
        println("-".repeat(82))
        daftarItem.forEachIndexed { i, item ->
            item.tampilkanBarisItem(i + 1)
            println("   ${formatInfoKhususSubclass(item.getBarang())}")
        }
        println("-".repeat(82))
        for (baris in buatRingkasanPembayaran()) {
            println(baris)
        }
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
                berkas.print("Waktu Transaksi       : 01/12/2026 11:00 WIB\n")
                berkas.print("Kasir / Engine        : PBO $VERSI_PROGRAM (Polimorfisme Lanjut: instanceof & Safe Downcasting)\n")
                berkas.print("Identitas             : $NAMA_PENGEMBANG | $namaMahasiswa ($npmMahasiswa / $kelasMahasiswa)\n")
                berkas.print("----------------------------------------------------------------------------------\n")
                berkas.printf(Locale.ROOT, "%-44s| %3s | %-12s | %-13s\n", "Nama Barang", "Qty", "Harga", "Subtotal")
                berkas.print("----------------------------------------------------------------------------------\n")
                for (item in daftarItem) {
                    val b = item.getBarang()
                    berkas.printf(
                        Locale.ROOT,
                        "%-44s| %3d | Rp %9s | Rp %10s\n",
                        b.getNama(),
                        item.getKuantitas(),
                        Barang.formatRupiah(b.hitungHargaJual().toLong()),
                        Barang.formatRupiah(item.hitungSubtotal().toLong())
                    )
                    berkas.print("   ${formatInfoKhususSubclass(b)}\n")
                }
                berkas.print("----------------------------------------------------------------------------------\n")
                for (baris in buatRingkasanPembayaran()) {
                    berkas.print("$baris\n")
                }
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

// ============================================================================
// KASIR CONTROLLER
// ============================================================================

class Kasir(private val prefixTransaksi: String) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3c30"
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

    // 4 produk baseline Versi 3c30: Diskon 20%, Diskon 15%, Layak, & Rusak Berat
    private fun inisialisasiKatalog() {
        etalase.clear()
        etalase.add(
            BarangKonsumsi("BRG10", "Sirup Marjan Boudoin Cocopandan 460 ml", "Minuman", 22000, 25, "12-12-2026")
        )
        etalase.add(
            BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "RUSAK_RINGAN")
        )
        etalase.add(
            BarangKonsumsi("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 40, "20-09-2027")
        )
        etalase.add(
            BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 30, "RUSAK_BERAT")
        )
    }

    private fun inisialisasiPelanggan() {
        daftarPelanggan.clear()
        daftarPelanggan.add(PelangganReguler("PLG-01", "Ibu Sari"))
        daftarPelanggan.add(PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200))
        daftarPelanggan.add(PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"))
    }

    private fun buatNomorTransaksi(urutan: Int): String =
        String.format(Locale.ROOT, "%s%03d", prefixTransaksi, urutan)

    private fun bacaBilanganBulat(hasil: IntArray): Int {
        if (!scanner.hasNext()) return INPUT_EOF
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

    private fun bacaTokenTeks(): String? {
        if (!scanner.hasNext()) return null
        return scanner.next().trim()
    }

    private fun konfirmasiLanjutSesi(): Boolean {
        print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
        val bufferInput = IntArray(1)
        if (bacaBilanganBulat(bufferInput) != INPUT_VALID) return false
        return bufferInput[0] == 1
    }

    private fun cetakGarisPemisah(karakter: Char, panjang: Int) {
        println(karakter.toString().repeat(panjang))
    }

    fun tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 82)
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c30)")
        println("     PBO ENGINE: POLIMORFISME LANJUT (INSTANCEOF & SAFE DOWNCASTING)")
        println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
        cetakGarisPemisah('=', 82)
        println("Identitas Pengembang : $NAMA_PENGEMBANG")
        cetakGarisPemisah('-', 82)
        println("Identitas Mahasiswa  :")
        println("Nama          : $namaMahasiswa")
        println("NPM           : $npmMahasiswa")
        println("Kelas         : $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        cetakGarisPemisah('-', 82)
    }

    fun tampilkanFooterProgram() {
        cetakGarisPemisah('=', 82)
        println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        println("         Program Kasir 3c30 Selesai Dieksekusi dengan Bersih & Tertib.")
        println("Pengembang : $NAMA_PENGEMBANG")
        println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        cetakGarisPemisah('=', 82)
    }

    fun tampilkanDetailKatalog() {
        println("\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):")
        cetakGarisPemisah('-', 82)
        for (b in etalase) {
            b.tampilkanDetail()
            cetakGarisPemisah('-', 82)
        }
    }

    fun tampilkanDaftarPelanggan() {
        println("\nDAFTAR PELANGGAN TERDAFTAR:")
        cetakGarisPemisah('-', 69)
        println("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |")
        cetakGarisPemisah('-', 69)
        daftarPelanggan.forEachIndexed { i, p ->
            print(String.format(Locale.ROOT, "| %2d ", i + 1))
            p.tampilkanInfo()
        }
        cetakGarisPemisah('-', 69)
    }

    fun tampilkanTabelEtalase() {
        println("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):")
        cetakGarisPemisah('-', 118)
        println("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |")
        cetakGarisPemisah('-', 118)
        etalase.forEachIndexed { i, b -> b.tampilkanBaris(i + 1) }
        cetakGarisPemisah('-', 118)
    }

    private fun pilihPelanggan(): Pelanggan? {
        val bufferInput = IntArray(1)
        while (true) {
            tampilkanDaftarPelanggan()
            print("Pilih Nomor Pelanggan (1-${daftarPelanggan.size}): ")
            val status = bacaBilanganBulat(bufferInput)
            if (status == INPUT_EOF) return null
            if (status == INPUT_INVALID || bufferInput[0] < 1 || bufferInput[0] > daftarPelanggan.size) {
                println("[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-${daftarPelanggan.size}.")
                continue
            }
            return daftarPelanggan[bufferInput[0] - 1]
        }
    }

    private fun tambahKeTransaksiDenganGuard(trx: Transaksi, target: Barang, qty: Int, prefixOk: String): Boolean {
        if (!target.isLayakJual()) {
            println("[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!")
            return false
        }
        if (!trx.tambahItem(target, qty)) {
            println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
            return false
        }
        println(
            "[OK] $prefixOk$qty unit [${target.getNama()}]" +
                " @ Rp ${Barang.formatRupiah(target.hitungHargaJual().toLong())}" +
                " berhasil dimasukkan ke keranjang belanja."
        )
        return true
    }

    private fun tanganiModeCepatSatuUnit(trx: Transaksi): Boolean {
        val bufferInput = IntArray(1)
        print("Pilih Nomor Barang Cepat 1 Unit (1-${etalase.size}): ")
        val status = bacaBilanganBulat(bufferInput)
        if (status == INPUT_EOF) return false
        if (status == INPUT_INVALID || bufferInput[0] < 1 || bufferInput[0] > etalase.size) {
            println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${etalase.size}.")
            return true
        }
        val target = etalase[bufferInput[0] - 1]
        if (!target.isLayakJual()) {
            println("[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!")
            return true
        }
        if (!trx.tambahItem(target)) {
            println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
            return true
        }
        println(
            "[OK] (Overload 1 Unit) 1 unit [${target.getNama()}]" +
                " @ Rp ${Barang.formatRupiah(target.hitungHargaJual().toLong())}" +
                " berhasil dimasukkan ke keranjang belanja."
        )
        return true
    }

    private fun tanganiModeScanSku(trx: Transaksi): Boolean {
        print("Masukkan Kode SKU Barang (misal BRG10): ")
        val kodeSku = bacaTokenTeks() ?: return false
        val target = Transaksi.cariBarangByKode(kodeSku, etalase)
        if (target == null) {
            println("[GALAT] Kode barang '$kodeSku' tidak ditemukan di etalase!")
            return true
        }
        if (!target.isLayakJual()) {
            println("[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!")
            return true
        }
        val bufferInput = IntArray(1)
        print("Masukkan Kuantitas Beli: ")
        val statusQty = bacaBilanganBulat(bufferInput)
        if (statusQty == INPUT_EOF) return false
        if (statusQty == INPUT_INVALID || bufferInput[0] <= 0) {
            println("[GALAT] Kuantitas harus bilangan bulat positif!")
            return true
        }
        val qty = bufferInput[0]
        if (!trx.tambahItem(kodeSku, qty, etalase)) {
            println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
            return true
        }
        println(
            "[OK] (Overload Scan SKU ${target.getKode()}) $qty unit [${target.getNama()}]" +
                " @ Rp ${Barang.formatRupiah(target.hitungHargaJual().toLong())}" +
                " berhasil dimasukkan ke keranjang belanja."
        )
        return true
    }

    private fun tanganiRedeemPoinMember(trx: Transaksi, pelangganDipilih: Pelanggan): Boolean {
        if (pelangganDipilih !is PelangganMember) {
            return true
        }
        if (pelangganDipilih.getPoin() < PelangganMember.MIN_REDEEM_POIN) {
            return true
        }
        val bufferInput = IntArray(1)
        while (true) {
            print(
                "\n[REDEEM POIN] Saldo Anda " +
                    Barang.formatRupiah(pelangganDipilih.getPoin().toLong()) +
                    " poin (min " + Barang.formatRupiah(PelangganMember.MIN_REDEEM_POIN.toLong()) +
                    " poin, 1 poin = Rp 1). Masukkan poin ditukar (0 = lewati): "
            )
            val statusRedeem = bacaBilanganBulat(bufferInput)
            if (statusRedeem == INPUT_EOF) return false
            if (statusRedeem == INPUT_INVALID) {
                println("[GALAT] Jumlah poin harus bilangan bulat!")
                continue
            }
            val jmlPoin = bufferInput[0]
            if (jmlPoin == 0) {
                println("[INFO] Penukaran poin dilewati.")
                return true
            }
            if (jmlPoin < 0) {
                println("[GALAT] Jumlah poin tidak boleh negatif!")
                continue
            }
            if (jmlPoin < PelangganMember.MIN_REDEEM_POIN) {
                println(
                    "[GALAT] Penukaran poin minimal " +
                        "${Barang.formatRupiah(PelangganMember.MIN_REDEEM_POIN.toLong())} poin!"
                )
                continue
            }
            if (jmlPoin > pelangganDipilih.getPoin()) {
                println(
                    "[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: " +
                        "${Barang.formatRupiah(pelangganDipilih.getPoin().toLong())} poin."
                )
                continue
            }
            if (jmlPoin > trx.hitungTotalTagihan()) {
                println(
                    "[GALAT] Poin ditukar tidak boleh melebihi total belanja Rp " +
                        "${Barang.formatRupiah(trx.hitungTotalTagihan().toLong())}!"
                )
                continue
            }
            val potongan = trx.terapkanRedeemPoin(jmlPoin)
            println(
                "[OK] Berhasil menukar ${Barang.formatRupiah(jmlPoin.toLong())} poin " +
                    "(-Rp ${Barang.formatRupiah(potongan.toLong())}). " +
                    "Total tagihan akhir: Rp ${Barang.formatRupiah(trx.hitungTotalAkhir().toLong())}"
            )
            return true
        }
    }

    fun prosesSatuPelanggan(noUrutTransaksi: Int): Int {
        println("\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi <<<")
        val pelangganDipilih = pilihPelanggan() ?: return 0
        println("[INFO] Melayani: ${pelangganDipilih.getRingkasanStatus()}")

        val trx = Transaksi(buatNomorTransaksi(noUrutTransaksi), pelangganDipilih)
        val bufferInput = IntArray(1)

        while (true) {
            tampilkanTabelEtalase()
            print("Pilih Nomor Barang (1-${etalase.size}), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ")

            val statusPilihan = bacaBilanganBulat(bufferInput)
            if (statusPilihan == INPUT_EOF) return 0
            if (statusPilihan == INPUT_INVALID) {
                println("[GALAT] Pilihan tidak valid! Masukkan angka bulat.")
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

            if (pilihan == 9) {
                if (!tanganiModeCepatSatuUnit(trx)) return 0
                continue
            }

            if (pilihan == 8) {
                if (!tanganiModeScanSku(trx)) return 0
                continue
            }

            if (pilihan < 1 || pilihan > etalase.size) {
                println("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${etalase.size}.")
                continue
            }

            val target = etalase[pilihan - 1]
            if (!target.isLayakJual()) {
                println("[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!")
                continue
            }

            print("Masukkan Kuantitas Beli untuk [${target.getNama()}]: ")

            val statusQty = bacaBilanganBulat(bufferInput)
            if (statusQty == INPUT_EOF) return 0
            if (statusQty == INPUT_INVALID || bufferInput[0] <= 0) {
                println("[GALAT] Kuantitas harus bilangan bulat positif!")
                continue
            }
            val qty = bufferInput[0]
            tambahKeTransaksiDenganGuard(trx, target, qty, "")
        }

        trx.cetakRingkasanKeranjang()

        if (!tanganiRedeemPoinMember(trx, pelangganDipilih)) {
            return 0
        }

        while (true) {
            print("\nMasukkan Uang Tunai Pembayaran (Rp): ")
            val statusBayar = bacaBilanganBulat(bufferInput)
            if (statusBayar == INPUT_EOF) return 0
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
            if (trx.isPembayaranCukup()) break

            val kekurangan = trx.hitungTotalAkhir() - trx.getUangBayar()
            println("[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan.toLong())}! Silakan bayar pas atau lebih.")
        }

        trx.prosesPelunasan()
        trx.cetakStruk()
        trx.eksporNotaBerkas("struk_${trx.getNoTransaksi()}.txt")

        return trx.hitungTotalAkhir()
    }

    fun tampilkanRekapitulasiShift() {
        println()
        cetakGarisPemisah('=', 82)
        println("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN")
        cetakGarisPemisah('=', 82)
        println("Total Pelanggan Terlayani : $totalPelangganTerlayani Orang")
        println("Total Omset Penjualan     : Rp ${Barang.formatRupiah(totalOmsetShift.toLong())}")
        println("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
        cetakGarisPemisah('-', 95)
        println("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |")
        cetakGarisPemisah('-', 95)
        etalase.forEachIndexed { i, b ->
            println(
                String.format(
                    Locale.ROOT,
                    "| %2d | %-6s | %-44s | %-18s | %9d |",
                    i + 1, b.getKode(), b.getNama(), b.getKategori(), b.getStok()
                )
            )
        }
        cetakGarisPemisah('-', 95)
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
    val kasir = Kasir("TRX261201-")
    kasir.jalankanShift()
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa `is` Wajib Mendahului Downcasting (Smart Cast Kotlin):
 *    - Tanpa pengecekan `is` (`if (b is BarangKonsumsi)`), pemaksaan cast
 *      `(pelangganReguler as PelangganMember)` atau `(barangRumahTangga as BarangKonsumsi)`
 *      memicu `ClassCastException` yang menghentikan program saat runtime.
 *    - Dengan `is` / `!is`, kompiler Kotlin otomatis melakukan *smart cast*
 *      sehingga anggota khusus subclass langsung dapat diakses secara aman.
 *
 * 2. Keseimbangan Dynamic Dispatch (3c20) vs Safe Downcasting (3c30):
 *    - Operasi yang dimiliki semua anak (`isLayakJual`, `hitungHargaJual`,
 *      `prosesPoinBelanja`) tetap dipanggil secara polimorfik tanpa `is`.
 *    - `is` + smart cast hanya digunakan untuk fitur eksklusif subclass
 *      seperti `getTanggalKadaluarsa()`, `getKondisiKemasan()`, dan `redeemPoin()`.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menukar poin tanpa mengecek batas minimum (`1.000 poin`) atau membiarkan
 *      potongan melebihi total tagihan belanja.
 *    - Menghitung poin baru dari `hitungTotalTagihan()` sebelum dikurangi redeem,
 *      padahal semestinya dari `hitungTotalAkhir()` yang benar-benar dibayar.
 * ============================================================================
 */
