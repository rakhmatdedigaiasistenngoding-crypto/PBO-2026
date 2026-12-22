// region HEADER & EDUKASI VERSI 3d20
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d20 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3d20.ts
 * Versi Program : Versi 3d20 (Interface & Strategy Pattern: StrategiPromo)
 *
 * Deskripsi & Evolusi dari Versi 3d10 ke Versi 3d20:
 * Melanjutkan fondasi `abstract class Barang` dan `abstract class Pelanggan`
 * dari Versi 3d10, Versi 3d20 memperkenalkan `interface` dan *Strategy Pattern*:
 * 1. Kontrak `interface StrategiPromo`:
 *    - Mendefinisikan kontrak perilaku murni tanpa state atribut:
 *      `getNamaPromo()`, `getDeskripsiPromo()`, dan
 *      `hitungPotonganPromo(daftarItem, totalTagihan)`.
 * 2. Empat Implementasi Strategi Konkret (`implements StrategiPromo`):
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
 * - Seperti Java, TypeScript memakai `interface StrategiPromo` dan kata kunci
 *   `implements` pada kelas konkret. Bedanya, `interface` TypeScript hanya
 *   ada pada saat kompilasi (structural typing), sedangkan di Java tetap ada
 *   di bytecode runtime.
 * - Di C++, kontrak interface murni ditulis sebagai *pure virtual class*
 *   (`class StrategiPromo { public: virtual ... = 0; };`) dan diwarisi dengan
 *   `: public StrategiPromo`.
 *
 * Standar Penamaan Internasional (TypeScript / Airbnb Style Guide):
 * - Interface      : PascalCase menggambarkan kontrak perilaku (`StrategiPromo`)
 * - Class/Abstract : PascalCase kata benda (`PromoNormal`, `PromoJumatBerkah`)
 * - Method/Atribut : camelCase (`terapkanStrategiPromo`, `hitungTotalSetelahPromo`)
 * - Konstanta      : UPPER_SNAKE_CASE (`MIN_BELANJA_JUMAT`, `POTONGAN_PER_PAKET`)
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

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

// region KONTRAK INTERFACE & IMPLEMENTASI STRATEGY PATTERN (STRATEGIPROMO)

// Di TypeScript & Java, `interface` adalah kontrak perilaku murni tanpa
// implementasi method (padanan pure virtual class di C++).
interface StrategiPromo {
  getNamaPromo(): string;
  getDeskripsiPromo(): string;
  hitungPotonganPromo(daftarItem: ItemBelanja[], totalTagihan: number): number;
}

// Kata kunci `implements` memaksa class menyediakan seluruh method kontrak interface.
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
  public static readonly MIN_BELANJA_JUMAT = 30000;
  public static readonly PERSEN_DISKON = 10;

  public getNamaPromo(): string {
    return "Promo Jumat Berkah";
  }

  public getDeskripsiPromo(): string {
    return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)";
  }

  public hitungPotonganPromo(daftarItem: ItemBelanja[], totalTagihan: number): number {
    if (!daftarItem || totalTagihan < PromoJumatBerkah.MIN_BELANJA_JUMAT) {
      return 0;
    }
    let subtotalEligible = 0;
    for (const item of daftarItem) {
      const barang = item.getBarang();
      if (!barang) {
        continue;
      }
      // Di TypeScript, operator `===` membandingkan isi string secara nilai (value),
      // berbeda dengan `==` pada String Java yang membandingkan referensi objek.
      const kategori = barang.getKategori().toLowerCase();
      if (kategori === "sembako" || kategori === "minuman") {
        subtotalEligible += item.hitungSubtotal();
      }
    }
    const potongan = Math.trunc((subtotalEligible * PromoJumatBerkah.PERSEN_DISKON) / 100);
    return Math.min(totalTagihan, Math.max(0, potongan));
  }
}

class PromoHariRaya implements StrategiPromo {
  public static readonly MIN_BELANJA_HARI_RAYA = 75000;
  public static readonly POTONGAN_TETAP = 10000;

  public getNamaPromo(): string {
    return "Promo Hari Raya";
  }

  public getDeskripsiPromo(): string {
    return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)";
  }

  public hitungPotonganPromo(_daftarItem: ItemBelanja[], totalTagihan: number): number {
    if (totalTagihan < PromoHariRaya.MIN_BELANJA_HARI_RAYA) {
      return 0;
    }
    return Math.min(totalTagihan, PromoHariRaya.POTONGAN_TETAP);
  }
}

class PromoBundling implements StrategiPromo {
  public static readonly KELIPATAN_UNIT = 3;
  public static readonly POTONGAN_PER_PAKET = 2500;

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
    const qtyPerSku: Record<string, number> = {};
    for (const item of daftarItem) {
      const barang = item.getBarang();
      if (!barang) {
        continue;
      }
      const kode = barang.getKode().toUpperCase();
      qtyPerSku[kode] = (qtyPerSku[kode] ?? 0) + item.getKuantitas();
    }
    let totalPotongan = 0;
    for (const kode of Object.keys(qtyPerSku)) {
      const qty = qtyPerSku[kode];
      if (qty >= PromoBundling.KELIPATAN_UNIT) {
        totalPotongan += Math.trunc(qty / PromoBundling.KELIPATAN_UNIT) * PromoBundling.POTONGAN_PER_PAKET;
      }
    }
    return Math.min(totalTagihan, Math.max(0, totalPotongan));
  }
}

// endregion

// region HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA

// Dipertahankan dari Versi 3d10: `abstract class` mencegah `new Barang(...)` langsung.
abstract class Barang {
  protected kode: string;
  protected nama: string;
  protected kategori: string;
  protected harga: number;
  protected stok: number;

  public static formatRupiah(nominal: number): string {
    if (nominal === 0) return "0";
    const negatif = nominal < 0;
    const teksAngka = String(negatif ? -nominal : nominal);
    const hasilTerbalik: string[] = [];
    let penghitung = 0;
    for (let i = teksAngka.length - 1; i >= 0; i--) {
      hasilTerbalik.push(teksAngka[i]);
      penghitung++;
      if (penghitung % 3 === 0 && i > 0) hasilTerbalik.push(".");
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
    if (stokBaru >= 0) this.stok = stokBaru;
  }

  public isStokCukup(kuantitas: number): boolean { return kuantitas > 0 && kuantitas <= this.stok; }
  public kurangiStok(kuantitas: number): void { if (this.isStokCukup(kuantitas)) this.stok -= kuantitas; }

  // Kontrak abstract method wajib diimplementasikan oleh setiap subclass konkret.
  public abstract isLayakJual(): boolean;
  public abstract hitungHargaJual(): number;
  public abstract getLabelStatusJual(): string;
  public abstract getJenisSubclass(): string;
  public abstract getInfoKhusus(): string;

  public tampilkanBaris(noUrut: number): void {
    console.log(
      `| ${String(noUrut).padStart(2, " ")} | ${this.kode.padEnd(6, " ")} | ${this.nama.padEnd(44, " ")} | ` +
      `${this.getJenisSubclass().padEnd(17, " ")} | ` +
      `Rp ${Barang.formatRupiah(this.hitungHargaJual()).padStart(9, " ")} | ` +
      `${String(this.stok).padStart(4, " ")} | ${this.getLabelStatusJual().padEnd(11, " ")} |`
    );
  }

  public tampilkanDetail(): void {
    console.log(`Kode            : ${this.kode}`);
    console.log(`Nama            : ${this.nama}`);
    console.log(`Kategori        : ${this.kategori}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this.harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this.stok}`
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

  public getTanggalKadaluarsa(): string { return this.tanggalKadaluarsa; }

  public hitungSisaHari(): number {
    const m = /^(\d{2})-(\d{2})-(\d{4})$/.exec(this.tanggalKadaluarsa);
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
    if (!this.isLayakJual()) return "TIDAK LAYAK";
    if (this.hitungSisaHari() <= 14) return "DISKON 20%";
    return "LAYAK";
  }

  public override getJenisSubclass(): string { return "BarangKonsumsi"; }

  public override getInfoKhusus(): string {
    return `[Info Konsumsi | Exp: ${this.tanggalKadaluarsa}]`;
  }

  public override tampilkanDetail(): void {
    console.log(`[Konsumsi] ${this.kode} - ${this.nama}`);
    console.log(`Kategori        : ${this.kategori}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this.harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this.stok}`
    );
    console.log(`Tgl. Kadaluarsa : ${this.tanggalKadaluarsa} | Status Jual: ${this.getLabelStatusJual()}`);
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
    return kondisi === "BAIK" || kondisi === "RUSAK_RINGAN" || kondisi === "RUSAK_BERAT";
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

  public getKondisiKemasan(): string { return this.kondisiKemasan; }

  public setKondisiKemasan(kondisi: string): void {
    if (BarangRumahTangga.isKondisiValid(kondisi)) this.kondisiKemasan = kondisi;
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
    if (!this.isLayakJual()) return "TIDAK LAYAK";
    if (this.kondisiKemasan === "RUSAK_RINGAN") return "DISKON 15%";
    return "LAYAK";
  }

  public override getJenisSubclass(): string { return "BarangRumahTangga"; }

  public override getInfoKhusus(): string {
    return `[Info Rumah Tangga | Kemasan: ${this.kondisiKemasan}]`;
  }

  public override tampilkanDetail(): void {
    console.log(`[Rumah Tangga] ${this.kode} - ${this.nama}`);
    console.log(`Kategori        : ${this.kategori}`);
    console.log(
      `Harga Normal    : Rp ${Barang.formatRupiah(this.harga)} ` +
      `| Harga Jual: Rp ${Barang.formatRupiah(this.hitungHargaJual())} ` +
      `| Stok: ${this.stok}`
    );
    console.log(`Kondisi Kemasan : ${this.kondisiKemasan} | Status Jual: ${this.getLabelStatusJual()}`);
    if (this.kondisiKemasan === "RUSAK_RINGAN") {
      console.log("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!");
    } else if (this.kondisiKemasan === "RUSAK_BERAT") {
      console.log("[DITOLAK] Kemasan rusak berat, dilarang dijual!");
    }
  }
}

// endregion

// region HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER

abstract class Pelanggan {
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
}

class PelangganReguler extends Pelanggan {
  public constructor(idPelanggan: string, namaPelanggan: string) {
    super(idPelanggan, namaPelanggan);
  }

  public override getJenisPelanggan(): string { return "Reguler"; }
  public override hitungPoinBaru(_totalBelanja: number): number { return 0; }
  public override prosesPoinBelanja(_totalBelanja: number): number { return 0; }

  public override tampilkanInfo(): void {
    console.log(
      `| ${this.idPelanggan.padEnd(8, " ")} | ${this.namaPelanggan.padEnd(16, " ")} | ` +
      `${"Reguler".padEnd(10, " ")} | ${"-".padEnd(14, " ")} | ${"0 poin".padStart(10, " ")} |`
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

  public override getJenisPelanggan(): string { return "Member"; }

  public override hitungPoinBaru(totalBelanja: number): number {
    return Math.trunc(Math.max(0, totalBelanja) / PelangganMember.RUPIAH_PER_POIN);
  }

  public override prosesPoinBelanja(totalBelanja: number): number {
    const poinBaru = this.hitungPoinBaru(totalBelanja);
    this.poin += poinBaru;
    return poinBaru;
  }

  public override getRingkasanStatus(): string {
    return `${this.namaPelanggan} [Member: ${this.noMember} | Saldo Poin: ${Barang.formatRupiah(this.poin)} poin]`;
  }

  public override tampilkanInfo(): void {
    console.log(
      `| ${this.idPelanggan.padEnd(8, " ")} | ${this.namaPelanggan.padEnd(16, " ")} | ` +
      `${"Member".padEnd(10, " ")} | ${this.noMember.padEnd(14, " ")} | ` +
      `${Barang.formatRupiah(this.poin).padStart(5, " ")} poin |`
    );
  }
}

// endregion

// region ITEMBELANJA, TRANSAKSI & KASIR CONTROLLER

class ItemBelanja {
  private readonly barang: Barang;
  private readonly kuantitas: number;

  public constructor(barang: Barang, kuantitas: number) {
    this.barang = barang;
    this.kuantitas = Math.max(1, kuantitas);
  }

  public getBarang(): Barang { return this.barang; }
  public getKuantitas(): number { return this.kuantitas; }

  public hitungSubtotal(): number {
    if (!this.barang) return 0;
    return this.barang.hitungHargaJual() * this.kuantitas;
  }

  public tampilkanBarisItem(noUrut: number): void {
    if (!this.barang) return;
    console.log(
      `${noUrut}. ${this.barang.getNama().padEnd(42, " ")} x ${String(this.kuantitas).padStart(3, " ")} ` +
      `@ Rp ${Barang.formatRupiah(this.barang.hitungHargaJual()).padStart(7, " ")} ` +
      `= Rp ${Barang.formatRupiah(this.hitungSubtotal()).padStart(9, " ")}`
    );
  }
}

class Transaksi {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM = "Versi 3d20";
  private static readonly namaMahasiswa = "Budi Santoso";
  private static readonly npmMahasiswa = "22081010099";
  private static readonly kelasMahasiswa = "IF-26-PBO";

  private readonly noTransaksi: string;
  private readonly pelanggan: Pelanggan;
  private readonly daftarItem: ItemBelanja[];
  // Transaksi bergantung pada kontrak interface StrategiPromo (Loose Coupling), bukan class konkretnya.
  private strategiPromo: StrategiPromo;
  private potonganPromo: number;
  private poinDitukar: number;
  private potonganPoin: number;
  private uangBayar: number;
  private poinDidapat: number;

  public constructor(noTransaksi: string, pelanggan: Pelanggan) {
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

  public static cariBarangByKode(kodeBarang: string, etalase: Barang[]): Barang | null {
    if (!kodeBarang || !etalase) return null;
    const kodeNormal = kodeBarang.trim().toLowerCase();
    if (!kodeNormal) return null;
    for (const b of etalase) {
      if (b && b.getKode().toLowerCase() === kodeNormal) return b;
    }
    return null;
  }

  private buatRingkasanPembayaran(): string[] {
    const baris: string[] = [
      `Total Belanja         : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`,
      `Strategi Promo        : ${this.strategiPromo.getNamaPromo()}`,
    ];
    if (this.potonganPromo > 0) {
      baris.push(`Potongan Promo        : -Rp ${Barang.formatRupiah(this.potonganPromo)}`);
      baris.push(`Total Setelah Promo   : Rp ${Barang.formatRupiah(this.hitungTotalSetelahPromo())}`);
    } else {
      baris.push("Potongan Promo        : Rp 0");
    }
    if (this.poinDitukar > 0) {
      baris.push(`Redeem Poin (${this.poinDitukar} pt) : -Rp ${Barang.formatRupiah(this.potonganPoin)}`);
    }
    baris.push(
      `Total Tagihan Akhir   : Rp ${Barang.formatRupiah(this.hitungTotalAkhir())}`,
      `Uang Dibayar          : Rp ${Barang.formatRupiah(this.uangBayar)}`,
      `Uang Kembalian        : Rp ${Barang.formatRupiah(this.hitungKembalian())}`,
      `Poin Transaksi Ini    : +${Barang.formatRupiah(this.poinDidapat)} poin`
    );
    if (this.pelanggan) {
      baris.push(`Status Pelanggan      : ${this.pelanggan.getRingkasanStatus()}`);
    }
    return baris;
  }

  public getNoTransaksi(): string { return this.noTransaksi; }
  public getStrategiPromo(): StrategiPromo { return this.strategiPromo; }
  public getPotonganPromo(): number { return this.potonganPromo; }
  public getUangBayar(): number { return this.uangBayar; }
  public getPoinDitukar(): number { return this.poinDitukar; }
  public getPotonganPoin(): number { return this.potonganPoin; }
  public setUangBayar(nominal: number): void { this.uangBayar = nominal >= 0 ? nominal : 0; }
  public isKeranjangKosong(): boolean { return this.daftarItem.length === 0; }

  public hitungQtyDiKeranjang(barang: Barang): number {
    let total = 0;
    for (const item of this.daftarItem) {
      if (item.getBarang() === barang) total += item.getKuantitas();
    }
    return total;
  }

  public tambahItem(barang: Barang, kuantitas: number): boolean;
  public tambahItem(barang: Barang): boolean;
  public tambahItem(kodeBarang: string, kuantitas: number, etalase: Barang[]): boolean;
  public tambahItem(
    barangOrKode: Barang | string,
    kuantitas?: number,
    etalase?: Barang[]
  ): boolean {
    if (typeof barangOrKode === "string") {
      if (kuantitas === undefined || etalase === undefined) return false;
      const target = Transaksi.cariBarangByKode(barangOrKode, etalase);
      if (!target) return false;
      return this.tambahItem(target, kuantitas);
    }
    const qty = kuantitas ?? 1;
    if (!barangOrKode || qty <= 0) return false;
    if (!barangOrKode.isLayakJual()) return false;
    const totalQty = qty + this.hitungQtyDiKeranjang(barangOrKode);
    if (!barangOrKode.isStokCukup(totalQty)) return false;
    this.daftarItem.push(new ItemBelanja(barangOrKode, qty));
    return true;
  }

  public hitungTotalTagihan(): number {
    return this.daftarItem.reduce((acc, item) => acc + item.hitungSubtotal(), 0);
  }

  // Dynamic dispatch ke implementasi StrategiPromo yang dipilih saat runtime.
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

  public isPembayaranCukup(): boolean {
    return this.daftarItem.length > 0 && this.uangBayar >= this.hitungTotalAkhir();
  }

  public hitungKembalian(): number {
    const totalAkhir = this.hitungTotalAkhir();
    return this.uangBayar >= totalAkhir ? this.uangBayar - totalAkhir : 0;
  }

  public prosesPelunasan(): void {
    if (!this.isPembayaranCukup()) return;
    for (const item of this.daftarItem) {
      if (item.getBarang()) {
        item.getBarang().kurangiStok(item.getKuantitas());
      }
    }
    if (this.pelanggan) {
      this.poinDidapat = this.pelanggan.prosesPoinBelanja(this.hitungTotalAkhir());
    }
  }

  public cetakRingkasanKeranjang(): void {
    console.log("\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):");
    console.log("-".repeat(82));
    this.daftarItem.forEach((item, i) => item.tampilkanBarisItem(i + 1));
    console.log("-".repeat(82));
    console.log(`TOTAL TAGIHAN BELANJA : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`);
  }

  public cetakStruk(): void {
    console.log("\n" + "=".repeat(82));
    console.log("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA");
    console.log("=".repeat(82));
    console.log(`No. Transaksi         : ${this.noTransaksi}`);
    console.log("Waktu Transaksi       : 01/12/2026 11:00 WIB");
    if (this.pelanggan) {
      console.log(`Pelanggan             : ${this.pelanggan.getNamaPelanggan()} (${this.pelanggan.getJenisPelanggan()})`);
    }
    console.log("-".repeat(82));
    this.daftarItem.forEach((item, i) => {
      item.tampilkanBarisItem(i + 1);
      console.log(`   ${item.getBarang().getInfoKhusus()}`);
    });
    console.log("-".repeat(82));
    for (const baris of this.buatRingkasanPembayaran()) console.log(baris);
    console.log("=".repeat(82));
  }

  public eksporNotaBerkas(namaBerkas: string): void {
    try {
      const out: string[] = [];
      out.push("==================================================================================");
      out.push("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN");
      out.push("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
      out.push("==================================================================================");
      out.push(`No. Transaksi         : ${this.noTransaksi}`);
      out.push("Waktu Transaksi       : 01/12/2026 11:00 WIB");
      out.push(`Kasir / Engine        : PBO ${Transaksi.VERSI_PROGRAM} (Interface & Strategy Pattern: StrategiPromo)`);
      out.push(
        `Identitas             : ${Transaksi.NAMA_PENGEMBANG} | ${Transaksi.namaMahasiswa} ` +
        `(${Transaksi.npmMahasiswa} / ${Transaksi.kelasMahasiswa})`
      );
      out.push("----------------------------------------------------------------------------------");
      out.push(`${"Nama Barang".padEnd(44, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`);
      out.push("----------------------------------------------------------------------------------");
      for (const item of this.daftarItem) {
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
      for (const baris of this.buatRingkasanPembayaran()) out.push(baris);
      out.push("==================================================================================");
      out.push("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.");
      out.push("                      Terima Kasih Atas Kunjungan Anda!");
      fs.writeFileSync(namaBerkas, out.join("\n") + "\n", "utf8");
      console.log(`[INFO] Nota resmi berhasil diekspor ke '${namaBerkas}'`);
    } catch {
      console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}'.`);
    }
  }
}

class Kasir {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM = "Versi 3d20";
  private static readonly namaMahasiswa = "Budi Santoso";
  private static readonly npmMahasiswa = "22081010099";
  private static readonly kelasMahasiswa = "IF-26-PBO";

  private static readonly INPUT_VALID = 1;
  private static readonly INPUT_INVALID = 0;
  private static readonly INPUT_EOF = -1;

  private readonly prefixTransaksi: string;
  private etalase: Barang[] = [];
  private daftarPelanggan: Pelanggan[] = [];
  private daftarStrategiPromo: StrategiPromo[] = [];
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
    this.inisialisasiStrategiPromo();
  }

  // 4 produk baseline Versi 3d20: LAYAK, DISKON 20% (Minuman), DISKON 15%, & TIDAK LAYAK
  private inisialisasiKatalog(): void {
    this.etalase = [
      new BarangKonsumsi("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30, "20-10-2027"),
      new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "10-12-2026"),
      new BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40, "RUSAK_RINGAN"),
      new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"),
    ];
  }

  private inisialisasiPelanggan(): void {
    this.daftarPelanggan = [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
      new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
    ];
  }

  // Daftar strategi promo disimpan polimorfik dalam array bertipe interface StrategiPromo[].
  private inisialisasiStrategiPromo(): void {
    this.daftarStrategiPromo = [
      new PromoNormal(),
      new PromoJumatBerkah(),
      new PromoHariRaya(),
      new PromoBundling(),
    ];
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

  public tampilkanHeaderProgram(): void {
    console.log("=".repeat(82));
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3D20)");
    console.log("        PBO ENGINE: INTERFACE & STRATEGY PATTERN (STRATEGI PROMO)");
    console.log("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
    console.log("=".repeat(82));
    console.log(`Identitas Pengembang : ${Kasir.NAMA_PENGEMBANG}`);
    console.log("-".repeat(82));
    console.log("Identitas Mahasiswa  :");
    console.log(`Nama          : ${Kasir.namaMahasiswa}`);
    console.log(`NPM           : ${Kasir.npmMahasiswa}`);
    console.log(`Kelas         : ${Kasir.kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.VERSI_PROGRAM}`);
    console.log("-".repeat(82));
  }

  public tampilkanFooterProgram(): void {
    console.log("=".repeat(82));
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3d20 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${Kasir.NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${Kasir.namaMahasiswa} | NPM: ${Kasir.npmMahasiswa} | Kelas: ${Kasir.kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.VERSI_PROGRAM}`);
    console.log("=".repeat(82));
  }

  public tampilkanDetailKatalog(): void {
    console.log("\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):");
    console.log("-".repeat(82));
    for (const b of this.etalase) {
      b.tampilkanDetail();
      console.log("-".repeat(82));
    }
  }

  public tampilkanDaftarPelanggan(): void {
    console.log("\nDAFTAR PELANGGAN TERDAFTAR:");
    console.log("-".repeat(69));
    console.log("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |");
    console.log("-".repeat(69));
    this.daftarPelanggan.forEach((p, i) => {
      process.stdout.write(`| ${String(i + 1).padStart(2, " ")} `);
      p.tampilkanInfo();
    });
    console.log("-".repeat(69));
  }

  public tampilkanTabelEtalase(): void {
    console.log("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
    console.log("-".repeat(118));
    console.log("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |");
    console.log("-".repeat(118));
    this.etalase.forEach((b, i) => b.tampilkanBaris(i + 1));
    console.log("-".repeat(118));
  }

  private pilihPelanggan(): Pelanggan | null {
    while (true) {
      this.tampilkanDaftarPelanggan();
      process.stdout.write(`Pilih Nomor Pelanggan (1-${this.daftarPelanggan.length}): `);
      const res = this.bacaBilanganBulat();
      if (res.status === Kasir.INPUT_EOF) return null;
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
      `[OK] ${prefixOk}${qty} unit [${target.getNama()}] ` +
      `@ Rp ${Barang.formatRupiah(target.hitungHargaJual())} berhasil dimasukkan ke keranjang belanja.`
    );
    return true;
  }

  private tanganiModeCepatSatuUnit(trx: Transaksi): boolean {
    process.stdout.write(`Pilih Nomor Barang Cepat 1 Unit (1-${this.etalase.length}): `);
    const res = this.bacaBilanganBulat();
    if (res.status === Kasir.INPUT_EOF) return false;
    if (res.status === Kasir.INPUT_INVALID || res.nilai < 1 || res.nilai > this.etalase.length) {
      console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.etalase.length}.`);
      return true;
    }
    const target = this.etalase[res.nilai - 1];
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

  private tanganiModeScanSku(trx: Transaksi): boolean {
    process.stdout.write("Masukkan Kode SKU Barang (misal BRG13): ");
    const kodeSku = this.bacaTokenTeks();
    if (kodeSku === null) return false;
    const target = Transaksi.cariBarangByKode(kodeSku, this.etalase);
    if (!target) {
      console.log(`[GALAT] Kode barang '${kodeSku}' tidak ditemukan di etalase!`);
      return true;
    }
    if (!target.isLayakJual()) {
      console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
      return true;
    }
    process.stdout.write("Masukkan Kuantitas Beli: ");
    const resQty = this.bacaBilanganBulat();
    if (resQty.status === Kasir.INPUT_EOF) return false;
    if (resQty.status === Kasir.INPUT_INVALID || resQty.nilai <= 0) {
      console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
      return true;
    }
    const qty = resQty.nilai;
    if (!trx.tambahItem(kodeSku, qty, this.etalase)) {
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
  private tanganiPilihStrategiPromo(trx: Transaksi): boolean {
    const jumlahPromo = this.daftarStrategiPromo.length;
    while (true) {
      console.log("\n" + "-".repeat(82));
      console.log("PILIH STRATEGI PROMO TRANSAKSI:");
      this.daftarStrategiPromo.forEach((strategi, i) => {
        console.log(`  ${i + 1}. ${strategi.getNamaPromo().padEnd(18, " ")} - ${strategi.getDeskripsiPromo()}`);
      });
      process.stdout.write(`Pilih Strategi Promo (1-${jumlahPromo}): `);
      const res = this.bacaBilanganBulat();
      if (res.status === Kasir.INPUT_EOF) return false;
      if (res.status === Kasir.INPUT_INVALID) {
        console.log("[GALAT] Pilihan promo harus berupa angka bulat!");
        continue;
      }
      const pilihan = res.nilai;
      if (pilihan < 1 || pilihan > jumlahPromo) {
        console.log(`[GALAT] Pilihan promo tidak valid! Masukkan angka 1-${jumlahPromo}.`);
        continue;
      }
      const dipilih = this.daftarStrategiPromo[pilihan - 1];
      const potongan = trx.terapkanStrategiPromo(dipilih);
      console.log(
        `[PROMO] ${dipilih.getNamaPromo()} diterapkan: -Rp ${Barang.formatRupiah(potongan)}. ` +
        `Total setelah promo: Rp ${Barang.formatRupiah(trx.hitungTotalSetelahPromo())}`
      );
      return true;
    }
  }

  private tanganiRedeemPoinMember(trx: Transaksi, pelangganDipilih: Pelanggan): boolean {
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
      const resRedeem = this.bacaBilanganBulat();
      if (resRedeem.status === Kasir.INPUT_EOF) return false;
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

  public prosesSatuPelanggan(noUrutTransaksi: number): number {
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} <<<`);
    const pelanggan = this.pilihPelanggan();
    if (!pelanggan) return 0;
    console.log(`[INFO] Melayani: ${pelanggan.getRingkasanStatus()}`);

    const trx = new Transaksi(this.buatNomorTransaksi(noUrutTransaksi), pelanggan);

    while (true) {
      this.tampilkanTabelEtalase();
      process.stdout.write(
        `Pilih Nomor Barang (1-${this.etalase.length}), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: `
      );
      const resPil = this.bacaBilanganBulat();
      if (resPil.status === Kasir.INPUT_EOF) return 0;
      if (resPil.status === Kasir.INPUT_INVALID) {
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
        if (!this.tanganiModeCepatSatuUnit(trx)) return 0;
        continue;
      }
      if (resPil.nilai === 8) {
        if (!this.tanganiModeScanSku(trx)) return 0;
        continue;
      }
      if (resPil.nilai < 1 || resPil.nilai > this.etalase.length) {
        console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.etalase.length}.`);
        continue;
      }
      const target = this.etalase[resPil.nilai - 1];
      if (!target.isLayakJual()) {
        console.log(`[GALAT] Produk [${target.getNama()}] tidak layak jual (kedaluwarsa / kemasan rusak berat)!`);
        continue;
      }
      process.stdout.write(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
      const resQty = this.bacaBilanganBulat();
      if (resQty.status === Kasir.INPUT_EOF) return 0;
      if (resQty.status === Kasir.INPUT_INVALID || resQty.nilai <= 0) {
        console.log("[GALAT] Kuantitas harus bilangan bulat positif!");
        continue;
      }
      this.tambahKeTransaksiDenganGuard(trx, target, resQty.nilai, "");
    }

    trx.cetakRingkasanKeranjang();

    if (!this.tanganiPilihStrategiPromo(trx)) {
      return 0;
    }

    if (!this.tanganiRedeemPoinMember(trx, pelanggan)) {
      return 0;
    }

    while (true) {
      process.stdout.write("\nMasukkan Uang Tunai Pembayaran (Rp): ");
      const resBayar = this.bacaBilanganBulat();
      if (resBayar.status === Kasir.INPUT_EOF) return 0;
      if (resBayar.status === Kasir.INPUT_INVALID) {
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

  public tampilkanRekapitulasiShift(): void {
    console.log("\n" + "=".repeat(82));
    console.log("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN");
    console.log("=".repeat(82));
    console.log(`Total Pelanggan Terlayani : ${this.totalPelangganTerlayani} Orang`);
    console.log(`Total Omset Penjualan     : Rp ${Barang.formatRupiah(this.totalOmsetShift)}`);
    console.log("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
    console.log("-".repeat(95));
    console.log("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |");
    console.log("-".repeat(95));
    this.etalase.forEach((b, i) => {
      console.log(
        `| ${String(i + 1).padStart(2, " ")} | ${b.getKode().padEnd(6, " ")} | ${b.getNama().padEnd(44, " ")} | ` +
        `${b.getKategori().padEnd(18, " ")} | ${String(b.getStok()).padStart(9, " ")} |`
      );
    });
    console.log("-".repeat(95));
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

// region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3d20 TYPESCRIPT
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
 * 2. Catatan Teknis & Pembeda Bahasa (`interface` TypeScript vs Java & C++):
 *    - Di TypeScript, `interface StrategiPromo` hanya memeriksa struktur kontrak
 *      saat kompilasi (*compile-time contract*), sedangkan `implements` di class
 *      memastikan seluruh method interface tersedia dengan tipe yang sesuai.
 *    - Di Java, `interface` juga memakai `implements`, namun informasinya tetap
 *      tersimpan di bytecode JVM. Di C++, kontrak yang sama diwujudkan dengan
 *      *pure virtual class* (`virtual ... = 0;`) dan pewarisan `: public`.
 *    - *Strategy Pattern & Open-Closed Principle (OCP)*: `Transaksi` tidak
 *      perlu diubah setiap kali ada promo baru, karena `Transaksi` hanya
 *      bergantung pada abstraksi `StrategiPromo` (*Loose Coupling*).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa menulis salah satu method kontrak `StrategiPromo` pada class yang
 *      `implements StrategiPromo` -> compiler TypeScript memicu TS2420:
 *      `"Class '...' incorrectly implements interface 'StrategiPromo'"`.
 *    - Mengubah potongan promo menjadi angka negatif atau melebihi
 *      `totalTagihan`, sehingga tagihan akhir menjadi negatif atau tidak valid.
 *    - Mengizinkan redeem poin melebihi `hitungTotalSetelahPromo()` karena
 *      masih membandingkan dengan `hitungTotalTagihan()` sebelum promo.
 * ============================================================================
 */
// endregion
