/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
 * Bahasa       : JavaScript (Node.js v24 Runtime - Standar ECMAScript Modern)
 * Paradigma    : Prosedural Modular + Array Paralel (BELUM menggunakan OOP/Class)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
 * Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
 * kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
 * pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
 * 1. Persistensi Transaksi (Append Mode File I/O - fs.appendFileSync):
 *    Setiap transaksi sah yang sudah lunas langsung ditambahkan ke akhir berkas
 *    'riwayat_transaksi.csv' melalui prosedur 'catatRiwayatTransaksiKeCSV()'
 *    tanpa menimpa transaksi pelanggan sebelumnya.
 * 2. Auto-Header CSV Generation:
 *    Program mengecek keberadaan dan ukuran 'riwayat_transaksi.csv' (> 0 byte).
 *    Jika belum ada atau masih kosong, baris header 11 kolom otomatis ditulis;
 *    jika sudah berisi data, baris transaksi baru langsung disambung di bawahnya.
 * 3. Itemized Transaction Log (11 Kolom Baseline):
 *    Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
 *    dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
 *    qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
 * 4. Defensive Input & File Guarding:
 *    Melindungi operasional kasir dari berkas katalog hilang/kosong (exit code 1),
 *    menu tidak valid, checkout keranjang kosong, kuantitas <= 0, overstock,
 *    serta uang tunai kurang bayar.
 * 5. Clean Main Architecture:
 *    Titik masuk 'main()' dijaga tetap ramping (<= 35 baris kode non-komentar)
 *    dan dilengkapi 'main().catch(...)' agar handle 'readline' selalu tertutup rapi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - AIRBNB / MDN JS - ATURAN 4.3):
 * - camelCase        : standar resmi Airbnb & MDN Web Docs untuk nama fungsi,
 *                      parameter, dan variabel lokal di JavaScript
 *                      (contoh: 'muatKatalogDariCSV', 'totalTagihanBersih').
 * - UPPER_SNAKE_CASE : standar industri untuk konstanta batas/konfigurasi statis
 *                      yang nilainya tetap sepanjang eksekusi (contoh:
 *                      'KAPASITAS_MAX', 'KAPASITAS_KERANJANG').
 * - Catatan Kontrak Aturan 12:
 *   Lima konstanta template identitas di dalam 'main()' ('namaPengembang',
 *   'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa', 'versiProgram') memakai
 *   gaya camelCase sesuai kontrak template watermarking Aturan 12 agar mahasiswa
 *   dapat langsung menyesuaikan datanya.
 *
 * JEMBATAN KOMPARASI C++ & TRANSISI KE PBO (ATURAN 13):
 * - Berbeda dengan C++ yang bertipe statis (int, string harus dideklarasikan),
 *   JavaScript bersifat dynamically typed ('const'/'let' tanpa tipe eksplisit),
 *   namun sama-sama dapat ditulis secara prosedural dengan fungsi top-level
 *   tanpa pembungkus objek.
 * - 'process.stdout.write()' adalah padanan 'cout <<' di C++ (tidak otomatis
 *   menambah baris baru seperti 'console.log()'), sedangkan 'fs.appendFileSync()'
 *   dari modul 'node:fs' adalah padanan 'std::ofstream' dengan 'std::ios::app'.
 * - Array paralel dan fungsi terpisah di versi ini kelak akan berevolusi menjadi
 *   Properti dan Method pada arsitektur PBO murni di Seri 3a.
 *
 * METODE EVALUASI MISSING CODE (ATURAN 9):
 * - Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
 *   (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
 * - Mahasiswa bertugas melengkapi katalog menjadi 10 item acak beserta satuan,
 *   menambah fitur bisnis lanjutan, dan membuat prosedur pencatatan riwayat
 *   berakhiran NPM masing-masing.
 * ============================================================================
 */

'use strict';

const fs = require('node:fs'); // Pustaka sistem berkas Node.js: readFileSync, appendFileSync, statSync (padanan <fstream> C++)
const readline = require('node:readline'); // Pustaka antarmuka pembaca baris stdin asinkron (padanan std::cin / getline C++)

// Antarmuka readline global agar main().catch(...) dapat menutup resource stdin dengan bersih saat terjadi galat.
const rl = readline.createInterface({
  input: process.stdin,
  crlfDelay: Infinity,
});

const antreanBaris = [];
const antreanMenunggu = [];
let stdinSelesai = false;

rl.on('line', (baris) => {
  const resolver = antreanMenunggu.shift();
  if (resolver !== undefined) {
    resolver(baris);
  } else {
    antreanBaris.push(baris);
  }
});

rl.on('close', () => {
  stdinSelesai = true;
  while (antreanMenunggu.length > 0) {
    const resolver = antreanMenunggu.shift();
    if (resolver !== undefined) {
      resolver(null);
    }
  }
});

// Membaca satu baris input secara asinkron dengan buffer aman agar stdin hasil pipe tidak pernah terlewat.
function bacaBarisAsync() {
  if (antreanBaris.length > 0) {
    const barisBerikut = antreanBaris.shift();
    return Promise.resolve(barisBerikut !== undefined ? barisBerikut : null);
  }
  if (stdinSelesai) {
    return Promise.resolve(null);
  }
  return new Promise((resolve) => {
    antreanMenunggu.push(resolve);
  });
}

// ============================================================================
// BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
// ============================================================================

// Mencetak garis pembatas terminal secara rapi agar tampilan struk dan tabel simetris.
function cetakGarisPemisah(karakter, panjang) {
  process.stdout.write(`${karakter.repeat(panjang)}\n`); // Method .repeat() menggantikan loop karakter pada C++
}

// Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah Indonesia (contoh: 61500 -> "61.500").
function formatRupiah(nominal) {
  if (nominal === 0) {
    return '0';
  }
  const negatif = nominal < 0;
  const nilaiAbs = Math.abs(Math.trunc(nominal));
  const digit = nilaiAbs.toString();
  let hasil = '';
  let hitung = 0;

  // Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
  for (let i = digit.length - 1; i >= 0; i--) {
    if (hitung > 0 && hitung % 3 === 0) {
      hasil = `.${hasil}`;
    }
    hasil = `${digit.charAt(i)}${hasil}`;
    hitung++;
  }
  return negatif ? `-${hasil}` : hasil;
}

// Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
function tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) {
  cetakGarisPemisah('=', 80);
  process.stdout.write(`         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR (${versiProgram})\n`);
  process.stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n');
  process.stdout.write('             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(`   Pengembang : ${namaPengembang}\n`);
  process.stdout.write(`   Mahasiswa  : ${namaMahasiswa}\n`);
  process.stdout.write(`   NPM        : ${npmMahasiswa}\n`);
  process.stdout.write(`   Kelas      : ${kelasMahasiswa}\n`);
  process.stdout.write(`   Versi      : ${versiProgram}\n`);
  cetakGarisPemisah('=', 80);
}

// Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
function tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) {
  process.stdout.write('\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write('          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI\n');
  process.stdout.write('   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)\n');
  process.stdout.write('             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(`   Pengembang : ${namaPengembang}\n`);
  process.stdout.write(`   Mahasiswa  : ${namaMahasiswa}\n`);
  process.stdout.write(`   NPM        : ${npmMahasiswa}\n`);
  process.stdout.write(`   Kelas      : ${kelasMahasiswa}\n`);
  process.stdout.write(`   Versi      : ${versiProgram}\n`);
  cetakGarisPemisah('=', 80);
}

// Menampilkan tabel katalog etalase aktif dari array paralel di RAM (tanpa kolom satuan sesuai Missing Code).
function tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster) {
  process.stdout.write('\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write('                     KATALOG ETALASE PRODUK TOKO AKTIF\n');
  cetakGarisPemisah('-', 80);
  // padEnd() adalah padanan std::left + std::setw() di C++ agar kolom tabel selalu sejajar rapi.
  process.stdout.write(
    `${'No'.padEnd(5)}` +
      `${'Kode'.padEnd(7)}` +
      `${'Nama Produk'.padEnd(34)}` +
      `${'Kategori'.padEnd(14)}` +
      `${'Stok'.padEnd(7)}` +
      `${'Harga Satuan'.padEnd(13)}\n`,
  );
  cetakGarisPemisah('-', 80);

  for (let i = 0; i < jumlahMaster; i++) {
    process.stdout.write(
      `${(i + 1).toString().padEnd(5)}` +
        `${kode[i].padEnd(7)}` +
        `${nama[i].padEnd(34)}` +
        `${kategori[i].padEnd(14)}` +
        `${stok[i].toString().padEnd(7)}` +
        `Rp ${formatRupiah(harga[i])}\n`,
    );
  }
  cetakGarisPemisah('-', 80);
}

// ============================================================================
// BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
// ============================================================================

// Membaca master katalog dari berkas CSV eksternal ke array paralel RAM; mengembalikan -1 jika gagal dibuka.
function muatKatalogDariCSV(namaBerkas, kode, nama, kategori, harga, stok, kapasitasMaksimal) {
  process.stdout.write(`[INFO SISTEM] Membuka berkas master: ${namaBerkas} ...\n`);

  if (!fs.existsSync(namaBerkas)) {
    process.stdout.write(`[GALAT FATAL] Berkas '${namaBerkas}' tidak ditemukan atau tidak dapat dibuka!\n`);
    return -1;
  }

  let isiMentah;
  try {
    isiMentah = fs.readFileSync(namaBerkas, { encoding: 'utf8' }); // Membaca seluruh teks CSV dalam encoding UTF-8
  } catch {
    process.stdout.write(`[GALAT FATAL] Berkas '${namaBerkas}' tidak ditemukan atau tidak dapat dibuka!\n`);
    return -1;
  }

  if (isiMentah.length === 0) {
    process.stdout.write('[PERINGATAN] Berkas master kosong tanpa konten!\n');
    return 0;
  }

  const semuaBaris = isiMentah.split(/\r?\n/);
  let jumlah = 0;

  // Mulai dari indeks 1 untuk melewati baris header CSV pertama ("kode,nama,kategori,harga,stok").
  for (let i = 1; i < semuaBaris.length && jumlah < kapasitasMaksimal; i++) {
    const barisBersih = semuaBaris[i].trim();
    if (barisBersih.length === 0) {
      continue;
    }

    const kolom = barisBersih.split(',');
    if (kolom.length >= 5) {
      const strHarga = kolom[3].trim();
      const strStok = kolom[4].trim();
      if (/^[+-]?\d+$/.test(strHarga) && /^[+-]?\d+$/.test(strStok)) {
        kode[jumlah] = kolom[0].trim();
        nama[jumlah] = kolom[1].trim();
        kategori[jumlah] = kolom[2].trim();
        harga[jumlah] = Number.parseInt(strHarga, 10);
        stok[jumlah] = Number.parseInt(strStok, 10);
        jumlah++;
      } else {
        process.stdout.write(`[PERINGATAN] Melewati baris katalog tidak valid: ${barisBersih}\n`);
      }
    }
  }

  process.stdout.write(`[INFO SISTEM] Berhasil memuat ${jumlah} produk aktif ke dalam memori kerja (RAM).\n`);
  return jumlah;
}

// Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE (appendFileSync) ke CSV persisten.
function catatRiwayatTransaksiKeCSV(
  namaBerkas,
  noTransaksi,
  waktu,
  kodeKeranjang,
  namaKeranjang,
  kategoriKeranjang,
  qtyKeranjang,
  hargaKeranjang,
  subtotalKeranjang,
  jumlahItemKeranjang,
  totalTagihan,
  uangBayar,
  kembalian,
) {
  // Cek keberadaan & ukuran > 0 byte agar header 11 kolom hanya ditulis sekali saat berkas baru/kosong.
  let berkasSudahAda = false;
  if (fs.existsSync(namaBerkas)) {
    try {
      berkasSudahAda = fs.statSync(namaBerkas).size > 0;
    } catch {
      berkasSudahAda = false;
    }
  }

  let isiAppend = '';
  if (!berkasSudahAda) {
    isiAppend +=
      'no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,' +
      'harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n';
  }

  // Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
  for (let i = 0; i < jumlahItemKeranjang; i++) {
    isiAppend +=
      `${noTransaksi},${waktu},${kodeKeranjang[i]},${namaKeranjang[i]},` +
      `${kategoriKeranjang[i]},${qtyKeranjang[i]},${hargaKeranjang[i]},` +
      `${subtotalKeranjang[i]},${totalTagihan},${uangBayar},${kembalian}\n`;
  }

  try {
    // Fitur baru 2b20: fs.appendFileSync() adalah padanan std::ios::app C++ dengan UTF-8 tanpa BOM.
    fs.appendFileSync(namaBerkas, isiAppend, { encoding: 'utf8' });
  } catch {
    process.stdout.write(`[PERINGATAN SISTEM] Gagal membuka berkas '${namaBerkas}' untuk mencatat riwayat!\n`);
    return;
  }

  process.stdout.write(
    `[INFO SISTEM] Riwayat transaksi #${noTransaksi} berhasil disimpan permanen ke berkas '${namaBerkas}'.\n`,
  );
}

// ============================================================================
// BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
// ============================================================================

// Menghitung subtotal harga per baris item belanja.
function hitungSubtotal(harga, kuantitas) {
  return harga * kuantitas;
}

// Menghitung uang kembalian tunai pelanggan.
function hitungKembalian(totalTagihan, uangBayar) {
  return uangBayar - totalTagihan;
}

// Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
function dapatkanWaktuSistem() {
  return '17-11-2026 10:30:00';
}

// Memastikan nomor menu berada dalam rentang 0 (selesai) sampai jumlahMaster.
function isPilihanAtauSelesaiValid(pilihan, jumlahMaster) {
  return pilihan >= 0 && pilihan <= jumlahMaster;
}

// Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
function isKuantitasValid(kuantitas) {
  return kuantitas > 0;
}

// Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
function isStokCukup(stokTersedia, kuantitasBeli) {
  return kuantitasBeli <= stokTersedia;
}

// Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
function isUangKurang(totalTagihan, uangBayar) {
  return uangBayar < totalTagihan;
}

// Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
function isKonfirmasiValid(pilihan) {
  return pilihan === 0 || pilihan === 1;
}

// Membaca satu baris integer secara aman agar input non-angka tidak menghentikan alur program.
async function bacaAngkaAman() {
  const baris = await bacaBarisAsync();
  if (baris === null) {
    return { sukses: false, eof: true, nilai: 0 };
  }
  const bersih = baris.trim();
  if (!/^[+-]?\d+$/.test(bersih)) {
    return { sukses: false, eof: false, nilai: 0 };
  }
  const angka = Number.parseInt(bersih, 10);
  if (!Number.isSafeInteger(angka)) {
    return { sukses: false, eof: false, nilai: 0 };
  }
  return { sukses: true, eof: false, nilai: angka };
}

// Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
async function konfirmasiLanjutSesi() {
  let pilihan = -1;
  do {
    process.stdout.write('\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ');
    const baca = await bacaAngkaAman();
    if (baca.eof) {
      return false;
    }
    pilihan = baca.sukses ? baca.nilai : -1;
    if (!isKonfirmasiValid(pilihan)) {
      process.stdout.write('[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).\n');
    }
  } while (!isKonfirmasiValid(pilihan));
  return pilihan === 1;
}

// ============================================================================
// BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
// ============================================================================

// Mengurangi sisa stok master di RAM secara in-place setelah transaksi pembayaran lunas.
function kurangiStokMaster(stokMaster, keranjangIndeks, keranjangQty, jumlahItemKeranjang) {
  for (let i = 0; i < jumlahItemKeranjang; i++) {
    const idx = keranjangIndeks[i];
    stokMaster[idx] -= keranjangQty[i];
  }
}

// Mencetak nota resmi struk belanja ke terminal dengan format kolom presisi 80 karakter.
function cetakStrukBelanja(
  noPelanggan,
  waktuTransaksi,
  kasirBertugas,
  namaKeranjang,
  qtyKeranjang,
  hargaKeranjang,
  subtotalKeranjang,
  jumlahItemKeranjang,
  totalTagihanBersih,
  uangBayar,
  uangKembalian,
) {
  process.stdout.write('\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write('                          NOTA RESMI STRUK BELANJA\n');
  process.stdout.write('                            WARUNG MAKMUR JAYA\n');
  process.stdout.write('              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(`Waktu Transaksi : ${waktuTransaksi} WIB\n`);
  process.stdout.write(`No. Pelanggan   : #${noPelanggan}\n`);
  process.stdout.write(`Kasir Bertugas  : ${kasirBertugas}\n`);
  cetakGarisPemisah('-', 80);
  process.stdout.write('Rincian Belanja:\n');

  for (let i = 0; i < jumlahItemKeranjang; i++) {
    const barisHarga = `   ${qtyKeranjang[i]} x Rp ${formatRupiah(hargaKeranjang[i])}`;
    process.stdout.write(`${i + 1}. ${namaKeranjang[i]}\n`);
    process.stdout.write(`${barisHarga.padEnd(42)}= Rp ${formatRupiah(subtotalKeranjang[i])}\n`);
  }

  cetakGarisPemisah('-', 80);
  process.stdout.write(`${'Total Belanja Kotor'.padEnd(42)}: Rp ${formatRupiah(totalTagihanBersih)}\n`);
  process.stdout.write(`${'Total Potongan Diskon'.padEnd(42)}: Rp 0\n`);
  process.stdout.write(`${'TOTAL TAGIHAN BERSIH'.padEnd(42)}: Rp ${formatRupiah(totalTagihanBersih)}\n`);
  process.stdout.write(`${'Uang Tunai Diterima'.padEnd(42)}: Rp ${formatRupiah(uangBayar)}\n`);
  process.stdout.write(`${'Uang Kembalian Tunai'.padEnd(42)}: Rp ${formatRupiah(uangKembalian)}\n`);
  cetakGarisPemisah('=', 80);
  process.stdout.write('   Terima kasih telah berbelanja di Warung Makmur Jaya!\n');
  process.stdout.write('   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n');
  cetakGarisPemisah('=', 80);
}

// Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
function cetakLaporanRekapitulasi(
  totalPelanggan,
  totalOmset,
  waktuTutup,
  kode,
  nama,
  stok,
  jumlahMaster,
  namaBerkasRiwayat,
) {
  // Math.trunc() memastikan pembagian bulat ke bawah sama persis dengan pembagian int/int di C++.
  const rataRata = totalPelanggan > 0 ? Math.trunc(totalOmset / totalPelanggan) : 0;

  process.stdout.write('\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write('                    LAPORAN REKAPITULASI PENUTUPAN SHIFT\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write(`${'Waktu Penutupan Kasir'.padEnd(27)}: ${waktuTutup} WIB\n`);
  process.stdout.write(`${'Total Pelanggan Dilayani'.padEnd(27)}: ${totalPelanggan} Orang\n`);
  process.stdout.write(`${'Total Omset Penjualan'.padEnd(27)}: Rp ${formatRupiah(totalOmset)}\n`);
  process.stdout.write(`${'Rata-rata Transaksi'.padEnd(27)}: Rp ${formatRupiah(rataRata)}\n`);
  process.stdout.write('\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write('                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(
    `${'No'.padEnd(5)}` +
      `${'Kode'.padEnd(7)}` +
      `${'Nama Produk'.padEnd(34)}` +
      `${'Sisa Stok'.padEnd(11)}` +
      `${'Status Gudang'.padEnd(23)}\n`,
  );
  cetakGarisPemisah('-', 80);

  for (let i = 0; i < jumlahMaster; i++) {
    const teksStok = `${stok[i]} unit`;
    const statusGudang = stok[i] <= 10 ? 'Stok Kritis' : 'Stok Aman';
    process.stdout.write(
      `${(i + 1).toString().padEnd(5)}` +
        `${kode[i].padEnd(7)}` +
        `${nama[i].padEnd(34)}` +
        `${teksStok.padEnd(11)}` +
        `${statusGudang.padEnd(23)}\n`,
    );
  }
  cetakGarisPemisah('-', 80);
  process.stdout.write(`Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '${namaBerkasRiwayat}'.\n`);
  cetakGarisPemisah('=', 80);
}

// ============================================================================
// BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
// ============================================================================

// Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
async function layaniTransaksiPelanggan(
  noPelanggan,
  kode,
  nama,
  kategori,
  harga,
  stok,
  jumlahMaster,
  namaBerkasRiwayat,
  namaKasir,
) {
  process.stdout.write('\n');
  cetakGarisPemisah('=', 80);
  process.stdout.write(`                SESI TRANSAKSI KASIR - PELANGGAN #${noPelanggan}\n`);
  cetakGarisPemisah('=', 80);
  tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

  const KAPASITAS_KERANJANG = 20;
  const keranjangIndeks = new Array(KAPASITAS_KERANJANG).fill(0);
  const keranjangKode = new Array(KAPASITAS_KERANJANG).fill('');
  const keranjangNama = new Array(KAPASITAS_KERANJANG).fill('');
  const keranjangKategori = new Array(KAPASITAS_KERANJANG).fill('');
  const keranjangQty = new Array(KAPASITAS_KERANJANG).fill(0);
  const keranjangHarga = new Array(KAPASITAS_KERANJANG).fill(0);
  const keranjangSubtotal = new Array(KAPASITAS_KERANJANG).fill(0);
  let jumlahItemKeranjang = 0;

  while (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
    process.stdout.write(`\n>>> Masukkan Nomor Produk Pilihan (1-${jumlahMaster}, atau 0 untuk Selesai Belanja): `);
    const bacaPilihan = await bacaAngkaAman();
    if (bacaPilihan.eof) {
      break;
    }
    const pilihanNomor = bacaPilihan.sukses ? bacaPilihan.nilai : -1;

    if (!isPilihanAtauSelesaiValid(pilihanNomor, jumlahMaster)) {
      process.stdout.write(`[PERINGATAN] Nomor produk tidak valid! Pilih 1-${jumlahMaster} atau 0 untuk selesai.\n`);
      continue;
    }

    if (pilihanNomor === 0) {
      if (jumlahItemKeranjang === 0) {
        process.stdout.write('[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.\n');
        continue;
      }
      break;
    }

    const idx = pilihanNomor - 1;
    process.stdout.write(`    Nama Barang Dipilih : ${nama[idx]}\n`);
    process.stdout.write(`    Harga Satuan        : Rp ${formatRupiah(harga[idx])}\n`);
    process.stdout.write(`    Stok Tersedia       : ${stok[idx]} unit\n`);

    if (stok[idx] <= 0) {
      process.stdout.write('[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.\n');
      continue;
    }

    let kuantitasBeli = 0;
    do {
      process.stdout.write('>>> Masukkan Jumlah Kuantitas Beli: ');
      const bacaQty = await bacaAngkaAman();
      if (bacaQty.eof) {
        return 0;
      }
      kuantitasBeli = bacaQty.sukses ? bacaQty.nilai : 0;
      if (!isKuantitasValid(kuantitasBeli)) {
        process.stdout.write('[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.\n');
      } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
        process.stdout.write(
          `[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: ${stok[idx]} unit. Silakan ulangi.\n`,
        );
      }
    } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

    const subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
    keranjangIndeks[jumlahItemKeranjang] = idx;
    keranjangKode[jumlahItemKeranjang] = kode[idx];
    keranjangNama[jumlahItemKeranjang] = nama[idx];
    keranjangKategori[jumlahItemKeranjang] = kategori[idx];
    keranjangQty[jumlahItemKeranjang] = kuantitasBeli;
    keranjangHarga[jumlahItemKeranjang] = harga[idx];
    keranjangSubtotal[jumlahItemKeranjang] = subtotal;
    jumlahItemKeranjang++;

    process.stdout.write(`    [OK] ${kuantitasBeli} unit ${nama[idx]} berhasil dimasukkan ke keranjang.\n`);
  }

  if (jumlahItemKeranjang === 0) {
    return 0;
  }

  let totalTagihanBersih = 0;
  for (let i = 0; i < jumlahItemKeranjang; i++) {
    totalTagihanBersih += keranjangSubtotal[i];
  }

  process.stdout.write('\n');
  cetakGarisPemisah('-', 80);
  process.stdout.write(`                    TOTAL TAGIHAN PEMBELIAN: Rp ${formatRupiah(totalTagihanBersih)}\n`);
  cetakGarisPemisah('-', 80);

  let uangBayar = 0;
  do {
    process.stdout.write('>>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ');
    const bacaBayar = await bacaAngkaAman();
    if (bacaBayar.eof) {
      return 0;
    }
    uangBayar = bacaBayar.sukses ? bacaBayar.nilai : -1;
    if (isUangKurang(totalTagihanBersih, uangBayar)) {
      const kekurangan = totalTagihanBersih - uangBayar;
      process.stdout.write('[PERINGATAN] Uang pembayaran tidak mencukupi!\n');
      process.stdout.write(`Kekurangan Uang : Rp ${formatRupiah(kekurangan)}. Silakan masukkan nominal yang cukup.\n`);
    }
  } while (isUangKurang(totalTagihanBersih, uangBayar));

  const uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
  const waktuTransaksi = dapatkanWaktuSistem();

  // Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
  kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);
  cetakStrukBelanja(
    noPelanggan,
    waktuTransaksi,
    namaKasir,
    keranjangNama,
    keranjangQty,
    keranjangHarga,
    keranjangSubtotal,
    jumlahItemKeranjang,
    totalTagihanBersih,
    uangBayar,
    uangKembalian,
  );
  catatRiwayatTransaksiKeCSV(
    namaBerkasRiwayat,
    noPelanggan,
    waktuTransaksi,
    keranjangKode,
    keranjangNama,
    keranjangKategori,
    keranjangQty,
    keranjangHarga,
    keranjangSubtotal,
    jumlahItemKeranjang,
    totalTagihanBersih,
    uangBayar,
    uangKembalian,
  );

  return totalTagihanBersih;
}

// ============================================================================
// BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
// ============================================================================

async function main() {
  // Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
  const namaPengembang = 'Rakhmat Dedi G';
  const namaMahasiswa = 'Budi Santoso';
  const npmMahasiswa = '22081010099';
  const kelasMahasiswa = 'IF-26-PBO';
  const versiProgram = 'Versi 2b20';

  const KAPASITAS_MAX = 50;
  const NAMA_BERKAS_KATALOG = 'katalog_master.csv';
  const NAMA_BERKAS_RIWAYAT = 'riwayat_transaksi.csv';

  const kode = new Array(KAPASITAS_MAX).fill('');
  const nama = new Array(KAPASITAS_MAX).fill('');
  const kategori = new Array(KAPASITAS_MAX).fill('');
  const harga = new Array(KAPASITAS_MAX).fill(0);
  const stok = new Array(KAPASITAS_MAX).fill(0);

  tampilkanHeaderProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);

  const jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_KATALOG, kode, nama, kategori, harga, stok, KAPASITAS_MAX);
  if (jumlahMaster <= 0) {
    process.stdout.write('[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!\n');
    tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    rl.close();
    process.exitCode = 1;
    return;
  }

  let totalPelanggan = 0;
  let totalOmset = 0;
  do {
    totalPelanggan++;
    totalOmset += await layaniTransaksiPelanggan(
      totalPelanggan, kode, nama, kategori, harga, stok, jumlahMaster, NAMA_BERKAS_RIWAYAT, namaPengembang,
    );
  } while (await konfirmasiLanjutSesi());

  cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem(), kode, nama, stok, jumlahMaster, NAMA_BERKAS_RIWAYAT);
  tampilkanFooterProgram(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
  rl.close();
}

main().catch((err) => {
  const pesan = err instanceof Error ? err.message : String(err);
  process.stderr.write(`[GALAT TAK TERDUGA] ${pesan}\n`);
  rl.close();
  process.exitCode = 1;
});

/**
 * ============================================================================
 * CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [main()]
 *       |
 *       v
 *    [tampilkanHeaderProgram()] --> Cetak identitas pengembang & mahasiswa
 *       |
 *       v
 *    [muatKatalogDariCSV("katalog_master.csv", ...)]
 *       |--> Gagal / 0 produk --> Cetak galat -> tampilkanFooterProgram() -> exitCode = 1
 *       +-- Berhasil (> 0)    --> Muat 4 item ke array paralel RAM
 *       v
 *    [Loop do-while Sesi Kasir Multi-Pelanggan]
 *       |--> [await layaniTransaksiPelanggan()]
 *       |       |--> Tampilkan etalase produk dari RAM
 *       |       |--> Loop pilih nomor barang (tolak menu invalid & keranjang kosong)
 *       |       |--> Validasi kuantitas (minimal 1 unit & stok cukup)
 *       |       |--> Hitung total & validasi uang tunai (tolak jika kurang)
 *       |       |--> kurangiStokMaster() -> Update stok di RAM
 *       |       |--> cetakStrukBelanja() -> Tampilkan struk ke terminal
 *       |       +--> catatRiwayatTransaksiKeCSV() -> Append baris ke 'riwayat_transaksi.csv'
 *       |--> Akumulasi totalOmset
 *       +--> await konfirmasiLanjutSesi() (1: Ya / 0: Tutup Kasir)
 *       v
 *    [cetakLaporanRekapitulasi()] & [tampilkanFooterProgram()] --> rl.close()
 *
 * 2. DEEP-DIVE FITUR BARU VERSI 2b20 (FIRST-INTRODUCTION RULE - ATURAN 21):
 *    - fs.appendFileSync() & UTF-8 Tanpa BOM:
 *      Berbeda dengan 'fs.writeFileSync()' yang menimpa isi berkas (mode trunc),
 *      'fs.appendFileSync(namaBerkas, data, { encoding: "utf8" })' membuka berkas
 *      dengan flag append ('a'), memposisikan pointer OS ke akhir berkas, menulis
 *      byte UTF-8 tanpa BOM, lalu menutup descriptor secara sinkron. Ini adalah
 *      padanan langsung 'std::ofstream(..., ios::app)' di C++.
 *    - Auto-Header via fs.existsSync() & fs.statSync().size:
 *      Sebelum menulis transaksi, program mengecek apakah berkas sudah eksis dan
 *      memiliki ukuran > 0 byte. Jika belum, baris header 11 kolom otomatis
 *      disisipkan sekali di awal string append agar tidak ada duplikasi header.
 *    - Node.js Async Readline & Event Queue (bacaBarisAsync):
 *      Di C++, 'std::cin' membaca stdin secara sinkron. Di Node.js, pembacaan
 *      'process.stdin' bersifat asinkron berbasis event. Menampung event 'line'
 *      dan 'close' di array 'antreanBaris' memastikan masukan beruntun via pipe
 *      maupun terminal interaktif tidak hilang, dan 'main().catch(...)' selalu
 *      menutup 'rl' apabila terjadi galat tak terduga.
 *    - Pembagian Bulat dengan Math.trunc():
 *      Karena semua angka di JavaScript bertipe IEEE-754 floating-point, hasil
 *      pembagian 'totalOmset / totalPelanggan' bisa mengandung koma desimal.
 *      'Math.trunc()' membuang bagian pecahan sehingga perilakunya identik dengan
 *      pembagian integer 'int / int' pada C++.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai fs.writeFileSync() Saat Mencatat Transaksi:
 *      Kesalahan ini menimpa seluruh isi berkas setiap transaksi baru sehingga
 *      riwayat pelanggan sebelumnya terhapus total.
 *    - Memakai console.log() untuk Prompt Input:
 *      'console.log()' selalu menyisipkan '\n' di akhir teks. Gunakan
 *      'process.stdout.write()' agar kursor input tetap berada di baris prompt.
 *    - Lupa Menutup Interface Readline (rl.close()):
 *      Jika 'rl.close()' tidak dipanggil saat selesai atau di blok '.catch()',
 *      proses Node.js akan menggantung (hang) menunggu stdin tanpa pernah keluar.
 *    - Memakai parseInt() Tanpa Validasi Regex:
 *      Di JavaScript, 'Number.parseInt("12abc", 10)' mengembalikan '12'! Menguji
 *      teks dengan '/^[+-]?\d+$/' lebih dulu mencegah angka korup lolos validasi.
 * ============================================================================
 */
