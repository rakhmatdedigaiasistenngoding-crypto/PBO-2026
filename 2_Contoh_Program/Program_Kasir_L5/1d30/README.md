# Dokumentasi Program Kasir Warung Makmur Jaya - Versi 1d30

Selamat datang di modul dokumentasi resmi **Program Kasir Warung Makmur Jaya - Versi 1d30**.  
Modul ini merupakan bagian dari kurikulum mata kuliah **Pemrograman Berorientasi Objek (PBO) 2026**, yang dirancang bertahap (*scaffolding*) dari paradigma prosedural menuju konsep PBO murni dan arsitektur MVC.

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## DAFTAR ISI
1. [BAGIAN 1: Identitas & Fokus Utama Versi 1d30](#bagian-1-identitas--fokus-utama-versi-1d30)
2. [BAGIAN 2: Karakteristik Data & Metode Missing Code](#bagian-2-karakteristik-data--metode-missing-code)
3. [BAGIAN 3: Tabel Komparasi Sintaks & Pustaka Lintas 9 Bahasa](#bagian-3-tabel-komparasi-sintaks--pustaka-lintas-9-bahasa)
4. [BAGIAN 4: Pusat Rangkuman Tugas Modifikasi Mahasiswa](#bagian-4-pusat-rangkuman-tugas-modifikasi-mahasiswa)
5. [BAGIAN 5: Konteks Roadmap & Gambaran Fitur Masa Depan](#bagian-5-konteks-roadmap--gambaran-fitur-masa-depan)
6. [BAGIAN 6: Poin Penting Transisi PBO](#bagian-6-poin-penting-transisi-pbo)
7. [BAGIAN 7: Daftar Berkas & Panduan Eksekusi (How to Run)](#bagian-7-daftar-berkas--panduan-eksekusi-how-to-run)

---

## BAGIAN 1: IDENTITAS & FOKUS UTAMA VERSI 1d30

* **Nama Program**: Program Kasir Warung Makmur Jaya
* **Versi Program**: **Versi 1d30** (Sesi Kasir Berulang via `do-while` & Rekapitulasi Shift Multi-Pelanggan)
* **Paradigma**: Pemrograman Prosedural (Penguatan Struktur Kontrol Perulangan Kondisi Akhir / *Post-Condition Loop*)
* **Studi Kasus Terpadu**: Warung Makmur Jaya (identik di seluruh 9 bahasa pemrograman)

### Mengapa Versi 1d30 Diperkenalkan?
Pada versi sebelumnya (`1d20` dan `1d21`), sistem kasir sudah mendukung perulangan pengisian keranjang dinamis dengan pintasan numpad `1/0`, validasi kuantitas positif, dan pengaman uang bayar kurang (*underpayment*). Namun, program langsung berhenti setelah satu struk dicetak sehingga kasir harus menjalankan ulang aplikasi untuk setiap pembeli baru, serta belum mencatat total pelanggan dan omset harian dalam satu shift.

**Versi 1d30** menyelesaikan masalah tersebut melalui lima pilar teknis utama:
1. **Perulangan Kondisi Akhir (`do-while` Loop)**: Membungkus seluruh transaksi satu pelanggan di dalam blok `do { ... } while (lanjutSesi == 1);` (dan pola padanan `while True: ... if lanjut_sesi != 1: break` pada Python) sehingga kasir dipastikan melayani minimal **1 pelanggan** sebelum diminta konfirmasi apakah masih ada pelanggan berikutnya.
2. **Pembersihan Status Antar-Sesi (*State Reset*)**: Di awal setiap putaran blok `do`, seluruh variabel transaksi dan array/list keranjang pelanggan (`keranjangPilihan`, `keranjangQty`, `subtotalItem`, `jumlahItemTerpilih`, `totalBelanjaKotor`, `diskonBelanja`, `totalTagihanAkhir`, `uangBayar`, `uangKembalian`) di-reset ke nilai awal `0` agar belanjaan pelanggan sebelumnya tidak bocor ke sesi berikutnya.
3. **Akumulator Harian di Luar Loop**: Variabel `totalPelanggan` dan `totalPendapatanKasir` (`total_pelanggan` dan `total_pendapatan_kasir` di Python) dideklarasikan **di luar** blok `do-while` agar nilainya bertahan antar-sesi dan dapat dicetak pada **Laporan Rekapitulasi Penjualan Harian Kasir** saat kasir memilih tutup shift (`0`).
4. **Pengaman Menu Biner (`1/0`) Berbasis Hukum De Morgan**: Konfirmasi tambah barang dan konfirmasi lanjut sesi pelanggan dijaga oleh fungsi pembantu (`konfirmasiBinerAman` / `KonfirmasiBinerAman` / `konfirmasi_biner_aman`) memakai syarat `hasil != 1 && hasil != 0` agar masukan selain `1` dan `0` langsung ditolak tanpa keluar dari program.
5. **Pembacaan Input Defensif & Aman EOF**: Fungsi pembacaan angka (`bacaAngkaAman` / `BacaAngkaAman` / `baca_angka_aman`) memvalidasi angka bulat agar masukan huruf/simbol tidak memicu *infinite loop* atau *crash*, serta menghentikan loop secara bersih apabila aliran masukan mencapai *End-Of-File* (EOF).

### Perbandingan Tiga Struktur Perulangan di Versi 1d30
| Jenis Loop | Evaluasi Kondisi | Peran Nyata di `Program_Kasir_1d30` |
| :--- | :---: | :--- |
| **`for`** | Awal (*Pre-test*) | Menampilkan 4 produk etalase dan mencetak baris item serta menghitung subtotal pada struk belanja. |
| **`while`** | Awal (*Pre-test*) | Mengawal input keranjang (`lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG`), kuantitas `<= 0`, kurang bayar (`uangBayar < totalTagihanAkhir`), dan *Menu Guarding* `1/0`. |
| **`do-while`** | Akhir (*Post-test*) | Mengendalikan siklus sesi multi-pelanggan: transaksi pelanggan pertama dijalankan dulu, baru di akhir ditanya `1 = Ya, 0 = Tutup Kasir`. |

---

## BAGIAN 2: KARAKTERISTIK DATA & METODE MISSING CODE

### 2.1 Master Data Contoh Dosen (4 Produk Acak Non-Sekuensial)
Sesuai metode evaluasi pembelajaran (**The Missing Code Method**), program contoh dosen pada seluruh 9 bahasa hanya memuat **tepat 4 barang** gabungan nomor urut ganjil dan genap dengan urutan acak (tidak berurutan seperti Tabel Master 20 Produk):

| No. Etalase | Kode SKU | Nama Produk | Kategori | Harga Satuan |
| :---: | :---: | :--- | :--- | :---: |
| 1 | `BRG11` | Sabun Mandi Antiseptik | Perlengkapan Rumah | Rp 5.000 |
| 2 | `BRG16` | Saus Sambal Pedas | Bumbu Dapur | Rp 8.500 |
| 3 | `BRG13` | Pasta Gigi Herbal | Perlengkapan Rumah | Rp 14.500 |
| 4 | `BRG10` | Biskuit Kelapa Gurih | Makanan | Rp 9.000 |

### 2.2 Parameter Kapasitas, Diskon, & Identitas Template
* **Konstanta Kapasitas**:
  * Jumlah produk etalase contoh: `JUMLAH_MASTER = 4` (`jumlahMaster = 4` di Dart).
  * Kapasitas keranjang contoh per sesi: `MAX_KERANJANG = 10` (`maxKeranjang = 10` di Dart).
* **Aturan Diskon Contoh**: Jika `totalBelanjaKotor >= 100000`, program memberikan diskon **5%** menggunakan pembagian bilangan bulat (`totalBelanjaKotor * 5 / 100` di C++/Java/Kotlin/C#, `(totalBelanjaKotor * 5) ~/ 100` di Dart, `Math.trunc((totalBelanjaKotor * 5) / 100)` di JS/TS, `total_belanja_kotor * 5 // 100` di Python, dan `intdiv($totalBelanjaKotor * 5, 100)` di PHP).
* **Konstanta/Variabel Template Identitas (Header, Struk, Rekap, Footer)**:
  * `namaPengembang` (`nama_pengembang` di Python): `"Rakhmat Dedi G"` — dicetak pada Header, baris `Kasir : ...` pada Struk, baris `Penanggung Jawab : ...` pada Rekapitulasi, dan Footer.
  * `namaMahasiswa` (`nama_mahasiswa` di Python): `"Budi Santoso"`.
  * `npmMahasiswa` (`npm_mahasiswa` di Python): `"22081010099"`.
  * `kelasMahasiswa` (`kelas_mahasiswa` di Python): `"IF-26-PBO"`.
  * `versiProgram` (`versi_program` di Python): `"Versi 1d30"`.

### 2.3 Elemen yang Sengaja Dihilangkan (*Missing Code*)
1. **Jumlah item etalase** pada kode contoh dibatasi 4 barang dan kapasitas keranjang `10` item (mahasiswa wajib melengkapi menjadi **10 barang** dan kapasitas **`20`** item).
2. **Atribut Stok Gudang** (bilangan bulat) dan **Satuan/Ukuran Kemasan** (teks) sengaja dihilangkan dari `katalogBarang` dan `hargaBarang` agar mahasiswa menganalisis tipe data array yang tepat dan menamainya dengan akhiran `_NPM`.

---

## BAGIAN 3: TABEL KOMPARASI SINTAKS & PUSTAKA LINTAS 9 BAHASA

Tabel di bawah ini merangkum implementasi aktual pada kesembilan berkas kode sumber `Program_Kasir_1d30.*`.

### 3.1 Komparasi Struktur Bahasa, Loop `do-while`, Pembagian Bulat, & Naming Convention

| Bahasa | Pembungkus `main` & Tipe | Sintaks Loop Sesi (`do-while`) | Pembagian Bulat Diskon 5% | Standar Penamaan di Kode |
| :--- | :--- | :--- | :--- | :--- |
| **C++** | Fungsi bebas `int main()` (tanpa class); *statically typed* | `do { ... } while (lanjutSesi == 1);` (wajib `;`) | `totalBelanjaKotor * 5 / 100` (otomatis *integer division*) | C++ Core Guidelines: fungsi/variabel `camelCase`, konstanta `UPPER_SNAKE_CASE` |
| **Java** | Wajib `public class Program_Kasir_1d30` + `public static void main(String[] args)` | `do { ... } while (lanjutSesi == 1L);` (wajib `;`) | `totalBelanjaKotor * 5L / 100L` (otomatis *integer division*) | Oracle Java Conventions: class `Program_Kasir_1d30`, method/var `camelCase`, `static final` `UPPER_SNAKE_CASE` |
| **Kotlin** | Top-level `fun main()` (tanpa class); *statically typed* + null safety (`Long?`) | `do { ... } while (lanjutSesi == 1L)` (tanpa wajib `;`) | `totalBelanjaKotor * 5L / 100L` (`Long` *integer division*) | Kotlin Coding Conventions: fungsi/var `camelCase`, `const val` `UPPER_SNAKE_CASE` |
| **C#** | Wajib `class Program_Kasir_1d30` + `static void Main()` (kompatibel **C# 5**) | `do { ... } while (lanjutSesi == 1);` (wajib `;`) | `totalBelanjaKotor * 5 / 100` (`long` *integer division*) | Microsoft .NET Guidelines: class & method `PascalCase` (`FormatRupiah`, `BacaAngkaAman`), var lokal `camelCase` |
| **Dart** | Top-level `void main()` memanggil `jalankanKasir()`; *sound null safety* (`int?`) | `do { ... } while (lanjutSesi == 1);` (wajib `;`) | `(totalBelanjaKotor * 5) ~/ 100` (operator khusus `~/`) | Effective Dart: fungsi, variabel, & `const` memakai `lowerCamelCase` (`jumlahMaster`, `maxKeranjang`) |
| **TypeScript** | Fungsi asinkron bebas `async function main(): Promise<void>` | `do { ... } while (lanjutSesi === 1);` (strict `===`) | `Math.trunc((totalBelanjaKotor * 5) / 100)` | TypeScript/Microsoft Guidelines: fungsi/var `camelCase`, konstanta `UPPER_SNAKE_CASE` |
| **JavaScript** | Fungsi asinkron bebas `async function main()` (CommonJS Node.js) | `do { ... } while (lanjutSesi === 1);` (strict `===`) | `Math.trunc((totalBelanjaKotor * 5) / 100)` | Airbnb/MDN Style Guide: fungsi/var `camelCase`, konstanta `UPPER_SNAKE_CASE` |
| **Python** | Fungsi bebas `def main() -> None:` + `if __name__ == "__main__":` | **Tidak punya `do-while`**: `while True: ... if lanjut_sesi != 1: break` | `total_belanja_kotor * 5 // 100` (operator `//`) | PEP 8 Style Guide: fungsi & seluruh var/identitas `snake_case`, konstanta `UPPER_SNAKE_CASE` |
| **PHP** | Fungsi bebas `function main(): void` + `main();` (variabel `$`) | `do { ... } while ($lanjutSesi == 1);` (wajib `;`) | `intdiv($totalBelanjaKotor * 5, 100)` | PHP-FIG PSR-1/PSR-12: fungsi/var `camelCase` (`$totalPelanggan`), `const` `UPPER_SNAKE_CASE` |

### 3.2 Komparasi Pustaka/Modul, Input Defensif & EOF, Format Tabel, & Penanganan Error

| Bahasa | Pustaka / Modul yang Dipakai | Pembacaan Input Aman & Deteksi EOF | Pemformatan Kolom & Rupiah | Penanganan Error / Penutupan Resource |
| :--- | :--- | :--- | :--- | :--- |
| **C++** | `<iostream>`, `<string>`, `<iomanip>`, `<limits>` | `cin >> hasil`; cek `cin.eof()`, reset salah via `cin.clear()` + `cin.ignore(numeric_limits<streamsize>::max(), '\n')` | `left`, `setfill(' ')`, `setw(N)` + `formatRupiah()` manual via `to_string()` | `return 0;` di akhir `main()` |
| **Java** | `java.util.Locale`, `java.util.Scanner` | `scanner.useLocale(Locale.US)`; cek `!scanner.hasNext()` (EOF -> `null`), `hasNextLong()`, buang salah via `scanner.next()` + `scanner.nextLine()` | `String.format("%-Ns", ...)` + `formatRupiah()` dengan `StringBuilder.reverse()` | `try (Scanner scanner = ...)` (*try-with-resources*) + `catch (Exception ex)` -> `System.exit(1)` |
| **Kotlin** | `java.util.Locale`, `java.util.Scanner`, `kotlin.system.exitProcess` | `Scanner(System.`in`)` + `useLocale(Locale.US)`; cek `!scanner.hasNext()`, `Long?` + Elvis operator `?:` | `.padEnd(N)` & string template `"$var"` + `formatRupiah()` (`StringBuilder` + `downTo`) | `try { ... } catch ... finally { scanner.close() }`, error fatal panggil `exitProcess(1)` |
| **C#** | `System`, `System.Collections.Generic`, `System.Text` | `Queue<string>` + `Console.ReadLine()` (`null` = EOF) + `Split(...)` + `long.TryParse(token, out hasil)` | `string.Format("{0,-N}", ...)` (kompatibel **C# 5**, tanpa `$"..."`) + `FormatRupiah()` (`StringBuilder` + `Array.Reverse`) | `Console.OutputEncoding = new UTF8Encoding(false);` + `try ... catch` -> `Environment.Exit(1)` |
| **Dart** | `dart:io` | `stdin.readLineSync()` (`null` = EOF) + `int.tryParse(baris.trim())` | `rataKiri()` (`teks.padRight(lebar)`) + `formatRupiah()` (`StringBuffer` + `.split('').reversed.join()`) | `try { jalankanKasir(); } catch (err) { stderr.writeln(...); exit(1); }` |
| **TypeScript** | `import * as readline from 'readline';` | `rl[Symbol.asyncIterator]()` + `await it.next()` (`step.done` = EOF) + regex `/^-?\d+$/` + `Number.parseInt` + `Number.isSafeInteger` | `rataKiri()` (`teks.padEnd(lebar, ' ')`) + `Math.trunc().toString().replace(...)` | `try ... finally { rl.close(); }` dan `main().catch(...)` menutup `rl.close()` + `process.exitCode = 1` |
| **JavaScript** | `const readline = require('readline');` | `rl[Symbol.asyncIterator]()` + `await it.next()` (`step.done` = EOF) + regex `/^-?\d+$/` + `Number.parseInt` + `Number.isSafeInteger` | `rataKiri()` (`teks.padEnd(lebar, ' ')`) + `Math.trunc().toString().replace(...)` | `try ... finally { rl.close(); }` dan `main().catch(...)` menutup `rl.close()` + `process.exitCode = 1` |
| **Python** | `import sys` | `sys.stdout.write(prompt)`, `sys.stdout.flush()`, `sys.stdin.readline()` (`""` = EOF) + `int(teks)` dalam `try ... except ValueError` | f-string specifier `f"{teks:<N}"` + `f"{nominal:,}".replace(",", ".")` | Mengembalikan tuple `(False, 0)` saat EOF agar loop berhenti bersih |
| **PHP** | Built-in CLI PHP (`STDIN`, tanpa import eksternal) | `fgets(STDIN)` (`false` = EOF) + `preg_match('/^[+-]?\d+$/', $teks)` + pass-by-reference `int &$hasil` | `sprintf("%-Ns", ...)` + `number_format($nominal, 0, ',', '.')` | Cek `$baris === false` untuk menghentikan loop saat EOF |

### 3.3 Panduan Praktis & Jebakan Pemula pada Fitur Baru Versi 1d30
1. **Meletakkan Akumulator di Dalam `do`**: Menaruh `totalPelanggan = 0` atau `totalPendapatanKasir = 0` di dalam tubuh `do` menyebabkan data shift selalu ter-reset ke `0` setiap pelanggan baru datang. Akumulator wajib berada **di luar** loop `do-while`, sedangkan variabel keranjang dan tagihan wajib di-reset **di dalam** awal blok `do`.
2. **Kesalahan Logika De Morgan (`||` vs `&&`)**: Menulis `while (hasil != 1 || hasil != 0)` menghasilkan *infinite loop* karena setiap bilangan pasti berbeda dari salah satu antara `1` atau `0`. Pengaman menu wajib memakai operator DAN (`&&` di C++/Java/Kotlin/C#/Dart/JS/TS/PHP, `and` di Python).
3. **Lupa Titik Koma (`;`) Penutup `do-while`**: Pada C++, Java, C#, Dart, JS, TS, dan PHP, baris `} while (...);` **wajib** diakhiri `;` (berbeda dengan Kotlin yang opsional dan Python yang memakai `while True ... break`).
4. **Pembagian Bulat Diskon**: Di JavaScript, TypeScript, Dart, Python, dan PHP, operator `/` menghasilkan bilangan pecahan (*float*/*double*). Masing-masing bahasa di kode sumber menangani hal ini secara eksplisit (`Math.trunc`, `~/`, `//`, `intdiv`) agar nominal diskon selalu rupiah bulat.
5. **Kompatibilitas Compiler C# 5 (`csc.exe`)**: Kode C# di folder ini sengaja menghindari fitur C# 6+ seperti interpolasi `$"..."` maupun `out long pilihanMenu` sebaris; `long pilihanMenu;` dideklarasikan sebelum `BacaAngkaAman(..., out pilihanMenu)` dan teks diformat via `string.Format()`.
6. **Penutupan Resource `readline` (Node.js JS/TS)**: Karena `readline.createInterface` menahan *event loop* Node.js tetap hidup, kedua berkas `.js` dan `.ts` menutup `rl.close()` di blok `finally` maupun handler `main().catch(...)` agar proses tidak menggantung saat selesai atau saat terjadi galat.

---

## BAGIAN 4: PUSAT RANGKUMAN TUGAS MODIFIKASI MAHASISWA

Berdasarkan dokumen soal resmi [Soal_Program_Kasir_1d30.md](./Soal_Program_Kasir_1d30.md), mahasiswa wajib memodifikasi kode acuan dosen dengan rincian berikut:

1. **Penambahan 6 Barang Baru Bebas (Total 10 Barang di Etalase)**: Tambahkan 6 produk bebas dari Tabel Master 20 Produk (Bab 5 soal) ke dalam 4 produk acuan dosen sehingga etalase memuat **tepat 10 barang acak/bebas**.
2. **Melengkapi *Missing Code* (Stok & Satuan Berakhiran `_NPM`)**: Tambahkan struktur data **Stok Gudang** (bertipe `int`) dan **Satuan Ukuran** (bertipe `string`) untuk ke-10 produk dengan akhiran `_NPM` masing-masing (mis. `stokBarang_24060123`, `satuanBarang_24060123`).
3. **Kapasitas Keranjang Belanja**: Ubah batas kapasitas keranjang per sesi dari `10` menjadi **`MAX_KERANJANG = 20`**.
4. **Siklus Sesi Multi-Pelanggan (`do-while` Loop) & *Menu Guarding***:
   * Bungkus seluruh transaksi pelanggan dalam `do { ... } while (lanjutSesi_NPM == 1);`.
   * Tampilkan prompt `Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ` dan kawal dengan `while (lanjutSesi_NPM != 1 && lanjutSesi_NPM != 0)`.
5. **Pembersihan Status (*State Reset*)**: Pastikan variabel penghitung keranjang, subtotal, total kotor, diskon, uang bayar, dan kembalian di-reset ke `0` pada awal setiap putaran `do`.
6. **Akumulasi Rekapitulasi Kasir & Laporan Tutup Shift**: Deklarasikan `totalPelanggan_NPM = 0` dan `totalPendapatan_NPM = 0` di luar loop `do-while`, perbarui setelah tiap pembayaran sukses, dan cetak Laporan Rekapitulasi Penjualan Harian saat kasir memilih `0`.
7. **Skema Diskon Berdasarkan Digit Terakhir NPM** (untuk total belanja kotor $\ge$ Rp 100.000):
   * Digit terakhir NPM **Ganjil** (`1, 3, 5, 7, 9`): **Diskon 5%**.
   * Digit terakhir NPM **Genap** (`0, 2, 4, 6, 8`): **Diskon 10%**.
   * Total belanja di bawah Rp 100.000 tetap mendapat diskon **0%**.
8. **Penggantian Nama Kasir**: Ubah baris `Kasir : ...` pada struk dari `RAKHMAT DEDI G` menjadi **Nama Lengkap Mahasiswa** sendiri.
9. **Watermarking Identitas pada Output Terminal**: Isi template biodata (**Kelas**, **NPM**, **Nama Lengkap**) sehingga tercetak jelas pada **Header** (awal eksekusi) dan **Footer** (setelah tutup kasir).
10. **Implementasi & Pengumpulan 2 Bahasa**: Buat hasil modifikasi dalam **C++** dan **Java** dengan nama file `Program_Kasir_1d30_[NPM].cpp` dan `Program_Kasir_1d30_[NPM].java` (dikumpulkan tanpa arsip `.zip`/`.rar`/`.7z`).
11. **Batasan Ketat Pengerjaan**:
    * Wajib memakai `do-while` untuk sesi multi-pelanggan dan array statis primitif (`[]`), **dilarang** memakai `std::vector` (C++) atau `ArrayList`/`List` (Java).
    * **Dilarang** memakai Class/Object PBO murni maupun database eksternal.
12. **Pengujian Mandiri (*Blackbox Testing*)**: Lakukan uji coba mandiri mencakup seluruh 5 kasus uji pada Bab 8 dokumen soal (`TC-01` Happy Path 2 pelanggan, `TC-02` Menu Guarding sesi baru, `TC-03` integritas *State Reset*, `TC-04` *Underpayment Protection*, dan `TC-05` integritas watermarking & nama kasir).

---

## BAGIAN 5: KONTEKS ROADMAP & GAMBARAN FITUR MASA DEPAN

Versi **1d30** merupakan penutup seri kendali perulangan (`1d`) sebelum kode beralih ke dekomposisi fungsi dan paradigma berorientasi objek:

* **Sudah Selesai (Seri 1a – 1d30)**: Variabel dasar (`1a`), Array 1D (`1b`) & 2D (`1b1`), Percabangan SKU & menu (`1c11`–`1c40`), Perulangan `for` (`1d10`), `while` & `1/0` (`1d20`–`1d21`), serta `do-while` Multi-Session POS & Rekap Shift (**`1d30`**).
* **Fitur yang Sengaja BELUM Ada di Versi 1d30 (Hadir di Versi Mendatang)**:
  1. **Versi 2a (Modularisasi Prosedur & Fungsi Penuh)**: Pemecahan alur utama `main()` yang masih panjang ke dalam modul-modul bisnis terpisah (pencarian produk, kalkulasi diskon, pemrosesan pembayaran, pencatatan sesi).
  2. **Versi 2b (Persistensi Berkas / File I/O)**: Membaca daftar master produk dari berkas `katalog.csv` dan menyimpan riwayat transaksi permanen ke `transaksi.csv` (sehingga data rekap tidak hilang saat program ditutup).
  3. **Versi 3a (PBO Murni)**: Membungkus data barang, keranjang, dan kasir ke dalam entitas objek (`Class Barang`, `Class Transaksi`, `Class Kasir`) lengkap dengan enkapsulasi dan konstruktor.
  4. **Versi 3b (PBO Data Persistence)**: Menerapkan *Repository Pattern* / DAO untuk membaca dan menulis objek ke berkas atau SQLite.
  5. **Versi 4a (Antarmuka Grafis / GUI berbasis Arsitektur MVC)**: Menggabungkan Model PBO dengan framework UI resmi tiap bahasa (Qt untuk C++, JavaFX untuk Java, WPF/.NET MAUI/Blazor untuk C#, CustomTkinter/PyQt/Flet untuk Python, Laravel/MVC Native untuk PHP, React/React Native/Electron untuk JS/TS, Jetpack Compose untuk Kotlin, dan Flutter untuk Dart).

---

## BAGIAN 6: POIN PENTING TRANSISI PBO

Agar mahasiswa tidak bingung saat membandingkan 9 bahasa di Versi 1d30 menjelang materi PBO murni (Versi 3a):

### 6.1 Pergeseran Terminologi (Prosedural -> PBO)
| Konsep di Versi 1d30 (Prosedural) | Padanan di Versi PBO Murni (Versi 3a+) | Penjelasan Transisi |
| :--- | :--- | :--- |
| **Array Paralel / Matriks** (`katalogBarang[][]`, `hargaBarang[]`) | **Atribut / Field / Property** di dalam `Class Barang` | Data yang tadinya terpecah di beberapa array disatukan ke dalam satu cetak biru objek `Barang`. |
| **Subprogram Pembantu** (`formatRupiah`, `cetakStruk`, `tampilkanEtalase`) | **Method** milik `Class Kasir` / `Class Transaksi` | Fungsi independen berubah menjadi perilaku (*behavior*) yang menempel pada objek tertentu. |
| **Akumulator Sesi** (`totalPelanggan`, `totalPendapatanKasir`) | **State / Instance Field** milik `Class Kasir` | Status harian tidak lagi bergantung pada variabel lokal di `main()`, melainkan disimpan aman dan terenkapsulasi di dalam objek `Kasir`. |

### 6.2 Klarifikasi Struktur Sintaks Bahasa vs Paradigma Murni
* Pada **Java** (`public class Program_Kasir_1d30`) dan **C#** (`class Program_Kasir_1d30`), pembungkus `class` wajib ditulis secara sintaks agar kode dapat dikompilasi. Namun, seluruh helper dan data di dalamnya masih bertanda `static` tanpa instansiasi objek (`new Barang(...)`), sehingga **paradigmanya tetap 100% prosedural**.
* Pada **C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP**, fungsi utama (`main`) dan subprogram pembantu dapat ditulis langsung sebagai fungsi bebas / *top-level functions* tanpa pembungkus `class`.

---

## BAGIAN 7: DAFTAR BERKAS & PANDUAN EKSEKUSI (HOW TO RUN)

### 7.1 Daftar Berkas di Folder Ini
| Berkas | Keterangan |
| :--- | :--- |
| [Program_Kasir_1d30.cpp](./Program_Kasir_1d30.cpp) | Implementasi acuan Bahasa **C++** |
| [Program_Kasir_1d30.java](./Program_Kasir_1d30.java) | Implementasi acuan Bahasa **Java** |
| [Program_Kasir_1d30.kt](./Program_Kasir_1d30.kt) | Implementasi acuan Bahasa **Kotlin** |
| [Program_Kasir_1d30.cs](./Program_Kasir_1d30.cs) | Implementasi acuan Bahasa **C# 5** |
| [Program_Kasir_1d30.dart](./Program_Kasir_1d30.dart) | Implementasi acuan Bahasa **Dart** |
| [Program_Kasir_1d30.ts](./Program_Kasir_1d30.ts) | Implementasi acuan Bahasa **TypeScript** |
| [Program_Kasir_1d30.js](./Program_Kasir_1d30.js) | Implementasi acuan Bahasa **JavaScript** |
| [Program_Kasir_1d30.py](./Program_Kasir_1d30.py) | Implementasi acuan Bahasa **Python** |
| [Program_Kasir_1d30.php](./Program_Kasir_1d30.php) | Implementasi acuan Bahasa **PHP** |
| [Soal_Program_Kasir_1d30.md](./Soal_Program_Kasir_1d30.md) | Dokumen soal resmi Versi 1d30 (format Markdown) |
| [Soal_Program_Kasir_1d30.txt](./Soal_Program_Kasir_1d30.txt) | Dokumen soal resmi Versi 1d30 (format teks polos) |
| [README.md](./README.md) | Dokumentasi modul Versi 1d30 (berkas ini) |

### 7.2 Perintah Kompilasi & Eksekusi Terminal (9 Bahasa)

| Bahasa | Berkas Kode Sumber | Perintah Kompilasi & Eksekusi |
| :--- | :--- | :--- |
| **C++** | `Program_Kasir_1d30.cpp` | `g++ -o Program_Kasir_1d30 Program_Kasir_1d30.cpp && ./Program_Kasir_1d30` *(atau `.\Program_Kasir_1d30.exe` di Windows)* |
| **Java** | `Program_Kasir_1d30.java` | `javac Program_Kasir_1d30.java && java Program_Kasir_1d30` |
| **Kotlin** | `Program_Kasir_1d30.kt` | `kotlinc Program_Kasir_1d30.kt -include-runtime -d Program_Kasir_1d30.jar && java -jar Program_Kasir_1d30.jar` |
| **C# (C# 5)** | `Program_Kasir_1d30.cs` | `csc Program_Kasir_1d30.cs && .\Program_Kasir_1d30.exe` |
| **Dart** | `Program_Kasir_1d30.dart` | `dart run Program_Kasir_1d30.dart` |
| **TypeScript** | `Program_Kasir_1d30.ts` | `npx tsx Program_Kasir_1d30.ts` |
| **JavaScript** | `Program_Kasir_1d30.js` | `node Program_Kasir_1d30.js` |
| **Python** | `Program_Kasir_1d30.py` | `python Program_Kasir_1d30.py` |
| **PHP** | `Program_Kasir_1d30.php` | `php Program_Kasir_1d30.php` |
