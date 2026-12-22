/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline)
 * Target UI    : Qt Framework (Desktop Industri / Embedded System)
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
 *    presisi serta konversi eksplisit (static_cast<int>).
 * 4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES - NL.10):
 * 1. Variabel lokal & identifier data memakai 'camelCase' (contoh: barangString,
 *    totalBelanjaKotor, biayaAdmin, uangKembalian) agar mudah dibedakan dari tipe.
 * 2. Konstanta murni umumnya memakai 'UPPER_SNAKE_CASE' (contoh: BATAS_DISKON).
 *    Catatan Kompromi Aturan 12 vs 4.3: Variabel identitas template
 *    (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *    sengaja dipertahankan memakai 'camelCase' (bukan UPPER_SNAKE_CASE) agar
 *    seragam dengan kontrak template Aturan 12 lintas 9 bahasa dan siap
 *    diubah nilainya secara langsung oleh mahasiswa.
 * 3. Nama Class/Struct nanti pada Versi 3a memakai 'PascalCase'.
 *
 * KLARIFIKASI PARADIGMA & TRANSISI PBO (ATURAN 13):
 * - C++ memungkinkan fungsi main() berjalan prosedural secara langsung tanpa
 *   harus dibungkus ke dalam sebuah class (berbeda dengan Java atau C#).
 * - Seluruh data (barangString, harga, diskon) saat ini masih berupa VARIABEL
 *   lokal independen; pada Versi 3a nanti akan berevolusi menjadi ATRIBUT di
 *   dalam sebuah objek, dan blok logika di main() akan dipecah menjadi FUNGSI
 *   (Versi 2a) lalu METHOD (Versi 3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja dibatasi pada:
 * - 3 produk master (B001, B002, B003) tanpa atribut unit kemasan, ukuran, & stok.
 * - Keranjang statis 2 slot belanja (Slot 1 & Slot 2).
 * - Diskon tunggal (>= Rp 100.000 mendapat 5%) & 2 opsi metode bayar (Tunai, QRIS).
 * Mahasiswa wajib melengkapi inventaris, menambahkan atribut yang dihilangkan,
 * memperluas slot belanja, membuat diskon bertingkat (10% / 5% / 0%), menambah
 * metode Transfer Bank & Kartu Debit, serta validasi uang bayar kurang.
 */

#include <iostream> // Pustaka standar I/O terminal (cout)
#include <string>   // Pustaka tipe data teks (std::string)
#include <cmath>    // [BARU 1c40 - Aturan 21] Pustaka matematika untuk fungsi pembulatan round()

using namespace std;

int main() {
    // ========================================================================
    // 0. WATERMARKING IDENTITAS & KONSTANTA BISNIS (ATURAN 12)
    // ========================================================================
    // Variabel template identitas resmi untuk Header & Footer terminal
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1c40";

    // Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE sesuai aturan konstanta)
    const int    BATAS_MIN_DISKON  = 100000;
    const double TARIF_DISKON_5    = 0.05;
    const int    BIAYA_ADMIN_TUNAI = 0;
    const int    BIAYA_ADMIN_QRIS  = 1000;

    // ========================================================================
    // 1. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI HOMOGEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom atribut dasar
    // Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
    // (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
    string barangString[3][4] = {
        {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"},
        {"B002", "Gula Pasir", "Gulaku", "Sembako"},
        {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}
    };

    // Matriks Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
    int barangInt[3][1] = {
        {75000},
        {18000},
        {28000}
    };

    // ========================================================================
    // 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR " << versiProgram << " (C++ BASELINE)" << endl;
    cout << "Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja" << endl;
    cout << "Pengembang / Kasir Resmi : " << namaPengembang << endl;
    cout << "======================================================================" << endl;
    cout << "[IDENTITAS MAHASISWA]" << endl;
    cout << "Kelas : " << kelasMahasiswa << endl;
    cout << "NPM   : " << npmMahasiswa << endl;
    cout << "Nama  : " << namaMahasiswa << endl;
    cout << "======================================================================" << endl;

    // ========================================================================
    // 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
    // ========================================================================
    // Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
    // matriks diakses manual via indeks [0], [1], dan [2].
    cout << "\nDAFTAR PRODUK PILIHAN DI ETALASE:" << endl;
    cout << "1. [" << barangString[0][0] << "] " << barangString[0][1]
         << " (" << barangString[0][2] << ") [" << barangString[0][3]
         << "] - Rp " << barangInt[0][0] << endl;
    cout << "2. [" << barangString[1][0] << "] " << barangString[1][1]
         << " (" << barangString[1][2] << ") [" << barangString[1][3]
         << "] - Rp " << barangInt[1][0] << endl;
    cout << "3. [" << barangString[2][0] << "] " << barangString[2][1]
         << " (" << barangString[2][2] << ") [" << barangString[2][3]
         << "] - Rp " << barangInt[2][0] << endl;
    cout << "======================================================================" << endl;

    // ========================================================================
    // 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
    // ========================================================================
    cout << "\n[MEMULAI PENGISIAN KERANJANG BELANJA]" << endl;

    // --- Slot Belanja 1 ---
    string pilihanKode1 = "B001"; // Simulasi input non-interaktif: Beras Maknyuss
    int    qty1         = 2;      // Membeli 2 item

    string nama1 = "Barang Tidak Ditemukan";
    string merk1 = "-";
    int    harga1 = 0;

    if (pilihanKode1 == barangString[0][0]) {
        nama1  = barangString[0][1];
        merk1  = barangString[0][2];
        harga1 = barangInt[0][0];
    } else if (pilihanKode1 == barangString[1][0]) {
        nama1  = barangString[1][1];
        merk1  = barangString[1][2];
        harga1 = barangInt[1][0];
    } else if (pilihanKode1 == barangString[2][0]) {
        nama1  = barangString[2][1];
        merk1  = barangString[2][2];
        harga1 = barangInt[2][0];
    }

    int subtotal1 = qty1 * harga1; // 2 * 75000 = 150000

    cout << "--- Slot Belanja 1 Ditambahkan ---" << endl;
    cout << "Item     : [" << pilihanKode1 << "] " << nama1 << " (" << merk1 << ")" << endl;
    cout << "Harga    : Rp " << harga1 << endl;
    cout << "Kuantitas: " << qty1 << endl;
    cout << "Subtotal : Rp " << subtotal1 << endl;

    // --- Slot Belanja 2 ---
    string pilihanKode2 = "B002"; // Simulasi input non-interaktif: Gula Pasir
    int    qty2         = 3;      // Membeli 3 item

    string nama2 = "Barang Tidak Ditemukan";
    string merk2 = "-";
    int    harga2 = 0;

    if (pilihanKode2 == barangString[0][0]) {
        nama2  = barangString[0][1];
        merk2  = barangString[0][2];
        harga2 = barangInt[0][0];
    } else if (pilihanKode2 == barangString[1][0]) {
        nama2  = barangString[1][1];
        merk2  = barangString[1][2];
        harga2 = barangInt[1][0];
    } else if (pilihanKode2 == barangString[2][0]) {
        nama2  = barangString[2][1];
        merk2  = barangString[2][2];
        harga2 = barangInt[2][0];
    }

    int subtotal2 = qty2 * harga2; // 3 * 18000 = 54000

    cout << "\n--- Slot Belanja 2 Ditambahkan ---" << endl;
    cout << "Item     : [" << pilihanKode2 << "] " << nama2 << " (" << merk2 << ")" << endl;
    cout << "Harga    : Rp " << harga2 << endl;
    cout << "Kuantitas: " << qty2 << endl;
    cout << "Subtotal : Rp " << subtotal2 << endl;

    // ========================================================================
    // 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
    // ========================================================================
    // Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
    // batas minimum (range >= 100.000), sistem langsung memotong 5%.
    int totalBelanjaKotor = subtotal1 + subtotal2; // 150000 + 54000 = 204000
    double persenDiskon   = 0.0;

    if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
        persenDiskon = TARIF_DISKON_5;
    } else {
        persenDiskon = 0.0;
    }

    // [BARU 1c40 - Aturan 21] round() membulatkan hasil double ke bilangan bulat terdekat sebelum dikonversi static_cast<int>()
    int nominalDiskon      = static_cast<int>(round(totalBelanjaKotor * persenDiskon));
    int totalSetelahDiskon = totalBelanjaKotor - nominalDiskon; // 204000 - 10200 = 193800

    // ========================================================================
    // 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (SWITCH-CASE)
    // ========================================================================
    // Mengapa pakai switch-case, bukan if-else? Karena opsi metode bayar
    // berupa pilihan angka pasti/diskrit (1 atau 2), mirip tombol mesin kasir.
    int    metodePembayaran = 2; // Simulasi pelanggan memilih metode 2 (QRIS)
    string namaMetode       = "";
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

    // ========================================================================
    // 7. KALKULASI TOTAL TAGIHAN AKHIR (GRAND TOTAL) & UANG KEMBALIAN
    // ========================================================================
    int totalTagihanAkhir = totalSetelahDiskon + biayaAdmin; // 193800 + 1000 = 194800
    int uangBayar         = 200000;                          // Simulasi uang diterima dari pelanggan
    int uangKembalian     = uangBayar - totalTagihanAkhir;   // 200000 - 194800 = 5200

    // ========================================================================
    // 8. CETAK STRUK BELANJA LENGKAP & FOOTER IDENTITAS (ATURAN 12)
    // ========================================================================
    cout << "\n======================================================================" << endl;
    cout << "            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              " << endl;
    cout << "======================================================================" << endl;
    cout << "Kasir : " << namaPengembang << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << "1. " << nama1 << " (" << merk1 << ")" << endl;
    cout << "   " << qty1 << " x Rp " << harga1 << " = Rp " << subtotal1 << endl;
    cout << "2. " << nama2 << " (" << merk2 << ")" << endl;
    cout << "   " << qty2 << " x Rp " << harga2 << " = Rp " << subtotal2 << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << "TOTAL BELANJA KOTOR       : Rp " << totalBelanjaKotor << endl;
    cout << "POTONGAN DISKON (" << static_cast<int>(round(persenDiskon * 100)) << "%)      : -Rp " << nominalDiskon << endl;
    cout << "TOTAL SETELAH DISKON      : Rp " << totalSetelahDiskon << endl;
    cout << "METODE PEMBAYARAN         : " << namaMetode << endl;
    cout << "BIAYA LAYANAN / ADMIN     : +Rp " << biayaAdmin << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << "TOTAL TAGIHAN AKHIR       : Rp " << totalTagihanAkhir << endl;
    cout << "UANG DITERIMA             : Rp " << uangBayar << endl;
    cout << "UANG KEMBALIAN            : Rp " << uangKembalian << endl;
    cout << "======================================================================" << endl;
    cout << "Terima kasih telah berbelanja di Warung Makmur Jaya!" << endl;
    cout << "======================================================================" << endl;
    cout << "[VERIFIKASI TUGAS MAHASISWA]" << endl;
    cout << "Program diselesaikan oleh : " << namaMahasiswa << endl;
    cout << "NPM                       : " << npmMahasiswa << endl;
    cout << "Kelas                     : " << kelasMahasiswa << endl;
    cout << "Versi Program             : " << versiProgram << endl;
    cout << "Pengembang Baseline       : " << namaPengembang << endl;
    cout << "======================================================================" << endl;

    return 0;
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi identitas Aturan 12 & konstanta tarif bisnis
      ├──> Inisialisasi matriks 2D barangString[3][4] & barangInt[3][1]
      ├──> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
      ├──> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
      ├──> [Slot 1] Cocokkan B001 -> qty1=2 x 75000 = subtotal1 (150000)
      ├──> [Slot 2] Cocokkan B002 -> qty2=3 x 18000 = subtotal2 (54000)
      ├──> Akumulasi totalBelanjaKotor = 204000
      ├──> [if-else] Cek >= 100000 -> persenDiskon = 0.05 -> nominalDiskon = 10200
      ├──> totalSetelahDiskon = 193800
      ├──> [switch-case] Metode 2 (QRIS) -> biayaAdmin = 1000
      ├──> totalTagihanAkhir = 194800 -> uangKembalian = 200000 - 194800 = 5200
      ├──> Cetak Struk Belanja & Footer Verifikasi Identitas
      └──> return 0 -> [Selesai]

 2. DEEP-DIVE PUSTAKA & KONSEP BARU (ATURAN 21):
    a) Pustaka <cmath> & Pembulatan round() + static_cast<int>():
       - Kepanjangan: C Math Library (header standar matematika C++).
       - Cara kerja di memori: Perkalian int * double menghasilkan nilai bertipe
         double (IEEE 754 floating-point). Kadang angka pecahan biner seperti
         0.05 tidak bisa direpresentasikan tepat di biner (misal 10199.9999998).
         Jika langsung dipotong memakai (int), hasilnya meleset 1 rupiah menjadi
         10199! Fungsi round() membulatkan ke bilangan bulat terdekat terlebih
         dahulu, lalu static_cast<int>() mengonversi tipe datanya secara aman
         dan eksplisit saat kompilasi.
    b) Perbedaan if-else vs switch-case:
       - if-else dipakai untuk kondisi RENTANG (range) seperti >= 100000.
       - switch-case dipakai untuk pencocokan NILAI DISKRIT bilangan bulat/char
         seperti menu 1, 2, 3, 4. Di level compiler, switch sering dioptimasi
         menjadi jump table sehingga cepat dan rapi dibaca.
    c) Kebersihan Stream I/O (std::cout):
       - Program ini tidak mengubah manipulator lebar/pengisi stream (seperti
         setfill('0') untuk format jam/ID) sehingga tidak ada state stream yang
         bocor antar bagian tampilan. Jika kelak memakai <iomanip>, selalu
         pulihkan dengan setfill(' ') setelah selesai mencetak angka ber-padding.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa menulis 'break;' di akhir cabang 'case' pada switch-case! Akibatnya
      terjadi "fall-through": case 1 ikut menjalankan isi case 2 dan menimpa
      biayaAdmin menjadi 1000 padahal pelanggan bayar Tunai.
    - Menulis persen diskon dengan pembagian integer, misalnya `5 / 100`! Di C++,
      `5 / 100` bernilai `0` (bukan `0.05`) karena keduanya bertipe int. Selalu
      tulis `0.05` atau `5.0 / 100.0`.
    - Lupa mengganti placeholder namaMahasiswa, npmMahasiswa, dan kelasMahasiswa
      saat mengumpulkan tugas, atau menulis totalTagihanAkhir tanpa biayaAdmin.
 ============================================================================
*/
