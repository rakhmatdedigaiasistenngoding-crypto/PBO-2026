/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b20 (TYPESCRIPT)
 * ============================================================================
 * Nama Program  : Program_Kasir_3b20.ts
 * Versi Program : Versi 3b20 (Pewarisan Lanjut: protected & Hierarki Pelanggan)
 *
 * Standar Penamaan Internasional (TypeScript / Airbnb):
 * - Native 'protected' modifier pada TypeScript dicek saat kompilasi (tsc).
 * - Class : PascalCase | Method/Atribut : camelCase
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
  public getJenisSubclass(): string { return "Barang"; }

  public tampilkanBaris(noUrut: number): void {
    console.log(
      `| ${String(noUrut).padStart(2, " ")} | ${this.kode.padEnd(6, " ")} | ${this.nama.padEnd(44, " ")} | ` +
      `${this.kategori.padEnd(18, " ")} | ${this.getJenisSubclass().padEnd(17, " ")} | ` +
      `Rp ${Barang.formatRupiah(this.harga).padStart(9, " ")} | ${String(this.stok).padStart(4, " ")} |`
    );
  }

  public tampilkanDetail(): void {
    console.log(`Kode            : ${this.kode}`);
    console.log(`Nama            : ${this.nama}`);
    console.log(`Kategori        : ${this.kategori}`);
    console.log(`Harga           : Rp ${Barang.formatRupiah(this.harga)} (Stok: ${this.stok})`);
  }
}

class BarangKonsumsi extends Barang {
  private readonly tanggalKadaluarsa: string;

  public constructor(
    kode: string, nama: string, kategori: string,
    harga: number, stok: number, tanggalKadaluarsa: string
  ) {
    super(kode, nama, kategori, harga, stok);
    this.tanggalKadaluarsa = tanggalKadaluarsa;
  }

  public getTanggalKadaluarsa(): string { return this.tanggalKadaluarsa; }

  public isMendekatiKadaluarsa(sisaHariAmbang: number): boolean {
    const m = /^(\d{2})-(\d{2})-(\d{4})$/.exec(this.tanggalKadaluarsa);
    if (!m) return false;
    const tglExp = new Date(Number(m[3]), Number(m[2]) - 1, Number(m[1]));
    if (Number.isNaN(tglExp.getTime())) return false;
    const now = new Date();
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const selisihHari = Math.round((tglExp.getTime() - today.getTime()) / 86400000);
    return selisihHari <= sisaHariAmbang;
  }

  public override getJenisSubclass(): string { return "BarangKonsumsi"; }

  public override tampilkanDetail(): void {
    console.log(`[Konsumsi] ${this.kode} - ${this.nama}`);
    console.log(`Kategori        : ${this.kategori} | Harga: Rp ${Barang.formatRupiah(this.harga)} | Stok: ${this.stok}`);
    console.log(`Tgl. Kadaluarsa : ${this.tanggalKadaluarsa}`);
    if (this.isMendekatiKadaluarsa(30)) {
      console.log("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!");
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
  ) {
    super(kode, nama, kategori, harga, stok);
    this.kondisiKemasan = BarangRumahTangga.isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
  }

  public getKondisiKemasan(): string { return this.kondisiKemasan; }

  public setKondisiKemasan(kondisi: string): void {
    if (BarangRumahTangga.isKondisiValid(kondisi)) this.kondisiKemasan = kondisi;
  }

  public override getJenisSubclass(): string { return "BarangRumahTangga"; }

  public override tampilkanDetail(): void {
    console.log(`[Rumah Tangga] ${this.kode} - ${this.nama}`);
    console.log(`Kategori        : ${this.kategori} | Harga: Rp ${Barang.formatRupiah(this.harga)} | Stok: ${this.stok}`);
    console.log(`Kondisi Kemasan : ${this.kondisiKemasan}`);
  }
}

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

  public constructor(idPelanggan: string, namaPelanggan: string, noMember: string, poinAwal: number) {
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

class ItemBelanja {
  private readonly barang: Barang;
  private readonly kuantitas: number;

  public constructor(barang: Barang, kuantitas: number) {
    this.barang = barang;
    this.kuantitas = Math.max(0, kuantitas);
  }

  public getBarang(): Barang { return this.barang; }
  public getKuantitas(): number { return this.kuantitas; }
  public hitungSubtotal(): number { return this.barang.getHarga() * this.kuantitas; }

  public tampilkanBarisItem(noUrut: number): void {
    console.log(
      `${noUrut}. ${this.barang.getNama().padEnd(44, " ")} x ${String(this.kuantitas).padStart(3, " ")} ` +
      `@ Rp ${Barang.formatRupiah(this.barang.getHarga()).padStart(7, " ")} ` +
      `= Rp ${Barang.formatRupiah(this.hitungSubtotal()).padStart(9, " ")}`
    );
  }
}

class Transaksi {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM = "Versi 3b20";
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

  public tambahItem(barang: Barang, kuantitas: number): boolean {
    if (kuantitas <= 0) return false;
    let totalQty = kuantitas;
    for (const item of this.daftarItem) {
      if (item.getBarang() === barang) totalQty += item.getKuantitas();
    }
    if (!barang.isStokCukup(totalQty)) return false;
    this.daftarItem.push(new ItemBelanja(barang, kuantitas));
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
    console.log("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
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
    console.log("Waktu Transaksi       : 30/11/2026 14:00 WIB");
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
      out.push("Waktu Transaksi       : 30/11/2026 14:00 WIB");
      out.push(`Kasir / Engine        : PBO ${Transaksi.VERSI_PROGRAM} (Pewarisan protected & Hierarki Pelanggan)`);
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
          `Rp ${Barang.formatRupiah(b.getHarga()).padStart(9, " ")} | ` +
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

class Kasir {
  private static readonly NAMA_PENGEMBANG = "Rakhmat Dedi G";
  private static readonly VERSI_PROGRAM = "Versi 3b20";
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

  private inisialisasiKatalog(): void {
    this.etalase = [
      new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK"),
      new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "20-08-2027"),
      new BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 30, "RUSAK_RINGAN"),
      new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "15-12-2026"),
    ];
  }

  private inisialisasiPelanggan(): void {
    this.daftarPelanggan = [
      new PelangganReguler("PLG-01", "Ibu Sari"),
      new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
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

  public tampilkanHeaderProgram(): void {
    console.log("=".repeat(82));
    console.log("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b20)");
    console.log("        PBO ENGINE: PROTECTED & HIERARKI PELANGGAN (REGULER VS MEMBER)");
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
    console.log("         Program Kasir 3b20 Selesai Dieksekusi dengan Bersih & Tertib.");
    console.log(`Pengembang : ${Kasir.NAMA_PENGEMBANG}`);
    console.log(`Mahasiswa  : ${Kasir.namaMahasiswa} | NPM: ${Kasir.npmMahasiswa} | Kelas: ${Kasir.kelasMahasiswa}`);
    console.log(`Versi Program : ${Kasir.VERSI_PROGRAM}`);
    console.log("=".repeat(82));
  }

  public tampilkanDetailKatalog(): void {
    console.log("\nINSPEKSI DETAIL SUBCLASS (AKSES ATRIBUT PROTECTED INDUK):");
    console.log("-".repeat(82));
    for (const b of this.etalase) {
      b.tampilkanDetail();
      console.log("-".repeat(82));
    }
  }

  public tampilkanDaftarPelanggan(): void {
    console.log("\nDAFTAR PELANGGAN TERDAFTAR (HIERARKI PELANGGAN):");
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
    console.log("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
    console.log("-".repeat(118));
    console.log("| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |");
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
      process.stdout.write(`Pilih Nomor Barang (1-${this.etalase.length}) atau 0 untuk Selesai: `);
      const resPil = this.bacaBilanganBulat();
      if (resPil.status === Kasir.INPUT_EOF) return 0;
      if (resPil.status === Kasir.INPUT_INVALID) {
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
      if (resPil.nilai < 1 || resPil.nilai > this.etalase.length) {
        console.log(`[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan ${this.etalase.length}.`);
        continue;
      }
      const target = this.etalase[resPil.nilai - 1];
      process.stdout.write(`Masukkan Kuantitas Beli untuk [${target.getNama()}]: `);
      const resQty = this.bacaBilanganBulat();
      if (resQty.status === Kasir.INPUT_EOF) return 0;
      if (resQty.status === Kasir.INPUT_INVALID || resQty.nilai <= 0) {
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

function main(): void {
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
