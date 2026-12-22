// region HEADER & EDUKASI VERSI 3d20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d20 (C++)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d20.cpp
 * Versi Program : Versi 3d20 (Interface & Strategy Pattern: StrategiPromo)
 *
 * Deskripsi & Evolusi dari Versi 3d10 ke Versi 3d20:
 * Melanjutkan fondasi abstract class `Barang` dan abstract class `Pelanggan`
 * dari Versi 3d10, Versi 3d20 memperkenalkan konsep `interface` (via pure
 * virtual class di C++) dan *Strategy Pattern*:
 * 1. Kontrak `StrategiPromo` (Pure Virtual Interface):
 *    - Mendefinisikan kontrak perilaku murni tanpa state atribut:
 *      `getNamaPromo()`, `getDeskripsiPromo()`, dan
 *      `hitungPotonganPromo(const vector<ItemBelanja>&, int)`.
 * 2. Empat Implementasi Strategi Konkret (`: public StrategiPromo`):
 *    - `PromoNormal`      : Potongan Rp 0 (harga normal setelah diskon kondisi).
 *    - `PromoJumatBerkah` : Diskon ekstra 10% khusus item kategori "Sembako"
 *                           atau "Minuman" jika total tagihan >= Rp 30.000.
 *    - `PromoHariRaya`    : Potongan langsung Rp 10.000 jika total >= Rp 75.000.
 *    - `PromoBundling`    : Potongan Rp 2.500 per kelipatan 3 unit SKU yang sama.
 * 3. Open-Closed Principle (OCP) pada `Transaksi` & `Kasir`:
 *    - `Transaksi` memegang pointer kontrak `const StrategiPromo*` yang dapat
 *      ditukar saat runtime lewat `terapkanStrategiPromo(...)` sebelum redeem poin.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, LAYAK)
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, Minuman, DISKON 20%)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, DISKON 15%)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Komparasi Singkat C++ (Acuan Dasar) vs Java:
 * - Di C++, tidak ada keyword `interface` khusus seperti di Java; kontrak
 *   interface dibuat memakai kelas dengan seluruh method pure virtual (`= 0`),
 *   destructor virtual (`virtual ~StrategiPromo() = default;`), dan tanpa data
 *   member. Pewarisannya ditulis `: public StrategiPromo` (padanan `implements`).
 * - Polymorphic collection di C++ menyimpan `vector<unique_ptr<StrategiPromo>>`
 *   agar manajemen memori heap otomatis dan bebas memory leak.
 *
 * Standar Penamaan Internasional (C++ Core Guidelines / Google C++ Style):
 * - Interface / Class : PascalCase (`StrategiPromo`, `PromoJumatBerkah`, `Barang`)
 * - Method / Atribut  : camelCase (`terapkanStrategiPromo`, `hitungTotalSetelahPromo`)
 * - Konstanta         : UPPER_SNAKE_CASE (`MIN_BELANJA_JUMAT`, `POTONGAN_TETAP`)
 * ============================================================================
 */
// endregion

#include <algorithm>
#include <cctype>
#include <fstream>
#include <iomanip>
#include <iostream>
#include <limits>
#include <map>
#include <memory>
#include <sstream>
#include <string>
#include <vector>

using namespace std;

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA

// Dipertahankan dari Versi 3d10: pure virtual function (`= 0`) mencegah instansiasi
// langsung `Barang(...)` dan memaksa setiap subclass mengisi kontrak perilaku.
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

    // Kontrak pure virtual method wajib di-override oleh setiap concrete subclass.
    virtual bool isLayakJual() const = 0;

    virtual int hitungHargaJual() const = 0;

    virtual string getLabelStatusJual() const = 0;

    virtual string getJenisSubclass() const = 0;

    virtual string getInfoKhusus() const = 0;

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

    bool isLayakJual() const override {
        return stok > 0 && hitungSisaHari() >= 0;
    }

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

    string getInfoKhusus() const override {
        return "[Info Konsumsi | Exp: " + tanggalKadaluarsa + "]";
    }

    void tampilkanDetail() const override {
        cout << "[Konsumsi] " << kode << " - " << nama << "\n"
             << "Kategori        : " << kategori << "\n"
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

    BarangRumahTangga(const string& kode, const string& nama, const string& kategori,
                      int harga, int stok)
        : BarangRumahTangga(kode, nama, kategori, harga, stok, "BAIK") {}

    string getKondisiKemasan() const { return kondisiKemasan; }

    void setKondisiKemasan(const string& kondisi) {
        if (isKondisiValid(kondisi)) {
            kondisiKemasan = kondisi;
        }
    }

    bool isLayakJual() const override {
        return stok > 0 && kondisiKemasan != "RUSAK_BERAT";
    }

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

    string getInfoKhusus() const override {
        return "[Info Rumah Tangga | Kemasan: " + kondisiKemasan + "]";
    }

    void tampilkanDetail() const override {
        cout << "[Rumah Tangga] " << kode << " - " << nama << "\n"
             << "Kategori        : " << kategori << "\n"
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

// endregion

// region HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER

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

    virtual string getJenisPelanggan() const = 0;
    virtual int hitungPoinBaru(int totalBelanja) const = 0;
    virtual int prosesPoinBelanja(int totalBelanja) = 0;
    virtual void tampilkanInfo() const = 0;

    virtual string getRingkasanStatus() const {
        return namaPelanggan + " [" + getJenisPelanggan() + "]";
    }
};

class PelangganReguler : public Pelanggan {
public:
    PelangganReguler(const string& idPelanggan, const string& namaPelanggan)
        : Pelanggan(idPelanggan, namaPelanggan) {}

    string getJenisPelanggan() const override { return "Reguler"; }
    int hitungPoinBaru(int /*totalBelanja*/) const override { return 0; }
    int prosesPoinBelanja(int /*totalBelanja*/) override { return 0; }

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

    int redeemPoin(int jumlahPoin) {
        if (jumlahPoin <= 0 || jumlahPoin < MIN_REDEEM_POIN || jumlahPoin > poin) {
            return 0;
        }
        poin -= jumlahPoin;
        return jumlahPoin;
    }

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

// endregion

// region ITEMBELANJA & KONTRAK INTERFACE STRATEGY PATTERN (STRATEGIPROMO)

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

// FIRST-INTRODUCTION RULE: Di C++, `interface` murni diwujudkan sebagai class
// dengan seluruh method berupa pure virtual (`= 0`) dan tanpa atribut state.
// Ini adalah padanan langsung dari `interface StrategiPromo` di Java.
class StrategiPromo {
public:
    virtual ~StrategiPromo() = default;

    virtual string getNamaPromo() const = 0;

    virtual string getDeskripsiPromo() const = 0;

    virtual int hitungPotonganPromo(const vector<ItemBelanja>& daftarItem, int totalTagihan) const = 0;
};

// Pewarisan publik `: public StrategiPromo` setara dengan `implements StrategiPromo` di Java.
class PromoNormal : public StrategiPromo {
public:
    string getNamaPromo() const override {
        return "Tanpa Promo";
    }

    string getDeskripsiPromo() const override {
        return "Harga normal setelah diskon kondisi produk";
    }

    int hitungPotonganPromo(const vector<ItemBelanja>& /*daftarItem*/, int /*totalTagihan*/) const override {
        return 0;
    }
};

class PromoJumatBerkah : public StrategiPromo {
public:
    static const int MIN_BELANJA_JUMAT = 30000;
    static const int PERSEN_DISKON = 10;

private:
    static bool samaTanpaKapital(const string& a, const string& b) {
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

public:
    string getNamaPromo() const override {
        return "Promo Jumat Berkah";
    }

    string getDeskripsiPromo() const override {
        return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
    }

    int hitungPotonganPromo(const vector<ItemBelanja>& daftarItem, int totalTagihan) const override {
        if (totalTagihan < MIN_BELANJA_JUMAT) {
            return 0;
        }
        int subtotalEligible = 0;
        for (const auto& item : daftarItem) {
            Barang* barang = item.getBarang();
            if (barang == nullptr) {
                continue;
            }
            const string kategori = barang->getKategori();
            if (samaTanpaKapital(kategori, "Sembako") || samaTanpaKapital(kategori, "Minuman")) {
                subtotalEligible += item.hitungSubtotal();
            }
        }
        int potongan = (subtotalEligible * PERSEN_DISKON) / 100;
        return min(totalTagihan, max(0, potongan));
    }
};

class PromoHariRaya : public StrategiPromo {
public:
    static const int MIN_BELANJA_HARI_RAYA = 75000;
    static const int POTONGAN_TETAP = 10000;

    string getNamaPromo() const override {
        return "Promo Hari Raya";
    }

    string getDeskripsiPromo() const override {
        return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
    }

    int hitungPotonganPromo(const vector<ItemBelanja>& /*daftarItem*/, int totalTagihan) const override {
        if (totalTagihan < MIN_BELANJA_HARI_RAYA) {
            return 0;
        }
        return min(totalTagihan, POTONGAN_TETAP);
    }
};

class PromoBundling : public StrategiPromo {
public:
    static const int KELIPATAN_UNIT = 3;
    static const int POTONGAN_PER_PAKET = 2500;

    string getNamaPromo() const override {
        return "Promo Bundling";
    }

    string getDeskripsiPromo() const override {
        return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama";
    }

    int hitungPotonganPromo(const vector<ItemBelanja>& daftarItem, int totalTagihan) const override {
        if (totalTagihan <= 0) {
            return 0;
        }
        // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
        map<string, int> qtyPerSku;
        for (const auto& item : daftarItem) {
            Barang* barang = item.getBarang();
            if (barang == nullptr) {
                continue;
            }
            string kode = barang->getKode();
            for (char& ch : kode) {
                ch = static_cast<char>(toupper(static_cast<unsigned char>(ch)));
            }
            qtyPerSku[kode] += item.getKuantitas();
        }
        int totalPotongan = 0;
        for (const auto& entry : qtyPerSku) {
            int qty = entry.second;
            if (qty >= KELIPATAN_UNIT) {
                totalPotongan += (qty / KELIPATAN_UNIT) * POTONGAN_PER_PAKET;
            }
        }
        return min(totalTagihan, max(0, totalPotongan));
    }
};

// endregion

// region TRANSAKSI & KASIR CONTROLLER

class Transaksi {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3d20";
    static inline const string namaMahasiswa   = "Budi Santoso";
    static inline const string npmMahasiswa    = "22081010099";
    static inline const string kelasMahasiswa  = "IF-26-PBO";
    static inline const PromoNormal DEFAULT_PROMO{};

    string noTransaksi;
    Pelanggan* pelanggan;
    vector<ItemBelanja> daftarItem;
    // Transaksi bergantung pada kontrak interface StrategiPromo (Loose Coupling), bukan class konkretnya.
    const StrategiPromo* strategiPromo;
    int potonganPromo;
    int poinDitukar;
    int potonganPoin;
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
        baris.push_back("Total Belanja         : Rp " + Barang::formatNominalRupiah(hitungTotalTagihan()));
        baris.push_back("Strategi Promo        : " + strategiPromo->getNamaPromo());
        if (potonganPromo > 0) {
            baris.push_back("Potongan Promo        : -Rp " + Barang::formatNominalRupiah(potonganPromo));
            baris.push_back("Total Setelah Promo   : Rp " + Barang::formatNominalRupiah(hitungTotalSetelahPromo()));
        } else {
            baris.push_back("Potongan Promo        : Rp 0");
        }
        if (poinDitukar > 0) {
            baris.push_back("Redeem Poin (" + to_string(poinDitukar) + " pt) : -Rp "
                    + Barang::formatNominalRupiah(potonganPoin));
        }
        baris.push_back("Total Tagihan Akhir   : Rp " + Barang::formatNominalRupiah(hitungTotalAkhir()));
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
        : noTransaksi(noTransaksi),
          pelanggan(pelanggan),
          strategiPromo(&DEFAULT_PROMO),
          potonganPromo(0),
          poinDitukar(0),
          potonganPoin(0),
          uangBayar(0),
          poinDidapat(0) {}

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
    const StrategiPromo* getStrategiPromo() const { return strategiPromo; }
    int getPotonganPromo() const { return potonganPromo; }
    int getUangBayar() const { return uangBayar; }
    int getPoinDitukar() const { return poinDitukar; }
    int getPotonganPoin() const { return potonganPoin; }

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

    // Dynamic dispatch ke implementasi StrategiPromo yang dipilih saat runtime.
    int terapkanStrategiPromo(const StrategiPromo* strategi) {
        strategiPromo = (strategi != nullptr) ? strategi : &DEFAULT_PROMO;
        int totalTagihan = hitungTotalTagihan();
        int potongan = strategiPromo->hitungPotonganPromo(daftarItem, totalTagihan);
        potonganPromo = max(0, min(totalTagihan, potongan));
        return potonganPromo;
    }

    int hitungTotalSetelahPromo() const {
        return max(0, hitungTotalTagihan() - potonganPromo);
    }

    int terapkanRedeemPoin(int jumlahPoin) {
        auto* member = dynamic_cast<PelangganMember*>(pelanggan);
        if (member == nullptr) {
            return 0;
        }
        if (jumlahPoin <= 0 || jumlahPoin > hitungTotalAkhir()) {
            return 0;
        }
        int potongan = member->redeemPoin(jumlahPoin);
        if (potongan > 0) {
            poinDitukar += jumlahPoin;
            potonganPoin += potongan;
        }
        return potongan;
    }

    int hitungTotalAkhir() const {
        return max(0, hitungTotalSetelahPromo() - potonganPoin);
    }

    bool isPembayaranCukup() const {
        return !daftarItem.empty() && uangBayar >= hitungTotalAkhir();
    }

    int hitungKembalian() const {
        int totalAkhir = hitungTotalAkhir();
        return (uangBayar >= totalAkhir) ? (uangBayar - totalAkhir) : 0;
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
            poinDidapat = pelanggan->prosesPoinBelanja(hitungTotalAkhir());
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
            cout << "   " << daftarItem[i].getBarang()->getInfoKhusus() << "\n";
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
               << " (Interface & Strategy Pattern: StrategiPromo)\n"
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
                   << " | Rp " << right << setw(10) << Barang::formatNominalRupiah(item.hitungSubtotal()) << "\n"
                   << "   " << b->getInfoKhusus() << "\n";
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

class Kasir {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3d20";
    static inline const string namaMahasiswa   = "Budi Santoso";
    static inline const string npmMahasiswa    = "22081010099";
    static inline const string kelasMahasiswa  = "IF-26-PBO";

    static const int INPUT_VALID   = 1;
    static const int INPUT_INVALID = 0;
    static const int INPUT_EOF     = -1;

    string prefixTransaksi;
    vector<unique_ptr<Barang>> etalase;
    vector<unique_ptr<Pelanggan>> daftarPelanggan;
    vector<unique_ptr<StrategiPromo>> daftarStrategiPromo;
    int totalPelangganTerlayani;
    int totalOmsetShift;

    // 4 produk baseline Versi 3d20: LAYAK, DISKON 20% (Minuman), DISKON 15%, & TIDAK LAYAK
    void inisialisasiKatalog() {
        etalase.clear();
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30, "20-10-2027"));
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "10-12-2026"));
        etalase.push_back(make_unique<BarangRumahTangga>(
                "BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40, "RUSAK_RINGAN"));
        etalase.push_back(make_unique<BarangKonsumsi>(
                "BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"));
    }

    void inisialisasiPelanggan() {
        daftarPelanggan.clear();
        daftarPelanggan.push_back(make_unique<PelangganReguler>("PLG-01", "Ibu Sari"));
        daftarPelanggan.push_back(make_unique<PelangganMember>("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        daftarPelanggan.push_back(make_unique<PelangganMember>("PLG-03", "Mba Rina", "MBR-2026-02"));
    }

    // Daftar strategi promo disimpan polimorfik dalam vector<unique_ptr<StrategiPromo>>.
    void inisialisasiStrategiPromo() {
        daftarStrategiPromo.clear();
        daftarStrategiPromo.push_back(make_unique<PromoNormal>());
        daftarStrategiPromo.push_back(make_unique<PromoJumatBerkah>());
        daftarStrategiPromo.push_back(make_unique<PromoHariRaya>());
        daftarStrategiPromo.push_back(make_unique<PromoBundling>());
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
        cout << "\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ";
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
        cout << "Masukkan Kode SKU Barang (misal BRG13): ";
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

    // Menampilkan menu strategi promo dan memvalidasi pilihan 1..daftarStrategiPromo.size().
    bool tanganiPilihStrategiPromo(Transaksi& trx) {
        int pilihan = 0;
        int jumlahPromo = static_cast<int>(daftarStrategiPromo.size());
        while (true) {
            cout << "\n" << string(82, '-') << "\n"
                 << "PILIH STRATEGI PROMO TRANSAKSI:\n";
            for (int i = 0; i < jumlahPromo; ++i) {
                const StrategiPromo* strategi = daftarStrategiPromo[static_cast<size_t>(i)].get();
                cout << "  " << (i + 1) << ". " << left << setw(18) << strategi->getNamaPromo()
                     << " - " << strategi->getDeskripsiPromo() << "\n";
            }
            cout << "Pilih Strategi Promo (1-" << jumlahPromo << "): ";
            int status = bacaBilanganBulat(pilihan);
            if (status == INPUT_EOF) {
                return false;
            }
            if (status == INPUT_INVALID) {
                cout << "[GALAT] Pilihan promo harus berupa angka bulat!\n";
                continue;
            }
            if (pilihan < 1 || pilihan > jumlahPromo) {
                cout << "[GALAT] Pilihan promo tidak valid! Masukkan angka 1-" << jumlahPromo << ".\n";
                continue;
            }
            const StrategiPromo* dipilih = daftarStrategiPromo[static_cast<size_t>(pilihan - 1)].get();
            int potongan = trx.terapkanStrategiPromo(dipilih);
            cout << "[PROMO] " << dipilih->getNamaPromo() << " diterapkan: -Rp "
                 << Barang::formatNominalRupiah(potongan) << ". Total setelah promo: Rp "
                 << Barang::formatNominalRupiah(trx.hitungTotalSetelahPromo()) << "\n";
            return true;
        }
    }

    bool tanganiRedeemPoinMember(Transaksi& trx, Pelanggan* pelangganDipilih) {
        auto* member = dynamic_cast<PelangganMember*>(pelangganDipilih);
        if (member == nullptr) {
            return true;
        }
        if (member->getPoin() < PelangganMember::MIN_REDEEM_POIN) {
            return true;
        }
        int jmlPoin = 0;
        while (true) {
            cout << "\n[REDEEM POIN] Saldo Anda "
                 << Barang::formatNominalRupiah(member->getPoin())
                 << " poin (min " << Barang::formatNominalRupiah(PelangganMember::MIN_REDEEM_POIN)
                 << " poin, 1 poin = Rp 1). Masukkan poin ditukar (0 = lewati): ";
            int statusRedeem = bacaBilanganBulat(jmlPoin);
            if (statusRedeem == INPUT_EOF) {
                return false;
            }
            if (statusRedeem == INPUT_INVALID) {
                cout << "[GALAT] Jumlah poin harus bilangan bulat!\n";
                continue;
            }
            if (jmlPoin == 0) {
                cout << "[INFO] Penukaran poin dilewati.\n";
                return true;
            }
            if (jmlPoin < 0) {
                cout << "[GALAT] Jumlah poin tidak boleh negatif!\n";
                continue;
            }
            if (jmlPoin < PelangganMember::MIN_REDEEM_POIN) {
                cout << "[GALAT] Penukaran poin minimal "
                     << Barang::formatNominalRupiah(PelangganMember::MIN_REDEEM_POIN) << " poin!\n";
                continue;
            }
            if (jmlPoin > member->getPoin()) {
                cout << "[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: "
                     << Barang::formatNominalRupiah(member->getPoin()) << " poin.\n";
                continue;
            }
            if (jmlPoin > trx.hitungTotalSetelahPromo()) {
                cout << "[GALAT] Poin ditukar tidak boleh melebihi total setelah promo Rp "
                     << Barang::formatNominalRupiah(trx.hitungTotalSetelahPromo()) << "!\n";
                continue;
            }
            int potongan = trx.terapkanRedeemPoin(jmlPoin);
            cout << "[OK] Berhasil menukar " << Barang::formatNominalRupiah(jmlPoin)
                 << " poin (-Rp " << Barang::formatNominalRupiah(potongan)
                 << "). Total tagihan akhir: Rp " << Barang::formatNominalRupiah(trx.hitungTotalAkhir()) << "\n";
            return true;
        }
    }

public:
    explicit Kasir(const string& prefixTransaksi)
        : prefixTransaksi(prefixTransaksi),
          totalPelangganTerlayani(0),
          totalOmsetShift(0) {
        inisialisasiKatalog();
        inisialisasiPelanggan();
        inisialisasiStrategiPromo();
    }

    void tampilkanHeaderProgram() const {
        cout << string(82, '=') << "\n"
             << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3D20)\n"
             << "        PBO ENGINE: INTERFACE & STRATEGY PATTERN (STRATEGI PROMO)\n"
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
             << "         Program Kasir 3d20 Selesai Dieksekusi dengan Bersih & Tertib.\n"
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

        if (!tanganiPilihStrategiPromo(trx)) {
            return 0;
        }

        if (!tanganiRedeemPoinMember(trx, pelangganDipilih)) {
            return 0;
        }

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
            int kekurangan = trx.hitungTotalAkhir() - trx.getUangBayar();
            cout << "[PERINGATAN] Uang kurang sebesar Rp " << Barang::formatNominalRupiah(kekurangan)
                 << "! Silakan bayar pas atau lebih.\n";
        }

        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");
        return trx.hitungTotalAkhir();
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

// endregion

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program (Versi 3d20):
 *    a. `Kasir` menginisialisasi 4 produk baseline (`BRG13`, `BRG06`, `BRG17`,
 *       `BRG12`), 3 pelanggan, serta `vector<unique_ptr<StrategiPromo>>` yang
 *       berisi 4 strategi promo konkret.
 *    b. Pada setiap sesi transaksi: kasir memilih pelanggan, mengisi keranjang
 *       belanja (nomor urut, mode cepat 1 unit `[9]`, atau scan SKU `[8]`),
 *       lalu memilih strategi promo (`[1]-[4]`) setelah selesai entri item (`0`).
 *    c. `Transaksi::terapkanStrategiPromo(...)` memanggil method kontrak
 *       `hitungPotonganPromo(daftarItem, totalTagihan)` secara polimorfik.
 *    d. Jika pelanggan adalah `PelangganMember` dengan saldo >= 1.000 poin,
 *       redeem poin divalidasi maksimal sebesar `hitungTotalSetelahPromo()`.
 *    e. Pelunasan mengurangi stok, menambah poin member dari `hitungTotalAkhir()`,
 *       mencetak struk ke terminal, dan mengekspor nota resmi `struk_*.txt`.
 *
 * 2. Catatan Teknis & Pembeda Bahasa (`interface` C++ vs Java):
 *    - Di C++, kontrak `interface` dibangun menggunakan class dengan seluruh
 *      method pure virtual (`= 0`) dan `virtual ~StrategiPromo() = default;`,
 *      lalu diimplementasikan melalui pewarisan publik `: public StrategiPromo`.
 *    - Di Java, kontrak ini memakai kata kunci khusus `interface` dan
 *      `implements`.
 *    - *Strategy Pattern & Open-Closed Principle (OCP)*: `Transaksi` tidak
 *      perlu diubah setiap kali ada event promo baru, karena `Transaksi` hanya
 *      bergantung pada pointer abstraksi `const StrategiPromo*` (*Loose Coupling*).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa menambahkan `virtual ~StrategiPromo() = default;` pada interface
 *      C++ -> berisiko Undefined Behavior saat `unique_ptr<StrategiPromo>`
 *      menghapus objek turunan.
 *    - Lupa menuliskan `const` pada method `override` di subclass (harus cocok
 *      persis dengan tanda tangan pure virtual di `StrategiPromo`, misalnya
 *      `getNamaPromo() const override`) -> compiler menganggap subclass masih
 *      abstrak!
 *    - Membiarkan potongan promo melebihi `totalTagihan` atau mengizinkan
 *      redeem poin melebihi `hitungTotalSetelahPromo()` sehingga total negatif.
 * ============================================================================
 */
// endregion
