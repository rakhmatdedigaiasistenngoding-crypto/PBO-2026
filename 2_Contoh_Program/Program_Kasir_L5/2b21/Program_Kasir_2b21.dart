/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21 (DART)
 * ============================================================================
 * Deskripsi Program:
 * Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
 * Persistence Architecture) berbasis Paradigma Prosedural Modular + List
 * Paralel (BELUM menggunakan Class OOP).
 *
 * Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
 * 1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
 *    Selain meng-append log transaksi ke 'riwayat_transaksi.csv', setiap sesi
 *    transaksi yang lunas kini otomatis mengekspor nota resmi individual ke
 *    berkas teks terformat 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
 * 2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
 *    Memanfaatkan String.padLeft(3, '0') agar nomor transaksi (TRX261117-001,
 *    dst.) rapi dan terisolasi tanpa memengaruhi pemformatan tabel lainnya.
 * 3. Mode Penulisan Truncate & LF Konsisten (FileMode.write):
 *    Memastikan berkas struk baru selalu ditulis ulang secara bersih (overwrite)
 *    menggunakan akhiran baris '\n' (LF) murni tanpa BOM lintas OS.
 * 4. Missing Code Method (Aturan 9):
 *    Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
 *    (BRG08, BRG17, BRG01, BRG20) tanpa atribut satuan.
 * 5. Arsitektur Clean Main (<= 35 baris non-komentar):
 *    Fungsi main() tetap ringkas dan hanya mengorkestrasi alur tingkat tinggi.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding):
 * - Di C++, output terminal memakai `cout <<`, sedangkan di Dart memakai
 *   `print()` (otomatis baris baru) atau `stdout.write()` (tanpa baris baru).
 * - Di C++, zero-padding nomor transaksi memakai `std::ostringstream` dengan
 *   `std::setfill('0')` dan `std::setw(3)`. Di Dart jauh lebih ringkas dan
 *   bebas risiko bocor manipulator: cukup `noTransaksi.toString().padLeft(3, '0')`.
 * - Di C++, penulisan nota memakai `std::ofstream` dengan flag
 *   `std::ios::out | std::ios::trunc | std::ios::binary`. Di Dart, kita memakai
 *   `File.writeAsStringSync(..., mode: FileMode.write)` dari pustaka `dart:io`.
 * - Seperti C++, Dart bersifat statically typed dan dapat menulis fungsi
 *   prosedural `void main()` langsung tanpa membungkusnya ke dalam Class.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions - Effective Dart):
 * - File Name : Program_Kasir_2b21.dart (mengikuti penamaan modul kasus)
 * - Functions : lowerCamelCase (contoh: eksporStrukKeBerkas, buatNamaBerkasStruk)
 * - Constants : lowerCamelCase / SCREAMING_SNAKE_CASE (contoh: kapasitasMax)
 * - Variables : lowerCamelCase (contoh: totalPelanggan, totalOmset, namaBerkas)
 * Standar ini selaras dengan panduan resmi Effective Dart dari Google.
 *
 * Kompromi Identitas Template (Aturan 12):
 * Lima konstanta identitas watermarking (namaPengembang, namaMahasiswa,
 * npmMahasiswa, kelasMahasiswa, versiProgram) menggunakan lowerCamelCase agar
 * seragam lintas 9 bahasa dan mudah diisi langsung oleh mahasiswa.
 * ============================================================================
 */

import 'dart:io'; // Pustaka I/O standar Dart untuk terminal (stdin/stdout), File, dan exit()

// ============================================================================
// IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
// ============================================================================
const String namaPengembang = "Rakhmat Dedi G";
const String namaMahasiswa  = "Budi Santoso";
const String npmMahasiswa   = "22081010099";
const String kelasMahasiswa = "IF-26-PBO";
const String versiProgram   = "Versi 2b21";

// ============================================================================
// BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
// ============================================================================

void cetakGarisPemisah(String karakter, int panjang) {
  print(karakter * panjang);
}

void tampilkanHeaderProgram() {
  cetakGarisPemisah('=', 80);
  print("     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ($versiProgram)      ");
  print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    ");
  print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  ");
  cetakGarisPemisah('-', 80);
  print("   Pengembang : $namaPengembang");
  print("   Mahasiswa  : $namaMahasiswa");
  print("   NPM        : $npmMahasiswa");
  print("   Kelas      : $kelasMahasiswa");
  print("   Versi      : $versiProgram");
  cetakGarisPemisah('=', 80);
}

void tampilkanFooterProgram() {
  print("");
  cetakGarisPemisah('=', 80);
  print("    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI ($versiProgram)     ");
  print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    ");
  print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  ");
  cetakGarisPemisah('-', 80);
  print("   Pengembang : $namaPengembang");
  print("   Mahasiswa  : $namaMahasiswa");
  print("   NPM        : $npmMahasiswa");
  print("   Kelas      : $kelasMahasiswa");
  print("   Versi      : $versiProgram");
  cetakGarisPemisah('=', 80);
}

String dapatkanWaktuSistem() {
  // Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
  return "17-11-2026 10:30:00";
}

String formatRupiah(int nominal) {
  // Mengubah angka bulat menjadi format mata uang Indonesia bertitik (50000 -> "Rp 50.000")
  String strNominal = nominal.toString();
  int panjang = strNominal.length;
  String hasil = "";
  int hitung = 0;

  for (int i = panjang - 1; i >= 0; i--) {
    hasil = strNominal[i] + hasil;
    hitung++;
    if (hitung % 3 == 0 && i > 0) {
      hasil = ".$hasil";
    }
  }
  return "Rp $hasil";
}

String formatKodeTransaksi(int noTransaksi) {
  // padLeft(3, '0') mengisi karakter '0' di sebelah kiri hingga panjang 3 digit (1 -> "001")
  return "TRX261117-${noTransaksi.toString().padLeft(3, '0')}";
}

String buatNamaBerkasStruk(int noTransaksi) {
  // Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
  return "struk_${formatKodeTransaksi(noTransaksi)}.txt";
}

// ============================================================================
// BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT STREAM - INGESTI)
// ============================================================================

int muatKatalogDariCSV(
  String namaBerkas,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int kapasitasMaksimal,
) {
  print("[INFO SISTEM] Membuka berkas master: $namaBerkas ...");

  File berkas = File(namaBerkas);
  if (!berkas.existsSync()) {
    print("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!");
    return -1;
  }

  List<String> barisList;
  try {
    barisList = berkas.readAsLinesSync();
  } catch (_) {
    print("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!");
    return -1;
  }

  if (barisList.isEmpty) {
    print("[PERINGATAN] Berkas master kosong tanpa konten!");
    return 0;
  }

  // Lewati baris pertama (indeks 0) karena merupakan header nama kolom CSV
  int jumlah = 0;
  for (int i = 1; i < barisList.length && jumlah < kapasitasMaksimal; i++) {
    String barisBersih = barisList[i].trim();
    if (barisBersih.isEmpty) continue;

    List<String> kolom = barisBersih.split(',');
    if (kolom.length >= 5) {
      kode.add(kolom[0].trim());
      nama.add(kolom[1].trim());
      kategori.add(kolom[2].trim());
      harga.add(int.parse(kolom[3].trim()));
      stok.add(int.parse(kolom[4].trim()));
      jumlah++;
    }
  }

  print("[INFO SISTEM] Berhasil memuat $jumlah produk aktif ke dalam memori kerja (RAM).");
  return jumlah;
}

// ============================================================================
// BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
// ============================================================================

void catatRiwayatTransaksiKeCSV(
  String namaBerkas,
  int noTransaksi,
  String waktu,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> keranjangIndeks,
  List<int> keranjangQty,
  List<int> keranjangSubtotal,
  int jumlahItem,
  int totalTagihan,
  int uangBayar,
  int kembalian,
) {
  File berkas = File(namaBerkas);
  bool berkasSudahAda = berkas.existsSync() && berkas.lengthSync() > 0;

  StringBuffer buffer = StringBuffer();
  if (!berkasSudahAda) {
    buffer.write("no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n");
  }

  for (int i = 0; i < jumlahItem; i++) {
    int idx = keranjangIndeks[i];
    buffer.write(
      "$noTransaksi,$waktu,${kode[idx]},${nama[idx]},${kategori[idx]},"
      "${keranjangQty[i]},${harga[idx]},${keranjangSubtotal[i]},"
      "$totalTagihan,$uangBayar,$kembalian\n",
    );
  }

  try {
    // FileMode.append menempelkan baris baru di akhir berkas tanpa menghapus log sebelumnya
    berkas.writeAsStringSync(buffer.toString(), mode: FileMode.append, flush: true);
    print("[INFO SISTEM] Riwayat transaksi #$noTransaksi berhasil disimpan permanen ke berkas '$namaBerkas'.");
  } catch (_) {
    print("[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '$namaBerkas' untuk penulisan!");
  }
}

void eksporStrukKeBerkas(
  String namaBerkasStruk,
  int noTransaksi,
  String waktuTransaksi,
  List<String> nama,
  List<int> harga,
  List<int> keranjangIndeks,
  List<int> keranjangQty,
  List<int> keranjangSubtotal,
  int jumlahItemKeranjang,
  int totalKotor,
  int diskon,
  int totalBersih,
  int uangBayar,
  int kembalian,
) {
  String kodeTransaksi = formatKodeTransaksi(noTransaksi);
  StringBuffer sb = StringBuffer(); // Papan tulis draf di RAM untuk merakit isi nota sebelum ditulis ke disk

  sb.write("================================================================================\n");
  sb.write("                          NOTA RESMI STRUK BELANJA                              \n");
  sb.write("                            WARUNG MAKMUR JAYA                                  \n");
  sb.write("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n");
  sb.write("--------------------------------------------------------------------------------\n");
  sb.write("${'Waktu Transaksi'.padRight(20)}: $waktuTransaksi WIB\n");
  sb.write("${'No. Transaksi'.padRight(20)}: $kodeTransaksi\n");
  sb.write("${'Kasir Bertugas'.padRight(20)}: $namaMahasiswa ($kelasMahasiswa)\n");
  sb.write("--------------------------------------------------------------------------------\n");
  sb.write("Rincian Belanja:\n");

  for (int i = 0; i < jumlahItemKeranjang; i++) {
    int idx = keranjangIndeks[i];
    String detailQtyHarga = "   ${keranjangQty[i]} x ${formatRupiah(harga[idx])}";
    sb.write("${i + 1}. ${nama[idx]}\n");
    sb.write("${detailQtyHarga.padRight(41)}= ${formatRupiah(keranjangSubtotal[i])}\n");
  }

  sb.write("--------------------------------------------------------------------------------\n");
  sb.write("${'Total Belanja Kotor'.padRight(41)}: ${formatRupiah(totalKotor)}\n");
  sb.write("${'Total Potongan Diskon'.padRight(41)}: ${formatRupiah(diskon)}\n");
  sb.write("${'TOTAL TAGIHAN BERSIH'.padRight(41)}: ${formatRupiah(totalBersih)}\n");
  sb.write("${'Uang Tunai Diterima'.padRight(41)}: ${formatRupiah(uangBayar)}\n");
  sb.write("${'Uang Kembalian Tunai'.padRight(41)}: ${formatRupiah(kembalian)}\n");
  sb.write("================================================================================\n");
  sb.write("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
  sb.write("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n");
  sb.write("   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
  sb.write("================================================================================\n");

  try {
    // FileMode.write membuat berkas baru atau menimpa (truncate) jika sudah ada, dengan EOL '\n' murni
    File(namaBerkasStruk).writeAsStringSync(sb.toString(), mode: FileMode.write, flush: true);
    print("[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '$namaBerkasStruk'.");
  } catch (_) {
    print("[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '$namaBerkasStruk'!");
  }
}

// ============================================================================
// BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
// ============================================================================

void tampilkanEtalase(
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int jumlahProduk,
) {
  print("");
  cetakGarisPemisah('-', 80);
  print("                     KATALOG ETALASE PRODUK TOKO AKTIF                          ");
  cetakGarisPemisah('-', 80);
  print(
    "${'No'.padRight(5)}"
    "${'Kode'.padRight(7)}"
    "${'Nama Produk'.padRight(32)}"
    "${'Kategori'.padRight(15)}"
    "${'Stok'.padRight(7)}"
    "${'Harga Satuan'.padLeft(14)}",
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < jumlahProduk; i++) {
    // padRight() setara left+setw di C++, padLeft() setara right+setw di C++
    print(
      "${(i + 1).toString().padRight(5)}"
      "${kode[i].padRight(7)}"
      "${nama[i].padRight(32)}"
      "${kategori[i].padRight(15)}"
      "${stok[i].toString().padRight(7)}"
      "${formatRupiah(harga[i]).padLeft(14)}",
    );
  }
  cetakGarisPemisah('-', 80);
}

bool isNomorProdukValid(int nomorPilihan, int jumlahProduk) {
  return nomorPilihan >= 0 && nomorPilihan <= jumlahProduk;
}

bool isStokCukup(int stokTersedia, int kuantitasBeli) {
  return kuantitasBeli <= stokTersedia;
}

bool isUangKurang(int totalTagihan, int uangBayar) {
  return uangBayar < totalTagihan;
}

bool isKonfirmasiValid(int inputPilihan) {
  return inputPilihan == 0 || inputPilihan == 1;
}

int hitungSubtotal(int hargaSatuan, int kuantitas) {
  return hargaSatuan * kuantitas;
}

int hitungKembalian(int totalTagihan, int uangBayar) {
  return uangBayar - totalTagihan;
}

void kurangiStokMaster(
  List<int> stok,
  List<int> keranjangIndeks,
  List<int> keranjangQty,
  int jumlahItemKeranjang,
) {
  for (int i = 0; i < jumlahItemKeranjang; i++) {
    int idx = keranjangIndeks[i];
    stok[idx] -= keranjangQty[i];
  }
}

bool konfirmasiLanjutSesi() {
  while (true) {
    stdout.write("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ");
    String? rawInput = stdin.readLineSync();
    if (rawInput == null) return false; // Jika aliran EOF berakhir, tutup shift dengan aman

    int? inputLanjut = int.tryParse(rawInput.trim());
    if (inputLanjut == null) {
      print("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.");
      continue;
    }
    if (isKonfirmasiValid(inputLanjut)) {
      return inputLanjut == 1;
    }
    print("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).");
  }
}

// ============================================================================
// BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

void cetakLaporanRekapitulasi(
  int totalPelanggan,
  int totalOmset,
  String waktuPenutupan,
  List<String> kode,
  List<String> nama,
  List<int> stok,
  int jumlahProduk,
) {
  print("");
  cetakGarisPemisah('=', 80);
  print("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        ");
  cetakGarisPemisah('=', 80);
  print("${'Waktu Penutupan Kasir'.padRight(35)}: $waktuPenutupan WIB");
  print("${'Total Pelanggan Dilayani'.padRight(35)}: $totalPelanggan Orang");
  print("${'Total Omset Penjualan'.padRight(35)}: ${formatRupiah(totalOmset)}");

  // Operator ~/ melakukan pembagian bilangan bulat (truncating integer division) seperti '/' int di C++
  int rataRata = (totalPelanggan > 0) ? (totalOmset ~/ totalPelanggan) : 0;
  print("${'Rata-rata Transaksi'.padRight(35)}: ${formatRupiah(rataRata)}");

  print("");
  cetakGarisPemisah('-', 80);
  print("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  ");
  cetakGarisPemisah('-', 80);
  print(
    "${'No'.padRight(5)}"
    "${'Kode'.padRight(7)}"
    "${'Nama Produk'.padRight(35)}"
    "${'Sisa Stok'.padRight(13)}"
    "${'Status Gudang'.padRight(20)}",
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < jumlahProduk; i++) {
    String status = (stok[i] <= 10) ? "STOK KRITIS!" : "Stok Aman";
    print(
      "${(i + 1).toString().padRight(5)}"
      "${kode[i].padRight(7)}"
      "${nama[i].padRight(35)}"
      "${'${stok[i]} unit'.padRight(13)}"
      "${status.padRight(20)}",
    );
  }
  cetakGarisPemisah('-', 80);
  print("Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.");
  cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER SESSION)
// ============================================================================

void cetakStrukKeTerminal(
  int noPelanggan,
  String waktuTransaksi,
  List<String> nama,
  List<int> harga,
  List<int> keranjangIndeks,
  List<int> keranjangQty,
  List<int> keranjangSubtotal,
  int jumlahItemKeranjang,
  int totalTagihanKotor,
  int nilaiDiskon,
  int totalTagihanBersih,
  int uangBayar,
  int uangKembalian,
) {
  print("");
  cetakGarisPemisah('=', 80);
  print("                          NOTA RESMI STRUK BELANJA                              ");
  print("                            WARUNG MAKMUR JAYA                                  ");
  print("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              ");
  cetakGarisPemisah('-', 80);
  print("${'Waktu Transaksi'.padRight(20)}: $waktuTransaksi WIB");
  print("${'No. Pelanggan'.padRight(20)}: #$noPelanggan");
  print("${'No. Transaksi'.padRight(20)}: ${formatKodeTransaksi(noPelanggan)}");
  print("${'Kasir Bertugas'.padRight(20)}: $namaMahasiswa");
  cetakGarisPemisah('-', 80);
  print("Rincian Belanja:");

  for (int i = 0; i < jumlahItemKeranjang; i++) {
    int idx = keranjangIndeks[i];
    String detailQtyHarga = "   ${keranjangQty[i]} x ${formatRupiah(harga[idx])}";
    print("${i + 1}. ${nama[idx]}");
    print("${detailQtyHarga.padRight(41)}= ${formatRupiah(keranjangSubtotal[i])}");
  }

  cetakGarisPemisah('-', 80);
  print("${'Total Belanja Kotor'.padRight(41)}: ${formatRupiah(totalTagihanKotor)}");
  print("${'Total Potongan Diskon'.padRight(41)}: ${formatRupiah(nilaiDiskon)}");
  print("${'TOTAL TAGIHAN BERSIH'.padRight(41)}: ${formatRupiah(totalTagihanBersih)}");
  print("${'Uang Tunai Diterima'.padRight(41)}: ${formatRupiah(uangBayar)}");
  print("${'Uang Kembalian Tunai'.padRight(41)}: ${formatRupiah(uangKembalian)}");
  cetakGarisPemisah('=', 80);
  print("   Terima kasih telah berbelanja di Warung Makmur Jaya!");
  print("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.");
  cetakGarisPemisah('=', 80);
}

int layaniTransaksiPelanggan(
  int noPelanggan,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int jumlahMaster,
) {
  print("");
  cetakGarisPemisah('=', 80);
  print("                SESI TRANSAKSI KASIR - PELANGGAN #$noPelanggan");
  cetakGarisPemisah('=', 80);

  List<int> keranjangIndeks = [];
  List<int> keranjangQty = [];
  List<int> keranjangSubtotal = [];

  while (true) {
    tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

    stdout.write("\n>>> Masukkan Nomor Produk Pilihan (1-$jumlahMaster, atau 0 untuk Selesai Belanja): ");
    String? rawPilihan = stdin.readLineSync();
    if (rawPilihan == null) return 0;

    int? pilihanNomor = int.tryParse(rawPilihan.trim());
    if (pilihanNomor == null) {
      print("[PERINGATAN] Masukan harus berupa angka numerik!");
      continue;
    }

    if (!isNomorProdukValid(pilihanNomor, jumlahMaster)) {
      print("[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.");
      continue;
    }

    if (pilihanNomor == 0) {
      if (keranjangIndeks.isEmpty) {
        print("[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.");
        continue;
      }
      break;
    }

    int idxBarang = pilihanNomor - 1;
    print("    Nama Barang Dipilih : ${nama[idxBarang]}");
    print("    Harga Satuan        : ${formatRupiah(harga[idxBarang])}");
    print("    Stok Tersedia       : ${stok[idxBarang]} unit");

    if (stok[idxBarang] <= 0) {
      print("[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.");
      continue;
    }

    int qtyBeli;
    while (true) {
      stdout.write(">>> Masukkan Jumlah Kuantitas Beli: ");
      String? rawQty = stdin.readLineSync();
      if (rawQty == null) return 0;

      int? parsedQty = int.tryParse(rawQty.trim());
      if (parsedQty == null) {
        print("[PERINGATAN] Kuantitas harus berupa angka numerik positif!");
        continue;
      }
      if (parsedQty <= 0) {
        print("[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.");
        continue;
      }
      if (!isStokCukup(stok[idxBarang], parsedQty)) {
        print("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idxBarang]} unit. Silakan ulangi.");
        continue;
      }
      qtyBeli = parsedQty;
      break;
    }

    keranjangIndeks.add(idxBarang);
    keranjangQty.add(qtyBeli);
    keranjangSubtotal.add(hitungSubtotal(harga[idxBarang], qtyBeli));

    print("    [OK] $qtyBeli unit ${nama[idxBarang]} berhasil dimasukkan ke keranjang.");
  }

  int jumlahItemKeranjang = keranjangIndeks.length;
  int totalTagihanKotor = keranjangSubtotal.fold(0, (acc, curr) => acc + curr);
  int nilaiDiskon = 0;
  int totalTagihanBersih = totalTagihanKotor - nilaiDiskon;

  print("");
  cetakGarisPemisah('-', 80);
  print("                    TOTAL TAGIHAN PEMBELIAN: ${formatRupiah(totalTagihanBersih)}");
  cetakGarisPemisah('-', 80);

  int uangBayar = 0;
  do {
    stdout.write(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ");
    String? rawBayar = stdin.readLineSync();
    if (rawBayar == null) return 0;

    int? parsedBayar = int.tryParse(rawBayar.trim());
    if (parsedBayar == null) {
      print("[PERINGATAN] Masukan nominal pembayaran harus berupa angka!");
      uangBayar = 0;
      continue;
    }

    uangBayar = parsedBayar;
    if (isUangKurang(totalTagihanBersih, uangBayar)) {
      int selisihKurang = totalTagihanBersih - uangBayar;
      print("[PERINGATAN] Uang pembayaran tidak mencukupi!");
      print("Kekurangan Uang : ${formatRupiah(selisihKurang)}. Silakan masukkan nominal yang cukup.");
    }
  } while (isUangKurang(totalTagihanBersih, uangBayar));

  int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
  kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

  String waktuTransaksi = dapatkanWaktuSistem();
  cetakStrukKeTerminal(
    noPelanggan, waktuTransaksi, nama, harga, keranjangIndeks, keranjangQty,
    keranjangSubtotal, jumlahItemKeranjang, totalTagihanKotor, nilaiDiskon,
    totalTagihanBersih, uangBayar, uangKembalian,
  );

  // Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
  catatRiwayatTransaksiKeCSV(
    "riwayat_transaksi.csv", noPelanggan, waktuTransaksi,
    kode, nama, kategori, harga, keranjangIndeks,
    keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
    totalTagihanBersih, uangBayar, uangKembalian,
  );

  String namaBerkasStruk = buatNamaBerkasStruk(noPelanggan);
  eksporStrukKeBerkas(
    namaBerkasStruk, noPelanggan, waktuTransaksi, nama, harga,
    keranjangIndeks, keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
    totalTagihanKotor, nilaiDiskon, totalTagihanBersih, uangBayar, uangKembalian,
  );

  return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ARSITEKTUR ORKESTRATOR TINGKAT TINGGI)
// ============================================================================

void main() {
  const int kapasitasMax = 50;
  List<String> kode = [], nama = [], kategori = [];
  List<int> harga = [], stok = [];

  tampilkanHeaderProgram();

  int jumlahMaster = muatKatalogDariCSV("katalog_master.csv", kode, nama, kategori, harga, stok, kapasitasMax);
  if (jumlahMaster <= 0) {
    print("[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!");
    tampilkanFooterProgram();
    exit(1);
  }

  int totalPelanggan = 0, totalOmset = 0;
  do {
    totalPelanggan++;
    totalOmset += layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok, jumlahMaster);
  } while (konfirmasiLanjutSesi());

  cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(), kode, nama, stok, jumlahMaster);
  tampilkanFooterProgram();
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan 5 List paralel di heap dan mencetak spanduk identitas
 *      lewat tampilkanHeaderProgram().
 *    - muatKatalogDariCSV("katalog_master.csv", ...) membaca 4 produk contoh
 *      dosen (BRG08, BRG17, BRG01, BRG20) ke RAM. Jika berkas tidak ditemukan
 *      atau kosong, program mencetak footer dan keluar dengan exit(1).
 *    - Loop sesi kasir (do-while) memanggil layaniTransaksiPelanggan():
 *      * Menampilkan etalase, memvalidasi nomor produk, stok, dan kuantitas.
 *      * Melakukan guarding pembayaran tunai hingga lunas.
 *      * Memutasi stok di RAM & mencetak nota struk ke terminal.
 *      * Menjalankan Dual Persistence: append baris item ke
 *        'riwayat_transaksi.csv' dan mengekspor nota mandiri ke
 *        'struk_TRX261117-00N.txt'.
 *    - Setelah kasir memilih tutup shift (0), cetakLaporanRekapitulasi() dan
 *      tampilkanFooterProgram() dijalankan sebelum program selesai normal.
 *
 * 2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21):
 *    - String.padLeft(width, padding) untuk Zero-Padding (TRX261117-001):
 *      Jika di C++ kita butuh papan tulis sementara `std::ostringstream` plus
 *      `std::setfill('0')` dan `std::setw(3)` agar state manipulator tidak bocor
 *      ke tabel lain, di Dart objek String bersifat immutable (tidak dapat diubah
 *      di tempat). Method `padLeft(3, '0')` mengembalikan String baru dengan
 *      tambahan karakter '0' di kiri sampai panjang minimal 3 tercapai. Aman,
 *      bersih, dan tidak punya efek samping global!
 *    - FileMode.write (Truncate) vs FileMode.append di 'dart:io':
 *      * `FileMode.append` dipakai untuk 'riwayat_transaksi.csv' agar log baru
 *        selalu ditaruh di posisi akhir (EOF) tanpa menimpa pelanggan lama.
 *      * `FileMode.write` dipakai untuk 'struk_TRX261117-00N.txt' agar berkas
 *        dibuka dari offset 0 dan ditimpa bersih (truncate). Karena
 *        `writeAsStringSync` menulis UTF-8 mentah tanpa BOM dan tanpa konversi
 *        CRLF otomatis, karakter '\n' tetap menjadi LF murni di Windows maupun
 *        Linux—identik byte-for-byte dengan `std::ios::binary` pada C++!
 *    - `exit(1)` dari pustaka `dart:io`:
 *      Berbeda dari `return;` di `void main()` yang selalu mengirim status 0
 *      ke sistem operasi, `exit(1)` memberi tahu OS atau skrip otomasi QA bahwa
 *      program berhenti karena galat fatal (misal CSV master hilang).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menggunakan `int.parse()` langsung pada input keyboard: Akan melempar
 *      `FormatException` dan menghentikan program jika kasir salah ketik huruf.
 *      Selalu gunakan `int.tryParse()` yang mengembalikan `null` dengan aman.
 *    - Salah arah padding: `padLeft` meratakan teks ke kanan (dipakai untuk
 *      zero-padding kode dan kolom harga), sedangkan `padRight` meratakan teks
 *      ke kiri (dipakai untuk kolom nama dan label struk).
 *    - Lupa mengecek `rawInput == null` (Null Safety): Pada saat input pipa
 *      (piped stdin) mencapai EOF, `stdin.readLineSync()` mengembalikan `null`.
 * ============================================================================
 */
