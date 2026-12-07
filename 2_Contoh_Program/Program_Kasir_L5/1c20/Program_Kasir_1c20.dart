/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: switch-case) - Edisi Dart
 * Bahasa       : Dart (Dart SDK 3.13+ - Google Cross-Platform Language)
 * Target UI    : Flutter Framework (Android, iOS, Web, & Desktop All-in-One)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c20:
 * Pada versi ini, kita mempelajari struktur PERCABANGAN MULTI-ARAH yang cepat:
 * `switch - case - break - default` berbasis Nomor Urut Menu (int: 1, 2, 3...).
 *
 * 💡 PERBANDINGAN PARADIGMA & SINTAKS DENGAN C++ (ATURAN 13):
 * 1. Sama seperti `int main()` pada C++, Dart mendukung fungsi top-level `void main()`
 *    secara langsung tanpa wajib membungkus file dengan pembungkus OOP (berbeda
 *    dengan Java/C# yang mewajibkan container bertipe objek sejak baris pertama).
 * 2. Fungsi `print(...)` di Dart merupakan padanan langsung dari `cout << ... << endl;`
 *    pada C++ untuk mencetak teks ke terminal disertai baris baru otomatis.
 * 3. Deklarasi matriks 2D `List<List<String>>` dan `List<List<int>>` di Dart
 *    sepadan dengan array 2D statis `string[3][4]` dan `int[3][1]` pada C++.
 * 4. Tipe `const String` untuk identitas template sepadan dengan `const string`
 *    pada C++ (nilai dikunci saat kompilasi sehingga aman dari modifikasi).
 *
 * 💡 MENGAPA SWITCH-CASE DIPAKAI DI VERSI INI?
 * 1. Di seri 1c1, kita memakai `if-else` karena C++ menolak tipe teks di `switch`.
 * 2. Di Versi 1c20 ini, pilihan kasir berupa BILANGAN BULAT (`int`). Seluruh bahasa
 *    mendukung `switch` untuk angka bulat karena mudah dioptimasi runtime/compiler.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - EFFECTIVE DART GOOGLE):
 * 1. Nama File     : Menurut panduan Effective Dart, nama file umumnya memakai
 *                    `lower_snake_case.dart`. Namun sesuai Aturan 3 Proyek PBO 2026,
 *                    penamaan file diseragamkan lintas bahasa menjadi
 *                    `Program_Kasir_1c20.dart`.
 * 2. Variabel &    : Menggunakan `lowerCamelCase` (contoh: `barangString`,
 *    Fungsi          `pilihanNomor1`, `main`).
 * 3. Konstanta     : Effective Dart menganjurkan `lowerCamelCase` juga untuk
 *                    konstanta (`const` / `final`), berbeda dari C++ yang memakai
 *                    `UPPER_SNAKE_CASE`. Hal ini selaras sekaligus dengan variabel
 *                    identitas template Aturan 12 (`namaPengembang`, `namaMahasiswa`,
 *                    `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`).
 *
 * 💡 BATASAN KETAT PEDAGOGI:
 * Program ini SENGAJA BELUM MENGGUNAKAN LOOPING (`for`/`while`/`do-while`) dan
 * BELUM MENGGUNAKAN OOP (masih murni prosedural top-level).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal (`case 1` s.d. `case 3`) tanpa
 * atribut tambahan seperti ukuran, stok, maupun satuan produk. Mahasiswa bertugas
 * memperluas matriks, melengkapi atribut yang dihilangkan, dan menambah cabang `case`.
 */

import 'dart:io'; // Pustaka standar I/O sistem Dart (menyediakan stderr dan exit(1) jika gagal fatal)

void main() {
  try {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ========================================================================
    // Memakai `const String` (padanan `const string` di C++) agar nilai konstan
    // terkunci sejak compile-time dengan gaya lowerCamelCase ala Effective Dart.
    const String namaPengembang = 'Rakhmat Dedi G';
    const String namaMahasiswa = 'Budi Santoso';
    const String npmMahasiswa = '22081010099';
    const String kelasMahasiswa = 'IF-26-PBO';
    const String versiProgram = 'Versi 1c20';

    // ========================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ========================================================================
    // `print(...)` di Dart sepadan dengan `cout << ... << endl;` di C++.
    print('======================================================================');
    print('WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram');
    print('Modul Praktikum: Menu Pilihan Cepat via ID Angka (Switch-Case)');
    print('======================================================================');
    print('[IDENTITAS PENGEMBANG & MAHASISWA]');
    print('Pengembang : $namaPengembang');
    print('Kelas      : $kelasMahasiswa');
    print('NPM        : $npmMahasiswa');
    print('Nama       : $namaMahasiswa');
    print('======================================================================');

    // ========================================================================
    // 3. DEKLARASI & INISIALISASI MATRIKS 2-DIMENSI (3 PRODUK CONTOH DOSEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    // Di C++ ditulis `string barangString[3][4]`, di Dart memakai `List<List<String>>`.
    final List<List<String>> barangString = <List<String>>[
      <String>['B001', 'Beras Maknyuss', 'Maknyuss', 'Sembako'],
      <String>['B002', 'Gula Pasir', 'Gulaku', 'Sembako'],
      <String>['B003', 'Telur Ayam (Kiloan)', '(Tanpa Merk)', 'Sembako'],
    ];

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga]
    // Di C++ ditulis `int barangInt[3][1]`, di Dart memakai `List<List<int>>`.
    final List<List<int>> barangInt = <List<int>>[
      <int>[75000],
      <int>[18000],
      <int>[28000],
    ];

    // ========================================================================
    // 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
    // ========================================================================
    // Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
    print('\n=== [DART] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===');
    print('1. ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}');
    print('2. ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}');
    print('3. ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}');
    print('===================================================');

    // ========================================================================
    // 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
    // ========================================================================
    const int pilihanNomor1 = 2; // Simulasi kasir menekan angka 2 (Gula Pasir)
    print('\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]');
    print('NOMOR MENU DIPILIH : $pilihanNomor1');

    // `switch - case` di Dart mirip C++; bedanya Dart 3 otomatis berhenti di akhir
    // blok non-kosong, namun `break;` tetap ditulis eksplisit demi konsistensi materi.
    switch (pilihanNomor1) {
      case 1:
        // Menu 1 dipetakan ke baris indeks 0 (1 - 1 = 0)
        print('STATUS: Barang Ditemukan via Switch-Case!');
        print('RINCIAN PRODUK:');
        print('- Nomor Urut : 1');
        print('- Kode SKU   : ${barangString[0][0]}');
        print('- Nama       : ${barangString[0][1]} (${barangString[0][2]})');
        print('- Kategori   : ${barangString[0][3]}');
        print('- Harga      : Rp ${barangInt[0][0]}');
        break; // Keluar dari blok switch (selaras dengan sintaks C++)

      case 2:
        // Menu 2 dipetakan ke baris indeks 1 (2 - 1 = 1)
        print('STATUS: Barang Ditemukan via Switch-Case!');
        print('RINCIAN PRODUK:');
        print('- Nomor Urut : 2');
        print('- Kode SKU   : ${barangString[1][0]}');
        print('- Nama       : ${barangString[1][1]} (${barangString[1][2]})');
        print('- Kategori   : ${barangString[1][3]}');
        print('- Harga      : Rp ${barangInt[1][0]}');
        break;

      case 3:
        // Menu 3 dipetakan ke baris indeks 2 (3 - 1 = 2)
        print('STATUS: Barang Ditemukan via Switch-Case!');
        print('RINCIAN PRODUK:');
        print('- Nomor Urut : 3');
        print('- Kode SKU   : ${barangString[2][0]}');
        print('- Nama       : ${barangString[2][1]} (${barangString[2][2]})');
        print('- Kategori   : ${barangString[2][3]}');
        print('- Harga      : Rp ${barangInt[2][0]}');
        break;

      default:
        // Jalur pengaman otomatis jika angka di luar 1..3
        print('STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!');
        print('PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d. 3).');
        break;
    }

    print('---------------------------------------------------');

    // ========================================================================
    // 6. SIMULASI 2: KASIR MEMILIH NOMOR MENU SALAH (NOMOR 99 -> DEFAULT)
    // ========================================================================
    const int pilihanNomor2 = 99; // Simulasi salah input angka 99 yang tidak ada di menu
    print('\n[SIMULASI 2: Kasir Memilih Nomor Menu Salah]');
    print('NOMOR MENU DIPILIH : $pilihanNomor2');

    switch (pilihanNomor2) {
      case 1:
        print('STATUS: Barang Ditemukan (${barangString[0][1]})!');
        break;
      case 2:
        print('STATUS: Barang Ditemukan (${barangString[1][1]})!');
        break;
      case 3:
        print('STATUS: Barang Ditemukan (${barangString[2][1]})!');
        break;
      default:
        // Karena 99 tidak cocok dengan case 1, 2, maupun 3, eksekusi masuk ke default
        print('STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!');
        print('PESAN : Nomor $pilihanNomor2 di luar jangkauan menu warung (1 s.d. 3)!');
        break;
    }

    // ========================================================================
    // 7. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ========================================================================
    print('\n======================================================================');
    print('[VERIFIKASI TUGAS & IDENTITAS]');
    print('Versi Program             : $versiProgram');
    print('Pengembang Template       : $namaPengembang');
    print('Program diselesaikan oleh : $namaMahasiswa');
    print('NPM                       : $npmMahasiswa');
    print('Kelas                     : $kelasMahasiswa');
    print('======================================================================');
  } catch (error) {
    // Penanganan error fatal agar proses keluar dengan kode status 1 (sepadan return 1 di C++)
    stderr.writeln('[ERROR FATAL] Kegagalan eksekusi program: $error');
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
      ├──> Inisialisasi List 2D `barangString` (3x4) dan `barangInt` (3x1)
      ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3
      ├──> [Simulasi 1] Evaluasi switch(2) ──► Lompat langsung ke case 2
      │     ├──> Akses baris indeks (2 - 1 = 1): Gula Pasir (Rp 18000)
      │     └──> break; ──► Keluar dari blok switch
      ├──> [Simulasi 2] Evaluasi switch(99) ──► Tidak ada case yang cocok
      │     └──> Masuk ke blok default: ──► Cetak pesan error defensif
      ├──> Cetak Footer Verifikasi Identitas (Aturan 12)
      └──> Keluar normal dengan status 0 (atau exit(1) jika terjadi exception)

 2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `import 'dart:io';`:
      Pustaka bawaan Dart VM untuk berinteraksi dengan sistem operasi, berkas,
      serta aliran error (`stderr`) dan penghentian proses (`exit(1)`). Di sisi
      lain, fungsi `print(...)` tersedia langsung dari `dart:core` (diimpor
      otomatis di semua file Dart) sehingga lebih ringkas dibanding `cout <<`
      di C++ yang mewajibkan `#include <iostream>`.
    - String Interpolation (`'$variabel'` & `'${ekspresi}'`):
      Dart memungkinkan penyisipan nilai langsung di dalam kutip tunggal/ganda
      menggunakan tanda `$`. Untuk elemen matriks seperti `${barangString[0][1]}`,
      tanda kurung kurawal `{}` wajib dipakai agar parser Dart tidak hanya
      membaca `barangString` saja. Ini jauh lebih ringkas daripada operator `<<`
      berantai di `cout <<` C++.
    - Perbedaan `const` vs `final` di Dart:
      `const` mengunci nilai pada *compile-time* (sebelum program berjalan),
      sedangkan `final` mengunci referensi variabel pada *runtime* (sekali diisi,
      variabel tidak bisa diarahkan ke objek lain).
    - Evolusi `switch` di Dart 3:
      Sejak Dart modern, setiap blok `case` yang berisi statement tidak melakukan
      *implicit fall-through* seperti C++! Namun menyertakan `break;` tetap sah
      secara sintaks dan sangat membantu mahasiswa melihat kesetaraan pola dengan C++.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
    - C++  : `cout << "Harga: " << barangInt[0][0] << endl;` | `int main() { return 0; }`
    - Dart : `print('Harga: ${barangInt[0][0]}');`           | `void main() { ... }`
    - Keduanya bersifat *statically typed* (tipe dicek sebelum eksekusi) dan
      mendukung penulisan fungsi `main()` langsung secara prosedural tanpa
      membungkusnya ke dalam kerangka OOP.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Lupa Kurung Kurawal pada `$` Saat Akses List**:
      Menulis `'$barangString[0][1]'` akan mencetak seluruh isi matriks diikuti
      teks literal `"[0][1]"`. Gunakan `'${barangString[0][1]}'`.
    - **Mengubah Isi Variabel `const`**:
      Mencoba menimpa nilai `versiProgram` akan langsung ditolak oleh `dart analyze`
      karena variabel tersebut bertipe `const`.
    - **Off-by-One Error pada Pemetaan Nomor Menu**:
      Nomor menu dimulai dari `1`, sedangkan indeks `List` dimulai dari `0`
      (`indeksBaris = nomorMenu - 1`).
    - **Mengabaikan Blok `default:`**:
      Tanpa `default:`, input di luar daftar (misal `99`) tidak akan memberi
      umpan balik apa pun kepada pengguna.
 ============================================================================
*/
