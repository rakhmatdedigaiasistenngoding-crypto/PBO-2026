/*
 * ============================================================================
 * NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni void & Timestamp)
 * BAHASA        : Dart (Dart SDK 3.13+ Compatible)
 * PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
 * ============================================================================
 * DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
 * 1. Modularisasi Awal (Prosedur Murni / void Tanpa Nilai Kembali):
 *    Pada versi 1d30 seluruh kode masih menumpuk di dalam main(). Mulai
 *    versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
 *    prosedur mandiri: tampilkanHeaderProgram(), cetakGarisPemisah(), dan
 *    tampilkanFooterProgram(). Logika transaksi inti masih berada di main()
 *    karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
 * 2. Jejak Waktu Transaksi (Timestamp ISO-8601):
 *    Memperkenalkan variabel String waktuTransaksi ("YYYY-MM-DD HH:mm:ss")
 *    pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
 * 3. Pondasi Seri 1d yang Dipertahankan:
 *    - List paralel 4 item contoh dosen (kodeBarang, namaBarang,
 *      kategoriBarang, hargaBarang).
 *    - Keranjang belanja multi-sesi pelanggan (do-while) & rekap omset harian.
 *    - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
 * 4. Metode Missing Code (Aturan 9):
 *    Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
 *    menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
 *    mahasiswa pada tugas mandiri.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Effective Dart Style Guide (Google):
 *   * Seluruh identifier variabel, parameter, fungsi/prosedur, DAN konstanta
 *     wajib memakai lowerCamelCase (misal: namaToko, maxKeranjang,
 *     kodeBarang, tampilkanHeaderProgram, totalKotor).
 *   * Catatan Komparasi C++: Di C++ konstanta bisnis memakai UPPER_SNAKE_CASE
 *     (NAMA_TOKO), sedangkan di Dart linter resmi (constant_identifier_names)
 *     justru menyarankan lowerCamelCase agar seragam dengan variabel lainnya.
 * - Keselarasan Aturan 12:
 *   Lima konstanta template identitas (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) juga otomatis selaras dengan
 *   aturan lowerCamelCase pada Effective Dart.
 * ============================================================================
 */

import 'dart:io'; // Pustaka I/O sistem Dart untuk akses stdin (keyboard), stdout (layar), & exit()

// ============================================================================
// KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
// Komparasi C++: Kata kunci 'const' di Dart bersifat compile-time constant
// (mirip 'constexpr'/'const' di C++), dan tipe 'int' Dart otomatis 64-bit
// sehingga setara dengan 'long long' di C++ untuk menampung nominal Rupiah.
// ============================================================================
const String namaPengembang = 'Rakhmat Dedi G';
const String namaMahasiswa = 'Budi Santoso';
const String npmMahasiswa = '22081010099';
const String kelasMahasiswa = 'IF-26-PBO';
const String versiProgram = 'Versi 2a10';

const String namaToko = 'WARUNG MAKMUR JAYA';
const int jumlahBarang = 4; // Tepat 4 item contoh baseline dosen
const int maxKeranjang = 20; // Kapasitas maksimal baris keranjang per sesi
const int batasDiskon = 100000; // Belanja >= Rp 100.000 dapat diskon 10%
const double persenDiskon = 0.10;
const int lebarGaris = 65; // Panjang standar garis pembatas terminal

// ============================================================================
// DEKLARASI PROSEDUR MURNI (void) BASELINE DOSEN
// Komparasi C++: Sama seperti C++, Dart mendukung fungsi top-level di luar
// class! Kita tidak perlu membungkus main() atau prosedur void di dalam class
// (berbeda dengan Java/C#). Namun di Dart urutan deklarasi fleksibel (tidak
// wajib ditulis di atas pemanggilnya).
// Analogi Gen-Z: Prosedur void itu seperti tombol "preset" atau "shortcut".
// Definisikan resep tampilannya sekali, lalu panggil kapan saja tanpa copy-paste!
// ============================================================================

// Prosedur utilitas untuk mencetak garis pemisah horizontal sepanjang 65 karakter
void cetakGarisPemisah() {
  // Komparasi C++: Di C++ memakai std::cout << setfill('-') << setw(65);
  // Di Dart cukup pakai operator '*' pada String ('-' * 65), jauh lebih ringkas!
  stdout.write('${'-' * lebarGaris}\n');
}

// Prosedur visual untuk menampilkan banner pembuka & watermark identitas (Header)
void tampilkanHeaderProgram() {
  // Komparasi C++: stdout.write(...) di Dart adalah padanan dari std::cout <<
  // di C++ (mencetak teks tanpa otomatis menambah baris baru kecuali ada '\n').
  final String garisSama = '=' * lebarGaris;
  stdout.write('$garisSama\n');
  stdout.write('            SISTEM KASIR $namaToko ($versiProgram)\n');
  stdout.write('   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi\n');
  stdout.write('$garisSama\n');
  stdout.write('Pengembang : $namaPengembang\n');
  stdout.write(
    'Mahasiswa  : $namaMahasiswa (NPM: $npmMahasiswa) - Kelas: $kelasMahasiswa\n',
  );
  cetakGarisPemisah();
}

// Prosedur visual untuk menampilkan penutup, aturan garansi, & watermark akhir (Footer)
void tampilkanFooterProgram() {
  final String garisSama = '=' * lebarGaris;
  stdout.write('\n');
  stdout.write('$garisSama\n');
  stdout.write('        TERIMA KASIH TELAH BERBELANJA DI $namaToko\n');
  stdout.write('      Struk ini merupakan bukti sah transaksi belanja Anda.\n');
  stdout.write('       Barang rusak dapat ditukar maksimal 1x24 jam sejak\n');
  stdout.write('             waktu transaksi yang tertera pada struk.\n');
  stdout.write('$garisSama\n');
  stdout.write('$versiProgram | Pengembang: $namaPengembang\n');
  stdout.write(
    'Dicetak oleh: $namaMahasiswa (NPM: $npmMahasiswa) | Kelas: $kelasMahasiswa\n',
  );
  stdout.write('$garisSama\n');
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// Catatan Terminologi PBO (Aturan 13): Di tahap prosedural ini, kodeBarang
// masih berupa "variabel" dan cetakGarisPemisah() masih berupa "prosedur/fungsi".
// Nanti di Versi 3a (PBO murni), keduanya berubah istilah menjadi "atribut"
// dan "method" ketika masuk ke dalam sebuah Class.
// ============================================================================
void main() {
  // 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
  tampilkanHeaderProgram();

  // 2. Data master inventaris warung memakai 4 List paralel (urutan acak ganjil-genap)
  // Komparasi C++: List<String> di Dart setara dengan array std::string[] di C++.
  const List<String> kodeBarang = <String>['BRG05', 'BRG14', 'BRG03', 'BRG20'];
  const List<String> namaBarang = <String>[
    'Tepung Terigu Segitiga',
    'Deterjen Bubuk Bersih',
    'Minyak Goreng Sawit 1L',
    'Air Mineral Galon 19L',
  ];
  const List<String> kategoriBarang = <String>[
    'Sembako',
    'Perlengkapan Rumah',
    'Sembako',
    'Minuman',
  ];
  const List<int> hargaBarang = <int>[13000, 19500, 35000, 20000];

  // Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
  const String waktuTransaksi = '2026-11-09 10:30:00';

  // Akumulator rekapitulasi harian lintas sesi pelanggan
  int nomorSesi = 0;
  int totalPelanggan = 0;
  int totalOmsetHarian = 0;
  int lanjutSesi = 1;

  // 3. Perulangan Multi-Sesi POS (do-while): minimal melayani 1 pelanggan
  do {
    nomorSesi++;

    // Buffer keranjang lokal per sesi: selalu di-reset ke 0 agar data pembeli
    // sebelumnya tidak bocor/terbawa ke sesi pelanggan berikutnya.
    final List<int> keranjangPilihan = List<int>.filled(maxKeranjang, 0);
    final List<int> keranjangQty = List<int>.filled(maxKeranjang, 0);
    final List<int> subtotalItem = List<int>.filled(maxKeranjang, 0);
    int jumlahItem = 0;

    // Tampilkan etalase produk warung memakai perulangan for
    // Komparasi C++: String.padRight(n) setara std::left + std::setw(n),
    // sedangkan String.padLeft(n) setara std::right + std::setw(n) di C++!
    // Kenapa padRight = rata kiri? Karena spasi ditambahkan di sebelah KANAN teks.
    stdout.write('\n=== ETALASE PRODUK $namaToko (SESI #$nomorSesi) ===\n');
    cetakGarisPemisah();
    stdout.write(
      '${'No.'.padRight(5)}'
      '${'Kode'.padRight(8)}'
      '${'Nama Produk'.padRight(25)}'
      '${'Kategori'.padRight(20)}'
      '${'Harga'.padLeft(7)}\n',
    );
    cetakGarisPemisah();

    for (int i = 0; i < jumlahBarang; i++) {
      stdout.write(
        '${'${i + 1}.'.padRight(5)}'
        '${kodeBarang[i].padRight(8)}'
        '${namaBarang[i].padRight(25)}'
        '${kategoriBarang[i].padRight(20)}'
        'Rp ${hargaBarang[i].toString().padLeft(6)}\n',
      );
    }
    cetakGarisPemisah();

    // 4. Perulangan entri barang ke keranjang belanja (while)
    int lanjutBelanja = 1;
    stdout.write('\n--- Input Belanjaan Kasir (Sesi #$nomorSesi) ---\n');

    while (lanjutBelanja == 1 && jumlahItem < maxKeranjang) {
      stdout.write('Pilih Nomor Barang (1-$jumlahBarang) : ');
      // Komparasi C++: stdin.readLineSync() membaca 1 baris teks (menggantikan std::cin >>),
      // lalu int.tryParse() menguji apakah teks bisa diubah jadi angka dengan aman tanpa crash.
      final String? rawPilihan = stdin.readLineSync();
      if (rawPilihan == null) {
        exit(1); // Keluar dengan exit code 1 jika stream input terputus (EOF)
      }
      final int? nomorPilihan = int.tryParse(rawPilihan.trim());
      if (nomorPilihan == null) {
        stdout.write(
          '[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!\n',
        );
        continue;
      }

      // Validasi rentang nomor menu agar indeks List tidak keluar batas (RangeError)
      if (nomorPilihan < 1 || nomorPilihan > jumlahBarang) {
        stdout.write(
          '[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai $jumlahBarang.\n',
        );
        continue;
      }

      final int indeksProduk = nomorPilihan - 1;
      int? qtyInput;
      stdout.write('Masukkan Kuantitas        : ');
      while (true) {
        final String? rawQty = stdin.readLineSync();
        if (rawQty == null) {
          exit(1);
        }
        qtyInput = int.tryParse(rawQty.trim());
        if (qtyInput != null && qtyInput > 0) {
          break;
        }
        stdout.write('[Peringatan]: Kuantitas pembelian minimal 1 unit!\n');
        stdout.write('Masukkan Kuantitas        : ');
      }

      // Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
      keranjangPilihan[jumlahItem] = indeksProduk;
      keranjangQty[jumlahItem] = qtyInput;
      subtotalItem[jumlahItem] = hargaBarang[indeksProduk] * qtyInput;
      jumlahItem++;

      stdout.write(
        '[Berhasil]: ${qtyInput}x ${namaBarang[indeksProduk]} masuk ke keranjang!\n',
      );

      // Cek apakah kapasitas buffer keranjang masih tersedia
      if (jumlahItem < maxKeranjang) {
        stdout.write('\nTambah barang lagi? (1 = Ya, 0 = Selesai) : ');
        while (true) {
          final String? rawLanjut = stdin.readLineSync();
          if (rawLanjut == null) {
            exit(1);
          }
          final int? parsedLanjut = int.tryParse(rawLanjut.trim());
          if (parsedLanjut == 1 || parsedLanjut == 0) {
            lanjutBelanja = parsedLanjut!;
            break;
          }
          stdout.write(
            '[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n',
          );
          stdout.write('Tambah barang lagi? (1 = Ya, 0 = Selesai) : ');
        }
      } else {
        stdout.write(
          '[Info]: Kapasitas keranjang penuh ($maxKeranjang item).\n',
        );
        lanjutBelanja = 0;
      }
    }

    // 5. Akumulasi total kotor & evaluasi diskon belanja
    int totalKotor = 0;
    for (int i = 0; i < jumlahItem; i++) {
      totalKotor += subtotalItem[i];
    }

    int diskon = 0;
    if (totalKotor >= batasDiskon) {
      diskon = (totalKotor * persenDiskon).toInt();
    }
    final int totalAkhir = totalKotor - diskon;

    stdout.write('\nTotal Tagihan Akhir : Rp $totalAkhir\n');

    // 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
    int uangBayar = 0;
    stdout.write('Masukkan Uang Pembayaran (Rp) : ');
    while (true) {
      final String? rawBayar = stdin.readLineSync();
      if (rawBayar == null) {
        exit(1);
      }
      final int? parsedBayar = int.tryParse(rawBayar.trim());
      if (parsedBayar == null) {
        stdout.write('[Peringatan]: Nominal uang tidak valid! Masukkan angka.\n');
      } else if (parsedBayar < totalAkhir) {
        stdout.write(
          '[Peringatan]: Uang pembayaran kurang Rp ${totalAkhir - parsedBayar}! Silakan masukkan nominal yang cukup.\n',
        );
      } else {
        uangBayar = parsedBayar;
        break;
      }
      stdout.write('Masukkan Uang Pembayaran (Rp) : ');
    }

    final int kembalian = uangBayar - totalAkhir;

    // Perbarui rekapitulasi harian setelah transaksi sah lunas
    totalPelanggan++;
    totalOmsetHarian += totalAkhir;

    // 7. Cetak Struk Pembelian Konsumen (lengkap dengan waktuTransaksi)
    final String garisSama = '=' * lebarGaris;
    stdout.write('\n');
    stdout.write('$garisSama\n');
    stdout.write('                     STRUK PEMBELIAN KONSUMEN\n');
    stdout.write('                       $namaToko\n');
    stdout.write('$garisSama\n');
    stdout.write('No. Sesi        : #$nomorSesi\n');
    stdout.write('Waktu Transaksi : $waktuTransaksi\n');
    stdout.write('Kasir Bertugas  : $namaMahasiswa (NPM: $npmMahasiswa)\n');
    cetakGarisPemisah();

    for (int i = 0; i < jumlahItem; i++) {
      final int idx = keranjangPilihan[i];
      stdout.write(
        '${'${i + 1}.'.padRight(3)}'
        '${namaBarang[idx].padRight(24)}'
        '${keranjangQty[i].toString().padLeft(3)}'
        ' x Rp ${hargaBarang[idx].toString().padLeft(6)}'
        ' = Rp ${subtotalItem[i].toString().padLeft(7)}\n',
      );
    }
    cetakGarisPemisah();

    stdout.write(
      '${'Total Belanja Kotor'.padRight(50)}: Rp ${totalKotor.toString().padLeft(8)}\n',
    );
    stdout.write(
      '${'Diskon Belanja (10% jika >= Rp 100000)'.padRight(50)}: Rp ${diskon.toString().padLeft(8)}\n',
    );
    cetakGarisPemisah();
    stdout.write(
      '${'Total Tagihan Akhir'.padRight(50)}: Rp ${totalAkhir.toString().padLeft(8)}\n',
    );
    stdout.write(
      '${'Uang Pembayaran'.padRight(50)}: Rp ${uangBayar.toString().padLeft(8)}\n',
    );
    stdout.write(
      '${'Uang Kembalian'.padRight(50)}: Rp ${kembalian.toString().padLeft(8)}\n',
    );
    stdout.write('$garisSama\n');

    // 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
    stdout.write(
      '\nLayani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ',
    );
    while (true) {
      final String? rawSesi = stdin.readLineSync();
      if (rawSesi == null) {
        exit(1);
      }
      final int? parsedSesi = int.tryParse(rawSesi.trim());
      if (parsedSesi == 1 || parsedSesi == 0) {
        lanjutSesi = parsedSesi!;
        break;
      }
      stdout.write(
        '[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n',
      );
      stdout.write(
        'Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ',
      );
    }
  } while (lanjutSesi == 1);

  // 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
  stdout.write('\n');
  cetakGarisPemisah();
  stdout.write('              REKAPITULASI PENJUALAN HARIAN KASIR\n');
  cetakGarisPemisah();
  stdout.write(
    '${'Total Pelanggan Dilayani'.padRight(45)}: $totalPelanggan transaksi\n',
  );
  stdout.write(
    '${'Total Omset Penjualan Harian'.padRight(45)}: Rp $totalOmsetHarian\n',
  );
  cetakGarisPemisah();

  // 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
  tampilkanFooterProgram();
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *       |
 *       v
 *    Panggil tampilkanHeaderProgram() -> Cetak banner + identitas Aturan 12
 *       |
 *       v
 *    Inisialisasi 4 List paralel (kodeBarang, namaBarang, kategoriBarang,
 *    hargaBarang) + waktuTransaksi + accumulator harian (totalPelanggan, omset)
 *       |
 *       v
 *    +-> [Loop Sesi Pelanggan: do-while (lanjutSesi == 1)]
 *    |      |-> Reset buffer keranjang sesi (keranjangPilihan, qty, subtotal)
 *    |      |-> Cetak tabel etalase 4 item via loop 'for'
 *    |      |-> [Loop Keranjang: while (lanjutBelanja == 1)]
 *    |      |      |-> Input & validasi nomor barang (1..4)
 *    |      |      |-> Input & validasi kuantitas (minimal 1)
 *    |      |      |-> Hitung subtotalItem & konfirmasi tambah barang (1/0)
 *    |      |-> Akumulasi totalKotor -> Evaluasi diskon 10% (>= 100000)
 *    |      |-> [Loop Pembayaran: while (uangBayar < totalAkhir)]
 *    |      |-> Hitung kembalian & tambah totalPelanggan + totalOmsetHarian
 *    |      |-> Cetak Struk Belanja lengkap dengan waktuTransaksi
 *    |      |-> Konfirmasi lanjut sesi berikutnya (1/0)
 *    +------+
 *       | (lanjutSesi == 0)
 *       v
 *    Cetak Rekapitulasi Penjualan Harian Kasir
 *       |
 *       v
 *    Panggil tampilkanFooterProgram() -> Cetak garansi 1x24 jam + identitas
 *       |
 *       v
 *    [Selesai: void main() berakhir normal]
 *
 * 2. PENDALAMAN PUSTAKA, RUNTIME & PEMBEDA BAHASA DART VS C++:
 *    - Pustaka 'dart:io' (Input/Output Standar):
 *      Menyediakan objek global 'stdin', 'stdout', dan fungsi 'exit(code)'.
 *      Berbeda dengan 'print()' yang selalu memaksa baris baru ('\n') di akhir,
 *      'stdout.write()' bekerja persis seperti 'std::cout <<' di C++ sehingga
 *      kursor tetap berada di baris yang sama saat meminta input pengguna.
 *    - Null Safety (String? & int?) vs std::cin.fail() di C++:
 *      Dart menerapkan Sound Null Safety secara ketat. Nilai kembalian
 *      stdin.readLineSync() bertipe 'String?' (boleh null jika EOF terjadi),
 *      dan int.tryParse() mengembalikan 'int?' (null jika user mengetik huruf).
 *      Pendekatan ini jauh lebih aman dari buffer stuck pada std::cin >> di C++
 *      yang membutuhkan kombinasi cin.clear() + cin.ignore().
 *    - Tipe int 64-bit & Ekosistem Flutter:
 *      Di Dart VM (desktop/CLI), tipe 'int' otomatis berukuran 64-bit (setara
 *      long long di C++). Dart adalah bahasa resmi di balik framework Flutter
 *      untuk membangun aplikasi kasir Android, iOS, Web, dan Desktop sekaligus.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Tertukar antara padRight() dan padLeft():
 *      Ingat: padRight(n) = rata KIRI (menambah spasi di kanan teks), sedangkan
 *      padLeft(n) = rata KANAN (menambah spasi di kiri angka).
 *    - Memakai int.parse() alih-alih int.tryParse() untuk input user:
 *      int.parse('abc') langsung melempar FormatException dan membuat program
 *      crash, sedangkan int.tryParse('abc') mengembalikan null dengan mulus.
 *    - Lupa menangani nilai null dari stdin.readLineSync():
 *      Jika stream input ditutup (EOF), langsung memanggil exit(1) mencegah
 *      infinite loop saat pengujian otomatis berbasis pipa (piped stdin).
 * ============================================================================
 */
