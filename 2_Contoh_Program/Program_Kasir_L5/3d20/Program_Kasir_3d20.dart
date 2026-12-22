// region HEADER & EDUKASI VERSI 3d20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d20 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d20.dart
 * Versi Program : Versi 3d20 (Interface & Strategy Pattern: StrategiPromo)
 *
 * Deskripsi & Evolusi dari Versi 3d10 ke Versi 3d20:
 * Melanjutkan fondasi `abstract class Barang` dan `abstract class Pelanggan`
 * dari Versi 3d10, Versi 3d20 memperkenalkan `abstract interface class` dan
 * *Strategy Pattern*:
 * 1. Kontrak `abstract interface class StrategiPromo`:
 *    - Mendefinisikan kontrak perilaku murni tanpa state atribut:
 *      `getNamaPromo()`, `getDeskripsiPromo()`, dan
 *      `hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)`.
 * 2. Empat Implementasi Strategi Konkret (`implements StrategiPromo`):
 *    - `PromoNormal`      : Potongan Rp 0 (harga normal setelah diskon kondisi).
 *    - `PromoJumatBerkah` : Diskon ekstra 10% khusus item kategori "Sembako"
 *                           atau "Minuman" jika total tagihan >= Rp 30.000.
 *    - `PromoHariRaya`    : Potongan langsung Rp 10.000 jika total >= Rp 75.000.
 *    - `PromoBundling`    : Potongan Rp 2.500 per kelipatan 3 unit SKU yang sama.
 * 3. Open-Closed Principle (OCP) pada `Transaksi` & `Kasir`:
 *    - `Transaksi` memegang referensi `StrategiPromo` yang dapat ditukar saat
 *      runtime lewat `terapkanStrategiPromo(StrategiPromo?)` sebelum redeem poin.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, LAYAK)
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, Minuman, DISKON 20%)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, DISKON 15%)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Komparasi Singkat dengan C++ & Java (Acuan Dasar):
 * - Di Dart 3+, kontrak antarmuka murni dideklarasikan dengan
 *   `abstract interface class StrategiPromo`, yang setara dengan `interface`
 *   di Java maupun *pure virtual class* (`virtual ... = 0;`) di C++.
 * - Class konkret menggunakan `implements StrategiPromo` (bukan `extends`),
 *   sehingga hanya mewarisi kontrak signature method tanpa mewarisi implementasi.
 *
 * Standar Penamaan Internasional (Effective Dart - Google):
 * - Class / Interface : UpperCamelCase / PascalCase (`StrategiPromo`, `PromoNormal`)
 * - Method, Variabel & Konstanta : lowerCamelCase (`terapkanStrategiPromo`, `minBelanjaJumat`)
 * ============================================================================
 */
// endregion

import 'dart:io';

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE & IMPLEMENTASI STRATEGY PATTERN (STRATEGIPROMO)

// Di Dart 3+, `abstract interface class` mendefinisikan kontrak perilaku murni
// yang wajib diimplementasikan memakai `implements` (padanan `interface` di Java
// dan pure virtual class di C++).
abstract interface class StrategiPromo {
  String getNamaPromo();

  String getDeskripsiPromo();

  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan);
}

// Kata kunci `implements` di Dart mewajibkan kelas mengisi seluruh kontrak method
// dari `StrategiPromo`, setara dengan `implements` di Java dan `: public` di C++.
class PromoNormal implements StrategiPromo {
  @override
  String getNamaPromo() => 'Tanpa Promo';

  @override
  String getDeskripsiPromo() => 'Harga normal setelah diskon kondisi produk';

  @override
  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) => 0;
}

class PromoJumatBerkah implements StrategiPromo {
  static const int minBelanjaJumat = 30000;
  static const int persenDiskon = 10;

  @override
  String getNamaPromo() => 'Promo Jumat Berkah';

  @override
  String getDeskripsiPromo() =>
      'Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)';

  @override
  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
    if (totalTagihan < minBelanjaJumat) {
      return 0;
    }
    int subtotalEligible = 0;
    for (final item in daftarItem) {
      final barang = item.getBarang();
      final kategori = barang.getKategori().toLowerCase();
      if (kategori == 'sembako' || kategori == 'minuman') {
        subtotalEligible += item.hitungSubtotal();
      }
    }
    final int potongan = (subtotalEligible * persenDiskon) ~/ 100;
    if (potongan < 0) return 0;
    return potongan > totalTagihan ? totalTagihan : potongan;
  }
}

class PromoHariRaya implements StrategiPromo {
  static const int minBelanjaHariRaya = 75000;
  static const int potonganTetap = 10000;

  @override
  String getNamaPromo() => 'Promo Hari Raya';

  @override
  String getDeskripsiPromo() =>
      'Potongan langsung Rp 10.000 (min belanja Rp 75.000)';

  @override
  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
    if (totalTagihan < minBelanjaHariRaya) {
      return 0;
    }
    return totalTagihan < potonganTetap ? totalTagihan : potonganTetap;
  }
}

class PromoBundling implements StrategiPromo {
  static const int kelipatanUnit = 3;
  static const int potonganPerPaket = 2500;

  @override
  String getNamaPromo() => 'Promo Bundling';

  @override
  String getDeskripsiPromo() =>
      'Potongan Rp 2.500 per kelipatan 3 unit produk yang sama';

  @override
  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
    if (daftarItem.isEmpty || totalTagihan <= 0) {
      return 0;
    }
    // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
    final Map<String, int> qtyPerSku = {};
    for (final item in daftarItem) {
      final kode = item.getBarang().getKode().toUpperCase();
      qtyPerSku[kode] = (qtyPerSku[kode] ?? 0) + item.getKuantitas();
    }
    int totalPotongan = 0;
    for (final qty in qtyPerSku.values) {
      if (qty >= kelipatanUnit) {
        totalPotongan += (qty ~/ kelipatanUnit) * potonganPerPaket;
      }
    }
    if (totalPotongan < 0) return 0;
    return totalPotongan > totalTagihan ? totalTagihan : totalPotongan;
  }
}

// endregion

// region HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA

// Dipertahankan dari Versi 3d10: `abstract class` mencegah instansiasi `Barang(...)` langsung.
abstract class Barang {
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

  // Kontrak abstract method wajib diimplementasikan oleh setiap subclass konkret.
  bool isLayakJual();

  int hitungHargaJual();

  String getLabelStatusJual();

  String getJenisSubclass();

  String getInfoKhusus();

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
  bool isLayakJual() => stok > 0 && hitungSisaHari() >= 0;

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
  String getInfoKhusus() => '[Info Konsumsi | Exp: $_tanggalKadaluarsa]';

  @override
  void tampilkanDetail() {
    print('[Konsumsi] $kode - $nama');
    print('Kategori        : $kategori');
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
  bool isLayakJual() => stok > 0 && _kondisiKemasan != 'RUSAK_BERAT';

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
  String getInfoKhusus() => '[Info Rumah Tangga | Kemasan: $_kondisiKemasan]';

  @override
  void tampilkanDetail() {
    print('[Rumah Tangga] $kode - $nama');
    print('Kategori        : $kategori');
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

// endregion

// region HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER

abstract class Pelanggan {
  String idPelanggan;
  String namaPelanggan;

  Pelanggan(this.idPelanggan, this.namaPelanggan);

  String getIdPelanggan() => idPelanggan;
  String getNamaPelanggan() => namaPelanggan;

  String getJenisPelanggan();

  int hitungPoinBaru(int totalBelanja);

  int prosesPoinBelanja(int totalBelanja);

  void tampilkanInfo();

  String getRingkasanStatus() => '$namaPelanggan [${getJenisPelanggan()}]';
}

class PelangganReguler extends Pelanggan {
  PelangganReguler(super.idPelanggan, super.namaPelanggan);

  @override
  String getJenisPelanggan() => 'Reguler';

  @override
  int hitungPoinBaru(int totalBelanja) => 0;

  @override
  int prosesPoinBelanja(int totalBelanja) => 0;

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
  int hitungPoinBaru(int totalBelanja) =>
      (totalBelanja < 0 ? 0 : totalBelanja) ~/ rupiahPerPoin;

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

// endregion

// region ITEMBELANJA, TRANSAKSI & KASIR CONTROLLER

class ItemBelanja {
  final Barang _barang;
  final int _kuantitas;

  ItemBelanja(this._barang, int kuantitas)
      : _kuantitas = kuantitas < 1 ? 1 : kuantitas;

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
  static const String versiProgram = 'Versi 3d20';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  final String _noTransaksi;
  final Pelanggan _pelanggan;
  final List<ItemBelanja> _daftarItem = [];
  // Transaksi bergantung pada kontrak interface StrategiPromo (Loose Coupling), bukan class konkretnya.
  StrategiPromo _strategiPromo = PromoNormal();
  int _potonganPromo = 0;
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

  List<String> _buatRingkasanPembayaran() {
    final baris = <String>[
      'Total Belanja         : Rp ${Barang.formatRupiah(hitungTotalTagihan())}',
      'Strategi Promo        : ${_strategiPromo.getNamaPromo()}',
    ];
    if (_potonganPromo > 0) {
      baris.add('Potongan Promo        : -Rp ${Barang.formatRupiah(_potonganPromo)}');
      baris.add('Total Setelah Promo   : Rp ${Barang.formatRupiah(hitungTotalSetelahPromo())}');
    } else {
      baris.add('Potongan Promo        : Rp 0');
    }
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
  StrategiPromo getStrategiPromo() => _strategiPromo;
  int getPotonganPromo() => _potonganPromo;
  int getUangBayar() => _uangBayar;
  int getPoinDitukar() => _poinDitukar;
  int getPotonganPoin() => _potonganPoin;

  void setUangBayar(int nominal) {
    _uangBayar = nominal >= 0 ? nominal : 0;
  }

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

  int hitungTotalTagihan() =>
      _daftarItem.fold(0, (acc, item) => acc + item.hitungSubtotal());

  // Dynamic dispatch ke implementasi StrategiPromo yang dipilih saat runtime.
  int terapkanStrategiPromo(StrategiPromo? strategi) {
    _strategiPromo = strategi ?? PromoNormal();
    final totalTagihan = hitungTotalTagihan();
    final potongan = _strategiPromo.hitungPotonganPromo(_daftarItem, totalTagihan);
    if (potongan < 0) {
      _potonganPromo = 0;
    } else {
      _potonganPromo = potongan > totalTagihan ? totalTagihan : potongan;
    }
    return _potonganPromo;
  }

  int hitungTotalSetelahPromo() {
    final sisa = hitungTotalTagihan() - _potonganPromo;
    return sisa < 0 ? 0 : sisa;
  }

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
    final sisa = hitungTotalSetelahPromo() - _potonganPoin;
    return sisa < 0 ? 0 : sisa;
  }

  bool isPembayaranCukup() =>
      _daftarItem.isNotEmpty && _uangBayar >= hitungTotalAkhir();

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
      print('   ${item.getBarang().getInfoKhusus()}');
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
        'Kasir / Engine        : PBO $versiProgram (Interface & Strategy Pattern: StrategiPromo)',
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
        out.add('   ${b.getInfoKhusus()}');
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

class Kasir {
  static const String namaPengembang = 'Rakhmat Dedi G';
  static const String versiProgram = 'Versi 3d20';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  static const int _inputValid = 1;
  static const int _inputInvalid = 0;
  static const int _inputEof = -1;

  final String _prefixTransaksi;
  final List<Barang> _etalase = [];
  final List<Pelanggan> _daftarPelanggan = [];
  final List<StrategiPromo> _daftarStrategiPromo = [];
  final List<String> _antrianToken = [];
  int _totalPelangganTerlayani = 0;
  int _totalOmsetShift = 0;

  Kasir(this._prefixTransaksi) {
    _inisialisasiKatalog();
    _inisialisasiPelanggan();
    _inisialisasiStrategiPromo();
  }

  // 4 produk baseline Versi 3d20: LAYAK, DISKON 20% (Minuman), DISKON 15%, & TIDAK LAYAK
  void _inisialisasiKatalog() {
    _etalase
      ..clear()
      ..addAll([
        BarangKonsumsi('BRG13', 'Kecap Manis Botol 600 ml', 'Bumbu Dapur', 21000, 30, '20-10-2027'),
        BarangKonsumsi('BRG06', 'Kopi Bubuk Robusta Lampung 250 g', 'Minuman', 18000, 30, '10-12-2026'),
        BarangRumahTangga('BRG17', 'Pasta Gigi Perlindungan Enamel 120 g', 'Perlengkapan Mandi', 13500, 40, 'RUSAK_RINGAN'),
        BarangKonsumsi('BRG12', 'Mie Instan Goreng Spesial 85 g', 'Makanan Cepat Saji', 3500, 100, '01-11-2026'),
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

  // Daftar strategi promo disimpan polimorfik dalam List<StrategiPromo>.
  void _inisialisasiStrategiPromo() {
    _daftarStrategiPromo
      ..clear()
      ..addAll([
        PromoNormal(),
        PromoJumatBerkah(),
        PromoHariRaya(),
        PromoBundling(),
      ]);
  }

  String _buatNomorTransaksi(int urutan) =>
      '$_prefixTransaksi${urutan.toString().padLeft(3, '0')}';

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
    stdout.write('\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ');
    final (st, pil) = _bacaBilanganBulat();
    return st == _inputValid && pil == 1;
  }

  void tampilkanHeaderProgram() {
    print('=' * 82);
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3D20)');
    print('        PBO ENGINE: INTERFACE & STRATEGY PATTERN (STRATEGI PROMO)');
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
    print('         Program Kasir 3d20 Selesai Dieksekusi dengan Bersih & Tertib.');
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
    stdout.write('Masukkan Kode SKU Barang (misal BRG13): ');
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

  // Menampilkan menu strategi promo dan memvalidasi pilihan 1.._daftarStrategiPromo.length.
  bool _tanganiPilihStrategiPromo(Transaksi trx) {
    final jumlahPromo = _daftarStrategiPromo.length;
    while (true) {
      print('');
      print('-' * 82);
      print('PILIH STRATEGI PROMO TRANSAKSI:');
      for (int i = 0; i < jumlahPromo; i++) {
        final strategi = _daftarStrategiPromo[i];
        print('  ${i + 1}. ${strategi.getNamaPromo().padRight(18)} - ${strategi.getDeskripsiPromo()}');
      }
      stdout.write('Pilih Strategi Promo (1-$jumlahPromo): ');
      final (st, pilihan) = _bacaBilanganBulat();
      if (st == _inputEof) return false;
      if (st == _inputInvalid) {
        print('[GALAT] Pilihan promo harus berupa angka bulat!');
        continue;
      }
      if (pilihan < 1 || pilihan > jumlahPromo) {
        print('[GALAT] Pilihan promo tidak valid! Masukkan angka 1-$jumlahPromo.');
        continue;
      }
      final dipilih = _daftarStrategiPromo[pilihan - 1];
      final potongan = trx.terapkanStrategiPromo(dipilih);
      print(
        '[PROMO] ${dipilih.getNamaPromo()} diterapkan: -Rp ${Barang.formatRupiah(potongan)}. '
        'Total setelah promo: Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}',
      );
      return true;
    }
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
      if (jmlPoin > trx.hitungTotalSetelahPromo()) {
        print(
          '[GALAT] Poin ditukar tidak boleh melebihi total setelah promo Rp '
          '${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}!',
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

    if (!_tanganiPilihStrategiPromo(trx)) {
      return 0;
    }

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

// endregion

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program (Versi 3d20):
 *    a. `Kasir` menginisialisasi 4 produk baseline (`BRG13`, `BRG06`, `BRG17`,
 *       `BRG12`), 3 pelanggan, serta daftar 4 objek `StrategiPromo`.
 *    b. Pada setiap sesi transaksi: kasir memilih pelanggan, mengisi keranjang
 *       belanja (via nomor urut, mode cepat 1 unit `[9]`, atau scan SKU `[8]`),
 *       lalu memilih strategi promo (`[1]-[4]`) setelah checkout item (`0`).
 *    c. `Transaksi.terapkanStrategiPromo(...)` memanggil method kontrak
 *       `hitungPotonganPromo(daftarItem, totalTagihan)` secara polimorfik.
 *    d. Jika pelanggan adalah `PelangganMember` dengan saldo >= 1.000 poin,
 *       redeem poin divalidasi maksimal sebesar `hitungTotalSetelahPromo()`.
 *    e. Pelunasan mengurangi stok, menambah poin member dari `hitungTotalAkhir()`,
 *       mencetak struk ke terminal, dan mengekspor nota resmi `struk_*.txt`.
 *
 * 2. Catatan Teknis & Pembeda Bahasa (`abstract interface class` Dart vs Java/C++):
 *    - Di Dart 3+, `abstract interface class` mencegah kelas di-extend di luar
 *      library sekaligus melarang instansiasi langsung, sehingga berperan sebagai
 *      kontrak murni seperti `interface` di Java atau pure virtual class di C++.
 *    - *Strategy Pattern & Open-Closed Principle (OCP)*: `Transaksi` tidak
 *      perlu diubah setiap kali ada event promo baru, karena `Transaksi` hanya
 *      bergantung pada abstraksi `StrategiPromo` (*Loose Coupling*).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai `extends StrategiPromo` alih-alih `implements StrategiPromo`
 *      saat membuat strategi baru di library berbeda.
 *    - Membandingkan string kategori tanpa normalisasi huruf besar/kecil
 *      (`toLowerCase()`) sehingga `'Minuman'` dan `'minuman'` tidak cocok.
 *    - Membiarkan potongan promo melebihi `totalTagihan` atau mengizinkan
 *      redeem poin melebihi `hitungTotalSetelahPromo()` sehingga total negatif.
 * ============================================================================
 */
// endregion
