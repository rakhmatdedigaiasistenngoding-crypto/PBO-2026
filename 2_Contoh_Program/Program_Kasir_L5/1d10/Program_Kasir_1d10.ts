/*
 * ============================================================================
 * NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
 * VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
 * BAHASA         : TypeScript (Node.js + tsx v4 - Strict Static Typing)
 * PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
 * TARGET UI      : React / React Native / Electron (Web, Mobile, Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
 * ----------------------------------------------------------------------------
 * Pada versi sebelumnya (1c40), kita sudah mempraktikkan percabangan untuk
 * memilih produk, menghitung diskon, dan memproses pembayaran. Namun, proses
 * mencetak etalase dan merinci keranjang masih diketik manual satu per satu
 * per nomor indeks ([0], [1], [2], dst). Jika ada 20 barang, kode kita bakal
 * penuh duplikasi yang merepotkan saat pemeliharaan!
 *
 * Di Versi 1d10 ini, kita menerapkan prinsip DRY (Don't Repeat Yourself)
 * memakai perulangan terhitung (Counted Loop: for):
 *   1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
 *   2. Otomatisasi input keranjang tetap (KAPASITAS_KERANJANG = 2) via for-loop.
 *   3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
 *   4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
 *   5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.
 *
 * CATATAN ATURAN 9 (THE MISSING CODE METHOD):
 * ----------------------------------------------------------------------------
 * Contoh program dosen ini sengaja hanya memuat 4 barang master acak
 * (BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
 * dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
 * pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * ----------------------------------------------------------------------------
 * Mengacu pada Microsoft TypeScript Coding Guidelines & Airbnb Style Guide:
 *   - UPPER_SNAKE_CASE : Konstanta konfigurasi tingkat modul
 *                        (contoh: JUMLAH_BARANG, KAPASITAS_KERANJANG).
 *   - camelCase        : Variabel lokal, array, parameter, & nama fungsi
 *                        (contoh: katalogBarang, hargaBarang, hitungTotalKeranjang).
 *   - PascalCase       : Disiapkan khusus untuk Interface, Type Alias, & Class
 *                        saat memasuki materi OOP murni pada Versi 3a mendatang.
 *
 * Kompromi Penamaan Konstanta Template Aturan 12 vs Aturan 4.3:
 *   Variabel identitas template Aturan 12 (namaPengembang, namaMahasiswa,
 *   npmMahasiswa, kelasMahasiswa, versiProgram) tetap memakai camelCase alih-alih
 *   UPPER_SNAKE_CASE agar seragam lintas 9 bahasa dan langsung dikenali
 *   mahasiswa sebagai slot biodata yang mudah diisi saat praktikum.
 *
 * KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
 * ----------------------------------------------------------------------------
 *   - Output Terminal : `console.log()` dan `process.stdout.write()` di
 *     TypeScript/Node.js adalah padanan dari `cout << ... << endl;` dan
 *     `cout << ...` di C++. Pesan error dikirim ke `console.error()`
 *     (padanan `cerr << ... << endl;` di C++).
 *   - Tipe Data Statis : Anotasi `: string`, `: number`, `: boolean`, dan
 *     `: Promise<void>` di TypeScript memeriksa kecocokan tipe sebelum program
 *     dijalankan, mirip pengecekan tipe statis `string`/`long long` di C++.
 *   - Struktur Bahasa vs Paradigma : Seperti C++, TypeScript mengizinkan fungsi
 *     `main()` asinkron dan fungsi pembantu ditulis langsung di level modul
 *     tanpa harus membungkusnya di dalam sebuah class (berbeda dari Java/C#).
 *   - Transisi Istilah PBO : Variabel/array yang berdiri bebas di sini kelak
 *     berubah menjadi Property/Field di dalam Class, sementara fungsi
 *     prosedural seperti `tampilkanEtalase()` akan menjadi Method milik objek.
 * ============================================================================
 */

import * as readline from "node:readline"; // Pustaka Node.js untuk membaca input baris per baris dari stdin

// ============================================================================
// KONSTANTA KONFIGURASI SISTEM (UPPER_SNAKE_CASE)
// ============================================================================
const JUMLAH_BARANG: number = 4;            // Jumlah barang master acak pada baseline dosen
const KAPASITAS_KERANJANG: number = 2;      // Kapasitas tetap item belanja yang diproses for-loop
const BATAS_MIN_DISKON: number = 100000;    // Ambang minimum total kotor agar berhak mendapat diskon
const PERSEN_DISKON: number = 5;            // Besaran diskon standar 5% sesuai spesifikasi 1d10

// Stream antarmuka readline global agar selalu dapat ditutup rapi oleh main() maupun .catch()
const rl: readline.Interface = readline.createInterface({
  input: process.stdin,
});
const lineIter = rl[Symbol.asyncIterator]();

// ============================================================================
// FUNGSI UTAMA (ENTRY POINT PROGRAM ASINKRON)
// ============================================================================
async function main(): Promise<void> {
  try {
    // ------------------------------------------------------------------------
    // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    //    Variabel template ini wajib tampil di Header & Footer terminal.
    // ------------------------------------------------------------------------
    const namaPengembang: string = "Rakhmat Dedi G";
    const namaMahasiswa: string  = "Budi Santoso";
    const npmMahasiswa: string   = "22081010099";
    const kelasMahasiswa: string = "IF-26-PBO";
    const versiProgram: string   = "Versi 1d10";

    // ------------------------------------------------------------------------
    // 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - ARRAY 2D & 1D)
    //    Kolom matriks katalogBarang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
    // ------------------------------------------------------------------------
    const katalogBarang: string[][] = [
      ["BRG02", "Gula Pasir Putih",       "Sembako"],
      ["BRG05", "Tepung Terigu Segitiga", "Sembako"],
      ["BRG20", "Air Mineral Galon",      "Minuman"],
      ["BRG07", "Teh Celup Melati",       "Minuman"],
    ];
    const hargaBarang: number[] = [
      18000, // BRG02
      13000, // BRG05
      20000, // BRG20
      8000,  // BRG07
    ];

    // Array paralel berukuran tetap untuk menyimpan pilihan, kuantitas, dan subtotal keranjang
    const keranjangPilihan: number[] = new Array<number>(KAPASITAS_KERANJANG).fill(0);
    const keranjangQty: number[]     = new Array<number>(KAPASITAS_KERANJANG).fill(0);
    const subtotalItem: number[]     = new Array<number>(KAPASITAS_KERANJANG).fill(0);

    // ------------------------------------------------------------------------
    // 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
    // ------------------------------------------------------------------------
    tampilkanHeader(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
    tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_BARANG);

    // ------------------------------------------------------------------------
    // 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
    // ------------------------------------------------------------------------
    const inputSukses: boolean = await prosesInputKeranjang(
      katalogBarang,
      JUMLAH_BARANG,
      KAPASITAS_KERANJANG,
      keranjangPilihan,
      keranjangQty,
    );
    if (!inputSukses) {
      process.exitCode = 1; // Tandai exit code error non-zero lalu keluar rapi lewat blok finally
      return;
    }

    // ------------------------------------------------------------------------
    // 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
    // ------------------------------------------------------------------------
    const totalBelanjaKotor: number = hitungTotalKeranjang(
      hargaBarang,
      keranjangPilihan,
      keranjangQty,
      subtotalItem,
      KAPASITAS_KERANJANG,
    );

    // Evaluasi diskon: pakai Math.trunc agar hasil pembagian bulat identik dengan integer C++
    let diskonBelanja: number = 0;
    if (totalBelanjaKotor >= BATAS_MIN_DISKON) {
      diskonBelanja = Math.trunc((totalBelanjaKotor * PERSEN_DISKON) / 100);
    }
    const totalTagihanAkhir: number = totalBelanjaKotor - diskonBelanja;

    // ------------------------------------------------------------------------
    // 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
    // ------------------------------------------------------------------------
    console.log("\n--- PROSES PEMBAYARAN TUNAI ---");
    console.log(`Total Belanja Kotor       : ${formatRupiah(totalBelanjaKotor)}`);
    console.log(`Diskon Belanja (${PERSEN_DISKON}%)       : ${formatRupiah(diskonBelanja)}`);
    console.log(`Total Tagihan Akhir       : ${formatRupiah(totalTagihanAkhir)}`);

    const uangBayar: number | null = await bacaNominalAman("Masukkan Uang Tunai (Rp)  : ");
    if (uangBayar === null) {
      process.exitCode = 1;
      return;
    }
    if (uangBayar < 0) {
      console.error("[Error]: Uang tunai tidak boleh bernilai negatif.");
      process.exitCode = 1;
      return;
    }
    if (uangBayar < totalTagihanAkhir) {
      console.log(
        `[Info]: Uang tunai kurang sebesar ${formatRupiah(totalTagihanAkhir - uangBayar)}.`,
      );
    }

    const uangKembalian: number = uangBayar - totalTagihanAkhir;

    // ------------------------------------------------------------------------
    // 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
    // ------------------------------------------------------------------------
    tampilkanStruk(
      katalogBarang,
      hargaBarang,
      keranjangPilihan,
      keranjangQty,
      subtotalItem,
      KAPASITAS_KERANJANG,
      namaPengembang,
      totalBelanjaKotor,
      diskonBelanja,
      totalTagihanAkhir,
      uangBayar,
      uangKembalian,
    );
    tampilkanFooter(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram);
  } finally {
    // Wajib menutup readline Interface agar event loop Node.js berhenti bersih tanpa menggantung
    rl.close();
  }
}

main().catch((err: unknown): void => {
  rl.close();
  const pesan: string = err instanceof Error ? err.message : String(err);
  console.error(`[Error]: Terjadi kegagalan runtime tak terduga: ${pesan}`);
  process.exitCode = 1;
});

// ============================================================================
// IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
// ============================================================================

/**
 * Memformat bilangan bulat menjadi format mata uang Indonesia, misal 116000 -> "Rp 116.000".
 */
function formatRupiah(nominal: number): string {
  const negatif: boolean = nominal < 0;
  const nilaiAbs: number = negatif ? -nominal : nominal;
  const angkaStr: string = Math.trunc(nilaiAbs).toString(); // Padanan std::to_string() di C++
  let terformat: string = "";
  const panjang: number = angkaStr.length;

  // Loop dari digit paling kiri ke kanan; sisipkan titik jika sisa digit kelipatan 3
  for (let i: number = 0; i < panjang; i++) {
    terformat += angkaStr[i];
    const sisaDigit: number = panjang - 1 - i;
    if (sisaDigit > 0 && sisaDigit % 3 === 0) {
      terformat += ".";
    }
  }

  return (negatif ? "Rp -" : "Rp ") + terformat;
}

/**
 * Membaca masukan bilangan bulat secara aman terhadap teks non-numerik dan EOF.
 */
async function bacaAngkaAman(prompt: string): Promise<number | null> {
  process.stdout.write(prompt);
  while (true) {
    const hasilIter = await lineIter.next();
    if (hasilIter.done) {
      console.error("\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca.");
      return null;
    }
    const bersih: string = hasilIter.value.trim();
    if (bersih.length === 0) {
      continue; // Lewati baris kosong agar selaras dengan perilaku `cin >>` di C++
    }
    if (!/^[+-]?\d+$/.test(bersih)) {
      console.error("[Error]: Input tidak valid! Harap masukkan angka bulat.");
      return null;
    }
    const nilai: number = Number(bersih);
    if (!Number.isSafeInteger(nilai)) {
      console.error("[Error]: Input tidak valid! Harap masukkan angka bulat.");
      return null;
    }
    return nilai;
  }
}

/**
 * Membaca nominal pembayaran tunai secara aman terhadap teks non-numerik dan EOF.
 */
async function bacaNominalAman(prompt: string): Promise<number | null> {
  process.stdout.write(prompt);
  while (true) {
    const hasilIter = await lineIter.next();
    if (hasilIter.done) {
      console.error(
        "\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca.",
      );
      return null;
    }
    const bersih: string = hasilIter.value.trim();
    if (bersih.length === 0) {
      continue;
    }
    if (!/^[+-]?\d+$/.test(bersih)) {
      console.error("[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.");
      return null;
    }
    const nilai: number = Number(bersih);
    if (!Number.isSafeInteger(nilai)) {
      console.error("[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.");
      return null;
    }
    return nilai;
  }
}

/**
 * Mencetak Header awal program lengkap dengan identitas Aturan 12.
 */
function tampilkanHeader(
  namaPengembang: string,
  namaMahasiswa: string,
  npmMahasiswa: string,
  kelasMahasiswa: string,
  versiProgram: string,
): void {
  const garisSamaDengan: string = "=".repeat(70); // Method .repeat(70) menggantikan setfill('=') << setw(70) C++
  console.log(garisSamaDengan);
  console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR ${versiProgram}`);
  console.log(`Pengembang : ${namaPengembang}`);
  console.log(`Programmer : ${namaMahasiswa}`);
  console.log(`NPM        : ${npmMahasiswa}`);
  console.log(`Kelas      : ${kelasMahasiswa}`);
  console.log(garisSamaDengan);
}

/**
 * Menelusuri array katalogBarang menggunakan for-loop (prinsip DRY: tulis pola 1x, ulang N kali).
 */
function tampilkanEtalase(
  katalogBarang: string[][],
  hargaBarang: number[],
  jumlahBarang: number,
): void {
  const garisStrip: string = "-".repeat(70);
  console.log("\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---");
  console.log(garisStrip);
  // padEnd(N) menyelaraskan lebar kolom rata kiri identik dengan `left << setw(N)` di C++
  console.log(
    "No".padEnd(4) +
      "Kode".padEnd(8) +
      "Nama Produk".padEnd(26) +
      "Kategori".padEnd(14) +
      "Harga".padEnd(18),
  );
  console.log(garisStrip);

  // Counted loop: berjalan dari indeks 0 sampai (jumlahBarang - 1) agar terhindar dari Off-By-One Error
  for (let i: number = 0; i < jumlahBarang; i++) {
    console.log(
      String(i + 1).padEnd(4) +
        katalogBarang[i][0].padEnd(8) +
        katalogBarang[i][1].padEnd(26) +
        katalogBarang[i][2].padEnd(14) +
        formatRupiah(hargaBarang[i]).padEnd(18),
    );
  }

  console.log(garisStrip);
  console.log(
    `[Info]: ${jumlahBarang} produk berhasil dimuat ke etalase secara otomatis via for-loop.`,
  );
}

/**
 * Mengumpulkan pilihan barang & kuantitas pelanggan sebanyak kapasitasKeranjang via for-loop.
 */
async function prosesInputKeranjang(
  katalogBarang: string[][],
  jumlahBarang: number,
  kapasitasKeranjang: number,
  keranjangPilihan: number[],
  keranjangQty: number[],
): Promise<boolean> {
  console.log(
    `\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: ${kapasitasKeranjang} ITEM BELANJA) ---`,
  );

  for (let j: number = 0; j < kapasitasKeranjang; j++) {
    const promptPilih: string = `Pilih Nomor Barang ke-${j + 1} (1-${jumlahBarang}) : `;
    const nomorPilihan: number | null = await bacaAngkaAman(promptPilih);
    if (nomorPilihan === null) {
      return false;
    }
    if (nomorPilihan < 1 || nomorPilihan > jumlahBarang) {
      console.error(
        `[Error]: Nomor barang ${nomorPilihan} di luar rentang menu (1-${jumlahBarang}).`,
      );
      return false;
    }

    const idx: number = nomorPilihan - 1; // Konversi nomor menu (mulai 1) ke indeks array (mulai 0)
    keranjangPilihan[j] = idx;

    const promptQty: string = `Jumlah Beli ${katalogBarang[idx][1]} : `;
    const qty: number | null = await bacaAngkaAman(promptQty);
    if (qty === null) {
      return false;
    }
    if (qty <= 0) {
      console.error("[Error]: Jumlah beli harus lebih besar dari 0.");
      return false;
    }
    keranjangQty[j] = qty;
  }

  return true;
}

/**
 * Menghitung subtotal tiap item keranjang sekaligus mengakumulasi totalBelanjaKotor via for-loop.
 */
function hitungTotalKeranjang(
  hargaBarang: number[],
  keranjangPilihan: number[],
  keranjangQty: number[],
  subtotalItem: number[],
  kapasitasKeranjang: number,
): number {
  let totalBelanjaKotor: number = 0; // Accumulator variable: wajib diinisialisasi 0 sebelum loop!

  for (let j: number = 0; j < kapasitasKeranjang; j++) {
    const idx: number = keranjangPilihan[j];
    subtotalItem[j] = keranjangQty[j] * hargaBarang[idx];
    totalBelanjaKotor += subtotalItem[j]; // Operator += menambah nilai accumulator di tiap iterasi
  }

  return totalBelanjaKotor;
}

/**
 * Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang.
 */
function tampilkanStruk(
  katalogBarang: string[][],
  hargaBarang: number[],
  keranjangPilihan: number[],
  keranjangQty: number[],
  subtotalItem: number[],
  kapasitasKeranjang: number,
  namaKasir: string,
  totalBelanjaKotor: number,
  diskonBelanja: number,
  totalTagihanAkhir: number,
  uangBayar: number,
  uangKembalian: number,
): void {
  const garisSamaDengan: string = "=".repeat(70);
  const garisStrip: string = "-".repeat(70);

  console.log(`\n${garisSamaDengan}`);
  console.log("                     STRUK PEMBELIAN KONSUMEN");
  console.log("                       WARUNG MAKMUR JAYA");
  console.log(`                    Kasir : ${namaKasir}`);
  console.log(garisSamaDengan);
  console.log(
    "No".padEnd(4) +
      "Nama Produk".padEnd(26) +
      "Harga".padEnd(16) +
      "Qty".padEnd(6) +
      "Subtotal".padEnd(18),
  );
  console.log(garisStrip);

  for (let j: number = 0; j < kapasitasKeranjang; j++) {
    const idx: number = keranjangPilihan[j];
    console.log(
      String(j + 1).padEnd(4) +
        katalogBarang[idx][1].padEnd(26) +
        formatRupiah(hargaBarang[idx]).padEnd(16) +
        String(keranjangQty[j]).padEnd(6) +
        formatRupiah(subtotalItem[j]).padEnd(18),
    );
  }

  console.log(garisStrip);
  console.log(`Total Belanja Kotor       : ${formatRupiah(totalBelanjaKotor)}`);
  console.log(`Diskon Belanja (${PERSEN_DISKON}%)       : ${formatRupiah(diskonBelanja)}`);
  console.log(`Total Tagihan Akhir       : ${formatRupiah(totalTagihanAkhir)}`);
  console.log(garisStrip);
  console.log(`Uang Tunai Diserahkan     : ${formatRupiah(uangBayar)}`);
  console.log(`Uang Kembalian            : ${formatRupiah(uangKembalian)}`);
  console.log(garisSamaDengan);
}

/**
 * Mencetak Footer penutup program dengan seluruh identitas Aturan 12.
 */
function tampilkanFooter(
  namaPengembang: string,
  namaMahasiswa: string,
  npmMahasiswa: string,
  kelasMahasiswa: string,
  versiProgram: string,
): void {
  const garisSamaDengan: string = "=".repeat(70);
  console.log(`\n${garisSamaDengan}`);
  console.log(`PROGRAM TRANSAKSI SELESAI (${versiProgram})`);
  console.log("Terima kasih atas kunjungan Anda di Warung Makmur Jaya!");
  console.log(`Pengembang      : ${namaPengembang}`);
  console.log(`Dikerjakan oleh : ${namaMahasiswa} (${npmMahasiswa}) - Kelas: ${kelasMahasiswa}`);
  console.log(garisSamaDengan);
}

/*
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
 *    [Mulai: main()]
 *       |--> Inisialisasi konstanta, identitas Aturan 12, & array katalog 4 barang
 *       |--> tampilkanHeader()  : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
 *       |--> tampilkanEtalase() : for (i = 0 .. 3) cetak 4 barang acak otomatis
 *       |--> await prosesInputKeranjang() : for (j = 0 .. 1) input pilihan & qty + validasi EOF/range
 *       |--> hitungTotalKeranjang() : for (j = 0 .. 1) hitung subtotalItem[j] & akumulasi total
 *       |--> Evaluasi Diskon    : totalBelanjaKotor >= 100.000 ? Math.trunc(total * 5 / 100) : 0
 *       |--> Input Uang Bayar   : await bacaNominalAman() + hitung uangKembalian
 *       |--> tampilkanStruk()   : for (j = 0 .. 1) cetak item struk + ringkasan bayar
 *       |--> tampilkanFooter()  : Cetak penutup & watermark identitas lengkap
 *       |--> finally            : rl.close() menutup stream input secara bersih
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA BAHASA (ATURAN 13)
 *    a) `node:readline` & `Symbol.asyncIterator`:
 *       - Di C++, `std::cin >>` bekerja secara sinkron (blocking). Di Node.js,
 *         I/O berbasis event loop asinkron sehingga input terminal dibaca lewat
 *         `readline.createInterface({ input: process.stdin })`.
 *       - Memakai `rl[Symbol.asyncIterator]()` lebih aman dibanding memanggil
 *         `rl.question()` berulang kali ketika input berasal dari pipe/file,
 *         karena iterator mengantrikan seluruh baris sebelum event `close`
 *         memutus pembacaan baris berikutnya, dan otomatis mengembalikan
 *         `{ done: true }` saat EOF tercapai.
 *       - Pengelolaan resource via `try ... finally { rl.close(); }` dan
 *         `main().catch(...)` memastikan Node.js tidak meninggalkan handle
 *         stdin terbuka yang membuat proses menggantung.
 *    b) `String.prototype.padEnd(N)` & `.repeat(N)`:
 *       - Di C++, kita memerlukan `<iomanip>` (`setw`, `left`, `setfill`) yang
 *         mengubah state stream `cout`. Di TypeScript, `.padEnd(N)` dan
 *         `.repeat(N)` mengembalikan string baru secara stateless tanpa efek
 *         samping ke cetakan baris berikutnya.
 *    c) Strict Types & Pembagian `number` (`Math.trunc`):
 *       - Di TypeScript/JS, semua bilangan standar bertipe `number` (IEEE-754
 *         64-bit float, aman untuk integer hingga 2^53 - 1 / Number.MAX_SAFE_INTEGER).
 *       - Oleh karena itu, pembagian `(total * 5) / 100` bisa menghasilkan pecahan
 *         jika tidak dibulatkan ke bawah memakai `Math.trunc(...)` seperti C++.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
 *    a) Lupa `await` di Depan Fungsi `async`:
 *       Memanggil `bacaAngkaAman(...)` tanpa `await` mengembalikan objek
 *       `Promise`, bukan angka—TypeScript strict mode langsung menangkap bug ini!
 *    b) Lupa Menutup `rl.close()` Saat Error / Return Dini:
 *       Jika program keluar lebih awal tanpa memanggil `rl.close()`, Node.js
 *       bisa terus menunggu input dari terminal dan tidak pernah exit.
 *    c) Memakai `parseInt("12abc", 10)` Tanpa Regex Guard:
 *       `Number.parseInt("12abc", 10)` di JS/TS mengembalikan `12` alih-alih
 *       `NaN`! Validasi `/^[+-]?\d+$/` mencegah input rusak lolos diam-diam.
 *    d) Off-By-One Error (OBOE) pada `for`-loop:
 *       Menulis `i <= JUMLAH_BARANG` membuat `katalogBarang[4]` bernilai
 *       `undefined`, yang langsung memicu `TypeError` saat memanggil `.padEnd()`.
 * ============================================================================
 */
