/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10 (DART)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.dart
 * Versi Program : Versi 3a10 (PBO Murni - Dart SDK 3.13)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tercerai-berai
 * dalam 5 List paralel terpisah (kode, nama, kategori, harga, stok). Kini
 * seluruh data dan perilaku produk dibungkus ke dalam satu entitas mandiri:
 * Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & Library-Level Data Hiding via Class `Barang`:
 *    Membungkus 5 atribut privat (_kode, _nama, _kategori, _harga, _stok) agar
 *    state produk tidak dimodifikasi sembarangan oleh modul eksternal.
 * 2. Konstruktor Berparameter & Initializer List:
 *    Menjamin setiap objek `Barang` lahir dalam kondisi valid sejak awal,
 *    lengkap dengan proteksi anti-negatif pada harga dan stok awal.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat getKode(), getNama(), getKategori(), getHarga(),
 *    getStok(), serta menjaga nilai stok via setStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi kecukupan stok, pemotongan stok in-place, dan pencetakan baris
 *    tabel didelegasikan langsung ke objek melalui isStokCukup(),
 *    kurangiStok(), dan tampilkanBaris().
 * 5. Koleksi Objek `List<Barang>` & Reference Semantics Alami:
 *    Menggantikan 5 List paralel dengan satu koleksi objek `List<Barang>`
 *    serta memutasi objek asli di Heap tanpa perlu pointer/tanda `&`.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai List pembantu
 *    prosedural di luar class sebelum dekomposisi transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (<= 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan fungsi main() yang ringkas sebagai orkestrator tingkat tinggi.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding - Aturan 13):
 * - Output Terminal: print() dan stdout.write() di Dart adalah padanan dari
 *   std::cout << di C++ (bedanya print() otomatis menambah baris baru '\n').
 * - Deklarasi Class: Di C++, blok `class Barang { ... };` wajib ditutup titik
 *   koma `;`, sedangkan di Dart cukup kurung kurawal `}` tanpa titik koma.
 * - Enkapsulasi Privat: C++ memakai blok `private:` tingkat class; Dart memakai
 *   awalan underscore (`_stok`) untuk privasi tingkat library (file/paket).
 * - Value vs Reference Semantics: Di C++, `Barang target = etalase[i];`
 *   menyalin objek (butuh `Barang&` agar tidak jadi fotokopi). Di Dart, semua
 *   variabel objek (`Barang target = etalase[i];`) otomatis menyimpan referensi
 *   ke objek asli di memori Heap sehingga `target.kurangiStok()` langsung
 *   memperbarui stok asli di `etalase`!
 * - Pointer `this->` vs `this.`: C++ mengakses member lewat `this->kode`,
 *   sedangkan Dart menggunakan titik `this._kode` atau initializer list `: _kode = kode`.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name    : Program_Kasir_3a10.dart (PascalCase dengan pemisah underscore)
 * - Class Name   : UpperCamelCase / PascalCase (Barang)
 * - Methods/Func : lowerCamelCase (isStokCukup, kurangiStok, jalankanSesiTransaksi)
 * - Constants    : Effective Dart menyarankan lowerCamelCase untuk konstanta,
 *                  namun proyek PBO 2026 ini menyeragamkan UPPER_SNAKE_CASE
 *                  (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS) agar konsisten lintas 9 bahasa.
 * - Variables    : lowerCamelCase (totalPelanggan, totalOmset, namaBerkasStruk)
 * Standar ini mengacu pada Effective Dart Style Guide dari Google.
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Konstanta sistem/bisnis memakai UPPER_SNAKE_CASE. Namun khusus identitas
 * template mahasiswa di main() (namaMahasiswa, npmMahasiswa, kelasMahasiswa),
 * penamaannya sengaja memakai camelCase agar 100% patuh terhadap kontrak nama
 * variabel template pada Aturan 12 sehingga mahasiswa tinggal mengganti isinya
 * tanpa bingung perbedaan gaya penamaan.
 * ============================================================================
 */

import 'dart:io';   // Menyediakan stdin, stdout, File, dan FileMode untuk I/O terminal & berkas
import 'dart:math'; // [Baru 3a10] Menyediakan max() untuk batas bawah nilai (padanan <algorithm> C++)

// Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
const int LEBAR_GARIS_UTAMA   = 80;
const int LEBAR_TABEL_ETALASE = 93;
const int LEBAR_TABEL_REKAP   = 97;
const int LEBAR_STRUK         = 60;
const int BATAS_STOK_KRITIS   = 10;

// ============================================================================
// UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
// ============================================================================

String formatAngkaRibuan(int nominal) {
  bool negatif = nominal < 0;
  int nilaiAbsolut = negatif ? -nominal : nominal;
  String strNominal = nilaiAbsolut.toString();
  StringBuffer hasil = StringBuffer();
  int hitung = 0;

  for (int i = strNominal.length - 1; i >= 0; i--) {
    hasil.write(strNominal[i]);
    hitung++;
    if (hitung % 3 == 0 && i > 0) {
      hasil.write('.');
    }
  }

  String terformat = hasil.toString().split('').reversed.join('');
  return negatif ? "-$terformat" : terformat;
}

String formatRupiah(int nominal) {
  return "Rp ${formatAngkaRibuan(nominal)}";
}

void cetakGarisPemisah(String karakter, int panjang) {
  print(karakter * panjang);
}

// ============================================================================
// BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
// ============================================================================

// [Baru 3a10] Kata kunci 'class' mendefinisikan blueprint objek Barang secara utuh (tanpa ';' di akhir)
class Barang {
  // [Baru 3a10] Awalan '_' menandai atribut privat tingkat library (anti-ubah langsung dari file luar)
  final String _kode;
  final String _nama;
  final String _kategori;
  final int _harga;
  int _stok;

  // [Baru 3a10] Konstruktor + Initializer List (: _kode = kode, ...) memvalidasi state sebelum body berjalan
  Barang(String kode, String nama, String kategori, int harga, int stok)
      : _kode = kode,
        _nama = nama,
        _kategori = kategori,
        _harga = max(0, harga), // Guarding: harga barang tidak boleh bernilai minus
        _stok = max(0, stok);   // Guarding: stok awal minimal 0 unit

  // Accessor Methods (Getters): loket resmi baca data (tanpa kata kunci 'const' method seperti C++)
  String getKode() => _kode;
  String getNama() => _nama;
  String getKategori() => _kategori;
  int getHarga() => _harga;
  int getStok() => _stok;

  // Mutator Method (Setter Terproteksi): pintu resmi mengubah stok dengan validasi aman
  void setStok(int stokBaru) {
    if (stokBaru >= 0) {
      _stok = stokBaru;
    } else {
      print("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!");
    }
  }

  // Instance Behavior Methods: objek mengecek dan memotong stok miliknya sendiri
  bool isStokCukup(int kuantitas) {
    return kuantitas > 0 && kuantitas <= _stok;
  }

  void kurangiStok(int kuantitas) {
    if (isStokCukup(kuantitas)) {
      _stok -= kuantitas; // Mutasi langsung pada state internal objek ini di Heap
    }
  }

  // Delegasi cetak baris tabel: padLeft/padRight menggantikan setw() + left/right di C++
  void tampilkanBaris(int noUrut) {
    String colNo       = noUrut.toString().padLeft(2);
    String colKode     = _kode.padRight(6);
    String colNama     = _nama.padRight(32);
    String colKategori = _kategori.padRight(18);
    String colHarga    = formatAngkaRibuan(_harga).padLeft(9);
    String colStok     = _stok.toString().padLeft(4);
    print("| $colNo | $colKode | $colNama | $colKategori | Rp $colHarga | $colStok |");
  }
}

// ============================================================================
// BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
// ============================================================================

void tampilkanHeaderProgram(
    String namaPengembang,
    String namaMahasiswa,
    String npmMahasiswa,
    String kelasMahasiswa,
    String versiProgram) {
  cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
  print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)");
  print("          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS");
  print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
  print("                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026");
  cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
  print("Identitas Pengembang : $namaPengembang");
  cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
  print("Identitas Mahasiswa  :");
  print("Nama          : $namaMahasiswa");
  print("NPM           : $npmMahasiswa");
  print("Kelas         : $kelasMahasiswa");
  print("Versi Program : $versiProgram");
  cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
}

void tampilkanFooterProgram(
    String namaPengembang,
    String namaMahasiswa,
    String npmMahasiswa,
    String kelasMahasiswa,
    String versiProgram) {
  print("");
  cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
  print("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
  print("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.");
  print("Pengembang    : $namaPengembang");
  print("Mahasiswa     : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa");
  print("Versi Program : $versiProgram");
  cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
}

List<Barang> inisialisasiEtalaseToko() {
  // [Baru 3a10] Satu koleksi List<Barang> (padanan std::vector<Barang> C++) menggantikan 5 List paralel
  // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
  return <Barang>[
    Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50),
    Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30),
    Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70),
    Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100),
  ];
}

void tampilkanEtalase(List<Barang> etalase) {
  print("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
  cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
  print("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
  cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);

  for (int i = 0; i < etalase.length; i++) {
    // Delegasi: setiap objek Barang tahu cara mencetak baris tabelnya sendiri
    etalase[i].tampilkanBaris(i + 1);
  }
  cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
}

// ============================================================================
// BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
// ============================================================================

int hitungQtyDiKeranjang(List<int> keranjangIndeks, List<int> keranjangQty, int idxBarang) {
  int total = 0;
  for (int i = 0; i < keranjangIndeks.length; i++) {
    if (keranjangIndeks[i] == idxBarang) {
      total += keranjangQty[i];
    }
  }
  return total;
}

String buatNomorTransaksi(int noPelanggan) {
  // padLeft(3, '0') adalah padanan ekspresif dari setfill('0') << setw(3) di C++
  return "TRX261117-${noPelanggan.toString().padLeft(3, '0')}";
}

void cetakRingkasanKeranjang(
    List<Barang> etalase,
    List<int> keranjangIndeks,
    List<int> keranjangQty,
    List<int> keranjangSubtotal,
    int totalTagihan) {
  print("\nRINGKASAN KERANJANG BELANJA:");
  cetakGarisPemisah('-', 74);
  for (int i = 0; i < keranjangIndeks.length; i++) {
    Barang item = etalase[keranjangIndeks[i]];
    String colNama  = item.getNama().padRight(32);
    String colQty   = keranjangQty[i].toString().padLeft(3);
    String colHarga = formatRupiah(item.getHarga()).padRight(10);
    String colSub   = formatRupiah(keranjangSubtotal[i]);
    print("${i + 1}. $colNama x $colQty @ $colHarga = $colSub");
  }
  cetakGarisPemisah('-', 74);
  print("TOTAL TAGIHAN BELANJA : ${formatRupiah(totalTagihan)}");
}

String buatKontenStruk(
    String nomorTransaksi,
    String kasirBertugas,
    List<Barang> etalase,
    List<int> keranjangIndeks,
    List<int> keranjangQty,
    List<int> keranjangSubtotal,
    int totalTagihan,
    int uangBayar,
    int uangKembalian) {
  StringBuffer sb = StringBuffer();
  String garisSama = "=" * LEBAR_STRUK;
  String garisStrip = "-" * LEBAR_STRUK;

  sb.write("$garisSama\n");
  sb.write("          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n");
  sb.write("     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton\n");
  sb.write("$garisSama\n");
  sb.write("No. Transaksi : $nomorTransaksi\n");
  sb.write("Kasir         : $kasirBertugas\n");
  sb.write("$garisStrip\n");
  sb.write("Rincian Belanja:\n");

  for (int i = 0; i < keranjangIndeks.length; i++) {
    Barang item = etalase[keranjangIndeks[i]];
    String colHarga = formatRupiah(item.getHarga()).padRight(11);
    sb.write("${i + 1}. ${item.getNama()}\n");
    sb.write("   ${keranjangQty[i]} x $colHarga = ${formatRupiah(keranjangSubtotal[i])}\n");
  }

  sb.write("$garisStrip\n");
  sb.write("Total Tagihan : ${formatRupiah(totalTagihan)}\n");
  sb.write("Uang Dibayar  : ${formatRupiah(uangBayar)}\n");
  sb.write("Uang Kembalian: ${formatRupiah(uangKembalian)}\n");
  sb.write("$garisSama\n");
  sb.write("Terima kasih telah berbelanja di Warung Makmur Jaya!\n");
  sb.write("Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n");
  sb.write("$garisSama\n");
  return sb.toString();
}

void eksporStrukKeBerkas(String namaBerkasStruk, String kontenStruk) {
  try {
    File(namaBerkasStruk).writeAsStringSync(kontenStruk, mode: FileMode.write, flush: true);
    print("[INFO] Nota resmi berhasil diekspor ke '$namaBerkasStruk'");
  } catch (e) {
    print("[PERINGATAN] Gagal membuat berkas struk '$namaBerkasStruk'.");
  }
}

int prosesPembayaranTunai(int totalTagihan) {
  while (true) {
    stdout.write("Masukkan Uang Tunai Pembayaran (Rp): ");
    String? rawBayar = stdin.readLineSync();
    if (rawBayar == null) return totalTagihan;

    int? uangBayar = int.tryParse(rawBayar.trim());
    if (uangBayar == null) {
      print("[PERINGATAN] Nominal pembayaran harus berupa angka!");
      continue;
    }
    if (uangBayar < totalTagihan) {
      int selisihKurang = totalTagihan - uangBayar;
      print("[PERINGATAN] Uang kurang sebesar ${formatRupiah(selisihKurang)}! Silakan bayar pas atau lebih.");
      continue;
    }
    return uangBayar;
  }
}

// ============================================================================
// BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
// ============================================================================

int jalankanSesiTransaksi(int noPelanggan, List<Barang> etalase, String kasirBertugas) {
  print("\n>>> MEMULAI TRANSAKSI KONSUMEN #$noPelanggan <<<");

  // Struktur pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
  List<int> keranjangIndeks = [];
  List<int> keranjangQty = [];
  List<int> keranjangSubtotal = [];
  int jumlahProduk = etalase.length;

  while (true) {
    tampilkanEtalase(etalase);
    stdout.write("Pilih Nomor Barang (1-$jumlahProduk) atau 0 untuk Selesai: ");
    String? rawPilihan = stdin.readLineSync();
    if (rawPilihan == null) break;

    int? pilihan = int.tryParse(rawPilihan.trim());
    if (pilihan == null) {
      print("[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-$jumlahProduk.");
      continue;
    }

    if (pilihan == 0) {
      if (keranjangIndeks.isEmpty) {
        print("[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.");
        continue;
      }
      break;
    }

    if (pilihan < 1 || pilihan > jumlahProduk) {
      print("[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-$jumlahProduk.");
      continue;
    }

    int idxBarang = pilihan - 1;
    // [Baru 3a10] Di Dart, variabel `target` otomatis bertindak sebagai referensi ke objek asli di Heap (tanpa '&')
    Barang target = etalase[idxBarang];

    stdout.write("Masukkan Kuantitas Beli untuk [${target.getNama()}]: ");
    String? rawQty = stdin.readLineSync();
    if (rawQty == null) break;

    int? qtyBeli = int.tryParse(rawQty.trim());
    if (qtyBeli == null) {
      print("[PERINGATAN] Kuantitas harus berupa angka bulat positif!");
      continue;
    }

    if (qtyBeli <= 0) {
      print("[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.");
      continue;
    }

    int qtySudahDiKeranjang = hitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang);
    if (!target.isStokCukup(qtySudahDiKeranjang + qtyBeli)) {
      int sisaEfektif = target.getStok() - qtySudahDiKeranjang;
      print("[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah $sisaEfektif.");
      continue;
    }

    keranjangIndeks.add(idxBarang);
    keranjangQty.add(qtyBeli);
    keranjangSubtotal.add(target.getHarga() * qtyBeli);
    print("[OK] $qtyBeli unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.");
  }

  if (keranjangIndeks.isEmpty) return 0;

  int totalTagihan = 0;
  for (int sub in keranjangSubtotal) {
    totalTagihan += sub;
  }

  cetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan);
  int uangBayar = prosesPembayaranTunai(totalTagihan);
  int uangKembalian = uangBayar - totalTagihan;

  // Mutasi stok in-place langsung ke objek asli di dalam List<Barang>
  for (int i = 0; i < keranjangIndeks.length; i++) {
    Barang target = etalase[keranjangIndeks[i]];
    target.kurangiStok(keranjangQty[i]);
  }

  String nomorTransaksi = buatNomorTransaksi(noPelanggan);
  String namaBerkasStruk = "struk_$nomorTransaksi.txt";
  String kontenStruk = buatKontenStruk(
      nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
      keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian);

  stdout.write("\n$kontenStruk");
  eksporStrukKeBerkas(namaBerkasStruk, kontenStruk);
  return totalTagihan;
}

int konfirmasiPelangganBerikutnya() {
  while (true) {
    stdout.write("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
    String? rawPilihan = stdin.readLineSync();
    if (rawPilihan == null) return 0;

    int? pilihan = int.tryParse(rawPilihan.trim());
    if (pilihan == null) {
      print("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.");
      continue;
    }
    if (pilihan == 0 || pilihan == 1) {
      return pilihan;
    }
    print("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).");
  }
}

void cetakLaporanRekapitulasiShift(int totalPelanggan, int totalOmset, List<Barang> etalase) {
  print("");
  cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
  print("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
  cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
  print("Total Pelanggan Terlayani : $totalPelanggan Orang");
  print("Total Omset Penjualan     : ${formatRupiah(totalOmset)}");
  print("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
  cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
  print("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |");
  cetakGarisPemisah('-', LEBAR_TABEL_REKAP);

  for (int i = 0; i < etalase.length; i++) {
    Barang item = etalase[i];
    String statusStok = (item.getStok() <= BATAS_STOK_KRITIS) ? "STOK KRITIS" : "Aman";
    String colNo       = (i + 1).toString().padLeft(2);
    String colKode     = item.getKode().padRight(6);
    String colNama     = item.getNama().padRight(32);
    String colKategori = item.getKategori().padRight(18);
    String colStok     = item.getStok().toString().padLeft(9);
    String colStatus   = statusStok.padRight(11);
    print("| $colNo | $colKode | $colNama | $colKategori | $colStok | $colStatus |");
  }
  cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
}

// ============================================================================
// BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
// ============================================================================

void main() {
  const String namaPengembang = "Rakhmat Dedi G";
  const String namaMahasiswa  = "Budi Santoso";
  const String npmMahasiswa   = "22081010099";
  const String kelasMahasiswa = "IF-26-PBO";
  const String versiProgram   = "Versi 3a10";

  tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
  List<Barang> etalase = inisialisasiEtalaseToko();

  int totalPelanggan = 0;
  int totalOmset = 0;
  int lanjutSesi = 1;

  do {
    totalPelanggan++;
    totalOmset += jalankanSesiTransaksi(totalPelanggan, etalase, namaPengembang);
    lanjutSesi = konfirmasiPelangganBerikutnya();
  } while (lanjutSesi == 1);

  cetakLaporanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
  tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan identitas developer & template identitas mahasiswa,
 *      mencetak Header Program, lalu memanggil inisialisasiEtalaseToko() untuk
 *      melahirkan 4 objek `Barang` ke dalam `List<Barang> etalase`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan via jalankanSesiTransaksi():
 *      * Menampilkan etalase menggunakan delegasi `etalase[i].tampilkanBaris()`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan
 *        kecukupan stok langsung pada objek lewat `target.isStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar tidak kurang dari tagihan.
 *      * Memotong stok objek secara langsung di Heap lewat `target.kurangiStok(qty)`.
 *      * Mencetak struk ke terminal dan mengekspornya ke `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS) dan
 *      tampilkanFooterProgram() menutup eksekusi program dengan tertib.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21):
 *    - `import 'dart:math';` (`max()`):
 *      Digunakan pada konstruktor `Barang` (`max(0, harga)`) untuk memastikan
 *      nilai numerik tidak pernah jatuh di bawah nol sejak objek lahir, mirip
 *      dengan `std::max()` pada pustaka `<algorithm>` di C++.
 *    - `class` & Privasi Berbasis Underscore (`_kode`, `_stok`):
 *      Berbeda dengan C++ yang mengunci atribut menggunakan blok `private:` di
 *      tingkat class, Dart menggunakan prefiks underscore (`_`) yang bersifat
 *      *library-private* (artinya kode dari berkas `.dart` lain yang mengimpor
 *      file ini tidak dapat mengakses `_stok` secara langsung, wajib lewat
 *      getter `getStok()` dan setter `setStok()`).
 *    - Constructor Initializer List (`: _kode = kode, ...`):
 *      Di Dart, inisialisasi field `final` dilakukan sebelum kurung kurawal `{}`
 *      konstruktor berjalan (mirip *member initializer list* di C++). Cara ini
 *      menjamin seluruh atribut aman dari null (*Sound Null Safety*) sejak detik
 *      pertama objek dialokasikan di memori Heap.
 *    - Reference Semantics vs Value Semantics (Dart vs C++):
 *      Di C++, `Barang target = etalase[i];` akan membuat objek salinan di Stack
 *      kecuali kita menambahkan `&` (`Barang& target`). Di Dart, seluruh instance
 *      class bertipe *reference type*: variabel `target` menyimpan referensi ke
 *      alamat objek asli di Heap, sehingga `target.kurangiStok(qty)` otomatis
 *      mengubah stok objek di dalam `etalase`.
 *    - `File.writeAsStringSync(..., flush: true)`:
 *      Menulis konten struk UTF-8 dengan EOL `\n` secara sinkron ke disk lalu
 *      memastikan buffer langsung terkuras dan file descriptor tertutup rapi.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mengakses `_stok` Langsung dalam Satu File lalu Mengira Sudah Aman:
 *      Karena privasi `_` di Dart berlaku per file/library, kode di `main()`
 *      dalam file yang sama secara teknis masih bisa melihat `_stok`, namun
 *      dianggap melanggar disiplin enkapsulasi PBO—selalu gunakan `getStok()`
 *      dan `setStok()`.
 *    - Memakai `int.parse()` daripada `int.tryParse()`:
 *      `int.parse("abc")` melempar `FormatException` dan membuat aplikasi crash,
 *      sedangkan `int.tryParse()` mengembalikan `null` dengan aman untuk validasi.
 *    - Mengabaikan Urutan Validasi `qtyBeli <= 0` vs `isStokCukup()`:
 *      Karena `isStokCukup(0)` menghasilkan `false`, pemeriksaan `qtyBeli <= 0`
 *      wajib diletakkan lebih dulu agar pesan kesalahannya akurat.
 *    - Lupa Mengecek `raw == null` saat EOF pada `stdin.readLineSync()`:
 *      Saat input dialirkan lewat pipe otomatis dan aliran berakhir,
 *      `stdin.readLineSync()` mengembalikan `null`; jika tidak ditangani, loop
 *      `while (true)` bisa berputar tanpa henti.
 * ============================================================================
 */
