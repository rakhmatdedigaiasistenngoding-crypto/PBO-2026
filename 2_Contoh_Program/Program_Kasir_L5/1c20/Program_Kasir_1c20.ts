/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: switch-case) - Edisi TypeScript
 * Bahasa       : TypeScript (Node.js + tsx v4 - Statically Typed Superset of JS)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c20:
 * Pada versi ini, kita mempelajari struktur PERCABANGAN MULTI-ARAH yang cepat:
 * `switch - case - break - default` berbasis Nomor Urut Menu (number: 1, 2, 3...).
 *
 * 💡 PERBANDINGAN PARADIGMA & SINTAKS DENGAN C++ (ATURAN 13):
 * 1. Di C++, program dimulai dari `int main()` sebagai fungsi top-level prosedural.
 *    Di TypeScript/Node.js, kita membungkus alur prosedural ke dalam `main()`
 *    berbasis `async` dengan `.catch(...)` untuk menangani error fatal secara bersih,
 *    tanpa perlu membuat arsitektur OOP sama sekali.
 * 2. Fungsi `console.log(...)` di TypeScript adalah padanan langsung dari
 *    `cout << ... << endl;` pada C++ untuk mencetak baris teks ke stdout.
 * 3. Anotasi tipe eksplisit `string[][]` dan `number[][]` di TypeScript sepadan
 *    dengan `string[3][4]` dan `int[3][1]` di C++ (*statically typed* pada fase
 *    pengecekan tipe sebelum dieksekusi oleh `tsx`).
 * 4. Tipe `number` di TypeScript menyatukan bilangan bulat (`int`) dan desimal
 *    (`double`) di C++, sehingga evaluasi `switch (pilihanNomor1)` bekerja untuk
 *    angka bulat 1, 2, 3 dengan sintaks `case ...: ... break;` yang identik.
 *
 * 💡 MENGAPA SWITCH-CASE DIPAKAI DI VERSI INI?
 * 1. Di seri 1c1, kita memakai `if-else` karena C++ menolak tipe teks di `switch`.
 * 2. Di Versi 1c20 ini, input kasir berupa angka menu tetap (1, 2, 3), sehingga
 *    struktur `switch - case - break - default` jauh lebih rapi dan terstruktur.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - TYPESCRIPT / AIRBNB):
 * 1. Nama File     : Menurut konvensi Proyek PBO 2026 (Aturan 3), nama file
 *                    mengikuti format `Program_Kasir_1c20.ts` agar seragam
 *                    di seluruh 9 bahasa pemrograman.
 * 2. Variabel &    : Menggunakan `camelCase` (contoh: `barangString`,
 *    Fungsi          `pilihanNomor1`, `main`).
 * 3. Konstanta     : Menurut Airbnb/MDN Style Guide, konstanta global biasanya
 *                    memakai `UPPER_SNAKE_CASE`. Namun khusus variabel identitas
 *                    template Aturan 12 (`namaPengembang`, `namaMahasiswa`,
 *                    `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`), penamaan
 *                    memakai `camelCase` agar konsisten di seluruh bahasa.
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

async function main(): Promise<void> {
  // ========================================================================
  // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
  // ========================================================================
  // Kata kunci `const` + tipe `: string` sepadan dengan `const string` di C++.
  const namaPengembang: string = "Rakhmat Dedi G";
  const namaMahasiswa: string = "Budi Santoso";
  const npmMahasiswa: string = "22081010099";
  const kelasMahasiswa: string = "IF-26-PBO";
  const versiProgram: string = "Versi 1c20";

  // ========================================================================
  // 2. HEADER TERMINAL (AWAL EKSEKUSI)
  // ========================================================================
  // `console.log(...)` di TypeScript sepadan dengan `cout << ... << endl;` di C++.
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
  // Di C++ ditulis `string barangString[3][4]`, di TypeScript memakai `string[][]`.
  const barangString: string[][] = [
    ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
    ["B002", "Gula Pasir", "Gulaku", "Sembako"],
    ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
  ];

  // Matriks Angka: 3 baris produk x 1 kolom angka [Harga]
  // Di C++ ditulis `int barangInt[3][1]`, di TypeScript memakai `number[][]`.
  const barangInt: number[][] = [
    [75000],
    [18000],
    [28000],
  ];

  // ========================================================================
  // 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
  // ========================================================================
  // Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
  console.log("\n=== [TYPESCRIPT] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===");
  console.log(`1. ${barangString[0][1]} (${barangString[0][2]}) - Rp ${barangInt[0][0]}`);
  console.log(`2. ${barangString[1][1]} (${barangString[1][2]}) - Rp ${barangInt[1][0]}`);
  console.log(`3. ${barangString[2][1]} (${barangString[2][2]}) - Rp ${barangInt[2][0]}`);
  console.log("===================================================");

  // ========================================================================
  // 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
  // ========================================================================
  const pilihanNomor1: number = 2; // Simulasi kasir menekan angka 2 (Gula Pasir)
  console.log("\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]");
  console.log(`NOMOR MENU DIPILIH : ${pilihanNomor1}`);

  // `switch-case` mengevaluasi kesamaan ketat (===) antara pilihanNomor1 dan label case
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
      break; // Wajib ada! Mencegah fall-through (eksekusi bocor ke case 2)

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
  const pilihanNomor2: number = 99; // Simulasi salah input angka 99 yang tidak ada di menu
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
      // Karena 99 tidak cocok dengan case 1, 2, maupun 3, runtime langsung masuk ke sini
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

// Menjalankan main() dan menangkap error tak terduga dengan exit code yang aman
main().catch((error: unknown): void => {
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
      ├──> Inisialisasi array 2D bertipe ketat `barangString: string[][]` & `barangInt: number[][]`
      ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3
      ├──> [Simulasi 1] Evaluasi switch(2) ──► Lompat ke case 2
      │     ├──> Akses baris indeks (2 - 1 = 1): Gula Pasir (Rp 18000)
      │     └──> break; ──► Keluar dari blok switch
      ├──> [Simulasi 2] Evaluasi switch(99) ──► Tidak ada case yang cocok
      │     └──> Masuk ke blok default: ──► Cetak pesan error defensif
      └──> Cetak Footer Verifikasi Identitas (Aturan 12) & selesai (atau exitCode = 1 jika gagal)

 2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `async / Promise<void>` & `main().catch(...)`:
      Pola standar modern di Node.js/TypeScript agar alur terminal terisolasi
      dalam satu titik masuk yang aman. Bila terjadi *unhandled rejection*,
      `.catch(...)` mencetak pesan galat ke `stderr` dan menyetel `process.exitCode = 1`
      (padanan `return 1;` di `int main()` pada C++).
    - Template Literal (`` `...${ekspresi}...` ``):
      Fitur modern ES6/TypeScript untuk menggabungkan teks dan variabel secara
      rapi menggunakan tanda backtick (`` ` ``), jauh lebih bersih dibanding
      rangkaian operator `<<` pada `cout <<` di C++.
    - Strict Type Annotations (`string`, `number`, `string[][]`, `number[][]`):
      Membantu TypeScript mendeteksi kesalahan tipe data sebelum kode dijalankan
      (misal mencoba memasukkan teks ke dalam `barangInt`), mirip dengan sifat
      *compile-time type safety* di C++.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
    - C++        : `cout << "Harga: Rp " << barangInt[0][0] << endl;` | `const string`
    - TypeScript : ``console.log(`Harga: Rp ${barangInt[0][0]}`);``   | `const ...: string`
    - Sama seperti C++, TypeScript mendukung `switch - case - break - default`
      dengan perilaku *fall-through* apabila kata kunci `break;` terlupa.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Fall-Through Bug (Lupa `break;`)**:
      Sama persis dengan C++, jika `break;` pada `case 1:` dihapus, maka `case 2:`
      juga ikut tereksekusi sampai bertemu `break;` berikutnya!
    - **Salah Kutip Template Literal**:
      Menulis `"Rp ${barangInt[0][0]}"` (memakai kutip ganda biasa) akan mencetak
      teks mentah `${barangInt[0][0]}` alih-alih nilainya. Wajib memakai backtick `` ` ``!
    - **Off-by-One Error pada Indeks Array**:
      Menu nomor `1` selalu berada di indeks baris `0` (`nomorMenu - 1`).
 ============================================================================
*/
