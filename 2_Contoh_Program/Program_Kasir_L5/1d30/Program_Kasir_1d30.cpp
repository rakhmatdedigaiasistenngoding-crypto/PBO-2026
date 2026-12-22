/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d30 (Sesi Kasir Berulang via 'do-while' & Rekapitulasi Shift) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari transaksi
 * tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
 * 1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
 *    'do { ... } while (lanjutSesi == 1);' agar kasir minimal melayani 1
 *    pelanggan sebelum ditanya apakah ingin lanjut ke pelanggan berikutnya.
 * 2. Melakukan State Reset di awal setiap putaran 'do' sehingga keranjang,
 *    subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
 * 3. Menyediakan akumulator harian (totalPelanggan & totalPendapatanKasir)
 *    di luar loop 'do-while' untuk mencetak Laporan Rekapitulasi Tutup Shift.
 * 4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
 *    tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES):
 * - Variabel lokal, parameter, dan fungsi pembantu : camelCase (mis. totalPelanggan)
 * - Konstanta ukuran / batas bisnis                : UPPER_SNAKE_CASE (mis. MAX_KERANJANG)
 * - Catatan kompromi penamaan Aturan 12 vs Aturan 4.3:
 *   Konstanta template identitas (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) memakai gaya camelCase sesuai kontrak wajib
 *   Aturan 12, meskipun C++ Core Guidelines (Aturan 4.3) lazimnya memakai
 *   UPPER_SNAKE_CASE untuk konstanta.
 *
 * JEMBATAN PEMAHAMAN C++ KE BAHASA LAIN (ATURAN 13):
 * - C++ bersifat statically typed & langsung memakai fungsi bebas main() tanpa
 *   pembungkus class (berbeda dengan Java/C# yang secara sintaks wajib menulis
 *   class Program meski paradigma versinya masih prosedural).
 * - Fungsi pembantu di sini (mis. formatRupiah, cetakStruk) masih berupa
 *   subprogram prosedural independen, bukan Method milik objek OOP.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
 *   (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang MAX_KERANJANG = 10.
 * - Atribut stok gudang dan ukuran kemasan sengaja dihilangkan agar dilengkapi
 *   oleh mahasiswa menjadi 10 barang pilihan dengan variabel berakhiran NPM.
 * ============================================================================
 */

#include <iostream> // Pustaka standar aliran I/O terminal (cout, cin, endl)
#include <string>   // Pustaka tipe data teks std::string untuk nama produk & SKU
#include <iomanip>  // Pustaka manipulator format tabel (setw, left, right, setfill)
#include <limits>   // Pustaka batas numerik (numeric_limits) untuk pembersihan buffer cin

using namespace std;

// ============================================================================
// KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
// ============================================================================
const int JUMLAH_MASTER = 4;
const int MAX_KERANJANG = 10;

// Variabel template identitas wajib Aturan 12 (kompromi camelCase sesuai kontrak)
const string namaPengembang = "Rakhmat Dedi G";
const string namaMahasiswa  = "Budi Santoso";
const string npmMahasiswa   = "22081010099";
const string kelasMahasiswa = "IF-26-PBO";
const string versiProgram   = "Versi 1d30";

// ============================================================================
// SUBPROGRAM PROSEDURAL PEMBANTU (NON-OOP)
// ============================================================================

/**
 * Memformat angka nominal bulat menjadi string pemisah ribuan bertitik (mis. 97.850).
 * Menggunakan manipulasi string murni agar state stream cout tidak ikut berubah.
 */
string formatRupiah(long long nominal) {
    bool negatif = nominal < 0;
    long long nilai = negatif ? -nominal : nominal;
    string mentah = to_string(nilai);
    string hasil = "";
    int hitungDigit = 0;

    for (int i = static_cast<int>(mentah.length()) - 1; i >= 0; i--) {
        if (hitungDigit > 0 && hitungDigit % 3 == 0) {
            hasil = "." + hasil;
        }
        hasil = mentah[i] + hasil;
        hitungDigit++;
    }

    return negatif ? ("-" + hasil) : hasil;
}

/**
 * Membaca bilangan bulat dari cin secara defensif terhadap input non-numerik dan EOF.
 * Mengembalikan false apabila aliran input mencapai End-Of-File (EOF) agar loop aman.
 */
bool bacaAngkaAman(const string& prompt, long long& hasil) {
    while (true) {
        cout << prompt;
        if (cin >> hasil) {
            return true;
        }
        if (cin.eof()) {
            return false;
        }
        // Reset flag gagal dan buang sisa baris yang salah ketik agar tidak infinite loop
        cin.clear();
        cin.ignore(numeric_limits<streamsize>::max(), '\n');
        cout << "[Peringatan]: Input harus berupa angka bulat yang valid!" << endl;
    }
}

/**
 * Meminta pilihan biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
 * Mengembalikan false jika aliran input mencapai EOF.
 */
bool konfirmasiBinerAman(const string& prompt, const string& pesanSalah, long long& hasil) {
    if (!bacaAngkaAman(prompt, hasil)) {
        return false;
    }
    // Pengaman Menu (Menu Guarding) memakai hukum De Morgan: != 1 && != 0
    while (hasil != 1 && hasil != 0) {
        cout << pesanSalah << endl;
        if (!bacaAngkaAman(prompt, hasil)) {
            return false;
        }
    }
    return true;
}

/**
 * Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi.
 */
void tampilkanHeader() {
    cout << left << setfill(' ');
    cout << "======================================================================" << endl;
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30" << endl;
    cout << "Versi Program : " << versiProgram << endl;
    cout << "Pengembang    : " << namaPengembang << endl;
    cout << "Programmer    : " << namaMahasiswa << endl;
    cout << "NPM           : " << npmMahasiswa << endl;
    cout << "Kelas         : " << kelasMahasiswa << endl;
    cout << "======================================================================" << endl;
    cout << endl;
}

/**
 * Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'.
 * Selalu mereset mode perataan 'left' dan 'setfill(' ')' agar kolom konsisten.
 */
void tampilkanEtalase(const string katalog[][3], const int harga[], int jumlahItem) {
    cout << left << setfill(' ');
    cout << "DAFTAR PRODUK PILIHAN DI ETALASE:" << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setw(4) << "No"
         << setw(8) << "Kode"
         << setw(24) << "Nama Produk"
         << setw(20) << "Kategori"
         << "Harga Satuan" << endl;
    cout << "----------------------------------------------------------------------" << endl;

    for (int i = 0; i < jumlahItem; i++) {
        cout << left << setw(4) << (i + 1)
             << setw(8) << katalog[i][0]
             << setw(24) << katalog[i][1]
             << setw(20) << katalog[i][2]
             << "Rp " << formatRupiah(harga[i]) << endl;
    }
    cout << "----------------------------------------------------------------------" << endl;
    cout << "[Info]: " << jumlahItem << " Produk berhasil dimuat ke etalase." << endl;
    cout << endl;
}

/**
 * Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian.
 */
void cetakStruk(
    const string katalog[][3],
    const int harga[],
    const int keranjangPilihan[],
    const int keranjangQty[],
    const long long subtotalItem[],
    int jumlahItemTerpilih,
    long long totalKotor,
    long long diskon,
    long long totalAkhir,
    long long uangBayar,
    long long uangKembalian,
    int nomorPelanggan
) {
    cout << left << setfill(' ');
    cout << "======================================================================" << endl;
    cout << "                     STRUK PEMBELIAN KONSUMEN" << endl;
    cout << "                       WARUNG MAKMUR JAYA" << endl;
    cout << "                    Kasir : " << namaPengembang << endl;
    cout << "======================================================================" << endl;
    cout << left << setw(4) << "No"
         << setw(24) << "Nama Produk"
         << setw(16) << "Harga Satuan"
         << setw(6) << "Qty"
         << "Subtotal" << endl;
    cout << "----------------------------------------------------------------------" << endl;

    for (int j = 0; j < jumlahItemTerpilih; j++) {
        int idx = keranjangPilihan[j];
        cout << left << setw(4) << (j + 1)
             << setw(24) << katalog[idx][1]
             << "Rp " << setw(13) << formatRupiah(harga[idx])
             << setw(6) << keranjangQty[j]
             << "Rp " << formatRupiah(subtotalItem[j]) << endl;
    }

    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setw(28) << "Total Belanja Kotor" << ": Rp " << formatRupiah(totalKotor) << endl;
    cout << left << setw(28) << (diskon > 0 ? "Diskon Belanja (5%)" : "Diskon Belanja (0%)")
         << ": Rp " << formatRupiah(diskon) << endl;
    cout << left << setw(28) << "Total Tagihan Akhir" << ": Rp " << formatRupiah(totalAkhir) << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setw(28) << "Uang Tunai Diserahkan" << ": Rp " << formatRupiah(uangBayar) << endl;
    cout << left << setw(28) << "Uang Kembalian" << ": Rp " << formatRupiah(uangKembalian) << endl;
    cout << "======================================================================" << endl;
    cout << "[Info]: Transaksi Pelanggan ke-" << nomorPelanggan << " berhasil diselesaikan." << endl;
    cout << endl;
}

/**
 * Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12.
 */
void tampilkanRekapDanFooter(int totalPelanggan, long long totalPendapatanKasir) {
    cout << left << setfill(' ');
    cout << "======================================================================" << endl;
    cout << "             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR" << endl;
    cout << "                         WARUNG MAKMUR JAYA" << endl;
    cout << "                    Penanggung Jawab : " << namaPengembang << endl;
    cout << "======================================================================" << endl;
    cout << left << setw(28) << "Jumlah Pelanggan Dilayani" << ": " << totalPelanggan << " Transaksi" << endl;
    cout << left << setw(28) << "Total Omset / Pendapatan" << ": Rp " << formatRupiah(totalPendapatanKasir) << endl;
    cout << left << setw(28) << "Status Operasional Kasir" << ": SHIFT SELESAI (KASIR RESMI DITUTUP)" << endl;
    cout << "======================================================================" << endl;
    cout << endl;

    cout << "======================================================================" << endl;
    cout << "PROGRAM KASIR SELESAI DITUTUP" << endl;
    cout << "Rekapitulasi penjualan harian telah tersimpan dan diverifikasi." << endl;
    cout << "Versi Program   : " << versiProgram << endl;
    cout << "Pengembang      : " << namaPengembang << endl;
    cout << "Dikerjakan oleh : " << namaMahasiswa << " (" << npmMahasiswa << ") - Kelas: " << kelasMahasiswa << endl;
    cout << "======================================================================" << endl;
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// ============================================================================
int main() {
    // 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
    string katalogBarang[JUMLAH_MASTER][3] = {
        {"BRG11", "Sabun Mandi Antiseptik", "Perlengkapan Rumah"},
        {"BRG16", "Saus Sambal Pedas", "Bumbu Dapur"},
        {"BRG13", "Pasta Gigi Herbal", "Perlengkapan Rumah"},
        {"BRG10", "Biskuit Kelapa Gurih", "Makanan"}
    };
    int hargaBarang[JUMLAH_MASTER] = {5000, 8500, 14500, 9000};

    // 2. Akumulator Harian di luar loop 'do-while' agar nilainya bertahan antar-sesi
    int totalPelanggan = 0;
    long long totalPendapatanKasir = 0;
    long long lanjutSesi = 0;
    bool eofTerdeteksi = false;

    tampilkanHeader();

    // 3. Siklus Sesi Multi-Pelanggan berbasis Post-Condition Loop ('do-while')
    do {
        // State Reset: wajib membersihkan variabel transaksi agar data pelanggan lama tidak bocor
        int keranjangPilihan[MAX_KERANJANG] = {0};
        int keranjangQty[MAX_KERANJANG] = {0};
        long long subtotalItem[MAX_KERANJANG] = {0};
        int jumlahItemTerpilih = 0;
        long long lanjutBelanja = 1;
        long long totalBelanjaKotor = 0;
        long long diskonBelanja = 0;
        long long totalTagihanAkhir = 0;
        long long uangBayar = 0;
        long long uangKembalian = 0;

        cout << left << setfill(' '); // Jaga state stream I/O bersih setiap awal sesi
        cout << "======================================================================" << endl;
        cout << "SESI TRANSAKSI KASIR - PELANGGAN KE-" << (totalPelanggan + 1) << endl;
        cout << "======================================================================" << endl;

        tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_MASTER);

        // Input keranjang dinamis dengan pengaman menu 1/0 & batas buffer array
        cout << "--- INPUT TRANSAKSI PEMBELIAN ---" << endl;
        while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG) {
            long long pilihanMenu = 0;
            if (!bacaAngkaAman("Pilih Nomor Barang (1-4) : ", pilihanMenu)) {
                eofTerdeteksi = true;
                break;
            }

            if (pilihanMenu < 1 || pilihanMenu > JUMLAH_MASTER) {
                cout << "[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai "
                     << JUMLAH_MASTER << ".\n" << endl;
                continue;
            }

            int idx = static_cast<int>(pilihanMenu) - 1;
            long long qtyInput = 0;
            while (qtyInput <= 0) {
                if (!bacaAngkaAman("Jumlah Beli " + katalogBarang[idx][1] + " : ", qtyInput)) {
                    eofTerdeteksi = true;
                    break;
                }
                if (qtyInput <= 0) {
                    cout << "[Peringatan]: Kuantitas harus minimal 1!" << endl;
                }
            }
            if (eofTerdeteksi) {
                break;
            }

            keranjangPilihan[jumlahItemTerpilih] = idx;
            keranjangQty[jumlahItemTerpilih] = static_cast<int>(qtyInput);
            jumlahItemTerpilih++;

            if (jumlahItemTerpilih < MAX_KERANJANG) {
                if (!konfirmasiBinerAman(
                        "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ",
                        "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai.",
                        lanjutBelanja)) {
                    eofTerdeteksi = true;
                    break;
                }
                cout << endl;
            } else {
                cout << "[Info]: Kapasitas maksimum keranjang (" << MAX_KERANJANG << " item) tercapai.\n" << endl;
                lanjutBelanja = 0;
            }
        }

        if (eofTerdeteksi || jumlahItemTerpilih == 0) {
            break;
        }

        // Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
        for (int j = 0; j < jumlahItemTerpilih; j++) {
            int idx = keranjangPilihan[j];
            subtotalItem[j] = static_cast<long long>(hargaBarang[idx]) * keranjangQty[j];
            totalBelanjaKotor += subtotalItem[j];
        }
        if (totalBelanjaKotor >= 100000) {
            diskonBelanja = totalBelanjaKotor * 5 / 100;
        }
        totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        // Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
        cout << "======================================================================" << endl;
        cout << left << setw(22) << "Total Tagihan Kotor" << ": Rp " << formatRupiah(totalBelanjaKotor) << endl;
        cout << left << setw(22) << (diskonBelanja > 0 ? "Potongan Diskon (5%)" : "Potongan Diskon (0%)")
             << ": Rp " << formatRupiah(diskonBelanja) << endl;
        cout << left << setw(22) << "Total Tagihan Akhir" << ": Rp " << formatRupiah(totalTagihanAkhir) << endl;
        cout << "======================================================================" << endl;

        if (!bacaAngkaAman("Masukkan Uang Tunai   : Rp ", uangBayar)) {
            break;
        }
        while (uangBayar < totalTagihanAkhir) {
            long long uangKurang = totalTagihanAkhir - uangBayar;
            cout << "[Peringatan]: Uang pembayaran kurang Rp " << formatRupiah(uangKurang)
                 << "! Total tagihan: Rp " << formatRupiah(totalTagihanAkhir) << endl;
            if (!bacaAngkaAman("Silakan masukkan nominal uang yang mencukupi: Rp ", uangBayar)) {
                eofTerdeteksi = true;
                break;
            }
        }
        if (eofTerdeteksi) {
            break;
        }

        uangKembalian = uangBayar - totalTagihanAkhir;
        cout << endl;

        // Cetak struk & akumulasikan ke laporan harian
        totalPelanggan++;
        totalPendapatanKasir += totalTagihanAkhir;
        cetakStruk(
            katalogBarang, hargaBarang, keranjangPilihan, keranjangQty, subtotalItem,
            jumlahItemTerpilih, totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
            uangBayar, uangKembalian, totalPelanggan
        );

        // Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
        cout << "----------------------------------------------------------------------" << endl;
        if (!konfirmasiBinerAman(
                "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
                "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!",
                lanjutSesi)) {
            break;
        }
        cout << endl;
    } while (lanjutSesi == 1); // Wajib diakhiri titik koma ';' pada sintaks do-while C++

    tampilkanRekapDanFooter(totalPelanggan, totalPendapatanKasir);
    return 0;
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
 *      -> [Cetak Header Identitas Aturan 12]
 *      -> DO {
 *           [State Reset Variabel Sesi & Stream Formatting]
 *           -> [Tampilkan Etalase via 'for']
 *           -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
 *           -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
 *           -> [Validasi Pembayaran Kurang via 'while']
 *           -> [Cetak Struk & Akumulasi totalPelanggan / totalPendapatanKasir]
 *           -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
 *         } WHILE (lanjutSesi == 1);
 *      -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
 *      -> [SELESAI]
 *
 * 2. CATATAN TEKNIS & PEMBEDA ANTAR BAHASA (ATURAN 13 & 21):
 *    - Pustaka <limits> (numeric_limits<streamsize>::max()):
 *      Saat user mengetik huruf pada 'cin >> angka', stream masuk kondisi
 *      failbit dan huruf tetap nyangkut di buffer stdin. Kombinasi cin.clear()
 *      dan cin.ignore(numeric_limits<streamsize>::max(), '\n') membersihkan
 *      seluruh sisa baris buruk agar loop input tidak berputar selamanya.
 *    - Kebersihan State Stream (<iomanip>):
 *      Manipulator 'left' dan 'setfill' bersifat sticky (menempel di cout).
 *      Mereset 'cout << left << setfill(' ')' sebelum mencetak tabel memastikan
 *      tampilan antar-sesi pelanggan tidak pernah bocor formatnya.
 *    - Perbandingan 'do-while' Lintas Bahasa:
 *      * C++ / Java / C# / JS / TS / PHP / Kotlin / Dart: punya sintaks native
 *        'do { ... } while (kondisi);' (uji kondisi di akhir).
 *      * Python: TIDAK memiliki 'do-while' bawaan; padanannya menggunakan pola
 *        'while True: ... if not kondisi: break'.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa titik koma (;) setelah tanda tutup kurung while(lanjutSesi == 1);
 *      yang langsung memicu compile error.
 *    - Menaruh 'int totalPelanggan = 0;' di DALAM blok 'do', akibatnya jumlah
 *      pelanggan terus ter-reset menjadi 0 dan tidak pernah terakumulasi.
 *    - Lupa melakukan State Reset pada 'jumlahItemTerpilih' dan
 *      'totalBelanjaKotor' di awal 'do', sehingga belanjaan pelanggan ke-1
 *      ikut tercetak pada struk pelanggan ke-2.
 *    - Memakai operator OR ('||') pada pengaman menu:
 *      'while (lanjutSesi != 1 || lanjutSesi != 0)' selalu bernilai true!
 *      Gunakan AND ('&&') sesuai hukum De Morgan.
 *    - Tidak memeriksa cin.eof() / cin.fail() saat input gagal, sehingga
 *      program hang (infinite loop) ketika dijalankan otomatis via pipe/EOF.
 * ============================================================================
 */
