/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1a (Prototype Variabel Tunggal Sekuensial)
 * Bahasa       : JavaScript (Node.js v24, CommonJS Modern JS)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1A:
 * Ini adalah titik start paling dasar (level 0 menuju PBO) untuk belajar
 * bagaimana komputer menyimpan dan menampilkan data menggunakan variabel
 * tunggal secara sekuensial (berurutan dari atas ke bawah).
 * - Belum ada Array (`[]`).
 * - Belum ada Percabangan (`if` / `switch`).
 * - Belum ada Perulangan (`for` / `while` / `do-while`).
 * - Belum ada fungsi tambahan, File I/O, maupun Class OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS JAVASCRIPT):
 * Mengacu pada Airbnb JavaScript Style Guide & MDN Web Docs:
 * 1. camelCase        : Standar wajib untuk variabel lokal, konstanta lokal,
 *                       parameter, dan fungsi (contoh: nama1, harga1, main()).
 * 2. PascalCase       : Dipakai untuk nama Class dan Constructor saat masuk
 *                       materi PBO di Versi 3a nanti (contoh: Barang, Kasir).
 * 3. UPPER_SNAKE_CASE : Lazim dipakai untuk konstanta global statis di level
 *                       modul yang nilainya tidak pernah berubah.
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara konvensional, konstanta konfigurasi di JavaScript sering ditulis
 * memakai UPPER_SNAKE_CASE. Namun, lima variabel identitas template Aturan 12
 * (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`,
 * `versiProgram`) sengaja ditulis memakai camelCase agar seragam lintas 9
 * bahasa pemrograman di proyek PBO 2026.
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Berbeda dengan C++ yang bersifat *statically-typed* (wajib menulis tipe
 *   `string` atau `int` di depan nama variabel), JavaScript bersifat
 *   *dynamically-typed*: kita cukup menulis `const` (atau `let`) dan tipe data
 *   ditentukan otomatis oleh nilainya saat runtime.
 * - `console.log(...)` di JavaScript adalah padanan langsung dari `cout << ...`
 *   di C++, bedanya `console.log()` otomatis berpindah baris di akhir.
 * - Entry point di Node.js dibungkus ke dalam fungsi asinkron `main()` dan
 *   dijalankan via `main().catch(...)` dengan `console.error(...)` serta
 *   `process.exitCode = 1` apabila terjadi error fatal saat runtime.
 * - Variabel vs Atribut: `nama1`, `harga1`, dsb di sini masih berupa "Variabel"
 *   mandiri di dalam `main()`. Nanti di Versi 3a (PBO), variabel tersebut akan
 *   dimasukkan ke Class dan disebut "Atribut" (Property).
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Program contoh dosen ini sengaja dibatasi hanya memuat 3 barang contoh
 * (Beras Ramos, Minyak Goreng, Mie Instan) dengan 4 atribut inti per barang
 * (`nama`, `merk`, `kategori`, `harga`). Atribut pelengkap seperti satuan,
 * stok, dan ukuran sengaja DIHILANGKAN agar mahasiswa berlatih menganalisis
 * kebutuhan data, memilih tipe data yang tepat, serta melengkapinya dengan
 * penamaan variabel unik berakhiran NPM pada tugas mandiri.
 */

async function main() { // Titik masuk utama (entry point) asinkron JavaScript; setara dengan fungsi `main()` pada C++ namun mendukung `async/await`
    // ========================================================================
    // 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
    // ========================================================================
        // Kata kunci `const` mengunci variabel agar tidak dapat diisi ulang (re-assign), mirip `const` di C++.
        const namaPengembang = "Rakhmat Dedi G"; // Identitas pengembang template/baseline dosen
        const namaMahasiswa  = "Budi Santoso";   // Template nama lengkap mahasiswa (wajib diganti saat tugas)
        const npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai penanda keaslian karya
        const kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
        const versiProgram   = "Versi 1a";       // Label versi program yang sedang dieksekusi

        // ====================================================================
        // 2. DEKLARASI & INISIALISASI DATA BARANG (VARIABEL TUNGGAL SEKUENSIAL)
        // ====================================================================
        // Karena belum memakai Array maupun Class, setiap data barang disimpan
        // di variabel tunggal terpisah. Perhatikan JS tidak menuliskan `string`/`int` secara eksplisit.

        // --- Barang 1: Beras Ramos ---
        const nama1     = "Beras Ramos"; // Nilai bertipe String secara dinamis
        const merk1     = "Maknyuss";    // Menyimpan teks merk dagang produk ke-1
        const kategori1 = "Sembako";     // Menyimpan kategori produk ke-1
        const harga1    = 75000;         // Nilai bertipe Number (tanpa pemisah `int`/`double` seperti C++), Rp 75.000

        // --- Barang 2: Minyak Goreng ---
        const nama2     = "Minyak Goreng"; // Variabel mandiri terpisah untuk nama produk ke-2
        const merk2     = "Bimoli";        // Merk dagang produk ke-2
        const kategori2 = "Sembako";       // Kategori produk ke-2
        const harga2    = 18000;           // Harga produk ke-2 dalam satuan rupiah (Rp 18.000)

        // --- Barang 3: Mie Instan ---
        const nama3     = "Mie Instan"; // Variabel mandiri terpisah untuk nama produk ke-3
        const merk3     = "Indomie";    // Merk dagang produk ke-3
        const kategori3 = "Makanan";    // Kategori produk ke-3
        const harga3    = 3000;         // Harga produk ke-3 dalam satuan rupiah (Rp 3.000)

        // [Catatan Missing Code]: Variabel satuan, stok, dan ukuran sengaja belum
        // dibuat di contoh dosen agar menjadi tantangan analisis bagi mahasiswa.

        // ====================================================================
        // 3. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
        // ====================================================================
        // `console.log()` memadankan `cout << ... << "\n"` di C++.
        // Template literal backtick (`... ${variabel} ...`) mempermudah penggabungan teks dan angka.
        console.log("======================================================================");
        console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR (${versiProgram})`);
        console.log("Modul Praktikum : Variabel Tunggal Sekuensial Primitif [JavaScript]");
        console.log(`Pengembang      : ${namaPengembang}`);
        console.log("----------------------------------------------------------------------");
        console.log("[IDENTITAS MAHASISWA]");
        console.log(`Nama  : ${namaMahasiswa}`);
        console.log(`NPM   : ${npmMahasiswa}`);
        console.log(`Kelas : ${kelasMahasiswa}`);
        console.log("======================================================================\n");

        // ====================================================================
        // 4. CETAK DAFTAR DATA BARANG SECARA SEKUENSIAL (TANPA LOOP)
        // ====================================================================
        // Karena belum belajar perulangan (for/while), tiap barang dicetak manual satu per satu.
        console.log("=== [JavaScript] DATA BARANG WARUNG MAKMUR JAYA ===\n");

        // Cetak Barang 1
        console.log(`1. ${nama1} (${merk1})`);
        console.log(`   Kategori : ${kategori1}`);
        console.log(`   Harga    : Rp ${harga1}\n`);

        // Cetak Barang 2
        console.log(`2. ${nama2} (${merk2})`);
        console.log(`   Kategori : ${kategori2}`);
        console.log(`   Harga    : Rp ${harga2}\n`);

        // Cetak Barang 3
        console.log(`3. ${nama3} (${merk3})`);
        console.log(`   Kategori : ${kategori3}`);
        console.log(`   Harga    : Rp ${harga3}\n`);

        // ====================================================================
        // 5. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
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
    {{Siapkan konstanta identitas Aturan 12:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Inisialisasi 3 set variabel tunggal sekuensial (dinamis):
      Barang 1 (nama1..harga1), Barang 2 (nama2..harga2), Barang 3 (nama3..harga3)}}
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via console.log()/]
       |
       v
    [/Cetak rincian Barang 1, Barang 2, dan Barang 3 secara berurutan/]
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
    - Output & Error Standar Node.js (`console.log`, `console.error`, `process.exitCode`):
      Versi 1a berjalan secara sekuensial dan non-interaktif (tanpa membaca input
      keyboard dari `process.stdin`), sehingga tidak memerlukan modul `node:readline`.
      Keluaran dicetak ke `stdout` via `console.log()` (atau `process.stdout.write()`),
      sedangkan galat runtime ditulis ke `stderr` melalui `console.error()` (atau
      `process.stderr.write()`) dengan status keluar `process.exitCode = 1`.
    - Dynamic Typing (`const`) vs Static Typing C++ (`string`, `int`):
      Di C++, tipe data variabel harus diumumkan di awal dan tidak bisa berubah.
      Di JavaScript, `const` hanya mengunci *pengikatan* (variabel tidak bisa
      di-assign ulang ke nilai baru), sementara tipe datanya dikenali otomatis
      saat runtime oleh engine V8 (`typeof nama1 === "string"`, `typeof harga1
      === "number"`).
    - `console.log()` & Template Literal vs `cout <<` C++:
      `console.log()` adalah fungsi output standar JS yang mencetak teks ke
      konsol beserta newline (`\n`) otomatis. Penulisan `` `${variabel}` ``
      memakai karakter *backtick* (sebelah kiri angka 1 pada keyboard) untuk
      menyisipkan variabel langsung tanpa merangkai tanda `+`.
    - Peran `main().catch(...)` & `process.exitCode = 1`:
      Fungsi `async` selalu mengembalikan objek `Promise`. Menambahkan
      `.catch(...)` memastikan setiap galat runtime ditangani secara eksplisit dan
      `process.exitCode = 1` melaporkan kegagalan eksekusi ke Sistem Operasi
      (setara `return 1;` di C++).
    - Peta Ekosistem UI JavaScript (Aturan 14):
      JavaScript adalah tulang punggung ekosistem aplikasi modern mulai dari
      web frontend (**React**), mobile (**React Native**), hingga aplikasi kasir
      desktop lintas OS (**Electron**).

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Memakai kutip ganda (`"Rp ${harga1}"`) atau kutip tunggal (`'Rp ${harga1}'`)
      alih-alih backtick (`` `Rp ${harga1}` ``), sehingga tulisan `${harga1}`
      tercetak mentah sebagai teks biasa.
    - Menulis sintaks TypeScript di file `.js` (misalnya `const harga1: number = 75000`),
      yang akan langsung ditolak oleh `node --check` sebagai `SyntaxError`.
    - Mencoba mengubah isi variabel `const` (misal `nama1 = "Lain";`) yang
      memicu error runtime `TypeError: Assignment to constant variable`.
 ============================================================================
*/
