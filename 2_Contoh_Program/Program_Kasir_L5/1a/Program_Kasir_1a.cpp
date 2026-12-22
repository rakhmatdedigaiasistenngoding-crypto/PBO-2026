/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1a (Prototype Variabel Tunggal Sekuensial)
 * Bahasa       : C++ (Baseline / Tolok Ukur Utama Lintas Bahasa)
 * Target UI    : Qt Framework (Aplikasi Desktop Industri & Sistem Kasir POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1A:
 * Ini adalah titik start paling dasar (level 0 menuju PBO) untuk belajar
 * bagaimana komputer menyimpan dan menampilkan data menggunakan variabel
 * tunggal secara sekuensial (berurutan dari atas ke bawah).
 * - Belum ada Array / List.
 * - Belum ada Percabangan (if / switch).
 * - Belum ada Perulangan (for / while / do-while).
 * - Belum ada fungsi tambahan, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS C++):
 * Mengacu pada C++ Core Guidelines & Google/LLVM Style Guide:
 * 1. camelCase        : Dipakai untuk variabel lokal & parameter (contoh:
 *                       nama1, harga1, merk2) agar ringkas dan mudah dibaca.
 * 2. PascalCase       : Dipakai untuk nama tipe bentukan (Class/Struct) nanti
 *                       saat kita masuk ke materi PBO (Versi 3a).
 * 3. snake_case       : Dipakai secara luas pada pustaka standar STL C++
 *                       (misal: std::string, std::to_string).
 * 4. UPPER_SNAKE_CASE : Standar umum C++ untuk konstanta global atau makro
 *                       (misal: MAX_ITEM, PAJAK_PPN).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut Aturan 4.3, konstanta (`const`) di C++ lazim ditulis
 * dengan UPPER_SNAKE_CASE (misal: NAMA_PENGEMBANG). Namun, pada program ini
 * variabel identitas template (`namaPengembang`, `namaMahasiswa`,
 * `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) sengaja ditulis memakai
 * camelCase sebagai kompromi agar selaras dan konsisten dengan Aturan 12
 * lintas seluruh bahasa pemrograman (C++, Java, Python, JS, TS, PHP, C#,
 * Kotlin, dan Dart).
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - C++ bersifat multi-paradigma dan statically-typed (tipe data seperti
 *   `string` dan `int` wajib ditulis di awal). Berbeda dengan Java atau C#
 *   yang "memaksa" kode dibungkus di dalam class sejak baris pertama, C++
 *   mengizinkan fungsi `int main()` berdiri langsung secara prosedural.
 * - Variabel vs Atribut: Pada Versi 1a ini, `nama1`, `harga1`, dsb masih
 *   berstatus "Variabel" biasa karena berdiri sendiri di dalam `main()`.
 *   Nanti di Versi 3a (PBO), variabel tersebut akan dibungkus ke dalam sebuah
 *   Class dan istilahnya berubah menjadi "Atribut" (Field / Property).
 * - Fungsi vs Method: `main()` di sini adalah fungsi prosedural bebas, bukan
 *   "Method" yang menempel pada sebuah objek/class.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Program contoh dosen ini sengaja dibatasi hanya memuat 3 barang contoh
 * (Beras Ramos, Minyak Goreng, Mie Instan) dengan 4 atribut inti per barang
 * (`nama`, `merk`, `kategori`, `harga`). Atribut pelengkap seperti satuan,
 * stok, dan ukuran sengaja DIHILANGKAN agar mahasiswa berlatih menganalisis
 * kebutuhan data, memilih tipe data yang tepat, serta melengkapinya dengan
 * penamaan variabel unik berakhiran NPM pada tugas mandiri.
 */

#include <iostream> // Pustaka standar I/O Stream C++ (menyediakan std::cout untuk mencetak teks ke layar terminal)
#include <string>   // Pustaka STL untuk tipe data teks `string` yang aman dan ukurannya dinamis

using namespace std; // Membuka ruang lingkup standar (`std`) agar kita bisa langsung menulis `cout` dan `string` tanpa awalan `std::`

int main() { // Titik masuk utama (entry point) program C++; sistem operasi mulai mengeksekusi baris dari sini
    // ========================================================================
    // 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
    // ========================================================================
    // Kata kunci `const` mengunci nilai variabel agar bersifat read-only (tidak bisa diubah selama program jalan).
    const string namaPengembang = "Rakhmat Dedi G"; // Identitas pengembang template/baseline dosen
    const string namaMahasiswa  = "Budi Santoso";   // Template nama lengkap mahasiswa (wajib diganti saat tugas)
    const string npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai penanda keaslian karya
    const string kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
    const string versiProgram   = "Versi 1a";       // Label versi program yang sedang dieksekusi

    // ========================================================================
    // 2. DEKLARASI & INISIALISASI DATA BARANG (VARIABEL TUNGGAL SEKUENSIAL)
    // ========================================================================
    // Karena belum memakai Array maupun Class, setiap data barang harus
    // disiapkan satu per satu seperti mengisi laci terpisah di memori RAM.

    // --- Barang 1: Beras Ramos ---
    string nama1     = "Beras Ramos"; // Menyimpan teks nama produk ke-1
    string merk1     = "Maknyuss";    // Menyimpan teks merk dagang produk ke-1
    string kategori1 = "Sembako";     // Menyimpan kategori produk ke-1
    int    harga1    = 75000;         // Tipe `int` (bilangan bulat) pas untuk rupiah tanpa sen (Rp 75.000)

    // --- Barang 2: Minyak Goreng ---
    string nama2     = "Minyak Goreng"; // Variabel mandiri terpisah untuk nama produk ke-2
    string merk2     = "Bimoli";        // Merk dagang produk ke-2
    string kategori2 = "Sembako";       // Kategori produk ke-2
    int    harga2    = 18000;           // Harga produk ke-2 dalam satuan rupiah (Rp 18.000)

    // --- Barang 3: Mie Instan ---
    string nama3     = "Mie Instan"; // Variabel mandiri terpisah untuk nama produk ke-3
    string merk3     = "Indomie";    // Merk dagang produk ke-3
    string kategori3 = "Makanan";    // Kategori produk ke-3
    int    harga3    = 3000;         // Harga produk ke-3 dalam satuan rupiah (Rp 3.000)

    // [Catatan Missing Code]: Variabel satuan, stok, dan ukuran sengaja belum
    // dibuat di contoh dosen agar menjadi tantangan analisis bagi mahasiswa.

    // ========================================================================
    // 3. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    // ========================================================================
    // Operator `<<` (stream insertion) mendorong teks mengalir ke objek `cout` (layar konsol).
    // Karakter `\n` membuat baris baru lebih cepat daripada `endl` karena tidak memaksa flush berulang.
    cout << "======================================================================\n";
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR (" << versiProgram << ")\n";
    cout << "Modul Praktikum : Variabel Tunggal Sekuensial Primitif [C++]\n";
    cout << "Pengembang      : " << namaPengembang << "\n";
    cout << "----------------------------------------------------------------------\n";
    cout << "[IDENTITAS MAHASISWA]\n";
    cout << "Nama  : " << namaMahasiswa << "\n";
    cout << "NPM   : " << npmMahasiswa << "\n";
    cout << "Kelas : " << kelasMahasiswa << "\n";
    cout << "======================================================================\n\n";

    // ========================================================================
    // 4. CETAK DAFTAR DATA BARANG SECARA SEKUENSIAL (TANPA LOOP)
    // ========================================================================
    // Karena belum belajar perulangan (for/while), tiap barang dicetak manual satu per satu.
    cout << "=== [C++] DATA BARANG WARUNG MAKMUR JAYA ===\n\n";

    // Cetak Barang 1
    cout << "1. " << nama1 << " (" << merk1 << ")\n";
    cout << "   Kategori : " << kategori1 << "\n";
    cout << "   Harga    : Rp " << harga1 << "\n\n";

    // Cetak Barang 2
    cout << "2. " << nama2 << " (" << merk2 << ")\n";
    cout << "   Kategori : " << kategori2 << "\n";
    cout << "   Harga    : Rp " << harga2 << "\n\n";

    // Cetak Barang 3
    cout << "3. " << nama3 << " (" << merk3 << ")\n";
    cout << "   Kategori : " << kategori3 << "\n";
    cout << "   Harga    : Rp " << harga3 << "\n\n";

    // ========================================================================
    // 5. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
    // ========================================================================
    cout << "======================================================================\n";
    cout << "[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]\n";
    cout << "Versi Program             : " << versiProgram << "\n";
    cout << "Pengembang Template       : " << namaPengembang << "\n";
    cout << "Diselesaikan oleh (Mhs)   : " << namaMahasiswa << "\n";
    cout << "NPM                       : " << npmMahasiswa << "\n";
    cout << "Kelas                     : " << kelasMahasiswa << "\n";
    cout << "======================================================================" << endl; // `endl` menutup output sekaligus mengosongkan buffer layar

    return 0; // Mengembalikan exit code 0 ke Sistem Operasi sebagai tanda eksekusi sukses tanpa error
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [Masuk ke fungsi int main()]
       |
       v
    {{Siapkan konstanta identitas Aturan 12:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Alokasi memori & inisialisasi 3 set variabel tunggal sekuensial:
      Barang 1 (nama1..harga1), Barang 2 (nama2..harga2), Barang 3 (nama3..harga3)}}
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via cout/]
       |
       v
    [/Cetak rincian Barang 1, Barang 2, dan Barang 3 secara berurutan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [return 0 -> Kirim status sukses ke Sistem Operasi]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Pustaka `#include <iostream>` (Input/Output Stream):
      Di C++, operasi cetak layar bukan berupa fungsi tunggal seperti `printf()`
      di bahasa C atau `print()` di Python, melainkan sistem aliran data (stream).
      Objek `cout` (character output) terhubung ke layar standar (stdout).
      Operator `<<` berfungsi seperti "corong" yang mengalirkan data ke `cout`.
      Manipulator `endl` menambahkan baris baru sekaligus memanggil `flush()`
      untuk mengosongkan penyangga (buffer) memori ke layar seketika, sedangkan
      `"\n"` hanya memindahkan kursor ke baris baru sehingga lebih hemat I/O.
    - Pustaka `#include <string>` (Standard Template Library String):
      Bahasa C klasik memakai array karakter `char[]` yang ukurannya kaku dan
      rawan buffer overflow. Dengan `#include <string>`, kita mendapatkan tipe
      `std::string` yang mengelola memori heap secara otomatis jika teks panjang.
      Sebagai pembanding: di Java bernama `String` (huruf S kapital, immutable),
      sedangkan di Python bernama `str` tanpa perlu deklarasi tipe eksplisit.
    - `using namespace std;`:
      Seluruh simbol pustaka standar C++ berada di ruang lingkup `std`. Menulis
      `using namespace std;` membuat kode pemula lebih bersih karena cukup
      menulis `string` dan `cout` (bukan `std::string` dan `std::cout`). Di
      proyek industri skala besar, pengembang sering menghindari perintah ini
      pada file header (`.h`) agar tidak memicu tabrakan nama (name collision).
    - Kompromi `const string` Template Identitas (Aturan 12 vs Aturan 4.3):
      Konstanta di C++ lazim memakai `UPPER_SNAKE_CASE` atau prefiks `kPascalCase`
      (gaya Google). Pada baseline pembelajaran ini, lima konstanta identitas
      memakai `camelCase` (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
      `kelasMahasiswa`, `versiProgram`) agar identik di 9 bahasa proyek PBO 2026.
    - Kenapa `harga` memakai `int` bukan `double`?:
      Pada tahap awal (Versi 1a), harga rupiah warung bernilai bulat tanpa sen,
      sehingga `int` (integer 32-bit, kapasitas hingga ~2,14 miliar) sudah sangat
      presisi dan hemat memori. Nanti pada Versi 1c saat menghitung persentase
      diskon dan pajak desimal, kita akan mengevaluasi transisi ke `double`.
    - Baseline Prosedural C++ vs Bahasa Lain (Aturan 13):
      C++ dan Python memungkinkan kode prosedural berjalan langsung di luar class,
      sedangkan Java dan C# mewajibkan struktur pembungkus class sejak awal
      meski logikanya masih prosedural murni. Dalam industri, kode C++ kasir
      seperti ini dapat dikembangkan dengan Qt Framework untuk aplikasi desktop
      atau terminal POS berkecepatan tinggi.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa titik koma (`;`) di akhir setiap pernyataan deklarasi atau `cout`.
    - Terbalik menulis tanda kutip: teks `string` di C++ WAJIB memakai kutip
      ganda (`"Beras Ramos"`), sedangkan kutip tunggal (`'A'`) hanya untuk 1 `char`.
    - Salah arah operator stream: memakai `>>` (milik `cin`) pada `cout` yang
      seharusnya selalu memakai `<<`.
    - Salah kapitalisasi (case-sensitive): menulis `String` atau `Cout` dengan
      huruf kapital akan memicu error kompilasi karena C++ membedakan huruf
      besar dan kecil.
    - Mengubah variabel `const`: mencoba menimpa `namaPengembang = "Lain";`
      setelah deklarasi akan ditolak oleh compiler.
 ============================================================================
*/
