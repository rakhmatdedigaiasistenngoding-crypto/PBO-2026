/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
 * Bahasa       : C++17 (Acuan Dasar / Baseline Reference)
 * Target UI    : Qt Framework (Desktop Industri / Embedded System)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c11:
 * Program ini merupakan kelanjutan dari Versi 1b1 (Array 2-Dimensi Homogen).
 * Pada Versi 1b1, kita sudah menyusun data inventaris ke dalam dua matriks
 * terpisah: matriks teks (barangString) dan matriks angka (barangInt).
 * Pada Versi 1c11 ini, kasir mulai bisa mencari produk berdasarkan Kode SKU
 * (Stock Keeping Unit) 4 karakter menggunakan percabangan:
 *   if - else if - else
 *
 * MENGAPA PERCABANGAN DI VERSI INI BERSIFAT "KAKU" (STRICT CASE-SENSITIVE)?
 * Komputer membandingkan teks huruf demi huruf berdasarkan nilai kode ASCII:
 *   - Huruf kapital 'B' bernilai ASCII 66
 *   - Huruf kecil   'b' bernilai ASCII 98
 * Karena 66 != 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
 * manusia. Konsep strict equality ini sengaja didemonstrasikan sebelum
 * mahasiswa mempelajari normalisasi huruf otomatis di Versi 1c12.
 *
 * BATASAN PEDAGOGI VERSI 1c11:
 * 1. BELUM menggunakan perulangan (for / while / do-while).
 * 2. BELUM menggunakan fungsi konversi huruf besar/kecil (toupper / tolower).
 * 3. BELUM menggunakan Class / Object (PBO murni baru dimulai di Versi 3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja hanya menyediakan 3 data barang master (B001, B002,
 * B003) dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka
 * (Harga). Atribut satuan (serta atribut pengembangan seperti ukuran & stok)
 * sengaja dihilangkan agar mahasiswa melengkapinya sesuai instruksi soal.
 *
 * STANDAR PENAMAAN INTERNASIONAL C++ (NAMING CONVENTIONS - ATURAN 4.3):
 * - camelCase        : digunakan untuk nama variabel lokal dan fungsi/prosedur
 *                      (contoh: kodeUjiGagal, tampilkanHeader).
 * - UPPER_SNAKE_CASE : digunakan untuk konstanta ukuran tetap/konfigurasi
 *                      (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 * - PascalCase       : disiapkan untuk nama tipe data bentukan/Class di PBO.
 * - snake_case       : lazim ditemukan pada pustaka standar C++ (std::string).
 *
 * CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Sesuai Aturan 4.3, konstanta C++ idealnya memakai UPPER_SNAKE_CASE. Namun,
 * demi konsistensi template watermark identitas lintas 9 bahasa (Aturan 12),
 * lima konstanta identitas (namaPengembang, namaMahasiswa, npmMahasiswa,
 * kelasMahasiswa, versiProgram) sengaja memakai gaya camelCase agar seragam
 * dengan panduan tugas mahasiswa di seluruh varian bahasa pemrograman.
 *
 * KOMPARASI BASELINE C++ (ATURAN 13):
 * C++ bertipe statis (statically typed) dan memungkinkan penulisan fungsi
 * prosedural langsung di luar class (berbeda dengan Java/C# yang mewajibkan
 * pembungkus class). Operator `==` pada `std::string` di C++ membandingkan
 * isi karakter secara langsung (seperti `.equals()` di Java atau `===` di
 * JavaScript/TypeScript/PHP).
 * ============================================================================
 */

#include <iostream> // Pustaka standar untuk menampilkan output ke terminal (std::cout)
#include <string>   // Pustaka tipe data teks modern C++ (std::string) dengan operator == aman

// ============================================================================
// KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
// ============================================================================
const int JUMLAH_BARANG = 3; // Contoh dosen dibatasi 3 produk awal (Missing Code)
const int KOLOM_TEKS    = 4; // Kolom: 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa satuan)
const int KOLOM_ANGKA   = 1; // Kolom: 0=Harga

// Variabel template identitas resmi (Aturan 12) - tampil di Header & Footer
const std::string namaPengembang = "Rakhmat Dedi G";
const std::string namaMahasiswa  = "Budi Santoso";
const std::string npmMahasiswa   = "22081010099";
const std::string kelasMahasiswa = "IF-26-PBO";
const std::string versiProgram   = "Versi 1c11";

// ============================================================================
// SUBPROGRAM PROSEDURAL (TANPA CLASS OOP)
// ============================================================================

/**
 * Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
 * Di paradigm prosedural, fungsi independen seperti ini disebut prosedur (void),
 * sedangkan di PBO kelak akan berubah menjadi Method di dalam sebuah Class.
 */
void tampilkanHeader() {
    std::cout << "======================================================================" << std::endl;
    std::cout << "WARUNG MAKMUR JAYA - SISTEM KASIR (" << versiProgram << ")" << std::endl;
    std::cout << "Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)" << std::endl;
    std::cout << "Pengembang      : " << namaPengembang << std::endl;
    std::cout << "======================================================================" << std::endl;
    std::cout << "[IDENTITAS MAHASISWA]" << std::endl;
    std::cout << "Kelas : " << kelasMahasiswa << std::endl;
    std::cout << "NPM   : " << npmMahasiswa << std::endl;
    std::cout << "Nama  : " << namaMahasiswa << std::endl;
    std::cout << "======================================================================" << std::endl;
}

/**
 * Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
 * Parameter array 2D dikirim ke fungsi dengan ukuran kolom tetap agar compiler
 * C++ tahu jarak lompatan alamat memori tiap barisnya.
 */
void tampilkanKatalog(
    const std::string barangString[JUMLAH_BARANG][KOLOM_TEKS],
    const int barangInt[JUMLAH_BARANG][KOLOM_ANGKA]
) {
    std::cout << "\n=== [C++] DATA BARANG WARUNG MAKMUR JAYA ===" << std::endl;

    // Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
    std::cout << "1. [" << barangString[0][0] << "] " << barangString[0][1]
              << " (" << barangString[0][2] << ") - Rp " << barangInt[0][0] << std::endl;

    std::cout << "2. [" << barangString[1][0] << "] " << barangString[1][1]
              << " (" << barangString[1][2] << ") - Rp " << barangInt[1][0] << std::endl;

    std::cout << "3. [" << barangString[2][0] << "] " << barangString[2][1]
              << " (" << barangString[2][2] << ") - Rp " << barangInt[2][0] << std::endl;

    std::cout << "======================================================================" << std::endl;
}

/**
 * Mencari barang berdasarkan kodeInput memakai percabangan kaku if - else if - else.
 * Pencocokan dilakukan apa adanya (strict case-sensitive) tanpa normalisasi huruf.
 */
void cariBarangDenganKodeKaku(
    const std::string& kodeInput,
    const std::string barangString[JUMLAH_BARANG][KOLOM_TEKS],
    const int barangInt[JUMLAH_BARANG][KOLOM_ANGKA]
) {
    std::cout << "KODE INPUT : " << kodeInput << std::endl;

    // Operator == pada std::string memeriksa kesamaan karakter demi karakter (ASCII)
    if (kodeInput == barangString[0][0]) {
        std::cout << "STATUS: Barang Ditemukan!" << std::endl;
        std::cout << "RINCIAN PRODUK:" << std::endl;
        std::cout << "- Kode     : " << barangString[0][0] << std::endl;
        std::cout << "- Nama     : " << barangString[0][1] << " (" << barangString[0][2] << ")" << std::endl;
        std::cout << "- Kategori : " << barangString[0][3] << std::endl;
        std::cout << "- Harga    : Rp " << barangInt[0][0] << std::endl;
    } else if (kodeInput == barangString[1][0]) {
        std::cout << "STATUS: Barang Ditemukan!" << std::endl;
        std::cout << "RINCIAN PRODUK:" << std::endl;
        std::cout << "- Kode     : " << barangString[1][0] << std::endl;
        std::cout << "- Nama     : " << barangString[1][1] << " (" << barangString[1][2] << ")" << std::endl;
        std::cout << "- Kategori : " << barangString[1][3] << std::endl;
        std::cout << "- Harga    : Rp " << barangInt[1][0] << std::endl;
    } else if (kodeInput == barangString[2][0]) {
        std::cout << "STATUS: Barang Ditemukan!" << std::endl;
        std::cout << "RINCIAN PRODUK:" << std::endl;
        std::cout << "- Kode     : " << barangString[2][0] << std::endl;
        std::cout << "- Nama     : " << barangString[2][1] << " (" << barangString[2][2] << ")" << std::endl;
        std::cout << "- Kategori : " << barangString[2][3] << std::endl;
        std::cout << "- Harga    : Rp " << barangInt[2][0] << std::endl;
    } else {
        // Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
        std::cout << "STATUS: [GAGAL] Barang TIDAK Ditemukan!" << std::endl;
        std::cout << "ALASAN: Kode '" << kodeInput
                  << "' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!"
                  << std::endl;
    }
}

/**
 * Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
 */
void tampilkanFooter() {
    std::cout << "\n======================================================================" << std::endl;
    std::cout << "[VERIFIKASI TUGAS MAHASISWA]" << std::endl;
    std::cout << "Versi Program             : " << versiProgram << std::endl;
    std::cout << "Pengembang Template       : " << namaPengembang << std::endl;
    std::cout << "Program diselesaikan oleh : " << namaMahasiswa << std::endl;
    std::cout << "NPM                       : " << npmMahasiswa << std::endl;
    std::cout << "Kelas                     : " << kelasMahasiswa << std::endl;
    std::cout << "======================================================================" << std::endl;
}

// ============================================================================
// ENTRY POINT UTAMA PROGRAM (MAIN)
// ============================================================================
int main() {
    // 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
    // Catatan Missing Code: atribut satuan sengaja belum dimasukkan di contoh dosen.
    const std::string barangString[JUMLAH_BARANG][KOLOM_TEKS] = {
        {"B001", "Beras Maknyuss",       "Maknyuss",     "Sembako"},
        {"B002", "Gula Pasir",           "Gulaku",       "Sembako"},
        {"B003", "Telur Ayam (Kiloan)",  "(Tanpa Merk)", "Sembako"}
    };

    // 2. Deklarasi & inisialisasi Matriks Angka [Harga]
    const int barangInt[JUMLAH_BARANG][KOLOM_ANGKA] = {
        {75000}, // Harga B001
        {18000}, // Harga B002
        {28000}  // Harga B003
    };

    // 3. Cetak Header & Identitas Mahasiswa
    tampilkanHeader();

    // 4. Tampilkan Katalog 3 Barang Master
    tampilkanKatalog(barangString, barangInt);

    // 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
    std::cout << "\n[SIMULASI 1: Kasir Menginput Huruf Kecil]" << std::endl;
    const std::string kodeUjiGagal = "b002";
    cariBarangDenganKodeKaku(kodeUjiGagal, barangString, barangInt);

    // 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
    std::cout << "\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]" << std::endl;
    const std::string kodeUjiBerhasil = "B002";
    cariBarangDenganKodeKaku(kodeUjiBerhasil, barangString, barangInt);

    // 7. Cetak Footer & Identitas Penutup
    tampilkanFooter();

    return 0; // Menandakan program berakhir normal tanpa galat (exit code 0)
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
    [Mulai]
      └──> int main()
            ├──> Inisialisasi matriks barangString[3][4] & barangInt[3][1]
            ├──> tampilkanHeader() ──> Cetak judul & biodata (Aturan 12)
            ├──> tampilkanKatalog() ─> Cetak 3 produk master secara manual
            ├──> Simulasi 1: kodeUjiGagal = "b002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "b002" == "B001" ? (False)
            │            ├── "b002" == "B002" ? (False, karena 'b' != 'B')
            │            ├── "b002" == "B003" ? (False)
            │            └── Masuk blok else ──> Cetak [GAGAL] Case-Sensitive
            ├──> Simulasi 2: kodeUjiBerhasil = "B002"
            │      └──> cariBarangDenganKodeKaku()
            │            ├── "B002" == "B001" ? (False)
            │            └── "B002" == "B002" ? (True!) ──> Cetak Rincian B002
            ├──> tampilkanFooter() ──> Cetak verifikasi identitas penutup
            └──> return 0 ──> [Selesai]

 2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
    - `#include <string>` (std::string):
      Di C lama, string hanyalah array `char[]` yang membandingkan alamat
      pointer jika memakai `==` (harus memakai `strcmp()`). Dengan `std::string`
      di C++, operator `==` sudah di-overload sehingga langsung membandingkan
      isi karakter byte-by-byte di memori secara aman.
    - `#include <iostream>` (std::cout, std::endl):
      Menyediakan aliran output standar berbasis stream. `std::endl` tidak hanya
      mencetak baris baru (`\n`), tetapi juga memaksa buffer output langsung
      ditampilkan ke layar (flush).
    - Pemetaan Lintas Bahasa (Apple-to-Apple):
      * C++        : `kodeInput == barangString[0][0]` (statically typed, tanpa class)
      * Java       : `kodeInput.equals(barangString[0][0])` (wajib dalam class; `==` di Java hanya cek referensi objek!)
      * C#         : `kodeInput == barangString[0, 0]` (wajib dalam class)
      * Python     : `kode_input == barang_string[0][0]` (dynamically typed)
      * JS/TS/PHP  : `kodeInput === barangString[0][0]` (strict equality tanpa konversi tipe)

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Tertukar operator `=` (assignment/pengisian nilai) dengan `==` (perbandingan):
      Menulis `if (kodeInput = "B001")` di C++ mengubah isi variabel, bukan
      membandingkan! Menjadikan `barangString` bertipe `const` dan mengaktifkan
      flag compiler `-Wall -Wextra` membantu mendeteksi kesalahan ini sejak dini.
    - Lupa menambahkan blok `else` di akhir rantai `if - else if`:
      Tanpa blok `else`, saat kasir salah mengetik huruf kecil `"b002"`, program
      akan diam saja tanpa memberi umpan balik error ke pengguna.
    - Salah memahami sifat Case-Sensitive ASCII:
      Komputer tidak mengenal konsep "huruf mirip". Karakter `'B'` (01000010)
      dan `'b'` (01100010) memiliki pola bit berbeda di RAM, sehingga butuh
      normalisasi eksplisit (yang baru akan dipelajari pada Versi 1c12).
 ============================================================================
*/
