<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Command Line Interface / Dynamic Typing)
 * Target UI    : Laravel / MVC Native (Aplikasi Kasir Berbasis Web & Backend)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya naik level untuk melayani
 * TRANSAKSI JAMAK (Multi-Item Shopping Cart) memakai ALOKASI SLOT STATIS
 * (Slot Belanja 1 dan Slot Belanja 2) tanpa perulangan (for/while).
 *
 * MENGAPA MENGGUNAKAN SLOT STATIS TANPA LOOP?
 * Materi Perulangan (Looping: for/while/do-while) baru akan dipelajari di
 * Seri 1d. Tanpa looping, cara menampung lebih dari 1 barang dalam satu struk
 * adalah menyiapkan beberapa wadah variabel terpisah (Slot 1 & Slot 2), lalu
 * memproses pencocokan kode dan perkalian subtotalnya secara berurutan.
 * Pendekatan ini sengaja dibuat agar kamu merasakan langsung betapa repotnya
 * menyalin logika yang sama berkali-kali—supaya nanti di Seri 1d kamu makin
 * paham mengapa looping itu penyelamat hidup programmer!
 *
 * FORMULA BISNIS VERSI 1c30:
 * 1. Subtotal Slot = Jumlah Beli (qty) * Harga Satuan (harga)
 * 2. Total Tagihan = $subtotal1 + $subtotal2
 *
 * STRUKTUR DATA, PARADIGMA, & KOMPARASI C++ (ATURAN 13):
 * - Tetap memakai matriks 2D dari Versi 1b1 memakai array terindeks bersarang:
 *   * $barangString : Array 2D teks [Kode, Nama, Merk, Kategori]
 *   * $barangInt    : Array 2D angka [Harga]
 * - Komparasi I/O & Tipe Data dengan C++:
 *   * Perintah `echo` di PHP adalah padanan langsung dari `cout <<` di C++.
 *     Bedanya, di PHP tanda sambung string memakai titik (`.`) atau interpolasi
 *     variabel langsung di dalam tanda kutip ganda `"..."`, serta baris baru
 *     ditulis eksplisit dengan `"\n"`.
 *   * PHP bersifat *dynamically typed* (tidak perlu menulis `string` atau `int`
 *     sebelum variabel seperti C++), namun setiap nama variabel wajib diawali
 *     tanda dolar (`$`).
 * - Komparasi Struktur Bahasa (Prosedural Tanpa OOP):
 *   * Sama seperti `int main()` di C++, di PHP kita bisa menulis `function main()`
 *     secara prosedural di level global tanpa membungkusnya ke dalam `class`.
 *   * Pencocokan kode barang menggunakan `if - elseif - else` agar sejajar
 *     dengan C++ (yang tidak mendukung `std::string` di pernyataan `switch`).
 * - Transisi Terminologi PBO (Aturan 13):
 *   * Variabel lokal (`$nama1`, `$harga1`) masih berdiri sendiri secara
 *     prosedural; nanti di Seri 3a variabel seperti ini akan masuk ke dalam
 *     objek sebagai *Atribut / Property*, sedangkan `main()` berubah istilah
 *     menjadi *Method* ketika berada di dalam suatu `class`.
 *
 * STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - PHP-FIG PSR-1 / PSR-12):
 * 1. Nama File      : PascalCase dengan pemisah underscore agar seragam di
 *                     proyek praktikum (Program_Kasir_1c30.php).
 * 2. Variabel Lokal : `$camelCase` (contoh: `$barangString`, `$pilihanKode1`,
 *                     `$totalTagihan`) mengikuti gaya konsisten sesuai PSR-1.
 * 3. Konstanta      : Menurut standar PHP-FIG PSR-1, konstanta global memakai
 *                     `UPPER_SNAKE_CASE` via `define()` / `const`. Namun
 *                     khusus 5 variabel identitas template Aturan 12
 *                     (`$namaPengembang`, `$namaMahasiswa`, `$npmMahasiswa`,
 *                     `$kelasMahasiswa`, `$versiProgram`), penamaan sengaja
 *                     memakai `$camelCase` agar identik di semua bahasa tugas.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 * ============================================================================
 */

function main(): void
{
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Di PHP, variabel lokal selalu diawali `$` (padanan `const string` di C++
    // untuk menyimpan identitas template tanpa mengubah nilainya).
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1c30";

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    // `echo` pada PHP menggantikan `cout <<` pada C++; `"\n"` menggantikan `endl`.
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR {$versiProgram}\n";
    echo "Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal\n";
    echo "======================================================================\n";
    echo "[IDENTITAS PENGEMBANG & MAHASISWA]\n";
    echo "Pengembang : {$namaPengembang}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Nama       : {$namaMahasiswa}\n";
    echo "======================================================================\n";

    // ========================================================================
    // 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    // Padanan array 2D C++ `string barangString[3][4]`.
    $barangString = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ];

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
    // Padanan array 2D C++ `int barangInt[3][1]`.
    $barangInt = [
        [75000],
        [18000],
        [28000],
    ];

    // ========================================================================
    // 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
    // ========================================================================
    // Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
    echo "\nDAFTAR PRODUK PILIHAN DI ETALASE:\n";
    echo "1. [" . $barangString[0][0] . "] " . $barangString[0][1]
        . " (" . $barangString[0][2] . ") - Rp " . $barangInt[0][0] . "\n";
    echo "2. [" . $barangString[1][0] . "] " . $barangString[1][1]
        . " (" . $barangString[1][2] . ") - Rp " . $barangInt[1][0] . "\n";
    echo "3. [" . $barangString[2][0] . "] " . $barangString[2][1]
        . " (" . $barangString[2][2] . ") - Rp " . $barangInt[2][0] . "\n";
    echo "======================================================================\n";

    // ========================================================================
    // 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
    // ========================================================================
    echo "\n[MEMULAI PENGISIAN KERANJANG BELANJA]\n";

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 1 ---
    // ------------------------------------------------------------------------
    $pilihanKode1 = "B001"; // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
    $qty1 = 2;              // Simulasi jumlah beli = 2

    // Variabel penampung data Slot 1 (diinisialisasi awal agar aman dari notice undefined)
    $nama1 = "Barang Tidak Ditemukan";
    $merk1 = "-";
    $harga1 = 0;
    $subtotal1 = 0;

    // Pencocokan kode barang Slot 1 memakai percabangan `if - elseif - else`
    // Memakai operator `===` agar membandingkan nilai sekaligus tipe string secara ketat.
    if ($pilihanKode1 === $barangString[0][0]) {
        $nama1 = $barangString[0][1];
        $merk1 = $barangString[0][2];
        $harga1 = $barangInt[0][0];
    } elseif ($pilihanKode1 === $barangString[1][0]) {
        $nama1 = $barangString[1][1];
        $merk1 = $barangString[1][2];
        $harga1 = $barangInt[1][0];
    } elseif ($pilihanKode1 === $barangString[2][0]) {
        $nama1 = $barangString[2][1];
        $merk1 = $barangString[2][2];
        $harga1 = $barangInt[2][0];
    } else {
        // Jalur pengaman defensif jika kode produk tidak terdaftar di katalog
        $nama1 = "Barang Tidak Ditemukan";
        $merk1 = "-";
        $harga1 = 0;
    }

    // Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
    if ($qty1 > 0) {
        $subtotal1 = $qty1 * $harga1;
    }

    echo "--- Slot Belanja 1 Ditambahkan ---\n";
    echo "Item      : [{$pilihanKode1}] {$nama1} ({$merk1})\n";
    echo "Harga     : Rp {$harga1}\n";
    echo "Kuantitas : {$qty1}\n";
    echo "Subtotal  : Rp {$subtotal1}\n";

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 2 ---
    // ------------------------------------------------------------------------
    $pilihanKode2 = "B002"; // Simulasi kasir memilih Kode B002 (Gula Pasir)
    $qty2 = 3;              // Simulasi jumlah beli = 3

    // Variabel penampung data Slot 2
    $nama2 = "Barang Tidak Ditemukan";
    $merk2 = "-";
    $harga2 = 0;
    $subtotal2 = 0;

    // Pencocokan kode barang Slot 2 (salinan logika yang sama untuk slot berbeda)
    if ($pilihanKode2 === $barangString[0][0]) {
        $nama2 = $barangString[0][1];
        $merk2 = $barangString[0][2];
        $harga2 = $barangInt[0][0];
    } elseif ($pilihanKode2 === $barangString[1][0]) {
        $nama2 = $barangString[1][1];
        $merk2 = $barangString[1][2];
        $harga2 = $barangInt[1][0];
    } elseif ($pilihanKode2 === $barangString[2][0]) {
        $nama2 = $barangString[2][1];
        $merk2 = $barangString[2][2];
        $harga2 = $barangInt[2][0];
    } else {
        $nama2 = "Barang Tidak Ditemukan";
        $merk2 = "-";
        $harga2 = 0;
    }

    // Hitung subtotal Slot 2
    if ($qty2 > 0) {
        $subtotal2 = $qty2 * $harga2;
    }

    echo "\n--- Slot Belanja 2 Ditambahkan ---\n";
    echo "Item      : [{$pilihanKode2}] {$nama2} ({$merk2})\n";
    echo "Harga     : Rp {$harga2}\n";
    echo "Kuantitas : {$qty2}\n";
    echo "Subtotal  : Rp {$subtotal2}\n";

    // ========================================================================
    // 6. AKUMULASI GRAND TOTAL BELANJA
    // ========================================================================
    $totalTagihan = $subtotal1 + $subtotal2;

    // ========================================================================
    // 7. CETAK STRUK BELANJA KASIR TERPADU
    // ========================================================================
    echo "\n======================================================================\n";
    echo "            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              \n";
    echo "======================================================================\n";
    echo "Kasir : {$namaPengembang}\n";
    echo "----------------------------------------------------------------------\n";
    echo "1. {$nama1} ({$merk1})\n";
    echo "   {$qty1} x Rp {$harga1} = Rp {$subtotal1}\n";
    echo "2. {$nama2} ({$merk2})\n";
    echo "   {$qty2} x Rp {$harga2} = Rp {$subtotal2}\n";
    echo "----------------------------------------------------------------------\n";
    echo "TOTAL TAGIHAN KESELURUHAN : Rp {$totalTagihan}\n";
    echo "======================================================================\n";
    echo "Terima kasih telah berbelanja di Warung Makmur Jaya!\n";

    // ========================================================================
    // 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    echo "======================================================================\n";
    echo "[VERIFIKASI TUGAS & IDENTITAS]\n";
    echo "Versi Program             : {$versiProgram}\n";
    echo "Pengembang Template       : {$namaPengembang}\n";
    echo "Program diselesaikan oleh : {$namaMahasiswa}\n";
    echo "NPM                       : {$npmMahasiswa}\n";
    echo "Kelas                     : {$kelasMahasiswa}\n";
    echo "======================================================================\n";
}

// Memanggil prosedur utama `main()` (padanan eksekusi otomatis `int main()` di C++).
main();

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi identitas Aturan 12 & cetak Header Terminal via echo
      ├──> Inisialisasi matriks array 2D $barangString (3x4) & $barangInt (3x1)
      ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
      ├──> [Slot 1] Cocokkan kode "B001" via if-elseif-else -> $subtotal1 = 150000
      ├──> [Slot 2] Cocokkan kode "B002" via if-elseif-else -> $subtotal2 = 54000
      ├──> [Total] Akumulasi Grand Total: $totalTagihan = 150000 + 54000 = 204000
      ├──> Cetak Struk Transaksi Belanja Warung Makmur Jaya
      ├──> Cetak Footer Verifikasi Tugas & Identitas (Aturan 12)
      └──> Selesai eksekusi script dengan exit code 0 -> [Selesai]

 2. BEDAH MENDALAM FITUR & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - Tag Pembuka `<?php` & Return Type `: void`:
      PHP awalnya dirancang tertanam di dalam HTML, sehingga skrip selalu
      dibuka dengan `<?php`. Untuk file PHP murni (CLI/Backend), tag penutup
      sengaja dihilangkan agar tidak ada spasi liar yang ikut tercetak.
      Penanda `: void` pada `function main(): void` (fitur PHP 7.1+)
      menyatakan fungsi tidak mengembalikan nilai (padanan `void` di C++).
    - Operator Perbandingan Ketat `===` vs `==`:
      Di PHP, `==` melakukan *type juggling* (konversi tipe otomatis yang bisa
      menjebak, misal `"001" == "1"` bernilai `true`). Memakai `===` memastikan
      perbandingan string di PHP seaman dan seketat `==` pada `std::string` C++.
    - Interpolasi String `"{$variabel}"` & Concatenation `.`:
      Di dalam tanda kutip ganda `"..."`, PHP otomatis menyisipkan nilai
      variabel `{$nama1}`, sedangkan untuk elemen array 2D seperti
      `$barangString[0][1]` lebih aman disambung memakai operator titik (`.`).

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Output Terminal : `echo "..." . "\n";` di PHP == `cout << "..." << endl;` di C++.
    - Deklarasi Array : `[...]` (short array syntax PHP 5.4+) == `{...}` di C++.
    - Struktur Fungsi : PHP & C++ sama-sama bisa langsung menulis `main()`
                        secara prosedural tanpa pembungkus `class` seperti Java/C#.
    - Sambung String  : PHP memakai titik (`.`), C++ memakai `<<` (stream) atau `+`.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Lupa Tanda Dolar `$` atau Titik Koma `;`**:
      Berbeda dengan C++ yang tidak memakai `$` pada variabel, di PHP lupa
      menulis `$` di depan nama variabel (misal `subtotal1 = 0;`) akan memicu
      `ParseError` / penggunaan konstanta tak terdefinisi.
    - **Memakai `+` untuk Menggabungkan String**:
      Di PHP, operator `+` khusus untuk penjumlahan angka (atau gabungan array),
      bukan penggabungan teks! Menggabung teks di PHP wajib memakai titik (`.`).
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Saat menyalin logika Slot 1 ke Slot 2 lalu lupa mengubah `$harga1` menjadi
      `$harga2`, PHP tidak akan menampilkan error, tetapi total tagihan akan salah.
 ============================================================================
*/
