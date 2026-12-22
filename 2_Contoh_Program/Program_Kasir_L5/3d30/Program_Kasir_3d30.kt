// region HEADER & EDUKASI VERSI 3d30
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d30 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d30.kt
 * Versi Program : Versi 3d30 (Multiple Interfaces: Diskonable, Cetakable)
 *
 * Deskripsi & Evolusi dari Versi 3d10 & 3d20 ke Versi 3d30:
 * Di Kotlin (sama seperti Java), sebuah class hanya boleh mewarisi 1 superclass
 * konkret/abstrak, tetapi boleh mengimplementasikan BANYAK `interface` sekaligus
 * (`class Transaksi(...) : Diskonable, Cetakable`). Pada Versi 3d30, fondasi
 * `abstract class` (3d10) dan `StrategiPromo` (3d20) diperluas dengan dua
 * *Capability Interface* independen lintas hierarki:
 * 1. `interface Diskonable`:
 *    - Kontrak untuk entitas yang memiliki besaran potongan dan harga akhir:
 *      `hitungNominalDiskon()`, `hitungHargaSetelahDiskon()`, `getLabelDiskon()`.
 * 2. `interface Cetakable`:
 *    - Kontrak untuk entitas lintas hierarki yang mampu memformat ringkasan
 *      teks dirinya dan mencetak ke konsol: `formatTeksCetak()`, `cetakKeKonsol()`.
 * 3. Multiple Interfaces di Entitas Inti:
 *    - `abstract class Barang(...) : Diskonable, Cetakable`
 *    - `abstract class Pelanggan(...) : Cetakable`
 *    - `class ItemBelanja(...) : Cetakable`
 *    - `class Transaksi(...) : Diskonable, Cetakable`
 *      (`hitungNominalDiskon()` = `potonganPromo + potonganPoin`;
 *       `hitungHargaSetelahDiskon()` = `hitungTotalAkhir()`).
 * 4. Polimorfisme Berbasis Interface pada `Kasir`:
 *    - `cetakDokumenCetakable(objekCetak: Cetakable?)` menerima beragam objek
 *      lintas hierarki (`Barang`, `Pelanggan`, `ItemBelanja`, `Transaksi`).
 *    - `hitungTotalPotensiDiskonEtalase()` mengiterasi koleksi bertipe `Diskonable`.
 *    - `riwayatTransaksi: MutableList<Transaksi>` menyimpan histori faktur shift.
 * 5. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG07 : Teh Celup Melati Kotak 25s (BarangKonsumsi, DISKON 20%)
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, LAYAK)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (BarangRumahTangga, TIDAK LAYAK)
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di Kotlin, multiple interfaces dipisahkan tanda koma setelah titik dua
 *   (`: Diskonable, Cetakable`) tanpa tanda kurung `()` karena interface tidak
 *   memiliki konstruktor.
 * - Di C++, tidak ada kata kunci `interface`; konsepnya dimodelkan memakai
 *   class dengan pure virtual function (`virtual int fn() = 0;`) dan multiple
 *   inheritance (`class Transaksi : public Diskonable, public Cetakable`).
 *
 * Standar Penamaan Internasional (Kotlin Coding Conventions - JetBrains):
 * - Interface / Class   : PascalCase (`Diskonable`, `Cetakable`, `StrategiPromo`)
 * - Function & Property : camelCase (`hitungNominalDiskon`, `formatTeksCetak`)
 * - Konstanta           : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `TANGGAL_REFERENSI`)
 * ============================================================================
 */
// endregion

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
import kotlin.math.min

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)

/**
 * Kontrak entitas yang memiliki kemampuan perhitungan diskon (ISP: terpisah
 * dari kemampuan cetak agar entitas non-diskon seperti Pelanggan & ItemBelanja
 * tidak dipaksa memilikinya).
 */
interface Diskonable {
    fun hitungNominalDiskon(): Int

    fun hitungHargaSetelahDiskon(): Int

    fun getLabelDiskon(): String
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkapnya ke konsol secara seragam.
 */
interface Cetakable {
    fun formatTeksCetak(): String

    fun cetakKeKonsol()
}

/**
 * Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
 * secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
 */
interface StrategiPromo {
    fun getNamaPromo(): String

    fun getDeskripsiPromo(): String

    fun hitungPotonganPromo(daftarItem: List<ItemBelanja>, totalTagihan: Int): Int
}

class PromoNormal : StrategiPromo {
    override fun getNamaPromo(): String = "Tanpa Promo"

    override fun getDeskripsiPromo(): String = "Harga normal setelah diskon kondisi produk"

    override fun hitungPotonganPromo(daftarItem: List<ItemBelanja>, totalTagihan: Int): Int = 0
}

class PromoJumatBerkah : StrategiPromo {
    override fun getNamaPromo(): String = "Promo Jumat Berkah"

    override fun getDeskripsiPromo(): String =
        "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)"

    override fun hitungPotonganPromo(daftarItem: List<ItemBelanja>, totalTagihan: Int): Int {
        if (totalTagihan < 30000) {
            return 0
        }
        var subtotalEligible = 0
        for (item in daftarItem) {
            val kategori = item.getBarang().getKategori()
            if (kategori.equals("Sembako", ignoreCase = true) ||
                kategori.equals("Minuman", ignoreCase = true)
            ) {
                subtotalEligible += item.hitungSubtotal()
            }
        }
        return min(totalTagihan, (subtotalEligible * 10) / 100)
    }
}

class PromoHariRaya : StrategiPromo {
    override fun getNamaPromo(): String = "Promo Hari Raya"

    override fun getDeskripsiPromo(): String =
        "Potongan langsung Rp 10.000 (min belanja Rp 75.000)"

    override fun hitungPotonganPromo(daftarItem: List<ItemBelanja>, totalTagihan: Int): Int {
        if (totalTagihan >= 75000) {
            return min(totalTagihan, 10000)
        }
        return 0
    }
}

class PromoBundling : StrategiPromo {
    override fun getNamaPromo(): String = "Promo Bundling"

    override fun getDeskripsiPromo(): String =
        "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama"

    override fun hitungPotonganPromo(daftarItem: List<ItemBelanja>, totalTagihan: Int): Int {
        if (totalTagihan <= 0) {
            return 0
        }
        // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
        val qtyPerSku = mutableMapOf<String, Int>()
        for (item in daftarItem) {
            val kode = item.getBarang().getKode().uppercase()
            qtyPerSku[kode] = (qtyPerSku[kode] ?: 0) + item.getKuantitas()
        }
        var totalPotongan = 0
        for (qty in qtyPerSku.values) {
            if (qty >= 3) {
                totalPotongan += (qty / 3) * 2500
            }
        }
        return min(totalTagihan, totalPotongan)
    }
}

// endregion

// region HIERARKI 1: ABSTRACT BARANG : DISKONABLE, CETAKABLE

// Abstract class Barang menandatangani 2 kontrak interface sekaligus (Multiple Interfaces).
abstract class Barang(
    @JvmField protected var kode: String,
    @JvmField protected var nama: String,
    @JvmField protected var kategori: String,
    hargaAwal: Int,
    stokAwal: Int
) : Diskonable, Cetakable {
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

    // Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass
    abstract fun isLayakJual(): Boolean

    abstract fun hitungHargaJual(): Int

    abstract fun getLabelStatusJual(): String

    abstract fun getJenisSubclass(): String

    abstract fun getInfoKhusus(): String

    // Implementasi kontrak interface Diskonable pada induk abstrak Barang
    override fun hitungNominalDiskon(): Int = max(0, harga - hitungHargaJual())

    override fun hitungHargaSetelahDiskon(): Int = hitungHargaJual()

    override fun getLabelDiskon(): String = getLabelStatusJual()

    // Implementasi kontrak interface Cetakable pada induk abstrak Barang
    override fun formatTeksCetak(): String =
        "[$kode] $nama" +
            " | Harga Jual: Rp ${formatRupiah(hitungHargaJual().toLong())}" +
            " | Stok: $stok" +
            " | Status: ${getLabelStatusJual()}"

    override fun cetakKeKonsol() {
        tampilkanDetail()
    }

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

    override fun isLayakJual(): Boolean = stok > 0 && hitungSisaHari() >= 0L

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

    override fun getInfoKhusus(): String = "[Info Konsumsi | Exp: $tanggalKadaluarsa]"

    override fun tampilkanDetail() {
        println("[Konsumsi] $kode - $nama")
        println(
            "Harga Normal    : Rp ${formatRupiah(harga.toLong())}" +
                " | Harga Jual: Rp ${formatRupiah(hitungHargaJual().toLong())}" +
                " | Stok: $stok"
        )
        println(
            "Tgl. Kadaluarsa : $tanggalKadaluarsa" +
                " | Status Jual: ${getLabelStatusJual()}" +
                " | Diskonable: -Rp ${formatRupiah(hitungNominalDiskon().toLong())}"
        )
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

    override fun isLayakJual(): Boolean = stok > 0 && kondisiKemasan != "RUSAK_BERAT"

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

    override fun getInfoKhusus(): String = "[Info Rumah Tangga | Kemasan: $kondisiKemasan]"

    override fun tampilkanDetail() {
        println("[Rumah Tangga] $kode - $nama")
        println(
            "Harga Normal    : Rp ${formatRupiah(harga.toLong())}" +
                " | Harga Jual: Rp ${formatRupiah(hitungHargaJual().toLong())}" +
                " | Stok: $stok"
        )
        println(
            "Kondisi Kemasan : $kondisiKemasan" +
                " | Status Jual: ${getLabelStatusJual()}" +
                " | Diskonable: -Rp ${formatRupiah(hitungNominalDiskon().toLong())}"
        )
        if (kondisiKemasan == "RUSAK_RINGAN") {
            println("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!")
        } else if (kondisiKemasan == "RUSAK_BERAT") {
            println("[DITOLAK] Kemasan rusak berat, dilarang dijual!")
        }
    }
}

// endregion

// region HIERARKI 2: ABSTRACT PELANGGAN : CETAKABLE

// Pelanggan hanya mengimplementasikan Cetakable (bukan Diskonable) sesuai ISP.
abstract class Pelanggan(
    @JvmField protected var idPelanggan: String,
    @JvmField protected var namaPelanggan: String
) : Cetakable {
    fun getIdPelanggan(): String = idPelanggan
    fun getNamaPelanggan(): String = namaPelanggan

    abstract fun getJenisPelanggan(): String

    abstract fun hitungPoinBaru(totalBelanja: Int): Int

    abstract fun prosesPoinBelanja(totalBelanja: Int): Int

    abstract fun tampilkanInfo()

    open fun getRingkasanStatus(): String = "$namaPelanggan [${getJenisPelanggan()}]"

    override fun formatTeksCetak(): String = getRingkasanStatus()

    override fun cetakKeKonsol() {
        tampilkanInfo()
    }
}

class PelangganReguler(
    idPelanggan: String,
    namaPelanggan: String
) : Pelanggan(idPelanggan, namaPelanggan) {

    override fun getJenisPelanggan(): String = "Reguler"
    override fun hitungPoinBaru(totalBelanja: Int): Int = 0
    override fun prosesPoinBelanja(totalBelanja: Int): Int = 0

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

// endregion

// region ITEMBELANJA (CETAKABLE), TRANSAKSI (DISKONABLE, CETAKABLE) & KASIR

class ItemBelanja(private val barang: Barang, kuantitasAwal: Int) : Cetakable {
    private val kuantitas: Int = max(1, kuantitasAwal)

    fun getBarang(): Barang = barang
    fun getKuantitas(): Int = kuantitas

    fun hitungSubtotal(): Int = barang.hitungHargaJual() * kuantitas

    override fun formatTeksCetak(): String =
        "${barang.getNama()} x $kuantitas = Rp ${Barang.formatRupiah(hitungSubtotal().toLong())}"

    override fun cetakKeKonsol() {
        println(formatTeksCetak())
    }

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

// Transaksi menerapkan Multiple Interfaces: Diskonable dan Cetakable sekaligus.
class Transaksi(
    private val noTransaksi: String,
    private val pelanggan: Pelanggan
) : Diskonable, Cetakable {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3d30"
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
    }

    private val daftarItem = ArrayList<ItemBelanja>()
    private var strategiPromo: StrategiPromo = PromoNormal()
    private var potonganPromo = 0
    private var poinDitukar = 0
    private var potonganPoin = 0
    private var uangBayar = 0
    private var poinDidapat = 0

    private fun buatRingkasanPembayaran(): List<String> {
        val baris = ArrayList<String>()
        baris.add("Total Belanja         : Rp ${Barang.formatRupiah(hitungTotalTagihan().toLong())}")
        if (potonganPromo > 0) {
            baris.add(
                "Promo (${strategiPromo.getNamaPromo()}): -Rp ${Barang.formatRupiah(potonganPromo.toLong())}"
            )
        } else {
            baris.add("Promo (${strategiPromo.getNamaPromo()}): Rp 0")
        }
        if (poinDitukar > 0) {
            baris.add("Redeem Poin ($poinDitukar pt) : -Rp ${Barang.formatRupiah(potonganPoin.toLong())}")
        }
        baris.add(
            "Total Diskon Faktur   : -Rp ${Barang.formatRupiah(hitungNominalDiskon().toLong())}" +
                " [${getLabelDiskon()}]"
        )
        baris.add("Total Tagihan Akhir   : Rp ${Barang.formatRupiah(hitungTotalAkhir().toLong())}")
        baris.add("Uang Dibayar          : Rp ${Barang.formatRupiah(uangBayar.toLong())}")
        baris.add("Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian().toLong())}")
        baris.add("Poin Transaksi Ini    : +${Barang.formatRupiah(poinDidapat.toLong())} poin")
        baris.add("Status Pelanggan      : ${pelanggan.getRingkasanStatus()}")
        return baris
    }

    fun getNoTransaksi(): String = noTransaksi
    fun getPelanggan(): Pelanggan = pelanggan
    fun getStrategiPromo(): StrategiPromo = strategiPromo
    fun getPotonganPromo(): Int = potonganPromo
    fun getPoinDitukar(): Int = poinDitukar
    fun getPotonganPoin(): Int = potonganPoin
    fun getUangBayar(): Int = uangBayar

    fun setUangBayar(nominal: Int) {
        uangBayar = if (nominal >= 0) nominal else 0
    }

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
        if (kuantitas <= 0 || !barang.isLayakJual()) return false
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

    fun terapkanStrategiPromo(strategi: StrategiPromo?): Int {
        strategiPromo = strategi ?: PromoNormal()
        val totalTagihan = hitungTotalTagihan()
        val potongan = strategiPromo.hitungPotonganPromo(daftarItem, totalTagihan)
        potonganPromo = max(0, min(totalTagihan, potongan))
        return potonganPromo
    }

    fun hitungTotalSetelahPromo(): Int = max(0, hitungTotalTagihan() - potonganPromo)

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

    fun hitungTotalAkhir(): Int = max(0, hitungTotalSetelahPromo() - potonganPoin)

    // Implementasi kontrak Multiple Interface 1: Diskonable
    override fun hitungNominalDiskon(): Int = potonganPromo + potonganPoin

    override fun hitungHargaSetelahDiskon(): Int = hitungTotalAkhir()

    override fun getLabelDiskon(): String {
        if (hitungNominalDiskon() == 0) {
            return "NORMAL"
        }
        if (potonganPromo > 0 && potonganPoin > 0) {
            return "${strategiPromo.getNamaPromo()} + Redeem $poinDitukar poin"
        }
        if (potonganPromo > 0) {
            return strategiPromo.getNamaPromo()
        }
        return "Redeem $poinDitukar poin"
    }

    // Implementasi kontrak Multiple Interface 2: Cetakable
    override fun formatTeksCetak(): String =
        "[$noTransaksi] ${pelanggan.getNamaPelanggan()}" +
            " | Akhir: Rp ${Barang.formatRupiah(hitungTotalAkhir().toLong())}" +
            " | Diskon: Rp ${Barang.formatRupiah(hitungNominalDiskon().toLong())}" +
            " (${getLabelDiskon()})"

    override fun cetakKeKonsol() {
        cetakStruk()
    }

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
            println("   ${item.getBarang().getInfoKhusus()}")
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
                berkas.print("Kasir / Engine        : PBO $VERSI_PROGRAM (Multiple Interfaces: Diskonable & Cetakable)\n")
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
                    berkas.print("   ${b.getInfoKhusus()}\n")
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

class Kasir(private val prefixTransaksi: String) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3d30"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"

        private const val INPUT_VALID = 1
        private const val INPUT_INVALID = 0
        private const val INPUT_EOF = -1
    }

    private val etalase = ArrayList<Barang>()
    private val daftarPelanggan = ArrayList<Pelanggan>()
    private val daftarPromo = ArrayList<StrategiPromo>()
    private val riwayatTransaksi = ArrayList<Transaksi>()
    private var totalPelangganTerlayani = 0
    private var totalOmsetShift = 0
    private val scanner = Scanner(System.`in`)

    init {
        inisialisasiKatalog()
        inisialisasiPelanggan()
        inisialisasiPromo()
    }

    // 4 produk baseline Versi 3d30: Diskon 20%, Layak (Rumah Tangga), Layak (Konsumsi), & Rusak Berat
    private fun inisialisasiKatalog() {
        etalase.clear()
        etalase.add(
            BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "08-12-2026")
        )
        etalase.add(
            BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK")
        )
        etalase.add(
            BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "15-08-2027")
        )
        etalase.add(
            BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25, "RUSAK_BERAT")
        )
    }

    private fun inisialisasiPelanggan() {
        daftarPelanggan.clear()
        daftarPelanggan.add(PelangganReguler("PLG-01", "Ibu Sari"))
        daftarPelanggan.add(PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200))
        daftarPelanggan.add(PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"))
    }

    private fun inisialisasiPromo() {
        daftarPromo.clear()
        daftarPromo.add(PromoNormal())
        daftarPromo.add(PromoJumatBerkah())
        daftarPromo.add(PromoHariRaya())
        daftarPromo.add(PromoBundling())
    }

    // Polymorphic Helper Method: menerima objek apa pun yang mengimplementasikan Cetakable
    fun cetakDokumenCetakable(objekCetak: Cetakable?) {
        objekCetak?.cetakKeKonsol()
    }

    // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit
    fun hitungTotalPotensiDiskonEtalase(): Int {
        var totalPotensi = 0
        for (itemDiskon: Diskonable in etalase) {
            totalPotensi += itemDiskon.hitungNominalDiskon()
        }
        return totalPotensi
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
        print("\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ")
        val bufferInput = IntArray(1)
        if (bacaBilanganBulat(bufferInput) != INPUT_VALID) return false
        return bufferInput[0] == 1
    }

    private fun cetakGarisPemisah(karakter: Char, panjang: Int) {
        println(karakter.toString().repeat(panjang))
    }

    fun tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 82)
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3d30)")
        println("      PBO ENGINE: MULTIPLE INTERFACES (IMPLEMENTS DISKONABLE, CETAKABLE)")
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
        println("         Program Kasir 3d30 Selesai Dieksekusi dengan Bersih & Tertib.")
        println("Pengembang : $NAMA_PENGEMBANG")
        println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        cetakGarisPemisah('=', 82)
    }

    fun tampilkanDetailKatalog() {
        println("\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:")
        cetakGarisPemisah('-', 82)
        for (b in etalase) {
            cetakDokumenCetakable(b)
            println("Ringkasan Cetak : ${b.formatTeksCetak()}")
            cetakGarisPemisah('-', 82)
        }
        println(
            "[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp " +
                Barang.formatRupiah(hitungTotalPotensiDiskonEtalase().toLong())
        )
    }

    fun tampilkanDaftarPelanggan() {
        println("\nDAFTAR PELANGGAN TERDAFTAR:")
        cetakGarisPemisah('-', 69)
        println("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |")
        cetakGarisPemisah('-', 69)
        daftarPelanggan.forEachIndexed { i, p ->
            print(String.format(Locale.ROOT, "| %2d ", i + 1))
            cetakDokumenCetakable(p)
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
        tambahKeTransaksiDenganGuard(trx, target, 1, "(Cepat 1 Unit) ")
        return true
    }

    private fun tanganiModeScanSku(trx: Transaksi): Boolean {
        print("Masukkan Kode SKU Barang (misal BRG07): ")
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
        tambahKeTransaksiDenganGuard(trx, target, qty, "(Scan SKU ${target.getKode()}) ")
        return true
    }

    private fun tanganiPemilihanStrategiPromo(trx: Transaksi): Boolean {
        val bufferInput = IntArray(1)
        while (true) {
            println()
            cetakGarisPemisah('-', 82)
            println("PILIH STRATEGI PROMO TRANSAKSI:")
            for (i in 0 until daftarPromo.size) {
                val p = daftarPromo[i]
                println(
                    String.format(
                        Locale.ROOT,
                        "  %d. %-19s - %s",
                        i + 1,
                        p.getNamaPromo(),
                        p.getDeskripsiPromo()
                    )
                )
            }
            print("Pilih Strategi Promo (1-${daftarPromo.size}): ")
            val statusPromo = bacaBilanganBulat(bufferInput)
            if (statusPromo == INPUT_EOF) return false
            if (statusPromo == INPUT_INVALID || bufferInput[0] < 1 || bufferInput[0] > daftarPromo.size) {
                println("[GALAT] Pilihan promo tidak valid! Masukkan angka 1-${daftarPromo.size}.")
                continue
            }
            val dipilih = daftarPromo[bufferInput[0] - 1]
            val potongan = trx.terapkanStrategiPromo(dipilih)
            println(
                "[PROMO] ${dipilih.getNamaPromo()} diterapkan: -Rp ${Barang.formatRupiah(potongan.toLong())}" +
                    ". Total setelah promo: Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo().toLong())}"
            )
            return true
        }
    }

    private fun tanganiRedeemPoinMember(trx: Transaksi, pelangganDipilih: Pelanggan): Boolean {
        if (pelangganDipilih !is PelangganMember) {
            return true
        }
        if (pelangganDipilih.getPoin() < PelangganMember.MIN_REDEEM_POIN || trx.hitungTotalSetelahPromo() <= 0) {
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
            if (jmlPoin > trx.hitungTotalSetelahPromo()) {
                println(
                    "[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp " +
                        "${Barang.formatRupiah(trx.hitungTotalSetelahPromo().toLong())}!"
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
        println("[INFO] Melayani: ${pelangganDipilih.formatTeksCetak()}")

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
            tambahKeTransaksiDenganGuard(trx, target, bufferInput[0], "")
        }

        trx.cetakRingkasanKeranjang()

        if (!tanganiPemilihanStrategiPromo(trx)) {
            return 0
        }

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
        riwayatTransaksi.add(trx)
        cetakDokumenCetakable(trx)
        trx.eksporNotaBerkas("struk_${trx.getNoTransaksi()}.txt")

        return trx.hitungTotalAkhir()
    }

    fun tampilkanRekapitulasiShift() {
        println()
        cetakGarisPemisah('=', 82)
        println("   LAPORAN REKAPITULASI SHIFT KASIR, AUDIT DISKONABLE & CETAKABLE")
        cetakGarisPemisah('=', 82)
        println("Total Pelanggan Terlayani : $totalPelangganTerlayani Orang")
        println("Total Omset Penjualan     : Rp ${Barang.formatRupiah(totalOmsetShift.toLong())}")

        println("\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):")
        var totalDiskonShift = 0
        for (t in riwayatTransaksi) {
            println(" - ${t.formatTeksCetak()}")
            totalDiskonShift += t.hitungNominalDiskon()
        }
        println("Total Diskon Transaksi Shift   : Rp ${Barang.formatRupiah(totalDiskonShift.toLong())}")
        println(
            "Potensi Diskon Unit Etalase    : Rp " +
                Barang.formatRupiah(hitungTotalPotensiDiskonEtalase().toLong())
        )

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

// endregion

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa Pewarisan Class Tunggal, tetapi Interface Boleh Jamak:
 *    - Di Kotlin, sebuah class hanya boleh mewarisi 1 superclass (`: Barang(...)`)
 *      karena superclass membawa state dan implementasi sehingga pewarisan ganda
 *      berisiko memicu konflik ambiguitas (*Diamond Problem*).
 *    - Sebaliknya, interface (`Diskonable`, `Cetakable`) hanya mendefinisikan
 *      kontrak perilaku, sehingga satu class aman menandatangani banyak kontrak
 *      sekaligus (`class Transaksi(...) : Diskonable, Cetakable`).
 *
 * 2. Interface Segregation Principle (ISP):
 *    - `Pelanggan` dan `ItemBelanja` tidak memiliki logika diskon produk, maka
 *      keduanya cukup mengimplementasikan `Cetakable` tanpa dipaksa mengisi
 *      method milik `Diskonable`.
 *    - Sebaliknya, `Barang` dan `Transaksi` membutuhkan kedua kemampuan
 *      tersebut, sehingga keduanya mengimplementasikan `Diskonable, Cetakable`.
 *
 * 3. Polimorfisme Lintas Hierarki via Parameter Interface:
 *    - Method `Kasir.cetakDokumenCetakable(objekCetak: Cetakable?)` mampu
 *      memproses `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi`
 *      walaupun keempatnya tidak berbagi superclass yang sama (selain `Any`).
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menambahkan tanda kurung `()` saat mengimplementasikan interface
 *      (`: Diskonable(), Cetakable()`) -> ditolak compiler Kotlin karena
 *      interface tidak memiliki konstruktor.
 *    - Menyamakan total diskon `Transaksi` hanya dengan `potonganPromo`, padahal
 *      `hitungNominalDiskon()` pada faktur harus menjumlahkan `potonganPromo + potonganPoin`.
 * ============================================================================
 */
// endregion
