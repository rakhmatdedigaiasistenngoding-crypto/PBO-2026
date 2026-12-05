/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21 (JAVASCRIPT / NODE.JS)
 * ============================================================================
 * Deskripsi Program:
 * Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
 * Persistence Architecture) berbasis Paradigma Prosedural Modular + Array
 * Paralel (BELUM menggunakan Class OOP).
 *
 * Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
 * 1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
 *    Selain meng-append log transaksi ke 'riwayat_transaksi.csv', setiap sesi
 *    transaksi yang lunas kini otomatis mengekspor nota resmi individual ke
 *    berkas teks terformat 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
 * 2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
 *    Memanfaatkan String.prototype.padStart(3, '0') agar nomor transaksi
 *    (TRX261117-001, dst.) rapi dan terisolasi tanpa efek samping global.
 * 3. Mode Penulisan Truncate & LF Konsisten (fs.writeFileSync):
 *    Memastikan berkas struk baru selalu ditulis ulang secara bersih (overwrite)
 *    dengan encoding UTF-8 tanpa BOM dan akhiran baris '\n' (LF) murni.
 * 4. Missing Code Method (Aturan 9):
 *    Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
 *    (BRG08, BRG17, BRG01, BRG20) tanpa atribut satuan.
 * 5. Arsitektur Clean Main (<= 35 baris non-komentar):
 *    Orkestrator main() tetap ringkas serta dilengkapi penutupan aman rl saat galat.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding):
 * - Di C++, output terminal memakai `cout <<`, sedangkan di JavaScript/Node.js
 *   memakai `console.log()` (otomatis baris baru) atau `process.stdout.write()`.
 * - Di C++, zero-padding nomor transaksi memakai `std::ostringstream` dengan
 *   `std::setfill('0')` dan `std::setw(3)`. Di JavaScript, cukup memakai
 *   `String(noTransaksi).padStart(3, '0')` tanpa risiko manipulator bocor.
 * - Di C++, penulisan nota memakai `std::ofstream` dengan flag
 *   `std::ios::out | std::ios::trunc | std::ios::binary`. Di Node.js, padanannya
 *   adalah `fs.writeFileSync(namaBerkas, konten, 'utf8')`.
 * - Berbeda dari C++ yang bertipe statis (int/string), JavaScript bertipe
 *   dinamis (dynamic typing) menggunakan `const` dan `let` tanpa deklarasi tipe.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions - MDN & Airbnb JS):
 * - File Name : Program_Kasir_2b21.js (mengikuti penamaan modul kasus)
 * - Functions : camelCase (contoh: eksporStrukKeBerkas, buatNamaBerkasStruk)
 * - Constants : UPPER_SNAKE_CASE (contoh: KAPASITAS_MAX)
 * - Variables : camelCase (contoh: totalPelanggan, totalOmset, namaBerkas)
 * Standar ini selaras dengan MDN Web Docs & Airbnb JavaScript Style Guide.
 *
 * Kompromi Identitas Template (Aturan 12):
 * Lima konstanta identitas watermarking (namaPengembang, namaMahasiswa,
 * npmMahasiswa, kelasMahasiswa, versiProgram) menggunakan camelCase agar
 * seragam lintas 9 bahasa dan mudah diisi langsung oleh mahasiswa.
 * ============================================================================
 */

const fs = require('fs'); // Modul Node.js File System untuk baca CSV, append log, dan ekspor struk .txt
const readline = require('readline'); // Modul Node.js Readline untuk membaca masukan terminal secara asinkron

const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false
});
const inputIterator = rl[Symbol.asyncIterator]();

async function bacaInput(promptText) {
    if (promptText) process.stdout.write(promptText);
    const result = await inputIterator.next();
    return result.done ? null : result.value.trim();
}

function parseIntStrict(raw) {
    const trimmed = raw.trim();
    return /^-?\d+$/.test(trimmed) ? Number(trimmed) : null;
}

// ============================================================================
// IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
// ============================================================================
const namaPengembang = "Rakhmat Dedi G";
const namaMahasiswa  = "Budi Santoso";
const npmMahasiswa   = "22081010099";
const kelasMahasiswa = "IF-26-PBO";
const versiProgram   = "Versi 2b21";

// ============================================================================
// BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
// ============================================================================

function cetakGarisPemisah(karakter, panjang) {
    console.log(karakter.repeat(panjang));
}

function tampilkanHeaderProgram() {
    cetakGarisPemisah('=', 80);
    console.log(`     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (${versiProgram})      `);
    console.log("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    ");
    console.log("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  ");
    cetakGarisPemisah('-', 80);
    console.log(`   Pengembang : ${namaPengembang}`);
    console.log(`   Mahasiswa  : ${namaMahasiswa}`);
    console.log(`   NPM        : ${npmMahasiswa}`);
    console.log(`   Kelas      : ${kelasMahasiswa}`);
    console.log(`   Versi      : ${versiProgram}`);
    cetakGarisPemisah('=', 80);
}

function tampilkanFooterProgram() {
    console.log();
    cetakGarisPemisah('=', 80);
    console.log(`    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI (${versiProgram})     `);
    console.log("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    ");
    console.log("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  ");
    cetakGarisPemisah('-', 80);
    console.log(`   Pengembang : ${namaPengembang}`);
    console.log(`   Mahasiswa  : ${namaMahasiswa}`);
    console.log(`   NPM        : ${npmMahasiswa}`);
    console.log(`   Kelas      : ${kelasMahasiswa}`);
    console.log(`   Versi      : ${versiProgram}`);
    cetakGarisPemisah('=', 80);
}

function dapatkanWaktuSistem() {
    // Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
    return "17-11-2026 10:30:00";
}

function formatRupiah(nominal) {
    // Mengubah angka bulat menjadi format mata uang Indonesia bertitik (50000 -> "Rp 50.000")
    const strNominal = String(nominal);
    const panjang = strNominal.length;
    let hasil = "";
    let hitung = 0;

    for (let i = panjang - 1; i >= 0; i--) {
        hasil = strNominal[i] + hasil;
        hitung++;
        if (hitung % 3 === 0 && i > 0) {
            hasil = "." + hasil;
        }
    }
    return `Rp ${hasil}`;
}

function formatKodeTransaksi(noTransaksi) {
    // padStart(3, '0') mengisi karakter '0' di awal string hingga panjang 3 digit (1 -> "001")
    return `TRX261117-${String(noTransaksi).padStart(3, '0')}`;
}

function buatNamaBerkasStruk(noTransaksi) {
    // Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
    return `struk_${formatKodeTransaksi(noTransaksi)}.txt`;
}

// ============================================================================
// BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT STREAM - INGESTI)
// ============================================================================

function muatKatalogDariCSV(namaBerkas, kode, nama, kategori, harga, stok, kapasitasMaksimal) {
    console.log(`[INFO SISTEM] Membuka berkas master: ${namaBerkas} ...`);

    if (!fs.existsSync(namaBerkas)) {
        console.log(`[GALAT FATAL] Berkas '${namaBerkas}' tidak ditemukan atau tidak dapat dibuka!`);
        return -1;
    }

    let isiBerkas;
    try {
        isiBerkas = fs.readFileSync(namaBerkas, 'utf8');
    } catch {
        console.log(`[GALAT FATAL] Berkas '${namaBerkas}' tidak ditemukan atau tidak dapat dibuka!`);
        return -1;
    }

    const barisList = isiBerkas.split(/\r?\n/);
    if (barisList.length === 0 || (barisList.length === 1 && barisList[0].trim() === "")) {
        console.log("[PERINGATAN] Berkas master kosong tanpa konten!");
        return 0;
    }

    // Lewati baris pertama (indeks 0) karena merupakan header nama kolom CSV
    let jumlah = 0;
    for (let i = 1; i < barisList.length && jumlah < kapasitasMaksimal; i++) {
        const barisBersih = barisList[i].trim();
        if (barisBersih === "") continue;

        const kolom = barisBersih.split(',');
        if (kolom.length >= 5) {
            kode.push(kolom[0].trim());
            nama.push(kolom[1].trim());
            kategori.push(kolom[2].trim());
            harga.push(Number(kolom[3].trim()));
            stok.push(Number(kolom[4].trim()));
            jumlah++;
        }
    }

    console.log(`[INFO SISTEM] Berhasil memuat ${jumlah} produk aktif ke dalam memori kerja (RAM).`);
    return jumlah;
}

// ============================================================================
// BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
// ============================================================================

function catatRiwayatTransaksiKeCSV(
    namaBerkas, noTransaksi, waktu,
    kode, nama, kategori, harga,
    keranjangIndeks, keranjangQty, keranjangSubtotal,
    jumlahItem, totalTagihan, uangBayar, kembalian
) {
    const berkasSudahAda = fs.existsSync(namaBerkas) && fs.statSync(namaBerkas).size > 0;
    const barisOutput = [];

    if (!berkasSudahAda) {
        barisOutput.push("no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n");
    }

    for (let i = 0; i < jumlahItem; i++) {
        const idx = keranjangIndeks[i];
        barisOutput.push(
            `${noTransaksi},${waktu},${kode[idx]},${nama[idx]},${kategori[idx]},` +
            `${keranjangQty[i]},${harga[idx]},${keranjangSubtotal[i]},` +
            `${totalTagihan},${uangBayar},${kembalian}\n`
        );
    }

    try {
        // fs.appendFileSync menempelkan baris baru di akhir berkas tanpa menimpa data lama
        fs.appendFileSync(namaBerkas, barisOutput.join(""), { encoding: 'utf8' });
        console.log(`[INFO SISTEM] Riwayat transaksi #${noTransaksi} berhasil disimpan permanen ke berkas '${namaBerkas}'.`);
    } catch {
        console.log(`[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '${namaBerkas}' untuk penulisan!`);
    }
}

function eksporStrukKeBerkas(
    namaBerkasStruk, noTransaksi, waktuTransaksi,
    nama, harga, keranjangIndeks, keranjangQty, keranjangSubtotal,
    jumlahItemKeranjang, totalKotor, diskon, totalBersih, uangBayar, kembalian
) {
    const kodeTransaksi = formatKodeTransaksi(noTransaksi);
    const lines = []; // Array penampung baris nota sebelum digabung & ditulis sekali ke disk

    lines.push("================================================================================");
    lines.push("                          NOTA RESMI STRUK BELANJA                              ");
    lines.push("                            WARUNG MAKMUR JAYA                                  ");
    lines.push("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              ");
    lines.push("--------------------------------------------------------------------------------");
    lines.push(`${"Waktu Transaksi".padEnd(20)}: ${waktuTransaksi} WIB`);
    lines.push(`${"No. Transaksi".padEnd(20)}: ${kodeTransaksi}`);
    lines.push(`${"Kasir Bertugas".padEnd(20)}: ${namaMahasiswa} (${kelasMahasiswa})`);
    lines.push("--------------------------------------------------------------------------------");
    lines.push("Rincian Belanja:");

    for (let i = 0; i < jumlahItemKeranjang; i++) {
        const idx = keranjangIndeks[i];
        const detailQtyHarga = `   ${keranjangQty[i]} x ${formatRupiah(harga[idx])}`;
        lines.push(`${i + 1}. ${nama[idx]}`);
        lines.push(`${detailQtyHarga.padEnd(41)}= ${formatRupiah(keranjangSubtotal[i])}`);
    }

    lines.push("--------------------------------------------------------------------------------");
    lines.push(`${"Total Belanja Kotor".padEnd(41)}: ${formatRupiah(totalKotor)}`);
    lines.push(`${"Total Potongan Diskon".padEnd(41)}: ${formatRupiah(diskon)}`);
    lines.push(`${"TOTAL TAGIHAN BERSIH".padEnd(41)}: ${formatRupiah(totalBersih)}`);
    lines.push(`${"Uang Tunai Diterima".padEnd(41)}: ${formatRupiah(uangBayar)}`);
    lines.push(`${"Uang Kembalian Tunai".padEnd(41)}: ${formatRupiah(kembalian)}`);
    lines.push("================================================================================");
    lines.push("   Terima kasih telah berbelanja di Warung Makmur Jaya!");
    lines.push("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.");
    lines.push("   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026");
    lines.push("================================================================================");

    try {
        // fs.writeFileSync membuat atau menimpa (truncate) file dengan EOL '\n' (LF) murni tanpa BOM
        fs.writeFileSync(namaBerkasStruk, lines.join("\n") + "\n", { encoding: 'utf8' });
        console.log(`[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '${namaBerkasStruk}'.`);
    } catch {
        console.log(`[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '${namaBerkasStruk}'!`);
    }
}

// ============================================================================
// BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
// ============================================================================

function tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahProduk) {
    console.log();
    cetakGarisPemisah('-', 80);
    console.log("                     KATALOG ETALASE PRODUK TOKO AKTIF                          ");
    cetakGarisPemisah('-', 80);
    console.log(
        "No".padEnd(5) +
        "Kode".padEnd(7) +
        "Nama Produk".padEnd(32) +
        "Kategori".padEnd(15) +
        "Stok".padEnd(7) +
        "Harga Satuan".padStart(14)
    );
    cetakGarisPemisah('-', 80);

    for (let i = 0; i < jumlahProduk; i++) {
        // padEnd() meratakan kiri seperti left+setw C++, padStart() meratakan kanan seperti right+setw C++
        console.log(
            String(i + 1).padEnd(5) +
            kode[i].padEnd(7) +
            nama[i].padEnd(32) +
            kategori[i].padEnd(15) +
            String(stok[i]).padEnd(7) +
            formatRupiah(harga[i]).padStart(14)
        );
    }
    cetakGarisPemisah('-', 80);
}

function isNomorProdukValid(nomorPilihan, jumlahProduk) {
    return nomorPilihan >= 0 && nomorPilihan <= jumlahProduk;
}

function isStokCukup(stokTersedia, kuantitasBeli) {
    return kuantitasBeli <= stokTersedia;
}

function isUangKurang(totalTagihan, uangBayar) {
    return uangBayar < totalTagihan;
}

function isKonfirmasiValid(inputPilihan) {
    return inputPilihan === 0 || inputPilihan === 1;
}

function hitungSubtotal(hargaSatuan, kuantitas) {
    return hargaSatuan * kuantitas;
}

function hitungKembalian(totalTagihan, uangBayar) {
    return uangBayar - totalTagihan;
}

function kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang) {
    for (let i = 0; i < jumlahItemKeranjang; i++) {
        const idx = keranjangIndeks[i];
        stok[idx] -= keranjangQty[i];
    }
}

async function konfirmasiLanjutSesi() {
    while (true) {
        const rawInput = await bacaInput("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ");
        if (rawInput === null) return false;

        const inputLanjut = parseIntStrict(rawInput);
        if (inputLanjut === null) {
            console.log("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.");
            continue;
        }
        if (isKonfirmasiValid(inputLanjut)) {
            return inputLanjut === 1;
        }
        console.log("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).");
    }
}

// ============================================================================
// BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

function cetakLaporanRekapitulasi(totalPelanggan, totalOmset, waktuPenutupan, kode, nama, stok, jumlahProduk) {
    console.log();
    cetakGarisPemisah('=', 80);
    console.log("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        ");
    cetakGarisPemisah('=', 80);
    console.log(`${"Waktu Penutupan Kasir".padEnd(35)}: ${waktuPenutupan} WIB`);
    console.log(`${"Total Pelanggan Dilayani".padEnd(35)}: ${totalPelanggan} Orang`);
    console.log(`${"Total Omset Penjualan".padEnd(35)}: ${formatRupiah(totalOmset)}`);

    // Math.trunc() membuang pecahan desimal agar identik dengan pembagian integer C++
    const rataRata = (totalPelanggan > 0) ? Math.trunc(totalOmset / totalPelanggan) : 0;
    console.log(`${"Rata-rata Transaksi".padEnd(35)}: ${formatRupiah(rataRata)}`);

    console.log();
    cetakGarisPemisah('-', 80);
    console.log("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  ");
    cetakGarisPemisah('-', 80);
    console.log(
        "No".padEnd(5) +
        "Kode".padEnd(7) +
        "Nama Produk".padEnd(35) +
        "Sisa Stok".padEnd(13) +
        "Status Gudang".padEnd(20)
    );
    cetakGarisPemisah('-', 80);

    for (let i = 0; i < jumlahProduk; i++) {
        const status = (stok[i] <= 10) ? "STOK KRITIS!" : "Stok Aman";
        console.log(
            String(i + 1).padEnd(5) +
            kode[i].padEnd(7) +
            nama[i].padEnd(35) +
            `${stok[i]} unit`.padEnd(13) +
            status.padEnd(20)
        );
    }
    cetakGarisPemisah('-', 80);
    console.log("Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.");
    cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER SESSION)
// ============================================================================

function cetakStrukKeTerminal(
    noPelanggan, waktuTransaksi, nama, harga,
    keranjangIndeks, keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
    totalTagihanKotor, nilaiDiskon, totalTagihanBersih, uangBayar, uangKembalian
) {
    console.log();
    cetakGarisPemisah('=', 80);
    console.log("                          NOTA RESMI STRUK BELANJA                              ");
    console.log("                            WARUNG MAKMUR JAYA                                  ");
    console.log("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              ");
    cetakGarisPemisah('-', 80);
    console.log(`${"Waktu Transaksi".padEnd(20)}: ${waktuTransaksi} WIB`);
    console.log(`${"No. Pelanggan".padEnd(20)}: #${noPelanggan}`);
    console.log(`${"No. Transaksi".padEnd(20)}: ${formatKodeTransaksi(noPelanggan)}`);
    console.log(`${"Kasir Bertugas".padEnd(20)}: ${namaMahasiswa}`);
    cetakGarisPemisah('-', 80);
    console.log("Rincian Belanja:");

    for (let i = 0; i < jumlahItemKeranjang; i++) {
        const idx = keranjangIndeks[i];
        const detailQtyHarga = `   ${keranjangQty[i]} x ${formatRupiah(harga[idx])}`;
        console.log(`${i + 1}. ${nama[idx]}`);
        console.log(`${detailQtyHarga.padEnd(41)}= ${formatRupiah(keranjangSubtotal[i])}`);
    }

    cetakGarisPemisah('-', 80);
    console.log(`${"Total Belanja Kotor".padEnd(41)}: ${formatRupiah(totalTagihanKotor)}`);
    console.log(`${"Total Potongan Diskon".padEnd(41)}: ${formatRupiah(nilaiDiskon)}`);
    console.log(`${"TOTAL TAGIHAN BERSIH".padEnd(41)}: ${formatRupiah(totalTagihanBersih)}`);
    console.log(`${"Uang Tunai Diterima".padEnd(41)}: ${formatRupiah(uangBayar)}`);
    console.log(`${"Uang Kembalian Tunai".padEnd(41)}: ${formatRupiah(uangKembalian)}`);
    cetakGarisPemisah('=', 80);
    console.log("   Terima kasih telah berbelanja di Warung Makmur Jaya!");
    console.log("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.");
    cetakGarisPemisah('=', 80);
}

async function layaniTransaksiPelanggan(noPelanggan, kode, nama, kategori, harga, stok, jumlahMaster) {
    console.log();
    cetakGarisPemisah('=', 80);
    console.log(`                SESI TRANSAKSI KASIR - PELANGGAN #${noPelanggan}`);
    cetakGarisPemisah('=', 80);

    const keranjangIndeks = [];
    const keranjangQty = [];
    const keranjangSubtotal = [];

    while (true) {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

        const rawPilihan = await bacaInput(`\n>>> Masukkan Nomor Produk Pilihan (1-${jumlahMaster}, atau 0 untuk Selesai Belanja): `);
        if (rawPilihan === null) return 0;

        const pilihanNomor = parseIntStrict(rawPilihan);
        if (pilihanNomor === null) {
            console.log("[PERINGATAN] Masukan harus berupa angka numerik!");
            continue;
        }

        if (!isNomorProdukValid(pilihanNomor, jumlahMaster)) {
            console.log("[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.");
            continue;
        }

        if (pilihanNomor === 0) {
            if (keranjangIndeks.length === 0) {
                console.log("[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.");
                continue;
            }
            break;
        }

        const idxBarang = pilihanNomor - 1;
        console.log(`    Nama Barang Dipilih : ${nama[idxBarang]}`);
        console.log(`    Harga Satuan        : ${formatRupiah(harga[idxBarang])}`);
        console.log(`    Stok Tersedia       : ${stok[idxBarang]} unit`);

        if (stok[idxBarang] <= 0) {
            console.log("[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.");
            continue;
        }

        let qtyBeli = 0;
        while (true) {
            const rawQty = await bacaInput(">>> Masukkan Jumlah Kuantitas Beli: ");
            if (rawQty === null) return 0;

            const parsedQty = parseIntStrict(rawQty);
            if (parsedQty === null) {
                console.log("[PERINGATAN] Kuantitas harus berupa angka numerik positif!");
                continue;
            }
            if (parsedQty <= 0) {
                console.log("[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.");
                continue;
            }
            if (!isStokCukup(stok[idxBarang], parsedQty)) {
                console.log(`[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idxBarang]} unit. Silakan ulangi.`);
                continue;
            }
            qtyBeli = parsedQty;
            break;
        }

        keranjangIndeks.push(idxBarang);
        keranjangQty.push(qtyBeli);
        keranjangSubtotal.push(hitungSubtotal(harga[idxBarang], qtyBeli));

        console.log(`    [OK] ${qtyBeli} unit ${nama[idxBarang]} berhasil dimasukkan ke keranjang.`);
    }

    const jumlahItemKeranjang = keranjangIndeks.length;
    const totalTagihanKotor = keranjangSubtotal.reduce((acc, curr) => acc + curr, 0);
    const nilaiDiskon = 0;
    const totalTagihanBersih = totalTagihanKotor - nilaiDiskon;

    console.log();
    cetakGarisPemisah('-', 80);
    console.log(`                    TOTAL TAGIHAN PEMBELIAN: ${formatRupiah(totalTagihanBersih)}`);
    cetakGarisPemisah('-', 80);

    let uangBayar = 0;
    do {
        const rawBayar = await bacaInput(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ");
        if (rawBayar === null) return 0;

        const parsedBayar = parseIntStrict(rawBayar);
        if (parsedBayar === null) {
            console.log("[PERINGATAN] Masukan nominal pembayaran harus berupa angka!");
            uangBayar = 0;
            continue;
        }

        uangBayar = parsedBayar;
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            const selisihKurang = totalTagihanBersih - uangBayar;
            console.log("[PERINGATAN] Uang pembayaran tidak mencukupi!");
            console.log(`Kekurangan Uang : ${formatRupiah(selisihKurang)}. Silakan masukkan nominal yang cukup.`);
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar));

    const uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

    const waktuTransaksi = dapatkanWaktuSistem();
    cetakStrukKeTerminal(
        noPelanggan, waktuTransaksi, nama, harga, keranjangIndeks, keranjangQty,
        keranjangSubtotal, jumlahItemKeranjang, totalTagihanKotor, nilaiDiskon,
        totalTagihanBersih, uangBayar, uangKembalian
    );

    // Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
    catatRiwayatTransaksiKeCSV(
        "riwayat_transaksi.csv", noPelanggan, waktuTransaksi,
        kode, nama, kategori, harga, keranjangIndeks,
        keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
        totalTagihanBersih, uangBayar, uangKembalian
    );

    const namaBerkasStruk = buatNamaBerkasStruk(noPelanggan);
    eksporStrukKeBerkas(
        namaBerkasStruk, noPelanggan, waktuTransaksi, nama, harga,
        keranjangIndeks, keranjangQty, keranjangSubtotal, jumlahItemKeranjang,
        totalTagihanKotor, nilaiDiskon, totalTagihanBersih, uangBayar, uangKembalian
    );

    return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ARSITEKTUR ORKESTRATOR TINGKAT TINGGI)
// ============================================================================

async function main() {
    const KAPASITAS_MAX = 50;
    const kode = [], nama = [], kategori = [];
    const harga = [], stok = [];

    tampilkanHeaderProgram();

    const jumlahMaster = muatKatalogDariCSV("katalog_master.csv", kode, nama, kategori, harga, stok, KAPASITAS_MAX);
    if (jumlahMaster <= 0) {
        console.log("[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!");
        tampilkanFooterProgram();
        rl.close();
        process.exitCode = 1;
        return;
    }

    let totalPelanggan = 0, totalOmset = 0;
    do {
        totalPelanggan++;
        totalOmset += await layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, stok, jumlahMaster);
    } while (await konfirmasiLanjutSesi());

    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(), kode, nama, stok, jumlahMaster);
    tampilkanFooterProgram();
    rl.close();
}

main().catch((err) => {
    console.error(err);
    rl.close();
    process.exitCode = 1;
});

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menginisialisasi 5 array paralel di heap dan mencetak spanduk
 *      identitas lewat tampilkanHeaderProgram().
 *    - muatKatalogDariCSV("katalog_master.csv", ...) membaca 4 produk contoh
 *      dosen (BRG08, BRG17, BRG01, BRG20). Jika gagal/kosong, footer dicetak,
 *      rl ditutup, dan process.exitCode disetel ke 1.
 *    - Loop sesi kasir (do-while) memanggil layaniTransaksiPelanggan():
 *      * Menampilkan etalase, memvalidasi pilihan menu, stok, dan kuantitas.
 *      * Melakukan guarding pembayaran tunai hingga lunas.
 *      * Memutasi stok RAM & mencetak struk ke terminal.
 *      * Menjalankan Dual Persistence: append ke 'riwayat_transaksi.csv' dan
 *        mengekspor nota mandiri ke 'struk_TRX261117-00N.txt'.
 *    - Setelah kasir tutup shift (0), cetakLaporanRekapitulasi() dan
 *      tampilkanFooterProgram() dicetak lalu rl ditutup rapi.
 *
 * 2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21):
 *    - String.prototype.padStart(3, '0') vs std::ostringstream (C++):
 *      Di C++, pengisi nol `std::setfill('0')` menempel pada stream kecuali
 *      dikurung di objek `std::ostringstream` lokal. Di JavaScript,
 *      `padStart(3, '0')` membuat string baru ("TRX261117-001") tanpa efek
 *      samping terhadap output berikutnya.
 *    - fs.writeFileSync() vs fs.appendFileSync() ('fs' Node.js):
 *      * `fs.appendFileSync` menambah isi di ujung berkas log CSV sehingga
 *        riwayat pelanggan terdahulu tetap utuh.
 *      * `fs.writeFileSync` membuka berkas struk dengan flag default `'w'`
 *        (create or truncate) lalu menulis string UTF-8 tanpa BOM dengan
 *        akhir baris `\n` (LF) murni, sehingga byte-for-byte identik dengan
 *        mode `std::ios::trunc | std::ios::binary` milik C++.
 *    - Promise Error Guarding pada `main().catch(...)`:
 *      Karena `main()` adalah fungsi `async` yang memakai `readline`, bila
 *      muncul error tak terduga dan `rl.close()` tidak dipanggil di `.catch()`,
 *      proses Node.js bisa menggantung (hanging stdin handle) dan tidak keluar.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai `parseInt("12abc", 10)` mentah: JavaScript akan menerima angka
 *      `12` dan mengabaikan huruf di belakangnya! Pemakaian regex `/^-?\d+$/`
 *      pada `parseIntStrict()` mencegah input kotor lolos.
 *    - Lupa menutup `rl.close()` pada jalur galat fatal atau blok `.catch()`:
 *      Menyebabkan proses CLI menggantung dan tidak mau berhenti.
 *    - Salah membedakan `padStart` (rata kanan) dan `padEnd` (rata kiri).
 * ============================================================================
 */
