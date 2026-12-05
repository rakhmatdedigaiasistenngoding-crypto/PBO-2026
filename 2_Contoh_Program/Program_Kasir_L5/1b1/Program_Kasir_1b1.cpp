/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : C++ (Acuan Dasar / Baseline Reference)
 * Target UI    : Qt Framework (Desktop Industri / Embedded System)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa Array
 * 1-Dimensi yang terpisah (Parallel Arrays: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, array-array sejenis tersebut digabungkan menjadi DUA buah
 * Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang homogen:
 *   1. barangString[3][3] -> Matriks teks [Baris Barang][Kolom Atribut Teks]
 *   2. barangInt[3][1]    -> Matriks angka [Baris Barang][Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI (VERSI 1b1):
 * - Program ini MASIH prosedural/modular dan BELUM memakai Class/Object (PBO)
 *   maupun perulangan (looping). Akses elemen dilakukan manual melalui
 *   koordinat ganda [baris][kolom] agar mahasiswa paham mekanisme matriks.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Google C++ Style Guide & ISO C++ Core Guidelines:
 *   1. camelCase       : Digunakan untuk nama variabel lokal dan nama fungsi
 *                        (contoh: barangString, barangInt, cetakHeader).
 *   2. UPPER_SNAKE_CASE: Standar umum untuk konstanta makros/compile-time
 *                        (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 *   3. PascalCase      : Disiapkan untuk tipe bentukan/Class di versi PBO nanti.
 * - Catatan Kompromi Penamaan (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) tetap memakai gaya camelCase meskipun
 *   diberi qualifier const, demi mematuhi kontrak persis template Aturan 12
 *   sekaligus memudahkan konsistensi lintas bahasa pemrograman.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

#include <iostream> // Aturan 21: Pustaka standar I/O C++ (cout, endl) untuk mencetak ke terminal
#include <string>   // Aturan 21: Pustaka tipe data string agar teks dapat diolah dengan aman

using namespace std; // Aturan 21: Mempersingkat penulisan std::cout menjadi cout di kode pemula

// Konstanta ukuran matriks (UPPER_SNAKE_CASE sesuai standar konstanta C++)
const int JUMLAH_BARANG = 3; // Jumlah baris barang pada contoh baseline dosen
const int KOLOM_TEKS = 3;    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
const int KOLOM_ANGKA = 1;   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

/**
 * Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
 * Catatan Transisi PBO (Aturan 13): Di paradigma prosedural, fungsi bebas
 * seperti ini disebut "Prosedur/Subprogram"; pada PBO nanti akan menjadi "Method".
 */
void cetakHeaderIdentitas(const string& versiProgram,
                          const string& namaPengembang,
                          const string& kelasMahasiswa,
                          const string& npmMahasiswa,
                          const string& namaMahasiswa) {
    cout << "======================================================================" << endl;
    cout << "WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1" << endl;
    cout << "Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)" << endl;
    cout << "======================================================================" << endl;
    cout << "[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]" << endl;
    cout << "Pengembang : " << namaPengembang << endl;
    cout << "Versi      : " << versiProgram << endl;
    cout << "Kelas      : " << kelasMahasiswa << endl;
    cout << "NPM        : " << npmMahasiswa << endl;
    cout << "Nama       : " << namaMahasiswa << endl;
    cout << "======================================================================" << endl;
}

/**
 * Prosedur untuk mencetak satu baris data barang menggunakan koordinat [baris][kolom].
 * Parameter matriks 2D di C++ wajib mencantumkan ukuran kolom [KOLOM_TEKS] & [KOLOM_ANGKA]
 * agar compiler mengetahui lompatan alamat memori tiap perpindahan baris.
 */
void cetakBarisBarang(int nomorUrut,
                      const string barangString[][KOLOM_TEKS],
                      const int barangInt[][KOLOM_ANGKA],
                      int indeksBaris) {
    // Akses koordinat ganda: [indeksBaris][0] = Nama, [indeksBaris][1] = Merk
    cout << "\n" << nomorUrut << ". " << barangString[indeksBaris][0]
         << " (" << barangString[indeksBaris][1] << ")" << endl;
    // [indeksBaris][2] = Kategori
    cout << "   Kategori : " << barangString[indeksBaris][2] << endl;
    // [indeksBaris][0] pada matriks angka = Harga Barang
    cout << "   Harga    : Rp " << barangInt[indeksBaris][0] << endl;
}

/**
 * Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12).
 */
void cetakFooterIdentitas(const string& versiProgram,
                          const string& namaPengembang,
                          const string& kelasMahasiswa,
                          const string& npmMahasiswa,
                          const string& namaMahasiswa) {
    cout << "\n======================================================================" << endl;
    cout << "[VERIFIKASI TUGAS MAHASISWA]" << endl;
    cout << "Program diselesaikan oleh : " << namaMahasiswa << endl;
    cout << "NPM                       : " << npmMahasiswa << endl;
    cout << "Kelas                     : " << kelasMahasiswa << endl;
    cout << "Pengembang Modul          : " << namaPengembang << endl;
    cout << "Versi Program             : " << versiProgram << endl;
    cout << "======================================================================" << endl;
}

int main() {
    // ========================================================================
    // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
    // ========================================================================
    // Variabel template ini wajib tampil di Header & Footer agar mahasiswa
    // cukup mengganti nilai biodatanya pada satu tempat yang rapi.
    const string namaPengembang = "Rakhmat Dedi G";
    const string namaMahasiswa  = "Budi Santoso";
    const string npmMahasiswa   = "22081010099";
    const string kelasMahasiswa = "IF-26-PBO";
    const string versiProgram   = "Versi 1b1";

    // ========================================================================
    // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
    // ========================================================================
    // Analogi Gen-Z: Bayangkan rak Excel/Spreadsheet. Karena C++ bersifat
    // statically-typed & homogen (satu wadah array hanya boleh satu tipe data),
    // kita seperti memisahkan "kotak bekal teks" dan "kotak bekal angka".
    // Kelak di Versi 3a (PBO), dua kotak terpisah ini akan disatukan ke dalam
    // satu cetak biru Object agar data satu entitas tidak terbelah lagi.
    string barangString[JUMLAH_BARANG][KOLOM_TEKS]; // Aturan 21: Array 2D teks [baris][kolom]
    int barangInt[JUMLAH_BARANG][KOLOM_ANGKA];      // Aturan 21: Array 2D angka [baris][kolom]

    // ========================================================================
    // 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS][KOLOM])
    // ========================================================================
    // --- Baris 0: Beras Ramos ---
    barangString[0][0] = "Beras Ramos";
    barangString[0][1] = "Maknyuss";
    barangString[0][2] = "Sembako";
    barangInt[0][0]    = 75000;

    // --- Baris 1: Gula Pasir Putih ---
    barangString[1][0] = "Gula Pasir Putih";
    barangString[1][1] = "Gulaku";
    barangString[1][2] = "Sembako";
    barangInt[1][0]    = 18000;

    // --- Baris 2: Mie Goreng Spesial ---
    barangString[2][0] = "Mie Goreng Spesial";
    barangString[2][1] = "Indomie";
    barangString[2][2] = "Makanan";
    barangInt[2][0]    = 3000;

    // ========================================================================
    // 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
    // ========================================================================
    cetakHeaderIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa);

    cout << "\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===" << endl;

    // Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
    cetakBarisBarang(1, barangString, barangInt, 0);
    cetakBarisBarang(2, barangString, barangInt, 1);
    cetakBarisBarang(3, barangString, barangInt, 2);

    cetakFooterIdentitas(versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa);

    return 0; // Mengembalikan kode status 0 menandakan program selesai tanpa error
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> Masuk fungsi main()
            ├──> Inisialisasi 5 konstanta identitas template (Aturan 12)
            ├──> Alokasi 2 matriks 2D homogen: barangString[3][3] & barangInt[3][1]
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
            ├──> Panggil cetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil cetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil cetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> return 0 ───> [Selesai Eksekusi]

 2. CATATAN TEKNIS & ARSITEKTUR MEMORI C++ (ROW-MAJOR ORDER):
    - Mengapa C++ memisahkan matriks string dan integer?
      C++ adalah bahasa bertipe statis (statically typed). Array primitif C++
      wajib memiliki ukuran elemen yang seragam agar alamat memori elemen ke-[i][j]
      dapat dihitung langsung dalam waktu konstan O(1) dengan rumus:
      Alamat = Alamat_Awal + ((i * Jumlah_Kolom) + j) * Ukuran_Tipe_Data.
      Model penyimpanan berurutan per baris ini disebut Row-Major Order.
    - Mengapa parameter fungsi menulis `const string barangString[][KOLOM_TEKS]`?
      Ketika array 2D dikirim ke prosedur, C++ menyusutkan dimensi pertama menjadi
      pointer baris, sehingga compiler tetap wajib mengetahui lebar kolom (KOLOM_TEKS)
      untuk melompati baris dengan tepat. Kata kunci `const` menjamin prosedur cetak
      hanya membaca data (read-only) tanpa risiko mengubah isi matriks secara tidak sengaja.
    - Perbandingan Lintas Bahasa & Jembatan Menuju PBO:
      * Di Python/JavaScript/PHP (dynamically typed), satu list bisa mencampur teks
        dan angka, namun pada skala besar rawan bug tipe data saat runtime.
      * Di C++/Java/C#, pemisahan matriks teks dan angka pada Versi 1b1 membuktikan
        keterbatasan array homogen: satu entitas barang terpaksa dipecah ke dua matriks.
        Masalah desain inilah yang kelak diselesaikan oleh konsep Class & Object di PBO!
      * Variabel lokal dan parameter prosedur hari ini akan berevolusi menjadi
        Atribut/Field dan Method saat program dipetakan ke arsitektur Class & Qt UI.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Tertukar Koordinat [kolom][baris]:
      Menulis `barangString[2][0]` ketika maksudnya mengakses kolom ke-2 dari
      baris ke-0 (`barangString[0][2]`) akan membaca baris yang salah atau memicu
      Array Index Out of Bounds jika ukuran baris lebih kecil dari indeks kolom!
    - Lupa Ukuran Kolom Saat Menambah Atribut (Missing Code):
      Jika mahasiswa menambahkan kolom baru pada matriks teks atau matriks angka
      namun lupa memperbarui konstanta `KOLOM_TEKS` / `KOLOM_ANGKA` dan dimensi
      deklarasi array, compiler akan menolak kode (compile error) atau terjadi
      undefined behavior di memori.
    - Mencampur Tipe Data dalam Satu Array C++:
      Memasukkan angka integer `75000` langsung ke `barangString[0][3]` akan
      ditolak oleh compiler C++ karena `75000` bertipe `int`, bukan `std::string`.
    - Polusi Namespace (`using namespace std;` pada proyek besar):
      Untuk program pembelajaran kecil seperti Versi 1b1, `using namespace std;`
      membantu keterbacaan. Namun di aplikasi industri/Qt Framework, praktik terbaik
      adalah menulis awalan `std::` secara eksplisit untuk menghindari bentrok nama.
 ============================================================================
*/
