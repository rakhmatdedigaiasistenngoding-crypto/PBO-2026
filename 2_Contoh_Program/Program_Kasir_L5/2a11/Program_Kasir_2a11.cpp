/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a11:
 * Melanjutkan Versi 2a10 (prosedur 'void' dekoratif tanpa parameter), pada
 * Versi 2a11 kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
 * 1. Prosedur Dinamis 'cetakGarisPemisah(char karakter, int panjang)':
 *    Tidak lagi kaku 65 karakter; pemanggil bisa menentukan simbol dan panjang
 *    garis sesuai kebutuhan tabel (fleksibel & reusable).
 * 2. Prosedur Berparameter Data 'tampilkanEtalase(...)':
 *    Blok perulangan pencetakan daftar produk dipindahkan keluar dari 'main()'
 *    ke prosedur terisolasi yang menerima array paralel dan jumlah datanya.
 * 3. Prosedur Header & Footer Berparameter Identitas:
 *    'tampilkanHeaderProgram(...)' dan 'tampilkanFooterProgram(...)' menerima
 *    data identitas pengembang, versi, serta watermark biodata mahasiswa.
 * 4. Arsitektur Multi-Session POS & Clean Main:
 *    Fungsi 'main()' kini lebih ramping karena logika tampilan etalase sudah
 *    didelegasikan ke prosedur berparameter. Pencetakan nota struk sengaja
 *    masih diletakkan di 'main()' sebagai baseline pembanding bagi mahasiswa.
 *
 * JEMBATAN PEMAHAMAN C++ KE BAHASA LAIN (ARRAY PASSING):
 * - Di C++, saat array dilewatkan ke prosedur (contoh: 'const string kode[]'),
 *   array mengalami 'array-to-pointer decay' (menjadi pointer ke elemen awal).
 *   Oleh karena itu, C++ WAJIB mengirimkan ukuran array ('int jumlahMaster')
 *   sebagai parameter terpisah!
 * - Bandingkan dengan Java/C#/JS/TS/Dart/Kotlin/Python/PHP yang array/list-nya
 *   berupa objek/referensi cerdas sehingga panjangnya bisa dibaca langsung
 *   lewat '.length', '.Length', '.size', 'len()', atau 'count()'.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh program dosen ini murni berupa baseline kasir netral:
 * - Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
 *   BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
 *   BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
 * - Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
 *   dan dilengkapi sendiri oleh mahasiswa.
 *
 * TUGAS MAHASISWA (RINGKASAN):
 * 1. Perluas master etalase menjadi tepat 10 barang acak dari 20 produk master.
 * 2. Lengkapi 2 atribut yang hilang (stok bertipe int & satuan bertipe string
 *    dengan akhiran '_NPM').
 * 3. Perbarui prosedur tampilan etalase menjadi 7 kolom, pindahkan pencetakan
 *    struk ke prosedur berparameter mandiri, serta lengkapi prosedur audit stok
 *    kritis dan reset keranjang sesuai modul soal Versi 2a11.
 * 4. Terapkan skema diskon NPM (5% ganjil / 10% genap jika total >= Rp 100.000).
 * 5. Isi variabel identitas template pada Header & Footer terminal.
 * ============================================================================
 */

#include <iostream> // Aturan 21: Aliran Input/Output standar (cin, cout, endl)
#include <string>   // Aturan 21: Tipe data teks modern std::string
#include <iomanip>  // Aturan 21: Manipulator format tampilan (setw, left, right, setfill)
#include <limits>   // Aturan 21: Batas numerik untuk pembersihan buffer cin saat input error

using namespace std;

// ============================================================================
// EDUKASI STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES)
// ============================================================================
// Mengacu pada C++ Core Guidelines (Bjarne Stroustrup & Herb Sutter):
// 1. Prosedur / Fungsi : 'camelCase' diawali kata kerja (verb),
//                        contoh: cetakGarisPemisah(), tampilkanEtalase().
// 2. Variabel Lokal    : 'camelCase' deskriptif, contoh: totalTagihanAkhir.
// 3. Konstanta Ukuran  : 'UPPER_SNAKE_CASE', contoh: JUMLAH_MASTER, MAX_KERANJANG.
//
// CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
// Berdasarkan Aturan 4.3 (C++ Core Guidelines), konstanta lazimnya ditulis
// dalam 'UPPER_SNAKE_CASE'. Namun, 5 konstanta/variabel identitas template
// Aturan 12 (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa,
// versiProgram) sengaja memakai 'camelCase' sebagai kompromi lintas bahasa
// agar seragam di seluruh 9 bahasa pemrograman dan mudah dikenali mahasiswa.
// ============================================================================

// ============================================================================
// DEKLARASI PROSEDUR BERPARAMETER DOSEN (SUBPROGRAM VOID)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas dengan simbol dan panjang yang bisa dikustomisasi.
 * Parameter Formal:
 * - karakter : simbol garis (default '=')
 * - panjang  : jumlah karakter yang dicetak (default 65)
 */
void cetakGarisPemisah(char karakter = '=', int panjang = 65) {
    for (int i = 0; i < panjang; i++) {
        cout << karakter;
    }
    cout << endl;
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
 * Menggunakan 'const string&' (pass-by-const-reference) agar hemat memori
 * karena teks tidak perlu disalin ulang, sekaligus aman dari modifikasi tak sengaja.
 */
void tampilkanHeaderProgram(const string& namaPengembang,
                            const string& namaMahasiswa,
                            const string& npmMahasiswa,
                            const string& kelasMahasiswa,
                            const string& versiProgram) {
    cetakGarisPemisah('=', 75);
    cout << "             SISTEM KASIR WARUNG MAKMUR JAYA (" << versiProgram << ")" << endl;
    cout << "     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)" << endl;
    cetakGarisPemisah('=', 75);
    // Watermark Identitas Template (Aturan 12)
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Versi      : " << versiProgram << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Mahasiswa  : " << namaMahasiswa << endl;
    cout << "Status     : Baseline Master V2a11 (Prosedural Menuju PBO)" << endl;
    cetakGarisPemisah('-', 75);
    cout << endl;
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak daftar inventaris produk 5 kolom dengan menerima array paralel.
 * Catatan C++: Keyword 'const' menjamin prosedur hanya MEMBACA array tanpa
 * bisa mengubah harga atau nama barang secara tidak sengaja (read-only safety).
 */
void tampilkanEtalase(const string kode[],
                      const string nama[],
                      const string kategori[],
                      const int harga[],
                      int jumlahMaster) {
    cout << "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:" << endl;
    cout << setfill(' ')
         << left  << setw(4)  << "No"
         << left  << setw(10) << "Kode"
         << left  << setw(26) << "Nama Barang"
         << left  << setw(16) << "Kategori"
         << right << setw(15) << "Harga Satuan" << endl;
    cetakGarisPemisah('-', 75);

    for (int i = 0; i < jumlahMaster; i++) {
        cout << setfill(' ')
             << left  << setw(4)  << (i + 1)
             << left  << setw(10) << kode[i]
             << left  << setw(26) << nama[i]
             << left  << setw(16) << kategori[i]
             << right << setw(8)  << "Rp " << left << setw(7) << harga[i] << endl;
    }

    // Kembalikan state stream ke default (left & setfill(' ')) agar tidak bocor
    cout << left << setfill(' ');
    cetakGarisPemisah('-', 75);
}

/**
 * Prosedur 4: tampilkanFooterProgram
 * Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
 */
void tampilkanFooterProgram(const string& namaPengembang,
                            const string& namaMahasiswa,
                            const string& npmMahasiswa,
                            const string& kelasMahasiswa,
                            const string& versiProgram) {
    cout << endl;
    cetakGarisPemisah('=', 75);
    cout << "                  TERIMA KASIH ATAS KUNJUNGAN ANDA" << endl;
    cout << "             Barang yang sudah dibeli tidak dapat ditukar" << endl;
    cout << "            kecuali ada perjanjian retur maksimal 1x24 jam" << endl;
    cout << "                dengan menyertakan struk transaksi sah." << endl;
    cetakGarisPemisah('=', 75);
    cout << "Pengembang   : " << namaPengembang << " (" << versiProgram << ")" << endl;
    cout << "Mahasiswa    : " << namaMahasiswa << " (NPM: " << npmMahasiswa << ")" << endl;
    cout << "Kelas        : " << kelasMahasiswa << endl;
    cout << "Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan" << endl;
    cetakGarisPemisah('=', 75);
}

/**
 * Prosedur Utilitas Input: bacaAngkaValid
 * Menjaga aliran 'cin' tetap sehat bila user mengetik huruf secara tidak sengaja
 * atau saat stream mencapai EOF.
 */
bool bacaAngka(int& target) {
    while (!(cin >> target)) {
        if (cin.eof()) {
            return false;
        }
        cin.clear();
        cin.ignore(numeric_limits<streamsize>::max(), '\n');
        cout << "[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ";
    }
    return true;
}

// ============================================================================
// FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
// ============================================================================
int main() {
    // ====================================================================
    // 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
    // ====================================================================
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 2a11";

    // Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
    // 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
    // 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
    // 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
    // 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
    // *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
    const int JUMLAH_MASTER = 4;

    string kodeBarang[JUMLAH_MASTER]     = {"BRG08", "BRG01", "BRG18", "BRG15"};
    string namaBarang[JUMLAH_MASTER]     = {
        "Susu Kental Manis",
        "Beras Ramos 5kg",
        "Garam Dapur Beryodium",
        "Pewangi Pakaian Segar"
    };
    string kategoriBarang[JUMLAH_MASTER] = {"Minuman", "Sembako", "Bumbu Dapur", "Perlengkapan"};
    int hargaBarang[JUMLAH_MASTER]       = {12500, 75000, 4000, 16000};

    // Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
    string namaKasir      = namaPengembang;
    string waktuTransaksi = "2026-11-09 10:30:00";

    // Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
    int totalPelangganShift = 0;
    int totalOmsetShift     = 0;

    // Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    // ====================================================================
    // 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // ====================================================================
    int lanjutSesi = 0;

    do {
        // Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
        const int MAX_KERANJANG = 10;
        int keranjangIndexBarang[MAX_KERANJANG];
        int keranjangQty[MAX_KERANJANG];
        int keranjangSubtotal[MAX_KERANJANG];
        int jumlahItemKeranjang = 0;

        cout << ">>> MEMULAI TRANSAKSI PELANGGAN KE-" << (totalPelangganShift + 1) << " <<<" << endl;
        cout << "Waktu Sistem : " << waktuTransaksi << endl;
        cetakGarisPemisah('-', 75);

        // Panggil Prosedur Berparameter: kirim array paralel & ukurannya ke tampilkanEtalase()
        tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

        // Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
        int lanjutBelanja = 1;
        while (lanjutBelanja == 1) {
            if (jumlahItemKeranjang >= MAX_KERANJANG) {
                cout << "[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal "
                     << MAX_KERANJANG << " item)!" << endl;
                break;
            }

            int nomorPilihan = 0;
            cout << "\nPilih Nomor Barang (1 - " << JUMLAH_MASTER << ") : ";
            if (!bacaAngka(nomorPilihan)) return 1;

            // Menu Guarding: tolak pilihan di luar 1..JUMLAH_MASTER
            while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                cout << "[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai "
                     << JUMLAH_MASTER << " : ";
                if (!bacaAngka(nomorPilihan)) return 1;
            }

            int indexDipilih = nomorPilihan - 1;
            int qtyBeli = 0;
            cout << "Masukkan Jumlah Kuantitas Beli : ";
            if (!bacaAngka(qtyBeli)) return 1;

            // Validasi Kuantitas Positif (>= 1)
            while (qtyBeli <= 0) {
                cout << "[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ";
                if (!bacaAngka(qtyBeli)) return 1;
            }

            // Simpan entri ke array keranjang
            int subtotalItem = hargaBarang[indexDipilih] * qtyBeli;
            keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
            keranjangQty[jumlahItemKeranjang]         = qtyBeli;
            keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
            jumlahItemKeranjang++;

            cout << "-> Berhasil ditambahkan: " << namaBarang[indexDipilih]
                 << " (" << qtyBeli << " unit) = Rp " << subtotalItem << endl;

            // Konfirmasi tambah item lagi
            cout << "Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ";
            if (!bacaAngka(lanjutBelanja)) return 1;

            while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                cout << "[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ";
                if (!bacaAngka(lanjutBelanja)) return 1;
            }
        }

        // Kalkulasi Total Belanja & Ringkasan Pembayaran
        int totalBelanjaKotor = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            totalBelanjaKotor += keranjangSubtotal[i];
        }

        // Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
        int diskonBelanja     = 0;
        int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        cout << endl;
        cetakGarisPemisah('=', 75);
        cout << "RINGKASAN PEMBAYARAN KONSUMEN" << endl;
        cetakGarisPemisah('-', 75);
        cout << setfill(' ')
             << left << setw(28) << "Total Belanja Kotor" << ": Rp " << totalBelanjaKotor << endl
             << left << setw(28) << "Diskon Belanja"      << ": Rp " << diskonBelanja << endl
             << left << setw(28) << "Total Tagihan Akhir" << ": Rp " << totalTagihanAkhir << endl;
        cetakGarisPemisah('-', 75);

        // Pembayaran Tunai & Validasi Underpayment
        int uangBayar = 0;
        cout << "Masukkan Uang Pembayaran Tunai : Rp ";
        if (!bacaAngka(uangBayar)) return 1;

        while (uangBayar < totalTagihanAkhir) {
            int selisihKurang = totalTagihanAkhir - uangBayar;
            cout << "[Peringatan]: Uang pembayaran kurang sebesar Rp " << selisihKurang << "!" << endl;
            cout << "Masukkan kembali uang tunai yang mencukupi : Rp ";
            if (!bacaAngka(uangBayar)) return 1;
        }

        int uangKembalian = uangBayar - totalTagihanAkhir;
        cout << "Uang Kembalian Konsumen          : Rp " << uangKembalian << endl << endl;

        // Cetak Nota Struk Belanja (baseline masih di main sebagai pembanding)
        cetakGarisPemisah('=', 75);
        cout << "                           WARUNG MAKMUR JAYA" << endl;
        cout << "                      NOTA RESMI PENJUALAN RITEL" << endl;
        cout << "Waktu Transaksi : " << waktuTransaksi << endl;
        cout << "Kasir Bertugas  : " << namaKasir << endl;
        cetakGarisPemisah('-', 75);
        cout << setfill(' ')
             << left  << setw(4)  << "No"
             << left  << setw(26) << "Nama Barang"
             << left  << setw(8)  << "Qty"
             << right << setw(14) << "Harga"
             << right << setw(18) << "Subtotal" << endl;
        cetakGarisPemisah('-', 75);

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndexBarang[i];
            cout << setfill(' ')
                 << left  << setw(4)  << (i + 1)
                 << left  << setw(26) << namaBarang[idx]
                 << left  << setw(8)  << keranjangQty[i]
                 << right << setw(7)  << "Rp " << left << setw(7)  << hargaBarang[idx]
                 << right << setw(7)  << "Rp " << left << setw(11) << keranjangSubtotal[i] << endl;
        }
        cout << left << setfill(' ');
        cetakGarisPemisah('-', 75);
        cout << left << setw(38) << "Total Tagihan Akhir"   << ": Rp " << totalTagihanAkhir << endl
             << left << setw(38) << "Uang Pembayaran Tunai" << ": Rp " << uangBayar << endl
             << left << setw(38) << "Uang Kembalian"        << ": Rp " << uangKembalian << endl;
        cetakGarisPemisah('=', 75);
        cout << endl;

        // Akumulasi Statistik Shift Kasir
        totalPelangganShift++;
        totalOmsetShift += totalTagihanAkhir;

        // Konfirmasi Pelanggan Berikutnya
        cout << "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ";
        if (!bacaAngka(lanjutSesi)) return 1;

        while (lanjutSesi != 1 && lanjutSesi != 0) {
            cout << "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ";
            if (!bacaAngka(lanjutSesi)) return 1;
        }
        cout << endl;

    } while (lanjutSesi == 1);

    // ====================================================================
    // 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
    // ====================================================================
    cetakGarisPemisah('=', 75);
    cout << "                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR" << endl;
    cout << "                            WARUNG MAKMUR JAYA" << endl;
    cout << "                       Penanggung Jawab : " << namaKasir << endl;
    cout << "                       Waktu Penutupan  : " << waktuTransaksi << endl;
    cetakGarisPemisah('=', 75);
    cout << setfill(' ')
         << left << setw(28) << "Jumlah Pelanggan Dilayani" << ": " << totalPelangganShift << " Transaksi" << endl
         << left << setw(28) << "Total Omset Penjualan"     << ": Rp " << totalOmsetShift << endl
         << left << setw(28) << "Status Operasional Kasir"  << ": SHIFT SELESAI (KASIR RESMI DITUTUP)" << endl;
    cetakGarisPemisah('=', 75);

    // Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    return 0;
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *      -> [Inisialisasi Identitas Aturan 12 & 4 Data Master Paralel]
 *      -> [Panggil tampilkanHeaderProgram(...)]
 *      -> [do { Reset Buffer Keranjang -> Panggil tampilkanEtalase(...)
 *               -> Loop Input Item & Menu Guarding -> Kalkulasi Total
 *               -> Validasi Pembayaran Tunai -> Cetak Nota Struk
 *               -> Akumulasi Shift -> Cek lanjutSesi == 1 }]
 *      -> [Cetak Laporan Rekapitulasi Shift Harian]
 *      -> [Panggil tampilkanFooterProgram(...)]
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & MEKANISME MEMORI C++ (ATURAN 21):
 *    - <iostream> : Menyediakan objek stream 'cin' dan 'cout' berbasis buffer.
 *    - <iomanip>  : Menyediakan manipulator berparameter seperti 'setw(n)' dan
 *                   'setfill(c)'. Perhatian: 'setfill', 'left', dan 'right'
 *                   bersifat PERSISTEN (menempel pada stream cout), berbeda
 *                   dengan 'setw(n)' yang hanya berlaku untuk 1 item berikutnya!
 *                   Karena itu, program ini selalu mengembalikan state stream
 *                   ke 'left << setfill(' ')' agar format antar sesi tidak bocor.
 *    - <limits>   : Dipakai oleh 'numeric_limits<streamsize>::max()' pada fungsi
 *                   'bacaAngka()' untuk membuang sisa input non-numerik di buffer.
 *    - Array-to-Pointer Decay & 'const': Saat array dilewatkan ke fungsi C++,
 *      pointer hanya membawa alamat elemen ke-0, bukan informasi panjangnya.
 *      Oleh sebab itu 'int jumlahMaster' wajib ikut dikirim sebagai parameter.
 *      Penambahan 'const' pada parameter array ('const string kode[]') dan
 *      referensi ('const string&') menjaga data sumber agar read-only dan cepat.
 *
 * 3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
 *    - Saat ini 4 atribut produk masih terpisah menjadi 4 array paralel
 *      (kodeBarang[], namaBarang[], kategoriBarang[], hargaBarang[]) dan
 *      prosedur 'tampilkanEtalase()' harus menerima kelima argumen tersebut.
 *    - Pada paradigma OOP nanti, data dan perilaku tersebut disatukan ke dalam
 *      blueprint/cetakan objek, sehingga daftar argumen panjang tidak lagi
 *      diperlukan karena objek sudah membawa datanya sendiri.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Menghitung panjang array di dalam prosedur dengan 'sizeof(kode)/sizeof(kode[0])':
 *      hasilnya salah karena di dalam parameter fungsi, 'kode' sudah menjadi pointer!
 *    - Lupa mereset 'jumlahItemKeranjang = 0' pada awal iterasi 'do-while',
 *      menyebabkan belanjaan pelanggan ke-1 ikut tercetak pada pelanggan ke-2.
 *    - Lupa mereset 'left' dan 'setfill(' ')' setelah memakai 'right' atau karakter
 *      pengisi khusus sehingga tata letak kolom pada transaksi berikutnya berantakan.
 *    - Memanggil prosedur tanpa memperhatikan urutan dan tipe parameter formal.
 * ============================================================================
 */
