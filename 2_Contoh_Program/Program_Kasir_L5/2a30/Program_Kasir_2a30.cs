/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : C# (.NET Framework 4.8 / C# 5 - Komparasi Baseline C++)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Enterprise Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a30 (EVOLUSI DARI VERSI 2a21):
 * Pada Versi 2a21, kita sudah memisahkan logika validasi ke fungsi predikat boolean.
 * Namun method Main() masih "gemuk" (bloated main) karena menampung detail
 * perulangan keranjang belanja, pembayaran, pencetakan struk, dan rekapitulasi.
 * Pada Versi 2a30, kita menerapkan prinsip industri CLEAN MAIN ARCHITECTURE
 * dan Separation of Concerns (SoC):
 * 1. Fungsi Orkestrasi Sesi Mandiri:
 *    - LayaniTransaksiPelanggan(...) / layaniTransaksiPelanggan(...) -> int
 *      Membungkus seluruh siklus belanja 1 pelanggan (tampil etalase, input
 *      keranjang dengan predikat guarding, pembayaran tunai, cetak struk) lalu
 *      mengembalikan (return) nominal total tagihan bersih ke Main().
 * 2. Prosedur Rekapitulasi Terisolasi:
 *    - cetakLaporanRekapitulasi(...) -> void
 *      Memisahkan laporan penutupan shift kasir dari method Main().
 * 3. Clean Main Routine (<= 35 Baris):
 *    - Main() bertindak murni sebagai konduktor tingkat tinggi (inisialisasi data,
 *      header, loop sesi, rekapitulasi, footer).
 * 4. Paradigma Prosedural Modular (BELUM OOP):
 *    - Meskipun sintaks C# mewajibkan wadah 'class Program_Kasir_2a30', seluruh
 *      subprogram di dalamnya memakai 'static' (prosedural modular di RAM),
 *      BELUM membuat cetakan objek bisnis maupun operasi berkas permanen.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - MICROSOFT .NET):
 * - Nama Class & File: PascalCase (Program_Kasir_2a30 mengikuti konvensi versi proyek).
 * - Standar Microsoft .NET untuk Method lazim memakai PascalCase, sedangkan pada
 *   seri prosedural lintas 9 bahasa ini nama subprogram predikat & aksi
 *   diseragamkan memakai camelCase agar selaras dengan C++/Java (isPilihanValid,
 *   isKuantitasValid, isUangKurang, hitungSubtotal, layaniTransaksiPelanggan).
 * - Konstanta umum: UPPER_SNAKE_CASE dengan kata kunci 'const' (contoh: MAX_KERANJANG).
 * - Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs .NET Guidelines):
 *   Secara konvensi Microsoft .NET, konstanta publik lazim memakai PascalCase.
 *   Khusus lima identitas wajib Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram), penamaan memakai camelCase
 *   agar seragam lintas 9 bahasa saat verifikasi watermark.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Program contoh dosen ini memuat tepat 4 produk acak non-sekuensial:
 *   1. BRG09 - Kopi Bubuk Robusta Lampung 250 g (Rp 22500)
 *   2. BRG12 - Mie Instan Goreng Spesial 85 g   (Rp 3500)
 *   3. BRG01 - Beras Ramos Pandan Wangi 5 kg    (Rp 72500)
 *   4. BRG16 - Pasta Gigi Herbal                (Rp 12500)
 * - Atribut jumlah persediaan gudang dan ukuran kemasan sengaja dihilangkan
 *   untuk dilengkapi mahasiswa pada tugas modifikasi (10 produk acak).
 */

using System; // Padanan #include <iostream> + <string>: namespace dasar Console I/O dan tipe primitif .NET

// Komparasi C++ (Aturan 13): C++ bisa langsung menulis fungsi bebas di luar class,
// sedangkan C# mewajibkan kode dibungkus dalam class. Di versi prosedural ini,
// 'class Program_Kasir_2a30' cuma wadah sintaks (belum membuat objek OOP).
class Program_Kasir_2a30
{
    // ========================================================================
    // IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
    // ========================================================================
    // Di C++ memakai 'const string'; di C# memakai 'const string' (huruf s kecil, alias System.String)
    private const string namaPengembang = "Rakhmat Dedi G";
    private const string namaMahasiswa  = "Budi Santoso";
    private const string npmMahasiswa   = "22081010099";
    private const string kelasMahasiswa = "IF-26-PBO";
    private const string versiProgram   = "Versi 2a30";

    // ========================================================================
    // SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN ('void')
    // ========================================================================

    /**
     * Prosedur 1: cetakGarisPemisah
     * Mencetak garis horizontal dengan karakter dan panjang fleksibel.
     * Sama seperti C++, C# mendukung parameter opsional dengan nilai bawaan.
     */
    static void cetakGarisPemisah(char karakter = '=', int panjang = 74)
    {
        // new string(karakter, panjang) membuat teks berulang secara langsung tanpa loop tambahan
        Console.WriteLine(new string(karakter, panjang));
    }

    /**
     * Prosedur 2: tampilkanHeaderProgram
     * Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
     */
    static void tampilkanHeaderProgram()
    {
        cetakGarisPemisah('=', 74);
        // Console.WriteLine() adalah padanan langsung dari 'cout << ... << endl;' di C++
        Console.WriteLine("             SISTEM KASIR WARUNG MAKMUR JAYA (" + versiProgram + ")");
        Console.WriteLine("     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture");
        cetakGarisPemisah('=', 74);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("Status     : Baseline Reference " + versiProgram + " (Prosedural Modular)");
        cetakGarisPemisah('-', 74);
        Console.WriteLine();
    }

    /**
     * Prosedur 3: tampilkanFooterProgram
     * Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12.
     */
    static void tampilkanFooterProgram()
    {
        Console.WriteLine();
        cetakGarisPemisah('=', 74);
        Console.WriteLine("                    STATUS SESI KASIR TELAH DITUTUP");
        cetakGarisPemisah('=', 74);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("Versi      : " + versiProgram + " - Sesi Shift Kasir Berakhir dengan Aman");
        cetakGarisPemisah('=', 74);
    }

    /**
     * Prosedur 4: tampilkanEtalase
     * Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi.
     */
    static void tampilkanEtalase(string[] kode, string[] nama, string[] kategori, int[] harga, int jumlahMaster)
    {
        Console.WriteLine("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        cetakGarisPemisah('-', 83);
        // string.Format("{0,-4}...", ...) mengatur lebar kolom (negatif rata kiri, positif rata kanan) seperti setw() C++
        Console.WriteLine(string.Format("{0,-4}{1,-8}{2,-35}{3,-21}{4,15}",
            "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan"));
        cetakGarisPemisah('-', 83);

        for (int i = 0; i < jumlahMaster; i++)
        {
            Console.WriteLine(string.Format("{0,-4}{1,-8}{2,-35}{3,-21}{4,15}",
                (i + 1), kode[i], nama[i], kategori[i], ("Rp " + harga[i])));
        }
        cetakGarisPemisah('-', 83);
        Console.WriteLine();
    }

    /**
     * Prosedur 5: cetakStrukBelanja
     * Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas.
     */
    static void cetakStrukBelanja(string[] nama, int[] harga,
                                  int[] keranjangIndex, int[] keranjangQty, int[] keranjangSubtotal,
                                  int jumlahItem, int totalTagihan, int uangBayar, int uangKembalian, string waktuTransaksi)
    {
        Console.WriteLine();
        cetakGarisPemisah('-', 74);
        Console.WriteLine("                            WARUNG MAKMUR JAYA");
        Console.WriteLine("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine("                   (Seputaran Kampus Teknokrat Indonesia)");
        cetakGarisPemisah('-', 74);
        Console.WriteLine("Waktu Transaksi : " + waktuTransaksi);
        Console.WriteLine("Kasir Bertugas  : " + namaMahasiswa + " (" + npmMahasiswa + ")");
        cetakGarisPemisah('-', 74);
        Console.WriteLine(string.Format("{0,-4}{1,-35}{2,14}{3,6}{4,15}",
            "No.", "Nama Barang", "Harga Satuan", "Qty", "Subtotal"));
        cetakGarisPemisah('-', 74);

        for (int i = 0; i < jumlahItem; i++)
        {
            int idx = keranjangIndex[i];
            Console.WriteLine(string.Format("{0,-4}{1,-35}{2,14}{3,6}{4,15}",
                ((i + 1) + "."), nama[idx], ("Rp " + harga[idx]), keranjangQty[i], ("Rp " + keranjangSubtotal[i])));
        }
        cetakGarisPemisah('-', 74);
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "Total Belanja Kotor", totalTagihan));
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "TOTAL TAGIHAN BERSIH", totalTagihan));
        cetakGarisPemisah('-', 74);
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "Uang Tunai Diterima", uangBayar));
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "Uang Kembalian", uangKembalian));
        cetakGarisPemisah('=', 74);
        Console.WriteLine("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA");
        Console.WriteLine("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)");
        cetakGarisPemisah('-', 74);
        Console.WriteLine("INFORMASI & KEBIJAKAN TOKO:");
        Console.WriteLine("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).");
        Console.WriteLine("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.");
        cetakGarisPemisah('=', 74);
        Console.WriteLine();
    }

    /**
     * Prosedur 6: cetakLaporanRekapitulasi
     * Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari.
     */
    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuTutup)
    {
        cetakGarisPemisah('=', 74);
        Console.WriteLine("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR");
        cetakGarisPemisah('=', 74);
        Console.WriteLine("Waktu Penutupan Shift       : " + waktuTutup);
        Console.WriteLine("Kasir Bertugas              : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        Console.WriteLine("Jumlah Pelanggan Dilayani   : " + totalPelanggan + " Orang");
        Console.WriteLine("Total Omset Penjualan Bersih: Rp " + totalOmset);
        cetakGarisPemisah('=', 74);
    }

    // ========================================================================
    // SUBPROGRAM FUNGSI KALKULASI & UTILITAS ('return value')
    // ========================================================================

    /**
     * Fungsi 1: hitungSubtotal
     * Menghitung subtotal per item belanja (harga satuan x kuantitas).
     */
    static int hitungSubtotal(int harga, int kuantitas)
    {
        return harga * kuantitas;
    }

    /**
     * Fungsi 2: hitungKembalian
     * Menghitung uang kembalian pelanggan (uang bayar - total tagihan).
     */
    static int hitungKembalian(int totalTagihan, int uangBayar)
    {
        return uangBayar - totalTagihan;
    }

    /**
     * Fungsi 3: dapatkanWaktuSistem
     * Menyediakan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
     */
    static string dapatkanWaktuSistem()
    {
        return "16-11-2026 10:30:00";
    }

    // ========================================================================
    // SUBPROGRAM FUNGSI VALIDASI PREDIKAT ('bool')
    // ========================================================================
    // Catatan Aturan 13: Tipe logika di C# sama persis dengan C++, yakni kata kunci 'bool'.

    /**
     * Fungsi Predikat 1: isPilihanValid
     * Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
     */
    static bool isPilihanValid(int pilihan, int jumlahMaster)
    {
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    /**
     * Fungsi Predikat 2: isKuantitasValid
     * Memastikan kuantitas barang bernilai positif (> 0).
     */
    static bool isKuantitasValid(int kuantitas)
    {
        return (kuantitas > 0);
    }

    /**
     * Fungsi Predikat 3: isUangKurang
     * Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
     */
    static bool isUangKurang(int totalTagihan, int uangBayar)
    {
        return (uangBayar < totalTagihan);
    }

    /**
     * Fungsi Predikat 4: isKonfirmasiValid
     * Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
     */
    static bool isKonfirmasiValid(int konfirmasi)
    {
        return (konfirmasi == 1 || konfirmasi == 0);
    }

    // ========================================================================
    // HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
    // ========================================================================

    /**
     * Helper: bacaBilanganBulat
     * Membaca 1 baris input secara defensif dengan int.TryParse (kompatibel C# 5).
     * Mengembalikan true jika angka valid berhasil dibaca, dan mengisi isEof = true jika stdin habis.
     */
    static bool bacaBilanganBulat(out int nilai, out bool isEof)
    {
        // Console.ReadLine() membaca satu baris stdin dan mengembalikan null saat EOF
        string baris = Console.ReadLine();
        if (baris == null)
        {
            isEof = true;
            nilai = 0;
            return false;
        }
        isEof = false;
        // int.TryParse() mencoba konversi teks ke int tanpa melempar exception jika user mengetik huruf
        return int.TryParse(baris.Trim(), out nilai);
    }

    /**
     * Helper: bacaKonfirmasi
     * Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf/EOF.
     */
    static int bacaKonfirmasi(string prompt, string pesanError)
    {
        while (true)
        {
            // Console.Write() sama seperti 'cout <<' tanpa 'endl' di C++
            Console.Write(prompt);
            int konfirmasi;
            bool isEof;
            if (bacaBilanganBulat(out konfirmasi, out isEof))
            {
                if (isKonfirmasiValid(konfirmasi))
                {
                    Console.WriteLine();
                    return konfirmasi;
                }
            }
            if (isEof)
            {
                Console.WriteLine();
                return 0;
            }
            Console.WriteLine(pesanError);
        }
    }

    // ========================================================================
    // FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
    // ========================================================================

    /**
     * Fungsi Orkestrasi: layaniTransaksiPelanggan
     * Mengelola seluruh alur belanja 1 pelanggan secara mandiri dan terisolasi,
     * lalu mengembalikan (return) nominal tagihan bersih ke Main() untuk diakumulasi.
     */
    static int layaniTransaksiPelanggan(int nomorPelanggan, string[] kode, string[] nama,
                                        string[] kategori, int[] harga, int jumlahMaster)
    {
        // Buffer keranjang lokal: otomatis segar/bersih setiap kali fungsi sesi dipanggil
        const int MAX_KERANJANG = 50;
        int[] keranjangIndex    = new int[MAX_KERANJANG];
        int[] keranjangQty      = new int[MAX_KERANJANG];
        int[] keranjangSubtotal = new int[MAX_KERANJANG];
        int jumlahItem = 0;

        string waktuTransaksi = dapatkanWaktuSistem();
        Console.WriteLine(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + nomorPelanggan + " <<<");
        Console.WriteLine("Waktu Sistem : " + waktuTransaksi);
        cetakGarisPemisah('-', 74);

        tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster);

        int tambahBarangLagi = 1;
        while (tambahBarangLagi == 1)
        {
            int pilihanNomor = 0;
            int kuantitasBeli = 0;
            bool isEof;

            // 1. Validasi pilihan nomor produk via fungsi predikat isPilihanValid
            while (true)
            {
                Console.Write("Pilih Nomor Barang (1 - " + jumlahMaster + ") : ");
                if (bacaBilanganBulat(out pilihanNomor, out isEof) && isPilihanValid(pilihanNomor, jumlahMaster))
                {
                    break;
                }
                if (isEof)
                {
                    return 0;
                }
                Console.WriteLine(">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " + jumlahMaster + ".");
            }

            // 2. Validasi kuantitas beli via fungsi predikat isKuantitasValid
            while (true)
            {
                Console.Write("Masukkan Jumlah Kuantitas Beli : ");
                if (bacaBilanganBulat(out kuantitasBeli, out isEof) && isKuantitasValid(kuantitasBeli))
                {
                    break;
                }
                if (isEof)
                {
                    return 0;
                }
                Console.WriteLine(">> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!");
            }

            // 3. Hitung subtotal item dan simpan ke keranjang lokal
            int idx = pilihanNomor - 1;
            int subtotalItem = hitungSubtotal(harga[idx], kuantitasBeli);
            if (jumlahItem < MAX_KERANJANG)
            {
                keranjangIndex[jumlahItem]    = idx;
                keranjangQty[jumlahItem]      = kuantitasBeli;
                keranjangSubtotal[jumlahItem] = subtotalItem;
                jumlahItem++;
            }

            Console.WriteLine(">> Item berhasil ditambahkan: " + kuantitasBeli + " x Rp "
                + harga[idx] + " = Rp " + subtotalItem);
            Console.WriteLine();

            tambahBarangLagi = bacaKonfirmasi(
                "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
                ">> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai."
            );
        }

        // Hitung total belanja kotor (pada baseline dosen belum ada diskon)
        int totalBelanjaKotor = 0;
        for (int i = 0; i < jumlahItem; i++)
        {
            totalBelanjaKotor += keranjangSubtotal[i];
        }
        int totalTagihanBersih = totalBelanjaKotor;

        Console.WriteLine("Total Belanja Kotor                             : Rp " + totalBelanjaKotor);
        Console.WriteLine("TOTAL TAGIHAN BERSIH                            : Rp " + totalTagihanBersih);
        cetakGarisPemisah('-', 74);

        // Loop validasi uang pembayaran via fungsi predikat isUangKurang
        int uangPembayaran = 0;
        while (true)
        {
            Console.Write("Masukkan Uang Tunai Pembayaran (Rp) : ");
            bool isEof;
            if (bacaBilanganBulat(out uangPembayaran, out isEof))
            {
                if (!isUangKurang(totalTagihanBersih, uangPembayaran))
                {
                    break;
                }
                int selisihKurang = totalTagihanBersih - uangPembayaran;
                Console.WriteLine(">> [PERINGATAN]: Uang pembayaran kurang Rp " + selisihKurang + "! Silakan bayar ulang.");
            }
            else
            {
                if (isEof)
                {
                    return 0;
                }
                Console.WriteLine(">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!");
            }
        }

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);
        cetakStrukBelanja(nama, harga, keranjangIndex, keranjangQty, keranjangSubtotal,
            jumlahItem, totalTagihanBersih, uangPembayaran, uangKembalian, waktuTransaksi);

        return totalTagihanBersih;
    }

    // ========================================================================
    // FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
    // ========================================================================

    static void Main()
    {
        // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
        const int JUMLAH_MASTER = 4;
        string[] kodeBarang     = { "BRG09", "BRG12", "BRG01", "BRG16" };
        string[] namaBarang     = { "Kopi Bubuk Robusta Lampung 250 g", "Mie Instan Goreng Spesial 85 g", "Beras Ramos Pandan Wangi 5 kg", "Pasta Gigi Herbal" };
        string[] kategoriBarang = { "Minuman", "Makanan Cepat Saji", "Sembako", "Perlengkapan Rumah" };
        int[] hargaBarang       = { 22500, 3500, 72500, 12500 };
        int totalPelanggan = 0, totalOmset = 0, lanjutKasir = 1;

        // 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan
        tampilkanHeaderProgram();
        do
        {
            totalPelanggan++;
            totalOmset += layaniTransaksiPelanggan(totalPelanggan, kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);
            lanjutKasir = bacaKonfirmasi("[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
                                         ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.");
        } while (isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);

        // 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
        cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem());
        tampilkanFooterProgram();
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - Main() menginisialisasi 4 data master produk dan akumulator shift harian.
   - tampilkanHeaderProgram() mencetak identitas pengembang, mahasiswa, dan kelas.
   - Loop do-while menjalankan layaniTransaksiPelanggan() per pelanggan: menyiapkan
     keranjang lokal bersih, mencetak etalase, memvalidasi menu/qty/bayar dengan
     predikat boolean, mencetak struk, lalu mengembalikan total tagihan bersih.
   - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasi() dan
     tampilkanFooterProgram() menutup shift kasir secara rapi.

2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE C# 5 VS C++):
   - Wadah Class vs Paradigma Prosedural (Aturan 13.2 & 13.3):
     Sama seperti Java, C# mewajibkan subprogram berada di dalam class. Namun
     karena seluruh subprogram memakai 'static' dan tidak ada instansiasi objek
     bisnis, pendekatannya tetap prosedural modular. Di prosedural, data berdiri
     sebagai 'variabel' dan subprogram berdiri sebagai 'fungsi/prosedur', bukan
     'atribut/property' maupun 'method' milik objek.
   - Kompatibilitas Compiler C# 5 (.NET Framework 4.8 - csc.exe) (Aturan 21):
     Compiler bawaan Windows csc.exe v4.8 mendukung sintaks C# 5 (belum mendukung
     string interpolation '$"..."', expression-bodied '=>', atau inline 'out int x').
     Oleh karena itu, format teks memakai string.Format("{0,-48}", ...) dan
     konversi input memakai deklarasi terpisah 'int x; int.TryParse(..., out x)'.
   - Pengamanan Input Defensif: Console.ReadLine() + int.TryParse() (Aturan 21):
     Berbeda dengan C++ yang memakai cin >> + cin.ignore(), Console.ReadLine()
     mengembalikan null saat stdin EOF, sedangkan int.TryParse() mengembalikan
     false tanpa melempar FormatException jika user mengetik huruf.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Memakai fitur C# 6+ (seperti $"Rp {harga}" atau 'out int x') saat kompilasi
     memakai csc.exe .NET Framework 4.8 yang akan ditolak compiler.
   - Memanggil int.Parse(Console.ReadLine()) langsung tanpa TryParse dan tanpa
     cek null, yang menyebabkan FormatException / ArgumentNullException di EOF.
   - Menaruh seluruh logika keranjang belanja di dalam Main() sehingga melanggar
     batas Clean Main Architecture (<= 35 baris non-komentar).
   - Mendeklarasikan array keranjang sebagai field static class (global), yang
     membuat sisa item pelanggan sebelumnya bocor ke pelanggan berikutnya.
*/
