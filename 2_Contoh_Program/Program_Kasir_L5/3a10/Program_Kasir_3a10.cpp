/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.cpp
 * Versi Program : Versi 3a10 (Baseline Reference C++)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tercerai-berai
 * dalam 5 array paralel terpisah (kode[], nama[], kategori[], harga[], stok[]).
 * Kini seluruh karakteristik dan perilaku produk dibungkus ke dalam satu
 * entitas mandiri: Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & Data Hiding via Class `Barang`:
 *    Membungkus 5 atribut privat (kode, nama, kategori, harga, stok) agar
 *    tidak bisa dimanipulasi sembarangan dari luar class.
 * 2. Konstruktor Berparameter (Parameterized Constructor):
 *    Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat getKode(), getNama(), getKategori(), getHarga(),
 *    getStok(), serta menjaga nilai stok via setStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
 *    isStokCukup(), kurangiStok(), dan tampilkanBaris().
 * 5. Koleksi Objek Berbasis `std::vector<Barang>` & Reference Semantics:
 *    Menggantikan array paralel dengan satu koleksi objek serta mengakses
 *    objek asli lewat referensi `Barang& target` untuk mutasi stok in-place.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai vektor pembantu
 *    prosedural di luar class sebelum dekomposisi transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (< 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan fungsi main() yang ringkas sebagai orkestrator tingkat tinggi.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name    : Program_Kasir_3a10.cpp (PascalCase dengan pemisah underscore)
 * - Class Name   : PascalCase (Barang)
 * - Methods/Func : camelCase (isStokCukup, kurangiStok, jalankanSesiTransaksi)
 * - Constants    : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
 * - Variables    : camelCase (totalPelanggan, totalOmset, namaBerkasStruk)
 * Standar ini mengacu pada Google C++ Style Guide & ISO C++ Core Guidelines.
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Sesuai Aturan 4.3, konstanta sistem/bisnis di C++ memakai UPPER_SNAKE_CASE.
 * Namun khusus identitas template mahasiswa di main() (namaMahasiswa,
 * npmMahasiswa, kelasMahasiswa), penamaannya sengaja memakai camelCase agar
 * 100% patuh terhadap kontrak nama variabel template pada Aturan 12 sehingga
 * mahasiswa tinggal mengganti isinya tanpa bingung perbedaan gaya penamaan.
 * ============================================================================
 */

#include <iostream>
#include <iomanip>
#include <string>
#include <vector>     // [Baru 3a10] Wadah koleksi dinamis pengganti array statis
#include <fstream>
#include <sstream>
#include <algorithm>  // [Baru 3a10] Menyediakan std::max() untuk batas bawah nilai
#include <limits>     // [Baru 3a10] Menyediakan numeric_limits untuk reset buffer cin

using namespace std;

// Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
const int LEBAR_GARIS_UTAMA   = 80;
const int LEBAR_TABEL_ETALASE = 93;
const int LEBAR_TABEL_REKAP   = 97;
const int LEBAR_STRUK         = 60;
const int BATAS_STOK_KRITIS   = 10;

// ============================================================================
// UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
// ============================================================================

string formatAngkaRibuan(long long nominal) {
    bool negatif = (nominal < 0);
    long long nilaiAbsolut = negatif ? -nominal : nominal;
    string strNominal = to_string(nilaiAbsolut);
    string hasil = "";
    int hitung = 0;

    for (int i = static_cast<int>(strNominal.length()) - 1; i >= 0; i--) {
        hasil = strNominal[i] + hasil;
        hitung++;
        if (hitung % 3 == 0 && i > 0) {
            hasil = "." + hasil;
        }
    }
    return negatif ? ("-" + hasil) : hasil;
}

string formatRupiah(long long nominal) {
    return "Rp " + formatAngkaRibuan(nominal);
}

void cetakGarisPemisah(char karakter, int panjang) {
    cout << string(static_cast<size_t>(panjang), karakter) << "\n";
}

// ============================================================================
// BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
// ============================================================================

// [Baru 3a10] Kata kunci 'class' mendefinisikan blueprint objek Barang secara utuh
class Barang {
private: // [Baru 3a10] Hak akses private mengunci atribut agar aman dari ubahan liar (Data Hiding)
    string kode;
    string nama;
    string kategori;
    int harga;
    int stok;

public: // [Baru 3a10] Jalur protokol resmi yang boleh dipanggil kode luar (seperti main)
    // Konstruktor berparameter: otomatis jalan saat objek Barang dibuat di memori
    Barang(const string& kode, const string& nama, const string& kategori, int harga, int stok) {
        // [Baru 3a10] Pointer 'this->' membedakan atribut objek dari nama parameter yang sama
        this->kode = kode;
        this->nama = nama;
        this->kategori = kategori;
        this->harga = max(0, harga); // Guarding: harga barang tidak mungkin minus
        this->stok = max(0, stok);   // Guarding: stok awal minimal 0 unit
    }

    // Accessor Methods (Getters) bertanda 'const' sebagai janji tidak mengubah data objek
    string getKode() const { return this->kode; }
    string getNama() const { return this->nama; }
    string getKategori() const { return this->kategori; }
    int getHarga() const { return this->harga; }
    int getStok() const { return this->stok; }

    // Mutator Method (Setter Terproteksi): pintu resmi mengubah stok dengan validasi aman
    void setStok(int stokBaru) {
        if (stokBaru >= 0) {
            this->stok = stokBaru;
        } else {
            cout << "[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!\n";
        }
    }

    // Instance Behavior Methods: objek mengecek dan memotong stok miliknya sendiri
    bool isStokCukup(int kuantitas) const {
        return kuantitas > 0 && kuantitas <= this->stok;
    }

    void kurangiStok(int kuantitas) {
        if (this->isStokCukup(kuantitas)) {
            this->stok -= kuantitas; // Mutasi langsung pada state internal objek ini
        }
    }

    // Delegasi cetak baris tabel: objek tahu cara merapikan tampilannya sendiri
    void tampilkanBaris(int noUrut) const {
        cout << "| " << right << setw(2) << noUrut
             << " | " << left << setw(6) << this->kode
             << " | " << left << setw(32) << this->nama
             << " | " << left << setw(18) << this->kategori
             << " | Rp " << right << setw(9) << formatAngkaRibuan(this->harga)
             << " | " << right << setw(4) << this->stok << " |\n";
    }
};

// ============================================================================
// BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
// ============================================================================

void tampilkanHeaderProgram(const string& namaPengembang, const string& namaMahasiswa,
                            const string& npmMahasiswa, const string& kelasMahasiswa,
                            const string& versiProgram) {
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    cout << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)\n";
    cout << "          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS\n";
    cout << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    cout << "                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    cout << "Identitas Pengembang : " << namaPengembang << "\n";
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
    cout << "Identitas Mahasiswa  :\n";
    cout << "Nama          : " << namaMahasiswa << "\n";
    cout << "NPM           : " << npmMahasiswa << "\n";
    cout << "Kelas         : " << kelasMahasiswa << "\n";
    cout << "Versi Program : " << versiProgram << "\n";
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
}

void tampilkanFooterProgram(const string& namaPengembang, const string& namaMahasiswa,
                            const string& npmMahasiswa, const string& kelasMahasiswa,
                            const string& versiProgram) {
    cout << "\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    cout << "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
    cout << "         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.\n";
    cout << "Pengembang    : " << namaPengembang << "\n";
    cout << "Mahasiswa     : " << namaMahasiswa << " | NPM: " << npmMahasiswa
         << " | Kelas: " << kelasMahasiswa << "\n";
    cout << "Versi Program : " << versiProgram << "\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
}

vector<Barang> inisialisasiEtalaseToko() {
    // [Baru 3a10] Satu wadah vector<Barang> menggantikan 5 array paralel lama
    vector<Barang> etalase;
    etalase.reserve(4);

    // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
    etalase.push_back(Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50));
    etalase.push_back(Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30));
    etalase.push_back(Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70));
    etalase.push_back(Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100));
    return etalase;
}

void tampilkanEtalase(const vector<Barang>& etalase) {
    cout << "\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):\n";
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
    cout << "| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |\n";
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);

    for (size_t i = 0; i < etalase.size(); i++) {
        // Delegasi: setiap objek Barang mencetak baris tabelnya sendiri
        etalase[i].tampilkanBaris(static_cast<int>(i) + 1);
    }
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
}

// ============================================================================
// BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
// ============================================================================

void bersihkanBufferInput() {
    cin.clear();
    cin.ignore(numeric_limits<streamsize>::max(), '\n');
}

int hitungQtyDiKeranjang(const vector<int>& keranjangIndeks, const vector<int>& keranjangQty, int idxBarang) {
    int total = 0;
    for (size_t i = 0; i < keranjangIndeks.size(); i++) {
        if (keranjangIndeks[i] == idxBarang) {
            total += keranjangQty[i];
        }
    }
    return total;
}

string buatNomorTransaksi(int noPelanggan) {
    stringstream ssTrx;
    ssTrx << "TRX261117-" << setfill('0') << setw(3) << noPelanggan;
    return ssTrx.str();
}

void cetakRingkasanKeranjang(const vector<Barang>& etalase, const vector<int>& keranjangIndeks,
                             const vector<int>& keranjangQty, const vector<int>& keranjangSubtotal,
                             int totalTagihan) {
    cout << "\nRINGKASAN KERANJANG BELANJA:\n";
    cetakGarisPemisah('-', 74);
    for (size_t i = 0; i < keranjangIndeks.size(); i++) {
        const Barang& item = etalase[keranjangIndeks[i]];
        cout << (i + 1) << ". " << left << setw(32) << item.getNama()
             << " x " << right << setw(3) << keranjangQty[i]
             << " @ " << left << setw(10) << formatRupiah(item.getHarga())
             << " = " << formatRupiah(keranjangSubtotal[i]) << "\n";
    }
    cetakGarisPemisah('-', 74);
    cout << "TOTAL TAGIHAN BELANJA : " << formatRupiah(totalTagihan) << "\n";
}

void tulisIsiStruk(ostream& out, const string& nomorTransaksi, const string& kasirBertugas,
                   const vector<Barang>& etalase, const vector<int>& keranjangIndeks,
                   const vector<int>& keranjangQty, const vector<int>& keranjangSubtotal,
                   int totalTagihan, int uangBayar, int uangKembalian) {
    out << string(static_cast<size_t>(LEBAR_STRUK), '=') << "\n";
    out << "          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
    out << "     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton\n";
    out << string(static_cast<size_t>(LEBAR_STRUK), '=') << "\n";
    out << "No. Transaksi : " << nomorTransaksi << "\n";
    out << "Kasir         : " << kasirBertugas << "\n";
    out << string(static_cast<size_t>(LEBAR_STRUK), '-') << "\n";
    out << "Rincian Belanja:\n";

    for (size_t i = 0; i < keranjangIndeks.size(); i++) {
        const Barang& item = etalase[keranjangIndeks[i]];
        out << (i + 1) << ". " << item.getNama() << "\n";
        out << "   " << keranjangQty[i] << " x " << left << setw(11) << formatRupiah(item.getHarga())
            << " = " << formatRupiah(keranjangSubtotal[i]) << "\n";
    }

    out << string(static_cast<size_t>(LEBAR_STRUK), '-') << "\n";
    out << "Total Tagihan : " << formatRupiah(totalTagihan) << "\n";
    out << "Uang Dibayar  : " << formatRupiah(uangBayar) << "\n";
    out << "Uang Kembalian: " << formatRupiah(uangKembalian) << "\n";
    out << string(static_cast<size_t>(LEBAR_STRUK), '=') << "\n";
    out << "Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    out << "Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    out << string(static_cast<size_t>(LEBAR_STRUK), '=') << "\n";
}

void eksporStrukKeBerkas(const string& namaBerkasStruk, const string& nomorTransaksi,
                         const string& kasirBertugas, const vector<Barang>& etalase,
                         const vector<int>& keranjangIndeks, const vector<int>& keranjangQty,
                         const vector<int>& keranjangSubtotal, int totalTagihan,
                         int uangBayar, int uangKembalian) {
    ofstream berkas(namaBerkasStruk.c_str());
    if (!berkas.is_open()) {
        cout << "[PERINGATAN] Gagal membuat berkas struk '" << namaBerkasStruk << "'.\n";
        return;
    }

    tulisIsiStruk(berkas, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
                  keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian);
    berkas.flush();
    berkas.close();
    cout << "[INFO] Nota resmi berhasil diekspor ke '" << namaBerkasStruk << "'\n";
}

int prosesPembayaranTunai(int totalTagihan) {
    int uangBayar = 0;
    while (true) {
        cout << "Masukkan Uang Tunai Pembayaran (Rp): ";
        if (!(cin >> uangBayar)) {
            if (cin.eof()) return totalTagihan;
            bersihkanBufferInput();
            cout << "[PERINGATAN] Nominal pembayaran harus berupa angka!\n";
            continue;
        }
        if (uangBayar < totalTagihan) {
            int selisihKurang = totalTagihan - uangBayar;
            cout << "[PERINGATAN] Uang kurang sebesar " << formatRupiah(selisihKurang)
                 << "! Silakan bayar pas atau lebih.\n";
            continue;
        }
        return uangBayar;
    }
}

// ============================================================================
// BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
// ============================================================================

int jalankanSesiTransaksi(int noPelanggan, vector<Barang>& etalase, const string& kasirBertugas) {
    cout << "\n>>> MEMULAI TRANSAKSI KONSUMEN #" << noPelanggan << " <<<\n";

    // Struktur pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
    vector<int> keranjangIndeks;
    vector<int> keranjangQty;
    vector<int> keranjangSubtotal;
    int jumlahProduk = static_cast<int>(etalase.size());

    while (true) {
        tampilkanEtalase(etalase);
        int pilihan = 0;
        cout << "Pilih Nomor Barang (1-" << jumlahProduk << ") atau 0 untuk Selesai: ";

        if (!(cin >> pilihan)) {
            if (cin.eof()) break;
            bersihkanBufferInput();
            cout << "[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-" << jumlahProduk << ".\n";
            continue;
        }

        if (pilihan == 0) {
            if (keranjangIndeks.empty()) {
                cout << "[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.\n";
                continue;
            }
            break;
        }

        if (pilihan < 1 || pilihan > jumlahProduk) {
            cout << "[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-" << jumlahProduk << ".\n";
            continue;
        }

        int idxBarang = pilihan - 1;
        // [Baru 3a10] Referensi (Barang&) menunjuk objek asli di etalase tanpa menyalin (no copy)
        Barang& target = etalase[static_cast<size_t>(idxBarang)];

        int qtyBeli = 0;
        cout << "Masukkan Kuantitas Beli untuk [" << target.getNama() << "]: ";
        if (!(cin >> qtyBeli)) {
            if (cin.eof()) break;
            bersihkanBufferInput();
            cout << "[PERINGATAN] Kuantitas harus berupa angka bulat positif!\n";
            continue;
        }

        if (qtyBeli <= 0) {
            cout << "[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.\n";
            continue;
        }

        int qtySudahDiKeranjang = hitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang);
        if (!target.isStokCukup(qtySudahDiKeranjang + qtyBeli)) {
            int sisaEfektif = target.getStok() - qtySudahDiKeranjang;
            cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target.getNama()
                 << "] adalah " << sisaEfektif << ".\n";
            continue;
        }

        keranjangIndeks.push_back(idxBarang);
        keranjangQty.push_back(qtyBeli);
        keranjangSubtotal.push_back(target.getHarga() * qtyBeli);
        cout << "[OK] " << qtyBeli << " unit [" << target.getNama()
             << "] berhasil dimasukkan ke keranjang belanja.\n";
    }

    if (keranjangIndeks.empty()) return 0;

    int totalTagihan = 0;
    for (int sub : keranjangSubtotal) {
        totalTagihan += sub;
    }

    cetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan);
    int uangBayar = prosesPembayaranTunai(totalTagihan);
    int uangKembalian = uangBayar - totalTagihan;

    // Mutasi stok in-place via referensi objek Barang& target
    for (size_t i = 0; i < keranjangIndeks.size(); i++) {
        Barang& target = etalase[static_cast<size_t>(keranjangIndeks[i])];
        target.kurangiStok(keranjangQty[i]);
    }

    string nomorTransaksi = buatNomorTransaksi(noPelanggan);
    string namaBerkasStruk = "struk_" + nomorTransaksi + ".txt";

    cout << "\n";
    tulisIsiStruk(cout, nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
                  keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian);
    eksporStrukKeBerkas(namaBerkasStruk, nomorTransaksi, kasirBertugas, etalase,
                        keranjangIndeks, keranjangQty, keranjangSubtotal,
                        totalTagihan, uangBayar, uangKembalian);
    return totalTagihan;
}

int konfirmasiPelangganBerikutnya() {
    int pilihan = 0;
    while (true) {
        cout << "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
        if (!(cin >> pilihan)) {
            if (cin.eof()) return 0;
            bersihkanBufferInput();
            cout << "[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.\n";
            continue;
        }
        if (pilihan == 0 || pilihan == 1) {
            return pilihan;
        }
        cout << "[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).\n";
    }
}

void cetakLaporanRekapitulasiShift(int totalPelanggan, int totalOmset, const vector<Barang>& etalase) {
    cout << "\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    cout << "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n";
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    cout << "Total Pelanggan Terlayani : " << totalPelanggan << " Orang\n";
    cout << "Total Omset Penjualan     : " << formatRupiah(totalOmset) << "\n";
    cout << "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
    cout << "| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |\n";
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);

    for (size_t i = 0; i < etalase.size(); i++) {
        const Barang& item = etalase[i];
        string statusStok = (item.getStok() <= BATAS_STOK_KRITIS) ? "STOK KRITIS" : "Aman";
        cout << "| " << right << setw(2) << (i + 1)
             << " | " << left << setw(6) << item.getKode()
             << " | " << left << setw(32) << item.getNama()
             << " | " << left << setw(18) << item.getKategori()
             << " | " << right << setw(9) << item.getStok()
             << " | " << left << setw(11) << statusStok << " |\n";
    }
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
}

// ============================================================================
// BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
// ============================================================================

int main() {
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 3a10";

    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    vector<Barang> etalase = inisialisasiEtalaseToko();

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
    return 0;
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan identitas developer & template identitas mahasiswa,
 *      mencetak Header Program, lalu memanggil inisialisasiEtalaseToko() untuk
 *      melahirkan 4 objek `Barang` ke dalam `std::vector<Barang> etalase`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan via jalankanSesiTransaksi():
 *      * Menampilkan etalase menggunakan delegasi `etalase[i].tampilkanBaris()`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan
 *        kecukupan stok langsung pada objek lewat `target.isStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar tidak kurang dari tagihan.
 *      * Memotong stok objek secara langsung di memori lewat `target.kurangiStok(qty)`.
 *      * Mencetak struk ke terminal dan mengekspornya ke `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS) dan
 *      tampilkanFooterProgram() menutup eksekusi program dengan tertib.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21):
 *    - `#include <vector>` (`std::vector<Barang>`):
 *      Berbeda dengan array statis C (`Barang etalase[4]`) yang ukurannya kaku
 *      saat kompilasi, `std::vector` menyimpan elemen objek secara berurutan di
 *      memori Heap dan mampu bertumbuh dinamis (seperti `ArrayList<Barang>` di
 *      Java atau `list` di Python) tanpa perlu manajemen `new[]`/`delete[]` manual.
 *    - `class`, `private:`, `public:` (Enkapsulasi & Data Hiding):
 *      Di C++, `class` menyembunyikan data internal di blok `private:` secara
 *      default. Kode di luar class (seperti `main`) tidak bisa menembak
 *      `target.stok = -99;`, melainkan harus lewat `setStok()` atau
 *      `kurangiStok()` yang memiliki logika pengaman (Guarding).
 *    - Konstruktor & Pointer `this->`:
 *      Di Java/C#/JS kita memakai titik (`this.kode`), sedangkan di C++ `this`
 *      berupa pointer menuju alamat objek aktif di memori, sehingga akses
 *      atributnya memakai operator panah (`this->kode`).
 *    - Method Read-Only (`const` Member Function):
 *      Penambahan `const` di belakang tanda kurung getter (misal `int getStok() const`)
 *      adalah kontrak tegas C++ agar compiler melarang method tersebut mengubah
 *      atribut objek, sekaligus membuatnya bisa dipanggil lewat `const Barang&`.
 *    - Value Semantics vs Reference Semantics (`Barang& target`):
 *      Secara default, `Barang target = etalase[i];` di C++ akan MENYALIN seluruh
 *      isi objek ke variabel Stack baru (berbeda dengan Java/Python yang otomatis
 *      berupa referensi). Jika memakai salinan, `target.kurangiStok()` tidak akan
 *      mengubah stok di `etalase`! Dengan menambahkan `&` (`Barang& target`),
 *      variabel menjadi alias langsung ke objek asli di dalam `vector` sehingga
 *      mutasi stok terjadi tepat sasaran (in-place).
 *    - `#include <algorithm>` (`std::max`) & `#include <limits>` (`numeric_limits`):
 *      `std::max(0, stok)` mencegah nilai minus saat objek dibuat, sedangkan
 *      `cin.ignore(numeric_limits<streamsize>::max(), '\n')` membuang sisa token
 *      sampah hingga baris baru jika user tidak sengaja mengetik huruf di input angka.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa Tanda `&` saat Mengambil Objek (`Barang target` vs `Barang& target`):
 *      Kesalahan paling sering pada transisi ke PBO C++! Tanpa `&`, stok di
 *      rekapitulasi akhir shift akan tetap utuh seperti awal karena yang dipotong
 *      hanyalah objek salinan sementara.
 *    - Lupa Titik Koma (`};`) di Akhir Deklarasi Class:
 *      Tidak seperti fungsi atau Java/Python, deklarasi `class Barang { ... };`
 *      di C++ WAJIB ditutup dengan tanda titik koma `;`.
 *    - Menyerobot Urutan Validasi `qty <= 0` vs `isStokCukup(qty)`:
 *      Karena `isStokCukup(0)` mengembalikan `false`, validasi `qty <= 0` harus
 *      diperiksa lebih dulu agar pesan kesalahannya akurat tentang kuantitas,
 *      bukan salah kaprah menyebut stok gudang habis.
 *    - Mengubah `std::vector` sambil Menahan Referensi `Barang&`:
 *      Jika `etalase.push_back()` dipanggil setelah `Barang& target` diambil,
 *      realokasi memori `vector` bisa membuat referensi lama tidak valid
 *      (dangling reference). Selalu isi seluruh katalog lebih dulu sebelum
 *      mengambil `Barang& target`.
 * ============================================================================
 */
