/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a40 (Manajemen Stok Dinamis di RAM, isStokCukup, & Clean Main) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
 * Versi 2a40 melengkapi arsitektur Clean Main dari Versi 2a30 dengan mekanisme
 * manajemen stok dinamis di memori kerja (RAM) sebelum melangkah ke operasi
 * berkas permanen (Seri 2b) dan paradigma OOP murni (Seri 3a):
 * 1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
 *    Menambahkan array paralel `stokBarang[]` di memori utama yang nilainya
 *    berkurang secara real-time setelah setiap transaksi dinyatakan lunas.
 * 2. Defensive Stock Guarding via Predikat `isStokCukup(...)`:
 *    Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
 *    sebelum barang diizinkan masuk ke buffer keranjang belanja.
 * 3. Two-Phase Commit via `kurangiStokMaster(...)`:
 *    Validasi stok dilakukan saat pilih barang (check phase), sedangkan mutasi
 *    pengurangan array stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
 * 4. Audit Sisa Stok Akhir Shift:
 *    Prosedur `cetakLaporanRekapitulasi(...)` kini menampilkan sisa stok seluruh
 *    produk master serta menandai item dengan stok kritis (<= 10 unit).
 * 5. Clean Main Architecture (<= 35 Baris):
 *    Fungsi `main()` tetap ringkas sebagai konduktor orkestrasi tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3 & 12):
 * - Standar ISO C++ / Google C++ Guide menganjurkan `camelCase` untuk nama fungsi
 *   dan variabel lokal (contoh: `isStokCukup`, `layaniTransaksiPelanggan`), serta
 *   `UPPER_SNAKE_CASE` untuk konstanta (contoh: `JUMLAH_MASTER`, `BATAS_STOK_KRITIS`).
 * - Catatan Kompromi Aturan 12 vs 4.3: Lima konstanta template identitas
 *   (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *   sengaja mempertahankan gaya `camelCase` agar selaras dengan template lintas
 *   bahasa pada Aturan 12 sehingga mudah dikenali dan diisi oleh mahasiswa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program acuan dosen ini sengaja hanya memuat:
 * - 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
 * - Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
 *   tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
 * ============================================================================
 */

#include <iostream>  // Pustaka I/O standar C++ untuk cin dan cout
#include <iomanip>   // Manipulator format tabel (setw, left, right, setfill)
#include <limits>    // First-Intro: menyediakan numeric_limits<streamsize>::max() untuk bersihkan buffer cin
#include <string>    // Pustaka tipe data string modern C++

using namespace std;

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
// ============================================================================
const string namaPengembang = "Rakhmat Dedi G";
const string namaMahasiswa  = "Budi Santoso";
const string npmMahasiswa   = "22081010099";
const string kelasMahasiswa = "IF-26-PBO";
const string versiProgram   = "Versi 2a40";

// Konstanta batas ambang stok kritis untuk audit akhir shift (Safety Stock)
const int BATAS_STOK_KRITIS = 10;

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/**
 * Prosedur cetakGarisPemisah
 * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
 */
void cetakGarisPemisah(char karakter, int panjang) {
    for (int i = 0; i < panjang; i++) {
        cout << karakter;
    }
    cout << "\n";
}

/**
 * Prosedur tampilkanHeaderProgram
 * Menampilkan spanduk toko dan identitas lengkap (Aturan 12) di awal sesi.
 */
void tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80);
    cout << "           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA\n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    cout << "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah('=', 80);
    cout << "MODUL PEMBELAJARAN : " << versiProgram << " (Manajemen Stok Dinamis di RAM & Clean Main)\n";
    cout << "PENGEMBANG BASELINE: " << namaPengembang << "\n";
    cout << "IDENTITAS KASIR    : " << namaMahasiswa << " | NPM: " << npmMahasiswa << " | Kelas: " << kelasMahasiswa << "\n";
    cout << "STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM\n";
    cetakGarisPemisah('-', 80);
}

/**
 * Prosedur tampilkanFooterProgram
 * Menampilkan penutup shift operasional dan watermark identitas di akhir layar.
 */
void tampilkanFooterProgram() {
    cetakGarisPemisah('=', 80);
    cout << "           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP\n";
    cout << "      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!\n";
    cetakGarisPemisah('=', 80);
    cout << "Pengembang : " << namaPengembang << " (" << versiProgram << ")\n";
    cout << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa << " | Kelas: " << kelasMahasiswa << "\n";
    cout << "Status     : Shift Kasir Selesai & Database Buffer Dikosongkan\n";
    cetakGarisPemisah('=', 80);
}

/**
 * Prosedur tampilkanEtalase
 * Menampilkan katalog master produk dalam tabel 6 kolom lengkap dengan sisa stok RAM.
 * Menggunakan 'const' agar fungsi ini dijamin hanya membaca data tanpa mengubahnya.
 */
void tampilkanEtalase(const string kode[], const string nama[], const string kategori[], const int harga[], const int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "                      KATALOG ETALASE PRODUK TOKO AKTIF\n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(4)  << "No"
         << setw(9)  << "Kode"
         << setw(29) << "Nama Produk"
         << setw(20) << "Kategori"
         << right << setw(6) << "Stok"
         << setw(12) << "Harga (Rp)" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahMaster; i++) {
        cout << left << setw(4)  << (i + 1)
             << setw(9)  << kode[i]
             << setw(29) << nama[i]
             << setw(20) << kategori[i]
             << right << setw(6) << stok[i]
             << setw(12) << harga[i] << "\n";
    }
    cout << left; // Pulihkan perataan kiri agar state stream tidak bocor ke blok berikutnya
    cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
// ============================================================================

/**
 * Fungsi hitungSubtotal
 * Mengembalikan hasil perkalian harga satuan dengan kuantitas beli.
 */
int hitungSubtotal(int harga, int kuantitas) {
    return harga * kuantitas;
}

/**
 * Fungsi hitungKembalian
 * Mengembalikan selisih uang bayar tunai dengan total tagihan belanja.
 */
int hitungKembalian(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi dapatkanWaktuSistem
 * Mengembalikan stempel waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
string dapatkanWaktuSistem() {
    return "16-11-2026 10:30:00";
}

/**
 * Prosedur kurangiStokMaster (INTI MODUL V2a40: STATE MUTATION DI RAM)
 * Array stokMaster[] TIDAK memakai 'const' karena C++ meneruskan pointer alamat memori
 * array asli (pass-by-reference), sehingga pengurangan stok langsung berefek ke RAM!
 */
void kurangiStokMaster(int stokMaster[], const int keranjangIndeks[], const int keranjangQty[], int jumlahItem) {
    for (int i = 0; i < jumlahItem; i++) {
        int idx = keranjangIndeks[i];
        stokMaster[idx] -= keranjangQty[i];
    }
}

// ============================================================================
// BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
// ============================================================================

/**
 * Fungsi isPilihanValid
 * Mengecek apakah nomor pilihan produk berada pada rentang etalase (1..jumlahMaster).
 */
bool isPilihanValid(int pilihan, int jumlahMaster) {
    return (pilihan >= 1 && pilihan <= jumlahMaster);
}

/**
 * Fungsi isKuantitasValid
 * Mengecek apakah kuantitas beli bernilai bilangan bulat positif (> 0).
 */
bool isKuantitasValid(int kuantitas) {
    return (kuantitas > 0);
}

/**
 * Fungsi isStokCukup (FITUR BARU V2a40: OVERSELLING PREVENTION)
 * Mengecek apakah jumlah unit yang diminta tidak melebihi stok riil yang tersedia.
 */
bool isStokCukup(int stokTersedia, int kuantitasBeli) {
    return (kuantitasBeli <= stokTersedia);
}

/**
 * Fungsi isUangKurang
 * Mengecek apakah uang tunai pembayaran konsumen masih lebih kecil dari tagihan.
 */
bool isUangKurang(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

/**
 * Fungsi isKonfirmasiValid
 * Mengecek apakah masukan opsi biner bernilai 1 (Ya) atau 0 (Tidak / Tutup).
 */
bool isKonfirmasiValid(int pilihan) {
    return (pilihan == 0 || pilihan == 1);
}

/**
 * Fungsi bacaAngkaAman
 * Menjaga input 'cin >>' agar kebal terhadap huruf (non-numerik) maupun akhir stream (EOF).
 * Jika user mengetik huruf, buffer dibersihkan via numeric_limits tanpa infinite loop.
 */
bool bacaAngkaAman(int& hasil, bool& isEof) {
    isEof = false;
    if (cin >> hasil) {
        return true;
    }
    if (cin.eof()) {
        isEof = true;
        return false;
    }
    cin.clear();
    cin.ignore(numeric_limits<streamsize>::max(), '\n');
    hasil = -1;
    return false;
}

// ============================================================================
// BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
// ============================================================================

/**
 * Prosedur cetakLaporanRekapitulasi
 * Mencetak omset harian, rata-rata transaksi, dan audit sisa stok seluruh produk di RAM.
 */
void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuTutup,
                              const string kode[], const string nama[], const int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR\n";
    cout << "       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT\n";
    cetakGarisPemisah('=', 80);
    cout << left << setw(35) << "Waktu Penutupan Kasir"      << ": " << waktuTutup << " WIB\n";
    cout << left << setw(35) << "Operator Kasir Bertugas"      << ": " << namaMahasiswa << " (Kasir Shift Pagi)\n";
    cout << left << setw(35) << "Total Pelanggan Dilayani"     << ": " << totalPelanggan << " Orang\n";
    cout << left << setw(35) << "Total Omset Penjualan Bersih" << ": Rp " << totalOmset << "\n";
    cetakGarisPemisah('-', 80);
    if (totalPelanggan > 0) {
        int rataRata = totalOmset / totalPelanggan;
        cout << left << setw(35) << "Rata-rata Transaksi / Pelanggan" << ": Rp " << rataRata << "\n";
    } else {
        cout << left << setw(35) << "Rata-rata Transaksi / Pelanggan" << ": Rp 0\n";
    }
    cout << left << setw(35) << "Status Kas Laci Transaksi"    << ": BALANCE / COCOK SESUAI SISTEM\n";
    cetakGarisPemisah('-', 80);
    cout << "AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:\n";
    for (int i = 0; i < jumlahMaster; i++) {
        cout << "- " << kode[i] << ": " << left << setw(27) << nama[i]
             << ": Sisa " << stok[i] << " unit";
        if (stok[i] <= BATAS_STOK_KRITIS) {
            cout << " [STATUS: STOK KRITIS!]";
        }
        cout << "\n";
    }
    cout << left; // Pastikan stream tetap bersih di mode rata kiri
    cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
// ============================================================================

/**
 * Fungsi layaniTransaksiPelanggan
 * Mengelola satu siklus lengkap transaksi konsumen dengan Two-Phase Commit di RAM:
 * 1. Menampilkan etalase real-time beserta sisa stok terkini.
 * 2. Memvalidasi nomor barang, kuantitas > 0, serta kecukupan stok via isStokCukup().
 * 3. Menyimpan item ke buffer keranjang lokal (otomatis ter-reset per sesi).
 * 4. Memvalidasi pembayaran tunai via isUangKurang().
 * 5. Memutasi array stok master secara in-place via kurangiStokMaster() setelah lunas.
 * 6. Mencetak struk belanja resmi dan mengembalikan total tagihan sesi ke main().
 */
int layaniTransaksiPelanggan(int noPelanggan, const string kode[], const string nama[],
                             const string kategori[], const int harga[], int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                   PELAYANAN TRANSAKSI KONSUMEN #" << noPelanggan << "\n";
    cetakGarisPemisah('=', 80);

    // Buffer keranjang lokal: otomatis dialokasikan ulang & bersih untuk setiap pelanggan
    const int KAPASITAS_KERANJANG = 10;
    int keranjangIndeks[KAPASITAS_KERANJANG];
    int keranjangQty[KAPASITAS_KERANJANG];
    int keranjangSubtotal[KAPASITAS_KERANJANG];
    int jumlahItemKeranjang = 0;
    int tambahBarangLagi = 1;

    do {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

        int pilihanNomor = 0;
        int kuantitasBeli = 0;
        int idx = -1;
        int stokTersedia = 0;

        // Pilih barang dengan guarding nomor etalase & cek apakah stok masih ada
        while (true) {
            do {
                bool isEof = false;
                cout << "Pilih Nomor Barang (1 - " << jumlahMaster << "): ";
                if (!bacaAngkaAman(pilihanNomor, isEof) && isEof) {
                    return 0;
                }
                if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
                    cout << "[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.\n";
                }
            } while (!isPilihanValid(pilihanNomor, jumlahMaster));

            idx = pilihanNomor - 1;
            int qtyDiKeranjang = 0;
            for (int i = 0; i < jumlahItemKeranjang; i++) {
                if (keranjangIndeks[i] == idx) {
                    qtyDiKeranjang += keranjangQty[i];
                }
            }
            stokTersedia = stok[idx] - qtyDiKeranjang;
            if (stokTersedia <= 0) {
                cout << "[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.\n";
                continue;
            }
            break;
        }

        // Input kuantitas dengan double guarding: harus > 0 DAN tidak melebihi stok tersedia
        while (true) {
            bool isEof = false;
            cout << "Masukkan Kuantitas Pembelian (unit > 0): ";
            if (!bacaAngkaAman(kuantitasBeli, isEof) && isEof) {
                return 0;
            }
            if (!isKuantitasValid(kuantitasBeli)) {
                cout << "[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.\n";
                continue;
            }
            if (!isStokCukup(stokTersedia, kuantitasBeli)) {
                cout << "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " << stokTersedia << " unit. Silakan ulangi.\n";
                continue;
            }
            break;
        }

        // Catat ke keranjang lokal (Check Phase selesai; stok master belum dikurangi sebelum bayar!)
        int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
        keranjangIndeks[jumlahItemKeranjang]   = idx;
        keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
        keranjangSubtotal[jumlahItemKeranjang] = subtotal;
        jumlahItemKeranjang++;

        cout << ">> " << nama[idx] << " (" << kuantitasBeli << " unit) berhasil ditambahkan ke keranjang.\n";

        if (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
            do {
                bool isEof = false;
                cout << "\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ";
                if (!bacaAngkaAman(tambahBarangLagi, isEof) && isEof) {
                    tambahBarangLagi = 0;
                    break;
                }
                if (!isKonfirmasiValid(tambahBarangLagi)) {
                    cout << "[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).\n";
                }
            } while (!isKonfirmasiValid(tambahBarangLagi));
        } else {
            cout << "\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).\n";
            tambahBarangLagi = 0;
        }
    } while (tambahBarangLagi == 1);

    int totalTagihanBersih = 0;
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        totalTagihanBersih += keranjangSubtotal[i];
    }

    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "TOTAL TAGIHAN BELANJA PELANGGAN #" << noPelanggan << " : Rp " << totalTagihanBersih << "\n";
    cetakGarisPemisah('-', 80);

    // Proses pembayaran tunai dengan guarding uang kurang
    int uangBayar = 0;
    do {
        bool isEof = false;
        cout << "Masukkan Nominal Uang Bayar Tunai (Rp): ";
        if (!bacaAngkaAman(uangBayar, isEof)) {
            if (isEof) {
                return 0;
            }
            uangBayar = 0;
        }
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            int selisihKurang = totalTagihanBersih - uangBayar;
            cout << "[PERINGATAN] Uang pembayaran kurang sebesar Rp " << selisihKurang << "! Transaksi belum dapat diselesaikan.\n";
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar));

    // Commit Phase: pembayaran sah & lunas -> mutasi stok master toko di memori RAM!
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

    int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
    string waktuTransaksi = dapatkanWaktuSistem();

    // Cetak nota struk belanja dengan pemulihan std::setfill(' ') agar tidak bocor antar sesi
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                    STRUK BELANJA WARUNG MAKMUR JAYA\n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    cout << "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(20) << "No. Transaksi" << ": TRX-"
         << waktuTransaksi.substr(0, 2) << waktuTransaksi.substr(3, 2) << "-"
         << right << setw(3) << setfill('0') << noPelanggan << setfill(' ') << left << "\n";
    cout << left << setw(20) << "Waktu Transaksi" << ": " << waktuTransaksi << " WIB\n";
    cout << left << setw(20) << "Kasir Melayani"  << ": " << namaMahasiswa << " (Shift Pagi)\n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(4)  << "No"
         << setw(38) << "Nama Barang"
         << setw(8)  << "Qty"
         << setw(14) << "Harga (Rp)"
         << right << setw(14) << "Subtotal (Rp)" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        cout << left << setw(4)  << (i + 1)
             << setw(38) << nama[idx]
             << setw(8)  << keranjangQty[i]
             << setw(14) << harga[idx]
             << right << setw(14) << keranjangSubtotal[i] << "\n";
    }

    cetakGarisPemisah('-', 80);
    cout << left << setw(64) << "TOTAL TAGIHAN BERSIH" << right << setw(14) << totalTagihanBersih << "\n";
    cout << left << setw(64) << "UANG BAYAR TUNAI"     << right << setw(14) << uangBayar          << "\n";
    cout << left << setw(64) << "UANG KEMBALIAN"        << right << setw(14) << uangKembalian      << "\n";
    cout << left; // Reset alignment kembali ke default rata kiri
    cetakGarisPemisah('=', 80);
    cout << "INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:\n";
    cout << "1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).\n";
    cout << "2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.\n";
    cout << "3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.\n";
    cetakGarisPemisah('=', 80);

    return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

int main() {
    const int JUMLAH_MASTER = 4;
    string kodeBarang[JUMLAH_MASTER]     = {"BRG04", "BRG19", "BRG10", "BRG13"};
    string namaBarang[JUMLAH_MASTER]     = {"Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g"};
    string kategoriBarang[JUMLAH_MASTER] = {"Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji"};
    int hargaBarang[JUMLAH_MASTER]       = {28500, 13000, 27000, 3500};
    int stokBarang[JUMLAH_MASTER]        = {15, 30, 12, 85}; // Array stok dinamis di RAM
    int totalPelangganDilayani = 0, totalOmsetHarian = 0, lanjutSesiKasir = 1;

    tampilkanHeaderProgram();
    do {
        totalPelangganDilayani++;
        totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, JUMLAH_MASTER);
        do {
            bool isEof = false;
            cout << "\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
            if (!bacaAngkaAman(lanjutSesiKasir, isEof) && isEof) {
                lanjutSesiKasir = 0;
                break;
            }
            if (!isKonfirmasiValid(lanjutSesiKasir)) {
                cout << "[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n";
            }
        } while (!isKonfirmasiValid(lanjutSesiKasir));
    } while (lanjutSesiKasir == 1);

    cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, JUMLAH_MASTER);
    tampilkanFooterProgram();
    return 0;
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          │
 *          ├──> Inisialisasi 4 Produk Master & stokBarang[] di Memori RAM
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
 *                    │         ├──> Cetak struk & pulihkan setfill(' ')
 *                    │         └──> RETURN totalTagihanBersih ke main()
 *                    │
 *                    ├──> totalOmsetHarian += tagihanSesi
 *                    └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
 *          │
 *          ├──> cetakLaporanRekapitulasi(..., stokBarang, ...) -> Audit stok akhir shift
 *          ├──> tampilkanFooterProgram()
 *          └──> [Selesai: return 0]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE):
 *    - Pass-by-Reference Array di C++ (`int stok[]` vs `const int[]`):
 *      Saat array `stokBarang` dikirim ke `layaniTransaksiPelanggan()` lalu diteruskan ke
 *      `kurangiStokMaster()`, C++ sebenarnya mengirim alamat memori elemen pertama (pointer decay).
 *      Karena tidak diberi kata kunci `const`, perubahan `stokMaster[idx] -= ...` langsung
 *      memodifikasi array `stokBarang` milik `main()` di RAM.
 *    - Two-Phase Commit in RAM:
 *      Stok master tidak langsung dikurangi saat barang masuk keranjang, melainkan setelah
 *      uang bayar tunai valid. Ini mencegah stok rusak jika konsumen membatalkan belanja
 *      atau sistem terhenti sebelum pembayaran lunas.
 *    - Pustaka `<limits>` & Guarding `cin.eof()`:
 *      `cin.ignore(numeric_limits<streamsize>::max(), '\n')` membuang seluruh sisa baris input
 *      yang salah (misal user mengetik huruf panjang) jauh lebih aman daripada angka tebakan `1000`.
 *      Pemeriksaan `cin.eof()` juga wajib agar program tidak terjebak infinite loop jika input
 *      pipa/file habis secara mendadak.
 *    - Kebersihan State Stream (`std::setfill(' ')` & `std::left`):
 *      Manipulator `setfill('0')` dan `right` pada C++ bersifat persisten (menempel terus pada
 *      objek `cout`). Karena itu wajib segera dikembalikan ke `setfill(' ')` dan `left` agar
 *      kolom angka atau teks pada transaksi sesi berikutnya tidak tercetak dengan awalan nol.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memasang `const` pada `int stok[]` di `kurangiStokMaster`:
 *      Compiler C++ akan langsung menolak (`error: assignment of read-only location`) karena
 *      array yang akan dimutasi tidak boleh bertipe `const`.
 *    - Mengurangi stok sebelum pembayaran lunas:
 *      Jika stok dikurangi sebelum bayar lalu konsumen gagal bayar/EOF, data stok di RAM menjadi
 *      tidak konsisten dengan kondisi fisik toko.
 *    - Lupa menangani `cin.eof()` pada loop `cin >>`:
 *      Jika hanya memanggil `cin.clear()` saat stream sudah mencapai akhir berkas (EOF),
 *      pembacaan berikutnya akan gagal terus-menerus dan memicu infinite loop hingga timeout.
 *    - Lupa mereset `setfill('0')` menjadi `setfill(' ')`:
 *      Menyebabkan seluruh angka dengan `setw(...)` pada sesi kedua tercetak dengan padding '0'
 *      (misal `000013` alih-alih `    13`).
 */
