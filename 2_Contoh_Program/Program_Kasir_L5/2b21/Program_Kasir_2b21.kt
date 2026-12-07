/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21 (KOTLIN)
 * ============================================================================
 * Deskripsi Program:
 * Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
 * Persistence Architecture) berbasis Paradigma Prosedural Modular + Array
 * Paralel (BELUM menggunakan Class OOP maupun Data Class).
 *
 * Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
 * 1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
 *    Selain meng-append log transaksi ke 'riwayat_transaksi.csv', setiap sesi
 *    transaksi yang lunas kini otomatis mengekspor nota resmi individual ke
 *    berkas teks terformat 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
 * 2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
 *    Menggunakan .padStart(3, '0') di Kotlin sebagai padanan std::ostringstream
 *    + std::setfill('0') + std::setw(3) di C++, menghasilkan kode transaksi
 *    'TRX261117-001' secara bersih tanpa state global.
 * 3. Mode Overwrite & EOL Konsisten ('\n' LF murni tanpa BOM):
 *    Menjamin berkas struk baru selalu bersih (menimpa jika ID sama) serta
 *    identik byte-for-byte dengan implementasi acuan C++.
 * 4. Missing Code Method (Aturan 9):
 *    Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
 *    (BRG08, BRG17, BRG01, BRG20) tanpa atribut tambahan mahasiswa.
 * 5. Arsitektur Clean Main (<= 35 baris non-komentar):
 *    Fungsi main() tetap ringkas sebagai orkestrator alur tingkat tinggi.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name : Program_Kasir_2b21.kt (PascalCase dengan pemisah underscore)
 * - Functions : camelCase (contoh: eksporStrukKeBerkas, buatNamaBerkasStruk)
 * - Constants : UPPER_SNAKE_CASE (contoh: KAPASITAS_MAX, MAX_KERANJANG)
 * - Variables : camelCase (contoh: totalPelanggan, totalOmset, namaBerkas)
 * Standar ini selaras dengan Official Kotlin Coding Conventions (JetBrains).
 *
 * Klarifikasi Struktur Bahasa vs Paradigma (Aturan 13):
 * Berbeda dengan Java yang memaksa kita membungkus fungsi di dalam class,
 * Kotlin mengizinkan top-level function persis seperti C++! Jadi di sini
 * kita langsung menulis fungsi prosedural murni tanpa membuat satu pun class.
 *
 * Kompromi Penamaan Konstanta Identitas Template (Aturan 12 vs Aturan 4.3):
 * Khusus 5 konstanta identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 * npmMahasiswa, kelasMahasiswa, versiProgram), gaya camelCase dipertahankan agar
 * seragam lintas 9 bahasa dan mudah dikenali oleh mahasiswa.
 * ============================================================================
 */

import java.io.BufferedReader          // Pustaka pembaca aliran teks terbuffer (padanan ifstream / std::cin di C++)
import java.io.BufferedWriter          // Pustaka penulis aliran teks terbuffer (padanan ofstream di C++)
import java.io.File                    // Pustaka representasi berkas untuk mengecek keberadaan file log CSV
import java.io.FileInputStream         // Pustaka pembuka aliran byte baca dari disk
import java.io.FileOutputStream        // Pustaka pembuka aliran byte tulis ke disk (mendukung mode append true/false)
import java.io.InputStreamReader       // Konverter byte -> teks untuk input terminal & berkas
import java.io.OutputStreamWriter      // Konverter teks -> byte dengan encoding UTF-8 eksplisit tanpa BOM
import kotlin.system.exitProcess       // Pustaka sistem Kotlin untuk keluar dengan exit code tertentu (padanan return 1 di main C++)

// ============================================================================
// IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
// ============================================================================
const val namaPengembang = "Rakhmat Dedi G"
const val namaMahasiswa  = "Budi Santoso"
const val npmMahasiswa   = "22081010099"
const val kelasMahasiswa = "IF-26-PBO"
const val versiProgram   = "Versi 2b21"

// Pembaca stdin global terbuffer (padanan std::cin di C++)
val pembacaStdin = BufferedReader(InputStreamReader(System.`in`))
var bufferTokenInput: List<String> = emptyList()
var indeksTokenInput: Int = 0

// ============================================================================
// BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
// ============================================================================

fun cetakGarisPemisah(karakter: Char, panjang: Int) {
    // print() di Kotlin adalah padanan cout << di C++
    print(karakter.toString().repeat(panjang) + "\n")
}

fun tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80)
    print("     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ($versiProgram)      \n")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n")
    cetakGarisPemisah('-', 80)
    print("   Pengembang : $namaPengembang\n")
    print("   Mahasiswa  : $namaMahasiswa\n")
    print("   NPM        : $npmMahasiswa\n")
    print("   Kelas      : $kelasMahasiswa\n")
    print("   Versi      : $versiProgram\n")
    cetakGarisPemisah('=', 80)
}

fun tampilkanFooterProgram() {
    print("\n")
    cetakGarisPemisah('=', 80)
    print("    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI ($versiProgram)     \n")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n")
    cetakGarisPemisah('-', 80)
    print("   Pengembang : $namaPengembang\n")
    print("   Mahasiswa  : $namaMahasiswa\n")
    print("   NPM        : $npmMahasiswa\n")
    print("   Kelas      : $kelasMahasiswa\n")
    print("   Versi      : $versiProgram\n")
    cetakGarisPemisah('=', 80)
}

fun dapatkanWaktuSistem(): String {
    // Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
    return "17-11-2026 10:30:00"
}

fun formatRupiah(nominal: Int): String {
    // Mengubah angka bulat menjadi format mata uang Indonesia bertitik (contoh: 50000 -> "Rp 50.000")
    val strNominal = nominal.toString()
    val panjang = strNominal.length
    val hasil = StringBuilder()
    var hitung = 0

    for (i in panjang - 1 downTo 0) {
        hasil.insert(0, strNominal[i])
        hitung++
        if (hitung % 3 == 0 && i > 0) {
            hasil.insert(0, '.')
        }
    }
    return "Rp $hasil"
}

fun formatKodeTransaksi(noTransaksi: Int): String {
    // padStart(3, '0') mengisi nol di kiri (1 -> "001"), padanan ostringstream + setfill('0') + setw(3) di C++
    return "TRX261117-" + noTransaksi.toString().padStart(3, '0')
}

fun buatNamaBerkasStruk(noTransaksi: Int): String {
    // Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
    return "struk_${formatKodeTransaksi(noTransaksi)}.txt"
}

fun formatKolomKiri(teks: String, lebar: Int): String {
    // padEnd() meniru std::left + std::setw(lebar) di C++ tanpa memotong teks yang melebihi lebar
    return teks.padEnd(lebar, ' ')
}

fun formatKolomKanan(teks: String, lebar: Int): String {
    // padStart() meniru std::right + std::setw(lebar) di C++ agar kolom harga rata kanan
    return teks.padStart(lebar, ' ')
}

fun bacaAngkaDariStdin(): Pair<Boolean, Int?> {
    // Mengembalikan Pair(isEof, nilaiIntOrNull); meniru perilaku cin >> + cin.clear() + getline di C++
    while (indeksTokenInput >= bufferTokenInput.size) {
        val baris = pembacaStdin.readLine() ?: return Pair(true, null)
        val bersih = baris.trim()
        if (bersih.isNotEmpty()) {
            bufferTokenInput = bersih.split(Regex("\\s+"))
            indeksTokenInput = 0
        }
    }
    val token = bufferTokenInput[indeksTokenInput++]
    val angka = token.toIntOrNull()
    if (angka == null) {
        // Buang sisa token pada baris yang sama jika gagal parse angka
        indeksTokenInput = bufferTokenInput.size
        return Pair(false, null)
    }
    return Pair(false, angka)
}

// ============================================================================
// BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT - INGESTI)
// ============================================================================

fun muatKatalogDariCSV(
    namaBerkas: String,
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    stok: IntArray,
    kapasitasMaksimal: Int
): Int {
    print("[INFO SISTEM] Membuka berkas master: $namaBerkas ...\n")

    val fileMaster = File(namaBerkas)
    if (!fileMaster.exists() || !fileMaster.isFile) {
        print("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!\n")
        return -1
    }

    return try {
        // Blok .use {} otomatis menutup file setelah selesai dibaca (padanan berkas.close() di C++)
        BufferedReader(InputStreamReader(FileInputStream(fileMaster), Charsets.UTF_8)).use { berkas ->
            val header = berkas.readLine()
            if (header == null) {
                print("[PERINGATAN] Berkas master kosong tanpa konten!\n")
                return 0
            }

            var jumlah = 0
            while (jumlah < kapasitasMaksimal) {
                val baris = berkas.readLine() ?: break
                val barisBersih = baris.trim()
                if (barisBersih.isEmpty()) continue

                val kolom = barisBersih.split(",")
                if (kolom.size >= 5) {
                    kode[jumlah]     = kolom[0].trim()
                    nama[jumlah]     = kolom[1].trim()
                    kategori[jumlah] = kolom[2].trim()
                    harga[jumlah]    = kolom[3].trim().toInt()
                    stok[jumlah]     = kolom[4].trim().toInt()
                    jumlah++
                }
            }
            print("[INFO SISTEM] Berhasil memuat $jumlah produk aktif ke dalam memori kerja (RAM).\n")
            jumlah
        }
    } catch (e: Exception) {
        print("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!\n")
        -1
    }
}

// ============================================================================
// BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
// ============================================================================

fun catatRiwayatTransaksiKeCSV(
    namaBerkas: String,
    noTransaksi: Int,
    waktu: String,
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    keranjangIndeks: IntArray,
    keranjangQty: IntArray,
    keranjangSubtotal: IntArray,
    jumlahItem: Int,
    totalTagihan: Int,
    uangBayar: Int,
    kembalian: Int
) {
    // Cek keberadaan berkas log terlebih dahulu agar header CSV tidak ditulis dua kali
    val berkasSudahAda = File(namaBerkas).exists()

    try {
        // FileOutputStream(..., true) setara std::ios::app; Charsets.UTF_8 + "\n" menjaga LF murni tanpa BOM
        BufferedWriter(OutputStreamWriter(FileOutputStream(namaBerkas, true), Charsets.UTF_8)).use { berkas ->
            if (!berkasSudahAda) {
                berkas.write("no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n")
            }

            for (i in 0 until jumlahItem) {
                val idx = keranjangIndeks[i]
                berkas.write(
                    "$noTransaksi,$waktu,${kode[idx]},${nama[idx]},${kategori[idx]}," +
                    "${keranjangQty[i]},${harga[idx]},${keranjangSubtotal[i]}," +
                    "$totalTagihan,$uangBayar,$kembalian\n"
                )
            }
            berkas.flush()
        }
        print("[INFO SISTEM] Riwayat transaksi #$noTransaksi berhasil disimpan permanen ke berkas '$namaBerkas'.\n")
    } catch (e: Exception) {
        print("[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '$namaBerkas' untuk penulisan!\n")
    }
}

fun eksporStrukKeBerkas(
    namaBerkasStruk: String,
    noTransaksi: Int,
    waktuTransaksi: String,
    nama: Array<String>,
    harga: IntArray,
    keranjangIndeks: IntArray,
    keranjangQty: IntArray,
    keranjangSubtotal: IntArray,
    jumlahItemKeranjang: Int,
    totalKotor: Int,
    diskon: Int,
    totalBersih: Int,
    uangBayar: Int,
    kembalian: Int
) {
    try {
        // FileOutputStream(..., false) menimpa file bersih (padanan std::ios::trunc | std::ios::binary di C++)
        BufferedWriter(OutputStreamWriter(FileOutputStream(namaBerkasStruk, false), Charsets.UTF_8)).use { berkas ->
            val kodeTransaksi = formatKodeTransaksi(noTransaksi)

            berkas.write("================================================================================\n")
            berkas.write("                          NOTA RESMI STRUK BELANJA                              \n")
            berkas.write("                            WARUNG MAKMUR JAYA                                  \n")
            berkas.write("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n")
            berkas.write("--------------------------------------------------------------------------------\n")
            berkas.write("${formatKolomKiri("Waktu Transaksi", 20)}: $waktuTransaksi WIB\n")
            berkas.write("${formatKolomKiri("No. Transaksi", 20)}: $kodeTransaksi\n")
            berkas.write("${formatKolomKiri("Kasir Bertugas", 20)}: $namaMahasiswa ($kelasMahasiswa)\n")
            berkas.write("--------------------------------------------------------------------------------\n")
            berkas.write("Rincian Belanja:\n")

            for (i in 0 until jumlahItemKeranjang) {
                val idx = keranjangIndeks[i]
                val detailQtyHarga = "   ${keranjangQty[i]} x ${formatRupiah(harga[idx])}"
                berkas.write("${i + 1}. ${nama[idx]}\n")
                berkas.write("${formatKolomKiri(detailQtyHarga, 41)}= ${formatRupiah(keranjangSubtotal[i])}\n")
            }

            berkas.write("--------------------------------------------------------------------------------\n")
            berkas.write("${formatKolomKiri("Total Belanja Kotor", 41)}: ${formatRupiah(totalKotor)}\n")
            berkas.write("${formatKolomKiri("Total Potongan Diskon", 41)}: ${formatRupiah(diskon)}\n")
            berkas.write("${formatKolomKiri("TOTAL TAGIHAN BERSIH", 41)}: ${formatRupiah(totalBersih)}\n")
            berkas.write("${formatKolomKiri("Uang Tunai Diterima", 41)}: ${formatRupiah(uangBayar)}\n")
            berkas.write("${formatKolomKiri("Uang Kembalian Tunai", 41)}: ${formatRupiah(kembalian)}\n")
            berkas.write("================================================================================\n")
            berkas.write("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n")
            berkas.write("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n")
            berkas.write("   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n")
            berkas.write("================================================================================\n")
            berkas.flush()
        }
        print("[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '$namaBerkasStruk'.\n")
    } catch (e: Exception) {
        print("[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '$namaBerkasStruk'!\n")
    }
}

// ============================================================================
// BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
// ============================================================================

fun tampilkanEtalase(
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    stok: IntArray,
    jumlahProduk: Int
) {
    print("\n")
    cetakGarisPemisah('-', 80)
    print("                     KATALOG ETALASE PRODUK TOKO AKTIF                          \n")
    cetakGarisPemisah('-', 80)
    print(
        formatKolomKiri("No", 5) +
        formatKolomKiri("Kode", 7) +
        formatKolomKiri("Nama Produk", 32) +
        formatKolomKiri("Kategori", 15) +
        formatKolomKiri("Stok", 7) +
        formatKolomKanan("Harga Satuan", 14) + "\n"
    )
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahProduk) {
        print(
            formatKolomKiri((i + 1).toString(), 5) +
            formatKolomKiri(kode[i], 7) +
            formatKolomKiri(nama[i], 32) +
            formatKolomKiri(kategori[i], 15) +
            formatKolomKiri(stok[i].toString(), 7) +
            formatKolomKanan(formatRupiah(harga[i]), 14) + "\n"
        )
    }
    cetakGarisPemisah('-', 80)
}

fun isNomorProdukValid(nomorPilihan: Int, jumlahProduk: Int): Boolean {
    return nomorPilihan in 0..jumlahProduk
}

fun isStokCukup(stokTersedia: Int, kuantitasBeli: Int): Boolean {
    return kuantitasBeli <= stokTersedia
}

fun isUangKurang(totalTagihan: Int, uangBayar: Int): Boolean {
    return uangBayar < totalTagihan
}

fun isKonfirmasiValid(inputPilihan: Int): Boolean {
    return inputPilihan == 0 || inputPilihan == 1
}

fun hitungSubtotal(hargaSatuan: Int, kuantitas: Int): Int {
    return hargaSatuan * kuantitas
}

fun hitungKembalian(totalTagihan: Int, uangBayar: Int): Int {
    return uangBayar - totalTagihan
}

fun kurangiStokMaster(stok: IntArray, keranjangIndeks: IntArray, keranjangQty: IntArray, jumlahItemKeranjang: Int) {
    for (i in 0 until jumlahItemKeranjang) {
        val idx = keranjangIndeks[i]
        stok[idx] -= keranjangQty[i]
    }
}

fun konfirmasiLanjutSesi(): Boolean {
    while (true) {
        print("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ")
        val (eof, inputLanjut) = bacaAngkaDariStdin()
        if (eof) return false
        if (inputLanjut == null) {
            print("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.\n")
            continue
        }
        if (isKonfirmasiValid(inputLanjut)) {
            return inputLanjut == 1
        }
        print("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).\n")
    }
}

// ============================================================================
// BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

fun cetakLaporanRekapitulasi(
    totalPelanggan: Int,
    totalOmset: Int,
    waktuPenutupan: String,
    kode: Array<String>,
    nama: Array<String>,
    stok: IntArray,
    jumlahProduk: Int
) {
    print("\n")
    cetakGarisPemisah('=', 80)
    print("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        \n")
    cetakGarisPemisah('=', 80)
    print("${formatKolomKiri("Waktu Penutupan Kasir", 35)}: $waktuPenutupan WIB\n")
    print("${formatKolomKiri("Total Pelanggan Dilayani", 35)}: $totalPelanggan Orang\n")
    print("${formatKolomKiri("Total Omset Penjualan", 35)}: ${formatRupiah(totalOmset)}\n")

    val rataRata = if (totalPelanggan > 0) (totalOmset / totalPelanggan) else 0
    print("${formatKolomKiri("Rata-rata Transaksi", 35)}: ${formatRupiah(rataRata)}\n")

    print("\n")
    cetakGarisPemisah('-', 80)
    print("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  \n")
    cetakGarisPemisah('-', 80)
    print(
        formatKolomKiri("No", 5) +
        formatKolomKiri("Kode", 7) +
        formatKolomKiri("Nama Produk", 35) +
        formatKolomKiri("Sisa Stok", 13) +
        formatKolomKiri("Status Gudang", 20) + "\n"
    )
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahProduk) {
        val status = if (stok[i] <= 10) "STOK KRITIS!" else "Stok Aman"
        print(
            formatKolomKiri((i + 1).toString(), 5) +
            formatKolomKiri(kode[i], 7) +
            formatKolomKiri(nama[i], 35) +
            formatKolomKiri("${stok[i]} unit", 13) +
            formatKolomKiri(status, 20) + "\n"
        )
    }
    cetakGarisPemisah('-', 80)
    print("Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.\n")
    cetakGarisPemisah('=', 80)
}

// ============================================================================
// BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER)
// ============================================================================

fun cetakStrukKeTerminal(
    noPelanggan: Int,
    waktuTransaksi: String,
    nama: Array<String>,
    harga: IntArray,
    keranjangIndeks: IntArray,
    keranjangQty: IntArray,
    keranjangSubtotal: IntArray,
    jumlahItemKeranjang: Int,
    totalTagihanKotor: Int,
    nilaiDiskon: Int,
    totalTagihanBersih: Int,
    uangBayar: Int,
    uangKembalian: Int
) {
    print("\n")
    cetakGarisPemisah('=', 80)
    print("                          NOTA RESMI STRUK BELANJA                              \n")
    print("                            WARUNG MAKMUR JAYA                                  \n")
    print("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n")
    cetakGarisPemisah('-', 80)
    print("${formatKolomKiri("Waktu Transaksi", 20)}: $waktuTransaksi WIB\n")
    print("${formatKolomKiri("No. Pelanggan", 20)}: #$noPelanggan\n")
    print("${formatKolomKiri("No. Transaksi", 20)}: ${formatKodeTransaksi(noPelanggan)}\n")
    print("${formatKolomKiri("Kasir Bertugas", 20)}: $namaMahasiswa\n")
    cetakGarisPemisah('-', 80)
    print("Rincian Belanja:\n")

    for (i in 0 until jumlahItemKeranjang) {
        val idx = keranjangIndeks[i]
        val detailQtyHarga = "   ${keranjangQty[i]} x ${formatRupiah(harga[idx])}"
        print("${i + 1}. ${nama[idx]}\n")
        print("${formatKolomKiri(detailQtyHarga, 41)}= ${formatRupiah(keranjangSubtotal[i])}\n")
    }

    cetakGarisPemisah('-', 80)
    print("${formatKolomKiri("Total Belanja Kotor", 41)}: ${formatRupiah(totalTagihanKotor)}\n")
    print("${formatKolomKiri("Total Potongan Diskon", 41)}: ${formatRupiah(nilaiDiskon)}\n")
    print("${formatKolomKiri("TOTAL TAGIHAN BERSIH", 41)}: ${formatRupiah(totalTagihanBersih)}\n")
    print("${formatKolomKiri("Uang Tunai Diterima", 41)}: ${formatRupiah(uangBayar)}\n")
    print("${formatKolomKiri("Uang Kembalian Tunai", 41)}: ${formatRupiah(uangKembalian)}\n")
    cetakGarisPemisah('=', 80)
    print("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n")
    print("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n")
    cetakGarisPemisah('=', 80)
}

fun layaniTransaksiPelanggan(
    noPelanggan: Int,
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    stok: IntArray,
    jumlahMaster: Int
): Int {
    print("\n")
    cetakGarisPemisah('=', 80)
    print("                SESI TRANSAKSI KASIR - PELANGGAN #$noPelanggan\n")
    cetakGarisPemisah('=', 80)

    val maxKeranjang = 50
    val keranjangIndeks = IntArray(maxKeranjang)
    val keranjangQty = IntArray(maxKeranjang)
    val keranjangSubtotal = IntArray(maxKeranjang)
    var jumlahItemKeranjang = 0

    while (true) {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster)

        print("\n>>> Masukkan Nomor Produk Pilihan (1-$jumlahMaster, atau 0 untuk Selesai Belanja): ")
        val (eofPilihan, pilihanNomor) = bacaAngkaDariStdin()
        if (eofPilihan) return 0
        if (pilihanNomor == null) {
            print("[PERINGATAN] Masukan harus berupa angka numerik!\n")
            continue
        }

        if (!isNomorProdukValid(pilihanNomor, jumlahMaster)) {
            print("[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.\n")
            continue
        }

        if (pilihanNomor == 0) {
            if (jumlahItemKeranjang == 0) {
                print("[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.\n")
                continue
            }
            break
        }

        val idxBarang = pilihanNomor - 1
        print("    Nama Barang Dipilih : ${nama[idxBarang]}\n")
        print("    Harga Satuan        : ${formatRupiah(harga[idxBarang])}\n")
        print("    Stok Tersedia       : ${stok[idxBarang]} unit\n")

        if (stok[idxBarang] <= 0) {
            print("[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.\n")
            continue
        }

        var qtyBeli: Int
        while (true) {
            print(">>> Masukkan Jumlah Kuantitas Beli: ")
            val (eofQty, inputQty) = bacaAngkaDariStdin()
            if (eofQty) return 0
            if (inputQty == null) {
                print("[PERINGATAN] Kuantitas harus berupa angka numerik positif!\n")
                continue
            }
            qtyBeli = inputQty

            if (qtyBeli <= 0) {
                print("[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.\n")
                continue
            }
            if (!isStokCukup(stok[idxBarang], qtyBeli)) {
                print("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idxBarang]} unit. Silakan ulangi.\n")
                continue
            }
            break
        }

        keranjangIndeks[jumlahItemKeranjang]   = idxBarang
        keranjangQty[jumlahItemKeranjang]      = qtyBeli
        keranjangSubtotal[jumlahItemKeranjang] = hitungSubtotal(harga[idxBarang], qtyBeli)
        jumlahItemKeranjang++

        print("    [OK] $qtyBeli unit ${nama[idxBarang]} berhasil dimasukkan ke keranjang.\n")
    }

    var totalTagihanKotor = 0
    for (i in 0 until jumlahItemKeranjang) {
        totalTagihanKotor += keranjangSubtotal[i]
    }
    val nilaiDiskon = 0
    val totalTagihanBersih = totalTagihanKotor - nilaiDiskon

    print("\n")
    cetakGarisPemisah('-', 80)
    print("                    TOTAL TAGIHAN PEMBELIAN: ${formatRupiah(totalTagihanBersih)}\n")
    cetakGarisPemisah('-', 80)

    var uangBayar: Int
    do {
        print(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ")
        val (eofBayar, inputBayar) = bacaAngkaDariStdin()
        if (eofBayar) return 0
        if (inputBayar == null) {
            print("[PERINGATAN] Masukan nominal pembayaran harus berupa angka!\n")
            uangBayar = 0
            continue
        }
        uangBayar = inputBayar

        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            val selisihKurang = totalTagihanBersih - uangBayar
            print("[PERINGATAN] Uang pembayaran tidak mencukupi!\n")
            print("Kekurangan Uang : ${formatRupiah(selisihKurang)}. Silakan masukkan nominal yang cukup.\n")
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar))

    val uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar)
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang)

    val waktuTransaksi = dapatkanWaktuSistem()
    cetakStrukKeTerminal(
        noPelanggan, waktuTransaksi, nama, harga, keranjangIndeks, keranjangQty,
        keranjangSubtotal, jumlahItemKeranjang, totalTagihanKotor, nilaiDiskon,
        totalTagihanBersih, uangBayar, uangKembalian
    )

    // Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
    catatRiwayatTransaksiKeCSV(
        "riwayat_transaksi.csv", noPelanggan, waktuTransaksi,
        kode, nama, kategori, harga, keranjangIndeks,
        keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
        totalTagihanBersih, uangBayar, uangKembalian
    )

    val namaBerkasStruk = buatNamaBerkasStruk(noPelanggan)
    eksporStrukKeBerkas(
        namaBerkasStruk, noPelanggan, waktuTransaksi, nama, harga,
        keranjangIndeks, keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
        totalTagihanKotor, nilaiDiskon, totalTagihanBersih, uangBayar, uangKembalian
    )

    return totalTagihanBersih
}

// ============================================================================
// BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ORKESTRATOR TINGKAT TINGGI)
// ============================================================================

fun main() {
    val kapasitasMax = 50
    val kode = Array(kapasitasMax) { "" }
    val nama = Array(kapasitasMax) { "" }
    val kategori = Array(kapasitasMax) { "" }
    val harga = IntArray(kapasitasMax)
    val stok = IntArray(kapasitasMax)

    tampilkanHeaderProgram()

    val jumlahMaster = muatKatalogDariCSV("katalog_master.csv", kode, nama, kategori, harga, stok, kapasitasMax)
    if (jumlahMaster <= 0) {
        print("[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!\n")
        tampilkanFooterProgram()
        exitProcess(1) // Padanan return 1 di main() C++: keluar dengan exit code error 1
    }

    var totalPelanggan = 0
    var totalOmset = 0
    do {
        totalPelanggan++
        totalOmset += layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok, jumlahMaster)
    } while (konfirmasiLanjutSesi())

    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(), kode, nama, stok, jumlahMaster)
    tampilkanFooterProgram()
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan array paralel berkapasitas 50 produk di memori lalu
 *      mencetak spanduk identitas lewat tampilkanHeaderProgram().
 *    - muatKatalogDariCSV("katalog_master.csv", ...) membaca 4 produk contoh
 *      dosen (BRG08, BRG17, BRG01, BRG20). Jika berkas hilang atau kosong,
 *      program mencetak footer lalu memanggil exitProcess(1) agar OS menerima
 *      exit code 1.
 *    - Loop do-while menjalankan layaniTransaksiPelanggan():
 *      * Menampilkan etalase, memvalidasi menu, stok, kuantitas, dan uang bayar.
 *      * Memutasi stok RAM, mencetak struk ke terminal, lalu menjalankan
 *        Dual Persistence: append ke 'riwayat_transaksi.csv' dan mengekspor
 *        nota mandiri ke 'struk_TRX261117-00N.txt'.
 *    - Setelah kasir memilih tutup shift (0), rekapitulasi & footer dicetak.
 *
 * 2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21 vs C++):
 *    - String.padStart(3, '0') & padEnd(lebar, ' ') vs <iomanip> / <sstream>:
 *      Di C++, kita butuh std::ostringstream lokal agar std::setfill('0') tidak
 *      bocor mengotori std::cout. Di Kotlin, .padStart() dan .padEnd() bersifat
 *      immutable (mengembalikan String baru tanpa efek samping), jadi format
 *      kolom tabel & zero-padding kode transaksi anti-bocor sejak lahir!
 *    - BufferedWriter + OutputStreamWriter + FileOutputStream(..., append):
 *      * append = true meniru std::ios::app di C++ untuk 'riwayat_transaksi.csv'.
 *      * append = false meniru std::ios::trunc di C++ untuk 'struk_TRX*.txt'.
 *      * Menulis "\n" eksplisit dengan Charsets.UTF_8 menjaga EOL LF murni
 *        tanpa 3-byte BOM, setara std::ios::binary pada C++.
 *    - kotlin.system.exitProcess(1):
 *      Karena fun main() di Kotlin bertipe Unit (void), kita tidak bisa
 *      langsung menulis 'return 1' seperti di C++. exitProcess(1) memberi sinyal
 *      status gagal ke JVM dan sistem operasi.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai File.appendText() / writeText() berulang di dalam loop tanpa
 *      menjaga "\n" atau memakai PrintWriter.println() di Windows yang diam-diam
 *      menyisipkan CRLF ('\r\n').
 *    - Lupa memanggil readLine() dengan penanganan null (EOF) saat program diuji
 *      otomatis via redirection stdin, yang bisa memicu NullPointerException.
 *    - Mengira array Kotlin harus berukuran dinamis dengan List dulu padahal di
 *      versi prosedural ini kita melatih array paralel kapasitas tetap (Array/IntArray).
 * ============================================================================
 */
