/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi TypeScript
 * Bahasa       : TypeScript (Node.js + tsx v4 - Strict Static Typing)
 * Target UI    : React / React Native / Electron (Web, Mobile & Desktop POS)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a21:
 * Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
 * pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
 * menggantikan ekspresi logika mentah yang panjang di dalam main():
 * 1. Pengenalan Fungsi Predikat ('boolean'):
 *    Fungsi yang mengevaluasi kondisi tertentu dan hanya mengembalikan nilai
 *    kebenaran logika: 'true' (benar) atau 'false' (salah).
 * 2. Tiga Fungsi Predikat Baseline Dosen:
 *    a. isPilihanValid(pilihan: number, jumlahMaster: number): boolean
 *       Memastikan nomor produk berada di rentang etalase yang tersedia.
 *    b. isKuantitasValid(kuantitas: number): boolean
 *       Memastikan jumlah pembelian minimal 1 unit.
 *    c. isUangKurang(totalTagihan: number, uangBayar: number): boolean
 *       Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
 * 3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
 *    - Prosedur dekoratif: cetakGarisPemisah, tampilkanHeaderProgram,
 *      tampilkanFooterProgram, tampilkanEtalase (5 kolom).
 *    - Fungsi kalkulasi & waktu: hitungSubtotal, hitungKembalian,
 *      dapatkanWaktuSistem ("16-11-2026 10:30:00").
 * 4. Arsitektur Multi-Session POS: Tetap menggunakan perulangan 'do-while'
 *    untuk melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.
 *
 * 💡 JEMBATAN PEMAHAMAN C++ KE TYPESCRIPT (ATURAN 13):
 * - Output Konsol: 'console.log()' dan 'process.stdout.write()' di Node.js/TS
 *   adalah padanan dari 'cout <<' dan 'endl' di C++, sedangkan 'console.error()'
 *   atau 'process.stderr.write()' adalah padanan dari 'cerr <<'.
 * - Tipe Data Logika & Angka: Di C++, boolean ditulis 'bool' dan bilangan
 *   bulat ditulis 'int'. Di TypeScript, boolean ditulis 'boolean' dan seluruh
 *   angka (bulat maupun desimal) bertipe 'number' (sehingga validasi bilangan
 *   bulat ditangani oleh regex / Number.isInteger).
 * - Paradigma Prosedural vs OOP: Sama seperti C++, file TypeScript ini BELUM
 *   memakai Class OOP; seluruh subprogram di sini adalah Prosedur/Fungsi
 *   independen, bukan Method milik objek.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh acuan dosen ini hanya menampilkan:
 * - Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
 *   non-sekuensial baru.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
 *   mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).
 *
 * ============================================================================
 * 💡 EDUKASI STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - TypeScript / Airbnb)
 * ============================================================================
 * Berdasarkan TypeScript Handbook & Airbnb / MDN JavaScript Style Guide:
 * 1. Fungsi, prosedur, variabel lokal, dan parameter formal menggunakan
 *    'camelCase' (contoh: isPilihanValid, hitungSubtotal, totalTagihanBersih).
 * 2. Khusus fungsi predikat wajib diawali auxiliary verb seperti 'is...',
 *    'has...', atau 'can...' (contoh: isKuantitasValid, isUangKurang).
 * 3. Konstanta global/konfigurasi statis umumnya memakai 'UPPER_SNAKE_CASE'
 *    (contoh: JUMLAH_MASTER, MAX_KERANJANG). Khusus variabel template identitas
 *    wajib Aturan 12 ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa',
 *    'kelasMahasiswa', 'versiProgram') tetap memakai 'camelCase' agar selaras
 *    dengan kontrak lintas bahasa.
 * ============================================================================
 */

import * as readline from 'node:readline'; // Modul bawaan Node.js untuk membaca aliran input baris demi baris dari terminal

// Antarmuka readline global agar dapat ditutup rapi pada blok finally maupun .catch()
const rl: readline.Interface = readline.createInterface({
  input: process.stdin,
});

// Tipe diskriminan hasil pembacaan input terminal agar status EOF, angka valid, dan salah ketik terpisah tegas
type HasilInputAngka =
  | { status: 'ok'; nilai: number }
  | { status: 'invalid' }
  | { status: 'eof' };

// ============================================================================
// DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
// ============================================================================

/**
 * Predikat 1: isPilihanValid
 * Mengecek apakah nomor menu produk masuk rentang 1..jumlahMaster.
 * Return: true jika valid, false jika di luar jangkauan etalase.
 */
function isPilihanValid(pilihan: number, jumlahMaster: number): boolean {
  // Mengembalikan hasil evaluasi logika secara langsung (ringkas & ekspresif)
  return pilihan >= 1 && pilihan <= jumlahMaster;
}

/**
 * Predikat 2: isKuantitasValid
 * Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
 * Return: true jika kuantitas > 0, false jika 0 atau negatif.
 */
function isKuantitasValid(kuantitas: number): boolean {
  return kuantitas > 0;
}

/**
 * Predikat 3: isUangKurang
 * Mengecek apakah nominal uang tunai pelanggan masih di bawah total tagihan.
 * Return: true jika uangBayar < totalTagihan (belum lunas), false jika cukup/lebih.
 */
function isUangKurang(totalTagihan: number, uangBayar: number): boolean {
  return uangBayar < totalTagihan;
}

// ============================================================================
// DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN ('void')
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas visual konsol sesuai karakter dan panjang yang diminta.
 */
function cetakGarisPemisah(karakter: string = '=', panjang: number = 65): void {
  // .repeat() mengulang string sebanyak 'panjang' kali tanpa loop manual
  console.log(karakter.repeat(panjang));
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
 */
function tampilkanHeaderProgram(
  namaPengembang: string,
  namaMahasiswa: string,
  npmMahasiswa: string,
  kelasMahasiswa: string,
  versiProgram: string
): void {
  cetakGarisPemisah('=', 65);
  console.log('             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)');
  console.log('  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding');
  cetakGarisPemisah('=', 65);
  console.log(`Pengembang : ${namaPengembang}`);
  console.log(`Mahasiswa  : ${namaMahasiswa} (NPM: ${npmMahasiswa})`);
  console.log(`Kelas      : ${kelasMahasiswa}`);
  console.log(`Versi      : ${versiProgram} (Baseline Prosedural Menuju PBO)`);
  cetakGarisPemisah('-', 65);
  console.log();
}

/**
 * Prosedur 3: tampilkanFooterProgram
 * Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
 */
function tampilkanFooterProgram(
  namaPengembang: string,
  namaMahasiswa: string,
  npmMahasiswa: string,
  kelasMahasiswa: string,
  versiProgram: string
): void {
  console.log();
  cetakGarisPemisah('=', 65);
  console.log('                  STATUS SESI KASIR TELAH DITUTUP');
  cetakGarisPemisah('=', 65);
  console.log(`Pengembang : ${namaPengembang}`);
  console.log(`Mahasiswa  : ${namaMahasiswa}`);
  console.log(`NPM        : ${npmMahasiswa}`);
  console.log(`Kelas      : ${kelasMahasiswa}`);
  console.log(`Status     : Sesi Shift Kasir Berakhir dengan Aman (${versiProgram})`);
  cetakGarisPemisah('=', 65);
}

/**
 * Prosedur 4: tampilkanEtalase (Katalog Produk 5 Kolom Baseline)
 * Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
 */
function tampilkanEtalase(
  kode: readonly string[],
  nama: readonly string[],
  kategori: readonly string[],
  harga: readonly number[],
  jumlahMaster: number
): void {
  console.log('DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:');
  cetakGarisPemisah('-', 83);
  // padEnd() & padStart() pada String JS/TS menggantikan setw() + left/right di C++
  console.log(
    'No'.padEnd(4) +
      'Kode'.padEnd(10) +
      'Nama Barang'.padEnd(26) +
      'Kategori'.padEnd(20) +
      'Harga Satuan'.padStart(23)
  );
  cetakGarisPemisah('-', 83);

  for (let i = 0; i < jumlahMaster; i++) {
    console.log(
      String(i + 1).padEnd(4) +
        kode[i].padEnd(10) +
        nama[i].padEnd(26) +
        kategori[i].padEnd(20) +
        'Rp '.padStart(17) +
        String(harga[i]).padStart(6)
    );
  }
  cetakGarisPemisah('-', 83);
  console.log();
}

// ============================================================================
// DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
// ============================================================================

/**
 * Fungsi 1: hitungSubtotal
 * Mengalikan harga satuan dengan kuantitas beli untuk mendapatkan subtotal item.
 */
function hitungSubtotal(harga: number, kuantitas: number): number {
  return harga * kuantitas;
}

/**
 * Fungsi 2: hitungKembalian
 * Menghitung sisa uang kembalian pelanggan dari selisih bayar dan tagihan.
 */
function hitungKembalian(totalTagihan: number, uangBayar: number): number {
  return uangBayar - totalTagihan;
}

/**
 * Fungsi 3: dapatkanWaktuSistem
 * Mengembalikan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss).
 */
function dapatkanWaktuSistem(): string {
  return '16-11-2026 10:30:00';
}

// ============================================================================
// PROSEDUR PEMBANTU PEMBACAAN INPUT & TAMPILAN STRUK (MODULARITAS 2a21)
// ============================================================================

/**
 * Fungsi Utilitas Async: bacaAngkaInput
 * Menampilkan prompt tanpa newline lalu membaca satu baris secara async via iterator.
 * Mengembalikan status 'eof' jika aliran stdin habis, 'invalid' jika bukan integer,
 * atau 'ok' beserta angka bulat hasil konversi.
 */
async function bacaAngkaInput(
  lineIterator: AsyncIterableIterator<string>,
  prompt: string,
  pesanEof: string
): Promise<HasilInputAngka> {
  process.stdout.write(prompt); // Menulis prompt tanpa '\n' agar kursor tetap sejajar di kanan
  const nextLine: IteratorResult<string> = await lineIterator.next();
  if (nextLine.done) {
    process.stderr.write(`\n${pesanEof}\n`);
    return { status: 'eof' };
  }
  const trimmed: string = nextLine.value.trim();
  // Regex ^-?\d+$ memastikan teks seperti "12abc" atau kosong ditolak sebagai non-numerik
  if (!/^-?\d+$/.test(trimmed)) {
    return { status: 'invalid' };
  }
  return { status: 'ok', nilai: Number.parseInt(trimmed, 10) };
}

/**
 * Prosedur Pencetak Struk Nota Belanja Fisik Konsumen
 * Memisahkan detail tampilan struk agar alur utama kasir tetap ringkas dan fokus.
 */
function cetakStrukTransaksi(
  waktuTransaksi: string,
  namaMahasiswa: string,
  npmMahasiswa: string,
  namaBarang: readonly string[],
  hargaBarang: readonly number[],
  keranjangIndexMaster: readonly number[],
  keranjangKuantitas: readonly number[],
  keranjangSubtotal: readonly number[],
  jumlahItemKeranjang: number,
  totalBelanjaKotor: number,
  totalTagihanBersih: number,
  uangPembayaran: number,
  uangKembalian: number
): void {
  console.log();
  cetakGarisPemisah('-', 65);
  console.log('                            WARUNG MAKMUR JAYA');
  console.log('      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung');
  console.log('                   (Seputaran Kampus Teknokrat Indonesia)');
  cetakGarisPemisah('-', 65);
  console.log(`Waktu Transaksi : ${waktuTransaksi}`);
  console.log(`Kasir Bertugas  : ${namaMahasiswa} (${npmMahasiswa})`);
  cetakGarisPemisah('-', 65);
  console.log(
    'No.'.padEnd(4) +
      'Nama Barang'.padEnd(26) +
      'Harga Satuan'.padStart(14) +
      'Qty'.padStart(6) +
      'Subtotal'.padStart(15)
  );
  cetakGarisPemisah('-', 65);

  for (let i = 0; i < jumlahItemKeranjang; i++) {
    const idx: number = keranjangIndexMaster[i];
    console.log(
      `${i + 1}.`.padEnd(4) +
        namaBarang[idx].padEnd(26) +
        'Rp '.padStart(8) +
        String(hargaBarang[idx]).padStart(6) +
        String(keranjangKuantitas[i]).padStart(6) +
        'Rp '.padStart(9) +
        String(keranjangSubtotal[i]).padStart(6)
    );
  }

  cetakGarisPemisah('-', 65);
  console.log(`${'Total Belanja Kotor'.padEnd(48)}: Rp ${totalBelanjaKotor}`);
  console.log(`${'TOTAL TAGIHAN BERSIH'.padEnd(48)}: Rp ${totalTagihanBersih}`);
  cetakGarisPemisah('-', 65);
  console.log(`${'Uang Tunai Diterima'.padEnd(48)}: Rp ${uangPembayaran}`);
  console.log(`${'Uang Kembalian'.padEnd(48)}: Rp ${uangKembalian}`);
  cetakGarisPemisah('=', 65);
  console.log('              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA');
  console.log('      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)');
  cetakGarisPemisah('-', 65);
  console.log('INFORMASI & KEBIJAKAN TOKO:');
  console.log('1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).');
  console.log('2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.');
  cetakGarisPemisah('=', 65);
  console.log();
}

// ============================================================================
// FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
// ============================================================================

async function main(): Promise<void> {
  // Menggunakan satu async iterator tunggal agar buffer input pipa (piped stdin) tidak hilang
  const lineIterator: AsyncIterableIterator<string> = rl[Symbol.asyncIterator]();

  try {
    // ------------------------------------------------------------------------
    // 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
    // ------------------------------------------------------------------------
    const namaPengembang: string = 'Rakhmat Dedi G';
    const namaMahasiswa: string = 'Budi Santoso';
    const npmMahasiswa: string = '22081010099';
    const kelasMahasiswa: string = 'IF-26-PBO';
    const versiProgram: string = 'Versi 2a21';

    // ------------------------------------------------------------------------
    // 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
    // ------------------------------------------------------------------------
    const JUMLAH_MASTER: number = 4;
    const kodeBarang: readonly string[] = ['BRG05', 'BRG08', 'BRG17', 'BRG02'];
    const namaBarang: readonly string[] = [
      'Gula Pasir Kristal 1 kg',
      'Susu UHT Cokelat 1 L',
      'Sabun Mandi Cair 450 ml',
      'Beras RojoLele Super 5 kg',
    ];
    const kategoriBarang: readonly string[] = [
      'Sembako',
      'Minuman',
      'Perlengkapan',
      'Sembako',
    ];
    const hargaBarang: readonly number[] = [17500, 18000, 22000, 68000];

    // ------------------------------------------------------------------------
    // 3. Variabel Akumulator Sesi Kasir Harian
    // ------------------------------------------------------------------------
    let totalPelangganDilayani: number = 0;
    let totalOmsetHarian: number = 0;
    let lanjutSesiKasir: number = 1;

    tampilkanHeaderProgram(
      namaPengembang,
      namaMahasiswa,
      npmMahasiswa,
      kelasMahasiswa,
      versiProgram
    );

    // ------------------------------------------------------------------------
    // 4. Perulangan Multi-Session Kasir (do-while Loop)
    // ------------------------------------------------------------------------
    do {
      totalPelangganDilayani++;

      // Buffer keranjang belanja di-reset bersih setiap awal sesi pelanggan
      const MAX_KERANJANG: number = 50;
      const keranjangIndexMaster: number[] = [];
      const keranjangKuantitas: number[] = [];
      const keranjangSubtotal: number[] = [];
      let jumlahItemKeranjang: number = 0;

      const waktuTransaksi: string = dapatkanWaktuSistem();

      console.log(`>>> MEMULAI TRANSAKSI PELANGGAN KE-${totalPelangganDilayani} <<<`);
      console.log(`Waktu Sistem : ${waktuTransaksi}`);
      cetakGarisPemisah('-', 65);

      tampilkanEtalase(kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER);

      // ----------------------------------------------------------------------
      // 5. Input Item Belanja Pelanggan dengan Predikat Guarding
      // ----------------------------------------------------------------------
      let tambahBarangLagi: number = 1;

      while (tambahBarangLagi === 1) {
        if (jumlahItemKeranjang >= MAX_KERANJANG) {
          console.log(`>> [INFO]: Kapasitas keranjang sesi ini sudah penuh (${MAX_KERANJANG} item).`);
          break;
        }

        let pilihanNomor: number = 0;
        let kuantitasBeli: number = 0;

        // Guarding nomor barang menggunakan fungsi predikat isPilihanValid()
        while (true) {
          const res: HasilInputAngka = await bacaAngkaInput(
            lineIterator,
            `Pilih Nomor Barang (1 - ${JUMLAH_MASTER}) : `,
            '>> [ERROR]: Aliran input berakhir (EOF) saat memilih barang.'
          );
          if (res.status === 'eof') {
            process.exitCode = 1;
            return;
          }
          if (res.status === 'ok' && isPilihanValid(res.nilai, JUMLAH_MASTER)) {
            pilihanNomor = res.nilai;
            break;
          }
          console.log(`>> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai ${JUMLAH_MASTER}.`);
        }

        // Guarding kuantitas menggunakan fungsi predikat isKuantitasValid()
        while (true) {
          const res: HasilInputAngka = await bacaAngkaInput(
            lineIterator,
            'Masukkan Jumlah Kuantitas Beli : ',
            '>> [ERROR]: Aliran input berakhir (EOF) saat mengisi kuantitas.'
          );
          if (res.status === 'eof') {
            process.exitCode = 1;
            return;
          }
          if (res.status === 'ok' && isKuantitasValid(res.nilai)) {
            kuantitasBeli = res.nilai;
            break;
          }
          console.log('>> [PERINGATAN]: Kuantitas minimal 1 unit!');
        }

        // Hitung subtotal lewat fungsi hitungSubtotal() lalu catat ke buffer
        const indexTerpilih: number = pilihanNomor - 1;
        const subtotalItem: number = hitungSubtotal(hargaBarang[indexTerpilih], kuantitasBeli);

        keranjangIndexMaster.push(indexTerpilih);
        keranjangKuantitas.push(kuantitasBeli);
        keranjangSubtotal.push(subtotalItem);
        jumlahItemKeranjang++;

        console.log(
          `>> Item berhasil ditambahkan: ${kuantitasBeli} x Rp ${hargaBarang[indexTerpilih]} = Rp ${subtotalItem}\n`
        );

        // Konfirmasi apakah pelanggan menambah item lagi (1 / 0)
        while (true) {
          const res: HasilInputAngka = await bacaAngkaInput(
            lineIterator,
            'Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ',
            '>> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi belanja.'
          );
          if (res.status === 'eof') {
            process.exitCode = 1;
            return;
          }
          if (res.status === 'ok' && (res.nilai === 1 || res.nilai === 0)) {
            tambahBarangLagi = res.nilai;
            console.log();
            break;
          }
          console.log('>> [PERINGATAN]: Ketik 1 untuk tambah, atau 0 jika selesai.');
        }
      }

      // ----------------------------------------------------------------------
      // 6. Kalkulasi Total Tagihan Sesi (Baseline Dosen Tanpa Diskon)
      // ----------------------------------------------------------------------
      let totalBelanjaKotor: number = 0;
      for (let i = 0; i < jumlahItemKeranjang; i++) {
        totalBelanjaKotor += keranjangSubtotal[i];
      }
      const totalTagihanBersih: number = totalBelanjaKotor;

      console.log(`Total Belanja Kotor                             : Rp ${totalBelanjaKotor}`);
      console.log(`TOTAL TAGIHAN BERSIH                            : Rp ${totalTagihanBersih}`);
      cetakGarisPemisah('-', 65);

      // ----------------------------------------------------------------------
      // 7. Pembayaran Tunai & Guarding Uang Kurang via isUangKurang()
      // ----------------------------------------------------------------------
      let uangPembayaran: number = 0;
      while (true) {
        const res: HasilInputAngka = await bacaAngkaInput(
          lineIterator,
          'Masukkan Uang Tunai Pembayaran (Rp) : ',
          '>> [ERROR]: Aliran input berakhir (EOF) saat memasukkan pembayaran.'
        );
        if (res.status === 'eof') {
          process.exitCode = 1;
          return;
        }
        if (res.status === 'ok') {
          if (!isUangKurang(totalTagihanBersih, res.nilai)) {
            uangPembayaran = res.nilai;
            break;
          }
          const selisihKurang: number = totalTagihanBersih - res.nilai;
          console.log(`>> [PERINGATAN]: Uang pembayaran kurang Rp ${selisihKurang}! Silakan bayar ulang.`);
        } else {
          console.log('>> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!');
        }
      }

      const uangKembalian: number = hitungKembalian(totalTagihanBersih, uangPembayaran);

      // ----------------------------------------------------------------------
      // 8. Cetak Struk & Akumulasi Omset Harian
      // ----------------------------------------------------------------------
      cetakStrukTransaksi(
        waktuTransaksi,
        namaMahasiswa,
        npmMahasiswa,
        namaBarang,
        hargaBarang,
        keranjangIndexMaster,
        keranjangKuantitas,
        keranjangSubtotal,
        jumlahItemKeranjang,
        totalBelanjaKotor,
        totalTagihanBersih,
        uangPembayaran,
        uangKembalian
      );

      totalOmsetHarian += totalTagihanBersih;

      // Konfirmasi lanjut ke sesi pelanggan berikutnya atau tutup shift kasir
      while (true) {
        const res: HasilInputAngka = await bacaAngkaInput(
          lineIterator,
          '[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ',
          '>> [ERROR]: Aliran input berakhir (EOF) pada konfirmasi sesi kasir.'
        );
        if (res.status === 'eof') {
          process.exitCode = 1;
          return;
        }
        if (res.status === 'ok' && (res.nilai === 1 || res.nilai === 0)) {
          lanjutSesiKasir = res.nilai;
          console.log();
          break;
        }
        console.log('>> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.');
      }
    } while (lanjutSesiKasir === 1);

    // ------------------------------------------------------------------------
    // 9. Laporan Rekapitulasi Shift Kasir & Footer Program
    // ------------------------------------------------------------------------
    cetakGarisPemisah('=', 65);
    console.log('               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR');
    cetakGarisPemisah('=', 65);
    console.log(`Waktu Penutupan Shift       : ${dapatkanWaktuSistem()}`);
    console.log(`Kasir Bertugas              : ${namaMahasiswa} (NPM: ${npmMahasiswa})`);
    console.log(`Jumlah Pelanggan Dilayani   : ${totalPelangganDilayani} Transaksi`);
    console.log(`Total Omset Penjualan Bersih: Rp ${totalOmsetHarian}`);
    cetakGarisPemisah('=', 65);

    tampilkanFooterProgram(
      namaPengembang,
      namaMahasiswa,
      npmMahasiswa,
      kelasMahasiswa,
      versiProgram
    );
  } finally {
    // Memastikan handle stream terminal ditutup agar proses Node.js tidak menggantung
    rl.close();
  }
}

// Menjalankan titik masuk async dan menjamin pembersihan resource saat terjadi galat tak terduga
main().catch((err: unknown) => {
  rl.close();
  console.error('>> [FATAL ERROR]:', err);
  process.exitCode = 1;
});

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
// ============================================================================
/*
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi template identitas Aturan 12 dan 4 item master
     baseline ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - tampilkanHeaderProgram() mencetak identitas pengembang dan mahasiswa.
   - Loop 'do-while' menjalankan sesi transaksi per pelanggan:
     * Buffer keranjang di-reset lokal di awal sesi agar bebas kebocoran data.
     * tampilkanEtalase() mencetak katalog 5 kolom rata rapi via padEnd/padStart.
     * Input nomor barang, kuantitas, dan uang bayar divalidasi oleh fungsi
       predikat 'isPilihanValid()', 'isKuantitasValid()', dan 'isUangKurang()'.
     * 'hitungSubtotal()' dan 'hitungKembalian()' menghitung nilai transaksi.
     * 'cetakStrukTransaksi()' mencetak nota ritel lengkap; omset ditambahkan.
   - Saat kasir memilih '0', laporan rekapitulasi shift dan footer dicetak,
     lalu blok 'finally' menutup 'rl' dengan bersih.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU (TYPESCRIPT & NODE.JS):
   - Modul 'node:readline' & Async Iterator ('rl[Symbol.asyncIterator]()'):
     Di C++, 'cin >>' bersifat sinkron (memblokir thread sampai user menekan
     Enter). Di Node.js yang berbasis event-loop non-blocking, pembacaan stdin
     dilakukan secara asinkron menggunakan 'async'/'await'. Mengambil satu
     'AsyncIterableIterator' di awal memastikan baris yang dikirim sekaligus
     lewat pipe/redirect tetap terantre rapi dan tidak ada input yang hilang.
   - Type Safety dengan Discriminated Union ('HasilInputAngka'):
     TypeScript memungkinkan kita mendefinisikan kontrak hasil fungsi baca
     input menjadi tiga kondisi pasti: 'ok', 'invalid', atau 'eof'. Compiler TS
     memaksa kita mengecek 'res.status' sebelum mengakses 'res.nilai', sehingga
     bug akses nilai undefined tidak pernah lolos ke runtime.
   - 'process.exitCode = 1' vs 'process.exit(1)':
     Mengatur 'process.exitCode = 1' lalu keluar via 'return' memberi waktu
     bagi Node.js untuk mengosongkan (flush) seluruh buffer stdout/stderr dan
     menutup 'rl' di blok 'finally' sebelum proses benar-benar berakhir.
   - Strict Equality ('==='):
     Selalu gunakan '===' di TypeScript/JavaScript untuk menghindari konversi
     tipe otomatis (type coercion) yang sering memicu bug tersembunyi.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menggunakan 'Number.parseInt()' mentah tanpa validasi regex: Di JS/TS,
     'parseInt("12abc", 10)' mengembalikan 12 secara diam-diam! Memeriksa pola
     '/^-?\d+$/' lebih dulu mencegah input campuran lolos sebagai angka valid.
   - Lupa menutup 'readline.Interface' ('rl.close()'): Jika 'rl' dibiarkan
     terbuka (terutama saat error), proses Node.js tidak mau berhenti dan
     terminal terlihat hang. Blok 'finally' + 'main().catch(...)' mengatasinya.
   - Membuat 'for await (const line of rl)' baru di setiap pertanyaan: Pola ini
     berisiko menutup/memutus stream saat jeda antar-pertanyaan di mode piped.
*/
