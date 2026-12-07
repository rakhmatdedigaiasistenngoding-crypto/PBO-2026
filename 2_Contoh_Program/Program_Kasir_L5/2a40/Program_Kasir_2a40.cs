/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a40 (Manajemen Stok Dinamis di RAM, isStokCukup, & Clean Main) - Edisi C#
 * Bahasa       : C# 5 (.NET Framework 4.8 csc.exe - Prosedural Modular dalam Wrapper Class)
 * Target UI    : WPF / .NET MAUI / Blazor (Aplikasi Enterprise & Desktop Windows)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
 * Versi 2a40 melengkapi arsitektur Clean Main dari Versi 2a30 dengan kontrol
 * stok dinamis di memori kerja (RAM) sebelum masuk ke File I/O (Seri 2b) dan OOP (Seri 3a):
 * 1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
 *    Menambahkan array paralel `stokBarang[]` di RAM yang nilainya berkurang secara
 *    real-time setelah setiap transaksi dinyatakan lunas.
 * 2. Defensive Stock Guarding via Predikat `isStokCukup(...)`:
 *    Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
 *    sebelum barang masuk ke buffer keranjang belanja.
 * 3. Two-Phase Commit via `kurangiStokMaster(...)`:
 *    Validasi stok berjalan saat pilih item (check phase), sedangkan mutasi array
 *    stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
 * 4. Audit Sisa Stok Akhir Shift:
 *    Prosedur `cetakLaporanRekapitulasi(...)` menampilkan sisa stok seluruh produk
 *    master sekaligus menandai item dengan stok kritis (<= 10 unit).
 * 5. Clean Main Architecture (<= 35 Baris):
 *    Method `Main()` tetap ringkas sebagai konduktor orkestrasi tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3 & 12):
 * - Microsoft .NET C# Guidelines menganjurkan `PascalCase` untuk nama Class, method
 *   (`Main`), dan konstanta, serta `camelCase` untuk parameter dan variabel lokal.
 * - Catatan Kompromi Lintas Bahasa (Aturan 12 & 16): Nama fungsi prosedural inti
 *   seperti `isStokCukup`, `kurangiStokMaster`, dan lima konstanta identitas
 *   (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *   mempertahankan `camelCase` agar konsisten 1-to-1 dengan baseline C++ dan mudah
 *   diisi oleh mahasiswa.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Seperti Java, C# mewajibkan method berada di dalam `class Program_Kasir_2a40`,
 *   NAMUN versi 2a40 ini BELUM memakai konsep PBO/OOP (belum ada objek/instansiasi
 *   model data). Seluruh fungsi memakai `static` sebagai subprogram prosedural murni.
 * - `Console.Write(...)` dan `Console.WriteLine(...)` di C# adalah padanan dari
 *   `cout <<` di C++, sedangkan `string.Format("{0,-4}", ...)` menggantikan `<iomanip>`.
 * - Kata kunci `out` pada `bacaAngkaAman(out int hasil, out bool isEof)` adalah
 *   padanan resmi C# untuk parameter referensi `int&` dan `bool&` di C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program acuan dosen ini sengaja hanya memuat:
 * - 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
 * - Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
 *   tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
 * ============================================================================
 */

using System;
using System.Collections.Generic; // First-Intro: menyediakan Queue<string> untuk menampung token input baris
using System.Text;                // First-Intro: menyediakan UTF8Encoding(false) agar output bebas 3-byte BOM

class Program_Kasir_2a40
{
    // ========================================================================
    // IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
    // ========================================================================
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 2a40";

    // Konstanta batas ambang stok kritis untuk audit akhir shift (Safety Stock)
    const int BATAS_STOK_KRITIS = 10;

    // Buffer antrean token stdin agar perilaku pembacaan identik dengan `cin >>` di C++
    static Queue<string> bufferInput = new Queue<string>();

    // ========================================================================
    // BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
    // ========================================================================

    /**
     * Prosedur cetakGarisPemisah
     * Mencetak karakter pembatas berulang sepanjang n kolom.
     */
    static void cetakGarisPemisah(char karakter, int panjang)
    {
        for (int i = 0; i < panjang; i++)
        {
            Console.Write(karakter);
        }
        Console.WriteLine();
    }

    /**
     * Prosedur tampilkanHeaderProgram
     * Menampilkan spanduk toko dan identitas lengkap (Aturan 12) di awal sesi.
     */
    static void tampilkanHeaderProgram()
    {
        cetakGarisPemisah('=', 80);
        Console.WriteLine("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA");
        Console.WriteLine("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('=', 80);
        Console.WriteLine("MODUL PEMBELAJARAN : " + versiProgram + " (Manajemen Stok Dinamis di RAM & Clean Main)");
        Console.WriteLine("PENGEMBANG BASELINE: " + namaPengembang);
        Console.WriteLine("IDENTITAS KASIR    : " + namaMahasiswa + " | NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa);
        Console.WriteLine("STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM");
        cetakGarisPemisah('-', 80);
    }

    /**
     * Prosedur tampilkanFooterProgram
     * Menampilkan penutup shift operasional dan watermark identitas di akhir layar.
     */
    static void tampilkanFooterProgram()
    {
        cetakGarisPemisah('=', 80);
        Console.WriteLine("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP");
        Console.WriteLine("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!");
        cetakGarisPemisah('=', 80);
        Console.WriteLine("Pengembang : " + namaPengembang + " (" + versiProgram + ")");
        Console.WriteLine("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa);
        Console.WriteLine("Status     : Shift Kasir Selesai & Database Buffer Dikosongkan");
        cetakGarisPemisah('=', 80);
    }

    /**
     * Prosedur tampilkanEtalase
     * Menampilkan katalog master 6 kolom beserta sisa stok RAM terkini.
     * C# 5 memakai composite formatting "{0,-4}" (belum mendukung `$"..."` C# 6).
     */
    static void tampilkanEtalase(string[] kode, string[] nama, string[] kategori, int[] harga, int[] stok, int jumlahMaster)
    {
        Console.WriteLine();
        cetakGarisPemisah('-', 80);
        Console.WriteLine("                      KATALOG ETALASE PRODUK TOKO AKTIF");
        cetakGarisPemisah('-', 80);
        Console.WriteLine(string.Format("{0,-4}{1,-9}{2,-29}{3,-20}{4,6}{5,12}",
            "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga (Rp)"));
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++)
        {
            Console.WriteLine(string.Format("{0,-4}{1,-9}{2,-29}{3,-20}{4,6}{5,12}",
                (i + 1), kode[i], nama[i], kategori[i], stok[i], harga[i]));
        }
        cetakGarisPemisah('-', 80);
    }

    // ========================================================================
    // BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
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
     * Prosedur kurangiStokMaster (INTI MODUL V2a40: STATE MUTATION DI RAM)
     * Di C#, array adalah reference type di managed heap CLR, sehingga mengirim
     * `int[] stokMaster` otomatis memutasi isi `stokBarang[]` milik `Main()`.
     */
    static void kurangiStokMaster(int[] stokMaster, int[] keranjangIndeks, int[] keranjangQty, int jumlahItem)
    {
        for (int i = 0; i < jumlahItem; i++)
        {
            int idx = keranjangIndeks[i];
            stokMaster[idx] -= keranjangQty[i];
        }
    }

    // ========================================================================
    // BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
    // ========================================================================

    static bool isPilihanValid(int pilihan, int jumlahMaster)
    {
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    static bool isKuantitasValid(int kuantitas)
    {
        return (kuantitas > 0);
    }

    // Predikat V2a40: mencegah pembelian melebihi stok riil di RAM (anti-overselling)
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
     * Fungsi bacaAngkaAman
     * Padanan defensif `cin >>` C++ menggunakan `Console.ReadLine()` & `int.TryParse`.
     * First-Intro: parameter `out` wajib diisi sebelum fungsi return (C# 5 mewajibkan
     * variabel penelepon dideklarasikan sebelum pemanggilan, bukan inline `out int`).
     */
    static bool bacaAngkaAman(out int hasil, out bool isEof)
    {
        isEof = false;
        while (bufferInput.Count == 0)
        {
            string baris = Console.ReadLine();
            if (baris == null)
            {
                isEof = true;
                hasil = -1;
                return false;
            }
            string[] pecahan = baris.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
            for (int i = 0; i < pecahan.Length; i++)
            {
                bufferInput.Enqueue(pecahan[i]);
            }
        }
        string token = bufferInput.Dequeue();
        if (int.TryParse(token, out hasil))
        {
            return true;
        }
        bufferInput.Clear(); // Buang sisa baris invalid (setara cin.ignore di C++)
        hasil = -1;
        return false;
    }

    // ========================================================================
    // BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
    // ========================================================================

    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuTutup,
                                         string[] kode, string[] nama, int[] stok, int jumlahMaster)
    {
        Console.WriteLine();
        cetakGarisPemisah('=', 80);
        Console.WriteLine("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR");
        Console.WriteLine("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT");
        cetakGarisPemisah('=', 80);
        Console.WriteLine(string.Format("{0,-35}: {1} WIB", "Waktu Penutupan Kasir", waktuTutup));
        Console.WriteLine(string.Format("{0,-35}: {1} (Kasir Shift Pagi)", "Operator Kasir Bertugas", namaMahasiswa));
        Console.WriteLine(string.Format("{0,-35}: {1} Orang", "Total Pelanggan Dilayani", totalPelanggan));
        Console.WriteLine(string.Format("{0,-35}: Rp {1}", "Total Omset Penjualan Bersih", totalOmset));
        cetakGarisPemisah('-', 80);
        if (totalPelanggan > 0)
        {
            int rataRata = totalOmset / totalPelanggan;
            Console.WriteLine(string.Format("{0,-35}: Rp {1}", "Rata-rata Transaksi / Pelanggan", rataRata));
        }
        else
        {
            Console.WriteLine(string.Format("{0,-35}: Rp 0", "Rata-rata Transaksi / Pelanggan"));
        }
        Console.WriteLine(string.Format("{0,-35}: BALANCE / COCOK SESUAI SISTEM", "Status Kas Laci Transaksi"));
        cetakGarisPemisah('-', 80);
        Console.WriteLine("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:");
        for (int i = 0; i < jumlahMaster; i++)
        {
            string statusKritis = (stok[i] <= BATAS_STOK_KRITIS) ? " [STATUS: STOK KRITIS!]" : "";
            Console.WriteLine(string.Format("- {0}: {1,-27}: Sisa {2} unit{3}",
                kode[i], nama[i], stok[i], statusKritis));
        }
        cetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
    // ========================================================================

    static int layaniTransaksiPelanggan(int noPelanggan, string[] kode, string[] nama,
                                        string[] kategori, int[] harga, int[] stok, int jumlahMaster)
    {
        Console.WriteLine();
        cetakGarisPemisah('=', 80);
        Console.WriteLine("                   PELAYANAN TRANSAKSI KONSUMEN #" + noPelanggan);
        cetakGarisPemisah('=', 80);

        const int KAPASITAS_KERANJANG = 10;
        int[] keranjangIndeks   = new int[KAPASITAS_KERANJANG];
        int[] keranjangQty      = new int[KAPASITAS_KERANJANG];
        int[] keranjangSubtotal = new int[KAPASITAS_KERANJANG];
        int jumlahItemKeranjang = 0;
        int tambahBarangLagi = 1;
        int pilihanNomor = 0;
        int kuantitasBeli = 0;
        bool isEof = false;

        do
        {
            tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

            int idx = -1;
            int stokTersedia = 0;

            while (true)
            {
                do
                {
                    Console.Write("Pilih Nomor Barang (1 - " + jumlahMaster + "): ");
                    if (!bacaAngkaAman(out pilihanNomor, out isEof) && isEof)
                    {
                        return 0;
                    }
                    if (!isPilihanValid(pilihanNomor, jumlahMaster))
                    {
                        Console.WriteLine("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.");
                    }
                } while (!isPilihanValid(pilihanNomor, jumlahMaster));

                idx = pilihanNomor - 1;
                int qtyDiKeranjang = 0;
                for (int i = 0; i < jumlahItemKeranjang; i++)
                {
                    if (keranjangIndeks[i] == idx)
                    {
                        qtyDiKeranjang += keranjangQty[i];
                    }
                }
                stokTersedia = stok[idx] - qtyDiKeranjang;
                if (stokTersedia <= 0)
                {
                    Console.WriteLine("[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.");
                    continue;
                }
                break;
            }

            while (true)
            {
                Console.Write("Masukkan Kuantitas Pembelian (unit > 0): ");
                if (!bacaAngkaAman(out kuantitasBeli, out isEof) && isEof)
                {
                    return 0;
                }
                if (!isKuantitasValid(kuantitasBeli))
                {
                    Console.WriteLine("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.");
                    continue;
                }
                if (!isStokCukup(stokTersedia, kuantitasBeli))
                {
                    Console.WriteLine("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " + stokTersedia + " unit. Silakan ulangi.");
                    continue;
                }
                break;
            }

            // Check Phase selesai: simpan ke keranjang lokal (stok master belum dikurangi sebelum bayar)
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
                    Console.Write("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ");
                    if (!bacaAngkaAman(out tambahBarangLagi, out isEof) && isEof)
                    {
                        tambahBarangLagi = 0;
                        break;
                    }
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
            Console.Write("Masukkan Nominal Uang Bayar Tunai (Rp): ");
            if (!bacaAngkaAman(out uangBayar, out isEof))
            {
                if (isEof)
                {
                    return 0;
                }
                uangBayar = 0;
            }
            if (isUangKurang(totalTagihanBersih, uangBayar))
            {
                int selisihKurang = totalTagihanBersih - uangBayar;
                Console.WriteLine("[PERINGATAN] Uang pembayaran kurang sebesar Rp " + selisihKurang + "! Transaksi belum dapat diselesaikan.");
            }
        } while (isUangKurang(totalTagihanBersih, uangBayar));

        // Commit Phase: pembayaran sah & lunas -> mutasi array stok master di RAM!
        kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
        string waktuTransaksi = dapatkanWaktuSistem();

        Console.WriteLine();
        cetakGarisPemisah('=', 80);
        Console.WriteLine("                    STRUK BELANJA WARUNG MAKMUR JAYA");
        Console.WriteLine("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('-', 80);
        Console.WriteLine(string.Format("{0,-20}: TRX-{1}{2}-{3:D3}", "No. Transaksi",
            waktuTransaksi.Substring(0, 2), waktuTransaksi.Substring(3, 2), noPelanggan));
        Console.WriteLine(string.Format("{0,-20}: {1} WIB", "Waktu Transaksi", waktuTransaksi));
        Console.WriteLine(string.Format("{0,-20}: {1} (Shift Pagi)", "Kasir Melayani", namaMahasiswa));
        cetakGarisPemisah('-', 80);
        Console.WriteLine(string.Format("{0,-4}{1,-38}{2,-8}{3,-14}{4,14}",
            "No", "Nama Barang", "Qty", "Harga (Rp)", "Subtotal (Rp)"));
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahItemKeranjang; i++)
        {
            int idx = keranjangIndeks[i];
            Console.WriteLine(string.Format("{0,-4}{1,-38}{2,-8}{3,-14}{4,14}",
                (i + 1), nama[idx], keranjangQty[i], harga[idx], keranjangSubtotal[i]));
        }

        cetakGarisPemisah('-', 80);
        Console.WriteLine(string.Format("{0,-64}{1,14}", "TOTAL TAGIHAN BERSIH", totalTagihanBersih));
        Console.WriteLine(string.Format("{0,-64}{1,14}", "UANG BAYAR TUNAI", uangBayar));
        Console.WriteLine(string.Format("{0,-64}{1,14}", "UANG KEMBALIAN", uangKembalian));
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
        Console.OutputEncoding = new UTF8Encoding(false);
        const int JUMLAH_MASTER = 4;
        string[] kodeBarang     = { "BRG04", "BRG19", "BRG10", "BRG13" };
        string[] namaBarang     = { "Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g" };
        string[] kategoriBarang = { "Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji" };
        int[] hargaBarang       = { 28500, 13000, 27000, 3500 };
        int[] stokBarang        = { 15, 30, 12, 85 }; // Array stok dinamis di RAM
        int totalPelangganDilayani = 0, totalOmsetHarian = 0, lanjutSesiKasir = 1;
        bool isEof = false;

        tampilkanHeaderProgram();
        do
        {
            totalPelangganDilayani++;
            totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, JUMLAH_MASTER);
            do
            {
                Console.Write("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
                if (!bacaAngkaAman(out lanjutSesiKasir, out isEof) && isEof)
                {
                    lanjutSesiKasir = 0;
                    break;
                }
                if (!isKonfirmasiValid(lanjutSesiKasir))
                {
                    Console.WriteLine("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).");
                }
            } while (!isKonfirmasiValid(lanjutSesiKasir));
        } while (lanjutSesiKasir == 1);

        cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, JUMLAH_MASTER);
        tampilkanFooterProgram();
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
 *    [Titik Masuk: static void Main()]
 *          │
 *          ├──> Set Console.OutputEncoding = new UTF8Encoding(false) (bebas BOM)
 *          ├──> Inisialisasi 4 Produk Master & stokBarang[] di Managed Heap (RAM)
 *          ├──> tampilkanHeaderProgram() (Cetak identitas Aturan 12)
 *          │
 *          └──> [PERULANGAN MULTI-SESI KASIR (do-while)]:
 *                    │
 *                    ├──> totalPelangganDilayani++
 *                    ├──> layaniTransaksiPelanggan(..., stokBarang, JUMLAH_MASTER)
 *                    │         ├──> tampilkanEtalase() -> Tampilkan sisa stok real-time
 *                    │         ├──> Validasi nomor + kuantitas > 0 + isStokCukup()
 *                    │         ├──> Simpan ke buffer keranjang lokal (Check Phase)
 *                    │         ├──> Validasi bayar tunai via isUangKurang()
 *                    │         ├──> kurangiStokMaster() -> Mutasi stok di RAM (Commit Phase)
 *                    │         ├──> Cetak struk via string.Format()
 *                    │         └──> RETURN totalTagihanBersih ke Main()
 *                    │
 *                    ├──> totalOmsetHarian += tagihanSesi
 *                    └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
 *          │
 *          ├──> cetakLaporanRekapitulasi(..., stokBarang, ...) -> Audit stok akhir shift
 *          ├──> tampilkanFooterProgram()
 *          └──> [Selesai: Main() berakhir normal]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE):
 *    - Kompatibilitas Ketat C# 5 (`csc.exe` v4.8):
 *      Compiler .NET Framework 4.8 default memakai spesifikasi C# 5 sehingga fitur
 *      modern C# 6+ (interpolasi string `$"..."`, expression-bodied member `=>`,
 *      dan inline `out int`) belum didukung. Penggunaan `string.Format(...)` dan
 *      deklarasi variabel `out` terpisah menjamin kode terkompilasi mulus di `csc.exe`.
 *    - Mengapa `new System.Text.UTF8Encoding(false)`?
 *      Pada .NET Framework, `Encoding.UTF8` secara default menyertakan 3-byte BOM
 *      (Byte Order Mark: EF BB BF) saat menulis stream/berkas. Parameter `false`
 *      menghasilkan UTF-8 murni tanpa BOM agar output identik byte-for-byte dengan C++.
 *    - Parameter `out` vs Pointer/Reference C++:
 *      `out int hasil` memungkinkan `bacaAngkaAman` mengisi dua nilai sekaligus
 *      (`hasil` dan `isEof`) sembari tetap mengembalikan `bool` status sukses —
 *      berfungsi persis seperti `int& hasil, bool& isEof` di C++.
 *    - Penanganan Error Fatal di C#:
 *      Pada versi lanjut (misal Seri 2b File I/O), jika terjadi kegagalan fatal yang
 *      mengharuskan program berhenti dengan exit code 1, C# menggunakan
 *      `Environment.Exit(1)` sebagai padanan `return 1` / `exit(1)` di C++.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai `$"Halo {nama}"` atau `int.TryParse(s, out int x)` di `csc.exe` 4.8:
 *      Akan langsung memicu error kompilasi CS1056 / CS1525 karena compiler C# 5
 *      tidak mengenali sintaks C# 6/7 tersebut.
 *    - Tertukar `Substring(startIndex, length)` C# dengan `substring(start, end)` Java:
 *      Di C# (sama seperti `substr` C++), argumen kedua adalah PANJANG karakter
 *      (`waktuTransaksi.Substring(3, 2)`), bukan indeks akhir (`(3, 5)` di Java).
 *    - Lupa menangani `baris == null` pada `Console.ReadLine()`:
 *      Saat input berasal dari pipa/EOF, `Console.ReadLine()` mengembalikan `null`;
 *      memanggil `.Split()` tanpa cek `null` akan melempar `NullReferenceException`.
 */
