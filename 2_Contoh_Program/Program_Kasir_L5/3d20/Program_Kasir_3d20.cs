#region HEADER & DOKUMENTASI VERSI 3d20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d20 (C#)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d20.cs
 * Versi Program : Versi 3d20 (Interface & Strategy Pattern: StrategiPromo)
 *
 * Deskripsi & Evolusi dari Versi 3d10 ke Versi 3d20:
 * Melanjutkan fondasi `abstract class Barang` dan `abstract class Pelanggan`
 * dari Versi 3d10, Versi 3d20 memperkenalkan `interface` dan *Strategy Pattern*:
 * 1. Kontrak `interface StrategiPromo`:
 *    - Mendefinisikan kontrak perilaku murni tanpa state field:
 *      `GetNamaPromo()`, `GetDeskripsiPromo()`, dan
 *      `HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)`.
 * 2. Empat Implementasi Strategi Konkret (`: StrategiPromo`):
 *    - `PromoNormal`      : Potongan Rp 0 (harga normal setelah diskon kondisi).
 *    - `PromoJumatBerkah` : Diskon ekstra 10% khusus item kategori "Sembako"
 *                           atau "Minuman" jika total tagihan >= Rp 30.000.
 *    - `PromoHariRaya`    : Potongan langsung Rp 10.000 jika total >= Rp 75.000.
 *    - `PromoBundling`    : Potongan Rp 2.500 per kelipatan 3 unit SKU yang sama.
 * 3. Open-Closed Principle (OCP) pada `Transaksi` & `Kasir`:
 *    - `Transaksi` memegang referensi `StrategiPromo` yang dapat ditukar saat
 *      runtime lewat `TerapkanStrategiPromo(StrategiPromo)` sebelum redeem poin.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, LAYAK)
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, Minuman, DISKON 20%)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, DISKON 15%)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Komparasi Singkat dengan C++ (Acuan Dasar):
 * - C# menggunakan kata kunci `interface` dan tanda `:` (`class PromoNormal : StrategiPromo`),
 *   sedangkan C++ menggunakan *pure virtual class* dan pewarisan `: public StrategiPromo`.
 * - Method implementasi di C# cukup ditulis `public` tanpa `override` (berbeda
 *   dari pewarisan kelas `abstract class` yang wajib memakai kata kunci `override`).
 *
 * Standar Penamaan Internasional (.NET Guidelines Microsoft):
 * - Interface / Class / Method : PascalCase (`StrategiPromo`, `PromoNormal`, `HitungPotonganPromo`)
 * - Field protected/private & parameter : camelCase (`strategiPromo`, `potonganPromo`)
 * - Konstanta : PascalCase publik (`MinBelanjaJumat`) atau UPPER_SNAKE_CASE internal
 * ============================================================================
 */
#endregion

// === MULAI LOGIKA PROGRAM UTAMA ===

using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Text;

#region KONTRAK INTERFACE & IMPLEMENTASI STRATEGY PATTERN (STRATEGIPROMO)
// ============================================================================
// KONTRAK INTERFACE & IMPLEMENTASI STRATEGY PATTERN (STRATEGIPROMO)
// ============================================================================

// Di C#, `interface` adalah kontrak perilaku murni (padanan dari pure virtual
// class di C++ seperti `class StrategiPromo { public: virtual ... = 0; };`).
interface StrategiPromo
{
    string GetNamaPromo();

    string GetDeskripsiPromo();

    int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan);
}

// Implementasi interface di C# memakai operator `:` (sama seperti pewarisan class),
// namun setiap method kontrak diimplementasikan sebagai `public` tanpa `override`.
class PromoNormal : StrategiPromo
{
    public string GetNamaPromo() => "Tanpa Promo";

    public string GetDeskripsiPromo() => "Harga normal setelah diskon kondisi produk";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) => 0;
}

class PromoJumatBerkah : StrategiPromo
{
    public const int MinBelanjaJumat = 30000;
    public const int PersenDiskon = 10;

    public string GetNamaPromo() => "Promo Jumat Berkah";

    public string GetDeskripsiPromo() => "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)
    {
        if (daftarItem == null || totalTagihan < MinBelanjaJumat)
        {
            return 0;
        }
        int subtotalEligible = 0;
        foreach (var item in daftarItem)
        {
            Barang barang = item.GetBarang();
            if (barang == null)
            {
                continue;
            }
            // Gunakan StringComparison.OrdinalIgnoreCase agar perbandingan kategori aman lintas huruf besar/kecil.
            string kategori = barang.GetKategori();
            if (string.Equals(kategori, "Sembako", StringComparison.OrdinalIgnoreCase)
                || string.Equals(kategori, "Minuman", StringComparison.OrdinalIgnoreCase))
            {
                subtotalEligible += item.HitungSubtotal();
            }
        }
        int potongan = (subtotalEligible * PersenDiskon) / 100;
        return Math.Min(totalTagihan, Math.Max(0, potongan));
    }
}

class PromoHariRaya : StrategiPromo
{
    public const int MinBelanjaHariRaya = 75000;
    public const int PotonganTetap = 10000;

    public string GetNamaPromo() => "Promo Hari Raya";

    public string GetDeskripsiPromo() => "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)
    {
        if (totalTagihan < MinBelanjaHariRaya)
        {
            return 0;
        }
        return Math.Min(totalTagihan, PotonganTetap);
    }
}

class PromoBundling : StrategiPromo
{
    public const int KelipatanUnit = 3;
    public const int PotonganPerPaket = 2500;

    public string GetNamaPromo() => "Promo Bundling";

    public string GetDeskripsiPromo() => "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama";

    public int HitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)
    {
        if (daftarItem == null || totalTagihan <= 0)
        {
            return 0;
        }
        // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
        var qtyPerSku = new Dictionary<string, int>(StringComparer.OrdinalIgnoreCase);
        foreach (var item in daftarItem)
        {
            Barang barang = item.GetBarang();
            if (barang == null)
            {
                continue;
            }
            string kode = barang.GetKode().ToUpperInvariant();
            if (qtyPerSku.TryGetValue(kode, out int currentQty))
            {
                qtyPerSku[kode] = currentQty + item.GetKuantitas();
            }
            else
            {
                qtyPerSku[kode] = item.GetKuantitas();
            }
        }
        int totalPotongan = 0;
        foreach (int qty in qtyPerSku.Values)
        {
            if (qty >= KelipatanUnit)
            {
                totalPotongan += (qty / KelipatanUnit) * PotonganPerPaket;
            }
        }
        return Math.Min(totalTagihan, Math.Max(0, totalPotongan));
    }
}
#endregion

#region HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA
// ============================================================================
// HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA
// ============================================================================

// Dipertahankan dari Versi 3d10: `abstract class` mencegah `new Barang(...)` langsung.
abstract class Barang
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

    // Kontrak abstract method wajib diimplementasikan oleh setiap subclass konkret.
    public abstract bool IsLayakJual();

    public abstract int HitungHargaJual();

    public abstract string GetLabelStatusJual();

    public abstract string GetJenisSubclass();

    public abstract string GetInfoKhusus();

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
        Console.WriteLine($"Kategori        : {this.kategori}");
        Console.WriteLine($"Harga Normal    : Rp {FormatRupiah(this.harga)} | Harga Jual: Rp {FormatRupiah(HitungHargaJual())} | Stok: {this.stok}");
        Console.WriteLine($"Tgl. Kadaluarsa : {this.tanggalKadaluarsa} | Status Jual: {GetLabelStatusJual()}");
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
        Console.WriteLine($"Kategori        : {this.kategori}");
        Console.WriteLine($"Harga Normal    : Rp {FormatRupiah(this.harga)} | Harga Jual: Rp {FormatRupiah(HitungHargaJual())} | Stok: {this.stok}");
        Console.WriteLine($"Kondisi Kemasan : {this.kondisiKemasan} | Status Jual: {GetLabelStatusJual()}");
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
#endregion

#region HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================
// HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

abstract class Pelanggan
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

    public virtual string GetRingkasanStatus() =>
        $"{this.namaPelanggan} [{GetJenisPelanggan()}]";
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

    public override int HitungPoinBaru(int totalBelanja) =>
        Math.Max(0, totalBelanja) / RupiahPerPoin;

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
#endregion

#region ITEMBELANJA & TRANSAKSI (LOOSE COUPLING DENGAN STRATEGIPROMO)
// ============================================================================
// ITEMBELANJA & TRANSAKSI (LOOSE COUPLING DENGAN STRATEGIPROMO)
// ============================================================================

class ItemBelanja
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

    public void TampilkanBarisItem(int noUrut)
    {
        if (this.barang == null) return;
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "{0}. {1,-42} x {2,3} @ Rp {3,7} = Rp {4,9}",
            noUrut,
            this.barang.GetNama(),
            this.kuantitas,
            Barang.FormatRupiah(this.barang.HitungHargaJual()),
            Barang.FormatRupiah(HitungSubtotal())));
    }
}

class Transaksi
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM = "Versi 3d20";
    private const string namaMahasiswa = "Budi Santoso";
    private const string npmMahasiswa = "22081010099";
    private const string kelasMahasiswa = "IF-26-PBO";

    private readonly string noTransaksi;
    private readonly Pelanggan pelanggan;
    private readonly List<ItemBelanja> daftarItem;
    // Transaksi bergantung pada kontrak interface StrategiPromo (Loose Coupling), bukan class konkretnya.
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
            "Strategi Promo        : " + this.strategiPromo.GetNamaPromo()
        };
        if (this.potonganPromo > 0)
        {
            baris.Add("Potongan Promo        : -Rp " + Barang.FormatRupiah(this.potonganPromo));
            baris.Add("Total Setelah Promo   : Rp " + Barang.FormatRupiah(HitungTotalSetelahPromo()));
        }
        else
        {
            baris.Add("Potongan Promo        : Rp 0");
        }
        if (this.poinDitukar > 0)
        {
            baris.Add("Redeem Poin (" + this.poinDitukar + " pt) : -Rp " + Barang.FormatRupiah(this.potonganPoin));
        }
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
    public StrategiPromo GetStrategiPromo() => this.strategiPromo;
    public int GetPotonganPromo() => this.potonganPromo;
    public int GetUangBayar() => this.uangBayar;
    public int GetPoinDitukar() => this.poinDitukar;
    public int GetPotonganPoin() => this.potonganPoin;

    public void SetUangBayar(int nominal) => this.uangBayar = nominal >= 0 ? nominal : 0;
    public bool IsKeranjangKosong() => this.daftarItem.Count == 0;

    public int HitungQtyDiKeranjang(Barang barang)
    {
        int total = 0;
        foreach (var item in this.daftarItem)
        {
            if (ReferenceEquals(item.GetBarang(), barang))
            {
                total += item.GetKuantitas();
            }
        }
        return total;
    }

    public bool TambahItem(Barang barang, int kuantitas)
    {
        if (barang == null || kuantitas <= 0) return false;
        if (!barang.IsLayakJual()) return false;
        int totalQtyBarangIni = kuantitas + HitungQtyDiKeranjang(barang);
        if (!barang.IsStokCukup(totalQtyBarangIni)) return false;
        this.daftarItem.Add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public bool TambahItem(Barang barang) => TambahItem(barang, 1);

    public bool TambahItem(string kodeBarang, int kuantitas, List<Barang> etalase)
    {
        Barang target = CariBarangByKode(kodeBarang, etalase);
        if (target == null) return false;
        return TambahItem(target, kuantitas);
    }

    public int HitungTotalTagihan()
    {
        int total = 0;
        foreach (var item in this.daftarItem) total += item.HitungSubtotal();
        return total;
    }

    // Dynamic dispatch ke implementasi StrategiPromo yang dipilih saat runtime.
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

    public bool IsPembayaranCukup() => this.daftarItem.Count > 0 && this.uangBayar >= HitungTotalAkhir();

    public int HitungKembalian()
    {
        int totalAkhir = HitungTotalAkhir();
        return this.uangBayar >= totalAkhir ? this.uangBayar - totalAkhir : 0;
    }

    public void ProsesPelunasan()
    {
        if (!IsPembayaranCukup()) return;
        foreach (var item in this.daftarItem)
        {
            item.GetBarang()?.KurangiStok(item.GetKuantitas());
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
        for (int i = 0; i < this.daftarItem.Count; i++) this.daftarItem[i].TampilkanBarisItem(i + 1);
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
        foreach (var baris in BuatRingkasanPembayaran()) Console.WriteLine(baris);
        Console.WriteLine(new string('=', 82));
    }

    public void EksporNotaBerkas(string namaBerkas)
    {
        try
        {
            var sb = new StringBuilder();
            sb.Append("==================================================================================\n");
            sb.Append("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n");
            sb.Append("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n");
            sb.Append("==================================================================================\n");
            sb.Append("No. Transaksi         : " + this.noTransaksi + "\n");
            sb.Append("Waktu Transaksi       : 01/12/2026 11:00 WIB\n");
            sb.Append("Kasir / Engine        : PBO " + VERSI_PROGRAM
                + " (Interface & Strategy Pattern: StrategiPromo)\n");
            sb.Append($"Identitas             : {NAMA_PENGEMBANG} | {namaMahasiswa} ({npmMahasiswa} / {kelasMahasiswa})\n");
            sb.Append("----------------------------------------------------------------------------------\n");
            sb.Append(string.Format(CultureInfo.InvariantCulture, "{0,-44}| {1,3} | {2,-12} | {3,-13}\n",
                "Nama Barang", "Qty", "Harga", "Subtotal"));
            sb.Append("----------------------------------------------------------------------------------\n");
            foreach (var item in this.daftarItem)
            {
                var b = item.GetBarang();
                if (b == null) continue;
                sb.Append(string.Format(CultureInfo.InvariantCulture, "{0,-44}| {1,3} | Rp {2,9} | Rp {3,10}\n",
                    b.GetNama(),
                    item.GetKuantitas(),
                    Barang.FormatRupiah(b.HitungHargaJual()),
                    Barang.FormatRupiah(item.HitungSubtotal())));
                sb.Append("   " + b.GetInfoKhusus() + "\n");
            }
            sb.Append("----------------------------------------------------------------------------------\n");
            foreach (var baris in BuatRingkasanPembayaran()) sb.Append(baris + "\n");
            sb.Append("==================================================================================\n");
            sb.Append("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n");
            sb.Append("                      Terima Kasih Atas Kunjungan Anda!\n");
            File.WriteAllText(namaBerkas, sb.ToString(), new UTF8Encoding(false));
            Console.WriteLine($"[INFO] Nota resmi berhasil diekspor ke '{namaBerkas}'");
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menulis nota ke berkas '{namaBerkas}'.");
        }
    }
}
#endregion

#region KASIR CONTROLLER & ENTRY POINT
// ============================================================================
// KASIR CONTROLLER
// ============================================================================

class Kasir
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM = "Versi 3d20";
    private const string namaMahasiswa = "Budi Santoso";
    private const string npmMahasiswa = "22081010099";
    private const string kelasMahasiswa = "IF-26-PBO";

    private const int InputValid = 1;
    private const int InputInvalid = 0;
    private const int InputEof = -1;

    private readonly string prefixTransaksi;
    private readonly List<Barang> etalase;
    private readonly List<Pelanggan> daftarPelanggan;
    private readonly List<StrategiPromo> daftarStrategiPromo;
    private readonly Queue<string> antrianToken;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;

    public Kasir(string prefixTransaksi)
    {
        this.prefixTransaksi = prefixTransaksi;
        this.etalase = new List<Barang>();
        this.daftarPelanggan = new List<Pelanggan>();
        this.daftarStrategiPromo = new List<StrategiPromo>();
        this.antrianToken = new Queue<string>();
        InisialisasiKatalog();
        InisialisasiPelanggan();
        InisialisasiStrategiPromo();
    }

    // 4 produk baseline Versi 3d20: LAYAK, DISKON 20% (Minuman), DISKON 15%, & TIDAK LAYAK
    private void InisialisasiKatalog()
    {
        this.etalase.Clear();
        this.etalase.Add(new BarangKonsumsi("BRG13", "Kecap Manis Botol 600 ml",
            "Bumbu Dapur", 21000, 30, "20-10-2027"));
        this.etalase.Add(new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g",
            "Minuman", 18000, 30, "10-12-2026"));
        this.etalase.Add(new BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g",
            "Perlengkapan Mandi", 13500, 40, "RUSAK_RINGAN"));
        this.etalase.Add(new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g",
            "Makanan Cepat Saji", 3500, 100, "01-11-2026"));
    }

    private void InisialisasiPelanggan()
    {
        this.daftarPelanggan.Clear();
        this.daftarPelanggan.Add(new PelangganReguler("PLG-01", "Ibu Sari"));
        this.daftarPelanggan.Add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        this.daftarPelanggan.Add(new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"));
    }

    // Daftar strategi promo disimpan polimorfik dalam List<StrategiPromo>.
    private void InisialisasiStrategiPromo()
    {
        this.daftarStrategiPromo.Clear();
        this.daftarStrategiPromo.Add(new PromoNormal());
        this.daftarStrategiPromo.Add(new PromoJumatBerkah());
        this.daftarStrategiPromo.Add(new PromoHariRaya());
        this.daftarStrategiPromo.Add(new PromoBundling());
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
        Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3D20)");
        Console.WriteLine("        PBO ENGINE: INTERFACE & STRATEGY PATTERN (STRATEGI PROMO)");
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
        Console.WriteLine("         Program Kasir 3d20 Selesai Dieksekusi dengan Bersih & Tertib.");
        Console.WriteLine("Pengembang : " + NAMA_PENGEMBANG);
        Console.WriteLine($"Mahasiswa  : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}");
        Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
        CetakGarisPemisah('=', 82);
    }

    public void TampilkanDetailKatalog()
    {
        Console.WriteLine("\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):");
        CetakGarisPemisah('-', 82);
        foreach (var b in this.etalase)
        {
            b.TampilkanDetail();
            CetakGarisPemisah('-', 82);
        }
    }

    public void TampilkanDaftarPelanggan()
    {
        Console.WriteLine("\nDAFTAR PELANGGAN TERDAFTAR:");
        CetakGarisPemisah('-', 69);
        Console.WriteLine("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
        CetakGarisPemisah('-', 69);
        for (int i = 0; i < this.daftarPelanggan.Count; i++)
        {
            Console.Write(string.Format(CultureInfo.InvariantCulture, "| {0,2} ", i + 1));
            this.daftarPelanggan[i].TampilkanInfo();
        }
        CetakGarisPemisah('-', 69);
    }

    public void TampilkanTabelEtalase()
    {
        Console.WriteLine("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
        CetakGarisPemisah('-', 118);
        Console.WriteLine("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |");
        CetakGarisPemisah('-', 118);
        for (int i = 0; i < this.etalase.Count; i++) this.etalase[i].TampilkanBaris(i + 1);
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
        if (!target.IsLayakJual())
        {
            Console.WriteLine($"[GALAT] Produk [{target.GetNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!");
            return true;
        }
        if (!trx.TambahItem(target))
        {
            Console.WriteLine($"[GALAT] Stok tidak mencukupi! Sisa stok [{target.GetNama()}] adalah {target.GetStok()}.");
            return true;
        }
        Console.WriteLine($"[OK] (Overload 1 Unit) 1 unit [{target.GetNama()}] @ Rp {Barang.FormatRupiah(target.HitungHargaJual())} berhasil dimasukkan ke keranjang belanja.");
        return true;
    }

    private bool TanganiModeScanSku(Transaksi trx)
    {
        Console.Write("Masukkan Kode SKU Barang (misal BRG13): ");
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
        if (!trx.TambahItem(kodeSku, qty, this.etalase))
        {
            Console.WriteLine($"[GALAT] Stok tidak mencukupi! Sisa stok [{target.GetNama()}] adalah {target.GetStok()}.");
            return true;
        }
        Console.WriteLine($"[OK] (Overload Scan SKU {target.GetKode()}) {qty} unit [{target.GetNama()}] @ Rp {Barang.FormatRupiah(target.HitungHargaJual())} berhasil dimasukkan ke keranjang belanja.");
        return true;
    }

    // Menampilkan menu strategi promo dan memvalidasi pilihan 1..daftarStrategiPromo.Count.
    private bool TanganiPilihStrategiPromo(Transaksi trx)
    {
        int jumlahPromo = this.daftarStrategiPromo.Count;
        while (true)
        {
            Console.WriteLine();
            CetakGarisPemisah('-', 82);
            Console.WriteLine("PILIH STRATEGI PROMO TRANSAKSI:");
            for (int i = 0; i < jumlahPromo; i++)
            {
                StrategiPromo strategi = this.daftarStrategiPromo[i];
                Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                    "  {0}. {1,-18} - {2}",
                    i + 1, strategi.GetNamaPromo(), strategi.GetDeskripsiPromo()));
            }
            Console.Write($"Pilih Strategi Promo (1-{jumlahPromo}): ");
            int status = BacaBilanganBulat(out int pilihan);
            if (status == InputEof) return false;
            if (status == InputInvalid)
            {
                Console.WriteLine("[GALAT] Pilihan promo harus berupa angka bulat!");
                continue;
            }
            if (pilihan < 1 || pilihan > jumlahPromo)
            {
                Console.WriteLine($"[GALAT] Pilihan promo tidak valid! Masukkan angka 1-{jumlahPromo}.");
                continue;
            }
            StrategiPromo dipilih = this.daftarStrategiPromo[pilihan - 1];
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
        if (member.GetPoin() < PelangganMember.MinRedeemPoin)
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
                Console.WriteLine($"[GALAT] Poin ditukar tidak boleh melebihi total setelah promo Rp {Barang.FormatRupiah(trx.HitungTotalSetelahPromo())}!");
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
        Console.WriteLine("[INFO] Melayani: " + pelangganDipilih.GetRingkasanStatus());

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

        if (!TanganiPilihStrategiPromo(trx))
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
        trx.CetakStruk();
        trx.EksporNotaBerkas("struk_" + trx.GetNoTransaksi() + ".txt");
        return trx.HitungTotalAkhir();
    }

    public void TampilkanRekapitulasiShift()
    {
        Console.WriteLine();
        CetakGarisPemisah('=', 82);
        Console.WriteLine("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN");
        CetakGarisPemisah('=', 82);
        Console.WriteLine($"Total Pelanggan Terlayani : {this.totalPelangganTerlayani} Orang");
        Console.WriteLine($"Total Omset Penjualan     : Rp {Barang.FormatRupiah(this.totalOmsetShift)}");
        Console.WriteLine("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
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

class Program_Kasir_3d20
{
    static void Main(string[] args)
    {
        Kasir kasir = new Kasir("TRX261201-");
        kasir.JalankanShift();
    }
}
#endregion

#region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program (Versi 3d20):
 *    a. `Kasir` menginisialisasi 4 produk baseline (`BRG13`, `BRG06`, `BRG17`,
 *       `BRG12`), 3 pelanggan, serta daftar 4 objek `StrategiPromo`.
 *    b. Pada setiap sesi transaksi: kasir memilih pelanggan, mengisi keranjang
 *       belanja (via nomor urut, mode cepat 1 unit `[9]`, atau scan SKU `[8]`),
 *       lalu memilih strategi promo (`[1]-[4]`) setelah checkout item (`0`).
 *    c. `Transaksi.TerapkanStrategiPromo(...)` memanggil method kontrak
 *       `HitungPotonganPromo(daftarItem, totalTagihan)` secara polimorfik.
 *    d. Jika pelanggan adalah `PelangganMember` dengan saldo >= 1.000 poin,
 *       redeem poin divalidasi maksimal sebesar `HitungTotalSetelahPromo()`.
 *    e. Pelunasan mengurangi stok, menambah poin member dari `HitungTotalAkhir()`,
 *       mencetak struk ke terminal, dan mengekspor nota resmi `struk_*.txt`.
 *
 * 2. Catatan Teknis & Pembeda Bahasa (`interface` C# vs C++):
 *    - Di C#, `interface` dideklarasikan khusus dengan kata kunci `interface`
 *      dan diimplementasikan memakai operator `:` (`class PromoNormal : StrategiPromo`).
 *      Method implementasinya tidak memakai kata kunci `override`.
 *    - Di C++, tidak ada kata kunci `interface` terpisah; pengembang memakai
 *      *pure virtual class* (semua method `virtual ... = 0;`) lalu mewarisinya
 *      dengan `: public StrategiPromo`.
 *    - *Strategy Pattern & Open-Closed Principle (OCP)*: `Transaksi` tidak
 *      perlu diubah setiap kali ada event promo baru, karena `Transaksi` hanya
 *      bergantung pada abstraksi `StrategiPromo` (*Loose Coupling*).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai kata kunci `override` pada method yang mengimplementasikan
 *      `interface` di C# -> memicu error kompilasi CS0115 karena kontrak
 *      `interface` di C# diimplementasikan tanpa `override` (berbeda dari `abstract class`).
 *    - Membandingkan string kategori dengan `==` tanpa memperhatikan huruf besar/kecil
 *      -> gunakan `string.Equals(..., StringComparison.OrdinalIgnoreCase)`.
 *    - Membiarkan potongan promo melebihi `totalTagihan` atau mengizinkan
 *      redeem poin melebihi `HitungTotalSetelahPromo()` sehingga total negatif.
 * ============================================================================
 */
#endregion
