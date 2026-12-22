/*
 * ============================================================================
 * NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni void & Timestamp)
 * BAHASA        : C++ (Baseline Reference - C++17 Compatible)
 * PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
 * ============================================================================
 * DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
 * 1. Modularisasi Awal (Prosedur Murni / void Tanpa Nilai Kembali):
 *    Pada versi 1d30 seluruh kode masih menumpuk di dalam main(). Mulai
 *    versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
 *    prosedur mandiri: tampilkanHeaderProgram(), cetakGarisPemisah(), dan
 *    tampilkanFooterProgram(). Logika transaksi inti masih berada di main()
 *    karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
 * 2. Jejak Waktu Transaksi (Timestamp ISO-8601):
 *    Memperkenalkan variabel string waktuTransaksi ("YYYY-MM-DD HH:mm:ss")
 *    pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
 * 3. Pondasi Seri 1d yang Dipertahankan:
 *    - Array paralel statis 4 item contoh dosen (kodeBarang, namaBarang,
 *      kategoriBarang, hargaBarang).
 *    - Keranjang belanja multi-sesi pelanggan (do-while) & rekap omset harian.
 *    - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
 * 4. Metode Missing Code (Aturan 9):
 *    Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
 *    menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
 *    mahasiswa pada tugas mandiri.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada C++ Core Guidelines & Google C++ Style:
 *   * Prosedur & variabel kerja/lokal memakai camelCase (misal: kodeBarang,
 *     tampilkanHeaderProgram, totalKotor).
 *   * Konstanta bisnis/konfigurasi memakai UPPER_SNAKE_CASE (misal: NAMA_TOKO,
 *     MAX_KERANJANG, BATAS_DISKON) agar langsung dikenali sebagai nilai tetap.
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima konstanta template identitas (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap ditulis dalam camelCase
 *   walaupun bertipe const. Ini adalah kompromi disengaja demi keseragaman
 *   template watermark Aturan 12 lintas 9 bahasa agar mudah diisi mahasiswa.
 * ============================================================================
 */

#include <iomanip>   // Manipulator format output (setw, left, right, setfill) agar tabel rapi
#include <iostream>  // Pustaka standar I/O terminal: std::cin (input) & std::cout (output)
#include <limits>    // Akses batas numerik (numeric_limits) untuk pembersihan buffer cin
#include <string>    // Tipe data teks modern std::string untuk nama produk, waktu, & identitas

// ============================================================================
// KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
// Catatan: Global hanya dipakai untuk konstanta (const) yang tidak bisa diubah
// saat runtime, sehingga aman dari bug perubahan state lintas fungsi.
// ============================================================================
const std::string namaPengembang = "Rakhmat Dedi G";
const std::string namaMahasiswa  = "Budi Santoso";
const std::string npmMahasiswa   = "22081010099";
const std::string kelasMahasiswa = "IF-26-PBO";
const std::string versiProgram   = "Versi 2a10";

const std::string NAMA_TOKO      = "WARUNG MAKMUR JAYA";
const int         JUMLAH_BARANG  = 4;       // Tepat 4 item contoh baseline dosen
const int         MAX_KERANJANG  = 20;      // Kapasitas maksimal baris keranjang per sesi
const long long   BATAS_DISKON   = 100000;  // Belanja >= Rp 100.000 dapat diskon 10%
const double      PERSEN_DISKON  = 0.10;
const int         LEBAR_GARIS    = 65;      // Panjang standar garis pembatas terminal

// ============================================================================
// DEKLARASI PROSEDUR MURNI (void) BASELINE DOSEN
// Analogi Gen-Z: Prosedur void itu seperti tombol "preset" atau "shortcut".
// Kita cukup definisikan resep tampilannya sekali, lalu panggil namanya kapan
// saja dibutuhkan tanpa copy-paste baris std::cout berulang-ulang!
// ============================================================================

// Prosedur utilitas untuk mencetak garis pemisah horizontal sepanjang 65 karakter
void cetakGarisPemisah() {
    // Penting: setelah pakai setfill('-'), langsung reset ke setfill(' ')
    // agar cetakan tabel berikutnya tidak ikut terisi tanda hubung '-'!
    std::cout << std::setfill('-') << std::setw(LEBAR_GARIS) << ""
              << std::setfill(' ') << '\n';
}

// Prosedur visual untuk menampilkan banner pembuka & watermark identitas (Header)
void tampilkanHeaderProgram() {
    std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
              << std::setfill(' ') << '\n';
    std::cout << "            SISTEM KASIR " << NAMA_TOKO
              << " (" << versiProgram << ")\n";
    std::cout << "   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi\n";
    std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
              << std::setfill(' ') << '\n';
    std::cout << "Pengembang : " << namaPengembang << '\n';
    std::cout << "Mahasiswa  : " << namaMahasiswa
              << " (NPM: " << npmMahasiswa << ") - Kelas: " << kelasMahasiswa << '\n';
    cetakGarisPemisah();
}

// Prosedur visual untuk menampilkan penutup, aturan garansi, & watermark akhir (Footer)
void tampilkanFooterProgram() {
    std::cout << '\n';
    std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
              << std::setfill(' ') << '\n';
    std::cout << "        TERIMA KASIH TELAH BERBELANJA DI " << NAMA_TOKO << '\n';
    std::cout << "      Struk ini merupakan bukti sah transaksi belanja Anda.\n";
    std::cout << "       Barang rusak dapat ditukar maksimal 1x24 jam sejak\n";
    std::cout << "             waktu transaksi yang tertera pada struk.\n";
    std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
              << std::setfill(' ') << '\n';
    std::cout << versiProgram << " | Pengembang: " << namaPengembang << '\n';
    std::cout << "Dicetak oleh: " << namaMahasiswa
              << " (NPM: " << npmMahasiswa << ") | Kelas: " << kelasMahasiswa << '\n';
    std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
              << std::setfill(' ') << '\n';
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// ============================================================================
int main() {
    // 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
    tampilkanHeaderProgram();

    // 2. Data master inventaris warung memakai 4 array paralel (urutan acak ganjil-genap)
    //    Indeks ke-i di setiap array saling berpasangan mewakili 1 produk yang sama.
    const std::string kodeBarang[JUMLAH_BARANG] = {
        "BRG05", "BRG14", "BRG03", "BRG20"
    };
    const std::string namaBarang[JUMLAH_BARANG] = {
        "Tepung Terigu Segitiga",
        "Deterjen Bubuk Bersih",
        "Minyak Goreng Sawit 1L",
        "Air Mineral Galon 19L"
    };
    const std::string kategoriBarang[JUMLAH_BARANG] = {
        "Sembako",
        "Perlengkapan Rumah",
        "Sembako",
        "Minuman"
    };
    const long long hargaBarang[JUMLAH_BARANG] = {
        13000, 19500, 35000, 20000
    };

    // Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
    const std::string waktuTransaksi = "2026-11-09 10:30:00";

    // Akumulator rekapitulasi harian lintas sesi pelanggan
    int       nomorSesi        = 0;
    int       totalPelanggan   = 0;
    long long totalOmsetHarian = 0;
    int       lanjutSesi       = 1;

    // 3. Perulangan Multi-Sesi POS (do-while): minimal melayani 1 pelanggan
    do {
        nomorSesi++;

        // Buffer keranjang lokal per sesi: selalu di-reset ke 0 agar data pembeli
        // sebelumnya tidak bocor/terbawa ke sesi pelanggan berikutnya.
        int       keranjangPilihan[MAX_KERANJANG] = {};
        int       keranjangQty[MAX_KERANJANG]     = {};
        long long subtotalItem[MAX_KERANJANG]     = {};
        int       jumlahItem                      = 0;

        // Tampilkan etalase produk warung memakai perulangan for
        std::cout << "\n=== ETALASE PRODUK " << NAMA_TOKO
                  << " (SESI #" << nomorSesi << ") ===\n";
        cetakGarisPemisah();
        std::cout << std::left
                  << std::setw(5)  << "No."
                  << std::setw(8)  << "Kode"
                  << std::setw(25) << "Nama Produk"
                  << std::setw(20) << "Kategori"
                  << std::right << std::setw(7) << "Harga" << '\n';
        cetakGarisPemisah();

        for (int i = 0; i < JUMLAH_BARANG; i++) {
            std::cout << std::left
                      << std::setw(5)  << (std::to_string(i + 1) + ".")
                      << std::setw(8)  << kodeBarang[i]
                      << std::setw(25) << namaBarang[i]
                      << std::setw(20) << kategoriBarang[i]
                      << "Rp " << std::right << std::setw(6) << hargaBarang[i] << '\n';
        }
        // Reset perataan ke default (right) & fill spasi agar tidak bocor ke blok lain
        std::cout << std::right << std::setfill(' ');
        cetakGarisPemisah();

        // 4. Perulangan entri barang ke keranjang belanja (while)
        int lanjutBelanja = 1;
        std::cout << "\n--- Input Belanjaan Kasir (Sesi #" << nomorSesi << ") ---\n";

        while (lanjutBelanja == 1 && jumlahItem < MAX_KERANJANG) {
            int nomorPilihan = 0;
            std::cout << "Pilih Nomor Barang (1-" << JUMLAH_BARANG << ") : ";
            if (!(std::cin >> nomorPilihan)) {
                if (std::cin.eof()) {
                    return 1;
                }
                std::cin.clear();
                std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
                std::cout << "[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!\n";
                continue;
            }

            // Validasi rentang nomor menu agar indeks array tidak keluar batas (out-of-bounds)
            if (nomorPilihan < 1 || nomorPilihan > JUMLAH_BARANG) {
                std::cout << "[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai "
                          << JUMLAH_BARANG << ".\n";
                continue;
            }

            int indeksProduk = nomorPilihan - 1;
            int qtyInput     = 0;
            std::cout << "Masukkan Kuantitas        : ";
            while (!(std::cin >> qtyInput) || qtyInput <= 0) {
                if (std::cin.eof()) {
                    return 1;
                }
                if (std::cin.fail()) {
                    std::cin.clear();
                    std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
                }
                std::cout << "[Peringatan]: Kuantitas pembelian minimal 1 unit!\n";
                std::cout << "Masukkan Kuantitas        : ";
            }

            // Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
            keranjangPilihan[jumlahItem] = indeksProduk;
            keranjangQty[jumlahItem]     = qtyInput;
            subtotalItem[jumlahItem]     = hargaBarang[indeksProduk] * qtyInput;
            jumlahItem++;

            std::cout << "[Berhasil]: " << qtyInput << "x " << namaBarang[indeksProduk]
                      << " masuk ke keranjang!\n";

            // Cek apakah kapasitas buffer keranjang masih tersedia
            if (jumlahItem < MAX_KERANJANG) {
                std::cout << "\nTambah barang lagi? (1 = Ya, 0 = Selesai) : ";
                while (!(std::cin >> lanjutBelanja) || (lanjutBelanja != 1 && lanjutBelanja != 0)) {
                    if (std::cin.eof()) {
                        return 1;
                    }
                    if (std::cin.fail()) {
                        std::cin.clear();
                        std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
                    }
                    std::cout << "[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n";
                    std::cout << "Tambah barang lagi? (1 = Ya, 0 = Selesai) : ";
                }
            } else {
                std::cout << "[Info]: Kapasitas keranjang penuh (" << MAX_KERANJANG << " item).\n";
                lanjutBelanja = 0;
            }
        }

        // 5. Akumulasi total kotor & evaluasi diskon belanja
        long long totalKotor = 0;
        for (int i = 0; i < jumlahItem; i++) {
            totalKotor += subtotalItem[i];
        }

        long long diskon = 0;
        if (totalKotor >= BATAS_DISKON) {
            diskon = static_cast<long long>(totalKotor * PERSEN_DISKON);
        }
        long long totalAkhir = totalKotor - diskon;

        std::cout << "\nTotal Tagihan Akhir : Rp " << totalAkhir << '\n';

        // 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
        long long uangBayar = 0;
        std::cout << "Masukkan Uang Pembayaran (Rp) : ";
        while (!(std::cin >> uangBayar) || uangBayar < totalAkhir) {
            if (std::cin.eof()) {
                return 1;
            }
            if (std::cin.fail()) {
                std::cin.clear();
                std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
                std::cout << "[Peringatan]: Nominal uang tidak valid! Masukkan angka.\n";
            } else {
                std::cout << "[Peringatan]: Uang pembayaran kurang Rp "
                          << (totalAkhir - uangBayar) << "! Silakan masukkan nominal yang cukup.\n";
            }
            std::cout << "Masukkan Uang Pembayaran (Rp) : ";
        }

        long long kembalian = uangBayar - totalAkhir;

        // Perbarui rekapitulasi harian setelah transaksi sah lunas
        totalPelanggan++;
        totalOmsetHarian += totalAkhir;

        // 7. Cetak Struk Pembelian Konsumen (lengkap dengan waktuTransaksi)
        std::cout << '\n';
        std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
                  << std::setfill(' ') << '\n';
        std::cout << "                     STRUK PEMBELIAN KONSUMEN\n";
        std::cout << "                       " << NAMA_TOKO << '\n';
        std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
                  << std::setfill(' ') << '\n';
        std::cout << "No. Sesi        : #" << nomorSesi << '\n';
        std::cout << "Waktu Transaksi : " << waktuTransaksi << '\n';
        std::cout << "Kasir Bertugas  : " << namaMahasiswa
                  << " (NPM: " << npmMahasiswa << ")\n";
        cetakGarisPemisah();

        for (int i = 0; i < jumlahItem; i++) {
            int idx = keranjangPilihan[i];
            std::cout << std::left
                      << std::setw(3)  << (std::to_string(i + 1) + ".")
                      << std::setw(24) << namaBarang[idx]
                      << std::right << std::setw(3) << keranjangQty[i]
                      << " x Rp " << std::setw(6) << hargaBarang[idx]
                      << " = Rp " << std::setw(7) << subtotalItem[i] << '\n';
        }
        std::cout << std::right << std::setfill(' ');
        cetakGarisPemisah();

        std::cout << std::left << std::setw(50) << "Total Belanja Kotor"
                  << ": Rp " << std::right << std::setw(8) << totalKotor << '\n';
        std::cout << std::left << std::setw(50) << "Diskon Belanja (10% jika >= Rp 100000)"
                  << ": Rp " << std::right << std::setw(8) << diskon << '\n';
        cetakGarisPemisah();
        std::cout << std::left << std::setw(50) << "Total Tagihan Akhir"
                  << ": Rp " << std::right << std::setw(8) << totalAkhir << '\n';
        std::cout << std::left << std::setw(50) << "Uang Pembayaran"
                  << ": Rp " << std::right << std::setw(8) << uangBayar << '\n';
        std::cout << std::left << std::setw(50) << "Uang Kembalian"
                  << ": Rp " << std::right << std::setw(8) << kembalian << '\n';
        std::cout << std::setfill('=') << std::setw(LEBAR_GARIS) << ""
                  << std::setfill(' ') << '\n';

        // 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
        std::cout << "\nLayani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ";
        while (!(std::cin >> lanjutSesi) || (lanjutSesi != 1 && lanjutSesi != 0)) {
            if (std::cin.eof()) {
                return 1;
            }
            if (std::cin.fail()) {
                std::cin.clear();
                std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
            }
            std::cout << "[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n";
            std::cout << "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ";
        }

    } while (lanjutSesi == 1);

    // 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
    std::cout << '\n';
    cetakGarisPemisah();
    std::cout << "              REKAPITULASI PENJUALAN HARIAN KASIR\n";
    cetakGarisPemisah();
    std::cout << std::left << std::setw(45) << "Total Pelanggan Dilayani"
              << ": " << totalPelanggan << " transaksi\n";
    std::cout << std::left << std::setw(45) << "Total Omset Penjualan Harian"
              << ": Rp " << totalOmsetHarian << '\n';
    std::cout << std::right << std::setfill(' ');
    cetakGarisPemisah();

    // 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
    tampilkanFooterProgram();

    return 0;
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *       |
 *       v
 *    Panggil tampilkanHeaderProgram() -> Cetak banner + identitas Aturan 12
 *       |
 *       v
 *    Inisialisasi 4 array paralel (kodeBarang, namaBarang, kategoriBarang,
 *    hargaBarang) + waktuTransaksi + accumulator harian (totalPelanggan, omset)
 *       |
 *       v
 *    +-> [Loop Sesi Pelanggan: do-while (lanjutSesi == 1)]
 *    |      |-> Reset buffer keranjang sesi (keranjangPilihan, qty, subtotal)
 *    |      |-> Cetak tabel etalase 4 item via loop 'for'
 *    |      |-> [Loop Keranjang: while (lanjutBelanja == 1)]
 *    |      |      |-> Input & validasi nomor barang (1..4)
 *    |      |      |-> Input & validasi kuantitas (minimal 1)
 *    |      |      |-> Hitung subtotalItem & konfirmasi tambah barang (1/0)
 *    |      |-> Akumulasi totalKotor -> Evaluasi diskon 10% (>= 100000)
 *    |      |-> [Loop Pembayaran: while (uangBayar < totalAkhir)]
 *    |      |-> Hitung kembalian & tambah totalPelanggan + totalOmsetHarian
 *    |      |-> Cetak Struk Belanja lengkap dengan waktuTransaksi
 *    |      |-> Konfirmasi lanjut sesi berikutnya (1/0)
 *    +------+
 *       | (lanjutSesi == 0)
 *       v
 *    Cetak Rekapitulasi Penjualan Harian Kasir
 *       |
 *       v
 *    Panggil tampilkanFooterProgram() -> Cetak garansi 1x24 jam + identitas
 *       |
 *       v
 *    [Selesai: return 0]
 *
 * 2. PENDALAMAN PUSTAKA & KARAKTERISTIK BAHASA C++:
 *    - <iostream> (Input/Output Stream):
 *      Menyediakan objek global std::cin (standard input) dan std::cout
 *      (standard output) berbasis stream berpenyangga (buffered stream).
 *      Di C++, operator '>>' melakukan ekstraksi tipe-aman saat kompilasi.
 *    - <iomanip> (I/O Manipulators) & Kebersihan State Stream:
 *      Manipulator seperti std::setw(n) hanya berlaku untuk 1 operasi cetak
 *      berikutnya, sedangkan std::left, std::right, dan std::setfill(c) bersifat
 *      PERSISTEN (menetap pada objek std::cout hingga diubah lagi).
 *      Karena program berjalan multi-sesi, setiap pemakaian std::setfill('-')
 *      atau std::setfill('=') wajib langsung diikuti std::setfill(' ') agar
 *      kolom angka atau spasi di sesi berikutnya tidak ikut terisi '-'/'='.
 *    - <limits> (std::numeric_limits<std::streamsize>::max()):
 *      Saat user mengetik huruf pada input angka, std::cin masuk status failbit.
 *      Kombinasi cin.clear() + cin.ignore(max, '\n') membersihkan flag error
 *      dan membuang sisa karakter buruk dari buffer keyboard agar loop tidak macet.
 *    - Prosedur Murni (void) vs Fungsi main():
 *      Kata kunci 'void' menandakan subprogram tidak mengembalikan nilai ke
 *      pemanggilnya dan hanya menghasilkan efek samping (cetak ke layar).
 *      Di C++, deklarasi prosedur harus ditulis sebelum baris pemanggilannya
 *      di main() (atau memakai prototype di atas file) karena compiler C++
 *      membaca kode secara satu arah dari atas ke bawah (single-pass lookup).
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa mereset std::setfill(' ') setelah mencetak garis dengan std::setw:
 *      Akibatnya kolom harga atau teks setelah garis dipenuhi karakter '----'.
 *    - Lupa mereset jumlahItem = 0 dan array keranjang di awal sesi do-while:
 *      Belanjaan pelanggan pertama akan terbawa ke struk pelanggan kedua.
 *    - Mengakses kodeBarang[nomorPilihan] tanpa dikurangi 1:
 *      Indeks array C++ selalu mulai dari 0 (0..3), sedangkan menu tampil 1..4.
 *    - Tidak menangani std::cin.fail() saat user salah mengetik huruf:
 *      Menyebabkan perulangan while berputar tanpa henti (infinite loop).
 * ============================================================================
 */
