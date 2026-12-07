/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
 * Bahasa       : Dart 3.13 (Effective Dart / Null-Safe Static Typing)
 * Target UI    : Flutter (Cross-Platform Mobile, Web & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c11:
 * Program ini merupakan kelanjutan dari Versi 1b1 (List 2-Dimensi Homogen).
 * Pada Versi 1b1, kita sudah menyusun data inventaris ke dalam dua matriks
 * terpisah: matriks teks (barangString) dan matriks angka (barangInt).
 * Pada Versi 1c11 ini, kasir mulai bisa mencari produk berdasarkan Kode SKU
 * (Stock Keeping Unit) 4 karakter menggunakan percabangan:
 *   if - else if - else
 *
 * MENGAPA PERCABANGAN DI VERSI INI BERSIFAT "KAKU" (STRICT CASE-SENSITIVE)?
 * Komputer membandingkan teks huruf demi huruf berdasarkan nilai kode ASCII/UTF-16:
 *   - Huruf kapital 'B' bernilai desimal 66
 *   - Huruf kecil   'b' bernilai desimal 98
 * Karena 66 != 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
 * manusia. Konsep strict equality ini sengaja didemonstrasikan sebelum
 * mahasiswa mempelajari normalisasi huruf otomatis di Versi 1c12.
 *
 * BATASAN PEDAGOGI VERSI 1c11:
 * 1. BELUM menggunakan perulangan (for / while / do-while).
 * 2. BELUM menggunakan fungsi konversi huruf besar/kecil otomatis.
 * 3. BELUM menggunakan Class / Object (PBO murni baru dimulai di Versi 3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja hanya menyediakan 3 data barang master (B001, B002,
 * B003) dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka
 * (Harga). Atribut satuan (serta atribut pengembangan seperti ukuran & stok)
 * sengaja dihilangkan agar mahasiswa melengkapinya sesuai instruksi soal.
 *
 * STANDAR PENAMAAN INTERNASIONAL DART (NAMING CONVENTIONS - EFFECTIVE DART):
 * Mengacu pada panduan resmi Google Effective Dart (Aturan 4.3):
 * - lowerCamelCase : digunakan untuk variabel, parameter, fungsi top-level,
 *                    DAN konstanta (`const` / `final`). Berbeda dengan C++ atau
 *                    Java yang memakai huruf kapital penuh untuk konstanta,
 *                    Effective Dart merekomendasikan `jumlahBarang` daripada
 *                    `JUMLAH_BARANG` agar seluruh identifier nilai seragam.
 * - UpperCamelCase : (PascalCase) disiapkan khusus untuk nama Class, Enum,
 *                    dan Typedef saat memasuki materi PBO murni nanti.
 * - snake_case     : digunakan untuk nama berkas/package Dart (pada proyek
 *                    ini nama file mengikuti konvensi multi-bahasa proyek).
 *
 * CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Sesuai Aturan 12, lima konstanta template watermark identitas mahasiswa
 * (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 * menggunakan gaya lowerCamelCase sehingga sekaligus 100% patuh terhadap
 * standar Effective Dart maupun keseragaman lintas 9 bahasa pemrograman.
 *
 * KOMPARASI BASELINE C++ (ATURAN 13):
 * 1. Fungsi Output: `print()` di Dart adalah padanan dari `std::cout << ... << std::endl;`
 *    di C++ karena otomatis menambahkan baris baru (`\n`) di akhir teks.
 * 2. Paradigma Prosedural: Sama seperti C++, Dart mengizinkan fungsi independen
 *    (`void main()`, `void tampilkanHeader()`) ditulis langsung di tingkat
 *    top-level tanpa wajib dibungkus di dalam Class (berbeda dengan Java/C#).
 * 3. Perbandingan String: Operator `==` pada tipe `String` di Dart langsung
 *    membandingkan isi karakter (value equality), sama seperti `std::string` di C++.
 * ============================================================================
 */

import 'dart:io'; // Pustaka I/O standar Dart untuk akses stderr dan exit() saat error fatal

// ============================================================================
// KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
// ============================================================================
const int jumlahBarang = 3; // Contoh dosen dibatasi 3 produk awal (Missing Code)
const int kolomTeks = 4;    // Kolom: 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa satuan)
const int kolomAngka = 1;   // Kolom: 0=Harga

// Konstanta template identitas resmi (Aturan 12) - tampil di Header & Footer
const String namaPengembang = 'Rakhmat Dedi G';
const String namaMahasiswa = 'Budi Santoso';
const String npmMahasiswa = '22081010099';
const String kelasMahasiswa = 'IF-26-PBO';
const String versiProgram = 'Versi 1c11';

// ============================================================================
// SUBPROGRAM PROSEDURAL (TANPA CLASS OOP)
// ============================================================================

/// Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
/// Dalam paradigma prosedural, fungsi top-level ini berdiri mandiri; kelak
/// di Versi 3a (PBO) fungsi seperti ini akan bermigrasi menjadi Method Class.
void tampilkanHeader() {
  print('======================================================================'); // Padanan cout << ... << endl di C++
  print('WARUNG MAKMUR JAYA - SISTEM KASIR ($versiProgram)'); // String interpolation $var menggantikan operator << C++
  print('Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)');
  print('Pengembang      : $namaPengembang');
  print('======================================================================');
  print('[IDENTITAS MAHASISWA]');
  print('Kelas : $kelasMahasiswa');
  print('NPM   : $npmMahasiswa');
  print('Nama  : $namaMahasiswa');
  print('======================================================================');
}

/// Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
/// Di Dart, matriks 2D direpresentasikan sebagai List bersarang `List<List<T>>`.
void tampilkanKatalog(
  List<List<String>> barangString,
  List<List<int>> barangInt,
) {
  print('\n=== [DART] DATA BARANG WARUNG MAKMUR JAYA ===');

  // Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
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
}

/// Mencari barang berdasarkan kodeInput memakai percabangan kaku if - else if - else.
/// Pencocokan dilakukan apa adanya (strict case-sensitive) tanpa normalisasi huruf.
void cariBarangDenganKodeKaku(
  String kodeInput,
  List<List<String>> barangString,
  List<List<int>> barangInt,
) {
  print('KODE INPUT : $kodeInput');

  // Operator == pada String Dart memeriksa kesamaan isi karakter secara presisi (UTF-16/ASCII)
  if (kodeInput == barangString[0][0]) {
    print('STATUS: Barang Ditemukan!');
    print('RINCIAN PRODUK:');
    print('- Kode     : ${barangString[0][0]}');
    print('- Nama     : ${barangString[0][1]} (${barangString[0][2]})');
    print('- Kategori : ${barangString[0][3]}');
    print('- Harga    : Rp ${barangInt[0][0]}');
  } else if (kodeInput == barangString[1][0]) {
    print('STATUS: Barang Ditemukan!');
    print('RINCIAN PRODUK:');
    print('- Kode     : ${barangString[1][0]}');
    print('- Nama     : ${barangString[1][1]} (${barangString[1][2]})');
    print('- Kategori : ${barangString[1][3]}');
    print('- Harga    : Rp ${barangInt[1][0]}');
  } else if (kodeInput == barangString[2][0]) {
    print('STATUS: Barang Ditemukan!');
    print('RINCIAN PRODUK:');
    print('- Kode     : ${barangString[2][0]}');
    print('- Nama     : ${barangString[2][1]} (${barangString[2][2]})');
    print('- Kategori : ${barangString[2][3]}');
    print('- Harga    : Rp ${barangInt[2][0]}');
  } else {
    // Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
    print('STATUS: [GAGAL] Barang TIDAK Ditemukan!');
    print(
      "ALASAN: Kode '$kodeInput' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!",
    );
  }
}

/// Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
void tampilkanFooter() {
  print('\n======================================================================');
  print('[VERIFIKASI TUGAS MAHASISWA]');
  print('Versi Program             : $versiProgram');
  print('Pengembang Template       : $namaPengembang');
  print('Program diselesaikan oleh : $namaMahasiswa');
  print('NPM                       : $npmMahasiswa');
  print('Kelas                     : $kelasMahasiswa');
  print('======================================================================');
}

// ============================================================================
// ENTRY POINT UTAMA PROGRAM (MAIN)
// ============================================================================
void main() {
  // Blok try-catch menjaga agar jika ada kegagalan fatal tak terduga, program keluar dengan kode 1
  try {
    // 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
    // Catatan Missing Code: atribut satuan sengaja belum dimasukkan di contoh dosen.
    final List<List<String>> barangString = <List<String>>[
      <String>['B001', 'Beras Maknyuss', 'Maknyuss', 'Sembako'],
      <String>['B002', 'Gula Pasir', 'Gulaku', 'Sembako'],
      <String>['B003', 'Telur Ayam (Kiloan)', '(Tanpa Merk)', 'Sembako'],
    ];

    // 2. Deklarasi & inisialisasi Matriks Angka [Harga]
    final List<List<int>> barangInt = <List<int>>[
      <int>[75000], // Harga B001
      <int>[18000], // Harga B002
      <int>[28000], // Harga B003
    ];

    // Validasi defensif sederhana memastikan jumlah baris & kolom matriks konsisten
    if (barangString.length != jumlahBarang ||
        barangInt.length != jumlahBarang ||
        barangString[0].length != kolomTeks ||
        barangInt[0].length != kolomAngka) {
      throw StateError('Dimensi matriks inventaris tidak sesuai konfigurasi.');
    }

    // 3. Cetak Header & Identitas Mahasiswa
    tampilkanHeader();

    // 4. Tampilkan Katalog 3 Barang Master
    tampilkanKatalog(barangString, barangInt);

    // 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
    print('\n[SIMULASI 1: Kasir Menginput Huruf Kecil]');
    const String kodeUjiGagal = 'b002';
    cariBarangDenganKodeKaku(kodeUjiGagal, barangString, barangInt);

    // 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
    print('\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]');
    const String kodeUjiBerhasil = 'B002';
    cariBarangDenganKodeKaku(kodeUjiBerhasil, barangString, barangInt);

    // 7. Cetak Footer & Identitas Penutup
    tampilkanFooter();
  } catch (error) {
    stderr.writeln('[FATAL ERROR] Eksekusi program gagal: $error'); // Cetak error ke saluran stderr
    exit(1); // Kembalikan exit code 1 (gagal fatal), padanan return 1 di main() C++
  }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
    [Mulai]
      └──> void main()
            ├──> Inisialisasi matriks barangString (3x4) & barangInt (3x1)
            ├──> Validasi dimensi matriks (lempar StateError -> exit(1) jika korup)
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
            └──> Selesai normal (exit code 0) / jika catch -> exit(1)

 2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
    - `import 'dart:io';` (`stderr.writeln`, `exit`):
      Pustaka bawaan Dart VM untuk operasi input/output terminal dan kontrol
      proses sistem operasi. Fungsi `exit(1)` menghentikan proses dengan kode
      status gagal (padanan `return 1;` pada `int main()` C++). Catatan:
      `dart:io` tersedia untuk aplikasi CLI/Desktop/Mobile, bukan browser Web.
    - `print()` & String Interpolation (`$var` / `${expr}`):
      Berbeda dengan `std::cout <<` di C++ yang menyambung potongan teks
      menggunakan operator bit-shift `<<`, Dart menyisipkan variabel langsung
      di dalam tanda kutip memakai `$namaVariabel` atau `${ekspresi}`. Ini
      lebih ringkas dan meminimalkan kesalahan lupa spasi saat menggabung teks.
    - `final` vs `const` di Dart:
      `const` adalah konstanta waktu-kompilasi (*compile-time constant*) yang
      nilainya sudah pasti sebelum program jalan, sedangkan `final` berarti
      referensi variabel hanya boleh diisi sekali saat runtime (mirip `const`
      pada objek lokal di C++).
    - Pemetaan Lintas Bahasa (Apple-to-Apple):
      * C++        : `kodeInput == barangString[0][0]` (statically typed, tanpa class)
      * Dart       : `kodeInput == barangString[0][0]` (null-safe static typing, tanpa class)
      * Java       : `kodeInput.equals(barangString[0][0])` (wajib dalam class)
      * TypeScript : `kodeInput === barangString[0][0]` (strict equality dengan type check)
      * JavaScript : `kodeInput === barangString[0][0]` (strict equality dinamis)

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Tertukar operator `=` (assignment) dengan `==` (perbandingan):
      Untungnya, Dart bersifat *sound type-safe*: kondisi `if (...)` wajib
      menghasilkan `bool`, sehingga `if (kodeInput = 'B001')` langsung ditolak
      oleh analyzer sebelum program sempat dijalankan!
    - Lupa memakai kurung kurawal `${...}` saat interpolasi elemen matriks:
      Menulis `'$barangString[0][0]'` di Dart hanya mencetak seluruh isi list
      diikuti teks literal `[0][0]`! Untuk mengakses indeks atau properti di
      dalam string, wajib dibungkus kurung kurawal: `'${barangString[0][0]}'`.
    - Mengira `'b002'` dan `'B002'` sama secara logika komputer:
      Di memori UTF-16/ASCII, `'B'` adalah 66 dan `'b'` adalah 98. Tanpa
      normalisasi eksplisit (yang baru dipelajari di Versi 1c12), operator `==`
      selalu menganggap keduanya berbeda.
 ============================================================================
*/
