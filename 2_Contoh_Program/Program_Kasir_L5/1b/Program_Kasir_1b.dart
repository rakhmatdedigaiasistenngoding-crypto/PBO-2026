/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array / List 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : Dart (Dart SDK 3.13)
 * Target UI    : Flutter (Aplikasi Cross-Platform Mobile, Web & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1B:
 * Pada Versi 1a sebelumnya, kita menyimpan data setiap produk ke dalam variabel
 * tunggal terpisah (nama1, nama2, nama3, dst.). Cara itu bikin kode cepat
 * berantakan kalau jumlah barang bertambah jadi puluhan atau ratusan!
 * Di Versi 1b ini, kita naik level menggunakan struktur data List 1-Dimensi
 * Paralel (padanan Array di C++) agar data sejenis terkumpul rapi di satu wadah:
 * - Memakai List 1D paralel: kode, nama, merk, kategori, harga.
 * - Pengisian dan pencetakan data masih dilakukan manual per indeks [0], [1],
 *   [2] (BELUM memakai perulangan / looping) agar konsep indeks nol benar-benar
 *   terasa sebelum masuk ke materi loop.
 * - Belum ada Percabangan (if / switch), Input User, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS DART):
 * Mengacu pada panduan resmi Google "Effective Dart: Style":
 * 1. lowerCamelCase  : Standar wajib Dart untuk variabel lokal, konstanta
 *                      (`const`/`final`), parameter, dan nama fungsi
 *                      (contoh: kode, nama, harga, jumlahBarang, main()).
 * 2. UpperCamelCase  : (`PascalCase`) dipakai untuk nama Class, Enum, dan
 *                      Typedef saat masuk materi PBO nanti (contoh: String, List).
 * 3. snake_case      : (`lowercase_with_underscores`) dipakai untuk nama file,
 *                      direktori, dan pustaka/package (contoh: dart:io).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Berbeda dengan C++ yang memakai UPPER_SNAKE_CASE untuk konstanta kapasitas
 * (`JUMLAH_BARANG`), Effective Dart secara resmi memang merekomendasikan
 * lowerCamelCase untuk `const` dan `final` (sehingga di Dart ditulis
 * `jumlahBarang`). Lima konstanta identitas template Aturan 12
 * (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`,
 * `versiProgram`) juga memakai `lowerCamelCase`, sehingga sudah 100% selaras
 * dengan standar Effective Dart sekaligus seragam lintas 9 bahasa PBO 2026.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Dart bersifat statically-typed dan null-safe secara bawaan (`String`,
 *   `int`, `List<String>`). Mirip dengan C++ yang memakai `int main()`, Dart
 *   mengizinkan fungsi top-level `void main()` berdiri langsung secara prosedural
 *   tanpa perlu dibungkus `class` (berbeda dengan Java atau C#).
 * - Di C++, array statis ditulis `string kode[3];`. Di Dart, istilah resminya
 *   adalah `List`, ditulis `List<String>.filled(jumlahBarang, '')` untuk
 *   membentuk List berukuran tetap yang tidak bisa ditambah/dikurangi panjangnya.
 * - Output `print(...)` di Dart adalah padanan langsung dari `cout << ...`
 *   di C++, bedanya `print()` otomatis menambahkan baris baru (`\n`).
 * - Variabel List vs Atribut: List paralel `kode`, `nama`, `harga` di sini
 *   masih berstatus "Variabel" lokal prosedural di dalam `main()`. Nanti di
 *   Versi 3a (PBO), sifat tiap barang disatukan menjadi "Atribut"
 *   (Field/Property) di dalam sebuah Class.
 * - Fungsi vs Method: `main()` di sini masih fungsi prosedural bebas, belum
 *   menjadi "Method" milik sebuah objek.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 List inti (`kode`, `nama`, `merk`,
 * `kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * List pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

import 'dart:io'; // Pustaka I/O bawaan Dart (menyediakan `stderr` dan `exit(1)` untuk menangani kegagalan fatal ke OS)

void main() { // Titik masuk utama (entry point) program Dart; padanan prosedural dari `int main()` di C++
  try { // Pelindung eksekusi tingkat atas agar galat runtime tak terduga mengirim exit code 1 secara bersih
    // ========================================================================
    // 1. KONSTANTA KAPASITAS & TEMPLATE IDENTITAS (ATURAN 12)
    // ========================================================================
    // Mengacu pada Effective Dart, konstanta `const` di Dart memakai lowerCamelCase.
    const int jumlahBarang = 3; // Kapasitas tetap List (3 petak memori: indeks 0, 1, dan 2)

    const String namaPengembang = 'Rakhmat Dedi G'; // Nama pengembang baseline contoh dosen
    const String namaMahasiswa  = 'Budi Santoso';   // Template nama mahasiswa (wajib diganti saat tugas)
    const String npmMahasiswa   = '22081010099';    // Template NPM mahasiswa sebagai watermark keaslian
    const String kelasMahasiswa = 'IF-26-PBO';      // Template kelas praktikum mahasiswa
    const String versiProgram   = 'Versi 1b';       // Label versi program yang sedang berjalan

    // ========================================================================
    // 2. DEKLARASI LIST 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
    // ========================================================================
    // Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
    // Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
    // `List<T>.filled(jumlahBarang, nilaiAwal)` membuat List berukuran tetap
    // (fixed-length) yang mirip array statis `T nama[3]` di C++ dan aman dari null.
    // Kata kunci `final` mengunci variabel agar menunjuk ke wadah List yang sama,
    // tetapi isi tiap laci (`[0]`, `[1]`, `[2]`) tetap bisa diisi/diubah.
    final List<String> kode     = List<String>.filled(jumlahBarang, ''); // List 1D bertipe String untuk Kode SKU tiap barang
    final List<String> nama     = List<String>.filled(jumlahBarang, ''); // List 1D bertipe String untuk Nama produk
    final List<String> merk     = List<String>.filled(jumlahBarang, ''); // List 1D bertipe String untuk Merk dagang
    final List<String> kategori = List<String>.filled(jumlahBarang, ''); // List 1D bertipe String untuk Kategori produk
    final List<int>    harga    = List<int>.filled(jumlahBarang, 0);     // List 1D bertipe int (bilangan bulat) untuk Harga satuan rupiah

    // ========================================================================
    // 3. INISIALISASI ELEMEN LIST MANUAL PER INDEKS (ZERO-BASED INDEXING)
    // ========================================================================
    // Di Dart (sama seperti C++), nomor indeks List SELALU dimulai dari 0, bukan 1.
    // Jadi kapasitas 3 berarti indeks yang sah hanyalah [0], [1], dan [2].

    // --- Elemen Indeks [0]: Produk ke-1 (Beras Ramos) ---
    kode[0]     = 'BRG01';       // Mengisi laci ke-0 pada List `kode`
    nama[0]     = 'Beras Ramos'; // Mengisi laci ke-0 pada List `nama`
    merk[0]     = 'Maknyuss';    // Mengisi laci ke-0 pada List `merk`
    kategori[0] = 'Sembako';     // Mengisi laci ke-0 pada List `kategori`
    harga[0]    = 75000;         // Mengisi laci ke-0 pada List `harga` (Rp 75.000)

    // --- Elemen Indeks [1]: Produk ke-2 (Gula Pasir Putih) ---
    kode[1]     = 'BRG02';            // Mengisi laci ke-1 pada List `kode`
    nama[1]     = 'Gula Pasir Putih'; // Mengisi laci ke-1 pada List `nama`
    merk[1]     = 'Gulaku';           // Mengisi laci ke-1 pada List `merk`
    kategori[1] = 'Sembako';          // Mengisi laci ke-1 pada List `kategori`
    harga[1]    = 18000;              // Mengisi laci ke-1 pada List `harga` (Rp 18.000)

    // --- Elemen Indeks [2]: Produk ke-3 (Mie Instan) ---
    kode[2]     = 'BRG06';      // Mengisi laci ke-2 pada List `kode`
    nama[2]     = 'Mie Instan'; // Mengisi laci ke-2 pada List `nama`
    merk[2]     = 'Indomie';    // Mengisi laci ke-2 pada List `merk`
    kategori[2] = 'Makanan';    // Mengisi laci ke-2 pada List `kategori`
    harga[2]    = 3000;         // Mengisi laci ke-2 pada List `harga` (Rp 3.000)

    // [Catatan Missing Code]: List pelengkap (seperti satuan, stok, dan
    // ukuran) sengaja belum dibuat agar menjadi latihan analisis mahasiswa.

    // ========================================================================
    // 4. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    // ========================================================================
    // `print()` adalah padanan `cout << ... << "\n"` di C++.
    // Perhatikan `${kode[0]}` memakai kurung kurawal karena menyisipkan ekspresi indeks List.
    print('======================================================================');
    print('WARUNG MAKMUR JAYA - SISTEM KASIR ($versiProgram)');
    print('Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [Dart]');
    print('Pengembang      : $namaPengembang');
    print('----------------------------------------------------------------------');
    print('[IDENTITAS MAHASISWA]');
    print('Nama  : $namaMahasiswa');
    print('NPM   : $npmMahasiswa');
    print('Kelas : $kelasMahasiswa');
    print('======================================================================\n');

    // ========================================================================
    // 5. CETAK DATA BARANG DARI LIST PARALEL (MANUAL TANPA LOOPING)
    // ========================================================================
    // Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
    // per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
    print('=== [Dart] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===\n');

    // Cetak Barang pada Indeks [0]
    print('1. [${kode[0]}] ${nama[0]} (${merk[0]})');
    print('   Kategori : ${kategori[0]}');
    print('   Harga    : Rp ${harga[0]}\n');

    // Cetak Barang pada Indeks [1]
    print('2. [${kode[1]}] ${nama[1]} (${merk[1]})');
    print('   Kategori : ${kategori[1]}');
    print('   Harga    : Rp ${harga[1]}\n');

    // Cetak Barang pada Indeks [2]
    print('3. [${kode[2]}] ${nama[2]} (${merk[2]})');
    print('   Kategori : ${kategori[2]}');
    print('   Harga    : Rp ${harga[2]}\n');

    // ========================================================================
    // 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
    // ========================================================================
    print('======================================================================');
    print('[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]');
    print('Versi Program             : $versiProgram');
    print('Pengembang Template       : $namaPengembang');
    print('Diselesaikan oleh (Mhs)   : $namaMahasiswa');
    print('NPM                       : $npmMahasiswa');
    print('Kelas                     : $kelasMahasiswa');
    print('======================================================================');
  } catch (error) {
    stderr.writeln('Terjadi kesalahan fatal saat menjalankan program: $error'); // Menulis pesan galat ke stderr (padanan `std::cerr` di C++)
    exit(1); // Menghentikan proses dan mengirim exit code 1 ke Sistem Operasi sebagai tanda gagal fatal
  }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [Masuk ke fungsi void main() & blok pelindung try]
       |
       v
    {{Siapkan konstanta jumlahBarang = 3 serta 5 konstanta identitas:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Deklarasi 5 List 1D paralel berukuran tetap (3 elemen via List.filled):
      kode, nama, merk, kategori (List<String>), dan harga (List<int>)}}
       |
       v
    [Isi elemen List secara sekuensial untuk indeks [0], [1], dan [2]]
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via print()/]
       |
       v
    [/Cetak manual data Barang indeks [0], [1], dan [2] tanpa perulangan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [Selesai normal (exit code 0), atau tangkap galat fatal -> stderr + exit(1)]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Konsep Baru Perdana: `List<T>.filled(panjang, nilaiAwal)`:
      Di C++, `string nama[3];` memesan 3 slot memori bertipe `string` tanpa
      harus mengisi nilai awal secara eksplisit. Di Dart yang menerapkan *Sound
      Null Safety*, variabel bertipe `List<String>` tidak boleh berisi `null`.
      Oleh karena itu, kita memakai konstruktor `List<String>.filled(3, '')`
      (dan `List<int>.filled(3, 0)`) untuk langsung mengisi nilai awal aman di
      ketiga slot sekaligus mengunci panjang List tetap 3 (`growable: false`
      secara bawaan).
    - Mengapa Memakai `final` pada List, Bukan `const`?:
      Jika menulis `const List<String> kode = [...]`, seluruh isi elemennya
      membeku permanen dan tidak bisa diubah via `kode[0] = 'BRG01'`. Dengan
      `final`, referensi variabel `kode` tetap terkunci ke satu objek List,
      sementara isi laci `[0]`, `[1]`, `[2]` tetap boleh diisi secara manual.
    - Interpolasi Ekspresi `${ekspresi}` pada String Dart:
      Untuk variabel tunggal, `$versiProgram` sudah cukup. Namun untuk elemen
      List seperti `kode[0]`, tanda kurung kurawal `${kode[0]}` WAJIB dipakai
      agar Dart mengevaluasi indeksnya terlebih dahulu sebelum mengubahnya ke
      teks.
    - Komparasi Deklarasi Array/List Lintas Bahasa (Aturan 13):
      * C++        : `string nama[3];` -> Array statis stack, akses `cout <<`.
      * Dart       : `final List<String> nama = List<String>.filled(3, '');`
      * TypeScript : `const nama: string[] = new Array<string>(3).fill("");`
      * JavaScript : `const nama = new Array(3).fill("");`
    - Peta Ekosistem UI Dart (Aturan 14):
      Struktur `List<T>` inilah yang kelak menjadi bahan baku utama komponen
      `ListView` pada framework **Flutter** untuk menampilkan daftar barang
      di layar HP maupun desktop kasir.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa Kurung Kurawal pada Interpolasi Indeks List:
      Menulis `'$kode[0]'` (tanpa `{}`) tidak menghasilkan `'BRG01'`, melainkan
      mencetak seluruh isi list lalu diikuti teks `'[0]'` (contoh:
      `[BRG01, BRG02, BRG06][0]`)! Selalu gunakan `'${kode[0]}'`.
    - Index Out of Range (`RangeError`):
      Mengakses `harga[3]` pada List berkapasitas 3 langsung melempar
      `RangeError (index): Invalid value: Not in inclusive range 0..2: 3`
      yang akan tertangkap blok `catch` dan menghentikan program dengan
      `exit(1)`. Berbeda dengan C++ yang kadang diam-diam memicu Undefined
      Behavior, Dart melindungi memori secara ketat.
    - Mencoba Memanggil `.add()` pada List `filled`:
      List hasil `List.filled(3, '')` bersifat fixed-length. Memanggil
      `kode.add('BRG04')` akan memicu `UnsupportedError: Cannot add to a
      fixed-length list`.
    - Ketidaksinkronan Indeks pada Parallel Lists:
      Mengisi `nama[1]` untuk "Gula Pasir Putih" namun salah menaruh harganya
      di `harga[2] = 18000` membuat data barang tertukar. Masalah inilah yang
      kelak diselesaikan oleh konsep Class/Object (PBO) pada Versi 3a.
 ============================================================================
*/
