/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.dart
 * Versi Program : Versi 3a30 (Manajemen Layanan POS Penuh: Class Kasir / Pure OOP Orchestration)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, sistem sudah memodelkan objek domain 'Barang', 'ItemBelanja',
 * dan 'Transaksi', namun kendali sesi kasir (katalog etalase, loop transaksi,
 * format Rupiah, header/footer, serta rekapitulasi shift) masih berupa fungsi
 * top-level prosedural di luar class. Pada Versi 3a30 ini, seluruh alur program
 * berevolusi menjadi Pure OOP Orchestration:
 *
 * 1. Penambahan Controller Object ('Class Kasir'):
 *    Sistem kini terdiri dari 4 class kolaboratif penuh tanpa fungsi bebas luar:
 *    - Class 'Barang'      : Entitas master produk toko, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Relasi asosiasi ke objek Barang & kalkulasi subtotal.
 *    - Class 'Transaksi'   : Relasi agregasi ItemBelanja, pelunasan, struk & ekspor.
 *    - Class 'Kasir'       : Controller sesi POS (kelola etalase, shift, & I/O).
 * 2. Pemisahan Public API (+) dan Private Helper Methods (-):
 *    Di Dart, visibilitas privat ditandai awalan underscore ('_'). Helper internal
 *    seperti '_inisialisasiKatalog()', '_buatNomorTransaksi()', '_bacaBilanganBulat()',
 *    '_konfirmasiLanjutSesi()', dan '_formatRupiah()' disembunyikan dari publik.
 * 3. Shift State Encapsulation:
 *    Status operasional shift ('_prefixTransaksi', '_etalase',
 *    '_totalPelangganTerlayani', '_totalOmsetShift', '_scanner') terenkapsulasi
 *    rapat sebagai field privat milik objek 'Kasir'.
 * 4. Komparasi C++ (Aturan 13):
 *    - Berbeda dengan C++ yang membutuhkan 'std::shared_ptr<Barang>' dan
 *      'std::vector<Barang>', Dart memakai reference semantics otomatis di Heap
 *      dengan Garbage Collector (GC) serta Sound Null Safety.
 *    - 'Stdin' dari pustaka 'dart:io' menggantikan aliran masukan 'std::cin',
 *      sementara 'StringBuffer' menggantikan 'std::ostringstream'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG11 : Biskuit Kelapa Kaleng 450 g            (Makanan Ringan)     - Rp 25.000 | Stok: 20
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg           (Sembako)            - Rp 12.000 | Stok: 35
 *    - BRG13 : Kecap Manis Botol 600 ml               (Bumbu Dapur)        - Rp 21.000 | Stok: 30
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
 * 6. Ultra-Clean Main Architecture (<= 15 Baris Kode):
 *    Fungsi 'main()' cukup menginstansiasi 'Kasir('TRX261130-')' dan memanggil
 *    'jalankanShift()' tanpa satu pun fungsi prosedural bebas di luar class.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Effective Dart Style Guide resmi dari Google:
 * - Nama Class      : PascalCase / UpperCamelCase -> Barang, ItemBelanja, Transaksi, Kasir
 *   (Alasan: membedakan tipe blueprint class dari objek instansi secara instan)
 * - Method/Variabel : lowerCamelCase -> jalankanShift, prosesSatuPelanggan
 *   (Alasan: standar wajib ekosistem Dart & Flutter)
 * - Konstanta       : lowerCamelCase -> namaPengembang, versiProgram
 *   (Catatan komparasi: berbeda dari UPPER_SNAKE_CASE di C++, Effective Dart
 *   memakai lowerCamelCase untuk const demi konsistensi antar-identifier)
 * - Enkapsulasi     : awalan underscore ('_') -> _etalase, _bacaBilanganBulat
 *   (Alasan: Dart menandai anggota library-private melalui awalan '_')
 * ============================================================================
 */

import 'dart:convert'; // Encoding utf8 eksplisit untuk ekspor berkas nota lintas OS
import 'dart:io';      // Pustaka inti I/O terminal (Stdin/stdout) & File (padanan <iostream> + <fstream> C++)

// ============================================================================
// KONFIGURASI IDENTITAS TAMPILAN (Konstanta Read-Only, Bukan State Transaksi)
// ============================================================================
const String namaPengembang = 'Rakhmat Dedi G';
const String versiProgram = 'Versi 3a30';
const String namaMahasiswa = 'Budi Santoso';
const String npmMahasiswa = '22081010099';
const String kelasMahasiswa = 'IF-26-PBO';

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Komparasi C++: Di Dart, konstruktor memakai 'this._kode' langsung pada daftar
// parameter dan initializer list ': _harga = ...' mirip C++ member initializer.

class Barang {
  final String _kode;
  final String _nama;
  final String _kategori;
  final int _harga;
  int _stok;

  Barang(this._kode, this._nama, this._kategori, int harga, int stok)
      : _harga = harga < 0 ? 0 : harga,
        _stok = stok < 0 ? 0 : stok;

  String _formatRupiah(int nominal) {
    if (nominal == 0) {
      return '0';
    }
    final bool negatif = nominal < 0;
    final String teksAngka = nominal.abs().toString();
    final StringBuffer terbalik = StringBuffer();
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

  // Accessor Methods (Getters)
  String getKode() => _kode;
  String getNama() => _nama;
  String getKategori() => _kategori;
  int getHarga() => _harga;
  int getStok() => _stok;

  // Mutator Method (Setter) dengan penjaga agar stok tidak bernilai negatif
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

  // Mencetak satu baris info produk pada tabel etalase (lebar nama produk 40 karakter)
  void tampilkanBaris(int noUrut) {
    final String no = noUrut.toString().padLeft(2);
    final String kd = _kode.padRight(6);
    final String nm = _nama.padRight(40);
    final String kat = _kategori.padRight(18);
    final String hrg = _formatRupiah(_harga).padLeft(9);
    final String stk = _stok.toString().padLeft(4);
    print('| $no | $kd | $nm | $kat | Rp $hrg | $stk |');
  }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Komparasi C++: Di C++, ItemBelanja perlu std::shared_ptr<Barang>; di Dart,
// field 'final Barang _barang' otomatis menunjuk objek fisik di heap dengan GC.

class ItemBelanja {
  final Barang _barang;
  int _kuantitas;

  ItemBelanja(this._barang, int kuantitas)
      : _kuantitas = kuantitas < 0 ? 0 : kuantitas;

  String _formatRupiah(int nominal) {
    if (nominal == 0) {
      return '0';
    }
    final bool negatif = nominal < 0;
    final String teksAngka = nominal.abs().toString();
    final StringBuffer terbalik = StringBuffer();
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

  Barang getBarang() => _barang;
  int getKuantitas() => _kuantitas;

  void setKuantitas(int kuantitasBaru) {
    if (kuantitasBaru > 0) {
      _kuantitas = kuantitasBaru;
    }
  }

  // Message Passing / Delegation: ItemBelanja meminta harga ke objek Barang asli
  int hitungSubtotal() {
    return _barang.getHarga() * _kuantitas;
  }

  // Mencetak 1 baris ringkasan item keranjang belanja (lebar nama 40 karakter)
  void tampilkanBarisItem(int noUrut) {
    final String nm = _barang.getNama().padRight(40);
    final String qty = _kuantitas.toString().padLeft(3);
    final String hrg = _formatRupiah(_barang.getHarga()).padLeft(7);
    final String sub = _formatRupiah(hitungSubtotal()).padLeft(9);
    print('$noUrut. $nm x $qty @ Rp $hrg = Rp $sub');
  }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi mengelola koleksi List<ItemBelanja> (padanan std::vector C++),
// menghitung total, memvalidasi uang tunai, melunasi stok, & mengekspor nota.

class Transaksi {
  final String _noTransaksi;
  final List<ItemBelanja> _daftarItem = <ItemBelanja>[];
  int _uangBayar = 0;

  Transaksi(this._noTransaksi);

  String _formatRupiah(int nominal) {
    if (nominal == 0) {
      return '0';
    }
    final bool negatif = nominal < 0;
    final String teksAngka = nominal.abs().toString();
    final StringBuffer terbalik = StringBuffer();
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

  void _cetakGarisPemisah(String karakter, int panjang) {
    print(karakter * panjang);
  }

  // Helper privat DRY: menulis ke stdout atau StringBuffer (padanan std::ostream&)
  void _tulisRingkasanPembayaran(StringSink sink) {
    sink.writeln('Total Tagihan         : Rp ${_formatRupiah(hitungTotalTagihan())}');
    sink.writeln('Uang Dibayar          : Rp ${_formatRupiah(_uangBayar)}');
    sink.writeln('Uang Kembalian        : Rp ${_formatRupiah(hitungKembalian())}');
  }

  String getNoTransaksi() => _noTransaksi;
  List<ItemBelanja> getDaftarItem() => List<ItemBelanja>.unmodifiable(_daftarItem);
  int getUangBayar() => _uangBayar;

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
      // identical() memastikan kedua referensi menunjuk objek fisik yang sama di heap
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

  void prosesPelunasan() {
    if (!isPembayaranCukup()) {
      return;
    }
    for (final ItemBelanja item in _daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
  }

  void cetakRingkasanKeranjang() {
    print('\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):');
    _cetakGarisPemisah('-', 78);
    for (int i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    _cetakGarisPemisah('-', 78);
    print('TOTAL TAGIHAN BELANJA : Rp ${_formatRupiah(hitungTotalTagihan())}');
  }

  void cetakStruk() {
    print('\n${'=' * 78}');
    print('                    STRUK PEMBELIAN WARUNG MAKMUR JAYA');
    _cetakGarisPemisah('=', 78);
    print('No. Transaksi         : $_noTransaksi');
    print('Waktu Transaksi       : 30/11/2026 14:00 WIB');
    _cetakGarisPemisah('-', 78);
    for (int i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    _cetakGarisPemisah('-', 78);
    _tulisRingkasanPembayaran(stdout);
    _cetakGarisPemisah('=', 78);
  }

  void eksporNotaBerkas(String namaBerkas) {
    final StringBuffer berkas = StringBuffer();
    berkas.writeln('==============================================================================');
    berkas.writeln('                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN');
    berkas.writeln('       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
    berkas.writeln('==============================================================================');
    berkas.writeln('No. Transaksi         : $_noTransaksi');
    berkas.writeln('Waktu Transaksi       : 30/11/2026 14:00 WIB');
    berkas.writeln('Kasir / Engine        : PBO $versiProgram (Barang, ItemBelanja, Transaksi, Kasir)');
    berkas.writeln('Identitas             : $namaPengembang | $namaMahasiswa ($npmMahasiswa / $kelasMahasiswa)');
    berkas.writeln('------------------------------------------------------------------------------');
    berkas.writeln('${'Nama Barang'.padRight(40)}| ${'Qty'.padLeft(3)} | ${'Harga'.padRight(12)} | ${'Subtotal'.padRight(13)}');
    berkas.writeln('------------------------------------------------------------------------------');
    for (final ItemBelanja item in _daftarItem) {
      final Barang b = item.getBarang();
      final String nm = b.getNama().padRight(40);
      final String qty = item.getKuantitas().toString().padLeft(3);
      final String hrg = _formatRupiah(b.getHarga()).padLeft(9);
      final String sub = _formatRupiah(item.hitungSubtotal()).padLeft(10);
      berkas.writeln('$nm| $qty | Rp $hrg | Rp $sub');
    }
    berkas.writeln('------------------------------------------------------------------------------');
    _tulisRingkasanPembayaran(berkas);
    berkas.writeln('==============================================================================');
    berkas.writeln('     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.');
    berkas.writeln('                      Terima Kasih Atas Kunjungan Anda!');

    try {
      File(namaBerkas).writeAsStringSync(berkas.toString(), encoding: utf8);
      print("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'");
    } on FileSystemException {
      print("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.");
    }
  }
}

// ============================================================================
// CLASS 4: KASIR (CONTROLLER SESI POS & PURE OOP ORCHESTRATION)
// ============================================================================
// Fitur Baru (Aturan 21): Class Kasir bertindak sebagai Controller (pola MVC)
// yang membungkus state operasional shift ('_etalase', '_totalPelangganTerlayani',
// '_totalOmsetShift', '_scanner') dan memisahkan Public API vs Private Helpers ('_').

class Kasir {
  final String _prefixTransaksi;
  final List<Barang> _etalase = <Barang>[];
  int _totalPelangganTerlayani = 0;
  int _totalOmsetShift = 0;
  final Stdin _scanner = stdin;
  bool _inputEof = false;

  Kasir(this._prefixTransaksi) {
    _inisialisasiKatalog();
  }

  // Accessor Methods (Getters)
  String getPrefixTransaksi() => _prefixTransaksi;
  List<Barang> getEtalase() => List<Barang>.unmodifiable(_etalase);
  int getTotalPelangganTerlayani() => _totalPelangganTerlayani;
  int getTotalOmsetShift() => _totalOmsetShift;

  // Private Helper Methods (-) — ditandai awalan '_' (library-private Dart)
  void _inisialisasiKatalog() {
    _etalase
      ..clear()
      ..addAll(<Barang>[
        Barang('BRG11', 'Biskuit Kelapa Kaleng 450 g', 'Makanan Ringan', 25000, 20),
        Barang('BRG04', 'Tepung Terigu Serbaguna 1 kg', 'Sembako', 12000, 35),
        Barang('BRG13', 'Kecap Manis Botol 600 ml', 'Bumbu Dapur', 21000, 30),
        Barang('BRG16', 'Sampo Rambut Anti Ketombe Botol 160 ml', 'Perlengkapan Mandi', 24000, 25),
      ]);
  }

  String _buatNomorTransaksi(int urutan) {
    return '$_prefixTransaksi${urutan.toString().padLeft(3, '0')}';
  }

  // Pembaca bilangan bulat aman via Stdin.readLineSync() + int.tryParse()
  int? _bacaBilanganBulat() {
    final String? baris = _scanner.readLineSync();
    if (baris == null) {
      _inputEof = true;
      return null;
    }
    _inputEof = false;
    return int.tryParse(baris.trim());
  }

  bool _konfirmasiLanjutSesi() {
    stdout.write('\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ');
    final int? pilihan = _bacaBilanganBulat();
    return pilihan == 1;
  }

  String _formatRupiah(int nominal) {
    if (nominal == 0) {
      return '0';
    }
    final bool negatif = nominal < 0;
    final String teksAngka = nominal.abs().toString();
    final StringBuffer terbalik = StringBuffer();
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

  void _cetakGarisPemisah(String karakter, int panjang) {
    print(karakter * panjang);
  }

  // Public Service Methods (+)
  void tampilkanHeaderProgram() {
    _cetakGarisPemisah('=', 80);
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)');
    print('       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)');
    print('       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
    _cetakGarisPemisah('=', 80);
    print('Identitas Pengembang : $namaPengembang');
    _cetakGarisPemisah('-', 80);
    print('Identitas Mahasiswa  :');
    print('Nama          : $namaMahasiswa');
    print('NPM           : $npmMahasiswa');
    print('Kelas         : $kelasMahasiswa');
    print('Versi Program : $versiProgram');
    _cetakGarisPemisah('-', 80);
  }

  void tampilkanFooterProgram() {
    _cetakGarisPemisah('=', 80);
    print('         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA');
    print('         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.');
    print('Pengembang : $namaPengembang');
    print('Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa');
    print('Versi Program : $versiProgram');
    _cetakGarisPemisah('=', 80);
  }

  void tampilkanTabelEtalase() {
    print('\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):');
    _cetakGarisPemisah('-', 101);
    print('| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |');
    _cetakGarisPemisah('-', 101);
    for (int i = 0; i < _etalase.length; i++) {
      _etalase[i].tampilkanBaris(i + 1);
    }
    _cetakGarisPemisah('-', 101);
  }

  int prosesSatuPelanggan(int noUrutTransaksi) {
    print('\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi <<<');
    final Transaksi trx = Transaksi(_buatNomorTransaksi(noUrutTransaksi));

    // Loop entri produk ke keranjang belanja milik objek Transaksi
    while (true) {
      tampilkanTabelEtalase();
      stdout.write('Pilih Nomor Barang (1-${_etalase.length}) atau 0 untuk Selesai: ');

      final int? pilihan = _bacaBilanganBulat();
      if (pilihan == null) {
        if (_inputEof) {
          return 0;
        }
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

      if (pilihan < 1 || pilihan > _etalase.length) {
        print('[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${_etalase.length}.');
        continue;
      }

      final Barang target = _etalase[pilihan - 1];
      stdout.write('Masukkan Kuantitas Beli untuk [${target.getNama()}]: ');

      final int? qty = _bacaBilanganBulat();
      if (qty == null) {
        if (_inputEof) {
          return 0;
        }
        print('[GALAT] Kuantitas harus bilangan bulat positif!');
        continue;
      }

      if (qty <= 0) {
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
      final int? bayar = _bacaBilanganBulat();
      if (bayar == null) {
        if (_inputEof) {
          return 0;
        }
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
      print('[PERINGATAN] Uang kurang sebesar Rp ${_formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.');
    }

    // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
    trx.prosesPelunasan();
    trx.cetakStruk();
    trx.eksporNotaBerkas('struk_${trx.getNoTransaksi()}.txt');

    return trx.hitungTotalTagihan();
  }

  void tampilkanRekapitulasiShift() {
    print('\n${'=' * 80}');
    print('           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK');
    _cetakGarisPemisah('=', 80);
    print('Total Pelanggan Terlayani : $_totalPelangganTerlayani Orang');
    print('Total Omset Penjualan     : Rp ${_formatRupiah(_totalOmsetShift)}');
    print('\nSTATUS SISA STOK PADA OBJEK ETALASE:');
    _cetakGarisPemisah('-', 91);
    print('| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |');
    _cetakGarisPemisah('-', 91);
    for (int i = 0; i < _etalase.length; i++) {
      final Barang b = _etalase[i];
      final String no = (i + 1).toString().padLeft(2);
      final String kd = b.getKode().padRight(6);
      final String nm = b.getNama().padRight(40);
      final String kat = b.getKategori().padRight(18);
      final String stk = b.getStok().toString().padLeft(9);
      print('| $no | $kd | $nm | $kat | $stk |');
    }
    _cetakGarisPemisah('-', 91);
  }

  void jalankanShift() {
    tampilkanHeaderProgram();
    do {
      _totalPelangganTerlayani++;
      _totalOmsetShift += prosesSatuPelanggan(_totalPelangganTerlayani);
    } while (_konfirmasiLanjutSesi());
    tampilkanRekapitulasiShift();
    tampilkanFooterProgram();
  }
}

// ============================================================================
// FUNGSI UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
// ============================================================================
void main() {
  final Kasir mesinKasir = Kasir('TRX261130-');
  mesinKasir.jalankanShift();
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> Kasir('TRX261130-') [konstruktor memanggil _inisialisasiKatalog()]
 *           -> jalankanShift()
 *              -> tampilkanHeaderProgram()
 *              -> Loop Sesi Kasir (do-while):
 *                 a. _totalPelangganTerlayani++
 *                 b. prosesSatuPelanggan(noUrut) -> buat Transaksi('TRX261130-00N')
 *                 c. Loop Keranjang: tampilkanTabelEtalase() -> validasi input & stok
 *                    -> trx.tambahItem(Barang, qty)
 *                 d. trx.cetakRingkasanKeranjang() & validasi pembayaran tunai
 *                 e. trx.prosesPelunasan() [memotong stok objek Barang asli di heap]
 *                 f. trx.cetakStruk() & trx.eksporNotaBerkas('struk_TRX...txt')
 *                 g. _konfirmasiLanjutSesi()
 *              -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *              -> tampilkanFooterProgram() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Pembeda Bahasa Dart vs C++ (Aturan 13 & 21):
 *    - Enkapsulasi Controller ('Class Kasir') & Library-Private ('_'):
 *      * Pada 3a20, fungsi orkestrator masih berdiri bebas di luar class. Pada
 *        3a30, seluruh alur berpindah menjadi method di dalam 'Kasir', dengan
 *        awalan '_' untuk menyembunyikan helper internal seperti '_bacaBilanganBulat'.
 *      * Berbeda dengan 'private:' di C++ yang membatasi akses per-class, '_'
 *        di Dart membatasi akses di level library/berkas, sedangkan antar-class di
 *        berkas berbeda tetap terkunci penuh.
 *    - Field 'final' & Aturan Effective Dart ('prefer_final_fields'):
 *      * Properti objek yang referensinya tidak diganti ulang ('_prefixTransaksi',
 *        '_etalase', '_scanner') ditandai 'final' agar lolos 'dart analyze' bersih.
 *      * Getter 'getEtalase()' mengembalikan 'List<Barang>.unmodifiable(_etalase)'
 *        sebagai padanan 'const std::vector<Barang>&' di C++.
 *    - Cascade Notation ('..') pada '_inisialisasiKatalog()':
 *      * Sintaks '_etalase..clear()..addAll(...)' memanggil beberapa method pada
 *        objek yang sama secara berantai tanpa mengulang nama variabel.
 *    - Penulisan Berkas UTF-8 dengan EOL '\n' Konsisten:
 *      * 'StringBuffer.writeln()' di Dart selalu menulis '\n' (LF), dan
 *        'File.writeAsStringSync(..., encoding: utf8)' menghasilkan berkas nota
 *        yang identik byte-per-byte dengan bahasa lain.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Membiarkan fungsi bebas di luar class (seperti 'formatRupiah()' top-level):
 *      melanggar prinsip Pure OOP Orchestration pada Versi 3a30.
 *    - Membuat method privat '_' yang tidak pernah dipanggil di berkas:
 *      'dart analyze' akan memunculkan peringatan 'unused_element'.
 *    - Lupa menandai field tidak-berubah sebagai 'final': memicu lint
 *      'prefer_final_fields' atau membuka peluang mutasi tidak sengaja.
 *    - Mengembalikan '_etalase' mentah pada getter tanpa 'List.unmodifiable':
 *      memungkinkan pemanggil luar memanggil '.add()' atau '.clear()' pada etalase.
 *    - Menaruh logika transaksi panjang di 'main()': melanggar batas <= 15 baris.
 * ============================================================================
 */
