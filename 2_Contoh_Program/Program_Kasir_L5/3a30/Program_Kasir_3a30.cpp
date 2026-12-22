/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.cpp
 * Versi Program : Versi 3a30 (Class Kasir / Controller & Pure OOP Orchestration)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, kita sudah memodelkan 3 class domain inti ('Barang',
 * 'ItemBelanja', dan 'Transaksi'), tetapi seluruh alur pelayanan kasir
 * (inisialisasi katalog, loop keranjang, input defensif, penomoran nota,
 * format Rupiah, dan rekapitulasi shift) masih berupa fungsi bebas prosedural
 * di luar class, dan variabel status shift masih hidup lokal di main().
 *
 * Pada Versi 3a30 ini, arsitektur berevolusi ke PURE OOP ORCHESTRATION:
 * 1. Penambahan Class Pengendali ('Class Kasir' / Controller):
 *    Seluruh fungsi prosedural luar pada 3a20 dihapus total dan dipindahkan ke
 *    dalam 'Class Kasir' sebagai method resmi milik objek mesin kasir.
 *    Tidak ada lagi satu pun fungsi bebas atau variabel global di luar 4 class!
 * 2. Pemisahan Visibilitas Method (+ Public API vs - Private Helper):
 *    - Atribut shift ('prefixTransaksi', 'etalase', 'totalPelangganTerlayani',
 *      'totalOmsetShift') dienkapsulasi ketat sebagai atribut privat (-).
 *    - Layanan utama seperti 'jalankanShift()', 'prosesSatuPelanggan()', dan
 *      'tampilkanRekapitulasiShift()' bersifat publik (+).
 *    - Detail internal mesin kasir ('inisialisasiKatalog()', 'buatNomorTransaksi()',
 *      'bacaBilanganBulat()', 'konfirmasiLanjutSesi()', 'formatRupiah()')
 *      dikunci sebagai method privat (-) yang tidak bisa dipanggil sembarangan.
 * 3. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG11 : Biskuit Kelapa Kaleng 450 g              (Makanan Ringan)     - Rp 25.000 | Stok: 20
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg             (Sembako)            - Rp 12.000 | Stok: 35
 *    - BRG13 : Kecap Manis Botol 600 ml                 (Bumbu Dapur)        - Rp 21.000 | Stok: 30
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml   (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
 * 4. Ultra-Clean main() Architecture (<= 15 Baris Kode):
 *    Fungsi main() kini sangat ramping: hanya menginstansiasi objek
 *    'Kasir kasir("TRX261130-")' dan memanggil 'kasir.jalankanShift()'.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Google C++ Style Guide & ISO C++ Core Guidelines:
 * - Nama Berkas   : PascalCase_Versi -> Program_Kasir_3a30.cpp
 * - Nama Class    : PascalCase       -> Barang, ItemBelanja, Transaksi, Kasir
 *   (Alasan: membedakan cetak biru tipe/class dari objek instansinya secara instan)
 * - Method/Atribut: camelCase        -> jalankanShift, prosesSatuPelanggan, etalase
 *   (Alasan: konsisten lintas ekosistem PBO modern dan menandai perilaku/state objek)
 * - Konstanta     : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM, INPUT_VALID
 *   (Alasan: sinyal visual kuat bahwa nilai bersifat tetap/konfigurasi baca-saja)
 * ============================================================================
 */

#include <algorithm>
#include <fstream>
#include <iomanip>
#include <iostream>
#include <limits>   // Pustaka batas tipe numerik (untuk reset buffer input cin saat salah ketik)
#include <memory>   // Pustaka smart pointer (std::shared_ptr & std::make_shared) untuk asosiasi objek
#include <sstream>
#include <string>
#include <vector>

using namespace std;

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Catatan PBO: Setiap class bersifat mandiri tanpa bergantung pada fungsi
// global di luar class. Helper pemformat Rupiah pun dienkapsulasi privat.

class Barang {
private:
    string kode;
    string nama;
    string kategori;
    int harga;
    int stok;

    // Helper privat agar pemformatan ribuan '.' bebas dari fungsi global maupun Locale OS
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
    // Konstruktor: menjamin objek Barang lahir dalam kondisi valid (harga/stok non-negatif)
    Barang(const string& kode, const string& nama, const string& kategori, int harga, int stok)
        : kode(kode),
          nama(nama),
          kategori(kategori),
          harga(max(0, harga)),
          stok(max(0, stok)) {}

    // Accessor Methods (Getters) bertanda 'const' agar aman dibaca tanpa mengubah objek
    string getKode() const { return kode; }
    string getNama() const { return nama; }
    string getKategori() const { return kategori; }
    int getHarga() const { return harga; }
    int getStok() const { return stok; }

    // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
    void setStok(int stokBaru) {
        if (stokBaru >= 0) {
            stok = stokBaru;
        }
    }

    // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
    bool isStokCukup(int kuantitas) const {
        return kuantitas > 0 && kuantitas <= stok;
    }

    // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
    void kurangiStok(int kuantitas) {
        if (isStokCukup(kuantitas)) {
            stok -= kuantitas;
        }
    }

    // Mencetak satu baris info produk pada tabel etalase (lebar kolom nama = 40 karakter)
    void tampilkanBaris(int noUrut) const {
        cout << "| " << setw(2) << right << noUrut << " "
             << "| " << setw(6) << left << kode << " "
             << "| " << setw(40) << left << nama << " "
             << "| " << setw(18) << left << kategori << " "
             << "| Rp " << setw(9) << right << formatRupiah(harga) << " "
             << "| " << setw(4) << right << stok << " |\n";
    }
};

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// 'std::shared_ptr<Barang>' bertindak seperti "link Google Maps" menuju objek
// Barang asli di heap, sehingga pemotongan stok otomatis memengaruhi etalase.

class ItemBelanja {
private:
    shared_ptr<Barang> barang;  // Smart pointer asosiasi ke 1 objek Barang fisik di heap
    int kuantitas;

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
    ItemBelanja(shared_ptr<Barang> barang, int kuantitas)
        : barang(move(barang)), kuantitas(max(0, kuantitas)) {}

    shared_ptr<Barang> getBarang() const { return barang; }
    int getKuantitas() const { return kuantitas; }

    void setKuantitas(int kuantitasBaru) {
        if (kuantitasBaru > 0) {
            kuantitas = kuantitasBaru;
        }
    }

    // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang
    int hitungSubtotal() const {
        if (!barang) {
            return 0;
        }
        return barang->getHarga() * kuantitas;
    }

    // Mencetak 1 baris ringkasan item keranjang belanja (lebar nama = 40 karakter)
    void tampilkanBarisItem(int noUrut) const {
        if (!barang) {
            return;
        }
        cout << noUrut << ". " << setw(40) << left << barang->getNama()
             << " x " << setw(3) << right << kuantitas
             << " @ Rp " << setw(7) << right << formatRupiah(barang->getHarga())
             << " = Rp " << setw(9) << right << formatRupiah(hitungSubtotal()) << "\n";
    }
};

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi mengelola wadah nota, kalkulasi tagihan, pelunasan stok,
// cetak struk terminal, serta ekspor nota resmi ke berkas teks UTF-8 (LF).

class Transaksi {
private:
    string noTransaksi;
    vector<ItemBelanja> daftarItem;  // Agregasi dinamis sekumpulan baris belanja
    int uangBayar;

    // Identitas template nota resmi (konstanta internal class tanpa variabel global)
    const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    const string VERSI_PROGRAM   = "Versi 3a30";
    const string namaMahasiswa   = "Budi Santoso";
    const string npmMahasiswa    = "22081010099";
    const string kelasMahasiswa  = "IF-26-PBO";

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

    // Helper privat agar cetak layar & ekspor berkas tetap DRY
    void tulisRingkasanPembayaran(ostream& os) const {
        os << "Total Tagihan         : Rp " << formatRupiah(hitungTotalTagihan()) << "\n";
        os << "Uang Dibayar          : Rp " << formatRupiah(uangBayar) << "\n";
        os << "Uang Kembalian        : Rp " << formatRupiah(hitungKembalian()) << "\n";
    }

public:
    explicit Transaksi(const string& noTransaksi)
        : noTransaksi(noTransaksi), uangBayar(0) {}

    string getNoTransaksi() const { return noTransaksi; }
    const vector<ItemBelanja>& getDaftarItem() const { return daftarItem; }
    int getUangBayar() const { return uangBayar; }

    void setUangBayar(int nominal) {
        uangBayar = (nominal >= 0) ? nominal : 0;
    }

    bool isKeranjangKosong() const {
        return daftarItem.empty();
    }

    // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
    bool tambahItem(shared_ptr<Barang> barang, int kuantitas) {
        if (!barang || kuantitas <= 0) {
            return false;
        }
        int totalQtyBarangIni = kuantitas;
        for (const ItemBelanja& item : daftarItem) {
            if (item.getBarang() == barang) {
                totalQtyBarangIni += item.getKuantitas();
            }
        }
        if (!barang->isStokCukup(totalQtyBarangIni)) {
            return false;
        }
        daftarItem.emplace_back(barang, kuantitas);
        return true;
    }

    // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
    int hitungTotalTagihan() const {
        int total = 0;
        for (const ItemBelanja& item : daftarItem) {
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

    // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
    void prosesPelunasan() {
        if (!isPembayaranCukup()) {
            return;
        }
        for (const ItemBelanja& item : daftarItem) {
            if (item.getBarang()) {
                item.getBarang()->kurangiStok(item.getKuantitas());
            }
        }
    }

    void cetakRingkasanKeranjang() const {
        cout << "\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):\n";
        cout << string(78, '-') << "\n";
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i + 1));
        }
        cout << string(78, '-') << "\n";
        cout << "TOTAL TAGIHAN BELANJA : Rp " << formatRupiah(hitungTotalTagihan()) << "\n";
    }

    void cetakStruk() const {
        cout << "\n" << string(78, '=') << "\n";
        cout << "                    STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
        cout << string(78, '=') << "\n";
        cout << "No. Transaksi         : " << noTransaksi << "\n";
        cout << "Waktu Transaksi       : 30/11/2026 14:00 WIB\n";
        cout << string(78, '-') << "\n";
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i + 1));
        }
        cout << string(78, '-') << "\n";
        tulisRingkasanPembayaran(cout);
        cout << string(78, '=') << "\n";
    }

    void eksporNotaBerkas(const string& namaBerkas) const {
        // ios::binary memastikan EOL selalu '\n' (LF) tanpa konversi CRLF di Windows
        ofstream berkas(namaBerkas, ios::binary);
        if (!berkas.is_open()) {
            cout << "[PERINGATAN] Gagal menulis nota ke berkas '" << namaBerkas << "'.\n";
            return;
        }

        berkas << "==============================================================================\n";
        berkas << "                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n";
        berkas << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        berkas << "==============================================================================\n";
        berkas << "No. Transaksi         : " << noTransaksi << "\n";
        berkas << "Waktu Transaksi       : 30/11/2026 14:00 WIB\n";
        berkas << "Kasir / Engine        : PBO " << VERSI_PROGRAM
               << " (Barang, ItemBelanja, Transaksi, Kasir)\n";
        berkas << "Identitas             : " << NAMA_PENGEMBANG << " | " << namaMahasiswa
               << " (" << npmMahasiswa << " / " << kelasMahasiswa << ")\n";
        berkas << "------------------------------------------------------------------------------\n";
        berkas << left << setw(40) << "Nama Barang" << "| "
               << right << setw(3) << "Qty" << " | "
               << left << setw(12) << "Harga" << " | "
               << left << setw(13) << "Subtotal" << "\n";
        berkas << "------------------------------------------------------------------------------\n";
        for (const ItemBelanja& item : daftarItem) {
            shared_ptr<Barang> b = item.getBarang();
            if (!b) {
                continue;
            }
            berkas << left << setw(40) << b->getNama() << "| "
                   << right << setw(3) << item.getKuantitas() << " | "
                   << "Rp " << right << setw(9) << formatRupiah(b->getHarga()) << " | "
                   << "Rp " << right << setw(10) << formatRupiah(item.hitungSubtotal()) << "\n";
        }
        berkas << "------------------------------------------------------------------------------\n";
        tulisRingkasanPembayaran(berkas);
        berkas << "==============================================================================\n";
        berkas << "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n";
        berkas << "                      Terima Kasih Atas Kunjungan Anda!\n";
        berkas.close();

        cout << "[INFO] Nota resmi berhasil diekspor ke '" << namaBerkas << "'\n";
    }
};

// ============================================================================
// CLASS 4: KASIR (CONTROLLER & PURE OOP ORCHESTRATOR)
// ============================================================================
// Class Kasir menggantikan seluruh fungsi prosedural luar pada Versi 3a20.
// Status operasional shift ('etalase', 'totalPelangganTerlayani',
// 'totalOmsetShift') dienkapsulasi sebagai atribut privat di dalam objek ini.

class Kasir {
private:
    string prefixTransaksi;
    vector<shared_ptr<Barang>> etalase;
    int totalPelangganTerlayani;
    int totalOmsetShift;

    // Konstanta internal identitas & status pembaca input (bukan variabel global)
    const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
    const string VERSI_PROGRAM   = "Versi 3a30";
    const string namaMahasiswa   = "Budi Santoso";
    const string npmMahasiswa    = "22081010099";
    const string kelasMahasiswa  = "IF-26-PBO";

    static const int INPUT_VALID   = 1;
    static const int INPUT_INVALID = 0;
    static const int INPUT_EOF     = -1;

    // Method privat (-): inisialisasi tepat 4 barang master dosen (Missing Code Baseline)
    void inisialisasiKatalog() {
        etalase.clear();
        etalase.push_back(make_shared<Barang>("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20));
        etalase.push_back(make_shared<Barang>("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35));
        etalase.push_back(make_shared<Barang>("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30));
        etalase.push_back(make_shared<Barang>("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25));
    }

    // Method privat (-): membentuk nomor transaksi berurutan (misal: TRX261130-001)
    string buatNomorTransaksi(int urutan) const {
        ostringstream ss;
        ss << prefixTransaksi << setfill('0') << setw(3) << urutan;
        return ss.str();
    }

    // Method privat (-): pembaca bilangan bulat defensif terhadap huruf & EOF
    int bacaBilanganBulat(int& hasil) const {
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

    // Method privat (-): konfirmasi apakah kasir melayani pelanggan berikutnya
    bool konfirmasiLanjutSesi() const {
        cout << "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
        int jawab = 0;
        if (bacaBilanganBulat(jawab) != INPUT_VALID) {
            return false;
        }
        return jawab == 1;
    }

    // Method privat (-): pemformat nominal Rupiah dengan pemisah ribuan titik '.'
    string formatRupiah(long long nominal) const {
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

    void cetakGarisPemisah(char karakter, int panjang) const {
        cout << string(panjang, karakter) << "\n";
    }

public:
    // Konstruktor: menyiapkan state awal shift dan mengisi katalog otomatis
    explicit Kasir(const string& prefixTransaksi)
        : prefixTransaksi(prefixTransaksi),
          totalPelangganTerlayani(0),
          totalOmsetShift(0) {
        inisialisasiKatalog();
    }

    // Accessor Methods (Getters) untuk memantau state shift secara aman
    string getPrefixTransaksi() const { return prefixTransaksi; }
    const vector<shared_ptr<Barang>>& getEtalase() const { return etalase; }
    int getTotalPelangganTerlayani() const { return totalPelangganTerlayani; }
    int getTotalOmsetShift() const { return totalOmsetShift; }

    void tampilkanHeaderProgram() const {
        cetakGarisPemisah('=', 80);
        cout << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)\n";
        cout << "       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)\n";
        cout << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        cetakGarisPemisah('=', 80);
        cout << "Identitas Pengembang : " << NAMA_PENGEMBANG << "\n";
        cetakGarisPemisah('-', 80);
        cout << "Identitas Mahasiswa  :\n";
        cout << "Nama          : " << namaMahasiswa << "\n";
        cout << "NPM           : " << npmMahasiswa << "\n";
        cout << "Kelas         : " << kelasMahasiswa << "\n";
        cout << "Versi Program : " << VERSI_PROGRAM << "\n";
        cetakGarisPemisah('-', 80);
    }

    void tampilkanFooterProgram() const {
        cetakGarisPemisah('=', 80);
        cout << "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
        cout << "         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.\n";
        cout << "Pengembang : " << NAMA_PENGEMBANG << "\n";
        cout << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa
             << " | Kelas: " << kelasMahasiswa << "\n";
        cout << "Versi Program : " << VERSI_PROGRAM << "\n";
        cetakGarisPemisah('=', 80);
    }

    void tampilkanTabelEtalase() const {
        cout << "\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):\n";
        cetakGarisPemisah('-', 101);
        cout << "| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |\n";
        cetakGarisPemisah('-', 101);
        for (size_t i = 0; i < etalase.size(); ++i) {
            etalase[i]->tampilkanBaris(static_cast<int>(i + 1));
        }
        cetakGarisPemisah('-', 101);
    }

    // Melayani siklus lengkap 1 pelanggan: pilih barang -> bayar -> lunas -> struk
    int prosesSatuPelanggan(int noUrutTransaksi) {
        cout << "\n>>> MEMULAI TRANSAKSI KONSUMEN #" << noUrutTransaksi << " <<<\n";
        Transaksi trx(buatNomorTransaksi(noUrutTransaksi));

        // Loop entri produk ke keranjang belanja milik objek Transaksi
        while (true) {
            tampilkanTabelEtalase();
            cout << "Pilih Nomor Barang (1-" << etalase.size() << ") atau 0 untuk Selesai: ";

            int pilihan = 0;
            int statusPilihan = bacaBilanganBulat(pilihan);
            if (statusPilihan == INPUT_EOF) {
                return 0;
            }
            if (statusPilihan == INPUT_INVALID) {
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
                cout << "[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan "
                     << etalase.size() << ".\n";
                continue;
            }

            shared_ptr<Barang> target = etalase[static_cast<size_t>(pilihan - 1)];
            cout << "Masukkan Kuantitas Beli untuk [" << target->getNama() << "]: ";

            int qty = 0;
            int statusQty = bacaBilanganBulat(qty);
            if (statusQty == INPUT_EOF) {
                return 0;
            }
            if (statusQty == INPUT_INVALID || qty <= 0) {
                cout << "[GALAT] Kuantitas harus bilangan bulat positif!\n";
                continue;
            }

            if (!trx.tambahItem(target, qty)) {
                cout << "[GALAT] Stok tidak mencukupi! Sisa stok [" << target->getNama()
                     << "] adalah " << target->getStok() << ".\n";
                continue;
            }

            cout << "[OK] " << qty << " unit [" << target->getNama()
                 << "] berhasil dimasukkan ke keranjang belanja.\n";
        }

        trx.cetakRingkasanKeranjang();

        // Loop guarding pembayaran tunai hingga nominal uang cukup
        while (true) {
            cout << "\nMasukkan Uang Tunai Pembayaran (Rp): ";
            int bayar = 0;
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
            cout << "[PERINGATAN] Uang kurang sebesar Rp " << formatRupiah(kekurangan)
                 << "! Silakan bayar pas atau lebih.\n";
        }

        // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas("struk_" + trx.getNoTransaksi() + ".txt");

        return trx.hitungTotalTagihan();
    }

    void tampilkanRekapitulasiShift() const {
        cout << "\n";
        cetakGarisPemisah('=', 80);
        cout << "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n";
        cetakGarisPemisah('=', 80);
        cout << "Total Pelanggan Terlayani : " << totalPelangganTerlayani << " Orang\n";
        cout << "Total Omset Penjualan     : Rp " << formatRupiah(totalOmsetShift) << "\n";
        cout << "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
        cetakGarisPemisah('-', 91);
        cout << "| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |\n";
        cetakGarisPemisah('-', 91);
        for (size_t i = 0; i < etalase.size(); ++i) {
            const shared_ptr<Barang>& b = etalase[i];
            cout << "| " << setw(2) << right << (i + 1) << " "
                 << "| " << setw(6) << left << b->getKode() << " "
                 << "| " << setw(40) << left << b->getNama() << " "
                 << "| " << setw(18) << left << b->getKategori() << " "
                 << "| " << setw(9) << right << b->getStok() << " |\n";
        }
        cetakGarisPemisah('-', 91);
    }

    // Orkestrator utama siklus hidup shift kasir (dipanggil langsung dari main)
    void jalankanShift() {
        tampilkanHeaderProgram();
        do {
            totalPelangganTerlayani++;
            totalOmsetShift += prosesSatuPelanggan(totalPelangganTerlayani);
        } while (konfirmasiLanjutSesi());
        tampilkanRekapitulasiShift();
        tampilkanFooterProgram();
    }
};

// ============================================================================
// FUNGSI UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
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
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> Kasir kasir("TRX261130-") [konstruktor panggil -inisialisasiKatalog()]
 *           -> kasir.jalankanShift():
 *              a. tampilkanHeaderProgram()
 *              b. Loop Shift (do-while):
 *                 - totalPelangganTerlayani++
 *                 - prosesSatuPelanggan(totalPelangganTerlayani):
 *                   * buatNomorTransaksi() -> new Transaksi("TRX261130-00N")
 *                   * Loop keranjang: tampilkanTabelEtalase() + bacaBilanganBulat()
 *                     -> trx.tambahItem(shared_ptr<Barang>, qty)
 *                   * trx.cetakRingkasanKeranjang()
 *                   * Loop pembayaran: validasi uangBayar >= hitungTotalTagihan()
 *                   * trx.prosesPelunasan() -> potong stok objek Barang di heap
 *                   * trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *                 - konfirmasiLanjutSesi()
 *              c. tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *              d. tampilkanFooterProgram() -> Selesai (0).
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pure OOP Controller & Encapsulation):
 *    - Penghapusan Fungsi Prosedural Luar (Pure OOP Orchestration):
 *      * Berbeda dengan 3a20 yang masih menyisakan 10+ fungsi global di luar
 *        class, pada 3a30 seluruh alur kontrol dikemas ke dalam 'Class Kasir'.
 *      * Manfaatnya: jika aplikasi berkembang menjadi 2 mesin kasir paralel,
 *        cukup instansiasi 2 objek Kasir dengan prefix & state shift terpisah.
 *    - Pemisahan Visibilitas (+ Public API vs - Private Helper):
 *      * Method 'inisialisasiKatalog()', 'buatNomorTransaksi()', 'bacaBilanganBulat()',
 *        'konfirmasiLanjutSesi()', dan 'formatRupiah()' sengaja bertanda 'private'
 *        karena merupakan detail internal mesin kasir (Information Hiding).
 *    - Ekspor Nota Lintas-OS dengan std::ios::binary:
 *      * Di Windows, 'ofstream' mode teks otomatis mengubah '\n' menjadi '\r\n'
 *        (CRLF). Membuka berkas dengan 'ios::binary' menjamin baris nota memakai
 *        EOL '\n' (LF) bersih dan identik byte-per-byte dengan Java/C#/Python.
 *    - Smart Pointer std::shared_ptr<Barang>:
 *      * Menjaga objek Barang tetap satu instansi fisik di heap antara etalase
 *        milik Kasir dan ItemBelanja milik Transaksi tanpa risiko memory leak.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Membuka berkas nota di Windows tanpa 'ios::binary':
 *      Menghasilkan karakter '\r\n' sehingga checksum SHA-256 berkas nota berbeda
 *      dari standar Unix LF ('\n').
 *    - Menjadikan semua method di Class Kasir berstatus 'public':
 *      Melanggar prinsip Information Hiding karena kode luar bisa mengacak
 *      ulang katalog atau memformat angka melalui jalur internal kasir.
 *    - Menyisakan fungsi bebas di luar class atau meletakkan loop di main():
 *      Melanggar arsitektur Pure OOP dan batas Ultra-Clean main() (<= 15 baris).
 *    - Lupa mereset std::cin (clear + ignore) di dalam bacaBilanganBulat():
 *      Input huruf akan membuat stream terkunci di failbit dan loop macet.
 * ============================================================================
 */
