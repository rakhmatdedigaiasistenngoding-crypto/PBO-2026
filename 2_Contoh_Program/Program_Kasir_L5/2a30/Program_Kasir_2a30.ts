/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
 * Bahasa       : TypeScript (Enterprise Frontend/Backend with Static Typing)
 * Target UI    : React + TypeScript (Web POS) / Electron + TS (Desktop POS)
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
 * JEMBATAN KOMPARASI SINTAKS TYPESCRIPT VS C++ (ATURAN 13):
 * - Output Terminal: console.log() dan process.stdout.write() di TypeScript
 *   adalah padanan dari cout << di C++. console.log() otomatis menambah baris
 *   baru (mirip cout << ... << endl), sedangkan process.stdout.write() tidak.
 * - Tipe Data Statis: Seperti C++ (int, string, bool), TypeScript menegakkan
 *   tipe statis saat kompilasi (: number, : string, : boolean, : void) sehingga
 *   kesalahan tipe tertangkap sebelum kode dijalankan.
 * - Async I/O: Berbeda dengan cin >> di C++ yang sinkron, Node.js membaca stdin
 *   secara asinkron via readline AsyncIterator dan Promise<T>.
 * - Parameter Array Read-Only: 'readonly string[]' di TypeScript setara dengan
 *   'const string[]' di C++ untuk melindungi data master dari modifikasi liar.
 *
 * Naming Conventions (TypeScript Style Guide - Aturan 4.3):
 * - Fungsi predikat boolean: camelCase diawali kata tanya (isPilihanValid,
 *   isKuantitasValid, isUangKurang, isKonfirmasiValid).
 * - Prosedur & fungsi komputasi: camelCase diawali kata kerja
 *   (hitungSubtotal, layaniTransaksiPelanggan, cetakLaporanRekapitulasi).
 * - Konstanta umum: UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER, MAX_KERANJANG).
 * - Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 *   Secara konvensi TypeScript, konstanta global lazim memakai UPPER_SNAKE_CASE.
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

import * as readline from "readline"; // Pustaka standar Node.js untuk membaca aliran teks stdin per baris secara asinkron

// ============================================================================
// IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
// ============================================================================
// Catatan: Pakai camelCase sesuai kontrak Aturan 12 (kompromi dari UPPER_SNAKE_CASE Aturan 4.3)
const namaPengembang: string = "Rakhmat Dedi G";
const namaMahasiswa: string  = "Budi Santoso";
const npmMahasiswa: string   = "22081010099";
const kelasMahasiswa: string = "IF-26-PBO";
const versiProgram: string   = "Versi 2a30";

// Antarmuka readline untuk membaca baris input terminal secara bertahap (non-blocking)
const rl: readline.Interface = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false
});
const inputIterator: AsyncIterableIterator<string> = rl[Symbol.asyncIterator]();
let eofTercapai: boolean = false;

// ============================================================================
// SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN (': void')
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis horizontal dengan karakter dan panjang fleksibel.
 */
function cetakGarisPemisah(karakter: string = "=", panjang: number = 74): void {
    // Method string.repeat() jauh lebih ringkas daripada kombinasi setfill + setw di C++
    console.log(karakter.repeat(panjang));
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12.
 */
function tampilkanHeaderProgram(): void {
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
function tampilkanFooterProgram(): void {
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
 * Parameter memakai 'readonly' agar dijamin read-only (setara 'const' array di C++).
 */
function tampilkanEtalase(
    kode: readonly string[],
    nama: readonly string[],
    kategori: readonly string[],
    harga: readonly number[],
    jumlahMaster: number
): void {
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
    nama: readonly string[],
    harga: readonly number[],
    keranjangIndex: readonly number[],
    keranjangQty: readonly number[],
    keranjangSubtotal: readonly number[],
    jumlahItem: number,
    totalTagihan: number,
    uangBayar: number,
    uangKembalian: number,
    waktuTransaksi: string
): void {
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
        const idx: number = keranjangIndex[i];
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
function cetakLaporanRekapitulasi(totalPelanggan: number, totalOmset: number, waktuTutup: string): void {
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
function hitungSubtotal(harga: number, kuantitas: number): number {
    return harga * kuantitas;
}

/**
 * Fungsi 2: hitungKembalian (Pengurangan Uang Bayar - Total Tagihan)
 */
function hitungKembalian(totalTagihan: number, uangBayar: number): number {
    return uangBayar - totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem (Jejak waktu transaksi standar Indonesia)
 */
function dapatkanWaktuSistem(): string {
    return "16-11-2026 10:30:00";
}

// ============================================================================
// SUBPROGRAM FUNGSI VALIDASI PREDIKAT (': boolean')
// ============================================================================

/**
 * Fungsi Predikat 1: isPilihanValid
 * Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster].
 */
function isPilihanValid(pilihan: number, jumlahMaster: number): boolean {
    return pilihan >= 1 && pilihan <= jumlahMaster;
}

/**
 * Fungsi Predikat 2: isKuantitasValid
 * Memastikan kuantitas barang bernilai positif (> 0).
 */
function isKuantitasValid(kuantitas: number): boolean {
    return kuantitas > 0;
}

/**
 * Fungsi Predikat 3: isUangKurang
 * Mengembalikan true jika uang pembayaran konsumen masih di bawah tagihan.
 */
function isUangKurang(totalTagihan: number, uangBayar: number): boolean {
    return uangBayar < totalTagihan;
}

/**
 * Fungsi Predikat 4: isKonfirmasiValid
 * Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak).
 */
function isKonfirmasiValid(konfirmasi: number): boolean {
    return konfirmasi === 1 || konfirmasi === 0;
}

// ============================================================================
// HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
// ============================================================================

/**
 * Helper: inputPrompt
 * Membaca 1 baris input secara asinkron; mengembalikan null jika stream stdin EOF.
 */
async function inputPrompt(pertanyaan: string): Promise<string | null> {
    process.stdout.write(pertanyaan);
    const hasil: IteratorResult<string> = await inputIterator.next();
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
function parseBilanganBulat(teks: string): number | null {
    return /^-?\d+$/.test(teks) ? parseInt(teks, 10) : null;
}

/**
 * Helper: bacaKonfirmasi
 * Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf/EOF.
 */
async function bacaKonfirmasi(prompt: string, pesanError: string): Promise<number> {
    while (true) {
        const raw: string | null = await inputPrompt(prompt);
        // Jika aliran stdin mencapai End-Of-File, keluar bersih agar tidak infinite loop
        if (raw === null) {
            console.log();
            return 0;
        }
        const konfirmasi: number | null = parseBilanganBulat(raw);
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
async function layaniTransaksiPelanggan(
    nomorPelanggan: number,
    kode: readonly string[],
    nama: readonly string[],
    kategori: readonly string[],
    harga: readonly number[],
    jumlahMaster: number
): Promise<number> {
    // Buffer keranjang lokal: otomatis segar/bersih setiap kali fungsi sesi ini dipanggil
    const MAX_KERANJANG: number = 50;
    const keranjangIndex: number[] = [];
    const keranjangQty: number[] = [];
    const keranjangSubtotal: number[] = [];

    const waktuTransaksi: string = dapatkanWaktuSistem();
    console.log(`>>> MEMULAI TRANSAKSI PELANGGAN KE-${nomorPelanggan} <<<`);
    console.log(`Waktu Sistem : ${waktuTransaksi}`);
    cetakGarisPemisah("-", 74);

    // Panggil prosedur tampilan katalog produk
    tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster);

    // Loop input keranjang belanja satu pelanggan
    let tambahBarangLagi: number = 1;
    while (tambahBarangLagi === 1) {
        let pilihanNomor: number = 0;
        let kuantitasBeli: number = 0;

        // 1. Validasi pilihan nomor produk via fungsi predikat isPilihanValid
        while (true) {
            const raw: string | null = await inputPrompt(`Pilih Nomor Barang (1 - ${jumlahMaster}) : `);
            if (raw === null) return 0;
            const parsed: number | null = parseBilanganBulat(raw);
            if (parsed !== null && isPilihanValid(parsed, jumlahMaster)) {
                pilihanNomor = parsed;
                break;
            }
            console.log(`>> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai ${jumlahMaster}.`);
        }

        // 2. Validasi kuantitas beli via fungsi predikat isKuantitasValid
        while (true) {
            const raw: string | null = await inputPrompt("Masukkan Jumlah Kuantitas Beli : ");
            if (raw === null) return 0;
            const parsed: number | null = parseBilanganBulat(raw);
            if (parsed !== null && isKuantitasValid(parsed)) {
                kuantitasBeli = parsed;
                break;
            }
            console.log(">> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!");
        }

        // 3. Hitung subtotal item dan simpan ke keranjang jika kapasitas belum penuh
        const idx: number = pilihanNomor - 1;
        const subtotalItem: number = hitungSubtotal(harga[idx], kuantitasBeli);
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
    let totalBelanjaKotor: number = 0;
    for (let i = 0; i < keranjangSubtotal.length; i++) {
        totalBelanjaKotor += keranjangSubtotal[i];
    }
    const totalTagihanBersih: number = totalBelanjaKotor;

    console.log("Total Belanja Kotor".padEnd(48) + `: Rp ${totalBelanjaKotor}`);
    console.log("TOTAL TAGIHAN BERSIH".padEnd(48) + `: Rp ${totalTagihanBersih}`);
    cetakGarisPemisah("-", 74);

    // Loop validasi uang pembayaran via fungsi predikat isUangKurang
    let uangPembayaran: number = 0;
    while (true) {
        const raw: string | null = await inputPrompt("Masukkan Uang Tunai Pembayaran (Rp) : ");
        if (raw === null) return 0;
        const parsed: number | null = parseBilanganBulat(raw);
        if (parsed !== null) {
            if (!isUangKurang(totalTagihanBersih, parsed)) {
                uangPembayaran = parsed;
                break;
            }
            const selisihKurang: number = totalTagihanBersih - parsed;
            console.log(`>> [PERINGATAN]: Uang pembayaran kurang Rp ${selisihKurang}! Silakan bayar ulang.`);
        } else {
            console.log(">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!");
        }
    }

    const uangKembalian: number = hitungKembalian(totalTagihanBersih, uangPembayaran);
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

async function main(): Promise<void> {
    // 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
    const JUMLAH_MASTER: number = 4;
    const kodeBarang: string[]     = ["BRG09", "BRG12", "BRG01", "BRG16"];
    const namaBarang: string[]     = ["Kopi Bubuk Robusta Lampung 250 g", "Mie Instan Goreng Spesial 85 g", "Beras Ramos Pandan Wangi 5 kg", "Pasta Gigi Herbal"];
    const kategoriBarang: string[] = ["Minuman", "Makanan Cepat Saji", "Sembako", "Perlengkapan Rumah"];
    const hargaBarang: number[]    = [22500, 3500, 72500, 12500];
    let totalPelanggan: number = 0, totalOmset: number = 0, lanjutKasir: number = 1;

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

main().catch((err: unknown) => {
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
   - Strict TypeScript Union (string | null & number | null):
     Berbeda dari JavaScript polos, TypeScript mewajibkan pemeriksaan null secara
     eksplisit sebelum hasil inputPrompt() atau parseBilanganBulat() dipakai.
   - Parameter readonly T[] vs const T[] di C++:
     Penambahan modifier 'readonly' memastikan tampilkanEtalase() dan
     layaniTransaksiPelanggan() tidak dapat memanggil .push() atau mengubah
     elemen array master.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Lupa menuliskan kata kunci 'await' saat memanggil layaniTransaksiPelanggan()
     atau bacaKonfirmasi(), sehingga nilai yang diterima adalah objek Promise,
     bukan angka total tagihan.
   - Memakai parseInt("12abc", 10) tanpa validasi regex, yang diam-diam meloloskan
     angka 12 dari input yang sebenarnya rusak.
   - Lupa menutup rl.close() pada jalur normal maupun blok .catch(), yang membuat
     proses Node.js menggantung dan tidak mau keluar setelah program selesai.
   - Menaruh seluruh loop keranjang dan cetak struk langsung di main() sehingga
     melanggar batas Clean Main Architecture (<= 35 baris).
*/
