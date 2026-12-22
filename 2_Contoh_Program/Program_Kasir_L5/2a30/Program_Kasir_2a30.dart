/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : Dart (Google Modern Client-Optimized Language)
 * Target UI    : Flutter (Aplikasi Kasir POS Multiplatform: Android, iOS, Desktop, Web)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a30 (EVOLUSI DARI VERSI 2a21):
 * Pada Versi 2a21, kita sudah memisahkan validasi ke fungsi predikat boolean.
 * Namun fungsi main() masih "gemuk" (bloated main) karena menampung detail
 * perulangan keranjang belanja, pembayaran, pencetakan struk, dan rekapitulasi.
 * Pada Versi 2a30, kita menerapkan prinsip industri CLEAN MAIN ARCHITECTURE
 * dan Separation of Concerns (SoC):
 * 1. Fungsi Orkestrasi Sesi Mandiri:
 *    - layaniTransaksiPelanggan(...) -> int
 *      Membungkus seluruh siklus belanja 1 pelanggan (tampil etalase, input
 *      keranjang dengan predikat guarding, pembayaran tunai, cetak struk) lalu
 *      mengembalikan (return) nominal total tagihan bersih ke main().
 * 2. Prosedur Rekapitulasi Terisolasi:
 *    - cetakLaporanRekapitulasi(...) -> void
 *      Memisahkan laporan penutupan shift kasir dari fungsi main().
 * 3. Clean Main Routine (<= 35 Baris):
 *    - Fungsi main() bertindak murni sebagai konduktor/orkestrator tingkat
 *      tinggi (inisialisasi data, header, loop sesi, rekapitulasi, footer).
 * 4. Paradigma Prosedural Modular:
 *    - Seluruh solusi masih memakai fungsi dan prosedur bebas di RAM (BELUM
 *      menggunakan konsep OOP/objek atau operasi berkas permanen).
 *
 * JEMBATAN KOMPARASI SINTAKS DART VS C++ (ATURAN 13):
 * - Output Terminal: print() dan stdout.write() di Dart adalah padanan dari
 *   cout << di C++. Bedanya, print() otomatis menambah baris baru (seperti
 *   cout << ... << endl), sedangkan stdout.write() tidak menambah newline.
 * - Tipe Data & Null Safety: Dart bersifat statically typed seperti C++,
 *   namun dilengkapi Sound Null Safety ('String?' artinya boleh null saat EOF).
 * - Struktur Program: Seperti C++, Dart bisa langsung menulis fungsi main()
 *   di level teratas (top-level) secara prosedural tanpa pembungkus class.
 * - Array vs List: Array statis C++ ('string kode[]') dipadankan dengan
 *   koleksi dinamis bertipe 'List<String>' di Dart.
 *
 * Naming Conventions (Effective Dart Guidelines - Aturan 4.3):
 * - Fungsi predikat boolean: lowerCamelCase diawali kata tanya (isPilihanValid,
 *   isKuantitasValid, isUangKurang, isKonfirmasiValid).
 * - Prosedur & fungsi komputasi: lowerCamelCase diawali kata kerja
 *   (hitungSubtotal, layaniTransaksiPelanggan, cetakLaporanRekapitulasi).
 * - Konstanta & variabel: Effective Dart merekomendasikan lowerCamelCase
 *   untuk seluruh variabel/konstanta (misal: jumlahMaster, maxKeranjang) agar
 *   konsisten dan mudah dibaca, termasuk lima identitas template Aturan 12
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Program contoh dosen ini memuat tepat 4 produk acak non-sekuensial:
 *   1. BRG09 - Kopi Bubuk Robusta Lampung 250 g (Rp 22500)
 *   2. BRG12 - Mie Instan Goreng Spesial 85 g   (Rp 3500)
 *   3. BRG01 - Beras Ramos Pandan Wangi 5 kg    (Rp 72500)
 *   4. BRG16 - Pasta Gigi Herbal                (Rp 12500)
 * - Atribut jumlah persediaan gudang dan ukuran kemasan sengaja dihilangkan
 *   untuk dilengkapi mahasiswa pada tugas modifikasi (10 produk acak).
 */

import 'dart:io'; // Pustaka I/O terminal & sistem (stdin, stdout, stderr, exit) untuk pengganti <iostream> C++

// ============================================================================
// IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
// ============================================================================
// Catatan: Pakai lowerCamelCase sesuai Effective Dart & kontrak Aturan 12
const String namaPengembang = 'Rakhmat Dedi G';
const String namaMahasiswa  = 'Budi Santoso';
const String npmMahasiswa   = '22081010099';
const String kelasMahasiswa = 'IF-26-PBO';
const String versiProgram   = 'Versi 2a30';

// Penanda global status End-Of-File stdin agar loop aman seperti !cin.eof() di C++
bool eofTercapai = false;

// ============================================================================
// SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN ('void')
// ============================================================================

/// Prosedur 1: cetakGarisPemisah
/// Mencetak garis horizontal dengan karakter dan panjang fleksibel.
void cetakGarisPemisah([String karakter = '=', int panjang = 74]) {
  // Di Dart, string * int mengulang karakter (lebih ringkas dari setfill/setw C++)
  print(karakter * panjang);
}

/// Prosedur 2: tampilkanHeaderProgram
/// Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
void tampilkanHeaderProgram() {
  cetakGarisPemisah('=', 74);
  print('             SISTEM KASIR WARUNG MAKMUR JAYA ($versiProgram)');
  print('     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture');
  cetakGarisPemisah('=', 74);
  print('Pengembang : $namaPengembang');
  print('Mahasiswa  : $namaMahasiswa (NPM: $npmMahasiswa)');
  print('Kelas      : $kelasMahasiswa');
  print('Status     : Baseline Reference $versiProgram (Prosedural Modular)');
  cetakGarisPemisah('-', 74);
  print('');
}

/// Prosedur 3: tampilkanFooterProgram
/// Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12.
void tampilkanFooterProgram() {
  print('');
  cetakGarisPemisah('=', 74);
  print('                    STATUS SESI KASIR TELAH DITUTUP');
  cetakGarisPemisah('=', 74);
  print('Pengembang : $namaPengembang');
  print('Mahasiswa  : $namaMahasiswa');
  print('NPM        : $npmMahasiswa');
  print('Kelas      : $kelasMahasiswa');
  print('Versi      : $versiProgram - Sesi Shift Kasir Berakhir dengan Aman');
  cetakGarisPemisah('=', 74);
}

/// Prosedur 4: tampilkanEtalase
/// Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi.
void tampilkanEtalase(
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  int jumlahMaster,
) {
  print('DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:');
  cetakGarisPemisah('-', 83);
  // padRight/padLeft adalah padanan left/right + setw() milik <iomanip> di C++
  print(
    'No'.padRight(4) +
    'Kode'.padRight(8) +
    'Nama Barang'.padRight(35) +
    'Kategori'.padRight(21) +
    'Harga Satuan'.padLeft(15),
  );
  cetakGarisPemisah('-', 83);

  for (int i = 0; i < jumlahMaster; i++) {
    print(
      '${i + 1}'.padRight(4) +
      kode[i].padRight(8) +
      nama[i].padRight(35) +
      kategori[i].padRight(21) +
      'Rp ${harga[i]}'.padLeft(15),
    );
  }
  cetakGarisPemisah('-', 83);
  print('');
}

/// Prosedur 5: cetakStrukBelanja
/// Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas.
void cetakStrukBelanja(
  List<String> nama,
  List<int> harga,
  List<int> keranjangIndex,
  List<int> keranjangQty,
  List<int> keranjangSubtotal,
  int jumlahItem,
  int totalTagihan,
  int uangBayar,
  int uangKembalian,
  String waktuTransaksi,
) {
  print('');
  cetakGarisPemisah('-', 74);
  print('                            WARUNG MAKMUR JAYA');
  print('      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
  print('                   (Seputaran Kampus Teknokrat Indonesia)');
  cetakGarisPemisah('-', 74);
  print('Waktu Transaksi : $waktuTransaksi');
  print('Kasir Bertugas  : $namaMahasiswa ($npmMahasiswa)');
  cetakGarisPemisah('-', 74);
  print(
    'No.'.padRight(4) +
    'Nama Barang'.padRight(35) +
    'Harga Satuan'.padLeft(14) +
    'Qty'.padLeft(6) +
    'Subtotal'.padLeft(15),
  );
  cetakGarisPemisah('-', 74);

  for (int i = 0; i < jumlahItem; i++) {
    final int idx = keranjangIndex[i];
    print(
      '${i + 1}.'.padRight(4) +
      nama[idx].padRight(35) +
      'Rp ${harga[idx]}'.padLeft(14) +
      '${keranjangQty[i]}'.padLeft(6) +
      'Rp ${keranjangSubtotal[i]}'.padLeft(15),
    );
  }
  cetakGarisPemisah('-', 74);
  print('${'Total Belanja Kotor'.padRight(48)}: Rp $totalTagihan');
  print('${'TOTAL TAGIHAN BERSIH'.padRight(48)}: Rp $totalTagihan');
  cetakGarisPemisah('-', 74);
  print('${'Uang Tunai Diterima'.padRight(48)}: Rp $uangBayar');
  print('${'Uang Kembalian'.padRight(48)}: Rp $uangKembalian');
  cetakGarisPemisah('=', 74);
  print('              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA');
  print('      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)');
  cetakGarisPemisah('-', 74);
  print('INFORMASI & KEBIJAKAN TOKO:');
  print('1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).');
  print('2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.');
  cetakGarisPemisah('=', 74);
  print('');
}

/// Prosedur 6: cetakLaporanRekapitulasi
/// Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari.
void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, String waktuTutup) {
  cetakGarisPemisah('=', 74);
  print('               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR');
  cetakGarisPemisah('=', 74);
  print('Waktu Penutupan Shift       : $waktuTutup');
  print('Kasir Bertugas              : $namaMahasiswa (NPM: $npmMahasiswa)');
  print('Jumlah Pelanggan Dilayani   : $totalPelanggan Orang');
  print('Total Omset Penjualan Bersih: Rp $totalOmset');
  cetakGarisPemisah('=', 74);
}

// ============================================================================
// SUBPROGRAM FUNGSI KALKULASI & UTILITAS ('return value')
// ============================================================================

/// Fungsi 1: hitungSubtotal (Perkalian Harga x Kuantitas)
int hitungSubtotal(int harga, int kuantitas) => harga * kuantitas;

/// Fungsi 2: hitungKembalian (Pengurangan Uang Bayar - Total Tagihan)
int hitungKembalian(int totalTagihan, int uangBayar) => uangBayar - totalTagihan;

/// Fungsi 3: dapatkanWaktuSistem (Jejak waktu transaksi standar Indonesia)
String dapatkanWaktuSistem() => '16-11-2026 10:30:00';

// ============================================================================
// SUBPROGRAM FUNGSI VALIDASI PREDIKAT ('bool')
// ============================================================================

/// Fungsi Predikat 1: isPilihanValid
/// Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
bool isPilihanValid(int pilihan, int jumlahMaster) =>
    pilihan >= 1 && pilihan <= jumlahMaster;

/// Fungsi Predikat 2: isKuantitasValid
/// Memastikan kuantitas barang bernilai positif (> 0).
bool isKuantitasValid(int kuantitas) => kuantitas > 0;

/// Fungsi Predikat 3: isUangKurang
/// Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
bool isUangKurang(int totalTagihan, int uangBayar) => uangBayar < totalTagihan;

/// Fungsi Predikat 4: isKonfirmasiValid
/// Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
bool isKonfirmasiValid(int konfirmasi) => konfirmasi == 1 || konfirmasi == 0;

// ============================================================================
// HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
// ============================================================================

/// Helper: bacaBarisTerminal
/// Membaca satu baris dari stdin secara aman; mengembalikan null jika stream EOF.
String? bacaBarisTerminal(String prompt) {
  // stdout.write() setara dengan cout << tanpa newline agar kursor tetap di baris prompt
  stdout.write(prompt);
  final String? baris = stdin.readLineSync();
  if (baris == null) {
    eofTercapai = true;
    return null;
  }
  return baris.trim();
}

/// Helper: bacaKonfirmasi
/// Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf/EOF.
int bacaKonfirmasi(String prompt, String pesanError) {
  while (true) {
    final String? raw = bacaBarisTerminal(prompt);
    // Jika stdin mencapai EOF (aliran input habis), akhiri loop dengan aman seperti cin.eof() C++
    if (raw == null) {
      print('');
      return 0;
    }
    // int.tryParse() mencegah crash saat user mengetik huruf (mirip validasi stream C++)
    final int? konfirmasi = int.tryParse(raw);
    if (konfirmasi != null && isKonfirmasiValid(konfirmasi)) {
      print('');
      return konfirmasi;
    }
    print(pesanError);
  }
}

// ============================================================================
// FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
// ============================================================================

/// Fungsi Orkestrasi: layaniTransaksiPelanggan
/// Mengelola seluruh alur belanja 1 pelanggan secara mandiri dan terisolasi,
/// lalu mengembalikan (return) nominal tagihan bersih ke main() untuk diakumulasi.
int layaniTransaksiPelanggan(
  int nomorPelanggan,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  int jumlahMaster,
) {
  // Buffer keranjang lokal: otomatis segar/bersih setiap kali fungsi sesi dipanggil
  const int maxKeranjang = 50;
  final List<int> keranjangIndex = [];
  final List<int> keranjangQty = [];
  final List<int> keranjangSubtotal = [];

  final String waktuTransaksi = dapatkanWaktuSistem();
  print('>>> MEMULAI TRANSAKSI PELANGGAN KE-$nomorPelanggan <<<');
  print('Waktu Sistem : $waktuTransaksi');
  cetakGarisPemisah('-', 74);

  // Panggil prosedur tampilan katalog produk
  tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster);

  // Loop input keranjang belanja satu pelanggan
  int tambahBarangLagi = 1;
  while (tambahBarangLagi == 1) {
    int pilihanNomor = 0;
    int kuantitasBeli = 0;

    // 1. Validasi pilihan nomor produk via fungsi predikat isPilihanValid
    while (true) {
      final String? raw = bacaBarisTerminal('Pilih Nomor Barang (1 - $jumlahMaster) : ');
      if (raw == null) return 0;
      final int? parsed = int.tryParse(raw);
      if (parsed != null && isPilihanValid(parsed, jumlahMaster)) {
        pilihanNomor = parsed;
        break;
      }
      print('>> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai $jumlahMaster.');
    }

    // 2. Validasi kuantitas beli via fungsi predikat isKuantitasValid
    while (true) {
      final String? raw = bacaBarisTerminal('Masukkan Jumlah Kuantitas Beli : ');
      if (raw == null) return 0;
      final int? parsed = int.tryParse(raw);
      if (parsed != null && isKuantitasValid(parsed)) {
        kuantitasBeli = parsed;
        break;
      }
      print('>> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!');
    }

    // 3. Hitung subtotal item dan simpan ke keranjang jika kapasitas belum penuh
    final int idx = pilihanNomor - 1;
    final int subtotalItem = hitungSubtotal(harga[idx], kuantitasBeli);
    if (keranjangIndex.length < maxKeranjang) {
      keranjangIndex.add(idx);
      keranjangQty.add(kuantitasBeli);
      keranjangSubtotal.add(subtotalItem);
    }

    print('>> Item berhasil ditambahkan: $kuantitasBeli x Rp ${harga[idx]} = Rp $subtotalItem\n');

    tambahBarangLagi = bacaKonfirmasi(
      'Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ',
      '>> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai.',
    );
  }

  // Hitung total belanja kotor (pada baseline dosen belum ada potongan diskon)
  int totalBelanjaKotor = 0;
  for (final int sub in keranjangSubtotal) {
    totalBelanjaKotor += sub;
  }
  final int totalTagihanBersih = totalBelanjaKotor;

  print('${'Total Belanja Kotor'.padRight(48)}: Rp $totalBelanjaKotor');
  print('${'TOTAL TAGIHAN BERSIH'.padRight(48)}: Rp $totalTagihanBersih');
  cetakGarisPemisah('-', 74);

  // Loop validasi uang pembayaran via fungsi predikat isUangKurang
  int uangPembayaran = 0;
  while (true) {
    final String? raw = bacaBarisTerminal('Masukkan Uang Tunai Pembayaran (Rp) : ');
    if (raw == null) return 0;
    final int? parsed = int.tryParse(raw);
    if (parsed != null) {
      if (!isUangKurang(totalTagihanBersih, parsed)) {
        uangPembayaran = parsed;
        break;
      }
      final int selisihKurang = totalTagihanBersih - parsed;
      print('>> [PERINGATAN]: Uang pembayaran kurang Rp $selisihKurang! Silakan bayar ulang.');
    } else {
      print('>> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!');
    }
  }

  final int uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);
  cetakStrukBelanja(
    nama,
    harga,
    keranjangIndex,
    keranjangQty,
    keranjangSubtotal,
    keranjangIndex.length,
    totalTagihanBersih,
    uangPembayaran,
    uangKembalian,
    waktuTransaksi,
  );

  // Kembalikan nominal tagihan bersih sesi ini ke main() untuk diakumulasi ke omset harian
  return totalTagihanBersih;
}

// ============================================================================
// FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
// ============================================================================

void main() {
  try {
    // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
    const int jumlahMaster = 4;
    final List<String> kodeBarang     = ['BRG09', 'BRG12', 'BRG01', 'BRG16'];
    final List<String> namaBarang     = ['Kopi Bubuk Robusta Lampung 250 g', 'Mie Instan Goreng Spesial 85 g', 'Beras Ramos Pandan Wangi 5 kg', 'Pasta Gigi Herbal'];
    final List<String> kategoriBarang = ['Minuman', 'Makanan Cepat Saji', 'Sembako', 'Perlengkapan Rumah'];
    final List<int> hargaBarang       = [22500, 3500, 72500, 12500];
    int totalPelanggan = 0, totalOmset = 0, lanjutKasir = 1;

    // 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan
    tampilkanHeaderProgram();
    do {
      totalPelanggan++;
      totalOmset += layaniTransaksiPelanggan(totalPelanggan, kodeBarang, namaBarang, kategoriBarang, hargaBarang, jumlahMaster);
      lanjutKasir = bacaKonfirmasi(
        '[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ',
        '>> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.',
      );
    } while (!eofTercapai && isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);

    // 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem());
    tampilkanFooterProgram();
  } catch (err) {
    stderr.writeln('>> [ERROR FATAL]: $err');
    exit(1);
  }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - Fungsi main() menginisialisasi 4 data master produk acak dan akumulator shift,
     lalu membungkus seluruh eksekusi dalam blok try-catch agar kegagalan fatal
     keluar bersih dengan kode exit(1).
   - tampilkanHeaderProgram() mencetak identitas pengembang, mahasiswa, dan kelas.
   - Perulangan do-while menjalankan orkestrasi multi-pelanggan: setiap iterasi
     menaikkan penghitung pelanggan dan memanggil layaniTransaksiPelanggan().
   - Di dalam layaniTransaksiPelanggan(), keranjang lokal dibuat baru, etalase
     ditampilkan via tampilkanEtalase(), input divalidasi via fungsi predikat
     boolean, struk dicetak via cetakStrukBelanja(), dan tagihan bersih dikembalikan.
   - Setelah kasir menekan 0 (Tutup Kasir), cetakLaporanRekapitulasi() dan
     tampilkanFooterProgram() menutup shift secara rapi.

2. CATATAN TEKNIS & ARSITEKTUR (DEEP-DIVE):
   - Pustaka dart:io (First-Introduction):
     Menyediakan objek stdin, stdout, stderr, serta fungsi exit(). Pada mode
     piping/otomasi, stdin.readLineSync() mengembalikan null saat aliran input
     habis (EOF), berbeda dari cin C++ yang mengaktifkan flag cin.eof().
   - Sound Null Safety & int.tryParse():
     Dart tidak membiarkan String? langsung diolah sebagai String atau int.
     Menggunakan int.tryParse(raw) mengembalikan null jika input bukan angka,
     sehingga aman tanpa melempar FormatException seperti int.parse().
   - Clean Main Architecture & Expression Body (=>):
     Fungsi predikat satu baris memakai fat-arrow (=>) untuk kejelasan ekspresi,
     sementara main() dibatasi <= 35 baris sebagai konduktor tingkat tinggi.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Mengabaikan null dari stdin.readLineSync() sehingga program hang (infinite
     loop) saat dijalankan di pipeline uji otomatis setelah stdin habis (EOF).
   - Memakai int.parse() alih-alih int.tryParse(), yang memicu crash runtime
     ketika kasir tidak sengaja mengetik huruf.
   - Menulis ulang seluruh loop keranjang dan cetak struk di dalam main(),
     melanggar Clean Main Architecture (<= 35 baris).
   - Mendeklarasikan list keranjang secara global sehingga item pelanggan lama
     terbawa ke sesi pelanggan berikutnya.
*/
