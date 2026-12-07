/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline)
 * Target UI    : Qt Framework (Desktop Industri / Point of Sales)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d21:
 * Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
 * kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
 * 1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
 *    biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
 * 2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
 *    'while (lanjutBelanja != 1 && lanjutBelanja != 0)' untuk menolak angka
 *    selain 1 dan 0 secara berulang hingga valid.
 * 3. Mempertahankan validasi kuantitas positif ('while (qtyInput <= 0)') dan
 *    validasi pembayaran kurang ('while (uangBayar < totalTagihanAkhir)').
 * 4. Menjaga keamanan aliran input ('cin') terhadap input non-numerik dan EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES - NL.10):
 * - Variabel lokal & parameter/fungsi : camelCase (contoh: lanjutBelanja,
 *   nomorPilihan, totalBelanjaKotor, bacaAngka).
 * - Konstanta ukuran/konfigurasi      : UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER,
 *   MAX_KERANJANG, BATAS_DISKON).
 * - Nama Class/Struct (mulai Versi 3a): PascalCase (belum dipakai di versi ini).
 * - Kompromi Template Aturan 12 vs 4.3: Variabel identitas template
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *   sengaja ditulis dalam camelCase meskipun bertipe 'const string', agar
 *   konsisten sebagai slot biodata siap-isi lintas 9 bahasa (Aturan 12) dan
 *   mudah dikenali pemula dibanding UPPER_SNAKE_CASE (Aturan 4.3).
 *
 * CATATAN PARADIGMA & TRANSISI PBO (ATURAN 2 & 13):
 * - Program ini masih menggunakan paradigma PROSEDURAL (belum memakai Class
 *   atau Object OOP!). Data disimpan dalam array primitif paralel, bukan
 *   atribut di dalam class, dan helper 'bacaAngka' adalah fungsi prosedural
 *   independen, bukan method milik objek.
 * - Bahasa C++ menjadi tolok ukur komparasi (baseline) untuk versi Java,
 *   Python, JS, TS, PHP, C#, Kotlin, dan Dart pada studi kasus yang sama.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
 *   (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
 */

#include <iomanip>  // Aturan 21: Pustaka manipulator format kolom (setw, left, right, setfill)
#include <iostream> // Aturan 21: Pustaka aliran I/O standar terminal (cin, cout, endl)
#include <limits>   // Aturan 21: Pustaka batas tipe numerik (numeric_limits<streamsize>::max()) untuk flush buffer input salah
#include <string>   // Aturan 21: Pustaka tipe teks STL C++ (std::string)

using namespace std;

/**
 * Fungsi prosedural pembantu untuk membaca bilangan bulat dari terminal secara aman.
 * Mencegah infinite loop jika user mengetik huruf/simbol atau jika stream EOF tercapai.
 */
bool bacaAngka(int& targetNilai) {
    if (cin >> targetNilai) {
        return true;
    }
    if (cin.eof()) {
        return false;
    }
    // Bersihkan bendera error (failbit) dan buang sisa karakter invalid hingga newline
    cin.clear();
    cin.ignore(numeric_limits<streamsize>::max(), '\n');
    return false;
}

int main() {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
    // ========================================================================
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1d21";

    // ========================================================================
    // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    // ========================================================================
    // Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
    const int JUMLAH_MASTER = 4;

    // Matriks 2D [Kode SKU, Nama Produk, Kategori] untuk 4 barang master acak
    string katalogBarang[JUMLAH_MASTER][3] = {
        {"BRG06", "Kopi Bubuk Mantap", "Minuman"},       // No. 6 (Genap)
        {"BRG17", "Kecap Manis Kental", "Bumbu Dapur"},  // No. 17 (Ganjil)
        {"BRG04", "Telur Ayam Negeri", "Sembako"},       // No. 4 (Genap)
        {"BRG09", "Mie Instan Kari Ayam", "Makanan"}     // No. 9 (Ganjil)
    };

    // Array 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan katalogBarang
    int hargaBarang[JUMLAH_MASTER] = {
        11000, // Harga BRG06 - Kopi Bubuk Mantap
        11500, // Harga BRG17 - Kecap Manis Kental
        28000, // Harga BRG04 - Telur Ayam Negeri
        3500   // Harga BRG09 - Mie Instan Kari Ayam
    };

    // ========================================================================
    // 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR (" << versiProgram << ")" << endl;
    cout << "Praktikum Pemrograman Berorientasi Objek 2026/2027" << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << "PENGEMBANG      : " << namaPengembang << endl;
    cout << "KELAS           : " << kelasMahasiswa << endl;
    cout << "NPM             : " << npmMahasiswa << endl;
    cout << "NAMA MAHASISWA  : " << namaMahasiswa << endl;
    cout << "======================================================================" << endl;
    cout << endl;

    // ========================================================================
    // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    // ========================================================================
    cout << "DAFTAR PRODUK PILIHAN DI ETALASE:" << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setfill(' ')
         << setw(4)  << "No"
         << setw(8)  << "Kode"
         << setw(24) << "Nama Produk"
         << setw(14) << "Kategori"
         << "Harga Satuan" << endl;
    cout << "----------------------------------------------------------------------" << endl;

    for (int i = 0; i < JUMLAH_MASTER; i++) {
        cout << left << setfill(' ')
             << setw(4)  << (i + 1)
             << setw(8)  << katalogBarang[i][0]
             << setw(24) << katalogBarang[i][1]
             << setw(14) << katalogBarang[i][2]
             << "Rp " << hargaBarang[i] << endl;
    }
    // Kembalikan state stream ke default agar perataan tidak bocor ke sesi lain
    cout << right << setfill(' ');
    cout << "----------------------------------------------------------------------" << endl;
    cout << "[Info]: " << JUMLAH_MASTER << " Produk berhasil dimuat ke etalase secara otomatis." << endl;
    cout << endl;

    // ========================================================================
    // 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
    // ========================================================================
    // Pakai array statis (buffer 10 item untuk template dosen; belum pakai vector/class)
    const int MAX_KERANJANG = 10;
    int keranjangPilihan[MAX_KERANJANG];
    int keranjangQty[MAX_KERANJANG];
    int subtotalItem[MAX_KERANJANG];

    int jumlahItemTerpilih = 0;
    int lanjutBelanja = 1; // Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

    cout << "--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---" << endl;
    while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG) {
        int nomorPilihan = 0;
        cout << "Pilih Nomor Barang di Etalase (1-" << JUMLAH_MASTER << ") : ";
        if (!bacaAngka(nomorPilihan)) {
            if (cin.eof()) {
                cout << "\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai." << endl;
                return 1;
            }
            cout << "[Peringatan]: Pilihan nomor barang harus berupa angka!" << endl << endl;
        } else if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_MASTER) {
            // Cek apakah nomor barang berada pada rentang etalase 1..JUMLAH_MASTER
            int idx = nomorPilihan - 1;

            // Validasi kuantitas positif via 'while' loop: tolak 0 atau minus
            int qtyInput = 0;
            while (qtyInput <= 0) {
                cout << "Jumlah Beli " << katalogBarang[idx][1] << " : ";
                if (!bacaAngka(qtyInput)) {
                    if (cin.eof()) {
                        cout << "\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas." << endl;
                        return 1;
                    }
                    qtyInput = 0;
                    cout << "[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!" << endl;
                } else if (qtyInput <= 0) {
                    cout << "[Peringatan]: Kuantitas harus minimal 1!" << endl;
                }
            }

            // Simpan pilihan barang & kuantitas yang valid ke keranjang statis
            keranjangPilihan[jumlahItemTerpilih] = idx;
            keranjangQty[jumlahItemTerpilih] = qtyInput;
            jumlahItemTerpilih++;

            // Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
            if (jumlahItemTerpilih < MAX_KERANJANG) {
                cout << "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ";
                if (!bacaAngka(lanjutBelanja)) {
                    if (cin.eof()) {
                        cout << "\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu." << endl;
                        return 1;
                    }
                    lanjutBelanja = -1; // Paksa masuk Menu Guarding agar user input ulang
                }

                // Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
                while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                    cout << "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ";
                    if (!bacaAngka(lanjutBelanja)) {
                        if (cin.eof()) {
                            cout << "\n[Peringatan]: Input berakhir (EOF) pada validasi menu." << endl;
                            return 1;
                        }
                        lanjutBelanja = -1;
                    }
                }
                cout << endl;
            } else {
                cout << "[Info]: Batas maksimum buffer keranjang (" << MAX_KERANJANG << " item) telah tercapai!" << endl;
                lanjutBelanja = 0;
                cout << endl;
            }
        } else {
            cout << "[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi." << endl << endl;
        }
    }

    cout << "[Info]: Pengisian keranjang belanja selesai. Total " << jumlahItemTerpilih << " jenis barang dipilih." << endl;
    cout << endl;

    // ========================================================================
    // 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
    // ========================================================================
    const int BATAS_DISKON = 100000;
    const int PERSEN_DISKON = 5;

    int totalBelanjaKotor = 0;
    for (int j = 0; j < jumlahItemTerpilih; j++) {
        int idx = keranjangPilihan[j];
        subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
        totalBelanjaKotor += subtotalItem[j];
    }

    int diskonBelanja = 0;
    if (totalBelanjaKotor >= BATAS_DISKON) {
        // Pakai aritmetika integer agar presisi tanpa galat pembulatan float
        diskonBelanja = (totalBelanjaKotor * PERSEN_DISKON) / 100;
    }
    int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

    // ========================================================================
    // 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "Total Tagihan Kotor   : Rp " << totalBelanjaKotor << endl;
    cout << "Potongan Diskon (5%)  : Rp " << diskonBelanja << endl;
    cout << "Total Tagihan Akhir   : Rp " << totalTagihanAkhir << endl;
    cout << "======================================================================" << endl;

    int uangBayar = -1;
    cout << "Masukkan Uang Tunai   : Rp ";
    while (!bacaAngka(uangBayar)) {
        if (cin.eof()) {
            cout << "\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran." << endl;
            return 1;
        }
        cout << "[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp ";
    }

    // Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
    while (uangBayar < totalTagihanAkhir) {
        int uangKurang = totalTagihanAkhir - uangBayar;
        cout << "[Peringatan]: Uang pembayaran kurang Rp " << uangKurang << "! Total tagihan: Rp " << totalTagihanAkhir << endl;
        cout << "Silakan masukkan nominal uang yang mencukupi: Rp ";
        if (!bacaAngka(uangBayar)) {
            if (cin.eof()) {
                cout << "\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran." << endl;
                return 1;
            }
            uangBayar = 0; // Reset ke 0 agar loop kurang bayar meminta nominal valid
            cout << "[Peringatan]: Nominal harus berupa angka bulat!" << endl;
        }
    }

    int uangKembalian = uangBayar - totalTagihanAkhir;
    cout << endl;

    // ========================================================================
    // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "                     STRUK PEMBELIAN KONSUMEN" << endl;
    cout << "                       WARUNG MAKMUR JAYA" << endl;
    cout << "                    Kasir : " << namaPengembang << endl;
    cout << "======================================================================" << endl;
    cout << left << setfill(' ')
         << setw(4)  << "No"
         << setw(24) << "Nama Produk"
         << setw(16) << "Harga Satuan"
         << setw(6)  << "Qty"
         << "Subtotal" << endl;
    cout << "----------------------------------------------------------------------" << endl;

    for (int j = 0; j < jumlahItemTerpilih; j++) {
        int idx = keranjangPilihan[j];
        cout << left << setfill(' ')
             << setw(4)  << (j + 1)
             << setw(24) << katalogBarang[idx][1]
             << "Rp " << setw(13) << hargaBarang[idx]
             << setw(6)  << keranjangQty[j]
             << "Rp " << subtotalItem[j] << endl;
    }

    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setfill(' ')
         << setw(28) << "Total Belanja Kotor"   << ": Rp " << totalBelanjaKotor << endl;
    cout << setw(28) << "Diskon Belanja (5%)"   << ": Rp " << diskonBelanja << endl;
    cout << setw(28) << "Total Tagihan Akhir"   << ": Rp " << totalTagihanAkhir << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << setw(28) << "Uang Tunai Diserahkan" << ": Rp " << uangBayar << endl;
    cout << setw(28) << "Uang Kembalian"        << ": Rp " << uangKembalian << endl;
    cout << right << setfill(' ');
    cout << "======================================================================" << endl;
    cout << endl;

    // ========================================================================
    // 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "PROGRAM TRANSAKSI SELESAI (" << versiProgram << ")" << endl;
    cout << "Data transaksi ini divalidasi dan dioperasikan oleh:" << endl;
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Mahasiswa  : " << namaMahasiswa << " (" << npmMahasiswa << ") - Kelas " << kelasMahasiswa << endl;
    cout << "======================================================================" << endl;

    return 0;
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Identitas & 4 Data Master] -> [Cetak Header Identitas]
 *    -> [Cetak Etalase via 'for']
 *    -> [Loop Keranjang: while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)]
 *         |-> [Input Nomor Barang (1-4) + Guard Input Non-Numerik/EOF]
 *         |-> [Validasi Kuantitas: while (qtyInput <= 0)]
 *         |-> [Simpan Item ke Array Keranjang Statis]
 *         |-> [Fast-Key 1/0 + Menu Guarding: while (lanjutBelanja != 1 && lanjutBelanja != 0)]
 *    -> [Akumulasi Total Kotor & Diskon 5% (>= Rp 100.000)]
 *    -> [Validasi Kurang Bayar: while (uangBayar < totalTagihanAkhir)]
 *    -> [Cetak Struk Belanja via 'for'] -> [Cetak Footer Identitas] -> [Selesai]
 *
 * 2. CATATAN TEKNIS & KARAKTERISTIK C++ PADA VERSI 1d21:
 *    - Numeric Sentinel (1/0): Mengubah tipe pilihan konfirmasi dari 'char'
 *      menjadi 'int' menghilangkan isu huruf kapital ('Y'/'y') dan mempercepat
 *      entri via Numpad. Nilai 1 dan 0 adalah fondasi logika biner (True/False).
 *    - Short-Circuit Evaluation: Pada kondisi '(lanjutBelanja == 1 &&
 *      jumlahItemTerpilih < MAX_KERANJANG)', jika 'lanjutBelanja == 1' bernilai
 *      false (0), C++ langsung menghentikan loop tanpa mengevaluasi sisi kanan.
 *    - Input Sanitization (<limits>): Ketika 'cin >> int' menerima huruf, flag
 *      'failbit' aktif dan karakter salah tetap tertinggal di buffer stdin.
 *      Tanpa 'cin.clear()' dan 'cin.ignore(numeric_limits<streamsize>::max(), "\n")',
 *      perulangan 'while' akan berputar tanpa henti (infinite loop).
 *    - Stream State Isolation (<iomanip>): Manipulator 'left' dan 'setfill'
 *      bersifat sticky (menempel di cout). Mereset dengan 'right << setfill(" ")'
 *      setelah tabel memastikan format tidak bocor ke blok output lain.
 *
 * 3. DEEP-DIVE PUSTAKA YANG DIGUNAKAN (ATURAN 21):
 *    - <iostream> : Menyediakan objek stream global (std::cin, std::cout) yang
 *      terhubung ke stdin/stdout sistem operasi melalui buffer internal.
 *    - <iomanip>  : Kepanjangan dari "Input/Output Manipulators". 'setw(n)'
 *      bersifat one-shot (hanya berlaku untuk 1 item output berikutnya),
 *      sedangkan 'left'/'right'/'setfill(c)' bersifat sticky (persisten).
 *    - <limits>   : Menyediakan template 'std::numeric_limits<T>' untuk
 *      mengetahui kapasitas tipe pada arsitektur target; dipakai bersama
 *      'std::streamsize' agar 'cin.ignore' membuang seluruh baris invalid.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Jebakan Logika De Morgan pada Menu Guarding: Menulis
 *      'while (lanjutBelanja != 1 || lanjutBelanja != 0)' memakai operator OR (||).
 *      Ekspresi itu SELALU benar (karena angka 1 tetap != 0, dan 0 tetap != 1),
 *      sehingga menyebabkan infinite loop! Operator yang benar adalah AND (&&).
 *    - Mengabaikan 'cin.fail()' dan 'cin.eof()': Jika pengguna menekan huruf
 *      atau stream tertutup mendadak, loop validasi bisa macet selamanya.
 *    - Memakai 'continue' atau 'break' sembarangan untuk keluar dari validasi
 *      menu: Biasakan mengandalkan kondisi boolean header 'while' agar alur
 *      mudah ditelusuri dan diuji.
 * ============================================================================
 */
