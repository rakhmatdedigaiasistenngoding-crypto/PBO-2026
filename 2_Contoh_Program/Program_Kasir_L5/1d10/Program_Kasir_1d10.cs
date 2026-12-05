/*
 * ============================================================================
 * NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
 * BAHASA         : C# (Kompatibel C# 5 / .NET Framework 4.8 csc.exe)
 * PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
 * ============================================================================
 *
 * DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
 * ----------------------------------------------------------------------------
 * Pada versi sebelumnya (1c40), kita sudah belajar percabangan untuk memilih
 * barang, menghitung diskon, dan memproses metode bayar. Namun, daftar etalase
 * serta baris isi keranjang masih dicetak manual baris demi baris per indeks
 * ([0], [1], dst). Kalau item bertambah jadi 20, kode bakal penuh copy-paste!
 *
 * Di Versi 1d10 ini, kita menerapkan prinsip DRY (Don't Repeat Yourself)
 * memakai perulangan terhitung (Counted Loop: for):
 *   1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
 *   2. Otomatisasi input keranjang tetap (KAPASITAS_KERANJANG = 2) via for-loop.
 *   3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
 *   4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
 *   5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.
 *
 * CATATAN ATURAN 9 (THE MISSING CODE METHOD):
 * ----------------------------------------------------------------------------
 * Contoh program dosen ini sengaja hanya memuat 4 barang master acak
 * (BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
 * dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
 * pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * ----------------------------------------------------------------------------
 * Mengacu pada Microsoft .NET Framework Design Guidelines & C# Coding Style:
 *   - PascalCase       : Nama Class dan nama Method statis
 *                        (contoh: Program_Kasir_1d10, TampilkanEtalase,
 *                        HitungTotalKeranjang, FormatRupiah).
 *   - UPPER_SNAKE_CASE : Konstanta sistem `const` sesuai konvensi proyek PBO
 *                        2026 (contoh: JUMLAH_BARANG, KAPASITAS_KERANJANG).
 *   - camelCase        : Variabel lokal, array data, dan parameter method
 *                        (contoh: katalogBarang, hargaBarang, totalBelanjaKotor).
 *
 * Kompromi Penamaan Konstanta Template Aturan 12 vs Aturan 4.3:
 *   Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap memakai camelCase agar
 *   seragam lintas 9 bahasa dan langsung dikenali sebagai slot biodata.
 *
 * KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
 * ----------------------------------------------------------------------------
 *   - Struktur Bahasa vs Paradigma: Seperti Java, C# MEWAJIBKAN semua kode
 *     berada di dalam blok `class` (pada C# 5 wajib ada `class` dan `Main()`).
 *     Namun di Versi 1d10 ini kita BELUM menerapkan konsep OOP murni—belum ada
 *     class `Barang` maupun objek `new Barang()`; semua fungsi masih `static`
 *     sebagai subprogram prosedural biasa, sama seperti C++.
 *   - Output terminal: `Console.WriteLine(...)` dan `Console.Error.WriteLine(...)`
 *     adalah padanan langsung dari `cout << ... << endl` dan `cerr << ... << endl`
 *     di C++.
 *   - Tipe data: `long` di C# (Int64) adalah padanan langsung `long long` di C++.
 *   - Kompatibilitas C# 5: Sengaja TIDAK memakai interpolasi `$"..."`, expression
 *     body `=>`, atau inline `out int x` (fitur C# 6/7+) agar 100% lolos compile
 *     di `csc.exe` .NET Framework 4.8.
 * ============================================================================
 */

using System;      // Namespace inti .NET (Console, Environment, Convert) - padanan <iostream> di C++
using System.Text; // Namespace manipulasi string & encoding (StringBuilder, UTF8Encoding)

class Program_Kasir_1d10
{
    // ========================================================================
    // KONSTANTA KONFIGURASI SISTEM (UPPER_SNAKE_CASE)
    // ========================================================================
    const int JUMLAH_BARANG = 4;               // Jumlah barang master acak pada baseline dosen
    const int KAPASITAS_KERANJANG = 2;         // Kapasitas tetap item belanja yang diproses for-loop
    const long BATAS_MIN_DISKON = 100000L;     // Ambang batas diskon 5%; `long` di C# padanan `long long` C++
    const int PERSEN_DISKON = 5;               // Besaran diskon standar 5% sesuai spesifikasi 1d10

    // ========================================================================
    // FUNGSI UTAMA (ENTRY POINT PROGRAM)
    // ========================================================================
    static void Main()
    {
        // Memastikan output console memakai UTF-8 tanpa 3-byte BOM agar konsisten lintas platform
        Console.OutputEncoding = new UTF8Encoding(false);

        // --------------------------------------------------------------------
        // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
        //    Variabel template ini wajib tampil di Header & Footer terminal.
        // --------------------------------------------------------------------
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1d10";

        // --------------------------------------------------------------------
        // 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - ARRAY 2D `[,]` & 1D)
        //    Kolom matriks katalogBarang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
        // --------------------------------------------------------------------
        string[,] katalogBarang = new string[JUMLAH_BARANG, 3]
        {
            {"BRG02", "Gula Pasir Putih",       "Sembako"},
            {"BRG05", "Tepung Terigu Segitiga", "Sembako"},
            {"BRG20", "Air Mineral Galon",      "Minuman"},
            {"BRG07", "Teh Celup Melati",       "Minuman"}
        };
        long[] hargaBarang = new long[JUMLAH_BARANG]
        {
            18000L, // BRG02
            13000L, // BRG05
            20000L, // BRG20
            8000L   // BRG07
        };

        // Array paralel untuk menyimpan pilihan indeks barang, kuantitas, dan subtotal tiap slot keranjang
        int[] keranjangPilihan = new int[KAPASITAS_KERANJANG];
        int[] keranjangQty     = new int[KAPASITAS_KERANJANG];
        long[] subtotalItem    = new long[KAPASITAS_KERANJANG];

        // --------------------------------------------------------------------
        // 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
        // --------------------------------------------------------------------
        TampilkanHeader(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
        TampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_BARANG);

        // --------------------------------------------------------------------
        // 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
        // --------------------------------------------------------------------
        if (!ProsesInputKeranjang(katalogBarang, JUMLAH_BARANG, KAPASITAS_KERANJANG,
                                  keranjangPilihan, keranjangQty))
        {
            Environment.Exit(1); // Keluar dengan exit code 1 bila input tidak valid atau EOF
        }

        // --------------------------------------------------------------------
        // 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
        // --------------------------------------------------------------------
        long totalBelanjaKotor = HitungTotalKeranjang(
            hargaBarang, keranjangPilihan, keranjangQty, subtotalItem, KAPASITAS_KERANJANG
        );

        // Aritmetika integer `long` agar diskon 5% bebas galat pembulatan floating-point
        long diskonBelanja = 0L;
        if (totalBelanjaKotor >= BATAS_MIN_DISKON)
        {
            diskonBelanja = (totalBelanjaKotor * PERSEN_DISKON) / 100L;
        }
        long totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        // --------------------------------------------------------------------
        // 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
        // --------------------------------------------------------------------
        Console.WriteLine("\n--- PROSES PEMBAYARAN TUNAI ---");
        Console.WriteLine("Total Belanja Kotor       : " + FormatRupiah(totalBelanjaKotor));
        Console.WriteLine(string.Format("Diskon Belanja ({0}%)       : {1}", PERSEN_DISKON, FormatRupiah(diskonBelanja)));
        Console.WriteLine("Total Tagihan Akhir       : " + FormatRupiah(totalTagihanAkhir));

        long uangBayar; // Di C# 5, variabel `out` wajib dideklarasikan sebelum pemanggilan method
        if (!BacaNominalAman("Masukkan Uang Tunai (Rp)  : ", out uangBayar))
        {
            Environment.Exit(1);
        }
        if (uangBayar < 0L)
        {
            Console.Error.WriteLine("[Error]: Uang tunai tidak boleh bernilai negatif.");
            Environment.Exit(1);
        }
        if (uangBayar < totalTagihanAkhir)
        {
            Console.WriteLine("[Info]: Uang tunai kurang sebesar "
                + FormatRupiah(totalTagihanAkhir - uangBayar) + ".");
        }

        long uangKembalian = uangBayar - totalTagihanAkhir;

        // --------------------------------------------------------------------
        // 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
        // --------------------------------------------------------------------
        TampilkanStruk(katalogBarang, hargaBarang, keranjangPilihan, keranjangQty,
                       subtotalItem, KAPASITAS_KERANJANG, namaPengembang,
                       totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
                       uangBayar, uangKembalian);
        TampilkanFooter(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }

    // ========================================================================
    // IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
    // ========================================================================

    // Memformat bilangan bulat menjadi format mata uang Indonesia, misal 116000 -> "Rp 116.000"
    static string FormatRupiah(long nominal)
    {
        bool negatif = (nominal < 0L);
        long nilaiAbs = negatif ? -nominal : nominal;
        string angkaStr = nilaiAbs.ToString(); // Konversi angka ke string (padanan `std::to_string` di C++)
        StringBuilder terformat = new StringBuilder();
        int panjang = angkaStr.Length;

        // Loop dari digit paling kiri ke kanan; sisipkan titik tiap sisa digit kelipatan 3
        for (int i = 0; i < panjang; i++)
        {
            terformat.Append(angkaStr[i]);
            int sisaDigit = panjang - 1 - i;
            if (sisaDigit > 0 && sisaDigit % 3 == 0)
            {
                terformat.Append('.');
            }
        }

        return (negatif ? "Rp -" : "Rp ") + terformat.ToString();
    }

    // Membaca satu token dipisah spasi/newline dari stdin (perilaku identik dengan `cin >>` di C++)
    static string BacaTokenAman()
    {
        int ch = Console.In.Read();
        while (ch != -1 && char.IsWhiteSpace((char)ch))
        {
            ch = Console.In.Read(); // Lewati spasi, tab, atau baris baru sebelum token
        }
        if (ch == -1)
        {
            return null; // Mengembalikan null jika End-Of-File (EOF) tercapai
        }

        StringBuilder sb = new StringBuilder();
        while (ch != -1 && !char.IsWhiteSpace((char)ch))
        {
            sb.Append((char)ch);
            ch = Console.In.Read();
        }
        return sb.ToString();
    }

    // Membaca masukan bertipe int dengan pengaman non-numerik dan EOF agar program tidak hang
    static bool BacaAngkaAman(string prompt, out int outNilai)
    {
        Console.Write(prompt); // `Write` tanpa newline agar kursor tetap sebaris dengan prompt
        string token = BacaTokenAman();
        if (token == null)
        {
            outNilai = 0;
            Console.Error.WriteLine("\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca.");
            return false;
        }
        if (!int.TryParse(token, out outNilai))
        {
            Console.Error.WriteLine("[Error]: Input tidak valid! Harap masukkan angka bulat.");
            return false;
        }
        return true;
    }

    // Membaca masukan bertipe long (nominal uang) secara aman terhadap non-numerik dan EOF
    static bool BacaNominalAman(string prompt, out long outNilai)
    {
        Console.Write(prompt);
        string token = BacaTokenAman();
        if (token == null)
        {
            outNilai = 0L;
            Console.Error.WriteLine("\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca.");
            return false;
        }
        if (!long.TryParse(token, out outNilai))
        {
            Console.Error.WriteLine("[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.");
            return false;
        }
        return true;
    }

    // Mencetak Header awal program lengkap dengan identitas Aturan 12
    static void TampilkanHeader(string namaPengembang,
                                string namaMahasiswa,
                                string npmMahasiswa,
                                string kelasMahasiswa,
                                string versiProgram)
    {
        string garisSamaDengan = new string('=', 70); // Konstruktor `new string(char, count)` menggandakan karakter
        Console.WriteLine(garisSamaDengan);
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Programmer : " + namaMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine(garisSamaDengan);
    }

    // Menelusuri array katalogBarang menggunakan for-loop (konsep DRY: tulis pola 1x, ulang N kali)
    static void TampilkanEtalase(string[,] katalogBarang,
                                 long[] hargaBarang,
                                 int jumlahBarang)
    {
        string garisStrip = new string('-', 70);

        Console.WriteLine("\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---");
        Console.WriteLine(garisStrip);
        // Placeholder `{index,-N}` di C# meratakan teks ke kiri selebar N karakter (padanan `left << setw(N)` C++)
        Console.WriteLine(string.Format("{0,-4}{1,-8}{2,-26}{3,-14}{4,-18}",
            "No", "Kode", "Nama Produk", "Kategori", "Harga"));
        Console.WriteLine(garisStrip);

        // Counted loop: berjalan dari indeks 0 sampai (jumlahBarang - 1) agar terhindar dari Off-By-One Error
        for (int i = 0; i < jumlahBarang; i++)
        {
            Console.WriteLine(string.Format("{0,-4}{1,-8}{2,-26}{3,-14}{4,-18}",
                (i + 1),
                katalogBarang[i, 0],
                katalogBarang[i, 1],
                katalogBarang[i, 2],
                FormatRupiah(hargaBarang[i])));
        }

        Console.WriteLine(garisStrip);
        Console.WriteLine(string.Format("[Info]: {0} produk berhasil dimuat ke etalase secara otomatis via for-loop.",
            jumlahBarang));
    }

    // Mengumpulkan pilihan barang & kuantitas pelanggan sebanyak kapasitasKeranjang via for-loop
    static bool ProsesInputKeranjang(string[,] katalogBarang,
                                     int jumlahBarang,
                                     int kapasitasKeranjang,
                                     int[] keranjangPilihan,
                                     int[] keranjangQty)
    {
        Console.WriteLine(string.Format("\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: {0} ITEM BELANJA) ---",
            kapasitasKeranjang));

        for (int j = 0; j < kapasitasKeranjang; j++)
        {
            int nomorPilihan;
            string promptPilih = string.Format("Pilih Nomor Barang ke-{0} (1-{1}) : ",
                (j + 1), jumlahBarang);

            if (!BacaAngkaAman(promptPilih, out nomorPilihan))
            {
                return false;
            }
            if (nomorPilihan < 1 || nomorPilihan > jumlahBarang)
            {
                Console.Error.WriteLine(string.Format("[Error]: Nomor barang {0} di luar rentang menu (1-{1}).",
                    nomorPilihan, jumlahBarang));
                return false;
            }

            int idx = nomorPilihan - 1; // Konversi nomor menu (mulai 1) ke indeks array C# (mulai 0)
            keranjangPilihan[j] = idx;

            int qty;
            string promptQty = "Jumlah Beli " + katalogBarang[idx, 1] + " : ";
            if (!BacaAngkaAman(promptQty, out qty))
            {
                return false;
            }
            if (qty <= 0)
            {
                Console.Error.WriteLine("[Error]: Jumlah beli harus lebih besar dari 0.");
                return false;
            }
            keranjangQty[j] = qty;
        }

        return true;
    }

    // Menghitung subtotal tiap item keranjang sekaligus mengakumulasi totalBelanjaKotor via for-loop
    static long HitungTotalKeranjang(long[] hargaBarang,
                                     int[] keranjangPilihan,
                                     int[] keranjangQty,
                                     long[] subtotalItem,
                                     int kapasitasKeranjang)
    {
        long totalBelanjaKotor = 0L; // Accumulator variable: wajib diinisialisasi 0 sebelum loop!

        for (int j = 0; j < kapasitasKeranjang; j++)
        {
            int idx = keranjangPilihan[j];
            subtotalItem[j] = (long)keranjangQty[j] * hargaBarang[idx];
            totalBelanjaKotor += subtotalItem[j]; // Operator += menambah nilai accumulator di tiap iterasi
        }

        return totalBelanjaKotor;
    }

    // Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang
    static void TampilkanStruk(string[,] katalogBarang,
                               long[] hargaBarang,
                               int[] keranjangPilihan,
                               int[] keranjangQty,
                               long[] subtotalItem,
                               int kapasitasKeranjang,
                               string namaKasir,
                               long totalBelanjaKotor,
                               long diskonBelanja,
                               long totalTagihanAkhir,
                               long uangBayar,
                               long uangKembalian)
    {
        string garisSamaDengan = new string('=', 70);
        string garisStrip = new string('-', 70);

        Console.WriteLine("\n" + garisSamaDengan);
        Console.WriteLine("                     STRUK PEMBELIAN KONSUMEN");
        Console.WriteLine("                       WARUNG MAKMUR JAYA");
        Console.WriteLine("                    Kasir : " + namaKasir);
        Console.WriteLine(garisSamaDengan);
        Console.WriteLine(string.Format("{0,-4}{1,-26}{2,-16}{3,-6}{4,-18}",
            "No", "Nama Produk", "Harga", "Qty", "Subtotal"));
        Console.WriteLine(garisStrip);

        for (int j = 0; j < kapasitasKeranjang; j++)
        {
            int idx = keranjangPilihan[j];
            Console.WriteLine(string.Format("{0,-4}{1,-26}{2,-16}{3,-6}{4,-18}",
                (j + 1),
                katalogBarang[idx, 1],
                FormatRupiah(hargaBarang[idx]),
                keranjangQty[j],
                FormatRupiah(subtotalItem[j])));
        }

        Console.WriteLine(garisStrip);
        Console.WriteLine("Total Belanja Kotor       : " + FormatRupiah(totalBelanjaKotor));
        Console.WriteLine(string.Format("Diskon Belanja ({0}%)       : {1}", PERSEN_DISKON, FormatRupiah(diskonBelanja)));
        Console.WriteLine("Total Tagihan Akhir       : " + FormatRupiah(totalTagihanAkhir));
        Console.WriteLine(garisStrip);
        Console.WriteLine("Uang Tunai Diserahkan     : " + FormatRupiah(uangBayar));
        Console.WriteLine("Uang Kembalian            : " + FormatRupiah(uangKembalian));
        Console.WriteLine(garisSamaDengan);
    }

    // Mencetak Footer penutup program dengan seluruh identitas Aturan 12
    static void TampilkanFooter(string namaPengembang,
                                string namaMahasiswa,
                                string npmMahasiswa,
                                string kelasMahasiswa,
                                string versiProgram)
    {
        string garisSamaDengan = new string('=', 70);
        Console.WriteLine("\n" + garisSamaDengan);
        Console.WriteLine(string.Format("PROGRAM TRANSAKSI SELESAI ({0})", versiProgram));
        Console.WriteLine("Terima kasih atas kunjungan Anda di Warung Makmur Jaya!");
        Console.WriteLine("Pengembang      : " + namaPengembang);
        Console.WriteLine(string.Format("Dikerjakan oleh : {0} ({1}) - Kelas: {2}",
            namaMahasiswa, npmMahasiswa, kelasMahasiswa));
        Console.WriteLine(garisSamaDengan);
    }
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
 *    [Mulai di static void Main()]
 *       |--> Set UTF8Encoding(false) & inisialisasi identitas + array katalog 4 barang
 *       |--> TampilkanHeader()      : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
 *       |--> TampilkanEtalase()     : for (i = 0 .. 3) cetak 4 barang acak otomatis
 *       |--> ProsesInputKeranjang() : for (j = 0 .. 1) input pilihan & qty + validasi EOF/range
 *       |--> HitungTotalKeranjang() : for (j = 0 .. 1) hitung subtotalItem[j] & akumulasi total
 *       |--> Evaluasi Diskon        : totalBelanjaKotor >= 100.000 ? diskon 5% : 0
 *       |--> Input Uang Bayar       : BacaNominalAman() + hitung uangKembalian
 *       |--> TampilkanStruk()       : for (j = 0 .. 1) cetak item struk + ringkasan bayar
 *       |--> TampilkanFooter()      : Cetak penutup & watermark identitas lengkap
 *    [Selesai normal (exit 0) / Environment.Exit(1) bila error]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA C++ (ATURAN 13)
 *    a) Array Multidimensi C# (`string[,]`) vs C++ (`string[][]`):
 *       - C# memiliki *Rectangular Array* asli `string[4, 3]` yang elemennya
 *         diakses memakai tanda koma `katalogBarang[i, 1]`, bukan `katalogBarang[i][1]`.
 *         Di memori heap CLR, seluruh elemen tersusun rapi dalam satu blok
 *         kontinu, berbeda dengan jagged array `string[][]` (array of arrays).
 *    b) Parameter `out` di C# 5 vs Referensi `int&` di C++:
 *       - Kata kunci `out` mewajibkan method mengisi nilai variabel sebelum
 *         return, dan pada compiler C# 5 variabel penampung wajib dideklarasikan
 *         terlebih dahulu sebelum dipassing ke `BacaAngkaAman(prompt, out x)`.
 *    c) `string.Format("{0,-26}", ...)` & `new string('=', 70)`:
 *       - Menggantikan manipulator stateful C++ (`setw`, `left`, `setfill`).
 *         Setiap panggilan `string.Format` bersifat terisolasi sehingga format
 *         alignment tidak pernah bocor ke baris berikutnya.
 *    d) `new System.Text.UTF8Encoding(false)`:
 *       - Mencegah .NET menyisipkan 3-byte UTF-8 BOM (`0xEF 0xBB 0xBF`) pada
 *         awal output atau berkas teks sehingga hasil tetap bersih byte-for-byte.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
 *    a) Memakai Fitur C# 6+ di Compiler C# 5 (`csc.exe` v4.8):
 *       Menulis `$"Total: {total}"`, `static void Foo() => ...`, atau `out int x`
 *       akan gagal kompilasi pada `csc.exe` bawaan .NET Framework 4.8. Selalu
 *       gunakan `string.Format(...)` dan deklarasi variabel `out` sebelumnya.
 *    b) Memakai `katalogBarang[i][0]` pada Array `string[,]`:
 *       Untuk array persegi panjang `string[,]`, C# mewajibkan indeks dipisah
 *       koma `katalogBarang[i, 0]`. Memakai `[][]` hanya berlaku untuk jagged array.
 *    c) `IndexOutOfRangeException` akibat Off-By-One:
 *       Menulis `for (int i = 0; i <= JUMLAH_BARANG; i++)` akan memicu runtime
 *       exception ketika `i` bernilai `4`.
 *    d) Pembagian Integer Saat Menghitung Diskon:
 *       `(5 / 100) * total` menghasilkan `0` karena pembagian bilangan bulat.
 *       Selalu tulis `(totalBelanjaKotor * PERSEN_DISKON) / 100L`.
 * ============================================================================
 */
