/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10 (C#)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.cs
 * Versi Program : Versi 3a10 (C# 5 / .NET Framework 4.8 csc.exe)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tersebar di
 * 5 array paralel terpisah (kode[], nama[], kategori[], harga[], stok[]).
 * Kini seluruh karakteristik dan perilaku produk dibungkus ke dalam satu
 * entitas mandiri: Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & Data Hiding via Class `Barang`:
 *    Membungkus 5 atribut privat (kode, nama, kategori, harga, stok) agar
 *    tidak bisa dimanipulasi sembarangan dari luar class.
 * 2. Konstruktor Berparameter (Parameterized Constructor):
 *    Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat GetKode(), GetNama(), GetKategori(), GetHarga(),
 *    GetStok(), serta menjaga nilai stok via SetStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
 *    IsStokCukup(), KurangiStok(), dan TampilkanBaris().
 * 5. Koleksi Objek Berbasis `List<Barang>`:
 *    Menggantikan array paralel dengan koleksi dinamis dari System.Collections.Generic
 *    serta memanfaatkan reference semantics bawaan class C# untuk mutasi in-place.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai daftar pembantu
 *    prosedural sebelum dekomposisi objek transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (< 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan method Main() yang ringkas sebagai orkestrator tingkat tinggi.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding - Aturan 13):
 * - Pembungkus Namespace & Class: Di C++, fungsi bebas dapat berdiri langsung
 *   di level global; di C#, seluruh kode berada di dalam `namespace` dan `class`
 *   (dan deklarasi `class Barang { ... }` di C# TIDAK diakhiri titik koma `;`).
 * - Value vs Reference Semantics (`struct` vs `class`): Di C++, `class` bersifat
 *   value semantics secara default (`Barang target = etalase[i]` menyalin objek
 *   kecuali diberi `&` seperti `Barang& target`). Sebaliknya di C#, tipe `class`
 *   adalah REFERENCE TYPE: variabel `Barang target = etalase[idxBarang]` langsung
 *   merujuk ke objek asli di memori Heap sehingga mutasi stok bersifat in-place!
 * - Koleksi Dinamis: `List<Barang>` di C# (`System.Collections.Generic`) adalah
 *   padanan langsung dari `std::vector<Barang>` di C++.
 * - Output & Pemformatan: `Console.WriteLine()` + `string.Format("{0,-32}", ...)`
 *   di C# adalah padanan dari `std::cout <<` + `<iomanip>` di C++.
 * - Stream Abstrak & RAII: `TextWriter` berperan seperti `std::ostream&` di C++,
 *   sedangkan blok `using (StreamWriter ...)` adalah padanan RAII `std::ofstream`.
 * - Pointer vs Referensi `this`: C++ memakai `this->kode` (panah), sedangkan
 *   C# memakai `this.kode` (titik).
 * - Transisi Terminologi PBO: Variabel mandiri -> Field/Atribut milik objek;
 *   Prosedur/Fungsi -> Method perilaku milik Class (PascalCase di .NET).
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File & Class : PascalCase / PascalCase_Underscore (Barang, Program_Kasir_3a10)
 * - Methods      : PascalCase (GetKode, IsStokCukup, KurangiStok, JalankanSesiTransaksi)
 * - Constants    : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
 * - Fields/Vars  : camelCase (kode, nama, totalPelanggan, totalOmset)
 * Standar ini mengacu pada Microsoft .NET Framework Design Guidelines (PascalCase
 * untuk seluruh anggota publik class seperti Method agar konsisten di ekosistem .NET).
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Sesuai Microsoft .NET Guidelines (Aturan 4.3), konstanta sistem memakai
 * UPPER_SNAKE_CASE. Namun khusus identitas template mahasiswa di Main()
 * (namaMahasiswa, npmMahasiswa, kelasMahasiswa), penamaannya sengaja memakai
 * camelCase agar 100% patuh terhadap kontrak nama variabel template pada Aturan 12.
 * ============================================================================
 */

using System;
using System.Collections.Generic; // [Baru 3a10] Menyediakan List<T> sebagai wadah koleksi objek dinamis (padanan std::vector)
using System.IO;
using System.Text;

namespace WarungMakmurJaya
{
    // ========================================================================
    // BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
    // ========================================================================

    // [Baru 3a10] Blueprint objek Barang (Reference Type di memori Heap, tanpa ';' di akhir kurung)
    class Barang
    {
        // [Baru 3a10] Hak akses 'private' mengunci atribut agar aman dari ubahan langsung (Data Hiding)
        private string kode;
        private string nama;
        private string kategori;
        private int harga;
        private int stok;

        // Konstruktor berparameter: dipanggil otomatis saat 'new Barang(...)' dieksekusi
        public Barang(string kode, string nama, string kategori, int harga, int stok)
        {
            // [Baru 3a10] Kata kunci 'this.' membedakan field milik objek dari nama parameter yang sama
            this.kode = kode;
            this.nama = nama;
            this.kategori = kategori;
            this.harga = Math.Max(0, harga); // [Baru 3a10] Guarding via Math.Max(): padanan std::max() C++
            this.stok = Math.Max(0, stok);   // Guarding: stok awal minimal 0 unit
        }

        // Accessor Methods (Getters - PascalCase standar .NET): membaca field privat secara aman
        public string GetKode()
        {
            return this.kode;
        }

        public string GetNama()
        {
            return this.nama;
        }

        public string GetKategori()
        {
            return this.kategori;
        }

        public int GetHarga()
        {
            return this.harga;
        }

        public int GetStok()
        {
            return this.stok;
        }

        // Mutator Method (Setter Terproteksi): pintu resmi mengubah stok dengan validasi anti-negatif
        public void SetStok(int stokBaru)
        {
            if (stokBaru >= 0)
            {
                this.stok = stokBaru;
            }
            else
            {
                Console.WriteLine("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!");
            }
        }

        // Instance Behavior Methods: objek memeriksa dan memotong stok miliknya sendiri
        public bool IsStokCukup(int kuantitas)
        {
            return kuantitas > 0 && kuantitas <= this.stok;
        }

        public void KurangiStok(int kuantitas)
        {
            if (this.IsStokCukup(kuantitas))
            {
                this.stok -= kuantitas; // Mutasi langsung pada state internal objek ini di Heap
            }
        }

        // Delegasi cetak baris tabel: objek merapikan tampilannya sendiri secara simetris
        public void TampilkanBaris(int noUrut)
        {
            Console.WriteLine(string.Format("| {0,2} | {1,-6} | {2,-32} | {3,-18} | Rp {4,9} | {5,4} |",
                noUrut, this.kode, this.nama, this.kategori,
                Program_Kasir_3a10.FormatAngkaRibuan(this.harga), this.stok));
        }
    }

    class Program_Kasir_3a10
    {
        // Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
        private const int LEBAR_GARIS_UTAMA   = 80;
        private const int LEBAR_TABEL_ETALASE = 93;
        private const int LEBAR_TABEL_REKAP   = 97;
        private const int LEBAR_STRUK         = 60;
        private const int BATAS_STOK_KRITIS   = 10;

        // ====================================================================
        // UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
        // ====================================================================

        public static string FormatAngkaRibuan(long nominal)
        {
            bool negatif = (nominal < 0);
            long nilaiAbsolut = negatif ? -nominal : nominal;
            string strNominal = nilaiAbsolut.ToString();
            StringBuilder hasil = new StringBuilder();
            int hitung = 0;

            for (int i = strNominal.Length - 1; i >= 0; i--)
            {
                hasil.Insert(0, strNominal[i]);
                hitung++;
                if (hitung % 3 == 0 && i > 0)
                {
                    hasil.Insert(0, '.');
                }
            }
            return negatif ? ("-" + hasil.ToString()) : hasil.ToString();
        }

        public static string FormatRupiah(long nominal)
        {
            return "Rp " + FormatAngkaRibuan(nominal);
        }

        public static void CetakGarisPemisah(char karakter, int panjang)
        {
            Console.WriteLine(new string(karakter, panjang));
        }

        // ====================================================================
        // BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
        // ====================================================================

        public static void TampilkanHeaderProgram(string namaPengembang, string namaMahasiswa,
                                                  string npmMahasiswa, string kelasMahasiswa,
                                                  string versiProgram)
        {
            CetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
            Console.WriteLine("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)");
            Console.WriteLine("          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS");
            Console.WriteLine("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
            Console.WriteLine("                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026");
            CetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
            Console.WriteLine("Identitas Pengembang : " + namaPengembang);
            CetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
            Console.WriteLine("Identitas Mahasiswa  :");
            Console.WriteLine("Nama          : " + namaMahasiswa);
            Console.WriteLine("NPM           : " + npmMahasiswa);
            Console.WriteLine("Kelas         : " + kelasMahasiswa);
            Console.WriteLine("Versi Program : " + versiProgram);
            CetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
        }

        public static void TampilkanFooterProgram(string namaPengembang, string namaMahasiswa,
                                                  string npmMahasiswa, string kelasMahasiswa,
                                                  string versiProgram)
        {
            Console.WriteLine();
            CetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
            Console.WriteLine("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
            Console.WriteLine("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.");
            Console.WriteLine("Pengembang    : " + namaPengembang);
            Console.WriteLine("Mahasiswa     : " + namaMahasiswa + " | NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa);
            Console.WriteLine("Versi Program : " + versiProgram);
            CetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
        }

        public static List<Barang> InisialisasiEtalaseToko()
        {
            // [Baru 3a10] Satu koleksi List<Barang> menggantikan 5 array paralel lama
            List<Barang> etalase = new List<Barang>(4);

            // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
            etalase.Add(new Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50));
            etalase.Add(new Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30));
            etalase.Add(new Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70));
            etalase.Add(new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100));
            return etalase;
        }

        public static void TampilkanEtalase(List<Barang> etalase)
        {
            Console.WriteLine();
            Console.WriteLine("DAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
            CetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
            Console.WriteLine("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
            CetakGarisPemisah('-', LEBAR_TABEL_ETALASE);

            for (int i = 0; i < etalase.Count; i++)
            {
                // Delegasi: setiap objek Barang mencetak baris tabelnya sendiri
                etalase[i].TampilkanBaris(i + 1);
            }
            CetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
        }

        // ====================================================================
        // BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
        // ====================================================================

        public static int HitungQtyDiKeranjang(List<int> keranjangIndeks, List<int> keranjangQty, int idxBarang)
        {
            int total = 0;
            for (int i = 0; i < keranjangIndeks.Count; i++)
            {
                if (keranjangIndeks[i] == idxBarang)
                {
                    total += keranjangQty[i];
                }
            }
            return total;
        }

        public static string BuatNomorTransaksi(int noPelanggan)
        {
            return string.Format("TRX261117-{0:D3}", noPelanggan);
        }

        public static void CetakRingkasanKeranjang(List<Barang> etalase, List<int> keranjangIndeks,
                                                   List<int> keranjangQty, List<int> keranjangSubtotal,
                                                   int totalTagihan)
        {
            Console.WriteLine();
            Console.WriteLine("RINGKASAN KERANJANG BELANJA:");
            CetakGarisPemisah('-', 74);
            for (int i = 0; i < keranjangIndeks.Count; i++)
            {
                Barang item = etalase[keranjangIndeks[i]];
                Console.WriteLine(string.Format("{0}. {1,-32} x {2,3} @ {3,-10} = {4}",
                    i + 1, item.GetNama(), keranjangQty[i],
                    FormatRupiah(item.GetHarga()), FormatRupiah(keranjangSubtotal[i])));
            }
            CetakGarisPemisah('-', 74);
            Console.WriteLine("TOTAL TAGIHAN BELANJA : " + FormatRupiah(totalTagihan));
        }

        // [Baru 3a10] TextWriter menjadi tipe abstrak bersama untuk Console.Out dan StreamWriter (padanan std::ostream&)
        public static void TulisIsiStruk(TextWriter outWriter, string nomorTransaksi, string kasirBertugas,
                                         List<Barang> etalase, List<int> keranjangIndeks,
                                         List<int> keranjangQty, List<int> keranjangSubtotal,
                                         int totalTagihan, int uangBayar, int uangKembalian)
        {
            string garisSama = new string('=', LEBAR_STRUK);
            string garisStrip = new string('-', LEBAR_STRUK);

            outWriter.WriteLine(garisSama);
            outWriter.WriteLine("          STRUK PEMBELIAN WARUNG MAKMUR JAYA");
            outWriter.WriteLine("     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton");
            outWriter.WriteLine(garisSama);
            outWriter.WriteLine("No. Transaksi : " + nomorTransaksi);
            outWriter.WriteLine("Kasir         : " + kasirBertugas);
            outWriter.WriteLine(garisStrip);
            outWriter.WriteLine("Rincian Belanja:");

            for (int i = 0; i < keranjangIndeks.Count; i++)
            {
                Barang item = etalase[keranjangIndeks[i]];
                outWriter.WriteLine((i + 1) + ". " + item.GetNama());
                outWriter.WriteLine(string.Format("   {0} x {1,-11} = {2}",
                    keranjangQty[i], FormatRupiah(item.GetHarga()), FormatRupiah(keranjangSubtotal[i])));
            }

            outWriter.WriteLine(garisStrip);
            outWriter.WriteLine("Total Tagihan : " + FormatRupiah(totalTagihan));
            outWriter.WriteLine("Uang Dibayar  : " + FormatRupiah(uangBayar));
            outWriter.WriteLine("Uang Kembalian: " + FormatRupiah(uangKembalian));
            outWriter.WriteLine(garisSama);
            outWriter.WriteLine("Terima kasih telah berbelanja di Warung Makmur Jaya!");
            outWriter.WriteLine("Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026");
            outWriter.WriteLine(garisSama);
        }

        public static void EksporStrukKeBerkas(string namaBerkasStruk, string nomorTransaksi,
                                               string kasirBertugas, List<Barang> etalase,
                                               List<int> keranjangIndeks, List<int> keranjangQty,
                                               List<int> keranjangSubtotal, int totalTagihan,
                                               int uangBayar, int uangKembalian)
        {
            try
            {
                // [Baru 3a10] UTF8Encoding(false) menulis UTF-8 murni tanpa BOM sehingga identik dengan std::ofstream C++
                using (StreamWriter berkas = new StreamWriter(namaBerkasStruk, false, new UTF8Encoding(false)))
                {
                    TulisIsiStruk(berkas, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
                        keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian);
                    berkas.Flush();
                }
                Console.WriteLine("[INFO] Nota resmi berhasil diekspor ke '" + namaBerkasStruk + "'");
            }
            catch (IOException)
            {
                Console.WriteLine("[PERINGATAN] Gagal membuat berkas struk '" + namaBerkasStruk + "'.");
            }
        }

        public static int ProsesPembayaranTunai(int totalTagihan)
        {
            while (true)
            {
                Console.Write("Masukkan Uang Tunai Pembayaran (Rp): ");
                string rawInput = Console.ReadLine();
                if (rawInput == null)
                {
                    return totalTagihan;
                }

                int uangBayar;
                if (!int.TryParse(rawInput.Trim(), out uangBayar))
                {
                    Console.WriteLine("[PERINGATAN] Nominal pembayaran harus berupa angka!");
                    continue;
                }

                if (uangBayar < totalTagihan)
                {
                    int selisihKurang = totalTagihan - uangBayar;
                    Console.WriteLine("[PERINGATAN] Uang kurang sebesar " + FormatRupiah(selisihKurang)
                        + "! Silakan bayar pas atau lebih.");
                    continue;
                }
                return uangBayar;
            }
        }

        // ====================================================================
        // BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
        // ====================================================================

        public static int JalankanSesiTransaksi(int noPelanggan, List<Barang> etalase, string kasirBertugas)
        {
            Console.WriteLine();
            Console.WriteLine(">>> MEMULAI TRANSAKSI KONSUMEN #" + noPelanggan + " <<<");

            // Daftar pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
            List<int> keranjangIndeks = new List<int>();
            List<int> keranjangQty = new List<int>();
            List<int> keranjangSubtotal = new List<int>();
            int jumlahProduk = etalase.Count;

            while (true)
            {
                TampilkanEtalase(etalase);
                Console.Write("Pilih Nomor Barang (1-" + jumlahProduk + ") atau 0 untuk Selesai: ");
                string rawPilihan = Console.ReadLine();
                if (rawPilihan == null)
                {
                    break;
                }

                int pilihan;
                if (!int.TryParse(rawPilihan.Trim(), out pilihan))
                {
                    Console.WriteLine("[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-" + jumlahProduk + ".");
                    continue;
                }

                if (pilihan == 0)
                {
                    if (keranjangIndeks.Count == 0)
                    {
                        Console.WriteLine("[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.");
                        continue;
                    }
                    break;
                }

                if (pilihan < 1 || pilihan > jumlahProduk)
                {
                    Console.WriteLine("[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-" + jumlahProduk + ".");
                    continue;
                }

                int idxBarang = pilihan - 1;
                // [Baru 3a10] Karena Barang adalah 'class' (Reference Type), target menunjuk langsung ke objek asli di Heap
                Barang target = etalase[idxBarang];

                Console.Write("Masukkan Kuantitas Beli untuk [" + target.GetNama() + "]: ");
                string rawQty = Console.ReadLine();
                if (rawQty == null)
                {
                    break;
                }

                int qtyBeli;
                if (!int.TryParse(rawQty.Trim(), out qtyBeli))
                {
                    Console.WriteLine("[PERINGATAN] Kuantitas harus berupa angka bulat positif!");
                    continue;
                }

                if (qtyBeli <= 0)
                {
                    Console.WriteLine("[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.");
                    continue;
                }

                int qtySudahDiKeranjang = HitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang);
                if (!target.IsStokCukup(qtySudahDiKeranjang + qtyBeli))
                {
                    int sisaEfektif = target.GetStok() - qtySudahDiKeranjang;
                    Console.WriteLine("[GALAT] Stok tidak mencukupi! Sisa stok [" + target.GetNama()
                        + "] adalah " + sisaEfektif + ".");
                    continue;
                }

                keranjangIndeks.Add(idxBarang);
                keranjangQty.Add(qtyBeli);
                keranjangSubtotal.Add(target.GetHarga() * qtyBeli);
                Console.WriteLine("[OK] " + qtyBeli + " unit [" + target.GetNama()
                    + "] berhasil dimasukkan ke keranjang belanja.");
            }

            if (keranjangIndeks.Count == 0)
            {
                return 0;
            }

            int totalTagihan = 0;
            for (int i = 0; i < keranjangSubtotal.Count; i++)
            {
                totalTagihan += keranjangSubtotal[i];
            }

            CetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan);
            int uangBayar = ProsesPembayaranTunai(totalTagihan);
            int uangKembalian = uangBayar - totalTagihan;

            // Mutasi stok in-place langsung pada objek di Heap
            for (int i = 0; i < keranjangIndeks.Count; i++)
            {
                Barang target = etalase[keranjangIndeks[i]];
                target.KurangiStok(keranjangQty[i]);
            }

            string nomorTransaksi = BuatNomorTransaksi(noPelanggan);
            string namaBerkasStruk = "struk_" + nomorTransaksi + ".txt";

            Console.WriteLine();
            TulisIsiStruk(Console.Out, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
                keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian);
            EksporStrukKeBerkas(namaBerkasStruk, nomorTransaksi, kasirBertugas, etalase,
                keranjangIndeks, keranjangQty, keranjangSubtotal,
                totalTagihan, uangBayar, uangKembalian);
            return totalTagihan;
        }

        public static int KonfirmasiPelangganBerikutnya()
        {
            while (true)
            {
                Console.WriteLine();
                Console.Write("Apakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
                string rawPilihan = Console.ReadLine();
                if (rawPilihan == null)
                {
                    return 0;
                }

                int pilihan;
                if (!int.TryParse(rawPilihan.Trim(), out pilihan))
                {
                    Console.WriteLine("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.");
                    continue;
                }
                if (pilihan == 0 || pilihan == 1)
                {
                    return pilihan;
                }
                Console.WriteLine("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).");
            }
        }

        public static void CetakLaporanRekapitulasiShift(int totalPelanggan, int totalOmset, List<Barang> etalase)
        {
            Console.WriteLine();
            CetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
            Console.WriteLine("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
            CetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
            Console.WriteLine("Total Pelanggan Terlayani : " + totalPelanggan + " Orang");
            Console.WriteLine("Total Omset Penjualan     : " + FormatRupiah(totalOmset));
            Console.WriteLine();
            Console.WriteLine("STATUS SISA STOK PADA OBJEK ETALASE:");
            CetakGarisPemisah('-', LEBAR_TABEL_REKAP);
            Console.WriteLine("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |");
            CetakGarisPemisah('-', LEBAR_TABEL_REKAP);

            for (int i = 0; i < etalase.Count; i++)
            {
                Barang item = etalase[i];
                string statusStok = (item.GetStok() <= BATAS_STOK_KRITIS) ? "STOK KRITIS" : "Aman";
                Console.WriteLine(string.Format("| {0,2} | {1,-6} | {2,-32} | {3,-18} | {4,9} | {5,-11} |",
                    i + 1, item.GetKode(), item.GetNama(), item.GetKategori(), item.GetStok(), statusStok));
            }
            CetakGarisPemisah('-', LEBAR_TABEL_REKAP);
        }

        // ====================================================================
        // BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
        // ====================================================================

        static void Main()
        {
            const string namaPengembang = "Rakhmat Dedi G";
            const string namaMahasiswa  = "Budi Santoso";
            const string npmMahasiswa   = "22081010099";
            const string kelasMahasiswa = "IF-26-PBO";
            const string versiProgram   = "Versi 3a10";

            TampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
            List<Barang> etalase = InisialisasiEtalaseToko();

            int totalPelanggan = 0;
            int totalOmset = 0;
            int lanjutSesi = 1;

            do
            {
                totalPelanggan++;
                totalOmset += JalankanSesiTransaksi(totalPelanggan, etalase, namaPengembang);
                lanjutSesi = KonfirmasiPelangganBerikutnya();
            } while (lanjutSesi == 1);

            CetakLaporanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
            TampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
        }
    }
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - Main() menyiapkan identitas pengembang & template mahasiswa, mencetak Header,
 *      lalu memanggil InisialisasiEtalaseToko() untuk melahirkan 4 objek `Barang`
 *      ke dalam `List<Barang> etalase`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan via JalankanSesiTransaksi():
 *      * Menampilkan etalase menggunakan delegasi `etalase[i].TampilkanBaris()`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan kecukupan
 *        stok langsung melalui method objek `target.IsStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar nominal >= total tagihan.
 *      * Memotong stok objek asli di Heap lewat `target.KurangiStok(qty)`.
 *      * Mencetak struk ke terminal via `Console.Out` dan mengekspornya ke berkas
 *        `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), CetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS) dan
 *      TampilkanFooterProgram() menutup eksekusi program dengan tertib.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21):
 *    - `using System.Collections.Generic;` (`List<Barang>`):
 *      Menggantikan array statis `Barang[]` yang ukurannya kaku. `List<Barang>`
 *      bertumbuh dinamis di memori Heap setiap kali `.Add()` dipanggil, persis
 *      seperti `std::vector<Barang>` di C++ dan `ArrayList<Barang>` di Java.
 *    - `class Barang` (Reference Type) vs `struct` (Value Type) & C++:
 *      Di C#, membagi desain tipe menjadi `class` (disimpan di Heap, disalin
 *      referensinya) dan `struct` (disimpan di Stack/inline, disalin nilainya).
 *      Karena `Barang` adalah `class`, maka `Barang target = etalase[idx]`
 *      otomatis merujuk objek asli (setara `Barang& target` di C++).
 *    - Enkapsulasi & Data Hiding (`private` Fields + `public` PascalCase Methods):
 *      Menyembunyikan 5 field privat agar tidak dapat dimodifikasi ilegal dari
 *      luar class, sekaligus melatih standar .NET PascalCase pada method publik.
 *    - `Math.Max(0, stok)` & `TextWriter` Abstrak:
 *      `Math.Max` melindungi state awal dari angka negatif (padanan `std::max`),
 *      sementara `TextWriter` menyatukan penulisan nota ke layar (`Console.Out`)
 *      maupun berkas (`StreamWriter`) tanpa menduplikasi logika tata letak struk.
 *    - `new UTF8Encoding(false)` & Kompatibilitas C# 5 (`csc.exe` v4.8):
 *      `Encoding.UTF8` bawaan .NET menulis 3-byte BOM (`EF BB BF`) di awal file;
 *      memakai `new UTF8Encoding(false)` menghasilkan berkas UTF-8 bersih tanpa
 *      BOM agar identik byte-for-byte dengan `std::ofstream` C++. Kode juga
 *      menghindari sintaks C# 6+ (`$"..."`, `=>`) agar mulus dikompilasi `csc.exe`.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menggunakan `$"..."` (String Interpolation) atau `=>` pada Compiler C# 5:
 *      Akan langsung gagal kompilasi pada `csc.exe` .NET Framework 4.x klasik!
 *      Gunakan `string.Format(...)` atau concatenation `+` serta blok `{ return ...; }`.
 *    - Memakai `Encoding.UTF8` Saat Membandingkan Byte Berkas Struk dengan C++:
 *      Kehadiran 3 byte BOM membuat ukuran berkas `.txt` C# lebih besar 3 byte
 *      dari output C++, sehingga selalu pakai `new UTF8Encoding(false)`.
 *    - Lupa Deklarasi Variabel `out` Sebelum `int.TryParse` di C# 5:
 *      Fitur inline `int.TryParse(s, out int x)` baru hadir di C# 7; di C# 5
 *      variabel `int x;` wajib dideklarasikan terlebih dahulu sebelum pemanggilan.
 *    - Menutup `Console.Out` Secara Tidak Sengaja:
 *      Jangan membungkus `Console.Out` dalam blok `using (...)`, karena `Dispose()`
 *      akan memutus aliran stdout aplikasi secara permanen.
 * ============================================================================
 */
