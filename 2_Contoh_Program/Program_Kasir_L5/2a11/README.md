# Modul Pembelajaran Praktikum: Program Kasir Warung Makmur Jaya
**Kode Versi:** `Versi 2a11`  
**Topik Utama:** Modularisasi Prosedur Berparameter Data (*Parameter Passing*) & Pelewatan Array Paralel  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Dekomposisi Subprogram Tingkat 2 (Tanpa Class OOP)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## DAFTAR ISI MODUL
1. [1. Identitas & Fokus Utama Versi 2a11](#1-identitas--fokus-utama-versi-2a11)
2. [2. Karakteristik Data yang Disimpan (*The Missing Code Method*)](#2-karakteristik-data-yang-disimpan-the-missing-code-method)
3. [3. Komparasi Sintaks Lintas 9 Bahasa (Prosedur Berparameter, Array & Pustaka)](#3-komparasi-sintaks-lintas-9-bahasa-prosedur-berparameter-array--pustaka)
4. [4. Pusat Rangkuman Tugas Modifikasi Mahasiswa](#4-pusat-rangkuman-tugas-modifikasi-mahasiswa)
5. [5. Konteks Roadmap & Gambaran Fitur Masa Depan](#5-konteks-roadmap--gambaran-fitur-masa-depan)
6. [6. Daftar Berkas & Panduan Eksekusi (*How to Run*)](#6-daftar-berkas--panduan-eksekusi-how-to-run)
7. [7. Poin Penting Transisi Menuju PBO](#7-poin-penting-transisi-menuju-pbo)

---

## 1. Identitas & Fokus Utama Versi 2a11

### 1.1 Deskripsi & Konsep yang Dipelajari
Melanjutkan **Versi 2a10** (prosedur murni tanpa parameter untuk dekorasi statis), **Versi 2a11** mengangkat pembelajaran pemrograman terstruktur ke tahap **Pelewatan Parameter (*Parameter Passing*)** dan **Pelewatan Array Paralel** sebelum masuk ke paradigma OOP.

Fokus utama yang dipelajari pada versi ini meliputi:
* **Parameter Formal vs Argumen Aktual**: Memisahkan definisi penerima data pada header prosedur (*parameter formal*) dengan nilai riil yang dikirimkan dari `main()` (*argumen aktual*).
* **Pelewatan Array Paralel (*Array Parameter Passing*)**: Mengirimkan beberapa array master yang saling berelasi indeks (`kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`) ke dalam prosedur `tampilkanEtalase` dan membandingkan perilaku *array-to-pointer decay* di C++ dengan objek array/list modern di 8 bahasa lainnya.
* **Prosedur Dekorasi & Identitas Berparameter**: Meningkatkan `cetakGarisPemisah` agar menerima simbol serta panjang garis dinamis (memanfaatkan *default parameter* atau *method overloading*), serta `tampilkanHeaderProgram` dan `tampilkanFooterProgram` yang menerima 5 data identitas template.
* **Arsitektur *Clean Main Routine* & Multi-Session POS**: Fungsi utama (`main`) lebih ramping karena pencetakan etalase dan spanduk didelegasikan ke prosedur, sementara transaksi multi-pelanggan tetap berjalan dengan `do-while` (atau emulasi `while True` di Python), pengisian keranjang dinamis `while`, *Menu Guarding*, validasi kuantitas, dan validasi pembayaran kurang (*underpayment*).
* **Paradigma Murni Terstruktur (Belum OOP)**: Seluruh 9 bahasa masih menggunakan pendekatan prosedural berbasis array paralel statis tanpa membuat `class` data kustom (`Barang`/`Transaksi`/`Kasir`).

### 1.2 Empat Prosedur Baseline Dosen + Utilitas Input
Pada kode acuan dosen, fungsi utama mendelegasikan tugas tampilan dan pembacaan angka aman ke subprogram berikut:

| No | Peran Subprogram | Nama di C++/Java/KT/Dart/TS/JS/PHP | Nama di C# (*PascalCase*) | Nama di Python (*snake_case*) | Tugas Utama |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | Garis Dinamis | `cetakGarisPemisah` | `CetakGarisPemisah` | `cetak_garis_pemisah` | Mencetak garis pembatas dengan parameter simbol (default `'='`) dan panjang (default `65`). |
| 2 | Spanduk Pembuka | `tampilkanHeaderProgram` | `TampilkanHeaderProgram` | `tampilkan_header_program` | Mencetak banner toko dan 5 identitas watermark (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`). |
| 3 | Tabel Etalase | `tampilkanEtalase` | `TampilkanEtalase` | `tampilkan_etalase` | Mencetak tabel inventaris **5 kolom** (`No`, `Kode`, `Nama Barang`, `Kategori`, `Harga Satuan`) dari 4 array paralel yang dikirimkan. |
| 4 | Penutup Shift | `tampilkanFooterProgram` | `TampilkanFooterProgram` | `tampilkan_footer_program` | Mencetak ketentuan retur 1x24 jam, ringkasan identitas penutup, dan status penutupan kasir. |
| 5 | Utilitas Input | `bacaAngka` / `bacaAngkaOrExit` | `BacaAngkaOrExit` | `baca_angka` | Membaca angka bulat secara defensif (menolak huruf/input kosong) dan menangani kondisi EOF (*End-of-File*) dengan keluar berstatus `1`. |

> **Catatan Baseline Pembanding:** Pencetakan nota struk belanja pada contoh dosen **sengaja masih diletakkan di dalam `main()`** agar mahasiswa memiliki pembanding konkret sebelum memindahkannya ke prosedur berparameter mandiri `cetakStrukBelanja_NPM(...)`.

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

### 2.1 Komposisi 4 Produk Baseline Dosen (Acak Non-Sekuensial)
Sesuai metode evaluasi **The Missing Code Method**, program contoh dosen hanya menampilkan **tepat 4 barang acak** gabungan nomor urut ganjil dan genap dengan urutan non-sekuensial dari tabel master 20 produk Warung Makmur Jaya (`JUMLAH_MASTER = 4`):

| Indeks | No. Master | Paritas | Kode SKU | Nama Barang | Kategori | Harga Satuan |
| :-: | :-: | :-: | :---: | :--- | :--- | -: |
| `0` | 8 | Genap | `BRG08` | Susu Kental Manis | Minuman | Rp 12.500 |
| `1` | 1 | Ganjil | `BRG01` | Beras Ramos 5kg | Sembako | Rp 75.000 |
| `2` | 18 | Genap | `BRG18` | Garam Dapur Beryodium | Bumbu Dapur | Rp 4.000 |
| `3` | 15 | Ganjil | `BRG15` | Pewangi Pakaian Segar | Perlengkapan | Rp 16.000 |

### 2.2 Struktur Data & Atribut yang Sengaja Dihilangkan
* **4 Array/List Paralel Master**: Data tiap produk dipecah berdasarkan indeks yang sama ke dalam 4 struktur paralel (`kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`).
* **3 Array/List Keranjang Belanja**: Buffer transaksi di RAM berkapasitas `MAX_KERANJANG = 10` (`keranjangIndexBarang`, `keranjangQty`, `keranjangSubtotal`) beserta pencacah `jumlahItemKeranjang`.
* **Atribut Sesi & Audit Shift**: Menyimpan `namaKasir`, `waktuTransaksi` (`"2026-11-09 10:30:00"`), `totalPelangganShift`, dan `totalOmsetShift`.
* **Atribut yang Sengaja Dihilangkan**: Kolom **Stok Gudang** (numerik bulat) dan **Satuan Ukuran** (teks) sengaja ditiadakan pada program contoh dosen agar dianalisis dan dilengkapi sendiri oleh mahasiswa.
* **Tujuan Pembatasan**: Mencegah *copy-paste* pasif, melatih analisis tipe data dan pelebaran array paralel, serta menguji kemampuan mahasiswa menambah parameter baru pada prosedur yang sudah ada.

---

## 3. Komparasi Sintaks Lintas 9 Bahasa (Prosedur Berparameter, Array & Pustaka)

Sesuai **Aturan 21.3**, berikut adalah perbandingan sintaks aktual yang digunakan di kesembilan file sumber `Program_Kasir_2a11`:

### 3.1 Perbandingan Pelewatan Parameter Array, Nilai Default, & Gaya Penamaan

| Bahasa | Gaya Penamaan Resmi | Deklarasi Parameter `tampilkanEtalase` | Cara Membaca Panjang Array | Mekanisme Default Garis (`cetakGarisPemisah`) | Penanda Prosedur (*No Return*) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `camelCase` fungsi/var, `UPPER_SNAKE_CASE` konstanta (*C++ Core Guidelines*) | `void tampilkanEtalase(const string kode[], const string nama[], const string kategori[], const int harga[], int jumlahMaster)` | Wajib dikirim via parameter `int jumlahMaster` (karena *array-to-pointer decay*) | Default arguments: `char karakter = '=', int panjang = 65` | `void` |
| **Java** | `PascalCase` class, `camelCase` method/var, `UPPER_SNAKE_CASE` `final` (*Oracle*) | `public static void tampilkanEtalase(String[] kode, String[] nama, String[] kategori, int[] harga)` | `kode.length` | *Method overloading*: `cetakGarisPemisah()` memanggil `cetakGarisPemisah('=', 65)` | `public static void` |
| **Kotlin** | `camelCase` fungsi/var, `UPPER_SNAKE_CASE` `const val` (*Kotlin Official*) | `fun tampilkanEtalase(kode: Array<String>, nama: Array<String>, kategori: Array<String>, harga: IntArray)` | `kode.indices` (berdasarkan `kode.size`) | Default arguments: `karakter: Char = '=', panjang: Int = 65` | Tanpa return type (implisit `Unit`) |
| **C# 5** | `PascalCase` class/method, `camelCase` var, `UPPER_SNAKE_CASE` `const` (*.NET Guidelines*) | `static void TampilkanEtalase(string[] kode, string[] nama, string[] kategori, int[] harga)` | `kode.Length` | Optional parameters: `char karakter = '=', int panjang = 65` | `static void` |
| **Dart** | `lowerCamelCase` fungsi/var/const, `UpperCamelCase` tipe (*Effective Dart*) | `void tampilkanEtalase(List<String> kode, List<String> nama, List<String> kategori, List<int> harga)` | `kode.length` | Optional positional: `[String karakter = '=', int panjang = 65]` | `void` |
| **TypeScript** | `camelCase` fungsi/var, `UPPER_SNAKE_CASE` konstanta (*Airbnb/MDN*) | `function tampilkanEtalase(kode: readonly string[], nama: readonly string[], kategori: readonly string[], harga: readonly number[]): void` | `kode.length` | Default parameters: `karakter: string = "=", panjang: number = 65` | `: void` |
| **JavaScript** | `camelCase` fungsi/var, `UPPER_SNAKE_CASE` konstanta (*Airbnb/MDN*) | `function tampilkanEtalase(kode, nama, kategori, harga)` | `kode.length` | Default parameters ES6: `karakter = "=", panjang = 65` | Implisit `undefined` |
| **Python** | `snake_case` fungsi/var, `UPPER_SNAKE_CASE` konstanta (*PEP 8*) | `def tampilkan_etalase(kode, nama, kategori, harga):` | `len(kode)` + `range(jumlah_master)` | Default parameters: `karakter="=", panjang=65` | Implisit `None` |
| **PHP** | `camelCase` fungsi/var, `UPPER_SNAKE_CASE` konstanta (*PHP-FIG PSR-1/12*) | `function tampilkanEtalase(array $kode, array $nama, array $kategori, array $harga): void` | `count($kode)` | Default parameters: `string $karakter = '=', int $panjang = 65` | `: void` |

> **Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):** Di kesembilan file (termasuk Python yang memakai PEP 8 `snake_case` dan C# yang memakai `PascalCase` untuk method), kelima variabel identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) konsisten memakai `camelCase` agar seragam lintas bahasa dan mudah ditemukan mahasiswa.

### 3.2 Perbandingan Pustaka, Pemformatan Kolom Tabel, & Penanganan Input Aman

| Bahasa | Pustaka / Modul yang Diimpor | Pemformatan Tabel & Pengulangan Karakter | Pembacaan Input Bulat Aman & Penanganan EOF |
| :--- | :--- | :--- | :--- |
| **C++** | `<iostream>`, `<string>`, `<iomanip>`, `<limits>` | `left`, `right`, `setw(n)`, `setfill(' ')` (di-reset kembali agar state stream tidak bocor) + loop `for` | `bacaAngka(int& target)` memakai `cin.eof()`, `cin.clear()`, `cin.ignore(numeric_limits<streamsize>::max(), '\n')` |
| **Java** | `java.util.Scanner` | `System.out.printf("%-4s...", ...)` + `StringBuilder` & loop `for` | `bacaAngkaOrExit(Scanner)` memakai `hasNextInt()`, `nextInt()`, `scanner.close()`, `System.exit(1)` |
| **Kotlin** | `kotlin.system.exitProcess` | `.padEnd()`, `.padStart()`, `karakter.toString().repeat(panjang)` | `bacaAngkaOrExit(ArrayDeque<String>)` memakai `readlnOrNull()`, `toIntOrNull()`, `exitProcess(1)` |
| **C# 5** | `System`, `System.Collections.Generic`, `System.Text` | Composite formatting `"{0,-4}..."`, `string.Format(...)`, `new string(karakter, panjang)` | `BacaAngkaOrExit(Queue<string>)` memakai `Console.ReadLine()`, `int.TryParse(token, out angka)`, `Environment.Exit(1)` + `new UTF8Encoding(false)` |
| **Dart** | `'dart:io'` | `.padRight()`, `.padLeft()`, `karakter * panjang` | `bacaAngka()` memakai `stdin.readLineSync()`, `int.tryParse()`, lalu `exit(1)` saat `null` |
| **TypeScript** | `* as readline` dari `"node:readline"` | `.padEnd()`, `.padStart()`, template literal, `karakter.repeat(panjang)` | `async bacaAngka(lineIterator)` memakai `rl[Symbol.asyncIterator]()`, regex `/^[+-]?\d+$/`, `Number.isSafeInteger()`, dan `rl.close()` di `finally` & `.catch()` |
| **JavaScript** | `readline` dari `"node:readline"` | `.padEnd()`, `.padStart()`, template literal, `karakter.repeat(panjang)` | `async bacaAngka(lineIterator)` memakai `rl[Symbol.asyncIterator]()`, regex `/^[+-]?\d+$/`, `Number.isSafeInteger()`, dan `rl.close()` di `finally` & `.catch()` |
| **Python** | `sys` | `f-string` (`f"{'No':<4}..."`), `karakter * panjang` | `baca_angka()` memakai `sys.stdin.readline()`, `isascii()` & `isdigit()`, `sys.exit(1)` |
| **PHP** | *(Tanpa impor; `STDIN` CLI bawaan)* | `sprintf("%-4s...", ...)`, `str_repeat($karakter, $panjang)` | `bacaAngka()` memakai `fgets(STDIN)`, `ctype_digit()`, `exit(1)` |

### 3.3 Panduan Praktis Penggunaan Fitur Baru Versi 2a11
1. **Proteksi *Read-Only* pada Parameter Array**: Di C++ (`const string kode[]`) dan TypeScript (`readonly string[]`), prosedur pencetak etalase secara eksplisit dikunci agar tidak memodifikasi data master. Pada bahasa lain (Java, C#, Dart, Kotlin, JS, Python, PHP), berdisiplinlah untuk tidak mengubah isi array/list di dalam prosedur tampilan.
2. **Kebocoran State Stream vs Format Lokal**: Pada C++, manipulator `left`, `right`, dan `setfill` menempel permanen di stream `cout` sehingga harus di-reset setelah tabel dicetak. Pada bahasa lain (`printf`, `sprintf`, `padEnd`/`padRight`, `f-string`, `{0,-N}`), perataan berlaku lokal per baris saja.
3. **Penutupan Resource Async di Node.js (JS/TS)**: Karena `node:readline` menahan handle `stdin`, pastikan `rl.close()` selalu dipanggil di blok `try { ... } finally { rl.close(); }` dan di `main().catch(...)` agar proses terminal tidak menggantung ketika terjadi galat atau EOF.
4. **Kompatibilitas C# 5 (`csc.exe`)**: Kode C# sengaja tidak menggunakan fitur C# 6+ seperti string interpolation (`$"..."`) atau deklarasi inline `out int angka` agar tetap terkompilasi mulus pada compiler `.NET Framework 4.8` (`csc`).

---

## 4. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Seluruh ketentuan modifikasi yang wajib dikerjakan mahasiswa dari program baseline Versi 2a11 dirangkum pada tabel dan daftar berikut (mengacu pada dokumen soal resmi `Soal_Program_Kasir_2a11.md`):

| No | Komponen Tugas | Spesifikasi Wajib Mahasiswa |
| :-: | :--- | :--- |
| 1 | **Perluasan Data Master (10 Produk)** | Pertahankan 4 produk contoh dosen (`BRG08`, `BRG01`, `BRG18`, `BRG15`) dan tambahkan **6 produk baru pilihan bebas** dari tabel master 20 produk sehingga total etalase berjumlah **tepat 10 produk acak/bebas**. |
| 2 | **Lengkapi Atribut Hilang (*Missing Code*)** | Tambahkan 2 array paralel baru berakhiran `_NPM`: **Stok Gudang** (bilangan bulat `int`) dan **Satuan Ukuran** (teks `string`). |
| 3 | **Modifikasi `tampilkanEtalase_NPM(...)`** | Tambahkan parameter array `stokGudang_NPM` dan `satuanBarang_NPM`, lalu cetak tabel etalase menjadi **7 kolom rapi**: `No | Kode | Nama Barang | Kategori | Stok | Satuan | Harga Satuan`. |
| 4 | **Prosedur Mandiri `cetakStrukBelanja_NPM(...)`** | Pindahkan seluruh logika pencetakan nota struk dari `main()` ke prosedur berparameter mandiri yang menerima: `keranjangIndex`, `keranjangQty`, `keranjangSubtotal`, `jumlahItem`, `namaBarang`, `hargaBarang`, `waktuTransaksi`, `namaKasir_NPM`, `totalTagihan`, `uangBayar`, dan `uangKembalian`. |
| 5 | **Prosedur Mandiri `peringatanStokKritis_NPM(...)`** | Buat prosedur berparameter yang menerima array nama produk, array stok gudang, array satuan ukuran (serta jumlah barang untuk C++), lalu mencetak peringatan jika ada stok $\le 10$. |
| 6 | **Prosedur `resetKeranjang_NPM(...)`** | Terapkan prosedur berparameter untuk membersihkan buffer keranjang belanja dan mereset `jumlahItem = 0` sebelum sesi transaksi pelanggan baru dimulai. |
| 7 | **Skema Diskon Transaksi (NPM)** | Jika Total Belanja Kotor $\ge$ Rp 100.000: **NPM berakhiran GANJIL** mendapat diskon **5%**, sedangkan **NPM berakhiran GENAP** mendapat diskon **10%**. Jika $<$ Rp 100.000, diskon bernilai Rp 0. |
| 8 | **Watermarking Biodata Mahasiswa** | Isi dan tampilkan **Kelas**, **NPM**, dan **Nama Lengkap** pada **Header** dan **Footer** output terminal melalui prosedur berparameter. |
| 9 | **Penamaan Unik & Berkas** | Setiap variabel, array, dan prosedur baru wajib berakhiran `_NPM` (contoh: `stokGudang_22081010099`). Nama file pengumpulan wajib: `Program_Kasir_2a11_<NPM>.<ekstensi>`. |

### Batasan Ketat Pengerjaan
* **Dilarang Menggunakan Class/Object OOP**: Mahasiswa belum diperbolehkan membuat `class Barang`, `class Transaksi`, atau `class Kasir` sendiri; gunakan paradigma prosedural modular dengan array paralel.
* **Dilarang Menggunakan File I/O**: Seluruh data master dan transaksi masih beroperasi di memori kerja (RAM).
* **Wajib Memindahkan Cetak Etalase & Struk Keluar dari `main()`**: Pencetakan tabel etalase dan nota belanja harus dipanggil melalui prosedur berparameter, bukan ditulis langsung di `main()`.

---

## 5. Konteks Roadmap & Gambaran Fitur Masa Depan

### 5.1 Posisi Versi 2a11 dalam Peta Jalan Kurikulum
* **Seri 1 (`1a` – `1d30`)**: Logika sekuensial, array 1D/2D paralel, percabangan bertingkat (`if`/`switch`), dan perulangan (`for`, `while`, `do-while`) untuk multi-sesi kasir.
* **Seri 2a (Modularisasi di RAM)**:
  * `2a10`: Prosedur `void` dekorasi tanpa parameter & variabel `waktuTransaksi`.
  * 🎯 **`2a11` (Versi Saat Ini)**: **Prosedur berparameter data (`void` dengan pelewatan array paralel)**.
  * `2a20`: Fungsi berpenilai kembali (*return value*) untuk kalkulasi subtotal, diskon, format Rupiah, dan waktu sistem.
  * `2a21`: Fungsi validasi predikat (*boolean functions*: `isUangKurang`, `isMenuValid`, `isStokCukup`).
  * `2a30` – `2a40`: Orkestrasi kasir modular terpadu & manajemen stok/pembatalan item dinamis di RAM.
* **Seri 2b (Operasi Berkas / File I/O)**: Membaca katalog dari CSV (`2b10`), mencatat riwayat transaksi *append mode* (`2b20`), cetak berkas struk `.txt` (`2b21`), konfigurasi `config.txt` (`2b25`), rekap otomatis (`2b30`), dan sinkronisasi stok ke berkas (`2b40`).
* **Seri 3a – 3b (PBO Murni & Persistensi)**: Membungkus entitas menjadi `Class Barang`, `Class Transaksi`, dan `Class Kasir`, lalu menghubungkannya dengan pola Repository / DAO / SQLite.
* **Seri 4a (GUI Arsitektur MVC)**: Memisahkan Model (class PBO), View (framework UI resmi tiap bahasa), dan Controller.

### 5.2 Fitur yang Sengaja Belum Ada di Baseline 2a11
* Belum menggunakan **fungsi bernilai kembalian** untuk perhitungan bisnis (masih fokus pada prosedur `void` berparameter; fungsi input utilitas hanya bertugas membaca angka secara aman).
* Belum melakukan **pengurangan stok gudang secara otomatis** saat checkout transaksi.
* Belum membaca atau menyimpan data secara persisten ke **berkas eksternal (CSV/TXT)** maupun basis data.
* Belum menggunakan **Class/Object kustom (OOP)** maupun **antarmuka grafis (GUI)**.

---

## 6. Daftar Berkas & Panduan Eksekusi (*How to Run*)

Folder ini berisi 9 implementasi source code identik studi kasus Warung Makmur Jaya (beserta pasangan target framework UI industri pada fase Seri 4a nanti):

| Bahasa | Berkas Source Code | Target UI (Seri 4a) | Perintah Kompilasi & Eksekusi Terminal |
| :--- | :--- | :--- | :--- |
| **C++** | [Program_Kasir_2a11.cpp](Program_Kasir_2a11.cpp) | Qt Framework | `g++ -std=c++17 -Wall -Wextra -o Program_Kasir_2a11 Program_Kasir_2a11.cpp && ./Program_Kasir_2a11` |
| **Java** | [Program_Kasir_2a11.java](Program_Kasir_2a11.java) | JavaFX | `javac Program_Kasir_2a11.java && java Program_Kasir_2a11` |
| **Kotlin** | [Program_Kasir_2a11.kt](Program_Kasir_2a11.kt) | Jetpack Compose | `kotlinc Program_Kasir_2a11.kt -include-runtime -d Program_Kasir_2a11.jar && java -jar Program_Kasir_2a11.jar` |
| **C# 5** | [Program_Kasir_2a11.cs](Program_Kasir_2a11.cs) | WPF / .NET MAUI / Blazor | `csc Program_Kasir_2a11.cs && ./Program_Kasir_2a11.exe` |
| **Dart** | [Program_Kasir_2a11.dart](Program_Kasir_2a11.dart) | Flutter | `dart run Program_Kasir_2a11.dart` |
| **TypeScript** | [Program_Kasir_2a11.ts](Program_Kasir_2a11.ts) | React / React Native / Electron | `npx tsx Program_Kasir_2a11.ts` |
| **JavaScript** | [Program_Kasir_2a11.js](Program_Kasir_2a11.js) | React / React Native / Electron | `node Program_Kasir_2a11.js` |
| **Python** | [Program_Kasir_2a11.py](Program_Kasir_2a11.py) | CustomTkinter / PyQt / Flet | `python Program_Kasir_2a11.py` |
| **PHP** | [Program_Kasir_2a11.php](Program_Kasir_2a11.php) | Laravel / MVC Native | `php Program_Kasir_2a11.php` |

> **Catatan Windows PowerShell:** Untuk berkas hasil kompilasi native (`Program_Kasir_2a11.exe` dari C++ atau C#), jalankan dengan `.\Program_Kasir_2a11.exe` jika shell memerlukan awalan direktori saat ini.

---

## 7. Poin Penting Transisi Menuju PBO

1. **Struktur Sintaks `class` vs Paradigma PBO Murni**:
   * Pada **Java** dan **C#**, aturan sintaks mewajibkan seluruh kode dibungkus dalam `class Program_Kasir_2a11 { ... }` dan subprogram diberi modifier `static`. Meskipun memakai kata kunci `class`, pendekatan pada Versi 2a11 **belum merupakan OOP**, karena seluruh logika masih bekerja sebagai prosedur prosedural terpisah tanpa instansiasi objek (`new`).
   * Sebaliknya, **C++**, **Kotlin**, **Dart**, **TypeScript**, **JavaScript**, **Python**, dan **PHP** mengizinkan fungsi/prosedur berdiri langsung di level teratas file (*top-level functions*) tanpa pembungkus `class`.
2. **Mengapa 4 Array Paralel Menjadi Jembatan ke `Class Barang`**:
   * Pada Versi 2a11, satu produk masih terpecah ke dalam 4 array terpisah (`kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`), sehingga prosedur `tampilkanEtalase(...)` harus menerima keempat array tersebut satu per satu (bahkan 5 argumen di C++ karena membutuhkan `jumlahMaster`).
   * Saat memasuki **Seri 3a (PBO Murni)**, ke-4 (hingga ke-6) array paralel itu dilebur menjadi **Atribut / Field / Property** di dalam satu cetak biru `Class Barang`, sedangkan prosedur mandiri (`tampilkanEtalase`, `cetakStrukBelanja`, `peringatanStokKritis`) berevolusi menjadi **Method** milik objek `Kasir` atau `Transaksi`.
3. **Transformasi Istilah Prosedural $\rightarrow$ PBO**:
   * **Variabel / Array Paralel** (berdiri bebas di fungsi `main`) $\rightarrow$ **Atribut / Field / Property** (melekat pada setiap objek/instance `Barang`).
   * **Prosedur / Fungsi Independen** (menerima banyak parameter eksternal) $\rightarrow$ **Method** (perilaku yang menyatu dengan data milik objeknya sendiri, sehingga daftar parameter menjadi jauh lebih ringkas).
