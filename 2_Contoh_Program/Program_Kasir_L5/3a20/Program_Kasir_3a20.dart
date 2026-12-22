/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.dart
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam Class 'Barang',
 * sementara daftar belanja dan pembayaran masih diurus langsung oleh fungsi
 * prosedural di luar class. Pada Versi 3a20 ini, arsitektur berevolusi menjadi
 * PBO kolaboratif penuh (Multi-Class Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dipecah menjadi 3 class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris item pada keranjang belanja.
 *    - Class 'Transaksi'   : Mengelola siklus nota, validasi bayar, & ekspor struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) vs std::shared_ptr di C++:
 *    - Di C++, kita wajib memakai 'std::shared_ptr<Barang>' agar ItemBelanja
 *      menunjuk ke objek Barang asli di heap (bukan salinan by-value).
 *    - Di Dart, seluruh objek class otomatis bertipe referensi (reference type)
 *      di memori heap dengan Garbage Collector (GC) & Sound Null Safety! Jadi
 *      menyimpan 'Barang' di 'ItemBelanja' otomatis terhubung ke objek etalase.
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' di dalam 'List<ItemBelanja>'
 *    yang setara dengan 'std::vector<ItemBelanja>' pada C++.
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja.hitungSubtotal()' bertanya harga ke '_barang.getHarga()'.
 *    - 'Transaksi.hitungTotalTagihan()' menjumlahkan 'item.hitungSubtotal()'.
 *    - 'Transaksi.prosesPelunasan()' memerintahkan '_barang.kurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
 *    Fungsi main() tetap super ringkas karena seluruh logika didelegasikan ke objek.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Effective Dart Style Guide resmi dari Google:
 * - Nama Class      : PascalCase / UpperCamelCase -> Barang, ItemBelanja, Transaksi
 *   (Alasan: membedakan blueprint tipe/class dari variabel instansi secara instan)
 * - Method/Variabel : lowerCamelCase -> getKode, hitungSubtotal, noTransaksi
 *   (Alasan: standar resmi seluruh ekosistem Dart & Flutter)
 * - Konstanta       : lowerCamelCase -> namaPengembang, versiProgram
 *   (Catatan komparasi: berbeda dengan C++ yang memakai UPPER_SNAKE_CASE, Effective
 *   Dart menyarankan lowerCamelCase untuk const agar konsisten dengan variabel lain)
 * - Enkapsulasi     : awalan underscore (_) -> _kode, _stok, _daftarItem
 *   (Alasan: Dart tidak punya keyword 'private'; awalan '_' bersifat library-private)
 * - Catatan Berkas  : modul PBO memakai 'Program_Kasir_3a20.dart' demi keseragaman
 *   lintas bahasa, sedangkan proyek package Flutter/Dart standar memakai snake_case.
 * ============================================================================
 */

import 'dart:io'; // Fitur Baru (Aturan 21): Pustaka inti I/O terminal (stdin/stdout) & berkas (File) sebagai padanan <iostream> + <fstream> di C++.

// ============================================================================
// KONFIGURASI IDENTITAS & UTILITAS FORMAT (Bukan State Transaksi)
// ============================================================================
// Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
// Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
const String namaPengembang = 'Rakhmat Dedi G';
const String versiProgram = 'Versi 3a20';
const String namaMahasiswa = 'Budi Santoso';
const String npmMahasiswa = '22081010099';
const String kelasMahasiswa = 'IF-26-PBO';

// Utilitas pemformat angka Rupiah dengan pemisah ribuan titik (contoh: 104000 -> "104.000")
String formatRupiah(int nominal) {
  if (nominal == 0) {
    return '0';
  }
  final bool negatif = nominal < 0;
  final String teksAngka = nominal.abs().toString();
  final StringBuffer terbalik = StringBuffer(); // Fitur Baru (Aturan 21): StringBuffer merakit teks di memori dengan efisien tanpa membuat banyak objek String baru (padanan std::ostringstream).
  int penghitungDigit = 0;

  for (int i = teksAngka.length - 1; i >= 0; i--) {
    terbalik.write(teksAngka[i]);
    penghitungDigit++;
    if (penghitungDigit % 3 == 0 && i > 0) {
      terbalik.write('.');
    }
  }
  final String hasil = terbalik.toString().split('').reversed.join();
  return negatif ? '-$hasil' : hasil;
}

void cetakGarisPemisah(String karakter, int panjang) {
  // Komparasi C++: print() di Dart adalah padanan dari 'std::cout << ... << "\n"' di C++.
  print(karakter * panjang);
}

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Catatan PBO (Aturan 13): Variabel di dalam class disebut 'Atribut' (state),
// sedangkan fungsi yang melekat pada class disebut 'Method' (behavior).

class Barang {
  final String _kode;
  final String _nama;
  final String _kategori;
  final int _harga;
  int _stok;

  // Konstruktor dengan initializer list: menjamin harga & stok lahir non-negatif
  Barang(this._kode, this._nama, this._kategori, int harga, int stok)
      : _harga = harga < 0 ? 0 : harga,
        _stok = stok < 0 ? 0 : stok;

  // Accessor Methods (Getters): di Dart tidak perlu kata kunci 'const' seperti di C++
  String getKode() => _kode;
  String getNama() => _nama;
  String getKategori() => _kategori;
  int getHarga() => _harga;
  int getStok() => _stok;

  // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
  void setStok(int stokBaru) {
    if (stokBaru >= 0) {
      _stok = stokBaru;
    }
  }

  // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
  bool isStokCukup(int kuantitas) {
    return kuantitas > 0 && kuantitas <= _stok;
  }

  // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
  void kurangiStok(int kuantitas) {
    if (isStokCukup(kuantitas)) {
      _stok -= kuantitas;
    }
  }

  // Komparasi C++: padLeft/padRight menggantikan manipulator <iomanip> (setw, left, right).
  void tampilkanBaris(int noUrut) {
    final String no = noUrut.toString().padLeft(2);
    final String kd = _kode.padRight(6);
    final String nm = _nama.padRight(32);
    final String kat = _kategori.padRight(18);
    final String hrg = formatRupiah(_harga).padLeft(9);
    final String stk = _stok.toString().padLeft(4);
    print('| $no | $kd | $nm | $kat | Rp $hrg | $stk |');
  }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Analogi Gen-Z: '_barang' di sini ibarat "link Google Maps" ke objek Barang asli
// di etalase memori (heap), bukan fotokopiannya! Di C++ butuh std::shared_ptr<Barang>,
// sedangkan di Dart objek otomatis bertipe referensi + dilindungi Sound Null Safety.

class ItemBelanja {
  final Barang _barang;
  int _kuantitas;

  ItemBelanja(this._barang, int kuantitas)
      : _kuantitas = kuantitas < 0 ? 0 : kuantitas;

  Barang getBarang() => _barang;
  int getKuantitas() => _kuantitas;

  void setKuantitas(int kuantitasBaru) {
    if (kuantitasBaru > 0) {
      _kuantitas = kuantitasBaru;
    }
  }

  // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang asli
  int hitungSubtotal() {
    return _barang.getHarga() * _kuantitas;
  }

  // Mencetak 1 baris ringkasan item keranjang belanja
  void tampilkanBarisItem(int noUrut) {
    final String nm = _barang.getNama().padRight(32);
    final String qty = _kuantitas.toString().padLeft(3);
    final String hrg = formatRupiah(_barang.getHarga()).padLeft(7);
    final String sub = formatRupiah(hitungSubtotal()).padLeft(9);
    print('$noUrut. $nm x $qty @ Rp $hrg = Rp $sub');
  }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
// menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi {
  final String _noTransaksi;
  final List<ItemBelanja> _daftarItem = <ItemBelanja>[]; // Padanan std::vector<ItemBelanja> di C++
  int _uangBayar = 0;

  Transaksi(this._noTransaksi);

  String getNoTransaksi() => _noTransaksi;
  // Fitur Baru (Aturan 21): List.unmodifiable mengunci list baca-saja seperti 'const vector&' di C++.
  List<ItemBelanja> getDaftarItem() => List<ItemBelanja>.unmodifiable(_daftarItem);
  int getUangBayar() => _uangBayar;

  // Menjaga nominal uang bayar agar selalu >= 0
  void setUangBayar(int nominal) {
    _uangBayar = nominal >= 0 ? nominal : 0;
  }

  bool isKeranjangKosong() => _daftarItem.isEmpty;

  // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
  bool tambahItem(Barang barang, int kuantitas) {
    if (kuantitas <= 0) {
      return false;
    }
    int totalQtyBarangIni = kuantitas;
    for (final ItemBelanja item in _daftarItem) {
      // Fitur Baru (Aturan 21): identical() mengecek apakah dua referensi menunjuk ke alamat objek yang sama persis di heap.
      if (identical(item.getBarang(), barang)) {
        totalQtyBarangIni += item.getKuantitas();
      }
    }
    if (!barang.isStokCukup(totalQtyBarangIni)) {
      return false;
    }
    _daftarItem.add(ItemBelanja(barang, kuantitas));
    return true;
  }

  // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
  int hitungTotalTagihan() {
    int total = 0;
    for (final ItemBelanja item in _daftarItem) {
      total += item.hitungSubtotal();
    }
    return total;
  }

  bool isPembayaranCukup() {
    return _daftarItem.isNotEmpty && _uangBayar >= hitungTotalTagihan();
  }

  int hitungKembalian() {
    final int total = hitungTotalTagihan();
    return _uangBayar >= total ? (_uangBayar - total) : 0;
  }

  // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
  void prosesPelunasan() {
    if (!isPembayaranCukup()) {
      return;
    }
    for (final ItemBelanja item in _daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
  }

  // Helper privat DRY: menerima StringSink (bisa stdout maupun StringBuffer file), setara ostream& di C++
  void _tulisRingkasanPembayaran(StringSink sink) {
    sink.writeln('Total Tagihan         : Rp ${formatRupiah(hitungTotalTagihan())}');
    sink.writeln('Uang Dibayar          : Rp ${formatRupiah(_uangBayar)}');
    sink.writeln('Uang Kembalian        : Rp ${formatRupiah(hitungKembalian())}');
  }

  void cetakRingkasanKeranjang() {
    print('\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):');
    cetakGarisPemisah('-', 70);
    for (int i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    cetakGarisPemisah('-', 70);
    print('TOTAL TAGIHAN BELANJA : Rp ${formatRupiah(hitungTotalTagihan())}');
  }

  void cetakStruk() {
    print('\n${'=' * 60}');
    print('          STRUK PEMBELIAN WARUNG MAKMUR JAYA');
    print('=' * 60);
    print('No. Transaksi         : $_noTransaksi');
    print('Waktu Transaksi       : 20/11/2026 14:00 WIB');
    cetakGarisPemisah('-', 60);
    for (int i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    cetakGarisPemisah('-', 60);
    _tulisRingkasanPembayaran(stdout);
    print('=' * 60);
  }

  void eksporNotaBerkas(String namaBerkas) {
    final StringBuffer berkas = StringBuffer();
    berkas.writeln('========================================================================');
    berkas.writeln('             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN');
    berkas.writeln('       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
    berkas.writeln('========================================================================');
    berkas.writeln('No. Transaksi         : $_noTransaksi');
    berkas.writeln('Waktu Transaksi       : 20/11/2026 14:00 WIB');
    berkas.writeln('Kasir / Engine        : PBO $versiProgram (Barang, ItemBelanja, Transaksi)');
    berkas.writeln('Identitas             : $namaPengembang | $namaMahasiswa ($npmMahasiswa / $kelasMahasiswa)');
    berkas.writeln('------------------------------------------------------------------------');
    berkas.writeln('${'Nama Barang'.padRight(33)}| ${'Qty'.padLeft(3)} | ${'Harga'.padRight(12)} | ${'Subtotal'.padRight(13)}');
    berkas.writeln('------------------------------------------------------------------------');
    for (final ItemBelanja item in _daftarItem) {
      final Barang b = item.getBarang();
      final String nm = b.getNama().padRight(33);
      final String qty = item.getKuantitas().toString().padLeft(3);
      final String hrg = formatRupiah(b.getHarga()).padLeft(9);
      final String sub = formatRupiah(item.hitungSubtotal()).padLeft(10);
      berkas.writeln('$nm| $qty | Rp $hrg | Rp $sub');
    }
    berkas.writeln('------------------------------------------------------------------------');
    _tulisRingkasanPembayaran(berkas);
    berkas.writeln('========================================================================');
    berkas.writeln('     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.');
    berkas.writeln('                    Terima Kasih Atas Kunjungan Anda!');

    try {
      // Fitur Baru (Aturan 21): File.writeAsStringSync menulis isi buffer langsung ke disk (padanan std::ofstream di C++).
      File(namaBerkas).writeAsStringSync(berkas.toString());
      print("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'");
    } on FileSystemException {
      print("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.");
    }
  }
}

// ============================================================================
// MODUL ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
// ============================================================================

void tampilkanHeaderProgram() {
  cetakGarisPemisah('=', 80);
  print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)');
  print('       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)');
  print('       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
  cetakGarisPemisah('=', 80);
  print('Identitas Pengembang : $namaPengembang');
  cetakGarisPemisah('-', 80);
  print('Identitas Mahasiswa  :');
  print('Nama          : $namaMahasiswa');
  print('NPM           : $npmMahasiswa');
  print('Kelas         : $kelasMahasiswa');
  print('Versi Program : $versiProgram');
  cetakGarisPemisah('-', 80);
}

void tampilkanFooterProgram() {
  cetakGarisPemisah('=', 80);
  print('         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA');
  print('         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.');
  print('Pengembang : $namaPengembang');
  print('Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa');
  print('Versi Program : $versiProgram');
  cetakGarisPemisah('=', 80);
}

// Inisialisasi tepat 4 barang acak master dosen ke dalam koleksi List<Barang>
List<Barang> inisialisasiKatalog() {
  return <Barang>[
    Barang('BRG06', 'Kopi Bubuk Robusta Lampung 250 g', 'Minuman', 18000, 30),
    Barang('BRG01', 'Beras Ramos Pandan Wangi 5 kg', 'Sembako', 68000, 25),
    Barang('BRG14', 'Saus Sambal Ekstra Pedas 335 ml', 'Bumbu Dapur', 15000, 35),
    Barang('BRG19', 'Cairan Pencuci Piring 750 ml', 'Perlengkapan Rumah', 14000, 45),
  ];
}

void tampilkanTabelEtalase(List<Barang> etalase) {
  print('\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):');
  cetakGarisPemisah('-', 93);
  print('| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |');
  cetakGarisPemisah('-', 93);
  for (int i = 0; i < etalase.length; i++) {
    etalase[i].tampilkanBaris(i + 1);
  }
  cetakGarisPemisah('-', 93);
}

String buatNomorTransaksi(int urutan) {
  return 'TRX261120-${urutan.toString().padLeft(3, '0')}';
}

int layaniTransaksiPelanggan(int noUrutTransaksi, List<Barang> etalase) {
  print('\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi <<<');
  final Transaksi trx = Transaksi(buatNomorTransaksi(noUrutTransaksi));

  // Loop entri produk ke keranjang belanja milik objek Transaksi
  while (true) {
    tampilkanTabelEtalase(etalase);
    // Komparasi C++: stdout.write() mencetak tanpa baris baru (setara cout tanpa endl/\n).
    stdout.write('Pilih Nomor Barang (1-${etalase.length}) atau 0 untuk Selesai: ');

    // Fitur Baru (Aturan 21): int.tryParse() mengubah string ke int secara aman (return null jika huruf, tanpa butuh cin.clear/ignore).
    final String? barisPilihan = stdin.readLineSync();
    if (barisPilihan == null) {
      return 0;
    }
    final int? pilihan = int.tryParse(barisPilihan.trim());
    if (pilihan == null) {
      print('[GALAT] Nomor produk tidak valid! Masukkan angka bulat.');
      continue;
    }

    if (pilihan == 0) {
      if (trx.isKeranjangKosong()) {
        print('[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.');
        continue;
      }
      break;
    }

    if (pilihan < 1 || pilihan > etalase.length) {
      print('[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${etalase.length}.');
      continue;
    }

    final Barang target = etalase[pilihan - 1];
    stdout.write('Masukkan Kuantitas Beli untuk [${target.getNama()}]: ');

    final String? barisQty = stdin.readLineSync();
    if (barisQty == null) {
      return 0;
    }
    final int? qty = int.tryParse(barisQty.trim());
    if (qty == null || qty <= 0) {
      print('[GALAT] Kuantitas harus bilangan bulat positif!');
      continue;
    }

    if (!trx.tambahItem(target, qty)) {
      print('[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.');
      continue;
    }

    print('[OK] $qty unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.');
  }

  trx.cetakRingkasanKeranjang();

  // Loop guarding pembayaran tunai hingga nominal uang cukup
  while (true) {
    stdout.write('\nMasukkan Uang Tunai Pembayaran (Rp): ');
    final String? barisBayar = stdin.readLineSync();
    if (barisBayar == null) {
      return 0;
    }
    final int? bayar = int.tryParse(barisBayar.trim());
    if (bayar == null) {
      print('[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.');
      continue;
    }

    if (bayar < 0) {
      print('[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.');
      continue;
    }

    trx.setUangBayar(bayar);
    if (trx.isPembayaranCukup()) {
      break;
    }

    final int kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
    print('[PERINGATAN] Uang kurang sebesar Rp ${formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.');
  }

  // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
  trx.prosesPelunasan();
  trx.cetakStruk();
  trx.eksporNotaBerkas('struk_${trx.getNoTransaksi()}.txt');

  return trx.hitungTotalTagihan();
}

bool konfirmasiLanjutSesi() {
  stdout.write('\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ');
  final String? baris = stdin.readLineSync();
  if (baris == null) {
    return false;
  }
  return int.tryParse(baris.trim()) == 1;
}

void tampilkanRekapitulasiShift(int totalPelanggan, int totalOmset, List<Barang> etalase) {
  print('\n${'=' * 80}');
  print('           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK');
  print('=' * 80);
  print('Total Pelanggan Terlayani : $totalPelanggan Orang');
  print('Total Omset Penjualan     : Rp ${formatRupiah(totalOmset)}');
  print('\nSTATUS SISA STOK PADA OBJEK ETALASE:');
  cetakGarisPemisah('-', 83);
  print('| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |');
  cetakGarisPemisah('-', 83);
  for (int i = 0; i < etalase.length; i++) {
    final Barang b = etalase[i];
    final String no = (i + 1).toString().padLeft(2);
    final String kd = b.getKode().padRight(6);
    final String nm = b.getNama().padRight(32);
    final String kat = b.getKategori().padRight(18);
    final String stk = b.getStok().toString().padLeft(9);
    print('| $no | $kd | $nm | $kat | $stk |');
  }
  cetakGarisPemisah('-', 83);
}

// ============================================================================
// FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
// ============================================================================
void main() {
  tampilkanHeaderProgram();
  final List<Barang> etalase = inisialisasiKatalog();

  int totalPelanggan = 0;
  int totalOmset = 0;

  do {
    totalPelanggan++;
    totalOmset += layaniTransaksiPelanggan(totalPelanggan, etalase);
  } while (konfirmasiLanjutSesi());

  tampilkanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
  tampilkanFooterProgram();
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> tampilkanHeaderProgram()
 *           -> inisialisasiKatalog() [buat 4 objek Barang di memori heap]
 *           -> Loop Sesi Kasir (do-while):
 *              a. Instansiasi Transaksi("TRX261120-00N")
 *              b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
 *                 -> trx.tambahItem(Barang, qty)
 *              c. trx.cetakRingkasanKeranjang() [delegasi ItemBelanja.hitungSubtotal()]
 *              d. Loop Pembayaran: validasi uangBayar >= hitungTotalTagihan()
 *              e. trx.prosesPelunasan() [memotong stok objek Barang asli di heap]
 *              f. trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *           -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *           -> tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Pembeda Bahasa Dart vs C++ (Aturan 13 & 21):
 *    - Reference Semantics & Sound Null Safety vs std::shared_ptr<Barang>:
 *      * Di C++, menyimpan 'Barang' secara langsung (by value) akan menyalin objek,
 *        sehingga developer wajib memakai 'std::shared_ptr<Barang>' dan mengecek
 *        null pointer sebelum dereference.
 *      * Di Dart, seluruh instance class otomatis dialokasikan di heap dan diakses
 *        melalui referensi yang dikelola Garbage Collector (GC). Berkat Sound Null
 *        Safety, tipe 'Barang' (tanpa tanda '?') dijamin oleh compiler tidak
 *        pernah null, sehingga bug segmentation fault hilang saat kompilasi!
 *    - Pustaka 'dart:io' & StringSink:
 *      * 'dart:io' menyatukan kebutuhan stdin/stdout dan File I/O dalam satu paket.
 *      * Antarmuka 'StringSink' diimplementasikan baik oleh 'stdout' maupun
 *        'StringBuffer', sehingga helper privat '_tulisRingkasanPembayaran(sink)'
 *        dapat mencetak ke layar sekaligus merakit isi file berkas secara DRY
 *        (setara 'std::ostream&' pada C++).
 *    - Library-Private Identifiers (_prefix) & List.unmodifiable():
 *      * Dart menggunakan awalan garis bawah '_' untuk enkapsulasi tingkat berkas.
 *      * 'List.unmodifiable(_daftarItem)' menjaga integritas agregasi agar kode
 *        luar hanya bisa membaca isi keranjang, mirip 'const vector<ItemBelanja>&'.
 *    - Input Aman via int.tryParse():
 *      * Karena 'stdin.readLineSync()' membaca satu baris utuh sebagai 'String?',
 *        kegagalan parsing huruf oleh 'int.tryParse()' langsung menghasilkan 'null'
 *        tanpa merusak stream input (tidak perlu cin.clear/cin.ignore seperti C++).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mengira 'int.parse()' sama dengan 'int.tryParse()':
 *      'int.parse("abc")' akan melempar FormatException dan menghentikan program,
 *      sedangkan 'int.tryParse("abc")' mengembalikan null sehingga aman divalidasi.
 *    - Mengira awalan '_' privat per-class seperti C++ 'private:':
 *      Di Dart, '_kode' bersifat library-private (bisa diakses fungsi lain di file
 *      yang sama, tetapi terkunci dari file/library berbeda).
 *    - Membandingkan objek dengan '==' jika operator '==' di-override:
 *      Untuk mengecek identitas objek fisik di heap pada 'tambahItem()', gunakan
 *      'identical(a, b)' agar selalu membandingkan alamat referensi memori.
 *    - Lupa memeriksa 'line == null' dari stdin.readLineSync():
 *      Ketika input berakhir (EOF), 'readLineSync()' mengembalikan null.
 *    - Menaruh logika bisnis panjang di dalam fungsi main():
 *      Melanggar aturan Clean Main Architecture (< 35 baris) dan menyulitkan audit.
 * ============================================================================
 */
