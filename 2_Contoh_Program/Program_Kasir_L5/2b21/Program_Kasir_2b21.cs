/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21 (C#)
 * ============================================================================
 * Deskripsi Program:
 * Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
 * Persistence Architecture) berbasis Paradigma Prosedural Modular + Array
 * Paralel (BELUM menggunakan Class OOP untuk entitas domain).
 *
 * Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
 * 1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
 *    Selain meng-append log transaksi ke 'riwayat_transaksi.csv', setiap sesi
 *    transaksi yang lunas kini otomatis mengekspor nota resmi individual ke
 *    berkas teks terformat 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
 * 2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
 *    Menggunakan string.Format("TRX261117-{0:D3}", noTransaksi) sebagai padanan
 *    std::ostringstream + std::setfill('0') + std::setw(3) di C++, menghasilkan
 *    kode transaksi rapi tanpa membocorkan state format ke Console.
 * 3. Mode Overwrite & Encoding Tanpa BOM ('\n' LF murni):
 *    Memastikan berkas struk baru selalu bersih (overwrite) dan ditulis dengan
 *    new UTF8Encoding(false) serta akhiran baris "\n" agar identik byte-for-byte
 *    dengan baseline C++ (bebas 3-byte UTF-8 BOM bawaan C#).
 * 4. Missing Code Method (Aturan 9):
 *    Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
 *    (BRG08, BRG17, BRG01, BRG20) tanpa atribut tambahan mahasiswa.
 * 5. Arsitektur Clean Main (<= 35 baris non-komentar):
 *    Method Main() tetap ringkas dan hanya mengorkestrasi alur tingkat tinggi.
 * 6. Kompatibilitas Compiler C# 5 (csc.exe .NET Framework 4.8):
 *    Ditulis dengan sintaks C# 5 murni (tanpa fitur C# 6+ seperti interpolasi
 *    string, expression-bodied member, atau inline out variable).
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File & Class : PascalCase dengan pemisah underscore (Program_Kasir_2b21)
 * - Methods      : PascalCase di .NET standar, atau camelCase di seri praktikum
 *                  ini agar sejajar 1-to-1 dengan baseline C++/Java/Kotlin
 * - Constants    : UPPER_SNAKE_CASE (contoh: KAPASITAS_MAX, MAX_KERANJANG)
 * - Variables    : camelCase (contoh: totalPelanggan, totalOmset, namaBerkas)
 * Standar ini merujuk pada Microsoft .NET C# Coding Conventions.
 *
 * Klarifikasi Struktur Bahasa vs Paradigma (Aturan 13):
 * Sama seperti Java, C# mewajibkan fungsi diletakkan di dalam wadah 'class
 * Program_Kasir_2b21'. Namun seluruh fungsi di sini bersifat 'static' dan
 * memakai array paralel biasa, sehingga logikanya tetap prosedural seperti C++.
 *
 * Kompromi Penamaan Konstanta Identitas Template (Aturan 12 vs Aturan 4.3):
 * Khusus 5 konstanta identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 * npmMahasiswa, kelasMahasiswa, versiProgram), gaya camelCase dipertahankan agar
 * seragam lintas 9 bahasa dan mudah diisi oleh mahasiswa.
 * ============================================================================
 */

using System;       // Pustaka inti .NET: Console.Write (padanan cout << di C++), Environment.Exit, string, int
using System.IO;    // Pustaka File I/O: StreamReader, StreamWriter, File.Exists (padanan ifstream & ofstream di C++)
using System.Text;  // Pustaka Encoding & StringBuilder: new UTF8Encoding(false) untuk menulis UTF-8 tanpa BOM

class Program_Kasir_2b21
{
    // ========================================================================
    // IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    // ========================================================================
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 2b21";

    // Buffer token stdin agar perilaku pembacaan identik dengan std::cin di C++
    static string[] bufferTokenInput = new string[0];
    static int indeksTokenInput = 0;

    // ========================================================================
    // BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
    // ========================================================================

    static void cetakGarisPemisah(char karakter, int panjang)
    {
        // Console.Write di C# adalah padanan std::cout << di C++
        Console.Write(new string(karakter, panjang) + "\n");
    }

    static void tampilkanHeaderProgram()
    {
        cetakGarisPemisah('=', 80);
        Console.Write("     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (" + versiProgram + ")      \n");
        Console.Write("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n");
        Console.Write("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n");
        cetakGarisPemisah('-', 80);
        Console.Write("   Pengembang : " + namaPengembang + "\n");
        Console.Write("   Mahasiswa  : " + namaMahasiswa + "\n");
        Console.Write("   NPM        : " + npmMahasiswa + "\n");
        Console.Write("   Kelas      : " + kelasMahasiswa + "\n");
        Console.Write("   Versi      : " + versiProgram + "\n");
        cetakGarisPemisah('=', 80);
    }

    static void tampilkanFooterProgram()
    {
        Console.Write("\n");
        cetakGarisPemisah('=', 80);
        Console.Write("    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI (" + versiProgram + ")     \n");
        Console.Write("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n");
        Console.Write("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n");
        cetakGarisPemisah('-', 80);
        Console.Write("   Pengembang : " + namaPengembang + "\n");
        Console.Write("   Mahasiswa  : " + namaMahasiswa + "\n");
        Console.Write("   NPM        : " + npmMahasiswa + "\n");
        Console.Write("   Kelas      : " + kelasMahasiswa + "\n");
        Console.Write("   Versi      : " + versiProgram + "\n");
        cetakGarisPemisah('=', 80);
    }

    static string dapatkanWaktuSistem()
    {
        // Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
        return "17-11-2026 10:30:00";
    }

    static string formatRupiah(int nominal)
    {
        // Mengubah angka bulat menjadi format mata uang Indonesia bertitik (contoh: 50000 -> "Rp 50.000")
        string strNominal = nominal.ToString();
        int panjang = strNominal.Length;
        string hasil = "";
        int hitung = 0;

        for (int i = panjang - 1; i >= 0; i--)
        {
            hasil = strNominal[i] + hasil;
            hitung++;
            if (hitung % 3 == 0 && i > 0)
            {
                hasil = "." + hasil;
            }
        }
        return "Rp " + hasil;
    }

    static string formatKodeTransaksi(int noTransaksi)
    {
        // Format {0:D3} menghasilkan zero-padding 3 digit (padanan ostringstream + setfill('0') + setw(3) di C++)
        return string.Format("TRX261117-{0:D3}", noTransaksi);
    }

    static string buatNamaBerkasStruk(int noTransaksi)
    {
        // Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
        return "struk_" + formatKodeTransaksi(noTransaksi) + ".txt";
    }

    static string formatKolomKiri(string teks, int lebar)
    {
        // PadRight(lebar) meniru std::left + std::setw(lebar) di C++ (tidak memotong jika teks lebih panjang)
        return teks.PadRight(lebar, ' ');
    }

    static string formatKolomKanan(string teks, int lebar)
    {
        // PadLeft(lebar) meniru std::right + std::setw(lebar) di C++ agar nominal rata kanan
        return teks.PadLeft(lebar, ' ');
    }

    static bool bacaAngkaDariStdin(out int nilai, out bool isEof)
    {
        // Menggunakan out parameter ala C# 5 (variabel dideklarasikan sebelum dipakai, bukan inline out)
        nilai = 0;
        isEof = false;

        while (indeksTokenInput >= bufferTokenInput.Length)
        {
            string baris = Console.ReadLine();
            if (baris == null)
            {
                isEof = true;
                return false;
            }
            string bersih = baris.Trim();
            if (bersih.Length > 0)
            {
                bufferTokenInput = bersih.Split(new char[] { ' ', '\t', '\r', '\n' }, StringSplitOptions.RemoveEmptyEntries);
                indeksTokenInput = 0;
            }
        }

        string token = bufferTokenInput[indeksTokenInput++];
        int hasilParse;
        if (!int.TryParse(token, out hasilParse))
        {
            // Buang sisa token pada baris yang sama, meniru cin.clear() + getline(cin, junk) di C++
            indeksTokenInput = bufferTokenInput.Length;
            return false;
        }
        nilai = hasilParse;
        return true;
    }

    // ========================================================================
    // BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT - INGESTI)
    // ========================================================================

    static int muatKatalogDariCSV(string namaBerkas, string[] kode, string[] nama, string[] kategori, int[] harga, int[] stok, int kapasitasMaksimal)
    {
        Console.Write("[INFO SISTEM] Membuka berkas master: " + namaBerkas + " ...\n");

        if (!File.Exists(namaBerkas))
        {
            Console.Write("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }

        try
        {
            // Blok using (...) otomatis menutup stream berkas seperti try-with-resources di Java
            using (StreamReader berkas = new StreamReader(namaBerkas, new UTF8Encoding(false)))
            {
                string baris = berkas.ReadLine();
                if (baris == null)
                {
                    Console.Write("[PERINGATAN] Berkas master kosong tanpa konten!\n");
                    return 0;
                }

                int jumlah = 0;
                while ((baris = berkas.ReadLine()) != null && jumlah < kapasitasMaksimal)
                {
                    string barisBersih = baris.Trim();
                    if (barisBersih.Length == 0) continue;

                    string[] kolom = barisBersih.Split(',');
                    if (kolom.Length >= 5)
                    {
                        kode[jumlah]     = kolom[0].Trim();
                        nama[jumlah]     = kolom[1].Trim();
                        kategori[jumlah] = kolom[2].Trim();
                        harga[jumlah]    = int.Parse(kolom[3].Trim());
                        stok[jumlah]     = int.Parse(kolom[4].Trim());
                        jumlah++;
                    }
                }

                Console.Write("[INFO SISTEM] Berhasil memuat " + jumlah + " produk aktif ke dalam memori kerja (RAM).\n");
                return jumlah;
            }
        }
        catch (Exception)
        {
            Console.Write("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }
    }

    // ========================================================================
    // BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
    // ========================================================================

    static void catatRiwayatTransaksiKeCSV(string namaBerkas, int noTransaksi, string waktu,
                                           string[] kode, string[] nama, string[] kategori,
                                           int[] harga, int[] keranjangIndeks, int[] keranjangQty,
                                           int[] keranjangSubtotal, int jumlahItem, int totalTagihan,
                                           int uangBayar, int kembalian)
    {
        bool berkasSudahAda = File.Exists(namaBerkas);

        try
        {
            // UTF8Encoding(false) menonaktifkan 3-byte BOM; parameter true setara std::ios::app di C++
            using (StreamWriter berkas = new StreamWriter(namaBerkas, true, new UTF8Encoding(false)))
            {
                if (!berkasSudahAda)
                {
                    berkas.Write("no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n");
                }

                for (int i = 0; i < jumlahItem; i++)
                {
                    int idx = keranjangIndeks[i];
                    berkas.Write(
                        noTransaksi + "," +
                        waktu + "," +
                        kode[idx] + "," +
                        nama[idx] + "," +
                        kategori[idx] + "," +
                        keranjangQty[i] + "," +
                        harga[idx] + "," +
                        keranjangSubtotal[i] + "," +
                        totalTagihan + "," +
                        uangBayar + "," +
                        kembalian + "\n"
                    );
                }
                berkas.Flush();
            }
            Console.Write("[INFO SISTEM] Riwayat transaksi #" + noTransaksi + " berhasil disimpan permanen ke berkas '" + namaBerkas + "'.\n");
        }
        catch (Exception)
        {
            Console.Write("[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '" + namaBerkas + "' untuk penulisan!\n");
        }
    }

    static void eksporStrukKeBerkas(string namaBerkasStruk, int noTransaksi, string waktuTransaksi,
                                    string[] nama, int[] harga,
                                    int[] keranjangIndeks, int[] keranjangQty,
                                    int[] keranjangSubtotal, int jumlahItemKeranjang,
                                    int totalKotor, int diskon, int totalBersih, int uangBayar, int kembalian)
    {
        try
        {
            // Parameter append=false menimpa file bersih (padanan std::ios::trunc | std::ios::binary di C++)
            using (StreamWriter berkas = new StreamWriter(namaBerkasStruk, false, new UTF8Encoding(false)))
            {
                string kodeTransaksi = formatKodeTransaksi(noTransaksi);

                berkas.Write("================================================================================\n");
                berkas.Write("                          NOTA RESMI STRUK BELANJA                              \n");
                berkas.Write("                            WARUNG MAKMUR JAYA                                  \n");
                berkas.Write("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n");
                berkas.Write("--------------------------------------------------------------------------------\n");
                berkas.Write(formatKolomKiri("Waktu Transaksi", 20) + ": " + waktuTransaksi + " WIB\n");
                berkas.Write(formatKolomKiri("No. Transaksi", 20)   + ": " + kodeTransaksi + "\n");
                berkas.Write(formatKolomKiri("Kasir Bertugas", 20)  + ": " + namaMahasiswa + " (" + kelasMahasiswa + ")\n");
                berkas.Write("--------------------------------------------------------------------------------\n");
                berkas.Write("Rincian Belanja:\n");

                for (int i = 0; i < jumlahItemKeranjang; i++)
                {
                    int idx = keranjangIndeks[i];
                    string detailQtyHarga = "   " + keranjangQty[i] + " x " + formatRupiah(harga[idx]);
                    berkas.Write((i + 1) + ". " + nama[idx] + "\n");
                    berkas.Write(formatKolomKiri(detailQtyHarga, 41) + "= " + formatRupiah(keranjangSubtotal[i]) + "\n");
                }

                berkas.Write("--------------------------------------------------------------------------------\n");
                berkas.Write(formatKolomKiri("Total Belanja Kotor", 41)   + ": " + formatRupiah(totalKotor)  + "\n");
                berkas.Write(formatKolomKiri("Total Potongan Diskon", 41) + ": " + formatRupiah(diskon)      + "\n");
                berkas.Write(formatKolomKiri("TOTAL TAGIHAN BERSIH", 41)  + ": " + formatRupiah(totalBersih) + "\n");
                berkas.Write(formatKolomKiri("Uang Tunai Diterima", 41)   + ": " + formatRupiah(uangBayar)   + "\n");
                berkas.Write(formatKolomKiri("Uang Kembalian Tunai", 41)  + ": " + formatRupiah(kembalian)   + "\n");
                berkas.Write("================================================================================\n");
                berkas.Write("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
                berkas.Write("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
                berkas.Write("   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
                berkas.Write("================================================================================\n");
                berkas.Flush();
            }
            Console.Write("[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '" + namaBerkasStruk + "'.\n");
        }
        catch (Exception)
        {
            Console.Write("[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '" + namaBerkasStruk + "'!\n");
        }
    }

    // ========================================================================
    // BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
    // ========================================================================

    static void tampilkanEtalase(string[] kode, string[] nama, string[] kategori, int[] harga, int[] stok, int jumlahProduk)
    {
        Console.Write("\n");
        cetakGarisPemisah('-', 80);
        Console.Write("                     KATALOG ETALASE PRODUK TOKO AKTIF                          \n");
        cetakGarisPemisah('-', 80);
        Console.Write(
            formatKolomKiri("No", 5) +
            formatKolomKiri("Kode", 7) +
            formatKolomKiri("Nama Produk", 32) +
            formatKolomKiri("Kategori", 15) +
            formatKolomKiri("Stok", 7) +
            formatKolomKanan("Harga Satuan", 14) + "\n"
        );
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahProduk; i++)
        {
            Console.Write(
                formatKolomKiri((i + 1).ToString(), 5) +
                formatKolomKiri(kode[i], 7) +
                formatKolomKiri(nama[i], 32) +
                formatKolomKiri(kategori[i], 15) +
                formatKolomKiri(stok[i].ToString(), 7) +
                formatKolomKanan(formatRupiah(harga[i]), 14) + "\n"
            );
        }
        cetakGarisPemisah('-', 80);
    }

    static bool isNomorProdukValid(int nomorPilihan, int jumlahProduk)
    {
        return nomorPilihan >= 0 && nomorPilihan <= jumlahProduk;
    }

    static bool isStokCukup(int stokTersedia, int kuantitasBeli)
    {
        return kuantitasBeli <= stokTersedia;
    }

    static bool isUangKurang(int totalTagihan, int uangBayar)
    {
        return uangBayar < totalTagihan;
    }

    static bool isKonfirmasiValid(int inputPilihan)
    {
        return inputPilihan == 0 || inputPilihan == 1;
    }

    static int hitungSubtotal(int hargaSatuan, int kuantitas)
    {
        return hargaSatuan * kuantitas;
    }

    static int hitungKembalian(int totalTagihan, int uangBayar)
    {
        return uangBayar - totalTagihan;
    }

    static void kurangiStokMaster(int[] stok, int[] keranjangIndeks, int[] keranjangQty, int jumlahItemKeranjang)
    {
        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            int idx = keranjangIndeks[i];
            stok[idx] -= keranjangQty[i];
        }
    }

    static bool konfirmasiLanjutSesi()
    {
        int inputLanjut;
        bool isEof;
        while (true)
        {
            Console.Write("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ");
            if (!bacaAngkaDariStdin(out inputLanjut, out isEof))
            {
                if (isEof) return false;
                Console.Write("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.\n");
                continue;
            }
            if (isKonfirmasiValid(inputLanjut))
            {
                return inputLanjut == 1;
            }
            Console.Write("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).\n");
        }
    }

    // ========================================================================
    // BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
    // ========================================================================

    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuPenutupan,
                                         string[] kode, string[] nama, int[] stok, int jumlahProduk)
    {
        Console.Write("\n");
        cetakGarisPemisah('=', 80);
        Console.Write("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        \n");
        cetakGarisPemisah('=', 80);
        Console.Write(formatKolomKiri("Waktu Penutupan Kasir", 35)    + ": " + waktuPenutupan + " WIB\n");
        Console.Write(formatKolomKiri("Total Pelanggan Dilayani", 35) + ": " + totalPelanggan + " Orang\n");
        Console.Write(formatKolomKiri("Total Omset Penjualan", 35)    + ": " + formatRupiah(totalOmset) + "\n");

        int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;
        Console.Write(formatKolomKiri("Rata-rata Transaksi", 35)      + ": " + formatRupiah(rataRata) + "\n");

        Console.Write("\n");
        cetakGarisPemisah('-', 80);
        Console.Write("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  \n");
        cetakGarisPemisah('-', 80);
        Console.Write(
            formatKolomKiri("No", 5) +
            formatKolomKiri("Kode", 7) +
            formatKolomKiri("Nama Produk", 35) +
            formatKolomKiri("Sisa Stok", 13) +
            formatKolomKiri("Status Gudang", 20) + "\n"
        );
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahProduk; i++)
        {
            string status = (stok[i] <= 10) ? "STOK KRITIS!" : "Stok Aman";
            Console.Write(
                formatKolomKiri((i + 1).ToString(), 5) +
                formatKolomKiri(kode[i], 7) +
                formatKolomKiri(nama[i], 35) +
                formatKolomKiri(stok[i] + " unit", 13) +
                formatKolomKiri(status, 20) + "\n"
            );
        }
        cetakGarisPemisah('-', 80);
        Console.Write("Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.\n");
        cetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER)
    // ========================================================================

    static void cetakStrukKeTerminal(int noPelanggan, string waktuTransaksi, string[] nama, int[] harga,
                                     int[] keranjangIndeks, int[] keranjangQty, int[] keranjangSubtotal,
                                     int jumlahItemKeranjang, int totalTagihanKotor, int nilaiDiskon,
                                     int totalTagihanBersih, int uangBayar, int uangKembalian)
    {
        Console.Write("\n");
        cetakGarisPemisah('=', 80);
        Console.Write("                          NOTA RESMI STRUK BELANJA                              \n");
        Console.Write("                            WARUNG MAKMUR JAYA                                  \n");
        Console.Write("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n");
        cetakGarisPemisah('-', 80);
        Console.Write(formatKolomKiri("Waktu Transaksi", 20) + ": " + waktuTransaksi + " WIB\n");
        Console.Write(formatKolomKiri("No. Pelanggan", 20)   + ": #" + noPelanggan + "\n");
        Console.Write(formatKolomKiri("No. Transaksi", 20)   + ": " + formatKodeTransaksi(noPelanggan) + "\n");
        Console.Write(formatKolomKiri("Kasir Bertugas", 20)  + ": " + namaMahasiswa + "\n");
        cetakGarisPemisah('-', 80);
        Console.Write("Rincian Belanja:\n");

        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            int idx = keranjangIndeks[i];
            string detailQtyHarga = "   " + keranjangQty[i] + " x " + formatRupiah(harga[idx]);
            Console.Write((i + 1) + ". " + nama[idx] + "\n");
            Console.Write(formatKolomKiri(detailQtyHarga, 41) + "= " + formatRupiah(keranjangSubtotal[i]) + "\n");
        }

        cetakGarisPemisah('-', 80);
        Console.Write(formatKolomKiri("Total Belanja Kotor", 41)   + ": " + formatRupiah(totalTagihanKotor)  + "\n");
        Console.Write(formatKolomKiri("Total Potongan Diskon", 41) + ": " + formatRupiah(nilaiDiskon)        + "\n");
        Console.Write(formatKolomKiri("TOTAL TAGIHAN BERSIH", 41)  + ": " + formatRupiah(totalTagihanBersih) + "\n");
        Console.Write(formatKolomKiri("Uang Tunai Diterima", 41)   + ": " + formatRupiah(uangBayar)          + "\n");
        Console.Write(formatKolomKiri("Uang Kembalian Tunai", 41)  + ": " + formatRupiah(uangKembalian)      + "\n");
        cetakGarisPemisah('=', 80);
        Console.Write("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
        Console.Write("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
        cetakGarisPemisah('=', 80);
    }

    static int layaniTransaksiPelanggan(int noPelanggan, string[] kode, string[] nama, string[] kategori, int[] harga, int[] stok, int jumlahMaster)
    {
        Console.Write("\n");
        cetakGarisPemisah('=', 80);
        Console.Write("                SESI TRANSAKSI KASIR - PELANGGAN #" + noPelanggan + "\n");
        cetakGarisPemisah('=', 80);

        const int MAX_KERANJANG = 50;
        int[] keranjangIndeks = new int[MAX_KERANJANG];
        int[] keranjangQty = new int[MAX_KERANJANG];
        int[] keranjangSubtotal = new int[MAX_KERANJANG];
        int jumlahItemKeranjang = 0;
        bool isEof;

        while (true)
        {
            tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

            int pilihanNomor;
            Console.Write("\n>>> Masukkan Nomor Produk Pilihan (1-" + jumlahMaster + ", atau 0 untuk Selesai Belanja): ");
            if (!bacaAngkaDariStdin(out pilihanNomor, out isEof))
            {
                if (isEof) return 0;
                Console.Write("[PERINGATAN] Masukan harus berupa angka numerik!\n");
                continue;
            }

            if (!isNomorProdukValid(pilihanNomor, jumlahMaster))
            {
                Console.Write("[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.\n");
                continue;
            }

            if (pilihanNomor == 0)
            {
                if (jumlahItemKeranjang == 0)
                {
                    Console.Write("[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.\n");
                    continue;
                }
                break;
            }

            int idxBarang = pilihanNomor - 1;
            Console.Write("    Nama Barang Dipilih : " + nama[idxBarang] + "\n");
            Console.Write("    Harga Satuan        : " + formatRupiah(harga[idxBarang]) + "\n");
            Console.Write("    Stok Tersedia       : " + stok[idxBarang] + " unit\n");

            if (stok[idxBarang] <= 0)
            {
                Console.Write("[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.\n");
                continue;
            }

            int qtyBeli;
            while (true)
            {
                Console.Write(">>> Masukkan Jumlah Kuantitas Beli: ");
                if (!bacaAngkaDariStdin(out qtyBeli, out isEof))
                {
                    if (isEof) return 0;
                    Console.Write("[PERINGATAN] Kuantitas harus berupa angka numerik positif!\n");
                    continue;
                }

                if (qtyBeli <= 0)
                {
                    Console.Write("[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.\n");
                    continue;
                }
                if (!isStokCukup(stok[idxBarang], qtyBeli))
                {
                    Console.Write("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " + stok[idxBarang] + " unit. Silakan ulangi.\n");
                    continue;
                }
                break;
            }

            keranjangIndeks[jumlahItemKeranjang]   = idxBarang;
            keranjangQty[jumlahItemKeranjang]      = qtyBeli;
            keranjangSubtotal[jumlahItemKeranjang] = hitungSubtotal(harga[idxBarang], qtyBeli);
            jumlahItemKeranjang++;

            Console.Write("    [OK] " + qtyBeli + " unit " + nama[idxBarang] + " berhasil dimasukkan ke keranjang.\n");
        }

        int totalTagihanKotor = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            totalTagihanKotor += keranjangSubtotal[i];
        }
        int nilaiDiskon = 0;
        int totalTagihanBersih = totalTagihanKotor - nilaiDiskon;

        Console.Write("\n");
        cetakGarisPemisah('-', 80);
        Console.Write("                    TOTAL TAGIHAN PEMBELIAN: " + formatRupiah(totalTagihanBersih) + "\n");
        cetakGarisPemisah('-', 80);

        int uangBayar;
        do
        {
            Console.Write(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ");
            if (!bacaAngkaDariStdin(out uangBayar, out isEof))
            {
                if (isEof) return 0;
                Console.Write("[PERINGATAN] Masukan nominal pembayaran harus berupa angka!\n");
                uangBayar = 0;
                continue;
            }

            if (isUangKurang(totalTagihanBersih, uangBayar))
            {
                int selisihKurang = totalTagihanBersih - uangBayar;
                Console.Write("[PERINGATAN] Uang pembayaran tidak mencukupi!\n");
                Console.Write("Kekurangan Uang : " + formatRupiah(selisihKurang) + ". Silakan masukkan nominal yang cukup.\n");
            }
        } while (isUangKurang(totalTagihanBersih, uangBayar));

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
        kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

        string waktuTransaksi = dapatkanWaktuSistem();
        cetakStrukKeTerminal(noPelanggan, waktuTransaksi, nama, harga, keranjangIndeks, keranjangQty,
                             keranjangSubtotal, jumlahItemKeranjang, totalTagihanKotor, nilaiDiskon,
                             totalTagihanBersih, uangBayar, uangKembalian);

        // Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
        catatRiwayatTransaksiKeCSV("riwayat_transaksi.csv", noPelanggan, waktuTransaksi,
                                   kode, nama, kategori, harga, keranjangIndeks,
                                   keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
                                   totalTagihanBersih, uangBayar, uangKembalian);

        string namaBerkasStruk = buatNamaBerkasStruk(noPelanggan);
        eksporStrukKeBerkas(namaBerkasStruk, noPelanggan, waktuTransaksi, nama, harga,
                            keranjangIndeks, keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
                            totalTagihanKotor, nilaiDiskon, totalTagihanBersih, uangBayar, uangKembalian);

        return totalTagihanBersih;
    }

    // ========================================================================
    // BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ORKESTRATOR TINGKAT TINGGI)
    // ========================================================================

    static void Main()
    {
        const int KAPASITAS_MAX = 50;
        string[] kode = new string[KAPASITAS_MAX];
        string[] nama = new string[KAPASITAS_MAX];
        string[] kategori = new string[KAPASITAS_MAX];
        int[] harga = new int[KAPASITAS_MAX];
        int[] stok = new int[KAPASITAS_MAX];

        tampilkanHeaderProgram();

        int jumlahMaster = muatKatalogDariCSV("katalog_master.csv", kode, nama, kategori, harga, stok, KAPASITAS_MAX);
        if (jumlahMaster <= 0)
        {
            Console.Write("[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!\n");
            tampilkanFooterProgram();
            Environment.Exit(1); // Padanan return 1 di main() C++: hentikan proses CLR dengan exit code 1
        }

        int totalPelanggan = 0;
        int totalOmset = 0;
        do
        {
            totalPelanggan++;
            totalOmset += layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok, jumlahMaster);
        } while (konfirmasiLanjutSesi());

        cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(), kode, nama, stok, jumlahMaster);
        tampilkanFooterProgram();
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - Main() mengalokasikan 5 array paralel berkapasitas 50 produk di heap .NET
 *      lalu memanggil tampilkanHeaderProgram().
 *    - muatKatalogDariCSV("katalog_master.csv", ...) membaca 4 produk contoh
 *      dosen (BRG08, BRG17, BRG01, BRG20). Jika berkas hilang atau kosong,
 *      footer dicetak lalu Environment.Exit(1) mengembalikan exit code 1.
 *    - Loop do-while menjalankan layaniTransaksiPelanggan():
 *      * Menampilkan etalase, memvalidasi menu, stok, kuantitas, dan uang tunai.
 *      * Mengurangi stok di RAM, mencetak struk ke Console, lalu menjalankan
 *        Dual Persistence: append ke 'riwayat_transaksi.csv' dan mengekspor
 *        nota mandiri ke 'struk_TRX261117-00N.txt'.
 *    - Saat kasir tutup shift (0), rekapitulasi dan footer dicetak sebelum
 *      program berakhir dengan kode 0.
 *
 * 2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21 vs C++):
 *    - new UTF8Encoding(false) pada StreamWriter (Anti-BOM!):
 *      Secara default di .NET Framework, Encoding.UTF8 menyisipkan 3 byte BOM
 *      (0xEF 0xBB 0xBF) di awal berkas baru. Itu membuat hasil C# berbeda
 *      dengan baseline C++ (std::ios::binary)! Dengan memakai konstruktor
 *      new System.Text.UTF8Encoding(false), BOM dimatikan sehingga berkas CSV
 *      dan TXT C# identik byte-for-byte dengan C++.
 *    - Console.Write + "\n" vs StreamWriter.WriteLine():
 *      Di Windows, WriteLine() otomatis menulis CRLF ("\r\n"). Untuk menjaga
 *      EOL LF murni ('\n') pada 'riwayat_transaksi.csv' dan 'struk_*.txt',
 *      kita menulis "\n" secara eksplisit lewat berkas.Write(...).
 *    - string.Format("TRX261117-{0:D3}", noTransaksi) vs std::ostringstream:
 *      Format specifier D3 di .NET memformat bilangan bulat menjadi minimal 3
 *      digit berawalan nol secara lokal (1 -> "001") tanpa mencemari state
 *      aliran output seperti sticky manipulator di C++.
 *    - Batasan C# 5 (csc.exe v4.8):
 *      Seluruh interpolasi string, inline out, dan expression body sengaja
 *      dihindari agar kode terkompilasi mulus memakai csc.exe bawaan Windows.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai Encoding.UTF8 (atau tidak menyebut encoding saat append) pada
 *      StreamWriter: memunculkan 3-byte BOM yang merusak kesetaraan byte CSV/TXT.
 *    - Memakai sintaks C# 6+ (seperti $"...", =>, atau out int x) saat
 *      mengompilasi dengan csc.exe v4.8 (C# 5), yang langsung memicu error CS1056.
 *    - Memakai 'return;' di static void Main() saat CSV gagal: exit code tetap 0,
 *      sehingga skrip otomasi mengira program sukses; wajib Environment.Exit(1).
 * ============================================================================
 */
