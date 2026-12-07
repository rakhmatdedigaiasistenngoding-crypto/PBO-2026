/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1b (Array / List 1-Dimensi Paralel Tanpa Perulangan)
 * Bahasa       : TypeScript (Node.js + tsx v4, Strict Types)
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
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS TYPESCRIPT):
 * Mengacu pada TypeScript Handbook & Google TypeScript Style Guide:
 * 1. camelCase        : Standar wajib untuk variabel lokal, konstanta lokal,
 *                       array lokal, parameter, dan fungsi (contoh: kode, nama,
 *                       harga, main()).
 * 2. PascalCase       : Dipakai untuk nama Class, Interface, Type Alias, dan
 *                       Enum saat masuk materi PBO (contoh: Promise, Array).
 * 3. UPPER_SNAKE_CASE : Lazim dipakai untuk konstanta konfigurasi atau kapasitas
 *                       statis (contoh: JUMLAH_BARANG).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara konvensional, konstanta statis di TypeScript sering ditulis memakai
 * UPPER_SNAKE_CASE (seperti `JUMLAH_BARANG` di bawah). Namun, lima konstanta
 * identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 * `kelasMahasiswa`, `versiProgram`) sengaja ditulis memakai camelCase agar
 * selaras dan seragam lintas 9 bahasa pemrograman di proyek PBO 2026.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - TypeScript menambahkan sistem tipe statis (*statically-typed*) di atas
 *   JavaScript (`string[]`, `number[]`), mirip seperti array bertipe di C++
 *   (`string kode[]`, `int harga[]`) agar salah tipe terdeteksi lebih awal.
 * - Berbeda dengan C++ yang memakai `int` dan `double`, TypeScript menyatukan
 *   seluruh bilangan ke tipe `number` sehingga array harga bertipe `number[]`.
 * - Fungsi `console.log(...)` di TypeScript/Node.js adalah padanan langsung
 *   dari `cout << ...` di C++, dan otomatis menambahkan baris baru (`\n`).
 * - Di Node.js, entry point dibungkus ke dalam fungsi asinkron `main()` lalu
 *   dijalankan via `main().catch(...)` dengan `console.error(...)` serta
 *   mengirim `process.exitCode = 1` apabila terjadi error fatal saat runtime.
 * - Variabel Array vs Atribut: Array paralel `kode`, `nama`, `harga` di sini
 *   masih berstatus "Variabel" lokal di dalam `main()`. Nanti di Versi 3a (PBO),
 *   data tiap barang disatukan menjadi "Atribut" (Property) di dalam Class.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
 * Gula Pasir Putih, Mie Instan) dengan 5 array inti (`kode`, `nama`, `merk`,
 * `kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
 * sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
 * array pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
 */

async function main(): Promise<void> { // Titik masuk utama (entry point) asinkron TypeScript; setara dengan fungsi `main()` pada C++ namun mendukung `async/await`
    // ========================================================================
    // 1. KONSTANTA KAPASITAS & TEMPLATE IDENTITAS (ATURAN 12)
    // ========================================================================
        // Konstanta kapasitas `JUMLAH_BARANG` memakai UPPER_SNAKE_CASE sesuai konvensi TypeScript.
        const JUMLAH_BARANG: number = 3; // Kapasitas awal array (3 petak data: indeks 0, 1, dan 2)

        // Lima konstanta identitas memakai camelCase sesuai kompromi Aturan 12.
        const namaPengembang: string = "Rakhmat Dedi G"; // Nama pengembang baseline contoh dosen
        const namaMahasiswa: string  = "Budi Santoso";   // Template nama mahasiswa (wajib diganti saat tugas)
        const npmMahasiswa: string   = "22081010099";    // Template NPM mahasiswa sebagai watermark keaslian
        const kelasMahasiswa: string = "IF-26-PBO";      // Template kelas praktikum mahasiswa
        const versiProgram: string   = "Versi 1b";       // Label versi program yang sedang berjalan

        // ====================================================================
        // 2. DEKLARASI ARRAY 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
        // ====================================================================
        // Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
        // Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
        // `new Array<T>(JUMLAH_BARANG).fill(...)` membuat array berisi 3 slot awal
        // yang terisi rapi (bukan slot kosong/sparse) dengan tipe ketat `string[]` / `number[]`.
        const kode: string[]     = new Array<string>(JUMLAH_BARANG).fill(""); // Array 1D bertipe `string[]` untuk Kode SKU tiap barang
        const nama: string[]     = new Array<string>(JUMLAH_BARANG).fill(""); // Array 1D bertipe `string[]` untuk Nama produk
        const merk: string[]     = new Array<string>(JUMLAH_BARANG).fill(""); // Array 1D bertipe `string[]` untuk Merk dagang
        const kategori: string[] = new Array<string>(JUMLAH_BARANG).fill(""); // Array 1D bertipe `string[]` untuk Kategori produk
        const harga: number[]    = new Array<number>(JUMLAH_BARANG).fill(0);  // Array 1D bertipe `number[]` untuk Harga satuan rupiah

        // ====================================================================
        // 3. INISIALISASI ELEMEN ARRAY MANUAL PER INDEKS (ZERO-BASED INDEXING)
        // ====================================================================
        // Di TypeScript (sama seperti C++), nomor indeks array SELALU dimulai dari 0, bukan 1.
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
        console.log("Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [TypeScript]");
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
        console.log("=== [TypeScript] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===\n");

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

// Menjalankan `main()` dan menangkap galat asinkron tak terduga agar OS menerima exit code 1
main().catch((err: unknown): void => {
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
    {{Deklarasi 5 Array 1D paralel (`string[]` & `number[]` via new Array().fill()):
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
    - Konsep Baru Perdana: Array Bertipe Statis `T[]` & `new Array<T>(n).fill(...)`:
      Di TypeScript, penulisan `string[]` (bisa juga `Array<string>`) memberi
      tahu compiler bahwa array tersebut HANYA boleh menampung data teks.
      Jika kita mencoba menulis `harga[0] = "75000"`, TypeScript langsung
      menolaknya. Pemanggilan `.fill("")` / `.fill(0)` mengisi nilai awal ke
      seluruh 3 slot di memori heap agar tidak terbentuk *sparse array* (slot
      kosong tak terdefinisi).
    - Mengapa Array Tetap Bisa Diubah Isinya Padahal Memakai `const`?:
      Pada TypeScript/JavaScript, `const kode: string[] = ...` mengunci
      **referensi alamat array**, bukan membekukan elemen di dalamnya. Artinya,
      kita boleh mengisi `kode[0] = "BRG01"`, tetapi dilarang menimpa seluruh
      wadah dengan `kode = ["LAIN"]`.
    - Komparasi Deklarasi Array Lintas Bahasa (Aturan 13):
      * C++        : `string kode[3];` -> Ukuran mutlak statis di stack.
      * TypeScript : `const kode: string[] = new Array<string>(3).fill("");` ->
                     Array dinamis di heap V8 dengan pengecekan tipe statis.
      * Dart       : `final List<String> kode = List<String>.filled(3, '');`
    - Peta Ekosistem UI TypeScript (Aturan 14):
      Di dunia nyata, array paralel/list produk seperti ini nantinya di-render
      menjadi tampilan tabel atau kartu belanja pada antarmuka **React** /
      **React Native** / **Electron**.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Mengakses Indeks di Luar Batas (`harga[3]`):
      Berbeda dengan Dart atau Java yang langsung melempar exception saat
      indeks keluar batas, JavaScript/TypeScript mengembalikan `undefined`
      tanpa crash! Hal ini bisa menyebabkan tercetak `Rp undefined` secara
      diam-diam jika salah menulis indeks.
    - Tertukar Kutip Ganda (`"..."`) dengan Backtick (`` `...` ``):
      Ekspresi `${kode[0]}` hanya dievaluasi di dalam **backtick**, bukan
      kutip ganda atau kutip tunggal.
    - Lupa `.fill(...)` saat Memakai `new Array(3)`:
      `new Array(3)` tanpa `.fill()` menghasilkan array renggang (*empty
      slots*) yang membuat beberapa operasi array di masa depan berperilaku
      aneh.
 ============================================================================
*/
