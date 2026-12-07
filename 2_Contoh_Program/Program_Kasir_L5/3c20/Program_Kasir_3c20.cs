/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c20 (C#)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c20.cs
 * Versi Program : Versi 3c20 (Polimorfisme Dinamis: override & Dynamic Dispatch)
 *
 * Deskripsi & Evolusi dari Versi 3c10 ke Versi 3c20:
 * Pada Versi 3c20 ini, fokus berpindah dari Overloading (statis) ke
 * Polimorfisme Dinamis (`virtual` / `override` & Dynamic Dispatch saat runtime):
 * 1. Kontrak Polimorfik pada Superclass `Barang`:
 *    - `public virtual bool IsLayakJual()`     : aturan dasar (`stok > 0`).
 *    - `public virtual int HitungHargaJual()`  : aturan dasar (mengembalikan `harga`).
 *    - `public virtual string GetLabelStatusJual()` : label status etalase.
 * 2. Override pada `BarangKonsumsi` (referensi tanggal shift: 01-12-2026):
 *    - Jika sudah lewat kedaluwarsa (`sisaHari < 0`), `IsLayakJual()` = false.
 *    - Jika mendekati kedaluwarsa (`0 <= sisaHari <= 14`), `HitungHargaJual()`
 *      memberi diskon obral cepat 20% (`harga * 80 / 100`).
 * 3. Override pada `BarangRumahTangga`:
 *    - Jika kemasan `RUSAK_BERAT`, `IsLayakJual()` = false.
 *    - Jika kemasan `RUSAK_RINGAN`, `HitungHargaJual()` memberi diskon 15%
 *      (`harga * 85 / 100`).
 * 4. Pemanggilan Polimorfik tanpa `is` / `as`:
 *    - `ItemBelanja.HitungSubtotal()` memanggil `barang.HitungHargaJual()`.
 *    - `Transaksi.TambahItem()` memanggil `barang.IsLayakJual()`.
 * 5. Katalog Master Dosen (4 Produk Uji Skenario Lengkap):
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg      (BarangKonsumsi, LAYAK, Rp 68.000)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg     (BarangKonsumsi, DISKON 20%, Rp 22.400)
 *    - BRG16 : Sampo Anti Ketombe Botol 160 ml    (BarangRumahTangga, DISKON 15%, Rp 20.400)
 *    - BRG09 : Air Mineral Galon 19 L             (BarangKonsumsi, TIDAK LAYAK / Expired)
 *
 * Standar Penamaan Internasional (.NET Guidelines Microsoft):
 * - Class & Method : PascalCase (`BarangKonsumsi`, `IsLayakJual`, `HitungHargaJual`)
 * - Field protected/private & parameter : camelCase (`tanggalKadaluarsa`, `kondisiKemasan`)
 * - Konstanta : PascalCase publik (`RupiahPerPoin`) atau UPPER_SNAKE_CASE internal
 * ============================================================================
 */

using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Text;

// ============================================================================
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA (DYNAMIC DISPATCH)
// ============================================================================

class Barang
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

    // KONTRAK POLIMORFIK #1: Apakah produk ini boleh dijual? (akan di-override subclass)
    public virtual bool IsLayakJual() => this.stok > 0;

    // KONTRAK POLIMORFIK #2: Berapa harga jual aktual produk ini? (akan di-override subclass)
    public virtual int HitungHargaJual() => this.harga;

    // KONTRAK POLIMORFIK #3: Label status penjualan pada tabel etalase
    public virtual string GetLabelStatusJual() => IsLayakJual() ? "LAYAK" : "TIDAK LAYAK";

    public virtual string GetJenisSubclass() => "Barang";

    public void TampilkanBaris(int noUrut)
    {
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "| {0,2} | {1,-6} | {2,-44} | {3,-17} | Rp {4,9} | {5,4} | {6,-11} |",
            noUrut, this.kode, this.nama, GetJenisSubclass(),
            FormatRupiah(HitungHargaJual()), this.stok, GetLabelStatusJual()));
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
    // Tanggal referensi deterministik sesuai tanggal shift agar paritas 9 bahasa identik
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

    // OVERRIDE POLIMORFIK: Tidak layak jual jika stok habis ATAU sudah lewat kadaluarsa (< 0 hari)
    public override bool IsLayakJual() => base.IsLayakJual() && HitungSisaHari() >= 0;

    // OVERRIDE POLIMORFIK: Diskon obral cepat 20% jika masih layak & sisa hari <= 14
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

    public override void TampilkanDetail()
    {
        Console.WriteLine($"[Konsumsi] {this.kode} - {this.nama}");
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

    // Constructor Overload tetap dipertahankan dari 3c10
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

    // OVERRIDE POLIMORFIK: Kemasan RUSAK_BERAT tidak layak dijual ke konsumen
    public override bool IsLayakJual() => base.IsLayakJual() && this.kondisiKemasan != "RUSAK_BERAT";

    // OVERRIDE POLIMORFIK: Kemasan RUSAK_RINGAN mendapat potongan harga 15%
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

    public override void TampilkanDetail()
    {
        Console.WriteLine($"[Rumah Tangga] {this.kode} - {this.nama}");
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

// ============================================================================
// HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

class Pelanggan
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

    public virtual string GetJenisPelanggan() => "Pelanggan";
    public virtual int HitungPoinBaru(int totalBelanja) => 0;
    public virtual int ProsesPoinBelanja(int totalBelanja) => 0;

    public virtual string GetRingkasanStatus() =>
        $"{this.namaPelanggan} [{GetJenisPelanggan()}]";

    public virtual void TampilkanInfo()
    {
        Console.WriteLine($"{this.idPelanggan} | {this.namaPelanggan} | Tipe: {GetJenisPelanggan()}");
    }
}

class PelangganReguler : Pelanggan
{
    public PelangganReguler(string idPelanggan, string namaPelanggan)
        : base(idPelanggan, namaPelanggan) { }

    public override string GetJenisPelanggan() => "Reguler";
    public override int HitungPoinBaru(int totalBelanja) => 0;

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

// ============================================================================
// ITEMBELANJA & TRANSAKSI (DYNAMIC DISPATCH TANPA IS/AS)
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

    // Memanggil HitungHargaJual() secara polimorfik — otomatis terdiskon jika berlaku!
    public int HitungSubtotal() => this.barang == null ? 0 : this.barang.HitungHargaJual() * this.kuantitas;

    public void TampilkanBarisItem(int noUrut)
    {
        if (this.barang == null) return;
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "{0}. {1,-42} x {2,3} @ Rp {3,7} = Rp {4,9}",
            noUrut, this.barang.GetNama(), this.kuantitas,
            Barang.FormatRupiah(this.barang.HitungHargaJual()),
            Barang.FormatRupiah(HitungSubtotal())));
    }
}

class Transaksi
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM = "Versi 3c20";
    private const string namaMahasiswa = "Budi Santoso";
    private const string npmMahasiswa = "22081010099";
    private const string kelasMahasiswa = "IF-26-PBO";

    private readonly string noTransaksi;
    private readonly Pelanggan pelanggan;
    private readonly List<ItemBelanja> daftarItem;
    private int uangBayar;
    private int poinDidapat;

    public Transaksi(string noTransaksi, Pelanggan pelanggan)
    {
        this.noTransaksi = noTransaksi;
        this.pelanggan = pelanggan;
        this.daftarItem = new List<ItemBelanja>();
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
            "Total Tagihan         : Rp " + Barang.FormatRupiah(HitungTotalTagihan()),
            "Uang Dibayar          : Rp " + Barang.FormatRupiah(this.uangBayar),
            "Uang Kembalian        : Rp " + Barang.FormatRupiah(HitungKembalian()),
            "Poin Transaksi Ini    : +" + Barang.FormatRupiah(this.poinDidapat) + " poin"
        };
        if (this.pelanggan != null)
        {
            baris.Add("Status Pelanggan      : " + this.pelanggan.GetRingkasanStatus());
        }
        return baris;
    }

    public string GetNoTransaksi() => this.noTransaksi;
    public int GetUangBayar() => this.uangBayar;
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

    // Cek IsLayakJual() secara polimorfik sebelum memeriksa stok!
    public bool TambahItem(Barang barang, int kuantitas)
    {
        if (barang == null || kuantitas <= 0) return false;
        if (!barang.IsLayakJual()) return false;
        int totalQtyBarangIni = kuantitas + HitungQtyDiKeranjang(barang);
        if (!barang.IsStokCukup(totalQtyBarangIni)) return false;
        this.daftarItem.Add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public bool TambahItem(Barang barang)
    {
        return TambahItem(barang, 1);
    }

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

    public bool IsPembayaranCukup() => this.daftarItem.Count > 0 && this.uangBayar >= HitungTotalTagihan();

    public int HitungKembalian()
    {
        int total = HitungTotalTagihan();
        return this.uangBayar >= total ? this.uangBayar - total : 0;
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
            this.poinDidapat = this.pelanggan.ProsesPoinBelanja(HitungTotalTagihan());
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
        for (int i = 0; i < this.daftarItem.Count; i++) this.daftarItem[i].TampilkanBarisItem(i + 1);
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
            sb.Append("Kasir / Engine        : PBO " + VERSI_PROGRAM + " (Polimorfisme Dinamis: Dynamic Dispatch)\n");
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
                    b.GetNama(), item.GetKuantitas(),
                    Barang.FormatRupiah(b.HitungHargaJual()),
                    Barang.FormatRupiah(item.HitungSubtotal())));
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

// ============================================================================
// KASIR CONTROLLER
// ============================================================================

class Kasir
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM = "Versi 3c20";
    private const string namaMahasiswa = "Budi Santoso";
    private const string npmMahasiswa = "22081010099";
    private const string kelasMahasiswa = "IF-26-PBO";

    private const int InputValid = 1;
    private const int InputInvalid = 0;
    private const int InputEof = -1;

    private readonly string prefixTransaksi;
    private readonly List<Barang> etalase;
    private readonly List<Pelanggan> daftarPelanggan;
    private readonly Queue<string> antrianToken;
    private int totalPelangganTerlayani;
    private int totalOmsetShift;

    public Kasir(string prefixTransaksi)
    {
        this.prefixTransaksi = prefixTransaksi;
        this.etalase = new List<Barang>();
        this.daftarPelanggan = new List<Pelanggan>();
        this.antrianToken = new Queue<string>();
        InisialisasiKatalog();
        InisialisasiPelanggan();
    }

    // 4 barang baseline mewakili: Normal, Diskon Dekat Kadaluarsa, Diskon Rusak Ringan, & Expired
    private void InisialisasiKatalog()
    {
        this.etalase.Clear();
        this.etalase.Add(new BarangKonsumsi("BRG01", "Beras Ramos Pandan Wangi 5 kg",
            "Sembako", 68000, 25, "15-10-2027"));
        this.etalase.Add(new BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg",
            "Sembako", 28000, 50, "10-12-2026"));
        this.etalase.Add(new BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml",
            "Perlengkapan Mandi", 24000, 25, "RUSAK_RINGAN"));
        this.etalase.Add(new BarangKonsumsi("BRG09", "Air Mineral Galon 19 L",
            "Minuman", 20000, 20, "01-11-2026"));
    }

    private void InisialisasiPelanggan()
    {
        this.daftarPelanggan.Clear();
        this.daftarPelanggan.Add(new PelangganReguler("PLG-01", "Ibu Sari"));
        this.daftarPelanggan.Add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        this.daftarPelanggan.Add(new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"));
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
        Console.Write("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        if (BacaBilanganBulat(out int pilihan) != InputValid) return false;
        return pilihan == 1;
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
        Console.Write("Masukkan Kode SKU Barang (misal BRG01): ");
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

    public void TampilkanHeaderProgram()
    {
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c20)");
        Console.WriteLine("     PBO ENGINE: POLIMORFISME DINAMIS (@OVERRIDE & DYNAMIC METHOD DISPATCH)");
        Console.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("Identitas Pengembang : " + NAMA_PENGEMBANG);
        Console.WriteLine(new string('-', 82));
        Console.WriteLine("Identitas Mahasiswa  :");
        Console.WriteLine("Nama          : " + namaMahasiswa);
        Console.WriteLine("NPM           : " + npmMahasiswa);
        Console.WriteLine("Kelas         : " + kelasMahasiswa);
        Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
        Console.WriteLine(new string('-', 82));
    }

    public void TampilkanFooterProgram()
    {
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        Console.WriteLine("         Program Kasir 3c20 Selesai Dieksekusi dengan Bersih & Tertib.");
        Console.WriteLine("Pengembang : " + NAMA_PENGEMBANG);
        Console.WriteLine($"Mahasiswa  : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}");
        Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
        Console.WriteLine(new string('=', 82));
    }

    public void TampilkanDetailKatalog()
    {
        Console.WriteLine("\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):");
        Console.WriteLine(new string('-', 82));
        foreach (var b in this.etalase)
        {
            b.TampilkanDetail();
            Console.WriteLine(new string('-', 82));
        }
    }

    public void TampilkanDaftarPelanggan()
    {
        Console.WriteLine("\nDAFTAR PELANGGAN TERDAFTAR:");
        Console.WriteLine(new string('-', 69));
        Console.WriteLine("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
        Console.WriteLine(new string('-', 69));
        for (int i = 0; i < this.daftarPelanggan.Count; i++)
        {
            Console.Write(string.Format(CultureInfo.InvariantCulture, "| {0,2} ", i + 1));
            this.daftarPelanggan[i].TampilkanInfo();
        }
        Console.WriteLine(new string('-', 69));
    }

    public void TampilkanTabelEtalase()
    {
        Console.WriteLine("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
        Console.WriteLine(new string('-', 118));
        Console.WriteLine("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |");
        Console.WriteLine(new string('-', 118));
        for (int i = 0; i < this.etalase.Count; i++) this.etalase[i].TampilkanBaris(i + 1);
        Console.WriteLine(new string('-', 118));
    }

    public int ProsesSatuPelanggan(int noUrutTransaksi)
    {
        Console.WriteLine($"\n>>> MEMULAI TRANSAKSI KONSUMEN #{noUrutTransaksi} <<<");
        var pelangganDipilih = PilihPelanggan();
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
            int kekurangan = trx.HitungTotalTagihan() - trx.GetUangBayar();
            Console.WriteLine($"[PERINGATAN] Uang kurang sebesar Rp {Barang.FormatRupiah(kekurangan)}! Silakan bayar pas atau lebih.");
        }

        trx.ProsesPelunasan();
        trx.CetakStruk();
        trx.EksporNotaBerkas("struk_" + trx.GetNoTransaksi() + ".txt");
        return trx.HitungTotalTagihan();
    }

    public void TampilkanRekapitulasiShift()
    {
        Console.WriteLine();
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN");
        Console.WriteLine(new string('=', 82));
        Console.WriteLine($"Total Pelanggan Terlayani : {this.totalPelangganTerlayani} Orang");
        Console.WriteLine($"Total Omset Penjualan     : Rp {Barang.FormatRupiah(this.totalOmsetShift)}");
        Console.WriteLine("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        Console.WriteLine(new string('-', 95));
        Console.WriteLine("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |");
        Console.WriteLine(new string('-', 95));
        for (int i = 0; i < this.etalase.Count; i++)
        {
            var b = this.etalase[i];
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                "| {0,2} | {1,-6} | {2,-44} | {3,-18} | {4,9} |",
                i + 1, b.GetKode(), b.GetNama(), b.GetKategori(), b.GetStok()));
        }
        Console.WriteLine(new string('-', 95));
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

class Program_Kasir_3c20
{
    static void Main(string[] args)
    {
        Kasir kasir = new Kasir("TRX261201-");
        kasir.JalankanShift();
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Perbedaan Overloading (3c10) vs Overriding & Dynamic Dispatch (3c20):
 *    - Overloading memilih method saat kompilasi berdasarkan jumlah/tipe argumen.
 *    - Dynamic Dispatch memilih method saat runtime berdasarkan objek nyatanya
 *      (`BarangKonsumsi` vs `BarangRumahTangga`) meskipun referensi di `etalase`
 *      bertipe `Barang`.
 *
 * 2. Kenapa `TanggalReferensi` Dibuat Tetap (`new DateTime(2026, 12, 1)`):
 *    - Agar pengujian deterministik dan paritas 9 bahasa menghasilkan status layak jual
 *      serta diskon yang 100% konsisten kapan pun program diuji, tanpa terpengaruh
 *      jam sistem `DateTime.Today`.
 *
 * 3. Catatan Teknis & Pembeda Bahasa (C# .NET 8 vs Java & C++):
 *    - Di Java, semua method non-`final`/`static`/`private` otomatis bersifat virtual.
 *      Sebaliknya di C#, method bersifat *non-virtual* secara default! Keyword
 *      `public virtual` pada `Barang` dan `public override` pada subclass wajib
 *      ditulis eksplisit agar terjadi *dynamic dispatch*.
 *    - `EksporNotaBerkas` menggunakan `new UTF8Encoding(false)` agar berkas nota
 *      ditulis dalam UTF-8 tanpa BOM dan newline `\n` konsisten lintas OS.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menulis method bernama sama di subclass tanpa `override` (atau memakai `new`)
 *      -> memicu *method hiding* statis sehingga saat diakses lewat referensi `Barang`,
 *      method superclass yang tetap terpanggil!
 *    - Lupa mengganti `barang.GetHarga()` dengan `barang.HitungHargaJual()` di dalam
 *      `ItemBelanja.HitungSubtotal()`, sehingga diskon dinamis tidak masuk ke total.
 *    - Menuliskan `if (b is BarangKonsumsi)` di dalam `Transaksi` — padahal cukup
 *      memanggil `b.IsLayakJual()` dan `b.HitungHargaJual()` secara polimorfik!
 * ============================================================================
 */
