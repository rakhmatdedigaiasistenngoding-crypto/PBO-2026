/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c30 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c30.dart
 * Versi Program : Versi 3c30 (Polimorfisme Lanjut: `is` & Type Promotion / Safe Downcasting)
 *
 * Deskripsi & Evolusi dari Versi 3c20 ke Versi 3c30:
 * Melanjutkan dynamic dispatch (3c20), Versi 3c30 mempraktikkan pemeriksaan
 * tipe runtime dengan `is` (setara `instanceof` di Java) sebelum type promotion:
 * 1. Downcasting Produk (`Transaksi.formatInfoKhususSubclass(Barang? b)`):
 *    - `BarangKonsumsi`    -> `[Info Konsumsi | Exp: <tanggalKadaluarsa>]`
 *    - `BarangRumahTangga` -> `[Info Rumah Tangga | Kemasan: <kondisiKemasan>]`
 *    - Dicetak langsung di bawah setiap item pada struk terminal & nota `.txt`.
 * 2. Downcasting Pelanggan (`Pelanggan` -> `PelangganMember`):
 *    - Menambahkan `PelangganMember.redeemPoin(int jumlahPoin)` dengan syarat
 *      minimal 1.000 poin (`minRedeemPoin`), `1 poin = Rp 1`.
 *    - `Kasir` & `Transaksi` memakai `is PelangganMember` / `is! PelangganMember`
 *      saat checkout untuk menawarkan penukaran poin langsung, lalu menghitung
 *      perolehan poin baru dari `hitungTotalAkhir()` setelah potongan poin.
 * 3. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG10 : Sirup Marjan Boudoin Cocopandan 460 ml (BarangKonsumsi, DISKON 20%)
 *    - BRG19 : Cairan Pencuci Piring Jeruk Nipis 750 ml (BarangRumahTangga, DISKON 15%)
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, TIDAK LAYAK)
 *
 * Komparasi Singkat dengan Java / C++:
 * - Di Dart, pemeriksaan `if (b is BarangKonsumsi)` pada variabel lokal/parameter
 *   otomatis memicu *type promotion* sehingga `b.getTanggalKadaluarsa()` dapat
 *   dipanggil langsung tanpa cast eksplisit `as`, sehingga bebas `TypeError`.
 * - Untuk field class (`_pelanggan`), Dart mensyaratkan penyalinan ke variabel
 *   lokal (`final p = _pelanggan;`) sebelum `is!` agar type promotion aktif.
 *
 * Standar Penamaan Internasional (Effective Dart - Google):
 * - Class : UpperCamelCase / PascalCase (`BarangKonsumsi`, `BarangRumahTangga`)
 * - Method/Variabel/Konstanta : lowerCamelCase (`redeemPoin`, `formatInfoKhususSubclass`, `hitungTotalAkhir`)
 * ============================================================================
 */

import 'dart:io';

// ============================================================================
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA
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

  bool isLayakJual() => stok > 0;
  int hitungHargaJual() => harga;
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

  @override
  bool isLayakJual() => super.isLayakJual() && hitungSisaHari() >= 0;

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

  @override
  bool isLayakJual() => super.isLayakJual() && _kondisiKemasan != 'RUSAK_BERAT';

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

  // Method khusus subclass: menukar poin menjadi potongan tagihan (1 poin = Rp 1)
  int redeemPoin(int jumlahPoin) {
    if (jumlahPoin <= 0 || jumlahPoin < minRedeemPoin || jumlahPoin > _poin) {
      return 0;
    }
    _poin -= jumlahPoin;
    return jumlahPoin;
  }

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
// ITEMBELANJA & TRANSAKSI (IS & SAFE DOWNCASTING / TYPE PROMOTION)
// ============================================================================

class ItemBelanja {
  final Barang _barang;
  final int _kuantitas;

  ItemBelanja(this._barang, int kuantitas) : _kuantitas = kuantitas < 1 ? 1 : kuantitas;

  Barang getBarang() => _barang;
  int getKuantitas() => _kuantitas;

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
  static const String versiProgram = 'Versi 3c30';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  final String _noTransaksi;
  final Pelanggan _pelanggan;
  final List<ItemBelanja> _daftarItem = [];
  int _poinDitukar = 0;
  int _potonganPoin = 0;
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

  // SAFE DOWNCASTING: Periksa tipe runtime dengan `is` sebelum akses method subclass (type promotion)
  static String formatInfoKhususSubclass(Barang? b) {
    if (b is BarangKonsumsi) {
      return '[Info Konsumsi | Exp: ${b.getTanggalKadaluarsa()}]';
    }
    if (b is BarangRumahTangga) {
      return '[Info Rumah Tangga | Kemasan: ${b.getKondisiKemasan()}]';
    }
    return '[Info Umum]';
  }

  List<String> _buatRingkasanPembayaran() {
    final baris = <String>[
      'Total Belanja         : Rp ${Barang.formatRupiah(hitungTotalTagihan())}',
    ];
    if (_poinDitukar > 0) {
      baris.add('Redeem Poin ($_poinDitukar pt) : -Rp ${Barang.formatRupiah(_potonganPoin)}');
    }
    baris.addAll([
      'Total Tagihan Akhir   : Rp ${Barang.formatRupiah(hitungTotalAkhir())}',
      'Uang Dibayar          : Rp ${Barang.formatRupiah(_uangBayar)}',
      'Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian())}',
      'Poin Transaksi Ini    : +${Barang.formatRupiah(_poinDidapat)} poin',
      'Status Pelanggan      : ${_pelanggan.getRingkasanStatus()}',
    ]);
    return baris;
  }

  String getNoTransaksi() => _noTransaksi;
  int getUangBayar() => _uangBayar;
  int getPoinDitukar() => _poinDitukar;
  int getPotonganPoin() => _potonganPoin;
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

  // SAFE DOWNCASTING: Penukaran poin hanya dilakukan jika pelanggan bertipe PelangganMember
  int terapkanRedeemPoin(int jumlahPoin) {
    final p = _pelanggan;
    if (p is! PelangganMember) {
      return 0;
    }
    if (jumlahPoin <= 0 || jumlahPoin > hitungTotalAkhir()) {
      return 0;
    }
    final potongan = p.redeemPoin(jumlahPoin);
    if (potongan > 0) {
      _poinDitukar += jumlahPoin;
      _potonganPoin += potongan;
    }
    return potongan;
  }

  int hitungTotalAkhir() {
    final sisa = hitungTotalTagihan() - _potonganPoin;
    return sisa < 0 ? 0 : sisa;
  }

  bool isPembayaranCukup() => _daftarItem.isNotEmpty && _uangBayar >= hitungTotalAkhir();

  int hitungKembalian() {
    final totalAkhir = hitungTotalAkhir();
    return _uangBayar >= totalAkhir ? _uangBayar - totalAkhir : 0;
  }

  void prosesPelunasan() {
    if (!isPembayaranCukup()) return;
    for (final item in _daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
    _poinDidapat = _pelanggan.prosesPoinBelanja(hitungTotalAkhir());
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
      final item = _daftarItem[i];
      item.tampilkanBarisItem(i + 1);
      print('   ${formatInfoKhususSubclass(item.getBarang())}');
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
        'Kasir / Engine        : PBO $versiProgram (Polimorfisme Lanjut: instanceof & Safe Downcasting)',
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
        out.add('   ${formatInfoKhususSubclass(b)}');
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
  static const String versiProgram = 'Versi 3c30';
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

  // 4 produk baseline Versi 3c30: Diskon 20%, Diskon 15%, Layak, & Rusak Berat
  void _inisialisasiKatalog() {
    _etalase
      ..clear()
      ..addAll([
        BarangKonsumsi('BRG10', 'Sirup Marjan Boudoin Cocopandan 460 ml', 'Minuman', 22000, 25, '12-12-2026'),
        BarangRumahTangga('BRG19', 'Cairan Pencuci Piring Jeruk Nipis 750 ml', 'Perlengkapan Rumah', 14000, 45, 'RUSAK_RINGAN'),
        BarangKonsumsi('BRG04', 'Tepung Terigu Serbaguna 1 kg', 'Sembako', 12000, 40, '20-09-2027'),
        BarangRumahTangga('BRG18', 'Deterjen Bubuk Konsentrat 800 g', 'Perlengkapan Rumah', 19500, 30, 'RUSAK_BERAT'),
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
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c30)');
    print('     PBO ENGINE: POLIMORFISME LANJUT (INSTANCEOF & SAFE DOWNCASTING)');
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
    print('         Program Kasir 3c30 Selesai Dieksekusi dengan Bersih & Tertib.');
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
    stdout.write('Masukkan Kode SKU Barang (misal BRG10): ');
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

  bool _tanganiRedeemPoinMember(Transaksi trx, Pelanggan pelangganDipilih) {
    if (pelangganDipilih is! PelangganMember) {
      return true;
    }
    if (pelangganDipilih.getPoin() < PelangganMember.minRedeemPoin) {
      return true;
    }
    while (true) {
      stdout.write(
        '\n[REDEEM POIN] Saldo Anda ${Barang.formatRupiah(pelangganDipilih.getPoin())} '
        'poin (min ${Barang.formatRupiah(PelangganMember.minRedeemPoin)} poin, 1 poin = Rp 1). '
        'Masukkan poin ditukar (0 = lewati): ',
      );
      final (stRedeem, jmlPoin) = _bacaBilanganBulat();
      if (stRedeem == _inputEof) return false;
      if (stRedeem == _inputInvalid) {
        print('[GALAT] Jumlah poin harus bilangan bulat!');
        continue;
      }
      if (jmlPoin == 0) {
        print('[INFO] Penukaran poin dilewati.');
        return true;
      }
      if (jmlPoin < 0) {
        print('[GALAT] Jumlah poin tidak boleh negatif!');
        continue;
      }
      if (jmlPoin < PelangganMember.minRedeemPoin) {
        print(
          '[GALAT] Penukaran poin minimal '
          '${Barang.formatRupiah(PelangganMember.minRedeemPoin)} poin!',
        );
        continue;
      }
      if (jmlPoin > pelangganDipilih.getPoin()) {
        print(
          '[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: '
          '${Barang.formatRupiah(pelangganDipilih.getPoin())} poin.',
        );
        continue;
      }
      if (jmlPoin > trx.hitungTotalTagihan()) {
        print(
          '[GALAT] Poin ditukar tidak boleh melebihi total belanja Rp '
          '${Barang.formatRupiah(trx.hitungTotalTagihan())}!',
        );
        continue;
      }
      final potongan = trx.terapkanRedeemPoin(jmlPoin);
      print(
        '[OK] Berhasil menukar ${Barang.formatRupiah(jmlPoin)} poin '
        '(-Rp ${Barang.formatRupiah(potongan)}). '
        'Total tagihan akhir: Rp ${Barang.formatRupiah(trx.hitungTotalAkhir())}',
      );
      return true;
    }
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

    if (!_tanganiRedeemPoinMember(trx, pelangganDipilih)) {
      return 0;
    }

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
      final kekurangan = trx.hitungTotalAkhir() - trx.getUangBayar();
      print('[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.');
    }

    trx.prosesPelunasan();
    trx.cetakStruk();
    trx.eksporNotaBerkas('struk_${trx.getNoTransaksi()}.txt');
    return trx.hitungTotalAkhir();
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
 * 1. Mengapa `is` Wajib Mendahului Downcasting (Type Promotion Dart):
 *    - Tanpa pengecekan `is` (`if (b is BarangKonsumsi)`), pemaksaan cast
 *      `(pelangganReguler as PelangganMember)` atau `(barangRumahTangga as BarangKonsumsi)`
 *      memicu `TypeError` yang menghentikan program saat runtime.
 *    - Dengan `is` / `is!` pada variabel lokal, analyzer Dart otomatis melakukan
 *      *type promotion* sehingga method khusus subclass langsung dapat dipanggil.
 *
 * 2. Keseimbangan Dynamic Dispatch (3c20) vs Safe Downcasting (3c30):
 *    - Operasi yang dimiliki semua anak (`isLayakJual`, `hitungHargaJual`,
 *      `prosesPoinBelanja`) tetap dipanggil secara polimorfik tanpa `is`.
 *    - `is` + type promotion hanya digunakan untuk fitur eksklusif subclass
 *      seperti `getTanggalKadaluarsa()`, `getKondisiKemasan()`, dan `redeemPoin()`.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menukar poin tanpa mengecek batas minimum (`1.000 poin`) atau membiarkan
 *      potongan melebihi total tagihan belanja.
 *    - Menghitung poin baru dari `hitungTotalTagihan()` sebelum dikurangi redeem,
 *      padahal semestinya dari `hitungTotalAkhir()` yang benar-benar dibayar.
 * ============================================================================
 */
