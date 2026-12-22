// region HEADER & DOKUMENTASI VERSI 3d30
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d30 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d30.ts
 * Versi Program : Versi 3d30 (Multiple Interfaces: implements Diskonable, Cetakable)
 *
 * Deskripsi & Evolusi dari Versi 3d10 & 3d20 ke Versi 3d30:
 * Di TypeScript (sama seperti Java), sebuah class hanya boleh mewarisi satu
 * superclass (`extends`), namun bebas menandatangani BANYAK kontrak interface
 * sekaligus (`implements A, B`). Pada Versi 3d30, fondasi `abstract class`
 * (3d10) dan `StrategiPromo` (3d20) diperluas dengan dua *Capability Interface*
 * lintas hierarki:
 * 1. `interface Diskonable`:
 *    - Kontrak entitas yang memiliki kalkulasi potongan dan harga setelah diskon:
 *      `hitungNominalDiskon()`, `hitungHargaSetelahDiskon()`, `getLabelDiskon()`.
 * 2. `interface Cetakable`:
 *    - Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 *      dan mencetak ke konsol: `formatTeksCetak()`, `cetakKeKonsol()`.
 * 3. Multiple Interfaces di Entitas Inti:
 *    - `abstract class Barang implements Diskonable, Cetakable`
 *    - `abstract class Pelanggan implements Cetakable`
 *    - `class ItemBelanja implements Cetakable`
 *    - `class Transaksi implements Diskonable, Cetakable`
 *      (`hitungNominalDiskon()` = `potonganPromo + potonganPoin`;
 *       `hitungHargaSetelahDiskon()` = `hitungTotalAkhir()`).
 * 4. Polimorfisme Berbasis Interface pada `Kasir`:
 *    - `cetakDokumenCetakable(objekCetak: Cetakable)` menerima objek lintas
 *      hierarki (`Barang`, `Pelanggan`, `ItemBelanja`, `Transaksi`).
 *    - `hitungTotalPotensiDiskonEtalase()` mengiterasi koleksi bertipe `Diskonable[]`.
 *    - `riwayatTransaksi: Transaksi[]` menyimpan histori faktur sepanjang shift.
 * 5. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG07 : Teh Celup Melati Kotak 25s (BarangKonsumsi, DISKON 20%)
 *    - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, LAYAK)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (BarangRumahTangga, TIDAK LAYAK)
 *
 * Standar Penamaan Internasional (TypeScript / Airbnb Style Guide):
 * - Interface / Class : PascalCase (`Diskonable`, `Cetakable`, `StrategiPromo`)
 * - Method / Atribut  : camelCase (`hitungNominalDiskon`, `formatTeksCetak`)
 * - Konstanta         : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `TANGGAL_REFERENSI_MS`)
 *
 * Komparasi Singkat dengan C++ & Java (Baseline Learning):
 * - Di C++, tidak ada kata kunci `interface`; kontrak jamak dimodelkan memakai
 *   pure virtual class dan multiple inheritance (`class Transaksi : public Diskonable, public Cetakable`).
 * - Di TypeScript & Java, `extends` dibatasi tunggal demi menghindari *Diamond Problem*,
 *   sedangkan `implements Diskonable, Cetakable` aman dipakai sekaligus.
 * ============================================================================
 */
// endregion

declare function require(name: string): {
  readFileSync: (fdOrPath: number | string, encoding: string) => string;
  writeFileSync: (path: string, data: string, encoding: string) => void;
};
declare const process: {
  stdout: { write: (text: string) => void };
};

const fs = require("fs");

// region MULAI LOGIKA PROGRAM UTAMA

// ============================================================================
// KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)
// ============================================================================

/**
 * Kontrak entitas yang memiliki kemampuan perhitungan diskon (ISP: terpisah
 * dari kemampuan cetak agar entitas non-diskon tidak dipaksa memilikinya).
 */
interface Diskonable {
  hitungNominalDiskon(): number;
  hitungHargaSetelahDiskon(): number;
  getLabelDiskon(): string;
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkapnya ke konsol secara seragam.
 */
interface Cetakable {
  formatTeksCetak(): string;
  cetakKeKonsol(): void;
}

/**
 * Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo dapat ditukar
 * secara dinamis saat checkout tanpa mengubah logika inti Transaksi.
 */
interface StrategiPromo {
  getNamaPromo(): string;
  getDeskripsiPromo(): string;
  hitungPotonganPromo(daftarItem: ItemBelanja[], totalTagihan: number): number;
}

class PromoNormal implements StrategiPromo {
  public getNamaPromo(): string {
    return "Tanpa Promo";
  }

  public getDeskripsiPromo(): string {
    return "Harga normal setelah diskon kondisi produk";
  }

  public hitungPotonganPromo(_daftarItem: ItemBelanja[], _totalTagihan: number): number {
    return 0;
  }
}

class PromoJumatBerkah implements StrategiPromo {
  public getNamaPromo(): string {
    return "Promo Jumat Berkah";
  }

  public getDeskripsiPromo(): string {
    return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
  }

  public hitungPotonganPromo(daftarItem: ItemBelanja[], totalTagihan: number): number {
    if (!daftarItem || totalTagihan < 30000) {
      return 0;
    }
    let subtotalEligible = 0;
    for (const item of daftarItem) {
      if (!item || !item.getBarang()) {
        continue;
      }
      const kategori = item.getBarang().getKategori().toLowerCase();
      if (kategori === "sembako" || kategori === "minuman") {
        subtotalEligible += item.hitungSubtotal();
      }
    }
    return Math.min(totalTagihan, Math.trunc((subtotalEligible * 10) / 100));
  }
}

class PromoHariRaya implements StrategiPromo {
  public getNamaPromo(): string {
    return "Promo Hari Raya";
  }

  public getDeskripsiPromo(): string {
    return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
  }

  public hitungPotonganPromo(_daftarItem: ItemBelanja[], totalTagihan: number): number {
    if (totalTagihan >= 75000) {
      return Math.min(totalTagihan, 10000);
    }
    return 0;
  }
}

class PromoBundling implements StrategiPromo {
  public getNamaPromo(): string {
    return "Promo Bundling";
  }

  public getDeskripsiPromo(): string {
    return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama";
  }

  public hitungPotonganPromo(daftarItem: ItemBelanja[], totalTagihan: number): number {
    if (!daftarItem || totalTagihan <= 0) {
      return 0;
    }
    // Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
    const qtyPerSku = new Map<string, number>();
    for (const item of daftarItem) {
      if (!item || !item.getBarang()) {
        continue;
      }
      const kode = item.getBarang().getKode().toUpperCase();
      qtyPerSku.set(kode, (qtyPerSku.get(kode) ?? 0) + item.getKuantitas());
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

// ============================================================================
// HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE
// ============================================================================

abstract class Barang implements Diskonable, Cetakable {
  protected kode: string;
  protected nama: string;
  protected kategori: string;
  protected harga: number;
  protected stok: number;

  // Utilitas format ribuan titik ala Indonesia agar konsisten di seluruh bahasa.
  public static formatRupiah(nominal: number): string {
    if (nominal === 0) {
      return "0";
    }
    const negatif = nominal < 0;
    const teksAngka = String(negatif ? -nominal : nominal);
    const hasilTerbalik: string[] = [];
    let penghitungDigit = 0;

    for (let i = teksAngka.length - 1; i >= 0; i--) {
      hasilTerbalik.push(teksAngka[i]);
      penghitungDigit++;
      if (penghitungDigit % 3 === 0 && i > 0) {
        hasilTerbalik.push(".");
      }
    }
    const hasil = hasilTerbalik.reverse().join("");
    return negatif ? "-" + hasil : hasil;
  }

  public constructor(kode: string, nama: string, kategori: string, harga: number, stok: number) {
    this.kode = kode;
    this.nama = nama;
    this.kategori = kategori;
    this.harga = Math.max(0, harga);
    this.stok = Math.max(0, stok);
  }

  public getKode(): string { return this.kode; }
  public getNama(): string { return this.nama; }
  public getKategori(): string { return this.kategori; }
  public getHarga(): number { return this.harga; }
  public getStok(): number { return this.stok; }

  public setStok(stokBaru: number): void {
    if (stokBaru >= 0) {
      this.stok = stokBaru;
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

  // Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass.
  public abstract isLayakJual(): boolean;
  public abstract hitungHargaJual(): number;
  public abstract getLabelStatusJual(): string;
  public abstract getJenisSubclass(): string;
  public abstract getInfoKhusus(): string;

  // Implementasi kontrak interface Diskonable pada induk abstrak Barang.
  public hitungNominalDiskon(): number {
    return Math.max(0, this.harga - this.hitungHargaJual());
  }

  public hitungHargaSetelahDiskon(): number {
    return this.hitungHargaJual();
  }

  public getLabelDiskon(): string {
    return this.getLabelStatusJual();
  }

  // Implementasi kontrak interface Cetakable pada induk abstrak Barang.
  public formatTeksCetak(): string {
    return `[${this.kode}] ${this.nama}`
      + ` | Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())}`
      + ` | Stok: ${this.stok}`
      + ` | Status: ${this.getLabelStatusJual()}`;
  }

  public cetakKeKonsol(): void {
    this.tampilkanDetail();
  }

  public tampilkanBaris(noUrut: number): void {
    console.log(
      `| ${String(noUrut).padStart(2, " ")} | ${this.kode.padEnd(6, " ")} | ${this.nama.padEnd(44, " ")} | `
      + `${this.getJenisSubclass().padEnd(17, " ")} | `
      + `Rp ${Barang.formatRupiah(this.hitungHargaJual()).padStart(9, " ")} | `
      + `${String(this.stok).padStart(4, " ")} | ${this.getLabelStatusJual().padEnd(11, " ")} |`
    );
  }

  public tampilkanDetail(): void {
    console.log(`Kode            : ${this.kode}`);
    console.log(`Nama            : ${this.nama}`);
    console.log(`Kategori        : ${this.kategori}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this.harga)}`
      + ` | Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())}`
      + ` | Stok: ${this.stok}`
    );
  }
}

class BarangKonsumsi extends Barang {
  public static readonly TANGGAL_REFERENSI_MS = Date.UTC(2026, 11, 1);

  private readonly tanggalKadaluarsa: string;

  public constructor(
    kode: string, nama: string, kategori: string,
    harga: number, stok: number, tanggalKadaluarsa: string
  ) {
    super(kode, nama, kategori, harga, stok);
    this.tanggalKadaluarsa = tanggalKadaluarsa;
  }

  public getTanggalKadaluarsa(): string {
    return this.tanggalKadaluarsa;
  }

  public hitungSisaHari(): number {
    const m = /^(\d{2})-(\d{2})-(\d{4})$/.exec(this.tanggalKadaluarsa);
    if (!m) {
      return Number.MAX_SAFE_INTEGER;
    }
    const day = Number(m[1]);
    const month = Number(m[2]);
    const year = Number(m[3]);
    const tglExpMs = Date.UTC(year, month - 1, day);
    const check = new Date(tglExpMs);
    if (
      Number.isNaN(tglExpMs)
      || check.getUTCFullYear() !== year
      || check.getUTCMonth() !== month - 1
      || check.getUTCDate() !== day
    ) {
      return Number.MAX_SAFE_INTEGER;
    }
    return Math.trunc((tglExpMs - BarangKonsumsi.TANGGAL_REFERENSI_MS) / 86400000);
  }

  public isMendekatiKadaluarsa(sisaHariAmbang: number): boolean {
    const sisa = this.hitungSisaHari();
    return sisa >= 0 && sisa <= sisaHariAmbang;
  }

  public override isLayakJual(): boolean {
    return this.stok > 0 && this.hitungSisaHari() >= 0;
  }

  public override hitungHargaJual(): number {
    if (this.isLayakJual() && this.hitungSisaHari() <= 14) {
      return Math.trunc((this.harga * 80) / 100);
    }
    return this.harga;
  }

  public override getLabelStatusJual(): string {
    if (!this.isLayakJual()) {
      return "TIDAK LAYAK";
    }
    if (this.hitungSisaHari() <= 14) {
      return "DISKON 20%";
    }
    return "LAYAK";
  }

  public override getJenisSubclass(): string {
    return "BarangKonsumsi";
  }

  public override getInfoKhusus(): string {
    return `[Info Konsumsi | Exp: ${this.tanggalKadaluarsa}]`;
  }

  public override tampilkanDetail(): void {
    console.log(`[Konsumsi] ${this.kode} - ${this.nama}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this.harga)}`
      + ` | Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())}`
      + ` | Stok: ${this.stok}`
    );
    console.log(
      `Tgl. Kadaluarsa : ${this.tanggalKadaluarsa}`
      + ` | Status Jual: ${this.getLabelStatusJual()}`
      + ` | Diskonable: -Rp ${Barang.formatRupiah(this.hitungNominalDiskon())}`
    );
    if (!this.isLayakJual()) {
      console.log("[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!");
    } else if (this.isMendekatiKadaluarsa(14)) {
      console.log("[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!");
    }
  }
}

class BarangRumahTangga extends Barang {
  private kondisiKemasan: string;

  private static isKondisiValid(kondisi: string): boolean {
    return kondisi === "BAIK"
      || kondisi === "RUSAK_RINGAN"
      || kondisi === "RUSAK_BERAT";
  }

  public constructor(
    kode: string, nama: string, kategori: string,
    harga: number, stok: number, kondisiKemasan: string
  );
  public constructor(
    kode: string, nama: string, kategori: string,
    harga: number, stok: number
  );
  public constructor(
    kode: string, nama: string, kategori: string,
    harga: number, stok: number, kondisiKemasan = "BAIK"
  ) {
    super(kode, nama, kategori, harga, stok);
    this.kondisiKemasan = BarangRumahTangga.isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
  }

  public getKondisiKemasan(): string {
    return this.kondisiKemasan;
  }

  public setKondisiKemasan(kondisi: string): void {
    if (BarangRumahTangga.isKondisiValid(kondisi)) {
      this.kondisiKemasan = kondisi;
    }
  }

  public override isLayakJual(): boolean {
    return this.stok > 0 && this.kondisiKemasan !== "RUSAK_BERAT";
  }

  public override hitungHargaJual(): number {
    if (this.kondisiKemasan === "RUSAK_RINGAN") {
      return Math.trunc((this.harga * 85) / 100);
    }
    return this.harga;
  }

  public override getLabelStatusJual(): string {
    if (!this.isLayakJual()) {
      return "TIDAK LAYAK";
    }
    if (this.kondisiKemasan === "RUSAK_RINGAN") {
      return "DISKON 15%";
    }
    return "LAYAK";
  }

  public override getJenisSubclass(): string {
    return "BarangRumahTangga";
  }

  public override getInfoKhusus(): string {
    return `[Info Rumah Tangga | Kemasan: ${this.kondisiKemasan}]`;
  }

  public override tampilkanDetail(): void {
    console.log(`[Rumah Tangga] ${this.kode} - ${this.nama}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this.harga)}`
      + ` | Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())}`
      + ` | Stok: ${this.stok}`
    );
    console.log(
      `Kondisi Kemasan : ${this.kondisiKemasan}`
      + ` | Status Jual: ${this.getLabelStatusJual()}`
      + ` | Diskonable: -Rp ${Barang.formatRupiah(this.hitungNominalDiskon())}`
    );
    if (this.kondisiKemasan === "RUSAK_RINGAN") {
      console.log("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!");
    } else if (this.kondisiKemasan === "RUSAK_BERAT") {
      console.log("[DITOLAK] Kemasan rusak berat, dilarang dijual!");
    }
  }
}

// ============================================================================
// HIERARKI 2: ABSTRACT PELANGGAN IMPLEMENTS CETAKABLE
// ============================================================================

abstract class Pelanggan implements Cetakable {
  protected idPelanggan: string;
  protected namaPelanggan: string;

  public constructor(idPelanggan: string, namaPelanggan: string) {
    this.idPelanggan = idPelanggan;
    this.namaPelanggan = namaPelanggan;
  }

  public getIdPelanggan(): string { return this.idPelanggan; }
  public getNamaPelanggan(): string { return this.namaPelanggan; }

  public abstract getJenisPelanggan(): string;
  public abstract hitungPoinBaru(totalBelanja: number): number;
  public abstract prosesPoinBelanja(totalBelanja: number): number;
  public abstract tampilkanInfo(): void;

  public getRingkasanStatus(): string {
    return `${this.namaPelanggan} [${this.getJenisPelanggan()}]`;
  }

  // Implementasi interface Cetakable pada Pelanggan.
  public formatTeksCetak(): string {
    return this.getRingkasanStatus();
  }

  public cetakKeKonsol(): void {
    this.tampilkanInfo();
  }
}

class PelangganReguler extends Pelanggan {
  public constructor(idPelanggan: string, namaPelanggan: string) {
    super(idPelanggan, namaPelanggan);
  }

  public override getJenisPelanggan(): string {
    return "Reguler";
  }

  public override hitungPoinBaru(_totalBelanja: number): number {
    return 0;
  }

  public override prosesPoinBelanja(_totalBelanja: number): number {
    return 0;
  }

  public override tampilkanInfo(): void {
    console.log(
      `| ${this.idPelanggan.padEnd(8, " ")} | ${this.namaPelanggan.padEnd(16, " ")} | `
      + `${"Reguler".padEnd(10, " ")} | ${"-".padEnd(14, " ")} | ${"0 poin".padStart(10, " ")} |`
    );
  }
}

class PelangganMember extends Pelanggan {
  public static readonly RUPIAH_PER_POIN = 100;
  public static readonly MIN_REDEEM_POIN = 1000;

  private readonly noMember: string;
  private poin: number;

  public constructor(idPelanggan: string, namaPelanggan: string, noMember: string, poinAwal: number);
  public constructor(idPelanggan: string, namaPelanggan: string, noMember: string);
  public constructor(idPelanggan: string, namaPelanggan: string, noMember: string, poinAwal = 0) {
    super(idPelanggan, namaPelanggan);
    this.noMember = noMember;
    this.poin = Math.max(0, poinAwal);
  }

  public getNoMember(): string { return this.noMember; }
  public getPoin(): number { return this.poin; }

  public redeemPoin(jumlahPoin: number): number {
    if (jumlahPoin <= 0 || jumlahPoin < PelangganMember.MIN_REDEEM_POIN || jumlahPoin > this.poin) {
      return 0;
    }
    this.poin -= jumlahPoin;
    return jumlahPoin;
  }

  public override getJenisPelanggan(): string {
    return "Member";
  }

  public override hitungPoinBaru(totalBelanja: number): number {
    return Math.trunc(Math.max(0, totalBelanja) / PelangganMember.RUPIAH_PER_POIN);
  }

  public override prosesPoinBelanja(totalBelanja: number): number {
    const poinBaru = this.hitungPoinBaru(totalBelanja);
    this.poin += poinBaru;
    return poinBaru;
  }

  public override getRingkasanStatus(): string {
    return `${this.namaPelanggan} [Member: ${this.noMember}`
      + ` | Saldo Poin: ${Barang.formatRupiah(this.poin)} poin]`;
  }

  public override tampilkanInfo(): void {
    console.log(
      `| ${this.idPelanggan.padEnd(8, " ")} | ${this.namaPelanggan.padEnd(16, " ")} | `
      + `${"Member".padEnd(10, " ")} | ${this.noMember.padEnd(14, " ")} | `
      + `${Barang.formatRupiah(this.poin).padStart(5, " ")} poin |`
    );
  }
}

// ============================================================================
// ITEMBELANJA (CETAKABLE) & TRANSAKSI (MULTIPLE INTERFACES: DISKONABLE, CETAKABLE)
// ============================================================================

class ItemBelanja implements Cetakable {
  private readonly barang: Barang;
  private readonly kuantitas: number;

  public constructor(barang: Barang, kuantitas: number) {
    this.barang = barang;
    this.kuantitas = Math.max(1, kuantitas);
  }

  public getBarang(): Barang { return this.barang; }
  public getKuantitas(): number { return this.kuantitas; }

  public hitungSubtotal(): number {
    if (!this.barang) {
      return 0;
    }
    return this.barang.hitungHargaJual() * this.kuantitas;
  }

  public formatTeksCetak(): string {
    if (!this.barang) {
      return "-";
    }
    return `${this.barang.getNama()} x ${this.kuantitas} = Rp ${Barang.formatRupiah(this.hitungSubtotal())}`;
  }

  public cetakKeKonsol(): void {
    console.log(this.formatTeksCetak());
  }

  public tampilkanBarisItem(noUrut: number): void {
    if (!this.barang) {
      return;
    }
    console.log(
      `${noUrut}. ${this.barang.getNama().padEnd(42, " ")} x ${String(this.kuantitas).padStart(3, " ")} `
      + `@ Rp ${Barang.formatRupiah(this.barang.hitungHargaJual()).padStart(7, " ")} `
      + `= Rp ${Barang.formatRupiah(this.hitungSubtotal()).padStart(9, " ")}`
    );
  }
}

class Transaksi implements Diskonable, Cetakable {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM   = "Versi 3d30";
  private static readonly namaMahasiswa   = "Budi Santoso";
  private static readonly npmMahasiswa    = "22081010099";
  private static readonly kelasMahasiswa  = "IF-26-PBO";

  private readonly noTransaksi: string;
  private readonly pelanggan: Pelanggan | null;
  private readonly daftarItem: ItemBelanja[];
  private strategiPromo: StrategiPromo;
  private potonganPromo: number;
  private poinDitukar: number;
  private potonganPoin: number;
  private uangBayar: number;
  private poinDidapat: number;

  public constructor(noTransaksi: string, pelanggan: Pelanggan | null) {
    this.noTransaksi = noTransaksi;
    this.pelanggan = pelanggan;
    this.daftarItem = [];
    this.strategiPromo = new PromoNormal();
    this.potonganPromo = 0;
    this.poinDitukar = 0;
    this.potonganPoin = 0;
    this.uangBayar = 0;
    this.poinDidapat = 0;
  }

  public static cariBarangByKode(kodeBarang: string | null, etalase: Barang[] | null): Barang | null {
    if (!kodeBarang || !etalase) {
      return null;
    }
    const kodeNormal = kodeBarang.trim().toUpperCase();
    for (const b of etalase) {
      if (b && b.getKode().toUpperCase() === kodeNormal) {
        return b;
      }
    }
    return null;
  }

  private buatRingkasanPembayaran(): string[] {
    const baris: string[] = [];
    baris.push(`Total Belanja         : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`);
    if (this.potonganPromo > 0) {
      baris.push(`Promo (${this.strategiPromo.getNamaPromo()}): -Rp ${Barang.formatRupiah(this.potonganPromo)}`);
    } else {
      baris.push(`Promo (${this.strategiPromo.getNamaPromo()}): Rp 0`);
    }
    if (this.poinDitukar > 0) {
      baris.push(`Redeem Poin (${this.poinDitukar} pt) : -Rp ${Barang.formatRupiah(this.potonganPoin)}`);
    }
    baris.push(
      `Total Diskon Faktur   : -Rp ${Barang.formatRupiah(this.hitungNominalDiskon())}`
      + ` [${this.getLabelDiskon()}]`
    );
    baris.push(`Total Tagihan Akhir   : Rp ${Barang.formatRupiah(this.hitungTotalAkhir())}`);
    baris.push(`Uang Dibayar          : Rp ${Barang.formatRupiah(this.uangBayar)}`);
    baris.push(`Uang Kembalian        : Rp ${Barang.formatRupiah(this.hitungKembalian())}`);
    baris.push(`Poin Transaksi Ini    : +${Barang.formatRupiah(this.poinDidapat)} poin`);
    if (this.pelanggan !== null) {
      baris.push(`Status Pelanggan      : ${this.pelanggan.getRingkasanStatus()}`);
    }
    return baris;
  }

  public getNoTransaksi(): string { return this.noTransaksi; }
  public getPelanggan(): Pelanggan | null { return this.pelanggan; }
  public getStrategiPromo(): StrategiPromo { return this.strategiPromo; }
  public getPotonganPromo(): number { return this.potonganPromo; }
  public getPoinDitukar(): number { return this.poinDitukar; }
  public getPotonganPoin(): number { return this.potonganPoin; }
  public getUangBayar(): number { return this.uangBayar; }

  public setUangBayar(nominal: number): void {
    this.uangBayar = nominal >= 0 ? nominal : 0;
  }

  public isKeranjangKosong(): boolean {
    return this.daftarItem.length === 0;
  }

  public hitungQtyDiKeranjang(barang: Barang): number {
    let total = 0;
    for (const item of this.daftarItem) {
      if (item.getBarang() === barang) {
        total += item.getKuantitas();
      }
    }
    return total;
  }

  public tambahItem(barang: Barang, kuantitas: number): boolean;
  public tambahItem(barang: Barang): boolean;
  public tambahItem(kodeBarang: string, kuantitas: number, etalase: Barang[]): boolean;
  public tambahItem(arg1: Barang | string, arg2?: number, arg3?: Barang[]): boolean {
    if (typeof arg1 === "string") {
      const target = Transaksi.cariBarangByKode(arg1, arg3 ?? null);
      if (!target) {
        return false;
      }
      return this.tambahItem(target, arg2 ?? 1);
    }
    const barang = arg1;
    const kuantitas = arg2 ?? 1;
    if (!barang || kuantitas <= 0 || !barang.isLayakJual()) {
      return false;
    }
    const totalQtyBarangIni = kuantitas + this.hitungQtyDiKeranjang(barang);
    if (!barang.isStokCukup(totalQtyBarangIni)) {
      return false;
    }
    this.daftarItem.push(new ItemBelanja(barang, kuantitas));
    return true;
  }

  public hitungTotalTagihan(): number {
    let total = 0;
    for (const item of this.daftarItem) {
      total += item.hitungSubtotal();
    }
    return total;
  }

  public terapkanStrategiPromo(strategi: StrategiPromo | null): number {
    this.strategiPromo = strategi ?? new PromoNormal();
    const totalTagihan = this.hitungTotalTagihan();
    const potongan = this.strategiPromo.hitungPotonganPromo(this.daftarItem, totalTagihan);
    this.potonganPromo = Math.max(0, Math.min(totalTagihan, potongan));
    return this.potonganPromo;
  }

  public hitungTotalSetelahPromo(): number {
    return Math.max(0, this.hitungTotalTagihan() - this.potonganPromo);
  }

  public terapkanRedeemPoin(jumlahPoin: number): number {
    if (!(this.pelanggan instanceof PelangganMember)) {
      return 0;
    }
    if (jumlahPoin <= 0 || jumlahPoin > this.hitungTotalAkhir()) {
      return 0;
    }
    const potongan = this.pelanggan.redeemPoin(jumlahPoin);
    if (potongan > 0) {
      this.poinDitukar += jumlahPoin;
      this.potonganPoin += potongan;
    }
    return potongan;
  }

  public hitungTotalAkhir(): number {
    return Math.max(0, this.hitungTotalSetelahPromo() - this.potonganPoin);
  }

  // Implementasi kontrak Multiple Interface 1: Diskonable.
  public hitungNominalDiskon(): number {
    return this.potonganPromo + this.potonganPoin;
  }

  public hitungHargaSetelahDiskon(): number {
    return this.hitungTotalAkhir();
  }

  public getLabelDiskon(): string {
    if (this.hitungNominalDiskon() === 0) {
      return "NORMAL";
    }
    if (this.potonganPromo > 0 && this.potonganPoin > 0) {
      return `${this.strategiPromo.getNamaPromo()} + Redeem ${this.poinDitukar} poin`;
    }
    if (this.potonganPromo > 0) {
      return this.strategiPromo.getNamaPromo();
    }
    return `Redeem ${this.poinDitukar} poin`;
  }

  // Implementasi kontrak Multiple Interface 2: Cetakable.
  public formatTeksCetak(): string {
    const namaPlg = this.pelanggan !== null ? this.pelanggan.getNamaPelanggan() : "-";
    return `[${this.noTransaksi}] ${namaPlg}`
      + ` | Akhir: Rp ${Barang.formatRupiah(this.hitungTotalAkhir())}`
      + ` | Diskon: Rp ${Barang.formatRupiah(this.hitungNominalDiskon())}`
      + ` (${this.getLabelDiskon()})`;
  }

  public cetakKeKonsol(): void {
    this.cetakStruk();
  }

  public isPembayaranCukup(): boolean {
    return this.daftarItem.length > 0 && this.uangBayar >= this.hitungTotalAkhir();
  }

  public hitungKembalian(): number {
    const totalAkhir = this.hitungTotalAkhir();
    return this.uangBayar >= totalAkhir ? this.uangBayar - totalAkhir : 0;
  }

  public prosesPelunasan(): void {
    if (!this.isPembayaranCukup()) {
      return;
    }
    for (const item of this.daftarItem) {
      if (item.getBarang()) {
        item.getBarang().kurangiStok(item.getKuantitas());
      }
    }
    if (this.pelanggan !== null) {
      this.poinDidapat = this.pelanggan.prosesPoinBelanja(this.hitungTotalAkhir());
    }
  }

  public cetakRingkasanKeranjang(): void {
    console.log("\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):");
    console.log("-".repeat(82));
    for (let i = 0; i < this.daftarItem.length; i++) {
      this.daftarItem[i].tampilkanBarisItem(i + 1);
    }
    console.log("-".repeat(82));
    console.log(`TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`);
  }

  public cetakStruk(): void {
    console.log();
    console.log("=".repeat(82));
    console.log("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
    console.log("=".repeat(82));
    console.log(`No. Transaksi         : ${this.noTransaksi}`);
    console.log("Waktu Transaksi       : 01/12/2026 11:00 WIB");
    if (this.pelanggan !== null) {
      console.log(`Pelanggan             : ${this.pelanggan.getNamaPelanggan()} (${this.pelanggan.getJenisPelanggan()})`);
    }
    console.log("-".repeat(82));
    for (let i = 0; i < this.daftarItem.length; i++) {
      const item = this.daftarItem[i];
      item.tampilkanBarisItem(i + 1);
      if (item.getBarang()) {
        console.log(`   ${item.getBarang().getInfoKhusus()}`);
      }
    }
    console.log("-".repeat(82));
    for (const baris of this.buatRingkasanPembayaran()) {
      console.log(baris);
    }
    console.log("=".repeat(82));
  }

  public eksporNotaBerkas(namaBerkas: string): void {
    const out: string[] = [
      "==================================================================================",
      "                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
      "       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
      "==================================================================================",
      `No. Transaksi         : ${this.noTransaksi}`,
      "Waktu Transaksi       : 01/12/2026 11:00 WIB",
      `Kasir / Engine        : PBO ${Transaksi.VERSI_PROGRAM} (Multiple Interfaces: Diskonable & Cetakable)`,
      `Identitas             : ${Transaksi.NAMA_PENGEMBANG} | ${Transaksi.namaMahasiswa} (${Transaksi.npmMahasiswa} / ${Transaksi.kelasMahasiswa})`,
      "----------------------------------------------------------------------------------",
      `${"Nama Barang".padEnd(44, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`,
      "----------------------------------------------------------------------------------",
    ];
    for (const item of this.daftarItem) {
      const b = item.getBarang();
      if (!b) {
        continue;
      }
      out.push(
        `${b.getNama().padEnd(44, " ")}| ${String(item.getKuantitas()).padStart(3, " ")} `
        + `| Rp ${Barang.formatRupiah(b.hitungHargaJual()).padStart(9, " ")} `
        + `| Rp ${Barang.formatRupiah(item.hitungSubtotal()).padStart(10, " ")}`
      );
      out.push(`   ${b.getInfoKhusus()}`);
    }
    out.push("----------------------------------------------------------------------------------");
    for (const baris of this.buatRingkasanPembayaran()) {
      out.push(baris);
    }
    out.push("==================================================================================");
    out.push("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
    out.push("                      Terima Kasih Atas Kunjungan Anda!");
    try {
      fs.writeFileSync(namaBerkas, out.join("\n") + "\n", "utf8");
      console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkas}'`);
    } catch {
      console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}'.`);
    }
  }
}

// ============================================================================
// KASIR CONTROLLER (POLIMORFISME INTERFACE: CETAKABLE, DISKONABLE, STRATEGIPROMO)
// ============================================================================

class Kasir {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM   = "Versi 3d30";
  private static readonly namaMahasiswa   = "Budi Santoso";
  private static readonly npmMahasiswa    = "22081010099";
  private static readonly kelasMahasiswa  = "IF-26-PBO";

  private static readonly INPUT_VALID   = 1;
  private static readonly INPUT_INVALID = 0;
  private static readonly INPUT_EOF     = -1;

  private readonly prefixTransaksi: string;
  private etalase: Barang[] = [];
  private daftarPelanggan: Pelanggan[] = [];
  private daftarPromo: StrategiPromo[] = [];
  private riwayatTransaksi: Transaksi[] = [];
  private totalPelangganTerlayani = 0;
  private totalOmsetShift = 0;
  private readonly tokenMasukan: string[];
  private indeksToken = 0;

  public constructor(prefixTransaksi: string) {
    this.prefixTransaksi = prefixTransaksi;
    const raw = fs.readFileSync(0, "utf8");
    this.tokenMasukan = raw.trim().length > 0 ? raw.trim().split(/\s+/) : [];
    this.inisialisasiKatalog();
    this.inisialisasiPelanggan();
    this.inisialisasiPromo();
  }

  // 4 produk baseline Versi 3d30: Diskon 20%, Layak (Rumah Tangga), Layak (Konsumsi), & Rusak Berat.
  private inisialisasiKatalog(): void {
    this.etalase = [
      new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "08-12-2026"),
      new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK"),
      new BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "15-08-2027"),
      new BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25, "RUSAK_BERAT"),
    ];
  }

  private inisialisasiPelanggan(): void {
    this.daftarPelanggan = [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
      new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
    ];
  }

  private inisialisasiPromo(): void {
    this.daftarPromo = [
      new PromoNormal(),
      new PromoJumatBerkah(),
      new PromoHariRaya(),
      new PromoBundling(),
    ];
  }

  // Polymorphic Helper Method: menerima objek apa pun yang mengimplementasikan Cetakable.
  public cetakDokumenCetakable(objekCetak: Cetakable | null): void {
    if (objekCetak !== null) {
      objekCetak.cetakKeKonsol();
    }
  }

  // Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit.
  public hitungTotalPotensiDiskonEtalase(): number {
    let totalPotensi = 0;
    const koleksiDiskon: Diskonable[] = this.etalase;
    for (const itemDiskon of koleksiDiskon) {
      if (itemDiskon) {
        totalPotensi += itemDiskon.hitungNominalDiskon();
      }
    }
    return totalPotensi;
  }

  private buatNomorTransaksi(urutan: number): string {
    return `${this.prefixTransaksi}${String(urutan).padStart(3, "0")}`;
  }

  private bacaBilanganBulat(): { status: number; nilai: number } {
    if (this.indeksToken >= this.tokenMasukan.length) {
      return { status: Kasir.INPUT_EOF, nilai: 0 };
    }
    const teks = this.tokenMasukan[this.indeksToken++];
    if (!/^[+-]?\d+$/.test(teks)) {
      return { status: Kasir.INPUT_INVALID, nilai: 0 };
    }
    return { status: Kasir.INPUT_VALID, nilai: Number(teks) };
  }

  private bacaTokenTeks(): string | null {
    if (this.indeksToken >= this.tokenMasukan.length) {
      return null;
    }
    return this.tokenMasukan[this.indeksToken++].trim();
  }

  private konfirmasiLanjutSesi(): boolean {
    process.stdout.write("\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ");
    const res = this.bacaBilanganBulat();
    return res.status === Kasir.INPUT_VALID && res.nilai === 1;
  }

  private cetakGarisPemisah(karakter: string, panjang: number): void {
    console.log(karakter.repeat(panjang));
  }

  public tampilkanHeaderProgram(): void {
    this.cetakGarisPemisah("=", 82);
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3d30)");
    console.log("      PBO ENGINE: MULTIPLE INTERFACES (IMPLEMENTS DISKONABLE, CETAKABLE)");
    console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    this.cetakGarisPemisah("=", 82);
    console.log(`Identitas Pengembang : ${Kasir.NAMA_PENGEMBANG}`);
    this.cetakGarisPemisah("-", 82);
    console.log("Identitas Mahasiswa  :");
    console.log(`Nama          : ${Kasir.namaMahasiswa}`);
    console.log(`NPM           : ${Kasir.npmMahasiswa}`);
    console.log(`Kelas         : ${Kasir.kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.VERSI_PROGRAM}`);
    this.cetakGarisPemisah("-", 82);
  }

  public tampilkanFooterProgram(): void {
    this.cetakGarisPemisah("=", 82);
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3d30 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${Kasir.NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${Kasir.namaMahasiswa} | NPM: ${Kasir.npmMahasiswa} | Kelas: ${Kasir.kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.VERSI_PROGRAM}`);
    this.cetakGarisPemisah("=", 82);
  }

  public tampilkanDetailKatalog(): void {
    console.log("\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:");
    this.cetakGarisPemisah("-", 82);
    for (const b of this.etalase) {
      this.cetakDokumenCetakable(b);
      console.log(`Ringkasan Cetak : ${b.formatTeksCetak()}`);
      this.cetakGarisPemisah("-", 82);
    }
    console.log(
      `[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp ${Barang.formatRupiah(this.hitungTotalPotensiDiskonEtalase())}`
    );
  }

  public tampilkanDaftarPelanggan(): void {
    console.log("\nDAFTAR PELANGGAN TERDAFTAR:");
    this.cetakGarisPemisah("-", 69);
    console.log("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
    this.cetakGarisPemisah("-", 69);
    for (let i = 0; i < this.daftarPelanggan.length; i++) {
      process.stdout.write(`| ${String(i + 1).padStart(2, " ")} `);
      this.cetakDokumenCetakable(this.daftarPelanggan[i]);
    }
    this.cetakGarisPemisah("-", 69);
  }

  public tampilkanTabelEtalase(): void {
    console.log("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
    this.cetakGarisPemisah("-", 118);
    console.log("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |");
    this.cetakGarisPemisah("-", 118);
    for (let i = 0; i < this.etalase.length; i++) {
      this.etalase[i].tampilkanBaris(i + 1);
    }
    this.cetakGarisPemisah("-", 118);
  }

  private pilihPelanggan(): Pelanggan | null {
    while (true) {
      this.tampilkanDaftarPelanggan();
      process.stdout.write(`Pilih Nomor Pelanggan (1-${this.daftarPelanggan.length}): `);
      const res = this.bacaBilanganBulat();
      if (res.status === Kasir.INPUT_EOF) {
        return null;
      }
      if (res.status === Kasir.INPUT_INVALID || res.nilai < 1 || res.nilai > this.daftarPelanggan.length) {
        console.log(`[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-${this.daftarPelanggan.length}.`);
        continue;
      }
      return this.daftarPelanggan[res.nilai - 1];
    }
  }

  private tambahKeTransaksiDenganGuard(trx: Transaksi, target: Barang, qty: number, prefixOk: string): boolean {
    if (!target.isLayakJual()) {
      console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
      return false;
    }
    if (!trx.tambahItem(target, qty)) {
      console.log(`[GALAT] Stok tidak mencukupi! Sisa stok [${target.getNama()}] adalah ${target.getStok()}.`);
      return false;
    }
    console.log(
      `[OK] ${prefixOk}${qty} unit [${target.getNama()}]`
      + ` @ Rp ${Barang.formatRupiah(target.hitungHargaJual())}`
      + " berhasil dimasukkan ke keranjang belanja."
    );
    return true;
  }

  private tanganiModeCepatSatuUnit(trx: Transaksi): boolean {
    process.stdout.write(`Pilih Nomor Barang Cepat 1 Unit (1-${this.etalase.length}): `);
    const res = this.bacaBilanganBulat();
    if (res.status === Kasir.INPUT_EOF) {
      return false;
    }
    if (res.status === Kasir.INPUT_INVALID || res.nilai < 1 || res.nilai > this.etalase.length) {
      console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.etalase.length}.`);
      return true;
    }
    const target = this.etalase[res.nilai - 1];
    this.tambahKeTransaksiDenganGuard(trx, target, 1, "(Cepat 1 Unit) ");
    return true;
  }

  private tanganiModeScanSku(trx: Transaksi): boolean {
    process.stdout.write("Masukkan Kode SKU Barang (misal BRG07): ");
    const kodeSku = this.bacaTokenTeks();
    if (kodeSku === null) {
      return false;
    }
    const target = Transaksi.cariBarangByKode(kodeSku, this.etalase);
    if (target === null) {
      console.log(`[GALAT] Kode barang '${kodeSku}' tidak ditemukan di etalase!`);
      return true;
    }
    if (!target.isLayakJual()) {
      console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
      return true;
    }
    process.stdout.write("Masukkan Kuantitas Beli: ");
    const resQty = this.bacaBilanganBulat();
    if (resQty.status === Kasir.INPUT_EOF) {
      return false;
    }
    if (resQty.status === Kasir.INPUT_INVALID || resQty.nilai <= 0) {
      console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
      return true;
    }
    this.tambahKeTransaksiDenganGuard(trx, target, resQty.nilai, `(Scan SKU ${target.getKode()}) `);
    return true;
  }

  private tanganiPemilihanStrategiPromo(trx: Transaksi): boolean {
    while (true) {
      console.log();
      this.cetakGarisPemisah("-", 82);
      console.log("PILIH STRATEGI PROMO TRANSAKSI:");
      for (let i = 0; i < this.daftarPromo.length; i++) {
        const p = this.daftarPromo[i];
        console.log(`  ${i + 1}. ${p.getNamaPromo().padEnd(19, " ")} - ${p.getDeskripsiPromo()}`);
      }
      process.stdout.write(`Pilih Strategi Promo (1-${this.daftarPromo.length}): `);
      const resPromo = this.bacaBilanganBulat();
      if (resPromo.status === Kasir.INPUT_EOF) {
        return false;
      }
      if (resPromo.status === Kasir.INPUT_INVALID || resPromo.nilai < 1 || resPromo.nilai > this.daftarPromo.length) {
        console.log(`[GALAT] Pilihan promo tidak valid! Masukkan angka 1-${this.daftarPromo.length}.`);
        continue;
      }
      const dipilih = this.daftarPromo[resPromo.nilai - 1];
      const potongan = trx.terapkanStrategiPromo(dipilih);
      console.log(
        `[PROMO] ${dipilih.getNamaPromo()} diterapkan: -Rp ${Barang.formatRupiah(potongan)}.`
        + ` Total setelah promo: Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}`
      );
      return true;
    }
  }

  private tanganiRedeemPoinMember(trx: Transaksi, pelangganDipilih: Pelanggan): boolean {
    if (!(pelangganDipilih instanceof PelangganMember)) {
      return true;
    }
    if (pelangganDipilih.getPoin() < PelangganMember.MIN_REDEEM_POIN || trx.hitungTotalSetelahPromo() <= 0) {
      return true;
    }
    while (true) {
      process.stdout.write(
        `\n[REDEEM POIN] Saldo Anda ${Barang.formatRupiah(pelangganDipilih.getPoin())} poin`
        + ` (min ${Barang.formatRupiah(PelangganMember.MIN_REDEEM_POIN)} poin, 1 poin = Rp 1).`
        + " Masukkan poin ditukar (0 = lewati): "
      );
      const resRedeem = this.bacaBilanganBulat();
      if (resRedeem.status === Kasir.INPUT_EOF) {
        return false;
      }
      if (resRedeem.status === Kasir.INPUT_INVALID) {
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
        `[OK] Berhasil menukar ${Barang.formatRupiah(jmlPoin)} poin`
        + ` (-Rp ${Barang.formatRupiah(potongan)}).`
        + ` Total tagihan akhir: Rp ${Barang.formatRupiah(trx.hitungTotalAkhir())}`
      );
      return true;
    }
  }

  public prosesSatuPelanggan(noUrutTransaksi: number): number {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
    const pelangganDipilih = this.pilihPelanggan();
    if (pelangganDipilih === null) {
      return 0;
    }
    console.log(`[INFO] Melayani: ${pelangganDipilih.formatTeksCetak()}`);

    const trx = new Transaksi(this.buatNomorTransaksi(noUrutTransaksi), pelangganDipilih);

    while (true) {
      this.tampilkanTabelEtalase();
      process.stdout.write(
        `Pilih Nomor Barang (1-${this.etalase.length}), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: `
      );
      const resPilihan = this.bacaBilanganBulat();
      if (resPilihan.status === Kasir.INPUT_EOF) {
        return 0;
      }
      if (resPilihan.status === Kasir.INPUT_INVALID) {
        console.log("[GALAT] Pilihan tidak valid! Masukkan angka bulat.");
        continue;
      }
      const pilihan = resPilihan.nilai;

      if (pilihan === 0) {
        if (trx.isKeranjangKosong()) {
          console.log("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.");
          continue;
        }
        break;
      }

      if (pilihan === 9) {
        if (!this.tanganiModeCepatSatuUnit(trx)) {
          return 0;
        }
        continue;
      }

      if (pilihan === 8) {
        if (!this.tanganiModeScanSku(trx)) {
          return 0;
        }
        continue;
      }

      if (pilihan < 1 || pilihan > this.etalase.length) {
        console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.etalase.length}.`);
        continue;
      }

      const target = this.etalase[pilihan - 1];
      if (!target.isLayakJual()) {
        console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
        continue;
      }

      process.stdout.write(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
      const resQty = this.bacaBilanganBulat();
      if (resQty.status === Kasir.INPUT_EOF) {
        return 0;
      }
      if (resQty.status === Kasir.INPUT_INVALID || resQty.nilai <= 0) {
        console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
        continue;
      }
      this.tambahKeTransaksiDenganGuard(trx, target, resQty.nilai, "");
    }

    trx.cetakRingkasanKeranjang();

    if (!this.tanganiPemilihanStrategiPromo(trx)) {
      return 0;
    }

    if (!this.tanganiRedeemPoinMember(trx, pelangganDipilih)) {
      return 0;
    }

    while (true) {
      process.stdout.write("\nMasukkan Uang Tunai Pembayaran (Rp): ");
      const resBayar = this.bacaBilanganBulat();
      if (resBayar.status === Kasir.INPUT_EOF) {
        return 0;
      }
      if (resBayar.status === Kasir.INPUT_INVALID) {
        console.log("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.");
        continue;
      }
      const bayar = resBayar.nilai;

      if (bayar < 0) {
        console.log("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.");
        continue;
      }

      trx.setUangBayar(bayar);
      if (trx.isPembayaranCukup()) {
        break;
      }

      const kekurangan = trx.hitungTotalAkhir() - trx.getUangBayar();
      console.log(
        `[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`
      );
    }

    trx.prosesPelunasan();
    this.riwayatTransaksi.push(trx);
    this.cetakDokumenCetakable(trx);
    trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);

    return trx.hitungTotalAkhir();
  }

  public tampilkanRekapitulasiShift(): void {
    console.log();
    this.cetakGarisPemisah("=", 82);
    console.log("   LAPORAN REKAPITULASI SHIFT KASIR, AUDIT DISKONABLE & CETAKABLE");
    this.cetakGarisPemisah("=", 82);
    console.log(`Total Pelanggan Terlayani : ${this.totalPelangganTerlayani} Orang`);
    console.log(`Total Omset Penjualan     : Rp ${Barang.formatRupiah(this.totalOmsetShift)}`);

    console.log("\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):");
    let totalDiskonShift = 0;
    for (const t of this.riwayatTransaksi) {
      console.log(` - ${t.formatTeksCetak()}`);
      totalDiskonShift += t.hitungNominalDiskon();
    }
    console.log(`Total Diskon Transaksi Shift   : Rp ${Barang.formatRupiah(totalDiskonShift)}`);
    console.log(
      `Potensi Diskon Unit Etalase    : Rp ${Barang.formatRupiah(this.hitungTotalPotensiDiskonEtalase())}`
    );

    console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
    this.cetakGarisPemisah("-", 95);
    console.log("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |");
    this.cetakGarisPemisah("-", 95);
    for (let i = 0; i < this.etalase.length; i++) {
      const b = this.etalase[i];
      console.log(
        `| ${String(i + 1).padStart(2, " ")} | ${b.getKode().padEnd(6, " ")} | ${b.getNama().padEnd(44, " ")} | `
        + `${b.getKategori().padEnd(18, " ")} | ${String(b.getStok()).padStart(9, " ")} |`
      );
    }
    this.cetakGarisPemisah("-", 95);
    this.tampilkanDaftarPelanggan();
  }

  public jalankanShift(): void {
    this.tampilkanHeaderProgram();
    this.tampilkanDetailKatalog();
    do {
      this.totalPelangganTerlayani++;
      this.totalOmsetShift += this.prosesSatuPelanggan(this.totalPelangganTerlayani);
    } while (this.konfirmasiLanjutSesi());
    this.tampilkanRekapitulasiShift();
    this.tampilkanFooterProgram();
  }
}

function main(): void {
  const kasir = new Kasir("TRX261201-");
  kasir.jalankanShift();
}

main();
// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3d30 TYPESCRIPT
 * ============================================================================
 * 1. Mengapa `extends` Tunggal, tetapi `implements` Boleh Jamak:
 *    - Pewarisan class (`extends`) mewariskan state dan implementasi konkret,
 *      sehingga pewarisan ganda berisiko memicu ambiguitas (*Diamond Problem*).
 *    - Interface (`Diskonable`, `Cetakable`) hanya menetapkan kontrak perilaku,
 *      sehingga sebuah class bebas mengimplementasikan banyak kontrak sekaligus
 *      (`class Transaksi implements Diskonable, Cetakable`).
 *
 * 2. Interface Segregation Principle (ISP):
 *    - `Pelanggan` dan `ItemBelanja` tidak memiliki potongan harga produk, maka
 *      keduanya cukup mengimplementasikan `Cetakable` tanpa dipaksa mengisi
 *      method milik `Diskonable`.
 *    - Sebaliknya, `Barang` dan `Transaksi` membutuhkan kedua kemampuan
 *      tersebut, sehingga keduanya mengimplementasikan `Diskonable, Cetakable`.
 *
 * 3. Polimorfisme Lintas Hierarki via Parameter Interface:
 *    - Method `Kasir.cetakDokumenCetakable(objekCetak: Cetakable)` mampu
 *      memproses `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi`
 *      walaupun keempatnya tidak berbagi superclass yang sama.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa mengimplementasikan salah satu method kontrak `Diskonable` atau
 *      `Cetakable` -> compiler TypeScript memicu error TS2420.
 *    - Menyamakan total diskon `Transaksi` hanya dengan `potonganPromo`, padahal
 *      `hitungNominalDiskon()` pada faktur harus menjumlahkan `potonganPromo + potonganPoin`.
 * ============================================================================
 */
// endregion
