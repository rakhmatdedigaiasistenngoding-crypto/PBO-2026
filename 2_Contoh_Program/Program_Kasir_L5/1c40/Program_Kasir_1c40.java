/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi Java
 * Bahasa       : Java (OpenJDK 21, Statically Typed, Pure Class Wrapper)
 * Target UI    : JavaFX (Aplikasi Desktop Enterprise / Point of Sales)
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
 *    presisi Math.round() serta casting eksplisit (int).
 * 4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - JAVA ORACLE):
 * Menurut panduan resmi Java Code Conventions dari Oracle:
 * 1. Nama Class WAJIB memakai 'PascalCase' (contoh: Program_Kasir_1c40).
 * 2. Nama variabel lokal & parameter memakai 'camelCase' (contoh: barangString,
 *    totalBelanjaKotor, biayaAdmin, uangKembalian) agar kontras dengan nama class.
 * 3. Konstanta 'final' umumnya memakai 'UPPER_SNAKE_CASE' (contoh: BATAS_MIN_DISKON).
 *    Catatan Kompromi Aturan 12 vs 4.3: Variabel identitas template
 *    (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *    sengaja dipertahankan memakai 'camelCase' agar seragam dengan kontrak
 *    template Aturan 12 lintas 9 bahasa dan siap diubah nilainya oleh mahasiswa.
 *
 * KLARIFIKASI PARADIGMA & KOMPARASI C++ (ATURAN 13):
 * - Pembungkus Class vs Prosedural: Berbeda dengan C++ yang bisa langsung
 *   menulis fungsi bebas int main(), Java MEMAKSA setiap kode dibungkus dalam
 *   'public class Program_Kasir_1c40'. Namun, di versi 1c40 ini kita BELUM
 *   menerapkan PBO murni (belum membuat objek produk/transaksi); method main()
 *   masih berjalan sekuensial-prosedural persis seperti C++.
 * - Output Terminal: 'System.out.println()' di Java adalah padanan langsung dari
 *   'cout << ... << endl;' di C++.
 * - Perbandingan String: Di C++ membandingkan std::string memakai '==', sedangkan
 *   di Java WAJIB memakai method '.equals()' agar yang dibandingkan adalah isi
 *   teksnya, bukan alamat memori objek String.
 * - Transisi Terminologi PBO: Data yang berdiri sendiri di dalam main() saat ini
 *   masih berstatus VARIABEL lokal; pada Versi 3a nanti baru berevolusi menjadi
 *   ATRIBUT milik sebuah objek, dan blok logika dipecah menjadi METHOD.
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

public class Program_Kasir_1c40 {

    public static void main(String[] args) {
        // ====================================================================
        // 0. WATERMARKING IDENTITAS & KONSTANTA BISNIS (ATURAN 12)
        // ====================================================================
        // Variabel template identitas resmi untuk Header & Footer terminal
        // Keyword 'final' di Java setara dengan 'const' di C++ (nilai terkunci)
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 1c40";

        // Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE sesuai konvensi Oracle)
        final int    BATAS_MIN_DISKON  = 100000;
        final double TARIF_DISKON_5    = 0.05;
        final int    BIAYA_ADMIN_TUNAI = 0;
        final int    BIAYA_ADMIN_QRIS  = 1000;

        // ====================================================================
        // 1. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI HOMOGEN)
        // ====================================================================
        // Matriks Teks: 3 baris produk x 4 kolom atribut dasar
        // Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
        // (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
        String[][] barangString = {
            {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"},
            {"B002", "Gula Pasir", "Gulaku", "Sembako"},
            {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}
        };

        // Matriks Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
        int[][] barangInt = {
            {75000},
            {18000},
            {28000}
        };

        // ====================================================================
        // 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
        // ====================================================================
        // System.out.println() mencetak teks plus baris baru (padanan cout << ... << endl di C++)
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram + " (EDISI JAVA)");
        System.out.println("Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja");
        System.out.println("Pengembang / Kasir Resmi : " + namaPengembang);
        System.out.println("======================================================================");
        System.out.println("[IDENTITAS MAHASISWA]");
        System.out.println("Kelas : " + kelasMahasiswa);
        System.out.println("NPM   : " + npmMahasiswa);
        System.out.println("Nama  : " + namaMahasiswa);
        System.out.println("======================================================================");

        // ====================================================================
        // 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
        // ====================================================================
        // Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
        // matriks diakses manual via indeks [0], [1], dan [2].
        System.out.println("\nDAFTAR PRODUK PILIHAN DI ETALASE:");
        System.out.println("1. [" + barangString[0][0] + "] " + barangString[0][1]
                + " (" + barangString[0][2] + ") [" + barangString[0][3]
                + "] - Rp " + barangInt[0][0]);
        System.out.println("2. [" + barangString[1][0] + "] " + barangString[1][1]
                + " (" + barangString[1][2] + ") [" + barangString[1][3]
                + "] - Rp " + barangInt[1][0]);
        System.out.println("3. [" + barangString[2][0] + "] " + barangString[2][1]
                + " (" + barangString[2][2] + ") [" + barangString[2][3]
                + "] - Rp " + barangInt[2][0]);
        System.out.println("======================================================================");

        // ====================================================================
        // 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
        // ====================================================================
        System.out.println("\n[MEMULAI PENGISIAN KERANJANG BELANJA]");

        // --- Slot Belanja 1 ---
        String pilihanKode1 = "B001"; // Simulasi input non-interaktif: Beras Maknyuss
        int    qty1         = 2;      // Membeli 2 item

        String nama1  = "Barang Tidak Ditemukan";
        String merk1  = "-";
        int    harga1 = 0;

        // Di Java, perbandingan isi String WAJIB memakai .equals(), bukan '==' seperti C++
        if (pilihanKode1.equals(barangString[0][0])) {
            nama1  = barangString[0][1];
            merk1  = barangString[0][2];
            harga1 = barangInt[0][0];
        } else if (pilihanKode1.equals(barangString[1][0])) {
            nama1  = barangString[1][1];
            merk1  = barangString[1][2];
            harga1 = barangInt[1][0];
        } else if (pilihanKode1.equals(barangString[2][0])) {
            nama1  = barangString[2][1];
            merk1  = barangString[2][2];
            harga1 = barangInt[2][0];
        }

        int subtotal1 = qty1 * harga1; // 2 * 75000 = 150000

        System.out.println("--- Slot Belanja 1 Ditambahkan ---");
        System.out.println("Item     : [" + pilihanKode1 + "] " + nama1 + " (" + merk1 + ")");
        System.out.println("Harga    : Rp " + harga1);
        System.out.println("Kuantitas: " + qty1);
        System.out.println("Subtotal : Rp " + subtotal1);

        // --- Slot Belanja 2 ---
        String pilihanKode2 = "B002"; // Simulasi input non-interaktif: Gula Pasir
        int    qty2         = 3;      // Membeli 3 item

        String nama2  = "Barang Tidak Ditemukan";
        String merk2  = "-";
        int    harga2 = 0;

        if (pilihanKode2.equals(barangString[0][0])) {
            nama2  = barangString[0][1];
            merk2  = barangString[0][2];
            harga2 = barangInt[0][0];
        } else if (pilihanKode2.equals(barangString[1][0])) {
            nama2  = barangString[1][1];
            merk2  = barangString[1][2];
            harga2 = barangInt[1][0];
        } else if (pilihanKode2.equals(barangString[2][0])) {
            nama2  = barangString[2][1];
            merk2  = barangString[2][2];
            harga2 = barangInt[2][0];
        }

        int subtotal2 = qty2 * harga2; // 3 * 18000 = 54000

        System.out.println("\n--- Slot Belanja 2 Ditambahkan ---");
        System.out.println("Item     : [" + pilihanKode2 + "] " + nama2 + " (" + merk2 + ")");
        System.out.println("Harga    : Rp " + harga2);
        System.out.println("Kuantitas: " + qty2);
        System.out.println("Subtotal : Rp " + subtotal2);

        // ====================================================================
        // 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
        // ====================================================================
        // Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
        // batas minimum (range >= 100.000), sistem langsung memotong 5%.
        int totalBelanjaKotor = subtotal1 + subtotal2; // 150000 + 54000 = 204000
        double persenDiskon   = 0.0;

        if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
            persenDiskon = TARIF_DISKON_5;
        } else {
            persenDiskon = 0.0;
        }

        // [BARU 1c40 - Aturan 21] Math.round() membulatkan hasil double ke long terdekat (setara round() <cmath> di C++), lalu (int) mengonversi ke int
        int nominalDiskon      = (int) Math.round(totalBelanjaKotor * persenDiskon);
        int totalSetelahDiskon = totalBelanjaKotor - nominalDiskon; // 204000 - 10200 = 193800

        // ====================================================================
        // 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (SWITCH-CASE)
        // ====================================================================
        // Mengapa pakai switch-case, bukan if-else? Karena opsi metode bayar
        // berupa pilihan angka pasti/diskrit (1 atau 2), mirip tombol mesin kasir.
        int    metodePembayaran = 2; // Simulasi pelanggan memilih metode 2 (QRIS)
        String namaMetode       = "";
        int    biayaAdmin       = 0;

        switch (metodePembayaran) { // [BARU 1c40 - Aturan 21] Percabangan multi-arah berdasarkan nilai bulat diskrit
            case 1:                 // [BARU 1c40 - Aturan 21] Cabang opsi 1: pembayaran tunai bebas biaya layanan
                namaMetode = "Tunai (Cash)";
                biayaAdmin = BIAYA_ADMIN_TUNAI;
                break;              // [BARU 1c40 - Aturan 21] Menghentikan switch agar eksekusi tidak bocor ke case berikutnya
            case 2:
                namaMetode = "QRIS (Dompet Digital)";
                biayaAdmin = BIAYA_ADMIN_QRIS;
                break;
            default:                // [BARU 1c40 - Aturan 21] Penangkap opsi tak dikenal (fallback aman)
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
        System.out.println("\n======================================================================");
        System.out.println("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ");
        System.out.println("======================================================================");
        System.out.println("Kasir : " + namaPengembang);
        System.out.println("----------------------------------------------------------------------");
        System.out.println("1. " + nama1 + " (" + merk1 + ")");
        System.out.println("   " + qty1 + " x Rp " + harga1 + " = Rp " + subtotal1);
        System.out.println("2. " + nama2 + " (" + merk2 + ")");
        System.out.println("   " + qty2 + " x Rp " + harga2 + " = Rp " + subtotal2);
        System.out.println("----------------------------------------------------------------------");
        System.out.println("TOTAL BELANJA KOTOR       : Rp " + totalBelanjaKotor);
        System.out.println("POTONGAN DISKON (" + (int) Math.round(persenDiskon * 100) + "%)      : -Rp " + nominalDiskon);
        System.out.println("TOTAL SETELAH DISKON      : Rp " + totalSetelahDiskon);
        System.out.println("METODE PEMBAYARAN         : " + namaMetode);
        System.out.println("BIAYA LAYANAN / ADMIN     : +Rp " + biayaAdmin);
        System.out.println("----------------------------------------------------------------------");
        System.out.println("TOTAL TAGIHAN AKHIR       : Rp " + totalTagihanAkhir);
        System.out.println("UANG DITERIMA             : Rp " + uangBayar);
        System.out.println("UANG KEMBALIAN            : Rp " + uangKembalian);
        System.out.println("======================================================================");
        System.out.println("Terima kasih telah berbelanja di Warung Makmur Jaya!");
        System.out.println("======================================================================");
        System.out.println("[VERIFIKASI TUGAS MAHASISWA]");
        System.out.println("Program diselesaikan oleh : " + namaMahasiswa);
        System.out.println("NPM                       : " + npmMahasiswa);
        System.out.println("Kelas                     : " + kelasMahasiswa);
        System.out.println("Versi Program             : " + versiProgram);
        System.out.println("Pengembang Baseline       : " + namaPengembang);
        System.out.println("======================================================================");
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai main()]
      +--> Inisialisasi identitas Aturan 12 & konstanta tarif bisnis (final)
      +--> Inisialisasi matriks 2D barangString[3][4] & barangInt[3][1]
      +--> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
      +--> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
      +--> [Slot 1] Cocokkan B001 via .equals() -> qty1=2 x 75000 = subtotal1 (150000)
      +--> [Slot 2] Cocokkan B002 via .equals() -> qty2=3 x 18000 = subtotal2 (54000)
      +--> Akumulasi totalBelanjaKotor = 204000
      +--> [if-else] Cek >= 100000 -> persenDiskon = 0.05 -> nominalDiskon = 10200
      +--> totalSetelahDiskon = 193800
      +--> [switch-case] Metode 2 (QRIS) -> biayaAdmin = 1000
      +--> totalTagihanAkhir = 194800 -> uangKembalian = 200000 - 194800 = 5200
      +--> Cetak Struk Belanja & Footer Verifikasi Identitas
      +--> [Selesai]

 2. DEEP-DIVE PUSTAKA & KONSEP BARU (ATURAN 21):
    a) Kelas java.lang.Math & Pembulatan Math.round() + Type Casting (int):
       - Kepanjangan/Asal: Bagian dari paket inti 'java.lang' yang otomatis
         di-import oleh JVM tanpa perlu menulis 'import java.lang.Math;'.
       - Cara kerja di memori: Perkalian int * double menghasilkan nilai double
         IEEE 754 yang terkadang menyimpan ketidakpresisian biner (misal
         10199.999999999998). Jika langsung dipotong dengan '(int) nilai',
         pecahan di belakang koma dibuang (truncation) sehingga meleset Rp 1!
         Math.round(double) mengembalikan tipe 'long' (64-bit bulat terdekat),
         lalu kita ubah ke 'int' (32-bit) lewat casting eksplisit '(int)'.
       - Perbandingan C++: Di C++ fungsi round() perlu '#include <cmath>' dan
         dikonversi via 'static_cast<int>()'.
    b) Perbedaan if-else vs switch-case di Java:
       - if-else dipakai untuk rentang nilai (>= 100000).
       - switch-case dipakai untuk pencocokan nilai diskrit (1, 2) sehingga
         JVM dapat mengoptimasinya lewat bytecode tableswitch/lookupswitch.
    c) Kebersihan Stream I/O (System.out):
       - System.out.println() langsung memformat angka dan teks secara netral
         tanpa mengubah state global stream, sehingga format antar-baris aman.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Memakai '==' untuk membandingkan String (pilihanKode1 == barangString[0][0])!
      Di Java, '==' hanya membandingkan alamat referensi memori objek, bukan
      isi karakternya. Selalu pakai '.equals()' untuk perbandingan teks.
    - Lupa menulis 'break;' pada switch-case sehingga terjadi fall-through dan
      biayaAdmin Tunai tertimpa menjadi biaya QRIS.
    - Menulis '5 / 100' sebagai tarif diskon! Di Java, pembagian dua 'int'
      menghasilkan '0' (bukan 0.05). Selalu tulis '0.05' atau '5.0 / 100.0'.
    - Mengubah nama file tidak sama persis dengan nama 'public class': di Java,
      file Program_Kasir_1c40.java WAJIB memiliki 'public class Program_Kasir_1c40'.
 ============================================================================
*/
