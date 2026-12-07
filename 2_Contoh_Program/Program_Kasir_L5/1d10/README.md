# Modul Pembelajaran Praktikum: Program Kasir Warung Makmur Jaya (Versi 1d10)

**Program:** `Program_Kasir_1d10`  
**Versi:** `Versi 1d10` — Otomatisasi Etalase & Struk Belanja Berbasis Perulangan Terhitung (`for` Loop)  
**Paradigma:** Pemrograman Prosedural / Modular *(belum menggunakan Class OOP)*  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## Daftar Isi
1. [Identitas & Fokus Utama Versi 1d10](#1-identitas--fokus-utama-versi-1d10)
2. [Karakteristik Data yang Disimpan (*The Missing Code Method*)](#2-karakteristik-data-yang-disimpan-the-missing-code-method)
3. [Pusat Rangkuman Tugas Modifikasi Mahasiswa](#3-pusat-rangkuman-tugas-modifikasi-mahasiswa)
4. [Konteks Roadmap & Gambaran Fitur Masa Depan](#4-konteks-roadmap--gambaran-fitur-masa-depan)
5. [Tabel Komparasi Sintaks & Pustaka Perdana Lintas 9 Bahasa](#5-tabel-komparasi-sintaks--pustaka-perdana-lintas-9-bahasa)
6. [Poin Penting Transisi PBO & Standar Penamaan](#6-poin-penting-transisi-pbo--standar-penamaan)
7. [Daftar Berkas & Panduan Eksekusi (*How to Run*)](#7-daftar-berkas--panduan-eksekusi-how-to-run)

---

## 1. Identitas & Fokus Utama Versi 1d10

Pada versi sebelumnya (`1c40`), program kasir sudah mampu memilih produk, mengevaluasi diskon belanja, dan memproses pembayaran, tetapi pencetakan daftar etalase dan pemrosesan keranjang masih ditulis manual baris demi baris per indeks (`[0]`, `[1]`, dst.). Pendekatan manual tersebut melanggar prinsip rekayasa perangkat lunak **DRY (*Don't Repeat Yourself*)** dan tidak skalabel ketika jumlah barang bertambah.

**Versi 1d10** berfokus pada pengenalan **Perulangan Terhitung (*Counted Loop*) menggunakan `for`** untuk mengotomatisasi seluruh pekerjaan repetitif dengan panjang kode yang tetap ringkas:

1. **Otomatisasi Etalase Produk (*Catalog Traversal*)**: Menelusuri dan mencetak seluruh isi matriks katalog dari indeks `0` hingga `JUMLAH_BARANG - 1` (atau `jumlahBarang - 1` di Dart) dalam satu blok `for` loop.
2. **Otomatisasi Input Keranjang Tetap**: Membaca pilihan menu dan kuantitas beli sebanyak `KAPASITAS_KERANJANG = 2` (atau `kapasitasKeranjang = 2` di Dart) secara berulang disertai validasi tipe numerik, rentang menu, kuantitas positif, dan deteksi akhir stream input (*EOF*).
3. **Otomatisasi Kalkulasi Subtotal & Akumulator Total**: Menghitung `subtotalItem[j]` untuk tiap slot keranjang sekaligus mengakumulasi `totalBelanjaKotor` via pola variabel akumulator yang diinisialisasi `0` sebelum loop.
4. **Otomatisasi Pencetakan Struk Belanja**: Mencetak baris demi baris item keranjang pada struk resmi dengan identitas kasir `Rakhmat Dedi G`.
5. **Diskon Belanja Standar 5%**: Jika `totalBelanjaKotor >= 100000` (`BATAS_MIN_DISKON`), sistem memotong diskon sebesar `5%` menggunakan aritmetika bilangan bulat agar bebas galat pembulatan *floating-point*, lalu menghitung `totalTagihanAkhir` dan `uangKembalian`.

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

### 2.1 Data Master Contoh Dosen (4 Barang Acak)
Contoh program dosen sengaja hanya memuat **4 barang acak non-sekuensial** dari tabel 20 produk master Warung Makmur Jaya agar tetap ringkas sebagai template pembelajaran:

| Indeks | Kode SKU | Nama Produk | Kategori | Harga Satuan |
| :---: | :---: | :--- | :--- | ---: |
| `[0]` | `BRG02` | Gula Pasir Putih | Sembako | Rp 18.000 |
| `[1]` | `BRG05` | Tepung Terigu Segitiga | Sembako | Rp 13.000 |
| `[2]` | `BRG20` | Air Mineral Galon | Minuman | Rp 20.000 |
| `[3]` | `BRG07` | Teh Celup Melati | Minuman | Rp 8.000 |

### 2.2 Struktur Array/List Paralel & Pembatasannya
* **Data Katalog Master**: Disimpan menggunakan matriks 2-dimensi `katalogBarang` (`[4][3]` berisi Kode SKU, Nama Produk, dan Kategori) serta array 1-dimensi `hargaBarang` (`[4]`).
* **Data Transaksi Keranjang**: Disimpan pada 3 struktur array/list paralel berukuran tetap `KAPASITAS_KERANJANG = 2`: `keranjangPilihan`, `keranjangQty`, dan `subtotalItem`.
* **Tujuan Pembatasan (*The Missing Code Method*)**: Atribut **Stok Gudang** dan **Satuan / Ukuran** sengaja **tidak disertakan** pada kode contoh dosen, dan jumlah item masih dibatasi **4 barang etalase** serta **2 slot keranjang**. Pembatasan ini bertujuan menguji pemahaman mahasiswa dalam menganalisis tipe data (`int` untuk stok, `string` untuk satuan), memperluas kapasitas array, dan menyesuaikan batas perulangan `for` tanpa merusak indeks array (*Off-By-One Error*).

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mengacu pada dokumen soal resmi `Soal_Program_Kasir_1d10.md`, seluruh kewajiban modifikasi mahasiswa dirangkum secara terpusat pada tabel dan poin berikut:

| No | Komponen Tugas | Spesifikasi Modifikasi Wajib |
| :---: | :--- | :--- |
| 1 | **Perluasan Etalase (10 Barang)** | Pertahankan 4 barang acak dosen lalu tambahkan **6 barang baru bebas pilihan sendiri** dari tabel master 20 produk sehingga total katalog menjadi tepat **10 barang acak** (tidak terikat aturan NPM ganjil/genap). |
| 2 | **Melengkapi *Missing Code*** | Tambahkan array **Stok Gudang** (tipe `int`) dan **Satuan / Ukuran** (tipe `string`/`String`) untuk seluruh 10 barang dengan nama variabel berakhiran `_NPM`. Tampilkan kolom stok dan satuan pada tabel etalase. |
| 3 | **Perluasan Keranjang (4 Item)** | Perluas kapasitas transaksi keranjang dari `2` menjadi **4 item barang berbeda** (`KAPASITAS_KERANJANG = 4`) yang seluruhnya diproses menggunakan `for` loop. |
| 4 | **Skema Diskon Berbasis NPM** | Untuk `totalBelanjaKotor >= 100000`:<br>• **Digit terakhir NPM GANJIL (`1,3,5,7,9`)**: Diskon **5%**<br>• **Digit terakhir NPM GENAP (`0,2,4,6,8`)**: Diskon **10%**<br>• Total `< 100000`: Diskon **0%**. |
| 5 | **Otomatisasi Penuh `for` Loop** | Pencetakan 10 barang etalase (`0..9`), input 4 slot keranjang (`0..3`), kalkulasi subtotal/total kotor, dan pencetakan 4 baris struk wajib memakai `for` loop tanpa baris cetak manual per indeks. |
| 6 | **Nama Kasir & Watermarking** | Ubah nama kasir di struk dari nama pengembang (`Rakhmat Dedi G`) menjadi **Nama Lengkap Mahasiswa**. Pastikan **Nama Lengkap, NPM, dan Kelas** tercetak lengkap di **Header** (awal) dan **Footer** (akhir) output terminal. |
| 7 | **Penamaan Unik `_NPM` & File** | Setiap variabel/array tambahan wajib memakai akhiran `_NPM` (contoh: `stokBarang_24060123`, `satuanBarang_24060123`). |
| 8 | **Bahasa & Pengumpulan** | Kerjakan dalam **2 bahasa**: C++ (`Program_Kasir_1d10_[NPM].cpp`) dan Java (`Program_Kasir_1d10_[NPM].java`), dikumpulkan langsung tanpa kompresi `.zip`/`.rar`. |

### Batasan Ketat Pengerjaan
* Wajib memakai **`for` loop** dan **array statis primitif** (`[]`). Dilarang menggunakan collection dinamis seperti `std::vector` (C++) atau `ArrayList`/`List` (Java).
* **Belum diperbolehkan** memakai perulangan `while` atau `do-while` pada logika bisnis tugas (disiapkan untuk Versi `1d20`–`1d30`).
* **Dilarang** membuat `class` objek domain/PBO murni (seperti `class Barang`), dan **dilarang** memakai file/database eksternal.

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Versi `1d10` merupakan tahap transisi penting dalam alur kurikulum bertahap Warung Makmur Jaya:

* **Versi yang Sudah Dilalui**:
  * `1a`: Variabel tunggal sekuensial tanpa array dan tanpa percabangan.
  * `1b` & `1b1`: Array 1-dimensi paralel dan matriks 2-dimensi per tipe data (akses manual per indeks).
  * `1c11`–`1c40`: Percabangan `if-else`/`switch-case`, validasi kode SKU, keranjang multi-slot manual, metode pembayaran, dan diskon belanja.
* **Versi Saat Ini (`1d10`)**: Otomatisasi etalase, input keranjang tetap, akumulasi subtotal, dan cetak struk dengan **perulangan terhitung (`for` loop)**.
* **Fitur yang Sengaja BELUM Ada & Hadir di Versi Mendatang**:
  * `1d20`: Perulangan dinamis kondisi awal (**`while` loop**) untuk validasi ulang saat uang bayar kurang serta entri keranjang dinamis konfirmasi `[Y/T]`.
  * `1d21`: Ergonomi numpad shortcut `1/0` dan pengaman menu (*Menu Guarding*) via `while`.
  * `1d30`: Perulangan kondisi akhir (**`do-while` loop**) untuk melayani banyak pelanggan berulang (*Multi-Session POS*) dan rekapitulasi omzet harian.
  * `2a`: Modularisasi prosedur dan fungsi yang lebih terstruktur.
  * `2b`: Persistensi berkas (*File I/O*) membaca katalog dan mencatat log transaksi CSV.
  * `3a` & `3b`: Pemrograman Berorientasi Objek murni (`Class Barang`, `Class Transaksi`, `Class Kasir`) serta pola *Repository / DAO*.
  * `4a`: Antarmuka Grafis (GUI) berbasis arsitektur **Model-View-Controller (MVC)**.

---

## 5. Tabel Komparasi Sintaks & Pustaka Perdana Lintas 9 Bahasa

Seluruh rincian di bawah ini merujuk **persis** pada pustaka, fungsi, tipe data, dan konstruksi sintaks yang digunakan di kesembilan berkas kode sumber `Program_Kasir_1d10`:

| Bahasa | Pustaka / Modul yang Diimpor | Konstruksi `for` Loop Terhitung | Input Aman & Penanganan EOF | Pemformatan Tabel & Garis | Pembagian Bulat Diskon 5% & Format Rupiah |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** (C++17) | `<iomanip>`, `<iostream>`, `<limits>`, `<string>` | `for (int i = 0; i < jumlahBarang; i++)` | `cin >> outNilai`, cek `cin.eof()`, `cin.clear()` + `cin.ignore(numeric_limits<streamsize>::max(), '\n')` | `left`, `setw(N)`, `setfill('=')`, snapshot `ios stateAwal` + `copyfmt()` | `(totalBelanjaKotor * PERSEN_DISKON) / 100` (`long long`); `formatRupiah()` via `to_string()` + loop sisip `.` |
| **Java** (OpenJDK 21) | `java.util.Scanner` | `for (int i = 0; i < jumlahBarang; i++)` | `Scanner(System.in)` dalam `try-with-resources`, `scanner.hasNext()`, `scanner.next()`, `Integer.parseInt()` / `Long.parseLong()` | `String.format("%-4s%-8s...", ...)` + helper `ulangKarakter(char, int)` berbasis `StringBuilder` | `(totalBelanjaKotor * PERSEN_DISKON) / 100L` (`long`); `formatRupiah()` via `Long.toString()` + `StringBuilder` |
| **Kotlin** (`kotlinc` 2.1) | `java.util.Scanner`, `kotlin.system.exitProcess` | `for (i in 0 until jumlahBarang)` | `Scanner(System.\`in\`).use`, `scanner.hasNext()`, `scanner.next()`, `toIntOrNull()` / `toLongOrNull()` | `String.format("%-4s%-8s...", ...)` + `"=".repeat(70)` | `(totalBelanjaKotor * PERSEN_DISKON) / 100L` (`Long`); `formatRupiah()` via `.toString()` + `StringBuilder` |
| **C#** (C# 5 / .NET 4.8) | `System`, `System.Text` | `for (int i = 0; i < jumlahBarang; i++)` | `BacaTokenAman()` via `Console.In.Read()`, `int.TryParse(..., out ...)` / `long.TryParse(..., out ...)` | `string.Format("{0,-4}{1,-8}...", ...)` + `new string('=', 70)` + `UTF8Encoding(false)` | `(totalBelanjaKotor * PERSEN_DISKON) / 100L` (`long`); `FormatRupiah()` via `.ToString()` + `StringBuilder` |
| **Dart** (SDK 3.13+) | `dart:convert`, `dart:io` | `for (int i = 0; i < jumlahItem; i++)` | `stdin.readLineSync(encoding: utf8)` (`null` saat EOF) + `int.tryParse()` | `.padRight(N)` + `'=' * 70` | `(totalBelanjaKotor * persenDiskon) ~/ 100` (operator `~/`); `formatRupiah()` via `.toString()` + `StringBuffer` |
| **TypeScript** (`tsx` v4) | `node:readline` | `for (let i: number = 0; i < jumlahBarang; i++)` | `readline.createInterface` + `rl[Symbol.asyncIterator]()` + `await lineIter.next()` + regex `/^[+-]?\d+$/` + `Number.isSafeInteger()` | `.padEnd(N)` + `"=".repeat(70)` | `Math.trunc((totalBelanjaKotor * PERSEN_DISKON) / 100)`; `formatRupiah()` via `Math.trunc().toString()` + loop |
| **JavaScript** (Node.js v24+) | `node:readline` (`"use strict";`) | `for (let i = 0; i < jumlahBarang; i++)` | `readline.createInterface` + `rl[Symbol.asyncIterator]()` + `await lineIter.next()` + regex `/^[+-]?\d+$/` + `Number.isSafeInteger()` | `.padEnd(N)` + `"=".repeat(70)` | `Math.trunc((totalBelanjaKotor * PERSEN_DISKON) / 100)`; `formatRupiah()` via `Math.trunc().toString()` + loop |
| **Python** (3.12) | `re`, `sys` | `for i in range(jumlah_barang):` | `sys.stdin.readline()` (`""` saat EOF) + `re.fullmatch(r"[+-]?[0-9]+", ...)` + `int()` | `f"{teks:<26}"` + `"=" * 70` | `(total_belanja_kotor * PERSEN_DISKON) // 100` (operator `//`); `format_rupiah()` via `str()` + loop |
| **PHP** (8.4 CLI) | Built-in CLI (`declare(strict_types=1);`) | `for ($i = 0; $i < $jumlahBarang; $i++)` | `fgets(STDIN)` (`false` saat EOF) + `filter_var($potongan, FILTER_VALIDATE_INT)` | `str_pad(..., N, ' ', STR_PAD_RIGHT)` + `str_repeat('=', 70)` | `intdiv($totalBelanjaKotor * PERSEN_DISKON, 100)` (`intdiv`); `formatRupiah()` via `(string)` + loop `.=` |

### Panduan Praktis & *Common Pitfalls* Fitur Perdana (`1d10`)
1. **Off-By-One Error (*OBOE*) & Offset Menu (`nomorPilihan - 1`)**:
   * Menu tampil mulai angka `1..4`, sedangkan indeks array/list selalu dimulai dari `0..3`. Gunakan batas `< jumlahBarang` (atau `0 until jumlahBarang` di Kotlin, `range(jumlah_barang)` di Python). Memakai `<=` atau `0..jumlahBarang` di Kotlin akan mengakses indeks ke-4 yang tidak ada.
2. **Aritmetika Integer untuk Diskon 5%**:
   * Menulis `(5 / 100) * total` di C++, Java, Kotlin, atau C# 5 menghasilkan `0` karena pembagian integer membuang pecahan. Selalu kalikan dahulu lalu bagi dengan operator pembagian bulat bahasa masing-masing (`/` pada integer C++/Java/Kotlin/C#, `~/` di Dart, `//` di Python, `intdiv()` di PHP, atau `Math.trunc(...)` di JS/TS).
3. **Manipulator Stream Stateful vs Stateless**:
   * Di C++, `std::left` dan `std::setfill('=')` bersifat persisten pada `std::cout`, sehingga fungsi `tampilkanHeader()`, `tampilkanEtalase()`, `tampilkanStruk()`, dan `tampilkanFooter()` menyimpan dan memulihkan state via `stateAwal.copyfmt(cout)`. Pada 8 bahasa lain (`String.format`, `string.Format`, `padRight`, `padEnd`, f-string, `str_pad`), pemformatan bersifat *stateless* per ekspresi.
4. **Kompatibilitas Khusus Bahasa**:
   * **C# 5 (`csc.exe`)**: Wajib memakai `string.Format("{0,-N}", ...)` dan deklarasi variabel `out` sebelum pemanggilan method (`long uangBayar; BacaNominalAman(..., out uangBayar);`), karena interpolasi `$"..."` dan `out var` baru ada di C# 6/7+.
   * **Node.js (JS & TS)**: Memakai `try ... finally { rl.close(); }` dan `main().catch(...)` untuk menutup `readline.Interface` agar event loop tidak menggantung saat error atau *early return*.
   * **PHP**: Parameter array output pada `prosesInputKeranjang` dan `hitungTotalKeranjang` wajib memakai `&` (`array &$keranjangPilihan`) karena array PHP bersifat *Copy-on-Write*, dan pemeriksaan EOF/validasi wajib memakai `===` (`$baris === false`, `$uangBayar === null`).

---

## 6. Poin Penting Transisi PBO & Standar Penamaan

### 6.1 Struktur Bahasa vs Paradigma Pemrograman
* **Mengapa Java & C# sudah memakai `class Program_Kasir_1d10`?**  
  Compiler Java (`javac`) dan C# 5 (`csc`) **mewajibkan secara sintaksis** seluruh kode berada di dalam sebuah blok `class`. Namun pada `Versi 1d10`, program **belum menerapkan OOP murni**: belum ada class entitas seperti `Barang` atau instansiasi objek `new Barang(...)`. Seluruh subprogram masih bersifat `static` (prosedural modular).
* **Mengapa C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP tidak membungkus `class`?**  
  Ketujuh bahasa ini mengizinkan penulisan `main()` dan fungsi pembantu langsung di tingkat modul (*top-level functions*), sehingga pendekatan prosedural tampak eksplisit tanpa pembungkus `class`.

### 6.2 Peta Transisi Terminologi Menuju PBO Murni (`Versi 3a`)
* **Variabel / Array Prosedural $\rightarrow$ Atribut (*Field / Property*)**: Data yang kini berdiri terpisah di `main()` (`katalogBarang`, `hargaBarang`, `keranjangPilihan`, `keranjangQty`) pada Versi `3a` akan dibungkus menjadi milik objek di dalam `Class Barang` dan `Class Transaksi`.
* **Subprogram Prosedural $\rightarrow$ *Method***: Fungsi independen yang kini menerima banyak parameter (`tampilkanEtalase(...)`, `hitungTotalKeranjang(...)`, `tampilkanStruk(...)`) akan berubah menjadi perilaku (*Method*) yang menempel langsung pada objek sehingga dapat mengakses atribut internalnya tanpa mengirim array paralel berulang kali.

### 6.3 Ringkasan Standar Penamaan Internasional (Aturan 4.3 & Aturan 12)
* **C++ / Java / C# 5 / Kotlin / TS / JS / PHP**: Konstanta sistem memakai `UPPER_SNAKE_CASE` (`JUMLAH_BARANG`, `KAPASITAS_KERANJANG`), nama Class (Java/C#) memakai `PascalCase` (`Program_Kasir_1d10`), variabel lokal memakai `camelCase` (`katalogBarang`, `totalBelanjaKotor`). Khusus C# 5, nama method statis memakai `PascalCase` (`TampilkanEtalase`, `HitungTotalKeranjang`, `Main`).
* **Dart (*Effective Dart*)**: Konstanta dan variabel/fungsi memakai `lowerCamelCase` (`jumlahBarang`, `kapasitasKeranjang`, `tampilkanEtalase`).
* **Python (*PEP 8*)**: Konstanta level modul memakai `UPPER_SNAKE_CASE` (`JUMLAH_BARANG`), sedangkan variabel, parameter, slot identitas, dan nama fungsi memakai `snake_case` (`katalog_barang`, `tampilkan_etalase`, `hitung_total_keranjang`).

---

## 7. Daftar Berkas & Panduan Eksekusi (*How to Run*)

### 7.1 Daftar Berkas & Perintah Terminal 9 Bahasa

| No | Bahasa | Nama Berkas | Perintah Kompilasi & Eksekusi |
| :---: | :--- | :--- | :--- |
| 1 | **C++** | [`Program_Kasir_1d10.cpp`](Program_Kasir_1d10.cpp) | `g++ -std=c++17 -Wall -Wextra Program_Kasir_1d10.cpp -o Program_Kasir_1d10 && ./Program_Kasir_1d10` |
| 2 | **Java** | [`Program_Kasir_1d10.java`](Program_Kasir_1d10.java) | `javac Program_Kasir_1d10.java && java Program_Kasir_1d10` |
| 3 | **Kotlin** | [`Program_Kasir_1d10.kt`](Program_Kasir_1d10.kt) | `kotlinc Program_Kasir_1d10.kt -include-runtime -d Program_Kasir_1d10.jar && java -jar Program_Kasir_1d10.jar` |
| 4 | **C#** (C# 5) | [`Program_Kasir_1d10.cs`](Program_Kasir_1d10.cs) | `csc Program_Kasir_1d10.cs && .\Program_Kasir_1d10.exe` |
| 5 | **Dart** | [`Program_Kasir_1d10.dart`](Program_Kasir_1d10.dart) | `dart run Program_Kasir_1d10.dart` |
| 6 | **TypeScript** | [`Program_Kasir_1d10.ts`](Program_Kasir_1d10.ts) | `npx tsx Program_Kasir_1d10.ts` |
| 7 | **JavaScript** | [`Program_Kasir_1d10.js`](Program_Kasir_1d10.js) | `node Program_Kasir_1d10.js` |
| 8 | **Python** | [`Program_Kasir_1d10.py`](Program_Kasir_1d10.py) | `python Program_Kasir_1d10.py` |
| 9 | **PHP** | [`Program_Kasir_1d10.php`](Program_Kasir_1d10.php) | `php Program_Kasir_1d10.php` |

*(Catatan: Di Windows PowerShell, jika menjalankan hasil kompilasi C++, gunakan `.\Program_Kasir_1d10.exe` setelah perintah `g++`.)*

### 7.2 Contoh Uji Cepat (*Happy Path* dengan Diskon 5%)
Untuk menguji kesembilan program dengan skenario total belanja $\ge$ Rp 100.000, masukkan urutan input berikut secara bertahap (atau via pipa terminal):

1. Barang ke-1: `1` (Gula Pasir Putih — Rp 18.000), Jumlah: `2` $\rightarrow$ Subtotal `Rp 36.000`
2. Barang ke-2: `3` (Air Mineral Galon — Rp 20.000), Jumlah: `4` $\rightarrow$ Subtotal `Rp 80.000`
3. Total Belanja Kotor: `Rp 116.000`, Diskon 5%: `Rp 5.800`, Total Tagihan Akhir: `Rp 110.200`
4. Uang Tunai: `120000` $\rightarrow$ Uang Kembalian: `Rp 9.800`
