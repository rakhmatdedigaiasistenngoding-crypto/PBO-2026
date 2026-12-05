/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: switch-case) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Desktop Industri / Embedded System)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c20:
 * Pada versi ini, kita belajar struktur PERCABANGAN MULTI-ARAH yang super ngebut:
 * `switch - case - break - default` berbasis Nomor Urut Menu (Integer: 1, 2, 3...).
 *
 * 💡 MENGAPA SWITCH-CASE DIPAKAI DI VERSI INI?
 * 1. Di seri 1c1, kita terpaksa memakai `if-else` karena C++ menolak `std::string`
 *    di dalam `switch`.
 * 2. Di Versi 1c20 ini, input kasir berupa BILANGAN BULAT (Integer).
 *    Seluruh bahasa (termasuk C++) mendukung penuh `switch` untuk angka bulat
 *    karena compiler dapat mengoptimasikannya menjadi Jump Table O(1) yang instan!
 *
 * 💡 STRUKTUR DATA (PROSEDURAL TANPA OOP & TANPA LOOP):
 * Tetap memakai matriks 2D homogen dari Versi 1b1:
 * - barangString[3][4] : Matriks teks (Kode, Nama, Merk, Kategori)
 * - barangInt[3][1]    : Matriks angka (Harga)
 * Rumus pemetaan koordinat: indeksBaris = nomorMenu - 1 (Menu 1 -> Baris 0).
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - C++ CORE GUIDELINES):
 * 1. Nama File     : PascalCase dengan pemisah underscore (Program_Kasir_1c20.cpp).
 * 2. Variabel Lokal: camelCase (contoh: barangString, pilihanNomor1).
 * 3. Konstanta     : Menurut C++ Core Guidelines (Aturan 4.3), konstanta lazimnya
 *                    memakai UPPER_SNAKE_CASE (misal: MAX_BARANG). Namun khusus
 *                    variabel identitas template Aturan 12 (namaPengembang,
 *                    namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram),
 *                    penamaan sengaja dikompromikan ke camelCase agar seragam di
 *                    seluruh template tugas mahasiswa lintas bahasa.
 *
 * 💡 BATASAN KETAT PEDAGOGI:
 * Program ini SENGAJA BELUM MENGGUNAKAN LOOPING (for/while/do-while) dan
 * BELUM MENGGUNAKAN OOP (Class/Object).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal (case 1 s.d. case 3) tanpa
 * atribut tambahan seperti ukuran, stok, maupun satuan produk. Mahasiswa bertugas
 * memperluas matriks, melengkapi atribut yang dihilangkan, dan menambah cabang case.
 */

#include <iostream> // Pustaka standar aliran Input/Output terminal (cin, cout, endl)
#include <string>   // Pustaka tipe data teks dinamis std::string

using namespace std; // Membuka ruang nama std agar cout/string bisa ditulis singkat

int main() {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Disimpan sebagai const string agar nilainya aman tidak berubah saat runtime.
    // (Kompromi Aturan 12 vs 4.3: pakai camelCase sesuai nama template wajib).
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1c20";

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR " << versiProgram << endl;
    cout << "Modul Praktikum: Menu Pilihan Cepat via ID Angka (Switch-Case)" << endl;
    cout << "======================================================================" << endl;
    cout << "[IDENTITAS PENGEMBANG & MAHASISWA]" << endl;
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Nama       : " << namaMahasiswa << endl;
    cout << "======================================================================" << endl;

    // ========================================================================
    // 3. DEKLARASI & INISIALISASI MATRIKS 2-DIMENSI (3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    string barangString[3][4] = {
        {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"},
        {"B002", "Gula Pasir", "Gulaku", "Sembako"},
        {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}
    };

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga]
    int barangInt[3][1] = {
        {75000},
        {18000},
        {28000}
    };

    // ========================================================================
    // 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
    // ========================================================================
    // Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
    cout << "\n=== [C++] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===" << endl;
    cout << "1. " << barangString[0][1] << " (" << barangString[0][2] << ") - Rp " << barangInt[0][0] << endl;
    cout << "2. " << barangString[1][1] << " (" << barangString[1][2] << ") - Rp " << barangInt[1][0] << endl;
    cout << "3. " << barangString[2][1] << " (" << barangString[2][2] << ") - Rp " << barangInt[2][0] << endl;
    cout << "===================================================" << endl;

    // ========================================================================
    // 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
    // ========================================================================
    int pilihanNomor1 = 2; // Simulasi kasir menekan angka 2 (Gula Pasir)
    cout << "\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]" << endl;
    cout << "NOMOR MENU DIPILIH : " << pilihanNomor1 << endl;

    // switch-case mengevaluasi nilai integer diskrit lalu lompat ke case yang cocok
    switch (pilihanNomor1) {
        case 1:
            // Menu 1 dipetakan ke baris indeks 0 (1 - 1 = 0)
            cout << "STATUS: Barang Ditemukan via Switch-Case!" << endl;
            cout << "RINCIAN PRODUK:" << endl;
            cout << "- Nomor Urut : 1" << endl;
            cout << "- Kode SKU   : " << barangString[0][0] << endl;
            cout << "- Nama       : " << barangString[0][1] << " (" << barangString[0][2] << ")" << endl;
            cout << "- Kategori   : " << barangString[0][3] << endl;
            cout << "- Harga      : Rp " << barangInt[0][0] << endl;
            break; // Wajib ada! Memaksa program keluar dari blok switch agar tidak bocor ke case 2

        case 2:
            // Menu 2 dipetakan ke baris indeks 1 (2 - 1 = 1)
            cout << "STATUS: Barang Ditemukan via Switch-Case!" << endl;
            cout << "RINCIAN PRODUK:" << endl;
            cout << "- Nomor Urut : 2" << endl;
            cout << "- Kode SKU   : " << barangString[1][0] << endl;
            cout << "- Nama       : " << barangString[1][1] << " (" << barangString[1][2] << ")" << endl;
            cout << "- Kategori   : " << barangString[1][3] << endl;
            cout << "- Harga      : Rp " << barangInt[1][0] << endl;
            break;

        case 3:
            // Menu 3 dipetakan ke baris indeks 2 (3 - 1 = 2)
            cout << "STATUS: Barang Ditemukan via Switch-Case!" << endl;
            cout << "RINCIAN PRODUK:" << endl;
            cout << "- Nomor Urut : 3" << endl;
            cout << "- Kode SKU   : " << barangString[2][0] << endl;
            cout << "- Nama       : " << barangString[2][1] << " (" << barangString[2][2] << ")" << endl;
            cout << "- Kategori   : " << barangString[2][3] << endl;
            cout << "- Harga      : Rp " << barangInt[2][0] << endl;
            break;

        default:
            // Jalur pengaman otomatis jika angka di luar 1..3
            cout << "STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!" << endl;
            cout << "PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d. 3)." << endl;
            break;
    }

    cout << "---------------------------------------------------" << endl;

    // ========================================================================
    // 6. SIMULASI 2: KASIR MEMILIH NOMOR MENU SALAH (NOMOR 99 -> DEFAULT)
    // ========================================================================
    int pilihanNomor2 = 99; // Simulasi salah input angka 99 yang tidak ada di papan menu
    cout << "\n[SIMULASI 2: Kasir Memilih Nomor Menu Salah]" << endl;
    cout << "NOMOR MENU DIPILIH : " << pilihanNomor2 << endl;

    switch (pilihanNomor2) {
        case 1:
            cout << "STATUS: Barang Ditemukan (" << barangString[0][1] << ")!" << endl;
            break;
        case 2:
            cout << "STATUS: Barang Ditemukan (" << barangString[1][1] << ")!" << endl;
            break;
        case 3:
            cout << "STATUS: Barang Ditemukan (" << barangString[2][1] << ")!" << endl;
            break;
        default:
            // Karena 99 tidak cocok dengan case 1, 2, maupun 3, CPU langsung ke sini
            cout << "STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!" << endl;
            cout << "PESAN : Nomor " << pilihanNomor2 << " di luar jangkauan menu warung (1 s.d. 3)!" << endl;
            break;
    }

    // ========================================================================
    // 7. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    cout << "\n======================================================================" << endl;
    cout << "[VERIFIKASI TUGAS & IDENTITAS]" << endl;
    cout << "Versi Program             : " << versiProgram << endl;
    cout << "Pengembang Template       : " << namaPengembang << endl;
    cout << "Program diselesaikan oleh : " << namaMahasiswa << endl;
    cout << "NPM                       : " << npmMahasiswa << endl;
    cout << "Kelas                     : " << kelasMahasiswa << endl;
    cout << "======================================================================" << endl;

    return 0; // Mengembalikan kode status 0 ke OS (tanda program sukses tanpa error)
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi konstanta identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi matriks barangString[3][4] dan barangInt[3][1]
      ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3
      ├──> [Simulasi 1] Evaluasi switch(2) ──► Lompat langsung ke case 2
      │     ├──> Akses baris indeks (2 - 1 = 1): Gula Pasir (Rp 18000)
      │     └──> break; ──► Langsung keluar dari blok switch
      ├──> [Simulasi 2] Evaluasi switch(99) ──► Tidak ada case yang cocok
      │     └──> Masuk ke blok default: ──► Cetak pesan error defensif
      ├──> Cetak Footer Verifikasi Identitas (Aturan 12)
      └──> return 0; ──► [Selesai]

 2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `#include <iostream>` (Input/Output Stream):
      Menyediakan objek global `std::cout` (Character Output) untuk menulis
      aliran byte ke layar terminal dan `std::endl` untuk menyisipkan baris
      baru sekaligus melakukan *flush* buffer memori.
    - `#include <string>`:
      Menyediakan tipe teks modern `std::string` yang mengelola alokasi memori
      teks secara otomatis di heap/SSO (Small String Optimization), jauh lebih
      aman daripada array `char[]` bergaya C klasik.
    - Cara Kerja `switch - case` di Memori (Jump Table O(1)):
      Berbeda dengan `if - else if` yang mengecek kondisi satu per satu secara
      berurutan (O(N)), compiler C++ umumnya mengompilasi `switch` bilangan
      bulat rapat (1, 2, 3) menjadi *Jump Table* di kode mesin sehingga CPU
      bisa melompat langsung ke alamat instruksi `case` tujuan dalam waktu O(1).
    - Mengapa C++ Melarang `std::string` di `switch`?
      Pada C++, label `case` wajib berupa konstanta integral/enum yang dapat
      dievaluasi pada waktu kompilasi (*compile-time constant*). Tipe `std::string`
      adalah objek kompleks sehingga tidak bisa dijadikan label `case`.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
    - C++, Java, C#, PHP, JS, TS, Dart : Memakai `switch`, `case`, `break`, `default`.
    - Kotlin                           : Memakai ekspresi modern `when (pilihan) { 1 -> ... else -> ... }`.
    - Python                           : Memakai `match-case` (Python 3.10+) atau rantai `if-elif-else`.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Fall-Through Bug (Lupa `break;`)**:
      Jika `break;` di akhir `case 1:` lupa ditulis, maka setelah mengeksekusi
      `case 1`, program akan terus merembes menjalankan isi `case 2:` sampai
      menemukan `break;` atau kurung kurawal penutup `}`!
    - **Memasukkan `double` atau `std::string` ke `switch(...)`**:
      Memicu compiler error karena `switch` C++ hanya menerima tipe integral/char/enum.
    - **Salah Pemetaan Indeks Array (Off-by-One Error)**:
      Nomor menu dimulai dari `1`, sedangkan indeks array C++ dimulai dari `0`.
      Jangan sampai `case 1:` membaca `barangString[1][...]`! Rumus wajibnya
      adalah `indeksBaris = nomorMenu - 1`.
    - **Melupakan Blok `default:`**:
      Tanpa `default:`, program akan diam membisu tanpa pesan error saat kasir
      salah menekan nomor menu yang tidak terdaftar.
 ============================================================================
*/
