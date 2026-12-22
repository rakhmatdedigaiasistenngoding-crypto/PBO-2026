/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a40 (Manajemen Stok Dinamis di RAM, isStokCukup, & Clean Main) - Edisi Dart
 * Bahasa       : Dart (Google Modern Client-Optimized Language)
 * Target UI    : Flutter (Aplikasi Kasir POS Multiplatform: Android, iOS, Desktop, Web)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
 * Versi 2a40 melengkapi arsitektur Clean Main dari Versi 2a30 dengan mekanisme
 * manajemen stok dinamis di memori kerja (RAM) sebelum melangkah ke operasi
 * berkas permanen (Seri 2b) dan paradigma OOP murni (Seri 3a):
 * 1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
 *    Menambahkan list paralel `stokBarang` di memori utama yang nilainya
 *    berkurang secara real-time setelah setiap transaksi dinyatakan lunas.
 * 2. Defensive Stock Guarding via Predikat `isStokCukup(...)`:
 *    Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
 *    sebelum barang diizinkan masuk ke buffer keranjang belanja.
 * 3. Two-Phase Commit via `kurangiStokMaster(...)`:
 *    Validasi stok dilakukan saat pilih barang (check phase), sedangkan mutasi
 *    pengurangan list stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
 * 4. Audit Sisa Stok Akhir Shift:
 *    Prosedur `cetakLaporanRekapitulasi(...)` kini menampilkan sisa stok seluruh
 *    produk master serta menandai item dengan stok kritis (<= 10 unit).
 * 5. Clean Main Architecture (<= 35 Baris):
 *    Fungsi `main()` tetap ringkas sebagai konduktor orkestrasi tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3 & 12):
 * - Panduan resmi Effective Dart dari Google menganjurkan `lowerCamelCase` untuk
 *   nama fungsi, parameter, variabel lokal, dan konstanta (contoh: `isStokCukup`,
 *   `layaniTransaksiPelanggan`). Pada versi ini, konstanta `JUMLAH_MASTER`,
 *   `KAPASITAS_KERANJANG`, dan `BATAS_STOK_KRITIS` tetap memakai `UPPER_SNAKE_CASE`
 *   agar sejajar secara visual dengan acuan C++ (Aturan 13).
 * - Catatan Kompromi Aturan 12 vs 4.3: Lima konstanta template identitas
 *   (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *   mempertahankan gaya `camelCase` agar selaras lintas bahasa dan mudah diisi mahasiswa.
 *
 * JEMBATAN PEMAHAMAN SINTAKS DART VS C++ (ATURAN 13):
 * - Output Terminal: Perintah `print(...)` dan `stdout.write(...)` di Dart adalah
 *   padanan langsung dari `cout <<` di C++.
 * - Pass-by-Reference pada `List<int>`: Berbeda dengan array C++ yang mewariskan pointer
 *   (pointer decay), Dart meneruskan referensi objek `List` secara otomatis ke fungsi
 *   sehingga mutasi `stokMaster[idx] -= ...` langsung mengubah `stokBarang` di RAM!
 * - Pembagian Bulat: Operator `~/` di Dart setara dengan pembagian `int / int` di C++
 *   (menghasilkan `int` murni tanpa pecahan desimal).
 * - Transisi Terminologi PBO: Saat ini `stokBarang` masih berupa variabel prosedural
 *   dan `isStokCukup` berupa fungsi bebas; di Seri 3a kelak, keduanya berevolusi
 *   menjadi Atribut dan Method di dalam cetakan OOP.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program acuan dosen ini sengaja hanya memuat:
 * - 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
 * - Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
 *   tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
 * ============================================================================
 */

import 'dart:io'; // First-Intro: menyediakan stdin, stdout, stderr, dan exit() untuk I/O terminal & status keluar OS

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
// ============================================================================
const String namaPengembang = "Rakhmat Dedi G";
const String namaMahasiswa  = "Budi Santoso";
const String npmMahasiswa   = "22081010099";
const String kelasMahasiswa = "IF-26-PBO";
const String versiProgram   = "Versi 2a40";

// First-Intro: Konstanta ambang batas stok kritis (Safety Stock) untuk audit akhir shift
const int BATAS_STOK_KRITIS = 10;

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/// Prosedur cetakGarisPemisah: mencetak garis pembatas horizontal sepanjang n kolom.
void cetakGarisPemisah(String karakter, int panjang) {
  print(karakter * panjang); // Padanan cout << karakter berulang di C++
}

/// Prosedur tampilkanHeaderProgram: mencetak spanduk toko & identitas Aturan 12.
void tampilkanHeaderProgram() {
  cetakGarisPemisah('=', 80);
  print("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA");
  print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
  print("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
  cetakGarisPemisah('=', 80);
  print("MODUL PEMBELAJARAN : $versiProgram (Manajemen Stok Dinamis di RAM & Clean Main)");
  print("PENGEMBANG BASELINE: $namaPengembang");
  print("IDENTITAS KASIR    : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa");
  print("STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM");
  cetakGarisPemisah('-', 80);
}

/// Prosedur tampilkanFooterProgram: mencetak penutup shift & watermark identitas akhir.
void tampilkanFooterProgram() {
  cetakGarisPemisah('=', 80);
  print("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP");
  print("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!");
  cetakGarisPemisah('=', 80);
  print("Pengembang : $namaPengembang ($versiProgram)");
  print("Mahasiswa  : $namaMahasiswa | NPM: $npmMahasiswa | Kelas: $kelasMahasiswa");
  print("Status     : Shift Kasir Selesai & Database Buffer Dikosongkan");
  cetakGarisPemisah('=', 80);
}

/// Prosedur tampilkanEtalase: menampilkan tabel 6 kolom lengkap dengan sisa stok RAM.
void tampilkanEtalase(
  List<String> kode,
  List<String> nama,
  List<String> kategori,
  List<int> harga,
  List<int> stok,
  int jumlahMaster,
) {
  print("");
  cetakGarisPemisah('-', 80);
  print("                      KATALOG ETALASE PRODUK TOKO AKTIF");
  cetakGarisPemisah('-', 80);
  // padRight/padLeft di Dart setara dengan std::left/std::right + std::setw() di C++
  print(
    "No".padRight(4) +
    "Kode".padRight(9) +
    "Nama Produk".padRight(29) +
    "Kategori".padRight(20) +
    "Stok".padLeft(6) +
    "Harga (Rp)".padLeft(12),
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < jumlahMaster; i++) {
    print(
      "${i + 1}".padRight(4) +
      kode[i].padRight(9) +
      nama[i].padRight(29) +
      kategori[i].padRight(20) +
      "${stok[i]}".padLeft(6) +
      "${harga[i]}".padLeft(12),
    );
  }
  cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
// ============================================================================

/// Fungsi hitungSubtotal: mengembalikan perkalian harga satuan dengan kuantitas beli.
int hitungSubtotal(int harga, int kuantitas) => harga * kuantitas;

/// Fungsi hitungKembalian: mengembalikan selisih uang bayar tunai dengan tagihan.
int hitungKembalian(int totalTagihan, int uangBayar) => uangBayar - totalTagihan;

/// Fungsi dapatkanWaktuSistem: mengembalikan stempel waktu format Indonesia.
String dapatkanWaktuSistem() => "16-11-2026 10:30:00";

/// Prosedur kurangiStokMaster (INTI V2a40: STATE MUTATION DI RAM).
/// List stokMaster dikirim via object reference sehingga pengurangan langsung berefek ke RAM!
void kurangiStokMaster(
  List<int> stokMaster,
  List<int> keranjangIndeks,
  List<int> keranjangQty,
  int jumlahItem,
) {
  for (int i = 0; i < jumlahItem; i++) {
    int idx = keranjangIndeks[i];
    stokMaster[idx] -= keranjangQty[i]; // Mutasi in-place tanpa menyalin list
  }
}

// ============================================================================
// BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
// ============================================================================

/// Fungsi isPilihanValid: mengecek apakah nomor pilihan berada di rentang 1..jumlahMaster.
bool isPilihanValid(int pilihan, int jumlahMaster) =>
    pilihan >= 1 && pilihan <= jumlahMaster;

/// Fungsi isKuantitasValid: mengecek apakah kuantitas beli bernilai positif (> 0).
bool isKuantitasValid(int kuantitas) => kuantitas > 0;

/// Fungsi isStokCukup (FITUR BARU V2a40: OVERSELLING PREVENTION).
/// Memastikan unit yang diminta tidak melampaui sisa stok riil yang tersedia.
bool isStokCukup(int stokTersedia, int kuantitasBeli) =>
    kuantitasBeli <= stokTersedia;

/// Fungsi isUangKurang: mengecek apakah uang bayar masih kurang dari total tagihan.
bool isUangKurang(int totalTagihan, int uangBayar) => uangBayar < totalTagihan;

/// Fungsi isKonfirmasiValid: mengecek apakah opsi biner bernilai 1 (Ya) atau 0 (Tidak).
bool isKonfirmasiValid(int pilihan) => pilihan == 0 || pilihan == 1;

/// Fungsi bacaAngkaAman: membaca angka integer dari stdin secara aman terhadap huruf & EOF.
/// Mengembalikan Dart Record (tanpa Class OOP) agar tetap murni prosedural.
({bool ok, bool isEof, int nilai}) bacaAngkaAman(String prompt) {
  stdout.write(prompt); // First-Intro: stdout.write mencetak prompt tanpa pindah baris (mirip cout tanpa \n)
  String? raw = stdin.readLineSync();
  if (raw == null) {
    return (ok: false, isEof: true, nilai: 0); // Stream EOF terdeteksi, cegah infinite loop
  }
  int? parsed = int.tryParse(raw.trim()); // Padanan aman dari cin >> int di C++
  if (parsed == null) {
    return (ok: false, isEof: false, nilai: -1);
  }
  return (ok: true, isEof: false, nilai: parsed);
}

// ============================================================================
// BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
// ============================================================================

/// Prosedur cetakLaporanRekapitulasi: mencetak omset harian & audit sisa stok RAM.
void cetakLaporanRekapitulasi(
  int totalPelanggan,
  int totalOmset,
  String waktuTutup,
  List<String> kode,
  List<String> nama,
  List<int> stok,
  int jumlahMaster,
) {
  print("");
  cetakGarisPemisah('=', 80);
  print("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR");
  print("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT");
  cetakGarisPemisah('=', 80);
  print("Waktu Penutupan Kasir".padRight(35) + ": $waktuTutup WIB");
  print("Operator Kasir Bertugas".padRight(35) + ": $namaMahasiswa (Kasir Shift Pagi)");
  print("Total Pelanggan Dilayani".padRight(35) + ": $totalPelanggan Orang");
  print("Total Omset Penjualan Bersih".padRight(35) + ": Rp $totalOmset");
  cetakGarisPemisah('-', 80);
  if (totalPelanggan > 0) {
    int rataRata = totalOmset ~/ totalPelanggan; // Operator ~/ adalah integer division (seperti / di C++)
    print("Rata-rata Transaksi / Pelanggan".padRight(35) + ": Rp $rataRata");
  } else {
    print("Rata-rata Transaksi / Pelanggan".padRight(35) + ": Rp 0");
  }
  print("Status Kas Laci Transaksi".padRight(35) + ": BALANCE / COCOK SESUAI SISTEM");
  cetakGarisPemisah('-', 80);
  print("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:");
  for (int i = 0; i < jumlahMaster; i++) {
    String statusKritis = stok[i] <= BATAS_STOK_KRITIS ? " [STATUS: STOK KRITIS!]" : "";
    print("- ${kode[i]}: ${nama[i].padRight(27)}: Sisa ${stok[i]} unit$statusKritis");
  }
  cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
// ============================================================================

/// Fungsi layaniTransaksiPelanggan: mengelola 1 siklus lengkap transaksi konsumen (Two-Phase Commit).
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
  print("                   PELAYANAN TRANSAKSI KONSUMEN #$noPelanggan");
  cetakGarisPemisah('=', 80);

  // Buffer keranjang lokal: dibuat segar untuk setiap pelanggan agar tidak tercampur
  const int KAPASITAS_KERANJANG = 10;
  List<int> keranjangIndeks = [];
  List<int> keranjangQty = [];
  List<int> keranjangSubtotal = [];
  int tambahBarangLagi = 1;

  do {
    tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

    int pilihanNomor = 0;
    int kuantitasBeli = 0;
    int idx = -1;
    int stokTersedia = 0;

    // Pilih barang dengan guarding nomor etalase & cek sisa alokasi stok
    while (true) {
      do {
        final input = bacaAngkaAman("Pilih Nomor Barang (1 - $jumlahMaster): ");
        if (input.isEof) return 0;
        pilihanNomor = input.nilai;
        if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
          print("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.");
        }
      } while (!isPilihanValid(pilihanNomor, jumlahMaster));

      idx = pilihanNomor - 1;
      int qtyDiKeranjang = 0;
      for (int i = 0; i < keranjangIndeks.length; i++) {
        if (keranjangIndeks[i] == idx) {
          qtyDiKeranjang += keranjangQty[i];
        }
      }
      stokTersedia = stok[idx] - qtyDiKeranjang;
      if (stokTersedia <= 0) {
        print("[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.");
        continue;
      }
      break;
    }

    // Input kuantitas dengan double guarding: harus > 0 DAN <= stokTersedia
    while (true) {
      final input = bacaAngkaAman("Masukkan Kuantitas Pembelian (unit > 0): ");
      if (input.isEof) return 0;
      kuantitasBeli = input.nilai;
      if (!isKuantitasValid(kuantitasBeli)) {
        print("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.");
        continue;
      }
      if (!isStokCukup(stokTersedia, kuantitasBeli)) {
        print("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: $stokTersedia unit. Silakan ulangi.");
        continue;
      }
      break;
    }

    // Check Phase selesai: catat ke keranjang lokal (stok master belum dikurangi sebelum lunas!)
    int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
    keranjangIndeks.add(idx);
    keranjangQty.add(kuantitasBeli);
    keranjangSubtotal.add(subtotal);

    print(">> ${nama[idx]} ($kuantitasBeli unit) berhasil ditambahkan ke keranjang.");

    if (keranjangIndeks.length < KAPASITAS_KERANJANG) {
      do {
        final input = bacaAngkaAman("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ");
        if (input.isEof) {
          tambahBarangLagi = 0;
          break;
        }
        tambahBarangLagi = input.nilai;
        if (!isKonfirmasiValid(tambahBarangLagi)) {
          print("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).");
        }
      } while (!isKonfirmasiValid(tambahBarangLagi));
    } else {
      print("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).");
      tambahBarangLagi = 0;
    }
  } while (tambahBarangLagi == 1);

  int totalTagihanBersih = 0;
  for (int st in keranjangSubtotal) {
    totalTagihanBersih += st;
  }

  print("");
  cetakGarisPemisah('-', 80);
  print("TOTAL TAGIHAN BELANJA PELANGGAN #$noPelanggan : Rp $totalTagihanBersih");
  cetakGarisPemisah('-', 80);

  // Proses pembayaran tunai dengan guarding uang kurang
  int uangBayar = 0;
  do {
    final input = bacaAngkaAman("Masukkan Nominal Uang Bayar Tunai (Rp): ");
    if (input.isEof) return 0;
    uangBayar = input.ok ? input.nilai : 0;
    if (isUangKurang(totalTagihanBersih, uangBayar)) {
      int selisihKurang = totalTagihanBersih - uangBayar;
      print("[PERINGATAN] Uang pembayaran kurang sebesar Rp $selisihKurang! Transaksi belum dapat diselesaikan.");
    }
  } while (isUangKurang(totalTagihanBersih, uangBayar));

  // Commit Phase: pembayaran sah & lunas -> mutasi stok master di memori RAM!
  kurangiStokMaster(stok, keranjangIndeks, keranjangQty, keranjangIndeks.length);

  int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
  String waktuTransaksi = dapatkanWaktuSistem();
  String noStruk = "$noPelanggan".padLeft(3, '0'); // Setara setw(3) << setfill('0') di C++

  print("");
  cetakGarisPemisah('=', 80);
  print("                    STRUK BELANJA WARUNG MAKMUR JAYA");
  print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
  print("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
  cetakGarisPemisah('-', 80);
  print("No. Transaksi".padRight(20) + ": TRX-${waktuTransaksi.substring(0, 2)}${waktuTransaksi.substring(3, 5)}-$noStruk");
  print("Waktu Transaksi".padRight(20) + ": $waktuTransaksi WIB");
  print("Kasir Melayani".padRight(20) + ": $namaMahasiswa (Shift Pagi)");
  cetakGarisPemisah('-', 80);
  print(
    "No".padRight(4) +
    "Nama Barang".padRight(38) +
    "Qty".padRight(8) +
    "Harga (Rp)".padRight(14) +
    "Subtotal (Rp)".padLeft(14),
  );
  cetakGarisPemisah('-', 80);

  for (int i = 0; i < keranjangIndeks.length; i++) {
    int idxItem = keranjangIndeks[i];
    print(
      "${i + 1}".padRight(4) +
      nama[idxItem].padRight(38) +
      "${keranjangQty[i]}".padRight(8) +
      "${harga[idxItem]}".padRight(14) +
      "${keranjangSubtotal[i]}".padLeft(14),
    );
  }

  cetakGarisPemisah('-', 80);
  print("TOTAL TAGIHAN BERSIH".padRight(64) + "$totalTagihanBersih".padLeft(14));
  print("UANG BAYAR TUNAI".padRight(64) + "$uangBayar".padLeft(14));
  print("UANG KEMBALIAN".padRight(64) + "$uangKembalian".padLeft(14));
  cetakGarisPemisah('=', 80);
  print("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:");
  print("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).");
  print("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.");
  print("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.");
  cetakGarisPemisah('=', 80);

  return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

void main() {
  try {
    const int JUMLAH_MASTER = 4;
    List<String> kodeBarang     = ["BRG04", "BRG19", "BRG10", "BRG13"];
    List<String> namaBarang     = ["Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g"];
    List<String> kategoriBarang = ["Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji"];
    List<int> hargaBarang       = [28500, 13000, 27000, 3500];
    List<int> stokBarang        = [15, 30, 12, 85]; // List stok dinamis di RAM
    int totalPelangganDilayani = 0, totalOmsetHarian = 0, lanjutSesiKasir = 1;

    tampilkanHeaderProgram();
    do {
      totalPelangganDilayani++;
      totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, JUMLAH_MASTER);
      do {
        final input = bacaAngkaAman("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        if (input.isEof) {
          lanjutSesiKasir = 0;
          break;
        }
        lanjutSesiKasir = input.nilai;
        if (!isKonfirmasiValid(lanjutSesiKasir)) {
          print("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).");
        }
      } while (!isKonfirmasiValid(lanjutSesiKasir));
    } while (lanjutSesiKasir == 1);

    cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, JUMLAH_MASTER);
    tampilkanFooterProgram();
  } catch (e) {
    stderr.writeln("[FATAL] Terjadi kesalahan sistem tak terduga: $e"); // First-Intro: kirim pesan error ke stderr & hentikan OS dengan exit(1)
    exit(1);
  }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          │
 *          ├──> Inisialisasi 4 Produk Master & stokBarang di Memori RAM
 *          ├──> tampilkanHeaderProgram() (Cetak identitas Aturan 12)
 *          │
 *          └──> [PERULANGAN MULTI-SESI KASIR (do-while)]:
 *                    │
 *                    ├──> totalPelangganDilayani++
 *                    ├──> layaniTransaksiPelanggan(..., stokBarang, JUMLAH_MASTER)
 *                    │         ├──> tampilkanEtalase() -> Tampilkan sisa stok real-time
 *                    │         ├──> Validasi pilihan + kuantitas > 0 + isStokCukup()
 *                    │         ├──> Simpan ke buffer keranjang lokal (Check Phase)
 *                    │         ├──> Validasi bayar tunai via isUangKurang()
 *                    │         ├──> kurangiStokMaster() -> Mutasi stok di RAM (Commit Phase)
 *                    │         ├──> Cetak struk & format nomor padLeft(3, '0')
 *                    │         └──> RETURN totalTagihanBersih ke main()
 *                    │
 *                    ├──> totalOmsetHarian += tagihanSesi
 *                    └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
 *          │
 *          ├──> cetakLaporanRekapitulasi(..., stokBarang, ...) -> Audit stok akhir shift
 *          ├──> tampilkanFooterProgram()
 *          └──> [Selesai: exit normal 0 | catch fatal -> stderr + exit(1)]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE DART):
 *    - Pass-by-Value of Object Reference pada `List<int>`:
 *      Di Dart, seluruh `List` adalah objek di heap memori. Saat `stokBarang` dikirim ke
 *      `layaniTransaksiPelanggan()` lalu ke `kurangiStokMaster()`, yang disalin adalah
 *      referensi pointer ke list yang sama. Maka `stokMaster[idx] -= ...` langsung mengubah
 *      isi `stokBarang` di `main()` tanpa butuh keyword `&` atau pointer seperti di C++.
 *    - Dart Record vs Class OOP:
 *      `bacaAngkaAman` mengembalikan Record `({bool ok, bool isEof, int nilai})` yang
 *      diperkenalkan sejak Dart 3.0. Ini jauh lebih ringan untuk multi-return prosedural
 *      dibandingkan membungkusnya ke dalam struktur OOP.
 *    - Two-Phase Commit & Safety Guarding:
 *      Stok master baru dimutasi setelah pembayaran tunai valid agar data RAM tetap sinkron
 *      jika terjadi EOF atau pembatalan sebelum lunas. Selain itu `stderr` + `exit(1)`
 *      menjamin sistem operasi menerima kode gagal non-nol jika terjadi error fatal.
 *    - Perbedaan `padLeft`/`padRight` vs `std::setw` C++:
 *      Di Dart, `padLeft` dan `padRight` mengembalikan String baru tanpa mengubah state
 *      stream global, sehingga aman dari kebocoran format `setfill('0')` seperti di C++.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Membuat Salinan List dengan `List.from(stok)` Sebelum Mutasi:
 *      Jika memanggil `kurangiStokMaster` dengan `List.from(stok)`, yang berkurang hanya
 *      salinan sementara sehingga stok di etalase sesi berikutnya tetap utuh (bug!).
 *    - Lupa Mengecek `raw == null` pada `stdin.readLineSync()`:
 *      Memakai `?? ""` tanpa membedakan EOF (`null`) dapat memicu perulangan tanpa akhir
 *      saat input stream dari file atau pipa pengujian berakhir tiba-tiba.
 *    - Memakai `/` Alih-alih `~/` untuk Rata-Rata Integer:
 *      Di Dart, operator `/` selalu mengembalikan `double`, sehingga `int rataRata = a / b`
 *      akan ditolak oleh analyzer/compiler dengan galat type mismatch.
 */
