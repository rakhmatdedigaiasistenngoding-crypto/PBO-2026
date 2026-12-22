/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : Dart (Target Ekosistem: Cross-Platform Mobile & Desktop via Flutter)
 * Acuan Belajar: C++ (Acuan Dasar / Baseline Reference)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa List
 * 1-Dimensi yang terpisah (Parallel Lists: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, List sejenis tersebut digabungkan menjadi DUA buah
 * List 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang homogen:
 *   1. barangString (3x3) -> Matriks teks [Baris Barang][Kolom Atribut Teks]
 *   2. barangInt (3x1)    -> Matriks angka [Baris Barang][Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI (VERSI 1b1):
 * - Program ini MASIH prosedural/modular dan BELUM memakai Class/Object (PBO)
 *   maupun perulangan (looping). Akses elemen dilakukan manual melalui
 *   koordinat ganda [baris][kolom] agar mahasiswa paham mekanisme matriks.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Effective Dart Style Guide (Google):
 *   1. lowerCamelCase : Digunakan untuk nama variabel, konstanta (const/final),
 *                       parameter, dan nama fungsi di Dart (contoh: jumlahBarang,
 *                       kolomTeks, barangString, barangInt, cetakHeaderIdentitas).
 *   2. UpperCamelCase : (PascalCase) Disiapkan untuk penamaan Class di versi PBO
 *                       nanti (belum dipakai pada Versi 1b1 yang masih prosedural).
 * - Catatan Komparasi dengan C++:
 *   Jika C++ lazim memakai UPPER_SNAKE_CASE untuk konstanta (JUMLAH_BARANG),
 *   Effective Dart resmi menganjurkan lowerCamelCase (jumlahBarang) agar konsisten
 *   dengan gaya variabel & fungsi, sekaligus selaras dengan nama variabel
 *   identitas template Aturan 12 (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram).
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (ATURAN 13):
 * - Output Terminal : `print(...)` di Dart adalah padanan dari `cout << ... << endl;`
 *                     di C++. String interpolation Dart memakai `$variabel` atau
 *                     `${ekspresi}` alih-alih operator `<<`.
 * - Matriks 2D      : `string barangString[3][3];` di C++ dipadankan dengan
 *                     `List<List<String>>` di Dart (List bersarang homogen).
 * - Transisi PBO    : Variabel dan fungsi independen di Versi 1b1 ini masih
 *                     bersifat prosedural; di versi PBO nanti akan berevolusi
 *                     menjadi Atribut/Field dan Method di dalam sebuah Class.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

import 'dart:io'; // Aturan 21: Pustaka I/O standar Dart untuk akses stderr dan fungsi exit(1) saat error fatal

// Konstanta ukuran matriks (lowerCamelCase sesuai Effective Dart Style Guide)
const int jumlahBarang = 3; // Jumlah baris barang pada contoh baseline dosen
const int kolomTeks = 3;    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
const int kolomAngka = 1;   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

/// Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
/// Catatan Transisi PBO (Aturan 13): Di paradigma prosedural, fungsi bebas
/// seperti ini disebut "Prosedur/Subprogram"; pada PBO nanti akan menjadi "Method".
void cetakHeaderIdentitas(
  String versiProgram,
  String namaPengembang,
  String kelasMahasiswa,
  String npmMahasiswa,
  String namaMahasiswa,
) {
  print('======================================================================');
  print('WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1');
  print('Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)');
  print('======================================================================');
  print('[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]');
  print('Pengembang : $namaPengembang');
  print('Versi      : $versiProgram');
  print('Kelas      : $kelasMahasiswa');
  print('NPM        : $npmMahasiswa');
  print('Nama       : $namaMahasiswa');
  print('======================================================================');
}

/// Prosedur untuk mencetak satu baris data barang menggunakan koordinat [baris][kolom].
/// Di Dart, List bersarang (List<List<T>>) tidak memerlukan deklarasi ukuran kolom
/// statis pada parameter seperti di C++, namun tetap dicek tipe datanya secara ketat.
void cetakBarisBarang(
  int nomorUrut,
  List<List<String>> barangString,
  List<List<int>> barangInt,
  int indeksBaris,
) {
  // Akses koordinat ganda: [indeksBaris][0] = Nama, [indeksBaris][1] = Merk
  print('\n$nomorUrut. ${barangString[indeksBaris][0]} (${barangString[indeksBaris][1]})');
  // [indeksBaris][2] = Kategori
  print('   Kategori : ${barangString[indeksBaris][2]}');
  // [indeksBaris][0] pada matriks angka = Harga Barang
  print('   Harga    : Rp ${barangInt[indeksBaris][0]}');
}

/// Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12).
void cetakFooterIdentitas(
  String versiProgram,
  String namaPengembang,
  String kelasMahasiswa,
  String npmMahasiswa,
  String namaMahasiswa,
) {
  print('\n======================================================================');
  print('[VERIFIKASI TUGAS MAHASISWA]');
  print('Program diselesaikan oleh : $namaMahasiswa');
  print('NPM                       : $npmMahasiswa');
  print('Kelas                     : $kelasMahasiswa');
  print('Pengembang Modul          : $namaPengembang');
  print('Versi Program             : $versiProgram');
  print('======================================================================');
}

void main() {
  try {
    // ========================================================================
    // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
    // ========================================================================
    // Kata kunci `const` di Dart mengunci nilai konstan saat compile-time,
    // mirip `const string` di C++ (bedanya `const` Dart wajib bernilai tetap sejak kompilasi).
    const String namaPengembang = 'Rakhmat Dedi G';
    const String namaMahasiswa = 'Budi Santoso';
    const String npmMahasiswa = '22081010099';
    const String kelasMahasiswa = 'IF-26-PBO';
    const String versiProgram = 'Versi 1b1';

    // ========================================================================
    // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
    // ========================================================================
    // Analogi Gen-Z: Bayangkan rak Excel/Spreadsheet. Karena Dart bersifat
    // statically-typed & sound type-safe, List<List<String>> hanya boleh menampung teks
    // dan List<List<int>> hanya boleh menampung bilangan bulat ("kotak bekal terpisah").
    // Kelak di Versi 3a (PBO), dua kotak ini akan disatukan ke dalam satu Object.
    final List<List<String>> barangString = <List<String>>[ // Aturan 21: List 2D teks [baris][kolom]
      <String>['', '', ''],
      <String>['', '', ''],
      <String>['', '', ''],
    ];
    final List<List<int>> barangInt = <List<int>>[ // Aturan 21: List 2D angka [baris][kolom]
      <int>[0],
      <int>[0],
      <int>[0],
    ];

    // Validasi ukuran matriks agar selalu konsisten dengan konstanta dimensi
    if (barangString.length != jumlahBarang ||
        barangString[0].length != kolomTeks ||
        barangInt.length != jumlahBarang ||
        barangInt[0].length != kolomAngka) {
      throw StateError('Dimensi matriks tidak sesuai konstanta ukuran.');
    }

    // ========================================================================
    // 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS][KOLOM])
    // ========================================================================
    // --- Baris 0: Beras Ramos ---
    barangString[0][0] = 'Beras Ramos';
    barangString[0][1] = 'Maknyuss';
    barangString[0][2] = 'Sembako';
    barangInt[0][0] = 75000;

    // --- Baris 1: Gula Pasir Putih ---
    barangString[1][0] = 'Gula Pasir Putih';
    barangString[1][1] = 'Gulaku';
    barangString[1][2] = 'Sembako';
    barangInt[1][0] = 18000;

    // --- Baris 2: Mie Goreng Spesial ---
    barangString[2][0] = 'Mie Goreng Spesial';
    barangString[2][1] = 'Indomie';
    barangString[2][2] = 'Makanan';
    barangInt[2][0] = 3000;

    // ========================================================================
    // 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
    // ========================================================================
    cetakHeaderIdentitas(
      versiProgram,
      namaPengembang,
      kelasMahasiswa,
      npmMahasiswa,
      namaMahasiswa,
    );

    print('\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===');

    // Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
    cetakBarisBarang(1, barangString, barangInt, 0);
    cetakBarisBarang(2, barangString, barangInt, 1);
    cetakBarisBarang(3, barangString, barangInt, 2);

    cetakFooterIdentitas(
      versiProgram,
      namaPengembang,
      kelasMahasiswa,
      npmMahasiswa,
      namaMahasiswa,
    );
  } catch (error) {
    // Aturan 21: Tangkap error fatal ke stderr dan keluar dengan status code 1
    stderr.writeln('Error fatal: $error');
    exit(1);
  }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> Masuk fungsi void main()
            ├──> Inisialisasi 5 konstanta identitas template (Aturan 12)
            ├──> Alokasi 2 matriks 2D homogen: List<List<String>> & List<List<int>>
            ├──> Validasi dimensi matriks terhadap jumlahBarang, kolomTeks, kolomAngka
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
            ├──> Panggil cetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil cetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil cetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> Jika terjadi galat fatal -> stderr.writeln() + exit(1) ───> [Selesai]

 2. CATATAN TEKNIS & ARSITEKTUR MEMORI DART (LIST OF LISTS & DART:IO):
    - Pustaka `dart:io` (Aturan 21):
      Merupakan pustaka standar Dart untuk operasi sistem/terminal (seperti `stderr`
      dan `exit(1)`). Berbeda dengan Flutter web yang berjalan di browser, aplikasi
      CLI/server Dart dapat mengimpor `dart:io` secara langsung untuk berinteraksi
      dengan proses sistem operasi dan mengembalikan exit code non-nol saat gagal.
    - Bagaimana List 2-Dimensi (`List<List<T>>`) bekerja di Dart VM?
      Di C++, `string barangString[3][3]` dialokasikan sebagai satu blok memori
      berdekatan (contiguous Row-Major Order). Di Dart, `List<List<T>>` adalah
      "List of References" (Jagged/Nested List): List luar menyimpan referensi ke
      3 objek List dalam yang terpisah di heap Dart VM. Meski begitu, secara sintaks
      pengaksesan tetap identik memakai kurung siku ganda `barangString[baris][kolom]`.
    - Perbedaan `const` vs `final` di Dart:
      * `const` = nilai konstan yang sudah diketahui sejak compile-time dan tidak
        bisa dimodifikasi sama sekali (deeply immutable).
      * `final` = referensi variabel hanya dapat diisi satu kali, namun isi elemen
        di dalam List masih dapat diubah lewat indeks `barangString[0][0] = ...`.
    - Jembatan Menuju PBO (Flutter & Dart):
      Di Versi 1b1 ini, fungsi cetak berdiri bebas di level top-level file. Nanti di
      Versi 3a (PBO), dua matriks terpisah ini akan disatukan menjadi sebuah Class
      model data agar siap dipakai membangun antarmuka aplikasi Flutter.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Jebakan `List.filled(3, List.filled(3, ''))` (Shared Reference Bug!):
      Pemula sering memakai `List.filled` bersarang untuk membuat matriks 2D.
      Akibatnya, ketiga baris menunjuk ke SATU objek List yang sama di memori!
      Mengubah `barangString[0][0]` otomatis mengubah `barangString[1][0]` dan
      `barangString[2][0]`. Gunakan literal baris terpisah atau `List.generate`
      agar tiap baris memiliki instans List independen.
    - Tertukar Koordinat `[kolom][baris]`:
      Mengakses `barangString[2][0]` padahal maksudnya `barangString[0][2]` akan
      membaca baris ke-2 atau memicu `RangeError (index): Invalid value` jika
      indeks melebihi panjang List.
    - Lupa Kurung Kurawal pada String Interpolation (`$barangString[0][0]`):
      Menulis `'$barangString[0][0]'` di Dart hanya mengevaluasi `$barangString`
      lalu mencetak teks literal `"[0][0]"`. Untuk ekspresi indeks atau properti,
      WAJIB membungkusnya dengan kurung kurawal: `'${barangString[0][0]}'`.
    - Memakai `print()` tanpa penanganan `exit(1)` pada skenario fatal:
      Jika program CLI gagal memvalidasi data namun hanya mencetak pesan tanpa
      `exit(1)`, sistem otomasi/pipeline akan menganggap program sukses (exit code 0).
 ============================================================================
*/
