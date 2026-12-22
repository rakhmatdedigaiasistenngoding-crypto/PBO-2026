/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c10 (C++)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c10.cpp
 * Versi Program : Versi 3c10 (Polimorfisme Statis: Method & Constructor Overloading)
 *
 * Deskripsi & Evolusi dari Versi 3b20 ke Versi 3c10:
 * Pada Versi 3c10 ini, kita masuk ke pilar Polimorfisme Statis (Compile-Time
 * Polymorphism) melalui dua mekanisme Overloading di C++17:
 * 1. Constructor Overloading via Constructor Delegation (`: Kelas(...)`):
 *    - `BarangRumahTangga` punya 2 konstruktor: lengkap (6 parameter) dan
 *      ringkas (5 parameter -> otomatis mendelegasikan `kondisiKemasan = "BAIK"`).
 *    - `PelangganMember` punya 2 konstruktor: lengkap (4 parameter) dan
 *      member baru (3 parameter -> otomatis mendelegasikan `poinAwal = 0`).
 * 2. Method Overloading pada `Transaksi::tambahItem(...)`:
 *    - `tambahItem(Barang* barang, int kuantitas)` : tambah barang + qty.
 *    - `tambahItem(Barang* barang)`                : mode cepat 1 unit (qty = 1).
 *    - `tambahItem(const string& kode, int qty, const vector<unique_ptr<Barang>>& etalase)` : scan SKU.
 * 3. Katalog Master Dosen (4 Produk Acak Baru Non-Sekuensial):
 *    - BRG02 : Minyak Goreng Sawit 2 L               (BarangKonsumsi, 10-09-2027)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g  (BarangRumahTangga, overload 5 arg)
 *    - BRG08 : Susu Kental Manis Putih 370 g         (BarangKonsumsi, 22-11-2026)
 *    - BRG14 : Saus Sambal Ekstra Pedas Botol 335 ml (BarangKonsumsi, 05-06-2027)
 *
 * Standar Penamaan Internasional (C++ Core Guidelines / Google C++ Style):
 * - Class : PascalCase (`BarangRumahTangga`, `PelangganMember`, `Transaksi`)
 * - Method/Atribut : camelCase (`tambahItem`, `cariBarangByKode`, `poinAwal`)
 * - Konstanta : UPPER_SNAKE_CASE (`RUPIAH_PER_POIN`, `MIN_REDEEM_POIN`)
 * ============================================================================
 */

#include <algorithm>
#include <cctype>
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
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA
// ============================================================================

class Barang {
protected:
    string kode;
    string nama;
    string kategori;
    int harga;
    int stok;

    static string formatRupiah(long long nominal) {
        if (nominal == 0) {
            return "0";
        }
        bool negatif = nominal < 0;
        unsigned long long nilai = negatif
                ? static_cast<unsigned long long>(-(nominal + 1)) + 1ULL
                : static_cast<unsigned long long>(nominal);
        string teksAngka = to_string(nilai);
        string hasilTerbalik;
        int penghitungDigit = 0;

        for (int i = static_cast<int>(teksAngka.size()) - 1; i >= 0; --i) {
            hasilTerbalik.push_back(teksAngka[i]);
            penghitungDigit++;
            if (penghitungDigit % 3 == 0 && i > 0) {
                hasilTerbalik.push_back('.');
            }
        }
        reverse(hasilTerbalik.begin(), hasilTerbalik.end());
        return negatif ? ("-" + hasilTerbalik) : hasilTerbalik;
    }

public:
    Barang(const string& kode, const string& nama, const string& kategori, int harga, int stok)
        : kode(kode),
          nama(nama),
          kategori(kategori),
          harga(max(0, harga)),
          stok(max(0, stok)) {}

    virtual ~Barang() = default;

    string getKode() const { return kode; }
    string getNama() const { return nama; }
    string getKategori() const { return kategori; }
    int getHarga() const { return harga; }
    int getStok() const { return stok; }

    void setStok(int stokBaru) {
        if (stokBaru >= 0) {
            stok = stokBaru;
        }
    }

    bool isStokCukup(int kuantitas) const {
        return kuantitas > 0 && kuantitas <= stok;
    }

    void kurangiStok(int kuantitas) {
        if (isStokCukup(kuantitas)) {
            stok -= kuantitas;
        }
    }

    virtual string getJenisSubclass() const { return "Barang"; }

    void tampilkanBaris(int noUrut) const {
        cout << "| " << right << setw(2) << noUrut << " | "
             << left << setw(6) << kode << " | "
             << left << setw(44) << nama << " | "
             << left << setw(18) << kategori << " | "
             << left << setw(17) << getJenisSubclass() << " | "
             << "Rp " << right << setw(9) << formatRupiah(harga) << " | "
             << right << setw(4) << stok << " |\n";
    }

    virtual void tampilkanDetail() const {
        cout << "Kode            : " << kode << "\n"
             << "Nama            : " << nama << "\n"
             << "Kategori        : " << kategori << "\n"
             << "Harga           : Rp " << formatRupiah(harga) << " (Stok: " << stok << ")\n";
    }

    static string formatNominalRupiah(long long nominal) {
        return formatRupiah(nominal);
    }
};

class BarangKonsumsi : public Barang {
private:
    string tanggalKadaluarsa;

public:
    BarangKonsumsi(const string& kode, const string& nama, const string& kategori,
                   int harga, int stok, const string& tanggalKadaluarsa)
        : Barang(kode, nama, kategori, harga, stok),
          tanggalKadaluarsa(tanggalKadaluarsa) {}

    string getTanggalKadaluarsa() const { return tanggalKadaluarsa; }

    bool isMendekatiKadaluarsa(int sisaHariAmbang) const {
        int hari = 0, bulan = 0, tahun = 0;
        char sep1 = 0, sep2 = 0;
        istringstream iss(tanggalKadaluarsa);
        if (!(iss >> hari >> sep1 >> bulan >> sep2 >> tahun) || sep1 != '-' || sep2 != '-') {
            return false;
        }
        tm tmExp = {};
        tmExp.tm_mday = hari;
        tmExp.tm_mon = bulan - 1;
        tmExp.tm_year = tahun - 1900;
        time_t waktuExp = mktime(&tmExp);
        if (waktuExp == -1) {
            return false;
        }
        time_t sekarang = time(nullptr);
        tm* tmNow = localtime(&sekarang);
        if (tmNow == nullptr) {
            return false;
        }
        tmNow->tm_hour = 0;
        tmNow->tm_min = 0;
        tmNow->tm_sec = 0;
        time_t waktuHariIni = mktime(tmNow);
        double selisihHari = difftime(waktuExp, waktuHariIni) / 86400.0;
        return selisihHari <= static_cast<double>(sisaHariAmbang);
    }

    string getJenisSubclass() const override { return "BarangKonsumsi"; }

    void tampilkanDetail() const override {
        cout << "[Konsumsi] " << kode << " - " << nama << "\n"
             << "Kategori        : " << kategori
             << " | Harga: Rp " << formatRupiah(harga) << " | Stok: " << stok << "\n"
             << "Tgl. Kadaluarsa : " << tanggalKadaluarsa << "\n";
        if (isMendekatiKadaluarsa(30)) {
            cout << "[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!\n";
        }
    }
};

class BarangRumahTangga : public Barang {
private:
    string kondisiKemasan;

    static bool isKondisiValid(const string& kondisi) {
        return kondisi == "BAIK" || kondisi == "RUSAK_RINGAN" || kondisi == "RUSAK_BERAT";
    }

public:
    // Konstruktor #1 (Lengkap — 6 parameter)
    BarangRumahTangga(const string& kode, const string& nama, const string& kategori,
                      int harga, int stok, const string& kondisiKemasan)
        : Barang(kode, nama, kategori, harga, stok),
          kondisiKemasan(isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK") {}

    // Konstruktor #2 (CONSTRUCTOR OVERLOADING — 5 parameter, default kondisiKemasan = "BAIK")
    // Menggunakan delegating constructor `: BarangRumahTangga(...)` (fitur C++11/C++17) agar validasi satu pintu!
    BarangRumahTangga(const string& kode, const string& nama, const string& kategori,
                      int harga, int stok)
        : BarangRumahTangga(kode, nama, kategori, harga, stok, "BAIK") {}

    string getKondisiKemasan() const { return kondisiKemasan; }

    void setKondisiKemasan(const string& kondisi) {
        if (isKondisiValid(kondisi)) {
            kondisiKemasan = kondisi;
        }
    }

    string getJenisSubclass() const override { return "BarangRumahTangga"; }

    void tampilkanDetail() const override {
        cout << "[Rumah Tangga] " << kode << " - " << nama << "\n"
             << "Kategori        : " << kategori
             << " | Harga: Rp " << formatRupiah(harga) << " | Stok: " << stok << "\n"
             << "Kondisi Kemasan : " << kondisiKemasan << "\n";
    }
};

// ============================================================================
// HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

class Pelanggan {
protected:
    string idPelanggan;
    string namaPelanggan;

public:
    Pelanggan(const string& idPelanggan, const string& namaPelanggan)
        : idPelanggan(idPelanggan), namaPelanggan(namaPelanggan) {}

    virtual ~Pelanggan() = default;

    string getIdPelanggan() const { return idPelanggan; }
    string getNamaPelanggan() const { return namaPelanggan; }

    virtual string getJenisPelanggan() const { return "Pelanggan"; }
    virtual int hitungPoinBaru(int /*totalBelanja*/) const { return 0; }
    virtual int prosesPoinBelanja(int /*totalBelanja*/) { return 0; }

    virtual string getRingkasanStatus() const {
        return namaPelanggan + " [" + getJenisPelanggan() + "]";
    }

    virtual void tampilkanInfo() const {
        cout << idPelanggan << " | " << namaPelanggan << " | Tipe: " << getJenisPelanggan() << "\n";
    }
};

class PelangganReguler : public Pelanggan {
public:
    PelangganReguler(const string& idPelanggan, const string& namaPelanggan)
        : Pelanggan(idPelanggan, namaPelanggan) {}

    string getJenisPelanggan() const override { return "Reguler"; }
    int hitungPoinBaru(int /*totalBelanja*/) const override { return 0; }

    void tampilkanInfo() const override {
        cout << "| " << left << setw(8) << idPelanggan << " | "
             << left << setw(16) << namaPelanggan << " | "
             << left << setw(10) << "Reguler" << " | "
             << left << setw(14) << "-" << " | "
             << right << setw(10) << "0 poin" << " |\n";
    }
};

class PelangganMember : public Pelanggan {
public:
    static const int RUPIAH_PER_POIN = 100;
    static const int MIN_REDEEM_POIN = 1000;

private:
    string noMember;
    int poin;

public:
    // Konstruktor #1 (Lengkap — 4 parameter untuk member lama dengan saldo poin awal)
    PelangganMember(const string& idPelanggan, const string& namaPelanggan,
                    const string& noMember, int poinAwal)
        : Pelanggan(idPelanggan, namaPelanggan),
          noMember(noMember),
          poin(max(0, poinAwal)) {}

    // Konstruktor #2 (CONSTRUCTOR OVERLOADING — 3 parameter untuk member baru, default poin = 0)
    // Mendelegasikan inisialisasi ke Konstruktor #1 agar tidak terjadi duplikasi logika.
    PelangganMember(const string& idPelanggan, const string& namaPelanggan,
                    const string& noMember)
        : PelangganMember(idPelanggan, namaPelanggan, noMember, 0) {}

    string getNoMember() const { return noMember; }
    int getPoin() const { return poin; }

    string getJenisPelanggan() const override { return "Member"; }

    int hitungPoinBaru(int totalBelanja) const override {
        return max(0, totalBelanja) / RUPIAH_PER_POIN;
    }

    int prosesPoinBelanja(int totalBelanja) override {
        int poinBaru = hitungPoinBaru(totalBelanja);
        poin += poinBaru;
        return poinBaru;
    }

    string getRingkasanStatus() const override {
        return namaPelanggan + " [Member: " + noMember
                + " | Saldo Poin: " + Barang::formatNominalRupiah(poin) + " poin]";
    }

    void tampilkanInfo() const override {
        cout << "| " << left << setw(8) << idPelanggan << " | "
             << left << setw(16) << namaPelanggan << " | "
             << left << setw(10) << "Member" << " | "
             << left << setw(14) << noMember << " | "
             << right << setw(5) << Barang::formatNominalRupiah(poin) << " poin |\n";
    }
};

// ============================================================================
// ITEMBELANJA & TRANSAKSI (METHOD OVERLOADING TAMBAHITEM)
// ============================================================================

class ItemBelanja {
private:
    Barang* barang;
    int kuantitas;

public:
    ItemBelanja(Barang* barang, int kuantitas)
        : barang(barang), kuantitas(max(1, kuantitas)) {}

    Barang* getBarang() const { return barang; }
    int getKuantitas() const { return kuantitas; }

    int hitungSubtotal() const {
        if (barang == nullptr) {
            return 0;
        }
        return barang->getHarga() * kuantitas;
    }

    void tampilkanBarisItem(int noUrut) const {
        if (barang == nullptr) {
            return;
        }
        cout << noUrut << ". " << left << setw(42) << barang->getNama()
             << " x " << right << setw(3) << kuantitas
             << " @ Rp " << right << setw(7) << Barang::formatNominalRupiah(barang->getHarga())
             << " = Rp " << right << setw(9) << Barang::formatNominalRupiah(hitungSubtotal()) << "\n";
    }
};

class Transaksi {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3c10";
    static inline const string namaMahasiswa   = "Budi Santoso";
    static inline const string npmMahasiswa    = "22081010099";
    static inline const string kelasMahasiswa  = "IF-26-PBO";

    string noTransaksi;
    Pelanggan* pelanggan;
    vector<ItemBelanja> daftarItem;
    int uangBayar;
    int poinDidapat;

    static string trimTeks(const string& teks) {
        size_t awal = 0;
        while (awal < teks.size() && isspace(static_cast<unsigned char>(teks[awal]))) {
            ++awal;
        }
        size_t akhir = teks.size();
        while (akhir > awal && isspace(static_cast<unsigned char>(teks[akhir - 1]))) {
            --akhir;
        }
        return teks.substr(awal, akhir - awal);
    }

    static bool samaTanpaBedaKapital(const string& a, const string& b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (size_t i = 0; i < a.size(); ++i) {
            if (tolower(static_cast<unsigned char>(a[i]))
                    != tolower(static_cast<unsigned char>(b[i]))) {
                return false;
            }
        }
        return true;
    }

    vector<string> buatRingkasanPembayaran() const {
        vector<string> baris;
        baris.push_back("Total Tagihan         : Rp " + Barang::formatNominalRupiah(hitungTotalTagihan()));
        baris.push_back("Uang Dibayar          : Rp " + Barang::formatNominalRupiah(uangBayar));
        baris.push_back("Uang Kembalian        : Rp " + Barang::formatNominalRupiah(hitungKembalian()));
        baris.push_back("Poin Transaksi Ini    : +" + Barang::formatNominalRupiah(poinDidapat) + " poin");
        if (pelanggan != nullptr) {
            baris.push_back("Status Pelanggan      : " + pelanggan->getRingkasanStatus());
        }
        return baris;
    }

public:
    Transaksi(const string& noTransaksi, Pelanggan* pelanggan)
        : noTransaksi(noTransaksi), pelanggan(pelanggan), uangBayar(0), poinDidapat(0) {}

    // Helper pencarian SKU (case-insensitive) — dipakai ulang agar tidak ada duplikasi loop
    static Barang* cariBarangByKode(const string& kodeBarang, const vector<unique_ptr<Barang>>& etalase) {
        string kodeNormal = trimTeks(kodeBarang);
        if (kodeNormal.empty()) {
            return nullptr;
        }
        for (const auto& b : etalase) {
            if (b != nullptr && samaTanpaBedaKapital(b->getKode(), kodeNormal)) {
                return b.get();
            }
        }
        return nullptr;
    }

    string getNoTransaksi() const { return noTransaksi; }
    int getUangBayar() const { return uangBayar; }

    void setUangBayar(int nominal) { uangBayar = (nominal >= 0) ? nominal : 0; }
    bool isKeranjangKosong() const { return daftarItem.empty(); }

    int hitungQtyDiKeranjang(const Barang* barang) const {
        int total = 0;
        for (const auto& item : daftarItem) {
            if (item.getBarang() == barang) {
                total += item.getKuantitas();
            }
        }
        return total;
    }

    // METHOD OVERLOAD #1: Tambah item berdasarkan objek Barang* & kuantitas eksplisit
    bool tambahItem(Barang* barang, int kuantitas) {
        if (barang == nullptr || kuantitas <= 0) {
            return false;
        }
        int totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(barang);
        if (!barang->isStokCukup(totalQtyBarangIni)) {
            return false;
        }
        daftarItem.emplace_back(barang, kuantitas);
        return true;
    }

    // METHOD OVERLOAD #2: Mode cepat 1 unit (otomatis mendelegasikan kuantitas = 1)
    bool tambahItem(Barang* barang) {
        return tambahItem(barang, 1);
    }

    // METHOD OVERLOAD #3: Scan kode SKU (cari di etalase case-insensitive lalu delegasi ke #1)
    bool tambahItem(const string& kodeBarang, int kuantitas, const vector<unique_ptr<Barang>>& etalase) {
        Barang* target = cariBarangByKode(kodeBarang, etalase);
        if (target == nullptr) {
            return false;
        }
        return tambahItem(target, kuantitas);
    }

    int hitungTotalTagihan() const {
        int total = 0;
        for (const auto& item : daftarItem) {
            total += item.hitungSubtotal();
        }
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
        if (!isPembayaranCukup()) {
            return;
        }
        for (const auto& item : daftarItem) {
            if (item.getBarang() != nullptr) {
                item.getBarang()->kurangiStok(item.getKuantitas());
            }
        }
        if (pelanggan != nullptr) {
            poinDidapat = pelanggan->prosesPoinBelanja(hitungTotalTagihan());
        }
    }

    void cetakRingkasanKeranjang() const {
        cout << "\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):\n"
             << string(82, '-') << "\n";
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i + 1));
        }
        cout << string(82, '-') << "\n"
             << "TOTAL TAGIHAN BELANJA : Rp " << Barang::formatNominalRupiah(hitungTotalTagihan()) << "\n";
    }

    void cetakStruk() const {
        cout << "\n" << string(82, '=') << "\n"
             << "                    STRUK PEMBELIAN WARUNG MAKMUR JAYA\n"
             << string(82, '=') << "\n"
             << "No. Transaksi         : " << noTransaksi << "\n"
             << "Waktu Transaksi       : 01/12/2026 11:00 WIB\n";
        if (pelanggan != nullptr) {
            cout << "Pelanggan             : " << pelanggan->getNamaPelanggan()
                 << " (" << pelanggan->getJenisPelanggan() << ")\n";
        }
        cout << string(82, '-') << "\n";
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i + 1));
        }
        cout << string(82, '-') << "\n";
        for (const auto& baris : buatRingkasanPembayaran()) {
            cout << baris << "\n";
        }
        cout << string(82, '=') << "\n";
    }

    void eksporNotaBerkas(const string& namaBerkas) const {
        ofstream berkas(namaBerkas, ios::binary);
        if (!berkas.is_open()) {
            cout << "[PERINGATAN] Gagal menulis nota ke berkas '" << namaBerkas << "'.\n";
            return;
        }
        berkas << "==================================================================================\n"
               << "                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n"
               << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n"
               << "==================================================================================\n"
               << "No. Transaksi         : " << noTransaksi << "\n"
               << "Waktu Transaksi       : 01/12/2026 11:00 WIB\n"
               << "Kasir / Engine        : PBO " << VERSI_PROGRAM
               << " (Polimorfisme Statis: Overloading)\n"
               << "Identitas             : " << NAMA_PENGEMBANG << " | "
               << namaMahasiswa << " (" << npmMahasiswa << " / " << kelasMahasiswa << ")\n"
               << "----------------------------------------------------------------------------------\n"
               << left << setw(44) << "Nama Barang" << "| " << right << setw(3) << "Qty"
               << " | " << left << setw(12) << "Harga" << " | " << left << setw(13) << "Subtotal" << "\n"
               << "----------------------------------------------------------------------------------\n";
        for (const auto& item : daftarItem) {
            Barang* b = item.getBarang();
            if (b == nullptr) {
                continue;
            }
            berkas << left << setw(44) << b->getNama()
                   << "| " << right << setw(3) << item.getKuantitas()
                   << " | Rp " << right << setw(9) << Barang::formatNominalRupiah(b->getHarga())
                   << " | Rp " << right << setw(10) << Barang::formatNominalRupiah(item.hitungSubtotal()) << "\n";
        }
        berkas << "----------------------------------------------------------------------------------\n";
        for (const auto& baris : buatRingkasanPembayaran()) {
            berkas << baris << "\n";
        }
        berkas << "==================================================================================\n"
               << "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n"
               << "                      Terima Kasih Atas Kunjungan Anda!\n";
        berkas.close();
        cout << "[INFO] Nota resmi berhasil diekspor ke '" << namaBerkas << "'\n";
    }
};

// ============================================================================
// KASIR CONTROLLER (ETALASE, PELANGGAN & MODE INPUT OVERLOADING)
// ============================================================================

class Kasir {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3c10";
    static inline const string namaMahasiswa   = "Budi Santoso";
    static inline const string npmMahasiswa    = "22081010099";
    static inline const string kelasMahasiswa  = "IF-26-PBO";

    static const int INPUT_VALID   = 1;
    static const int INPUT_INVALID = 0;
    static const int INPUT_EOF     = -1;

    string prefixTransaksi;
    vector<unique_ptr<Barang>> etalase;
    vector<unique_ptr<Pelanggan>> daftarPelanggan;
    int totalPelangganTerlayani;
    int totalOmsetShift;

    // 4 barang acak baru non-sekuensial (BRG17 memakai Constructor Overload 5 argumen!)
    void inisialisasiKatalog() {
        etalase.clear();
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-09-2027"));
        etalase.push_back(make_unique<BarangRumahTangga>(
                "BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40));
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG08", "Susu Kental Manis Putih 370 g", "Minuman", 12500, 45, "22-11-2026"));
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG14", "Saus Sambal Ekstra Pedas Botol 335 ml", "Bumbu Dapur", 15000, 35, "05-06-2027"));
    }

    void inisialisasiPelanggan() {
        daftarPelanggan.clear();
        daftarPelanggan.push_back(make_unique<PelangganReguler>("PLG-01", "Ibu Sari"));
        daftarPelanggan.push_back(make_unique<PelangganMember>("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        // Overload 3 argumen untuk member baru (otomatis poinAwal = 0)
        daftarPelanggan.push_back(make_unique<PelangganMember>("PLG-03", "Mba Rina", "MBR-2026-02"));
    }

    string buatNomorTransaksi(int urutan) const {
        ostringstream oss;
        oss << prefixTransaksi << setw(3) << setfill('0') << urutan;
        return oss.str();
    }

    int bacaBilanganBulat(int& hasil) {
        if (cin.eof()) {
            return INPUT_EOF;
        }
        if (cin >> hasil) {
            return INPUT_VALID;
        }
        if (cin.eof()) {
            return INPUT_EOF;
        }
        cin.clear();
        cin.ignore(numeric_limits<streamsize>::max(), '\n');
        return INPUT_INVALID;
    }

    bool bacaTokenTeks(string& hasil) {
        if (cin >> hasil) {
            return true;
        }
        return false;
    }

    bool konfirmasiLanjutSesi() {
        cout << "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
        int pilihan = 0;
        if (bacaBilanganBulat(pilihan) != INPUT_VALID) {
            return false;
        }
        return pilihan == 1;
    }

    Pelanggan* pilihPelanggan() {
        int pilihan = 0;
        while (true) {
            tampilkanDaftarPelanggan();
            cout << "Pilih Nomor Pelanggan (1-" << daftarPelanggan.size() << "): ";
            int status = bacaBilanganBulat(pilihan);
            if (status == INPUT_EOF) {
                return nullptr;
            }
            if (status == INPUT_INVALID || pilihan < 1 || pilihan > static_cast<int>(daftarPelanggan.size())) {
                cout << "[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-"
                     << daftarPelanggan.size() << ".\n";
                continue;
            }
            return daftarPelanggan[static_cast<size_t>(pilihan - 1)].get();
        }
    }

    // Menangani mode [9]: Overload tambahItem(Barang*) -> otomatis 1 unit
    bool tanganiModeCepatSatuUnit(Transaksi& trx) {
        int pilihan = 0;
        cout << "Pilih Nomor Barang Cepat 1 Unit (1-" << etalase.size() << "): ";
        int status = bacaBilanganBulat(pilihan);
        if (status == INPUT_EOF) {
            return false;
        }
        if (status == INPUT_INVALID || pilihan < 1 || pilihan > static_cast<int>(etalase.size())) {
            cout << "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                 << etalase.size() << ".\n";
            return true;
        }
        Barang* target = etalase[static_cast<size_t>(pilihan - 1)].get();
        // Panggil METHOD OVERLOAD #2 (1 parameter)
        if (!trx.tambahItem(target)) {
            cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                 << "] adalah " << target->getStok() << ".\n";
            return true;
        }
        cout << "[OK] (Overload 1 Unit) 1 unit [" << target->getNama()
             << "] berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

    // Menangani mode [8]: Overload tambahItem(const string& kode, int qty, const vector<unique_ptr<Barang>>& etalase)
    bool tanganiModeScanSku(Transaksi& trx) {
        cout << "Masukkan Kode SKU Barang (misal BRG02): ";
        string kodeSku;
        if (!bacaTokenTeks(kodeSku)) {
            return false;
        }
        Barang* target = Transaksi::cariBarangByKode(kodeSku, etalase);
        if (target == nullptr) {
            cout << "[GALAT] Kode barang '" << kodeSku << "' tidak ditemukan di etalase!\n";
            return true;
        }
        int qty = 0;
        cout << "Masukkan Kuantitas Beli: ";
        int statusQty = bacaBilanganBulat(qty);
        if (statusQty == INPUT_EOF) {
            return false;
        }
        if (statusQty == INPUT_INVALID || qty <= 0) {
            cout << "[GALAT] Kuantitas harus bilangan bulat positif!\n";
            return true;
        }
        // Panggil METHOD OVERLOAD #3 (berbasis String SKU)
        if (!trx.tambahItem(kodeSku, qty, etalase)) {
            cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                 << "] adalah " << target->getStok() << ".\n";
            return true;
        }
        cout << "[OK] (Overload Scan SKU " << target->getKode() << ") " << qty
             << " unit [" << target->getNama() << "] berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

public:
    explicit Kasir(const string& prefixTransaksi)
        : prefixTransaksi(prefixTransaksi),
          totalPelangganTerlayani(0),
          totalOmsetShift(0) {
        inisialisasiKatalog();
        inisialisasiPelanggan();
    }

    void tampilkanHeaderProgram() const {
        cout << string(82, '=') << "\n"
             << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c10)\n"
             << "        PBO ENGINE: POLIMORFISME STATIS (METHOD & CONSTRUCTOR OVERLOADING)\n"
             << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n"
             << string(82, '=') << "\n"
             << "Identitas Pengembang : " << NAMA_PENGEMBANG << "\n"
             << string(82, '-') << "\n"
             << "Identitas Mahasiswa  :\n"
             << "Nama          : " << namaMahasiswa << "\n"
             << "NPM           : " << npmMahasiswa << "\n"
             << "Kelas         : " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(82, '-') << "\n";
    }

    void tampilkanFooterProgram() const {
        cout << string(82, '=') << "\n"
             << "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n"
             << "         Program Kasir 3c10 Selesai Dieksekusi dengan Bersih & Tertib.\n"
             << "Pengembang : " << NAMA_PENGEMBANG << "\n"
             << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa
             << " | Kelas: " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(82, '=') << "\n";
    }

    void tampilkanDetailKatalog() const {
        cout << "\nINSPEKSI DETAIL SUBCLASS (TERMASUK HASIL CONSTRUCTOR OVERLOAD):\n"
             << string(82, '-') << "\n";
        for (const auto& b : etalase) {
            b->tampilkanDetail();
            cout << string(82, '-') << "\n";
        }
    }

    void tampilkanDaftarPelanggan() const {
        cout << "\nDAFTAR PELANGGAN TERDAFTAR (CONSTRUCTOR OVERLOAD MEMBER BARU):\n"
             << string(69, '-') << "\n"
             << "| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |\n"
             << string(69, '-') << "\n";
        for (size_t i = 0; i < daftarPelanggan.size(); ++i) {
            cout << "| " << right << setw(2) << (i + 1) << " ";
            daftarPelanggan[i]->tampilkanInfo();
        }
        cout << string(69, '-') << "\n";
    }

    void tampilkanTabelEtalase() const {
        cout << "\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):\n"
             << string(118, '-') << "\n"
             << "| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |\n"
             << string(118, '-') << "\n";
        for (size_t i = 0; i < etalase.size(); ++i) {
            etalase[i]->tampilkanBaris(static_cast<int>(i + 1));
        }
        cout << string(118, '-') << "\n";
    }

    int prosesSatuPelanggan(int noUrutTransaksi) {
        cout << "\n>>> MEMULAI TRANSAKSI KONSUMEN #" << noUrutTransaksi << " <<<\n";
        Pelanggan* pelangganDipilih = pilihPelanggan();
        if (pelangganDipilih == nullptr) {
            return 0;
        }
        cout << "[INFO] Melayani: " << pelangganDipilih->getRingkasanStatus() << "\n";

        Transaksi trx(buatNomorTransaksi(noUrutTransaksi), pelangganDipilih);
        int pilihan = 0, qty = 0, bayar = 0;

        while (true) {
            tampilkanTabelEtalase();
            cout << "Pilih Nomor Barang (1-" << etalase.size()
                 << "), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ";
            int statusPilihan = bacaBilanganBulat(pilihan);
            if (statusPilihan == INPUT_EOF) {
                return 0;
            }
            if (statusPilihan == INPUT_INVALID) {
                cout << "[GALAT] Pilihan tidak valid! Masukkan angka bulat.\n";
                continue;
            }
            if (pilihan == 0) {
                if (trx.isKeranjangKosong()) {
                    cout << "[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.\n";
                    continue;
                }
                break;
            }
            if (pilihan == 9) {
                if (!tanganiModeCepatSatuUnit(trx)) {
                    return 0;
                }
                continue;
            }
            if (pilihan == 8) {
                if (!tanganiModeScanSku(trx)) {
                    return 0;
                }
                continue;
            }
            if (pilihan < 1 || pilihan > static_cast<int>(etalase.size())) {
                cout << "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                     << etalase.size() << ".\n";
                continue;
            }

            Barang* target = etalase[static_cast<size_t>(pilihan - 1)].get();
            cout << "Masukkan Kuantitas Beli untuk [" << target->getNama() << "]: ";
            int statusQty = bacaBilanganBulat(qty);
            if (statusQty == INPUT_EOF) {
                return 0;
            }
            if (statusQty == INPUT_INVALID || qty <= 0) {
                cout << "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }
            // Panggil METHOD OVERLOAD #1 (Barang* + kuantitas eksplisit)
            if (!trx.tambahItem(target, qty)) {
                cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                     << "] adalah " << target->getStok() << ".\n";
                continue;
            }
            cout << "[OK] " << qty << " unit [" << target->getNama()
                 << "] berhasil dimasukkan ke keranjang belanja.\n";
        }

        trx.cetakRingkasanKeranjang();

        while (true) {
            cout << "\nMasukkan Uang Tunai Pembayaran (Rp): ";
            int statusBayar = bacaBilanganBulat(bayar);
            if (statusBayar == INPUT_EOF) {
                return 0;
            }
            if (statusBayar == INPUT_INVALID) {
                cout << "[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.\n";
                continue;
            }
            if (bayar < 0) {
                cout << "[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.\n";
                continue;
            }
            trx.setUangBayar(bayar);
            if (trx.isPembayaranCukup()) {
                break;
            }
            int kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
            cout << "[PERINGATAN] Uang kurang sebesar Rp " << Barang::formatNominalRupiah(kekurangan)
                 << "! Silakan bayar pas atau lebih.\n";
        }

        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");
        return trx.hitungTotalTagihan();
    }

    void tampilkanRekapitulasiShift() const {
        cout << "\n" << string(82, '=') << "\n"
             << "       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN\n"
             << string(82, '=') << "\n"
             << "Total Pelanggan Terlayani : " << totalPelangganTerlayani << " Orang\n"
             << "Total Omset Penjualan     : Rp " << Barang::formatNominalRupiah(totalOmsetShift) << "\n"
             << "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n"
             << string(95, '-') << "\n"
             << "| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |\n"
             << string(95, '-') << "\n";
        for (size_t i = 0; i < etalase.size(); ++i) {
            const Barang* b = etalase[i].get();
            cout << "| " << right << setw(2) << (i + 1) << " | "
                 << left << setw(6) << b->getKode() << " | "
                 << left << setw(44) << b->getNama() << " | "
                 << left << setw(18) << b->getKategori() << " | "
                 << right << setw(9) << b->getStok() << " |\n";
        }
        cout << string(95, '-') << "\n";
        tampilkanDaftarPelanggan();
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

int main() {
    Kasir kasir("TRX261201-");
    kasir.jalankanShift();
    return 0;
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi & Overloading (Compile-Time Polymorphism):
 *    - Program memulai `Kasir("TRX261201-")`, mengisi katalog 4 produk acak
 *      (BRG02, BRG17, BRG08, BRG14) dan 3 pelanggan (Ibu Sari, Pak Andi, Mba Rina).
 *    - Constructor Delegation (C++11/17):
 *      * `BarangRumahTangga` 5 argumen memanggil `: BarangRumahTangga(..., "BAIK")`
 *        pada member initializer list agar validasi `isKondisiValid` tetap satu pintu.
 *      * `PelangganMember` 3 argumen memanggil `: PelangganMember(..., 0)` untuk
 *        member baru (`PLG-03` Mba Rina) dengan saldo poin awal 0.
 *    - Method Overloading pada `Transaksi::tambahItem`:
 *      * `tambahItem(Barang*, int)` menjadi pusat validasi stok & qty.
 *      * `tambahItem(Barang*)` mendelegasikan ke `tambahItem(barang, 1)`.
 *      * `tambahItem(const string&, int, const vector<unique_ptr<Barang>>&)`
 *        mencari SKU via `cariBarangByKode` lalu mendelegasikan ke `tambahItem(target, qty)`.
 *
 * 2. Catatan Teknis & Pembeda Bahasa (C++17 vs Java/C#):
 *    - Di C++, memanggil konstruktor lain dari dalam BODY konstruktor (`{ ... }`)
 *      TIDAK mendelegasikan konstruksi objek saat ini, melainkan malah membuat
 *      objek sementara yang langsung dihancurkan! Delegasi WAJIB dilakukan di
 *      *member initializer list* setelah titik dua (`:`).
 *    - Pencarian SKU di `cariBarangByKode` memakai `unsigned char` saat memanggil
 *      `std::tolower` / `std::isspace` untuk menghindari *undefined behavior* bila
 *      ada byte bernilai negatif pada tipe `char` bertanda.
 *    - `eksporNotaBerkas` membuka berkas dengan `ios::binary` agar `\n` ditulis
 *      persis LF (tanpa konversi CRLF Windows) dan tanpa BOM sehingga parity SHA-256
 *      identik lintas OS & lintas 9 bahasa.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mengira perbedaan tipe kembalian (`void` vs `bool`) saja sudah membentuk
 *      overloading; di C++ overload HANYA dibedakan oleh daftar tipe parameter.
 *    - Mencampur default argument (`int qty = 1`) dengan overload eksplisit
 *      `tambahItem(Barang*)` sekaligus -> menyebabkan *ambiguous call* saat
 *      kompilasi (`call of overloaded 'tambahItem(Barang*&)' is ambiguous`).
 *    - Mengulang logika pengecekan stok di masing-masing overload alih-alih
 *      mendelegasikan ke overload utama `tambahItem(Barang*, int)`.
 * ============================================================================
 */
