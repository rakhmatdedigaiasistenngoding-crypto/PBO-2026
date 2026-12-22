/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline)
 * Target UI    : Qt Framework (Desktop Industri / Point of Sales)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
 * terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
 * EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
 * 1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
 *    kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
 * 2. Validasi kuantitas pembelian ('while (qtyInput <= 0)') agar kasir tidak
 *    lolos menginput angka nol atau negatif.
 * 3. Validasi pembayaran tunai bertingkat ('while (uangBayar < totalTagihanAkhir)')
 *    untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
 * 4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
 * 5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.
 *
 * PEDAGOGICAL DESIGN: MENGAPA BERALIH KE 'while' LOOP?
 * - 'for' loop cocok ketika jumlah putaran PASTI sejak awal (misal mencetak 4
 *   barang di etalase).
 * - 'while' loop wajib dipakai saat jumlah putaran TIDAK BISA DITEBAK di awal,
 *   seperti berapa kali pelanggan merogoh dompet untuk menambah uang yang kurang
 *   atau berapa jenis barang yang ingin dibeli sebelum menekan 'T'.
 *
 * STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES NL.10) & KOMPROMI ATURAN 12:
 * - Menurut C++ Core Guidelines, variabel lokal dan fungsi memakai 'camelCase'
 *   (contoh: jumlahItemTerpilih, totalBelanjaKotor, uangBayar), sedangkan
 *   konstanta program lazim memakai 'UPPER_SNAKE_CASE' (JUMLAH_BARANG,
 *   MAX_KERANJANG).
 * - Catatan Kompromi Penamaan Template Aturan 12 vs 4.3: Variabel identitas
 *   template ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') dideklarasikan memakai 'const string' dengan gaya 'camelCase'
 *   mengikuti kontrak nama template Aturan 12 agar konsisten lintas 9 bahasa dan
 *   mudah diidentifikasi mahasiswa saat mengisi watermark identitas.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
 * - Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
 *   BRG01, BRG14) dalam urutan non-sekuensial.
 * - Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya secara mandiri pada tugas praktikum.
 * - Paradigma masih PROSEDURAL murni di dalam 'main()' (BELUM memakai Class OOP
 *   atau fungsi terpisah buatan sendiri).
 * ============================================================================
 */

#include <iostream> // Pustaka standar aliran I/O terminal (cin, cout, endl)
#include <string>   // Pustaka objek teks STL C++ (std::string)
#include <iomanip>  // Pustaka manipulator format kolom (setw, left, right, setfill)
#include <limits>   // Baru di 1d20: batas tipe numerik (numeric_limits) untuk pemulihan buffer cin

using namespace std;

int main() {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    // ========================================================================
    // Kompromi Aturan 12 vs 4.3: Memakai 'const string' dengan identifier
    // camelCase persis sesuai kontrak template Aturan 12 agar nilai tidak
    // berubah selama eksekusi sekaligus patuh pada template lintas bahasa.
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1d20";

    // ========================================================================
    // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    // ========================================================================
    // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
    // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
    const int JUMLAH_BARANG = 4;

    // Matriks Array 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
    string katalogBarang[JUMLAH_BARANG][3] = {
        {"BRG03", "Minyak Goreng Sawit", "Sembako"},
        {"BRG08", "Susu Kental Manis", "Minuman"},
        {"BRG01", "Beras Ramos", "Sembako"},
        {"BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga"}
    };

    // Array 1D paralel untuk harga satuan barang (dalam Rupiah)
    int hargaBarang[JUMLAH_BARANG] = {
        35000, // Harga BRG03 - Minyak Goreng Sawit
        12500, // Harga BRG08 - Susu Kental Manis
        75000, // Harga BRG01 - Beras Ramos
        19500  // Harga BRG14 - Deterjen Bubuk Bersih
    };

    // ========================================================================
    // 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR " << versiProgram << endl;
    cout << "Praktikum Pemrograman Berorientasi Objek 2026/2027" << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Nama       : " << namaMahasiswa << endl;
    cout << "======================================================================" << endl;
    cout << endl;

    // ========================================================================
    // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    // ========================================================================
    // 'for' tetap ideal di sini karena jumlah master etalase sudah pasti = 4.
    cout << "DAFTAR PRODUK PILIHAN DI ETALASE:" << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setw(4)  << "No"
         << setw(8)  << "Kode"
         << setw(25) << "Nama Produk"
         << setw(15) << "Kategori"
         << "Harga Satuan" << endl;
    cout << "----------------------------------------------------------------------" << endl;

    for (int i = 0; i < JUMLAH_BARANG; i++) {
        cout << left << setw(4)  << (i + 1)
             << setw(8)  << katalogBarang[i][0]
             << setw(25) << katalogBarang[i][1]
             << setw(15) << katalogBarang[i][2]
             << "Rp " << hargaBarang[i] << endl;
    }
    cout << "----------------------------------------------------------------------" << endl;
    // Kembalikan state stream ke default agar perataan & fill tidak bocor ke sesi lain
    cout << setfill(' ') << right;
    cout << "[Info]: " << JUMLAH_BARANG << " Produk berhasil dimuat ke etalase secara otomatis." << endl;
    cout << endl;

    // ========================================================================
    // 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
    // ========================================================================
    // Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
    // kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
    const int MAX_KERANJANG = 10;
    int keranjangPilihan[MAX_KERANJANG]; // Menyimpan indeks barang (0..JUMLAH_BARANG-1)
    int keranjangQty[MAX_KERANJANG];     // Menyimpan kuantitas beli per item
    int subtotalItem[MAX_KERANJANG];     // Menyimpan subtotal harga per item

    int jumlahItemTerpilih = 0;
    char tambahLagi = 'Y';

    cout << "--- INPUT TRANSAKSI KERANJANG BELANJA ---" << endl;
    while ((tambahLagi == 'Y' || tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG)) {
        int nomorPilihan = 0;
        cout << "Pilih Nomor Barang di Etalase (1-" << JUMLAH_BARANG << ") : ";

        // Pengaman stream input: cegah infinite loop jika user mengetik huruf atau EOF
        if (!(cin >> nomorPilihan)) {
            if (cin.eof()) {
                cout << "\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan." << endl;
                break;
            }
            cin.clear(); // Reset flag error pada cin
            cin.ignore(numeric_limits<streamsize>::max(), '\n'); // Buang sisa karakter salah di buffer
            cout << "[Peringatan]: Pilihan harus berupa angka! Silakan ulangi." << endl;
            continue;
        }

        // Cek apakah nomor barang berada pada rentang etalase yang sah
        if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_BARANG) {
            int idx = nomorPilihan - 1; // Konversi 1-based user input ke 0-based index array

            // Validasi Kuantitas Positif via 'while' (Sanity Check)
            // Kondisi diuji di awal: selama qtyInput <= 0, kasir dikunci untuk input ulang
            int qtyInput = 0;
            while (qtyInput <= 0) {
                cout << "Jumlah Beli " << katalogBarang[idx][1] << " : ";
                if (!(cin >> qtyInput)) {
                    if (cin.eof()) {
                        cout << "\n[Info]: Input berakhir (EOF). Transaksi dihentikan." << endl;
                        return 1;
                    }
                    cin.clear();
                    cin.ignore(numeric_limits<streamsize>::max(), '\n');
                    qtyInput = 0;
                    cout << "[Peringatan]: Kuantitas harus berupa angka bulat positif!" << endl;
                    continue;
                }
                if (qtyInput <= 0) {
                    cout << "[Peringatan]: Kuantitas harus minimal 1!" << endl;
                }
            }

            // Simpan transaksi item yang valid ke slot aktif keranjang
            keranjangPilihan[jumlahItemTerpilih] = idx;
            keranjangQty[jumlahItemTerpilih] = qtyInput;
            jumlahItemTerpilih++;

            // Tanya konfirmasi tambah barang jika kapasitas buffer masih tersedia
            if (jumlahItemTerpilih < MAX_KERANJANG) {
                cout << "Tambah barang belanjaan lagi? (Y/T) : ";
                if (!(cin >> tambahLagi)) {
                    if (cin.eof()) {
                        cout << "\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran." << endl;
                    } else {
                        cin.clear();
                        cin.ignore(numeric_limits<streamsize>::max(), '\n');
                    }
                    tambahLagi = 'T';
                }
                cout << endl;
            } else {
                cout << "[Info]: Keranjang belanja telah mencapai batas maksimum ("
                     << MAX_KERANJANG << " item)!" << endl;
                tambahLagi = 'T';
            }
        } else {
            cout << "[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi." << endl;
        }
    }

    // Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
    if (jumlahItemTerpilih == 0) {
        cout << "[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan." << endl;
        cout << "======================================================================" << endl;
        cout << "PROGRAM TRANSAKSI SELESAI (" << versiProgram << ")" << endl;
        cout << "Pengembang     : " << namaPengembang << endl;
        cout << "Kasir Bertugas : " << namaMahasiswa << " (" << npmMahasiswa << ") - Kelas: " << kelasMahasiswa << endl;
        cout << "======================================================================" << endl;
        return 0;
    }

    cout << "[Info]: Pengisian keranjang belanja selesai. Total "
         << jumlahItemTerpilih << " jenis barang dipilih." << endl;
    cout << endl;

    // ========================================================================
    // 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
    // ========================================================================
    int totalBelanjaKotor = 0; // Accumulator variable untuk menjumlahkan seluruh subtotal
    for (int j = 0; j < jumlahItemTerpilih; j++) {
        int idx = keranjangPilihan[j];
        subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
        totalBelanjaKotor += subtotalItem[j];
    }

    // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
    int diskonBelanja = 0;
    if (totalBelanjaKotor >= 100000) {
        diskonBelanja = static_cast<int>(totalBelanjaKotor * 0.05 + 0.5); // Pembulatan aman ke integer
    }
    int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

    // ========================================================================
    // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "Total Tagihan Kotor   : Rp " << totalBelanjaKotor << endl;
    cout << "Potongan Diskon (5%)  : Rp " << diskonBelanja << endl;
    cout << "Total Tagihan Akhir   : Rp " << totalTagihanAkhir << endl;
    cout << "======================================================================" << endl;

    int uangBayar = 0;
    bool inputBayarValid = false;
    while (!inputBayarValid) {
        cout << "Masukkan Uang Tunai   : Rp ";
        if (cin >> uangBayar) {
            inputBayarValid = true;
        } else {
            if (cin.eof()) {
                cout << "\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan." << endl;
                return 1;
            }
            cin.clear();
            cin.ignore(numeric_limits<streamsize>::max(), '\n');
            cout << "[Peringatan]: Nominal uang tunai harus berupa angka!" << endl;
        }
    }

    // Selama uang tunai masih kurang dari total tagihan, tolak penyelesaian & tagih ulang
    while (uangBayar < totalTagihanAkhir) {
        int kekurangan = totalTagihanAkhir - uangBayar;
        cout << "[Peringatan]: Uang pembayaran kurang Rp " << kekurangan
             << "! Total tagihan: Rp " << totalTagihanAkhir << "." << endl;
        cout << "Silakan masukkan nominal uang yang mencukupi: Rp ";

        if (!(cin >> uangBayar)) {
            if (cin.eof()) {
                cout << "\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan." << endl;
                return 1;
            }
            cin.clear();
            cin.ignore(numeric_limits<streamsize>::max(), '\n');
            uangBayar = 0;
            cout << "[Peringatan]: Nominal uang tunai harus berupa angka!" << endl;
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
    cout << left << setw(4)  << "No"
         << setw(25) << "Nama Produk"
         << setw(15) << "Harga Satuan"
         << setw(6)  << "Qty"
         << "Subtotal" << endl;
    cout << "----------------------------------------------------------------------" << endl;

    for (int j = 0; j < jumlahItemTerpilih; j++) {
        int idx = keranjangPilihan[j];
        cout << left << setw(4)  << (j + 1)
             << setw(25) << katalogBarang[idx][1]
             << "Rp " << setw(12) << hargaBarang[idx]
             << setw(6)  << keranjangQty[j]
             << "Rp " << subtotalItem[j] << endl;
    }

    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setw(29) << "Total Belanja Kotor"   << ": Rp " << totalBelanjaKotor << endl;
    cout << left << setw(29) << "Diskon Belanja (5%)"   << ": Rp " << diskonBelanja << endl;
    cout << left << setw(29) << "Total Tagihan Akhir"   << ": Rp " << totalTagihanAkhir << endl;
    cout << "----------------------------------------------------------------------" << endl;
    cout << left << setw(29) << "Uang Tunai Diserahkan" << ": Rp " << uangBayar << endl;
    cout << left << setw(29) << "Uang Kembalian"        << ": Rp " << uangKembalian << endl;
    cout << "======================================================================" << endl;
    // Reset sticky manipulator agar state stream tetap bersih setelah cetak struk
    cout << setfill(' ') << right << endl;

    // ========================================================================
    // 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
    // ========================================================================
    cout << "======================================================================" << endl;
    cout << "PROGRAM TRANSAKSI SELESAI (" << versiProgram << ")" << endl;
    cout << "Terima kasih telah berbelanja di Warung Makmur Jaya!" << endl;
    cout << "Pengembang     : " << namaPengembang << endl;
    cout << "Kasir Bertugas : " << namaMahasiswa << " (" << npmMahasiswa << ") - Kelas: " << kelasMahasiswa << endl;
    cout << "======================================================================" << endl;

    return 0;
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
 *    [Inisialisasi Identitas & 4 Master Produk]
 *      -> [Cetak Header & Etalase via 'for']
 *      -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
 *           |-- [Validasi Nomor Barang 1..4]
 *           '-- [Loop Validasi Kuantitas 'while (qtyInput <= 0)']
 *      -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
 *      -> [Loop Validasi Pembayaran 'while (uangBayar < totalTagihanAkhir)']
 *      -> [Cetak Struk Belanja via 'for' (sebanyak jumlahItemTerpilih)]
 *      -> [Cetak Footer Identitas & Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU VERSI 1d20 (ATURAN 21):
 *    - '#include <limits>' (Baru diperkenalkan di 1d20):
 *      Menyediakan template 'std::numeric_limits<std::streamsize>::max()'.
 *      Diperlukan saat pengguna salah mengetik huruf pada input angka ('cin >> int').
 *      Ketika ekstraksi gagal, 'cin' masuk ke status 'failbit' dan huruf salah
 *      tersebut masih menyangkut di buffer input. Kombinasi:
 *        1) 'cin.clear()'  -> menghapus status error agar stream bisa dipakai lagi.
 *        2) 'cin.ignore(numeric_limits<streamsize>::max(), '\n')'
 *           -> membuang seluruh karakter sisa di baris tersebut sampai ketemu '\n'.
 *      Tanpa dua baris ini, perulangan 'while' akan membaca huruf error yang sama
 *      berulang-ulang tanpa henti (Infinite Loop).
 *    - Evaluasi Kondisi 'cin.eof()' (End-Of-File):
 *      Saat program dijalankan lewat pipeline otomatis (redirect stdin) atau
 *      user menekan Ctrl+Z (Windows) / Ctrl+D (Linux), stream mencapai EOF.
 *      Memeriksa 'cin.eof()' memastikan program langsung keluar/berhenti aman
 *      alih-alih terjebak infinite loop.
 *    - Kebersihan State Stream I/O ('setfill', 'left', 'right'):
 *      Manipulator 'left', 'right', dan 'setfill()' bersifat STICKY (menempel
 *      terus di objek 'cout'). Mengembalikannya dengan 'cout << setfill(' ') << right'
 *      setelah tabel mencegah kebocoran format ke bagian output berikutnya.
 *    - Perbedaan Terminologi Prosedural vs PBO (Aturan 13):
 *      Pada Versi 1d20 ini, data masih berupa variabel/array berdiri sendiri
 *      ('katalogBarang', 'hargaBarang') dan seluruh logika berada di fungsi
 *      prosedural 'main()'. Nantinya di Versi 3a, variabel tersebut berubah
 *      istilah menjadi Atribut/Field dan fungsi menjadi Method di dalam Class.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menaruh titik koma setelah kondisi while: 'while (uangBayar < totalTagihanAkhir);'
 *      akan membuat loop kosong yang menggantung selamanya!
 *    - Lupa menginisialisasi 'qtyInput = 0' sebelum 'while (qtyInput <= 0)':
 *      variabel lokal tak terinisialisasi berisi nilai acak (garbage value) yang
 *      bisa saja > 0 sehingga validasi kuantitas terlewati.
 *    - Lupa memperbarui variabel kondisi di dalam tubuh 'while' (misal tidak
 *      meminta ulang 'cin >> tambahLagi' atau 'cin >> uangBayar'), menyebabkan
 *      perulangan tidak pernah berhenti.
 * ============================================================================
 */
