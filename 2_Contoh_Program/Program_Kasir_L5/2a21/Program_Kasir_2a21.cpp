/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a21:
 * Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
 * pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
 * menggantikan ekspresi logika mentah yang panjang di dalam fungsi 'main()':
 * 1. Pengenalan Fungsi Predikat ('bool'):
 *    Fungsi yang mengevaluasi kondisi tertentu dan hanya mengembalikan nilai
 *    kebenaran logika: 'true' (benar) atau 'false' (salah).
 * 2. Tiga Fungsi Predikat Baseline Dosen:
 *    a. isPilihanValid(int pilihan, int jumlahMaster) -> bool:
 *       Memastikan nomor produk berada di rentang etalase yang tersedia.
 *    b. isKuantitasValid(int kuantitas) -> bool:
 *       Memastikan jumlah pembelian minimal 1 unit.
 *    c. isUangKurang(int totalTagihan, int uangBayar) -> bool:
 *       Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
 * 3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
 *    - Prosedur dekoratif: cetakGarisPemisah, tampilkanHeaderProgram,
 *      tampilkanFooterProgram, tampilkanEtalase (5 kolom).
 *    - Fungsi kalkulasi & waktu: hitungSubtotal, hitungKembalian,
 *      dapatkanWaktuSistem ("16-11-2026 10:30:00").
 * 4. Arsitektur Multi-Session POS: Tetap menggunakan perulangan 'do-while'
 *    untuk melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.
 *
 * 💡 JEMBATAN PEMAHAMAN C++ KE BAHASA LAIN (ATURAN 13):
 * - Tipe Data Logika (Boolean): Di C++, tipe data logika ditulis 'bool'
 *   (sama seperti C#, Python, dan PHP). Di Java dan TypeScript ditulis 'boolean',
 *   sedangkan di Kotlin ditulis 'Boolean'.
 * - Paradigma Prosedural vs OOP: Pada versi ini program BELUM memakai konsep
 *   Class OOP. Seluruh subprogram di sini adalah Prosedur/Fungsi independen
 *   (bukan Method milik objek).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh acuan dosen ini hanya menampilkan:
 * - Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
 *   non-sekuensial baru.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
 *   mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).
 *
 * ============================================================================
 * 💡 EDUKASI STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES)
 * ============================================================================
 * Berdasarkan Bjarne Stroustrup & C++ Core Guidelines:
 * 1. Fungsi & Prosedur menggunakan 'camelCase' diawali kata kerja/tanya,
 *    khusus fungsi predikat wajib diawali auxiliary verb seperti 'is...',
 *    'has...', atau 'can...' (contoh: isPilihanValid, isUangKurang).
 * 2. Variabel lokal dan parameter formal menggunakan 'camelCase'.
 * 3. Konstanta umumnya menggunakan 'UPPER_SNAKE_CASE' (contoh: JUMLAH_MASTER).
 *    Catatan Kompromi Aturan 12 vs 4.3: Variabel template identitas wajib
 *    ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *    'versiProgram') sengaja tetap ditulis dalam 'camelCase' meskipun bertipe
 *    'const' agar konsisten dengan kontrak template lintas-bahasa (Aturan 12).
 * ============================================================================
 */

#include <iostream> // Aliran input/output konsol (cin, cout, cerr, endl)
#include <string>   // Tipe data teks std::string beserta operasinya
#include <iomanip>  // Manipulator format tabel konsol (setw, left, right, setfill)
#include <limits>   // Batas tipe numerik (numeric_limits) untuk membersihkan buffer cin dengan aman

using namespace std;

// ============================================================================
// DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
// ============================================================================

/**
 * Predikat 1: isPilihanValid
 * Mengecek apakah nomor menu produk masuk rentang 1..jumlahMaster.
 * Return: true jika valid, false jika di luar jangkauan etalase.
 */
bool isPilihanValid(int pilihan, int jumlahMaster) {
    // Mengembalikan hasil evaluasi logika secara langsung (ringkas & ekspresif)
    return (pilihan >= 1 && pilihan <= jumlahMaster);
}

/**
 * Predikat 2: isKuantitasValid
 * Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
 * Return: true jika kuantitas > 0, false jika 0 atau negatif.
 */
bool isKuantitasValid(int kuantitas) {
    return (kuantitas > 0);
}

/**
 * Predikat 3: isUangKurang
 * Mengecek apakah nominal uang tunai pelanggan masih di bawah total tagihan.
 * Return: true jika uangBayar < totalTagihan (belum lunas), false jika cukup/lebih.
 */
bool isUangKurang(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

// ============================================================================
// DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN ('void')
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas visual konsol sesuai karakter dan panjang yang diminta.
 */
void cetakGarisPemisah(char karakter = '=', int panjang = 65) {
    for (int i = 0; i < panjang; i++) {
        cout << karakter;
    }
    cout << endl;
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
 */
void tampilkanHeaderProgram(const string& namaPengembang,
                            const string& namaMahasiswa,
                            const string& npmMahasiswa,
                            const string& kelasMahasiswa,
                            const string& versiProgram) {
    cetakGarisPemisah('=', 65);
    cout << "             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)" << endl;
    cout << "  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding" << endl;
    cetakGarisPemisah('=', 65);
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Mahasiswa  : " << namaMahasiswa << " (NPM: " << npmMahasiswa << ")" << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "Versi      : " << versiProgram << " (Baseline Prosedural Menuju PBO)" << endl;
    cetakGarisPemisah('-', 65);
    cout << endl;
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
 */
void tampilkanFooterProgram(const string& namaPengembang,
                            const string& namaMahasiswa,
                            const string& npmMahasiswa,
                            const string& kelasMahasiswa,
                            const string& versiProgram) {
    cout << endl;
    cetakGarisPemisah('=', 65);
    cout << "                  STATUS SESI KASIR TELAH DITUTUP" << endl;
    cetakGarisPemisah('=', 65);
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Mahasiswa  : " << namaMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "Status     : Sesi Shift Kasir Berakhir dengan Aman (" << versiProgram << ")" << endl;
    cetakGarisPemisah('=', 65);
}

/**
 * Prosedur 4: tampilkanEtalase (Katalog Produk 5 Kolom Baseline)
 * Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
 */
void tampilkanEtalase(const string kode[],
                      const string nama[],
                      const string kategori[],
                      const int harga[],
                      int jumlahMaster) {
    cout << "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:" << endl;
    cetakGarisPemisah('-', 83);
    cout << left << setfill(' ')
         << setw(4)  << "No"
         << setw(10) << "Kode"
         << setw(26) << "Nama Barang"
         << setw(20) << "Kategori"
         << right << setw(23) << "Harga Satuan" << endl;
    cetakGarisPemisah('-', 83);

    for (int i = 0; i < jumlahMaster; i++) {
        cout << left << setfill(' ')
             << setw(4)  << (i + 1)
             << setw(10) << kode[i]
             << setw(26) << nama[i]
             << setw(20) << kategori[i]
             << right << setw(17) << "Rp " << setw(6) << harga[i] << endl;
    }
    // Kembalikan state alignment stream ke default agar tidak bocor ke output berikutnya
    cout << left << setfill(' ');
    cetakGarisPemisah('-', 83);
    cout << endl;
}

// ============================================================================
// DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal
 * Mengalikan harga satuan dengan kuantitas beli untuk mendapatkan subtotal item.
 */
int hitungSubtotal(int harga, int kuantitas) {
    return harga * kuantitas;
}

/**
 * Fungsi 2: hitungKembalian
 * Menghitung sisa uang kembalian pelanggan dari selisih bayar dan tagihan.
 */
int hitungKembalian(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Mengembalikan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
string dapatkanWaktuSistem() {
    return "16-11-2026 10:30:00";
}

// ============================================================================
// PROSEDUR PEMBANTU PEMBERSIHAN INPUT & TAMPILAN STRUK (MODULARITAS 2a21)
// ============================================================================

/**
 * Prosedur Utilitas: bersihkanBufferInput
 * Mengatasi input non-numerik dengan mereset error flag 'cin' dan membuang sisa baris.
 */
void bersihkanBufferInput() {
    cin.clear();
    cin.ignore(numeric_limits<streamsize>::max(), '\n');
}

/**
 * Prosedur Pencetak Struk Nota Belanja Fisik Konsumen
 * Memisahkan detail tampilan struk agar fungsi main() tetap ringkas dan fokus.
 */
void cetakStrukTransaksi(const string& waktuTransaksi,
                         const string& namaMahasiswa,
                         const string& npmMahasiswa,
                         const string namaBarang[],
                         const int hargaBarang[],
                         const int keranjangIndexMaster[],
                         const int keranjangKuantitas[],
                         const int keranjangSubtotal[],
                         int jumlahItemKeranjang,
                         int totalBelanjaKotor,
                         int totalTagihanBersih,
                         int uangPembayaran,
                         int uangKembalian) {
    cout << endl;
    cetakGarisPemisah('-', 65);
    cout << "                            WARUNG MAKMUR JAYA" << endl;
    cout << "      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung" << endl;
    cout << "                   (Seputaran Kampus Teknokrat Indonesia)" << endl;
    cetakGarisPemisah('-', 65);
    cout << "Waktu Transaksi : " << waktuTransaksi << endl;
    cout << "Kasir Bertugas  : " << namaMahasiswa << " (" << npmMahasiswa << ")" << endl;
    cetakGarisPemisah('-', 65);
    cout << left << setfill(' ')
         << setw(4)  << "No."
         << setw(26) << "Nama Barang"
         << right << setw(14) << "Harga Satuan"
         << setw(6)  << "Qty"
         << setw(15) << "Subtotal" << endl;
    cetakGarisPemisah('-', 65);

    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndexMaster[i];
        cout << left << setfill(' ')
             << setw(4)  << (to_string(i + 1) + ".")
             << setw(26) << namaBarang[idx]
             << right << setw(8)  << "Rp " << setw(6) << hargaBarang[idx]
             << setw(6)  << keranjangKuantitas[i]
             << setw(9)  << "Rp " << setw(6) << keranjangSubtotal[i] << endl;
    }

    cout << left << setfill(' ');
    cetakGarisPemisah('-', 65);
    cout << left << setw(48) << "Total Belanja Kotor"  << ": Rp " << totalBelanjaKotor << endl;
    cout << left << setw(48) << "TOTAL TAGIHAN BERSIH" << ": Rp " << totalTagihanBersih << endl;
    cetakGarisPemisah('-', 65);
    cout << left << setw(48) << "Uang Tunai Diterima"  << ": Rp " << uangPembayaran << endl;
    cout << left << setw(48) << "Uang Kembalian"       << ": Rp " << uangKembalian << endl;
    cetakGarisPemisah('=', 65);
    cout << "              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA" << endl;
    cout << "      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)" << endl;
    cetakGarisPemisah('-', 65);
    cout << "INFORMASI & KEBIJAKAN TOKO:" << endl;
    cout << "1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli)." << endl;
    cout << "2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya." << endl;
    cetakGarisPemisah('=', 65);
    cout << endl;
}

// ============================================================================
// FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
// ============================================================================

int main() {
    // ------------------------------------------------------------------------
    // 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
    // ------------------------------------------------------------------------
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 2a21";

    // ------------------------------------------------------------------------
    // 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
    // ------------------------------------------------------------------------
    const int JUMLAH_MASTER = 4;
    const string kodeBarang[JUMLAH_MASTER]     = {"BRG05", "BRG08", "BRG17", "BRG02"};
    const string namaBarang[JUMLAH_MASTER]     = {
        "Gula Pasir Kristal 1 kg",
        "Susu UHT Cokelat 1 L",
        "Sabun Mandi Cair 450 ml",
        "Beras RojoLele Super 5 kg"
    };
    const string kategoriBarang[JUMLAH_MASTER] = {"Sembako", "Minuman", "Perlengkapan", "Sembako"};
    const int hargaBarang[JUMLAH_MASTER]       = {17500, 18000, 22000, 68000};

    // ------------------------------------------------------------------------
    // 3. Variabel Akumulator Sesi Kasir Harian
    // ------------------------------------------------------------------------
    int totalPelangganDilayani = 0;
    int totalOmsetHarian = 0;
    int lanjutSesiKasir = 1;

    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    // ------------------------------------------------------------------------
    // 4. Perulangan Multi-Session Kasir (do-while Loop)
    // ------------------------------------------------------------------------
    do {
        totalPelangganDilayani++;

        // Buffer keranjang belanja di-reset bersih setiap awal sesi pelanggan
        const int MAX_KERANJANG = 50;
        int keranjangIndexMaster[MAX_KERANJANG];
        int keranjangKuantitas[MAX_KERANJANG];
        int keranjangSubtotal[MAX_KERANJANG];
        int jumlahItemKeranjang = 0;

        string waktuTransaksi = dapatkanWaktuSistem();

        cout << ">>> MEMULAI TRANSAKSI PELANGGAN KE-" << totalPelangganDilayani << " <<<" << endl;
        cout << "Waktu Sistem : " << waktuTransaksi << endl;
        cetakGarisPemisah('-', 65);

        tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

        // --------------------------------------------------------------------
        // 5. Input Item Belanja Pelanggan dengan Predikat Guarding
        // --------------------------------------------------------------------
        int tambahBarangLagi = 1;

        while (tambahBarangLagi == 1) {
            if (jumlahItemKeranjang >= MAX_KERANJANG) {
                cout << ">> [INFO]: Kapasitas keranjang sesi ini sudah penuh (" << MAX_KERANJANG << " item)." << endl;
                break;
            }

            int pilihanNomor = 0;
            int kuantitasBeli = 0;

            // Guarding nomor barang menggunakan fungsi predikat isPilihanValid()
            while (true) {
                cout << "Pilih Nomor Barang (1 - " << JUMLAH_MASTER << ") : ";
                if (cin >> pilihanNomor) {
                    if (isPilihanValid(pilihanNomor, JUMLAH_MASTER)) {
                        break;
                    }
                    cout << ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " << JUMLAH_MASTER << "." << endl;
                } else {
                    if (cin.eof()) {
                        cerr << "\n>> [ERROR]: Aliran input berakhir (EOF) saat memilih barang." << endl;
                        return 1;
                    }
                    cout << ">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai " << JUMLAH_MASTER << "." << endl;
                    bersihkanBufferInput();
                }
            }

            // Guarding kuantitas menggunakan fungsi predikat isKuantitasValid()
            while (true) {
                cout << "Masukkan Jumlah Kuantitas Beli : ";
                if (cin >> kuantitasBeli) {
                    if (isKuantitasValid(kuantitasBeli)) {
                        break;
                    }
                    cout << ">> [PERINGATAN]: Kuantitas minimal 1 unit!" << endl;
                } else {
                    if (cin.eof()) {
                        cerr << "\n>> [ERROR]: Aliran input berakhir (EOF) saat mengisi kuantitas." << endl;
                        return 1;
                    }
                    cout << ">> [PERINGATAN]: Kuantitas minimal 1 unit!" << endl;
                    bersihkanBufferInput();
                }
            }

            // Hitung subtotal lewat fungsi hitungSubtotal() lalu catat ke buffer
            int indexTerpilih = pilihanNomor - 1;
            int subtotalItem = hitungSubtotal(hargaBarang[indexTerpilih], kuantitasBeli);

            keranjangIndexMaster[jumlahItemKeranjang] = indexTerpilih;
            keranjangKuantitas[jumlahItemKeranjang]   = kuantitasBeli;
            keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
            jumlahItemKeranjang++;

            cout << ">> Item berhasil ditambahkan: " << kuantitasBeli << " x Rp "
                 << hargaBarang[indexTerpilih] << " = Rp " << subtotalItem << endl << endl;

            // Konfirmasi apakah pelanggan menambah item lagi (1 / 0)
            while (true) {
                cout << "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ";
                if (cin >> tambahBarangLagi && (tambahBarangLagi == 1 || tambahBarangLagi == 0)) {
                    cout << endl;
                    break;
                }
                if (cin.eof()) {
                    cerr << "\n>> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi belanja." << endl;
                    return 1;
                }
                cout << ">> [PERINGATAN]: Ketik 1 untuk tambah, atau 0 jika selesai." << endl;
                bersihkanBufferInput();
            }
        }

        // --------------------------------------------------------------------
        // 6. Kalkulasi Total Tagihan Sesi (Baseline Dosen Tanpa Diskon)
        // --------------------------------------------------------------------
        int totalBelanjaKotor = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            totalBelanjaKotor += keranjangSubtotal[i];
        }
        int totalTagihanBersih = totalBelanjaKotor;

        cout << "Total Belanja Kotor                             : Rp " << totalBelanjaKotor << endl;
        cout << "TOTAL TAGIHAN BERSIH                            : Rp " << totalTagihanBersih << endl;
        cetakGarisPemisah('-', 65);

        // --------------------------------------------------------------------
        // 7. Pembayaran Tunai & Guarding Uang Kurang via isUangKurang()
        // --------------------------------------------------------------------
        int uangPembayaran = 0;
        while (true) {
            cout << "Masukkan Uang Tunai Pembayaran (Rp) : ";
            if (cin >> uangPembayaran) {
                if (!isUangKurang(totalTagihanBersih, uangPembayaran)) {
                    break;
                }
                int selisihKurang = totalTagihanBersih - uangPembayaran;
                cout << ">> [PERINGATAN]: Uang pembayaran kurang Rp " << selisihKurang << "! Silakan bayar ulang." << endl;
            } else {
                if (cin.eof()) {
                    cerr << "\n>> [ERROR]: Aliran input berakhir (EOF) saat memasukkan pembayaran." << endl;
                    return 1;
                }
                cout << ">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!" << endl;
                bersihkanBufferInput();
            }
        }

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);

        // --------------------------------------------------------------------
        // 8. Cetak Struk & Akumulasi Omset Harian
        // --------------------------------------------------------------------
        cetakStrukTransaksi(waktuTransaksi, namaMahasiswa, npmMahasiswa,
                            namaBarang, hargaBarang,
                            keranjangIndexMaster, keranjangKuantitas, keranjangSubtotal,
                            jumlahItemKeranjang, totalBelanjaKotor, totalTagihanBersih,
                            uangPembayaran, uangKembalian);

        totalOmsetHarian += totalTagihanBersih;

        // Konfirmasi lanjut ke sesi pelanggan berikutnya atau tutup shift kasir
        while (true) {
            cout << "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
            if (cin >> lanjutSesiKasir && (lanjutSesiKasir == 1 || lanjutSesiKasir == 0)) {
                cout << endl;
                break;
            }
            if (cin.eof()) {
                cerr << "\n>> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi sesi kasir." << endl;
                return 1;
            }
            cout << ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir." << endl;
            bersihkanBufferInput();
        }

    } while (lanjutSesiKasir == 1);

    // ------------------------------------------------------------------------
    // 9. Laporan Rekapitulasi Shift Kasir & Footer Program
    // ------------------------------------------------------------------------
    cetakGarisPemisah('=', 65);
    cout << "               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR" << endl;
    cetakGarisPemisah('=', 65);
    cout << "Waktu Penutupan Shift       : " << dapatkanWaktuSistem() << endl;
    cout << "Kasir Bertugas              : " << namaMahasiswa << " (NPM: " << npmMahasiswa << ")" << endl;
    cout << "Jumlah Pelanggan Dilayani   : " << totalPelangganDilayani << " Transaksi" << endl;
    cout << "Total Omset Penjualan Bersih: Rp " << totalOmsetHarian << endl;
    cetakGarisPemisah('=', 65);

    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    return 0;
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi template identitas Aturan 12 dan 4 item master
     baseline ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - tampilkanHeaderProgram() mencetak identitas pengembang dan mahasiswa.
   - Loop 'do-while' menjalankan sesi transaksi per pelanggan:
     * Buffer keranjang di-reset lokal di awal sesi sehingga bebas kebocoran data.
     * tampilkanEtalase() mencetak katalog 5 kolom dan memulihkan state stream.
     * Input nomor barang, kuantitas, dan uang bayar divalidasi oleh fungsi
       predikat 'isPilihanValid()', 'isKuantitasValid()', dan 'isUangKurang()'.
     * 'hitungSubtotal()' dan 'hitungKembalian()' menghitung nilai transaksi.
     * 'cetakStrukTransaksi()' mencetak nota ritel lengkap; omset ditambahkan.
   - Saat kasir memilih '0', laporan rekapitulasi shift dan footer dicetak.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
   - Fungsi Predikat ('bool'):
     Tipe 'bool' menempati 1 byte di memori untuk merepresentasikan 'true' (1)
     atau 'false' (0). Memecah kondisi seperti '(pilihan >= 1 && pilihan <= jumlahMaster)'
     ke fungsi predikat membuat logika bisnis terpusat (Single Source of Truth)
     dan memungkinkan pengujian terisolasi (unit testing).
   - Evaluasi Short-Circuit pada Guarding Input:
     Pada ekspresi 'if (cin >> var && ...)', C++ mengevaluasi sisi kiri terlebih
     dahulu. Jika pembacaan stream gagal (misal user mengetik huruf atau EOF),
     sisi kanan tidak dijalankan dan cabang 'else' langsung menangani pemulihan
     via 'bersihkanBufferInput()' atau keluar aman saat 'cin.eof()'.
   - Pustaka <limits> & std::setfill(' '):
     'numeric_limits<streamsize>::max()' memastikan seluruh sisa baris masukan
     yang salah benar-benar dibersihkan (lebih aman daripada angka ajaib 1000).
     Pengaturan 'left << setfill(' ')' menjaga agar formatting tabel tidak bocor
     ke sesi atau output berikutnya.
   - Pass-by-Const-Reference ('const string&'):
     Parameter string pada prosedur tampilan dikirim sebagai referensi konstan
     agar tidak menyalin string berulang kali di memori sekaligus melindunginya
     dari modifikasi tidak disengaja.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menulis '=' (assignment) alih-alih '==' (comparison) di dalam predikat:
     Misalnya 'x = 1' akan selalu bernilai true dan mengubah nilai variabel!
   - Membalik logika predikat negasi: Pada 'while (isUangKurang(...))' loop
     terus mengulang selama uang kurang; jika memakai 'while (!isUangKurang(...))'
     di tempat yang salah, alur pembayaran justru terbalik.
   - Tidak mengecek 'cin.eof()' pada loop 'while (true)': Saat input berasal
     dari file/pipe yang berakhir lebih cepat, loop tanpa cek EOF akan hang
     selamanya karena 'cin.clear()' mengulang pembacaan EOF tanpa henti.
*/
