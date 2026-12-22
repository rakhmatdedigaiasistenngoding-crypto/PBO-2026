#region HEADER & DOKUMENTASI VERSI 3f20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f20 (C#)
 * ============================================================================
 * Nama Program  : Program_Kasir_3f20.cs
 * Versi Program : Versi 3f20 (Robust Exception Handling: Custom Exception Hierarchy)
 *
 * Deskripsi & Evolusi dari Versi 3f10 ke Versi 3f20:
 * Pada Versi 3e20 dan 3f10, kita sudah memisahkan persistensi ke Repository/DAO
 * CSV serta melindungi input angka dan pembacaan berkas memakai try-catch-finally
 * standar. Namun pesan galat bawaan bahasa belum memahami aturan bisnis toko
 * ritel: ketika stok kurang, barang kedaluwarsa, poin kurang, atau uang bayar
 * kurang, metode bisnis sebelumnya hanya mengembalikan boolean false atau 0
 * tanpa konteks angka yang terstruktur.
 * Pada Versi 3f20, kita membangun Hierarki Custom Exception Domain Kasir:
 * 1. Induk Hierarki:
 *    - `class KasirException : Exception` (Induk exception khusus domain)
 * 2. 4 Subclass Konkret Pembawa Konteks Domain:
 *    - `StokTidakCukupException`        (kodeBarang, diminta, stokTersedia)
 *    - `BarangTidakLayakJualException`  (kodeBarang, statusKelayakan)
 *    - `PoinTidakCukupException`        (poinDiminta, saldoTersedia)
 *    - `PembayaranKurangException`      (tagihanAkhir, uangDibayar, GetKekurangan())
 * 3. Kontrak `throw` di Lapisan Domain (Model) vs Multi-Catch di `Kasir`:
 *    - `Transaksi.TambahItem(...)` melempar `StokTidakCukupException` / `BarangTidakLayakJualException`
 *    - `PelangganMember.RedeemPoin(...)` melempar `PoinTidakCukupException`
 *    - `Transaksi.ProsesPelunasan(int)` melempar `PembayaranKurangException`
 *    - Controller `Kasir` menangkap masing-masing exception secara spesifik lalu
 *      mencetak format konsisten `[GALAT-<NamaException>] <pesan>`.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, DISKON 20%)
 *    - BRG15 : Sabun Mandi Batang 85 g (BarangRumahTangga, DISKON 15%)
 *    - BRG03 : Gula Pasir Kristal Putih 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - Bayangkan kamu lagi bayar QRIS di aplikasi m-banking atau pesan ojol.
 *   Kalau aplikasi cuma menampilkan "Terjadi Kesalahan Sistem", kamu pasti bingung
 *   salahnya di mana. Sebaliknya, kode error spesifik seperti "Saldo Kurang
 *   Rp 15.200" atau "Poin Belum Mencapai Minimum 1.000" bikin masalahnya langsung
 *   jelas! Itulah fungsi Custom Exception (`KasirException` dan 4 subclass-nya).
 * - Kenapa `throw` ditaruh di Domain (`Transaksi` / `PelangganMember`), sedangkan
 *   `multi-catch` ditaruh di Controller (`Kasir`)? Biar tugasnya rapi: lapisan
 *   bisnis fokus menjaga aturan ("transaksi ini melanggar syarat!"), sedangkan
 *   Controller `Kasir` fokus mengatur cara menampilkan pesan galat ke layar dan
 *   meminta input ulang tanpa bikin program crash.
 *
 * Standar Penamaan Internasional (.NET Guidelines Microsoft):
 * - Exception / Class / Method : PascalCase dengan akhiran `Exception`
 *   (`KasirException`, `StokTidakCukupException`, `GetKekurangan`).
 * - Field protected/private & parameter : camelCase (`kodeBarang`, `uangDibayar`).
 * - Konstanta internal : UPPER_SNAKE_CASE (`HEADER_RIWAYAT_CSV`, `MIN_REDEEM_POIN`).
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di C++, kita membuat custom exception dengan mewarisi `std::runtime_error`
 *   (contoh: `class StokTidakCukupException : public KasirException`), dan
 *   menangkap tiap tipe memakai blok `catch (const Tipe& e)`.
 * - Di C# (.NET 8), custom exception mewarisi `System.Exception` dan seluruh
 *   exception bersifat unchecked (tidak ada deklarasi `throws`). Untuk menulis
 *   berkas CSV/struk UTF-8 tanpa BOM dengan akhiran baris LF, wajib memakai
 *   `new UTF8Encoding(false)` dan `NewLine = "\n"`.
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
// HIERARKI CUSTOM EXCEPTION DOMAIN KASIR (3f20)
// ============================================================================

/// <summary>
/// Kelas induk Exception untuk seluruh pelanggaran aturan bisnis kasir.
/// </summary>
class KasirException : Exception
{
    public KasirException(string pesan) : base(pesan)
    {
    }
}

/// <summary>
/// Dilempar saat kuantitas belanja melebihi sisa stok produk yang tersedia.
/// </summary>
class StokTidakCukupException : KasirException
{
    private readonly string kodeBarang;
    private readonly int diminta;
    private readonly int stokTersedia;

    public StokTidakCukupException(string kodeBarang, int diminta, int stokTersedia, string pesan) : base(pesan)
    {
        this.kodeBarang = kodeBarang;
        this.diminta = diminta;
        this.stokTersedia = stokTersedia;
    }

    public string GetKodeBarang() => this.kodeBarang;
    public int GetDiminta() => this.diminta;
    public int GetStokTersedia() => this.stokTersedia;
}

/// <summary>
/// Dilempar saat produk yang hendak dimasukkan ke keranjang sudah kedaluwarsa,
/// kemasan rusak berat, atau stok nol sehingga dilarang dijual.
/// </summary>
class BarangTidakLayakJualException : KasirException
{
    private readonly string kodeBarang;
    private readonly string statusKelayakan;

    public BarangTidakLayakJualException(string kodeBarang, string statusKelayakan, string pesan) : base(pesan)
    {
        this.kodeBarang = kodeBarang;
        this.statusKelayakan = statusKelayakan;
    }

    public string GetKodeBarang() => this.kodeBarang;
    public string GetStatusKelayakan() => this.statusKelayakan;
}

/// <summary>
/// Dilempar saat member mencoba menukar poin di bawah batas minimal atau
/// melebihi saldo poin aktif miliknya.
/// </summary>
class PoinTidakCukupException : KasirException
{
    private readonly int poinDiminta;
    private readonly int saldoTersedia;

    public PoinTidakCukupException(int poinDiminta, int saldoTersedia, string pesan) : base(pesan)
    {
        this.poinDiminta = poinDiminta;
        this.saldoTersedia = saldoTersedia;
    }

    public int GetPoinDiminta() => this.poinDiminta;
    public int GetSaldoTersedia() => this.saldoTersedia;
}

/// <summary>
/// Dilempar saat uang tunai pembayaran kurang dari total tagihan akhir faktur.
/// </summary>
class PembayaranKurangException : KasirException
{
    private readonly int tagihanAkhir;
    private readonly int uangDibayar;

    public PembayaranKurangException(int tagihanAkhir, int uangDibayar, string pesan) : base(pesan)
    {
        this.tagihanAkhir = tagihanAkhir;
        this.uangDibayar = uangDibayar;
    }

    public int GetTagihanAkhir() => this.tagihanAkhir;
    public int GetUangDibayar() => this.uangDibayar;

    public int GetKekurangan() => Math.Max(0, this.tagihanAkhir - this.uangDibayar);
}

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

interface Diskonable
{
    int HitungNominalDiskon();
    int HitungHargaSetelahDiskon();
    string GetLabelDiskon();
}

interface Cetakable
{
    string FormatTeksCetak();
    void CetakKeKonsol();
}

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
        // Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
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

    public abstract bool IsLayakJual();
    public abstract int HitungHargaJual();
    public abstract string GetLabelStatusJual();
    public abstract string GetJenisSubclass();
    public abstract string GetInfoKhusus();
    public abstract string GetNilaiInfoKhususCsv();

    public int HitungNominalDiskon() => Math.Max(0, this.harga - HitungHargaJual());

    public int HitungHargaSetelahDiskon() => HitungHargaJual();

    public string GetLabelDiskon() => GetLabelStatusJual();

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

    public override string GetNilaiInfoKhususCsv() => this.tanggalKadaluarsa;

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

    public override string GetNilaiInfoKhususCsv() => this.kondisiKemasan;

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

    public string FormatTeksCetak() => GetRingkasanStatus();

    public void CetakKeKonsol() => TampilkanInfo();
}

class PelangganReguler : Pelanggan
{
    public PelangganReguler(string idPelanggan, string namaPelanggan) : base(idPelanggan, namaPelanggan)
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
    public const int RUPIAH_PER_POIN = 100;
    public const int MIN_REDEEM_POIN = 1000;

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

    /// <summary>
    /// Menukar poin member dengan potongan Rupiah (1 poin = Rp 1).
    /// Melempar PoinTidakCukupException jika jumlah di bawah minimal atau melebihi saldo.
    /// </summary>
    public int RedeemPoin(int jumlahPoin)
    {
        if (jumlahPoin < MIN_REDEEM_POIN)
        {
            throw new PoinTidakCukupException(
                jumlahPoin,
                this.poin,
                $"Penukaran minimal {Barang.FormatRupiah(MIN_REDEEM_POIN)} poin"
                + $" (diminta: {Barang.FormatRupiah(jumlahPoin)} poin,"
                + $" saldo Anda: {Barang.FormatRupiah(this.poin)} poin).");
        }
        if (jumlahPoin > this.poin)
        {
            throw new PoinTidakCukupException(
                jumlahPoin,
                this.poin,
                $"Saldo poin tidak mencukupi (diminta: {Barang.FormatRupiah(jumlahPoin)} poin,"
                + $" saldo Anda: {Barang.FormatRupiah(this.poin)} poin).");
        }
        this.poin -= jumlahPoin;
        return jumlahPoin;
    }

    public override string GetJenisPelanggan() => "Member";

    public override int HitungPoinBaru(int totalBelanja) => Math.Max(0, totalBelanja) / RUPIAH_PER_POIN;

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
// ITEMBELANJA & TRANSAKSI (MULTIPLE INTERFACES + CUSTOM EXCEPTIONS)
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
    private const string VERSI_PROGRAM   = "Versi 3f20";
    private const string namaMahasiswa   = "Budi Santoso";
    private const string npmMahasiswa    = "22081010099";
    private const string kelasMahasiswa  = "IF-26-PBO";
    public const string WaktuTransaksiDefault = "01/12/2026 11:00 WIB";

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
            $"Total Belanja         : Rp {Barang.FormatRupiah(HitungTotalTagihan())}",
            this.potonganPromo > 0
                ? $"Promo ({this.strategiPromo.GetNamaPromo()}): -Rp {Barang.FormatRupiah(this.potonganPromo)}"
                : $"Promo ({this.strategiPromo.GetNamaPromo()}): Rp 0"
        };
        if (this.poinDitukar > 0)
        {
            baris.Add($"Redeem Poin ({this.poinDitukar} pt) : -Rp {Barang.FormatRupiah(this.potonganPoin)}");
        }
        baris.Add($"Total Diskon Faktur   : -Rp {Barang.FormatRupiah(HitungNominalDiskon())} [{GetLabelDiskon()}]");
        baris.Add($"Total Tagihan Akhir   : Rp {Barang.FormatRupiah(HitungTotalAkhir())}");
        baris.Add($"Uang Dibayar          : Rp {Barang.FormatRupiah(this.uangBayar)}");
        baris.Add($"Uang Kembalian        : Rp {Barang.FormatRupiah(HitungKembalian())}");
        baris.Add($"Poin Transaksi Ini    : +{Barang.FormatRupiah(this.poinDidapat)} poin");
        if (this.pelanggan != null)
        {
            baris.Add($"Status Pelanggan      : {this.pelanggan.GetRingkasanStatus()}");
        }
        return baris;
    }

    public string GetNoTransaksi() => this.noTransaksi;
    public Pelanggan GetPelanggan() => this.pelanggan;
    public List<ItemBelanja> GetDaftarItem() => this.daftarItem;
    public StrategiPromo GetStrategiPromo() => this.strategiPromo;
    public int GetPotonganPromo() => this.potonganPromo;
    public int GetPoinDitukar() => this.poinDitukar;
    public int GetPotonganPoin() => this.potonganPoin;
    public int GetUangBayar() => this.uangBayar;
    public int GetPoinDidapat() => this.poinDidapat;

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

    /// <summary>
    /// Menambahkan produk ke keranjang sambil menegakkan aturan bisnis melalui
    /// Custom Exception (`BarangTidakLayakJualException` &amp; `StokTidakCukupException`).
    /// </summary>
    public bool TambahItem(Barang barang, int kuantitas)
    {
        if (barang == null || kuantitas <= 0)
        {
            return false;
        }
        if (!barang.IsLayakJual())
        {
            throw new BarangTidakLayakJualException(
                barang.GetKode(),
                barang.GetLabelStatusJual(),
                $"Produk [{barang.GetKode()} - {barang.GetNama()}] berstatus {barang.GetLabelStatusJual()} dan dilarang dijual!");
        }
        int totalQtyBarangIni = kuantitas + HitungQtyDiKeranjang(barang);
        if (!barang.IsStokCukup(totalQtyBarangIni))
        {
            throw new StokTidakCukupException(
                barang.GetKode(),
                totalQtyBarangIni,
                barang.GetStok(),
                $"Stok [{barang.GetKode()} - {barang.GetNama()}] tidak mencukupi"
                + $" (diminta: {totalQtyBarangIni}, stok tersedia: {barang.GetStok()}).");
        }
        this.daftarItem.Add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public bool TambahItem(Barang barang) => TambahItem(barang, 1);

    public bool TambahItem(string kodeBarang, int kuantitas, List<Barang> etalase)
    {
        var target = CariBarangByKode(kodeBarang, etalase);
        return target != null && TambahItem(target, kuantitas);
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
        if (jumlahPoin == 0)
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

    public int HitungNominalDiskon() => this.potonganPromo + this.potonganPoin;

    public int HitungHargaSetelahDiskon() => HitungTotalAkhir();

    public string GetLabelDiskon()
    {
        if (HitungNominalDiskon() == 0) return "NORMAL";
        if (this.potonganPromo > 0 && this.potonganPoin > 0)
            return $"{this.strategiPromo.GetNamaPromo()} + Redeem {this.poinDitukar} poin";
        if (this.potonganPromo > 0)
            return this.strategiPromo.GetNamaPromo();
        return $"Redeem {this.poinDitukar} poin";
    }

    public string FormatTeksCetak()
    {
        string namaPlg = this.pelanggan != null ? this.pelanggan.GetNamaPelanggan() : "-";
        return $"[{this.noTransaksi}] {namaPlg} | Akhir: Rp {Barang.FormatRupiah(HitungTotalAkhir())}"
            + $" | Diskon: Rp {Barang.FormatRupiah(HitungNominalDiskon())} ({GetLabelDiskon()})";
    }

    public void CetakKeKonsol() => CetakStruk();

    public bool IsPembayaranCukup() => this.daftarItem.Count > 0 && this.uangBayar >= HitungTotalAkhir();

    public int HitungKembalian()
    {
        int totalAkhir = HitungTotalAkhir();
        return this.uangBayar >= totalAkhir ? this.uangBayar - totalAkhir : 0;
    }

    /// <summary>
    /// Memvalidasi kecukupan pembayaran sebelum memotong stok dan menambah poin.
    /// Melempar PembayaranKurangException jika uang dibayar lebih kecil dari tagihan akhir.
    /// </summary>
    public void ProsesPelunasan(int uangDibayar)
    {
        if (this.daftarItem.Count == 0)
        {
            return;
        }
        int totalAkhir = HitungTotalAkhir();
        if (uangDibayar < totalAkhir)
        {
            int kekurangan = totalAkhir - uangDibayar;
            throw new PembayaranKurangException(
                totalAkhir,
                uangDibayar,
                $"Uang dibayar Rp {Barang.FormatRupiah(uangDibayar)}"
                + $" kurang Rp {Barang.FormatRupiah(kekurangan)}"
                + $" dari tagihan Rp {Barang.FormatRupiah(totalAkhir)}!");
        }
        this.uangBayar = uangDibayar;
        foreach (var item in this.daftarItem)
        {
            if (item.GetBarang() != null)
            {
                item.GetBarang().KurangiStok(item.GetKuantitas());
            }
        }
        if (this.pelanggan != null)
        {
            this.poinDidapat = this.pelanggan.ProsesPoinBelanja(totalAkhir);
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
        Console.WriteLine($"TOTAL TAGIHAN BELANJA : Rp {Barang.FormatRupiah(HitungTotalTagihan())}");
    }

    public void CetakStruk()
    {
        Console.WriteLine();
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        Console.WriteLine(new string('=', 82));
        Console.WriteLine($"No. Transaksi         : {this.noTransaksi}");
        Console.WriteLine($"Waktu Transaksi       : {WaktuTransaksiDefault}");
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
                Console.WriteLine($"   {item.GetBarang().GetInfoKhusus()}");
            }
        }
        Console.WriteLine(new string('-', 82));
        foreach (string baris in BuatRingkasanPembayaran())
        {
            Console.WriteLine(baris);
        }
        Console.WriteLine(new string('=', 82));
    }

    public void EksporNotaBerkas(string namaBerkas)
    {
        try
        {
            // Wajib new UTF8Encoding(false) dan NewLine = "\n" agar parity SHA-256 lintas OS/bahasa.
            using (var berkas = new StreamWriter(namaBerkas, false, new UTF8Encoding(false)))
            {
                berkas.NewLine = "\n";
                berkas.WriteLine("==================================================================================");
                berkas.WriteLine("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
                berkas.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
                berkas.WriteLine("==================================================================================");
                berkas.WriteLine($"No. Transaksi         : {this.noTransaksi}");
                berkas.WriteLine($"Waktu Transaksi       : {WaktuTransaksiDefault}");
                berkas.WriteLine($"Kasir / Engine        : PBO {VERSI_PROGRAM} (Custom Exception Hierarchy: KasirException)");
                berkas.WriteLine($"Identitas             : {NAMA_PENGEMBANG} | {namaMahasiswa} ({npmMahasiswa} / {kelasMahasiswa})");
                berkas.WriteLine("----------------------------------------------------------------------------------");
                berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                    "{0,-44}| {1,3} | {2,-12} | {3,-13}",
                    "Nama Barang", "Qty", "Harga", "Subtotal"));
                berkas.WriteLine("----------------------------------------------------------------------------------");
                foreach (var item in this.daftarItem)
                {
                    var b = item.GetBarang();
                    if (b == null) continue;
                    berkas.WriteLine(string.Format(CultureInfo.InvariantCulture,
                        "{0,-44}| {1,3} | Rp {2,9} | Rp {3,10}",
                        b.GetNama(),
                        item.GetKuantitas(),
                        Barang.FormatRupiah(b.HitungHargaJual()),
                        Barang.FormatRupiah(item.HitungSubtotal())));
                    berkas.WriteLine($"   {b.GetInfoKhusus()}");
                }
                berkas.WriteLine("----------------------------------------------------------------------------------");
                foreach (string baris in BuatRingkasanPembayaran())
                {
                    berkas.WriteLine(baris);
                }
                berkas.WriteLine("==================================================================================");
                berkas.WriteLine("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
                berkas.WriteLine("                      Terima Kasih Atas Kunjungan Anda!");
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menulis nota ke berkas '{namaBerkas}'.");
            return;
        }
        Console.WriteLine($"[INFO] Nota resmi berhasil diekspor ke '{namaBerkas}'");
    }
}

// ============================================================================
// LAPISAN PERSISTENCE: REPOSITORY MASTER & DAO RIWAYAT (TRY-CATCH-FINALLY)
// ============================================================================

interface BarangRepository
{
    List<Barang> MuatSemua();
    void SimpanSemua(List<Barang> daftarBarang);
}

interface PelangganRepository
{
    List<Pelanggan> MuatSemua();
    void SimpanSemua(List<Pelanggan> daftarPelanggan);
}

interface TransaksiDao
{
    void SimpanTransaksi(Transaksi trx);
    int HitungJumlahTransaksiTersimpan();
    List<string> MuatRingkasanRiwayat();
}

class CsvBarangRepository : BarangRepository
{
    private const string HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";
    private readonly string pathCsv;

    public CsvBarangRepository(string pathCsv)
    {
        this.pathCsv = !string.IsNullOrWhiteSpace(pathCsv) ? pathCsv.Trim() : "katalog_3f20.csv";
    }

    public CsvBarangRepository() : this("katalog_3f20.csv")
    {
    }

    private List<Barang> BuatSeedAwal() => new List<Barang>
    {
        new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "05-12-2026"),
        new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"),
        new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "18-11-2027"),
        new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"),
    };

    private static string BersihkanTeksCsv(string teks) =>
        teks == null ? "" : teks.Replace(";", ",").Trim();

    public List<Barang> MuatSemua()
    {
        if (!File.Exists(this.pathCsv) || new FileInfo(this.pathCsv).Length == 0)
        {
            var seed = BuatSeedAwal();
            try
            {
                SimpanSemua(seed);
                Console.WriteLine($"[RECOVERY] Berkas '{this.pathCsv}' belum ada; seed 4 produk baseline dibuat.");
            }
            finally
            {
                Console.WriteLine($"[FINALLY] Sumber daya pembaca katalog '{this.pathCsv}' ditutup dengan aman.");
            }
            return seed;
        }

        var hasil = new List<Barang>();
        StreamReader pembaca = null;
        int nomorBaris = 0;
        try
        {
            pembaca = new StreamReader(this.pathCsv, new UTF8Encoding(false));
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
                if (bersih.Length == 0)
                {
                    continue;
                }
                nomorBaris++;
                if (bersih.StartsWith("kode;", StringComparison.Ordinal))
                {
                    continue;
                }
                string[] kolom = bersih.Split(';');
                if (kolom.Length < 7)
                {
                    Console.WriteLine($"[CSV-WARN] Baris #{nomorBaris} pada '{this.pathCsv}' dilewati (kolom kurang dari 7): {bersih}");
                    continue;
                }
                string kode = kolom[0].Trim();
                string nama = kolom[1].Trim();
                string kategori = kolom[2].Trim();
                int harga;
                int stok;
                try
                {
                    harga = int.Parse(kolom[3].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture);
                    stok = int.Parse(kolom[4].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture);
                }
                catch (Exception ex) when (ex is FormatException || ex is OverflowException)
                {
                    Console.WriteLine($"[CSV-WARN] Baris #{nomorBaris} pada '{this.pathCsv}' dilewati (angka harga/stok tidak valid): {bersih}");
                    continue;
                }
                string jenisSubclass = kolom[5].Trim();
                string infoKhusus = kolom[6].Trim();

                if (string.Equals(jenisSubclass, "BarangRumahTangga", StringComparison.OrdinalIgnoreCase)
                    || string.Equals(jenisSubclass, "RUMAH_TANGGA", StringComparison.OrdinalIgnoreCase))
                {
                    hasil.Add(new BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus));
                }
                else
                {
                    hasil.Add(new BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus));
                }
            }
        }
        catch (IOException e)
        {
            Console.WriteLine($"[RECOVERY] Gagal membaca '{this.pathCsv}' ({e.Message}); memuat seed awal.");
            return BuatSeedAwal();
        }
        finally
        {
            if (pembaca != null)
            {
                try
                {
                    pembaca.Close();
                    Console.WriteLine($"[FINALLY] Aliran pembaca katalog '{this.pathCsv}' ditutup aman.");
                }
                catch (IOException)
                {
                    Console.WriteLine($"[CSV-WARN] Gagal menutup aliran pembaca '{this.pathCsv}'.");
                }
            }
        }

        if (hasil.Count == 0)
        {
            var seed = BuatSeedAwal();
            SimpanSemua(seed);
            Console.WriteLine($"[RECOVERY] Tidak ada baris valid di '{this.pathCsv}'; seed awal dipulihkan.");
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
        try
        {
            // Wajib new UTF8Encoding(false) agar tidak menulis byte UTF-8 BOM.
            using (var penulis = new StreamWriter(this.pathCsv, false, new UTF8Encoding(false)))
            {
                penulis.NewLine = "\n";
                penulis.WriteLine(HEADER_CSV);
                foreach (var b in daftarBarang)
                {
                    if (b == null) continue;
                    penulis.WriteLine(
                        $"{BersihkanTeksCsv(b.GetKode())};"
                        + $"{BersihkanTeksCsv(b.GetNama())};"
                        + $"{BersihkanTeksCsv(b.GetKategori())};"
                        + $"{b.GetHarga()};"
                        + $"{b.GetStok()};"
                        + $"{BersihkanTeksCsv(b.GetJenisSubclass())};"
                        + $"{BersihkanTeksCsv(b.GetNilaiInfoKhususCsv())}");
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menyimpan katalog ke '{this.pathCsv}'.");
        }
    }
}

class CsvPelangganRepository : PelangganRepository
{
    private const string HEADER_CSV = "id;nama;tipe;no_member;poin";
    private readonly string pathCsv;

    public CsvPelangganRepository(string pathCsv)
    {
        this.pathCsv = !string.IsNullOrWhiteSpace(pathCsv) ? pathCsv.Trim() : "pelanggan_3f20.csv";
    }

    public CsvPelangganRepository() : this("pelanggan_3f20.csv")
    {
    }

    private List<Pelanggan> BuatSeedAwal() => new List<Pelanggan>
    {
        new PelangganReguler("PLG-01", "Ibu Sari"),
        new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
        new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0),
    };

    private static string BersihkanTeksCsv(string teks) =>
        teks == null ? "" : teks.Replace(";", ",").Trim();

    public List<Pelanggan> MuatSemua()
    {
        if (!File.Exists(this.pathCsv) || new FileInfo(this.pathCsv).Length == 0)
        {
            var seed = BuatSeedAwal();
            SimpanSemua(seed);
            Console.WriteLine($"[RECOVERY] Berkas '{this.pathCsv}' belum ada; seed 3 pelanggan dibuat.");
            return seed;
        }

        var hasil = new List<Pelanggan>();
        StreamReader pembaca = null;
        int nomorBaris = 0;
        try
        {
            pembaca = new StreamReader(this.pathCsv, new UTF8Encoding(false));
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
                if (bersih.Length == 0)
                {
                    continue;
                }
                nomorBaris++;
                if (bersih.StartsWith("id;", StringComparison.Ordinal))
                {
                    continue;
                }
                string[] kolom = bersih.Split(';');
                if (kolom.Length < 5)
                {
                    Console.WriteLine($"[CSV-WARN] Baris #{nomorBaris} pada '{this.pathCsv}' dilewati (kolom kurang dari 5).");
                    continue;
                }
                string id = kolom[0].Trim();
                string nama = kolom[1].Trim();
                string tipe = kolom[2].Trim();
                string noMember = kolom[3].Trim();
                int poin;
                try
                {
                    poin = int.Parse(kolom[4].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture);
                }
                catch (Exception ex) when (ex is FormatException || ex is OverflowException)
                {
                    Console.WriteLine($"[CSV-WARN] Baris #{nomorBaris} pada '{this.pathCsv}' memiliki poin tidak valid; diset 0.");
                    poin = 0;
                }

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
        catch (IOException)
        {
            Console.WriteLine($"[RECOVERY] Gagal membaca '{this.pathCsv}', memuat seed awal.");
            return BuatSeedAwal();
        }
        finally
        {
            if (pembaca != null)
            {
                try
                {
                    pembaca.Close();
                }
                catch (IOException)
                {
                    Console.WriteLine($"[CSV-WARN] Gagal menutup aliran pembaca '{this.pathCsv}'.");
                }
            }
        }

        if (hasil.Count == 0)
        {
            var seed = BuatSeedAwal();
            SimpanSemua(seed);
            Console.WriteLine("[RECOVERY] Tidak ada data pelanggan valid; seed awal dipulihkan.");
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
        try
        {
            // Wajib new UTF8Encoding(false) agar tidak menulis byte UTF-8 BOM.
            using (var penulis = new StreamWriter(this.pathCsv, false, new UTF8Encoding(false)))
            {
                penulis.NewLine = "\n";
                penulis.WriteLine(HEADER_CSV);
                foreach (var p in daftarPelanggan)
                {
                    if (p == null) continue;
                    string noMember = "-";
                    int poin = 0;
                    if (p is PelangganMember m)
                    {
                        noMember = m.GetNoMember();
                        poin = m.GetPoin();
                    }
                    penulis.WriteLine(
                        $"{BersihkanTeksCsv(p.GetIdPelanggan())};"
                        + $"{BersihkanTeksCsv(p.GetNamaPelanggan())};"
                        + $"{BersihkanTeksCsv(p.GetJenisPelanggan())};"
                        + $"{BersihkanTeksCsv(noMember)};"
                        + $"{poin}");
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menyimpan data pelanggan ke '{this.pathCsv}'.");
        }
    }
}

class CsvTransaksiDao : TransaksiDao
{
    private const string HEADER_RIWAYAT_CSV =
        "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;"
        + "potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat";
    private const string HEADER_DETAIL_CSV =
        "no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal";

    private readonly string pathHeaderCsv;
    private readonly string pathDetailCsv;

    public CsvTransaksiDao(string pathHeaderCsv, string pathDetailCsv)
    {
        this.pathHeaderCsv = !string.IsNullOrWhiteSpace(pathHeaderCsv) ? pathHeaderCsv.Trim() : "riwayat_transaksi_3f20.csv";
        this.pathDetailCsv = !string.IsNullOrWhiteSpace(pathDetailCsv) ? pathDetailCsv.Trim() : "detail_item_3f20.csv";
    }

    public CsvTransaksiDao() : this("riwayat_transaksi_3f20.csv", "detail_item_3f20.csv")
    {
    }

    private static string BersihkanTeksCsv(string teks) =>
        teks == null ? "" : teks.Replace(";", ",").Trim();

    private static int ParseIntAman(string nilai, int nilaiBawaan) =>
        int.TryParse(nilai.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int hasil)
            ? hasil
            : nilaiBawaan;

    private bool PerluTulisHeader(string pathBerkas) =>
        !File.Exists(pathBerkas) || new FileInfo(pathBerkas).Length == 0;

    public void SimpanTransaksi(Transaksi trx)
    {
        if (trx == null)
        {
            return;
        }
        bool headerBaru = PerluTulisHeader(this.pathHeaderCsv);
        bool detailBaru = PerluTulisHeader(this.pathDetailCsv);

        try
        {
            // Wajib new UTF8Encoding(false) agar tidak menulis byte UTF-8 BOM.
            using (var penulisHdr = new StreamWriter(this.pathHeaderCsv, true, new UTF8Encoding(false)))
            {
                penulisHdr.NewLine = "\n";
                if (headerBaru)
                {
                    penulisHdr.WriteLine(HEADER_RIWAYAT_CSV);
                }
                Pelanggan p = trx.GetPelanggan();
                string idPelanggan = p != null ? p.GetIdPelanggan() : "-";
                string namaPelanggan = p != null ? p.GetNamaPelanggan() : "-";
                string namaPromo = trx.GetStrategiPromo() != null
                    ? trx.GetStrategiPromo().GetNamaPromo()
                    : "Tanpa Promo";

                penulisHdr.WriteLine(
                    $"{BersihkanTeksCsv(trx.GetNoTransaksi())};"
                    + $"{BersihkanTeksCsv(Transaksi.WaktuTransaksiDefault)};"
                    + $"{BersihkanTeksCsv(idPelanggan)};"
                    + $"{BersihkanTeksCsv(namaPelanggan)};"
                    + $"{trx.HitungTotalTagihan()};"
                    + $"{BersihkanTeksCsv(namaPromo)};"
                    + $"{trx.GetPotonganPromo()};"
                    + $"{trx.GetPoinDitukar()};"
                    + $"{trx.GetPotonganPoin()};"
                    + $"{trx.HitungTotalAkhir()};"
                    + $"{trx.GetUangBayar()};"
                    + $"{trx.HitungKembalian()};"
                    + $"{trx.GetPoinDidapat()}");
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menulis header transaksi ke '{this.pathHeaderCsv}'.");
            return;
        }

        int jumlahBarisDetail = 0;
        try
        {
            // Wajib new UTF8Encoding(false) agar tidak menulis byte UTF-8 BOM.
            using (var penulisDet = new StreamWriter(this.pathDetailCsv, true, new UTF8Encoding(false)))
            {
                penulisDet.NewLine = "\n";
                if (detailBaru)
                {
                    penulisDet.WriteLine(HEADER_DETAIL_CSV);
                }
                foreach (var item in trx.GetDaftarItem())
                {
                    if (item == null || item.GetBarang() == null) continue;
                    Barang b = item.GetBarang();
                    penulisDet.WriteLine(
                        $"{BersihkanTeksCsv(trx.GetNoTransaksi())};"
                        + $"{BersihkanTeksCsv(b.GetKode())};"
                        + $"{BersihkanTeksCsv(b.GetNama())};"
                        + $"{item.GetKuantitas()};"
                        + $"{b.HitungHargaJual()};"
                        + $"{item.HitungSubtotal()}");
                    jumlahBarisDetail++;
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal menulis detail item ke '{this.pathDetailCsv}'.");
            return;
        }

        Console.WriteLine(
            $"[DAO] Transaksi {trx.GetNoTransaksi()} ({jumlahBarisDetail} baris detail) disimpan ke "
            + $"{this.pathHeaderCsv} & {this.pathDetailCsv}.");
    }

    public int HitungJumlahTransaksiTersimpan()
    {
        if (!File.Exists(this.pathHeaderCsv) || new FileInfo(this.pathHeaderCsv).Length == 0)
        {
            return 0;
        }
        int jumlah = 0;
        try
        {
            using (var pembaca = new StreamReader(this.pathHeaderCsv, new UTF8Encoding(false)))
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
                    if (bersih.Length == 0 || bersih.StartsWith("no_transaksi;", StringComparison.Ordinal))
                    {
                        continue;
                    }
                    jumlah++;
                }
            }
        }
        catch (IOException)
        {
            return 0;
        }
        return jumlah;
    }

    public List<string> MuatRingkasanRiwayat()
    {
        var ringkasan = new List<string>();
        if (!File.Exists(this.pathHeaderCsv) || new FileInfo(this.pathHeaderCsv).Length == 0)
        {
            return ringkasan;
        }
        try
        {
            using (var pembaca = new StreamReader(this.pathHeaderCsv, new UTF8Encoding(false)))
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
                    if (bersih.Length == 0 || bersih.StartsWith("no_transaksi;", StringComparison.Ordinal))
                    {
                        continue;
                    }
                    string[] kolom = bersih.Split(';');
                    if (kolom.Length < 13) continue;
                    string noTrx = kolom[0].Trim();
                    string waktu = kolom[1].Trim();
                    string idPlg = kolom[2].Trim();
                    string namaPlg = kolom[3].Trim();
                    string namaPromo = kolom[5].Trim();
                    int potPromo = ParseIntAman(kolom[6], 0);
                    int poinTukar = ParseIntAman(kolom[7], 0);
                    int totalAkhir = ParseIntAman(kolom[9], 0);
                    int poinDapat = ParseIntAman(kolom[12], 0);

                    ringkasan.Add(
                        $"[{noTrx} | {waktu}] {namaPlg} ({idPlg})"
                        + $" | Akhir: Rp {Barang.FormatRupiah(totalAkhir)}"
                        + $" | Promo: {namaPromo} (-Rp {Barang.FormatRupiah(potPromo)})"
                        + $" | Redeem: {poinTukar} pt | Poin: +{poinDapat}");
                }
            }
        }
        catch (IOException)
        {
            Console.WriteLine($"[PERINGATAN] Gagal memuat riwayat dari '{this.pathHeaderCsv}'.");
        }
        return ringkasan;
    }
}

// ============================================================================
// KASIR CONTROLLER (MULTI-CATCH CUSTOM EXCEPTION + REPOSITORY + DAO)
// ============================================================================

class Kasir
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM   = "Versi 3f20";
    private const string namaMahasiswa   = "Budi Santoso";
    private const string npmMahasiswa    = "22081010099";
    private const string kelasMahasiswa  = "IF-26-PBO";

    private const int InputValid   = 1;
    private const int InputInvalid = 0;
    private const int InputEof     = -1;

    private readonly string prefixTransaksi;
    private readonly BarangRepository barangRepo;
    private readonly PelangganRepository pelangganRepo;
    private readonly TransaksiDao transaksiDao;
    private List<Barang> etalase;
    private List<Pelanggan> daftarPelanggan;
    private readonly List<StrategiPromo> daftarPromo;
    private readonly List<Transaksi> riwayatTransaksi;
    private readonly Queue<string> antrianToken;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;

    public Kasir(
        string prefixTransaksi,
        BarangRepository barangRepo = null,
        PelangganRepository pelangganRepo = null,
        TransaksiDao transaksiDao = null)
    {
        this.prefixTransaksi = prefixTransaksi;
        this.barangRepo = barangRepo ?? new CsvBarangRepository();
        this.pelangganRepo = pelangganRepo ?? new CsvPelangganRepository();
        this.transaksiDao = transaksiDao ?? new CsvTransaksiDao();
        this.etalase = new List<Barang>(this.barangRepo.MuatSemua());
        this.daftarPelanggan = new List<Pelanggan>(this.pelangganRepo.MuatSemua());
        this.daftarPromo = new List<StrategiPromo>();
        this.riwayatTransaksi = new List<Transaksi>();
        this.antrianToken = new Queue<string>();
        this.totalPelangganTerlayani = 0;
        this.totalOmsetShift = 0;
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

    public void CetakDokumenCetakable(Cetakable objekCetak)
    {
        if (objekCetak != null)
        {
            objekCetak.CetakKeKonsol();
        }
    }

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

    /// <summary>
    /// Membaca bilangan bulat dengan try-catch agar input huruf atau simbol
    /// tidak menyebabkan crash (fondasi dari Versi 3f10).
    /// </summary>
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
        try
        {
            hasil = int.Parse(teks, NumberStyles.Integer, CultureInfo.InvariantCulture);
            return InputValid;
        }
        catch (Exception ex) when (ex is FormatException || ex is OverflowException)
        {
            this.antrianToken.Clear();
            return InputInvalid;
        }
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
        Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f20)");
        Console.WriteLine("       PBO ENGINE: CUSTOM EXCEPTION HIERARCHY (KASIREXCEPTION & SUBCLASS)");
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
        int jumlahTersimpan = this.transaksiDao.HitungJumlahTransaksiTersimpan();
        Console.WriteLine(
            $"[DAO INIT] Jumlah transaksi tersimpan di disk: {jumlahTersimpan}"
            + $" | Nomor nota berikutnya: {BuatNomorTransaksi(jumlahTersimpan + 1)}");
    }

    public void TampilkanFooterProgram()
    {
        CetakGarisPemisah('=', 82);
        Console.WriteLine("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        Console.WriteLine("         Program Kasir 3f20 Selesai Dieksekusi dengan Bersih & Tertib.");
        Console.WriteLine("Pengembang : " + NAMA_PENGEMBANG);
        Console.WriteLine($"Mahasiswa  : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}");
        Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
        CetakGarisPemisah('=', 82);
    }

    public void TampilkanDetailKatalog()
    {
        Console.WriteLine("\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:");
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
        Console.WriteLine("\nDAFTAR PELANGGAN TERDAFTAR:");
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

    /// <summary>
    /// Menangkap Custom Exception secara spesifik (multi-catch) dari `Transaksi.TambahItem`.
    /// </summary>
    private bool TambahKeTransaksiDenganGuard(Transaksi trx, Barang target, int qty, string prefixOk)
    {
        try
        {
            if (trx.TambahItem(target, qty))
            {
                Console.WriteLine($"[OK] {prefixOk}{qty} unit [{target.GetNama()}] @ Rp {Barang.FormatRupiah(target.HitungHargaJual())} berhasil dimasukkan ke keranjang belanja.");
                return true;
            }
            return false;
        }
        catch (BarangTidakLayakJualException e)
        {
            Console.WriteLine($"[GALAT-BarangTidakLayakJualException] {e.Message}");
            return false;
        }
        catch (StokTidakCukupException e)
        {
            Console.WriteLine($"[GALAT-StokTidakCukupException] {e.Message}");
            return false;
        }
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
        Console.Write("Masukkan Kode SKU Barang (misal BRG06): ");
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
            TambahKeTransaksiDenganGuard(trx, target, 1, $"(Scan SKU {target.GetKode()}) ");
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
            int statusPromo = BacaBilanganBulat(out int pilihanPromo);
            if (statusPromo == InputEof) return false;
            if (statusPromo == InputInvalid || pilihanPromo < 1 || pilihanPromo > this.daftarPromo.Count)
            {
                Console.WriteLine($"[GALAT] Pilihan promo tidak valid! Masukkan angka 1-{this.daftarPromo.Count}.");
                continue;
            }
            StrategiPromo dipilih = this.daftarPromo[pilihanPromo - 1];
            int potongan = trx.TerapkanStrategiPromo(dipilih);
            Console.WriteLine(
                $"[PROMO] {dipilih.GetNamaPromo()} diterapkan: -Rp {Barang.FormatRupiah(potongan)}."
                + $" Total setelah promo: Rp {Barang.FormatRupiah(trx.HitungTotalSetelahPromo())}");
            return true;
        }
    }

    private bool TanganiRedeemPoinMember(Transaksi trx, Pelanggan pelangganDipilih)
    {
        if (!(pelangganDipilih is PelangganMember member)) return true;
        if (member.GetPoin() < PelangganMember.MIN_REDEEM_POIN || trx.HitungTotalSetelahPromo() <= 0) return true;
        while (true)
        {
            Console.Write(
                $"\n[REDEEM POIN] Saldo Anda {Barang.FormatRupiah(member.GetPoin())} poin"
                + $" (min {Barang.FormatRupiah(PelangganMember.MIN_REDEEM_POIN)} poin, 1 poin = Rp 1)."
                + " Masukkan poin ditukar (0 = lewati): ");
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
            if (jmlPoin > trx.HitungTotalSetelahPromo())
            {
                Console.WriteLine($"[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp {Barang.FormatRupiah(trx.HitungTotalSetelahPromo())}!");
                continue;
            }
            try
            {
                int potongan = trx.TerapkanRedeemPoin(jmlPoin);
                Console.WriteLine(
                    $"[OK] Berhasil menukar {Barang.FormatRupiah(jmlPoin)} poin"
                    + $" (-Rp {Barang.FormatRupiah(potongan)})."
                    + $" Total tagihan akhir: Rp {Barang.FormatRupiah(trx.HitungTotalAkhir())}");
                return true;
            }
            catch (PoinTidakCukupException e)
            {
                Console.WriteLine($"[GALAT-PoinTidakCukupException] {e.Message}");
            }
        }
    }

    public int ProsesSatuPelanggan(int noUrutTransaksi)
    {
        string kodeNota = BuatNomorTransaksi(noUrutTransaksi);
        Console.WriteLine($"\n>>> MEMULAI TRANSAKSI KONSUMEN #{noUrutTransaksi} [{kodeNota}] <<<");
        Pelanggan pelangganDipilih = PilihPelanggan();
        if (pelangganDipilih == null) return 0;
        Console.WriteLine($"[INFO] Melayani: {pelangganDipilih.FormatTeksCetak()}");

        var trx = new Transaksi(kodeNota, pelangganDipilih);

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

            Barang target = this.etalase[pilihan - 1];
            if (!target.IsLayakJual())
            {
                TambahKeTransaksiDenganGuard(trx, target, 1, "");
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

        if (!TanganiPemilihanStrategiPromo(trx)) return 0;
        if (!TanganiRedeemPoinMember(trx, pelangganDipilih)) return 0;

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
            try
            {
                trx.ProsesPelunasan(bayar);
                break;
            }
            catch (PembayaranKurangException e)
            {
                Console.WriteLine($"[GALAT-PembayaranKurangException] {e.Message}");
            }
        }

        this.riwayatTransaksi.Add(trx);
        CetakDokumenCetakable(trx);
        trx.EksporNotaBerkas($"struk_{trx.GetNoTransaksi()}.txt");

        // Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
        this.barangRepo.SimpanSemua(this.etalase);
        this.pelangganRepo.SimpanSemua(this.daftarPelanggan);
        this.transaksiDao.SimpanTransaksi(trx);

        return trx.HitungTotalAkhir();
    }

    public void TampilkanRekapitulasiShift()
    {
        Console.WriteLine();
        CetakGarisPemisah('=', 82);
        Console.WriteLine("   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO RIWAYAT TRANSAKSI");
        CetakGarisPemisah('=', 82);
        Console.WriteLine($"Total Pelanggan Terlayani : {this.totalPelangganTerlayani} Orang");
        Console.WriteLine($"Total Omset Penjualan     : Rp {Barang.FormatRupiah(this.totalOmsetShift)}");

        Console.WriteLine("\nRINGKASAN TRANSAKSI SHIFT AKTIF:");
        int totalDiskonShift = 0;
        foreach (var t in this.riwayatTransaksi)
        {
            Console.WriteLine(" - " + t.FormatTeksCetak());
            totalDiskonShift += t.HitungNominalDiskon();
        }
        Console.WriteLine($"Total Diskon Transaksi Shift   : Rp {Barang.FormatRupiah(totalDiskonShift)}");
        Console.WriteLine($"Potensi Diskon Unit Etalase    : Rp {Barang.FormatRupiah(HitungTotalPotensiDiskonEtalase())}");

        var historiTersimpan = this.transaksiDao.MuatRingkasanRiwayat();
        Console.WriteLine($"\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO ({historiTersimpan.Count} Faktur):");
        foreach (var barisRiwayat in historiTersimpan)
        {
            Console.WriteLine(" * " + barisRiwayat);
        }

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
            int noUrutBerikutnya = this.transaksiDao.HitungJumlahTransaksiTersimpan() + 1;
            this.totalPelangganTerlayani++;
            this.totalOmsetShift += ProsesSatuPelanggan(noUrutBerikutnya);
        } while (KonfirmasiLanjutSesi());
        TampilkanRekapitulasiShift();
        TampilkanFooterProgram();
    }
}

class Program_Kasir_3f20
{
    static void Main(string[] args)
    {
        BarangRepository barangRepo = new CsvBarangRepository("katalog_3f20.csv");
        PelangganRepository pelangganRepo = new CsvPelangganRepository("pelanggan_3f20.csv");
        TransaksiDao transaksiDao = new CsvTransaksiDao("riwayat_transaksi_3f20.csv", "detail_item_3f20.csv");
        Kasir kasir = new Kasir("TRX261201-", barangRepo, pelangganRepo, transaksiDao);
        kasir.JalankanShift();
    }
}
#endregion

#region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa Hierarki `KasirException` Mewarisi `System.Exception`?
 *    - Mewarisi `Exception` memungkinkan pemisahan tegas antara galat aturan
 *      bisnis toko ritel dengan error runtime lain (mis. `IOException`), serta
 *      membawa properti terstruktur (`GetStokTersedia()`, `GetKekurangan()`).
 *    - Di C#, seluruh exception bersifat *unchecked* (tidak perlu `throws`),
 *      sehingga disiplin dokumentasi kontrak & multi-catch di `Kasir` sangat penting.
 *
 * 2. Pemisahan Tanggung Jawab (Throw di Model, Catch di Controller):
 *    - Model (`Transaksi`, `PelangganMember`) tidak memanggil `Console.WriteLine`
 *      untuk galat bisnis. Ia hanya melempar objek exception berisi data numerik.
 *    - Controller (`Kasir`) menangkap tiap subclass lewat multi-catch spesifik
 *      dan mencetak format seragam `[GALAT-<NamaException>] <pesan>`.
 *
 * 3. Kolaborasi Custom Exception (Bisnis) & Standard Try-Catch-Finally (I/O):
 *    - `CsvBarangRepository.MuatSemua()` mempertahankan pola `try-catch-finally`
 *      eksplisit untuk memulihkan berkas yang hilang (`[RECOVERY]`), melewati baris
 *      CSV korup (`[CSV-WARN]`), serta menjamin stream ditutup aman (`[FINALLY]`).
 *    - Seluruh `StreamWriter` memakai `new UTF8Encoding(false)` dan `NewLine = "\n"`
 *      agar CSV & struk bebas UTF-8 BOM dan byte-for-byte identik lintas OS/bahasa.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `catch (KasirException e)` (induk) SEBELUM `catch` subclass-nya:
 *      compiler C# (`csc`) akan menolak (CS0160) karena blok subclass tak terjangkau.
 *    - Menelan exception secara diam-diam tanpa memberi pesan atau retry input.
 *    - Mengembalikan `false` pada method bisnis tanpa membedakan penyebab error.
 * ============================================================================
 */
#endregion
