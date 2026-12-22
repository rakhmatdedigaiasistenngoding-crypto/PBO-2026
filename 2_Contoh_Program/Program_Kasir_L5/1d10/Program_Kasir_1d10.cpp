/*
 * ============================================================================
 * NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
 * BAHASA         : C++ (Baseline Reference - Standar C++17)
 * PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
 * ============================================================================
 *
 * DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
 * ----------------------------------------------------------------------------
 * Pada versi sebelumnya (1c40), kita sudah belajar percabangan untuk memilih
 * barang, menghitung diskon, dan memproses metode pembayaran. Namun, proses
 * mencetak daftar etalase dan merinci isi keranjang masih ditulis manual baris
 * demi baris per nomor indeks ([0], [1], [2], dst). Bayangkan kalau ada 20
 * barang—kode kita bakal penuh copy-paste yang bikin capek saat maintenance!
 *
 * Di Versi 1d10 ini, kita naik level dengan menerapkan prinsip DRY
 * (Don't Repeat Yourself) memakai perulangan terhitung (Counted Loop: for):
 *   1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
 *   2. Otomatisasi input keranjang tetap (KAPASITAS_KERANJANG = 2) via for-loop.
 *   3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
 *   4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
 *   5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.
 *
 * CATATAN ATURAN 9 (THE MISSING CODE METHOD):
 * ----------------------------------------------------------------------------
 * Contoh program dosen ini sengaja hanya memuat 4 barang master acak
 * (BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
 * dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
 * pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * ----------------------------------------------------------------------------
 * Mengacu pada C++ Core Guidelines & Google C++ Style Guide di proyek PBO 2026:
 *   - UPPER_SNAKE_CASE : Konstanta kompilasi / batas sistem
 *                        (contoh: JUMLAH_BARANG, KAPASITAS_KERANJANG).
 *   - camelCase        : Variabel lokal, array data, parameter, & nama fungsi
 *                        (contoh: katalogBarang, hargaBarang, hitungTotalKeranjang).
 *   - PascalCase       : Disiapkan khusus untuk nama Class saat masuk ke materi
 *                        OOP murni pada Versi 3a mendatang.
 *
 * Kompromi Penamaan Konstanta Template Aturan 12 vs Aturan 4.3:
 *   Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap memakai camelCase alih-alih
 *   UPPER_SNAKE_CASE agar seragam lintas 9 bahasa dan langsung dikenali
 *   mahasiswa sebagai slot biodata yang mudah diisi saat praktikum.
 *
 * KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
 * ----------------------------------------------------------------------------
 *   - C++ berfungsi sebagai tolok ukur (baseline) bagi varian Java, Python,
 *     C#, JS, TS, PHP, Kotlin, dan Dart.
 *   - Struktur Bahasa vs Paradigma: Di C++, fungsi main() dan fungsi pembantu
 *     bisa ditulis langsung secara prosedural tanpa pembungkus class (berbeda
 *     dengan Java atau C# yang mewajibkan pembungkus class secara sintaksis).
 *   - Transisi Istilah PBO: Variabel/array yang berdiri bebas di sini nantinya
 *     berubah menjadi Atribut/Field di dalam Class, sedangkan fungsi prosedural
 *     seperti tampilkanEtalase() akan berubah menjadi Method milik objek.
 * ============================================================================
 */

#include <iomanip>   // Pustaka manipulator I/O (setw, left, right, setfill) untuk merapikan kolom tabel
#include <iostream>  // Pustaka I/O standar C++ (cout, cin, cerr, endl) sebagai antarmuka terminal
#include <limits>    // Pustaka batas tipe data (numeric_limits) untuk membersihkan buffer cin saat error
#include <string>    // Pustaka tipe data teks modern (std::string) beserta helper to_string()

using namespace std; // Membuka namespace std agar cout/string/setw dapat dipanggil lebih ringkas bagi pemula

// ============================================================================
// KONSTANTA KONFIGURASI SISTEM (UPPER_SNAKE_CASE)
// ============================================================================
const int JUMLAH_BARANG = 4;               // Jumlah barang master acak pada baseline dosen
const int KAPASITAS_KERANJANG = 2;         // Kapasitas tetap item belanja yang diproses for-loop
const long long BATAS_MIN_DISKON = 100000; // Ambang minimum total kotor agar berhak mendapat diskon
const int PERSEN_DISKON = 5;               // Besaran diskon standar 5% sesuai spesifikasi 1d10

// ============================================================================
// PROTOTIPE SUBPROGRAM PROSEDURAL (DEKLARASI AWAL AGAR MAIN() RAPI & MODULAR)
// ============================================================================
string formatRupiah(long long nominal);
bool bacaAngkaAman(const string& prompt, int& outNilai);
bool bacaNominalAman(const string& prompt, long long& outNilai);
void tampilkanHeader(const string& namaPengembang,
                     const string& namaMahasiswa,
                     const string& npmMahasiswa,
                     const string& kelasMahasiswa,
                     const string& versiProgram);
void tampilkanEtalase(const string katalogBarang[][3],
                      const long long hargaBarang[],
                      int jumlahBarang);
bool prosesInputKeranjang(const string katalogBarang[][3],
                          int jumlahBarang,
                          int kapasitasKeranjang,
                          int keranjangPilihan[],
                          int keranjangQty[]);
long long hitungTotalKeranjang(const long long hargaBarang[],
                               const int keranjangPilihan[],
                               const int keranjangQty[],
                               long long subtotalItem[],
                               int kapasitasKeranjang);
void tampilkanStruk(const string katalogBarang[][3],
                    const long long hargaBarang[],
                    const int keranjangPilihan[],
                    const int keranjangQty[],
                    const long long subtotalItem[],
                    int kapasitasKeranjang,
                    const string& namaKasir,
                    long long totalBelanjaKotor,
                    long long diskonBelanja,
                    long long totalTagihanAkhir,
                    long long uangBayar,
                    long long uangKembalian);
void tampilkanFooter(const string& namaPengembang,
                     const string& namaMahasiswa,
                     const string& npmMahasiswa,
                     const string& kelasMahasiswa,
                     const string& versiProgram);

// ============================================================================
// FUNGSI UTAMA (ENTRY POINT PROGRAM)
// ============================================================================
int main() {
    // ------------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    //    Variabel template ini wajib tampil di Header & Footer terminal.
    // ------------------------------------------------------------------------
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1d10";

    // ------------------------------------------------------------------------
    // 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - ARRAY STATIS 2D & 1D)
    //    Kolom matriks katalogBarang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
    // ------------------------------------------------------------------------
    const string katalogBarang[JUMLAH_BARANG][3] = {
        {"BRG02", "Gula Pasir Putih",       "Sembako"},
        {"BRG05", "Tepung Terigu Segitiga", "Sembako"},
        {"BRG20", "Air Mineral Galon",      "Minuman"},
        {"BRG07", "Teh Celup Melati",       "Minuman"}
    };
    const long long hargaBarang[JUMLAH_BARANG] = {
        18000, // BRG02
        13000, // BRG05
        20000, // BRG20
        8000   // BRG07
    };

    // Array paralel untuk menyimpan pilihan indeks barang, kuantitas, dan subtotal tiap slot keranjang
    int keranjangPilihan[KAPASITAS_KERANJANG] = {0, 0};
    int keranjangQty[KAPASITAS_KERANJANG]     = {0, 0};
    long long subtotalItem[KAPASITAS_KERANJANG] = {0, 0};

    // ------------------------------------------------------------------------
    // 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
    // ------------------------------------------------------------------------
    tampilkanHeader(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_BARANG);

    // ------------------------------------------------------------------------
    // 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
    // ------------------------------------------------------------------------
    if (!prosesInputKeranjang(katalogBarang, JUMLAH_BARANG, KAPASITAS_KERANJANG,
                              keranjangPilihan, keranjangQty)) {
        return 1; // Keluar dengan kode error non-zero jika input tidak valid atau EOF
    }

    // ------------------------------------------------------------------------
    // 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
    // ------------------------------------------------------------------------
    long long totalBelanjaKotor = hitungTotalKeranjang(
        hargaBarang, keranjangPilihan, keranjangQty, subtotalItem, KAPASITAS_KERANJANG
    );

    // Evaluasi diskon: pakai aritmetika integer (total * 5 / 100) agar presisi bebas galat pembulatan float
    long long diskonBelanja = 0;
    if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
        diskonBelanja = (totalBelanjaKotor * PERSEN_DISKON) / 100;
    }
    long long totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

    // ------------------------------------------------------------------------
    // 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
    // ------------------------------------------------------------------------
    cout << "\n--- PROSES PEMBAYARAN TUNAI ---" << endl;
    cout << "Total Belanja Kotor       : " << formatRupiah(totalBelanjaKotor) << endl;
    cout << "Diskon Belanja (" << PERSEN_DISKON << "%)       : " << formatRupiah(diskonBelanja) << endl;
    cout << "Total Tagihan Akhir       : " << formatRupiah(totalTagihanAkhir) << endl;

    long long uangBayar = 0;
    if (!bacaNominalAman("Masukkan Uang Tunai (Rp)  : ", uangBayar)) {
        return 1; // Keluar aman dengan exit code non-zero saat input gagal/EOF
    }
    if (uangBayar < 0) {
        cerr << "[Error]: Uang tunai tidak boleh bernilai negatif." << endl;
        return 1;
    }
    if (uangBayar < totalTagihanAkhir) {
        cout << "[Info]: Uang tunai kurang sebesar "
             << formatRupiah(totalTagihanAkhir - uangBayar) << "." << endl;
    }

    long long uangKembalian = uangBayar - totalTagihanAkhir;

    // ------------------------------------------------------------------------
    // 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
    // ------------------------------------------------------------------------
    tampilkanStruk(katalogBarang, hargaBarang, keranjangPilihan, keranjangQty,
                   subtotalItem, KAPASITAS_KERANJANG, namaPengembang,
                   totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
                   uangBayar, uangKembalian);
    tampilkanFooter(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    return 0; // Status 0 menandakan seluruh rangkaian transaksi selesai normal tanpa error
}

// ============================================================================
// IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
// ============================================================================

// Memformat bilangan bulat menjadi format mata uang Indonesia, misal 116000 -> "Rp 116.000"
string formatRupiah(long long nominal) {
    bool negatif = (nominal < 0);
    long long nilaiAbs = negatif ? -nominal : nominal;
    string angkaStr = to_string(nilaiAbs); // Mengubah angka ke string agar mudah disisipi pemisah ribuan
    string terformat = "";
    int panjang = static_cast<int>(angkaStr.length()); // static_cast mengubah size_t menjadi int secara eksplisit

    // Loop dari digit paling kiri ke kanan; sisipkan titik jika sisa digit kelipatan 3
    for (int i = 0; i < panjang; i++) {
        terformat += angkaStr[i];
        int sisaDigit = panjang - 1 - i;
        if (sisaDigit > 0 && sisaDigit % 3 == 0) {
            terformat += '.';
        }
    }

    return (negatif ? "Rp -" : "Rp ") + terformat;
}

// Membaca masukan bertipe int dengan pengaman non-numerik dan EOF agar program tidak pernah hang
bool bacaAngkaAman(const string& prompt, int& outNilai) {
    cout << prompt;
    if (!(cin >> outNilai)) {
        if (cin.eof()) {
            cerr << "\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca." << endl;
            return false;
        }
        cin.clear();                                         // Menghapus flag fail pada stream cin
        cin.ignore(numeric_limits<streamsize>::max(), '\n'); // Membuang sisa karakter sampah hingga newline
        cerr << "[Error]: Input tidak valid! Harap masukkan angka bulat." << endl;
        return false;
    }
    return true;
}

// Membaca masukan bertipe long long (nominal uang) secara aman terhadap non-numerik dan EOF
bool bacaNominalAman(const string& prompt, long long& outNilai) {
    cout << prompt;
    if (!(cin >> outNilai)) {
        if (cin.eof()) {
            cerr << "\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca." << endl;
            return false;
        }
        cin.clear();
        cin.ignore(numeric_limits<streamsize>::max(), '\n');
        cerr << "[Error]: Nominal pembayaran tidak valid! Harap masukkan angka." << endl;
        return false;
    }
    return true;
}

// Mencetak Header awal program lengkap dengan identitas Aturan 12
void tampilkanHeader(const string& namaPengembang,
                     const string& namaMahasiswa,
                     const string& npmMahasiswa,
                     const string& kelasMahasiswa,
                     const string& versiProgram) {
    ios stateAwal(nullptr);
    stateAwal.copyfmt(cout); // Simpan format stream agar state setfill/alignment tidak bocor ke blok lain

    cout << setfill('=') << setw(70) << "" << setfill(' ') << endl; // Cetak garis 70 '=' lalu reset fill ke spasi
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR " << versiProgram << endl;
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Programmer : " << namaMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << setfill('=') << setw(70) << "" << setfill(' ') << endl;

    cout.copyfmt(stateAwal); // Kembalikan state stream persis seperti sebelum fungsi dipanggil
}

// Menelusuri array katalogBarang menggunakan for-loop (konsep DRY: tulis pola 1x, ulang N kali)
void tampilkanEtalase(const string katalogBarang[][3],
                      const long long hargaBarang[],
                      int jumlahBarang) {
    ios stateAwal(nullptr);
    stateAwal.copyfmt(cout);

    cout << "\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---" << endl;
    cout << setfill('-') << setw(70) << "" << setfill(' ') << endl;
    cout << left
         << setw(4)  << "No"
         << setw(8)  << "Kode"
         << setw(26) << "Nama Produk"
         << setw(14) << "Kategori"
         << setw(18) << "Harga" << endl;
    cout << setfill('-') << setw(70) << "" << setfill(' ') << endl;

    // Counted loop: berjalan dari indeks 0 sampai (jumlahBarang - 1) agar terhindar dari Off-By-One Error
    for (int i = 0; i < jumlahBarang; i++) {
        cout << left
             << setw(4)  << (i + 1)
             << setw(8)  << katalogBarang[i][0]
             << setw(26) << katalogBarang[i][1]
             << setw(14) << katalogBarang[i][2]
             << setw(18) << formatRupiah(hargaBarang[i]) << endl;
    }

    cout << setfill('-') << setw(70) << "" << setfill(' ') << endl;
    cout << "[Info]: " << jumlahBarang << " produk berhasil dimuat ke etalase secara otomatis via for-loop." << endl;

    cout.copyfmt(stateAwal);
}

// Mengumpulkan pilihan barang & kuantitas pelanggan sebanyak KAPASITAS_KERANJANG via for-loop
bool prosesInputKeranjang(const string katalogBarang[][3],
                          int jumlahBarang,
                          int kapasitasKeranjang,
                          int keranjangPilihan[],
                          int keranjangQty[]) {
    cout << "\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: " << kapasitasKeranjang << " ITEM BELANJA) ---" << endl;

    for (int j = 0; j < kapasitasKeranjang; j++) {
        int nomorPilihan = 0;
        string promptPilih = "Pilih Nomor Barang ke-" + to_string(j + 1)
                           + " (1-" + to_string(jumlahBarang) + ") : ";

        if (!bacaAngkaAman(promptPilih, nomorPilihan)) {
            return false;
        }
        if (nomorPilihan < 1 || nomorPilihan > jumlahBarang) {
            cerr << "[Error]: Nomor barang " << nomorPilihan << " di luar rentang menu (1-"
                 << jumlahBarang << ")." << endl;
            return false;
        }

        int idx = nomorPilihan - 1; // Konversi nomor menu (mulai 1) ke indeks array C++ (mulai 0)
        keranjangPilihan[j] = idx;

        int qty = 0;
        string promptQty = "Jumlah Beli " + katalogBarang[idx][1] + " : ";
        if (!bacaAngkaAman(promptQty, qty)) {
            return false;
        }
        if (qty <= 0) {
            cerr << "[Error]: Jumlah beli harus lebih besar dari 0." << endl;
            return false;
        }
        keranjangQty[j] = qty;
    }

    return true;
}

// Menghitung subtotal tiap item keranjang sekaligus mengakumulasi totalBelanjaKotor via for-loop
long long hitungTotalKeranjang(const long long hargaBarang[],
                               const int keranjangPilihan[],
                               const int keranjangQty[],
                               long long subtotalItem[],
                               int kapasitasKeranjang) {
    long long totalBelanjaKotor = 0; // Accumulator variable: wajib diinisialisasi 0 sebelum loop!

    for (int j = 0; j < kapasitasKeranjang; j++) {
        int idx = keranjangPilihan[j];
        subtotalItem[j] = static_cast<long long>(keranjangQty[j]) * hargaBarang[idx];
        totalBelanjaKotor += subtotalItem[j]; // Operator += menambah nilai accumulator di tiap iterasi
    }

    return totalBelanjaKotor;
}

// Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang
void tampilkanStruk(const string katalogBarang[][3],
                    const long long hargaBarang[],
                    const int keranjangPilihan[],
                    const int keranjangQty[],
                    const long long subtotalItem[],
                    int kapasitasKeranjang,
                    const string& namaKasir,
                    long long totalBelanjaKotor,
                    long long diskonBelanja,
                    long long totalTagihanAkhir,
                    long long uangBayar,
                    long long uangKembalian) {
    ios stateAwal(nullptr);
    stateAwal.copyfmt(cout);

    cout << "\n" << setfill('=') << setw(70) << "" << setfill(' ') << endl;
    cout << "                     STRUK PEMBELIAN KONSUMEN" << endl;
    cout << "                       WARUNG MAKMUR JAYA" << endl;
    cout << "                    Kasir : " << namaKasir << endl;
    cout << setfill('=') << setw(70) << "" << setfill(' ') << endl;
    cout << left
         << setw(4)  << "No"
         << setw(26) << "Nama Produk"
         << setw(16) << "Harga"
         << setw(6)  << "Qty"
         << setw(18) << "Subtotal" << endl;
    cout << setfill('-') << setw(70) << "" << setfill(' ') << endl;

    for (int j = 0; j < kapasitasKeranjang; j++) {
        int idx = keranjangPilihan[j];
        cout << left
             << setw(4)  << (j + 1)
             << setw(26) << katalogBarang[idx][1]
             << setw(16) << formatRupiah(hargaBarang[idx])
             << setw(6)  << keranjangQty[j]
             << setw(18) << formatRupiah(subtotalItem[j]) << endl;
    }

    cout << setfill('-') << setw(70) << "" << setfill(' ') << endl;
    cout << "Total Belanja Kotor       : " << formatRupiah(totalBelanjaKotor) << endl;
    cout << "Diskon Belanja (" << PERSEN_DISKON << "%)       : " << formatRupiah(diskonBelanja) << endl;
    cout << "Total Tagihan Akhir       : " << formatRupiah(totalTagihanAkhir) << endl;
    cout << setfill('-') << setw(70) << "" << setfill(' ') << endl;
    cout << "Uang Tunai Diserahkan     : " << formatRupiah(uangBayar) << endl;
    cout << "Uang Kembalian            : " << formatRupiah(uangKembalian) << endl;
    cout << setfill('=') << setw(70) << "" << setfill(' ') << endl;

    cout.copyfmt(stateAwal);
}

// Mencetak Footer penutup program dengan seluruh identitas Aturan 12
void tampilkanFooter(const string& namaPengembang,
                     const string& namaMahasiswa,
                     const string& npmMahasiswa,
                     const string& kelasMahasiswa,
                     const string& versiProgram) {
    ios stateAwal(nullptr);
    stateAwal.copyfmt(cout);

    cout << "\n" << setfill('=') << setw(70) << "" << setfill(' ') << endl;
    cout << "PROGRAM TRANSAKSI SELESAI (" << versiProgram << ")" << endl;
    cout << "Terima kasih atas kunjungan Anda di Warung Makmur Jaya!" << endl;
    cout << "Pengembang      : " << namaPengembang << endl;
    cout << "Dikerjakan oleh : " << namaMahasiswa << " (" << npmMahasiswa
         << ") - Kelas: " << kelasMahasiswa << endl;
    cout << setfill('=') << setw(70) << "" << setfill(' ') << endl;

    cout.copyfmt(stateAwal);
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
 *    [Mulai]
 *       |--> Inisialisasi konstanta, identitas Aturan 12, & array katalog 4 barang
 *       |--> tampilkanHeader()  : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
 *       |--> tampilkanEtalase() : for (i = 0 .. 3) cetak 4 barang acak otomatis
 *       |--> prosesInputKeranjang() : for (j = 0 .. 1) input pilihan & qty + validasi EOF/range
 *       |--> hitungTotalKeranjang() : for (j = 0 .. 1) hitung subtotalItem[j] & akumulasi total
 *       |--> Evaluasi Diskon    : totalBelanjaKotor >= 100.000 ? diskon 5% : 0
 *       |--> Input Uang Bayar   : bacaNominalAman() + hitung uangKembalian
 *       |--> tampilkanStruk()   : for (j = 0 .. 1) cetak item struk + ringkasan bayar
 *       |--> tampilkanFooter()  : Cetak penutup & watermark identitas lengkap
 *    [Selesai (return 0)]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA BAHASA (ATURAN 13)
 *    a) <iostream> & <limits>:
 *       - std::cin memakai buffer internal. Saat user salah mengetik huruf pada
 *         variabel bertipe int/long long, cin masuk ke state failbit sehingga
 *         pembacaan berikutnya otomatis dilewati. Kombinasi cin.clear() +
 *         cin.ignore(numeric_limits<streamsize>::max(), '\n') mereset status
 *         stream dan menguras baris input yang rusak.
 *       - Pemeriksaan cin.eof() wajib dilakukan agar ketika stdin ditutup atau
 *         berasal dari file/pipe yang terpotong, program berhenti anggun (exit 1).
 *    b) <iomanip> & Kebersihan State Stream:
 *       - Manipulator seperti std::setw(N) hanya berlaku untuk 1 operasi output
 *         berikutnya, TETAPI std::left, std::right, dan std::setfill('=') bersifat
 *         persisten (menempel terus sampai diubah lagi!).
 *       - Oleh karena itu, kode ini membungkus tampilan tabel dengan snapshot
 *         stateAwal.copyfmt(cout) dan selalu mereset setfill(' ') agar format
 *         tabel tidak "bocor" merusak sesi atau baris cetak lainnya.
 *    c) Array Statis C++ vs Bahasa Lain (termasuk Kompatibilitas C# 5):
 *       - Array C++ `katalogBarang[4][3]` dialokasikan kontinu di stack memory
 *         dengan ukuran tetap saat kompilasi (compile-time).
 *       - Pada terjemahan ke C# 5 nantinya, array 2D persegi panjang ditulis
 *         `string[,] katalogBarang = new string[4, 3]` (atau jagged array),
 *         dengan interpolasi string masih memakai `string.Format` / `+` (karena
 *         interpolasi `$"..."` baru hadir di C# 6, bukan C# 5).
 *    d) Aritmetika Diskon Integer vs Floating-Point:
 *       - Menghitung 5% dengan `(totalBelanjaKotor * 5) / 100` memakai tipe
 *         `long long` menghindari galat presisi IEEE-754 floating point yang
 *         sering memotong Rp 1 akibat konversi biner pecahan 0.05.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
 *    a) Off-By-One Error (OBOE):
 *       Menulis `for (int i = 0; i <= JUMLAH_BARANG; i++)` akan mengakses
 *       indeks ke-4 (`katalogBarang[4]`), padahal indeks valid array berukuran 4
 *       hanyalah 0, 1, 2, dan 3. Di C++, ini memicu Undefined Behavior (crash
 *       atau membaca memori acak tanpa pesan error yang ramah seperti Java).
 *    b) Lupa Inisialisasi Accumulator (`totalBelanjaKotor = 0`):
 *       Variabel lokal di stack C++ TIDAK otomatis bernilai 0. Jika lupa
 *       diisi 0, isinya adalah nilai sampah memori (garbage value).
 *    c) Lupa Offset Indeks Menu (`nomorPilihan - 1`):
 *       Manusia menghitung menu mulai dari 1, sedangkan array C++ selalu mulai
 *       dari 0. Selalu kurangi 1 sebelum dipakai mengakses array.
 *    d) State setfill('=') Bocor:
 *       Memakai `setfill('=') << setw(70) << ""` tanpa mengembalikan `setfill(' ')`
 *       akan membuat seluruh kolom `setw` berikutnya terisi tanda `'='` alih-alih spasi.
 * ============================================================================
 */
