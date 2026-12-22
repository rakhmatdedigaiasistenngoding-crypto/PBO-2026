<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1a (Prototype Variabel Tunggal Sekuensial)
 * Bahasa       : PHP 8.4 CLI
 * Target UI    : Laravel / MVC Native (Sistem Kasir Berbasis Web & Backend)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1A:
 * Ini adalah titik start paling dasar (level 0 menuju PBO) untuk belajar
 * bagaimana komputer menyimpan dan menampilkan data menggunakan variabel
 * tunggal secara sekuensial (berurutan dari atas ke bawah).
 * - Belum ada Array / Associative Array.
 * - Belum ada Percabangan (if / switch / match).
 * - Belum ada Perulangan (for / while / do-while / foreach).
 * - Belum ada fungsi tambahan, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS PHP):
 * Mengacu pada standar resmi PHP-FIG (PSR-1 & PSR-12):
 * 1. camelCase        : Standar utama PHP untuk nama fungsi/method dan
 *                       umumnya dipakai untuk variabel lokal ($namaBarang).
 * 2. PascalCase       : Standar wajib PSR-1 untuk nama tipe bentukan (Class)
 *                       nanti saat kita masuk ke materi PBO (Versi 3a).
 * 3. snake_case       : Juga populer di ekosistem PHP untuk variabel lokal
 *                       atau fungsi prosedural asalkan konsisten dalam satu file.
 * 4. UPPER_SNAKE_CASE : Standar wajib PSR-1 untuk konstanta global (`const`
 *                       atau `define`, misal: MAX_ITEM, PAJAK_PPN).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut PSR-1, konstanta di PHP lazim ditulis memakai
 * UPPER_SNAKE_CASE (misal: define('NAMA_PENGEMBANG', ...)). Namun, pada
 * program ini variabel identitas template (`$namaPengembang`, `$namaMahasiswa`,
 * `$npmMahasiswa`, `$kelasMahasiswa`, `$versiProgram`) sengaja ditulis memakai
 * camelCase sebagai kompromi agar selaras dengan Aturan 12 lintas 9 bahasa
 * pemrograman di proyek PBO 2026 (C++, Java, Python, JS, TS, PHP, C#,
 * Kotlin, dan Dart).
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Simbol Dollar `$`: Di C++, variabel ditulis langsung (`int harga1 = 75000;`).
 *   Di PHP, SEMUA nama variabel wajib diawali tanda `$` (`$harga1 = 75000;`).
 * - Dynamic Typing vs Static Typing: Di C++, tipe data (`string`, `int`)
 *   wajib ditulis di depan variabel. Di PHP, tipe data ditentukan otomatis
 *   oleh engine Zend saat nilai dimasukkan.
 * - Perintah Output: Perintah `echo` di PHP adalah padanan dari `cout <<`
 *   di C++. PHP juga mewajibkan titik koma `;` di akhir baris, mirip C++.
 * - Tanpa Pembungkus Class: Seperti C++ dan Python, PHP mengizinkan kode
 *   prosedural `function main()` berjalan langsung tanpa pembungkus class
 *   (berbeda dengan Java/C# yang memaksa class sejak awal).
 * - Variabel vs Atribut: `$nama1`, `$harga1`, dsb di sini masih berstatus
 *   "Variabel" lokal biasa di dalam `main()`. Nanti di Versi 3a (PBO),
 *   variabel tersebut masuk ke dalam Class dan berubah istilah menjadi "Property/Atribut".
 * - Fungsi vs Method: `main()` di sini adalah fungsi prosedural bebas, bukan
 *   "Method" yang menempel pada sebuah objek atau class.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Program contoh dosen ini sengaja dibatasi hanya memuat 3 barang contoh
 * (Beras Ramos, Minyak Goreng, Mie Instan) dengan 4 atribut inti per barang
 * (`nama`, `merk`, `kategori`, `harga`). Atribut pelengkap seperti satuan,
 * stok, dan ukuran sengaja DIHILANGKAN agar mahasiswa berlatih menganalisis
 * kebutuhan data, memilih tipe data yang tepat, serta melengkapinya dengan
 * penamaan variabel unik berakhiran NPM pada tugas mandiri.
 */

// First-Introduction: `<?php` di baris 1 memberi tahu mesin PHP bahwa baris berikutnya adalah kode PHP.
// First-Introduction: `function main()` mendeklarasikan subprogram utama prosedural (mirip `int main()` di C++).
function main()
{
    // ========================================================================
    // 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
    // ========================================================================
    // Di PHP, tanda `$` menandai variabel lokal; isi template di bawah dikunci sebagai identitas resmi.
    $namaPengembang = "Rakhmat Dedi G"; // Identitas pengembang template/baseline dosen
    $namaMahasiswa  = "Budi Santoso";   // Template nama lengkap mahasiswa (wajib diganti saat tugas)
    $npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai penanda keaslian karya
    $kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
    $versiProgram   = "Versi 1a";       // Label versi program yang sedang dieksekusi

    // ========================================================================
    // 2. DEKLARASI & INISIALISASI DATA BARANG (VARIABEL TUNGGAL SEKUENSIAL)
    // ========================================================================
    // Karena belum memakai Array maupun Class, tiap barang disimpan di variabel terpisah di memori.

    // --- Barang 1: Beras Ramos ---
    $nama1     = "Beras Ramos"; // Teks dalam tanda kutip otomatis dikenali PHP sebagai tipe `string`
    $merk1     = "Maknyuss";    // Merk dagang produk ke-1
    $kategori1 = "Sembako";     // Kategori produk ke-1
    $harga1    = 75000;         // Angka bulat tanpa kutip otomatis bertipe `int` (pas untuk rupiah tanpa sen)

    // --- Barang 2: Minyak Goreng ---
    $nama2     = "Minyak Goreng"; // Variabel mandiri terpisah untuk nama produk ke-2
    $merk2     = "Bimoli";        // Merk dagang produk ke-2
    $kategori2 = "Sembako";       // Kategori produk ke-2
    $harga2    = 18000;           // Harga produk ke-2 dalam satuan rupiah (Rp 18.000)

    // --- Barang 3: Mie Instan ---
    $nama3     = "Mie Instan"; // Variabel mandiri terpisah untuk nama produk ke-3
    $merk3     = "Indomie";    // Merk dagang produk ke-3
    $kategori3 = "Makanan";    // Kategori produk ke-3
    $harga3    = 3000;         // Harga produk ke-3 dalam satuan rupiah (Rp 3.000)

    // [Catatan Missing Code]: Variabel satuan, stok, dan ukuran sengaja belum
    // dibuat di contoh dosen agar menjadi tantangan analisis bagi mahasiswa.

    // ========================================================================
    // 3. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    // ========================================================================
    // First-Introduction: `echo` mengirim teks ke layar terminal (padanan `cout <<` di C++).
    // First-Introduction: sintaks `{$var}` di dalam kutip ganda menyisipkan isi variabel dengan aman.
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR ({$versiProgram})\n";
    echo "Modul Praktikum : Variabel Tunggal Sekuensial Primitif [PHP]\n";
    echo "Pengembang      : {$namaPengembang}\n";
    echo "----------------------------------------------------------------------\n";
    echo "[IDENTITAS MAHASISWA]\n";
    echo "Nama  : {$namaMahasiswa}\n";
    echo "NPM   : {$npmMahasiswa}\n";
    echo "Kelas : {$kelasMahasiswa}\n";
    echo "======================================================================\n\n";

    // ========================================================================
    // 4. CETAK DAFTAR DATA BARANG SECARA SEKUENSIAL (TANPA LOOP)
    // ========================================================================
    // Karena belum belajar perulangan (for/while), tiap barang dicetak manual satu per satu.
    echo "=== [PHP] DATA BARANG WARUNG MAKMUR JAYA ===\n\n";

    // Cetak Barang 1
    echo "1. {$nama1} ({$merk1})\n";
    echo "   Kategori : {$kategori1}\n";
    echo "   Harga    : Rp {$harga1}\n\n";

    // Cetak Barang 2
    echo "2. {$nama2} ({$merk2})\n";
    echo "   Kategori : {$kategori2}\n";
    echo "   Harga    : Rp {$harga2}\n\n";

    // Cetak Barang 3
    echo "3. {$nama3} ({$merk3})\n";
    echo "   Kategori : {$kategori3}\n";
    echo "   Harga    : Rp {$harga3}\n\n";

    // ========================================================================
    // 5. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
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

// First-Introduction: PHP tidak otomatis menjalankan `main()` seperti C++; fungsi harus dipanggil eksplisit.
main();

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [Interpreter PHP membaca tag pembuka <?php & mendaftarkan function main()]
       |
       v
    [Pemanggilan eksplisit main(); di bagian bawah skrip]
       |
       v
    {{Siapkan variabel identitas Aturan 12:
      $namaPengembang, $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram}}
       |
       v
    {{Alokasi zval di Zend Engine untuk 3 set variabel tunggal sekuensial:
      Barang 1 ($nama1..$harga1), Barang 2 ($nama2..$harga2), Barang 3 ($nama3..$harga3)}}
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via echo/]
       |
       v
    [/Cetak rincian Barang 1, Barang 2, dan Barang 3 secara berurutan/]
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
    - Tag Pembuka `<?php` & Tanpa Tag Penutup `?>` (PSR-12):
      Setiap berkas PHP wajib diawali `<?php` agar parser Zend Engine mengenali
      instruksi kode. Pada file murni PHP (tanpa campuran HTML), PSR-12
      melarang penulisan tag penutup `?>` di akhir file guna mencegah spasi
      atau baris kosong tak sengaja tercetak ke output stdout/HTTP header.
    - Konstruksi `echo` vs `std::cout` di C++:
      Secara teknis, `echo` di PHP bukan fungsi biasa melainkan language
      construct yang sangat cepat untuk menulis byte langsung ke output stream
      (`php://output` / stdout pada PHP CLI). Berbeda dengan `print()` di Python,
      `echo` tidak otomatis menambah baris baru sehingga `\n` wajib ditulis manual
      persis seperti `\n` pada `cout <<` di C++.
    - Interpolasi Kutip Ganda `"{$var}"` vs Kutip Tunggal `'...'`:
      Di PHP, kutip ganda `"..."` mem-parsing escape sequence seperti `\n` dan
      menyisipkan nilai variabel `{$nama1}`. Sebaliknya, kutip tunggal `'...'`
      memperlakukan semua karakter secara harfiah (teks `{$nama1}` dan `\n`
      akan tercetak mentah). Penggunaan kurung kurawal `{$nama1}` adalah praktik
      terbaik agar batas nama variabel jelas dan tidak memicu parse ambiguity.
    - Arsitektur Memori `zval` (Zend Value) & Dynamic Typing:
      Di C++, tipe `int` dan `string` dikunci sejak kompilasi. Di PHP, setiap
      variabel `$` disimpan dalam struktur internal `zval` di Zend Engine yang
      mencatat nilai sekaligus tag tipe datanya secara dinamis saat runtime.
    - Pemanggilan `main();`:
      Berbeda dengan C++ di mana OS/runtime C++ otomatis memanggil `int main()`,
      PHP hanya mengeksekusi isi `function main()` jika kita memanggilnya
      secara eksplisit lewat `main();`.
    - Ekosistem Industri PHP (Aturan 14):
      PHP CLI ini memakai logika bisnis yang sama dengan aplikasi kasir web
      modern berbasis Laravel atau pola MVC Native di server produksi.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa tanda dollar `$`: Menulis `nama1 = "Beras Ramos";` tanpa `$` akan
      langsung memicu `Parse error: syntax error` karena dianggap konstanta.
    - Memakai kutip tunggal `'...'` saat butuh `\n` atau variabel: Menulis
      `echo 'Rp {$harga1}\n';` akan mencetak tulisan literal `Rp {$harga1}\n`
      tanpa mengganti variabel maupun membuat baris baru.
    - Lupa titik koma (`;`) di akhir baris perintah `echo` atau assignment.
    - Lupa memanggil `main();` di bagian bawah: skrip akan berjalan tanpa
      error tetapi tidak mencetak apa pun ke layar!
    - Salah ketik kapitalisasi nama variabel (`$Nama1` vs `$nama1`): di PHP,
      nama variabel bersifat case-sensitive (sedangkan nama fungsi tidak, namun
      tetap wajib konsisten sesuai PSR-12).
 ============================================================================
*/
