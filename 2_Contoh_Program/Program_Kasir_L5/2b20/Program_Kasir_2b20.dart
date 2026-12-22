/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
 * Bahasa       : Dart (SDK 3.13+ - Fondasi Ekosistem Flutter Cross-Platform)
 * Paradigma    : Prosedural Modular + List Paralel (BELUM menggunakan OOP/Class)
 * Target UI    : Flutter (Aplikasi Mobile, Web & Desktop POS All-in-One)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
 * Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
 * kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
 * pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
 * 1. Persistensi Transaksi (Append Mode File I/O - FileMode.append):
 *    Setiap transaksi sah yang sudah lunas langsung disambung ke akhir berkas
 *    'riwayat_transaksi.csv' melalui prosedur 'catatRiwayatTransaksiKeCSV()'
 *    tanpa menimpa catatan pelanggan sebelumnya.
 * 2. Auto-Header CSV Generation:
 *    Program mengecek apakah 'riwayat_transaksi.csv' sudah ada dan berukuran > 0 byte.
 *    Jika belum ada atau kosong, baris header 11 kolom otomatis ditulis lebih dulu;
 *    jika sudah terisi, baris transaksi baru langsung di-append di bawahnya.
 * 3. Itemized Transaction Log (11 Kolom Baseline):
 *    Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
 *    dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
 *    qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
 * 4. Defensive Input & File Guarding:
 *    Menjaga program tetap tangguh menghadapi berkas katalog hilang/kosong
 *    (exit(1)), menu tidak valid, checkout keranjang kosong, kuantitas <= 0,
 *    overstock, serta uang tunai kurang bayar.
 * 5. Clean Main Architecture:
 *    Fungsi 'main()' dijaga tetap ramping (<= 35 baris kode non-komentar) sebagai
 *    pengatur alur utama aplikasi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - EFFECTIVE DART - ATURAN 4.3):
 * - lowerCamelCase : standar resmi Google Effective Dart untuk nama fungsi,
 *                    prosedur, variabel lokal, dan bahkan konstanta
 *                    (contoh: 'muatKatalogDariCSV', 'totalTagihanBersih').
 * - Catatan Lintas-Bahasa (Kompromi Konstanta & Aturan 12):
 *   Di Dart modern, Effective Dart menyarankan 'lowerCamelCase' untuk konstanta
 *   (misal 'kapasitasMax'). Namun, pada kode acuan ini konstanta batas seperti
 *   'KAPASITAS_MAX' tetap memakai UPPER_SNAKE_CASE agar selaras secara visual
 *   dengan baseline C++, sedangkan lima variabel template identitas di 'main()'
 *   ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') memakai lowerCamelCase sesuai kontrak watermarking Aturan 12.
 *
 * JEMBATAN KOMPARASI C++ & TRANSISI KE PBO (ATURAN 13):
 * - Mirip dengan C++, Dart mengizinkan penulisan fungsi top-level 'void main()'
 *   dan fungsi prosedural langsung di luar pembungkus objek (berbeda dari
 *   Java/C# yang mewajibkan struktur pembungkus sejak baris pertama).
 * - Perintah 'stdout.write()' / 'print()' di Dart adalah padanan dari 'cout <<'
 *   di C++, sedangkan 'stdin.readLineSync()' adalah padanan baca baris 'getline(cin, ...)'.
 * - List paralel dan fungsi terpisah di versi ini kelak akan berevolusi menjadi
 *   Properti/Field dan Method pada arsitektur PBO murni di Seri 3a.
 *
 * METODE EVALUASI MISSING CODE (ATURAN 9):
 * - Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
 *   (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
 * - Mahasiswa bertugas melengkapi katalog menjadi 10 item acak beserta satuan,
 *   menambah fitur bisnis lanjutan, dan membuat prosedur pencatatan riwayat
 *   berakhiran NPM masing-masing.
 * ============================================================================
 */

import 'dart:io'; // Pustaka I/O sistem: File, FileMode.append, stdin, stdout, dan exit() (padanan <iostream> + <fstream> C++)

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
// ============================================================================

// Mencetak garis pembatas terminal secara rapi agar tampilan struk dan tabel simetris.
void cetakGarisPemisah(String karakter, int panjang) {
  stdout.write('${karakter * panjang}\n'); // Operator '*' mengulang string sebanyak 'panjang' kali (lebih ringkas dari loop for C++)
}

// Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah Indonesia (contoh: 61500 -> "61.500").
String formatRupiah(int nominal) {
  if (nominal == 0) {
    return '0';
  }
  final bool negatif = nominal < 0;
  final int nilaiAbs = nominal.abs();
  final String digit = nilaiAbs.toString();
  final StringBuffer hasil = StringBuffer();
  int hitung = 0;

  // Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
  for (int i = digit.length - 1; i >= 0; i--) {
    if (hitung > 0 && hitung % 3 == 0) {
      hasil.write('.');
    }
    hasil.write(digit[i]);
    hitung++;
  }
  final String terbalik = hasil.toString().split('').reversed.join();
  return negatif ? '-$terbalik' : terbalik;
}

// Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
void tampilkanHeaderProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  cetakGarisPemisah('=', 80);
  stdout.write('         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ($versiProgram)\n');
  stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n');
  stdout.write('             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n');
  cetakGarisPemisah('-', 80);
  stdout.write('   Pengembang : $namaPengembang\n');
  stdout.write('   Mahasiswa  : $namaMahasiswa\n');
  stdout.write('   NPM        : $npmMahasiswa\n');
  stdout.write('   Kelas      : $kelasMahasiswa\n');
  stdout.write('   Versi      : $versiProgram\n');
  cetakGarisPemisah('=', 80);
}

// Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
void tampilkanFooterProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  stdout.write('\n');
  cetakGarisPemisah('=', 80);
  stdout.write('          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI\n');
  stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n');
  stdout.write('             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n');
  cetakGarisPemisah('-', 80);
  stdout.write('   Pengembang : $namaPengembang\n');
  stdout.write('   Mahasiswa  : $namaMahasiswa\n');
  stdout.write('   NPM        : $npmMahasiswa\n');
  stdout.write('   Kelas      : $kelasMahasiswa\n');
  stdout.write('   Versi      : $versiProgram\n');
  cetakGarisPemisah('=', 80);
}

// Menampilkan tabel katalog etalase aktif dari List paralel di RAM (tanpa kolom satuan sesuai Missing Code).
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
  stdout.write('                     KATALOG ETALASE PRODUK TOKO AKTIF\n');
  cetakGarisPemisah('-', 80);
  // padRight() adalah padanan std::left + std::setw() di C++ agar kolom tabel selalu sejajar rapi.
  stdout.write(
    '${'No'.padRight(5)}'
    '${'Kode'.padRight(7)}'
    '${'Nama Produk'.padRight(34)}'
    '${'Kategori'.padRight(14)}'
    '${'Stok'.padRight(7)}'
    '${'Harga Satuan'.padRight(13)}\n',
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < jumlahMaster; i++) {
    stdout.write(
      '${(i + 1).toString().padRight(5)}'
      '${kode[i].padRight(7)}'
      '${nama[i].padRight(34)}'
      '${kategori[i].padRight(14)}'
      '${stok[i].toString().padRight(7)}'
      'Rp ${formatRupiah(harga[i])}\n',
    );
  }
  cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
// ============================================================================

// Membaca master katalog dari berkas CSV eksternal ke List paralel RAM; mengembalikan -1 jika gagal dibuka.
int muatKatalogDariCSV(
  String namaBerkas,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int kapasitasMaksimal,
) {
  stdout.write('[INFO SISTEM] Membuka berkas master: $namaBerkas ...\n');

  final File berkas = File(namaBerkas); // Representasi path berkas pada disk (padanan ifstream C++)
  if (!berkas.existsSync()) {
    stdout.write("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!\n");
    return -1;
  }

  final List<String> semuaBaris;
  try {
    semuaBaris = berkas.readAsLinesSync(); // Membaca seluruh baris teks berkas sekaligus ke List<String>
  } catch (_) {
    stdout.write("[GALAT FATAL] Berkas '$namaBerkas' tidak ditemukan atau tidak dapat dibuka!\n");
    return -1;
  }

  if (semuaBaris.isEmpty) {
    stdout.write('[PERINGATAN] Berkas master kosong tanpa konten!\n');
    return 0;
  }

  int jumlah = 0;
  // Mulai dari indeks 1 untuk melewati baris header CSV pertama ("kode,nama,kategori,harga,stok").
  for (int i = 1; i < semuaBaris.length && jumlah < kapasitasMaksimal; i++) {
    final String barisBersih = semuaBaris[i].trim();
    if (barisBersih.isEmpty) {
      continue;
    }

    final List<String> kolom = barisBersih.split(',');
    if (kolom.length >= 5) {
      final int? parsedHarga = int.tryParse(kolom[3].trim());
      final int? parsedStok = int.tryParse(kolom[4].trim());
      if (parsedHarga != null && parsedStok != null) {
        kode[jumlah] = kolom[0].trim();
        nama[jumlah] = kolom[1].trim();
        kategori[jumlah] = kolom[2].trim();
        harga[jumlah] = parsedHarga;
        stok[jumlah] = parsedStok;
        jumlah++;
      } else {
        stdout.write('[PERINGATAN] Melewati baris katalog tidak valid: $barisBersih\n');
      }
    }
  }

  stdout.write('[INFO SISTEM] Berhasil memuat $jumlah produk aktif ke dalam memori kerja (RAM).\n');
  return jumlah;
}

// Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE (FileMode.append) ke CSV persisten.
void catatRiwayatTransaksiKeCSV(
  String namaBerkas,
  int noTransaksi,
  String waktu,
  List<String> kodeKeranjang,
  List<String> namaKeranjang,
  List<String> kategoriKeranjang,
  List<int> qtyKeranjang,
  List<int> hargaKeranjang,
  List<int> subtotalKeranjang,
  int jumlahItemKeranjang,
  int totalTagihan,
  int uangBayar,
  int kembalian,
) {
  final File berkas = File(namaBerkas);
  // Cek keberadaan & ukuran > 0 byte agar header 11 kolom hanya ditulis sekali saat berkas baru/kosong.
  final bool berkasSudahAda = berkas.existsSync() && berkas.lengthSync() > 0;

  final StringBuffer isiAppend = StringBuffer();
  if (!berkasSudahAda) {
    isiAppend.write(
      'no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,'
      'harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n',
    );
  }

  // Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
  for (int i = 0; i < jumlahItemKeranjang; i++) {
    isiAppend.write(
      '$noTransaksi,$waktu,${kodeKeranjang[i]},${namaKeranjang[i]},'
      '${kategoriKeranjang[i]},${qtyKeranjang[i]},${hargaKeranjang[i]},'
      '${subtotalKeranjang[i]},$totalTagihan,$uangBayar,$kembalian\n',
    );
  }

  try {
    // Fitur baru 2b20: FileMode.append adalah padanan std::ios::app C++ yang menyambung data ke akhir berkas.
    berkas.writeAsStringSync(isiAppend.toString(), mode: FileMode.append);
  } catch (_) {
    stdout.write("[PERINGATAN SISTEM] Gagal membuka berkas '$namaBerkas' untuk mencatat riwayat!\n");
    return;
  }

  stdout.write(
    "[INFO SISTEM] Riwayat transaksi #$noTransaksi berhasil disimpan permanen ke berkas '$namaBerkas'.\n",
  );
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
// ============================================================================

// Menghitung subtotal harga per baris item belanja.
int hitungSubtotal(int harga, int kuantitas) => harga * kuantitas;

// Menghitung uang kembalian tunai pelanggan.
int hitungKembalian(int totalTagihan, int uangBayar) => uangBayar - totalTagihan;

// Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
String dapatkanWaktuSistem() => '17-11-2026 10:30:00';

// Memastikan nomor menu berada dalam rentang 0 (selesai) sampai jumlahMaster.
bool isPilihanAtauSelesaiValid(int pilihan, int jumlahMaster) =>
    pilihan >= 0 && pilihan <= jumlahMaster;

// Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
bool isKuantitasValid(int kuantitas) => kuantitas > 0;

// Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
bool isStokCukup(int stokTersedia, int kuantitasBeli) => kuantitasBeli <= stokTersedia;

// Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
bool isUangKurang(int totalTagihan, int uangBayar) => uangBayar < totalTagihan;

// Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
bool isKonfirmasiValid(int pilihan) => pilihan == 0 || pilihan == 1;

// Membaca satu baris angka integer secara aman agar input non-angka tidak membuat program crash.
({bool sukses, bool eof, int nilai}) bacaAngkaAman() {
  final String? baris = stdin.readLineSync(); // Padanan getline(cin, ...) + stoi di C++; null berarti EOF
  if (baris == null) {
    return (sukses: false, eof: true, nilai: 0);
  }
  final int? parsed = int.tryParse(baris.trim());
  if (parsed == null) {
    return (sukses: false, eof: false, nilai: 0);
  }
  return (sukses: true, eof: false, nilai: parsed);
}

// Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
bool konfirmasiLanjutSesi() {
  int pilihan = -1;
  do {
    stdout.write('\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ');
    final baca = bacaAngkaAman();
    if (baca.eof) {
      return false;
    }
    pilihan = baca.sukses ? baca.nilai : -1;
    if (!isKonfirmasiValid(pilihan)) {
      stdout.write('[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n');
    }
  } while (!isKonfirmasiValid(pilihan));
  return pilihan == 1;
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
// ============================================================================

// Mengurangi sisa stok master di RAM secara in-place setelah transaksi pembayaran lunas.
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

// Mencetak nota resmi struk belanja ke terminal dengan format kolom presisi 80 karakter.
void cetakStrukBelanja(
  int noPelanggan,
  String waktuTransaksi,
  String kasirBertugas,
  List<String> namaKeranjang,
  List<int> qtyKeranjang,
  List<int> hargaKeranjang,
  List<int> subtotalKeranjang,
  int jumlahItemKeranjang,
  int totalTagihanBersih,
  int uangBayar,
  int uangKembalian,
) {
  stdout.write('\n');
  cetakGarisPemisah('=', 80);
  stdout.write('                          NOTA RESMI STRUK BELANJA\n');
  stdout.write('                            WARUNG MAKMUR JAYA\n');
  stdout.write('              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung\n');
  cetakGarisPemisah('-', 80);
  stdout.write('Waktu Transaksi : $waktuTransaksi WIB\n');
  stdout.write('No. Pelanggan   : #$noPelanggan\n');
  stdout.write('Kasir Bertugas  : $kasirBertugas\n');
  cetakGarisPemisah('-', 80);
  stdout.write('Rincian Belanja:\n');

  for (int i = 0; i < jumlahItemKeranjang; i++) {
    final String barisHarga = '   ${qtyKeranjang[i]} x Rp ${formatRupiah(hargaKeranjang[i])}';
    stdout.write('${i + 1}. ${namaKeranjang[i]}\n');
    stdout.write('${barisHarga.padRight(42)}= Rp ${formatRupiah(subtotalKeranjang[i])}\n');
  }

  cetakGarisPemisah('-', 80);
  stdout.write('${'Total Belanja Kotor'.padRight(42)}: Rp ${formatRupiah(totalTagihanBersih)}\n');
  stdout.write('${'Total Potongan Diskon'.padRight(42)}: Rp 0\n');
  stdout.write('${'TOTAL TAGIHAN BERSIH'.padRight(42)}: Rp ${formatRupiah(totalTagihanBersih)}\n');
  stdout.write('${'Uang Tunai Diterima'.padRight(42)}: Rp ${formatRupiah(uangBayar)}\n');
  stdout.write('${'Uang Kembalian Tunai'.padRight(42)}: Rp ${formatRupiah(uangKembalian)}\n');
  cetakGarisPemisah('=', 80);
  stdout.write('   Terima kasih telah berbelanja di Warung Makmur Jaya!\n');
  stdout.write('   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n');
  cetakGarisPemisah('=', 80);
}

// Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
void cetakLaporanRekapitulasi(
  int totalPelanggan,
  int totalOmset,
  String waktuTutup,
  List<String> kode,
  List<String> nama,
  List<int> stok,
  int jumlahMaster,
  String namaBerkasRiwayat,
) {
  final int rataRata = (totalPelanggan > 0) ? (totalOmset ~/ totalPelanggan) : 0; // Operator '~/' melakukan pembagian bulat seperti int/int di C++

  stdout.write('\n');
  cetakGarisPemisah('=', 80);
  stdout.write('                    LAPORAN REKAPITULASI PENUTUPAN SHIFT\n');
  cetakGarisPemisah('=', 80);
  stdout.write('${'Waktu Penutupan Kasir'.padRight(27)}: $waktuTutup WIB\n');
  stdout.write('${'Total Pelanggan Dilayani'.padRight(27)}: $totalPelanggan Orang\n');
  stdout.write('${'Total Omset Penjualan'.padRight(27)}: Rp ${formatRupiah(totalOmset)}\n');
  stdout.write('${'Rata-rata Transaksi'.padRight(27)}: Rp ${formatRupiah(rataRata)}\n');
  stdout.write('\n');
  cetakGarisPemisah('-', 80);
  stdout.write('                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)\n');
  cetakGarisPemisah('-', 80);
  stdout.write(
    '${'No'.padRight(5)}'
    '${'Kode'.padRight(7)}'
    '${'Nama Produk'.padRight(34)}'
    '${'Sisa Stok'.padRight(11)}'
    '${'Status Gudang'.padRight(23)}\n',
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < jumlahMaster; i++) {
    final String teksStok = '${stok[i]} unit';
    final String statusGudang = (stok[i] <= 10) ? 'Stok Kritis' : 'Stok Aman';
    stdout.write(
      '${(i + 1).toString().padRight(5)}'
      '${kode[i].padRight(7)}'
      '${nama[i].padRight(34)}'
      '${teksStok.padRight(11)}'
      '${statusGudang.padRight(23)}\n',
    );
  }
  cetakGarisPemisah('-', 80);
  stdout.write("Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '$namaBerkasRiwayat'.\n");
  cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
// ============================================================================

// Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
int layaniTransaksiPelanggan(
  int noPelanggan,
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int jumlahMaster,
  String namaBerkasRiwayat,
  String namaKasir,
) {
  stdout.write('\n');
  cetakGarisPemisah('=', 80);
  stdout.write('                SESI TRANSAKSI KASIR - PELANGGAN #$noPelanggan\n');
  cetakGarisPemisah('=', 80);
  tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

  const int KAPASITAS_KERANJANG = 20;
  final List<int> keranjangIndeks = List<int>.filled(KAPASITAS_KERANJANG, 0);
  final List<String> keranjangKode = List<String>.filled(KAPASITAS_KERANJANG, '');
  final List<String> keranjangNama = List<String>.filled(KAPASITAS_KERANJANG, '');
  final List<String> keranjangKategori = List<String>.filled(KAPASITAS_KERANJANG, '');
  final List<int> keranjangQty = List<int>.filled(KAPASITAS_KERANJANG, 0);
  final List<int> keranjangHarga = List<int>.filled(KAPASITAS_KERANJANG, 0);
  final List<int> keranjangSubtotal = List<int>.filled(KAPASITAS_KERANJANG, 0);
  int jumlahItemKeranjang = 0;

  while (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
    stdout.write('\n>>> Masukkan Nomor Produk Pilihan (1-$jumlahMaster, atau 0 untuk Selesai Belanja): ');
    final bacaPilihan = bacaAngkaAman();
    if (bacaPilihan.eof) {
      break;
    }
    final int pilihanNomor = bacaPilihan.sukses ? bacaPilihan.nilai : -1;

    if (!isPilihanAtauSelesaiValid(pilihanNomor, jumlahMaster)) {
      stdout.write('[PERINGATAN] Nomor produk tidak valid! Pilih 1-$jumlahMaster atau 0 untuk selesai.\n');
      continue;
    }

    if (pilihanNomor == 0) {
      if (jumlahItemKeranjang == 0) {
        stdout.write('[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.\n');
        continue;
      }
      break;
    }

    final int idx = pilihanNomor - 1;
    stdout.write('    Nama Barang Dipilih : ${nama[idx]}\n');
    stdout.write('    Harga Satuan        : Rp ${formatRupiah(harga[idx])}\n');
    stdout.write('    Stok Tersedia       : ${stok[idx]} unit\n');

    if (stok[idx] <= 0) {
      stdout.write('[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.\n');
      continue;
    }

    int kuantitasBeli = 0;
    do {
      stdout.write('>>> Masukkan Jumlah Kuantitas Beli: ');
      final bacaQty = bacaAngkaAman();
      if (bacaQty.eof) {
        return 0;
      }
      kuantitasBeli = bacaQty.sukses ? bacaQty.nilai : 0;
      if (!isKuantitasValid(kuantitasBeli)) {
        stdout.write('[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.\n');
      } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
        stdout.write(
          '[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idx]} unit. Silakan ulangi.\n',
        );
      }
    } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

    final int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
    keranjangIndeks[jumlahItemKeranjang] = idx;
    keranjangKode[jumlahItemKeranjang] = kode[idx];
    keranjangNama[jumlahItemKeranjang] = nama[idx];
    keranjangKategori[jumlahItemKeranjang] = kategori[idx];
    keranjangQty[jumlahItemKeranjang] = kuantitasBeli;
    keranjangHarga[jumlahItemKeranjang] = harga[idx];
    keranjangSubtotal[jumlahItemKeranjang] = subtotal;
    jumlahItemKeranjang++;

    stdout.write('    [OK] $kuantitasBeli unit ${nama[idx]} berhasil dimasukkan ke keranjang.\n');
  }

  if (jumlahItemKeranjang == 0) {
    return 0;
  }

  int totalTagihanBersih = 0;
  for (int i = 0; i < jumlahItemKeranjang; i++) {
    totalTagihanBersih += keranjangSubtotal[i];
  }

  stdout.write('\n');
  cetakGarisPemisah('-', 80);
  stdout.write('                    TOTAL TAGIHAN PEMBELIAN: Rp ${formatRupiah(totalTagihanBersih)}\n');
  cetakGarisPemisah('-', 80);

  int uangBayar = 0;
  do {
    stdout.write('>>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ');
    final bacaBayar = bacaAngkaAman();
    if (bacaBayar.eof) {
      return 0;
    }
    uangBayar = bacaBayar.sukses ? bacaBayar.nilai : -1;
    if (isUangKurang(totalTagihanBersih, uangBayar)) {
      final int kekurangan = totalTagihanBersih - uangBayar;
      stdout.write('[PERINGATAN] Uang pembayaran tidak mencukupi!\n');
      stdout.write('Kekurangan Uang : Rp ${formatRupiah(kekurangan)}. Silakan masukkan nominal yang cukup.\n');
    }
  } while (isUangKurang(totalTagihanBersih, uangBayar));

  final int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
  final String waktuTransaksi = dapatkanWaktuSistem();

  // Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
  kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);
  cetakStrukBelanja(
    noPelanggan,
    waktuTransaksi,
    namaKasir,
    keranjangNama,
    keranjangQty,
    keranjangHarga,
    keranjangSubtotal,
    jumlahItemKeranjang,
    totalTagihanBersih,
    uangBayar,
    uangKembalian,
  );
  catatRiwayatTransaksiKeCSV(
    namaBerkasRiwayat,
    noPelanggan,
    waktuTransaksi,
    keranjangKode,
    keranjangNama,
    keranjangKategori,
    keranjangQty,
    keranjangHarga,
    keranjangSubtotal,
    jumlahItemKeranjang,
    totalTagihanBersih,
    uangBayar,
    uangKembalian,
  );

  return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
// ============================================================================

void main() {
  // Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
  const String namaPengembang = 'Rakhmat Dedi G';
  const String namaMahasiswa = 'Budi Santoso';
  const String npmMahasiswa = '22081010099';
  const String kelasMahasiswa = 'IF-26-PBO';
  const String versiProgram = 'Versi 2b20';

  const int KAPASITAS_MAX = 50;
  const String NAMA_BERKAS_KATALOG = 'katalog_master.csv';
  const String NAMA_BERKAS_RIWAYAT = 'riwayat_transaksi.csv';

  final List<String> kode = List<String>.filled(KAPASITAS_MAX, '');
  final List<String> nama = List<String>.filled(KAPASITAS_MAX, '');
  final List<String> kategori = List<String>.filled(KAPASITAS_MAX, '');
  final List<int> harga = List<int>.filled(KAPASITAS_MAX, 0);
  final List<int> stok = List<int>.filled(KAPASITAS_MAX, 0);

  tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

  final int jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_KATALOG, kode, nama, kategori, harga, stok, KAPASITAS_MAX);
  if (jumlahMaster <= 0) {
    stdout.write('[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!\n');
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    exit(1); // Menghentikan proses Dart VM dengan exit code 1 (padanan return 1 di main() C++)
  }

  int totalPelanggan = 0;
  int totalOmset = 0;
  do {
    totalPelanggan++;
    totalOmset += layaniTransaksiPelanggan(
      totalPelanggan, kode, nama, kategori, harga, stok, jumlahMaster, NAMA_BERKAS_RIWAYAT, namaPengembang,
    );
  } while (konfirmasiLanjutSesi());

  cetakLaporanRekapitulasi(
    totalPelanggan, totalOmset, dapatkanWaktuSistem(), kode, nama, stok, jumlahMaster, NAMA_BERKAS_RIWAYAT,
  );
  tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
}

/**
 * ============================================================================
 * CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [main()]
 *       |
 *       v
 *    [tampilkanHeaderProgram()] --> Cetak identitas pengembang & mahasiswa
 *       |
 *       v
 *    [muatKatalogDariCSV("katalog_master.csv", ...)]
 *       |--> Gagal / 0 produk --> Cetak galat -> tampilkanFooterProgram() -> exit(1)
 *       +-- Berhasil (> 0)    --> Muat 4 item ke List paralel RAM
 *       v
 *    [Loop do-while Sesi Kasir Multi-Pelanggan]
 *       |--> [layaniTransaksiPelanggan()]
 *       |       |--> Tampilkan etalase produk dari RAM
 *       |       |--> Loop pilih nomor barang (tolak menu invalid & keranjang kosong)
 *       |       |--> Validasi kuantitas (minimal 1 unit & stok cukup)
 *       |       |--> Hitung total & validasi uang tunai (tolak jika kurang)
 *       |       |--> kurangiStokMaster() -> Update stok di RAM
 *       |       |--> cetakStrukBelanja() -> Tampilkan struk ke terminal
 *       |       +--> catatRiwayatTransaksiKeCSV() -> Append baris ke 'riwayat_transaksi.csv'
 *       |--> Akumulasi totalOmset
 *       +--> konfirmasiLanjutSesi() (1: Ya / 0: Tutup Kasir)
 *       v
 *    [cetakLaporanRekapitulasi()] & [tampilkanFooterProgram()]
 *
 * 2. DEEP-DIVE FITUR BARU VERSI 2b20 (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    - FileMode.append pada berkas.writeAsStringSync():
 *      Pustaka 'dart:io' menyediakan kelas utilitas sistem berkas. Secara default,
 *      'writeAsStringSync(..., mode: FileMode.write)' akan menimpa seluruh isi berkas
 *      (sama seperti default std::ofstream di C++). Dengan mengganti parameter ke
 *      'FileMode.append', OS mengarahkan pointer tulis ke End-of-File (EOF) sehingga
 *      transaksi Pelanggan #1, #2, dan seterusnya tersimpan permanen secara berurutan.
 *    - Deteksi Auto-Header via existsSync() & lengthSync():
 *      Berbeda dengan C++ yang memakai 'ifstream::peek()', di Dart kita cukup
 *      memeriksa 'berkas.existsSync() && berkas.lengthSync() > 0'. Apabila berkas
 *      belum ada atau masih 0 byte, header 11 kolom otomatis disisipkan di awal buffer.
 *    - Sinkronisasi Penulisan Disk (Sync I/O) & EOL '\n':
 *      Metode berakhiran '...Sync()' (writeAsStringSync, readAsLinesSync) berjalan
 *      seketika secara sinkron dan otomatis menutup file handle setelah selesai,
 *      sehingga bebas dari risiko handle terkunci di Windows. Penulisan eksplisit
 *      '\n' menjaga format baris tetap seragam lintas sistem operasi.
 *    - Pembagian Bulat '~/' & exit(1):
 *      Di Dart, operator '/' selalu menghasilkan 'double', sedangkan '~/' (truncating
 *      division) menghasilkan 'int' seperti operator '/' antar integer di C++.
 *      Karena 'void main()' di Dart tidak mengembalikan nilai int, keluar dengan status
 *      error dilakukan memanggil fungsi 'exit(1)' dari 'dart:io'.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Salah Memilih Mode Penulisan (FileMode.write vs FileMode.append):
 *      Menggunakan default 'FileMode.write' akan menghapus riwayat transaksi
 *      pelanggan sebelumnya setiap kali fungsi pencatatan dipanggil.
 *    - Mengganti 'stdout.write()' dengan 'print()' pada Prompt Input:
 *      Fungsi 'print()' di Dart otomatis menambahkan karakter baris baru ('\n')
 *      di akhir teks. Untuk prompt interaktif seperti '>>> Masukkan ...: ',
 *      selalu gunakan 'stdout.write()' agar kursor input tetap sebaris.
 *    - Menggunakan Operator '/' saat Menghitung Rata-rata Integer:
 *      Menulis 'totalOmset / totalPelanggan' pada variabel bertipe 'int' akan memicu
 *      compile error di Dart karena hasilnya bertipe 'double'; wajib gunakan '~/'.
 *    - Mengakses Nilai 'readLineSync()' Tanpa Null-Safety Check:
 *      'stdin.readLineSync()' mengembalikan tipe nullable 'String?'. Memanggil '.trim()'
 *      langsung tanpa memeriksa '== null' akan memicu error kompilasi Null Safety Dart 3.
 * ============================================================================
 */
