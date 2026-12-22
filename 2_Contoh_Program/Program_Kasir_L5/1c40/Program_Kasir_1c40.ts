/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi TypeScript
 * Bahasa       : TypeScript (Node.js + tsx v4 - Strict Static Typing)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c40:
 * Melanjutkan Versi 1c30 (keranjang statis multi-item), pada Versi 1c40 ini
 * sistem kasir berevolusi menangani LOGIKA BISNIS FINANSIAL LENGKAP sebelum
 * masuk ke materi Perulangan (Looping) di Versi 1d:
 * 1. Evaluasi Diskon Belanja menggunakan percabangan rentang (if-else).
 * 2. Pemilihan Metode Pembayaran diskrit menggunakan percabangan multi-arah
 *    (switch - case - break - default) beserta penentuan Biaya Admin.
 * 3. Operasi aritmetika numerik pada tipe `number` dengan pembulatan presisi
 *    memakai `Math.round(...)` agar bebas galat biner IEEE 754.
 * 4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - TS / AIRBNB):
 * 1. Variabel lokal, parameter, dan fungsi wajib memakai 'camelCase'
 *    (contoh: barangString, totalBelanjaKotor, biayaAdmin, uangKembalian).
 * 2. Type Alias, Interface, dan Class nanti pada Versi 3a memakai 'PascalCase'.
 * 3. Konstanta bisnis global lazim memakai 'UPPER_SNAKE_CASE' (seperti
 *    BATAS_MIN_DISKON). Catatan Kompromi Aturan 12 vs 4.3:
 *    Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *    npmMahasiswa, kelasMahasiswa, versiProgram) tetap memakai 'camelCase'
 *    agar seragam lintas 9 bahasa dan siap diubah langsung oleh mahasiswa.
 *
 * KLARIFIKASI PARADIGMA & TRANSISI PBO (ATURAN 13):
 * - Sama seperti C++, TypeScript mengizinkan entry point top-level `main()`
 *   berjalan secara prosedural tanpa harus dibungkus ke dalam sebuah class
 *   (berbeda dengan Java atau C#). Di Node.js modern, `main()` dibungkus
 *   `async` dengan `.catch(...)` agar error fatal tertangani secara bersih.
 * - `console.log(...)` di TypeScript/Node.js adalah padanan dari
 *   `cout << ... << endl;` di C++.
 * - Seluruh data (barangString, harga, diskon) saat ini masih berupa VARIABEL
 *   lokal independen; pada Versi 3a nanti akan berevolusi menjadi ATRIBUT di
 *   dalam sebuah objek, dan blok logika di `main()` akan dipecah menjadi FUNGSI
 *   (Versi 2a) lalu METHOD (Versi 3a).
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh dosen ini sengaja dibatasi pada:
 * - 3 produk master (B001, B002, B003) tanpa atribut kemasan, ukuran, & stok.
 * - Keranjang statis 2 slot belanja (Slot 1 & Slot 2).
 * - Diskon tunggal (>= Rp 100.000 mendapat 5%) & 2 opsi metode bayar (Tunai, QRIS).
 * Mahasiswa wajib melengkapi inventaris, menambahkan atribut yang dihilangkan,
 * memperluas slot belanja, membuat diskon bertingkat (10% / 5% / 0%), menambah
 * metode Transfer Bank & Kartu Debit, serta validasi uang bayar kurang.
 */

async function main(): Promise<void> {
    // ====================================================================
    // 0. WATERMARKING IDENTITAS & KONSTANTA BISNIS (ATURAN 12)
    // ====================================================================
    // Variabel template identitas resmi untuk Header & Footer terminal
    // `const` + `: string` mengunci referensi dan tipe data (padanan `const string` di C++).
    const namaPengembang: string = "Rakhmat Dedi G";
    const namaMahasiswa: string = "Budi Santoso";
    const npmMahasiswa: string = "22081010099";
    const kelasMahasiswa: string = "IF-26-PBO";
    const versiProgram: string = "Versi 1c40";

    // Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE sesuai aturan konstanta)
    const BATAS_MIN_DISKON: number = 100000;
    const TARIF_DISKON_5: number = 0.05;
    const BIAYA_ADMIN_TUNAI: number = 0;
    const BIAYA_ADMIN_QRIS: number = 1000;

    // ====================================================================
    // 1. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI HOMOGEN)
    // ====================================================================
    // Matriks Teks: 3 baris produk x 4 kolom atribut dasar
    // Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
    // (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
    const barangString: string[][] = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"]
    ];

    // Matriks Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
    const barangInt: number[][] = [
        [75000],
        [18000],
        [28000]
    ];

    // ====================================================================
    // 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
    // ====================================================================
    // `console.log(...)` setara dengan `cout << ... << endl;` di C++.
    console.log("======================================================================");
    console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR ${versiProgram} (EDISI TYPESCRIPT)`);
    console.log("Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja");
    console.log(`Pengembang / Kasir Resmi : ${namaPengembang}`);
    console.log("======================================================================");
    console.log("[IDENTITAS MAHASISWA]");
    console.log(`Kelas : ${kelasMahasiswa}`);
    console.log(`NPM   : ${npmMahasiswa}`);
    console.log(`Nama  : ${namaMahasiswa}`);
    console.log("======================================================================");

    // ====================================================================
    // 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
    // ====================================================================
    // Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
    // matriks diakses manual via indeks [0], [1], dan [2].
    console.log("\nDAFTAR PRODUK PILIHAN DI ETALASE:");
    console.log(
        `1. [${barangString[0][0]}] ${barangString[0][1]} ` +
        `(${barangString[0][2]}) [${barangString[0][3]}] - Rp ${barangInt[0][0]}`
    );
    console.log(
        `2. [${barangString[1][0]}] ${barangString[1][1]} ` +
        `(${barangString[1][2]}) [${barangString[1][3]}] - Rp ${barangInt[1][0]}`
    );
    console.log(
        `3. [${barangString[2][0]}] ${barangString[2][1]} ` +
        `(${barangString[2][2]}) [${barangString[2][3]}] - Rp ${barangInt[2][0]}`
    );
    console.log("======================================================================");

    // ====================================================================
    // 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
    // ====================================================================
    console.log("\n[MEMULAI PENGISIAN KERANJANG BELANJA]");

    // --- Slot Belanja 1 ---
    const pilihanKode1: string = "B001"; // Simulasi input non-interaktif: Beras Maknyuss
    const qty1: number = 2;              // Membeli 2 item

    let nama1: string = "Barang Tidak Ditemukan";
    let merk1: string = "-";
    let harga1: number = 0;

    // Di TypeScript, gunakan `===` (strict equality) untuk membandingkan teks tanpa koersi tipe.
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
    }

    const subtotal1: number = qty1 * harga1; // 2 * 75000 = 150000

    console.log("--- Slot Belanja 1 Ditambahkan ---");
    console.log(`Item     : [${pilihanKode1}] ${nama1} (${merk1})`);
    console.log(`Harga    : Rp ${harga1}`);
    console.log(`Kuantitas: ${qty1}`);
    console.log(`Subtotal : Rp ${subtotal1}`);

    // --- Slot Belanja 2 ---
    const pilihanKode2: string = "B002"; // Simulasi input non-interaktif: Gula Pasir
    const qty2: number = 3;              // Membeli 3 item

    let nama2: string = "Barang Tidak Ditemukan";
    let merk2: string = "-";
    let harga2: number = 0;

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
    }

    const subtotal2: number = qty2 * harga2; // 3 * 18000 = 54000

    console.log("\n--- Slot Belanja 2 Ditambahkan ---");
    console.log(`Item     : [${pilihanKode2}] ${nama2} (${merk2})`);
    console.log(`Harga    : Rp ${harga2}`);
    console.log(`Kuantitas: ${qty2}`);
    console.log(`Subtotal : Rp ${subtotal2}`);

    // ====================================================================
    // 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
    // ====================================================================
    // Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
    // batas minimum (range >= 100.000), sistem langsung memotong 5%.
    const totalBelanjaKotor: number = subtotal1 + subtotal2; // 150000 + 54000 = 204000
    let persenDiskon: number = 0.0;

    if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
        persenDiskon = TARIF_DISKON_5;
    } else {
        persenDiskon = 0.0;
    }

    // [BARU 1c40 - Aturan 21] Math.round() membulatkan hasil floating-point ke bilangan bulat terdekat (padanan round() di <cmath> C++)
    const nominalDiskon: number = Math.round(totalBelanjaKotor * persenDiskon);
    const totalSetelahDiskon: number = totalBelanjaKotor - nominalDiskon; // 204000 - 10200 = 193800

    // ====================================================================
    // 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (SWITCH-CASE)
    // ====================================================================
    // Mengapa pakai switch-case, bukan if-else? Karena opsi metode bayar
    // berupa pilihan angka pasti/diskrit (1 atau 2), mirip tombol mesin kasir.
    const metodePembayaran: number = 2; // Simulasi pelanggan memilih metode 2 (QRIS)
    let namaMetode: string = "";
    let biayaAdmin: number = 0;

    switch (metodePembayaran) { // [BARU 1c40 - Aturan 21] Percabangan multi-arah berdasarkan nilai diskrit
        case 1:                 // [BARU 1c40 - Aturan 21] Cabang opsi 1: pembayaran tunai bebas biaya layanan
            namaMetode = "Tunai (Cash)";
            biayaAdmin = BIAYA_ADMIN_TUNAI;
            break;              // [BARU 1c40 - Aturan 21] Menghentikan switch agar eksekusi tidak bocor ke case berikutnya
        case 2:
            namaMetode = "QRIS (Dompet Digital)";
            biayaAdmin = BIAYA_ADMIN_QRIS;
            break;
        default:                // [BARU 1c40 - Aturan 21] Penangkap opsi tak dikenal (fallback aman)
            namaMetode = "Metode Tidak Valid";
            biayaAdmin = 0;
            break;
    }

    // ====================================================================
    // 7. KALKULASI TOTAL TAGIHAN AKHIR (GRAND TOTAL) & UANG KEMBALIAN
    // ====================================================================
    const totalTagihanAkhir: number = totalSetelahDiskon + biayaAdmin; // 193800 + 1000 = 194800
    const uangBayar: number = 200000;                                  // Simulasi uang diterima dari pelanggan
    const uangKembalian: number = uangBayar - totalTagihanAkhir;       // 200000 - 194800 = 5200

    // ====================================================================
    // 8. CETAK STRUK BELANJA LENGKAP & FOOTER IDENTITAS (ATURAN 12)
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
    console.log(`TOTAL BELANJA KOTOR       : Rp ${totalBelanjaKotor}`);
    console.log(`POTONGAN DISKON (${Math.round(persenDiskon * 100)}%)      : -Rp ${nominalDiskon}`);
    console.log(`TOTAL SETELAH DISKON      : Rp ${totalSetelahDiskon}`);
    console.log(`METODE PEMBAYARAN         : ${namaMetode}`);
    console.log(`BIAYA LAYANAN / ADMIN     : +Rp ${biayaAdmin}`);
    console.log("----------------------------------------------------------------------");
    console.log(`TOTAL TAGIHAN AKHIR       : Rp ${totalTagihanAkhir}`);
    console.log(`UANG DITERIMA             : Rp ${uangBayar}`);
    console.log(`UANG KEMBALIAN            : Rp ${uangKembalian}`);
    console.log("======================================================================");
    console.log("Terima kasih telah berbelanja di Warung Makmur Jaya!");
    console.log("======================================================================");
    console.log("[VERIFIKASI TUGAS MAHASISWA]");
    console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
    console.log(`NPM                       : ${npmMahasiswa}`);
    console.log(`Kelas                     : ${kelasMahasiswa}`);
    console.log(`Versi Program             : ${versiProgram}`);
    console.log(`Pengembang Baseline       : ${namaPengembang}`);
    console.log("======================================================================");
}

main().catch((err: unknown) => {
    // Penanganan error fatal + set exitCode = 1 (padanan `return 1;` di C++)
    console.error("Terjadi kesalahan fatal saat menjalankan program:", err);
    process.exitCode = 1;
});

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    [Mulai main()]
      ├──> Inisialisasi identitas Aturan 12 & tarif bisnis
      ├──> Inisialisasi matriks 2D `barangString: string[][]` & `barangInt: number[][]`
      ├──> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
      ├──> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
      ├──> [Slot 1] Cocokkan B001 -> qty1=2 x 75000 = subtotal1 (150000)
      ├──> [Slot 2] Cocokkan B002 -> qty2=3 x 18000 = subtotal2 (54000)
      ├──> Akumulasi totalBelanjaKotor = 204000
      ├──> [if-else] Cek >= 100000 -> persenDiskon = 0.05 -> nominalDiskon = 10200
      ├──> totalSetelahDiskon = 193800
      ├──> [switch-case] Metode 2 (QRIS) -> biayaAdmin = 1000
      ├──> totalTagihanAkhir = 194800 -> uangKembalian = 200000 - 194800 = 5200
      ├──> Cetak Struk Belanja & Footer Verifikasi Identitas
      └──> Selesai (atau `.catch()` -> `process.exitCode = 1`) -> [Selesai]

 2. DEEP-DIVE PUSTAKA & KONSEP BARU (ATURAN 21):
    a) `Math.round(...)` vs `round()` + `static_cast<int>()` di C++:
       - Di TypeScript/JavaScript, semua angka (baik bulat maupun desimal)
         disimpan sebagai tipe `number` (64-bit IEEE 754 floating-point).
       - Karena representasi biner angka `0.05` tidak selalu eksak, perkalian
         desimal dapat menyisakan pecahan kecil (misal `10199.9999999998`).
       - `Math.round()` membulatkan ke bilangan bulat terdekat sehingga nominal
         rupiah akurat, tidak seperti `Math.floor()` atau `parseInt()` yang
         memotong pecahan dan berisiko meleset 1 rupiah.
    b) Entry Point Asinkron `main()` & `main().catch(...)`:
       - Pembungkusan `main()` dengan `Promise<void>` dan `main().catch(...)`
         menyiapkan titik masuk tunggal yang aman apabila terjadi error fatal
         (`process.exitCode = 1`).
    c) `switch-case` & `break`:
       - `switch` di TypeScript menggunakan perbandingan ketat (`===`) secara
         internal terhadap nilai setiap `case`. `break;` wajib ditulis di akhir
         setiap cabang agar eksekusi tidak jatuh (*fall-through*) ke `case` di
         bawahnya.

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Output Terminal     : `console.log(...)` setara dengan `cout << ... << endl;`
                            di C++.
    - Tipe Angka          : C++ memisahkan `int` dan `double`, sedangkan
                            TypeScript menyatukan keduanya ke tipe `number`
                            sehingga pembulatan eksplisit via `Math.round()`
                            tetap penting untuk tampilan rupiah.
    - Entry Point `main()`: C++ memakai `int main()` sinkron (`return 0;` /
                            `return 1;`), sedangkan TS Node.js membungkusnya
                            sebagai fungsi asinkron yang mengembalikan
                            `Promise<void>` dan menyetel `process.exitCode = 1`
                            bila terjadi error fatal.

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Lupa menulis `break;` pada `switch-case` sehingga cabang `case 1` ikut
      menjalankan `case 2` dan menimpa `biayaAdmin` menjadi `1000`.
    - Memakai `Math.floor()` atau `Math.trunc()` alih-alih `Math.round()` untuk
      menghitung `nominalDiskon`, yang bisa membuat potongan harga meleset 1
      rupiah akibat ketidakpresisian floating-point.
 ============================================================================
*/
