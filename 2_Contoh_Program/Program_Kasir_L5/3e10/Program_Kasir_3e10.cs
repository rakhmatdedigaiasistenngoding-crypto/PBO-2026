#region HEADER & DOKUMENTASI VERSI 3e10
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3e10 (C#)
 * ============================================================================
 * Nama Program  : Program_Kasir_3e10.cs
 * Versi Program : Versi 3e10 (Persistence: Repository Pattern Polimorfis - CSV)
 *
 * Deskripsi & Evolusi dari Versi 3d30 ke Versi 3e10:
 * Pada Versi 3d30, seluruh data barang (`etalase`) dan `daftarPelanggan` masih
 * di-hardcode di dalam RAM. Begitu program ditutup, stok yang sudah terjual
 * dan saldo poin Member yang berubah langsung ter-reset kembali ke angka awal!
 * Pada Versi 3e10, kita tetap mempertahankan seluruh pilar PBO 3d10-3d30
 * (`abstract class Barang`, `abstract class Pelanggan`, `StrategiPromo`,
 * `Diskonable`, dan `Cetakable`), lalu menambahkan lapisan **Persistence**
 * menggunakan pola desain **Repository Pattern Polimorfis**:
 * 1. Kontrak `interface BarangRepository` & `interface PelangganRepository`:
 *    - `MuatSemua()` untuk memuat & merekonstruksi objek dari media simpan.
 *    - `SimpanSemua(...)` untuk menyimpan kondisi terbaru objek ke disk.
 * 2. Implementasi Konkret CSV (UTF-8 tanpa BOM, pemisah titik koma `;`):
 *    - `CsvBarangRepository` -> berkas `katalog_3e10.csv`
 *      Format baris: `kode;nama;kategori;harga;stok;jenis_subclass;info_khusus`
 *      Otomatis *seed* 4 produk baseline (BRG02, BRG15, BRG09, BRG20) bila
 *      berkas belum tersedia, lalu merekonstruksi `BarangKonsumsi` vs
 *      `BarangRumahTangga` secara polimorfis saat `MuatSemua()`.
 *    - `CsvPelangganRepository` -> berkas `pelanggan_3e10.csv`
 *      Format baris: `id;nama;tipe;no_member;poin`
 *      Otomatis *seed* 3 pelanggan baseline (PLG-01 Ibu Sari, PLG-02 Pak Andi,
 *      PLG-03 Mba Rina) bila berkas belum ada, serta merekonstruksi
 *      `PelangganReguler` vs `PelangganMember`.
 * 3. Dependency Injection (DI) & Auto-Sync di `Kasir`:
 *    - `Kasir` menerima `BarangRepository` & `PelangganRepository` lewat
 *      konstruktor, memanggil `MuatSemua()` saat `Inisialisasi()`, dan
 *      otomatis menyinkronkan kedua repositori via `SimpanSemua(...)` tepat
 *      setelah setiap transaksi dibayar lunas.
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - *In-Memory* vs *Repository* = **Main Game Tanpa Save vs Memory Card / Cloud Save**:
 *   Program 3a-3d itu seperti main konsol tanpa *Memory Card*—begitu listrik
 *   mati, progres stok & poin balik ke nol. Dengan *Repository*, tiap selesai
 *   checkout program langsung menekan tombol *Save* ke berkas CSV!
 * - *Repository Interface* = **Colokan Adaptor Universal**:
 *   `Kasir` cukup memanggil kontrak `barangRepo.SimpanSemua(etalase)` lewat
 *   interface `BarangRepository`. Ia tidak peduli di balik layar data disimpan
 *   ke CSV (`CsvBarangRepository`) atau nanti diganti ke database SQLite—persis
 *   seperti HP yang tetap ngecas pakai kabel USB baik dari PLN maupun powerbank.
 *
 * Standar Penamaan Internasional (.NET Guidelines Microsoft):
 * - Interface / Class / Method : PascalCase (`BarangRepository`, `CsvBarangRepository`, `MuatSemua`)
 * - Field protected/private & parameter : camelCase (`barangRepo`, `pelangganRepo`, `pathCsv`)
 * - Konstanta : PascalCase publik atau UPPER_SNAKE_CASE internal (`PEMISAH_CSV`, `HEADER_CSV`)
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di C++, kontrak Repository dibuat dengan class berisi *pure virtual
 *   function* (`virtual vector<Barang*> muatSemua() = 0;`) dan I/O berkas
 *   memakai `<fstream>` (`std::ifstream` / `std::ofstream`).
 * - Di C#, kontrak memakai `interface`, sedangkan baca-tulis berkas UTF-8 tanpa
 *   BOM wajib memakai `new UTF8Encoding(false)` agar tidak menulis byte BOM.
 * ============================================================================
 */
#endregion

using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Text;

#region MULAI LOGIKA PROGRAM UTAMA

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

/// <summary>
/// Kontrak entitas yang memiliki kemampuan perhitungan diskon (ISP: terpisah
/// dari kemampuan cetak agar entitas non-diskon tidak dipaksa memilikinya).
/// </summary>
interface Diskonable
{
    int HitungNominalDiskon();
    int HitungHargaSetelahDiskon();
    string GetLabelDiskon();
}

/// <summary>
/// Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
/// serta mencetak output lengkapnya ke konsol secara seragam.
/// </summary>
interface Cetakable
{
    string FormatTeksCetak();
    void CetakKeKonsol();
}

/// <summary>
/// Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
/// secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
/// </summary>
interface StrategiPromo
{
    string GetNamaPromo();
    string GetDeskripsiPromo();
    int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan);
}

class PromoNormal : StrategiPromo
{
    public string GetNamaPromo() => "Tanpa Promo";

    public string GetDeskripsiPromo() => "Harga normal setelah diskon kondisi produk";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) => 0;
}

class PromoJumatBerkah : StrategiPromo
{
    public string GetNamaPromo() => "Promo Jumat Berkah";

    public string GetDeskripsiPromo() => "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)
    {
        if (daftarItem == null || totalTagihan < 30000)
        {
            return 0;
        }
        int subtotalEligible = 0;
        foreach (var item in daftarItem)
        {
            if (item == null || item.GetBarang() == null)
            {
                continue;
            }
            string kategori = item.GetBarang().GetKategori();
            if (string.Equals(kategori, "Sembako", StringComparison.OrdinalIgnoreCase)
                || string.Equals(kategori, "Minuman", StringComparison.OrdinalIgnoreCase))
            {
                subtotalEligible += item.HitungSubtotal();
            }
        }
        return Math.Min(totalTagihan, (subtotalEligible * 10) / 100);
    }
}

class PromoHariRaya : StrategiPromo
{
    public string GetNamaPromo() => "Promo Hari Raya";

    public string GetDeskripsiPromo() => "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)
    {
        if (totalTagihan >= 75000)
        {
            return Math.Min(totalTagihan, 10000);
        }
        return 0;
    }
}

class PromoBundling : StrategiPromo
{
    public string GetNamaPromo() => "Promo Bundling";

    public string GetDeskripsiPromo() => "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)
    {
        if (daftarItem == null || totalTagihan <= 0)
        {
            return 0;
        }
        // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
        var qtyPerSku = new Dictionary<string, int>();
        foreach (var item in daftarItem)
        {
            if (item == null || item.GetBarang() == null)
            {
                continue;
            }
            string kode = item.GetBarang().GetKode().ToUpperInvariant();
            qtyPerSku[kode] = qtyPerSku.TryGetValue(kode, out int prev) ? prev + item.GetKuantitas() : item.GetKuantitas();
        }
        int totalPotongan = 0;
        foreach (int qty in qtyPerSku.Values)
        {
            if (qty >= 3)
            {
                totalPotongan += (qty / 3) * 2500;
            }
        }
        return Math.Min(totalTagihan, totalPotongan);
    }
}

// ============================================================================
// HIERARKI 1: ABSTRACT BARANG : DISKONABLE, CETAKABLE
// ============================================================================

abstract class Barang : Diskonable, Cetakable
{
    protected string kode;
    protected string nama;
    protected string kategori;
    protected int harga;
    protected int stok;

    protected internal static string FormatRupiah(long nominal)
    {
        if (nominal == 0)
        {
            return "0";
        }
        bool negatif = nominal < 0;
        ulong nilai = negatif ? (ulong)(-(nominal + 1)) + 1UL : (ulong)nominal;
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
        char[] arr = hasilTerbalik.ToString().ToCharArray();
        Array.Reverse(arr);
        string hasil = new string(arr);
        return negatif ? ("-" + hasil) : hasil;
    }

    public Barang(string kode, string nama, string kategori, int harga, int stok)
    {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = Math.Max(0, harga);
        this.stok = Math.Max(0, stok);
    }

    public string GetKode() => this.kode;
    public string GetNama() => this.nama;
    public string GetKategori() => this.kategori;
    public int GetHarga() => this.harga;
    public int GetStok() => this.stok;

    public void SetStok(int stokBaru)
    {
        if (stokBaru >= 0)
        {
            this.stok = stokBaru;
        }
    }

    public bool IsStokCukup(int kuantitas) => kuantitas > 0 && kuantitas <= this.stok;

    public void KurangiStok(int kuantitas)
    {
        if (IsStokCukup(kuantitas))
        {
            this.stok -= kuantitas;
        }
    }

    // Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass.
    public abstract bool IsLayakJual();
    public abstract int HitungHargaJual();
    public abstract string GetLabelStatusJual();
    public abstract string GetJenisSubclass();
    public abstract string GetInfoKhusus();

    // Implementasi kontrak interface Diskonable pada induk abstrak Barang.
    public int HitungNominalDiskon() => Math.Max(0, this.harga - HitungHargaJual());

    public int HitungHargaSetelahDiskon() => HitungHargaJual();

    public string GetLabelDiskon() => GetLabelStatusJual();

    // Implementasi kontrak interface Cetakable pada induk abstrak Barang.
    public string FormatTeksCetak() =>
        $"[{this.kode}] {this.nama} | Harga Jual: Rp {FormatRupiah(HitungHargaJual())} | Stok: {this.stok} | Status: {GetLabelStatusJual()}";

    public void CetakKeKonsol() => TampilkanDetail();

    public void TampilkanBaris(int noUrut)
    {
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "| {0,2} | {1,-6} | {2,-44} | {3,-17} | Rp {4,9} | {5,4} | {6,-11} |",
            noUrut,
            this.kode,
            this.nama,
            GetJenisSubclass(),
            FormatRupiah(HitungHargaJual()),
            this.stok,
            GetLabelStatusJual()));
    }

    public virtual void TampilkanDetail()
    {
        Console.WriteLine($"Kode            : {this.kode}");
        Console.WriteLine($"Nama            : {this.nama}");
        Console.WriteLine($"Kategori        : {this.kategori}");
        Console.WriteLine($"Harga Normal    : Rp {FormatRupiah(this.harga)} | Harga Jual: Rp {FormatRupiah(HitungHargaJual())} | Stok: {this.stok}");
    }
}

class BarangKonsumsi : Barang
{
    public static readonly DateTime TanggalReferensi = new DateTime(2026, 12, 1);

    private readonly string tanggalKadaluarsa;

    public BarangKonsumsi(string kode, string nama, string kategori, int harga, int stok, string tanggalKadaluarsa)
        : base(kode, nama, kategori, harga, stok)
    {
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    public string GetTanggalKadaluarsa() => this.tanggalKadaluarsa;

    public long HitungSisaHari()
    {
        if (DateTime.TryParseExact(this.tanggalKadaluarsa, "dd-MM-yyyy",
            CultureInfo.InvariantCulture, DateTimeStyles.None, out DateTime tglExp))
        {
            return (long)(tglExp.Date - TanggalReferensi).TotalDays;
        }
        return long.MaxValue;
    }

    public bool IsMendekatiKadaluarsa(int sisaHariAmbang)
    {
        long sisa = HitungSisaHari();
        return sisa >= 0 && sisa <= sisaHariAmbang;
    }

    public override bool IsLayakJual() => this.stok > 0 && HitungSisaHari() >= 0;

    public override int HitungHargaJual()
    {
        if (IsLayakJual() && HitungSisaHari() <= 14)
        {
            return (this.harga * 80) / 100;
        }
        return this.harga;
    }

    public override string GetLabelStatusJual()
    {
        if (!IsLayakJual())
        {
            return "TIDAK LAYAK";
        }
        if (HitungSisaHari() <= 14)
        {
            return "DISKON 20%";
        }
        return "LAYAK";
    }

    public override string GetJenisSubclass() => "BarangKonsumsi";

    public override string GetInfoKhusus() => $"[Info Konsumsi | Exp: {this.tanggalKadaluarsa}]";

    public override void TampilkanDetail()
    {
        Console.WriteLine($"[Konsumsi] {this.kode} - {this.nama}");
        Console.WriteLine($"Harga Normal    : Rp {FormatRupiah(this.harga)} | Harga Jual: Rp {FormatRupiah(HitungHargaJual())} | Stok: {this.stok}");
        Console.WriteLine($"Tgl. Kadaluarsa : {this.tanggalKadaluarsa} | Status Jual: {GetLabelStatusJual()} | Diskonable: -Rp {FormatRupiah(HitungNominalDiskon())}");
        if (!IsLayakJual())
        {
            Console.WriteLine("[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!");
        }
        else if (IsMendekatiKadaluarsa(14))
        {
            Console.WriteLine("[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!");
        }
    }
}

class BarangRumahTangga : Barang
{
    private string kondisiKemasan;

    private static bool IsKondisiValid(string kondisi) =>
        kondisi == "BAIK" || kondisi == "RUSAK_RINGAN" || kondisi == "RUSAK_BERAT";

    public BarangRumahTangga(string kode, string nama, string kategori, int harga, int stok, string kondisiKemasan)
        : base(kode, nama, kategori, harga, stok)
    {
        this.kondisiKemasan = IsKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
    }

    public BarangRumahTangga(string kode, string nama, string kategori, int harga, int stok)
        : this(kode, nama, kategori, harga, stok, "BAIK")
    {
    }

    public string GetKondisiKemasan() => this.kondisiKemasan;

    public void SetKondisiKemasan(string kondisi)
    {
        if (IsKondisiValid(kondisi))
        {
            this.kondisiKemasan = kondisi;
        }
    }

    public override bool IsLayakJual() => this.stok > 0 && this.kondisiKemasan != "RUSAK_BERAT";

    public override int HitungHargaJual()
    {
        if (this.kondisiKemasan == "RUSAK_RINGAN")
        {
            return (this.harga * 85) / 100;
        }
        return this.harga;
    }

    public override string GetLabelStatusJual()
    {
        if (!IsLayakJual())
        {
            return "TIDAK LAYAK";
        }
        if (this.kondisiKemasan == "RUSAK_RINGAN")
        {
            return "DISKON 15%";
        }
        return "LAYAK";
    }

    public override string GetJenisSubclass() => "BarangRumahTangga";

    public override string GetInfoKhusus() => $"[Info Rumah Tangga | Kemasan: {this.kondisiKemasan}]";

    public override void TampilkanDetail()
    {
        Console.WriteLine($"[Rumah Tangga] {this.kode} - {this.nama}");
        Console.WriteLine($"Harga Normal    : Rp {FormatRupiah(this.harga)} | Harga Jual: Rp {FormatRupiah(HitungHargaJual())} | Stok: {this.stok}");
        Console.WriteLine($"Kondisi Kemasan : {this.kondisiKemasan} | Status Jual: {GetLabelStatusJual()} | Diskonable: -Rp {FormatRupiah(HitungNominalDiskon())}");
        if (this.kondisiKemasan == "RUSAK_RINGAN")
        {
            Console.WriteLine("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!");
        }
        else if (this.kondisiKemasan == "RUSAK_BERAT")
        {
            Console.WriteLine("[DITOLAK] Kemasan rusak berat, dilarang dijual!");
        }
    }
}

// ============================================================================
// HIERARKI 2: ABSTRACT PELANGGAN : CETAKABLE
// ============================================================================

abstract class Pelanggan : Cetakable
{
    protected string idPelanggan;
    protected string namaPelanggan;

    public Pelanggan(string idPelanggan, string namaPelanggan)
    {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
    }

    public string GetIdPelanggan() => this.idPelanggan;
    public string GetNamaPelanggan() => this.namaPelanggan;

    public abstract string GetJenisPelanggan();
    public abstract int HitungPoinBaru(int totalBelanja);
    public abstract int ProsesPoinBelanja(int totalBelanja);
    public abstract void TampilkanInfo();

    public virtual string GetRingkasanStatus() => $"{this.namaPelanggan} [{GetJenisPelanggan()}]";

    // Implementasi interface Cetakable pada Pelanggan.
    public string FormatTeksCetak() => GetRingkasanStatus();

    public void CetakKeKonsol() => TampilkanInfo();
}

class PelangganReguler : Pelanggan
{
    public PelangganReguler(string idPelanggan, string namaPelanggan)
        : base(idPelanggan, namaPelanggan)
    {
    }

    public override string GetJenisPelanggan() => "Reguler";

    public override int HitungPoinBaru(int totalBelanja) => 0;

    public override int ProsesPoinBelanja(int totalBelanja) => 0;

    public override void TampilkanInfo()
    {
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "| {0,-8} | {1,-16} | {2,-10} | {3,-14} | {4,10} |",
            this.idPelanggan, this.namaPelanggan, "Reguler", "-", "0 poin"));
    }
}

class PelangganMember : Pelanggan
{
    public const int RupiahPerPoin = 100;
    public const int MinRedeemPoin = 1000;

    private readonly string noMember;
    private int poin;

    public PelangganMember(string idPelanggan, string namaPelanggan, string noMember, int poinAwal)
        : base(idPelanggan, namaPelanggan)
    {
        this.noMember = noMember;
        this.poin = Math.Max(0, poinAwal);
    }

    public PelangganMember(string idPelanggan, string namaPelanggan, string noMember)
        : this(idPelanggan, namaPelanggan, noMember, 0)
    {
    }

    public string GetNoMember() => this.noMember;
    public int GetPoin() => this.poin;

    public int RedeemPoin(int jumlahPoin)
    {
        if (jumlahPoin <= 0 || jumlahPoin < MinRedeemPoin || jumlahPoin > this.poin)
        {
            return 0;
        }
        this.poin -= jumlahPoin;
        return jumlahPoin;
    }

    public override string GetJenisPelanggan() => "Member";

    public override int HitungPoinBaru(int totalBelanja) => Math.Max(0, totalBelanja) / RupiahPerPoin;

    public override int ProsesPoinBelanja(int totalBelanja)
    {
        int poinBaru = HitungPoinBaru(totalBelanja);
        this.poin += poinBaru;
        return poinBaru;
    }

    public override string GetRingkasanStatus() =>
        $"{this.namaPelanggan} [Member: {this.noMember} | Saldo Poin: {Barang.FormatRupiah(this.poin)} poin]";

    public override void TampilkanInfo()
    {
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "| {0,-8} | {1,-16} | {2,-10} | {3,-14} | {4,5} poin |",
            this.idPelanggan, this.namaPelanggan, "Member", this.noMember, Barang.FormatRupiah(this.poin)));
    }
}

// ============================================================================
// LAPISAN PERSISTENCE: REPOSITORY PATTERN POLIMORFIS (VERSI 3e10)
// ============================================================================

/// <summary>
/// Kontrak abstraksi akses data Barang.
/// Mengapa interface? Agar Kasir cukup mengenal "apa yang bisa dilakukan"
/// (MuatSemua & SimpanSemua), tanpa peduli "di mana" data disimpan (CSV/SQLite).
/// </summary>
interface BarangRepository
{
    List<Barang> MuatSemua();
    void SimpanSemua(List<Barang> daftarBarang);
}

/// <summary>
/// Kontrak abstraksi akses data Pelanggan beserta saldo poin Member-nya.
/// </summary>
interface PelangganRepository
{
    List<Pelanggan> MuatSemua();
    void SimpanSemua(List<Pelanggan> daftarPelanggan);
}

/// <summary>
/// Implementasi BarangRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
/// Format baris: kode;nama;kategori;harga;stok;jenis_subclass;info_khusus
/// </summary>
class CsvBarangRepository : BarangRepository
{
    private const char PEMISAH_CSV = ';';
    private const string HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";

    private readonly string pathCsv;

    public CsvBarangRepository(string pathCsv)
    {
        this.pathCsv = !string.IsNullOrWhiteSpace(pathCsv) ? pathCsv.Trim() : "katalog_3e10.csv";
    }

    public CsvBarangRepository() : this("katalog_3e10.csv")
    {
    }

    public string GetPathCsv() => this.pathCsv;

    // 4 produk baseline acak Versi 3e10 (2 ganjil, 2 genap dari Master BRG01-BRG20).
    private List<Barang> BuatDataSeedAwal() => new List<Barang>
    {
        new BarangKonsumsi("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-12-2026"),
        new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "BAIK"),
        new BarangKonsumsi("BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "15-10-2027"),
        new BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_BERAT"),
    };

    public List<Barang> MuatSemua()
    {
        if (!File.Exists(this.pathCsv) || new FileInfo(this.pathCsv).Length == 0)
        {
            var seed = BuatDataSeedAwal();
            SimpanSemua(seed);
            Console.WriteLine($"[REPOSITORY] Seed awal barang ditulis ke {this.pathCsv} ({seed.Count} produk).");
            return seed;
        }

        var hasil = new List<Barang>();
        try
        {
            using (var pembaca = new StreamReader(this.pathCsv, new UTF8Encoding(false)))
            {
                string baris;
                bool barisPertama = true;
                while ((baris = pembaca.ReadLine()) != null)
                {
                    if (barisPertama)
                    {
                        // Bersihkan penanda BOM bila berkas sempat diedit editor eksternal.
                        if (baris.StartsWith("\uFEFF", StringComparison.Ordinal))
                        {
                            baris = baris.Substring(1);
                        }
                        barisPertama = false;
                    }
                    string bersih = baris.Trim();
                    if (bersih.Length == 0 || bersih.StartsWith("kode;", StringComparison.OrdinalIgnoreCase))
                    {
                        continue;
                    }
                    string[] kolom = bersih.Split(PEMISAH_CSV);
                    if (kolom.Length < 7)
                    {
                        continue;
                    }
                    string kode = kolom[0].Trim();
                    string nama = kolom[1].Trim();
                    string kategori = kolom[2].Trim();
                    if (!int.TryParse(kolom[3].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int harga)
                        || !int.TryParse(kolom[4].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int stok))
                    {
                        continue;
                    }
                    string jenisSubclass = kolom[5].Trim();
                    string infoKhusus = kolom[6].Trim();

                    // Rekonstruksi Polimorfis (Hydration): teks CSV -> instance subclass yang tepat!
                    if (string.Equals(jenisSubclass, "BarangKonsumsi", StringComparison.OrdinalIgnoreCase)
                        || string.Equals(jenisSubclass, "KONSUMSI", StringComparison.OrdinalIgnoreCase))
                    {
                        hasil.Add(new BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus));
                    }
                    else if (string.Equals(jenisSubclass, "BarangRumahTangga", StringComparison.OrdinalIgnoreCase)
                        || string.Equals(jenisSubclass, "RUMAH_TANGGA", StringComparison.OrdinalIgnoreCase))
                    {
                        hasil.Add(new BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus));
                    }
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal membaca berkas '{this.pathCsv}', menggunakan data seed sementara.");
            return BuatDataSeedAwal();
        }
        if (hasil.Count == 0)
        {
            var seed = BuatDataSeedAwal();
            SimpanSemua(seed);
            Console.WriteLine($"[PERINGATAN] Isi '{this.pathCsv}' tidak memuat data barang valid; menulis ulang data seed ({seed.Count} produk).");
            return seed;
        }
        return hasil;
    }

    public void SimpanSemua(List<Barang> daftarBarang)
    {
        if (daftarBarang == null)
        {
            return;
        }
        static string BersihCsv(string s) => (s ?? "").Replace(";", ",").Replace("\r", " ").Replace("\n", " ");
        try
        {
            // Wajib new UTF8Encoding(false) agar tidak menulis byte UTF-8 BOM.
            using (var penulis = new StreamWriter(this.pathCsv, false, new UTF8Encoding(false)))
            {
                penulis.NewLine = "\n";
                penulis.WriteLine(HEADER_CSV);
                foreach (var b in daftarBarang)
                {
                    if (b == null)
                    {
                        continue;
                    }
                    string infoKhususCsv = "";
                    if (b is BarangKonsumsi bk)
                    {
                        infoKhususCsv = bk.GetTanggalKadaluarsa();
                    }
                    else if (b is BarangRumahTangga brt)
                    {
                        infoKhususCsv = brt.GetKondisiKemasan();
                    }
                    penulis.WriteLine(
                        $"{BersihCsv(b.GetKode())}{PEMISAH_CSV}{BersihCsv(b.GetNama())}{PEMISAH_CSV}{BersihCsv(b.GetKategori())}{PEMISAH_CSV}"
                        + $"{b.GetHarga()}{PEMISAH_CSV}{b.GetStok()}{PEMISAH_CSV}{BersihCsv(b.GetJenisSubclass())}{PEMISAH_CSV}{BersihCsv(infoKhususCsv)}");
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menyimpan katalog ke '{this.pathCsv}'.");
        }
    }
}

/// <summary>
/// Implementasi PelangganRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
/// Format baris: id;nama;tipe;no_member;poin
/// </summary>
class CsvPelangganRepository : PelangganRepository
{
    private const char PEMISAH_CSV = ';';
    private const string HEADER_CSV = "id;nama;tipe;no_member;poin";

    private readonly string pathCsv;

    public CsvPelangganRepository(string pathCsv)
    {
        this.pathCsv = !string.IsNullOrWhiteSpace(pathCsv) ? pathCsv.Trim() : "pelanggan_3e10.csv";
    }

    public CsvPelangganRepository() : this("pelanggan_3e10.csv")
    {
    }

    public string GetPathCsv() => this.pathCsv;

    private List<Pelanggan> BuatDataSeedAwal() => new List<Pelanggan>
    {
        new PelangganReguler("PLG-01", "Ibu Sari"),
        new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
        new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0),
    };

    public List<Pelanggan> MuatSemua()
    {
        if (!File.Exists(this.pathCsv) || new FileInfo(this.pathCsv).Length == 0)
        {
            var seed = BuatDataSeedAwal();
            SimpanSemua(seed);
            Console.WriteLine($"[REPOSITORY] Seed awal pelanggan ditulis ke {this.pathCsv} ({seed.Count} pelanggan).");
            return seed;
        }

        var hasil = new List<Pelanggan>();
        try
        {
            using (var pembaca = new StreamReader(this.pathCsv, new UTF8Encoding(false)))
            {
                string baris;
                bool barisPertama = true;
                while ((baris = pembaca.ReadLine()) != null)
                {
                    if (barisPertama)
                    {
                        if (baris.StartsWith("\uFEFF", StringComparison.Ordinal))
                        {
                            baris = baris.Substring(1);
                        }
                        barisPertama = false;
                    }
                    string bersih = baris.Trim();
                    if (bersih.Length == 0 || bersih.StartsWith("id;", StringComparison.OrdinalIgnoreCase))
                    {
                        continue;
                    }
                    string[] kolom = bersih.Split(PEMISAH_CSV);
                    if (kolom.Length < 5)
                    {
                        continue;
                    }
                    string id = kolom[0].Trim();
                    string nama = kolom[1].Trim();
                    string tipe = kolom[2].Trim();
                    string noMember = kolom[3].Trim();
                    int poin = int.TryParse(kolom[4].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int parsedPoin)
                        ? parsedPoin
                        : 0;

                    // Rekonstruksi Polimorfis PelangganReguler vs PelangganMember.
                    if (string.Equals(tipe, "Member", StringComparison.OrdinalIgnoreCase))
                    {
                        hasil.Add(new PelangganMember(id, nama, noMember, poin));
                    }
                    else
                    {
                        hasil.Add(new PelangganReguler(id, nama));
                    }
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal membaca berkas '{this.pathCsv}', menggunakan data seed sementara.");
            return BuatDataSeedAwal();
        }
        if (hasil.Count == 0)
        {
            var seed = BuatDataSeedAwal();
            SimpanSemua(seed);
            Console.WriteLine($"[PERINGATAN] Isi '{this.pathCsv}' tidak memuat data pelanggan valid; menulis ulang data seed ({seed.Count} pelanggan).");
            return seed;
        }
        return hasil;
    }

    public void SimpanSemua(List<Pelanggan> daftarPelanggan)
    {
        if (daftarPelanggan == null)
        {
            return;
        }
        static string BersihCsv(string s) => (s ?? "").Replace(";", ",").Replace("\r", " ").Replace("\n", " ");
        try
        {
            // Wajib new UTF8Encoding(false) agar tidak menulis byte UTF-8 BOM.
            using (var penulis = new StreamWriter(this.pathCsv, false, new UTF8Encoding(false)))
            {
                penulis.NewLine = "\n";
                penulis.WriteLine(HEADER_CSV);
                foreach (var p in daftarPelanggan)
                {
                    if (p == null)
                    {
                        continue;
                    }
                    if (p is PelangganMember m)
                    {
                        penulis.WriteLine(
                            $"{BersihCsv(m.GetIdPelanggan())}{PEMISAH_CSV}{BersihCsv(m.GetNamaPelanggan())}{PEMISAH_CSV}"
                            + $"Member{PEMISAH_CSV}{BersihCsv(m.GetNoMember())}{PEMISAH_CSV}{m.GetPoin()}");
                    }
                    else
                    {
                        penulis.WriteLine(
                            $"{BersihCsv(p.GetIdPelanggan())}{PEMISAH_CSV}{BersihCsv(p.GetNamaPelanggan())}{PEMISAH_CSV}"
                            + $"Reguler{PEMISAH_CSV}-{PEMISAH_CSV}0");
                    }
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menyimpan pelanggan ke '{this.pathCsv}'.");
        }
    }
}

// ============================================================================
// ITEMBELANJA (CETAKABLE) & TRANSAKSI (MULTIPLE INTERFACES: DISKONABLE, CETAKABLE)
// ============================================================================

class ItemBelanja : Cetakable
{
    private readonly Barang barang;
    private readonly int kuantitas;

    public ItemBelanja(Barang barang, int kuantitas)
    {
        this.barang = barang;
        this.kuantitas = Math.Max(1, kuantitas);
    }

    public Barang GetBarang() => this.barang;
    public int GetKuantitas() => this.kuantitas;

    public int HitungSubtotal() => this.barang == null ? 0 : this.barang.HitungHargaJual() * this.kuantitas;

    public string FormatTeksCetak() =>
        this.barang == null ? "-" : $"{this.barang.GetNama()} x {this.kuantitas} = Rp {Barang.FormatRupiah(HitungSubtotal())}";

    public void CetakKeKonsol() => Console.WriteLine(FormatTeksCetak());

    public void TampilkanBarisItem(int noUrut)
    {
        if (this.barang == null)
        {
            return;
        }
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "{0}. {1,-42} x {2,3} @ Rp {3,7} = Rp {4,9}",
            noUrut,
            this.barang.GetNama(),
            this.kuantitas,
            Barang.FormatRupiah(this.barang.HitungHargaJual()),
            Barang.FormatRupiah(HitungSubtotal())));
    }
}

class Transaksi : Diskonable, Cetakable
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM   = "Versi 3e10";
    private const string namaMahasiswa   = "Budi Santoso";
    private const string npmMahasiswa    = "22081010099";
    private const string kelasMahasiswa  = "IF-26-PBO";

    private readonly string noTransaksi;
    private readonly Pelanggan pelanggan;
    private readonly List<ItemBelanja> daftarItem;
    private StrategiPromo strategiPromo;
    private int potonganPromo;
    private int poinDitukar;
    private int potonganPoin;
    private int uangBayar;
    private int poinDidapat;

    public Transaksi(string noTransaksi, Pelanggan pelanggan)
    {
        this.noTransaksi = noTransaksi;
        this.pelanggan = pelanggan;
        this.daftarItem = new List<ItemBelanja>();
        this.strategiPromo = new PromoNormal();
        this.potonganPromo = 0;
        this.poinDitukar = 0;
        this.potonganPoin = 0;
        this.uangBayar = 0;
        this.poinDidapat = 0;
    }

    public static Barang CariBarangByKode(string kodeBarang, List<Barang> etalase)
    {
        if (kodeBarang == null || etalase == null)
        {
            return null;
        }
        string kodeNormal = kodeBarang.Trim();
        foreach (var b in etalase)
        {
            if (b != null && string.Equals(b.GetKode(), kodeNormal, StringComparison.OrdinalIgnoreCase))
            {
                return b;
            }
        }
        return null;
    }

    private List<string> BuatRingkasanPembayaran()
    {
        var baris = new List<string>
        {
            "Total Belanja         : Rp " + Barang.FormatRupiah(HitungTotalTagihan()),
        };
        if (this.potonganPromo > 0)
        {
            baris.Add($"Promo ({this.strategiPromo.GetNamaPromo()}): -Rp {Barang.FormatRupiah(this.potonganPromo)}");
        }
        else
        {
            baris.Add($"Promo ({this.strategiPromo.GetNamaPromo()}): Rp 0");
        }
        if (this.poinDitukar > 0)
        {
            baris.Add($"Redeem Poin ({this.poinDitukar} pt) : -Rp {Barang.FormatRupiah(this.potonganPoin)}");
        }
        baris.Add($"Total Diskon Faktur   : -Rp {Barang.FormatRupiah(HitungNominalDiskon())} [{GetLabelDiskon()}]");
        baris.Add("Total Tagihan Akhir   : Rp " + Barang.FormatRupiah(HitungTotalAkhir()));
        baris.Add("Uang Dibayar          : Rp " + Barang.FormatRupiah(this.uangBayar));
        baris.Add("Uang Kembalian        : Rp " + Barang.FormatRupiah(HitungKembalian()));
        baris.Add("Poin Transaksi Ini    : +" + Barang.FormatRupiah(this.poinDidapat) + " poin");
        if (this.pelanggan != null)
        {
            baris.Add("Status Pelanggan      : " + this.pelanggan.GetRingkasanStatus());
        }
        return baris;
    }

    public string GetNoTransaksi() => this.noTransaksi;
    public Pelanggan GetPelanggan() => this.pelanggan;
    public StrategiPromo GetStrategiPromo() => this.strategiPromo;
    public int GetPotonganPromo() => this.potonganPromo;
    public int GetPoinDitukar() => this.poinDitukar;
    public int GetPotonganPoin() => this.potonganPoin;
    public int GetUangBayar() => this.uangBayar;

    public void SetUangBayar(int nominal)
    {
        this.uangBayar = (nominal >= 0) ? nominal : 0;
    }

    public bool IsKeranjangKosong() => this.daftarItem.Count == 0;

    public int HitungQtyDiKeranjang(Barang barang)
    {
        int total = 0;
        foreach (var item in this.daftarItem)
        {
            if (item.GetBarang() == barang)
            {
                total += item.GetKuantitas();
            }
        }
        return total;
    }

    public bool TambahItem(Barang barang, int kuantitas)
    {
        if (barang == null || kuantitas <= 0 || !barang.IsLayakJual())
        {
            return false;
        }
        int totalQtyBarangIni = kuantitas + HitungQtyDiKeranjang(barang);
        if (!barang.IsStokCukup(totalQtyBarangIni))
        {
            return false;
        }
        this.daftarItem.Add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public bool TambahItem(Barang barang) => TambahItem(barang, 1);

    public bool TambahItem(string kodeBarang, int kuantitas, List<Barang> etalase)
    {
        Barang target = CariBarangByKode(kodeBarang, etalase);
        if (target == null)
        {
            return false;
        }
        return TambahItem(target, kuantitas);
    }

    public int HitungTotalTagihan()
    {
        int total = 0;
        foreach (var item in this.daftarItem)
        {
            total += item.HitungSubtotal();
        }
        return total;
    }

    public int TerapkanStrategiPromo(StrategiPromo strategi)
    {
        this.strategiPromo = strategi ?? new PromoNormal();
        int totalTagihan = HitungTotalTagihan();
        int potongan = this.strategiPromo.HitungPotonganPromo(this.daftarItem, totalTagihan);
        this.potonganPromo = Math.Max(0, Math.Min(totalTagihan, potongan));
        return this.potonganPromo;
    }

    public int HitungTotalSetelahPromo() => Math.Max(0, HitungTotalTagihan() - this.potonganPromo);

    public int TerapkanRedeemPoin(int jumlahPoin)
    {
        if (!(this.pelanggan is PelangganMember member))
        {
            return 0;
        }
        if (jumlahPoin <= 0 || jumlahPoin > HitungTotalAkhir())
        {
            return 0;
        }
        int potongan = member.RedeemPoin(jumlahPoin);
        if (potongan > 0)
        {
            this.poinDitukar += jumlahPoin;
            this.potonganPoin += potongan;
        }
        return potongan;
    }

    public int HitungTotalAkhir() => Math.Max(0, HitungTotalSetelahPromo() - this.potonganPoin);

    // Implementasi kontrak Multiple Interface 1: Diskonable.
    public int HitungNominalDiskon() => this.potonganPromo + this.potonganPoin;

    public int HitungHargaSetelahDiskon() => HitungTotalAkhir();

    public string GetLabelDiskon()
    {
        if (HitungNominalDiskon() == 0)
        {
            return "NORMAL";
        }
        if (this.potonganPromo > 0 && this.potonganPoin > 0)
        {
            return $"{this.strategiPromo.GetNamaPromo()} + Redeem {this.poinDitukar} poin";
        }
        if (this.potonganPromo > 0)
        {
            return this.strategiPromo.GetNamaPromo();
        }
        return $"Redeem {this.poinDitukar} poin";
    }

    // Implementasi kontrak Multiple Interface 2: Cetakable.
    public string FormatTeksCetak()
    {
        string namaPlg = this.pelanggan != null ? this.pelanggan.GetNamaPelanggan() : "-";
        return $"[{this.noTransaksi}] {namaPlg} | Akhir: Rp {Barang.FormatRupiah(HitungTotalAkhir())} | Diskon: Rp {Barang.FormatRupiah(HitungNominalDiskon())} ({GetLabelDiskon()})";
    }

    public void CetakKeKonsol() => CetakStruk();

    public bool IsPembayaranCukup() => this.daftarItem.Count > 0 && this.uangBayar >= HitungTotalAkhir();

    public int HitungKembalian()
    {
        int totalAkhir = HitungTotalAkhir();
        return (this.uangBayar >= totalAkhir) ? (this.uangBayar - totalAkhir) : 0;
    }

    public void ProsesPelunasan()
    {
        if (!IsPembayaranCukup())
        {
            return;
        }
        foreach (var item in this.daftarItem)
        {
            if (item.GetBarang() != null)
            {
                item.GetBarang().KurangiStok(item.GetKuantitas());
            }
        }
        if (this.pelanggan != null)
        {
            this.poinDidapat = this.pelanggan.ProsesPoinBelanja(HitungTotalAkhir());
        }
    }

    public void CetakRingkasanKeranjang()
    {
        Console.WriteLine("\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):");
        Console.WriteLine(new string('-', 82));
        for (int i = 0; i < this.daftarItem.Count; i++)
        {
            this.daftarItem[i].TampilkanBarisItem(i + 1);
        }
        Console.WriteLine(new string('-', 82));
        Console.WriteLine("TOTAL TAGIHAN BELANJA : Rp " + Barang.FormatRupiah(HitungTotalTagihan()));
    }

    public void CetakStruk()
    {
        Console.WriteLine();
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("No. Transaksi         : " + this.noTransaksi);
        Console.WriteLine("Waktu Transaksi       : 01/12/2026 11:00 WIB");
        if (this.pelanggan != null)
        {
            Console.WriteLine($"Pelanggan             : {this.pelanggan.GetNamaPelanggan()} ({this.pelanggan.GetJenisPelanggan()})");
        }
        Console.WriteLine(new string('-', 82));
        for (int i = 0; i < this.daftarItem.Count; i++)
        {
            var item = this.daftarItem[i];
            item.TampilkanBarisItem(i + 1);
            if (item.GetBarang() != null)
            {
                Console.WriteLine("   " + item.GetBarang().GetInfoKhusus());
            }
        }
        Console.WriteLine(new string('-', 82));
        foreach (var baris in BuatRingkasanPembayaran())
        {
            Console.WriteLine(baris);
        }
        Console.WriteLine(new string('=', 82));
    }

    public void EksporNotaBerkas(string namaBerkas)
    {
        try
        {
            using (var berkas = new StreamWriter(namaBerkas, false, new UTF8Encoding(false)))
            {
                berkas.NewLine = "\n";
                berkas.WriteLine("==================================================================================");
                berkas.WriteLine("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
                berkas.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
                berkas.WriteLine("==================================================================================");
                berkas.WriteLine("No. Transaksi         : " + this.noTransaksi);
                berkas.WriteLine("Waktu Transaksi       : 01/12/2026 11:00 WIB");
                berkas.WriteLine($"Kasir / Engine        : PBO {VERSI_PROGRAM} (Repository Pattern Polimorfis)");
                berkas.WriteLine($"Identitas             : {NAMA_PENGEMBANG} | {namaMahasiswa} ({npmMahasiswa} / {kelasMahasiswa})");
                berkas.WriteLine("----------------------------------------------------------------------------------");
                berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                    "{0,-44}| {1,3} | {2,-12} | {3,-13}",
                    "Nama Barang", "Qty", "Harga", "Subtotal"));
                berkas.WriteLine("----------------------------------------------------------------------------------");
                foreach (var item in this.daftarItem)
                {
                    Barang b = item.GetBarang();
                    if (b == null)
                    {
                        continue;
                    }
                    berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                        "{0,-44}| {1,3} | Rp {2,9} | Rp {3,10}",
                        b.GetNama(),
                        item.GetKuantitas(),
                        Barang.FormatRupiah(b.HitungHargaJual()),
                        Barang.FormatRupiah(item.HitungSubtotal())));
                    berkas.WriteLine("   " + b.GetInfoKhusus());
                }
                berkas.WriteLine("----------------------------------------------------------------------------------");
                foreach (var baris in BuatRingkasanPembayaran())
                {
                    berkas.WriteLine(baris);
                }
                berkas.WriteLine("==================================================================================");
                berkas.WriteLine("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
                berkas.WriteLine("                      Terima Kasih Atas Kunjungan Anda!");
            }
            Console.WriteLine($"[INFO] Nota resmi berhasil diekspor ke '{namaBerkas}'");
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menulis nota ke berkas '{namaBerkas}'.");
        }
    }
}

// ============================================================================
// KASIR CONTROLLER (DEPENDENCY INJECTION: BARANGREPOSITORY & PELANGGANREPOSITORY)
// ============================================================================

class Kasir
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM   = "Versi 3e10";
    private const string namaMahasiswa   = "Budi Santoso";
    private const string npmMahasiswa    = "22081010099";
    private const string kelasMahasiswa  = "IF-26-PBO";

    private const int InputValid   = 1;
    private const int InputInvalid = 0;
    private const int InputEof     = -1;

    private readonly string prefixTransaksi;
    private readonly BarangRepository barangRepo;
    private readonly PelangganRepository pelangganRepo;
    private List<Barang> etalase;
    private List<Pelanggan> daftarPelanggan;
    private readonly List<StrategiPromo> daftarPromo;
    private readonly List<Transaksi> riwayatTransaksi;
    private readonly Queue<string> antrianToken;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;

    /// <summary>
    /// Dependency Injection via Constructor:
    /// Kasir tidak membuat sendiri `new CsvBarangRepository(...)` di dalam kelas,
    /// melainkan disuntikkan lewat parameter bertipe interface agar fleksibel.
    /// </summary>
    public Kasir(string prefixTransaksi, BarangRepository barangRepo = null, PelangganRepository pelangganRepo = null)
    {
        this.prefixTransaksi = prefixTransaksi;
        this.barangRepo = barangRepo ?? new CsvBarangRepository();
        this.pelangganRepo = pelangganRepo ?? new CsvPelangganRepository();
        this.etalase = new List<Barang>();
        this.daftarPelanggan = new List<Pelanggan>();
        this.daftarPromo = new List<StrategiPromo>();
        this.riwayatTransaksi = new List<Transaksi>();
        this.antrianToken = new Queue<string>();
        this.totalPelangganTerlayani = 0;
        this.totalOmsetShift = 0;
        Inisialisasi();
    }

    // Muat data polimorfis dari Repository saat aplikasi dibuka (Load phase).
    private void Inisialisasi()
    {
        this.etalase = new List<Barang>(this.barangRepo.MuatSemua());
        this.daftarPelanggan = new List<Pelanggan>(this.pelangganRepo.MuatSemua());
        InisialisasiPromo();
    }

    private void InisialisasiPromo()
    {
        this.daftarPromo.Clear();
        this.daftarPromo.Add(new PromoNormal());
        this.daftarPromo.Add(new PromoJumatBerkah());
        this.daftarPromo.Add(new PromoHariRaya());
        this.daftarPromo.Add(new PromoBundling());
    }

    // Polymorphic Helper Method: menerima objek apa pun yang mengimplementasikan Cetakable.
    public void CetakDokumenCetakable(Cetakable objekCetak)
    {
        if (objekCetak != null)
        {
            objekCetak.CetakKeKonsol();
        }
    }

    // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit.
    public int HitungTotalPotensiDiskonEtalase()
    {
        int totalPotensi = 0;
        foreach (Diskonable itemDiskon in this.etalase)
        {
            if (itemDiskon != null)
            {
                totalPotensi += itemDiskon.HitungNominalDiskon();
            }
        }
        return totalPotensi;
    }

    private string BuatNomorTransaksi(int urutan) => $"{this.prefixTransaksi}{urutan:000}";

    private int BacaBilanganBulat(out int hasil)
    {
        hasil = 0;
        while (this.antrianToken.Count == 0)
        {
            string baris = Console.ReadLine();
            if (baris == null) return InputEof;
            foreach (string token in baris.Split((char[])null, StringSplitOptions.RemoveEmptyEntries))
                this.antrianToken.Enqueue(token);
        }
        string teks = this.antrianToken.Dequeue();
        if (int.TryParse(teks, NumberStyles.Integer, CultureInfo.InvariantCulture, out hasil))
            return InputValid;
        this.antrianToken.Clear();
        return InputInvalid;
    }

    private string BacaTokenTeks()
    {
        while (this.antrianToken.Count == 0)
        {
            string baris = Console.ReadLine();
            if (baris == null) return null;
            foreach (string token in baris.Split((char[])null, StringSplitOptions.RemoveEmptyEntries))
                this.antrianToken.Enqueue(token);
        }
        return this.antrianToken.Dequeue().Trim();
    }

    private bool KonfirmasiLanjutSesi()
    {
        Console.Write("\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ");
        if (BacaBilanganBulat(out int pilihan) != InputValid) return false;
        return pilihan == 1;
    }

    private void CetakGarisPemisah(char karakter, int panjang)
    {
        Console.WriteLine(new string(karakter, panjang));
    }

    public void TampilkanHeaderProgram()
    {
        CetakGarisPemisah('=', 82);
        Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3e10)");
        Console.WriteLine("     PBO ENGINE: REPOSITORY PATTERN POLIMORFIS (CSV PERSISTENCE LAYER)");
        Console.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        CetakGarisPemisah('=', 82);
        Console.WriteLine("Identitas Pengembang : " + NAMA_PENGEMBANG);
        CetakGarisPemisah('-', 82);
        Console.WriteLine("Identitas Mahasiswa  :");
        Console.WriteLine("Nama          : " + namaMahasiswa);
        Console.WriteLine("NPM           : " + npmMahasiswa);
        Console.WriteLine("Kelas         : " + kelasMahasiswa);
        Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
        CetakGarisPemisah('-', 82);
    }

    public void TampilkanFooterProgram()
    {
        CetakGarisPemisah('=', 82);
        Console.WriteLine("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        Console.WriteLine("         Program Kasir 3e10 Selesai Dieksekusi dengan Bersih & Tertib.");
        Console.WriteLine("Pengembang : " + NAMA_PENGEMBANG);
        Console.WriteLine($"Mahasiswa  : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}");
        Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
        CetakGarisPemisah('=', 82);
    }

    public void TampilkanDetailKatalog()
    {
        Console.WriteLine("\nINSPEKSI DETAIL KATALOG DARI REPOSITORY VIA CETAKABLE & DISKONABLE:");
        CetakGarisPemisah('-', 82);
        foreach (var b in this.etalase)
        {
            CetakDokumenCetakable(b);
            Console.WriteLine("Ringkasan Cetak : " + b.FormatTeksCetak());
            CetakGarisPemisah('-', 82);
        }
        Console.WriteLine("[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp "
            + Barang.FormatRupiah(HitungTotalPotensiDiskonEtalase()));
    }

    public void TampilkanDaftarPelanggan()
    {
        Console.WriteLine("\nDAFTAR PELANGGAN TERDAFTAR (TERMUAT DARI REPOSITORY):");
        CetakGarisPemisah('-', 69);
        Console.WriteLine("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
        CetakGarisPemisah('-', 69);
        for (int i = 0; i < this.daftarPelanggan.Count; i++)
        {
            Console.Write(string.Format(CultureInfo.InvariantCulture, "| {0,2} ", i + 1));
            CetakDokumenCetakable(this.daftarPelanggan[i]);
        }
        CetakGarisPemisah('-', 69);
    }

    public void TampilkanTabelEtalase()
    {
        Console.WriteLine("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
        CetakGarisPemisah('-', 118);
        Console.WriteLine("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |");
        CetakGarisPemisah('-', 118);
        for (int i = 0; i < this.etalase.Count; i++)
        {
            this.etalase[i].TampilkanBaris(i + 1);
        }
        CetakGarisPemisah('-', 118);
    }

    private Pelanggan PilihPelanggan()
    {
        while (true)
        {
            TampilkanDaftarPelanggan();
            Console.Write($"Pilih Nomor Pelanggan (1-{this.daftarPelanggan.Count}): ");
            int status = BacaBilanganBulat(out int pilihan);
            if (status == InputEof) return null;
            if (status == InputInvalid || pilihan < 1 || pilihan > this.daftarPelanggan.Count)
            {
                Console.WriteLine($"[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-{this.daftarPelanggan.Count}.");
                continue;
            }
            return this.daftarPelanggan[pilihan - 1];
        }
    }

    private bool TambahKeTransaksiDenganGuard(Transaksi trx, Barang target, int qty, string prefixOk)
    {
        if (!target.IsLayakJual())
        {
            Console.WriteLine($"[GALAT] Produk [{target.GetNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!");
            return false;
        }
        if (!trx.TambahItem(target, qty))
        {
            Console.WriteLine($"[GALAT] Stok tidak mencukupi! Sisa stok [{target.GetNama()}] adalah {target.GetStok()}.");
            return false;
        }
        Console.WriteLine($"[OK] {prefixOk}{qty} unit [{target.GetNama()}] @ Rp {Barang.FormatRupiah(target.HitungHargaJual())} berhasil dimasukkan ke keranjang belanja.");
        return true;
    }

    private bool TanganiModeCepatSatuUnit(Transaksi trx)
    {
        Console.Write($"Pilih Nomor Barang Cepat 1 Unit (1-{this.etalase.Count}): ");
        int status = BacaBilanganBulat(out int pilihan);
        if (status == InputEof) return false;
        if (status == InputInvalid || pilihan < 1 || pilihan > this.etalase.Count)
        {
            Console.WriteLine($"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {this.etalase.Count}.");
            return true;
        }
        var target = this.etalase[pilihan - 1];
        TambahKeTransaksiDenganGuard(trx, target, 1, "(Cepat 1 Unit) ");
        return true;
    }

    private bool TanganiModeScanSku(Transaksi trx)
    {
        Console.Write("Masukkan Kode SKU Barang (misal BRG09): ");
        string kodeSku = BacaTokenTeks();
        if (kodeSku == null) return false;
        var target = Transaksi.CariBarangByKode(kodeSku, this.etalase);
        if (target == null)
        {
            Console.WriteLine($"[GALAT] Kode barang '{kodeSku}' tidak ditemukan di etalase!");
            return true;
        }
        if (!target.IsLayakJual())
        {
            Console.WriteLine($"[GALAT] Produk [{target.GetNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!");
            return true;
        }
        Console.Write("Masukkan Kuantitas Beli: ");
        int statusQty = BacaBilanganBulat(out int qty);
        if (statusQty == InputEof) return false;
        if (statusQty == InputInvalid || qty <= 0)
        {
            Console.WriteLine("[GALAT] Kuantitas harus bilangan bulat positif!");
            return true;
        }
        TambahKeTransaksiDenganGuard(trx, target, qty, $"(Scan SKU {target.GetKode()}) ");
        return true;
    }

    private bool TanganiPemilihanStrategiPromo(Transaksi trx)
    {
        while (true)
        {
            Console.WriteLine();
            CetakGarisPemisah('-', 82);
            Console.WriteLine("PILIH STRATEGI PROMO TRANSAKSI:");
            for (int i = 0; i < this.daftarPromo.Count; i++)
            {
                StrategiPromo p = this.daftarPromo[i];
                Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                    "  {0}. {1,-19} - {2}",
                    i + 1, p.GetNamaPromo(), p.GetDeskripsiPromo()));
            }
            Console.Write($"Pilih Strategi Promo (1-{this.daftarPromo.Count}): ");
            int statusPromo = BacaBilanganBulat(out int pilihan);
            if (statusPromo == InputEof) return false;
            if (statusPromo == InputInvalid || pilihan < 1 || pilihan > this.daftarPromo.Count)
            {
                Console.WriteLine($"[GALAT] Pilihan promo tidak valid! Masukkan angka 1-{this.daftarPromo.Count}.");
                continue;
            }
            StrategiPromo dipilih = this.daftarPromo[pilihan - 1];
            int potongan = trx.TerapkanStrategiPromo(dipilih);
            Console.WriteLine($"[PROMO] {dipilih.GetNamaPromo()} diterapkan: -Rp {Barang.FormatRupiah(potongan)}. Total setelah promo: Rp {Barang.FormatRupiah(trx.HitungTotalSetelahPromo())}");
            return true;
        }
    }

    private bool TanganiRedeemPoinMember(Transaksi trx, Pelanggan pelangganDipilih)
    {
        if (!(pelangganDipilih is PelangganMember member))
        {
            return true;
        }
        if (member.GetPoin() < PelangganMember.MinRedeemPoin || trx.HitungTotalSetelahPromo() <= 0)
        {
            return true;
        }
        while (true)
        {
            Console.Write($"\n[REDEEM POIN] Saldo Anda {Barang.FormatRupiah(member.GetPoin())} poin (min {Barang.FormatRupiah(PelangganMember.MinRedeemPoin)} poin, 1 poin = Rp 1). Masukkan poin ditukar (0 = lewati): ");
            int statusRedeem = BacaBilanganBulat(out int jmlPoin);
            if (statusRedeem == InputEof) return false;
            if (statusRedeem == InputInvalid)
            {
                Console.WriteLine("[GALAT] Jumlah poin harus bilangan bulat!");
                continue;
            }
            if (jmlPoin == 0)
            {
                Console.WriteLine("[INFO] Penukaran poin dilewati.");
                return true;
            }
            if (jmlPoin < 0)
            {
                Console.WriteLine("[GALAT] Jumlah poin tidak boleh negatif!");
                continue;
            }
            if (jmlPoin < PelangganMember.MinRedeemPoin)
            {
                Console.WriteLine($"[GALAT] Penukaran poin minimal {Barang.FormatRupiah(PelangganMember.MinRedeemPoin)} poin!");
                continue;
            }
            if (jmlPoin > member.GetPoin())
            {
                Console.WriteLine($"[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: {Barang.FormatRupiah(member.GetPoin())} poin.");
                continue;
            }
            if (jmlPoin > trx.HitungTotalSetelahPromo())
            {
                Console.WriteLine($"[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp {Barang.FormatRupiah(trx.HitungTotalSetelahPromo())}!");
                continue;
            }
            int potongan = trx.TerapkanRedeemPoin(jmlPoin);
            Console.WriteLine($"[OK] Berhasil menukar {Barang.FormatRupiah(jmlPoin)} poin (-Rp {Barang.FormatRupiah(potongan)}). Total tagihan akhir: Rp {Barang.FormatRupiah(trx.HitungTotalAkhir())}");
            return true;
        }
    }

    public int ProsesSatuPelanggan(int noUrutTransaksi)
    {
        Console.WriteLine($"\n>>> MEMULAI TRANSAKSI KONSUMEN #{noUrutTransaksi} <<<");
        Pelanggan pelangganDipilih = PilihPelanggan();
        if (pelangganDipilih == null) return 0;
        Console.WriteLine("[INFO] Melayani: " + pelangganDipilih.FormatTeksCetak());

        var trx = new Transaksi(BuatNomorTransaksi(noUrutTransaksi), pelangganDipilih);

        while (true)
        {
            TampilkanTabelEtalase();
            Console.Write($"Pilih Nomor Barang (1-{this.etalase.Count}), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ");
            int statusPilihan = BacaBilanganBulat(out int pilihan);
            if (statusPilihan == InputEof) return 0;
            if (statusPilihan == InputInvalid)
            {
                Console.WriteLine("[GALAT] Pilihan tidak valid! Masukkan angka bulat.");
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
            if (pilihan == 9)
            {
                if (!TanganiModeCepatSatuUnit(trx)) return 0;
                continue;
            }
            if (pilihan == 8)
            {
                if (!TanganiModeScanSku(trx)) return 0;
                continue;
            }
            if (pilihan < 1 || pilihan > this.etalase.Count)
            {
                Console.WriteLine($"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {this.etalase.Count}.");
                continue;
            }
            var target = this.etalase[pilihan - 1];
            if (!target.IsLayakJual())
            {
                Console.WriteLine($"[GALAT] Produk [{target.GetNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!");
                continue;
            }
            Console.Write($"Masukkan Kuantitas Beli untuk [{target.GetNama()}]: ");
            int statusQty = BacaBilanganBulat(out int qty);
            if (statusQty == InputEof) return 0;
            if (statusQty == InputInvalid || qty <= 0)
            {
                Console.WriteLine("[GALAT] Kuantitas harus bilangan bulat positif!");
                continue;
            }
            TambahKeTransaksiDenganGuard(trx, target, qty, "");
        }

        trx.CetakRingkasanKeranjang();

        if (!TanganiPemilihanStrategiPromo(trx))
        {
            return 0;
        }

        if (!TanganiRedeemPoinMember(trx, pelangganDipilih))
        {
            return 0;
        }

        while (true)
        {
            Console.Write("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            int statusBayar = BacaBilanganBulat(out int bayar);
            if (statusBayar == InputEof) return 0;
            if (statusBayar == InputInvalid)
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
            if (trx.IsPembayaranCukup()) break;
            int kekurangan = trx.HitungTotalAkhir() - trx.GetUangBayar();
            Console.WriteLine($"[PERINGATAN] Uang kurang sebesar Rp {Barang.FormatRupiah(kekurangan)}! Silakan bayar pas atau lebih.");
        }

        trx.ProsesPelunasan();
        // Save phase: sinkronkan mutasi stok & saldo poin ke CSV segera setelah transaksi lunas.
        this.barangRepo.SimpanSemua(this.etalase);
        this.pelangganRepo.SimpanSemua(this.daftarPelanggan);
        this.riwayatTransaksi.Add(trx);
        CetakDokumenCetakable(trx);
        Console.WriteLine("[PERSISTENCE] Katalog & saldo pelanggan berhasil disinkronkan ke disk (CSV).");
        trx.EksporNotaBerkas("struk_" + trx.GetNoTransaksi() + ".txt");

        return trx.HitungTotalAkhir();
    }

    public void TampilkanRekapitulasiShift()
    {
        Console.WriteLine();
        CetakGarisPemisah('=', 82);
        Console.WriteLine("   LAPORAN REKAPITULASI SHIFT KASIR & STATUS PERSISTENSI REPOSITORY");
        CetakGarisPemisah('=', 82);
        Console.WriteLine($"Total Pelanggan Terlayani : {this.totalPelangganTerlayani} Orang");
        Console.WriteLine($"Total Omset Penjualan     : Rp {Barang.FormatRupiah(this.totalOmsetShift)}");

        Console.WriteLine("\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):");
        int totalDiskonShift = 0;
        foreach (var t in this.riwayatTransaksi)
        {
            Console.WriteLine(" - " + t.FormatTeksCetak());
            totalDiskonShift += t.HitungNominalDiskon();
        }
        Console.WriteLine($"Total Diskon Transaksi Shift   : Rp {Barang.FormatRupiah(totalDiskonShift)}");
        Console.WriteLine($"Potensi Diskon Unit Etalase    : Rp {Barang.FormatRupiah(HitungTotalPotensiDiskonEtalase())}");

        Console.WriteLine("\nSTATUS SISA STOK PADA OBJEK ETALASE (TERSIMPAN DI CSV):");
        CetakGarisPemisah('-', 95);
        Console.WriteLine("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |");
        CetakGarisPemisah('-', 95);
        for (int i = 0; i < this.etalase.Count; i++)
        {
            var b = this.etalase[i];
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                "| {0,2} | {1,-6} | {2,-44} | {3,-18} | {4,9} |",
                i + 1, b.GetKode(), b.GetNama(), b.GetKategori(), b.GetStok()));
        }
        CetakGarisPemisah('-', 95);
        TampilkanDaftarPelanggan();
    }

    public void JalankanShift()
    {
        TampilkanHeaderProgram();
        TampilkanDetailKatalog();
        do
        {
            this.totalPelangganTerlayani++;
            this.totalOmsetShift += ProsesSatuPelanggan(this.totalPelangganTerlayani);
        } while (KonfirmasiLanjutSesi());
        TampilkanRekapitulasiShift();
        TampilkanFooterProgram();
    }
}

class Program_Kasir_3e10
{
    static void Main(string[] args)
    {
        BarangRepository barangRepo = new CsvBarangRepository("katalog_3e10.csv");
        PelangganRepository pelangganRepo = new CsvPelangganRepository("pelanggan_3e10.csv");
        Kasir kasir = new Kasir("TRX261201-", barangRepo, pelangganRepo);
        kasir.JalankanShift();
    }
}
#endregion

#region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3e10 C#
 * ============================================================================
 * 1. Mengapa Memisahkan Repository dari Entity & Controller (Separation of Concerns):
 *    - Class `Barang` dan `Pelanggan` berfokus penuh pada aturan bisnis domain
 *      (diskon kadaluarsa, kondisi kemasan, akumulasi & redeem poin).
 *    - Class `Kasir` berfokus mengatur alur transaksi konsumen.
 *    - Detail baca/tulis berkas CSV diisolasi di `CsvBarangRepository` dan
 *      `CsvPelangganRepository` agar pergantian media penyimpanan tidak
 *      merusak kode bisnis utama.
 *
 * 2. Dependency Injection (DI) & Loose Coupling pada `Kasir`:
 *    - `Kasir` menerima parameter bertipe interface `BarangRepository` dan
 *      `PelangganRepository` melalui konstruktornya.
 *    - Dengan cara ini, `Kasir` mudah diuji dengan repositori tiruan atau
 *      diganti dari CSV ke SQLite tanpa mengubah satu baris pun alur kasir.
 *
 * 3. Rekonstruksi Polimorfis (Polymorphic Hydration) & UTF-8 Tanpa BOM:
 *    - Karena `Barang` dan `Pelanggan` bertipe `abstract`, `MuatSemua()` wajib
 *      membaca kolom penanda subclass (`BarangKonsumsi` vs `BarangRumahTangga`,
 *      `Member` vs `Reguler`) untuk membangun instance konkret yang tepat.
 *    - Berkas CSV wajib ditulis dengan `new UTF8Encoding(false)` agar tidak
 *      memiliki byte UTF-8 BOM (`0xEF 0xBB 0xBF`) pada awal kolom pertama.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai `new UTF8Encoding(true)` atau `Encoding.UTF8` default pada
 *      `StreamWriter` C# -> menghasilkan BOM yang merusak pembacaan kolom awal.
 *    - Lupa memanggil `SimpanSemua(...)` setelah `ProsesPelunasan()` sehingga
 *      mutasi stok & saldo poin hilang saat program ditutup.
 * ============================================================================
 */
#endregion
