/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi Dart
 * Bahasa       : Dart (SDK 3.13 - Client-Optimized Multiplatform Language)
 * Target UI    : Flutter (Aplikasi Kasir POS Cross-Platform: Android, iOS, Desktop, Web)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
 * dengan memperkenalkan FUNGSI BERPENILAI KEMBALI (Function with Return Value) serta
 * pembangkit jejak waktu sistem secara mandiri:
 * 1. Pemisahan Prosedur (void) vs Fungsi Berpenilai Kembali (return value):
 *    - Prosedur (void) dipakai untuk aksi tampilan/efek samping ke terminal seperti
 *      tampilkanHeaderProgram(), cetakGarisPemisah(), tampilkanEtalase(),
 *      cetakLaporanRekapitulasi(), dan tampilkanFooterProgram().
 *    - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
 *      a. hitungSubtotal(int harga, int kuantitas) -> int
 *      b. hitungKembalian(int totalTagihan, int uangBayar) -> int
 *      c. dapatkanWaktuSistem() -> String (format Indonesia: dd-mm-yyyy HH:mm:ss)
 * 2. Clean Main Orchestrator:
 *    Fungsi main() tidak lagi menghitung perkalian/pengurangan moneter secara mentah,
 *    melainkan memanggil fungsi modular dan mengorkestrasi sesi kasir multi-pelanggan.
 * 3. Jembatan Perbandingan Sintaks Dart vs C++ (Aturan 13):
 *    - Di C++, output terminal memakai `cout << ... << endl;`. Di Dart, kita memakai
 *      `print(...)` (otomatis baris baru) dan `stdout.write(...)` (tanpa baris baru).
 *    - Di C++, array statis mengalami pointer decay sehingga wajib mengirim ukurannya.
 *      Di Dart, data koleksi memakai `List<String>` / `List<int>` yang lebih aman.
 *    - Sama seperti C++ (berbeda dengan Java/C#), Dart mengizinkan penulisan fungsi
 *      dan prosedur top-level secara prosedural tanpa pembungkus class. Pada tahap
 *      ini kita BELUM menerapkan OOP/Class; variabel di sini kelak menjadi Atribut/Field
 *      dan subprogram kelak menjadi Method saat masuk Seri 3a.
 *
 * STANDAR PENAMAAN INTERNASIONAL (EFFECTIVE DART GUIDELINES - NAMING CONVENTIONS):
 * 1. Fungsi, Prosedur, & Method : lowerCamelCase diawali kata kerja, misal: hitungSubtotal().
 * 2. Variabel, Parameter, & Konstanta : lowerCamelCase (Effective Dart menganjurkan
 *    lowerCamelCase bahkan untuk konstanta seperti jumlahMaster dan maxKeranjang).
 * 3. Tipe Data / Class (untuk Seri 3a+) : UpperCamelCase (PascalCase), misal: String, DateTime.
 * 4. Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs 4.3):
 *    Variabel konstanta identitas Aturan 12 (namaPengembang, namaMahasiswa,
 *    npmMahasiswa, kelasMahasiswa, versiProgram) menggunakan gaya lowerCamelCase
 *    yang selaras sekaligus dengan Effective Dart dan kontrak template lintas bahasa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
 *   BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
 *   BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
 * - Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
 *   dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
 * - Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
 *   prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
 * ============================================================================
 */

import 'dart:io'; // Pustaka I/O standar Dart untuk stdin, stdout, stderr, dan exit()

// ============================================================================
// UTILITAS INPUT DEFENSIF TERMINAL
// ============================================================================

/// Membaca satu baris masukan terminal secara sinkron.
/// Jika aliran input (stdin) terputus tiba-tiba (EOF), program berhenti dengan kode 1.
String bacaInput(String pertanyaan) {
  stdout.write(pertanyaan); // Padanan `cout << pertanyaan` tanpa endl di C++
  final String? baris = stdin.readLineSync(); // Null-safety: bertipe String? karena bisa null saat EOF
  if (baris == null) {
    stderr.writeln('\n[Error Fatal]: Aliran input (stdin) terputus secara tidak terduga.');
    exit(1);
  }
  return baris.trim();
}

// ============================================================================
// DEKLARASI PROSEDUR MODULAR (VOID - EFEK SAMPING TAMPILAN)
// ============================================================================

/// Prosedur 1: cetakGarisPemisah
/// Mencetak garis pembatas antarmuka secara dinamis agar kode tetap ringkas (DRY).
/// Di Dart, parameter opsional berurutan ditulis di dalam kurung siku [...].
void cetakGarisPemisah([String karakter = '=', int panjang = 75]) {
  print(karakter * panjang); // Operator '*' pada String mengulang teks sebanyak 'panjang' kali
}

/// Prosedur 2: tampilkanHeaderProgram
/// Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
void tampilkanHeaderProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  cetakGarisPemisah('=', 75);
  print('             SISTEM KASIR WARUNG MAKMUR JAYA ($versiProgram)');
  print('    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem');
  cetakGarisPemisah('=', 75);
  print('Pengembang : $namaPengembang');
  print('Kelas      : $kelasMahasiswa');
  print('NPM        : $npmMahasiswa');
  print('Nama       : $namaMahasiswa');
  print('Status     : Baseline Dosen $versiProgram (Prosedural Modular)');
  cetakGarisPemisah('-', 75);
  print('');
}

/// Prosedur 3: tampilkanEtalase
/// Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
/// Menggunakan .padRight() dan .padLeft() sebagai padanan setw()/left/right di C++.
void tampilkanEtalase(
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  int jumlahMaster,
) {
  print('DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:');
  print(
    'No'.padRight(4) +
    'Kode'.padRight(10) +
    'Nama Barang'.padRight(26) +
    'Kategori'.padRight(16) +
    'Harga Satuan'.padLeft(14),
  );
  cetakGarisPemisah('-', 75);

  for (int i = 0; i < jumlahMaster; i++) {
    print(
      '${i + 1}'.padRight(4) +
      kode[i].padRight(10) +
      nama[i].padRight(26) +
      kategori[i].padRight(16) +
      'Rp '.padLeft(6) +
      '${harga[i]}'.padLeft(8),
    );
  }
  cetakGarisPemisah('-', 75);
}

/// Prosedur 4: cetakLaporanRekapitulasi
/// Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
void cetakLaporanRekapitulasi(
  String namaPengembang,
  String waktuPenutupan,
  int totalPelangganShift,
  int totalOmsetShift,
) {
  cetakGarisPemisah('=', 75);
  print('             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR');
  print('                         WARUNG MAKMUR JAYA');
  cetakGarisPemisah('-', 75);
  print('${'Penanggung Jawab Kasir'.padRight(28)}: $namaPengembang');
  print('${'Waktu Penutupan Shift'.padRight(28)}: $waktuPenutupan');
  print('${'Jumlah Pelanggan Dilayani'.padRight(28)}: $totalPelangganShift Transaksi');
  print('${'Total Omset Penjualan'.padRight(28)}: Rp $totalOmsetShift');
  print('${'Status Operasional Kasir'.padRight(28)}: SHIFT SELESAI (KASIR RESMI DITUTUP)');
  cetakGarisPemisah('=', 75);
}

/// Prosedur 5: tampilkanFooterProgram
/// Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
void tampilkanFooterProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  print('');
  cetakGarisPemisah('=', 75);
  print('               TERIMA KASIH ATAS KUNJUNGAN ANDA');
  print('          Barang yang sudah dibeli dapat ditukar dalam');
  print('             waktu maksimal 1x24 jam dengan struk sah.');
  cetakGarisPemisah('-', 75);
  print('Pengembang : $namaPengembang');
  print('Kelas      : $kelasMahasiswa');
  print('NPM        : $npmMahasiswa');
  print('Nama       : $namaMahasiswa');
  print('Versi      : $versiProgram (Sesi Kasir Berakhir Aman)');
  cetakGarisPemisah('=', 75);
}

// ============================================================================
// DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
// ============================================================================

/// Fungsi 1: hitungSubtotal (Pure Function)
/// Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
int hitungSubtotal(int harga, int kuantitas) {
  return harga * kuantitas;
}

/// Fungsi 2: hitungKembalian (Pure Function)
/// Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
int hitungKembalian(int totalTagihan, int uangBayar) {
  return uangBayar - totalTagihan;
}

/// Fungsi 3: dapatkanWaktuSistem
/// Membaca jam sistem komputer via DateTime.now() dan memformatnya ke pola Indonesia:
/// dd-mm-yyyy HH:mm:ss menggunakan .padLeft(2, '0') agar angka < 10 tetap 2 digit.
String dapatkanWaktuSistem() {
  final DateTime sekarang = DateTime.now(); // Otomatis memakai waktu lokal sistem
  final String tanggal = sekarang.day.toString().padLeft(2, '0');
  final String bulan = sekarang.month.toString().padLeft(2, '0');
  final String tahun = sekarang.year.toString().padLeft(4, '0');
  final String jam = sekarang.hour.toString().padLeft(2, '0');
  final String menit = sekarang.minute.toString().padLeft(2, '0');
  final String detik = sekarang.second.toString().padLeft(2, '0');
  return '$tanggal-$bulan-$tahun $jam:$menit:$detik';
}

// ============================================================================
// FUNGSI UTAMA (MAIN ORCHESTRATOR)
// ============================================================================

void main() {
  try {
    // --------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
    // --------------------------------------------------------------------
    const String namaPengembang = 'Rakhmat Dedi G';
    const String namaMahasiswa = 'Budi Santoso';
    const String npmMahasiswa = '22081010099';
    const String kelasMahasiswa = 'IF-26-PBO';
    const String versiProgram = 'Versi 2a20';

    // --------------------------------------------------------------------
    // 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
    // --------------------------------------------------------------------
    // Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
    // 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
    // 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
    // 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
    // 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
    const int jumlahMaster = 4;

    final List<String> kodeBarang = ['BRG03', 'BRG14', 'BRG07', 'BRG20'];
    final List<String> namaBarang = [
      'Minyak Goreng Sawit',
      'Deterjen Bubuk Bersih',
      'Teh Celup Melati',
      'Air Mineral Galon',
    ];
    final List<String> kategoriBarang = [
      'Sembako',
      'Perlengkapan',
      'Minuman',
      'Minuman',
    ];
    final List<int> hargaBarang = [35000, 19500, 8000, 20000];

    // Akumulator rekapitulasi shift kasir lintas sesi
    int totalPelangganShift = 0;
    int totalOmsetShift = 0;
    int lanjutSesi = 0;

    // Tampilkan Header pembuka program beserta identitas Aturan 12
    tampilkanHeaderProgram(
      namaPengembang,
      namaMahasiswa,
      npmMahasiswa,
      kelasMahasiswa,
      versiProgram,
    );

    // --------------------------------------------------------------------
    // 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // --------------------------------------------------------------------
    do {
      // Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
      const int maxKeranjang = 20;
      final List<int> keranjangIndexBarang = List<int>.filled(maxKeranjang, 0);
      final List<int> keranjangQty = List<int>.filled(maxKeranjang, 0);
      final List<int> keranjangSubtotal = List<int>.filled(maxKeranjang, 0);
      int jumlahItemKeranjang = 0;

      final String waktuTransaksi = dapatkanWaktuSistem();

      print('>>> MEMULAI TRANSAKSI PELANGGAN KE-${totalPelangganShift + 1} <<<');
      print('Waktu Sistem : $waktuTransaksi');
      cetakGarisPemisah('-', 75);

      tampilkanEtalase(
        kodeBarang,
        namaBarang,
        kategoriBarang,
        hargaBarang,
        jumlahMaster,
      );

      // Pengisian keranjang dinamis ('while' loop)
      int lanjutBelanja = 1;
      while (lanjutBelanja == 1) {
        if (jumlahItemKeranjang >= maxKeranjang) {
          print('[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal $maxKeranjang item)!');
          break;
        }

        // int.tryParse aman dari crash saat user mengetik huruf/teks non-angka
        int nomorPilihan =
            int.tryParse(bacaInput('\nPilih Nomor Barang (1 - $jumlahMaster) : ')) ?? 0;

        // Menu Guarding: Pastikan nomor barang valid dalam rentang 1..jumlahMaster
        while (nomorPilihan < 1 || nomorPilihan > jumlahMaster) {
          nomorPilihan =
              int.tryParse(
                bacaInput(
                  '[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai $jumlahMaster : ',
                ),
              ) ??
              0;
        }

        final int indexDipilih = nomorPilihan - 1;
        int qtyBeli =
            int.tryParse(bacaInput('Masukkan Jumlah Kuantitas Beli : ')) ?? 0;

        // Menu Guarding: Pastikan kuantitas minimal 1 unit
        while (qtyBeli <= 0) {
          qtyBeli =
              int.tryParse(
                bacaInput('[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : '),
              ) ??
              0;
        }

        // Delegasikan perhitungan subtotal ke fungsi hitungSubtotal() (bukan rumus terbuka)
        final int subtotalItem = hitungSubtotal(hargaBarang[indexDipilih], qtyBeli);

        keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
        keranjangQty[jumlahItemKeranjang] = qtyBeli;
        keranjangSubtotal[jumlahItemKeranjang] = subtotalItem;
        jumlahItemKeranjang++;

        print(
          '>> Item berhasil ditambahkan: ${namaBarang[indexDipilih]} '
          '($qtyBeli x Rp ${hargaBarang[indexDipilih]}) = Rp $subtotalItem',
        );

        lanjutBelanja =
            int.tryParse(
              bacaInput('Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : '),
            ) ??
            -1;

        while (lanjutBelanja != 1 && lanjutBelanja != 0) {
          lanjutBelanja =
              int.tryParse(
                bacaInput(
                  '[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ',
                ),
              ) ??
              -1;
        }
      }

      // Hitung total kotor dari akumulasi keranjang
      int totalBelanjaKotor = 0;
      for (int i = 0; i < jumlahItemKeranjang; i++) {
        totalBelanjaKotor += keranjangSubtotal[i];
      }

      // Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
      const int diskonBelanja = 0;
      final int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

      print('');
      cetakGarisPemisah('=', 75);
      print('RINGKASAN PEMBAYARAN KONSUMEN');
      cetakGarisPemisah('-', 75);
      print('${'Total Belanja Kotor'.padRight(28)}: Rp $totalBelanjaKotor');
      print('${'Diskon Belanja'.padRight(28)}: Rp $diskonBelanja');
      print('${'Total Tagihan Akhir'.padRight(28)}: Rp $totalTagihanAkhir');
      cetakGarisPemisah('-', 75);

      // Pembayaran tunai & validasi uang kurang via 'while' loop
      int uangBayar =
          int.tryParse(bacaInput('Masukkan Uang Pembayaran Tunai : Rp ')) ?? 0;

      while (uangBayar < totalTagihanAkhir) {
        final int selisihKurang = totalTagihanAkhir - uangBayar;
        print('[Peringatan]: Uang pembayaran kurang sebesar Rp $selisihKurang!');
        uangBayar =
            int.tryParse(bacaInput('Masukkan kembali uang tunai yang mencukupi : Rp ')) ??
            0;
      }

      // Delegasikan perhitungan kembalian ke fungsi hitungKembalian()
      final int uangKembalian = hitungKembalian(totalTagihanAkhir, uangBayar);
      print('Uang Kembalian Konsumen          : Rp $uangKembalian');
      print('');

      // Cetak nota struk belanja sesi ini
      cetakGarisPemisah('=', 75);
      print('                      WARUNG MAKMUR JAYA');
      print('                 NOTA RESMI PENJUALAN RITEL');
      print('Waktu Transaksi : $waktuTransaksi');
      print('Kasir Bertugas  : $namaMahasiswa ($npmMahasiswa)');
      cetakGarisPemisah('-', 75);
      print(
        'No'.padRight(4) +
        'Nama Barang'.padRight(26) +
        'Qty'.padRight(8) +
        'Harga'.padLeft(14) +
        'Subtotal'.padLeft(18),
      );
      cetakGarisPemisah('-', 75);

      for (int i = 0; i < jumlahItemKeranjang; i++) {
        final int idx = keranjangIndexBarang[i];
        print(
          '${i + 1}'.padRight(4) +
          namaBarang[idx].padRight(26) +
          '${keranjangQty[i]}'.padRight(8) +
          'Rp '.padLeft(6) +
          '${hargaBarang[idx]}'.padLeft(8) +
          'Rp '.padLeft(7) +
          '${keranjangSubtotal[i]}'.padLeft(11),
        );
      }
      cetakGarisPemisah('-', 75);
      print('${'Total Tagihan Akhir'.padRight(38)}: Rp $totalTagihanAkhir');
      print('${'Uang Pembayaran Tunai'.padRight(38)}: Rp $uangBayar');
      print('${'Uang Kembalian'.padRight(38)}: Rp $uangKembalian');
      cetakGarisPemisah('=', 75);
      print('');

      // Akumulasi statistik shift kasir
      totalPelangganShift++;
      totalOmsetShift += totalTagihanAkhir;

      lanjutSesi =
          int.tryParse(
            bacaInput('Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : '),
          ) ??
          -1;

      while (lanjutSesi != 1 && lanjutSesi != 0) {
        lanjutSesi =
            int.tryParse(
              bacaInput(
                '[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ',
              ),
            ) ??
            -1;
      }
      print('');
    } while (lanjutSesi == 1);

    // --------------------------------------------------------------------
    // 4. PENUTUPAN SHIFT & FOOTER PROGRAM
    // --------------------------------------------------------------------
    cetakLaporanRekapitulasi(
      namaPengembang,
      dapatkanWaktuSistem(),
      totalPelangganShift,
      totalOmsetShift,
    );
    tampilkanFooterProgram(
      namaPengembang,
      namaMahasiswa,
      npmMahasiswa,
      kelasMahasiswa,
      versiProgram,
    );
  } catch (e) {
    stderr.writeln('\n[Error Fatal]: Terjadi kesalahan runtime tak terduga: $e');
    exit(1);
  }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
 *    [Mulai]
 *      -> tampilkanHeaderProgram(...)
 *      -> do {
 *           reset keranjang sesi lokal -> dapatkanWaktuSistem() -> tampilkanEtalase(...)
 *           -> while (lanjutBelanja == 1) { input + menu guarding -> hitungSubtotal(...) }
 *           -> hitung total kotor & validasi bayar tunai -> hitungKembalian(...)
 *           -> cetak nota belanja -> akumulasi totalPelangganShift & totalOmsetShift
 *         } while (lanjutSesi == 1)
 *      -> cetakLaporanRekapitulasi(...)
 *      -> tampilkanFooterProgram(...)
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    a. DateTime.now() (Dart Core Library - dart:core):
 *       - Tidak seperti C++ yang memerlukan `#include <ctime>` dan koreksi manual
 *         `tm_mon + 1` serta `tm_year + 1900`, `DateTime.now()` langsung mengembalikan
 *         objek tanggal/jam lokal dengan bulan bernomor manusia (1..12) dan tahun penuh (2026).
 *    b. String.padLeft(width, padding) & String.padRight(width, padding):
 *       - Berfungsi sebagai padanan murni dari `setw()`, `left`, `right`, dan `setfill()`
 *         di C++ `<iomanip>`, tetapi jauh lebih aman karena mengembalikan String baru
 *         tanpa mengubah status global aliran output (tidak ada risiko "bocor" state).
 *    c. Null-Safety pada stdin.readLineSync() (`String?`) & `exit(1)`:
 *       - `stdin.readLineSync()` mengembalikan tipe nullable `String?` karena stream
 *         input bisa berakhir (EOF). Dengan memeriksa `baris == null` dan memanggil
 *         `exit(1)` dari `dart:io`, aplikasi terhindar dari infinite loop atau crash.
 *
 * 3. PROSEDUR (VOID) VS FUNGSI BERPENILAI KEMBALI (RETURN VALUE):
 *    - Prosedur (void) melakukan aksi/efek samping ke terminal (cetak header, etalase,
 *      rekapitulasi, footer) dan tidak bisa disarangkan sebagai argumen fungsi lain.
 *    - Fungsi berpenilai kembali (`int`/`String`) memproses input dan melemparkan hasil
 *      via `return`. Karena murni (pure function), hitungSubtotal() dan hitungKembalian()
 *      mudah diuji secara terisolasi tanpa menjalankan seluruh alur menu kasir.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menulis nama konstanta dengan gaya UPPER_SNAKE_CASE di Dart (yang bertentangan
 *      dengan Effective Dart, meski tetap jalan; biasakan `lowerCamelCase`).
 *    - Memakai `int.parse(...)` alih-alih `int.tryParse(...)`, yang menyebabkan program
 *      langsung melempar `FormatException` jika pengguna keliru menekan huruf.
 *    - Lupa menambahkan `?? -1` pada input opsi `1/0`, sehingga input kosong dianggap `0`
 *      dan menutup kasir secara tidak sengaja.
 * ============================================================================
 */
