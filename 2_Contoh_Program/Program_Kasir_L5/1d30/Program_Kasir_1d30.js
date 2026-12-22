/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d30 (Sesi Kasir Berulang via 'do-while' & Rekapitulasi Shift) - Edisi JavaScript
 * Bahasa       : JavaScript (Node.js Engine & Web Ecosystem)
 * Target UI    : React (Web) / React Native (Mobile) / Electron (Desktop POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari transaksi
 * tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
 * 1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
 *    'do { ... } while (lanjutSesi === 1);' agar kasir minimal melayani 1
 *    pelanggan sebelum ditanya apakah ingin lanjut ke pelanggan berikutnya.
 * 2. Melakukan State Reset di awal setiap putaran 'do' sehingga keranjang,
 *    subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
 * 3. Menyediakan akumulator harian (totalPelanggan & totalPendapatanKasir)
 *    di luar loop 'do-while' untuk mencetak Laporan Rekapitulasi Tutup Shift.
 * 4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
 *    tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.
 *
 * NAMING CONVENTIONS (AIRBNB / MDN JAVASCRIPT STYLE GUIDE - ATURAN 4.3):
 * - Variabel lokal, parameter, dan fungsi pembantu : camelCase (mis. totalPelanggan)
 * - Konstanta konfigurasi tingkat atas             : UPPER_SNAKE_CASE (mis. MAX_KERANJANG)
 * - Nama Class (pada Versi 3a PBO nanti)           : PascalCase
 * - Catatan kompromi penamaan Aturan 12 vs Aturan 4.3:
 *   Konstanta template identitas (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) memakai gaya camelCase sesuai kontrak wajib
 *   Aturan 12, meskipun konstanta tingkat atas lazimnya memakai UPPER_SNAKE_CASE.
 *
 * JEMBATAN PEMAHAMAN C++ KE JAVASCRIPT (ATURAN 13):
 * - Berbeda dengan C++ yang bersifat statically typed, JavaScript bersifat
 *   dynamically typed dan berjalan di atas event loop asynchronous Node.js.
 * - Entry point 'main()' di JavaScript ditulis sebagai fungsi asinkron bebas
 *   tanpa pembungkus class (mirip 'int main()' di C++, berbeda dari Java/C#
 *   yang secara sintaks mewajibkan class pembungkus).
 * - Perintah 'console.log()' / 'process.stdout.write()' adalah padanan dari
 *   'cout <<' di C++, sedangkan 'async/await' dengan readline Node.js menjadi
 *   padanan sekuensial untuk 'cin >>'.
 * - Operator perbandingan ketat '===' dan '!==' wajib dipakai sebagai pengganti
 *   '==' / '!=' di C++ agar JS tidak melakukan konversi tipe otomatis.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
 *   (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang MAX_KERANJANG = 10.
 * - Atribut stok gudang dan ukuran kemasan sengaja dihilangkan agar dilengkapi
 *   oleh mahasiswa menjadi 10 barang pilihan dengan variabel berakhiran NPM.
 * ============================================================================
 */

const readline = require('readline'); // Modul bawaan Node.js untuk membaca input terminal per baris

// ============================================================================
// KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
// ============================================================================
const JUMLAH_MASTER = 4;
const MAX_KERANJANG = 10;

// Variabel template identitas wajib Aturan 12 (kompromi camelCase sesuai kontrak)
const namaPengembang = 'Rakhmat Dedi G';
const namaMahasiswa = 'Budi Santoso';
const npmMahasiswa = '22081010099';
const kelasMahasiswa = 'IF-26-PBO';
const versiProgram = 'Versi 1d30';

// Interface pembaca baris asinkron agar alur terminal Node.js berjalan sekuensial seperti cin >> C++
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false,
});
const it = rl[Symbol.asyncIterator]();

// ============================================================================
// SUBPROGRAM PROSEDURAL PEMBANTU (NON-OOP)
// ============================================================================

/**
 * Memformat angka nominal bulat menjadi string pemisah ribuan bertitik (mis. 97.850).
 */
function formatRupiah(nominal) {
    const negatif = nominal < 0;
    const nilai = negatif ? -nominal : nominal;
    const terformat = Math.trunc(nilai)
        .toString()
        .replace(/\B(?=(\d{3})+(?!\d))/g, '.');
    return negatif ? `-${terformat}` : terformat;
}

/**
 * Menambahkan spasi di kanan teks agar kolom tabel rata kiri (padanan setw + left di C++).
 */
function rataKiri(teks, lebar) {
    return teks.padEnd(lebar, ' ');
}

/**
 * Membaca bilangan bulat dari terminal secara defensif terhadap input non-angka & EOF.
 * Mengembalikan null apabila aliran stdin mencapai End-Of-File (EOF) agar loop aman.
 */
async function bacaAngkaAman(promptText) {
    while (true) {
        process.stdout.write(promptText);
        const step = await it.next();
        if (step.done) {
            return null;
        }
        const mentah = step.value.trim();
        // Validasi regex integer murni agar input kosong atau huruf tidak lolos parseInt
        if (/^-?\d+$/.test(mentah)) {
            const angka = Number.parseInt(mentah, 10);
            if (Number.isSafeInteger(angka)) {
                return angka;
            }
        }
        console.log('[Peringatan]: Input harus berupa angka bulat yang valid!');
    }
}

/**
 * Meminta pilihan biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
 * Mengembalikan null jika aliran input mencapai EOF.
 */
async function konfirmasiBinerAman(promptText, pesanSalah) {
    let hasil = await bacaAngkaAman(promptText);
    if (hasil === null) {
        return null;
    }
    // Pengaman Menu (Menu Guarding) memakai hukum De Morgan: !== 1 && !== 0
    while (hasil !== 1 && hasil !== 0) {
        console.log(pesanSalah);
        hasil = await bacaAngkaAman(promptText);
        if (hasil === null) {
            return null;
        }
    }
    return hasil;
}

/**
 * Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi.
 */
function tampilkanHeader() {
    console.log('======================================================================');
    console.log('WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30');
    console.log(`Versi Program : ${versiProgram}`);
    console.log(`Pengembang    : ${namaPengembang}`);
    console.log(`Programmer    : ${namaMahasiswa}`);
    console.log(`NPM           : ${npmMahasiswa}`);
    console.log(`Kelas         : ${kelasMahasiswa}`);
    console.log('======================================================================');
    console.log();
}

/**
 * Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'.
 */
function tampilkanEtalase(katalog, harga, jumlahItem) {
    console.log('DAFTAR PRODUK PILIHAN DI ETALASE:');
    console.log('----------------------------------------------------------------------');
    console.log(
        `${rataKiri('No', 4)}${rataKiri('Kode', 8)}${rataKiri('Nama Produk', 24)}${rataKiri('Kategori', 20)}Harga Satuan`,
    );
    console.log('----------------------------------------------------------------------');

    for (let i = 0; i < jumlahItem; i++) {
        console.log(
            `${rataKiri(String(i + 1), 4)}${rataKiri(katalog[i][0], 8)}${rataKiri(katalog[i][1], 24)}${rataKiri(katalog[i][2], 20)}Rp ${formatRupiah(harga[i])}`,
        );
    }
    console.log('----------------------------------------------------------------------');
    console.log(`[Info]: ${jumlahItem} Produk berhasil dimuat ke etalase.`);
    console.log();
}

/**
 * Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian.
 */
function cetakStruk(
    katalog,
    harga,
    keranjangPilihan,
    keranjangQty,
    subtotalItem,
    jumlahItemTerpilih,
    totalKotor,
    diskon,
    totalAkhir,
    uangBayar,
    uangKembalian,
    nomorPelanggan,
) {
    console.log('======================================================================');
    console.log('                     STRUK PEMBELIAN KONSUMEN');
    console.log('                       WARUNG MAKMUR JAYA');
    console.log(`                    Kasir : ${namaPengembang}`);
    console.log('======================================================================');
    console.log(
        `${rataKiri('No', 4)}${rataKiri('Nama Produk', 24)}${rataKiri('Harga Satuan', 16)}${rataKiri('Qty', 6)}Subtotal`,
    );
    console.log('----------------------------------------------------------------------');

    for (let j = 0; j < jumlahItemTerpilih; j++) {
        const idx = keranjangPilihan[j];
        console.log(
            `${rataKiri(String(j + 1), 4)}${rataKiri(katalog[idx][1], 24)}Rp ${rataKiri(formatRupiah(harga[idx]), 13)}${rataKiri(String(keranjangQty[j]), 6)}Rp ${formatRupiah(subtotalItem[j])}`,
        );
    }

    console.log('----------------------------------------------------------------------');
    console.log(`${rataKiri('Total Belanja Kotor', 28)}: Rp ${formatRupiah(totalKotor)}`);
    const labelDiskon = diskon > 0 ? 'Diskon Belanja (5%)' : 'Diskon Belanja (0%)';
    console.log(`${rataKiri(labelDiskon, 28)}: Rp ${formatRupiah(diskon)}`);
    console.log(`${rataKiri('Total Tagihan Akhir', 28)}: Rp ${formatRupiah(totalAkhir)}`);
    console.log('----------------------------------------------------------------------');
    console.log(`${rataKiri('Uang Tunai Diserahkan', 28)}: Rp ${formatRupiah(uangBayar)}`);
    console.log(`${rataKiri('Uang Kembalian', 28)}: Rp ${formatRupiah(uangKembalian)}`);
    console.log('======================================================================');
    console.log(`[Info]: Transaksi Pelanggan ke-${nomorPelanggan} berhasil diselesaikan.`);
    console.log();
}

/**
 * Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12.
 */
function tampilkanRekapDanFooter(totalPelanggan, totalPendapatanKasir) {
    console.log('======================================================================');
    console.log('             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR');
    console.log('                         WARUNG MAKMUR JAYA');
    console.log(`                    Penanggung Jawab : ${namaPengembang}`);
    console.log('======================================================================');
    console.log(`${rataKiri('Jumlah Pelanggan Dilayani', 28)}: ${totalPelanggan} Transaksi`);
    console.log(`${rataKiri('Total Omset / Pendapatan', 28)}: Rp ${formatRupiah(totalPendapatanKasir)}`);
    console.log(`${rataKiri('Status Operasional Kasir', 28)}: SHIFT SELESAI (KASIR RESMI DITUTUP)`);
    console.log('======================================================================');
    console.log();

    console.log('======================================================================');
    console.log('PROGRAM KASIR SELESAI DITUTUP');
    console.log('Rekapitulasi penjualan harian telah tersimpan dan diverifikasi.');
    console.log(`Versi Program   : ${versiProgram}`);
    console.log(`Pengembang      : ${namaPengembang}`);
    console.log(`Dikerjakan oleh : ${namaMahasiswa} (${npmMahasiswa}) - Kelas: ${kelasMahasiswa}`);
    console.log('======================================================================');
}

// ============================================================================
// FUNGSI UTAMA (MAIN ENTRY POINT)
// ============================================================================
async function main() {
    try {
        // 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
        const katalogBarang = [
            ['BRG11', 'Sabun Mandi Antiseptik', 'Perlengkapan Rumah'],
            ['BRG16', 'Saus Sambal Pedas', 'Bumbu Dapur'],
            ['BRG13', 'Pasta Gigi Herbal', 'Perlengkapan Rumah'],
            ['BRG10', 'Biskuit Kelapa Gurih', 'Makanan'],
        ];
        const hargaBarang = [5000, 8500, 14500, 9000];

        // 2. Akumulator Harian di luar loop 'do-while' agar nilainya tahan antar-sesi
        let totalPelanggan = 0;
        let totalPendapatanKasir = 0;
        let lanjutSesi = 0;
        let eofTerdeteksi = false;

        tampilkanHeader();

        // 3. Siklus Sesi Multi-Pelanggan berbasis Post-Condition Loop ('do-while')
        do {
            // State Reset: wajib reset variabel sesi agar keranjang pelanggan lama tidak nyangkut
            const keranjangPilihan = new Array(MAX_KERANJANG).fill(0);
            const keranjangQty = new Array(MAX_KERANJANG).fill(0);
            const subtotalItem = new Array(MAX_KERANJANG).fill(0);
            let jumlahItemTerpilih = 0;
            let lanjutBelanja = 1;
            let totalBelanjaKotor = 0;
            let diskonBelanja = 0;
            let totalTagihanAkhir = 0;
            let uangBayar = 0;
            let uangKembalian = 0;

            console.log('======================================================================');
            console.log(`SESI TRANSAKSI KASIR - PELANGGAN KE-${totalPelanggan + 1}`);
            console.log('======================================================================');

            tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_MASTER);

            // Input keranjang dinamis dengan pengaman menu 1/0 & batas kapasitas keranjang
            console.log('--- INPUT TRANSAKSI PEMBELIAN ---');
            while (lanjutBelanja === 1 && jumlahItemTerpilih < MAX_KERANJANG) {
                const pilihanMenu = await bacaAngkaAman('Pilih Nomor Barang (1-4) : ');
                if (pilihanMenu === null) {
                    eofTerdeteksi = true;
                    break;
                }

                if (pilihanMenu < 1 || pilihanMenu > JUMLAH_MASTER) {
                    console.log(`[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai ${JUMLAH_MASTER}.\n`);
                    continue;
                }

                const idx = pilihanMenu - 1;
                let qtyInput = 0;
                while (qtyInput <= 0) {
                    const qtyBaca = await bacaAngkaAman(`Jumlah Beli ${katalogBarang[idx][1]} : `);
                    if (qtyBaca === null) {
                        eofTerdeteksi = true;
                        break;
                    }
                    qtyInput = qtyBaca;
                    if (qtyInput <= 0) {
                        console.log('[Peringatan]: Kuantitas harus minimal 1!');
                    }
                }
                if (eofTerdeteksi) {
                    break;
                }

                keranjangPilihan[jumlahItemTerpilih] = idx;
                keranjangQty[jumlahItemTerpilih] = qtyInput;
                jumlahItemTerpilih++;

                if (jumlahItemTerpilih < MAX_KERANJANG) {
                    const konfirmasi = await konfirmasiBinerAman(
                        'Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ',
                        '[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai.',
                    );
                    if (konfirmasi === null) {
                        eofTerdeteksi = true;
                        break;
                    }
                    lanjutBelanja = konfirmasi;
                    console.log();
                } else {
                    console.log(`[Info]: Kapasitas maksimum keranjang (${MAX_KERANJANG} item) tercapai.\n`);
                    lanjutBelanja = 0;
                }
            }

            if (eofTerdeteksi || jumlahItemTerpilih === 0) {
                break;
            }

            // Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
            for (let j = 0; j < jumlahItemTerpilih; j++) {
                const idx = keranjangPilihan[j];
                subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
                totalBelanjaKotor += subtotalItem[j];
            }
            if (totalBelanjaKotor >= 100000) {
                // Math.trunc memastikan hasil diskon bulat ke bawah seperti pembagian integer C++
                diskonBelanja = Math.trunc((totalBelanjaKotor * 5) / 100);
            }
            totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

            // Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
            console.log('======================================================================');
            console.log(`${rataKiri('Total Tagihan Kotor', 22)}: Rp ${formatRupiah(totalBelanjaKotor)}`);
            const labelPotongan = diskonBelanja > 0 ? 'Potongan Diskon (5%)' : 'Potongan Diskon (0%)';
            console.log(`${rataKiri(labelPotongan, 22)}: Rp ${formatRupiah(diskonBelanja)}`);
            console.log(`${rataKiri('Total Tagihan Akhir', 22)}: Rp ${formatRupiah(totalTagihanAkhir)}`);
            console.log('======================================================================');

            const bayarAwal = await bacaAngkaAman('Masukkan Uang Tunai   : Rp ');
            if (bayarAwal === null) {
                break;
            }
            uangBayar = bayarAwal;

            while (uangBayar < totalTagihanAkhir) {
                const uangKurang = totalTagihanAkhir - uangBayar;
                console.log(
                    `[Peringatan]: Uang pembayaran kurang Rp ${formatRupiah(uangKurang)}! Total tagihan: Rp ${formatRupiah(totalTagihanAkhir)}`,
                );
                const bayarUlang = await bacaAngkaAman('Silakan masukkan nominal uang yang mencukupi: Rp ');
                if (bayarUlang === null) {
                    eofTerdeteksi = true;
                    break;
                }
                uangBayar = bayarUlang;
            }
            if (eofTerdeteksi) {
                break;
            }

            uangKembalian = uangBayar - totalTagihanAkhir;
            console.log();

            // Cetak struk & akumulasikan ke laporan harian
            totalPelanggan++;
            totalPendapatanKasir += totalTagihanAkhir;
            cetakStruk(
                katalogBarang,
                hargaBarang,
                keranjangPilihan,
                keranjangQty,
                subtotalItem,
                jumlahItemTerpilih,
                totalBelanjaKotor,
                diskonBelanja,
                totalTagihanAkhir,
                uangBayar,
                uangKembalian,
                totalPelanggan,
            );

            // Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
            console.log('----------------------------------------------------------------------');
            const konfirmasiSesi = await konfirmasiBinerAman(
                'Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ',
                '[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!',
            );
            if (konfirmasiSesi === null) {
                break;
            }
            lanjutSesi = konfirmasiSesi;
            console.log();
        } while (lanjutSesi === 1); // Wajib diakhiri titik koma ';' pada sintaks do-while JavaScript

        tampilkanRekapDanFooter(totalPelanggan, totalPendapatanKasir);
    } finally {
        // Selalu tutup interface readline agar event loop Node.js selesai tanpa handle menggantung
        rl.close();
    }
}

main().catch((err) => {
    console.error('[Error Fatal]: Program kasir terhenti tak terduga:', err);
    rl.close();
    process.exitCode = 1;
});

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
 *      -> [Cetak Header Identitas Aturan 12]
 *      -> DO {
 *           [State Reset Variabel Sesi & Keranjang]
 *           -> [Tampilkan Etalase via 'for']
 *           -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
 *           -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
 *           -> [Validasi Pembayaran Kurang via 'while']
 *           -> [Cetak Struk & Akumulasi totalPelanggan / totalPendapatanKasir]
 *           -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
 *         } WHILE (lanjutSesi === 1);
 *      -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
 *      -> [Tutup Handle readline & SELESAI]
 *
 * 2. CATATAN TEKNIS & PEMBEDA ANTAR BAHASA (ATURAN 13 & 21):
 *    - Modul 'readline' + Async Iterator (rl[Symbol.asyncIterator]()):
 *      Node.js bekerja non-blocking asynchronous sehingga tidak memiliki 'cin >>'
 *      bawaan yang memblokir thread seperti C++. Dengan memadukan 'async/await'
 *      dan 'it.next()', program menunggu input kasir baris demi baris dengan
 *      alur pembacaan kode yang tetap mudah dipahami pemula.
 *    - Angka di JavaScript (IEEE 754 Double) & Math.trunc():
 *      Seluruh angka biasa di JavaScript bertipe floating-point 64-bit. Operasi
 *      pembagian '/' dapat menghasilkan pecahan, sehingga 'Math.trunc()' dipakai
 *      agar perhitungan diskon 5% tetap menghasilkan rupiah bulat seperti C++.
 *    - Penutupan Handle Resource (finally & main().catch):
 *      Memanggil 'rl.close()' di blok 'finally' maupun di handler '.catch()'
 *      mencegah proses Node.js hang ketika terjadi error atau setelah EOF,
 *      serta menetapkan 'process.exitCode = 1' saat kegagalan fatal.
 *    - Perbandingan 'do-while' Lintas Bahasa:
 *      Sintaks 'do { ... } while (kondisi);' di JavaScript identik dengan C++,
 *      Java, C#, TypeScript, PHP, Kotlin, dan Dart.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa 'await' ketika memanggil 'bacaAngkaAman()' atau 'konfirmasiBinerAman()',
 *      sehingga nilai yang dibandingkan adalah Promise dan bukan angka input.
 *    - Memakai operator '==' atau '!=' alih-alih '===' atau '!==' yang memicu
 *      konversi tipe implisit (mis. '' == 0 bernilai true di JavaScript!).
 *    - Menaruh 'let totalPelanggan = 0;' di dalam blok 'do', mengakibatkan data
 *      jumlah pelanggan terus ter-reset ke 0 pada setiap sesi baru.
 *    - Memakai 'parseInt()' langsung tanpa validasi regex '/^-?\d+$/', sehingga
 *      input seperti '12abc' diam-diam terbaca sebagai angka 12.
 *    - Memakai operator '||' pada Menu Guarding ('hasil !== 1 || hasil !== 0')
 *      yang selalu true dan menimbulkan infinite loop; gunakan '&&'.
 * ============================================================================
 */
