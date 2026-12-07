/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi C#
 * Bahasa       : C# (C# 5 / .NET Framework 4.8 Enterprise Desktop & Web)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Kasir Desktop & Cross-Platform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
 * dengan memisahkan Prosedur (void) dan Fungsi Berpenilai Kembali (return value) serta
 * mengambil waktu sistem komputer secara otomatis:
 * 1. Pemisahan Prosedur (void) vs Fungsi Berpenilai Kembali (return value):
 *    - Prosedur (static void) dipakai untuk aksi tampilan/efek samping seperti
 *      TampilkanHeaderProgram(), CetakGarisPemisah(), TampilkanEtalase(),
 *      CetakLaporanRekapitulasi(), dan TampilkanFooterProgram().
 *    - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
 *      a. HitungSubtotal(int harga, int kuantitas) -> int
 *      b. HitungKembalian(int totalTagihan, int uangBayar) -> int
 *      c. DapatkanWaktuSistem() -> string (format Indonesia: dd-MM-yyyy HH:mm:ss)
 * 2. Clean Main Orchestrator:
 *    Method Main() tidak lagi menghitung perkalian/pengurangan nominal secara terbuka,
 *    melainkan mendelegasikannya ke fungsi modular dan mengorkestrasi sesi multi-pelanggan.
 * 3. Klarifikasi Paradigma vs C++ (Aturan 13):
 *    - Di C++, fungsi dan prosedur bisa berdiri bebas di luar class. Sebaliknya, sintaks
 *      C# 5 MEWAJIBKAN kode dibungkus di dalam 'class Program_Kasir_2a20' (mirip Java).
 *    - Meskipun memakai kata kunci 'class', pada versi 2a20 kita BELUM menerapkan PBO
 *      (belum membuat objek dengan 'new Program_Kasir_2a20()'). Semua subprogram
 *      bersifat 'static' layaknya prosedur dan fungsi prosedural murni di C++.
 *    - Kelak di Seri 3a, variabel lokal akan menjadi Property/Field dan subprogram
 *      static akan berevolusi menjadi Method milik objek nyata.
 *
 * STANDAR PENAMAAN INTERNASIONAL (MICROSOFT .NET DESIGN GUIDELINES - NAMING CONVENTIONS):
 * 1. Nama Class & Method : PascalCase (UpperCamelCase), contoh: Program_Kasir_2a20,
 *    HitungSubtotal(), TampilkanEtalase(). (Padanan camelCase di C++/Java).
 * 2. Variabel & Parameter: camelCase deskriptif, contoh: totalTagihanAkhir, uangBayar.
 * 3. Konstanta Lokal     : UPPER_SNAKE_CASE atau PascalCase untuk batas tetap,
 *    contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * 4. Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs 4.3):
 *    Variabel konstanta identitas Aturan 12 (namaPengembang, namaMahasiswa,
 *    npmMahasiswa, kelasMahasiswa, versiProgram) sengaja memakai gaya camelCase
 *    agar konsisten dengan kontrak template identitas lintas bahasa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
 *   BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
 *   BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
 * - Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
 *   dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
 * - Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
 *   prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
 * ============================================================================
 */

using System; // Pustaka dasar .NET (Console I/O, DateTime, Environment) - padanan <iostream> & <ctime> di C++
using System.Collections.Generic; // Menyediakan Queue<string> untuk antrean token input terminal
using System.Globalization; // Menyediakan CultureInfo.InvariantCulture agar format angka/waktu tidak terpengaruh regional OS

class Program_Kasir_2a20 {

    // ========================================================================
    // DEKLARASI PROSEDUR MODULAR (STATIC VOID - EFEK SAMPING TAMPILAN)
    // ========================================================================

    /**
     * Prosedur 1: CetakGarisPemisah
     * Mencetak garis pembatas antarmuka secara dinamis agar kode rapi (DRY).
     * Komparasi C++: Seperti C++, C# mendukung parameter opsional (default parameter).
     */
    static void CetakGarisPemisah(char karakter = '=', int panjang = 75) {
        // Konstruktor new string(karakter, panjang) mengulang karakter tanpa loop for manual
        Console.WriteLine(new string(karakter, panjang));
    }

    /**
     * Prosedur 2: TampilkanHeaderProgram
     * Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
     * Komparasi C++: Console.WriteLine(...) menggantikan std::cout << ... << std::endl.
     */
    static void TampilkanHeaderProgram(string namaPengembang,
                                       string namaMahasiswa,
                                       string npmMahasiswa,
                                       string kelasMahasiswa,
                                       string versiProgram) {
        CetakGarisPemisah('=', 75);
        Console.WriteLine("             SISTEM KASIR WARUNG MAKMUR JAYA (" + versiProgram + ")");
        Console.WriteLine("    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem");
        CetakGarisPemisah('=', 75);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Nama       : " + namaMahasiswa);
        Console.WriteLine("Status     : Baseline Dosen " + versiProgram + " (Prosedural Modular)");
        CetakGarisPemisah('-', 75);
        Console.WriteLine();
    }

    /**
     * Prosedur 3: TampilkanEtalase
     * Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
     * Komparasi C++: Array C# tidak mengalami pointer decay seperti array C++, melainkan
     * objek referensi berproperti '.Length'; 'jumlahMaster' tetap dikirim demi keseragaman.
     */
    static void TampilkanEtalase(string[] kode,
                                 string[] nama,
                                 string[] kategori,
                                 int[] harga,
                                 int jumlahMaster) {
        Console.WriteLine("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
        // Composite formatting {0,-4} (rata kiri 4 char) dan {4,14} (rata kanan 14 char) kompatibel penuh C# 5
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                "{0,-4}{1,-10}{2,-26}{3,-16}{4,14}",
                "No", "Kode", "Nama Barang", "Kategori", "Harga Satuan"));
        CetakGarisPemisah('-', 75);

        for (int i = 0; i < jumlahMaster; i++) {
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                    "{0,-4}{1,-10}{2,-26}{3,-16}{4,6}{5,8}",
                    (i + 1), kode[i], nama[i], kategori[i], "Rp ", harga[i]));
        }
        CetakGarisPemisah('-', 75);
    }

    /**
     * Prosedur 4: CetakLaporanRekapitulasi
     * Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
     */
    static void CetakLaporanRekapitulasi(string namaPengembang,
                                         string waktuPenutupan,
                                         int totalPelangganShift,
                                         int totalOmsetShift) {
        CetakGarisPemisah('=', 75);
        Console.WriteLine("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
        Console.WriteLine("                         WARUNG MAKMUR JAYA");
        CetakGarisPemisah('-', 75);
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: {1}", "Penanggung Jawab Kasir", namaPengembang));
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: {1}", "Waktu Penutupan Shift", waktuPenutupan));
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: {1} Transaksi", "Jumlah Pelanggan Dilayani", totalPelangganShift));
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: Rp {1}", "Total Omset Penjualan", totalOmsetShift));
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: SHIFT SELESAI (KASIR RESMI DITUTUP)", "Status Operasional Kasir"));
        CetakGarisPemisah('=', 75);
    }

    /**
     * Prosedur 5: TampilkanFooterProgram
     * Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
     */
    static void TampilkanFooterProgram(string namaPengembang,
                                       string namaMahasiswa,
                                       string npmMahasiswa,
                                       string kelasMahasiswa,
                                       string versiProgram) {
        Console.WriteLine();
        CetakGarisPemisah('=', 75);
        Console.WriteLine("               TERIMA KASIH ATAS KUNJUNGAN ANDA");
        Console.WriteLine("          Barang yang sudah dibeli dapat ditukar dalam");
        Console.WriteLine("             waktu maksimal 1x24 jam dengan struk sah.");
        CetakGarisPemisah('-', 75);
        Console.WriteLine("Pengembang : " + namaPengembang);
        Console.WriteLine("Kelas      : " + kelasMahasiswa);
        Console.WriteLine("NPM        : " + npmMahasiswa);
        Console.WriteLine("Nama       : " + namaMahasiswa);
        Console.WriteLine("Versi      : " + versiProgram + " (Sesi Kasir Berakhir Aman)");
        CetakGarisPemisah('=', 75);
    }

    // ========================================================================
    // DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
    // ========================================================================

    /**
     * Fungsi 1: HitungSubtotal (Pure Function)
     * Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
     */
    static int HitungSubtotal(int harga, int kuantitas) {
        return harga * kuantitas;
    }

    /**
     * Fungsi 2: HitungKembalian (Pure Function)
     * Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
     */
    static int HitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    /**
     * Fungsi 3: DapatkanWaktuSistem
     * Membaca jam sistem komputer via DateTime.Now dan memformatnya ke pola Indonesia
     * dd-MM-yyyy HH:mm:ss dengan InvariantCulture agar pemisah tetap '-' dan ':'.
     */
    static string DapatkanWaktuSistem() {
        return DateTime.Now.ToString("dd-MM-yyyy HH:mm:ss", CultureInfo.InvariantCulture);
    }

    /**
     * Fungsi Pembantu: BacaAngka
     * Membaca token bilangan bulat dari stdin (mendukung input per baris maupun per spasi
     * layaknya std::cin >> di C++). Jika stream input berakhir (EOF) atau input bukan angka,
     * program dihentikan rapi dengan kode keluar 1 via Environment.Exit(1).
     */
    static int BacaAngka(Queue<string> bufferToken) {
        while (bufferToken.Count == 0) {
            string baris = Console.ReadLine();
            if (baris == null) {
                Console.Error.WriteLine("[Error Fatal]: Aliran input berakhir tidak terduga (EOF)!");
                Environment.Exit(1);
            }
            string[] potongan = baris.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
            for (int i = 0; i < potongan.Length; i++) {
                bufferToken.Enqueue(potongan[i]);
            }
        }

        string token = bufferToken.Dequeue();
        // C# 5 mewajibkan deklarasi variabel 'out' sebelum pemanggilan TryParse
        int nilai;
        if (!int.TryParse(token, NumberStyles.Integer, CultureInfo.InvariantCulture, out nilai)) {
            Console.Error.WriteLine("[Error Fatal]: Input '" + token + "' bukan bilangan bulat yang valid!");
            Environment.Exit(1);
        }
        return nilai;
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ORCHESTRATOR)
    // ========================================================================
    static void Main() {
        // --------------------------------------------------------------------
        // 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
        // --------------------------------------------------------------------
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 2a20";

        // --------------------------------------------------------------------
        // 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
        // --------------------------------------------------------------------
        // Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
        // 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
        // 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
        // 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
        // 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
        const int JUMLAH_MASTER = 4;

        string[] kodeBarang     = new string[] { "BRG03", "BRG14", "BRG07", "BRG20" };
        string[] namaBarang     = new string[] {
            "Minyak Goreng Sawit",
            "Deterjen Bubuk Bersih",
            "Teh Celup Melati",
            "Air Mineral Galon"
        };
        string[] kategoriBarang = new string[] { "Sembako", "Perlengkapan", "Minuman", "Minuman" };
        int[] hargaBarang       = new int[] { 35000, 19500, 8000, 20000 };

        // Antrean token lokal untuk pembacaan input interaktif (padanan std::cin di C++)
        Queue<string> bufferToken = new Queue<string>();

        // Akumulator rekapitulasi shift kasir lintas sesi
        int totalPelangganShift = 0;
        int totalOmsetShift = 0;
        int lanjutSesi = 0;

        // Tampilkan Header pembuka program beserta identitas Aturan 12
        TampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

        // --------------------------------------------------------------------
        // 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
        // --------------------------------------------------------------------
        do {
            // Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
            const int MAX_KERANJANG = 20;
            int[] keranjangIndexBarang = new int[MAX_KERANJANG];
            int[] keranjangQty         = new int[MAX_KERANJANG];
            int[] keranjangSubtotal    = new int[MAX_KERANJANG];
            int jumlahItemKeranjang    = 0;

            string waktuTransaksi = DapatkanWaktuSistem();

            Console.WriteLine(">>> MEMULAI TRANSAKSI PELANGGAN KE-" + (totalPelangganShift + 1) + " <<<");
            Console.WriteLine("Waktu Sistem : " + waktuTransaksi);
            CetakGarisPemisah('-', 75);

            TampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

            // Pengisian keranjang dinamis ('while' loop)
            int lanjutBelanja = 1;
            while (lanjutBelanja == 1) {
                if (jumlahItemKeranjang >= MAX_KERANJANG) {
                    Console.WriteLine("[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal "
                            + MAX_KERANJANG + " item)!");
                    break;
                }

                Console.Write("\nPilih Nomor Barang (1 - " + JUMLAH_MASTER + ") : ");
                int nomorPilihan = BacaAngka(bufferToken);

                // Menu Guarding: Pastikan nomor barang valid dalam rentang 1..JUMLAH_MASTER
                while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                    Console.Write("[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai "
                            + JUMLAH_MASTER + " : ");
                    nomorPilihan = BacaAngka(bufferToken);
                }

                int indexDipilih = nomorPilihan - 1;
                Console.Write("Masukkan Jumlah Kuantitas Beli : ");
                int qtyBeli = BacaAngka(bufferToken);

                // Menu Guarding: Pastikan kuantitas minimal 1 unit
                while (qtyBeli <= 0) {
                    Console.Write("[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ");
                    qtyBeli = BacaAngka(bufferToken);
                }

                // Delegasikan perhitungan subtotal ke fungsi HitungSubtotal() (bukan rumus terbuka)
                int subtotalItem = HitungSubtotal(hargaBarang[indexDipilih], qtyBeli);

                keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
                keranjangQty[jumlahItemKeranjang]         = qtyBeli;
                keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
                jumlahItemKeranjang++;

                Console.WriteLine(">> Item berhasil ditambahkan: " + namaBarang[indexDipilih]
                        + " (" + qtyBeli + " x Rp " + hargaBarang[indexDipilih]
                        + ") = Rp " + subtotalItem);

                Console.Write("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ");
                lanjutBelanja = BacaAngka(bufferToken);

                while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                    Console.Write("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ");
                    lanjutBelanja = BacaAngka(bufferToken);
                }
            }

            // Hitung total kotor dari akumulasi keranjang
            int totalBelanjaKotor = 0;
            for (int i = 0; i < jumlahItemKeranjang; i++) {
                totalBelanjaKotor += keranjangSubtotal[i];
            }

            // Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
            int diskonBelanja = 0;
            int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

            Console.WriteLine();
            CetakGarisPemisah('=', 75);
            Console.WriteLine("RINGKASAN PEMBAYARAN KONSUMEN");
            CetakGarisPemisah('-', 75);
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: Rp {1}", "Total Belanja Kotor", totalBelanjaKotor));
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: Rp {1}", "Diskon Belanja", diskonBelanja));
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-28}: Rp {1}", "Total Tagihan Akhir", totalTagihanAkhir));
            CetakGarisPemisah('-', 75);

            // Pembayaran tunai & validasi uang kurang via 'while' loop
            Console.Write("Masukkan Uang Pembayaran Tunai : Rp ");
            int uangBayar = BacaAngka(bufferToken);

            while (uangBayar < totalTagihanAkhir) {
                int selisihKurang = totalTagihanAkhir - uangBayar;
                Console.WriteLine("[Peringatan]: Uang pembayaran kurang sebesar Rp " + selisihKurang + "!");
                Console.Write("Masukkan kembali uang tunai yang mencukupi : Rp ");
                uangBayar = BacaAngka(bufferToken);
            }

            // Delegasikan perhitungan kembalian ke fungsi HitungKembalian()
            int uangKembalian = HitungKembalian(totalTagihanAkhir, uangBayar);
            Console.WriteLine("Uang Kembalian Konsumen          : Rp " + uangKembalian);
            Console.WriteLine();

            // Cetak nota struk belanja sesi ini
            CetakGarisPemisah('=', 75);
            Console.WriteLine("                      WARUNG MAKMUR JAYA");
            Console.WriteLine("                 NOTA RESMI PENJUALAN RITEL");
            Console.WriteLine("Waktu Transaksi : " + waktuTransaksi);
            Console.WriteLine("Kasir Bertugas  : " + namaMahasiswa + " (" + npmMahasiswa + ")");
            CetakGarisPemisah('-', 75);
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                    "{0,-4}{1,-26}{2,-8}{3,14}{4,18}",
                    "No", "Nama Barang", "Qty", "Harga", "Subtotal"));
            CetakGarisPemisah('-', 75);

            for (int i = 0; i < jumlahItemKeranjang; i++) {
                int idx = keranjangIndexBarang[i];
                Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                        "{0,-4}{1,-26}{2,-8}{3,6}{4,8}{5,7}{6,11}",
                        (i + 1), namaBarang[idx], keranjangQty[i], "Rp ", hargaBarang[idx], "Rp ", keranjangSubtotal[i]));
            }
            CetakGarisPemisah('-', 75);
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-38}: Rp {1}", "Total Tagihan Akhir", totalTagihanAkhir));
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-38}: Rp {1}", "Uang Pembayaran Tunai", uangBayar));
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-38}: Rp {1}", "Uang Kembalian", uangKembalian));
            CetakGarisPemisah('=', 75);
            Console.WriteLine();

            // Akumulasi statistik shift kasir
            totalPelangganShift++;
            totalOmsetShift += totalTagihanAkhir;

            Console.Write("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ");
            lanjutSesi = BacaAngka(bufferToken);

            while (lanjutSesi != 1 && lanjutSesi != 0) {
                Console.Write("[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ");
                lanjutSesi = BacaAngka(bufferToken);
            }
            Console.WriteLine();

        } while (lanjutSesi == 1);

        // --------------------------------------------------------------------
        // 4. PENUTUPAN SHIFT & FOOTER PROGRAM
        // --------------------------------------------------------------------
        CetakLaporanRekapitulasi(namaPengembang, DapatkanWaktuSistem(), totalPelangganShift, totalOmsetShift);
        TampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
 *    [Mulai]
 *      -> TampilkanHeaderProgram(...)
 *      -> do {
 *           reset keranjang sesi lokal -> DapatkanWaktuSistem() -> TampilkanEtalase(...)
 *           -> while (lanjutBelanja == 1) { input + menu guarding -> HitungSubtotal(...) }
 *           -> hitung total kotor & validasi bayar tunai -> HitungKembalian(...)
 *           -> cetak nota belanja -> akumulasi totalPelangganShift & totalOmsetShift
 *         } while (lanjutSesi == 1)
 *      -> CetakLaporanRekapitulasi(...)
 *      -> TampilkanFooterProgram(...)
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & KOMPATIBILITAS C# 5 (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    a. DateTime.Now & CultureInfo.InvariantCulture:
 *       - Berbeda dengan C++ (<ctime> struct tm) yang mewajibkan +1 pada bulan dan
 *         +1900 pada tahun, .NET DateTime langsung menyimpan tanggal riil kalender.
 *       - Penambahan CultureInfo.InvariantCulture saat memanggil .ToString("dd-MM-yyyy HH:mm:ss")
 *         mencegah Windows dengan setelan regional tertentu mengganti tanda ':' menjadi '.'.
 *    b. string.Format(...) vs Interpolasi $"..." (Kompatibilitas csc.exe v4.8 / C# 5):
 *       - Compiler klasik .NET Framework 4.8 (csc.exe) mendukung hingga standar C# 5.
 *       - Fitur C# 6+ seperti interpolasi string ($"..."), expression body (=>), maupun
 *         inline 'out int nilai' (C# 7) sengaja TIDAK digunakan agar kompilasi bersih
 *         di lingkungan csc.exe v4.8 maupun .NET modern.
 *       - Composite format {0,-26} meratakan teks ke kiri 26 karakter (stateless, tidak
 *         mengotori Console seperti std::setfill di C++).
 *    c. Queue<string> & Environment.Exit(1):
 *       - Console.ReadLine() membaca satu baris penuh; memecahnya ke Queue<string> membuat
 *         perilaku input sefleksibel std::cin >> di C++ (tahan spasi maupun newline).
 *       - Jika EOF/non-angka terjadi, Environment.Exit(1) menutup proses dengan exit code 1.
 *
 * 3. PROSEDUR (VOID) VS FUNGSI BERPENILAI KEMBALI & KOMPARASI C++ (ATURAN 13):
 *    - Prosedur (static void) bertugas mencetak ke Console dan tidak mengembalikan nilai.
 *    - Fungsi berpenilai kembali (static int / static string) mengembalikan nilai data
 *      lewat 'return' sehingga bisa disarangkan, misal DapatkanWaktuSistem() langsung di
 *      dalam argumen CetakLaporanRekapitulasi(...).
 *    - Pembungkus 'class Program_Kasir_2a20' adalah tuntutan sintaks C#, bukan PBO
 *      (semua subprogram memakai 'static' sebagaimana fungsi prosedural bebas di C++).
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menulis format "dd-mm-yyyy" (huruf m kecil) pada DateTime.ToString(), yang membuat
 *      C# mencetak MENIT di posisi BULAN! Bulan wajib huruf besar "MM".
 *    - Memakai fitur C# 6+ ($"..." atau =>) ketika mengompilasi memakai csc.exe v4.8,
 *      yang langsung menghasilkan galat sintaks kompilasi.
 *    - Lupa menambahkan kata kunci 'static' pada fungsi baru sehingga tidak dapat dipanggil
 *      dari dalam 'static void Main()'.
 * ============================================================================
 */
