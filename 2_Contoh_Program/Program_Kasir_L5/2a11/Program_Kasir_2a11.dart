/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi Dart
 * Bahasa       : Dart (Dart SDK 3.13+)
 * Target UI    : Flutter (Aplikasi Cross-Platform Android, iOS, Web & Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a11:
 * Melanjutkan Versi 2a10 (prosedur 'void' dekoratif tanpa parameter), pada
 * Versi 2a11 kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
 * 1. Prosedur Dinamis 'cetakGarisPemisah([String karakter = '=', int panjang = 65])':
 *    Memakai optional positional parameters agar pemanggil bebas menentukan
 *    simbol dan panjang garis sesuai kebutuhan tabel.
 * 2. Prosedur Berparameter Data 'tampilkanEtalase(...)':
 *    Logika cetak daftar produk dipindah keluar dari 'main()' ke prosedur
 *    mandiri yang menerima List paralel (kode, nama, kategori, harga).
 * 3. Prosedur Header & Footer Berparameter Identitas:
 *    'tampilkanHeaderProgram(...)' dan 'tampilkanFooterProgram(...)' menerima
 *    data identitas pengembang, versi, serta watermark biodata mahasiswa.
 * 4. Arsitektur Multi-Session POS & Clean Main:
 *    Fungsi 'main()' kini jauh lebih rapi karena etalase didelegasikan ke
 *    prosedur terpisah. Cetak nota struk sengaja masih di 'main()' sebagai
 *    baseline pembanding sebelum dipecah mahasiswa.
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (ATURAN 13):
 * - Output Terminal : 'stdout.writeln()' / 'print()' dan 'stdout.write()'
 *   adalah padanan dari 'cout << ... << endl' dan 'cout << ...' di C++.
 * - Input Terminal  : 'stdin.readLineSync()' adalah padanan 'cin >>', namun
 *   membaca satu baris teks utuh (String?) sehingga perlu 'int.tryParse()'.
 * - Array Passing   : Di C++, array yang dikirim ke prosedur mengalami
 *   'array-to-pointer decay' sehingga wajib mengirim 'int jumlahMaster'.
 *   Di Dart, 'List<T>' adalah objek cerdas yang menyimpan '.length' sendiri!
 * - Paradigma       : Sama seperti C++, Dart mengizinkan fungsi 'void main()'
 *   berdiri langsung secara prosedural tanpa harus dibungkus dalam 'class'.
 *
 * NAMING CONVENTIONS (ATURAN 4.3 - EFFECTIVE DART BY GOOGLE):
 * Mengacu pada panduan resmi Google "Effective Dart: Style":
 * 1. Fungsi / Prosedur : 'lowerCamelCase' diawali kata kerja (verb),
 *                        contoh: cetakGarisPemisah(), tampilkanEtalase().
 * 2. Variabel & Const  : 'lowerCamelCase' (unik di Dart! Tidak seperti C++
 *                        yang memakai UPPER_SNAKE_CASE untuk konstanta),
 *                        contoh: jumlahMaster, maxKeranjang, totalTagihanAkhir.
 * 3. Tipe Data / Class : 'UpperCamelCase' (PascalCase), contoh: String, List,
 *                        dan nantinya Class Produk saat masuk seri PBO 3a.
 * 4. Catatan Template Aturan 12: 5 identitas template (namaPengembang,
 *    namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) memakai
 *    'lowerCamelCase' agar seragam lintas 9 bahasa dan selaras Effective Dart.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh program dosen ini murni berupa baseline kasir netral:
 * - Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
 *   BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
 *   BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
 * - Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
 *   dan dilengkapi sendiri oleh mahasiswa.
 * ============================================================================
 */

import 'dart:io'; // Aturan 21: Pustaka I/O standar Dart untuk stdin, stdout, dan exit()

// ============================================================================
// DEKLARASI PROSEDUR BERPARAMETER DOSEN (SUBPROGRAM VOID)
// ============================================================================

/// Prosedur 1: cetakGarisPemisah
/// Mencetak garis pembatas dengan simbol dan panjang kustom.
/// Kurung siku `[...]` di Dart menandakan *optional positional parameters*
/// dengan nilai bawaan (padanan default arguments di C++).
void cetakGarisPemisah([String karakter = '=', int panjang = 65]) {
  // String * int di Dart mengulang karakter sebanyak N kali, praktis banget!
  stdout.writeln(karakter * panjang);
}

/// Prosedur 2: tampilkanHeaderProgram
/// Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
/// Di Dart, tipe `String` bersifat *immutable* (tidak bisa diubah isinya),
/// sehingga aman dilewatkan langsung tanpa perlu `const string&` seperti C++.
void tampilkanHeaderProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  cetakGarisPemisah('=', 75);
  stdout.writeln('             SISTEM KASIR WARUNG MAKMUR JAYA ($versiProgram)');
  stdout.writeln('     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)');
  cetakGarisPemisah('=', 75);
  // Watermark Identitas Template (Aturan 12)
  stdout.writeln('Pengembang : $namaPengembang');
  stdout.writeln('Versi      : $versiProgram');
  stdout.writeln('Kelas      : $kelasMahasiswa');
  stdout.writeln('NPM        : $npmMahasiswa');
  stdout.writeln('Mahasiswa  : $namaMahasiswa');
  stdout.writeln('Status     : Baseline Master V2a11 (Prosedural Menuju PBO)');
  cetakGarisPemisah('-', 75);
  stdout.writeln();
}

/// Prosedur 3: tampilkanEtalase
/// Mencetak daftar inventaris produk 5 kolom dengan menerima 4 List paralel.
/// Komparasi C++: Tidak perlu parameter `int jumlahMaster` karena `kode.length`
/// langsung diketahui oleh objek List di Dart.
void tampilkanEtalase(
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
) {
  stdout.writeln('DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:');
  // padRight/padLeft adalah padanan left/right + setw() dari <iomanip> di C++
  stdout.writeln(
    'No'.padRight(4) +
        'Kode'.padRight(10) +
        'Nama Barang'.padRight(26) +
        'Kategori'.padRight(16) +
        'Harga Satuan'.padLeft(15),
  );
  cetakGarisPemisah('-', 75);

  for (int i = 0; i < kode.length; i++) {
    stdout.writeln(
      '${i + 1}'.padRight(4) +
          kode[i].padRight(10) +
          nama[i].padRight(26) +
          kategori[i].padRight(16) +
          'Rp '.padLeft(8) +
          '${harga[i]}'.padRight(7),
    );
  }

  cetakGarisPemisah('-', 75);
}

/// Prosedur 4: tampilkanFooterProgram
/// Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
void tampilkanFooterProgram(
  String namaPengembang,
  String namaMahasiswa,
  String npmMahasiswa,
  String kelasMahasiswa,
  String versiProgram,
) {
  stdout.writeln();
  cetakGarisPemisah('=', 75);
  stdout.writeln('                  TERIMA KASIH ATAS KUNJUNGAN ANDA');
  stdout.writeln('             Barang yang sudah dibeli tidak dapat ditukar');
  stdout.writeln('            kecuali ada perjanjian retur maksimal 1x24 jam');
  stdout.writeln('                dengan menyertakan struk transaksi sah.');
  cetakGarisPemisah('=', 75);
  stdout.writeln('Pengembang   : $namaPengembang ($versiProgram)');
  stdout.writeln('Mahasiswa    : $namaMahasiswa (NPM: $npmMahasiswa)');
  stdout.writeln('Kelas        : $kelasMahasiswa');
  stdout.writeln('Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan');
  cetakGarisPemisah('=', 75);
}

/// Fungsi Utilitas Input: bacaAngka
/// Membaca angka bulat secara aman dari stdin (padanan bacaAngka di C++).
/// Mengembalikan `null` jika aliran input mencapai EOF agar pemanggil bisa keluar
/// secara rapi dengan `exit(1)`.
int? bacaAngka() {
  while (true) {
    final String? baris = stdin.readLineSync(); // Aturan 21: Baca 1 baris teks (nullable jika EOF)
    if (baris == null) {
      return null;
    }

    final String bersih = baris.trim();
    if (bersih.isEmpty) {
      // Baris kosong dilewati agar perilakunya mirip 'cin >>' di C++
      continue;
    }

    final int? hasil = int.tryParse(bersih); // Aturan 21: Konversi aman tanpa lempar Exception
    if (hasil != null) {
      return hasil;
    }

    stdout.write('[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ');
  }
}

// ============================================================================
// FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
// ============================================================================
void main() {
  // ====================================================================
  // 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
  // ====================================================================
  const String namaPengembang = 'Rakhmat Dedi G';
  const String namaMahasiswa = 'Budi Santoso';
  const String npmMahasiswa = '22081010099';
  const String kelasMahasiswa = 'IF-26-PBO';
  const String versiProgram = 'Versi 2a11';

  // Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
  // 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
  // 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
  // 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
  // 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
  // *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
  const int jumlahMaster = 4;

  final List<String> kodeBarang = <String>['BRG08', 'BRG01', 'BRG18', 'BRG15'];
  final List<String> namaBarang = <String>[
    'Susu Kental Manis',
    'Beras Ramos 5kg',
    'Garam Dapur Beryodium',
    'Pewangi Pakaian Segar',
  ];
  final List<String> kategoriBarang = <String>[
    'Minuman',
    'Sembako',
    'Bumbu Dapur',
    'Perlengkapan',
  ];
  final List<int> hargaBarang = <int>[12500, 75000, 4000, 16000];

  // Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
  const String namaKasir = namaPengembang;
  const String waktuTransaksi = '2026-11-09 10:30:00';

  // Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
  int totalPelangganShift = 0;
  int totalOmsetShift = 0;

  // Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
  tampilkanHeaderProgram(
    namaPengembang,
    namaMahasiswa,
    npmMahasiswa,
    kelasMahasiswa,
    versiProgram,
  );

  // ====================================================================
  // 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
  // ====================================================================
  int lanjutSesi = 0;

  do {
    // Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
    const int maxKeranjang = 10;
    final List<int> keranjangIndexBarang = List<int>.filled(maxKeranjang, 0);
    final List<int> keranjangQty = List<int>.filled(maxKeranjang, 0);
    final List<int> keranjangSubtotal = List<int>.filled(maxKeranjang, 0);
    int jumlahItemKeranjang = 0;

    stdout.writeln('>>> MEMULAI TRANSAKSI PELANGGAN KE-${totalPelangganShift + 1} <<<');
    stdout.writeln('Waktu Sistem : $waktuTransaksi');
    cetakGarisPemisah('-', 75);

    // Panggil Prosedur Berparameter: kirim 4 List paralel ke tampilkanEtalase()
    tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang);

    // Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
    int lanjutBelanja = 1;
    while (lanjutBelanja == 1) {
      if (jumlahItemKeranjang >= maxKeranjang) {
        stdout.writeln(
          '[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal $maxKeranjang item)!',
        );
        break;
      }

      stdout.write('\nPilih Nomor Barang (1 - $jumlahMaster) : ');
      int? inputNomor = bacaAngka();
      if (inputNomor == null) exit(1);
      int nomorPilihan = inputNomor;

      // Menu Guarding: tolak pilihan di luar 1..jumlahMaster
      while (nomorPilihan < 1 || nomorPilihan > jumlahMaster) {
        stdout.write(
          '[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai $jumlahMaster : ',
        );
        inputNomor = bacaAngka();
        if (inputNomor == null) exit(1);
        nomorPilihan = inputNomor;
      }

      final int indexDipilih = nomorPilihan - 1;
      stdout.write('Masukkan Jumlah Kuantitas Beli : ');
      int? inputQty = bacaAngka();
      if (inputQty == null) exit(1);
      int qtyBeli = inputQty;

      // Validasi Kuantitas Positif (>= 1)
      while (qtyBeli <= 0) {
        stdout.write('[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ');
        inputQty = bacaAngka();
        if (inputQty == null) exit(1);
        qtyBeli = inputQty;
      }

      // Simpan entri ke List keranjang
      final int subtotalItem = hargaBarang[indexDipilih] * qtyBeli;
      keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
      keranjangQty[jumlahItemKeranjang] = qtyBeli;
      keranjangSubtotal[jumlahItemKeranjang] = subtotalItem;
      jumlahItemKeranjang++;

      stdout.writeln(
        '-> Berhasil ditambahkan: ${namaBarang[indexDipilih]} ($qtyBeli unit) = Rp $subtotalItem',
      );

      // Konfirmasi tambah item lagi
      stdout.write('Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ');
      int? inputLanjut = bacaAngka();
      if (inputLanjut == null) exit(1);
      lanjutBelanja = inputLanjut;

      while (lanjutBelanja != 1 && lanjutBelanja != 0) {
        stdout.write(
          '[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ',
        );
        inputLanjut = bacaAngka();
        if (inputLanjut == null) exit(1);
        lanjutBelanja = inputLanjut;
      }
    }

    // Kalkulasi Total Belanja & Ringkasan Pembayaran
    int totalBelanjaKotor = 0;
    for (int i = 0; i < jumlahItemKeranjang; i++) {
      totalBelanjaKotor += keranjangSubtotal[i];
    }

    // Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
    const int diskonBelanja = 0;
    final int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

    stdout.writeln();
    cetakGarisPemisah('=', 75);
    stdout.writeln('RINGKASAN PEMBAYARAN KONSUMEN');
    cetakGarisPemisah('-', 75);
    stdout.writeln('${'Total Belanja Kotor'.padRight(28)}: Rp $totalBelanjaKotor');
    stdout.writeln('${'Diskon Belanja'.padRight(28)}: Rp $diskonBelanja');
    stdout.writeln('${'Total Tagihan Akhir'.padRight(28)}: Rp $totalTagihanAkhir');
    cetakGarisPemisah('-', 75);

    // Pembayaran Tunai & Validasi Underpayment
    stdout.write('Masukkan Uang Pembayaran Tunai : Rp ');
    int? inputBayar = bacaAngka();
    if (inputBayar == null) exit(1);
    int uangBayar = inputBayar;

    while (uangBayar < totalTagihanAkhir) {
      final int selisihKurang = totalTagihanAkhir - uangBayar;
      stdout.writeln('[Peringatan]: Uang pembayaran kurang sebesar Rp $selisihKurang!');
      stdout.write('Masukkan kembali uang tunai yang mencukupi : Rp ');
      inputBayar = bacaAngka();
      if (inputBayar == null) exit(1);
      uangBayar = inputBayar;
    }

    final int uangKembalian = uangBayar - totalTagihanAkhir;
    stdout.writeln('Uang Kembalian Konsumen          : Rp $uangKembalian\n');

    // Cetak Nota Struk Belanja (baseline masih di main sebagai pembanding)
    cetakGarisPemisah('=', 75);
    stdout.writeln('                           WARUNG MAKMUR JAYA');
    stdout.writeln('                      NOTA RESMI PENJUALAN RITEL');
    stdout.writeln('Waktu Transaksi : $waktuTransaksi');
    stdout.writeln('Kasir Bertugas  : $namaKasir');
    cetakGarisPemisah('-', 75);
    stdout.writeln(
      'No'.padRight(4) +
          'Nama Barang'.padRight(26) +
          'Qty'.padRight(8) +
          'Harga'.padLeft(14) +
          'Subtotal'.padLeft(18),
    );
    cetakGarisPemisah('-', 75);

    for (int i = 0; i < jumlahItemKeranjang; i++) {
      final int idx = keranjangIndexBarang[i];
      stdout.writeln(
        '${i + 1}'.padRight(4) +
            namaBarang[idx].padRight(26) +
            '${keranjangQty[i]}'.padRight(8) +
            'Rp '.padLeft(7) +
            '${hargaBarang[idx]}'.padRight(7) +
            'Rp '.padLeft(7) +
            '${keranjangSubtotal[i]}'.padRight(11),
      );
    }
    cetakGarisPemisah('-', 75);
    stdout.writeln('${'Total Tagihan Akhir'.padRight(38)}: Rp $totalTagihanAkhir');
    stdout.writeln('${'Uang Pembayaran Tunai'.padRight(38)}: Rp $uangBayar');
    stdout.writeln('${'Uang Kembalian'.padRight(38)}: Rp $uangKembalian');
    cetakGarisPemisah('=', 75);
    stdout.writeln();

    // Akumulasi Statistik Shift Kasir
    totalPelangganShift++;
    totalOmsetShift += totalTagihanAkhir;

    // Konfirmasi Pelanggan Berikutnya
    stdout.write('Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ');
    int? inputSesi = bacaAngka();
    if (inputSesi == null) exit(1);
    lanjutSesi = inputSesi;

    while (lanjutSesi != 1 && lanjutSesi != 0) {
      stdout.write(
        '[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ',
      );
      inputSesi = bacaAngka();
      if (inputSesi == null) exit(1);
      lanjutSesi = inputSesi;
    }
    stdout.writeln();
  } while (lanjutSesi == 1);

  // ====================================================================
  // 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
  // ====================================================================
  cetakGarisPemisah('=', 75);
  stdout.writeln('                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR');
  stdout.writeln('                            WARUNG MAKMUR JAYA');
  stdout.writeln('                       Penanggung Jawab : $namaKasir');
  stdout.writeln('                       Waktu Penutupan  : $waktuTransaksi');
  cetakGarisPemisah('=', 75);
  stdout.writeln('${'Jumlah Pelanggan Dilayani'.padRight(28)}: $totalPelangganShift Transaksi');
  stdout.writeln('${'Total Omset Penjualan'.padRight(28)}: Rp $totalOmsetShift');
  stdout.writeln(
    '${'Status Operasional Kasir'.padRight(28)}: SHIFT SELESAI (KASIR RESMI DITUTUP)',
  );
  cetakGarisPemisah('=', 75);

  // Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
  tampilkanFooterProgram(
    namaPengembang,
    namaMahasiswa,
    npmMahasiswa,
    kelasMahasiswa,
    versiProgram,
  );
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *      -> [Inisialisasi Identitas Aturan 12 & 4 List Paralel Master]
 *      -> [Panggil tampilkanHeaderProgram(...)]
 *      -> [do { Reset Buffer Keranjang -> Panggil tampilkanEtalase(...)
 *               -> Loop Input Item & Menu Guarding -> Kalkulasi Total
 *               -> Validasi Pembayaran Tunai -> Cetak Nota Struk
 *               -> Akumulasi Shift -> Cek lanjutSesi == 1 }]
 *      -> [Cetak Laporan Rekapitulasi Shift Harian]
 *      -> [Panggil tampilkanFooterProgram(...)]
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & MEKANISME MEMORI DART (ATURAN 21):
 *    - 'dart:io' : Pustaka inti Dart untuk aplikasi CLI/Server (bukan browser).
 *      Menyediakan objek global 'stdout' dan 'stdin' serta fungsi 'exit(code)'.
 *      Berbeda dengan 'cout' di C++ yang menyimpan state 'left/right/setfill',
 *      'stdout.writeln()' selalu mencetak teks apa adanya tanpa mengubah state.
 *    - Null Safety ('int?' & 'String?') : Dart 3 menerapkan *Sound Null Safety*.
 *      Fungsi 'stdin.readLineSync()' bertipe 'String?' (bisa null saat EOF),
 *      dan 'int.tryParse()' bertipe 'int?' (null jika input bukan angka).
 *      Compiler Dart memaksa kita mengecek '== null' terlebih dahulu sehingga
 *      bug legendaris NullPointerException bisa dicegah sejak waktu kompilasi!
 *    - List Passing vs Array Decay C++ : Di C++, 'const string kode[]' berubah
 *      menjadi pointer sehingga panjang array hilang dan butuh 'jumlahMaster'.
 *      Di Dart, 'List<String>' dikirim sebagai referensi objek yang memiliki
 *      properti '.length', sehingga prosedur lebih ringkas dan aman.
 *    - 'final' vs 'const' : 'const' di Dart adalah *compile-time constant*
 *      (nilainya sudah pasti sebelum program berjalan), sedangkan 'final' adalah
 *      *run-time constant* (diisi sekali saat runtime lalu tidak bisa di-assign
 *      ulang), cocok untuk hasil perhitungan seperti 'subtotalItem' atau List.
 *
 * 3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
 *    - Saat ini 4 atribut produk masih terpisah menjadi 4 List paralel
 *      (kodeBarang, namaBarang, kategoriBarang, hargaBarang) sehingga
 *      'tampilkanEtalase()' harus menerima 4 argumen terpisah.
 *    - Nantinya di Seri 3a (PBO Murni), data dan perilaku itu digabung ke dalam
 *      blueprint/cetakan objek sehingga 'tampilkanEtalase' cukup menerima daftar objek.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai 'int.parse()' alih-alih 'int.tryParse()': jika user mengetik
 *      huruf, 'int.parse()' melempar FormatException dan program langsung crash!
 *    - Lupa mengecek '== null' dari 'stdin.readLineSync()': menyebabkan error
 *      analisis statis pada Dart SDK 3 dengan Sound Null Safety.
 *    - Memakai 'print()' untuk prompt input: 'print()' selalu menambah newline
 *      di akhir, sehingga kursor input turun ke baris baru. Gunakan 'stdout.write()'
 *      agar prompt sejajar satu baris seperti 'cout <<' tanpa 'endl' di C++.
 * ============================================================================
 */
