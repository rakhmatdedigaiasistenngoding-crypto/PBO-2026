/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : C++ (Acuan Dasar / Baseline Reference & Scaffolding)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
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
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES - ATURAN 4.3):
 * - Fungsi predikat boolean: camelCase diawali kata tanya (isPilihanValid,
 *   isKuantitasValid, isUangKurang, isKonfirmasiValid).
 * - Prosedur & fungsi komputasi: camelCase diawali kata kerja (hitungSubtotal,
 *   layaniTransaksiPelanggan, cetakLaporanRekapitulasi).
 * - Konstanta umum: UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER, MAX_KERANJANG).
 * - Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 *   Secara konvensi C++ Core Guidelines (Aturan 4.3), konstanta global lazim
 *   memakai UPPER_SNAKE_CASE. Namun khusus lima identitas wajib Aturan 12
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram),
 *   penamaan sengaja dipertahankan dalam camelCase sesuai kontrak template
 *   akademik lintas 9 bahasa agar seragam saat verifikasi identitas.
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

#include <iostream> // Aliran input/output terminal standar (cin, cout, endl)
#include <string>   // Tipe data teks modern std::string & fungsi to_string()
#include <iomanip>  // Manipulator format tabel (setw, left, right, setfill)
#include <limits>   // Baru di-highlight: batas tipe numerik (numeric_limits) untuk buang buffer cin secara aman

using namespace std;

// ============================================================================
// IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
// ============================================================================
// Catatan: Pakai camelCase sesuai kontrak Aturan 12 (kompromi dari UPPER_SNAKE_CASE Aturan 4.3)
const string namaPengembang = "Rakhmat Dedi G";
const string namaMahasiswa  = "Budi Santoso";
const string npmMahasiswa   = "22081010099";
const string kelasMahasiswa = "IF-26-PBO";
const string versiProgram   = "Versi 2a30";

// ============================================================================
// SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN ('void')
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis horizontal dengan karakter dan panjang fleksibel.
 */
void cetakGarisPemisah(char karakter = '=', int panjang = 74) {
    // Gunakan setfill sementara lalu langsung pulihkan ke spasi (' ') agar tidak bocor ke cout berikutnya
    cout << setfill(karakter) << setw(panjang) << "" << setfill(' ') << endl;
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
 */
void tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 74);
    cout << "             SISTEM KASIR WARUNG MAKMUR JAYA (" << versiProgram << ")" << endl;
    cout << "     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture" << endl;
    cetakGarisPemisah('=', 74);
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Mahasiswa  : " << namaMahasiswa << " (NPM: " << npmMahasiswa << ")" << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "Status     : Baseline Reference " << versiProgram << " (Prosedural Modular)" << endl;
    cetakGarisPemisah('-', 74);
    cout << endl;
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12.
 */
void tampilkanFooterProgram() {
    cout << endl;
    cetakGarisPemisah('=', 74);
    cout << "                    STATUS SESI KASIR TELAH DITUTUP" << endl;
    cetakGarisPemisah('=', 74);
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Mahasiswa  : " << namaMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "Versi      : " << versiProgram << " - Sesi Shift Kasir Berakhir dengan Aman" << endl;
    cetakGarisPemisah('=', 74);
}

/**
 * Prosedur 4: tampilkanEtalase
 * Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi.
 * Parameter array memakai 'const' agar fungsi ini dijamin read-only (aman tidak mengubah data master).
 */
void tampilkanEtalase(const string kode[], const string nama[], const string kategori[], const int harga[], int jumlahMaster) {
    cout << "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:" << endl;
    cetakGarisPemisah('-', 83);
    cout << left << setfill(' ')
         << setw(4)  << "No"
         << setw(8)  << "Kode"
         << setw(35) << "Nama Barang"
         << setw(21) << "Kategori"
         << right << setw(15) << "Harga Satuan" << endl;
    cetakGarisPemisah('-', 83);

    for (int i = 0; i < jumlahMaster; i++) {
        cout << left << setfill(' ')
             << setw(4)  << (i + 1)
             << setw(8)  << kode[i]
             << setw(35) << nama[i]
             << setw(21) << kategori[i]
             << right << setw(15) << ("Rp " + to_string(harga[i])) << endl;
    }
    // Wajib pulihkan alignment ke 'left' dan fill ke spasi agar state I/O tidak bocor antar sesi
    cout << left << setfill(' ');
    cetakGarisPemisah('-', 83);
    cout << endl;
}

/**
 * Prosedur 5: cetakStrukBelanja
 * Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas.
 */
void cetakStrukBelanja(const string nama[], const int harga[],
                       const int keranjangIndex[], const int keranjangQty[], const int keranjangSubtotal[],
                       int jumlahItem, int totalTagihan, int uangBayar, int uangKembalian, const string& waktuTransaksi) {
    cout << endl;
    cetakGarisPemisah('-', 74);
    cout << "                            WARUNG MAKMUR JAYA" << endl;
    cout << "      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung" << endl;
    cout << "                   (Seputaran Kampus Teknokrat Indonesia)" << endl;
    cetakGarisPemisah('-', 74);
    cout << "Waktu Transaksi : " << waktuTransaksi << endl;
    cout << "Kasir Bertugas  : " << namaMahasiswa << " (" << npmMahasiswa << ")" << endl;
    cetakGarisPemisah('-', 74);
    cout << left << setfill(' ')
         << setw(4)  << "No."
         << setw(35) << "Nama Barang"
         << right << setw(14) << "Harga Satuan"
         << right << setw(6)  << "Qty"
         << right << setw(15) << "Subtotal" << endl;
    cetakGarisPemisah('-', 74);

    for (int i = 0; i < jumlahItem; i++) {
        int idx = keranjangIndex[i];
        cout << left << setfill(' ')
             << setw(4)  << (to_string(i + 1) + ".")
             << setw(35) << nama[idx]
             << right << setw(14) << ("Rp " + to_string(harga[idx]))
             << right << setw(6)  << keranjangQty[i]
             << right << setw(15) << ("Rp " + to_string(keranjangSubtotal[i])) << endl;
    }
    // Pulihkan state stream sebelum mencetak ringkasan angka
    cout << left << setfill(' ');
    cetakGarisPemisah('-', 74);
    cout << setw(48) << "Total Belanja Kotor"  << ": Rp " << totalTagihan << endl;
    cout << setw(48) << "TOTAL TAGIHAN BERSIH" << ": Rp " << totalTagihan << endl;
    cetakGarisPemisah('-', 74);
    cout << setw(48) << "Uang Tunai Diterima"  << ": Rp " << uangBayar << endl;
    cout << setw(48) << "Uang Kembalian"       << ": Rp " << uangKembalian << endl;
    cetakGarisPemisah('=', 74);
    cout << "              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA" << endl;
    cout << "      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)" << endl;
    cetakGarisPemisah('-', 74);
    cout << "INFORMASI & KEBIJAKAN TOKO:" << endl;
    cout << "1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli)." << endl;
    cout << "2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya." << endl;
    cetakGarisPemisah('=', 74);
    cout << endl;
}

/**
 * Prosedur 6: cetakLaporanRekapitulasi
 * Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari.
 */
void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, const string& waktuTutup) {
    cetakGarisPemisah('=', 74);
    cout << "               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR" << endl;
    cetakGarisPemisah('=', 74);
    cout << "Waktu Penutupan Shift       : " << waktuTutup << endl;
    cout << "Kasir Bertugas              : " << namaMahasiswa << " (NPM: " << npmMahasiswa << ")" << endl;
    cout << "Jumlah Pelanggan Dilayani   : " << totalPelanggan << " Orang" << endl;
    cout << "Total Omset Penjualan Bersih: Rp " << totalOmset << endl;
    cetakGarisPemisah('=', 74);
}

// ============================================================================
// SUBPROGRAM FUNGSI KALKULASI & UTILITAS ('return value')
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal
 * Menghitung subtotal per item belanja (harga satuan x kuantitas).
 */
int hitungSubtotal(int harga, int kuantitas) {
    return harga * kuantitas;
}

/**
 * Fungsi 2: hitungKembalian
 * Menghitung uang kembalian pelanggan (uang bayar - total tagihan).
 */
int hitungKembalian(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Menyediakan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
string dapatkanWaktuSistem() {
    return "16-11-2026 10:30:00";
}

// ============================================================================
// SUBPROGRAM FUNGSI VALIDASI PREDIKAT ('bool')
// ============================================================================

/**
 * Fungsi Predikat 1: isPilihanValid
 * Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
 */
bool isPilihanValid(int pilihan, int jumlahMaster) {
    return (pilihan >= 1 && pilihan <= jumlahMaster);
}

/**
 * Fungsi Predikat 2: isKuantitasValid
 * Memastikan kuantitas barang bernilai positif (> 0).
 */
bool isKuantitasValid(int kuantitas) {
    return (kuantitas > 0);
}

/**
 * Fungsi Predikat 3: isUangKurang
 * Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
 */
bool isUangKurang(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

/**
 * Fungsi Predikat 4: isKonfirmasiValid
 * Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
 */
bool isKonfirmasiValid(int konfirmasi) {
    return (konfirmasi == 1 || konfirmasi == 0);
}

// ============================================================================
// HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
// ============================================================================

/**
 * Helper: bacaKonfirmasi
 * Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap input huruf atau EOF.
 */
int bacaKonfirmasi(const string& prompt, const string& pesanError) {
    int konfirmasi = 0;
    while (true) {
        cout << prompt;
        if (cin >> konfirmasi && isKonfirmasiValid(konfirmasi)) {
            cout << endl;
            return konfirmasi;
        }
        // Jika stream mencapai End-Of-File (stdin habis), hentikan loop dengan nilai 0 agar program tidak hang
        if (cin.eof()) {
            cout << endl;
            return 0;
        }
        cout << pesanError << endl;
        cin.clear();
        cin.ignore(numeric_limits<streamsize>::max(), '\n');
    }
}

// ============================================================================
// FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
// ============================================================================

/**
 * Fungsi Orkestrasi: layaniTransaksiPelanggan
 * Mengelola seluruh alur belanja 1 pelanggan secara mandiri dan terisolasi,
 * lalu mengembalikan (return) nominal tagihan bersih ke main() untuk diakumulasi.
 */
int layaniTransaksiPelanggan(int nomorPelanggan, const string kode[], const string nama[],
                             const string kategori[], const int harga[], int jumlahMaster) {
    // Buffer keranjang lokal: otomatis segar/bersih setiap kali fungsi sesi ini dipanggil
    const int MAX_KERANJANG = 50;
    int keranjangIndex[MAX_KERANJANG];
    int keranjangQty[MAX_KERANJANG];
    int keranjangSubtotal[MAX_KERANJANG];
    int jumlahItem = 0;

    string waktuTransaksi = dapatkanWaktuSistem();
    cout << ">>> MEMULAI TRANSAKSI PELANGGAN KE-" << nomorPelanggan << " <<<" << endl;
    cout << "Waktu Sistem : " << waktuTransaksi << endl;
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
            cout << "Pilih Nomor Barang (1 - " << jumlahMaster << ") : ";
            if (cin >> pilihanNomor && isPilihanValid(pilihanNomor, jumlahMaster)) {
                break;
            }
            if (cin.eof()) {
                return 0;
            }
            cout << ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " << jumlahMaster << "." << endl;
            cin.clear();
            cin.ignore(numeric_limits<streamsize>::max(), '\n');
        }

        // 2. Validasi kuantitas beli via fungsi predikat isKuantitasValid
        while (true) {
            cout << "Masukkan Jumlah Kuantitas Beli : ";
            if (cin >> kuantitasBeli && isKuantitasValid(kuantitasBeli)) {
                break;
            }
            if (cin.eof()) {
                return 0;
            }
            cout << ">> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!" << endl;
            cin.clear();
            cin.ignore(numeric_limits<streamsize>::max(), '\n');
        }

        // 3. Hitung subtotal item dan simpan ke keranjang jika kapasitas belum penuh
        int idx = pilihanNomor - 1;
        int subtotalItem = hitungSubtotal(harga[idx], kuantitasBeli);
        if (jumlahItem < MAX_KERANJANG) {
            keranjangIndex[jumlahItem]    = idx;
            keranjangQty[jumlahItem]      = kuantitasBeli;
            keranjangSubtotal[jumlahItem] = subtotalItem;
            jumlahItem++;
        }

        cout << ">> Item berhasil ditambahkan: " << kuantitasBeli << " x Rp "
             << harga[idx] << " = Rp " << subtotalItem << endl << endl;

        tambahBarangLagi = bacaKonfirmasi(
            "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
            ">> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai."
        );
    }

    // Hitung total belanja kotor (pada baseline dosen belum ada potongan diskon)
    int totalBelanjaKotor = 0;
    for (int i = 0; i < jumlahItem; i++) {
        totalBelanjaKotor += keranjangSubtotal[i];
    }
    int totalTagihanBersih = totalBelanjaKotor;

    cout << "Total Belanja Kotor                             : Rp " << totalBelanjaKotor << endl;
    cout << "TOTAL TAGIHAN BERSIH                            : Rp " << totalTagihanBersih << endl;
    cetakGarisPemisah('-', 74);

    // Loop validasi uang pembayaran via fungsi predikat isUangKurang
    int uangPembayaran = 0;
    while (true) {
        cout << "Masukkan Uang Tunai Pembayaran (Rp) : ";
        if (cin >> uangPembayaran) {
            if (!isUangKurang(totalTagihanBersih, uangPembayaran)) {
                break;
            }
            int selisihKurang = totalTagihanBersih - uangPembayaran;
            cout << ">> [PERINGATAN]: Uang pembayaran kurang Rp " << selisihKurang << "! Silakan bayar ulang." << endl;
        } else {
            if (cin.eof()) {
                return 0;
            }
            cout << ">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!" << endl;
            cin.clear();
            cin.ignore(numeric_limits<streamsize>::max(), '\n');
        }
    }

    int uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);
    cetakStrukBelanja(nama, harga, keranjangIndex, keranjangQty, keranjangSubtotal,
                      jumlahItem, totalTagihanBersih, uangPembayaran, uangKembalian, waktuTransaksi);

    // Kembalikan nominal tagihan bersih sesi ini ke main() untuk diakumulasi ke omset harian
    return totalTagihanBersih;
}

// ============================================================================
// FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
// ============================================================================

int main() {
    // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
    const int JUMLAH_MASTER = 4;
    string kodeBarang[JUMLAH_MASTER]     = {"BRG09", "BRG12", "BRG01", "BRG16"};
    string namaBarang[JUMLAH_MASTER]     = {"Kopi Bubuk Robusta Lampung 250 g", "Mie Instan Goreng Spesial 85 g", "Beras Ramos Pandan Wangi 5 kg", "Pasta Gigi Herbal"};
    string kategoriBarang[JUMLAH_MASTER] = {"Minuman", "Makanan Cepat Saji", "Sembako", "Perlengkapan Rumah"};
    int hargaBarang[JUMLAH_MASTER]       = {22500, 3500, 72500, 12500};
    int totalPelanggan = 0, totalOmset = 0, lanjutKasir = 1;

    // 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan
    tampilkanHeaderProgram();
    do {
        totalPelanggan++;
        totalOmset += layaniTransaksiPelanggan(totalPelanggan, kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);
        lanjutKasir = bacaKonfirmasi("[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
                                     ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.");
    } while (!cin.eof() && isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);

    // 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem());
    tampilkanFooterProgram();
    return 0;
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() hanya memegang inisialisasi 4 data master produk dan akumulator harian.
   - tampilkanHeaderProgram() mencetak identitas pengembang, mahasiswa, dan kelas.
   - Perulangan do-while menjalankan orkestrasi multi-pelanggan: setiap iterasi
     menaikkan penghitung pelanggan dan memanggil layaniTransaksiPelanggan().
   - Di dalam layaniTransaksiPelanggan(), program membuat buffer keranjang lokal
     baru, memanggil tampilkanEtalase(), memvalidasi input menu/qty/bayar dengan
     fungsi predikat boolean, mencetak nota via cetakStrukBelanja(), lalu
     mengembalikan total tagihan bersih ke main().
   - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasi() dan
     tampilkanFooterProgram() menutup shift secara rapi.

2. CATATAN TEKNIS & ARSITEKTUR (DEEP-DIVE):
   - Clean Main Architecture & Separation of Concerns (SoC):
     Fungsi main() dijaga tetap ramping (<= 35 baris) agar bertindak murni
     sebagai konduktor alur bisnis, bukan tempat menumpuk detail teknis input.
   - Pengamanan Input Non-Numerik & EOF (<limits> + cin.eof()):
     Memakai numeric_limits<streamsize>::max() untuk membuang seluruh karakter
     sisa pada buffer input saat user mengetik huruf. Pengecekan cin.eof() wajib
     dilakukan sebelum cin.clear() agar program tidak terjebak infinite loop
     saat dijalankan lewat skrip otomatis yang menutup aliran stdin (EOF).
   - Kebersihan State Stream I/O (std::setfill(' ') & std::left):
     Manipulator seperti setw(), right, dan setfill() bersifat persisten atau
     memengaruhi keluaran berikutnya. Pemulihan eksplisit ke left dan setfill(' ')
     mencegah format kanan/karakter garis bocor antar tabel dan antar sesi.
   - Parameter Array Read-Only (const T[]):
     Memberikan kata kunci const pada parameter array di tampilkanEtalase() dan
     layaniTransaksiPelanggan() mencegah modifikasi tak disengaja atas katalog.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menulis ulang loop input barang dan cetak struk langsung di main(),
     sehingga melanggar batas Clean Main Architecture (<= 35 baris).
   - Memanggil cin.clear() + cin.ignore() tanpa mengecek cin.eof(), yang memicu
     infinite loop ketika stream input berakhir (EOF).
   - Lupa mengembalikan std::left atau std::setfill(' ') setelah mencetak angka
     rata kanan, menyebabkan kolom teks di sesi berikutnya berantakan.
   - Mendeklarasikan variabel global untuk keranjang belanja sehingga sisa item
     pelanggan sebelumnya terbawa ke pelanggan berikutnya (state leakage).
*/
