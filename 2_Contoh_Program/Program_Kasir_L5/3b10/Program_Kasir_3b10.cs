/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (C#)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b10.cs
 * Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)
 *
 * Catatan Edukasi Standar Penamaan Internasional (.NET Guidelines):
 * - Class & Method : PascalCase -> BarangKonsumsi, TampilkanDetail
 * - Field Privat   : _camelCase -> _tanggalKadaluarsa, _kondisiKemasan
 * ============================================================================
 */

using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Text;

class Barang
{
    private readonly string _kode;
    private readonly string _nama;
    private readonly string _kategori;
    private readonly int _harga;
    private int _stok;

    public static string FormatRupiah(long nominal)
    {
        if (nominal == 0) return "0";
        bool negatif = nominal < 0;
        string teks = Math.Abs(nominal).ToString(CultureInfo.InvariantCulture);
        var sb = new StringBuilder();
        int hitung = 0;
        for (int i = teks.Length - 1; i >= 0; i--)
        {
            sb.Append(teks[i]);
            hitung++;
            if (hitung % 3 == 0 && i > 0) sb.Append('.');
        }
        char[] arr = sb.ToString().ToCharArray();
        Array.Reverse(arr);
        string hasil = new string(arr);
        return negatif ? ("-" + hasil) : hasil;
    }

    public Barang(string kode, string nama, string kategori, int harga, int stok)
    {
        _kode = kode;
        _nama = nama;
        _kategori = kategori;
        _harga = Math.Max(0, harga);
        _stok = Math.Max(0, stok);
    }

    public string GetKode() => _kode;
    public string GetNama() => _nama;
    public string GetKategori() => _kategori;
    public int GetHarga() => _harga;
    public int GetStok() => _stok;

    public void SetStok(int stokBaru)
    {
        if (stokBaru >= 0) _stok = stokBaru;
    }

    public bool IsStokCukup(int kuantitas) => kuantitas > 0 && kuantitas <= _stok;

    public void KurangiStok(int kuantitas)
    {
        if (IsStokCukup(kuantitas)) _stok -= kuantitas;
    }

    public virtual string GetJenisSubclass() => "Barang";

    public void TampilkanBaris(int noUrut)
    {
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "| {0,2} | {1,-6} | {2,-40} | {3,-18} | {4,-17} | Rp {5,9} | {6,4} |",
            noUrut, _kode, _nama, _kategori, GetJenisSubclass(), FormatRupiah(_harga), _stok));
    }

    public virtual void TampilkanDetail()
    {
        Console.WriteLine($"Kode            : {_kode}");
        Console.WriteLine($"Nama            : {_nama}");
        Console.WriteLine($"Kategori        : {_kategori}");
        Console.WriteLine($"Harga           : Rp {FormatRupiah(_harga)} (Stok: {_stok})");
    }
}

class BarangKonsumsi : Barang
{
    private readonly string _tanggalKadaluarsa;

    public BarangKonsumsi(string kode, string nama, string kategori, int harga, int stok, string tanggalKadaluarsa)
        : base(kode, nama, kategori, harga, stok)
    {
        _tanggalKadaluarsa = tanggalKadaluarsa;
    }

    public string GetTanggalKadaluarsa() => _tanggalKadaluarsa;

    public bool IsMendekatiKadaluarsa(int sisaHariAmbang)
    {
        if (!DateTime.TryParseExact(_tanggalKadaluarsa, "dd-MM-yyyy", CultureInfo.InvariantCulture,
                DateTimeStyles.None, out DateTime tglExp))
        {
            return false;
        }
        double sisaHari = (tglExp.Date - DateTime.Today).TotalDays;
        return sisaHari <= sisaHariAmbang;
    }

    public override string GetJenisSubclass() => "BarangKonsumsi";

    public override void TampilkanDetail()
    {
        base.TampilkanDetail();
        Console.WriteLine($"Tgl. Kadaluarsa : {_tanggalKadaluarsa}");
        if (IsMendekatiKadaluarsa(30))
        {
            Console.WriteLine("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!");
        }
    }
}

class BarangRumahTangga : Barang
{
    private string _kondisiKemasan;

    private static bool IsKondisiValid(string kondisi) =>
        kondisi == "BAIK" || kondisi == "RUSAK_RINGAN" || kondisi == "RUSAK_BERAT";

    public BarangRumahTangga(string kode, string nama, string kategori, int harga, int stok, string kondisiKemasan)
        : base(kode, nama, kategori, harga, stok)
    {
        _kondisiKemasan = IsKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
    }

    public string GetKondisiKemasan() => _kondisiKemasan;

    public void SetKondisiKemasan(string kondisi)
    {
        if (IsKondisiValid(kondisi)) _kondisiKemasan = kondisi;
    }

    public override string GetJenisSubclass() => "BarangRumahTangga";

    public override void TampilkanDetail()
    {
        base.TampilkanDetail();
        Console.WriteLine($"Kondisi Kemasan : {_kondisiKemasan}");
    }
}

class ItemBelanja
{
    private readonly Barang _barang;
    private readonly int _kuantitas;

    public ItemBelanja(Barang barang, int kuantitas)
    {
        _barang = barang;
        _kuantitas = Math.Max(0, kuantitas);
    }

    public Barang GetBarang() => _barang;
    public int GetKuantitas() => _kuantitas;
    public int HitungSubtotal() => _barang != null ? _barang.GetHarga() * _kuantitas : 0;

    public void TampilkanBarisItem(int noUrut)
    {
        if (_barang == null) return;
        Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
            "{0}. {1,-40} x {2,3} @ Rp {3,7} = Rp {4,9}",
            noUrut, _barang.GetNama(), _kuantitas,
            Barang.FormatRupiah(_barang.GetHarga()),
            Barang.FormatRupiah(HitungSubtotal())));
    }
}

class Transaksi
{
    private const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    private const string VERSI_PROGRAM = "Versi 3b10";
    private const string NamaMahasiswa = "Budi Santoso";
    private const string NpmMahasiswa = "22081010099";
    private const string KelasMahasiswa = "IF-26-PBO";

    private readonly string _noTransaksi;
    private readonly List<ItemBelanja> _daftarItem = new List<ItemBelanja>();
    private int _uangBayar;

    public Transaksi(string noTransaksi) => _noTransaksi = noTransaksi;

    public string GetNoTransaksi() => _noTransaksi;
    public int GetUangBayar() => _uangBayar;
    public void SetUangBayar(int nominal) => _uangBayar = nominal >= 0 ? nominal : 0;
    public bool IsKeranjangKosong() => _daftarItem.Count == 0;

    public bool TambahItem(Barang barang, int kuantitas)
    {
        if (barang == null || kuantitas <= 0) return false;
        int totalQty = kuantitas;
        foreach (var item in _daftarItem)
        {
            if (ReferenceEquals(item.GetBarang(), barang)) totalQty += item.GetKuantitas();
        }
        if (!barang.IsStokCukup(totalQty)) return false;
        _daftarItem.Add(new ItemBelanja(barang, kuantitas));
        return true;
    }

    public int HitungTotalTagihan()
    {
        int total = 0;
        foreach (var item in _daftarItem) total += item.HitungSubtotal();
        return total;
    }

    public bool IsPembayaranCukup() => !IsKeranjangKosong() && _uangBayar >= HitungTotalTagihan();
    public int HitungKembalian()
    {
        int total = HitungTotalTagihan();
        return _uangBayar >= total ? (_uangBayar - total) : 0;
    }

    public void ProsesPelunasan()
    {
        if (!IsPembayaranCukup()) return;
        foreach (var item in _daftarItem) item.GetBarang()?.KurangiStok(item.GetKuantitas());
    }

    public void CetakRingkasanKeranjang()
    {
        Console.WriteLine("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        Console.WriteLine(new string('-', 78));
        for (int i = 0; i < _daftarItem.Count; i++) _daftarItem[i].TampilkanBarisItem(i + 1);
        Console.WriteLine(new string('-', 78));
        Console.WriteLine($"TOTAL TAGIHAN BELANJA : Rp {Barang.FormatRupiah(HitungTotalTagihan())}");
    }

    public void CetakStruk()
    {
        Console.WriteLine("\n" + new string('=', 78));
        Console.WriteLine("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        Console.WriteLine(new string('=', 78));
        Console.WriteLine($"No. Transaksi         : {_noTransaksi}");
        Console.WriteLine("Waktu Transaksi       : 30/11/2026 14:00 WIB");
        Console.WriteLine(new string('-', 78));
        for (int i = 0; i < _daftarItem.Count; i++) _daftarItem[i].TampilkanBarisItem(i + 1);
        Console.WriteLine(new string('-', 78));
        Console.WriteLine($"Total Tagihan         : Rp {Barang.FormatRupiah(HitungTotalTagihan())}");
        Console.WriteLine($"Uang Dibayar          : Rp {Barang.FormatRupiah(_uangBayar)}");
        Console.WriteLine($"Uang Kembalian        : Rp {Barang.FormatRupiah(HitungKembalian())}");
        Console.WriteLine(new string('=', 78));
    }

    public void EksporNotaBerkas(string namaBerkas)
    {
        try
        {
            using var berkas = new StreamWriter(namaBerkas, false, new UTF8Encoding(false));
            berkas.NewLine = "\n";
            berkas.WriteLine(new string('=', 78));
            berkas.WriteLine("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
            berkas.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
            berkas.WriteLine(new string('=', 78));
            berkas.WriteLine($"No. Transaksi         : {_noTransaksi}");
            berkas.WriteLine("Waktu Transaksi       : 30/11/2026 14:00 WIB");
            berkas.WriteLine($"Kasir / Engine        : PBO {VERSI_PROGRAM} (Pewarisan: BarangKonsumsi & BarangRumahTangga)");
            berkas.WriteLine($"Identitas             : {NAMA_PENGEMBANG} | {NamaMahasiswa} ({NpmMahasiswa} / {KelasMahasiswa})");
            berkas.WriteLine(new string('-', 78));
            berkas.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-40}| {1,3} | {2,-12} | {3,-13}",
                "Nama Barang", "Qty", "Harga", "Subtotal"));
            berkas.WriteLine(new string('-', 78));
            foreach (var item in _daftarItem)
            {
                var b = item.GetBarang();
                berkas.WriteLine(string.Format(CultureInfo.InvariantCulture, "{0,-40}| {1,3} | Rp {2,9} | Rp {3,10}",
                    b.GetNama(), item.GetKuantitas(),
                    Barang.FormatRupiah(b.GetHarga()), Barang.FormatRupiah(item.HitungSubtotal())));
            }
            berkas.WriteLine(new string('-', 78));
            berkas.WriteLine($"Total Tagihan         : Rp {Barang.FormatRupiah(HitungTotalTagihan())}");
            berkas.WriteLine($"Uang Dibayar          : Rp {Barang.FormatRupiah(_uangBayar)}");
            berkas.WriteLine($"Uang Kembalian        : Rp {Barang.FormatRupiah(HitungKembalian())}");
            berkas.WriteLine(new string('=', 78));
            berkas.WriteLine("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
            berkas.WriteLine("                      Terima Kasih Atas Kunjungan Anda!");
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
    private const string VERSI_PROGRAM = "Versi 3b10";
    private const string NamaMahasiswa = "Budi Santoso";
    private const string NpmMahasiswa = "22081010099";
    private const string KelasMahasiswa = "IF-26-PBO";

    private readonly string _prefixTransaksi;
    private readonly List<Barang> _etalase = new List<Barang>();
    private int _totalPelanggan;
    private int _totalOmset;

    public Kasir(string prefixTransaksi)
    {
        _prefixTransaksi = prefixTransaksi;
        InisialisasiKatalog();
    }

    private void InisialisasiKatalog()
    {
        _etalase.Clear();
        _etalase.Add(new BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "BAIK"));
        _etalase.Add(new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "15-06-2027"));
        _etalase.Add(new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"));
        _etalase.Add(new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "05-12-2026"));
    }

    private int? BacaBilanganBulat(string prompt)
    {
        while (true)
        {
            Console.Write(prompt);
            string line = Console.ReadLine();
            if (line == null) return null;
            if (int.TryParse(line.Trim(), out int val)) return val;
            Console.WriteLine("[GALAT] Input harus berupa bilangan bulat!");
        }
    }

    public void TampilkanHeaderProgram()
    {
        Console.WriteLine(new string('=', 80));
        Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)");
        Console.WriteLine("        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)");
        Console.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        Console.WriteLine(new string('=', 80));
        Console.WriteLine($"Identitas Pengembang : {NAMA_PENGEMBANG}");
        Console.WriteLine(new string('-', 80));
        Console.WriteLine("Identitas Mahasiswa  :");
        Console.WriteLine($"Nama          : {NamaMahasiswa}");
        Console.WriteLine($"NPM           : {NpmMahasiswa}");
        Console.WriteLine($"Kelas         : {KelasMahasiswa}");
        Console.WriteLine($"Versi Program : {VERSI_PROGRAM}");
        Console.WriteLine(new string('-', 80));
    }

    public void TampilkanFooterProgram()
    {
        Console.WriteLine(new string('=', 80));
        Console.WriteLine("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        Console.WriteLine("         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.");
        Console.WriteLine($"Pengembang : {NAMA_PENGEMBANG}");
        Console.WriteLine($"Mahasiswa  : {NamaMahasiswa} | NPM: {NpmMahasiswa} | Kelas: {KelasMahasiswa}");
        Console.WriteLine($"Versi Program : {VERSI_PROGRAM}");
        Console.WriteLine(new string('=', 80));
    }

    public void TampilkanDetailKatalog()
    {
        Console.WriteLine("\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override TampilkanDetail):");
        Console.WriteLine(new string('-', 80));
        foreach (var b in _etalase)
        {
            b.TampilkanDetail();
            Console.WriteLine(new string('-', 80));
        }
    }

    public void TampilkanTabelEtalase()
    {
        Console.WriteLine("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
        Console.WriteLine(new string('-', 114));
        Console.WriteLine("| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |");
        Console.WriteLine(new string('-', 114));
        for (int i = 0; i < _etalase.Count; i++) _etalase[i].TampilkanBaris(i + 1);
        Console.WriteLine(new string('-', 114));
    }

    public int ProsesSatuPelanggan(int noUrut)
    {
        Console.WriteLine($"\n>>> MEMULAI TRANSAKSI KONSUMEN #{noUrut} <<<");
        var trx = new Transaksi($"{_prefixTransaksi}{noUrut:D3}");

        while (true)
        {
            TampilkanTabelEtalase();
            int? pilihan = BacaBilanganBulat($"Pilih Nomor Barang (1-{_etalase.Count}) atau 0 untuk Selesai: ");
            if (pilihan == null) return 0;
            if (pilihan == 0)
            {
                if (trx.IsKeranjangKosong())
                {
                    Console.WriteLine("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
                    continue;
                }
                break;
            }
            if (pilihan < 1 || pilihan > _etalase.Count)
            {
                Console.WriteLine($"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {_etalase.Count}.");
                continue;
            }
            var target = _etalase[pilihan.Value - 1];
            int? qty = BacaBilanganBulat($"Masukkan Kuantitas Beli untuk [{target.GetNama()}]: ");
            if (qty == null) return 0;
            if (qty <= 0)
            {
                Console.WriteLine("[GALAT] Kuantitas harus bilangan bulat positif!");
                continue;
            }
            if (!trx.TambahItem(target, qty.Value))
            {
                Console.WriteLine($"[GALAT] Stok tidak mencukupi! Sisa stok [{target.GetNama()}] adalah {target.GetStok()}.");
                continue;
            }
            Console.WriteLine($"[OK] {qty.Value} unit [{target.GetNama()}] berhasil dimasukkan ke keranjang belanja.");
        }

        trx.CetakRingkasanKeranjang();
        while (true)
        {
            int? bayar = BacaBilanganBulat("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            if (bayar == null) return 0;
            if (bayar < 0)
            {
                Console.WriteLine("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.");
                continue;
            }
            trx.SetUangBayar(bayar.Value);
            if (trx.IsPembayaranCukup()) break;
            int kekurangan = trx.HitungTotalTagihan() - trx.GetUangBayar();
            Console.WriteLine($"[PERINGATAN] Uang kurang sebesar Rp {Barang.FormatRupiah(kekurangan)}! Silakan bayar pas atau lebih.");
        }

        trx.ProsesPelunasan();
        trx.CetakStruk();
        trx.EksporNotaBerkas($"struk_{trx.GetNoTransaksi()}.txt");
        return trx.HitungTotalTagihan();
    }

    public void TampilkanRekapitulasiShift()
    {
        Console.WriteLine("\n" + new string('=', 80));
        Console.WriteLine("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        Console.WriteLine(new string('=', 80));
        Console.WriteLine($"Total Pelanggan Terlayani : {_totalPelanggan} Orang");
        Console.WriteLine($"Total Omset Penjualan     : Rp {Barang.FormatRupiah(_totalOmset)}");
        Console.WriteLine("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        Console.WriteLine(new string('-', 91));
        Console.WriteLine("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |");
        Console.WriteLine(new string('-', 91));
        for (int i = 0; i < _etalase.Count; i++)
        {
            var b = _etalase[i];
            Console.WriteLine(string.Format(CultureInfo.InvariantCulture,
                "| {0,2} | {1,-6} | {2,-40} | {3,-18} | {4,9} |",
                i + 1, b.GetKode(), b.GetNama(), b.GetKategori(), b.GetStok()));
        }
        Console.WriteLine(new string('-', 91));
    }

    public void JalankanShift()
    {
        TampilkanHeaderProgram();
        TampilkanDetailKatalog();
        while (true)
        {
            _totalPelanggan++;
            _totalOmset += ProsesSatuPelanggan(_totalPelanggan);
            int? lanjut = BacaBilanganBulat("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
            if (lanjut != 1) break;
        }
        TampilkanRekapitulasiShift();
        TampilkanFooterProgram();
    }
}

class Program_Kasir_3b10
{
    static void Main()
    {
        var kasir = new Kasir("TRX261130-");
        kasir.JalankanShift();
    }
}
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main -> Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *         -> tampilkanDetailKatalog() [uji @Override tampilkanDetail()]
 *         -> Loop Shift -> prosesSatuPelanggan() -> rekapitulasi & footer.
 *
 * 2. Catatan Teknis Pewarisan (Inheritance):
 *    - Subclass mewarisi seluruh method publik & perilaku superclass 'Barang'.
 *    - Konstruktor subclass wajib memanggil konstruktor induk (super / base)
 *      lebih dulu agar atribut privat induk terinisialisasi sempurna.
 *    - Upcasting: koleksi bertipe 'Barang' dapat menyimpan 'BarangKonsumsi' dan
 *      'BarangRumahTangga' tanpa perlu mengubah 'ItemBelanja' atau 'Transaksi'.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh perintah lain sebelum pemanggilan konstruktor induk (super/base).
 *    - Mengakses langsung atribut 'private' milik superclass dari subclass
 *      (seharusnya lewat getter seperti getHarga() atau getNama()).
 * ============================================================================
 */
