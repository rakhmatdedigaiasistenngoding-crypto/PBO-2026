/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi C#
 * Bahasa       : C# (C# 5 / .NET Framework 4.8, Statically Typed)
 * Target UI    : WPF / .NET MAUI (Aplikasi Desktop Enterprise & Multiplatform)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c40:
 * Melanjutkan Versi 1c30 (keranjang statis multi-item), pada Versi 1c40 ini
 * sistem kasir berevolusi menangani LOGIKA BISNIS FINANSIAL LENGKAP sebelum
 * masuk ke materi Perulangan (Looping) di Versi 1d:
 * 1. Evaluasi Diskon Belanja menggunakan percabangan rentang (if-else).
 * 2. Pemilihan Metode Pembayaran diskrit menggunakan percabangan multi-arah
 *    (switch - case - break - default) beserta penentuan Biaya Admin.
 * 3. Operasi aritmetika tipe data campuran (int dan double) dengan pembulatan
 *    presisi Math.Round(..., MidpointRounding.AwayFromZero) & Convert.ToInt32().
 * 4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - MICROSOFT .NET):
 * Menurut panduan resmi Microsoft .NET Framework Design Guidelines:
 * 1. Nama Class, Method (seperti Main), Property, dan Namespace WAJIB memakai
 *    'PascalCase' (contoh: Program_Kasir_1c40, Main, WriteLine).
 * 2. Nama variabel lokal & parameter WAJIB memakai 'camelCase' (contoh:
 *    barangString, totalBelanjaKotor, biayaAdmin, uangKembalian).
 * 3. Konstanta di .NET umumnya memakai 'PascalCase' (atau 'UPPER_SNAKE_CASE'
 *    saat diselaraskan lintas bahasa seperti BATAS_MIN_DISKON).
 *    Catatan Kompromi Aturan 12 vs 4.3: Variabel identitas template
 *    (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *    memakai 'camelCase' agar seragam lintas 9 bahasa dan siap disunting
 *    nilainya secara langsung oleh mahasiswa.
 *
 * KLARIFIKASI PARADIGMA & KOMPARASI C++ (ATURAN 13):
 * - Struktur Pembungkus Class: Sama seperti Java dan berbeda dengan C++ yang
 *   bisa menulis fungsi int main() langsung di level global, C# 5 mewajibkan
 *   method 'static void Main()' berada di dalam sebuah 'class'. Namun di versi
 *   1c40 ini kita BELUM menerapkan PBO murni (tidak ada class model objek);
 *   seluruh eksekusi di Main() murni sekuensial-prosedural seperti C++.
 * - Output Terminal: 'Console.WriteLine()' adalah padanan langsung dari
 *   'cout << ... << endl;' di C++.
 * - Perbandingan String: Sama seperti C++, C# mengizinkan operator '==' untuk
 *   membandingkan isi dua string (value equality), tidak seperti Java.
 * - Kompatibilitas C# 5: Kode ini ditulis agar lolos mulus di compiler klasik
 *   csc.exe (.NET 4.8 / C# 5), sehingga memakai string.Format() / '+' (belum
 *   memakai fitur C# 6+ seperti interpolasi $"...").
 * - Transisi Terminologi PBO: Data lokal di dalam Main() saat ini masih berupa
 *   VARIABEL independen; pada Versi 3a nanti baru berevolusi menjadi ATRIBUT
 *   di dalam objek, dan blok logika dipecah menjadi fungsi / METHOD.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja dibatasi pada:
 * - 3 produk master (B001, B002, B003) tanpa atribut kemasan, ukuran, & stok.
 * - Keranjang statis 2 slot belanja (Slot 1 & Slot 2).
 * - Diskon tunggal (>= Rp 100.000 mendapat 5%) & 2 opsi metode bayar (Tunai, QRIS).
 * Mahasiswa wajib melengkapi inventaris, menambahkan atribut yang dihilangkan,
 * memperluas slot belanja, membuat diskon bertingkat (10% / 5% / 0%), menambah
 * metode Transfer Bank & Kartu Debit, serta validasi uang bayar kurang.
 */

using System; // Pustaka dasar .NET untuk I/O terminal (Console) serta utilitas Math & Convert

class Program_Kasir_1c40
{
    static void Main()
    {
        // ====================================================================
        // 0. WATERMARKING IDENTITAS & KONSTANTA BISNIS (ATURAN 12)
        // ====================================================================
        // Variabel template identitas resmi untuk Header & Footer terminal
        // Keyword 'const' di C# mengunci nilai konstan saat kompilasi (mirip const C++)
        const string namaPengembang = "Rakhmat Dedi G";
        const string namaMahasiswa  = "Budi Santoso";
        const string npmMahasiswa   = "22081010099";
        const string kelasMahasiswa = "IF-26-PBO";
        const string versiProgram   = "Versi 1c40";

        // Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE seragam lintas bahasa)
        const int    BATAS_MIN_DISKON  = 100000;
        const double TARIF_DISKON_5    = 0.05;
        const int    BIAYA_ADMIN_TUNAI = 0;
        const int    BIAYA_ADMIN_QRIS  = 1000;

        // ====================================================================
        // 1. MASTER DATA INVENTARIS (JAGGED ARRAY 2-DIMENSI)
        // ====================================================================
        // Matriks Teks: 3 baris produk x 4 kolom atribut dasar
        // Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
        // (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
        string[][] barangString = new string[][] {
            new string[] { "B001", "Beras Maknyuss", "Maknyuss", "Sembako" },
            new string[] { "B002", "Gula Pasir", "Gulaku", "Sembako" },
            new string[] { "B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako" }
        };

        // Matriks Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
        int[][] barangInt = new int[][] {
            new int[] { 75000 },
            new int[] { 18000 },
            new int[] { 28000 }
        };

        // ====================================================================
        // 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
        // ====================================================================
        // Console.WriteLine() mencetak teks plus baris baru (padanan cout << ... << endl di C++)
        Console.WriteLine("======================================================================");
        Console.WriteLine("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram + " (EDISI C#)");
        Console.WriteLine("Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja");
        Console.WriteLine("Pengembang / Kasir Resmi : " + namaPengembang);
        Console.WriteLine("======================================================================");
        Console.WriteLine("[IDENTITAS MAHASISWA]");
        Console.WriteLine("Kelas : " + kelasMahasiswa);
        Console.WriteLine("NPM   : " + npmMahasiswa);
        Console.WriteLine("Nama  : " + namaMahasiswa);
        Console.WriteLine("======================================================================");

        // ====================================================================
        // 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
        // ====================================================================
        // Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
        // matriks diakses manual via indeks [0], [1], dan [2].
        // Memakai string.Format() agar 100% kompatibel dengan compiler C# 5 (v4.8)
        Console.WriteLine("\nDAFTAR PRODUK PILIHAN DI ETALASE:");
        Console.WriteLine(string.Format("1. [{0}] {1} ({2}) [{3}] - Rp {4}",
            barangString[0][0], barangString[0][1], barangString[0][2], barangString[0][3], barangInt[0][0]));
        Console.WriteLine(string.Format("2. [{0}] {1} ({2}) [{3}] - Rp {4}",
            barangString[1][0], barangString[1][1], barangString[1][2], barangString[1][3], barangInt[1][0]));
        Console.WriteLine(string.Format("3. [{0}] {1} ({2}) [{3}] - Rp {4}",
            barangString[2][0], barangString[2][1], barangString[2][2], barangString[2][3], barangInt[2][0]));
        Console.WriteLine("======================================================================");

        // ====================================================================
        // 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
        // ====================================================================
        Console.WriteLine("\n[MEMULAI PENGISIAN KERANJANG BELANJA]");

        // --- Slot Belanja 1 ---
        string pilihanKode1 = "B001"; // Simulasi input non-interaktif: Beras Maknyuss
        int    qty1         = 2;      // Membeli 2 item

        string nama1  = "Barang Tidak Ditemukan";
        string merk1  = "-";
        int    harga1 = 0;

        if (pilihanKode1 == barangString[0][0])
        {
            nama1  = barangString[0][1];
            merk1  = barangString[0][2];
            harga1 = barangInt[0][0];
        }
        else if (pilihanKode1 == barangString[1][0])
        {
            nama1  = barangString[1][1];
            merk1  = barangString[1][2];
            harga1 = barangInt[1][0];
        }
        else if (pilihanKode1 == barangString[2][0])
        {
            nama1  = barangString[2][1];
            merk1  = barangString[2][2];
            harga1 = barangInt[2][0];
        }

        int subtotal1 = qty1 * harga1; // 2 * 75000 = 150000

        Console.WriteLine("--- Slot Belanja 1 Ditambahkan ---");
        Console.WriteLine(string.Format("Item     : [{0}] {1} ({2})", pilihanKode1, nama1, merk1));
        Console.WriteLine("Harga    : Rp " + harga1);
        Console.WriteLine("Kuantitas: " + qty1);
        Console.WriteLine("Subtotal : Rp " + subtotal1);

        // --- Slot Belanja 2 ---
        string pilihanKode2 = "B002"; // Simulasi input non-interaktif: Gula Pasir
        int    qty2         = 3;      // Membeli 3 item

        string nama2  = "Barang Tidak Ditemukan";
        string merk2  = "-";
        int    harga2 = 0;

        if (pilihanKode2 == barangString[0][0])
        {
            nama2  = barangString[0][1];
            merk2  = barangString[0][2];
            harga2 = barangInt[0][0];
        }
        else if (pilihanKode2 == barangString[1][0])
        {
            nama2  = barangString[1][1];
            merk2  = barangString[1][2];
            harga2 = barangInt[1][0];
        }
        else if (pilihanKode2 == barangString[2][0])
        {
            nama2  = barangString[2][1];
            merk2  = barangString[2][2];
            harga2 = barangInt[2][0];
        }

        int subtotal2 = qty2 * harga2; // 3 * 18000 = 54000

        Console.WriteLine("\n--- Slot Belanja 2 Ditambahkan ---");
        Console.WriteLine(string.Format("Item     : [{0}] {1} ({2})", pilihanKode2, nama2, merk2));
        Console.WriteLine("Harga    : Rp " + harga2);
        Console.WriteLine("Kuantitas: " + qty2);
        Console.WriteLine("Subtotal : Rp " + subtotal2);

        // ====================================================================
        // 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
        // ====================================================================
        // Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
        // batas minimum (range >= 100.000), sistem langsung memotong 5%.
        int    totalBelanjaKotor = subtotal1 + subtotal2; // 150000 + 54000 = 204000
        double persenDiskon      = 0.0;

        if (totalBelanjaKotor >= BATAS_MIN_DISKON)
        {
            persenDiskon = TARIF_DISKON_5;
        }
        else
        {
            persenDiskon = 0.0;
        }

        // [BARU 1c40 - Aturan 21] Math.Round(..., MidpointRounding.AwayFromZero) menyamai round() C++ (<cmath>), lalu Convert.ToInt32() mengonversi ke int
        int nominalDiskon      = Convert.ToInt32(Math.Round(totalBelanjaKotor * persenDiskon, MidpointRounding.AwayFromZero));
        int totalSetelahDiskon = totalBelanjaKotor - nominalDiskon; // 204000 - 10200 = 193800

        // ====================================================================
        // 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (SWITCH-CASE)
        // ====================================================================
        // Mengapa pakai switch-case, bukan if-else? Karena opsi metode bayar
        // berupa pilihan angka pasti/diskrit (1 atau 2), mirip tombol mesin kasir.
        int    metodePembayaran = 2; // Simulasi pelanggan memilih metode 2 (QRIS)
        string namaMetode       = "";
        int    biayaAdmin       = 0;

        switch (metodePembayaran) // [BARU 1c40 - Aturan 21] Percabangan multi-arah berdasarkan nilai bulat diskrit
        {
            case 1:               // [BARU 1c40 - Aturan 21] Cabang opsi 1: pembayaran tunai bebas biaya layanan
                namaMetode = "Tunai (Cash)";
                biayaAdmin = BIAYA_ADMIN_TUNAI;
                break;            // [BARU 1c40 - Aturan 21] Wajib di C#: mencegah eksekusi jatuh ke case berikutnya
            case 2:
                namaMetode = "QRIS (Dompet Digital)";
                biayaAdmin = BIAYA_ADMIN_QRIS;
                break;
            default:              // [BARU 1c40 - Aturan 21] Penangkap opsi tak dikenal (fallback aman)
                namaMetode = "Metode Tidak Valid";
                biayaAdmin = 0;
                break;
        }

        // ====================================================================
        // 7. KALKULASI TOTAL TAGIHAN AKHIR (GRAND TOTAL) & UANG KEMBALIAN
        // ====================================================================
        int totalTagihanAkhir = totalSetelahDiskon + biayaAdmin; // 193800 + 1000 = 194800
        int uangBayar         = 200000;                          // Simulasi uang diterima dari pelanggan
        int uangKembalian     = uangBayar - totalTagihanAkhir;   // 200000 - 194800 = 5200

        // ====================================================================
        // 8. CETAK STRUK BELANJA LENGKAP & FOOTER IDENTITAS (ATURAN 12)
        // ====================================================================
        Console.WriteLine("\n======================================================================");
        Console.WriteLine("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ");
        Console.WriteLine("======================================================================");
        Console.WriteLine("Kasir : " + namaPengembang);
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("1. " + nama1 + " (" + merk1 + ")");
        Console.WriteLine(string.Format("   {0} x Rp {1} = Rp {2}", qty1, harga1, subtotal1));
        Console.WriteLine("2. " + nama2 + " (" + merk2 + ")");
        Console.WriteLine(string.Format("   {0} x Rp {1} = Rp {2}", qty2, harga2, subtotal2));
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("TOTAL BELANJA KOTOR       : Rp " + totalBelanjaKotor);
        Console.WriteLine(string.Format("POTONGAN DISKON ({0}%)      : -Rp {1}",
            Convert.ToInt32(Math.Round(persenDiskon * 100, MidpointRounding.AwayFromZero)), nominalDiskon));
        Console.WriteLine("TOTAL SETELAH DISKON      : Rp " + totalSetelahDiskon);
        Console.WriteLine("METODE PEMBAYARAN         : " + namaMetode);
        Console.WriteLine("BIAYA LAYANAN / ADMIN     : +Rp " + biayaAdmin);
        Console.WriteLine("----------------------------------------------------------------------");
        Console.WriteLine("TOTAL TAGIHAN AKHIR       : Rp " + totalTagihanAkhir);
        Console.WriteLine("UANG DITERIMA             : Rp " + uangBayar);
        Console.WriteLine("UANG KEMBALIAN            : Rp " + uangKembalian);
        Console.WriteLine("======================================================================");
        Console.WriteLine("Terima kasih telah berbelanja di Warung Makmur Jaya!");
        Console.WriteLine("======================================================================");
        Console.WriteLine("[VERIFIKASI TUGAS MAHASISWA]");
        Console.WriteLine("Program diselesaikan oleh : " + namaMahasiswa);
        Console.WriteLine("NPM                       : " + npmMahasiswa);
        Console.WriteLine("Kelas                     : " + kelasMahasiswa);
        Console.WriteLine("Versi Program             : " + versiProgram);
        Console.WriteLine("Pengembang Baseline       : " + namaPengembang);
        Console.WriteLine("======================================================================");
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai Main()]
      +--> Inisialisasi identitas Aturan 12 & konstanta tarif bisnis (const)
      +--> Inisialisasi jagged array 2D barangString & barangInt
      +--> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
      +--> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
      +--> [Slot 1] Cocokkan B001 -> qty1=2 x 75000 = subtotal1 (150000)
      +--> [Slot 2] Cocokkan B002 -> qty2=3 x 18000 = subtotal2 (54000)
      +--> Akumulasi totalBelanjaKotor = 204000
      +--> [if-else] Cek >= 100000 -> persenDiskon = 0.05 -> nominalDiskon = 10200
      +--> totalSetelahDiskon = 193800
      +--> [switch-case] Metode 2 (QRIS) -> biayaAdmin = 1000
      +--> totalTagihanAkhir = 194800 -> uangKembalian = 200000 - 194800 = 5200
      +--> Cetak Struk Belanja & Footer Verifikasi Identitas
      +--> [Selesai]

 2. DEEP-DIVE PUSTAKA & KONSEP BARU (ATURAN 21):
    a) System.Math.Round() + MidpointRounding.AwayFromZero + Convert.ToInt32():
       - Asal: Namespace 'System' (.NET Base Class Library).
       - Cara kerja di memori: Perkalian int * double menghasilkan tipe double
         IEEE 754. Berbeda dengan C++ round() yang otomatis membulatkan .5
         menjauhi nol, default Math.Round() di C# memakai Banker's Rounding
         (MidpointRounding.ToEven) yang membulatkan .5 ke angka genap terdekat.
         Dengan menyertakan 'MidpointRounding.AwayFromZero', perilaku C# 100%
         identik dengan round() C++ (<cmath>), dan Convert.ToInt32() memetakan
         hasilnya secara aman ke int (padanan static_cast<int>() di C++).
    b) Perbedaan if-else vs switch-case di C#:
       - if-else dipakai untuk rentang nilai (>= 100000).
       - switch-case dipakai untuk opsi diskrit (1, 2). Kelebihan compiler C#
         dibanding C++ adalah larangan keras implicit fall-through: jika Anda
         lupa menulis 'break;' di case yang berisi kode, compiler langsung
         menolak dengan error CS0163 sebelum program sempat dijalankan.
    c) Kebersihan Console & Kompatibilitas C# 5:
       - Memakai string.Format("{0}", ...) dan penggabungan '+' menjaga kode
         tetap lolos kompilasi di csc.exe (.NET 4.8 / C# 5) sekaligus modern.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Memakai interpolasi string $"..." (fitur C# 6+) atau expression body '=>'
      di compiler C# 5 (csc.exe .NET 4.8) akan menyebabkan compile error!
    - Menulis pembagian integer '5 / 100' sebagai tarif diskon: di C#, hasilnya
      adalah '0' (bukan 0.05). Selalu tulis '0.05' atau '5.0 / 100.0'.
    - Lupa menulis 'break;' pada blok case/default di switch-case C# akan
      langsung memicu compiler error CS0163 ("Control cannot fall through").
    - Menulis array 2D persegi 'string[,]' saat kode mengakses '[0][0]':
      di C#, '[0][0]' adalah sintaks jagged array ('string[][]').
 ============================================================================
*/
