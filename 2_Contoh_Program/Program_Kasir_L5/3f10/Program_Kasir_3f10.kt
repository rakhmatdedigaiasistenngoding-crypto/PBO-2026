// region HEADER & DOKUMENTASI VERSI 3f10
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f10 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3f10.kt
 * Versi Program : Versi 3f10 (Robust Exception Handling: Standard try-catch-finally)
 *
 * Deskripsi & Evolusi dari Versi 3e20 ke Versi 3f10:
 * Pada Versi 3e20, seluruh entitas master (`Barang` & `Pelanggan`) dan riwayat
 * transaksi (*Header-Detail*) sudah persisten di berkas CSV. Namun di jam sibuk
 * toko, dua masalah nyata sangat sering terjadi: kasir salah ketik huruf `"abc"`
 * pada kolom angka, atau berkas `katalog_3f10.csv` mendadak hilang / berisi satu
 * baris korup akibat salah edit manual.
 * Pada Versi 3f10, seluruh fondasi `3e20` (`abstract class`, `StrategiPromo`,
 * `Diskonable`/`Cetakable`, `Repository`, dan `TransaksiDao`) tetap utuh dan
 * dilapisi pengamanan error standar (`try-catch-finally`):
 * 1. `Kasir.bacaBilanganBulat()`:
 *    - Membaca token teks lalu mengonversinya memakai `teks.toInt()` di dalam
 *      blok `try-catch (NumberFormatException)` agar program tidak pernah *crash*
 *      saat menerima input non-angka.
 * 2. `CsvBarangRepository.muatSemua()`:
 *    - Menggunakan blok `try-catch-finally` eksplisit dengan `BufferedReader`.
 *    - `catch (FileNotFoundException)` / `catch (IOException)` memicu pemulihan
 *      otomatis (`[RECOVERY]`) dengan seed 4 produk baseline dan menyimpan ulang CSV.
 *    - Inner `try-catch` per baris menangkap `NumberFormatException` dan
 *      `IndexOutOfBoundsException` untuk melewati baris rusak/kurang kolom
 *      (`[CSV-WARN] Baris ke-N dilewati...`) tanpa menggagalkan produk lain.
 *    - Blok `finally` selalu menutup `pembaca` jika `!= null` dan mencetak
 *      `[FINALLY] Pembaca katalog_3f10.csv selesai ditutup rapi.`
 *    - Catatan modernisasi: di Kotlin/JVM, penutupan otomatis resource juga
 *      tersedia melalui extension function `.use { ... }` (setara
 *      `try-with-resources` di Java 7+).
 * 3. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG10 : Sirup Marjan Boudoin Cocopandan 460 ml (BarangKonsumsi, DISKON 20%)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, LAYAK)
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, TIDAK LAYAK)
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - **`try` = Zona Uji Coba**: Tempat menaruh kode berisiko gagal, misalnya
 *   mengubah teks jadi angka atau membuka berkas `katalog_3f10.csv` dari disk.
 * - **`catch` = Airbag / Sabuk Pengaman & Tombol Undo**: Kalau error kejadian,
 *   aplikasi tidak langsung meledak (*crash*), melainkan berbelok aman ke blok
 *   `catch` untuk mencetak peringatan atau memulihkan data supaya transaksi jalan terus.
 * - **`finally` = Petugas Kebersihan Penutup Pintu**: Mau proses tadi sukses
 *   mulus ataupun jatuh ke `catch`, blok `finally` pasti tetap dijalankan untuk
 *   menutup `BufferedReader` agar tidak bocor resource (*resource leak*).
 *   Di Kotlin modern, `.use { ... }` berperan seperti pintu otomatis yang
 *   otomatis menutup stream di balik layar (mirip `try-with-resources` di Java).
 *
 * Standar Penamaan Internasional (Kotlin Coding Conventions - JetBrains):
 * - Interface / Class   : PascalCase (`CsvBarangRepository`, `TransaksiDao`, `StrategiPromo`)
 * - Function & Property : camelCase (`bacaBilanganBulat`, `muatSemua`, `simpanTransaksi`)
 * - Konstanta           : UPPER_SNAKE_CASE (`HEADER_CSV`, `TANGGAL_REFERENSI`, `INPUT_INVALID`)
 *
 * Komparasi Singkat dengan C++ & Java (Baseline Learning):
 * - Di C++, konversi `std::stoi(teks)` melempar `std::invalid_argument` /
 *   `std::out_of_range`, dan C++ tidak memiliki keyword `finally` (pembersihan
 *   resource mengandalkan RAII / destructor).
 * - Di Kotlin (sama dengan Java di JVM), seluruh exception bersifat unchecked
 *   (tidak ada kewajiban `throws`), namun mekanisme `try-catch-finally` tetap
 *   tersedia eksplisit dan bahkan bisa dipakai sebagai *expression* yang
 *   mengembalikan nilai (`return try { ... } catch { ... }`).
 * ============================================================================
 */
// endregion

import java.io.BufferedReader // Pembaca stream karakter berbasis buffer untuk baca CSV per baris
import java.io.File // Representasi path berkas pada sistem file lokal (cek exists & length)
import java.io.FileInputStream // Stream byte mentah untuk membaca berkas dari disk
import java.io.FileNotFoundException // Exception spesifik saat berkas CSV belum ada di disk
import java.io.FileOutputStream // Stream byte mentah untuk menulis/append berkas ke disk
import java.io.IOException // Exception umum kegagalan operasi baca/tulis berkas
import java.io.InputStreamReader // Jembatan byte -> karakter dengan charset eksplisit UTF-8
import java.io.OutputStreamWriter // Jembatan karakter -> byte UTF-8 tanpa menulis BOM
import java.io.PrintWriter
import java.nio.charset.StandardCharsets // Konstanta charset standar UTF_8 lintas OS
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.Scanner
import kotlin.math.max
import kotlin.math.min

// region MULAI LOGIKA PROGRAM UTAMA

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

/**
 * Kontrak entitas yang memiliki perhitungan potongan harga dan harga akhir.
 */
interface Diskonable {
    fun hitungNominalDiskon(): Int

    fun hitungHargaSetelahDiskon(): Int

    fun getLabelDiskon(): String
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkap ke konsol.
 */
interface Cetakable {
    fun formatTeksCetak(): String

    fun cetakKeKonsol()
}

/**
 * Kontrak Strategy Pattern agar promo dapat ditukar saat checkout.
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
        // Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
        val qtyPerSku = LinkedHashMap<String, Int>()
        for (item in daftarItem) {
            val kode = item.getBarang().getKode().uppercase(Locale.ROOT)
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

// ============================================================================
// HIERARKI 1: ABSTRACT BARANG : DISKONABLE, CETAKABLE
// ============================================================================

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

    abstract fun isLayakJual(): Boolean

    abstract fun hitungHargaJual(): Int

    abstract fun getLabelStatusJual(): String

    abstract fun getJenisSubclass(): String

    abstract fun getInfoKhusus(): String

    abstract fun getNilaiInfoKhususCsv(): String

    override fun hitungNominalDiskon(): Int = max(0, harga - hitungHargaJual())

    override fun hitungHargaSetelahDiskon(): Int = hitungHargaJual()

    override fun getLabelDiskon(): String = getLabelStatusJual()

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
            println(
                "[PERINGATAN] Format tanggal kedaluwarsa tidak valid ('$tanggalKadaluarsa') " +
                    "pada $kode; dianggap aman sementara."
            )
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

    override fun getNilaiInfoKhususCsv(): String = tanggalKadaluarsa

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

    override fun getNilaiInfoKhususCsv(): String = kondisiKemasan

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

// ============================================================================
// HIERARKI 2: ABSTRACT PELANGGAN : CETAKABLE
// ============================================================================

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

// ============================================================================
// ITEMBELANJA & TRANSAKSI (MULTIPLE INTERFACES: DISKONABLE, CETAKABLE)
// ============================================================================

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

class Transaksi(
    private val noTransaksi: String,
    private val pelanggan: Pelanggan
) : Diskonable, Cetakable {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3f10"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"
        const val WAKTU_TRANSAKSI_DEFAULT = "01/12/2026 11:00 WIB"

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
    fun getDaftarItem(): List<ItemBelanja> = daftarItem
    fun getStrategiPromo(): StrategiPromo = strategiPromo
    fun getPotonganPromo(): Int = potonganPromo
    fun getPoinDitukar(): Int = poinDitukar
    fun getPotonganPoin(): Int = potonganPoin
    fun getUangBayar(): Int = uangBayar
    fun getPoinDidapat(): Int = poinDidapat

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
        println("Waktu Transaksi       : $WAKTU_TRANSAKSI_DEFAULT")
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
        // Contoh pembanding modern Kotlin: .use { ... } otomatis menutup stream (setara try-with-resources Java).
        try {
            PrintWriter(OutputStreamWriter(FileOutputStream(namaBerkas), StandardCharsets.UTF_8)).use { berkas ->
                berkas.print("==================================================================================\n")
                berkas.print("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
                berkas.print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
                berkas.print("==================================================================================\n")
                berkas.print("No. Transaksi         : $noTransaksi\n")
                berkas.print("Waktu Transaksi       : $WAKTU_TRANSAKSI_DEFAULT\n")
                berkas.print("Kasir / Engine        : PBO $VERSI_PROGRAM (Exception Handling: Standard try-catch-finally)\n")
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
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas': ${e.message}")
        }
    }
}

// ============================================================================
// LAPISAN PERSISTENCE: REPOSITORY MASTER (3e10) & DAO RIWAYAT TRANSAKSI (3e20)
// DILENGKAPI STANDARD EXCEPTION HANDLING TRY-CATCH-FINALLY (3f10)
// ============================================================================

/**
 * Kontrak Repository untuk entitas katalog barang polimorfis.
 */
interface BarangRepository {
    fun muatSemua(): List<Barang>

    fun simpanSemua(daftarBarang: List<Barang>)
}

/**
 * Kontrak Repository untuk entitas pelanggan polimorfis (Reguler & Member).
 */
interface PelangganRepository {
    fun muatSemua(): List<Pelanggan>

    fun simpanSemua(daftarPelanggan: List<Pelanggan>)
}

/**
 * Kontrak Data Access Object (DAO) khusus persistensi riwayat transaksi
 * berarsitektur Header-Detail agar nomor nota berlanjut lintas restart.
 */
interface TransaksiDao {
    fun simpanTransaksi(trx: Transaksi)

    fun hitungJumlahTransaksiTersimpan(): Int

    fun muatRingkasanRiwayat(): List<String>
}

class CsvBarangRepository(pathCsvAwal: String = "katalog_3f10.csv") : BarangRepository {
    companion object {
        private const val PEMISAH_CSV = ";"
        private const val HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus"

        private fun bersihkanTeksCsv(teks: String?): String =
            teks?.replace(";", ",")?.trim() ?: ""
    }

    private val pathCsv: String =
        if (pathCsvAwal.trim().isNotEmpty()) pathCsvAwal.trim() else "katalog_3f10.csv"

    // 4 produk baseline acak Versi 3f10 (2 ganjil, 2 genap dari Master BRG01-BRG20)
    private fun buatSeedAwal(): List<Barang> = listOf(
        BarangKonsumsi("BRG10", "Sirup Marjan Boudoin Cocopandan 460 ml", "Minuman", 22000, 25, "12-12-2026"),
        BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40, "BAIK"),
        BarangKonsumsi("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35, "10-09-2027"),
        BarangKonsumsi("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30, "25-11-2026")
    )

    override fun muatSemua(): List<Barang> {
        // Pola eksplisit try-catch-finally agar alur pemulihan & penutupan stream terlihat jelas.
        // Catatan: pada kode produksi Kotlin, kamu juga bisa memakai extension `.use { ... }`.
        var hasil: MutableList<Barang> = ArrayList()
        var pembaca: BufferedReader? = null
        var nomorBaris = 0
        var perluSimpanUlang = false

        try {
            val berkas = File(pathCsv)
            pembaca = BufferedReader(InputStreamReader(FileInputStream(berkas), StandardCharsets.UTF_8))
            var barisPertama = true
            while (true) {
                var baris = pembaca.readLine() ?: break
                if (barisPertama) {
                    if (baris.startsWith("\uFEFF")) {
                        baris = baris.substring(1)
                    }
                    barisPertama = false
                }
                nomorBaris++
                val bersih = baris.trim()
                if (bersih.isEmpty() || bersih.startsWith("kode;")) {
                    continue
                }
                // Inner try-catch per baris: 1 baris CSV rusak tidak menghentikan pemuatan baris valid lainnya.
                try {
                    val kolom = bersih.split(PEMISAH_CSV)
                    if (kolom.size < 7) {
                        throw IndexOutOfBoundsException("jumlah kolom ${kolom.size} < 7")
                    }
                    val kode = kolom[0].trim()
                    val nama = kolom[1].trim()
                    val kategori = kolom[2].trim()
                    val harga = kolom[3].trim().toInt()
                    val stok = kolom[4].trim().toInt()
                    val jenisSubclass = kolom[5].trim()
                    val infoKhusus = kolom[6].trim()

                    if (jenisSubclass.equals("BarangRumahTangga", ignoreCase = true) ||
                        jenisSubclass.equals("RUMAH_TANGGA", ignoreCase = true)
                    ) {
                        hasil.add(BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus))
                    } else {
                        hasil.add(BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus))
                    }
                } catch (e: NumberFormatException) {
                    println("[CSV-WARN] Baris ke-$nomorBaris dilewati (${e.javaClass.simpleName}): ${e.message}")
                } catch (e: IndexOutOfBoundsException) {
                    println("[CSV-WARN] Baris ke-$nomorBaris dilewati (${e.javaClass.simpleName}): ${e.message}")
                }
            }
        } catch (_: FileNotFoundException) {
            println("[RECOVERY] Berkas '$pathCsv' belum ditemukan; membuat seed 4 produk baseline.")
            hasil = buatSeedAwal().toMutableList()
            perluSimpanUlang = true
        } catch (e: IOException) {
            println("[RECOVERY] Gagal membaca '$pathCsv' (${e.message}); memulihkan dengan seed 4 produk baseline.")
            hasil = buatSeedAwal().toMutableList()
            perluSimpanUlang = true
        } finally {
            // Blok finally SELALU berjalan baik saat sukses normal maupun saat terjadi exception.
            if (pembaca != null) {
                try {
                    pembaca.close()
                } catch (e: IOException) {
                    println("[PERINGATAN] Gagal menutup pembaca '$pathCsv': ${e.message}")
                }
            }
            println("[FINALLY] Pembaca $pathCsv selesai ditutup rapi.")
        }

        if (hasil.isEmpty()) {
            println("[RECOVERY] Katalog '$pathCsv' kosong atau seluruh baris rusak; memulihkan dengan seed 4 produk baseline.")
            hasil = buatSeedAwal().toMutableList()
            perluSimpanUlang = true
        }
        if (perluSimpanUlang) {
            simpanSemua(hasil)
        }
        return hasil
    }

    override fun simpanSemua(daftarBarang: List<Barang>) {
        try {
            PrintWriter(OutputStreamWriter(FileOutputStream(pathCsv, false), StandardCharsets.UTF_8)).use { penulis ->
                penulis.print("$HEADER_CSV\n")
                for (b in daftarBarang) {
                    penulis.print(
                        "${bersihkanTeksCsv(b.getKode())}$PEMISAH_CSV" +
                            "${bersihkanTeksCsv(b.getNama())}$PEMISAH_CSV" +
                            "${bersihkanTeksCsv(b.getKategori())}$PEMISAH_CSV" +
                            "${b.getHarga()}$PEMISAH_CSV" +
                            "${b.getStok()}$PEMISAH_CSV" +
                            "${bersihkanTeksCsv(b.getJenisSubclass())}$PEMISAH_CSV" +
                            "${bersihkanTeksCsv(b.getNilaiInfoKhususCsv())}\n"
                    )
                }
            }
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menyimpan katalog ke '$pathCsv': ${e.message}")
        }
    }
}

class CsvPelangganRepository(pathCsvAwal: String = "pelanggan_3f10.csv") : PelangganRepository {
    companion object {
        private const val PEMISAH_CSV = ";"
        private const val HEADER_CSV = "id;nama;tipe;no_member;poin"

        private fun bersihkanTeksCsv(teks: String?): String =
            teks?.replace(";", ",")?.trim() ?: ""

        private fun parseIntAman(nilai: String, nilaiBawaan: Int): Int {
            return try {
                nilai.trim().toInt()
            } catch (_: NumberFormatException) {
                println("[CSV-WARN] Nilai poin tidak valid ('$nilai'); memakai nilai bawaan $nilaiBawaan.")
                nilaiBawaan
            }
        }
    }

    private val pathCsv: String =
        if (pathCsvAwal.trim().isNotEmpty()) pathCsvAwal.trim() else "pelanggan_3f10.csv"

    private fun buatSeedAwal(): List<Pelanggan> = listOf(
        PelangganReguler("PLG-01", "Ibu Sari"),
        PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
        PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0)
    )

    override fun muatSemua(): List<Pelanggan> {
        val berkas = File(pathCsv)
        if (!berkas.exists() || berkas.length() == 0L) {
            val seed = buatSeedAwal()
            simpanSemua(seed)
            println("[REPO] Berkas '$pathCsv' belum ada; seed 3 pelanggan dibuat.")
            return seed
        }

        val hasil = ArrayList<Pelanggan>()
        try {
            BufferedReader(InputStreamReader(FileInputStream(berkas), StandardCharsets.UTF_8)).use { pembaca ->
                var barisPertama = true
                while (true) {
                    var baris = pembaca.readLine() ?: break
                    if (barisPertama) {
                        if (baris.startsWith("\uFEFF")) {
                            baris = baris.substring(1)
                        }
                        barisPertama = false
                    }
                    val bersih = baris.trim()
                    if (bersih.isEmpty() || bersih.startsWith("id;")) {
                        continue
                    }
                    val kolom = bersih.split(PEMISAH_CSV)
                    if (kolom.size < 5) {
                        continue
                    }
                    val id = kolom[0].trim()
                    val nama = kolom[1].trim()
                    val tipe = kolom[2].trim()
                    val noMember = kolom[3].trim()
                    val poin = parseIntAman(kolom[4], 0)

                    if (tipe.equals("Member", ignoreCase = true)) {
                        hasil.add(PelangganMember(id, nama, noMember, poin))
                    } else {
                        hasil.add(PelangganReguler(id, nama))
                    }
                }
            }
        } catch (e: IOException) {
            println("[RECOVERY] Gagal membaca '$pathCsv' (${e.message}), memuat seed awal.")
            return buatSeedAwal()
        }

        if (hasil.isEmpty()) {
            val seed = buatSeedAwal()
            simpanSemua(seed)
            return seed
        }
        return hasil
    }

    override fun simpanSemua(daftarPelanggan: List<Pelanggan>) {
        try {
            PrintWriter(OutputStreamWriter(FileOutputStream(pathCsv, false), StandardCharsets.UTF_8)).use { penulis ->
                penulis.print("$HEADER_CSV\n")
                for (p in daftarPelanggan) {
                    var noMember = "-"
                    var poin = 0
                    if (p is PelangganMember) {
                        noMember = p.getNoMember()
                        poin = p.getPoin()
                    }
                    penulis.print(
                        "${bersihkanTeksCsv(p.getIdPelanggan())}$PEMISAH_CSV" +
                            "${bersihkanTeksCsv(p.getNamaPelanggan())}$PEMISAH_CSV" +
                            "${bersihkanTeksCsv(p.getJenisPelanggan())}$PEMISAH_CSV" +
                            "${bersihkanTeksCsv(noMember)}$PEMISAH_CSV" +
                            "$poin\n"
                    )
                }
            }
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menyimpan data pelanggan ke '$pathCsv': ${e.message}")
        }
    }
}

/**
 * Implementasi DAO berbasis pasangan berkas CSV Header-Detail dalam mode append
 * UTF-8 tanpa BOM agar histori transaksi sebelumnya tidak tertimpa.
 */
class CsvTransaksiDao(
    private val pathHeaderCsv: String = "riwayat_transaksi_3f10.csv",
    private val pathDetailCsv: String = "detail_item_3f10.csv"
) : TransaksiDao {
    companion object {
        private const val HEADER_RIWAYAT_CSV =
            "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;" +
                "potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat"
        private const val HEADER_DETAIL_CSV =
            "no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal"

        private fun bersihkanTeksCsv(teks: String?): String =
            teks?.replace(";", ",")?.trim() ?: ""

        private fun parseIntAman(nilai: String, nilaiBawaan: Int): Int {
            return try {
                nilai.trim().toInt()
            } catch (_: NumberFormatException) {
                println("[CSV-WARN] Nilai angka transaksi tidak valid ('$nilai'); memakai nilai bawaan $nilaiBawaan.")
                nilaiBawaan
            }
        }
    }

    private fun perluTulisHeader(pathBerkas: String): Boolean {
        val berkas = File(pathBerkas)
        return !berkas.exists() || berkas.length() == 0L
    }

    override fun simpanTransaksi(trx: Transaksi) {
        val headerBaru = perluTulisHeader(pathHeaderCsv)
        val detailBaru = perluTulisHeader(pathDetailCsv)

        try {
            // FileOutputStream(..., true) membuka berkas dalam mode append (menambah di akhir).
            PrintWriter(OutputStreamWriter(FileOutputStream(pathHeaderCsv, true), StandardCharsets.UTF_8)).use { penulisHdr ->
                if (headerBaru) {
                    penulisHdr.print("$HEADER_RIWAYAT_CSV\n")
                }
                val p = trx.getPelanggan()
                val namaPromo = trx.getStrategiPromo().getNamaPromo()
                penulisHdr.print(
                    "${bersihkanTeksCsv(trx.getNoTransaksi())};" +
                        "${bersihkanTeksCsv(Transaksi.WAKTU_TRANSAKSI_DEFAULT)};" +
                        "${bersihkanTeksCsv(p.getIdPelanggan())};" +
                        "${bersihkanTeksCsv(p.getNamaPelanggan())};" +
                        "${trx.hitungTotalTagihan()};" +
                        "${bersihkanTeksCsv(namaPromo)};" +
                        "${trx.getPotonganPromo()};" +
                        "${trx.getPoinDitukar()};" +
                        "${trx.getPotonganPoin()};" +
                        "${trx.hitungTotalAkhir()};" +
                        "${trx.getUangBayar()};" +
                        "${trx.hitungKembalian()};" +
                        "${trx.getPoinDidapat()}\n"
                )
            }
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menulis header transaksi ke '$pathHeaderCsv': ${e.message}")
            return
        }

        var jumlahBarisDetail = 0
        try {
            PrintWriter(OutputStreamWriter(FileOutputStream(pathDetailCsv, true), StandardCharsets.UTF_8)).use { penulisDet ->
                if (detailBaru) {
                    penulisDet.print("$HEADER_DETAIL_CSV\n")
                }
                for (item in trx.getDaftarItem()) {
                    val b = item.getBarang()
                    penulisDet.print(
                        "${bersihkanTeksCsv(trx.getNoTransaksi())};" +
                            "${bersihkanTeksCsv(b.getKode())};" +
                            "${bersihkanTeksCsv(b.getNama())};" +
                            "${item.getKuantitas()};" +
                            "${b.hitungHargaJual()};" +
                            "${item.hitungSubtotal()}\n"
                    )
                    jumlahBarisDetail++
                }
            }
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menulis detail item ke '$pathDetailCsv': ${e.message}")
            return
        }

        println(
            "[DAO] Transaksi ${trx.getNoTransaksi()} ($jumlahBarisDetail baris detail) " +
                "disimpan ke $pathHeaderCsv & $pathDetailCsv."
        )
    }

    override fun hitungJumlahTransaksiTersimpan(): Int {
        val berkas = File(pathHeaderCsv)
        if (!berkas.exists() || berkas.length() == 0L) {
            return 0
        }
        var jumlah = 0
        try {
            BufferedReader(InputStreamReader(FileInputStream(berkas), StandardCharsets.UTF_8)).use { pembaca ->
                var barisPertama = true
                while (true) {
                    var baris = pembaca.readLine() ?: break
                    if (barisPertama) {
                        if (baris.startsWith("\uFEFF")) {
                            baris = baris.substring(1)
                        }
                        barisPertama = false
                    }
                    val bersih = baris.trim()
                    if (bersih.isEmpty() || bersih.startsWith("no_transaksi;")) {
                        continue
                    }
                    jumlah++
                }
            }
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menghitung transaksi dari '$pathHeaderCsv': ${e.message}")
            return 0
        }
        return jumlah
    }

    override fun muatRingkasanRiwayat(): List<String> {
        val ringkasan = ArrayList<String>()
        val berkas = File(pathHeaderCsv)
        if (!berkas.exists() || berkas.length() == 0L) {
            return ringkasan
        }
        try {
            BufferedReader(InputStreamReader(FileInputStream(berkas), StandardCharsets.UTF_8)).use { pembaca ->
                var barisPertama = true
                while (true) {
                    var baris = pembaca.readLine() ?: break
                    if (barisPertama) {
                        if (baris.startsWith("\uFEFF")) {
                            baris = baris.substring(1)
                        }
                        barisPertama = false
                    }
                    val bersih = baris.trim()
                    if (bersih.isEmpty() || bersih.startsWith("no_transaksi;")) {
                        continue
                    }
                    val kolom = bersih.split(";")
                    if (kolom.size < 13) {
                        continue
                    }
                    val noTrx = kolom[0].trim()
                    val waktu = kolom[1].trim()
                    val idPlg = kolom[2].trim()
                    val namaPlg = kolom[3].trim()
                    val namaPromo = kolom[5].trim()
                    val potPromo = parseIntAman(kolom[6], 0)
                    val poinTukar = parseIntAman(kolom[7], 0)
                    val totalAkhir = parseIntAman(kolom[9], 0)
                    val poinDapat = parseIntAman(kolom[12], 0)

                    ringkasan.add(
                        "[$noTrx | $waktu] $namaPlg ($idPlg)" +
                            " | Akhir: Rp ${Barang.formatRupiah(totalAkhir.toLong())}" +
                            " | Promo: $namaPromo (-Rp ${Barang.formatRupiah(potPromo.toLong())})" +
                            " | Redeem: $poinTukar pt | Poin: +$poinDapat"
                    )
                }
            }
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal memuat riwayat dari '$pathHeaderCsv': ${e.message}")
        }
        return ringkasan
    }
}

// ============================================================================
// KASIR CONTROLLER (INTEGRASI REPOSITORY, DAO, & INPUT GUARD TRY-CATCH)
// ============================================================================

class Kasir(
    private val prefixTransaksi: String,
    private val barangRepo: BarangRepository = CsvBarangRepository(),
    private val pelangganRepo: PelangganRepository = CsvPelangganRepository(),
    private val transaksiDao: TransaksiDao = CsvTransaksiDao()
) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3f10"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"

        private const val INPUT_VALID = 1
        private const val INPUT_INVALID = 0
        private const val INPUT_EOF = -1
    }

    private var etalase: List<Barang> = barangRepo.muatSemua()
    private var daftarPelanggan: List<Pelanggan> = pelangganRepo.muatSemua()
    private val daftarPromo = ArrayList<StrategiPromo>()
    private val riwayatTransaksi = ArrayList<Transaksi>()
    private var totalPelangganTerlayani = 0
    private var totalOmsetShift = 0
    private val scanner = Scanner(System.`in`)

    init {
        inisialisasiPromo()
    }

    private fun inisialisasiPromo() {
        daftarPromo.clear()
        daftarPromo.add(PromoNormal())
        daftarPromo.add(PromoJumatBerkah())
        daftarPromo.add(PromoHariRaya())
        daftarPromo.add(PromoBundling())
    }

    fun cetakDokumenCetakable(objekCetak: Cetakable?) {
        objekCetak?.cetakKeKonsol()
    }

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
        val teks = scanner.next().trim()
        return try {
            hasil[0] = teks.toInt()
            INPUT_VALID
        } catch (_: NumberFormatException) {
            println("[GALAT] Input harus berupa bilangan bulat yang valid (tertangkap NumberFormatException)!")
            if (scanner.hasNextLine()) {
                scanner.nextLine()
            }
            INPUT_INVALID
        }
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
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f10)")
        println("     PBO ENGINE: STANDARD TRY-CATCH-FINALLY & RECOVERY I/O BERKAS CSV")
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
        val tersimpan = transaksiDao.hitungJumlahTransaksiTersimpan()
        println(
            "[DAO INIT] Jumlah transaksi tersimpan di disk: $tersimpan" +
                " | Nomor nota berikutnya: ${buatNomorTransaksi(tersimpan + 1)}"
        )
    }

    fun tampilkanFooterProgram() {
        cetakGarisPemisah('=', 82)
        println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        println("         Program Kasir 3f10 Selesai Dieksekusi dengan Bersih & Tertib.")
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
        val kodeNota = buatNomorTransaksi(noUrutTransaksi)
        println("\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi [$kodeNota] <<<")
        val pelangganDipilih = pilihPelanggan() ?: return 0
        println("[INFO] Melayani: ${pelangganDipilih.formatTeksCetak()}")

        val trx = Transaksi(kodeNota, pelangganDipilih)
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

        // Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
        barangRepo.simpanSemua(etalase)
        pelangganRepo.simpanSemua(daftarPelanggan)
        transaksiDao.simpanTransaksi(trx)

        return trx.hitungTotalAkhir()
    }

    fun tampilkanRekapitulasiShift() {
        println()
        cetakGarisPemisah('=', 82)
        println("   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO (TRY-CATCH-FINALLY)")
        cetakGarisPemisah('=', 82)
        println("Total Pelanggan Terlayani : $totalPelangganTerlayani Orang")
        println("Total Omset Penjualan     : Rp ${Barang.formatRupiah(totalOmsetShift.toLong())}")

        println("\nRINGKASAN TRANSAKSI SHIFT AKTIF:")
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

        val historiTersimpan = transaksiDao.muatRingkasanRiwayat()
        println("\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO (${historiTersimpan.size} Faktur):")
        for (barisRiwayat in historiTersimpan) {
            println(" * $barisRiwayat")
        }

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
            val noUrutBerikutnya = transaksiDao.hitungJumlahTransaksiTersimpan() + 1
            totalPelangganTerlayani++
            totalOmsetShift += prosesSatuPelanggan(noUrutBerikutnya)
        } while (konfirmasiLanjutSesi())
        tampilkanRekapitulasiShift()
        tampilkanFooterProgram()
    }
}

fun main() {
    val barangRepo: BarangRepository = CsvBarangRepository("katalog_3f10.csv")
    val pelangganRepo: PelangganRepository = CsvPelangganRepository("pelanggan_3f10.csv")
    val transaksiDao: TransaksiDao = CsvTransaksiDao("riwayat_transaksi_3f10.csv", "detail_item_3f10.csv")
    val kasir = Kasir("TRX261201-", barangRepo, pelangganRepo, transaksiDao)
    kasir.jalankanShift()
}

// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Urutan Eksekusi `try`, Multi-`catch`, dan `finally`:
 *    - Kotlin menjalankan isi `try` dari atas ke bawah. Begitu satu exception
 *      muncul (misalnya `FileNotFoundException`), sisa baris di dalam `try`
 *      langsung dilewati dan kendali berpindah ke `catch` pertama yang cocok.
 *    - Setelah `try` selesai normal maupun sesudah `catch` selesai ditangani,
 *      blok `finally` dijamin selalu dijalankan untuk menutup `BufferedReader`
 *      agar handle berkas OS tidak bocor.
 *    - Pada `CsvBarangRepository.muatSemua()`, `catch` spesifik
 *      (`FileNotFoundException`) ditempatkan SEBELUM `catch` umum (`IOException`).
 *
 * 2. Exception di Kotlin (Unchecked vs Interop JVM):
 *    - Berbeda dari Java, Kotlin tidak memiliki *checked exception* yang wajib
 *      ditulis di `throws`, namun exception JVM (`FileNotFoundException`,
 *      `IOException`, `NumberFormatException`, `IndexOutOfBoundsException`)
 *      tetap ditangkap dengan `try-catch-finally` standar agar aplikasi tangguh.
 *
 * 3. `try-catch-finally` Manual vs `.use { ... }`:
 *    - Pada `CsvBarangRepository.muatSemua()`, kita menulis `try-catch-finally`
 *      secara manual agar mahasiswa melihat `pembaca.close()` yang dijaga
 *      `if (pembaca != null)` secara eksplisit.
 *    - Pada kode produksi Kotlin, objek `Closeable` dapat dibuka dengan `.use { ... }`
 *      (setara `try-with-resources` di Java 7+), seperti pada
 *      `Transaksi.eksporNotaBerkas()`, `CsvPelangganRepository`, dan `CsvTransaksiDao`.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Empty catch block / silent swallow (`catch (_: Exception) {}`): menyembunyikan
 *      bug sehingga aplikasi tampak normal padahal data hilang/rusak.
 *      Setiap blok `catch` wajib mencetak pesan log/peringatan atau memulihkan state.
 *    - Menaruh loop pembacaan CSV di luar inner `try-catch`: satu baris rusak
 *      saja akan menggagalkan seluruh sisa baris valid di bawahnya.
 *    - Lupa memeriksa `if (pembaca != null)` sebelum memanggil `pembaca.close()`
 *      di dalam blok `finally` (memicu `NullPointerException` baru bila file gagal dibuka).
 * ============================================================================
 */
// endregion
