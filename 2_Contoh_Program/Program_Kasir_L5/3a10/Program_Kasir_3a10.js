/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10 (JAVASCRIPT / NODE.JS)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.js
 * Versi Program : Versi 3a10 (PBO Murni - Node.js v24 ES6 Class)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tercerai-berai
 * dalam 5 array paralel terpisah (kode, nama, kategori, harga, stok). Kini
 * seluruh data dan perilaku produk dibungkus ke dalam satu entitas mandiri:
 * Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & True Runtime Data Hiding via ES6 Class `Barang`:
 *    Membungkus 5 private class fields (`#kode`, `#nama`, `#kategori`,
 *    `#harga`, `#stok`) agar state produk terkunci rapat pada saat runtime.
 * 2. Konstruktor Berparameter & Guarding Awal:
 *    Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi
 *    memakai `Math.max(0, ...)` untuk harga dan stok.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat getKode(), getNama(), getKategori(), getHarga(),
 *    getStok(), serta menjaga nilai stok via setStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
 *    isStokCukup(), kurangiStok(), dan tampilkanBaris().
 * 5. Koleksi Objek `Array` of `Barang` & Reference Semantics Alami:
 *    Menggantikan 5 array paralel dengan satu array objek `etalase` serta
 *    memutasi objek asli di Heap tanpa perlu pointer atau operator `&`.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai array pembantu
 *    prosedural di luar class sebelum dekomposisi transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (<= 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan `main()` yang ringkas sebagai orkestrator.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding - Aturan 13):
 * - Output Terminal: console.log() dan process.stdout.write() di Node.js adalah
 *   padanan dari std::cout << di C++ (bedanya console.log() otomatis memberi '\n').
 * - Sistem Tipe Data: C++ bersifat statically typed (wajib tulis `int`, `string`),
 *   sedangkan JavaScript bersifat dynamically typed (variabel `const`/`let` tidak
 *   memerlukan deklarasi tipe eksplisit saat ditulis).
 * - Enkapsulasi Privat: C++ memakai blok `private:` yang diperiksa compiler,
 *   sedangkan JavaScript modern (ES2022+) memakai awalan `#` (`#stok`) yang
 *   dikunci secara ketat oleh engine V8 pada saat runtime!
 * - Value vs Reference Semantics: Di C++, `Barang target = etalase[i];`
 *   menyalin objek ke Stack (perlu `Barang& target` agar tidak jadi fotokopi).
 *   Di JavaScript, objek selalu dipegang sebagai referensi (`const target = etalase[i];`),
 *   sehingga memanggil `target.kurangiStok()` otomatis memotong stok asli di `etalase`!
 * - Pointer `this->` vs `this.`: C++ memakai `this->kode`, sedangkan JavaScript
 *   menggunakan `this.#kode` untuk mengakses private field milik objek aktif.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name    : Program_Kasir_3a10.js (PascalCase dengan pemisah underscore)
 * - Class Name   : PascalCase (Barang)
 * - Methods/Func : camelCase (isStokCukup, kurangiStok, jalankanSesiTransaksi)
 * - Constants    : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
 * - Variables    : camelCase (totalPelanggan, totalOmset, namaBerkasStruk)
 * Standar ini mengacu pada MDN Web Docs & Airbnb JavaScript Style Guide.
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Sesuai Aturan 4.3, konstanta sistem/bisnis memakai UPPER_SNAKE_CASE. Namun
 * khusus identitas template mahasiswa di main() (namaMahasiswa, npmMahasiswa,
 * kelasMahasiswa), penamaannya sengaja memakai camelCase agar 100% patuh
 * terhadap kontrak nama variabel template pada Aturan 12 sehingga mahasiswa
 * tinggal mengganti isinya tanpa bingung perbedaan gaya penamaan.
 * ============================================================================
 */

const fs = require('fs');             // Modul bawaan Node.js untuk tulis berkas (padanan <fstream> C++)
const readline = require('readline'); // Modul bawaan Node.js untuk membaca input stdin per baris secara asinkron

// Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
const LEBAR_GARIS_UTAMA   = 80;
const LEBAR_TABEL_ETALASE = 93;
const LEBAR_TABEL_REKAP   = 97;
const LEBAR_STRUK         = 60;
const BATAS_STOK_KRITIS   = 10;

// Inisialisasi antarmuka readline & async iterator untuk pembacaan stdin secara berurutan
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
    // [Baru 3a10] Regex memastikan masukan murni bilangan bulat (menolak "12.5" atau "12abc")
    if (!/^-?\d+$/.test(raw)) return null;
    const nilai = Number.parseInt(raw, 10);
    return Number.isSafeInteger(nilai) ? nilai : null;
}

// ============================================================================
// UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
// ============================================================================

function formatAngkaRibuan(nominal) {
    const negatif = nominal < 0;
    const nilaiAbsolut = negatif ? -nominal : nominal;
    const strNominal = String(nilaiAbsolut);
    let hasil = "";
    let hitung = 0;

    for (let i = strNominal.length - 1; i >= 0; i--) {
        hasil = strNominal[i] + hasil;
        hitung++;
        if (hitung % 3 === 0 && i > 0) {
            hasil = "." + hasil;
        }
    }
    return negatif ? ("-" + hasil) : hasil;
}

function formatRupiah(nominal) {
    return "Rp " + formatAngkaRibuan(nominal);
}

function cetakGarisPemisah(karakter, panjang) {
    console.log(karakter.repeat(panjang));
}

// ============================================================================
// BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
// ============================================================================

// [Baru 3a10] Deklarasi ES6 Class sebagai blueprint objek Barang yang utuh
class Barang {
    // [Baru 3a10] Private class fields (#) mengunci atribut secara fisik di runtime V8 (Data Hiding sejati)
    #kode;
    #nama;
    #kategori;
    #harga;
    #stok;

    // Konstruktor berparameter: otomatis dijalankan saat `new Barang(...)` dipanggil
    constructor(kode, nama, kategori, harga, stok) {
        // [Baru 3a10] Keyword `this.#` menunjuk private field milik instance aktif (padanan `this->` C++)
        this.#kode = kode;
        this.#nama = nama;
        this.#kategori = kategori;
        this.#harga = Math.max(0, harga); // Guarding: harga barang tidak mungkin minus
        this.#stok = Math.max(0, stok);   // Guarding: stok awal minimal 0 unit
    }

    // Accessor Methods (Getters): loket resmi membaca atribut privat secara aman
    getKode() { return this.#kode; }
    getNama() { return this.#nama; }
    getKategori() { return this.#kategori; }
    getHarga() { return this.#harga; }
    getStok() { return this.#stok; }

    // Mutator Method (Setter Terproteksi): pintu resmi mengubah stok dengan validasi aman
    setStok(stokBaru) {
        if (stokBaru >= 0) {
            this.#stok = stokBaru;
        } else {
            console.log("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!");
        }
    }

    // Instance Behavior Methods: objek mengecek dan memotong stok miliknya sendiri
    isStokCukup(kuantitas) {
        return kuantitas > 0 && kuantitas <= this.#stok;
    }

    kurangiStok(kuantitas) {
        if (this.isStokCukup(kuantitas)) {
            this.#stok -= kuantitas; // Mutasi langsung pada state internal objek ini di Heap
        }
    }

    // Delegasi cetak baris tabel: padStart/padEnd menggantikan setw() + right/left di C++
    tampilkanBaris(noUrut) {
        const colNo       = String(noUrut).padStart(2);
        const colKode     = this.#kode.padEnd(6);
        const colNama     = this.#nama.padEnd(32);
        const colKategori = this.#kategori.padEnd(18);
        const colHarga    = formatAngkaRibuan(this.#harga).padStart(9);
        const colStok     = String(this.#stok).padStart(4);
        console.log(`| ${colNo} | ${colKode} | ${colNama} | ${colKategori} | Rp ${colHarga} | ${colStok} |`);
    }
}

// ============================================================================
// BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
// ============================================================================

function tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) {
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)");
    console.log("          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS");
    console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    console.log("                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026");
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    console.log(`Identitas Pengembang : ${namaPengembang}`);
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
    console.log("Identitas Mahasiswa  :");
    console.log(`Nama          : ${namaMahasiswa}`);
    console.log(`NPM           : ${npmMahasiswa}`);
    console.log(`Kelas         : ${kelasMahasiswa}`);
    console.log(`Versi Program : ${versiProgram}`);
    cetakGarisPemisah('-', LEBAR_GARIS_UTAMA);
}

function tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) {
    console.log();
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang    : ${namaPengembang}`);
    console.log(`Mahasiswa     : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
    console.log(`Versi Program : ${versiProgram}`);
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
}

function inisialisasiEtalaseToko() {
    // [Baru 3a10] Satu array berisi kumpulan instance `Barang` (padanan std::vector<Barang> C++)
    // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
    return [
        new Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50),
        new Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30),
        new Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70),
        new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100)
    ];
}

function tampilkanEtalase(etalase) {
    console.log("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
    console.log("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);

    for (let i = 0; i < etalase.length; i++) {
        // Delegasi: setiap objek Barang mencetak baris tabelnya sendiri
        etalase[i].tampilkanBaris(i + 1);
    }
    cetakGarisPemisah('-', LEBAR_TABEL_ETALASE);
}

// ============================================================================
// BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
// ============================================================================

function hitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang) {
    let total = 0;
    for (let i = 0; i < keranjangIndeks.length; i++) {
        if (keranjangIndeks[i] === idxBarang) {
            total += keranjangQty[i];
        }
    }
    return total;
}

function buatNomorTransaksi(noPelanggan) {
    // padStart(3, '0') adalah padanan dari setfill('0') << setw(3) di C++
    return `TRX261117-${String(noPelanggan).padStart(3, '0')}`;
}

function cetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan) {
    console.log("\nRINGKASAN KERANJANG BELANJA:");
    cetakGarisPemisah('-', 74);
    for (let i = 0; i < keranjangIndeks.length; i++) {
        const item = etalase[keranjangIndeks[i]];
        const colNama  = item.getNama().padEnd(32);
        const colQty   = String(keranjangQty[i]).padStart(3);
        const colHarga = formatRupiah(item.getHarga()).padEnd(10);
        const colSub   = formatRupiah(keranjangSubtotal[i]);
        console.log(`${i + 1}. ${colNama} x ${colQty} @ ${colHarga} = ${colSub}`);
    }
    cetakGarisPemisah('-', 74);
    console.log(`TOTAL TAGIHAN BELANJA : ${formatRupiah(totalTagihan)}`);
}

function buatKontenStruk(
    nomorTransaksi,
    kasirBertugas,
    etalase,
    keranjangIndeks,
    keranjangQty,
    keranjangSubtotal,
    totalTagihan,
    uangBayar,
    uangKembalian
) {
    const garisSama = "=".repeat(LEBAR_STRUK);
    const garisStrip = "-".repeat(LEBAR_STRUK);
    let out = "";

    out += `${garisSama}\n`;
    out += "          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
    out += "     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton\n";
    out += `${garisSama}\n`;
    out += `No. Transaksi : ${nomorTransaksi}\n`;
    out += `Kasir         : ${kasirBertugas}\n`;
    out += `${garisStrip}\n`;
    out += "Rincian Belanja:\n";

    for (let i = 0; i < keranjangIndeks.length; i++) {
        const item = etalase[keranjangIndeks[i]];
        const colHarga = formatRupiah(item.getHarga()).padEnd(11);
        out += `${i + 1}. ${item.getNama()}\n`;
        out += `   ${keranjangQty[i]} x ${colHarga} = ${formatRupiah(keranjangSubtotal[i])}\n`;
    }

    out += `${garisStrip}\n`;
    out += `Total Tagihan : ${formatRupiah(totalTagihan)}\n`;
    out += `Uang Dibayar  : ${formatRupiah(uangBayar)}\n`;
    out += `Uang Kembalian: ${formatRupiah(uangKembalian)}\n`;
    out += `${garisSama}\n`;
    out += "Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    out += "Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n";
    out += `${garisSama}\n`;
    return out;
}

function eksporStrukKeBerkas(namaBerkasStruk, kontenStruk) {
    try {
        fs.writeFileSync(namaBerkasStruk, kontenStruk, 'utf8');
        console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkasStruk}'`);
    } catch (_err) {
        console.log(`[PERINGATAN] Gagal membuat berkas struk '${namaBerkasStruk}'.`);
    }
}

async function prosesPembayaranTunai(totalTagihan) {
    while (true) {
        const rawBayar = await bacaInput("Masukkan Uang Tunai Pembayaran (Rp): ");
        if (rawBayar === null) return totalTagihan;

        const uangBayar = parseIntStrict(rawBayar);
        if (uangBayar === null) {
            console.log("[PERINGATAN] Nominal pembayaran harus berupa angka!");
            continue;
        }
        if (uangBayar < totalTagihan) {
            const selisihKurang = totalTagihan - uangBayar;
            console.log(`[PERINGATAN] Uang kurang sebesar ${formatRupiah(selisihKurang)}! Silakan bayar pas atau lebih.`);
            continue;
        }
        return uangBayar;
    }
}

// ============================================================================
// BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
// ============================================================================

async function jalankanSesiTransaksi(noPelanggan, etalase, kasirBertugas) {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noPelanggan} <<<`);

    // Struktur pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
    const keranjangIndeks = [];
    const keranjangQty = [];
    const keranjangSubtotal = [];
    const jumlahProduk = etalase.length;

    while (true) {
        tampilkanEtalase(etalase);
        const rawPilihan = await bacaInput(`Pilih Nomor Barang (1-${jumlahProduk}) atau 0 untuk Selesai: `);
        if (rawPilihan === null) break;

        const pilihan = parseIntStrict(rawPilihan);
        if (pilihan === null) {
            console.log(`[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-${jumlahProduk}.`);
            continue;
        }

        if (pilihan === 0) {
            if (keranjangIndeks.length === 0) {
                console.log("[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.");
                continue;
            }
            break;
        }

        if (pilihan < 1 || pilihan > jumlahProduk) {
            console.log(`[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-${jumlahProduk}.`);
            continue;
        }

        const idxBarang = pilihan - 1;
        // [Baru 3a10] Referensi objek: `target` langsung menunjuk instance asli di `etalase` (no copy)
        const target = etalase[idxBarang];

        const rawQty = await bacaInput(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
        if (rawQty === null) break;

        const qtyBeli = parseIntStrict(rawQty);
        if (qtyBeli === null) {
            console.log("[PERINGATAN] Kuantitas harus berupa angka bulat positif!");
            continue;
        }

        if (qtyBeli <= 0) {
            console.log("[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.");
            continue;
        }

        const qtySudahDiKeranjang = hitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang);
        if (!target.isStokCukup(qtySudahDiKeranjang + qtyBeli)) {
            const sisaEfektif = target.getStok() - qtySudahDiKeranjang;
            console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${sisaEfektif}.`);
            continue;
        }

        keranjangIndeks.push(idxBarang);
        keranjangQty.push(qtyBeli);
        keranjangSubtotal.push(target.getHarga() * qtyBeli);
        console.log(`[OK] ${qtyBeli} unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.`);
    }

    if (keranjangIndeks.length === 0) return 0;

    let totalTagihan = 0;
    for (const sub of keranjangSubtotal) {
        totalTagihan += sub;
    }

    cetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan);
    const uangBayar = await prosesPembayaranTunai(totalTagihan);
    const uangKembalian = uangBayar - totalTagihan;

    // Mutasi stok in-place langsung pada objek asli di dalam array etalase
    for (let i = 0; i < keranjangIndeks.length; i++) {
        const target = etalase[keranjangIndeks[i]];
        target.kurangiStok(keranjangQty[i]);
    }

    const nomorTransaksi = buatNomorTransaksi(noPelanggan);
    const namaBerkasStruk = `struk_${nomorTransaksi}.txt`;
    const kontenStruk = buatKontenStruk(
        nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
        keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian
    );

    process.stdout.write(`\n${kontenStruk}`);
    eksporStrukKeBerkas(namaBerkasStruk, kontenStruk);
    return totalTagihan;
}

async function konfirmasiPelangganBerikutnya() {
    while (true) {
        const rawPilihan = await bacaInput("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        if (rawPilihan === null) return 0;

        const pilihan = parseIntStrict(rawPilihan);
        if (pilihan === null) {
            console.log("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.");
            continue;
        }
        if (pilihan === 0 || pilihan === 1) {
            return pilihan;
        }
        console.log("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).");
    }
}

function cetakLaporanRekapitulasiShift(totalPelanggan, totalOmset, etalase) {
    console.log();
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    console.log("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    console.log(`Total Pelanggan Terlayani : ${totalPelanggan} Orang`);
    console.log(`Total Omset Penjualan     : ${formatRupiah(totalOmset)}`);
    console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
    console.log("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |");
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);

    for (let i = 0; i < etalase.length; i++) {
        const item = etalase[i];
        const statusStok  = (item.getStok() <= BATAS_STOK_KRITIS) ? "STOK KRITIS" : "Aman";
        const colNo       = String(i + 1).padStart(2);
        const colKode     = item.getKode().padEnd(6);
        const colNama     = item.getNama().padEnd(32);
        const colKategori = item.getKategori().padEnd(18);
        const colStok     = String(item.getStok()).padStart(9);
        const colStatus   = statusStok.padEnd(11);
        console.log(`| ${colNo} | ${colKode} | ${colNama} | ${colKategori} | ${colStok} | ${colStatus} |`);
    }
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
}

// ============================================================================
// BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
// ============================================================================

async function main() {
    const namaPengembang = "Rakhmat Dedi G";
    const namaMahasiswa  = "Budi Santoso";
    const npmMahasiswa   = "22081010099";
    const kelasMahasiswa = "IF-26-PBO";
    const versiProgram   = "Versi 3a10";

    try {
        tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
        const etalase = inisialisasiEtalaseToko();

        let totalPelanggan = 0;
        let totalOmset = 0;
        let lanjutSesi = 1;

        do {
            totalPelanggan++;
            totalOmset += await jalankanSesiTransaksi(totalPelanggan, etalase, namaPengembang);
            lanjutSesi = await konfirmasiPelangganBerikutnya();
        } while (lanjutSesi === 1);

        cetakLaporanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
        tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    } finally {
        rl.close();
    }
}

main().catch((err) => {
    console.error("[GALAT FATAL] Terjadi kesalahan saat menjalankan program:", err);
    rl.close();
    process.exitCode = 1;
});

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    - main() menyiapkan identitas developer & template identitas mahasiswa,
 *      mencetak Header Program, lalu memanggil inisialisasiEtalaseToko() untuk
 *      melahirkan 4 objek `Barang` ke dalam array `etalase`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan via jalankanSesiTransaksi():
 *      * Menampilkan etalase menggunakan delegasi `etalase[i].tampilkanBaris()`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan
 *        kecukupan stok langsung pada objek lewat `target.isStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar tidak kurang dari tagihan.
 *      * Memotong stok objek secara langsung di Heap lewat `target.kurangiStok(qty)`.
 *      * Mencetak struk ke terminal dan mengekspornya ke `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS), lalu
 *      blok `finally` dan `.catch(...)` menutup `rl` agar tidak ada handle menggantung.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21):
 *    - Private Class Fields (`#kode`, `#stok`) pada ES6 Class (ES2022+):
 *      Berbeda dengan konvensi lama `_stok` yang sebenarnya tetap bisa diubah
 *      dari luar objek, tanda pagar `#` menciptakan enkapsulasi sejati di level
 *      runtime JavaScript (V8). Jika kode di `main()` mencoba menembak
 *      `target.#stok = -99`, engine langsung melempar `SyntaxError`! Ini lebih
 *      ketat di runtime dibandingkan `private` TypeScript, dan setara filosofinya
 *      dengan blok `private:` di C++.
 *    - Reference Semantics vs Value Semantics (JavaScript vs C++):
 *      Di C++, `Barang target = etalase[i];` menyalin seluruh isi objek ke Stack
 *      (sehingga butuh `&` pada `Barang& target` agar mutasi stok berhasil). Di
 *      JavaScript, objek selalu berupa *reference type*: `const target = etalase[i];`
 *      memegang alamat objek asli di Heap, jadi `target.kurangiStok(qty)`
 *      otomatis mengubah stok objek yang ada di `etalase`.
 *    - `const` pada Variabel Objek vs Immutability:
 *      Mendeklarasikan `const target = etalase[i]` hanya melarang variabel
 *      `target` diarahkan ke objek baru (`target = ...`), namun isi internalnya
 *      tetap dapat dimutasi lewat method resmi seperti `kurangiStok()`.
 *    - `async function main()` + `try ... finally` + `.catch(...)`:
 *      Menjamin resource `readline.Interface` (`rl.close()`) selalu tertutup
 *      bersih baik saat shift selesai normal maupun saat terjadi exception.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa Menulis Tanda `#` saat Mengakses Private Field di Dalam Method:
 *      Menulis `this.stok` alih-alih `this.#stok` di dalam `class Barang` akan
 *      membuat properti publik baru bernilai `undefined`, bukan membaca `#stok`!
 *    - Lupa `await` di Depan `jalankanSesiTransaksi()` atau `bacaInput()`:
 *      Fungsi `async` mengembalikan `Promise`; tanpa `await`, `totalOmset += ...`
 *      akan menjumlahkan `[object Promise]` sehingga output menjadi `NaN`.
 *    - Mengandalkan `parseInt()` tanpa Guard Regex:
 *      `parseInt("4xyz", 10)` di JavaScript tetap mengembalikan `4`, sehingga
 *      validasi `/^-?\d+$/` di `parseIntStrict()` penting untuk menolak input kotor.
 *    - Memanggil `fs.writeFileSync` di Tengah Event Loop Tanpa Menangani Error:
 *      Selalu bungkus penulisan berkas dalam `try ... catch` agar izin disk yang
 *      gagal tidak menjatuhkan sesi kasir sebelum `rl.close()` sempat dijalankan.
 * ============================================================================
 */
