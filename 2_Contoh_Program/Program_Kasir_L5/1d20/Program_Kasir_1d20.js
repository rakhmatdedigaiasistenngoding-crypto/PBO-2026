/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi JavaScript
 * Bahasa       : JavaScript (ECMAScript / Node.js Runtime)
 * Target UI    : React / React Native / Electron POS (Web, Mobile, & Desktop)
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
 * JEMBATAN PEMAHAMAN C++ KE JAVASCRIPT (KOMPARASI SINTAKS - ATURAN 13):
 * 1. Dynamic Typing vs Static Typing:
 *    Di C++, setiap variabel wajib diawali tipe datanya ('int', 'string', 'bool').
 *    JavaScript bersifat 'dynamically typed', sehingga cukup memakai 'const'
 *    (nilai tetap) atau 'let' (nilai berubah). Tipe data melekat pada nilainya
 *    saat runtime, namun tetap kita jaga konsisten agar aman seperti C++.
 * 2. Output Konsol ('console.log' / 'process.stdout.write' vs 'cout <<'):
 *    Di C++, pencetakan memakai 'cout << ... << endl;'. Di JavaScript (Node.js),
 *    'console.log(...)' otomatis menambah baris baru (setara 'endl'), sedangkan
 *    'process.stdout.write(...)' mencetak tanpa newline agar input berada di
 *    baris yang sama dengan pertanyaannya.
 * 3. Input Terminal Asinkron ('readline' + 'async/await' vs 'cin >>'):
 *    C++ memakai 'cin >>' secara sinkron (blocking). Node.js bekerja secara
 *    non-blocking event loop, sehingga modul bawaan 'readline' digabungkan
 *    dengan 'Symbol.asyncIterator' dan 'await' di dalam 'main()' agar alur
 *    perulangan 'while' tetap linear dan mudah dipahami seperti C++.
 * 4. Format Kolom Tabel ('padEnd' vs 'setw' + 'left'):
 *    Alih-alih memakai '#include <iomanip>' ('left << setw(25)'), JavaScript
 *    cukup memanggil method bawaan string '.padEnd(25)'.
 *
 * Naming Conventions (AIRBNB / MDN JAVASCRIPT GUIDELINES & KOMPROMI ATURAN 12):
 * - Berdasarkan pedoman industri JavaScript (Airbnb & MDN Style Guide):
 *   1. Variabel lokal, parameter, dan fungsi wajib menggunakan 'camelCase'
 *      (contoh: 'jumlahItemTerpilih', 'totalBelanjaKotor', 'uangBayar').
 *   2. Konstanta konfigurasi global memakai 'UPPER_SNAKE_CASE'
 *      (contoh: 'JUMLAH_BARANG', 'MAX_KERANJANG').
 *   3. Class (nanti di Versi 3a) menggunakan 'PascalCase'.
 * - Kompromi Aturan 12: Variabel identitas template ('namaPengembang',
 *   'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa', 'versiProgram') memakai
 *   'const' dengan gaya 'camelCase' agar seragam dengan kontrak template lintas
 *   9 bahasa pemrograman.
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

// Modul bawaan Node.js untuk mengelola aliran input/output terminal secara asinkron
const readline = require("readline");

// Membuat antarmuka pembaca baris terminal yang terhubung ke stdin & stdout
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false
});

// Mengubah stream readline menjadi AsyncIterator agar bisa di-'await' per baris
const inputIterator = rl[Symbol.asyncIterator]();

// Helper input: mengembalikan string hasil trim, atau 'null' saat stream mencapai EOF
async function inputPrompt(pertanyaan) {
    process.stdout.write(pertanyaan);
    const line = await inputIterator.next();
    if (line.done) {
        return null;
    }
    return line.value.trim();
}

// Helper parsing integer ketat: mencegah jebakan JS Number("") === 0 atau parseInt("12abc")
function parseIntegerStrict(raw) {
    if (!/^-?\d+$/.test(raw)) {
        return null;
    }
    const parsed = Number.parseInt(raw, 10);
    return Number.isSafeInteger(parsed) ? parsed : null;
}

async function main() {
    try {
        // ====================================================================
        // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
        // ====================================================================
        const namaPengembang = "Rakhmat Dedi G";
        const namaMahasiswa = "Budi Santoso";
        const npmMahasiswa = "22081010099";
        const kelasMahasiswa = "IF-26-PBO";
        const versiProgram = "Versi 1d20";

        // ====================================================================
        // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
        // ====================================================================
        // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
        // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
        const JUMLAH_BARANG = 4;

        // Matriks Array 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
        const katalogBarang = [
            ["BRG03", "Minyak Goreng Sawit", "Sembako"],
            ["BRG08", "Susu Kental Manis", "Minuman"],
            ["BRG01", "Beras Ramos", "Sembako"],
            ["BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga"]
        ];

        // Array 1D paralel untuk harga satuan barang (dalam Rupiah)
        const hargaBarang = [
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
        // 'for' tetap pas di sini karena jumlah master etalase sudah pasti = 4.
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

        for (let i = 0; i < JUMLAH_BARANG; i++) {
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
        const MAX_KERANJANG = 10;
        const keranjangPilihan = new Array(MAX_KERANJANG).fill(0);
        const keranjangQty = new Array(MAX_KERANJANG).fill(0);
        const subtotalItem = new Array(MAX_KERANJANG).fill(0);

        let jumlahItemTerpilih = 0;
        let tambahLagi = "Y";

        console.log("--- INPUT TRANSAKSI KERANJANG BELANJA ---");
        while ((tambahLagi === "Y" || tambahLagi === "y") && (jumlahItemTerpilih < MAX_KERANJANG)) {
            const rawPilihan = await inputPrompt(
                `Pilih Nomor Barang di Etalase (1-${JUMLAH_BARANG}) : `
            );
            if (rawPilihan === null) {
                console.log("\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.");
                break;
            }

            const parsedPilihan = parseIntegerStrict(rawPilihan);
            if (parsedPilihan === null) {
                console.log("[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.");
                continue;
            }

            const nomorPilihan = parsedPilihan;

            // Cek apakah nomor barang berada pada rentang etalase yang sah
            if (nomorPilihan >= 1 && nomorPilihan <= JUMLAH_BARANG) {
                const idx = nomorPilihan - 1; // Konversi 1-based user ke 0-based index

                // Validasi Kuantitas Positif via 'while' (Sanity Check)
                // Kondisi diuji di awal: selama qtyInput <= 0, kasir dikunci input ulang
                let qtyInput = 0;
                while (qtyInput <= 0) {
                    const rawQty = await inputPrompt(
                        `Jumlah Beli ${katalogBarang[idx][1]} : `
                    );
                    if (rawQty === null) {
                        console.log("\n[Info]: Input berakhir (EOF). Transaksi dihentikan.");
                        process.exitCode = 1;
                        return;
                    }

                    const parsedQty = parseIntegerStrict(rawQty);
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
                    const rawLagi = await inputPrompt(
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
        let totalBelanjaKotor = 0; // Accumulator untuk menjumlahkan seluruh subtotal
        for (let j = 0; j < jumlahItemTerpilih; j++) {
            const idx = keranjangPilihan[j];
            subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
            totalBelanjaKotor += subtotalItem[j];
        }

        // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
        let diskonBelanja = 0;
        if (totalBelanjaKotor >= 100000) {
            diskonBelanja = Math.trunc(totalBelanjaKotor * 0.05 + 0.5);
        }
        const totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

        // ====================================================================
        // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
        // ====================================================================
        console.log("======================================================================");
        console.log(`Total Tagihan Kotor   : Rp ${totalBelanjaKotor}`);
        console.log(`Potongan Diskon (5%)  : Rp ${diskonBelanja}`);
        console.log(`Total Tagihan Akhir   : Rp ${totalTagihanAkhir}`);
        console.log("======================================================================");

        let uangBayar = 0;
        let inputBayarValid = false;
        while (!inputBayarValid) {
            const rawBayar = await inputPrompt("Masukkan Uang Tunai   : Rp ");
            if (rawBayar === null) {
                console.log("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                process.exitCode = 1;
                return;
            }

            const parsedBayar = parseIntegerStrict(rawBayar);
            if (parsedBayar !== null) {
                uangBayar = parsedBayar;
                inputBayarValid = true;
            } else {
                console.log("[Peringatan]: Nominal uang tunai harus berupa angka!");
            }
        }

        // Selama uang tunai masih kurang dari total tagihan, tolak & tagih ulang
        while (uangBayar < totalTagihanAkhir) {
            const kekurangan = totalTagihanAkhir - uangBayar;
            console.log(
                `[Peringatan]: Uang pembayaran kurang Rp ${kekurangan}! ` +
                `Total tagihan: Rp ${totalTagihanAkhir}.`
            );
            const rawBayarUlang = await inputPrompt(
                "Silakan masukkan nominal uang yang mencukupi: Rp "
            );
            if (rawBayarUlang === null) {
                console.log("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.");
                process.exitCode = 1;
                return;
            }

            const parsedBayarUlang = parseIntegerStrict(rawBayarUlang);
            if (parsedBayarUlang === null) {
                uangBayar = 0;
                console.log("[Peringatan]: Nominal uang tunai harus berupa angka!");
            } else {
                uangBayar = parsedBayarUlang;
            }
        }

        const uangKembalian = uangBayar - totalTagihanAkhir;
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

        for (let j = 0; j < jumlahItemTerpilih; j++) {
            const idx = keranjangPilihan[j];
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

main().catch((err) => {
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
 * 2. DEEP-DIVE PUSTAKA, EVENT LOOP, & PEMBEDA JAVASCRIPT VS C++ (ATURAN 21):
 *    - Modul 'readline' + 'Symbol.asyncIterator' & 'finally { rl.close(); }':
 *      Di Node.js, 'readline.createInterface()' memasang listener aktif pada
 *      'process.stdin'. Jika tidak ditutup dengan 'rl.close()', proses Node.js
 *      akan tetap hidup menunggu input. Kombinasi 'try ... finally { rl.close(); }'
 *      di dalam 'main()' serta penutupan di 'main().catch(...)' memastikan
 *      tidak ada handle yang tertinggal saat sukses maupun saat error/EOF.
 *    - Jebakan Konversi Tipe Dinamis JavaScript ('Number("")', 'parseInt("12a")'):
 *      Tidak seperti C++ yang langsung gagal saat membaca huruf ke 'int',
 *      JavaScript memiliki konversi otomatis yang terlalu permisif: 'Number("")'
 *      menghasilkan '0', dan 'parseInt("12abc", 10)' menghasilkan '12'. Karena
 *      itu dibuat helper 'parseIntegerStrict()' berbasis regex '/^-?\d+$/' agar
 *      input kotor ditolak secara tegas.
 *    - Perbedaan Terminologi Prosedural vs PBO (Aturan 13):
 *      Pada Versi 1d20 ini, data masih berupa variabel/array berdiri sendiri
 *      ('katalogBarang', 'hargaBarang') dan seluruh logika berada di fungsi
 *      prosedural 'main()'. Nantinya di Versi 3a, variabel tersebut berubah
 *      istilah menjadi Property dan fungsi menjadi Method di dalam Class.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa memanggil 'rl.close()' setelah loop selesai: program tidak mau
 *      kembali ke prompt terminal meskipun seluruh struk sudah tercetak.
 *    - Lupa menuliskan 'await' saat memanggil 'inputPrompt(...)': variabel akan
 *      berisi objek '[object Promise]' sehingga seluruh validasi angka gagal.
 *    - Memakai operator '==' alih-alih '===': di JS, '"" == 0' bernilai 'true'!
 *      Selalu gunakan '===' untuk perbandingan yang aman dan bebas kejutan.
 * ============================================================================
 */
