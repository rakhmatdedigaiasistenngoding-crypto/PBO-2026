/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21
 * ============================================================================
 * Deskripsi Program:
 * Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
 * Persistence Architecture) berbasis Paradigma Prosedural Modular + Array
 * Paralel (BELUM menggunakan Class OOP).
 *
 * Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
 * 1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
 *    Selain meng-append log transaksi ke 'riwayat_transaksi.csv', setiap sesi
 *    transaksi yang lunas kini otomatis mengekspor nota resmi individual ke
 *    berkas teks terformat 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
 * 2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
 *    Menggunakan std::ostringstream + std::setfill('0') + std::setw(3) secara
 *    terisolasi agar format nomor transaksi (TRX261117-001, dst.) rapi dan
 *    state manipulator tidak bocor ke aliran stream I/O sesi berikutnya.
 * 3. Mode Truncate & Binary EOL Konsisten (std::ios::trunc | std::ios::binary):
 *    Memastikan berkas struk baru selalu bersih (menimpa jika ID sama) dan
 *    menggunakan akhiran baris '\n' (LF) murni lintas sistem operasi.
 * 4. Missing Code Method (Aturan 9):
 *    Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
 *    (BRG08, BRG17, BRG01, BRG20) tanpa atribut satuan.
 * 5. Arsitektur Clean Main (<= 35 baris non-komentar):
 *    Fungsi main() tetap ringkas dan hanya mengorkestrasi alur tingkat tinggi.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name : Program_Kasir_2b21.cpp (PascalCase dengan pemisah underscore)
 * - Functions : camelCase (contoh: eksporStrukKeBerkas, buatNamaBerkasStruk)
 * - Constants : UPPER_SNAKE_CASE (contoh: KAPASITAS_MAX, MAX_KERANJANG)
 * - Variables : camelCase (contoh: totalPelanggan, totalOmset, namaBerkas)
 * Standar ini selaras dengan Google C++ Style Guide & ISO C++ Foundation.
 *
 * Kompromi Penamaan Konstanta Identitas Template (Aturan 12 vs Aturan 4.3):
 * Secara murni menurut Aturan 4.3 (C++ Style Guide), konstanta global memakai
 * UPPER_SNAKE_CASE. Namun, khusus 5 variabel template identitas Aturan 12
 * (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram),
 * digunakan gaya camelCase agar seragam dengan template praktikum dan mudah
 * dikenali serta diisi langsung oleh mahasiswa pada baris atas program.
 * ============================================================================
 */

#include <iostream>  // Pustaka standar I/O terminal (cin, cout)
#include <iomanip>   // Pustaka manipulator format lebar & pengisi karakter (setw, left, right, setfill)
#include <string>    // Pustaka tipe data teks modern (std::string)
#include <fstream>   // Pustaka File Stream untuk membaca & menulis berkas (ifstream, ofstream)
#include <sstream>   // Pustaka String Stream untuk memecah token CSV & merakit string terformat (stringstream, ostringstream)

using namespace std;

// ============================================================================
// IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
// ============================================================================
const string namaPengembang = "Rakhmat Dedi G";
const string namaMahasiswa  = "Budi Santoso";
const string npmMahasiswa   = "22081010099";
const string kelasMahasiswa = "IF-26-PBO";
const string versiProgram   = "Versi 2b21";

// ============================================================================
// BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
// ============================================================================

void cetakGarisPemisah(char karakter, int panjang) {
    for (int i = 0; i < panjang; i++) {
        cout << karakter;
    }
    cout << "\n";
}

void tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80);
    cout << "     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (" << versiProgram << ")      \n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n";
    cout << "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n";
    cetakGarisPemisah('-', 80);
    cout << "   Pengembang : " << namaPengembang << "\n";
    cout << "   Mahasiswa  : " << namaMahasiswa << "\n";
    cout << "   NPM        : " << npmMahasiswa << "\n";
    cout << "   Kelas      : " << kelasMahasiswa << "\n";
    cout << "   Versi      : " << versiProgram << "\n";
    cetakGarisPemisah('=', 80);
}

void tampilkanFooterProgram() {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI (" << versiProgram << ")     \n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    \n";
    cout << "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  \n";
    cetakGarisPemisah('-', 80);
    cout << "   Pengembang : " << namaPengembang << "\n";
    cout << "   Mahasiswa  : " << namaMahasiswa << "\n";
    cout << "   NPM        : " << npmMahasiswa << "\n";
    cout << "   Kelas      : " << kelasMahasiswa << "\n";
    cout << "   Versi      : " << versiProgram << "\n";
    cetakGarisPemisah('=', 80);
}

string dapatkanWaktuSistem() {
    // Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
    return "17-11-2026 10:30:00";
}

string formatRupiah(int nominal) {
    // Mengubah angka bulat menjadi format mata uang Indonesia bertitik (contoh: 50000 -> "Rp 50.000")
    string strNominal = to_string(nominal);
    int panjang = static_cast<int>(strNominal.length());
    string hasil = "";
    int hitung = 0;

    for (int i = panjang - 1; i >= 0; i--) {
        hasil = strNominal[i] + hasil;
        hitung++;
        if (hitung % 3 == 0 && i > 0) {
            hasil = "." + hasil;
        }
    }
    return "Rp " + hasil;
}

string trimString(const string& str) {
    // Membersihkan spasi, tab, serta karakter '\r'/'\n' di awal dan akhir baris CSV
    size_t awal = str.find_first_not_of(" \t\r\n");
    if (awal == string::npos) return "";
    size_t akhir = str.find_last_not_of(" \t\r\n");
    return str.substr(awal, akhir - awal + 1);
}

string formatKodeTransaksi(int noTransaksi) {
    // Menggunakan ostringstream lokal agar manipulator setfill('0') terisolasi dan tidak bocor ke cout/berkas!
    ostringstream oss; // String stream khusus output untuk merakit string di RAM sebelum dicetak
    oss << "TRX261117-" << setfill('0') << setw(3) << noTransaksi; // setfill('0') + setw(3) mengisi nol di depan (1 -> 001)
    return oss.str();
}

string buatNamaBerkasStruk(int noTransaksi) {
    // Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
    return "struk_" + formatKodeTransaksi(noTransaksi) + ".txt";
}

// ============================================================================
// BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT STREAM - INGESTI)
// ============================================================================

int muatKatalogDariCSV(const string& namaBerkas, string kode[], string nama[], string kategori[], int harga[], int stok[], int kapasitasMaksimal) {
    cout << "[INFO SISTEM] Membuka berkas master: " << namaBerkas << " ...\n";

    ifstream berkas(namaBerkas.c_str()); // Membuka aliran baca berkas (File Input Stream)
    if (!berkas.is_open()) {
        cout << "[GALAT FATAL] Berkas '" << namaBerkas << "' tidak ditemukan atau tidak dapat dibuka!\n";
        return -1;
    }

    string baris;
    // Lewati baris pertama karena baris ke-1 adalah header nama kolom CSV
    if (!getline(berkas, baris)) {
        cout << "[PERINGATAN] Berkas master kosong tanpa konten!\n";
        berkas.close();
        return 0;
    }

    int jumlah = 0;
    while (getline(berkas, baris) && jumlah < kapasitasMaksimal) {
        string barisBersih = trimString(baris);
        if (barisBersih.empty()) continue;

        stringstream ss(barisBersih); // Memecah satu baris teks menjadi token per koma
        string strKode, strNama, strKategori, strHarga, strStok;

        if (getline(ss, strKode, ',') &&
            getline(ss, strNama, ',') &&
            getline(ss, strKategori, ',') &&
            getline(ss, strHarga, ',') &&
            getline(ss, strStok, ',')) {

            kode[jumlah]     = trimString(strKode);
            nama[jumlah]     = trimString(strNama);
            kategori[jumlah] = trimString(strKategori);
            harga[jumlah]    = stoi(trimString(strHarga));
            stok[jumlah]     = stoi(trimString(strStok));
            jumlah++;
        }
    }

    berkas.close();
    cout << "[INFO SISTEM] Berhasil memuat " << jumlah << " produk aktif ke dalam memori kerja (RAM).\n";
    return jumlah;
}

// ============================================================================
// BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
// ============================================================================

void catatRiwayatTransaksiKeCSV(const string& namaBerkas, int noTransaksi, const string& waktu,
                                const string kode[], const string nama[], const string kategori[],
                                const int harga[], const int keranjangIndeks[], const int keranjangQty[],
                                const int keranjangSubtotal[], int jumlahItem, int totalTagihan,
                                int uangBayar, int kembalian) {
    // Cek terlebih dahulu apakah berkas log sudah ada agar header CSV tidak tertulis dobel
    bool berkasSudahAda = false;
    {
        ifstream cek(namaBerkas.c_str());
        if (cek.is_open()) {
            berkasSudahAda = true;
            cek.close();
        }
    }

    // ios::app menambah baris di akhir berkas; ios::binary menjaga EOL tetap '\n' (LF) murni
    ofstream berkas(namaBerkas.c_str(), ios::app | ios::binary);
    if (!berkas.is_open()) {
        cout << "[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '" << namaBerkas << "' untuk penulisan!\n";
        return;
    }

    if (!berkasSudahAda) {
        berkas << "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n";
    }

    for (int i = 0; i < jumlahItem; i++) {
        int idx = keranjangIndeks[i];
        berkas << noTransaksi << ","
               << waktu << ","
               << kode[idx] << ","
               << nama[idx] << ","
               << kategori[idx] << ","
               << keranjangQty[i] << ","
               << harga[idx] << ","
               << keranjangSubtotal[i] << ","
               << totalTagihan << ","
               << uangBayar << ","
               << kembalian << "\n";
    }

    berkas.flush();
    berkas.close();
    cout << "[INFO SISTEM] Riwayat transaksi #" << noTransaksi << " berhasil disimpan permanen ke berkas '" << namaBerkas << "'.\n";
}

void eksporStrukKeBerkas(const string& namaBerkasStruk, int noTransaksi, const string& waktuTransaksi,
                         const string nama[], const int harga[],
                         const int keranjangIndeks[], const int keranjangQty[],
                         const int keranjangSubtotal[], int jumlahItemKeranjang,
                         int totalKotor, int diskon, int totalBersih, int uangBayar, int kembalian) {
    // ios::trunc mengosongkan isi lama jika file ada; ios::binary memastikan EOL '\n' konsisten lintas OS
    ofstream berkas(namaBerkasStruk.c_str(), ios::out | ios::trunc | ios::binary);
    if (!berkas.is_open()) {
        cout << "[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '" << namaBerkasStruk << "'!\n";
        return;
    }

    string kodeTransaksi = formatKodeTransaksi(noTransaksi);

    berkas << setfill(' '); // Pastikan karakter pengisi spasi bersih sebelum memformat kolom teks
    berkas << "================================================================================\n";
    berkas << "                          NOTA RESMI STRUK BELANJA                              \n";
    berkas << "                            WARUNG MAKMUR JAYA                                  \n";
    berkas << "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n";
    berkas << "--------------------------------------------------------------------------------\n";
    berkas << left << setw(20) << "Waktu Transaksi" << ": " << waktuTransaksi << " WIB\n";
    berkas << left << setw(20) << "No. Transaksi"   << ": " << kodeTransaksi << "\n";
    berkas << left << setw(20) << "Kasir Bertugas"  << ": " << namaMahasiswa << " (" << kelasMahasiswa << ")\n";
    berkas << "--------------------------------------------------------------------------------\n";
    berkas << "Rincian Belanja:\n";

    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        string detailQtyHarga = "   " + to_string(keranjangQty[i]) + " x " + formatRupiah(harga[idx]);
        berkas << (i + 1) << ". " << nama[idx] << "\n";
        berkas << left << setw(41) << detailQtyHarga << "= " << formatRupiah(keranjangSubtotal[i]) << "\n";
    }

    berkas << "--------------------------------------------------------------------------------\n";
    berkas << left << setw(41) << "Total Belanja Kotor"   << ": " << formatRupiah(totalKotor)  << "\n";
    berkas << left << setw(41) << "Total Potongan Diskon" << ": " << formatRupiah(diskon)      << "\n";
    berkas << left << setw(41) << "TOTAL TAGIHAN BERSIH"  << ": " << formatRupiah(totalBersih) << "\n";
    berkas << left << setw(41) << "Uang Tunai Diterima"   << ": " << formatRupiah(uangBayar)   << "\n";
    berkas << left << setw(41) << "Uang Kembalian Tunai"  << ": " << formatRupiah(kembalian)   << "\n";
    berkas << "================================================================================\n";
    berkas << "   Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    berkas << "   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n";
    berkas << "   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    berkas << "================================================================================\n";

    berkas.flush();
    berkas.close();
    cout << "[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '" << namaBerkasStruk << "'.\n";
}

// ============================================================================
// BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
// ============================================================================

void tampilkanEtalase(const string kode[], const string nama[], const string kategori[], const int harga[], const int stok[], int jumlahProduk) {
    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "                     KATALOG ETALASE PRODUK TOKO AKTIF                          \n";
    cetakGarisPemisah('-', 80);
    cout << setfill(' ');
    cout << left << setw(5)  << "No"
         << setw(7)  << "Kode"
         << setw(32) << "Nama Produk"
         << setw(15) << "Kategori"
         << setw(7)  << "Stok"
         << right << setw(14) << "Harga Satuan" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahProduk; i++) {
        // Menggabungkan setw dengan left/right agar kolom katalog tetap lurus simetris
        cout << left << setw(5)  << (i + 1)
             << setw(7)  << kode[i]
             << setw(32) << nama[i]
             << setw(15) << kategori[i]
             << setw(7)  << stok[i]
             << right << setw(14) << formatRupiah(harga[i]) << "\n";
    }
    cout << left << setfill(' ');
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

void kurangiStokMaster(int stok[], const int keranjangIndeks[], const int keranjangQty[], int jumlahItemKeranjang) {
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        stok[idx] -= keranjangQty[i];
    }
}

bool konfirmasiLanjutSesi() {
    int inputLanjut;
    while (true) {
        cout << "\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ";
        if (!(cin >> inputLanjut)) {
            if (cin.eof()) return false;
            cin.clear();
            string junk;
            getline(cin, junk);
            cout << "[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.\n";
            continue;
        }
        if (isKonfirmasiValid(inputLanjut)) {
            return inputLanjut == 1;
        }
        cout << "[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).\n";
    }
}

// ============================================================================
// BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, const string& waktuPenutupan,
                              const string kode[], const string nama[], const int stok[], int jumlahProduk) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        \n";
    cetakGarisPemisah('=', 80);
    cout << setfill(' ');
    cout << left << setw(35) << "Waktu Penutupan Kasir"    << ": " << waktuPenutupan << " WIB\n";
    cout << left << setw(35) << "Total Pelanggan Dilayani" << ": " << totalPelanggan << " Orang\n";
    cout << left << setw(35) << "Total Omset Penjualan"    << ": " << formatRupiah(totalOmset) << "\n";

    int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;
    cout << left << setw(35) << "Rata-rata Transaksi"      << ": " << formatRupiah(rataRata) << "\n";

    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  \n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(5)  << "No"
         << setw(7)  << "Kode"
         << setw(35) << "Nama Produk"
         << setw(13) << "Sisa Stok"
         << setw(20) << "Status Gudang" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahProduk; i++) {
        string status = (stok[i] <= 10) ? "STOK KRITIS!" : "Stok Aman";
        cout << left << setw(5)  << (i + 1)
             << setw(7)  << kode[i]
             << setw(35) << nama[i]
             << setw(13) << (to_string(stok[i]) + " unit")
             << setw(20) << status << "\n";
    }
    cetakGarisPemisah('-', 80);
    cout << "Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.\n";
    cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER SESSION)
// ============================================================================

void cetakStrukKeTerminal(int noPelanggan, const string& waktuTransaksi, const string nama[], const int harga[],
                          const int keranjangIndeks[], const int keranjangQty[], const int keranjangSubtotal[],
                          int jumlahItemKeranjang, int totalTagihanKotor, int nilaiDiskon,
                          int totalTagihanBersih, int uangBayar, int uangKembalian) {
    cout << "\n" << setfill(' ');
    cetakGarisPemisah('=', 80);
    cout << "                          NOTA RESMI STRUK BELANJA                              \n";
    cout << "                            WARUNG MAKMUR JAYA                                  \n";
    cout << "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(20) << "Waktu Transaksi" << ": " << waktuTransaksi << " WIB\n";
    cout << left << setw(20) << "No. Pelanggan"   << ": #" << noPelanggan << "\n";
    cout << left << setw(20) << "No. Transaksi"   << ": " << formatKodeTransaksi(noPelanggan) << "\n";
    cout << left << setw(20) << "Kasir Bertugas"  << ": " << namaMahasiswa << "\n";
    cetakGarisPemisah('-', 80);
    cout << "Rincian Belanja:\n";

    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        string detailQtyHarga = "   " + to_string(keranjangQty[i]) + " x " + formatRupiah(harga[idx]);
        cout << (i + 1) << ". " << nama[idx] << "\n";
        cout << left << setw(41) << detailQtyHarga << "= " << formatRupiah(keranjangSubtotal[i]) << "\n";
    }

    cetakGarisPemisah('-', 80);
    cout << left << setw(41) << "Total Belanja Kotor"   << ": " << formatRupiah(totalTagihanKotor)  << "\n";
    cout << left << setw(41) << "Total Potongan Diskon" << ": " << formatRupiah(nilaiDiskon)        << "\n";
    cout << left << setw(41) << "TOTAL TAGIHAN BERSIH"  << ": " << formatRupiah(totalTagihanBersih) << "\n";
    cout << left << setw(41) << "Uang Tunai Diterima"   << ": " << formatRupiah(uangBayar)          << "\n";
    cout << left << setw(41) << "Uang Kembalian Tunai"  << ": " << formatRupiah(uangKembalian)      << "\n";
    cetakGarisPemisah('=', 80);
    cout << "   Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    cout << "   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n";
    cetakGarisPemisah('=', 80);
}

int layaniTransaksiPelanggan(int noPelanggan, const string kode[], const string nama[], const string kategori[], const int harga[], int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                SESI TRANSAKSI KASIR - PELANGGAN #" << noPelanggan << "\n";
    cetakGarisPemisah('=', 80);

    const int MAX_KERANJANG = 50;
    int keranjangIndeks[MAX_KERANJANG];
    int keranjangQty[MAX_KERANJANG];
    int keranjangSubtotal[MAX_KERANJANG];
    int jumlahItemKeranjang = 0;

    while (true) {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

        int pilihanNomor;
        cout << "\n>>> Masukkan Nomor Produk Pilihan (1-" << jumlahMaster << ", atau 0 untuk Selesai Belanja): ";
        if (!(cin >> pilihanNomor)) {
            if (cin.eof()) return 0;
            cin.clear();
            string junk;
            getline(cin, junk);
            cout << "[PERINGATAN] Masukan harus berupa angka numerik!\n";
            continue;
        }

        if (!isNomorProdukValid(pilihanNomor, jumlahMaster)) {
            cout << "[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.\n";
            continue;
        }

        if (pilihanNomor == 0) {
            if (jumlahItemKeranjang == 0) {
                cout << "[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.\n";
                continue;
            }
            break; // Konsumen selesai memilih barang, lanjut ke tahap pembayaran
        }

        int idxBarang = pilihanNomor - 1;
        cout << "    Nama Barang Dipilih : " << nama[idxBarang] << "\n";
        cout << "    Harga Satuan        : " << formatRupiah(harga[idxBarang]) << "\n";
        cout << "    Stok Tersedia       : " << stok[idxBarang] << " unit\n";

        if (stok[idxBarang] <= 0) {
            cout << "[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.\n";
            continue;
        }

        int qtyBeli;
        while (true) {
            cout << ">>> Masukkan Jumlah Kuantitas Beli: ";
            if (!(cin >> qtyBeli)) {
                if (cin.eof()) return 0;
                cin.clear();
                string junk;
                getline(cin, junk);
                cout << "[PERINGATAN] Kuantitas harus berupa angka numerik positif!\n";
                continue;
            }

            if (qtyBeli <= 0) {
                cout << "[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.\n";
                continue;
            }

            if (!isStokCukup(stok[idxBarang], qtyBeli)) {
                cout << "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " << stok[idxBarang] << " unit. Silakan ulangi.\n";
                continue;
            }
            break;
        }

        keranjangIndeks[jumlahItemKeranjang]   = idxBarang;
        keranjangQty[jumlahItemKeranjang]      = qtyBeli;
        keranjangSubtotal[jumlahItemKeranjang] = hitungSubtotal(harga[idxBarang], qtyBeli);
        jumlahItemKeranjang++;

        cout << "    [OK] " << qtyBeli << " unit " << nama[idxBarang] << " berhasil dimasukkan ke keranjang.\n";
    }

    int totalTagihanKotor = 0;
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        totalTagihanKotor += keranjangSubtotal[i];
    }
    int nilaiDiskon = 0;
    int totalTagihanBersih = totalTagihanKotor - nilaiDiskon;

    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "                    TOTAL TAGIHAN PEMBELIAN: " << formatRupiah(totalTagihanBersih) << "\n";
    cetakGarisPemisah('-', 80);

    int uangBayar;
    do {
        cout << ">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ";
        if (!(cin >> uangBayar)) {
            if (cin.eof()) return 0;
            cin.clear();
            string junk;
            getline(cin, junk);
            cout << "[PERINGATAN] Masukan nominal pembayaran harus berupa angka!\n";
            uangBayar = 0;
            continue;
        }

        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            int selisihKurang = totalTagihanBersih - uangBayar;
            cout << "[PERINGATAN] Uang pembayaran tidak mencukupi!\n";
            cout << "Kekurangan Uang : " << formatRupiah(selisihKurang) << ". Silakan masukkan nominal yang cukup.\n";
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar));

    int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

    string waktuTransaksi = dapatkanWaktuSistem();
    cetakStrukKeTerminal(noPelanggan, waktuTransaksi, nama, harga, keranjangIndeks, keranjangQty,
                         keranjangSubtotal, jumlahItemKeranjang, totalTagihanKotor, nilaiDiskon,
                         totalTagihanBersih, uangBayar, uangKembalian);

    // Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
    catatRiwayatTransaksiKeCSV("riwayat_transaksi.csv", noPelanggan, waktuTransaksi,
                               kode, nama, kategori, harga, keranjangIndeks,
                               keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
                               totalTagihanBersih, uangBayar, uangKembalian);

    string namaBerkasStruk = buatNamaBerkasStruk(noPelanggan);
    eksporStrukKeBerkas(namaBerkasStruk, noPelanggan, waktuTransaksi, nama, harga,
                        keranjangIndeks, keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
                        totalTagihanKotor, nilaiDiskon, totalTagihanBersih, uangBayar, uangKembalian);

    return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ARSITEKTUR ORKESTRATOR TINGKAT TINGGI)
// ============================================================================

int main() {
    const int KAPASITAS_MAX = 50;
    string kode[KAPASITAS_MAX], nama[KAPASITAS_MAX], kategori[KAPASITAS_MAX];
    int harga[KAPASITAS_MAX], stok[KAPASITAS_MAX];

    tampilkanHeaderProgram();

    int jumlahMaster = muatKatalogDariCSV("katalog_master.csv", kode, nama, kategori, harga, stok, KAPASITAS_MAX);
    if (jumlahMaster <= 0) {
        cout << "[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!\n";
        tampilkanFooterProgram();
        return 1;
    }

    int totalPelanggan = 0, totalOmset = 0;
    do {
        totalPelanggan++;
        totalOmset += layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok, jumlahMaster);
    } while (konfirmasiLanjutSesi());

    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(), kode, nama, stok, jumlahMaster);
    tampilkanFooterProgram();
    return 0;
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menginisialisasi array paralel kapasitas 50 produk di RAM dan
 *      mencetak spanduk identitas lewat tampilkanHeaderProgram().
 *    - muatKatalogDariCSV("katalog_master.csv", ...) membaca 4 produk contoh
 *      dosen (BRG08, BRG17, BRG01, BRG20) ke memori kerja. Jika berkas hilang
 *      atau kosong, program menutup dengan footer dan mengembalikan exit code 1.
 *    - Loop sesi kasir (do-while) memanggil layaniTransaksiPelanggan():
 *      * Menampilkan etalase, memvalidasi nomor menu, stok, dan kuantitas.
 *      * Melakukan guarding uang kurang hingga pembayaran tunai lunas.
 *      * Memutasi stok di RAM & mencetak nota struk ke terminal.
 *      * Menjalankan Dual Persistence: append baris item ke
 *        'riwayat_transaksi.csv' dan mengekspor nota mandiri ke berkas
 *        'struk_TRX261117-00N.txt'.
 *    - Setelah kasir memilih tutup shift (0), cetakLaporanRekapitulasi() dan
 *      tampilkanFooterProgram() dicetak sebelum program keluar dengan kode 0.
 *
 * 2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21):
 *    - <sstream> & std::ostringstream (Dynamic Filename Generation):
 *      Analogi simpelnya, ostringstream itu seperti "papan tulis draf" di RAM.
 *      Alih-alih langsung mencoret-coret layar terminal (cout) atau berkas
 *      (ofstream), kita merakit teks "TRX261117-001" di papan tulis lokal.
 *      Keuntungannya? Manipulator sticky seperti std::setfill('0') hanya
 *      nempel di objek oss lokal dan langsung musnah saat fungsi selesai,
 *      sehingga tidak akan pernah bocor merusak format tabel sesi berikutnya!
 *    - <fstream> & Flag std::ios::trunc | std::ios::binary vs std::ios::app:
 *      * std::ios::app (Append) dipakai untuk log gabungan
 *        'riwayat_transaksi.csv' agar transaksi pelanggan #2 menambah baris di
 *        bawah pelanggan #1 tanpa menghapus riwayat lama.
 *      * std::ios::trunc (Truncate) dipakai untuk 'struk_TRX261117-00N.txt'
 *        agar berkas nota tunggal selalu dibuat ulang secara bersih.
 *      * std::ios::binary mencegah runtime C++ di Windows mengonversi '\n'
 *        menjadi '\r\n' (CRLF), sehingga file CSV/TXT identik byte-for-byte
 *        (EOL LF murni tanpa BOM) dengan implementasi 8 bahasa lainnya.
 *    - <iomanip> (std::setw, std::left, std::right, std::setfill):
 *      Mengatur lebar kolom tetap (fixed-width padding). Catatan penting:
 *      std::setw(N) hanya berlaku untuk 1 item output tepat setelahnya,
 *      sedangkan std::left, std::right, dan std::setfill(c) bersifat lengket
 *      (sticky) hingga diubah kembali secara eksplisit.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Sticky Stream Manipulator Leak: Memanggil cout << setfill('0') << setw(3)
 *      lalu lupa mengembalikan setfill(' '). Akibatnya seluruh kolom setw() di
 *      layar/struk berikutnya terisi angka '0000' bukan spasi!
 *    - Tertukar Mode File: Membuka 'struk_TRX*.txt' dengan ios::app membuat
 *      nota lama menumpuk jika nomor transaksi diulang; sebaliknya membuka
 *      'riwayat_transaksi.csv' dengan ios::trunc akan menghapus seluruh omset!
 *    - Lupa close() / flush(): Data bisa tertahan di buffer RAM dan gagal
 *      tersimpan utuh di disk saat program langsung berakhir.
 *    - Off-by-one Index: Nomor pilihan menu di layar mulai dari 1 (1-based),
 *      sedangkan indeks array C++ selalu dimulai dari 0 (0-based).
 * ============================================================================
 */
