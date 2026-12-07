/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a10.ts
 * Versi Program : Versi 3a10 (PBO Murni - Node.js + tsx v4)
 *
 * Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
 * Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
 * pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
 * Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tercerai-berai
 * dalam 5 array paralel terpisah (kode[], nama[], kategori[], harga[], stok[]).
 * Kini seluruh data dan perilaku produk dibungkus ke dalam satu entitas
 * mandiri: Class `Barang`.
 *
 * Pembaruan Utama pada Versi 3a10:
 * 1. Enkapsulasi & Type-Safe Data Hiding via Class `Barang`:
 *    Membungkus 5 atribut privat (`private kode`, `nama`, `kategori`, `harga`,
 *    `stok`) agar compiler TypeScript menolak manipulasi liar dari luar class.
 * 2. Konstruktor Berparameter & Guarding Awal:
 *    Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi
 *    menggunakan `Math.max(0, ...)` untuk harga dan stok.
 * 3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
 *    Membaca data lewat getKode(), getNama(), getKategori(), getHarga(),
 *    getStok(), serta menjaga nilai stok via setStok() agar anti-negatif.
 * 4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
 *    Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
 *    isStokCukup(), kurangiStok(), dan tampilkanBaris().
 * 5. Koleksi Objek `Barang[]` & Reference Semantics Alami:
 *    Menggantikan array paralel dengan satu koleksi typed array `Barang[]`
 *    serta memutasi stok objek asli di Heap tanpa simbol `&`.
 *    (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
 *    atribut satuan, sedangkan keranjang masih memakai array pembantu
 *    prosedural di luar class sebelum dekomposisi transaksi pada Versi 3a20).
 * 6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (<= 35 Baris):
 *    Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
 *    dengan fungsi asinkron `main(): Promise<void>` yang ringkas sebagai orkestrator.
 *
 * Komparasi Edukatif dengan C++ (Baseline Learning & Scaffolding - Aturan 13):
 * - Output Terminal: console.log() dan process.stdout.write() di TypeScript
 *   adalah padanan dari std::cout << di C++ (bedanya console.log() otomatis
 *   menambahkan karakter baris baru '\n').
 * - Input Terminal: C++ `cin >>` berjalan secara sinkron (blocking), sedangkan
 *   Node.js memakai `readline` berbasis event loop asinkron (`async/await`).
 * - Hak Akses `private`: C++ mengelompokkan member dalam blok `private:`,
 *   sedangkan TypeScript menuliskan keyword `private` di depan tiap atribut
 *   atau method dan memeriksanya pada tahap compile-time (type checking).
 * - Value vs Reference Semantics: Di C++, `Barang target = etalase[i];`
 *   menyalin objek (harus `Barang&` agar menunjuk objek asli). Di TypeScript,
 *   variabel bertipe objek (`const target: Barang = etalase[i];`) otomatis
 *   menyimpan referensi ke instance asli di memori Heap, sehingga pemanggilan
 *   `target.kurangiStok()` langsung mengubah stok di dalam array `etalase`!
 * - Pointer `this->` vs `this.`: C++ mengakses member objek lewat tanda panah
 *   `this->kode`, sedangkan TypeScript memakai operator titik `this.kode`.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * - File Name    : Program_Kasir_3a10.ts (PascalCase dengan pemisah underscore)
 * - Class Name   : PascalCase (Barang)
 * - Methods/Func : camelCase (isStokCukup, kurangiStok, jalankanSesiTransaksi)
 * - Constants    : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
 * - Variables    : camelCase (totalPelanggan, totalOmset, namaBerkasStruk)
 * Standar ini mengacu pada TypeScript Handbook & Airbnb JavaScript/TS Style Guide.
 *
 * Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
 * Sesuai Aturan 4.3, konstanta sistem/bisnis memakai UPPER_SNAKE_CASE. Namun
 * khusus identitas template mahasiswa di main() (namaMahasiswa, npmMahasiswa,
 * kelasMahasiswa), penamaannya sengaja memakai camelCase agar 100% patuh
 * terhadap kontrak nama variabel template pada Aturan 12 sehingga mahasiswa
 * tinggal mengganti isinya tanpa bingung perbedaan gaya penamaan.
 * ============================================================================
 */

import * as fs from 'fs';             // Modul Node.js untuk operasi berkas sinkron (padanan <fstream> C++)
import * as readline from 'readline'; // Modul Node.js untuk pembacaan input terminal asinkron per baris

// Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
const LEBAR_GARIS_UTAMA: number   = 80;
const LEBAR_TABEL_ETALASE: number = 93;
const LEBAR_TABEL_REKAP: number   = 97;
const LEBAR_STRUK: number         = 60;
const BATAS_STOK_KRITIS: number   = 10;

// Inisialisasi antarmuka readline & async iterator untuk pembacaan stdin secara berurutan
const rl: readline.Interface = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false
});
const inputIterator: AsyncIterator<string> = rl[Symbol.asyncIterator]();

async function bacaInput(promptText?: string): Promise<string | null> {
    if (promptText) process.stdout.write(promptText);
    const result: IteratorResult<string> = await inputIterator.next();
    return result.done ? null : result.value.trim();
}

function parseIntStrict(raw: string): number | null {
    // [Baru 3a10] Regex memastikan string murni bilangan bulat (menolak "12.5" atau "12abc")
    if (!/^-?\d+$/.test(raw)) return null;
    const nilai: number = Number.parseInt(raw, 10);
    return Number.isSafeInteger(nilai) ? nilai : null;
}

// ============================================================================
// UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
// ============================================================================

function formatAngkaRibuan(nominal: number): string {
    const negatif: boolean = nominal < 0;
    const nilaiAbsolut: number = negatif ? -nominal : nominal;
    const strNominal: string = String(nilaiAbsolut);
    let hasil: string = "";
    let hitung: number = 0;

    for (let i = strNominal.length - 1; i >= 0; i--) {
        hasil = strNominal[i] + hasil;
        hitung++;
        if (hitung % 3 === 0 && i > 0) {
            hasil = "." + hasil;
        }
    }
    return negatif ? ("-" + hasil) : hasil;
}

function formatRupiah(nominal: number): string {
    return "Rp " + formatAngkaRibuan(nominal);
}

function cetakGarisPemisah(karakter: string, panjang: number): void {
    console.log(karakter.repeat(panjang));
}

// ============================================================================
// BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
// ============================================================================

// [Baru 3a10] Kata kunci 'class' mendefinisikan blueprint objek Barang secara utuh
class Barang {
    // [Baru 3a10] Modifier 'private' mengunci atribut agar aman dari ubahan liar di luar class
    private kode: string;
    private nama: string;
    private kategori: string;
    private harga: number;
    private stok: number;

    // Konstruktor berparameter: otomatis berjalan saat keyword `new Barang(...)` dieksekusi
    constructor(kode: string, nama: string, kategori: string, harga: number, stok: number) {
        // [Baru 3a10] Keyword 'this.' menunjuk properti instance aktif (padanan 'this->' di C++)
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = Math.max(0, harga); // Guarding: harga barang tidak mungkin minus
        this.stok = Math.max(0, stok);   // Guarding: stok awal minimal 0 unit
    }

    // Accessor Methods (Getters): jalur resmi membaca atribut privat secara aman
    public getKode(): string { return this.kode; }
    public getNama(): string { return this.nama; }
    public getKategori(): string { return this.kategori; }
    public getHarga(): number { return this.harga; }
    public getStok(): number { return this.stok; }

    // Mutator Method (Setter Terproteksi): pintu resmi mengubah stok dengan validasi aman
    public setStok(stokBaru: number): void {
        if (stokBaru >= 0) {
            this.stok = stokBaru;
        } else {
            console.log("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!");
        }
    }

    // Instance Behavior Methods: objek mengecek dan memotong stok miliknya sendiri
    public isStokCukup(kuantitas: number): boolean {
        return kuantitas > 0 && kuantitas <= this.stok;
    }

    public kurangiStok(kuantitas: number): void {
        if (this.isStokCukup(kuantitas)) {
            this.stok -= kuantitas; // Mutasi langsung pada state internal objek ini di Heap
        }
    }

    // Delegasi cetak baris tabel: padStart/padEnd menggantikan setw() + right/left di C++
    public tampilkanBaris(noUrut: number): void {
        const colNo: string       = String(noUrut).padStart(2);
        const colKode: string     = this.kode.padEnd(6);
        const colNama: string     = this.nama.padEnd(32);
        const colKategori: string = this.kategori.padEnd(18);
        const colHarga: string    = formatAngkaRibuan(this.harga).padStart(9);
        const colStok: string     = String(this.stok).padStart(4);
        console.log(`| ${colNo} | ${colKode} | ${colNama} | ${colKategori} | Rp ${colHarga} | ${colStok} |`);
    }
}

// ============================================================================
// BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
// ============================================================================

function tampilkanHeaderProgram(
    namaPengembang: string,
    namaMahasiswa: string,
    npmMahasiswa: string,
    kelasMahasiswa: string,
    versiProgram: string
): void {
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

function tampilkanFooterProgram(
    namaPengembang: string,
    namaMahasiswa: string,
    npmMahasiswa: string,
    kelasMahasiswa: string,
    versiProgram: string
): void {
    console.log();
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang    : ${namaPengembang}`);
    console.log(`Mahasiswa     : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
    console.log(`Versi Program : ${versiProgram}`);
    cetakGarisPemisah('=', LEBAR_GARIS_UTAMA);
}

function inisialisasiEtalaseToko(): Barang[] {
    // [Baru 3a10] Typed array `Barang[]` (padanan std::vector<Barang> C++) menggantikan 5 array paralel
    // 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
    return [
        new Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50),
        new Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30),
        new Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70),
        new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100)
    ];
}

function tampilkanEtalase(etalase: Barang[]): void {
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

function hitungQtyDiKeranjang(keranjangIndeks: number[], keranjangQty: number[], idxBarang: number): number {
    let total: number = 0;
    for (let i = 0; i < keranjangIndeks.length; i++) {
        if (keranjangIndeks[i] === idxBarang) {
            total += keranjangQty[i];
        }
    }
    return total;
}

function buatNomorTransaksi(noPelanggan: number): string {
    // padStart(3, '0') adalah padanan dari setfill('0') << setw(3) di C++
    return `TRX261117-${String(noPelanggan).padStart(3, '0')}`;
}

function cetakRingkasanKeranjang(
    etalase: Barang[],
    keranjangIndeks: number[],
    keranjangQty: number[],
    keranjangSubtotal: number[],
    totalTagihan: number
): void {
    console.log("\nRINGKASAN KERANJANG BELANJA:");
    cetakGarisPemisah('-', 74);
    for (let i = 0; i < keranjangIndeks.length; i++) {
        const item: Barang = etalase[keranjangIndeks[i]];
        const colNama: string  = item.getNama().padEnd(32);
        const colQty: string   = String(keranjangQty[i]).padStart(3);
        const colHarga: string = formatRupiah(item.getHarga()).padEnd(10);
        const colSub: string   = formatRupiah(keranjangSubtotal[i]);
        console.log(`${i + 1}. ${colNama} x ${colQty} @ ${colHarga} = ${colSub}`);
    }
    cetakGarisPemisah('-', 74);
    console.log(`TOTAL TAGIHAN BELANJA : ${formatRupiah(totalTagihan)}`);
}

function buatKontenStruk(
    nomorTransaksi: string,
    kasirBertugas: string,
    etalase: Barang[],
    keranjangIndeks: number[],
    keranjangQty: number[],
    keranjangSubtotal: number[],
    totalTagihan: number,
    uangBayar: number,
    uangKembalian: number
): string {
    const garisSama: string = "=".repeat(LEBAR_STRUK);
    const garisStrip: string = "-".repeat(LEBAR_STRUK);
    let out: string = "";

    out += `${garisSama}\n`;
    out += "          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n";
    out += "     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton\n";
    out += `${garisSama}\n`;
    out += `No. Transaksi : ${nomorTransaksi}\n`;
    out += `Kasir         : ${kasirBertugas}\n`;
    out += `${garisStrip}\n`;
    out += "Rincian Belanja:\n";

    for (let i = 0; i < keranjangIndeks.length; i++) {
        const item: Barang = etalase[keranjangIndeks[i]];
        const colHarga: string = formatRupiah(item.getHarga()).padEnd(11);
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

function eksporStrukKeBerkas(namaBerkasStruk: string, kontenStruk: string): void {
    try {
        fs.writeFileSync(namaBerkasStruk, kontenStruk, 'utf8');
        console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkasStruk}'`);
    } catch (_err: unknown) {
        console.log(`[PERINGATAN] Gagal membuat berkas struk '${namaBerkasStruk}'.`);
    }
}

async function prosesPembayaranTunai(totalTagihan: number): Promise<number> {
    while (true) {
        const rawBayar: string | null = await bacaInput("Masukkan Uang Tunai Pembayaran (Rp): ");
        if (rawBayar === null) return totalTagihan;

        const uangBayar: number | null = parseIntStrict(rawBayar);
        if (uangBayar === null) {
            console.log("[PERINGATAN] Nominal pembayaran harus berupa angka!");
            continue;
        }
        if (uangBayar < totalTagihan) {
            const selisihKurang: number = totalTagihan - uangBayar;
            console.log(`[PERINGATAN] Uang kurang sebesar ${formatRupiah(selisihKurang)}! Silakan bayar pas atau lebih.`);
            continue;
        }
        return uangBayar;
    }
}

// ============================================================================
// BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
// ============================================================================

async function jalankanSesiTransaksi(
    noPelanggan: number,
    etalase: Barang[],
    kasirBertugas: string
): Promise<number> {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noPelanggan} <<<`);

    // Struktur pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
    const keranjangIndeks: number[] = [];
    const keranjangQty: number[] = [];
    const keranjangSubtotal: number[] = [];
    const jumlahProduk: number = etalase.length;

    while (true) {
        tampilkanEtalase(etalase);
        const rawPilihan: string | null = await bacaInput(`Pilih Nomor Barang (1-${jumlahProduk}) atau 0 untuk Selesai: `);
        if (rawPilihan === null) break;

        const pilihan: number | null = parseIntStrict(rawPilihan);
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

        const idxBarang: number = pilihan - 1;
        // [Baru 3a10] Referensi objek: `target` langsung menunjuk instance asli di `etalase` (tanpa copy)
        const target: Barang = etalase[idxBarang];

        const rawQty: string | null = await bacaInput(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
        if (rawQty === null) break;

        const qtyBeli: number | null = parseIntStrict(rawQty);
        if (qtyBeli === null) {
            console.log("[PERINGATAN] Kuantitas harus berupa angka bulat positif!");
            continue;
        }

        if (qtyBeli <= 0) {
            console.log("[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.");
            continue;
        }

        const qtySudahDiKeranjang: number = hitungQtyDiKeranjang(keranjangIndeks, keranjangQty, idxBarang);
        if (!target.isStokCukup(qtySudahDiKeranjang + qtyBeli)) {
            const sisaEfektif: number = target.getStok() - qtySudahDiKeranjang;
            console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${sisaEfektif}.`);
            continue;
        }

        keranjangIndeks.push(idxBarang);
        keranjangQty.push(qtyBeli);
        keranjangSubtotal.push(target.getHarga() * qtyBeli);
        console.log(`[OK] ${qtyBeli} unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.`);
    }

    if (keranjangIndeks.length === 0) return 0;

    let totalTagihan: number = 0;
    for (const sub of keranjangSubtotal) {
        totalTagihan += sub;
    }

    cetakRingkasanKeranjang(etalase, keranjangIndeks, keranjangQty, keranjangSubtotal, totalTagihan);
    const uangBayar: number = await prosesPembayaranTunai(totalTagihan);
    const uangKembalian: number = uangBayar - totalTagihan;

    // Mutasi stok in-place langsung pada objek asli di array etalase
    for (let i = 0; i < keranjangIndeks.length; i++) {
        const target: Barang = etalase[keranjangIndeks[i]];
        target.kurangiStok(keranjangQty[i]);
    }

    const nomorTransaksi: string = buatNomorTransaksi(noPelanggan);
    const namaBerkasStruk: string = `struk_${nomorTransaksi}.txt`;
    const kontenStruk: string = buatKontenStruk(
        nomorTransaksi, kasirBertugas, etalase, keranjangIndeks,
        keranjangQty, keranjangSubtotal, totalTagihan, uangBayar, uangKembalian
    );

    process.stdout.write(`\n${kontenStruk}`);
    eksporStrukKeBerkas(namaBerkasStruk, kontenStruk);
    return totalTagihan;
}

async function konfirmasiPelangganBerikutnya(): Promise<number> {
    while (true) {
        const rawPilihan: string | null = await bacaInput("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
        if (rawPilihan === null) return 0;

        const pilihan: number | null = parseIntStrict(rawPilihan);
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

function cetakLaporanRekapitulasiShift(totalPelanggan: number, totalOmset: number, etalase: Barang[]): void {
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
        const item: Barang = etalase[i];
        const statusStok: string  = (item.getStok() <= BATAS_STOK_KRITIS) ? "STOK KRITIS" : "Aman";
        const colNo: string       = String(i + 1).padStart(2);
        const colKode: string     = item.getKode().padEnd(6);
        const colNama: string     = item.getNama().padEnd(32);
        const colKategori: string = item.getKategori().padEnd(18);
        const colStok: string     = String(item.getStok()).padStart(9);
        const colStatus: string   = statusStok.padEnd(11);
        console.log(`| ${colNo} | ${colKode} | ${colNama} | ${colKategori} | ${colStok} | ${colStatus} |`);
    }
    cetakGarisPemisah('-', LEBAR_TABEL_REKAP);
}

// ============================================================================
// BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
// ============================================================================

async function main(): Promise<void> {
    const namaPengembang: string = "Rakhmat Dedi G";
    const namaMahasiswa: string  = "Budi Santoso";
    const npmMahasiswa: string   = "22081010099";
    const kelasMahasiswa: string = "IF-26-PBO";
    const versiProgram: string   = "Versi 3a10";

    try {
        tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
        const etalase: Barang[] = inisialisasiEtalaseToko();

        let totalPelanggan: number = 0;
        let totalOmset: number = 0;
        let lanjutSesi: number = 1;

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

main().catch((err: unknown) => {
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
 *      melahirkan 4 objek `Barang` ke dalam array bertipe `Barang[]`.
 *    - Loop `do-while` melayani sesi kasir multi-pelanggan via jalankanSesiTransaksi():
 *      * Menampilkan etalase menggunakan delegasi `etalase[i].tampilkanBaris()`.
 *      * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan
 *        kecukupan stok langsung pada objek lewat `target.isStokCukup(...)`.
 *      * Mengawal pembayaran tunai agar tidak kurang dari tagihan.
 *      * Memotong stok objek secara langsung di memori Heap lewat `target.kurangiStok(qty)`.
 *      * Mencetak struk ke terminal dan mengekspornya ke `struk_TRX261117-00N.txt`.
 *    - Setelah kasir memilih 0 (Tutup Kasir), cetakLaporanRekapitulasiShift()
 *      mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS), lalu
 *      blok `finally` dan `.catch(...)` menutup `rl` agar tidak ada handle menggantung.
 *
 * 2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21):
 *    - `class`, `private`, dan `public` di TypeScript:
 *      TypeScript menambahkan sistem tipe statis di atas JavaScript sehingga
 *      keyword `private` memberi perlindungan enkapsulasi saat kompilasi:
 *      mencoba mengakses `target.stok = -99` dari `main()` langsung memicu
 *      galat tipe oleh compiler TS (sebelum kode dijalankan di Node.js).
 *    - Constructor & Operator Titik (`this.kode` vs C++ `this->kode`):
 *      Di C++, `this` adalah pointer sehingga perlu operator panah (`->`).
 *      Di TypeScript, `this` adalah referensi objek langsung sehingga memakai
 *      titik (`this.kode`). Keyword `new Barang(...)` mengalokasikan objek di
 *      Heap dan mengembalikan referensinya.
 *    - Reference Semantics vs Value Semantics (TypeScript vs C++):
 *      Di C++, `Barang target = etalase[i];` menyalin objek ke variabel baru
 *      (butuh `&` pada `Barang& target` untuk mutasi in-place). Di TypeScript,
 *      semua instance class selalu dipegang via referensi sehingga
 *      `const target: Barang = etalase[i];` tetap bisa memanggil `kurangiStok()`
 *      dan mengubah stok asli di `etalase` (kata kunci `const` hanya mengunci
 *      agar variabel `target` tidak di-reassign ke objek lain, bukan membekukan
 *      isi objeknya!).
 *    - `async function main(): Promise<void>` + `finally` + `.catch(...)`:
 *      Karena `readline` Node.js bersifat non-blocking asinkron, setiap pemanggilan
 *      `bacaInput()` wajib diawait dan seluruh `main()` ditutup oleh `rl.close()`
 *      baik saat sukses (`finally`) maupun saat terjadi error (`.catch()`).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa `await` saat Memanggil Fungsi Input Asinkron:
 *      Memanggil `prosesPembayaranTunai()` tanpa `await` menghasilkan objek
 *      `Promise<number>` alih-alih angka tagihan, sehingga kalkulasi `uangKembalian`
 *      berubah menjadi `NaN`.
 *    - Menggunakan `parseInt()` tanpa Validasi Regex:
 *      `parseInt("12abc", 10)` di JS/TS diam-diam mengembalikan `12`! Penambahan
 *      regex `/^-?\d+$/` pada `parseIntStrict()` mencegah input campuran lolos.
 *    - Mengira `const target: Barang` Membuat Objek Tidak Bisa Berubah:
 *      `const` hanya mencegah `target = barangLain;`, sedangkan pemanggilan
 *      method mutator `target.kurangiStok(2)` tetap sah mengubah properti internalnya.
 *    - Lupa Menutup `readline.Interface` (`rl.close()`):
 *      Jika `rl` tidak ditutup pada jalur normal maupun error, proses Node.js
 *      akan terus menggantung menunggu input stdin selamanya.
 * ============================================================================
 */
