/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi C#
 * Bahasa       : C# (C# 5 / .NET Framework 4.8 csc.exe - Paradigma Prosedural Modular)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Enterprise Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
 * Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
 * & Persistensi Data) dengan memisahkan data produk dari logika program:
 * 1. Pemisahan Logika & Data (Separation of Concerns):
 *    Data master barang tidak lagi di-hardcode di dalam prosedur Main(). Seluruh
 *    daftar produk dibaca dari berkas eksternal 'katalog_master.csv'.
 * 2. Ingesti & Deserialisasi Berkas CSV via muatKatalogDariCSV():
 *    Program membuka berkas teks CSV dengan StreamReader, melewati baris header,
 *    memecah token koma (','), membersihkan spasi/CRLF via Trim(), serta
 *    mengonversi teks harga & stok menjadi int di memori RAM.
 * 3. Defensive File Guarding & Graceful Termination:
 *    Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
 *    pesan [GALAT FATAL] secara ramah dan berhenti tertib via Environment.Exit(1).
 * 4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
 *    Alur transaksi kasir, validasi stok real-time, mutasi stok di RAM, dan
 *    rekapitulasi shift tetap berjalan utuh dengan Main() <= 35 baris.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Microsoft .NET Framework Design Guidelines menganjurkan:
 *   * PascalCase       -> nama class & method (Program_Kasir_2b10, Main)
 *   * camelCase        -> nama variabel lokal & parameter (jumlahMaster)
 *   * UPPER_SNAKE_CASE -> konstanta konfigurasi di beberapa gaya lint atau PascalCase
 * - Catatan Kompromi Penamaan Lintas Bahasa (Aturan 12 & Parity 9 Bahasa):
 *   Pada program acuan ini, nama prosedur/fungsi seperti `muatKatalogDariCSV`
 *   dan variabel identitas template (`namaPengembang`, `namaMahasiswa`,
 *   `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) dipertahankan memakai
 *   `camelCase` agar identik dengan acuan C++ dan mudah dikenali mahasiswa
 *   lintas 9 bahasa pemrograman (kompatibel penuh dengan compiler C# 5 v4.8).
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (BASELINE LEARNING - ATURAN 13):
 * - Pembungkus Class: Berbeda dengan C++ yang mengizinkan fungsi bebas di luar
 *   class, sintaks C# mewajibkan method berada di dalam `class Program_Kasir_2b10`.
 *   Di versi 2b10 ini kita BELUM membuat objek PBO, sehingga semua subprogram
 *   dideklarasikan `static` agar bekerja seperti prosedur/fungsi prosedural C++.
 * - Output & Input: `Console.WriteLine(...)` dan `string.Format(...)` di C#
 *   adalah padanan dari `cout <<` dan `setw()` di C++, sedangkan
 *   `Console.ReadLine()` + `int.TryParse(...)` menggantikan `cin >>`.
 * - Kompatibilitas C# 5: Sengaja memakai `string.Format(...)` dan deklarasi
 *   `int nilai;` sebelum `out` (tanpa fitur C# 6+ seperti `$"..."` atau `=>`).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
 * dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
 * memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
 * atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
 * diskon paritas NPM, format Rupiah, dan audit stok kritis.
 * ============================================================================
 */

using System;       // Pustaka dasar .NET (Console I/O, Environment.Exit, Convert/int.TryParse)
using System.IO;    // [BARU V2b10] Pustaka File I/O .NET untuk membaca berkas eksternal (File, StreamReader)
using System.Text;  // [BARU V2b10] Pengaturan encoding teks UTF-8 bebas BOM via UTF8Encoding(false)

class Program_Kasir_2b10
{
    // ========================================================================
    // IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
    // ========================================================================
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 2b10";

    // ========================================================================
    // BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
    // ========================================================================

    /**
     * Prosedur cetakGarisPemisah
     * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
     */
    static void cetakGarisPemisah(char karakter, int panjang)
    {
        Console.WriteLine(new string(karakter, panjang));
    }

    /**
     * Prosedur tampilkanHeaderProgram
     * Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta identitas
     * pengembang dan template biodata mahasiswa di awal eksekusi terminal.
     */
    static void tampilkanHeaderProgram()
    {
        cetakGarisPemisah('=', 80);
        Console.WriteLine("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA");
        Console.WriteLine("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('=', 80);
        Console.WriteLine("MODUL PEMBELAJARAN : " + versiProgram + " (Ingesti Master Katalog CSV & Clean Main)");
        Console.WriteLine("PENGEMBANG SISTEM  : " + namaPengembang);
        Console.WriteLine("OPERATOR MAHASISWA : " + namaMahasiswa + " | NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa);
        cetakGarisPemisah('-', 80);
    }

    /**
     * Prosedur tampilkanFooterProgram
     * Mencetak informasi penutup resmi dan watermark identitas di akhir program.
     */
    static void tampilkanFooterProgram()
    {
        cetakGarisPemisah('=', 80);
        Console.WriteLine("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP");
        Console.WriteLine("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!");
        cetakGarisPemisah('=', 80);
        Console.WriteLine("Versi Modul : " + versiProgram + " | Pengembang: " + namaPengembang);
        Console.WriteLine("Mahasiswa   : " + namaMahasiswa + " (NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa + ")");
        Console.WriteLine("Status      : Shift Kasir Selesai & Database Buffer Dikosongkan");
        cetakGarisPemisah('=', 80);
    }

    /**
     * Prosedur tampilkanEtalase
     * Menampilkan daftar produk aktif hasil pembacaan berkas CSV dalam tabel 6 kolom.
     * Catatan: Kolom satuan/ukuran sengaja dihilangkan (The Missing Code Method).
     */
    static void tampilkanEtalase(string[] kode, string[] nama, string[] kategori, int[] harga, int[] stok, int jumlahMaster)
    {
        Console.WriteLine();
        cetakGarisPemisah('-', 80);
        Console.WriteLine("            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)");
        cetakGarisPemisah('-', 80);
        // Composite formatting {index,lebar} di C# menggantikan left/right + setw() milik C++
        Console.WriteLine(string.Format("{0,-4}{1,-9}{2,-34}{3,-16}{4,6}{5,11}",
            "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga (Rp)"));
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++)
        {
            Console.WriteLine(string.Format("{0,-4}{1,-9}{2,-34}{3,-16}{4,6}{5,11}",
                (i + 1), kode[i], nama[i], kategori[i], stok[i], harga[i]));
        }
        cetakGarisPemisah('-', 80);
    }

    // ========================================================================
    // BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
    // ========================================================================

    /**
     * Fungsi trimTeks
     * Menghapus spasi, tabulasi, dan karakter carriage return ('\r' dari format
     * Windows CRLF) di awal maupun akhir string hasil pembacaan berkas teks.
     */
    static string trimTeks(string teks)
    {
        return (teks == null) ? "" : teks.Trim();
    }

    /**
     * Fungsi muatKatalogDariCSV
     * Membuka berkas master katalog CSV, melewati baris header, memecah 5 kolom
     * per baris, mengonversi harga & stok ke integer, dan mengisi array paralel.
     * Mengembalikan:
     * - >= 1 : jumlah produk yang berhasil dimuat ke RAM.
     * - 0    : berkas ada tetapi kosong atau tidak memiliki baris data valid.
     * - -1   : berkas gagal dibuka / tidak ditemukan (Defensive File Guarding).
     */
    static int muatKatalogDariCSV(string namaBerkas, string[] kode, string[] nama, string[] kategori, int[] harga, int[] stok, int kapasitasMaksimal)
    {
        if (!File.Exists(namaBerkas))
        {
            return -1; // Gagal menemukan berkas: beri sinyal ke Main() untuk graceful exit
        }

        try
        {
            // using (...) otomatis menutup StreamReader setelah blok selesai (padanan berkas.close() di C++)
            // UTF8Encoding(false) dipakai agar pembacaan/penulisan teks UTF-8 bebas 3-byte BOM
            using (StreamReader berkas = new StreamReader(namaBerkas, new UTF8Encoding(false)))
            {
                // Baca dan abaikan baris pertama (Header Row: kode,nama,kategori,harga,stok)
                string barisHeader = berkas.ReadLine();
                if (barisHeader == null)
                {
                    return 0; // Berkas benar-benar kosong (0 byte)
                }

                int jumlahTerbaca = 0;
                string baris;
                // Baca baris data produk satu per satu hingga EOF atau kapasitas array penuh
                while ((baris = berkas.ReadLine()) != null && jumlahTerbaca < kapasitasMaksimal)
                {
                    string barisBersih = trimTeks(baris);
                    if (barisBersih.Length == 0)
                    {
                        continue; // Lewati baris kosong di tengah/akhir berkas
                    }

                    // Split(',') memecah baris CSV (padanan stringstream + getline(',') di C++)
                    string[] token = barisBersih.Split(',');
                    if (token.Length >= 5)
                    {
                        // Deserialisasi C# 5: deklarasikan variabel sebelum `out` (padanan stoi() di C++)
                        int nilaiHarga;
                        int nilaiStok;
                        if (int.TryParse(trimTeks(token[3]), out nilaiHarga) &&
                            int.TryParse(trimTeks(token[4]), out nilaiStok))
                        {
                            kode[jumlahTerbaca]     = trimTeks(token[0]);
                            nama[jumlahTerbaca]     = trimTeks(token[1]);
                            kategori[jumlahTerbaca] = trimTeks(token[2]);
                            harga[jumlahTerbaca]    = nilaiHarga;
                            stok[jumlahTerbaca]     = nilaiStok;
                            jumlahTerbaca++;
                        }
                    }
                }
                return jumlahTerbaca;
            }
        }
        catch (IOException)
        {
            return -1;
        }
    }

    // ========================================================================
    // BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
    // ========================================================================

    static int hitungSubtotal(int harga, int kuantitas)
    {
        return harga * kuantitas;
    }

    static int hitungKembalian(int totalTagihan, int uangBayar)
    {
        return uangBayar - totalTagihan;
    }

    static string dapatkanWaktuSistem()
    {
        return "16-11-2026 10:30:00";
    }

    /**
     * Fungsi buatNomorTransaksi
     * Membentuk ID struk berformat TRX-DDMM-XXX (contoh: TRX-1611-001).
     */
    static string buatNomorTransaksi(string waktuTransaksi, int noPelanggan)
    {
        return string.Format("TRX-{0}{1}-{2:D3}",
            waktuTransaksi.Substring(0, 2),
            waktuTransaksi.Substring(3, 2),
            noPelanggan);
    }

    static bool isPilihanValid(int pilihan, int jumlahMaster)
    {
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    static bool isKuantitasValid(int kuantitas)
    {
        return (kuantitas > 0);
    }

    static bool isStokCukup(int stokTersedia, int kuantitasBeli)
    {
        return (kuantitasBeli <= stokTersedia);
    }

    static bool isUangKurang(int totalTagihan, int uangBayar)
    {
        return (uangBayar < totalTagihan);
    }

    static bool isKonfirmasiValid(int pilihan)
    {
        return (pilihan == 0 || pilihan == 1);
    }

    /**
     * Fungsi bacaBilanganAman
     * Helper input numerik defensif agar huruf/simbol tidak merusak aliran Console.
     */
    static int bacaBilanganAman(string labelPrompt, int nilaiFallback)
    {
        Console.Write(labelPrompt);
        string masukan = Console.ReadLine();
        if (masukan == null)
        {
            return nilaiFallback;
        }
        int nilai;
        if (int.TryParse(masukan.Trim(), out nilai))
        {
            return nilai;
        }
        return nilaiFallback;
    }

    static int mintaKonfirmasiLanjutSesi()
    {
        int lanjut = -1;
        do
        {
            Console.WriteLine();
            lanjut = bacaBilanganAman("Layani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", -1);
            if (!isKonfirmasiValid(lanjut))
            {
                Console.WriteLine("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).");
            }
        } while (!isKonfirmasiValid(lanjut));
        return lanjut;
    }

    // ========================================================================
    // BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
    // ========================================================================

    static void kurangiStokMaster(int[] stokMaster, int[] keranjangIndeks, int[] keranjangQty, int jumlahItemKeranjang)
    {
        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            int idx = keranjangIndeks[i];
            stokMaster[idx] -= keranjangQty[i];
        }
    }

    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuTutup, string[] kode, string[] nama, int[] stok, int jumlahMaster)
    {
        Console.WriteLine();
        cetakGarisPemisah('=', 80);
        Console.WriteLine("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR");
        Console.WriteLine("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT");
        cetakGarisPemisah('=', 80);
        Console.WriteLine(string.Format("{0,-35}: {1} WIB", "Waktu Penutupan Kasir", waktuTutup));
        Console.WriteLine(string.Format("{0,-35}: {1} (NPM: {2})", "Operator Kasir Bertugas", namaMahasiswa, npmMahasiswa));
        Console.WriteLine(string.Format("{0,-35}: {1} Orang", "Total Pelanggan Dilayani", totalPelanggan));
        Console.WriteLine(string.Format("{0,-35}: Rp {1}", "Total Omset Penjualan Bersih", totalOmset));
        cetakGarisPemisah('-', 80);
        int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;
        Console.WriteLine(string.Format("{0,-35}: Rp {1}", "Rata-rata Transaksi / Pelanggan", rataRata));
        Console.WriteLine(string.Format("{0,-35}: BALANCE / COCOK SESUAI SISTEM", "Status Kas Laci Transaksi"));
        cetakGarisPemisah('-', 80);
        Console.WriteLine("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:");
        for (int i = 0; i < jumlahMaster; i++)
        {
            string statusKritis = (stok[i] <= 10) ? " [STATUS: STOK KRITIS!]" : "";
            Console.WriteLine(string.Format("- {0}: {1,-30} : Sisa {2} unit{3}", kode[i], nama[i], stok[i], statusKritis));
        }
        cetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
    // ========================================================================

    static int layaniTransaksiPelanggan(int noPelanggan, string[] kode, string[] nama, string[] kategori, int[] harga, int[] stok, int jumlahMaster)
    {
        Console.WriteLine();
        cetakGarisPemisah('=', 80);
        Console.WriteLine("                   PELAYANAN TRANSAKSI KONSUMEN #" + noPelanggan);
        cetakGarisPemisah('=', 80);

        const int KAPASITAS_KERANJANG = 10;
        int[] keranjangIndeks = new int[KAPASITAS_KERANJANG];
        int[] keranjangQty = new int[KAPASITAS_KERANJANG];
        int[] keranjangSubtotal = new int[KAPASITAS_KERANJANG];
        int jumlahItemKeranjang = 0;
        int tambahBarangLagi = 1;

        do
        {
            tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

            int pilihanNomor = 0;
            do
            {
                string promptPilih = "Pilih Nomor Barang (1 - " + jumlahMaster + "): ";
                pilihanNomor = bacaBilanganAman(promptPilih, -1);
                if (!isPilihanValid(pilihanNomor, jumlahMaster))
                {
                    Console.WriteLine("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.");
                }
            } while (!isPilihanValid(pilihanNomor, jumlahMaster));

            int idx = pilihanNomor - 1;

            int kuantitasBeli = 0;
            do
            {
                kuantitasBeli = bacaBilanganAman("Masukkan Kuantitas Pembelian (unit > 0): ", -1);
                if (!isKuantitasValid(kuantitasBeli))
                {
                    Console.WriteLine("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.");
                }
                else if (!isStokCukup(stok[idx], kuantitasBeli))
                {
                    Console.WriteLine("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " + stok[idx] + " unit. Silakan ulangi.");
                }
            } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

            int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
            keranjangIndeks[jumlahItemKeranjang]   = idx;
            keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
            keranjangSubtotal[jumlahItemKeranjang] = subtotal;
            jumlahItemKeranjang++;

            Console.WriteLine(">> " + nama[idx] + " (" + kuantitasBeli + " unit) berhasil ditambahkan ke keranjang.");

            if (jumlahItemKeranjang < KAPASITAS_KERANJANG)
            {
                do
                {
                    Console.WriteLine();
                    tambahBarangLagi = bacaBilanganAman("Tambah barang lain ke keranjang? (1: Ya / 0: Selesai): ", -1);
                    if (!isKonfirmasiValid(tambahBarangLagi))
                    {
                        Console.WriteLine("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).");
                    }
                } while (!isKonfirmasiValid(tambahBarangLagi));
            }
            else
            {
                Console.WriteLine("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).");
                tambahBarangLagi = 0;
            }
        } while (tambahBarangLagi == 1);

        int totalTagihanBersih = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            totalTagihanBersih += keranjangSubtotal[i];
        }

        Console.WriteLine();
        cetakGarisPemisah('-', 80);
        Console.WriteLine("TOTAL TAGIHAN BELANJA PELANGGAN #" + noPelanggan + " : Rp " + totalTagihanBersih);
        cetakGarisPemisah('-', 80);

        int uangBayar = 0;
        do
        {
            uangBayar = bacaBilanganAman("Masukkan Nominal Uang Bayar Tunai (Rp): ", 0);
            if (isUangKurang(totalTagihanBersih, uangBayar))
            {
                int selisihKurang = totalTagihanBersih - uangBayar;
                Console.WriteLine("[PERINGATAN] Uang pembayaran kurang sebesar Rp " + selisihKurang + "! Transaksi belum dapat diselesaikan.");
            }
        } while (isUangKurang(totalTagihanBersih, uangBayar));

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
        kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

        string waktuTransaksi = dapatkanWaktuSistem();
        string nomorTransaksi = buatNomorTransaksi(waktuTransaksi, noPelanggan);

        Console.WriteLine();
        cetakGarisPemisah('=', 80);
        Console.WriteLine("                    STRUK BELANJA WARUNG MAKMUR JAYA");
        Console.WriteLine("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('-', 80);
        Console.WriteLine(string.Format("{0,-20}: {1}", "No. Transaksi", nomorTransaksi));
        Console.WriteLine(string.Format("{0,-20}: {1} WIB", "Waktu Transaksi", waktuTransaksi));
        Console.WriteLine(string.Format("{0,-20}: {1} (NPM: {2})", "Kasir Melayani", namaMahasiswa, npmMahasiswa));
        cetakGarisPemisah('-', 80);
        Console.WriteLine(string.Format("{0,-4}{1,-35}{2,-8}{3,-14}{4,17}", "No", "Nama Barang", "Qty", "Harga (Rp)", "Subtotal (Rp)"));
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            int idx = keranjangIndeks[i];
            Console.WriteLine(string.Format("{0,-4}{1,-35}{2,-8}{3,-14}{4,17}",
                (i + 1), nama[idx], keranjangQty[i], harga[idx], keranjangSubtotal[i]));
        }

        cetakGarisPemisah('-', 80);
        Console.WriteLine(string.Format("{0,-61}{1,17}", "TOTAL TAGIHAN BERSIH", totalTagihanBersih));
        Console.WriteLine(string.Format("{0,-61}{1,17}", "UANG BAYAR TUNAI", uangBayar));
        Console.WriteLine(string.Format("{0,-61}{1,17}", "UANG KEMBALIAN", uangKembalian));
        cetakGarisPemisah('=', 80);
        Console.WriteLine("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:");
        Console.WriteLine("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).");
        Console.WriteLine("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.");
        Console.WriteLine("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.");
        cetakGarisPemisah('=', 80);

        return totalTagihanBersih;
    }

    // ========================================================================
    // BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
    // ========================================================================

    static void Main()
    {
        const int KAPASITAS_MAKSIMAL = 20;
        string[] kodeBarang = new string[KAPASITAS_MAKSIMAL];
        string[] namaBarang = new string[KAPASITAS_MAKSIMAL];
        string[] kategoriBarang = new string[KAPASITAS_MAKSIMAL];
        int[] hargaBarang = new int[KAPASITAS_MAKSIMAL];
        int[] stokBarang = new int[KAPASITAS_MAKSIMAL];
        const string NAMA_BERKAS_CSV = "katalog_master.csv";

        tampilkanHeaderProgram();
        Console.WriteLine("[INFO SISTEM] Membuka berkas master: " + NAMA_BERKAS_CSV + " ...");
        int jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_CSV, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, KAPASITAS_MAKSIMAL);
        if (jumlahMaster <= 0)
        {
            Console.WriteLine("[GALAT FATAL] Berkas '" + NAMA_BERKAS_CSV + "' tidak ditemukan atau kosong!");
            tampilkanFooterProgram();
            Environment.Exit(1);
        }
        Console.WriteLine("[INFO SISTEM] Berhasil memuat " + jumlahMaster + " produk aktif ke dalam memori kerja (RAM).");

        int totalPelangganDilayani = 0;
        int totalOmsetHarian = 0;
        int lanjutSesiKasir = 1;
        do
        {
            totalPelangganDilayani++;
            totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, jumlahMaster);
            lanjutSesiKasir = mintaKonfirmasiLanjutSesi();
        } while (lanjutSesiKasir == 1);

        cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, jumlahMaster);
        tampilkanFooterProgram();
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
 *    [Titik Masuk: Main()]
 *          |
 *          +--> Alokasi Array Paralel RAM (kode, nama, kategori, harga, stok)
 *          +--> tampilkanHeaderProgram() [Cetak identitas & watermark]
 *          +--> muatKatalogDariCSV("katalog_master.csv", ...)
 *          |         |
 *          |         +--[Berkas Hilang / Kosong (<= 0)]
 *          |         |     +--> Cetak [GALAT FATAL]
 *          |         |     +--> tampilkanFooterProgram()
 *          |         |     +--> Environment.Exit(1) (Graceful Termination)
 *          |         |
 *          |         +--[Sukses (> 0)]
 *          |               +--> Info jumlah produk termuat ke RAM
 *          |               +--> [DO-WHILE MULTI-SESI KASIR]:
 *          |                         +--> layaniTransaksiPelanggan(...)
 *          |                         |      +--> tampilkanEtalase()
 *          |                         |      +--> Validasi nomor, qty, & stok
 *          |                         |      +--> Validasi pembayaran tunai
 *          |                         |      +--> kurangiStokMaster() in-place
 *          |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
 *          |                         |      +--> RETURN totalTagihanBersih
 *          |                         +--> Akumulasi totalOmsetHarian
 *          |                         +--> mintaKonfirmasiLanjutSesi()
 *          +--> cetakLaporanRekapitulasi(...) [Audit omset & sisa stok akhir]
 *          +--> tampilkanFooterProgram()
 *          +--> [Selesai: Exit Code 0]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & CATATAN TEKNIS C# (ATURAN 21 & 13):
 *    - System.IO (File.Exists & StreamReader):
 *      Padanan langsung `std::ifstream` di C++. `StreamReader` membaca aliran
 *      teks dari berkas secara sekuensial dengan buffer internal. Blok `using (...)`
 *      memanggil `Dispose()` otomatis (setara RAII C++) agar berkas tidak terkunci.
 *    - System.Text.UTF8Encoding(false):
 *      Di ekosistem .NET Windows, `Encoding.UTF8` standar menyertakan 3-byte BOM
 *      (Byte Order Mark `0xEF 0xBB 0xBF`) saat menulis berkas. Konstruktor
 *      `new UTF8Encoding(false)` menghilangkan BOM tersebut agar format teks/CSV
 *      identik lintas OS (Linux/Windows) dan selaras dengan C++/Java/Python.
 *    - Batasan Compiler C# 5 (csc.exe v4.8):
 *      Versi compiler .NET Framework 4.8 memakai standar C# 5, sehingga sintaks
 *      C# 6+ seperti `$"..."` (string interpolation), `=>` (expression body),
 *      atau `out int x` inline belum didukung. Gunakan `string.Format(...)`
 *      dan deklarasikan variabel `out` terlebih dahulu sebelum `int.TryParse`.
 *    - Environment.Exit(1):
 *      Padanan `return 1;` pada `int main()` di C++ agar sistem operasi/skrip QA
 *      menerima kode keluar non-zero ketika berkas CSV tidak tersedia.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Melewati Baris Header CSV:
 *      Jika `berkas.ReadLine()` pertama tidak dipanggil sebelum loop `while`, baris
 *      header `"kode,nama,kategori,harga,stok"` akan gagal pada `int.TryParse()`.
 *    - Menulis Kode Sintaks C# 6+ di csc.exe v4.8:
 *      Memakai `$"Halo {nama}"` akan memicu galat kompilasi CS1056 pada csc.exe
 *      .NET Framework 4.8. Selalu gunakan `string.Format` atau operator `+`.
 *    - Mengabaikan Carriage Return ('\r') pada Berkas CSV Windows:
 *      Pemanggilan `.Trim()` di setiap token hasil `Split(',')` memastikan spasi
 *      maupun `\r` bersih sebelum dikonversi oleh `int.TryParse`.
 */
