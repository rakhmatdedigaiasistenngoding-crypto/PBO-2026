/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
 * Bahasa       : C++ (Acuan Dasar / Baseline Reference & Scaffolding Sintaks)
 * Paradigma    : Prosedural Modular + Array Paralel (BELUM menggunakan Class OOP)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
 * Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
 * kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
 * pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
 * 1. Persistensi Transaksi (Append Mode File I/O - std::ios::app):
 *    Setiap transaksi sah yang sudah lunas langsung ditulis ke akhir berkas
 *    'riwayat_transaksi.csv' menggunakan prosedur 'catatRiwayatTransaksiKeCSV()'
 *    tanpa menimpa transaksi pelanggan sebelumnya.
 * 2. Auto-Header CSV Generation:
 *    Program mengecek apakah 'riwayat_transaksi.csv' sudah ada dan berisi data.
 *    Jika belum ada, baris header 11 kolom otomatis ditulis di awal berkas;
 *    jika sudah ada, baris transaksi baru langsung disambung (append) di bawahnya.
 * 3. Itemized Transaction Log (11 Kolom Baseline):
 *    Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
 *    dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
 *    qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
 * 4. Defensive Input & File Guarding:
 *    Melindungi program dari berkas katalog hilang/kosong (exit code 1), pilihan
 *    menu tidak valid, checkout keranjang kosong, kuantitas <= 0, overstock,
 *    serta uang tunai kurang bayar.
 * 5. Clean Main Architecture:
 *    Fungsi 'main()' tetap super ramping (<= 35 baris kode non-komentar) sebagai
 *    orkestrator alur tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (ISO C++ NAMING CONVENTIONS - ATURAN 4.3):
 * - camelCase        : digunakan untuk nama fungsi, prosedur, dan variabel lokal
 *                      (contoh: 'muatKatalogDariCSV', 'totalTagihanBersih').
 * - UPPER_SNAKE_CASE : standar industri C++ untuk konstanta kapasitas/batas tetap
 *                      (contoh: 'KAPASITAS_MAX', 'KAPASITAS_KERANJANG').
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima konstanta/variabel template identitas di 'main()' sengaja memakai gaya
 *   camelCase ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
 *   'versiProgram') agar selaras dengan kontrak template watermarking Aturan 12
 *   sehingga mahasiswa dapat langsung mengedit nilainya tanpa kebingungan.
 *
 * JEMBATAN TRANSISI KONSEPTUAL MENUJU PBO (ATURAN 13):
 * - C++ memungkinkan penulisan fungsi 'main()' secara langsung tanpa pembungkus
 *   class (berbeda dengan Java/C# yang secara sintaks wajib membungkus kode di
 *   dalam class sejak baris pertama meski paradigmanya masih prosedural).
 * - Variabel & array paralel yang berdiri sendiri di sini kelak akan dibungkus
 *   menjadi Atribut/Field milik objek pada Seri 3a, sedangkan fungsi/prosedur
 *   independen akan berevolusi menjadi Method di dalam Class.
 *
 * METODE EVALUASI MISSING CODE (ATURAN 9):
 * - Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
 *   (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
 * - Mahasiswa bertugas memperluas katalog menjadi 10 item acak beserta kolom
 *   satuan, menambahkan fitur void item/diskon/audit stok kritis, serta
 *   membuat prosedur pencatatan riwayat 12 kolom berakhiran NPM masing-masing.
 * ============================================================================
 */

#include <iostream>  // Stream I/O standar terminal (cin, cout)
#include <iomanip>   // Manipulator format tabel terminal (setw, left, right, setfill)
#include <fstream>   // Stream berkas input & output (ifstream, ofstream, ios::app)
#include <sstream>   // Adapter string ke stream untuk memecah token CSV (stringstream)
#include <string>    // Tipe data teks modern C++ (std::string, getline)

using namespace std;

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
// ============================================================================

// Mencetak garis pembatas terminal secara rapi agar tampilan struk dan tabel simetris.
void cetakGarisPemisah(char karakter, int panjang) {
    for (int i = 0; i < panjang; i++) {
        cout << karakter;
    }
    cout << "\n";
}

// Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah Indonesia (contoh: 61500 -> "61.500").
string formatRupiah(int nominal) {
    if (nominal == 0) {
        return "0";
    }
    bool negatif = (nominal < 0);
    long long nilai = negatif ? -static_cast<long long>(nominal) : static_cast<long long>(nominal);
    string digit = to_string(nilai);
    string hasil = "";
    int hitung = 0;

    // Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
    for (int i = static_cast<int>(digit.size()) - 1; i >= 0; i--) {
        if (hitung > 0 && hitung % 3 == 0) {
            hasil = "." + hasil;
        }
        hasil = digit[i] + hasil;
        hitung++;
    }
    return negatif ? ("-" + hasil) : hasil;
}

// Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
void tampilkanHeaderProgram(const string& namaPengembang, const string& namaMahasiswa,
                            const string& npmMahasiswa, const string& kelasMahasiswa,
                            const string& versiProgram) {
    cetakGarisPemisah('=', 80);
    cout << "         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (" << versiProgram << ")\n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n";
    cout << "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    cetakGarisPemisah('-', 80);
    cout << "   Pengembang : " << namaPengembang << "\n";
    cout << "   Mahasiswa  : " << namaMahasiswa << "\n";
    cout << "   NPM        : " << npmMahasiswa << "\n";
    cout << "   Kelas      : " << kelasMahasiswa << "\n";
    cout << "   Versi      : " << versiProgram << "\n";
    cetakGarisPemisah('=', 80);
}

// Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
void tampilkanFooterProgram(const string& namaPengembang, const string& namaMahasiswa,
                            const string& npmMahasiswa, const string& kelasMahasiswa,
                            const string& versiProgram) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI\n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n";
    cout << "             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    cetakGarisPemisah('-', 80);
    cout << "   Pengembang : " << namaPengembang << "\n";
    cout << "   Mahasiswa  : " << namaMahasiswa << "\n";
    cout << "   NPM        : " << npmMahasiswa << "\n";
    cout << "   Kelas      : " << kelasMahasiswa << "\n";
    cout << "   Versi      : " << versiProgram << "\n";
    cetakGarisPemisah('=', 80);
}

// Menampilkan tabel katalog etalase aktif dari array paralel di RAM (tanpa kolom satuan sesuai Missing Code).
void tampilkanEtalase(const string kode[], const string nama[], const string kategori[],
                      const int harga[], const int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "                     KATALOG ETALASE PRODUK TOKO AKTIF\n";
    cetakGarisPemisah('-', 80);
    cout << setfill(' ') << left
         << setw(5)  << "No"
         << setw(7)  << "Kode"
         << setw(34) << "Nama Produk"
         << setw(14) << "Kategori"
         << setw(7)  << "Stok"
         << setw(13) << "Harga Satuan" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahMaster; i++) {
        cout << setfill(' ') << left
             << setw(5)  << (i + 1)
             << setw(7)  << kode[i]
             << setw(34) << nama[i]
             << setw(14) << kategori[i]
             << setw(7)  << stok[i]
             << "Rp " << formatRupiah(harga[i]) << "\n";
    }
    cout << setfill(' ') << left; // Reset state stream agar tidak bocor ke bagian output lain
    cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
// ============================================================================

// Menghapus spasi, tab, serta karakter CR/LF ('\r', '\n') di awal dan akhir string.
string trimString(const string& teks) {
    size_t awal = teks.find_first_not_of(" \t\r\n");
    if (awal == string::npos) {
        return "";
    }
    size_t akhir = teks.find_last_not_of(" \t\r\n");
    return teks.substr(awal, (akhir - awal + 1));
}

// Membaca master katalog dari berkas CSV eksternal ke array paralel RAM; mengembalikan -1 jika berkas gagal dibuka.
int muatKatalogDariCSV(const string& namaBerkas, string kode[], string nama[],
                       string kategori[], int harga[], int stok[], int kapasitasMaksimal) {
    cout << "[INFO SISTEM] Membuka berkas master: " << namaBerkas << " ...\n";

    ifstream berkas(namaBerkas.c_str()); // Membuka stream baca dari disk ke memori
    if (!berkas.is_open()) {
        cout << "[GALAT FATAL] Berkas '" << namaBerkas << "' tidak ditemukan atau tidak dapat dibuka!\n";
        return -1;
    }

    string baris;
    // Lewati baris pertama (header CSV) agar kata "harga" atau "stok" tidak ikut di-parse menjadi angka.
    if (!getline(berkas, baris)) {
        cout << "[PERINGATAN] Berkas master kosong tanpa konten!\n";
        berkas.close();
        return 0;
    }

    int jumlah = 0;
    while (getline(berkas, baris) && jumlah < kapasitasMaksimal) {
        string barisBersih = trimString(baris);
        if (barisBersih.empty()) {
            continue;
        }

        stringstream ss(barisBersih);
        string strKode, strNama, strKategori, strHarga, strStok;

        if (getline(ss, strKode, ',') &&
            getline(ss, strNama, ',') &&
            getline(ss, strKategori, ',') &&
            getline(ss, strHarga, ',') &&
            getline(ss, strStok, ',')) {
            try {
                kode[jumlah]     = trimString(strKode);
                nama[jumlah]     = trimString(strNama);
                kategori[jumlah] = trimString(strKategori);
                harga[jumlah]    = stoi(trimString(strHarga));
                stok[jumlah]     = stoi(trimString(strStok));
                jumlah++;
            } catch (...) {
                cout << "[PERINGATAN] Melewati baris katalog tidak valid: " << barisBersih << "\n";
            }
        }
    }

    berkas.close();
    cout << "[INFO SISTEM] Berhasil memuat " << jumlah << " produk aktif ke dalam memori kerja (RAM).\n";
    return jumlah;
}

// Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE (ios::app) ke berkas CSV persisten.
void catatRiwayatTransaksiKeCSV(const string& namaBerkas, int noTransaksi, const string& waktu,
                                const string kodeKeranjang[], const string namaKeranjang[],
                                const string kategoriKeranjang[], const int qtyKeranjang[],
                                const int hargaKeranjang[], const int subtotalKeranjang[],
                                int jumlahItemKeranjang, int totalTagihan, int uangBayar, int kembalian) {
    // Cek apakah berkas sudah ada dan tidak kosong sebelum menulis agar header CSV tidak tertulis ganda.
    bool berkasSudahAda = false;
    ifstream cekBerkas(namaBerkas.c_str()); // Mengintip keberadaan dan isi awal berkas sebelum mode append
    if (cekBerkas.is_open() && cekBerkas.peek() != ifstream::traits_type::eof()) { // peek() mengecek byte pertama tanpa menggeser pointer
        berkasSudahAda = true;
    }
    if (cekBerkas.is_open()) {
        cekBerkas.close(); // Tutup handle baca terlebih dahulu agar tidak mengunci berkas di OS Windows
    }

    // Buka berkas dalam APPEND MODE (ios::app) agar pointer penulisan otomatis melompat ke akhir berkas.
    ofstream berkas(namaBerkas.c_str(), ios::app); // Fitur baru 2b20: mode append menjaga riwayat lama tetap utuh
    if (!berkas.is_open()) {
        cout << "[PERINGATAN SISTEM] Gagal membuka berkas '" << namaBerkas << "' untuk mencatat riwayat!\n";
        return;
    }

    // Auto-Header Generation: tulis baris judul 11 kolom hanya ketika berkas baru dibuat/masih kosong.
    if (!berkasSudahAda) {
        berkas << "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,"
               << "harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n";
    }

    // Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        berkas << noTransaksi << ","
               << waktu << ","
               << kodeKeranjang[i] << ","
               << namaKeranjang[i] << ","
               << kategoriKeranjang[i] << ","
               << qtyKeranjang[i] << ","
               << hargaKeranjang[i] << ","
               << subtotalKeranjang[i] << ","
               << totalTagihan << ","
               << uangBayar << ","
               << kembalian << "\n";
    }

    berkas.flush(); // Pastikan seluruh byte di buffer RAM langsung disinkronkan ke penyimpanan disk
    berkas.close();
    cout << "[INFO SISTEM] Riwayat transaksi #" << noTransaksi
         << " berhasil disimpan permanen ke berkas '" << namaBerkas << "'.\n";
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
// ============================================================================

// Menghitung subtotal harga per baris item belanja.
int hitungSubtotal(int harga, int kuantitas) {
    return harga * kuantitas;
}

// Menghitung uang kembalian tunai pelanggan.
int hitungKembalian(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

// Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
string dapatkanWaktuSistem() {
    return "17-11-2026 10:30:00";
}

// Memastikan nomor menu berada dalam rentang 0 (selesai) sampai jumlahMaster.
bool isPilihanAtauSelesaiValid(int pilihan, int jumlahMaster) {
    return (pilihan >= 0 && pilihan <= jumlahMaster);
}

// Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
bool isKuantitasValid(int kuantitas) {
    return (kuantitas > 0);
}

// Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
bool isStokCukup(int stokTersedia, int kuantitasBeli) {
    return (kuantitasBeli <= stokTersedia);
}

// Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
bool isUangKurang(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

// Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
bool isKonfirmasiValid(int pilihan) {
    return (pilihan == 0 || pilihan == 1);
}

// Membaca satu input integer secara aman agar karakter non-angka tidak membuat std::cin macet (failbit).
bool bacaAngkaAman(int& hasil) {
    if (cin >> hasil) {
        return true;
    }
    if (cin.eof()) {
        return false;
    }
    cin.clear();
    cin.ignore(10000, '\n');
    return false;
}

// Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
bool konfirmasiLanjutSesi() {
    int pilihan = -1;
    do {
        cout << "\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ";
        if (!bacaAngkaAman(pilihan)) {
            if (cin.eof()) {
                return false;
            }
            pilihan = -1;
        }
        if (!isKonfirmasiValid(pilihan)) {
            cout << "[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n";
        }
    } while (!isKonfirmasiValid(pilihan));
    return (pilihan == 1);
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
// ============================================================================

// Mengurangi sisa stok master di RAM secara in-place setelah transaksi pembayaran lunas.
void kurangiStokMaster(int stokMaster[], const int keranjangIndeks[],
                       const int keranjangQty[], int jumlahItemKeranjang) {
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        stokMaster[idx] -= keranjangQty[i];
    }
}

// Mencetak nota resmi struk belanja ke terminal dan menjaga state manipulator stream tetap bersih.
void cetakStrukBelanja(int noPelanggan, const string& waktuTransaksi, const string& kasirBertugas,
                       const string namaKeranjang[], const int qtyKeranjang[],
                       const int hargaKeranjang[], const int subtotalKeranjang[],
                       int jumlahItemKeranjang, int totalTagihanBersih,
                       int uangBayar, int uangKembalian) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                          NOTA RESMI STRUK BELANJA\n";
    cout << "                            WARUNG MAKMUR JAYA\n";
    cout << "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung\n";
    cetakGarisPemisah('-', 80);
    cout << "Waktu Transaksi : " << waktuTransaksi << " WIB\n";
    cout << "No. Pelanggan   : #" << noPelanggan << "\n";
    cout << "Kasir Bertugas  : " << kasirBertugas << "\n";
    cetakGarisPemisah('-', 80);
    cout << "Rincian Belanja:\n";

    for (int i = 0; i < jumlahItemKeranjang; i++) {
        string barisHarga = "   " + to_string(qtyKeranjang[i]) + " x Rp " + formatRupiah(hargaKeranjang[i]);
        cout << (i + 1) << ". " << namaKeranjang[i] << "\n";
        cout << setfill(' ') << left << setw(42) << barisHarga
             << "= Rp " << formatRupiah(subtotalKeranjang[i]) << "\n";
    }

    cetakGarisPemisah('-', 80);
    cout << setfill(' ') << left;
    cout << setw(42) << "Total Belanja Kotor"   << ": Rp " << formatRupiah(totalTagihanBersih) << "\n";
    cout << setw(42) << "Total Potongan Diskon" << ": Rp 0\n";
    cout << setw(42) << "TOTAL TAGIHAN BERSIH"  << ": Rp " << formatRupiah(totalTagihanBersih) << "\n";
    cout << setw(42) << "Uang Tunai Diterima"   << ": Rp " << formatRupiah(uangBayar) << "\n";
    cout << setw(42) << "Uang Kembalian Tunai"  << ": Rp " << formatRupiah(uangKembalian) << "\n";
    cetakGarisPemisah('=', 80);
    cout << "   Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    cout << "   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n";
    cetakGarisPemisah('=', 80);
}

// Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, const string& waktuTutup,
                              const string kode[], const string nama[], const int stok[],
                              int jumlahMaster, const string& namaBerkasRiwayat) {
    int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;

    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                    LAPORAN REKAPITULASI PENUTUPAN SHIFT\n";
    cetakGarisPemisah('=', 80);
    cout << setfill(' ') << left;
    cout << setw(27) << "Waktu Penutupan Kasir"    << ": " << waktuTutup << " WIB\n";
    cout << setw(27) << "Total Pelanggan Dilayani" << ": " << totalPelanggan << " Orang\n";
    cout << setw(27) << "Total Omset Penjualan"    << ": Rp " << formatRupiah(totalOmset) << "\n";
    cout << setw(27) << "Rata-rata Transaksi"      << ": Rp " << formatRupiah(rataRata) << "\n";
    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)\n";
    cetakGarisPemisah('-', 80);
    cout << setw(5)  << "No"
         << setw(7)  << "Kode"
         << setw(34) << "Nama Produk"
         << setw(11) << "Sisa Stok"
         << setw(23) << "Status Gudang" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahMaster; i++) {
        string teksStok = to_string(stok[i]) + " unit";
        string statusGudang = (stok[i] <= 10) ? "Stok Kritis" : "Stok Aman";
        cout << setfill(' ') << left
             << setw(5)  << (i + 1)
             << setw(7)  << kode[i]
             << setw(34) << nama[i]
             << setw(11) << teksStok
             << setw(23) << statusGudang << "\n";
    }
    cout << setfill(' ') << left;
    cetakGarisPemisah('-', 80);
    cout << "Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '"
         << namaBerkasRiwayat << "'.\n";
    cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
// ============================================================================

// Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
int layaniTransaksiPelanggan(int noPelanggan, const string kode[], const string nama[],
                             const string kategori[], const int harga[], int stok[],
                             int jumlahMaster, const string& namaBerkasRiwayat,
                             const string& namaKasir) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                SESI TRANSAKSI KASIR - PELANGGAN #" << noPelanggan << "\n";
    cetakGarisPemisah('=', 80);
    tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

    const int KAPASITAS_KERANJANG = 20;
    int keranjangIndeks[KAPASITAS_KERANJANG];
    string keranjangKode[KAPASITAS_KERANJANG];
    string keranjangNama[KAPASITAS_KERANJANG];
    string keranjangKategori[KAPASITAS_KERANJANG];
    int keranjangQty[KAPASITAS_KERANJANG];
    int keranjangHarga[KAPASITAS_KERANJANG];
    int keranjangSubtotal[KAPASITAS_KERANJANG];
    int jumlahItemKeranjang = 0;

    // Loop input produk berulang hingga kasir mengetik 0 (dan keranjang tidak kosong) atau keranjang penuh.
    while (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
        int pilihanNomor = -1;
        cout << "\n>>> Masukkan Nomor Produk Pilihan (1-" << jumlahMaster << ", atau 0 untuk Selesai Belanja): ";
        if (!bacaAngkaAman(pilihanNomor)) {
            if (cin.eof()) {
                break;
            }
            pilihanNomor = -1;
        }

        if (!isPilihanAtauSelesaiValid(pilihanNomor, jumlahMaster)) {
            cout << "[PERINGATAN] Nomor produk tidak valid! Pilih 1-" << jumlahMaster
                 << " atau 0 untuk selesai.\n";
            continue;
        }

        if (pilihanNomor == 0) {
            if (jumlahItemKeranjang == 0) {
                cout << "[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.\n";
                continue;
            }
            break;
        }

        int idx = pilihanNomor - 1;
        cout << "    Nama Barang Dipilih : " << nama[idx] << "\n";
        cout << "    Harga Satuan        : Rp " << formatRupiah(harga[idx]) << "\n";
        cout << "    Stok Tersedia       : " << stok[idx] << " unit\n";

        if (stok[idx] <= 0) {
            cout << "[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.\n";
            continue;
        }

        int kuantitasBeli = 0;
        do {
            cout << ">>> Masukkan Jumlah Kuantitas Beli: ";
            if (!bacaAngkaAman(kuantitasBeli)) {
                if (cin.eof()) {
                    return 0;
                }
                kuantitasBeli = 0;
            }
            if (!isKuantitasValid(kuantitasBeli)) {
                cout << "[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.\n";
            } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
                cout << "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: "
                     << stok[idx] << " unit. Silakan ulangi.\n";
            }
        } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

        int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
        keranjangIndeks[jumlahItemKeranjang]   = idx;
        keranjangKode[jumlahItemKeranjang]     = kode[idx];
        keranjangNama[jumlahItemKeranjang]     = nama[idx];
        keranjangKategori[jumlahItemKeranjang] = kategori[idx];
        keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
        keranjangHarga[jumlahItemKeranjang]    = harga[idx];
        keranjangSubtotal[jumlahItemKeranjang] = subtotal;
        jumlahItemKeranjang++;

        cout << "    [OK] " << kuantitasBeli << " unit " << nama[idx]
             << " berhasil dimasukkan ke keranjang.\n";
    }

    if (jumlahItemKeranjang == 0) {
        return 0;
    }

    int totalTagihanBersih = 0;
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        totalTagihanBersih += keranjangSubtotal[i];
    }

    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "                    TOTAL TAGIHAN PEMBELIAN: Rp " << formatRupiah(totalTagihanBersih) << "\n";
    cetakGarisPemisah('-', 80);

    int uangBayar = 0;
    do {
        cout << ">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ";
        if (!bacaAngkaAman(uangBayar)) {
            if (cin.eof()) {
                return 0;
            }
            uangBayar = -1;
        }
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            int kekurangan = totalTagihanBersih - uangBayar;
            cout << "[PERINGATAN] Uang pembayaran tidak mencukupi!\n";
            cout << "Kekurangan Uang : Rp " << formatRupiah(kekurangan)
                 << ". Silakan masukkan nominal yang cukup.\n";
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar));

    int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
    string waktuTransaksi = dapatkanWaktuSistem();

    // Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);
    cetakStrukBelanja(noPelanggan, waktuTransaksi, namaKasir, keranjangNama, keranjangQty,
                      keranjangHarga, keranjangSubtotal, jumlahItemKeranjang,
                      totalTagihanBersih, uangBayar, uangKembalian);
    catatRiwayatTransaksiKeCSV(namaBerkasRiwayat, noPelanggan, waktuTransaksi,
                               keranjangKode, keranjangNama, keranjangKategori,
                               keranjangQty, keranjangHarga, keranjangSubtotal,
                               jumlahItemKeranjang, totalTagihanBersih, uangBayar, uangKembalian);

    return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
// ============================================================================

int main() {
    // Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 2b20";

    const int KAPASITAS_MAX = 50;
    const string NAMA_BERKAS_KATALOG = "katalog_master.csv";
    const string NAMA_BERKAS_RIWAYAT = "riwayat_transaksi.csv";

    string kode[KAPASITAS_MAX], nama[KAPASITAS_MAX], kategori[KAPASITAS_MAX];
    int harga[KAPASITAS_MAX], stok[KAPASITAS_MAX];

    tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

    int jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_KATALOG, kode, nama, kategori, harga, stok, KAPASITAS_MAX);
    if (jumlahMaster <= 0) {
        cout << "[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!\n";
        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
        return 1;
    }

    int totalPelanggan = 0;
    int totalOmset = 0;
    do {
        totalPelanggan++;
        totalOmset += layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok,
                                               jumlahMaster, NAMA_BERKAS_RIWAYAT, namaPengembang);
    } while (konfirmasiLanjutSesi());

    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(),
                             kode, nama, stok, jumlahMaster, NAMA_BERKAS_RIWAYAT);
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    return 0;
}

/**
 * ============================================================================
 * CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [main()]
 *       |
 *       v
 *    [tampilkanHeaderProgram()] --> Cetak identitas pengembang & mahasiswa
 *       |
 *       v
 *    [muatKatalogDariCSV("katalog_master.csv", ...)]
 *       |--> Gagal / 0 produk --> Cetak galat -> tampilkanFooterProgram() -> return 1
 *       +-- Berhasil (> 0)    --> Muat 4 item ke array paralel RAM
 *       v
 *    [Loop do-while Sesi Kasir Multi-Pelanggan]
 *       |--> [layaniTransaksiPelanggan()]
 *       |       |--> Tampilkan etalase produk dari RAM
 *       |       |--> Loop pilih nomor barang (tolak menu invalid & checkout keranjang kosong)
 *       |       |--> Validasi kuantitas (minimal 1 unit & stok cukup)
 *       |       |--> Hitung total & validasi uang tunai (tolak jika kurang)
 *       |       |--> kurangiStokMaster() -> Update stok di RAM
 *       |       |--> cetakStrukBelanja() -> Tampilkan struk ke terminal
 *       |       +--> catatRiwayatTransaksiKeCSV() -> Append baris ke 'riwayat_transaksi.csv'
 *       |--> Akumulasi totalOmset
 *       +--> konfirmasiLanjutSesi() (1: Ya / 0: Tutup Kasir)
 *       v
 *    [cetakLaporanRekapitulasi()] & [tampilkanFooterProgram()] --> return 0
 *
 * 2. DEEP-DIVE FITUR BARU VERSI 2b20 (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    - std::ios::app (Append Mode pada std::ofstream):
 *      Secara default, std::ofstream membuka berkas dengan mode trunc (menghapus
 *      seluruh isi lama). Dengan menambahkan flag 'std::ios::app', sistem operasi
 *      selalu memindahkan kursor penulisan ke End-of-File (EOF) sebelum setiap
 *      operasi tulis, sehingga catatan transaksi sesi #1, #2, hingga ratusan sesi
 *      tetap aman tersusun rapi dari atas ke bawah.
 *    - Deteksi Auto-Header via ifstream::peek():
 *      C++17 standar tidak perlu library eksternal hanya untuk mengecek apakah
 *      berkas CSV sudah punya header. Kombinasi 'cekBerkas.is_open()' dan
 *      'cekBerkas.peek() != ifstream::traits_type::eof()' memastikan bahwa baik
 *      berkas yang belum ada maupun berkas 0-byte tetap mendapat baris header
 *      kolom, sementara berkas yang sudah berisi transaksi tidak mendapat header ganda.
 *    - Buffer Flushing (berkas.flush() & berkas.close()):
 *      Data yang ditulis ke ofstream awalnya ditampung sementara di RAM buffer.
 *      Memanggil flush() dan close() memaksa OS menuliskan seluruh byte ke disk
 *      segera setelah transaksi selesai agar aman jika listrik padam mendadak.
 *    - Pembeda Bahasa C++ (Komparasi):
 *      Di C++, mode append cukup memakai flag 'ios::app'; di Python memakai mode
 *      "a", di Java memakai 'StandardOpenOption.APPEND', dan di C# memakai
 *      'FileMode.Append' dengan UTF8Encoding(false) agar bebas BOM.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Mode Append (Tidak Memakai ios::app):
 *      Kesalahan klasik pemula adalah menulis 'ofstream berkas(namaBerkas);'.
 *      Akibatnya, transaksi Pelanggan #2 menimpa dan menghapus total transaksi
 *      Pelanggan #1!
 *    - Menulis Header CSV Setiap Kali Fungsi Dipanggil:
 *      Jika tidak mengecek keberadaan/isi berkas sebelumnya, setiap transaksi baru
 *      akan menyisipkan baris judul kolom di tengah data CSV dan merusak proses
 *      audit Excel/Python nantinya.
 *    - Handle Berkas Ganda Terbuka di Windows:
 *      Membuka ofstream sebelum menutup ifstream pada nama berkas yang sama dapat
 *      memicu lock/kegagalan penulisan di beberapa konfigurasi OS; selalu tutup
 *      stream pengecekan sebelum membuka stream append.
 *    - Kebocoran State Manipulator Stream (std::setw / std::setfill):
 *      Mengubah pengisi karakter seperti setfill('0') tanpa mengembalikannya ke
 *      setfill(' ') akan membuat kolom teks berikutnya terisi angka nol. Selalu
 *      jaga std::setfill(' ') dan alignment std::left tetap bersih antar fungsi.
 * ============================================================================
 */
