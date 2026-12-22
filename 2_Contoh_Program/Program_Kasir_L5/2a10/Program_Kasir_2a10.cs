/*
 * ============================================================================
 * NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni void & Timestamp)
 * BAHASA        : C# (Kompatibel C# 5 / .NET Framework 4.8 csc.exe)
 * PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
 * ============================================================================
 * DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
 * 1. Modularisasi Awal (Prosedur Murni / static void Tanpa Nilai Kembali):
 *    Pada versi 1d30 seluruh kode masih menumpuk di dalam Main(). Mulai
 *    versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
 *    prosedur mandiri: CetakGarisPemisah(), TampilkanHeaderProgram(), dan
 *    TampilkanFooterProgram(). Logika transaksi inti masih berada di Main()
 *    karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
 * 2. Jejak Waktu Transaksi (Timestamp ISO-8601):
 *    Memperkenalkan variabel string waktuTransaksi ("YYYY-MM-DD HH:mm:ss")
 *    pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
 * 3. Pondasi Seri 1d yang Dipertahankan:
 *    - Array paralel statis 4 item contoh dosen (kodeBarang, namaBarang,
 *      kategoriBarang, hargaBarang).
 *    - Keranjang belanja multi-sesi pelanggan (do-while) & rekap omset harian.
 *    - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
 * 4. Metode Missing Code (Aturan 9):
 *    Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
 *    menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
 *    mahasiswa pada tugas mandiri.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Microsoft .NET / C# Coding Conventions:
 *   * Nama Class, Method/Prosedur, dan entry point `Main()` memakai
 *     PascalCase (misal: Program_Kasir_2a10, CetakGarisPemisah,
 *     TampilkanHeaderProgram). Ini membedakan C# dari C++/Java/Kotlin yang
 *     memakai camelCase untuk fungsi/prosedur.
 *   * Variabel lokal & parameter memakai camelCase (misal: kodeBarang,
 *     namaBarang, totalKotor, waktuTransaksi).
 *   * Konstanta konfigurasi bisnis memakai UPPER_SNAKE_CASE (NAMA_TOKO,
 *     MAX_KERANJANG, BATAS_DISKON) demi keselarasan lintas bahasa di proyek.
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima konstanta template identitas (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap ditulis dalam camelCase
 *   walaupun bertipe `const`. Ini adalah kompromi disengaja demi
 *   keseragaman template watermark Aturan 12 lintas 9 bahasa.
 *
 * KOMPARASI PARADIGMA & SINTAKS DENGAN C++ (ATURAN 13):
 * - Seperti Java, compiler C# mewajibkan seluruh kode berada di dalam sebuah
 *   `class` (`class Program_Kasir_2a10`), padahal di Versi 2a10 ini kita BELUM
 *   menerapkan OOP murni (belum membuat objek/instansiasi class domain).
 * - `Console.WriteLine()` dan `string.Format()` di C# adalah padanan dari
 *   `std::cout` + `<iomanip>` di C++, sedangkan `Console.ReadLine()` +
 *   `TryParse` menggantikan aliran ekstraksi `std::cin >>` di C++.
 * - Kode ditulis ketat kompatibel dengan C# 5 (`csc.exe` v4.8): belum memakai
 *   string interpolation `$"..."` (fitur C# 6) maupun inline `out` (C# 7).
 * ============================================================================
 */

using System;                     // Pustaka inti .NET: Console, Environment, string (padanan <iostream> & <string> C++)
using System.Collections.Generic; // Menyediakan Queue<string> untuk antrean token input agar setara std::cin
using System.Text;                // Menyediakan UTF8Encoding(false) agar keluaran bebas 3-byte BOM

class Program_Kasir_2a10
{
    // ========================================================================
    // KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
    // Di C#, kata kunci `const` bersifat implisit static dan disematkan saat
    // kompilasi (compile-time constant), mirip `const` global pada C++.
    // ========================================================================
    private const string namaPengembang = "Rakhmat Dedi G";
    private const string namaMahasiswa  = "Budi Santoso";
    private const string npmMahasiswa   = "22081010099";
    private const string kelasMahasiswa = "IF-26-PBO";
    private const string versiProgram   = "Versi 2a10";

    private const string NAMA_TOKO      = "WARUNG MAKMUR JAYA";
    private const int    JUMLAH_BARANG  = 4;       // Tepat 4 item contoh baseline dosen
    private const int    MAX_KERANJANG  = 20;      // Kapasitas maksimal baris keranjang per sesi
    private const long   BATAS_DISKON   = 100000L; // Tipe long (64-bit) = padanan `long long` C++
    private const double PERSEN_DISKON  = 0.10;
    private const int    LEBAR_GARIS    = 65;      // Panjang standar garis pembatas terminal

    // ========================================================================
    // DEKLARASI PROSEDUR MURNI (static void) BASELINE DOSEN
    // Analogi Gen-Z: Prosedur `static void` itu seperti tombol "preset" atau
    // "shortcut". Kita buat resep tampilannya sekali, lalu panggil kapan saja
    // tanpa copy-paste baris Console.WriteLine() berulang-ulang!
    // ========================================================================

    // Prosedur utilitas untuk mencetak garis pemisah horizontal sepanjang 65 karakter
    private static void CetakGarisPemisah()
    {
        // Konstruktor `new string('-', n)` menggandakan karakter tanpa std::setfill('-') di C++.
        Console.WriteLine(new string('-', LEBAR_GARIS));
    }

    // Prosedur visual untuk menampilkan banner pembuka & watermark identitas (Header)
    private static void TampilkanHeaderProgram()
    {
        string garisTebal = new string('=', LEBAR_GARIS);
        Console.WriteLine(garisTebal);
        Console.WriteLine("            SISTEM KASIR " + NAMA_TOKO
            + " (" + versiProgram + ")");
        Console.WriteLine("   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi");
        Console.WriteLine(garisTebal);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa
            + " (NPM: " + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
        CetakGarisPemisah();
    }

    // Prosedur visual untuk menampilkan penutup, aturan garansi, & watermark akhir (Footer)
    private static void TampilkanFooterProgram()
    {
        string garisTebal = new string('=', LEBAR_GARIS);
        Console.WriteLine();
        Console.WriteLine(garisTebal);
        Console.WriteLine("        TERIMA KASIH TELAH BERBELANJA DI " + NAMA_TOKO);
        Console.WriteLine("      Struk ini merupakan bukti sah transaksi belanja Anda.");
        Console.WriteLine("       Barang rusak dapat ditukar maksimal 1x24 jam sejak");
        Console.WriteLine("             waktu transaksi yang tertera pada struk.");
        Console.WriteLine(garisTebal);
        Console.WriteLine(versiProgram + " | Pengembang: " + namaPengembang);
        Console.WriteLine("Dicetak oleh: " + namaMahasiswa
            + " (NPM: " + npmMahasiswa + ") | Kelas: " + kelasMahasiswa);
        Console.WriteLine(garisTebal);
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ENTRY POINT)
    // Di C++ ditulis `int main()`, sedangkan di C# wajib PascalCase: `static void Main()`.
    // ========================================================================
    static void Main()
    {
        // Pastikan encoding konsol memakai UTF-8 tanpa BOM (false) agar output bersih
        Console.OutputEncoding = new UTF8Encoding(false);
        Console.InputEncoding  = new UTF8Encoding(false);

        // Antrean token input agar pembacaan whitespace-delimited identik dengan std::cin >> C++
        Queue<string> tokenAntrean = new Queue<string>();

        // 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
        TampilkanHeaderProgram();

        // 2. Data master inventaris warung memakai 4 array paralel (urutan acak ganjil-genap)
        //    Indeks ke-i di setiap array saling berpasangan mewakili 1 produk yang sama.
        string[] kodeBarang = new string[]
        {
            "BRG05", "BRG14", "BRG03", "BRG20"
        };
        string[] namaBarang = new string[]
        {
            "Tepung Terigu Segitiga",
            "Deterjen Bubuk Bersih",
            "Minyak Goreng Sawit 1L",
            "Air Mineral Galon 19L"
        };
        string[] kategoriBarang = new string[]
        {
            "Sembako",
            "Perlengkapan Rumah",
            "Sembako",
            "Minuman"
        };
        long[] hargaBarang = new long[]
        {
            13000L, 19500L, 35000L, 20000L
        };

        // Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
        const string waktuTransaksi = "2026-11-09 10:30:00";

        // Akumulator rekapitulasi harian lintas sesi pelanggan
        int  nomorSesi        = 0;
        int  totalPelanggan   = 0;
        long totalOmsetHarian = 0L;
        int  lanjutSesi       = 1;

        // 3. Perulangan Multi-Sesi POS (do-while): minimal melayani 1 pelanggan
        do
        {
            nomorSesi++;

            // Buffer keranjang lokal per sesi: selalu dialokasikan baru (bernilai 0)
            // agar data transaksi pelanggan sebelumnya tidak bocor ke sesi baru.
            int[]  keranjangPilihan = new int[MAX_KERANJANG];
            int[]  keranjangQty     = new int[MAX_KERANJANG];
            long[] subtotalItem     = new long[MAX_KERANJANG];
            int    jumlahItem       = 0;

            // Tampilkan etalase produk warung memakai perulangan for
            Console.WriteLine();
            Console.WriteLine("=== ETALASE PRODUK " + NAMA_TOKO
                + " (SESI #" + nomorSesi + ") ===");
            CetakGarisPemisah();
            // Composite formatting `{0,-5}` (rata kiri) adalah padanan std::left << setw(5) C++
            Console.WriteLine(string.Format("{0,-5}{1,-8}{2,-25}{3,-20}{4,7}",
                "No.", "Kode", "Nama Produk", "Kategori", "Harga"));
            CetakGarisPemisah();

            for (int i = 0; i < JUMLAH_BARANG; i++)
            {
                Console.WriteLine(string.Format("{0,-5}{1,-8}{2,-25}{3,-20}Rp {4,6}",
                    (i + 1) + ".",
                    kodeBarang[i],
                    namaBarang[i],
                    kategoriBarang[i],
                    hargaBarang[i]));
            }
            CetakGarisPemisah();

            // 4. Perulangan entri barang ke keranjang belanja (while)
            int lanjutBelanja = 1;
            Console.WriteLine();
            Console.WriteLine("--- Input Belanjaan Kasir (Sesi #" + nomorSesi + ") ---");

            while (lanjutBelanja == 1 && jumlahItem < MAX_KERANJANG)
            {
                Console.Write("Pilih Nomor Barang (1-" + JUMLAH_BARANG + ") : ");
                while (tokenAntrean.Count == 0)
                {
                    string barisMasuk = Console.ReadLine();
                    if (barisMasuk == null)
                    {
                        // Aliran input habis (EOF): keluar dengan kode error 1 (padanan `return 1;` C++)
                        Environment.Exit(1);
                    }
                    string[] potongan = barisMasuk.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                    for (int k = 0; k < potongan.Length; k++)
                    {
                        tokenAntrean.Enqueue(potongan[k]);
                    }
                }
                string tokenPilihan = tokenAntrean.Dequeue();
                int nomorPilihan;
                if (!int.TryParse(tokenPilihan, out nomorPilihan))
                {
                    // Kosongkan sisa token di baris yang sama (padanan cin.ignore() C++)
                    tokenAntrean.Clear();
                    Console.WriteLine("[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!");
                    continue;
                }

                // Validasi rentang nomor menu agar indeks array tidak keluar batas (IndexOutOfRange)
                if (nomorPilihan < 1 || nomorPilihan > JUMLAH_BARANG)
                {
                    Console.WriteLine("[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai "
                        + JUMLAH_BARANG + ".");
                    continue;
                }

                int indeksProduk = nomorPilihan - 1;
                int qtyInput     = 0;
                Console.Write("Masukkan Kuantitas        : ");
                while (true)
                {
                    while (tokenAntrean.Count == 0)
                    {
                        string barisMasuk = Console.ReadLine();
                        if (barisMasuk == null)
                        {
                            Environment.Exit(1);
                        }
                        string[] potongan = barisMasuk.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                        for (int k = 0; k < potongan.Length; k++)
                        {
                            tokenAntrean.Enqueue(potongan[k]);
                        }
                    }
                    string tokenQty = tokenAntrean.Dequeue();
                    int parsedQty;
                    if (!int.TryParse(tokenQty, out parsedQty))
                    {
                        tokenAntrean.Clear();
                        Console.WriteLine("[Peringatan]: Kuantitas pembelian minimal 1 unit!");
                        Console.Write("Masukkan Kuantitas        : ");
                        continue;
                    }
                    if (parsedQty <= 0)
                    {
                        Console.WriteLine("[Peringatan]: Kuantitas pembelian minimal 1 unit!");
                        Console.Write("Masukkan Kuantitas        : ");
                        continue;
                    }
                    qtyInput = parsedQty;
                    break;
                }

                // Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
                keranjangPilihan[jumlahItem] = indeksProduk;
                keranjangQty[jumlahItem]     = qtyInput;
                subtotalItem[jumlahItem]     = hargaBarang[indeksProduk] * qtyInput;
                jumlahItem++;

                Console.WriteLine("[Berhasil]: " + qtyInput + "x " + namaBarang[indeksProduk]
                    + " masuk ke keranjang!");

                // Cek apakah kapasitas buffer keranjang masih tersedia
                if (jumlahItem < MAX_KERANJANG)
                {
                    Console.WriteLine();
                    Console.Write("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                    while (true)
                    {
                        while (tokenAntrean.Count == 0)
                        {
                            string barisMasuk = Console.ReadLine();
                            if (barisMasuk == null)
                            {
                                Environment.Exit(1);
                            }
                            string[] potongan = barisMasuk.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                            for (int k = 0; k < potongan.Length; k++)
                            {
                                tokenAntrean.Enqueue(potongan[k]);
                            }
                        }
                        string tokenLanjut = tokenAntrean.Dequeue();
                        int parsedLanjut;
                        if (!int.TryParse(tokenLanjut, out parsedLanjut))
                        {
                            tokenAntrean.Clear();
                            Console.WriteLine("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                            Console.Write("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                            continue;
                        }
                        if (parsedLanjut != 1 && parsedLanjut != 0)
                        {
                            Console.WriteLine("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                            Console.Write("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                            continue;
                        }
                        lanjutBelanja = parsedLanjut;
                        break;
                    }
                }
                else
                {
                    Console.WriteLine("[Info]: Kapasitas keranjang penuh (" + MAX_KERANJANG + " item).");
                    lanjutBelanja = 0;
                }
            }

            // 5. Akumulasi total kotor & evaluasi diskon belanja
            long totalKotor = 0L;
            for (int i = 0; i < jumlahItem; i++)
            {
                totalKotor += subtotalItem[i];
            }

            long diskon = 0L;
            if (totalKotor >= BATAS_DISKON)
            {
                diskon = (long)(totalKotor * PERSEN_DISKON);
            }
            long totalAkhir = totalKotor - diskon;

            Console.WriteLine();
            Console.WriteLine("Total Tagihan Akhir : Rp " + totalAkhir);

            // 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
            long uangBayar = 0L;
            Console.Write("Masukkan Uang Pembayaran (Rp) : ");
            while (true)
            {
                while (tokenAntrean.Count == 0)
                {
                    string barisMasuk = Console.ReadLine();
                    if (barisMasuk == null)
                    {
                        Environment.Exit(1);
                    }
                    string[] potongan = barisMasuk.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                    for (int k = 0; k < potongan.Length; k++)
                    {
                        tokenAntrean.Enqueue(potongan[k]);
                    }
                }
                string tokenBayar = tokenAntrean.Dequeue();
                long parsedBayar;
                if (!long.TryParse(tokenBayar, out parsedBayar))
                {
                    tokenAntrean.Clear();
                    Console.WriteLine("[Peringatan]: Nominal uang tidak valid! Masukkan angka.");
                    Console.Write("Masukkan Uang Pembayaran (Rp) : ");
                    continue;
                }
                if (parsedBayar < totalAkhir)
                {
                    Console.WriteLine("[Peringatan]: Uang pembayaran kurang Rp "
                        + (totalAkhir - parsedBayar) + "! Silakan masukkan nominal yang cukup.");
                    Console.Write("Masukkan Uang Pembayaran (Rp) : ");
                    continue;
                }
                uangBayar = parsedBayar;
                break;
            }

            long kembalian = uangBayar - totalAkhir;

            // Perbarui rekapitulasi harian setelah transaksi sah lunas
            totalPelanggan++;
            totalOmsetHarian += totalAkhir;

            // 7. Cetak Struk Pembelian Konsumen (lengkap dengan waktuTransaksi)
            string garisTebal = new string('=', LEBAR_GARIS);
            Console.WriteLine();
            Console.WriteLine(garisTebal);
            Console.WriteLine("                     STRUK PEMBELIAN KONSUMEN");
            Console.WriteLine("                       " + NAMA_TOKO);
            Console.WriteLine(garisTebal);
            Console.WriteLine("No. Sesi        : #" + nomorSesi);
            Console.WriteLine("Waktu Transaksi : " + waktuTransaksi);
            Console.WriteLine("Kasir Bertugas  : " + namaMahasiswa
                + " (NPM: " + npmMahasiswa + ")");
            CetakGarisPemisah();

            for (int i = 0; i < jumlahItem; i++)
            {
                int idx = keranjangPilihan[i];
                Console.WriteLine(string.Format("{0,-3}{1,-24}{2,3} x Rp {3,6} = Rp {4,7}",
                    (i + 1) + ".",
                    namaBarang[idx],
                    keranjangQty[i],
                    hargaBarang[idx],
                    subtotalItem[i]));
            }
            CetakGarisPemisah();

            Console.WriteLine(string.Format("{0,-50}: Rp {1,8}", "Total Belanja Kotor", totalKotor));
            Console.WriteLine(string.Format("{0,-50}: Rp {1,8}", "Diskon Belanja (10% jika >= Rp 100000)", diskon));
            CetakGarisPemisah();
            Console.WriteLine(string.Format("{0,-50}: Rp {1,8}", "Total Tagihan Akhir", totalAkhir));
            Console.WriteLine(string.Format("{0,-50}: Rp {1,8}", "Uang Pembayaran", uangBayar));
            Console.WriteLine(string.Format("{0,-50}: Rp {1,8}", "Uang Kembalian", kembalian));
            Console.WriteLine(garisTebal);

            // 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
            Console.WriteLine();
            Console.Write("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
            while (true)
            {
                while (tokenAntrean.Count == 0)
                {
                    string barisMasuk = Console.ReadLine();
                    if (barisMasuk == null)
                    {
                        Environment.Exit(1);
                    }
                    string[] potongan = barisMasuk.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                    for (int k = 0; k < potongan.Length; k++)
                    {
                        tokenAntrean.Enqueue(potongan[k]);
                    }
                }
                string tokenSesi = tokenAntrean.Dequeue();
                int parsedSesi;
                if (!int.TryParse(tokenSesi, out parsedSesi))
                {
                    tokenAntrean.Clear();
                    Console.WriteLine("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                    Console.Write("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
                    continue;
                }
                if (parsedSesi != 1 && parsedSesi != 0)
                {
                    Console.WriteLine("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).");
                    Console.Write("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
                    continue;
                }
                lanjutSesi = parsedSesi;
                break;
            }

        } while (lanjutSesi == 1);

        // 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
        Console.WriteLine();
        CetakGarisPemisah();
        Console.WriteLine("              REKAPITULASI PENJUALAN HARIAN KASIR");
        CetakGarisPemisah();
        Console.WriteLine(string.Format("{0,-45}: {1} transaksi", "Total Pelanggan Dilayani", totalPelanggan));
        Console.WriteLine(string.Format("{0,-45}: Rp {1}", "Total Omset Penjualan Harian", totalOmsetHarian));
        CetakGarisPemisah();

        // 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
        TampilkanFooterProgram();
    }
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai: static void Main()]
 *       |
 *       v
 *    Set UTF8Encoding(false) -> Panggil TampilkanHeaderProgram()
 *       |
 *       v
 *    Inisialisasi 4 array paralel (kodeBarang, namaBarang, kategoriBarang,
 *    hargaBarang) + waktuTransaksi + accumulator harian (totalPelanggan, omset)
 *       |
 *       v
 *    +-> [Loop Sesi Pelanggan: do-while (lanjutSesi == 1)]
 *    |      |-> Alokasi ulang array keranjang sesi (otomatis bernilai 0)
 *    |      |-> Cetak tabel etalase 4 item via loop 'for' & string.Format
 *    |      |-> [Loop Keranjang: while (lanjutBelanja == 1)]
 *    |      |      |-> Input & validasi nomor barang (1..4) via Queue + TryParse
 *    |      |      |-> Input & validasi kuantitas (minimal 1)
 *    |      |      |-> Hitung subtotalItem & konfirmasi tambah barang (1/0)
 *    |      |-> Akumulasi totalKotor -> Evaluasi diskon 10% (>= 100000)
 *    |      |-> [Loop Pembayaran: while (uangBayar < totalAkhir)]
 *    |      |-> Hitung kembalian & tambah totalPelanggan + totalOmsetHarian
 *    |      |-> Cetak Struk Belanja lengkap dengan waktuTransaksi
 *    |      |-> Konfirmasi lanjut sesi berikutnya (1/0)
 *    +------+
 *       | (lanjutSesi == 0)
 *       v
 *    Cetak Rekapitulasi Penjualan Harian Kasir
 *       |
 *       v
 *    Panggil TampilkanFooterProgram() -> Cetak garansi 1x24 jam + identitas
 *       |
 *       v
 *    [Selesai: akhir Main()]
 *
 * 2. PENDALAMAN PUSTAKA & KOMPARASI DENGAN C++:
 *    - Pembungkus `class Program_Kasir_2a10` & `PascalCase` (Aturan 4.3 & 13.2):
 *      Sama seperti Java, C# mewajibkan kode berada di dalam `class`, padahal
 *      di Versi 2a10 kita belum memakai paradigma OOP (tidak ada objek/instance).
 *      Bedanya, konvensi resmi Microsoft .NET mewajibkan nama method/prosedur
 *      memakai PascalCase (`Main`, `CetakGarisPemisah`), bukan camelCase
 *      seperti pada C++ atau Java.
 *    - `Queue<string>` + `int.TryParse` vs `std::cin` (C++):
 *      `Console.ReadLine()` membaca satu baris penuh hingga `'\n'`. Dengan
 *      memecah spasi ke `Queue<string>` dan memvalidasi via `TryParse`, kita
 *      mendapat perilaku token-per-token persis seperti `std::cin >>` di C++,
 *      serta `tokenAntrean.Clear()` setara dengan `std::cin.ignore()`.
 *    - `string.Format("{0,-25}", ...)` vs `std::setw(25)` (C++):
 *      Angka negatif (`-25`) berarti rata kiri (`std::left`), sedangkan angka
 *      positif (`7`) berarti rata kanan (`std::right`).
 *    - `new UTF8Encoding(false)` (Bebas BOM):
 *      Parameter `false` mencegah .NET menyisipkan 3-byte UTF-8 BOM (`EF BB BF`)
 *      pada aliran teks/berkas yang dapat mengganggu pembacaan parser lintas OS.
 *    - `Environment.Exit(1)` vs `return 1;` di `main()` C++:
 *      Karena `Main()` bertipe `void`, kode keluar error saat EOF dikirim lewat
 *      `Environment.Exit(1)`.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai fitur C# 6+ (`$"..."` atau `out int x`) di compiler C# 5 (`csc.exe` v4.8):
 *      Compiler .NET Framework 4.8 akan menolak sintaks string interpolation
 *      `$"..."` dengan error CS1056; wajib pakai `string.Format` atau `+`.
 *    - Mengandalkan nilai variabel `out` setelah `TryParse` gagal:
 *      Jika `int.TryParse(s, out x)` mengembalikan `false`, C# menimpa nilai `x`
 *      menjadi `0`! Oleh karena itu selalu tampung hasil `TryParse` ke variabel
 *      sementara (seperti `parsedQty`) sebelum memperbarui variabel utama.
 *    - Memakai `Console.Read()` saja untuk membaca angka:
 *      `Console.Read()` hanya membaca kode ASCII satu karakter (misal `'1'`
 *      menjadi `49`), bukan angka `1` seperti pada `std::cin >> int` di C++.
 * ============================================================================
 */
