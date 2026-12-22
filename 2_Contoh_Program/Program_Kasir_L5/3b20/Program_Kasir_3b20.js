/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b20 (JAVASCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b20.js
 * Versi Program : Versi 3b20 (Pewarisan Lanjut: _protected & Hierarki Pelanggan)
 *
 * Catatan Edukasi JS (ES6+):
 * JavaScript belum memiliki keyword 'protected' bawaan. Atribut '#nama' di JS
 * bersifat hard-private sehingga subclass pun tidak bisa mengaksesnya!
 * Karena itu, konvensi industri menggunakan awalan single underscore ('_kode',
 * '_nama', '_harga') untuk menandai atribut protected yang boleh diakses subclass.
 * ============================================================================
 */

"use strict";

const fs = require("fs");

class Barang {
  constructor(kode, nama, kategori, harga, stok) {
    // Konvensi _atribut menandakan protected (boleh diakses subclass)
    this._kode = kode;
    this._nama = nama;
    this._kategori = kategori;
    this._harga = Math.max(0, harga);
    this._stok = Math.max(0, stok);
  }

  static formatRupiah(nominal) {
    if (nominal === 0) return "0";
    const negatif = nominal < 0;
    const teksAngka = String(negatif ? -nominal : nominal);
    const hasilTerbalik = [];
    let penghitung = 0;
    for (let i = teksAngka.length - 1; i >= 0; i--) {
      hasilTerbalik.push(teksAngka[i]);
      penghitung++;
      if (penghitung % 3 === 0 && i > 0) hasilTerbalik.push(".");
    }
    const hasil = hasilTerbalik.reverse().join("");
    return negatif ? "-" + hasil : hasil;
  }

  getKode() { return this._kode; }
  getNama() { return this._nama; }
  getKategori() { return this._kategori; }
  getHarga() { return this._harga; }
  getStok() { return this._stok; }

  setStok(stokBaru) {
    if (stokBaru >= 0) this._stok = stokBaru;
  }

  isStokCukup(kuantitas) { return kuantitas > 0 && kuantitas <= this._stok; }
  kurangiStok(kuantitas) { if (this.isStokCukup(kuantitas)) this._stok -= kuantitas; }
  getJenisSubclass() { return "Barang"; }

  tampilkanBaris(noUrut) {
    console.log(
      `| ${String(noUrut).padStart(2, " ")} | ${this._kode.padEnd(6, " ")} | ${this._nama.padEnd(44, " ")} | ` +
      `${this._kategori.padEnd(18, " ")} | ${this.getJenisSubclass().padEnd(17, " ")} | ` +
      `Rp ${Barang.formatRupiah(this._harga).padStart(9, " ")} | ${String(this._stok).padStart(4, " ")} |`
    );
  }

  tampilkanDetail() {
    console.log(`Kode            : ${this._kode}`);
    console.log(`Nama            : ${this._nama}`);
    console.log(`Kategori        : ${this._kategori}`);
    console.log(`Harga           : Rp ${Barang.formatRupiah(this._harga)} (Stok: ${this._stok})`);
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
    const m = /^(\d{2})-(\d{2})-(\d{4})$/.exec(this.#tanggalKadaluarsa);
    if (!m) return false;
    const tglExp = new Date(Number(m[3]), Number(m[2]) - 1, Number(m[1]));
    if (Number.isNaN(tglExp.getTime())) return false;
    const now = new Date();
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const selisihHari = Math.round((tglExp.getTime() - today.getTime()) / 86400000);
    return selisihHari <= sisaHariAmbang;
  }

  getJenisSubclass() { return "BarangKonsumsi"; }

  tampilkanDetail() {
    console.log(`[Konsumsi] ${this._kode} - ${this._nama}`);
    console.log(`Kategori        : ${this._kategori} | Harga: Rp ${Barang.formatRupiah(this._harga)} | Stok: ${this._stok}`);
    console.log(`Tgl. Kadaluarsa : ${this.#tanggalKadaluarsa}`);
    if (this.isMendekatiKadaluarsa(30)) {
      console.log("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!");
    }
  }
}

class BarangRumahTangga extends Barang {
  #kondisiKemasan;

  static #isKondisiValid(kondisi) {
    return kondisi === "BAIK" || kondisi === "RUSAK_RINGAN" || kondisi === "RUSAK_BERAT";
  }

  constructor(kode, nama, kategori, harga, stok, kondisiKemasan) {
    super(kode, nama, kategori, harga, stok);
    this.#kondisiKemasan = BarangRumahTangga.#isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
  }

  getKondisiKemasan() { return this.#kondisiKemasan; }
  setKondisiKemasan(kondisi) { if (BarangRumahTangga.#isKondisiValid(kondisi)) this.#kondisiKemasan = kondisi; }
  getJenisSubclass() { return "BarangRumahTangga"; }

  tampilkanDetail() {
    console.log(`[Rumah Tangga] ${this._kode} - ${this._nama}`);
    console.log(`Kategori        : ${this._kategori} | Harga: Rp ${Barang.formatRupiah(this._harga)} | Stok: ${this._stok}`);
    console.log(`Kondisi Kemasan : ${this.#kondisiKemasan}`);
  }
}

class Pelanggan {
  constructor(idPelanggan, namaPelanggan) {
    this._idPelanggan = idPelanggan;
    this._namaPelanggan = namaPelanggan;
  }

  getIdPelanggan() { return this._idPelanggan; }
  getNamaPelanggan() { return this._namaPelanggan; }
  getJenisPelanggan() { return "Pelanggan"; }
  hitungPoinBaru(_totalBelanja) { return 0; }
  prosesPoinBelanja(_totalBelanja) { return 0; }
  getRingkasanStatus() { return `${this._namaPelanggan} [${this.getJenisPelanggan()}]`; }
  tampilkanInfo() { console.log(`${this._idPelanggan} | ${this._namaPelanggan} | Tipe: ${this.getJenisPelanggan()}`); }
}

class PelangganReguler extends Pelanggan {
  getJenisPelanggan() { return "Reguler"; }
  hitungPoinBaru(_totalBelanja) { return 0; }
  tampilkanInfo() {
    console.log(
      `| ${this._idPelanggan.padEnd(8, " ")} | ${this._namaPelanggan.padEnd(16, " ")} | ` +
      `${"Reguler".padEnd(10, " ")} | ${"-".padEnd(14, " ")} | ${"0 poin".padStart(10, " ")} |`
    );
  }
}

class PelangganMember extends Pelanggan {
  static RUPIAH_PER_POIN = 100;
  static MIN_REDEEM_POIN = 1000;
  #noMember;
  #poin;

  constructor(idPelanggan, namaPelanggan, noMember, poinAwal) {
    super(idPelanggan, namaPelanggan);
    this.#noMember = noMember;
    this.#poin = Math.max(0, poinAwal);
  }

  getNoMember() { return this.#noMember; }
  getPoin() { return this.#poin; }
  getJenisPelanggan() { return "Member"; }

  hitungPoinBaru(totalBelanja) {
    return Math.trunc(Math.max(0, totalBelanja) / PelangganMember.RUPIAH_PER_POIN);
  }

  prosesPoinBelanja(totalBelanja) {
    const poinBaru = this.hitungPoinBaru(totalBelanja);
    this.#poin += poinBaru;
    return poinBaru;
  }

  getRingkasanStatus() {
    return `${this._namaPelanggan} [Member: ${this.#noMember} | Saldo Poin: ${Barang.formatRupiah(this.#poin)} poin]`;
  }

  tampilkanInfo() {
    console.log(
      `| ${this._idPelanggan.padEnd(8, " ")} | ${this._namaPelanggan.padEnd(16, " ")} | ` +
      `${"Member".padEnd(10, " ")} | ${this.#noMember.padEnd(14, " ")} | ` +
      `${Barang.formatRupiah(this.#poin).padStart(5, " ")} poin |`
    );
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
      `${noUrut}. ${this.#barang.getNama().padEnd(44, " ")} x ${String(this.#kuantitas).padStart(3, " ")} ` +
      `@ Rp ${Barang.formatRupiah(this.#barang.getHarga()).padStart(7, " ")} ` +
      `= Rp ${Barang.formatRupiah(this.hitungSubtotal()).padStart(9, " ")}`
    );
  }
}

class Transaksi {
  static #NAMA_PENGEMBANG = "Rakhmat Dedi G";
  static #VERSI_PROGRAM = "Versi 3b20";
  static #namaMahasiswa = "Budi Santoso";
  static #npmMahasiswa = "22081010099";
  static #kelasMahasiswa = "IF-26-PBO";

  #noTransaksi;
  #pelanggan;
  #daftarItem;
  #uangBayar;
  #poinDidapat;

  constructor(noTransaksi, pelanggan) {
    this.#noTransaksi = noTransaksi;
    this.#pelanggan = pelanggan;
    this.#daftarItem = [];
    this.#uangBayar = 0;
    this.#poinDidapat = 0;
  }

  #buatRingkasanPembayaran() {
    const baris = [
      `Total Tagihan         : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`,
      `Uang Dibayar          : Rp ${Barang.formatRupiah(this.#uangBayar)}`,
      `Uang Kembalian        : Rp ${Barang.formatRupiah(this.hitungKembalian())}`,
      `Poin Transaksi Ini    : +${Barang.formatRupiah(this.#poinDidapat)} poin`,
    ];
    if (this.#pelanggan) {
      baris.push(`Status Pelanggan      : ${this.#pelanggan.getRingkasanStatus()}`);
    }
    return baris;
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

  isPembayaranCukup() {
    return this.#daftarItem.length > 0 && this.#uangBayar >= this.hitungTotalTagihan();
  }

  hitungKembalian() {
    const total = this.hitungTotalTagihan();
    return this.#uangBayar >= total ? this.#uangBayar - total : 0;
  }

  prosesPelunasan() {
    if (!this.isPembayaranCukup()) return;
    for (const item of this.#daftarItem) {
      if (item.getBarang()) item.getBarang().kurangiStok(item.getKuantitas());
    }
    if (this.#pelanggan) {
      this.#poinDidapat = this.#pelanggan.prosesPoinBelanja(this.hitungTotalTagihan());
    }
  }

  cetakRingkasanKeranjang() {
    console.log("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
    console.log("-".repeat(82));
    this.#daftarItem.forEach((item, i) => item.tampilkanBarisItem(i + 1));
    console.log("-".repeat(82));
    console.log(`TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`);
  }

  cetakStruk() {
    console.log("\n" + "=".repeat(82));
    console.log("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
    console.log("=".repeat(82));
    console.log(`No. Transaksi         : ${this.#noTransaksi}`);
    console.log("Waktu Transaksi       : 30/11/2026 14:00 WIB");
    if (this.#pelanggan) {
      console.log(`Pelanggan             : ${this.#pelanggan.getNamaPelanggan()} (${this.#pelanggan.getJenisPelanggan()})`);
    }
    console.log("-".repeat(82));
    this.#daftarItem.forEach((item, i) => item.tampilkanBarisItem(i + 1));
    console.log("-".repeat(82));
    for (const baris of this.#buatRingkasanPembayaran()) console.log(baris);
    console.log("=".repeat(82));
  }

  eksporNotaBerkas(namaBerkas) {
    try {
      const out = [];
      out.push("==================================================================================");
      out.push("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
      out.push("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
      out.push("==================================================================================");
      out.push(`No. Transaksi         : ${this.#noTransaksi}`);
      out.push("Waktu Transaksi       : 30/11/2026 14:00 WIB");
      out.push(`Kasir / Engine        : PBO ${Transaksi.#VERSI_PROGRAM} (Pewarisan protected & Hierarki Pelanggan)`);
      out.push(
        `Identitas             : ${Transaksi.#NAMA_PENGEMBANG} | ${Transaksi.#namaMahasiswa} ` +
        `(${Transaksi.#npmMahasiswa} / ${Transaksi.#kelasMahasiswa})`
      );
      out.push("----------------------------------------------------------------------------------");
      out.push(`${"Nama Barang".padEnd(44, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`);
      out.push("----------------------------------------------------------------------------------");
      for (const item of this.#daftarItem) {
        const b = item.getBarang();
        if (!b) continue;
        out.push(
          `${b.getNama().padEnd(44, " ")}| ${String(item.getKuantitas()).padStart(3, " ")} | ` +
          `Rp ${Barang.formatRupiah(b.getHarga()).padStart(9, " ")} | ` +
          `Rp ${Barang.formatRupiah(item.hitungSubtotal()).padStart(10, " ")}`
        );
      }
      out.push("----------------------------------------------------------------------------------");
      for (const baris of this.#buatRingkasanPembayaran()) out.push(baris);
      out.push("==================================================================================");
      out.push("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
      out.push("                      Terima Kasih Atas Kunjungan Anda!");
      fs.writeFileSync(namaBerkas, out.join("\n") + "\n", "utf8");
      console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkas}'`);
    } catch (_err) {
      console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}'.`);
    }
  }
}

class Kasir {
  static #NAMA_PENGEMBANG = "Rakhmat Dedi G";
  static #VERSI_PROGRAM = "Versi 3b20";
  static #namaMahasiswa = "Budi Santoso";
  static #npmMahasiswa = "22081010099";
  static #kelasMahasiswa = "IF-26-PBO";

  static #INPUT_VALID = 1;
  static #INPUT_INVALID = 0;
  static #INPUT_EOF = -1;

  #prefixTransaksi;
  #etalase;
  #daftarPelanggan;
  #totalPelangganTerlayani;
  #totalOmsetShift;
  #tokenMasukan;
  #indeksToken;

  constructor(prefixTransaksi) {
    this.#prefixTransaksi = prefixTransaksi;
    this.#etalase = [];
    this.#daftarPelanggan = [];
    this.#totalPelangganTerlayani = 0;
    this.#totalOmsetShift = 0;
    const raw = fs.readFileSync(0, "utf8");
    this.#tokenMasukan = raw.trim().length > 0 ? raw.trim().split(/\s+/) : [];
    this.#indeksToken = 0;
    this.#inisialisasiKatalog();
    this.#inisialisasiPelanggan();
  }

  #inisialisasiKatalog() {
    this.#etalase = [
      new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK"),
      new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "20-08-2027"),
      new BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_RINGAN"),
      new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "15-12-2026"),
    ];
  }

  #inisialisasiPelanggan() {
    this.#daftarPelanggan = [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
    ];
  }

  #buatNomorTransaksi(urutan) {
    return `${this.#prefixTransaksi}${String(urutan).padStart(3, "0")}`;
  }

  #bacaBilanganBulat() {
    if (this.#indeksToken >= this.#tokenMasukan.length) {
      return { status: Kasir.#INPUT_EOF, nilai: 0 };
    }
    const teks = this.#tokenMasukan[this.#indeksToken++];
    if (!/^[+-]?\d+$/.test(teks)) {
      return { status: Kasir.#INPUT_INVALID, nilai: 0 };
    }
    return { status: Kasir.#INPUT_VALID, nilai: Number(teks) };
  }

  #konfirmasiLanjutSesi() {
    process.stdout.write("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
    const res = this.#bacaBilanganBulat();
    return res.status === Kasir.#INPUT_VALID && res.nilai === 1;
  }

  #pilihPelanggan() {
    while (true) {
      this.tampilkanDaftarPelanggan();
      process.stdout.write(`Pilih Nomor Pelanggan (1-${this.#daftarPelanggan.length}): `);
      const res = this.#bacaBilanganBulat();
      if (res.status === Kasir.#INPUT_EOF) return null;
      if (res.status === Kasir.#INPUT_INVALID || res.nilai < 1 || res.nilai > this.#daftarPelanggan.length) {
        console.log(`[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-${this.#daftarPelanggan.length}.`);
        continue;
      }
      return this.#daftarPelanggan[res.nilai - 1];
    }
  }

  tampilkanHeaderProgram() {
    console.log("=".repeat(82));
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b20)");
    console.log("        PBO ENGINE: PROTECTED & HIERARKI PELANGGAN (REGULER VS MEMBER)");
    console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    console.log("=".repeat(82));
    console.log(`Identitas Pengembang : ${Kasir.#NAMA_PENGEMBANG}`);
    console.log("-".repeat(82));
    console.log("Identitas Mahasiswa  :");
    console.log(`Nama          : ${Kasir.#namaMahasiswa}`);
    console.log(`NPM           : ${Kasir.#npmMahasiswa}`);
    console.log(`Kelas         : ${Kasir.#kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.#VERSI_PROGRAM}`);
    console.log("-".repeat(82));
  }

  tampilkanFooterProgram() {
    console.log("=".repeat(82));
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3b20 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${Kasir.#NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${Kasir.#namaMahasiswa} | NPM: ${Kasir.#npmMahasiswa} | Kelas: ${Kasir.#kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.#VERSI_PROGRAM}`);
    console.log("=".repeat(82));
  }

  tampilkanDetailKatalog() {
    console.log("\nINSPEKSI DETAIL SUBCLASS (AKSES ATRIBUT PROTECTED INDUK):");
    console.log("-".repeat(82));
    for (const b of this.#etalase) {
      b.tampilkanDetail();
      console.log("-".repeat(82));
    }
  }

  tampilkanDaftarPelanggan() {
    console.log("\nDAFTAR PELANGGAN TERDAFTAR (HIERARKI PELANGGAN):");
    console.log("-".repeat(69));
    console.log("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
    console.log("-".repeat(69));
    this.#daftarPelanggan.forEach((p, i) => {
      process.stdout.write(`| ${String(i + 1).padStart(2, " ")} `);
      p.tampilkanInfo();
    });
    console.log("-".repeat(69));
  }

  tampilkanTabelEtalase() {
    console.log("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
    console.log("-".repeat(118));
    console.log("| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |");
    console.log("-".repeat(118));
    this.#etalase.forEach((b, i) => b.tampilkanBaris(i + 1));
    console.log("-".repeat(118));
  }

  prosesSatuPelanggan(noUrutTransaksi) {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
    const pelanggan = this.#pilihPelanggan();
    if (!pelanggan) return 0;
    console.log(`[INFO] Melayani: ${pelanggan.getRingkasanStatus()}`);

    const trx = new Transaksi(this.#buatNomorTransaksi(noUrutTransaksi), pelanggan);

    while (true) {
      this.tampilkanTabelEtalase();
      process.stdout.write(`Pilih Nomor Barang (1-${this.#etalase.length}) atau 0 untuk Selesai: `);
      const resPil = this.#bacaBilanganBulat();
      if (resPil.status === Kasir.#INPUT_EOF) return 0;
      if (resPil.status === Kasir.#INPUT_INVALID) {
        console.log("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.");
        continue;
      }
      if (resPil.nilai === 0) {
        if (trx.isKeranjangKosong()) {
          console.log("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
          continue;
        }
        break;
      }
      if (resPil.nilai < 1 || resPil.nilai > this.#etalase.length) {
        console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.#etalase.length}.`);
        continue;
      }
      const target = this.#etalase[resPil.nilai - 1];
      process.stdout.write(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
      const resQty = this.#bacaBilanganBulat();
      if (resQty.status === Kasir.#INPUT_EOF) return 0;
      if (resQty.status === Kasir.#INPUT_INVALID || resQty.nilai <= 0) {
        console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
        continue;
      }
      if (!trx.tambahItem(target, resQty.nilai)) {
        console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.`);
        continue;
      }
      console.log(`[OK] ${resQty.nilai} unit [${target.getNama()}] berhasil dimasukkan ke keranjang belanja.`);
    }

    trx.cetakRingkasanKeranjang();

    while (true) {
      process.stdout.write("\nMasukkan Uang Tunai Pembayaran (Rp): ");
      const resBayar = this.#bacaBilanganBulat();
      if (resBayar.status === Kasir.#INPUT_EOF) return 0;
      if (resBayar.status === Kasir.#INPUT_INVALID) {
        console.log("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.");
        continue;
      }
      if (resBayar.nilai < 0) {
        console.log("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.");
        continue;
      }
      trx.setUangBayar(resBayar.nilai);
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
    console.log("\n" + "=".repeat(82));
    console.log("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN");
    console.log("=".repeat(82));
    console.log(`Total Pelanggan Terlayani : ${this.#totalPelangganTerlayani} Orang`);
    console.log(`Total Omset Penjualan     : Rp ${Barang.formatRupiah(this.#totalOmsetShift)}`);
    console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
    console.log("-".repeat(95));
    console.log("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |");
    console.log("-".repeat(95));
    this.#etalase.forEach((b, i) => {
      console.log(
        `| ${String(i + 1).padStart(2, " ")} | ${b.getKode().padEnd(6, " ")} | ${b.getNama().padEnd(44, " ")} | ` +
        `${b.getKategori().padEnd(18, " ")} | ${String(b.getStok()).padStart(9, " ")} |`
      );
    });
    console.log("-".repeat(95));
    this.tampilkanDaftarPelanggan();
  }

  jalankanShift() {
    this.tampilkanHeaderProgram();
    this.tampilkanDetailKatalog();
    do {
      this.#totalPelangganTerlayani++;
      this.#totalOmsetShift += this.prosesSatuPelanggan(this.#totalPelangganTerlayani);
    } while (this.#konfirmasiLanjutSesi());
    this.tampilkanRekapitulasiShift();
    this.tampilkanFooterProgram();
  }
}

function main() {
  const kasir = new Kasir("TRX261130-");
  kasir.jalankanShift();
}

main();
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15)
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program:
 *    main -> Kasir("TRX261130-") -> tampilkanHeaderProgram()
 *         -> tampilkanDetailKatalog() -> Loop Shift (pilihPelanggan -> Transaksi)
 *         -> prosesPelunasan() [kurangi stok + prosesPoinBelanja()]
 *         -> tampilkanRekapitulasiShift() -> tampilkanFooterProgram().
 *
 * 2. Catatan Teknis Visibilitas 'protected' vs 'private':
 *    - Atribut 'protected' pada superclass dapat diakses langsung oleh subclass
 *      tanpa harus melewati method getter.
 *    - Namun dari luar hierarki (seperti 'ItemBelanja' / 'Transaksi'), tetap
 *      biasakan memakai getter publik untuk menjaga abstraksi antarkelas.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menggunakan operator modulo '%' untuk menghitung poin alih-alih pembagian
 *      bulat '/' (seharusnya totalBelanja / 100, bukan totalBelanja % 100).
 *    - Lupa memanggil konstruktor induk (super / base) di konstruktor
 *      PelangganReguler maupun PelangganMember.
 * ============================================================================
 */
