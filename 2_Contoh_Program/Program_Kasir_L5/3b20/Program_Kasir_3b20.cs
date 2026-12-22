/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b20 (C#)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b20.cs
 * Versi Program : Versi 3b20 (Pewarisan Lanjut: protected & Hierarki Pelanggan)
 *
 * Standar Penamaan Internasional (.NET Guidelines Microsoft):
 * - Class & Method : PascalCase -> BarangKonsumsi, PelangganMember, ProsesPoinBelanja
 * - Field protected/private : camelCase -> idPelanggan, noMember, poin
 * ============================================================================
 */

using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Text;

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

    public virtual string GetJenisSubclass() => "Barang";

    public void TampilkanBaris(int noUrut)
    {
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "| {0,2} | {1,-6} | {2,-44} | {3,-18} | {4,-17} | Rp {5,9} | {6,4} |",
            noUrut, this.kode, this.nama, this.kategori, GetJenisSubclass(), FormatRupiah(this.harga), this.stok));
    }

    public virtual void TampilkanDetail()
    {
        Console.WriteLine($"Kode            : {this.kode}");
        Console.WriteLine($"Nama            : {this.nama}");
        Console.WriteLine($"Kategori        : {this.kategori}");
        Console.WriteLine($"Harga           : Rp {FormatRupiah(this.harga)} (Stok: {this.stok})");
    }
}

class BarangKonsumsi : Barang
{
    private readonly string tanggalKadaluarsa;

    public BarangKonsumsi(string kode, string nama, string kategori, int harga, int stok, string tanggalKadaluarsa)
        : base(kode, nama, kategori, harga, stok)
    {
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    public string GetTanggalKadaluarsa() => this.tanggalKadaluarsa;

    public bool IsMendekatiKadaluarsa(int sisaHariAmbang)
    {
        if (DateTime.TryParseExact(this.tanggalKadaluarsa, "dd-MM-yyyy",
            CultureInfo.InvariantCulture, DateTimeStyles.None, out DateTime tglExp))
        {
            double selisihHari = (tglExp.Date - DateTime.Today).TotalDays;
            return selisihHari <= sisaHariAmbang;
        }
        return false;
    }

    public override string GetJenisSubclass() => "BarangKonsumsi";

    public override void TampilkanDetail()
    {
        Console.WriteLine($"[Konsumsi] {this.kode} - {this.nama}");
        Console.WriteLine($"Kategori        : {this.kategori} | Harga: Rp {FormatRupiah(this.harga)} | Stok: {this.stok}");
        Console.WriteLine($"Tgl. Kadaluarsa : {this.tanggalKadaluarsa}");
        if (IsMendekatiKadaluarsa(30))
        {
            Console.WriteLine("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!");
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

    public string GetKondisiKemasan() => this.kondisiKemasan;

    public void SetKondisiKemasan(string kondisi)
    {
        if (IsKondisiValid(kondisi))
        {
            this.kondisiKemasan = kondisi;
        }
    }

    public override string GetJenisSubclass() => "BarangRumahTangga";

    public override void TampilkanDetail()
    {
        Console.WriteLine($"[Rumah Tangga] {this.kode} - {this.nama}");
        Console.WriteLine($"Kategori        : {this.kategori} | Harga: Rp {FormatRupiah(this.harga)} | Stok: {this.stok}");
        Console.WriteLine($"Kondisi Kemasan : {this.kondisiKemasan}");
    }
}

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

class ItemBelanja
{
    private readonly Barang barang;
    private readonly int kuantitas;

    public ItemBelanja(Barang barang, int kuantitas)
    {
        this.barang = barang;
        this.kuantitas = Math.Max(0, kuantitas);
    }

    public Barang GetBarang() => this.barang;
    public int GetKuantitas() => this.kuantitas;

    public int HitungSubtotal() => this.barang == null ? 0 : this.barang.GetHarga() * this.kuantitas;

    public void TampilkanBarisItem(int noUrut)
    {
        if (this.barang == null) return;
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "{0}. {1,-44} x {2,3} @ Rp {3,7} = Rp {4,9}",
            noUrut, this.barang.GetNama(), this.kuantitas,
            Barang.FormatRupiah(this.barang.GetHarga()),
            Barang.FormatRupiah(HitungSubtotal())));
    }
}

class Transaksi
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM = "Versi 3b20";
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

    public bool TambahItem(Barang barang, int kuantitas)
    {
        if (barang == null || kuantitas <= 0) return false;
        int totalQty = kuantitas;
        foreach (var item in this.daftarItem)
        {
            if (ReferenceEquals(item.GetBarang(), barang)) totalQty += item.GetKuantitas();
        }
        if (!barang.IsStokCukup(totalQty)) return false;
        this.daftarItem.Add(new ItemBelanja(barang, kuantitas));
        return true;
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
        Console.WriteLine("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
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
        Console.WriteLine("Waktu Transaksi       : 30/11/2026 14:00 WIB");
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
            sb.Append("Waktu Transaksi       : 30/11/2026 14:00 WIB\n");
            sb.Append("Kasir / Engine        : PBO " + VERSI_PROGRAM + " (Pewarisan protected & Hierarki Pelanggan)\n");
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
                    b.GetNama(), item.GetKuantitas(), Barang.FormatRupiah(b.GetHarga()), Barang.FormatRupiah(item.HitungSubtotal())));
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

class Kasir
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM = "Versi 3b20";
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

    private void InisialisasiKatalog()
    {
        this.etalase.Clear();
        this.etalase.Add(new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK"));
        this.etalase.Add(new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "20-08-2027"));
        this.etalase.Add(new BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_RINGAN"));
        this.etalase.Add(new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "15-12-2026"));
    }

    private void InisialisasiPelanggan()
    {
        this.daftarPelanggan.Clear();
        this.daftarPelanggan.Add(new PelangganReguler("PLG-01", "Ibu Sari"));
        this.daftarPelanggan.Add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
    }

    private string BuatNomorTransaksi(int urutan) => $"{this.prefixTransaksi}{urutan:000}";

    private int BacaBilanganBulat(out int hasil)
    {
        hasil = 0;
        while (this.antrianToken.Count == 0)
        {
            string? baris = Console.ReadLine();
            if (baris == null) return InputEof;
            foreach (string token in baris.Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries))
                this.antrianToken.Enqueue(token);
        }
        string teks = this.antrianToken.Dequeue();
        if (int.TryParse(teks, NumberStyles.Integer, CultureInfo.InvariantCulture, out hasil))
            return InputValid;
        this.antrianToken.Clear();
        return InputInvalid;
    }

    private bool KonfirmasiLanjutSesi()
    {
        Console.Write("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        if (BacaBilanganBulat(out int pilihan) != InputValid) return false;
        return pilihan == 1;
    }

    private Pelanggan? PilihPelanggan()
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

    public void TampilkanHeaderProgram()
    {
        Console.WriteLine(new string('=', 82));
        Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b20)");
        Console.WriteLine("        PBO ENGINE: PROTECTED & HIERARKI PELANGGAN (REGULER VS MEMBER)");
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
        Console.WriteLine("         Program Kasir 3b20 Selesai Dieksekusi dengan Bersih & Tertib.");
        Console.WriteLine("Pengembang : " + NAMA_PENGEMBANG);
        Console.WriteLine($"Mahasiswa  : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}");
        Console.WriteLine("Versi Program : " + VERSI_PROGRAM);
        Console.WriteLine(new string('=', 82));
    }

    public void TampilkanDetailKatalog()
    {
        Console.WriteLine("\nINSPEKSI DETAIL SUBCLASS (AKSES ATRIBUT PROTECTED INDUK):");
        Console.WriteLine(new string('-', 82));
        foreach (var b in this.etalase)
        {
            b.TampilkanDetail();
            Console.WriteLine(new string('-', 82));
        }
    }

    public void TampilkanDaftarPelanggan()
    {
        Console.WriteLine("\nDAFTAR PELANGGAN TERDAFTAR (HIERARKI PELANGGAN):");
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
        Console.WriteLine("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
        Console.WriteLine(new string('-', 118));
        Console.WriteLine("| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |");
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
            Console.Write($"Pilih Nomor Barang (1-{this.etalase.Count}) atau 0 untuk Selesai: ");
            int statusPilihan = BacaBilanganBulat(out int pilihan);
            if (statusPilihan == InputEof) return 0;
            if (statusPilihan == InputInvalid)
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
                Console.WriteLine($"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {this.etalase.Count}.");
                continue;
            }
            var target = this.etalase[pilihan - 1];
            Console.Write($"Masukkan Kuantitas Beli untuk [{target.GetNama()}]: ");
            int statusQty = BacaBilanganBulat(out int qty);
            if (statusQty == InputEof) return 0;
            if (statusQty == InputInvalid || qty <= 0)
            {
                Console.WriteLine("[GALAT] Kuantitas harus bilangan bulat positif!");
                continue;
            }
            if (!trx.TambahItem(target, qty))
            {
                Console.WriteLine($"[GALAT] Stok tidak mencukupi! Sisa stok [{target.GetNama()}] adalah {target.GetStok()}.");
                continue;
            }
            Console.WriteLine($"[OK] {qty} unit [{target.GetNama()}] berhasil dimasukkan ke keranjang belanja.");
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

class Program_Kasir_3b20
{
    static void Main(string[] args)
    {
        Kasir kasir = new Kasir("TRX261130-");
        kasir.JalankanShift();
    }
}
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main -> Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *         -> tampilkanDetailKatalog() -> Loop Shift (pilihPelanggan -> Transaksi)
 *         -> prosesPelunasan() [kurangi stok + prosesPoinBelanja()]
 *         -> tampilkanRekapitulasiShift() -> tampilkanFooterProgram().
 *
 * 2. Catatan Teknis Visibilitas 'protected' vs 'private':
 *    - Atribut 'protected' pada superclass dapat diakses langsung oleh subclass
 *      tanpa harus melewati method getter.
 *    - Namun dari luar hierarki (seperti 'ItemBelanja' / 'Transaksi'), tetap
 *      biasakan memakai getter publik untuk menjaga abstraksi antarkelas.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menggunakan operator modulo '%' untuk menghitung poin alih-alih pembagian
 *      bulat '/' (seharusnya totalBelanja / 100, bukan totalBelanja % 100).
 *    - Lupa memanggil konstruktor induk (super / base) di konstruktor
 *      PelangganReguler maupun PelangganMember.
 * ============================================================================
 */
