// region HEADER & DOKUMENTASI VERSI 3e10
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3e10 (JAVASCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3e10.js
 * Versi Program : Versi 3e10 (Persistence: Repository Pattern Polimorfis - CSV)
 *
 * Deskripsi & Evolusi dari Versi 3d30 ke Versi 3e10:
 * Pada Versi 3d30, seluruh data barang (`etalase`) dan `daftarPelanggan` masih
 * di-hardcode di dalam RAM. Begitu program ditutup, stok yang sudah terjual
 * dan saldo poin Member yang berubah langsung ter-reset kembali ke angka awal!
 * Pada Versi 3e10, kita tetap mempertahankan seluruh pilar PBO 3d10-3d30
 * (`Barang`, `Pelanggan`, `StrategiPromo`, `Diskonable`, dan `Cetakable`),
 * lalu menambahkan lapisan **Persistence** memakai **Repository Pattern Polimorfis**:
 * 1. Kontrak `BarangRepository` & `PelangganRepository` (guard `new.target`):
 *    - `muatSemua()` untuk memuat & merekonstruksi objek dari media simpan.
 *    - `simpanSemua(...)` untuk menyimpan kondisi terbaru objek ke disk.
 * 2. Implementasi Konkret CSV (UTF-8 tanpa BOM, pemisah titik koma `;`):
 *    - `CsvBarangRepository` -> berkas `katalog_3e10.csv`
 *      Format baris: `kode;nama;kategori;harga;stok;jenis_subclass;info_khusus`
 *      Otomatis *seed* 4 produk baseline (BRG02, BRG15, BRG09, BRG20) bila
 *      berkas belum tersedia, lalu merekonstruksi `BarangKonsumsi` vs
 *      `BarangRumahTangga` secara polimorfis saat `muatSemua()`.
 *    - `CsvPelangganRepository` -> berkas `pelanggan_3e10.csv`
 *      Format baris: `id;nama;tipe;no_member;poin`
 *      Otomatis *seed* 3 pelanggan baseline (PLG-01 Ibu Sari, PLG-02 Pak Andi,
 *      PLG-03 Mba Rina) bila berkas belum ada, serta merekonstruksi
 *      `PelangganReguler` vs `PelangganMember`.
 * 3. Dependency Injection (DI) & Auto-Sync di `Kasir`:
 *    - `Kasir` menerima `barangRepo` & `pelangganRepo` lewat konstruktor,
 *      memanggil `muatSemua()` saat inisialisasi, dan otomatis menyinkronkan
 *      kedua repositori via `simpanSemua(...)` tepat setelah transaksi lunas.
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - *In-Memory* vs *Repository* = **Main Game Tanpa Save vs Memory Card / Cloud Save**:
 *   Program 3a-3d itu seperti main konsol tanpa *Memory Card*—begitu listrik
 *   mati, progres stok & poin balik ke nol. Dengan *Repository*, tiap selesai
 *   checkout program langsung menekan tombol *Save* ke berkas CSV!
 * - *Repository Interface* = **Colokan Adaptor Universal**:
 *   `Kasir` cukup memanggil `barangRepo.simpanSemua(etalase)` lewat kontrak
 *   `BarangRepository`. Ia tidak peduli di balik layar data disimpan ke CSV
 *   (`CsvBarangRepository`) atau nanti diganti ke SQLite—persis seperti HP
 *   yang tetap ngecas pakai kabel USB baik dari PLN maupun powerbank.
 *
 * Standar Penamaan Internasional (Airbnb / MDN JS Style):
 * - Class / Kontrak : PascalCase (`BarangRepository`, `CsvBarangRepository`)
 * - Method/Variabel : camelCase (`muatSemua`, `simpanSemua`, `barangRepo`)
 * - Konstanta       : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `HEADER_CSV`)
 * - Protected/Priv  : `_atribut` (konvensi protected) vs `#atribut` (hard-private ES2022)
 *
 * Komparasi Singkat dengan C++ & Java (Aturan 13):
 * - Di Java, kontrak memakai `interface`; di C++ memakai abstract class
 *   pure-virtual (`= 0`); di JavaScript (ES6+), kontrak dimodelkan dengan
 *   class abstrak berpenjaga `new.target === ...` serta method placeholder yang
 *   melempar `Error` jika belum di-override.
 * ============================================================================
 */
// endregion

"use strict";

const fs = require("fs");

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)

/**
 * Kontrak interface Diskonable (ISP: terpisah dari kemampuan cetak agar
 * entitas non-diskon seperti Pelanggan tidak dipaksa memilikinya).
 */
class Diskonable {
  constructor() {
    if (new.target === Diskonable) {
      throw new TypeError("Kontrak interface Diskonable tidak dapat diinstansiasi langsung!");
    }
  }

  hitungNominalDiskon() {
    throw new Error("Method kontrak hitungNominalDiskon() wajib diimplementasikan!");
  }

  hitungHargaSetelahDiskon() {
    throw new Error("Method kontrak hitungHargaSetelahDiskon() wajib diimplementasikan!");
  }

  getLabelDiskon() {
    throw new Error("Method kontrak getLabelDiskon() wajib diimplementasikan!");
  }
}

/**
 * Kontrak interface Cetakable untuk entitas lintas hierarki yang dapat
 * memformat ringkasan teks dirinya dan mencetak output ke konsol.
 */
class Cetakable {
  constructor() {
    if (new.target === Cetakable) {
      throw new TypeError("Kontrak interface Cetakable tidak dapat diinstansiasi langsung!");
    }
  }

  formatTeksCetak() {
    throw new Error("Method kontrak formatTeksCetak() wajib diimplementasikan!");
  }

  cetakKeKonsol() {
    throw new Error("Method kontrak cetakKeKonsol() wajib diimplementasikan!");
  }
}

/**
 * Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
 * secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
 */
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
  getNamaPromo() {
    return "Promo Jumat Berkah";
  }

  getDeskripsiPromo() {
    return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
  }

  hitungPotonganPromo(daftarItem, totalTagihan) {
    if (!Array.isArray(daftarItem) || totalTagihan < 30000) {
      return 0;
    }
    let subtotalEligible = 0;
    for (const item of daftarItem) {
      if (!item || !item.getBarang()) continue;
      const kategori = item.getBarang().getKategori();
      if (
        typeof kategori === "string" &&
        (kategori.toLowerCase() === "sembako" || kategori.toLowerCase() === "minuman")
      ) {
        subtotalEligible += item.hitungSubtotal();
      }
    }
    return Math.min(totalTagihan, Math.trunc((subtotalEligible * 10) / 100));
  }
}

class PromoHariRaya extends StrategiPromo {
  getNamaPromo() {
    return "Promo Hari Raya";
  }

  getDeskripsiPromo() {
    return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
  }

  hitungPotonganPromo(_daftarItem, totalTagihan) {
    if (totalTagihan >= 75000) {
      return Math.min(totalTagihan, 10000);
    }
    return 0;
  }
}

class PromoBundling extends StrategiPromo {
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
      if (!item || !item.getBarang()) {
        continue;
      }
      const kode = item.getBarang().getKode().toUpperCase();
      qtyPerSku.set(kode, (qtyPerSku.get(kode) || 0) + item.getKuantitas());
    }
    let totalPotongan = 0;
    for (const qty of qtyPerSku.values()) {
      if (qty >= 3) {
        totalPotongan += Math.trunc(qty / 3) * 2500;
      }
    }
    return Math.min(totalTagihan, totalPotongan);
  }
}

// endregion

// region HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE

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

  // Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass.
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

  // Implementasi kontrak interface Diskonable pada induk abstrak Barang.
  hitungNominalDiskon() {
    return Math.max(0, this._harga - this.hitungHargaJual());
  }

  hitungHargaSetelahDiskon() {
    return this.hitungHargaJual();
  }

  getLabelDiskon() {
    return this.getLabelStatusJual();
  }

  // Implementasi kontrak interface Cetakable pada induk abstrak Barang.
  formatTeksCetak() {
    return (
      `[${this._kode}] ${this._nama}` +
      ` | Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())}` +
      ` | Stok: ${this._stok}` +
      ` | Status: ${this.getLabelStatusJual()}`
    );
  }

  cetakKeKonsol() {
    this.tampilkanDetail();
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
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this._harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this._stok}`
    );
    console.log(
      `Tgl. Kadaluarsa : ${this.#tanggalKadaluarsa} ` +
      `| Status Jual: ${this.getLabelStatusJual()} ` +
      `| Diskonable: -Rp ${Barang.formatRupiah(this.hitungNominalDiskon())}`
    );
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
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this._harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this._stok}`
    );
    console.log(
      `Kondisi Kemasan : ${this.#kondisiKemasan} ` +
      `| Status Jual: ${this.getLabelStatusJual()} ` +
      `| Diskonable: -Rp ${Barang.formatRupiah(this.hitungNominalDiskon())}`
    );
    if (this.#kondisiKemasan === "RUSAK_RINGAN") {
      console.log("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!");
    } else if (this.#kondisiKemasan === "RUSAK_BERAT") {
      console.log("[DITOLAK] Kemasan rusak berat, dilarang dijual!");
    }
  }
}

// endregion

// region HIERARKI 2: ABSTRACT PELANGGAN IMPLEMENTS CETAKABLE

class Pelanggan extends Cetakable {
  constructor(idPelanggan, namaPelanggan) {
    super();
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

  // Implementasi interface Cetakable pada Pelanggan.
  formatTeksCetak() {
    return this.getRingkasanStatus();
  }

  cetakKeKonsol() {
    this.tampilkanInfo();
  }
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

// region LAPISAN PERSISTENCE: REPOSITORY PATTERN POLIMORFIS (VERSI 3e10)

/**
 * Kontrak abstraksi akses data Barang.
 * Kasir cukup mengenal `muatSemua()` dan `simpanSemua(daftarBarang)` tanpa
 * bergantung langsung pada implementasi file CSV atau database tertentu.
 */
class BarangRepository {
  constructor() {
    if (new.target === BarangRepository) {
      throw new TypeError("Kontrak interface BarangRepository tidak dapat diinstansiasi langsung!");
    }
  }

  muatSemua() {
    throw new Error("Method kontrak muatSemua() wajib diimplementasikan!");
  }

  simpanSemua(_daftarBarang) {
    throw new Error("Method kontrak simpanSemua() wajib diimplementasikan!");
  }
}

/**
 * Kontrak abstraksi akses data Pelanggan beserta saldo poin Member-nya.
 */
class PelangganRepository {
  constructor() {
    if (new.target === PelangganRepository) {
      throw new TypeError("Kontrak interface PelangganRepository tidak dapat diinstansiasi langsung!");
    }
  }

  muatSemua() {
    throw new Error("Method kontrak muatSemua() wajib diimplementasikan!");
  }

  simpanSemua(_daftarPelanggan) {
    throw new Error("Method kontrak simpanSemua() wajib diimplementasikan!");
  }
}

/**
 * Implementasi BarangRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: kode;nama;kategori;harga;stok;jenis_subclass;info_khusus
 */
class CsvBarangRepository extends BarangRepository {
  static #PEMISAH_CSV = ";";
  static #HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";

  #pathCsv;

  constructor(pathCsv = "katalog_3e10.csv") {
    super();
    const bersih = typeof pathCsv === "string" ? pathCsv.trim() : "";
    this.#pathCsv = bersih ? bersih : "katalog_3e10.csv";
  }

  getPathCsv() { return this.#pathCsv; }

  // 4 produk baseline acak Versi 3e10 (2 ganjil, 2 genap dari Master BRG01-BRG20)
  #buatDataSeedAwal() {
    return [
      new BarangKonsumsi("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-12-2026"),
      new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "BAIK"),
      new BarangKonsumsi("BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "15-10-2027"),
      new BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_BERAT"),
    ];
  }

  muatSemua() {
    if (!fs.existsSync(this.#pathCsv) || fs.statSync(this.#pathCsv).size === 0) {
      const seed = this.#buatDataSeedAwal();
      this.simpanSemua(seed);
      console.log(`[REPOSITORY] Seed awal barang ditulis ke ${this.#pathCsv} (${seed.length} produk).`);
      return seed;
    }

    const hasil = [];
    try {
      let isi = fs.readFileSync(this.#pathCsv, "utf8");
      if (isi.startsWith("\uFEFF")) {
        isi = isi.slice(1);
      }
      for (const barisMentah of isi.split(/\r?\n/)) {
        const bersih = barisMentah.trim();
        if (!bersih || bersih.toLowerCase().startsWith("kode;")) {
          continue;
        }
        const kolom = bersih.split(CsvBarangRepository.#PEMISAH_CSV);
        if (kolom.length < 7) {
          continue;
        }
        const kode = kolom[0].trim();
        const nama = kolom[1].trim();
        const kategori = kolom[2].trim();
        const hargaStr = kolom[3].trim();
        const stokStr = kolom[4].trim();
        if (!/^[+-]?\d+$/.test(hargaStr) || !/^[+-]?\d+$/.test(stokStr)) {
          continue;
        }
        const harga = Number(hargaStr);
        const stok = Number(stokStr);
        const jenisSubclass = kolom[5].trim().toLowerCase();
        const infoKhusus = kolom[6].trim();

        // Rekonstruksi Polimorfis (Hydration): teks CSV -> instance subclass yang tepat.
        if (jenisSubclass === "barangkonsumsi" || jenisSubclass === "konsumsi") {
          hasil.push(new BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus));
        } else if (jenisSubclass === "barangrumahtangga" || jenisSubclass === "rumah_tangga") {
          hasil.push(new BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus));
        }
      }
    } catch (_err) {
      console.log(`[PERINGATAN] Gagal membaca berkas '${this.#pathCsv}', menggunakan data seed sementara.`);
      return this.#buatDataSeedAwal();
    }
    if (hasil.length === 0) {
      const seed = this.#buatDataSeedAwal();
      this.simpanSemua(seed);
      console.log(`[PERINGATAN] Isi '${this.#pathCsv}' tidak memuat data barang valid; menulis ulang data seed (${seed.length} produk).`);
      return seed;
    }
    return hasil;
  }

  simpanSemua(daftarBarang) {
    if (!Array.isArray(daftarBarang)) {
      return;
    }
    const bersihCsv = (s) => String(s ?? "").replace(/;/g, ",").replace(/[\r\n]+/g, " ");
    try {
      const baris = [CsvBarangRepository.#HEADER_CSV];
      for (const b of daftarBarang) {
        if (!b) continue;
        let infoKhusus = "";
        if (b instanceof BarangKonsumsi) {
          infoKhusus = b.getTanggalKadaluarsa();
        } else if (b instanceof BarangRumahTangga) {
          infoKhusus = b.getKondisiKemasan();
        }
        baris.push(
          `${bersihCsv(b.getKode())}${CsvBarangRepository.#PEMISAH_CSV}` +
          `${bersihCsv(b.getNama())}${CsvBarangRepository.#PEMISAH_CSV}` +
          `${bersihCsv(b.getKategori())}${CsvBarangRepository.#PEMISAH_CSV}` +
          `${b.getHarga()}${CsvBarangRepository.#PEMISAH_CSV}` +
          `${b.getStok()}${CsvBarangRepository.#PEMISAH_CSV}` +
          `${bersihCsv(b.getJenisSubclass())}${CsvBarangRepository.#PEMISAH_CSV}` +
          `${bersihCsv(infoKhusus)}`
        );
      }
      fs.writeFileSync(this.#pathCsv, baris.join("\n") + "\n", "utf8");
    } catch (_err) {
      console.log(`[PERINGATAN] Gagal menyimpan katalog ke '${this.#pathCsv}'.`);
    }
  }
}

/**
 * Implementasi PelangganRepository berbasis berkas CSV lokal (UTF-8 tanpa BOM).
 * Format baris: id;nama;tipe;no_member;poin
 */
class CsvPelangganRepository extends PelangganRepository {
  static #PEMISAH_CSV = ";";
  static #HEADER_CSV = "id;nama;tipe;no_member;poin";

  #pathCsv;

  constructor(pathCsv = "pelanggan_3e10.csv") {
    super();
    const bersih = typeof pathCsv === "string" ? pathCsv.trim() : "";
    this.#pathCsv = bersih ? bersih : "pelanggan_3e10.csv";
  }

  getPathCsv() { return this.#pathCsv; }

  #buatDataSeedAwal() {
    return [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
      new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0),
    ];
  }

  muatSemua() {
    if (!fs.existsSync(this.#pathCsv) || fs.statSync(this.#pathCsv).size === 0) {
      const seed = this.#buatDataSeedAwal();
      this.simpanSemua(seed);
      console.log(`[REPOSITORY] Seed awal pelanggan ditulis ke ${this.#pathCsv} (${seed.length} pelanggan).`);
      return seed;
    }

    const hasil = [];
    try {
      let isi = fs.readFileSync(this.#pathCsv, "utf8");
      if (isi.startsWith("\uFEFF")) {
        isi = isi.slice(1);
      }
      for (const barisMentah of isi.split(/\r?\n/)) {
        const bersih = barisMentah.trim();
        if (!bersih || bersih.toLowerCase().startsWith("id;")) {
          continue;
        }
        const kolom = bersih.split(CsvPelangganRepository.#PEMISAH_CSV);
        if (kolom.length < 5) {
          continue;
        }
        const id = kolom[0].trim();
        const nama = kolom[1].trim();
        const tipe = kolom[2].trim();
        const noMember = kolom[3].trim();
        const poinStr = kolom[4].trim();
        const poin = /^[+-]?\d+$/.test(poinStr) ? Number(poinStr) : 0;

        // Rekonstruksi Polimorfis PelangganReguler vs PelangganMember
        if (tipe.toLowerCase() === "member") {
          hasil.push(new PelangganMember(id, nama, noMember, poin));
        } else {
          hasil.push(new PelangganReguler(id, nama));
        }
      }
    } catch (_err) {
      console.log(`[PERINGATAN] Gagal membaca berkas '${this.#pathCsv}', menggunakan data seed sementara.`);
      return this.#buatDataSeedAwal();
    }
    if (hasil.length === 0) {
      const seed = this.#buatDataSeedAwal();
      this.simpanSemua(seed);
      console.log(`[PERINGATAN] Isi '${this.#pathCsv}' tidak memuat data pelanggan valid; menulis ulang data seed (${seed.length} pelanggan).`);
      return seed;
    }
    return hasil;
  }

  simpanSemua(daftarPelanggan) {
    if (!Array.isArray(daftarPelanggan)) {
      return;
    }
    const bersihCsv = (s) => String(s ?? "").replace(/;/g, ",").replace(/[\r\n]+/g, " ");
    try {
      const baris = [CsvPelangganRepository.#HEADER_CSV];
      for (const p of daftarPelanggan) {
        if (!p) continue;
        if (p instanceof PelangganMember) {
          baris.push(
            `${bersihCsv(p.getIdPelanggan())}${CsvPelangganRepository.#PEMISAH_CSV}` +
            `${bersihCsv(p.getNamaPelanggan())}${CsvPelangganRepository.#PEMISAH_CSV}` +
            `Member${CsvPelangganRepository.#PEMISAH_CSV}` +
            `${bersihCsv(p.getNoMember())}${CsvPelangganRepository.#PEMISAH_CSV}` +
            `${p.getPoin()}`
          );
        } else {
          baris.push(
            `${bersihCsv(p.getIdPelanggan())}${CsvPelangganRepository.#PEMISAH_CSV}` +
            `${bersihCsv(p.getNamaPelanggan())}${CsvPelangganRepository.#PEMISAH_CSV}` +
            `Reguler${CsvPelangganRepository.#PEMISAH_CSV}` +
            `-${CsvPelangganRepository.#PEMISAH_CSV}` +
            `0`
          );
        }
      }
      fs.writeFileSync(this.#pathCsv, baris.join("\n") + "\n", "utf8");
    } catch (_err) {
      console.log(`[PERINGATAN] Gagal menyimpan pelanggan ke '${this.#pathCsv}'.`);
    }
  }
}

// endregion

// region ITEMBELANJA (CETAKABLE), TRANSAKSI (DISKONABLE, CETAKABLE) & KASIR CONTROLLER

class ItemBelanja extends Cetakable {
  #barang;
  #kuantitas;

  constructor(barang, kuantitas) {
    super();
    this.#barang = barang;
    this.#kuantitas = Math.max(1, kuantitas);
  }

  getBarang() { return this.#barang; }
  getKuantitas() { return this.#kuantitas; }

  hitungSubtotal() {
    return this.#barang ? this.#barang.hitungHargaJual() * this.#kuantitas : 0;
  }

  formatTeksCetak() {
    if (!this.#barang) return "-";
    return `${this.#barang.getNama()} x ${this.#kuantitas} = Rp ${Barang.formatRupiah(this.hitungSubtotal())}`;
  }

  cetakKeKonsol() {
    console.log(this.formatTeksCetak());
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

// Transaksi memenuhi kontrak ganda: Diskonable dan Cetakable.
class Transaksi {
  static #NAMA_PENGEMBANG = "Rakhmat Dedi G";
  static #VERSI_PROGRAM = "Versi 3e10";
  static #namaMahasiswa = "Budi Santoso";
  static #npmMahasiswa = "22081010099";
  static #kelasMahasiswa = "IF-26-PBO";

  #noTransaksi;
  #pelanggan;
  #daftarItem;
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
    ];
    if (this.#potonganPromo > 0) {
      baris.push(`Promo (${this.#strategiPromo.getNamaPromo()}): -Rp ${Barang.formatRupiah(this.#potonganPromo)}`);
    } else {
      baris.push(`Promo (${this.#strategiPromo.getNamaPromo()}): Rp 0`);
    }
    if (this.#poinDitukar > 0) {
      baris.push(`Redeem Poin (${this.#poinDitukar} pt) : -Rp ${Barang.formatRupiah(this.#potonganPoin)}`);
    }
    baris.push(
      `Total Diskon Faktur   : -Rp ${Barang.formatRupiah(this.hitungNominalDiskon())} [${this.getLabelDiskon()}]`,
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
  getPelanggan() { return this.#pelanggan; }
  getStrategiPromo() { return this.#strategiPromo; }
  getPotonganPromo() { return this.#potonganPromo; }
  getPoinDitukar() { return this.#poinDitukar; }
  getPotonganPoin() { return this.#potonganPoin; }
  getUangBayar() { return this.#uangBayar; }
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
    if (!barangOrKode || qty <= 0 || !barangOrKode.isLayakJual()) return false;
    const totalQty = qty + this.hitungQtyDiKeranjang(barangOrKode);
    if (!barangOrKode.isStokCukup(totalQty)) return false;
    this.#daftarItem.push(new ItemBelanja(barangOrKode, qty));
    return true;
  }

  hitungTotalTagihan() {
    return this.#daftarItem.reduce((acc, item) => acc + item.hitungSubtotal(), 0);
  }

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

  // Implementasi kontrak Multiple Interface 1: Diskonable.
  hitungNominalDiskon() {
    return this.#potonganPromo + this.#potonganPoin;
  }

  hitungHargaSetelahDiskon() {
    return this.hitungTotalAkhir();
  }

  getLabelDiskon() {
    if (this.hitungNominalDiskon() === 0) {
      return "NORMAL";
    }
    if (this.#potonganPromo > 0 && this.#potonganPoin > 0) {
      return `${this.#strategiPromo.getNamaPromo()} + Redeem ${this.#poinDitukar} poin`;
    }
    if (this.#potonganPromo > 0) {
      return this.#strategiPromo.getNamaPromo();
    }
    return `Redeem ${this.#poinDitukar} poin`;
  }

  // Implementasi kontrak Multiple Interface 2: Cetakable.
  formatTeksCetak() {
    const namaPlg = this.#pelanggan ? this.#pelanggan.getNamaPelanggan() : "-";
    return (
      `[${this.#noTransaksi}] ${namaPlg}` +
      ` | Akhir: Rp ${Barang.formatRupiah(this.hitungTotalAkhir())}` +
      ` | Diskon: Rp ${Barang.formatRupiah(this.hitungNominalDiskon())}` +
      ` (${this.getLabelDiskon()})`
    );
  }

  cetakKeKonsol() {
    this.cetakStruk();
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
      if (item.getBarang()) {
        console.log(`   ${item.getBarang().getInfoKhusus()}`);
      }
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
      out.push(`Kasir / Engine        : PBO ${Transaksi.#VERSI_PROGRAM} (Repository Pattern Polimorfis)`);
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
  static #VERSI_PROGRAM = "Versi 3e10";
  static #namaMahasiswa = "Budi Santoso";
  static #npmMahasiswa = "22081010099";
  static #kelasMahasiswa = "IF-26-PBO";

  static #INPUT_VALID = 1;
  static #INPUT_INVALID = 0;
  static #INPUT_EOF = -1;

  #prefixTransaksi;
  #barangRepo;
  #pelangganRepo;
  #etalase;
  #daftarPelanggan;
  #daftarPromo;
  #riwayatTransaksi;
  #totalPelangganTerlayani;
  #totalOmsetShift;
  #tokenMasukan;
  #indeksToken;

  /**
   * Dependency Injection via Constructor:
   * Kasir menerima kontrak BarangRepository & PelangganRepository dari luar
   * sehingga media simpan bisa diganti secara modular.
   */
  constructor(prefixTransaksi, barangRepo, pelangganRepo) {
    this.#prefixTransaksi = prefixTransaksi;
    this.#barangRepo = barangRepo || new CsvBarangRepository();
    this.#pelangganRepo = pelangganRepo || new CsvPelangganRepository();
    this.#etalase = [];
    this.#daftarPelanggan = [];
    this.#daftarPromo = [];
    this.#riwayatTransaksi = [];
    this.#totalPelangganTerlayani = 0;
    this.#totalOmsetShift = 0;
    const raw = fs.readFileSync(0, "utf8");
    this.#tokenMasukan = raw.trim().length > 0 ? raw.trim().split(/\s+/) : [];
    this.#indeksToken = 0;
    this.#inisialisasi();
  }

  // Load phase: muat data polimorfis dari Repository saat aplikasi dibuka.
  #inisialisasi() {
    this.#etalase = [...this.#barangRepo.muatSemua()];
    this.#daftarPelanggan = [...this.#pelangganRepo.muatSemua()];
    this.#inisialisasiPromo();
  }

  #inisialisasiPromo() {
    this.#daftarPromo = [
      new PromoNormal(),
      new PromoJumatBerkah(),
      new PromoHariRaya(),
      new PromoBundling(),
    ];
  }

  // Polymorphic Helper Method: menerima objek apa pun yang memenuhi kontrak Cetakable.
  cetakDokumenCetakable(objekCetak) {
    if (objekCetak && typeof objekCetak.cetakKeKonsol === "function") {
      objekCetak.cetakKeKonsol();
    }
  }

  // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit.
  hitungTotalPotensiDiskonEtalase() {
    let totalPotensi = 0;
    for (const itemDiskon of this.#etalase) {
      if (itemDiskon && typeof itemDiskon.hitungNominalDiskon === "function") {
        totalPotensi += itemDiskon.hitungNominalDiskon();
      }
    }
    return totalPotensi;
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
    this.#tambahKeTransaksiDenganGuard(trx, target, 1, "(Cepat 1 Unit) ");
    return true;
  }

  #tanganiModeScanSku(trx) {
    process.stdout.write("Masukkan Kode SKU Barang (misal BRG09): ");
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
    this.#tambahKeTransaksiDenganGuard(trx, target, resQty.nilai, `(Scan SKU ${target.getKode()}) `);
    return true;
  }

  #tanganiPemilihanStrategiPromo(trx) {
    const jumlahPromo = this.#daftarPromo.length;
    while (true) {
      console.log("\n" + "-".repeat(82));
      console.log("PILIH STRATEGI PROMO TRANSAKSI:");
      for (let i = 0; i < jumlahPromo; i++) {
        const p = this.#daftarPromo[i];
        console.log(`  ${i + 1}. ${p.getNamaPromo().padEnd(19, " ")} - ${p.getDeskripsiPromo()}`);
      }
      process.stdout.write(`Pilih Strategi Promo (1-${jumlahPromo}): `);
      const resPromo = this.#bacaBilanganBulat();
      if (resPromo.status === Kasir.#INPUT_EOF) return false;
      if (resPromo.status === Kasir.#INPUT_INVALID || resPromo.nilai < 1 || resPromo.nilai > jumlahPromo) {
        console.log(`[GALAT] Pilihan promo tidak valid! Masukkan angka 1-${jumlahPromo}.`);
        continue;
      }
      const dipilih = this.#daftarPromo[resPromo.nilai - 1];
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
    if (pelangganDipilih.getPoin() < PelangganMember.MIN_REDEEM_POIN || trx.hitungTotalSetelahPromo() <= 0) {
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
          `[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}!`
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
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3e10)");
    console.log("     PBO ENGINE: REPOSITORY PATTERN POLIMORFIS (CSV PERSISTENCE LAYER)");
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
    console.log("         Program Kasir 3e10 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${Kasir.#NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${Kasir.#namaMahasiswa} | NPM: ${Kasir.#npmMahasiswa} | Kelas: ${Kasir.#kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.#VERSI_PROGRAM}`);
    console.log("=".repeat(82));
  }

  tampilkanDetailKatalog() {
    console.log("\nINSPEKSI DETAIL KATALOG DARI REPOSITORY VIA CETAKABLE & DISKONABLE:");
    console.log("-".repeat(82));
    for (const b of this.#etalase) {
      this.cetakDokumenCetakable(b);
      console.log(`Ringkasan Cetak : ${b.formatTeksCetak()}`);
      console.log("-".repeat(82));
    }
    console.log(
      `[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp ${Barang.formatRupiah(this.hitungTotalPotensiDiskonEtalase())}`
    );
  }

  tampilkanDaftarPelanggan() {
    console.log("\nDAFTAR PELANGGAN TERDAFTAR (TERMUAT DARI REPOSITORY):");
    console.log("-".repeat(69));
    console.log("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
    console.log("-".repeat(69));
    this.#daftarPelanggan.forEach((p, i) => {
      process.stdout.write(`| ${String(i + 1).padStart(2, " ")} `);
      this.cetakDokumenCetakable(p);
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
    console.log(`[INFO] Melayani: ${pelangganDipilih.formatTeksCetak()}`);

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

    if (!this.#tanganiPemilihanStrategiPromo(trx)) {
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
    // Save phase: sinkronkan mutasi stok & saldo poin ke CSV segera setelah transaksi lunas.
    this.#barangRepo.simpanSemua(this.#etalase);
    this.#pelangganRepo.simpanSemua(this.#daftarPelanggan);
    this.#riwayatTransaksi.push(trx);
    this.cetakDokumenCetakable(trx);
    console.log("[PERSISTENCE] Katalog & saldo pelanggan berhasil disinkronkan ke disk (CSV).");
    trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);
    return trx.hitungTotalAkhir();
  }

  tampilkanRekapitulasiShift() {
    console.log("\n" + "=".repeat(82));
    console.log("   LAPORAN REKAPITULASI SHIFT KASIR & STATUS PERSISTENSI REPOSITORY");
    console.log("=".repeat(82));
    console.log(`Total Pelanggan Terlayani : ${this.#totalPelangganTerlayani} Orang`);
    console.log(`Total Omset Penjualan     : Rp ${Barang.formatRupiah(this.#totalOmsetShift)}`);

    console.log("\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):");
    let totalDiskonShift = 0;
    for (const t of this.#riwayatTransaksi) {
      console.log(` - ${t.formatTeksCetak()}`);
      totalDiskonShift += t.hitungNominalDiskon();
    }
    console.log(`Total Diskon Transaksi Shift   : Rp ${Barang.formatRupiah(totalDiskonShift)}`);
    console.log(
      `Potensi Diskon Unit Etalase    : Rp ${Barang.formatRupiah(this.hitungTotalPotensiDiskonEtalase())}`
    );

    console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE (TERSIMPAN DI CSV):");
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
  const barangRepo = new CsvBarangRepository("katalog_3e10.csv");
  const pelangganRepo = new CsvPelangganRepository("pelanggan_3e10.csv");
  const kasir = new Kasir("TRX261201-", barangRepo, pelangganRepo);
  kasir.jalankanShift();
}

main();

// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3e10 JAVASCRIPT
 * ============================================================================
 * 1. Mengapa Memisahkan Repository dari Entity & Controller (Separation of Concerns):
 *    - Class `Barang` dan `Pelanggan` berfokus penuh pada aturan bisnis domain
 *      (diskon kadaluarsa, kondisi kemasan, akumulasi & redeem poin).
 *    - Class `Kasir` berfokus mengatur alur transaksi konsumen.
 *    - Detail baca/tulis berkas CSV diisolasi di `CsvBarangRepository` dan
 *      `CsvPelangganRepository` agar pergantian media penyimpanan tidak merusak
 *      logika bisnis utama.
 *
 * 2. Dependency Injection (DI) & Loose Coupling pada `Kasir`:
 *    - `Kasir` menerima instance `barangRepo` dan `pelangganRepo` lewat
 *      konstruktornya, sehingga media penyimpanan mudah diganti (misal ke DB
 *      atau repositori tiruan saat unit test) tanpa menyentuh alur kasir.
 *
 * 3. Rekonstruksi Polimorfis (Polymorphic Hydration) & UTF-8 Tanpa BOM:
 *    - `muatSemua()` membaca kolom `jenis_subclass` (`BarangKonsumsi` vs
 *      `BarangRumahTangga`) serta `tipe` (`Member` vs `Reguler`) agar objek
 *      konkret yang dibuat kembali memiliki perilaku diskon dan poin yang tepat.
 *    - `fs.writeFileSync(..., "utf8")` menulis UTF-8 tanpa BOM agar kolom
 *      pertama (`kode`/`id`) tidak tercemar karakter tersembunyi `0xEF 0xBB 0xBF`.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menaruh `fs.readFileSync` / `fs.writeFileSync` CSV langsung di dalam
 *      `Barang` atau `Pelanggan` (melanggar Single Responsibility Principle).
 *    - Lupa memanggil `simpanSemua(...)` setelah `prosesPelunasan()` sehingga
 *      mutasi stok & saldo poin hilang saat program ditutup.
 * ============================================================================
 */
// endregion
