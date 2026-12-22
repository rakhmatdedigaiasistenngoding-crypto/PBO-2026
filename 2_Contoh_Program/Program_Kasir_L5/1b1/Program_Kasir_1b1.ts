/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
 * Bahasa       : TypeScript (Target Ekosistem: Web React / Mobile RN / Desktop Electron)
 * Acuan Belajar: C++ (Acuan Dasar / Baseline Reference)
 * ============================================================================
 *
 * DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
 * Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa Array
 * 1-Dimensi yang terpisah (Parallel Arrays: nama[], merk[], kategori[], harga[]).
 * Pada Versi 1b1 ini, array sejenis tersebut digabungkan menjadi DUA buah
 * Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang homogen:
 *   1. barangString (3x3) -> Matriks teks [Baris Barang][Kolom Atribut Teks]
 *   2. barangInt (3x1)    -> Matriks angka [Baris Barang][Kolom Atribut Angka]
 *
 * BATASAN KETAT PEDAGOGI (VERSI 1b1):
 * - Program ini MASIH prosedural/modular dan BELUM memakai Class/Object (PBO)
 *   maupun perulangan (looping). Akses elemen dilakukan manual melalui
 *   koordinat ganda [baris][kolom] agar mahasiswa paham mekanisme matriks.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Google TypeScript Style Guide & Airbnb Style Guide:
 *   1. camelCase       : Digunakan untuk variabel lokal, parameter, dan fungsi
 *                        (contoh: barangString, barangInt, cetakHeaderIdentitas, main()).
 *   2. UPPER_SNAKE_CASE: Digunakan untuk konstanta konfigurasi di level modul
 *                        (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
 *   3. PascalCase      : Disiapkan untuk Interface/Class pada versi PBO nanti.
 * - Catatan Kompromi Penamaan (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) tetap memakai gaya camelCase meskipun
 *   dideklarasikan dengan const, demi mematuhi kontrak template Aturan 12
 *   sekaligus menjaga keseragaman lintas bahasa pemrograman.
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (ATURAN 13):
 * - Output Terminal : `console.log(...)` di TypeScript/Node.js adalah padanan
 *                     dari `cout << ... << endl;` di C++. Template literal memakai
 *                     backtick `` `... ${ekspresi}` `` alih-alih operator `<<`.
 * - Matriks 2D      : `string barangString[3][3];` di C++ dipadankan dengan
 *                     anotasi tipe `string[][]` di TypeScript, dan parameter
 *                     read-only `const string [][KOLOM_TEKS]` dipadankan dengan
 *                     `readonly (readonly string[])[]`.
 * - Transisi PBO    : Variabel dan fungsi bebas di main() masih bersifat prosedural;
 *                     kelak di versi PBO akan menjadi Atribut & Method pada Class.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
 *   Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
 *   sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
 * ============================================================================
 */

// Konstanta ukuran matriks (UPPER_SNAKE_CASE sesuai standar konstanta modul TypeScript)
const JUMLAH_BARANG: number = 3; // Jumlah baris barang pada contoh baseline dosen
const KOLOM_TEKS: number = 3;    // Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
const KOLOM_ANGKA: number = 1;   // Kolom angka: [0]=Harga (atribut stok sengaja disisakan)

/**
 * Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).
 * Catatan Transisi PBO (Aturan 13): Di paradigma prosedural, fungsi bebas
 * seperti ini disebut "Prosedur/Subprogram"; pada PBO nanti akan menjadi "Method".
 */
function cetakHeaderIdentitas(
  versiProgram: string,
  namaPengembang: string,
  kelasMahasiswa: string,
  npmMahasiswa: string,
  namaMahasiswa: string
): void {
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
 * Tipe `readonly (readonly string[])[]` di TypeScript berfungsi seperti `const`
 * pada parameter matriks C++: mencegah prosedur mengubah isi matriks secara tidak sengaja.
 */
function cetakBarisBarang(
  nomorUrut: number,
  barangString: readonly (readonly string[])[],
  barangInt: readonly (readonly number[])[],
  indeksBaris: number
): void {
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
  versiProgram: string,
  namaPengembang: string,
  kelasMahasiswa: string,
  npmMahasiswa: string,
  namaMahasiswa: string
): void {
  console.log("\n======================================================================");
  console.log("[VERIFIKASI TUGAS MAHASISWA]");
  console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
  console.log(`NPM                       : ${npmMahasiswa}`);
  console.log(`Kelas                     : ${kelasMahasiswa}`);
  console.log(`Pengembang Modul          : ${namaPengembang}`);
  console.log(`Versi Program             : ${versiProgram}`);
  console.log("======================================================================");
}

async function main(): Promise<void> {
  // ========================================================================
  // 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
  // ========================================================================
    // Variabel template ini wajib tampil di Header & Footer agar mahasiswa
    // cukup mengganti nilai biodatanya pada satu tempat yang rapi.
    const namaPengembang: string = "Rakhmat Dedi G";
    const namaMahasiswa: string = "Budi Santoso";
    const npmMahasiswa: string = "22081010099";
    const kelasMahasiswa: string = "IF-26-PBO";
    const versiProgram: string = "Versi 1b1";

    // ========================================================================
    // 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
    // ========================================================================
    // Analogi Gen-Z: Bayangkan rak Excel/Spreadsheet. Meski JavaScript runtime
    // bersifat dinamis, TypeScript mengunci tipe matriks lewat `string[][]` dan
    // `number[][]` agar "kotak bekal teks" dan "kotak bekal angka" tetap terpisah
    // sebelum disatukan menjadi satu cetak biru Object di Versi 3a (PBO).
    const barangString: string[][] = [ // Aturan 21: Array 2D teks bertipe ketat [baris][kolom]
      ["", "", ""],
      ["", "", ""],
      ["", "", ""],
    ];
    const barangInt: number[][] = [ // Aturan 21: Array 2D angka bertipe ketat [baris][kolom]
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
main().catch((err: unknown): void => {
  const pesanError: string = err instanceof Error ? err.message : String(err);
  console.error(`Error fatal: ${pesanError}`);
  process.exitCode = 1;
});

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai]
      └──> Eksekusi async main() -> Promise<void>
            ├──> Deklarasi 5 konstanta identitas template (Aturan 12)
            ├──> Alokasi 2 matriks 2D bertipe ketat: string[][] & number[][]
            ├──> Validasi dimensi matriks terhadap JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA
            ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
            ├──> Panggil cetakHeaderIdentitas() -> cetak judul & biodata awal
            ├──> Panggil cetakBarisBarang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
            ├──> Panggil cetakFooterIdentitas() -> cetak blok verifikasi penutup
            └──> Jika terjadi galat fatal -> .catch() catat error ke stderr & set process.exitCode = 1

 2. CATATAN TEKNIS & ARSITEKTUR RUNTIME TYPESCRIPT / NODE.JS:
    - Pola `async main().catch(...)` & `process.exitCode = 1` (Aturan 21):
      Karena Versi 1b1 bersifat sekuensial dan non-interaktif, program tidak
      memerlukan modul `node:readline`. Membungkus program di dalam `async function`
      dengan pengaman `main().catch(...)` mencegah "Unhandled Promise Rejection"
      sekaligus memberi satu titik penetapan status keluar `process.exitCode = 1`
      dan pesan galat ke `stderr` jika terjadi error fatal, tanpa memotong stream
      stdout secara paksa seperti `process.exit(1)`.
    - Anotasi Tipe Statis (`string[][]` & `readonly (readonly string[])[]`):
      Saat dijalankan lewat `tsx` v4, tipe TypeScript diverifikasi di level statis
      sebelum dieksekusi oleh mesin V8 Node.js. Berbeda dengan C++ yang meletakkan
      matriks 2D secara contiguous (Row-Major Order), array 2D JS/TS di V8 adalah
      Array of Array References, namun TypeScript menjaga konsistensi tipe homogennya
      saat penulisan kode.
    - Jembatan Menuju PBO (React / React Native / Electron):
      Pada versi awal ini kita memakai fungsi modular prosedural dan matriks terpisah.
      Kelak di Versi 3a (PBO), entitas barang disatukan ke dalam Class/Interface
      TypeScript agar aman dikirim sebagai props/state di React atau Electron.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Jebakan `new Array(3).fill(new Array(3).fill(""))` (Shared Reference Bug!):
      Memanggil `.fill()` dengan array literal membuat ketiga baris menunjuk ke
      referensi array yang sama di memori V8. Mengubah baris 0 akan ikut mengubah
      baris 1 dan 2! Deklarasikan setiap baris sebagai array literal terpisah.
    - Tertukar Koordinat `[kolom][baris]`:
      Mengakses `barangString[2][0]` ketika ingin membaca kolom ke-2 dari baris 0
      (`barangString[0][2]`) akan menghasilkan data baris yang salah atau `undefined`.
    - Memakai `'` atau `"` biasa alih-alih Backtick (`` ` ``):
      Menulis `"Harga: Rp ${barangInt[0][0]}"` dengan tanda kutip ganda tidak akan
      menginterpolasi variabel, melainkan mencetak teks literal `${...}` ke layar.
    - Mencampur Tipe Data ke Matriks Homogen:
      Memasukkan angka `75000` ke `barangString[0][0]` langsung ditolak oleh TypeScript
      (`Type 'number' is not assignable to type 'string'`).
 ============================================================================
*/
