<?php // Aturan 21: Tag pembuka wajib skrip PHP agar parser mengeksekusi kode di dalamnya

declare(strict_types=1); // Aturan 21: Mengaktifkan strict typing agar PHP menolak salah tipe argumen seperti C++

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : PHP 8.4 CLI (Pembanding Dinamis terhadap Baseline C++)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Web & Backend Enterprise)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa Array
 * 1-Dimensi yang terpisah (Parallel Arrays: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, wadah-wadah sejenis tersebut digabungkan menjadi DUA buah
 * Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang dijaga tetap homogen:
 *   1. $barangString[3][3] -> Matriks teks [Baris Barang][Kolom Atribut Teks]
 *   2. $barangInt[3][1]    -> Matriks angka [Baris Barang][Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI (VERSI 1b1):
 * - Program ini MASIH prosedural/modular dan BELUM memakai Class/Object (PBO)
 *   maupun perulangan (looping). Akses elemen dilakukan manual melalui
 *   koordinat ganda [baris][kolom] agar mahasiswa paham mekanisme matriks.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada PHP-FIG PSR-1 & PSR-12 (PHP Standards Recommendations):
 *   1. camelCase        : Standar untuk nama variabel lokal dan nama fungsi
 *                         (contoh: $barangString, $barangInt, cetakHeaderIdentitas).
 *   2. UPPER_SNAKE_CASE : Standar resmi untuk konstanta global/berkas
 *                         (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 *   3. PascalCase       : Disiapkan untuk nama Class saat masuk versi PBO nanti.
 * - Catatan Konsistensi Template (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template ($namaPengembang, $namaMahasiswa, $npmMahasiswa,
 *   $kelasMahasiswa, $versiProgram) menggunakan camelCase sehingga selaras
 *   sekaligus dengan standar PSR-12 maupun kontrak template Aturan 12.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

// Konstanta ukuran matriks (UPPER_SNAKE_CASE sesuai PSR-1/PSR-12; padanan `const int` di C++)
const JUMLAH_BARANG = 3; // Jumlah baris barang pada contoh baseline dosen
const KOLOM_TEKS = 3;    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
const KOLOM_ANGKA = 1;   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

/**
 * Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
 * Catatan Transisi PBO (Aturan 13): Di paradigma prosedural, fungsi bebas
 * seperti ini disebut "Prosedur/Subprogram"; pada PBO nanti akan menjadi "Method".
 * Perbandingan C++: `echo "...\n";` di PHP adalah padanan `cout << ... << endl;` di C++.
 */
function cetakHeaderIdentitas( // Aturan 21: `function` mendefinisikan prosedur/fungsi di PHP (padanan `void` di C++)
    string $versiProgram,
    string $namaPengembang,
    string $kelasMahasiswa,
    string $npmMahasiswa,
    string $namaMahasiswa
): void {
    echo "======================================================================\n"; // Aturan 21: `echo` mencetak string ke stdout; `\n` eksplisit menjaga EOL konsisten
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1\n";
    echo "Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)\n";
    echo "======================================================================\n";
    echo "[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]\n";
    echo "Pengembang : {$namaPengembang}\n"; // Interpolasi kurung kurawal `{$var}` memudahkan gabung teks dibanding `cout <<`
    echo "Versi      : {$versiProgram}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Nama       : {$namaMahasiswa}\n";
    echo "======================================================================\n";
}

/**
 * Prosedur untuk mencetak satu baris data barang menggunakan koordinat [baris][kolom].
 * Perbandingan C++: Parameter `array` di PHP tidak perlu mencantumkan lebar kolom
 * seperti `[KOLOM_TEKS]` di C++, karena array PHP adalah struktur dinamis.
 *
 * @param array<int, array<int, string>> $barangString Matriks teks barang
 * @param array<int, array<int, int>>    $barangInt    Matriks angka barang
 */
function cetakBarisBarang(
    int $nomorUrut,
    array $barangString,
    array $barangInt,
    int $indeksBaris
): void {
    // Akses koordinat ganda: [$indeksBaris][0] = Nama, [$indeksBaris][1] = Merk
    echo "\n{$nomorUrut}. {$barangString[$indeksBaris][0]} ({$barangString[$indeksBaris][1]})\n";
    // [$indeksBaris][2] = Kategori
    echo "   Kategori : {$barangString[$indeksBaris][2]}\n";
    // [$indeksBaris][0] pada matriks angka = Harga Barang
    echo "   Harga    : Rp {$barangInt[$indeksBaris][0]}\n";
}

/**
 * Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12).
 */
function cetakFooterIdentitas(
    string $versiProgram,
    string $namaPengembang,
    string $kelasMahasiswa,
    string $npmMahasiswa,
    string $namaMahasiswa
): void {
    echo "\n======================================================================\n";
    echo "[VERIFIKASI TUGAS MAHASISWA]\n";
    echo "Program diselesaikan oleh : {$namaMahasiswa}\n";
    echo "NPM                       : {$npmMahasiswa}\n";
    echo "Kelas                     : {$kelasMahasiswa}\n";
    echo "Pengembang Modul          : {$namaPengembang}\n";
    echo "Versi Program             : {$versiProgram}\n";
    echo "======================================================================\n";
}

/**
 * Fungsi utama (entry point terstruktur) sebagai padanan `int main()` pada C++.
 */
function main(): void
{
    // ========================================================================
    // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
    // ========================================================================
    // Semua variabel di PHP wajib diawali tanda `$` (sigil). Berbeda dengan
    // `const string` lokal di C++, konstanta lokal di PHP umumnya memakai variabel
    // biasa yang tidak diubah nilainya.
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1b1";

    // ========================================================================
    // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
    // ========================================================================
    // Analogi Gen-Z: Bayangkan rak Excel/Spreadsheet. Walau PHP bertipe dinamis
    // (dynamically typed) dan array-nya bisa mencampur teks + angka, di Versi 1b1
    // kita SENGAJA memisahkan "kotak bekal teks" ($barangString) dan "kotak bekal
    // angka" ($barangInt) agar sejalan dengan baseline C++. Kelak di Versi 3a (PBO),
    // dua kotak terpisah ini disatukan ke satu cetak biru Object agar data utuh.
    $barangString = [ // Aturan 21: Array bersarang (nested array) 2D untuk matriks teks 3x3
        ["", "", ""],
        ["", "", ""],
        ["", "", ""],
    ];
    $barangInt = [    // Aturan 21: Array bersarang (nested array) 2D untuk matriks angka 3x1
        [0],
        [0],
        [0],
    ];

    // ========================================================================
    // 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS][KOLOM])
    // ========================================================================
    // --- Baris 0: Beras Ramos ---
    $barangString[0][0] = "Beras Ramos";
    $barangString[0][1] = "Maknyuss";
    $barangString[0][2] = "Sembako";
    $barangInt[0][0]    = 75000;

    // --- Baris 1: Gula Pasir Putih ---
    $barangString[1][0] = "Gula Pasir Putih";
    $barangString[1][1] = "Gulaku";
    $barangString[1][2] = "Sembako";
    $barangInt[1][0]    = 18000;

    // --- Baris 2: Mie Goreng Spesial ---
    $barangString[2][0] = "Mie Goreng Spesial";
    $barangString[2][1] = "Indomie";
    $barangString[2][2] = "Makanan";
    $barangInt[2][0]    = 3000;

    // ========================================================================
    // 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
    // ========================================================================
    cetakHeaderIdentitas(
        $versiProgram,
        $namaPengembang,
        $kelasMahasiswa,
        $npmMahasiswa,
        $namaMahasiswa
    );

    echo "\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===\n";

    // Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
    cetakBarisBarang(1, $barangString, $barangInt, 0);
    cetakBarisBarang(2, $barangString, $barangInt, 1);
    cetakBarisBarang(3, $barangString, $barangInt, 2);

    cetakFooterIdentitas(
        $versiProgram,
        $namaPengembang,
        $kelasMahasiswa,
        $npmMahasiswa,
        $namaMahasiswa
    );
}

try {
    main(); // Eksekusi eksplisit fungsi main() (di C++ otomatis dipanggil runtime)
} catch (Throwable $e) { // Menangkap error/exception fatal agar proses keluar dengan kode status 1
    fwrite(STDERR, "[FATAL ERROR] " . $e->getMessage() . "\n");
    exit(1);
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> parser PHP mengeksekusi blok try -> memanggil main()
            ├──> Inisialisasi 5 variabel identitas template (Aturan 12)
            ├──> Alokasi 2 matriks 2D homogen: $barangString (3x3) & $barangInt (3x1)
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
            ├──> Panggil cetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil cetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil cetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> Selesai bersih (exit 0) / exit(1) jika Throwable fatal ───> [Selesai]

 2. CATATAN TEKNIS, ARSITEKTUR MEMORI PHP & KOMPARASI C++:
    - Struktur Array PHP (Ordered HashMap) vs Array C++ (Row-Major Order):
      * Di C++, `string barangString[3][3]` menyimpan elemen berdampingan secara
        fisik di memori (contiguous) sehingga ukuran kolom wajib tetap.
      * Di PHP, `array` sebenarnya adalah HashMap berurutan berbasis struktur
        `HashTable` / `zval` di Zend Engine. Array 2D `$barangString` berisi
        indeks integer `0, 1, 2` yang masing-masing merujuk pada array baris lain.
        Nilai dikirim ke fungsi dengan mekanisme Copy-on-Write (hemat memori,
        hanya disalin bila dimodifikasi).
    - Mengapa memakai `declare(strict_types=1);` di awal berkas?
      * Secara bawaan PHP bersifat lemah tipe (weakly typed) dan otomatis
        mengonversi tipe (misal `"75000"` menjadi `75000`). Dengan `strict_types=1`,
        PHP memvalidasi tipe argumen fungsi (`string`, `int`, `array`) secara
        ketat seperti C++ agar bug salah tipe data cepat terdeteksi.
    - Perbandingan Sintaks Kunci (PHP vs C++):
      * Setiap variabel PHP wajib diawali `$` (`$namaMahasiswa`), sedangkan
        di C++ hanya memakai nama variabel (`namaMahasiswa`).
      * Penggabungan string di PHP memakai operator titik (`.`) atau interpolasi
        `"{$var}"` di dalam tanda kutip ganda, bukan operator `<<` milik `cout`.
      * `echo` tidak otomatis pindah baris seperti `endl`, sehingga `\n` wajib
        ditulis eksplisit agar konsisten lintas OS (EOL `\n`).
      * Prosedur bebas hari ini akan berevolusi menjadi Method di dalam Class
        saat melangkah ke Versi 3a serta arsitektur Laravel MVC.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa Tanda `$` pada Variabel:
      Menulis `barangString[0][0]` tanpa `$` akan membuat PHP mengira itu adalah
      Konstanta yang tidak terdefinisi dan memicu `Error: Undefined constant`.
    - Memakai Kutip Tunggal (`'...'`) Saat Interpolasi Variabel:
      Di PHP, `echo "Nama: {$namaMahasiswa}\n";` mencetak isi variabel beserta
      baris baru, sedangkan kutip tunggal `'Nama: {$namaMahasiswa}\n'` akan
      mencetak teks mentah `{$namaMahasiswa}\n` secara literal!
    - Tertukar Koordinat `[kolom][baris]`:
      Mengakses `$barangString[2][0]` ketika maksudnya `$barangString[0][2]`
      akan membaca baris yang salah atau memicu `Warning: Undefined array key`.
    - Lupa `declare(strict_types=1);` & Menulis Tag Penutup `?>` di Akhir Berkas:
      Menurut standar PSR-12, berkas PHP murni sebaiknya TIDAK diberi tag
      penutup `?>` di baris paling akhir guna mencegah spasi/baris baru liar
      bocor ke output (terutama penting saat membangun web/API Laravel nanti).
 ============================================================================
*/
