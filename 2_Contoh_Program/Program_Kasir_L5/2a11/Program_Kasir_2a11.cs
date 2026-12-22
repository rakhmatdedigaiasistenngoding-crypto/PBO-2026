/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi C#
 * Bahasa       : C# 5 (.NET Framework 4.8 / csc.exe - Komparasi Baseline C++)
 * Target UI    : WPF / .NET MAUI / Blazor (Enterprise Software & Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a11:
 * Melanjutkan Versi 2a10 (prosedur 'void' dekoratif tanpa parameter), pada
 * Versi 2a11 kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
 * 1. Prosedur Dinamis 'CetakGarisPemisah(char karakter = '=', int panjang = 65)':
 *    Tidak lagi kaku 65 karakter; pemanggil bisa menentukan simbol dan panjang
 *    garis secara fleksibel lewat Optional Parameters (parameter opsional).
 * 2. Prosedur Berparameter Data 'TampilkanEtalase(...)':
 *    Blok perulangan pencetakan daftar produk dipindahkan keluar dari 'Main()'
 *    ke prosedur terisolasi yang menerima 4 array paralel secara langsung.
 * 3. Prosedur Header & Footer Berparameter Identitas:
 *    'TampilkanHeaderProgram(...)' dan 'TampilkanFooterProgram(...)' menerima
 *    data identitas pengembang, versi, serta watermark biodata mahasiswa.
 * 4. Arsitektur Multi-Session POS & Clean Main:
 *    Fungsi 'Main()' kini lebih ramping karena logika tampilan etalase sudah
 *    didelegasikan ke prosedur berparameter. Pencetakan nota struk sengaja
 *    masih diletakkan di 'Main()' sebagai baseline pembanding bagi mahasiswa.
 *
 * Naming Conventions (Microsoft .NET Framework Design Guidelines - Aturan 4.3):
 * - Nama Class           : 'PascalCase', contoh: Program_Kasir_2a11.
 * - Nama Method/Prosedur : 'PascalCase' diawali kata kerja (verb) sesuai
 *                          standar resmi Microsoft .NET,
 *                          contoh: CetakGarisPemisah(), TampilkanEtalase().
 * - Variabel & Parameter : 'camelCase' deskriptif, contoh: totalTagihanAkhir.
 * - Konstanta Tetap      : 'PascalCase' atau 'UPPER_SNAKE_CASE' ('const'),
 *                          contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * *Catatan Kompromi Aturan 12: 5 variabel identitas template (namaPengembang,
 *  namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) memakai
 *  'camelCase' agar seragam di seluruh 9 bahasa pemrograman.*
 *
 * JEMBATAN PEMAHAMAN C# vs C++ (ATURAN 13):
 * 1. Struktur Pembungkus Class vs Prosedural Murni:
 *    Sama seperti Java dan berbeda dari C++, C# mewajibkan titik masuk 'Main()'
 *    serta seluruh subprogram berada di dalam pembungkus 'class Program_Kasir_2a11'.
 *    Meskipun memakai keyword 'class', versi 2a11 ini BELUM memakai OOP murni;
 *    semua subprogram bertipe 'static' agar berfungsi seperti prosedur C++.
 * 2. Padanan Perintah I/O, Array, & Kompatibilitas C# 5:
 *    - 'Console.WriteLine()' / 'Console.Write()' = 'cout <<' di C++.
 *    - Composite Formatting '"{0,-26}"' = 'left << setw(26)' di <iomanip> C++.
 *    - 'Console.ReadLine()' + 'int.TryParse(..., out angka)' = 'cin >> target'.
 *    - Array C# ('string[]', 'int[]') memiliki properti '.Length', sehingga tidak
 *      perlu mengirim parameter 'jumlahMaster' seperti array decay di C++.
 *    - Kode ini patuh C# 5 (compiler csc.exe v4.8): menggunakan 'string.Format'
 *      atau penggabungan '+', BUKAN string interpolation fitur C# 6 ke atas.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh program dosen ini murni berupa baseline kasir netral:
 * - Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
 *   BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
 *   BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
 * - Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
 *   dan dilengkapi sendiri oleh mahasiswa.
 *
 * TUGAS MAHASISWA (RINGKASAN):
 * 1. Perluas master etalase menjadi tepat 10 barang acak dari 20 produk master.
 * 2. Lengkapi 2 atribut yang hilang (stok bertipe int & satuan bertipe string
 *    dengan akhiran NPM masing-masing).
 * 3. Perbarui prosedur etalase menjadi 7 kolom, pindahkan pencetakan struk ke
 *    prosedur berparameter mandiri, serta lengkapi prosedur audit stok kritis
 *    dan reset keranjang sesuai modul soal Versi 2a11.
 * 4. Terapkan skema diskon NPM (5% ganjil / 10% genap jika total >= Rp 100.000).
 * 5. Isi variabel identitas template pada Header & Footer terminal.
 * ============================================================================
 */

using System;                     // Aturan 21: Pustaka inti .NET (Console, Environment, String)
using System.Collections.Generic; // Aturan 21: Menyediakan Queue<string> untuk penyangga token input
using System.Text;                // Aturan 21: Encoding teks UTF8Encoding(false) bebas 3-byte BOM

class Program_Kasir_2a11
{
    // ========================================================================
    // DEKLARASI PROSEDUR BERPARAMETER DOSEN (STATIC VOID = PROSEDUR)
    // ========================================================================

    /**
     * Prosedur 1: CetakGarisPemisah
     * Mencetak garis pembatas dengan simbol dan panjang kustom.
     * Seperti C++, C# 4/5 mendukung Optional Parameters dengan nilai default.
     */
    static void CetakGarisPemisah(char karakter = '=', int panjang = 65)
    {
        // Aturan 21: Konstruktor 'new string(char, int)' langsung membentuk teks berulang tanpa loop manual
        Console.WriteLine(new string(karakter, panjang));
    }

    /**
     * Prosedur 2: TampilkanHeaderProgram
     * Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
     * Di C#, 'string' bersifat immutable sehingga aman dilewatkan sebagai parameter
     * tanpa perlu kata kunci 'const &' seperti di C++.
     */
    static void TampilkanHeaderProgram(string namaPengembang,
                                       string namaMahasiswa,
                                       string npmMahasiswa,
                                       string kelasMahasiswa,
                                       string versiProgram)
    {
        CetakGarisPemisah('=', 75);
        Console.WriteLine("             SISTEM KASIR WARUNG MAKMUR JAYA (" + versiProgram + ")");
        Console.WriteLine("     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)");
        CetakGarisPemisah('=', 75);
        // Watermark Identitas Template (Aturan 12)
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Versi      : " + versiProgram);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa);
        Console.WriteLine("Status     : Baseline Master V2a11 (Prosedural Menuju PBO)");
        CetakGarisPemisah('-', 75);
        Console.WriteLine();
    }

    /**
     * Prosedur 3: TampilkanEtalase
     * Mencetak daftar inventaris produk 5 kolom dengan menerima array paralel.
     * Bandingkan dengan C++: C# memakai 'kode.Length' sehingga tidak perlu
     * mengirim argumen 'jumlahMaster' secara terpisah.
     */
    static void TampilkanEtalase(string[] kode,
                                 string[] nama,
                                 string[] kategori,
                                 int[] harga)
    {
        Console.WriteLine("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        // Aturan 21: Composite Formatting '{index,-lebar}' (rata kiri) & '{index,lebar}' (rata kanan),
        // padanan C# untuk manipulator 'left << setw(n)' dan 'right << setw(n)' di C++.
        Console.WriteLine("{0,-4}{1,-10}{2,-26}{3,-16}{4,15}",
            "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan");
        CetakGarisPemisah('-', 75);

        for (int i = 0; i < kode.Length; i++)
        {
            Console.WriteLine("{0,-4}{1,-10}{2,-26}{3,-16}{4,8}{5,-7}",
                (i + 1), kode[i], nama[i], kategori[i], "Rp ", harga[i]);
        }

        CetakGarisPemisah('-', 75);
    }

    /**
     * Prosedur 4: TampilkanFooterProgram
     * Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
     */
    static void TampilkanFooterProgram(string namaPengembang,
                                       string namaMahasiswa,
                                       string npmMahasiswa,
                                       string kelasMahasiswa,
                                       string versiProgram)
    {
        Console.WriteLine();
        CetakGarisPemisah('=', 75);
        Console.WriteLine("                  TERIMA KASIH ATAS KUNJUNGAN ANDA");
        Console.WriteLine("             Barang yang sudah dibeli tidak dapat ditukar");
        Console.WriteLine("            kecuali ada perjanjian retur maksimal 1x24 jam");
        Console.WriteLine("                dengan menyertakan struk transaksi sah.");
        CetakGarisPemisah('=', 75);
        Console.WriteLine(string.Format("Pengembang   : {0} ({1})", namaPengembang, versiProgram));
        Console.WriteLine(string.Format("Mahasiswa    : {0} (NPM: {1})", namaMahasiswa, npmMahasiswa));
        Console.WriteLine("Kelas        : " + kelasMahasiswa);
        Console.WriteLine("Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan");
        CetakGarisPemisah('=', 75);
    }

    /**
     * Fungsi Utilitas Input: BacaAngkaOrExit
     * Meniru perilaku 'cin >> target' + 'cin.ignore()' di C++ secara akurat:
     * membaca token angka bulat dari antrean baris input, membersihkan sisa
     * baris saat input bukan angka bulat, dan memanggil Environment.Exit(1) jika EOF.
     */
    static int BacaAngkaOrExit(Queue<string> tokenBuffer)
    {
        while (true)
        {
            while (tokenBuffer.Count == 0)
            {
                string baris = Console.ReadLine();
                if (baris == null)
                {
                    // Stream mencapai End-Of-File (EOF) -> hentikan proses dengan exit code 1
                    Environment.Exit(1);
                }

                string[] potongan = baris.Split(new char[] { ' ', '\t', '\r' },
                    StringSplitOptions.RemoveEmptyEntries);
                for (int i = 0; i < potongan.Length; i++)
                {
                    tokenBuffer.Enqueue(potongan[i]);
                }
            }

            string token = tokenBuffer.Dequeue();
            // Aturan C# 5: deklarasikan variabel 'angka' terlebih dahulu sebelum 'out'
            int angka;
            if (int.TryParse(token, out angka))
            {
                return angka;
            }

            // Buang sisa token di baris yang sama (padanan cin.ignore sampai '\n')
            tokenBuffer.Clear();
            Console.Write("[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ");
        }
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
    // ========================================================================
    static void Main()
    {
        // Pastikan keluaran UTF-8 tanpa 3-byte BOM agar identik byte-for-byte
        Console.OutputEncoding = new UTF8Encoding(false);

        // Penyangga token input untuk meniru aliran 'cin >>' di C++
        Queue<string> tokenBuffer = new Queue<string>();

        // ====================================================================
        // 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
        // ====================================================================
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 2a11";

        // Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
        // 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
        // 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
        // 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
        // 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
        // *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
        const int JUMLAH_MASTER = 4;

        string[] kodeBarang     = new string[] { "BRG08", "BRG01", "BRG18", "BRG15" };
        string[] namaBarang     = new string[] {
            "Susu Kental Manis",
            "Beras Ramos 5kg",
            "Garam Dapur Beryodium",
            "Pewangi Pakaian Segar"
        };
        string[] kategoriBarang = new string[] { "Minuman", "Sembako", "Bumbu Dapur", "Perlengkapan" };
        int[] hargaBarang       = new int[] { 12500, 75000, 4000, 16000 };

        // Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
        string namaKasir      = namaPengembang;
        string waktuTransaksi = "2026-11-09 10:30:00";

        // Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
        int totalPelangganShift = 0;
        int totalOmsetShift     = 0;

        // Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
        TampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        // ====================================================================
        // 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
        // ====================================================================
        int lanjutSesi = 0;

        do
        {
            // Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
            const int MAX_KERANJANG = 10;
            int[] keranjangIndexBarang = new int[MAX_KERANJANG];
            int[] keranjangQty         = new int[MAX_KERANJANG];
            int[] keranjangSubtotal    = new int[MAX_KERANJANG];
            int jumlahItemKeranjang    = 0;

            Console.WriteLine(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + (totalPelangganShift + 1) + " <<<");
            Console.WriteLine("Waktu Sistem : " + waktuTransaksi);
            CetakGarisPemisah('-', 75);

            // Panggil Prosedur Berparameter: kirim array paralel ke TampilkanEtalase()
            TampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang);

            // Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
            int lanjutBelanja = 1;
            while (lanjutBelanja == 1)
            {
                if (jumlahItemKeranjang >= MAX_KERANJANG)
                {
                    Console.WriteLine("[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal "
                        + MAX_KERANJANG + " item)!");
                    break;
                }

                Console.Write("\nPilih Nomor Barang (1 - " + JUMLAH_MASTER + ") : ");
                int nomorPilihan = BacaAngkaOrExit(tokenBuffer);

                // Menu Guarding: tolak pilihan di luar 1..JUMLAH_MASTER
                while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER)
                {
                    Console.Write("[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai "
                        + JUMLAH_MASTER + " : ");
                    nomorPilihan = BacaAngkaOrExit(tokenBuffer);
                }

                int indexDipilih = nomorPilihan - 1;
                Console.Write("Masukkan Jumlah Kuantitas Beli : ");
                int qtyBeli = BacaAngkaOrExit(tokenBuffer);

                // Validasi Kuantitas Positif (>= 1)
                while (qtyBeli <= 0)
                {
                    Console.Write("[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ");
                    qtyBeli = BacaAngkaOrExit(tokenBuffer);
                }

                // Simpan entri ke array keranjang
                int subtotalItem = hargaBarang[indexDipilih] * qtyBeli;
                keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
                keranjangQty[jumlahItemKeranjang]         = qtyBeli;
                keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
                jumlahItemKeranjang++;

                Console.WriteLine(string.Format("-> Berhasil ditambahkan: {0} ({1} unit) = Rp {2}",
                    namaBarang[indexDipilih], qtyBeli, subtotalItem));

                // Konfirmasi tambah item lagi
                Console.Write("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ");
                lanjutBelanja = BacaAngkaOrExit(tokenBuffer);

                while (lanjutBelanja != 1 && lanjutBelanja != 0)
                {
                    Console.Write("[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ");
                    lanjutBelanja = BacaAngkaOrExit(tokenBuffer);
                }
            }

            // Kalkulasi Total Belanja & Ringkasan Pembayaran
            int totalBelanjaKotor = 0;
            for (int i = 0; i < jumlahItemKeranjang; i++)
            {
                totalBelanjaKotor += keranjangSubtotal[i];
            }

            // Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
            int diskonBelanja     = 0;
            int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

            Console.WriteLine();
            CetakGarisPemisah('=', 75);
            Console.WriteLine("RINGKASAN PEMBAYARAN KONSUMEN");
            CetakGarisPemisah('-', 75);
            Console.WriteLine("{0,-28}: Rp {1}", "Total Belanja Kotor", totalBelanjaKotor);
            Console.WriteLine("{0,-28}: Rp {1}", "Diskon Belanja", diskonBelanja);
            Console.WriteLine("{0,-28}: Rp {1}", "Total Tagihan Akhir", totalTagihanAkhir);
            CetakGarisPemisah('-', 75);

            // Pembayaran Tunai & Validasi Underpayment
            Console.Write("Masukkan Uang Pembayaran Tunai : Rp ");
            int uangBayar = BacaAngkaOrExit(tokenBuffer);

            while (uangBayar < totalTagihanAkhir)
            {
                int selisihKurang = totalTagihanAkhir - uangBayar;
                Console.WriteLine("[Peringatan]: Uang pembayaran kurang sebesar Rp " + selisihKurang + "!");
                Console.Write("Masukkan kembali uang tunai yang mencukupi : Rp ");
                uangBayar = BacaAngkaOrExit(tokenBuffer);
            }

            int uangKembalian = uangBayar - totalTagihanAkhir;
            Console.WriteLine("Uang Kembalian Konsumen          : Rp " + uangKembalian);
            Console.WriteLine();

            // Cetak Nota Struk Belanja (baseline masih di Main sebagai pembanding)
            CetakGarisPemisah('=', 75);
            Console.WriteLine("                           WARUNG MAKMUR JAYA");
            Console.WriteLine("                      NOTA RESMI PENJUALAN RITEL");
            Console.WriteLine("Waktu Transaksi : " + waktuTransaksi);
            Console.WriteLine("Kasir Bertugas  : " + namaKasir);
            CetakGarisPemisah('-', 75);
            Console.WriteLine("{0,-4}{1,-26}{2,-8}{3,14}{4,18}",
                "No", "Nama Barang", "Qty", "Harga", "Subtotal");
            CetakGarisPemisah('-', 75);

            for (int i = 0; i < jumlahItemKeranjang; i++)
            {
                int idx = keranjangIndexBarang[i];
                Console.WriteLine("{0,-4}{1,-26}{2,-8}{3,7}{4,-7}{5,7}{6,-11}",
                    (i + 1),
                    namaBarang[idx],
                    keranjangQty[i],
                    "Rp ",
                    hargaBarang[idx],
                    "Rp ",
                    keranjangSubtotal[i]);
            }
            CetakGarisPemisah('-', 75);
            Console.WriteLine("{0,-38}: Rp {1}", "Total Tagihan Akhir", totalTagihanAkhir);
            Console.WriteLine("{0,-38}: Rp {1}", "Uang Pembayaran Tunai", uangBayar);
            Console.WriteLine("{0,-38}: Rp {1}", "Uang Kembalian", uangKembalian);
            CetakGarisPemisah('=', 75);
            Console.WriteLine();

            // Akumulasi Statistik Shift Kasir
            totalPelangganShift++;
            totalOmsetShift += totalTagihanAkhir;

            // Konfirmasi Pelanggan Berikutnya
            Console.Write("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ");
            lanjutSesi = BacaAngkaOrExit(tokenBuffer);

            while (lanjutSesi != 1 && lanjutSesi != 0)
            {
                Console.Write("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ");
                lanjutSesi = BacaAngkaOrExit(tokenBuffer);
            }
            Console.WriteLine();

        } while (lanjutSesi == 1);

        // ====================================================================
        // 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
        // ====================================================================
        CetakGarisPemisah('=', 75);
        Console.WriteLine("                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
        Console.WriteLine("                            WARUNG MAKMUR JAYA");
        Console.WriteLine("                       Penanggung Jawab : " + namaKasir);
        Console.WriteLine("                       Waktu Penutupan  : " + waktuTransaksi);
        CetakGarisPemisah('=', 75);
        Console.WriteLine("{0,-28}: {1} Transaksi", "Jumlah Pelanggan Dilayani", totalPelangganShift);
        Console.WriteLine("{0,-28}: Rp {1}", "Total Omset Penjualan", totalOmsetShift);
        Console.WriteLine("{0,-28}: {1}", "Status Operasional Kasir", "SHIFT SELESAI (KASIR RESMI DITUTUP)");
        CetakGarisPemisah('=', 75);

        // Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
        TampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *      -> [Atur UTF8Encoding(false), Queue Token, Identitas Aturan 12, & 4 Array Paralel]
 *      -> [Panggil TampilkanHeaderProgram(...)]
 *      -> [do { Reset Buffer Keranjang -> Panggil TampilkanEtalase(...)
 *               -> Loop Input Item & Menu Guarding -> Kalkulasi Total
 *               -> Validasi Pembayaran Tunai -> Cetak Nota Struk
 *               -> Akumulasi Shift -> Cek lanjutSesi == 1 }]
 *      -> [Cetak Laporan Rekapitulasi Shift Harian]
 *      -> [Panggil TampilkanFooterProgram(...)]
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & MEKANISME RUNTIME C# 5 vs C++ (ATURAN 21 & 13):
 *    - System.Text.UTF8Encoding(false) :
 *      Secara default di .NET Framework Windows, encoding UTF-8 dapat menulis
 *      3 byte penanda BOM (Byte Order Mark) di awal aliran teks/berkas.
 *      Mengisi parameter 'false' pada 'new UTF8Encoding(false)' memastikan
 *      keluaran maupun berkas teks bebas BOM sehingga presisi byte-for-byte.
 *    - Composite Formatting '"{0,-26}"' vs <iomanip> C++ :
 *      Berbeda dengan manipulator 'left << setw(26)' di C++ yang menempel
 *      persisten di stream 'cout', format '{indeks,lebar}' pada C# bersifat
 *      lokal per pemanggilan 'Console.WriteLine', sehingga bebas bocor format.
 *    - int.TryParse(token, out angka) vs cin >> target :
 *      C# memisahkan pembacaan teks ('Console.ReadLine()') dan konversi ke
 *      bilangan ('int.TryParse'). Pada C# 5, variabel 'angka' wajib sudah
 *      dideklarasikan sebelum dipakai sebagai argumen 'out'.
 *    - Environment.Exit(1) :
 *      Karena 'Main()' bertipe 'void' (bukan 'int main()' seperti C++), sinyal
 *      exit code error 1 saat EOF dikirim lewat 'Environment.Exit(1)'.
 *
 * 3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
 *    - Saat ini 4 atribut produk masih terpisah menjadi 4 array paralel
 *      (kodeBarang, namaBarang, kategoriBarang, hargaBarang) dan prosedur
 *      'TampilkanEtalase()' harus menerima keempat argumen tersebut.
 *    - Pada seri 3a nanti, data dan perilaku tersebut akan disatukan menjadi
 *      objek terstruktur, sehingga daftar argumen panjang tidak lagi diperlukan.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai fitur C# 6+ seperti '$"..."' (string interpolation), '=>'
 *      (expression body), atau 'out int angka' inline pada compiler C# 5
 *      (csc.exe v4.8) akan langsung menyebabkan error kompilasi CS1056/CS1525.
 *    - Lupa keyword 'static' pada prosedur pembantu sehingga tidak bisa
 *      dipanggil dari dalam 'static void Main()'.
 *    - Memakai 'int.Parse()' tanpa 'TryParse()' membuat program crash dengan
 *      'FormatException' ketika kasir tidak sengaja mengetik huruf.
 *    - Lupa mereset 'jumlahItemKeranjang = 0' pada awal iterasi 'do-while',
 *      menyebabkan keranjang pelanggan ke-1 ikut tercetak pada pelanggan ke-2.
 * ============================================================================
 */
