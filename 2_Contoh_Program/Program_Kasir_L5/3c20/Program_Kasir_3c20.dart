/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c20 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c20.dart
 * Versi Program : Versi 3c20 (Polimorfisme Dinamis: @override & Dynamic Dispatch)
 *
 * Deskripsi & Evolusi dari Versi 3c10 ke Versi 3c20:
 * Pada Versi 3c20 ini, fokus berpindah dari simulasi Overloading (statis) ke
 * Polimorfisme Dinamis (`@override` & Dynamic Method Dispatch saat runtime):
 * 1. Kontrak Polimorfik pada Superclass `Barang`:
 *    - `isLayakJual()`     : aturan dasar (stok > 0).
 *    - `hitungHargaJual()` : aturan dasar (mengembalikan harga normal).
 * 2. Override pada `BarangKonsumsi` (referensi tanggal shift: 01-12-2026):
 *    - Jika sudah lewat kedaluwarsa (`sisaHari < 0`), `isLayakJual()` = false.
 *    - Jika mendekati kedaluwarsa (`0 <= sisaHari <= 14`), `hitungHargaJual()`
 *      memberi diskon obral cepat 20% (`(harga * 80) ~/ 100`).
 * 3. Override pada `BarangRumahTangga`:
 *    - Jika kemasan `RUSAK_BERAT`, `isLayakJual()` = false.
 *    - Jika kemasan `RUSAK_RINGAN`, `hitungHargaJual()` memberi diskon 15%
 *      (`(harga * 85) ~/ 100`).
 * 4. Pemanggilan Polimorfik tanpa `is`:
 *    - `ItemBelanja.hitungSubtotal()` memanggil `barang.hitungHargaJual()`.
 *    - `Transaksi.tambahItem()` memanggil `barang.isLayakJual()`.
 * 5. Katalog Master Dosen (4 Produk Uji Skenario Lengkap):
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg      (BarangKonsumsi, LAYAK, Rp 68.000)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg     (BarangKonsumsi, DISKON 20%, Rp 22.400)
 *    - BRG16 : Sampo Rambut Anti Ketombe 160 ml   (BarangRumahTangga, DISKON 15%, Rp 20.400)
 *    - BRG09 : Air Mineral Galon 19 L             (BarangKonsumsi, TIDAK LAYAK / Expired)
 *
 * Komparasi Singkat dengan C++ / Java:
 * - Di Dart, semua instance method bersifat virtual secara default (seperti Java)
 *   sehingga langsung mendukung dynamic method dispatch tanpa keyword `virtual`
 *   atau `open`. Anotasi `@override` digunakan untuk mengaktifkan pemeriksaan
 *   kompilator/analyzer bahwa signature method benar-benar menimpa superclass.
 * - Pembagian bilangan bulat wajib memakai operator `~/` (bukan `/`, karena `/`
 *   di Dart mengembalikan `double`).
 *
 * Standar Penamaan Internasional (Effective Dart - Google):
 * - Class : UpperCamelCase / PascalCase (`BarangKonsumsi`, `BarangRumahTangga`)
 * - Method/Variabel/Konstanta : lowerCamelCase (`isLayakJual`, `hitungHargaJual`, `tanggalReferensi`)
 * ============================================================================
 */

import 'dart:io';

// ============================================================================
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA (DYNAMIC DISPATCH)
// ============================================================================

class Barang {
  String kode;
  String nama;
  String kategori;
  int harga;
  int stok;

  static String formatRupiah(int nominal) {
    if (nominal == 0) return '0';
    final bool negatif = nominal < 0;
    final String teksAngka = (negatif ? -nominal : nominal).toString();
    final List<String> hasilTerbalik = [];
    int penghitungDigit = 0;

    for (int i = teksAngka.length - 1; i >= 0; i--) {
      hasilTerbalik.add(teksAngka[i]);
      penghitungDigit++;
      if (penghitungDigit % 3 == 0 && i > 0) {
        hasilTerbalik.add('.');
      }
    }
    final String hasil = hasilTerbalik.reversed.join('');
    return negatif ? '-$hasil' : hasil;
  }

  Barang(this.kode, this.nama, this.kategori, int hargaAwal, int stokAwal)
      : harga = hargaAwal < 0 ? 0 : hargaAwal,
        stok = stokAwal < 0 ? 0 : stokAwal;

  String getKode() => kode;
  String getNama() => nama;
  String getKategori() => kategori;
  int getHarga() => harga;
  int getStok() => stok;

  void setStok(int stokBaru) {
    if (stokBaru >= 0) stok = stokBaru;
  }

  bool isStokCukup(int kuantitas) => kuantitas > 0 && kuantitas <= stok;

  void kurangiStok(int kuantitas) {
    if (isStokCukup(kuantitas)) stok -= kuantitas;
  }

  // KONTRAK POLIMORFIK #1: Apakah produk ini boleh dijual? (akan di-@override subclass)
  bool isLayakJual() => stok > 0;

  // KONTRAK POLIMORFIK #2: Berapa harga jual aktual produk ini? (akan di-@override subclass)
  int hitungHargaJual() => harga;

  // KONTRAK POLIMORFIK #3: Label status penjualan pada tabel etalase
  String getLabelStatusJual() => isLayakJual() ? 'LAYAK' : 'TIDAK LAYAK';

  String getJenisSubclass() => 'Barang';

  void tampilkanBaris(int noUrut) {
    print(
      '| ${noUrut.toString().padLeft(2)} | ${kode.padRight(6)} | ${nama.padRight(44)} | '
      '${getJenisSubclass().padRight(17)} | Rp ${formatRupiah(hitungHargaJual()).padLeft(9)} | '
      '${stok.toString().padLeft(4)} | ${getLabelStatusJual().padRight(11)} |',
    );
  }

  void tampilkanDetail() {
    print('Kode            : $kode');
    print('Nama            : $nama');
    print('Kategori        : $kategori');
    print(
      'Harga Normal    : Rp ${formatRupiah(harga)}'
      ' | Harga Jual: Rp ${formatRupiah(hitungHargaJual())}'
      ' | Stok: $stok',
    );
  }
}

class BarangKonsumsi extends Barang {
  // Tanggal referensi deterministik sesuai tanggal shift (Gregorian UTC bebas DST)
  static final DateTime tanggalReferensi = DateTime.utc(2026, 12, 1);

  final String _tanggalKadaluarsa;

  BarangKonsumsi(
    super.kode,
    super.nama,
    super.kategori,
    super.harga,
    super.stok,
    this._tanggalKadaluarsa,
  );

  String getTanggalKadaluarsa() => _tanggalKadaluarsa;

  int hitungSisaHari() {
    final m = RegExp(r'^(\d{2})-(\d{2})-(\d{4})$').firstMatch(_tanggalKadaluarsa);
    if (m == null) return 0x7FFFFFFFFFFFFFFF;
    final d = int.parse(m.group(1)!);
    final mo = int.parse(m.group(2)!);
    final y = int.parse(m.group(3)!);
    final tglExp = DateTime.utc(y, mo, d);
    if (tglExp.year != y || tglExp.month != mo || tglExp.day != d) {
      return 0x7FFFFFFFFFFFFFFF;
    }
    return tglExp.difference(tanggalReferensi).inDays;
  }

  bool isMendekatiKadaluarsa(int sisaHariAmbang) {
    final sisa = hitungSisaHari();
    return sisa >= 0 && sisa <= sisaHariAmbang;
  }

  // @override POLIMORFIK: Tidak layak jual jika stok habis ATAU sudah lewat kadaluarsa (< 0 hari)
  @override
  bool isLayakJual() => super.isLayakJual() && hitungSisaHari() >= 0;

  // @override POLIMORFIK: Diskon obral cepat 20% jika masih layak & sisa hari <= 14
  @override
  int hitungHargaJual() {
    if (isLayakJual() && hitungSisaHari() <= 14) {
      return (harga * 80) ~/ 100;
    }
    return harga;
  }

  @override
  String getLabelStatusJual() {
    if (!isLayakJual()) {
      return 'TIDAK LAYAK';
    }
    if (hitungSisaHari() <= 14) {
      return 'DISKON 20%';
    }
    return 'LAYAK';
  }

  @override
  String getJenisSubclass() => 'BarangKonsumsi';

  @override
  void tampilkanDetail() {
    print('[Konsumsi] $kode - $nama');
    print(
      'Harga Normal    : Rp ${Barang.formatRupiah(harga)}'
      ' | Harga Jual: Rp ${Barang.formatRupiah(hitungHargaJual())}'
      ' | Stok: $stok',
    );
    print('Tgl. Kadaluarsa : $_tanggalKadaluarsa | Status Jual: ${getLabelStatusJual()}');
    if (!isLayakJual()) {
      print('[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!');
    } else if (isMendekatiKadaluarsa(14)) {
      print('[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!');
    }
  }
}

class BarangRumahTangga extends Barang {
  String _kondisiKemasan;

  static bool _isKondisiValid(String kondisi) =>
      kondisi == 'BAIK' || kondisi == 'RUSAK_RINGAN' || kondisi == 'RUSAK_BERAT';

  BarangRumahTangga(
    super.kode,
    super.nama,
    super.kategori,
    super.harga,
    super.stok, [
    String kondisiKemasan = 'BAIK',
  ]) : _kondisiKemasan = _isKondisiValid(kondisiKemasan) ? kondisiKemasan : 'BAIK';

  String getKondisiKemasan() => _kondisiKemasan;

  void setKondisiKemasan(String kondisi) {
    if (_isKondisiValid(kondisi)) _kondisiKemasan = kondisi;
  }

  // @override POLIMORFIK: Kemasan RUSAK_BERAT tidak layak dijual ke konsumen
  @override
  bool isLayakJual() => super.isLayakJual() && _kondisiKemasan != 'RUSAK_BERAT';

  // @override POLIMORFIK: Kemasan RUSAK_RINGAN mendapat potongan harga 15%
  @override
  int hitungHargaJual() {
    if (_kondisiKemasan == 'RUSAK_RINGAN') {
      return (harga * 85) ~/ 100;
    }
    return harga;
  }

  @override
  String getLabelStatusJual() {
    if (!isLayakJual()) {
      return 'TIDAK LAYAK';
    }
    if (_kondisiKemasan == 'RUSAK_RINGAN') {
      return 'DISKON 15%';
    }
    return 'LAYAK';
  }

  @override
  String getJenisSubclass() => 'BarangRumahTangga';

  @override
  void tampilkanDetail() {
    print('[Rumah Tangga] $kode - $nama');
    print(
      'Harga Normal    : Rp ${Barang.formatRupiah(harga)}'
      ' | Harga Jual: Rp ${Barang.formatRupiah(hitungHargaJual())}'
      ' | Stok: $stok',
    );
    print('Kondisi Kemasan : $_kondisiKemasan | Status Jual: ${getLabelStatusJual()}');
    if (_kondisiKemasan == 'RUSAK_RINGAN') {
      print('[PROMO] Kemasan rusak ringan: otomatis diskon 15%!');
    } else if (_kondisiKemasan == 'RUSAK_BERAT') {
      print('[DITOLAK] Kemasan rusak berat, dilarang dijual!');
    }
  }
}

// ============================================================================
// HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

class Pelanggan {
  String idPelanggan;
  String namaPelanggan;

  Pelanggan(this.idPelanggan, this.namaPelanggan);

  String getIdPelanggan() => idPelanggan;
  String getNamaPelanggan() => namaPelanggan;
  String getJenisPelanggan() => 'Pelanggan';
  int hitungPoinBaru(int totalBelanja) => 0;
  int prosesPoinBelanja(int totalBelanja) => 0;
  String getRingkasanStatus() => '$namaPelanggan [${getJenisPelanggan()}]';
  void tampilkanInfo() => print('$idPelanggan | $namaPelanggan | Tipe: ${getJenisPelanggan()}');
}

class PelangganReguler extends Pelanggan {
  PelangganReguler(super.idPelanggan, super.namaPelanggan);

  @override
  String getJenisPelanggan() => 'Reguler';

  @override
  int hitungPoinBaru(int totalBelanja) => 0;

  @override
  void tampilkanInfo() {
    print(
      '| ${idPelanggan.padRight(8)} | ${namaPelanggan.padRight(16)} | '
      '${'Reguler'.padRight(10)} | ${'-'.padRight(14)} | ${'0 poin'.padLeft(10)} |',
    );
  }
}

class PelangganMember extends Pelanggan {
  static const int rupiahPerPoin = 100;
  static const int minRedeemPoin = 1000;

  final String _noMember;
  int _poin;

  PelangganMember(
    super.idPelanggan,
    super.namaPelanggan,
    this._noMember, [
    int poinAwal = 0,
  ]) : _poin = poinAwal < 0 ? 0 : poinAwal;

  String getNoMember() => _noMember;
  int getPoin() => _poin;

  @override
  String getJenisPelanggan() => 'Member';

  @override
  int hitungPoinBaru(int totalBelanja) => (totalBelanja < 0 ? 0 : totalBelanja) ~/ rupiahPerPoin;

  @override
  int prosesPoinBelanja(int totalBelanja) {
    final poinBaru = hitungPoinBaru(totalBelanja);
    _poin += poinBaru;
    return poinBaru;
  }

  @override
  String getRingkasanStatus() =>
      '$namaPelanggan [Member: $_noMember | Saldo Poin: ${Barang.formatRupiah(_poin)} poin]';

  @override
  void tampilkanInfo() {
    print(
      '| ${idPelanggan.padRight(8)} | ${namaPelanggan.padRight(16)} | '
      '${'Member'.padRight(10)} | ${_noMember.padRight(14)} | '
      '${Barang.formatRupiah(_poin).padLeft(5)} poin |',
    );
  }
}

// ============================================================================
// ITEMBELANJA & TRANSAKSI (DYNAMIC DISPATCH TANPA IS / INSTANCEOF)
// ============================================================================

class ItemBelanja {
  final Barang _barang;
  final int _kuantitas;

  ItemBelanja(this._barang, int kuantitas) : _kuantitas = kuantitas < 1 ? 1 : kuantitas;

  Barang getBarang() => _barang;
  int getKuantitas() => _kuantitas;

  // Memanggil hitungHargaJual() secara polimorfik — otomatis terdiskon jika berlaku!
  int hitungSubtotal() => _barang.hitungHargaJual() * _kuantitas;

  void tampilkanBarisItem(int noUrut) {
    print(
      '$noUrut. ${_barang.getNama().padRight(42)} x ${_kuantitas.toString().padLeft(3)} '
      '@ Rp ${Barang.formatRupiah(_barang.hitungHargaJual()).padLeft(7)} '
      '= Rp ${Barang.formatRupiah(hitungSubtotal()).padLeft(9)}',
    );
  }
}

class Transaksi {
  static const String namaPengembang = 'Rakhmat Dedi G';
  static const String versiProgram = 'Versi 3c20';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  final String _noTransaksi;
  final Pelanggan _pelanggan;
  final List<ItemBelanja> _daftarItem = [];
  int _uangBayar = 0;
  int _poinDidapat = 0;

  Transaksi(this._noTransaksi, this._pelanggan);

  static Barang? cariBarangByKode(String? kodeBarang, List<Barang>? etalase) {
    if (kodeBarang == null || etalase == null) return null;
    final kodeNormal = kodeBarang.trim().toUpperCase();
    for (final b in etalase) {
      if (b.getKode().toUpperCase() == kodeNormal) {
        return b;
      }
    }
    return null;
  }

  List<String> _buatRingkasanPembayaran() => [
        'Total Tagihan         : Rp ${Barang.formatRupiah(hitungTotalTagihan())}',
        'Uang Dibayar          : Rp ${Barang.formatRupiah(_uangBayar)}',
        'Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian())}',
        'Poin Transaksi Ini    : +${Barang.formatRupiah(_poinDidapat)} poin',
        'Status Pelanggan      : ${_pelanggan.getRingkasanStatus()}',
      ];

  String getNoTransaksi() => _noTransaksi;
  int getUangBayar() => _uangBayar;
  void setUangBayar(int nominal) => _uangBayar = nominal >= 0 ? nominal : 0;
  bool isKeranjangKosong() => _daftarItem.isEmpty;

  int hitungQtyDiKeranjang(Barang barang) {
    int total = 0;
    for (final item in _daftarItem) {
      if (identical(item.getBarang(), barang)) {
        total += item.getKuantitas();
      }
    }
    return total;
  }

  // Cek isLayakJual() secara polimorfik sebelum memeriksa stok!
  bool tambahItem(dynamic target, [int kuantitas = 1, List<Barang>? etalase]) {
    if (target is String) {
      final barangDitemukan = cariBarangByKode(target, etalase);
      if (barangDitemukan == null) return false;
      return tambahItem(barangDitemukan, kuantitas);
    }
    if (target is Barang) {
      if (kuantitas <= 0) return false;
      if (!target.isLayakJual()) return false;
      final totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(target);
      if (!target.isStokCukup(totalQtyBarangIni)) return false;
      _daftarItem.add(ItemBelanja(target, kuantitas));
      return true;
    }
    return false;
  }

  int hitungTotalTagihan() => _daftarItem.fold(0, (acc, item) => acc + item.hitungSubtotal());
  bool isPembayaranCukup() => _daftarItem.isNotEmpty && _uangBayar >= hitungTotalTagihan();

  int hitungKembalian() {
    final total = hitungTotalTagihan();
    return _uangBayar >= total ? _uangBayar - total : 0;
  }

  void prosesPelunasan() {
    if (!isPembayaranCukup()) return;
    for (final item in _daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
    _poinDidapat = _pelanggan.prosesPoinBelanja(hitungTotalTagihan());
  }

  void cetakRingkasanKeranjang() {
    print('\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):');
    print('-' * 82);
    for (int i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    print('-' * 82);
    print('TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(hitungTotalTagihan())}');
  }

  void cetakStruk() {
    print('');
    print('=' * 82);
    print('                    STRUK PEMBELIAN WARUNG MAKMUR JAYA');
    print('=' * 82);
    print('No. Transaksi         : $_noTransaksi');
    print('Waktu Transaksi       : 01/12/2026 11:00 WIB');
    print('Pelanggan             : ${_pelanggan.getNamaPelanggan()} (${_pelanggan.getJenisPelanggan()})');
    print('-' * 82);
    for (int i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    print('-' * 82);
    for (final baris in _buatRingkasanPembayaran()) {
      print(baris);
    }
    print('=' * 82);
  }

  void eksporNotaBerkas(String namaBerkas) {
    try {
      final out = <String>[
        '==================================================================================',
        '                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN',
        '       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung',
        '==================================================================================',
        'No. Transaksi         : $_noTransaksi',
        'Waktu Transaksi       : 01/12/2026 11:00 WIB',
        'Kasir / Engine        : PBO $versiProgram (Polimorfisme Dinamis: Dynamic Dispatch)',
        'Identitas             : $namaPengembang | $namaMahasiswa ($npmMahasiswa / $kelasMahasiswa)',
        '----------------------------------------------------------------------------------',
        '${'Nama Barang'.padRight(44)}| ${'Qty'.padLeft(3)} | ${'Harga'.padRight(12)} | ${'Subtotal'.padRight(13)}',
        '----------------------------------------------------------------------------------',
      ];
      for (final item in _daftarItem) {
        final b = item.getBarang();
        out.add(
          '${b.getNama().padRight(44)}| ${item.getKuantitas().toString().padLeft(3)} | '
          'Rp ${Barang.formatRupiah(b.hitungHargaJual()).padLeft(9)} | '
          'Rp ${Barang.formatRupiah(item.hitungSubtotal()).padLeft(10)}',
        );
      }
      out.add('----------------------------------------------------------------------------------');
      out.addAll(_buatRingkasanPembayaran());
      out.add('==================================================================================');
      out.add('     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.');
      out.add('                      Terima Kasih Atas Kunjungan Anda!');
      File(namaBerkas).writeAsStringSync('${out.join('\n')}\n');
      print("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'");
    } catch (_) {
      print("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.");
    }
  }
}

// ============================================================================
// KASIR CONTROLLER
// ============================================================================

class Kasir {
  static const String namaPengembang = 'Rakhmat Dedi G';
  static const String versiProgram = 'Versi 3c20';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  static const int _inputValid = 1;
  static const int _inputInvalid = 0;
  static const int _inputEof = -1;

  final String _prefixTransaksi;
  final List<Barang> _etalase = [];
  final List<Pelanggan> _daftarPelanggan = [];
  final List<String> _antrianToken = [];
  int _totalPelangganTerlayani = 0;
  int _totalOmsetShift = 0;

  Kasir(this._prefixTransaksi) {
    _inisialisasiKatalog();
    _inisialisasiPelanggan();
  }

  // 4 barang baseline mewakili: Normal, Diskon Dekat Kadaluarsa, Diskon Rusak Ringan, & Expired
  void _inisialisasiKatalog() {
    _etalase
      ..clear()
      ..addAll([
        BarangKonsumsi('BRG01', 'Beras Ramos Pandan Wangi 5 kg', 'Sembako', 68000, 25, '15-10-2027'),
        BarangKonsumsi('BRG05', 'Telur Ayam Broiler Negeri 1 kg', 'Sembako', 28000, 50, '10-12-2026'),
        BarangRumahTangga('BRG16', 'Sampo Rambut Anti Ketombe Botol 160 ml', 'Perlengkapan Mandi', 24000, 25, 'RUSAK_RINGAN'),
        BarangKonsumsi('BRG09', 'Air Mineral Galon 19 L', 'Minuman', 20000, 20, '01-11-2026'),
      ]);
  }

  void _inisialisasiPelanggan() {
    _daftarPelanggan
      ..clear()
      ..addAll([
        PelangganReguler('PLG-01', 'Ibu Sari'),
        PelangganMember('PLG-02', 'Pak Andi', 'MBR-2026-01', 1200),
        PelangganMember('PLG-03', 'Mba Rina', 'MBR-2026-02'),
      ]);
  }

  String _buatNomorTransaksi(int urutan) => '$_prefixTransaksi${urutan.toString().padLeft(3, '0')}';

  (int, int) _bacaBilanganBulat() {
    while (_antrianToken.isEmpty) {
      final baris = stdin.readLineSync();
      if (baris == null) return (_inputEof, 0);
      _antrianToken.addAll(baris.trim().split(RegExp(r'\s+')).where((e) => e.isNotEmpty));
    }
    final teks = _antrianToken.removeAt(0);
    final parsed = int.tryParse(teks);
    if (parsed == null) {
      _antrianToken.clear();
      return (_inputInvalid, 0);
    }
    return (_inputValid, parsed);
  }

  String? _bacaTokenTeks() {
    while (_antrianToken.isEmpty) {
      final baris = stdin.readLineSync();
      if (baris == null) return null;
      _antrianToken.addAll(baris.trim().split(RegExp(r'\s+')).where((e) => e.isNotEmpty));
    }
    return _antrianToken.removeAt(0);
  }

  bool _konfirmasiLanjutSesi() {
    stdout.write('\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ');
    final (st, pil) = _bacaBilanganBulat();
    return st == _inputValid && pil == 1;
  }

  void tampilkanHeaderProgram() {
    print('=' * 82);
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c20)');
    print('     PBO ENGINE: POLIMORFISME DINAMIS (@OVERRIDE & DYNAMIC METHOD DISPATCH)');
    print('       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
    print('=' * 82);
    print('Identitas Pengembang : $namaPengembang');
    print('-' * 82);
    print('Identitas Mahasiswa  :');
    print('Nama          : $namaMahasiswa');
    print('NPM           : $npmMahasiswa');
    print('Kelas         : $kelasMahasiswa');
    print('Versi Program : $versiProgram');
    print('-' * 82);
  }

  void tampilkanFooterProgram() {
    print('=' * 82);
    print('         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA');
    print('         Program Kasir 3c20 Selesai Dieksekusi dengan Bersih & Tertib.');
    print('Pengembang : $namaPengembang');
    print('Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa');
    print('Versi Program : $versiProgram');
    print('=' * 82);
  }

  void tampilkanDetailKatalog() {
    print('\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):');
    print('-' * 82);
    for (final b in _etalase) {
      b.tampilkanDetail();
      print('-' * 82);
    }
  }

  void tampilkanDaftarPelanggan() {
    print('\nDAFTAR PELANGGAN TERDAFTAR:');
    print('-' * 69);
    print('| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |');
    print('-' * 69);
    for (int i = 0; i < _daftarPelanggan.length; i++) {
      stdout.write('| ${(i + 1).toString().padLeft(2)} ');
      _daftarPelanggan[i].tampilkanInfo();
    }
    print('-' * 69);
  }

  void tampilkanTabelEtalase() {
    print('\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):');
    print('-' * 118);
    print('| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |');
    print('-' * 118);
    for (int i = 0; i < _etalase.length; i++) {
      _etalase[i].tampilkanBaris(i + 1);
    }
    print('-' * 118);
  }

  Pelanggan? _pilihPelanggan() {
    while (true) {
      tampilkanDaftarPelanggan();
      stdout.write('Pilih Nomor Pelanggan (1-${_daftarPelanggan.length}): ');
      final (st, pil) = _bacaBilanganBulat();
      if (st == _inputEof) return null;
      if (st == _inputInvalid || pil < 1 || pil > _daftarPelanggan.length) {
        print('[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-${_daftarPelanggan.length}.');
        continue;
      }
      return _daftarPelanggan[pil - 1];
    }
  }

  bool _tambahKeTransaksiDenganGuard(Transaksi trx, Barang target, int qty, String prefixOk) {
    if (!target.isLayakJual()) {
      print('[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!');
      return false;
    }
    if (!trx.tambahItem(target, qty)) {
      print('[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.');
      return false;
    }
    print(
      '[OK] $prefixOk$qty unit [${target.getNama()}]'
      ' @ Rp ${Barang.formatRupiah(target.hitungHargaJual())}'
      ' berhasil dimasukkan ke keranjang belanja.',
    );
    return true;
  }

  bool _tanganiModeCepatSatuUnit(Transaksi trx) {
    stdout.write('Pilih Nomor Barang Cepat 1 Unit (1-${_etalase.length}): ');
    final (st, pil) = _bacaBilanganBulat();
    if (st == _inputEof) return false;
    if (st == _inputInvalid || pil < 1 || pil > _etalase.length) {
      print('[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${_etalase.length}.');
      return true;
    }
    final target = _etalase[pil - 1];
    if (!target.isLayakJual()) {
      print('[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!');
      return true;
    }
    if (!trx.tambahItem(target)) {
      print('[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.');
      return true;
    }
    print(
      '[OK] (Overload 1 Unit) 1 unit [${target.getNama()}]'
      ' @ Rp ${Barang.formatRupiah(target.hitungHargaJual())}'
      ' berhasil dimasukkan ke keranjang belanja.',
    );
    return true;
  }

  bool _tanganiModeScanSku(Transaksi trx) {
    stdout.write('Masukkan Kode SKU Barang (misal BRG01): ');
    final kodeSku = _bacaTokenTeks();
    if (kodeSku == null) return false;
    final target = Transaksi.cariBarangByKode(kodeSku, _etalase);
    if (target == null) {
      print("[GALAT] Kode barang '$kodeSku' tidak ditemukan di etalase!");
      return true;
    }
    if (!target.isLayakJual()) {
      print('[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!');
      return true;
    }
    stdout.write('Masukkan Kuantitas Beli: ');
    final (stQty, qty) = _bacaBilanganBulat();
    if (stQty == _inputEof) return false;
    if (stQty == _inputInvalid || qty <= 0) {
      print('[GALAT] Kuantitas harus bilangan bulat positif!');
      return true;
    }
    if (!trx.tambahItem(kodeSku, qty, _etalase)) {
      print('[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.');
      return true;
    }
    print(
      '[OK] (Overload Scan SKU ${target.getKode()}) $qty unit [${target.getNama()}]'
      ' @ Rp ${Barang.formatRupiah(target.hitungHargaJual())}'
      ' berhasil dimasukkan ke keranjang belanja.',
    );
    return true;
  }

  int prosesSatuPelanggan(int noUrutTransaksi) {
    print('\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi <<<');
    final pelangganDipilih = _pilihPelanggan();
    if (pelangganDipilih == null) return 0;
    print('[INFO] Melayani: ${pelangganDipilih.getRingkasanStatus()}');

    final trx = Transaksi(_buatNomorTransaksi(noUrutTransaksi), pelangganDipilih);

    while (true) {
      tampilkanTabelEtalase();
      stdout.write('Pilih Nomor Barang (1-${_etalase.length}), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ');

      final (stPil, pilihan) = _bacaBilanganBulat();
      if (stPil == _inputEof) return 0;
      if (stPil == _inputInvalid) {
        print('[GALAT] Pilihan tidak valid! Masukkan angka bulat.');
        continue;
      }

      if (pilihan == 0) {
        if (trx.isKeranjangKosong()) {
          print('[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.');
          continue;
        }
        break;
      }

      if (pilihan == 9) {
        if (!_tanganiModeCepatSatuUnit(trx)) return 0;
        continue;
      }

      if (pilihan == 8) {
        if (!_tanganiModeScanSku(trx)) return 0;
        continue;
      }

      if (pilihan < 1 || pilihan > _etalase.length) {
        print('[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${_etalase.length}.');
        continue;
      }

      final target = _etalase[pilihan - 1];
      if (!target.isLayakJual()) {
        print('[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!');
        continue;
      }

      stdout.write('Masukkan Kuantitas Beli untuk [${target.getNama()}]: ');

      final (stQty, qty) = _bacaBilanganBulat();
      if (stQty == _inputEof) return 0;
      if (stQty == _inputInvalid || qty <= 0) {
        print('[GALAT] Kuantitas harus bilangan bulat positif!');
        continue;
      }

      _tambahKeTransaksiDenganGuard(trx, target, qty, '');
    }

    trx.cetakRingkasanKeranjang();

    while (true) {
      stdout.write('\nMasukkan Uang Tunai Pembayaran (Rp): ');
      final (stBayar, bayar) = _bacaBilanganBulat();
      if (stBayar == _inputEof) return 0;
      if (stBayar == _inputInvalid) {
        print('[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.');
        continue;
      }
      if (bayar < 0) {
        print('[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.');
        continue;
      }
      trx.setUangBayar(bayar);
      if (trx.isPembayaranCukup()) break;
      final kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
      print('[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.');
    }

    trx.prosesPelunasan();
    trx.cetakStruk();
    trx.eksporNotaBerkas('struk_${trx.getNoTransaksi()}.txt');
    return trx.hitungTotalTagihan();
  }

  void tampilkanRekapitulasiShift() {
    print('');
    print('=' * 82);
    print('       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN');
    print('=' * 82);
    print('Total Pelanggan Terlayani : $_totalPelangganTerlayani Orang');
    print('Total Omset Penjualan     : Rp ${Barang.formatRupiah(_totalOmsetShift)}');
    print('\nSTATUS SISA STOK PADA OBJEK ETALASE:');
    print('-' * 95);
    print('| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |');
    print('-' * 95);
    for (int i = 0; i < _etalase.length; i++) {
      final b = _etalase[i];
      print(
        '| ${(i + 1).toString().padLeft(2)} | ${b.getKode().padRight(6)} | ${b.getNama().padRight(44)} | '
        '${b.getKategori().padRight(18)} | ${b.getStok().toString().padLeft(9)} |',
      );
    }
    print('-' * 95);
    tampilkanDaftarPelanggan();
  }

  void jalankanShift() {
    tampilkanHeaderProgram();
    tampilkanDetailKatalog();
    do {
      _totalPelangganTerlayani++;
      _totalOmsetShift += prosesSatuPelanggan(_totalPelangganTerlayani);
    } while (_konfirmasiLanjutSesi());
    tampilkanRekapitulasiShift();
    tampilkanFooterProgram();
  }
}

void main() {
  final kasir = Kasir('TRX261201-');
  kasir.jalankanShift();
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Perbedaan Simulasi Overloading (3c10) vs Overriding & Dynamic Dispatch (3c20):
 *    - Pada 3c10, `tambahItem` memakai optional parameter & type check `is`.
 *    - Pada 3c20, seluruh method kontrak (`isLayakJual`, `hitungHargaJual`,
 *      `getLabelStatusJual`) di-override pada subclass dan dipanggil lewat
 *      referensi bertipe `Barang` tanpa pemeriksaan tipe manual `if (b is ...)`.
 *
 * 2. Kenapa `tanggalReferensi` Memakai `DateTime.utc(2026, 12, 1)`:
 *    - Perhitungan kalender Gregorian pada UTC menghilangkan pergeseran DST
 *      (Daylight Saving Time) sehingga `.inDays` selalu menghasilkan selisih hari
 *      eksak yang identik dengan Java/C++/PHP.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai operator `/` alih-alih `~/` pada `(harga * 80) ~/ 100` (Dart akan
 *      menolak assignment `double` ke return type `int`).
 *    - Lupa mengganti `barang.getHarga()` dengan `barang.hitungHargaJual()` di
 *      `ItemBelanja.hitungSubtotal()`, sehingga diskon dinamis tidak terhitung.
 * ============================================================================
 */
