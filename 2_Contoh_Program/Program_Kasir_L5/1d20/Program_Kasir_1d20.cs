/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi C#
 * Bahasa       : C# (C# 5 / .NET Framework 4.8 csc.exe)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise & Desktop Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
 * terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
 * EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
 * 1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
 *    kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
 * 2. Validasi kuantitas pembelian ('while (qtyInput <= 0)') agar kasir tidak
 *    lolos menginput angka nol atau negatif.
 * 3. Validasi pembayaran tunai bertingkat ('while (uangBayar < totalTagihanAkhir)')
 *    untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
 * 4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
 * 5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.
 *
 * PEDAGOGICAL DESIGN: MENGAPA BERALIH KE 'while' LOOP?
 * - 'for' loop cocok ketika jumlah putaran PASTI sejak awal (misal mencetak 4
 *   barang di etalase).
 * - 'while' loop wajib dipakai saat jumlah putaran TIDAK BISA DITEBAK di awal,
 *   seperti berapa kali pelanggan merogoh dompet untuk menambah uang yang kurang
 *   atau berapa jenis barang yang ingin dibeli sebelum menekan 'T'.
 *
 * NAMING CONVENTIONS (MICROSOFT .NET C# GUIDELINES) & KOMPROMI ATURAN 12:
 * - Menurut Microsoft .NET Framework Design Guidelines:
 *   1) Nama Class dan Method ('Main', 'WriteLine') memakai 'PascalCase'
 *      (seperti 'Program_Kasir_1d20' mengikuti nama berkas versi).
 *   2) Variabel lokal dan parameter memakai 'camelCase' (contoh:
 *      'jumlahItemTerpilih', 'totalBelanjaKotor', 'uangBayar').
 *   3) Konstanta memakai 'const' dengan gaya 'PascalCase' pada standar .NET,
 *      namun untuk keselarasan lintas 9 bahasa proyek dipakai 'UPPER_SNAKE_CASE'
 *      ('JUMLAH_BARANG', 'MAX_KERANJANG').
 * - Catatan Kompromi Aturan 12 vs 4.3: Variabel identitas template
 *   ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') dideklarasikan memakai 'const string' bergaya 'camelCase'
 *   mengikuti kontrak template Aturan 12 agar seragam lintas bahasa dan mudah
 *   diisi mahasiswa sebagai watermark identitas.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Berbeda dengan C++ yang mengizinkan fungsi bebas 'int main()', bahasa C#
 *   mewajibkan seluruh kode dibungkus di dalam sebuah 'class' (di sini
 *   'class Program_Kasir_1d20') dengan titik masuk 'static void Main()'.
 *   Walaupun ada pembungkus 'class', paradigma versi 1d20 ini MASIH PROSEDURAL
 *   murni di dalam 'Main()' (belum membuat objek/instansiasi OOP).
 * - Output terminal 'Console.WriteLine(...)' dan 'Console.Write(...)' di C#
 *   adalah padanan langsung dari 'cout << ... << endl' dan 'cout << ...' di C++.
 * - Array 2D di C# memakai tanda koma 'string[,]' (rectangular array), bukan
 *   kurung siku ganda 'string[][]' seperti C++ atau Java.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
 * - Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
 *   BRG01, BRG14) dalam urutan non-sekuensial.
 * - Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya secara mandiri pada tugas praktikum.
 * ============================================================================
 */

using System; // Pustaka inti .NET untuk I/O terminal (Console), tipe dasar, dan Environment.Exit

class Program_Kasir_1d20
{
    static void Main()
    {
        // ====================================================================
        // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
        // ====================================================================
        // 'const string' di C# setara 'const string' di C++: nilai terkunci sejak kompilasi.
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1d20";

        // ====================================================================
        // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
        // ====================================================================
        // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
        // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
        const int JUMLAH_BARANG = 4;

        // Matriks Array 2D (Rectangular Array) di C# memakai koma: [Kode SKU, Nama Produk, Kategori]
        string[,] katalogBarang = new string[JUMLAH_BARANG, 3] {
            {"BRG03", "Minyak Goreng Sawit", "Sembako"},
            {"BRG08", "Susu Kental Manis", "Minuman"},
            {"BRG01", "Beras Ramos", "Sembako"},
            {"BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga"}
        };

        // Array 1D paralel untuk harga satuan barang (dalam Rupiah)
        int[] hargaBarang = new int[JUMLAH_BARANG] {
            35000, // Harga BRG03 - Minyak Goreng Sawit
            12500, // Harga BRG08 - Susu Kental Manis
            75000, // Harga BRG01 - Beras Ramos
            19500  // Harga BRG14 - Deterjen Bubuk Bersih
        };

        // ====================================================================
        // 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
        // ====================================================================
        // Console.WriteLine() mencetak teks + baris baru (padanan 'cout << ... << endl' di C++)
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        Console.WriteLine("Praktikum Pemrograman Berorientasi Objek 2026/2027");
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Nama       : " + namaMahasiswa);
        Console.WriteLine("======================================================================");
        Console.WriteLine();

        // ====================================================================
        // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
        // ====================================================================
        // 'for' tetap ideal di sini karena jumlah master etalase sudah pasti = 4.
        Console.WriteLine("DAFTAR PRODUK PILIHAN DI ETALASE:");
        Console.WriteLine("----------------------------------------------------------------------");
        // string.Format("{0,-4}", ...) meratakan teks ke kiri selebar 4 kolom (padanan 'left << setw(4)' C++)
        Console.WriteLine(string.Format("{0,-4}{1,-8}{2,-25}{3,-15}{4}",
            "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan"));
        Console.WriteLine("----------------------------------------------------------------------");

        for (int i = 0; i < JUMLAH_BARANG; i++)
        {
            Console.WriteLine(string.Format("{0,-4}{1,-8}{2,-25}{3,-15}Rp {4}",
                (i + 1),
                katalogBarang[i, 0],
                katalogBarang[i, 1],
                katalogBarang[i, 2],
                hargaBarang[i]));
        }
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("[Info]: " + JUMLAH_BARANG + " Produk berhasil dimuat ke etalase secara otomatis.");
        Console.WriteLine();

        // ====================================================================
        // 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
        // ====================================================================
        // Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
        // kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
        const int MAX_KERANJANG = 10;
        int[] keranjangPilihan = new int[MAX_KERANJANG]; // Menyimpan indeks barang (0..JUMLAH_BARANG-1)
        int[] keranjangQty     = new int[MAX_KERANJANG]; // Menyimpan kuantitas beli per item
        int[] subtotalItem     = new int[MAX_KERANJANG]; // Menyimpan subtotal harga per item

        int jumlahItemTerpilih = 0;
        char tambahLagi = 'Y';

        Console.WriteLine("--- INPUT TRANSAKSI KERANJANG BELANJA ---");
        while ((tambahLagi == 'Y' || tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG))
        {
            // Pada C# 5, variabel 'out' (nomorPilihan) wajib dideklarasikan sebelum dipanggil oleh int.TryParse
            int nomorPilihan = 0;
            // Console.Write() tidak pindah baris agar kursor tetap sejajar (padanan 'cout << "..."' tanpa endl)
            Console.Write("Pilih Nomor Barang di Etalase (1-" + JUMLAH_BARANG + ") : ");

            // Pengaman stream input: Console.ReadLine() mengembalikan null saat EOF (baru di 1d20)
            string rawNomor = Console.ReadLine();
            while (rawNomor != null && rawNomor.Trim().Length == 0)
            {
                rawNomor = Console.ReadLine();
            }
            if (rawNomor == null)
            {
                Console.WriteLine("\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.");
                break;
            }

            // int.TryParse() mencoba konversi teks ke int secara aman tanpa crash jika user ketik huruf
            if (!int.TryParse(rawNomor.Trim(), out nomorPilihan))
            {
                Console.WriteLine("[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.");
                continue;
            }

            // Cek apakah nomor barang berada pada rentang etalase yang sah
            if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_BARANG)
            {
                int idx = nomorPilihan - 1; // Konversi 1-based user input ke 0-based index array

                // Validasi Kuantitas Positif via 'while' (Sanity Check)
                // Kondisi diuji di awal: selama qtyInput <= 0, kasir dikunci untuk input ulang
                int qtyInput = 0;
                while (qtyInput <= 0)
                {
                    Console.Write("Jumlah Beli " + katalogBarang[idx, 1] + " : ");
                    string rawQty = Console.ReadLine();
                    while (rawQty != null && rawQty.Trim().Length == 0)
                    {
                        rawQty = Console.ReadLine();
                    }
                    if (rawQty == null)
                    {
                        Console.WriteLine("\n[Info]: Input berakhir (EOF). Transaksi dihentikan.");
                        Environment.Exit(1); // Keluar paksa dengan exit code 1 (padanan 'return 1;' di main C++)
                    }

                    int parsedQty;
                    if (!int.TryParse(rawQty.Trim(), out parsedQty))
                    {
                        qtyInput = 0;
                        Console.WriteLine("[Peringatan]: Kuantitas harus berupa angka bulat positif!");
                        continue;
                    }
                    qtyInput = parsedQty;
                    if (qtyInput <= 0)
                    {
                        Console.WriteLine("[Peringatan]: Kuantitas harus minimal 1!");
                    }
                }

                // Simpan transaksi item yang valid ke slot aktif keranjang
                keranjangPilihan[jumlahItemTerpilih] = idx;
                keranjangQty[jumlahItemTerpilih] = qtyInput;
                jumlahItemTerpilih++;

                // Tanya konfirmasi tambah barang jika kapasitas buffer masih tersedia
                if (jumlahItemTerpilih < MAX_KERANJANG)
                {
                    Console.Write("Tambah barang belanjaan lagi? (Y/T) : ");
                    string rawTambah = Console.ReadLine();
                    while (rawTambah != null && rawTambah.Trim().Length == 0)
                    {
                        rawTambah = Console.ReadLine();
                    }
                    if (rawTambah == null)
                    {
                        Console.WriteLine("\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran.");
                        tambahLagi = 'T';
                    }
                    else
                    {
                        tambahLagi = rawTambah.Trim()[0];
                    }
                    Console.WriteLine();
                }
                else
                {
                    Console.WriteLine("[Info]: Keranjang belanja telah mencapai batas maksimum ("
                        + MAX_KERANJANG + " item)!");
                    tambahLagi = 'T';
                }
            }
            else
            {
                Console.WriteLine("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.");
            }
        }

        // Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
        if (jumlahItemTerpilih == 0)
        {
            Console.WriteLine("[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan.");
            Console.WriteLine("======================================================================");
            Console.WriteLine("PROGRAM TRANSAKSI SELESAI (" + versiProgram + ")");
            Console.WriteLine("Pengembang     : " + namaPengembang);
            Console.WriteLine("Kasir Bertugas : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
            Console.WriteLine("======================================================================");
            return;
        }

        Console.WriteLine("[Info]: Pengisian keranjang belanja selesai. Total "
            + jumlahItemTerpilih + " jenis barang dipilih.");
        Console.WriteLine();

        // ====================================================================
        // 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
        // ====================================================================
        int totalBelanjaKotor = 0; // Accumulator variable untuk menjumlahkan seluruh subtotal
        for (int j = 0; j < jumlahItemTerpilih; j++)
        {
            int idx = keranjangPilihan[j];
            subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
            totalBelanjaKotor += subtotalItem[j];
        }

        // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
        int diskonBelanja = 0;
        if (totalBelanjaKotor >= 100000)
        {
            // Casting eksplisit '(int)' di C# setara 'static_cast<int>(...)' di C++
            diskonBelanja = (int)(totalBelanjaKotor * 0.05 + 0.5);
        }
        int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        // ====================================================================
        // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("Total Tagihan Kotor   : Rp " + totalBelanjaKotor);
        Console.WriteLine("Potongan Diskon (5%)  : Rp " + diskonBelanja);
        Console.WriteLine("Total Tagihan Akhir   : Rp " + totalTagihanAkhir);
        Console.WriteLine("======================================================================");

        int uangBayar = 0;
        bool inputBayarValid = false;
        while (!inputBayarValid)
        {
            Console.Write("Masukkan Uang Tunai   : Rp ");
            string rawBayar = Console.ReadLine();
            while (rawBayar != null && rawBayar.Trim().Length == 0)
            {
                rawBayar = Console.ReadLine();
            }
            if (rawBayar == null)
            {
                Console.WriteLine("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                Environment.Exit(1);
            }

            int parsedBayar;
            if (int.TryParse(rawBayar.Trim(), out parsedBayar))
            {
                uangBayar = parsedBayar;
                inputBayarValid = true;
            }
            else
            {
                Console.WriteLine("[Peringatan]: Nominal uang tunai harus berupa angka!");
            }
        }

        // Selama uang tunai masih kurang dari total tagihan, tolak penyelesaian & tagih ulang
        while (uangBayar < totalTagihanAkhir)
        {
            int kekurangan = totalTagihanAkhir - uangBayar;
            Console.WriteLine("[Peringatan]: Uang pembayaran kurang Rp " + kekurangan
                + "! Total tagihan: Rp " + totalTagihanAkhir + ".");
            Console.Write("Silakan masukkan nominal uang yang mencukupi: Rp ");

            string rawBayarUlang = Console.ReadLine();
            while (rawBayarUlang != null && rawBayarUlang.Trim().Length == 0)
            {
                rawBayarUlang = Console.ReadLine();
            }
            if (rawBayarUlang == null)
            {
                Console.WriteLine("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                Environment.Exit(1);
            }

            int parsedBayarUlang;
            if (int.TryParse(rawBayarUlang.Trim(), out parsedBayarUlang))
            {
                uangBayar = parsedBayarUlang;
            }
            else
            {
                uangBayar = 0;
                Console.WriteLine("[Peringatan]: Nominal uang tunai harus berupa angka!");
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
        Console.WriteLine(string.Format("{0,-4}{1,-25}{2,-15}{3,-6}{4}",
            "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal"));
        Console.WriteLine("----------------------------------------------------------------------");

        for (int j = 0; j < jumlahItemTerpilih; j++)
        {
            int idx = keranjangPilihan[j];
            Console.WriteLine(string.Format("{0,-4}{1,-25}Rp {2,-12}{3,-6}Rp {4}",
                (j + 1),
                katalogBarang[idx, 1],
                hargaBarang[idx],
                keranjangQty[j],
                subtotalItem[j]));
        }

        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine(string.Format("{0,-29}: Rp {1}", "Total Belanja Kotor", totalBelanjaKotor));
        Console.WriteLine(string.Format("{0,-29}: Rp {1}", "Diskon Belanja (5%)", diskonBelanja));
        Console.WriteLine(string.Format("{0,-29}: Rp {1}", "Total Tagihan Akhir", totalTagihanAkhir));
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine(string.Format("{0,-29}: Rp {1}", "Uang Tunai Diserahkan", uangBayar));
        Console.WriteLine(string.Format("{0,-29}: Rp {1}", "Uang Kembalian", uangKembalian));
        Console.WriteLine("======================================================================");
        Console.WriteLine();

        // ====================================================================
        // 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
        // ====================================================================
        Console.WriteLine("======================================================================");
        Console.WriteLine("PROGRAM TRANSAKSI SELESAI (" + versiProgram + ")");
        Console.WriteLine("Terima kasih telah berbelanja di Warung Makmur Jaya!");
        Console.WriteLine("Pengembang     : " + namaPengembang);
        Console.WriteLine("Kasir Bertugas : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
        Console.WriteLine("======================================================================");
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
 *    [Inisialisasi Identitas & 4 Master Produk]
 *      -> [Cetak Header & Etalase via 'for']
 *      -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
 *           |-- [Validasi Nomor Barang 1..4]
 *           '-- [Loop Validasi Kuantitas 'while (qtyInput <= 0)']
 *      -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
 *      -> [Loop Validasi Pembayaran 'while (uangBayar < totalTagihanAkhir)']
 *      -> [Cetak Struk Belanja via 'for' (sebanyak jumlahItemTerpilih)]
 *      -> [Cetak Footer Identitas & Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU VERSI 1d20 (ATURAN 21):
 *    - 'int.TryParse(string, out int)' vs 'cin >> int' C++:
 *      Di C++, salah mengetik huruf pada 'cin >> int' membuat aliran masuk ke
 *      status 'failbit' yang wajib dibersihkan lewat 'cin.clear()' dan
 *      'cin.ignore()'. Pada C#, input dibaca sebagai 'string' utuh via
 *      'Console.ReadLine()' (mengembalikan 'null' jika EOF), lalu diuji dengan
 *      'int.TryParse(...)'. Metode ini mengembalikan 'true' jika sukses dan
 *      'false' jika gagal tanpa melempar exception, sehingga aman untuk loop
 *      validasi berulang.
 *    - Kompatibilitas C# 5 ('csc.exe' v4.8):
 *      Pada C# 5 (berbeda dengan C# 6+ modern), string interpolation dan inline
 *      declaration belum tersedia. Oleh karena itu variabel 'out' wajib
 *      dideklarasikan di baris terpisah sebelum memanggil 'int.TryParse', dan
 *      pemformatan teks menggunakan 'string.Format("{0,-29}", ...)' atau
 *      penggabungan '+'.
 *    - 'Environment.Exit(1)':
 *      Karena 'Main()' bertipe 'void' (bukan 'int' seperti di C++), keluar dari
 *      program dengan kode galat non-nol (exit code 1) dilakukan melalui
 *      'Environment.Exit(1)'.
 *    - Transisi Terminologi Prosedural vs PBO (Aturan 13):
 *      Meskipun kode dibungkus 'class Program_Kasir_1d20' sesuai syarat sintaks
 *      C#, data seperti 'katalogBarang' dan 'hargaBarang' masih berupa variabel
 *      lokal prosedural di dalam 'Main()'. Di Versi 3a nanti, data tersebut
 *      berubah istilah menjadi Field/Property dan fungsi menjadi Method di
 *      dalam Class domain tersendiri.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai 'int.Parse(...)' tanpa 'TryParse': jika pengguna tidak sengaja
 *      menekan huruf, 'int.Parse()' langsung crash ('FormatException').
 *    - Mengakses array 2D C# dengan 'katalogBarang[i][0]' seperti di C++/Java:
 *      untuk rectangular array 'string[,]', C# mewajibkan satu pasang kurung
 *      siku dengan koma: 'katalogBarang[i, 0]'.
 *    - Menaruh titik koma di ujung kondisi while: 'while (qtyInput <= 0);'
 *      akan membuat program menggantung selamanya pada loop kosong.
 * ============================================================================
 */
