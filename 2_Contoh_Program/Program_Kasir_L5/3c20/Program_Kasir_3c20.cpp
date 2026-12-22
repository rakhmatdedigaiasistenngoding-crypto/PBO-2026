/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c20 (C++)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c20.cpp
 * Versi Program : Versi 3c20 (Polimorfisme Dinamis: @Override & Dynamic Dispatch)
 *
 * Deskripsi & Evolusi dari Versi 3c10 ke Versi 3c20:
 * Pada Versi 3c20 ini, fokus berpindah dari Overloading (statis) ke
 * Polimorfisme Dinamis (`virtual` / `override` & Dynamic Dispatch via vtable):
 * 1. Kontrak Polimorfik pada Superclass `Barang`:
 *    - `virtual bool isLayakJual() const`   : aturan dasar (`stok > 0`).
 *    - `virtual int hitungHargaJual() const` : aturan dasar (mengembalikan `harga`).
 *    - `virtual string getLabelStatusJual() const` : label status etalase.
 * 2. Override pada `BarangKonsumsi` (referensi tanggal shift: 01-12-2026):
 *    - Jika sudah lewat kedaluwarsa (`sisaHari < 0`), `isLayakJual()` = false.
 *    - Jika mendekati kedaluwarsa (`0 <= sisaHari <= 14`), `hitungHargaJual()`
 *      memberi diskon obral cepat 20% (`harga * 80 / 100`).
 * 3. Override pada `BarangRumahTangga`:
 *    - Jika kemasan `RUSAK_BERAT`, `isLayakJual()` = false.
 *    - Jika kemasan `RUSAK_RINGAN`, `hitungHargaJual()` memberi diskon 15%
 *      (`harga * 85 / 100`).
 * 4. Pemanggilan Polimorfik tanpa `dynamic_cast`:
 *    - `ItemBelanja::hitungSubtotal()` memanggil `barang->hitungHargaJual()`.
 *    - `Transaksi::tambahItem()` memanggil `barang->isLayakJual()`.
 * 5. Katalog Master Dosen (4 Produk Uji Skenario Lengkap):
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg      (BarangKonsumsi, LAYAK, Rp 68.000)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg     (BarangKonsumsi, DISKON 20%, Rp 22.400)
 *    - BRG16 : Sampo Anti Ketombe Botol 160 ml    (BarangRumahTangga, DISKON 15%, Rp 20.400)
 *    - BRG09 : Air Mineral Galon 19 L             (BarangKonsumsi, TIDAK LAYAK / Expired)
 *
 * Standar Penamaan Internasional (C++ Core Guidelines / Google C++ Style):
 * - Class : PascalCase (`BarangKonsumsi`, `BarangRumahTangga`, `ItemBelanja`)
 * - Method/Atribut : camelCase (`isLayakJual`, `hitungHargaJual`, `getLabelStatusJual`)
 * - Konstanta : UPPER_SNAKE_CASE (`RUPIAH_PER_POIN`, `REF_TAHUN`)
 * ============================================================================
 */

#include <algorithm>
#include <cctype>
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
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA (DYNAMIC DISPATCH)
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

    // KONTRAK POLIMORFIK #1: Apakah produk ini boleh dijual? (di-override subclass)
    virtual bool isLayakJual() const {
        return stok > 0;
    }

    // KONTRAK POLIMORFIK #2: Berapa harga jual aktual produk ini? (di-override subclass)
    virtual int hitungHargaJual() const {
        return harga;
    }

    // KONTRAK POLIMORFIK #3: Label status penjualan pada tabel etalase
    virtual string getLabelStatusJual() const {
        return isLayakJual() ? "LAYAK" : "TIDAK LAYAK";
    }

    virtual string getJenisSubclass() const { return "Barang"; }

    void tampilkanBaris(int noUrut) const {
        cout << "| " << right << setw(2) << noUrut << " | "
             << left << setw(6) << kode << " | "
             << left << setw(44) << nama << " | "
             << left << setw(17) << getJenisSubclass() << " | "
             << "Rp " << right << setw(9) << formatRupiah(hitungHargaJual()) << " | "
             << right << setw(4) << stok << " | "
             << left << setw(11) << getLabelStatusJual() << " |\n";
    }

    virtual void tampilkanDetail() const {
        cout << "Kode            : " << kode << "\n"
             << "Nama            : " << nama << "\n"
             << "Kategori        : " << kategori << "\n"
             << "Harga Normal    : Rp " << formatRupiah(harga)
             << " | Harga Jual: Rp " << formatRupiah(hitungHargaJual())
             << " | Stok: " << stok << "\n";
    }

    static string formatNominalRupiah(long long nominal) {
        return formatRupiah(nominal);
    }
};

class BarangKonsumsi : public Barang {
private:
    // Tanggal referensi deterministik (01-12-2026) agar bebas timezone/DST
    static const int REF_HARI  = 1;
    static const int REF_BULAN = 12;
    static const int REF_TAHUN = 2026;

    string tanggalKadaluarsa;

    static bool isTahunKabisat(int tahun) {
        return (tahun % 4 == 0 && tahun % 100 != 0) || (tahun % 400 == 0);
    }

    static int jumlahHariDiBulan(int bulan, int tahun) {
        static const int HARI_PER_BULAN[] = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if (bulan < 1 || bulan > 12) {
            return 0;
        }
        if (bulan == 2 && isTahunKabisat(tahun)) {
            return 29;
        }
        return HARI_PER_BULAN[bulan - 1];
    }

    // Konversi kalender Gregorian -> hari serial (Howard Hinnant), 100% deterministik
    static long long konversiKeHariSerial(int tahun, int bulan, int hari) {
        int y = tahun - (bulan <= 2 ? 1 : 0);
        int era = (y >= 0 ? y : y - 399) / 400;
        unsigned yoe = static_cast<unsigned>(y - era * 400);
        unsigned doy = (153U * static_cast<unsigned>(bulan + (bulan > 2 ? -3 : 9)) + 2U) / 5U
                + static_cast<unsigned>(hari) - 1U;
        unsigned doe = yoe * 365U + yoe / 4U - yoe / 100U + doy;
        return static_cast<long long>(era) * 146097LL + static_cast<long long>(doe) - 719468LL;
    }

    static bool parseTanggalDdMmYyyy(const string& teks, int& hari, int& bulan, int& tahun) {
        if (teks.size() != 10 || teks[2] != '-' || teks[5] != '-') {
            return false;
        }
        for (size_t i = 0; i < teks.size(); ++i) {
            if (i == 2 || i == 5) {
                continue;
            }
            if (!isdigit(static_cast<unsigned char>(teks[i]))) {
                return false;
            }
        }
        hari = (teks[0] - '0') * 10 + (teks[1] - '0');
        bulan = (teks[3] - '0') * 10 + (teks[4] - '0');
        tahun = (teks[6] - '0') * 1000 + (teks[7] - '0') * 100
                + (teks[8] - '0') * 10 + (teks[9] - '0');
        if (tahun < 1 || bulan < 1 || bulan > 12) {
            return false;
        }
        int maksHari = jumlahHariDiBulan(bulan, tahun);
        return hari >= 1 && hari <= maksHari;
    }

public:
    BarangKonsumsi(const string& kode, const string& nama, const string& kategori,
                   int harga, int stok, const string& tanggalKadaluarsa)
        : Barang(kode, nama, kategori, harga, stok),
          tanggalKadaluarsa(tanggalKadaluarsa) {}

    string getTanggalKadaluarsa() const { return tanggalKadaluarsa; }

    long long hitungSisaHari() const {
        int hari = 0, bulan = 0, tahun = 0;
        if (!parseTanggalDdMmYyyy(tanggalKadaluarsa, hari, bulan, tahun)) {
            return numeric_limits<long long>::max();
        }
        long long serialExp = konversiKeHariSerial(tahun, bulan, hari);
        long long serialRef = konversiKeHariSerial(REF_TAHUN, REF_BULAN, REF_HARI);
        return serialExp - serialRef;
    }

    bool isMendekatiKadaluarsa(int sisaHariAmbang) const {
        long long sisa = hitungSisaHari();
        return sisa >= 0 && sisa <= static_cast<long long>(sisaHariAmbang);
    }

    // OVERRIDE POLIMORFIK: Tidak layak jual jika stok habis ATAU sudah lewat kadaluarsa (< 0 hari)
    bool isLayakJual() const override {
        return Barang::isLayakJual() && hitungSisaHari() >= 0;
    }

    // OVERRIDE POLIMORFIK: Diskon obral cepat 20% jika masih layak & sisa hari <= 14
    int hitungHargaJual() const override {
        if (isLayakJual() && hitungSisaHari() <= 14) {
            return (harga * 80) / 100;
        }
        return harga;
    }

    string getLabelStatusJual() const override {
        if (!isLayakJual()) {
            return "TIDAK LAYAK";
        }
        if (hitungSisaHari() <= 14) {
            return "DISKON 20%";
        }
        return "LAYAK";
    }

    string getJenisSubclass() const override { return "BarangKonsumsi"; }

    void tampilkanDetail() const override {
        cout << "[Konsumsi] " << kode << " - " << nama << "\n"
             << "Harga Normal    : Rp " << formatRupiah(harga)
             << " | Harga Jual: Rp " << formatRupiah(hitungHargaJual())
             << " | Stok: " << stok << "\n"
             << "Tgl. Kadaluarsa : " << tanggalKadaluarsa
             << " | Status Jual: " << getLabelStatusJual() << "\n";
        if (!isLayakJual()) {
            cout << "[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!\n";
        } else if (isMendekatiKadaluarsa(14)) {
            cout << "[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!\n";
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
    BarangRumahTangga(const string& kode, const string& nama, const string& kategori,
                      int harga, int stok, const string& kondisiKemasan)
        : Barang(kode, nama, kategori, harga, stok),
          kondisiKemasan(isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK") {}

    // Constructor Overload tetap dipertahankan dari 3c10
    BarangRumahTangga(const string& kode, const string& nama, const string& kategori,
                      int harga, int stok)
        : BarangRumahTangga(kode, nama, kategori, harga, stok, "BAIK") {}

    string getKondisiKemasan() const { return kondisiKemasan; }

    void setKondisiKemasan(const string& kondisi) {
        if (isKondisiValid(kondisi)) {
            kondisiKemasan = kondisi;
        }
    }

    // OVERRIDE POLIMORFIK: Kemasan RUSAK_BERAT tidak layak dijual ke konsumen
    bool isLayakJual() const override {
        return Barang::isLayakJual() && kondisiKemasan != "RUSAK_BERAT";
    }

    // OVERRIDE POLIMORFIK: Kemasan RUSAK_RINGAN mendapat potongan harga 15%
    int hitungHargaJual() const override {
        if (kondisiKemasan == "RUSAK_RINGAN") {
            return (harga * 85) / 100;
        }
        return harga;
    }

    string getLabelStatusJual() const override {
        if (!isLayakJual()) {
            return "TIDAK LAYAK";
        }
        if (kondisiKemasan == "RUSAK_RINGAN") {
            return "DISKON 15%";
        }
        return "LAYAK";
    }

    string getJenisSubclass() const override { return "BarangRumahTangga"; }

    void tampilkanDetail() const override {
        cout << "[Rumah Tangga] " << kode << " - " << nama << "\n"
             << "Harga Normal    : Rp " << formatRupiah(harga)
             << " | Harga Jual: Rp " << formatRupiah(hitungHargaJual())
             << " | Stok: " << stok << "\n"
             << "Kondisi Kemasan : " << kondisiKemasan
             << " | Status Jual: " << getLabelStatusJual() << "\n";
        if (kondisiKemasan == "RUSAK_RINGAN") {
            cout << "[PROMO] Kemasan rusak ringan: otomatis diskon 15%!\n";
        } else if (kondisiKemasan == "RUSAK_BERAT") {
            cout << "[DITOLAK] Kemasan rusak berat, dilarang dijual!\n";
        }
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
    PelangganMember(const string& idPelanggan, const string& namaPelanggan,
                    const string& noMember, int poinAwal)
        : Pelanggan(idPelanggan, namaPelanggan),
          noMember(noMember),
          poin(max(0, poinAwal)) {}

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
// ITEMBELANJA & TRANSAKSI (DYNAMIC DISPATCH TANPA DYNAMIC_CAST)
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

    // Memanggil hitungHargaJual() secara polimorfik — otomatis terdiskon jika berlaku!
    int hitungSubtotal() const {
        if (barang == nullptr) {
            return 0;
        }
        return barang->hitungHargaJual() * kuantitas;
    }

    void tampilkanBarisItem(int noUrut) const {
        if (barang == nullptr) {
            return;
        }
        cout << noUrut << ". " << left << setw(42) << barang->getNama()
             << " x " << right << setw(3) << kuantitas
             << " @ Rp " << right << setw(7) << Barang::formatNominalRupiah(barang->hitungHargaJual())
             << " = Rp " << right << setw(9) << Barang::formatNominalRupiah(hitungSubtotal()) << "\n";
    }
};

class Transaksi {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3c20";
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

    // Cek isLayakJual() secara polimorfik sebelum memeriksa stok!
    bool tambahItem(Barang* barang, int kuantitas) {
        if (barang == nullptr || kuantitas <= 0) {
            return false;
        }
        if (!barang->isLayakJual()) {
            return false;
        }
        int totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(barang);
        if (!barang->isStokCukup(totalQtyBarangIni)) {
            return false;
        }
        daftarItem.emplace_back(barang, kuantitas);
        return true;
    }

    bool tambahItem(Barang* barang) {
        return tambahItem(barang, 1);
    }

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
        cout << "\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):\n"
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
               << " (Polimorfisme Dinamis: Dynamic Dispatch)\n"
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
                   << " | Rp " << right << setw(9) << Barang::formatNominalRupiah(b->hitungHargaJual())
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
// KASIR CONTROLLER
// ============================================================================

class Kasir {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3c20";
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

    // 4 barang baseline mewakili: Normal, Diskon Dekat Kadaluarsa, Diskon Rusak Ringan, & Expired
    void inisialisasiKatalog() {
        etalase.clear();
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25, "15-10-2027"));
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "10-12-2026"));
        etalase.push_back(make_unique<BarangRumahTangga>(
                "BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25, "RUSAK_RINGAN"));
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "01-11-2026"));
    }

    void inisialisasiPelanggan() {
        daftarPelanggan.clear();
        daftarPelanggan.push_back(make_unique<PelangganReguler>("PLG-01", "Ibu Sari"));
        daftarPelanggan.push_back(make_unique<PelangganMember>("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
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

    bool tambahKeTransaksiDenganGuard(Transaksi& trx, Barang* target, int qty, const string& prefixOk) {
        if (!target->isLayakJual()) {
            cout << "[GALAT] Produk [" << target->getNama()
                 << "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
            return false;
        }
        if (!trx.tambahItem(target, qty)) {
            cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                 << "] adalah " << target->getStok() << ".\n";
            return false;
        }
        cout << "[OK] " << prefixOk << qty << " unit [" << target->getNama()
             << "] @ Rp " << Barang::formatNominalRupiah(target->hitungHargaJual())
             << " berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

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
        if (!target->isLayakJual()) {
            cout << "[GALAT] Produk [" << target->getNama()
                 << "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
            return true;
        }
        if (!trx.tambahItem(target)) {
            cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                 << "] adalah " << target->getStok() << ".\n";
            return true;
        }
        cout << "[OK] (Overload 1 Unit) 1 unit [" << target->getNama()
             << "] @ Rp " << Barang::formatNominalRupiah(target->hitungHargaJual())
             << " berhasil dimasukkan ke keranjang belanja.\n";
        return true;
    }

    bool tanganiModeScanSku(Transaksi& trx) {
        cout << "Masukkan Kode SKU Barang (misal BRG01): ";
        string kodeSku;
        if (!bacaTokenTeks(kodeSku)) {
            return false;
        }
        Barang* target = Transaksi::cariBarangByKode(kodeSku, etalase);
        if (target == nullptr) {
            cout << "[GALAT] Kode barang '" << kodeSku << "' tidak ditemukan di etalase!\n";
            return true;
        }
        if (!target->isLayakJual()) {
            cout << "[GALAT] Produk [" << target->getNama()
                 << "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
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
        if (!trx.tambahItem(kodeSku, qty, etalase)) {
            cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                 << "] adalah " << target->getStok() << ".\n";
            return true;
        }
        cout << "[OK] (Overload Scan SKU " << target->getKode() << ") " << qty
             << " unit [" << target->getNama() << "] @ Rp "
             << Barang::formatNominalRupiah(target->hitungHargaJual())
             << " berhasil dimasukkan ke keranjang belanja.\n";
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
             << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c20)\n"
             << "     PBO ENGINE: POLIMORFISME DINAMIS (@OVERRIDE & DYNAMIC METHOD DISPATCH)\n"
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
             << "         Program Kasir 3c20 Selesai Dieksekusi dengan Bersih & Tertib.\n"
             << "Pengembang : " << NAMA_PENGEMBANG << "\n"
             << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa
             << " | Kelas: " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(82, '=') << "\n";
    }

    void tampilkanDetailKatalog() const {
        cout << "\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):\n"
             << string(82, '-') << "\n";
        for (const auto& b : etalase) {
            b->tampilkanDetail();
            cout << string(82, '-') << "\n";
        }
    }

    void tampilkanDaftarPelanggan() const {
        cout << "\nDAFTAR PELANGGAN TERDAFTAR:\n"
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
        cout << "\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):\n"
             << string(118, '-') << "\n"
             << "| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |\n"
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
            if (!target->isLayakJual()) {
                cout << "[GALAT] Produk [" << target->getNama()
                     << "] tidak layak jual (kedaluwarsa / kemasan rusak berat)!\n";
                continue;
            }

            cout << "Masukkan Kuantitas Beli untuk [" << target->getNama() << "]: ";
            int statusQty = bacaBilanganBulat(qty);
            if (statusQty == INPUT_EOF) {
                return 0;
            }
            if (statusQty == INPUT_INVALID || qty <= 0) {
                cout << "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }
            tambahKeTransaksiDenganGuard(trx, target, qty, "");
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
 * 1. Perbedaan Overloading (3c10) vs Overriding & Dynamic Dispatch (3c20):
 *    - Overloading memilih method saat kompilasi berdasarkan jumlah/tipe argumen.
 *    - Dynamic Dispatch memilih method saat runtime melalui vtable berdasarkan
 *      objek nyatanya (`BarangKonsumsi` vs `BarangRumahTangga`) meskipun pointer
 *      di `etalase` bertipe `Barang*`.
 *
 * 2. Kenapa Tanggal Referensi `01-12-2026` & Kalender Gregorian Serial Dipakai:
 *    - `std::mktime` bergantung pada zona waktu lokal & aturan DST sistem operasi,
 *      sehingga bisa meleset 1 hari pada batas jam tengah malam di lingkungan tertentu.
 *    - Rumus hari serial Gregorian (Howard Hinnant) menghitung selisih hari murni
 *      terhadap `01-12-2026` secara 100% deterministik dan identik dengan `LocalDate`
 *      di Java serta `DateTime` di C#.
 *
 * 3. Catatan Teknis & Pembeda Bahasa (C++17 vs Java/C#):
 *    - Di C++, method non-`virtual` bersifat *static binding* (early binding)!
 *      Kata kunci `virtual` di superclass (`Barang`) wajib ada agar pemanggilan
 *      `b->isLayakJual()` dan `b->hitungHargaJual()` benar-benar dinamis.
 *    - Penambahan keyword `override` di subclass (`BarangKonsumsi`, `BarangRumahTangga`)
 *      menjaga agar compiler langsung menolak jika signature atau `const`-ness
 *      berbeda dengan kontrak di superclass `Barang`.
 *    - `eksporNotaBerkas` tetap membuka berkas dengan `ios::binary` agar `\n`
 *      ditulis sebagai LF murni tanpa BOM sehingga parity SHA-256 identik lintas
 *      OS dan lintas bahasa.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa menambahkan `virtual` pada `Barang::hitungHargaJual()` atau lupa `const`
 *      pada method subclass -> menyebabkan *method hiding* statis sehingga diskon
 *      tidak pernah terpanggil lewat `Barang*`.
 *    - Lupa mengganti `barang->getHarga()` dengan `barang->hitungHargaJual()` di
 *      `ItemBelanja::hitungSubtotal()`, sehingga diskon dinamis tidak masuk total.
 *    - Menuliskan `dynamic_cast<BarangKonsumsi*>(b)` di dalam `Transaksi` — padahal
 *      cukup memanggil `b->isLayakJual()` dan `b->hitungHargaJual()` secara polimorfik!
 * ============================================================================
 */
