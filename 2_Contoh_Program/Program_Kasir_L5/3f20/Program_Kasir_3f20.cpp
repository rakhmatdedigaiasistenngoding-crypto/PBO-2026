// region HEADER & DOKUMENTASI VERSI 3f20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f20 (C++)
 * ============================================================================
 * Nama Program  : Program_Kasir_3f20.cpp
 * Versi Program : Versi 3f20 (Robust Exception Handling: Custom Exception Hierarchy)
 *
 * Deskripsi & Evolusi dari Versi 3e20 & 3f10 ke Versi 3f20:
 * Pada Versi 3e20 dan 3f10, kita sudah memisahkan persistensi ke Repository/DAO
 * CSV serta melindungi input angka dan pembacaan berkas memakai try-catch (serta
 * cleanup deterministik setara finally via RAII). Namun pesan galat bawaan
 * bahasa tidak memahami aturan bisnis toko ritel: ketika stok kurang, barang
 * kedaluwarsa, poin kurang, atau uang bayar kurang, metode bisnis sebelumnya
 * hanya mengembalikan bool false atau 0 tanpa konteks angka yang terstruktur.
 * Pada Versi 3f20, kita membangun Hierarki Custom Exception Domain:
 * 1. Induk Hierarki:
 *    - `class KasirException : public std::runtime_error`
 * 2. 4 Subclass Konkret Pembawa Konteks Domain:
 *    - `StokTidakCukupException`       (kodeBarang, diminta, stokTersedia)
 *    - `BarangTidakLayakJualException` (kodeBarang, statusKelayakan)
 *    - `PoinTidakCukupException`       (poinDiminta, saldoTersedia)
 *    - `PembayaranKurangException`     (tagihanAkhir, uangDibayar, getKekurangan())
 * 3. Pemisahan Tanggung Jawab (Throw di Domain, Multi-Catch di `Kasir`):
 *    - `Transaksi::tambahItem(...)` melempar `BarangTidakLayakJualException` / `StokTidakCukupException`
 *    - `PelangganMember::redeemPoin(...)` melempar `PoinTidakCukupException`
 *    - `Transaksi::prosesPelunasan(int)` melempar `PembayaranKurangException`
 *    - Controller `Kasir` menangkap tiap subclass spesifik lalu mencetak format
 *      konsisten `[GALAT-<NamaException>] <pesan>`.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, DISKON 20%)
 *    - BRG15 : Sabun Mandi Batang 85 g (BarangRumahTangga, DISKON 15%)
 *    - BRG03 : Gula Pasir Kristal Putih 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - Bayangkan kamu lagi bayar QRIS di aplikasi m-banking atau pesan ojol.
 *   Kalau aplikasi cuma menampilkan "Terjadi Kesalahan Sistem", kamu pasti bingung
 *   salahnya di mana. Sebaliknya, kode error spesifik seperti "Saldo Kurang
 *   Rp 15.200" atau "Poin Belum Mencapai Minimum 1.000" bikin masalahnya langsung
 *   jelas! Itulah fungsi Custom Exception (`KasirException` dan 4 subclass-nya).
 * - Kenapa `throw` ditaruh di Domain (`Transaksi` / `PelangganMember`), sedangkan
 *   `catch` ditaruh di Controller (`Kasir`)? Biar tugasnya rapi: lapisan bisnis
 *   fokus menjaga aturan, sedangkan `Kasir` fokus menampilkan pesan galat dan
 *   meminta input ulang tanpa bikin program crash.
 *
 * Standar Penamaan Internasional (C++ Core Guidelines / Google C++ Style):
 * - Exception / Class : PascalCase dengan akhiran `Exception`
 *   (`KasirException`, `StokTidakCukupException`, `BarangTidakLayakJualException`).
 * - Method / Atribut  : camelCase (`prosesPelunasan`, `getKekurangan`).
 * - Konstanta         : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `HEADER_CSV`).
 *
 * Komparasi Singkat C++ (Acuan Dasar) vs Java:
 * - Di C++, custom exception mewarisi `std::runtime_error` (unchecked; tidak ada
 *   kewajiban kata kunci `throws` di signature fungsi) dan C++ tidak memiliki
 *   kata kunci `finally` — sebagai gantinya C++ menggunakan pola RAII
 *   (destruktor otomatis menutup berkas & menjalankan cleanup saat keluar scope).
 * - Di Java, `KasirException extends Exception` adalah *Checked Exception* yang
 *   memaksa method menulis `throws` dan pemanggil menulis `try-catch-finally`.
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
#include <stdexcept>
#include <string>
#include <vector>

using namespace std;

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region HIERARKI CUSTOM EXCEPTION DOMAIN KASIR (3f20)

/**
 * Kelas induk Exception khusus domain kasir.
 * Mewarisi `std::runtime_error` agar pesan error dapat dibaca lewat `what()`.
 */
class KasirException : public runtime_error {
public:
    explicit KasirException(const string& pesan)
        : runtime_error(pesan) {}
};

/**
 * Dilempar saat kuantitas belanja melebihi sisa stok produk yang tersedia.
 */
class StokTidakCukupException : public KasirException {
private:
    string kodeBarang;
    int diminta;
    int stokTersedia;

public:
    StokTidakCukupException(const string& kodeBarang, int diminta, int stokTersedia, const string& pesan)
        : KasirException(pesan),
          kodeBarang(kodeBarang),
          diminta(diminta),
          stokTersedia(stokTersedia) {}

    string getKodeBarang() const { return kodeBarang; }
    int getDiminta() const { return diminta; }
    int getStokTersedia() const { return stokTersedia; }
};

/**
 * Dilempar saat produk yang hendak dimasukkan ke keranjang sudah kedaluwarsa,
 * kemasan rusak berat, atau stok nol sehingga dilarang dijual.
 */
class BarangTidakLayakJualException : public KasirException {
private:
    string kodeBarang;
    string statusKelayakan;

public:
    BarangTidakLayakJualException(const string& kodeBarang, const string& statusKelayakan, const string& pesan)
        : KasirException(pesan),
          kodeBarang(kodeBarang),
          statusKelayakan(statusKelayakan) {}

    string getKodeBarang() const { return kodeBarang; }
    string getStatusKelayakan() const { return statusKelayakan; }
};

/**
 * Dilempar saat member mencoba menukar poin di bawah batas minimal atau
 * melebihi saldo poin aktif miliknya.
 */
class PoinTidakCukupException : public KasirException {
private:
    int poinDiminta;
    int saldoTersedia;

public:
    PoinTidakCukupException(int poinDiminta, int saldoTersedia, const string& pesan)
        : KasirException(pesan),
          poinDiminta(poinDiminta),
          saldoTersedia(saldoTersedia) {}

    int getPoinDiminta() const { return poinDiminta; }
    int getSaldoTersedia() const { return saldoTersedia; }
};

/**
 * Dilempar saat uang tunai pembayaran kurang dari total tagihan akhir faktur.
 */
class PembayaranKurangException : public KasirException {
private:
    int tagihanAkhir;
    int uangDibayar;

public:
    PembayaranKurangException(int tagihanAkhir, int uangDibayar, const string& pesan)
        : KasirException(pesan),
          tagihanAkhir(tagihanAkhir),
          uangDibayar(uangDibayar) {}

    int getTagihanAkhir() const { return tagihanAkhir; }
    int getUangDibayar() const { return uangDibayar; }

    int getKekurangan() const {
        return max(0, tagihanAkhir - uangDibayar);
    }
};

// endregion

// region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)

// Forward declaration agar StrategiPromo dapat mereferensikan ItemBelanja.
class ItemBelanja;

class Diskonable {
public:
    virtual ~Diskonable() = default;
    virtual int hitungNominalDiskon() const = 0;
    virtual int hitungHargaSetelahDiskon() const = 0;
    virtual string getLabelDiskon() const = 0;
};

class Cetakable {
public:
    virtual ~Cetakable() = default;
    virtual string formatTeksCetak() const = 0;
    virtual void cetakKeKonsol() const = 0;
};

class StrategiPromo {
public:
    virtual ~StrategiPromo() = default;
    virtual string getNamaPromo() const = 0;
    virtual string getDeskripsiPromo() const = 0;
    virtual int hitungPotonganPromo(const vector<ItemBelanja>& daftarItem, int totalTagihan) const = 0;
};

// endregion

// region HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE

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

    virtual bool isLayakJual() const = 0;
    virtual int hitungHargaJual() const = 0;
    virtual string getLabelStatusJual() const = 0;
    virtual string getJenisSubclass() const = 0;
    virtual string getInfoKhusus() const = 0;
    virtual string getNilaiInfoKhususCsv() const = 0;

    int hitungNominalDiskon() const override {
        return max(0, harga - hitungHargaJual());
    }

    int hitungHargaSetelahDiskon() const override {
        return hitungHargaJual();
    }

    string getLabelDiskon() const override {
        return getLabelStatusJual();
    }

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

    string getNilaiInfoKhususCsv() const override {
        return tanggalKadaluarsa;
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

    string getNilaiInfoKhususCsv() const override {
        return kondisiKemasan;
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

    /**
     * Menukar poin member dengan potongan Rupiah (1 poin = Rp 1).
     * Melempar PoinTidakCukupException jika jumlah di bawah minimal atau melebihi saldo.
     */
    int redeemPoin(int jumlahPoin) {
        if (jumlahPoin < MIN_REDEEM_POIN) {
            throw PoinTidakCukupException(
                    jumlahPoin,
                    poin,
                    "Penukaran minimal " + Barang::formatNominalRupiah(MIN_REDEEM_POIN)
                            + " poin (diminta: " + Barang::formatNominalRupiah(jumlahPoin)
                            + " poin, saldo Anda: " + Barang::formatNominalRupiah(poin) + " poin).");
        }
        if (jumlahPoin > poin) {
            throw PoinTidakCukupException(
                    jumlahPoin,
                    poin,
                    "Saldo poin tidak mencukupi (diminta: " + Barang::formatNominalRupiah(jumlahPoin)
                            + " poin, saldo Anda: " + Barang::formatNominalRupiah(poin) + " poin).");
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

// region UTILITAS CSV & ITEMBELANJA + STRATEGI PROMO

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

    inline string bersihkanTeksCsv(const string& teks) {
        string hasil = teks;
        replace(hasil.begin(), hasil.end(), ';', ',');
        return trim(hasil);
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
        } catch (const exception&) {
            return false;
        }
    }

    inline int parseIntAman(const string& teks, int nilaiBawaan) {
        int val = 0;
        return parseIntStrict(teks, val) ? val : nilaiBawaan;
    }
}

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
    string getNamaPromo() const override { return "Tanpa Promo"; }
    string getDeskripsiPromo() const override { return "Harga normal setelah diskon kondisi produk"; }
    int hitungPotonganPromo(const vector<ItemBelanja>& /*daftarItem*/, int /*totalTagihan*/) const override {
        return 0;
    }
};

class PromoJumatBerkah : public StrategiPromo {
public:
    string getNamaPromo() const override { return "Promo Jumat Berkah"; }
    string getDeskripsiPromo() const override { return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)"; }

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
    string getNamaPromo() const override { return "Promo Hari Raya"; }
    string getDeskripsiPromo() const override { return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)"; }

    int hitungPotonganPromo(const vector<ItemBelanja>& /*daftarItem*/, int totalTagihan) const override {
        if (totalTagihan >= 75000) {
            return min(totalTagihan, 10000);
        }
        return 0;
    }
};

class PromoBundling : public StrategiPromo {
public:
    string getNamaPromo() const override { return "Promo Bundling"; }
    string getDeskripsiPromo() const override { return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama"; }

    int hitungPotonganPromo(const vector<ItemBelanja>& daftarItem, int totalTagihan) const override {
        if (totalTagihan <= 0) {
            return 0;
        }
        // Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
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

// region ENTITAS TRANSAKSI (MULTIPLE INTERFACES + CUSTOM EXCEPTIONS)

class Transaksi : public Diskonable, public Cetakable {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3f20";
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
    static inline const string WAKTU_TRANSAKSI_DEFAULT = "01/12/2026 11:00 WIB";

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
    const vector<ItemBelanja>& getDaftarItem() const { return daftarItem; }
    const StrategiPromo* getStrategiPromo() const { return strategiPromo; }
    int getPotonganPromo() const { return potonganPromo; }
    int getPoinDitukar() const { return poinDitukar; }
    int getPotonganPoin() const { return potonganPoin; }
    int getUangBayar() const { return uangBayar; }
    int getPoinDidapat() const { return poinDidapat; }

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

    /**
     * Menambahkan produk ke keranjang sambil menegakkan aturan bisnis melalui
     * Custom Exception (`BarangTidakLayakJualException` & `StokTidakCukupException`).
     */
    bool tambahItem(Barang* barang, int kuantitas) {
        if (barang == nullptr || kuantitas <= 0) {
            return false;
        }
        if (!barang->isLayakJual()) {
            throw BarangTidakLayakJualException(
                    barang->getKode(),
                    barang->getLabelStatusJual(),
                    "Produk [" + barang->getKode() + " - " + barang->getNama()
                            + "] berstatus " + barang->getLabelStatusJual() + " dan dilarang dijual!");
        }
        int totalQtyBarangIni = kuantitas + hitungQtyDiKeranjang(barang);
        if (!barang->isStokCukup(totalQtyBarangIni)) {
            throw StokTidakCukupException(
                    barang->getKode(),
                    totalQtyBarangIni,
                    barang->getStok(),
                    "Stok [" + barang->getKode() + " - " + barang->getNama()
                            + "] tidak mencukupi (diminta: " + to_string(totalQtyBarangIni)
                            + ", stok tersedia: " + to_string(barang->getStok()) + ").");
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
        if (jumlahPoin == 0) {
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

    /**
     * Memvalidasi kecukupan pembayaran sebelum memotong stok dan menambah poin.
     * Melempar PembayaranKurangException jika uang dibayar lebih kecil dari tagihan akhir.
     */
    void prosesPelunasan(int uangDibayar) {
        if (daftarItem.empty()) {
            return;
        }
        int totalAkhir = hitungTotalAkhir();
        if (uangDibayar < totalAkhir) {
            int kekurangan = totalAkhir - uangDibayar;
            throw PembayaranKurangException(
                    totalAkhir,
                    uangDibayar,
                    "Uang dibayar Rp " + Barang::formatNominalRupiah(uangDibayar)
                            + " kurang Rp " + Barang::formatNominalRupiah(kekurangan)
                            + " dari tagihan Rp " + Barang::formatNominalRupiah(totalAkhir) + "!");
        }
        uangBayar = uangDibayar;
        for (const auto& item : daftarItem) {
            if (item.getBarang() != nullptr) {
                item.getBarang()->kurangiStok(item.getKuantitas());
            }
        }
        if (pelanggan != nullptr) {
            poinDidapat = pelanggan->prosesPoinBelanja(totalAkhir);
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
             << "Waktu Transaksi       : " << WAKTU_TRANSAKSI_DEFAULT << "\n";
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
               << "Waktu Transaksi       : " << WAKTU_TRANSAKSI_DEFAULT << "\n"
               << "Kasir / Engine        : PBO " << VERSI_PROGRAM
               << " (Custom Exception Hierarchy: KasirException)\n"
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

// endregion

// region LAPISAN PERSISTENCE: REPOSITORY MASTER & DAO RIWAYAT (TRY-CATCH + RAII FINALLY)

class BarangRepository {
public:
    virtual ~BarangRepository() = default;
    virtual vector<unique_ptr<Barang>> muatSemua() = 0;
    virtual void simpanSemua(const vector<unique_ptr<Barang>>& daftarBarang) = 0;
};

class PelangganRepository {
public:
    virtual ~PelangganRepository() = default;
    virtual vector<unique_ptr<Pelanggan>> muatSemua() = 0;
    virtual void simpanSemua(const vector<unique_ptr<Pelanggan>>& daftarPelanggan) = 0;
};

class TransaksiDao {
public:
    virtual ~TransaksiDao() = default;
    virtual void simpanTransaksi(const Transaksi& trx) = 0;
    virtual int hitungJumlahTransaksiTersimpan() const = 0;
    virtual vector<string> muatRingkasanRiwayat() const = 0;
};

/**
 * Penjaga RAII sebagai padanan idiomatik blok `finally` di Java/JS/Python:
 * C++ tidak memiliki keyword `finally`, sehingga destruktor menjamin aliran
 * pembaca file ditutup dan pesan `[FINALLY]` selalu tercetak saat keluar scope.
 */
struct PenutupPembacaCatalogGuard {
    ifstream& pembaca;
    const string& pathCsv;
    bool cetakPesan;

    ~PenutupPembacaCatalogGuard() {
        if (pembaca.is_open()) {
            pembaca.close();
        }
        if (cetakPesan) {
            cout << "[FINALLY] Aliran pembaca katalog '" << pathCsv << "' ditutup aman.\n";
        }
    }
};

class CsvBarangRepository : public BarangRepository {
private:
    static constexpr char PEMISAH_CSV = ';';
    static inline const string HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";

    string pathCsv;

    static vector<unique_ptr<Barang>> buatSeedAwal() {
        vector<unique_ptr<Barang>> seed;
        seed.push_back(make_unique<BarangKonsumsi>(
                "BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "05-12-2026"));
        seed.push_back(make_unique<BarangRumahTangga>(
                "BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"));
        seed.push_back(make_unique<BarangKonsumsi>(
                "BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "18-11-2027"));
        seed.push_back(make_unique<BarangKonsumsi>(
                "BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"));
        return seed;
    }

public:
    explicit CsvBarangRepository(const string& pathCsv = "katalog_3f20.csv") {
        string bersih = CsvUtil::trim(pathCsv);
        this->pathCsv = bersih.empty() ? "katalog_3f20.csv" : bersih;
    }

    vector<unique_ptr<Barang>> muatSemua() override {
        ifstream cek(pathCsv, ios::binary | ios::ate);
        if (!cek.is_open() || cek.tellg() == 0) {
            if (cek.is_open()) {
                cek.close();
            }
            vector<unique_ptr<Barang>> seed = buatSeedAwal();
            simpanSemua(seed);
            cout << "[RECOVERY] Berkas '" << pathCsv << "' belum ada; seed 4 produk baseline dibuat.\n";
            cout << "[FINALLY] Sumber daya pembaca katalog '" << pathCsv << "' ditutup dengan aman.\n";
            return seed;
        }
        cek.close();

        vector<unique_ptr<Barang>> hasil;
        ifstream pembaca;
        try {
            pembaca.open(pathCsv, ios::binary);
            if (!pembaca.is_open()) {
                throw ios_base::failure("berkas tidak dapat dibuka");
            }
            // RAII guard menjamin cleanup & log [FINALLY] dieksekusi saat keluar scope.
            PenutupPembacaCatalogGuard guard{pembaca, pathCsv, true};

            string baris;
            bool barisPertama = true;
            int nomorBaris = 0;
            while (getline(pembaca, baris)) {
                nomorBaris++;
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
                    cout << "[CSV-WARN] Baris #" << nomorBaris
                         << " pada '" << pathCsv << "' dilewati (kolom kurang dari 7): " << bersih << "\n";
                    continue;
                }
                string kode = CsvUtil::trim(kolom[0]);
                string nama = CsvUtil::trim(kolom[1]);
                string kategori = CsvUtil::trim(kolom[2]);
                int harga = 0;
                int stok = 0;
                if (!CsvUtil::parseIntStrict(kolom[3], harga) || !CsvUtil::parseIntStrict(kolom[4], stok)) {
                    cout << "[CSV-WARN] Baris #" << nomorBaris
                         << " pada '" << pathCsv << "' dilewati (angka harga/stok tidak valid): " << bersih << "\n";
                    continue;
                }
                string jenisSubclass = CsvUtil::trim(kolom[5]);
                string infoKhusus = CsvUtil::trim(kolom[6]);

                if (CsvUtil::equalsIgnoreCase(jenisSubclass, "BarangRumahTangga")
                        || CsvUtil::equalsIgnoreCase(jenisSubclass, "RUMAH_TANGGA")) {
                    hasil.push_back(make_unique<BarangRumahTangga>(kode, nama, kategori, harga, stok, infoKhusus));
                } else {
                    hasil.push_back(make_unique<BarangKonsumsi>(kode, nama, kategori, harga, stok, infoKhusus));
                }
            }
        } catch (const exception& e) {
            cout << "[RECOVERY] Gagal membaca '" << pathCsv << "' (" << e.what()
                 << "); memuat seed awal.\n";
            return buatSeedAwal();
        }

        if (hasil.empty()) {
            vector<unique_ptr<Barang>> seed = buatSeedAwal();
            simpanSemua(seed);
            cout << "[RECOVERY] Tidak ada baris valid di '" << pathCsv << "'; seed awal dipulihkan.\n";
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
            penulis << CsvUtil::bersihkanTeksCsv(b->getKode()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(b->getNama()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(b->getKategori()) << PEMISAH_CSV
                    << b->getHarga() << PEMISAH_CSV
                    << b->getStok() << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(b->getJenisSubclass()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(b->getNilaiInfoKhususCsv()) << "\n";
        }
    }
};

class CsvPelangganRepository : public PelangganRepository {
private:
    static constexpr char PEMISAH_CSV = ';';
    static inline const string HEADER_CSV = "id;nama;tipe;no_member;poin";

    string pathCsv;

    static vector<unique_ptr<Pelanggan>> buatSeedAwal() {
        vector<unique_ptr<Pelanggan>> seed;
        seed.push_back(make_unique<PelangganReguler>("PLG-01", "Ibu Sari"));
        seed.push_back(make_unique<PelangganMember>("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        seed.push_back(make_unique<PelangganMember>("PLG-03", "Mba Rina", "MBR-2026-02", 0));
        return seed;
    }

public:
    explicit CsvPelangganRepository(const string& pathCsv = "pelanggan_3f20.csv") {
        string bersih = CsvUtil::trim(pathCsv);
        this->pathCsv = bersih.empty() ? "pelanggan_3f20.csv" : bersih;
    }

    vector<unique_ptr<Pelanggan>> muatSemua() override {
        ifstream cek(pathCsv, ios::binary | ios::ate);
        if (!cek.is_open() || cek.tellg() == 0) {
            if (cek.is_open()) {
                cek.close();
            }
            vector<unique_ptr<Pelanggan>> seed = buatSeedAwal();
            simpanSemua(seed);
            cout << "[RECOVERY] Berkas '" << pathCsv << "' belum ada; seed 3 pelanggan dibuat.\n";
            return seed;
        }
        cek.close();

        vector<unique_ptr<Pelanggan>> hasil;
        ifstream pembaca;
        try {
            pembaca.open(pathCsv, ios::binary);
            if (!pembaca.is_open()) {
                throw ios_base::failure("berkas pelanggan tidak dapat dibuka");
            }
            PenutupPembacaCatalogGuard guard{pembaca, pathCsv, false};

            string baris;
            bool barisPertama = true;
            int nomorBaris = 0;
            while (getline(pembaca, baris)) {
                nomorBaris++;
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
                    cout << "[CSV-WARN] Baris #" << nomorBaris
                         << " pada '" << pathCsv << "' dilewati (kolom kurang dari 5).\n";
                    continue;
                }
                string id = CsvUtil::trim(kolom[0]);
                string nama = CsvUtil::trim(kolom[1]);
                string tipe = CsvUtil::trim(kolom[2]);
                string noMember = CsvUtil::trim(kolom[3]);
                int poin = 0;
                if (!CsvUtil::parseIntStrict(kolom[4], poin)) {
                    cout << "[CSV-WARN] Baris #" << nomorBaris
                         << " pada '" << pathCsv << "' memiliki poin tidak valid; diset 0.\n";
                    poin = 0;
                }

                if (CsvUtil::equalsIgnoreCase(tipe, "Member")) {
                    hasil.push_back(make_unique<PelangganMember>(id, nama, noMember, poin));
                } else {
                    hasil.push_back(make_unique<PelangganReguler>(id, nama));
                }
            }
        } catch (const exception&) {
            cout << "[RECOVERY] Gagal membaca '" << pathCsv << "', memuat seed awal.\n";
            return buatSeedAwal();
        }

        if (hasil.empty()) {
            vector<unique_ptr<Pelanggan>> seed = buatSeedAwal();
            simpanSemua(seed);
            cout << "[RECOVERY] Tidak ada data pelanggan valid; seed awal dipulihkan.\n";
            return seed;
        }
        return hasil;
    }

    void simpanSemua(const vector<unique_ptr<Pelanggan>>& daftarPelanggan) override {
        ofstream penulis(pathCsv, ios::binary);
        if (!penulis.is_open()) {
            cout << "[PERINGATAN] Gagal menyimpan data pelanggan ke '" << pathCsv << "'.\n";
            return;
        }
        penulis << HEADER_CSV << "\n";
        for (const auto& p : daftarPelanggan) {
            if (p == nullptr) {
                continue;
            }
            string noMember = "-";
            int poin = 0;
            if (const auto* member = dynamic_cast<const PelangganMember*>(p.get())) {
                noMember = member->getNoMember();
                poin = member->getPoin();
            }
            penulis << CsvUtil::bersihkanTeksCsv(p->getIdPelanggan()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(p->getNamaPelanggan()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(p->getJenisPelanggan()) << PEMISAH_CSV
                    << CsvUtil::bersihkanTeksCsv(noMember) << PEMISAH_CSV
                    << poin << "\n";
        }
    }
};

class CsvTransaksiDao : public TransaksiDao {
private:
    static inline const string HEADER_RIWAYAT_CSV =
            "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;"
            "potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat";
    static inline const string HEADER_DETAIL_CSV =
            "no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal";

    string pathHeaderCsv;
    string pathDetailCsv;

    static bool perluTulisHeader(const string& pathBerkas) {
        ifstream cek(pathBerkas, ios::binary | ios::ate);
        return !cek.is_open() || cek.tellg() == 0;
    }

public:
    CsvTransaksiDao(const string& pathHeaderCsv = "riwayat_transaksi_3f20.csv",
                    const string& pathDetailCsv = "detail_item_3f20.csv") {
        string bersihHdr = CsvUtil::trim(pathHeaderCsv);
        string bersihDet = CsvUtil::trim(pathDetailCsv);
        this->pathHeaderCsv = bersihHdr.empty() ? "riwayat_transaksi_3f20.csv" : bersihHdr;
        this->pathDetailCsv = bersihDet.empty() ? "detail_item_3f20.csv" : bersihDet;
    }

    void simpanTransaksi(const Transaksi& trx) override {
        bool headerBaru = perluTulisHeader(pathHeaderCsv);
        bool detailBaru = perluTulisHeader(pathDetailCsv);

        ofstream penulisHdr(pathHeaderCsv, ios::binary | ios::app);
        if (!penulisHdr.is_open()) {
            cout << "[PERINGATAN] Gagal menulis header transaksi ke '" << pathHeaderCsv << "'.\n";
            return;
        }
        if (headerBaru) {
            penulisHdr << HEADER_RIWAYAT_CSV << "\n";
        }
        const Pelanggan* p = trx.getPelanggan();
        string idPelanggan = (p != nullptr) ? p->getIdPelanggan() : "-";
        string namaPelanggan = (p != nullptr) ? p->getNamaPelanggan() : "-";
        string namaPromo = (trx.getStrategiPromo() != nullptr)
                ? trx.getStrategiPromo()->getNamaPromo()
                : "Tanpa Promo";

        penulisHdr << CsvUtil::bersihkanTeksCsv(trx.getNoTransaksi()) << ";"
                   << CsvUtil::bersihkanTeksCsv(Transaksi::WAKTU_TRANSAKSI_DEFAULT) << ";"
                   << CsvUtil::bersihkanTeksCsv(idPelanggan) << ";"
                   << CsvUtil::bersihkanTeksCsv(namaPelanggan) << ";"
                   << trx.hitungTotalTagihan() << ";"
                   << CsvUtil::bersihkanTeksCsv(namaPromo) << ";"
                   << trx.getPotonganPromo() << ";"
                   << trx.getPoinDitukar() << ";"
                   << trx.getPotonganPoin() << ";"
                   << trx.hitungTotalAkhir() << ";"
                   << trx.getUangBayar() << ";"
                   << trx.hitungKembalian() << ";"
                   << trx.getPoinDidapat() << "\n";
        penulisHdr.close();

        ofstream penulisDet(pathDetailCsv, ios::binary | ios::app);
        if (!penulisDet.is_open()) {
            cout << "[PERINGATAN] Gagal menulis detail item ke '" << pathDetailCsv << "'.\n";
            return;
        }
        if (detailBaru) {
            penulisDet << HEADER_DETAIL_CSV << "\n";
        }
        int jumlahBarisDetail = 0;
        for (const auto& item : trx.getDaftarItem()) {
            Barang* b = item.getBarang();
            if (b == nullptr) {
                continue;
            }
            penulisDet << CsvUtil::bersihkanTeksCsv(trx.getNoTransaksi()) << ";"
                       << CsvUtil::bersihkanTeksCsv(b->getKode()) << ";"
                       << CsvUtil::bersihkanTeksCsv(b->getNama()) << ";"
                       << item.getKuantitas() << ";"
                       << b->hitungHargaJual() << ";"
                       << item.hitungSubtotal() << "\n";
            jumlahBarisDetail++;
        }
        penulisDet.close();

        cout << "[DAO] Transaksi " << trx.getNoTransaksi()
             << " (" << jumlahBarisDetail << " baris detail) disimpan ke "
             << pathHeaderCsv << " & " << pathDetailCsv << ".\n";
    }

    int hitungJumlahTransaksiTersimpan() const override {
        ifstream pembaca(pathHeaderCsv, ios::binary);
        if (!pembaca.is_open()) {
            return 0;
        }
        int jumlah = 0;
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
            if (bersih.empty() || CsvUtil::startsWithIgnoreCase(bersih, "no_transaksi;")) {
                continue;
            }
            jumlah++;
        }
        return jumlah;
    }

    vector<string> muatRingkasanRiwayat() const override {
        vector<string> ringkasan;
        ifstream pembaca(pathHeaderCsv, ios::binary);
        if (!pembaca.is_open()) {
            return ringkasan;
        }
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
            if (bersih.empty() || CsvUtil::startsWithIgnoreCase(bersih, "no_transaksi;")) {
                continue;
            }
            vector<string> kolom = CsvUtil::split(bersih, ';');
            if (kolom.size() < 13) {
                continue;
            }
            string noTrx = CsvUtil::trim(kolom[0]);
            string waktu = CsvUtil::trim(kolom[1]);
            string idPlg = CsvUtil::trim(kolom[2]);
            string namaPlg = CsvUtil::trim(kolom[3]);
            string namaPromo = CsvUtil::trim(kolom[5]);
            int potPromo = CsvUtil::parseIntAman(kolom[6], 0);
            int poinTukar = CsvUtil::parseIntAman(kolom[7], 0);
            int totalAkhir = CsvUtil::parseIntAman(kolom[9], 0);
            int poinDapat = CsvUtil::parseIntAman(kolom[12], 0);

            ringkasan.push_back("[" + noTrx + " | " + waktu + "] " + namaPlg + " (" + idPlg + ")"
                    + " | Akhir: Rp " + Barang::formatNominalRupiah(totalAkhir)
                    + " | Promo: " + namaPromo + " (-Rp " + Barang::formatNominalRupiah(potPromo) + ")"
                    + " | Redeem: " + to_string(poinTukar) + " pt | Poin: +" + to_string(poinDapat));
        }
        return ringkasan;
    }
};

// endregion

// region KASIR CONTROLLER (MULTI-CATCH CUSTOM EXCEPTION + REPOSITORY + DAO)

class Kasir {
private:
    static inline const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static inline const string VERSI_PROGRAM   = "Versi 3f20";
    static inline const string namaMahasiswa   = "Budi Santoso";
    static inline const string npmMahasiswa    = "22081010099";
    static inline const string kelasMahasiswa  = "IF-26-PBO";

    static const int INPUT_VALID   = 1;
    static const int INPUT_INVALID = 0;
    static const int INPUT_EOF     = -1;

    string prefixTransaksi;
    unique_ptr<BarangRepository> barangRepo;
    unique_ptr<PelangganRepository> pelangganRepo;
    unique_ptr<TransaksiDao> transaksiDao;
    vector<unique_ptr<Barang>> etalase;
    vector<unique_ptr<Pelanggan>> daftarPelanggan;
    vector<unique_ptr<StrategiPromo>> daftarPromo;
    vector<Transaksi> riwayatTransaksi;
    int totalPelangganTerlayani;
    int totalOmsetShift;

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

    /**
     * Membaca bilangan bulat menggunakan try-catch parsing agar input huruf
     * atau simbol tidak menyebabkan crash (fondasi dari Versi 3f10).
     */
    int bacaBilanganBulat(int& hasil) {
        string token;
        if (!(cin >> token)) {
            return INPUT_EOF;
        }
        int parsed = 0;
        if (CsvUtil::parseIntStrict(token, parsed)) {
            hasil = parsed;
            return INPUT_VALID;
        }
        cin.ignore(numeric_limits<streamsize>::max(), '\n');
        return INPUT_INVALID;
    }

    bool bacaTokenTeks(string& hasil) {
        return static_cast<bool>(cin >> hasil);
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

    /**
     * Menangkap Custom Exception secara spesifik dari `Transaksi::tambahItem`.
     */
    bool tambahKeTransaksiDenganGuard(Transaksi& trx, Barang* target, int qty, const string& prefixOk) {
        try {
            if (trx.tambahItem(target, qty)) {
                cout << "[OK] " << prefixOk << qty << " unit [" << target->getNama()
                     << "] @ Rp " << Barang::formatNominalRupiah(target->hitungHargaJual())
                     << " berhasil dimasukkan ke keranjang belanja.\n";
                return true;
            }
            return false;
        } catch (const BarangTidakLayakJualException& e) {
            cout << "[GALAT-BarangTidakLayakJualException] " << e.what() << "\n";
            return false;
        } catch (const StokTidakCukupException& e) {
            cout << "[GALAT-StokTidakCukupException] " << e.what() << "\n";
            return false;
        }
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
        cout << "Masukkan Kode SKU Barang (misal BRG06): ";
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
            tambahKeTransaksiDenganGuard(trx, target, 1, "(Scan SKU " + target->getKode() + ") ");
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
            if (jmlPoin > trx.hitungTotalSetelahPromo()) {
                cout << "[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
                     << Barang::formatNominalRupiah(trx.hitungTotalSetelahPromo()) << "!\n";
                continue;
            }
            try {
                int potongan = trx.terapkanRedeemPoin(jmlPoin);
                cout << "[OK] Berhasil menukar " << Barang::formatNominalRupiah(jmlPoin)
                     << " poin (-Rp " << Barang::formatNominalRupiah(potongan)
                     << "). Total tagihan akhir: Rp " << Barang::formatNominalRupiah(trx.hitungTotalAkhir()) << "\n";
                return true;
            } catch (const PoinTidakCukupException& e) {
                cout << "[GALAT-PoinTidakCukupException] " << e.what() << "\n";
            }
        }
    }

public:
    Kasir(const string& prefixTransaksi,
          unique_ptr<BarangRepository> barangRepo,
          unique_ptr<PelangganRepository> pelangganRepo,
          unique_ptr<TransaksiDao> transaksiDao)
        : prefixTransaksi(prefixTransaksi),
          barangRepo(barangRepo ? move(barangRepo) : make_unique<CsvBarangRepository>()),
          pelangganRepo(pelangganRepo ? move(pelangganRepo) : make_unique<CsvPelangganRepository>()),
          transaksiDao(transaksiDao ? move(transaksiDao) : make_unique<CsvTransaksiDao>()),
          totalPelangganTerlayani(0),
          totalOmsetShift(0) {
        inisialisasi();
    }

    void cetakDokumenCetakable(const Cetakable* objekCetak) const {
        if (objekCetak != nullptr) {
            objekCetak->cetakKeKonsol();
        }
    }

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
        int jmlTersimpan = transaksiDao->hitungJumlahTransaksiTersimpan();
        cout << string(82, '=') << "\n"
             << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f20)\n"
             << "       PBO ENGINE: CUSTOM EXCEPTION HIERARCHY (KASIREXCEPTION & SUBCLASS)\n"
             << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n"
             << string(82, '=') << "\n"
             << "Identitas Pengembang : " << NAMA_PENGEMBANG << "\n"
             << string(82, '-') << "\n"
             << "Identitas Mahasiswa  :\n"
             << "Nama          : " << namaMahasiswa << "\n"
             << "NPM           : " << npmMahasiswa << "\n"
             << "Kelas         : " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(82, '-') << "\n"
             << "[DAO INIT] Jumlah transaksi tersimpan di disk: " << jmlTersimpan
             << " | Nomor nota berikutnya: " << buatNomorTransaksi(jmlTersimpan + 1) << "\n";
    }

    void tampilkanFooterProgram() const {
        cout << string(82, '=') << "\n"
             << "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n"
             << "         Program Kasir 3f20 Selesai Dieksekusi dengan Bersih & Tertib.\n"
             << "Pengembang : " << NAMA_PENGEMBANG << "\n"
             << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa
             << " | Kelas: " << kelasMahasiswa << "\n"
             << "Versi Program : " << VERSI_PROGRAM << "\n"
             << string(82, '=') << "\n";
    }

    void tampilkanDetailKatalog() const {
        cout << "\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:\n"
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
        cout << "\nDAFTAR PELANGGAN TERDAFTAR:\n"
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
        string kodeNota = buatNomorTransaksi(noUrutTransaksi);
        cout << "\n>>> MEMULAI TRANSAKSI KONSUMEN #" << noUrutTransaksi
             << " [" << kodeNota << "] <<<\n";
        Pelanggan* pelangganDipilih = pilihPelanggan();
        if (pelangganDipilih == nullptr) {
            return 0;
        }
        cout << "[INFO] Melayani: " << pelangganDipilih->formatTeksCetak() << "\n";

        Transaksi trx(kodeNota, pelangganDipilih);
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
                tambahKeTransaksiDenganGuard(trx, target, 1, "");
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
            try {
                trx.prosesPelunasan(bayar);
                break;
            } catch (const PembayaranKurangException& e) {
                cout << "[GALAT-PembayaranKurangException] " << e.what() << "\n";
            }
        }

        riwayatTransaksi.push_back(trx);
        cetakDokumenCetakable(&trx);
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");

        // Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
        barangRepo->simpanSemua(etalase);
        pelangganRepo->simpanSemua(daftarPelanggan);
        transaksiDao->simpanTransaksi(trx);

        return trx.hitungTotalAkhir();
    }

    void tampilkanRekapitulasiShift() const {
        cout << "\n" << string(82, '=') << "\n"
             << "   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO RIWAYAT TRANSAKSI\n"
             << string(82, '=') << "\n"
             << "Total Pelanggan Terlayani : " << totalPelangganTerlayani << " Orang\n"
             << "Total Omset Penjualan     : Rp " << Barang::formatNominalRupiah(totalOmsetShift) << "\n"
             << "\nRINGKASAN TRANSAKSI SHIFT AKTIF:\n";
        int totalDiskonShift = 0;
        for (const auto& t : riwayatTransaksi) {
            cout << " - " << t.formatTeksCetak() << "\n";
            totalDiskonShift += t.hitungNominalDiskon();
        }
        cout << "Total Diskon Transaksi Shift   : Rp " << Barang::formatNominalRupiah(totalDiskonShift) << "\n"
             << "Potensi Diskon Unit Etalase    : Rp "
             << Barang::formatNominalRupiah(hitungTotalPotensiDiskonEtalase()) << "\n";

        vector<string> historiTersimpan = transaksiDao->muatRingkasanRiwayat();
        cout << "\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO (" << historiTersimpan.size() << " Faktur):\n";
        for (const auto& barisRiwayat : historiTersimpan) {
            cout << " * " << barisRiwayat << "\n";
        }

        cout << "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n"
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
            int noUrutBerikutnya = transaksiDao->hitungJumlahTransaksiTersimpan() + 1;
            totalPelangganTerlayani++;
            totalOmsetShift += prosesSatuPelanggan(noUrutBerikutnya);
        } while (konfirmasiLanjutSesi());
        tampilkanRekapitulasiShift();
        tampilkanFooterProgram();
    }
};

int main() {
    auto barangRepo = make_unique<CsvBarangRepository>("katalog_3f20.csv");
    auto pelangganRepo = make_unique<CsvPelangganRepository>("pelanggan_3f20.csv");
    auto transaksiDao = make_unique<CsvTransaksiDao>("riwayat_transaksi_3f20.csv", "detail_item_3f20.csv");
    Kasir kasir("TRX261201-", move(barangRepo), move(pelangganRepo), move(transaksiDao));
    kasir.jalankanShift();
    return 0;
}

// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3f20 C++
 * ============================================================================
 * 1. Hierarki Custom Exception Domain (`KasirException` & 4 Subclass):
 *    - Mewarisi `std::runtime_error` agar terintegrasi dengan ekosistem standar
 *      C++ (`catch (const std::exception& e)` dan `e.what()`).
 *    - Setiap subclass membawa konteks numerik bisnis (`getDiminta()`,
 *      `getStokTersedia()`, `getStatusKelayakan()`, `getKekurangan()`).
 *
 * 2. Pemisahan Tanggung Jawab (Throw di Model, Catch di Controller):
 *    - `Transaksi::tambahItem`, `PelangganMember::redeemPoin`, dan
 *      `Transaksi::prosesPelunasan` hanya melempar exception saat aturan gagal.
 *    - `Kasir` menangkap tiap exception lewat referensi konstan (`catch (const ...& e)`)
 *      untuk mencegah *object slicing* dan mencetak `[GALAT-<NamaException>]`.
 *
 * 3. Padanan `finally` di C++ (Pola RAII):
 *    - C++ tidak memiliki kata kunci `finally`; sebagai gantinya `PenutupPembacaCatalogGuard`
 *      memastikan berkas CSV ditutup dan `[FINALLY]` selalu tercetak saat keluar scope.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menangkap exception berdasarkan nilai (`catch (KasirException e)`) alih-alih
 *      referensi (`catch (const ...& e)`), yang menyebabkan *object slicing*.
 *    - Menaruh `catch (const KasirException&)` SEBELUM subclass spesifiknya,
 *      sehingga blok subclass tidak pernah tersentuh.
 * ============================================================================
 */
// endregion
