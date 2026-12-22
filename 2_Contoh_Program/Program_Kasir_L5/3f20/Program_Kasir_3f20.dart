// region HEADER & EDUKASI VERSI 3f20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f20 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3f20.dart
 * Versi Program : Versi 3f20 (Robust Exception Handling: Custom Exception Hierarchy)
 *
 * Deskripsi & Evolusi dari Versi 3f10 ke Versi 3f20:
 * Pada Versi 3e20 dan 3f10, kita sudah memisahkan persistensi ke Repository/DAO
 * CSV serta melindungi input angka dan pembacaan berkas memakai try-catch-finally
 * bawaan (`FormatException`, `FileSystemException`). Namun pesan error bawaan
 * bahasa tidak memahami aturan bisnis toko ritel: ketika stok kurang, barang
 * kedaluwarsa, poin kurang, atau uang bayar kurang, metode bisnis sebelumnya
 * hanya mengembalikan boolean `false` atau `0` tanpa konteks angka terstruktur.
 * Pada Versi 3f20, kita membangun Hierarki Custom Exception Domain:
 * 1. Induk Hierarki:
 *    - `class KasirException implements Exception`
 * 2. 4 Subclass Konkret Pembawa Konteks Domain:
 *    - `StokTidakCukupException`       (kodeBarang, diminta, stokTersedia)
 *    - `BarangTidakLayakJualException` (kodeBarang, statusKelayakan)
 *    - `PoinTidakCukupException`       (poinDiminta, saldoTersedia)
 *    - `PembayaranKurangException`     (tagihanAkhir, uangDibayar, getKekurangan())
 * 3. Kontrak `throw` di Lapisan Domain (Model) vs `on ... catch` di `Kasir`:
 *    - `Transaksi.tambahItem(...)` melempar `StokTidakCukupException` & `BarangTidakLayakJualException`
 *    - `PelangganMember.redeemPoin(...)` melempar `PoinTidakCukupException`
 *    - `Transaksi.prosesPelunasan(int)` melempar `PembayaranKurangException`
 *    - Controller `Kasir` menangkap masing-masing exception secara spesifik lalu
 *      mencetak format konsisten `[GALAT-<NamaException>] <pesan>`.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, DISKON 20%)
 *    - BRG15 : Sabun Mandi Batang 85 g (BarangRumahTangga, DISKON 15%)
 *    - BRG03 : Gula Pasir Kristal Putih 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - Bayangkan kamu lagi bayar QRIS di aplikasi m-banking atau pesan ojol.
 *   Kalau aplikasi cuma menampilkan "Terjadi Kesalahan Sistem", kamu pasti bingung
 *   salahnya di mana. Sebaliknya, kode error spesifik seperti "Saldo Kurang
 *   Rp 15.200" atau "Poin Belum Mencapai Minimum 1.000" bikin masalahnya langsung
 *   jelas! Itulah fungsi Custom Exception (`KasirException` dan 4 subclass-nya).
 * - Kenapa `throw` ditaruh di Domain (`Transaksi` / `PelangganMember`), sedangkan
 *   penangkapan `on ... catch` ditaruh di Controller (`Kasir`)? Biar tugasnya rapi:
 *   lapisan bisnis fokus menjaga aturan ("transaksi ini melanggar syarat!"),
 *   sedangkan Controller `Kasir` fokus mengatur cara menampilkan pesan galat ke
 *   layar dan meminta input ulang tanpa bikin program crash.
 *
 * Standar Penamaan Internasional (Effective Dart - Google):
 * - Exception / Class / Interface : UpperCamelCase dengan akhiran `Exception`
 *   (`KasirException`, `StokTidakCukupException`, `BarangTidakLayakJualException`).
 * - Method, Variabel & Konstanta  : lowerCamelCase (`prosesPelunasan`, `getKekurangan`).
 *
 * Komparasi Singkat dengan C++ & Java (Baseline Learning):
 * - Di Java, mewarisi `Exception` (selain `RuntimeException`) menjadikan kelas
 *   tersebut *Checked Exception*: compiler `javac` memaksa `throws` & `try-catch`.
 * - Di C++ (`std::runtime_error`) dan Dart (`implements Exception`), exception
 *   bersifat *unchecked* (tidak memaksa `throws`). Dart memakai sintaks elegan
 *   `on NamaException catch (e)` untuk menangkap tipe exception tertentu secara
 *   presisi di Controller `Kasir`.
 * ============================================================================
 */
// endregion

import 'dart:convert'; // Encoding utf8 eksplisit & LineSplitter agar baca-tulis CSV konsisten tanpa BOM
import 'dart:io'; // Operasi File, RandomAccessFile, FileMode.append, dan stdin/stdout lintas OS

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region HIERARKI CUSTOM EXCEPTION DOMAIN KASIR (3f20)

/**
 * Kelas induk Exception untuk seluruh pelanggaran aturan bisnis kasir.
 * Di Dart, custom exception yang idiomatis menggunakan `implements Exception`
 * lalu seluruh subclass domain mewarisinya dengan `extends KasirException`.
 */
class KasirException implements Exception {
  final String pesan;

  KasirException(this.pesan);

  String getMessage() => pesan;

  @override
  String toString() => pesan;
}

/**
 * Dilempar saat kuantitas belanja melebihi sisa stok produk yang tersedia.
 */
class StokTidakCukupException extends KasirException {
  final String _kodeBarang;
  final int _diminta;
  final int _stokTersedia;

  StokTidakCukupException(
    this._kodeBarang,
    this._diminta,
    this._stokTersedia,
    super.pesan,
  );

  String getKodeBarang() => _kodeBarang;
  int getDiminta() => _diminta;
  int getStokTersedia() => _stokTersedia;
}

/**
 * Dilempar saat produk yang hendak dimasukkan ke keranjang sudah kedaluwarsa,
 * kemasan rusak berat, atau stok nol sehingga dilarang dijual.
 */
class BarangTidakLayakJualException extends KasirException {
  final String _kodeBarang;
  final String _statusKelayakan;

  BarangTidakLayakJualException(
    this._kodeBarang,
    this._statusKelayakan,
    super.pesan,
  );

  String getKodeBarang() => _kodeBarang;
  String getStatusKelayakan() => _statusKelayakan;
}

/**
 * Dilempar saat member mencoba menukar poin di bawah batas minimal atau
 * melebihi saldo poin aktif miliknya.
 */
class PoinTidakCukupException extends KasirException {
  final int _poinDiminta;
  final int _saldoTersedia;

  PoinTidakCukupException(
    this._poinDiminta,
    this._saldoTersedia,
    super.pesan,
  );

  int getPoinDiminta() => _poinDiminta;
  int getSaldoTersedia() => _saldoTersedia;
}

/**
 * Dilempar saat uang tunai pembayaran kurang dari total tagihan akhir faktur.
 */
class PembayaranKurangException extends KasirException {
  final int _tagihanAkhir;
  final int _uangDibayar;

  PembayaranKurangException(
    this._tagihanAkhir,
    this._uangDibayar,
    super.pesan,
  );

  int getTagihanAkhir() => _tagihanAkhir;
  int getUangDibayar() => _uangDibayar;

  int getKekurangan() {
    final selisih = _tagihanAkhir - _uangDibayar;
    return selisih > 0 ? selisih : 0;
  }
}

// endregion

// region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)

/**
 * Kontrak entitas yang memiliki perhitungan potongan harga dan harga akhir.
 */
abstract interface class Diskonable {
  int hitungNominalDiskon();

  int hitungHargaSetelahDiskon();

  String getLabelDiskon();
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkap ke konsol.
 */
abstract interface class Cetakable {
  String formatTeksCetak();

  void cetakKeKonsol();
}

/**
 * Kontrak Strategy Pattern agar promo dapat ditukar saat checkout.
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
    // Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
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

  bool isLayakJual();

  int hitungHargaJual();

  String getLabelStatusJual();

  String getJenisSubclass();

  String getInfoKhusus();

  String getNilaiInfoKhususCsv();

  @override
  int hitungNominalDiskon() {
    final selisih = harga - hitungHargaJual();
    return selisih > 0 ? selisih : 0;
  }

  @override
  int hitungHargaSetelahDiskon() => hitungHargaJual();

  @override
  String getLabelDiskon() => getLabelStatusJual();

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
  String getNilaiInfoKhususCsv() => _tanggalKadaluarsa;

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
  String getNilaiInfoKhususCsv() => _kondisiKemasan;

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

  /**
   * Menukar poin member dengan potongan Rupiah (1 poin = Rp 1).
   * Melempar PoinTidakCukupException jika jumlah di bawah minimal atau melebihi saldo.
   */
  int redeemPoin(int jumlahPoin) {
    if (jumlahPoin < minRedeemPoin) {
      throw PoinTidakCukupException(
        jumlahPoin,
        _poin,
        'Penukaran minimal ${Barang.formatRupiah(minRedeemPoin)} poin '
        '(diminta: ${Barang.formatRupiah(jumlahPoin)} poin, '
        'saldo Anda: ${Barang.formatRupiah(_poin)} poin).',
      );
    }
    if (jumlahPoin > _poin) {
      throw PoinTidakCukupException(
        jumlahPoin,
        _poin,
        'Saldo poin tidak mencukupi (diminta: ${Barang.formatRupiah(jumlahPoin)} poin, '
        'saldo Anda: ${Barang.formatRupiah(_poin)} poin).',
      );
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

// region ITEMBELANJA (CETAKABLE) & TRANSAKSI (DISKONABLE, CETAKABLE)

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
  static const String versiProgram = 'Versi 3f20';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';
  static const String waktuTransaksiDefault = '01/12/2026 11:00 WIB';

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
  List<ItemBelanja> getDaftarItem() => _daftarItem;
  StrategiPromo getStrategiPromo() => _strategiPromo;
  int getPotonganPromo() => _potonganPromo;
  int getPoinDitukar() => _poinDitukar;
  int getPotonganPoin() => _potonganPoin;
  int getUangBayar() => _uangBayar;
  int getPoinDidapat() => _poinDidapat;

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

  /**
   * Menambahkan produk ke keranjang sambil menegakkan aturan bisnis melalui
   * Custom Exception (`BarangTidakLayakJualException` & `StokTidakCukupException`).
   */
  bool tambahItem(dynamic target, [int kuantitas = 1, List<Barang>? etalase]) {
    if (target is String) {
      final barangDitemukan = cariBarangByKode(target, etalase);
      if (barangDitemukan == null) return false;
      return tambahItem(barangDitemukan, kuantitas);
    }
    if (target is Barang) {
      if (kuantitas <= 0) return false;
      if (!target.isLayakJual()) {
        throw BarangTidakLayakJualException(
          target.getKode(),
          target.getLabelStatusJual(),
          'Produk [${target.getKode()} - ${target.getNama()}] '
          'berstatus ${target.getLabelStatusJual()} dan dilarang dijual!',
        );
      }
      final totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(target);
      if (!target.isStokCukup(totalQtyBarangIni)) {
        throw StokTidakCukupException(
          target.getKode(),
          totalQtyBarangIni,
          target.getStok(),
          'Stok [${target.getKode()} - ${target.getNama()}] tidak mencukupi '
          '(diminta: $totalQtyBarangIni, stok tersedia: ${target.getStok()}).',
        );
      }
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
    if (jumlahPoin == 0) {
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

  /**
   * Memvalidasi kecukupan pembayaran sebelum memotong stok dan menambah poin.
   * Melempar PembayaranKurangException jika uang dibayar lebih kecil dari tagihan akhir.
   */
  void prosesPelunasan(int uangDibayar) {
    if (_daftarItem.isEmpty) return;
    final totalAkhir = hitungTotalAkhir();
    if (uangDibayar < totalAkhir) {
      final kekurangan = totalAkhir - uangDibayar;
      throw PembayaranKurangException(
        totalAkhir,
        uangDibayar,
        'Uang dibayar Rp ${Barang.formatRupiah(uangDibayar)} '
        'kurang Rp ${Barang.formatRupiah(kekurangan)} '
        'dari tagihan Rp ${Barang.formatRupiah(totalAkhir)}!',
      );
    }
    _uangBayar = uangDibayar;
    for (final item in _daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
    _poinDidapat = _pelanggan.prosesPoinBelanja(totalAkhir);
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
    print('Waktu Transaksi       : $waktuTransaksiDefault');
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
        'Waktu Transaksi       : $waktuTransaksiDefault',
        'Kasir / Engine        : PBO $versiProgram (Custom Exception Hierarchy: KasirException)',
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
      File(namaBerkas).writeAsStringSync('${out.join('\n')}\n', encoding: utf8);
      print("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'");
    } catch (_) {
      print("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.");
    }
  }
}

// endregion

// region LAPISAN PERSISTENCE: REPOSITORY MASTER & DAO RIWAYAT (TRY-CATCH-FINALLY)

/**
 * Kontrak Repository untuk entitas katalog barang polimorfis.
 */
abstract interface class BarangRepository {
  List<Barang> muatSemua();

  void simpanSemua(List<Barang> daftarBarang);
}

/**
 * Kontrak Repository untuk entitas pelanggan polimorfis (Reguler & Member).
 */
abstract interface class PelangganRepository {
  List<Pelanggan> muatSemua();

  void simpanSemua(List<Pelanggan> daftarPelanggan);
}

/**
 * Kontrak Data Access Object (DAO) khusus persistensi riwayat transaksi
 * berarsitektur Header-Detail agar nomor nota berlanjut lintas restart.
 */
abstract interface class TransaksiDao {
  void simpanTransaksi(Transaksi trx);

  int hitungJumlahTransaksiTersimpan();

  List<String> muatRingkasanRiwayat();
}

class CsvBarangRepository implements BarangRepository {
  static const String pemisahCsv = ';';
  static const String headerCsv = 'kode;nama;kategori;harga;stok;jenis_subclass;info_khusus';

  late final String _pathCsv;

  CsvBarangRepository([String pathCsv = 'katalog_3f20.csv']) {
    final bersih = pathCsv.trim();
    _pathCsv = bersih.isNotEmpty ? bersih : 'katalog_3f20.csv';
  }

  static String _bersihkanTeksCsv(String? teks) =>
      teks == null ? '' : teks.replaceAll(';', ',').trim();

  // 4 produk baseline acak Versi 3f20 (2 ganjil, 2 genap dari Master BRG01-BRG20)
  List<Barang> _buatSeedAwal() => [
        BarangKonsumsi('BRG06', 'Kopi Bubuk Robusta Lampung 250 g', 'Minuman', 18000, 30, '05-12-2026'),
        BarangRumahTangga('BRG15', 'Sabun Mandi Batang 85 g', 'Perlengkapan Mandi', 4500, 70, 'RUSAK_RINGAN'),
        BarangKonsumsi('BRG03', 'Gula Pasir Kristal Putih 1 kg', 'Sembako', 16500, 40, '18-11-2027'),
        BarangKonsumsi('BRG12', 'Mie Instan Goreng Spesial 85 g', 'Makanan Cepat Saji', 3500, 100, '01-11-2026'),
      ];

  @override
  List<Barang> muatSemua() {
    final berkas = File(_pathCsv);
    if (!berkas.existsSync() || berkas.lengthSync() == 0) {
      final seed = _buatSeedAwal();
      try {
        simpanSemua(seed);
        print("[RECOVERY] Berkas '$_pathCsv' belum ada; seed 4 produk baseline dibuat.");
      } finally {
        print("[FINALLY] Sumber daya pembaca katalog '$_pathCsv' ditutup dengan aman.");
      }
      return seed;
    }

    final List<Barang> hasil = [];
    RandomAccessFile? pembaca;
    int nomorBaris = 0;
    try {
      pembaca = berkas.openSync(mode: FileMode.read);
      final List<int> bytes = pembaca.readSync(pembaca.lengthSync());
      String isi = utf8.decode(bytes);
      if (isi.startsWith('\uFEFF')) {
        isi = isi.substring(1);
      }
      final barisList = const LineSplitter().convert(isi);
      for (final baris in barisList) {
        nomorBaris++;
        final bersih = baris.trim();
        if (bersih.isEmpty || bersih.startsWith('kode;')) {
          continue;
        }
        final kolom = bersih.split(pemisahCsv);
        if (kolom.length < 7) {
          print(
            "[CSV-WARN] Baris #$nomorBaris pada '$_pathCsv' dilewati (kolom kurang dari 7): $bersih",
          );
          continue;
        }
        final kode = kolom[0].trim();
        final nama = kolom[1].trim();
        final kategori = kolom[2].trim();
        int harga;
        int stok;
        try {
          harga = int.parse(kolom[3].trim());
          stok = int.parse(kolom[4].trim());
        } on FormatException {
          print(
            "[CSV-WARN] Baris #$nomorBaris pada '$_pathCsv' dilewati (angka harga/stok tidak valid): $bersih",
          );
          continue;
        }
        final jenisSubclass = kolom[5].trim();
        final infoKhusus = kolom[6].trim();

        final jenisLower = jenisSubclass.toLowerCase();
        if (jenisLower == 'barangrumahtangga' || jenisLower == 'rumah_tangga') {
          hasil.add(BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus));
        } else {
          hasil.add(BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus));
        }
      }
    } on FileSystemException catch (e) {
      print("[RECOVERY] Gagal membaca '$_pathCsv' (${e.message}); memuat seed awal.");
      return _buatSeedAwal();
    } on FormatException catch (e) {
      print("[RECOVERY] Gagal membaca '$_pathCsv' (${e.message}); memuat seed awal.");
      return _buatSeedAwal();
    } finally {
      if (pembaca != null) {
        try {
          pembaca.closeSync();
          print("[FINALLY] Aliran pembaca katalog '$_pathCsv' ditutup aman.");
        } on FileSystemException {
          print("[CSV-WARN] Gagal menutup aliran pembaca '$_pathCsv'.");
        }
      }
    }

    if (hasil.isEmpty) {
      final seed = _buatSeedAwal();
      simpanSemua(seed);
      print("[RECOVERY] Tidak ada baris valid di '$_pathCsv'; seed awal dipulihkan.");
      return seed;
    }
    return hasil;
  }

  @override
  void simpanSemua(List<Barang> daftarBarang) {
    try {
      final buffer = StringBuffer()..write('$headerCsv\n');
      for (final b in daftarBarang) {
        buffer.write(
          '${_bersihkanTeksCsv(b.getKode())}$pemisahCsv'
          '${_bersihkanTeksCsv(b.getNama())}$pemisahCsv'
          '${_bersihkanTeksCsv(b.getKategori())}$pemisahCsv'
          '${b.getHarga()}$pemisahCsv'
          '${b.getStok()}$pemisahCsv'
          '${_bersihkanTeksCsv(b.getJenisSubclass())}$pemisahCsv'
          '${_bersihkanTeksCsv(b.getNilaiInfoKhususCsv())}\n',
        );
      }
      File(_pathCsv).writeAsStringSync(buffer.toString(), encoding: utf8);
    } catch (_) {
      print("[PERINGATAN] Gagal menyimpan katalog ke '$_pathCsv'.");
    }
  }
}

class CsvPelangganRepository implements PelangganRepository {
  static const String pemisahCsv = ';';
  static const String headerCsv = 'id;nama;tipe;no_member;poin';

  late final String _pathCsv;

  CsvPelangganRepository([String pathCsv = 'pelanggan_3f20.csv']) {
    final bersih = pathCsv.trim();
    _pathCsv = bersih.isNotEmpty ? bersih : 'pelanggan_3f20.csv';
  }

  static String _bersihkanTeksCsv(String? teks) =>
      teks == null ? '' : teks.replaceAll(';', ',').trim();

  List<Pelanggan> _buatSeedAwal() => [
        PelangganReguler('PLG-01', 'Ibu Sari'),
        PelangganMember('PLG-02', 'Pak Andi', 'MBR-2026-01', 1200),
        PelangganMember('PLG-03', 'Mba Rina', 'MBR-2026-02', 0),
      ];

  @override
  List<Pelanggan> muatSemua() {
    final berkas = File(_pathCsv);
    if (!berkas.existsSync() || berkas.lengthSync() == 0) {
      final seed = _buatSeedAwal();
      simpanSemua(seed);
      print("[RECOVERY] Berkas '$_pathCsv' belum ada; seed 3 pelanggan dibuat.");
      return seed;
    }

    final List<Pelanggan> hasil = [];
    RandomAccessFile? pembaca;
    int nomorBaris = 0;
    try {
      pembaca = berkas.openSync(mode: FileMode.read);
      final List<int> bytes = pembaca.readSync(pembaca.lengthSync());
      String isi = utf8.decode(bytes);
      if (isi.startsWith('\uFEFF')) {
        isi = isi.substring(1);
      }
      final barisList = const LineSplitter().convert(isi);
      for (final baris in barisList) {
        nomorBaris++;
        final bersih = baris.trim();
        if (bersih.isEmpty || bersih.startsWith('id;')) {
          continue;
        }
        final kolom = bersih.split(pemisahCsv);
        if (kolom.length < 5) {
          print("[CSV-WARN] Baris #$nomorBaris pada '$_pathCsv' dilewati (kolom kurang dari 5).");
          continue;
        }
        final id = kolom[0].trim();
        final nama = kolom[1].trim();
        final tipe = kolom[2].trim();
        final noMember = kolom[3].trim();
        int poin;
        try {
          poin = int.parse(kolom[4].trim());
        } on FormatException {
          print("[CSV-WARN] Baris #$nomorBaris pada '$_pathCsv' memiliki poin tidak valid; diset 0.");
          poin = 0;
        }

        if (tipe.toLowerCase() == 'member') {
          hasil.add(PelangganMember(id, nama, noMember, poin));
        } else {
          hasil.add(PelangganReguler(id, nama));
        }
      }
    } on FileSystemException {
      print("[RECOVERY] Gagal membaca '$_pathCsv', memuat seed awal.");
      return _buatSeedAwal();
    } on FormatException {
      print("[RECOVERY] Gagal membaca '$_pathCsv', memuat seed awal.");
      return _buatSeedAwal();
    } finally {
      if (pembaca != null) {
        try {
          pembaca.closeSync();
        } on FileSystemException {
          print("[CSV-WARN] Gagal menutup aliran pembaca '$_pathCsv'.");
        }
      }
    }

    if (hasil.isEmpty) {
      final seed = _buatSeedAwal();
      simpanSemua(seed);
      print("[RECOVERY] Tidak ada data pelanggan valid; seed awal dipulihkan.");
      return seed;
    }
    return hasil;
  }

  @override
  void simpanSemua(List<Pelanggan> daftarPelanggan) {
    try {
      final buffer = StringBuffer()..write('$headerCsv\n');
      for (final p in daftarPelanggan) {
        String noMember = '-';
        int poin = 0;
        if (p is PelangganMember) {
          noMember = p.getNoMember();
          poin = p.getPoin();
        }
        buffer.write(
          '${_bersihkanTeksCsv(p.getIdPelanggan())}$pemisahCsv'
          '${_bersihkanTeksCsv(p.getNamaPelanggan())}$pemisahCsv'
          '${_bersihkanTeksCsv(p.getJenisPelanggan())}$pemisahCsv'
          '${_bersihkanTeksCsv(noMember)}$pemisahCsv'
          '$poin\n',
        );
      }
      File(_pathCsv).writeAsStringSync(buffer.toString(), encoding: utf8);
    } catch (_) {
      print("[PERINGATAN] Gagal menyimpan data pelanggan ke '$_pathCsv'.");
    }
  }
}

/**
 * Implementasi DAO berbasis pasangan berkas CSV Header-Detail dalam mode append
 * UTF-8 tanpa BOM agar histori transaksi sebelumnya tidak tertimpa.
 */
class CsvTransaksiDao implements TransaksiDao {
  static const String headerRiwayatCsv =
      'no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;'
      'potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat';
  static const String headerDetailCsv =
      'no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal';

  final String _pathHeaderCsv;
  final String _pathDetailCsv;

  CsvTransaksiDao([
    String pathHeaderCsv = 'riwayat_transaksi_3f20.csv',
    String pathDetailCsv = 'detail_item_3f20.csv',
  ])  : _pathHeaderCsv = pathHeaderCsv.trim().isNotEmpty
            ? pathHeaderCsv.trim()
            : 'riwayat_transaksi_3f20.csv',
        _pathDetailCsv = pathDetailCsv.trim().isNotEmpty
            ? pathDetailCsv.trim()
            : 'detail_item_3f20.csv';

  static String _bersihkanTeksCsv(String? teks) =>
      teks == null ? '' : teks.replaceAll(';', ',').trim();

  static int _parseIntAman(String nilai, int nilaiBawaan) {
    try {
      return int.parse(nilai.trim());
    } on FormatException {
      return nilaiBawaan;
    }
  }

  bool _perluTulisHeader(String pathBerkas) {
    final berkas = File(pathBerkas);
    return !berkas.existsSync() || berkas.lengthSync() == 0;
  }

  @override
  void simpanTransaksi(Transaksi trx) {
    final headerBaru = _perluTulisHeader(_pathHeaderCsv);
    final detailBaru = _perluTulisHeader(_pathDetailCsv);

    try {
      final hdrBuf = StringBuffer();
      if (headerBaru) {
        hdrBuf.write('$headerRiwayatCsv\n');
      }
      final p = trx.getPelanggan();
      final namaPromo = trx.getStrategiPromo().getNamaPromo();
      hdrBuf.write(
        '${_bersihkanTeksCsv(trx.getNoTransaksi())};'
        '${_bersihkanTeksCsv(Transaksi.waktuTransaksiDefault)};'
        '${_bersihkanTeksCsv(p.getIdPelanggan())};'
        '${_bersihkanTeksCsv(p.getNamaPelanggan())};'
        '${trx.hitungTotalTagihan()};'
        '${_bersihkanTeksCsv(namaPromo)};'
        '${trx.getPotonganPromo()};'
        '${trx.getPoinDitukar()};'
        '${trx.getPotonganPoin()};'
        '${trx.hitungTotalAkhir()};'
        '${trx.getUangBayar()};'
        '${trx.hitungKembalian()};'
        '${trx.getPoinDidapat()}\n',
      );
      File(_pathHeaderCsv).writeAsStringSync(
        hdrBuf.toString(),
        mode: FileMode.append,
        encoding: utf8,
      );
    } catch (_) {
      print("[PERINGATAN] Gagal menulis header transaksi ke '$_pathHeaderCsv'.");
      return;
    }

    int jumlahBarisDetail = 0;
    try {
      final detBuf = StringBuffer();
      if (detailBaru) {
        detBuf.write('$headerDetailCsv\n');
      }
      for (final item in trx.getDaftarItem()) {
        final b = item.getBarang();
        detBuf.write(
          '${_bersihkanTeksCsv(trx.getNoTransaksi())};'
          '${_bersihkanTeksCsv(b.getKode())};'
          '${_bersihkanTeksCsv(b.getNama())};'
          '${item.getKuantitas()};'
          '${b.hitungHargaJual()};'
          '${item.hitungSubtotal()}\n',
        );
        jumlahBarisDetail++;
      }
      File(_pathDetailCsv).writeAsStringSync(
        detBuf.toString(),
        mode: FileMode.append,
        encoding: utf8,
      );
    } catch (_) {
      print("[PERINGATAN] Gagal menulis detail item ke '$_pathDetailCsv'.");
      return;
    }

    print(
      '[DAO] Transaksi ${trx.getNoTransaksi()} ($jumlahBarisDetail baris detail) '
      'disimpan ke $_pathHeaderCsv & $_pathDetailCsv.',
    );
  }

  @override
  int hitungJumlahTransaksiTersimpan() {
    final berkas = File(_pathHeaderCsv);
    if (!berkas.existsSync() || berkas.lengthSync() == 0) {
      return 0;
    }
    int jumlah = 0;
    try {
      final barisList = berkas.readAsLinesSync(encoding: utf8);
      for (int i = 0; i < barisList.length; i++) {
        String baris = barisList[i];
        if (i == 0 && baris.startsWith('\uFEFF')) {
          baris = baris.substring(1);
        }
        final bersih = baris.trim();
        if (bersih.isEmpty || bersih.startsWith('no_transaksi;')) {
          continue;
        }
        jumlah++;
      }
    } catch (_) {
      return 0;
    }
    return jumlah;
  }

  @override
  List<String> muatRingkasanRiwayat() {
    final List<String> ringkasan = [];
    final berkas = File(_pathHeaderCsv);
    if (!berkas.existsSync() || berkas.lengthSync() == 0) {
      return ringkasan;
    }
    try {
      final barisList = berkas.readAsLinesSync(encoding: utf8);
      for (int i = 0; i < barisList.length; i++) {
        String baris = barisList[i];
        if (i == 0 && baris.startsWith('\uFEFF')) {
          baris = baris.substring(1);
        }
        final bersih = baris.trim();
        if (bersih.isEmpty || bersih.startsWith('no_transaksi;')) {
          continue;
        }
        final kolom = bersih.split(';');
        if (kolom.length < 13) {
          continue;
        }
        final noTrx = kolom[0].trim();
        final waktu = kolom[1].trim();
        final idPlg = kolom[2].trim();
        final namaPlg = kolom[3].trim();
        final namaPromo = kolom[5].trim();
        final potPromo = _parseIntAman(kolom[6], 0);
        final poinTukar = _parseIntAman(kolom[7], 0);
        final totalAkhir = _parseIntAman(kolom[9], 0);
        final poinDapat = _parseIntAman(kolom[12], 0);

        ringkasan.add(
          '[$noTrx | $waktu] $namaPlg ($idPlg)'
          ' | Akhir: Rp ${Barang.formatRupiah(totalAkhir)}'
          ' | Promo: $namaPromo (-Rp ${Barang.formatRupiah(potPromo)})'
          ' | Redeem: $poinTukar pt | Poin: +$poinDapat',
        );
      }
    } catch (_) {
      print("[PERINGATAN] Gagal memuat riwayat dari '$_pathHeaderCsv'.");
    }
    return ringkasan;
  }
}

// endregion

// region KASIR CONTROLLER (MULTI-CATCH CUSTOM EXCEPTION + REPOSITORY + DAO)

class Kasir {
  static const String namaPengembang = 'Rakhmat Dedi G';
  static const String versiProgram = 'Versi 3f20';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  static const int _inputValid = 1;
  static const int _inputInvalid = 0;
  static const int _inputEof = -1;

  final String _prefixTransaksi;
  late final BarangRepository _barangRepo;
  late final PelangganRepository _pelangganRepo;
  late final TransaksiDao _transaksiDao;
  List<Barang> _etalase = [];
  List<Pelanggan> _daftarPelanggan = [];
  final List<StrategiPromo> _daftarPromo = [];
  final List<Transaksi> _riwayatTransaksi = [];
  final List<String> _antrianToken = [];
  int _totalPelangganTerlayani = 0;
  int _totalOmsetShift = 0;

  Kasir(
    this._prefixTransaksi, [
    BarangRepository? barangRepo,
    PelangganRepository? pelangganRepo,
    TransaksiDao? transaksiDao,
  ]) {
    _barangRepo = barangRepo ?? CsvBarangRepository();
    _pelangganRepo = pelangganRepo ?? CsvPelangganRepository();
    _transaksiDao = transaksiDao ?? CsvTransaksiDao();
    _inisialisasi();
  }

  void _inisialisasi() {
    _etalase = List<Barang>.from(_barangRepo.muatSemua());
    _daftarPelanggan = List<Pelanggan>.from(_pelangganRepo.muatSemua());
    _inisialisasiPromo();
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

  void cetakDokumenCetakable(Cetakable? objekCetak) {
    objekCetak?.cetakKeKonsol();
  }

  int hitungTotalPotensiDiskonEtalase() {
    int totalPotensi = 0;
    for (final Diskonable itemDiskon in _etalase) {
      totalPotensi += itemDiskon.hitungNominalDiskon();
    }
    return totalPotensi;
  }

  String _buatNomorTransaksi(int urutan) =>
      '$_prefixTransaksi${urutan.toString().padLeft(3, '0')}';

  /**
   * Membaca bilangan bulat dengan try-catch FormatException agar input
   * huruf atau simbol tidak menyebabkan crash (fondasi dari Versi 3f10).
   */
  (int, int) _bacaBilanganBulat() {
    while (_antrianToken.isEmpty) {
      final baris = stdin.readLineSync();
      if (baris == null) return (_inputEof, 0);
      _antrianToken.addAll(baris.trim().split(RegExp(r'\s+')).where((e) => e.isNotEmpty));
    }
    final teks = _antrianToken.removeAt(0);
    try {
      return (_inputValid, int.parse(teks));
    } on FormatException {
      _antrianToken.clear();
      return (_inputInvalid, 0);
    }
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
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f20)');
    print('       PBO ENGINE: CUSTOM EXCEPTION HIERARCHY (KASIREXCEPTION & SUBCLASS)');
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
    final tersimpan = _transaksiDao.hitungJumlahTransaksiTersimpan();
    print(
      '[DAO INIT] Jumlah transaksi tersimpan di disk: $tersimpan'
      ' | Nomor nota berikutnya: ${_buatNomorTransaksi(tersimpan + 1)}',
    );
  }

  void tampilkanFooterProgram() {
    print('=' * 82);
    print('         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA');
    print('         Program Kasir 3f20 Selesai Dieksekusi dengan Bersih & Tertib.');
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

  /**
   * Menangkap Custom Exception secara spesifik (`on ... catch`) dari `Transaksi.tambahItem`.
   */
  bool _tambahKeTransaksiDenganGuard(Transaksi trx, Barang target, int qty, String prefixOk) {
    try {
      if (trx.tambahItem(target, qty)) {
        print(
          '[OK] $prefixOk$qty unit [${target.getNama()}]'
          ' @ Rp ${Barang.formatRupiah(target.hitungHargaJual())}'
          ' berhasil dimasukkan ke keranjang belanja.',
        );
        return true;
      }
      return false;
    } on BarangTidakLayakJualException catch (e) {
      print('[GALAT-BarangTidakLayakJualException] ${e.getMessage()}');
      return false;
    } on StokTidakCukupException catch (e) {
      print('[GALAT-StokTidakCukupException] ${e.getMessage()}');
      return false;
    }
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
    stdout.write('Masukkan Kode SKU Barang (misal BRG06): ');
    final kodeSku = _bacaTokenTeks();
    if (kodeSku == null) return false;
    final target = Transaksi.cariBarangByKode(kodeSku, _etalase);
    if (target == null) {
      print("[GALAT] Kode barang '$kodeSku' tidak ditemukan di etalase!");
      return true;
    }
    if (!target.isLayakJual()) {
      _tambahKeTransaksiDenganGuard(trx, target, 1, '(Scan SKU ${target.getKode()}) ');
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
      if (jmlPoin > trx.hitungTotalSetelahPromo()) {
        print(
          '[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp '
          '${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}!',
        );
        continue;
      }
      try {
        final potongan = trx.terapkanRedeemPoin(jmlPoin);
        print(
          '[OK] Berhasil menukar ${Barang.formatRupiah(jmlPoin)} poin '
          '(-Rp ${Barang.formatRupiah(potongan)}). '
          'Total tagihan akhir: Rp ${Barang.formatRupiah(trx.hitungTotalAkhir())}',
        );
        return true;
      } on PoinTidakCukupException catch (e) {
        print('[GALAT-PoinTidakCukupException] ${e.getMessage()}');
      }
    }
  }

  int prosesSatuPelanggan(int noUrutTransaksi) {
    final kodeNota = _buatNomorTransaksi(noUrutTransaksi);
    print('\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrutTransaksi [$kodeNota] <<<');
    final pelangganDipilih = _pilihPelanggan();
    if (pelangganDipilih == null) return 0;
    print('[INFO] Melayani: ${pelangganDipilih.formatTeksCetak()}');

    final trx = Transaksi(kodeNota, pelangganDipilih);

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
        _tambahKeTransaksiDenganGuard(trx, target, 1, '');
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
      try {
        trx.prosesPelunasan(bayar);
        break;
      } on PembayaranKurangException catch (e) {
        print('[GALAT-PembayaranKurangException] ${e.getMessage()}');
      }
    }

    _riwayatTransaksi.add(trx);
    cetakDokumenCetakable(trx);
    trx.eksporNotaBerkas('struk_${trx.getNoTransaksi()}.txt');

    // Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
    _barangRepo.simpanSemua(_etalase);
    _pelangganRepo.simpanSemua(_daftarPelanggan);
    _transaksiDao.simpanTransaksi(trx);

    return trx.hitungTotalAkhir();
  }

  void tampilkanRekapitulasiShift() {
    print('');
    print('=' * 82);
    print('   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO RIWAYAT TRANSAKSI');
    print('=' * 82);
    print('Total Pelanggan Terlayani : $_totalPelangganTerlayani Orang');
    print('Total Omset Penjualan     : Rp ${Barang.formatRupiah(_totalOmsetShift)}');

    print('\nRINGKASAN TRANSAKSI SHIFT AKTIF:');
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

    final historiTersimpan = _transaksiDao.muatRingkasanRiwayat();
    print('\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO (${historiTersimpan.length} Faktur):');
    for (final barisRiwayat in historiTersimpan) {
      print(' * $barisRiwayat');
    }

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
      final noUrutBerikutnya = _transaksiDao.hitungJumlahTransaksiTersimpan() + 1;
      _totalPelangganTerlayani++;
      _totalOmsetShift += prosesSatuPelanggan(noUrutBerikutnya);
    } while (_konfirmasiLanjutSesi());
    tampilkanRekapitulasiShift();
    tampilkanFooterProgram();
  }
}

void main() {
  final BarangRepository barangRepo = CsvBarangRepository('katalog_3f20.csv');
  final PelangganRepository pelangganRepo = CsvPelangganRepository('pelanggan_3f20.csv');
  final TransaksiDao transaksiDao = CsvTransaksiDao('riwayat_transaksi_3f20.csv', 'detail_item_3f20.csv');
  final kasir = Kasir('TRX261201-', barangRepo, pelangganRepo, transaksiDao);
  kasir.jalankanShift();
}

// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa `KasirException` di Dart Memakai `implements Exception`?
 *    - Effective Dart menyarankan exception kustom mengimplementasikan antarmuka
 *      `Exception` (`class KasirException implements Exception`) alih-alih
 *      `Error` (yang dikhususkan untuk bug fatal programmer).
 *    - Klausa `on SubclassException catch (e)` membuat penanganan galat sangat
 *      eksplisit dan terbaca dibandingkan blok `catch (e)` generik.
 *
 * 2. Pemisahan Tanggung Jawab (Throw di Model, Catch di Controller):
 *    - Model (`Transaksi`, `PelangganMember`) tidak memanggil `print` untuk
 *      galat bisnis. Ia hanya melempar objek exception berisi data numerik
 *      (mis. `getStokTersedia()`, `getKekurangan()`).
 *    - Controller (`Kasir`) menangkap tiap subclass lewat `on ... catch` dan
 *      mencetak format seragam `[GALAT-<NamaException>] <pesan>`.
 *
 * 3. Kolaborasi Custom Exception (Bisnis) & Standard Try-Catch-Finally (I/O):
 *    - `CsvBarangRepository.muatSemua()` memakai `RandomAccessFile` di dalam
 *      `try-catch-finally` untuk memulihkan berkas hilang (`[RECOVERY]`),
 *      melewati baris CSV korup (`[CSV-WARN]`), serta menutup handle di `[FINALLY]`.
 *    - `_bacaBilanganBulat()` menangkap `FormatException` agar masukan teks
 *      liar seperti `"abc"` tidak menghentikan sesi kasir.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `on KasirException catch (e)` (induk) SEBELUM subclass-nya,
 *      sehingga blok spesifik di bawahnya tidak pernah tercapai.
 *    - Menelan exception secara diam-diam (`catch (_) {}`) tanpa memberi pesan
 *      atau meminta ulang input yang valid dari pengguna.
 *    - Mengembalikan `false` pada method bisnis tanpa membedakan penyebab error
 *      (apakah stok kurang atau produk sudah kedaluwarsa?).
 * ============================================================================
 */
// endregion
