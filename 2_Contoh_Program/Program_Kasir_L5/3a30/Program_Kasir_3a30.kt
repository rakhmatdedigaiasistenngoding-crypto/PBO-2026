/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (KOTLIN)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.kt
 * Versi Program : Versi 3a30 (Manajemen Layanan POS Penuh: Class Kasir / Pure OOP Orchestration)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, kita sudah memodelkan objek domain 'Barang', 'ItemBelanja',
 * dan 'Transaksi', namun kendali sesi kasir (katalog etalase, loop transaksi,
 * pembacaan input, format Rupiah, header/footer, serta rekapitulasi shift) masih
 * berupa top-level function prosedural di luar class. Pada Versi 3a30 ini,
 * seluruh alur program berevolusi menjadi Pure OOP Orchestration:
 *
 * 1. Penambahan Controller Object ('Class Kasir'):
 *    Sistem kini terdiri dari 4 class kolaboratif penuh tanpa fungsi bebas luar:
 *    - Class 'Barang'      : Entitas master produk toko, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Relasi asosiasi ke objek Barang & kalkulasi subtotal.
 *    - Class 'Transaksi'   : Relasi agregasi ItemBelanja, pelunasan, struk & ekspor.
 *    - Class 'Kasir'       : Controller sesi POS (kelola etalase, shift, & I/O).
 * 2. Pemisahan Public API (+) dan Private Helper Methods (-):
 *    Tidak semua method di 'Kasir' harus 'public'. Helper internal seperti
 *    'inisialisasiKatalog()', 'buatNomorTransaksi()', 'bacaBilanganBulat()',
 *    'konfirmasiLanjutSesi()', dan 'formatRupiah()' dikunci sebagai 'private'.
 * 3. Shift State Encapsulation:
 *    Status operasional shift ('prefixTransaksi', 'etalase',
 *    'totalPelangganTerlayani', 'totalOmsetShift', 'scanner') dibungkus rapat
 *    sebagai properti privat milik objek 'Kasir' agar aman dan mudah diisolasi.
 * 4. Komparasi C++ (Aturan 13):
 *    - Berbeda dengan C++ yang memakai 'std::shared_ptr<Barang>' dan 'std::vector',
 *      Kotlin mengandalkan referensi objek non-nullable di Heap JVM + 'MutableList'.
 *    - Di C++, kita sering memakai 'std::cin >>' dan 'std::cout <<'; di Kotlin
 *      kita membungkus 'Scanner(System.`in`)' dan 'println()' ke dalam 'Kasir'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG11 : Biskuit Kelapa Kaleng 450 g            (Makanan Ringan)     - Rp 25.000 | Stok: 20
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg           (Sembako)            - Rp 12.000 | Stok: 35
 *    - BRG13 : Kecap Manis Botol 600 ml               (Bumbu Dapur)        - Rp 21.000 | Stok: 30
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
 * 6. Ultra-Clean Main Architecture (<= 15 Baris Kode):
 *    Fungsi 'main()' cukup menginstansiasi 'Kasir("TRX261130-")' dan memanggil
 *    'jalankanShift()' tanpa satu pun fungsi prosedural luar.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada JetBrains Kotlin Coding Conventions resmi:
 * - Nama File & Class : PascalCase       -> Program_Kasir_3a30.kt, Barang, Kasir
 *   (Alasan: membedakan blueprint tipe/class dari instansi objek dan variabel lokal)
 * - Method & Properti : camelCase        -> jalankanShift, prosesSatuPelanggan
 *   (Alasan: menandai perilaku dan state objek sesuai konvensi ekosistem JVM)
 * - Konstanta         : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: penanda visual kuat bahwa nilai bersifat compile-time constant 'const val')
 * ============================================================================
 */

import java.io.File        // Representasi berkas & helper penulisan UTF-8 (padanan std::ofstream C++)
import java.io.IOException // Menangkap error sistem berkas saat gagal menulis nota ke disk
import java.util.Locale    // Menjaga pemformatan String.format konsisten lintas OS (Locale.ROOT)
import java.util.Scanner   // Pembaca token masukan dari aliran terminal (padanan std::cin C++)
import kotlin.math.max     // Fungsi nilai maksimum bawaan Kotlin (padanan std::max C++)

// ============================================================================
// KONFIGURASI IDENTITAS TAMPILAN (Konstanta Read-Only, Bukan State Transaksi)
// ============================================================================
const val NAMA_PENGEMBANG: String = "Rakhmat Dedi G"
const val VERSI_PROGRAM: String   = "Versi 3a30"
const val namaMahasiswa: String   = "Budi Santoso"
const val npmMahasiswa: String    = "22081010099"
const val kelasMahasiswa: String  = "IF-26-PBO"

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Komparasi C++: Primary constructor di header class Kotlin menyatukan deklarasi
// properti privat sekaligus inisialisasi nilai awal secara jauh lebih ringkas
// daripada member initializer list ': kode(kode)' pada C++.

class Barang(
    private val kode: String,
    private val nama: String,
    private val kategori: String,
    hargaAwal: Int,
    stokAwal: Int
) {
    private val harga: Int = max(0, hargaAwal)
    private var stok: Int = max(0, stokAwal)

    // Helper privat agar format nominal tetap mandiri tanpa fungsi global di luar class
    private fun formatRupiah(nominal: Long): String {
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

    // Accessor Methods (Getters)
    fun getKode(): String = kode
    fun getNama(): String = nama
    fun getKategori(): String = kategori
    fun getHarga(): Int = harga
    fun getStok(): Int = stok

    // Mutator Method (Setter) dengan penjaga agar stok tidak bernilai negatif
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

    // Mencetak satu baris info produk pada tabel etalase (lebar nama produk 40 karakter)
    fun tampilkanBaris(noUrut: Int) {
        println(String.format(
            Locale.ROOT,
            "| %2d | %-6s | %-40s | %-18s | Rp %9s | %4d |",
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
// Komparasi C++: Di C++, ItemBelanja memegang std::shared_ptr<Barang>; di Kotlin,
// referensi 'barang: Barang' otomatis menunjuk objek asli di Heap JVM dan
// dijamin non-nullable oleh sistem tipe Kotlin.

class ItemBelanja(
    private val barang: Barang,
    kuantitasAwal: Int
) {
    private var kuantitas: Int = max(0, kuantitasAwal)

    private fun formatRupiah(nominal: Long): String {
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

    fun getBarang(): Barang = barang
    fun getKuantitas(): Int = kuantitas

    fun setKuantitas(kuantitasBaru: Int) {
        if (kuantitasBaru > 0) {
            kuantitas = kuantitasBaru
        }
    }

    // Message Passing / Delegation: ItemBelanja meminta harga dari objek Barang
    fun hitungSubtotal(): Int {
        return barang.getHarga() * kuantitas
    }

    // Mencetak 1 baris ringkasan item keranjang belanja (lebar nama 40 karakter)
    fun tampilkanBarisItem(noUrut: Int) {
        println(String.format(
            Locale.ROOT,
            "%d. %-40s x %3d @ Rp %7s = Rp %9s",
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
// Class Transaksi mengelola kumpulan ItemBelanja (padanan std::vector di C++),
// menghitung total tagihan, memvalidasi pembayaran tunai, memotong stok, & cetak nota.

class Transaksi(private val noTransaksi: String) {
    private val daftarItem: MutableList<ItemBelanja> = mutableListOf()
    private var uangBayar: Int = 0

    private fun formatRupiah(nominal: Long): String {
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

    private fun cetakGarisPemisah(karakter: Char, panjang: Int) {
        println(karakter.toString().repeat(panjang))
    }

    // Helper privat agar format ringkasan pembayaran di layar & berkas tetap DRY
    private fun buatRingkasanPembayaran(): List<String> {
        return listOf(
            "Total Tagihan         : Rp ${formatRupiah(hitungTotalTagihan().toLong())}",
            "Uang Dibayar          : Rp ${formatRupiah(uangBayar.toLong())}",
            "Uang Kembalian        : Rp ${formatRupiah(hitungKembalian().toLong())}"
        )
    }

    fun getNoTransaksi(): String = noTransaksi

    // Mengembalikan List read-only (.toList()) agar isi keranjang tidak dimutasi dari luar
    fun getDaftarItem(): List<ItemBelanja> = daftarItem.toList()

    fun getUangBayar(): Int = uangBayar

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
            // Operator '===' mengecek kesamaan alamat referensi objek di Heap JVM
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
        cetakGarisPemisah('-', 78)
        for (i in daftarItem.indices) {
            daftarItem[i].tampilkanBarisItem(i + 1)
        }
        cetakGarisPemisah('-', 78)
        println("TOTAL TAGIHAN BELANJA : Rp ${formatRupiah(hitungTotalTagihan().toLong())}")
    }

    fun cetakStruk() {
        println()
        cetakGarisPemisah('=', 78)
        println("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        cetakGarisPemisah('=', 78)
        println("No. Transaksi         : $noTransaksi")
        println("Waktu Transaksi       : 30/11/2026 14:00 WIB")
        cetakGarisPemisah('-', 78)
        for (i in daftarItem.indices) {
            daftarItem[i].tampilkanBarisItem(i + 1)
        }
        cetakGarisPemisah('-', 78)
        for (baris in buatRingkasanPembayaran()) {
            println(baris)
        }
        cetakGarisPemisah('=', 78)
    }

    fun eksporNotaBerkas(namaBerkas: String) {
        // Merakit isi berkas dengan EOL '\n' eksplisit agar identik byte-per-byte lintas OS (padanan std::ofstream C++)
        val konten = StringBuilder()
        konten.append("==============================================================================\n")
        konten.append("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
        konten.append("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
        konten.append("==============================================================================\n")
        konten.append("No. Transaksi         : $noTransaksi\n")
        konten.append("Waktu Transaksi       : 30/11/2026 14:00 WIB\n")
        konten.append("Kasir / Engine        : PBO $VERSI_PROGRAM (Barang, ItemBelanja, Transaksi, Kasir)\n")
        konten.append("Identitas             : $NAMA_PENGEMBANG | $namaMahasiswa ($npmMahasiswa / $kelasMahasiswa)\n")
        konten.append("------------------------------------------------------------------------------\n")
        konten.append(String.format(Locale.ROOT, "%-40s| %3s | %-12s | %-13s\n",
            "Nama Barang", "Qty", "Harga", "Subtotal"))
        konten.append("------------------------------------------------------------------------------\n")
        for (item in daftarItem) {
            val b = item.getBarang()
            konten.append(String.format(
                Locale.ROOT,
                "%-40s| %3d | Rp %9s | Rp %10s\n",
                b.getNama(),
                item.getKuantitas(),
                formatRupiah(b.getHarga().toLong()),
                formatRupiah(item.hitungSubtotal().toLong())
            ))
        }
        konten.append("------------------------------------------------------------------------------\n")
        for (baris in buatRingkasanPembayaran()) {
            konten.append(baris).append('\n')
        }
        konten.append("==============================================================================\n")
        konten.append("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
        konten.append("                      Terima Kasih Atas Kunjungan Anda!\n")

        try {
            File(namaBerkas).writeText(konten.toString(), Charsets.UTF_8)
        } catch (e: IOException) {
            println("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.")
            return
        }

        println("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'")
    }
}

// ============================================================================
// CLASS 4: KASIR (CONTROLLER SESI POS & PURE OOP ORCHESTRATION)
// ============================================================================
// Fitur Baru (Aturan 21): Class Kasir bertindak sebagai Controller (pola MVC)
// yang membungkus state operasional shift (etalase, totalPelangganTerlayani,
// totalOmsetShift, scanner) dan memisahkan method public (+) vs private (-).

class Kasir(private val prefixTransaksi: String) {
    private val etalase: MutableList<Barang> = mutableListOf()
    private var totalPelangganTerlayani: Int = 0
    private var totalOmsetShift: Int = 0
    private val scanner: Scanner = Scanner(System.`in`)
    private var inputEof: Boolean = false

    init {
        inisialisasiKatalog()
    }

    // Accessor Methods (Getters)
    fun getPrefixTransaksi(): String = prefixTransaksi
    fun getEtalase(): List<Barang> = etalase.toList()
    fun getTotalPelangganTerlayani(): Int = totalPelangganTerlayani
    fun getTotalOmsetShift(): Int = totalOmsetShift

    // Private Helper Methods (-) — terenkapsulasi di dalam Class Kasir
    private fun inisialisasiKatalog() {
        etalase.clear()
        etalase.add(Barang("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20))
        etalase.add(Barang("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35))
        etalase.add(Barang("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30))
        etalase.add(Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25))
    }

    private fun buatNomorTransaksi(urutan: Int): String {
        return prefixTransaksi + urutan.toString().padStart(3, '0')
    }

    // Pembaca bilangan bulat aman: meniru perilaku std::cin >> + reset stream di C++
    private fun bacaBilanganBulat(): Int? {
        if (!scanner.hasNext()) {
            inputEof = true
            return null
        }
        inputEof = false
        if (scanner.hasNextInt()) {
            return scanner.nextInt()
        }
        scanner.next()
        if (scanner.hasNextLine()) {
            scanner.nextLine()
        }
        return null
    }

    private fun konfirmasiLanjutSesi(): Boolean {
        print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
        val pilihan = bacaBilanganBulat()
        return pilihan == 1
    }

    private fun formatRupiah(nominal: Long): String {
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

    private fun cetakGarisPemisah(karakter: Char, panjang: Int) {
        println(karakter.toString().repeat(panjang))
    }

    // Public Service Methods (+)
    fun tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 80)
        println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)")
        println("       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)")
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
        println("         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.")
        println("Pengembang : $NAMA_PENGEMBANG")
        println("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
        println("Versi Program : $VERSI_PROGRAM")
        cetakGarisPemisah('=', 80)
    }

    fun tampilkanTabelEtalase() {
        println("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):")
        cetakGarisPemisah('-', 101)
        println("| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |")
        cetakGarisPemisah('-', 101)
        for (i in etalase.indices) {
            etalase[i].tampilkanBaris(i + 1)
        }
        cetakGarisPemisah('-', 101)
    }

    fun prosesSatuPelanggan(noUrutTransaksi: Int): Int {
        println("\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi <<<")
        val trx = Transaksi(buatNomorTransaksi(noUrutTransaksi))

        // Loop entri produk ke keranjang belanja milik objek Transaksi
        while (true) {
            tampilkanTabelEtalase()
            print("Pilih Nomor Barang (1-${etalase.size}) atau 0 untuk Selesai: ")

            val pilihan = bacaBilanganBulat()
            if (pilihan == null) {
                if (inputEof) {
                    return 0
                }
                println("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.")
                continue
            }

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

            val qty = bacaBilanganBulat()
            if (qty == null) {
                if (inputEof) {
                    return 0
                }
                println("[GALAT] Kuantitas harus bilangan bulat positif!")
                continue
            }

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
            val bayar = bacaBilanganBulat()
            if (bayar == null) {
                if (inputEof) {
                    return 0
                }
                println("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.")
                continue
            }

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

    fun tampilkanRekapitulasiShift() {
        println()
        cetakGarisPemisah('=', 80)
        println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
        cetakGarisPemisah('=', 80)
        println("Total Pelanggan Terlayani : $totalPelangganTerlayani Orang")
        println("Total Omset Penjualan     : Rp ${formatRupiah(totalOmsetShift.toLong())}")
        println("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
        cetakGarisPemisah('-', 91)
        println("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |")
        cetakGarisPemisah('-', 91)
        for (i in etalase.indices) {
            val b = etalase[i]
            println(String.format(
                Locale.ROOT,
                "| %2d | %-6s | %-40s | %-18s | %9d |",
                (i + 1), b.getKode(), b.getNama(), b.getKategori(), b.getStok()
            ))
        }
        cetakGarisPemisah('-', 91)
    }

    fun jalankanShift() {
        tampilkanHeaderProgram()
        do {
            totalPelangganTerlayani++
            totalOmsetShift += prosesSatuPelanggan(totalPelangganTerlayani)
        } while (konfirmasiLanjutSesi())
        tampilkanRekapitulasiShift()
        tampilkanFooterProgram()
    }
}

// ============================================================================
// FUNGSI UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
// ============================================================================
fun main() {
    val mesinKasir = Kasir("TRX261130-")
    mesinKasir.jalankanShift()
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> Kasir("TRX261130-") [init memanggil inisialisasiKatalog()]
 *           -> jalankanShift()
 *              -> tampilkanHeaderProgram()
 *              -> Loop Sesi Kasir (do-while):
 *                 a. totalPelangganTerlayani++
 *                 b. prosesSatuPelanggan(noUrut) -> buat Transaksi("TRX261130-00N")
 *                 c. Loop Keranjang: tampilkanTabelEtalase() -> validasi input & stok
 *                    -> trx.tambahItem(Barang, qty)
 *                 d. trx.cetakRingkasanKeranjang() & validasi pembayaran tunai
 *                 e. trx.prosesPelunasan() [memotong stok objek Barang asli di Heap]
 *                 f. trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *                 g. konfirmasiLanjutSesi()
 *              -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *              -> tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pure OOP & Kotlin vs C++):
 *    - Enkapsulasi Controller ('Class Kasir') vs Top-Level Functions:
 *      * Pada Versi 3a20, fungsi seperti 'inisialisasiKatalog()' dan
 *        'layaniTransaksiPelanggan()' berada di luar class seperti gaya prosedural.
 *      * Pada Versi 3a30, seluruh orkestrasi dimasukkan ke 'Class Kasir' sehingga
 *        state shift terisolasi di properti objek dan 'main()' menyusut menjadi
 *        4 baris saja. Jika kelak dibuka 2 mesin kasir paralel, cukup buat 2 objek
 *        'Kasir' yang terpisah tanpa bentrok variabel global.
 *    - Visibilitas Method (Public API '+' vs Private Helper '-'):
 *      * Method 'private' seperti 'bacaBilanganBulat()' dan 'buatNomorTransaksi()'
 *        menjaga kontrak publik 'Class Kasir' tetap bersih serta mencegah kode
 *        luar memanggil detail internal implementasi secara langsung.
 *    - Penulisan Berkas Deterministik dengan EOL '\n' (File.writeText):
 *      * Di Windows, 'PrintWriter.println()' memakai CRLF ('\r\n'), sedangkan Linux/
 *        macOS memakai LF ('\n'). Memakai 'StringBuilder' dengan '\n' eksplisit
 *        lalu 'File.writeText(..., Charsets.UTF_8)' menjamin berkas nota identik
 *        byte-per-byte (hash SHA-256 sama persis) di seluruh sistem operasi dan bahasa.
 *    - Inisialisasi via Blok 'init { ... }' Kotlin:
 *      * Di Kotlin, primary constructor tidak memiliki badan kode; logika tambahan
 *        saat konstruksi (seperti memanggil 'inisialisasiKatalog()') diletakkan di
 *        blok 'init', setara badan konstruktor di C++ atau Java.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Masih meninggalkan fungsi bebas di luar class (seperti 'formatRupiah()' atau
 *      'tampilkanHeaderProgram()' di level berkas): melanggar Pure OOP 3a30.
 *    - Mengubah method helper privat ('inisialisasiKatalog', 'bacaBilanganBulat',
 *      'konfirmasiLanjutSesi', 'formatRupiah') menjadi 'public': merusak prinsip
 *      enkapsulasi antarmuka class.
 *    - Mengembalikan 'etalase' langsung tanpa '.toList()': memberi celah kode luar
 *      memanipulasi isi 'MutableList' katalog secara tidak sengaja.
 *    - Memakai 'PrintWriter.println()' saat butuh parity LF ('\n') lintas OS:
 *      menghasilkan '\r\n' di Windows sehingga ukuran byte berkas nota berbeda.
 *    - Menulis logika loop kasir di dalam 'main()': melanggar batas <= 15 baris.
 * ============================================================================
 */
