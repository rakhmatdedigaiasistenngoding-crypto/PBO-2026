/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi TypeScript
 * Bahasa       : TypeScript (JavaScript dengan Strict Static Typing)
 * Target UI    : React / Angular / Electron POS (Frontend & Desktop Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
 * terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
 * EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
 * 1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
 *    kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
 * 2. Validasi kuantitas pembelian ('while (qtyInput <= 0)') agar kasir tidak
 *    lolos menginput angka nol atau negatif.
 * 3. Validasi pembayaran tunai bertingkat ('while (uangBayar < totalTagihanAkhir)')
 *    untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
 * 4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
 * 5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.
 *
 * JEMBATAN PEMAHAMAN C++ KE TYPESCRIPT (KOMPARASI SINTAKS - ATURAN 13):
 * 1. Type Safety & Deklarasi Variabel:
 *    Sama seperti C++ yang bersifat 'statically typed', TypeScript memeriksa
 *    tipe data sejak sebelum dijalankan ('const namaPengembang: string',
 *    'let uangBayar: number', 'const hargaBarang: number[]').
 * 2. Output Konsol ('console.log' / 'process.stdout.write' vs 'cout <<'):
 *    Di C++, pencetakan memakai 'cout << ... << endl;'. Di TypeScript/Node.js,
 *    'console.log(...)' otomatis menambah baris baru (setara 'endl'), sedangkan
 *    'process.stdout.write(...)' mencetak tanpa newline agar kursor input
 *    tetap menunggu di baris yang sama.
 * 3. Input Terminal Asinkron ('readline' + 'async/await' vs 'cin >>'):
 *    C++ memakai 'cin >>' yang memblokir eksekusi secara sinkron. Node.js
 *    berbasis event-loop non-blocking, sehingga kita membungkus modul bawaan
 *    'readline' dengan 'Symbol.asyncIterator' di dalam 'main()' agar alur
 *    perulangan 'while' tetap terbaca sekuensial seperti C++ tanpa callback rumit.
 * 4. Format Kolom Tabel ('padEnd' vs 'setw' + 'left'):
 *    Alih-alih memakai '#include <iomanip>' ('left << setw(25)'), TypeScript
 *    cukup memanggil method bawaan string '.padEnd(25)'.
 *
 * Naming Conventions (TYPESCRIPT OFFICIAL STYLE GUIDE & KOMPROMI ATURAN 12):
 * - Berdasarkan TypeScript Official Style Guide:
 *   1. Variabel lokal, parameter, dan fungsi wajib menggunakan 'camelCase'
 *      (contoh: 'jumlahItemTerpilih', 'totalBelanjaKotor', 'uangBayar').
 *   2. Konstanta konfigurasi global memakai 'UPPER_SNAKE_CASE'
 *      (contoh: 'JUMLAH_BARANG', 'MAX_KERANJANG').
 *   3. Interface, Type Alias, dan Class (nanti di Versi 3a) memakai 'PascalCase'.
 * - Kompromi Aturan 12: Variabel identitas template ('namaPengembang',
 *   'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa', 'versiProgram') memakai
 *   'const ...: string' dengan gaya 'camelCase' agar konsisten dengan kontrak
 *   template lintas 9 bahasa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
 * - Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
 *   BRG01, BRG14) dalam urutan non-sekuensial.
 * - Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya secara mandiri pada tugas praktikum.
 * - Paradigma masih PROSEDURAL murni di dalam 'main()' (BELUM memakai Class OOP).
 * ============================================================================
 */

// Modul bawaan Node.js untuk membaca aliran input/output terminal secara asinkron
import * as readline from "readline";

// Membuat antarmuka pembaca baris terminal yang terhubung ke stdin & stdout
const rl: readline.Interface = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false
});

// Mengubah stream readline menjadi AsyncIterator agar bisa di-'await' per baris
const inputIterator: AsyncIterableIterator<string> = rl[Symbol.asyncIterator]();

// Helper input: mengembalikan string hasil trim, atau 'null' saat stream mencapai EOF
async function inputPrompt(pertanyaan: string): Promise<string | null> {
    process.stdout.write(pertanyaan);
    const line: IteratorResult<string> = await inputIterator.next();
    if (line.done) {
        return null;
    }
    return line.value.trim();
}

// Helper parsing integer ketat: mencegah bug parseInt("12abc") atau Number("") === 0
function parseIntegerStrict(raw: string): number | null {
    if (!/^-?\d+$/.test(raw)) {
        return null;
    }
    const parsed: number = Number.parseInt(raw, 10);
    return Number.isSafeInteger(parsed) ? parsed : null;
}

async function main(): Promise<void> {
    try {
        // ====================================================================
        // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
        // ====================================================================
        const namaPengembang: string = "Rakhmat Dedi G";
        const namaMahasiswa: string = "Budi Santoso";
        const npmMahasiswa: string = "22081010099";
        const kelasMahasiswa: string = "IF-26-PBO";
        const versiProgram: string = "Versi 1d20";

        // ====================================================================
        // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
        // ====================================================================
        // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
        // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
        const JUMLAH_BARANG: number = 4;

        // Matriks Array 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
        const katalogBarang: string[][] = [
            ["BRG03", "Minyak Goreng Sawit", "Sembako"],
            ["BRG08", "Susu Kental Manis", "Minuman"],
            ["BRG01", "Beras Ramos", "Sembako"],
            ["BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga"]
        ];

        // Array 1D paralel untuk harga satuan barang (dalam Rupiah)
        const hargaBarang: number[] = [
            35000, // Harga BRG03 - Minyak Goreng Sawit
            12500, // Harga BRG08 - Susu Kental Manis
            75000, // Harga BRG01 - Beras Ramos
            19500  // Harga BRG14 - Deterjen Bubuk Bersih
        ];

        // ====================================================================
        // 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
        // ====================================================================
        console.log("======================================================================");
        console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR ${versiProgram}`);
        console.log("Praktikum Pemrograman Berorientasi Objek 2026/2027");
        console.log("----------------------------------------------------------------------");
        console.log(`Pengembang : ${namaPengembang}`);
        console.log(`Kelas      : ${kelasMahasiswa}`);
        console.log(`NPM        : ${npmMahasiswa}`);
        console.log(`Nama       : ${namaMahasiswa}`);
        console.log("======================================================================");
        console.log();

        // ====================================================================
        // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
        // ====================================================================
        // 'for' tetap ideal di sini karena jumlah master etalase sudah pasti = 4.
        console.log("DAFTAR PRODUK PILIHAN DI ETALASE:");
        console.log("----------------------------------------------------------------------");
        console.log(
            "No".padEnd(4) +
            "Kode".padEnd(8) +
            "Nama Produk".padEnd(25) +
            "Kategori".padEnd(15) +
            "Harga Satuan"
        );
        console.log("----------------------------------------------------------------------");

        for (let i: number = 0; i < JUMLAH_BARANG; i++) {
            console.log(
                String(i + 1).padEnd(4) +
                katalogBarang[i][0].padEnd(8) +
                katalogBarang[i][1].padEnd(25) +
                katalogBarang[i][2].padEnd(15) +
                `Rp ${hargaBarang[i]}`
            );
        }
        console.log("----------------------------------------------------------------------");
        console.log(`[Info]: ${JUMLAH_BARANG} Produk berhasil dimuat ke etalase secara otomatis.`);
        console.log();

        // ====================================================================
        // 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
        // ====================================================================
        // Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
        // kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
        const MAX_KERANJANG: number = 10;
        const keranjangPilihan: number[] = new Array<number>(MAX_KERANJANG).fill(0);
        const keranjangQty: number[] = new Array<number>(MAX_KERANJANG).fill(0);
        const subtotalItem: number[] = new Array<number>(MAX_KERANJANG).fill(0);

        let jumlahItemTerpilih: number = 0;
        let tambahLagi: string = "Y";

        console.log("--- INPUT TRANSAKSI KERANJANG BELANJA ---");
        while ((tambahLagi === "Y" || tambahLagi === "y") && (jumlahItemTerpilih < MAX_KERANJANG)) {
            const rawPilihan: string | null = await inputPrompt(
                `Pilih Nomor Barang di Etalase (1-${JUMLAH_BARANG}) : `
            );
            if (rawPilihan === null) {
                console.log("\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.");
                break;
            }

            const parsedPilihan: number | null = parseIntegerStrict(rawPilihan);
            if (parsedPilihan === null) {
                console.log("[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.");
                continue;
            }

            const nomorPilihan: number = parsedPilihan;

            // Cek apakah nomor barang berada pada rentang etalase yang sah
            if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_BARANG) {
                const idx: number = nomorPilihan - 1; // Konversi 1-based user ke 0-based index

                // Validasi Kuantitas Positif via 'while' (Sanity Check)
                // Kondisi diuji di awal: selama qtyInput <= 0, kasir dikunci input ulang
                let qtyInput: number = 0;
                while (qtyInput <= 0) {
                    const rawQty: string | null = await inputPrompt(
                        `Jumlah Beli ${katalogBarang[idx][1]} : `
                    );
                    if (rawQty === null) {
                        console.log("\n[Info]: Input berakhir (EOF). Transaksi dihentikan.");
                        process.exitCode = 1;
                        return;
                    }

                    const parsedQty: number | null = parseIntegerStrict(rawQty);
                    if (parsedQty === null) {
                        qtyInput = 0;
                        console.log("[Peringatan]: Kuantitas harus berupa angka bulat positif!");
                        continue;
                    }

                    qtyInput = parsedQty;
                    if (qtyInput <= 0) {
                        console.log("[Peringatan]: Kuantitas harus minimal 1!");
                    }
                }

                // Simpan transaksi item yang valid ke slot aktif keranjang
                keranjangPilihan[jumlahItemTerpilih] = idx;
                keranjangQty[jumlahItemTerpilih] = qtyInput;
                jumlahItemTerpilih++;

                // Tanya konfirmasi tambah barang jika kapasitas buffer masih tersedia
                if (jumlahItemTerpilih < MAX_KERANJANG) {
                    const rawLagi: string | null = await inputPrompt(
                        "Tambah barang belanjaan lagi? (Y/T) : "
                    );
                    if (rawLagi === null) {
                        console.log("\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran.");
                        tambahLagi = "T";
                    } else {
                        tambahLagi = rawLagi.length > 0 ? rawLagi[0] : "T";
                    }
                    console.log();
                } else {
                    console.log(
                        `[Info]: Keranjang belanja telah mencapai batas maksimum (${MAX_KERANJANG} item)!`
                    );
                    tambahLagi = "T";
                }
            } else {
                console.log("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.");
            }
        }

        // Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
        if (jumlahItemTerpilih === 0) {
            console.log("[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan.");
            console.log("======================================================================");
            console.log(`PROGRAM TRANSAKSI SELESAI (${versiProgram})`);
            console.log(`Pengembang     : ${namaPengembang}`);
            console.log(`Kasir Bertugas : ${namaMahasiswa} (${npmMahasiswa}) - Kelas: ${kelasMahasiswa}`);
            console.log("======================================================================");
            return;
        }

        console.log(
            `[Info]: Pengisian keranjang belanja selesai. Total ${jumlahItemTerpilih} jenis barang dipilih.`
        );
        console.log();

        // ====================================================================
        // 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
        // ====================================================================
        let totalBelanjaKotor: number = 0; // Accumulator untuk menjumlahkan seluruh subtotal
        for (let j: number = 0; j < jumlahItemTerpilih; j++) {
            const idx: number = keranjangPilihan[j];
            subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
            totalBelanjaKotor += subtotalItem[j];
        }

        // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
        let diskonBelanja: number = 0;
        if (totalBelanjaKotor >= 100000) {
            diskonBelanja = Math.trunc(totalBelanjaKotor * 0.05 + 0.5);
        }
        const totalTagihanAkhir: number = totalBelanjaKotor - diskonBelanja;

        // ====================================================================
        // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
        // ====================================================================
        console.log("======================================================================");
        console.log(`Total Tagihan Kotor   : Rp ${totalBelanjaKotor}`);
        console.log(`Potongan Diskon (5%)  : Rp ${diskonBelanja}`);
        console.log(`Total Tagihan Akhir   : Rp ${totalTagihanAkhir}`);
        console.log("======================================================================");

        let uangBayar: number = 0;
        let inputBayarValid: boolean = false;
        while (!inputBayarValid) {
            const rawBayar: string | null = await inputPrompt("Masukkan Uang Tunai   : Rp ");
            if (rawBayar === null) {
                console.log("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                process.exitCode = 1;
                return;
            }

            const parsedBayar: number | null = parseIntegerStrict(rawBayar);
            if (parsedBayar !== null) {
                uangBayar = parsedBayar;
                inputBayarValid = true;
            } else {
                console.log("[Peringatan]: Nominal uang tunai harus berupa angka!");
            }
        }

        // Selama uang tunai masih kurang dari total tagihan, tolak & tagih ulang
        while (uangBayar < totalTagihanAkhir) {
            const kekurangan: number = totalTagihanAkhir - uangBayar;
            console.log(
                `[Peringatan]: Uang pembayaran kurang Rp ${kekurangan}! ` +
                `Total tagihan: Rp ${totalTagihanAkhir}.`
            );
            const rawBayarUlang: string | null = await inputPrompt(
                "Silakan masukkan nominal uang yang mencukupi: Rp "
            );
            if (rawBayarUlang === null) {
                console.log("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                process.exitCode = 1;
                return;
            }

            const parsedBayarUlang: number | null = parseIntegerStrict(rawBayarUlang);
            if (parsedBayarUlang === null) {
                uangBayar = 0;
                console.log("[Peringatan]: Nominal uang tunai harus berupa angka!");
            } else {
                uangBayar = parsedBayarUlang;
            }
        }

        const uangKembalian: number = uangBayar - totalTagihanAkhir;
        console.log();

        // ====================================================================
        // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
        // ====================================================================
        console.log("======================================================================");
        console.log("                     STRUK PEMBELIAN KONSUMEN");
        console.log("                       WARUNG MAKMUR JAYA");
        console.log(`                    Kasir : ${namaPengembang}`);
        console.log("======================================================================");
        console.log(
            "No".padEnd(4) +
            "Nama Produk".padEnd(25) +
            "Harga Satuan".padEnd(15) +
            "Qty".padEnd(6) +
            "Subtotal"
        );
        console.log("----------------------------------------------------------------------");

        for (let j: number = 0; j < jumlahItemTerpilih; j++) {
            const idx: number = keranjangPilihan[j];
            console.log(
                String(j + 1).padEnd(4) +
                katalogBarang[idx][1].padEnd(25) +
                "Rp " + String(hargaBarang[idx]).padEnd(12) +
                String(keranjangQty[j]).padEnd(6) +
                `Rp ${subtotalItem[j]}`
            );
        }

        console.log("----------------------------------------------------------------------");
        console.log(`${"Total Belanja Kotor".padEnd(29)}: Rp ${totalBelanjaKotor}`);
        console.log(`${"Diskon Belanja (5%)".padEnd(29)}: Rp ${diskonBelanja}`);
        console.log(`${"Total Tagihan Akhir".padEnd(29)}: Rp ${totalTagihanAkhir}`);
        console.log("----------------------------------------------------------------------");
        console.log(`${"Uang Tunai Diserahkan".padEnd(29)}: Rp ${uangBayar}`);
        console.log(`${"Uang Kembalian".padEnd(29)}: Rp ${uangKembalian}`);
        console.log("======================================================================");
        console.log();

        // ====================================================================
        // 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
        // ====================================================================
        console.log("======================================================================");
        console.log(`PROGRAM TRANSAKSI SELESAI (${versiProgram})`);
        console.log("Terima kasih telah berbelanja di Warung Makmur Jaya!");
        console.log(`Pengembang     : ${namaPengembang}`);
        console.log(`Kasir Bertugas : ${namaMahasiswa} (${npmMahasiswa}) - Kelas: ${kelasMahasiswa}`);
        console.log("======================================================================");
    } finally {
        // Selalu tutup interface readline agar event loop Node.js berhenti bersih
        rl.close();
    }
}

main().catch((err: unknown): void => {
    console.error("[Fatal Error]: Terjadi kesalahan runtime tak terduga:", err);
    rl.close();
    process.exitCode = 1;
});

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
 *    [Inisialisasi Identitas & 4 Master Produk]
 *      -> [Cetak Header & Etalase via 'for']
 *      -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
 *           |-- [Validasi Nomor Barang 1..4]
 *           '-- [Loop Validasi Kuantitas 'while (qtyInput <= 0)']
 *      -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
 *      -> [Loop Validasi Pembayaran 'while (uangBayar < totalTagihanAkhir)']
 *      -> [Cetak Struk Belanja via 'for' (sebanyak jumlahItemTerpilih)]
 *      -> [Cetak Footer Identitas & Tutup Stream 'rl.close()']
 *
 * 2. DEEP-DIVE PUSTAKA, STRICT TYPING, & PEMBEDA TYPESCRIPT VS C++ (ATURAN 21):
 *    - Modul 'readline' + 'Symbol.asyncIterator' & 'finally { rl.close(); }':
 *      Di Node.js, 'readline.createInterface()' membuka listener pada 'process.stdin'.
 *      Selama 'rl' masih terbuka, proses Node.js tidak akan keluar meski 'main()'
 *      sudah selesai. Membungkus 'main()' dengan blok 'try ... finally { rl.close(); }'
 *      serta 'main().catch(...)' menjamin tidak ada resource handle yang menggantung
 *      baik saat transaksi sukses, batal EOF, maupun error tak terduga.
 *    - Union Type 'string | null' & 'number | null' (Strict Null Checks):
 *      Berbeda dengan C++ yang memakai penanda flag 'cin.eof()' / 'cin.fail()',
 *      TypeScript memanfaatkan union type 'string | null' untuk membedakan input
 *      string kosong vs EOF ('line.done === true'), serta memaksa pengecekan
 *      '=== null' sebelum nilai diproses.
 *    - Helper 'parseIntegerStrict()' vs 'parseInt()' / 'Number()':
 *      Fungsi bawaan JS 'Number("")' bernilai '0' dan 'parseInt("12abc", 10)'
 *      bernilai '12'. Memvalidasi dulu dengan regex '/^-?\d+$/' memastikan hanya
 *      bilangan bulat murni yang lolos, setara validasi input numerik di C++.
 *    - Perbedaan Terminologi Prosedural vs PBO (Aturan 13):
 *      Pada Versi 1d20 ini, data masih berupa variabel/array berdiri sendiri
 *      ('katalogBarang', 'hargaBarang') dan seluruh logika berada di fungsi
 *      prosedural 'main()'. Nantinya di Versi 3a, variabel tersebut berubah
 *      istilah menjadi Property/Field dan fungsi menjadi Method di dalam Class.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa memanggil 'rl.close()' setelah loop selesai: terminal terlihat
 *      selesai mencetak footer namun kursor menggantung (program tidak exit).
 *    - Mengembalikan string kosong '""' saat 'line.done === true' (EOF): akan
 *      memicu infinite loop pada 'while (qtyInput <= 0)' atau 'while (!inputBayarValid)'
 *      ketika dijalankan lewat pengujian otomatis (piped stdin).
 *    - Memakai '==' alih-alih '===' atau lupa 'await' di depan 'inputPrompt(...)':
 *      tanpa 'await', variabel menerima objek 'Promise' bukan 'string | null'.
 * ============================================================================
 */
