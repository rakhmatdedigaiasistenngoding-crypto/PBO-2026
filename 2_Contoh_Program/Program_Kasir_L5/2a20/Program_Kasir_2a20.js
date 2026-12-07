/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi JavaScript
 * Bahasa       : JavaScript (Node.js v24 - Web Fullstack & Server Runtime)
 * Target UI    : React (Web POS) / React Native (Mobile) / Electron (Desktop POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
 * dengan memperkenalkan FUNGSI BERPENILAI KEMBALI (Function with Return Value) serta
 * pembangkit jejak waktu sistem secara mandiri:
 * 1. Pemisahan Prosedur (tanpa return) vs Fungsi Berpenilai Kembali (return value):
 *    - Prosedur dipakai untuk aksi tampilan/efek samping ke terminal seperti
 *      tampilkanHeaderProgram(), cetakGarisPemisah(), tampilkanEtalase(),
 *      cetakLaporanRekapitulasi(), dan tampilkanFooterProgram().
 *    - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
 *      a. hitungSubtotal(harga, kuantitas) -> number
 *      b. hitungKembalian(totalTagihan, uangBayar) -> number
 *      c. dapatkanWaktuSistem() -> string (format Indonesia: dd-mm-yyyy HH:mm:ss)
 * 2. Clean Main Orchestrator:
 *    Titik masuk main() tidak lagi menghitung perkalian/pengurangan moneter secara mentah,
 *    melainkan memanggil fungsi modular dan mengorkestrasi sesi kasir multi-pelanggan.
 * 3. Jembatan Perbandingan Sintaks JavaScript vs C++ (Aturan 13):
 *    - Di C++, output terminal memakai `cout << ... << endl;` dan variabel dideklarasikan
 *      dengan tipe eksplisit (`int`, `string`). Di JavaScript (dynamically typed), kita
 *      memakai `const` / `let` serta `console.log(...)` / `process.stdout.write(...)`.
 *    - Di C++, array statis mengalami pointer decay sehingga ukuran wajib dikirim. Di
 *      JavaScript, array adalah objek dinamis dengan properti `.length`.
 *    - Sama seperti C++ (berbeda dengan Java/C#), JavaScript mengizinkan penulisan fungsi
 *      top-level secara prosedural tanpa pembungkus class. Pada tahap ini kita BELUM
 *      menerapkan OOP/Class; variabel di sini kelak menjadi Atribut/Field dan subprogram
 *      kelak menjadi Method saat masuk Seri 3a.
 *
 * STANDAR PENAMAAN INTERNASIONAL (AIRBNB / MDN JAVASCRIPT STYLE GUIDE - NAMING CONVENTIONS):
 * 1. Fungsi & Prosedur : camelCase diawali kata kerja (verb), contoh: hitungSubtotal().
 * 2. Variabel & Parameter : camelCase deskriptif, contoh: totalTagihan, uangBayar.
 * 3. Konstanta Top-Level / Tetap : UPPER_SNAKE_CASE, contoh: JUMLAH_MASTER, MAX_KERANJANG.
 * 4. Class / Konstruktor (untuk Seri 3a+) : PascalCase, contoh: Date, Error.
 * 5. Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs 4.3):
 *    Variabel konstanta identitas Aturan 12 (namaPengembang, namaMahasiswa,
 *    npmMahasiswa, kelasMahasiswa, versiProgram) sengaja memakai gaya camelCase
 *    (bukan UPPER_SNAKE_CASE) agar konsisten dengan kontrak template identitas
 *    lintas bahasa dan mudah dikenali mahasiswa saat mengisi biodata.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
 *   BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
 *   BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
 * - Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
 *   dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
 * - Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
 *   prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
 * ============================================================================
 */

const readline = require("node:readline"); // Modul built-in Node.js untuk aliran input terminal

// ============================================================================
// UTILITAS INPUT ASINKRON TERMINAL (NODE.JS READLINE + ASYNC ITERATOR)
// ============================================================================

const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false,
});

// AsyncIterator menjaga pembacaan baris tetap terurut meski stdin berasal dari pipe otomatis
const inputIterator = rl[Symbol.asyncIterator]();

/**
 * Menampilkan prompt tanpa baris baru lalu menunggu 1 baris masukan pengguna.
 * Melempar Error jika stdin terputus mendadak (EOF) agar ditangani main().catch(...).
 */
async function inputPrompt(pertanyaan) {
    process.stdout.write(pertanyaan); // Padanan `cout << pertanyaan` tanpa endl di C++
    const hasil = await inputIterator.next();
    if (hasil.done || hasil.value === undefined) {
        throw new Error("Aliran input (stdin) terputus secara tidak terduga.");
    }
    return hasil.value.trim();
}

// ============================================================================
// DEKLARASI PROSEDUR MODULAR (EFEK SAMPING TAMPILAN / TANPA RETURN VALUE)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas antarmuka secara dinamis agar kode tetap ringkas (DRY).
 */
function cetakGarisPemisah(karakter = "=", panjang = 75) {
    console.log(karakter.repeat(panjang));
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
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
    console.log("    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem");
    cetakGarisPemisah("=", 75);
    console.log(`Pengembang : ${namaPengembang}`);
    console.log(`Kelas      : ${kelasMahasiswa}`);
    console.log(`NPM        : ${npmMahasiswa}`);
    console.log(`Nama       : ${namaMahasiswa}`);
    console.log(`Status     : Baseline Dosen ${versiProgram} (Prosedural Modular)`);
    cetakGarisPemisah("-", 75);
    console.log();
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
 * Menggunakan .padEnd() dan .padStart() sebagai padanan setw()/left/right di C++.
 */
function tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster) {
    console.log("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
    console.log(
        "No".padEnd(4) +
        "Kode".padEnd(10) +
        "Nama Barang".padEnd(26) +
        "Kategori".padEnd(16) +
        "Harga Satuan".padStart(14)
    );
    cetakGarisPemisah("-", 75);

    for (let i = 0; i < jumlahMaster; i++) {
        console.log(
            String(i + 1).padEnd(4) +
            kode[i].padEnd(10) +
            nama[i].padEnd(26) +
            kategori[i].padEnd(16) +
            "Rp ".padStart(6) +
            String(harga[i]).padStart(8)
        );
    }
    cetakGarisPemisah("-", 75);
}

/**
 * Prosedur 4: cetakLaporanRekapitulasi
 * Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
 */
function cetakLaporanRekapitulasi(
    namaPengembang,
    waktuPenutupan,
    totalPelangganShift,
    totalOmsetShift
) {
    cetakGarisPemisah("=", 75);
    console.log("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
    console.log("                         WARUNG MAKMUR JAYA");
    cetakGarisPemisah("-", 75);
    console.log(`${"Penanggung Jawab Kasir".padEnd(28)}: ${namaPengembang}`);
    console.log(`${"Waktu Penutupan Shift".padEnd(28)}: ${waktuPenutupan}`);
    console.log(`${"Jumlah Pelanggan Dilayani".padEnd(28)}: ${totalPelangganShift} Transaksi`);
    console.log(`${"Total Omset Penjualan".padEnd(28)}: Rp ${totalOmsetShift}`);
    console.log(`${"Status Operasional Kasir".padEnd(28)}: SHIFT SELESAI (KASIR RESMI DITUTUP)`);
    cetakGarisPemisah("=", 75);
}

/**
 * Prosedur 5: tampilkanFooterProgram
 * Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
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
    console.log("               TERIMA KASIH ATAS KUNJUNGAN ANDA");
    console.log("          Barang yang sudah dibeli dapat ditukar dalam");
    console.log("             waktu maksimal 1x24 jam dengan struk sah.");
    cetakGarisPemisah("-", 75);
    console.log(`Pengembang : ${namaPengembang}`);
    console.log(`Kelas      : ${kelasMahasiswa}`);
    console.log(`NPM        : ${npmMahasiswa}`);
    console.log(`Nama       : ${namaMahasiswa}`);
    console.log(`Versi      : ${versiProgram} (Sesi Kasir Berakhir Aman)`);
    cetakGarisPemisah("=", 75);
}

// ============================================================================
// DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal (Pure Function)
 * Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
 */
function hitungSubtotal(harga, kuantitas) {
    return harga * kuantitas;
}

/**
 * Fungsi 2: hitungKembalian (Pure Function)
 * Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
 */
function hitungKembalian(totalTagihan, uangBayar) {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Membaca jam sistem komputer via new Date() dan memformatnya ke pola Indonesia:
 * dd-mm-yyyy HH:mm:ss. Ingat: getMonth() di JavaScript dimulai dari 0 (Jan = 0).
 */
function dapatkanWaktuSistem() {
    const sekarang = new Date();
    const tanggal = String(sekarang.getDate()).padStart(2, "0");
    const bulan = String(sekarang.getMonth() + 1).padStart(2, "0");
    const tahun = String(sekarang.getFullYear()).padStart(4, "0");
    const jam = String(sekarang.getHours()).padStart(2, "0");
    const menit = String(sekarang.getMinutes()).padStart(2, "0");
    const detik = String(sekarang.getSeconds()).padStart(2, "0");
    return `${tanggal}-${bulan}-${tahun} ${jam}:${menit}:${detik}`;
}

// ============================================================================
// FUNGSI UTAMA (MAIN ORCHESTRATOR)
// ============================================================================

async function main() {
    // --------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
    // --------------------------------------------------------------------
    const namaPengembang = "Rakhmat Dedi G";
    const namaMahasiswa  = "Budi Santoso";
    const npmMahasiswa   = "22081010099";
    const kelasMahasiswa = "IF-26-PBO";
    const versiProgram   = "Versi 2a20";

    // --------------------------------------------------------------------
    // 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
    // --------------------------------------------------------------------
    // Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
    // 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
    // 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
    // 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
    // 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
    const JUMLAH_MASTER = 4;

    const kodeBarang     = ["BRG03", "BRG14", "BRG07", "BRG20"];
    const namaBarang     = [
        "Minyak Goreng Sawit",
        "Deterjen Bubuk Bersih",
        "Teh Celup Melati",
        "Air Mineral Galon",
    ];
    const kategoriBarang = ["Sembako", "Perlengkapan", "Minuman", "Minuman"];
    const hargaBarang    = [35000, 19500, 8000, 20000];

    // Akumulator rekapitulasi shift kasir lintas sesi
    let totalPelangganShift = 0;
    let totalOmsetShift = 0;
    let lanjutSesi = 0;

    // Tampilkan Header pembuka program beserta identitas Aturan 12
    tampilkanHeaderProgram(
        namaPengembang,
        namaMahasiswa,
        npmMahasiswa,
        kelasMahasiswa,
        versiProgram
    );

    // --------------------------------------------------------------------
    // 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // --------------------------------------------------------------------
    do {
        // Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
        const MAX_KERANJANG = 20;
        const keranjangIndexBarang = [];
        const keranjangQty = [];
        const keranjangSubtotal = [];
        let jumlahItemKeranjang = 0;

        const waktuTransaksi = dapatkanWaktuSistem();

        console.log(`>>> MEMULAI TRANSAKSI PELANGGAN KE-${totalPelangganShift + 1} <<<`);
        console.log(`Waktu Sistem : ${waktuTransaksi}`);
        cetakGarisPemisah("-", 75);

        tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

        // Pengisian keranjang dinamis ('while' loop)
        let lanjutBelanja = 1;
        while (lanjutBelanja === 1) {
            if (jumlahItemKeranjang >= MAX_KERANJANG) {
                console.log(
                    `[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal ${MAX_KERANJANG} item)!`
                );
                break;
            }

            let nomorPilihan = Number.parseInt(
                await inputPrompt(`\nPilih Nomor Barang (1 - ${JUMLAH_MASTER}) : `),
                10
            );

            // Menu Guarding: Pastikan nomor barang valid dalam rentang 1..JUMLAH_MASTER
            while (Number.isNaN(nomorPilihan) || nomorPilihan < 1 || nomorPilihan > JUMLAH_MASTER) {
                nomorPilihan = Number.parseInt(
                    await inputPrompt(
                        `[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai ${JUMLAH_MASTER} : `
                    ),
                    10
                );
            }

            const indexDipilih = nomorPilihan - 1;
            let qtyBeli = Number.parseInt(
                await inputPrompt("Masukkan Jumlah Kuantitas Beli : "),
                10
            );

            // Menu Guarding: Pastikan kuantitas minimal 1 unit
            while (Number.isNaN(qtyBeli) || qtyBeli <= 0) {
                qtyBeli = Number.parseInt(
                    await inputPrompt(
                        "[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : "
                    ),
                    10
                );
            }

            // Delegasikan perhitungan subtotal ke fungsi hitungSubtotal() (bukan rumus terbuka)
            const subtotalItem = hitungSubtotal(hargaBarang[indexDipilih], qtyBeli);

            keranjangIndexBarang.push(indexDipilih);
            keranjangQty.push(qtyBeli);
            keranjangSubtotal.push(subtotalItem);
            jumlahItemKeranjang++;

            console.log(
                `>> Item berhasil ditambahkan: ${namaBarang[indexDipilih]} ` +
                `(${qtyBeli} x Rp ${hargaBarang[indexDipilih]}) = Rp ${subtotalItem}`
            );

            lanjutBelanja = Number.parseInt(
                await inputPrompt("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : "),
                10
            );

            while (lanjutBelanja !== 1 && lanjutBelanja !== 0) {
                lanjutBelanja = Number.parseInt(
                    await inputPrompt(
                        "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : "
                    ),
                    10
                );
            }
        }

        // Hitung total kotor dari akumulasi keranjang
        let totalBelanjaKotor = 0;
        for (let i = 0; i < jumlahItemKeranjang; i++) {
            totalBelanjaKotor += keranjangSubtotal[i];
        }

        // Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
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

        // Pembayaran tunai & validasi uang kurang via 'while' loop
        let uangBayar = Number.parseInt(
            await inputPrompt("Masukkan Uang Pembayaran Tunai : Rp "),
            10
        );

        while (Number.isNaN(uangBayar) || uangBayar < totalTagihanAkhir) {
            const bayarSementara = Number.isNaN(uangBayar) ? 0 : uangBayar;
            const selisihKurang = totalTagihanAkhir - bayarSementara;
            console.log(`[Peringatan]: Uang pembayaran kurang sebesar Rp ${selisihKurang}!`);
            uangBayar = Number.parseInt(
                await inputPrompt("Masukkan kembali uang tunai yang mencukupi : Rp "),
                10
            );
        }

        // Delegasikan perhitungan kembalian ke fungsi hitungKembalian()
        const uangKembalian = hitungKembalian(totalTagihanAkhir, uangBayar);
        console.log(`Uang Kembalian Konsumen          : Rp ${uangKembalian}`);
        console.log();

        // Cetak nota struk belanja sesi ini
        cetakGarisPemisah("=", 75);
        console.log("                      WARUNG MAKMUR JAYA");
        console.log("                 NOTA RESMI PENJUALAN RITEL");
        console.log(`Waktu Transaksi : ${waktuTransaksi}`);
        console.log(`Kasir Bertugas  : ${namaMahasiswa} (${npmMahasiswa})`);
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
                "Rp ".padStart(6) +
                String(hargaBarang[idx]).padStart(8) +
                "Rp ".padStart(7) +
                String(keranjangSubtotal[i]).padStart(11)
            );
        }
        cetakGarisPemisah("-", 75);
        console.log(`${"Total Tagihan Akhir".padEnd(38)}: Rp ${totalTagihanAkhir}`);
        console.log(`${"Uang Pembayaran Tunai".padEnd(38)}: Rp ${uangBayar}`);
        console.log(`${"Uang Kembalian".padEnd(38)}: Rp ${uangKembalian}`);
        cetakGarisPemisah("=", 75);
        console.log();

        // Akumulasi statistik shift kasir
        totalPelangganShift++;
        totalOmsetShift += totalTagihanAkhir;

        lanjutSesi = Number.parseInt(
            await inputPrompt("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : "),
            10
        );

        while (lanjutSesi !== 1 && lanjutSesi !== 0) {
            lanjutSesi = Number.parseInt(
                await inputPrompt(
                    "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : "
                ),
                10
            );
        }
        console.log();
    } while (lanjutSesi === 1);

    // --------------------------------------------------------------------
    // 4. PENUTUPAN SHIFT & FOOTER PROGRAM
    // --------------------------------------------------------------------
    cetakLaporanRekapitulasi(
        namaPengembang,
        dapatkanWaktuSistem(),
        totalPelangganShift,
        totalOmsetShift
    );
    tampilkanFooterProgram(
        namaPengembang,
        namaMahasiswa,
        npmMahasiswa,
        kelasMahasiswa,
        versiProgram
    );

    rl.close();
}

// Jalankan orkestrator utama dan pastikan readline selalu tertutup rapi bila terjadi error fatal
main().catch((error) => {
    const pesan = error instanceof Error ? error.message : String(error);
    console.error(`\n[Error Fatal]: ${pesan}`);
    rl.close();
    process.exitCode = 1;
});

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
 *    [Mulai]
 *      -> tampilkanHeaderProgram(...)
 *      -> do {
 *           reset keranjang sesi lokal -> dapatkanWaktuSistem() -> tampilkanEtalase(...)
 *           -> while (lanjutBelanja === 1) { input + menu guarding -> hitungSubtotal(...) }
 *           -> hitung total kotor & validasi bayar tunai -> hitungKembalian(...)
 *           -> cetak nota belanja -> akumulasi totalPelangganShift & totalOmsetShift
 *         } while (lanjutSesi === 1)
 *      -> cetakLaporanRekapitulasi(...)
 *      -> tampilkanFooterProgram(...)
 *      -> rl.close()
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    a. Objek `Date` & `String.prototype.padStart()` / `padEnd()`:
 *       - Di JavaScript, `new Date()` membaca jam lokal runtime V8/Node.js.
 *         Sama seperti `struct tm` pada `<ctime>` di C++, `getMonth()` berbasis 0
 *         (Januari = 0 sehingga wajib `+ 1`), sedangkan `getFullYear()` sudah 4 digit penuh.
 *       - `.padStart()` dan `.padEnd()` menggantikan manipulator `setw()`, `left`, `right`,
 *         dan `setfill()` di C++ secara imutabel (mengembalikan string baru tanpa merusak
 *         status global stream output).
 *    b. `async` / `await` pada `main()` + `node:readline`:
 *       - Karena Node.js bekerja secara non-blocking (Event Loop), pembacaan input keyboard
 *         tidak bisa memblokir thread seperti `cin >>` di C++. Pola `rl[Symbol.asyncIterator]()`
 *         membungkus pembacaan baris agar berurutan bersih, sedangkan `main().catch(...)`
 *         menjamin handle `rl` ditutup agar proses Node tidak menggantung saat error fatal.
 *
 * 3. PROSEDUR (TANPA RETURN) VS FUNGSI BERPENILAI KEMBALI (RETURN VALUE):
 *    - Prosedur melakukan aksi/efek samping ke terminal (cetak header, etalase,
 *      rekapitulasi, footer) dan menghasilkan nilai `undefined` bila dipanggil.
 *    - Fungsi berpenilai kembali memproses input lalu mengembalikan hasil via `return`.
 *      Karena murni (pure function), hitungSubtotal() dan hitungKembalian() mudah diuji
 *      secara terisolasi tanpa menjalankan seluruh alur menu kasir.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menambahkan `+ 1` pada `sekarang.getMonth()` sehingga bulan tampil mundur satu bulan.
 *    - Memakai `==` alih-alih `===`, yang bisa memicu konversi tipe diam-diam (misal `"" == 0`
 *      bernilai `true`, sehingga input kosong dianggap menekan `0` untuk menutup kasir!).
 *    - Lupa menutup `rl.close()` di jalur normal maupun `.catch(...)`, yang membuat program
 *      Node.js tetap hidup (hang) setelah seluruh transaksi selesai.
 * ============================================================================
 */
