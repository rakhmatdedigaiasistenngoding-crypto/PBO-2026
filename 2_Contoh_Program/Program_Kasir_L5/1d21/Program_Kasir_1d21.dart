/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi Dart
 * Bahasa       : Dart (Dart SDK 3.13)
 * Target UI    : Flutter (Aplikasi Cross-Platform Mobile, Web, & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d21:
 * Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
 * kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
 * 1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
 *    biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
 * 2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
 *    'while (lanjutBelanja != 1 && lanjutBelanja != 0)' untuk menolak angka
 *    selain 1 dan 0 secara berulang hingga valid.
 * 3. Mempertahankan validasi kuantitas positif ('while (qtyInput <= 0)') dan
 *    validasi pembayaran kurang ('while (uangBayar < totalTagihanAkhir)').
 * 4. Menjaga keamanan aliran input ('stdin.readLineSync()') terhadap input
 *    non-numerik dan kondisi End-Of-File (EOF) dengan exit(1).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - EFFECTIVE DART GOOGLE):
 * - Variabel, parameter, fungsi, & konstanta : lowerCamelCase (contoh:
 *   lanjutBelanja, nomorPilihan, jumlahMaster, maxKeranjang, bacaAngka).
 *   Catatan: Berbeda dengan C++ yang memakai UPPER_SNAKE_CASE untuk konstanta,
 *   Effective Dart resmi dari Google mewajibkan lowerCamelCase juga untuk const.
 * - Nama Class/Enum (mulai Versi 3a)          : UpperCamelCase / PascalCase
 *   (belum dipakai di versi ini karena masih prosedural).
 * - Keselarasan Aturan 12 (Watermarking)      : Variabel identitas template
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *   menggunakan lowerCamelCase agar seragam sebagai slot biodata lintas 9
 *   bahasa sekaligus 100% patuh pada aturan Effective Dart.
 *
 * CATATAN PARADIGMA & KOMPARASI C++ (ATURAN 2 & 13):
 * - Program ini masih menggunakan paradigma PROSEDURAL / MODULAR (BELUM
 *   memakai Class atau Object OOP!). Data disimpan dalam List paralel, bukan
 *   atribut di dalam class, dan helper seperti bacaAngka() adalah fungsi
 *   top-level independen, bukan method milik objek.
 * - Perbandingan sintaks dengan C++ (baseline):
 *   1. Di Dart, cukup tulis top-level `void main()` langsung seperti C++
 *      (tidak perlu pembungkus class wajib seperti di Java).
 *   2. `stdout.write()` / `stdout.writeln()` di Dart adalah padanan dari
 *      `cout <<` di C++, sedangkan `stdin.readLineSync()` menggantikan `cin >>`.
 *   3. Dart bersifat statically typed dan null-safe (`int?` bisa bernilai
 *      null, `int` tidak boleh null), sedangkan C++ memakai pointer/reference
 *      dan `cin.fail()` untuk mendeteksi gagal baca.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
 *   (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
 */

import 'dart:io'; // Aturan 21: Pustaka I/O standar Dart untuk stdin, stdout, dan exit()

/// Status hasil pembacaan angka dari terminal agar EOF dibedakan dari input salah.
/// Karena belum memakai Class OOP, kita kembalikan Map sederhana atau record Dart 3.
/// Di Dart 3, Record `({bool ok, bool eof, int value})` adalah tipe nilai ringan non-class!
({bool ok, bool eof, int value}) bacaAngka() {
  // Baca satu baris teks dari terminal; bernilai null jika stream input berakhir (EOF)
  final String? barisInput = stdin.readLineSync();
  if (barisInput == null) {
    return (ok: false, eof: true, value: 0);
  }

  // int.tryParse mengembalikan null jika teks bukan bilangan bulat murni (anti-crash)
  final int? angka = int.tryParse(barisInput.trim());
  if (angka == null) {
    return (ok: false, eof: false, value: 0);
  }
  return (ok: true, eof: false, value: angka);
}

/// Prosedur modular untuk mencetak header identitas sesuai Aturan 12.
void cetakHeaderIdentitas(
  String versiProgram,
  String namaPengembang,
  String kelasMahasiswa,
  String npmMahasiswa,
  String namaMahasiswa,
) {
  stdout.writeln('======================================================================');
  stdout.writeln('WARUNG MAKMUR JAYA - SISTEM KASIR ($versiProgram)');
  stdout.writeln('Praktikum Pemrograman Berorientasi Objek 2026/2027');
  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln('PENGEMBANG      : $namaPengembang');
  stdout.writeln('KELAS           : $kelasMahasiswa');
  stdout.writeln('NPM             : $npmMahasiswa');
  stdout.writeln('NAMA MAHASISWA  : $namaMahasiswa');
  stdout.writeln('======================================================================');
  stdout.writeln();
}

/// Prosedur modular untuk menampilkan etalase produk menggunakan perulangan for.
void cetakEtalaseProduk(
  int jumlahMaster,
  List<List<String>> katalogBarang,
  List<int> hargaBarang,
) {
  stdout.writeln('DAFTAR PRODUK PILIHAN DI ETALASE:');
  stdout.writeln('----------------------------------------------------------------------');
  // padRight() pada String di Dart adalah padanan dari left << setw(n) di C++
  stdout.writeln(
    '${'No'.padRight(4)}'
    '${'Kode'.padRight(8)}'
    '${'Nama Produk'.padRight(24)}'
    '${'Kategori'.padRight(14)}'
    'Harga Satuan',
  );
  stdout.writeln('----------------------------------------------------------------------');

  for (int i = 0; i < jumlahMaster; i++) {
    stdout.writeln(
      '${(i + 1).toString().padRight(4)}'
      '${katalogBarang[i][0].padRight(8)}'
      '${katalogBarang[i][1].padRight(24)}'
      '${katalogBarang[i][2].padRight(14)}'
      'Rp ${hargaBarang[i]}',
    );
  }

  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln('[Info]: $jumlahMaster Produk berhasil dimuat ke etalase secara otomatis.');
  stdout.writeln();
}

/// Prosedur modular untuk mencetak struk belanja dan ringkasan pembayaran.
void cetakStrukBelanja(
  String namaPengembang,
  int jumlahItemTerpilih,
  List<List<String>> katalogBarang,
  List<int> hargaBarang,
  List<int> keranjangPilihan,
  List<int> keranjangQty,
  List<int> subtotalItem,
  int totalBelanjaKotor,
  int diskonBelanja,
  int totalTagihanAkhir,
  int uangBayar,
  int uangKembalian,
) {
  stdout.writeln('======================================================================');
  stdout.writeln('                     STRUK PEMBELIAN KONSUMEN');
  stdout.writeln('                       WARUNG MAKMUR JAYA');
  stdout.writeln('                    Kasir : $namaPengembang');
  stdout.writeln('======================================================================');
  stdout.writeln(
    '${'No'.padRight(4)}'
    '${'Nama Produk'.padRight(24)}'
    '${'Harga Satuan'.padRight(16)}'
    '${'Qty'.padRight(6)}'
    'Subtotal',
  );
  stdout.writeln('----------------------------------------------------------------------');

  for (int j = 0; j < jumlahItemTerpilih; j++) {
    final int idx = keranjangPilihan[j];
    stdout.writeln(
      '${(j + 1).toString().padRight(4)}'
      '${katalogBarang[idx][1].padRight(24)}'
      'Rp ${hargaBarang[idx].toString().padRight(13)}'
      '${keranjangQty[j].toString().padRight(6)}'
      'Rp ${subtotalItem[j]}',
    );
  }

  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln('${'Total Belanja Kotor'.padRight(28)}: Rp $totalBelanjaKotor');
  stdout.writeln('${'Diskon Belanja (5%)'.padRight(28)}: Rp $diskonBelanja');
  stdout.writeln('${'Total Tagihan Akhir'.padRight(28)}: Rp $totalTagihanAkhir');
  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln('${'Uang Tunai Diserahkan'.padRight(28)}: Rp $uangBayar');
  stdout.writeln('${'Uang Kembalian'.padRight(28)}: Rp $uangKembalian');
  stdout.writeln('======================================================================');
  stdout.writeln();
}

/// Prosedur modular untuk mencetak footer identitas wajib (Aturan 12).
void cetakFooterIdentitas(
  String versiProgram,
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
) {
  stdout.writeln('======================================================================');
  stdout.writeln('PROGRAM TRANSAKSI SELESAI ($versiProgram)');
  stdout.writeln('Data transaksi ini divalidasi dan dioperasikan oleh:');
  stdout.writeln('Pengembang : $namaPengembang');
  stdout.writeln('Mahasiswa  : $namaMahasiswa ($npmMahasiswa) - Kelas $kelasMahasiswa');
  stdout.writeln('======================================================================');
}

void main() {
  // ========================================================================
  // 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
  // ========================================================================
  const String namaPengembang = 'Rakhmat Dedi G';
  const String namaMahasiswa = 'Budi Santoso';
  const String npmMahasiswa = '22081010099';
  const String kelasMahasiswa = 'IF-26-PBO';
  const String versiProgram = 'Versi 1d21';

  // ========================================================================
  // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
  // ========================================================================
  // Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
  const int jumlahMaster = 4;

  // Matriks 2D List<List<String>> [Kode SKU, Nama Produk, Kategori]
  final List<List<String>> katalogBarang = [
    ['BRG06', 'Kopi Bubuk Mantap', 'Minuman'],       // No. 6 (Genap)
    ['BRG17', 'Kecap Manis Kental', 'Bumbu Dapur'],  // No. 17 (Ganjil)
    ['BRG04', 'Telur Ayam Negeri', 'Sembako'],       // No. 4 (Genap)
    ['BRG09', 'Mie Instan Kari Ayam', 'Makanan'],    // No. 9 (Ganjil)
  ];

  // List 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan katalogBarang
  final List<int> hargaBarang = [
    11000, // Harga BRG06 - Kopi Bubuk Mantap
    11500, // Harga BRG17 - Kecap Manis Kental
    28000, // Harga BRG04 - Telur Ayam Negeri
    3500,  // Harga BRG09 - Mie Instan Kari Ayam
  ];

  // ========================================================================
  // 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
  // ========================================================================
  cetakHeaderIdentitas(
    versiProgram,
    namaPengembang,
    kelasMahasiswa,
    npmMahasiswa,
    namaMahasiswa,
  );

  // ========================================================================
  // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
  // ========================================================================
  cetakEtalaseProduk(jumlahMaster, katalogBarang, hargaBarang);

  // ========================================================================
  // 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
  // ========================================================================
  // List ukuran tetap (List.filled) sebagai padanan array statis C++ [MAX_KERANJANG]
  const int maxKeranjang = 10;
  final List<int> keranjangPilihan = List<int>.filled(maxKeranjang, 0);
  final List<int> keranjangQty = List<int>.filled(maxKeranjang, 0);
  final List<int> subtotalItem = List<int>.filled(maxKeranjang, 0);

  int jumlahItemTerpilih = 0;
  int lanjutBelanja = 1; // Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

  stdout.writeln('--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---');
  while (lanjutBelanja == 1 && jumlahItemTerpilih < maxKeranjang) {
    stdout.write('Pilih Nomor Barang di Etalase (1-$jumlahMaster) : ');
    final ({bool ok, bool eof, int value}) hasilPilihan = bacaAngka();

    if (!hasilPilihan.ok) {
      if (hasilPilihan.eof) {
        stdout.writeln('\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai.');
        exit(1); // Aturan: hentikan program dengan exit code 1 pada kegagalan fatal EOF
      }
      stdout.writeln('[Peringatan]: Pilihan nomor barang harus berupa angka!\n');
    } else if (hasilPilihan.value >= 1 && hasilPilihan.value <= jumlahMaster) {
      final int idx = hasilPilihan.value - 1;

      // Validasi kuantitas positif via 'while' loop: tolak 0 atau angka minus
      int qtyInput = 0;
      while (qtyInput <= 0) {
        stdout.write('Jumlah Beli ${katalogBarang[idx][1]} : ');
        final ({bool ok, bool eof, int value}) hasilQty = bacaAngka();
        if (!hasilQty.ok) {
          if (hasilQty.eof) {
            stdout.writeln('\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas.');
            exit(1);
          }
          qtyInput = 0;
          stdout.writeln('[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!');
        } else if (hasilQty.value <= 0) {
          qtyInput = hasilQty.value;
          stdout.writeln('[Peringatan]: Kuantitas harus minimal 1!');
        } else {
          qtyInput = hasilQty.value;
        }
      }

      // Simpan pilihan barang & kuantitas yang valid ke keranjang statis
      keranjangPilihan[jumlahItemTerpilih] = idx;
      keranjangQty[jumlahItemTerpilih] = qtyInput;
      jumlahItemTerpilih++;

      // Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
      if (jumlahItemTerpilih < maxKeranjang) {
        stdout.write('Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ');
        final ({bool ok, bool eof, int value}) hasilMenu = bacaAngka();
        if (!hasilMenu.ok) {
          if (hasilMenu.eof) {
            stdout.writeln('\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu.');
            exit(1);
          }
          lanjutBelanja = -1; // Paksa masuk Menu Guarding agar user mengulang input
        } else {
          lanjutBelanja = hasilMenu.value;
        }

        // Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
        while (lanjutBelanja != 1 && lanjutBelanja != 0) {
          stdout.write('[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ');
          final ({bool ok, bool eof, int value}) hasilGuard = bacaAngka();
          if (!hasilGuard.ok) {
            if (hasilGuard.eof) {
              stdout.writeln('\n[Peringatan]: Input berakhir (EOF) pada validasi menu.');
              exit(1);
            }
            lanjutBelanja = -1;
          } else {
            lanjutBelanja = hasilGuard.value;
          }
        }
        stdout.writeln();
      } else {
        stdout.writeln('[Info]: Batas maksimum buffer keranjang ($maxKeranjang item) telah tercapai!');
        lanjutBelanja = 0;
        stdout.writeln();
      }
    } else {
      stdout.writeln('[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n');
    }
  }

  stdout.writeln('[Info]: Pengisian keranjang belanja selesai. Total $jumlahItemTerpilih jenis barang dipilih.');
  stdout.writeln();

  // ========================================================================
  // 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
  // ========================================================================
  const int batasDiskon = 100000;
  const int persenDiskon = 5;

  int totalBelanjaKotor = 0;
  for (int j = 0; j < jumlahItemTerpilih; j++) {
    final int idx = keranjangPilihan[j];
    subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
    totalBelanjaKotor += subtotalItem[j];
  }

  int diskonBelanja = 0;
  if (totalBelanjaKotor >= batasDiskon) {
    // Operator '~/' di Dart melakukan pembagian integer (sama seperti '/' int di C++)
    diskonBelanja = (totalBelanjaKotor * persenDiskon) ~/ 100;
  }
  final int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

  // ========================================================================
  // 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
  // ========================================================================
  stdout.writeln('======================================================================');
  stdout.writeln('Total Tagihan Kotor   : Rp $totalBelanjaKotor');
  stdout.writeln('Potongan Diskon (5%)  : Rp $diskonBelanja');
  stdout.writeln('Total Tagihan Akhir   : Rp $totalTagihanAkhir');
  stdout.writeln('======================================================================');

  int uangBayar = -1;
  stdout.write('Masukkan Uang Tunai   : Rp ');
  while (true) {
    final ({bool ok, bool eof, int value}) hasilBayar = bacaAngka();
    if (hasilBayar.ok) {
      uangBayar = hasilBayar.value;
      break;
    }
    if (hasilBayar.eof) {
      stdout.writeln('\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran.');
      exit(1);
    }
    stdout.write('[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp ');
  }

  // Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
  while (uangBayar < totalTagihanAkhir) {
    final int uangKurang = totalTagihanAkhir - uangBayar;
    stdout.writeln('[Peringatan]: Uang pembayaran kurang Rp $uangKurang! Total tagihan: Rp $totalTagihanAkhir');
    stdout.write('Silakan masukkan nominal uang yang mencukupi: Rp ');
    final ({bool ok, bool eof, int value}) hasilLunas = bacaAngka();
    if (!hasilLunas.ok) {
      if (hasilLunas.eof) {
        stdout.writeln('\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran.');
        exit(1);
      }
      uangBayar = 0; // Reset ke 0 agar loop kurang bayar meminta nominal valid
      stdout.writeln('[Peringatan]: Nominal harus berupa angka bulat!');
    } else {
      uangBayar = hasilLunas.value;
    }
  }

  final int uangKembalian = uangBayar - totalTagihanAkhir;
  stdout.writeln();

  // ========================================================================
  // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
  // ========================================================================
  cetakStrukBelanja(
    namaPengembang,
    jumlahItemTerpilih,
    katalogBarang,
    hargaBarang,
    keranjangPilihan,
    keranjangQty,
    subtotalItem,
    totalBelanjaKotor,
    diskonBelanja,
    totalTagihanAkhir,
    uangBayar,
    uangKembalian,
  );

  // ========================================================================
  // 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
  // ========================================================================
  cetakFooterIdentitas(
    versiProgram,
    namaPengembang,
    namaMahasiswa,
    npmMahasiswa,
    kelasMahasiswa,
  );
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Identitas & 4 Data Master] -> [cetakHeaderIdentitas()]
 *    -> [cetakEtalaseProduk() via 'for']
 *    -> [Loop Keranjang: while (lanjutBelanja == 1 && jumlahItemTerpilih < maxKeranjang)]
 *         |-> [bacaAngka() Nomor Barang 1-4 + Guard Non-Numerik / EOF -> exit(1)]
 *         |-> [Validasi Kuantitas: while (qtyInput <= 0)]
 *         |-> [Simpan ke List Keranjang (keranjangPilihan, keranjangQty)]
 *         |-> [Fast-Key 1/0 + Menu Guarding: while (lanjutBelanja != 1 && lanjutBelanja != 0)]
 *    -> [Kalkulasi Subtotal, Total Kotor, & Diskon 5% via '~/']
 *    -> [Validasi Kurang Bayar: while (uangBayar < totalTagihanAkhir)]
 *    -> [cetakStrukBelanja() via 'for'] -> [cetakFooterIdentitas()] -> [Selesai]
 *
 * 2. CATATAN TEKNIS & PERBANDINGAN MENDALAM DENGAN C++:
 *    - Pembagian Integer (`~/` vs `/`): Di C++, membagi dua `int` memakai `/`
 *      otomatis menghasilkan bilangan bulat (truncating division). Di Dart,
 *      operator `/` SELALU menghasilkan `double`! Oleh karena itu, kita wajib
 *      memakai operator `~/` (truncating integer division) agar diskon 5%
 *      presisi dan identik dengan C++.
 *    - Null Safety (`String?` & `int?`): Dart melarang variabel non-nullable
 *      menyimpan `null`. `stdin.readLineSync()` dan `int.tryParse()` bertipe
 *      nullable sehingga kita aman menangani EOF (`null`) maupun input teks
 *      salah tanpa `try-catch` atau `cin.clear()`.
 *    - Record Dart 3 (`({bool ok, bool eof, int value})`): Fitur modern Dart 3
 *      ini memungkinkan fungsi mengembalikan banyak nilai sekaligus tanpa harus
 *      membuat `class` atau parameter referensi (`int&`) seperti di C++.
 *    - String Interpolation (`$var` & `${expr}`): Menggantikan rantai `<<` di
 *      `cout` C++, membuat format kolom `padRight()` lebih ringkas dibaca.
 *
 * 3. DEEP-DIVE PUSTAKA & FITUR YANG DIGUNAKAN (ATURAN 21):
 *    - `dart:io`: Pustaka inti sistem operasi milik Dart (tidak tersedia di
 *      web browser, khusus VM/CLI/Desktop). Menyediakan objek `stdin`,
 *      `stdout` (keduanya terhubung ke stream OS), serta fungsi `exit(code)`
 *      untuk langsung mengembalikan status kode ke shell/terminal.
 *    - `List.filled(maxKeranjang, 0)`: Mengalokasikan List berukuran tetap
 *      sejak awal (mirip array statis `int arr[10]` di C++) sehingga aman
 *      diakses via indeks tanpa menambah elemen melebihi kapasitas buffer.
 *    - `String.padRight(width)`: Mengembalikan salinan string baru yang
 *      ditambah spasi di kanan hingga panjangnya `width` (tidak bersifat
 *      sticky seperti manipulator `left << setw()` pada `cout` C++).
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai `/` alih-alih `~/` saat menghitung diskon di Dart: akan memicu
 *      compile error karena hasil `double` tidak bisa langsung disimpan ke
 *      variabel bertipe `int`.
 *    - Memakai `int.parse()` tanpa `tryParse()`: jika user mengetik huruf,
 *      `int.parse()` langsung melempar `FormatException` dan menghentikan
 *      program secara tidak ramah.
 *    - Jebakan De Morgan pada Menu Guarding: menulis `!= 1 || != 0` selalu
 *      bernilai `true` dan menciptakan infinite loop. Wajib pakai `&&`.
 *    - Lupa menangani `stdin.readLineSync() == null` (EOF): saat input pipa
 *      berakhir mendadak, program bisa gagal dengan null-check error jika
 *      langsung memanggil `.trim()`.
 * ============================================================================
 */
