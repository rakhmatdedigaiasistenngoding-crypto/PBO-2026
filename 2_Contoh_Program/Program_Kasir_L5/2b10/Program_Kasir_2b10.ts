/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi TypeScript
 * Bahasa       : TypeScript (Node.js + tsx v4 - Strict Static Typing)
 * Target UI    : React / React Native / Electron (Web, Mobile, & Desktop POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
 * Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
 * & Persistensi Data) dengan memisahkan data produk dari logika program:
 * 1. Pemisahan Logika & Data (Separation of Concerns):
 *    Data master barang tidak lagi di-hardcode di dalam main(). Seluruh daftar
 *    produk dibaca dari berkas eksternal 'katalog_master.csv'.
 * 2. Ingesti & Deserialisasi Berkas CSV via muatKatalogDariCSV():
 *    Program membuka berkas teks CSV melalui modul `node:fs`, melewati baris
 *    header, memecah token pemisah koma (','), membersihkan karakter CRLF,
 *    serta mengonversi teks harga & stok menjadi number integer secara aman.
 * 3. Defensive File Guarding & Graceful Termination:
 *    Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
 *    pesan [GALAT FATAL] secara ramah dan menyetel `process.exitCode = 1`.
 * 4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
 *    Alur transaksi kasir, validasi stok real-time, mutasi stok di RAM, dan
 *    rekapitulasi shift tetap berjalan utuh dengan main() <= 35 baris.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Microsoft TypeScript & Airbnb Style Guide menganjurkan:
 *   * camelCase        -> nama fungsi, parameter, & variabel lokal (muatKatalogDariCSV)
 *   * UPPER_SNAKE_CASE -> konstanta konfigurasi/kapasitas (KAPASITAS_MAKSIMAL)
 *   * PascalCase       -> nama Interface / Type / Class (belum dipakai di 2b10
 *     karena masih menerapkan paradigma Prosedural Modular + Array Paralel).
 * - Catatan Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) memakai camelCase agar konsisten sebagai
 *   template lintas 9 bahasa sekaligus serasi dengan konvensi JavaScript/TS.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Jika C++ memakai `cout <<` & `cin >>` secara sinkron di <iostream>,
 *   TypeScript di Node.js memakai `process.stdout.write()` dan modul asinkron
 *   `node:readline/promises` (`await`) di dalam `main()`, tanpa pembungkus class.
 * - Jika C++ memakai `ifstream` + `stringstream` + `stoi`, TypeScript memakai
 *   `fs.readFileSync(..., 'utf8')` + `split('\n')` + `split(',')` + `Number()`.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
 * dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
 * memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
 * atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
 * diskon paritas NPM, format Rupiah, dan audit stok kritis.
 * ============================================================================
 */

import * as fs from 'node:fs'; // [BARU V2b10] Modul sistem berkas Node.js untuk membaca file CSV eksternal
import * as readline from 'node:readline/promises'; // Antarmuka input baris terminal berbasis Promise (async/await)
import { stdin as input } from 'node:process';

// ============================================================================
// IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
// ============================================================================
const namaPengembang: string = 'Rakhmat Dedi G';
const namaMahasiswa: string = 'Budi Santoso';
const npmMahasiswa: string = '22081010099';
const kelasMahasiswa: string = 'IF-26-PBO';
const versiProgram: string = 'Versi 2b10';

// Stream antarmuka terminal tanpa output-echo agar stdout bersih identik C++
const rl: readline.Interface = readline.createInterface({ input, terminal: false });
const lineIterator: AsyncIterator<string> = rl[Symbol.asyncIterator]();

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
// ============================================================================

/**
 * Prosedur cetakGarisPemisah
 * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
 */
function cetakGarisPemisah(karakter: string, panjang: number): void {
  process.stdout.write(`${karakter.repeat(panjang)}\n`);
}

/**
 * Prosedur tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta watermark.
 */
function tampilkanHeaderProgram(): void {
  cetakGarisPemisah('=', 80);
  process.stdout.write('           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA\n');
  process.stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n');
  process.stdout.write('       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write(`MODUL PEMBELAJARAN : ${versiProgram} (Ingesti Master Katalog CSV & Clean Main)\n`);
  process.stdout.write(`PENGEMBANG SISTEM  : ${namaPengembang}\n`);
  process.stdout.write(`OPERATOR MAHASISWA : ${namaMahasiswa} | NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa}\n`);
  cetakGarisPemisah('-', 80);
}

/**
 * Prosedur tampilkanFooterProgram
 * Mencetak informasi penutup resmi dan watermark identitas di akhir program.
 */
function tampilkanFooterProgram(): void {
  cetakGarisPemisah('=', 80);
  process.stdout.write('           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP\n');
  process.stdout.write('      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write(`Versi Modul : ${versiProgram} | Pengembang: ${namaPengembang}\n`);
  process.stdout.write(`Mahasiswa   : ${namaMahasiswa} (NPM: ${npmMahasiswa} | Kelas: ${kelasMahasiswa})\n`);
  process.stdout.write('Status      : Shift Kasir Selesai & Database Buffer Dikosongkan\n');
  cetakGarisPemisah('=', 80);
}

/**
 * Prosedur tampilkanEtalase
 * Menampilkan daftar produk aktif hasil pembacaan CSV dalam tabel 6 kolom.
 * String.padEnd/padStart di TS/JS adalah padanan `left/right` + `setw()` C++.
 */
function tampilkanEtalase(
  kode: string[],
  nama: string[],
  kategori: string[],
  harga: number[],
  stok: number[],
  jumlahMaster: number,
): void {
  process.stdout.write('\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write('            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(
    `${'No'.padEnd(4)}` +
      `${'Kode'.padEnd(9)}` +
      `${'Nama Produk'.padEnd(34)}` +
      `${'Kategori'.padEnd(16)}` +
      `${'Stok'.padStart(6)}` +
      `${'Harga (Rp)'.padStart(11)}\n`,
  );
  cetakGarisPemisah('-', 80);

  for (let i = 0; i < jumlahMaster; i++) {
    process.stdout.write(
      `${String(i + 1).padEnd(4)}` +
        `${kode[i].padEnd(9)}` +
        `${nama[i].padEnd(34)}` +
        `${kategori[i].padEnd(16)}` +
        `${String(stok[i]).padStart(6)}` +
        `${String(harga[i]).padStart(11)}\n`,
    );
  }
  cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
// ============================================================================

/**
 * Fungsi trimTeks
 * Menghapus spasi, tabulasi, dan carriage return ('\r' dari format CRLF).
 */
function trimTeks(teks: string): string {
  return teks.trim();
}

/**
 * Fungsi parseIntegerKetat
 * Mengonversi token teks menjadi integer secara ketat (menolak teks seperti "12abc").
 */
function parseIntegerKetat(teks: string): number | null {
  const bersih = trimTeks(teks);
  if (!/^[+-]?\d+$/.test(bersih)) {
    return null;
  }
  const angka = Number.parseInt(bersih, 10);
  return Number.isSafeInteger(angka) ? angka : null;
}

/**
 * Fungsi muatKatalogDariCSV
 * Membuka berkas CSV, melewati header, memecah 5 kolom per baris, lalu
 * mengisi array paralel di RAM. Mengembalikan -1 jika file hilang, 0 jika kosong.
 */
function muatKatalogDariCSV(
  namaBerkas: string,
  kode: string[],
  nama: string[],
  kategori: string[],
  harga: number[],
  stok: number[],
  kapasitasMaksimal: number,
): number {
  if (!fs.existsSync(namaBerkas)) {
    return -1; // [BARU V2b10] Defensive File Guarding: berkas master tidak ada di disk
  }

  let isiBerkas: string;
  try {
    isiBerkas = fs.readFileSync(namaBerkas, 'utf8'); // [BARU V2b10] Membaca seluruh isi berkas CSV ke string UTF-8
  } catch {
    return -1; // Gagal membuka/membaca berkas
  }

  if (isiBerkas.length === 0) {
    return 0; // Berkas benar-benar kosong (0 byte)
  }

  // Pecah teks per baris (mendukung akhir baris Windows \r\n maupun Unix \n)
  const daftarBaris: string[] = isiBerkas.split(/\r?\n/);
  let jumlahTerbaca = 0;

  // Mulai dari indeks 1 untuk melewati baris header ("kode,nama,kategori,harga,stok")
  for (let i = 1; i < daftarBaris.length && jumlahTerbaca < kapasitasMaksimal; i++) {
    const barisBersih = trimTeks(daftarBaris[i]);
    if (barisBersih.length === 0) {
      continue;
    }

    const tokens: string[] = barisBersih.split(','); // [BARU V2b10] Pecah kolom CSV berdasar delimiter koma
    if (tokens.length < 5) {
      continue;
    }

    const nilaiHarga = parseIntegerKetat(tokens[3]);
    const nilaiStok = parseIntegerKetat(tokens[4]);
    if (nilaiHarga === null || nilaiStok === null) {
      continue; // Lewati baris rusak tanpa menjatuhkan runtime
    }

    kode[jumlahTerbaca] = trimTeks(tokens[0]);
    nama[jumlahTerbaca] = trimTeks(tokens[1]);
    kategori[jumlahTerbaca] = trimTeks(tokens[2]);
    harga[jumlahTerbaca] = nilaiHarga;
    stok[jumlahTerbaca] = nilaiStok;
    jumlahTerbaca++;
  }

  return jumlahTerbaca;
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
// ============================================================================

function hitungSubtotal(harga: number, kuantitas: number): number {
  return harga * kuantitas;
}

function hitungKembalian(totalTagihan: number, uangBayar: number): number {
  return uangBayar - totalTagihan;
}

function dapatkanWaktuSistem(): string {
  return '16-11-2026 10:30:00';
}

/**
 * Fungsi buatNomorTransaksi
 * Membentuk ID struk TRX-DDMM-XXX dengan padStart(3, '0') agar rapi & aman.
 */
function buatNomorTransaksi(waktuTransaksi: string, noPelanggan: number): string {
  const tanggal = waktuTransaksi.slice(0, 2);
  const bulan = waktuTransaksi.slice(3, 5);
  const urut = String(noPelanggan).padStart(3, '0');
  return `TRX-${tanggal}${bulan}-${urut}`;
}

function isPilihanValid(pilihan: number, jumlahMaster: number): boolean {
  return pilihan >= 1 && pilihan <= jumlahMaster;
}

function isKuantitasValid(kuantitas: number): boolean {
  return kuantitas > 0;
}

function isStokCukup(stokTersedia: number, kuantitasBeli: number): boolean {
  return kuantitasBeli <= stokTersedia;
}

function isUangKurang(totalTagihan: number, uangBayar: number): boolean {
  return uangBayar < totalTagihan;
}

function isKonfirmasiValid(pilihan: number): boolean {
  return pilihan === 0 || pilihan === 1;
}

/**
 * Fungsi bacaBilanganAman
 * Helper input numerik asinkron defensif agar input huruf/EOF tidak merusak alur.
 */
async function bacaBilanganAman(labelPrompt: string, nilaiFallback: number): Promise<number> {
  process.stdout.write(labelPrompt);
  const hasilBaca = await lineIterator.next();
  if (hasilBaca.done || hasilBaca.value === undefined) {
    return nilaiFallback;
  }
  const angka = parseIntegerKetat(hasilBaca.value);
  return angka === null ? nilaiFallback : angka;
}

/**
 * Fungsi mintaKonfirmasiLanjutSesi
 * Meminta konfirmasi kasir (1: Ya / 0: Tutup Kasir) dengan validasi berulang.
 */
async function mintaKonfirmasiLanjutSesi(): Promise<number> {
  let lanjut = -1;
  do {
    lanjut = await bacaBilanganAman('\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ', -1);
    if (!isKonfirmasiValid(lanjut)) {
      process.stdout.write('[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n');
    }
  } while (!isKonfirmasiValid(lanjut));
  return lanjut;
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
// ============================================================================

/**
 * Prosedur kurangiStokMaster
 * Memutasi sisa stok pada array master di RAM secara in-place setelah lunas.
 */
function kurangiStokMaster(
  stokMaster: number[],
  keranjangIndeks: number[],
  keranjangQty: number[],
  jumlahItemKeranjang: number,
): void {
  for (let i = 0; i < jumlahItemKeranjang; i++) {
    const idx = keranjangIndeks[i];
    stokMaster[idx] -= keranjangQty[i];
  }
}

/**
 * Prosedur cetakLaporanRekapitulasi
 * Mencetak laporan penutupan shift kasir, total omset, serta audit stok akhir.
 */
function cetakLaporanRekapitulasi(
  totalPelanggan: number,
  totalOmset: number,
  waktuTutup: string,
  kode: string[],
  nama: string[],
  stok: number[],
  jumlahMaster: number,
): void {
  process.stdout.write('\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write('           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR\n');
  process.stdout.write('       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write(`${'Waktu Penutupan Kasir'.padEnd(35)}: ${waktuTutup} WIB\n`);
  process.stdout.write(`${'Operator Kasir Bertugas'.padEnd(35)}: ${namaMahasiswa} (NPM: ${npmMahasiswa})\n`);
  process.stdout.write(`${'Total Pelanggan Dilayani'.padEnd(35)}: ${totalPelanggan} Orang\n`);
  process.stdout.write(`${'Total Omset Penjualan Bersih'.padEnd(35)}: Rp ${totalOmset}\n`);
  cetakGarisPemisah('-', 80);
  // Math.trunc memastikan pembagian bulat integer (tidak ada angka desimal seperti C++ int/int)
  const rataRata = totalPelanggan > 0 ? Math.trunc(totalOmset / totalPelanggan) : 0;
  process.stdout.write(`${'Rata-rata Transaksi / Pelanggan'.padEnd(35)}: Rp ${rataRata}\n`);
  process.stdout.write(`${'Status Kas Laci Transaksi'.padEnd(35)}: BALANCE / COCOK SESUAI SISTEM\n`);
  cetakGarisPemisah('-', 80);
  process.stdout.write('AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:\n');
  for (let i = 0; i < jumlahMaster; i++) {
    process.stdout.write(`- ${kode[i]}: ${nama[i].padEnd(30)} : Sisa ${stok[i]} unit`);
    if (stok[i] <= 10) {
      process.stdout.write(' [STATUS: STOK KRITIS!]');
    }
    process.stdout.write('\n');
  }
  cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
// ============================================================================

/**
 * Fungsi layaniTransaksiPelanggan
 * Mengelola satu siklus transaksi konsumen dari pilih barang hingga cetak struk.
 */
async function layaniTransaksiPelanggan(
  noPelanggan: number,
  kode: string[],
  nama: string[],
  kategori: string[],
  harga: number[],
  stok: number[],
  jumlahMaster: number,
): Promise<number> {
  process.stdout.write('\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write(`                   PELAYANAN TRANSAKSI KONSUMEN #${noPelanggan}\n`);
  cetakGarisPemisah('=', 80);

  const KAPASITAS_KERANJANG = 10;
  const keranjangIndeks: number[] = new Array<number>(KAPASITAS_KERANJANG).fill(0);
  const keranjangQty: number[] = new Array<number>(KAPASITAS_KERANJANG).fill(0);
  const keranjangSubtotal: number[] = new Array<number>(KAPASITAS_KERANJANG).fill(0);
  let jumlahItemKeranjang = 0;
  let tambahBarangLagi = 1;

  do {
    tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

    let pilihanNomor = 0;
    do {
      pilihanNomor = await bacaBilanganAman(`Pilih Nomor Barang (1 - ${jumlahMaster}): `, -1);
      if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
        process.stdout.write('[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.\n');
      }
    } while (!isPilihanValid(pilihanNomor, jumlahMaster));

    const idx = pilihanNomor - 1;

    let kuantitasBeli = 0;
    do {
      kuantitasBeli = await bacaBilanganAman('Masukkan Kuantitas Pembelian (unit > 0): ', -1);
      if (!isKuantitasValid(kuantitasBeli)) {
        process.stdout.write('[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.\n');
      } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
        process.stdout.write(`[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idx]} unit. Silakan ulangi.\n`);
      }
    } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

    const subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
    keranjangIndeks[jumlahItemKeranjang] = idx;
    keranjangQty[jumlahItemKeranjang] = kuantitasBeli;
    keranjangSubtotal[jumlahItemKeranjang] = subtotal;
    jumlahItemKeranjang++;

    process.stdout.write(`>> ${nama[idx]} (${kuantitasBeli} unit) berhasil ditambahkan ke keranjang.\n`);

    if (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
      do {
        tambahBarangLagi = await bacaBilanganAman('\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ', -1);
        if (!isKonfirmasiValid(tambahBarangLagi)) {
          process.stdout.write('[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).\n');
        }
      } while (!isKonfirmasiValid(tambahBarangLagi));
    } else {
      process.stdout.write('\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).\n');
      tambahBarangLagi = 0;
    }
  } while (tambahBarangLagi === 1);

  let totalTagihanBersih = 0;
  for (let i = 0; i < jumlahItemKeranjang; i++) {
    totalTagihanBersih += keranjangSubtotal[i];
  }

  process.stdout.write('\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(`TOTAL TAGIHAN BELANJA PELANGGAN #${noPelanggan} : Rp ${totalTagihanBersih}\n`);
  cetakGarisPemisah('-', 80);

  let uangBayar = 0;
  do {
    uangBayar = await bacaBilanganAman('Masukkan Nominal Uang Bayar Tunai (Rp): ', 0);
    if (isUangKurang(totalTagihanBersih, uangBayar)) {
      const selisihKurang = totalTagihanBersih - uangBayar;
      process.stdout.write(`[PERINGATAN] Uang pembayaran kurang sebesar Rp ${selisihKurang}! Transaksi belum dapat diselesaikan.\n`);
    }
  } while (isUangKurang(totalTagihanBersih, uangBayar));

  const uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
  kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

  const waktuTransaksi = dapatkanWaktuSistem();
  const nomorTransaksi = buatNomorTransaksi(waktuTransaksi, noPelanggan);

  process.stdout.write('\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write('                    STRUK BELANJA WARUNG MAKMUR JAYA\n');
  process.stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n');
  process.stdout.write('       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(`${'No. Transaksi'.padEnd(20)}: ${nomorTransaksi}\n`);
  process.stdout.write(`${'Waktu Transaksi'.padEnd(20)}: ${waktuTransaksi} WIB\n`);
  process.stdout.write(`${'Kasir Melayani'.padEnd(20)}: ${namaMahasiswa} (NPM: ${npmMahasiswa})\n`);
  cetakGarisPemisah('-', 80);
  process.stdout.write(
    `${'No'.padEnd(4)}` +
      `${'Nama Barang'.padEnd(35)}` +
      `${'Qty'.padEnd(8)}` +
      `${'Harga (Rp)'.padEnd(14)}` +
      `${'Subtotal (Rp)'.padStart(17)}\n`,
  );
  cetakGarisPemisah('-', 80);

  for (let i = 0; i < jumlahItemKeranjang; i++) {
    const idx = keranjangIndeks[i];
    process.stdout.write(
      `${String(i + 1).padEnd(4)}` +
        `${nama[idx].padEnd(35)}` +
        `${String(keranjangQty[i]).padEnd(8)}` +
        `${String(harga[idx]).padEnd(14)}` +
        `${String(keranjangSubtotal[i]).padStart(17)}\n`,
    );
  }

  cetakGarisPemisah('-', 80);
  process.stdout.write(`${'TOTAL TAGIHAN BERSIH'.padEnd(61)}${String(totalTagihanBersih).padStart(17)}\n`);
  process.stdout.write(`${'UANG BAYAR TUNAI'.padEnd(61)}${String(uangBayar).padStart(17)}\n`);
  process.stdout.write(`${'UANG KEMBALIAN'.padEnd(61)}${String(uangKembalian).padStart(17)}\n`);
  cetakGarisPemisah('=', 80);
  process.stdout.write('INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:\n');
  process.stdout.write('1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).\n');
  process.stdout.write('2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.\n');
  process.stdout.write('3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.\n');
  cetakGarisPemisah('=', 80);

  return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
// ============================================================================

async function main(): Promise<void> {
  const KAPASITAS_MAKSIMAL = 20;
  const kodeBarang: string[] = new Array<string>(KAPASITAS_MAKSIMAL).fill('');
  const namaBarang: string[] = new Array<string>(KAPASITAS_MAKSIMAL).fill('');
  const kategoriBarang: string[] = new Array<string>(KAPASITAS_MAKSIMAL).fill('');
  const hargaBarang: number[] = new Array<number>(KAPASITAS_MAKSIMAL).fill(0);
  const stokBarang: number[] = new Array<number>(KAPASITAS_MAKSIMAL).fill(0);
  const NAMA_BERKAS_CSV = 'katalog_master.csv';
  try {
    tampilkanHeaderProgram();
    process.stdout.write(`[INFO SISTEM] Membuka berkas master: ${NAMA_BERKAS_CSV} ...\n`);
    const jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_CSV, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, KAPASITAS_MAKSIMAL);
    if (jumlahMaster <= 0) {
      process.stdout.write(`[GALAT FATAL] Berkas '${NAMA_BERKAS_CSV}' tidak ditemukan atau kosong!\n`);
      tampilkanFooterProgram();
      process.exitCode = 1; // [BARU V2b10] Sinyal exit non-zero tertib tanpa memutus flush stdout
      return;
    }
    process.stdout.write(`[INFO SISTEM] Berhasil memuat ${jumlahMaster} produk aktif ke dalam memori kerja (RAM).\n`);
    let totalPelangganDilayani = 0;
    let totalOmsetHarian = 0;
    let lanjutSesiKasir = 1;
    do {
      totalPelangganDilayani++;
      totalOmsetHarian += await layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, jumlahMaster);
      lanjutSesiKasir = await mintaKonfirmasiLanjutSesi();
    } while (lanjutSesiKasir === 1);
    cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, jumlahMaster);
    tampilkanFooterProgram();
  } finally {
    rl.close();
  }
}

main().catch((err: unknown) => {
  console.error('[GALAT TAK TERDUGA]', err);
  rl.close();
  process.exitCode = 1;
});

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
 *    [Titik Masuk: main() -> Promise<void>]
 *          |
 *          +--> Alokasi Buffer Array RAM (kode, nama, kategori, harga, stok)
 *          +--> tampilkanHeaderProgram() [Cetak identitas & watermark]
 *          +--> muatKatalogDariCSV('katalog_master.csv', ...)
 *          |         |
 *          |         +--[Berkas Hilang / Kosong (<= 0)]
 *          |         |     +--> Cetak [GALAT FATAL]
 *          |         |     +--> tampilkanFooterProgram()
 *          |         |     +--> process.exitCode = 1 & rl.close() via finally
 *          |         |
 *          |         +--[Sukses (> 0)]
 *          |               +--> Info jumlah produk termuat ke RAM
 *          |               +--> [DO-WHILE MULTI-SESI KASIR]:
 *          |                         +--> await layaniTransaksiPelanggan(...)
 *          |                         |      +--> tampilkanEtalase()
 *          |                         |      +--> Validasi nomor, qty, & stok
 *          |                         |      +--> Validasi pembayaran tunai
 *          |                         |      +--> kurangiStokMaster() in-place
 *          |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
 *          |                         |      +--> RETURN totalTagihanBersih
 *          |                         +--> Akumulasi totalOmsetHarian
 *          |                         +--> await mintaKonfirmasiLanjutSesi()
 *          +--> cetakLaporanRekapitulasi(...) [Audit omset & sisa stok akhir]
 *          +--> tampilkanFooterProgram()
 *          +--> [finally: rl.close() -> exit code 0]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & CATATAN TEKNIS TYPESCRIPT (ATURAN 21):
 *    - `node:fs` (`existsSync`, `readFileSync`):
 *      "fs" adalah singkatan dari File System. Berbeda dari browser yang terisolasi
 *      dari disk lokal demi keamanan, runtime Node.js menyediakan `node:fs` agar
 *      TypeScript bisa membaca berkas CSV dari SSD/Harddisk. `readFileSync(..., 'utf8')`
 *      menghasilkan `string` utuh, mirip membaca penuh isi `ifstream` C++ ke memori.
 *    - Type Safety & `number | null` (Union Types):
 *      TypeScript memeriksa tipe parameter dan nilai kembali sebelum kode berjalan.
 *      Fungsi `parseIntegerKetat()` mengembalikan `number | null` sehingga pemanggil
 *      wajib mengecek `nilaiHarga === null` sebelum memasukkannya ke `number[]`.
 *    - `process.exitCode = 1` vs `process.exit(1)`:
 *      Menyetel `process.exitCode = 1` membiarkan blok `finally` menutup handle
 *      `readline` dan menguras buffer `stdout` sampai tuntas, sedangkan memanggil
 *      `process.exit(1)` secara paksa berisiko memotong output atau melewati `finally`.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai `Number.parseInt('12abc', 10)` Tanpa Regex Guard:
 *      Di JS/TS, `parseInt('12abc', 10)` diam-diam mengembalikan `12`! Gunakan
 *      validasi regex `/^[+-]?\d+$/` agar kolom CSV rusak terdeteksi dengan benar.
 *    - Membiarkan Handle `readline` Terbuka Saat Fatal Error atau Exception:
 *      Jika `rl.close()` lupa dipanggil di `finally` dan `.catch()`, proses Node.js
 *      akan menggantung menunggu input stdin meskipun `main()` sudah selesai.
 *    - Membagi Integer Tanpa `Math.trunc()` saat Menghitung Rata-Rata:
 *      Tipe `number` di JS/TS adalah floating-point 64-bit, sehingga `179000 / 3`
 *      menghasilkan `59666.666...` alih-alih pembagian bulat seperti `int / int` C++.
 *    - Tidak Menangani `\r\n` (CRLF) Saat Memecah Baris CSV:
 *      Jika hanya memakai `.split('\n')` tanpa `\r?` atau `.trim()`, karakter `\r`
 *      dari file Windows menempel di token stok dan menggagalkan konversi angka.
 */
