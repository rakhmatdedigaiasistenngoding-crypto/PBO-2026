/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (C# / .NET)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.cs
 * Versi Program : Versi 3a30 (Class Kasir / Controller & Pure OOP Orchestration)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, kita sudah memodelkan 3 class domain inti ('Barang',
 * 'ItemBelanja', dan 'Transaksi'), tetapi seluruh alur pelayanan kasir
 * (inisialisasi katalog, loop keranjang, input defensif, penomoran nota,
 * format Rupiah, dan rekapitulasi shift) masih berupa method statis prosedural
 * di dalam kelas utama 'Program_Kasir_3a20'.
 *
 * Pada Versi 3a30 ini, arsitektur C# berevolusi ke PURE OOP ORCHESTRATION:
 * 1. Penambahan Class Pengendali ('Class Kasir' / Controller):
 *    Seluruh method orkestrasi statis luar pada 3a20 dihapus dari kelas utama
 *    dan dipindahkan menjadi method objek di dalam 'Class Kasir'.
 *    Class utama 'Program_Kasir_3a30' kini murni hanya berisi method 'Main()'.
 * 2. Pemisahan Visibilitas Method (+ Public API vs - Private Helper):
 *    - Field shift ('prefixTransaksi', 'etalase', 'totalPelangganTerlayani',
 *      'totalOmsetShift', 'bufferToken') dienkapsulasi ketat sebagai 'private'.
 *    - Layanan utama seperti 'JalankanShift()', 'ProsesSatuPelanggan()', dan
 *      'TampilkanRekapitulasiShift()' bersifat 'public' (+).
 *    - Detail internal mesin kasir ('InisialisasiKatalog()', 'BuatNomorTransaksi()',
 *      'BacaBilanganBulat()', 'KonfirmasiLanjutSesi()', 'FormatRupiah()')
 *      dikunci sebagai method 'private' (-) agar tidak dipanggil sembarangan.
 * 3. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG11 : Biskuit Kelapa Kaleng 450 g              (Makanan Ringan)     - Rp 25.000 | Stok: 20
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg             (Sembako)            - Rp 12.000 | Stok: 35
 *    - BRG13 : Kecap Manis Botol 600 ml                 (Bumbu Dapur)        - Rp 21.000 | Stok: 30
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml   (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
 * 4. Ultra-Clean Main() & Kompatibilitas C# 5 (csc.exe v4.8):
 *    Method Main() super ramping (<= 15 baris) cukup menginstansiasi 'Kasir'
 *    lalu memanggil 'JalankanShift()', dan sintaks memakai standar C# 5.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Microsoft .NET Framework Design Guidelines:
 * - Namespace, Class, & Public Method : PascalCase -> WarungMakmurJaya, Kasir, JalankanShift
 *   (Alasan: ciri khas konvensi resmi .NET untuk membedakan tipe/perilaku publik dari variabel lokal)
 * - Private Fields & Local Variables  : camelCase  -> prefixTransaksi, etalase, totalOmsetShift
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
    // Komparasi C++:
    // - C# bersifat statically typed seperti C++, dan setiap class menyimpan
    //   helper privatnya sendiri tanpa bergantung pada method statis luar.

    public class Barang
    {
        private string kode;
        private string nama;
        private string kategori;
        private int harga;
        private int stok;

        // Helper privat agar pemformatan ribuan '.' bebas dari method statis luar & Setting Windows
        private static string FormatRupiah(long nominal)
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

        // Mencetak satu baris info produk pada tabel etalase (lebar kolom nama = 40 karakter)
        public void TampilkanBaris(int noUrut)
        {
            Console.WriteLine(string.Format(
                CultureInfo.InvariantCulture,
                "| {0,2} | {1,-6} | {2,-40} | {3,-18} | Rp {4,9} | {5,4} |",
                noUrut,
                this.kode,
                this.nama,
                this.kategori,
                FormatRupiah(this.harga),
                this.stok));
        }
    }

    // ========================================================================
    // CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
    // ========================================================================
    // Komparasi C++:
    // - Di C++, atribut 'barang' memakai std::shared_ptr<Barang> agar menunjuk
    //   objek asli di heap dan diakses memakai operator '->'.
    // - Di C#, setiap 'class' adalah Reference Type di Managed Heap CLR dan
    //   dikelola otomatis oleh Garbage Collector (GC) dengan akses titik '.'.

    public class ItemBelanja
    {
        private Barang barang; // Referensi asosiasi ke 1 objek Barang fisik di Managed Heap
        private int kuantitas;

        private static string FormatRupiah(long nominal)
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

        // Mencetak 1 baris ringkasan item keranjang belanja (lebar nama = 40 karakter)
        public void TampilkanBarisItem(int noUrut)
        {
            if (this.barang == null)
            {
                return;
            }
            Console.WriteLine(string.Format(
                CultureInfo.InvariantCulture,
                "{0}. {1,-40} x {2,3} @ Rp {3,7} = Rp {4,9}",
                noUrut,
                this.barang.GetNama(),
                this.kuantitas,
                FormatRupiah(this.barang.GetHarga()),
                FormatRupiah(HitungSubtotal())));
        }
    }

    // ========================================================================
    // CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
    // ========================================================================
    // Class Transaksi mengelola wadah nota, kalkulasi tagihan, pelunasan stok,
    // cetak struk terminal, dan ekspor berkas nota resmi UTF-8 ber-EOL '\n'.

    public class Transaksi
    {
        private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
        private const string VERSI_PROGRAM   = "Versi 3a30";
        private const string namaMahasiswa   = "Budi Santoso";
        private const string npmMahasiswa    = "22081010099";
        private const string kelasMahasiswa  = "IF-26-PBO";

        private string noTransaksi;
        private List<ItemBelanja> daftarItem; // Agregasi dinamis (padanan std::vector<ItemBelanja>)
        private int uangBayar;

        public Transaksi(string noTransaksi)
        {
            this.noTransaksi = noTransaksi;
            this.daftarItem = new List<ItemBelanja>();
            this.uangBayar = 0;
        }

        private static string FormatRupiah(long nominal)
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

        // Helper privat memakai TextWriter agar cetak layar (Console.Out) & berkas (StreamWriter) tetap DRY
        private void TulisRingkasanPembayaran(TextWriter tw)
        {
            tw.WriteLine("Total Tagihan         : Rp " + FormatRupiah(HitungTotalTagihan()));
            tw.WriteLine("Uang Dibayar          : Rp " + FormatRupiah(this.uangBayar));
            tw.WriteLine("Uang Kembalian        : Rp " + FormatRupiah(HitungKembalian()));
        }

        public string GetNoTransaksi() { return this.noTransaksi; }

        // AsReadOnly() menjaga enkapsulasi (padanan const vector& di C++)
        public IList<ItemBelanja> GetDaftarItem()
        {
            return this.daftarItem.AsReadOnly();
        }

        public int GetUangBayar() { return this.uangBayar; }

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
            Console.WriteLine(new string('-', 78));
            for (int i = 0; i < this.daftarItem.Count; i++)
            {
                this.daftarItem[i].TampilkanBarisItem(i + 1);
            }
            Console.WriteLine(new string('-', 78));
            Console.WriteLine("TOTAL TAGIHAN BELANJA : Rp " + FormatRupiah(HitungTotalTagihan()));
        }

        public void CetakStruk()
        {
            Console.WriteLine();
            Console.WriteLine(new string('=', 78));
            Console.WriteLine("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
            Console.WriteLine(new string('=', 78));
            Console.WriteLine("No. Transaksi         : " + this.noTransaksi);
            Console.WriteLine("Waktu Transaksi       : 30/11/2026 14:00 WIB");
            Console.WriteLine(new string('-', 78));
            for (int i = 0; i < this.daftarItem.Count; i++)
            {
                this.daftarItem[i].TampilkanBarisItem(i + 1);
            }
            Console.WriteLine(new string('-', 78));
            TulisRingkasanPembayaran(Console.Out);
            Console.WriteLine(new string('=', 78));
        }

        public void EksporNotaBerkas(string namaBerkas)
        {
            try
            {
                // Blok 'using' otomatis memanggil Dispose()/Close() (padanan RAII ofstream di C++)
                // UTF8Encoding(false) tanpa BOM + NewLine = "\n" agar parity byte-per-byte konsisten
                using (StreamWriter berkas = new StreamWriter(namaBerkas, false, new UTF8Encoding(false)))
                {
                    berkas.NewLine = "\n";
                    berkas.WriteLine("==============================================================================");
                    berkas.WriteLine("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
                    berkas.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
                    berkas.WriteLine("==============================================================================");
                    berkas.WriteLine("No. Transaksi         : " + this.noTransaksi);
                    berkas.WriteLine("Waktu Transaksi       : 30/11/2026 14:00 WIB");
                    berkas.WriteLine("Kasir / Engine        : PBO " + VERSI_PROGRAM
                        + " (Barang, ItemBelanja, Transaksi, Kasir)");
                    berkas.WriteLine("Identitas             : " + NAMA_PENGEMBANG + " | "
                        + namaMahasiswa + " (" + npmMahasiswa + " / " + kelasMahasiswa + ")");
                    berkas.WriteLine("------------------------------------------------------------------------------");
                    berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                        "{0,-40}| {1,3} | {2,-12} | {3,-13}",
                        "Nama Barang", "Qty", "Harga", "Subtotal"));
                    berkas.WriteLine("------------------------------------------------------------------------------");
                    for (int i = 0; i < this.daftarItem.Count; i++)
                    {
                        ItemBelanja item = this.daftarItem[i];
                        Barang b = item.GetBarang();
                        if (b == null)
                        {
                            continue;
                        }
                        berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                            "{0,-40}| {1,3} | Rp {2,9} | Rp {3,10}",
                            b.GetNama(),
                            item.GetKuantitas(),
                            FormatRupiah(b.GetHarga()),
                            FormatRupiah(item.HitungSubtotal())));
                    }
                    berkas.WriteLine("------------------------------------------------------------------------------");
                    TulisRingkasanPembayaran(berkas);
                    berkas.WriteLine("==============================================================================");
                    berkas.WriteLine("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
                    berkas.WriteLine("                      Terima Kasih Atas Kunjungan Anda!");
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
    // CLASS 4: KASIR (CONTROLLER & PURE OOP ORCHESTRATOR)
    // ========================================================================
    // Komparasi C++:
    // - Seperti di C++, seluruh state operasional shift ('etalase',
    //   'totalPelangganTerlayani', 'totalOmsetShift') dan helper privat dikemas
    //   di dalam 'Class Kasir' alih-alih menjadi method statis prosedural di kelas main.

    public class Kasir
    {
        private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
        private const string VERSI_PROGRAM   = "Versi 3a30";
        private const string namaMahasiswa   = "Budi Santoso";
        private const string npmMahasiswa    = "22081010099";
        private const string kelasMahasiswa  = "IF-26-PBO";

        private const int INPUT_VALID   = 1;
        private const int INPUT_INVALID = 0;
        private const int INPUT_EOF     = -1;

        private string prefixTransaksi;
        private List<Barang> etalase;
        private int totalPelangganTerlayani;
        private int totalOmsetShift;
        private Queue<string> bufferToken;

        // Konstruktor: menyiapkan state shift, antrean token input, & katalog awal
        public Kasir(string prefixTransaksi)
        {
            this.prefixTransaksi = prefixTransaksi;
            this.etalase = new List<Barang>();
            this.totalPelangganTerlayani = 0;
            this.totalOmsetShift = 0;
            this.bufferToken = new Queue<string>();
            InisialisasiKatalog();
        }

        // Method privat (-): inisialisasi tepat 4 barang master dosen (Missing Code Baseline)
        private void InisialisasiKatalog()
        {
            this.etalase.Clear();
            this.etalase.Add(new Barang("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20));
            this.etalase.Add(new Barang("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35));
            this.etalase.Add(new Barang("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30));
            this.etalase.Add(new Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25));
        }

        // Method privat (-): membentuk nomor transaksi berurutan (misal: TRX261130-001)
        private string BuatNomorTransaksi(int urutan)
        {
            return string.Format(CultureInfo.InvariantCulture, "{0}{1:D3}", this.prefixTransaksi, urutan);
        }

        // Method privat (-): pembaca bilangan bulat aman (padanan cin >> + clear/ignore di C++)
        private int BacaBilanganBulat(out int hasil)
        {
            hasil = 0;
            while (this.bufferToken.Count == 0)
            {
                string baris = Console.ReadLine();
                if (baris == null)
                {
                    return INPUT_EOF;
                }
                string[] bagian = baris.Split((char[])null, StringSplitOptions.RemoveEmptyEntries);
                for (int i = 0; i < bagian.Length; i++)
                {
                    this.bufferToken.Enqueue(bagian[i]);
                }
            }
            string token = this.bufferToken.Dequeue();
            if (int.TryParse(token, NumberStyles.Integer, CultureInfo.InvariantCulture, out hasil))
            {
                return INPUT_VALID;
            }
            this.bufferToken.Clear();
            return INPUT_INVALID;
        }

        // Method privat (-): konfirmasi apakah kasir melayani pelanggan berikutnya
        private bool KonfirmasiLanjutSesi()
        {
            Console.Write("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
            int jawab;
            if (BacaBilanganBulat(out jawab) != INPUT_VALID)
            {
                return false;
            }
            return jawab == 1;
        }

        // Method privat (-): pemformat nominal Rupiah dengan pemisah ribuan titik '.'
        private string FormatRupiah(long nominal)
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

        private void CetakGarisPemisah(char karakter, int panjang)
        {
            Console.WriteLine(new string(karakter, panjang));
        }

        // Accessor Methods (Getters) untuk memantau state shift secara aman
        public string GetPrefixTransaksi() { return this.prefixTransaksi; }

        public IList<Barang> GetEtalase()
        {
            return this.etalase.AsReadOnly();
        }

        public int GetTotalPelangganTerlayani() { return this.totalPelangganTerlayani; }
        public int GetTotalOmsetShift() { return this.totalOmsetShift; }

        public void TampilkanHeaderProgram()
        {
            // Console.WriteLine() adalah padanan langsung dari std::cout << ... << "\n" di C++
            CetakGarisPemisah('=', 80);
            Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)");
            Console.WriteLine("       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)");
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

        public void TampilkanFooterProgram()
        {
            CetakGarisPemisah('=', 80);
            Console.WriteLine("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
            Console.WriteLine("         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.");
            Console.WriteLine("Pengembang : " + NAMA_PENGEMBANG);
            Console.WriteLine("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
            Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
            CetakGarisPemisah('=', 80);
        }

        public void TampilkanTabelEtalase()
        {
            Console.WriteLine("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
            CetakGarisPemisah('-', 101);
            Console.WriteLine("| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |");
            CetakGarisPemisah('-', 101);
            for (int i = 0; i < this.etalase.Count; i++)
            {
                this.etalase[i].TampilkanBaris(i + 1);
            }
            CetakGarisPemisah('-', 101);
        }

        // Melayani siklus lengkap 1 pelanggan: pilih barang -> bayar -> lunas -> struk
        public int ProsesSatuPelanggan(int noUrutTransaksi)
        {
            Console.WriteLine("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + noUrutTransaksi + " <<<");
            Transaksi trx = new Transaksi(BuatNomorTransaksi(noUrutTransaksi));

            // Loop entri produk ke keranjang belanja milik objek Transaksi
            while (true)
            {
                TampilkanTabelEtalase();
                Console.Write("Pilih Nomor Barang (1-" + this.etalase.Count + ") atau 0 untuk Selesai: ");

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

                if (pilihan < 1 || pilihan > this.etalase.Count)
                {
                    Console.WriteLine("[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                        + this.etalase.Count + ".");
                    continue;
                }

                Barang target = this.etalase[pilihan - 1];
                Console.Write("Masukkan Kuantitas Beli untuk [" + target.GetNama() + "]: ");

                int qty;
                int statusQty = BacaBilanganBulat(out qty);
                if (statusQty == INPUT_EOF)
                {
                    return 0;
                }
                if (statusQty == INPUT_INVALID || qty <= 0)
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

        public void TampilkanRekapitulasiShift()
        {
            Console.WriteLine();
            CetakGarisPemisah('=', 80);
            Console.WriteLine("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
            CetakGarisPemisah('=', 80);
            Console.WriteLine("Total Pelanggan Terlayani : " + this.totalPelangganTerlayani + " Orang");
            Console.WriteLine("Total Omset Penjualan     : Rp " + FormatRupiah(this.totalOmsetShift));
            Console.WriteLine("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
            CetakGarisPemisah('-', 91);
            Console.WriteLine("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |");
            CetakGarisPemisah('-', 91);
            for (int i = 0; i < this.etalase.Count; i++)
            {
                Barang b = this.etalase[i];
                Console.WriteLine(string.Format(
                    CultureInfo.InvariantCulture,
                    "| {0,2} | {1,-6} | {2,-40} | {3,-18} | {4,9} |",
                    (i + 1), b.GetKode(), b.GetNama(), b.GetKategori(), b.GetStok()));
            }
            CetakGarisPemisah('-', 91);
        }

        // Orkestrator utama siklus hidup shift kasir (dipanggil langsung dari Main)
        public void JalankanShift()
        {
            TampilkanHeaderProgram();
            do
            {
                this.totalPelangganTerlayani++;
                this.totalOmsetShift += ProsesSatuPelanggan(this.totalPelangganTerlayani);
            } while (KonfirmasiLanjutSesi());
            TampilkanRekapitulasiShift();
            TampilkanFooterProgram();
        }
    }

    // ========================================================================
    // KELAS UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
    // ========================================================================
    // Komparasi C++:
    // Seperti Java, C# mewajibkan titik masuk 'Main()' berada di dalam class.
    // Pada Versi 3a30, class ini murni menjadi peluncur tanpa method prosedural lain!

    public class Program_Kasir_3a30
    {
        public static void Main()
        {
            Kasir kasir = new Kasir("TRX261130-");
            kasir.JalankanShift();
        }
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    Main() -> new Kasir("TRX261130-") [konstruktor panggil -InisialisasiKatalog()]
 *           -> kasir.JalankanShift():
 *              a. TampilkanHeaderProgram()
 *              b. Loop Shift (do-while):
 *                 - totalPelangganTerlayani++
 *                 - ProsesSatuPelanggan(totalPelangganTerlayani):
 *                   * BuatNomorTransaksi() -> new Transaksi("TRX261130-00N")
 *                   * Loop keranjang: TampilkanTabelEtalase() + BacaBilanganBulat()
 *                     -> trx.TambahItem(Barang, qty)
 *                   * trx.CetakRingkasanKeranjang()
 *                   * Loop pembayaran: validasi uangBayar >= HitungTotalTagihan()
 *                   * trx.ProsesPelunasan() -> memotong stok objek Barang asli di Heap
 *                   * trx.CetakStruk() & trx.EksporNotaBerkas("struk_TRX...txt")
 *                 - KonfirmasiLanjutSesi()
 *              c. TampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *              d. TampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pure OOP Controller & C# 5):
 *    - Pure OOP Orchestration & Enkapsulasi Controller:
 *      * Seluruh method orkestrasi statis yang di 3a20 berada di kelas utama
 *        dipindahkan ke 'Class Kasir', sehingga 'Program_Kasir_3a30' hanya
 *        berisi 'Main()' sepanjang 5 baris.
 *      * Queue<string> 'bufferToken' menjadi field privat milik instansi Kasir
 *        (bukan static field) sehingga setiap objek Kasir independen.
 *    - Reference Type ('class') vs std::shared_ptr<Barang> (C++):
 *      * Variabel 'Barang' di C# otomatis menyimpan referensi objek di Managed
 *        Heap CLR (dikelola GC), setara std::shared_ptr<Barang> di C++.
 *    - Konsistensi EOL '\n' dengan StreamWriter.NewLine:
 *      * Di Windows, 'StreamWriter.WriteLine()' default-nya menulis '\r\n'.
 *        Menyetel 'berkas.NewLine = "\n"' bersama 'new UTF8Encoding(false)'
 *        menjamin file nota ber-EOL LF ('\n') dan hash SHA-256 identik lintas bahasa.
 *    - Kompatibilitas C# 5 (csc.exe .NET Framework 4.8):
 *      * Sengaja menghindari sintaks C# 6+ ($"...", =>, out var) agar kode
 *        terkompilasi mulus tanpa warning di compiler klasik csc.exe v4.x.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa menyetel 'berkas.NewLine = "\n"' saat mengekspor nota di Windows:
 *      Menyebabkan CRLF ('\r\n') dan hash SHA-256 nota berbeda dari C++/Java.
 *    - Memakai fitur C# modern ($"...", =>, out int x) pada compiler csc.exe v4.8:
 *      Akan ditolak oleh compiler C# 5; deklarasikan variabel 'out' sebelumnya.
 *    - Menaruh helper statis atau loop bisnis di 'Program_Kasir_3a30':
 *      Melanggar aturan Pure OOP Orchestration dan batas Ultra-Clean Main().
 *    - Mengandalkan '{0:N0}' tanpa CultureInfo/FormatRupiah():
 *      Pemisah ribuan bisa berubah antara koma/titik mengikuti Locale Windows.
 * ============================================================================
 */
