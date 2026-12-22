/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array / List 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : JavaScript (Node.js v24, CommonJS Modern JS)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1B:
 * Pada Versi 1a sebelumnya, kita menyimpan data setiap produk ke dalam variabel
 * tunggal terpisah (nama1, nama2, nama3, dst.). Cara itu bikin kode cepat
 * berantakan kalau jumlah barang bertambah jadi puluhan atau ratusan!
 * Di Versi 1b ini, kita naik level menggunakan struktur data Array 1-Dimensi
 * Paralel (Parallel Arrays) agar data sejenis terkumpul rapi di satu wadah:
 * - Memakai Array 1D paralel: kode[], nama[], merk[], kategori[], harga[].
 * - Pengisian dan pencetakan data masih dilakukan manual per indeks [0], [1],
 *   [2] (BELUM memakai perulangan / looping) agar konsep indeks nol benar-benar
 *   terasa sebelum masuk ke materi loop.
 * - Belum ada Percabangan (if / switch), Input User, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS JAVASCRIPT):
 * Mengacu pada Airbnb JavaScript Style Guide & MDN Web Docs:
 * 1. camelCase        : Standar wajib untuk variabel lokal, konstanta lokal,
 *                       array lokal, parameter, dan fungsi (contoh: kode, nama,
 *                       harga, main()).
 * 2. PascalCase       : Dipakai untuk nama Class dan Constructor saat masuk
 *                       materi PBO di Versi 3a nanti (contoh: Barang, Array).
 * 3. UPPER_SNAKE_CASE : Lazim dipakai untuk konstanta konfigurasi atau kapasitas
 *                       statis di level modul (contoh: JUMLAH_BARANG).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara konvensional, konstanta statis di JavaScript sering ditulis memakai
 * UPPER_SNAKE_CASE (seperti `JUMLAH_BARANG` di bawah). Namun, lima konstanta
 * identitas template Aturan 12 (`namaPengembang`, `namaMahasiswa`,
 * `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) sengaja ditulis memakai
 * camelCase agar seragam lintas 9 bahasa pemrograman di proyek PBO 2026.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Berbeda dengan C++ yang bersifat *statically-typed* (wajib menulis
 *   `string nama[3];` atau `int harga[3];`), JavaScript bersifat
 *   *dynamically-typed*: array dibuat cukup dengan `new Array(JUMLAH_BARANG)`
 *   atau `[]`, dan tipe datanya dikenali otomatis saat runtime.
 * - `console.log(...)` di JavaScript adalah padanan langsung dari `cout << ...`
 *   di C++, bedanya `console.log()` otomatis berpindah baris di akhir.
 * - Entry point di Node.js dibungkus ke dalam fungsi asinkron `main()` dan
 *   dijalankan via `main().catch(...)` dengan `console.error(...)` serta
 *   mengirim `process.exitCode = 1` apabila terjadi error fatal saat runtime.
 * - Variabel Array vs Atribut: Array paralel `kode`, `nama`, `harga` di sini
 *   masih berupa "Variabel" lokal di dalam `main()`. Nanti di Versi 3a (PBO),
 *   data tiap barang dimasukkan ke Class dan disebut "Atribut" (Property).
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 array inti (`kode`, `nama`, `merk`,
 * `kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * array pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

async function main() { // Titik masuk utama (entry point) asinkron JavaScript; setara dengan fungsi `main()` pada C++ namun mendukung `async/await`
    // ========================================================================
    // 1. KONSTANTA KAPASITAS & TEMPLATE IDENTITAS (ATURAN 12)
    // ========================================================================
        // Konstanta kapasitas `JUMLAH_BARANG` memakai UPPER_SNAKE_CASE sesuai konvensi JavaScript.
        const JUMLAH_BARANG = 3; // Kapasitas awal array (3 petak data: indeks 0, 1, dan 2)

        // Lima konstanta identitas memakai camelCase sesuai kompromi Aturan 12.
        const namaPengembang = "Rakhmat Dedi G"; // Nama pengembang baseline contoh dosen
        const namaMahasiswa  = "Budi Santoso";   // Template nama mahasiswa (wajib diganti saat tugas)
        const npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai watermark keaslian
        const kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
        const versiProgram   = "Versi 1b";       // Label versi program yang sedang berjalan

        // ====================================================================
        // 2. DEKLARASI ARRAY 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
        // ====================================================================
        // Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
        // Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
        // `new Array(JUMLAH_BARANG).fill(...)` menyiapkan 3 slot yang sudah terisi
        // nilai awal aman di memori heap (mencegah slot kosong/sparse array).
        const kode     = new Array(JUMLAH_BARANG).fill(""); // Array 1D untuk menampung Kode SKU tiap barang
        const nama     = new Array(JUMLAH_BARANG).fill(""); // Array 1D untuk menampung Nama produk
        const merk     = new Array(JUMLAH_BARANG).fill(""); // Array 1D untuk menampung Merk dagang
        const kategori = new Array(JUMLAH_BARANG).fill(""); // Array 1D untuk menampung Kategori produk
        const harga    = new Array(JUMLAH_BARANG).fill(0);  // Array 1D untuk menampung Harga satuan rupiah

        // ====================================================================
        // 3. INISIALISASI ELEMEN ARRAY MANUAL PER INDEKS (ZERO-BASED INDEXING)
        // ====================================================================
        // Di JavaScript (sama seperti C++), nomor indeks array SELALU dimulai dari 0, bukan 1.
        // Jadi kapasitas 3 berarti indeks yang sah adalah [0], [1], dan [2].

        // --- Elemen Indeks [0]: Produk ke-1 (Beras Ramos) ---
        kode[0]     = "BRG01";       // Mengisi laci ke-0 pada array `kode`
        nama[0]     = "Beras Ramos"; // Mengisi laci ke-0 pada array `nama`
        merk[0]     = "Maknyuss";    // Mengisi laci ke-0 pada array `merk`
        kategori[0] = "Sembako";     // Mengisi laci ke-0 pada array `kategori`
        harga[0]    = 75000;         // Mengisi laci ke-0 pada array `harga` (Rp 75.000)

        // --- Elemen Indeks [1]: Produk ke-2 (Gula Pasir Putih) ---
        kode[1]     = "BRG02";            // Mengisi laci ke-1 pada array `kode`
        nama[1]     = "Gula Pasir Putih"; // Mengisi laci ke-1 pada array `nama`
        merk[1]     = "Gulaku";           // Mengisi laci ke-1 pada array `merk`
        kategori[1] = "Sembako";          // Mengisi laci ke-1 pada array `kategori`
        harga[1]    = 18000;              // Mengisi laci ke-1 pada array `harga` (Rp 18.000)

        // --- Elemen Indeks [2]: Produk ke-3 (Mie Instan) ---
        kode[2]     = "BRG06";      // Mengisi laci ke-2 pada array `kode`
        nama[2]     = "Mie Instan"; // Mengisi laci ke-2 pada array `nama`
        merk[2]     = "Indomie";    // Mengisi laci ke-2 pada array `merk`
        kategori[2] = "Makanan";    // Mengisi laci ke-2 pada array `kategori`
        harga[2]    = 3000;         // Mengisi laci ke-2 pada array `harga` (Rp 3.000)

        // [Catatan Missing Code]: Array pelengkap (seperti satuan, stok, dan
        // ukuran) sengaja belum dibuat agar menjadi latihan analisis mahasiswa.

        // ====================================================================
        // 4. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
        // ====================================================================
        // `console.log()` memadankan `cout << ... << "\n"` di C++.
        console.log("======================================================================");
        console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR (${versiProgram})`);
        console.log("Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [JavaScript]");
        console.log(`Pengembang      : ${namaPengembang}`);
        console.log("----------------------------------------------------------------------");
        console.log("[IDENTITAS MAHASISWA]");
        console.log(`Nama  : ${namaMahasiswa}`);
        console.log(`NPM   : ${npmMahasiswa}`);
        console.log(`Kelas : ${kelasMahasiswa}`);
        console.log("======================================================================\n");

        // ====================================================================
        // 5. CETAK DATA BARANG DARI ARRAY PARALEL (MANUAL TANPA LOOPING)
        // ====================================================================
        // Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
        // per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
        console.log("=== [JavaScript] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===\n");

        // Cetak Barang pada Indeks [0]
        console.log(`1. [${kode[0]}] ${nama[0]} (${merk[0]})`);
        console.log(`   Kategori : ${kategori[0]}`);
        console.log(`   Harga    : Rp ${harga[0]}\n`);

        // Cetak Barang pada Indeks [1]
        console.log(`2. [${kode[1]}] ${nama[1]} (${merk[1]})`);
        console.log(`   Kategori : ${kategori[1]}`);
        console.log(`   Harga    : Rp ${harga[1]}\n`);

        // Cetak Barang pada Indeks [2]
        console.log(`3. [${kode[2]}] ${nama[2]} (${merk[2]})`);
        console.log(`   Kategori : ${kategori[2]}`);
        console.log(`   Harga    : Rp ${harga[2]}\n`);

        // ====================================================================
        // 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
        // ====================================================================
        console.log("======================================================================");
        console.log("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]");
        console.log(`Versi Program             : ${versiProgram}`);
        console.log(`Pengembang Template       : ${namaPengembang}`);
        console.log(`Diselesaikan oleh (Mhs)   : ${namaMahasiswa}`);
        console.log(`NPM                       : ${npmMahasiswa}`);
        console.log(`Kelas                     : ${kelasMahasiswa}`);
        console.log("======================================================================");
}

// Menjalankan `main()` dan menangani galat asinkron fatal dengan mengirim exit code 1
main().catch((err) => {
    console.error("Terjadi kesalahan fatal:", err);
    process.exitCode = 1;
});

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [Panggil fungsi asinkron main() & tangani galat via .catch(...)]
       |
       v
    {{Siapkan konstanta JUMLAH_BARANG = 3 serta 5 konstanta identitas:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Deklarasi 5 Array 1D paralel (dinamis via new Array().fill()):
      kode, nama, merk, kategori, dan harga}}
       |
       v
    [Isi elemen array secara sekuensial untuk indeks [0], [1], dan [2]]
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via console.log()/]
       |
       v
    [/Cetak manual data Barang indeks [0], [1], dan [2] tanpa perulangan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [Selesai normal (exit code 0), atau .catch() -> process.exitCode = 1]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Konsep Baru Perdana: `Array` JavaScript & `new Array(n).fill(...)`:
      Di JavaScript, Array sebenarnya adalah objek khusus di memori heap V8
      yang dapat menyimpan elemen secara berindeks (`0, 1, 2, ...`). Karena JS
      bersifat dinamis, `new Array(3).fill("")` menyiapkan 3 slot awal tanpa
      mengunci tipe elemen secara paksa di level compiler (berbeda dengan C++
      `string kode[3];` maupun TypeScript `string[]`). Namun demi kerapian dan
      konsistensi konsep Parallel Arrays, setiap array tetap diisi satu jenis
      data yang seragam.
    - Kenapa `const` Tetap Mengizinkan `kode[0] = "BRG01"`?:
      `const` hanya melarang pengikatan ulang variabel (`kode = [...]`). Mengisi
      atau mengubah elemen di dalam array (`kode[0] = ...`) tetap sah karena
      referensi objek array-nya sendiri tidak berubah.
    - Komparasi Deklarasi Array Lintas Bahasa (Aturan 13):
      * C++        : `string kode[3];` -> Array statis stack, tipe homogen ketat.
      * JavaScript : `const kode = new Array(3).fill("");` -> Array dinamis heap.
      * TypeScript : `const kode: string[] = new Array<string>(3).fill("");`
      * Dart       : `final List<String> kode = List<String>.filled(3, '');`
    - Peta Ekosistem UI JavaScript (Aturan 14):
      Daftar produk dalam bentuk Array inilah yang nantinya di-map menjadi
      komponen visual baris demi baris di aplikasi kasir **React**, **React
      Native**, maupun **Electron**.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Menulis Sintaks TypeScript di File `.js`:
      Menulis `const kode: string[] = ...` di berkas JavaScript murni akan
      langsung ditolak oleh `node --check` dengan error `SyntaxError`.
    - Mengakses Indeks di Luar Batas (`harga[3]`):
      JavaScript tidak langsung crash seperti Dart atau Java, melainkan
      mengembalikan `undefined` sehingga bisa mencetak `Rp undefined` diam-diam!
    - Memakai Kutip Biasa (`"..."` atau `'...'`) untuk Template Literal:
      `${kode[0]}` HANYA bekerja di dalam tanda backtick (`` ` ` ``).
 ============================================================================
*/
