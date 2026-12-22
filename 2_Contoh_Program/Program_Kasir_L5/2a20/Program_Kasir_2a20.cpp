/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
 * dengan memperkenalkan FUNGSI BERPENILAI KEMBALI (Function with Return Value) serta
 * pembangkit jejak waktu sistem secara mandiri:
 * 1. Pemisahan Prosedur (void) vs Fungsi Berpenilai Kembali (return value):
 *    - Prosedur (void) tetap dipakai untuk aksi tampilan/efek samping seperti
 *      tampilkanHeaderProgram(), cetakGarisPemisah(), tampilkanEtalase(),
 *      cetakLaporanRekapitulasi(), dan tampilkanFooterProgram().
 *    - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
 *      a. hitungSubtotal(int harga, int kuantitas) -> int
 *      b. hitungKembalian(int totalTagihan, int uangBayar) -> int
 *      c. dapatkanWaktuSistem() -> string (format Indonesia: dd-mm-yyyy HH:mm:ss)
 * 2. Clean Main Orchestrator:
 *    Fungsi main() tidak lagi menghitung perkalian/pengurangan moneter secara mentah,
 *    melainkan memanggil fungsi modular dan mengorkestrasi sesi kasir multi-pelanggan.
 * 3. Klarifikasi Paradigma (Aturan 13):
 *    Di C++, fungsi dan prosedur ditulis langsung secara prosedural tanpa pembungkus
 *    class (berbeda dengan Java/C# yang secara sintaks mewajibkan class pembungkus).
 *    Pada tahap ini kita BELUM menerapkan PBO (Objek/Class); variabel di sini kelak
 *    menjadi Atribut/Field dan subprogram kelak menjadi Method saat masuk Seri 3a.
 *
 * STANDAR PENAMAAN INTERNASIONAL (C++ CORE GUIDELINES - NAMING CONVENTIONS):
 * 1. Fungsi & Prosedur : camelCase diawali kata kerja (verb), contoh: hitungSubtotal().
 * 2. Variabel & Parameter: camelCase deskriptif, contoh: totalTagihan, uangBayar.
 * 3. Konstanta Compile-Time: UPPER_SNAKE_CASE, contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * 4. Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs 4.3):
 *    Variabel konstanta identitas Aturan 12 (namaPengembang, namaMahasiswa,
 *    npmMahasiswa, kelasMahasiswa, versiProgram) sengaja memakai gaya camelCase
 *    (bukan UPPER_SNAKE_CASE) agar konsisten dengan kontrak template identitas
 *    lintas bahasa dan mudah dikenali mahasiswa saat mengisi biodata.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
 *   BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
 *   BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
 * - Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
 *   dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
 * - Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
 *   prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
 * ============================================================================
 */

#include <iostream> // Aliran input/output terminal standar (cin, cout, endl)
#include <string>   // Tipe data teks std::string untuk nama barang dan identitas
#include <iomanip>  // Manipulator format lebar kolom & perataan (setw, left, right, setfill)
#include <ctime>    // Pustaka waktu sistem (time_t, tm, localtime) untuk timestamp transaksi
#include <sstream>  // Aliran string di memori (ostringstream) agar format waktu tidak membocorkan state cout

using namespace std;

// ============================================================================
// DEKLARASI PROSEDUR MODULAR (VOID - EFEK SAMPING TAMPILAN)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas antarmuka secara dinamis agar kode tetap ringkas (DRY).
 */
void cetakGarisPemisah(char karakter = '=', int panjang = 75) {
    for (int i = 0; i < panjang; i++) {
        cout << karakter;
    }
    cout << endl;
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
 */
void tampilkanHeaderProgram(const string& namaPengembang,
                            const string& namaMahasiswa,
                            const string& npmMahasiswa,
                            const string& kelasMahasiswa,
                            const string& versiProgram) {
    cetakGarisPemisah('=', 75);
    cout << "             SISTEM KASIR WARUNG MAKMUR JAYA (" << versiProgram << ")" << endl;
    cout << "    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem" << endl;
    cetakGarisPemisah('=', 75);
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Nama       : " << namaMahasiswa << endl;
    cout << "Status     : Baseline Dosen " << versiProgram << " (Prosedural Modular)" << endl;
    cetakGarisPemisah('-', 75);
    cout << endl;
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
 * Ingat: Array C++ mengalami 'decay' menjadi pointer, sehingga ukuran 'jumlahMaster' wajib dikirim.
 */
void tampilkanEtalase(const string kode[],
                      const string nama[],
                      const string kategori[],
                      const int harga[],
                      int jumlahMaster) {
    cout << "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:" << endl;
    cout << left << setw(4)  << "No"
         << left << setw(10) << "Kode"
         << left << setw(26) << "Nama Barang"
         << left << setw(16) << "Kategori"
         << right << setw(14) << "Harga Satuan" << endl;
    cetakGarisPemisah('-', 75);

    for (int i = 0; i < jumlahMaster; i++) {
        cout << left << setw(4)  << (i + 1)
             << left << setw(10) << kode[i]
             << left << setw(26) << nama[i]
             << left << setw(16) << kategori[i]
             << right << setw(6) << "Rp " << right << setw(8) << harga[i] << endl;
    }
    // Pastikan state manipulator tetap netral setelah tabel selesai dicetak
    cout << left << setfill(' ');
    cetakGarisPemisah('-', 75);
}

/**
 * Prosedur 4: cetakLaporanRekapitulasi
 * Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
 */
void cetakLaporanRekapitulasi(const string& namaPengembang,
                              const string& waktuPenutupan,
                              int totalPelangganShift,
                              int totalOmsetShift) {
    cetakGarisPemisah('=', 75);
    cout << "             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR" << endl;
    cout << "                         WARUNG MAKMUR JAYA" << endl;
    cetakGarisPemisah('-', 75);
    cout << left << setw(28) << "Penanggung Jawab Kasir"    << ": " << namaPengembang << endl;
    cout << left << setw(28) << "Waktu Penutupan Shift"     << ": " << waktuPenutupan << endl;
    cout << left << setw(28) << "Jumlah Pelanggan Dilayani" << ": " << totalPelangganShift << " Transaksi" << endl;
    cout << left << setw(28) << "Total Omset Penjualan"     << ": Rp " << totalOmsetShift << endl;
    cout << left << setw(28) << "Status Operasional Kasir"  << ": SHIFT SELESAI (KASIR RESMI DITUTUP)" << endl;
    cetakGarisPemisah('=', 75);
}

/**
 * Prosedur 5: tampilkanFooterProgram
 * Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
 */
void tampilkanFooterProgram(const string& namaPengembang,
                            const string& namaMahasiswa,
                            const string& npmMahasiswa,
                            const string& kelasMahasiswa,
                            const string& versiProgram) {
    cout << endl;
    cetakGarisPemisah('=', 75);
    cout << "               TERIMA KASIH ATAS KUNJUNGAN ANDA" << endl;
    cout << "          Barang yang sudah dibeli dapat ditukar dalam" << endl;
    cout << "             waktu maksimal 1x24 jam dengan struk sah." << endl;
    cetakGarisPemisah('-', 75);
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Nama       : " << namaMahasiswa << endl;
    cout << "Versi      : " << versiProgram << " (Sesi Kasir Berakhir Aman)" << endl;
    cetakGarisPemisah('=', 75);
}

// ============================================================================
// DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal (Pure Function)
 * Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
 */
int hitungSubtotal(int harga, int kuantitas) {
    return harga * kuantitas;
}

/**
 * Fungsi 2: hitungKembalian (Pure Function)
 * Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
 */
int hitungKembalian(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Membaca jam sistem komputer dan memformatnya ke pola Indonesia: dd-mm-yyyy HH:mm:ss.
 * Memakai std::ostringstream lokal agar std::setfill('0') tidak bocor ke std::cout.
 */
string dapatkanWaktuSistem() {
    time_t waktuSekarang = time(nullptr);
    tm* lokal = localtime(&waktuSekarang);

    // Fallback aman bila localtime mengembalikan pointer null
    if (lokal == nullptr) {
        return "01-01-2026 00:00:00";
    }

    ostringstream penyusunWaktu;
    penyusunWaktu << setfill('0')
                  << setw(2) << lokal->tm_mday << "-"
                  << setw(2) << (lokal->tm_mon + 1) << "-"
                  << setw(4) << (lokal->tm_year + 1900) << " "
                  << setw(2) << lokal->tm_hour << ":"
                  << setw(2) << lokal->tm_min << ":"
                  << setw(2) << lokal->tm_sec;
    return penyusunWaktu.str();
}

// ============================================================================
// FUNGSI UTAMA (MAIN ORCHESTRATOR)
// ============================================================================
int main() {
    // --------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
    // --------------------------------------------------------------------
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 2a20";

    // --------------------------------------------------------------------
    // 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
    // --------------------------------------------------------------------
    // Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
    // 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
    // 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
    // 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
    // 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
    const int JUMLAH_MASTER = 4;

    string kodeBarang[JUMLAH_MASTER]     = {"BRG03", "BRG14", "BRG07", "BRG20"};
    string namaBarang[JUMLAH_MASTER]     = {
        "Minyak Goreng Sawit",
        "Deterjen Bubuk Bersih",
        "Teh Celup Melati",
        "Air Mineral Galon"
    };
    string kategoriBarang[JUMLAH_MASTER] = {"Sembako", "Perlengkapan", "Minuman", "Minuman"};
    int hargaBarang[JUMLAH_MASTER]       = {35000, 19500, 8000, 20000};

    // Akumulator rekapitulasi shift kasir lintas sesi
    int totalPelangganShift = 0;
    int totalOmsetShift = 0;
    int lanjutSesi = 0;

    // Tampilkan Header pembuka program beserta identitas Aturan 12
    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    // --------------------------------------------------------------------
    // 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // --------------------------------------------------------------------
    do {
        // Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
        const int MAX_KERANJANG = 20;
        int keranjangIndexBarang[MAX_KERANJANG];
        int keranjangQty[MAX_KERANJANG];
        int keranjangSubtotal[MAX_KERANJANG];
        int jumlahItemKeranjang = 0;

        string waktuTransaksi = dapatkanWaktuSistem();

        cout << ">>> MEMULAI TRANSAKSI PELANGGAN KE-" << (totalPelangganShift + 1) << " <<<" << endl;
        cout << "Waktu Sistem : " << waktuTransaksi << endl;
        cetakGarisPemisah('-', 75);

        tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

        // Pengisian keranjang dinamis ('while' loop)
        int lanjutBelanja = 1;
        while (lanjutBelanja == 1) {
            if (jumlahItemKeranjang >= MAX_KERANJANG) {
                cout << "[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal "
                     << MAX_KERANJANG << " item)!" << endl;
                break;
            }

            int nomorPilihan = 0;
            cout << "\nPilih Nomor Barang (1 - " << JUMLAH_MASTER << ") : ";
            cin >> nomorPilihan;

            // Menu Guarding: Pastikan nomor barang valid dalam rentang 1..JUMLAH_MASTER
            while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                cout << "[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai "
                     << JUMLAH_MASTER << " : ";
                cin >> nomorPilihan;
            }

            int indexDipilih = nomorPilihan - 1;
            int qtyBeli = 0;
            cout << "Masukkan Jumlah Kuantitas Beli : ";
            cin >> qtyBeli;

            // Menu Guarding: Pastikan kuantitas minimal 1 unit
            while (qtyBeli <= 0) {
                cout << "[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ";
                cin >> qtyBeli;
            }

            // Delegasikan perhitungan subtotal ke fungsi hitungSubtotal() (bukan rumus terbuka)
            int subtotalItem = hitungSubtotal(hargaBarang[indexDipilih], qtyBeli);

            keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
            keranjangQty[jumlahItemKeranjang]         = qtyBeli;
            keranjangSubtotal[jumlahItemKeranjang]    = subtotalItem;
            jumlahItemKeranjang++;

            cout << ">> Item berhasil ditambahkan: " << namaBarang[indexDipilih]
                 << " (" << qtyBeli << " x Rp " << hargaBarang[indexDipilih]
                 << ") = Rp " << subtotalItem << endl;

            cout << "Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ";
            cin >> lanjutBelanja;

            while (lanjutBelanja != 1 && lanjutBelanja != 0) {
                cout << "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ";
                cin >> lanjutBelanja;
            }
        }

        // Hitung total kotor dari akumulasi keranjang
        int totalBelanjaKotor = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            totalBelanjaKotor += keranjangSubtotal[i];
        }

        // Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
        int diskonBelanja = 0;
        int totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        cout << endl;
        cetakGarisPemisah('=', 75);
        cout << "RINGKASAN PEMBAYARAN KONSUMEN" << endl;
        cetakGarisPemisah('-', 75);
        cout << left << setw(28) << "Total Belanja Kotor" << ": Rp " << totalBelanjaKotor << endl;
        cout << left << setw(28) << "Diskon Belanja"      << ": Rp " << diskonBelanja << endl;
        cout << left << setw(28) << "Total Tagihan Akhir" << ": Rp " << totalTagihanAkhir << endl;
        cetakGarisPemisah('-', 75);

        // Pembayaran tunai & validasi uang kurang via 'while' loop
        int uangBayar = 0;
        cout << "Masukkan Uang Pembayaran Tunai : Rp ";
        cin >> uangBayar;

        while (uangBayar < totalTagihanAkhir) {
            int selisihKurang = totalTagihanAkhir - uangBayar;
            cout << "[Peringatan]: Uang pembayaran kurang sebesar Rp " << selisihKurang << "!" << endl;
            cout << "Masukkan kembali uang tunai yang mencukupi : Rp ";
            cin >> uangBayar;
        }

        // Delegasikan perhitungan kembalian ke fungsi hitungKembalian()
        int uangKembalian = hitungKembalian(totalTagihanAkhir, uangBayar);
        cout << "Uang Kembalian Konsumen          : Rp " << uangKembalian << endl;
        cout << endl;

        // Cetak nota struk belanja sesi ini
        cetakGarisPemisah('=', 75);
        cout << "                      WARUNG MAKMUR JAYA" << endl;
        cout << "                 NOTA RESMI PENJUALAN RITEL" << endl;
        cout << "Waktu Transaksi : " << waktuTransaksi << endl;
        cout << "Kasir Bertugas  : " << namaMahasiswa << " (" << npmMahasiswa << ")" << endl;
        cetakGarisPemisah('-', 75);
        cout << left << setw(4)  << "No"
             << left << setw(26) << "Nama Barang"
             << left << setw(8)  << "Qty"
             << right << setw(14) << "Harga"
             << right << setw(18) << "Subtotal" << endl;
        cetakGarisPemisah('-', 75);

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndexBarang[i];
            cout << left << setw(4)  << (i + 1)
                 << left << setw(26) << namaBarang[idx]
                 << left << setw(8)  << keranjangQty[i]
                 << right << setw(6) << "Rp " << right << setw(8) << hargaBarang[idx]
                 << right << setw(7) << "Rp " << right << setw(11) << keranjangSubtotal[i] << endl;
        }
        // Reset state perataan & fill agar tidak terbawa ke bagian berikutnya
        cout << left << setfill(' ');
        cetakGarisPemisah('-', 75);
        cout << left << setw(38) << "Total Tagihan Akhir"   << ": Rp " << totalTagihanAkhir << endl;
        cout << left << setw(38) << "Uang Pembayaran Tunai" << ": Rp " << uangBayar << endl;
        cout << left << setw(38) << "Uang Kembalian"        << ": Rp " << uangKembalian << endl;
        cetakGarisPemisah('=', 75);
        cout << endl;

        // Akumulasi statistik shift kasir
        totalPelangganShift++;
        totalOmsetShift += totalTagihanAkhir;

        cout << "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ";
        cin >> lanjutSesi;

        while (lanjutSesi != 1 && lanjutSesi != 0) {
            cout << "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ";
            cin >> lanjutSesi;
        }
        cout << endl;

    } while (lanjutSesi == 1);

    // --------------------------------------------------------------------
    // 4. PENUTUPAN SHIFT & FOOTER PROGRAM
    // --------------------------------------------------------------------
    cetakLaporanRekapitulasi(namaPengembang, dapatkanWaktuSistem(), totalPelangganShift, totalOmsetShift);
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    return 0;
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
 *    [Mulai]
 *      -> tampilkanHeaderProgram(...)
 *      -> do {
 *           reset keranjang sesi lokal -> dapatkanWaktuSistem() -> tampilkanEtalase(...)
 *           -> while (lanjutBelanja == 1) { input + menu guarding -> hitungSubtotal(...) }
 *           -> hitung total kotor & validasi bayar tunai -> hitungKembalian(...)
 *           -> cetak nota belanja -> akumulasi totalPelangganShift & totalOmsetShift
 *         } while (lanjutSesi == 1)
 *      -> cetakLaporanRekapitulasi(...)
 *      -> tampilkanFooterProgram(...)
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA BARU (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    a. <ctime> (C Time Library):
 *       - time(nullptr) mengembalikan jumlah detik sejak Unix Epoch (1 Jan 1970 UTC)
 *         bertipe time_t.
 *       - localtime(&waktuSekarang) menerjemahkan nilai epoch tersebut menjadi struct tm
 *         berdasarkan zona waktu lokal komputer.
 *       - Catatan penting struct tm: 'tm_mon' dimulai dari 0 (Januari = 0, sehingga
 *         wajib + 1), sedangkan 'tm_year' dihitung sejak tahun 1900 (wajib + 1900).
 *    b. <sstream> (String Stream / std::ostringstream):
 *       - Bertindak seperti "kanvas teks di RAM" yang menerima operator << layaknya cout,
 *         tetapi hasilnya dirangkai menjadi string utuh lewat .str().
 *       - Alasan pemilihan: Jika kita memakai setfill('0') langsung pada std::cout,
 *         pengaturan karakter pengisi '0' akan menempel permanen pada std::cout dan
 *         merusak perataan tabel di transaksi berikutnya! Dengan ostringstream lokal,
 *         efek setfill('0') terisolasi total dan tidak bocor ke std::cout.
 *
 * 3. PROSEDUR (VOID) VS FUNGSI BERPENILAI KEMBALI (RETURN VALUE):
 *    - Prosedur (void) melakukan aksi/efek samping ke terminal (cetak header, etalase,
 *      rekapitulasi, footer) dan tidak bisa disarangkan sebagai argumen fungsi lain.
 *    - Fungsi berpenilai kembali (int/string) memproses input dan melemparkan hasil
 *      via 'return'. Karena murni (pure function), hitungSubtotal() dan hitungKembalian()
 *      mudah diuji secara terisolasi tanpa menjalankan seluruh alur menu kasir.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menambahkan +1 pada tm_mon atau +1900 pada tm_year sehingga tanggal tampil
 *      mundur satu bulan atau tertulis tahun 126.
 *    - Menulis setfill('0') di std::cout tanpa mengembalikannya ke setfill(' '),
 *      menyebabkan kolom teks tabel etalase/struk penuh angka nol '00000'.
 *    - Menulis logika aritmetika berulang langsung di main() alih-alih memanggil fungsi,
 *      yang membuat kode sulit dipelihara saat aturan diskon atau pajak berubah.
 * ============================================================================
 */
