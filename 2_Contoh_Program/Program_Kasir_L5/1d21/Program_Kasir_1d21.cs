/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi C#
 * Bahasa       : C# (C# 5 / .NET Framework 4.8 - Kompatibel csc.exe v4.8)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise Software & Desktop Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d21:
 * Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
 * kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
 * 1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
 *    biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
 * 2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
 *    'while (lanjutBelanja != 1 && lanjutBelanja != 0)' untuk menolak angka
 *    selain 1 dan 0 secara berulang hingga valid.
 * 3. Mempertahankan validasi kuantitas positif ('while (qtyInput <= 0)') dan
 *    validasi pembayaran kurang ('while (uangBayar < totalTagihanAkhir)').
 * 4. Menjaga keamanan aliran input ('Console.ReadLine' + 'int.TryParse')
 *    terhadap input non-numerik dan EOF, serta menjaga kompatibilitas C# 5.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - MICROSOFT .NET GUIDELINES):
 * - Variabel lokal & parameter       : camelCase (contoh: lanjutBelanja,
 *   nomorPilihan, totalBelanjaKotor, targetNilai).
 * - Konstanta konfigurasi            : UPPER_SNAKE_CASE untuk keseragaman lintas
 *   bahasa (contoh: JUMLAH_MASTER, MAX_KERANJANG, BATAS_DISKON; di industri .NET
 *   murni konstanta biasa memakai PascalCase).
 * - Nama Class & Method              : PascalCase di .NET (namun 'bacaAngka'
 *   dipertahankan camelCase agar seragam dengan acuan C++ lintas 9 bahasa).
 * - Kompromi Template Aturan 12 vs 4.3: Variabel identitas template
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *   sengaja ditulis dalam camelCase meskipun bertipe 'const string', agar
 *   konsisten sebagai slot biodata siap-isi lintas 9 bahasa (Aturan 12) dan
 *   mudah dikenali pemula dibanding UPPER_SNAKE_CASE (Aturan 4.3).
 *
 * CATATAN PARADIGMA & KOMPARASI C++ (ATURAN 2 & 13):
 * - Seperti Java, sintaks C# mewajibkan titik masuk 'Main()' berada di dalam
 *   sebuah class ('class Program_Kasir_1d21'). Namun di Versi 1d21 ini kita
 *   BELUM menerapkan PBO/OOP (belum ada objek produk atau transaksi); semua
 *   logika dijalankan secara PROSEDURAL lewat method 'static'.
 * - Padanan I/O C++ -> C# (C# 5):
 *   * 'cout << ... << endl' di C++  == 'Console.WriteLine(...)' di C#.
 *   * 'cout << ...' tanpa newline   == 'Console.Write(...)' di C#.
 *   * 'left << setw(n)' (<iomanip>) == 'string.Format("{0,-n}", ...)' di C#.
 *   * 'bacaAngka(int& x)' di C++    == 'bacaAngka(out int x)' di C# (C# 5 wajib
 *     mendeklarasikan variabel 'x' terlebih dahulu sebelum dipassing ke 'out').
 *   * Catatan C# 5: Belum ada fitur string interpolation '$"..."' (baru hadir
 *     di C# 6), jadi kita pakai 'string.Format' dan operator '+' seperti C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
 *   (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
 */

using System;      // Aturan 21: Namespace inti .NET (berisi Console, Environment, int.TryParse)
using System.Text; // Aturan 21: Namespace encoding teks (UTF8Encoding(false) bebas 3-byte BOM)

class Program_Kasir_1d21
{
    /**
     * Prosedur pembantu untuk membaca bilangan bulat dari terminal secara aman.
     * Mengembalikan: 1 jika valid, 0 jika input non-numerik, -1 jika EOF tercapai.
     * Catatan C++: Keyword 'out' di C# mirip referensi 'int&' di C++, mewajibkan
     * fungsi mengisi nilai 'targetNilai' sebelum fungsi berakhir.
     */
    static int bacaAngka(out int targetNilai)
    {
        targetNilai = 0;
        string baris = Console.ReadLine();

        // Lewati baris kosong agar perilaku identik dengan 'cin >> int' di C++
        while (baris != null && baris.Trim().Length == 0)
        {
            baris = Console.ReadLine();
        }

        if (baris == null)
        {
            return -1; // Stream input habis / EOF (padanan cin.eof() di C++)
        }

        // Aturan 21: int.TryParse memvalidasi angka bulat tanpa melempar Exception
        if (int.TryParse(baris.Trim(), out targetNilai))
        {
            return 1;
        }
        return 0;
    }

    static void Main()
    {
        // Aturan 21: Pastikan output UTF-8 tanpa 3-byte BOM (Byte Order Mark)
        Console.OutputEncoding = new UTF8Encoding(false);

        // ====================================================================
        // 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
        // ====================================================================
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1d21";

        // ====================================================================
        // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
        // ====================================================================
        // Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
        const int JUMLAH_MASTER = 4;

        // Matriks 2D sejati 'string[,]' [Kode SKU, Nama Produk, Kategori] untuk 4 barang acak
        string[,] katalogBarang = new string[JUMLAH_MASTER, 3] {
            {"BRG06", "Kopi Bubuk Mantap", "Minuman"},       // No. 6 (Genap)
            {"BRG17", "Kecap Manis Kental", "Bumbu Dapur"},  // No. 17 (Ganjil)
            {"BRG04", "Telur Ayam Negeri", "Sembako"},       // No. 4 (Genap)
            {"BRG09", "Mie Instan Kari Ayam", "Makanan"}     // No. 9 (Ganjil)
        };

        // Array 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan katalogBarang
        int[] hargaBarang = new int[JUMLAH_MASTER] {
            11000, // Harga BRG06 - Kopi Bubuk Mantap
            11500, // Harga BRG17 - Kecap Manis Kental
            28000, // Harga BRG04 - Telur Ayam Negeri
            3500   // Harga BRG09 - Mie Instan Kari Ayam
        };

        // ====================================================================
        // 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR (" + versiProgram + ")");
        Console.WriteLine("Praktikum Pemrograman Berorientasi Objek 2026/2027");
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("PENGEMBANG      : " + namaPengembang);
        Console.WriteLine("KELAS           : " + kelasMahasiswa);
        Console.WriteLine("NPM             : " + npmMahasiswa);
        Console.WriteLine("NAMA MAHASISWA  : " + namaMahasiswa);
        Console.WriteLine("======================================================================");
        Console.WriteLine();

        // ====================================================================
        // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
        // ====================================================================
        Console.WriteLine("DAFTAR PRODUK PILIHAN DI ETALASE:");
        Console.WriteLine("----------------------------------------------------------------------");
        // Aturan 21: Composite formatting '{idx,-lebar}' di C# 5 meratakan kolom ke kiri (padanan 'left << setw(n)' di C++)
        Console.WriteLine(string.Format("{0,-4}{1,-8}{2,-24}{3,-14}{4}", "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan"));
        Console.WriteLine("----------------------------------------------------------------------");

        for (int i = 0; i < JUMLAH_MASTER; i++)
        {
            Console.WriteLine(string.Format(
                "{0,-4}{1,-8}{2,-24}{3,-14}Rp {4}",
                (i + 1),
                katalogBarang[i, 0],
                katalogBarang[i, 1],
                katalogBarang[i, 2],
                hargaBarang[i]
            ));
        }
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("[Info]: " + JUMLAH_MASTER + " Produk berhasil dimuat ke etalase secara otomatis.");
        Console.WriteLine();

        // ====================================================================
        // 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
        // ====================================================================
        // Pakai array statis (buffer 10 item untuk template dosen; belum pakai List<T>/class)
        const int MAX_KERANJANG = 10;
        int[] keranjangPilihan = new int[MAX_KERANJANG];
        int[] keranjangQty     = new int[MAX_KERANJANG];
        int[] subtotalItem     = new int[MAX_KERANJANG];

        int jumlahItemTerpilih = 0;
        int lanjutBelanja = 1; // Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

        Console.WriteLine("--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---");
        while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)
        {
            int nomorPilihan = 0; // C# 5: Wajib deklarasi variabel sebelum dipassing ke 'out'
            Console.Write("Pilih Nomor Barang di Etalase (1-" + JUMLAH_MASTER + ") : ");
            int statusPilihan = bacaAngka(out nomorPilihan);
            if (statusPilihan == -1)
            {
                Console.WriteLine("\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai.");
                Environment.Exit(1); // Aturan 21: Hentikan proses .NET dengan exit code 1 saat EOF fatal
            }
            else if (statusPilihan == 0)
            {
                Console.WriteLine("[Peringatan]: Pilihan nomor barang harus berupa angka!\n");
            }
            else if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_MASTER)
            {
                int idx = nomorPilihan - 1;

                // Validasi kuantitas positif via 'while' loop: tolak 0 atau minus
                int qtyInput = 0;
                while (qtyInput <= 0)
                {
                    Console.Write("Jumlah Beli " + katalogBarang[idx, 1] + " : ");
                    int statusQty = bacaAngka(out qtyInput);
                    if (statusQty == -1)
                    {
                        Console.WriteLine("\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas.");
                        Environment.Exit(1);
                    }
                    else if (statusQty == 0)
                    {
                        qtyInput = 0;
                        Console.WriteLine("[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!");
                    }
                    else if (qtyInput <= 0)
                    {
                        Console.WriteLine("[Peringatan]: Kuantitas harus minimal 1!");
                    }
                }

                // Simpan pilihan barang & kuantitas yang valid ke keranjang statis
                keranjangPilihan[jumlahItemTerpilih] = idx;
                keranjangQty[jumlahItemTerpilih] = qtyInput;
                jumlahItemTerpilih++;

                // Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
                if (jumlahItemTerpilih < MAX_KERANJANG)
                {
                    Console.Write("Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ");
                    int statusLanjut = bacaAngka(out lanjutBelanja);
                    if (statusLanjut == -1)
                    {
                        Console.WriteLine("\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu.");
                        Environment.Exit(1);
                    }
                    else if (statusLanjut == 0)
                    {
                        lanjutBelanja = -1; // Paksa masuk Menu Guarding agar user input ulang
                    }

                    // Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
                    while (lanjutBelanja != 1 && lanjutBelanja != 0)
                    {
                        Console.Write("[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ");
                        int statusGuard = bacaAngka(out lanjutBelanja);
                        if (statusGuard == -1)
                        {
                            Console.WriteLine("\n[Peringatan]: Input berakhir (EOF) pada validasi menu.");
                            Environment.Exit(1);
                        }
                        else if (statusGuard == 0)
                        {
                            lanjutBelanja = -1;
                        }
                    }
                    Console.WriteLine();
                }
                else
                {
                    Console.WriteLine("[Info]: Batas maksimum buffer keranjang (" + MAX_KERANJANG + " item) telah tercapai!");
                    lanjutBelanja = 0;
                    Console.WriteLine();
                }
            }
            else
            {
                Console.WriteLine("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n");
            }
        }

        Console.WriteLine("[Info]: Pengisian keranjang belanja selesai. Total " + jumlahItemTerpilih + " jenis barang dipilih.");
        Console.WriteLine();

        // ====================================================================
        // 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
        // ====================================================================
        const int BATAS_DISKON = 100000;
        const int PERSEN_DISKON = 5;

        int totalBelanjaKotor = 0;
        for (int j = 0; j < jumlahItemTerpilih; j++)
        {
            int idx = keranjangPilihan[j];
            subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
            totalBelanjaKotor += subtotalItem[j];
        }

        int diskonBelanja = 0;
        if (totalBelanjaKotor >= BATAS_DISKON)
        {
            // Pakai aritmetika integer agar presisi tanpa galat pembulatan float
            diskonBelanja = (totalBelanjaKotor * PERSEN_DISKON) / 100;
        }
        int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        // ====================================================================
        // 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("Total Tagihan Kotor   : Rp " + totalBelanjaKotor);
        Console.WriteLine("Potongan Diskon (5%)  : Rp " + diskonBelanja);
        Console.WriteLine("Total Tagihan Akhir   : Rp " + totalTagihanAkhir);
        Console.WriteLine("======================================================================");

        int uangBayar = -1;
        Console.Write("Masukkan Uang Tunai   : Rp ");
        int statusBayar = bacaAngka(out uangBayar);
        while (statusBayar != 1)
        {
            if (statusBayar == -1)
            {
                Console.WriteLine("\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran.");
                Environment.Exit(1);
            }
            Console.Write("[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp ");
            statusBayar = bacaAngka(out uangBayar);
        }

        // Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
        while (uangBayar < totalTagihanAkhir)
        {
            int uangKurang = totalTagihanAkhir - uangBayar;
            Console.WriteLine("[Peringatan]: Uang pembayaran kurang Rp " + uangKurang + "! Total tagihan: Rp " + totalTagihanAkhir);
            Console.Write("Silakan masukkan nominal uang yang mencukupi: Rp ");
            int statusLunas = bacaAngka(out uangBayar);
            if (statusLunas == -1)
            {
                Console.WriteLine("\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran.");
                Environment.Exit(1);
            }
            else if (statusLunas == 0)
            {
                uangBayar = 0; // Reset ke 0 agar loop kurang bayar meminta nominal valid
                Console.WriteLine("[Peringatan]: Nominal harus berupa angka bulat!");
            }
        }

        int uangKembalian = uangBayar - totalTagihanAkhir;
        Console.WriteLine();

        // ====================================================================
        // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("                     STRUK PEMBELIAN KONSUMEN");
        Console.WriteLine("                       WARUNG MAKMUR JAYA");
        Console.WriteLine("                    Kasir : " + namaPengembang);
        Console.WriteLine("======================================================================");
        Console.WriteLine(string.Format("{0,-4}{1,-24}{2,-16}{3,-6}{4}", "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal"));
        Console.WriteLine("----------------------------------------------------------------------");

        for (int j = 0; j < jumlahItemTerpilih; j++)
        {
            int idx = keranjangPilihan[j];
            Console.WriteLine(string.Format(
                "{0,-4}{1,-24}Rp {2,-13}{3,-6}Rp {4}",
                (j + 1),
                katalogBarang[idx, 1],
                hargaBarang[idx],
                keranjangQty[j],
                subtotalItem[j]
            ));
        }

        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Total Belanja Kotor", totalBelanjaKotor));
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Diskon Belanja (5%)", diskonBelanja));
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Total Tagihan Akhir", totalTagihanAkhir));
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Uang Tunai Diserahkan", uangBayar));
        Console.WriteLine(string.Format("{0,-28}: Rp {1}", "Uang Kembalian", uangKembalian));
        Console.WriteLine("======================================================================");
        Console.WriteLine();

        // ====================================================================
        // 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("PROGRAM TRANSAKSI SELESAI (" + versiProgram + ")");
        Console.WriteLine("Data transaksi ini divalidasi dan dioperasikan oleh:");
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas " + kelasMahasiswa);
        Console.WriteLine("======================================================================");
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Identitas & 4 Data Master] -> [Cetak Header Identitas]
 *    -> [Cetak Etalase via 'for']
 *    -> [Loop Keranjang: while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)]
 *         |-> [Input Nomor Barang (1-4) + Guard Input Non-Numerik/EOF]
 *         |-> [Validasi Kuantitas: while (qtyInput <= 0)]
 *         |-> [Simpan Item ke Array Keranjang Statis]
 *         |-> [Fast-Key 1/0 + Menu Guarding: while (lanjutBelanja != 1 && lanjutBelanja != 0)]
 *    -> [Akumulasi Total Kotor & Diskon 5% (>= Rp 100.000)]
 *    -> [Validasi Kurang Bayar: while (uangBayar < totalTagihanAkhir)]
 *    -> [Cetak Struk Belanja via 'for'] -> [Cetak Footer Identitas] -> [Selesai]
 *
 * 2. CATATAN TEKNIS & KOMPARASI DENGAN C++ PADA VERSI 1d21:
 *    - Parameter 'out' vs Referensi C++ ('int&'): C# menyediakan keyword 'out'
 *      yang mirip referensi '&' di C++, sehingga 'bacaAngka(out int targetNilai)'
 *      dapat mengembalikan status baca sekaligus mengisi angka hasil parsing.
 *      Khusus pada compiler C# 5 (csc.exe v4.8), variabel penerima wajib sudah
 *      dideklarasikan sebelum dipanggil (fitur inline 'out int x' baru ada di C# 7).
 *    - Array 2D Rectangular 'string[,]': Berbeda dari Java yang memakai array
 *      jagged 'String[][]', C# mendukung matriks 2D sejati 'katalogBarang[i, j]'
 *      dalam satu blok memori kontinu seperti 'string[4][3]' di C++.
 *    - Kompatibilitas C# 5: Sengaja memakai 'string.Format' dan '+' alih-alih
 *      interpolasi '$"..."' (C# 6) atau expression body '=>' (C# 6) agar mulus
 *      dikompilasi di lingkungan .NET Framework 4.8 standar Windows.
 *
 * 3. DEEP-DIVE PUSTAKA & FITUR BARU YANG DIGUNAKAN (ATURAN 21):
 *    - System.Console & int.TryParse : 'Console.ReadLine()' mengembalikan 'null'
 *      saat stream EOF tercapai, sehingga aman dideteksi tanpa exception.
 *      'int.TryParse(s, out hasil)' mencoba parsing tanpa melempar FormatException
 *      atau OverflowException (mengembalikan bool true/false).
 *    - System.Text.UTF8Encoding(false) : Konstruktor dengan argumen 'false'
 *      menghasilkan UTF-8 murni tanpa 3-byte BOM (Byte Order Mark) baik saat
 *      mengatur output konsol maupun saat menulis berkas di versi lanjut (2b+).
 *    - Environment.Exit(1) : Memberhentikan runtime CLR dengan exit code 1
 *      (padanan 'return 1;' pada fungsi 'int main()' di C++).
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Jebakan Logika De Morgan pada Menu Guarding: Menulis
 *      'while (lanjutBelanja != 1 || lanjutBelanja != 0)' memakai operator OR '||'.
 *      Kondisi tersebut selalu bernilai true dan membuat program macet total.
 *    - Menggunakan sintaks C# 6+ di compiler C# 5: Pemakaian '$"..."' atau
 *      inline 'out int x' akan menyebabkan compile error pada 'csc.exe' v4.8.
 *    - Salah indeks array 2D C#: Menulis 'katalogBarang[i][0]' pada matriks
 *      'string[,]' akan ditolak compiler; indeks yang benar adalah 'katalogBarang[i, 0]'.
 * ============================================================================
 */
