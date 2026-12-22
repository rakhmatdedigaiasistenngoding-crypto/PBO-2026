/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (JAVASCRIPT / NODE.JS)
 * ============================================================================
 * Nama Program  : Program_Kasir_3a20.js
 * Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)
 *
 * Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
 * Pada Versi 3a10, kita baru membungkus data produk ke dalam Class 'Barang',
 * sementara keranjang belanja dan pembayaran masih diurus oleh fungsi prosedural
 * biasa di luar class. Pada Versi 3a20 ini, arsitektur berevolusi menjadi PBO
 * kolaboratif penuh (Multi-Class Object Collaboration):
 *
 * 1. Dekomposisi Entitas Transaksi (Separation of Concerns):
 *    Sistem dibagi menjadi 3 ES6 Class berkohesi tinggi:
 *    - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
 *    - Class 'ItemBelanja' : Mewakili satu baris item di keranjang belanja.
 *    - Class 'Transaksi'   : Mengelola siklus nota, pembayaran, & ekspor struk.
 * 2. Relasi Asosiasi (ItemBelanja -> Barang) vs std::shared_ptr di C++:
 *    - Di C++, 'ItemBelanja' butuh smart pointer 'std::shared_ptr<Barang>' agar
 *      tidak menyalin objek secara by-value.
 *    - Di JavaScript (Node.js V8), semua objek Class otomatis berupa referensi
 *      memori di heap dengan Garbage Collector (GC)! Menyimpan objek 'Barang' di
 *      dalam 'ItemBelanja' otomatis menunjuk ke objek etalase asli.
 * 3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
 *    'Transaksi' menampung kumpulan objek 'ItemBelanja' dalam array dinamis
 *    '#daftarItem = []' (padanan 'std::vector<ItemBelanja>' di C++).
 * 4. Delegasi Pesan Antar-Objek (Message Passing):
 *    - 'ItemBelanja.hitungSubtotal()' meminta harga dari 'this.#barang.getHarga()'.
 *    - 'Transaksi.hitungTotalTagihan()' menjumlahkan 'item.hitungSubtotal()'.
 *    - 'Transaksi.prosesPelunasan()' memerintahkan 'barang.kurangiStok()'.
 * 5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
 *    - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
 *    - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
 * 6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
 *    Fungsi main() tetap super ramping karena logika didelegasikan ke objek.
 *
 * Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
 * Mengacu pada Airbnb JavaScript Style Guide & MDN Web Docs:
 * - Nama Berkas    : PascalCase_Versi -> Program_Kasir_3a20.js
 * - Nama Class     : PascalCase       -> Barang, ItemBelanja, Transaksi
 *   (Alasan: membedakan blueprint ES6 Class dari variabel objek hasil instansiasi)
 * - Method/Variabel: camelCase        -> getKode, hitungSubtotal, noTransaksi
 *   (Alasan: konvensi standar komunitas JavaScript modern)
 * - Konstanta      : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
 *   (Alasan: penanda visual bahwa nilai adalah konfigurasi tetap baca-saja)
 * - Private Fields : awalan pagar (#) -> #kode, #stok, #daftarItem
 *   (Alasan: enkapsulasi sejati standar ES2022 yang dikunci langsung di level runtime V8)
 * ============================================================================
 */

const fs = require('fs');             // Fitur Baru (Aturan 21): Modul Node.js File System untuk menulis berkas struk (.txt), padanan <fstream> di C++.
const readline = require('readline'); // Fitur Baru (Aturan 21): Modul pembaca aliran stdin per baris berbasis event loop non-blocking (padanan <iostream> cin).

// ============================================================================
// KONFIGURASI IDENTITAS & JEMBATAN INPUT TERMINAL (ASYNC READLINE)
// ============================================================================
// Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
// Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
const NAMA_PENGEMBANG = "Rakhmat Dedi G";
const VERSI_PROGRAM = "Versi 3a20";
const namaMahasiswa = "Budi Santoso";
const npmMahasiswa = "22081010099";
const kelasMahasiswa = "IF-26-PBO";

const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: false,
});

// Fitur Baru (Aturan 21): Symbol.asyncIterator mengubah stream readline menjadi antrean baris asinkron yang bisa ditunggu dengan 'await'.
const inputIterator = rl[Symbol.asyncIterator]();

async function bacaBaris(promptText) {
    if (promptText !== undefined) {
        // Komparasi C++: process.stdout.write() mencetak tanpa baris baru (seperti std::cout tanpa "\n").
        process.stdout.write(promptText);
    }
    const hasil = await inputIterator.next();
    return hasil.done ? null : hasil.value;
}

// Parser bilangan bulat ketat: menolak teks kosong, huruf, atau angka campuran seperti "12abc" (padanan ketat cin >> int).
function parseBilanganBulat(teks) {
    const bersih = teks.trim();
    if (!/^[+-]?\d+$/.test(bersih)) {
        return null;
    }
    const nilai = Number(bersih);
    return Number.isSafeInteger(nilai) ? nilai : null;
}

// Utilitas pemformat angka Rupiah dengan pemisah ribuan titik (contoh: 104000 -> "104.000")
function formatRupiah(nominal) {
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

function cetakGarisPemisah(karakter, panjang) {
    // Komparasi C++: console.log() otomatis menambah baris baru di akhir seperti 'std::cout << ... << "\n"'.
    console.log(karakter.repeat(panjang));
}

// ============================================================================
// CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
// ============================================================================
// Catatan PBO (Aturan 13): JavaScript bersifat dynamically typed (tidak menulis
// tipe data seperti 'int'/'string' di deklarasi), namun tetap mendukung enkapsulasi
// murni lewat Private Class Fields (#atribut) yang setara dengan 'private:' di C++.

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

    getKode() { return this.#kode; }
    getNama() { return this.#nama; }
    getKategori() { return this.#kategori; }
    getHarga() { return this.#harga; }
    getStok() { return this.#stok; }

    // Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
    setStok(stokBaru) {
        if (typeof stokBaru === "number" && stokBaru >= 0) {
            this.#stok = Math.trunc(stokBaru);
        }
    }

    // Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
    isStokCukup(kuantitas) {
        return kuantitas > 0 && kuantitas <= this.#stok;
    }

    // Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
    kurangiStok(kuantitas) {
        if (this.isStokCukup(kuantitas)) {
            this.#stok -= kuantitas;
        }
    }

    // Komparasi C++: padStart/padEnd menggantikan manipulator <iomanip> (setw, left, right).
    tampilkanBaris(noUrut) {
        const no = String(noUrut).padStart(2, " ");
        const kd = this.#kode.padEnd(6, " ");
        const nm = this.#nama.padEnd(32, " ");
        const kat = this.#kategori.padEnd(18, " ");
        const hrg = formatRupiah(this.#harga).padStart(9, " ");
        const stk = String(this.#stok).padStart(4, " ");
        console.log(`| ${no} | ${kd} | ${nm} | ${kat} | Rp ${hrg} | ${stk} |`);
    }
}

// ============================================================================
// CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
// ============================================================================
// Analogi Gen-Z: 'this.#barang' ibarat "link Google Maps" menuju lokasi objek
// Barang asli di memori heap (bukan fotokopi nilainya!). Berbeda dengan C++ yang
// harus memakai std::shared_ptr<Barang> agar objek tidak terduplikasi saat disimpan.

class ItemBelanja {
    #barang;
    #kuantitas;

    constructor(barang, kuantitas) {
        this.#barang = barang;
        this.#kuantitas = Math.max(0, Math.trunc(Number(kuantitas)) || 0);
    }

    getBarang() { return this.#barang; }
    getKuantitas() { return this.#kuantitas; }

    setKuantitas(kuantitasBaru) {
        if (typeof kuantitasBaru === "number" && kuantitasBaru > 0) {
            this.#kuantitas = Math.trunc(kuantitasBaru);
        }
    }

    // Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang asli
    hitungSubtotal() {
        if (!this.#barang) {
            return 0;
        }
        return this.#barang.getHarga() * this.#kuantitas;
    }

    // Mencetak 1 baris ringkasan item keranjang belanja
    tampilkanBarisItem(noUrut) {
        if (!this.#barang) {
            return;
        }
        const nm = this.#barang.getNama().padEnd(32, " ");
        const qty = String(this.#kuantitas).padStart(3, " ");
        const hrg = formatRupiah(this.#barang.getHarga()).padStart(7, " ");
        const sub = formatRupiah(this.hitungSubtotal()).padStart(9, " ");
        console.log(`${noUrut}. ${nm} x ${qty} @ Rp ${hrg} = Rp ${sub}`);
    }
}

// ============================================================================
// CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
// ============================================================================
// Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
// menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi {
    #noTransaksi;
    #daftarItem = []; // Padanan std::vector<ItemBelanja> di C++
    #uangBayar = 0;

    constructor(noTransaksi) {
        this.#noTransaksi = String(noTransaksi);
    }

    getNoTransaksi() { return this.#noTransaksi; }
    getDaftarItem() { return [...this.#daftarItem]; }
    getUangBayar() { return this.#uangBayar; }

    // Menjaga nominal uang bayar agar selalu >= 0
    setUangBayar(nominal) {
        this.#uangBayar = (typeof nominal === "number" && nominal >= 0) ? Math.trunc(nominal) : 0;
    }

    isKeranjangKosong() {
        return this.#daftarItem.length === 0;
    }

    // Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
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

    // Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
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

    // Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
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

    // Private Method ES2022 (#) agar cetak layar & file tetap DRY, setara 'ostream& os' di C++
    #tulisRingkasanPembayaran(tulisBaris) {
        tulisBaris(`Total Tagihan         : Rp ${formatRupiah(this.hitungTotalTagihan())}`);
        tulisBaris(`Uang Dibayar          : Rp ${formatRupiah(this.#uangBayar)}`);
        tulisBaris(`Uang Kembalian        : Rp ${formatRupiah(this.hitungKembalian())}`);
    }

    cetakRingkasanKeranjang() {
        console.log("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        cetakGarisPemisah("-", 70);
        this.#daftarItem.forEach((item, idx) => {
            item.tampilkanBarisItem(idx + 1);
        });
        cetakGarisPemisah("-", 70);
        console.log(`TOTAL TAGIHAN BELANJA : Rp ${formatRupiah(this.hitungTotalTagihan())}`);
    }

    cetakStruk() {
        console.log(`\n${"=".repeat(60)}`);
        console.log("          STRUK PEMBELIAN WARUNG MAKMUR JAYA");
        console.log("=".repeat(60));
        console.log(`No. Transaksi         : ${this.#noTransaksi}`);
        console.log("Waktu Transaksi       : 20/11/2026 14:00 WIB");
        cetakGarisPemisah("-", 60);
        this.#daftarItem.forEach((item, idx) => {
            item.tampilkanBarisItem(idx + 1);
        });
        cetakGarisPemisah("-", 60);
        this.#tulisRingkasanPembayaran((baris) => {
            console.log(baris);
        });
        console.log("=".repeat(60));
    }

    eksporNotaBerkas(namaBerkas) {
        const barisNota = [
            "========================================================================",
            "             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
            "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
            "========================================================================",
            `No. Transaksi         : ${this.#noTransaksi}`,
            "Waktu Transaksi       : 20/11/2026 14:00 WIB",
            `Kasir / Engine        : PBO ${VERSI_PROGRAM} (Barang, ItemBelanja, Transaksi)`,
            `Identitas             : ${NAMA_PENGEMBANG} | ${namaMahasiswa} (${npmMahasiswa} / ${kelasMahasiswa})`,
            "------------------------------------------------------------------------",
            `${"Nama Barang".padEnd(33, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`,
            "------------------------------------------------------------------------",
        ];

        for (const item of this.#daftarItem) {
            const b = item.getBarang();
            if (!b) {
                continue;
            }
            const nm = b.getNama().padEnd(33, " ");
            const qty = String(item.getKuantitas()).padStart(3, " ");
            const hrg = formatRupiah(b.getHarga()).padStart(9, " ");
            const sub = formatRupiah(item.hitungSubtotal()).padStart(10, " ");
            barisNota.push(`${nm}| ${qty} | Rp ${hrg} | Rp ${sub}`);
        }

        barisNota.push("------------------------------------------------------------------------");
        this.#tulisRingkasanPembayaran((baris) => {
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
        } catch (_err) {
            console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}'.`);
        }
    }
}

// ============================================================================
// MODUL ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
// ============================================================================

function tampilkanHeaderProgram() {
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

function tampilkanFooterProgram() {
    cetakGarisPemisah("=", 80);
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}`);
    console.log(`Versi Program : ${VERSI_PROGRAM}`);
    cetakGarisPemisah("=", 80);
}

// Inisialisasi tepat 4 barang acak master dosen ke dalam koleksi Array of Barang
function inisialisasiKatalog() {
    return [
        new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30),
        new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25),
        new Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35),
        new Barang("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45),
    ];
}

function tampilkanTabelEtalase(etalase) {
    console.log("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
    cetakGarisPemisah("-", 93);
    console.log("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |");
    cetakGarisPemisah("-", 93);
    etalase.forEach((b, i) => {
        b.tampilkanBaris(i + 1);
    });
    cetakGarisPemisah("-", 93);
}

function buatNomorTransaksi(urutan) {
    return `TRX261120-${String(urutan).padStart(3, "0")}`;
}

async function layaniTransaksiPelanggan(noUrutTransaksi, etalase) {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
    const trx = new Transaksi(buatNomorTransaksi(noUrutTransaksi));

    // Loop entri produk ke keranjang belanja milik objek Transaksi
    while (true) {
        tampilkanTabelEtalase(etalase);
        const barisPilihan = await bacaBaris(
            `Pilih Nomor Barang (1-${etalase.length}) atau 0 untuk Selesai: `
        );
        if (barisPilihan === null) {
            return 0;
        }
        const pilihan = parseBilanganBulat(barisPilihan);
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

        const target = etalase[pilihan - 1];
        const barisQty = await bacaBaris(
            `Masukkan Kuantitas Beli untuk [${target.getNama()}]: `
        );
        if (barisQty === null) {
            return 0;
        }
        const qty = parseBilanganBulat(barisQty);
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
        const barisBayar = await bacaBaris("\nMasukkan Uang Tunai Pembayaran (Rp): ");
        if (barisBayar === null) {
            return 0;
        }
        const bayar = parseBilanganBulat(barisBayar);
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
        console.log(`[PERINGATAN] Uang kurang sebesar Rp ${formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`);
    }

    // Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
    trx.prosesPelunasan();
    trx.cetakStruk();
    trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);

    return trx.hitungTotalTagihan();
}

async function konfirmasiLanjutSesi() {
    const baris = await bacaBaris(
        "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): "
    );
    if (baris === null) {
        return false;
    }
    return parseBilanganBulat(baris) === 1;
}

function tampilkanRekapitulasiShift(totalPelanggan, totalOmset, etalase) {
    console.log(`\n${"=".repeat(80)}`);
    console.log("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
    console.log("=".repeat(80));
    console.log(`Total Pelanggan Terlayani : ${totalPelanggan} Orang`);
    console.log(`Total Omset Penjualan     : Rp ${formatRupiah(totalOmset)}`);
    console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
    cetakGarisPemisah("-", 83);
    console.log("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |");
    cetakGarisPemisah("-", 83);
    etalase.forEach((b, i) => {
        const no = String(i + 1).padStart(2, " ");
        const kd = b.getKode().padEnd(6, " ");
        const nm = b.getNama().padEnd(32, " ");
        const kat = b.getKategori().padEnd(18, " ");
        const stk = String(b.getStok()).padStart(9, " ");
        console.log(`| ${no} | ${kd} | ${nm} | ${kat} | ${stk} |`);
    });
    cetakGarisPemisah("-", 83);
}

// ============================================================================
// FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
// ============================================================================
async function main() {
    tampilkanHeaderProgram();
    const etalase = inisialisasiKatalog();

    let totalPelanggan = 0;
    let totalOmset = 0;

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
 * 2. Catatan Teknis & Deep-Dive Pembeda Bahasa JavaScript vs C++ (Aturan 13 & 21):
 *    - Dynamic Typing & Reference Semantics vs std::shared_ptr<Barang>:
 *      * Berbeda dengan C++ yang bersifat statically typed dan membutuhkan
 *        'std::shared_ptr<Barang>' agar objek tidak tersalin by-value, di
 *        JavaScript tipe variabel ditentukan saat runtime (dynamic typing) dan
 *        seluruh instance ES6 Class otomatis dioper sebagai referensi memori di
 *        heap yang dikelola Garbage Collector (GC).
 *    - Enkapsulasi Nyata dengan ES2022 Private Class Fields (#):
 *      * Awalan pagar '#kode' atau '#tulisRingkasanPembayaran' bukan sekadar
 *        konvensi nama; mesin JavaScript V8 menguncinya secara ketat di runtime.
 *        Mencoba mengakses 'b.#kode' dari luar class langsung melempar SyntaxError!
 *    - Asynchronous Event Loop & readline (Symbol.asyncIterator):
 *      * Node.js memproses input terminal secara non-blocking. Menggunakan
 *        'rl[Symbol.asyncIterator]()' dengan 'async/await' membuat alur kasir
 *        terbaca lurus seperti 'std::cin >>' di C++.
 *    - Validasi Integer Ketat (parseBilanganBulat):
 *      * Di JS, 'parseInt("12abc", 10)' tetap mengembalikan angka 12 dan
 *        'Number("")' mengembalikan 0! Regex /^[+-]?\d+$/ + Number.isSafeInteger()
 *        menyamakan ketatnya validasi 'cin >> int' C++ tanpa cin.clear/ignore.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Mengira '_kode' sama ketatnya dengan '#kode':
 *      Awalan underscore '_' di JavaScript masih bisa dibaca & diubah dari luar,
 *      sedangkan awalan '#' benar-benar terkunci pada level runtime ES2022+.
 *    - Memakai 'parseInt()' atau 'Number()' tanpa validasi format string:
 *      Input kosong "" dianggap 0 oleh Number(), dan "99xyz" dianggap 99 oleh parseInt().
 *    - Lupa 'await' saat memanggil fungsi 'async':
 *      Akan membuat nilai bertipe Promise yang belum selesai alih-alih hasil aslinya.
 *    - Lupa memanggil 'rl.close()' setelah loop sesi berakhir:
 *      Menyebabkan proses Node.js menggantung menunggu input baru meski nota selesai.
 *    - Menaruh logika bisnis panjang di dalam fungsi main():
 *      Melanggar aturan Clean Main Architecture (< 35 baris kode).
 * ============================================================================
 */
