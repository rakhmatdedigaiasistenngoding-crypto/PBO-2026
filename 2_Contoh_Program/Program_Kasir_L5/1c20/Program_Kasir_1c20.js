/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: switch-case) - Edisi JavaScript
 * Bahasa       : JavaScript (Node.js v24+ - Dynamic Web & Server Runtime)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c20:
 * Pada versi ini, kita mempelajari struktur PERCABANGAN MULTI-ARAH yang cepat:
 * `switch - case - break - default` berbasis Nomor Urut Menu (1, 2, 3...).
 *
 * 💡 PERBANDINGAN PARADIGMA & SINTAKS DENGAN C++ (ATURAN 13):
 * 1. Di C++, titik masuk program adalah `int main()` sebagai fungsi prosedural.
 *    Di JavaScript/Node.js, kita membungkus alur prosedural di dalam `main()`
 *    berbasis `async` dengan `.catch(...)` untuk menangani error fatal secara bersih,
 *    tanpa membuat OOP sama sekali.
 * 2. Perintah `console.log(...)` di JavaScript adalah padanan langsung dari
 *    `cout << ... << endl;` pada C++ untuk menulis baris teks ke terminal stdout.
 * 3. Berbeda dari C++ yang *statically typed* (`string[3][4]` & `int[3][1]`),
 *    JavaScript bersifat *dynamically typed*: kita cukup memakai `const` dengan
 *    array bersarang (nested array) tanpa menuliskan tipe data secara eksplisit.
 * 4. Sama seperti C++, konstruksi `switch - case - break - default` di
 *    JavaScript juga memiliki sifat *fall-through* jika `break;` lupa ditulis.
 *
 * 💡 MENGAPA SWITCH-CASE DIPAKAI DI VERSI INI?
 * 1. Di seri 1c1, kita memakai `if-else` karena C++ menolak tipe string di `switch`.
 * 2. Di Versi 1c20 ini, pilihan kasir berupa angka bulat tetap (1, 2, 3), sehingga
 *    `switch - case - break - default` jauh lebih ringkas dan mudah dibaca.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - AIRBNB / MDN JS GUIDE):
 * 1. Nama File     : Menurut Aturan 3 Proyek PBO 2026, nama file diseragamkan
 *                    menjadi `Program_Kasir_1c20.js` di semua bahasa pembelajaran.
 * 2. Variabel &    : Menggunakan `camelCase` (contoh: `barangString`,
 *    Fungsi          `pilihanNomor1`, `main`).
 * 3. Konstanta     : Panduan Airbnb/MDN menganjurkan `UPPER_SNAKE_CASE` untuk
 *                    konstanta global, namun khusus variabel identitas template
 *                    Aturan 12 (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
 *                    `kelasMahasiswa`, `versiProgram`), penamaan memakai `camelCase`
 *                    agar seragam di seluruh template mahasiswa.
 *
 * 💡 BATASAN KETAT PEDAGOGI:
 * Program ini SENGAJA BELUM MENGGUNAKAN LOOPING (`for`/`while`/`do-while`) dan
 * BELUM MENGGUNAKAN OOP (masih murni prosedural terstruktur).
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal (`case 1` s.d. `case 3`) tanpa
 * atribut tambahan seperti ukuran, stok, maupun satuan produk. Mahasiswa bertugas
 * memperluas matriks, melengkapi atribut yang dihilangkan, dan menambah cabang `case`.
 */

async function main() {
  // ========================================================================
  // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
  // ========================================================================
  // `const` di JavaScript mencegah reassignment variabel (padanan `const` C++).
  const namaPengembang = "Rakhmat Dedi G";
  const namaMahasiswa = "Budi Santoso";
  const npmMahasiswa = "22081010099";
  const kelasMahasiswa = "IF-26-PBO";
  const versiProgram = "Versi 1c20";

  // ========================================================================
  // 2. HEADER TERMINAL (AWAL EKSEKUSI)
  // ========================================================================
  // `console.log(...)` di JavaScript sepadan dengan `cout << ... << endl;` di C++.
  console.log("======================================================================");
  console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR ${versiProgram}`);
  console.log("Modul Praktikum: Menu Pilihan Cepat via ID Angka (Switch-Case)");
  console.log("======================================================================");
  console.log("[IDENTITAS PENGEMBANG & MAHASISWA]");
  console.log(`Pengembang : ${namaPengembang}`);
  console.log(`Kelas      : ${kelasMahasiswa}`);
  console.log(`NPM        : ${npmMahasiswa}`);
  console.log(`Nama       : ${namaMahasiswa}`);
  console.log("======================================================================");

  // ========================================================================
  // 3. DEKLARASI & INISIALISASI MATRIKS 2-DIMENSI (3 PRODUK CONTOH DOSEN)
  // ========================================================================
  // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
  // Di C++ wajib dideklarasikan `string barangString[3][4]`, di JS cukup array 2D.
  const barangString = [
    ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
    ["B002", "Gula Pasir", "Gulaku", "Sembako"],
    ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
  ];

  // Matriks Angka: 3 baris produk x 1 kolom angka [Harga]
  // Di C++ ditulis `int barangInt[3][1]`, di JS memakai nested array angka.
  const barangInt = [
    [75000],
    [18000],
    [28000],
  ];

  // ========================================================================
  // 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
  // ========================================================================
  // Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
  console.log("\n=== [JAVASCRIPT] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===");
  console.log(`1. ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}`);
  console.log(`2. ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}`);
  console.log(`3. ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}`);
  console.log("===================================================");

  // ========================================================================
  // 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
  // ========================================================================
  const pilihanNomor1 = 2; // Simulasi kasir menekan angka 2 (Gula Pasir)
  console.log("\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]");
  console.log(`NOMOR MENU DIPILIH : ${pilihanNomor1}`);

  // `switch` di JavaScript menggunakan perbandingan ketat (===) lalu lompat ke case yang cocok
  switch (pilihanNomor1) {
    case 1:
      // Menu 1 dipetakan ke baris indeks 0 (1 - 1 = 0)
      console.log("STATUS: Barang Ditemukan via Switch-Case!");
      console.log("RINCIAN PRODUK:");
      console.log("- Nomor Urut : 1");
      console.log(`- Kode SKU   : ${barangString[0][0]}`);
      console.log(`- Nama       : ${barangString[0][1]} (${barangString[0][2]})`);
      console.log(`- Kategori   : ${barangString[0][3]}`);
      console.log(`- Harga      : Rp ${barangInt[0][0]}`);
      break; // Wajib ada! Menghentikan eksekusi agar tidak merembes ke case 2

    case 2:
      // Menu 2 dipetakan ke baris indeks 1 (2 - 1 = 1)
      console.log("STATUS: Barang Ditemukan via Switch-Case!");
      console.log("RINCIAN PRODUK:");
      console.log("- Nomor Urut : 2");
      console.log(`- Kode SKU   : ${barangString[1][0]}`);
      console.log(`- Nama       : ${barangString[1][1]} (${barangString[1][2]})`);
      console.log(`- Kategori   : ${barangString[1][3]}`);
      console.log(`- Harga      : Rp ${barangInt[1][0]}`);
      break;

    case 3:
      // Menu 3 dipetakan ke baris indeks 2 (3 - 1 = 2)
      console.log("STATUS: Barang Ditemukan via Switch-Case!");
      console.log("RINCIAN PRODUK:");
      console.log("- Nomor Urut : 3");
      console.log(`- Kode SKU   : ${barangString[2][0]}`);
      console.log(`- Nama       : ${barangString[2][1]} (${barangString[2][2]})`);
      console.log(`- Kategori   : ${barangString[2][3]}`);
      console.log(`- Harga      : Rp ${barangInt[2][0]}`);
      break;

    default:
      // Jalur pengaman otomatis jika angka di luar 1..3
      console.log("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!");
      console.log("PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d. 3).");
      break;
  }

  console.log("---------------------------------------------------");

  // ========================================================================
  // 6. SIMULASI 2: KASIR MEMILIH NOMOR MENU SALAH (NOMOR 99 -> DEFAULT)
  // ========================================================================
  const pilihanNomor2 = 99; // Simulasi salah input angka 99 yang tidak ada di menu
  console.log("\n[SIMULASI 2: Kasir Memilih Nomor Menu Salah]");
  console.log(`NOMOR MENU DIPILIH : ${pilihanNomor2}`);

  switch (pilihanNomor2) {
    case 1:
      console.log(`STATUS: Barang Ditemukan (${barangString[0][1]})!`);
      break;
    case 2:
      console.log(`STATUS: Barang Ditemukan (${barangString[1][1]})!`);
      break;
    case 3:
      console.log(`STATUS: Barang Ditemukan (${barangString[2][1]})!`);
      break;
    default:
      // Karena 99 tidak cocok dengan case 1, 2, maupun 3, eksekusi masuk ke default
      console.log("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!");
      console.log(`PESAN : Nomor ${pilihanNomor2} di luar jangkauan menu warung (1 s.d. 3)!`);
      break;
  }

  // ========================================================================
  // 7. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
  // ========================================================================
  console.log("\n======================================================================");
  console.log("[VERIFIKASI TUGAS & IDENTITAS]");
  console.log(`Versi Program             : ${versiProgram}`);
  console.log(`Pengembang Template       : ${namaPengembang}`);
  console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
  console.log(`NPM                       : ${npmMahasiswa}`);
  console.log(`Kelas                     : ${kelasMahasiswa}`);
  console.log("======================================================================");
}

// Menjalankan main() dan mengatur exitCode = 1 jika terjadi error fatal
main().catch((error) => {
  console.error("[ERROR FATAL] Terjadi kesalahan saat menjalankan program:", error);
  process.exitCode = 1;
});

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi konstanta identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi nested array `barangString` (3x4) dan `barangInt` (3x1)
      ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3
      ├──> [Simulasi 1] Evaluasi switch(2) ──► Lompat ke case 2
      │     ├──> Akses baris indeks (2 - 1 = 1): Gula Pasir (Rp 18000)
      │     └──> break; ──► Keluar dari blok switch
      ├──> [Simulasi 2] Evaluasi switch(99) ──► Tidak ada case yang cocok
      │     └──> Masuk ke blok default: ──► Cetak pesan error defensif
      └──> Cetak Footer Verifikasi Identitas (Aturan 12) & selesai (atau exitCode = 1 jika gagal)

 2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `async` + `main().catch(...)`:
      Pola standar modern di Node.js untuk membungkus entry point sehingga bila
      terjadi galat tak terduga, pesan error dicetak ke `stderr` dan OS
      menerima status gagal (`process.exitCode = 1`, padanan `return 1` di C++).
    - Template Literal (`` `...${ekspresi}...` ``):
      Menggunakan backtick (`` ` ``) untuk menyisipkan nilai variabel/array
      langsung ke dalam string tanpa perlu menumpuk tanda `+` atau `<<` (`cout`).
    - Sifat Perbandingan Ketat (`===`) pada `switch` JavaScript:
      `switch` di JS membandingkan nilai sekaligus tipe data (`===`). Angka `2`
      cocok dengan `case 2:`, tetapi string `"2"` TIDAK akan cocok dengan `case 2:`.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
    - C++        : `cout << "Harga: Rp " << barangInt[0][0] << endl;` | Static typing
    - JavaScript : ``console.log(`Harga: Rp ${barangInt[0][0]}`);``   | Dynamic typing
    - Keduanya memakai blok `switch - case - break - default` dengan semantik
      *fall-through* yang sama apabila `break;` lupa dicantumkan.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Fall-Through Bug (Lupa `break;`)**:
      Jika `break;` di akhir `case 1:` terlupa, maka `case 2:` akan ikut dijalankan
      meskipun nilainya tidak cocok!
    - **Membandingkan String `"2"` dengan `case 2:`**:
      Karena `switch` JavaScript memakai `===` tanpa konversi tipe otomatis,
      teks `"2"` tidak akan masuk ke `case 2:`.
    - **Lupa Backtick pada `${...}`**:
      Menggunakan kutip tunggal `'...'` atau ganda `"..."` membuat `${...}` dicetak
      mentah sebagai teks biasa.
 ============================================================================
*/
