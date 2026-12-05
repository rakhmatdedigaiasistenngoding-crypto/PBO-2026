# Modul Pembelajaran Praktikum: Program Kasir Warung Makmur Jaya
**Kode Versi:** `Versi 1d20`  
**Topik Utama:** Perulangan Dinamis Kondisi Awal (`while` Loop) untuk Pengisian Keranjang Konfirmasi `Y/T`, Validasi Kuantitas Positif, & Validasi Pembayaran Tunai  
**Tingkat Pembelajaran:** Tingkat Dasar (Pemrograman Prosedural — Pengenalan *Pre-Test Conditional Loop*)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## DAFTAR ISI MODUL
1. [Bagian 1: Identitas & Fokus Utama Versi 1d20](#bagian-1-identitas--fokus-utama-versi-1d20)
2. [Bagian 2: Karakteristik Data & Metode *The Missing Code*](#bagian-2-karakteristik-data--metode-the-missing-code)
3. [Bagian 3: Pusat Rangkuman Tugas Modifikasi Mahasiswa](#bagian-3-pusat-rangkuman-tugas-modifikasi-mahasiswa)
4. [Bagian 4: Konteks Roadmap & Gambaran Fitur Masa Depan](#bagian-4-konteks-roadmap--gambaran-fitur-masa-depan)
5. [Bagian 5: Komparasi Sintaks, Pustaka, & Fitur Baru Lintas 9 Bahasa](#bagian-5-komparasi-sintaks-pustaka--fitur-baru-lintas-9-bahasa)
6. [Bagian 6: Daftar Berkas & Panduan Eksekusi (*How to Run*) 9 Bahasa](#bagian-6-daftar-berkas--panduan-eksekusi-how-to-run-9-bahasa)
7. [Bagian 7: Poin Penting Transisi Menuju PBO](#bagian-7-poin-penting-transisi-menuju-pbo)

---

## BAGIAN 1: IDENTITAS & FOKUS UTAMA VERSI 1D20

### 1.1 Identitas Modul
* **Nama Program:** Program Kasir Warung Makmur Jaya (`Program_Kasir_1d20`)
* **Versi:** `Versi 1d20`
* **Paradigma Saat Ini:** Prosedural murni di dalam fungsi utama `main()` / `Main()` — **belum** menggunakan `class` objek domain (PBO murni) dan **belum** memecah logika ke subprogram bisnis buatan sendiri.
* **Cakupan Bahasa:** 9 bahasa pemrograman (C++ sebagai *baseline*, Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, dan PHP).

### 1.2 Fokus Perubahan dari Versi 1d10 ke Versi 1d20
Pada **Versi 1d10**, program menggunakan perulangan terhitung (*counted loop*) `for` yang jumlah putarannya sudah pasti di awal. Namun di operasional kasir nyata, terdapat masalah yang tidak dapat diselesaikan oleh `for` saja:
1. **Jumlah barang belanjaan tidak selalu tetap** — pelanggan bisa membeli 1 item, 2 item, atau lebih.
2. **Kasir bisa salah memasukkan kuantitas `<= 0`** (nol atau negatif).
3. **Pelanggan bisa menyerahkan uang tunai yang kurang** dari total tagihan (memicu kembalian minus jika langsung dicetak).

Oleh karena itu, **Versi 1d20** memperkenalkan **Perulangan Dinamis Kondisi Awal (`while` Loop / *Pre-Test Conditional Loop*)** pada empat titik utama:
1. **Keranjang Belanja Dinamis (`while` dengan konfirmasi `Y/T`):** Mengisi item belanja selama `tambahLagi` bernilai `'Y'`/`'y'` dan jumlah item belum mencapai batas kapasitas buffer (`jumlahItemTerpilih < MAX_KERANJANG`).
2. **Validasi Kuantitas Positif (`while (qtyInput <= 0)`):** Mengunci kasir untuk mengulang input hingga kuantitas bernilai minimal `1`.
3. **Validasi Pembayaran Tunai Kurang (`while (uangBayar < totalTagihanAkhir)`):** Menolak penyelesaian transaksi, menampilkan selisih kekurangan (`totalTagihanAkhir - uangBayar`), dan menagih ulang hingga uang mencukupi.
4. **Pengaman Input Stream Non-Numerik & EOF:** Setiap pembacaan angka dan teks dilengkapi pengecekan masukan tidak valid (misalnya huruf pada prompt angka) dan deteksi akhir stream (*End-Of-File* / EOF) agar program tidak terjebak *infinite loop* maupun *crash*.

> **Catatan Pedagogis:** Perulangan `for` **tetap dipertahankan** pada bagian yang jumlah putarannya sudah pasti diketahui, yaitu saat mencetak **4 produk etalase** (`i < JUMLAH_BARANG`) dan saat menghitung subtotal serta mencetak **struk pembelian** (`j < jumlahItemTerpilih`).

---

## BAGIAN 2: KARAKTERISTIK DATA & METODE *THE MISSING CODE*

### 2.1 Data Produk Contoh Dosen (4 Barang Master Acak)
Sesuai metode evaluasi pembelajaran (*The Missing Code Method*), program contoh dosen hanya memuat **tepat 4 barang master** yang diambil secara acak (gabungan nomor urut ganjil dan genap, disusun tidak berurutan):

| No Urut Etalase | Kode SKU | Nama Produk | Kategori | Harga Satuan | Asal Nomor Master |
|:---:|:---:|:---|:---|:---:|:---:|
| 1 | `BRG03` | Minyak Goreng Sawit | Sembako | Rp 35.000 | No. 3 (Ganjil) |
| 2 | `BRG08` | Susu Kental Manis | Minuman | Rp 12.500 | No. 8 (Genap) |
| 3 | `BRG01` | Beras Ramos | Sembako | Rp 75.000 | No. 1 (Ganjil) |
| 4 | `BRG14` | Deterjen Bubuk Bersih | Rumah Tangga | Rp 19.500 | No. 14 (Genap) |

### 2.2 Struktur Data & Aturan Bisnis pada Baseline Dosen
* **Data Katalog Produk:** Disimpan sebagai matriks 2D teks `katalogBarang` berukuran `4 x 3` (`[Kode SKU, Nama Produk, Kategori]`) dan array/list 1D paralel `hargaBarang` bertipe bilangan bulat (`int` / `number`).
* **Data Keranjang Belanja:** Menggunakan 3 struktur array/list paralel (`keranjangPilihan`, `keranjangQty`, `subtotalItem`) dengan kapasitas buffer contoh dosen `MAX_KERANJANG = 10` (`maxKeranjang = 10` di Dart) dan pencatat jumlah jenis item aktif `jumlahItemTerpilih` (`jumlah_item_terpilih` di Python).
* **Atribut yang Sengaja Dihilangkan (*Missing Code*):** Atribut **Stok Gudang** (`int`) dan **Satuan / Ukuran Kemasan** (`string`) sengaja dihilangkan pada seluruh 9 berkas contoh dosen agar mahasiswa menganalisis dan melengkapinya sendiri pada tugas praktikum.
* **Aturan Diskon Baseline:** Jika `totalBelanjaKotor >= 100000`, program memberikan potongan diskon **5%** dengan pembulatan ke bilangan bulat terdekat (`totalBelanjaKotor * 0.05 + 0.5`).
* **Template Identitas (Watermarking):** Seluruh 9 berkas memuat konstanta/variabel template `namaPengembang` (`"Rakhmat Dedi G"`), `namaMahasiswa` (`"Budi Santoso"`), `npmMahasiswa` (`"22081010099"`), `kelasMahasiswa` (`"IF-26-PBO"`), dan `versiProgram` (`"Versi 1d20"`) yang dicetak pada Header, Struk (`Kasir : ...`), dan Footer terminal.

---

## BAGIAN 3: PUSAT RANGKUMAN TUGAS MODIFIKASI MAHASISWA

Mahasiswa wajib memodifikasi program contoh dosen sesuai spesifikasi pada dokumen soal resmi `Soal_Program_Kasir_1d20.md` dengan ringkasan ketentuan berikut:

| No | Komponen Modifikasi | Ketentuan Tugas Mahasiswa |
|:---:|:---|:---|
| 1 | **Data Master Etalase** | Tambahkan **6 barang baru bebas** dari Tabel Master 20 Produk sehingga total etalase menjadi **10 barang acak/bebas** (4 barang bawaan dosen + 6 barang pilihan sendiri, tidak terikat NPM ganjil/genap). |
| 2 | **Lengkapi Atribut Hilang (*The Missing Code*)** | Tambahkan array/penampung untuk **Stok Gudang** (tipe bilangan bulat `int`) dan **Satuan / Ukuran** (tipe teks `string`) bagi seluruh 10 barang sesuai tabel inventaris master, lalu tampilkan berdampingan di etalase. |
| 3 | **Kapasitas Keranjang Dinamis** | Ubah batas konstanta kapasitas keranjang dari `10` menjadi minimal **`MAX_KERANJANG = 20`** dengan konfirmasi interaktif `Tambah barang belanjaan lagi? (Y/T) : `. |
| 4 | **Validasi Kuantitas Positif** | Pertahankan dan pastikan `while (qtyInput <= 0)` menolak angka `0` maupun negatif sampai kasir memasukkan angka $\ge 1$. |
| 5 | **Validasi Pembayaran Kurang** | Pertahankan dan pastikan `while (uangBayar < totalTagihanAkhir)` menolak pembayaran kurang dan terus meminta nominal hingga cukup/lebih. |
| 6 | **Skema Diskon Digit Terakhir NPM** | Untuk `totalBelanjaKotor >= 100000`:<br>• **Digit Terakhir NPM GANJIL (1, 3, 5, 7, 9):** Diskon **5%**.<br>• **Digit Terakhir NPM GENAP (0, 2, 4, 6, 8):** Diskon **10%**. |
| 7 | **Nama Kasir Struk & Watermarking** | Ganti nama kasir di struk menjadi **Nama Lengkap Anda**, dan isi **Kelas, NPM, serta Nama Lengkap** pada bagian **Header** (awal) dan **Footer** (akhir) output terminal. |
| 8 | **Penamaan Variabel Unik (`_NPM`)** | Setiap variabel atau array baru yang Anda buat (seperti stok, satuan, atau variabel validasi tambahan) wajib diberi akhiran `_NPM` Anda (contoh: `stokBarang_22081010099`, `satuanBarang_22081010099`). |
| 9 | **Batasan Paradigma Ketat** | Tetap prosedural murni di dalam `main()`: **dilarang** membuat fungsi/prosedur bisnis sendiri, **dilarang** membuat `class Barang`/`struct` OOP, dan **dilarang** memakai koleksi dinamis (`std::vector`, `ArrayList`). |
| 10 | **Bahasa Wajib & Pengumpulan** | Kerjakan dalam **2 bahasa**: **C++** (`Program_Kasir_1d20_[NPM].cpp`) dan **Java** (`Program_Kasir_1d20_[NPM].java`). Unggah berkas mentah langsung **tanpa ZIP/RAR**. |

---

## BAGIAN 4: KONTEKS ROADMAP & GAMBARAN FITUR MASA DEPAN

Posisi **Versi 1d20** dalam kurikulum bertahap (*scaffolding*) Program Kasir Warung Makmur Jaya:

* **Fase Sebelumnya (Sudah Dipelajari):**
  * **Versi 1a:** Variabel tunggal sekuensial (*hardcoded*, tanpa array/loop).
  * **Versi 1b & 1b1:** Array 1-Dimensi paralel dan Matriks Array 2-Dimensi homogen.
  * **Versi 1c11 – 1c40:** Percabangan kode SKU, menu `switch-case`, keranjang multi-slot statis, dan metode pembayaran non-tunai.
  * **Versi 1d10:** Perulangan terhitung statis (`for` loop) untuk otomatisasi cetak etalase dan struk belanja.
* **Fase Saat Ini:**
  * **Versi 1d20:** Perulangan dinamis kondisi awal (`while` loop) untuk keranjang `Y/T`, validasi kuantitas positif, dan validasi pembayaran tunai kurang.
* **Fitur yang Sengaja BELUM Ada di Versi 1d20 (Hadir di Versi Berikutnya):**
  * **Versi 1d21:** *Fast-Key Shortcut Sentinel* (`1/0` pengganti `Y/T`) dan pengaman pilihan menu (*Menu Guarding* via `while`).
  * **Versi 1d30:** Perulangan kondisi akhir (`do-while` loop) untuk sesi kasir multi-pelanggan (*Multi-Session POS*) dan rekapitulasi omset harian.
  * **Versi 2a:** Modularisasi kode ke dalam fungsi dan prosedur terpisah.
  * **Versi 2b:** Persistensi berkas (*File I/O*) membaca katalog dan mencatat log transaksi ke file CSV.
  * **Versi 3a:** **PBO Murni** — membungkus data dan perilaku ke `Class Barang`, `Class Transaksi`, dan `Class Kasir` beserta koleksi dinamis tanpa pagu (`std::vector`, `ArrayList`, dll.).
  * **Versi 3b:** *Repository Pattern* / DAO untuk persistensi objek.
  * **Versi 4a:** Antarmuka Grafis (GUI) berbasis arsitektur **Model-View-Controller (MVC)** sesuai ekosistem framework masing-masing bahasa.

---

## BAGIAN 5: KOMPARASI SINTAKS, PUSTAKA, & FITUR BARU LINTAS 9 BAHASA

Tabel berikut disusun berdasarkan implementasi **aktual** pada kesembilan berkas kode sumber `Program_Kasir_1d20.*`.

### 5.1 Pustaka, Struktur Entry Point, Penamaan, & Pemformatan Kolom

| Bahasa | Pustaka / Modul yang Dipakai | Entry Point & Pembungkus | Gaya Penamaan yang Diterapkan | Pemformatan Kolom Tabel | Target UI Industri (Masa Depan) |
|:---|:---|:---|:---|:---|:---|
| **C++** | `#include <iostream>`, `<string>`, `<iomanip>`, `<limits>` | `int main()` *(top-level prosedural)* | `camelCase` (lokal & template Aturan 12) + `UPPER_SNAKE_CASE` (`JUMLAH_BARANG`, `MAX_KERANJANG`) | `left << setw(n)` lalu di-reset `setfill(' ') << right` | Qt Framework |
| **Java** | `import java.util.Scanner;` | `public class Program_Kasir_1d20` $\rightarrow$ `public static void main(String[] args)` | `PascalCase` (class), `camelCase` (lokal/template), `UPPER_SNAKE_CASE` (`final` konstan) | `String.format("%-4s%-8s...", ...)` | JavaFX |
| **Kotlin** | `import kotlin.system.exitProcess` | `fun main()` *(top-level prosedural)* | `camelCase` (`val`/`var`) + `UPPER_SNAKE_CASE` | Method string `.padEnd(n)` | Jetpack Compose |
| **C#** | `using System;` *(kompatibel C# 5 / .NET Framework 4.8)* | `class Program_Kasir_1d20` $\rightarrow$ `static void Main()` | `PascalCase` (class/method), `camelCase` (lokal/template), `UPPER_SNAKE_CASE` (`const`) | `string.Format("{0,-4}{1,-8}...", ...)` | WPF / .NET MAUI / Blazor |
| **Dart** | `import 'dart:io';` | `void main()` *(top-level prosedural)* | `lowerCamelCase` (termasuk konstanta `jumlahBarang`, `maxKeranjang` sesuai *Effective Dart*) | Method string `.padRight(n)` | Flutter |
| **TypeScript** | `import * as readline from "readline";` | `async function main(): Promise<void>` + `try/finally { rl.close(); }` + `main().catch(...)` | `camelCase` (lokal/fungsi/template) + `UPPER_SNAKE_CASE` | Method string `.padEnd(n)` | React / Angular / Electron |
| **JavaScript** | `const readline = require("readline");` | `async function main()` + `try/finally { rl.close(); }` + `main().catch(...)` | `camelCase` (lokal/fungsi/template) + `UPPER_SNAKE_CASE` | Method string `.padEnd(n)` | React / React Native / Electron |
| **Python** | `import sys` | `def main():` dipanggil via `if __name__ == "__main__":` | `snake_case` (PEP 8) + `UPPER_SNAKE_CASE` *(5 variabel identitas template pakai `camelCase` kompromi Aturan 12)* | F-String `{teks:<25}` (`end="", flush=True` untuk prompt) | CustomTkinter / PyQt / Flet |
| **PHP** | Built-in PHP CLI (`STDIN`, `fgets`, `filter_var`, `printf`, `echo`, `exit`) | `function main(): void` dipanggil via `main();` | `camelCase` (`$...` PSR-12) + `$JUMLAH_BARANG`, `$MAX_KERANJANG` | `printf("%-4s%-8s...", ...)` & `echo "...\n"` | Laravel / MVC Native |

### 5.2 Mekanisme Input, Validasi Angka, Penanganan EOF, & Terminasi Error (Fitur Baru 1d20)

| Bahasa | Baca Input Terminal | Validasi Input Non-Angka | Deteksi Akhir Stream (EOF) | Penghentian Program saat EOF Fatal |
|:---|:---|:---|:---|:---|
| **C++** | `cin >> var` | `if (!(cin >> var))` $\rightarrow$ `cin.clear()` + `cin.ignore(numeric_limits<streamsize>::max(), '\n')` | `cin.eof()` | `return 1;` di `main()` |
| **Java** | `new Scanner(System.in)` (`nextInt()`, `next()`) | `!scanner.hasNextInt()` $\rightarrow$ buang token dengan `scanner.next()` | `!scanner.hasNext()` | `scanner.close(); System.exit(1);` |
| **Kotlin** | `readlnOrNull()` | `raw.trim().toIntOrNull()` *(mengembalikan `Int?`, `null` jika bukan angka)* | `raw == null` | `exitProcess(1)` |
| **C#** | `Console.ReadLine()` | `int.TryParse(raw.Trim(), out varOut)` *(variabel `out` dideklarasikan di baris terpisah untuk C# 5)* | `raw == null` | `Environment.Exit(1);` |
| **Dart** | `stdin.readLineSync()` | `int.tryParse(raw.trim())` *(mengembalikan `int?`, `null` jika bukan angka)* | `raw == null` | `exit(1);` |
| **TypeScript** | `inputPrompt()` (`rl[Symbol.asyncIterator]()` + `await inputIterator.next()`) | `parseIntegerStrict()` (regex `/^-?\d+$/`, `Number.parseInt(raw, 10)`, `Number.isSafeInteger()`) | `line.done` $\rightarrow$ mengembalikan `null` | `process.exitCode = 1; return;` *(menutup `rl.close()` di `finally`)* |
| **JavaScript** | `inputPrompt()` (`rl[Symbol.asyncIterator]()` + `await inputIterator.next()`) | `parseIntegerStrict()` (regex `/^-?\d+$/`, `Number.parseInt(raw, 10)`, `Number.isSafeInteger()`) | `line.done` $\rightarrow$ mengembalikan `null` | `process.exitCode = 1; return;` *(menutup `rl.close()` di `finally`)* |
| **Python** | `input(...)` | Blok `try: int(raw.strip()) except ValueError:` | Blok `except EOFError:` | `sys.exit(1)` |
| **PHP** | `fgets(STDIN)` | `filter_var(trim($raw), FILTER_VALIDATE_INT)` *(diuji ketat `=== false`)* | `$raw === false` | `exit(1);` |

### 5.3 Perbandingan Loop `while`, Pembulatan Diskon 5%, & Struktur Keranjang

| Bahasa | Kondisi `while` Keranjang `Y/T` | Pembulatan Diskon 5% ($\ge 100.000$) | Struktur Penyimpan Keranjang (10 Slot Contoh) |
|:---|:---|:---|:---|
| **C++** | `while ((tambahLagi == 'Y' \|\| tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG))` | `static_cast<int>(totalBelanjaKotor * 0.05 + 0.5)` | Static array: `int keranjangPilihan[MAX_KERANJANG];` |
| **Java** | `while ((tambahLagi == 'Y' \|\| tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG))` | `(int) (totalBelanjaKotor * 0.05 + 0.5)` | Fixed array: `new int[MAX_KERANJANG]` |
| **Kotlin** | `while ((tambahLagi == 'Y' \|\| tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG))` | `(totalBelanjaKotor * 0.05 + 0.5).toInt()` | `IntArray(MAX_KERANJANG)` |
| **C#** | `while ((tambahLagi == 'Y' \|\| tambahLagi == 'y') && (jumlahItemTerpilih < MAX_KERANJANG))` | `(int)(totalBelanjaKotor * 0.05 + 0.5)` | Fixed array: `new int[MAX_KERANJANG]` |
| **Dart** | `while ((tambahLagi == 'Y' \|\| tambahLagi == 'y') && (jumlahItemTerpilih < maxKeranjang))` | `(totalBelanjaKotor * 0.05 + 0.5).toInt()` | `List<int>.filled(maxKeranjang, 0)` |
| **TypeScript** | `while ((tambahLagi === "Y" \|\| tambahLagi === "y") && (jumlahItemTerpilih < MAX_KERANJANG))` | `Math.trunc(totalBelanjaKotor * 0.05 + 0.5)` | `new Array<number>(MAX_KERANJANG).fill(0)` |
| **JavaScript** | `while ((tambahLagi === "Y" \|\| tambahLagi === "y") && (jumlahItemTerpilih < MAX_KERANJANG))` | `Math.trunc(totalBelanjaKotor * 0.05 + 0.5)` | `new Array(MAX_KERANJANG).fill(0)` |
| **Python** | `while tambah_lagi in ("Y", "y") and jumlah_item_terpilih < MAX_KERANJANG:` | `int(total_belanja_kotor * 0.05 + 0.5)` | List dinamis `[]` + `.append(...)` dibatasi `MAX_KERANJANG` |
| **PHP** | `while (($tambahLagi === "Y" \|\| $tambahLagi === "y") && ($jumlahItemTerpilih < $MAX_KERANJANG))` | `(int)($totalBelanjaKotor * 0.05 + 0.5)` | Array terindeks `[]` dibatasi `$MAX_KERANJANG` |

### 5.4 Ringkasan *Common Pitfalls* Lintas Bahasa di Versi 1d20
* **Titik koma nyasar setelah kondisi `while (...) ;` (C++, Java, C#, Dart, JS, TS, PHP):** Mengubah `while` menjadi loop kosong yang menggantung tanpa akhir.
* **Buffer error tidak dibersihkan di C++:** Lupa memanggil `cin.clear()` dan `cin.ignore(numeric_limits<streamsize>::max(), '\n')` saat user mengetik huruf pada `cin >> int` menyebabkan *infinite loop*.
* **Manipulator *sticky* di C++:** Lupa memanggil `cout << setfill(' ') << right;` setelah tabel membuat perataan `left` bocor ke output berikutnya.
* **Jebakan `nextInt()` + `nextLine()` di Java:** Program memakai `scanner.next()` (bukan `nextLine()`) saat membaca konfirmasi `Y/T` sehingga sisa karakter baris baru tidak terbaca sebagai input kosong.
* **Kompatibilitas C# 5 (`csc.exe`):** Versi C# 5 belum mendukung interpolasi string `$"..."` maupun deklarasi `out int x` inline; variabel `out` wajib dideklarasikan terpisah dan array 2D rectangular memakai koma (`katalogBarang[i, 0]`).
* **Handle menggantung di Node.js (JS/TS):** Lupa memanggil `rl.close()` di blok `finally` dan `main().catch(...)` membuat proses Node.js tidak keluar meski struk dan footer sudah tercetak; selain itu `Number("") === 0` dan `parseInt("12abc") === 12` ditangkal dengan `parseIntegerStrict()`.
* **Null-Safety di Dart & Kotlin:** Memakai `readln()` tanpa `OrNull` di Kotlin atau operator `!` di Dart dapat memicu *crash* saat stream mencapai EOF.
* **Perbandingan ketat `===` di PHP & JS/TS:** Di PHP, nilai `0` dianggap *falsy*, sehingga hasil `filter_var(..., FILTER_VALIDATE_INT)` dan `fgets(STDIN)` wajib diperiksa memakai `=== false`, bukan `!$hasil`.

---

## BAGIAN 6: DAFTAR BERKAS & PANDUAN EKSEKUSI (*HOW TO RUN*) 9 BAHASA

### 6.1 Tabel Daftar Berkas & Perintah CLI Aktual

| Bahasa | Berkas Source Code | Perintah Kompilasi & Eksekusi Terminal |
|:---|:---|:---|
| **C++** | `Program_Kasir_1d20.cpp` | `g++ -o Program_Kasir_1d20 Program_Kasir_1d20.cpp && ./Program_Kasir_1d20` |
| **Java** | `Program_Kasir_1d20.java` | `javac Program_Kasir_1d20.java && java Program_Kasir_1d20` |
| **Kotlin** | `Program_Kasir_1d20.kt` | `kotlinc Program_Kasir_1d20.kt -include-runtime -d Program_Kasir_1d20.jar && java -jar Program_Kasir_1d20.jar` |
| **C#** | `Program_Kasir_1d20.cs` | `csc Program_Kasir_1d20.cs && ./Program_Kasir_1d20.exe` |
| **Dart** | `Program_Kasir_1d20.dart` | `dart run Program_Kasir_1d20.dart` |
| **TypeScript** | `Program_Kasir_1d20.ts` | `npx tsx Program_Kasir_1d20.ts` |
| **JavaScript** | `Program_Kasir_1d20.js` | `node Program_Kasir_1d20.js` |
| **Python** | `Program_Kasir_1d20.py` | `python Program_Kasir_1d20.py` |
| **PHP** | `Program_Kasir_1d20.php` | `php Program_Kasir_1d20.php` |

### 6.2 Catatan Praktis Eksekusi di Windows / PowerShell
* **C++ & Java (Wajib untuk Tugas Mahasiswa):**
  ```powershell
  # C++ (GCC / MinGW)
  g++ -o Program_Kasir_1d20 Program_Kasir_1d20.cpp
  ./Program_Kasir_1d20

  # Java (OpenJDK 21)
  javac Program_Kasir_1d20.java
  java Program_Kasir_1d20
  ```
* **C# 5 (`.NET Framework 4.8 csc.exe`):** Jika `csc` belum berada di `PATH` PowerShell biasa, jalankan melalui *Developer Command Prompt for VS* atau panggil langsung `C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe Program_Kasir_1d20.cs` lalu jalankan `.\Program_Kasir_1d20.exe`.
* **TypeScript (`npx tsx`):** Jika PowerShell memblokir skrip `npx.ps1` karena *ExecutionPolicy*, gunakan `npx.cmd tsx Program_Kasir_1d20.ts`.

---

## BAGIAN 7: POIN PENTING TRANSISI MENUJU PBO

1. **Perbedaan Struktur Bahasa vs Paradigma Pemrograman:**
   * Pada **Java** (`public class Program_Kasir_1d20`) dan **C#** (`class Program_Kasir_1d20`), aturan sintaks bahasa mewajibkan kode dibungkus di dalam sebuah `class`. Sebaliknya, **C++**, **Kotlin**, **Dart**, **Python**, **PHP**, **JavaScript**, dan **TypeScript** mengizinkan fungsi `main()` ditulis langsung di tingkat atas (*top-level*) tanpa pembungkus `class`.
   * Meskipun Java dan C# menulis kata kunci `class`, **seluruh 9 program di Versi 1d20 tetap berparadigma prosedural murni** karena belum membuat cetak biru objek domain (`Barang`, `Transaksi`, `Kasir`) dan belum melakukan instansiasi objek (`new Barang(...)`).
2. **Transisi Terminologi Prosedural $\rightarrow$ PBO (Versi 3a):**
   * **Variabel & Array Independen $\rightarrow$ Atribut / *Field* / *Property*:** Variabel seperti `katalogBarang`, `hargaBarang`, `keranjangPilihan`, `keranjangQty`, dan `subtotalItem` yang saat ini berdiri sendiri di dalam `main()` nantinya akan dibungkus menjadi atribut milik objek pada kelas domain (misalnya `Barang` dan `Transaksi`).
   * **Fungsi / Prosedur Independen $\rightarrow$ *Method*:** Fungsi prosedural (termasuk `main()` atau fungsi pembantu seperti `inputPrompt()` dan `parseIntegerStrict()` di JS/TS) nantinya berevolusi menjadi *method* (perilaku) yang menempel pada kelas objeknya.
3. **Transisi Buffer Statis $\rightarrow$ Koleksi Dinamis Objek:**
   * Di Versi 1d20, pengalaman kasir sudah dinamis menggunakan loop `while`, tetapi penyimpanannya masih memakai array berukuran tetap (`MAX_KERANJANG = 10` pada contoh dosen, `20` pada tugas mahasiswa). Saat memasuki PBO murni di **Versi 3a**, batasan ukuran statis tersebut akan digantikan oleh koleksi dinamis berbasis objek (`std::vector`, `ArrayList`, dsb.).

---
*Dokumentasi Modul Praktikum PBO 2026/2027 — Studi Kasus Program Kasir Warung Makmur Jaya (Versi 1d20)*
