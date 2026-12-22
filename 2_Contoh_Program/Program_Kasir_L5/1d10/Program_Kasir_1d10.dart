/*
 * ============================================================================
 * NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
 * BAHASA         : Dart (Dart SDK 3.13+ - Sound Null Safety)
 * PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
 * TARGET UI      : Flutter Framework (Cross-Platform Mobile, Web, & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
 * ----------------------------------------------------------------------------
 * Pada versi sebelumnya (1c40), kita sudah mengenal percabangan untuk memilih
 * produk, menghitung diskon, dan memproses pembayaran. Namun, proses mencetak
 * etalase dan merinci item belanja masih ditulis manual satu per satu per
 * indeks ([0], [1], [2], dst). Bayangkan kalau ada 20 barang, kode kita bakal
 * penuh copy-paste yang melelahkan saat dirawat!
 *
 * Di Versi 1d10 ini, kita menerapkan prinsip DRY (Don't Repeat Yourself)
 * dengan perulangan terhitung (Counted Loop: for):
 *   1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
 *   2. Otomatisasi input keranjang tetap (kapasitasKeranjang = 2 /
 *      padanan KAPASITAS_KERANJANG = 2) via for-loop.
 *   3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
 *   4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
 *   5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.
 *
 * CATATAN ATURAN 9 (THE MISSING CODE METHOD):
 * ----------------------------------------------------------------------------
 * Contoh program dosen ini sengaja hanya memuat 4 barang master acak
 * (BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
 * dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
 * pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * ----------------------------------------------------------------------------
 * Mengacu pada pedoman resmi Google Effective Dart:
 *   - lowerCamelCase : Variabel lokal, parameter, nama fungsi, DAN konstanta
 *                      (contoh: jumlahBarang, kapasitasKeranjang, katalogBarang,
 *                      hargaBarang, hitungTotalKeranjang). Effective Dart
 *                      sengaja memilih lowerCamelCase untuk const alih-alih
 *                      UPPER_SNAKE_CASE agar lebih bersih dibaca di ekosistem
 *                      Flutter.
 *   - UpperCamelCase : Disiapkan khusus untuk nama Class/Enum saat memasuki
 *                      materi OOP murni pada Versi 3a mendatang.
 *
 * Konsistensi Template Aturan 12:
 *   Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) menggunakan lowerCamelCase
 *   yang selaras penuh dengan Effective Dart dan seragam lintas 9 bahasa.
 *
 * KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
 * ----------------------------------------------------------------------------
 *   - Output Terminal : `stdout.writeln()` / `print()` di Dart adalah padanan
 *     langsung dari `cout << ... << endl;` di C++, sedangkan `stdout.write()`
 *     sepadan dengan `cout << ...` tanpa newline. Pesan galat dikirim ke
 *     `stderr.writeln()` (padanan `cerr << ... << endl;` di C++).
 *   - Tipe Data & Pembagian Bulat : Tipe `int` di Dart pada arsitektur 64-bit
 *     memiliki rentang 64-bit bertanda seperti `long long` di C++. Namun,
 *     operator `/` di Dart selalu menghasilkan `double`, sehingga pembagian
 *     integer wajib memakai `~/` (truncating division) seperti `/` integer C++.
 *   - Struktur Bahasa vs Paradigma : Sama seperti C++, Dart mengizinkan
 *     penulisan `void main()` dan fungsi pembantu secara prosedural langsung
 *     di tingkat top-level tanpa harus dibungkus dalam sebuah class (berbeda
 *     dari Java atau C#).
 *   - Transisi Istilah PBO : Variabel/List yang berdiri bebas di sini kelak
 *     berubah menjadi Property/Field di dalam Class, sementara fungsi
 *     prosedural seperti `tampilkanEtalase()` akan menjadi Method milik objek.
 * ============================================================================
 */

import 'dart:convert'; // Pustaka konversi encoding (utf8) agar pembacaan stream stdin konsisten lintas OS
import 'dart:io';      // Pustaka I/O terminal Dart (stdin, stdout, stderr, exit) sebagai padanan <iostream> C++

// ============================================================================
// KONSTANTA KONFIGURASI SISTEM (EFFECTIVE DART: lowerCamelCase)
// Padanan konstanta C++: JUMLAH_BARANG, KAPASITAS_KERANJANG, BATAS_MIN_DISKON, PERSEN_DISKON
// ============================================================================
const int jumlahBarang = 4;            // Jumlah barang master acak pada baseline dosen
const int kapasitasKeranjang = 2;      // Kapasitas tetap item belanja (padanan KAPASITAS_KERANJANG = 2)
const int batasMinDiskon = 100000;     // Ambang minimum total kotor agar berhak mendapat diskon
const int persenDiskon = 5;            // Besaran diskon standar 5% sesuai spesifikasi 1d10

// ============================================================================
// FUNGSI UTAMA (ENTRY POINT PROGRAM)
// ============================================================================
void main() {
  // --------------------------------------------------------------------------
  // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
  //    Variabel template ini wajib tampil di Header & Footer terminal.
  // --------------------------------------------------------------------------
  const String namaPengembang = 'Rakhmat Dedi G';
  const String namaMahasiswa  = 'Budi Santoso';
  const String npmMahasiswa   = '22081010099';
  const String kelasMahasiswa = 'IF-26-PBO';
  const String versiProgram   = 'Versi 1d10';

  // --------------------------------------------------------------------------
  // 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - LIST 2D & 1D)
  //    Kolom matriks katalogBarang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
  // --------------------------------------------------------------------------
  final List<List<String>> katalogBarang = [
    ['BRG02', 'Gula Pasir Putih',       'Sembako'],
    ['BRG05', 'Tepung Terigu Segitiga', 'Sembako'],
    ['BRG20', 'Air Mineral Galon',      'Minuman'],
    ['BRG07', 'Teh Celup Melati',       'Minuman'],
  ];
  final List<int> hargaBarang = [
    18000, // BRG02
    13000, // BRG05
    20000, // BRG20
    8000,  // BRG07
  ];

  // List paralel berukuran tetap (List.filled) untuk slot keranjang belanja
  final List<int> keranjangPilihan = List<int>.filled(kapasitasKeranjang, 0);
  final List<int> keranjangQty     = List<int>.filled(kapasitasKeranjang, 0);
  final List<int> subtotalItem     = List<int>.filled(kapasitasKeranjang, 0);

  // --------------------------------------------------------------------------
  // 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
  // --------------------------------------------------------------------------
  tampilkanHeader(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
  tampilkanEtalase(katalogBarang, hargaBarang, jumlahBarang);

  // --------------------------------------------------------------------------
  // 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
  // --------------------------------------------------------------------------
  if (!prosesInputKeranjang(katalogBarang, jumlahBarang, kapasitasKeranjang,
      keranjangPilihan, keranjangQty)) {
    exit(1); // Hentikan proses dengan exit code non-zero jika input tidak valid atau EOF
  }

  // --------------------------------------------------------------------------
  // 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
  // --------------------------------------------------------------------------
  final int totalBelanjaKotor = hitungTotalKeranjang(
    hargaBarang, keranjangPilihan, keranjangQty, subtotalItem, kapasitasKeranjang,
  );

  // Evaluasi diskon: pakai pembagian bulat ~/ agar presisi bebas galat floating-point
  int diskonBelanja = 0;
  if (totalBelanjaKotor >= batasMinDiskon) {
    diskonBelanja = (totalBelanjaKotor * persenDiskon) ~/ 100;
  }
  final int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

  // --------------------------------------------------------------------------
  // 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
  // --------------------------------------------------------------------------
  stdout.writeln('\n--- PROSES PEMBAYARAN TUNAI ---');
  stdout.writeln('Total Belanja Kotor       : ${formatRupiah(totalBelanjaKotor)}');
  stdout.writeln('Diskon Belanja ($persenDiskon%)       : ${formatRupiah(diskonBelanja)}');
  stdout.writeln('Total Tagihan Akhir       : ${formatRupiah(totalTagihanAkhir)}');

  final int? uangBayar = bacaNominalAman('Masukkan Uang Tunai (Rp)  : ');
  if (uangBayar == null) {
    exit(1); // Keluar aman dengan exit code 1 saat input pembayaran gagal/EOF
  }
  if (uangBayar < 0) {
    stderr.writeln('[Error]: Uang tunai tidak boleh bernilai negatif.');
    exit(1);
  }
  if (uangBayar < totalTagihanAkhir) {
    stdout.writeln(
      '[Info]: Uang tunai kurang sebesar ${formatRupiah(totalTagihanAkhir - uangBayar)}.',
    );
  }

  final int uangKembalian = uangBayar - totalTagihanAkhir;

  // --------------------------------------------------------------------------
  // 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
  // --------------------------------------------------------------------------
  tampilkanStruk(
    katalogBarang,
    hargaBarang,
    keranjangPilihan,
    keranjangQty,
    subtotalItem,
    kapasitasKeranjang,
    namaPengembang,
    totalBelanjaKotor,
    diskonBelanja,
    totalTagihanAkhir,
    uangBayar,
    uangKembalian,
  );
  tampilkanFooter(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
}

// ============================================================================
// IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
// ============================================================================

/// Memformat bilangan bulat menjadi mata uang Indonesia, misal 116000 -> "Rp 116.000".
String formatRupiah(int nominal) {
  final bool negatif = nominal < 0;
  final int nilaiAbs = negatif ? -nominal : nominal;
  final String angkaStr = nilaiAbs.toString(); // Konversi angka ke teks, padanan std::to_string() di C++
  final StringBuffer terformat = StringBuffer(); // StringBuffer hemat memori dibanding += di dalam loop
  final int panjang = angkaStr.length;

  // Loop digit kiri ke kanan; sisipkan titik setiap kelipatan 3 digit tersisa
  for (int i = 0; i < panjang; i++) {
    terformat.write(angkaStr[i]);
    final int sisaDigit = panjang - 1 - i;
    if (sisaDigit > 0 && sisaDigit % 3 == 0) {
      terformat.write('.');
    }
  }

  return (negatif ? 'Rp -' : 'Rp ') + terformat.toString();
}

/// Membaca satu bilangan bulat dari stdin secara aman terhadap input kosong, non-numerik, & EOF.
/// Mengembalikan null apabila pembacaan gagal (meniru return false pada C++).
int? bacaAngkaAman(String prompt) {
  stdout.write(prompt);
  while (true) {
    final String? baris = stdin.readLineSync(encoding: utf8);
    if (baris == null) {
      stderr.writeln('\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca.');
      return null;
    }
    final String bersih = baris.trim();
    if (bersih.isEmpty) {
      continue; // Lewati baris kosong agar perilaku selaras dengan `cin >>` di C++
    }
    final int? hasil = int.tryParse(bersih); // tryParse mencegah crash exception jika user ketik huruf
    if (hasil == null) {
      stderr.writeln('[Error]: Input tidak valid! Harap masukkan angka bulat.');
      return null;
    }
    return hasil;
  }
}

/// Membaca nominal pembayaran tunai dari stdin secara aman terhadap non-numerik & EOF.
int? bacaNominalAman(String prompt) {
  stdout.write(prompt);
  while (true) {
    final String? baris = stdin.readLineSync(encoding: utf8);
    if (baris == null) {
      stderr.writeln('\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca.');
      return null;
    }
    final String bersih = baris.trim();
    if (bersih.isEmpty) {
      continue;
    }
    final int? hasil = int.tryParse(bersih);
    if (hasil == null) {
      stderr.writeln('[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.');
      return null;
    }
    return hasil;
  }
}

/// Mencetak Header awal program lengkap dengan identitas Aturan 12.
void tampilkanHeader(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  final String garisSamaDengan = '=' * 70; // Operator * mengulang karakter sebanyak 70x (padanan setfill('=') << setw(70) C++)
  stdout.writeln(garisSamaDengan);
  stdout.writeln('WARUNG MAKMUR JAYA - SISTEM KASIR $versiProgram');
  stdout.writeln('Pengembang : $namaPengembang');
  stdout.writeln('Programmer : $namaMahasiswa');
  stdout.writeln('NPM        : $npmMahasiswa');
  stdout.writeln('Kelas      : $kelasMahasiswa');
  stdout.writeln(garisSamaDengan);
}

/// Menelusuri matriks katalogBarang memakai for-loop (prinsip DRY: tulis pola 1x, ulang N kali).
void tampilkanEtalase(
  List<List<String>> katalogBarang,
  List<int> hargaBarang,
  int jumlahItem,
) {
  final String garisStrip = '-' * 70;
  stdout.writeln('\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---');
  stdout.writeln(garisStrip);
  // padRight(N) memastikan lebar kolom rata kiri identik dengan `left << setw(N)` di C++
  stdout.writeln(
    'No'.padRight(4) +
        'Kode'.padRight(8) +
        'Nama Produk'.padRight(26) +
        'Kategori'.padRight(14) +
        'Harga'.padRight(18),
  );
  stdout.writeln(garisStrip);

  // Counted loop: berjalan dari indeks 0 sampai (jumlahItem - 1) agar bebas Off-By-One Error
  for (int i = 0; i < jumlahItem; i++) {
    stdout.writeln(
      '${i + 1}'.padRight(4) +
          katalogBarang[i][0].padRight(8) +
          katalogBarang[i][1].padRight(26) +
          katalogBarang[i][2].padRight(14) +
          formatRupiah(hargaBarang[i]).padRight(18),
    );
  }

  stdout.writeln(garisStrip);
  stdout.writeln('[Info]: $jumlahItem produk berhasil dimuat ke etalase secara otomatis via for-loop.');
}

/// Mengumpulkan pilihan barang & kuantitas pelanggan sebanyak kapasitasSlot via for-loop.
bool prosesInputKeranjang(
  List<List<String>> katalogBarang,
  int jumlahItem,
  int kapasitasSlot,
  List<int> keranjangPilihan,
  List<int> keranjangQty,
) {
  stdout.writeln('\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: $kapasitasSlot ITEM BELANJA) ---');

  for (int j = 0; j < kapasitasSlot; j++) {
    final int? nomorPilihan = bacaAngkaAman('Pilih Nomor Barang ke-${j + 1} (1-$jumlahItem) : ');
    if (nomorPilihan == null) {
      return false;
    }
    if (nomorPilihan < 1 || nomorPilihan > jumlahItem) {
      stderr.writeln('[Error]: Nomor barang $nomorPilihan di luar rentang menu (1-$jumlahItem).');
      return false;
    }

    final int idx = nomorPilihan - 1; // Konversi nomor menu (mulai 1) ke indeks List Dart (mulai 0)
    keranjangPilihan[j] = idx;

    final int? qty = bacaAngkaAman('Jumlah Beli ${katalogBarang[idx][1]} : ');
    if (qty == null) {
      return false;
    }
    if (qty <= 0) {
      stderr.writeln('[Error]: Jumlah beli harus lebih besar dari 0.');
      return false;
    }
    keranjangQty[j] = qty;
  }

  return true;
}

/// Menghitung subtotal tiap item keranjang sekaligus mengakumulasi totalBelanjaKotor via for-loop.
int hitungTotalKeranjang(
  List<int> hargaBarang,
  List<int> keranjangPilihan,
  List<int> keranjangQty,
  List<int> subtotalItem,
  int kapasitasSlot,
) {
  int totalBelanjaKotor = 0; // Accumulator variable: wajib diinisialisasi 0 sebelum loop!

  for (int j = 0; j < kapasitasSlot; j++) {
    final int idx = keranjangPilihan[j];
    subtotalItem[j] = keranjangQty[j] * hargaBarang[idx];
    totalBelanjaKotor += subtotalItem[j]; // Operator += menambah accumulator di tiap putaran
  }

  return totalBelanjaKotor;
}

/// Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang.
void tampilkanStruk(
  List<List<String>> katalogBarang,
  List<int> hargaBarang,
  List<int> keranjangPilihan,
  List<int> keranjangQty,
  List<int> subtotalItem,
  int kapasitasSlot,
  String namaKasir,
  int totalBelanjaKotor,
  int diskonBelanja,
  int totalTagihanAkhir,
  int uangBayar,
  int uangKembalian,
) {
  final String garisSamaDengan = '=' * 70;
  final String garisStrip = '-' * 70;

  stdout.writeln('\n$garisSamaDengan');
  stdout.writeln('                     STRUK PEMBELIAN KONSUMEN');
  stdout.writeln('                       WARUNG MAKMUR JAYA');
  stdout.writeln('                    Kasir : $namaKasir');
  stdout.writeln(garisSamaDengan);
  stdout.writeln(
    'No'.padRight(4) +
        'Nama Produk'.padRight(26) +
        'Harga'.padRight(16) +
        'Qty'.padRight(6) +
        'Subtotal'.padRight(18),
  );
  stdout.writeln(garisStrip);

  for (int j = 0; j < kapasitasSlot; j++) {
    final int idx = keranjangPilihan[j];
    stdout.writeln(
      '${j + 1}'.padRight(4) +
          katalogBarang[idx][1].padRight(26) +
          formatRupiah(hargaBarang[idx]).padRight(16) +
          '${keranjangQty[j]}'.padRight(6) +
          formatRupiah(subtotalItem[j]).padRight(18),
    );
  }

  stdout.writeln(garisStrip);
  stdout.writeln('Total Belanja Kotor       : ${formatRupiah(totalBelanjaKotor)}');
  stdout.writeln('Diskon Belanja ($persenDiskon%)       : ${formatRupiah(diskonBelanja)}');
  stdout.writeln('Total Tagihan Akhir       : ${formatRupiah(totalTagihanAkhir)}');
  stdout.writeln(garisStrip);
  stdout.writeln('Uang Tunai Diserahkan     : ${formatRupiah(uangBayar)}');
  stdout.writeln('Uang Kembalian            : ${formatRupiah(uangKembalian)}');
  stdout.writeln(garisSamaDengan);
}

/// Mencetak Footer penutup program dengan seluruh identitas Aturan 12.
void tampilkanFooter(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  final String garisSamaDengan = '=' * 70;
  stdout.writeln('\n$garisSamaDengan');
  stdout.writeln('PROGRAM TRANSAKSI SELESAI ($versiProgram)');
  stdout.writeln('Terima kasih atas kunjungan Anda di Warung Makmur Jaya!');
  stdout.writeln('Pengembang      : $namaPengembang');
  stdout.writeln('Dikerjakan oleh : $namaMahasiswa ($npmMahasiswa) - Kelas: $kelasMahasiswa');
  stdout.writeln(garisSamaDengan);
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
 *    [Mulai: void main()]
 *       |--> Inisialisasi konstanta, identitas Aturan 12, & List katalog 4 barang
 *       |--> tampilkanHeader()  : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
 *       |--> tampilkanEtalase() : for (i = 0 .. 3) cetak 4 barang acak otomatis
 *       |--> prosesInputKeranjang() : for (j = 0 .. 1) baca pilihan & qty + validasi EOF/range
 *       |--> hitungTotalKeranjang() : for (j = 0 .. 1) hitung subtotalItem[j] & akumulasi total
 *       |--> Evaluasi Diskon    : totalBelanjaKotor >= 100.000 ? (total * 5) ~/ 100 : 0
 *       |--> Input Uang Bayar   : bacaNominalAman() + hitung uangKembalian
 *       |--> tampilkanStruk()   : for (j = 0 .. 1) cetak item struk + ringkasan bayar
 *       |--> tampilkanFooter()  : Cetak penutup & watermark identitas lengkap
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA BAHASA (ATURAN 13)
 *    a) `dart:io` & `dart:convert` (Sound Null Safety pada Stream Input):
 *       - `stdin.readLineSync(encoding: utf8)` mengembalikan tipe `String?`
 *         (nullable String). Tanda tanya `?` memaksa programmer memeriksa
 *         kondisi `null` (EOF) secara eksplisit sebelum teks diproses—berbeda
 *         dari C++ di mana lupa mengecek `cin.eof()` baru ketahuan saat runtime.
 *       - `int.tryParse(bersih)` mengembalikan `int?` (`null` bila input bukan
 *         angka bulat) sehingga aman dari crash `FormatException`.
 *    b) `String.padRight(N)` & Operator Pengulangan String (`'*' * N`):
 *       - Di C++, kita membutuhkan `<iomanip>` (`setw`, `left`, `setfill`) yang
 *         menyimpan state internal di stream `cout` sehingga harus di-reset
 *         memakai `copyfmt`. Di Dart, `padRight(N)` bersifat stateless (tidak
 *         mengubah state global stdout) dan mengembalikan String baru yang
 *         dipadatkan spasi hingga tepat N karakter.
 *    c) Pembagian Integer `~/` vs `/`:
 *       - Di C++, `int / int` otomatis membuang pecahan. Di Dart, `116000 * 5 / 100`
 *         selalu bertipe `double`. Oleh karena itu, Dart menyediakan operator
 *         khusus `~/` untuk pembagian bilangan bulat bebas pecahan.
 *    d) `StringBuffer` vs Penggabungan `+`:
 *       - Karena `String` di Dart bersifat immutable, menyambung karakter di
 *         dalam loop via `+=` terus-menerus mengalokasikan objek String baru.
 *         `StringBuffer` mengumpulkan potongan karakter di buffer lalu
 *         mencetaknya sekali lewat `.toString()`.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
 *    a) Lupa Penanganan Null (`String?` / `int?`):
 *       Langsung memanggil `.trim()` pada hasil `stdin.readLineSync()` tanpa
 *       mengecek `== null` akan ditolak langsung oleh compiler Dart (Sound Null
 *       Safety error).
 *    b) Memakai `/` Alih-alih `~/` pada Perhitungan Diskon:
 *       Menulis `(totalBelanjaKotor * persenDiskon) / 100` lalu menaruhnya ke
 *       variabel `int` akan memicu compile error bertipe `A value of type
 *       'double' can't be assigned to a variable of type 'int'`.
 *    c) Off-By-One Error (OBOE) pada `for`-loop:
 *       Menulis `i <= jumlahItem` di Dart tidak memicu Undefined Behavior diam-diam
 *       seperti C++, melainkan melempar `RangeError (index): Invalid value`.
 *    d) Lupa Offset Menu (`nomorPilihan - 1`):
 *       Menu tampil mulai angka 1..4, sedangkan indeks `List` Dart selalu 0..3.
 * ============================================================================
 */
