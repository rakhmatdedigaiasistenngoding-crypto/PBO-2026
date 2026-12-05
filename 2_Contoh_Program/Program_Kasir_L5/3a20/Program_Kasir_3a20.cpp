/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.cpp
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam satu class mandiri
 * ('Barang'), sementara keranjang belanja dan pelunasan masih dikerjakan oleh
 * fungsi prosedural biasa di luar class. Pada Versi 3a20 ini, arsitektur sistem
 * berevolusi menjadi PBO kolaboratif penuh (Multi-Class Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dibagi menjadi 3 class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris belanja di keranjang.
 *    - Class 'Transaksi'   : Mengelola seluruh siklus nota, pembayaran, & cetak struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) dengan std::shared_ptr:
 *    'ItemBelanja' menyimpan smart pointer (std::shared_ptr<Barang>) yang menunjuk
 *    langsung ke objek fisik 'Barang' di heap, bukan sekadar indeks angka mentah.
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' secara dinamis memakai
 *    wadah std::vector<ItemBelanja> sebagai atribut privat.
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja::hitungSubtotal()' meminta harga dari 'barang->getHarga()'.
 *    - 'Transaksi::hitungTotalTagihan()' menjumlahkan 'item.hitungSubtotal()'.
 *    - 'Transaksi::prosesPelunasan()' memerintahkan 'barang->kurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
 *    Fungsi main() tetap super ramping karena logika bisnis didelegasikan ke objek.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Google C++ Style Guide & ISO C++ Core Guidelines:
 * - Nama Berkas   : PascalCase_Versi -> Program_Kasir_3a20.cpp
 * - Nama Class    : PascalCase       -> Barang, ItemBelanja, Transaksi
 *   (Alasan: membedakan blueprint tipe data/class dari objek instansinya secara instan)
 * - Method/Atribut: camelCase        -> getKode, hitungSubtotal, tambahItem, noTransaksi
 *   (Alasan: konsisten lintas ekosistem PBO modern dan membedakan perilaku dari tipe)
 * - Konstanta     : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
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
// KONFIGURASI IDENTITAS & UTILITAS FORMAT (Bukan State Transaksi)
// ============================================================================
// Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
// Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
const string NAMA_PENGEMBANG = "Rakhmat Dedi G";
const string VERSI_PROGRAM   = "Versi 3a20";
const string namaMahasiswa   = "Budi Santoso";
const string npmMahasiswa    = "22081010099";
const string kelasMahasiswa  = "IF-26-PBO";

// Utilitas pemformat angka Rupiah dengan pemisah ribuan titik (contoh: 104000 -> "104.000")
string formatRupiah(long long nominal) {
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

void cetakGarisPemisah(char karakter, int panjang) {
    cout << string(panjang, karakter) << "\n";
}

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Catatan PBO (Aturan 13): Variabel di dalam class disebut 'Atribut' (state),
// sedangkan fungsi yang melekat pada class disebut 'Method' (behavior).

class Barang {
private:
    string kode;
    string nama;
    string kategori;
    int harga;
    int stok;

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

    // Mencetak satu baris info produk pada tabel etalase
    void tampilkanBaris(int noUrut) const {
        cout << "| " << setw(2) << right << noUrut << " "
             << "| " << setw(6) << left << kode << " "
             << "| " << setw(32) << left << nama << " "
             << "| " << setw(18) << left << kategori << " "
             << "| Rp " << setw(9) << right << formatRupiah(harga) << " "
             << "| " << setw(4) << right << stok << " |\n";
    }
};

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Bayangkan 'std::shared_ptr<Barang>' seperti "link Google Maps" menuju lokasi
// objek Barang asli di gudang memori (heap). Bukan duplikat barangnya!
// Jadi saat stok dipotong lewat link ini, stok di etalase otomatis ikut berkurang.

class ItemBelanja {
private:
    shared_ptr<Barang> barang;  // Smart pointer asosiasi ke 1 objek Barang fisik di heap
    int kuantitas;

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

    // Mencetak 1 baris ringkasan item keranjang belanja
    void tampilkanBarisItem(int noUrut) const {
        if (!barang) {
            return;
        }
        cout << noUrut << ". " << setw(32) << left << barang->getNama()
             << " x " << setw(3) << right << kuantitas
             << " @ Rp " << setw(7) << right << formatRupiah(barang->getHarga())
             << " = Rp " << setw(9) << right << formatRupiah(hitungSubtotal()) << "\n";
    }
};

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
// menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi {
private:
    string noTransaksi;
    vector<ItemBelanja> daftarItem;  // Agregasi dinamis sekumpulan baris belanja
    int uangBayar;

    // Helper privat (tidak terekspos ke luar class) agar cetak layar & file tetap DRY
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

    // Menjaga nominal uang bayar agar selalu >= 0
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
        cetakGarisPemisah('-', 70);
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i + 1));
        }
        cetakGarisPemisah('-', 70);
        cout << "TOTAL TAGIHAN BELANJA : Rp " << formatRupiah(hitungTotalTagihan()) << "\n";
    }

    void cetakStruk() const {
        cout << "\n" << string(60, '=') << "\n";
        cout << "          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
        cout << string(60, '=') << "\n";
        cout << "No. Transaksi         : " << noTransaksi << "\n";
        cout << "Waktu Transaksi       : 20/11/2026 14:00 WIB\n";
        cetakGarisPemisah('-', 60);
        for (size_t i = 0; i < daftarItem.size(); ++i) {
            daftarItem[i].tampilkanBarisItem(static_cast<int>(i + 1));
        }
        cetakGarisPemisah('-', 60);
        tulisRingkasanPembayaran(cout);
        cout << string(60, '=') << "\n";
    }

    void eksporNotaBerkas(const string& namaBerkas) const {
        ofstream berkas(namaBerkas);
        if (!berkas.is_open()) {
            cout << "[PERINGATAN] Gagal menulis nota ke berkas '" << namaBerkas << "'.\n";
            return;
        }

        berkas << "========================================================================\n";
        berkas << "             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n";
        berkas << "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
        berkas << "========================================================================\n";
        berkas << "No. Transaksi         : " << noTransaksi << "\n";
        berkas << "Waktu Transaksi       : 20/11/2026 14:00 WIB\n";
        berkas << "Kasir / Engine        : PBO " << VERSI_PROGRAM << " (Barang, ItemBelanja, Transaksi)\n";
        berkas << "Identitas             : " << NAMA_PENGEMBANG << " | " << namaMahasiswa
               << " (" << npmMahasiswa << " / " << kelasMahasiswa << ")\n";
        berkas << "------------------------------------------------------------------------\n";
        berkas << left << setw(33) << "Nama Barang" << "| "
               << right << setw(3) << "Qty" << " | "
               << left << setw(12) << "Harga" << " | "
               << left << setw(13) << "Subtotal" << "\n";
        berkas << "------------------------------------------------------------------------\n";
        for (const ItemBelanja& item : daftarItem) {
            shared_ptr<Barang> b = item.getBarang();
            if (!b) {
                continue;
            }
            berkas << left << setw(33) << b->getNama() << "| "
                   << right << setw(3) << item.getKuantitas() << " | "
                   << "Rp " << right << setw(9) << formatRupiah(b->getHarga()) << " | "
                   << "Rp " << right << setw(10) << formatRupiah(item.hitungSubtotal()) << "\n";
        }
        berkas << "------------------------------------------------------------------------\n";
        tulisRingkasanPembayaran(berkas);
        berkas << "========================================================================\n";
        berkas << "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n";
        berkas << "                    Terima Kasih Atas Kunjungan Anda!\n";
        berkas.close();

        cout << "[INFO] Nota resmi berhasil diekspor ke '" << namaBerkas << "'\n";
    }
};

// ============================================================================
// MODUL ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
// ============================================================================

void tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80);
    cout << "             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)\n";
    cout << "       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)\n";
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

void tampilkanFooterProgram() {
    cetakGarisPemisah('=', 80);
    cout << "         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA\n";
    cout << "         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.\n";
    cout << "Pengembang : " << NAMA_PENGEMBANG << "\n";
    cout << "Mahasiswa  : " << namaMahasiswa << " | NPM: " << npmMahasiswa
         << " | Kelas: " << kelasMahasiswa << "\n";
    cout << "Versi Program : " << VERSI_PROGRAM << "\n";
    cetakGarisPemisah('=', 80);
}

// Inisialisasi tepat 4 barang acak master dosen ke heap via std::make_shared<Barang>
vector<shared_ptr<Barang>> inisialisasiKatalog() {
    vector<shared_ptr<Barang>> etalase;
    // make_shared mengalokasikan objek Barang sekali di heap beserta control block-nya
    etalase.push_back(make_shared<Barang>("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30));
    etalase.push_back(make_shared<Barang>("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25));
    etalase.push_back(make_shared<Barang>("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35));
    etalase.push_back(make_shared<Barang>("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45));
    return etalase;
}

void tampilkanTabelEtalase(const vector<shared_ptr<Barang>>& etalase) {
    cout << "\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):\n";
    cetakGarisPemisah('-', 93);
    cout << "| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |\n";
    cetakGarisPemisah('-', 93);
    for (size_t i = 0; i < etalase.size(); ++i) {
        etalase[i]->tampilkanBaris(static_cast<int>(i + 1));
    }
    cetakGarisPemisah('-', 93);
}

string buatNomorTransaksi(int urutan) {
    // Format diisolasi di ostringstream agar manipulator setfill('0') tidak mengotori std::cout
    ostringstream ss;
    ss << "TRX261120-" << setfill('0') << setw(3) << urutan;
    return ss.str();
}

void bersihkanInputRusak() {
    cin.clear();
    cin.ignore(numeric_limits<streamsize>::max(), '\n');
}

int layaniTransaksiPelanggan(int noUrutTransaksi, const vector<shared_ptr<Barang>>& etalase) {
    cout << "\n>>> MEMULAI TRANSAKSI KONSUMEN #" << noUrutTransaksi << " <<<\n";
    Transaksi trx(buatNomorTransaksi(noUrutTransaksi));

    // Loop entri produk ke keranjang belanja milik objek Transaksi
    while (true) {
        tampilkanTabelEtalase(etalase);
        cout << "Pilih Nomor Barang (1-" << etalase.size() << ") atau 0 untuk Selesai: ";

        int pilihan;
        if (!(cin >> pilihan)) {
            if (cin.eof()) {
                return 0;
            }
            bersihkanInputRusak();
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

        int qty;
        if (!(cin >> qty)) {
            if (cin.eof()) {
                return 0;
            }
            bersihkanInputRusak();
            cout << "[GALAT] Kuantitas harus bilangan bulat positif!\n";
            continue;
        }

        if (qty <= 0) {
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
        if (!(cin >> bayar)) {
            if (cin.eof()) {
                return 0;
            }
            bersihkanInputRusak();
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

bool konfirmasiLanjutSesi() {
    cout << "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
    int jawab;
    if (!(cin >> jawab)) {
        if (!cin.eof()) {
            bersihkanInputRusak();
        }
        return false;
    }
    return jawab == 1;
}

void tampilkanRekapitulasiShift(int totalPelanggan, int totalOmset, const vector<shared_ptr<Barang>>& etalase) {
    cout << "\n" << string(80, '=') << "\n";
    cout << "           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK\n";
    cout << string(80, '=') << "\n";
    cout << "Total Pelanggan Terlayani : " << totalPelanggan << " Orang\n";
    cout << "Total Omset Penjualan     : Rp " << formatRupiah(totalOmset) << "\n";
    cout << "\nSTATUS SISA STOK PADA OBJEK ETALASE:\n";
    cetakGarisPemisah('-', 83);
    cout << "| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |\n";
    cetakGarisPemisah('-', 83);
    for (size_t i = 0; i < etalase.size(); ++i) {
        const shared_ptr<Barang>& b = etalase[i];
        cout << "| " << setw(2) << right << (i + 1) << " "
             << "| " << setw(6) << left << b->getKode() << " "
             << "| " << setw(32) << left << b->getNama() << " "
             << "| " << setw(18) << left << b->getKategori() << " "
             << "| " << setw(9) << right << b->getStok() << " |\n";
    }
    cetakGarisPemisah('-', 83);
}

// ============================================================================
// FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
// ============================================================================
int main() {
    tampilkanHeaderProgram();
    vector<shared_ptr<Barang>> etalase = inisialisasiKatalog();

    int totalPelanggan = 0;
    int totalOmset = 0;

    do {
        totalPelanggan++;
        totalOmset += layaniTransaksiPelanggan(totalPelanggan, etalase);
    } while (konfirmasiLanjutSesi());

    tampilkanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
    tampilkanFooterProgram();
    return 0;
}

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> tampilkanHeaderProgram()
 *           -> inisialisasiKatalog() [buat 4 shared_ptr<Barang> di heap]
 *           -> Loop Sesi Kasir (do-while):
 *              a. Instansiasi Transaksi("TRX261120-00N")
 *              b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
 *                 -> trx.tambahItem(shared_ptr<Barang>, qty)
 *              c. trx.cetakRingkasanKeranjang() [delegasi ItemBelanja::hitungSubtotal()]
 *              d. Loop Pembayaran: validasi uangBayar >= hitungTotalTagihan()
 *              e. trx.prosesPelunasan() [memotong stok objek Barang asli di heap]
 *              f. trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *           -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *           -> tampilkanFooterProgram() -> Selesai (0).
 *
 * 2. Catatan Teknis & Deep-Dive Fitur Baru (Pustaka <memory> & <limits>):
 *    - Kenapa memakai std::shared_ptr<Barang> (dari header <memory>)?
 *      * Pada C++, jika kita menyimpan 'Barang' langsung (by value) di dalam
 *        ItemBelanja, C++ akan membuat SALINAN objek baru. Saat stok salinan itu
 *        dipotong, stok barang di etalase utama TIDAK ikut berkurang!
 *      * Sebaliknya, raw pointer (Barang*) berisiko dangling pointer atau memory
 *        leak jika lupa delete.
 *      * std::shared_ptr<Barang> (Reference-Counted Smart Pointer) menyimpan alamat
 *        objek yang dialokasikan via std::make_shared<Barang>(...) di memori heap.
 *        Ia otomatis menghitung jumlah pemilik referensi; saat seluruh referensi
 *        keluar dari cakupan (scope), memori dibebaskan otomatis tanpa 'delete' manual.
 *    - Kenapa memakai <limits> (std::numeric_limits<std::streamsize>::max())?
 *      * Ketika user mengetik huruf pada input angka 'cin >> pilihan', stream cin
 *        masuk kondisi failbit dan huruf tetap tersangkut di buffer input.
 *      * Kombinasi cin.clear() + cin.ignore(numeric_limits<streamsize>::max(), '\n')
 *        mengosongkan seluruh sisa baris yang salah sehingga loop tidak macet selamanya.
 *    - Isolasi Format dengan std::ostringstream:
 *      * Manipulator setfill('0') bersifat lengket (sticky) pada ostream! Jika dipakai
 *        langsung di std::cout, setw() berikutnya ikut terisi angka '0'. Dengan
 *        membentuk nomor transaksi di std::ostringstream lokal, std::cout tetap bersih.
 *    - Const-Correctness:
 *      * Semua method baca-saja (getKode, hitungSubtotal, cetakStruk, dll) diberi
 *        kata kunci 'const' agar dapat dipanggil dari referensi konstan (const Transaksi&).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menyimpan 'Barang' (value) alih-alih 'shared_ptr<Barang>' pada ItemBelanja:
 *      Menyebabkan bug klasik "stok di audit akhir tetap utuh walau barang terjual".
 *    - Lupa memeriksa null pointer sebelum dereference (if (!barang) ...):
 *      Mengakses 'barang->getHarga()' pada shared_ptr kosong akan memicu segmentation fault.
 *    - Lupa mengosongkan buffer cin setelah salah input tipe data:
 *      Menyebabkan infinite loop yang mencetak pesan error ratusan kali per detik.
 *    - Membaca atau memanipulasi stok master dari luar class (melanggar enkapsulasi):
 *      Selalu gunakan method perilaku resmi objek (isStokCukup() dan kurangiStok()).
 *    - Memasukkan logika bisnis panjang ke dalam fungsi main():
 *      Melanggar aturan Clean Main Architecture (< 35 baris) dan menyulitkan pengujian.
 * ============================================================================
 */
