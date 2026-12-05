/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi JavaScript
 * Bahasa       : JavaScript (Node.js v24 - Dynamic Typing)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya naik level untuk melayani
 * TRANSAKSI JAMAK (Multi-Item Shopping Cart) memakai ALOKASI SLOT STATIS
 * (Slot Belanja 1 dan Slot Belanja 2) tanpa perulangan.
 *
 * 💡 MENGAPA MENGGUNAKAN SLOT STATIS TANPA LOOP?
 * Materi Perulangan (Looping: for/while/do-while) baru akan dipelajari di
 * Seri 1d. Tanpa looping, cara menampung lebih dari 1 barang dalam satu struk
 * adalah menyiapkan beberapa wadah variabel terpisah (Slot 1 & Slot 2), lalu
 * memproses pencocokan kode dan perkalian subtotalnya secara berurutan.
 * Pendekatan ini sengaja dibuat agar kamu merasakan langsung betapa repotnya
 * menyalin logika yang sama berkali-kali—supaya nanti di Seri 1d kamu makin
 * paham mengapa looping itu penyelamat hidup programmer!
 *
 * 💡 FORMULA BISNIS VERSI 1c30:
 * 1. Subtotal Slot = Jumlah Beli (qty) * Harga Satuan (harga)
 * 2. Total Tagihan = subtotal1 + subtotal2
 *
 * 💡 STRUKTUR DATA & PARADIGMA (PROSEDURAL TANPA OOP & TANPA LOOP):
 * - Memakai array bersarang (*nested array*) sebagai padanan matriks 2D di C++:
 *   * `barangString` : Matriks teks 3x4 [Kode, Nama, Merk, Kategori]
 *   * `barangInt`    : Matriks angka 3x1 [Harga]
 * - Pencocokan Kode Barang menggunakan `if - else if - else` agar selaras
 *   dengan acuan C++ yang tidak mendukung `std::string` pada pernyataan `switch`.
 * - Aturan 13 (Perbandingan Sintaks C++ & Transisi Menuju PBO):
 *   * Sama seperti C++, JavaScript mengizinkan `main()` berdiri di level atas
 *     secara prosedural tanpa perlu dibungkus struktur OOP.
 *   * `console.log(...)` di JavaScript/Node.js adalah padanan `cout << ... << endl;` di C++.
 *   * Variabel lokal seperti `nama1` atau `harga1` di sini masih berdiri
 *     sendiri secara prosedural; nanti di Seri 3a variabel semacam ini akan
 *     dibungkus menjadi *Atribut / Property* milik sebuah objek.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - Airbnb / MDN Style):
 * 1. Nama File     : PascalCase dengan pemisah underscore (`Program_Kasir_1c30.js`).
 * 2. Variabel Lokal: `camelCase` (contoh: `barangString`, `pilihanKode1`, `totalTagihan`).
 * 3. Konstanta     : Menurut Airbnb/MDN Style Guide (Aturan 4.3), konstanta global
 *                    lazim memakai `UPPER_SNAKE_CASE`, sementara variabel `const`
 *                    lokal dan identitas template Aturan 12 (`namaPengembang`,
 *                    `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *                    tetap memakai `camelCase` agar seragam lintas bahasa.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 */

async function main() {
    // ====================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ====================================================================
    // Keyword `const` mencegah reassignment variabel (padanan `const string` di C++).
    const namaPengembang = "Rakhmat Dedi G";
    const namaMahasiswa = "Budi Santoso";
    const npmMahasiswa = "22081010099";
    const kelasMahasiswa = "IF-26-PBO";
    const versiProgram = "Versi 1c30";

    // ====================================================================
    // 2. HEADER TERMINAL (AWAL EKSEKUSI)
    // ====================================================================
    // `console.log(...)` di Node.js setara dengan `cout << ... << endl;` di C++.
    console.log("======================================================================");
    console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR ${versiProgram}`);
    console.log("Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal");
    console.log("======================================================================");
    console.log("[IDENTITAS PENGEMBANG & MAHASISWA]");
    console.log(`Pengembang : ${namaPengembang}`);
    console.log(`Kelas      : ${kelasMahasiswa}`);
    console.log(`NPM        : ${npmMahasiswa}`);
    console.log(`Nama       : ${namaMahasiswa}`);
    console.log("======================================================================");

    // ====================================================================
    // 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
    // ====================================================================
    // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    const barangString = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"]
    ];

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
    const barangInt = [
        [75000],
        [18000],
        [28000]
    ];

    // ====================================================================
    // 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
    // ====================================================================
    // Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
    console.log("\nDAFTAR PRODUK PILIHAN DI ETALASE:");
    console.log(
        `1. [${barangString[0][0]}] ${barangString[0][1]} ` +
        `(${barangString[0][2]}) - Rp ${barangInt[0][0]}`
    );
    console.log(
        `2. [${barangString[1][0]}] ${barangString[1][1]} ` +
        `(${barangString[1][2]}) - Rp ${barangInt[1][0]}`
    );
    console.log(
        `3. [${barangString[2][0]}] ${barangString[2][1]} ` +
        `(${barangString[2][2]}) - Rp ${barangInt[2][0]}`
    );
    console.log("======================================================================");

    // ====================================================================
    // 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
    // ====================================================================
    console.log("\n[MEMULAI PENGISIAN KERANJANG BELANJA]");

    // --------------------------------------------------------------------
    // --- SLOT BELANJA 1 ---
    // --------------------------------------------------------------------
    const pilihanKode1 = "B001"; // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
    const qty1 = 2;              // Simulasi jumlah beli = 2

    // Variabel penampung data Slot 1 (selalu diinisialisasi agar tidak bernilai `undefined`)
    let nama1 = "Barang Tidak Ditemukan";
    let merk1 = "-";
    let harga1 = 0;
    let subtotal1 = 0;

    // Pencocokan kode barang Slot 1 memakai rantai percabangan if-else if (operator === ketat nilai & tipe)
    if (pilihanKode1 === barangString[0][0]) {
        nama1 = barangString[0][1];
        merk1 = barangString[0][2];
        harga1 = barangInt[0][0];
    } else if (pilihanKode1 === barangString[1][0]) {
        nama1 = barangString[1][1];
        merk1 = barangString[1][2];
        harga1 = barangInt[1][0];
    } else if (pilihanKode1 === barangString[2][0]) {
        nama1 = barangString[2][1];
        merk1 = barangString[2][2];
        harga1 = barangInt[2][0];
    } else {
        // Jalur pengaman defensif jika kode produk tidak terdaftar di katalog
        nama1 = "Barang Tidak Ditemukan";
        merk1 = "-";
        harga1 = 0;
    }

    // Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
    if (qty1 > 0) {
        subtotal1 = qty1 * harga1;
    }

    console.log("--- Slot Belanja 1 Ditambahkan ---");
    console.log(`Item      : [${pilihanKode1}] ${nama1} (${merk1})`);
    console.log(`Harga     : Rp ${harga1}`);
    console.log(`Kuantitas : ${qty1}`);
    console.log(`Subtotal  : Rp ${subtotal1}`);

    // --------------------------------------------------------------------
    // --- SLOT BELANJA 2 ---
    // --------------------------------------------------------------------
    const pilihanKode2 = "B002"; // Simulasi kasir memilih Kode B002 (Gula Pasir)
    const qty2 = 3;              // Simulasi jumlah beli = 3

    // Variabel penampung data Slot 2
    let nama2 = "Barang Tidak Ditemukan";
    let merk2 = "-";
    let harga2 = 0;
    let subtotal2 = 0;

    // Pencocokan kode barang Slot 2 (salinan logika yang sama untuk slot berbeda)
    if (pilihanKode2 === barangString[0][0]) {
        nama2 = barangString[0][1];
        merk2 = barangString[0][2];
        harga2 = barangInt[0][0];
    } else if (pilihanKode2 === barangString[1][0]) {
        nama2 = barangString[1][1];
        merk2 = barangString[1][2];
        harga2 = barangInt[1][0];
    } else if (pilihanKode2 === barangString[2][0]) {
        nama2 = barangString[2][1];
        merk2 = barangString[2][2];
        harga2 = barangInt[2][0];
    } else {
        nama2 = "Barang Tidak Ditemukan";
        merk2 = "-";
        harga2 = 0;
    }

    // Hitung subtotal Slot 2
    if (qty2 > 0) {
        subtotal2 = qty2 * harga2;
    }

    console.log("\n--- Slot Belanja 2 Ditambahkan ---");
    console.log(`Item      : [${pilihanKode2}] ${nama2} (${merk2})`);
    console.log(`Harga     : Rp ${harga2}`);
    console.log(`Kuantitas : ${qty2}`);
    console.log(`Subtotal  : Rp ${subtotal2}`);

    // ====================================================================
    // 6. AKUMULASI GRAND TOTAL BELANJA
    // ====================================================================
    const totalTagihan = subtotal1 + subtotal2;

    // ====================================================================
    // 7. CETAK STRUK BELANJA KASIR TERPADU
    // ====================================================================
    console.log("\n======================================================================");
    console.log("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ");
    console.log("======================================================================");
    console.log(`Kasir : ${namaPengembang}`);
    console.log("----------------------------------------------------------------------");
    console.log(`1. ${nama1} (${merk1})`);
    console.log(`   ${qty1} x Rp ${harga1} = Rp ${subtotal1}`);
    console.log(`2. ${nama2} (${merk2})`);
    console.log(`   ${qty2} x Rp ${harga2} = Rp ${subtotal2}`);
    console.log("----------------------------------------------------------------------");
    console.log(`TOTAL TAGIHAN KESELURUHAN : Rp ${totalTagihan}`);
    console.log("======================================================================");
    console.log("Terima kasih telah berbelanja di Warung Makmur Jaya!");

    // ====================================================================
    // 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    // ====================================================================
    console.log("======================================================================");
    console.log("[VERIFIKASI TUGAS & IDENTITAS]");
    console.log(`Versi Program             : ${versiProgram}`);
    console.log(`Pengembang Template       : ${namaPengembang}`);
    console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
    console.log(`NPM                       : ${npmMahasiswa}`);
    console.log(`Kelas                     : ${kelasMahasiswa}`);
    console.log("======================================================================");
}

main().catch((err) => {
    // Penanganan error fatal + set exitCode = 1 (padanan `return 1;` di C++)
    console.error("Terjadi kesalahan fatal saat menjalankan program:", err);
    process.exitCode = 1;
});

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi konstanta identitas Aturan 12
      ├──> Cetak Header Terminal & matriks 2D `barangString` / `barangInt`
      ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
      ├──> [Slot 1] Cocokkan kode "B001" via if-else if ──► subtotal1 = 2 * 75000 = 150000
      ├──> [Slot 2] Cocokkan kode "B002" via if-else if ──► subtotal2 = 3 * 18000 = 54000
      ├──> [Total] Akumulasi Grand Total: totalTagihan = 150000 + 54000 = 204000
      ├──> Cetak Struk Transaksi & Footer Verifikasi Identitas (Aturan 12)
      └──> Selesai (atau `.catch()` ──► exitCode = 1) ──► [Selesai]

 2. BEDAH MENDALAM PUSTAKA & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - `async` `main()` & `main().catch(...)`:
      Menggunakan pola asinkron dengan `main().catch(...)` sebagai titik masuk
      tunggal agar error tak terduga tertangani rapi (`process.exitCode = 1`).
    - Dynamic Typing di JavaScript:
      Tidak seperti C++ (`int`, `string`) atau Dart/TypeScript, JavaScript tidak
      meminta penulisan tipe data di depan variabel (`const` / `let`), sehingga
      disiplin penamaan dan inisialisasi awal sangat krusial.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Entry Point `main()` : C++ memakai `int main()` sinkron dan mengembalikan
                             `0`/`1`, sedangkan JS Node.js membungkusnya secara
                             asinkron dan mengatur `process.exitCode = 1` jika error.
    - Output Terminal      : `console.log(...)` di JS adalah padanan langsung dari
                             `cout << ... << endl;` di C++.
    - Perbandingan String  : JS memakai `===` (*strict equality*) untuk mengecek
                             kesamaan teks sekaligus tipe tanpa konversi otomatis,
                             setara keamanannya dengan `==` pada `std::string` C++.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Memakai `let` Tanpa Nilai Awal (`undefined`)**:
      Jika `let harga1;` dibiarkan kosong lalu dikalikan `qty1`, hasilnya menjadi
      `NaN` (*Not a Number*), bukan error kompilator.
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Salah mengetik `subtotal2 = qty2 * harga1;` saat menyalin blok Slot 1 ke
      Slot 2 akan menghasilkan total tagihan yang keliru secara diam-diam.
    - **Memakai `==` Alih-alih `===`**:
      Operator `==` dapat menganggap `"0" == 0` bernilai `true`; selalu gunakan
      `===` untuk pencocokan kode produk yang aman.
 ============================================================================
*/
