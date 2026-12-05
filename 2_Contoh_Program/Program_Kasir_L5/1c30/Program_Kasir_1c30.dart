/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi Dart
 * Bahasa       : Dart (SDK 3.13 - Stastically Typed & Sound Null Safety)
 * Target UI    : Flutter (Cross-Platform Mobile, Web, & Desktop)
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
 * - Memakai List 2-dimensi bertipe eksplisit sebagai padanan matriks C++:
 *   * `List<List<String>> barangString` : 3 baris x 4 kolom [Kode, Nama, Merk, Kategori]
 *   * `List<List<int>> barangInt`       : 3 baris x 1 kolom [Harga]
 * - Pencocokan Kode Barang menggunakan `if - else if - else` agar sejajar
 *   dengan C++ yang tidak mendukung `std::string` pada pernyataan `switch`.
 * - Aturan 13 (Perbandingan Sintaks C++ & Transisi Menuju PBO):
 *   * Sama seperti `int main()` di C++, Dart membolehkan fungsi `main()` berdiri
 *     sendiri secara top-level tanpa harus dibungkus deklarasi pembungkus OOP.
 *   * Perintah `print(...)` di Dart merupakan padanan dari `cout << ... << endl` di C++.
 *   * Variabel lokal seperti `nama1` atau `harga1` di sini masih berdiri
 *     sendiri secara prosedural; nanti di Seri 3a variabel semacam ini akan
 *     dibungkus menjadi *Atribut / Field* milik sebuah objek.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - Effective Dart):
 * 1. Nama File     : Menurut Effective Dart, file umumnya memakai `lower_snake_case`,
 *                    namun proyek ini menyeragamkan nama file lintas bahasa memakai
 *                    PascalCase berpemisah underscore (`Program_Kasir_1c30.dart`).
 * 2. Variabel Lokal: `lowerCamelCase` (contoh: `barangString`, `pilihanKode1`, `totalTagihan`).
 * 3. Konstanta     : Effective Dart menganjurkan `lowerCamelCase` untuk konstanta
 *                    modern (Aturan 4.3 & Aturan 12 selaras), termasuk variabel
 *                    identitas template wajib (`namaPengembang`, `namaMahasiswa`,
 *                    `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 */

import 'dart:io'; // Pustaka I/O standar Dart untuk akses stderr dan fungsi exit() (padanan <iostream>/<cstdlib> di C++)

void main() {
  try {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Keyword `const` mengunci nilai konstan saat kompilasi (padanan `const string` di C++).
    const String namaPengembang = 'Rakhmat Dedi G';
    const String namaMahasiswa = 'Budi Santoso';
    const String npmMahasiswa = '22081010099';
    const String kelasMahasiswa = 'IF-26-PBO';
    const String versiProgram = 'Versi 1c30';

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    // `print(...)` otomatis menambah baris baru di akhir, mirip `cout << ... << endl;` di C++.
    print('======================================================================');
    print('WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram');
    print('Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal');
    print('======================================================================');
    print('[IDENTITAS PENGEMBANG & MAHASISWA]');
    print('Pengembang : $namaPengembang');
    print('Kelas      : $kelasMahasiswa');
    print('NPM        : $npmMahasiswa');
    print('Nama       : $namaMahasiswa');
    print('======================================================================');

    // ========================================================================
    // 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    final List<List<String>> barangString = [
      ['B001', 'Beras Maknyuss', 'Maknyuss', 'Sembako'],
      ['B002', 'Gula Pasir', 'Gulaku', 'Sembako'],
      ['B003', 'Telur Ayam (Kiloan)', '(Tanpa Merk)', 'Sembako'],
    ];

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
    final List<List<int>> barangInt = [
      [75000],
      [18000],
      [28000],
    ];

    // ========================================================================
    // 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
    // ========================================================================
    // Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
    print('\nDAFTAR PRODUK PILIHAN DI ETALASE:');
    print(
      '1. [${barangString[0][0]}] ${barangString[0][1]} '
      '(${barangString[0][2]}) - Rp ${barangInt[0][0]}',
    );
    print(
      '2. [${barangString[1][0]}] ${barangString[1][1]} '
      '(${barangString[1][2]}) - Rp ${barangInt[1][0]}',
    );
    print(
      '3. [${barangString[2][0]}] ${barangString[2][1]} '
      '(${barangString[2][2]}) - Rp ${barangInt[2][0]}',
    );
    print('======================================================================');

    // ========================================================================
    // 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
    // ========================================================================
    print('\n[MEMULAI PENGISIAN KERANJANG BELANJA]');

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 1 ---
    // ------------------------------------------------------------------------
    const String pilihanKode1 = 'B001'; // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
    const int qty1 = 2;                 // Simulasi jumlah beli = 2

    // Variabel penampung data Slot 1 (diinisialisasi sejak awal berkat Sound Null Safety Dart)
    String nama1 = 'Barang Tidak Ditemukan';
    String merk1 = '-';
    int harga1 = 0;
    int subtotal1 = 0;

    // Pencocokan kode barang Slot 1 memakai rantai percabangan if-else if (operator == membandingkan isi String)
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
      nama1 = 'Barang Tidak Ditemukan';
      merk1 = '-';
      harga1 = 0;
    }

    // Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
    if (qty1 > 0) {
      subtotal1 = qty1 * harga1;
    }

    print('--- Slot Belanja 1 Ditambahkan ---');
    print('Item      : [$pilihanKode1] $nama1 ($merk1)');
    print('Harga     : Rp $harga1');
    print('Kuantitas : $qty1');
    print('Subtotal  : Rp $subtotal1');

    // ------------------------------------------------------------------------
    // --- SLOT BELANJA 2 ---
    // ------------------------------------------------------------------------
    const String pilihanKode2 = 'B002'; // Simulasi kasir memilih Kode B002 (Gula Pasir)
    const int qty2 = 3;                 // Simulasi jumlah beli = 3

    // Variabel penampung data Slot 2
    String nama2 = 'Barang Tidak Ditemukan';
    String merk2 = '-';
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
      nama2 = 'Barang Tidak Ditemukan';
      merk2 = '-';
      harga2 = 0;
    }

    // Hitung subtotal Slot 2
    if (qty2 > 0) {
      subtotal2 = qty2 * harga2;
    }

    print('\n--- Slot Belanja 2 Ditambahkan ---');
    print('Item      : [$pilihanKode2] $nama2 ($merk2)');
    print('Harga     : Rp $harga2');
    print('Kuantitas : $qty2');
    print('Subtotal  : Rp $subtotal2');

    // ========================================================================
    // 6. AKUMULASI GRAND TOTAL BELANJA
    // ========================================================================
    final int totalTagihan = subtotal1 + subtotal2;

    // ========================================================================
    // 7. CETAK STRUK BELANJA KASIR TERPADU
    // ========================================================================
    print('\n======================================================================');
    print('            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ');
    print('======================================================================');
    print('Kasir : $namaPengembang');
    print('----------------------------------------------------------------------');
    print('1. $nama1 ($merk1)');
    print('   $qty1 x Rp $harga1 = Rp $subtotal1');
    print('2. $nama2 ($merk2)');
    print('   $qty2 x Rp $harga2 = Rp $subtotal2');
    print('----------------------------------------------------------------------');
    print('TOTAL TAGIHAN KESELURUHAN : Rp $totalTagihan');
    print('======================================================================');
    print('Terima kasih telah berbelanja di Warung Makmur Jaya!');

    // ========================================================================
    // 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    print('======================================================================');
    print('[VERIFIKASI TUGAS & IDENTITAS]');
    print('Versi Program             : $versiProgram');
    print('Pengembang Template       : $namaPengembang');
    print('Program diselesaikan oleh : $namaMahasiswa');
    print('NPM                       : $npmMahasiswa');
    print('Kelas                     : $kelasMahasiswa');
    print('======================================================================');
  } catch (err) {
    // Penanganan galat fatal agar proses keluar dengan exit code 1 (padanan `return 1;` di C++)
    stderr.writeln('Terjadi kesalahan fatal saat menjalankan program: $err');
    exit(1);
  }
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi konstanta identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi matriks List 2D `barangString` dan `barangInt`
      ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
      ├──> [Slot 1] Cocokkan kode 'B001' via if-else if ──► subtotal1 = 2 * 75000 = 150000
      ├──> [Slot 2] Cocokkan kode 'B002' via if-else if ──► subtotal2 = 3 * 18000 = 54000
      ├──> [Total] Akumulasi Grand Total: totalTagihan = 150000 + 54000 = 204000
      ├──> Cetak Struk Transaksi Belanja Warung Makmur Jaya
      ├──> Cetak Footer Verifikasi Tugas & Identitas (Aturan 12)
      └──> Blok try selesai normal (exit code 0) / catch error ──► exit(1) ──► [Selesai]

 2. BEDAH MENDALAM PUSTAKA & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `import 'dart:io';`:
      Pustaka inti Dart untuk operasi sistem operasi, terminal (`stdin`/`stdout`/
      `stderr`), file, serta penghentian proses lewat `exit(1)`. Berbeda dengan
      `print()` yang sudah tersedia otomatis dari `dart:core`, fungsi `exit()`
      dan objek `stderr` harus diimpor eksplisit dari `dart:io`.
    - `const` vs `final` di Dart:
      `const` dipakai untuk nilai yang sudah mutlak diketahui sebelum program
      dijalankan (*compile-time constant*, seperti `namaPengembang`), sedangkan
      `final` dipakai untuk variabel yang baru diisi saat runtime namun tidak akan
      diubah lagi setelah terisi (seperti `totalTagihan` atau referensi `List`).
    - String Interpolation (`$variabel` & `${ekspresi}`):
      Di C++ kita merangkai teks dengan operator `<<` berulang kali. Di Dart,
      nilai variabel bisa disisipkan langsung ke dalam tanda kutip memakai `$nama`
      atau `${barangString[0][1]}` agar kode jauh lebih ringkas dan terbaca.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Entry Point `main()` : Dart & C++ sama-sama memakai fungsi `main()` top-level
                             secara prosedural tanpa perlu pembungkus OOP, berbeda
                             dengan Java/C# yang memaksa wadah pembungkus struktural.
    - Output Terminal      : `print(...)` di Dart setara dengan `cout << ... << endl;`
                             di C++.
    - Perbandingan String  : Dart dan C++ (`std::string`) sama-sama memakai operator
                             `==` untuk membandingkan isi teks secara langsung.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Lupa Kurung Kurawal Saat Interpolasi Elemen List**:
      Menulis `'$barangString[0][0]'` hanya akan menginterpolasi seluruh List lalu
      menambahkan teks `'[0][0]'`. Untuk indeks array/list, wajib gunakan
      `'${barangString[0][0]}'`.
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Salah mengetik `subtotal2 = qty2 * harga1;` saat menyalin blok Slot 1 ke
      Slot 2 akan menghasilkan total tagihan keliru tanpa memicu error kompiler.
    - **Menggunakan `=` di Kondisi `if`**:
      Dart menganut *Sound Type Safety* sehingga `if (pilihanKode1 = 'B001')`
      langsung ditolak oleh analyzer karena hasil assignment bukan `bool`.
 ============================================================================
*/
