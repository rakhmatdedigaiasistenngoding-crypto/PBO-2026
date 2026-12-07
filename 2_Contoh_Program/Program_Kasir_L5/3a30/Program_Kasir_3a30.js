// #region HEADER DOKUMENTASI & KONTEKS VERSI 3a30
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (JAVASCRIPT / NODE.JS)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a30.js
 * Versi Program : Versi 3a30 (Pure OOP Orchestration - Class Kasir / Controller)
 *
 * Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
 * Pada Versi 3a20, sistem sudah memodelkan 3 domain class ('Barang',
 * 'ItemBelanja', 'Transaksi'), tetapi seluruh fungsi orkestrasi kasir serta
 * objek 'readline' masih berada di ruang lingkup global (top-level).
 * Pada Versi 3a30 ini, program berevolusi menjadi PBO Murni (*Pure OOP
 * Orchestration*):
 *
 * 1. Penambahan Class ke-4 ('Kasir' sebagai Controller / Orchestrator):
 *    Seluruh fungsi prosedural luar pada 3a20 (`tampilkanHeaderProgram`,
 *    `tampilkanFooterProgram`, `inisialisasiKatalog`, `tampilkanTabelEtalase`,
 *    `buatNomorTransaksi`, `bacaBaris`, `parseBilanganBulat`,
 *    `layaniTransaksiPelanggan`, `konfirmasiLanjutSesi`,
 *    `tampilkanRekapitulasiShift`, `formatRupiah`, `cetakGarisPemisah`)
 *    dipindahkan ke dalam `class Kasir`. Tidak ada fungsi bebas prosedural di
 *    top-level selain `main()`.
 * 2. Enkapsulasi Stream Input (`#rl` & `#inputIterator`) di Dalam Class `Kasir`:
 *    Berbeda dari 3a20 yang menaruh `const rl` di global scope, pada 3a30
 *    siklus hidup `readline` dikelola sepenuhnya di dalam `Kasir` melalui
 *    private fields (`#rl`, `#inputIterator`) dan ditutup rapi di blok
 *    `try ... finally` pada akhir `jalankanShift()`.
 * 3. Komparasi C++ (Baseline Learning):
 *    - Di C++, `ItemBelanja` memakai `std::shared_ptr<Barang>` agar tidak
 *      menyalin objek by-value. Di JavaScript, objek class otomatis berupa
 *      referensi memori di heap yang dikelola Garbage Collector (GC).
 *    - Private class fields (`#kode`, `#rl`, `#inisialisasiKatalog()`) di
 *      ES2022+ dikunci langsung oleh runtime V8, setara `private:` di C++.
 *    - `std::vector` di C++ dipadankan dengan Array dinamis JS (`[]`).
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
 * Mengacu pada Airbnb JavaScript Style Guide & MDN Web Docs:
 * - Nama Berkas    : PascalCase_Versi -> Program_Kasir_3a30.js
 * - Nama Class     : PascalCase       -> Barang, ItemBelanja, Transaksi, Kasir
 *   (Alasan: membedakan blueprint ES6 Class dari variabel objek instansiasi)
 * - Method Publik  : camelCase        -> jalankanShift, prosesSatuPelanggan
 *   (Alasan: standar ekosistem JavaScript modern & konsistensi lintas method)
 * - Konstanta      : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: sinyal visual nilai konfigurasi tetap baca-saja)
 * - Private Fields & Methods: awalan pagar (#) -> #rl, #inisialisasiKatalog
 *   (Alasan: enkapsulasi sejati ES2022 yang mencegah akses dari luar class)
 * ============================================================================
 */
// #endregion

const fs = require("fs");             // Modul File System Node.js untuk ekspor nota UTF-8 (.txt), padanan <fstream> C++.
const readline = require("readline"); // Modul pembaca stream stdin berbasis event loop non-blocking, padanan <iostream> cin.

// ============================================================================
// KONFIGURASI IDENTITAS PROGRAM (KONSTANTA TAMPILAN HEADER & FOOTER)
// ============================================================================
const NAMA_PENGEMBANG = "Rakhmat Dedi G";
const VERSI_PROGRAM = "Versi 3a30";
const namaMahasiswa = "Budi Santoso";
const npmMahasiswa = "22081010099";
const kelasMahasiswa = "IF-26-PBO";

// ============================================================================
// === MULAI LOGIKA PROGRAM UTAMA (4 CLASS PURE OOP + ULTRA-CLEAN MAIN) ===
// ============================================================================

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
class Barang {
    #kode;
    #nama;
    #kategori;
    #harga;
    #stok;

    constructor(kode, nama, kategori, harga, stok) {
        this.#kode = String(kode);
        this.#nama = String(nama);
        this.#kategori = String(kategori);
        this.#harga = Math.max(0, Math.trunc(Number(harga)) || 0);
        this.#stok = Math.max(0, Math.trunc(Number(stok)) || 0);
    }

    // Helper privat kecil di domain class agar pemformatan Rupiah tidak butuh fungsi global
    #formatRupiah(nominal) {
        const bulat = Math.trunc(nominal);
        if (bulat === 0) {
            return "0";
        }
        const negatif = bulat < 0;
        const teksAngka = String(Math.abs(bulat));
        let hasil = "";
        let penghitungDigit = 0;

        for (let i = teksAngka.length - 1; i >= 0; i--) {
            hasil = teksAngka[i] + hasil;
            penghitungDigit++;
            if (penghitungDigit % 3 === 0 && i > 0) {
                hasil = "." + hasil;
            }
        }
        return negatif ? `-${hasil}` : hasil;
    }

    getKode() { return this.#kode; }
    getNama() { return this.#nama; }
    getKategori() { return this.#kategori; }
    getHarga() { return this.#harga; }
    getStok() { return this.#stok; }

    setStok(stokBaru) {
        if (typeof stokBaru === "number" && stokBaru >= 0) {
            this.#stok = Math.trunc(stokBaru);
        }
    }

    isStokCukup(kuantitas) {
        return kuantitas > 0 && kuantitas <= this.#stok;
    }

    kurangiStok(kuantitas) {
        if (this.isStokCukup(kuantitas)) {
            this.#stok -= kuantitas;
        }
    }

    // Lebar kolom nama = 40 karakter agar muat "Sampo Rambut Anti Ketombe Botol 160 ml" (38 char)
    tampilkanBaris(noUrut) {
        const no = String(noUrut).padStart(2, " ");
        const kd = this.#kode.padEnd(6, " ");
        const nm = this.#nama.padEnd(40, " ");
        const kat = this.#kategori.padEnd(18, " ");
        const hrg = this.#formatRupiah(this.#harga).padStart(9, " ");
        const stk = String(this.#stok).padStart(4, " ");
        console.log(`| ${no} | ${kd} | ${nm} | ${kat} | Rp ${hrg} | ${stk} |`);
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
class ItemBelanja {
    #barang;
    #kuantitas;

    constructor(barang, kuantitas) {
        // Referensi objek heap otomatis menunjuk objek Barang asli (padanan std::shared_ptr<Barang> C++)
        this.#barang = barang;
        this.#kuantitas = Math.max(0, Math.trunc(Number(kuantitas)) || 0);
    }

    #formatRupiah(nominal) {
        const bulat = Math.trunc(nominal);
        if (bulat === 0) {
            return "0";
        }
        const negatif = bulat < 0;
        const teksAngka = String(Math.abs(bulat));
        let hasil = "";
        let penghitungDigit = 0;

        for (let i = teksAngka.length - 1; i >= 0; i--) {
            hasil = teksAngka[i] + hasil;
            penghitungDigit++;
            if (penghitungDigit % 3 === 0 && i > 0) {
                hasil = "." + hasil;
            }
        }
        return negatif ? `-${hasil}` : hasil;
    }

    getBarang() { return this.#barang; }
    getKuantitas() { return this.#kuantitas; }

    setKuantitas(kuantitasBaru) {
        if (typeof kuantitasBaru === "number" && kuantitasBaru > 0) {
            this.#kuantitas = Math.trunc(kuantitasBaru);
        }
    }

    hitungSubtotal() {
        if (!this.#barang) {
            return 0;
        }
        return this.#barang.getHarga() * this.#kuantitas;
    }

    tampilkanBarisItem(noUrut) {
        if (!this.#barang) {
            return;
        }
        const nm = this.#barang.getNama().padEnd(40, " ");
        const qty = String(this.#kuantitas).padStart(3, " ");
        const hrg = this.#formatRupiah(this.#barang.getHarga()).padStart(7, " ");
        const sub = this.#formatRupiah(this.hitungSubtotal()).padStart(9, " ");
        console.log(`${noUrut}. ${nm} x ${qty} @ Rp ${hrg} = Rp ${sub}`);
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
class Transaksi {
    #noTransaksi;
    #daftarItem = []; // Padanan std::vector<ItemBelanja> di C++
    #uangBayar = 0;

    constructor(noTransaksi) {
        this.#noTransaksi = String(noTransaksi);
    }

    #formatRupiah(nominal) {
        const bulat = Math.trunc(nominal);
        if (bulat === 0) {
            return "0";
        }
        const negatif = bulat < 0;
        const teksAngka = String(Math.abs(bulat));
        let hasil = "";
        let penghitungDigit = 0;

        for (let i = teksAngka.length - 1; i >= 0; i--) {
            hasil = teksAngka[i] + hasil;
            penghitungDigit++;
            if (penghitungDigit % 3 === 0 && i > 0) {
                hasil = "." + hasil;
            }
        }
        return negatif ? `-${hasil}` : hasil;
    }

    // Helper privat agar ringkasan pembayaran di layar dan nota berkas tetap DRY
    #tulisRingkasanPembayaran(tulisBaris) {
        tulisBaris(`Total Tagihan         : Rp ${this.#formatRupiah(this.hitungTotalTagihan())}`);
        tulisBaris(`Uang Dibayar          : Rp ${this.#formatRupiah(this.#uangBayar)}`);
        tulisBaris(`Uang Kembalian        : Rp ${this.#formatRupiah(this.hitungKembalian())}`);
    }

    getNoTransaksi() { return this.#noTransaksi; }
    getDaftarItem() { return [...this.#daftarItem]; }
    getUangBayar() { return this.#uangBayar; }

    setUangBayar(nominal) {
        this.#uangBayar = (typeof nominal === "number" && nominal >= 0) ? Math.trunc(nominal) : 0;
    }

    isKeranjangKosong() {
        return this.#daftarItem.length === 0;
    }

    tambahItem(barang, kuantitas) {
        if (!barang || kuantitas <= 0) {
            return false;
        }
        let totalQtyBarangIni = kuantitas;
        for (const item of this.#daftarItem) {
            if (item.getBarang() === barang) {
                totalQtyBarangIni += item.getKuantitas();
            }
        }
        if (!barang.isStokCukup(totalQtyBarangIni)) {
            return false;
        }
        this.#daftarItem.push(new ItemBelanja(barang, kuantitas));
        return true;
    }

    hitungTotalTagihan() {
        let total = 0;
        for (const item of this.#daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    isPembayaranCukup() {
        return this.#daftarItem.length > 0 && this.#uangBayar >= this.hitungTotalTagihan();
    }

    hitungKembalian() {
        const total = this.hitungTotalTagihan();
        return this.#uangBayar >= total ? (this.#uangBayar - total) : 0;
    }

    prosesPelunasan() {
        if (!this.isPembayaranCukup()) {
            return;
        }
        for (const item of this.#daftarItem) {
            const barang = item.getBarang();
            if (barang) {
                barang.kurangiStok(item.getKuantitas());
            }
        }
    }

    cetakRingkasanKeranjang() {
        console.log("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        console.log("-".repeat(78));
        this.#daftarItem.forEach((item, idx) => {
            item.tampilkanBarisItem(idx + 1);
        });
        console.log("-".repeat(78));
        console.log(`TOTAL TAGIHAN BELANJA : Rp ${this.#formatRupiah(this.hitungTotalTagihan())}`);
    }

    cetakStruk() {
        console.log(`\n${"=".repeat(78)}`);
        console.log("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        console.log("=".repeat(78));
        console.log(`No. Transaksi         : ${this.#noTransaksi}`);
        console.log("Waktu Transaksi       : 30/11/2026 14:00 WIB");
        console.log("-".repeat(78));
        this.#daftarItem.forEach((item, idx) => {
            item.tampilkanBarisItem(idx + 1);
        });
        console.log("-".repeat(78));
        this.#tulisRingkasanPembayaran((baris) => {
            console.log(baris);
        });
        console.log("=".repeat(78));
    }

    eksporNotaBerkas(namaBerkas) {
        const barisNota = [
            "==============================================================================",
            "                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
            "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
            "==============================================================================",
            `No. Transaksi         : ${this.#noTransaksi}`,
            "Waktu Transaksi       : 30/11/2026 14:00 WIB",
            `Kasir / Engine        : PBO ${VERSI_PROGRAM} (Barang, ItemBelanja, Transaksi, Kasir)`,
            `Identitas             : ${NAMA_PENGEMBANG} | ${namaMahasiswa} (${npmMahasiswa} / ${kelasMahasiswa})`,
            "------------------------------------------------------------------------------",
            `${"Nama Barang".padEnd(40, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`,
            "------------------------------------------------------------------------------",
        ];

        for (const item of this.#daftarItem) {
            const b = item.getBarang();
            if (!b) {
                continue;
            }
            const nm = b.getNama().padEnd(40, " ");
            const qty = String(item.getKuantitas()).padStart(3, " ");
            const hrg = this.#formatRupiah(b.getHarga()).padStart(9, " ");
            const sub = this.#formatRupiah(item.hitungSubtotal()).padStart(10, " ");
            barisNota.push(`${nm}| ${qty} | Rp ${hrg} | Rp ${sub}`);
        }

        barisNota.push("------------------------------------------------------------------------------");
        this.#tulisRingkasanPembayaran((baris) => {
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
        } catch (_err) {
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
    #prefixTransaksi;
    #etalase;
    #totalPelangganTerlayani = 0;
    #totalOmsetShift = 0;
    #rl = null;            // Fitur Baru 3a30: Interface readline dikelola privat di dalam Kasir.
    #inputIterator = null; // Fitur Baru 3a30: AsyncIterator stdin dikelola privat di dalam Kasir.

    constructor(prefixTransaksi = "TRX261130-") {
        this.#prefixTransaksi = String(prefixTransaksi);
        this.#etalase = this.#inisialisasiKatalog();
    }

    getPrefixTransaksi() { return this.#prefixTransaksi; }
    getEtalase() { return [...this.#etalase]; }
    getTotalPelangganTerlayani() { return this.#totalPelangganTerlayani; }
    getTotalOmsetShift() { return this.#totalOmsetShift; }

    // --- Helper Privat Internal Class Kasir (ES2022 Private Methods '#') ---

    #inisialisasiKatalog() {
        return [
            new Barang("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20),
            new Barang("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35),
            new Barang("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30),
            new Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25),
        ];
    }

    #buatNomorTransaksi(urutan) {
        return `${this.#prefixTransaksi}${String(urutan).padStart(3, "0")}`;
    }

    #formatRupiah(nominal) {
        const bulat = Math.trunc(nominal);
        if (bulat === 0) {
            return "0";
        }
        const negatif = bulat < 0;
        const teksAngka = String(Math.abs(bulat));
        let hasil = "";
        let penghitungDigit = 0;

        for (let i = teksAngka.length - 1; i >= 0; i--) {
            hasil = teksAngka[i] + hasil;
            penghitungDigit++;
            if (penghitungDigit % 3 === 0 && i > 0) {
                hasil = "." + hasil;
            }
        }
        return negatif ? `-${hasil}` : hasil;
    }

    #cetakGarisPemisah(karakter, panjang) {
        console.log(karakter.repeat(panjang));
    }

    async #bacaBaris(promptText) {
        if (promptText !== undefined) {
            process.stdout.write(promptText);
        }
        if (!this.#inputIterator) {
            return null;
        }
        const hasil = await this.#inputIterator.next();
        return hasil.done ? null : hasil.value;
    }

    async #bacaBilanganBulat(promptText) {
        const baris = await this.#bacaBaris(promptText);
        if (baris === null) {
            return { eof: true, nilai: null };
        }
        const bersih = baris.trim();
        if (!/^[+-]?\d+$/.test(bersih)) {
            return { eof: false, nilai: null };
        }
        const nilai = Number(bersih);
        return { eof: false, nilai: Number.isSafeInteger(nilai) ? nilai : null };
    }

    async #konfirmasiLanjutSesi() {
        const hasil = await this.#bacaBilanganBulat(
            "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): "
        );
        if (hasil.eof) {
            return false;
        }
        return hasil.nilai === 1;
    }

    // --- Method Orkestrasi Publik Class Kasir ---

    tampilkanHeaderProgram() {
        this.#cetakGarisPemisah("=", 80);
        console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)");
        console.log("       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)");
        console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        this.#cetakGarisPemisah("=", 80);
        console.log(`Identitas Pengembang : ${NAMA_PENGEMBANG}`);
        this.#cetakGarisPemisah("-", 80);
        console.log("Identitas Mahasiswa  :");
        console.log(`Nama          : ${namaMahasiswa}`);
        console.log(`NPM           : ${npmMahasiswa}`);
        console.log(`Kelas         : ${kelasMahasiswa}`);
        console.log(`Versi Program : ${VERSI_PROGRAM}`);
        this.#cetakGarisPemisah("-", 80);
    }

    tampilkanFooterProgram() {
        this.#cetakGarisPemisah("=", 80);
        console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        console.log("         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.");
        console.log(`Pengembang : ${NAMA_PENGEMBANG}`);
        console.log(`Mahasiswa  : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
        console.log(`Versi Program : ${VERSI_PROGRAM}`);
        this.#cetakGarisPemisah("=", 80);
    }

    tampilkanTabelEtalase() {
        console.log("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
        this.#cetakGarisPemisah("-", 101);
        console.log("| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |");
        this.#cetakGarisPemisah("-", 101);
        this.#etalase.forEach((b, i) => {
            b.tampilkanBaris(i + 1);
        });
        this.#cetakGarisPemisah("-", 101);
    }

    async prosesSatuPelanggan() {
        const noUrutTransaksi = this.#totalPelangganTerlayani + 1;
        console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
        const trx = new Transaksi(this.#buatNomorTransaksi(noUrutTransaksi));

        // Loop entri produk ke keranjang belanja milik objek Transaksi
        while (true) {
            this.tampilkanTabelEtalase();
            const inputPilihan = await this.#bacaBilanganBulat(
                `Pilih Nomor Barang (1-${this.#etalase.length}) atau 0 untuk Selesai: `
            );
            if (inputPilihan.eof) {
                return false;
            }
            const pilihan = inputPilihan.nilai;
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

            if (pilihan < 1 || pilihan > this.#etalase.length) {
                console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.#etalase.length}.`);
                continue;
            }

            const target = this.#etalase[pilihan - 1];
            const inputQty = await this.#bacaBilanganBulat(
                `Masukkan Kuantitas Beli untuk [${target.getNama()}]: `
            );
            if (inputQty.eof) {
                return false;
            }
            const qty = inputQty.nilai;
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
            const inputBayar = await this.#bacaBilanganBulat("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            if (inputBayar.eof) {
                return false;
            }
            const bayar = inputBayar.nilai;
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

            const kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
            console.log(`[PERINGATAN] Uang kurang sebesar Rp ${this.#formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`);
        }

        // Pelunasan memicu mutasi stok, cetak struk terminal, ekspor nota .txt, & catat rekap shift
        trx.prosesPelunasan();
        trx.cetakStruk();
        trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);

        this.#totalPelangganTerlayani++;
        this.#totalOmsetShift += trx.hitungTotalTagihan();
        return true;
    }

    tampilkanRekapitulasiShift() {
        console.log(`\n${"=".repeat(80)}`);
        console.log("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        console.log("=".repeat(80));
        console.log(`Total Pelanggan Terlayani : ${this.#totalPelangganTerlayani} Orang`);
        console.log(`Total Omset Penjualan     : Rp ${this.#formatRupiah(this.#totalOmsetShift)}`);
        console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        this.#cetakGarisPemisah("-", 91);
        console.log("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |");
        this.#cetakGarisPemisah("-", 91);
        this.#etalase.forEach((b, i) => {
            const no = String(i + 1).padStart(2, " ");
            const kd = b.getKode().padEnd(6, " ");
            const nm = b.getNama().padEnd(40, " ");
            const kat = b.getKategori().padEnd(18, " ");
            const stk = String(b.getStok()).padStart(9, " ");
            console.log(`| ${no} | ${kd} | ${nm} | ${kat} | ${stk} |`);
        });
        this.#cetakGarisPemisah("-", 91);
    }

    async jalankanShift() {
        this.#rl = readline.createInterface({
            input: process.stdin,
            output: process.stdout,
            terminal: false,
        });
        this.#inputIterator = this.#rl[Symbol.asyncIterator]();

        // Fitur Baru 3a30: Blok try...finally menjamin this.#rl.close() tetap terpanggil walau terjadi error di tengah shift.
        try {
            this.tampilkanHeaderProgram();
            while (true) {
                const selesai = await this.prosesSatuPelanggan();
                if (!selesai) {
                    break;
                }
                if (!(await this.#konfirmasiLanjutSesi())) {
                    break;
                }
            }
            this.tampilkanRekapitulasiShift();
            this.tampilkanFooterProgram();
        } finally {
            if (this.#rl) {
                this.#rl.close();
                this.#rl = null;
                this.#inputIterator = null;
            }
        }
    }
}

// ============================================================================
// FUNGSI UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
// ============================================================================
async function main() {
    const kasir = new Kasir("TRX261130-");
    await kasir.jalankanShift();
}

// Fitur Baru 3a30: main().catch(...) menangkap error asinkron agar proses tidak menyisakan handle/rejection menggantung.
main().catch((err) => {
    console.error("[GALAT FATAL]", err instanceof Error ? err.message : String(err));
    process.exitCode = 1;
});

// #region LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main() -> new Kasir("TRX261130-") [inisialisasi katalog 4 Barang di heap V8]
 *           -> kasir.jalankanShift():
 *              a. Buka readline interface (#rl) & #inputIterator di dalam Kasir
 *              b. tampilkanHeaderProgram()
 *              c. Loop Shift:
 *                 - prosesSatuPelanggan():
 *                   1) Instansiasi Transaksi("TRX261130-00N")
 *                   2) tampilkanTabelEtalase() & validasi input -> trx.tambahItem()
 *                   3) trx.cetakRingkasanKeranjang()
 *                   4) Loop bayar tunai -> trx.prosesPelunasan()
 *                   5) trx.cetakStruk() & trx.eksporNotaBerkas("struk_TRX...txt")
 *                   6) Update #totalPelangganTerlayani & #totalOmsetShift
 *                 - #konfirmasiLanjutSesi()
 *              d. tampilkanRekapitulasiShift()
 *              e. tampilkanFooterProgram()
 *              f. Blok finally: this.#rl.close() -> Selesai bersih tanpa handle sisa.
 *
 * 2. Catatan Teknis, Komparasi C++, & Deep-Dive Fitur Baru (Versi 3a30):
 *    - Pure OOP Orchestration & Enkapsulasi Resource di Class `Kasir`:
 *      * Pada Versi 3a20, `rl` dan 10 fungsi kasir berada di level modul global.
 *        Pada Versi 3a30, seluruhnya masuk ke `Kasir`. Ini setara dengan
 *        memasukkan `std::cin` wrapper dan orkestrator shift ke dalam satu
 *        `class Kasir` pada C++.
 *    - Manajemen Siklus Hidup Stream (`try ... finally` + `main().catch(...)`):
 *      * Di C++, destruktor RAII otomatis menutup resource saat objek keluar
 *        dari scope. Di Node.js, stream `readline` tetap menahan event loop
 *        sampai `.close()` dipanggil eksplisit. Memasang `this.#rl.close()` di
 *        blok `finally` dalam `jalankanShift()` dan `main().catch(...)` di
 *        entry point mencegah proses menggantung saat exception muncul.
 *    - Referensi Materi Dasar Sebelumnya (Cross-Reference Pointer):
 *      * Pembahasan mendetail tentang ES2022 private `#`, `Symbol.asyncIterator`,
 *        `parseBilanganBulat` vs `parseInt`, dan `std::shared_ptr` tersedia di
 *        `Program_Kasir_3a20.js` bagian "LAMPIRAN FOOTER CATATAN TEKNIS".
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `const rl = readline.createInterface(...)` di luar class:
 *      Melanggar enkapsulasi Pure OOP 3a30 dan membuka stream bahkan sebelum
 *      `jalankanShift()` dipanggil.
 *    - Lupa menutup `#rl` di dalam blok `finally`:
 *      Jika terjadi error runtime di tengah transaksi, Node.js akan macet dan
 *      tidak pernah kembali ke prompt terminal.
 *    - Mengira method privat `#inisialisasiKatalog()` bisa dipanggil dari luar
 *      `class Kasir`: Di ES2022+, akses `#` dari luar class memicu `SyntaxError`.
 *    - Lupa `await` di `await kasir.jalankanShift()` atau `await this.prosesSatuPelanggan()`:
 *      Membuat program melompat ke rekapitulasi sebelum input pelanggan selesai.
 *    - Menulis fungsi helper global seperti `function formatRupiah(...)` di luar
 *      class: Melanggar aturan tanpa fungsi top-level selain `main()`.
 * ============================================================================
 */
// #endregion
