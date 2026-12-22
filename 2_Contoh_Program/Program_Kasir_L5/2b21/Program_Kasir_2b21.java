/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21 (JAVA)
 * ============================================================================
 * Deskripsi Program:
 * Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
 * Persistence Architecture) berbasis Paradigma Prosedural Modular + Array
 * Paralel (BELUM menggunakan Class OOP untuk domain bisnis).
 *
 * Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
 * 1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
 *    Selain meng-append log transaksi ke 'riwayat_transaksi.csv', setiap sesi
 *    transaksi yang lunas kini otomatis mengekspor nota resmi individual ke
 *    berkas teks terformat 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
 * 2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
 *    Menggunakan String.format("TRX261117-%03d", noTransaksi) sebagai padanan
 *    std::ostringstream + std::setfill('0') + std::setw(3) di C++, sehingga
 *    format nomor transaksi rapi tanpa membocorkan state format ke konsol.
 * 3. Mode Overwrite & EOL Konsisten ('\n' LF murni tanpa BOM):
 *    Memastikan berkas struk baru selalu bersih (menimpa jika ID sama) dan
 *    berkas CSV/TXT identik byte-for-byte dengan baseline C++.
 * 4. Missing Code Method (Aturan 9):
 *    Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
 *    (BRG08, BRG17, BRG01, BRG20) tanpa atribut tambahan mahasiswa.
 * 5. Arsitektur Clean Main (<= 35 baris non-komentar):
 *    Method main() hanya mengorkestrasi alur tingkat tinggi.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File & Class : PascalCase / sesuai nama berkas (Program_Kasir_2b21)
 * - Methods      : camelCase (contoh: eksporStrukKeBerkas, buatNamaBerkasStruk)
 * - Constants    : UPPER_SNAKE_CASE (contoh: KAPASITAS_MAX, MAX_KERANJANG)
 * - Variables    : camelCase (contoh: totalPelanggan, totalOmset, namaBerkas)
 * Standar ini selaras dengan Oracle Java Code Conventions.
 *
 * Klarifikasi Struktur Bahasa vs Paradigma (Aturan 13):
 * Di Java, seluruh kode wajib dibungkus di dalam 'public class Program_Kasir_2b21'
 * karena aturan sintaks compiler javac. Namun, kita BELUM menerapkan PBO murni:
 * semua fungsi dibuat 'static' dan data disimpan memakai array paralel biasa,
 * persis seperti fungsi prosedural bebas di C++!
 *
 * Kompromi Penamaan Konstanta Identitas Template (Aturan 12 vs Aturan 4.3):
 * Khusus 5 konstanta identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 * npmMahasiswa, kelasMahasiswa, versiProgram), gaya camelCase dipertahankan agar
 * seragam lintas 9 bahasa dan mudah diisi mahasiswa di bagian atas berkas.
 * ============================================================================
 */

import java.io.BufferedReader;         // Pustaka pembaca aliran teks terbuffer (padanan ifstream / getline di C++)
import java.io.BufferedWriter;         // Pustaka penulis aliran teks terbuffer (padanan ofstream di C++)
import java.io.File;                   // Pustaka representasi path berkas untuk cek eksistensi (cek file ada/tidak)
import java.io.FileInputStream;        // Pustaka pembuka aliran byte masukan dari berkas disk
import java.io.FileOutputStream;       // Pustaka pembuka aliran byte keluaran ke berkas (mendukung flag append true/false)
import java.io.IOException;            // Pustaka penanganan galat I/O berkas dan terminal
import java.io.InputStreamReader;      // Jembatan konversi aliran byte menjadi karakter teks (untuk System.in & berkas)
import java.io.OutputStreamWriter;     // Jembatan konversi karakter teks menjadi aliran byte dengan encoding UTF-8 eksplisit
import java.nio.charset.StandardCharsets; // Konstanta encoding standar UTF-8 agar bebas masalah charset bawaan Windows

public class Program_Kasir_2b21 {

    // ========================================================================
    // IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    // ========================================================================
    static final String namaPengembang = "Rakhmat Dedi G";
    static final String namaMahasiswa  = "Budi Santoso";
    static final String npmMahasiswa   = "22081010099";
    static final String kelasMahasiswa = "IF-26-PBO";
    static final String versiProgram   = "Versi 2b21";

    // Pembaca stdin global terbuffer (padanan std::cin di C++)
    static final BufferedReader pembacaStdin = new BufferedReader(new InputStreamReader(System.in));
    static String[] bufferTokenInput = new String[0];
    static int indeksTokenInput = 0;

    // ========================================================================
    // BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
    // ========================================================================

    static void cetakGarisPemisah(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        // System.out.print di Java adalah padanan cout << di C++
        System.out.print(sb.toString() + "\n");
    }

    static void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 80);
        System.out.print("     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (" + versiProgram + ")      \n");
        System.out.print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n");
        System.out.print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n");
        cetakGarisPemisah('-', 80);
        System.out.print("   Pengembang : " + namaPengembang + "\n");
        System.out.print("   Mahasiswa  : " + namaMahasiswa + "\n");
        System.out.print("   NPM        : " + npmMahasiswa + "\n");
        System.out.print("   Kelas      : " + kelasMahasiswa + "\n");
        System.out.print("   Versi      : " + versiProgram + "\n");
        cetakGarisPemisah('=', 80);
    }

    static void tampilkanFooterProgram() {
        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI (" + versiProgram + ")     \n");
        System.out.print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n");
        System.out.print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n");
        cetakGarisPemisah('-', 80);
        System.out.print("   Pengembang : " + namaPengembang + "\n");
        System.out.print("   Mahasiswa  : " + namaMahasiswa + "\n");
        System.out.print("   NPM        : " + npmMahasiswa + "\n");
        System.out.print("   Kelas      : " + kelasMahasiswa + "\n");
        System.out.print("   Versi      : " + versiProgram + "\n");
        cetakGarisPemisah('=', 80);
    }

    static String dapatkanWaktuSistem() {
        // Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
        return "17-11-2026 10:30:00";
    }

    static String formatRupiah(int nominal) {
        // Mengubah angka bulat menjadi format mata uang Indonesia bertitik (contoh: 50000 -> "Rp 50.000")
        String strNominal = Integer.toString(nominal);
        int panjang = strNominal.length();
        StringBuilder hasil = new StringBuilder();
        int hitung = 0;

        for (int i = panjang - 1; i >= 0; i--) {
            hasil.insert(0, strNominal.charAt(i));
            hitung++;
            if (hitung % 3 == 0 && i > 0) {
                hasil.insert(0, '.');
            }
        }
        return "Rp " + hasil.toString();
    }

    static String formatKodeTransaksi(int noTransaksi) {
        // String.format("%03d", ...) merakit zero-padding 3 digit secara lokal (padanan ostringstream + setfill('0') + setw(3) di C++)
        return String.format("TRX261117-%03d", noTransaksi);
    }

    static String buatNamaBerkasStruk(int noTransaksi) {
        // Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
        return "struk_" + formatKodeTransaksi(noTransaksi) + ".txt";
    }

    static String formatKolomKiri(String teks, int lebar) {
        // Padanan std::left + std::setw(lebar) di C++: mengisi spasi di kanan tanpa memotong teks jika lebih panjang
        if (teks.length() >= lebar) {
            return teks;
        }
        StringBuilder sb = new StringBuilder(lebar);
        sb.append(teks);
        while (sb.length() < lebar) {
            sb.append(' ');
        }
        return sb.toString();
    }

    static String formatKolomKanan(String teks, int lebar) {
        // Padanan std::right + std::setw(lebar) di C++: mengisi spasi di kiri agar rata kanan
        if (teks.length() >= lebar) {
            return teks;
        }
        StringBuilder sb = new StringBuilder(lebar);
        while (sb.length() < lebar - teks.length()) {
            sb.append(' ');
        }
        sb.append(teks);
        return sb.toString();
    }

    static Integer bacaAngkaDariStdin(boolean[] statusEof) {
        // Membaca token angka layaknya cin >> di C++: melewati baris kosong, mendeteksi EOF, dan membuang sisa baris jika invalid
        statusEof[0] = false;
        try {
            while (indeksTokenInput >= bufferTokenInput.length) {
                String baris = pembacaStdin.readLine();
                if (baris == null) {
                    statusEof[0] = true;
                    return null;
                }
                String bersih = baris.trim();
                if (!bersih.isEmpty()) {
                    bufferTokenInput = bersih.split("\\s+");
                    indeksTokenInput = 0;
                }
            }
            String token = bufferTokenInput[indeksTokenInput++];
            return Integer.valueOf(Integer.parseInt(token));
        } catch (NumberFormatException e) {
            // Buang sisa token pada baris yang sama, meniru cin.clear() + getline(cin, junk) di C++
            indeksTokenInput = bufferTokenInput.length;
            return null;
        } catch (IOException e) {
            statusEof[0] = true;
            return null;
        }
    }

    // ========================================================================
    // BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT - INGESTI)
    // ========================================================================

    static int muatKatalogDariCSV(String namaBerkas, String[] kode, String[] nama, String[] kategori, int[] harga, int[] stok, int kapasitasMaksimal) {
        System.out.print("[INFO SISTEM] Membuka berkas master: " + namaBerkas + " ...\n");

        File fileMaster = new File(namaBerkas);
        if (!fileMaster.exists() || !fileMaster.isFile()) {
            System.out.print("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }

        // try-with-resources otomatis memanggil close() saat blok selesai (anti lupa close seperti di C++)
        try (BufferedReader berkas = new BufferedReader(new InputStreamReader(new FileInputStream(fileMaster), StandardCharsets.UTF_8))) {
            String baris = berkas.readLine();
            if (baris == null) {
                System.out.print("[PERINGATAN] Berkas master kosong tanpa konten!\n");
                return 0;
            }

            int jumlah = 0;
            while ((baris = berkas.readLine()) != null && jumlah < kapasitasMaksimal) {
                String barisBersih = baris.trim();
                if (barisBersih.isEmpty()) continue;

                // Memecah satu baris CSV per koma (padanan stringstream + getline(ss, token, ',') di C++)
                String[] kolom = barisBersih.split(",", -1);
                if (kolom.length >= 5) {
                    kode[jumlah]     = kolom[0].trim();
                    nama[jumlah]     = kolom[1].trim();
                    kategori[jumlah] = kolom[2].trim();
                    harga[jumlah]    = Integer.parseInt(kolom[3].trim());
                    stok[jumlah]     = Integer.parseInt(kolom[4].trim());
                    jumlah++;
                }
            }

            System.out.print("[INFO SISTEM] Berhasil memuat " + jumlah + " produk aktif ke dalam memori kerja (RAM).\n");
            return jumlah;
        } catch (IOException | NumberFormatException e) {
            System.out.print("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }
    }

    // ========================================================================
    // BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
    // ========================================================================

    static void catatRiwayatTransaksiKeCSV(String namaBerkas, int noTransaksi, String waktu,
                                           String[] kode, String[] nama, String[] kategori,
                                           int[] harga, int[] keranjangIndeks, int[] keranjangQty,
                                           int[] keranjangSubtotal, int jumlahItem, int totalTagihan,
                                           int uangBayar, int kembalian) {
        // Cek apakah berkas log sudah ada agar header CSV tidak tertulis ganda
        boolean berkasSudahAda = new File(namaBerkas).exists();

        // Parameter true pada FileOutputStream(namaBerkas, true) adalah padanan std::ios::app di C++; tulis "\n" eksplisit agar LF murni
        try (BufferedWriter berkas = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(namaBerkas, true), StandardCharsets.UTF_8))) {
            if (!berkasSudahAda) {
                berkas.write("no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n");
            }

            for (int i = 0; i < jumlahItem; i++) {
                int idx = keranjangIndeks[i];
                berkas.write(noTransaksi + ","
                        + waktu + ","
                        + kode[idx] + ","
                        + nama[idx] + ","
                        + kategori[idx] + ","
                        + keranjangQty[i] + ","
                        + harga[idx] + ","
                        + keranjangSubtotal[i] + ","
                        + totalTagihan + ","
                        + uangBayar + ","
                        + kembalian + "\n");
            }
            berkas.flush();
            System.out.print("[INFO SISTEM] Riwayat transaksi #" + noTransaksi + " berhasil disimpan permanen ke berkas '" + namaBerkas + "'.\n");
        } catch (IOException e) {
            System.out.print("[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '" + namaBerkas + "' untuk penulisan!\n");
        }
    }

    static void eksporStrukKeBerkas(String namaBerkasStruk, int noTransaksi, String waktuTransaksi,
                                    String[] nama, int[] harga,
                                    int[] keranjangIndeks, int[] keranjangQty,
                                    int[] keranjangSubtotal, int jumlahItemKeranjang,
                                    int totalKotor, int diskon, int totalBersih, int uangBayar, int kembalian) {
        // FileOutputStream(..., false) menimpa file bersih (padanan std::ios::trunc | std::ios::binary di C++)
        try (BufferedWriter berkas = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(namaBerkasStruk, false), StandardCharsets.UTF_8))) {
            String kodeTransaksi = formatKodeTransaksi(noTransaksi);

            berkas.write("================================================================================\n");
            berkas.write("                          NOTA RESMI STRUK BELANJA                              \n");
            berkas.write("                            WARUNG MAKMUR JAYA                                  \n");
            berkas.write("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n");
            berkas.write("--------------------------------------------------------------------------------\n");
            berkas.write(formatKolomKiri("Waktu Transaksi", 20) + ": " + waktuTransaksi + " WIB\n");
            berkas.write(formatKolomKiri("No. Transaksi", 20)   + ": " + kodeTransaksi + "\n");
            berkas.write(formatKolomKiri("Kasir Bertugas", 20)  + ": " + namaMahasiswa + " (" + kelasMahasiswa + ")\n");
            berkas.write("--------------------------------------------------------------------------------\n");
            berkas.write("Rincian Belanja:\n");

            for (int i = 0; i < jumlahItemKeranjang; i++) {
                int idx = keranjangIndeks[i];
                String detailQtyHarga = "   " + keranjangQty[i] + " x " + formatRupiah(harga[idx]);
                berkas.write((i + 1) + ". " + nama[idx] + "\n");
                berkas.write(formatKolomKiri(detailQtyHarga, 41) + "= " + formatRupiah(keranjangSubtotal[i]) + "\n");
            }

            berkas.write("--------------------------------------------------------------------------------\n");
            berkas.write(formatKolomKiri("Total Belanja Kotor", 41)   + ": " + formatRupiah(totalKotor)  + "\n");
            berkas.write(formatKolomKiri("Total Potongan Diskon", 41) + ": " + formatRupiah(diskon)      + "\n");
            berkas.write(formatKolomKiri("TOTAL TAGIHAN BERSIH", 41)  + ": " + formatRupiah(totalBersih) + "\n");
            berkas.write(formatKolomKiri("Uang Tunai Diterima", 41)   + ": " + formatRupiah(uangBayar)   + "\n");
            berkas.write(formatKolomKiri("Uang Kembalian Tunai", 41)  + ": " + formatRupiah(kembalian)   + "\n");
            berkas.write("================================================================================\n");
            berkas.write("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
            berkas.write("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
            berkas.write("   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
            berkas.write("================================================================================\n");

            berkas.flush();
            System.out.print("[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '" + namaBerkasStruk + "'.\n");
        } catch (IOException e) {
            System.out.print("[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '" + namaBerkasStruk + "'!\n");
        }
    }

    // ========================================================================
    // BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
    // ========================================================================

    static void tampilkanEtalase(String[] kode, String[] nama, String[] kategori, int[] harga, int[] stok, int jumlahProduk) {
        System.out.print("\n");
        cetakGarisPemisah('-', 80);
        System.out.print("                     KATALOG ETALASE PRODUK TOKO AKTIF                          \n");
        cetakGarisPemisah('-', 80);
        System.out.print(formatKolomKiri("No", 5)
                + formatKolomKiri("Kode", 7)
                + formatKolomKiri("Nama Produk", 32)
                + formatKolomKiri("Kategori", 15)
                + formatKolomKiri("Stok", 7)
                + formatKolomKanan("Harga Satuan", 14) + "\n");
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahProduk; i++) {
            // Mengatur lebar kolom agar simetris persis dengan setw() pada C++
            System.out.print(formatKolomKiri(Integer.toString(i + 1), 5)
                    + formatKolomKiri(kode[i], 7)
                    + formatKolomKiri(nama[i], 32)
                    + formatKolomKiri(kategori[i], 15)
                    + formatKolomKiri(Integer.toString(stok[i]), 7)
                    + formatKolomKanan(formatRupiah(harga[i]), 14) + "\n");
        }
        cetakGarisPemisah('-', 80);
    }

    static boolean isNomorProdukValid(int nomorPilihan, int jumlahProduk) {
        return nomorPilihan >= 0 && nomorPilihan <= jumlahProduk;
    }

    static boolean isStokCukup(int stokTersedia, int kuantitasBeli) {
        return kuantitasBeli <= stokTersedia;
    }

    static boolean isUangKurang(int totalTagihan, int uangBayar) {
        return uangBayar < totalTagihan;
    }

    static boolean isKonfirmasiValid(int inputPilihan) {
        return inputPilihan == 0 || inputPilihan == 1;
    }

    static int hitungSubtotal(int hargaSatuan, int kuantitas) {
        return hargaSatuan * kuantitas;
    }

    static int hitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    static void kurangiStokMaster(int[] stok, int[] keranjangIndeks, int[] keranjangQty, int jumlahItemKeranjang) {
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndeks[i];
            stok[idx] -= keranjangQty[i];
        }
    }

    static boolean konfirmasiLanjutSesi() {
        boolean[] eof = new boolean[1];
        while (true) {
            System.out.print("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ");
            Integer inputLanjut = bacaAngkaDariStdin(eof);
            if (eof[0]) return false;
            if (inputLanjut == null) {
                System.out.print("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.\n");
                continue;
            }
            if (isKonfirmasiValid(inputLanjut.intValue())) {
                return inputLanjut.intValue() == 1;
            }
            System.out.print("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).\n");
        }
    }

    // ========================================================================
    // BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
    // ========================================================================

    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, String waktuPenutupan,
                                         String[] kode, String[] nama, int[] stok, int jumlahProduk) {
        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        \n");
        cetakGarisPemisah('=', 80);
        System.out.print(formatKolomKiri("Waktu Penutupan Kasir", 35)    + ": " + waktuPenutupan + " WIB\n");
        System.out.print(formatKolomKiri("Total Pelanggan Dilayani", 35) + ": " + totalPelanggan + " Orang\n");
        System.out.print(formatKolomKiri("Total Omset Penjualan", 35)    + ": " + formatRupiah(totalOmset) + "\n");

        int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;
        System.out.print(formatKolomKiri("Rata-rata Transaksi", 35)      + ": " + formatRupiah(rataRata) + "\n");

        System.out.print("\n");
        cetakGarisPemisah('-', 80);
        System.out.print("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  \n");
        cetakGarisPemisah('-', 80);
        System.out.print(formatKolomKiri("No", 5)
                + formatKolomKiri("Kode", 7)
                + formatKolomKiri("Nama Produk", 35)
                + formatKolomKiri("Sisa Stok", 13)
                + formatKolomKiri("Status Gudang", 20) + "\n");
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahProduk; i++) {
            String status = (stok[i] <= 10) ? "STOK KRITIS!" : "Stok Aman";
            System.out.print(formatKolomKiri(Integer.toString(i + 1), 5)
                    + formatKolomKiri(kode[i], 7)
                    + formatKolomKiri(nama[i], 35)
                    + formatKolomKiri(stok[i] + " unit", 13)
                    + formatKolomKiri(status, 20) + "\n");
        }
        cetakGarisPemisah('-', 80);
        System.out.print("Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.\n");
        cetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER)
    // ========================================================================

    static void cetakStrukKeTerminal(int noPelanggan, String waktuTransaksi, String[] nama, int[] harga,
                                     int[] keranjangIndeks, int[] keranjangQty, int[] keranjangSubtotal,
                                     int jumlahItemKeranjang, int totalTagihanKotor, int nilaiDiskon,
                                     int totalTagihanBersih, int uangBayar, int uangKembalian) {
        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("                          NOTA RESMI STRUK BELANJA                              \n");
        System.out.print("                            WARUNG MAKMUR JAYA                                  \n");
        System.out.print("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n");
        cetakGarisPemisah('-', 80);
        System.out.print(formatKolomKiri("Waktu Transaksi", 20) + ": " + waktuTransaksi + " WIB\n");
        System.out.print(formatKolomKiri("No. Pelanggan", 20)   + ": #" + noPelanggan + "\n");
        System.out.print(formatKolomKiri("No. Transaksi", 20)   + ": " + formatKodeTransaksi(noPelanggan) + "\n");
        System.out.print(formatKolomKiri("Kasir Bertugas", 20)  + ": " + namaMahasiswa + "\n");
        cetakGarisPemisah('-', 80);
        System.out.print("Rincian Belanja:\n");

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndeks[i];
            String detailQtyHarga = "   " + keranjangQty[i] + " x " + formatRupiah(harga[idx]);
            System.out.print((i + 1) + ". " + nama[idx] + "\n");
            System.out.print(formatKolomKiri(detailQtyHarga, 41) + "= " + formatRupiah(keranjangSubtotal[i]) + "\n");
        }

        cetakGarisPemisah('-', 80);
        System.out.print(formatKolomKiri("Total Belanja Kotor", 41)   + ": " + formatRupiah(totalTagihanKotor)  + "\n");
        System.out.print(formatKolomKiri("Total Potongan Diskon", 41) + ": " + formatRupiah(nilaiDiskon)        + "\n");
        System.out.print(formatKolomKiri("TOTAL TAGIHAN BERSIH", 41)  + ": " + formatRupiah(totalTagihanBersih) + "\n");
        System.out.print(formatKolomKiri("Uang Tunai Diterima", 41)   + ": " + formatRupiah(uangBayar)          + "\n");
        System.out.print(formatKolomKiri("Uang Kembalian Tunai", 41)  + ": " + formatRupiah(uangKembalian)      + "\n");
        cetakGarisPemisah('=', 80);
        System.out.print("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
        System.out.print("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
        cetakGarisPemisah('=', 80);
    }

    static int layaniTransaksiPelanggan(int noPelanggan, String[] kode, String[] nama, String[] kategori, int[] harga, int[] stok, int jumlahMaster) {
        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("                SESI TRANSAKSI KASIR - PELANGGAN #" + noPelanggan + "\n");
        cetakGarisPemisah('=', 80);

        final int MAX_KERANJANG = 50;
        int[] keranjangIndeks = new int[MAX_KERANJANG];
        int[] keranjangQty = new int[MAX_KERANJANG];
        int[] keranjangSubtotal = new int[MAX_KERANJANG];
        int jumlahItemKeranjang = 0;
        boolean[] eof = new boolean[1];

        while (true) {
            tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

            System.out.print("\n>>> Masukkan Nomor Produk Pilihan (1-" + jumlahMaster + ", atau 0 untuk Selesai Belanja): ");
            Integer inputPilihan = bacaAngkaDariStdin(eof);
            if (eof[0]) return 0;
            if (inputPilihan == null) {
                System.out.print("[PERINGATAN] Masukan harus berupa angka numerik!\n");
                continue;
            }
            int pilihanNomor = inputPilihan.intValue();

            if (!isNomorProdukValid(pilihanNomor, jumlahMaster)) {
                System.out.print("[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.\n");
                continue;
            }

            if (pilihanNomor == 0) {
                if (jumlahItemKeranjang == 0) {
                    System.out.print("[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.\n");
                    continue;
                }
                break;
            }

            int idxBarang = pilihanNomor - 1;
            System.out.print("    Nama Barang Dipilih : " + nama[idxBarang] + "\n");
            System.out.print("    Harga Satuan        : " + formatRupiah(harga[idxBarang]) + "\n");
            System.out.print("    Stok Tersedia       : " + stok[idxBarang] + " unit\n");

            if (stok[idxBarang] <= 0) {
                System.out.print("[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.\n");
                continue;
            }

            int qtyBeli;
            while (true) {
                System.out.print(">>> Masukkan Jumlah Kuantitas Beli: ");
                Integer inputQty = bacaAngkaDariStdin(eof);
                if (eof[0]) return 0;
                if (inputQty == null) {
                    System.out.print("[PERINGATAN] Kuantitas harus berupa angka numerik positif!\n");
                    continue;
                }
                qtyBeli = inputQty.intValue();

                if (qtyBeli <= 0) {
                    System.out.print("[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.\n");
                    continue;
                }
                if (!isStokCukup(stok[idxBarang], qtyBeli)) {
                    System.out.print("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " + stok[idxBarang] + " unit. Silakan ulangi.\n");
                    continue;
                }
                break;
            }

            keranjangIndeks[jumlahItemKeranjang]   = idxBarang;
            keranjangQty[jumlahItemKeranjang]      = qtyBeli;
            keranjangSubtotal[jumlahItemKeranjang] = hitungSubtotal(harga[idxBarang], qtyBeli);
            jumlahItemKeranjang++;

            System.out.print("    [OK] " + qtyBeli + " unit " + nama[idxBarang] + " berhasil dimasukkan ke keranjang.\n");
        }

        int totalTagihanKotor = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            totalTagihanKotor += keranjangSubtotal[i];
        }
        int nilaiDiskon = 0;
        int totalTagihanBersih = totalTagihanKotor - nilaiDiskon;

        System.out.print("\n");
        cetakGarisPemisah('-', 80);
        System.out.print("                    TOTAL TAGIHAN PEMBELIAN: " + formatRupiah(totalTagihanBersih) + "\n");
        cetakGarisPemisah('-', 80);

        int uangBayar;
        do {
            System.out.print(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ");
            Integer inputBayar = bacaAngkaDariStdin(eof);
            if (eof[0]) return 0;
            if (inputBayar == null) {
                System.out.print("[PERINGATAN] Masukan nominal pembayaran harus berupa angka!\n");
                uangBayar = 0;
                continue;
            }
            uangBayar = inputBayar.intValue();

            if (isUangKurang(totalTagihanBersih, uangBayar)) {
                int selisihKurang = totalTagihanBersih - uangBayar;
                System.out.print("[PERINGATAN] Uang pembayaran tidak mencukupi!\n");
                System.out.print("Kekurangan Uang : " + formatRupiah(selisihKurang) + ". Silakan masukkan nominal yang cukup.\n");
            }
        } while (isUangKurang(totalTagihanBersih, uangBayar));

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
        kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

        String waktuTransaksi = dapatkanWaktuSistem();
        cetakStrukKeTerminal(noPelanggan, waktuTransaksi, nama, harga, keranjangIndeks, keranjangQty,
                keranjangSubtotal, jumlahItemKeranjang, totalTagihanKotor, nilaiDiskon,
                totalTagihanBersih, uangBayar, uangKembalian);

        // Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
        catatRiwayatTransaksiKeCSV("riwayat_transaksi.csv", noPelanggan, waktuTransaksi,
                kode, nama, kategori, harga, keranjangIndeks,
                keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
                totalTagihanBersih, uangBayar, uangKembalian);

        String namaBerkasStruk = buatNamaBerkasStruk(noPelanggan);
        eksporStrukKeBerkas(namaBerkasStruk, noPelanggan, waktuTransaksi, nama, harga,
                keranjangIndeks, keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
                totalTagihanKotor, nilaiDiskon, totalTagihanBersih, uangBayar, uangKembalian);

        return totalTagihanBersih;
    }

    // ========================================================================
    // BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ORKESTRATOR TINGKAT TINGGI)
    // ========================================================================

    public static void main(String[] args) {
        final int KAPASITAS_MAX = 50;
        String[] kode = new String[KAPASITAS_MAX];
        String[] nama = new String[KAPASITAS_MAX];
        String[] kategori = new String[KAPASITAS_MAX];
        int[] harga = new int[KAPASITAS_MAX];
        int[] stok = new int[KAPASITAS_MAX];

        tampilkanHeaderProgram();

        int jumlahMaster = muatKatalogDariCSV("katalog_master.csv", kode, nama, kategori, harga, stok, KAPASITAS_MAX);
        if (jumlahMaster <= 0) {
            System.out.print("[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!\n");
            tampilkanFooterProgram();
            System.exit(1); // Padanan return 1 di main() C++: hentikan JVM dengan exit code error 1
        }

        int totalPelanggan = 0;
        int totalOmset = 0;
        do {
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
 *    - main() mengalokasikan 5 array paralel berkapasitas 50 produk di heap JVM
 *      lalu mencetak header identitas program.
 *    - muatKatalogDariCSV("katalog_master.csv", ...) membaca 4 produk contoh
 *      dosen (BRG08, BRG17, BRG01, BRG20). Jika berkas hilang atau kosong,
 *      footer dicetak lalu System.exit(1) mengembalikan exit code 1 ke OS.
 *    - Loop sesi kasir (do-while) memanggil layaniTransaksiPelanggan():
 *      * Menampilkan etalase, memvalidasi nomor menu, stok, dan kuantitas.
 *      * Menjaga pembayaran tunai sampai lunas, mengurangi stok RAM, lalu
 *        mencetak struk ke terminal.
 *      * Menjalankan Dual Persistence: append baris item ke
 *        'riwayat_transaksi.csv' dan mengekspor nota mandiri ke berkas
 *        'struk_TRX261117-00N.txt'.
 *    - Saat kasir memilih tutup shift (0), cetakLaporanRekapitulasi() dan
 *      tampilkanFooterProgram() dicetak sebelum program selesai normal (kode 0).
 *
 * 2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21 vs C++):
 *    - String.format("TRX261117-%03d", noTransaksi) vs std::ostringstream:
 *      Analogi simpelnya, String.format itu seperti cetakan kue presisi. Di C++,
 *      kita harus menyiapkan std::ostringstream lokal agar std::setfill('0')
 *      tidak bocor ke cout. Di Java, String.format() murni membuat String baru
 *      di memori tanpa memodifikasi state System.out sama sekali!
 *    - FileOutputStream(nama, append) + OutputStreamWriter(..., StandardCharsets.UTF_8):
 *      * append = true setara dengan std::ios::app di C++ untuk 'riwayat_transaksi.csv'.
 *      * append = false setara dengan std::ios::trunc di C++ untuk 'struk_TRX*.txt'.
 *      * Kenapa tidak memakai PrintWriter.println() atau BufferedWriter.newLine()?
 *        Karena di Windows, println()/newLine() menulis '\r\n' (CRLF), sedangkan
 *        baseline C++ memakai std::ios::binary agar EOL tetap '\n' (LF) murni!
 *        Dengan menulis "\n" secara eksplisit ke BufferedWriter UTF-8, berkas
 *        output Java dijamin 100% identik byte-for-byte dengan C++.
 *    - try-with-resources vs berkas.close() manual di C++:
 *      Blok try (BufferedWriter berkas = ...) otomatis memanggil close() meski
 *      terjadi exception di tengah jalan, menghindari kebocoran file handle.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai FileWriter default tanpa StandardCharsets.UTF_8 atau memakai
 *      newLine() di Windows: menyebabkan perbedaan EOL (CRLF vs LF) dan charset.
 *    - Jebakan Scanner.nextInt() + Scanner.nextLine(): sisa karakter '\n' di
 *      buffer sering membuat input berikutnya langsung terlewati; pembacaan
 *      token berbasis BufferedReader menghindarkan bug tersebut.
 *    - Memanggil main() untuk berhenti dengan 'return;' saat file CSV gagal:
 *      return di void main() Java selalu menghasilkan exit code 0, bukan 1!
 *      Untuk melaporkan kegagalan ke sistem operasi/QA, wajib System.exit(1).
 * ============================================================================
 */
