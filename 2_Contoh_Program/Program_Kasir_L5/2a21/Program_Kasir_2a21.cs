/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi C#
 * Bahasa       : C# 5 (.NET Framework 4.8 / csc.exe)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise Software & Desktop Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a21:
 * Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
 * pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
 * menggantikan ekspresi logika mentah yang panjang di dalam 'Main()':
 * 1. Pengenalan Fungsi Predikat ('bool'):
 *    Subprogram yang mengevaluasi kondisi tertentu dan hanya mengembalikan
 *    nilai kebenaran logika: 'true' (benar) atau 'false' (salah).
 * 2. Tiga Fungsi Predikat Baseline Dosen:
 *    a. IsPilihanValid(int pilihan, int jumlahMaster) -> bool:
 *       Memastikan nomor produk berada di rentang etalase yang tersedia.
 *    b. IsKuantitasValid(int kuantitas) -> bool:
 *       Memastikan jumlah pembelian minimal 1 unit.
 *    c. IsUangKurang(int totalTagihan, int uangBayar) -> bool:
 *       Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
 * 3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
 *    - Prosedur dekoratif: CetakGarisPemisah, TampilkanHeaderProgram,
 *      TampilkanFooterProgram, TampilkanEtalase (5 kolom).
 *    - Fungsi kalkulasi & waktu: HitungSubtotal, HitungKembalian,
 *      DapatkanWaktuSistem ("16-11-2026 10:30:00").
 * 4. Arsitektur Multi-Session POS: Tetap menggunakan perulangan 'do-while'
 *    untuk melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.
 *
 * JEMBATAN PEMAHAMAN C++ KE C# (ATURAN 13):
 * - Struktur Pembungkus ('class Program_Kasir_2a21'): Sama seperti Java dan
 *   berbeda dari C++ yang mengizinkan fungsi bebas di luar class, C# 5
 *   mewajibkan seluruh kode berada di dalam 'class'. Meski memakai 'class',
 *   program ini BELUM memakai konsep PBO/OOP (belum ada objek data); semua
 *   subprogram dibuat 'static' agar berfungsi sebagai prosedur/fungsi biasa.
 * - Tipe Data Logika: Sama persis dengan C++, tipe logika di C# ditulis 'bool'.
 * - Output Konsol: 'Console.WriteLine(...)' dan 'Console.Write(...)' adalah
 *   padanan dari 'cout << ... << endl' dan 'cout << ...' di C++. Untuk error
 *   fatal (EOF), 'Console.Error.WriteLine(...)' memetakan 'cerr << ...'.
 * - Kompatibilitas C# 5 (csc.exe v4.8): Menggunakan 'string.Format(...)' dan
 *   deklarasi variabel 'out' eksplisit sebelum 'int.TryParse(...)', serta
 *   blok 'return' biasa (tanpa fitur C# 6+ seperti interpolasi string atau '=>').
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh acuan dosen ini hanya menampilkan:
 * - Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
 *   non-sekuensial baru.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
 *   mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).
 *
 * ============================================================================
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - MICROSOFT .NET)
 * ============================================================================
 * Berdasarkan Microsoft C# / .NET Coding Conventions:
 * 1. Nama Class ('Program_Kasir_2a21') dan Method/Subprogram ('IsPilihanValid',
 *    'TampilkanEtalase', 'Main') menggunakan 'PascalCase' (huruf awal tiap
 *    kata kapital). Khusus fungsi predikat tetap diawali auxiliary verb
 *    seperti 'Is...', 'Has...', atau 'Can...' (padanan 'isPilihanValid' C++).
 * 2. Variabel lokal dan parameter formal menggunakan 'camelCase' (contoh:
 *    'pilihanNomor', 'totalTagihan').
 * 3. Konstanta ('const') di .NET umumnya memakai 'PascalCase', namun untuk
 *    keseragaman lintas-bahasa (C++/Java/Kotlin) konstanta batas memakai
 *    'UPPER_SNAKE_CASE' ('JUMLAH_MASTER', 'MAX_KERANJANG').
 *    Catatan Kompromi Aturan 12 vs 4.3: Variabel template identitas wajib
 *    ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *    'versiProgram') tetap ditulis dalam 'camelCase' agar konsisten dengan
 *    kontrak template lintas-bahasa (Aturan 12).
 * ============================================================================
 */

using System;                     // Pustaka dasar .NET (Console, Environment, String) - padanan <iostream> & <string> C++
using System.Collections.Generic; // Pustaka Queue<string> untuk antrean token input agar perilaku input identik 'cin >>' C++

class Program_Kasir_2a21
{
    // Antrean token baris untuk meniru cara 'cin >>' C++ membaca angka lintas spasi/baris
    private static readonly Queue<string> tokenInput = new Queue<string>();

    // ========================================================================
    // DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
    // ========================================================================

    /**
     * Predikat 1: IsPilihanValid
     * Mengecek apakah nomor menu produk masuk rentang 1..jumlahMaster.
     * Return: true jika valid, false jika di luar jangkauan etalase.
     */
    static bool IsPilihanValid(int pilihan, int jumlahMaster)
    {
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    /**
     * Predikat 2: IsKuantitasValid
     * Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
     * Return: true jika kuantitas > 0, false jika 0 atau negatif.
     */
    static bool IsKuantitasValid(int kuantitas)
    {
        return (kuantitas > 0);
    }

    /**
     * Predikat 3: IsUangKurang
     * Mengecek apakah nominal uang tunai pelanggan masih di bawah total tagihan.
     * Return: true jika uangBayar < totalTagihan (belum lunas), false jika cukup/lebih.
     */
    static bool IsUangKurang(int totalTagihan, int uangBayar)
    {
        return (uangBayar < totalTagihan);
    }

    // ========================================================================
    // DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN ('void')
    // ========================================================================

    /**
     * Prosedur 1: CetakGarisPemisah
     * Mencetak garis pembatas visual konsol sesuai karakter dan panjang yang diminta.
     */
    static void CetakGarisPemisah(char karakter, int panjang)
    {
        // new string(karakter, panjang) mengulang karakter secara efisien dalam 1 baris
        Console.WriteLine(new string(karakter, panjang));
    }

    /**
     * Prosedur 2: TampilkanHeaderProgram
     * Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
     */
    static void TampilkanHeaderProgram(string namaPengembang,
                                       string namaMahasiswa,
                                       string npmMahasiswa,
                                       string kelasMahasiswa,
                                       string versiProgram)
    {
        CetakGarisPemisah('=', 65);
        Console.WriteLine("             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)");
        Console.WriteLine("  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding");
        CetakGarisPemisah('=', 65);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("Versi      : " + versiProgram + " (Baseline Prosedural Menuju PBO)");
        CetakGarisPemisah('-', 65);
        Console.WriteLine();
    }

    /**
     * Prosedur 3: TampilkanFooterProgram
     * Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
     */
    static void TampilkanFooterProgram(string namaPengembang,
                                       string namaMahasiswa,
                                       string npmMahasiswa,
                                       string kelasMahasiswa,
                                       string versiProgram)
    {
        Console.WriteLine();
        CetakGarisPemisah('=', 65);
        Console.WriteLine("                  STATUS SESI KASIR TELAH DITUTUP");
        CetakGarisPemisah('=', 65);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("Status     : Sesi Shift Kasir Berakhir dengan Aman (" + versiProgram + ")");
        CetakGarisPemisah('=', 65);
    }

    /**
     * Prosedur 4: TampilkanEtalase (Katalog Produk 5 Kolom Baseline)
     * Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
     */
    static void TampilkanEtalase(string[] kode,
                                 string[] nama,
                                 string[] kategori,
                                 int[] harga,
                                 int jumlahMaster)
    {
        Console.WriteLine("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        CetakGarisPemisah('-', 83);
        // Composite formatting C# ({indeks,lebar}): negatif = rata kiri, positif = rata kanan
        Console.WriteLine(string.Format("{0,-4}{1,-10}{2,-26}{3,-20}{4,23}",
            "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan"));
        CetakGarisPemisah('-', 83);

        for (int i = 0; i < jumlahMaster; i++)
        {
            Console.WriteLine(string.Format("{0,-4}{1,-10}{2,-26}{3,-20}{4,17}{5,6}",
                (i + 1), kode[i], nama[i], kategori[i], "Rp ", harga[i]));
        }
        CetakGarisPemisah('-', 83);
        Console.WriteLine();
    }

    // ========================================================================
    // DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
    // ========================================================================

    /**
     * Fungsi 1: HitungSubtotal
     * Mengalikan harga satuan dengan kuantitas beli untuk mendapatkan subtotal item.
     */
    static int HitungSubtotal(int harga, int kuantitas)
    {
        return harga * kuantitas;
    }

    /**
     * Fungsi 2: HitungKembalian
     * Menghitung sisa uang kembalian pelanggan dari selisih bayar dan tagihan.
     */
    static int HitungKembalian(int totalTagihan, int uangBayar)
    {
        return uangBayar - totalTagihan;
    }

    /**
     * Fungsi 3: DapatkanWaktuSistem
     * Mengembalikan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
     */
    static string DapatkanWaktuSistem()
    {
        return "16-11-2026 10:30:00";
    }

    // ========================================================================
    // PROSEDUR PEMBANTU INPUT AMAN & TAMPILAN STRUK (MODULARITAS 2a21)
    // ========================================================================

    /**
     * Fungsi Utilitas: BacaBilanganBulat
     * Membaca bilangan bulat secara aman; menangani EOF dengan exit code 1 dan
     * membersihkan sisa baris jika user mengetik karakter non-numerik.
     */
    static int BacaBilanganBulat(string prompt, string pesanEof, string pesanNonNumerik)
    {
        while (true)
        {
            Console.Write(prompt);

            while (tokenInput.Count == 0)
            {
                string baris = Console.ReadLine();
                if (baris == null)
                {
                    Console.Error.WriteLine();
                    Console.Error.WriteLine(pesanEof);
                    Environment.Exit(1); // Padanan 'return 1;' di main() C++
                }
                string[] potongan = baris.Split(new char[] { ' ', '\t', '\r' }, StringSplitOptions.RemoveEmptyEntries);
                for (int i = 0; i < potongan.Length; i++)
                {
                    tokenInput.Enqueue(potongan[i]);
                }
            }

            string token = tokenInput.Dequeue();
            int hasilParse; // Di C# 5 variabel 'out' wajib dideklarasikan sebelum int.TryParse
            if (int.TryParse(token, out hasilParse))
            {
                return hasilParse;
            }

            // Buang sisa token pada baris yang sama (padanan cin.ignore(..., '\n') di C++)
            tokenInput.Clear();
            Console.WriteLine(pesanNonNumerik);
        }
    }

    /**
     * Fungsi Utilitas: BacaKonfirmasiBiner
     * Memastikan user hanya mengetik 1 atau 0 untuk konfirmasi menu cepat.
     */
    static int BacaKonfirmasiBiner(string prompt, string pesanEof, string pesanTidakValid)
    {
        while (true)
        {
            int nilai = BacaBilanganBulat(prompt, pesanEof, pesanTidakValid);
            if (nilai == 1 || nilai == 0)
            {
                Console.WriteLine();
                return nilai;
            }
            Console.WriteLine(pesanTidakValid);
        }
    }

    /**
     * Prosedur Pencetak Struk Nota Belanja Fisik Konsumen
     * Memisahkan detail tampilan struk agar fungsi Main() tetap ringkas dan fokus.
     */
    static void CetakStrukTransaksi(string waktuTransaksi,
                                    string namaMahasiswa,
                                    string npmMahasiswa,
                                    string[] namaBarang,
                                    int[] hargaBarang,
                                    int[] keranjangIndexMaster,
                                    int[] keranjangKuantitas,
                                    int[] keranjangSubtotal,
                                    int jumlahItemKeranjang,
                                    int totalBelanjaKotor,
                                    int totalTagihanBersih,
                                    int uangPembayaran,
                                    int uangKembalian)
    {
        Console.WriteLine();
        CetakGarisPemisah('-', 65);
        Console.WriteLine("                            WARUNG MAKMUR JAYA");
        Console.WriteLine("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine("                   (Seputaran Kampus Teknokrat Indonesia)");
        CetakGarisPemisah('-', 65);
        Console.WriteLine("Waktu Transaksi : " + waktuTransaksi);
        Console.WriteLine("Kasir Bertugas  : " + namaMahasiswa + " (" + npmMahasiswa + ")");
        CetakGarisPemisah('-', 65);
        Console.WriteLine(string.Format("{0,-4}{1,-26}{2,14}{3,6}{4,15}",
            "No.", "Nama Barang", "Harga Satuan", "Qty", "Subtotal"));
        CetakGarisPemisah('-', 65);

        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            int idx = keranjangIndexMaster[i];
            Console.WriteLine(string.Format("{0,-4}{1,-26}{2,8}{3,6}{4,6}{5,9}{6,6}",
                ((i + 1) + "."), namaBarang[idx], "Rp ", hargaBarang[idx],
                keranjangKuantitas[i], "Rp ", keranjangSubtotal[i]));
        }

        CetakGarisPemisah('-', 65);
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "Total Belanja Kotor", totalBelanjaKotor));
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "TOTAL TAGIHAN BERSIH", totalTagihanBersih));
        CetakGarisPemisah('-', 65);
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "Uang Tunai Diterima", uangPembayaran));
        Console.WriteLine(string.Format("{0,-48}: Rp {1}", "Uang Kembalian", uangKembalian));
        CetakGarisPemisah('=', 65);
        Console.WriteLine("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA");
        Console.WriteLine("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)");
        CetakGarisPemisah('-', 65);
        Console.WriteLine("INFORMASI & KEBIJAKAN TOKO:");
        Console.WriteLine("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).");
        Console.WriteLine("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.");
        CetakGarisPemisah('=', 65);
        Console.WriteLine();
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
    // ========================================================================

    static void Main()
    {
        // --------------------------------------------------------------------
        // 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
        // --------------------------------------------------------------------
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 2a21";

        // --------------------------------------------------------------------
        // 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
        // --------------------------------------------------------------------
        const int JUMLAH_MASTER = 4;
        string[] kodeBarang = { "BRG05", "BRG08", "BRG17", "BRG02" };
        string[] namaBarang = {
            "Gula Pasir Kristal 1 kg",
            "Susu UHT Cokelat 1 L",
            "Sabun Mandi Cair 450 ml",
            "Beras RojoLele Super 5 kg"
        };
        string[] kategoriBarang = { "Sembako", "Minuman", "Perlengkapan", "Sembako" };
        int[] hargaBarang       = { 17500, 18000, 22000, 68000 };

        // --------------------------------------------------------------------
        // 3. Variabel Akumulator Sesi Kasir Harian
        // --------------------------------------------------------------------
        int totalPelangganDilayani = 0;
        int totalOmsetHarian = 0;
        int lanjutSesiKasir = 1;

        TampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        // --------------------------------------------------------------------
        // 4. Perulangan Multi-Session Kasir (do-while Loop)
        // --------------------------------------------------------------------
        do
        {
            totalPelangganDilayani++;

            // Buffer keranjang belanja di-reset bersih setiap awal sesi pelanggan
            const int MAX_KERANJANG = 50;
            int[] keranjangIndexMaster = new int[MAX_KERANJANG];
            int[] keranjangKuantitas   = new int[MAX_KERANJANG];
            int[] keranjangSubtotal    = new int[MAX_KERANJANG];
            int jumlahItemKeranjang = 0;

            string waktuTransaksi = DapatkanWaktuSistem();

            Console.WriteLine(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + totalPelangganDilayani + " <<<");
            Console.WriteLine("Waktu Sistem : " + waktuTransaksi);
            CetakGarisPemisah('-', 65);

            TampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

            // ----------------------------------------------------------------
            // 5. Input Item Belanja Pelanggan dengan Predikat Guarding
            // ----------------------------------------------------------------
            int tambahBarangLagi = 1;

            while (tambahBarangLagi == 1)
            {
                if (jumlahItemKeranjang >= MAX_KERANJANG)
                {
                    Console.WriteLine(">> [INFO]: Kapasitas keranjang sesi ini sudah penuh (" + MAX_KERANJANG + " item).");
                    break;
                }

                // Guarding nomor barang menggunakan fungsi predikat IsPilihanValid()
                int pilihanNomor;
                while (true)
                {
                    int inputPilihan = BacaBilanganBulat(
                        "Pilih Nomor Barang (1 - " + JUMLAH_MASTER + ") : ",
                        ">> [ERROR]: Aliran input berakhir (EOF) saat memilih barang.",
                        ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " + JUMLAH_MASTER + "."
                    );
                    if (IsPilihanValid(inputPilihan, JUMLAH_MASTER))
                    {
                        pilihanNomor = inputPilihan;
                        break;
                    }
                    Console.WriteLine(">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " + JUMLAH_MASTER + ".");
                }

                // Guarding kuantitas menggunakan fungsi predikat IsKuantitasValid()
                int kuantitasBeli;
                while (true)
                {
                    int inputKuantitas = BacaBilanganBulat(
                        "Masukkan Jumlah Kuantitas Beli : ",
                        ">> [ERROR]: Aliran input berakhir (EOF) saat mengisi kuantitas.",
                        ">> [PERINGATAN]: Kuantitas minimal 1 unit!"
                    );
                    if (IsKuantitasValid(inputKuantitas))
                    {
                        kuantitasBeli = inputKuantitas;
                        break;
                    }
                    Console.WriteLine(">> [PERINGATAN]: Kuantitas minimal 1 unit!");
                }

                // Hitung subtotal lewat fungsi HitungSubtotal() lalu catat ke buffer
                int indexTerpilih = pilihanNomor - 1;
                int subtotalItem = HitungSubtotal(hargaBarang[indexTerpilih], kuantitasBeli);

                keranjangIndexMaster[jumlahItemKeranjang] = indexTerpilih;
                keranjangKuantitas[jumlahItemKeranjang]   = kuantitasBeli;
                keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
                jumlahItemKeranjang++;

                Console.WriteLine(">> Item berhasil ditambahkan: " + kuantitasBeli + " x Rp "
                    + hargaBarang[indexTerpilih] + " = Rp " + subtotalItem);
                Console.WriteLine();

                // Konfirmasi apakah pelanggan menambah item lagi (1 / 0)
                tambahBarangLagi = BacaKonfirmasiBiner(
                    "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
                    ">> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi belanja.",
                    ">> [PERINGATAN]: Ketik 1 untuk tambah, atau 0 jika selesai."
                );
            }

            // ----------------------------------------------------------------
            // 6. Kalkulasi Total Tagihan Sesi (Baseline Dosen Tanpa Diskon)
            // ----------------------------------------------------------------
            int totalBelanjaKotor = 0;
            for (int i = 0; i < jumlahItemKeranjang; i++)
            {
                totalBelanjaKotor += keranjangSubtotal[i];
            }
            int totalTagihanBersih = totalBelanjaKotor;

            Console.WriteLine("Total Belanja Kotor                             : Rp " + totalBelanjaKotor);
            Console.WriteLine("TOTAL TAGIHAN BERSIH                            : Rp " + totalTagihanBersih);
            CetakGarisPemisah('-', 65);

            // ----------------------------------------------------------------
            // 7. Pembayaran Tunai & Guarding Uang Kurang via IsUangKurang()
            // ----------------------------------------------------------------
            int uangPembayaran;
            while (true)
            {
                int inputBayar = BacaBilanganBulat(
                    "Masukkan Uang Tunai Pembayaran (Rp) : ",
                    ">> [ERROR]: Aliran input berakhir (EOF) saat memasukkan pembayaran.",
                    ">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!"
                );
                if (!IsUangKurang(totalTagihanBersih, inputBayar))
                {
                    uangPembayaran = inputBayar;
                    break;
                }
                int selisihKurang = totalTagihanBersih - inputBayar;
                Console.WriteLine(">> [PERINGATAN]: Uang pembayaran kurang Rp " + selisihKurang + "! Silakan bayar ulang.");
            }

            int uangKembalian = HitungKembalian(totalTagihanBersih, uangPembayaran);

            // ----------------------------------------------------------------
            // 8. Cetak Struk & Akumulasi Omset Harian
            // ----------------------------------------------------------------
            CetakStrukTransaksi(waktuTransaksi, namaMahasiswa, npmMahasiswa,
                namaBarang, hargaBarang,
                keranjangIndexMaster, keranjangKuantitas, keranjangSubtotal,
                jumlahItemKeranjang, totalBelanjaKotor, totalTagihanBersih,
                uangPembayaran, uangKembalian);

            totalOmsetHarian += totalTagihanBersih;

            // Konfirmasi lanjut ke sesi pelanggan berikutnya atau tutup shift kasir
            lanjutSesiKasir = BacaKonfirmasiBiner(
                "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
                ">> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi sesi kasir.",
                ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir."
            );

        } while (lanjutSesiKasir == 1);

        // --------------------------------------------------------------------
        // 9. Laporan Rekapitulasi Shift Kasir & Footer Program
        // --------------------------------------------------------------------
        CetakGarisPemisah('=', 65);
        Console.WriteLine("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR");
        CetakGarisPemisah('=', 65);
        Console.WriteLine("Waktu Penutupan Shift       : " + DapatkanWaktuSistem());
        Console.WriteLine("Kasir Bertugas              : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")");
        Console.WriteLine("Jumlah Pelanggan Dilayani   : " + totalPelangganDilayani + " Transaksi");
        Console.WriteLine("Total Omset Penjualan Bersih: Rp " + totalOmsetHarian);
        CetakGarisPemisah('=', 65);

        TampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - Main() menginisialisasi template identitas Aturan 12 dan 4 item master
     baseline ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - TampilkanHeaderProgram() mencetak identitas pengembang dan mahasiswa.
   - Loop 'do-while' menjalankan sesi transaksi per pelanggan:
     * Buffer keranjang di-reset lokal di awal sesi agar tidak bocor antar sesi.
     * TampilkanEtalase() mencetak katalog 5 kolom memakai string.Format().
     * Input nomor barang, kuantitas, dan uang bayar dijaga oleh predikat
       'IsPilihanValid()', 'IsKuantitasValid()', dan 'IsUangKurang()'.
     * 'HitungSubtotal()' dan 'HitungKembalian()' menghitung nilai transaksi.
     * 'CetakStrukTransaksi()' mencetak nota ritel lengkap; omset ditambahkan.
   - Saat kasir memilih '0', laporan rekapitulasi shift dan footer dicetak.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
   - Tipe 'bool' di C# (.NET System.Boolean) vs C++:
     Seperti C++, C# menyingkat tipe kebenaran menjadi 'bool', tetapi sifatnya
     ketat (strict): angka 1 atau 0 tidak bisa otomatis dipakai dalam kondisi
     'if (1)' karena hanya menerima nilai 'true'/'false'.
   - Kompatibilitas C# 5 (csc.exe v4.8):
     Compiler C# 5 bawaan .NET Framework 4.8 belum mendukung fitur modern
     seperti string interpolation, expression-bodied method, maupun deklarasi
     inline variabel 'out'. Karena itu kita memakai 'string.Format()' dan
     mendeklarasikan 'int hasilParse;' sebelum 'int.TryParse(token, out hasilParse)'.
     (Catatan: Jika nanti di versi File I/O memakai StreamWriter, gunakan
     'new System.Text.UTF8Encoding(false)' agar berkas bebas 3-byte UTF-8 BOM).
   - Penanganan EOF dengan 'Environment.Exit(1)':
     Saat 'Console.ReadLine()' mengembalikan 'null' (EOF), 'Console.Error'
     mencetak pesan error ke stderr lalu 'Environment.Exit(1)' menutup proses
     dengan kode error 1 (padanan 'return 1;' di main() C++).
   - Queue<string> untuk Simulasi Aliran Token 'cin >>':
     Dengan antrean token, program tetap aman baik saat menerima input satu
     angka per baris maupun beberapa angka dipisahkan spasi, serta bersih saat
     membuang sisa baris yang salah ketik.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Memakai fitur C# 6+ saat dikompilasi di csc.exe v4.8: Memakai interpolasi
     string atau '=>' akan langsung memicu error kompilasi CS1056/CS1519.
   - Memakai 'int.Parse()' tanpa 'int.TryParse()': Jika user mengetik huruf,
     'int.Parse()' melempar 'FormatException' dan membuat program langsung crash.
   - Lupa mengecek 'baris == null' pada 'Console.ReadLine()': Saat input
     berasal dari pipe/file yang mencapai EOF, tanpa cek null program bisa
     terjebak infinite loop atau NullReferenceException.
   - Menganggap 'class Program_Kasir_2a21' sudah berparadigma PBO:
     Sama seperti Java di versi 2a21, pembungkus class di sini hanya syarat
     sintaks C#; seluruh method masih 'static' prosedural.
*/
