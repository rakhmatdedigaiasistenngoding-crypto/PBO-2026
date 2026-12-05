/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : C++ (Baseline / Tolok Ukur Utama Lintas Bahasa)
 * Target UI    : Qt Framework (Aplikasi Desktop Industri & Sistem Kasir POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1B:
 * Pada Versi 1a sebelumnya, kita menyimpan data setiap produk ke dalam variabel
 * tunggal terpisah (nama1, nama2, nama3, dst.). Cara itu bikin kode cepat
 * berantakan kalau jumlah barang bertambah jadi puluhan atau ratusan!
 * Di Versi 1b ini, kita naik level menggunakan struktur data Array 1-Dimensi
 * Paralel (Parallel Arrays) agar data sejenis terkumpul rapi di satu wadah:
 * - Memakai Array 1D paralel: kode[], nama[], merk[], kategori[], harga[].
 * - Pengisian dan pencetakan data masih dilakukan manual per indeks [0], [1],
 *   [2] (BELUM memakai perulangan / looping) agar konsep indeks nol benar-benar
 *   terasa sebelum masuk ke materi loop.
 * - Belum ada Percabangan (if / switch), Input User, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS C++):
 * Mengacu pada C++ Core Guidelines & Google/LLVM Style Guide:
 * 1. camelCase        : Dipakai untuk variabel lokal & array lokal (contoh:
 *                       kode, nama, harga) agar ringkas dan konsisten.
 * 2. PascalCase       : Dipakai untuk nama tipe bentukan (Class/Struct) nanti
 *                       saat memasuki materi PBO murni (Versi 3a).
 * 3. snake_case       : Dipakai secara luas pada pustaka standar STL C++
 *                       (misal: std::string, std::size_t).
 * 4. UPPER_SNAKE_CASE : Standar umum C++ untuk konstanta kapasitas atau makro
 *                       (misal: JUMLAH_BARANG).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut Aturan 4.3, konstanta (`const`) di C++ lazim ditulis
 * memakai UPPER_SNAKE_CASE (seperti `JUMLAH_BARANG` di bawah). Namun, lima
 * konstanta identitas template (`namaPengembang`, `namaMahasiswa`,
 * `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) sengaja ditulis memakai
 * `camelCase` sebagai kompromi agar penamaan identitas Aturan 12 tetap seragam
 * di 9 bahasa proyek (C++, Java, Python, JS, TS, PHP, C#, Kotlin, dan Dart).
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - C++ mengizinkan fungsi `int main()` berdiri langsung secara prosedural
 *   tanpa harus dibungkus class, berbeda dengan Java atau C# yang mewajibkan
 *   wadah class sejak baris pertama meski logikanya masih prosedural.
 * - Variabel Array vs Atribut: Array paralel `kode[]`, `nama[]`, `harga[]` di
 *   sini masih berstatus variabel lokal prosedural di dalam `main()`. Nanti di
 *   Versi 3a (PBO), sifat tiap barang akan disatukan menjadi "Atribut"
 *   (Field/Property) di dalam sebuah Class sehingga tidak terpisah-pisah lagi.
 * - Fungsi vs Method: `main()` di sini masih fungsi prosedural bebas, belum
 *   menjadi "Method" milik sebuah objek.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 array inti (`kode`, `nama`, `merk`,
 * `kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * array pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

#include <iostream> // Pustaka standar aliran I/O C++ (menyediakan `cout` untuk mencetak output ke layar terminal)
#include <string>   // Pustaka STL untuk tipe teks `string` yang dinamis dan aman saat disimpan di dalam array

using namespace std; // Membuka namespace `std` agar `cout`, `endl`, dan `string` bisa dipakai langsung tanpa awalan `std::`

int main() { // Titik masuk utama (entry point) program C++; eksekusi dimulai dari baris ini
    // ========================================================================
    // 1. KONSTANTA KAPASITAS & TEMPLATE IDENTITAS (ATURAN 12)
    // ========================================================================
    // Konstanta `JUMLAH_BARANG` memakai UPPER_SNAKE_CASE sesuai Aturan 4.3
    // karena menentukan ukuran tetap (compile-time constant) seluruh array 1D.
    const int JUMLAH_BARANG = 3; // Kapasitas tetap array (3 petak memori: indeks 0, 1, dan 2)

    // Lima konstanta identitas di bawah memakai camelCase sesuai kompromi Aturan 12.
    const string namaPengembang = "Rakhmat Dedi G"; // Nama pengembang baseline contoh dosen
    const string namaMahasiswa  = "Budi Santoso";   // Template nama mahasiswa (wajib diganti saat tugas)
    const string npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai watermark keaslian
    const string kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
    const string versiProgram   = "Versi 1b";       // Label versi program yang sedang berjalan

    // ========================================================================
    // 2. DEKLARASI ARRAY 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
    // ========================================================================
    // Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
    // Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
    string kode[JUMLAH_BARANG];     // Array 1D bertipe string untuk menampung Kode SKU tiap barang
    string nama[JUMLAH_BARANG];     // Array 1D bertipe string untuk menampung Nama produk
    string merk[JUMLAH_BARANG];     // Array 1D bertipe string untuk menampung Merk dagang
    string kategori[JUMLAH_BARANG]; // Array 1D bertipe string untuk menampung Kategori produk
    int    harga[JUMLAH_BARANG];    // Array 1D bertipe int (bilangan bulat) untuk Harga satuan rupiah

    // ========================================================================
    // 3. INISIALISASI ELEMEN ARRAY MANUAL PER INDEKS (ZERO-BASED INDEXING)
    // ========================================================================
    // Di C++, nomor indeks array SELALU dimulai dari angka 0, bukan 1.
    // Jadi kapasitas 3 berarti indeks yang sah hanyalah [0], [1], dan [2].

    // --- Elemen Indeks [0]: Produk ke-1 (Beras Ramos) ---
    kode[0]     = "BRG01";       // Mengisi laci ke-0 pada array `kode`
    nama[0]     = "Beras Ramos"; // Mengisi laci ke-0 pada array `nama`
    merk[0]     = "Maknyuss";    // Mengisi laci ke-0 pada array `merk`
    kategori[0] = "Sembako";     // Mengisi laci ke-0 pada array `kategori`
    harga[0]    = 75000;         // Mengisi laci ke-0 pada array `harga` (Rp 75.000)

    // --- Elemen Indeks [1]: Produk ke-2 (Gula Pasir Putih) ---
    kode[1]     = "BRG02";            // Mengisi laci ke-1 pada array `kode`
    nama[1]     = "Gula Pasir Putih"; // Mengisi laci ke-1 pada array `nama`
    merk[1]     = "Gulaku";           // Mengisi laci ke-1 pada array `merk`
    kategori[1] = "Sembako";          // Mengisi laci ke-1 pada array `kategori`
    harga[1]    = 18000;              // Mengisi laci ke-1 pada array `harga` (Rp 18.000)

    // --- Elemen Indeks [2]: Produk ke-3 (Mie Instan) ---
    kode[2]     = "BRG06";      // Mengisi laci ke-2 pada array `kode`
    nama[2]     = "Mie Instan"; // Mengisi laci ke-2 pada array `nama`
    merk[2]     = "Indomie";    // Mengisi laci ke-2 pada array `merk`
    kategori[2] = "Makanan";    // Mengisi laci ke-2 pada array `kategori`
    harga[2]    = 3000;         // Mengisi laci ke-2 pada array `harga` (Rp 3.000)

    // [Catatan Missing Code]: Array pelengkap (seperti satuan, stok, dan
    // ukuran) sengaja belum dibuat agar menjadi latihan analisis mahasiswa.

    // ========================================================================
    // 4. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    // ========================================================================
    cout << "======================================================================\n";
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR (" << versiProgram << ")\n";
    cout << "Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [C++]\n";
    cout << "Pengembang      : " << namaPengembang << "\n";
    cout << "----------------------------------------------------------------------\n";
    cout << "[IDENTITAS MAHASISWA]\n";
    cout << "Nama  : " << namaMahasiswa << "\n";
    cout << "NPM   : " << npmMahasiswa << "\n";
    cout << "Kelas : " << kelasMahasiswa << "\n";
    cout << "======================================================================\n\n";

    // ========================================================================
    // 5. CETAK DATA BARANG DARI ARRAY PARALEL (MANUAL TANPA LOOPING)
    // ========================================================================
    // Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
    // per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
    cout << "=== [C++] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===\n\n";

    // Cetak Barang pada Indeks [0]
    cout << "1. [" << kode[0] << "] " << nama[0] << " (" << merk[0] << ")\n";
    cout << "   Kategori : " << kategori[0] << "\n";
    cout << "   Harga    : Rp " << harga[0] << "\n\n";

    // Cetak Barang pada Indeks [1]
    cout << "2. [" << kode[1] << "] " << nama[1] << " (" << merk[1] << ")\n";
    cout << "   Kategori : " << kategori[1] << "\n";
    cout << "   Harga    : Rp " << harga[1] << "\n\n";

    // Cetak Barang pada Indeks [2]
    cout << "3. [" << kode[2] << "] " << nama[2] << " (" << merk[2] << ")\n";
    cout << "   Kategori : " << kategori[2] << "\n";
    cout << "   Harga    : Rp " << harga[2] << "\n\n";

    // ========================================================================
    // 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
    // ========================================================================
    cout << "======================================================================\n";
    cout << "[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]\n";
    cout << "Versi Program             : " << versiProgram << "\n";
    cout << "Pengembang Template       : " << namaPengembang << "\n";
    cout << "Diselesaikan oleh (Mhs)   : " << namaMahasiswa << "\n";
    cout << "NPM                       : " << npmMahasiswa << "\n";
    cout << "Kelas                     : " << kelasMahasiswa << "\n";
    cout << "======================================================================" << endl; // `endl` mengakhiri baris sekaligus melakukan flush buffer output

    return 0; // Mengirim exit code 0 ke Sistem Operasi sebagai tanda eksekusi selesai normal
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
    {{Siapkan konstanta JUMLAH_BARANG = 3 serta 5 konstanta identitas:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Deklarasi 5 Array 1D paralel berkapasitas 3 elemen:
      kode[3], nama[3], merk[3], kategori[3] (string), dan harga[3] (int)}}
       |
       v
    [Isi elemen array secara sekuensial untuk indeks [0], [1], dan [2]]
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via cout/]
       |
       v
    [/Cetak manual data Barang indeks [0], [1], dan [2] tanpa perulangan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [return 0 -> Kembalikan status sukses ke Sistem Operasi]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Konsep Baru Perdana: Array 1-Dimensi Statis (`tipe nama[UKURAN]`):
      Saat menulis `int harga[JUMLAH_BARANG];`, compiler C++ memesan 3 blok
      memori RAM yang bersebelahan secara fisik (contiguous memory). Jika satu
      `int` berukuran 4 byte, maka `harga[0]`, `harga[1]`, dan `harga[2]`
      menempati 12 byte berurutan tanpa jeda. Inilah alasan akses array via
      indeks di C++ sangat cepat (kompleksitas O(1)): alamat elemen ke-i cukup
      dihitung lewat rumus `alamat_awal + (i * ukuran_tipe_data)`.
    - Kenapa Indeks Dimulai dari 0 (Zero-Based Indexing)?:
      Angka indeks di C++ sebenarnya adalah "jarak geser" (offset) dari alamat
      memori elemen pertama. Elemen pertama berada tepat di alamat awal sehingga
      offset-nya 0 (`harga[0]`). Elemen kedua bergeser 1 slot (`harga[1]`), dst.
    - Komparasi Deklarasi Array Lintas Bahasa (Aturan 13):
      * C++   : `string nama[3];` -> Ukuran tetap saat kompilasi, alokasi stack.
      * Java  : `String[] nama = new String[3];` -> Objek array di memori heap.
      * C#    : `string[] nama = new string[3];` -> Serupa dengan Java.
      * Python: `nama = ["", "", ""]` -> Dinamis (`list`), bukan array kaku.
      * JS/TS : `const nama = ["...", "..."];` -> Array dinamis di heap.
      Pada versi lanjut atau aplikasi industri C++ modern (seperti Qt), array
      statis sering diganti dengan `std::vector` jika jumlah item dinamis.
    - Pustaka `#include <iostream>` dan `#include <string>`:
      `iostream` menangani aliran data standar (`cout`), sedangkan `string`
      menyediakan tipe teks aman yang bisa disimpan di dalam array tanpa perlu
      membuat array 2D karakter `char[][]` ala bahasa C lama.
    - Kompromi Penamaan Konstanta (Aturan 12 vs Aturan 4.3):
      `JUMLAH_BARANG` ditulis `UPPER_SNAKE_CASE` mengikuti konvensi konstanta
      C++, sedangkan 5 variabel identitas template memakai `camelCase` agar
      seragam secara lintas bahasa sesuai kontrak Aturan 12.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Array Index Out of Bounds (Off-by-One Error):
      Untuk array berkapasitas `3`, indeks terakhir adalah `2` (`JUMLAH_BARANG - 1`).
      Mengakses `harga[3]` pada C++ TIDAK selalu langsung crash, melainkan bisa
      memicu Undefined Behavior (membaca nilai sampah di RAM atau merusak data
      variabel lain di sebelahnya!).
    - Ketidaksinkronan Indeks pada Parallel Arrays:
      Jika `nama[1]` berisi "Gula Pasir Putih" tetapi tidak sengaja mengisi
      `harga[2] = 18000` (salah indeks), maka harga barang akan tertukar!
      Masalah sinkronisasi manual inilah yang nantinya diselesaikan oleh PBO
      (Class/Object) di Versi 3a.
    - Ukuran Array Memakai Variabel Non-Const:
      Pada standar ISO C++ (seperti C++17), ukuran array statis harus berupa
      konstanta kompilasi (`const int` atau `constexpr`). Memakai variabel `int`
      biasa sebagai ukuran array bukan bagian dari standar C++ resmi (VLA).
    - Lupa Kutip Ganda atau Titik Koma:
      Elemen `string` wajib memakai kutip ganda (`"BRG01"`), sedangkan setiap
      pernyataan wajib diakhiri titik koma (`;`).
 ============================================================================
*/
