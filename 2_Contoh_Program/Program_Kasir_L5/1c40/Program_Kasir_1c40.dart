/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi Dart
 * Bahasa       : Dart (Dart SDK 3.13 - Sound Null Safety)
 * Target UI    : Flutter Framework (Cross-Platform Mobile, Web, & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c40:
 * Melanjutkan Versi 1c30 (keranjang statis multi-item), pada Versi 1c40 ini
 * sistem kasir berevolusi menangani LOGIKA BISNIS FINANSIAL LENGKAP sebelum
 * masuk ke materi Perulangan (Looping) di Versi 1d:
 * 1. Evaluasi Diskon Belanja menggunakan percabangan rentang (if-else).
 * 2. Pemilihan Metode Pembayaran diskrit menggunakan percabangan multi-arah
 *    (switch - case - break - default) beserta penentuan Biaya Admin.
 * 3. Operasi aritmetika tipe data campuran (int dan double) dengan pembulatan
 *    presisi menggunakan .round() yang langsung menghasilkan int di Dart.
 * 4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - EFFECTIVE DART):
 * 1. Variabel lokal, parameter, dan fungsi wajib memakai 'lowerCamelCase'
 *    (contoh: barangString, totalBelanjaKotor, biayaAdmin, uangKembalian).
 * 2. Tipe data, Enum, dan Class nanti pada Versi 3a memakai 'UpperCamelCase'
 *    (PascalCase).
 * 3. Effective Dart sebenarnya menganjurkan konstanta juga memakai
 *    'lowerCamelCase'. Catatan Kompromi Aturan 12 vs 4.3:
 *    - Konstanta bisnis baseline (BATAS_MIN_DISKON, TARIF_DISKON_5, dll.)
 *      sengaja ditulis dengan 'UPPER_SNAKE_CASE' agar seragam lintas 9 bahasa
 *      sebagai penanda aturan bisnis tetap (lihat // ignore: constant_identifier_names
 *      bila linter diaktifkan, atau pola standar konstanta).
 *    - Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *      npmMahasiswa, kelasMahasiswa, versiProgram) memakai 'lowerCamelCase'
 *      agar konsisten lintas bahasa dan siap disesuaikan oleh mahasiswa.
 *
 * KLARIFIKASI PARADIGMA & TRANSISI PBO (ATURAN 13):
 * - Sama seperti C++, Dart mengizinkan fungsi top-level main() berjalan
 *   secara prosedural tanpa harus dibungkus ke dalam sebuah class (berbeda
 *   dengan Java atau C#).
 * - Fungsi print(...) di Dart adalah padanan dari cout << ... << endl; di C++.
 * - Seluruh data (barangString, harga, diskon) saat ini masih berupa VARIABEL
 *   lokal independen; pada Versi 3a nanti akan berevolusi menjadi ATRIBUT di
 *   dalam sebuah objek, dan blok logika di main() akan dipecah menjadi FUNGSI
 *   (Versi 2a) lalu METHOD (Versi 3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja dibatasi pada:
 * - 3 produk master (B001, B002, B003) tanpa atribut kemasan, ukuran, & stok.
 * - Keranjang statis 2 slot belanja (Slot 1 & Slot 2).
 * - Diskon tunggal (>= Rp 100.000 mendapat 5%) & 2 opsi metode bayar (Tunai, QRIS).
 * Mahasiswa wajib melengkapi inventaris, menambahkan atribut yang dihilangkan,
 * memperluas slot belanja, membuat diskon bertingkat (10% / 5% / 0%), menambah
 * metode Transfer Bank & Kartu Debit, serta validasi uang bayar kurang.
 */

import 'dart:io'; // [BARU 1c40 - Aturan 21] Pustaka sistem I/O Dart untuk stderr dan exit(1) saat error fatal

void main() {
  try {
    // ========================================================================
    // 0. WATERMARKING IDENTITAS & KONSTANTA BISNIS (ATURAN 12)
    // ========================================================================
    // Variabel template identitas resmi untuk Header & Footer terminal
    // Di Dart, 'const' mengunci nilai sejak compile-time (padanan 'const string' di C++).
    const String namaPengembang = 'Rakhmat Dedi G';
    const String namaMahasiswa = 'Budi Santoso';
    const String npmMahasiswa = '22081010099';
    const String kelasMahasiswa = 'IF-26-PBO';
    const String versiProgram = 'Versi 1c40';

    // Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE sesuai kompromi Aturan 4.3 lintas bahasa)
    // ignore: constant_identifier_names
    const int BATAS_MIN_DISKON = 100000;
    // ignore: constant_identifier_names
    const double TARIF_DISKON_5 = 0.05;
    // ignore: constant_identifier_names
    const int BIAYA_ADMIN_TUNAI = 0;
    // ignore: constant_identifier_names
    const int BIAYA_ADMIN_QRIS = 1000;

    // ========================================================================
    // 1. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI HOMOGEN)
    // ========================================================================
    // Matriks Teks: 3 baris produk x 4 kolom atribut dasar
    // Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
    // (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
    final List<List<String>> barangString = <List<String>>[
      <String>['B001', 'Beras Maknyuss', 'Maknyuss', 'Sembako'],
      <String>['B002', 'Gula Pasir', 'Gulaku', 'Sembako'],
      <String>['B003', 'Telur Ayam (Kiloan)', '(Tanpa Merk)', 'Sembako'],
    ];

    // Matriks Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
    final List<List<int>> barangInt = <List<int>>[
      <int>[75000],
      <int>[18000],
      <int>[28000],
    ];

    // ========================================================================
    // 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
    // ========================================================================
    // `print(...)` otomatis menambah newline di akhir, setara `cout << ... << endl;` di C++.
    print('======================================================================');
    print('WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram (EDISI DART)');
    print('Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja');
    print('Pengembang / Kasir Resmi : $namaPengembang');
    print('======================================================================');
    print('[IDENTITAS MAHASISWA]');
    print('Kelas : $kelasMahasiswa');
    print('NPM   : $npmMahasiswa');
    print('Nama  : $namaMahasiswa');
    print('======================================================================');

    // ========================================================================
    // 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
    // ========================================================================
    // Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
    // matriks diakses manual via indeks [0], [1], dan [2].
    print('\nDAFTAR PRODUK PILIHAN DI ETALASE:');
    print(
      '1. [${barangString[0][0]}] ${barangString[0][1]} '
      '(${barangString[0][2]}) [${barangString[0][3]}] - Rp ${barangInt[0][0]}',
    );
    print(
      '2. [${barangString[1][0]}] ${barangString[1][1]} '
      '(${barangString[1][2]}) [${barangString[1][3]}] - Rp ${barangInt[1][0]}',
    );
    print(
      '3. [${barangString[2][0]}] ${barangString[2][1]} '
      '(${barangString[2][2]}) [${barangString[2][3]}] - Rp ${barangInt[2][0]}',
    );
    print('======================================================================');

    // ========================================================================
    // 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
    // ========================================================================
    print('\n[MEMULAI PENGISIAN KERANJANG BELANJA]');

    // --- Slot Belanja 1 ---
    const String pilihanKode1 = 'B001'; // Simulasi input non-interaktif: Beras Maknyuss
    const int qty1 = 2; // Membeli 2 item

    String nama1 = 'Barang Tidak Ditemukan';
    String merk1 = '-';
    int harga1 = 0;

    // Di Dart, operator '==' pada String membandingkan isi teks (value equality), sama seperti std::string di C++.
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
    }

    final int subtotal1 = qty1 * harga1; // 2 * 75000 = 150000

    print('--- Slot Belanja 1 Ditambahkan ---');
    print('Item     : [$pilihanKode1] $nama1 ($merk1)');
    print('Harga    : Rp $harga1');
    print('Kuantitas: $qty1');
    print('Subtotal : Rp $subtotal1');

    // --- Slot Belanja 2 ---
    const String pilihanKode2 = 'B002'; // Simulasi input non-interaktif: Gula Pasir
    const int qty2 = 3; // Membeli 3 item

    String nama2 = 'Barang Tidak Ditemukan';
    String merk2 = '-';
    int harga2 = 0;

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
    }

    final int subtotal2 = qty2 * harga2; // 3 * 18000 = 54000

    print('\n--- Slot Belanja 2 Ditambahkan ---');
    print('Item     : [$pilihanKode2] $nama2 ($merk2)');
    print('Harga    : Rp $harga2');
    print('Kuantitas: $qty2');
    print('Subtotal : Rp $subtotal2');

    // ========================================================================
    // 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
    // ========================================================================
    // Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
    // batas minimum (range >= 100.000), sistem langsung memotong 5%.
    final int totalBelanjaKotor = subtotal1 + subtotal2; // 150000 + 54000 = 204000
    double persenDiskon = 0.0;

    if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
      persenDiskon = TARIF_DISKON_5;
    } else {
      persenDiskon = 0.0;
    }

    // [BARU 1c40 - Aturan 21] .round() pada double langsung membulatkan dan mengembalikan int (padanan static_cast<int>(round(...)) di C++)
    final int nominalDiskon = (totalBelanjaKotor * persenDiskon).round();
    final int totalSetelahDiskon = totalBelanjaKotor - nominalDiskon; // 204000 - 10200 = 193800

    // ========================================================================
    // 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (SWITCH-CASE)
    // ========================================================================
    // Mengapa pakai switch-case, bukan if-else? Karena opsi metode bayar
    // berupa pilihan angka pasti/diskrit (1 atau 2), mirip tombol mesin kasir.
    const int metodePembayaran = 2; // Simulasi pelanggan memilih metode 2 (QRIS)
    String namaMetode = '';
    int biayaAdmin = 0;

    switch (metodePembayaran) { // [BARU 1c40 - Aturan 21] Percabangan multi-arah berdasarkan nilai bulat diskrit
      case 1: // [BARU 1c40 - Aturan 21] Cabang opsi 1: pembayaran tunai bebas biaya layanan
        namaMetode = 'Tunai (Cash)';
        biayaAdmin = BIAYA_ADMIN_TUNAI;
        break; // [BARU 1c40 - Aturan 21] Penjaga eksplisit akhir cabang case (di Dart 3 sebenarnya anti fall-through otomatis)
      case 2:
        namaMetode = 'QRIS (Dompet Digital)';
        biayaAdmin = BIAYA_ADMIN_QRIS;
        break;
      default: // [BARU 1c40 - Aturan 21] Penangkap opsi tak dikenal (fallback aman)
        namaMetode = 'Metode Tidak Valid';
        biayaAdmin = 0;
        break;
    }

    // ========================================================================
    // 7. KALKULASI TOTAL TAGIHAN AKHIR (GRAND TOTAL) & UANG KEMBALIAN
    // ========================================================================
    final int totalTagihanAkhir = totalSetelahDiskon + biayaAdmin; // 193800 + 1000 = 194800
    const int uangBayar = 200000; // Simulasi uang diterima dari pelanggan
    final int uangKembalian = uangBayar - totalTagihanAkhir; // 200000 - 194800 = 5200

    // ========================================================================
    // 8. CETAK STRUK BELANJA LENGKAP & FOOTER IDENTITAS (ATURAN 12)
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
    print('TOTAL BELANJA KOTOR       : Rp $totalBelanjaKotor');
    print('POTONGAN DISKON (${(persenDiskon * 100).round()}%)      : -Rp $nominalDiskon');
    print('TOTAL SETELAH DISKON      : Rp $totalSetelahDiskon');
    print('METODE PEMBAYARAN         : $namaMetode');
    print('BIAYA LAYANAN / ADMIN     : +Rp $biayaAdmin');
    print('----------------------------------------------------------------------');
    print('TOTAL TAGIHAN AKHIR       : Rp $totalTagihanAkhir');
    print('UANG DITERIMA             : Rp $uangBayar');
    print('UANG KEMBALIAN            : Rp $uangKembalian');
    print('======================================================================');
    print('Terima kasih telah berbelanja di Warung Makmur Jaya!');
    print('======================================================================');
    print('[VERIFIKASI TUGAS MAHASISWA]');
    print('Program diselesaikan oleh : $namaMahasiswa');
    print('NPM                       : $npmMahasiswa');
    print('Kelas                     : $kelasMahasiswa');
    print('Versi Program             : $versiProgram');
    print('Pengembang Baseline       : $namaPengembang');
    print('======================================================================');
  } catch (err) {
    // Penanganan galat fatal agar proses keluar dengan exit code 1 (padanan `return 1;` di C++)
    stderr.writeln('Terjadi kesalahan fatal saat menjalankan program: $err');
    exit(1);
  }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi identitas Aturan 12 & konstanta tarif bisnis
      ├──> Inisialisasi matriks 2D List<List<String>> & List<List<int>>
      ├──> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
      ├──> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
      ├──> [Slot 1] Cocokkan B001 -> qty1=2 x 75000 = subtotal1 (150000)
      ├──> [Slot 2] Cocokkan B002 -> qty2=3 x 18000 = subtotal2 (54000)
      ├──> Akumulasi totalBelanjaKotor = 204000
      ├──> [if-else] Cek >= 100000 -> persenDiskon = 0.05 -> nominalDiskon = 10200
      ├──> totalSetelahDiskon = 193800
      ├──> [switch-case] Metode 2 (QRIS) -> biayaAdmin = 1000
      ├──> totalTagihanAkhir = 194800 -> uangKembalian = 200000 - 194800 = 5200
      ├──> Cetak Struk Belanja & Footer Verifikasi Identitas
      └──> Selesai normal (exit code 0) / catch error -> exit(1) -> [Selesai]

 2. DEEP-DIVE PUSTAKA & KONSEP BARU (ATURAN 21):
    a) Pustaka `dart:io` & `exit(1)`:
       - Kepanjangan: Dart Input/Output Library.
       - Cara kerja di runtime: Menyediakan akses ke stream sistem operasi
         (`stdin`, `stdout`, `stderr`) dan kontrol proses lewat `exit(code)`.
         Pada kondisi normal, `main()` selesai tanpa `exit()` sehingga OS
         menerima kode status `0`. Jika terjadi exception fatal di blok `try`,
         blok `catch` menulis pesan ke `stderr` lalu memanggil `exit(1)` agar
         skrip/otomasi pemanggil tahu eksekusi gagal.
    b) Pembulatan `.round()` di Dart vs `round()` + `static_cast<int>` di C++:
       - Perkalian `int * double` di Dart menghasilkan `double` (IEEE 754).
       - Karena representasi biner floating-point bisa menghasilkan nilai seperti
         `10199.9999998`, jangan memakai `.toInt()` (yang memotong desimal ke
         bawah / *truncation* menjadi `10199`!). Method `.round()` langsung
         membulatkan ke bilangan bulat terdekat sekaligus mengembalikan tipe `int`.
    c) `switch-case` di Dart 3:
       - Tidak seperti C++ yang membolehkan *fall-through* tidak sengaja jika
         lupa `break;`, Dart 3 otomatis mengakhiri setiap blok `case` yang berisi
         perintah. Menulis `break;` tetap sah dan sangat baik untuk menjaga
         keselarasan mental saat berpindah dari C++ ke Dart.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Output Terminal : `print(...)` di Dart setara `cout << ... << endl;` di C++.
    - Interpolasi     : `'$nama'` dan `'${barangString[0][1]}'` menggantikan
                        rangkaian operator `<<` milik `cout` di C++.
    - Pembagian Bulat : Di Dart, `/` SELALU menghasilkan `double` (`5 / 100`
                        bernilai `0.05`!), sedangkan pembagian bulat memakai `~/`.
                        Di C++, `5 / 100` menghasilkan `0` (integer division).

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Memakai `.toInt()` atau `~/` untuk mengonversi hasil perkalian diskon:
      `.toInt()` membuang angka di belakang koma (truncate), sehingga hasil
      floating-point `10199.9999999` bisa meleset 1 rupiah menjadi `10199`.
      Selalu gunakan `.round()` untuk nominal uang rupiah.
    - Lupa kurung kurawal `{}` saat interpolasi elemen matriks:
      Menulis `'$barangString[0][0]'` akan mencetak seluruh isi list diikuti
      teks `'[0][0]'`. Untuk indeks atau ekspresi, wajib tulis `'${barangString[0][0]}'`.
    - Lupa mengganti placeholder `namaMahasiswa`, `npmMahasiswa`, dan
      `kelasMahasiswa` saat mengumpulkan tugas, atau lupa memasukkan `biayaAdmin`
      ke dalam `totalTagihanAkhir`.
 ============================================================================
*/
