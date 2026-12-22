/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : JavaScript (Target Ekosistem: Web React / Mobile RN / Desktop Electron)
 * Acuan Belajar: C++ (Acuan Dasar / Baseline Reference)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa Array
 * 1-Dimensi yang terpisah (Parallel Arrays: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, array sejenis tersebut digabungkan menjadi DUA buah
 * Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang homogen secara konseptual:
 *   1. barangString (3x3) -> Matriks teks [Baris Barang][Kolom Atribut Teks]
 *   2. barangInt (3x1)    -> Matriks angka [Baris Barang][Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI (VERSI 1b1):
 * - Program ini MASIH prosedural/modular dan BELUM memakai Class/Object (PBO)
 *   maupun perulangan (looping). Akses elemen dilakukan manual melalui
 *   koordinat ganda [baris][kolom] agar mahasiswa paham mekanisme matriks.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Airbnb JavaScript Style Guide & MDN Web Docs:
 *   1. camelCase       : Digunakan untuk variabel lokal, parameter, dan fungsi
 *                        (contoh: barangString, barangInt, cetakHeaderIdentitas, main()).
 *   2. UPPER_SNAKE_CASE: Digunakan untuk konstanta konfigurasi di level modul
 *                        (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 *   3. PascalCase      : Disiapkan untuk penamaan Class pada versi PBO nanti.
 * - Catatan Kompromi Penamaan (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) tetap memakai gaya camelCase meskipun
 *   dideklarasikan dengan const, demi mematuhi kontrak template Aturan 12
 *   sekaligus menjaga keseragaman lintas bahasa pemrograman.
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (ATURAN 13):
 * - Output Terminal : `console.log(...)` di JavaScript/Node.js adalah padanan
 *                     dari `cout << ... << endl;` di C++. Template literal memakai
 *                     backtick `` `... ${ekspresi}` `` alih-alih operator `<<`.
 * - Matriks 2D      : `string barangString[3][3];` di C++ dipadankan dengan
 *                     Array bersarang `[ [...], [...], [...] ]` di JavaScript.
 *                     Bedanya, JS bersifat dynamically-typed sehingga disiplin
 *                     memisahkan matriks teks & angka dijaga oleh programmer.
 * - Transisi PBO    : Variabel dan fungsi bebas di main() masih bersifat prosedural;
 *                     kelak di versi PBO akan menjadi Atribut & Method pada Class.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

"use strict"; // Aturan 21: Mengaktifkan Strict Mode JS agar error variabel tak terdeklarasi langsung tertangkap

// Konstanta ukuran matriks (UPPER_SNAKE_CASE sesuai standar konstanta modul JavaScript)
const JUMLAH_BARANG = 3; // Jumlah baris barang pada contoh baseline dosen
const KOLOM_TEKS = 3;    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
const KOLOM_ANGKA = 1;   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

/**
 * Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
 * Catatan Transisi PBO (Aturan 13): Di paradigma prosedural, fungsi bebas
 * seperti ini disebut "Prosedur/Subprogram"; pada PBO nanti akan menjadi "Method".
 */
function cetakHeaderIdentitas(
  versiProgram,
  namaPengembang,
  kelasMahasiswa,
  npmMahasiswa,
  namaMahasiswa
) {
  console.log("======================================================================");
  console.log("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1");
  console.log("Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)");
  console.log("======================================================================");
  console.log("[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]");
  console.log(`Pengembang : ${namaPengembang}`);
  console.log(`Versi      : ${versiProgram}`);
  console.log(`Kelas      : ${kelasMahasiswa}`);
  console.log(`NPM        : ${npmMahasiswa}`);
  console.log(`Nama       : ${namaMahasiswa}`);
  console.log("======================================================================");
}

/**
 * Prosedur untuk mencetak satu baris data barang menggunakan koordinat [baris][kolom].
 * Di JavaScript, parameter fungsi tidak mencantumkan tipe data atau ukuran kolom
 * seperti C++ (`const string[][KOLOM_TEKS]`), namun akses indeksnya tetap sama.
 */
function cetakBarisBarang(nomorUrut, barangString, barangInt, indeksBaris) {
  // Akses koordinat ganda: [indeksBaris][0] = Nama, [indeksBaris][1] = Merk
  console.log(`\n${nomorUrut}. ${barangString[indeksBaris][0]} (${barangString[indeksBaris][1]})`);
  // [indeksBaris][2] = Kategori
  console.log(`   Kategori : ${barangString[indeksBaris][2]}`);
  // [indeksBaris][0] pada matriks angka = Harga Barang
  console.log(`   Harga    : Rp ${barangInt[indeksBaris][0]}`);
}

/**
 * Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12).
 */
function cetakFooterIdentitas(
  versiProgram,
  namaPengembang,
  kelasMahasiswa,
  npmMahasiswa,
  namaMahasiswa
) {
  console.log("\n======================================================================");
  console.log("[VERIFIKASI TUGAS MAHASISWA]");
  console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
  console.log(`NPM                       : ${npmMahasiswa}`);
  console.log(`Kelas                     : ${kelasMahasiswa}`);
  console.log(`Pengembang Modul          : ${namaPengembang}`);
  console.log(`Versi Program             : ${versiProgram}`);
  console.log("======================================================================");
}

async function main() {
  // ========================================================================
  // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
  // ========================================================================
    // Variabel template ini wajib tampil di Header & Footer agar mahasiswa
    // cukup mengganti nilai biodatanya pada satu tempat yang rapi.
    const namaPengembang = "Rakhmat Dedi G";
    const namaMahasiswa = "Budi Santoso";
    const npmMahasiswa = "22081010099";
    const kelasMahasiswa = "IF-26-PBO";
    const versiProgram = "Versi 1b1";

    // ========================================================================
    // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
    // ========================================================================
    // Analogi Gen-Z: Bayangkan rak Excel/Spreadsheet. Walau Array JavaScript
    // sebenarnya bisa mencampur teks dan angka, di Versi 1b1 kita sengaja disiplin
    // memisahkan "kotak bekal teks" dan "kotak bekal angka" mengikuti standar
    // array homogen C++ agar logika pemodelan data tetap terjaga hingga PBO nanti.
    const barangString = [ // Aturan 21: Array 2D teks [baris][kolom]
      ["", "", ""],
      ["", "", ""],
      ["", "", ""],
    ];
    const barangInt = [ // Aturan 21: Array 2D angka [baris][kolom]
      [0],
      [0],
      [0],
    ];

    // Validasi ukuran matriks agar selalu konsisten dengan konstanta dimensi
    if (
      barangString.length !== JUMLAH_BARANG ||
      barangString[0].length !== KOLOM_TEKS ||
      barangInt.length !== JUMLAH_BARANG ||
      barangInt[0].length !== KOLOM_ANGKA
    ) {
      throw new Error("Dimensi matriks tidak sesuai konstanta ukuran.");
    }

    // ========================================================================
    // 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS][KOLOM])
    // ========================================================================
    // --- Baris 0: Beras Ramos ---
    barangString[0][0] = "Beras Ramos";
    barangString[0][1] = "Maknyuss";
    barangString[0][2] = "Sembako";
    barangInt[0][0] = 75000;

    // --- Baris 1: Gula Pasir Putih ---
    barangString[1][0] = "Gula Pasir Putih";
    barangString[1][1] = "Gulaku";
    barangString[1][2] = "Sembako";
    barangInt[1][0] = 18000;

    // --- Baris 2: Mie Goreng Spesial ---
    barangString[2][0] = "Mie Goreng Spesial";
    barangString[2][1] = "Indomie";
    barangString[2][2] = "Makanan";
    barangInt[2][0] = 3000;

    // ========================================================================
    // 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
    // ========================================================================
    cetakHeaderIdentitas(
      versiProgram,
      namaPengembang,
      kelasMahasiswa,
      npmMahasiswa,
      namaMahasiswa
    );

    console.log("\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===");

    // Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
    cetakBarisBarang(1, barangString, barangInt, 0);
    cetakBarisBarang(2, barangString, barangInt, 1);
    cetakBarisBarang(3, barangString, barangInt, 2);

    cetakFooterIdentitas(
      versiProgram,
      namaPengembang,
      kelasMahasiswa,
      npmMahasiswa,
      namaMahasiswa
    );
}

// Menjalankan titik masuk async main() dan memastikan exitCode=1 bila gagal fatal
main().catch((err) => {
  const pesanError = err instanceof Error ? err.message : String(err);
  console.error(`Error fatal: ${pesanError}`);
  process.exitCode = 1;
});

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> Eksekusi async main() di Node.js Runtime
            ├──> Deklarasi 5 konstanta identitas template (Aturan 12)
            ├──> Alokasi 2 matriks 2D: barangString (3x3) & barangInt (3x1)
            ├──> Validasi dimensi matriks terhadap JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
            ├──> Panggil cetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil cetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil cetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> Jika terjadi galat fatal -> .catch() catat error ke stderr & set process.exitCode = 1

 2. CATATAN TEKNIS & ARSITEKTUR RUNTIME JAVASCRIPT (NODE.JS & V8):
    - Direktif `"use strict"` & Pola `async main().catch(...)` (Aturan 21):
      `"use strict"` memerintahkan mesin V8 menjalankan JavaScript dalam mode ketat
      sehingga kesalahan diam-diam (seperti lupa `const`/`let`) langsung menjadi
      error. Karena Versi 1b1 berjalan secara non-interaktif, program tidak
      memerlukan modul `node:readline`; `main().catch(...)` cukup menulis galat
      ke `stderr` dan mengatur `process.exitCode = 1` jika terjadi error fatal.
    - Bagaimana Array 2D Bekerja di Memori JavaScript?
      Berbeda dengan array statis C++ yang menuntut tipe seragam di blok memori
      Row-Major Order, Array di JavaScript sebenarnya adalah objek dinamis yang
      berisi referensi ke sub-array. Meski `const barangString = [...]` memakai
      kata kunci `const`, artinya hanya variabel `barangString` tidak boleh
      di-assign ulang; elemen di dalamnya (`barangString[0][0] = ...`) tetap
      dapat dimodifikasi secara bebas.
    - Jembatan Menuju PBO (React / React Native / Electron):
      Pada Versi 1b1 ini, fungsi cetak berdiri bebas di level modul secara
      prosedural. Nanti di Versi 3a (PBO), entitas barang dibungkus menjadi Class
      atau objek terstruktur agar mudah dikelola oleh framework UI modern.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Jebakan `new Array(3).fill(new Array(3).fill(""))` (Shared Reference Bug!):
      Mengisi array dengan `.fill()` menggunakan objek array yang sama membuat
      semua baris menunjuk ke satu array yang identik di memori V8! Mengubah baris 0
      otomatis ikut mengubah baris 1 dan 2. Gunakan literal baris terpisah.
    - Tertukar Koordinat `[kolom][baris]`:
      Menulis `barangString[2][0]` ketika maksudnya mengakses kolom ke-2 baris 0
      (`barangString[0][2]`) akan membaca baris yang keliru atau memicu
      `TypeError: Cannot read properties of undefined`.
    - Memakai Kutip Biasa untuk Template Literal:
      Menulis `"Harga: Rp ${barangInt[0][0]}"` dengan kutip ganda `"` tidak akan
      memproses `${...}`, melainkan mencetak literal `${barangInt[0][0]}`. Wajib
      menggunakan backtick (`` ` ``).
    - Mengakses Indeks di Luar Batas tanpa Pengecekan:
      Di JavaScript, membaca `barangString[0][99]` tidak langsung crash, melainkan
      mengembalikan `undefined` yang dapat merusak tampilan atau kalkulasi harga.
 ============================================================================
*/
