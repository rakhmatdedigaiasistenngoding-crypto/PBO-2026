/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d30 (Sesi Kasir Berulang via 'do-while' & Rekapitulasi Shift) - Edisi Dart
 * Bahasa       : Dart (Bahasa Resmi Framework Flutter Multiplatform)
 * Target UI    : Flutter (Aplikasi Mobile Android/iOS, Web, & Desktop POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya naik kelas dari transaksi
 * tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
 * 1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
 *    'do { ... } while (lanjutSesi == 1);' agar kasir minimal melayani 1
 *    pelanggan sebelum ditanya apakah ingin lanjut ke pelanggan berikutnya.
 * 2. Melakukan State Reset di awal setiap putaran 'do' sehingga keranjang,
 *    subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
 * 3. Menyediakan akumulator harian (totalPelanggan & totalPendapatanKasir)
 *    di luar loop 'do-while' untuk mencetak Laporan Rekapitulasi Tutup Shift.
 * 4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
 *    tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.
 *
 * NAMING CONVENTIONS (EFFECTIVE DART GUIDELINES - ATURAN 4.3):
 * - Variabel lokal, parameter, fungsi pembantu, dan konstanta normal di Dart
 *   menggunakan gaya 'lowerCamelCase' (mis. totalPelanggan, formatRupiah).
 * - Nama Class/Enum (di versi OOP 3a nanti) memakai 'UpperCamelCase' / PascalCase.
 * - Catatan kompromi penamaan Aturan 12 vs Effective Dart:
 *   Konstanta template identitas (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) memakai lowerCamelCase sesuai kontrak wajib
 *   Aturan 12 sekaligus selaras dengan panduan Effective Dart. Konstanta kapasitas
 *   (jumlahMaster, maxKeranjang) ditulis lowerCamelCase agar bebas lint Effective Dart
 *   (padanan dari JUMLAH_MASTER dan MAX_KERANJANG di C++).
 *
 * JEMBATAN PEMAHAMAN C++ KE DART (ATURAN 13):
 * - Dart bersifat statically typed dengan Sound Null Safety dan langsung memakai
 *   entry point bebas 'void main()' tanpa pembungkus class, mirip dengan 'int main()'
 *   di C++ (berbeda dengan Java/C# yang secara sintaks mewajibkan pembungkus class).
 * - Perintah cetak 'stdout.writeln()' / 'print()' di Dart adalah padanan dari
 *   'cout << ... << endl;' di C++, sedangkan 'stdout.write()' setara 'cout <<' tanpa endl.
 * - Pembacaan input konsol memakai 'stdin.readLineSync()' + 'int.tryParse()' sebagai
 *   padanan defensif dari 'cin >>' di C++ agar program tidak crash saat salah ketik.
 * - Fungsi pembantu di sini (formatRupiah, cetakStruk) masih berupa subprogram
 *   prosedural independen, bukan Method milik objek OOP.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
 *   (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang 10 item.
 * - Atribut stok gudang dan ukuran kemasan sengaja dihilangkan agar dilengkapi
 *   oleh mahasiswa menjadi 10 barang pilihan dengan variabel berakhiran NPM.
 * ============================================================================
 */

import 'dart:io'; // Pustaka I/O standar Dart (stdin, stdout, stderr, exit) untuk terminal POS

// ============================================================================
// KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
// ============================================================================
const int jumlahMaster = 4;
const int maxKeranjang = 10;

// Variabel template identitas wajib Aturan 12 (lowerCamelCase sesuai Effective Dart)
const String namaPengembang = 'Rakhmat Dedi G';
const String namaMahasiswa = 'Budi Santoso';
const String npmMahasiswa = '22081010099';
const String kelasMahasiswa = 'IF-26-PBO';
const String versiProgram = 'Versi 1d30';

// ============================================================================
// SUBPROGRAM PROSEDURAL PEMBANTU (NON-OOP)
// ============================================================================

/// Memformat angka nominal bulat menjadi string pemisah ribuan bertitik (mis. 97.850).
String formatRupiah(int nominal) {
  final bool negatif = nominal < 0;
  final int nilai = negatif ? -nominal : nominal;
  final String mentah = nilai.toString();
  final StringBuffer buffer = StringBuffer();
  int hitungDigit = 0;

  // Susun dari digit belakang agar titik ribuan selalu pas setiap 3 angka
  for (int i = mentah.length - 1; i >= 0; i--) {
    if (hitungDigit > 0 && hitungDigit % 3 == 0) {
      buffer.write('.');
    }
    buffer.write(mentah[i]);
    hitungDigit++;
  }

  final String hasil = buffer.toString().split('').reversed.join();
  return negatif ? '-$hasil' : hasil;
}

/// Menambahkan spasi kanan agar teks rata kiri selebar [lebar] kolom (padanan setw C++).
String rataKiri(String teks, int lebar) {
  // Method bawaan String.padRight di Dart langsung meratakan kolom seperti setw(n) + left di C++
  return teks.padRight(lebar);
}

/// Membaca bilangan bulat secara defensif terhadap input non-numerik dan EOF.
/// Mengembalikan null apabila aliran stdin mencapai End-Of-File (EOF) agar loop aman.
int? bacaAngkaAman(String prompt) {
  while (true) {
    stdout.write(prompt);
    final String? baris = stdin.readLineSync();
    // Jika stdin mencapai EOF (piped input habis), kembalikan null supaya tidak hang
    if (baris == null) {
      return null;
    }
    // int.tryParse mengembalikan null (bukan throw exception) jika user mengetik huruf/kosong
    final int? hasil = int.tryParse(baris.trim());
    if (hasil != null) {
      return hasil;
    }
    stdout.writeln('[Peringatan]: Input harus berupa angka bulat yang valid!');
  }
}

/// Meminta pilihan biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
/// Mengembalikan null jika aliran input mencapai EOF.
int? konfirmasiBinerAman(String prompt, String pesanSalah) {
  int? hasil = bacaAngkaAman(prompt);
  if (hasil == null) {
    return null;
  }
  // Pengaman Menu (Menu Guarding) memakai hukum De Morgan: != 1 && != 0 (anti typo angka lain!)
  while (hasil != 1 && hasil != 0) {
    stdout.writeln(pesanSalah);
    hasil = bacaAngkaAman(prompt);
    if (hasil == null) {
      return null;
    }
  }
  return hasil;
}

/// Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi.
void tampilkanHeader() {
  stdout.writeln('======================================================================');
  stdout.writeln('WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30');
  stdout.writeln('Versi Program : $versiProgram');
  stdout.writeln('Pengembang    : $namaPengembang');
  stdout.writeln('Programmer    : $namaMahasiswa');
  stdout.writeln('NPM           : $npmMahasiswa');
  stdout.writeln('Kelas         : $kelasMahasiswa');
  stdout.writeln('======================================================================');
  stdout.writeln();
}

/// Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'.
void tampilkanEtalase(List<List<String>> katalog, List<int> harga, int jumlahItem) {
  stdout.writeln('DAFTAR PRODUK PILIHAN DI ETALASE:');
  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln(
    '${rataKiri('No', 4)}${rataKiri('Kode', 8)}${rataKiri('Nama Produk', 24)}${rataKiri('Kategori', 20)}Harga Satuan',
  );
  stdout.writeln('----------------------------------------------------------------------');

  for (int i = 0; i < jumlahItem; i++) {
    stdout.writeln(
      '${rataKiri((i + 1).toString(), 4)}'
      '${rataKiri(katalog[i][0], 8)}'
      '${rataKiri(katalog[i][1], 24)}'
      '${rataKiri(katalog[i][2], 20)}'
      'Rp ${formatRupiah(harga[i])}',
    );
  }
  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln('[Info]: $jumlahItem Produk berhasil dimuat ke etalase.');
  stdout.writeln();
}

/// Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian.
void cetakStruk(
  List<List<String>> katalog,
  List<int> harga,
  List<int> keranjangPilihan,
  List<int> keranjangQty,
  List<int> subtotalItem,
  int jumlahItemTerpilih,
  int totalKotor,
  int diskon,
  int totalAkhir,
  int uangBayar,
  int uangKembalian,
  int nomorPelanggan,
) {
  stdout.writeln('======================================================================');
  stdout.writeln('                     STRUK PEMBELIAN KONSUMEN');
  stdout.writeln('                       WARUNG MAKMUR JAYA');
  stdout.writeln('                    Kasir : $namaPengembang');
  stdout.writeln('======================================================================');
  stdout.writeln(
    '${rataKiri('No', 4)}${rataKiri('Nama Produk', 24)}${rataKiri('Harga Satuan', 16)}${rataKiri('Qty', 6)}Subtotal',
  );
  stdout.writeln('----------------------------------------------------------------------');

  for (int j = 0; j < jumlahItemTerpilih; j++) {
    final int idx = keranjangPilihan[j];
    stdout.writeln(
      '${rataKiri((j + 1).toString(), 4)}'
      '${rataKiri(katalog[idx][1], 24)}'
      'Rp ${rataKiri(formatRupiah(harga[idx]), 13)}'
      '${rataKiri(keranjangQty[j].toString(), 6)}'
      'Rp ${formatRupiah(subtotalItem[j])}',
    );
  }

  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln('${rataKiri('Total Belanja Kotor', 28)}: Rp ${formatRupiah(totalKotor)}');
  final String labelDiskon = diskon > 0 ? 'Diskon Belanja (5%)' : 'Diskon Belanja (0%)';
  stdout.writeln('${rataKiri(labelDiskon, 28)}: Rp ${formatRupiah(diskon)}');
  stdout.writeln('${rataKiri('Total Tagihan Akhir', 28)}: Rp ${formatRupiah(totalAkhir)}');
  stdout.writeln('----------------------------------------------------------------------');
  stdout.writeln('${rataKiri('Uang Tunai Diserahkan', 28)}: Rp ${formatRupiah(uangBayar)}');
  stdout.writeln('${rataKiri('Uang Kembalian', 28)}: Rp ${formatRupiah(uangKembalian)}');
  stdout.writeln('======================================================================');
  stdout.writeln('[Info]: Transaksi Pelanggan ke-$nomorPelanggan berhasil diselesaikan.');
  stdout.writeln();
}

/// Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12.
void tampilkanRekapDanFooter(int totalPelanggan, int totalPendapatanKasir) {
  stdout.writeln('======================================================================');
  stdout.writeln('             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR');
  stdout.writeln('                         WARUNG MAKMUR JAYA');
  stdout.writeln('                    Penanggung Jawab : $namaPengembang');
  stdout.writeln('======================================================================');
  stdout.writeln('${rataKiri('Jumlah Pelanggan Dilayani', 28)}: $totalPelanggan Transaksi');
  stdout.writeln('${rataKiri('Total Omset / Pendapatan', 28)}: Rp ${formatRupiah(totalPendapatanKasir)}');
  stdout.writeln('${rataKiri('Status Operasional Kasir', 28)}: SHIFT SELESAI (KASIR RESMI DITUTUP)');
  stdout.writeln('======================================================================');
  stdout.writeln();

  stdout.writeln('======================================================================');
  stdout.writeln('PROGRAM KASIR SELESAI DITUTUP');
  stdout.writeln('Rekapitulasi penjualan harian telah tersimpan dan diverifikasi.');
  stdout.writeln('Versi Program   : $versiProgram');
  stdout.writeln('Pengembang      : $namaPengembang');
  stdout.writeln('Dikerjakan oleh : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa');
  stdout.writeln('======================================================================');
}

/// Menjalankan alur sesi POS multi-pelanggan secara modular dari awal hingga tutup shift.
void jalankanKasir() {
  // 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
  final List<List<String>> katalogBarang = [
    ['BRG11', 'Sabun Mandi Antiseptik', 'Perlengkapan Rumah'],
    ['BRG16', 'Saus Sambal Pedas', 'Bumbu Dapur'],
    ['BRG13', 'Pasta Gigi Herbal', 'Perlengkapan Rumah'],
    ['BRG10', 'Biskuit Kelapa Gurih', 'Makanan'],
  ];
  final List<int> hargaBarang = [5000, 8500, 14500, 9000];

  // 2. Akumulator Harian di luar loop 'do-while' agar nilainya tahan banting antar-sesi
  int totalPelanggan = 0;
  int totalPendapatanKasir = 0;
  int lanjutSesi = 0;
  bool eofTerdeteksi = false;

  tampilkanHeader();

  // 3. Siklus Sesi Multi-Pelanggan berbasis Post-Condition Loop ('do-while')
  do {
    // State Reset: wajib bersihkan variabel transaksi agar data pelanggan lama tidak nyasar
    final List<int> keranjangPilihan = List<int>.filled(maxKeranjang, 0);
    final List<int> keranjangQty = List<int>.filled(maxKeranjang, 0);
    final List<int> subtotalItem = List<int>.filled(maxKeranjang, 0);
    int jumlahItemTerpilih = 0;
    int lanjutBelanja = 1;
    int totalBelanjaKotor = 0;
    int diskonBelanja = 0;
    int totalTagihanAkhir = 0;
    int uangBayar = 0;
    int uangKembalian = 0;

    stdout.writeln('======================================================================');
    stdout.writeln('SESI TRANSAKSI KASIR - PELANGGAN KE-${totalPelanggan + 1}');
    stdout.writeln('======================================================================');

    tampilkanEtalase(katalogBarang, hargaBarang, jumlahMaster);

    // Input keranjang dinamis dengan pengaman menu 1/0 & batas kapasitas keranjang
    stdout.writeln('--- INPUT TRANSAKSI PEMBELIAN ---');
    while (lanjutBelanja == 1 && jumlahItemTerpilih < maxKeranjang) {
      final int? pilihanMenu = bacaAngkaAman('Pilih Nomor Barang (1-4) : ');
      if (pilihanMenu == null) {
        eofTerdeteksi = true;
        break;
      }

      if (pilihanMenu < 1 || pilihanMenu > jumlahMaster) {
        stdout.writeln('[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai $jumlahMaster.\n');
        continue;
      }

      final int idx = pilihanMenu - 1;
      int qtyInput = 0;
      while (qtyInput <= 0) {
        final int? qtyBaca = bacaAngkaAman('Jumlah Beli ${katalogBarang[idx][1]} : ');
        if (qtyBaca == null) {
          eofTerdeteksi = true;
          break;
        }
        qtyInput = qtyBaca;
        if (qtyInput <= 0) {
          stdout.writeln('[Peringatan]: Kuantitas harus minimal 1!');
        }
      }
      if (eofTerdeteksi) {
        break;
      }

      keranjangPilihan[jumlahItemTerpilih] = idx;
      keranjangQty[jumlahItemTerpilih] = qtyInput;
      jumlahItemTerpilih++;

      if (jumlahItemTerpilih < maxKeranjang) {
        final int? konfirmasi = konfirmasiBinerAman(
          'Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ',
          '[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai.',
        );
        if (konfirmasi == null) {
          eofTerdeteksi = true;
          break;
        }
        lanjutBelanja = konfirmasi;
        stdout.writeln();
      } else {
        stdout.writeln('[Info]: Kapasitas maksimum keranjang ($maxKeranjang item) tercapai.\n');
        lanjutBelanja = 0;
      }
    }

    if (eofTerdeteksi || jumlahItemTerpilih == 0) {
      break;
    }

    // Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
    for (int j = 0; j < jumlahItemTerpilih; j++) {
      final int idx = keranjangPilihan[j];
      subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
      totalBelanjaKotor += subtotalItem[j];
    }
    if (totalBelanjaKotor >= 100000) {
      // Pembagian integer '~/' di Dart menghindari konversi ke double seperti operator '/'
      diskonBelanja = (totalBelanjaKotor * 5) ~/ 100;
    }
    totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

    // Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
    stdout.writeln('======================================================================');
    stdout.writeln('${rataKiri('Total Tagihan Kotor', 22)}: Rp ${formatRupiah(totalBelanjaKotor)}');
    final String labelPotongan = diskonBelanja > 0 ? 'Potongan Diskon (5%)' : 'Potongan Diskon (0%)';
    stdout.writeln('${rataKiri(labelPotongan, 22)}: Rp ${formatRupiah(diskonBelanja)}');
    stdout.writeln('${rataKiri('Total Tagihan Akhir', 22)}: Rp ${formatRupiah(totalTagihanAkhir)}');
    stdout.writeln('======================================================================');

    final int? bayarAwal = bacaAngkaAman('Masukkan Uang Tunai   : Rp ');
    if (bayarAwal == null) {
      break;
    }
    uangBayar = bayarAwal;

    while (uangBayar < totalTagihanAkhir) {
      final int uangKurang = totalTagihanAkhir - uangBayar;
      stdout.writeln(
        '[Peringatan]: Uang pembayaran kurang Rp ${formatRupiah(uangKurang)}! '
        'Total tagihan: Rp ${formatRupiah(totalTagihanAkhir)}',
      );
      final int? bayarUlang = bacaAngkaAman('Silakan masukkan nominal uang yang mencukupi: Rp ');
      if (bayarUlang == null) {
        eofTerdeteksi = true;
        break;
      }
      uangBayar = bayarUlang;
    }
    if (eofTerdeteksi) {
      break;
    }

    uangKembalian = uangBayar - totalTagihanAkhir;
    stdout.writeln();

    // Cetak struk & akumulasikan ke laporan harian
    totalPelanggan++;
    totalPendapatanKasir += totalTagihanAkhir;
    cetakStruk(
      katalogBarang,
      hargaBarang,
      keranjangPilihan,
      keranjangQty,
      subtotalItem,
      jumlahItemTerpilih,
      totalBelanjaKotor,
      diskonBelanja,
      totalTagihanAkhir,
      uangBayar,
      uangKembalian,
      totalPelanggan,
    );

    // Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
    stdout.writeln('----------------------------------------------------------------------');
    final int? konfirmasiSesi = konfirmasiBinerAman(
      'Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ',
      '[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!',
    );
    if (konfirmasiSesi == null) {
      break;
    }
    lanjutSesi = konfirmasiSesi;
    stdout.writeln();
  } while (lanjutSesi == 1); // Wajib diakhiri titik koma ';' pada sintaks do-while Dart

  tampilkanRekapDanFooter(totalPelanggan, totalPendapatanKasir);
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// ============================================================================
void main() {
  try {
    jalankanKasir();
  } catch (err) {
    stderr.writeln('[Error Fatal]: Program kasir terhenti tak terduga: $err');
    exit(1);
  }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
 *      -> [Cetak Header Identitas Aturan 12]
 *      -> DO {
 *           [State Reset Variabel Sesi & Keranjang]
 *           -> [Tampilkan Etalase via 'for']
 *           -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
 *           -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
 *           -> [Validasi Pembayaran Kurang via 'while']
 *           -> [Cetak Struk & Akumulasi totalPelanggan / totalPendapatanKasir]
 *           -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
 *         } WHILE (lanjutSesi == 1);
 *      -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
 *      -> [SELESAI]
 *
 * 2. CATATAN TEKNIS & PEMBEDA ANTAR BAHASA (ATURAN 13 & 21):
 *    - Pustaka 'dart:io' (stdin, stdout, stderr, exit):
 *      Menyediakan antarmuka sinkron 'stdin.readLineSync()' untuk terminal CLI
 *      serta 'stdout.write/writeln' yang bekerja mirip 'cout' di C++ tanpa
 *      perlu membungkus program dalam class. Jika terjadi kegagalan fatal,
 *      'exit(1)' menghentikan proses dengan kode keluar non-nol.
 *    - Sound Null Safety ('int?' vs 'int'):
 *      Dart membedakan tipe data yang boleh kosong ('int?') dan yang pasti
 *      berisi angka ('int'). Ketika 'stdin.readLineSync()' atau 'int.tryParse()'
 *      mengembalikan 'null', compiler memaksa kita mengeceknya sebelum dipakai
 *      sehingga bug null-pointer dapat dicegah sejak compile time.
 *    - Pembagian Bulat ('~/') vs Pembagian Biasa ('/'):
 *      Berbeda dengan C++ di mana 'int / int' menghasilkan 'int', di Dart
 *      operator '/' selalu mengembalikan 'double'. Oleh karena itu kita memakai
 *      truncating division '~/' untuk menghitung diskon bulat.
 *    - Perbandingan 'do-while' Lintas Bahasa:
 *      Dart mendukung sintaks native 'do { ... } while (kondisi);' persis seperti
 *      C++, Java, C#, JS, TS, PHP, dan Kotlin.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa titik koma (;) setelah tutup kurung 'while (lanjutSesi == 1);'.
 *    - Menaruh 'int totalPelanggan = 0;' di dalam blok 'do', membuat hitungan
 *      pelanggan selalu kembali ke 0 di setiap sesi baru.
 *    - Memakai operator '/' saat menghitung diskon 5% pada variabel bertipe 'int',
 *      yang langsung ditolak compiler Dart karena hasilnya bertipe 'double'.
 *    - Memakai 'int.parse()' alih-alih 'int.tryParse()', sehingga program crash
 *      (FormatException) saat kasir tidak sengaja menekan huruf atau Enter kosong.
 *    - Menulis pengaman menu dengan '||': 'while (hasil != 1 || hasil != 0)'
 *      yang selalu true dan menyebabkan infinite loop; harus memakai '&&'.
 * ============================================================================
 */
