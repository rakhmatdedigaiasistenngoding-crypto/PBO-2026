/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
 * Bahasa       : Java (OpenJDK 21 / Enterprise Backend & Desktop POS)
 * Paradigma    : Prosedural Modular + Array Paralel (BELUM menggunakan Class OOP)
 * Target UI    : JavaFX (Aplikasi Desktop POS Enterprise Lintas Platform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
 * Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
 * kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
 * pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
 * 1. Persistensi Transaksi (Append Mode File I/O):
 *    Setiap transaksi sah yang sudah lunas langsung ditulis ke akhir berkas
 *    'riwayat_transaksi.csv' melalui prosedur 'catatRiwayatTransaksiKeCSV()'
 *    memakai 'FileOutputStream(namaBerkas, true)' (mode append, tanpa menimpa data lama).
 * 2. Auto-Header CSV Generation:
 *    Program mengecek apakah 'riwayat_transaksi.csv' sudah ada dan berukuran > 0 byte.
 *    Jika belum ada atau masih kosong, baris header 11 kolom otomatis ditulis
 *    di awal berkas; jika sudah ada, baris transaksi baru langsung disambung.
 * 3. Itemized Transaction Log (11 Kolom Baseline):
 *    Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
 *    dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
 *    qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
 * 4. Defensive Input & File Guarding:
 *    Melindungi program dari berkas katalog hilang/kosong (System.exit(1)), pilihan
 *    menu tidak valid, checkout keranjang kosong, kuantitas <= 0, overstock,
 *    serta uang tunai kurang bayar.
 * 5. Clean Main Architecture:
 *    Method 'main()' tetap super ramping (<= 35 baris kode non-komentar) sebagai
 *    orkestrator alur tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (ORACLE JAVA CODE CONVENTIONS - ATURAN 4.3):
 * - Naming Conventions:
 *   * PascalCase       : digunakan untuk nama Class ('Program_Kasir_2b20').
 *   * camelCase        : digunakan untuk nama method/fungsi dan variabel lokal
 *                        (contoh: 'muatKatalogDariCSV', 'totalTagihanBersih').
 *   * UPPER_SNAKE_CASE : digunakan untuk konstanta 'static final'
 *                        (contoh: 'KAPASITAS_MAX', 'KAPASITAS_KERANJANG').
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima variabel template identitas di 'main()' memakai gaya camelCase
 *   ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') agar konsisten dengan kontrak watermark Aturan 12.
 *
 * JEMBATAN TRANSISI KOMPARASI C++ & PARADIGMA PBO (ATURAN 13):
 * - Di C++, kalian bisa menulis fungsi 'main()' langsung di luar class. Di Java,
 *   aturan sintaks MEMAKSA seluruh kode dibungkus di dalam 'public class ...'.
 *   Namun secara paradigma, versi ini masih murni PROSEDURAL MODULAR karena semua
 *   prosedur berstatus 'static' dan data masih disimpan terpisah di array paralel
 *   (belum dibungkus menjadi objek/entitas OOP seperti di Seri 3a nanti).
 * - 'System.out.print(...)' adalah padanan 'cout << ...' di C++ (dipakai dengan
 *   akhiran "\n" agar EOL identik LF lintas OS, bukan CRLF milik println Windows).
 *
 * METODE EVALUASI MISSING CODE (ATURAN 9):
 * - Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
 *   (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
 * - Mahasiswa bertugas memperluas katalog menjadi 10 item acak beserta kolom
 *   satuan, menambahkan fitur void item/diskon/audit stok kritis, serta
 *   membuat prosedur pencatatan riwayat 12 kolom berakhiran NPM masing-masing.
 * ============================================================================
 */

import java.io.BufferedReader;     // Pembaca teks per baris dari berkas secara efisien (padanan ifstream C++)
import java.io.BufferedWriter;     // Penulis teks terbuffer ke disk (padanan ofstream C++)
import java.io.File;               // Representasi metadata berkas untuk cek eksistensi & ukuran byte
import java.io.FileInputStream;    // Stream byte mentah untuk membaca berkas katalog UTF-8
import java.io.FileOutputStream;   // Stream byte mentah dengan flag append 'true' (padanan std::ios::app C++)
import java.io.IOException;        // Penanganan error operasi disk saat membaca/menulis berkas
import java.io.InputStreamReader;  // Jembatan konversi byte ke karakter UTF-8 saat baca berkas
import java.io.OutputStreamWriter; // Jembatan konversi karakter ke byte UTF-8 tanpa BOM saat tulis CSV
import java.nio.charset.StandardCharsets; // Konstanta charset UTF-8 standar lintas platform
import java.util.Scanner;          // Pembaca input terminal stdin (padanan std::cin C++)

public class Program_Kasir_2b20 {

    // Scanner tunggal untuk membaca stdin agar stream input tidak terputus di tengah eksekusi.
    private static final Scanner INPUT_SCANNER = new Scanner(System.in);
    private static boolean eofTercapai = false;

    // ========================================================================
    // BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
    // ========================================================================

    // Mencetak garis pembatas terminal secara rapi agar tampilan struk dan tabel simetris.
    static void cetakGarisPemisah(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        sb.append('\n');
        // System.out.print() adalah padanan 'cout <<' di C++ dengan kontrol penuh EOL '\n'.
        System.out.print(sb.toString());
    }

    // Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah Indonesia (contoh: 61500 -> "61.500").
    static String formatRupiah(int nominal) {
        if (nominal == 0) {
            return "0";
        }
        boolean negatif = (nominal < 0);
        long nilai = negatif ? -((long) nominal) : (long) nominal;
        String digit = Long.toString(nilai);
        StringBuilder hasil = new StringBuilder();
        int hitung = 0;

        // Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
        for (int i = digit.length() - 1; i >= 0; i--) {
            if (hitung > 0 && hitung % 3 == 0) {
                hasil.append('.');
            }
            hasil.append(digit.charAt(i));
            hitung++;
        }
        hasil.reverse();
        return negatif ? ("-" + hasil.toString()) : hasil.toString();
    }

    // Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
    static void tampilkanHeaderProgram(String namaPengembang, String namaMahasiswa,
                                       String npmMahasiswa, String kelasMahasiswa,
                                       String versiProgram) {
        cetakGarisPemisah('=', 80);
        System.out.print("         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (" + versiProgram + ")\n");
        System.out.print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n");
        System.out.print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
        cetakGarisPemisah('-', 80);
        System.out.print("   Pengembang : " + namaPengembang + "\n");
        System.out.print("   Mahasiswa  : " + namaMahasiswa + "\n");
        System.out.print("   NPM        : " + npmMahasiswa + "\n");
        System.out.print("   Kelas      : " + kelasMahasiswa + "\n");
        System.out.print("   Versi      : " + versiProgram + "\n");
        cetakGarisPemisah('=', 80);
    }

    // Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
    static void tampilkanFooterProgram(String namaPengembang, String namaMahasiswa,
                                       String npmMahasiswa, String kelasMahasiswa,
                                       String versiProgram) {
        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI\n");
        System.out.print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n");
        System.out.print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
        cetakGarisPemisah('-', 80);
        System.out.print("   Pengembang : " + namaPengembang + "\n");
        System.out.print("   Mahasiswa  : " + namaMahasiswa + "\n");
        System.out.print("   NPM        : " + npmMahasiswa + "\n");
        System.out.print("   Kelas      : " + kelasMahasiswa + "\n");
        System.out.print("   Versi      : " + versiProgram + "\n");
        cetakGarisPemisah('=', 80);
    }

    // Menampilkan tabel katalog etalase aktif dari array paralel di RAM (tanpa kolom satuan sesuai Missing Code).
    static void tampilkanEtalase(String[] kode, String[] nama, String[] kategori,
                                 int[] harga, int[] stok, int jumlahMaster) {
        System.out.print("\n");
        cetakGarisPemisah('-', 80);
        System.out.print("                     KATALOG ETALASE PRODUK TOKO AKTIF\n");
        cetakGarisPemisah('-', 80);
        // String.format("%-Ns") adalah padanan manipulator 'left << setw(N)' pada cout C++.
        System.out.print(String.format("%-5s%-7s%-34s%-14s%-7s%-13s\n",
                "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga Satuan"));
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++) {
            System.out.print(String.format("%-5d%-7s%-34s%-14s%-7dRp %s\n",
                    (i + 1), kode[i], nama[i], kategori[i], stok[i], formatRupiah(harga[i])));
        }
        cetakGarisPemisah('-', 80);
    }

    // ========================================================================
    // BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
    // ========================================================================

    // Membaca master katalog dari berkas CSV eksternal ke array paralel RAM; mengembalikan -1 jika berkas gagal dibuka.
    static int muatKatalogDariCSV(String namaBerkas, String[] kode, String[] nama,
                                  String[] kategori, int[] harga, int[] stok, int kapasitasMaksimal) {
        System.out.print("[INFO SISTEM] Membuka berkas master: " + namaBerkas + " ...\n");

        File berkas = new File(namaBerkas);
        if (!berkas.exists() || !berkas.isFile()) {
            System.out.print("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }

        int jumlah = 0;
        try (BufferedReader pembaca = new BufferedReader(
                new InputStreamReader(new FileInputStream(berkas), StandardCharsets.UTF_8))) {
            // Lewati baris pertama (header CSV) agar kata "harga" atau "stok" tidak ikut di-parse menjadi angka.
            String baris = pembaca.readLine();
            if (baris == null) {
                System.out.print("[PERINGATAN] Berkas master kosong tanpa konten!\n");
                return 0;
            }

            while ((baris = pembaca.readLine()) != null && jumlah < kapasitasMaksimal) {
                String barisBersih = baris.trim();
                if (barisBersih.isEmpty()) {
                    continue;
                }

                String[] kolom = barisBersih.split(",", -1);
                if (kolom.length >= 5) {
                    try {
                        kode[jumlah]     = kolom[0].trim();
                        nama[jumlah]     = kolom[1].trim();
                        kategori[jumlah] = kolom[2].trim();
                        harga[jumlah]    = Integer.parseInt(kolom[3].trim());
                        stok[jumlah]     = Integer.parseInt(kolom[4].trim());
                        jumlah++;
                    } catch (NumberFormatException ex) {
                        System.out.print("[PERINGATAN] Melewati baris katalog tidak valid: " + barisBersih + "\n");
                    }
                }
            }
        } catch (IOException ex) {
            System.out.print("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }

        System.out.print("[INFO SISTEM] Berhasil memuat " + jumlah + " produk aktif ke dalam memori kerja (RAM).\n");
        return jumlah;
    }

    // Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE ke berkas CSV persisten.
    static void catatRiwayatTransaksiKeCSV(String namaBerkas, int noTransaksi, String waktu,
                                           String[] kodeKeranjang, String[] namaKeranjang,
                                           String[] kategoriKeranjang, int[] qtyKeranjang,
                                           int[] hargaKeranjang, int[] subtotalKeranjang,
                                           int jumlahItemKeranjang, int totalTagihan,
                                           int uangBayar, int kembalian) {
        // Cek apakah berkas sudah ada dan > 0 byte agar baris header CSV tidak tertulis ganda.
        File fileCek = new File(namaBerkas);
        boolean berkasSudahAda = fileCek.exists() && fileCek.isFile() && fileCek.length() > 0;

        // Parameter 'true' pada FileOutputStream mengaktifkan APPEND MODE (padanan std::ios::app C++).
        try (BufferedWriter penulis = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(namaBerkas, true), StandardCharsets.UTF_8))) {
            // Auto-Header Generation: tulis judul 11 kolom hanya ketika berkas baru dibuat/masih kosong.
            if (!berkasSudahAda) {
                penulis.write("no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,"
                        + "harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n");
            }

            // Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
            for (int i = 0; i < jumlahItemKeranjang; i++) {
                penulis.write(noTransaksi + ","
                        + waktu + ","
                        + kodeKeranjang[i] + ","
                        + namaKeranjang[i] + ","
                        + kategoriKeranjang[i] + ","
                        + qtyKeranjang[i] + ","
                        + hargaKeranjang[i] + ","
                        + subtotalKeranjang[i] + ","
                        + totalTagihan + ","
                        + uangBayar + ","
                        + kembalian + "\n");
            }
            penulis.flush(); // Pastikan seluruh byte di buffer RAM langsung disinkronkan ke disk
        } catch (IOException ex) {
            System.out.print("[PERINGATAN SISTEM] Gagal membuka berkas '" + namaBerkas + "' untuk mencatat riwayat!\n");
            return;
        }

        System.out.print("[INFO SISTEM] Riwayat transaksi #" + noTransaksi
                + " berhasil disimpan permanen ke berkas '" + namaBerkas + "'.\n");
    }

    // ========================================================================
    // BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
    // ========================================================================

    // Menghitung subtotal harga per baris item belanja.
    static int hitungSubtotal(int harga, int kuantitas) {
        return harga * kuantitas;
    }

    // Menghitung uang kembalian tunai pelanggan.
    static int hitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    // Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
    static String dapatkanWaktuSistem() {
        return "17-11-2026 10:30:00";
    }

    // Memastikan nomor menu berada dalam rentang 0 (selesai) sampai jumlahMaster.
    static boolean isPilihanAtauSelesaiValid(int pilihan, int jumlahMaster) {
        return (pilihan >= 0 && pilihan <= jumlahMaster);
    }

    // Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
    static boolean isKuantitasValid(int kuantitas) {
        return (kuantitas > 0);
    }

    // Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
    static boolean isStokCukup(int stokTersedia, int kuantitasBeli) {
        return (kuantitasBeli <= stokTersedia);
    }

    // Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
    static boolean isUangKurang(int totalTagihan, int uangBayar) {
        return (uangBayar < totalTagihan);
    }

    // Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
    static boolean isKonfirmasiValid(int pilihan) {
        return (pilihan == 0 || pilihan == 1);
    }

    // Membaca satu integer secara aman; padanan 'cin >> hasil' + 'cin.clear(); cin.ignore()' C++.
    static Integer bacaAngkaAman() {
        if (!INPUT_SCANNER.hasNext()) {
            eofTercapai = true;
            return null;
        }
        String token = INPUT_SCANNER.next();
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException ex) {
            if (INPUT_SCANNER.hasNextLine()) {
                INPUT_SCANNER.nextLine();
            }
            return null;
        }
    }

    // Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
    static boolean konfirmasiLanjutSesi() {
        int pilihan = -1;
        do {
            System.out.print("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ");
            Integer hasil = bacaAngkaAman();
            if (hasil == null) {
                if (eofTercapai) {
                    return false;
                }
                pilihan = -1;
            } else {
                pilihan = hasil;
            }
            if (!isKonfirmasiValid(pilihan)) {
                System.out.print("[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n");
            }
        } while (!isKonfirmasiValid(pilihan));
        return (pilihan == 1);
    }

    // ========================================================================
    // BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
    // ========================================================================

    // Mengurangi sisa stok master di RAM secara in-place setelah transaksi pembayaran lunas.
    static void kurangiStokMaster(int[] stokMaster, int[] keranjangIndeks,
                                  int[] keranjangQty, int jumlahItemKeranjang) {
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndeks[i];
            stokMaster[idx] -= keranjangQty[i];
        }
    }

    // Mencetak nota resmi struk belanja ke terminal dengan lebar kolom presisi identik C++.
    static void cetakStrukBelanja(int noPelanggan, String waktuTransaksi, String kasirBertugas,
                                  String[] namaKeranjang, int[] qtyKeranjang,
                                  int[] hargaKeranjang, int[] subtotalKeranjang,
                                  int jumlahItemKeranjang, int totalTagihanBersih,
                                  int uangBayar, int uangKembalian) {
        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("                          NOTA RESMI STRUK BELANJA\n");
        System.out.print("                            WARUNG MAKMUR JAYA\n");
        System.out.print("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung\n");
        cetakGarisPemisah('-', 80);
        System.out.print("Waktu Transaksi : " + waktuTransaksi + " WIB\n");
        System.out.print("No. Pelanggan   : #" + noPelanggan + "\n");
        System.out.print("Kasir Bertugas  : " + kasirBertugas + "\n");
        cetakGarisPemisah('-', 80);
        System.out.print("Rincian Belanja:\n");

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            String barisHarga = "   " + qtyKeranjang[i] + " x Rp " + formatRupiah(hargaKeranjang[i]);
            System.out.print((i + 1) + ". " + namaKeranjang[i] + "\n");
            System.out.print(String.format("%-42s= Rp %s\n", barisHarga, formatRupiah(subtotalKeranjang[i])));
        }

        cetakGarisPemisah('-', 80);
        System.out.print(String.format("%-42s: Rp %s\n", "Total Belanja Kotor", formatRupiah(totalTagihanBersih)));
        System.out.print(String.format("%-42s: Rp 0\n", "Total Potongan Diskon"));
        System.out.print(String.format("%-42s: Rp %s\n", "TOTAL TAGIHAN BERSIH", formatRupiah(totalTagihanBersih)));
        System.out.print(String.format("%-42s: Rp %s\n", "Uang Tunai Diterima", formatRupiah(uangBayar)));
        System.out.print(String.format("%-42s: Rp %s\n", "Uang Kembalian Tunai", formatRupiah(uangKembalian)));
        cetakGarisPemisah('=', 80);
        System.out.print("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
        System.out.print("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
        cetakGarisPemisah('=', 80);
    }

    // Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, String waktuTutup,
                                         String[] kode, String[] nama, int[] stok,
                                         int jumlahMaster, String namaBerkasRiwayat) {
        int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;

        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT\n");
        cetakGarisPemisah('=', 80);
        System.out.print(String.format("%-27s: %s WIB\n", "Waktu Penutupan Kasir", waktuTutup));
        System.out.print(String.format("%-27s: %d Orang\n", "Total Pelanggan Dilayani", totalPelanggan));
        System.out.print(String.format("%-27s: Rp %s\n", "Total Omset Penjualan", formatRupiah(totalOmset)));
        System.out.print(String.format("%-27s: Rp %s\n", "Rata-rata Transaksi", formatRupiah(rataRata)));
        System.out.print("\n");
        cetakGarisPemisah('-', 80);
        System.out.print("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)\n");
        cetakGarisPemisah('-', 80);
        System.out.print(String.format("%-5s%-7s%-34s%-11s%-23s\n",
                "No", "Kode", "Nama Produk", "Sisa Stok", "Status Gudang"));
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++) {
            String teksStok = stok[i] + " unit";
            String statusGudang = (stok[i] <= 10) ? "Stok Kritis" : "Stok Aman";
            System.out.print(String.format("%-5d%-7s%-34s%-11s%-23s\n",
                    (i + 1), kode[i], nama[i], teksStok, statusGudang));
        }
        cetakGarisPemisah('-', 80);
        System.out.print("Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '"
                + namaBerkasRiwayat + "'.\n");
        cetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
    // ========================================================================

    // Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
    static int layaniTransaksiPelanggan(int noPelanggan, String[] kode, String[] nama,
                                        String[] kategori, int[] harga, int[] stok,
                                        int jumlahMaster, String namaBerkasRiwayat,
                                        String namaKasir) {
        System.out.print("\n");
        cetakGarisPemisah('=', 80);
        System.out.print("                SESI TRANSAKSI KASIR - PELANGGAN #" + noPelanggan + "\n");
        cetakGarisPemisah('=', 80);
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

        final int KAPASITAS_KERANJANG = 20;
        int[] keranjangIndeks      = new int[KAPASITAS_KERANJANG];
        String[] keranjangKode     = new String[KAPASITAS_KERANJANG];
        String[] keranjangNama     = new String[KAPASITAS_KERANJANG];
        String[] keranjangKategori = new String[KAPASITAS_KERANJANG];
        int[] keranjangQty         = new int[KAPASITAS_KERANJANG];
        int[] keranjangHarga       = new int[KAPASITAS_KERANJANG];
        int[] keranjangSubtotal    = new int[KAPASITAS_KERANJANG];
        int jumlahItemKeranjang = 0;

        // Loop input produk berulang hingga kasir mengetik 0 (dan keranjang tidak kosong) atau keranjang penuh.
        while (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
            System.out.print("\n>>> Masukkan Nomor Produk Pilihan (1-" + jumlahMaster
                    + ", atau 0 untuk Selesai Belanja): ");
            Integer inputPilihan = bacaAngkaAman();
            int pilihanNomor;
            if (inputPilihan == null) {
                if (eofTercapai) {
                    break;
                }
                pilihanNomor = -1;
            } else {
                pilihanNomor = inputPilihan;
            }

            if (!isPilihanAtauSelesaiValid(pilihanNomor, jumlahMaster)) {
                System.out.print("[PERINGATAN] Nomor produk tidak valid! Pilih 1-" + jumlahMaster
                        + " atau 0 untuk selesai.\n");
                continue;
            }

            if (pilihanNomor == 0) {
                if (jumlahItemKeranjang == 0) {
                    System.out.print("[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.\n");
                    continue;
                }
                break;
            }

            int idx = pilihanNomor - 1;
            System.out.print("    Nama Barang Dipilih : " + nama[idx] + "\n");
            System.out.print("    Harga Satuan        : Rp " + formatRupiah(harga[idx]) + "\n");
            System.out.print("    Stok Tersedia       : " + stok[idx] + " unit\n");

            if (stok[idx] <= 0) {
                System.out.print("[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.\n");
                continue;
            }

            int kuantitasBeli = 0;
            do {
                System.out.print(">>> Masukkan Jumlah Kuantitas Beli: ");
                Integer inputQty = bacaAngkaAman();
                if (inputQty == null) {
                    if (eofTercapai) {
                        return 0;
                    }
                    kuantitasBeli = 0;
                } else {
                    kuantitasBeli = inputQty;
                }
                if (!isKuantitasValid(kuantitasBeli)) {
                    System.out.print("[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.\n");
                } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
                    System.out.print("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: "
                            + stok[idx] + " unit. Silakan ulangi.\n");
                }
            } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

            int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
            keranjangIndeks[jumlahItemKeranjang]   = idx;
            keranjangKode[jumlahItemKeranjang]     = kode[idx];
            keranjangNama[jumlahItemKeranjang]     = nama[idx];
            keranjangKategori[jumlahItemKeranjang] = kategori[idx];
            keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
            keranjangHarga[jumlahItemKeranjang]    = harga[idx];
            keranjangSubtotal[jumlahItemKeranjang] = subtotal;
            jumlahItemKeranjang++;

            System.out.print("    [OK] " + kuantitasBeli + " unit " + nama[idx]
                    + " berhasil dimasukkan ke keranjang.\n");
        }

        if (jumlahItemKeranjang == 0) {
            return 0;
        }

        int totalTagihanBersih = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            totalTagihanBersih += keranjangSubtotal[i];
        }

        System.out.print("\n");
        cetakGarisPemisah('-', 80);
        System.out.print("                    TOTAL TAGIHAN PEMBELIAN: Rp " + formatRupiah(totalTagihanBersih) + "\n");
        cetakGarisPemisah('-', 80);

        int uangBayar = 0;
        do {
            System.out.print(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ");
            Integer inputBayar = bacaAngkaAman();
            if (inputBayar == null) {
                if (eofTercapai) {
                    return 0;
                }
                uangBayar = -1;
            } else {
                uangBayar = inputBayar;
            }
            if (isUangKurang(totalTagihanBersih, uangBayar)) {
                int kekurangan = totalTagihanBersih - uangBayar;
                System.out.print("[PERINGATAN] Uang pembayaran tidak mencukupi!\n");
                System.out.print("Kekurangan Uang : Rp " + formatRupiah(kekurangan)
                        + ". Silakan masukkan nominal yang cukup.\n");
            }
        } while (isUangKurang(totalTagihanBersih, uangBayar));

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
        String waktuTransaksi = dapatkanWaktuSistem();

        // Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
        kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);
        cetakStrukBelanja(noPelanggan, waktuTransaksi, namaKasir, keranjangNama, keranjangQty,
                keranjangHarga, keranjangSubtotal, jumlahItemKeranjang,
                totalTagihanBersih, uangBayar, uangKembalian);
        catatRiwayatTransaksiKeCSV(namaBerkasRiwayat, noPelanggan, waktuTransaksi,
                keranjangKode, keranjangNama, keranjangKategori,
                keranjangQty, keranjangHarga, keranjangSubtotal,
                jumlahItemKeranjang, totalTagihanBersih, uangBayar, uangKembalian);

        return totalTagihanBersih;
    }

    // ========================================================================
    // BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
    // ========================================================================

    public static void main(String[] args) {
        // Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 2b20";

        final int KAPASITAS_MAX = 50;
        final String NAMA_BERKAS_KATALOG = "katalog_master.csv";
        final String NAMA_BERKAS_RIWAYAT = "riwayat_transaksi.csv";

        String[] kode = new String[KAPASITAS_MAX];
        String[] nama = new String[KAPASITAS_MAX];
        String[] kategori = new String[KAPASITAS_MAX];
        int[] harga = new int[KAPASITAS_MAX];
        int[] stok = new int[KAPASITAS_MAX];

        tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        int jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_KATALOG, kode, nama, kategori, harga, stok, KAPASITAS_MAX);
        if (jumlahMaster <= 0) {
            System.out.print("[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!\n");
            tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
            System.exit(1);
        }

        int totalPelanggan = 0;
        int totalOmset = 0;
        do {
            totalPelanggan++;
            totalOmset += layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok,
                    jumlahMaster, NAMA_BERKAS_RIWAYAT, namaPengembang);
        } while (konfirmasiLanjutSesi());

        cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(),
                kode, nama, stok, jumlahMaster, NAMA_BERKAS_RIWAYAT);
        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

/**
 * ============================================================================
 * CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [main(String[] args)]
 *       |
 *       v
 *    [tampilkanHeaderProgram()] --> Cetak identitas pengembang & mahasiswa
 *       |
 *       v
 *    [muatKatalogDariCSV("katalog_master.csv", ...)]
 *       |--> Gagal / 0 produk --> Cetak galat -> tampilkanFooterProgram() -> System.exit(1)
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
 *    - FileOutputStream(namaBerkas, true) (Append Mode):
 *      Secara default, 'new FileOutputStream(namaBerkas)' memotong isi lama
 *      menjadi 0 byte (overwrite). Menambahkan argumen boolean 'true' menginstruksikan
 *      JVM membuka file descriptor dengan mode append, sehingga seluruh transaksi
 *      pelanggan sebelumnya tetap aman tersimpan di bagian atas berkas.
 *    - OutputStreamWriter(..., StandardCharsets.UTF_8) & BufferedWriter:
 *      Mengunci encoding ke UTF-8 murni tanpa Byte Order Mark (BOM) dan memberi
 *      penyangga memori (buffer) agar penulisan banyak item berlangsung cepat.
 *      Penulisan eksplisit "\n" (bukan method newLine()) memastikan End-Of-Line
 *      selalu LF (0x0A) identik dengan C++ di Unix maupun pengujian lintas OS.
 *    - Try-With-Resources (try (BufferedWriter ...)):
 *      Fitur Java 7+ ini otomatis memanggil close() saat blok selesai atau terjadi
 *      exception, mencegah kebocoran file handle di sistem operasi.
 *    - Komparasi C++:
 *      C++ memakai 'ofstream(namaBerkas, ios::app)' dan 'cekBerkas.peek()',
 *      sedangkan Java memakai 'FileOutputStream(namaBerkas, true)' serta
 *      'File.exists() && File.length() > 0' untuk deteksi Auto-Header CSV.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Parameter Append ('true'):
 *      Menulis 'new FileOutputStream(namaBerkas)' tanpa 'true' akan menghapus
 *      riwayat transaksi #1 begitu transaksi #2 dicatat.
 *    - Memakai System.out.println() atau BufferedWriter.newLine() Saat Parity LF:
 *      Di Windows, println() dan newLine() menghasilkan CRLF (\r\n), berbeda byte
 *      dari '\n' (LF) yang ditulis eksplisit. Gunakan '\n' secara konsisten.
 *    - Membuat Banyak Instance Scanner(System.in):
 *      Membungkus System.in dengan lebih dari satu Scanner lalu menutup salah
 *      satunya akan ikut menutup System.in secara permanen untuk seluruh program.
 * ============================================================================
 */
