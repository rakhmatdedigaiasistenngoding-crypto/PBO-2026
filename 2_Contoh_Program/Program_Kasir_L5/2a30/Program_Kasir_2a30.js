/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : JavaScript (Node.js Backend, Web Fullstack, & Hybrid Apps)
 * Target UI    : React (Web POS) / Electron (Desktop POS Industri)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a30 (EVOLUSI DARI VERSI 2a21):
 * Pada Versi 2a21, kita sudah memisahkan validasi ke fungsi predikat boolean.
 * Namun main() masih "gemuk" (bloated main) karena menampung detail
 * perulangan keranjang belanja, pembayaran, pencetakan struk, dan rekapitulasi.
 * Pada Versi 2a30, kita menerapkan prinsip industri CLEAN MAIN ARCHITECTURE
 * dan Separation of Concerns (SoC):
 * 1. Fungsi Orkestrasi Sesi Mandiri:
 *    - layaniTransaksiPelanggan(...) -> Promise<number>
 *      Membungkus seluruh siklus belanja 1 pelanggan (tampil etalase, input
 *      keranjang dengan predikat guarding, pembayaran tunai, cetak struk) lalu
 *      mengembalikan (return) nominal total tagihan bersih ke main().
 * 2. Prosedur Rekapitulasi Terisolasi:
 *    - cetakLaporanRekapitulasi(...) -> void
 *      Memisahkan laporan penutupan shift kasir dari main().
 * 3. Clean Main Routine (<= 35 Baris):
 *    - main() bertindak murni sebagai konduktor/orkestrator tingkat tinggi
 *      (inisialisasi data, header, loop sesi, rekapitulasi, footer).
 * 4. Paradigma Prosedural Modular:
 *    - Seluruh solusi masih memakai fungsi dan prosedur bebas di RAM (BELUM
 *      menggunakan konsep OOP/objek atau operasi berkas permanen).
 *
 * JEMBATAN KOMPARASI SINTAKS JAVASCRIPT VS C++ (ATURAN 13):
 * - Output Terminal: console.log() dan process.stdout.write() di JavaScript
 *   adalah padanan dari cout << di C++. console.log() otomatis memberi baris
 *   baru (mirip cout << ... << endl), sedangkan process.stdout.write() tidak.
 * - Sistem Tipe Dinamis: Berbeda dengan C++ yang bertipe statis (int, string,
 *   bool), JavaScript bertipe dinamis (const/let) sehingga validasi angka
 *   wajib dilakukan secara eksplisit agar terhindar dari NaN atau string.
 * - Asinkronitas Node.js: Berbeda dengan cin >> C++ yang memblokir thread,
 *   Node.js membaca input stdin secara asinkron menggunakan async/await dan
 *   readline AsyncIterator.
 *
 * Naming Conventions (Airbnb / MDN JavaScript Style Guide - Aturan 4.3):
 * - Fungsi predikat boolean: camelCase diawali kata tanya (isPilihanValid,
 *   isKuantitasValid, isUangKurang, isKonfirmasiValid).
 * - Prosedur & fungsi komputasi: camelCase diawali kata kerja
 *   (hitungSubtotal, layaniTransaksiPelanggan, cetakLaporanRekapitulasi).
 * - Konstanta umum: UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER, MAX_KERANJANG).
 * - Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 *   Secara konvensi JavaScript, konstanta global lazim memakai UPPER_SNAKE_CASE.
 *   Khusus lima identitas wajib Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram), penamaan dipertahankan dalam
 *   camelCase agar seragam lintas 9 bahasa saat verifikasi akademik.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Program contoh dosen ini memuat tepat 4 produk acak non-sekuensial:
 *   1. BRG09 - Kopi Bubuk Robusta Lampung 250 g (Rp 22500)
 *   2. BRG12 - Mie Instan Goreng Spesial 85 g   (Rp 3500)
 *   3. BRG01 - Beras Ramos Pandan Wangi 5 kg    (Rp 72500)
 *   4. BRG16 - Pasta Gigi Herbal                (Rp 12500)
 * - Atribut jumlah persediaan gudang dan ukuran kemasan sengaja dihilangkan
 *   untuk dilengkapi mahasiswa pada tugas modifikasi (10 produk acak).
 */

"use strict"; // Mode ketat ES5+ untuk mencegah bug deklarasi variabel global tidak sengaja

const readline = require("readline"); // Pustaka inti Node.js untuk membaca aliran input stdin per baris

// ============================================================================
// IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
// ============================================================================
// Catatan: Pakai camelCase sesuai kontrak Aturan 12 (kompromi dari UPPER_SNAKE_CASE Aturan 4.3)
const namaPengembang = "Rakhmat Dedi G";
const namaMahasiswa  = "Budi Santoso";
const npmMahasiswa   = "22081010099";
const kelasMahasiswa = "IF-26-PBO";
const versiProgram   = "Versi 2a30";

// Antarmuka readline untuk membaca baris input terminal secara berurutan
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false
});
const inputIterator = rl[Symbol.asyncIterator]();
let eofTercapai = false;

// ============================================================================
// SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis horizontal dengan karakter dan panjang fleksibel.
 */
function cetakGarisPemisah(karakter = "=", panjang = 74) {
    // Method string.repeat() jauh lebih ringkas daripada setfill + setw di C++
    console.log(karakter.repeat(panjang));
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
 */
function tampilkanHeaderProgram() {
    cetakGarisPemisah("=", 74);
    console.log(`             SISTEM KASIR WARUNG MAKMUR JAYA (${versiProgram})`);
    console.log("     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture");
    cetakGarisPemisah("=", 74);
    console.log(`Pengembang : ${namaPengembang}`);
    console.log(`Mahasiswa  : ${namaMahasiswa} (NPM: ${npmMahasiswa})`);
    console.log(`Kelas      : ${kelasMahasiswa}`);
    console.log(`Status     : Baseline Reference ${versiProgram} (Prosedural Modular)`);
    cetakGarisPemisah("-", 74);
    console.log();
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12.
 */
function tampilkanFooterProgram() {
    console.log();
    cetakGarisPemisah("=", 74);
    console.log("                    STATUS SESI KASIR TELAH DITUTUP");
    cetakGarisPemisah("=", 74);
    console.log(`Pengembang : ${namaPengembang}`);
    console.log(`Mahasiswa  : ${namaMahasiswa}`);
    console.log(`NPM        : ${npmMahasiswa}`);
    console.log(`Kelas      : ${kelasMahasiswa}`);
    console.log(`Versi      : ${versiProgram} - Sesi Shift Kasir Berakhir dengan Aman`);
    cetakGarisPemisah("=", 74);
}

/**
 * Prosedur 4: tampilkanEtalase
 * Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi.
 */
function tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster) {
    console.log("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:");
    cetakGarisPemisah("-", 83);
    // padEnd() dan padStart() adalah padanan left/right + setw() milik <iomanip> C++
    console.log(
        "No".padEnd(4) +
        "Kode".padEnd(8) +
        "Nama Barang".padEnd(35) +
        "Kategori".padEnd(21) +
        "Harga Satuan".padStart(15)
    );
    cetakGarisPemisah("-", 83);

    for (let i = 0; i < jumlahMaster; i++) {
        console.log(
            (i + 1).toString().padEnd(4) +
            kode[i].padEnd(8) +
            nama[i].padEnd(35) +
            kategori[i].padEnd(21) +
            `Rp ${harga[i]}`.padStart(15)
        );
    }
    cetakGarisPemisah("-", 83);
    console.log();
}

/**
 * Prosedur 5: cetakStrukBelanja
 * Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas.
 */
function cetakStrukBelanja(
    nama,
    harga,
    keranjangIndex,
    keranjangQty,
    keranjangSubtotal,
    jumlahItem,
    totalTagihan,
    uangBayar,
    uangKembalian,
    waktuTransaksi
) {
    console.log();
    cetakGarisPemisah("-", 74);
    console.log("                            WARUNG MAKMUR JAYA");
    console.log("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    console.log("                   (Seputaran Kampus Teknokrat Indonesia)");
    cetakGarisPemisah("-", 74);
    console.log(`Waktu Transaksi : ${waktuTransaksi}`);
    console.log(`Kasir Bertugas  : ${namaMahasiswa} (${npmMahasiswa})`);
    cetakGarisPemisah("-", 74);
    console.log(
        "No.".padEnd(4) +
        "Nama Barang".padEnd(35) +
        "Harga Satuan".padStart(14) +
        "Qty".padStart(6) +
        "Subtotal".padStart(15)
    );
    cetakGarisPemisah("-", 74);

    for (let i = 0; i < jumlahItem; i++) {
        const idx = keranjangIndex[i];
        console.log(
            `${i + 1}.`.padEnd(4) +
            nama[idx].padEnd(35) +
            `Rp ${harga[idx]}`.padStart(14) +
            keranjangQty[i].toString().padStart(6) +
            `Rp ${keranjangSubtotal[i]}`.padStart(15)
        );
    }
    cetakGarisPemisah("-", 74);
    console.log("Total Belanja Kotor".padEnd(48) + `: Rp ${totalTagihan}`);
    console.log("TOTAL TAGIHAN BERSIH".padEnd(48) + `: Rp ${totalTagihan}`);
    cetakGarisPemisah("-", 74);
    console.log("Uang Tunai Diterima".padEnd(48) + `: Rp ${uangBayar}`);
    console.log("Uang Kembalian".padEnd(48) + `: Rp ${uangKembalian}`);
    cetakGarisPemisah("=", 74);
    console.log("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA");
    console.log("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)");
    cetakGarisPemisah("-", 74);
    console.log("INFORMASI & KEBIJAKAN TOKO:");
    console.log("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).");
    console.log("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.");
    cetakGarisPemisah("=", 74);
    console.log();
}

/**
 * Prosedur 6: cetakLaporanRekapitulasi
 * Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari.
 */
function cetakLaporanRekapitulasi(totalPelanggan, totalOmset, waktuTutup) {
    cetakGarisPemisah("=", 74);
    console.log("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR");
    cetakGarisPemisah("=", 74);
    console.log(`Waktu Penutupan Shift       : ${waktuTutup}`);
    console.log(`Kasir Bertugas              : ${namaMahasiswa} (NPM: ${npmMahasiswa})`);
    console.log(`Jumlah Pelanggan Dilayani   : ${totalPelanggan} Orang`);
    console.log(`Total Omset Penjualan Bersih: Rp ${totalOmset}`);
    cetakGarisPemisah("=", 74);
}

// ============================================================================
// SUBPROGRAM FUNGSI KALKULASI & UTILITAS ('return value')
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal (Perkalian Harga x Kuantitas)
 */
function hitungSubtotal(harga, kuantitas) {
    return harga * kuantitas;
}

/**
 * Fungsi 2: hitungKembalian (Pengurangan Uang Bayar - Total Tagihan)
 */
function hitungKembalian(totalTagihan, uangBayar) {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem (Jejak waktu transaksi standar Indonesia)
 */
function dapatkanWaktuSistem() {
    return "16-11-2026 10:30:00";
}

// ============================================================================
// SUBPROGRAM FUNGSI VALIDASI PREDIKAT ('boolean')
// ============================================================================

/**
 * Fungsi Predikat 1: isPilihanValid
 * Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
 */
function isPilihanValid(pilihan, jumlahMaster) {
    return pilihan >= 1 && pilihan <= jumlahMaster;
}

/**
 * Fungsi Predikat 2: isKuantitasValid
 * Memastikan kuantitas barang bernilai positif (> 0).
 */
function isKuantitasValid(kuantitas) {
    return kuantitas > 0;
}

/**
 * Fungsi Predikat 3: isUangKurang
 * Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
 */
function isUangKurang(totalTagihan, uangBayar) {
    return uangBayar < totalTagihan;
}

/**
 * Fungsi Predikat 4: isKonfirmasiValid
 * Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
 */
function isKonfirmasiValid(konfirmasi) {
    return konfirmasi === 1 || konfirmasi === 0;
}

// ============================================================================
// HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
// ============================================================================

/**
 * Helper: inputPrompt
 * Membaca 1 baris input secara asinkron; mengembalikan null jika stream stdin EOF.
 */
async function inputPrompt(pertanyaan) {
    process.stdout.write(pertanyaan);
    const hasil = await inputIterator.next();
    if (hasil.done || hasil.value === undefined) {
        eofTercapai = true;
        return null;
    }
    return hasil.value.trim();
}

/**
 * Helper: parseBilanganBulat
 * Memvalidasi teks murni bilangan bulat agar input campuran seperti "12abc" ditolak.
 */
function parseBilanganBulat(teks) {
    return /^-?\d+$/.test(teks) ? parseInt(teks, 10) : null;
}

/**
 * Helper: bacaKonfirmasi
 * Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf/EOF.
 */
async function bacaKonfirmasi(prompt, pesanError) {
    while (true) {
        const raw = await inputPrompt(prompt);
        // Jika aliran stdin mencapai End-Of-File, keluar bersih agar tidak infinite loop
        if (raw === null) {
            console.log();
            return 0;
        }
        const konfirmasi = parseBilanganBulat(raw);
        if (konfirmasi !== null && isKonfirmasiValid(konfirmasi)) {
            console.log();
            return konfirmasi;
        }
        console.log(pesanError);
    }
}

// ============================================================================
// FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
// ============================================================================

/**
 * Fungsi Orkestrasi: layaniTransaksiPelanggan
 * Mengelola seluruh alur belanja 1 pelanggan secara mandiri dan terisolasi,
 * lalu mengembalikan (return) nominal tagihan bersih ke main() untuk diakumulasi.
 */
async function layaniTransaksiPelanggan(nomorPelanggan, kode, nama, kategori, harga, jumlahMaster) {
    // Buffer keranjang lokal: otomatis segar/bersih setiap kali fungsi sesi ini dipanggil
    const MAX_KERANJANG = 50;
    const keranjangIndex = [];
    const keranjangQty = [];
    const keranjangSubtotal = [];

    const waktuTransaksi = dapatkanWaktuSistem();
    console.log(`>>> MEMULAI TRANSAKSI PELANGGAN KE-${nomorPelanggan} <<<`);
    console.log(`Waktu Sistem : ${waktuTransaksi}`);
    cetakGarisPemisah("-", 74);

    // Panggil prosedur tampilan katalog produk
    tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster);

    // Loop input keranjang belanja satu pelanggan
    let tambahBarangLagi = 1;
    while (tambahBarangLagi === 1) {
        let pilihanNomor = 0;
        let kuantitasBeli = 0;

        // 1. Validasi pilihan nomor produk via fungsi predikat isPilihanValid
        while (true) {
            const raw = await inputPrompt(`Pilih Nomor Barang (1 - ${jumlahMaster}) : `);
            if (raw === null) return 0;
            const parsed = parseBilanganBulat(raw);
            if (parsed !== null && isPilihanValid(parsed, jumlahMaster)) {
                pilihanNomor = parsed;
                break;
            }
            console.log(`>> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai ${jumlahMaster}.`);
        }

        // 2. Validasi kuantitas beli via fungsi predikat isKuantitasValid
        while (true) {
            const raw = await inputPrompt("Masukkan Jumlah Kuantitas Beli : ");
            if (raw === null) return 0;
            const parsed = parseBilanganBulat(raw);
            if (parsed !== null && isKuantitasValid(parsed)) {
                kuantitasBeli = parsed;
                break;
            }
            console.log(">> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!");
        }

        // 3. Hitung subtotal item dan simpan ke keranjang jika kapasitas belum penuh
        const idx = pilihanNomor - 1;
        const subtotalItem = hitungSubtotal(harga[idx], kuantitasBeli);
        if (keranjangIndex.length < MAX_KERANJANG) {
            keranjangIndex.push(idx);
            keranjangQty.push(kuantitasBeli);
            keranjangSubtotal.push(subtotalItem);
        }

        console.log(`>> Item berhasil ditambahkan: ${kuantitasBeli} x Rp ${harga[idx]} = Rp ${subtotalItem}\n`);

        tambahBarangLagi = await bacaKonfirmasi(
            "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
            ">> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai."
        );
    }

    // Hitung total belanja kotor (pada baseline dosen belum ada potongan diskon)
    let totalBelanjaKotor = 0;
    for (let i = 0; i < keranjangSubtotal.length; i++) {
        totalBelanjaKotor += keranjangSubtotal[i];
    }
    const totalTagihanBersih = totalBelanjaKotor;

    console.log("Total Belanja Kotor".padEnd(48) + `: Rp ${totalBelanjaKotor}`);
    console.log("TOTAL TAGIHAN BERSIH".padEnd(48) + `: Rp ${totalTagihanBersih}`);
    cetakGarisPemisah("-", 74);

    // Loop validasi uang pembayaran via fungsi predikat isUangKurang
    let uangPembayaran = 0;
    while (true) {
        const raw = await inputPrompt("Masukkan Uang Tunai Pembayaran (Rp) : ");
        if (raw === null) return 0;
        const parsed = parseBilanganBulat(raw);
        if (parsed !== null) {
            if (!isUangKurang(totalTagihanBersih, parsed)) {
                uangPembayaran = parsed;
                break;
            }
            const selisihKurang = totalTagihanBersih - parsed;
            console.log(`>> [PERINGATAN]: Uang pembayaran kurang Rp ${selisihKurang}! Silakan bayar ulang.`);
        } else {
            console.log(">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!");
        }
    }

    const uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran);
    cetakStrukBelanja(
        nama,
        harga,
        keranjangIndex,
        keranjangQty,
        keranjangSubtotal,
        keranjangIndex.length,
        totalTagihanBersih,
        uangPembayaran,
        uangKembalian,
        waktuTransaksi
    );

    // Kembalikan nominal tagihan bersih sesi ini ke main() untuk diakumulasi ke omset harian
    return totalTagihanBersih;
}

// ============================================================================
// FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
// ============================================================================

async function main() {
    // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
    const JUMLAH_MASTER = 4;
    const kodeBarang     = ["BRG09", "BRG12", "BRG01", "BRG16"];
    const namaBarang     = ["Kopi Bubuk Robusta Lampung 250 g", "Mie Instan Goreng Spesial 85 g", "Beras Ramos Pandan Wangi 5 kg", "Pasta Gigi Herbal"];
    const kategoriBarang = ["Minuman", "Makanan Cepat Saji", "Sembako", "Perlengkapan Rumah"];
    const hargaBarang    = [22500, 3500, 72500, 12500];
    let totalPelanggan = 0, totalOmset = 0, lanjutKasir = 1;

    // 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan
    tampilkanHeaderProgram();
    do {
        totalPelanggan++;
        totalOmset += await layaniTransaksiPelanggan(totalPelanggan, kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);
        lanjutKasir = await bacaKonfirmasi(
            "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
            ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir."
        );
    } while (!eofTercapai && isKonfirmasiValid(lanjutKasir) && lanjutKasir === 1);

    // 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem());
    tampilkanFooterProgram();
    rl.close();
}

main().catch((err) => {
    console.error(">> [ERROR FATAL]:", err);
    rl.close();
    process.exitCode = 1;
});

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi 4 data master produk acak dan akumulator shift,
     lalu dipanggil dengan .catch() agar error fatal menutup readline dan
     mengatur process.exitCode = 1 secara bersih.
   - tampilkanHeaderProgram() mencetak identitas pengembang, mahasiswa, dan kelas.
   - Perulangan do-while menjalankan orkestrasi multi-pelanggan: setiap iterasi
     menaikkan penghitung pelanggan dan memanggil await layaniTransaksiPelanggan().
   - Di dalam layaniTransaksiPelanggan(), keranjang lokal dibuat baru, etalase
     ditampilkan via tampilkanEtalase(), input divalidasi via fungsi predikat
     boolean, struk dicetak via cetakStrukBelanja(), dan tagihan bersih dikembalikan.
   - Setelah kasir menekan 0 (Tutup Kasir), cetakLaporanRekapitulasi() dan
     tampilkanFooterProgram() menutup shift lalu rl.close() melepas stdin.

2. CATATAN TEKNIS & ARSITEKTUR (DEEP-DIVE):
   - Modul readline + AsyncIterator (First-Introduction):
     Node.js menjalankan I/O berbasis Event Loop. Mengubah readline.Interface
     menjadi AsyncIterator (rl[Symbol.asyncIterator]()) memungkinkan penulisan
     aliran input sekuensial menggunakan await tanpa callback bertingkat.
   - Mode Ketat ('use strict') & Validasi Angka:
     Mode ketat mencegah variabel tak terdeklarasi bocor ke lingkup global,
     sementara regex /^-?\d+$/ memastikan input huruf atau campuran tidak
     diproses oleh parseInt() secara keliru.
   - Isolasi State Keranjang Lokal:
     Mendeklarasikan keranjangIndex, keranjangQty, dan keranjangSubtotal di dalam
     layaniTransaksiPelanggan() menjamin buffer belanja bersih tiap sesi.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Lupa menuliskan 'await' saat memanggil layaniTransaksiPelanggan() atau
     bacaKonfirmasi(), sehingga variabel menerima objek Promise bukan angka.
   - Mengandalkan truthy/falsy JavaScript ('if (konfirmasi)') alih-alih mengecek
     isKonfirmasiValid(konfirmasi), yang bisa gagal membedakan angka 0 dan NaN.
   - Lupa menutup rl.close() di akhir main() atau blok .catch(), yang membuat
     proses Node.js tetap menggantung di terminal.
   - Menulis ulang loop input barang dan cetak struk langsung di main() sehingga
     melanggar batas Clean Main Architecture (<= 35 baris).
*/
