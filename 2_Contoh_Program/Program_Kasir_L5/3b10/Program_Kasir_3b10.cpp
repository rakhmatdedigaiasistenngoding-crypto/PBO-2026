/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (C++ BASELINE)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b10.cpp
 * Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)
 *
 * Deskripsi & Evolusi dari Versi 3a30 ke Versi 3b10:
 * Pada Versi 3b10, kita menerapkan Pewarisan (Inheritance) pada entitas Barang:
 * - Superclass 'Barang' dengan 5 atribut private (kode, nama, kategori, harga, stok).
 * - Subclass 'BarangKonsumsi : public Barang' menambah 'tanggalKadaluarsa'.
 * - Subclass 'BarangRumahTangga : public Barang' menambah 'kondisiKemasan'.
 * - ItemBelanja & Transaksi tidak berubah (menggunakan std::shared_ptr<Barang>
 *   sebagai mekanisme upcasting & polimorfisme virtual tampilkanDetail()).
 *
 * Catatan Edukasi Standar Penamaan Internasional (C++ Core Guidelines):
 * - Nama Class      : PascalCase -> BarangKonsumsi, BarangRumahTangga
 * - Method & Variabel: camelCase  -> tanggalKadaluarsa, isMendekatiKadaluarsa
 * - Konstanta       : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 * ============================================================================
 */

#include <algorithm>
#include <ctime>
#include <fstream>
#include <iomanip>
#include <iostream>
#include <limits>
#include <memory>
#include <sstream>
#include <string>
#include <vector>

using namespace std;

// ============================================================================
// SUPERCLASS: BARANG
// ============================================================================

class Barang {
private:
    string kode;
    string nama;
    string kategori;
    int harga;
    int stok;

public:
    static string formatRupiah(long long nominal) {
        if (nominal == 0) return "0";
        bool negatif = nominal < 0;
        unsigned long long nilai = negatif ? static_cast<unsigned long long>(-nominal)
                                           : static_cast<unsigned long long>(nominal);
        string teks = to_string(nilai);
        string hasil;
        int hitung = 0;
        for (int i = static_cast<int>(teks.length()) - 1; i >= 0; --i) {
            hasil.push_back(teks[i]);
            hitung++;
            if (hitung % 3 == 0 && i > 0) {
                hasil.push_back('.');
            }
        }
        reverse(hasil.begin(), hasil.end());
        return negatif ? ("-" + hasil) : hasil;
    }

    Barang(const string& kode, const string& nama, const string& kategori, int harga, int stok)
        : kode(kode), nama(nama), kategori(kategori),
          harga(max(0, harga)), stok(max(0, stok)) {}

    virtual ~Barang() = default;

    string getKode() const { return kode; }
    string getNama() const { return nama; }
    string getKategori() const { return kategori; }
    int getHarga() const { return harga; }
    int getStok() const { return stok; }

    void setStok(int stokBaru) {
        if (stokBaru >= 0) stok = stokBaru;
    }

    bool isStokCukup(int kuantitas) const {
        return kuantitas > 0 && kuantitas <= stok;
    }

    void kurangiStok(int kuantitas) {
        if (isStokCukup(kuantitas)) stok -= kuantitas;
    }

    virtual string getJenisSubclass() const { return "Barang"; }

    void tampilkanBaris(int noUrut) const {
        cout << "| " << setw(2) << right << noUrut
             << " | " << setw(6) << left << kode
             << " | " << setw(40) << left << nama
             << " | " << setw(18) << left << kategori
             << " | " << setw(17) << left << getJenisSubclass()
             << " | Rp " << setw(9) << right << formatRupiah(harga)
             << " | " << setw(4) << right << stok << " |\n";
    }

    virtual void tampilkanDetail() const {
        cout << "Kode            : " << kode << "\n"
             << "Nama            : " << nama << "\n"
             << "Kategori        : " << kategori << "\n"
             << "Harga           : Rp " << formatRupiah(harga) << " (Stok: " << stok << ")\n";
    }
};

// ============================================================================
// SUBCLASS 1: BARANGKONSUMSI
// ============================================================================

class BarangKonsumsi : public Barang {
private:
    string tanggalKadaluarsa; // Format: "dd-mm-yyyy"

public:
    // Konstruktor memanggil konstruktor superclass Barang via member initializer list
    BarangKonsumsi(const string& kode, const string& nama, const string& kategori,
                   int harga, int stok, const string& tanggalKadaluarsa)
        : Barang(kode, nama, kategori, harga, stok),
          tanggalKadaluarsa(tanggalKadaluarsa) {}

    string getTanggalKadaluarsa() const { return tanggalKadaluarsa; }

    bool isMendekatiKadaluarsa(int sisaHariAmbang) const {
        int d = 0, m = 0, y = 0;
        char sep1 = 0, sep2 = 0;
        istringstream iss(tanggalKadaluarsa);
        if (!(iss >> d >> sep1 >> m >> sep2 >> y) || sep1 != '-' || sep2 != '-' ||
            d < 1 || d > 31 || m < 1 || m > 12 || y < 1900) {
            return false;
        }
        tm tmExp = {};
        tmExp.tm_mday = d;
        tmExp.tm_mon = m - 1;
        tmExp.tm_year = y - 1900;
        time_t waktuExp = mktime(&tmExp);
        if (waktuExp == -1) return false;

        time_t sekarang = time(nullptr);
        tm* tmNow = localtime(&sekarang);
        tmNow->tm_hour = 0;
        tmNow->tm_min = 0;
        tmNow->tm_sec = 0;
        time_t hariIni = mktime(tmNow);

        double selisihDetik = difftime(waktuExp, hariIni);
        long long sisaHari = static_cast<long long>(selisihDetik / 86400.0);
        return sisaHari <= sisaHariAmbang;
    }

    string getJenisSubclass() const override { return "BarangKonsumsi"; }

    void tampilkanDetail() const override {
        Barang::tampilkanDetail();
        cout << "Tgl. Kadaluarsa : " << tanggalKadaluarsa << "\n";
        if (isMendekatiKadaluarsa(30)) {
            cout << "[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!\n";
        }
    }
};

// ============================================================================
// SUBCLASS 2: BARANGRUMAHTANGGA
// ============================================================================

class BarangRumahTangga : public Barang {
private:
    string kondisiKemasan;

    static bool isKondisiValid(const string& kondisi) {
        return kondisi == "BAIK" || kondisi == "RUSAK_RINGAN" || kondisi == "RUSAK_BERAT";
    }

public:
    BarangRumahTangga(const string& kode, const string& nama, const string& kategori,
                      int harga, int stok, const string& kondisiKemasan)
        : Barang(kode, nama, kategori, harga, stok),
          kondisiKemasan(isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK") {}

    string getKondisiKemasan() const { return kondisiKemasan; }

    void setKondisiKemasan(const string& kondisi) {
        if (isKondisiValid(kondisi)) {
            kondisiKemasan = kondisi;
        }
    }

    string getJenisSubclass() const override { return "BarangRumahTangga"; }

    void tampilkanDetail() const override {
        Barang::tampilkanDetail();
        cout << "Kondisi Kemasan : " << kondisiKemasan << "\n";
    }
};

// ============================================================================
// CLASS 3: ITEMBELANJA (TIDAK BERUBAH DARI 3a30)
// ============================================================================

class ItemBelanja {
private:
    shared_ptr<Barang> barang;
    int kuantitas;

public:
    ItemBelanja(shared_ptr<Barang> barang, int kuantitas)
        : barang(std::move(barang)), kuantitas(max(0, kuantitas)) {}

    shared_ptr<Barang> getBarang() const { return barang; }
    int getKuantitas() const { return kuantitas; }

    int hitungSubtotal() const {
        return barang ? (barang->getHarga() * kuantitas) : 0;
    }

    void tampilkanBarisItem(int noUrut) const {
        if (!barang) return;
        cout << noUrut << ". " << setw(40) << left << barang->getNama()
             << " x " << setw(3) << right << kuantitas
             << " @ Rp " << setw(7) << right << Barang::formatRupiah(barang->getHarga())
             << " = Rp " << setw(9) << right << Barang::formatRupiah(hitungSubtotal()) << "\n";
    }
};

// ============================================================================
// CLASS 4: TRANSAKSI (TIDAK BERUBAH DARI 3a30)
// ============================================================================

class Transaksi {
private:
    const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    const string VERSI_PROGRAM   = "Versi 3b10";
    const string namaMahasiswa   = "Budi Santoso";
    const string npmMahasiswa    = "22081010099";
    const string kelasMahasiswa  = "IF-26-PBO";

    string noTransaksi;
    vector<ItemBelanja> daftarItem;
    int uangBayar = 0;

    vector<string> buatRingkasanPembayaran() const {
        return {
            "Total Tagihan         : Rp " + Barang::formatRupiah(hitungTotalTagihan()),
            "Uang Dibayar          : Rp " + Barang::formatRupiah(uangBayar),
            "Uang Kembalian        : Rp " + Barang::formatRupiah(hitungKembalian())
        };
    }

public:
    explicit Transaksi(const string& noTransaksi) : noTransaksi(noTransaksi) {}

    string getNoTransaksi() const { return noTransaksi; }
    int getUangBayar() const { return uangBayar; }
    void setUangBayar(int nominal) { uangBayar = (nominal >= 0) ? nominal : 0; }
    bool isKeranjangKosong() const { return daftarItem.empty(); }

    bool tambahItem(const shared_ptr<Barang>& barang, int kuantitas) {
        if (!barang || kuantitas <= 0) return false;
        int totalQty = kuantitas;
        for (const auto& item : daftarItem) {
            if (item.getBarang() == barang) totalQty += item.getKuantitas();
        }
        if (!barang->isStokCukup(totalQty)) return false;
        daftarItem.emplace_back(barang, kuantitas);
        return true;
    }

    int hitungTotalTagihan() const {
        int total = 0;
        for (const auto& item : daftarItem) total += item.hitungSubtotal();
        return total;
    }

    bool isPembayaranCukup() const {
        return !daftarItem.empty() && uangBayar >= hitungTotalTagihan();
    }

    int hitungKembalian() const {
        int total = hitungTotalTagihan();
        return (uangBayar >= total) ? (uangBayar - total) : 0;
    }

    void prosesPelunasan() {
        if (!isPembayaranCukup()) return;
        for (const auto& item : daftarItem) {
            if (item.getBarang()) item.getBarang()->kurangiStok(item.getKuantitas());
        }
    }

    void cetakRingkasanKeranjang() const {
        cout << "\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):\n"
             << string(78, '-') << "\n";
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i) + 1);
        }
        cout << string(78, '-') << "\n"
             << "TOTAL TAGIHAN BELANJA : Rp " << Barang::formatRupiah(hitungTotalTagihan()) << "\n";
    }

    void cetakStruk() const {
        cout << "\n" << string(78, '=') << "\n"
             << "                    STRUK PEMBELIAN WARUNG MAKMUR JAYA\n"
             << string(78, '=') << "\n"
             << "No. Transaksi         : " << noTransaksi << "\n"
             << "Waktu Transaksi       : 30/11/2026 14:00 WIB\n"
             << string(78, '-') << "\n";
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i) + 1);
        }
        cout << string(78, '-') << "\n";
        for (const auto& b : buatRingkasanPembayaran()) cout << b << "\n";
        cout << string(78, '=') << "\n";
    }

    void eksporNotaBerkas(const string& namaBerkas) const {
        ofstream berkas(namaBerkas, ios::binary);
        if (!berkas) {
            cout << "[PERINGATAN] Gagal menulis nota ke berkas '" << namaBerkas << "'.\n";
            return;
        }
        berkas << string(78, '=') << "\n"
               << "                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n"
               << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n"
               << string(78, '=') << "\n"
               << "No. Transaksi         : " << noTransaksi << "\n"
               << "Waktu Transaksi       : 30/11/2026 14:00 WIB\n"
               << "Kasir / Engine        : PBO " << VERSI_PROGRAM << " (Pewarisan: BarangKonsumsi & BarangRumahTangga)\n"
               << "Identitas             : " << NAMA_PENGEMBANG << " | "
               << namaMahasiswa << " (" << npmMahasiswa << " / " << kelasMahasiswa << ")\n"
               << string(78, '-') << "\n";
        berkas << setw(40) << left << "Nama Barang" << "| " << setw(3) << right << "Qty"
               << " | " << setw(12) << left << "Harga" << " | " << setw(13) << left << "Subtotal" << "\n"
               << string(78, '-') << "\n";
        for (const auto& item : daftarItem) {
            auto b = item.getBarang();
            if (!b) continue;
            berkas << setw(40) << left << b->getNama()
                   << "| " << setw(3) << right << item.getKuantitas()
                   << " | Rp " << setw(9) << right << Barang::formatRupiah(b->getHarga())
                   << " | Rp " << setw(10) << right << Barang::formatRupiah(item.hitungSubtotal()) << "\n";
        }
        berkas << string(78, '-') << "\n";
        for (const auto& b : buatRingkasanPembayaran()) berkas << b << "\n";
        berkas << string(78, '=') << "\n"
               << "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n"
               << "                      Terima Kasih Atas Kunjungan Anda!\n";
        cout << "[INFO] Nota resmi berhasil diekspor ke '" << namaBerkas << "'\n";
    }
};

// ============================================================================
// CLASS 5: KASIR
// ============================================================================

class Kasir {
private:
    const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    const string VERSI_PROGRAM   = "Versi 3b10";
    const string namaMahasiswa   = "Budi Santoso";
    const string npmMahasiswa    = "22081010099";
    const string kelasMahasiswa  = "IF-26-PBO";

    static constexpr int INPUT_VALID   = 1;
    static constexpr int INPUT_INVALID = 0;
    static constexpr int INPUT_EOF     = -1;

    string prefixTransaksi;
    vector<shared_ptr<Barang>> etalase;
    int totalPelangganTerlayani = 0;
    int totalOmsetShift = 0;

    void inisialisasiKatalog() {
        etalase.clear();
        shared_ptr<Barang> b1 = make_shared<BarangRumahTangga>(
            "BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "BAIK");
        shared_ptr<Barang> b2 = make_shared<BarangKonsumsi>(
            "BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "15-06-2027");
        shared_ptr<Barang> b3 = make_shared<BarangRumahTangga>(
            "BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN");
        shared_ptr<Barang> b4 = make_shared<BarangKonsumsi>(
            "BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "05-12-2026");

        etalase.push_back(b1);
        etalase.push_back(b2);
        etalase.push_back(b3);
        etalase.push_back(b4);
    }

    string buatNomorTransaksi(int urutan) const {
        ostringstream oss;
        oss << prefixTransaksi << setw(3) << setfill('0') << urutan;
        return oss.str();
    }

    int bacaBilanganBulat(int& hasil) {
        if (cin >> hasil) return INPUT_VALID;
        if (cin.eof()) return INPUT_EOF;
        cin.clear();
        cin.ignore(numeric_limits<streamsize>::max(), '\n');
        return INPUT_INVALID;
    }

    bool konfirmasiLanjutSesi() {
        cout << "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
        int input = 0;
        if (bacaBilanganBulat(input) != INPUT_VALID) return false;
        return input == 1;
    }

public:
    explicit Kasir(const string& prefixTransaksi) : prefixTransaksi(prefixTransaksi) {
        inisialisasiKatalog();
    }

    void tampilkanHeaderProgram() const {
        cout << string(80, '=') << "\n"
             << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)\n"
             << "        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)\n"
             << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n"
             << string(80, '=') << "\n"
             << "Identitas Pengembang : " << NAMA_PENGEMBANG << "\n"
             << string(80, '-') << "\n"
             << "Identitas Mahasiswa  :\n"
             << "Nama          : " << namaMahasiswa << "\n"
             << "NPM           : " << npmMahasiswa << "\n"
             << "Kelas         : " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(80, '-') << "\n";
    }

    void tampilkanFooterProgram() const {
        cout << string(80, '=') << "\n"
             << "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n"
             << "         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.\n"
             << "Pengembang : " << NAMA_PENGEMBANG << "\n"
             << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa
             << " | Kelas: " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(80, '=') << "\n";
    }

    void tampilkanDetailKatalog() const {
        cout << "\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override tampilkanDetail):\n"
             << string(80, '-') << "\n";
        for (const auto& b : etalase) {
            b->tampilkanDetail();
            cout << string(80, '-') << "\n";
        }
    }

    void tampilkanTabelEtalase() const {
        cout << "\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):\n"
             << string(114, '-') << "\n"
             << "| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |\n"
             << string(114, '-') << "\n";
        for (size_t i = 0; i < etalase.size(); ++i) {
            etalase[i]->tampilkanBaris(static_cast<int>(i) + 1);
        }
        cout << string(114, '-') << "\n";
    }

    int prosesSatuPelanggan(int noUrutTransaksi) {
        cout << "\n>>> MEMULAI TRANSAKSI KONSUMEN #" << noUrutTransaksi << " <<<\n";
        Transaksi trx(buatNomorTransaksi(noUrutTransaksi));

        while (true) {
            tampilkanTabelEtalase();
            cout << "Pilih Nomor Barang (1-" << etalase.size() << ") atau 0 untuk Selesai: ";
            int pilihan = 0;
            int status = bacaBilanganBulat(pilihan);
            if (status == INPUT_EOF) return 0;
            if (status == INPUT_INVALID) {
                cout << "[GALAT] Nomor produk tidak valid! Masukkan angka bulat.\n";
                continue;
            }
            if (pilihan == 0) {
                if (trx.isKeranjangKosong()) {
                    cout << "[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.\n";
                    continue;
                }
                break;
            }
            if (pilihan < 1 || pilihan > static_cast<int>(etalase.size())) {
                cout << "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan " << etalase.size() << ".\n";
                continue;
            }

            auto target = etalase[pilihan - 1];
            cout << "Masukkan Kuantitas Beli untuk [" << target->getNama() << "]: ";
            int qty = 0;
            int statusQty = bacaBilanganBulat(qty);
            if (statusQty == INPUT_EOF) return 0;
            if (statusQty == INPUT_INVALID || qty <= 0) {
                cout << "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }
            if (!trx.tambahItem(target, qty)) {
                cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                     << "] adalah " << target->getStok() << ".\n";
                continue;
            }
            cout << "[OK] " << qty << " unit [" << target->getNama() << "] berhasil dimasukkan ke keranjang belanja.\n";
        }

        trx.cetakRingkasanKeranjang();

        while (true) {
            cout << "\nMasukkan Uang Tunai Pembayaran (Rp): ";
            int bayar = 0;
            int statusBayar = bacaBilanganBulat(bayar);
            if (statusBayar == INPUT_EOF) return 0;
            if (statusBayar == INPUT_INVALID) {
                cout << "[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.\n";
                continue;
            }
            if (bayar < 0) {
                cout << "[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.\n";
                continue;
            }
            trx.setUangBayar(bayar);
            if (trx.isPembayaranCukup()) break;
            int kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
            cout << "[PERINGATAN] Uang kurang sebesar Rp " << Barang::formatRupiah(kekurangan)
                 << "! Silakan bayar pas atau lebih.\n";
        }

        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");
        return trx.hitungTotalTagihan();
    }

    void tampilkanRekapitulasiShift() const {
        cout << "\n" << string(80, '=') << "\n"
             << "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n"
             << string(80, '=') << "\n"
             << "Total Pelanggan Terlayani : " << totalPelangganTerlayani << " Orang\n"
             << "Total Omset Penjualan     : Rp " << Barang::formatRupiah(totalOmsetShift) << "\n"
             << "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n"
             << string(91, '-') << "\n"
             << "| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |\n"
             << string(91, '-') << "\n";
        for (size_t i = 0; i < etalase.size(); ++i) {
            const auto& b = etalase[i];
            cout << "| " << setw(2) << right << (i + 1)
                 << " | " << setw(6) << left << b->getKode()
                 << " | " << setw(40) << left << b->getNama()
                 << " | " << setw(18) << left << b->getKategori()
                 << " | " << setw(9) << right << b->getStok() << " |\n";
        }
        cout << string(91, '-') << "\n";
    }

    void jalankanShift() {
        tampilkanHeaderProgram();
        tampilkanDetailKatalog();
        do {
            totalPelangganTerlayani++;
            totalOmsetShift += prosesSatuPelanggan(totalPelangganTerlayani);
        } while (konfirmasiLanjutSesi());
        tampilkanRekapitulasiShift();
        tampilkanFooterProgram();
    }
};

// ============================================================================
// FUNGSI MAIN (ULTRA-CLEAN)
// ============================================================================

int main() {
    Kasir kasir("TRX261130-");
    kasir.jalankanShift();
    return 0;
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * - Di C++, pewarisan publik ditulis 'class Subclass : public Superclass'.
 * - Keyword 'virtual' pada 'tampilkanDetail()' di superclass 'Barang' wajib
 *   dipasang agar pemanggilan melalui pointer/shared_ptr<Barang> tetap
 *   memilih implementasi subclass (dynamic dispatch).
 * - Destruktor virtual ('virtual ~Barang() = default;') wajib ada pada
 *   superclass yang memiliki method virtual agar pembersihan memori aman.
 * ============================================================================
 */
