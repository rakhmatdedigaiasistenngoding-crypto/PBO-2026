/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi TypeScript
 * Bahasa       : TypeScript (Node.js + tsx v4)
 * Target UI    : React (Web), React Native (Mobile), atau Electron (Desktop)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d21:
 * Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
 * kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
 * 1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
 *    biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
 * 2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
 *    'while (lanjutBelanja != 1 && lanjutBelanja != 0)' untuk menolak angka
 *    selain 1 dan 0 secara berulang hingga valid.
 * 3. Mempertahankan validasi kuantitas positif ('while (qtyInput <= 0)') dan
 *    validasi pembayaran kurang ('while (uangBayar < totalTagihanAkhir)').
 * 4. Menjaga keamanan aliran input asynchronous ('node:readline') terhadap
 *    input non-numerik dan kondisi End-Of-File (EOF) dengan exit code 1.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - TYPESCRIPT / AIRBNB & MDN):
 * - Variabel lokal, parameter, & fungsi : camelCase (contoh: lanjutBelanja,
 *   nomorPilihan, totalBelanjaKotor, bacaAngka).
 * - Konstanta konfigurasi / ukuran     : UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER,
 *   MAX_KERANJANG, BATAS_DISKON).
 * - Type Alias / Interface / Class     : PascalCase (contoh: HasilBacaAngka;
 *   Class OOP sendiri baru akan digunakan mulai Versi 3a).
 * - Kompromi Template Aturan 12 vs 4.3 : Variabel identitas template
 *   (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
 *   tetap memakai camelCase meski dideklarasikan dengan 'const', agar seragam
 *   sebagai slot biodata lintas 9 bahasa dan mudah dikenali pemula.
 *
 * CATATAN PARADIGMA & KOMPARASI C++ (ATURAN 2 & 13):
 * - Program ini masih menggunakan paradigma PROSEDURAL / MODULAR (BELUM
 *   memakai Class atau Object OOP!). Data disimpan dalam array primitif
 *   paralel, bukan atribut di dalam class, dan helper seperti bacaAngka()
 *   adalah fungsi independen, bukan method milik objek.
 * - Perbandingan sintaks dengan C++ (baseline):
 *   1. Di TypeScript, titik masuk program dikemas dalam async `main()`
 *      berbasis Promise tanpa perlu pembungkus class wajib seperti di Java.
 *   2. `console.log()` dan `process.stdout.write()` adalah padanan dari
 *      `cout <<` di C++, sedangkan `node:readline` + async iterator menggantikan
 *      `cin >>` yang bersifat blocking sinkron di C++.
 *   3. TypeScript menambahkan pengecekan tipe statis (`number`, `string`,
 *      `boolean`) di atas JavaScript mirip sistem tipe C++, namun seluruh angka
 *      (bulat maupun desimal) bertipe `number` (IEEE 754) sehingga pembagian
 *      integer wajib dibulatkan eksplisit dengan `Math.trunc()`.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
 *   (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
 * - Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
 */

import * as readline from "node:readline"; // Aturan 21: Pustaka built-in Node.js untuk membaca input baris per baris secara async

// Tipe struktur hasil baca angka (bukan Class OOP, murni type alias struktural)
type HasilBacaAngka = {
  ok: boolean;
  eof: boolean;
  value: number;
};

// Inisialisasi antarmuka readline di scope modul agar dapat ditutup rapi di main().catch()
const rl: readline.Interface = readline.createInterface({
  input: process.stdin,
  output: process.stdout,
});

// Async iterator menjaga antrean baris stdin saat input dipipa sebelum EOF
const lineIterator: AsyncIterator<string> = rl[Symbol.asyncIterator]();

/**
 * Fungsi async prosedural pembantu untuk membaca bilangan bulat dari terminal.
 * Membedakan input non-numerik dengan kondisi stream berakhir (EOF).
 */
async function bacaAngka(): Promise<HasilBacaAngka> {
  const hasil: IteratorResult<string> = await lineIterator.next();
  if (hasil.done) {
    return { ok: false, eof: true, value: 0 };
  }

  const trimmed: string = hasil.value.trim();
  // Regex /^[+-]?\d+$/ menolak string kosong, desimal ("1.5"), maupun teks campur ("12abc")
  if (!/^[+-]?\d+$/.test(trimmed)) {
    return { ok: false, eof: false, value: 0 };
  }

  const angka: number = Number.parseInt(trimmed, 10);
  if (!Number.isSafeInteger(angka)) {
    return { ok: false, eof: false, value: 0 };
  }

  return { ok: true, eof: false, value: angka };
}

/**
 * Prosedur modular untuk mencetak header identitas resmi (Aturan 12).
 */
function cetakHeaderIdentitas(
  versiProgram: string,
  namaPengembang: string,
  kelasMahasiswa: string,
  npmMahasiswa: string,
  namaMahasiswa: string
): void {
  console.log("======================================================================");
  console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR (${versiProgram})`);
  console.log("Praktikum Pemrograman Berorientasi Objek 2026/2027");
  console.log("----------------------------------------------------------------------");
  console.log(`PENGEMBANG      : ${namaPengembang}`);
  console.log(`KELAS           : ${kelasMahasiswa}`);
  console.log(`NPM             : ${npmMahasiswa}`);
  console.log(`NAMA MAHASISWA  : ${namaMahasiswa}`);
  console.log("======================================================================");
  console.log("");
}

/**
 * Prosedur modular untuk menampilkan etalase produk via 'for' loop.
 */
function cetakEtalaseProduk(
  jumlahMaster: number,
  katalogBarang: string[][],
  hargaBarang: number[]
): void {
  console.log("DAFTAR PRODUK PILIHAN DI ETALASE:");
  console.log("----------------------------------------------------------------------");
  // padEnd() adalah padanan dari left << setw(n) di C++ untuk meratakan kolom ke kiri
  console.log(
    "No".padEnd(4) +
      "Kode".padEnd(8) +
      "Nama Produk".padEnd(24) +
      "Kategori".padEnd(14) +
      "Harga Satuan"
  );
  console.log("----------------------------------------------------------------------");

  for (let i: number = 0; i < jumlahMaster; i++) {
    console.log(
      String(i + 1).padEnd(4) +
        katalogBarang[i][0].padEnd(8) +
        katalogBarang[i][1].padEnd(24) +
        katalogBarang[i][2].padEnd(14) +
        `Rp ${hargaBarang[i]}`
    );
  }

  console.log("----------------------------------------------------------------------");
  console.log(`[Info]: ${jumlahMaster} Produk berhasil dimuat ke etalase secara otomatis.`);
  console.log("");
}

/**
 * Prosedur modular untuk mencetak struk pembelian dan rincian pembayaran.
 */
function cetakStrukBelanja(
  namaPengembang: string,
  jumlahItemTerpilih: number,
  katalogBarang: string[][],
  hargaBarang: number[],
  keranjangPilihan: number[],
  keranjangQty: number[],
  subtotalItem: number[],
  totalBelanjaKotor: number,
  diskonBelanja: number,
  totalTagihanAkhir: number,
  uangBayar: number,
  uangKembalian: number
): void {
  console.log("======================================================================");
  console.log("                     STRUK PEMBELIAN KONSUMEN");
  console.log("                       WARUNG MAKMUR JAYA");
  console.log(`                    Kasir : ${namaPengembang}`);
  console.log("======================================================================");
  console.log(
    "No".padEnd(4) +
      "Nama Produk".padEnd(24) +
      "Harga Satuan".padEnd(16) +
      "Qty".padEnd(6) +
      "Subtotal"
  );
  console.log("----------------------------------------------------------------------");

  for (let j: number = 0; j < jumlahItemTerpilih; j++) {
    const idx: number = keranjangPilihan[j];
    console.log(
      String(j + 1).padEnd(4) +
        katalogBarang[idx][1].padEnd(24) +
        `Rp ${String(hargaBarang[idx]).padEnd(13)}` +
        String(keranjangQty[j]).padEnd(6) +
        `Rp ${subtotalItem[j]}`
    );
  }

  console.log("----------------------------------------------------------------------");
  console.log(`${"Total Belanja Kotor".padEnd(28)}: Rp ${totalBelanjaKotor}`);
  console.log(`${"Diskon Belanja (5%)".padEnd(28)}: Rp ${diskonBelanja}`);
  console.log(`${"Total Tagihan Akhir".padEnd(28)}: Rp ${totalTagihanAkhir}`);
  console.log("----------------------------------------------------------------------");
  console.log(`${"Uang Tunai Diserahkan".padEnd(28)}: Rp ${uangBayar}`);
  console.log(`${"Uang Kembalian".padEnd(28)}: Rp ${uangKembalian}`);
  console.log("======================================================================");
  console.log("");
}

/**
 * Prosedur modular untuk mencetak footer identitas wajib (Aturan 12).
 */
function cetakFooterIdentitas(
  versiProgram: string,
  namaPengembang: string,
  namaMahasiswa: string,
  npmMahasiswa: string,
  kelasMahasiswa: string
): void {
  console.log("======================================================================");
  console.log(`PROGRAM TRANSAKSI SELESAI (${versiProgram})`);
  console.log("Data transaksi ini divalidasi dan dioperasikan oleh:");
  console.log(`Pengembang : ${namaPengembang}`);
  console.log(`Mahasiswa  : ${namaMahasiswa} (${npmMahasiswa}) - Kelas ${kelasMahasiswa}`);
  console.log("======================================================================");
}

async function main(): Promise<void> {
  try {
    // ========================================================================
    // 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
    // ========================================================================
    const namaPengembang: string = "Rakhmat Dedi G";
    const namaMahasiswa: string = "Budi Santoso";
    const npmMahasiswa: string = "22081010099";
    const kelasMahasiswa: string = "IF-26-PBO";
    const versiProgram: string = "Versi 1d21";

    // ========================================================================
    // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    // ========================================================================
    // Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
    const JUMLAH_MASTER: number = 4;

    // Matriks 2D [Kode SKU, Nama Produk, Kategori] untuk 4 barang master acak
    const katalogBarang: string[][] = [
      ["BRG06", "Kopi Bubuk Mantap", "Minuman"],       // No. 6 (Genap)
      ["BRG17", "Kecap Manis Kental", "Bumbu Dapur"],  // No. 17 (Ganjil)
      ["BRG04", "Telur Ayam Negeri", "Sembako"],       // No. 4 (Genap)
      ["BRG09", "Mie Instan Kari Ayam", "Makanan"],    // No. 9 (Ganjil)
    ];

    // Array 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan katalogBarang
    const hargaBarang: number[] = [
      11000, // Harga BRG06 - Kopi Bubuk Mantap
      11500, // Harga BRG17 - Kecap Manis Kental
      28000, // Harga BRG04 - Telur Ayam Negeri
      3500,  // Harga BRG09 - Mie Instan Kari Ayam
    ];

    // ========================================================================
    // 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    cetakHeaderIdentitas(
      versiProgram,
      namaPengembang,
      kelasMahasiswa,
      npmMahasiswa,
      namaMahasiswa
    );

    // ========================================================================
    // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    // ========================================================================
    cetakEtalaseProduk(JUMLAH_MASTER, katalogBarang, hargaBarang);

    // ========================================================================
    // 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
    // ========================================================================
    // Array ukuran tetap (new Array(MAX_KERANJANG).fill(0)) meniru array statis C++
    const MAX_KERANJANG: number = 10;
    const keranjangPilihan: number[] = new Array<number>(MAX_KERANJANG).fill(0);
    const keranjangQty: number[] = new Array<number>(MAX_KERANJANG).fill(0);
    const subtotalItem: number[] = new Array<number>(MAX_KERANJANG).fill(0);

    let jumlahItemTerpilih: number = 0;
    let lanjutBelanja: number = 1; // Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

    console.log("--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---");
    while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG) {
      // process.stdout.write() mencetak prompt tanpa newline (mirip cout tanpa endl)
      process.stdout.write(`Pilih Nomor Barang di Etalase (1-${JUMLAH_MASTER}) : `);
      const hasilPilihan: HasilBacaAngka = await bacaAngka();

      if (!hasilPilihan.ok) {
        if (hasilPilihan.eof) {
          console.log("\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai.");
          process.exitCode = 1;
          return;
        }
        console.log("[Peringatan]: Pilihan nomor barang harus berupa angka!\n");
      } else if (hasilPilihan.value >= 1 && hasilPilihan.value <= JUMLAH_MASTER) {
        const idx: number = hasilPilihan.value - 1;

        // Validasi kuantitas positif via 'while' loop: tolak 0 atau angka minus
        let qtyInput: number = 0;
        while (qtyInput <= 0) {
          process.stdout.write(`Jumlah Beli ${katalogBarang[idx][1]} : `);
          const hasilQty: HasilBacaAngka = await bacaAngka();
          if (!hasilQty.ok) {
            if (hasilQty.eof) {
              console.log("\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas.");
              process.exitCode = 1;
              return;
            }
            qtyInput = 0;
            console.log("[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!");
          } else if (hasilQty.value <= 0) {
            qtyInput = hasilQty.value;
            console.log("[Peringatan]: Kuantitas harus minimal 1!");
          } else {
            qtyInput = hasilQty.value;
          }
        }

        // Simpan pilihan barang & kuantitas yang valid ke keranjang statis
        keranjangPilihan[jumlahItemTerpilih] = idx;
        keranjangQty[jumlahItemTerpilih] = qtyInput;
        jumlahItemTerpilih++;

        // Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
        if (jumlahItemTerpilih < MAX_KERANJANG) {
          process.stdout.write("Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ");
          const hasilMenu: HasilBacaAngka = await bacaAngka();
          if (!hasilMenu.ok) {
            if (hasilMenu.eof) {
              console.log("\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu.");
              process.exitCode = 1;
              return;
            }
            lanjutBelanja = -1; // Paksa masuk Menu Guarding agar user mengulang input
          } else {
            lanjutBelanja = hasilMenu.value;
          }

          // Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
          while (lanjutBelanja != 1 && lanjutBelanja != 0) {
            process.stdout.write(
              "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: "
            );
            const hasilGuard: HasilBacaAngka = await bacaAngka();
            if (!hasilGuard.ok) {
              if (hasilGuard.eof) {
                console.log("\n[Peringatan]: Input berakhir (EOF) pada validasi menu.");
                process.exitCode = 1;
                return;
              }
              lanjutBelanja = -1;
            } else {
              lanjutBelanja = hasilGuard.value;
            }
          }
          console.log("");
        } else {
          console.log(
            `[Info]: Batas maksimum buffer keranjang (${MAX_KERANJANG} item) telah tercapai!`
          );
          lanjutBelanja = 0;
          console.log("");
        }
      } else {
        console.log("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n");
      }
    }

    console.log(
      `[Info]: Pengisian keranjang belanja selesai. Total ${jumlahItemTerpilih} jenis barang dipilih.`
    );
    console.log("");

    // ========================================================================
    // 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
    // ========================================================================
    const BATAS_DISKON: number = 100000;
    const PERSEN_DISKON: number = 5;

    let totalBelanjaKotor: number = 0;
    for (let j: number = 0; j < jumlahItemTerpilih; j++) {
      const idx: number = keranjangPilihan[j];
      subtotalItem[j] = hargaBarang[idx] * keranjangQty[j];
      totalBelanjaKotor += subtotalItem[j];
    }

    let diskonBelanja: number = 0;
    if (totalBelanjaKotor >= BATAS_DISKON) {
      // Math.trunc() membuang pecahan desimal agar identik dengan pembagian int C++
      diskonBelanja = Math.trunc((totalBelanjaKotor * PERSEN_DISKON) / 100);
    }
    const totalTagihanAkhir: number = totalBelanjaKotor - diskonBelanja;

    // ========================================================================
    // 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
    // ========================================================================
    console.log("======================================================================");
    console.log(`Total Tagihan Kotor   : Rp ${totalBelanjaKotor}`);
    console.log(`Potongan Diskon (5%)  : Rp ${diskonBelanja}`);
    console.log(`Total Tagihan Akhir   : Rp ${totalTagihanAkhir}`);
    console.log("======================================================================");

    let uangBayar: number = -1;
    process.stdout.write("Masukkan Uang Tunai   : Rp ");
    while (true) {
      const hasilBayar: HasilBacaAngka = await bacaAngka();
      if (hasilBayar.ok) {
        uangBayar = hasilBayar.value;
        break;
      }
      if (hasilBayar.eof) {
        console.log("\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran.");
        process.exitCode = 1;
        return;
      }
      process.stdout.write(
        "[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp "
      );
    }

    // Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
    while (uangBayar < totalTagihanAkhir) {
      const uangKurang: number = totalTagihanAkhir - uangBayar;
      console.log(
        `[Peringatan]: Uang pembayaran kurang Rp ${uangKurang}! Total tagihan: Rp ${totalTagihanAkhir}`
      );
      process.stdout.write("Silakan masukkan nominal uang yang mencukupi: Rp ");
      const hasilLunas: HasilBacaAngka = await bacaAngka();
      if (!hasilLunas.ok) {
        if (hasilLunas.eof) {
          console.log("\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran.");
          process.exitCode = 1;
          return;
        }
        uangBayar = 0; // Reset ke 0 agar loop kurang bayar meminta nominal valid
        console.log("[Peringatan]: Nominal harus berupa angka bulat!");
      } else {
        uangBayar = hasilLunas.value;
      }
    }

    const uangKembalian: number = uangBayar - totalTagihanAkhir;
    console.log("");

    // ========================================================================
    // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
    // ========================================================================
    cetakStrukBelanja(
      namaPengembang,
      jumlahItemTerpilih,
      katalogBarang,
      hargaBarang,
      keranjangPilihan,
      keranjangQty,
      subtotalItem,
      totalBelanjaKotor,
      diskonBelanja,
      totalTagihanAkhir,
      uangBayar,
      uangKembalian
    );

    // ========================================================================
    // 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    // ========================================================================
    cetakFooterIdentitas(
      versiProgram,
      namaPengembang,
      namaMahasiswa,
      npmMahasiswa,
      kelasMahasiswa
    );
  } finally {
    // Pastikan interface readline selalu ditutup agar proses Node.js tidak menggantung
    rl.close();
  }
}

// Menjalankan main() dan memastikan handle rl ditutup jika terjadi error tak terduga
main().catch((err: unknown) => {
  console.error("[Galat Sistem]:", err);
  rl.close();
  process.exitCode = 1;
});

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi rl & Identitas + 4 Data Master] -> [cetakHeaderIdentitas()]
 *    -> [cetakEtalaseProduk() via 'for']
 *    -> [Loop Keranjang: while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)]
 *         |-> [await bacaAngka() Nomor Barang 1-4 + Guard Non-Numerik / EOF -> exitCode 1]
 *         |-> [Validasi Kuantitas: while (qtyInput <= 0)]
 *         |-> [Simpan ke Array Keranjang (keranjangPilihan, keranjangQty)]
 *         |-> [Fast-Key 1/0 + Menu Guarding: while (lanjutBelanja != 1 && lanjutBelanja != 0)]
 *    -> [Kalkulasi Subtotal, Total Kotor, & Diskon 5% via Math.trunc()]
 *    -> [Validasi Kurang Bayar: while (uangBayar < totalTagihanAkhir)]
 *    -> [cetakStrukBelanja() via 'for'] -> [cetakFooterIdentitas()]
 *    -> [finally: rl.close()] -> [Selesai]
 *
 * 2. CATATAN TEKNIS & PERBANDINGAN MENDALAM DENGAN C++:
 *    - Model I/O Asynchronous (`async`/`await`) vs Sinkron (`cin`): Di C++,
 *      `cin >>` memblokir seluruh thread program hingga user menekan Enter.
 *      Di Node.js/TypeScript, I/O bersifat non-blocking berbasis Event Loop,
 *      sehingga `main()` dibuat `async` agar kita bisa memakai `await` dan
 *      menulis alur `while` sekuensial yang tetap mudah dibaca pemula.
 *    - Async Iterator `rl[Symbol.asyncIterator]()` vs `rl.question()`: Ketika
 *      input di-pipe otomatis lewat file/test runner, `stdin` bisa mengirim
 *      banyak baris sekaligus lalu menutup stream sebelum semua `await` selesai.
 *      Memakai async iterator memastikan seluruh baris di antrean terbaca habis
 *      sebelum sinyal `done: true` (EOF) dikembalikan.
 *    - Type Annotation vs Static Compilation C++: TypeScript memeriksa kecocokan
 *      tipe (`number`, `string`, `HasilBacaAngka`) sebelum dijalankan lewat
 *      `tsx`, namun di runtime semua angka tetap IEEE 754 `number`, sehingga
 *      `Math.trunc()` wajib dipakai untuk menyamai pembagian integer C++.
 *
 * 3. DEEP-DIVE PUSTAKA & FITUR YANG DIGUNAKAN (ATURAN 21):
 *    - `node:readline`: Modul standar Node.js untuk membaca stream input per
 *      baris (`\n`). Objek `rl` membuka listener pada `process.stdin`; jika
 *      lupa memanggil `rl.close()`, Event Loop Node.js akan tetap aktif dan
 *      program tidak pernah keluar ke terminal.
 *    - `process.exitCode = 1`: Lebih aman daripada `process.exit(1)` karena
 *      memberi kesempatan blok `finally` menutup `rl` dan mengosongkan buffer
 *      `stdout` sebelum proses berakhir dengan kode keluar 1.
 *    - `String.prototype.padEnd(width)`: Menggantikan `left << setw(width)`
 *      di C++ `<iomanip>`, bersifat tidak menempel (stateless) per string.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memakai `Number("   ")` atau `parseInt("12abc", 10)` tanpa validasi
 *      regex: `Number("")` bernilai `0` (bisa lolos sebagai pilihan `0 = Selesai`!)
 *      sedangkan `parseInt("12abc", 10)` mengembalikan `12`. Regex `/^[+-]?\d+$/`
 *      mencegah bug tersembunyi tersebut.
 *    - Lupa memanggil `rl.close()` di `finally` maupun `main().catch(...)`:
 *      membuat terminal hang setelah transaksi selesai atau saat error.
 *    - Jebakan De Morgan pada Menu Guarding: `lanjutBelanja != 1 || lanjutBelanja != 0`
 *      selalu bernilai `true` (infinite loop). Harus memakai `&&`.
 * ============================================================================
 */
