/*
 * ============================================================================
 * NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni void & Timestamp)
 * BAHASA        : TypeScript (Node.js v24 + tsx v4 Compatible, Strict Types)
 * PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
 * ============================================================================
 * DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
 * 1. Modularisasi Awal (Prosedur Murni / void Tanpa Nilai Kembali):
 *    Pada versi 1d30 seluruh kode masih menumpuk di dalam main(). Mulai
 *    versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
 *    prosedur mandiri: tampilkanHeaderProgram(), cetakGarisPemisah(), dan
 *    tampilkanFooterProgram(). Logika transaksi inti masih berada di main()
 *    karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
 * 2. Jejak Waktu Transaksi (Timestamp ISO-8601):
 *    Memperkenalkan variabel string waktuTransaksi ("YYYY-MM-DD HH:mm:ss")
 *    pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
 * 3. Pondasi Seri 1d yang Dipertahankan:
 *    - Array paralel statis 4 item contoh dosen (kodeBarang, namaBarang,
 *      kategoriBarang, hargaBarang).
 *    - Keranjang belanja multi-sesi pelanggan (do-while) & rekap omset harian.
 *    - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
 * 4. Metode Missing Code (Aturan 9):
 *    Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
 *    menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
 *    mahasiswa pada tugas mandiri.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Mengacu pada Airbnb / MDN Style Guide & TypeScript Official Handbook:
 *   * Fungsi/prosedur & variabel lokal memakai camelCase (misal: kodeBarang,
 *     tampilkanHeaderProgram, totalKotor).
 *   * Konstanta bisnis/konfigurasi memakai UPPER_SNAKE_CASE (misal: NAMA_TOKO,
 *     MAX_KERANJANG, BATAS_DISKON) agar langsung dikenali sebagai nilai tetap.
 * - Catatan Kompromi Aturan 12 vs Aturan 4.3:
 *   Lima konstanta template identitas (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap ditulis dalam camelCase
 *   meski memakai 'const'. Ini adalah kompromi disengaja demi keseragaman
 *   template watermark Aturan 12 lintas 9 bahasa agar mudah diisi mahasiswa.
 * ============================================================================
 */

import * as readline from "node:readline"; // Modul bawaan Node.js untuk membaca aliran input terminal secara asinkron

// ============================================================================
// KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
// Komparasi C++: Di TypeScript kita memakai ': string' atau ': number' di
// belakang nama variabel (type annotation), kebalikan dari C++ yang menaruh
// tipe di depan ('const std::string nama = ...').
// ============================================================================
const namaPengembang: string = "Rakhmat Dedi G";
const namaMahasiswa: string  = "Budi Santoso";
const npmMahasiswa: string   = "22081010099";
const kelasMahasiswa: string = "IF-26-PBO";
const versiProgram: string   = "Versi 2a10";

const NAMA_TOKO: string     = "WARUNG MAKMUR JAYA";
const JUMLAH_BARANG: number = 4;       // Tepat 4 item contoh baseline dosen
const MAX_KERANJANG: number = 20;      // Kapasitas maksimal baris keranjang per sesi
const BATAS_DISKON: number  = 100000;  // Belanja >= Rp 100.000 dapat diskon 10%
const PERSEN_DISKON: number = 0.10;
const LEBAR_GARIS: number   = 65;      // Panjang standar garis pembatas terminal

// Handle global readline agar dapat ditutup rapi saat terjadi error di main().catch(...)
let rl: readline.Interface | null = null;

// ============================================================================
// DEKLARASI PROSEDUR MURNI (void) BASELINE DOSEN
// Komparasi C++: Sama seperti C++, TypeScript membolehkan fungsi top-level
// tanpa dibungkus Class! Penanda ': void' berarti prosedur ini hanya mencetak
// ke terminal tanpa mengembalikan nilai (return value).
// Analogi Gen-Z: Prosedur void itu seperti tombol "preset" atau "shortcut".
// Kita cukup tulis resep tampilannya sekali, lalu panggil berkali-kali!
// ============================================================================

// Prosedur utilitas untuk mencetak garis pemisah horizontal sepanjang 65 karakter
function cetakGarisPemisah(): void {
    // Komparasi C++: String.repeat(65) jauh lebih singkat daripada kombinasi
    // std::cout << std::setfill('-') << std::setw(65) di C++.
    process.stdout.write("-".repeat(LEBAR_GARIS) + "\n");
}

// Prosedur visual untuk menampilkan banner pembuka & watermark identitas (Header)
function tampilkanHeaderProgram(): void {
    // Komparasi C++: process.stdout.write(...) adalah padanan std::cout << di C++
    // karena tidak otomatis menambahkan baris baru di akhir teks (beda dengan console.log).
    const garisSama: string = "=".repeat(LEBAR_GARIS);
    process.stdout.write(garisSama + "\n");
    process.stdout.write("            SISTEM KASIR " + NAMA_TOKO + " (" + versiProgram + ")\n");
    process.stdout.write("   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi\n");
    process.stdout.write(garisSama + "\n");
    process.stdout.write("Pengembang : " + namaPengembang + "\n");
    process.stdout.write("Mahasiswa  : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ") - Kelas: " + kelasMahasiswa + "\n");
    cetakGarisPemisah();
}

// Prosedur visual untuk menampilkan penutup, aturan garansi, & watermark akhir (Footer)
function tampilkanFooterProgram(): void {
    const garisSama: string = "=".repeat(LEBAR_GARIS);
    process.stdout.write("\n");
    process.stdout.write(garisSama + "\n");
    process.stdout.write("        TERIMA KASIH TELAH BERBELANJA DI " + NAMA_TOKO + "\n");
    process.stdout.write("      Struk ini merupakan bukti sah transaksi belanja Anda.\n");
    process.stdout.write("       Barang rusak dapat ditukar maksimal 1x24 jam sejak\n");
    process.stdout.write("             waktu transaksi yang tertera pada struk.\n");
    process.stdout.write(garisSama + "\n");
    process.stdout.write(versiProgram + " | Pengembang: " + namaPengembang + "\n");
    process.stdout.write("Dicetak oleh: " + namaMahasiswa + " (NPM: " + npmMahasiswa + ") | Kelas: " + kelasMahasiswa + "\n");
    process.stdout.write(garisSama + "\n");
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT ASINKRON)
// Catatan Terminologi PBO (Aturan 13): Pada tahap prosedural ini, kodeBarang[]
// masih berupa "variabel" dan tampilkanHeaderProgram() masih "prosedur/fungsi".
// Di Versi 3a (PBO murni), keduanya berubah istilah menjadi "atribut" dan "method".
// ============================================================================
async function main(): Promise<void> {
    // Inisialisasi antarmuka pembaca baris stdin dan iterator asinkron (aman untuk pipa/TTY)
    rl = readline.createInterface({
        input: process.stdin,
        crlfDelay: Infinity,
    });
    const lineIterator: AsyncIterator<string> = rl[Symbol.asyncIterator]();

    // Closure lokal pembaca 1 baris input agar kode transaksi utama tetap rapi
    const bacaBaris = async (): Promise<string | null> => {
        const hasil: IteratorResult<string> = await lineIterator.next();
        return hasil.done ? null : hasil.value;
    };

    // Closure lokal parser bilangan bulat ketat (menolak string kosong & huruf seperti "12abc")
    const parseBilanganBulat = (teks: string): number | null => {
        const bersih: string = teks.trim();
        if (!/^[+-]?\d+$/.test(bersih)) {
            return null;
        }
        const nilai: number = Number.parseInt(bersih, 10);
        return Number.isSafeInteger(nilai) ? nilai : null;
    };

    try {
        // 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
        tampilkanHeaderProgram();

        // 2. Data master inventaris warung memakai 4 array paralel (urutan acak ganjil-genap)
        // Komparasi C++: Tipe 'readonly string[]' mencegah perubahan elemen array (mirip const std::string[]).
        const kodeBarang: readonly string[] = [
            "BRG05", "BRG14", "BRG03", "BRG20",
        ];
        const namaBarang: readonly string[] = [
            "Tepung Terigu Segitiga",
            "Deterjen Bubuk Bersih",
            "Minyak Goreng Sawit 1L",
            "Air Mineral Galon 19L",
        ];
        const kategoriBarang: readonly string[] = [
            "Sembako",
            "Perlengkapan Rumah",
            "Sembako",
            "Minuman",
        ];
        const hargaBarang: readonly number[] = [
            13000, 19500, 35000, 20000,
        ];

        // Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
        const waktuTransaksi: string = "2026-11-09 10:30:00";

        // Akumulator rekapitulasi harian lintas sesi pelanggan
        let nomorSesi: number        = 0;
        let totalPelanggan: number   = 0;
        let totalOmsetHarian: number = 0;
        let lanjutSesi: number       = 1;

        // 3. Perulangan Multi-Sesi POS (do-while): minimal melayani 1 pelanggan
        do {
            nomorSesi++;

            // Buffer keranjang lokal per sesi: selalu di-reset agar data pembeli
            // sebelumnya tidak bocor/terbawa ke sesi pelanggan berikutnya.
            const keranjangPilihan: number[] = new Array<number>(MAX_KERANJANG).fill(0);
            const keranjangQty: number[]     = new Array<number>(MAX_KERANJANG).fill(0);
            const subtotalItem: number[]     = new Array<number>(MAX_KERANJANG).fill(0);
            let jumlahItem: number           = 0;

            // Tampilkan etalase produk warung memakai perulangan for
            // Komparasi C++: String.padEnd(n) adalah padanan std::left + std::setw(n),
            // sedangkan String.padStart(n) adalah padanan std::right + std::setw(n) di C++.
            process.stdout.write("\n=== ETALASE PRODUK " + NAMA_TOKO + " (SESI #" + nomorSesi + ") ===\n");
            cetakGarisPemisah();
            process.stdout.write(
                "No.".padEnd(5)
                + "Kode".padEnd(8)
                + "Nama Produk".padEnd(25)
                + "Kategori".padEnd(20)
                + "Harga".padStart(7)
                + "\n",
            );
            cetakGarisPemisah();

            for (let i: number = 0; i < JUMLAH_BARANG; i++) {
                process.stdout.write(
                    (String(i + 1) + ".").padEnd(5)
                    + kodeBarang[i].padEnd(8)
                    + namaBarang[i].padEnd(25)
                    + kategoriBarang[i].padEnd(20)
                    + "Rp "
                    + String(hargaBarang[i]).padStart(6)
                    + "\n",
                );
            }
            cetakGarisPemisah();

            // 4. Perulangan entri barang ke keranjang belanja (while)
            let lanjutBelanja: number = 1;
            process.stdout.write("\n--- Input Belanjaan Kasir (Sesi #" + nomorSesi + ") ---\n");

            while (lanjutBelanja === 1 && jumlahItem < MAX_KERANJANG) {
                process.stdout.write("Pilih Nomor Barang (1-" + JUMLAH_BARANG + ") : ");
                // Komparasi C++: Di Node.js pembacaan stdin bersifat asinkron (await),
                // berbeda dengan std::cin >> di C++ yang langsung memblokir thread.
                const rawPilihan: string | null = await bacaBaris();
                if (rawPilihan === null) {
                    process.exitCode = 1;
                    return;
                }
                const nomorPilihan: number | null = parseBilanganBulat(rawPilihan);
                if (nomorPilihan === null) {
                    process.stdout.write("[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!\n");
                    continue;
                }

                // Validasi rentang nomor menu agar indeks array tidak undefined
                if (nomorPilihan < 1 || nomorPilihan > JUMLAH_BARANG) {
                    process.stdout.write("[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai " + JUMLAH_BARANG + ".\n");
                    continue;
                }

                const indeksProduk: number = nomorPilihan - 1;
                let qtyInput: number = 0;
                process.stdout.write("Masukkan Kuantitas        : ");
                while (true) {
                    const rawQty: string | null = await bacaBaris();
                    if (rawQty === null) {
                        process.exitCode = 1;
                        return;
                    }
                    const parsedQty: number | null = parseBilanganBulat(rawQty);
                    if (parsedQty !== null && parsedQty > 0) {
                        qtyInput = parsedQty;
                        break;
                    }
                    process.stdout.write("[Peringatan]: Kuantitas pembelian minimal 1 unit!\n");
                    process.stdout.write("Masukkan Kuantitas        : ");
                }

                // Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
                keranjangPilihan[jumlahItem] = indeksProduk;
                keranjangQty[jumlahItem]     = qtyInput;
                subtotalItem[jumlahItem]     = hargaBarang[indeksProduk] * qtyInput;
                jumlahItem++;

                process.stdout.write("[Berhasil]: " + qtyInput + "x " + namaBarang[indeksProduk] + " masuk ke keranjang!\n");

                // Cek apakah kapasitas buffer keranjang masih tersedia
                if (jumlahItem < MAX_KERANJANG) {
                    process.stdout.write("\nTambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                    while (true) {
                        const rawLanjut: string | null = await bacaBaris();
                        if (rawLanjut === null) {
                            process.exitCode = 1;
                            return;
                        }
                        const parsedLanjut: number | null = parseBilanganBulat(rawLanjut);
                        if (parsedLanjut === 1 || parsedLanjut === 0) {
                            lanjutBelanja = parsedLanjut;
                            break;
                        }
                        process.stdout.write("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n");
                        process.stdout.write("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ");
                    }
                } else {
                    process.stdout.write("[Info]: Kapasitas keranjang penuh (" + MAX_KERANJANG + " item).\n");
                    lanjutBelanja = 0;
                }
            }

            // 5. Akumulasi total kotor & evaluasi diskon belanja
            let totalKotor: number = 0;
            for (let i: number = 0; i < jumlahItem; i++) {
                totalKotor += subtotalItem[i];
            }

            let diskon: number = 0;
            if (totalKotor >= BATAS_DISKON) {
                diskon = Math.trunc(totalKotor * PERSEN_DISKON);
            }
            const totalAkhir: number = totalKotor - diskon;

            process.stdout.write("\nTotal Tagihan Akhir : Rp " + totalAkhir + "\n");

            // 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
            let uangBayar: number = 0;
            process.stdout.write("Masukkan Uang Pembayaran (Rp) : ");
            while (true) {
                const rawBayar: string | null = await bacaBaris();
                if (rawBayar === null) {
                    process.exitCode = 1;
                    return;
                }
                const parsedBayar: number | null = parseBilanganBulat(rawBayar);
                if (parsedBayar === null) {
                    process.stdout.write("[Peringatan]: Nominal uang tidak valid! Masukkan angka.\n");
                } else if (parsedBayar < totalAkhir) {
                    process.stdout.write("[Peringatan]: Uang pembayaran kurang Rp " + (totalAkhir - parsedBayar) + "! Silakan masukkan nominal yang cukup.\n");
                } else {
                    uangBayar = parsedBayar;
                    break;
                }
                process.stdout.write("Masukkan Uang Pembayaran (Rp) : ");
            }

            const kembalian: number = uangBayar - totalAkhir;

            // Perbarui rekapitulasi harian setelah transaksi sah lunas
            totalPelanggan++;
            totalOmsetHarian += totalAkhir;

            // 7. Cetak Struk Pembelian Konsumen (lengkap dengan waktuTransaksi)
            const garisSama: string = "=".repeat(LEBAR_GARIS);
            process.stdout.write("\n");
            process.stdout.write(garisSama + "\n");
            process.stdout.write("                     STRUK PEMBELIAN KONSUMEN\n");
            process.stdout.write("                       " + NAMA_TOKO + "\n");
            process.stdout.write(garisSama + "\n");
            process.stdout.write("No. Sesi        : #" + nomorSesi + "\n");
            process.stdout.write("Waktu Transaksi : " + waktuTransaksi + "\n");
            process.stdout.write("Kasir Bertugas  : " + namaMahasiswa + " (NPM: " + npmMahasiswa + ")\n");
            cetakGarisPemisah();

            for (let i: number = 0; i < jumlahItem; i++) {
                const idx: number = keranjangPilihan[i];
                process.stdout.write(
                    (String(i + 1) + ".").padEnd(3)
                    + namaBarang[idx].padEnd(24)
                    + String(keranjangQty[i]).padStart(3)
                    + " x Rp "
                    + String(hargaBarang[idx]).padStart(6)
                    + " = Rp "
                    + String(subtotalItem[i]).padStart(7)
                    + "\n",
                );
            }
            cetakGarisPemisah();

            process.stdout.write("Total Belanja Kotor".padEnd(50) + ": Rp " + String(totalKotor).padStart(8) + "\n");
            process.stdout.write("Diskon Belanja (10% jika >= Rp 100000)".padEnd(50) + ": Rp " + String(diskon).padStart(8) + "\n");
            cetakGarisPemisah();
            process.stdout.write("Total Tagihan Akhir".padEnd(50) + ": Rp " + String(totalAkhir).padStart(8) + "\n");
            process.stdout.write("Uang Pembayaran".padEnd(50) + ": Rp " + String(uangBayar).padStart(8) + "\n");
            process.stdout.write("Uang Kembalian".padEnd(50) + ": Rp " + String(kembalian).padStart(8) + "\n");
            process.stdout.write(garisSama + "\n");

            // 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
            process.stdout.write("\nLayani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
            while (true) {
                const rawSesi: string | null = await bacaBaris();
                if (rawSesi === null) {
                    process.exitCode = 1;
                    return;
                }
                const parsedSesi: number | null = parseBilanganBulat(rawSesi);
                if (parsedSesi === 1 || parsedSesi === 0) {
                    lanjutSesi = parsedSesi;
                    break;
                }
                process.stdout.write("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).\n");
                process.stdout.write("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ");
            }
        } while (lanjutSesi === 1);

        // 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
        process.stdout.write("\n");
        cetakGarisPemisah();
        process.stdout.write("              REKAPITULASI PENJUALAN HARIAN KASIR\n");
        cetakGarisPemisah();
        process.stdout.write("Total Pelanggan Dilayani".padEnd(45) + ": " + totalPelanggan + " transaksi\n");
        process.stdout.write("Total Omset Penjualan Harian".padEnd(45) + ": Rp " + totalOmsetHarian + "\n");
        cetakGarisPemisah();

        // 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
        tampilkanFooterProgram();
    } finally {
        // Pastikan interface readline selalu ditutup agar proses Node.js langsung selesai bersih
        if (rl !== null) {
            rl.close();
            rl = null;
        }
    }
}

main().catch((err: unknown): void => {
    if (rl !== null) {
        rl.close();
        rl = null;
    }
    console.error("[Error Fatal]: Terjadi kegagalan eksekusi:", err);
    process.exitCode = 1;
});

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *       |
 *       v
 *    Panggil tampilkanHeaderProgram() -> Cetak banner + identitas Aturan 12
 *       |
 *       v
 *    Inisialisasi rl (node:readline) + 4 array paralel (kodeBarang, namaBarang,
 *    kategoriBarang, hargaBarang) + waktuTransaksi + accumulator harian
 *       |
 *       v
 *    +-> [Loop Sesi Pelanggan: do-while (lanjutSesi === 1)]
 *    |      |-> Reset buffer keranjang sesi (keranjangPilihan, qty, subtotal)
 *    |      |-> Cetak tabel etalase 4 item via loop 'for'
 *    |      |-> [Loop Keranjang: while (lanjutBelanja === 1)]
 *    |      |      |-> Input & validasi nomor barang (1..4) via await bacaBaris()
 *    |      |      |-> Input & validasi kuantitas (minimal 1)
 *    |      |      |-> Hitung subtotalItem & konfirmasi tambah barang (1/0)
 *    |      |-> Akumulasi totalKotor -> Evaluasi diskon 10% (>= 100000)
 *    |      |-> [Loop Pembayaran: while (uangBayar < totalAkhir)]
 *    |      |-> Hitung kembalian & tambah totalPelanggan + totalOmsetHarian
 *    |      |-> Cetak Struk Belanja lengkap dengan waktuTransaksi
 *    |      |-> Konfirmasi lanjut sesi berikutnya (1/0)
 *    +------+
 *       | (lanjutSesi === 0)
 *       v
 *    Cetak Rekapitulasi Penjualan Harian Kasir
 *       |
 *       v
 *    Panggil tampilkanFooterProgram() -> Cetak garansi 1x24 jam + identitas
 *       |
 *       v
 *    [finally: rl.close()] -> [Selesai: exit code 0]
 *
 * 2. PENDALAMAN PUSTAKA, RUNTIME & PEMBEDA BAHASA TYPESCRIPT VS C++:
 *    - Modul 'node:readline' & Async/Await (Event Loop):
 *      C++ bersifat sinkron (std::cin >> menghentikan eksekusi hingga tombol
 *      Enter ditekan). Node.js/TypeScript memakai arsitektur Event Loop non-blocking,
 *      sehingga membaca keyboard perlu membungkus 'process.stdin' dengan
 *      readline.createInterface() lalu mengkonsumsi baris via AsyncIterator + await.
 *    - TypeScript Static Typing (Strict Types):
 *      TypeScript menambahkan tipe statis (: string, : number, : void, Promise<void>,
 *      readonly string[]) di atas JavaScript. Error salah tipe atau null pointer
 *      terdeteksi sebelum program dijalankan. Di industri, TS + React / Electron
 *      menjadi standar utama sistem POS web & desktop modern.
 *    - Pemformatan Tabel Tanpa Manipulator Stream:
 *      C++ memakai std::setw / std::left / std::right yang mengubah state std::cout.
 *      TypeScript memakai String.padEnd(n) dan String.padStart(n) yang mengembalikan
 *      string baru sehingga tidak ada risiko state format "bocor" ke baris berikutnya.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menutup rl.close() di blok finally dan main().catch(...):
 *      Menyebabkan handle stdin menggantung sehingga Node.js tidak mau keluar
 *      meskipun seluruh instruksi sudah selesai dieksekusi.
 *    - Menggunakan Number("") atau parseInt("12abc", 10) tanpa validasi regex:
 *      Di JS/TS, Number("") menghasilkan 0 (dianggap angka valid!) dan
 *      parseInt("12abc", 10) menghasilkan 12. Regex /^[+-]?\d+$/ mencegah celah ini.
 *    - Membandingkan angka dengan '==' alih-alih '===':
 *      Selalu gunakan strict equality '===' agar tidak terjadi konversi tipe diam-diam.
 * ============================================================================
 */
