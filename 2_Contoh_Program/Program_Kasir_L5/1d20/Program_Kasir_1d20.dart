/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi Dart
 * Bahasa       : Dart (Bahasa Resmi Framework Flutter Multiplatform)
 * Target UI    : Flutter (Aplikasi Mobile Android/iOS, Web, & Desktop POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
 * terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
 * EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
 * 1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
 *    kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
 * 2. Validasi kuantitas pembelian ('while (qtyInput <= 0)') agar kasir tidak
 *    lolos menginput angka nol atau negatif.
 * 3. Validasi pembayaran tunai bertingkat ('while (uangBayar < totalTagihanAkhir)')
 *    untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
 * 4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
 * 5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.
 *
 * JEMBATAN PEMAHAMAN C++ KE DART (KOMPARASI SINTAKS - ATURAN 13):
 * 1. Struktur Entry Point 'void main()':
 *    Sama seperti C++ ('int main()'), Dart mengizinkan fungsi 'main()' ditulis
 *    langsung di tingkat atas file (top-level) tanpa membungkusnya ke dalam
 *    sebuah Class. Ini membuktikan bahwa paradigma Versi 1d20 masih murni
 *    PROSEDURAL, belum masuk ke Object-Oriented Programming (OOP).
 * 2. Output Konsol ('stdout.write' / 'print' vs 'cout <<'):
 *    Di C++, pencetakan teks memakai 'cout << ... << endl;'. Di Dart,
 *    'print(...)' otomatis menambah baris baru (setara 'endl'), sedangkan
 *    'stdout.write(...)' mencetak tanpa newline sehingga kursor input tetap
 *    berada di baris yang sama saat meminta input user.
 * 3. Input Terminal & Pemulihan Error ('stdin.readLineSync' vs 'cin >>'):
 *    Di C++, jika user mengetik huruf pada 'cin >> int', stream rusak dan butuh
 *    'cin.clear()' + 'cin.ignore()'. Di Dart, 'stdin.readLineSync()' membaca
 *    satu baris sebagai 'String?' (nullable), lalu 'int.tryParse()' menguji
 *    konversi angka secara aman dan mengembalikan 'null' jika input bukan angka
 *    tanpa merusak stream input.
 * 4. Format Kolom Tabel ('padRight' vs 'setw' + 'left'):
 *    Alih-alih memakai '#include <iomanip>' ('left << setw(25)'), Dart cukup
 *    memanggil method bawaan String '.padRight(25)' untuk meratakan kolom kiri.
 *
 * Naming Conventions (EFFECTIVE DART GUIDELINES - ATURAN 4.3 & KOMPROMI ATURAN 12):
 * - Berdasarkan pedoman resmi Effective Dart dari Google:
 *   1. Variabel lokal, parameter, fungsi, dan bahkan konstanta ('const') pada
 *      Dart direkomendasikan memakai 'lowerCamelCase' (contoh: 'jumlahBarang',
 *      'maxKeranjang', 'totalBelanjaKotor', 'uangBayar').
 *   2. Nama Class/Enum (yang baru akan dipakai di Versi 3a) memakai 'UpperCamelCase'.
 *   3. Nama file sumber Dart mengikuti 'snake_case' pada proyek produksi, namun
 *      di modul praktikum ini mengikuti konvensi penamaan versi kasus proyek.
 * - Kompromi Aturan 12: Variabel identitas template ('namaPengembang',
 *   'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa', 'versiProgram') memakai
 *   'const String' dengan gaya 'lowerCamelCase', selaras sekaligus dengan
 *   Effective Dart dan kontrak template lintas 9 bahasa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
 * - Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
 *   BRG01, BRG14) dalam urutan non-sekuensial.
 * - Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya secara mandiri pada tugas praktikum.
 * - Paradigma masih PROSEDURAL murni di dalam 'main()' (BELUM memakai Class OOP).
 * ============================================================================
 */

// Baru / inti I/O CLI: 'dart:io' menyediakan stdin, stdout, dan fungsi exit()
import 'dart:io';

void main() {
  // ==========================================================================
  // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
  // ==========================================================================
  // 'const' di Dart membekukan nilai sejak waktu kompilasi (compile-time constant)
  const String namaPengembang = 'Rakhmat Dedi G';
  const String namaMahasiswa = 'Budi Santoso';
  const String npmMahasiswa = '22081010099';
  const String kelasMahasiswa = 'IF-26-PBO';
  const String versiProgram = 'Versi 1d20';

  // ==========================================================================
  // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
  // ==========================================================================
  // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
  // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
  const int jumlahBarang = 4;

  // Matriks List 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
  final List<List<String>> katalogBarang = <List<String>>[
    <String>['BRG03', 'Minyak Goreng Sawit', 'Sembako'],
    <String>['BRG08', 'Susu Kental Manis', 'Minuman'],
    <String>['BRG01', 'Beras Ramos', 'Sembako'],
    <String>['BRG14', 'Deterjen Bubuk Bersih', 'Rumah Tangga'],
  ];

  // List 1D paralel untuk harga satuan barang (dalam Rupiah)
  final List<int> hargaBarang = <int>[
    35000, // Harga BRG03 - Minyak Goreng Sawit
    12500, // Harga BRG08 - Susu Kental Manis
    75000, // Harga BRG01 - Beras Ramos
    19500, // Harga BRG14 - Deterjen Bubuk Bersih
  ];

  // ==========================================================================
  // 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
  // ==========================================================================
  print('======================================================================');
  print('WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram');
  print('Praktikum Pemrograman Berorientasi Objek 2026/2027');
  print('----------------------------------------------------------------------');
  print('Pengembang : $namaPengembang');
  print('Kelas      : $kelasMahasiswa');
  print('NPM        : $npmMahasiswa');
  print('Nama       : $namaMahasiswa');
  print('======================================================================');
  print('');

  // ==========================================================================
  // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
  // ==========================================================================
  // 'for' tetap pas di sini karena jumlah barang etalase sudah pasti = 4.
  print('DAFTAR PRODUK PILIHAN DI ETALASE:');
  print('----------------------------------------------------------------------');
  print(
    '${'No'.padRight(4)}'
    '${'Kode'.padRight(8)}'
    '${'Nama Produk'.padRight(25)}'
    '${'Kategori'.padRight(15)}'
    'Harga Satuan',
  );
  print('----------------------------------------------------------------------');

  for (int i = 0; i < jumlahBarang; i++) {
    print(
      '${(i + 1).toString().padRight(4)}'
      '${katalogBarang[i][0].padRight(8)}'
      '${katalogBarang[i][1].padRight(25)}'
      '${katalogBarang[i][2].padRight(15)}'
      'Rp ${hargaBarang[i]}',
    );
  }
  print('----------------------------------------------------------------------');
  print('[Info]: $jumlahBarang Produk berhasil dimuat ke etalase secara otomatis.');
  print('');

  // ==========================================================================
  // 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
  // ==========================================================================
  // Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
  // kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
  const int maxKeranjang = 10;
  // List.filled menyiapkan buffer tetap 10 slot agar setara array statis C++
  final List<int> keranjangPilihan = List<int>.filled(maxKeranjang, 0);
  final List<int> keranjangQty = List<int>.filled(maxKeranjang, 0);
  final List<int> subtotalItem = List<int>.filled(maxKeranjang, 0);

  int jumlahItemTerpilih = 0;
  String tambahLagi = 'Y';

  print('--- INPUT TRANSAKSI KERANJANG BELANJA ---');
  while ((tambahLagi == 'Y' || tambahLagi == 'y') &&
      (jumlahItemTerpilih < maxKeranjang)) {
    // stdout.write mencetak prompt tanpa newline, agar input menempel di kanan ':'
    stdout.write('Pilih Nomor Barang di Etalase (1-$jumlahBarang) : ');
    // readLineSync() mengembalikan null saat aliran input mencapai EOF (pipeline/Ctrl+Z)
    final String? rawPilihan = stdin.readLineSync();
    if (rawPilihan == null) {
      print('\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.');
      break;
    }

    // int.tryParse() mengembalikan null jika user mengetik huruf, bebas crash!
    final int? parsedPilihan = int.tryParse(rawPilihan.trim());
    if (parsedPilihan == null) {
      print('[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.');
      continue;
    }

    final int nomorPilihan = parsedPilihan;

    // Cek apakah nomor barang berada pada rentang etalase yang sah
    if (nomorPilihan >= 1 && nomorPilihan <= jumlahBarang) {
      final int idx = nomorPilihan - 1; // Konversi 1-based user ke 0-based index

      // Validasi Kuantitas Positif via 'while' (Sanity Check)
      // Kondisi diuji di awal: selama qtyInput <= 0, kasir dikunci input ulang
      int qtyInput = 0;
      while (qtyInput <= 0) {
        stdout.write('Jumlah Beli ${katalogBarang[idx][1]} : ');
        final String? rawQty = stdin.readLineSync();
        if (rawQty == null) {
          print('\n[Info]: Input berakhir (EOF). Transaksi dihentikan.');
          exit(1); // Keluar dengan exit code 1 karena input terputus fatal di tengah transaksi
        }

        final int? parsedQty = int.tryParse(rawQty.trim());
        if (parsedQty == null) {
          qtyInput = 0;
          print('[Peringatan]: Kuantitas harus berupa angka bulat positif!');
          continue;
        }

        qtyInput = parsedQty;
        if (qtyInput <= 0) {
          print('[Peringatan]: Kuantitas harus minimal 1!');
        }
      }

      // Simpan transaksi item yang valid ke slot aktif keranjang
      keranjangPilihan[jumlahItemTerpilih] = idx;
      keranjangQty[jumlahItemTerpilih] = qtyInput;
      jumlahItemTerpilih++;

      // Tanya konfirmasi tambah barang jika kapasitas buffer masih tersedia
      if (jumlahItemTerpilih < maxKeranjang) {
        stdout.write('Tambah barang belanjaan lagi? (Y/T) : ');
        final String? rawLagi = stdin.readLineSync();
        if (rawLagi == null) {
          print('\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran.');
          tambahLagi = 'T';
        } else {
          final String trimmed = rawLagi.trim();
          tambahLagi = trimmed.isNotEmpty ? trimmed[0] : 'T';
        }
        print('');
      } else {
        print(
          '[Info]: Keranjang belanja telah mencapai batas maksimum '
          '($maxKeranjang item)!',
        );
        tambahLagi = 'T';
      }
    } else {
      print('[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.');
    }
  }

  // Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
  if (jumlahItemTerpilih == 0) {
    print('[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan.');
    print('======================================================================');
    print('PROGRAM TRANSAKSI SELESAI ($versiProgram)');
    print('Pengembang     : $namaPengembang');
    print('Kasir Bertugas : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa');
    print('======================================================================');
    return;
  }

  print(
    '[Info]: Pengisian keranjang belanja selesai. Total '
    '$jumlahItemTerpilih jenis barang dipilih.',
  );
  print('');

  // ==========================================================================
  // 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
  // ==========================================================================
  int totalBelanjaKotor = 0; // Accumulator untuk menjumlahkan seluruh subtotal
  for (int j = 0; j < jumlahItemTerpilih; j++) {
    final int idx = keranjangPilihan[j];
    subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
    totalBelanjaKotor += subtotalItem[j];
  }

  // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
  int diskonBelanja = 0;
  if (totalBelanjaKotor >= 100000) {
    diskonBelanja = (totalBelanjaKotor * 0.05 + 0.5).toInt();
  }
  final int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

  // ==========================================================================
  // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
  // ==========================================================================
  print('======================================================================');
  print('Total Tagihan Kotor   : Rp $totalBelanjaKotor');
  print('Potongan Diskon (5%)  : Rp $diskonBelanja');
  print('Total Tagihan Akhir   : Rp $totalTagihanAkhir');
  print('======================================================================');

  int uangBayar = 0;
  bool inputBayarValid = false;
  while (!inputBayarValid) {
    stdout.write('Masukkan Uang Tunai   : Rp ');
    final String? rawBayar = stdin.readLineSync();
    if (rawBayar == null) {
      print('\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.');
      exit(1);
    }

    final int? parsedBayar = int.tryParse(rawBayar.trim());
    if (parsedBayar != null) {
      uangBayar = parsedBayar;
      inputBayarValid = true;
    } else {
      print('[Peringatan]: Nominal uang tunai harus berupa angka!');
    }
  }

  // Selama uang tunai masih kurang dari total tagihan, tolak & tagih ulang
  while (uangBayar < totalTagihanAkhir) {
    final int kekurangan = totalTagihanAkhir - uangBayar;
    print(
      '[Peringatan]: Uang pembayaran kurang Rp $kekurangan! '
      'Total tagihan: Rp $totalTagihanAkhir.',
    );
    stdout.write('Silakan masukkan nominal uang yang mencukupi: Rp ');
    final String? rawBayarUlang = stdin.readLineSync();
    if (rawBayarUlang == null) {
      print('\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.');
      exit(1);
    }

    final int? parsedBayarUlang = int.tryParse(rawBayarUlang.trim());
    if (parsedBayarUlang == null) {
      uangBayar = 0;
      print('[Peringatan]: Nominal uang tunai harus berupa angka!');
    } else {
      uangBayar = parsedBayarUlang;
    }
  }

  final int uangKembalian = uangBayar - totalTagihanAkhir;
  print('');

  // ==========================================================================
  // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
  // ==========================================================================
  print('======================================================================');
  print('                     STRUK PEMBELIAN KONSUMEN');
  print('                       WARUNG MAKMUR JAYA');
  print('                    Kasir : $namaPengembang');
  print('======================================================================');
  print(
    '${'No'.padRight(4)}'
    '${'Nama Produk'.padRight(25)}'
    '${'Harga Satuan'.padRight(15)}'
    '${'Qty'.padRight(6)}'
    'Subtotal',
  );
  print('----------------------------------------------------------------------');

  for (int j = 0; j < jumlahItemTerpilih; j++) {
    final int idx = keranjangPilihan[j];
    print(
      '${(j + 1).toString().padRight(4)}'
      '${katalogBarang[idx][1].padRight(25)}'
      'Rp ${hargaBarang[idx].toString().padRight(12)}'
      '${keranjangQty[j].toString().padRight(6)}'
      'Rp ${subtotalItem[j]}',
    );
  }

  print('----------------------------------------------------------------------');
  print('${'Total Belanja Kotor'.padRight(29)}: Rp $totalBelanjaKotor');
  print('${'Diskon Belanja (5%)'.padRight(29)}: Rp $diskonBelanja');
  print('${'Total Tagihan Akhir'.padRight(29)}: Rp $totalTagihanAkhir');
  print('----------------------------------------------------------------------');
  print('${'Uang Tunai Diserahkan'.padRight(29)}: Rp $uangBayar');
  print('${'Uang Kembalian'.padRight(29)}: Rp $uangKembalian');
  print('======================================================================');
  print('');

  // ==========================================================================
  // 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
  // ==========================================================================
  print('======================================================================');
  print('PROGRAM TRANSAKSI SELESAI ($versiProgram)');
  print('Terima kasih telah berbelanja di Warung Makmur Jaya!');
  print('Pengembang     : $namaPengembang');
  print('Kasir Bertugas : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa');
  print('======================================================================');
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
 *    [Inisialisasi Identitas & 4 Master Produk]
 *      -> [Cetak Header & Etalase via 'for']
 *      -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
 *           |-- [Validasi Nomor Barang 1..4]
 *           '-- [Loop Validasi Kuantitas 'while (qtyInput <= 0)']
 *      -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
 *      -> [Loop Validasi Pembayaran 'while (uangBayar < totalTagihanAkhir)']
 *      -> [Cetak Struk Belanja via 'for' (sebanyak jumlahItemTerpilih)]
 *      -> [Cetak Footer Identitas & Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA, SOUND NULL SAFETY, & PEMBEDA DART VS C++ (ATURAN 21):
 *    - 'dart:io' ('stdin', 'stdout', 'exit'):
 *      Pustaka bawaan Dart VM untuk operasi I/O terminal/file/proses. Berbeda
 *      dengan C++ yang memisahkan '#include <iostream>' dan '#include <limits>',
 *      Dart menyatukan akses stream konsol di 'dart:io'. Fungsi 'exit(1)'
 *      langsung menghentikan VM dengan exit code 1 (setara 'return 1;' pada
 *      'int main()' C++) ketika terjadi kegagalan input fatal (EOF).
 *    - Sound Null Safety ('String?' vs 'String' & 'int.tryParse'):
 *      Di Dart 3, tipe 'String' dijamin tidak pernah bernilai 'null'. Karena
 *      'stdin.readLineSync()' dan 'int.tryParse()' bisa gagal (EOF atau input
 *      bukan angka), keduanya mengembalikan tipe nullable ('String?' dan 'int?').
 *      Kita wajib mengecek '== null' terlebih dahulu sebelum memakainya; jauh
 *      lebih aman dibanding pointer/buffer error 'cin.fail()' di C++.
 *    - Perbedaan Terminologi Prosedural vs PBO (Aturan 13):
 *      Pada Versi 1d20 ini, data masih berupa variabel/List berdiri sendiri
 *      ('katalogBarang', 'hargaBarang') dan seluruh logika berada di fungsi
 *      prosedural 'main()'. Nantinya di Versi 3a, variabel tersebut berubah
 *      istilah menjadi Field/Property dan fungsi menjadi Method di dalam Class.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memaksa operator bang '!' ('stdin.readLineSync()!') tanpa mengecek null:
 *      jika stream input mencapai EOF, program langsung crash dengan
 *      'Null check operator used on a null value'.
 *    - Memakai 'int.parse()' alih-alih 'int.tryParse()': saat kasir salah
 *      mengetik huruf, 'int.parse()' melempar 'FormatException' yang mematikan
 *      program, sedangkan 'int.tryParse()' mengembalikan 'null' agar loop
 *      'while' bisa meminta input ulang secara halus.
 *    - Menaruh titik koma setelah kondisi 'while (...) ;': membuat perulangan
 *      kosong yang menggantung selamanya tanpa menjalankan blok validasi.
 * ============================================================================
 */
