/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi Kotlin
 * Bahasa       : Kotlin (JVM 2.1.0 - Paradigma Prosedural Modular)
 * Target UI    : Jetpack Compose (Aplikasi Modern Android & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
 * Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
 * & Persistensi Data) dengan memisahkan data produk dari logika program:
 * 1. Pemisahan Logika & Data (Separation of Concerns):
 *    Data master barang tidak lagi di-hardcode di dalam fungsi main(). Seluruh
 *    daftar produk dibaca dari berkas eksternal 'katalog_master.csv'.
 * 2. Ingesti & Deserialisasi Berkas CSV via muatKatalogDariCSV():
 *    Program membuka berkas teks CSV dengan java.io.File & bufferedReader,
 *    melewati baris header, memecah token koma (','), membersihkan spasi/CRLF
 *    via trim(), serta mengonversi teks harga & stok menjadi Int di memori RAM.
 * 3. Defensive File Guarding & Graceful Termination:
 *    Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
 *    pesan [GALAT FATAL] secara ramah dan berhenti tertib via exitProcess(1).
 * 4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
 *    Alur transaksi kasir, validasi stok real-time, mutasi stok di RAM, dan
 *    rekapitulasi shift tetap berjalan utuh dengan main() <= 35 baris.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Official Kotlin Coding Conventions (JetBrains) menganjurkan:
 *   * PascalCase       -> nama class/object jika nanti masuk PBO
 *   * camelCase        -> nama fungsi top-level & variabel lokal (muatKatalogDariCSV)
 *   * UPPER_SNAKE_CASE -> konstanta compile-time `const val` (KAPASITAS_MAKSIMAL)
 * - Catatan Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) tetap memakai gaya camelCase meskipun berstatus
 *   `const val` agar mahasiswa mudah mengenali dan menyelaraskannya dengan
 *   template variabel lintas 9 bahasa sesuai ketentuan Aturan 12.
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (BASELINE LEARNING - ATURAN 13):
 * - Fungsi Bebas (Top-Level Functions): Sama seperti C++, Kotlin mengizinkan
 *   penulisan `fun main()` dan fungsi prosedural lain langsung di file tanpa
 *   harus membungkusnya di dalam `class` (berbeda dengan Java/C#).
 * - Output & Input: `println(...)` dan `print(...)` di Kotlin adalah padanan
 *   ringkas dari `cout <<` di C++, sementara `readlnOrNull()` menjadi padanan
 *   pembacaan terminal aman ala `getline(cin, ...)` dan `toIntOrNull()`
 *   menggantikan `stoi()` tanpa perlu blok try-catch panjang.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
 * dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
 * memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
 * atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
 * diskon paritas NPM, format Rupiah, dan audit stok kritis.
 * ============================================================================
 */

import java.io.File                   // [BARU V2b10] Representasi berkas fisik di disk untuk operasi baca/tulis File I/O
import java.io.FileNotFoundException  // [BARU V2b10] Exception spesifik saat berkas CSV target tidak ditemukan
import kotlin.system.exitProcess      // [BARU V2b10] Menghentikan program JVM dengan exit code tertentu (padanan return 1 di C++)

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
// ============================================================================
const val namaPengembang = "Rakhmat Dedi G"
const val namaMahasiswa  = "Budi Santoso"
const val npmMahasiswa   = "22081010099"
const val kelasMahasiswa = "IF-26-PBO"
const val versiProgram   = "Versi 2b10"

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (UNIT PROCEDURES)
// ============================================================================

/**
 * Prosedur cetakGarisPemisah
 * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
 */
fun cetakGarisPemisah(karakter: Char, panjang: Int) {
    println(karakter.toString().repeat(panjang))
}

/**
 * Prosedur tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta identitas
 * pengembang dan template biodata mahasiswa di awal eksekusi terminal.
 */
fun tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80)
    println("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA")
    println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetakGarisPemisah('=', 80)
    println("MODUL PEMBELAJARAN : $versiProgram (Ingesti Master Katalog CSV & Clean Main)")
    println("PENGEMBANG SISTEM  : $namaPengembang")
    println("OPERATOR MAHASISWA : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa")
    cetakGarisPemisah('-', 80)
}

/**
 * Prosedur tampilkanFooterProgram
 * Mencetak informasi penutup resmi dan watermark identitas di akhir program.
 */
fun tampilkanFooterProgram() {
    cetakGarisPemisah('=', 80)
    println("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP")
    println("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!")
    cetakGarisPemisah('=', 80)
    println("Versi Modul : $versiProgram | Pengembang: $namaPengembang")
    println("Mahasiswa   : $namaMahasiswa (NPM: $npmMahasiswa | Kelas: $kelasMahasiswa)")
    println("Status      : Shift Kasir Selesai & Database Buffer Dikosongkan")
    cetakGarisPemisah('=', 80)
}

/**
 * Prosedur tampilkanEtalase
 * Menampilkan daftar produk aktif hasil pembacaan berkas CSV dalam tabel 6 kolom.
 * Catatan: Kolom satuan/ukuran sengaja dihilangkan (The Missing Code Method).
 */
fun tampilkanEtalase(kode: Array<String>, nama: Array<String>, kategori: Array<String>, harga: IntArray, stok: IntArray, jumlahMaster: Int) {
    println()
    cetakGarisPemisah('-', 80)
    println("            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)")
    cetakGarisPemisah('-', 80)
    // padEnd() / padStart() di Kotlin adalah padanan rapi dari left/right + setw() di C++
    println(
        "No".padEnd(4) +
        "Kode".padEnd(9) +
        "Nama Produk".padEnd(34) +
        "Kategori".padEnd(16) +
        "Stok".padStart(6) +
        "Harga (Rp)".padStart(11)
    )
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahMaster) {
        println(
            (i + 1).toString().padEnd(4) +
            kode[i].padEnd(9) +
            nama[i].padEnd(34) +
            kategori[i].padEnd(16) +
            stok[i].toString().padStart(6) +
            harga[i].toString().padStart(11)
        )
    }
    cetakGarisPemisah('-', 80)
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
// ============================================================================

/**
 * Fungsi trimTeks
 * Menghapus spasi, tabulasi, dan karakter carriage return ('\r' dari format
 * Windows CRLF) di awal maupun akhir string hasil pembacaan berkas teks.
 */
fun trimTeks(teks: String): String {
    return teks.trim()
}

/**
 * Fungsi muatKatalogDariCSV
 * Membuka berkas master katalog CSV, melewati baris header, memecah 5 kolom
 * per baris, mengonversi harga & stok ke integer, dan mengisi array paralel.
 * Mengembalikan:
 * - >= 1 : jumlah produk yang berhasil dimuat ke RAM.
 * - 0    : berkas ada tetapi kosong atau tidak memiliki baris data valid.
 * - -1   : berkas gagal dibuka / tidak ditemukan (Defensive File Guarding).
 */
fun muatKatalogDariCSV(namaBerkas: String, kode: Array<String>, nama: Array<String>, kategori: Array<String>, harga: IntArray, stok: IntArray, kapasitasMaksimal: Int): Int {
    val berkasFisik = File(namaBerkas)
    if (!berkasFisik.exists() || !berkasFisik.isFile) {
        return -1 // Gagal menemukan berkas: beri sinyal ke main() untuk graceful exit
    }

    return try {
        // .use {} menutup BufferedReader secara otomatis (padanan berkas.close() di C++)
        berkasFisik.bufferedReader(Charsets.UTF_8).use { pembaca ->
            // Baca dan abaikan baris pertama (Header Row: kode,nama,kategori,harga,stok)
            pembaca.readLine() ?: return 0

            var jumlahTerbaca = 0
            while (jumlahTerbaca < kapasitasMaksimal) {
                val baris = pembaca.readLine() ?: break
                val barisBersih = trimTeks(baris)
                if (barisBersih.isEmpty()) {
                    continue // Lewati baris kosong di tengah/akhir berkas
                }

                // .split(",") memecah string koma (padanan stringstream + getline(',') di C++)
                val token = barisBersih.split(",")
                if (token.size >= 5) {
                    // toIntOrNull() mengonversi teks angka aman tanpa crash (padanan try + stoi di C++)
                    val nilaiHarga = trimTeks(token[3]).toIntOrNull()
                    val nilaiStok  = trimTeks(token[4]).toIntOrNull()
                    if (nilaiHarga != null && nilaiStok != null) {
                        kode[jumlahTerbaca]     = trimTeks(token[0])
                        nama[jumlahTerbaca]     = trimTeks(token[1])
                        kategori[jumlahTerbaca] = trimTeks(token[2])
                        harga[jumlahTerbaca]    = nilaiHarga
                        stok[jumlahTerbaca]     = nilaiStok
                        jumlahTerbaca++
                    }
                }
            }
            jumlahTerbaca
        }
    } catch (_: FileNotFoundException) {
        -1
    } catch (_: Exception) {
        -1
    }
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
// ============================================================================

fun hitungSubtotal(harga: Int, kuantitas: Int): Int {
    return harga * kuantitas
}

fun hitungKembalian(totalTagihan: Int, uangBayar: Int): Int {
    return uangBayar - totalTagihan
}

fun dapatkanWaktuSistem(): String {
    return "16-11-2026 10:30:00"
}

/**
 * Fungsi buatNomorTransaksi
 * Membentuk ID struk berformat TRX-DDMM-XXX (contoh: TRX-1611-001).
 */
fun buatNomorTransaksi(waktuTransaksi: String, noPelanggan: Int): String {
    val nomorUrut = noPelanggan.toString().padStart(3, '0')
    return "TRX-${waktuTransaksi.substring(0, 2)}${waktuTransaksi.substring(3, 5)}-$nomorUrut"
}

fun isPilihanValid(pilihan: Int, jumlahMaster: Int): Boolean {
    return (pilihan >= 1 && pilihan <= jumlahMaster)
}

fun isKuantitasValid(kuantitas: Int): Boolean {
    return (kuantitas > 0)
}

fun isStokCukup(stokTersedia: Int, kuantitasBeli: Int): Boolean {
    return (kuantitasBeli <= stokTersedia)
}

fun isUangKurang(totalTagihan: Int, uangBayar: Int): Boolean {
    return (uangBayar < totalTagihan)
}

fun isKonfirmasiValid(pilihan: Int): Boolean {
    return (pilihan == 0 || pilihan == 1)
}

/**
 * Fungsi bacaBilanganAman
 * Helper input numerik defensif agar huruf/simbol tidak merusak aliran terminal.
 */
fun bacaBilanganAman(labelPrompt: String, nilaiFallback: Int): Int {
    print(labelPrompt)
    val masukan = readlnOrNull()?.trim() ?: return nilaiFallback
    return masukan.toIntOrNull() ?: nilaiFallback
}

fun mintaKonfirmasiLanjutSesi(): Int {
    var lanjut: Int
    do {
        println()
        lanjut = bacaBilanganAman("Layani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", -1)
        if (!isKonfirmasiValid(lanjut)) {
            println("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).")
        }
    } while (!isKonfirmasiValid(lanjut))
    return lanjut
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

fun kurangiStokMaster(stokMaster: IntArray, keranjangIndeks: IntArray, keranjangQty: IntArray, jumlahItemKeranjang: Int) {
    for (i in 0 until jumlahItemKeranjang) {
        val idx = keranjangIndeks[i]
        stokMaster[idx] -= keranjangQty[i]
    }
}

fun cetakLaporanRekapitulasi(totalPelanggan: Int, totalOmset: Int, waktuTutup: String, kode: Array<String>, nama: Array<String>, stok: IntArray, jumlahMaster: Int) {
    println()
    cetakGarisPemisah('=', 80)
    println("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR")
    println("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT")
    cetakGarisPemisah('=', 80)
    println("Waktu Penutupan Kasir".padEnd(35) + ": $waktuTutup WIB")
    println("Operator Kasir Bertugas".padEnd(35) + ": $namaMahasiswa (NPM: $npmMahasiswa)")
    println("Total Pelanggan Dilayani".padEnd(35) + ": $totalPelanggan Orang")
    println("Total Omset Penjualan Bersih".padEnd(35) + ": Rp $totalOmset")
    cetakGarisPemisah('-', 80)
    val rataRata = if (totalPelanggan > 0) (totalOmset / totalPelanggan) else 0
    println("Rata-rata Transaksi / Pelanggan".padEnd(35) + ": Rp $rataRata")
    println("Status Kas Laci Transaksi".padEnd(35) + ": BALANCE / COCOK SESUAI SISTEM")
    cetakGarisPemisah('-', 80)
    println("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:")
    for (i in 0 until jumlahMaster) {
        val statusKritis = if (stok[i] <= 10) " [STATUS: STOK KRITIS!]" else ""
        println("- ${kode[i]}: ${nama[i].padEnd(30)} : Sisa ${stok[i]} unit$statusKritis")
    }
    cetakGarisPemisah('=', 80)
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
// ============================================================================

fun layaniTransaksiPelanggan(noPelanggan: Int, kode: Array<String>, nama: Array<String>, kategori: Array<String>, harga: IntArray, stok: IntArray, jumlahMaster: Int): Int {
    println()
    cetakGarisPemisah('=', 80)
    println("                   PELAYANAN TRANSAKSI KONSUMEN #$noPelanggan")
    cetakGarisPemisah('=', 80)

    val kapasitasKeranjang = 10
    val keranjangIndeks = IntArray(kapasitasKeranjang)
    val keranjangQty = IntArray(kapasitasKeranjang)
    val keranjangSubtotal = IntArray(kapasitasKeranjang)
    var jumlahItemKeranjang = 0
    var tambahBarangLagi = 1

    do {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster)

        var pilihanNomor: Int
        do {
            val promptPilih = "Pilih Nomor Barang (1 - $jumlahMaster): "
            pilihanNomor = bacaBilanganAman(promptPilih, -1)
            if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
                println("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.")
            }
        } while (!isPilihanValid(pilihanNomor, jumlahMaster))

        val idx = pilihanNomor - 1

        var kuantitasBeli: Int
        do {
            kuantitasBeli = bacaBilanganAman("Masukkan Kuantitas Pembelian (unit > 0): ", -1)
            if (!isKuantitasValid(kuantitasBeli)) {
                println("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.")
            } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
                println("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idx]} unit. Silakan ulangi.")
            }
        } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli))

        val subtotal = hitungSubtotal(harga[idx], kuantitasBeli)
        keranjangIndeks[jumlahItemKeranjang]   = idx
        keranjangQty[jumlahItemKeranjang]      = kuantitasBeli
        keranjangSubtotal[jumlahItemKeranjang] = subtotal
        jumlahItemKeranjang++

        println(">> ${nama[idx]} ($kuantitasBeli unit) berhasil ditambahkan ke keranjang.")

        if (jumlahItemKeranjang < kapasitasKeranjang) {
            do {
                println()
                tambahBarangLagi = bacaBilanganAman("Tambah barang lain ke keranjang? (1: Ya / 0: Selesai): ", -1)
                if (!isKonfirmasiValid(tambahBarangLagi)) {
                    println("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).")
                }
            } while (!isKonfirmasiValid(tambahBarangLagi))
        } else {
            println("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).")
            tambahBarangLagi = 0
        }
    } while (tambahBarangLagi == 1)

    var totalTagihanBersih = 0
    for (i in 0 until jumlahItemKeranjang) {
        totalTagihanBersih += keranjangSubtotal[i]
    }

    println()
    cetakGarisPemisah('-', 80)
    println("TOTAL TAGIHAN BELANJA PELANGGAN #$noPelanggan : Rp $totalTagihanBersih")
    cetakGarisPemisah('-', 80)

    var uangBayar: Int
    do {
        uangBayar = bacaBilanganAman("Masukkan Nominal Uang Bayar Tunai (Rp): ", 0)
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            val selisihKurang = totalTagihanBersih - uangBayar
            println("[PERINGATAN] Uang pembayaran kurang sebesar Rp $selisihKurang! Transaksi belum dapat diselesaikan.")
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar))

    val uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar)
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang)

    val waktuTransaksi = dapatkanWaktuSistem()
    val nomorTransaksi = buatNomorTransaksi(waktuTransaksi, noPelanggan)

    println()
    cetakGarisPemisah('=', 80)
    println("                    STRUK BELANJA WARUNG MAKMUR JAYA")
    println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetakGarisPemisah('-', 80)
    println("No. Transaksi".padEnd(20) + ": $nomorTransaksi")
    println("Waktu Transaksi".padEnd(20) + ": $waktuTransaksi WIB")
    println("Kasir Melayani".padEnd(20) + ": $namaMahasiswa (NPM: $npmMahasiswa)")
    cetakGarisPemisah('-', 80)
    println(
        "No".padEnd(4) +
        "Nama Barang".padEnd(35) +
        "Qty".padEnd(8) +
        "Harga (Rp)".padEnd(14) +
        "Subtotal (Rp)".padStart(17)
    )
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahItemKeranjang) {
        val idx = keranjangIndeks[i]
        println(
            (i + 1).toString().padEnd(4) +
            nama[idx].padEnd(35) +
            keranjangQty[i].toString().padEnd(8) +
            harga[idx].toString().padEnd(14) +
            keranjangSubtotal[i].toString().padStart(17)
        )
    }

    cetakGarisPemisah('-', 80)
    println("TOTAL TAGIHAN BERSIH".padEnd(61) + totalTagihanBersih.toString().padStart(17))
    println("UANG BAYAR TUNAI".padEnd(61) + uangBayar.toString().padStart(17))
    println("UANG KEMBALIAN".padEnd(61) + uangKembalian.toString().padStart(17))
    cetakGarisPemisah('=', 80)
    println("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:")
    println("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).")
    println("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.")
    println("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.")
    cetakGarisPemisah('=', 80)

    return totalTagihanBersih
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

fun main() {
    val kapasitasMaksimal = 20
    val kodeBarang = Array(kapasitasMaksimal) { "" }
    val namaBarang = Array(kapasitasMaksimal) { "" }
    val kategoriBarang = Array(kapasitasMaksimal) { "" }
    val hargaBarang = IntArray(kapasitasMaksimal)
    val stokBarang = IntArray(kapasitasMaksimal)
    val namaBerkasCsv = "katalog_master.csv"

    tampilkanHeaderProgram()
    println("[INFO SISTEM] Membuka berkas master: $namaBerkasCsv ...")
    val jumlahMaster = muatKatalogDariCSV(namaBerkasCsv, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, kapasitasMaksimal)
    if (jumlahMaster <= 0) {
        println("[GALAT FATAL] Berkas '$namaBerkasCsv' tidak ditemukan atau kosong!")
        tampilkanFooterProgram()
        exitProcess(1)
    }
    println("[INFO SISTEM] Berhasil memuat $jumlahMaster produk aktif ke dalam memori kerja (RAM).")

    var totalPelangganDilayani = 0
    var totalOmsetHarian = 0
    var lanjutSesiKasir: Int
    do {
        totalPelangganDilayani++
        totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, jumlahMaster)
        lanjutSesiKasir = mintaKonfirmasiLanjutSesi()
    } while (lanjutSesiKasir == 1)

    cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, jumlahMaster)
    tampilkanFooterProgram()
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          |
 *          +--> Alokasi Buffer Array RAM (kode, nama, kategori, harga, stok)
 *          +--> tampilkanHeaderProgram() [Cetak identitas & watermark]
 *          +--> muatKatalogDariCSV("katalog_master.csv", ...)
 *          |         |
 *          |         +--[Berkas Hilang / Kosong (<= 0)]
 *          |         |     +--> Cetak [GALAT FATAL]
 *          |         |     +--> tampilkanFooterProgram()
 *          |         |     +--> exitProcess(1) (Graceful Termination)
 *          |         |
 *          |         +--[Sukses (> 0)]
 *          |               +--> Info jumlah produk termuat ke RAM
 *          |               +--> [DO-WHILE MULTI-SESI KASIR]:
 *          |                         +--> layaniTransaksiPelanggan(...)
 *          |                         |      +--> tampilkanEtalase()
 *          |                         |      +--> Validasi nomor, qty, & stok
 *          |                         |      +--> Validasi pembayaran tunai
 *          |                         |      +--> kurangiStokMaster() in-place
 *          |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
 *          |                         |      +--> RETURN totalTagihanBersih
 *          |                         +--> Akumulasi totalOmsetHarian
 *          |                         +--> mintaKonfirmasiLanjutSesi()
 *          +--> cetakLaporanRekapitulasi(...) [Audit omset & sisa stok akhir]
 *          +--> tampilkanFooterProgram()
 *          +--> [Selesai: Exit Code 0]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & CATATAN TEKNIS KOTLIN (ATURAN 21 & 13):
 *    - java.io.File & bufferedReader(Charsets.UTF_8).use { ... }:
 *      Karena Kotlin berjalan di atas JVM, Kotlin memanfaatkan pustaka `java.io.File`
 *      yang diperkuat extension function `.use { ... }`. Extension `.use` otomatis
 *      menutup stream pembaca berkas ketika blok selesai (setara RAII `ifstream`
 *      di C++ atau `try-with-resources` di Java).
 *    - Null-Safety & toIntOrNull():
 *      Pada C++, `std::stoi()` melempar exception jika token gagal dikonversi. Di
 *      Kotlin, `toIntOrNull()` mengembalikan `null` jika teks tidak valid sehingga
 *      pengecekan cukup memakai `if (nilaiHarga != null)` tanpa blok try-catch berat.
 *    - kotlin.system.exitProcess(1):
 *      Padanan `return 1;` pada `int main()` di C++ agar sistem operasi/skrip QA
 *      menerima status gagal fatal ketika berkas CSV tidak tersedia.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Melewati Baris Header CSV:
 *      Jika `pembaca.readLine()` pertama tidak dibuang sebelum loop `while`, baris
 *      header `"kode,nama,kategori,harga,stok"` akan gagal pada `toIntOrNull()` atau
 *      menggeser indeks etalase produk.
 *    - Mengira `Array<Int>` Sama dengan `IntArray`:
 *      `IntArray` di Kotlin langsung dikompilasi menjadi array primitif `int[]` JVM
 *      sehingga jauh lebih hemat memori dibanding `Array<Int>` (boxed `Integer[]`).
 *    - Mengabaikan Karakter Carriage Return ('\r'):
 *      Berkas CSV buatan Windows memiliki akhiran `\r\n`. Fungsi `.trim()` di Kotlin
 *      membersihkan spasi maupun `\r` agar parsing kolom terakhir (`stok`) akurat.
 */
