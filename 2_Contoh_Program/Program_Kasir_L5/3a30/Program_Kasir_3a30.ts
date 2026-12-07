// #region HEADER DOKUMENTASI & KONTEKS VERSI 3a30
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.ts
 * Versi Program : Versi 3a30 (Pure OOP Orchestration - Class Kasir / Controller)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, sistem sudah memodelkan 3 domain class ('Barang',
 * 'ItemBelanja', 'Transaksi'), namun seluruh fungsi orkestrasi kasir serta
 * stream 'readline' masih berada di ruang lingkup global (top-level).
 * Pada Versi 3a30 ini, program mencapai PBO Murni (*Pure OOP Orchestration*):
 *
 * 1. Penambahan Class ke-4 ('Kasir' sebagai Controller / Orchestrator):
 *    Seluruh fungsi prosedural luar pada 3a20 (`tampilkanHeaderProgram`,
 *    `tampilkanFooterProgram`, `inisialisasiKatalog`, `tampilkanTabelEtalase`,
 *    `buatNomorTransaksi`, `bacaBaris`, `parseBilanganBulat`,
 *    `layaniTransaksiPelanggan`, `konfirmasiLanjutSesi`,
 *    `tampilkanRekapitulasiShift`, `formatRupiah`, `cetakGarisPemisah`)
 *    dipindahkan ke dalam `class Kasir`. Tidak ada fungsi bebas prosedural di
 *    top-level selain `main()`.
 * 2. Enkapsulasi Stream Input (`private rl` & `private inputIterator`) di `Kasir`:
 *    Siklus hidup `readline.Interface` dan `AsyncIterator<string>` dikelola
 *    sepenuhnya di dalam `Kasir` dan ditutup aman di blok `try ... finally`
 *    pada akhir `jalankanShift()`.
 * 3. Komparasi C++ (Baseline Learning):
 *    - Di C++, `ItemBelanja` memakai `std::shared_ptr<Barang>` agar objek tidak
 *      disalin by-value. Di TypeScript, seluruh instance class otomatis berupa
 *      heap reference yang dikelola Garbage Collector (GC) serta divalidasi
 *      tipe statisnya oleh compiler TS sebelum runtime.
 *    - Modifier `private` dan `readonly` di TypeScript memetakan `private:`
 *      dan `const` member di C++.
 *    - `std::vector<ItemBelanja>` di C++ dipadankan dengan `ItemBelanja[]`.
 * 4. Katalog Master Dosen (4 Produk Acak - Missing Code Baseline):
 *    - BRG11 : Biskuit Kelapa Kaleng 450 g               (Makanan Ringan)     - Rp 25.000 | Stok: 20
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg              (Sembako)            - Rp 12.000 | Stok: 35
 *    - BRG13 : Kecap Manis Botol 600 ml                  (Bumbu Dapur)        - Rp 21.000 | Stok: 30
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml    (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
 * 5. Ultra-Clean Main Architecture (<= 15 Baris Kode):
 *    Fungsi `main()` cukup menginstansiasi `new Kasir("TRX261130-")` lalu
 *    memanggil `await kasir.jalankanShift()`.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Microsoft TypeScript Coding Guidelines & Google TS Style Guide:
 * - Nama Berkas    : PascalCase_Versi -> Program_Kasir_3a30.ts
 * - Nama Class     : PascalCase       -> Barang, ItemBelanja, Transaksi, Kasir
 *   (Alasan: membedakan tipe/blueprint class dari variabel instansiasi objek)
 * - Method/Atribut : camelCase        -> jalankanShift, prosesSatuPelanggan
 *   (Alasan: konvensi baku ekosistem TypeScript/JavaScript modern)
 * - Konstanta      : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: penanda visual konfigurasi global baca-saja)
 * - Enkapsulasi    : keyword `private` & `readonly` -> `private inisialisasiKatalog()`
 *   (Alasan: mengunci akses internal di tahap kompilasi tanpa mengubah output JS)
 * ============================================================================
 */
// #endregion

import * as fs from "fs";             // Modul File System Node.js untuk ekspor nota UTF-8 (.txt), padanan <fstream> C++.
import * as readline from "readline"; // Modul pembaca stream stdin berbasis event loop non-blocking, padanan <iostream> cin.

// ============================================================================
// KONFIGURASI IDENTITAS PROGRAM (KONSTANTA TAMPILAN HEADER & FOOTER)
// ============================================================================
const NAMA_PENGEMBANG: string = "Rakhmat Dedi G";
const VERSI_PROGRAM: string = "Versi 3a30";
const namaMahasiswa: string = "Budi Santoso";
const npmMahasiswa: string = "22081010099";
const kelasMahasiswa: string = "IF-26-PBO";

// ============================================================================
// === MULAI LOGIKA PROGRAM UTAMA (4 CLASS PURE OOP + ULTRA-CLEAN MAIN) ===
// ============================================================================

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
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

    // Helper privat kecil di domain class agar pemformatan Rupiah tidak butuh fungsi global
    private formatRupiah(nominal: number): string {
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

    public getKode(): string { return this.kode; }
    public getNama(): string { return this.nama; }
    public getKategori(): string { return this.kategori; }
    public getHarga(): number { return this.harga; }
    public getStok(): number { return this.stok; }

    public setStok(stokBaru: number): void {
        if (stokBaru >= 0) {
            this.stok = Math.trunc(stokBaru);
        }
    }

    public isStokCukup(kuantitas: number): boolean {
        return kuantitas > 0 && kuantitas <= this.stok;
    }

    public kurangiStok(kuantitas: number): void {
        if (this.isStokCukup(kuantitas)) {
            this.stok -= kuantitas;
        }
    }

    // Lebar kolom nama = 40 karakter agar muat "Sampo Rambut Anti Ketombe Botol 160 ml" (38 char)
    public tampilkanBaris(noUrut: number): void {
        const no: string = String(noUrut).padStart(2, " ");
        const kd: string = this.kode.padEnd(6, " ");
        const nm: string = this.nama.padEnd(40, " ");
        const kat: string = this.kategori.padEnd(18, " ");
        const hrg: string = this.formatRupiah(this.harga).padStart(9, " ");
        const stk: string = String(this.stok).padStart(4, " ");
        console.log(`| ${no} | ${kd} | ${nm} | ${kat} | Rp ${hrg} | ${stk} |`);
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
class ItemBelanja {
    private readonly barang: Barang;
    private kuantitas: number;

    constructor(barang: Barang, kuantitas: number) {
        // Referensi objek heap otomatis menunjuk objek Barang asli (padanan std::shared_ptr<Barang> C++)
        this.barang = barang;
        this.kuantitas = Math.max(0, Math.trunc(kuantitas));
    }

    private formatRupiah(nominal: number): string {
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

    public getBarang(): Barang { return this.barang; }
    public getKuantitas(): number { return this.kuantitas; }

    public setKuantitas(kuantitasBaru: number): void {
        if (kuantitasBaru > 0) {
            this.kuantitas = Math.trunc(kuantitasBaru);
        }
    }

    public hitungSubtotal(): number {
        return this.barang.getHarga() * this.kuantitas;
    }

    public tampilkanBarisItem(noUrut: number): void {
        const nm: string = this.barang.getNama().padEnd(40, " ");
        const qty: string = String(this.kuantitas).padStart(3, " ");
        const hrg: string = this.formatRupiah(this.barang.getHarga()).padStart(7, " ");
        const sub: string = this.formatRupiah(this.hitungSubtotal()).padStart(9, " ");
        console.log(`${noUrut}. ${nm} x ${qty} @ Rp ${hrg} = Rp ${sub}`);
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
class Transaksi {
    private readonly noTransaksi: string;
    private readonly daftarItem: ItemBelanja[] = []; // Padanan std::vector<ItemBelanja> di C++
    private uangBayar: number = 0;

    constructor(noTransaksi: string) {
        this.noTransaksi = noTransaksi;
    }

    private formatRupiah(nominal: number): string {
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

    // Helper privat agar ringkasan pembayaran di layar dan nota berkas tetap DRY
    private tulisRingkasanPembayaran(tulisBaris: (baris: string) => void): void {
        tulisBaris(`Total Tagihan         : Rp ${this.formatRupiah(this.hitungTotalTagihan())}`);
        tulisBaris(`Uang Dibayar          : Rp ${this.formatRupiah(this.uangBayar)}`);
        tulisBaris(`Uang Kembalian        : Rp ${this.formatRupiah(this.hitungKembalian())}`);
    }

    public getNoTransaksi(): string { return this.noTransaksi; }
    public getDaftarItem(): readonly ItemBelanja[] { return [...this.daftarItem]; }
    public getUangBayar(): number { return this.uangBayar; }

    public setUangBayar(nominal: number): void {
        this.uangBayar = nominal >= 0 ? Math.trunc(nominal) : 0;
    }

    public isKeranjangKosong(): boolean {
        return this.daftarItem.length === 0;
    }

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

    public prosesPelunasan(): void {
        if (!this.isPembayaranCukup()) {
            return;
        }
        for (const item of this.daftarItem) {
            item.getBarang().kurangiStok(item.getKuantitas());
        }
    }

    public cetakRingkasanKeranjang(): void {
        console.log("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        console.log("-".repeat(78));
        this.daftarItem.forEach((item: ItemBelanja, idx: number): void => {
            item.tampilkanBarisItem(idx + 1);
        });
        console.log("-".repeat(78));
        console.log(`TOTAL TAGIHAN BELANJA : Rp ${this.formatRupiah(this.hitungTotalTagihan())}`);
    }

    public cetakStruk(): void {
        console.log(`\n${"=".repeat(78)}`);
        console.log("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        console.log("=".repeat(78));
        console.log(`No. Transaksi         : ${this.noTransaksi}`);
        console.log("Waktu Transaksi       : 30/11/2026 14:00 WIB");
        console.log("-".repeat(78));
        this.daftarItem.forEach((item: ItemBelanja, idx: number): void => {
            item.tampilkanBarisItem(idx + 1);
        });
        console.log("-".repeat(78));
        this.tulisRingkasanPembayaran((baris: string): void => {
            console.log(baris);
        });
        console.log("=".repeat(78));
    }

    public eksporNotaBerkas(namaBerkas: string): void {
        const barisNota: string[] = [
            "==============================================================================",
            "                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
            "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
            "==============================================================================",
            `No. Transaksi         : ${this.noTransaksi}`,
            "Waktu Transaksi       : 30/11/2026 14:00 WIB",
            `Kasir / Engine        : PBO ${VERSI_PROGRAM} (Barang, ItemBelanja, Transaksi, Kasir)`,
            `Identitas             : ${NAMA_PENGEMBANG} | ${namaMahasiswa} (${npmMahasiswa} / ${kelasMahasiswa})`,
            "------------------------------------------------------------------------------",
            `${"Nama Barang".padEnd(40, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`,
            "------------------------------------------------------------------------------",
        ];

        for (const item of this.daftarItem) {
            const b: Barang = item.getBarang();
            const nm: string = b.getNama().padEnd(40, " ");
            const qty: string = String(item.getKuantitas()).padStart(3, " ");
            const hrg: string = this.formatRupiah(b.getHarga()).padStart(9, " ");
            const sub: string = this.formatRupiah(item.hitungSubtotal()).padStart(10, " ");
            barisNota.push(`${nm}| ${qty} | Rp ${hrg} | Rp ${sub}`);
        }

        barisNota.push("------------------------------------------------------------------------------");
        this.tulisRingkasanPembayaran((baris: string): void => {
            barisNota.push(baris);
        });
        barisNota.push(
            "==============================================================================",
            "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.",
            "                      Terima Kasih Atas Kunjungan Anda!"
        );

        try {
            fs.writeFileSync(namaBerkas, `${barisNota.join("\n")}\n`, "utf8");
            console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkas}'`);
        } catch (_err: unknown) {
            console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}'.`);
        }
    }
}

// ============================================================================
// CLASS 4: KASIR (CONTROLLER & PURE OOP ORCHESTRATOR SESI SHIFT)
// ============================================================================
// Fitur Baru 3a30: Seluruh fungsi prosedural luar dan lifecycle 'readline'
// dienkapsulasi di dalam Class 'Kasir' agar tidak ada fungsi global selain main().
class Kasir {
    private readonly prefixTransaksi: string;
    private readonly etalase: Barang[];
    private totalPelangganTerlayani: number = 0;
    private totalOmsetShift: number = 0;
    private rl: readline.Interface | null = null;               // Fitur Baru 3a30: Interface readline dikelola privat di Kasir.
    private inputIterator: AsyncIterator<string> | null = null; // Fitur Baru 3a30: AsyncIterator stdin dikelola privat di Kasir.

    constructor(prefixTransaksi: string = "TRX261130-") {
        this.prefixTransaksi = prefixTransaksi;
        this.etalase = this.inisialisasiKatalog();
    }

    public getPrefixTransaksi(): string { return this.prefixTransaksi; }
    public getEtalase(): readonly Barang[] { return [...this.etalase]; }
    public getTotalPelangganTerlayani(): number { return this.totalPelangganTerlayani; }
    public getTotalOmsetShift(): number { return this.totalOmsetShift; }

    // --- Helper Privat Internal Class Kasir (modifier 'private') ---

    private inisialisasiKatalog(): Barang[] {
        return [
            new Barang("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20),
            new Barang("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35),
            new Barang("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30),
            new Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25),
        ];
    }

    private buatNomorTransaksi(urutan: number): string {
        return `${this.prefixTransaksi}${String(urutan).padStart(3, "0")}`;
    }

    private formatRupiah(nominal: number): string {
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

    private cetakGarisPemisah(karakter: string, panjang: number): void {
        console.log(karakter.repeat(panjang));
    }

    private async bacaBaris(promptText?: string): Promise<string | null> {
        if (promptText !== undefined) {
            process.stdout.write(promptText);
        }
        if (this.inputIterator === null) {
            return null;
        }
        const hasil: IteratorResult<string> = await this.inputIterator.next();
        return hasil.done ? null : hasil.value;
    }

    private async bacaBilanganBulat(promptText: string): Promise<{ eof: boolean; nilai: number | null }> {
        const baris: string | null = await this.bacaBaris(promptText);
        if (baris === null) {
            return { eof: true, nilai: null };
        }
        const bersih: string = baris.trim();
        if (!/^[+-]?\d+$/.test(bersih)) {
            return { eof: false, nilai: null };
        }
        const nilai: number = Number(bersih);
        return { eof: false, nilai: Number.isSafeInteger(nilai) ? nilai : null };
    }

    private async konfirmasiLanjutSesi(): Promise<boolean> {
        const hasil: { eof: boolean; nilai: number | null } = await this.bacaBilanganBulat(
            "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): "
        );
        if (hasil.eof) {
            return false;
        }
        return hasil.nilai === 1;
    }

    // --- Method Orkestrasi Publik Class Kasir ---

    public tampilkanHeaderProgram(): void {
        this.cetakGarisPemisah("=", 80);
        console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)");
        console.log("       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)");
        console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        this.cetakGarisPemisah("=", 80);
        console.log(`Identitas Pengembang : ${NAMA_PENGEMBANG}`);
        this.cetakGarisPemisah("-", 80);
        console.log("Identitas Mahasiswa  :");
        console.log(`Nama          : ${namaMahasiswa}`);
        console.log(`NPM           : ${npmMahasiswa}`);
        console.log(`Kelas         : ${kelasMahasiswa}`);
        console.log(`Versi Program : ${VERSI_PROGRAM}`);
        this.cetakGarisPemisah("-", 80);
    }

    public tampilkanFooterProgram(): void {
        this.cetakGarisPemisah("=", 80);
        console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        console.log("         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.");
        console.log(`Pengembang : ${NAMA_PENGEMBANG}`);
        console.log(`Mahasiswa  : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
        console.log(`Versi Program : ${VERSI_PROGRAM}`);
        this.cetakGarisPemisah("=", 80);
    }

    public tampilkanTabelEtalase(): void {
        console.log("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
        this.cetakGarisPemisah("-", 101);
        console.log("| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |");
        this.cetakGarisPemisah("-", 101);
        this.etalase.forEach((b: Barang, i: number): void => {
            b.tampilkanBaris(i + 1);
        });
        this.cetakGarisPemisah("-", 101);
    }

    public async prosesSatuPelanggan(): Promise<boolean> {
        const noUrutTransaksi: number = this.totalPelangganTerlayani + 1;
        console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
        const trx: Transaksi = new Transaksi(this.buatNomorTransaksi(noUrutTransaksi));

        // Loop entri produk ke keranjang belanja milik objek Transaksi
        while (true) {
            this.tampilkanTabelEtalase();
            const inputPilihan = await this.bacaBilanganBulat(
                `Pilih Nomor Barang (1-${this.etalase.length}) atau 0 untuk Selesai: `
            );
            if (inputPilihan.eof) {
                return false;
            }
            const pilihan: number | null = inputPilihan.nilai;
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

            if (pilihan < 1 || pilihan > this.etalase.length) {
                console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.etalase.length}.`);
                continue;
            }

            const target: Barang = this.etalase[pilihan - 1];
            const inputQty = await this.bacaBilanganBulat(
                `Masukkan Kuantitas Beli untuk [${target.getNama()}]: `
            );
            if (inputQty.eof) {
                return false;
            }
            const qty: number | null = inputQty.nilai;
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
            const inputBayar = await this.bacaBilanganBulat("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            if (inputBayar.eof) {
                return false;
            }
            const bayar: number | null = inputBayar.nilai;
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
            console.log(`[PERINGATAN] Uang kurang sebesar Rp ${this.formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`);
        }

        // Pelunasan memicu mutasi stok, cetak struk terminal, ekspor nota .txt, & catat rekap shift
        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);

        this.totalPelangganTerlayani++;
        this.totalOmsetShift += trx.hitungTotalTagihan();
        return true;
    }

    public tampilkanRekapitulasiShift(): void {
        console.log(`\n${"=".repeat(80)}`);
        console.log("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        console.log("=".repeat(80));
        console.log(`Total Pelanggan Terlayani : ${this.totalPelangganTerlayani} Orang`);
        console.log(`Total Omset Penjualan     : Rp ${this.formatRupiah(this.totalOmsetShift)}`);
        console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        this.cetakGarisPemisah("-", 91);
        console.log("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |");
        this.cetakGarisPemisah("-", 91);
        this.etalase.forEach((b: Barang, i: number): void => {
            const no: string = String(i + 1).padStart(2, " ");
            const kd: string = b.getKode().padEnd(6, " ");
            const nm: string = b.getNama().padEnd(40, " ");
            const kat: string = b.getKategori().padEnd(18, " ");
            const stk: string = String(b.getStok()).padStart(9, " ");
            console.log(`| ${no} | ${kd} | ${nm} | ${kat} | ${stk} |`);
        });
        this.cetakGarisPemisah("-", 91);
    }

    public async jalankanShift(): Promise<void> {
        this.rl = readline.createInterface({
            input: process.stdin,
            output: process.stdout,
            terminal: false,
        });
        this.inputIterator = this.rl[Symbol.asyncIterator]();

        // Fitur Baru 3a30: Blok try...finally menjamin this.rl.close() selalu dijalankan walau terjadi exception.
        try {
            this.tampilkanHeaderProgram();
            while (true) {
                const selesai: boolean = await this.prosesSatuPelanggan();
                if (!selesai) {
                    break;
                }
                if (!(await this.konfirmasiLanjutSesi())) {
                    break;
                }
            }
            this.tampilkanRekapitulasiShift();
            this.tampilkanFooterProgram();
        } finally {
            if (this.rl !== null) {
                this.rl.close();
                this.rl = null;
                this.inputIterator = null;
            }
        }
    }
}

// ============================================================================
// FUNGSI UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
// ============================================================================
async function main(): Promise<void> {
    const kasir: Kasir = new Kasir("TRX261130-");
    await kasir.jalankanShift();
}

// Fitur Baru 3a30: main().catch(...) menangani rejection asinkron agar tidak meninggalkan unhandled error.
main().catch((err: unknown): void => {
    console.error("[GALAT FATAL]", err instanceof Error ? err.message : String(err));
    process.exitCode = 1;
});

// #region LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> new Kasir("TRX261130-") [inisialisasi katalog 4 Barang di heap]
 *           -> kasir.jalankanShift():
 *              a. Buka readline.Interface & AsyncIterator<string> di dalam Kasir
 *              b. tampilkanHeaderProgram()
 *              c. Loop Shift:
 *                 - prosesSatuPelanggan():
 *                   1) Instansiasi Transaksi("TRX261130-00N")
 *                   2) tampilkanTabelEtalase() & validasi input -> trx.tambahItem()
 *                   3) trx.cetakRingkasanKeranjang()
 *                   4) Loop bayar tunai -> trx.prosesPelunasan()
 *                   5) trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *                   6) Update totalPelangganTerlayani & totalOmsetShift
 *                 - konfirmasiLanjutSesi()
 *              d. tampilkanRekapitulasiShift()
 *              e. tampilkanFooterProgram()
 *              f. Blok finally: this.rl.close() -> Selesai bersih tanpa handle sisa.
 *
 * 2. Catatan Teknis, Komparasi C++, & Deep-Dive Fitur Baru (Versi 3a30):
 *    - Pure OOP Orchestration & Enkapsulasi Resource di Class `Kasir`:
 *      * Pada Versi 3a20, `rl` dan 10 fungsi kasir masih berada di level modul.
 *        Pada Versi 3a30, seluruh alur dienkapsulasi ke `class Kasir` dengan
 *        tipe ketat (`readline.Interface | null`, `AsyncIterator<string> | null`).
 *    - Manajemen Siklus Hidup Stream (`try ... finally` + `main().catch(...)`):
 *      * Tidak seperti C++ yang menutup resource otomatis lewat destruktor RAII,
 *        stream `readline` di Node.js menahan event loop sampai `.close()`
 *        dipanggil. Blok `finally` di `jalankanShift()` dan `main().catch(...)`
 *        menjamin resource tertutup rapi dalam kondisi normal maupun error.
 *    - Referensi Materi Dasar Sebelumnya (Cross-Reference Pointer):
 *      * Penjelasan mendalam mengenai `private` & `readonly` vs `private:` C++,
 *        `Symbol.asyncIterator`, regex `bacaBilanganBulat`, dan `std::shared_ptr`
 *        tersedia di `Program_Kasir_3a20.ts` bagian "LAMPIRAN FOOTER CATATAN TEKNIS".
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `rl = readline.createInterface(...)` di luar `class Kasir`:
 *      Melanggar arsitektur Pure OOP Orchestration 3a30 dan membuka stream
 *      stdin sebelum `jalankanShift()` dijalankan.
 *    - Mengabaikan nilai `null` pada `this.rl` atau `this.inputIterator`:
 *      Dalam TypeScript strict mode (`strictNullChecks`), compiler langsung
 *      menolak akses properti nullable sebelum diperiksa (`!== null`).
 *    - Lupa memanggil `this.rl.close()` di blok `finally`:
 *      Jika terjadi error runtime saat shift berlangsung, proses Node.js akan
 *      tetap menggantung menunggu stdin.
 *    - Lupa `await` pada `await kasir.jalankanShift()` atau `await this.prosesSatuPelanggan()`:
 *      Membuat eksekusi melompat langsung ke `finally` sebelum transaksi usai.
 *    - Menulis fungsi prosedural bebas di top-level selain `main()`:
 *      Melanggar kontrak arsitektur 4 class murni pada Versi 3a30.
 * ============================================================================
 */
// #endregion
