// region HEADER & DOKUMENTASI VERSI 3f10
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f10 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3f10.ts
 * Versi Program : Versi 3f10 (Robust Exception Handling: Standard try-catch-finally)
 *
 * Deskripsi & Evolusi dari Versi 3e20 ke Versi 3f10:
 * Pada Versi 3e20, seluruh entitas master (`Barang` & `Pelanggan`) dan riwayat
 * transaksi (*Header-Detail*) sudah persisten di berkas CSV. Namun di jam sibuk
 * toko, dua masalah nyata sangat sering terjadi: kasir salah ketik huruf `"abc"`
 * pada kolom angka, atau berkas `katalog_3f10.csv` mendadak hilang / berisi satu
 * baris korup akibat salah edit manual.
 * Pada Versi 3f10, seluruh fondasi `3e20` (`abstract class`, `StrategiPromo`,
 * `Diskonable`/`Cetakable`, `Repository`, dan `TransaksiDao`) tetap utuh dan
 * dilapisi pengamanan error standar (`try-catch-finally`):
 * 1. `Kasir.bacaBilanganBulat()`:
 *    - Membaca token teks lalu mengonversinya secara ketat di dalam blok
 *      `try-catch` agar program tidak pernah *crash* saat menerima input non-angka.
 * 2. `CsvBarangRepository.muatSemua()`:
 *    - Menggunakan blok `try-catch-finally` eksplisit dengan file descriptor
 *      `fs.openSync(...)` dan `fs.closeSync(...)`.
 *    - `catch` memicu pemulihan otomatis (`[RECOVERY]`) dengan seed 4 produk
 *      baseline dan menyimpan ulang CSV ketika berkas hilang/gagal dibaca.
 *    - Inner `try-catch` per baris menangkap error kolom kurang (`< 7`) atau
 *      angka rusak (`[CSV-WARN] Baris ke-N dilewati...`) tanpa menggagalkan
 *      produk valid lainnya.
 *    - Blok `finally` selalu menutup file descriptor jika masih terbuka dan
 *      mencetak `[FINALLY] Pembaca katalog_3f10.csv selesai ditutup rapi.`
 * 3. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
 *    - BRG10 : Sirup Marjan Boudoin Cocopandan 460 ml (BarangKonsumsi, DISKON 20%)
 *    - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, LAYAK)
 *    - BRG04 : Tepung Terigu Serbaguna 1 kg (BarangKonsumsi, LAYAK)
 *    - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, TIDAK LAYAK)
 *
 * Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
 * - **`try` = Zona Uji Coba**: Tempat menaruh kode berisiko gagal, misalnya
 *   mengubah teks jadi angka atau membuka berkas `katalog_3f10.csv` dari disk.
 * - **`catch` = Airbag / Sabuk Pengaman & Tombol Undo**: Kalau error kejadian,
 *   aplikasi tidak langsung meledak (*crash*), melainkan berbelok aman ke blok
 *   `catch` untuk mencetak peringatan atau memulihkan data supaya transaksi jalan terus.
 * - **`finally` = Petugas Kebersihan Penutup Pintu**: Mau proses tadi sukses
 *   mulus ataupun jatuh ke `catch`, blok `finally` pasti tetap dijalankan untuk
 *   menutup handle berkas agar tidak bocor resource (*resource leak*).
 *   Di TypeScript modern / Node.js, kita juga dapat menggabungkannya dengan helper
 *   pembungkus resource agar penutupan berkas tidak pernah terlewat.
 *
 * Standar Penamaan Internasional (TypeScript / Airbnb Style Guide):
 * - Interface / Class : PascalCase (`CsvBarangRepository`, `TransaksiDao`, `StrategiPromo`)
 * - Method / Atribut  : camelCase (`bacaBilanganBulat`, `muatSemua`, `simpanTransaksi`)
 * - Konstanta         : UPPER_SNAKE_CASE (`HEADER_CSV`, `TANGGAL_REFERENSI_MS`, `INPUT_INVALID`)
 *
 * Komparasi Singkat dengan C++ (Baseline Learning):
 * - Di C++, konversi teks ke angka dengan `std::stoi(teks)` melempar
 *   `std::invalid_argument` / `std::out_of_range`, dan C++ tidak memiliki
 *   keyword `finally` (pembersihan resource mengandalkan RAII / destructor).
 * - Di TypeScript (Node.js), error runtime dilempar dengan `throw new Error(...)`
 *   atau `RangeError`, dan blok `try-catch-finally` tersedia secara eksplisit
 *   untuk memastikan `fs.closeSync(fd)` selalu terpanggil.
 * ============================================================================
 */
// endregion

declare function require(name: string): {
  existsSync: (path: string) => boolean;
  statSync: (path: string) => { size: number };
  openSync: (path: string, flags: string) => number;
  closeSync: (fd: number) => void;
  readFileSync: (fdOrPath: number | string, encoding: string) => string;
  writeFileSync: (path: string, data: string, encoding: string) => void;
  appendFileSync: (path: string, data: string, encoding: string) => void;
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
 * Kontrak entitas yang memiliki perhitungan potongan harga dan harga akhir.
 */
interface Diskonable {
  hitungNominalDiskon(): number;
  hitungHargaSetelahDiskon(): number;
  getLabelDiskon(): string;
}

/**
 * Kontrak entitas lintas hierarki yang dapat memformat ringkasan teks dirinya
 * serta mencetak output lengkap ke konsol.
 */
interface Cetakable {
  formatTeksCetak(): string;
  cetakKeKonsol(): void;
}

/**
 * Kontrak Strategy Pattern agar promo dapat ditukar saat checkout.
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
    // Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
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

  public abstract isLayakJual(): boolean;
  public abstract hitungHargaJual(): number;
  public abstract getLabelStatusJual(): string;
  public abstract getJenisSubclass(): string;
  public abstract getInfoKhusus(): string;
  public abstract getNilaiInfoKhususCsv(): string;

  public hitungNominalDiskon(): number {
    return Math.max(0, this.harga - this.hitungHargaJual());
  }

  public hitungHargaSetelahDiskon(): number {
    return this.hitungHargaJual();
  }

  public getLabelDiskon(): string {
    return this.getLabelStatusJual();
  }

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
    try {
      const m = /^(\d{2})-(\d{2})-(\d{4})$/.exec(this.tanggalKadaluarsa);
      if (!m) {
        throw new Error("pola tanggal bukan dd-MM-yyyy");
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
        throw new Error("tanggal kalender tidak valid");
      }
      return Math.trunc((tglExpMs - BarangKonsumsi.TANGGAL_REFERENSI_MS) / 86400000);
    } catch {
      console.log(
        `[PERINGATAN] Format tanggal kedaluwarsa tidak valid ('${this.tanggalKadaluarsa}')`
        + ` pada ${this.kode}; dianggap aman sementara.`
      );
      return Number.MAX_SAFE_INTEGER;
    }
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

  public override getNilaiInfoKhususCsv(): string {
    return this.tanggalKadaluarsa;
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

  public override getNilaiInfoKhususCsv(): string {
    return this.kondisiKemasan;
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
// ITEMBELANJA & TRANSAKSI (MULTIPLE INTERFACES: DISKONABLE, CETAKABLE)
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
  private static readonly VERSI_PROGRAM   = "Versi 3f10";
  private static readonly namaMahasiswa   = "Budi Santoso";
  private static readonly npmMahasiswa    = "22081010099";
  private static readonly kelasMahasiswa  = "IF-26-PBO";
  public static readonly WAKTU_TRANSAKSI_DEFAULT = "01/12/2026 11:00 WIB";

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
  public getDaftarItem(): ItemBelanja[] { return this.daftarItem; }
  public getStrategiPromo(): StrategiPromo { return this.strategiPromo; }
  public getPotonganPromo(): number { return this.potonganPromo; }
  public getPoinDitukar(): number { return this.poinDitukar; }
  public getPotonganPoin(): number { return this.potonganPoin; }
  public getUangBayar(): number { return this.uangBayar; }
  public getPoinDidapat(): number { return this.poinDidapat; }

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
    console.log(`Waktu Transaksi       : ${Transaksi.WAKTU_TRANSAKSI_DEFAULT}`);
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
      `Waktu Transaksi       : ${Transaksi.WAKTU_TRANSAKSI_DEFAULT}`,
      `Kasir / Engine        : PBO ${Transaksi.VERSI_PROGRAM} (Exception Handling: Standard try-catch-finally)`,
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
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[PERINGATAN] Gagal menulis nota ke berkas '${namaBerkas}': ${pesan}`);
    }
  }
}

// ============================================================================
// LAPISAN PERSISTENCE: REPOSITORY MASTER (3e10) & DAO RIWAYAT TRANSAKSI (3e20)
// DILENGKAPI STANDARD EXCEPTION HANDLING TRY-CATCH-FINALLY (3f10)
// ============================================================================

/**
 * Kontrak Repository untuk entitas katalog barang polimorfis.
 */
interface BarangRepository {
  muatSemua(): Barang[];
  simpanSemua(daftarBarang: Barang[]): void;
}

/**
 * Kontrak Repository untuk entitas pelanggan polimorfis (Reguler & Member).
 */
interface PelangganRepository {
  muatSemua(): Pelanggan[];
  simpanSemua(daftarPelanggan: Pelanggan[]): void;
}

/**
 * Kontrak Data Access Object (DAO) khusus persistensi riwayat transaksi
 * berarsitektur Header-Detail agar nomor nota berlanjut lintas restart.
 */
interface TransaksiDao {
  simpanTransaksi(trx: Transaksi): void;
  hitungJumlahTransaksiTersimpan(): number;
  muatRingkasanRiwayat(): string[];
}

class CsvBarangRepository implements BarangRepository {
  private static readonly HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus";
  private readonly pathCsv: string;

  public constructor(pathCsv = "katalog_3f10.csv") {
    this.pathCsv = pathCsv.trim().length > 0 ? pathCsv.trim() : "katalog_3f10.csv";
  }

  private buatSeedAwal(): Barang[] {
    return [
      new BarangKonsumsi("BRG10", "Sirup Marjan Boudoin Cocopandan 460 ml", "Minuman", 22000, 25, "12-12-2026"),
      new BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40, "BAIK"),
      new BarangKonsumsi("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35, "10-09-2027"),
      new BarangKonsumsi("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30, "25-11-2026"),
    ];
  }

  private static bersihkanTeksCsv(teks: string | null): string {
    return teks === null ? "" : teks.replace(/;/g, ",").trim();
  }

  private static parseIntKetat(nilai: string): number {
    const bersih = nilai.trim();
    if (!/^[+-]?\d+$/.test(bersih)) {
      throw new Error(`For input string: "${bersih}"`);
    }
    const hasil = Number(bersih);
    if (!Number.isSafeInteger(hasil) || hasil < -2147483648 || hasil > 2147483647) {
      throw new RangeError(`Angka di luar rentang integer: "${bersih}"`);
    }
    return hasil;
  }

  public muatSemua(): Barang[] {
    // Pola eksplisit try-catch-finally agar alur pemulihan & penutupan descriptor terlihat jelas.
    let hasil: Barang[] = [];
    let fd: number | null = null;
    let nomorBaris = 0;
    let perluSimpanUlang = false;

    try {
      fd = fs.openSync(this.pathCsv, "r");
      const isi = fs.readFileSync(fd, "utf8");
      const barisList = isi.split(/\r?\n/);

      for (let idx = 0; idx < barisList.length; idx++) {
        let baris = barisList[idx];
        if (idx === 0 && baris.startsWith("\uFEFF")) {
          baris = baris.slice(1);
        }
        // Jangan hitung trailing newline kosong sebagai baris CSV baru.
        if (idx === barisList.length - 1 && baris.length === 0) {
          continue;
        }
        nomorBaris++;
        const bersih = baris.trim();
        if (bersih.length === 0 || bersih.startsWith("kode;")) {
          continue;
        }
        // Inner try-catch per baris: 1 baris CSV rusak tidak menghentikan pemuatan baris valid lainnya.
        try {
          const kolom = bersih.split(";");
          if (kolom.length < 7) {
            throw new RangeError(`jumlah kolom ${kolom.length} < 7`);
          }
          const kode = kolom[0].trim();
          const nama = kolom[1].trim();
          const kategori = kolom[2].trim();
          const harga = CsvBarangRepository.parseIntKetat(kolom[3]);
          const stok = CsvBarangRepository.parseIntKetat(kolom[4]);
          const jenisSubclass = kolom[5].trim();
          const infoKhusus = kolom[6].trim();

          const jenisUpper = jenisSubclass.toUpperCase();
          if (jenisUpper === "BARANGRUMAHTANGGA" || jenisUpper === "RUMAH_TANGGA") {
            hasil.push(new BarangRumahTangga(kode, nama, kategori, harga, stok, infoKhusus));
          } else {
            hasil.push(new BarangKonsumsi(kode, nama, kategori, harga, stok, infoKhusus));
          }
        } catch (e: unknown) {
          const namaErr = e instanceof Error ? e.name : "Error";
          const pesanErr = e instanceof Error ? e.message : String(e);
          console.log(`[CSV-WARN] Baris ke-${nomorBaris} dilewati (${namaErr}): ${pesanErr}`);
        }
      }
    } catch (e: unknown) {
      const errObj = e as { code?: string; message?: string };
      if (errObj && errObj.code === "ENOENT") {
        console.log(`[RECOVERY] Berkas '${this.pathCsv}' belum ditemukan; membuat seed 4 produk baseline.`);
      } else {
        const pesanErr = e instanceof Error ? e.message : String(e);
        console.log(
          `[RECOVERY] Gagal membaca '${this.pathCsv}' (${pesanErr}); memulihkan dengan seed 4 produk baseline.`
        );
      }
      hasil = this.buatSeedAwal();
      perluSimpanUlang = true;
    } finally {
      // Blok finally SELALU berjalan baik saat sukses normal maupun saat terjadi exception.
      if (fd !== null) {
        try {
          fs.closeSync(fd);
        } catch (e: unknown) {
          const pesanErr = e instanceof Error ? e.message : String(e);
          console.log(`[PERINGATAN] Gagal menutup pembaca '${this.pathCsv}': ${pesanErr}`);
        }
      }
      console.log(`[FINALLY] Pembaca ${this.pathCsv} selesai ditutup rapi.`);
    }

    if (hasil.length === 0) {
      console.log(
        `[RECOVERY] Katalog '${this.pathCsv}' kosong atau seluruh baris rusak; memulihkan dengan seed 4 produk baseline.`
      );
      hasil = this.buatSeedAwal();
      perluSimpanUlang = true;
    }
    if (perluSimpanUlang) {
      this.simpanSemua(hasil);
    }
    return hasil;
  }

  public simpanSemua(daftarBarang: Barang[]): void {
    if (!daftarBarang) {
      return;
    }
    const baris: string[] = [CsvBarangRepository.HEADER_CSV];
    for (const b of daftarBarang) {
      if (!b) {
        continue;
      }
      baris.push(
        `${CsvBarangRepository.bersihkanTeksCsv(b.getKode())};`
        + `${CsvBarangRepository.bersihkanTeksCsv(b.getNama())};`
        + `${CsvBarangRepository.bersihkanTeksCsv(b.getKategori())};`
        + `${b.getHarga()};`
        + `${b.getStok()};`
        + `${CsvBarangRepository.bersihkanTeksCsv(b.getJenisSubclass())};`
        + `${CsvBarangRepository.bersihkanTeksCsv(b.getNilaiInfoKhususCsv())}`
      );
    }
    try {
      fs.writeFileSync(this.pathCsv, baris.join("\n") + "\n", "utf8");
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[PERINGATAN] Gagal menyimpan katalog ke '${this.pathCsv}': ${pesan}`);
    }
  }
}

class CsvPelangganRepository implements PelangganRepository {
  private static readonly HEADER_CSV = "id;nama;tipe;no_member;poin";
  private readonly pathCsv: string;

  public constructor(pathCsv = "pelanggan_3f10.csv") {
    this.pathCsv = pathCsv.trim().length > 0 ? pathCsv.trim() : "pelanggan_3f10.csv";
  }

  private buatSeedAwal(): Pelanggan[] {
    return [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
      new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0),
    ];
  }

  private static bersihkanTeksCsv(teks: string | null): string {
    return teks === null ? "" : teks.replace(/;/g, ",").trim();
  }

  private static parseIntAman(nilai: string, nilaiBawaan: number): number {
    try {
      const bersih = nilai.trim();
      if (!/^[+-]?\d+$/.test(bersih)) {
        throw new Error(`For input string: "${bersih}"`);
      }
      return Number(bersih);
    } catch {
      console.log(`[CSV-WARN] Nilai poin tidak valid ('${nilai}'); memakai nilai bawaan ${nilaiBawaan}.`);
      return nilaiBawaan;
    }
  }

  public muatSemua(): Pelanggan[] {
    if (!fs.existsSync(this.pathCsv) || fs.statSync(this.pathCsv).size === 0) {
      const seed = this.buatSeedAwal();
      this.simpanSemua(seed);
      console.log(`[REPO] Berkas '${this.pathCsv}' belum ada; seed 3 pelanggan dibuat.`);
      return seed;
    }

    const hasil: Pelanggan[] = [];
    try {
      const isi = fs.readFileSync(this.pathCsv, "utf8");
      const barisList = isi.split(/\r?\n/);
      for (let idx = 0; idx < barisList.length; idx++) {
        let baris = barisList[idx];
        if (idx === 0 && baris.startsWith("\uFEFF")) {
          baris = baris.slice(1);
        }
        const bersih = baris.trim();
        if (bersih.length === 0 || bersih.startsWith("id;")) {
          continue;
        }
        const kolom = bersih.split(";");
        if (kolom.length < 5) {
          continue;
        }
        const id = kolom[0].trim();
        const nama = kolom[1].trim();
        const tipe = kolom[2].trim();
        const noMember = kolom[3].trim();
        const poin = CsvPelangganRepository.parseIntAman(kolom[4], 0);

        if (tipe.toLowerCase() === "member") {
          hasil.push(new PelangganMember(id, nama, noMember, poin));
        } else {
          hasil.push(new PelangganReguler(id, nama));
        }
      }
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[RECOVERY] Gagal membaca '${this.pathCsv}' (${pesan}), memuat seed awal.`);
      return this.buatSeedAwal();
    }

    if (hasil.length === 0) {
      const seed = this.buatSeedAwal();
      this.simpanSemua(seed);
      return seed;
    }
    return hasil;
  }

  public simpanSemua(daftarPelanggan: Pelanggan[]): void {
    if (!daftarPelanggan) {
      return;
    }
    const baris: string[] = [CsvPelangganRepository.HEADER_CSV];
    for (const p of daftarPelanggan) {
      if (!p) {
        continue;
      }
      let noMember = "-";
      let poin = 0;
      if (p instanceof PelangganMember) {
        noMember = p.getNoMember();
        poin = p.getPoin();
      }
      baris.push(
        `${CsvPelangganRepository.bersihkanTeksCsv(p.getIdPelanggan())};`
        + `${CsvPelangganRepository.bersihkanTeksCsv(p.getNamaPelanggan())};`
        + `${CsvPelangganRepository.bersihkanTeksCsv(p.getJenisPelanggan())};`
        + `${CsvPelangganRepository.bersihkanTeksCsv(noMember)};`
        + `${poin}`
      );
    }
    try {
      fs.writeFileSync(this.pathCsv, baris.join("\n") + "\n", "utf8");
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[PERINGATAN] Gagal menyimpan data pelanggan ke '${this.pathCsv}': ${pesan}`);
    }
  }
}

/**
 * Implementasi DAO berbasis pasangan berkas CSV Header-Detail dalam mode append
 * UTF-8 tanpa BOM agar histori transaksi sebelumnya tidak tertimpa.
 */
class CsvTransaksiDao implements TransaksiDao {
  private static readonly HEADER_RIWAYAT_CSV =
    "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;"
    + "potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat";
  private static readonly HEADER_DETAIL_CSV =
    "no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal";

  private readonly pathHeaderCsv: string;
  private readonly pathDetailCsv: string;

  public constructor(
    pathHeaderCsv = "riwayat_transaksi_3f10.csv",
    pathDetailCsv = "detail_item_3f10.csv"
  ) {
    this.pathHeaderCsv = pathHeaderCsv.trim().length > 0 ? pathHeaderCsv.trim() : "riwayat_transaksi_3f10.csv";
    this.pathDetailCsv = pathDetailCsv.trim().length > 0 ? pathDetailCsv.trim() : "detail_item_3f10.csv";
  }

  private static bersihkanTeksCsv(teks: string | null): string {
    return teks === null ? "" : teks.replace(/;/g, ",").trim();
  }

  private static parseIntAman(nilai: string, nilaiBawaan: number): number {
    try {
      const bersih = nilai.trim();
      if (!/^[+-]?\d+$/.test(bersih)) {
        throw new Error(`For input string: "${bersih}"`);
      }
      return Number(bersih);
    } catch {
      console.log(
        `[CSV-WARN] Nilai angka transaksi tidak valid ('${nilai}'); memakai nilai bawaan ${nilaiBawaan}.`
      );
      return nilaiBawaan;
    }
  }

  private perluTulisHeader(pathBerkas: string): boolean {
    return !fs.existsSync(pathBerkas) || fs.statSync(pathBerkas).size === 0;
  }

  public simpanTransaksi(trx: Transaksi): void {
    if (!trx) {
      return;
    }
    const headerBaru = this.perluTulisHeader(this.pathHeaderCsv);
    const detailBaru = this.perluTulisHeader(this.pathDetailCsv);

    try {
      const p = trx.getPelanggan();
      const idPelanggan = p !== null ? p.getIdPelanggan() : "-";
      const namaPelanggan = p !== null ? p.getNamaPelanggan() : "-";
      const namaPromo = trx.getStrategiPromo() !== null
        ? trx.getStrategiPromo().getNamaPromo()
        : "Tanpa Promo";

      const outHdr: string[] = [];
      if (headerBaru) {
        outHdr.push(CsvTransaksiDao.HEADER_RIWAYAT_CSV);
      }
      outHdr.push(
        `${CsvTransaksiDao.bersihkanTeksCsv(trx.getNoTransaksi())};`
        + `${CsvTransaksiDao.bersihkanTeksCsv(Transaksi.WAKTU_TRANSAKSI_DEFAULT)};`
        + `${CsvTransaksiDao.bersihkanTeksCsv(idPelanggan)};`
        + `${CsvTransaksiDao.bersihkanTeksCsv(namaPelanggan)};`
        + `${trx.hitungTotalTagihan()};`
        + `${CsvTransaksiDao.bersihkanTeksCsv(namaPromo)};`
        + `${trx.getPotonganPromo()};`
        + `${trx.getPoinDitukar()};`
        + `${trx.getPotonganPoin()};`
        + `${trx.hitungTotalAkhir()};`
        + `${trx.getUangBayar()};`
        + `${trx.hitungKembalian()};`
        + `${trx.getPoinDidapat()}`
      );
      fs.appendFileSync(this.pathHeaderCsv, outHdr.join("\n") + "\n", "utf8");
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[PERINGATAN] Gagal menulis header transaksi ke '${this.pathHeaderCsv}': ${pesan}`);
      return;
    }

    let jumlahBarisDetail = 0;
    try {
      const outDet: string[] = [];
      if (detailBaru) {
        outDet.push(CsvTransaksiDao.HEADER_DETAIL_CSV);
      }
      for (const item of trx.getDaftarItem()) {
        if (!item || !item.getBarang()) {
          continue;
        }
        const b = item.getBarang();
        outDet.push(
          `${CsvTransaksiDao.bersihkanTeksCsv(trx.getNoTransaksi())};`
          + `${CsvTransaksiDao.bersihkanTeksCsv(b.getKode())};`
          + `${CsvTransaksiDao.bersihkanTeksCsv(b.getNama())};`
          + `${item.getKuantitas()};`
          + `${b.hitungHargaJual()};`
          + `${item.hitungSubtotal()}`
        );
        jumlahBarisDetail++;
      }
      fs.appendFileSync(this.pathDetailCsv, outDet.join("\n") + "\n", "utf8");
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[PERINGATAN] Gagal menulis detail item ke '${this.pathDetailCsv}': ${pesan}`);
      return;
    }

    console.log(
      `[DAO] Transaksi ${trx.getNoTransaksi()} (${jumlahBarisDetail} baris detail) disimpan ke `
      + `${this.pathHeaderCsv} & ${this.pathDetailCsv}.`
    );
  }

  public hitungJumlahTransaksiTersimpan(): number {
    if (!fs.existsSync(this.pathHeaderCsv) || fs.statSync(this.pathHeaderCsv).size === 0) {
      return 0;
    }
    let jumlah = 0;
    try {
      const isi = fs.readFileSync(this.pathHeaderCsv, "utf8");
      const barisList = isi.split(/\r?\n/);
      for (let idx = 0; idx < barisList.length; idx++) {
        let baris = barisList[idx];
        if (idx === 0 && baris.startsWith("\uFEFF")) {
          baris = baris.slice(1);
        }
        const bersih = baris.trim();
        if (bersih.length === 0 || bersih.startsWith("no_transaksi;")) {
          continue;
        }
        jumlah++;
      }
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[PERINGATAN] Gagal menghitung transaksi dari '${this.pathHeaderCsv}': ${pesan}`);
      return 0;
    }
    return jumlah;
  }

  public muatRingkasanRiwayat(): string[] {
    const ringkasan: string[] = [];
    if (!fs.existsSync(this.pathHeaderCsv) || fs.statSync(this.pathHeaderCsv).size === 0) {
      return ringkasan;
    }
    try {
      const isi = fs.readFileSync(this.pathHeaderCsv, "utf8");
      const barisList = isi.split(/\r?\n/);
      for (let idx = 0; idx < barisList.length; idx++) {
        let baris = barisList[idx];
        if (idx === 0 && baris.startsWith("\uFEFF")) {
          baris = baris.slice(1);
        }
        const bersih = baris.trim();
        if (bersih.length === 0 || bersih.startsWith("no_transaksi;")) {
          continue;
        }
        const kolom = bersih.split(";");
        if (kolom.length < 13) {
          continue;
        }
        const noTrx = kolom[0].trim();
        const waktu = kolom[1].trim();
        const idPlg = kolom[2].trim();
        const namaPlg = kolom[3].trim();
        const namaPromo = kolom[5].trim();
        const potPromo = CsvTransaksiDao.parseIntAman(kolom[6], 0);
        const poinTukar = CsvTransaksiDao.parseIntAman(kolom[7], 0);
        const totalAkhir = CsvTransaksiDao.parseIntAman(kolom[9], 0);
        const poinDapat = CsvTransaksiDao.parseIntAman(kolom[12], 0);

        ringkasan.push(
          `[${noTrx} | ${waktu}] ${namaPlg} (${idPlg})`
          + ` | Akhir: Rp ${Barang.formatRupiah(totalAkhir)}`
          + ` | Promo: ${namaPromo} (-Rp ${Barang.formatRupiah(potPromo)})`
          + ` | Redeem: ${poinTukar} pt | Poin: +${poinDapat}`
        );
      }
    } catch (e: unknown) {
      const pesan = e instanceof Error ? e.message : String(e);
      console.log(`[PERINGATAN] Gagal memuat riwayat dari '${this.pathHeaderCsv}': ${pesan}`);
    }
    return ringkasan;
  }
}

// ============================================================================
// KASIR CONTROLLER (INTEGRASI REPOSITORY, DAO, & INPUT GUARD TRY-CATCH)
// ============================================================================

class Kasir {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM   = "Versi 3f10";
  private static readonly namaMahasiswa   = "Budi Santoso";
  private static readonly npmMahasiswa    = "22081010099";
  private static readonly kelasMahasiswa  = "IF-26-PBO";

  private static readonly INPUT_VALID   = 1;
  private static readonly INPUT_INVALID = 0;
  private static readonly INPUT_EOF     = -1;

  private readonly prefixTransaksi: string;
  private readonly barangRepo: BarangRepository;
  private readonly pelangganRepo: PelangganRepository;
  private readonly transaksiDao: TransaksiDao;
  private etalase: Barang[] = [];
  private daftarPelanggan: Pelanggan[] = [];
  private daftarPromo: StrategiPromo[] = [];
  private readonly riwayatTransaksi: Transaksi[] = [];
  private totalPelangganTerlayani = 0;
  private totalOmsetShift = 0;
  private readonly tokenMasukan: string[];
  private indeksToken = 0;

  public constructor(
    prefixTransaksi: string,
    barangRepo?: BarangRepository | null,
    pelangganRepo?: PelangganRepository | null,
    transaksiDao?: TransaksiDao | null
  ) {
    this.prefixTransaksi = prefixTransaksi;
    this.barangRepo = barangRepo ?? new CsvBarangRepository();
    this.pelangganRepo = pelangganRepo ?? new CsvPelangganRepository();
    this.transaksiDao = transaksiDao ?? new CsvTransaksiDao();
    const raw = fs.readFileSync(0, "utf8");
    this.tokenMasukan = raw.trim().length > 0 ? raw.trim().split(/\s+/) : [];
    this.inisialisasi();
  }

  private inisialisasi(): void {
    this.etalase = [...this.barangRepo.muatSemua()];
    this.daftarPelanggan = [...this.pelangganRepo.muatSemua()];
    this.inisialisasiPromo();
  }

  private inisialisasiPromo(): void {
    this.daftarPromo = [
      new PromoNormal(),
      new PromoJumatBerkah(),
      new PromoHariRaya(),
      new PromoBundling(),
    ];
  }

  public cetakDokumenCetakable(objekCetak: Cetakable | null): void {
    if (objekCetak !== null) {
      objekCetak.cetakKeKonsol();
    }
  }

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
    try {
      if (!/^[+-]?\d+$/.test(teks)) {
        throw new Error(`Input non-numerik: '${teks}'`);
      }
      const parsed = Number(teks);
      if (!Number.isSafeInteger(parsed) || parsed < -2147483648 || parsed > 2147483647) {
        throw new RangeError(`Input di luar rentang integer 32-bit: '${teks}'`);
      }
      return { status: Kasir.INPUT_VALID, nilai: parsed };
    } catch (e: unknown) {
      // Catatan: seluruh stdin dibaca sekaligus ke tokenMasukan (stream-token),
      // sehingga hanya token invalid saat ini yang dikonsumsi.
      const detail = e instanceof Error ? ` (${e.message})` : "";
      console.log(`[GALAT] Input harus berupa bilangan bulat yang valid${detail}!`);
      return { status: Kasir.INPUT_INVALID, nilai: 0 };
    }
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
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f10)");
    console.log("     PBO ENGINE: STANDARD TRY-CATCH-FINALLY & RECOVERY I/O BERKAS CSV");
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
    const jumlahTersimpan = this.transaksiDao.hitungJumlahTransaksiTersimpan();
    console.log(
      `[DAO INIT] Jumlah transaksi tersimpan di disk: ${jumlahTersimpan}`
      + ` | Nomor nota berikutnya: ${this.buatNomorTransaksi(jumlahTersimpan + 1)}`
    );
  }

  public tampilkanFooterProgram(): void {
    this.cetakGarisPemisah("=", 82);
    console.log("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
    console.log("         Program Kasir 3f10 Selesai Dieksekusi dengan Bersih & Tertib.");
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
    process.stdout.write("Masukkan Kode SKU Barang (misal BRG10): ");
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
    const kodeNota = this.buatNomorTransaksi(noUrutTransaksi);
    console.log(`\n>>> MEMULAI TRANSAKSI KONSUMEN #${noUrutTransaksi} [${kodeNota}] <<<`);
    const pelangganDipilih = this.pilihPelanggan();
    if (pelangganDipilih === null) {
      return 0;
    }
    console.log(`[INFO] Melayani: ${pelangganDipilih.formatTeksCetak()}`);

    const trx = new Transaksi(kodeNota, pelangganDipilih);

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

    // Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
    this.barangRepo.simpanSemua(this.etalase);
    this.pelangganRepo.simpanSemua(this.daftarPelanggan);
    this.transaksiDao.simpanTransaksi(trx);

    return trx.hitungTotalAkhir();
  }

  public tampilkanRekapitulasiShift(): void {
    console.log();
    this.cetakGarisPemisah("=", 82);
    console.log("   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO (TRY-CATCH-FINALLY)");
    this.cetakGarisPemisah("=", 82);
    console.log(`Total Pelanggan Terlayani : ${this.totalPelangganTerlayani} Orang`);
    console.log(`Total Omset Penjualan     : Rp ${Barang.formatRupiah(this.totalOmsetShift)}`);

    console.log("\nRINGKASAN TRANSAKSI SHIFT AKTIF:");
    let totalDiskonShift = 0;
    for (const t of this.riwayatTransaksi) {
      console.log(` - ${t.formatTeksCetak()}`);
      totalDiskonShift += t.hitungNominalDiskon();
    }
    console.log(`Total Diskon Transaksi Shift   : Rp ${Barang.formatRupiah(totalDiskonShift)}`);
    console.log(
      `Potensi Diskon Unit Etalase    : Rp ${Barang.formatRupiah(this.hitungTotalPotensiDiskonEtalase())}`
    );

    const historiTersimpan = this.transaksiDao.muatRingkasanRiwayat();
    console.log(`\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO (${historiTersimpan.length} Faktur):`);
    for (const barisRiwayat of historiTersimpan) {
      console.log(` * ${barisRiwayat}`);
    }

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
      const noUrutBerikutnya = this.transaksiDao.hitungJumlahTransaksiTersimpan() + 1;
      this.totalPelangganTerlayani++;
      this.totalOmsetShift += this.prosesSatuPelanggan(noUrutBerikutnya);
    } while (this.konfirmasiLanjutSesi());
    this.tampilkanRekapitulasiShift();
    this.tampilkanFooterProgram();
  }
}

function main(): void {
  const barangRepo: BarangRepository = new CsvBarangRepository("katalog_3f10.csv");
  const pelangganRepo: PelangganRepository = new CsvPelangganRepository("pelanggan_3f10.csv");
  const transaksiDao: TransaksiDao = new CsvTransaksiDao("riwayat_transaksi_3f10.csv", "detail_item_3f10.csv");
  const kasir = new Kasir("TRX261201-", barangRepo, pelangganRepo, transaksiDao);
  kasir.jalankanShift();
}

main();
// endregion

// region LAMPIRAN FOOTER CATATAN TEKNIS
/**
 * ============================================================================
 * LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3f10 TYPESCRIPT
 * ============================================================================
 * 1. Urutan Eksekusi `try`, `catch`, dan `finally`:
 *    - TypeScript/JavaScript menjalankan isi `try` dari atas ke bawah. Begitu
 *      satu error dilempar (`throw`), sisa baris di dalam `try` dilewati dan
 *      kendali langsung berpindah ke blok `catch`.
 *    - Setelah `try` selesai normal maupun sesudah `catch` selesai ditangani,
 *      blok `finally` dijamin selalu dijalankan. Di `CsvBarangRepository.muatSemua()`,
 *      `finally` menjaga agar `fs.closeSync(fd)` selalu terpanggil bila `fd !== null`.
 *
 * 2. Parsing Angka Ketat vs `Number.parseInt()`:
 *    - `Number.parseInt("12abc", 10)` di JavaScript mengembalikan `12` secara
 *      diam-diam sehingga baris korup bisa lolos tanpa ketahuan.
 *    - Pada `3f10`, kita memeriksa pola `/^[+-]?\d+$/` dan rentang integer
 *      sebelum mengonversi agar input atau kolom rusak benar-benar memicu
 *      blok `catch` (`[GALAT]` di terminal atau `[CSV-WARN]` di loader CSV).
 *
 * 3. Isolasi Error per Baris CSV (Inner `try-catch`):
 *    - Menaruh loop pembacaan CSV di luar inner `try-catch` membuat satu baris
 *      rusak saja menggagalkan seluruh sisa baris valid di bawahnya.
 *    - Dengan inner `try-catch`, baris rusak dilewati sambil mencatat nomor
 *      barisnya (`[CSV-WARN]`), sementara produk valid tetap dimuat ke etalase.
 *
 * 4. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Menulis empty catch block (`catch {}`): menyembunyikan bug sehingga
 *      aplikasi tampak baik-baik saja padahal berkas hilang atau data rusak.
 *    - Lupa memeriksa `if (fd !== null)` sebelum memanggil `fs.closeSync(fd)`
 *      di dalam blok `finally` saat berkas gagal dibuka (`ENOENT`).
 * ============================================================================
 */
// endregion
