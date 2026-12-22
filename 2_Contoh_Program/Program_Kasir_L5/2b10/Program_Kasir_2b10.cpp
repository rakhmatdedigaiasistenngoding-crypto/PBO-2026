/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi C++
 * Bahasa       : C++ (Acuan Dasar / Baseline Learning & Scaffolding)
 * Target UI    : Qt Framework (Aplikasi Desktop POS Industri Performa Tinggi)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
 * Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
 * & Persistensi Data) dengan memisahkan data produk dari logika program:
 * 1. Pemisahan Logika & Data (Separation of Concerns):
 *    Data master barang tidak lagi di-hardcode di dalam fungsi main(). Seluruh
 *    daftar produk dibaca dari berkas eksternal 'katalog_master.csv'.
 * 2. Ingesti & Deserialisasi Berkas CSV via muatKatalogDariCSV():
 *    Program membuka berkas teks CSV, melewati baris header, memecah token
 *    berdasarkan pemisah koma (','), membersihkan karakter whitespace/CRLF,
 *    serta mengonversi teks harga & stok menjadi integer di memori RAM.
 * 3. Defensive File Guarding & Graceful Termination:
 *    Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
 *    pesan [GALAT FATAL] secara ramah dan berhenti tertib dengan exit code 1.
 * 4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
 *    Alur transaksi kasir, validasi stok real-time, mutasi stok di RAM, dan
 *    rekapitulasi shift tetap berjalan utuh dengan fungsi main() <= 35 baris.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - ISO C++ Core Guidelines menganjurkan:
 *   * camelCase        -> nama fungsi/prosedur & variabel lokal (muatKatalogDariCSV)
 *   * UPPER_SNAKE_CASE -> konstanta konfigurasi/kapasitas (KAPASITAS_MAKSIMAL)
 * - Catatan Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) tetap memakai gaya camelCase meskipun dideklarasikan
 *   sebagai const agar mahasiswa mudah mengenali dan menyelaraskannya dengan
 *   template variabel lintas 9 bahasa sesuai ketentuan Aturan 12.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
 * dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
 * memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
 * atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
 * diskon paritas NPM, format Rupiah, dan audit stok kritis.
 * ============================================================================
 */

#include <iostream>   // Pustaka standar I/O terminal (cin, cout)
#include <iomanip>    // Manipulator format tabel & padding angka (setw, left, right, setfill)
#include <fstream>    // [BARU V2b10] Operasi berkas eksternal untuk membaca file CSV (ifstream)
#include <sstream>    // [BARU V2b10] Pengurai teks dalam memori untuk memecah token koma CSV (stringstream)
#include <string>     // Tipe data teks modern std::string dan manipulasi string
#include <stdexcept>  // [BARU V2b10] Penanganan eksepsi konversi angka aman (invalid_argument, out_of_range)

using namespace std;

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
// ============================================================================
const string namaPengembang = "Rakhmat Dedi G";
const string namaMahasiswa  = "Budi Santoso";
const string npmMahasiswa   = "22081010099";
const string kelasMahasiswa = "IF-26-PBO";
const string versiProgram   = "Versi 2b10";

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/**
 * Prosedur cetakGarisPemisah
 * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
 */
void cetakGarisPemisah(char karakter, int panjang) {
    for (int i = 0; i < panjang; i++) {
        cout << karakter;
    }
    cout << "\n";
}

/**
 * Prosedur tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta identitas
 * pengembang dan template biodata mahasiswa di awal eksekusi terminal.
 */
void tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80);
    cout << "           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA\n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    cout << "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah('=', 80);
    cout << "MODUL PEMBELAJARAN : " << versiProgram << " (Ingesti Master Katalog CSV & Clean Main)\n";
    cout << "PENGEMBANG SISTEM  : " << namaPengembang << "\n";
    cout << "OPERATOR MAHASISWA : " << namaMahasiswa << " | NPM: " << npmMahasiswa << " | Kelas: " << kelasMahasiswa << "\n";
    cetakGarisPemisah('-', 80);
}

/**
 * Prosedur tampilkanFooterProgram
 * Mencetak informasi penutup resmi dan watermark identitas di akhir program.
 */
void tampilkanFooterProgram() {
    cetakGarisPemisah('=', 80);
    cout << "           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP\n";
    cout << "      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!\n";
    cetakGarisPemisah('=', 80);
    cout << "Versi Modul : " << versiProgram << " | Pengembang: " << namaPengembang << "\n";
    cout << "Mahasiswa   : " << namaMahasiswa << " (NPM: " << npmMahasiswa << " | Kelas: " << kelasMahasiswa << ")\n";
    cout << "Status      : Shift Kasir Selesai & Database Buffer Dikosongkan\n";
    cetakGarisPemisah('=', 80);
}

/**
 * Prosedur tampilkanEtalase
 * Menampilkan daftar produk aktif hasil pembacaan berkas CSV dalam tabel 6 kolom.
 * Catatan: Kolom satuan/ukuran sengaja dihilangkan (The Missing Code Method).
 */
void tampilkanEtalase(const string kode[], const string nama[], const string kategori[], const int harga[], const int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)\n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(4)  << "No"
         << setw(9)  << "Kode"
         << setw(34) << "Nama Produk"
         << setw(16) << "Kategori"
         << right << setw(6) << "Stok"
         << setw(11) << "Harga (Rp)" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahMaster; i++) {
        cout << left << setw(4)  << (i + 1)
             << setw(9)  << kode[i]
             << setw(34) << nama[i]
             << setw(16) << kategori[i]
             << right << setw(6) << stok[i]
             << setw(11) << harga[i] << "\n";
    }
    cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
// ============================================================================

/**
 * Fungsi trimTeks
 * Menghapus spasi, tabulasi, dan karakter carriage return ('\r' dari format
 * Windows CRLF) di awal maupun akhir string hasil pembacaan berkas teks.
 */
string trimTeks(const string& teks) {
    size_t awal = teks.find_first_not_of(" \t\r\n");
    if (awal == string::npos) {
        return "";
    }
    size_t akhir = teks.find_last_not_of(" \t\r\n");
    return teks.substr(awal, akhir - awal + 1);
}

/**
 * Fungsi muatKatalogDariCSV
 * Membuka berkas master katalog CSV, melewati baris header, memecah 5 kolom
 * per baris, mengonversi harga & stok ke integer, dan mengisi array paralel.
 * Mengembalikan:
 * - >= 1 : jumlah produk yang berhasil dimuat ke RAM.
 * - 0    : berkas ada tetapi kosong atau tidak memiliki baris data valid.
 * - -1   : berkas gagal dibuka / tidak ditemukan (Defensive File Guarding).
 */
int muatKatalogDariCSV(const string& namaBerkas, string kode[], string nama[], string kategori[], int harga[], int stok[], int kapasitasMaksimal) {
    // Buka berkas dalam mode baca (input file stream)
    ifstream berkas(namaBerkas.c_str());
    if (!berkas.is_open()) {
        return -1; // Gagal membuka berkas: beri sinyal ke pemanggil untuk graceful exit
    }

    string baris;
    // Baca dan abaikan baris pertama (Header Row: kode,nama,kategori,harga,stok)
    if (!getline(berkas, baris)) {
        berkas.close();
        return 0; // Berkas benar-benar kosong (0 byte)
    }

    int jumlahTerbaca = 0;
    // Baca baris data produk satu per satu hingga EOF atau kapasitas array penuh
    while (getline(berkas, baris) && jumlahTerbaca < kapasitasMaksimal) {
        string barisBersih = trimTeks(baris);
        if (barisBersih.empty()) {
            continue; // Lewati baris kosong di tengah/akhir berkas
        }

        // Bungkus baris menjadi stringstream agar bisa dipecah menggunakan pemisah ','
        stringstream penguraiBaris(barisBersih);
        string tokenKode, tokenNama, tokenKategori, tokenHarga, tokenStok;

        if (getline(penguraiBaris, tokenKode, ',') &&
            getline(penguraiBaris, tokenNama, ',') &&
            getline(penguraiBaris, tokenKategori, ',') &&
            getline(penguraiBaris, tokenHarga, ',') &&
            getline(penguraiBaris, tokenStok, ',')) {

            try {
                // Deserialisasi: ubah teks numerik menjadi bilangan bulat integer
                int nilaiHarga = stoi(trimTeks(tokenHarga));
                int nilaiStok  = stoi(trimTeks(tokenStok));

                kode[jumlahTerbaca]     = trimTeks(tokenKode);
                nama[jumlahTerbaca]     = trimTeks(tokenNama);
                kategori[jumlahTerbaca] = trimTeks(tokenKategori);
                harga[jumlahTerbaca]    = nilaiHarga;
                stok[jumlahTerbaca]     = nilaiStok;
                jumlahTerbaca++;
            } catch (const exception&) {
                // Abaikan baris yang gagal dikonversi agar program tidak langsung crash
                continue;
            }
        }
    }

    berkas.close(); // Tutup handle berkas setelah selesai membaca
    return jumlahTerbaca;
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
// ============================================================================

/**
 * Fungsi hitungSubtotal
 * Menghitung perkalian harga satuan dengan kuantitas pembelian item.
 */
int hitungSubtotal(int harga, int kuantitas) {
    return harga * kuantitas;
}

/**
 * Fungsi hitungKembalian
 * Menghitung selisih uang pembayaran tunai terhadap total tagihan bersih.
 */
int hitungKembalian(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi dapatkanWaktuSistem
 * Mengembalikan timestamp transaksi standar operasional untuk keseragaman uji.
 */
string dapatkanWaktuSistem() {
    return "16-11-2026 10:30:00";
}

/**
 * Fungsi buatNomorTransaksi
 * Membentuk ID struk berformat TRX-DDMM-XXX (contoh: TRX-1611-001) memakai
 * ostringstream lokal agar state std::setfill('0') tidak bocor ke std::cout.
 */
string buatNomorTransaksi(const string& waktuTransaksi, int noPelanggan) {
    ostringstream formatId;
    formatId << "TRX-"
             << waktuTransaksi.substr(0, 2)
             << waktuTransaksi.substr(3, 2)
             << "-"
             << setw(3) << setfill('0') << noPelanggan
             << setfill(' ');
    return formatId.str();
}

bool isPilihanValid(int pilihan, int jumlahMaster) {
    return (pilihan >= 1 && pilihan <= jumlahMaster);
}

bool isKuantitasValid(int kuantitas) {
    return (kuantitas > 0);
}

bool isStokCukup(int stokTersedia, int kuantitasBeli) {
    return (kuantitasBeli <= stokTersedia);
}

bool isUangKurang(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

bool isKonfirmasiValid(int pilihan) {
    return (pilihan == 0 || pilihan == 1);
}

/**
 * Fungsi bacaBilanganAman
 * Helper input numerik defensif agar huruf/simbol tidak merusak aliran std::cin.
 */
int bacaBilanganAman(const string& labelPrompt, int nilaiFallback) {
    int nilai = 0;
    cout << labelPrompt;
    if (!(cin >> nilai)) {
        cin.clear();
        cin.ignore(1000, '\n');
        return nilaiFallback;
    }
    return nilai;
}

/**
 * Fungsi mintaKonfirmasiLanjutSesi
 * Meminta konfirmasi kasir (1: Ya / 0: Tutup Kasir) dengan validasi berulang.
 */
int mintaKonfirmasiLanjutSesi() {
    int lanjut = -1;
    do {
        lanjut = bacaBilanganAman("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", -1);
        if (!isKonfirmasiValid(lanjut)) {
            cout << "[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n";
        }
    } while (!isKonfirmasiValid(lanjut));
    return lanjut;
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

/**
 * Prosedur kurangiStokMaster
 * Memutasi sisa stok pada array master di RAM secara in-place setelah lunas.
 */
void kurangiStokMaster(int stokMaster[], const int keranjangIndeks[], const int keranjangQty[], int jumlahItemKeranjang) {
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        stokMaster[idx] -= keranjangQty[i];
    }
}

/**
 * Prosedur cetakLaporanRekapitulasi
 * Mencetak laporan penutupan shift kasir, total omset, serta audit stok akhir.
 */
void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, const string& waktuTutup, const string kode[], const string nama[], const int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR\n";
    cout << "       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT\n";
    cetakGarisPemisah('=', 80);
    cout << left << setw(35) << "Waktu Penutupan Kasir"        << ": " << waktuTutup << " WIB\n";
    cout << left << setw(35) << "Operator Kasir Bertugas"      << ": " << namaMahasiswa << " (NPM: " << npmMahasiswa << ")\n";
    cout << left << setw(35) << "Total Pelanggan Dilayani"     << ": " << totalPelanggan << " Orang\n";
    cout << left << setw(35) << "Total Omset Penjualan Bersih" << ": Rp " << totalOmset << "\n";
    cetakGarisPemisah('-', 80);
    int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;
    cout << left << setw(35) << "Rata-rata Transaksi / Pelanggan" << ": Rp " << rataRata << "\n";
    cout << left << setw(35) << "Status Kas Laci Transaksi"      << ": BALANCE / COCOK SESUAI SISTEM\n";
    cetakGarisPemisah('-', 80);
    cout << "AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:\n";
    for (int i = 0; i < jumlahMaster; i++) {
        cout << "- " << kode[i] << ": " << left << setw(30) << nama[i] << " : Sisa " << stok[i] << " unit";
        if (stok[i] <= 10) {
            cout << " [STATUS: STOK KRITIS!]";
        }
        cout << "\n";
    }
    cetakGarisPemisah('=', 80);
    // Pastikan manipulator stream tetap bersih setelah pencetakan tabel
    cout << setfill(' ') << left;
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
// ============================================================================

/**
 * Fungsi layaniTransaksiPelanggan
 * Mengelola satu siklus transaksi konsumen: memilih barang, validasi stok,
 * pembayaran tunai dengan guarding uang kurang, mutasi stok di RAM, dan struk.
 */
int layaniTransaksiPelanggan(int noPelanggan, const string kode[], const string nama[], const string kategori[], const int harga[], int stok[], int jumlahMaster) {
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                   PELAYANAN TRANSAKSI KONSUMEN #" << noPelanggan << "\n";
    cetakGarisPemisah('=', 80);

    const int KAPASITAS_KERANJANG = 10;
    int keranjangIndeks[KAPASITAS_KERANJANG];
    int keranjangQty[KAPASITAS_KERANJANG];
    int keranjangSubtotal[KAPASITAS_KERANJANG];
    int jumlahItemKeranjang = 0;
    int tambahBarangLagi = 1;

    do {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

        // Guarding nomor pilihan barang dalam etalase
        int pilihanNomor = 0;
        do {
            string promptPilih = "Pilih Nomor Barang (1 - " + to_string(jumlahMaster) + "): ";
            pilihanNomor = bacaBilanganAman(promptPilih, -1);
            if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
                cout << "[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.\n";
            }
        } while (!isPilihanValid(pilihanNomor, jumlahMaster));

        int idx = pilihanNomor - 1;

        // Guarding kuantitas positif dan kecukupan stok fisik di rak
        int kuantitasBeli = 0;
        do {
            kuantitasBeli = bacaBilanganAman("Masukkan Kuantitas Pembelian (unit > 0): ", -1);
            if (!isKuantitasValid(kuantitasBeli)) {
                cout << "[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.\n";
            } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
                cout << "[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " << stok[idx] << " unit. Silakan ulangi.\n";
            }
        } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

        int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
        keranjangIndeks[jumlahItemKeranjang]   = idx;
        keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
        keranjangSubtotal[jumlahItemKeranjang] = subtotal;
        jumlahItemKeranjang++;

        cout << ">> " << nama[idx] << " (" << kuantitasBeli << " unit) berhasil ditambahkan ke keranjang.\n";

        if (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
            do {
                tambahBarangLagi = bacaBilanganAman("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ", -1);
                if (!isKonfirmasiValid(tambahBarangLagi)) {
                    cout << "[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).\n";
                }
            } while (!isKonfirmasiValid(tambahBarangLagi));
        } else {
            cout << "\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).\n";
            tambahBarangLagi = 0;
        }
    } while (tambahBarangLagi == 1);

    // Hitung total tagihan bersih dari seluruh item di keranjang
    int totalTagihanBersih = 0;
    for (int i = 0; i < jumlahItemKeranjang; i++) {
        totalTagihanBersih += keranjangSubtotal[i];
    }

    cout << "\n";
    cetakGarisPemisah('-', 80);
    cout << "TOTAL TAGIHAN BELANJA PELANGGAN #" << noPelanggan << " : Rp " << totalTagihanBersih << "\n";
    cetakGarisPemisah('-', 80);

    // Guarding uang bayar tunai agar tidak kurang dari tagihan
    int uangBayar = 0;
    do {
        uangBayar = bacaBilanganAman("Masukkan Nominal Uang Bayar Tunai (Rp): ", 0);
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            int selisihKurang = totalTagihanBersih - uangBayar;
            cout << "[PERINGATAN] Uang pembayaran kurang sebesar Rp " << selisihKurang << "! Transaksi belum dapat diselesaikan.\n";
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar));

    int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);

    // Commit Phase: kurangi stok master di RAM setelah pembayaran sah dan lunas
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

    string waktuTransaksi = dapatkanWaktuSistem();
    string nomorTransaksi = buatNomorTransaksi(waktuTransaksi, noPelanggan);

    // Cetak nota struk pembelian konsumen
    cout << "\n";
    cetakGarisPemisah('=', 80);
    cout << "                    STRUK BELANJA WARUNG MAKMUR JAYA\n";
    cout << "   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n";
    cout << "       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(20) << "No. Transaksi"   << ": " << nomorTransaksi << "\n";
    cout << left << setw(20) << "Waktu Transaksi" << ": " << waktuTransaksi << " WIB\n";
    cout << left << setw(20) << "Kasir Melayani"  << ": " << namaMahasiswa << " (NPM: " << npmMahasiswa << ")\n";
    cetakGarisPemisah('-', 80);
    cout << left << setw(4)  << "No"
         << setw(35) << "Nama Barang"
         << setw(8)  << "Qty"
         << setw(14) << "Harga (Rp)"
         << right << setw(17) << "Subtotal (Rp)" << "\n";
    cetakGarisPemisah('-', 80);

    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        cout << left << setw(4)  << (i + 1)
             << setw(35) << nama[idx]
             << setw(8)  << keranjangQty[i]
             << setw(14) << harga[idx]
             << right << setw(17) << keranjangSubtotal[i] << "\n";
    }

    cetakGarisPemisah('-', 80);
    cout << left << setw(61) << "TOTAL TAGIHAN BERSIH" << right << setw(17) << totalTagihanBersih << "\n";
    cout << left << setw(61) << "UANG BAYAR TUNAI"     << right << setw(17) << uangBayar          << "\n";
    cout << left << setw(61) << "UANG KEMBALIAN"       << right << setw(17) << uangKembalian      << "\n";
    cetakGarisPemisah('=', 80);
    cout << "INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:\n";
    cout << "1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).\n";
    cout << "2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.\n";
    cout << "3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.\n";
    cetakGarisPemisah('=', 80);
    cout << setfill(' ') << left;

    return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

int main() {
    const int KAPASITAS_MAKSIMAL = 20;
    string kodeBarang[KAPASITAS_MAKSIMAL];
    string namaBarang[KAPASITAS_MAKSIMAL];
    string kategoriBarang[KAPASITAS_MAKSIMAL];
    int hargaBarang[KAPASITAS_MAKSIMAL];
    int stokBarang[KAPASITAS_MAKSIMAL];
    const string NAMA_BERKAS_CSV = "katalog_master.csv";

    tampilkanHeaderProgram();

    cout << "[INFO SISTEM] Membuka berkas master: " << NAMA_BERKAS_CSV << " ...\n";
    int jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_CSV, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, KAPASITAS_MAKSIMAL);
    if (jumlahMaster <= 0) {
        cout << "[GALAT FATAL] Berkas '" << NAMA_BERKAS_CSV << "' tidak ditemukan atau kosong!\n";
        tampilkanFooterProgram();
        return 1;
    }
    cout << "[INFO SISTEM] Berhasil memuat " << jumlahMaster << " produk aktif ke dalam memori kerja (RAM).\n";

    int totalPelangganDilayani = 0;
    int totalOmsetHarian = 0;
    int lanjutSesiKasir = 1;

    do {
        totalPelangganDilayani++;
        totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, jumlahMaster);
        lanjutSesiKasir = mintaKonfirmasiLanjutSesi();
    } while (lanjutSesiKasir == 1);

    cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, jumlahMaster);
    tampilkanFooterProgram();
    return 0;
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          |
 *          +--> Alokasi Buffer Array RAM (kode, nama, kategori, harga, stok)
 *          +--> tampilkanHeaderProgram() [Cetak identitas & watermark]
 *          +--> muatKatalogDariCSV("katalog_master.csv", ...)
 *          |         |
 *          |         +--[Berkas Hilang / Kosong (<= 0)]
 *          |         |     +--> Cetak [GALAT FATAL]
 *          |         |     +--> tampilkanFooterProgram()
 *          |         |     +--> EXIT CODE 1 (Graceful Termination)
 *          |         |
 *          |         +--[Sukses (> 0)]
 *          |               +--> Info jumlah produk termuat ke RAM
 *          |               +--> [DO-WHILE MULTI-SESI KASIR]:
 *          |                         +--> layaniTransaksiPelanggan(...)
 *          |                         |      +--> tampilkanEtalase()
 *          |                         |      +--> Validasi nomor, qty, & stok
 *          |                         |      +--> Validasi pembayaran tunai
 *          |                         |      +--> kurangiStokMaster() in-place
 *          |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
 *          |                         |      +--> RETURN totalTagihanBersih
 *          |                         +--> Akumulasi totalOmsetHarian
 *          |                         +--> mintaKonfirmasiLanjutSesi()
 *          +--> cetakLaporanRekapitulasi(...) [Audit omset & sisa stok akhir]
 *          +--> tampilkanFooterProgram()
 *          +--> [Selesai: return 0]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & CATATAN TEKNIS C++ (ATURAN 21):
 *    - <fstream> (File Stream -> std::ifstream):
 *      "ifstream" adalah singkatan dari Input File Stream. Berbeda dari std::cin
 *      yang membaca aliran byte dari keyboard, std::ifstream menghubungkan
 *      program ke berkas fisik di SSD/Harddisk. Selalu cek berkas.is_open()
 *      sebelum membaca agar program tidak mengalami undefined behavior.
 *    - <sstream> (String Stream -> std::stringstream & std::ostringstream):
 *      Memungkinkan string di RAM diperlakukan layaknya stream I/O. Pada fungsi
 *      muatKatalogDariCSV(), std::getline(penguraiBaris, token, ',') memecah
 *      satu baris teks CSV berdasarkan karakter koma sebagai delimiter.
 *      Sementara pada buatNomorTransaksi(), ostringstream mengisolasi manipulator
 *      std::setfill('0') agar tidak membocori std::cout pada sesi berikutnya.
 *    - <stdexcept> & std::stoi:
 *      Fungsi stoi() (String to Integer) melempar std::invalid_argument atau
 *      std::out_of_range jika token teks bukan angka valid. Blok try-catch
 *      mencegah crash apabila terdapat baris rusak di dalam berkas CSV.
 *    - Perbandingan Singkat Lintas Bahasa:
 *      C++ memakai ifstream + stringstream + stoi secara eksplisit dengan
 *      manajemen tipe statis, sedangkan Python (csv/open), Java (BufferedReader/
 *      Scanner), dan JS/TS (fs.readFileSync + split(',')) mengabstraksi stream
 *      level rendah tersebut ke API tingkat tinggi.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Melewati Baris Header CSV:
 *      Jika baris pertama ("kode,nama,kategori,harga,stok") tidak dilewati
 *      dengan getline() sebelum loop while, stoi("harga") akan gagal dan memicu
 *      exception atau merusak indeks etalase pertama.
 *    - Terjebak Karakter Carriage Return ('\r') pada Berkas Windows (CRLF):
 *      Berkas CSV yang dibuat di Windows sering diakhiri "\r\n". Fungsi
 *      getline() hanya membuang '\n', sehingga '\r' tertinggal di token terakhir.
 *      Fungsi trimTeks() wajib dipanggil untuk membersihkan '\r' dan spasi.
 *    - Kebocoran State Manipulator Stream (std::setfill('0')):
 *      Jika std::cout << setfill('0') dipanggil langsung tanpa dikembalikan ke
 *      setfill(' '), maka seluruh setw() berikutnya di struk dan rekapitulasi
 *      akan terisi angka '0' alih-alih spasi!
 *    - Tidak Mengembalikan Exit Code Non-Zero Saat Berkas Hilang:
 *      Memanggil return 0 saat berkas CSV hilang membuat skrip otomasi/OS
 *      mengira program berhasil berjalan normal padahal data gagal dimuat.
 */
