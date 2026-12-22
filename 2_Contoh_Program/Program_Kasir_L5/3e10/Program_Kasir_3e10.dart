// region HEADER & EDUKASI VERSI 3e10
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3e10 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3e10.dart
 * Versi Program : Versi 3e10 (Persistence: Repository Pattern Polimorfis - CSV)
 *
 * Deskripsi & Evolusi dari Versi 3d30 ke Versi 3e10:
 * Pada Versi 3d30, seluruh data `_etalase` dan `_daftarPelanggan` masih
 * di-hardcode di dalam RAM. Begitu program ditutup, stok yang sudah terjual
 * dan saldo poin Member yang berubah langsung ter-reset ke angka awal!
 * Pada Versi 3e10, kita tetap mempertahankan seluruh pilar PBO 3d10-3d30
 * (`abstract class Barang`, `abstract class Pelanggan`, `StrategiPromo`,
 * `Diskonable`, dan `Cetakable`), lalu menambahkan lapisan **Persistence**
 * menggunakan pola desain **Repository Pattern Polimorfis**:
 * 1. Kontrak `abstract interface class BarangRepository` & `PelangganRepository`:
 *    - `muatSemua()` untuk memuat & merekonstruksi objek dari media simpan.
 *    - `simpanSemua(...)` untuk menyimpan kondisi terbaru objek ke disk.
 * 2. Implementasi Konkret CSV (UTF-8 tanpa BOM, pemisah titik koma `;`):
 *    - `CsvBarangRepository` -> berkas `katalog_3e10.csv`
 *      Format baris: `kode;nama;kategori;harga;stok;jenis_subclass;info_khusus`
 *      Otomatis *seed* 4 produk baseline (BRG02, BRG15, BRG09, BRG20) bila
 *      berkas belum tersedia, lalu merekonstruksi `BarangKonsumsi` vs
 *      `BarangRumahTangga` secara polimorfis saat `muatSemua()`.
 *    - `CsvPelangganRepository` -> berkas `pelanggan_3e10.csv`
 *      Format baris: `id;nama;tipe;no_member;poin`
 *      Otomatis *seed* 3 pelanggan baseline (PLG-01 Ibu Sari, PLG-02 Pak Andi,
 *      PLG-03 Mba Rina) bila berkas belum ada, serta merekonstruksi
 *      `PelangganReguler` vs `PelangganMember`.
 * 3. Dependency Injection (DI) & Auto-Sync di `Kasir`:
 *    - `Kasir` menerima `BarangRepository` & `PelangganRepository` lewat
 *      konstruktor, memanggil `muatSemua()` saat `_inisialisasi()`, dan
 *      otomatis menyinkronkan kedua repositori via `simpanSemua(...)` tepat
 *      setelah setiap transaksi dibayar lunas.
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - *In-Memory* vs *Repository* = **Main Game Tanpa Save vs Memory Card / Cloud Save**:
 *   Program 3a-3d itu seperti main konsol tanpa *Memory Card*—begitu listrik
 *   mati, progres stok & poin balik ke nol. Dengan *Repository*, tiap selesai
 *   checkout program langsung menekan tombol *Save* ke berkas CSV!
 * - *Repository Interface* = **Colokan Adaptor Universal**:
 *   `Kasir` cukup memanggil kontrak `_barangRepo.simpanSemua(_etalase)` lewat
 *   interface `BarangRepository`. Ia tidak peduli di balik layar data disimpan
 *   ke CSV (`CsvBarangRepository`) atau nanti diganti ke database SQLite—persis
 *   seperti HP yang tetap ngecas pakai kabel USB baik dari PLN maupun powerbank.
 *
 * Standar Penamaan Internasional (Effective Dart - Google):
 * - Class / Interface            : UpperCamelCase (`BarangRepository`, `CsvBarangRepository`)
 * - Method, Variabel & Konstanta : lowerCamelCase (`muatSemua`, `simpanSemua`, `pemisahCsv`)
 *
 * Komparasi Singkat dengan C++ & Java (Baseline Learning):
 * - Di C++, kontrak Repository dibuat dengan class berisi *pure virtual
 *   function* (`virtual vector<Barang*> muatSemua() = 0;`) dan I/O berkas
 *   memakai `<fstream>` (`std::ifstream` / `std::ofstream`).
 * - Di Dart 3+, kontrak memakai `abstract interface class` (setara `interface`
 *   di Java), sedangkan baca-tulis berkas CSV UTF-8 tanpa BOM memakai
 *   `File.readAsLinesSync(encoding: utf8)` dan `File.writeAsStringSync(..., encoding: utf8)`
 *   dari `dart:io` + `dart:convert`.
 * ============================================================================
 */
// endregion

import 'dart:convert'; // Encoding utf8 eksplisit agar baca-tulis CSV konsisten tanpa BOM
import 'dart:io'; // Operasi File, Directory, dan stdin/stdout lintas OS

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

// region LAPISAN PERSISTENCE: REPOSITORY PATTERN POLIMORFIS (VERSI 3e10)

/**
 * Kontrak abstraksi akses data Barang.
 * Mengapa abstract interface class? Agar Kasir cukup mengenal "apa yang bisa
 * dilakukan" (muatSemua & simpanSemua), tanpa peduli media penyimpanannya.
 */
abstract interface class BarangRepository {
  List<Barang> muatSemua();

  void simpanSemua(List<Barang> daftarBarang);
}

/**
 * Kontrak abstraksi akses data Pelanggan beserta saldo poin Member-nya.
 */
abstract interface class PelangganRepository {
  List<Pelanggan> muatSemua();

  void simpanSemua(List<Pelanggan> daftarPelanggan);
}

/**
 * Implementasi BarangRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: kode;nama;kategori;harga;stok;jenis_subclass;info_khusus
 */
class CsvBarangRepository implements BarangRepository {
  static const String pemisahCsv = ';';
  static const String headerCsv = 'kode;nama;kategori;harga;stok;jenis_subclass;info_khusus';

  late final String _pathCsv;

  CsvBarangRepository([String pathCsv = 'katalog_3e10.csv']) {
    final bersih = pathCsv.trim();
    _pathCsv = bersih.isNotEmpty ? bersih : 'katalog_3e10.csv';
  }

  String getPathCsv() => _pathCsv;

  // 4 produk baseline acak Versi 3e10 (2 ganjil, 2 genap dari Master BRG01-BRG20)
  List<Barang> _buatDataSeedAwal() => [
        BarangKonsumsi('BRG02', 'Minyak Goreng Sawit 2 L', 'Sembako', 34000, 30, '10-12-2026'),
        BarangRumahTangga('BRG15', 'Sabun Mandi Batang 85 g', 'Perlengkapan Mandi', 4500, 70, 'BAIK'),
        BarangKonsumsi('BRG09', 'Air Mineral Galon 19 L', 'Minuman', 20000, 20, '15-10-2027'),
        BarangRumahTangga('BRG20', 'Pembersih Lantai Karbol Wangi Pouch 780 ml', 'Perlengkapan Rumah', 13000, 30, 'RUSAK_BERAT'),
      ];

  @override
  List<Barang> muatSemua() {
    final berkas = File(_pathCsv);
    if (!berkas.existsSync() || berkas.lengthSync() == 0) {
      final seed = _buatDataSeedAwal();
      simpanSemua(seed);
      print('[REPOSITORY] Seed awal barang ditulis ke $_pathCsv (${seed.length} produk).');
      return seed;
    }

    final List<Barang> hasil = [];
    try {
      final barisList = berkas.readAsLinesSync(encoding: utf8);
      for (int i = 0; i < barisList.length; i++) {
        String baris = barisList[i];
        if (i == 0 && baris.startsWith('\uFEFF')) {
          // Bersihkan penanda BOM bila berkas sempat diedit editor eksternal.
          baris = baris.substring(1);
        }
        final bersih = baris.trim();
        if (bersih.isEmpty || bersih.toLowerCase().startsWith('kode;')) {
          continue;
        }
        final kolom = bersih.split(pemisahCsv);
        if (kolom.length < 7) {
          continue;
        }
        final kode = kolom[0].trim();
        final nama = kolom[1].trim();
        final kategori = kolom[2].trim();
        final harga = int.tryParse(kolom[3].trim());
        final stok = int.tryParse(kolom[4].trim());
        if (harga == null || stok == null) {
          continue;
        }
        final jenisSubclass = kolom[5].trim();
        final infoKhusus = kolom[6].trim();

        // Rekonstruksi Polimorfis (Hydration): teks CSV -> instance subclass yang tepat!
        final jenisLower = jenisSubclass.toLowerCase();
        if (jenisLower == 'barangkonsumsi' || jenisLower == 'konsumsi') {
          hasil.add(BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus));
        } else if (jenisLower == 'barangrumahtangga' || jenisLower == 'rumah_tangga') {
          hasil.add(BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus));
        }
      }
    } catch (_) {
      print("[PERINGATAN] Gagal membaca berkas '$_pathCsv', menggunakan data seed sementara.");
      return _buatDataSeedAwal();
    }
    if (hasil.isEmpty) {
      final seed = _buatDataSeedAwal();
      simpanSemua(seed);
      print("[PERINGATAN] Isi '$_pathCsv' tidak memuat data barang valid; menulis ulang data seed (${seed.length} produk).");
      return seed;
    }
    return hasil;
  }

  @override
  void simpanSemua(List<Barang> daftarBarang) {
    String bersihCsv(String s) => s.replaceAll(';', ',').replaceAll(RegExp(r'[\r\n]+'), ' ');
    try {
      final buffer = StringBuffer()..write('$headerCsv\n');
      for (final b in daftarBarang) {
        String infoKhususCsv = '';
        if (b is BarangKonsumsi) {
          infoKhususCsv = b.getTanggalKadaluarsa();
        } else if (b is BarangRumahTangga) {
          infoKhususCsv = b.getKondisiKemasan();
        }
        buffer.write(
          '${bersihCsv(b.getKode())}$pemisahCsv'
          '${bersihCsv(b.getNama())}$pemisahCsv'
          '${bersihCsv(b.getKategori())}$pemisahCsv'
          '${b.getHarga()}$pemisahCsv'
          '${b.getStok()}$pemisahCsv'
          '${bersihCsv(b.getJenisSubclass())}$pemisahCsv'
          '${bersihCsv(infoKhususCsv)}\n',
        );
      }
      // writeAsStringSync dengan encoding utf8 menulis berkas UTF-8 tanpa BOM.
      File(_pathCsv).writeAsStringSync(buffer.toString(), encoding: utf8);
    } catch (_) {
      print("[PERINGATAN] Gagal menyimpan katalog ke '$_pathCsv'.");
    }
  }
}

/**
 * Implementasi PelangganRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: id;nama;tipe;no_member;poin
 */
class CsvPelangganRepository implements PelangganRepository {
  static const String pemisahCsv = ';';
  static const String headerCsv = 'id;nama;tipe;no_member;poin';

  late final String _pathCsv;

  CsvPelangganRepository([String pathCsv = 'pelanggan_3e10.csv']) {
    final bersih = pathCsv.trim();
    _pathCsv = bersih.isNotEmpty ? bersih : 'pelanggan_3e10.csv';
  }

  String getPathCsv() => _pathCsv;

  List<Pelanggan> _buatDataSeedAwal() => [
        PelangganReguler('PLG-01', 'Ibu Sari'),
        PelangganMember('PLG-02', 'Pak Andi', 'MBR-2026-01', 1200),
        PelangganMember('PLG-03', 'Mba Rina', 'MBR-2026-02', 0),
      ];

  @override
  List<Pelanggan> muatSemua() {
    final berkas = File(_pathCsv);
    if (!berkas.existsSync() || berkas.lengthSync() == 0) {
      final seed = _buatDataSeedAwal();
      simpanSemua(seed);
      print('[REPOSITORY] Seed awal pelanggan ditulis ke $_pathCsv (${seed.length} pelanggan).');
      return seed;
    }

    final List<Pelanggan> hasil = [];
    try {
      final barisList = berkas.readAsLinesSync(encoding: utf8);
      for (int i = 0; i < barisList.length; i++) {
        String baris = barisList[i];
        if (i == 0 && baris.startsWith('\uFEFF')) {
          baris = baris.substring(1);
        }
        final bersih = baris.trim();
        if (bersih.isEmpty || bersih.toLowerCase().startsWith('id;')) {
          continue;
        }
        final kolom = bersih.split(pemisahCsv);
        if (kolom.length < 5) {
          continue;
        }
        final id = kolom[0].trim();
        final nama = kolom[1].trim();
        final tipe = kolom[2].trim();
        final noMember = kolom[3].trim();
        final poin = int.tryParse(kolom[4].trim()) ?? 0;

        // Rekonstruksi Polimorfis PelangganReguler vs PelangganMember
        if (tipe.toLowerCase() == 'member') {
          hasil.add(PelangganMember(id, nama, noMember, poin));
        } else {
          hasil.add(PelangganReguler(id, nama));
        }
      }
    } catch (_) {
      print("[PERINGATAN] Gagal membaca berkas '$_pathCsv', menggunakan data seed sementara.");
      return _buatDataSeedAwal();
    }
    if (hasil.isEmpty) {
      final seed = _buatDataSeedAwal();
      simpanSemua(seed);
      print("[PERINGATAN] Isi '$_pathCsv' tidak memuat data pelanggan valid; menulis ulang data seed (${seed.length} pelanggan).");
      return seed;
    }
    return hasil;
  }

  @override
  void simpanSemua(List<Pelanggan> daftarPelanggan) {
    String bersihCsv(String s) => s.replaceAll(';', ',').replaceAll(RegExp(r'[\r\n]+'), ' ');
    try {
      final buffer = StringBuffer()..write('$headerCsv\n');
      for (final p in daftarPelanggan) {
        if (p is PelangganMember) {
          buffer.write(
            '${bersihCsv(p.getIdPelanggan())}$pemisahCsv'
            '${bersihCsv(p.getNamaPelanggan())}$pemisahCsv'
            'Member$pemisahCsv'
            '${bersihCsv(p.getNoMember())}$pemisahCsv'
            '${p.getPoin()}\n',
          );
        } else {
          buffer.write(
            '${bersihCsv(p.getIdPelanggan())}$pemisahCsv'
            '${bersihCsv(p.getNamaPelanggan())}$pemisahCsv'
            'Reguler$pemisahCsv'
            '-$pemisahCsv'
            '0\n',
          );
        }
      }
      File(_pathCsv).writeAsStringSync(buffer.toString(), encoding: utf8);
    } catch (_) {
      print("[PERINGATAN] Gagal menyimpan pelanggan ke '$_pathCsv'.");
    }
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
  static const String versiProgram = 'Versi 3e10';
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
        'Kasir / Engine        : PBO $versiProgram (Repository Pattern Polimorfis)',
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

/**
 * Dependency Injection via Constructor:
 * Kasir tidak membuat sendiri `CsvBarangRepository(...)` di dalam kelas,
 * melainkan disuntikkan lewat parameter bertipe interface agar fleksibel.
 */
class Kasir {
  static const String namaPengembang = 'Rakhmat Dedi G';
  static const String versiProgram = 'Versi 3e10';
  static const String namaMahasiswa = 'Budi Santoso';
  static const String npmMahasiswa = '22081010099';
  static const String kelasMahasiswa = 'IF-26-PBO';

  static const int _inputValid = 1;
  static const int _inputInvalid = 0;
  static const int _inputEof = -1;

  final String _prefixTransaksi;
  late final BarangRepository _barangRepo;
  late final PelangganRepository _pelangganRepo;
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
  ]) {
    _barangRepo = barangRepo ?? CsvBarangRepository();
    _pelangganRepo = pelangganRepo ?? CsvPelangganRepository();
    _inisialisasi();
  }

  // Muat data polimorfis dari Repository saat aplikasi dibuka (Load phase).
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
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3e10)');
    print('     PBO ENGINE: REPOSITORY PATTERN POLIMORFIS (CSV PERSISTENCE LAYER)');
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
    print('         Program Kasir 3e10 Selesai Dieksekusi dengan Bersih & Tertib.');
    print('Pengembang : $namaPengembang');
    print('Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa');
    print('Versi Program : $versiProgram');
    print('=' * 82);
  }

  void tampilkanDetailKatalog() {
    print('\nINSPEKSI DETAIL KATALOG DARI REPOSITORY VIA CETAKABLE & DISKONABLE:');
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
    print('\nDAFTAR PELANGGAN TERDAFTAR (TERMUAT DARI REPOSITORY):');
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
    stdout.write('Masukkan Kode SKU Barang (misal BRG09): ');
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
    // Save phase: sinkronkan mutasi stok & saldo poin ke CSV segera setelah transaksi lunas.
    _barangRepo.simpanSemua(_etalase);
    _pelangganRepo.simpanSemua(_daftarPelanggan);
    _riwayatTransaksi.add(trx);
    cetakDokumenCetakable(trx);
    print('[PERSISTENCE] Katalog & saldo pelanggan berhasil disinkronkan ke disk (CSV).');
    trx.eksporNotaBerkas('struk_${trx.getNoTransaksi()}.txt');
    return trx.hitungTotalAkhir();
  }

  void tampilkanRekapitulasiShift() {
    print('');
    print('=' * 82);
    print('   LAPORAN REKAPITULASI SHIFT KASIR & STATUS PERSISTENSI REPOSITORY');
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

    print('\nSTATUS SISA STOK PADA OBJEK ETALASE (TERSIMPAN DI CSV):');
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
  final BarangRepository barangRepo = CsvBarangRepository('katalog_3e10.csv');
  final PelangganRepository pelangganRepo = CsvPelangganRepository('pelanggan_3e10.csv');
  final kasir = Kasir('TRX261201-', barangRepo, pelangganRepo);
  kasir.jalankanShift();
}

// endregion

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Mengapa Memisahkan Repository dari Entity & Controller (Separation of Concerns):
 *    - Class `Barang` dan `Pelanggan` berfokus penuh pada aturan bisnis domain
 *      (diskon kadaluarsa, kondisi kemasan, akumulasi & redeem poin).
 *    - Class `Kasir` berfokus mengatur alur transaksi konsumen.
 *    - Detail baca/tulis berkas CSV diisolasi di `CsvBarangRepository` dan
 *      `CsvPelangganRepository` agar pergantian media penyimpanan tidak
 *      merusak kode bisnis utama.
 *
 * 2. Dependency Injection (DI) & Loose Coupling pada `Kasir`:
 *    - `Kasir` menerima parameter bertipe interface `BarangRepository` dan
 *      `PelangganRepository` melalui konstruktornya (opsional dengan fallback
 *      default ke `CsvBarangRepository` & `CsvPelangganRepository`).
 *    - Dengan cara ini, `Kasir` mudah diuji dengan repositori tiruan atau
 *      diganti dari CSV ke SQLite tanpa mengubah satu baris pun alur kasir.
 *
 * 3. Rekonstruksi Polimorfis (Polymorphic Hydration) & UTF-8 Tanpa BOM:
 *    - Karena `Barang` dan `Pelanggan` bertipe `abstract`, `muatSemua()` wajib
 *      membaca kolom penanda subclass (`BarangKonsumsi` vs `BarangRumahTangga`,
 *      `Member` vs `Reguler`) untuk membangun instance konkret yang tepat.
 *    - Berkas CSV ditulis UTF-8 tanpa BOM agar kolom pertama (`kode`/`id`)
 *      tidak tercemar karakter tersembunyi `0xEF 0xBB 0xBF` saat diparsing.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh operasi `File` CSV langsung di dalam `Barang` atau `Pelanggan`
 *      (melanggar Single Responsibility Principle).
 *    - Lupa memanggil `simpanSemua(...)` setelah `prosesPelunasan()` sehingga
 *      mutasi stok & saldo poin hilang saat program ditutup.
 * ============================================================================
 */
// endregion
