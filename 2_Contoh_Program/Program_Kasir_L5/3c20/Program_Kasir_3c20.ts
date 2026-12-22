/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c20 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3c20.ts
 * Versi Program : Versi 3c20 (Polimorfisme Dinamis: `override` & Dynamic Dispatch)
 *
 * Deskripsi & Evolusi dari Versi 3c10 ke Versi 3c20:
 * Pada Versi 3c20 ini, fokus berpindah dari Overloading (statis) ke
 * Polimorfisme Dinamis (`override` keyword & Dynamic Method Dispatch saat runtime):
 * 1. Kontrak Polimorfik pada Superclass `Barang`:
 *    - `isLayakJual()`     : aturan dasar (stok > 0).
 *    - `hitungHargaJual()` : aturan dasar (mengembalikan harga normal).
 * 2. Override pada `BarangKonsumsi` (referensi tanggal shift: 01-12-2026):
 *    - Jika sudah lewat kedaluwarsa (`sisaHari < 0`), `isLayakJual()` = false.
 *    - Jika mendekati kedaluwarsa (`0 <= sisaHari <= 14`), `hitungHargaJual()`
 *      memberi diskon obral cepat 20% (`Math.trunc((harga * 80) / 100)`).
 * 3. Override pada `BarangRumahTangga`:
 *    - Jika kemasan `RUSAK_BERAT`, `isLayakJual()` = false.
 *    - Jika kemasan `RUSAK_RINGAN`, `hitungHargaJual()` memberi diskon 15%
 *      (`Math.trunc((harga * 85) / 100)`).
 * 4. Pemanggilan Polimorfik tanpa `instanceof`:
 *    - `ItemBelanja.hitungSubtotal()` memanggil `barang.hitungHargaJual()`.
 *    - `Transaksi.tambahItem()` memanggil `barang.isLayakJual()`.
 * 5. Katalog Master Dosen (4 Produk Uji Skenario Lengkap):
 *    - BRG01 : Beras Ramos Pandan Wangi 5 kg      (BarangKonsumsi, LAYAK, Rp 68.000)
 *    - BRG05 : Telur Ayam Broiler Negeri 1 kg     (BarangKonsumsi, DISKON 20%, Rp 22.400)
 *    - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (BarangRumahTangga, DISKON 15%, Rp 20.400)
 *    - BRG09 : Air Mineral Galon 19 L             (BarangKonsumsi, TIDAK LAYAK / Expired)
 *
 * Catatan Komparasi C++ & Java (Aturan 13):
 * - Java memakai `@Override` dan C++17 memakai kata kunci `override` di akhir
 *   deklarasi method (ditambah `virtual` di superclass).
 * - TypeScript (sejak TS 4.3) menyediakan kata kunci `override` di depan nama
 *   method subclass (`public override isLayakJual(): boolean`). Jika nama method
 *   di superclass berubah/dihapus, compiler TS langsung menolak agar tidak terjadi
 *   silent shadowing bug seperti di JavaScript murni.
 *
 * Standar Penamaan Internasional (TypeScript / Airbnb):
 * - Class           : PascalCase (`BarangKonsumsi`, `BarangRumahTangga`, `ItemBelanja`)
 * - Method/Atribut  : camelCase (`isLayakJual`, `hitungHargaJual`, `getLabelStatusJual`)
 * - Konstanta       : UPPER_SNAKE_CASE (`RUPIAH_PER_POIN`, `TANGGAL_REFERENSI_MS`)
 * ============================================================================
 */

declare function require(name: string): {
  readFileSync: (fdOrPath: number | string, encoding: string) => string;
  writeFileSync: (path: string, data: string, encoding: string) => void;
};
declare const process: {
  stdout: { write: (text: string) => void };
};

const fs = require("fs");

// ============================================================================
// HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA (DYNAMIC DISPATCH)
// ============================================================================

class Barang {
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

  // KONTRAK POLIMORFIK #1: Apakah produk ini boleh dijual? (di-override subclass)
  public isLayakJual(): boolean { return this.stok > 0; }

  // KONTRAK POLIMORFIK #2: Berapa harga jual aktual produk ini? (di-override subclass)
  public hitungHargaJual(): number { return this.harga; }

  // KONTRAK POLIMORFIK #3: Label status penjualan pada tabel etalase
  public getLabelStatusJual(): string { return this.isLayakJual() ? "LAYAK" : "TIDAK LAYAK"; }

  public getJenisSubclass(): string { return "Barang"; }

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
  // Bulan pada Date.UTC bersifat 0-indexed: 11 = Desember (01-12-2026)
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

  // OVERRIDE POLIMORFIK: Tidak layak jual jika stok habis ATAU sudah lewat kadaluarsa (< 0 hari)
  public override isLayakJual(): boolean {
    return super.isLayakJual() && this.hitungSisaHari() >= 0;
  }

  // OVERRIDE POLIMORFIK: Diskon obral cepat 20% jika masih layak & sisa hari <= 14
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

  public override tampilkanDetail(): void {
    console.log(`[Konsumsi] ${this.kode} - ${this.nama}`);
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

  // Constructor Overload Signatures (6 param vs 5 param) tetap dipertahankan dari 3c10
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

  // OVERRIDE POLIMORFIK: Kemasan RUSAK_BERAT tidak layak dijual ke konsumen
  public override isLayakJual(): boolean {
    return super.isLayakJual() && this.kondisiKemasan !== "RUSAK_BERAT";
  }

  // OVERRIDE POLIMORFIK: Kemasan RUSAK_RINGAN mendapat potongan harga 15%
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

  public override tampilkanDetail(): void {
    console.log(`[Rumah Tangga] ${this.kode} - ${this.nama}`);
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

// ============================================================================
// HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
// ============================================================================

class Pelanggan {
  protected idPelanggan: string;
  protected namaPelanggan: string;

  public constructor(idPelanggan: string, namaPelanggan: string) {
    this.idPelanggan = idPelanggan;
    this.namaPelanggan = namaPelanggan;
  }

  public getIdPelanggan(): string { return this.idPelanggan; }
  public getNamaPelanggan(): string { return this.namaPelanggan; }
  public getJenisPelanggan(): string { return "Pelanggan"; }
  public hitungPoinBaru(_totalBelanja: number): number { return 0; }
  public prosesPoinBelanja(_totalBelanja: number): number { return 0; }
  public getRingkasanStatus(): string { return `${this.namaPelanggan} [${this.getJenisPelanggan()}]`; }
  public tampilkanInfo(): void { console.log(`${this.idPelanggan} | ${this.namaPelanggan} | Tipe: ${this.getJenisPelanggan()}`); }
}

class PelangganReguler extends Pelanggan {
  public override getJenisPelanggan(): string { return "Reguler"; }
  public override hitungPoinBaru(_totalBelanja: number): number { return 0; }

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

// ============================================================================
// ITEMBELANJA & TRANSAKSI (DYNAMIC DISPATCH TANPA INSTANCEOF)
// ============================================================================

class ItemBelanja {
  private readonly barang: Barang;
  private readonly kuantitas: number;

  public constructor(barang: Barang, kuantitas: number) {
    this.barang = barang;
    this.kuantitas = Math.max(1, kuantitas);
  }

  public getBarang(): Barang { return this.barang; }
  public getKuantitas(): number { return this.kuantitas; }

  // Memanggil hitungHargaJual() secara polimorfik — otomatis terdiskon jika berlaku!
  public hitungSubtotal(): number { return this.barang.hitungHargaJual() * this.kuantitas; }

  public tampilkanBarisItem(noUrut: number): void {
    console.log(
      `${noUrut}. ${this.barang.getNama().padEnd(42, " ")} x ${String(this.kuantitas).padStart(3, " ")} ` +
      `@ Rp ${Barang.formatRupiah(this.barang.hitungHargaJual()).padStart(7, " ")} ` +
      `= Rp ${Barang.formatRupiah(this.hitungSubtotal()).padStart(9, " ")}`
    );
  }
}

class Transaksi {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM = "Versi 3c20";
  private static readonly namaMahasiswa = "Budi Santoso";
  private static readonly npmMahasiswa = "22081010099";
  private static readonly kelasMahasiswa = "IF-26-PBO";

  private readonly noTransaksi: string;
  private readonly pelanggan: Pelanggan;
  private readonly daftarItem: ItemBelanja[];
  private uangBayar: number;
  private poinDidapat: number;

  public constructor(noTransaksi: string, pelanggan: Pelanggan) {
    this.noTransaksi = noTransaksi;
    this.pelanggan = pelanggan;
    this.daftarItem = [];
    this.uangBayar = 0;
    this.poinDidapat = 0;
  }

  public static cariBarangByKode(kodeBarang: string, etalase: Barang[]): Barang | null {
    const kodeNormal = kodeBarang.trim().toLowerCase();
    if (!kodeNormal) return null;
    for (const b of etalase) {
      if (b.getKode().toLowerCase() === kodeNormal) return b;
    }
    return null;
  }

  private buatRingkasanPembayaran(): string[] {
    return [
      `Total Tagihan         : Rp ${Barang.formatRupiah(this.hitungTotalTagihan())}`,
      `Uang Dibayar          : Rp ${Barang.formatRupiah(this.uangBayar)}`,
      `Uang Kembalian        : Rp ${Barang.formatRupiah(this.hitungKembalian())}`,
      `Poin Transaksi Ini    : +${Barang.formatRupiah(this.poinDidapat)} poin`,
      `Status Pelanggan      : ${this.pelanggan.getRingkasanStatus()}`,
    ];
  }

  public getNoTransaksi(): string { return this.noTransaksi; }
  public getUangBayar(): number { return this.uangBayar; }
  public setUangBayar(nominal: number): void { this.uangBayar = nominal >= 0 ? nominal : 0; }
  public isKeranjangKosong(): boolean { return this.daftarItem.length === 0; }

  public hitungQtyDiKeranjang(barang: Barang): number {
    let total = 0;
    for (const item of this.daftarItem) {
      if (item.getBarang() === barang) total += item.getKuantitas();
    }
    return total;
  }

  // Cek isLayakJual() secara polimorfik sebelum memeriksa stok!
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

  public isPembayaranCukup(): boolean {
    return this.daftarItem.length > 0 && this.uangBayar >= this.hitungTotalTagihan();
  }

  public hitungKembalian(): number {
    const total = this.hitungTotalTagihan();
    return this.uangBayar >= total ? this.uangBayar - total : 0;
  }

  public prosesPelunasan(): void {
    if (!this.isPembayaranCukup()) return;
    for (const item of this.daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
    this.poinDidapat = this.pelanggan.prosesPoinBelanja(this.hitungTotalTagihan());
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
    console.log(`Pelanggan             : ${this.pelanggan.getNamaPelanggan()} (${this.pelanggan.getJenisPelanggan()})`);
    console.log("-".repeat(82));
    this.daftarItem.forEach((item, i) => item.tampilkanBarisItem(i + 1));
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
      out.push(`Kasir / Engine        : PBO ${Transaksi.VERSI_PROGRAM} (Polimorfisme Dinamis: Dynamic Dispatch)`);
      out.push(
        `Identitas             : ${Transaksi.NAMA_PENGEMBANG} | ${Transaksi.namaMahasiswa} ` +
        `(${Transaksi.npmMahasiswa} / ${Transaksi.kelasMahasiswa})`
      );
      out.push("----------------------------------------------------------------------------------");
      out.push(`${"Nama Barang".padEnd(44, " ")}| ${"Qty".padStart(3, " ")} | ${"Harga".padEnd(12, " ")} | ${"Subtotal".padEnd(13, " ")}`);
      out.push("----------------------------------------------------------------------------------");
      for (const item of this.daftarItem) {
        const b = item.getBarang();
        out.push(
          `${b.getNama().padEnd(44, " ")}| ${String(item.getKuantitas()).padStart(3, " ")} | ` +
          `Rp ${Barang.formatRupiah(b.hitungHargaJual()).padStart(9, " ")} | ` +
          `Rp ${Barang.formatRupiah(item.hitungSubtotal()).padStart(10, " ")}`
        );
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

// ============================================================================
// KASIR CONTROLLER
// ============================================================================

class Kasir {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM = "Versi 3c20";
  private static readonly namaMahasiswa = "Budi Santoso";
  private static readonly npmMahasiswa = "22081010099";
  private static readonly kelasMahasiswa = "IF-26-PBO";

  private static readonly INPUT_VALID = 1;
  private static readonly INPUT_INVALID = 0;
  private static readonly INPUT_EOF = -1;

  private readonly prefixTransaksi: string;
  private etalase: Barang[] = [];
  private daftarPelanggan: Pelanggan[] = [];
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
  }

  // 4 barang baseline mewakili: Normal, Diskon Dekat Kadaluarsa, Diskon Rusak Ringan, & Expired
  private inisialisasiKatalog(): void {
    this.etalase = [
      new BarangKonsumsi("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25, "15-10-2027"),
      new BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "10-12-2026"),
      new BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25, "RUSAK_RINGAN"),
      new BarangKonsumsi("BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "01-11-2026"),
    ];
  }

  private inisialisasiPelanggan(): void {
    this.daftarPelanggan = [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
      new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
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
    process.stdout.write("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
    const res = this.bacaBilanganBulat();
    return res.status === Kasir.INPUT_VALID && res.nilai === 1;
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
    process.stdout.write("Masukkan Kode SKU Barang (misal BRG01): ");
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

  public tampilkanHeaderProgram(): void {
    console.log("=".repeat(82));
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c20)");
    console.log("     PBO ENGINE: POLIMORFISME DINAMIS (@OVERRIDE & DYNAMIC METHOD DISPATCH)");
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
    console.log("         Program Kasir 3c20 Selesai Dieksekusi dengan Bersih & Tertib.");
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
      const kekurangan = trx.hitungTotalTagihan() - trx.getUangBayar();
      console.log(`[PERINGATAN] Uang kurang sebesar Rp ${Barang.formatRupiah(kekurangan)}! Silakan bayar pas atau lebih.`);
    }

    trx.prosesPelunasan();
    trx.cetakStruk();
    trx.eksporNotaBerkas(`struk_${trx.getNoTransaksi()}.txt`);
    return trx.hitungTotalTagihan();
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

// ============================================================================
// MULAI LOGIKA PROGRAM UTAMA
// ============================================================================

function main(): void {
  const kasir = new Kasir("TRX261201-");
  kasir.jalankanShift();
}

main();

/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3c20 TYPESCRIPT
 * ============================================================================
 * 1. Perbedaan Overloading (3c10) vs Overriding & Dynamic Dispatch (3c20):
 *    - Overloading (3c10) menggunakan beberapa overload signature untuk pemilihan
 *      statis saat kompilasi. Dynamic Dispatch (3c20) memilih `isLayakJual()` dan
 *      `hitungHargaJual()` saat runtime berdasarkan objek nyata di balik tipe `Barang`.
 *
 * 2. Kenapa `TANGGAL_REFERENSI_MS` Memakai `Date.UTC(2026, 11, 1)` & Keyword `override`:
 *    - `Date.UTC(2026, 11, 1)` (bulan 0-indexed: 11 = Desember) menjamin selisih
 *      hari deterministik lintas zona waktu & paritas 9 bahasa.
 *    - Kata kunci `override` membuat compiler `tsc` memverifikasi bahwa method
 *      subclass benar-benar menimpa kontrak superclass (mencegah typo nama method).
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Lupa mengganti `this.barang.getHarga()` menjadi `this.barang.hitungHargaJual()`
 *      di `ItemBelanja.hitungSubtotal()`, sehingga diskon dinamis tidak terhitung.
 *    - Menuliskan `if (b instanceof BarangKonsumsi)` di dalam `Transaksi` — padahal
 *      cukup memanggil `b.isLayakJual()` dan `b.hitungHargaJual()` secara polimorfik!
 * ============================================================================
 */
