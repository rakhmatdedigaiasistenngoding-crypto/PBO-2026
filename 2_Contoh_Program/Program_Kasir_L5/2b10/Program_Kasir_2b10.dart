/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi Dart
 * Bahasa       : Dart (Dart SDK 3.13 - Null-Safe & Soundly Typed)
 * Target UI    : Flutter (Aplikasi Cross-Platform Mobile, Web, & Desktop All-in-One)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
 * Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
 * & Persistensi Data) dengan memisahkan data produk dari logika program:
 * 1. Pemisahan Logika & Data (Separation of Concerns):
 *    Data master barang tidak lagi di-hardcode di dalam fungsi main(). Seluruh
 *    daftar produk dibaca dari berkas eksternal 'katalog_master.csv'.
 * 2. Ingesti & Deserialisasi Berkas CSV via muatKatalogDariCSV():
 *    Program membaca berkas teks CSV lewat pustaka dart:io, melewati baris
 *    header, memecah token pemisah koma (','), membersihkan spasi/CRLF, serta
 *    mengonversi teks harga & stok menjadi int secara aman (int.tryParse).
 * 3. Defensive File Guarding & Graceful Termination:
 *    Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
 *    pesan [GALAT FATAL] secara ramah dan berhenti tertib lewat exit(1).
 * 4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
 *    Alur transaksi kasir, validasi stok real-time, mutasi stok di RAM, dan
 *    rekapitulasi shift tetap berjalan utuh dengan fungsi main() <= 35 baris.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Effective Dart (Google Official Style Guide) menganjurkan:
 *   * lowerCamelCase -> nama fungsi, variabel lokal, parameter, DAN konstanta
 *     (contoh: muatKatalogDariCSV, kapasitasMaksimal, namaBerkasCsv). Berbeda
 *     dari C++ yang biasa memakai UPPER_SNAKE_CASE untuk const.
 *   * UpperCamelCase -> nama Class / Enum / Extension (belum dipakai di 2b10
 *     karena masih memakai paradigma Prosedural Modular).
 * - Catatan Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) memakai lowerCamelCase agar serasi dengan
 *   Effective Dart sekaligus identik dengan template lintas 9 bahasa.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Jika C++ memakai `cout <<` & `cin >>` dari <iostream>, Dart memakai
 *   `stdout.write()` & `stdin.readLineSync()` dari `dart:io` (keduanya bisa
 *   menulis prosedur `void main()` langsung tanpa pembungkus class seperti Java).
 * - Jika C++ memakai `ifstream` + `stringstream` + `stoi`, Dart memakai
 *   `File.readAsLinesSync()` + `String.split(',')` + `int.tryParse()`.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
 * dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
 * memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
 * atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
 * diskon paritas NPM, format Rupiah, dan audit stok kritis.
 * ============================================================================
 */

import 'dart:io'; // [BARU V2b10] Pustaka I/O standar Dart untuk akses File, stdin, stdout, dan exit()

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
// ============================================================================
const String namaPengembang = 'Rakhmat Dedi G';
const String namaMahasiswa = 'Budi Santoso';
const String npmMahasiswa = '22081010099';
const String kelasMahasiswa = 'IF-26-PBO';
const String versiProgram = 'Versi 2b10';

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/// Prosedur cetakGarisPemisah
/// Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
/// Padanan dari loop `cout << karakter` di C++, diringkas via `karakter * panjang`.
void cetakGarisPemisah(String karakter, int panjang) {
  stdout.write('${karakter * panjang}\n');
}

/// Prosedur tampilkanHeaderProgram
/// Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta watermark.
void tampilkanHeaderProgram() {
  cetakGarisPemisah('=', 80);
  stdout.write('           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA\n');
  stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n');
  stdout.write('       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n');
  cetakGarisPemisah('=', 80);
  stdout.write('MODUL PEMBELAJARAN : $versiProgram (Ingesti Master Katalog CSV & Clean Main)\n');
  stdout.write('PENGEMBANG SISTEM  : $namaPengembang\n');
  stdout.write('OPERATOR MAHASISWA : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa\n');
  cetakGarisPemisah('-', 80);
}

/// Prosedur tampilkanFooterProgram
/// Mencetak informasi penutup resmi dan watermark identitas di akhir program.
void tampilkanFooterProgram() {
  cetakGarisPemisah('=', 80);
  stdout.write('           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP\n');
  stdout.write('      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!\n');
  cetakGarisPemisah('=', 80);
  stdout.write('Versi Modul : $versiProgram | Pengembang: $namaPengembang\n');
  stdout.write('Mahasiswa   : $namaMahasiswa (NPM: $npmMahasiswa | Kelas: $kelasMahasiswa)\n');
  stdout.write('Status      : Shift Kasir Selesai & Database Buffer Dikosongkan\n');
  cetakGarisPemisah('=', 80);
}

/// Prosedur tampilkanEtalase
/// Menampilkan daftar produk aktif hasil pembacaan CSV dalam tabel 6 kolom.
/// String.padRight/padLeft di Dart adalah padanan dari `left/right` + `setw()` C++.
void tampilkanEtalase(
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int jumlahMaster,
) {
  stdout.write('\n');
  cetakGarisPemisah('-', 80);
  stdout.write('            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)\n');
  cetakGarisPemisah('-', 80);
  stdout.write(
    '${'No'.padRight(4)}'
    '${'Kode'.padRight(9)}'
    '${'Nama Produk'.padRight(34)}'
    '${'Kategori'.padRight(16)}'
    '${'Stok'.padLeft(6)}'
    '${'Harga (Rp)'.padLeft(11)}\n',
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < jumlahMaster; i++) {
    stdout.write(
      '${(i + 1).toString().padRight(4)}'
      '${kode[i].padRight(9)}'
      '${nama[i].padRight(34)}'
      '${kategori[i].padRight(16)}'
      '${stok[i].toString().padLeft(6)}'
      '${harga[i].toString().padLeft(11)}\n',
    );
  }
  cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
// ============================================================================

/// Fungsi trimTeks
/// Menghapus spasi, tabulasi, dan karakter carriage return ('\r' dari Windows CRLF).
String trimTeks(String teks) {
  return teks.trim();
}

/// Fungsi muatKatalogDariCSV
/// Membuka berkas CSV, melewati header, memecah 5 kolom per baris, lalu
/// mengisi array paralel di RAM. Mengembalikan -1 jika file hilang, 0 jika kosong.
int muatKatalogDariCSV(
  String namaBerkas,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int kapasitasMaksimal,
) {
  // Buat handle referensi berkas fisik di disk (padanan std::ifstream di C++)
  final File berkas = File(namaBerkas); // [BARU V2b10] Objek File dari dart:io menunjuk path berkas CSV
  if (!berkas.existsSync()) {
    return -1; // Berkas tidak ditemukan: kembalikan sinyal -1 untuk graceful exit
  }

  List<String> daftarBaris;
  try {
    daftarBaris = berkas.readAsLinesSync(); // [BARU V2b10] Membaca seluruh baris teks berkas sekaligus
  } on FileSystemException {
    return -1; // Gagal I/O saat membaca berkas (mis. izin akses ditolak)
  }

  if (daftarBaris.isEmpty) {
    return 0; // Berkas ada di disk tetapi ukurannya 0 byte (kosong total)
  }

  int jumlahTerbaca = 0;
  // Mulai dari indeks 1 untuk melewati baris header pertama ("kode,nama,kategori,harga,stok")
  for (int i = 1; i < daftarBaris.length && jumlahTerbaca < kapasitasMaksimal; i++) {
    final String barisBersih = trimTeks(daftarBaris[i]);
    if (barisBersih.isEmpty) {
      continue; // Lewati baris kosong di tengah atau akhir berkas
    }

    final List<String> tokens = barisBersih.split(','); // [BARU V2b10] Pecah baris CSV berdasar koma (padanan getline C++)
    if (tokens.length < 5) {
      continue; // Abaikan baris cacat yang kolomnya kurang dari 5
    }

    // Deserialisasi aman tanpa crash memakai int.tryParse (padanan try-catch stoi di C++)
    final int? nilaiHarga = int.tryParse(trimTeks(tokens[3])); // [BARU V2b10] Kembalikan null jika bukan integer valid
    final int? nilaiStok = int.tryParse(trimTeks(tokens[4]));
    if (nilaiHarga == null || nilaiStok == null) {
      continue; // Lewati baris yang nilai numeriknya korup
    }

    kode[jumlahTerbaca] = trimTeks(tokens[0]);
    nama[jumlahTerbaca] = trimTeks(tokens[1]);
    kategori[jumlahTerbaca] = trimTeks(tokens[2]);
    harga[jumlahTerbaca] = nilaiHarga;
    stok[jumlahTerbaca] = nilaiStok;
    jumlahTerbaca++;
  }

  return jumlahTerbaca;
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
// ============================================================================

int hitungSubtotal(int harga, int kuantitas) {
  return harga * kuantitas;
}

int hitungKembalian(int totalTagihan, int uangBayar) {
  return uangBayar - totalTagihan;
}

String dapatkanWaktuSistem() {
  return '16-11-2026 10:30:00';
}

/// Fungsi buatNomorTransaksi
/// Membentuk ID struk TRX-DDMM-XXX. padLeft(3, '0') di Dart menggantikan
/// `ostringstream` + `setw(3) << setfill('0')` di C++ tanpa risiko bocor state!
String buatNomorTransaksi(String waktuTransaksi, int noPelanggan) {
  final String tanggal = waktuTransaksi.substring(0, 2);
  final String bulan = waktuTransaksi.substring(3, 5);
  final String urut = noPelanggan.toString().padLeft(3, '0');
  return 'TRX-$tanggal$bulan-$urut';
}

bool isPilihanValid(int pilihan, int jumlahMaster) {
  return pilihan >= 1 && pilihan <= jumlahMaster;
}

bool isKuantitasValid(int kuantitas) {
  return kuantitas > 0;
}

bool isStokCukup(int stokTersedia, int kuantitasBeli) {
  return kuantitasBeli <= stokTersedia;
}

bool isUangKurang(int totalTagihan, int uangBayar) {
  return uangBayar < totalTagihan;
}

bool isKonfirmasiValid(int pilihan) {
  return pilihan == 0 || pilihan == 1;
}

/// Fungsi bacaBilanganAman
/// Helper input numerik defensif agar input non-angka tidak memicu FormatException.
int bacaBilanganAman(String labelPrompt, int nilaiFallback) {
  stdout.write(labelPrompt);
  final String? masukan = stdin.readLineSync();
  if (masukan == null) {
    return nilaiFallback;
  }
  return int.tryParse(masukan.trim()) ?? nilaiFallback;
}

/// Fungsi mintaKonfirmasiLanjutSesi
/// Meminta konfirmasi kasir (1: Ya / 0: Tutup Kasir) dengan validasi berulang.
int mintaKonfirmasiLanjutSesi() {
  int lanjut = -1;
  do {
    lanjut = bacaBilanganAman('\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ', -1);
    if (!isKonfirmasiValid(lanjut)) {
      stdout.write('[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n');
    }
  } while (!isKonfirmasiValid(lanjut));
  return lanjut;
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

/// Prosedur kurangiStokMaster
/// Memutasi sisa stok pada list master di RAM secara in-place setelah lunas.
void kurangiStokMaster(
  List<int> stokMaster,
  List<int> keranjangIndeks,
  List<int> keranjangQty,
  int jumlahItemKeranjang,
) {
  for (int i = 0; i < jumlahItemKeranjang; i++) {
    final int idx = keranjangIndeks[i];
    stokMaster[idx] -= keranjangQty[i];
  }
}

/// Prosedur cetakLaporanRekapitulasi
/// Mencetak laporan penutupan shift kasir, total omset, serta audit stok akhir.
void cetakLaporanRekapitulasi(
  int totalPelanggan,
  int totalOmset,
  String waktuTutup,
  List<String> kode,
  List<String> nama,
  List<int> stok,
  int jumlahMaster,
) {
  stdout.write('\n');
  cetakGarisPemisah('=', 80);
  stdout.write('           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR\n');
  stdout.write('       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT\n');
  cetakGarisPemisah('=', 80);
  stdout.write('${'Waktu Penutupan Kasir'.padRight(35)}: $waktuTutup WIB\n');
  stdout.write('${'Operator Kasir Bertugas'.padRight(35)}: $namaMahasiswa (NPM: $npmMahasiswa)\n');
  stdout.write('${'Total Pelanggan Dilayani'.padRight(35)}: $totalPelanggan Orang\n');
  stdout.write('${'Total Omset Penjualan Bersih'.padRight(35)}: Rp $totalOmset\n');
  cetakGarisPemisah('-', 80);
  // Operator `~/` di Dart melakukan pembagian bulat integer (seperti `/` pada int di C++)
  final int rataRata = (totalPelanggan > 0) ? (totalOmset ~/ totalPelanggan) : 0;
  stdout.write('${'Rata-rata Transaksi / Pelanggan'.padRight(35)}: Rp $rataRata\n');
  stdout.write('${'Status Kas Laci Transaksi'.padRight(35)}: BALANCE / COCOK SESUAI SISTEM\n');
  cetakGarisPemisah('-', 80);
  stdout.write('AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:\n');
  for (int i = 0; i < jumlahMaster; i++) {
    stdout.write('- ${kode[i]}: ${nama[i].padRight(30)} : Sisa ${stok[i]} unit');
    if (stok[i] <= 10) {
      stdout.write(' [STATUS: STOK KRITIS!]');
    }
    stdout.write('\n');
  }
  cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
// ============================================================================

/// Fungsi layaniTransaksiPelanggan
/// Mengelola satu siklus transaksi konsumen dari pilih barang hingga cetak struk.
int layaniTransaksiPelanggan(
  int noPelanggan,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int jumlahMaster,
) {
  stdout.write('\n');
  cetakGarisPemisah('=', 80);
  stdout.write('                   PELAYANAN TRANSAKSI KONSUMEN #$noPelanggan\n');
  cetakGarisPemisah('=', 80);

  const int kapasitasKeranjang = 10;
  final List<int> keranjangIndeks = List<int>.filled(kapasitasKeranjang, 0);
  final List<int> keranjangQty = List<int>.filled(kapasitasKeranjang, 0);
  final List<int> keranjangSubtotal = List<int>.filled(kapasitasKeranjang, 0);
  int jumlahItemKeranjang = 0;
  int tambahBarangLagi = 1;

  do {
    tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

    int pilihanNomor = 0;
    do {
      pilihanNomor = bacaBilanganAman('Pilih Nomor Barang (1 - $jumlahMaster): ', -1);
      if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
        stdout.write('[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.\n');
      }
    } while (!isPilihanValid(pilihanNomor, jumlahMaster));

    final int idx = pilihanNomor - 1;

    int kuantitasBeli = 0;
    do {
      kuantitasBeli = bacaBilanganAman('Masukkan Kuantitas Pembelian (unit > 0): ', -1);
      if (!isKuantitasValid(kuantitasBeli)) {
        stdout.write('[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.\n');
      } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
        stdout.write('[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idx]} unit. Silakan ulangi.\n');
      }
    } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

    final int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
    keranjangIndeks[jumlahItemKeranjang] = idx;
    keranjangQty[jumlahItemKeranjang] = kuantitasBeli;
    keranjangSubtotal[jumlahItemKeranjang] = subtotal;
    jumlahItemKeranjang++;

    stdout.write('>> ${nama[idx]} ($kuantitasBeli unit) berhasil ditambahkan ke keranjang.\n');

    if (jumlahItemKeranjang < kapasitasKeranjang) {
      do {
        tambahBarangLagi = bacaBilanganAman('\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ', -1);
        if (!isKonfirmasiValid(tambahBarangLagi)) {
          stdout.write('[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).\n');
        }
      } while (!isKonfirmasiValid(tambahBarangLagi));
    } else {
      stdout.write('\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).\n');
      tambahBarangLagi = 0;
    }
  } while (tambahBarangLagi == 1);

  int totalTagihanBersih = 0;
  for (int i = 0; i < jumlahItemKeranjang; i++) {
    totalTagihanBersih += keranjangSubtotal[i];
  }

  stdout.write('\n');
  cetakGarisPemisah('-', 80);
  stdout.write('TOTAL TAGIHAN BELANJA PELANGGAN #$noPelanggan : Rp $totalTagihanBersih\n');
  cetakGarisPemisah('-', 80);

  int uangBayar = 0;
  do {
    uangBayar = bacaBilanganAman('Masukkan Nominal Uang Bayar Tunai (Rp): ', 0);
    if (isUangKurang(totalTagihanBersih, uangBayar)) {
      final int selisihKurang = totalTagihanBersih - uangBayar;
      stdout.write('[PERINGATAN] Uang pembayaran kurang sebesar Rp $selisihKurang! Transaksi belum dapat diselesaikan.\n');
    }
  } while (isUangKurang(totalTagihanBersih, uangBayar));

  final int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
  kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

  final String waktuTransaksi = dapatkanWaktuSistem();
  final String nomorTransaksi = buatNomorTransaksi(waktuTransaksi, noPelanggan);

  stdout.write('\n');
  cetakGarisPemisah('=', 80);
  stdout.write('                    STRUK BELANJA WARUNG MAKMUR JAYA\n');
  stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n');
  stdout.write('       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n');
  cetakGarisPemisah('-', 80);
  stdout.write('${'No. Transaksi'.padRight(20)}: $nomorTransaksi\n');
  stdout.write('${'Waktu Transaksi'.padRight(20)}: $waktuTransaksi WIB\n');
  stdout.write('${'Kasir Melayani'.padRight(20)}: $namaMahasiswa (NPM: $npmMahasiswa)\n');
  cetakGarisPemisah('-', 80);
  stdout.write(
    '${'No'.padRight(4)}'
    '${'Nama Barang'.padRight(35)}'
    '${'Qty'.padRight(8)}'
    '${'Harga (Rp)'.padRight(14)}'
    '${'Subtotal (Rp)'.padLeft(17)}\n',
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < jumlahItemKeranjang; i++) {
    final int idx = keranjangIndeks[i];
    stdout.write(
      '${(i + 1).toString().padRight(4)}'
      '${nama[idx].padRight(35)}'
      '${keranjangQty[i].toString().padRight(8)}'
      '${harga[idx].toString().padRight(14)}'
      '${keranjangSubtotal[i].toString().padLeft(17)}\n',
    );
  }

  cetakGarisPemisah('-', 80);
  stdout.write('${'TOTAL TAGIHAN BERSIH'.padRight(61)}${totalTagihanBersih.toString().padLeft(17)}\n');
  stdout.write('${'UANG BAYAR TUNAI'.padRight(61)}${uangBayar.toString().padLeft(17)}\n');
  stdout.write('${'UANG KEMBALIAN'.padRight(61)}${uangKembalian.toString().padLeft(17)}\n');
  cetakGarisPemisah('=', 80);
  stdout.write('INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:\n');
  stdout.write('1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).\n');
  stdout.write('2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.\n');
  stdout.write('3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.\n');
  cetakGarisPemisah('=', 80);

  return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

void main() {
  const int kapasitasMaksimal = 20;
  final List<String> kodeBarang = List<String>.filled(kapasitasMaksimal, '');
  final List<String> namaBarang = List<String>.filled(kapasitasMaksimal, '');
  final List<String> kategoriBarang = List<String>.filled(kapasitasMaksimal, '');
  final List<int> hargaBarang = List<int>.filled(kapasitasMaksimal, 0);
  final List<int> stokBarang = List<int>.filled(kapasitasMaksimal, 0);
  const String namaBerkasCsv = 'katalog_master.csv';

  tampilkanHeaderProgram();
  stdout.write('[INFO SISTEM] Membuka berkas master: $namaBerkasCsv ...\n');
  final int jumlahMaster = muatKatalogDariCSV(namaBerkasCsv, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, kapasitasMaksimal);
  if (jumlahMaster <= 0) {
    stdout.write("[GALAT FATAL] Berkas '$namaBerkasCsv' tidak ditemukan atau kosong!\n");
    tampilkanFooterProgram();
    exit(1); // [BARU V2b10] Keluar dengan kode status non-zero (1) saat file master gagal dimuat
  }
  stdout.write('[INFO SISTEM] Berhasil memuat $jumlahMaster produk aktif ke dalam memori kerja (RAM).\n');

  int totalPelangganDilayani = 0;
  int totalOmsetHarian = 0;
  int lanjutSesiKasir = 1;

  do {
    totalPelangganDilayani++;
    totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, jumlahMaster);
    lanjutSesiKasir = mintaKonfirmasiLanjutSesi();
  } while (lanjutSesiKasir == 1);

  cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, jumlahMaster);
  tampilkanFooterProgram();
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
 *    [Titik Masuk: void main()]
 *          |
 *          +--> Alokasi Buffer List RAM (kode, nama, kategori, harga, stok)
 *          +--> tampilkanHeaderProgram() [Cetak identitas & watermark]
 *          +--> muatKatalogDariCSV('katalog_master.csv', ...)
 *          |         |
 *          |         +--[Berkas Hilang / Kosong (<= 0)]
 *          |         |     +--> Cetak [GALAT FATAL]
 *          |         |     +--> tampilkanFooterProgram()
 *          |         |     +--> exit(1) (Graceful Termination)
 *          |         |
 *          |         +--[Sukses (> 0)]
 *          |               +--> Info jumlah produk termuat ke RAM
 *          |               +--> [DO-WHILE MULTI-SESI KASIR]:
 *          |                         +--> layaniTransaksiPelanggan(...)
 *          |                         |      +--> tampilkanEtalase()
 *          |                         |      +--> Validasi nomor, qty, & stok
 *          |                         |      +--> Validasi pembayaran tunai
 *          |                         |      +--> kurangiStokMaster() in-place
 *          |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
 *          |                         |      +--> RETURN totalTagihanBersih
 *          |                         +--> Akumulasi totalOmsetHarian
 *          |                         +--> mintaKonfirmasiLanjutSesi()
 *          +--> cetakLaporanRekapitulasi(...) [Audit omset & sisa stok akhir]
 *          +--> tampilkanFooterProgram()
 *          +--> [Selesai: exit code 0]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & CATATAN TEKNIS DART (ATURAN 21):
 *    - `dart:io` (`File`, `readAsLinesSync`, `existsSync`, `exit`):
 *      Pustaka I/O sistem operasi bawaan Dart (khusus VM/CLI, bukan browser).
 *      `File(namaBerkas)` membentuk pointer path logis, lalu `existsSync()` dan
 *      `readAsLinesSync()` membaca berkas CSV secara sinkron per baris tanpa
 *      memerlukan `async/await` sehingga struktur prosedural mirip `ifstream` C++.
 *    - `int.tryParse()` & Null-Safety (`int?`):
 *      Berbeda dari `std::stoi()` di C++ yang melempar exception jika teks tidak
 *      valid, `int.tryParse()` mengembalikan `null` bertipe nullable `int?`.
 *      Pemeriksaan `if (nilaiHarga == null)` mempromosikan variabel menjadi `int`
 *      non-null secara otomatis (Flow Analysis) sebelum masuk ke `harga[i]`.
 *    - `stdout.write('...\n')` vs `print()`:
 *      `print()` dan `stdout.writeln()` di Windows otomatis menambahkan `\r\n`
 *      (`Platform.lineTerminator`), sedangkan `stdout.write('...\n')` menjamin
 *      akhir baris `\n` murni identik lintas sistem operasi.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Melewati Baris Header CSV (`i = 1`):
 *      Memulai loop dari `i = 0` membuat baris header (`harga`, `stok`) masuk
 *      ke `int.tryParse`, atau jika header tidak disaring akan mengacaukan indeks.
 *    - Memakai `int.parse()` Tanpa `try-catch` pada Data Eksternal:
 *      `int.parse('abc')` langsung melempar `FormatException` dan menghentikan
 *      program. Selalu pilih `int.tryParse()` untuk memvalidasi baris CSV.
 *    - Memakai Operator `/` Alih-alih `~/` untuk Rata-Rata Integer:
 *      Di Dart, `179000 / 2` menghasilkan tipe `double` (`89500.0`), berbeda dari
 *      C++ `int / int`. Gunakan `~/` (`totalOmset ~/ totalPelanggan`) untuk hasil int.
 *    - Membiarkan `main()` Mengembalikan Kode 0 Saat CSV Hilang:
 *      Jika `exit(1)` tidak dipanggil saat `jumlahMaster <= 0`, skrip terminal
 *      atau CI/CD menganggap program sukses meski katalog gagal dimuat.
 */
