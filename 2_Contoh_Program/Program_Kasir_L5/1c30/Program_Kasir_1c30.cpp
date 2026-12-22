/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Desktop Industri / Embedded System)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya naik level untuk melayani
 * TRANSAKSI JAMAK (Multi-Item Shopping Cart) memakai ALOKASI SLOT STATIS
 * (Slot Belanja 1 dan Slot Belanja 2) tanpa perulangan.
 *
 * 💡 MENGAPA MENGGUNAKAN SLOT STATIS TANPA LOOP?
 * Materi Perulangan (Looping: for/while/do-while) baru akan dipelajari di
 * Seri 1d. Tanpa looping, cara menampung lebih dari 1 barang dalam satu struk
 * adalah menyiapkan beberapa wadah variabel terpisah (Slot 1 & Slot 2), lalu
 * memproses pencocokan kode dan perkalian subtotalnya secara berurutan.
 * Pendekatan ini sengaja dibuat agar kamu merasakan langsung betapa repotnya
 * menyalin logika yang sama berkali-kali—supaya nanti di Seri 1d kamu makin
 * paham mengapa looping itu penyelamat hidup programmer!
 *
 * 💡 FORMULA BISNIS VERSI 1c30:
 * 1. Subtotal Slot = Jumlah Beli (qty) * Harga Satuan (harga)
 * 2. Total Tagihan = subtotal1 + subtotal2
 *
 * 💡 STRUKTUR DATA & PARADIGMA (PROSEDURAL TANPA OOP & TANPA LOOP):
 * - Tetap memakai matriks 2D homogen dari Versi 1b1:
 *   * barangString[3][4] : Matriks teks [Kode, Nama, Merk, Kategori]
 *   * barangInt[3][1]    : Matriks angka [Harga]
 * - Pencocokan Kode Barang menggunakan `if - else if - else` karena C++
 *   tidak mendukung `std::string` pada pernyataan `switch`.
 * - Aturan 13 (Transisi Terminologi Menuju PBO):
 *   Variabel lokal seperti `nama1` atau `harga1` di sini masih berdiri
 *   sendiri secara prosedural; nanti di Seri 3a variabel semacam ini akan
 *   dibungkus menjadi *Atribut / Field* milik sebuah objek.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - C++ CORE GUIDELINES):
 * 1. Nama File     : PascalCase dengan pemisah underscore (Program_Kasir_1c30.cpp).
 * 2. Variabel Lokal: camelCase (contoh: barangString, pilihanKode1, totalTagihan).
 * 3. Konstanta     : Menurut C++ Core Guidelines (Aturan 4.3), konstanta lazimnya
 *                    memakai UPPER_SNAKE_CASE (misal: MAX_ITEM). Namun khusus
 *                    variabel identitas template Aturan 12 (namaPengembang,
 *                    namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram),
 *                    penamaan sengaja dikompromikan ke camelCase agar seragam di
 *                    seluruh template tugas mahasiswa lintas bahasa.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 */

#include <iostream> // Pustaka standar aliran Input/Output terminal (cout, endl)
#include <string>   // Pustaka tipe data teks modern std::string untuk menyimpan nama/kode produk

using namespace std; // Membuka ruang nama std agar cout, string, dan endl bisa ditulis ringkas

int main() {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Disimpan sebagai const string agar nilainya terkunci aman selama program berjalan.
    // (Kompromi Aturan 12 vs 4.3: pakai camelCase sesuai nama template wajib).
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1c30";

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR " << versiProgram << endl;
    cout << "Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal" << endl;
    cout << "======================================================================" << endl;
    cout << "[IDENTITAS PENGEMBANG & MAHASISWA]" << endl;
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Nama       : " << namaMahasiswa << endl;
    cout << "======================================================================" << endl;

    // ========================================================================
    // 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    string barangString[3][4] = {
        {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"},
        {"B002", "Gula Pasir", "Gulaku", "Sembako"},
        {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}
    };

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
    int barangInt[3][1] = {
        {75000},
        {18000},
        {28000}
    };

    // ========================================================================
    // 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
    // ========================================================================
    // Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
    cout << "\nDAFTAR PRODUK PILIHAN DI ETALASE:" << endl;
    cout << "1. [" << barangString[0][0] << "] " << barangString[0][1]
         << " (" << barangString[0][2] << ") - Rp " << barangInt[0][0] << endl;
    cout << "2. [" << barangString[1][0] << "] " << barangString[1][1]
         << " (" << barangString[1][2] << ") - Rp " << barangInt[1][0] << endl;
    cout << "3. [" << barangString[2][0] << "] " << barangString[2][1]
         << " (" << barangString[2][2] << ") - Rp " << barangInt[2][0] << endl;
    cout << "======================================================================" << endl;

    // ========================================================================
    // 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
    // ========================================================================
    cout << "\n[MEMULAI PENGISIAN KERANJANG BELANJA]" << endl;

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 1 ---
    // ------------------------------------------------------------------------
    string pilihanKode1 = "B001"; // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
    int qty1 = 2;                 // Simulasi jumlah beli = 2

    // Variabel penampung data Slot 1 (selalu diinisialisasi agar bebas nilai sampah memori)
    string nama1 = "Barang Tidak Ditemukan";
    string merk1 = "-";
    int harga1 = 0;
    int subtotal1 = 0;

    // Pencocokan kode barang Slot 1 memakai rantai percabangan if-else if
    if (pilihanKode1 == barangString[0][0]) {
        nama1 = barangString[0][1];
        merk1 = barangString[0][2];
        harga1 = barangInt[0][0];
    } else if (pilihanKode1 == barangString[1][0]) {
        nama1 = barangString[1][1];
        merk1 = barangString[1][2];
        harga1 = barangInt[1][0];
    } else if (pilihanKode1 == barangString[2][0]) {
        nama1 = barangString[2][1];
        merk1 = barangString[2][2];
        harga1 = barangInt[2][0];
    } else {
        // Jalur pengaman defensif jika kode produk tidak terdaftar di katalog
        nama1 = "Barang Tidak Ditemukan";
        merk1 = "-";
        harga1 = 0;
    }

    // Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
    if (qty1 > 0) {
        subtotal1 = qty1 * harga1;
    }

    cout << "--- Slot Belanja 1 Ditambahkan ---" << endl;
    cout << "Item      : [" << pilihanKode1 << "] " << nama1 << " (" << merk1 << ")" << endl;
    cout << "Harga     : Rp " << harga1 << endl;
    cout << "Kuantitas : " << qty1 << endl;
    cout << "Subtotal  : Rp " << subtotal1 << endl;

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 2 ---
    // ------------------------------------------------------------------------
    string pilihanKode2 = "B002"; // Simulasi kasir memilih Kode B002 (Gula Pasir)
    int qty2 = 3;                 // Simulasi jumlah beli = 3

    // Variabel penampung data Slot 2
    string nama2 = "Barang Tidak Ditemukan";
    string merk2 = "-";
    int harga2 = 0;
    int subtotal2 = 0;

    // Pencocokan kode barang Slot 2 (salinan logika yang sama untuk slot berbeda)
    if (pilihanKode2 == barangString[0][0]) {
        nama2 = barangString[0][1];
        merk2 = barangString[0][2];
        harga2 = barangInt[0][0];
    } else if (pilihanKode2 == barangString[1][0]) {
        nama2 = barangString[1][1];
        merk2 = barangString[1][2];
        harga2 = barangInt[1][0];
    } else if (pilihanKode2 == barangString[2][0]) {
        nama2 = barangString[2][1];
        merk2 = barangString[2][2];
        harga2 = barangInt[2][0];
    } else {
        nama2 = "Barang Tidak Ditemukan";
        merk2 = "-";
        harga2 = 0;
    }

    // Hitung subtotal Slot 2
    if (qty2 > 0) {
        subtotal2 = qty2 * harga2;
    }

    cout << "\n--- Slot Belanja 2 Ditambahkan ---" << endl;
    cout << "Item      : [" << pilihanKode2 << "] " << nama2 << " (" << merk2 << ")" << endl;
    cout << "Harga     : Rp " << harga2 << endl;
    cout << "Kuantitas : " << qty2 << endl;
    cout << "Subtotal  : Rp " << subtotal2 << endl;

    // ========================================================================
    // 6. AKUMULASI GRAND TOTAL BELANJA
    // ========================================================================
    int totalTagihan = subtotal1 + subtotal2;

    // ========================================================================
    // 7. CETAK STRUK BELANJA KASIR TERPADU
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
    cout << "TOTAL TAGIHAN KESELURUHAN : Rp " << totalTagihan << endl;
    cout << "======================================================================" << endl;
    cout << "Terima kasih telah berbelanja di Warung Makmur Jaya!" << endl;

    // ========================================================================
    // 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "[VERIFIKASI TUGAS & IDENTITAS]" << endl;
    cout << "Versi Program             : " << versiProgram << endl;
    cout << "Pengembang Template       : " << namaPengembang << endl;
    cout << "Program diselesaikan oleh : " << namaMahasiswa << endl;
    cout << "NPM                       : " << npmMahasiswa << endl;
    cout << "Kelas                     : " << kelasMahasiswa << endl;
    cout << "======================================================================" << endl;

    return 0; // Mengembalikan kode status 0 ke OS (tanda eksekusi sukses tanpa galat)
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi konstanta identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi matriks barangString[3][4] dan barangInt[3][1]
      ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
      ├──> [Slot 1] Cocokkan kode "B001" via if-else if ──► subtotal1 = 2 * 75000 = 150000
      ├──> [Slot 2] Cocokkan kode "B002" via if-else if ──► subtotal2 = 3 * 18000 = 54000
      ├──> [Total] Akumulasi Grand Total: totalTagihan = 150000 + 54000 = 204000
      ├──> Cetak Struk Transaksi Belanja Warung Makmur Jaya
      ├──> Cetak Footer Verifikasi Tugas & Identitas (Aturan 12)
      └──> return 0; ──► [Selesai]

 2. BEDAH MENDALAM PUSTAKA & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `#include <iostream>` & `#include <string>`:
      `<iostream>` menyediakan aliran I/O standar (`std::cout`, `std::endl`),
      sedangkan `<string>` menyediakan kelas teks `std::string` yang mengelola
      memori karakter secara otomatis dan mendukung operator perbandingan `==`
      secara langsung (tidak seperti `char[]` bergaya C yang harus memakai `strcmp`).
    - Mengapa `if - else if` Dipakai Lagi untuk Kode String?
      Berbeda dengan Versi 1c20 yang memakai ID angka (`int`) di `switch`, pada
      Versi 1c30 kode produk berbentuk teks (`"B001"`, `"B002"`). Di C++, label
      `case` dalam `switch` hanya menerima konstanta bilangan bulat/enum,
      sehingga perbandingan `std::string` wajib memakai `if - else if`.
    - Alokasi Slot Statis vs Duplikasi Kode:
      Perhatikan bahwa blok Slot 1 dan Slot 2 memiliki struktur percabangan yang
      hampir kembar. Jika toko harus melayani 10 slot, penulisan manual menjadi
      sangat panjang dan rawan salah ketik. Masalah inilah yang menjadi alasan
      mengapa Seri 1d memperkenalkan perulangan (`for`/`while`) dan Seri 2a
      memperkenalkan fungsi/prosedur (prinsip DRY - Don't Repeat Yourself).

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - C++, Python, Dart       : Fungsi `main()` bisa berdiri prosedural di level
                                teratas tanpa harus dibungkus deklarasi `class`.
    - Java & C#               : Sintaks bahasa mewajibkan wadah `class Program`
                                untuk menampung `Main`, walaupun logika di
                                dalamnya masih prosedural murni (belum OOP).
    - Perbandingan String     : C++, Python, C#, JS, TS, PHP, Kotlin, dan Dart
                                memakai `==` untuk isi teks, sedangkan Java wajib
                                memakai `.equals()` agar membandingkan isi string
                                dan bukan alamat referensi objeknya.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Variabel Tidak Diinisialisasi**:
      Di C++, variabel lokal `int harga1;` tanpa `= 0` berisi nilai acak sisa
      memori (*garbage value*) sehingga subtotal bisa meledak tak terduga.
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Salah mengetik `subtotal2 = qty2 * harga1;` saat menyalin blok Slot 1 ke
      Slot 2 akan menghasilkan total tagihan yang keliru tanpa error kompilator.
    - **Memakai `=` Bukan `==` di Kondisi `if`**:
      `if (pilihanKode1 = "B001")` adalah assignment, bukan perbandingan kesamaan.
 ============================================================================
*/
