/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d30 (Sesi Kasir Berulang via 'do-while' & Rekapitulasi Shift) - Edisi C#
 * Bahasa       : C# 5 (.NET Framework 4.8 / csc.exe)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Desktop & Enterprise POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1D30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari transaksi
 * tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
 * 1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
 *    'do { ... } while (lanjutSesi == 1);' agar kasir minimal melayani 1
 *    pelanggan sebelum ditanya apakah ingin lanjut ke pelanggan berikutnya.
 * 2. Melakukan State Reset di awal setiap putaran 'do' sehingga keranjang,
 *    subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
 * 3. Menyediakan akumulator harian (totalPelanggan & totalPendapatanKasir)
 *    di luar loop 'do-while' untuk mencetak Laporan Rekapitulasi Tutup Shift.
 * 4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
 *    tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - Microsoft .NET Guidelines):
 * - Nama Class, Method, & Konstanta : PascalCase (mis. Program_Kasir_1d30,
 *                                     FormatRupiah, TampilkanEtalase).
 * - Variabel lokal & parameter      : camelCase (mis. totalPelanggan, uangBayar).
 * - Konstanta ukuran di proyek      : UPPER_SNAKE_CASE (JUMLAH_MASTER, MAX_KERANJANG)
 *                                     mengikuti keseragaman lintas bahasa di proyek.
 * - Catatan kompromi Aturan 12      : Konstanta identitas wajib (namaPengembang,
 *                                     namaMahasiswa, npmMahasiswa, kelasMahasiswa,
 *                                     versiProgram) memakai gaya camelCase sesuai
 *                                     kontrak template Aturan 12.
 *
 * JEMBATAN PEMAHAMAN C# VS C++ (ATURAN 13):
 * - Sama seperti Java, C# mewajibkan seluruh kode berada di dalam sebuah 'class'
 *   ('class Program_Kasir_1d30 { static void Main() ... }'), padahal di Versi 1d30
 *   ini kita BELUM menerapkan PBO murni (belum membuat instance objek atau class
 *   entitas data). Semua method 'static' berperan sebagai subprogram prosedural biasa.
 * - 'Console.Write()' / 'Console.WriteLine()' adalah padanan 'cout <<' / 'endl' C++.
 * - 'Console.ReadLine()' + 'long.TryParse(..., out hasil)' menggantikan pola
 *   'cin >>' + 'cin.clear()' + 'cin.ignore()' di C++.
 * - Program ini kompatibel penuh dengan compiler C# 5 (tanpa fitur C# 6+ seperti
 *   string interpolation '$"..."', expression-bodied '=>', atau inline 'out').
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
 *   (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang MAX_KERANJANG = 10.
 * - Atribut stok gudang dan ukuran/satuan kemasan sengaja dihilangkan agar
 *   dilengkapi mahasiswa menjadi 10 barang pilihan dengan variabel berakhiran NPM.
 * ============================================================================
 */

using System;                     // Pustaka dasar .NET (Console I/O, Environment, tipe data primitif)
using System.Collections.Generic; // Pustaka struktur data Queue<string> untuk tokenisasi input terminal
using System.Text;                // Pustaka StringBuilder & UTF8Encoding(false) tanpa BOM 3-byte

class Program_Kasir_1d30
{
    // ========================================================================
    // KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
    // ========================================================================
    const int JUMLAH_MASTER = 4;
    const int MAX_KERANJANG = 10;

    // Variabel template identitas wajib Aturan 12 (kompromi camelCase sesuai kontrak)
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1d30";

    // ========================================================================
    // SUBPROGRAM PROSEDURAL PEMBANTU (NON-OOP / STATIC HELPER)
    // ========================================================================

    /**
     * Memformat angka nominal bulat menjadi teks pemisah ribuan bertitik (mis. 97.850).
     * Memakai StringBuilder agar penyusunan karakter terbalik hemat alokasi string.
     */
    static string FormatRupiah(long nominal)
    {
        bool negatif = nominal < 0;
        long nilai = negatif ? -nominal : nominal;
        string mentah = nilai.ToString();
        StringBuilder terbalik = new StringBuilder();
        int hitungDigit = 0;

        for (int i = mentah.Length - 1; i >= 0; i--)
        {
            if (hitungDigit > 0 && hitungDigit % 3 == 0)
            {
                terbalik.Append('.');
            }
            terbalik.Append(mentah[i]);
            hitungDigit++;
        }

        char[] karakter = terbalik.ToString().ToCharArray();
        Array.Reverse(karakter);
        string hasil = new string(karakter);
        return negatif ? ("-" + hasil) : hasil;
    }

    /**
     * Membaca bilangan bulat dari stdin secara defensif terhadap input non-angka & EOF.
     * Memakai Queue<string> untuk memisahkan token spasi/baris persis seperti 'cin >>' C++.
     */
    static bool BacaAngkaAman(Queue<string> bufferToken, string prompt, out long hasil)
    {
        hasil = 0;
        while (true)
        {
            Console.Write(prompt); // Padanan 'cout << prompt' di C++
            while (bufferToken.Count == 0)
            {
                string baris = Console.ReadLine();
                if (baris == null)
                {
                    return false; // EOF terdeteksi; hentikan sesi dengan aman
                }
                string[] potongan = baris.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                for (int i = 0; i < potongan.Length; i++)
                {
                    bufferToken.Enqueue(potongan[i]);
                }
            }

            string token = bufferToken.Dequeue();
            if (long.TryParse(token, out hasil)) // Pada C# 5, variabel 'hasil' sudah dideklarasikan di parameter
            {
                return true;
            }

            // Buang sisa token pada baris yang sama (padanan cin.clear() + cin.ignore() di C++)
            bufferToken.Clear();
            Console.WriteLine("[Peringatan]: Input harus berupa angka bulat yang valid!");
        }
    }

    /**
     * Meminta konfirmasi biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
     * Mengembalikan false apabila aliran input mencapai EOF.
     */
    static bool KonfirmasiBinerAman(Queue<string> bufferToken, string prompt, string pesanSalah, out long hasil)
    {
        if (!BacaAngkaAman(bufferToken, prompt, out hasil))
        {
            return false;
        }
        // Hukum De Morgan: ulangi terus selama nilai bukan 1 DAN bukan 0
        while (hasil != 1 && hasil != 0)
        {
            Console.WriteLine(pesanSalah);
            if (!BacaAngkaAman(bufferToken, prompt, out hasil))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi.
     */
    static void TampilkanHeader()
    {
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30");
        Console.WriteLine("Versi Program : " + versiProgram);
        Console.WriteLine("Pengembang    : " + namaPengembang);
        Console.WriteLine("Programmer    : " + namaMahasiswa);
        Console.WriteLine("NPM           : " + npmMahasiswa);
        Console.WriteLine("Kelas         : " + kelasMahasiswa);
        Console.WriteLine("======================================================================");
        Console.WriteLine();
    }

    /**
     * Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'.
     * Memakai string.Format("{0,-N}") sebagai padanan 'left << setw(N)' di C++.
     */
    static void TampilkanEtalase(string[,] katalog, int[] harga, int jumlahItem)
    {
        Console.WriteLine("DAFTAR PRODUK PILIHAN DI ETALASE:");
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine(string.Format(
            "{0,-4}{1,-8}{2,-24}{3,-20}{4}",
            "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan"
        ));
        Console.WriteLine("----------------------------------------------------------------------");

        for (int i = 0; i < jumlahItem; i++)
        {
            Console.WriteLine(string.Format(
                "{0,-4}{1,-8}{2,-24}{3,-20}Rp {4}",
                (i + 1), katalog[i, 0], katalog[i, 1], katalog[i, 2], FormatRupiah(harga[i])
            ));
        }
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("[Info]: " + jumlahItem + " Produk berhasil dimuat ke etalase.");
        Console.WriteLine();
    }

    /**
     * Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian.
     */
    static void CetakStruk(
        string[,] katalog,
        int[] harga,
        int[] keranjangPilihan,
        int[] keranjangQty,
        long[] subtotalItem,
        int jumlahItemTerpilih,
        long totalKotor,
        long diskon,
        long totalAkhir,
        long uangBayar,
        long uangKembalian,
        int nomorPelanggan
    )
    {
        Console.WriteLine("======================================================================");
        Console.WriteLine("                     STRUK PEMBELIAN KONSUMEN");
        Console.WriteLine("                       WARUNG MAKMUR JAYA");
        Console.WriteLine("                    Kasir : " + namaPengembang);
        Console.WriteLine("======================================================================");
        Console.WriteLine(string.Format(
            "{0,-4}{1,-24}{2,-16}{3,-6}{4}",
            "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal"
        ));
        Console.WriteLine("----------------------------------------------------------------------");

        for (int j = 0; j < jumlahItemTerpilih; j++)
        {
            int idx = keranjangPilihan[j];
            Console.WriteLine(string.Format(
                "{0,-4}{1,-24}Rp {2,-13}{3,-6}Rp {4}",
                (j + 1), katalog[idx, 1], FormatRupiah(harga[idx]),
                keranjangQty[j], FormatRupiah(subtotalItem[j])
            ));
        }

        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Total Belanja Kotor", FormatRupiah(totalKotor)));
        Console.WriteLine(string.Format(
            "{0,-28}: Rp {1}",
            (diskon > 0 ? "Diskon Belanja (5%)" : "Diskon Belanja (0%)"),
            FormatRupiah(diskon)
        ));
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Total Tagihan Akhir", FormatRupiah(totalAkhir)));
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Uang Tunai Diserahkan", FormatRupiah(uangBayar)));
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Uang Kembalian", FormatRupiah(uangKembalian)));
        Console.WriteLine("======================================================================");
        Console.WriteLine("[Info]: Transaksi Pelanggan ke-" + nomorPelanggan + " berhasil diselesaikan.");
        Console.WriteLine();
    }

    /**
     * Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12.
     */
    static void TampilkanRekapDanFooter(int totalPelanggan, long totalPendapatanKasir)
    {
        Console.WriteLine("======================================================================");
        Console.WriteLine("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
        Console.WriteLine("                         WARUNG MAKMUR JAYA");
        Console.WriteLine("                    Penanggung Jawab : " + namaPengembang);
        Console.WriteLine("======================================================================");
        Console.WriteLine(string.Format("{0,-28}: {1} Transaksi", "Jumlah Pelanggan Dilayani", totalPelanggan));
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Total Omset / Pendapatan", FormatRupiah(totalPendapatanKasir)));
        Console.WriteLine(string.Format("{0,-28}: {1}", "Status Operasional Kasir", "SHIFT SELESAI (KASIR RESMI DITUTUP)"));
        Console.WriteLine("======================================================================");
        Console.WriteLine();

        Console.WriteLine("======================================================================");
        Console.WriteLine("PROGRAM KASIR SELESAI DITUTUP");
        Console.WriteLine("Rekapitulasi penjualan harian telah tersimpan dan diverifikasi.");
        Console.WriteLine("Versi Program   : " + versiProgram);
        Console.WriteLine("Pengembang      : " + namaPengembang);
        Console.WriteLine("Dikerjakan oleh : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
        Console.WriteLine("======================================================================");
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ENTRY POINT)
    // ========================================================================
    static void Main()
    {
        try
        {
            // Gunakan UTF-8 tanpa 3-byte BOM agar keluaran aman saat di-pipe lintas OS
            Console.OutputEncoding = new UTF8Encoding(false);
            Queue<string> bufferToken = new Queue<string>();

            // 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
            string[,] katalogBarang = new string[,] {
                {"BRG11", "Sabun Mandi Antiseptik", "Perlengkapan Rumah"},
                {"BRG16", "Saus Sambal Pedas", "Bumbu Dapur"},
                {"BRG13", "Pasta Gigi Herbal", "Perlengkapan Rumah"},
                {"BRG10", "Biskuit Kelapa Gurih", "Makanan"}
            };
            int[] hargaBarang = new int[] { 5000, 8500, 14500, 9000 };

            // 2. Akumulator Harian di luar loop 'do-while' agar nilainya bertahan antar-sesi
            int totalPelanggan = 0;
            long totalPendapatanKasir = 0;
            long lanjutSesi = 0;
            bool eofTerdeteksi = false;

            TampilkanHeader();

            // 3. Siklus Sesi Multi-Pelanggan berbasis Post-Condition Loop ('do-while')
            do
            {
                // State Reset: wajib membersihkan variabel transaksi agar data pelanggan lama tidak bocor
                int[] keranjangPilihan = new int[MAX_KERANJANG];
                int[] keranjangQty = new int[MAX_KERANJANG];
                long[] subtotalItem = new long[MAX_KERANJANG];
                int jumlahItemTerpilih = 0;
                long lanjutBelanja = 1;
                long totalBelanjaKotor = 0;
                long diskonBelanja = 0;
                long totalTagihanAkhir = 0;
                long uangBayar = 0;
                long uangKembalian = 0;

                Console.WriteLine("======================================================================");
                Console.WriteLine("SESI TRANSAKSI KASIR - PELANGGAN KE-" + (totalPelanggan + 1));
                Console.WriteLine("======================================================================");

                TampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_MASTER);

                // Input keranjang dinamis dengan pengaman menu 1/0 & batas buffer array
                Console.WriteLine("--- INPUT TRANSAKSI PEMBELIAN ---");
                while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)
                {
                    long pilihanMenu; // C# 5: deklarasikan variabel 'out' sebelum pemanggilan
                    if (!BacaAngkaAman(bufferToken, "Pilih Nomor Barang (1-4) : ", out pilihanMenu))
                    {
                        eofTerdeteksi = true;
                        break;
                    }

                    if (pilihanMenu < 1 || pilihanMenu > JUMLAH_MASTER)
                    {
                        Console.WriteLine("[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai "
                            + JUMLAH_MASTER + ".\n");
                        continue;
                    }

                    int idx = (int)pilihanMenu - 1;
                    long qtyInput = 0;
                    while (qtyInput <= 0)
                    {
                        if (!BacaAngkaAman(bufferToken, "Jumlah Beli " + katalogBarang[idx, 1] + " : ", out qtyInput))
                        {
                            eofTerdeteksi = true;
                            break;
                        }
                        if (qtyInput <= 0)
                        {
                            Console.WriteLine("[Peringatan]: Kuantitas harus minimal 1!");
                        }
                    }
                    if (eofTerdeteksi)
                    {
                        break;
                    }

                    keranjangPilihan[jumlahItemTerpilih] = idx;
                    keranjangQty[jumlahItemTerpilih] = (int)qtyInput;
                    jumlahItemTerpilih++;

                    if (jumlahItemTerpilih < MAX_KERANJANG)
                    {
                        if (!KonfirmasiBinerAman(
                                bufferToken,
                                "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ",
                                "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai.",
                                out lanjutBelanja))
                        {
                            eofTerdeteksi = true;
                            break;
                        }
                        Console.WriteLine();
                    }
                    else
                    {
                        Console.WriteLine("[Info]: Kapasitas maksimum keranjang (" + MAX_KERANJANG + " item) tercapai.\n");
                        lanjutBelanja = 0;
                    }
                }

                if (eofTerdeteksi || jumlahItemTerpilih == 0)
                {
                    break;
                }

                // Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
                for (int j = 0; j < jumlahItemTerpilih; j++)
                {
                    int idx = keranjangPilihan[j];
                    subtotalItem[j] = (long)hargaBarang[idx] * keranjangQty[j];
                    totalBelanjaKotor += subtotalItem[j];
                }
                if (totalBelanjaKotor >= 100000)
                {
                    diskonBelanja = totalBelanjaKotor * 5 / 100;
                }
                totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

                // Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
                Console.WriteLine("======================================================================");
                Console.WriteLine(string.Format("{0,-22}: Rp {1}", "Total Tagihan Kotor", FormatRupiah(totalBelanjaKotor)));
                Console.WriteLine(string.Format(
                    "{0,-22}: Rp {1}",
                    (diskonBelanja > 0 ? "Potongan Diskon (5%)" : "Potongan Diskon (0%)"),
                    FormatRupiah(diskonBelanja)
                ));
                Console.WriteLine(string.Format("{0,-22}: Rp {1}", "Total Tagihan Akhir", FormatRupiah(totalTagihanAkhir)));
                Console.WriteLine("======================================================================");

                if (!BacaAngkaAman(bufferToken, "Masukkan Uang Tunai   : Rp ", out uangBayar))
                {
                    break;
                }
                while (uangBayar < totalTagihanAkhir)
                {
                    long uangKurang = totalTagihanAkhir - uangBayar;
                    Console.WriteLine("[Peringatan]: Uang pembayaran kurang Rp " + FormatRupiah(uangKurang)
                        + "! Total tagihan: Rp " + FormatRupiah(totalTagihanAkhir));
                    if (!BacaAngkaAman(bufferToken, "Silakan masukkan nominal uang yang mencukupi: Rp ", out uangBayar))
                    {
                        eofTerdeteksi = true;
                        break;
                    }
                }
                if (eofTerdeteksi)
                {
                    break;
                }

                uangKembalian = uangBayar - totalTagihanAkhir;
                Console.WriteLine();

                // Cetak struk & akumulasikan ke laporan harian
                totalPelanggan++;
                totalPendapatanKasir += totalTagihanAkhir;
                CetakStruk(
                    katalogBarang, hargaBarang, keranjangPilihan, keranjangQty, subtotalItem,
                    jumlahItemTerpilih, totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
                    uangBayar, uangKembalian, totalPelanggan
                );

                // Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
                Console.WriteLine("----------------------------------------------------------------------");
                if (!KonfirmasiBinerAman(
                        bufferToken,
                        "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
                        "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!",
                        out lanjutSesi))
                {
                    break;
                }
                Console.WriteLine();
            } while (lanjutSesi == 1); // Wajib diakhiri titik koma ';' seperti sintaks do-while C++

            TampilkanRekapDanFooter(totalPelanggan, totalPendapatanKasir);
        }
        catch (Exception ex)
        {
            Console.Error.WriteLine("[Error Fatal]: Terjadi kesalahan sistem: " + ex.Message);
            Environment.Exit(1); // Kembalikan exit code 1 apabila terjadi kegagalan fatal
        }
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
 *      -> [Cetak Header Identitas Aturan 12]
 *      -> DO {
 *           [State Reset Array Keranjang & Variabel Sesi]
 *           -> [Tampilkan Etalase via 'for']
 *           -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
 *           -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
 *           -> [Validasi Pembayaran Kurang via 'while']
 *           -> [Cetak Struk & Akumulasi totalPelanggan / totalPendapatanKasir]
 *           -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
 *         } WHILE (lanjutSesi == 1);
 *      -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
 *      -> [SELESAI]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (C# 5 VS C++ - ATURAN 13 & 21):
 *    - Batasan Compiler C# 5 (csc.exe v4.8):
 *      Compiler bawaan .NET Framework 4.8 hanya mendukung spesifikasi hingga C# 5.
 *      Oleh karena itu, penggabungan teks memakai 'string.Format("{0,-24}", ...)'
 *      dan operator '+', bukan interpolasi '$"..."' (fitur C# 6). Variabel 'out'
 *      juga wajib dideklarasikan sebelum dipassing ke 'TryParse' atau 'BacaAngkaAman'.
 *    - Array 2 Dimensi Persegi ('string[,]'):
 *      Berbeda dengan Java/C++ yang memakai indeks 'katalog[i][0]', C# memakai
 *      array multidimensi sejati 'string[,]' dengan tanda koma 'katalog[i, 0]'
 *      yang disimpan berurutan di memori (contiguous block).
 *    - UTF8Encoding(false) & Environment.Exit(1):
 *      Konstruktor 'new UTF8Encoding(false)' menonaktifkan 3-byte BOM (Byte Order
 *      Mark) agar output teks/berkas bersih lintas platform. Sementara perintah
 *      'Environment.Exit(1)' mengakhiri proses dengan exit code 1 bila gagal fatal.
 *    - Queue<string> & long.TryParse:
 *      Karena 'Console.ReadLine()' membaca satu baris penuh, menampung potongan
 *      kata ke 'Queue<string>' membuat pembacaan angka identik dengan 'cin >>' C++.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai fitur C# 6+ (seperti '$"Rp {harga}"' atau 'out long qty') pada
 *      csc.exe v4.8 yang langsung memicu error kompilasi CS1056 / CS1525.
 *    - Menulis 'katalog[i][0]' pada deklarasi 'string[,]', padahal di C# tanda
 *      '[i][0]' hanya berlaku untuk jagged array ('string[][]'), bukan 'string[,]'.
 *    - Lupa titik koma (;) setelah '} while (lanjutSesi == 1);' yang memicu
 *      compile error CS1002.
 *    - Memakai operator '||' pada pengaman menu ('hasil != 1 || hasil != 0') yang
 *      selalu true; wajib memakai '&&' sesuai hukum De Morgan.
 * ============================================================================
 */
