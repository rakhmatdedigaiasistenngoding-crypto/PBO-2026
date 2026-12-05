<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : PHP 8.4 CLI
 * Target UI    : Laravel / MVC Native (Sistem Kasir Berbasis Web & Backend)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1B:
 * Pada Versi 1a sebelumnya, kita menyimpan data setiap produk ke dalam variabel
 * tunggal terpisah ($nama1, $nama2, $nama3, dst.). Cara itu bikin kode cepat
 * berantakan kalau jumlah barang bertambah jadi puluhan atau ratusan!
 * Di Versi 1b ini, kita naik level menggunakan struktur data Array 1-Dimensi
 * Paralel (Parallel Arrays) agar data sejenis terkumpul rapi di satu wadah:
 * - Memakai Array 1D paralel: $kode[], $nama[], $merk[], $kategori[], $harga[].
 * - Pengisian dan pencetakan data masih dilakukan manual per indeks [0], [1],
 *   [2] (BELUM memakai perulangan / looping) agar konsep indeks nol benar-benar
 *   terasa sebelum masuk ke materi loop.
 * - Belum ada Percabangan (if / switch / match), Input User, File I/O,
 *   maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS PHP):
 * Mengacu pada standar resmi PHP-FIG (PSR-1 & PSR-12):
 * 1. camelCase        : Standar utama PHP untuk nama fungsi/method dan
 *                       umumnya dipakai untuk variabel lokal ($kode, $harga).
 * 2. PascalCase       : Standar wajib PSR-1 untuk nama tipe bentukan (Class)
 *                       nanti saat kita masuk ke materi PBO (Versi 3a).
 * 3. snake_case       : Juga populer di ekosistem PHP untuk variabel lokal
 *                       atau fungsi prosedural asalkan konsisten dalam satu file.
 * 4. UPPER_SNAKE_CASE : Standar wajib PSR-1 untuk konstanta (`const` atau
 *                       `define`, misal: JUMLAH_BARANG, PAJAK_PPN).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut PSR-1, konstanta di PHP lazim ditulis memakai
 * UPPER_SNAKE_CASE (seperti `JUMLAH_BARANG` di bawah). Namun, lima variabel
 * identitas template (`$namaPengembang`, `$namaMahasiswa`, `$npmMahasiswa`,
 * `$kelasMahasiswa`, `$versiProgram`) sengaja ditulis memakai `camelCase`
 * sebagai kompromi agar penamaan identitas Aturan 12 tetap seragam di
 * 9 bahasa proyek (C++, Java, Python, JS, TS, PHP, C#, Kotlin, dan Dart).
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Array PHP vs Array Statis C++: Di C++, array (`string kode[3];`) punya
 *   ukuran dan tipe data yang dikunci sejak kompilasi. Di PHP, `array`
 *   sebenarnya adalah ordered map dinamis, namun di sini kita menginisialisasi
 *   3 slot berindeks `[0]`, `[1]`, `[2]` menggunakan `array_fill()` agar
 *   perilakunya sejajar dengan array 1D statis di C++.
 * - Simbol Dollar `$`: Di C++, elemen diakses lewat `kode[0]`. Di PHP, nama
 *   variabel array tetap wajib diawali `$` saat diakses (`$kode[0]`).
 * - Perintah Output: Perintah `echo` di PHP adalah padanan langsung dari
 *   `cout <<` di C++, dan sama-sama membutuhkan `\n` eksplisit untuk baris baru.
 * - Tanpa Pembungkus Class: Seperti C++ dan Python, PHP mengizinkan fungsi
 *   prosedural `function main()` berjalan langsung tanpa pembungkus class
 *   (berbeda dengan Java/C# yang memaksa class sejak awal).
 * - Variabel Array vs Atribut: Array paralel `$kode`, `$nama`, `$harga` di sini
 *   masih berstatus variabel lokal prosedural di dalam `main()`. Nanti di
 *   Versi 3a (PBO), sifat tiap barang disatukan menjadi "Property/Atribut" di
 *   dalam Class.
 * - Fungsi vs Method: `main()` di sini adalah fungsi prosedural bebas, bukan
 *   "Method" yang menempel pada sebuah objek.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 array inti (`$kode`, `$nama`, `$merk`,
 * `$kategori`, `$harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * array pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

// Konstanta kapasitas tetap memakai UPPER_SNAKE_CASE sesuai PSR-1 (Aturan 4.3).
const JUMLAH_BARANG = 3; // Kapasitas slot paralel untuk indeks [0], [1], dan [2]

function main()
{
    // ========================================================================
    // 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
    // ========================================================================
    // Lima variabel identitas di bawah memakai camelCase sesuai kompromi Aturan 12.
    $namaPengembang = "Rakhmat Dedi G"; // Nama pengembang baseline contoh dosen
    $namaMahasiswa  = "Budi Santoso";   // Template nama mahasiswa (wajib diganti saat tugas)
    $npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai watermark keaslian
    $kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
    $versiProgram   = "Versi 1b";       // Label versi program yang sedang berjalan

    // ========================================================================
    // 2. DEKLARASI ARRAY 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
    // ========================================================================
    // Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
    // Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
    // First-Introduction: `array_fill(0, JUMLAH_BARANG, ...)` membuat array indeks 0..2 dengan nilai awal seragam (padanan alokasi `kode[3]` di C++).
    $kode     = array_fill(0, JUMLAH_BARANG, ""); // Array 1D teks untuk menampung Kode SKU tiap barang
    $nama     = array_fill(0, JUMLAH_BARANG, ""); // Array 1D teks untuk menampung Nama produk
    $merk     = array_fill(0, JUMLAH_BARANG, ""); // Array 1D teks untuk menampung Merk dagang
    $kategori = array_fill(0, JUMLAH_BARANG, ""); // Array 1D teks untuk menampung Kategori produk
    $harga    = array_fill(0, JUMLAH_BARANG, 0);  // Array 1D int untuk menampung Harga satuan rupiah

    // ========================================================================
    // 3. INISIALISASI ELEMEN ARRAY MANUAL PER INDEKS (ZERO-BASED INDEXING)
    // ========================================================================
    // Seperti di C++, nomor indeks array di PHP SELALU dimulai dari angka 0, bukan 1.
    // Jadi kapasitas 3 berarti indeks yang sah hanyalah [0], [1], dan [2].

    // --- Elemen Indeks [0]: Produk ke-1 (Beras Ramos) ---
    $kode[0]     = "BRG01";       // Mengisi laci ke-0 pada array `$kode`
    $nama[0]     = "Beras Ramos"; // Mengisi laci ke-0 pada array `$nama`
    $merk[0]     = "Maknyuss";    // Mengisi laci ke-0 pada array `$merk`
    $kategori[0] = "Sembako";     // Mengisi laci ke-0 pada array `$kategori`
    $harga[0]    = 75000;         // Mengisi laci ke-0 pada array `$harga` (Rp 75.000)

    // --- Elemen Indeks [1]: Produk ke-2 (Gula Pasir Putih) ---
    $kode[1]     = "BRG02";            // Mengisi laci ke-1 pada array `$kode`
    $nama[1]     = "Gula Pasir Putih"; // Mengisi laci ke-1 pada array `$nama`
    $merk[1]     = "Gulaku";           // Mengisi laci ke-1 pada array `$merk`
    $kategori[1] = "Sembako";          // Mengisi laci ke-1 pada array `$kategori`
    $harga[1]    = 18000;              // Mengisi laci ke-1 pada array `$harga` (Rp 18.000)

    // --- Elemen Indeks [2]: Produk ke-3 (Mie Instan) ---
    $kode[2]     = "BRG06";      // Mengisi laci ke-2 pada array `$kode`
    $nama[2]     = "Mie Instan"; // Mengisi laci ke-2 pada array `$nama`
    $merk[2]     = "Indomie";    // Mengisi laci ke-2 pada array `$merk`
    $kategori[2] = "Makanan";    // Mengisi laci ke-2 pada array `$kategori`
    $harga[2]    = 3000;         // Mengisi laci ke-2 pada array `$harga` (Rp 3.000)

    // [Catatan Missing Code]: Array pelengkap (seperti satuan, stok, dan
    // ukuran) sengaja belum dibuat agar menjadi latihan analisis mahasiswa.

    // ========================================================================
    // 4. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    // ========================================================================
    // `echo` di PHP adalah padanan `cout <<` di C++; sintaks `{$var}` menyisipkan nilai ke string kutip ganda.
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR ({$versiProgram})\n";
    echo "Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [PHP]\n";
    echo "Pengembang      : {$namaPengembang}\n";
    echo "----------------------------------------------------------------------\n";
    echo "[IDENTITAS MAHASISWA]\n";
    echo "Nama  : {$namaMahasiswa}\n";
    echo "NPM   : {$npmMahasiswa}\n";
    echo "Kelas : {$kelasMahasiswa}\n";
    echo "======================================================================\n\n";

    // ========================================================================
    // 5. CETAK DATA BARANG DARI ARRAY PARALEL (MANUAL TANPA LOOPING)
    // ========================================================================
    // Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
    // per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
    echo "=== [PHP] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===\n\n";

    // Cetak Barang pada Indeks [0]
    echo "1. [{$kode[0]}] {$nama[0]} ({$merk[0]})\n";
    echo "   Kategori : {$kategori[0]}\n";
    echo "   Harga    : Rp {$harga[0]}\n\n";

    // Cetak Barang pada Indeks [1]
    echo "2. [{$kode[1]}] {$nama[1]} ({$merk[1]})\n";
    echo "   Kategori : {$kategori[1]}\n";
    echo "   Harga    : Rp {$harga[1]}\n\n";

    // Cetak Barang pada Indeks [2]
    echo "3. [{$kode[2]}] {$nama[2]} ({$merk[2]})\n";
    echo "   Kategori : {$kategori[2]}\n";
    echo "   Harga    : Rp {$harga[2]}\n\n";

    // ========================================================================
    // 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
    // ========================================================================
    echo "======================================================================\n";
    echo "[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]\n";
    echo "Versi Program             : {$versiProgram}\n";
    echo "Pengembang Template       : {$namaPengembang}\n";
    echo "Diselesaikan oleh (Mhs)   : {$namaMahasiswa}\n";
    echo "NPM                       : {$npmMahasiswa}\n";
    echo "Kelas                     : {$kelasMahasiswa}\n";
    echo "======================================================================\n";
}

main();

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    {{Tetapkan konstanta global JUMLAH_BARANG = 3}}
       |
       v
    [Interpreter PHP membaca deklarasi function main() lalu memanggil main();]
       |
       v
    {{Siapkan 5 variabel identitas Aturan 12:
      $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram}}
       |
       v
    {{Alokasi 5 Array 1D paralel berkapasitas 3 elemen via array_fill():
      $kode, $nama, $merk, $kategori (string "") dan $harga (int 0)}}
       |
       v
    [Isi elemen array secara manual & sekuensial untuk indeks [0], [1], dan [2]]
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via echo/]
       |
       v
    [/Cetak manual data Barang indeks [0], [1], dan [2] tanpa perulangan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [Fungsi main() selesai -> PHP CLI mengirim exit code 0 ke Sistem Operasi]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Konsep Baru Perdana: Fungsi Bawaan `array_fill($start_index, $count, $value)`:
      Fungsi standar PHP ini membuat array berindeks terhitung mulai `$start_index`
      (`0`) sebanyak `$count` (`JUMLAH_BARANG` = `3`) dengan nilai awal `$value`.
      Cara ini menjadi padanan konseptual terdekat dari `string kode[3];` di C++
      karena mendokumentasikan kapasitas slot `[0]`, `[1]`, `[2]` secara eksplisit
      sebelum elemennya diisi satu per satu.
    - Arsitektur Memori Array PHP (`HashTable` vs Array Kontigu C++):
      Di C++, `int harga[3];` mengalokasikan 3 integer bersebelahan secara fisik
      di stack. Di PHP, tipe `array` secara internal diimplementasikan oleh Zend
      Engine sebagai *ordered HashTable* (gabungan array dinamis dan map kunci-nilai).
      Artinya array PHP bersifat dinamis dan bisa menampung tipe campuran, namun
      pada pola Parallel Arrays ini kita menjaga setiap array tetap homogen demi
      keteraturan data menuju konsep Class di Versi 3a.
    - Interpolasi Elemen Array `{$kode[0]}` dalam Kutip Ganda:
      Di dalam string kutip ganda PHP (`"..."`), menyisipkan elemen array wajib
      dibungkus kurung kurawal seperti `{$kode[0]}` agar parser Zend tidak
      bingung membedakan akhir nama variabel dengan kurung siku `[0]`.
    - `echo` vs `std::cout`:
      Sama seperti `cout <<` di C++, `echo` tidak menambah newline otomatis.
      Setiap baris yang ingin turun baris wajib menutup string dengan `\n`.
    - Kompromi Penamaan Konstanta (Aturan 12 vs Aturan 4.3):
      `JUMLAH_BARANG` ditulis `UPPER_SNAKE_CASE` sesuai PSR-1 untuk konstanta,
      sedangkan 5 variabel identitas template memakai `camelCase` agar konsisten
      lintas 9 bahasa sesuai kontrak Aturan 12.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa Kurung Kurawal saat Interpolasi Array (`"$kode[0]"` vs `"{$kode[0]}"`):
      Pada kasus sederhana `$kode[0]` kadang masih terbaca oleh parser, tetapi
      membiasakan `{$kode[0]}` mencegah bug parser pada ekspresi yang lebih
      kompleks serta membuat kode jauh lebih mudah dibaca.
    - Lupa Tanda Dollar `$` pada Array (`kode[0]`):
      Menulis `kode[0] = "BRG01";` tanpa `$` memicu `Parse error` di PHP 8.4.
    - Mengakses Indeks di Luar Batas (`$kode[3]`):
      Berbeda dengan C++ yang memicu Undefined Behavior di RAM, PHP 8.4 akan
      memunculkan peringatan `Warning: Undefined array key 3` dan menghasilkan
      nilai `null` (kosong).
    - Ketidaksinkronan Indeks pada Parallel Arrays:
      Mengisi `$nama[1] = "Gula Pasir Putih"` tetapi salah mengisi `$harga[2] = 18000`
      menyebabkan data produk tidak sinkron. Masalah inilah yang kelak diselesaikan
      oleh objek `Barang` di Versi 3a (PBO).
    - Menambahkan Tag Penutup `?>` di Akhir Berkas:
      Sesuai PSR-12, file PHP murni tidak boleh ditutup dengan `?>` agar tidak
      menyelipkan karakter kosong ekstra pada output.
 ============================================================================
*/
