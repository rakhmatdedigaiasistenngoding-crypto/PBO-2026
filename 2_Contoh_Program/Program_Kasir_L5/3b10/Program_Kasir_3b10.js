/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (JAVASCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b10.js
 * Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)
 *
 * Catatan Edukasi Standar Penamaan Internasional (Airbnb / MDN Style):
 * - Class             : PascalCase -> BarangKonsumsi, BarangRumahTangga
 * - Method & Variabel : camelCase  -> tanggalKadaluarsa, isMendekatiKadaluarsa
 * - Field Privat ES22 : #field     -> #kode, #tanggalKadaluarsa, #kondisiKemasan
 * ============================================================================
 */

"use strict";

const fs = require("fs");

class Barang {
    #kode;
    #nama;
    #kategori;
    #harga;
    #stok;

    static formatRupiah(nominal) {
        if (nominal === 0) return "0";
        const negatif = nominal < 0;
        const teks = String(Math.abs(Math.trunc(nominal)));
        let hasil = "";
        let hitung = 0;
        for (let i = teks.length - 1; i >= 0; i--) {
            hasil = teks[i] + hasil;
            hitung++;
            if (hitung % 3 === 0 && i > 0) hasil = "." + hasil;
        }
        return negatif ? "-" + hasil : hasil;
    }

    constructor(kode, nama, kategori, harga, stok) {
        this.#kode = kode;
        this.#nama = nama;
        this.#kategori = kategori;
        this.#harga = Math.max(0, harga);
        this.#stok = Math.max(0, stok);
    }

    getKode() { return this.#kode; }
    getNama() { return this.#nama; }
    getKategori() { return this.#kategori; }
    getHarga() { return this.#harga; }
    getStok() { return this.#stok; }
    setStok(stokBaru) { if (stokBaru >= 0) this.#stok = stokBaru; }
    isStokCukup(kuantitas) { return kuantitas > 0 && kuantitas <= this.#stok; }
    kurangiStok(kuantitas) { if (this.isStokCukup(kuantitas)) this.#stok -= kuantitas; }
    getJenisSubclass() { return "Barang"; }

    tampilkanBaris(noUrut) {
        console.log(
            `| ${String(noUrut).padStart(2)} | ${this.#kode.padEnd(6)} | ${this.#nama.padEnd(40)} | ` +
            `${this.#kategori.padEnd(18)} | ${this.getJenisSubclass().padEnd(17)} | ` +
            `Rp ${Barang.formatRupiah(this.#harga).padStart(9)} | ${String(this.#stok).padStart(4)} |`
        );
    }

    tampilkanDetail() {
        console.log(`Kode            : ${this.#kode}`);
        console.log(`Nama            : ${this.#nama}`);
        console.log(`Kategori        : ${this.#kategori}`);
        console.log(`Harga           : Rp ${Barang.formatRupiah(this.#harga)} (Stok: ${this.#stok})`);
    }
}

class BarangKonsumsi extends Barang {
    #tanggalKadaluarsa;

    constructor(kode, nama, kategori, harga, stok, tanggalKadaluarsa) {
        super(kode, nama, kategori, harga, stok);
        this.#tanggalKadaluarsa = tanggalKadaluarsa;
    }

    getTanggalKadaluarsa() { return this.#tanggalKadaluarsa; }

    isMendekatiKadaluarsa(sisaHariAmbang) {
        const bagian = this.#tanggalKadaluarsa.split("-");
        if (bagian.length !== 3) return false;
        const [dd, mm, yyyy] = bagian.map(Number);
        if (!dd || !mm || !yyyy || mm < 1 || mm > 12 || dd < 1 || dd > 31) return false;
        const tglExp = new Date(yyyy, mm - 1, dd);
        if (tglExp.getFullYear() !== yyyy || tglExp.getMonth() !== mm - 1 || tglExp.getDate() !== dd) {
            return false;
        }
        const sekarang = new Date();
        const hariIni = new Date(sekarang.getFullYear(), sekarang.getMonth(), sekarang.getDate());
        const sisaHari = Math.floor((tglExp - hariIni) / (1000 * 60 * 60 * 24));
        return sisaHari <= sisaHariAmbang;
    }

    getJenisSubclass() { return "BarangKonsumsi"; }

    tampilkanDetail() {
        super.tampilkanDetail();
        console.log(`Tgl. Kadaluarsa : ${this.#tanggalKadaluarsa}`);
        if (this.isMendekatiKadaluarsa(30)) {
            console.log("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!");
        }
    }
}

class BarangRumahTangga extends Barang {
    static #KONDISI_VALID = new Set(["BAIK", "RUSAK_RINGAN", "RUSAK_BERAT"]);
    #kondisiKemasan;

    constructor(kode, nama, kategori, harga, stok, kondisiKemasan) {
        super(kode, nama, kategori, harga, stok);
        this.#kondisiKemasan = BarangRumahTangga.#KONDISI_VALID.has(kondisiKemasan) ? kondisiKemasan : "BAIK";
    }

    getKondisiKemasan() { return this.#kondisiKemasan; }

    setKondisiKemasan(kondisi) {
        if (BarangRumahTangga.#KONDISI_VALID.has(kondisi)) {
            this.#kondisiKemasan = kondisi;
        }
    }

    getJenisSubclass() { return "BarangRumahTangga"; }

    tampilkanDetail() {
        super.tampilkanDetail();
        console.log(`Kondisi Kemasan : ${this.#kondisiKemasan}`);
    }
}

class ItemBelanja {
    #barang;
    #kuantitas;

    constructor(barang, kuantitas) {
        this.#barang = barang;
        this.#kuantitas = Math.max(0, kuantitas);
    }

    getBarang() { return this.#barang; }
    getKuantitas() { return this.#kuantitas; }
    hitungSubtotal() { return this.#barang ? this.#barang.getHarga() * this.#kuantitas : 0; }

    tampilkanBarisItem(noUrut) {
        if (!this.#barang) return;
        console.log(
            `${noUrut}. ${this.#barang.getNama().padEnd(40)} x ${String(this.#kuantitas).padStart(3)} ` +
            `@ Rp ${Barang.formatRupiah(this.#barang.getHarga()).padStart(7)} = ` +
            `Rp ${Barang.formatRupiah(this.hitungSubtotal()).padStart(9)}`
        );
    }
}

class Transaksi {
    static #NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static #VERSI_PROGRAM = "Versi 3b10";
    static #namaMahasiswa = "Budi Santoso";
    static #npmMahasiswa = "22081010099";
    static #kelasMahasiswa = "IF-26-PBO";

    #noTransaksi;
    #daftarItem = [];
    #uangBayar = 0;

    constructor(noTransaksi) {
        this.#noTransaksi = noTransaksi;
    }

    getNoTransaksi() { return this.#noTransaksi; }
    getUangBayar() { return this.#uangBayar; }
    setUangBayar(nominal) { this.#uangBayar = nominal >= 0 ? nominal : 0; }
    isKeranjangKosong() { return this.#daftarItem.length === 0; }

    tambahItem(barang, kuantitas) {
        if (!barang || kuantitas <= 0) return false;
        let totalQty = kuantitas;
        for (const item of this.#daftarItem) {
            if (item.getBarang() === barang) totalQty += item.getKuantitas();
        }
        if (!barang.isStokCukup(totalQty)) return false;
        this.#daftarItem.push(new ItemBelanja(barang, kuantitas));
        return true;
    }

    hitungTotalTagihan() {
        return this.#daftarItem.reduce((acc, item) => acc + item.hitungSubtotal(), 0);
    }

    isPembayaranCukup() { return !this.isKeranjangKosong() && this.#uangBayar >= this.hitungTotalTagihan(); }

    hitungKembalian() {
        const total = this.hitungTotalTagihan();
        return this.#uangBayar >= total ? this.#uangBayar - total : 0;
    }

    prosesPelunasan() {
        if (!this.isPembayaranCukup()) return;
        for (const item of this.#daftarItem) item.getBarang().kurangiStok(item.getKuantitas());
    }

    cetakRingkasanKeranjang() {
        console.log("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        console.log("-".repeat(78));
        this.#daftarItem.forEach((item, idx) => item.tampilkanBarisItem(idx + 1));
        console.log("-".repeat(78));
        console.log(`TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`);
    }

    cetakStruk() {
        console.log("\n" + "=".repeat(78));
        console.log("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        console.log("=".repeat(78));
        console.log(`No. Transaksi         : ${this.#noTransaksi}`);
        console.log("Waktu Transaksi       : 30/11/2026 14:00 WIB");
        console.log("-".repeat(78));
        this.#daftarItem.forEach((item, idx) => item.tampilkanBarisItem(idx + 1));
        console.log("-".repeat(78));
        console.log(`Total Tagihan         : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`);
        console.log(`Uang Dibayar          : Rp ${Barang.formatRupiah(this.#uangBayar)}`);
        console.log(`Uang Kembalian        : Rp ${Barang.formatRupiah(this.hitungKembalian())}`);
        console.log("=".repeat(78));
    }

    eksporNotaBerkas(namaBerkas) {
        const lines = [
            "=".repeat(78),
            "                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
            "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
            "=".repeat(78),
            `No. Transaksi         : ${this.#noTransaksi}`,
            "Waktu Transaksi       : 30/11/2026 14:00 WIB",
            `Kasir / Engine        : PBO ${Transaksi.#VERSI_PROGRAM} (Pewarisan: BarangKonsumsi & BarangRumahTangga)`,
            `Identitas             : ${Transaksi.#NAMA_PENGEMBANG} | ${Transaksi.#namaMahasiswa} (${Transaksi.#npmMahasiswa} / ${Transaksi.#kelasMahasiswa})`,
            "-".repeat(78),
            `${"Nama Barang".padEnd(40)}| ${"Qty".padStart(3)} | ${"Harga".padEnd(12)} | ${"Subtotal".padEnd(13)}`,
            "-".repeat(78)
        ];
        for (const item of this.#daftarItem) {
            const b = item.getBarang();
            lines.push(
                `${b.getNama().padEnd(40)}| ${String(item.getKuantitas()).padStart(3)} | ` +
                `Rp ${Barang.formatRupiah(b.getHarga()).padStart(9)} | ` +
                `Rp ${Barang.formatRupiah(item.hitungSubtotal()).padStart(10)}`
            );
        }
        lines.push(
            "-".repeat(78),
            `Total Tagihan         : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`,
            `Uang Dibayar          : Rp ${Barang.formatRupiah(this.#uangBayar)}`,
            `Uang Kembalian        : Rp ${Barang.formatRupiah(this.hitungKembalian())}`,
            "=".repeat(78),
            "     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.",
            "                      Terima Kasih Atas Kunjungan Anda!"
        );
        try {
            fs.writeFileSync(namaBerkas, lines.join("\n") + "\n", "utf8");
            console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkas}'`);
        } catch {
            console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}'.`);
        }
    }
}

class Kasir {
    static #NAMA_PENGEMBANG = "Rakhmat Dedi G";
    static #VERSI_PROGRAM = "Versi 3b10";
    static #namaMahasiswa = "Budi Santoso";
    static #npmMahasiswa = "22081010099";
    static #kelasMahasiswa = "IF-26-PBO";

    #prefixTransaksi;
    #etalase = [];
    #totalPelanggan = 0;
    #totalOmset = 0;
    #tokenQueue;
    #tokenIdx = 0;

    constructor(prefixTransaksi) {
        this.#prefixTransaksi = prefixTransaksi;
        this.#tokenQueue = fs.readFileSync(0, "utf8").trim().split(/\s+/).filter(Boolean);
        this.#inisialisasiKatalog();
    }

    #inisialisasiKatalog() {
        this.#etalase = [
            new BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "BAIK"),
            new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "15-06-2027"),
            new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"),
            new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "05-12-2026")
        ];
    }

    #bacaBilanganBulat(prompt) {
        while (true) {
            process.stdout.write(prompt);
            if (this.#tokenIdx >= this.#tokenQueue.length) return null;
            const tok = this.#tokenQueue[this.#tokenIdx++];
            if (/^-?\d+$/.test(tok)) return parseInt(tok, 10);
            console.log("[GALAT] Input harus berupa bilangan bulat!");
        }
    }

    tampilkanHeaderProgram() {
        console.log("=".repeat(80));
        console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)");
        console.log("        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)");
        console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        console.log("=".repeat(80));
        console.log(`Identitas Pengembang : ${Kasir.#NAMA_PENGEMBANG}`);
        console.log("-".repeat(80));
        console.log("Identitas Mahasiswa  :");
        console.log(`Nama          : ${Kasir.#namaMahasiswa}`);
        console.log(`NPM           : ${Kasir.#npmMahasiswa}`);
        console.log(`Kelas         : ${Kasir.#kelasMahasiswa}`);
        console.log(`Versi Program : ${Kasir.#VERSI_PROGRAM}`);
        console.log("-".repeat(80));
    }

    tampilkanFooterProgram() {
        console.log("=".repeat(80));
        console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        console.log("         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.");
        console.log(`Pengembang : ${Kasir.#NAMA_PENGEMBANG}`);
        console.log(`Mahasiswa  : ${Kasir.#namaMahasiswa} | NPM: ${Kasir.#npmMahasiswa} | Kelas: ${Kasir.#kelasMahasiswa}`);
        console.log(`Versi Program : ${Kasir.#VERSI_PROGRAM}`);
        console.log("=".repeat(80));
    }

    tampilkanDetailKatalog() {
        console.log("\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override tampilkanDetail):");
        console.log("-".repeat(80));
        for (const b of this.#etalase) {
            b.tampilkanDetail();
            console.log("-".repeat(80));
        }
    }

    tampilkanTabelEtalase() {
        console.log("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
        console.log("-".repeat(114));
        console.log("| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |");
        console.log("-".repeat(114));
        this.#etalase.forEach((b, i) => b.tampilkanBaris(i + 1));
        console.log("-".repeat(114));
    }

    prosesSatuPelanggan(noUrut) {
        console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrut} <<<`);
        const trx = new Transaksi(`${this.#prefixTransaksi}${String(noUrut).padStart(3, "0")}`);

        while (true) {
            this.tampilkanTabelEtalase();
            const pilihan = this.#bacaBilanganBulat(`Pilih Nomor Barang (1-${this.#etalase.length}) atau 0 untuk Selesai: `);
            if (pilihan === null) return 0;
            if (pilihan === 0) {
                if (trx.isKeranjangKosong()) {
                    console.log("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
                    continue;
                }
                break;
            }
            if (pilihan < 1 || pilihan > this.#etalase.length) {
                console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.#etalase.length}.`);
                continue;
            }
            const target = this.#etalase[pilihan - 1];
            const qty = this.#bacaBilanganBulat(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
            if (qty === null) return 0;
            if (qty <= 0) {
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
        while (true) {
            const bayar = this.#bacaBilanganBulat("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            if (bayar === null) return 0;
            if (bayar < 0) {
                console.log("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.");
                continue;
            }
            trx.setUangBayar(bayar);
            if (trx.isPembayaranCukup()) break;
            const kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
            console.log(`[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`);
        }

        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);
        return trx.hitungTotalTagihan();
    }

    tampilkanRekapitulasiShift() {
        console.log("\n" + "=".repeat(80));
        console.log("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        console.log("=".repeat(80));
        console.log(`Total Pelanggan Terlayani : ${this.#totalPelanggan} Orang`);
        console.log(`Total Omset Penjualan     : Rp ${Barang.formatRupiah(this.#totalOmset)}`);
        console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        console.log("-".repeat(91));
        console.log("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |");
        console.log("-".repeat(91));
        this.#etalase.forEach((b, i) => {
            console.log(
                `| ${String(i + 1).padStart(2)} | ${b.getKode().padEnd(6)} | ${b.getNama().padEnd(40)} | ` +
                `${b.getKategori().padEnd(18)} | ${String(b.getStok()).padStart(9)} |`
            );
        });
        console.log("-".repeat(91));
    }

    jalankanShift() {
        this.tampilkanHeaderProgram();
        this.tampilkanDetailKatalog();
        while (true) {
            this.#totalPelanggan++;
            this.#totalOmset += this.prosesSatuPelanggan(this.#totalPelanggan);
            const lanjut = this.#bacaBilanganBulat("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
            if (lanjut !== 1) break;
        }
        this.tampilkanRekapitulasiShift();
        this.tampilkanFooterProgram();
    }
}

const kasir = new Kasir("TRX261130-");
kasir.jalankanShift();
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main -> Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *         -> tampilkanDetailKatalog() [uji @Override tampilkanDetail()]
 *         -> Loop Shift -> prosesSatuPelanggan() -> rekapitulasi & footer.
 *
 * 2. Catatan Teknis Pewarisan (Inheritance):
 *    - Subclass mewarisi seluruh method publik & perilaku superclass 'Barang'.
 *    - Konstruktor subclass wajib memanggil konstruktor induk (super / base)
 *      lebih dulu agar atribut privat induk terinisialisasi sempurna.
 *    - Upcasting: koleksi bertipe 'Barang' dapat menyimpan 'BarangKonsumsi' dan
 *      'BarangRumahTangga' tanpa perlu mengubah 'ItemBelanja' atau 'Transaksi'.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh perintah lain sebelum pemanggilan konstruktor induk (super/base).
 *    - Mengakses langsung atribut 'private' milik superclass dari subclass
 *      (seharusnya lewat getter seperti getHarga() atau getNama()).
 * ============================================================================
 */
