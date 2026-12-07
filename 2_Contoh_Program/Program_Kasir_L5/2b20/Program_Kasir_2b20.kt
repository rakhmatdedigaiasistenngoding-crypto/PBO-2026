/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
 * Bahasa       : Kotlin (Kotlin/JVM 2.1.0 / Modern Android & Multiplatform POS)
 * Paradigma    : Prosedural Modular + Array Paralel (BELUM menggunakan Class OOP)
 * Target UI    : Jetpack Compose (Aplikasi Mobile Android & Desktop POS Modern)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
 * Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
 * kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
 * pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
 * 1. Persistensi Transaksi (Append Mode File I/O):
 *    Setiap transaksi sah yang sudah lunas langsung ditulis ke akhir berkas
 *    'riwayat_transaksi.csv' melalui fungsi 'catatRiwayatTransaksiKeCSV()'
 *    menggunakan 'FileOutputStream(namaBerkas, true)' (mode append, anti-timpa).
 * 2. Auto-Header CSV Generation:
 *    Program mengecek apakah 'riwayat_transaksi.csv' sudah ada dan berukuran > 0 byte.
 *    Jika belum ada atau kosong, baris header 11 kolom otomatis ditulis di awal
 *    berkas; jika sudah ada, baris transaksi baru langsung disambung di akhir.
 * 3. Itemized Transaction Log (11 Kolom Baseline):
 *    Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
 *    dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
 *    qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
 * 4. Defensive Input & File Guarding:
 *    Melindungi program dari berkas katalog hilang/kosong (exitProcess(1)), pilihan
 *    menu tidak valid, checkout keranjang kosong, kuantitas <= 0, overstock,
 *    serta uang tunai kurang bayar.
 * 5. Clean Main Architecture:
 *    Fungsi 'main()' tetap super ramping (<= 35 baris kode non-komentar) sebagai
 *    orkestrator alur tingkat tinggi tanpa deklarasi Class OOP apa pun.
 *
 * STANDAR PENAMAAN INTERNASIONAL (KOTLIN OFFICIAL CODING CONVENTIONS - ATURAN 4.3):
 * - Naming Conventions:
 *   * camelCase        : digunakan untuk nama fungsi/prosedur top-level dan variabel
 *                        lokal (contoh: 'muatKatalogDariCSV', 'totalTagihanBersih').
 *   * UPPER_SNAKE_CASE : digunakan untuk konstanta top-level / compile-time 'const val'
 *                        (contoh: 'KAPASITAS_MAX', 'NAMA_BERKAS_KATALOG').
 *   * PascalCase       : dicadangkan untuk nama Class/Interface saat memasuki Seri 3a OOP.
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima variabel template identitas di 'main()' memakai gaya camelCase
 *   ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') agar selaras dengan kontrak watermark Aturan 12.
 *
 * JEMBATAN TRANSISI KOMPARASI C++ & PARADIGMA PBO (ATURAN 13):
 * - Seperti C++, Kotlin mengizinkan penulisan fungsi top-level dan 'fun main()'
 *   secara langsung TANPA pembungkus class (berbeda dengan Java/C#).
 * - 'print("...\n")' di Kotlin adalah padanan langsung dari 'cout << "...\n"' di C++.
 * - 'IntArray' dan 'Array<String>' di Kotlin adalah tipe referensi di JVM; saat
 *   dikirim ke fungsi seperti 'kurangiStokMaster()', mutasi elemen langsung
 *   mengubah isi array asli milik pemanggil (mirip pointer array di C++).
 *
 * METODE EVALUASI MISSING CODE (ATURAN 9):
 * - Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
 *   (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
 * - Mahasiswa bertugas memperluas katalog menjadi 10 item acak beserta kolom
 *   satuan, menambahkan fitur void item/diskon/audit stok kritis, serta
 *   membuat prosedur pencatatan riwayat 12 kolom berakhiran NPM masing-masing.
 * ============================================================================
 */

import java.io.File               // Representasi metadata berkas untuk cek eksistensi & ukuran byte
import java.io.FileOutputStream   // Stream byte dengan flag append 'true' (padanan std::ios::app C++)
import java.io.IOException        // Penanganan error I/O saat membaca atau menulis berkas disk
import java.util.Scanner          // Pembaca token masukan terminal stdin (padanan std::cin C++)
import kotlin.system.exitProcess  // Menghentikan proses JVM dengan exit code eksplisit (padanan return 1 C++)

// Scanner tunggal pada top-level agar stream System.in tidak ditutup berulang kali.
val inputScanner = Scanner(System.`in`)
var eofTercapai = false

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
// ============================================================================

// Mencetak garis pembatas terminal secara rapi agar tampilan struk dan tabel simetris.
fun cetakGarisPemisah(karakter: Char, panjang: Int) {
    // print() dengan '\n' adalah padanan 'cout <<' di C++ agar EOL selalu LF ('\n').
    print(karakter.toString().repeat(panjang) + "\n")
}

// Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah Indonesia (contoh: 61500 -> "61.500").
fun formatRupiah(nominal: Int): String {
    if (nominal == 0) {
        return "0"
    }
    val negatif = nominal < 0
    val nilai = if (negatif) -nominal.toLong() else nominal.toLong()
    val digit = nilai.toString()
    val hasil = StringBuilder()
    var hitung = 0

    // Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
    for (i in digit.length - 1 downTo 0) {
        if (hitung > 0 && hitung % 3 == 0) {
            hasil.append('.')
        }
        hasil.append(digit[i])
        hitung++
    }
    hasil.reverse()
    return if (negatif) "-$hasil" else hasil.toString()
}

// Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
fun tampilkanHeaderProgram(
    namaPengembang: String,
    namaMahasiswa: String,
    npmMahasiswa: String,
    kelasMahasiswa: String,
    versiProgram: String
) {
    cetakGarisPemisah('=', 80)
    print("         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ($versiProgram)\n")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n")
    cetakGarisPemisah('-', 80)
    print("   Pengembang : $namaPengembang\n")
    print("   Mahasiswa  : $namaMahasiswa\n")
    print("   NPM        : $npmMahasiswa\n")
    print("   Kelas      : $kelasMahasiswa\n")
    print("   Versi      : $versiProgram\n")
    cetakGarisPemisah('=', 80)
}

// Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
fun tampilkanFooterProgram(
    namaPengembang: String,
    namaMahasiswa: String,
    npmMahasiswa: String,
    kelasMahasiswa: String,
    versiProgram: String
) {
    print("\n")
    cetakGarisPemisah('=', 80)
    print("          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI\n")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n")
    cetakGarisPemisah('-', 80)
    print("   Pengembang : $namaPengembang\n")
    print("   Mahasiswa  : $namaMahasiswa\n")
    print("   NPM        : $npmMahasiswa\n")
    print("   Kelas      : $kelasMahasiswa\n")
    print("   Versi      : $versiProgram\n")
    cetakGarisPemisah('=', 80)
}

// Menampilkan tabel katalog etalase aktif dari array paralel di RAM (tanpa kolom satuan sesuai Missing Code).
fun tampilkanEtalase(
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    stok: IntArray,
    jumlahMaster: Int
) {
    print("\n")
    cetakGarisPemisah('-', 80)
    print("                     KATALOG ETALASE PRODUK TOKO AKTIF\n")
    cetakGarisPemisah('-', 80)
    // padEnd(N) adalah padanan manipulator 'left << setw(N)' di C++ untuk meratakan kolom kiri.
    print(
        "No".padEnd(5) +
            "Kode".padEnd(7) +
            "Nama Produk".padEnd(34) +
            "Kategori".padEnd(14) +
            "Stok".padEnd(7) +
            "Harga Satuan".padEnd(13) + "\n"
    )
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahMaster) {
        print(
            (i + 1).toString().padEnd(5) +
                kode[i].padEnd(7) +
                nama[i].padEnd(34) +
                kategori[i].padEnd(14) +
                stok[i].toString().padEnd(7) +
                "Rp ${formatRupiah(harga[i])}\n"
        )
    }
    cetakGarisPemisah('-', 80)
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
// ============================================================================

// Membaca master katalog dari berkas CSV eksternal ke array paralel RAM; mengembalikan -1 jika berkas gagal dibuka.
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

    val berkas = File(namaBerkas)
    if (!berkas.exists() || !berkas.isFile) {
        print("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!\n")
        return -1
    }

    var jumlah = 0
    try {
        // bufferedReader() membaca stream teks UTF-8 baris demi baris tanpa memuat seluruh file sekaligus.
        berkas.bufferedReader(Charsets.UTF_8).use { pembaca ->
            // Lewati baris pertama (header CSV) agar teks judul kolom tidak ikut di-parse sebagai angka.
            val header = pembaca.readLine()
            if (header == null) {
                print("[PERINGATAN] Berkas master kosong tanpa konten!\n")
                return 0
            }

            while (jumlah < kapasitasMaksimal) {
                val baris = pembaca.readLine() ?: break
                val barisBersih = baris.trim()
                if (barisBersih.isEmpty()) {
                    continue
                }

                val kolom = barisBersih.split(",")
                if (kolom.size >= 5) {
                    try {
                        kode[jumlah]     = kolom[0].trim()
                        nama[jumlah]     = kolom[1].trim()
                        kategori[jumlah] = kolom[2].trim()
                        harga[jumlah]    = kolom[3].trim().toInt()
                        stok[jumlah]     = kolom[4].trim().toInt()
                        jumlah++
                    } catch (ex: NumberFormatException) {
                        print("[PERINGATAN] Melewati baris katalog tidak valid: $barisBersih\n")
                    }
                }
            }
        }
    } catch (ex: IOException) {
        print("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!\n")
        return -1
    }

    print("[INFO SISTEM] Berhasil memuat $jumlah produk aktif ke dalam memori kerja (RAM).\n")
    return jumlah
}

// Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE ke berkas CSV persisten.
fun catatRiwayatTransaksiKeCSV(
    namaBerkas: String,
    noTransaksi: Int,
    waktu: String,
    kodeKeranjang: Array<String>,
    namaKeranjang: Array<String>,
    kategoriKeranjang: Array<String>,
    qtyKeranjang: IntArray,
    hargaKeranjang: IntArray,
    subtotalKeranjang: IntArray,
    jumlahItemKeranjang: Int,
    totalTagihan: Int,
    uangBayar: Int,
    kembalian: Int
) {
    // Cek apakah berkas sudah ada dan > 0 byte agar baris header CSV tidak tertulis ganda.
    val fileCek = File(namaBerkas)
    val berkasSudahAda = fileCek.exists() && fileCek.isFile && fileCek.length() > 0L

    try {
        // Parameter 'true' pada FileOutputStream mengaktifkan APPEND MODE (padanan std::ios::app C++).
        FileOutputStream(namaBerkas, true).bufferedWriter(Charsets.UTF_8).use { penulis ->
            // Auto-Header Generation: tulis judul 11 kolom hanya ketika berkas baru dibuat/masih kosong.
            if (!berkasSudahAda) {
                penulis.write(
                    "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty," +
                        "harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n"
                )
            }

            // Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
            for (i in 0 until jumlahItemKeranjang) {
                penulis.write(
                    "$noTransaksi,$waktu,${kodeKeranjang[i]},${namaKeranjang[i]}," +
                        "${kategoriKeranjang[i]},${qtyKeranjang[i]},${hargaKeranjang[i]}," +
                        "${subtotalKeranjang[i]},$totalTagihan,$uangBayar,$kembalian\n"
                )
            }
            penulis.flush() // Pastikan seluruh byte di buffer RAM langsung disinkronkan ke disk
        }
    } catch (ex: IOException) {
        print("[PERINGATAN SISTEM] Gagal membuka berkas '$namaBerkas' untuk mencatat riwayat!\n")
        return
    }

    print("[INFO SISTEM] Riwayat transaksi #$noTransaksi berhasil disimpan permanen ke berkas '$namaBerkas'.\n")
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
// ============================================================================

// Menghitung subtotal harga per baris item belanja.
fun hitungSubtotal(harga: Int, kuantitas: Int): Int = harga * kuantitas

// Menghitung uang kembalian tunai pelanggan.
fun hitungKembalian(totalTagihan: Int, uangBayar: Int): Int = uangBayar - totalTagihan

// Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
fun dapatkanWaktuSistem(): String = "17-11-2026 10:30:00"

// Memastikan nomor menu berada dalam rentang 0 (selesai) sampai jumlahMaster.
fun isPilihanAtauSelesaiValid(pilihan: Int, jumlahMaster: Int): Boolean =
    pilihan in 0..jumlahMaster

// Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
fun isKuantitasValid(kuantitas: Int): Boolean = kuantitas > 0

// Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
fun isStokCukup(stokTersedia: Int, kuantitasBeli: Int): Boolean = kuantitasBeli <= stokTersedia

// Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
fun isUangKurang(totalTagihan: Int, uangBayar: Int): Boolean = uangBayar < totalTagihan

// Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
fun isKonfirmasiValid(pilihan: Int): Boolean = pilihan == 0 || pilihan == 1

// Membaca satu integer secara aman; padanan 'cin >> hasil' + 'cin.clear(); cin.ignore()' C++.
fun bacaAngkaAman(): Int? {
    if (!inputScanner.hasNext()) {
        eofTercapai = true
        return null
    }
    val token = inputScanner.next()
    return try {
        token.toInt()
    } catch (ex: NumberFormatException) {
        if (inputScanner.hasNextLine()) {
            inputScanner.nextLine()
        }
        null
    }
}

// Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
fun konfirmasiLanjutSesi(): Boolean {
    var pilihan = -1
    do {
        print("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ")
        val hasil = bacaAngkaAman()
        if (hasil == null) {
            if (eofTercapai) {
                return false
            }
            pilihan = -1
        } else {
            pilihan = hasil
        }
        if (!isKonfirmasiValid(pilihan)) {
            print("[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n")
        }
    } while (!isKonfirmasiValid(pilihan))
    return pilihan == 1
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
// ============================================================================

// Mengurangi sisa stok master di RAM secara in-place setelah transaksi pembayaran lunas.
fun kurangiStokMaster(
    stokMaster: IntArray,
    keranjangIndeks: IntArray,
    keranjangQty: IntArray,
    jumlahItemKeranjang: Int
) {
    for (i in 0 until jumlahItemKeranjang) {
        val idx = keranjangIndeks[i]
        stokMaster[idx] -= keranjangQty[i]
    }
}

// Mencetak nota resmi struk belanja ke terminal dengan lebar kolom presisi identik C++.
fun cetakStrukBelanja(
    noPelanggan: Int,
    waktuTransaksi: String,
    kasirBertugas: String,
    namaKeranjang: Array<String>,
    qtyKeranjang: IntArray,
    hargaKeranjang: IntArray,
    subtotalKeranjang: IntArray,
    jumlahItemKeranjang: Int,
    totalTagihanBersih: Int,
    uangBayar: Int,
    uangKembalian: Int
) {
    print("\n")
    cetakGarisPemisah('=', 80)
    print("                          NOTA RESMI STRUK BELANJA\n")
    print("                            WARUNG MAKMUR JAYA\n")
    print("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung\n")
    cetakGarisPemisah('-', 80)
    print("Waktu Transaksi : $waktuTransaksi WIB\n")
    print("No. Pelanggan   : #$noPelanggan\n")
    print("Kasir Bertugas  : $kasirBertugas\n")
    cetakGarisPemisah('-', 80)
    print("Rincian Belanja:\n")

    for (i in 0 until jumlahItemKeranjang) {
        val barisHarga = "   ${qtyKeranjang[i]} x Rp ${formatRupiah(hargaKeranjang[i])}"
        print("${i + 1}. ${namaKeranjang[i]}\n")
        print(barisHarga.padEnd(42) + "= Rp ${formatRupiah(subtotalKeranjang[i])}\n")
    }

    cetakGarisPemisah('-', 80)
    print("Total Belanja Kotor".padEnd(42) + ": Rp ${formatRupiah(totalTagihanBersih)}\n")
    print("Total Potongan Diskon".padEnd(42) + ": Rp 0\n")
    print("TOTAL TAGIHAN BERSIH".padEnd(42) + ": Rp ${formatRupiah(totalTagihanBersih)}\n")
    print("Uang Tunai Diterima".padEnd(42) + ": Rp ${formatRupiah(uangBayar)}\n")
    print("Uang Kembalian Tunai".padEnd(42) + ": Rp ${formatRupiah(uangKembalian)}\n")
    cetakGarisPemisah('=', 80)
    print("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n")
    print("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n")
    cetakGarisPemisah('=', 80)
}

// Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
fun cetakLaporanRekapitulasi(
    totalPelanggan: Int,
    totalOmset: Int,
    waktuTutup: String,
    kode: Array<String>,
    nama: Array<String>,
    stok: IntArray,
    jumlahMaster: Int,
    namaBerkasRiwayat: String
) {
    val rataRata = if (totalPelanggan > 0) totalOmset / totalPelanggan else 0

    print("\n")
    cetakGarisPemisah('=', 80)
    print("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT\n")
    cetakGarisPemisah('=', 80)
    print("Waktu Penutupan Kasir".padEnd(27) + ": $waktuTutup WIB\n")
    print("Total Pelanggan Dilayani".padEnd(27) + ": $totalPelanggan Orang\n")
    print("Total Omset Penjualan".padEnd(27) + ": Rp ${formatRupiah(totalOmset)}\n")
    print("Rata-rata Transaksi".padEnd(27) + ": Rp ${formatRupiah(rataRata)}\n")
    print("\n")
    cetakGarisPemisah('-', 80)
    print("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)\n")
    cetakGarisPemisah('-', 80)
    print(
        "No".padEnd(5) +
            "Kode".padEnd(7) +
            "Nama Produk".padEnd(34) +
            "Sisa Stok".padEnd(11) +
            "Status Gudang".padEnd(23) + "\n"
    )
    cetakGarisPemisah('-', 80)

    for (i in 0 until jumlahMaster) {
        val teksStok = "${stok[i]} unit"
        val statusGudang = if (stok[i] <= 10) "Stok Kritis" else "Stok Aman"
        print(
            (i + 1).toString().padEnd(5) +
                kode[i].padEnd(7) +
                nama[i].padEnd(34) +
                teksStok.padEnd(11) +
                statusGudang.padEnd(23) + "\n"
        )
    }
    cetakGarisPemisah('-', 80)
    print("Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '$namaBerkasRiwayat'.\n")
    cetakGarisPemisah('=', 80)
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
// ============================================================================

// Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
fun layaniTransaksiPelanggan(
    noPelanggan: Int,
    kode: Array<String>,
    nama: Array<String>,
    kategori: Array<String>,
    harga: IntArray,
    stok: IntArray,
    jumlahMaster: Int,
    namaBerkasRiwayat: String,
    namaKasir: String
): Int {
    print("\n")
    cetakGarisPemisah('=', 80)
    print("                SESI TRANSAKSI KASIR - PELANGGAN #$noPelanggan\n")
    cetakGarisPemisah('=', 80)
    tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster)

    val kapasitasKeranjang = 20
    val keranjangIndeks = IntArray(kapasitasKeranjang)
    val keranjangKode = Array(kapasitasKeranjang) { "" }
    val keranjangNama = Array(kapasitasKeranjang) { "" }
    val keranjangKategori = Array(kapasitasKeranjang) { "" }
    val keranjangQty = IntArray(kapasitasKeranjang)
    val keranjangHarga = IntArray(kapasitasKeranjang)
    val keranjangSubtotal = IntArray(kapasitasKeranjang)
    var jumlahItemKeranjang = 0

    // Loop input produk berulang hingga kasir mengetik 0 (dan keranjang tidak kosong) atau keranjang penuh.
    while (jumlahItemKeranjang < kapasitasKeranjang) {
        print("\n>>> Masukkan Nomor Produk Pilihan (1-$jumlahMaster, atau 0 untuk Selesai Belanja): ")
        val inputPilihan = bacaAngkaAman()
        val pilihanNomor = if (inputPilihan == null) {
            if (eofTercapai) break
            -1
        } else {
            inputPilihan
        }

        if (!isPilihanAtauSelesaiValid(pilihanNomor, jumlahMaster)) {
            print("[PERINGATAN] Nomor produk tidak valid! Pilih 1-$jumlahMaster atau 0 untuk selesai.\n")
            continue
        }

        if (pilihanNomor == 0) {
            if (jumlahItemKeranjang == 0) {
                print("[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.\n")
                continue
            }
            break
        }

        val idx = pilihanNomor - 1
        print("    Nama Barang Dipilih : ${nama[idx]}\n")
        print("    Harga Satuan        : Rp ${formatRupiah(harga[idx])}\n")
        print("    Stok Tersedia       : ${stok[idx]} unit\n")

        if (stok[idx] <= 0) {
            print("[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.\n")
            continue
        }

        var kuantitasBeli = 0
        do {
            print(">>> Masukkan Jumlah Kuantitas Beli: ")
            val inputQty = bacaAngkaAman()
            if (inputQty == null) {
                if (eofTercapai) {
                    return 0
                }
                kuantitasBeli = 0
            } else {
                kuantitasBeli = inputQty
            }
            if (!isKuantitasValid(kuantitasBeli)) {
                print("[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.\n")
            } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
                print("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idx]} unit. Silakan ulangi.\n")
            }
        } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli))

        val subtotal = hitungSubtotal(harga[idx], kuantitasBeli)
        keranjangIndeks[jumlahItemKeranjang]   = idx
        keranjangKode[jumlahItemKeranjang]     = kode[idx]
        keranjangNama[jumlahItemKeranjang]     = nama[idx]
        keranjangKategori[jumlahItemKeranjang] = kategori[idx]
        keranjangQty[jumlahItemKeranjang]      = kuantitasBeli
        keranjangHarga[jumlahItemKeranjang]    = harga[idx]
        keranjangSubtotal[jumlahItemKeranjang] = subtotal
        jumlahItemKeranjang++

        print("    [OK] $kuantitasBeli unit ${nama[idx]} berhasil dimasukkan ke keranjang.\n")
    }

    if (jumlahItemKeranjang == 0) {
        return 0
    }

    var totalTagihanBersih = 0
    for (i in 0 until jumlahItemKeranjang) {
        totalTagihanBersih += keranjangSubtotal[i]
    }

    print("\n")
    cetakGarisPemisah('-', 80)
    print("                    TOTAL TAGIHAN PEMBELIAN: Rp ${formatRupiah(totalTagihanBersih)}\n")
    cetakGarisPemisah('-', 80)

    var uangBayar = 0
    do {
        print(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ")
        val inputBayar = bacaAngkaAman()
        if (inputBayar == null) {
            if (eofTercapai) {
                return 0
            }
            uangBayar = -1
        } else {
            uangBayar = inputBayar
        }
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            val kekurangan = totalTagihanBersih - uangBayar
            print("[PERINGATAN] Uang pembayaran tidak mencukupi!\n")
            print("Kekurangan Uang : Rp ${formatRupiah(kekurangan)}. Silakan masukkan nominal yang cukup.\n")
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar))

    val uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar)
    val waktuTransaksi = dapatkanWaktuSistem()

    // Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang)
    cetakStrukBelanja(
        noPelanggan, waktuTransaksi, namaKasir, keranjangNama, keranjangQty,
        keranjangHarga, keranjangSubtotal, jumlahItemKeranjang,
        totalTagihanBersih, uangBayar, uangKembalian
    )
    catatRiwayatTransaksiKeCSV(
        namaBerkasRiwayat, noPelanggan, waktuTransaksi,
        keranjangKode, keranjangNama, keranjangKategori,
        keranjangQty, keranjangHarga, keranjangSubtotal,
        jumlahItemKeranjang, totalTagihanBersih, uangBayar, uangKembalian
    )

    return totalTagihanBersih
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
// ============================================================================

const val KAPASITAS_MAX = 50
const val NAMA_BERKAS_KATALOG = "katalog_master.csv"
const val NAMA_BERKAS_RIWAYAT = "riwayat_transaksi.csv"

fun main() {
    // Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
    val namaPengembang = "Rakhmat Dedi G"
    val namaMahasiswa  = "Budi Santoso"
    val npmMahasiswa   = "22081010099"
    val kelasMahasiswa = "IF-26-PBO"
    val versiProgram   = "Versi 2b20"

    val kode = Array(KAPASITAS_MAX) { "" }
    val nama = Array(KAPASITAS_MAX) { "" }
    val kategori = Array(KAPASITAS_MAX) { "" }
    val harga = IntArray(KAPASITAS_MAX)
    val stok = IntArray(KAPASITAS_MAX)

    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)

    val jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_KATALOG, kode, nama, kategori, harga, stok, KAPASITAS_MAX)
    if (jumlahMaster <= 0) {
        print("[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!\n")
        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
        exitProcess(1)
    }

    var totalPelanggan = 0
    var totalOmset = 0
    do {
        totalPelanggan++
        totalOmset += layaniTransaksiPelanggan(
            totalPelanggan, kode, nama, kategori, harga, stok,
            jumlahMaster, NAMA_BERKAS_RIWAYAT, namaPengembang
        )
    } while (konfirmasiLanjutSesi())

    cetakLaporanRekapitulasi(
        totalPelanggan, totalOmset, dapatkanWaktuSistem(),
        kode, nama, stok, jumlahMaster, NAMA_BERKAS_RIWAYAT
    )
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
}

/**
 * ============================================================================
 * CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [main()]
 *       |
 *       v
 *    [tampilkanHeaderProgram()] --> Cetak identitas pengembang & mahasiswa
 *       |
 *       v
 *    [muatKatalogDariCSV("katalog_master.csv", ...)]
 *       |--> Gagal / 0 produk --> Cetak galat -> tampilkanFooterProgram() -> exitProcess(1)
 *       +-- Berhasil (> 0)    --> Muat 4 item ke array paralel RAM
 *       v
 *    [Loop do-while Sesi Kasir Multi-Pelanggan]
 *       |--> [layaniTransaksiPelanggan()]
 *       |       |--> Tampilkan etalase produk dari RAM
 *       |       |--> Loop pilih nomor barang (tolak menu invalid & checkout keranjang kosong)
 *       |       |--> Validasi kuantitas (minimal 1 unit & stok cukup)
 *       |       |--> Hitung total & validasi uang tunai (tolak jika kurang)
 *       |       |--> kurangiStokMaster() -> Update stok di RAM
 *       |       |--> cetakStrukBelanja() -> Tampilkan struk ke terminal
 *       |       +--> catatRiwayatTransaksiKeCSV() -> Append baris ke 'riwayat_transaksi.csv'
 *       |--> Akumulasi totalOmset
 *       +--> konfirmasiLanjutSesi() (1: Ya / 0: Tutup Kasir)
 *       v
 *    [cetakLaporanRekapitulasi()] & [tampilkanFooterProgram()] --> Exit 0
 *
 * 2. DEEP-DIVE FITUR BARU VERSI 2b20 (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    - FileOutputStream(namaBerkas, true).bufferedWriter(Charsets.UTF_8):
 *      Berbeda dengan 'File.writeText()' yang menimpa seluruh isi berkas,
 *      mengoper parameter 'true' ke 'FileOutputStream' mengaktifkan mode APPEND
 *      di level OS. Extension '.bufferedWriter(Charsets.UTF_8)' membungkusnya
 *      menjadi writer teks berpenyangga memori tanpa Byte Order Mark (BOM).
 *    - Extension '.use { ... }':
 *      Blok '.use' di Kotlin (padanan 'try-with-resources' Java / RAII destructor
 *      C++) menjamin file handle otomatis ditutup dan di-flush begitu blok
 *      selesai dieksekusi meskipun terjadi exception.
 *    - kotlin.system.exitProcess(1):
 *      Padanan langsung dari 'return 1;' di 'main()' C++. Memberi sinyal kode
 *      status gagal ke sistem operasi maupun skrip pengujian otomatis jika
 *      berkas katalog master tidak ditemukan.
 *    - Komparasi C++:
 *      C++ menulis baris dengan 'ofstream(namaBerkas, ios::app)' dan mengecek
 *      header via 'peek()', sedangkan Kotlin menggunakan 'FileOutputStream(..., true)'
 *      dan mengecek 'File.exists() && File.length() > 0L'.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai File.writeText() Sebagai Pengganti Append:
 *      'File(nama).writeText(...)' selalu menimpa isi berkas sebelumnya. Gunakan
 *      'FileOutputStream(nama, true)' atau 'appendText()' dengan EOL '\n' eksplisit.
 *    - Memakai println() atau appendLine() Saat Mengincar Parity LF:
 *      Di Windows, 'println()' mencetak CRLF (\r\n). Menggunakan 'print("...\n")'
 *      memastikan byte keluaran selalu LF (\n) yang bersih dan identik dengan C++.
 *    - Lupa Backtick pada `in` di `System.`in``:
 *      Karena 'in' adalah kata kunci (keyword) perulangan di Kotlin ('i in 0..n'),
 *      mengakses field statis Java 'System.in' wajib dibungkus backtick: System.`in`.
 * ============================================================================
 */
