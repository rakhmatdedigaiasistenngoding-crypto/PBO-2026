// region HEADER & DOKUMENTASI VERSI 3e10
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3e10 (C++)
 * ============================================================================
 * Nama Program  : Program_Kasir_3e10.cpp
 * Versi Program : Versi 3e10 (Persistence: Repository Pattern Polimorfis - CSV)
 *
 * Deskripsi & Evolusi dari Versi 3d30 ke Versi 3e10:
 * Pada Versi 3d30, seluruh data barang (`etalase`) dan `daftarPelanggan` masih
 * di-hardcode di dalam RAM. Begitu program ditutup, stok yang sudah terjual
 * dan saldo poin Member yang berubah langsung ter-reset kembali ke angka awal!
 * Pada Versi 3e10, kita tetap mempertahankan seluruh pilar PBO 3d10-3d30
 * (`Barang`, `Pelanggan`, `StrategiPromo`, `Diskonable`, dan `Cetakable`),
 * lalu menambahkan lapisan **Persistence** memakai **Repository Pattern Polimorfis**:
 * 1. Kontrak `class BarangRepository` & `class PelangganRepository` (Pure Virtual):
 *    - `muatSemua()` untuk memuat & merekonstruksi objek dari media simpan.
 *    - `simpanSemua(...)` untuk menyimpan kondisi terbaru objek ke disk.
 * 2. Implementasi Konkret CSV (UTF-8 tanpa BOM, pemisah titik koma `;`):
 *    - `CsvBarangRepository` -> berkas `katalog_3e10.csv`
 *      Format baris: `kode;nama;kategori;harga;stok;jenis_subclass;info_khusus`
 *      Otomatis *seed* 4 produk baseline (BRG02, BRG15, BRG09, BRG20) bila
 *      berkas belum tersedia, lalu merekonstruksi `BarangKonsumsi` vs
 *      `BarangRumahTangga` secara polimorfis saat `muatSemua()`.
 *    - `CsvPelangganRepository` -> berkas `pelanggan_3e10.csv`
 *      Format baris: `id;nama;tipe;no_member;poin`
 *      Otomatis *seed* 3 pelanggan baseline (PLG-01 Ibu Sari, PLG-02 Pak Andi,
 *      PLG-03 Mba Rina) bila berkas belum ada, serta merekonstruksi
 *      `PelangganReguler` vs `PelangganMember`.
 * 3. Dependency Injection (DI) & Auto-Sync di `Kasir`:
 *    - `Kasir` menerima `unique_ptr<BarangRepository>` &
 *      `unique_ptr<PelangganRepository>` lewat konstruktor, memanggil
 *      `muatSemua()` saat `inisialisasi()`, dan otomatis menyinkronkan kedua
 *      repositori via `simpanSemua(...)` tepat setelah transaksi dibayar lunas.
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - *In-Memory* vs *Repository* = **Main Game Tanpa Save vs Memory Card / Cloud Save**:
 *   Program 3a-3d itu seperti main konsol tanpa *Memory Card*—begitu listrik
 *   mati, progres stok & poin balik ke nol. Dengan *Repository*, tiap selesai
 *   checkout program langsung menekan tombol *Save* ke berkas CSV!
 * - *Repository Interface* = **Colokan Adaptor Universal**:
 *   `Kasir` cukup memanggil `barangRepo->simpanSemua(etalase)` lewat kontrak
 *   `BarangRepository`. Ia tidak peduli di balik layar data disimpan ke CSV
 *   (`CsvBarangRepository`) atau nanti diganti ke SQLite—persis seperti HP
 *   yang tetap ngecas pakai kabel USB baik dari stopkontak maupun powerbank.
 *
 * Standar Penamaan Internasional (C++ Core Guidelines / Google C++ Style):
 * - Interface / Class : PascalCase (`BarangRepository`, `CsvBarangRepository`)
 * - Method / Atribut  : camelCase (`muatSemua`, `simpanSemua`, `barangRepo`)
 * - Konstanta         : UPPER_SNAKE_CASE (`PEMISAH_CSV`, `VERSI_PROGRAM`)
 *
 * Komparasi Singkat C++ (Acuan Dasar) vs Java:
 * - Di Java, kontrak Repository cukup memakai `interface`; di C++, kontrak
 *   dibuat dengan *abstract class* yang seluruh method-nya pure virtual (`= 0`)
 *   plus `virtual ~...() = default;`.
 * - Koleksi polimorfis di C++ memakai `vector<unique_ptr<Barang>>` agar
 *   memori objek turunan terbebas otomatis (RAII) tanpa `delete` manual.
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

// region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)

// Forward declaration agar StrategiPromo dapat mereferensikan ItemBelanja.
class ItemBelanja;

// Kontrak interface Diskonable (ISP: terpisah dari kemampuan cetak).
class Diskonable {
public:
    virtual ~Diskonable() = default;

    virtual int hitungNominalDiskon() const = 0;

    virtual int hitungHargaSetelahDiskon() const = 0;

    virtual string getLabelDiskon() const = 0;
};

// Kontrak interface Cetakable: seragamkan pencetakan lintas hierarki class.
class Cetakable {
public:
    virtual ~Cetakable() = default;

    virtual string formatTeksCetak() const = 0;

    virtual void cetakKeKonsol() const = 0;
};

// Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
// secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
class StrategiPromo {
public:
    virtual ~StrategiPromo() = default;

    virtual string getNamaPromo() const = 0;

    virtual string getDeskripsiPromo() const = 0;

    virtual int hitungPotonganPromo(const vector<ItemBelanja>& daftarItem, int totalTagihan) const = 0;
};

// endregion

// region HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE

// Multiple Interface Inheritance di C++: Barang menandatangani Diskonable & Cetakable
// sekaligus tetap menjadi abstract class (memiliki pure virtual method = 0).
class Barang : public Diskonable, public Cetakable {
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

    ~Barang() override = default;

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

    // Kontrak pure virtual method dari 3d10 yang wajib di-override tiap subclass.
    virtual bool isLayakJual() const = 0;
    virtual int hitungHargaJual() const = 0;
    virtual string getLabelStatusJual() const = 0;
    virtual string getJenisSubclass() const = 0;
    virtual string getInfoKhusus() const = 0;

    // Implementasi kontrak interface Diskonable pada induk abstrak Barang.
    int hitungNominalDiskon() const override {
        return max(0, harga - hitungHargaJual());
    }

    int hitungHargaSetelahDiskon() const override {
        return hitungHargaJual();
    }

    string getLabelDiskon() const override {
        return getLabelStatusJual();
    }

    // Implementasi kontrak interface Cetakable pada induk abstrak Barang.
    string formatTeksCetak() const override {
        return "[" + kode + "] " + nama
                + " | Harga Jual: Rp " + formatRupiah(hitungHargaJual())
                + " | Stok: " + to_string(stok)
                + " | Status: " + getLabelStatusJual();
    }

    void cetakKeKonsol() const override {
        tampilkanDetail();
    }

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
             << "Harga Normal    : Rp " << formatRupiah(harga)
             << " | Harga Jual: Rp " << formatRupiah(hitungHargaJual())
             << " | Stok: " << stok << "\n"
             << "Tgl. Kadaluarsa : " << tanggalKadaluarsa
             << " | Status Jual: " << getLabelStatusJual()
             << " | Diskonable: -Rp " << formatRupiah(hitungNominalDiskon()) << "\n";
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
             << "Harga Normal    : Rp " << formatRupiah(harga)
             << " | Harga Jual: Rp " << formatRupiah(hitungHargaJual())
             << " | Stok: " << stok << "\n"
             << "Kondisi Kemasan : " << kondisiKemasan
             << " | Status Jual: " << getLabelStatusJual()
             << " | Diskonable: -Rp " << formatRupiah(hitungNominalDiskon()) << "\n";
        if (kondisiKemasan == "RUSAK_RINGAN") {
            cout << "[PROMO] Kemasan rusak ringan: otomatis diskon 15%!\n";
        } else if (kondisiKemasan == "RUSAK_BERAT") {
            cout << "[DITOLAK] Kemasan rusak berat, dilarang dijual!\n";
        }
    }
};

// endregion

// region HIERARKI 2: ABSTRACT PELANGGAN IMPLEMENTS CETAKABLE

class Pelanggan : public Cetakable {
protected:
    string idPelanggan;
    string namaPelanggan;

public:
    Pelanggan(const string& idPelanggan, const string& namaPelanggan)
        : idPelanggan(idPelanggan), namaPelanggan(namaPelanggan) {}

    ~Pelanggan() override = default;

    string getIdPelanggan() const { return idPelanggan; }
    string getNamaPelanggan() const { return namaPelanggan; }

    virtual string getJenisPelanggan() const = 0;
    virtual int hitungPoinBaru(int totalBelanja) const = 0;
    virtual int prosesPoinBelanja(int totalBelanja) = 0;
    virtual void tampilkanInfo() const = 0;

    virtual string getRingkasanStatus() const {
        return namaPelanggan + " [" + getJenisPelanggan() + "]";
    }

    // Implementasi interface Cetakable pada Pelanggan.
    string formatTeksCetak() const override {
        return getRingkasanStatus();
    }

    void cetakKeKonsol() const override {
        tampilkanInfo();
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

// region LAPISAN PERSISTENCE: REPOSITORY PATTERN POLIMORFIS (VERSI 3e10)

/**
 * Kontrak abstraksi akses data Barang.
 * Kasir cukup mengenal "apa yang bisa dilakukan" (muatSemua & simpanSemua),
 * tanpa peduli "di mana" data disimpan (CSV / SQLite).
 */
class BarangRepository {
public:
    virtual ~BarangRepository() = default;

    virtual vector<unique_ptr<Barang>> muatSemua() = 0;

    virtual void simpanSemua(const vector<unique_ptr<Barang>>& daftarBarang) = 0;
};

/**
 * Kontrak abstraksi akses data Pelanggan beserta saldo poin Member-nya.
 */
class PelangganRepository {
public:
    virtual ~PelangganRepository() = default;

    virtual vector<unique_ptr<Pelanggan>> muatSemua() = 0;

    virtual void simpanSemua(const vector<unique_ptr<Pelanggan>>& daftarPelanggan) = 0;
};

namespace CsvUtil {
    inline string trim(const string& teks) {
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

    inline bool equalsIgnoreCase(const string& a, const string& b) {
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

    inline bool startsWithIgnoreCase(const string& teks, const string& prefix) {
        if (teks.size() < prefix.size()) {
            return false;
        }
        return equalsIgnoreCase(teks.substr(0, prefix.size()), prefix);
    }

    inline void stripUtf8Bom(string& teks) {
        if (teks.size() >= 3
                && static_cast<unsigned char>(teks[0]) == 0xEF
                && static_cast<unsigned char>(teks[1]) == 0xBB
                && static_cast<unsigned char>(teks[2]) == 0xBF) {
            teks.erase(0, 3);
        }
    }

    inline vector<string> split(const string& teks, char pemisah) {
        vector<string> hasil;
        size_t awal = 0;
        while (true) {
            size_t pos = teks.find(pemisah, awal);
            if (pos == string::npos) {
                hasil.push_back(teks.substr(awal));
                break;
            }
            hasil.push_back(teks.substr(awal, pos - awal));
            awal = pos + 1;
        }
        return hasil;
    }

    inline string bersihkanTeksCsv(string teks) {
        for (char& ch : teks) {
            if (ch == ';' || ch == '\r' || ch == '\n') {
                ch = (ch == ';') ? ',' : ' ';
            }
        }
        return teks;
    }

    inline bool parseIntStrict(const string& teks, int& out) {
        string bersih = trim(teks);
        if (bersih.empty()) {
            return false;
        }
        try {
            size_t idx = 0;
            long long val = stoll(bersih, &idx, 10);
            if (idx != bersih.size()
                    || val < numeric_limits<int>::min()
                    || val > numeric_limits<int>::max()) {
                return false;
            }
            out = static_cast<int>(val);
            return true;
        } catch (...) {
            return false;
        }
    }
}

/**
 * Implementasi BarangRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: kode;nama;kategori;harga;stok;jenis_subclass;info_khusus
 */
class CsvBarangRepository : public BarangRepository {
private:
    static constexpr char PEMISAH_CSV = ';';
    static inline const string HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";

    string pathCsv;

    // 4 produk baseline acak Versi 3e10 (2 ganjil, 2 genap dari Master BRG01-BRG20).
    static vector<unique_ptr<Barang>> buatDataSeedAwal() {
        vector<unique_ptr<Barang>> seed;
        seed.push_back(make_unique<BarangKonsumsi>(
                "BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-12-2026"));
        seed.push_back(make_unique<BarangRumahTangga>(
                "BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "BAIK"));
        seed.push_back(make_unique<BarangKonsumsi>(
                "BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "15-10-2027"));
        seed.push_back(make_unique<BarangRumahTangga>(
                "BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_BERAT"));
        return seed;
    }

public:
    explicit CsvBarangRepository(const string& pathCsv = "katalog_3e10.csv") {
        string bersih = CsvUtil::trim(pathCsv);
        this->pathCsv = bersih.empty() ? "katalog_3e10.csv" : bersih;
    }

    string getPathCsv() const { return pathCsv; }

    vector<unique_ptr<Barang>> muatSemua() override {
        ifstream cek(pathCsv, ios::binary | ios::ate);
        if (!cek.is_open() || cek.tellg() == 0) {
            if (cek.is_open()) {
                cek.close();
            }
            vector<unique_ptr<Barang>> seed = buatDataSeedAwal();
            simpanSemua(seed);
            cout << "[REPOSITORY] Seed awal barang ditulis ke " << pathCsv
                 << " (" << seed.size() << " produk).\n";
            return seed;
        }
        cek.close();

        ifstream pembaca(pathCsv, ios::binary);
        if (!pembaca.is_open()) {
            cout << "[PERINGATAN] Gagal membaca berkas '" << pathCsv
                 << "', menggunakan data seed sementara.\n";
            return buatDataSeedAwal();
        }

        vector<unique_ptr<Barang>> hasil;
        string baris;
        bool barisPertama = true;
        while (getline(pembaca, baris)) {
            if (!baris.empty() && baris.back() == '\r') {
                baris.pop_back();
            }
            if (barisPertama) {
                CsvUtil::stripUtf8Bom(baris);
                barisPertama = false;
            }
            string bersih = CsvUtil::trim(baris);
            if (bersih.empty() || CsvUtil::startsWithIgnoreCase(bersih, "kode;")) {
                continue;
            }
            vector<string> kolom = CsvUtil::split(bersih, PEMISAH_CSV);
            if (kolom.size() < 7) {
                continue;
            }
            string kode = CsvUtil::trim(kolom[0]);
            string nama = CsvUtil::trim(kolom[1]);
            string kategori = CsvUtil::trim(kolom[2]);
            int harga = 0;
            int stok = 0;
            if (!CsvUtil::parseIntStrict(kolom[3], harga)
                    || !CsvUtil::parseIntStrict(kolom[4], stok)) {
                continue;
            }
            string jenisSubclass = CsvUtil::trim(kolom[5]);
            string infoKhusus = CsvUtil::trim(kolom[6]);

            // Rekonstruksi Polimorfis (Hydration): teks CSV -> instance subclass yang tepat.
            if (CsvUtil::equalsIgnoreCase(jenisSubclass, "BarangKonsumsi")
                    || CsvUtil::equalsIgnoreCase(jenisSubclass, "KONSUMSI")) {
                hasil.push_back(make_unique<BarangKonsumsi>(
                        kode, nama, kategori, harga, stok, infoKhusus));
            } else if (CsvUtil::equalsIgnoreCase(jenisSubclass, "BarangRumahTangga")
                    || CsvUtil::equalsIgnoreCase(jenisSubclass, "RUMAH_TANGGA")) {
                hasil.push_back(make_unique<BarangRumahTangga>(
                        kode, nama, kategori, harga, stok, infoKhusus));
            }
        }
        if (hasil.empty()) {
            vector<unique_ptr<Barang>> seed = buatDataSeedAwal();
            simpanSemua(seed);
            cout << "[PERINGATAN] Isi '" << pathCsv
                 << "' tidak memuat data barang valid; menulis ulang data seed ("
                 << seed.size() << " produk).\n";
            return seed;
        }
        return hasil;
    }

    void simpanSemua(const vector<unique_ptr<Barang>>& daftarBarang) override {
        ofstream penulis(pathCsv, ios::binary);
        if (!penulis.is_open()) {
            cout << "[PERINGATAN] Gagal menyimpan katalog ke '" << pathCsv << "'.\n";
            return;
        }
        penulis << HEADER_CSV << "\n";
        for (const auto& b : daftarBarang) {
            if (b == nullptr) {
                continue;
            }
            string infoKhususCsv;
            if (const auto* konsumsi = dynamic_cast<const BarangKonsumsi*>(b.get())) {
                infoKhususCsv = konsumsi->getTanggalKadaluarsa();
            } else if (const auto* rumahTangga = dynamic_cast<const BarangRumahTangga*>(b.get())) {
                infoKhususCsv = rumahTangga->getKondisiKemasan();
            }
            penulis << CsvUtil::bersihkanTeksCsv(b->getKode()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(b->getNama()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(b->getKategori()) << PEMISAH_CSV
                    << b->getHarga() << PEMISAH_CSV
                    << b->getStok() << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(b->getJenisSubclass()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(infoKhususCsv) << "\n";
        }
    }
};

/**
 * Implementasi PelangganRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: id;nama;tipe;no_member;poin
 */
class CsvPelangganRepository : public PelangganRepository {
private:
    static constexpr char PEMISAH_CSV = ';';
    static inline const string HEADER_CSV = "id;nama;tipe;no_member;poin";

    string pathCsv;

    static vector<unique_ptr<Pelanggan>> buatDataSeedAwal() {
        vector<unique_ptr<Pelanggan>> seed;
        seed.push_back(make_unique<PelangganReguler>("PLG-01", "Ibu Sari"));
        seed.push_back(make_unique<PelangganMember>("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        seed.push_back(make_unique<PelangganMember>("PLG-03", "Mba Rina", "MBR-2026-02", 0));
        return seed;
    }

public:
    explicit CsvPelangganRepository(const string& pathCsv = "pelanggan_3e10.csv") {
        string bersih = CsvUtil::trim(pathCsv);
        this->pathCsv = bersih.empty() ? "pelanggan_3e10.csv" : bersih;
    }

    string getPathCsv() const { return pathCsv; }

    vector<unique_ptr<Pelanggan>> muatSemua() override {
        ifstream cek(pathCsv, ios::binary | ios::ate);
        if (!cek.is_open() || cek.tellg() == 0) {
            if (cek.is_open()) {
                cek.close();
            }
            vector<unique_ptr<Pelanggan>> seed = buatDataSeedAwal();
            simpanSemua(seed);
            cout << "[REPOSITORY] Seed awal pelanggan ditulis ke " << pathCsv
                 << " (" << seed.size() << " pelanggan).\n";
            return seed;
        }
        cek.close();

        ifstream pembaca(pathCsv, ios::binary);
        if (!pembaca.is_open()) {
            cout << "[PERINGATAN] Gagal membaca berkas '" << pathCsv
                 << "', menggunakan data seed sementara.\n";
            return buatDataSeedAwal();
        }

        vector<unique_ptr<Pelanggan>> hasil;
        string baris;
        bool barisPertama = true;
        while (getline(pembaca, baris)) {
            if (!baris.empty() && baris.back() == '\r') {
                baris.pop_back();
            }
            if (barisPertama) {
                CsvUtil::stripUtf8Bom(baris);
                barisPertama = false;
            }
            string bersih = CsvUtil::trim(baris);
            if (bersih.empty() || CsvUtil::startsWithIgnoreCase(bersih, "id;")) {
                continue;
            }
            vector<string> kolom = CsvUtil::split(bersih, PEMISAH_CSV);
            if (kolom.size() < 5) {
                continue;
            }
            string id = CsvUtil::trim(kolom[0]);
            string nama = CsvUtil::trim(kolom[1]);
            string tipe = CsvUtil::trim(kolom[2]);
            string noMember = CsvUtil::trim(kolom[3]);
            int poin = 0;
            if (!CsvUtil::parseIntStrict(kolom[4], poin)) {
                poin = 0;
            }

            // Rekonstruksi Polimorfis PelangganReguler vs PelangganMember.
            if (CsvUtil::equalsIgnoreCase(tipe, "Member")) {
                hasil.push_back(make_unique<PelangganMember>(id, nama, noMember, poin));
            } else {
                hasil.push_back(make_unique<PelangganReguler>(id, nama));
            }
        }
        if (hasil.empty()) {
            vector<unique_ptr<Pelanggan>> seed = buatDataSeedAwal();
            simpanSemua(seed);
            cout << "[PERINGATAN] Isi '" << pathCsv
                 << "' tidak memuat data pelanggan valid; menulis ulang data seed ("
                 << seed.size() << " pelanggan).\n";
            return seed;
        }
        return hasil;
    }

    void simpanSemua(const vector<unique_ptr<Pelanggan>>& daftarPelanggan) override {
        ofstream penulis(pathCsv, ios::binary);
        if (!penulis.is_open()) {
            cout << "[PERINGATAN] Gagal menyimpan pelanggan ke '" << pathCsv << "'.\n";
            return;
        }
        penulis << HEADER_CSV << "\n";
        for (const auto& p : daftarPelanggan) {
            if (p == nullptr) {
                continue;
            }
            if (const auto* member = dynamic_cast<const PelangganMember*>(p.get())) {
                penulis << CsvUtil::bersihkanTeksCsv(member->getIdPelanggan()) << PEMISAH_CSV
                        << CsvUtil::bersihkanTeksCsv(member->getNamaPelanggan()) << PEMISAH_CSV
                        << "Member" << PEMISAH_CSV
                        << CsvUtil::bersihkanTeksCsv(member->getNoMember()) << PEMISAH_CSV
                        << member->getPoin() << "\n";
            } else {
                penulis << CsvUtil::bersihkanTeksCsv(p->getIdPelanggan()) << PEMISAH_CSV
                        << CsvUtil::bersihkanTeksCsv(p->getNamaPelanggan()) << PEMISAH_CSV
                        << "Reguler" << PEMISAH_CSV
                        << "-" << PEMISAH_CSV
                        << "0\n";
            }
        }
    }
};

// endregion

// region ITEMBELANJA (CETAKABLE) & IMPLEMENTASI STRATEGI PROMO

class ItemBelanja : public Cetakable {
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

    string formatTeksCetak() const override {
        if (barang == nullptr) {
            return "-";
        }
        return barang->getNama() + " x " + to_string(kuantitas)
                + " = Rp " + Barang::formatNominalRupiah(hitungSubtotal());
    }

    void cetakKeKonsol() const override {
        cout << formatTeksCetak() << "\n";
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
    string getNamaPromo() const override {
        return "Promo Jumat Berkah";
    }

    string getDeskripsiPromo() const override {
        return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
    }

    int hitungPotonganPromo(const vector<ItemBelanja>& daftarItem, int totalTagihan) const override {
        if (totalTagihan < 30000) {
            return 0;
        }
        int subtotalEligible = 0;
        for (const auto& item : daftarItem) {
            Barang* barang = item.getBarang();
            if (barang == nullptr) {
                continue;
            }
            const string kategori = barang->getKategori();
            if (CsvUtil::equalsIgnoreCase(kategori, "Sembako")
                    || CsvUtil::equalsIgnoreCase(kategori, "Minuman")) {
                subtotalEligible += item.hitungSubtotal();
            }
        }
        return min(totalTagihan, (subtotalEligible * 10) / 100);
    }
};

class PromoHariRaya : public StrategiPromo {
public:
    string getNamaPromo() const override {
        return "Promo Hari Raya";
    }

    string getDeskripsiPromo() const override {
        return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
    }

    int hitungPotonganPromo(const vector<ItemBelanja>& /*daftarItem*/, int totalTagihan) const override {
        if (totalTagihan >= 75000) {
            return min(totalTagihan, 10000);
        }
        return 0;
    }
};

class PromoBundling : public StrategiPromo {
public:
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
            if (item.getBarang() == nullptr) {
                continue;
            }
            string kodeUpper = item.getBarang()->getKode();
            transform(kodeUpper.begin(), kodeUpper.end(), kodeUpper.begin(),
                      [](unsigned char c) { return static_cast<char>(toupper(c)); });
            qtyPerSku[kodeUpper] += item.getKuantitas();
        }
        int totalPotongan = 0;
        for (const auto& entry : qtyPerSku) {
            if (entry.second >= 3) {
                totalPotongan += (entry.second / 3) * 2500;
            }
        }
        return min(totalTagihan, totalPotongan);
    }
};

// endregion

// region TRANSAKSI (DISKONABLE, CETAKABLE) & KASIR CONTROLLER (DEPENDENCY INJECTION)

class Transaksi : public Diskonable, public Cetakable {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3e10";
    static inline const string namaMahasiswa   = "Budi Santoso";
    static inline const string npmMahasiswa    = "22081010099";
    static inline const string kelasMahasiswa  = "IF-26-PBO";
    static inline const PromoNormal DEFAULT_PROMO{};

    string noTransaksi;
    Pelanggan* pelanggan;
    vector<ItemBelanja> daftarItem;
    const StrategiPromo* strategiPromo;
    int potonganPromo;
    int poinDitukar;
    int potonganPoin;
    int uangBayar;
    int poinDidapat;

    vector<string> buatRingkasanPembayaran() const {
        vector<string> baris;
        baris.push_back("Total Belanja         : Rp " + Barang::formatNominalRupiah(hitungTotalTagihan()));
        if (potonganPromo > 0) {
            baris.push_back("Promo (" + strategiPromo->getNamaPromo() + "): -Rp "
                    + Barang::formatNominalRupiah(potonganPromo));
        } else {
            baris.push_back("Promo (" + strategiPromo->getNamaPromo() + "): Rp 0");
        }
        if (poinDitukar > 0) {
            baris.push_back("Redeem Poin (" + to_string(poinDitukar) + " pt) : -Rp "
                    + Barang::formatNominalRupiah(potonganPoin));
        }
        baris.push_back("Total Diskon Faktur   : -Rp " + Barang::formatNominalRupiah(hitungNominalDiskon())
                + " [" + getLabelDiskon() + "]");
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
        string kodeNormal = CsvUtil::trim(kodeBarang);
        if (kodeNormal.empty()) {
            return nullptr;
        }
        for (const auto& b : etalase) {
            if (b != nullptr && CsvUtil::equalsIgnoreCase(b->getKode(), kodeNormal)) {
                return b.get();
            }
        }
        return nullptr;
    }

    string getNoTransaksi() const { return noTransaksi; }
    Pelanggan* getPelanggan() const { return pelanggan; }
    const StrategiPromo* getStrategiPromo() const { return strategiPromo; }
    int getPotonganPromo() const { return potonganPromo; }
    int getPoinDitukar() const { return poinDitukar; }
    int getPotonganPoin() const { return potonganPoin; }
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

    bool tambahItem(Barang* barang, int kuantitas) {
        if (barang == nullptr || kuantitas <= 0 || !barang->isLayakJual()) {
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

    // Implementasi kontrak Multiple Interface 1: Diskonable.
    int hitungNominalDiskon() const override {
        return potonganPromo + potonganPoin;
    }

    int hitungHargaSetelahDiskon() const override {
        return hitungTotalAkhir();
    }

    string getLabelDiskon() const override {
        if (hitungNominalDiskon() == 0) {
            return "NORMAL";
        }
        if (potonganPromo > 0 && potonganPoin > 0) {
            return strategiPromo->getNamaPromo() + " + Redeem " + to_string(poinDitukar) + " poin";
        }
        if (potonganPromo > 0) {
            return strategiPromo->getNamaPromo();
        }
        return "Redeem " + to_string(poinDitukar) + " poin";
    }

    // Implementasi kontrak Multiple Interface 2: Cetakable.
    string formatTeksCetak() const override {
        string namaPlg = (pelanggan != nullptr) ? pelanggan->getNamaPelanggan() : "-";
        return "[" + noTransaksi + "] " + namaPlg
                + " | Akhir: Rp " + Barang::formatNominalRupiah(hitungTotalAkhir())
                + " | Diskon: Rp " + Barang::formatNominalRupiah(hitungNominalDiskon())
                + " (" + getLabelDiskon() + ")";
    }

    void cetakKeKonsol() const override {
        cetakStruk();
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
            if (daftarItem[i].getBarang() != nullptr) {
                cout << "   " << daftarItem[i].getBarang()->getInfoKhusus() << "\n";
            }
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
               << " (Repository Pattern Polimorfis)\n"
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
    static inline const string VERSI_PROGRAM   = "Versi 3e10";
    static inline const string namaMahasiswa   = "Budi Santoso";
    static inline const string npmMahasiswa    = "22081010099";
    static inline const string kelasMahasiswa  = "IF-26-PBO";

    static const int INPUT_VALID   = 1;
    static const int INPUT_INVALID = 0;
    static const int INPUT_EOF     = -1;

    string prefixTransaksi;
    unique_ptr<BarangRepository> barangRepo;
    unique_ptr<PelangganRepository> pelangganRepo;
    vector<unique_ptr<Barang>> etalase;
    vector<unique_ptr<Pelanggan>> daftarPelanggan;
    vector<unique_ptr<StrategiPromo>> daftarPromo;
    vector<Transaksi> riwayatTransaksi;
    int totalPelangganTerlayani;
    int totalOmsetShift;

    // Muat data polimorfis dari Repository saat aplikasi dibuka (Load phase).
    void inisialisasi() {
        etalase = barangRepo->muatSemua();
        daftarPelanggan = pelangganRepo->muatSemua();
        inisialisasiPromo();
    }

    void inisialisasiPromo() {
        daftarPromo.clear();
        daftarPromo.push_back(make_unique<PromoNormal>());
        daftarPromo.push_back(make_unique<PromoJumatBerkah>());
        daftarPromo.push_back(make_unique<PromoHariRaya>());
        daftarPromo.push_back(make_unique<PromoBundling>());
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
        tambahKeTransaksiDenganGuard(trx, target, 1, "(Cepat 1 Unit) ");
        return true;
    }

    bool tanganiModeScanSku(Transaksi& trx) {
        cout << "Masukkan Kode SKU Barang (misal BRG09): ";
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
        tambahKeTransaksiDenganGuard(trx, target, qty, "(Scan SKU " + target->getKode() + ") ");
        return true;
    }

    bool tanganiPemilihanStrategiPromo(Transaksi& trx) {
        int pilihan = 0;
        int jumlahPromo = static_cast<int>(daftarPromo.size());
        while (true) {
            cout << "\n" << string(82, '-') << "\n"
                 << "PILIH STRATEGI PROMO TRANSAKSI:\n";
            for (int i = 0; i < jumlahPromo; ++i) {
                const StrategiPromo* p = daftarPromo[static_cast<size_t>(i)].get();
                cout << "  " << (i + 1) << ". " << left << setw(19) << p->getNamaPromo()
                     << " - " << p->getDeskripsiPromo() << "\n";
            }
            cout << "Pilih Strategi Promo (1-" << jumlahPromo << "): ";
            int statusPromo = bacaBilanganBulat(pilihan);
            if (statusPromo == INPUT_EOF) {
                return false;
            }
            if (statusPromo == INPUT_INVALID || pilihan < 1 || pilihan > jumlahPromo) {
                cout << "[GALAT] Pilihan promo tidak valid! Masukkan angka 1-" << jumlahPromo << ".\n";
                continue;
            }
            const StrategiPromo* dipilih = daftarPromo[static_cast<size_t>(pilihan - 1)].get();
            int potongan = trx.terapkanStrategiPromo(dipilih);
            cout << "[PROMO] " << dipilih->getNamaPromo() << " diterapkan: -Rp "
                 << Barang::formatNominalRupiah(potongan)
                 << ". Total setelah promo: Rp " << Barang::formatNominalRupiah(trx.hitungTotalSetelahPromo()) << "\n";
            return true;
        }
    }

    bool tanganiRedeemPoinMember(Transaksi& trx, Pelanggan* pelangganDipilih) {
        auto* member = dynamic_cast<PelangganMember*>(pelangganDipilih);
        if (member == nullptr) {
            return true;
        }
        if (member->getPoin() < PelangganMember::MIN_REDEEM_POIN || trx.hitungTotalSetelahPromo() <= 0) {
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
                cout << "[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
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
    /**
     * Dependency Injection via Constructor:
     * Kasir tidak membuat sendiri `CsvBarangRepository` secara keras di dalam
     * inisialisasi, melainkan disuntikkan lewat parameter kontrak abstrak.
     */
    Kasir(const string& prefixTransaksi,
          unique_ptr<BarangRepository> barangRepo,
          unique_ptr<PelangganRepository> pelangganRepo)
        : prefixTransaksi(prefixTransaksi),
          barangRepo(barangRepo ? move(barangRepo) : make_unique<CsvBarangRepository>()),
          pelangganRepo(pelangganRepo ? move(pelangganRepo) : make_unique<CsvPelangganRepository>()),
          totalPelangganTerlayani(0),
          totalOmsetShift(0) {
        inisialisasi();
    }

    // Polymorphic Helper Method: menerima objek apa pun yang menandatangani Cetakable.
    void cetakDokumenCetakable(const Cetakable* objekCetak) const {
        if (objekCetak != nullptr) {
            objekCetak->cetakKeKonsol();
        }
    }

    // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit.
    int hitungTotalPotensiDiskonEtalase() const {
        int totalPotensi = 0;
        for (const auto& item : etalase) {
            const Diskonable* itemDiskon = item.get();
            if (itemDiskon != nullptr) {
                totalPotensi += itemDiskon->hitungNominalDiskon();
            }
        }
        return totalPotensi;
    }

    void tampilkanHeaderProgram() const {
        cout << string(82, '=') << "\n"
             << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3e10)\n"
             << "     PBO ENGINE: REPOSITORY PATTERN POLIMORFIS (CSV PERSISTENCE LAYER)\n"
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
             << "         Program Kasir 3e10 Selesai Dieksekusi dengan Bersih & Tertib.\n"
             << "Pengembang : " << NAMA_PENGEMBANG << "\n"
             << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa
             << " | Kelas: " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(82, '=') << "\n";
    }

    void tampilkanDetailKatalog() const {
        cout << "\nINSPEKSI DETAIL KATALOG DARI REPOSITORY VIA CETAKABLE & DISKONABLE:\n"
             << string(82, '-') << "\n";
        for (const auto& b : etalase) {
            cetakDokumenCetakable(b.get());
            cout << "Ringkasan Cetak : " << b->formatTeksCetak() << "\n"
                 << string(82, '-') << "\n";
        }
        cout << "[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp "
             << Barang::formatNominalRupiah(hitungTotalPotensiDiskonEtalase()) << "\n";
    }

    void tampilkanDaftarPelanggan() const {
        cout << "\nDAFTAR PELANGGAN TERDAFTAR (TERMUAT DARI REPOSITORY):\n"
             << string(69, '-') << "\n"
             << "| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |\n"
             << string(69, '-') << "\n";
        for (size_t i = 0; i < daftarPelanggan.size(); ++i) {
            cout << "| " << right << setw(2) << (i + 1) << " ";
            cetakDokumenCetakable(daftarPelanggan[i].get());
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
        cout << "[INFO] Melayani: " << pelangganDipilih->formatTeksCetak() << "\n";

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

        if (!tanganiPemilihanStrategiPromo(trx)) {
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
        // Save phase: sinkronkan mutasi stok & saldo poin ke CSV segera setelah transaksi lunas.
        barangRepo->simpanSemua(etalase);
        pelangganRepo->simpanSemua(daftarPelanggan);
        riwayatTransaksi.push_back(trx);
        cetakDokumenCetakable(&trx);
        cout << "[PERSISTENCE] Katalog & saldo pelanggan berhasil disinkronkan ke disk (CSV).\n";
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");
        return trx.hitungTotalAkhir();
    }

    void tampilkanRekapitulasiShift() const {
        cout << "\n" << string(82, '=') << "\n"
             << "   LAPORAN REKAPITULASI SHIFT KASIR & STATUS PERSISTENSI REPOSITORY\n"
             << string(82, '=') << "\n"
             << "Total Pelanggan Terlayani : " << totalPelangganTerlayani << " Orang\n"
             << "Total Omset Penjualan     : Rp " << Barang::formatNominalRupiah(totalOmsetShift) << "\n"
             << "\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):\n";
        int totalDiskonShift = 0;
        for (const auto& t : riwayatTransaksi) {
            cout << " - " << t.formatTeksCetak() << "\n";
            totalDiskonShift += t.hitungNominalDiskon();
        }
        cout << "Total Diskon Transaksi Shift   : Rp " << Barang::formatNominalRupiah(totalDiskonShift) << "\n"
             << "Potensi Diskon Unit Etalase    : Rp "
             << Barang::formatNominalRupiah(hitungTotalPotensiDiskonEtalase()) << "\n"
             << "\nSTATUS SISA STOK PADA OBJEK ETALASE (TERSIMPAN DI CSV):\n"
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
    auto barangRepo = make_unique<CsvBarangRepository>("katalog_3e10.csv");
    auto pelangganRepo = make_unique<CsvPelangganRepository>("pelanggan_3e10.csv");
    Kasir kasir("TRX261201-", move(barangRepo), move(pelangganRepo));
    kasir.jalankanShift();
    return 0;
}

// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3e10 C++
 * ============================================================================
 * 1. Mengapa Memisahkan Repository dari Entity & Controller (Separation of Concerns):
 *    - Class `Barang` dan `Pelanggan` berfokus penuh pada aturan bisnis domain
 *      (diskon kadaluarsa, kondisi kemasan, akumulasi & redeem poin).
 *    - Class `Kasir` berfokus mengatur alur transaksi konsumen.
 *    - Detail baca/tulis berkas CSV diisolasi di `CsvBarangRepository` dan
 *      `CsvPelangganRepository` agar pergantian media penyimpanan tidak
 *      merusak kode bisnis utama.
 *
 * 2. Dependency Injection (DI) & Loose Coupling pada `Kasir`:
 *    - `Kasir` menerima `unique_ptr<BarangRepository>` dan
 *      `unique_ptr<PelangganRepository>` lewat konstruktornya.
 *    - Dengan cara ini, `Kasir` mudah diuji atau diganti media penyimpanannya
 *      (misal ke SQLite) tanpa mengubah satu baris pun alur transaksi.
 *
 * 3. Rekonstruksi Polimorfis (Polymorphic Hydration) & UTF-8 Tanpa BOM:
 *    - Karena `Barang` dan `Pelanggan` adalah abstract class, `muatSemua()`
 *      membaca kolom penanda subclass (`BarangKonsumsi` vs `BarangRumahTangga`,
 *      `Member` vs `Reguler`) lalu mengalokasikan instance turunan dengan
 *      `make_unique<...>()`.
 *    - Berkas CSV dibuka dengan `ios::binary` dan ditulis tanpa BOM agar
 *      kolom pertama (`kode`/`id`) tidak tercemar `0xEF 0xBB 0xBF`.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh operasi `ifstream`/`ofstream` CSV langsung di dalam `Barang`
 *      atau `Pelanggan` (melanggar Single Responsibility Principle).
 *    - Lupa memanggil `simpanSemua(...)` setelah `prosesPelunasan()` sehingga
 *      mutasi stok & saldo poin hilang saat program ditutup.
 * ============================================================================
 */
// endregion
