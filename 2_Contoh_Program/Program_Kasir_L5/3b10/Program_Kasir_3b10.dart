/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b10.dart
 * Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)
 * ============================================================================
 */

import 'dart:io';

class Barang {
  final String _kode;
  final String _nama;
  final String _kategori;
  final int _harga;
  int _stok;

  static String formatRupiah(int nominal) {
    if (nominal == 0) return '0';
    final negatif = nominal < 0;
    final teks = nominal.abs().toString();
    final sb = StringBuffer();
    var hitung = 0;
    for (var i = teks.length - 1; i >= 0; i--) {
      sb.write(teks[i]);
      hitung++;
      if (hitung % 3 == 0 && i > 0) sb.write('.');
    }
    final hasil = sb.toString().split('').reversed.join();
    return negatif ? '-$hasil' : hasil;
  }

  Barang(this._kode, this._nama, this._kategori, int harga, int stok)
      : _harga = harga < 0 ? 0 : harga,
        _stok = stok < 0 ? 0 : stok;

  String getKode() => _kode;
  String getNama() => _nama;
  String getKategori() => _kategori;
  int getHarga() => _harga;
  int getStok() => _stok;
  void setStok(int stokBaru) { if (stokBaru >= 0) _stok = stokBaru; }
  bool isStokCukup(int kuantitas) => kuantitas > 0 && kuantitas <= _stok;
  void kurangiStok(int kuantitas) { if (isStokCukup(kuantitas)) _stok -= kuantitas; }
  String getJenisSubclass() => 'Barang';

  void tampilkanBaris(int noUrut) {
    print(
      '| ${noUrut.toString().padLeft(2)} | ${_kode.padRight(6)} | ${_nama.padRight(40)} | '
      '${_kategori.padRight(18)} | ${getJenisSubclass().padRight(17)} | '
      'Rp ${formatRupiah(_harga).padLeft(9)} | ${_stok.toString().padLeft(4)} |',
    );
  }

  void tampilkanDetail() {
    print('Kode            : $_kode');
    print('Nama            : $_nama');
    print('Kategori        : $_kategori');
    print('Harga           : Rp ${formatRupiah(_harga)} (Stok: $_stok)');
  }
}

class BarangKonsumsi extends Barang {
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

  bool isMendekatiKadaluarsa(int sisaHariAmbang) {
    final parts = _tanggalKadaluarsa.split('-');
    if (parts.length != 3) return false;
    final dd = int.tryParse(parts[0]);
    final mm = int.tryParse(parts[1]);
    final yyyy = int.tryParse(parts[2]);
    if (dd == null || mm == null || yyyy == null || mm < 1 || mm > 12 || dd < 1 || dd > 31) {
      return false;
    }
    final tglExp = DateTime(yyyy, mm, dd);
    if (tglExp.year != yyyy || tglExp.month != mm || tglExp.day != dd) return false;
    final now = DateTime.now();
    final hariIni = DateTime(now.year, now.month, now.day);
    return tglExp.difference(hariIni).inDays <= sisaHariAmbang;
  }

  @override
  String getJenisSubclass() => 'BarangKonsumsi';

  @override
  void tampilkanDetail() {
    super.tampilkanDetail();
    print('Tgl. Kadaluarsa : $_tanggalKadaluarsa');
    if (isMendekatiKadaluarsa(30)) {
      print('[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!');
    }
  }
}

class BarangRumahTangga extends Barang {
  static const _kondisiValid = {'BAIK', 'RUSAK_RINGAN', 'RUSAK_BERAT'};
  String _kondisiKemasan;

  BarangRumahTangga(
    super.kode,
    super.nama,
    super.kategori,
    super.harga,
    super.stok,
    String kondisiAwal,
  ) : _kondisiKemasan = _kondisiValid.contains(kondisiAwal) ? kondisiAwal : 'BAIK';

  String getKondisiKemasan() => _kondisiKemasan;

  void setKondisiKemasan(String kondisi) {
    if (_kondisiValid.contains(kondisi)) _kondisiKemasan = kondisi;
  }

  @override
  String getJenisSubclass() => 'BarangRumahTangga';

  @override
  void tampilkanDetail() {
    super.tampilkanDetail();
    print('Kondisi Kemasan : $_kondisiKemasan');
  }
}

class ItemBelanja {
  final Barang _barang;
  final int _kuantitas;

  ItemBelanja(this._barang, int kuantitas) : _kuantitas = kuantitas < 0 ? 0 : kuantitas;

  Barang getBarang() => _barang;
  int getKuantitas() => _kuantitas;
  int hitungSubtotal() => _barang.getHarga() * _kuantitas;

  void tampilkanBarisItem(int noUrut) {
    print(
      '$noUrut. ${_barang.getNama().padRight(40)} x ${_kuantitas.toString().padLeft(3)} '
      '@ Rp ${Barang.formatRupiah(_barang.getHarga()).padLeft(7)} = '
      'Rp ${Barang.formatRupiah(hitungSubtotal()).padLeft(9)}',
    );
  }
}

class Transaksi {
  static const _namaPengembang = 'Rakhmat Dedi G';
  static const _versiProgram = 'Versi 3b10';
  static const _namaMahasiswa = 'Budi Santoso';
  static const _npmMahasiswa = '22081010099';
  static const _kelasMahasiswa = 'IF-26-PBO';

  final String _noTransaksi;
  final List<ItemBelanja> _daftarItem = [];
  int _uangBayar = 0;

  Transaksi(this._noTransaksi);

  String getNoTransaksi() => _noTransaksi;
  int getUangBayar() => _uangBayar;
  void setUangBayar(int nominal) => _uangBayar = nominal >= 0 ? nominal : 0;
  bool isKeranjangKosong() => _daftarItem.isEmpty;

  bool tambahItem(Barang barang, int kuantitas) {
    if (kuantitas <= 0) return false;
    var totalQty = kuantitas;
    for (final item in _daftarItem) {
      if (identical(item.getBarang(), barang)) totalQty += item.getKuantitas();
    }
    if (!barang.isStokCukup(totalQty)) return false;
    _daftarItem.add(ItemBelanja(barang, kuantitas));
    return true;
  }

  int hitungTotalTagihan() => _daftarItem.fold(0, (sum, item) => sum + item.hitungSubtotal());
  bool isPembayaranCukup() => !isKeranjangKosong() && _uangBayar >= hitungTotalTagihan();
  int hitungKembalian() {
    final total = hitungTotalTagihan();
    return _uangBayar >= total ? _uangBayar - total : 0;
  }

  void prosesPelunasan() {
    if (!isPembayaranCukup()) return;
    for (final item in _daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
  }

  void cetakRingkasanKeranjang() {
    print('\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):');
    print('-' * 78);
    for (var i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    print('-' * 78);
    print('TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(hitungTotalTagihan())}');
  }

  void cetakStruk() {
    print('\n${'=' * 78}');
    print('                    STRUK PEMBELIAN WARUNG MAKMUR JAYA');
    print('=' * 78);
    print('No. Transaksi         : $_noTransaksi');
    print('Waktu Transaksi       : 30/11/2026 14:00 WIB');
    print('-' * 78);
    for (var i = 0; i < _daftarItem.length; i++) {
      _daftarItem[i].tampilkanBarisItem(i + 1);
    }
    print('-' * 78);
    print('Total Tagihan         : Rp ${Barang.formatRupiah(hitungTotalTagihan())}');
    print('Uang Dibayar          : Rp ${Barang.formatRupiah(_uangBayar)}');
    print('Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian())}');
    print('=' * 78);
  }

  void eksporNotaBerkas(String namaBerkas) {
    final sb = StringBuffer()
      ..writeln('=' * 78)
      ..writeln('                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN')
      ..writeln('       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung')
      ..writeln('=' * 78)
      ..writeln('No. Transaksi         : $_noTransaksi')
      ..writeln('Waktu Transaksi       : 30/11/2026 14:00 WIB')
      ..writeln('Kasir / Engine        : PBO $_versiProgram (Pewarisan: BarangKonsumsi & BarangRumahTangga)')
      ..writeln('Identitas             : $_namaPengembang | $_namaMahasiswa ($_npmMahasiswa / $_kelasMahasiswa)')
      ..writeln('-' * 78)
      ..writeln('${'Nama Barang'.padRight(40)}| ${'Qty'.padLeft(3)} | ${'Harga'.padRight(12)} | ${'Subtotal'.padRight(13)}')
      ..writeln('-' * 78);
    for (final item in _daftarItem) {
      final b = item.getBarang();
      sb.writeln(
        '${b.getNama().padRight(40)}| ${item.getKuantitas().toString().padLeft(3)} | '
        'Rp ${Barang.formatRupiah(b.getHarga()).padLeft(9)} | '
        'Rp ${Barang.formatRupiah(item.hitungSubtotal()).padLeft(10)}',
      );
    }
    sb
      ..writeln('-' * 78)
      ..writeln('Total Tagihan         : Rp ${Barang.formatRupiah(hitungTotalTagihan())}')
      ..writeln('Uang Dibayar          : Rp ${Barang.formatRupiah(_uangBayar)}')
      ..writeln('Uang Kembalian        : Rp ${Barang.formatRupiah(hitungKembalian())}')
      ..writeln('=' * 78)
      ..writeln('     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.')
      ..writeln('                      Terima Kasih Atas Kunjungan Anda!');
    try {
      File(namaBerkas).writeAsStringSync(sb.toString());
      print("[INFO] Nota resmi berhasil diekspor ke '$namaBerkas'");
    } catch (_) {
      print("[PERINGATAN] Gagal menulis nota ke berkas '$namaBerkas'.");
    }
  }
}

class Kasir {
  static const _namaPengembang = 'Rakhmat Dedi G';
  static const _versiProgram = 'Versi 3b10';
  static const _namaMahasiswa = 'Budi Santoso';
  static const _npmMahasiswa = '22081010099';
  static const _kelasMahasiswa = 'IF-26-PBO';

  final String _prefixTransaksi;
  final List<Barang> _etalase = [];
  int _totalPelanggan = 0;
  int _totalOmset = 0;

  Kasir(this._prefixTransaksi) {
    _inisialisasiKatalog();
  }

  void _inisialisasiKatalog() {
    _etalase
      ..clear()
      ..add(BarangRumahTangga('BRG19', 'Cairan Pencuci Piring Jeruk Nipis 750 ml', 'Perlengkapan Rumah', 14000, 45, 'BAIK'))
      ..add(BarangKonsumsi('BRG07', 'Teh Celup Melati Kotak 25s', 'Minuman', 7500, 50, '15-06-2027'))
      ..add(BarangRumahTangga('BRG15', 'Sabun Mandi Batang 85 g', 'Perlengkapan Mandi', 4500, 70, 'RUSAK_RINGAN'))
      ..add(BarangKonsumsi('BRG12', 'Mie Instan Goreng Spesial 85 g', 'Makanan Cepat Saji', 3500, 100, '05-12-2026'));
  }

  int? _bacaBilanganBulat(String prompt) {
    while (true) {
      stdout.write(prompt);
      final line = stdin.readLineSync();
      if (line == null) return null;
      final val = int.tryParse(line.trim());
      if (val != null) return val;
      print('[GALAT] Input harus berupa bilangan bulat!');
    }
  }

  void tampilkanHeaderProgram() {
    print('=' * 80);
    print('             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)');
    print('        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)');
    print('       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
    print('=' * 80);
    print('Identitas Pengembang : $_namaPengembang');
    print('-' * 80);
    print('Identitas Mahasiswa  :');
    print('Nama          : $_namaMahasiswa');
    print('NPM           : $_npmMahasiswa');
    print('Kelas         : $_kelasMahasiswa');
    print('Versi Program : $_versiProgram');
    print('-' * 80);
  }

  void tampilkanFooterProgram() {
    print('=' * 80);
    print('         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA');
    print('         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.');
    print('Pengembang : $_namaPengembang');
    print('Mahasiswa  : $_namaMahasiswa | NPM: $_npmMahasiswa | Kelas: $_kelasMahasiswa');
    print('Versi Program : $_versiProgram');
    print('=' * 80);
  }

  void tampilkanDetailKatalog() {
    print('\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override tampilkanDetail):');
    print('-' * 80);
    for (final b in _etalase) {
      b.tampilkanDetail();
      print('-' * 80);
    }
  }

  void tampilkanTabelEtalase() {
    print('\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):');
    print('-' * 114);
    print('| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |');
    print('-' * 114);
    for (var i = 0; i < _etalase.length; i++) {
      _etalase[i].tampilkanBaris(i + 1);
    }
    print('-' * 114);
  }

  int prosesSatuPelanggan(int noUrut) {
    print('\n>>> MEMULAI TRANSAKSI KONSUMEN #$noUrut <<<');
    final trx = Transaksi('$_prefixTransaksi${noUrut.toString().padLeft(3, '0')}');

    while (true) {
      tampilkanTabelEtalase();
      final pilihan = _bacaBilanganBulat('Pilih Nomor Barang (1-${_etalase.length}) atau 0 untuk Selesai: ');
      if (pilihan == null) return 0;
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
      final target = _etalase[pilihan - 1];
      final qty = _bacaBilanganBulat('Masukkan Kuantitas Beli untuk [${target.getNama()}]: ');
      if (qty == null) return 0;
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
    while (true) {
      final bayar = _bacaBilanganBulat('\nMasukkan Uang Tunai Pembayaran (Rp): ');
      if (bayar == null) return 0;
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
    print('\n${'=' * 80}');
    print('           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK');
    print('=' * 80);
    print('Total Pelanggan Terlayani : $_totalPelanggan Orang');
    print('Total Omset Penjualan     : Rp ${Barang.formatRupiah(_totalOmset)}');
    print('\nSTATUS SISA STOK PADA OBJEK ETALASE:');
    print('-' * 91);
    print('| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |');
    print('-' * 91);
    for (var i = 0; i < _etalase.length; i++) {
      final b = _etalase[i];
      print('| ${(i + 1).toString().padLeft(2)} | ${b.getKode().padRight(6)} | ${b.getNama().padRight(40)} | ${b.getKategori().padRight(18)} | ${b.getStok().toString().padLeft(9)} |');
    }
    print('-' * 91);
  }

  void jalankanShift() {
    tampilkanHeaderProgram();
    tampilkanDetailKatalog();
    while (true) {
      _totalPelanggan++;
      _totalOmset += prosesSatuPelanggan(_totalPelanggan);
      final lanjut = _bacaBilanganBulat('\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ');
      if (lanjut != 1) break;
    }
    tampilkanRekapitulasiShift();
    tampilkanFooterProgram();
  }
}

void main() {
  final kasir = Kasir('TRX261130-');
  kasir.jalankanShift();
}
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main -> Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *         -> tampilkanDetailKatalog() [uji @Override tampilkanDetail()]
 *         -> Loop Shift -> prosesSatuPelanggan() -> rekapitulasi & footer.
 *
 * 2. Catatan Teknis Pewarisan (Inheritance):
 *    - Subclass mewarisi seluruh method publik & perilaku superclass 'Barang'.
 *    - Konstruktor subclass wajib memanggil konstruktor induk (super / base)
 *      lebih dulu agar atribut privat induk terinisialisasi sempurna.
 *    - Upcasting: koleksi bertipe 'Barang' dapat menyimpan 'BarangKonsumsi' dan
 *      'BarangRumahTangga' tanpa perlu mengubah 'ItemBelanja' atau 'Transaksi'.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh perintah lain sebelum pemanggilan konstruktor induk (super/base).
 *    - Mengakses langsung atribut 'private' milik superclass dari subclass
 *      (seharusnya lewat getter seperti getHarga() atau getNama()).
 * ============================================================================
 */
