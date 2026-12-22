// region HEADER & EDUKASI VERSI 3d30
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d30 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d30.dart
 * Versi Program : Versi 3d30 (Multiple Interfaces: implements Diskonable, Cetakable)
 *
 * Deskripsi & Evolusi dari Versi 3d10 & 3d20 ke Versi 3d30:
 * Di Dart 3+, sebuah class hanya boleh mewarisi 1 superclass (`extends`), tetapi
 * boleh mengimplementasikan BANYAK `abstract interface class` sekaligus melalui
 * klausa `implements A, B`. Pada Versi 3d30, fondasi `abstract class` (3d10) dan
 * `StrategiPromo` (3d20) diperluas dengan dua *Capability Interface* independen:
 * 1. `abstract interface class Diskonable`:
 *    - Kontrak untuk entitas yang memiliki besaran potongan dan harga akhir:
 *      `hitungNominalDiskon()`, `hitungHargaSetelahDiskon()`, `getLabelDiskon()`.
 * 2. `abstract interface class Cetakable`:
 *    - Kontrak untuk entitas lintas hierarki yang mampu memformat ringkasan
 *      teks dirinya dan mencetak ke konsol: `formatTeksCetak()`, `cetakKeKonsol()`.
 * 3. Multiple Interfaces di Entitas Inti:
 *    - `abstract class Barang implements Diskonable, Cetakable`
 *    - `abstract class Pelanggan implements Cetakable`
 *    - `class ItemBelanja implements Cetakable`
 *    - `class Transaksi implements Diskonable, Cetakable`
 *      (`hitungNominalDiskon()` = `_potonganPromo + _potonganPoin`;
 *       `hitungHargaSetelahDiskon()` = `hitungTotalAkhir()`).
 * 4. Polimorfisme Berbasis Interface pada `Kasir`:
 *    - `cetakDokumenCetakable(Cetakable? objekCetak)` menerima beragam objek
 *      lintas hierarki (`Barang`, `Pelanggan`, `ItemBelanja`, `Transaksi`).
 *    - `hitungTotalPotensiDiskonEtalase()` mengiterasi koleksi bertipe `Diskonable`.
 *    - `_riwayatTransaksi` (`List<Transaksi>`) menyimpan histori faktur shift.
 * 5. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG07 : Teh Celup Melati Kotak 25s (BarangKonsumsi, DISKON 20%)
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, LAYAK)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (BarangRumahTangga, TIDAK LAYAK)
 *
 * Komparasi Singkat dengan C++ & Java (Baseline Learning):
 * - Di Dart 3+, `abstract interface class` setara dengan `interface` di Java
 *   dan pure virtual class (`virtual ... = 0;`) di C++.
 * - Klausa `implements Diskonable, Cetakable` di Dart sintaksnya identik
 *   dengan Java dan mencegah *Diamond Problem* dari pewarisan ganda state.
 *
 * Standar Penamaan Internasional (Effective Dart - Google):
 * - Class / Interface            : UpperCamelCase (`Diskonable`, `Cetakable`, `StrategiPromo`)
 * - Method, Variabel & Konstanta : lowerCamelCase (`hitungNominalDiskon`, `formatTeksCetak`)
 * ============================================================================
 */
// endregion

import 'dart:io';

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)

/**
 * Kontrak entitas yang memiliki kemampuan perhitungan diskon (ISP: terpisah
 * dari kemampuan cetak agar entitas non-diskon tidak dipaksa memilikinya).
 */
abstract interface class Diskonable {
  int hitungNominalDiskon();

  int hitungHargaSetelahDiskon();

  String getLabelDiskon();
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkapnya ke konsol secara seragam.
 */
abstract interface class Cetakable {
  String formatTeksCetak();

  void cetakKeKonsol();
}

/**
 * Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
 * secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
 */
abstract interface class StrategiPromo {
  String getNamaPromo();

  String getDeskripsiPromo();

  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan);
}

class PromoNormal implements StrategiPromo {
  @override
  String getNamaPromo() => 'Tanpa Promo';

  @override
  String getDeskripsiPromo() => 'Harga normal setelah diskon kondisi produk';

  @override
  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) => 0;
}

class PromoJumatBerkah implements StrategiPromo {
  @override
  String getNamaPromo() => 'Promo Jumat Berkah';

  @override
  String getDeskripsiPromo() =>
      'Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)';

  @override
  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
    if (totalTagihan < 30000) {
      return 0;
    }
    int subtotalEligible = 0;
    for (final item in daftarItem) {
      final kategori = item.getBarang().getKategori().toLowerCase();
      if (kategori == 'sembako' || kategori == 'minuman') {
        subtotalEligible += item.hitungSubtotal();
      }
    }
    final int potongan = (subtotalEligible * 10) ~/ 100;
    return potongan > totalTagihan ? totalTagihan : potongan;
  }
}

class PromoHariRaya implements StrategiPromo {
  @override
  String getNamaPromo() => 'Promo Hari Raya';

  @override
  String getDeskripsiPromo() =>
      'Potongan langsung Rp 10.000 (min belanja Rp 75.000)';

  @override
  int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan) {
    if (totalTagihan >= 75000) {
      return totalTagihan < 10000 ? totalTagihan : 10000;
    }
    return 0;
  }
}

class PromoBundling implements StrategiPromo {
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
    final Map<String, int> qtyPerSku = <String, int>{};
    for (final item in daftarItem) {
      final kode = item.getBarang().getKode().toUpperCase();
      qtyPerSku[kode] = (qtyPerSku[kode] ?? 0) + item.getKuantitas();
    }
    int totalPotongan = 0;
    for (final qty in qtyPerSku.values) {
      if (qty >= 3) {
        totalPotongan += (qty ~/ 3) * 2500;
      }
    }
    return totalPotongan > totalTagihan ? totalTagihan : totalPotongan;
  }
}

// endregion

// region HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE

abstract class Barang implements Diskonable, Cetakable {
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

  // Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass
  bool isLayakJual();

  int hitungHargaJual();

  String getLabelStatusJual();

  String getJenisSubclass();

  String getInfoKhusus();

  // Implementasi kontrak interface Diskonable pada induk abstrak Barang
  @override
  int hitungNominalDiskon() {
    final selisih = harga - hitungHargaJual();
    return selisih > 0 ? selisih : 0;
  }

  @override
  int hitungHargaSetelahDiskon() => hitungHargaJual();

  @override
  String getLabelDiskon() => getLabelStatusJual();

  // Implementasi kontrak interface Cetakable pada induk abstrak Barang
  @override
  String formatTeksCetak() =>
      '[$kode] $nama'
      ' | Harga Jual: Rp ${formatRupiah(hitungHargaJual())}'
      ' | Stok: $stok'
      ' | Status: ${getLabelStatusJual()}';

  @override
  void cetakKeKonsol() {
    tampilkanDetail();
  }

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
    print(
      'Harga Normal    : Rp ${Barang.formatRupiah(harga)}'
      ' | Harga Jual: Rp ${Barang.formatRupiah(hitungHargaJual())}'
      ' | Stok: $stok',
    );
    print(
      'Tgl. Kadaluarsa : $_tanggalKadaluarsa'
      ' | Status Jual: ${getLabelStatusJual()}'
      ' | Diskonable: -Rp ${Barang.formatRupiah(hitungNominalDiskon())}',
    );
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
    print(
      'Harga Normal    : Rp ${Barang.formatRupiah(harga)}'
      ' | Harga Jual: Rp ${Barang.formatRupiah(hitungHargaJual())}'
      ' | Stok: $stok',
    );
    print(
      'Kondisi Kemasan : $_kondisiKemasan'
      ' | Status Jual: ${getLabelStatusJual()}'
      ' | Diskonable: -Rp ${Barang.formatRupiah(hitungNominalDiskon())}',
    );
    if (_kondisiKemasan == 'RUSAK_RINGAN') {
      print('[PROMO] Kemasan rusak ringan: otomatis diskon 15%!');
    } else if (_kondisiKemasan == 'RUSAK_BERAT') {
      print('[DITOLAK] Kemasan rusak berat, dilarang dijual!');
    }
  }
}

// endregion

// region HIERARKI 2: ABSTRACT PELANGGAN IMPLEMENTS CETAKABLE

abstract class Pelanggan implements Cetakable {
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

  @override
  String formatTeksCetak() => getRingkasanStatus();

  @override
  void cetakKeKonsol() {
    tampilkanInfo();
  }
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

// region ITEMBELANJA (CETAKABLE), TRANSAKSI (DISKONABLE, CETAKABLE) & KASIR

class ItemBelanja implements Cetakable {
  final Barang _barang;
  final int _kuantitas;

  ItemBelanja(this._barang, int kuantitas)
      : _kuantitas = kuantitas < 1 ? 1 : kuantitas;

  Barang getBarang() => _barang;
  int getKuantitas() => _kuantitas;

  int hitungSubtotal() => _barang.hitungHargaJual() * _kuantitas;

  @override
  String formatTeksCetak() =>
      '${_barang.getNama()} x $_kuantitas = Rp ${Barang.formatRupiah(hitungSubtotal())}';

  @override
  void cetakKeKonsol() {
    print(formatTeksCetak());
  }

  void tampilkanBarisItem(int noUrut) {
    print(
      '$noUrut. ${_barang.getNama().padRight(42)} x ${_kuantitas.toString().padLeft(3)} '
      '@ Rp ${Barang.formatRupiah(_barang.hitungHargaJual()).padLeft(7)} '
      '= Rp ${Barang.formatRupiah(hitungSubtotal()).padLeft(9)}',
    );
  }
}

class Transaksi implements Diskonable, Cetakable {
  static const String namaPengembang = 'Rakhmat Dedi G';
  static const String versiProgram = 'Versi 3d30';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  final String _noTransaksi;
  final Pelanggan _pelanggan;
  final List<ItemBelanja> _daftarItem = [];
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
    ];
    if (_potonganPromo > 0) {
      baris.add(
        'Promo (${_strategiPromo.getNamaPromo()}): -Rp ${Barang.formatRupiah(_potonganPromo)}',
      );
    } else {
      baris.add('Promo (${_strategiPromo.getNamaPromo()}): Rp 0');
    }
    if (_poinDitukar > 0) {
      baris.add('Redeem Poin ($_poinDitukar pt) : -Rp ${Barang.formatRupiah(_potonganPoin)}');
    }
    baris.addAll([
      'Total Diskon Faktur   : -Rp ${Barang.formatRupiah(hitungNominalDiskon())} [${getLabelDiskon()}]',
      'Total Tagihan Akhir   : Rp ${Barang.formatRupiah(hitungTotalAkhir())}',
      'Uang Dibayar          : Rp ${Barang.formatRupiah(_uangBayar)}',
      'Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian())}',
      'Poin Transaksi Ini    : +${Barang.formatRupiah(_poinDidapat)} poin',
      'Status Pelanggan      : ${_pelanggan.getRingkasanStatus()}',
    ]);
    return baris;
  }

  String getNoTransaksi() => _noTransaksi;
  Pelanggan getPelanggan() => _pelanggan;
  StrategiPromo getStrategiPromo() => _strategiPromo;
  int getPotonganPromo() => _potonganPromo;
  int getPoinDitukar() => _poinDitukar;
  int getPotonganPoin() => _potonganPoin;
  int getUangBayar() => _uangBayar;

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
      if (kuantitas <= 0 || !target.isLayakJual()) return false;
      final totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(target);
      if (!target.isStokCukup(totalQtyBarangIni)) return false;
      _daftarItem.add(ItemBelanja(target, kuantitas));
      return true;
    }
    return false;
  }

  int hitungTotalTagihan() =>
      _daftarItem.fold(0, (acc, item) => acc + item.hitungSubtotal());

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

  // Implementasi kontrak Multiple Interface 1: Diskonable
  @override
  int hitungNominalDiskon() => _potonganPromo + _potonganPoin;

  @override
  int hitungHargaSetelahDiskon() => hitungTotalAkhir();

  @override
  String getLabelDiskon() {
    if (hitungNominalDiskon() == 0) {
      return 'NORMAL';
    }
    if (_potonganPromo > 0 && _potonganPoin > 0) {
      return '${_strategiPromo.getNamaPromo()} + Redeem $_poinDitukar poin';
    }
    if (_potonganPromo > 0) {
      return _strategiPromo.getNamaPromo();
    }
    return 'Redeem $_poinDitukar poin';
  }

  // Implementasi kontrak Multiple Interface 2: Cetakable
  @override
  String formatTeksCetak() =>
      '[$_noTransaksi] ${_pelanggan.getNamaPelanggan()}'
      ' | Akhir: Rp ${Barang.formatRupiah(hitungTotalAkhir())}'
      ' | Diskon: Rp ${Barang.formatRupiah(hitungNominalDiskon())}'
      ' (${getLabelDiskon()})';

  @override
  void cetakKeKonsol() {
    cetakStruk();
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
        'Kasir / Engine        : PBO $versiProgram (Multiple Interfaces: Diskonable & Cetakable)',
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
  static const String versiProgram = 'Versi 3d30';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  static const int _inputValid = 1;
  static const int _inputInvalid = 0;
  static const int _inputEof = -1;

  final String _prefixTransaksi;
  final List<Barang> _etalase = [];
  final List<Pelanggan> _daftarPelanggan = [];
  final List<StrategiPromo> _daftarPromo = [];
  final List<Transaksi> _riwayatTransaksi = [];
  final List<String> _antrianToken = [];
  int _totalPelangganTerlayani = 0;
  int _totalOmsetShift = 0;

  Kasir(this._prefixTransaksi) {
    _inisialisasiKatalog();
    _inisialisasiPelanggan();
    _inisialisasiPromo();
  }

  // 4 produk baseline Versi 3d30: Diskon 20%, Layak (Rumah Tangga), Layak (Konsumsi), & Rusak Berat
  void _inisialisasiKatalog() {
    _etalase
      ..clear()
      ..addAll([
        BarangKonsumsi('BRG07', 'Teh Celup Melati Kotak 25s', 'Minuman', 7500, 50, '08-12-2026'),
        BarangRumahTangga('BRG18', 'Deterjen Bubuk Konsentrat 800 g', 'Perlengkapan Rumah', 19500, 35, 'BAIK'),
        BarangKonsumsi('BRG05', 'Telur Ayam Broiler Negeri 1 kg', 'Sembako', 28000, 50, '15-08-2027'),
        BarangRumahTangga('BRG16', 'Sampo Rambut Anti Ketombe Botol 160 ml', 'Perlengkapan Mandi', 24000, 25, 'RUSAK_BERAT'),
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

  void _inisialisasiPromo() {
    _daftarPromo
      ..clear()
      ..addAll([
        PromoNormal(),
        PromoJumatBerkah(),
        PromoHariRaya(),
        PromoBundling(),
      ]);
  }

  // Polymorphic Helper Method: menerima objek apa pun yang mengimplementasikan Cetakable
  void cetakDokumenCetakable(Cetakable? objekCetak) {
    objekCetak?.cetakKeKonsol();
  }

  // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit
  int hitungTotalPotensiDiskonEtalase() {
    int totalPotensi = 0;
    for (final Diskonable itemDiskon in _etalase) {
      totalPotensi += itemDiskon.hitungNominalDiskon();
    }
    return totalPotensi;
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
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3d30)');
    print('      PBO ENGINE: MULTIPLE INTERFACES (IMPLEMENTS DISKONABLE, CETAKABLE)');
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
    print('         Program Kasir 3d30 Selesai Dieksekusi dengan Bersih & Tertib.');
    print('Pengembang : $namaPengembang');
    print('Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa');
    print('Versi Program : $versiProgram');
    print('=' * 82);
  }

  void tampilkanDetailKatalog() {
    print('\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:');
    print('-' * 82);
    for (final b in _etalase) {
      cetakDokumenCetakable(b);
      print('Ringkasan Cetak : ${b.formatTeksCetak()}');
      print('-' * 82);
    }
    print(
      '[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp '
      '${Barang.formatRupiah(hitungTotalPotensiDiskonEtalase())}',
    );
  }

  void tampilkanDaftarPelanggan() {
    print('\nDAFTAR PELANGGAN TERDAFTAR:');
    print('-' * 69);
    print('| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |');
    print('-' * 69);
    for (int i = 0; i < _daftarPelanggan.length; i++) {
      stdout.write('| ${(i + 1).toString().padLeft(2)} ');
      cetakDokumenCetakable(_daftarPelanggan[i]);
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
    _tambahKeTransaksiDenganGuard(trx, target, 1, '(Cepat 1 Unit) ');
    return true;
  }

  bool _tanganiModeScanSku(Transaksi trx) {
    stdout.write('Masukkan Kode SKU Barang (misal BRG07): ');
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
    _tambahKeTransaksiDenganGuard(trx, target, qty, '(Scan SKU ${target.getKode()}) ');
    return true;
  }

  bool _tanganiPemilihanStrategiPromo(Transaksi trx) {
    while (true) {
      print('');
      print('-' * 82);
      print('PILIH STRATEGI PROMO TRANSAKSI:');
      for (int i = 0; i < _daftarPromo.length; i++) {
        final p = _daftarPromo[i];
        print('  ${i + 1}. ${p.getNamaPromo().padRight(19)} - ${p.getDeskripsiPromo()}');
      }
      stdout.write('Pilih Strategi Promo (1-${_daftarPromo.length}): ');
      final (stPromo, pil) = _bacaBilanganBulat();
      if (stPromo == _inputEof) return false;
      if (stPromo == _inputInvalid || pil < 1 || pil > _daftarPromo.length) {
        print('[GALAT] Pilihan promo tidak valid! Masukkan angka 1-${_daftarPromo.length}.');
        continue;
      }
      final dipilih = _daftarPromo[pil - 1];
      final potongan = trx.terapkanStrategiPromo(dipilih);
      print(
        '[PROMO] ${dipilih.getNamaPromo()} diterapkan: -Rp ${Barang.formatRupiah(potongan)}'
        '. Total setelah promo: Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}',
      );
      return true;
    }
  }

  bool _tanganiRedeemPoinMember(Transaksi trx, Pelanggan pelangganDipilih) {
    if (pelangganDipilih is! PelangganMember) {
      return true;
    }
    if (pelangganDipilih.getPoin() < PelangganMember.minRedeemPoin || trx.hitungTotalSetelahPromo() <= 0) {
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
          '[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp '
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
    print('[INFO] Melayani: ${pelangganDipilih.formatTeksCetak()}');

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

    if (!_tanganiPemilihanStrategiPromo(trx)) {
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
    _riwayatTransaksi.add(trx);
    cetakDokumenCetakable(trx);
    trx.eksporNotaBerkas('struk_${trx.getNoTransaksi()}.txt');
    return trx.hitungTotalAkhir();
  }

  void tampilkanRekapitulasiShift() {
    print('');
    print('=' * 82);
    print('   LAPORAN REKAPITULASI SHIFT KASIR, AUDIT DISKONABLE & CETAKABLE');
    print('=' * 82);
    print('Total Pelanggan Terlayani : $_totalPelangganTerlayani Orang');
    print('Total Omset Penjualan     : Rp ${Barang.formatRupiah(_totalOmsetShift)}');

    print('\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):');
    int totalDiskonShift = 0;
    for (final t in _riwayatTransaksi) {
      print(' - ${t.formatTeksCetak()}');
      totalDiskonShift += t.hitungNominalDiskon();
    }
    print('Total Diskon Transaksi Shift   : Rp ${Barang.formatRupiah(totalDiskonShift)}');
    print(
      'Potensi Diskon Unit Etalase    : Rp '
      '${Barang.formatRupiah(hitungTotalPotensiDiskonEtalase())}',
    );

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
 * 1. Mengapa `extends` Tunggal, tetapi `implements` Boleh Jamak:
 *    - Di Dart, pewarisan class (`extends`) membawa implementasi dan state
 *      sehingga pewarisan ganda berisiko memicu konflik ambiguitas (*Diamond
 *      Problem*).
 *    - Dengan `abstract interface class` (`Diskonable`, `Cetakable`), satu
 *      class dapat menandatangani banyak kontrak perilaku sekaligus melalui
 *      `implements Diskonable, Cetakable`.
 *
 * 2. Interface Segregation Principle (ISP):
 *    - `Pelanggan` dan `ItemBelanja` tidak memiliki logika diskon produk, maka
 *      keduanya cukup mengimplementasikan `Cetakable` tanpa dipaksa mengisi
 *      method milik `Diskonable`.
 *    - Sebaliknya, `Barang` dan `Transaksi` membutuhkan kedua kemampuan
 *      tersebut, sehingga keduanya mengimplementasikan `Diskonable, Cetakable`.
 *
 * 3. Polimorfisme Lintas Hierarki via Parameter Interface:
 *    - Method `Kasir.cetakDokumenCetakable(Cetakable? objekCetak)` mampu
 *      memproses `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi`
 *      walaupun keempatnya tidak berbagi superclass yang sama (selain `Object`).
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai `extends Diskonable` alih-alih `implements Diskonable, Cetakable`
 *      ketika menggunakan `abstract interface class` di Dart 3+.
 *    - Menyamakan total diskon `Transaksi` hanya dengan `_potonganPromo`, padahal
 *      `hitungNominalDiskon()` pada faktur harus menjumlahkan `_potonganPromo + _potonganPoin`.
 * ============================================================================
 */
// endregion
