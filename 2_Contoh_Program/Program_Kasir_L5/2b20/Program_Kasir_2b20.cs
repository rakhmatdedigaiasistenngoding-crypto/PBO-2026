/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
 * Bahasa       : C# (C# 5 / .NET Framework 4.8 Enterprise Desktop & POS)
 * Paradigma    : Prosedural Modular + Array Paralel (BELUM menggunakan Class OOP)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Desktop & Web POS Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
 * Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
 * kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
 * pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
 * 1. Persistensi Transaksi (Append Mode File I/O):
 *    Setiap transaksi sah yang sudah lunas langsung ditulis ke akhir berkas
 *    'riwayat_transaksi.csv' melalui prosedur 'CatatRiwayatTransaksiKeCSV()'
 *    memakai 'FileMode.Append' dan 'new UTF8Encoding(false)' (tanpa 3-byte BOM).
 * 2. Auto-Header CSV Generation:
 *    Program mengecek apakah 'riwayat_transaksi.csv' sudah ada dan berukuran > 0 byte.
 *    Jika belum ada atau kosong, baris header 11 kolom otomatis ditulis di awal
 *    berkas; jika sudah ada, baris transaksi baru langsung disambung di bawahnya.
 * 3. Itemized Transaction Log (11 Kolom Baseline):
 *    Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
 *    dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
 *    qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
 * 4. Defensive Input & File Guarding:
 *    Melindungi program dari berkas katalog hilang/kosong (Environment.Exit(1)),
 *    pilihan menu tidak valid, checkout keranjang kosong, kuantitas <= 0,
 *    overstock, serta uang tunai kurang bayar.
 * 5. Clean Main Architecture:
 *    Method 'Main()' tetap super ramping (<= 35 baris kode non-komentar) sebagai
 *    orkestrator alur tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (MICROSOFT .NET C# GUIDELINES - ATURAN 4.3):
 * - Naming Conventions:
 *   * PascalCase : digunakan untuk nama Class ('Program_Kasir_2b20'), Method/Prosedur
 *                  ('MuatKatalogDariCSV', 'CatatRiwayatTransaksiKeCSV'), dan
 *                  konstanta ('KapasitasMax', 'NamaBerkasKatalog').
 *   * camelCase  : digunakan untuk parameter dan variabel lokal di dalam method
 *                  (contoh: 'totalTagihanBersih', 'jumlahItemKeranjang').
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima variabel template identitas di 'Main()' memakai gaya camelCase
 *   ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') agar seragam dengan kontrak watermark Aturan 12.
 *
 * JEMBATAN TRANSISI KOMPARASI C++ & PARADIGMA PBO (ATURAN 13):
 * - Berbeda dengan C++ yang mengizinkan fungsi berdiri sendiri di luar class,
 *   sintaks C# mewajibkan seluruh kode dibungkus di dalam 'class Program_Kasir_2b20'.
 *   Meski demikian, arsitektur versi ini masih murni PROSEDURAL MODULAR karena
 *   memakai method 'static' dan array paralel (belum memakai objek OOP Seri 3a).
 * - 'Console.Write("...\n")' di C# adalah padanan dari 'cout << "...\n"' di C++
 *   (memakai '\n' eksplisit agar End-Of-Line konsisten LF tanpa '\r' pada Windows).
 * - Kompiler target adalah C# 5 (csc.exe v4.8), sehingga kode sengaja memakai
 *   'string.Format()' dan blok method standar (tanpa string interpolation C# 6).
 *
 * METODE EVALUASI MISSING CODE (ATURAN 9):
 * - Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
 *   (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
 * - Mahasiswa bertugas memperluas katalog menjadi 10 item acak beserta kolom
 *   satuan, menambahkan fitur void item/diskon/audit stok kritis, serta
 *   membuat prosedur pencatatan riwayat 12 kolom berakhiran NPM masing-masing.
 * ============================================================================
 */

using System;                // Tipe dasar, Console I/O (padanan iostream C++), & Environment.Exit
using System.Globalization;  // CultureInfo.InvariantCulture agar parsing angka bebas bias lokal OS
using System.IO;             // StreamReader, StreamWriter, FileMode.Append, & FileInfo (padanan fstream C++)
using System.Text;           // UTF8Encoding(false) untuk menulis CSV UTF-8 murni tanpa 3-byte BOM

class Program_Kasir_2b20 {

    private static bool eofTercapai = false;

    // ========================================================================
    // BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
    // ========================================================================

    // Mencetak garis pembatas terminal secara rapi agar tampilan struk dan tabel simetris.
    static void CetakGarisPemisah(char karakter, int panjang) {
        // Console.Write() adalah padanan 'cout <<' di C++ dengan EOL '\n' terkendali.
        Console.Write(new string(karakter, panjang) + "\n");
    }

    // Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah Indonesia (contoh: 61500 -> "61.500").
    static string FormatRupiah(int nominal) {
        if (nominal == 0) {
            return "0";
        }
        bool negatif = (nominal < 0);
        long nilai = negatif ? -((long)nominal) : (long)nominal;
        string digit = nilai.ToString(CultureInfo.InvariantCulture);
        StringBuilder hasil = new StringBuilder();
        int hitung = 0;

        // Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
        for (int i = digit.Length - 1; i >= 0; i--) {
            if (hitung > 0 && hitung % 3 == 0) {
                hasil.Insert(0, '.');
            }
            hasil.Insert(0, digit[i]);
            hitung++;
        }
        return negatif ? ("-" + hasil.ToString()) : hasil.ToString();
    }

    // Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
    static void TampilkanHeaderProgram(string namaPengembang, string namaMahasiswa,
                                       string npmMahasiswa, string kelasMahasiswa,
                                       string versiProgram) {
        CetakGarisPemisah('=', 80);
        Console.Write(string.Format("         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ({0})\n", versiProgram));
        Console.Write("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n");
        Console.Write("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
        CetakGarisPemisah('-', 80);
        Console.Write("   Pengembang : " + namaPengembang + "\n");
        Console.Write("   Mahasiswa  : " + namaMahasiswa + "\n");
        Console.Write("   NPM        : " + npmMahasiswa + "\n");
        Console.Write("   Kelas      : " + kelasMahasiswa + "\n");
        Console.Write("   Versi      : " + versiProgram + "\n");
        CetakGarisPemisah('=', 80);
    }

    // Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
    static void TampilkanFooterProgram(string namaPengembang, string namaMahasiswa,
                                       string npmMahasiswa, string kelasMahasiswa,
                                       string versiProgram) {
        Console.Write("\n");
        CetakGarisPemisah('=', 80);
        Console.Write("          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI\n");
        Console.Write("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n");
        Console.Write("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
        CetakGarisPemisah('-', 80);
        Console.Write("   Pengembang : " + namaPengembang + "\n");
        Console.Write("   Mahasiswa  : " + namaMahasiswa + "\n");
        Console.Write("   NPM        : " + npmMahasiswa + "\n");
        Console.Write("   Kelas      : " + kelasMahasiswa + "\n");
        Console.Write("   Versi      : " + versiProgram + "\n");
        CetakGarisPemisah('=', 80);
    }

    // Menampilkan tabel katalog etalase aktif dari array paralel di RAM (tanpa kolom satuan sesuai Missing Code).
    static void TampilkanEtalase(string[] kode, string[] nama, string[] kategori,
                                 int[] harga, int[] stok, int jumlahMaster) {
        Console.Write("\n");
        CetakGarisPemisah('-', 80);
        Console.Write("                     KATALOG ETALASE PRODUK TOKO AKTIF\n");
        CetakGarisPemisah('-', 80);
        // Composite formatting '{0,-N}' di C# adalah padanan manipulator 'left << setw(N)' C++.
        Console.Write(string.Format("{0,-5}{1,-7}{2,-34}{3,-14}{4,-7}{5,-13}\n",
                "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga Satuan"));
        CetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++) {
            Console.Write(string.Format("{0,-5}{1,-7}{2,-34}{3,-14}{4,-7}Rp {5}\n",
                    (i + 1), kode[i], nama[i], kategori[i], stok[i], FormatRupiah(harga[i])));
        }
        CetakGarisPemisah('-', 80);
    }

    // ========================================================================
    // BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
    // ========================================================================

    // Membaca master katalog dari berkas CSV eksternal ke array paralel RAM; mengembalikan -1 jika berkas gagal dibuka.
    static int MuatKatalogDariCSV(string namaBerkas, string[] kode, string[] nama,
                                  string[] kategori, int[] harga, int[] stok, int kapasitasMaksimal) {
        Console.Write("[INFO SISTEM] Membuka berkas master: " + namaBerkas + " ...\n");

        if (!File.Exists(namaBerkas)) {
            Console.Write("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }

        int jumlah = 0;
        try {
            using (StreamReader pembaca = new StreamReader(namaBerkas, new UTF8Encoding(false))) {
                // Lewati baris pertama (header CSV) agar kata "harga" atau "stok" tidak ikut di-parse menjadi angka.
                string baris = pembaca.ReadLine();
                if (baris == null) {
                    Console.Write("[PERINGATAN] Berkas master kosong tanpa konten!\n");
                    return 0;
                }

                while ((baris = pembaca.ReadLine()) != null && jumlah < kapasitasMaksimal) {
                    string barisBersih = baris.Trim();
                    if (barisBersih.Length == 0) {
                        continue;
                    }

                    string[] kolom = barisBersih.Split(',');
                    if (kolom.Length >= 5) {
                        try {
                            kode[jumlah]     = kolom[0].Trim();
                            nama[jumlah]     = kolom[1].Trim();
                            kategori[jumlah] = kolom[2].Trim();
                            harga[jumlah]    = int.Parse(kolom[3].Trim(), CultureInfo.InvariantCulture);
                            stok[jumlah]     = int.Parse(kolom[4].Trim(), CultureInfo.InvariantCulture);
                            jumlah++;
                        } catch (FormatException) {
                            Console.Write("[PERINGATAN] Melewati baris katalog tidak valid: " + barisBersih + "\n");
                        } catch (OverflowException) {
                            Console.Write("[PERINGATAN] Melewati baris katalog tidak valid: " + barisBersih + "\n");
                        }
                    }
                }
            }
        } catch (IOException) {
            Console.Write("[GALAT FATAL] Berkas '" + namaBerkas + "' tidak ditemukan atau tidak dapat dibuka!\n");
            return -1;
        }

        Console.Write(string.Format("[INFO SISTEM] Berhasil memuat {0} produk aktif ke dalam memori kerja (RAM).\n", jumlah));
        return jumlah;
    }

    // Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE (tanpa BOM) ke CSV persisten.
    static void CatatRiwayatTransaksiKeCSV(string namaBerkas, int noTransaksi, string waktu,
                                           string[] kodeKeranjang, string[] namaKeranjang,
                                           string[] kategoriKeranjang, int[] qtyKeranjang,
                                           int[] hargaKeranjang, int[] subtotalKeranjang,
                                           int jumlahItemKeranjang, int totalTagihan,
                                           int uangBayar, int kembalian) {
        // Cek apakah berkas sudah ada dan > 0 byte agar baris header CSV tidak tertulis ganda.
        FileInfo infoBerkas = new FileInfo(namaBerkas);
        bool berkasSudahAda = infoBerkas.Exists && infoBerkas.Length > 0;

        try {
            // UTF8Encoding(false) menonaktifkan 3-byte BOM; FileMode.Append adalah padanan std::ios::app C++.
            UTF8Encoding utf8TanpaBom = new UTF8Encoding(false);
            using (FileStream fs = new FileStream(namaBerkas, FileMode.Append, FileAccess.Write, FileShare.Read))
            using (StreamWriter penulis = new StreamWriter(fs, utf8TanpaBom)) {
                penulis.NewLine = "\n"; // Pastikan EOL berkas CSV selalu LF (0x0A) identik lintas OS

                // Auto-Header Generation: tulis judul 11 kolom hanya ketika berkas baru dibuat/masih kosong.
                if (!berkasSudahAda) {
                    penulis.Write("no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,"
                            + "harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n");
                }

                // Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
                for (int i = 0; i < jumlahItemKeranjang; i++) {
                    penulis.Write(string.Format("{0},{1},{2},{3},{4},{5},{6},{7},{8},{9},{10}\n",
                            noTransaksi, waktu, kodeKeranjang[i], namaKeranjang[i],
                            kategoriKeranjang[i], qtyKeranjang[i], hargaKeranjang[i],
                            subtotalKeranjang[i], totalTagihan, uangBayar, kembalian));
                }
                penulis.Flush(); // Pastikan seluruh byte di buffer RAM langsung disinkronkan ke disk
            }
        } catch (IOException) {
            Console.Write("[PERINGATAN SISTEM] Gagal membuka berkas '" + namaBerkas + "' untuk mencatat riwayat!\n");
            return;
        }

        Console.Write(string.Format("[INFO SISTEM] Riwayat transaksi #{0} berhasil disimpan permanen ke berkas '{1}'.\n",
                noTransaksi, namaBerkas));
    }

    // ========================================================================
    // BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
    // ========================================================================

    // Menghitung subtotal harga per baris item belanja.
    static int HitungSubtotal(int harga, int kuantitas) {
        return harga * kuantitas;
    }

    // Menghitung uang kembalian tunai pelanggan.
    static int HitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    // Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
    static string DapatkanWaktuSistem() {
        return "17-11-2026 10:30:00";
    }

    // Memastikan nomor menu berada dalam rentang 0 (selesai) sampai jumlahMaster.
    static bool IsPilihanAtauSelesaiValid(int pilihan, int jumlahMaster) {
        return (pilihan >= 0 && pilihan <= jumlahMaster);
    }

    // Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
    static bool IsKuantitasValid(int kuantitas) {
        return (kuantitas > 0);
    }

    // Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
    static bool IsStokCukup(int stokTersedia, int kuantitasBeli) {
        return (kuantitasBeli <= stokTersedia);
    }

    // Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
    static bool IsUangKurang(int totalTagihan, int uangBayar) {
        return (uangBayar < totalTagihan);
    }

    // Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
    static bool IsKonfirmasiValid(int pilihan) {
        return (pilihan == 0 || pilihan == 1);
    }

    // Membaca satu integer secara aman; padanan 'cin >> hasil' + 'cin.clear(); cin.ignore()' C++.
    static bool BacaAngkaAman(out int hasil) {
        hasil = 0;
        int ch;
        do {
            ch = Console.In.Read();
        } while (ch != -1 && char.IsWhiteSpace((char)ch));

        if (ch == -1) {
            eofTercapai = true;
            return false;
        }

        StringBuilder token = new StringBuilder();
        while (ch != -1 && !char.IsWhiteSpace((char)ch)) {
            token.Append((char)ch);
            ch = Console.In.Read();
        }

        int nilai;
        if (int.TryParse(token.ToString(), NumberStyles.Integer, CultureInfo.InvariantCulture, out nilai)) {
            hasil = nilai;
            return true;
        }

        // Buang sisa baris invalid hingga '\n' agar tidak mengacaukan prompt berikutnya.
        while (ch != -1 && ch != '\n') {
            ch = Console.In.Read();
        }
        return false;
    }

    // Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
    static bool KonfirmasiLanjutSesi() {
        int pilihan = -1;
        do {
            Console.Write("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ");
            int inputPilihan;
            if (!BacaAngkaAman(out inputPilihan)) {
                if (eofTercapai) {
                    return false;
                }
                pilihan = -1;
            } else {
                pilihan = inputPilihan;
            }
            if (!IsKonfirmasiValid(pilihan)) {
                Console.Write("[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n");
            }
        } while (!IsKonfirmasiValid(pilihan));
        return (pilihan == 1);
    }

    // ========================================================================
    // BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
    // ========================================================================

    // Mengurangi sisa stok master di RAM secara in-place setelah transaksi pembayaran lunas.
    static void KurangiStokMaster(int[] stokMaster, int[] keranjangIndeks,
                                  int[] keranjangQty, int jumlahItemKeranjang) {
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndeks[i];
            stokMaster[idx] -= keranjangQty[i];
        }
    }

    // Mencetak nota resmi struk belanja ke terminal dengan lebar kolom presisi identik C++.
    static void CetakStrukBelanja(int noPelanggan, string waktuTransaksi, string kasirBertugas,
                                  string[] namaKeranjang, int[] qtyKeranjang,
                                  int[] hargaKeranjang, int[] subtotalKeranjang,
                                  int jumlahItemKeranjang, int totalTagihanBersih,
                                  int uangBayar, int uangKembalian) {
        Console.Write("\n");
        CetakGarisPemisah('=', 80);
        Console.Write("                          NOTA RESMI STRUK BELANJA\n");
        Console.Write("                            WARUNG MAKMUR JAYA\n");
        Console.Write("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung\n");
        CetakGarisPemisah('-', 80);
        Console.Write("Waktu Transaksi : " + waktuTransaksi + " WIB\n");
        Console.Write("No. Pelanggan   : #" + noPelanggan + "\n");
        Console.Write("Kasir Bertugas  : " + kasirBertugas + "\n");
        CetakGarisPemisah('-', 80);
        Console.Write("Rincian Belanja:\n");

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            string barisHarga = "   " + qtyKeranjang[i] + " x Rp " + FormatRupiah(hargaKeranjang[i]);
            Console.Write((i + 1) + ". " + namaKeranjang[i] + "\n");
            Console.Write(string.Format("{0,-42}= Rp {1}\n", barisHarga, FormatRupiah(subtotalKeranjang[i])));
        }

        CetakGarisPemisah('-', 80);
        Console.Write(string.Format("{0,-42}: Rp {1}\n", "Total Belanja Kotor", FormatRupiah(totalTagihanBersih)));
        Console.Write(string.Format("{0,-42}: Rp 0\n", "Total Potongan Diskon"));
        Console.Write(string.Format("{0,-42}: Rp {1}\n", "TOTAL TAGIHAN BERSIH", FormatRupiah(totalTagihanBersih)));
        Console.Write(string.Format("{0,-42}: Rp {1}\n", "Uang Tunai Diterima", FormatRupiah(uangBayar)));
        Console.Write(string.Format("{0,-42}: Rp {1}\n", "Uang Kembalian Tunai", FormatRupiah(uangKembalian)));
        CetakGarisPemisah('=', 80);
        Console.Write("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
        Console.Write("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
        CetakGarisPemisah('=', 80);
    }

    // Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
    static void CetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuTutup,
                                         string[] kode, string[] nama, int[] stok,
                                         int jumlahMaster, string namaBerkasRiwayat) {
        int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;

        Console.Write("\n");
        CetakGarisPemisah('=', 80);
        Console.Write("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT\n");
        CetakGarisPemisah('=', 80);
        Console.Write(string.Format("{0,-27}: {1} WIB\n", "Waktu Penutupan Kasir", waktuTutup));
        Console.Write(string.Format("{0,-27}: {1} Orang\n", "Total Pelanggan Dilayani", totalPelanggan));
        Console.Write(string.Format("{0,-27}: Rp {1}\n", "Total Omset Penjualan", FormatRupiah(totalOmset)));
        Console.Write(string.Format("{0,-27}: Rp {1}\n", "Rata-rata Transaksi", FormatRupiah(rataRata)));
        Console.Write("\n");
        CetakGarisPemisah('-', 80);
        Console.Write("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)\n");
        CetakGarisPemisah('-', 80);
        Console.Write(string.Format("{0,-5}{1,-7}{2,-34}{3,-11}{4,-23}\n",
                "No", "Kode", "Nama Produk", "Sisa Stok", "Status Gudang"));
        CetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++) {
            string teksStok = stok[i] + " unit";
            string statusGudang = (stok[i] <= 10) ? "Stok Kritis" : "Stok Aman";
            Console.Write(string.Format("{0,-5}{1,-7}{2,-34}{3,-11}{4,-23}\n",
                    (i + 1), kode[i], nama[i], teksStok, statusGudang));
        }
        CetakGarisPemisah('-', 80);
        Console.Write("Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '"
                + namaBerkasRiwayat + "'.\n");
        CetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
    // ========================================================================

    // Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
    static int LayaniTransaksiPelanggan(int noPelanggan, string[] kode, string[] nama,
                                        string[] kategori, int[] harga, int[] stok,
                                        int jumlahMaster, string namaBerkasRiwayat,
                                        string namaKasir) {
        Console.Write("\n");
        CetakGarisPemisah('=', 80);
        Console.Write("                SESI TRANSAKSI KASIR - PELANGGAN #" + noPelanggan + "\n");
        CetakGarisPemisah('=', 80);
        TampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

        const int KapasitasKeranjang = 20;
        int[] keranjangIndeks      = new int[KapasitasKeranjang];
        string[] keranjangKode     = new string[KapasitasKeranjang];
        string[] keranjangNama     = new string[KapasitasKeranjang];
        string[] keranjangKategori = new string[KapasitasKeranjang];
        int[] keranjangQty         = new int[KapasitasKeranjang];
        int[] keranjangHarga       = new int[KapasitasKeranjang];
        int[] keranjangSubtotal    = new int[KapasitasKeranjang];
        int jumlahItemKeranjang = 0;

        // Loop input produk berulang hingga kasir mengetik 0 (dan keranjang tidak kosong) atau keranjang penuh.
        while (jumlahItemKeranjang < KapasitasKeranjang) {
            Console.Write(string.Format("\n>>> Masukkan Nomor Produk Pilihan (1-{0}, atau 0 untuk Selesai Belanja): ",
                    jumlahMaster));
            int pilihanNomor;
            if (!BacaAngkaAman(out pilihanNomor)) {
                if (eofTercapai) {
                    break;
                }
                pilihanNomor = -1;
            }

            if (!IsPilihanAtauSelesaiValid(pilihanNomor, jumlahMaster)) {
                Console.Write(string.Format("[PERINGATAN] Nomor produk tidak valid! Pilih 1-{0} atau 0 untuk selesai.\n",
                        jumlahMaster));
                continue;
            }

            if (pilihanNomor == 0) {
                if (jumlahItemKeranjang == 0) {
                    Console.Write("[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.\n");
                    continue;
                }
                break;
            }

            int idx = pilihanNomor - 1;
            Console.Write("    Nama Barang Dipilih : " + nama[idx] + "\n");
            Console.Write("    Harga Satuan        : Rp " + FormatRupiah(harga[idx]) + "\n");
            Console.Write("    Stok Tersedia       : " + stok[idx] + " unit\n");

            if (stok[idx] <= 0) {
                Console.Write("[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.\n");
                continue;
            }

            int kuantitasBeli = 0;
            do {
                Console.Write(">>> Masukkan Jumlah Kuantitas Beli: ");
                int inputQty;
                if (!BacaAngkaAman(out inputQty)) {
                    if (eofTercapai) {
                        return 0;
                    }
                    kuantitasBeli = 0;
                } else {
                    kuantitasBeli = inputQty;
                }
                if (!IsKuantitasValid(kuantitasBeli)) {
                    Console.Write("[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.\n");
                } else if (!IsStokCukup(stok[idx], kuantitasBeli)) {
                    Console.Write(string.Format("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: {0} unit. Silakan ulangi.\n",
                            stok[idx]));
                }
            } while (!IsKuantitasValid(kuantitasBeli) || !IsStokCukup(stok[idx], kuantitasBeli));

            int subtotal = HitungSubtotal(harga[idx], kuantitasBeli);
            keranjangIndeks[jumlahItemKeranjang]   = idx;
            keranjangKode[jumlahItemKeranjang]     = kode[idx];
            keranjangNama[jumlahItemKeranjang]     = nama[idx];
            keranjangKategori[jumlahItemKeranjang] = kategori[idx];
            keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
            keranjangHarga[jumlahItemKeranjang]    = harga[idx];
            keranjangSubtotal[jumlahItemKeranjang] = subtotal;
            jumlahItemKeranjang++;

            Console.Write(string.Format("    [OK] {0} unit {1} berhasil dimasukkan ke keranjang.\n",
                    kuantitasBeli, nama[idx]));
        }

        if (jumlahItemKeranjang == 0) {
            return 0;
        }

        int totalTagihanBersih = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            totalTagihanBersih += keranjangSubtotal[i];
        }

        Console.Write("\n");
        CetakGarisPemisah('-', 80);
        Console.Write("                    TOTAL TAGIHAN PEMBELIAN: Rp " + FormatRupiah(totalTagihanBersih) + "\n");
        CetakGarisPemisah('-', 80);

        int uangBayar = 0;
        do {
            Console.Write(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ");
            int inputBayar;
            if (!BacaAngkaAman(out inputBayar)) {
                if (eofTercapai) {
                    return 0;
                }
                uangBayar = -1;
            } else {
                uangBayar = inputBayar;
            }
            if (IsUangKurang(totalTagihanBersih, uangBayar)) {
                int kekurangan = totalTagihanBersih - uangBayar;
                Console.Write("[PERINGATAN] Uang pembayaran tidak mencukupi!\n");
                Console.Write("Kekurangan Uang : Rp " + FormatRupiah(kekurangan)
                        + ". Silakan masukkan nominal yang cukup.\n");
            }
        } while (IsUangKurang(totalTagihanBersih, uangBayar));

        int uangKembalian = HitungKembalian(totalTagihanBersih, uangBayar);
        string waktuTransaksi = DapatkanWaktuSistem();

        // Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
        KurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);
        CetakStrukBelanja(noPelanggan, waktuTransaksi, namaKasir, keranjangNama, keranjangQty,
                keranjangHarga, keranjangSubtotal, jumlahItemKeranjang,
                totalTagihanBersih, uangBayar, uangKembalian);
        CatatRiwayatTransaksiKeCSV(namaBerkasRiwayat, noPelanggan, waktuTransaksi,
                keranjangKode, keranjangNama, keranjangKategori,
                keranjangQty, keranjangHarga, keranjangSubtotal,
                jumlahItemKeranjang, totalTagihanBersih, uangBayar, uangKembalian);

        return totalTagihanBersih;
    }

    // ========================================================================
    // BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
    // ========================================================================

    static void Main() {
        // Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 2b20";

        const int KapasitasMax = 50;
        const string NamaBerkasKatalog = "katalog_master.csv";
        const string NamaBerkasRiwayat = "riwayat_transaksi.csv";

        string[] kode = new string[KapasitasMax];
        string[] nama = new string[KapasitasMax];
        string[] kategori = new string[KapasitasMax];
        int[] harga = new int[KapasitasMax];
        int[] stok = new int[KapasitasMax];

        TampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        int jumlahMaster = MuatKatalogDariCSV(NamaBerkasKatalog, kode, nama, kategori, harga, stok, KapasitasMax);
        if (jumlahMaster <= 0) {
            Console.Write("[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!\n");
            TampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
            Environment.Exit(1);
        }

        int totalPelanggan = 0;
        int totalOmset = 0;
        do {
            totalPelanggan++;
            totalOmset += LayaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok,
                    jumlahMaster, NamaBerkasRiwayat, namaPengembang);
        } while (KonfirmasiLanjutSesi());

        CetakLaporanRekapitulasi(totalPelanggan, totalOmset, DapatkanWaktuSistem(),
                kode, nama, stok, jumlahMaster, NamaBerkasRiwayat);
        TampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

/**
 * ============================================================================
 * CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Main()]
 *       |
 *       v
 *    [TampilkanHeaderProgram()] --> Cetak identitas pengembang & mahasiswa
 *       |
 *       v
 *    [MuatKatalogDariCSV("katalog_master.csv", ...)]
 *       |--> Gagal / 0 produk --> Cetak galat -> TampilkanFooterProgram() -> Environment.Exit(1)
 *       +-- Berhasil (> 0)    --> Muat 4 item ke array paralel RAM
 *       v
 *    [Loop do-while Sesi Kasir Multi-Pelanggan]
 *       |--> [LayaniTransaksiPelanggan()]
 *       |       |--> Tampilkan etalase produk dari RAM
 *       |       |--> Loop pilih nomor barang (tolak menu invalid & checkout keranjang kosong)
 *       |       |--> Validasi kuantitas (minimal 1 unit & stok cukup)
 *       |       |--> Hitung total & validasi uang tunai (tolak jika kurang)
 *       |       |--> KurangiStokMaster() -> Update stok di RAM
 *       |       |--> CetakStrukBelanja() -> Tampilkan struk ke terminal
 *       |       +--> CatatRiwayatTransaksiKeCSV() -> Append baris ke 'riwayat_transaksi.csv'
 *       |--> Akumulasi totalOmset
 *       +--> KonfirmasiLanjutSesi() (1: Ya / 0: Tutup Kasir)
 *       v
 *    [CetakLaporanRekapitulasi()] & [TampilkanFooterProgram()] --> Exit 0
 *
 * 2. DEEP-DIVE FITUR BARU VERSI 2b20 (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    - new UTF8Encoding(false) (UTF-8 Tanpa 3-Byte BOM):
 *      Di .NET, 'Encoding.UTF8' secara bawaan menyisipkan 3 byte penanda BOM
 *      (0xEF 0xBB 0xBF) di awal berkas baru. Hal itu membuat header CSV
 *      bergeser dan hash berkas berbeda dengan keluaran C++. Dengan memberi
 *      argumen 'false' pada 'new UTF8Encoding(false)', C# menghasilkan CSV
 *      UTF-8 murni tanpa BOM yang 100% identik byte-for-byte dengan C++.
 *    - FileMode.Append pada FileStream + StreamWriter:
 *      Membuka berkas dengan 'FileMode.Append' memaksa OS menaruh kursor tulis
 *      di akhir berkas, menjaga riwayat transaksi lama tetap utuh. Properti
 *      'penulis.NewLine = "\n"' mengunci End-Of-Line menjadi LF (0x0A).
 *    - Blok 'using (...)' dan Environment.Exit(1):
 *      Blok 'using' otomatis memanggil Dispose()/Close() (padanan RAII C++),
 *      sedangkan 'Environment.Exit(1)' adalah padanan 'return 1;' di main C++.
 *    - Komparasi C++ & Catatan C# 5 (csc.exe v4.8):
 *      C++ memakai 'ofstream(..., ios::app)' dan 'peek()'; C# memakai
 *      'FileMode.Append' dan 'FileInfo.Exists && FileInfo.Length > 0'. Karena
 *      kompiler yang dipakai adalah C# 5, seluruh format teks memakai
 *      'string.Format()' alih-alih string interpolation '$"..."' (fitur C# 6).
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai Encoding.UTF8 atau File.AppendAllText() Default:
 *      Pada .NET Framework, Encoding.UTF8 menyelipkan 3-byte BOM sehingga kolom
 *      pertama CSV terbaca mengandung karakter tak terlihat di sebagian parser.
 *    - Memakai Console.WriteLine() Saat Mengincar Parity LF:
 *      Di Windows, Console.WriteLine() mengeluarkan CRLF (\r\n). Menggunakan
 *      Console.Write("...\n") menjaga EOL tetap LF (\n) identik dengan C++.
 *    - Memakai Fitur C# 6+ di Kompiler C# 5:
 *      Sintaks seperti '$"..."', '=>', atau 'out int x' inline akan gagal
 *      dikompilasi pada csc.exe v4.8; selalu deklarasikan variabel 'out' sebelum
 *      pemanggilan method.
 * ============================================================================
 */
