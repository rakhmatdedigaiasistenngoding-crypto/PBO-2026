/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi Dart
 * Bahasa       : Dart (SDK 3.13+ - Fondasi Cross-Platform Flutter)
 * Target UI    : Flutter Framework (Aplikasi POS Android, iOS, Web & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a21:
 * Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
 * pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
 * menggantikan ekspresi logika mentah yang panjang di dalam fungsi main():
 * 1. Pengenalan Fungsi Predikat ('bool'):
 *    Fungsi yang mengevaluasi kondisi tertentu dan hanya mengembalikan nilai
 *    kebenaran logika: 'true' (benar) atau 'false' (salah).
 * 2. Tiga Fungsi Predikat Baseline Dosen:
 *    a. isPilihanValid(int pilihan, int jumlahMaster) -> bool:
 *       Memastikan nomor produk berada di rentang etalase yang tersedia.
 *    b. isKuantitasValid(int kuantitas) -> bool:
 *       Memastikan jumlah pembelian minimal 1 unit.
 *    c. isUangKurang(int totalTagihan, int uangBayar) -> bool:
 *       Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
 * 3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
 *    - Prosedur dekoratif: cetakGarisPemisah, tampilkanHeaderProgram,
 *      tampilkanFooterProgram, tampilkanEtalase (5 kolom).
 *    - Fungsi kalkulasi & waktu: hitungSubtotal, hitungKembalian,
 *      dapatkanWaktuSistem ("16-11-2026 10:30:00").
 * 4. Arsitektur Multi-Session POS: Menggunakan perulangan 'do-while'
 *    untuk melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.
 *
 * 💡 JEMBATAN PEMAHAMAN C++ KE DART (ATURAN 13):
 * - Output Konsol: 'stdout.write()' dan 'stdout.writeln()' / 'print()' di Dart
 *   adalah padanan dari 'cout <<' dan 'endl' di C++, sedangkan 'stderr.writeln()'
 *   adalah padanan dari 'cerr <<' untuk melaporkan pesan error fatal.
 * - Tipe Data Logika: Sama persis seperti C++, Dart menggunakan kata kunci 'bool'
 *   untuk nilai kebenaran 'true' / 'false'.
 * - Paradigma Prosedural vs OOP: Sama seperti C++, file Dart tidak wajib
 *   membungkus kode dalam 'class'. Pada versi ini program BELUM memakai konsep
 *   Class OOP; seluruh subprogram di bawah adalah Prosedur/Fungsi independen,
 *   bukan Method milik objek.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh acuan dosen ini hanya menampilkan:
 * - Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
 *   non-sekuensial baru.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
 *   mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).
 *
 * ============================================================================
 * 💡 EDUKASI STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - Effective Dart)
 * ============================================================================
 * Berdasarkan Google Effective Dart Style Guide:
 * 1. Fungsi, prosedur, variabel lokal, parameter formal, dan konstanta di Dart
 *    direkomendasikan memakai 'lowerCamelCase' (contoh: isPilihanValid,
 *    jumlahMaster, totalTagihanBersih).
 * 2. Khusus fungsi predikat diawali auxiliary verb seperti 'is...', 'has...',
 *    atau 'can...' agar terbaca seperti kalimat tanya saat dipanggil di 'if'.
 * 3. Pada kode baseline ini, konstanta 'jumlahMaster' / 'JUMLAH_MASTER' juga
 *    dijelaskan: di Effective Dart konstanta lazim memakai 'lowerCamelCase',
 *    namun pada lintas-bahasa (C++/Java) sering ditulis 'UPPER_SNAKE_CASE'.
 *    Variabel template identitas Aturan 12 ('namaPengembang', 'namaMahasiswa',
 *    'npmMahasiswa', 'kelasMahasiswa', 'versiProgram') tetap memakai
 *    'camelCase' agar konsisten dengan kontrak lintas bahasa.
 * ============================================================================
 */

import 'dart:io'; // Pustaka I/O sistem Dart untuk stdin, stdout, stderr, dan exit()

// ============================================================================
// DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
// ============================================================================

/// Predikat 1: isPilihanValid
/// Mengecek apakah nomor menu produk masuk rentang 1..jumlahMaster.
/// Mengembalikan true jika valid, false jika di luar jangkauan etalase.
bool isPilihanValid(int pilihan, int jumlahMaster) {
  // Mengembalikan hasil evaluasi logika secara langsung (ringkas & ekspresif)
  return pilihan >= 1 && pilihan <= jumlahMaster;
}

/// Predikat 2: isKuantitasValid
/// Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
/// Mengembalikan true jika kuantitas > 0, false jika 0 atau negatif.
bool isKuantitasValid(int kuantitas) {
  return kuantitas > 0;
}

/// Predikat 3: isUangKurang
/// Mengecek apakah nominal uang tunai pelanggan masih di bawah total tagihan.
/// Mengembalikan true jika uangBayar < totalTagihan (belum lunas).
bool isUangKurang(int totalTagihan, int uangBayar) {
  return uangBayar < totalTagihan;
}

// ============================================================================
// DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN ('void')
// ============================================================================

/// Prosedur 1: cetakGarisPemisah
/// Mencetak garis pembatas visual konsol sesuai karakter dan panjang yang diminta.
/// Menggunakan optional positional parameters ala Dart (mirip default arg di C++).
void cetakGarisPemisah([String karakter = '=', int panjang = 65]) {
  // String * n di Dart mengulang karakter sebanyak n kali tanpa loop manual!
  stdout.writeln(karakter * panjang);
}

/// Prosedur 2: tampilkanHeaderProgram
/// Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
void tampilkanHeaderProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  cetakGarisPemisah('=', 65);
  stdout.writeln('             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)');
  stdout.writeln('  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding');
  cetakGarisPemisah('=', 65);
  stdout.writeln('Pengembang : $namaPengembang');
  stdout.writeln('Mahasiswa  : $namaMahasiswa (NPM: $npmMahasiswa)');
  stdout.writeln('Kelas      : $kelasMahasiswa');
  stdout.writeln('Versi      : $versiProgram (Baseline Prosedural Menuju PBO)');
  cetakGarisPemisah('-', 65);
  stdout.writeln();
}

/// Prosedur 3: tampilkanFooterProgram
/// Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
void tampilkanFooterProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  stdout.writeln();
  cetakGarisPemisah('=', 65);
  stdout.writeln('                  STATUS SESI KASIR TELAH DITUTUP');
  cetakGarisPemisah('=', 65);
  stdout.writeln('Pengembang : $namaPengembang');
  stdout.writeln('Mahasiswa  : $namaMahasiswa');
  stdout.writeln('NPM        : $npmMahasiswa');
  stdout.writeln('Kelas      : $kelasMahasiswa');
  stdout.writeln('Status     : Sesi Shift Kasir Berakhir dengan Aman ($versiProgram)');
  cetakGarisPemisah('=', 65);
}

/// Prosedur 4: tampilkanEtalase (Katalog Produk 5 Kolom Baseline)
/// Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
void tampilkanEtalase(
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  int jumlahMaster,
) {
  stdout.writeln('DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:');
  cetakGarisPemisah('-', 83);
  // padRight / padLeft pada String Dart menggantikan setw() + left/right di C++
  stdout.writeln(
    '${'No'.padRight(4)}'
    '${'Kode'.padRight(10)}'
    '${'Nama Barang'.padRight(26)}'
    '${'Kategori'.padRight(20)}'
    '${'Harga Satuan'.padLeft(23)}',
  );
  cetakGarisPemisah('-', 83);

  for (int i = 0; i < jumlahMaster; i++) {
    stdout.writeln(
      '${(i + 1).toString().padRight(4)}'
      '${kode[i].padRight(10)}'
      '${nama[i].padRight(26)}'
      '${kategori[i].padRight(20)}'
      '${'Rp '.padLeft(17)}'
      '${harga[i].toString().padLeft(6)}',
    );
  }
  cetakGarisPemisah('-', 83);
  stdout.writeln();
}

// ============================================================================
// DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
// ============================================================================

/// Fungsi 1: hitungSubtotal
/// Mengalikan harga satuan dengan kuantitas beli untuk mendapatkan subtotal item.
int hitungSubtotal(int harga, int kuantitas) {
  return harga * kuantitas;
}

/// Fungsi 2: hitungKembalian
/// Menghitung sisa uang kembalian pelanggan dari selisih bayar dan tagihan.
int hitungKembalian(int totalTagihan, int uangBayar) {
  return uangBayar - totalTagihan;
}

/// Fungsi 3: dapatkanWaktuSistem
/// Mengembalikan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
String dapatkanWaktuSistem() {
  return '16-11-2026 10:30:00';
}

// ============================================================================
// PROSEDUR PEMBANTU PEMBACAAN INPUT & TAMPILAN STRUK (MODULARITAS 2a21)
// ============================================================================

/// Fungsi Utilitas: bacaAngkaAtauKeluar
/// Membaca satu baris dari stdin secara sinkron (padanan 'cin >> int' di C++).
/// Jika aliran input berakhir (EOF), mencetak error ke stderr dan exit(1).
/// Mengembalikan null jika pengguna mengetik teks non-numerik agar loop mengulang.
int? bacaAngkaAtauKeluar(String prompt, String pesanEof) {
  stdout.write(prompt); // stdout.write() mencetak tanpa baris baru agar kursor tetap di samping prompt
  final String? baris = stdin.readLineSync(); // Membaca 1 baris input; null menandakan EOF
  if (baris == null) {
    stderr.writeln('\n$pesanEof');
    exit(1); // Keluar dengan kode error 1 (padanan 'return 1;' di main C++)
  }
  return int.tryParse(baris.trim()); // Konversi aman ke int; null jika bukan bilangan bulat valid
}

/// Prosedur Pencetak Struk Nota Belanja Fisik Konsumen
/// Memisahkan detail tampilan struk agar fungsi main() tetap ringkas dan fokus.
void cetakStrukTransaksi(
  String waktuTransaksi,
  String namaMahasiswa,
  String npmMahasiswa,
  List<String> namaBarang,
  List<int> hargaBarang,
  List<int> keranjangIndexMaster,
  List<int> keranjangKuantitas,
  List<int> keranjangSubtotal,
  int jumlahItemKeranjang,
  int totalBelanjaKotor,
  int totalTagihanBersih,
  int uangPembayaran,
  int uangKembalian,
) {
  stdout.writeln();
  cetakGarisPemisah('-', 65);
  stdout.writeln('                            WARUNG MAKMUR JAYA');
  stdout.writeln('      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
  stdout.writeln('                   (Seputaran Kampus Teknokrat Indonesia)');
  cetakGarisPemisah('-', 65);
  stdout.writeln('Waktu Transaksi : $waktuTransaksi');
  stdout.writeln('Kasir Bertugas  : $namaMahasiswa ($npmMahasiswa)');
  cetakGarisPemisah('-', 65);
  stdout.writeln(
    '${'No.'.padRight(4)}'
    '${'Nama Barang'.padRight(26)}'
    '${'Harga Satuan'.padLeft(14)}'
    '${'Qty'.padLeft(6)}'
    '${'Subtotal'.padLeft(15)}',
  );
  cetakGarisPemisah('-', 65);

  for (int i = 0; i < jumlahItemKeranjang; i++) {
    final int idx = keranjangIndexMaster[i];
    stdout.writeln(
      '${'${i + 1}.'.padRight(4)}'
      '${namaBarang[idx].padRight(26)}'
      '${'Rp '.padLeft(8)}'
      '${hargaBarang[idx].toString().padLeft(6)}'
      '${keranjangKuantitas[i].toString().padLeft(6)}'
      '${'Rp '.padLeft(9)}'
      '${keranjangSubtotal[i].toString().padLeft(6)}',
    );
  }

  cetakGarisPemisah('-', 65);
  stdout.writeln('${'Total Belanja Kotor'.padRight(48)}: Rp $totalBelanjaKotor');
  stdout.writeln('${'TOTAL TAGIHAN BERSIH'.padRight(48)}: Rp $totalTagihanBersih');
  cetakGarisPemisah('-', 65);
  stdout.writeln('${'Uang Tunai Diterima'.padRight(48)}: Rp $uangPembayaran');
  stdout.writeln('${'Uang Kembalian'.padRight(48)}: Rp $uangKembalian');
  cetakGarisPemisah('=', 65);
  stdout.writeln('              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA');
  stdout.writeln('      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)');
  cetakGarisPemisah('-', 65);
  stdout.writeln('INFORMASI & KEBIJAKAN TOKO:');
  stdout.writeln('1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).');
  stdout.writeln('2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.');
  cetakGarisPemisah('=', 65);
  stdout.writeln();
}

// ============================================================================
// FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
// ============================================================================

void main() {
  // --------------------------------------------------------------------------
  // 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
  // --------------------------------------------------------------------------
  const String namaPengembang = 'Rakhmat Dedi G';
  const String namaMahasiswa  = 'Budi Santoso';
  const String npmMahasiswa   = '22081010099';
  const String kelasMahasiswa = 'IF-26-PBO';
  const String versiProgram   = 'Versi 2a21';

  // --------------------------------------------------------------------------
  // 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
  // --------------------------------------------------------------------------
  const int jumlahMaster = 4;
  const List<String> kodeBarang = <String>['BRG05', 'BRG08', 'BRG17', 'BRG02'];
  const List<String> namaBarang = <String>[
    'Gula Pasir Kristal 1 kg',
    'Susu UHT Cokelat 1 L',
    'Sabun Mandi Cair 450 ml',
    'Beras RojoLele Super 5 kg',
  ];
  const List<String> kategoriBarang = <String>[
    'Sembako',
    'Minuman',
    'Perlengkapan',
    'Sembako',
  ];
  const List<int> hargaBarang = <int>[17500, 18000, 22000, 68000];

  // --------------------------------------------------------------------------
  // 3. Variabel Akumulator Sesi Kasir Harian
  // --------------------------------------------------------------------------
  int totalPelangganDilayani = 0;
  int totalOmsetHarian = 0;
  int lanjutSesiKasir = 1;

  tampilkanHeaderProgram(
    namaPengembang,
    namaMahasiswa,
    npmMahasiswa,
    kelasMahasiswa,
    versiProgram,
  );

  // --------------------------------------------------------------------------
  // 4. Perulangan Multi-Session Kasir (do-while Loop)
  // --------------------------------------------------------------------------
  do {
    totalPelangganDilayani++;

    // Buffer keranjang belanja di-reset bersih setiap awal sesi pelanggan
    const int maxKeranjang = 50;
    final List<int> keranjangIndexMaster = <int>[];
    final List<int> keranjangKuantitas = <int>[];
    final List<int> keranjangSubtotal = <int>[];
    int jumlahItemKeranjang = 0;

    final String waktuTransaksi = dapatkanWaktuSistem();

    stdout.writeln('>>> MEMULAI TRANSAKSI PELANGGAN KE-$totalPelangganDilayani <<<');
    stdout.writeln('Waktu Sistem : $waktuTransaksi');
    cetakGarisPemisah('-', 65);

    tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, jumlahMaster);

    // ------------------------------------------------------------------------
    // 5. Input Item Belanja Pelanggan dengan Predikat Guarding
    // ------------------------------------------------------------------------
    int tambahBarangLagi = 1;

    while (tambahBarangLagi == 1) {
      if (jumlahItemKeranjang >= maxKeranjang) {
        stdout.writeln('>> [INFO]: Kapasitas keranjang sesi ini sudah penuh ($maxKeranjang item).');
        break;
      }

      int pilihanNomor = 0;
      int kuantitasBeli = 0;

      // Guarding nomor barang menggunakan fungsi predikat isPilihanValid()
      while (true) {
        final int? inputPilihan = bacaAngkaAtauKeluar(
          'Pilih Nomor Barang (1 - $jumlahMaster) : ',
          '>> [ERROR]: Aliran input berakhir (EOF) saat memilih barang.',
        );
        if (inputPilihan != null && isPilihanValid(inputPilihan, jumlahMaster)) {
          pilihanNomor = inputPilihan;
          break;
        }
        stdout.writeln('>> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai $jumlahMaster.');
      }

      // Guarding kuantitas menggunakan fungsi predikat isKuantitasValid()
      while (true) {
        final int? inputQty = bacaAngkaAtauKeluar(
          'Masukkan Jumlah Kuantitas Beli : ',
          '>> [ERROR]: Aliran input berakhir (EOF) saat mengisi kuantitas.',
        );
        if (inputQty != null && isKuantitasValid(inputQty)) {
          kuantitasBeli = inputQty;
          break;
        }
        stdout.writeln('>> [PERINGATAN]: Kuantitas minimal 1 unit!');
      }

      // Hitung subtotal lewat fungsi hitungSubtotal() lalu catat ke buffer
      final int indexTerpilih = pilihanNomor - 1;
      final int subtotalItem = hitungSubtotal(hargaBarang[indexTerpilih], kuantitasBeli);

      keranjangIndexMaster.add(indexTerpilih);
      keranjangKuantitas.add(kuantitasBeli);
      keranjangSubtotal.add(subtotalItem);
      jumlahItemKeranjang++;

      stdout.writeln(
        '>> Item berhasil ditambahkan: $kuantitasBeli x Rp ${hargaBarang[indexTerpilih]} = Rp $subtotalItem\n',
      );

      // Konfirmasi apakah pelanggan menambah item lagi (1 / 0)
      while (true) {
        final int? inputLagi = bacaAngkaAtauKeluar(
          'Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ',
          '>> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi belanja.',
        );
        if (inputLagi == 1 || inputLagi == 0) {
          tambahBarangLagi = inputLagi!;
          stdout.writeln();
          break;
        }
        stdout.writeln('>> [PERINGATAN]: Ketik 1 untuk tambah, atau 0 jika selesai.');
      }
    }

    // ------------------------------------------------------------------------
    // 6. Kalkulasi Total Tagihan Sesi (Baseline Dosen Tanpa Diskon)
    // ------------------------------------------------------------------------
    int totalBelanjaKotor = 0;
    for (int i = 0; i < jumlahItemKeranjang; i++) {
      totalBelanjaKotor += keranjangSubtotal[i];
    }
    final int totalTagihanBersih = totalBelanjaKotor;

    stdout.writeln('Total Belanja Kotor                             : Rp $totalBelanjaKotor');
    stdout.writeln('TOTAL TAGIHAN BERSIH                            : Rp $totalTagihanBersih');
    cetakGarisPemisah('-', 65);

    // ------------------------------------------------------------------------
    // 7. Pembayaran Tunai & Guarding Uang Kurang via isUangKurang()
    // ------------------------------------------------------------------------
    int uangPembayaran = 0;
    while (true) {
      final int? inputBayar = bacaAngkaAtauKeluar(
        'Masukkan Uang Tunai Pembayaran (Rp) : ',
        '>> [ERROR]: Aliran input berakhir (EOF) saat memasukkan pembayaran.',
      );
      if (inputBayar != null) {
        if (!isUangKurang(totalTagihanBersih, inputBayar)) {
          uangPembayaran = inputBayar;
          break;
        }
        final int selisihKurang = totalTagihanBersih - inputBayar;
        stdout.writeln('>> [PERINGATAN]: Uang pembayaran kurang Rp $selisihKurang! Silakan bayar ulang.');
      } else {
        stdout.writeln('>> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!');
      }
    }

    final int uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);

    // ------------------------------------------------------------------------
    // 8. Cetak Struk & Akumulasi Omset Harian
    // ------------------------------------------------------------------------
    cetakStrukTransaksi(
      waktuTransaksi,
      namaMahasiswa,
      npmMahasiswa,
      namaBarang,
      hargaBarang,
      keranjangIndexMaster,
      keranjangKuantitas,
      keranjangSubtotal,
      jumlahItemKeranjang,
      totalBelanjaKotor,
      totalTagihanBersih,
      uangPembayaran,
      uangKembalian,
    );

    totalOmsetHarian += totalTagihanBersih;

    // Konfirmasi lanjut ke sesi pelanggan berikutnya atau tutup shift kasir
    while (true) {
      final int? inputSesi = bacaAngkaAtauKeluar(
        '[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ',
        '>> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi sesi kasir.',
      );
      if (inputSesi == 1 || inputSesi == 0) {
        lanjutSesiKasir = inputSesi!;
        stdout.writeln();
        break;
      }
      stdout.writeln('>> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.');
    }
  } while (lanjutSesiKasir == 1);

  // --------------------------------------------------------------------------
  // 9. Laporan Rekapitulasi Shift Kasir & Footer Program
  // --------------------------------------------------------------------------
  cetakGarisPemisah('=', 65);
  stdout.writeln('               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR');
  cetakGarisPemisah('=', 65);
  stdout.writeln('Waktu Penutupan Shift       : ${dapatkanWaktuSistem()}');
  stdout.writeln('Kasir Bertugas              : $namaMahasiswa (NPM: $npmMahasiswa)');
  stdout.writeln('Jumlah Pelanggan Dilayani   : $totalPelangganDilayani Transaksi');
  stdout.writeln('Total Omset Penjualan Bersih: Rp $totalOmsetHarian');
  cetakGarisPemisah('=', 65);

  tampilkanFooterProgram(
    namaPengembang,
    namaMahasiswa,
    npmMahasiswa,
    kelasMahasiswa,
    versiProgram,
  );
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi template identitas Aturan 12 dan 4 item master
     baseline ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - tampilkanHeaderProgram() mencetak identitas pengembang dan mahasiswa.
   - Loop 'do-while' menjalankan sesi transaksi per pelanggan:
     * Buffer keranjang List<int> dibuat ulang di awal sesi agar bebas bocor.
     * tampilkanEtalase() mencetak katalog 5 kolom rata rapi via padRight/padLeft.
     * Input nomor barang, kuantitas, dan uang bayar dijaga oleh fungsi
       predikat 'isPilihanValid()', 'isKuantitasValid()', dan 'isUangKurang()'.
     * 'hitungSubtotal()' dan 'hitungKembalian()' menghitung nilai transaksi.
     * 'cetakStrukTransaksi()' mencetak nota ritel lengkap; omset ditambahkan.
   - Saat kasir memilih '0', laporan rekapitulasi shift dan footer dicetak.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU (DART 3):
   - Pustaka 'dart:io' (Input/Output Sistem Operasi):
     Di Dart VM, 'dart:io' menyediakan objek global 'stdin', 'stdout', 'stderr',
     serta fungsi 'exit()'. Berbeda dengan 'print()' yang otomatis menambah
     newline dan hanya ke stdout, 'stdout.write()' dipakai untuk prompt input
     agar kursor tidak turun baris, dan 'stderr.writeln()' memisahkan stream
     error fatal dari output nota standar (identik dengan 'cerr' di C++).
   - Null Safety ('int?', 'String?') & 'int.tryParse()':
     Dart 3 menerapkan Sound Null Safety secara ketat. 'stdin.readLineSync()'
     mengembalikan 'String?' (bisa bernilai null saat aliran input EOF), dan
     'int.tryParse()' mengembalikan 'int?' (null jika input bukan angka).
     Dengan mengecek 'baris == null', program terhindar dari crash null
     dereference maupun infinite loop saat stream ditutup paksa, lalu keluar
     bersih lewat 'exit(1)'.
   - Pemformatan String ('padRight' / 'padLeft' & Operator '*'):
     Alih-alih manipulator stream stateful seperti 'setw()' / 'left' di C++,
     Dart memformat tiap string secara stateless lewat metode 'padRight(n)'
     dan 'padLeft(n)'. Keunggulannya, state perataan tidak pernah "bocor" ke
     baris cetak berikutnya.
   - 'const' vs 'final' di Dart:
     'const' dipakai untuk nilai konstan waktu-kompilasi (compile-time constant)
     seperti katalog master statis, sedangkan 'final' dipakai untuk variabel
     yang nilainya dihitung sekali saat runtime (seperti 'subtotalItem').

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Memakai 'int.parse()' tanpa 'tryParse()': Jika user mengetik huruf seperti
     "abc", 'int.parse()' melempar FormatException dan menghentikan program,
     padahal seharusnya ditangani ramah lewat pesan peringatan guarding.
   - Lupa mengecek 'baris == null' pada 'stdin.readLineSync()': Jika input
     diarahkan dari pipe/file yang terputus (EOF), memanggil '.trim()' pada
     nilai null atau terus mengulang 'while (true)' akan menyebabkan crash atau
     infinite loop.
   - Memakai operator '!' (null assertion) sembarangan: Operator '!' hanya aman
     dipakai setelah pemeriksaan eksplisit (misal 'inputLagi == 1 || inputLagi == 0').
*/
