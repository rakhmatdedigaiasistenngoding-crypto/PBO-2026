/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi JavaScript
 * Bahasa       : JavaScript (Node.js v24 ESM, Tanpa Sintaks TypeScript)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a11:
 * Melanjutkan Versi 2a10 (prosedur dekoratif tanpa parameter), pada
 * Versi 2a11 kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
 * 1. Prosedur Dinamis 'cetakGarisPemisah(karakter = "=", panjang = 65)':
 *    Memanfaatkan default parameters ES6+ agar pemanggil bebas menentukan simbol
 *    dan panjang garis pembatas sesuai kebutuhan tabel.
 * 2. Prosedur Berparameter Data 'tampilkanEtalase(...)':
 *    Blok cetak etalase dipindah keluar dari 'main()' ke prosedur mandiri yang
 *    menerima 4 array paralel (kode, nama, kategori, harga).
 * 3. Prosedur Header & Footer Berparameter Identitas:
 *    'tampilkanHeaderProgram(...)' dan 'tampilkanFooterProgram(...)' menerima
 *    data identitas pengembang, versi, serta watermark biodata mahasiswa.
 * 4. Arsitektur Multi-Session POS & Clean Main:
 *    Entry point 'main()' kini lebih ramping karena etalase didelegasikan ke
 *    prosedur berparameter. Cetak nota struk sengaja tetap di 'main()' sebagai
 *    baseline pembanding sebelum dipecah mahasiswa.
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (ATURAN 13):
 * - Output Terminal : 'console.log()' dan 'process.stdout.write()' adalah
 *   padanan dari 'cout << ... << endl' dan 'cout << ...' (tanpa newline) di C++.
 * - Input Terminal  : Di Node.js, I/O bersifat asynchronous (non-blocking),
 *   sehingga pembacaan baris memakai 'node:readline' dengan 'async/await',
 *   berbeda dengan 'cin >>' di C++ yang bersifat synchronous (blocking).
 * - Tipe Data       : Berbeda dengan C++ yang statis ('int', 'string'),
 *   JavaScript bersifat *dynamically typed* ('const'/'let' tanpa tipe eksplisit).
 * - Array Passing   : Di C++, array mengalami 'array-to-pointer decay' sehingga
 *   wajib mengirim 'int jumlahMaster'. Di JavaScript, array adalah objek cerdas
 *   yang menyimpan properti '.length' secara otomatis.
 * - Paradigma       : Seperti C++, JavaScript membolehkan fungsi prosedural
 *   berdiri langsung di file tanpa pembungkus 'class'.
 *
 * NAMING CONVENTIONS (ATURAN 4.3 - AIRBNB / MDN JAVASCRIPT STYLE):
 * Mengacu pada standar industri JavaScript (Airbnb Style Guide & MDN):
 * 1. Fungsi / Prosedur : 'camelCase' diawali kata kerja (verb),
 *                        contoh: cetakGarisPemisah(), tampilkanEtalase().
 * 2. Variabel Lokal    : 'camelCase' deskriptif, contoh: totalTagihanAkhir.
 * 3. Konstanta Ukuran  : 'UPPER_SNAKE_CASE', contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * 4. Class (Nanti PBO) : 'PascalCase' (akan digunakan saat masuk Seri 3a).
 * 5. Catatan Template Aturan 12: 5 konstanta identitas template (namaPengembang,
 *    namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) tetap memakai
 *    'camelCase' agar seragam di seluruh 9 bahasa pemrograman.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh program dosen ini murni berupa baseline kasir netral:
 * - Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
 *   BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
 *   BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
 * - Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
 *   dan dilengkapi sendiri oleh mahasiswa.
 * ============================================================================
 */

import readline from "node:readline"; // Aturan 21: Modul bawaan Node.js untuk membaca input terminal per baris

// Antarmuka readline di level modul agar bisa ditutup rapi di finally maupun .catch()
const rl = readline.createInterface({
    input: process.stdin,
    terminal: false,
});

// ============================================================================
// DEKLARASI PROSEDUR BERPARAMETER DOSEN (SUBPROGRAM FUNGSI/PROSEDUR)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas dengan simbol dan panjang kustom.
 */
function cetakGarisPemisah(karakter = "=", panjang = 65) {
    // .repeat() adalah padanan loop for pencetak karakter di C++
    console.log(karakter.repeat(panjang));
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
 */
function tampilkanHeaderProgram(
    namaPengembang,
    namaMahasiswa,
    npmMahasiswa,
    kelasMahasiswa,
    versiProgram
) {
    cetakGarisPemisah("=", 75);
    console.log(`             SISTEM KASIR WARUNG MAKMUR JAYA (${versiProgram})`);
    console.log("     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)");
    cetakGarisPemisah("=", 75);
    // Watermark Identitas Template (Aturan 12)
    console.log(`Pengembang : ${namaPengembang}`);
    console.log(`Versi      : ${versiProgram}`);
    console.log(`Kelas      : ${kelasMahasiswa}`);
    console.log(`NPM        : ${npmMahasiswa}`);
    console.log(`Mahasiswa  : ${namaMahasiswa}`);
    console.log("Status     : Baseline Master V2a11 (Prosedural Menuju PBO)");
    cetakGarisPemisah("-", 75);
    console.log();
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak daftar inventaris produk 5 kolom dengan menerima 4 array paralel.
 * Komparasi C++: Tidak perlu parameter 'jumlahMaster' karena 'kode.length'
 * otomatis terbaca oleh array JavaScript.
 */
function tampilkanEtalase(kode, nama, kategori, harga) {
    console.log("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
    // padEnd/padStart adalah padanan left/right + setw() dari <iomanip> di C++
    console.log(
        "No".padEnd(4) +
            "Kode".padEnd(10) +
            "Nama Barang".padEnd(26) +
            "Kategori".padEnd(16) +
            "Harga Satuan".padStart(15)
    );
    cetakGarisPemisah("-", 75);

    for (let i = 0; i < kode.length; i++) {
        console.log(
            String(i + 1).padEnd(4) +
                kode[i].padEnd(10) +
                nama[i].padEnd(26) +
                kategori[i].padEnd(16) +
                "Rp ".padStart(8) +
                String(harga[i]).padEnd(7)
        );
    }

    cetakGarisPemisah("-", 75);
}

/**
 * Prosedur 4: tampilkanFooterProgram
 * Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
 */
function tampilkanFooterProgram(
    namaPengembang,
    namaMahasiswa,
    npmMahasiswa,
    kelasMahasiswa,
    versiProgram
) {
    console.log();
    cetakGarisPemisah("=", 75);
    console.log("                  TERIMA KASIH ATAS KUNJUNGAN ANDA");
    console.log("             Barang yang sudah dibeli tidak dapat ditukar");
    console.log("            kecuali ada perjanjian retur maksimal 1x24 jam");
    console.log("                dengan menyertakan struk transaksi sah.");
    cetakGarisPemisah("=", 75);
    console.log(`Pengembang   : ${namaPengembang} (${versiProgram})`);
    console.log(`Mahasiswa    : ${namaMahasiswa} (NPM: ${npmMahasiswa})`);
    console.log(`Kelas        : ${kelasMahasiswa}`);
    console.log("Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan");
    cetakGarisPemisah("=", 75);
}

/**
 * Fungsi Utilitas Input: bacaAngka
 * Membaca angka bulat secara async dari iterator readline Node.js.
 * Mengembalikan 'null' bila input stream mencapai EOF agar program keluar
 * dengan kode status 1 secara rapi.
 */
async function bacaAngka(lineIterator) {
    while (true) {
        const next = await lineIterator.next(); // Aturan 21: Tunggu baris input berikutnya tanpa memblokir event loop
        if (next.done) {
            return null;
        }

        const bersih = next.value.trim();
        if (bersih.length === 0) {
            // Lewati baris kosong agar selaras dengan perilaku 'cin >>' di C++
            continue;
        }

        // Validasi ketat seluruh string harus angka bulat (cegah parseInt("12abc") lolos)
        if (/^[+-]?\d+$/.test(bersih)) {
            const angka = Number(bersih);
            if (Number.isSafeInteger(angka)) {
                return angka;
            }
        }

        process.stdout.write(
            "[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : "
        );
    }
}

// ============================================================================
// FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
// ============================================================================
async function main() {
    const lineIterator = rl[Symbol.asyncIterator]();

    try {
        // ====================================================================
        // 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
        // ====================================================================
        const namaPengembang = "Rakhmat Dedi G";
        const namaMahasiswa = "Budi Santoso";
        const npmMahasiswa = "22081010099";
        const kelasMahasiswa = "IF-26-PBO";
        const versiProgram = "Versi 2a11";

        // Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
        // 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
        // 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
        // 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
        // 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
        // *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
        const JUMLAH_MASTER = 4;

        const kodeBarang = ["BRG08", "BRG01", "BRG18", "BRG15"];
        const namaBarang = [
            "Susu Kental Manis",
            "Beras Ramos 5kg",
            "Garam Dapur Beryodium",
            "Pewangi Pakaian Segar",
        ];
        const kategoriBarang = [
            "Minuman",
            "Sembako",
            "Bumbu Dapur",
            "Perlengkapan",
        ];
        const hargaBarang = [12500, 75000, 4000, 16000];

        // Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
        const namaKasir = namaPengembang;
        const waktuTransaksi = "2026-11-09 10:30:00";

        // Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
        let totalPelangganShift = 0;
        let totalOmsetShift = 0;

        // Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
        tampilkanHeaderProgram(
            namaPengembang,
            namaMahasiswa,
            npmMahasiswa,
            kelasMahasiswa,
            versiProgram
        );

        // ====================================================================
        // 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
        // ====================================================================
        let lanjutSesi = 0;

        do {
            // Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
            const MAX_KERANJANG = 10;
            const keranjangIndexBarang = new Array(MAX_KERANJANG).fill(0);
            const keranjangQty = new Array(MAX_KERANJANG).fill(0);
            const keranjangSubtotal = new Array(MAX_KERANJANG).fill(0);
            let jumlahItemKeranjang = 0;

            console.log(
                `>>> MEMULAI TRANSAKSI PELANGGAN KE-${totalPelangganShift + 1} <<<`
            );
            console.log(`Waktu Sistem : ${waktuTransaksi}`);
            cetakGarisPemisah("-", 75);

            // Panggil Prosedur Berparameter: kirim 4 array paralel ke tampilkanEtalase()
            tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang);

            // Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
            let lanjutBelanja = 1;
            while (lanjutBelanja === 1) {
                if (jumlahItemKeranjang >= MAX_KERANJANG) {
                    console.log(
                        `[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal ${MAX_KERANJANG} item)!`
                    );
                    break;
                }

                process.stdout.write(`\nPilih Nomor Barang (1 - ${JUMLAH_MASTER}) : `);
                let nomorPilihan = await bacaAngka(lineIterator);
                if (nomorPilihan === null) {
                    process.exitCode = 1;
                    return;
                }

                // Menu Guarding: tolak pilihan di luar 1..JUMLAH_MASTER
                while (nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                    process.stdout.write(
                        `[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai ${JUMLAH_MASTER} : `
                    );
                    nomorPilihan = await bacaAngka(lineIterator);
                    if (nomorPilihan === null) {
                        process.exitCode = 1;
                        return;
                    }
                }

                const indexDipilih = nomorPilihan - 1;
                process.stdout.write("Masukkan Jumlah Kuantitas Beli : ");
                let qtyBeli = await bacaAngka(lineIterator);
                if (qtyBeli === null) {
                    process.exitCode = 1;
                    return;
                }

                // Validasi Kuantitas Positif (>= 1)
                while (qtyBeli <= 0) {
                    process.stdout.write(
                        "[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : "
                    );
                    qtyBeli = await bacaAngka(lineIterator);
                    if (qtyBeli === null) {
                        process.exitCode = 1;
                        return;
                    }
                }

                // Simpan entri ke array keranjang
                const subtotalItem = hargaBarang[indexDipilih] * qtyBeli;
                keranjangIndexBarang[jumlahItemKeranjang] = indexDipilih;
                keranjangQty[jumlahItemKeranjang] = qtyBeli;
                keranjangSubtotal[jumlahItemKeranjang] = subtotalItem;
                jumlahItemKeranjang++;

                console.log(
                    `-> Berhasil ditambahkan: ${namaBarang[indexDipilih]} (${qtyBeli} unit) = Rp ${subtotalItem}`
                );

                // Konfirmasi tambah item lagi
                process.stdout.write(
                    "Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : "
                );
                lanjutBelanja = await bacaAngka(lineIterator);
                if (lanjutBelanja === null) {
                    process.exitCode = 1;
                    return;
                }

                while (lanjutBelanja !== 1 && lanjutBelanja !== 0) {
                    process.stdout.write(
                        "[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : "
                    );
                    lanjutBelanja = await bacaAngka(lineIterator);
                    if (lanjutBelanja === null) {
                        process.exitCode = 1;
                        return;
                    }
                }
            }

            // Kalkulasi Total Belanja & Ringkasan Pembayaran
            let totalBelanjaKotor = 0;
            for (let i = 0; i < jumlahItemKeranjang; i++) {
                totalBelanjaKotor += keranjangSubtotal[i];
            }

            // Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
            const diskonBelanja = 0;
            const totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

            console.log();
            cetakGarisPemisah("=", 75);
            console.log("RINGKASAN PEMBAYARAN KONSUMEN");
            cetakGarisPemisah("-", 75);
            console.log(`${"Total Belanja Kotor".padEnd(28)}: Rp ${totalBelanjaKotor}`);
            console.log(`${"Diskon Belanja".padEnd(28)}: Rp ${diskonBelanja}`);
            console.log(`${"Total Tagihan Akhir".padEnd(28)}: Rp ${totalTagihanAkhir}`);
            cetakGarisPemisah("-", 75);

            // Pembayaran Tunai & Validasi Underpayment
            process.stdout.write("Masukkan Uang Pembayaran Tunai : Rp ");
            let uangBayar = await bacaAngka(lineIterator);
            if (uangBayar === null) {
                process.exitCode = 1;
                return;
            }

            while (uangBayar < totalTagihanAkhir) {
                const selisihKurang = totalTagihanAkhir - uangBayar;
                console.log(
                    `[Peringatan]: Uang pembayaran kurang sebesar Rp ${selisihKurang}!`
                );
                process.stdout.write("Masukkan kembali uang tunai yang mencukupi : Rp ");
                uangBayar = await bacaAngka(lineIterator);
                if (uangBayar === null) {
                    process.exitCode = 1;
                    return;
                }
            }

            const uangKembalian = uangBayar - totalTagihanAkhir;
            console.log(`Uang Kembalian Konsumen          : Rp ${uangKembalian}\n`);

            // Cetak Nota Struk Belanja (baseline masih di main sebagai pembanding)
            cetakGarisPemisah("=", 75);
            console.log("                           WARUNG MAKMUR JAYA");
            console.log("                      NOTA RESMI PENJUALAN RITEL");
            console.log(`Waktu Transaksi : ${waktuTransaksi}`);
            console.log(`Kasir Bertugas  : ${namaKasir}`);
            cetakGarisPemisah("-", 75);
            console.log(
                "No".padEnd(4) +
                    "Nama Barang".padEnd(26) +
                    "Qty".padEnd(8) +
                    "Harga".padStart(14) +
                    "Subtotal".padStart(18)
            );
            cetakGarisPemisah("-", 75);

            for (let i = 0; i < jumlahItemKeranjang; i++) {
                const idx = keranjangIndexBarang[i];
                console.log(
                    String(i + 1).padEnd(4) +
                        namaBarang[idx].padEnd(26) +
                        String(keranjangQty[i]).padEnd(8) +
                        "Rp ".padStart(7) +
                        String(hargaBarang[idx]).padEnd(7) +
                        "Rp ".padStart(7) +
                        String(keranjangSubtotal[i]).padEnd(11)
                );
            }
            cetakGarisPemisah("-", 75);
            console.log(`${"Total Tagihan Akhir".padEnd(38)}: Rp ${totalTagihanAkhir}`);
            console.log(`${"Uang Pembayaran Tunai".padEnd(38)}: Rp ${uangBayar}`);
            console.log(`${"Uang Kembalian".padEnd(38)}: Rp ${uangKembalian}`);
            cetakGarisPemisah("=", 75);
            console.log();

            // Akumulasi Statistik Shift Kasir
            totalPelangganShift++;
            totalOmsetShift += totalTagihanAkhir;

            // Konfirmasi Pelanggan Berikutnya
            process.stdout.write(
                "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : "
            );
            lanjutSesi = await bacaAngka(lineIterator);
            if (lanjutSesi === null) {
                process.exitCode = 1;
                return;
            }

            while (lanjutSesi !== 1 && lanjutSesi !== 0) {
                process.stdout.write(
                    "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : "
                );
                lanjutSesi = await bacaAngka(lineIterator);
                if (lanjutSesi === null) {
                    process.exitCode = 1;
                    return;
                }
            }
            console.log();
        } while (lanjutSesi === 1);

        // ====================================================================
        // 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
        // ====================================================================
        cetakGarisPemisah("=", 75);
        console.log("                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
        console.log("                            WARUNG MAKMUR JAYA");
        console.log(`                       Penanggung Jawab : ${namaKasir}`);
        console.log(`                       Waktu Penutupan  : ${waktuTransaksi}`);
        cetakGarisPemisah("=", 75);
        console.log(
            `${"Jumlah Pelanggan Dilayani".padEnd(28)}: ${totalPelangganShift} Transaksi`
        );
        console.log(`${"Total Omset Penjualan".padEnd(28)}: Rp ${totalOmsetShift}`);
        console.log(
            `${"Status Operasional Kasir".padEnd(28)}: SHIFT SELESAI (KASIR RESMI DITUTUP)`
        );
        cetakGarisPemisah("=", 75);

        // Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
        tampilkanFooterProgram(
            namaPengembang,
            namaMahasiswa,
            npmMahasiswa,
            kelasMahasiswa,
            versiProgram
        );
    } finally {
        // Pastikan resource readline selalu ditutup agar Node tidak menggantung
        rl.close();
    }
}

main().catch((err) => {
    console.error("Terjadi kesalahan fatal saat menjalankan kasir:", err);
    rl.close();
    process.exitCode = 1;
});

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai main()]
 *      -> [Inisialisasi Identitas Aturan 12 & 4 Array Paralel Master]
 *      -> [Panggil tampilkanHeaderProgram(...)]
 *      -> [do { Reset Buffer Keranjang -> Panggil tampilkanEtalase(...)
 *               -> Loop Input Item & Menu Guarding (await bacaAngka)
 *               -> Kalkulasi Total -> Validasi Pembayaran Tunai
 *               -> Cetak Nota Struk -> Akumulasi Shift -> Cek lanjutSesi === 1 }]
 *      -> [Cetak Laporan Rekapitulasi Shift Harian]
 *      -> [Panggil tampilkanFooterProgram(...)]
 *      -> [finally: rl.close()]
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & MEKANISME RUNTIME JAVASCRIPT / NODE.JS (ATURAN 21):
 *    - 'node:readline' & AsyncIterator : Node.js berjalan di atas event loop
 *      single-threaded non-blocking. Membaca stdin menggunakan
 *      'rl[Symbol.asyncIterator]()' + 'await lineIterator.next()' menghentikan
 *      fungsi 'main()' secara logis sementara menunggu input user tanpa
 *      membekukan event loop.
 *    - Penanganan Error & Resource Cleanup ('try...finally' + '.catch') :
 *      Stream 'readline' menahan handle stdin tetap aktif di Node.js. Jika tidak
 *      ditutup via 'rl.close()', proses Node tidak akan selesai (hang).
 *      Kombinasi 'finally' dan 'main().catch(...)' menjamin 'rl.close()' selalu
 *      terpanggil baik saat selesai normal, EOF, maupun ketika terjadi error.
 *    - Dynamic Typing & Validasi Ketat : Berbeda dengan C++ ('int target')
 *      atau TypeScript yang mengecek tipe secara statis, JavaScript baru
 *      mengecek isi data saat runtime. Karena itu, regex '/^[+-]?\d+$/' +
 *      'Number.isSafeInteger()' wajib dipakai agar input non-numerik tertolak.
 *    - Template Literal (`...${variabel}`) & '.padEnd()/.padStart()' :
 *      Menggantikan manipulator 'setw()' dan 'left/right' dari '<iomanip>' C++
 *      dengan fitur bawaan string ECMAScript modern.
 *
 * 3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
 *    - Saat ini 4 atribut barang masih dipisah menjadi 4 array paralel
 *      (kodeBarang, namaBarang, kategoriBarang, hargaBarang) dan dilewatkan
 *      satu per satu ke 'tampilkanEtalase()'.
 *    - Pada seri PBO 3a nanti, atribut barang akan digabung ke dalam blueprint
 *      cetakan objek sehingga data dan perilaku produk menyatu dalam objek.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai 'parseInt("12abc", 10)' tanpa regex: 'parseInt' di JS akan
 *      mengembalikan angka 12 dan mengabaikan huruf di belakangnya! Gunakan regex
 *      '/^[+-]?\d+$/' agar input campuran huruf dan angka ditolak dengan benar.
 *    - Lupa menulis 'await' saat memanggil fungsi async 'bacaAngka()': hasilnya
 *      bukan angka, melainkan objek 'Promise' yang membuat validasi loop kacau!
 *    - Lupa memanggil 'rl.close()' di blok finally/catch sehingga proses Node
 *      menggantung dan tidak mau kembali ke terminal setelah selesai.
 * ============================================================================
 */
