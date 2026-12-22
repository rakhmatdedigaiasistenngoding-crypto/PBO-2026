/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi TypeScript
 * Bahasa       : TypeScript (Node.js + tsx v4 - Statically Typed Superset JS)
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
 * - Memakai array bersarang bertipe ketat (strict types) sebagai padanan matriks C++:
 *   * `barangString: string[][]` : Matriks teks 3x4 [Kode, Nama, Merk, Kategori]
 *   * `barangInt: number[][]`    : Matriks angka 3x1 [Harga]
 * - Pencocokan Kode Barang menggunakan `if - else if - else` agar selaras
 *   dengan acuan C++ yang tidak mendukung `std::string` pada pernyataan `switch`.
 * - Aturan 13 (Perbandingan Sintaks C++ & Transisi Menuju PBO):
 *   * Sama seperti C++, TypeScript mengizinkan fungsi top-level `main()` berjalan
 *     secara prosedural tanpa perlu membungkus kode dalam struktur OOP.
 *   * `console.log(...)` di TypeScript/Node.js adalah padanan dari `cout << ... << endl;` di C++.
 *   * Variabel lokal seperti `nama1` atau `harga1` di sini masih berdiri
 *     sendiri secara prosedural; nanti di Seri 3a variabel semacam ini akan
 *     dibungkus menjadi *Atribut / Property* milik sebuah objek.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - Airbnb / TS Handbook):
 * 1. Nama File     : PascalCase dengan pemisah underscore (`Program_Kasir_1c30.ts`).
 * 2. Variabel Lokal: `camelCase` (contoh: `barangString`, `pilihanKode1`, `totalTagihan`).
 * 3. Konstanta     : Di ekosistem JS/TS, konstanta global lazim memakai
 *                    `UPPER_SNAKE_CASE` (Aturan 4.3), sedangkan variabel lokal `const`
 *                    dan variabel identitas template Aturan 12 (`namaPengembang`,
 *                    `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *                    memakai `camelCase` agar konsisten di seluruh bahasa.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 */

async function main(): Promise<void> {
    // ====================================================================
    // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    // ====================================================================
    // Keyword `const` + anotasi `: string` mengunci referensi & tipe data (padanan `const string` di C++).
    const namaPengembang: string = "Rakhmat Dedi G";
    const namaMahasiswa: string = "Budi Santoso";
    const npmMahasiswa: string = "22081010099";
    const kelasMahasiswa: string = "IF-26-PBO";
    const versiProgram: string = "Versi 1c30";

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
    const barangString: string[][] = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"]
    ];

    // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
    const barangInt: number[][] = [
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
    const pilihanKode1: string = "B001"; // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
    const qty1: number = 2;              // Simulasi jumlah beli = 2

    // Variabel penampung data Slot 1 (selalu diinisialisasi dengan tipe eksplisit)
    let nama1: string = "Barang Tidak Ditemukan";
    let merk1: string = "-";
    let harga1: number = 0;
    let subtotal1: number = 0;

    // Pencocokan kode barang Slot 1 memakai rantai percabangan if-else if (operator === membandingkan nilai & tipe)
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
    const pilihanKode2: string = "B002"; // Simulasi kasir memilih Kode B002 (Gula Pasir)
    const qty2: number = 3;              // Simulasi jumlah beli = 3

    // Variabel penampung data Slot 2
    let nama2: string = "Barang Tidak Ditemukan";
    let merk2: string = "-";
    let harga2: number = 0;
    let subtotal2: number = 0;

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
    const totalTagihan: number = subtotal1 + subtotal2;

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

main().catch((err: unknown) => {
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
    - Entry Point `main()` Asinkron (`Promise<void>`) & `main().catch(...)`:
      Pembungkusan `main()` secara asinkron menyiapkan arsitektur Node.js yang
      rapi dengan satu titik masuk. Bila terjadi *unhandled rejection*,
      `.catch(...)` mencetak pesan galat dan menyetel `process.exitCode = 1`.
    - Strict Types (`string[][]`, `number[][]`, `unknown`):
      TypeScript menambahkan pengecekan tipe statis sebelum dijalankan oleh `tsx`,
      sehingga kesalahan memasukkan teks ke kolom harga langsung terdeteksi.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Entry Point `main()` : C++ memakai `int main()` sinkron, sedangkan Node.js
                             TypeScript membungkusnya sebagai `async` yang
                             mengembalikan `Promise<void>` dan menyetel
                             `process.exitCode = 1` jika terjadi error fatal.
    - Output Terminal      : `console.log(...)` adalah padanan `cout << ... << endl;`
                             di C++.
    - Perbandingan String  : Di TS gunakan `===` (*strict equality*) agar nilai dan
                             tipe data sama-sama diperiksa, setara keamanannya dengan
                             perbandingan `std::string` (`==`) di C++.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Salah mengetik `subtotal2 = qty2 * harga1;` saat menyalin blok Slot 1 ke
      Slot 2 akan menghasilkan total tagihan yang keliru tanpa error sintaks.
    - **Memakai `==` Alih-alih `===`**:
      Operator `==` di JS/TS melakukan konversi tipe otomatis (*type coercion*)
      yang bisa mengecoh logika; biasakan selalu memakai `===`.
 ============================================================================
*/
