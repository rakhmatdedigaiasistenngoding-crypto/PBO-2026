/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (C# / .NET)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.cs
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam satu class mandiri
 * ('Barang'), sementara keranjang belanja dan pelunasan masih dikerjakan oleh
 * method prosedural biasa di luar class transaksi. Pada Versi 3a20 ini,
 * arsitektur C# berevolusi menjadi PBO kolaboratif penuh (Multi-Class
 * Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dibagi menjadi 3 class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris belanja di keranjang.
 *    - Class 'Transaksi'   : Mengelola seluruh siklus nota, pembayaran, & cetak struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) via Reference Type C#:
 *    Berbeda dengan C++ yang harus memakai smart pointer (std::shared_ptr<Barang>),
 *    di C# setiap 'class' merupakan Reference Type yang dialokasikan di Managed
 *    Heap dan dikelola otomatis oleh CLR Garbage Collector (GC).
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' secara dinamis memakai
 *    List<ItemBelanja> sebagai field privat.
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja.HitungSubtotal()' meminta harga dari 'barang.GetHarga()'.
 *    - 'Transaksi.HitungTotalTagihan()' menjumlahkan 'item.HitungSubtotal()'.
 *    - 'Transaksi.ProsesPelunasan()' memerintahkan 'barang.KurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture & Kompatibilitas C# 5:
 *    Method Main() super ramping (< 35 baris) dan kode memakai sintaks standar
 *    C# 5 (string.Format & blok {}) agar lolos mulus di compiler csc.exe v4.8.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Microsoft .NET Framework Design Guidelines:
 * - Namespace, Class, & Public Method : PascalCase -> WarungMakmurJaya, Barang, GetKode, TambahItem
 *   (Alasan: ciri khas konvensi resmi .NET untuk membedakan tipe/perilaku publik dari variabel lokal)
 * - Private Fields & Local Variables  : camelCase  -> kode, noTransaksi, daftarItem, uangBayar
 *   (Alasan: membedakan state internal class atau variabel lokal dari anggota publik)
 * - Konstanta Template Lintas Bahasa  : UPPER_SNAKE_CASE / camelCase -> NAMA_PENGEMBANG, namaMahasiswa
 * ============================================================================
 */

using System;                     // Tipe dasar CLR, Console I/O (padanan std::cout/cin di C++)
using System.Collections.Generic; // Koleksi generik List<T>, IList<T>, Queue<T> (padanan std::vector)
using System.Globalization;       // CultureInfo.InvariantCulture agar format angka konsisten lintas OS
using System.IO;                  // StreamWriter & TextWriter untuk operasi berkas (padanan ofstream C++)
using System.Text;                // UTF8Encoding tanpa BOM agar berkas struk bersih lintas platform

namespace WarungMakmurJaya
{
    // ========================================================================
    // CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
    // ========================================================================
    // Komparasi C++ (Aturan 13):
    // - C# bersifat statically typed seperti C++, dan di dalamnya variabel milik
    //   class disebut 'Field / Atribut', sedangkan fungsi di dalam class disebut 'Method'.

    public class Barang
    {
        private string kode;
        private string nama;
        private string kategori;
        private int harga;
        private int stok;

        // Konstruktor: menjamin objek Barang lahir dalam kondisi valid (harga/stok >= 0)
        public Barang(string kode, string nama, string kategori, int harga, int stok)
        {
            this.kode = kode;
            this.nama = nama;
            this.kategori = kategori;
            this.harga = Math.Max(0, harga);
            this.stok = Math.Max(0, stok);
        }

        // Accessor Methods (Getters) - di C# memakai PascalCase sesuai .NET Guidelines
        public string GetKode() { return this.kode; }
        public string GetNama() { return this.nama; }
        public string GetKategori() { return this.kategori; }
        public int GetHarga() { return this.harga; }
        public int GetStok() { return this.stok; }

        // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
        public void SetStok(int stokBaru)
        {
            if (stokBaru >= 0)
            {
                this.stok = stokBaru;
            }
        }

        // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
        public bool IsStokCukup(int kuantitas)
        {
            return kuantitas > 0 && kuantitas <= this.stok;
        }

        // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
        public void KurangiStok(int kuantitas)
        {
            if (IsStokCukup(kuantitas))
            {
                this.stok -= kuantitas;
            }
        }

        // Mencetak satu baris info produk pada tabel etalase (padanan cout + setw di C++)
        public void TampilkanBaris(int noUrut)
        {
            Console.WriteLine(string.Format(
                CultureInfo.InvariantCulture,
                "| {0,2} | {1,-6} | {2,-32} | {3,-18} | Rp {4,9} | {5,4} |",
                noUrut,
                this.kode,
                this.nama,
                this.kategori,
                Program_Kasir_3a20.FormatRupiah(this.harga),
                this.stok));
        }
    }

    // ========================================================================
    // CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
    // ========================================================================
    // Komparasi C++ (Aturan 13):
    // - Di C++, atribut 'barang' memakai std::shared_ptr<Barang> agar tidak
    //   menyalin nilai objek (by-value) dan diakses dengan operator '->'.
    // - Di C#, setiap 'class' adalah Reference Type! Variabel 'barang' otomatis
    //   menyimpan alamat referensi ke objek Barang asli di Managed Heap CLR,
    //   cukup diakses memakai titik '.' tanpa pointer eksplisit.

    public class ItemBelanja
    {
        private Barang barang; // Referensi asosiasi ke 1 objek Barang fisik di Managed Heap
        private int kuantitas;

        public ItemBelanja(Barang barang, int kuantitas)
        {
            this.barang = barang;
            this.kuantitas = Math.Max(0, kuantitas);
        }

        public Barang GetBarang() { return this.barang; }
        public int GetKuantitas() { return this.kuantitas; }

        public void SetKuantitas(int kuantitasBaru)
        {
            if (kuantitasBaru > 0)
            {
                this.kuantitas = kuantitasBaru;
            }
        }

        // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang
        public int HitungSubtotal()
        {
            if (this.barang == null)
            {
                return 0;
            }
            return this.barang.GetHarga() * this.kuantitas;
        }

        // Mencetak 1 baris ringkasan item keranjang belanja
        public void TampilkanBarisItem(int noUrut)
        {
            if (this.barang == null)
            {
                return;
            }
            Console.WriteLine(string.Format(
                CultureInfo.InvariantCulture,
                "{0}. {1,-32} x {2,3} @ Rp {3,7} = Rp {4,9}",
                noUrut,
                this.barang.GetNama(),
                this.kuantitas,
                Program_Kasir_3a20.FormatRupiah(this.barang.GetHarga()),
                Program_Kasir_3a20.FormatRupiah(HitungSubtotal())));
        }
    }

    // ========================================================================
    // CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
    // ========================================================================
    // Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
    // menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

    public class Transaksi
    {
        private string noTransaksi;
        private List<ItemBelanja> daftarItem; // Agregasi dinamis (padanan std::vector<ItemBelanja>)
        private int uangBayar;

        public Transaksi(string noTransaksi)
        {
            this.noTransaksi = noTransaksi;
            this.daftarItem = new List<ItemBelanja>();
            this.uangBayar = 0;
        }

        // Helper privat memakai TextWriter agar cetak layar (Console.Out) & berkas (StreamWriter) tetap DRY
        private void TulisRingkasanPembayaran(TextWriter tw)
        {
            tw.WriteLine("Total Tagihan         : Rp " + Program_Kasir_3a20.FormatRupiah(HitungTotalTagihan()));
            tw.WriteLine("Uang Dibayar          : Rp " + Program_Kasir_3a20.FormatRupiah(this.uangBayar));
            tw.WriteLine("Uang Kembalian        : Rp " + Program_Kasir_3a20.FormatRupiah(HitungKembalian()));
        }

        public string GetNoTransaksi() { return this.noTransaksi; }

        // AsReadOnly() menjaga enkapsulasi agar daftar item tidak diubah langsung dari luar class
        public IList<ItemBelanja> GetDaftarItem()
        {
            return this.daftarItem.AsReadOnly();
        }

        public int GetUangBayar() { return this.uangBayar; }

        // Menjaga nominal uang bayar agar selalu >= 0
        public void SetUangBayar(int nominal)
        {
            this.uangBayar = (nominal >= 0) ? nominal : 0;
        }

        public bool IsKeranjangKosong()
        {
            return this.daftarItem.Count == 0;
        }

        // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
        public bool TambahItem(Barang barang, int kuantitas)
        {
            if (barang == null || kuantitas <= 0)
            {
                return false;
            }
            int totalQtyBarangIni = kuantitas;
            for (int i = 0; i < this.daftarItem.Count; i++)
            {
                ItemBelanja item = this.daftarItem[i];
                // object.ReferenceEquals memastikan kedua item menunjuk objek fisik yang sama di Heap
                if (object.ReferenceEquals(item.GetBarang(), barang))
                {
                    totalQtyBarangIni += item.GetKuantitas();
                }
            }
            if (!barang.IsStokCukup(totalQtyBarangIni))
            {
                return false;
            }
            this.daftarItem.Add(new ItemBelanja(barang, kuantitas));
            return true;
        }

        // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
        public int HitungTotalTagihan()
        {
            int total = 0;
            for (int i = 0; i < this.daftarItem.Count; i++)
            {
                total += this.daftarItem[i].HitungSubtotal();
            }
            return total;
        }

        public bool IsPembayaranCukup()
        {
            return this.daftarItem.Count > 0 && this.uangBayar >= HitungTotalTagihan();
        }

        public int HitungKembalian()
        {
            int total = HitungTotalTagihan();
            return (this.uangBayar >= total) ? (this.uangBayar - total) : 0;
        }

        // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
        public void ProsesPelunasan()
        {
            if (!IsPembayaranCukup())
            {
                return;
            }
            for (int i = 0; i < this.daftarItem.Count; i++)
            {
                ItemBelanja item = this.daftarItem[i];
                if (item.GetBarang() != null)
                {
                    item.GetBarang().KurangiStok(item.GetKuantitas());
                }
            }
        }

        public void CetakRingkasanKeranjang()
        {
            Console.WriteLine("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
            Program_Kasir_3a20.CetakGarisPemisah('-', 70);
            for (int i = 0; i < this.daftarItem.Count; i++)
            {
                this.daftarItem[i].TampilkanBarisItem(i + 1);
            }
            Program_Kasir_3a20.CetakGarisPemisah('-', 70);
            Console.WriteLine("TOTAL TAGIHAN BELANJA : Rp "
                + Program_Kasir_3a20.FormatRupiah(HitungTotalTagihan()));
        }

        public void CetakStruk()
        {
            Console.WriteLine();
            Program_Kasir_3a20.CetakGarisPemisah('=', 60);
            Console.WriteLine("          STRUK PEMBELIAN WARUNG MAKMUR JAYA");
            Program_Kasir_3a20.CetakGarisPemisah('=', 60);
            Console.WriteLine("No. Transaksi         : " + this.noTransaksi);
            Console.WriteLine("Waktu Transaksi       : 20/11/2026 14:00 WIB");
            Program_Kasir_3a20.CetakGarisPemisah('-', 60);
            for (int i = 0; i < this.daftarItem.Count; i++)
            {
                this.daftarItem[i].TampilkanBarisItem(i + 1);
            }
            Program_Kasir_3a20.CetakGarisPemisah('-', 60);
            TulisRingkasanPembayaran(Console.Out);
            Program_Kasir_3a20.CetakGarisPemisah('=', 60);
        }

        public void EksporNotaBerkas(string namaBerkas)
        {
            try
            {
                // Blok 'using' otomatis memanggil Dispose()/Close() (padanan RAII ofstream di C++)
                // UTF8Encoding(false) menulis UTF-8 bersih tanpa byte BOM di awal file
                using (StreamWriter berkas = new StreamWriter(namaBerkas, false, new UTF8Encoding(false)))
                {
                    berkas.WriteLine("========================================================================");
                    berkas.WriteLine("             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
                    berkas.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
                    berkas.WriteLine("========================================================================");
                    berkas.WriteLine("No. Transaksi         : " + this.noTransaksi);
                    berkas.WriteLine("Waktu Transaksi       : 20/11/2026 14:00 WIB");
                    berkas.WriteLine("Kasir / Engine        : PBO " + Program_Kasir_3a20.VERSI_PROGRAM
                        + " (Barang, ItemBelanja, Transaksi)");
                    berkas.WriteLine("Identitas             : " + Program_Kasir_3a20.NAMA_PENGEMBANG + " | "
                        + Program_Kasir_3a20.namaMahasiswa + " ("
                        + Program_Kasir_3a20.npmMahasiswa + " / "
                        + Program_Kasir_3a20.kelasMahasiswa + ")");
                    berkas.WriteLine("------------------------------------------------------------------------");
                    berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                        "{0,-33}| {1,3} | {2,-12} | {3,-13}",
                        "Nama Barang", "Qty", "Harga", "Subtotal"));
                    berkas.WriteLine("------------------------------------------------------------------------");
                    for (int i = 0; i < this.daftarItem.Count; i++)
                    {
                        ItemBelanja item = this.daftarItem[i];
                        Barang b = item.GetBarang();
                        if (b == null)
                        {
                            continue;
                        }
                        berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                            "{0,-33}| {1,3} | Rp {2,9} | Rp {3,10}",
                            b.GetNama(),
                            item.GetKuantitas(),
                            Program_Kasir_3a20.FormatRupiah(b.GetHarga()),
                            Program_Kasir_3a20.FormatRupiah(item.HitungSubtotal())));
                    }
                    berkas.WriteLine("------------------------------------------------------------------------");
                    TulisRingkasanPembayaran(berkas);
                    berkas.WriteLine("========================================================================");
                    berkas.WriteLine("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
                    berkas.WriteLine("                    Terima Kasih Atas Kunjungan Anda!");
                }
            }
            catch (Exception)
            {
                Console.WriteLine("[PERINGATAN] Gagal menulis nota ke berkas '" + namaBerkas + "'.");
                return;
            }

            Console.WriteLine("[INFO] Nota resmi berhasil diekspor ke '" + namaBerkas + "'");
        }
    }

    // ========================================================================
    // KELAS UTAMA: ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
    // ========================================================================
    // Komparasi C++ (Aturan 13):
    // Seperti Java, C# mewajibkan titik masuk Main() berada di dalam sebuah class.

    public class Program_Kasir_3a20
    {
        // ====================================================================
        // KONFIGURASI IDENTITAS & UTILITAS FORMAT (Bukan State Transaksi)
        // ====================================================================
        // Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
        // Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
        public const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
        public const string VERSI_PROGRAM   = "Versi 3a20";
        public const string namaMahasiswa   = "Budi Santoso";
        public const string npmMahasiswa    = "22081010099";
        public const string kelasMahasiswa  = "IF-26-PBO";

        private static readonly Queue<string> bufferToken = new Queue<string>();
        private const int INPUT_VALID   = 1;
        private const int INPUT_INVALID = 0;
        private const int INPUT_EOF     = -1;

        // Utilitas pemformat angka Rupiah dengan pemisah ribuan titik (contoh: 104000 -> "104.000")
        public static string FormatRupiah(long nominal)
        {
            if (nominal == 0)
            {
                return "0";
            }
            bool negatif = nominal < 0;
            ulong nilai = negatif
                ? (ulong)(-(nominal + 1)) + 1UL
                : (ulong)nominal;

            string teksAngka = nilai.ToString(CultureInfo.InvariantCulture);
            StringBuilder hasilTerbalik = new StringBuilder();
            int penghitungDigit = 0;

            for (int i = teksAngka.Length - 1; i >= 0; i--)
            {
                hasilTerbalik.Append(teksAngka[i]);
                penghitungDigit++;
                if (penghitungDigit % 3 == 0 && i > 0)
                {
                    hasilTerbalik.Append('.');
                }
            }
            char[] karakterTerbalik = hasilTerbalik.ToString().ToCharArray();
            Array.Reverse(karakterTerbalik);
            string hasil = new string(karakterTerbalik);
            return negatif ? ("-" + hasil) : hasil;
        }

        public static void CetakGarisPemisah(char karakter, int panjang)
        {
            Console.WriteLine(new string(karakter, panjang));
        }

        public static void TampilkanHeaderProgram()
        {
            // Console.WriteLine() adalah padanan langsung dari std::cout << ... << "\n" di C++
            CetakGarisPemisah('=', 80);
            Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)");
            Console.WriteLine("       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)");
            Console.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
            CetakGarisPemisah('=', 80);
            Console.WriteLine("Identitas Pengembang : " + NAMA_PENGEMBANG);
            CetakGarisPemisah('-', 80);
            Console.WriteLine("Identitas Mahasiswa  :");
            Console.WriteLine("Nama          : " + namaMahasiswa);
            Console.WriteLine("NPM           : " + npmMahasiswa);
            Console.WriteLine("Kelas         : " + kelasMahasiswa);
            Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
            CetakGarisPemisah('-', 80);
        }

        public static void TampilkanFooterProgram()
        {
            CetakGarisPemisah('=', 80);
            Console.WriteLine("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
            Console.WriteLine("         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.");
            Console.WriteLine("Pengembang : " + NAMA_PENGEMBANG);
            Console.WriteLine("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
            Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
            CetakGarisPemisah('=', 80);
        }

        // Inisialisasi tepat 4 barang acak master dosen ke Managed Heap via 'new'
        public static List<Barang> InisialisasiKatalog()
        {
            List<Barang> etalase = new List<Barang>();
            etalase.Add(new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30));
            etalase.Add(new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25));
            etalase.Add(new Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35));
            etalase.Add(new Barang("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45));
            return etalase;
        }

        public static void TampilkanTabelEtalase(List<Barang> etalase)
        {
            Console.WriteLine("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
            CetakGarisPemisah('-', 93);
            Console.WriteLine("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
            CetakGarisPemisah('-', 93);
            for (int i = 0; i < etalase.Count; i++)
            {
                etalase[i].TampilkanBaris(i + 1);
            }
            CetakGarisPemisah('-', 93);
        }

        public static string BuatNomorTransaksi(int urutan)
        {
            return string.Format(CultureInfo.InvariantCulture, "TRX261120-{0:D3}", urutan);
        }

        // Pembaca bilangan bulat aman: meniru perilaku cin >> + bersihkanInputRusak() di C++
        private static int BacaBilanganBulat(out int hasil)
        {
            hasil = 0;
            while (bufferToken.Count == 0)
            {
                string baris = Console.ReadLine();
                if (baris == null)
                {
                    return INPUT_EOF;
                }
                string[] bagian = baris.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                for (int i = 0; i < bagian.Length; i++)
                {
                    bufferToken.Enqueue(bagian[i]);
                }
            }
            string token = bufferToken.Dequeue();
            if (int.TryParse(token, NumberStyles.Integer, CultureInfo.InvariantCulture, out hasil))
            {
                return INPUT_VALID;
            }
            bufferToken.Clear();
            return INPUT_INVALID;
        }

        public static int LayaniTransaksiPelanggan(int noUrutTransaksi, List<Barang> etalase)
        {
            Console.WriteLine("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi + " <<<");
            Transaksi trx = new Transaksi(BuatNomorTransaksi(noUrutTransaksi));

            // Loop entri produk ke keranjang belanja milik objek Transaksi
            while (true)
            {
                TampilkanTabelEtalase(etalase);
                Console.Write("Pilih Nomor Barang (1-" + etalase.Count + ") atau 0 untuk Selesai: ");

                int pilihan;
                int statusPilihan = BacaBilanganBulat(out pilihan);
                if (statusPilihan == INPUT_EOF)
                {
                    return 0;
                }
                if (statusPilihan == INPUT_INVALID)
                {
                    Console.WriteLine("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.");
                    continue;
                }

                if (pilihan == 0)
                {
                    if (trx.IsKeranjangKosong())
                    {
                        Console.WriteLine("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
                        continue;
                    }
                    break;
                }

                if (pilihan < 1 || pilihan > etalase.Count)
                {
                    Console.WriteLine("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                        + etalase.Count + ".");
                    continue;
                }

                Barang target = etalase[pilihan - 1];
                Console.Write("Masukkan Kuantitas Beli untuk [" + target.GetNama() + "]: ");

                int qty;
                int statusQty = BacaBilanganBulat(out qty);
                if (statusQty == INPUT_EOF)
                {
                    return 0;
                }
                if (statusQty == INPUT_INVALID)
                {
                    Console.WriteLine("[GALAT] Kuantitas harus bilangan bulat positif!");
                    continue;
                }

                if (qty <= 0)
                {
                    Console.WriteLine("[GALAT] Kuantitas harus bilangan bulat positif!");
                    continue;
                }

                if (!trx.TambahItem(target, qty))
                {
                    Console.WriteLine("[GALAT] Stok tidak mencukupi! Sisa stok [" + target.GetNama()
                        + "] adalah " + target.GetStok() + ".");
                    continue;
                }

                Console.WriteLine("[OK] " + qty + " unit [" + target.GetNama()
                    + "] berhasil dimasukkan ke keranjang belanja.");
            }

            trx.CetakRingkasanKeranjang();

            // Loop guarding pembayaran tunai hingga nominal uang cukup
            while (true)
            {
                Console.Write("\nMasukkan Uang Tunai Pembayaran (Rp): ");
                int bayar;
                int statusBayar = BacaBilanganBulat(out bayar);
                if (statusBayar == INPUT_EOF)
                {
                    return 0;
                }
                if (statusBayar == INPUT_INVALID)
                {
                    Console.WriteLine("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.");
                    continue;
                }

                if (bayar < 0)
                {
                    Console.WriteLine("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.");
                    continue;
                }

                trx.SetUangBayar(bayar);
                if (trx.IsPembayaranCukup())
                {
                    break;
                }

                int kekurangan = trx.HitungTotalTagihan() - trx.GetUangBayar();
                Console.WriteLine("[PERINGATAN] Uang kurang sebesar Rp " + FormatRupiah(kekurangan)
                    + "! Silakan bayar pas atau lebih.");
            }

            // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
            trx.ProsesPelunasan();
            trx.CetakStruk();
            trx.EksporNotaBerkas("struk_" + trx.GetNoTransaksi() + ".txt");

            return trx.HitungTotalTagihan();
        }

        public static bool KonfirmasiLanjutSesi()
        {
            Console.Write("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
            int jawab;
            if (BacaBilanganBulat(out jawab) != INPUT_VALID)
            {
                return false;
            }
            return jawab == 1;
        }

        public static void TampilkanRekapitulasiShift(int totalPelanggan, int totalOmset, List<Barang> etalase)
        {
            Console.WriteLine();
            CetakGarisPemisah('=', 80);
            Console.WriteLine("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
            CetakGarisPemisah('=', 80);
            Console.WriteLine("Total Pelanggan Terlayani : " + totalPelanggan + " Orang");
            Console.WriteLine("Total Omset Penjualan     : Rp " + FormatRupiah(totalOmset));
            Console.WriteLine("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
            CetakGarisPemisah('-', 83);
            Console.WriteLine("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |");
            CetakGarisPemisah('-', 83);
            for (int i = 0; i < etalase.Count; i++)
            {
                Barang b = etalase[i];
                Console.WriteLine(string.Format(
                    CultureInfo.InvariantCulture,
                    "| {0,2} | {1,-6} | {2,-32} | {3,-18} | {4,9} |",
                    (i + 1), b.GetKode(), b.GetNama(), b.GetKategori(), b.GetStok()));
            }
            CetakGarisPemisah('-', 83);
        }

        // ====================================================================
        // FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
        // ====================================================================
        public static void Main()
        {
            TampilkanHeaderProgram();
            List<Barang> etalase = InisialisasiKatalog();

            int totalPelanggan = 0;
            int totalOmset = 0;

            do
            {
                totalPelanggan++;
                totalOmset += LayaniTransaksiPelanggan(totalPelanggan, etalase);
            } while (KonfirmasiLanjutSesi());

            TampilkanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
            TampilkanFooterProgram();
        }
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    Main() -> TampilkanHeaderProgram()
 *           -> InisialisasiKatalog() [buat 4 objek Barang di Heap ke List<Barang>]
 *           -> Loop Sesi Kasir (do-while):
 *              a. Instansiasi new Transaksi("TRX261120-00N")
 *              b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
 *                 -> trx.TambahItem(Barang, qty)
 *              c. trx.CetakRingkasanKeranjang() [delegasi ItemBelanja.HitungSubtotal()]
 *              d. Loop Pembayaran: validasi uangBayar >= HitungTotalTagihan()
 *              e. trx.ProsesPelunasan() [memotong stok objek Barang asli di Heap]
 *              f. trx.CetakStruk() & trx.EksporNotaBerkas("struk_TRX...txt")
 *           -> TampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *           -> TampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pustaka & Pembeda C# vs C++):
 *    - Reference Type ('class') vs Value Type ('struct') & std::shared_ptr:
 *      * Di C++, menyimpan 'Barang' langsung di ItemBelanja menyalin nilainya
 *        sehingga butuh std::shared_ptr<Barang> agar menunjuk objek asli di heap.
 *      * Di C#, setiap 'class' bersifat Reference Type: variabel bertipe 'Barang'
 *        otomatis menyimpan referensi ke alamat objek di Managed Heap CLR dan
 *        dikelola Garbage Collector (GC) tanpa manual delete atau pointer '->'.
 *    - object.ReferenceEquals & List<T>.AsReadOnly():
 *      * 'object.ReferenceEquals(a, b)' membandingkan alamat referensi di Heap
 *        secara eksplisit agar tidak rancu dengan operator '==' yang bisa di-overload.
 *      * 'daftarItem.AsReadOnly()' mengembalikan IList<ItemBelanja> baca-saja,
 *        menjaga enkapsulasi keranjang mirip 'const std::vector<ItemBelanja>&'.
 *    - TextWriter Polimorfik & Blok 'using' + UTF8Encoding(false):
 *      * Console.Out dan StreamWriter sama-sama mewarisi class abstrak 'TextWriter',
 *        sehingga TulisRingkasanPembayaran(TextWriter) bekerja identik ke layar
 *        maupun berkas (setara ostream& di C++).
 *      * Blok 'using (StreamWriter ...)' menjamin berkas tertutup otomatis (setara
 *        RAII std::ofstream), dan UTF8Encoding(false) menghindari byte BOM.
 *    - Batasan Compiler C# 5 (csc.exe v4.8):
 *      * Fitur C# 6+ seperti interpolasi string '$"..."', expression-bodied '=>',
 *        atau deklarasi 'out int x' sebaris sengaja dihindari agar kode 100%
 *        kompatibel dengan compiler klasik csc.exe .NET Framework 4.8.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai fitur C# modern ($"...", =>, out var) di compiler csc.exe v4.8:
 *      menyebabkan galat kompilasi karena csc .NET 4.8 hanya mendukung hingga C# 5.
 *    - Mengandalkan format '{0:N0}' tanpa CultureInfo atau FormatRupiah():
 *      pemisah ribuan bisa berubah antara koma dan titik mengikuti setting Windows!
 *    - Mendeklarasikan 'out int x' langsung di argumen int.TryParse():
 *      di C# 5 variabel 'int x;' wajib dideklarasikan sebelum memanggil TryParse.
 *    - Lupa memeriksa 'null' pada referensi objek atau gagal memvalidasi stok
 *      kumulatif saat barang yang sama dimasukkan dua kali ke keranjang belanja.
 * ============================================================================
 */
