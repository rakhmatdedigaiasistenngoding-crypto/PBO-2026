/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a40 (Manajemen Stok Dinamis di RAM, isStokCukup, & Clean Main) - Edisi TypeScript
 * Bahasa       : TypeScript (Enterprise Frontend/Backend with Static Typing)
 * Target UI    : React + TypeScript (Web POS) / Electron + TS (Desktop POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
 * Versi 2a40 melengkapi arsitektur Clean Main dari Versi 2a30 dengan mekanisme
 * manajemen stok dinamis di memori kerja (RAM) sebelum melangkah ke operasi
 * berkas permanen (Seri 2b) dan paradigma OOP murni (Seri 3a):
 * 1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
 *    Menambahkan array `stokBarang` di memori utama yang nilainya
 *    berkurang secara real-time setelah setiap transaksi dinyatakan lunas.
 * 2. Defensive Stock Guarding via Predikat `isStokCukup(...)`:
 *    Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
 *    sebelum barang diizinkan masuk ke buffer keranjang belanja.
 * 3. Two-Phase Commit via `kurangiStokMaster(...)`:
 *    Validasi stok dilakukan saat pilih barang (check phase), sedangkan mutasi
 *    pengurangan array stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
 * 4. Audit Sisa Stok Akhir Shift:
 *    Prosedur `cetakLaporanRekapitulasi(...)` kini menampilkan sisa stok seluruh
 *    produk master serta menandai item dengan stok kritis (<= 10 unit).
 * 5. Clean Main Architecture (<= 35 Baris):
 *    Titik masuk `main()` tetap ringkas sebagai konduktor orkestrasi tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3 & 12):
 * - Google TypeScript Style Guide & MDN menganjurkan `camelCase` untuk fungsi,
 *   parameter, dan variabel lokal (contoh: `isStokCukup`, `layaniTransaksiPelanggan`),
 *   serta `UPPER_SNAKE_CASE` untuk konstanta global/konfigurasi statis (contoh:
 *   `JUMLAH_MASTER`, `BATAS_STOK_KRITIS`).
 * - Catatan Kompromi Aturan 12 vs 4.3: Lima konstanta template identitas
 *   (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *   mempertahankan gaya `camelCase` agar selaras lintas bahasa dan mudah diisi mahasiswa.
 *
 * JEMBATAN PEMAHAMAN SINTAKS TYPESCRIPT VS C++ (ATURAN 13):
 * - Output Terminal: Perintah `console.log(...)` dan `process.stdout.write(...)` di
 *   TypeScript/Node.js adalah padanan dari `cout <<` di C++.
 * - Pass-by-Reference pada `number[]`: Seperti array di C++ yang mengirim alamat
 *   memori, array TypeScript diteruskan berdasarkan referensi objek sehingga mutasi
 *   `stokMaster[idx] -= ...` di dalam fungsi langsung mengubah `stokBarang` di RAM!
 * - Pembagian Bulat: TypeScript hanya punya tipe `number` (float 64-bit), sehingga
 *   pembagian `totalOmset / totalPelanggan` bisa menghasilkan desimal; `Math.trunc()`
 *   dipakai agar setara dengan pembagian `int / int` di C++.
 * - Transisi Terminologi PBO: Saat ini `stokBarang` masih berupa variabel prosedural
 *   dan `isStokCukup` berupa fungsi bebas; di Seri 3a kelak, keduanya berevolusi
 *   menjadi Atribut dan Method di dalam cetakan OOP.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program acuan dosen ini sengaja hanya memuat:
 * - 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
 * - Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
 *   tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
 * ============================================================================
 */

import * as readline from "readline"; // First-Intro: modul standar Node.js untuk membaca stream stdin secara async

// Utilitas input terminal sinkron via readline Async Iterator
const rl: readline.Interface = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false
});
const inputIterator: AsyncIterableIterator<string> = rl[Symbol.asyncIterator]();

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
// ============================================================================
const namaPengembang: string = "Rakhmat Dedi G";
const namaMahasiswa: string  = "Budi Santoso";
const npmMahasiswa: string   = "22081010099";
const kelasMahasiswa: string = "IF-26-PBO";
const versiProgram: string   = "Versi 2a40";

// First-Intro: Konstanta ambang batas stok kritis (Safety Stock) untuk audit akhir shift
const BATAS_STOK_KRITIS: number = 10;

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/**
 * Prosedur cetakGarisPemisah
 * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
 */
function cetakGarisPemisah(karakter: string, panjang: number): void {
    console.log(karakter.repeat(panjang)); // Padanan cout << karakter berulang di C++
}

/**
 * Prosedur tampilkanHeaderProgram
 * Menampilkan spanduk toko dan identitas lengkap (Aturan 12) di awal sesi.
 */
function tampilkanHeaderProgram(): void {
    cetakGarisPemisah("=", 80);
    console.log("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA");
    console.log("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    console.log("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
    cetakGarisPemisah("=", 80);
    console.log(`MODUL PEMBELAJARAN : ${versiProgram} (Manajemen Stok Dinamis di RAM & Clean Main)`);
    console.log(`PENGEMBANG BASELINE: ${namaPengembang}`);
    console.log(`IDENTITAS KASIR    : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
    console.log("STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM");
    cetakGarisPemisah("-", 80);
}

/**
 * Prosedur tampilkanFooterProgram
 * Menampilkan penutup shift operasional dan watermark identitas di akhir layar.
 */
function tampilkanFooterProgram(): void {
    cetakGarisPemisah("=", 80);
    console.log("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP");
    console.log("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!");
    cetakGarisPemisah("=", 80);
    console.log(`Pengembang : ${namaPengembang} (${versiProgram})`);
    console.log(`Mahasiswa  : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
    console.log("Status     : Shift Kasir Selesai & Database Buffer Dikosongkan");
    cetakGarisPemisah("=", 80);
}

/**
 * Prosedur tampilkanEtalase
 * Menampilkan katalog master produk dalam tabel 6 kolom lengkap dengan sisa stok RAM.
 */
function tampilkanEtalase(
    kode: readonly string[],
    nama: readonly string[],
    kategori: readonly string[],
    harga: readonly number[],
    stok: readonly number[],
    jumlahMaster: number
): void {
    console.log();
    cetakGarisPemisah("-", 80);
    console.log("                      KATALOG ETALASE PRODUK TOKO AKTIF");
    cetakGarisPemisah("-", 80);
    // padEnd/padStart di TS setara dengan std::left/std::right + std::setw() di C++
    console.log(
        "No".padEnd(4) +
        "Kode".padEnd(9) +
        "Nama Produk".padEnd(29) +
        "Kategori".padEnd(20) +
        "Stok".padStart(6) +
        "Harga (Rp)".padStart(12)
    );
    cetakGarisPemisah("-", 80);

    for (let i = 0; i < jumlahMaster; i++) {
        console.log(
            String(i + 1).padEnd(4) +
            kode[i].padEnd(9) +
            nama[i].padEnd(29) +
            kategori[i].padEnd(20) +
            String(stok[i]).padStart(6) +
            String(harga[i]).padStart(12)
        );
    }
    cetakGarisPemisah("-", 80);
}

// ============================================================================
// BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
// ============================================================================

/** Fungsi hitungSubtotal: mengembalikan perkalian harga satuan dengan kuantitas beli. */
function hitungSubtotal(harga: number, kuantitas: number): number {
    return harga * kuantitas;
}

/** Fungsi hitungKembalian: mengembalikan selisih uang bayar tunai dengan total tagihan. */
function hitungKembalian(totalTagihan: number, uangBayar: number): number {
    return uangBayar - totalTagihan;
}

/** Fungsi dapatkanWaktuSistem: mengembalikan stempel waktu standar Indonesia. */
function dapatkanWaktuSistem(): string {
    return "16-11-2026 10:30:00";
}

/**
 * Prosedur kurangiStokMaster (INTI MODUL V2a40: STATE MUTATION DI RAM)
 * Parameter stokMaster[] bertipe mutable `number[]` (bukan `readonly`) karena array
 * di TS/JS diteruskan sebagai referensi memori, sehingga mutasinya langsung berefek ke RAM!
 */
function kurangiStokMaster(
    stokMaster: number[],
    keranjangIndeks: readonly number[],
    keranjangQty: readonly number[],
    jumlahItem: number
): void {
    for (let i = 0; i < jumlahItem; i++) {
        const idx: number = keranjangIndeks[i];
        stokMaster[idx] -= keranjangQty[i]; // Mutasi in-place langsung ke array RAM
    }
}

// ============================================================================
// BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
// ============================================================================

/** Fungsi isPilihanValid: mengecek apakah nomor pilihan berada di rentang 1..jumlahMaster. */
function isPilihanValid(pilihan: number, jumlahMaster: number): boolean {
    return Number.isInteger(pilihan) && pilihan >= 1 && pilihan <= jumlahMaster;
}

/** Fungsi isKuantitasValid: mengecek apakah kuantitas beli bernilai positif (> 0). */
function isKuantitasValid(kuantitas: number): boolean {
    return Number.isInteger(kuantitas) && kuantitas > 0;
}

/**
 * Fungsi isStokCukup (FITUR BARU V2a40: OVERSELLING PREVENTION)
 * Mengecek apakah jumlah unit yang diminta tidak melebihi stok riil yang tersedia.
 */
function isStokCukup(stokTersedia: number, kuantitasBeli: number): boolean {
    return kuantitasBeli <= stokTersedia;
}

/** Fungsi isUangKurang: mengecek apakah uang bayar masih lebih kecil dari tagihan. */
function isUangKurang(totalTagihan: number, uangBayar: number): boolean {
    return uangBayar < totalTagihan;
}

/** Fungsi isKonfirmasiValid: mengecek apakah opsi biner bernilai 1 (Ya) atau 0 (Tidak). */
function isKonfirmasiValid(pilihan: number): boolean {
    return pilihan === 0 || pilihan === 1;
}

/**
 * Fungsi bacaAngkaAman
 * Membaca angka integer dari terminal secara aman terhadap huruf (non-numerik) & EOF.
 */
async function bacaAngkaAman(promptText: string): Promise<{ ok: boolean; isEof: boolean; nilai: number }> {
    process.stdout.write(promptText); // First-Intro: cetak prompt tanpa newline (mirip cout tanpa \n)
    const result: IteratorResult<string> = await inputIterator.next();
    if (result.done) {
        return { ok: false, isEof: true, nilai: 0 }; // Stream EOF terdeteksi, cegah hang
    }
    const raw: string = result.value.trim();
    if (!/^-?\d+$/.test(raw)) { // Validasi regex integer ketat agar "12abc" ditolak seperti cin >> di C++
        return { ok: false, isEof: false, nilai: -1 };
    }
    return { ok: true, isEof: false, nilai: Number.parseInt(raw, 10) };
}

// ============================================================================
// BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
// ============================================================================

/**
 * Prosedur cetakLaporanRekapitulasi
 * Mencetak omset harian, rata-rata transaksi, dan audit sisa stok seluruh produk di RAM.
 */
function cetakLaporanRekapitulasi(
    totalPelanggan: number,
    totalOmset: number,
    waktuTutup: string,
    kode: readonly string[],
    nama: readonly string[],
    stok: readonly number[],
    jumlahMaster: number
): void {
    console.log();
    cetakGarisPemisah("=", 80);
    console.log("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR");
    console.log("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT");
    cetakGarisPemisah("=", 80);
    console.log("Waktu Penutupan Kasir".padEnd(35) + `: ${waktuTutup} WIB`);
    console.log("Operator Kasir Bertugas".padEnd(35) + `: ${namaMahasiswa} (Kasir Shift Pagi)`);
    console.log("Total Pelanggan Dilayani".padEnd(35) + `: ${totalPelanggan} Orang`);
    console.log("Total Omset Penjualan Bersih".padEnd(35) + `: Rp ${totalOmset}`);
    cetakGarisPemisah("-", 80);
    if (totalPelanggan > 0) {
        const rataRata: number = Math.trunc(totalOmset / totalPelanggan); // Math.trunc meniru pembagian bulat C++
        console.log("Rata-rata Transaksi / Pelanggan".padEnd(35) + `: Rp ${rataRata}`);
    } else {
        console.log("Rata-rata Transaksi / Pelanggan".padEnd(35) + ": Rp 0");
    }
    console.log("Status Kas Laci Transaksi".padEnd(35) + ": BALANCE / COCOK SESUAI SISTEM");
    cetakGarisPemisah("-", 80);
    console.log("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:");
    for (let i = 0; i < jumlahMaster; i++) {
        const statusKritis: string = stok[i] <= BATAS_STOK_KRITIS ? " [STATUS: STOK KRITIS!]" : "";
        console.log(`- ${kode[i]}: ${nama[i].padEnd(27)}: Sisa ${stok[i]} unit${statusKritis}`);
    }
    cetakGarisPemisah("=", 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
// ============================================================================

/**
 * Fungsi layaniTransaksiPelanggan
 * Mengelola satu siklus lengkap transaksi konsumen dengan Two-Phase Commit di RAM.
 */
async function layaniTransaksiPelanggan(
    noPelanggan: number,
    kode: readonly string[],
    nama: readonly string[],
    kategori: readonly string[],
    harga: readonly number[],
    stok: number[],
    jumlahMaster: number
): Promise<number> {
    console.log();
    cetakGarisPemisah("=", 80);
    console.log(`                   PELAYANAN TRANSAKSI KONSUMEN #${noPelanggan}`);
    cetakGarisPemisah("=", 80);

    // Buffer keranjang lokal: dibuat ulang & bersih untuk setiap pelanggan
    const KAPASITAS_KERANJANG: number = 10;
    const keranjangIndeks: number[] = [];
    const keranjangQty: number[] = [];
    const keranjangSubtotal: number[] = [];
    let tambahBarangLagi: number = 1;

    do {
        tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

        let pilihanNomor: number = 0;
        let kuantitasBeli: number = 0;
        let idx: number = -1;
        let stokTersedia: number = 0;

        // Pilih barang dengan guarding nomor etalase & cek sisa alokasi stok
        while (true) {
            do {
                const input = await bacaAngkaAman(`Pilih Nomor Barang (1 - ${jumlahMaster}): `);
                if (input.isEof) return 0;
                pilihanNomor = input.nilai;
                if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
                    console.log("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.");
                }
            } while (!isPilihanValid(pilihanNomor, jumlahMaster));

            idx = pilihanNomor - 1;
            let qtyDiKeranjang: number = 0;
            for (let i = 0; i < keranjangIndeks.length; i++) {
                if (keranjangIndeks[i] === idx) {
                    qtyDiKeranjang += keranjangQty[i];
                }
            }
            stokTersedia = stok[idx] - qtyDiKeranjang;
            if (stokTersedia <= 0) {
                console.log("[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.");
                continue;
            }
            break;
        }

        // Input kuantitas dengan double guarding: harus > 0 DAN tidak melebihi stok tersedia
        while (true) {
            const input = await bacaAngkaAman("Masukkan Kuantitas Pembelian (unit > 0): ");
            if (input.isEof) return 0;
            kuantitasBeli = input.nilai;
            if (!isKuantitasValid(kuantitasBeli)) {
                console.log("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.");
                continue;
            }
            if (!isStokCukup(stokTersedia, kuantitasBeli)) {
                console.log(`[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stokTersedia} unit. Silakan ulangi.`);
                continue;
            }
            break;
        }

        // Check Phase selesai: simpan ke keranjang lokal (stok master belum dikurangi!)
        const subtotal: number = hitungSubtotal(harga[idx], kuantitasBeli);
        keranjangIndeks.push(idx);
        keranjangQty.push(kuantitasBeli);
        keranjangSubtotal.push(subtotal);

        console.log(`>> ${nama[idx]} (${kuantitasBeli} unit) berhasil ditambahkan ke keranjang.`);

        if (keranjangIndeks.length < KAPASITAS_KERANJANG) {
            do {
                const input = await bacaAngkaAman("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ");
                if (input.isEof) {
                    tambahBarangLagi = 0;
                    break;
                }
                tambahBarangLagi = input.nilai;
                if (!isKonfirmasiValid(tambahBarangLagi)) {
                    console.log("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).");
                }
            } while (!isKonfirmasiValid(tambahBarangLagi));
        } else {
            console.log("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).");
            tambahBarangLagi = 0;
        }
    } while (tambahBarangLagi === 1);

    let totalTagihanBersih: number = 0;
    for (let i = 0; i < keranjangSubtotal.length; i++) {
        totalTagihanBersih += keranjangSubtotal[i];
    }

    console.log();
    cetakGarisPemisah("-", 80);
    console.log(`TOTAL TAGIHAN BELANJA PELANGGAN #${noPelanggan} : Rp ${totalTagihanBersih}`);
    cetakGarisPemisah("-", 80);

    // Proses pembayaran tunai dengan guarding uang kurang
    let uangBayar: number = 0;
    do {
        const input = await bacaAngkaAman("Masukkan Nominal Uang Bayar Tunai (Rp): ");
        if (input.isEof) return 0;
        uangBayar = input.ok ? input.nilai : 0;
        if (isUangKurang(totalTagihanBersih, uangBayar)) {
            const selisihKurang: number = totalTagihanBersih - uangBayar;
            console.log(`[PERINGATAN] Uang pembayaran kurang sebesar Rp ${selisihKurang}! Transaksi belum dapat diselesaikan.`);
        }
    } while (isUangKurang(totalTagihanBersih, uangBayar));

    // Commit Phase: pembayaran sah & lunas -> mutasi stok master di memori RAM!
    kurangiStokMaster(stok, keranjangIndeks, keranjangQty, keranjangIndeks.length);

    const uangKembalian: number = hitungKembalian(totalTagihanBersih, uangBayar);
    const waktuTransaksi: string = dapatkanWaktuSistem();
    const noStruk: string = String(noPelanggan).padStart(3, "0"); // Setara setw(3) << setfill('0') di C++

    console.log();
    cetakGarisPemisah("=", 80);
    console.log("                    STRUK BELANJA WARUNG MAKMUR JAYA");
    console.log("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    console.log("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
    cetakGarisPemisah("-", 80);
    console.log("No. Transaksi".padEnd(20) + `: TRX-${waktuTransaksi.substring(0, 2)}${waktuTransaksi.substring(3, 5)}-${noStruk}`);
    console.log("Waktu Transaksi".padEnd(20) + `: ${waktuTransaksi} WIB`);
    console.log("Kasir Melayani".padEnd(20) + `: ${namaMahasiswa} (Shift Pagi)`);
    cetakGarisPemisah("-", 80);
    console.log(
        "No".padEnd(4) +
        "Nama Barang".padEnd(38) +
        "Qty".padEnd(8) +
        "Harga (Rp)".padEnd(14) +
        "Subtotal (Rp)".padStart(14)
    );
    cetakGarisPemisah("-", 80);

    for (let i = 0; i < keranjangIndeks.length; i++) {
        const idxItem: number = keranjangIndeks[i];
        console.log(
            String(i + 1).padEnd(4) +
            nama[idxItem].padEnd(38) +
            String(keranjangQty[i]).padEnd(8) +
            String(harga[idxItem]).padEnd(14) +
            String(keranjangSubtotal[i]).padStart(14)
        );
    }

    cetakGarisPemisah("-", 80);
    console.log("TOTAL TAGIHAN BERSIH".padEnd(64) + String(totalTagihanBersih).padStart(14));
    console.log("UANG BAYAR TUNAI".padEnd(64) + String(uangBayar).padStart(14));
    console.log("UANG KEMBALIAN".padEnd(64) + String(uangKembalian).padStart(14));
    cetakGarisPemisah("=", 80);
    console.log("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:");
    console.log("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).");
    console.log("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.");
    console.log("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.");
    cetakGarisPemisah("=", 80);

    return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

async function main(): Promise<void> {
    try {
        const JUMLAH_MASTER: number = 4;
        const kodeBarang: string[]     = ["BRG04", "BRG19", "BRG10", "BRG13"];
        const namaBarang: string[]     = ["Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g"];
        const kategoriBarang: string[] = ["Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji"];
        const hargaBarang: number[]    = [28500, 13000, 27000, 3500];
        const stokBarang: number[]     = [15, 30, 12, 85]; // Array stok dinamis di RAM
        let totalPelangganDilayani: number = 0, totalOmsetHarian: number = 0, lanjutSesiKasir: number = 1;

        tampilkanHeaderProgram();
        do {
            totalPelangganDilayani++;
            totalOmsetHarian += await layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, JUMLAH_MASTER);
            do {
                const input = await bacaAngkaAman("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
                if (input.isEof) {
                    lanjutSesiKasir = 0;
                    break;
                }
                lanjutSesiKasir = input.nilai;
                if (!isKonfirmasiValid(lanjutSesiKasir)) {
                    console.log("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).");
                }
            } while (!isKonfirmasiValid(lanjutSesiKasir));
        } while (lanjutSesiKasir === 1);

        cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, JUMLAH_MASTER);
        tampilkanFooterProgram();
    } finally {
        rl.close(); // Pastikan interface readline selalu ditutup agar Node.js keluar bersih
    }
}

main().catch((err: unknown) => {
    console.error("[FATAL] Terjadi kesalahan sistem tak terduga:", err); // First-Intro: tutup handle & set exitCode 1 bila gagal fatal
    rl.close();
    process.exitCode = 1;
});

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          │
 *          ├──> Inisialisasi 4 Produk Master & stokBarang di Memori RAM
 *          ├──> tampilkanHeaderProgram() (Cetak identitas Aturan 12)
 *          │
 *          └──> [PERULANGAN MULTI-SESI KASIR (do-while)]:
 *                    │
 *                    ├──> totalPelangganDilayani++
 *                    ├──> await layaniTransaksiPelanggan(..., stokBarang, JUMLAH_MASTER)
 *                    │         ├──> tampilkanEtalase() -> Tampilkan sisa stok real-time
 *                    │         ├──> Validasi pilihan + kuantitas > 0 + isStokCukup()
 *                    │         ├──> Simpan ke buffer keranjang lokal (Check Phase)
 *                    │         ├──> Validasi bayar tunai via isUangKurang()
 *                    │         ├──> kurangiStokMaster() -> Mutasi stok di RAM (Commit Phase)
 *                    │         ├──> Cetak struk & format nomor padStart(3, "0")
 *                    │         └──> RETURN totalTagihanBersih ke main()
 *                    │
 *                    ├──> totalOmsetHarian += tagihanSesi
 *                    └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
 *          │
 *          ├──> cetakLaporanRekapitulasi(..., stokBarang, ...) -> Audit stok akhir shift
 *          ├──> tampilkanFooterProgram()
 *          └──> [Selesai: rl.close() via finally | catch fatal -> process.exitCode = 1]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE TYPESCRIPT):
 *    - Mutabilitas Array (`number[]` vs `readonly number[]`):
 *      Di TypeScript, kita dapat mengunci array read-only (`kode`, `nama`, `harga`) dengan
 *      modifier `readonly` yang ekuivalen dengan `const` di parameter fungsi C++. Sementara
 *      `stok: number[]` dibiarkan mutable agar `kurangiStokMaster()` dapat memodifikasinya di RAM.
 *    - Async/Await & Resource Cleanup (`rl.close()`):
 *      Node.js memakai event loop non-blocking. Jika terjadi error sebelum `rl.close()`
 *      dipanggil, handle `stdin` dapat membuat proses tetap menggantung. Pola `try/finally`
 *      ditambah `main().catch(...)` menjamin `rl` selalu ditutup dan kode keluar diset 1.
 *    - Two-Phase Commit & Regex Guarding:
 *      Stok master baru dimutasi setelah lunas. Selain itu `/^-?\d+$/.test(raw)` mencegah
 *      `parseInt("12abc", 10)` meloloskan `12` secara diam-diam.
 *    - Kebersihan Formatting (`padStart`/`padEnd` vs `std::setfill`):
 *      Berbeda dengan `cout << setfill('0')` yang bersifat persisten di C++, `padStart(3, "0")`
 *      hanya berlaku pada string tersebut sehingga tidak mencemari baris berikutnya.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memberi `readonly` pada Parameter `stokMaster` di `kurangiStokMaster`:
 *      Compiler TypeScript akan langsung menolak operasi `stokMaster[idx] -= ...` karena
 *      elemen bertipe `readonly number[]` tidak dapat dimutasi.
 *    - Lupa `await` pada `layaniTransaksiPelanggan(...)` atau `bacaAngkaAman(...)`:
 *      Tanpa `await`, nilai balik masih berupa `Promise<number>` sehingga penjumlahan omset
 *      akan ditolak oleh sistem tipe statis TypeScript.
 *    - Lupa Menutup `rl.close()` Saat Error:
 *      Menyebabkan proses CLI Node.js hang (menggantung) alih-alih segera berhenti dengan kode 1.
 */
