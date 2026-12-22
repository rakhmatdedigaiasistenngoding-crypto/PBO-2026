// region HEADER & EDUKASI VERSI 3e10
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3e10 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3e10.kt
 * Versi Program : Versi 3e10 (Persistence: Repository Pattern Polimorfis - CSV)
 *
 * Deskripsi & Evolusi dari Versi 3d30 ke Versi 3e10:
 * Pada Versi 3d30, seluruh data `etalase` dan `daftarPelanggan` masih
 * di-hardcode di dalam RAM. Begitu program ditutup, stok yang terjual dan
 * saldo poin Member yang berubah langsung ter-reset ke angka awal!
 * Pada Versi 3e10, kita tetap mempertahankan seluruh pilar PBO 3d10-3d30
 * (`abstract class Barang`, `abstract class Pelanggan`, `StrategiPromo`,
 * `Diskonable`, dan `Cetakable`), lalu menambahkan lapisan **Persistence**
 * menggunakan pola desain **Repository Pattern Polimorfis**:
 * 1. Kontrak `interface BarangRepository` & `interface PelangganRepository`:
 *    - `muatSemua()` untuk memuat & merekonstruksi objek dari media simpan.
 *    - `simpanSemua(...)` untuk menyimpan kondisi terbaru objek ke disk.
 * 2. Implementasi Konkret CSV (UTF-8 tanpa BOM, pemisah titik koma `;`):
 *    - `CsvBarangRepository` -> berkas `katalog_3e10.csv`
 *      Format baris: `kode;nama;kategori;harga;stok;jenis_subclass;info_khusus`
 *      Otomatis *seed* 4 produk baseline (BRG02, BRG15, BRG09, BRG20) bila
 *      berkas belum tersedia, lalu merekonstruksi `BarangKonsumsi` vs
 *      `BarangRumahTangga` secara polimorfis saat `muatSemua()`.
 *    - `CsvPelangganRepository` -> berkas `pelanggan_3e10.csv`
 *      Format baris: `id;nama;tipe;no_member;poin`
 *      Otomatis *seed* 3 pelanggan baseline (PLG-01 Ibu Sari, PLG-02 Pak Andi,
 *      PLG-03 Mba Rina) bila berkas belum ada, serta merekonstruksi
 *      `PelangganReguler` vs `PelangganMember`.
 * 3. Dependency Injection (DI) & Auto-Sync di `Kasir`:
 *    - `Kasir` menerima `BarangRepository` & `PelangganRepository` lewat
 *      konstruktor, memanggil `muatSemua()` saat `inisialisasi()`, dan
 *      otomatis menyinkronkan kedua repositori via `simpanSemua(...)` tepat
 *      setelah setiap transaksi dibayar lunas.
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - *In-Memory* vs *Repository* = **Main Game Tanpa Save vs Memory Card / Cloud Save**:
 *   Program 3a-3d itu seperti main konsol tanpa *Memory Card*—begitu listrik
 *   mati, progres stok & poin balik ke nol. Dengan *Repository*, tiap selesai
 *   checkout program langsung menekan tombol *Save* ke berkas CSV!
 * - *Repository Interface* = **Colokan Adaptor Universal**:
 *   `Kasir` cukup memanggil kontrak `barangRepo.simpanSemua(etalase)` lewat
 *   interface `BarangRepository`. Ia tidak peduli di balik layar data disimpan
 *   ke CSV (`CsvBarangRepository`) atau nanti diganti ke database SQLite—persis
 *   seperti HP yang tetap ngecas pakai kabel USB baik dari PLN maupun powerbank.
 *
 * Standar Penamaan Internasional (Kotlin Coding Conventions - JetBrains):
 * - Interface / Class   : PascalCase (`BarangRepository`, `CsvBarangRepository`)
 * - Function & Property : camelCase (`muatSemua`, `simpanSemua`, `barangRepo`)
 * - Konstanta           : UPPER_SNAKE_CASE (`PEMISAH_CSV`, `HEADER_CSV`)
 *
 * Komparasi Singkat dengan C++ & Java (Baseline Learning):
 * - Di C++, kontrak Repository dibuat dengan class berisi *pure virtual
 *   function* (`virtual vector<Barang*> muatSemua() = 0;`) dan I/O berkas
 *   memakai `<fstream>` (`std::ifstream` / `std::ofstream`).
 * - Di Kotlin (sama seperti Java), kontrak memakai `interface`, sedangkan
 *   baca-tulis berkas UTF-8 tanpa BOM dapat memakai `BufferedReader` +
 *   `InputStreamReader` dan `PrintWriter` + `OutputStreamWriter` dengan
 *   `StandardCharsets.UTF_8` serta blok `.use { ... }` agar stream otomatis
 *   tertutup aman (*automatic resource management*).
 * ============================================================================
 */
// endregion

import java.io.BufferedReader // Pembaca stream karakter berbasis buffer untuk baca CSV per baris
import java.io.File // Representasi path berkas pada sistem file lokal (cek exists & length)
import java.io.FileInputStream // Stream byte mentah untuk membaca berkas dari disk
import java.io.FileOutputStream // Stream byte mentah untuk menulis berkas ke disk
import java.io.IOException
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

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)

/**
 * Kontrak entitas yang memiliki kemampuan perhitungan diskon (ISP: terpisah
 * dari kemampuan cetak agar entitas non-diskon tidak dipaksa memilikinya).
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

// endregion

// region HIERARKI 1: ABSTRACT BARANG : DISKONABLE, CETAKABLE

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

// region LAPISAN PERSISTENCE: REPOSITORY PATTERN POLIMORFIS (VERSI 3e10)

/**
 * Kontrak abstraksi akses data Barang.
 * Mengapa interface? Agar Kasir cukup mengenal "apa yang bisa dilakukan"
 * (muatSemua & simpanSemua), tanpa peduli "di mana" data disimpan (CSV/SQLite).
 */
interface BarangRepository {
    fun muatSemua(): List<Barang>

    fun simpanSemua(daftarBarang: List<Barang>)
}

/**
 * Kontrak abstraksi akses data Pelanggan beserta saldo poin Member-nya.
 */
interface PelangganRepository {
    fun muatSemua(): List<Pelanggan>

    fun simpanSemua(daftarPelanggan: List<Pelanggan>)
}

/**
 * Implementasi BarangRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: kode;nama;kategori;harga;stok;jenis_subclass;info_khusus
 */
class CsvBarangRepository(pathCsvAwal: String = "katalog_3e10.csv") : BarangRepository {
    companion object {
        private const val PEMISAH_CSV = ";"
        private const val HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus"
    }

    private val pathCsv: String =
        if (pathCsvAwal.trim().isNotEmpty()) pathCsvAwal.trim() else "katalog_3e10.csv"

    fun getPathCsv(): String = pathCsv

    // 4 produk baseline acak Versi 3e10 (2 ganjil, 2 genap dari Master BRG01-BRG20)
    private fun buatDataSeedAwal(): List<Barang> {
        val seed = ArrayList<Barang>()
        seed.add(BarangKonsumsi("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-12-2026"))
        seed.add(BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "BAIK"))
        seed.add(BarangKonsumsi("BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "15-10-2027"))
        seed.add(BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_BERAT"))
        return seed
    }

    override fun muatSemua(): List<Barang> {
        val berkas = File(pathCsv)
        if (!berkas.exists() || berkas.length() == 0L) {
            val seed = buatDataSeedAwal()
            simpanSemua(seed)
            println("[REPOSITORY] Seed awal barang ditulis ke $pathCsv (${seed.size} produk).")
            return seed
        }

        val hasil = ArrayList<Barang>()
        try {
            BufferedReader(InputStreamReader(FileInputStream(berkas), StandardCharsets.UTF_8)).use { pembaca ->
                var barisPertama = true
                while (true) {
                    var baris = pembaca.readLine() ?: break
                    if (barisPertama) {
                        // Bersihkan penanda BOM bila berkas sempat diedit editor eksternal.
                        if (baris.startsWith("\uFEFF")) {
                            baris = baris.substring(1)
                        }
                        barisPertama = false
                    }
                    val bersih = baris.trim()
                    if (bersih.isEmpty() || bersih.lowercase(Locale.ROOT).startsWith("kode;")) {
                        continue
                    }
                    val kolom = bersih.split(PEMISAH_CSV)
                    if (kolom.size < 7) {
                        continue
                    }
                    val kode = kolom[0].trim()
                    val nama = kolom[1].trim()
                    val kategori = kolom[2].trim()
                    val harga = kolom[3].trim().toIntOrNull() ?: continue
                    val stok = kolom[4].trim().toIntOrNull() ?: continue
                    val jenisSubclass = kolom[5].trim()
                    val infoKhusus = kolom[6].trim()

                    // Rekonstruksi Polimorfis (Hydration): teks CSV -> instance subclass yang tepat!
                    if (jenisSubclass.equals("BarangKonsumsi", ignoreCase = true) ||
                        jenisSubclass.equals("KONSUMSI", ignoreCase = true)
                    ) {
                        hasil.add(BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus))
                    } else if (jenisSubclass.equals("BarangRumahTangga", ignoreCase = true) ||
                        jenisSubclass.equals("RUMAH_TANGGA", ignoreCase = true)
                    ) {
                        hasil.add(BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus))
                    }
                }
            }
        } catch (_: IOException) {
            println("[PERINGATAN] Gagal membaca berkas '$pathCsv', menggunakan data seed sementara.")
            return buatDataSeedAwal()
        }
        if (hasil.isEmpty()) {
            val seed = buatDataSeedAwal()
            simpanSemua(seed)
            println("[PERINGATAN] Isi '$pathCsv' tidak memuat data barang valid; menulis ulang data seed (${seed.size} produk).")
            return seed
        }
        return hasil
    }

    override fun simpanSemua(daftarBarang: List<Barang>) {
        fun bersihCsv(s: String): String = s.replace(";", ",").replace("\r", " ").replace("\n", " ")
        try {
            // OutputStreamWriter UTF-8 di JVM tidak menulis BOM sehingga kompatibel lintas OS.
            PrintWriter(OutputStreamWriter(FileOutputStream(pathCsv), StandardCharsets.UTF_8)).use { penulis ->
                penulis.print("$HEADER_CSV\n")
                for (b in daftarBarang) {
                    val infoKhususCsv = when (b) {
                        is BarangKonsumsi -> b.getTanggalKadaluarsa()
                        is BarangRumahTangga -> b.getKondisiKemasan()
                        else -> ""
                    }
                    penulis.print(
                        "${bersihCsv(b.getKode())}$PEMISAH_CSV" +
                            "${bersihCsv(b.getNama())}$PEMISAH_CSV" +
                            "${bersihCsv(b.getKategori())}$PEMISAH_CSV" +
                            "${b.getHarga()}$PEMISAH_CSV" +
                            "${b.getStok()}$PEMISAH_CSV" +
                            "${bersihCsv(b.getJenisSubclass())}$PEMISAH_CSV" +
                            "${bersihCsv(infoKhususCsv)}\n"
                    )
                }
            }
        } catch (_: IOException) {
            println("[PERINGATAN] Gagal menyimpan katalog ke '$pathCsv'.")
        }
    }
}

/**
 * Implementasi PelangganRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: id;nama;tipe;no_member;poin
 */
class CsvPelangganRepository(pathCsvAwal: String = "pelanggan_3e10.csv") : PelangganRepository {
    companion object {
        private const val PEMISAH_CSV = ";"
        private const val HEADER_CSV = "id;nama;tipe;no_member;poin"
    }

    private val pathCsv: String =
        if (pathCsvAwal.trim().isNotEmpty()) pathCsvAwal.trim() else "pelanggan_3e10.csv"

    fun getPathCsv(): String = pathCsv

    private fun buatDataSeedAwal(): List<Pelanggan> {
        val seed = ArrayList<Pelanggan>()
        seed.add(PelangganReguler("PLG-01", "Ibu Sari"))
        seed.add(PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200))
        seed.add(PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0))
        return seed
    }

    override fun muatSemua(): List<Pelanggan> {
        val berkas = File(pathCsv)
        if (!berkas.exists() || berkas.length() == 0L) {
            val seed = buatDataSeedAwal()
            simpanSemua(seed)
            println("[REPOSITORY] Seed awal pelanggan ditulis ke $pathCsv (${seed.size} pelanggan).")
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
                    if (bersih.isEmpty() || bersih.lowercase(Locale.ROOT).startsWith("id;")) {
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
                    val poin = kolom[4].trim().toIntOrNull() ?: 0

                    // Rekonstruksi Polimorfis PelangganReguler vs PelangganMember
                    if (tipe.equals("Member", ignoreCase = true)) {
                        hasil.add(PelangganMember(id, nama, noMember, poin))
                    } else {
                        hasil.add(PelangganReguler(id, nama))
                    }
                }
            }
        } catch (_: IOException) {
            println("[PERINGATAN] Gagal membaca berkas '$pathCsv', menggunakan data seed sementara.")
            return buatDataSeedAwal()
        }
        if (hasil.isEmpty()) {
            val seed = buatDataSeedAwal()
            simpanSemua(seed)
            println("[PERINGATAN] Isi '$pathCsv' tidak memuat data pelanggan valid; menulis ulang data seed (${seed.size} pelanggan).")
            return seed
        }
        return hasil
    }

    override fun simpanSemua(daftarPelanggan: List<Pelanggan>) {
        fun bersihCsv(s: String): String = s.replace(";", ",").replace("\r", " ").replace("\n", " ")
        try {
            PrintWriter(OutputStreamWriter(FileOutputStream(pathCsv), StandardCharsets.UTF_8)).use { penulis ->
                penulis.print("$HEADER_CSV\n")
                for (p in daftarPelanggan) {
                    if (p is PelangganMember) {
                        penulis.print(
                            "${bersihCsv(p.getIdPelanggan())}$PEMISAH_CSV" +
                                "${bersihCsv(p.getNamaPelanggan())}$PEMISAH_CSV" +
                                "Member$PEMISAH_CSV" +
                                "${bersihCsv(p.getNoMember())}$PEMISAH_CSV" +
                                "${p.getPoin()}\n"
                        )
                    } else {
                        penulis.print(
                            "${bersihCsv(p.getIdPelanggan())}$PEMISAH_CSV" +
                                "${bersihCsv(p.getNamaPelanggan())}$PEMISAH_CSV" +
                                "Reguler$PEMISAH_CSV" +
                                "-$PEMISAH_CSV" +
                                "0\n"
                        )
                    }
                }
            }
        } catch (_: IOException) {
            println("[PERINGATAN] Gagal menyimpan pelanggan ke '$pathCsv'.")
        }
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

class Transaksi(
    private val noTransaksi: String,
    private val pelanggan: Pelanggan
) : Diskonable, Cetakable {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3e10"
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
                berkas.print("Kasir / Engine        : PBO $VERSI_PROGRAM (Repository Pattern Polimorfis)\n")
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

/**
 * Dependency Injection via Constructor:
 * Kasir tidak membuat sendiri `CsvBarangRepository(...)` di dalam kelas,
 * melainkan disuntikkan lewat parameter bertipe interface agar fleksibel.
 */
class Kasir(
    private val prefixTransaksi: String,
    private val barangRepo: BarangRepository = CsvBarangRepository(),
    private val pelangganRepo: PelangganRepository = CsvPelangganRepository()
) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3e10"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"

        private const val INPUT_VALID = 1
        private const val INPUT_INVALID = 0
        private const val INPUT_EOF = -1
    }

    private var etalase = ArrayList<Barang>()
    private var daftarPelanggan = ArrayList<Pelanggan>()
    private val daftarPromo = ArrayList<StrategiPromo>()
    private val riwayatTransaksi = ArrayList<Transaksi>()
    private var totalPelangganTerlayani = 0
    private var totalOmsetShift = 0
    private val scanner = Scanner(System.`in`)

    init {
        inisialisasi()
    }

    // Muat data polimorfis dari Repository saat aplikasi dibuka (Load phase).
    private fun inisialisasi() {
        etalase = ArrayList(barangRepo.muatSemua())
        daftarPelanggan = ArrayList(pelangganRepo.muatSemua())
        inisialisasiPromo()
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
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3e10)")
        println("     PBO ENGINE: REPOSITORY PATTERN POLIMORFIS (CSV PERSISTENCE LAYER)")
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
        println("         Program Kasir 3e10 Selesai Dieksekusi dengan Bersih & Tertib.")
        println("Pengembang : $NAMA_PENGEMBANG")
        println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        cetakGarisPemisah('=', 82)
    }

    fun tampilkanDetailKatalog() {
        println("\nINSPEKSI DETAIL KATALOG DARI REPOSITORY VIA CETAKABLE & DISKONABLE:")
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
        println("\nDAFTAR PELANGGAN TERDAFTAR (TERMUAT DARI REPOSITORY):")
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
        print("Masukkan Kode SKU Barang (misal BRG09): ")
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
        // Save phase: sinkronkan mutasi stok & saldo poin ke CSV segera setelah transaksi lunas.
        barangRepo.simpanSemua(etalase)
        pelangganRepo.simpanSemua(daftarPelanggan)
        riwayatTransaksi.add(trx)
        cetakDokumenCetakable(trx)
        println("[PERSISTENCE] Katalog & saldo pelanggan berhasil disinkronkan ke disk (CSV).")
        trx.eksporNotaBerkas("struk_${trx.getNoTransaksi()}.txt")

        return trx.hitungTotalAkhir()
    }

    fun tampilkanRekapitulasiShift() {
        println()
        cetakGarisPemisah('=', 82)
        println("   LAPORAN REKAPITULASI SHIFT KASIR & STATUS PERSISTENSI REPOSITORY")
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

        println("\nSTATUS SISA STOK PADA OBJEK ETALASE (TERSIMPAN DI CSV):")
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
    val barangRepo: BarangRepository = CsvBarangRepository("katalog_3e10.csv")
    val pelangganRepo: PelangganRepository = CsvPelangganRepository("pelanggan_3e10.csv")
    val kasir = Kasir("TRX261201-", barangRepo, pelangganRepo)
    kasir.jalankanShift()
}

// endregion

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa Memisahkan Repository dari Entity & Controller (Separation of Concerns):
 *    - Class `Barang` dan `Pelanggan` berfokus penuh pada aturan bisnis domain
 *      (diskon kadaluarsa, kondisi kemasan, akumulasi & redeem poin).
 *    - Class `Kasir` berfokus mengatur alur transaksi konsumen.
 *    - Detail baca/tulis berkas CSV diisolasi di `CsvBarangRepository` dan
 *      `CsvPelangganRepository` agar pergantian media penyimpanan tidak
 *      merusak kode bisnis utama.
 *
 * 2. Dependency Injection (DI) & Loose Coupling pada `Kasir`:
 *    - `Kasir` menerima parameter bertipe interface `BarangRepository` dan
 *      `PelangganRepository` melalui konstruktornya (lengkap dengan default
 *      argument Kotlin bila ingin langsung memakai implementasi CSV bawaan).
 *    - Dengan cara ini, `Kasir` mudah diuji dengan repositori tiruan atau
 *      diganti dari CSV ke SQLite tanpa mengubah satu baris pun alur kasir.
 *
 * 3. Rekonstruksi Polimorfis (Polymorphic Hydration) & UTF-8 Tanpa BOM:
 *    - Karena `Barang` dan `Pelanggan` bertipe `abstract`, `muatSemua()` wajib
 *      membaca kolom penanda subclass (`BarangKonsumsi` vs `BarangRumahTangga`,
 *      `Member` vs `Reguler`) untuk membangun instance konkret yang tepat.
 *    - Berkas CSV ditulis UTF-8 tanpa BOM agar kolom pertama (`kode`/`id`)
 *      tidak tercemar karakter tersembunyi `0xEF 0xBB 0xBF` saat diparsing.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `FileInputStream` / `PrintWriter` CSV langsung di dalam `Barang`
 *      atau `Pelanggan` (melanggar Single Responsibility Principle).
 *    - Lupa memanggil `simpanSemua(...)` setelah `prosesPelunasan()` sehingga
 *      mutasi stok & saldo poin hilang saat program ditutup.
 * ============================================================================
 */
// endregion
