// region HEADER & EDUKASI VERSI 3d20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d20 (JAVASCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d20.js
 * Versi Program : Versi 3d20 (Interface & Strategy Pattern: StrategiPromo)
 *
 * Deskripsi & Evolusi dari Versi 3d10 ke Versi 3d20:
 * Melanjutkan fondasi abstract class `Barang` dan `Pelanggan` dari Versi 3d10,
 * Versi 3d20 memperkenalkan kontrak *Interface* dan pola desain *Strategy
 * Pattern*:
 * 1. Kontrak `StrategiPromo` (Interface Contract):
 *    - Mendefinisikan kontrak perilaku murni tanpa state atribut:
 *      `getNamaPromo()`, `getDeskripsiPromo()`, dan
 *      `hitungPotonganPromo(daftarItem, totalTagihan)`.
 * 2. Empat Implementasi Strategi Konkret (`extends StrategiPromo`):
 *    - `PromoNormal`      : Potongan Rp 0 (harga normal setelah diskon kondisi).
 *    - `PromoJumatBerkah` : Diskon ekstra 10% khusus item kategori "Sembako"
 *                           atau "Minuman" jika total tagihan >= Rp 30.000.
 *    - `PromoHariRaya`    : Potongan langsung Rp 10.000 jika total >= Rp 75.000.
 *    - `PromoBundling`    : Potongan Rp 2.500 per kelipatan 3 unit SKU yang sama.
 * 3. Open-Closed Principle (OCP) pada `Transaksi` & `Kasir`:
 *    - `Transaksi` memegang referensi `StrategiPromo` yang dapat ditukar saat
 *      runtime lewat `terapkanStrategiPromo(strategi)` sebelum redeem poin.
 * 4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, LAYAK)
 *    - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, Minuman, DISKON 20%)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, DISKON 15%)
 *    - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)
 *
 * Catatan Komparasi C++ & Java (Aturan 13):
 * - Java menyediakan kata kunci `interface` dan `implements`, sedangkan C++
 *   memakai *pure virtual class* (`virtual ... = 0;`) yang diwarisi secara
 *   publik (`: public StrategiPromo`).
 * - JavaScript (ES6+) tidak memiliki kata kunci `interface` bawaan. Idiom
 *   edukatifnya adalah mendefinisikan kelas kontrak abstrak dengan guard
 *   `new.target === StrategiPromo` dan method stub yang melempar `Error` jika
 *   tidak di-override oleh kelas strategi konkret.
 *
 * Standar Penamaan Internasional (Airbnb / MDN JS Style):
 * - Class / Kontrak : PascalCase (`StrategiPromo`, `PromoHariRaya`, `Barang`)
 * - Method/Variabel : camelCase (`terapkanStrategiPromo`, `hitungTotalSetelahPromo`)
 * - Konstanta       : UPPER_SNAKE_CASE (`MIN_BELANJA_JUMAT`, `POTONGAN_PER_PAKET`)
 * - Protected/Priv  : `_atribut` (konvensi protected) vs `#atribut` (hard-private ES2022)
 * ============================================================================
 */
// endregion

"use strict";

const fs = require("fs");

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE & IMPLEMENTASI STRATEGY PATTERN (STRATEGIPROMO)

// Kontrak interface StrategiPromo di JS: guard `new.target` mencegah instansiasi
// langsung, sementara method stub memastikan seluruh strategi konkret wajib
// mengimplementasikan ketiga perilaku kontrak.
class StrategiPromo {
  constructor() {
    if (new.target === StrategiPromo) {
      throw new TypeError("Kontrak interface StrategiPromo tidak dapat diinstansiasi langsung!");
    }
  }

  getNamaPromo() {
    throw new Error("Method kontrak getNamaPromo() wajib diimplementasikan oleh strategi promo!");
  }

  getDeskripsiPromo() {
    throw new Error("Method kontrak getDeskripsiPromo() wajib diimplementasikan oleh strategi promo!");
  }

  hitungPotonganPromo(_daftarItem, _totalTagihan) {
    throw new Error("Method kontrak hitungPotonganPromo() wajib diimplementasikan oleh strategi promo!");
  }
}

class PromoNormal extends StrategiPromo {
  getNamaPromo() {
    return "Tanpa Promo";
  }

  getDeskripsiPromo() {
    return "Harga normal setelah diskon kondisi produk";
  }

  hitungPotonganPromo(_daftarItem, _totalTagihan) {
    return 0;
  }
}

class PromoJumatBerkah extends StrategiPromo {
  static MIN_BELANJA_JUMAT = 30000;
  static PERSEN_DISKON = 10;

  getNamaPromo() {
    return "Promo Jumat Berkah";
  }

  getDeskripsiPromo() {
    return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
  }

  hitungPotonganPromo(daftarItem, totalTagihan) {
    if (!Array.isArray(daftarItem) || totalTagihan < PromoJumatBerkah.MIN_BELANJA_JUMAT) {
      return 0;
    }
    let subtotalEligible = 0;
    for (const item of daftarItem) {
      const barang = item.getBarang();
      if (!barang) continue;
      const kategori = barang.getKategori();
      if (
        typeof kategori === "string" &&
        (kategori.toLowerCase() === "sembako" || kategori.toLowerCase() === "minuman")
      ) {
        subtotalEligible += item.hitungSubtotal();
      }
    }
    // Math.trunc menjaga pembagian integer identik dengan integer division di C++/Java.
    const potongan = Math.trunc((subtotalEligible * PromoJumatBerkah.PERSEN_DISKON) / 100);
    return Math.min(totalTagihan, Math.max(0, potongan));
  }
}

class PromoHariRaya extends StrategiPromo {
  static MIN_BELANJA_HARI_RAYA = 75000;
  static POTONGAN_TETAP = 10000;

  getNamaPromo() {
    return "Promo Hari Raya";
  }

  getDeskripsiPromo() {
    return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
  }

  hitungPotonganPromo(_daftarItem, totalTagihan) {
    if (totalTagihan < PromoHariRaya.MIN_BELANJA_HARI_RAYA) {
      return 0;
    }
    return Math.min(totalTagihan, PromoHariRaya.POTONGAN_TETAP);
  }
}

class PromoBundling extends StrategiPromo {
  static KELIPATAN_UNIT = 3;
  static POTONGAN_PER_PAKET = 2500;

  getNamaPromo() {
    return "Promo Bundling";
  }

  getDeskripsiPromo() {
    return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama";
  }

  hitungPotonganPromo(daftarItem, totalTagihan) {
    if (!Array.isArray(daftarItem) || totalTagihan <= 0) {
      return 0;
    }
    // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
    const qtyPerSku = new Map();
    for (const item of daftarItem) {
      const barang = item.getBarang();
      if (!barang) continue;
      const kode = barang.getKode().toUpperCase();
      qtyPerSku.set(kode, (qtyPerSku.get(kode) || 0) + item.getKuantitas());
    }
    let totalPotongan = 0;
    for (const qty of qtyPerSku.values()) {
      if (qty >= PromoBundling.KELIPATAN_UNIT) {
        totalPotongan += Math.trunc(qty / PromoBundling.KELIPATAN_UNIT) * PromoBundling.POTONGAN_PER_PAKET;
      }
    }
    return Math.min(totalTagihan, Math.max(0, totalPotongan));
  }
}

// endregion

// region HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA

// Dipertahankan dari Versi 3d10: guard `new.target === Barang` mencegah instansiasi langsung.
class Barang {
  constructor(kode, nama, kategori, harga, stok) {
    if (new.target === Barang) {
      throw new TypeError("Kelas abstrak Barang tidak dapat diinstansiasi langsung!");
    }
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
    let penghitungDigit = 0;
    for (let i = teksAngka.length - 1; i >= 0; i--) {
      hasilTerbalik.push(teksAngka[i]);
      penghitungDigit++;
      if (penghitungDigit % 3 === 0 && i > 0) hasilTerbalik.push(".");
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

  // Kontrak abstract method wajib diimplementasikan oleh setiap subclass konkret.
  isLayakJual() {
    throw new Error("Method abstrak isLayakJual() wajib di-override oleh subclass Barang!");
  }

  hitungHargaJual() {
    throw new Error("Method abstrak hitungHargaJual() wajib di-override oleh subclass Barang!");
  }

  getLabelStatusJual() {
    throw new Error("Method abstrak getLabelStatusJual() wajib di-override oleh subclass Barang!");
  }

  getJenisSubclass() {
    throw new Error("Method abstrak getJenisSubclass() wajib di-override oleh subclass Barang!");
  }

  getInfoKhusus() {
    throw new Error("Method abstrak getInfoKhusus() wajib di-override oleh subclass Barang!");
  }

  tampilkanBaris(noUrut) {
    console.log(
      `| ${String(noUrut).padStart(2, " ")} | ${this._kode.padEnd(6, " ")} | ${this._nama.padEnd(44, " ")} | ` +
      `${this.getJenisSubclass().padEnd(17, " ")} | ` +
      `Rp ${Barang.formatRupiah(this.hitungHargaJual()).padStart(9, " ")} | ` +
      `${String(this._stok).padStart(4, " ")} | ${this.getLabelStatusJual().padEnd(11, " ")} |`
    );
  }

  tampilkanDetail() {
    console.log(`Kode            : ${this._kode}`);
    console.log(`Nama            : ${this._nama}`);
    console.log(`Kategori        : ${this._kategori}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this._harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this._stok}`
    );
  }
}

class BarangKonsumsi extends Barang {
  static TANGGAL_REFERENSI_MS = Date.UTC(2026, 11, 1);

  #tanggalKadaluarsa;

  constructor(kode, nama, kategori, harga, stok, tanggalKadaluarsa) {
    super(kode, nama, kategori, harga, stok);
    this.#tanggalKadaluarsa = tanggalKadaluarsa;
  }

  getTanggalKadaluarsa() { return this.#tanggalKadaluarsa; }

  hitungSisaHari() {
    const m = /^(\d{2})-(\d{2})-(\d{4})$/.exec(this.#tanggalKadaluarsa);
    if (!m) return Number.MAX_SAFE_INTEGER;
    const day = Number(m[1]);
    const month = Number(m[2]);
    const year = Number(m[3]);
    const tglExpMs = Date.UTC(year, month - 1, day);
    const check = new Date(tglExpMs);
    if (
      Number.isNaN(tglExpMs) ||
      check.getUTCFullYear() !== year ||
      check.getUTCMonth() !== month - 1 ||
      check.getUTCDate() !== day
    ) {
      return Number.MAX_SAFE_INTEGER;
    }
    return Math.trunc((tglExpMs - BarangKonsumsi.TANGGAL_REFERENSI_MS) / 86400000);
  }

  isMendekatiKadaluarsa(sisaHariAmbang) {
    const sisa = this.hitungSisaHari();
    return sisa >= 0 && sisa <= sisaHariAmbang;
  }

  isLayakJual() {
    return this._stok > 0 && this.hitungSisaHari() >= 0;
  }

  hitungHargaJual() {
    if (this.isLayakJual() && this.hitungSisaHari() <= 14) {
      return Math.trunc((this._harga * 80) / 100);
    }
    return this._harga;
  }

  getLabelStatusJual() {
    if (!this.isLayakJual()) return "TIDAK LAYAK";
    if (this.hitungSisaHari() <= 14) return "DISKON 20%";
    return "LAYAK";
  }

  getJenisSubclass() { return "BarangKonsumsi"; }

  getInfoKhusus() {
    return `[Info Konsumsi | Exp: ${this.#tanggalKadaluarsa}]`;
  }

  tampilkanDetail() {
    console.log(`[Konsumsi] ${this._kode} - ${this._nama}`);
    console.log(`Kategori        : ${this._kategori}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this._harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this._stok}`
    );
    console.log(`Tgl. Kadaluarsa : ${this.#tanggalKadaluarsa} | Status Jual: ${this.getLabelStatusJual()}`);
    if (!this.isLayakJual()) {
      console.log("[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!");
    } else if (this.isMendekatiKadaluarsa(14)) {
      console.log("[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!");
    }
  }
}

class BarangRumahTangga extends Barang {
  #kondisiKemasan;

  static #isKondisiValid(kondisi) {
    return kondisi === "BAIK" || kondisi === "RUSAK_RINGAN" || kondisi === "RUSAK_BERAT";
  }

  constructor(kode, nama, kategori, harga, stok, kondisiKemasan = "BAIK") {
    super(kode, nama, kategori, harga, stok);
    this.#kondisiKemasan = BarangRumahTangga.#isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
  }

  getKondisiKemasan() { return this.#kondisiKemasan; }
  setKondisiKemasan(kondisi) { if (BarangRumahTangga.#isKondisiValid(kondisi)) this.#kondisiKemasan = kondisi; }

  isLayakJual() {
    return this._stok > 0 && this.#kondisiKemasan !== "RUSAK_BERAT";
  }

  hitungHargaJual() {
    if (this.#kondisiKemasan === "RUSAK_RINGAN") {
      return Math.trunc((this._harga * 85) / 100);
    }
    return this._harga;
  }

  getLabelStatusJual() {
    if (!this.isLayakJual()) return "TIDAK LAYAK";
    if (this.#kondisiKemasan === "RUSAK_RINGAN") return "DISKON 15%";
    return "LAYAK";
  }

  getJenisSubclass() { return "BarangRumahTangga"; }

  getInfoKhusus() {
    return `[Info Rumah Tangga | Kemasan: ${this.#kondisiKemasan}]`;
  }

  tampilkanDetail() {
    console.log(`[Rumah Tangga] ${this._kode} - ${this._nama}`);
    console.log(`Kategori        : ${this._kategori}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this._harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this._stok}`
    );
    console.log(`Kondisi Kemasan : ${this.#kondisiKemasan} | Status Jual: ${this.getLabelStatusJual()}`);
    if (this.#kondisiKemasan === "RUSAK_RINGAN") {
      console.log("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!");
    } else if (this.#kondisiKemasan === "RUSAK_BERAT") {
      console.log("[DITOLAK] Kemasan rusak berat, dilarang dijual!");
    }
  }
}

// endregion

// region HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER

class Pelanggan {
  constructor(idPelanggan, namaPelanggan) {
    if (new.target === Pelanggan) {
      throw new TypeError("Kelas abstrak Pelanggan tidak dapat diinstansiasi langsung!");
    }
    this._idPelanggan = idPelanggan;
    this._namaPelanggan = namaPelanggan;
  }

  getIdPelanggan() { return this._idPelanggan; }
  getNamaPelanggan() { return this._namaPelanggan; }

  getJenisPelanggan() {
    throw new Error("Method abstrak getJenisPelanggan() wajib di-override oleh subclass Pelanggan!");
  }

  hitungPoinBaru(_totalBelanja) {
    throw new Error("Method abstrak hitungPoinBaru() wajib di-override oleh subclass Pelanggan!");
  }

  prosesPoinBelanja(_totalBelanja) {
    throw new Error("Method abstrak prosesPoinBelanja() wajib di-override oleh subclass Pelanggan!");
  }

  tampilkanInfo() {
    throw new Error("Method abstrak tampilkanInfo() wajib di-override oleh subclass Pelanggan!");
  }

  getRingkasanStatus() { return `${this._namaPelanggan} [${this.getJenisPelanggan()}]`; }
}

class PelangganReguler extends Pelanggan {
  getJenisPelanggan() { return "Reguler"; }
  hitungPoinBaru(_totalBelanja) { return 0; }
  prosesPoinBelanja(_totalBelanja) { return 0; }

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

  constructor(idPelanggan, namaPelanggan, noMember, poinAwal = 0) {
    super(idPelanggan, namaPelanggan);
    this.#noMember = noMember;
    this.#poin = Math.max(0, poinAwal);
  }

  getNoMember() { return this.#noMember; }
  getPoin() { return this.#poin; }

  redeemPoin(jumlahPoin) {
    if (jumlahPoin <= 0 || jumlahPoin < PelangganMember.MIN_REDEEM_POIN || jumlahPoin > this.#poin) {
      return 0;
    }
    this.#poin -= jumlahPoin;
    return jumlahPoin;
  }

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

// endregion

// region ITEMBELANJA, TRANSAKSI & KASIR CONTROLLER

class ItemBelanja {
  #barang;
  #kuantitas;

  constructor(barang, kuantitas) {
    this.#barang = barang;
    this.#kuantitas = Math.max(1, kuantitas);
  }

  getBarang() { return this.#barang; }
  getKuantitas() { return this.#kuantitas; }

  hitungSubtotal() {
    return this.#barang ? this.#barang.hitungHargaJual() * this.#kuantitas : 0;
  }

  tampilkanBarisItem(noUrut) {
    if (!this.#barang) return;
    console.log(
      `${noUrut}. ${this.#barang.getNama().padEnd(42, " ")} x ${String(this.#kuantitas).padStart(3, " ")} ` +
      `@ Rp ${Barang.formatRupiah(this.#barang.hitungHargaJual()).padStart(7, " ")} ` +
      `= Rp ${Barang.formatRupiah(this.hitungSubtotal()).padStart(9, " ")}`
    );
  }
}

class Transaksi {
  static #NAMA_PENGEMBANG = "Rakhmat Dedi G";
  static #VERSI_PROGRAM = "Versi 3d20";
  static #namaMahasiswa = "Budi Santoso";
  static #npmMahasiswa = "22081010099";
  static #kelasMahasiswa = "IF-26-PBO";

  #noTransaksi;
  #pelanggan;
  #daftarItem;
  // Transaksi bergantung pada kontrak StrategiPromo (Loose Coupling), bukan class konkretnya.
  #strategiPromo;
  #potonganPromo;
  #poinDitukar;
  #potonganPoin;
  #uangBayar;
  #poinDidapat;

  constructor(noTransaksi, pelanggan) {
    this.#noTransaksi = noTransaksi;
    this.#pelanggan = pelanggan;
    this.#daftarItem = [];
    this.#strategiPromo = new PromoNormal();
    this.#potonganPromo = 0;
    this.#poinDitukar = 0;
    this.#potonganPoin = 0;
    this.#uangBayar = 0;
    this.#poinDidapat = 0;
  }

  static cariBarangByKode(kodeBarang, etalase) {
    if (typeof kodeBarang !== "string" || !Array.isArray(etalase)) return null;
    const kodeNormal = kodeBarang.trim().toLowerCase();
    if (!kodeNormal) return null;
    for (const b of etalase) {
      if (b && b.getKode().toLowerCase() === kodeNormal) return b;
    }
    return null;
  }

  #buatRingkasanPembayaran() {
    const baris = [
      `Total Belanja         : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`,
      `Strategi Promo        : ${this.#strategiPromo.getNamaPromo()}`,
    ];
    if (this.#potonganPromo > 0) {
      baris.push(`Potongan Promo        : -Rp ${Barang.formatRupiah(this.#potonganPromo)}`);
      baris.push(`Total Setelah Promo   : Rp ${Barang.formatRupiah(this.hitungTotalSetelahPromo())}`);
    } else {
      baris.push("Potongan Promo        : Rp 0");
    }
    if (this.#poinDitukar > 0) {
      baris.push(`Redeem Poin (${this.#poinDitukar} pt) : -Rp ${Barang.formatRupiah(this.#potonganPoin)}`);
    }
    baris.push(
      `Total Tagihan Akhir   : Rp ${Barang.formatRupiah(this.hitungTotalAkhir())}`,
      `Uang Dibayar          : Rp ${Barang.formatRupiah(this.#uangBayar)}`,
      `Uang Kembalian        : Rp ${Barang.formatRupiah(this.hitungKembalian())}`,
      `Poin Transaksi Ini    : +${Barang.formatRupiah(this.#poinDidapat)} poin`
    );
    if (this.#pelanggan) {
      baris.push(`Status Pelanggan      : ${this.#pelanggan.getRingkasanStatus()}`);
    }
    return baris;
  }

  getNoTransaksi() { return this.#noTransaksi; }
  getStrategiPromo() { return this.#strategiPromo; }
  getPotonganPromo() { return this.#potonganPromo; }
  getUangBayar() { return this.#uangBayar; }
  getPoinDitukar() { return this.#poinDitukar; }
  getPotonganPoin() { return this.#potonganPoin; }
  setUangBayar(nominal) { this.#uangBayar = nominal >= 0 ? nominal : 0; }
  isKeranjangKosong() { return this.#daftarItem.length === 0; }

  hitungQtyDiKeranjang(barang) {
    let total = 0;
    for (const item of this.#daftarItem) {
      if (item.getBarang() === barang) total += item.getKuantitas();
    }
    return total;
  }

  tambahItem(barangOrKode, kuantitas, etalase) {
    if (typeof barangOrKode === "string") {
      if (kuantitas === undefined || etalase === undefined) return false;
      const target = Transaksi.cariBarangByKode(barangOrKode, etalase);
      if (!target) return false;
      return this.tambahItem(target, kuantitas);
    }
    const qty = kuantitas === undefined ? 1 : kuantitas;
    if (!barangOrKode || qty <= 0) return false;
    if (!barangOrKode.isLayakJual()) return false;
    const totalQty = qty + this.hitungQtyDiKeranjang(barangOrKode);
    if (!barangOrKode.isStokCukup(totalQty)) return false;
    this.#daftarItem.push(new ItemBelanja(barangOrKode, qty));
    return true;
  }

  hitungTotalTagihan() {
    return this.#daftarItem.reduce((acc, item) => acc + item.hitungSubtotal(), 0);
  }

  // Dynamic dispatch ke implementasi StrategiPromo yang dipilih saat runtime.
  terapkanStrategiPromo(strategi) {
    this.#strategiPromo = strategi instanceof StrategiPromo ? strategi : new PromoNormal();
    const totalTagihan = this.hitungTotalTagihan();
    const potongan = this.#strategiPromo.hitungPotonganPromo(this.#daftarItem, totalTagihan);
    this.#potonganPromo = Math.max(0, Math.min(totalTagihan, potongan));
    return this.#potonganPromo;
  }

  hitungTotalSetelahPromo() {
    return Math.max(0, this.hitungTotalTagihan() - this.#potonganPromo);
  }

  terapkanRedeemPoin(jumlahPoin) {
    if (!(this.#pelanggan instanceof PelangganMember)) {
      return 0;
    }
    if (jumlahPoin <= 0 || jumlahPoin > this.hitungTotalAkhir()) {
      return 0;
    }
    const potongan = this.#pelanggan.redeemPoin(jumlahPoin);
    if (potongan > 0) {
      this.#poinDitukar += jumlahPoin;
      this.#potonganPoin += potongan;
    }
    return potongan;
  }

  hitungTotalAkhir() {
    return Math.max(0, this.hitungTotalSetelahPromo() - this.#potonganPoin);
  }

  isPembayaranCukup() {
    return this.#daftarItem.length > 0 && this.#uangBayar >= this.hitungTotalAkhir();
  }

  hitungKembalian() {
    const totalAkhir = this.hitungTotalAkhir();
    return this.#uangBayar >= totalAkhir ? this.#uangBayar - totalAkhir : 0;
  }

  prosesPelunasan() {
    if (!this.isPembayaranCukup()) return;
    for (const item of this.#daftarItem) {
      if (item.getBarang()) item.getBarang().kurangiStok(item.getKuantitas());
    }
    if (this.#pelanggan) {
      this.#poinDidapat = this.#pelanggan.prosesPoinBelanja(this.hitungTotalAkhir());
    }
  }

  cetakRingkasanKeranjang() {
    console.log("\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):");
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
    console.log("Waktu Transaksi       : 01/12/2026 11:00 WIB");
    if (this.#pelanggan) {
      console.log(`Pelanggan             : ${this.#pelanggan.getNamaPelanggan()} (${this.#pelanggan.getJenisPelanggan()})`);
    }
    console.log("-".repeat(82));
    this.#daftarItem.forEach((item, i) => {
      item.tampilkanBarisItem(i + 1);
      console.log(`   ${item.getBarang().getInfoKhusus()}`);
    });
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
      out.push("Waktu Transaksi       : 01/12/2026 11:00 WIB");
      out.push(`Kasir / Engine        : PBO ${Transaksi.#VERSI_PROGRAM} (Interface & Strategy Pattern: StrategiPromo)`);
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
          `Rp ${Barang.formatRupiah(b.hitungHargaJual()).padStart(9, " ")} | ` +
          `Rp ${Barang.formatRupiah(item.hitungSubtotal()).padStart(10, " ")}`
        );
        out.push(`   ${b.getInfoKhusus()}`);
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
  static #VERSI_PROGRAM = "Versi 3d20";
  static #namaMahasiswa = "Budi Santoso";
  static #npmMahasiswa = "22081010099";
  static #kelasMahasiswa = "IF-26-PBO";

  static #INPUT_VALID = 1;
  static #INPUT_INVALID = 0;
  static #INPUT_EOF = -1;

  #prefixTransaksi;
  #etalase;
  #daftarPelanggan;
  #daftarStrategiPromo;
  #totalPelangganTerlayani;
  #totalOmsetShift;
  #tokenMasukan;
  #indeksToken;

  constructor(prefixTransaksi) {
    this.#prefixTransaksi = prefixTransaksi;
    this.#etalase = [];
    this.#daftarPelanggan = [];
    this.#daftarStrategiPromo = [];
    this.#totalPelangganTerlayani = 0;
    this.#totalOmsetShift = 0;
    const raw = fs.readFileSync(0, "utf8");
    this.#tokenMasukan = raw.trim().length > 0 ? raw.trim().split(/\s+/) : [];
    this.#indeksToken = 0;
    this.#inisialisasiKatalog();
    this.#inisialisasiPelanggan();
    this.#inisialisasiStrategiPromo();
  }

  // 4 produk baseline Versi 3d20: LAYAK, DISKON 20% (Minuman), DISKON 15%, & TIDAK LAYAK
  #inisialisasiKatalog() {
    this.#etalase = [
      new BarangKonsumsi("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30, "20-10-2027"),
      new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "10-12-2026"),
      new BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40, "RUSAK_RINGAN"),
      new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"),
    ];
  }

  #inisialisasiPelanggan() {
    this.#daftarPelanggan = [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
      new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
    ];
  }

  // Daftar strategi promo disimpan polimorfik dalam array berbasis kontrak StrategiPromo.
  #inisialisasiStrategiPromo() {
    this.#daftarStrategiPromo = [
      new PromoNormal(),
      new PromoJumatBerkah(),
      new PromoHariRaya(),
      new PromoBundling(),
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

  #bacaTokenTeks() {
    if (this.#indeksToken >= this.#tokenMasukan.length) {
      return null;
    }
    return this.#tokenMasukan[this.#indeksToken++].trim();
  }

  #konfirmasiLanjutSesi() {
    process.stdout.write("\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ");
    const res = this.#bacaBilanganBulat();
    if (res.status !== Kasir.#INPUT_VALID) {
      return false;
    }
    return res.nilai === 1;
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

  #tambahKeTransaksiDenganGuard(trx, target, qty, prefixOk) {
    if (!target.isLayakJual()) {
      console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
      return false;
    }
    if (!trx.tambahItem(target, qty)) {
      console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.`);
      return false;
    }
    console.log(
      `[OK] ${prefixOk}${qty} unit [${target.getNama()}] ` +
      `@ Rp ${Barang.formatRupiah(target.hitungHargaJual())} berhasil dimasukkan ke keranjang belanja.`
    );
    return true;
  }

  #tanganiModeCepatSatuUnit(trx) {
    process.stdout.write(`Pilih Nomor Barang Cepat 1 Unit (1-${this.#etalase.length}): `);
    const res = this.#bacaBilanganBulat();
    if (res.status === Kasir.#INPUT_EOF) return false;
    if (res.status === Kasir.#INPUT_INVALID || res.nilai < 1 || res.nilai > this.#etalase.length) {
      console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.#etalase.length}.`);
      return true;
    }
    const target = this.#etalase[res.nilai - 1];
    if (!target.isLayakJual()) {
      console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
      return true;
    }
    if (!trx.tambahItem(target)) {
      console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.`);
      return true;
    }
    console.log(
      `[OK] (Overload 1 Unit) 1 unit [${target.getNama()}] ` +
      `@ Rp ${Barang.formatRupiah(target.hitungHargaJual())} berhasil dimasukkan ke keranjang belanja.`
    );
    return true;
  }

  #tanganiModeScanSku(trx) {
    process.stdout.write("Masukkan Kode SKU Barang (misal BRG13): ");
    const kodeSku = this.#bacaTokenTeks();
    if (kodeSku === null) return false;
    const target = Transaksi.cariBarangByKode(kodeSku, this.#etalase);
    if (!target) {
      console.log(`[GALAT] Kode barang '${kodeSku}' tidak ditemukan di etalase!`);
      return true;
    }
    if (!target.isLayakJual()) {
      console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
      return true;
    }
    process.stdout.write("Masukkan Kuantitas Beli: ");
    const resQty = this.#bacaBilanganBulat();
    if (resQty.status === Kasir.#INPUT_EOF) return false;
    if (resQty.status === Kasir.#INPUT_INVALID || resQty.nilai <= 0) {
      console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
      return true;
    }
    const qty = resQty.nilai;
    if (!trx.tambahItem(kodeSku, qty, this.#etalase)) {
      console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.`);
      return true;
    }
    console.log(
      `[OK] (Overload Scan SKU ${target.getKode()}) ${qty} unit [${target.getNama()}] ` +
      `@ Rp ${Barang.formatRupiah(target.hitungHargaJual())} berhasil dimasukkan ke keranjang belanja.`
    );
    return true;
  }

  // Menampilkan menu strategi promo dan memvalidasi pilihan 1..daftarStrategiPromo.length.
  #tanganiPilihStrategiPromo(trx) {
    const jumlahPromo = this.#daftarStrategiPromo.length;
    while (true) {
      console.log("\n" + "-".repeat(82));
      console.log("PILIH STRATEGI PROMO TRANSAKSI:");
      for (let i = 0; i < jumlahPromo; i++) {
        const strategi = this.#daftarStrategiPromo[i];
        console.log(`  ${i + 1}. ${strategi.getNamaPromo().padEnd(18, " ")} - ${strategi.getDeskripsiPromo()}`);
      }
      process.stdout.write(`Pilih Strategi Promo (1-${jumlahPromo}): `);
      const res = this.#bacaBilanganBulat();
      if (res.status === Kasir.#INPUT_EOF) return false;
      if (res.status === Kasir.#INPUT_INVALID) {
        console.log("[GALAT] Pilihan promo harus berupa angka bulat!");
        continue;
      }
      const pilihan = res.nilai;
      if (pilihan < 1 || pilihan > jumlahPromo) {
        console.log(`[GALAT] Pilihan promo tidak valid! Masukkan angka 1-${jumlahPromo}.`);
        continue;
      }
      const dipilih = this.#daftarStrategiPromo[pilihan - 1];
      const potongan = trx.terapkanStrategiPromo(dipilih);
      console.log(
        `[PROMO] ${dipilih.getNamaPromo()} diterapkan: -Rp ${Barang.formatRupiah(potongan)}. ` +
        `Total setelah promo: Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}`
      );
      return true;
    }
  }

  #tanganiRedeemPoinMember(trx, pelangganDipilih) {
    if (!(pelangganDipilih instanceof PelangganMember)) {
      return true;
    }
    if (pelangganDipilih.getPoin() < PelangganMember.MIN_REDEEM_POIN) {
      return true;
    }
    while (true) {
      process.stdout.write(
        `\n[REDEEM POIN] Saldo Anda ${Barang.formatRupiah(pelangganDipilih.getPoin())} poin ` +
        `(min ${Barang.formatRupiah(PelangganMember.MIN_REDEEM_POIN)} poin, 1 poin = Rp 1). ` +
        "Masukkan poin ditukar (0 = lewati): "
      );
      const resRedeem = this.#bacaBilanganBulat();
      if (resRedeem.status === Kasir.#INPUT_EOF) return false;
      if (resRedeem.status === Kasir.#INPUT_INVALID) {
        console.log("[GALAT] Jumlah poin harus bilangan bulat!");
        continue;
      }
      const jmlPoin = resRedeem.nilai;
      if (jmlPoin === 0) {
        console.log("[INFO] Penukaran poin dilewati.");
        return true;
      }
      if (jmlPoin < 0) {
        console.log("[GALAT] Jumlah poin tidak boleh negatif!");
        continue;
      }
      if (jmlPoin < PelangganMember.MIN_REDEEM_POIN) {
        console.log(`[GALAT] Penukaran poin minimal ${Barang.formatRupiah(PelangganMember.MIN_REDEEM_POIN)} poin!`);
        continue;
      }
      if (jmlPoin > pelangganDipilih.getPoin()) {
        console.log(
          `[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: ${Barang.formatRupiah(pelangganDipilih.getPoin())} poin.`
        );
        continue;
      }
      if (jmlPoin > trx.hitungTotalSetelahPromo()) {
        console.log(
          `[GALAT] Poin ditukar tidak boleh melebihi total setelah promo Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}!`
        );
        continue;
      }
      const potongan = trx.terapkanRedeemPoin(jmlPoin);
      console.log(
        `[OK] Berhasil menukar ${Barang.formatRupiah(jmlPoin)} poin (-Rp ${Barang.formatRupiah(potongan)}). ` +
        `Total tagihan akhir: Rp ${Barang.formatRupiah(trx.hitungTotalAkhir())}`
      );
      return true;
    }
  }

  tampilkanHeaderProgram() {
    console.log("=".repeat(82));
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3D20)");
    console.log("        PBO ENGINE: INTERFACE & STRATEGY PATTERN (STRATEGI PROMO)");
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
    console.log("         Program Kasir 3d20 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${Kasir.#NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${Kasir.#namaMahasiswa} | NPM: ${Kasir.#npmMahasiswa} | Kelas: ${Kasir.#kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.#VERSI_PROGRAM}`);
    console.log("=".repeat(82));
  }

  tampilkanDetailKatalog() {
    console.log("\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):");
    console.log("-".repeat(82));
    for (const b of this.#etalase) {
      b.tampilkanDetail();
      console.log("-".repeat(82));
    }
  }

  tampilkanDaftarPelanggan() {
    console.log("\nDAFTAR PELANGGAN TERDAFTAR:");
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
    console.log("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
    console.log("-".repeat(118));
    console.log("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |");
    console.log("-".repeat(118));
    this.#etalase.forEach((b, i) => b.tampilkanBaris(i + 1));
    console.log("-".repeat(118));
  }

  prosesSatuPelanggan(noUrutTransaksi) {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
    const pelangganDipilih = this.#pilihPelanggan();
    if (!pelangganDipilih) return 0;
    console.log(`[INFO] Melayani: ${pelangganDipilih.getRingkasanStatus()}`);

    const trx = new Transaksi(this.#buatNomorTransaksi(noUrutTransaksi), pelangganDipilih);

    while (true) {
      this.tampilkanTabelEtalase();
      process.stdout.write(
        `Pilih Nomor Barang (1-${this.#etalase.length}), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: `
      );
      const resPil = this.#bacaBilanganBulat();
      if (resPil.status === Kasir.#INPUT_EOF) return 0;
      if (resPil.status === Kasir.#INPUT_INVALID) {
        console.log("[GALAT] Pilihan tidak valid! Masukkan angka bulat.");
        continue;
      }
      if (resPil.nilai === 0) {
        if (trx.isKeranjangKosong()) {
          console.log("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
          continue;
        }
        break;
      }
      if (resPil.nilai === 9) {
        if (!this.#tanganiModeCepatSatuUnit(trx)) return 0;
        continue;
      }
      if (resPil.nilai === 8) {
        if (!this.#tanganiModeScanSku(trx)) return 0;
        continue;
      }
      if (resPil.nilai < 1 || resPil.nilai > this.#etalase.length) {
        console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.#etalase.length}.`);
        continue;
      }
      const target = this.#etalase[resPil.nilai - 1];
      if (!target.isLayakJual()) {
        console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
        continue;
      }
      process.stdout.write(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
      const resQty = this.#bacaBilanganBulat();
      if (resQty.status === Kasir.#INPUT_EOF) return 0;
      if (resQty.status === Kasir.#INPUT_INVALID || resQty.nilai <= 0) {
        console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
        continue;
      }
      this.#tambahKeTransaksiDenganGuard(trx, target, resQty.nilai, "");
    }

    trx.cetakRingkasanKeranjang();

    if (!this.#tanganiPilihStrategiPromo(trx)) {
      return 0;
    }

    if (!this.#tanganiRedeemPoinMember(trx, pelangganDipilih)) {
      return 0;
    }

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
      const kekurangan = trx.hitungTotalAkhir() - trx.getUangBayar();
      console.log(`[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`);
    }

    trx.prosesPelunasan();
    trx.cetakStruk();
    trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);
    return trx.hitungTotalAkhir();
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
  const kasir = new Kasir("TRX261201-");
  kasir.jalankanShift();
}

main();

// endregion

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3d20 JAVASCRIPT
 * ============================================================================
 * 1. Rangkuman Alur Eksekusi Program (Versi 3d20):
 *    a. `Kasir` menginisialisasi 4 produk baseline (`BRG13`, `BRG06`, `BRG17`,
 *       `BRG12`), 3 pelanggan, serta daftar 4 objek `StrategiPromo`.
 *    b. Pada setiap sesi transaksi: kasir memilih pelanggan, mengisi keranjang
 *       belanja (via nomor urut, mode cepat 1 unit `[9]`, atau scan SKU `[8]`),
 *       lalu memilih strategi promo (`[1]-[4]`) setelah checkout item (`0`).
 *    c. `Transaksi.terapkanStrategiPromo(...)` memanggil method kontrak
 *       `hitungPotonganPromo(daftarItem, totalTagihan)` secara polimorfik.
 *    d. Jika pelanggan adalah `PelangganMember` dengan saldo >= 1.000 poin,
 *       redeem poin divalidasi maksimal sebesar `hitungTotalSetelahPromo()`.
 *    e. Pelunasan mengurangi stok, menambah poin member dari `hitungTotalAkhir()`,
 *       mencetak struk ke terminal, dan mengekspor nota resmi `struk_*.txt`.
 *
 * 2. Cara Kerja Kontrak Interface & Strategy Pattern di JavaScript:
 *    - JavaScript tidak mempunyai kata kunci `interface` seperti Java. Sebagai
 *      padanan edukatifnya, `StrategiPromo` memakai `if (new.target === StrategiPromo)`
 *      agar tidak bisa diinstansiasi langsung, dan ketiga method kontraknya
 *      melempar `Error` jika tidak di-override.
 *    - *Open-Closed Principle (OCP)*: `Transaksi` tidak perlu diubah setiap kali
 *      ada event promo baru, karena `Transaksi` hanya bergantung pada kontrak
 *      `StrategiPromo` (*Loose Coupling*).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa memeriksa `typeof kategori === "string"` atau tidak menyamakan huruf
 *      besar/kecil (`.toLowerCase()`) saat mencocokkan `"Sembako"` / `"Minuman"`.
 *    - Menggunakan operator `/` di JavaScript tanpa `Math.trunc(...)` sehingga
 *      menghasilkan angka desimal saat menghitung diskon 10% atau kelipatan 3 unit.
 *    - Membiarkan potongan promo melebihi `totalTagihan` atau mengizinkan
 *      redeem poin melebihi `hitungTotalSetelahPromo()` sehingga total negatif.
 * ============================================================================
 */
// endregion
