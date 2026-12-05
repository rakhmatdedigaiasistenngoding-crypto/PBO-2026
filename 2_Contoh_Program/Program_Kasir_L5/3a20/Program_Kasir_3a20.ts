/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.ts
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam Class 'Barang',
 * sementara daftar item dan pelunasan masih ditangani secara prosedural di luar
 * class. Pada Versi 3a20 ini, arsitektur berevolusi menjadi PBO kolaboratif penuh
 * (Multi-Class Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dibagi menjadi 3 class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris item di keranjang belanja.
 *    - Class 'Transaksi'   : Mengelola siklus nota, pembayaran, & ekspor struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) vs std::shared_ptr di C++:
 *    - Di C++, 'ItemBelanja' membutuhkan smart pointer 'std::shared_ptr<Barang>'
 *      agar tidak menyalin objek 'Barang' secara by-value.
 *    - Di TypeScript (Node.js V8), objek Class otomatis berupa referensi memori
 *      (heap reference) yang dikelola Garbage Collector (GC) serta diawasi tipe
 *      statisnya saat compile-time oleh TypeScript.
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' memakai array dinamis
 *    bertipe ketat 'ItemBelanja[]' (padanan 'std::vector<ItemBelanja>' di C++).
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja.hitungSubtotal()' meminta harga ke 'this.barang.getHarga()'.
 *    - 'Transaksi.hitungTotalTagihan()' menjumlahkan 'item.hitungSubtotal()'.
 *    - 'Transaksi.prosesPelunasan()' memerintahkan 'barang.kurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
 *    Fungsi main() tetap ramping sebagai orkestrator tingkat tinggi sesi kasir.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Microsoft TypeScript Coding Guidelines & Google TypeScript Style Guide:
 * - Nama Berkas    : PascalCase_Versi -> Program_Kasir_3a20.ts
 * - Nama Class     : PascalCase       -> Barang, ItemBelanja, Transaksi
 *   (Alasan: membedakan blueprint tipe/class dari objek instansinya secara instan)
 * - Method/Atribut : camelCase        -> getKode, hitungSubtotal, noTransaksi
 *   (Alasan: konvensi standar ekosistem JS/TS & menjaga konsistensi lintas class)
 * - Konstanta      : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: sinyal visual bahwa nilai bersifat konstanta konfigurasi global baca-saja)
 * ============================================================================
 */

import * as fs from 'fs';             // Fitur Baru (Aturan 21): Modul Node.js File System untuk menulis berkas struk (.txt), padanan <fstream> di C++.
import * as readline from 'readline'; // Fitur Baru (Aturan 21): Modul pembaca aliran stdin per baris berbasis event loop non-blocking (padanan <iostream> cin).

// ============================================================================
// KONFIGURASI IDENTITAS & JEMBATAN INPUT TERMINAL (ASYNC READLINE)
// ============================================================================
// Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
// Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
const NAMA_PENGEMBANG: string = "Rakhmat Dedi G";
const VERSI_PROGRAM: string = "Versi 3a20";
const namaMahasiswa: string = "Budi Santoso";
const npmMahasiswa: string = "22081010099";
const kelasMahasiswa: string = "IF-26-PBO";

const rl: readline.Interface = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false,
});

// Fitur Baru (Aturan 21): Symbol.asyncIterator mengubah stream readline menjadi iterator asinkron bertipe ketat tanpa perlu 'any'.
const inputIterator: AsyncIterator<string> = rl[Symbol.asyncIterator]();

async function bacaBaris(promptText?: string): Promise<string | null> {
    if (promptText !== undefined) {
        // Komparasi C++: process.stdout.write() mencetak tanpa baris baru (seperti std::cout tanpa "\n").
        process.stdout.write(promptText);
    }
    const hasil: IteratorResult<string> = await inputIterator.next();
    return hasil.done ? null : hasil.value;
}

// Parser bilangan bulat ketat: menolak string kosong, huruf, atau angka campuran seperti "12abc" (padanan ketat cin >> int).
function parseBilanganBulat(teks: string): number | null {
    const bersih: string = teks.trim();
    if (!/^[+-]?\d+$/.test(bersih)) {
        return null;
    }
    const nilai: number = Number(bersih);
    return Number.isSafeInteger(nilai) ? nilai : null;
}

// Utilitas pemformat angka Rupiah dengan pemisah ribuan titik (contoh: 104000 -> "104.000")
function formatRupiah(nominal: number): string {
    const bulat: number = Math.trunc(nominal);
    if (bulat === 0) {
        return "0";
    }
    const negatif: boolean = bulat < 0;
    const teksAngka: string = String(Math.abs(bulat));
    let hasil: string = "";
    let penghitungDigit: number = 0;

    for (let i: number = teksAngka.length - 1; i >= 0; i--) {
        hasil = teksAngka[i] + hasil;
        penghitungDigit++;
        if (penghitungDigit % 3 === 0 && i > 0) {
            hasil = "." + hasil;
        }
    }
    return negatif ? `-${hasil}` : hasil;
}

function cetakGarisPemisah(karakter: string, panjang: number): void {
    // Komparasi C++: console.log() otomatis menambah baris baru di akhir seperti 'std::cout << ... << "\n"'.
    console.log(karakter.repeat(panjang));
}

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Catatan PBO (Aturan 13): Di TypeScript, 'private' mengunci atribut saat kompilasi
// (mirip 'private:' di C++), sedangkan fungsi di dalam class disebut 'Method'.

class Barang {
    private readonly kode: string;
    private readonly nama: string;
    private readonly kategori: string;
    private readonly harga: number;
    private stok: number;

    constructor(kode: string, nama: string, kategori: string, harga: number, stok: number) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = Math.max(0, Math.trunc(harga));
        this.stok = Math.max(0, Math.trunc(stok));
    }

    public getKode(): string { return this.kode; }
    public getNama(): string { return this.nama; }
    public getKategori(): string { return this.kategori; }
    public getHarga(): number { return this.harga; }
    public getStok(): number { return this.stok; }

    // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
    public setStok(stokBaru: number): void {
        if (stokBaru >= 0) {
            this.stok = Math.trunc(stokBaru);
        }
    }

    // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
    public isStokCukup(kuantitas: number): boolean {
        return kuantitas > 0 && kuantitas <= this.stok;
    }

    // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
    public kurangiStok(kuantitas: number): void {
        if (this.isStokCukup(kuantitas)) {
            this.stok -= kuantitas;
        }
    }

    // Komparasi C++: padStart/padEnd menggantikan manipulator <iomanip> (setw, left, right).
    public tampilkanBaris(noUrut: number): void {
        const no: string = String(noUrut).padStart(2, " ");
        const kd: string = this.kode.padEnd(6, " ");
        const nm: string = this.nama.padEnd(32, " ");
        const kat: string = this.kategori.padEnd(18, " ");
        const hrg: string = formatRupiah(this.harga).padStart(9, " ");
        const stk: string = String(this.stok).padStart(4, " ");
        console.log(`| ${no} | ${kd} | ${nm} | ${kat} | Rp ${hrg} | ${stk} |`);
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Analogi Gen-Z: 'this.barang' di sini seperti "link Google Maps" menuju lokasi
// objek Barang asli di memori heap (bukan fotokopi nilai!). Berbeda dengan C++
// yang wajib membungkusnya dengan std::shared_ptr<Barang>.

class ItemBelanja {
    private readonly barang: Barang;
    private kuantitas: number;

    constructor(barang: Barang, kuantitas: number) {
        this.barang = barang;
        this.kuantitas = Math.max(0, Math.trunc(kuantitas));
    }

    public getBarang(): Barang { return this.barang; }
    public getKuantitas(): number { return this.kuantitas; }

    public setKuantitas(kuantitasBaru: number): void {
        if (kuantitasBaru > 0) {
            this.kuantitas = Math.trunc(kuantitasBaru);
        }
    }

    // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang asli
    public hitungSubtotal(): number {
        return this.barang.getHarga() * this.kuantitas;
    }

    // Mencetak 1 baris ringkasan item keranjang belanja
    public tampilkanBarisItem(noUrut: number): void {
        const nm: string = this.barang.getNama().padEnd(32, " ");
        const qty: string = String(this.kuantitas).padStart(3, " ");
        const hrg: string = formatRupiah(this.barang.getHarga()).padStart(7, " ");
        const sub: string = formatRupiah(this.hitungSubtotal()).padStart(9, " ");
        console.log(`${noUrut}. ${nm} x ${qty} @ Rp ${hrg} = Rp ${sub}`);
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
// menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi {
    private readonly noTransaksi: string;
    private readonly daftarItem: ItemBelanja[] = []; // Padanan std::vector<ItemBelanja> di C++
    private uangBayar: number = 0;

    constructor(noTransaksi: string) {
        this.noTransaksi = noTransaksi;
    }

    public getNoTransaksi(): string { return this.noTransaksi; }
    // Fitur Baru (Aturan 21): 'readonly ItemBelanja[]' + shallow copy menjaga isi keranjang aman dari mutasi eksternal (mirip const vector&).
    public getDaftarItem(): readonly ItemBelanja[] { return [...this.daftarItem]; }
    public getUangBayar(): number { return this.uangBayar; }

    // Menjaga nominal uang bayar agar selalu >= 0
    public setUangBayar(nominal: number): void {
        this.uangBayar = nominal >= 0 ? Math.trunc(nominal) : 0;
    }

    public isKeranjangKosong(): boolean {
        return this.daftarItem.length === 0;
    }

    // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
    public tambahItem(barang: Barang, kuantitas: number): boolean {
        if (kuantitas <= 0) {
            return false;
        }
        let totalQtyBarangIni: number = kuantitas;
        for (const item of this.daftarItem) {
            if (item.getBarang() === barang) {
                totalQtyBarangIni += item.getKuantitas();
            }
        }
        if (!barang.isStokCukup(totalQtyBarangIni)) {
            return false;
        }
        this.daftarItem.push(new ItemBelanja(barang, kuantitas));
        return true;
    }

    // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
    public hitungTotalTagihan(): number {
        let total: number = 0;
        for (const item of this.daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public isPembayaranCukup(): boolean {
        return this.daftarItem.length > 0 && this.uangBayar >= this.hitungTotalTagihan();
    }

    public hitungKembalian(): number {
        const total: number = this.hitungTotalTagihan();
        return this.uangBayar >= total ? this.uangBayar - total : 0;
    }

    // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
    public prosesPelunasan(): void {
        if (!this.isPembayaranCukup()) {
            return;
        }
        for (const item of this.daftarItem) {
            item.getBarang().kurangiStok(item.getKuantitas());
        }
    }

    // Helper privat DRY (callback writer), setara 'tulisRingkasanPembayaran(ostream& os)' di C++
    private tulisRingkasanPembayaran(tulisBaris: (baris: string) => void): void {
        tulisBaris(`Total Tagihan         : Rp ${formatRupiah(this.hitungTotalTagihan())}`);
        tulisBaris(`Uang Dibayar          : Rp ${formatRupiah(this.uangBayar)}`);
        tulisBaris(`Uang Kembalian        : Rp ${formatRupiah(this.hitungKembalian())}`);
    }

    public cetakRingkasanKeranjang(): void {
        console.log("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        cetakGarisPemisah("-", 70);
        this.daftarItem.forEach((item: ItemBelanja, idx: number): void => {
            item.tampilkanBarisItem(idx + 1);
        });
        cetakGarisPemisah("-", 70);
        console.log(`TOTAL TAGIHAN BELANJA : Rp ${formatRupiah(this.hitungTotalTagihan())}`);
    }

    public cetakStruk(): void {
        console.log(`\n${"=".repeat(60)}`);
        console.log("          STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        console.log("=".repeat(60));
        console.log(`No. Transaksi         : ${this.noTransaksi}`);
        console.log("Waktu Transaksi       : 20/11/2026 14:00 WIB");
        cetakGarisPemisah("-", 60);
        this.daftarItem.forEach((item: ItemBelanja, idx: number): void => {
            item.tampilkanBarisItem(idx + 1);
        });
        cetakGarisPemisah("-", 60);
        this.tulisRingkasanPembayaran((baris: string): void => {
            console.log(baris);
        });
        console.log("=".repeat(60));
    }

    public eksporNotaBerkas(namaBerkas: string): void {
        const barisNota: string[] = [
            "========================================================================",
            "             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
            "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
            "========================================================================",
            `No. Transaksi         : ${this.noTransaksi}`,
            "Waktu Transaksi       : 20/11/2026 14:00 WIB",
            `Kasir / Engine        : PBO ${VERSI_PROGRAM} (Barang, ItemBelanja, Transaksi)`,
            `Identitas             : ${NAMA_PENGEMBANG} | ${namaMahasiswa} (${npmMahasiswa} / ${kelasMahasiswa})`,
            "------------------------------------------------------------------------",
            `${"Nama Barang".padEnd(33, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`,
            "------------------------------------------------------------------------",
        ];

        for (const item of this.daftarItem) {
            const b: Barang = item.getBarang();
            const nm: string = b.getNama().padEnd(33, " ");
            const qty: string = String(item.getKuantitas()).padStart(3, " ");
            const hrg: string = formatRupiah(b.getHarga()).padStart(9, " ");
            const sub: string = formatRupiah(item.hitungSubtotal()).padStart(10, " ");
            barisNota.push(`${nm}| ${qty} | Rp ${hrg} | Rp ${sub}`);
        }

        barisNota.push("------------------------------------------------------------------------");
        this.tulisRingkasanPembayaran((baris: string): void => {
            barisNota.push(baris);
        });
        barisNota.push(
            "========================================================================",
            "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.",
            "                    Terima Kasih Atas Kunjungan Anda!"
        );

        try {
            // Fitur Baru (Aturan 21): fs.writeFileSync menulis seluruh nota UTF-8 secara sinkron ke disk (padanan std::ofstream di C++).
            fs.writeFileSync(namaBerkas, `${barisNota.join("\n")}\n`, "utf8");
            console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkas}'`);
        } catch (_err: unknown) {
            console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}'.`);
        }
    }
}

// ============================================================================
// MODUL ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
// ============================================================================

function tampilkanHeaderProgram(): void {
    cetakGarisPemisah("=", 80);
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)");
    console.log("       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)");
    console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    cetakGarisPemisah("=", 80);
    console.log(`Identitas Pengembang : ${NAMA_PENGEMBANG}`);
    cetakGarisPemisah("-", 80);
    console.log("Identitas Mahasiswa  :");
    console.log(`Nama          : ${namaMahasiswa}`);
    console.log(`NPM           : ${npmMahasiswa}`);
    console.log(`Kelas         : ${kelasMahasiswa}`);
    console.log(`Versi Program : ${VERSI_PROGRAM}`);
    cetakGarisPemisah("-", 80);
}

function tampilkanFooterProgram(): void {
    cetakGarisPemisah("=", 80);
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
    console.log(`Versi Program : ${VERSI_PROGRAM}`);
    cetakGarisPemisah("=", 80);
}

// Inisialisasi tepat 4 barang acak master dosen ke dalam koleksi Barang[]
function inisialisasiKatalog(): Barang[] {
    return [
        new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30),
        new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25),
        new Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35),
        new Barang("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45),
    ];
}

function tampilkanTabelEtalase(etalase: readonly Barang[]): void {
    console.log("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
    cetakGarisPemisah("-", 93);
    console.log("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
    cetakGarisPemisah("-", 93);
    etalase.forEach((b: Barang, i: number): void => {
        b.tampilkanBaris(i + 1);
    });
    cetakGarisPemisah("-", 93);
}

function buatNomorTransaksi(urutan: number): string {
    return `TRX261120-${String(urutan).padStart(3, "0")}`;
}

async function layaniTransaksiPelanggan(noUrutTransaksi: number, etalase: readonly Barang[]): Promise<number> {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
    const trx: Transaksi = new Transaksi(buatNomorTransaksi(noUrutTransaksi));

    // Loop entri produk ke keranjang belanja milik objek Transaksi
    while (true) {
        tampilkanTabelEtalase(etalase);
        const barisPilihan: string | null = await bacaBaris(
            `Pilih Nomor Barang (1-${etalase.length}) atau 0 untuk Selesai: `
        );
        if (barisPilihan === null) {
            return 0;
        }
        const pilihan: number | null = parseBilanganBulat(barisPilihan);
        if (pilihan === null) {
            console.log("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.");
            continue;
        }

        if (pilihan === 0) {
            if (trx.isKeranjangKosong()) {
                console.log("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
                continue;
            }
            break;
        }

        if (pilihan < 1 || pilihan > etalase.length) {
            console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${etalase.length}.`);
            continue;
        }

        const target: Barang = etalase[pilihan - 1];
        const barisQty: string | null = await bacaBaris(
            `Masukkan Kuantitas Beli untuk [${target.getNama()}]: `
        );
        if (barisQty === null) {
            return 0;
        }
        const qty: number | null = parseBilanganBulat(barisQty);
        if (qty === null || qty <= 0) {
            console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
            continue;
        }

        if (!trx.tambahItem(target, qty)) {
            console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.`);
            continue;
        }

        console.log(`[OK] ${qty} unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.`);
    }

    trx.cetakRingkasanKeranjang();

    // Loop guarding pembayaran tunai hingga nominal uang cukup
    while (true) {
        const barisBayar: string | null = await bacaBaris("\nMasukkan Uang Tunai Pembayaran (Rp): ");
        if (barisBayar === null) {
            return 0;
        }
        const bayar: number | null = parseBilanganBulat(barisBayar);
        if (bayar === null) {
            console.log("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.");
            continue;
        }

        if (bayar < 0) {
            console.log("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.");
            continue;
        }

        trx.setUangBayar(bayar);
        if (trx.isPembayaranCukup()) {
            break;
        }

        const kekurangan: number = trx.hitungTotalTagihan() - trx.getUangBayar();
        console.log(`[PERINGATAN] Uang kurang sebesar Rp ${formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`);
    }

    // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
    trx.prosesPelunasan();
    trx.cetakStruk();
    trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);

    return trx.hitungTotalTagihan();
}

async function konfirmasiLanjutSesi(): Promise<boolean> {
    const baris: string | null = await bacaBaris(
        "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): "
    );
    if (baris === null) {
        return false;
    }
    return parseBilanganBulat(baris) === 1;
}

function tampilkanRekapitulasiShift(totalPelanggan: number, totalOmset: number, etalase: readonly Barang[]): void {
    console.log(`\n${"=".repeat(80)}`);
    console.log("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
    console.log("=".repeat(80));
    console.log(`Total Pelanggan Terlayani : ${totalPelanggan} Orang`);
    console.log(`Total Omset Penjualan     : Rp ${formatRupiah(totalOmset)}`);
    console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
    cetakGarisPemisah("-", 83);
    console.log("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |");
    cetakGarisPemisah("-", 83);
    etalase.forEach((b: Barang, i: number): void => {
        const no: string = String(i + 1).padStart(2, " ");
        const kd: string = b.getKode().padEnd(6, " ");
        const nm: string = b.getNama().padEnd(32, " ");
        const kat: string = b.getKategori().padEnd(18, " ");
        const stk: string = String(b.getStok()).padStart(9, " ");
        console.log(`| ${no} | ${kd} | ${nm} | ${kat} | ${stk} |`);
    });
    cetakGarisPemisah("-", 83);
}

// ============================================================================
// FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
// ============================================================================
async function main(): Promise<void> {
    tampilkanHeaderProgram();
    const etalase: Barang[] = inisialisasiKatalog();

    let totalPelanggan: number = 0;
    let totalOmset: number = 0;

    do {
        totalPelanggan++;
        totalOmset += await layaniTransaksiPelanggan(totalPelanggan, etalase);
    } while (await konfirmasiLanjutSesi());

    tampilkanRekapitulasiShift(totalPelanggan, totalOmset, etalase);
    tampilkanFooterProgram();
    rl.close();
}

main();

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> tampilkanHeaderProgram()
 *           -> inisialisasiKatalog() [buat 4 objek Barang di heap V8]
 *           -> Loop Sesi Kasir (do-while):
 *              a. Instansiasi Transaksi("TRX261120-00N")
 *              b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
 *                 -> trx.tambahItem(Barang, qty)
 *              c. trx.cetakRingkasanKeranjang() [delegasi ItemBelanja.hitungSubtotal()]
 *              d. Loop Pembayaran: validasi uangBayar >= hitungTotalTagihan()
 *              e. trx.prosesPelunasan() [memotong stok objek Barang asli di heap]
 *              f. trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *           -> tampilkanRekapitulasiShift() [audit omset & sisa stok etalase]
 *           -> tampilkanFooterProgram() -> rl.close() -> Selesai.
 *
 * 2. Catatan Teknis & Deep-Dive Pembeda Bahasa TypeScript vs C++ (Aturan 13 & 21):
 *    - Static Typing & Reference Semantics vs std::shared_ptr<Barang>:
 *      * Di C++, 'ItemBelanja' memakai 'std::shared_ptr<Barang>' agar tidak
 *        menyalin objek secara by-value dan aman dari dangling pointer.
 *      * Di TypeScript, seluruh instance class otomatis dialokasikan di heap dan
 *        dikelola Garbage Collector (GC). Tipe statis (Barang, ItemBelanja[],
 *        Promise<number>) mengunci kontrak antar-objek pada tahap compile-time
 *        tanpa overhead manual memory management.
 *    - Enkapsulasi 'private' & 'readonly':
 *      * TypeScript memvalidasi 'private' secara statis sebelum dieksekusi, mirip
 *        'private:' di C++, sedangkan 'readonly' mencegah penimpaan referensi
 *        seperti 'const' pada member C++.
 *    - Non-Blocking Event Loop + AsyncIterator (readline):
 *      * Karena I/O di Node.js bersifat asinkron, kita membungkus 'readline'
 *        dengan 'rl[Symbol.asyncIterator]()' dan 'async/await' agar alur kasir
 *        tetap terbaca sekuensial seperti 'std::cin >>' pada C++.
 *      * Di akhir program, 'rl.close()' wajib dipanggil supaya stream stdin
 *        dilepas dan proses Node.js tidak menggantung.
 *    - Strict Integer Parsing (parseBilanganBulat):
 *      * Di JS/TS, bawaan 'parseInt("12abc", 10)' justru menghasilkan angka 12!
 *        Dengan validasi regex /^[+-]?\d+$/ + Number.isSafeInteger(), kita
 *        menyamakan ketatnya validasi 'cin >>' C++ tanpa butuh cin.clear/ignore.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Memakai 'any' (misal '(rl as any)') padahal tipe asli sudah tersedia:
 *      Menghilangkan manfaat utama TypeScript strict mode dalam menangkap bug.
 *    - Lupa 'await' saat memanggil fungsi asinkron (bacaBaris / layaniTransaksiPelanggan):
 *      Mengakibatkan variabel berisi objek 'Promise { <pending> }', bukan nilai.
 *    - Menggunakan 'parseInt()' mentah tanpa regex batas string:
 *      Input salah seperti "2xyz" lolos sebagai angka 2 alih-alih ditolak [GALAT].
 *    - Lupa memanggil 'rl.close()' di ujung main():
 *      Program selesai mencetak footer namun terminal tidak kembali ke prompt.
 *    - Menaruh logika transaksi panjang langsung di dalam main():
 *      Melanggar aturan Clean Main Architecture (< 35 baris kode).
 * ============================================================================
 */
