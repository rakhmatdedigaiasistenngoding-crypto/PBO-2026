/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c10 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c10.kt
 * Versi Program : Versi 3c10 (Polimorfisme Statis: Method & Constructor Overloading)
 *
 * Deskripsi & Evolusi dari Versi 3b20 ke Versi 3c10:
 * Pada Versi 3c10 ini, kita masuk ke pilar Polimorfisme Statis (Compile-Time
 * Polymorphism) melalui dua mekanisme Overloading native di Kotlin:
 * 1. Constructor Overloading (Primary + Secondary Constructor `constructor(...): this(...)`):
 *    - `BarangRumahTangga` punya 2 konstruktor: primary (6 parameter) dan
 *      secondary (5 parameter -> otomatis mengisi `kondisiKemasan = "BAIK"`).
 *    - `PelangganMember` punya 2 konstruktor: primary (4 parameter) dan
 *      secondary (3 parameter untuk member baru -> otomatis `poinAwal = 0`).
 * 2. Method Overloading pada `Transaksi.tambahItem(...)`:
 *    - `tambahItem(barang: Barang, kuantitas: Int)` : tambah barang + qty.
 *    - `tambahItem(barang: Barang)`                 : mode cepat 1 unit (qty = 1).
 *    - `tambahItem(kodeBarang: String, kuantitas: Int, etalase: List<Barang>)` : scan SKU.
 * 3. Katalog Master Dosen (4 Produk Acak Baru Non-Sekuensial):
 *    - BRG02 : Minyak Goreng Sawit 2 L               (BarangKonsumsi, 10-09-2027)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g  (BarangRumahTangga, overload 5 arg)
 *    - BRG08 : Susu Kental Manis Putih 370 g         (BarangKonsumsi, 22-11-2026)
 *    - BRG14 : Saus Sambal Ekstra Pedas Botol 335 ml (BarangKonsumsi, 05-06-2027)
 *
 * Komparasi Singkat dengan C++ (Aturan 13):
 * - C++ menulis beberapa konstruktor terpisah dengan nama class yang sama;
 *   Kotlin memisahkan Primary Constructor (di header class) dan Secondary
 *   Constructor (`constructor(...): this(...)`) untuk constructor chaining.
 * - Method overloading di Kotlin identik dengan C++/Java: nama fungsi sama,
 *   daftar parameter berbeda, dan diselesaikan saat compile time.
 *
 * Standar Penamaan Internasional (Kotlin Coding Conventions - JetBrains):
 * - Class : PascalCase (BarangRumahTangga, PelangganMember, Transaksi)
 * - Function/Property : camelCase (tambahItem, cariBarangByKode, poinAwal)
 * - Konstanta compile-time : UPPER_SNAKE_CASE (`const val RUPIAH_PER_POIN`)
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

    open fun getJenisSubclass(): String = "Barang"

    fun tampilkanBaris(noUrut: Int) {
        println(
            String.format(
                Locale.ROOT,
                "| %2d | %-6s | %-44s | %-18s | %-17s | Rp %9s | %4d |",
                noUrut,
                kode,
                nama,
                kategori,
                getJenisSubclass(),
                formatRupiah(harga.toLong()),
                stok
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

    // Konstruktor #2 (SECONDARY CONSTRUCTOR OVERLOADING — 5 parameter, default kondisiKemasan = "BAIK")
    // Wajib mendelegasikan ke primary constructor via `: this(...)` (setara constructor chaining di C++/Java).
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

    override fun getJenisSubclass(): String = "BarangRumahTangga"

    override fun tampilkanDetail() {
        println("[Rumah Tangga] $kode - $nama")
        println("Kategori        : $kategori | Harga: Rp ${formatRupiah(harga.toLong())} | Stok: $stok")
        println("Kondisi Kemasan : $kondisiKemasan")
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

    // Konstruktor #2 (SECONDARY CONSTRUCTOR OVERLOADING — 3 parameter untuk member baru, default poin = 0)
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
// ITEMBELANJA & TRANSAKSI (METHOD OVERLOADING TAMBAHITEM)
// ============================================================================

class ItemBelanja(private val barang: Barang, kuantitasAwal: Int) {
    private val kuantitas: Int = max(1, kuantitasAwal)

    fun getBarang(): Barang = barang
    fun getKuantitas(): Int = kuantitas
    fun hitungSubtotal(): Int = barang.getHarga() * kuantitas

    fun tampilkanBarisItem(noUrut: Int) {
        println(
            String.format(
                Locale.ROOT,
                "%d. %-42s x %3d @ Rp %7s = Rp %9s",
                noUrut,
                barang.getNama(),
                kuantitas,
                Barang.formatRupiah(barang.getHarga().toLong()),
                Barang.formatRupiah(hitungSubtotal().toLong())
            )
        )
    }
}

class Transaksi(private val noTransaksi: String, private val pelanggan: Pelanggan) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3c10"
        private const val namaMahasiswa = "Budi Santoso"
        private const val npmMahasiswa = "22081010099"
        private const val kelasMahasiswa = "IF-26-PBO"

        // Helper pencarian SKU (case-insensitive) — dipakai ulang agar tidak ada duplikasi loop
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

    fun hitungQtyDiKeranjang(barang: Barang): Int {
        var total = 0
        for (item in daftarItem) {
            if (item.getBarang() === barang) {
                total += item.getKuantitas()
            }
        }
        return total
    }

    // METHOD OVERLOAD #1: Tambah item berdasarkan objek Barang & kuantitas eksplisit
    fun tambahItem(barang: Barang, kuantitas: Int): Boolean {
        if (kuantitas <= 0) return false
        val totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(barang)
        if (!barang.isStokCukup(totalQtyBarangIni)) return false
        daftarItem.add(ItemBelanja(barang, kuantitas))
        return true
    }

    // METHOD OVERLOAD #2: Mode cepat 1 unit (otomatis mendelegasikan kuantitas = 1)
    fun tambahItem(barang: Barang): Boolean = tambahItem(barang, 1)

    // METHOD OVERLOAD #3: Scan kode SKU (cari di etalase case-insensitive lalu delegasi ke #1)
    fun tambahItem(kodeBarang: String, kuantitas: Int, etalase: List<Barang>): Boolean {
        val target = cariBarangByKode(kodeBarang, etalase) ?: return false
        return tambahItem(target, kuantitas)
    }

    fun hitungTotalTagihan(): Int = daftarItem.sumOf { it.hitungSubtotal() }

    fun isPembayaranCukup(): Boolean = daftarItem.isNotEmpty() && uangBayar >= hitungTotalTagihan()

    fun hitungKembalian(): Int {
        val total = hitungTotalTagihan()
        return if (uangBayar >= total) uangBayar - total else 0
    }

    fun prosesPelunasan() {
        if (!isPembayaranCukup()) return
        for (item in daftarItem) {
            item.getBarang().kurangiStok(item.getKuantitas())
        }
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
        println("Waktu Transaksi       : 01/12/2026 11:00 WIB")
        println("Pelanggan             : ${pelanggan.getNamaPelanggan()} (${pelanggan.getJenisPelanggan()})")
        println("-".repeat(82))
        daftarItem.forEachIndexed { i, item -> item.tampilkanBarisItem(i + 1) }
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
                berkas.print("Kasir / Engine        : PBO $VERSI_PROGRAM (Polimorfisme Statis: Overloading)\n")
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
                        Barang.formatRupiah(b.getHarga().toLong()),
                        Barang.formatRupiah(item.hitungSubtotal().toLong())
                    )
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
// KASIR CONTROLLER (ETALASE, PELANGGAN & MODE INPUT OVERLOADING)
// ============================================================================

class Kasir(private val prefixTransaksi: String) {
    companion object {
        private const val NAMA_PENGEMBANG = "Rakhmat Dedi G"
        private const val VERSI_PROGRAM = "Versi 3c10"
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

    // 4 barang acak baru non-sekuensial (BRG17 memakai Secondary Constructor Overload 5 argumen!)
    private fun inisialisasiKatalog() {
        etalase.clear()
        etalase.add(
            BarangKonsumsi("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-09-2027")
        )
        etalase.add(
            BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40)
        )
        etalase.add(
            BarangKonsumsi("BRG08", "Susu Kental Manis Putih 370 g", "Minuman", 12500, 45, "22-11-2026")
        )
        etalase.add(
            BarangKonsumsi("BRG14", "Saus Sambal Ekstra Pedas Botol 335 ml", "Bumbu Dapur", 15000, 35, "05-06-2027")
        )
    }

    private fun inisialisasiPelanggan() {
        daftarPelanggan.clear()
        daftarPelanggan.add(PelangganReguler("PLG-01", "Ibu Sari"))
        daftarPelanggan.add(PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200))
        // Secondary Constructor Overload 3 argumen untuk member baru (otomatis poinAwal = 0)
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
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c10)")
        println("        PBO ENGINE: POLIMORFISME STATIS (METHOD & CONSTRUCTOR OVERLOADING)")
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
        println("         Program Kasir 3c10 Selesai Dieksekusi dengan Bersih & Tertib.")
        println("Pengembang : $NAMA_PENGEMBANG")
        println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        cetakGarisPemisah('=', 82)
    }

    fun tampilkanDetailKatalog() {
        println("\nINSPEKSI DETAIL SUBCLASS (TERMASUK HASIL CONSTRUCTOR OVERLOAD):")
        cetakGarisPemisah('-', 82)
        for (b in etalase) {
            b.tampilkanDetail()
            cetakGarisPemisah('-', 82)
        }
    }

    fun tampilkanDaftarPelanggan() {
        println("\nDAFTAR PELANGGAN TERDAFTAR (CONSTRUCTOR OVERLOAD MEMBER BARU):")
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
        println("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):")
        cetakGarisPemisah('-', 118)
        println("| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |")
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

    // Menangani mode [9]: Overload tambahItem(Barang) -> otomatis 1 unit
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
        // Panggil METHOD OVERLOAD #2 (1 parameter)
        if (!trx.tambahItem(target)) {
            println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
            return true
        }
        println("[OK] (Overload 1 Unit) 1 unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.")
        return true
    }

    // Menangani mode [8]: Overload tambahItem(String, Int, List<Barang>)
    private fun tanganiModeScanSku(trx: Transaksi): Boolean {
        print("Masukkan Kode SKU Barang (misal BRG02): ")
        val kodeSku = bacaTokenTeks() ?: return false
        val target = Transaksi.cariBarangByKode(kodeSku, etalase)
        if (target == null) {
            println("[GALAT] Kode barang '$kodeSku' tidak ditemukan di etalase!")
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
        // Panggil METHOD OVERLOAD #3 (berbasis String SKU)
        if (!trx.tambahItem(kodeSku, qty, etalase)) {
            println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
            return true
        }
        println("[OK] (Overload Scan SKU ${target.getKode()}) $qty unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.")
        return true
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
            print("Masukkan Kuantitas Beli untuk [${target.getNama()}]: ")

            val statusQty = bacaBilanganBulat(bufferInput)
            if (statusQty == INPUT_EOF) return 0
            if (statusQty == INPUT_INVALID || bufferInput[0] <= 0) {
                println("[GALAT] Kuantitas harus bilangan bulat positif!")
                continue
            }
            val qty = bufferInput[0]

            // Panggil METHOD OVERLOAD #1 (Barang + kuantitas eksplisit)
            if (!trx.tambahItem(target, qty)) {
                println("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.")
                continue
            }

            println("[OK] $qty unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.")
        }

        trx.cetakRingkasanKeranjang()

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
 * 1. Rangkuman Alur Eksekusi & Overloading di Kotlin:
 *    - Constructor Overload: `BarangRumahTangga` 5 argumen dan `PelangganMember`
 *      3 argumen ditulis sebagai secondary constructor `constructor(...) : this(...)`
 *      yang wajib mendelegasikan inisialisasi ke primary constructor-nya.
 *    - Method Overload: `Transaksi` mendefinisikan 3 overload native `tambahItem`:
 *      `(Barang, Int)`, `(Barang)`, dan `(String, Int, List<Barang>)`.
 *
 * 2. Perbandingan Kotlin vs C++ / Java:
 *    - Kotlin juga menyediakan fitur default argument (misal `kondisi: String = "BAIK"`),
 *      namun pada Versi 3c10 sengaja dipakai secondary constructor & 3 method overload
 *      eksplisit agar selaras dengan materi Polimorfisme Statis Java/C++ di JVM.
 *    - `@JvmField` pada properti `protected` di `Barang` & `Pelanggan` mencegah
 *      Kotlin menghasilkan getter/setter tambahan yang bentrok dengan aturan akses
 *      field `protected` bergaya Java/C++.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa menulis `: this(...)` pada secondary constructor (Kotlin mewajibkan
 *      delegasi ke primary constructor jika class memiliki primary constructor).
 *    - Menyamakan tipe return yang berbeda tanpa mengubah parameter—compiler Kotlin
 *      menolak dua fungsi dengan nama & daftar parameter identik.
 * ============================================================================
 */
