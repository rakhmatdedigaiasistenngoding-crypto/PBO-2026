# Program Kasir Warung Makmur Jaya — Versi 2a21

**Topik Pembelajaran:** Fungsi Validasi Predikat (*Boolean / Predicate Functions*) & *Modular Defensive Guarding*  
**Paradigma:** Pemrograman Terstruktur Modular Prosedural (Menuju PBO — **Belum Menggunakan Class OOP**)  
**Studi Kasus Terpadu:** Digitalisasi Kasir Warung "Makmur Jaya", Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi 2a21

Versi **2a21** merupakan kelanjutan langsung dari Versi 2a20 (*Fungsi Berpenilai Kembali*). Pada versi sebelumnya, perhitungan aritmetika (`hitungSubtotal`, `hitungKembalian`) dan jejak waktu (`dapatkanWaktuSistem`) telah dipisahkan dari `main()`. Namun, blok `main()` masih memuat ekspresi logika mentah (*raw boolean expressions*) yang berulang untuk memvalidasi input kasir.

Pada **Versi 2a21**, fokus utama pembelajaran diarahkan pada tiga konsep inti:

1. **Fungsi Validasi Predikat (*Boolean Functions*):**
   Subprogram khusus yang mengevaluasi suatu kondisi logika dan hanya mengembalikan nilai kebenaran **`true`** atau **`false`** (`True`/`False` di Python).
2. **Tiga Fungsi Predikat Baseline Dosen:**
   - `isPilihanValid(pilihan, jumlahMaster)` *(C#: `IsPilihanValid`, Python: `is_pilihan_valid`)* — memastikan nomor menu berada pada rentang `1..jumlahMaster`.
   - `isKuantitasValid(kuantitas)` *(C#: `IsKuantitasValid`, Python: `is_kuantitas_valid`)* — memastikan kuantitas pembelian minimal `1` unit (`> 0`).
   - `isUangKurang(totalTagihan, uangBayar)` *(C#: `IsUangKurang`, Python: `is_uang_kurang`)* — memeriksa apakah nominal pembayaran tunai pelanggan masih di bawah total tagihan (`uangBayar < totalTagihan`).
3. **Standar Penamaan Predikat & *Modular Defensive Guarding*:**
   - Setiap fungsi predikat wajib diawali kata kerja bantu (*auxiliary verb*) seperti `is...`, `has...`, atau `can...` sehingga pemanggilan di dalam `if` atau `while` terbaca natural layaknya kalimat tanya manusia.
   - Program tetap mempertahankan subprogram prosedur dari versi sebelumnya (`cetakGarisPemisah`, `tampilkanHeaderProgram`, `tampilkanFooterProgram`, `tampilkanEtalase`, `cetakStrukTransaksi`), fungsi kalkulasi/waktu (`hitungSubtotal`, `hitungKembalian`, `dapatkanWaktuSistem`), serta arsitektur **Multi-Session POS** (`do-while` / emulasi `while True` di Python) dengan pembersihan buffer keranjang di awal tiap sesi pelanggan.

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

Seluruh 9 bahasa pemrograman pada versi ini mengimplementasikan studi kasus identik dengan komposisi data baseline berikut:

| No Urut Tampil | Kode Barang | Nama Produk | Kategori | Harga Satuan (Rp) |
| :-: | :---: | :--- | :--- | :-: |
| 1 | `BRG05` | Gula Pasir Kristal 1 kg | Sembako | 17.500 |
| 2 | `BRG08` | Susu UHT Cokelat 1 L | Minuman | 18.000 |
| 3 | `BRG17` | Sabun Mandi Cair 450 ml | Perlengkapan | 22.000 |
| 4 | `BRG02` | Beras RojoLele Super 5 kg | Sembako | 68.000 |

### Struktur Penyimpanan & Tujuan Pembatasan
- **4 Produk Master Acak:** Contoh dosen hanya memuat **tepat 4 produk** pilihan acak gabungan nomor urut ganjil dan genap dari tabel 20 inventaris master dengan urutan non-sekuensial (`BRG05`, `BRG08`, `BRG17`, `BRG02`).
- **4 Array / List Paralel:** Data produk disimpan pada empat struktur larik paralel (`kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`) dan ditampilkan pada tabel etalase **5 kolom** (`No`, `Kode`, `Nama Barang`, `Kategori`, `Harga Satuan`).
- **Buffer Keranjang per Sesi:** Setiap sesi pelanggan memiliki kapasitas maksimal `MAX_KERANJANG = 50` item menggunakan 3 larik paralel (`keranjangIndexMaster`, `keranjangKuantitas`, `keranjangSubtotal`) yang di-reset bersih di awal sesi agar tidak terjadi kebocoran data antar pelanggan.
- **Atribut yang Sengaja Dihilangkan (*The Missing Code Method*):**
  1. Atribut **Stok Gudang** (`int`) dan **Satuan/Ukuran** (`string`) sengaja tidak disertakan pada contoh dosen.
  2. Perhitungan **Diskon Transaksi** sengaja belum diaktifkan pada kode baseline dosen (`totalTagihanBersih = totalBelanjaKotor`).
  3. Tujuannya agar mahasiswa berlatih melengkapi struktur data paralel, memperluas tabel etalase menjadi 7 kolom, serta merancang fungsi predikat dan kalkulasi tambahannya secara mandiri.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Rincian lengkap spesifikasi tugas, diagram alir ISO 5807, skenario uji Black Box (`TC-2A21-01` s.d. `TC-2A21-08`), dan *Standalone Unit Test Driver* tersedia pada berkas [`Soal_Program_Kasir_2a21.md`](Soal_Program_Kasir_2a21.md). Berikut rangkuman terpusatnya:

> **Catatan *Cumulative Refactoring*:** Mahasiswa sangat disarankan menyalin berkas tugas **Versi 2a20** (`Program_Kasir_2a20_<NPM>`) menjadi `Program_Kasir_2a21_<NPM>`, mempertahankan 10 produk acak beserta array stok & satuannya, lalu melakukan *refactoring* dengan menambahkan fungsi-fungsi predikat di bawah ini.

### A. Matriks Tugas Modifikasi Wajib

| Kode Tugas | Komponen / Subprogram | Tipe / Kategori | Ringkasan Spesifikasi Pengerjaan |
| :---: | :--- | :--- | :--- |
| **TSK-2A21-01** | **Master Etalase 10 Produk** | Data Array Mandiri | Lengkapi etalase menjadi **tepat 10 produk acak bebas** dari tabel 20 inventaris master. |
| **TSK-2A21-02** | **Atribut yang Hilang (`_NPM`)** | Data Array `_NPM` | Tambahkan `stokGudang_NPM[]` (`int`) dan `satuanBarang_NPM[]` (`string`) berakhiran NPM. |
| **TSK-2A21-03** | **Etalase 7 Kolom** | Prosedur (`void`) | Modifikasi `tampilkanEtalase_NPM(...)` agar mencetak **7 kolom rapi**: `No \| Kode \| Nama Barang \| Kategori \| Stok \| Satuan \| Harga Satuan`. |
| **TSK-2A21-04** | **`isStokMencukupi_NPM`** | Fungsi Predikat (`bool`) | Menerima `(stokTersedia, kuantitasBeli)`; mengembalikan `true` jika `stokTersedia >= kuantitasBeli`. Wajib dipanggil sebelum item masuk ke keranjang. |
| **TSK-2A21-05** | **`isDiskonTersedia_NPM`** | Fungsi Predikat (`bool`) | Menerima `(totalBelanjaKotor)`; mengembalikan `true` jika `totalBelanjaKotor >= 100000`. |
| **TSK-2A21-06** | **`isKonfirmasiValid_NPM`** | Fungsi Predikat (`bool`) | Menerima `(inputKonfirmasi)`; mengembalikan `true` jika input tepat `1` atau `0`. Dipakai untuk konfirmasi tambah barang & sesi kasir berikutnya. |
| **TSK-2A21-07** | **`hitungDiskonTransaksi_NPM`** | Fungsi Matematis (`int`) | Jika `isDiskonTersedia_NPM` bernilai `true`: diskon **5%** untuk digit terakhir NPM **Ganjil**, atau **10%** untuk NPM **Genap**; jika `false`, kembalikan `0`. |
| **TSK-2A21-08** | **`formatRupiah_NPM`** | Fungsi Teks (`string`) | Mengubah nominal integer menjadi string Rupiah bertitik ribuan (mis. `75000` $\rightarrow$ `"Rp 75.000"`). |
| **TSK-2A21-09** | **Prosedur Cetak Struk** | Prosedur (`void`) | Menampilkan seluruh nominal via `formatRupiah_NPM`, waktu `dd-mm-yyyy HH:mm:ss`, kebijakan retur 1x24 jam, dan WhatsApp `0811-7200-2026`. |
| **TSK-2A21-10** | **Prosedur Reset Keranjang** | Prosedur Utilitas (`void`) | Membersihkan buffer keranjang belanja dan mereset jumlah item menjadi `0` di awal setiap sesi pelanggan. |

### B. Ketentuan Identitas, Penamaan Unik, & Batasan Ketat
- **Watermarking Header & Footer:** Output awal (*header*) dan akhir (*footer*) program wajib menampilkan **Nama Lengkap**, **NPM**, dan **Kelas** mahasiswa (mengisi template variabel `namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`).
- **Akhiran `_NPM` & Format Nama File:** Setiap variabel/subprogram tambahan wajib diberi akhiran NPM mahasiswa (contoh: `stokGudang_22081010099`, `isStokMencukupi_22081010099`). Berkas jawaban wajib dinamai `Program_Kasir_2a21_<NPM>.<ext>`.
- **Batasan Ketat:**
  - **DILARANG** menggunakan konsep OOP / `class` entitas buatan sendiri (`class Barang`, `class Kasir`).
  - **DILARANG** menulis ekspresi logika validasi mentah berulang di `main()`; delegasikan ke fungsi predikat boolean.
  - **DILARANG** menggunakan pustaka eksternal di luar pustaka standar masing-masing bahasa.

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Berikut posisi **Versi 2a21** dalam peta jalan (*roadmap*) pengembangan Program Kasir Warung Makmur Jaya:

1. **Versi 1a:** Struktur sekuensial dasar menggunakan variabel primitif (tanpa array, percabangan, maupun perulangan).
2. **Versi 1b & 1b1:** Struktur data Array/List 1-dimensi paralel dan matriks 2-dimensi.
3. **Versi 1c (`1c11`–`1c40`):** Percabangan bertingkat, kode barang, keranjang bertingkat, diskon, dan tipe `double`.
4. **Versi 1d (`1d10`–`1d30`):** Perulangan `for`, `while`, dan `do-while` (*Multi-Session POS* & rekapitulasi shift).
5. **Versi 2a (Modularisasi Prosedural di RAM):**
   - `2a10` Prosedur dekorasi `void` tanpa parameter $\rightarrow$ `2a11` Prosedur berparameter $\rightarrow$ `2a20` Fungsi berpenilai kembali $\rightarrow$ **`2a21` (Fokus Saat Ini: Fungsi Validasi Predikat Boolean & *Modular Guarding*)**.
   - **Berikutnya (`2a30` & `2a40`):** Orkestrasi kasir modular terpadu (*Clean Main Architecture*) serta manajemen pengurangan stok dinamis & pembatalan item di RAM.
6. **Versi 2b (`2b10`–`2b40`):** Operasi Berkas (*File I/O*) untuk membaca katalog CSV, mencatat riwayat transaksi permanen (*append mode*), membuat berkas struk `.txt`, dan sinkronisasi stok ke berkas.
7. **Versi 3a–3d:** Pemrograman Berorientasi Objek (PBO) murni (*Class `Barang`, `Transaksi`, `Kasir`*, Enkapsulasi, Repository/DAO SQLite, *Inheritance*, *Polymorphism*, *Interface*, dan *Exception Handling*).
8. **Versi 4a:** Antarmuka Grafis (GUI) berarsitektur **Model-View-Controller (MVC)** dengan framework resmi tiap bahasa.

### Fitur yang Sengaja Belum Hadir pada Versi 2a21
- Pengurangan stok barang secara otomatis di memori dan fitur pembatalan item keranjang (`2a40`).
- Penyimpanan data permanen ke berkas teks/CSV maupun basis data SQLite (`2b` & `3b`).
- Deklarasi `class` model domain OOP dan antarmuka grafis GUI (`3a` & `4a`).

---

## 5. Daftar Berkas, Panduan Eksekusi, & Komparasi 9 Bahasa

### 5.1 Daftar Berkas dalam Direktori

| Berkas | Bahasa / Jenis | Target Ekosistem & UI (Peta Versi 4a) |
| :--- | :--- | :--- |
| [`Program_Kasir_2a21.cpp`](Program_Kasir_2a21.cpp) | C++ (Baseline) | Qt Framework (Desktop POS Performa Tinggi) |
| [`Program_Kasir_2a21.java`](Program_Kasir_2a21.java) | Java (OpenJDK 21 LTS) | JavaFX (Desktop Enterprise) |
| [`Program_Kasir_2a21.kt`](Program_Kasir_2a21.kt) | Kotlin (`kotlinc 2.1.0` / JVM) | Jetpack Compose (Android & Desktop Modern) |
| [`Program_Kasir_2a21.cs`](Program_Kasir_2a21.cs) | C# 5 (.NET Framework 4.8 / `csc.exe`) | WPF / .NET MAUI / Blazor |
| [`Program_Kasir_2a21.dart`](Program_Kasir_2a21.dart) | Dart (SDK 3.13+) | Flutter Framework (Cross-Platform) |
| [`Program_Kasir_2a21.ts`](Program_Kasir_2a21.ts) | TypeScript (Node.js + `tsx` v4) | React / React Native / Electron |
| [`Program_Kasir_2a21.js`](Program_Kasir_2a21.js) | JavaScript (Node.js v24) | React / React Native / Electron |
| [`Program_Kasir_2a21.py`](Program_Kasir_2a21.py) | Python 3.12 | CustomTkinter / PyQt / Flet |
| [`Program_Kasir_2a21.php`](Program_Kasir_2a21.php) | PHP 8.4 CLI | Laravel / MVC Native (Web POS) |
| [`Soal_Program_Kasir_2a21.md`](Soal_Program_Kasir_2a21.md) | Dokumen Soal (Markdown) | Panduan Tugas & Skenario Uji Mahasiswa |
| [`Soal_Program_Kasir_2a21.txt`](Soal_Program_Kasir_2a21.txt) | Dokumen Soal (Plain Text) | Salinan Sinkron Dokumen Soal |
| [`README.md`](README.md) | Dokumentasi Versi | Ringkasan Eksekutif & Komparasi 9 Bahasa |

### 5.2 Panduan Eksekusi Terminal (*How to Run*)

Pastikan terminal berada di direktori yang berisi berkas program, lalu jalankan perintah sesuai bahasa masing-masing:

| Bahasa | Perintah Kompilasi & Eksekusi Terminal |
| :--- | :--- |
| **C++** | `g++ -std=c++17 Program_Kasir_2a21.cpp -o Program_Kasir_2a21 && ./Program_Kasir_2a21` *(Windows: `Program_Kasir_2a21.exe`)* |
| **Java** | `javac Program_Kasir_2a21.java && java Program_Kasir_2a21` |
| **Kotlin** | `kotlinc Program_Kasir_2a21.kt -include-runtime -d Program_Kasir_2a21.jar && java -jar Program_Kasir_2a21.jar` |
| **C# (C# 5)** | `csc /nologo Program_Kasir_2a21.cs && Program_Kasir_2a21.exe` |
| **Dart** | `dart run Program_Kasir_2a21.dart` |
| **TypeScript** | `npx tsx Program_Kasir_2a21.ts` |
| **JavaScript** | `node Program_Kasir_2a21.js` |
| **Python** | `python Program_Kasir_2a21.py` *(atau `python3 Program_Kasir_2a21.py`)* |
| **PHP** | `php Program_Kasir_2a21.php` |

### 5.3 Tabel Perbandingan Sintaks & Pustaka 9 Bahasa

Tabel berikut membandingkan secara langsung (*Apple-to-Apple*) bagaimana pustaka, tipe predikat boolean, pembungkus fungsi, input guarding, dan pemformatan tabel ditulis di ke-9 kode sumber `Program_Kasir_2a21`:

| Aspek Bahasa | C++ | Java | Kotlin | C# (C# 5) | Dart | TypeScript | JavaScript | Python | PHP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Pustaka / Direktif yang Dipakai** | `#include <iostream>`, `<string>`, `<iomanip>`, `<limits>` | `import java.util.Scanner;` | `import java.util.Scanner`, `kotlin.system.exitProcess` | `using System;`, `using System.Collections.Generic;` | `import 'dart:io';` | `import * as readline from 'node:readline';` | `'use strict';`, `require('node:readline')` | `import re`, `import sys` | `declare(strict_types=1);` |
| **Tipe Boolean & Literal** | `bool` (`true` / `false`) | `boolean` (`true` / `false`) | `Boolean` (`true` / `false`) | `bool` (`true` / `false`) | `bool` (`true` / `false`) | `boolean` (`true` / `false`) | Dinamis (`true` / `false`) | `bool` (`True` / `False`) | `bool` (`true` / `false`) |
| **Contoh Deklarasi Predikat** | `bool isPilihanValid(int pilihan, int jumlahMaster)` | `public static boolean isPilihanValid(int pilihan, int jumlahMaster)` | `fun isPilihanValid(pilihan: Int, jumlahMaster: Int): Boolean` | `static bool IsPilihanValid(int pilihan, int jumlahMaster)` | `bool isPilihanValid(int pilihan, int jumlahMaster)` | `function isPilihanValid(pilihan: number, jumlahMaster: number): boolean` | `function isPilihanValid(pilihan, jumlahMaster)` | `def is_pilihan_valid(pilihan: int, jumlah_master: int) -> bool:` | `function isPilihanValid(int $pilihan, int $jumlahMaster): bool` |
| **Tipe Kembalian Prosedur** | `void` | `void` (`static void`) | `Unit` (implisit) | `void` (`static void`) | `void` | `void` (`Promise<void>` pada `main`) | Implisit `undefined` | `-> None` (type hint) | `: void` |
| **Wadah Subprogram** | Top-level (tanpa `class`) | Wajib `public class` + `static` | Top-level `fun` (tanpa `class`) | Wajib `class` + `static` | Top-level (tanpa `class`) | Top-level `function` | Top-level `function` | Top-level `def` (`if __name__ == "__main__"`) | Top-level `function` (`main();`) |
| **Output & Error Stream** | `cout <<`, `cerr <<` | `System.out.println`, `System.err.println` | `println`, `System.err.println` | `Console.WriteLine`, `Console.Error.WriteLine` | `stdout.writeln`, `stderr.writeln` | `console.log`, `process.stdout.write`, `process.stderr.write` | `console.log`, `process.stdout.write`, `process.stderr.write` | `print`, `sys.stdout.write`, `file=sys.stderr` | `echo`, `fwrite(STDERR, ...)` |
| **Format Tabel & Garis** | `setw`, `left`, `right`, `setfill(' ')` | `System.out.printf`, `StringBuilder` | `String.format`, `repeat()` | `string.Format`, `new string(c, n)` | `padRight`, `padLeft`, `karakter * panjang` | `padEnd`, `padStart`, `repeat()` | `padEnd`, `padStart`, `repeat()` | F-string `:<4` / `:>23`, `karakter * panjang` | `sprintf`, `str_repeat()` |
| **Input Aman, Validasi & EOF** | `cin >>` + `cin.eof()` + `bersihkanBufferInput()` (`cin.clear()`, `cin.ignore()`), `return 1` | `Scanner(System.in)` (`hasNext()`, `hasNextInt()`, `next()`, `nextLine()`), `System.exit(1)` | ``Scanner(System.`in`)``, `bacaBilanganBulat()`, `exitProcess(1)` | `Console.ReadLine()` (`== null`), `Queue<string>`, `int.TryParse(..., out hasilParse)`, `Environment.Exit(1)` | `stdin.readLineSync()` (`== null`), `int.tryParse()`, `exit(1)` | `rl[Symbol.asyncIterator]()`, regex `/^-?\d+$/` + `Number.parseInt()`, `rl.close()`, `process.exitCode = 1` | `rl[Symbol.asyncIterator]()`, regex `/^-?\d+$/` + `Number.parseInt()`, `rl.close()`, `process.exitCode = 1` | `sys.stdin.readline()` (`== ""`), `re.fullmatch(r"[+-]?\d+", teks)`, `sys.exit(1)` | `fgets(STDIN)` (`=== false`), `preg_match('/^[+-]?\d+$/', $teks)`, `exit(1)` |
| **Loop Multi-Sesi** | `do { ... } while (...)` | `do { ... } while (...)` | `do { ... } while (...)` | `do { ... } while (...)` | `do { ... } while (...)` | `do { ... } while (...)` | `do { ... } while (...)` | `while True:` + `break` | `do { ... } while (...)` |
| **Standar Penamaan** | C++ Core Guidelines (`camelCase`) | Oracle Java (`camelCase`) | JetBrains Kotlin (`camelCase`) | Microsoft .NET (`PascalCase` method `Is...`) | Effective Dart (`lowerCamelCase`) | TS Handbook / Airbnb (`camelCase`) | Airbnb / MDN JS (`camelCase`) | PEP 8 (`snake_case`) | PHP-FIG PSR-1/PSR-12 (`camelCase`) |

### 5.4 Catatan Praktis Pustaka & Fitur Baru yang Digunakan
- **C++ (`<limits>` & `std::setfill`):** `numeric_limits<streamsize>::max()` dipakai oleh `bersihkanBufferInput()` agar seluruh sisa baris yang salah ketik dibuang tuntas tanpa *magic number*, sementara `cout << left << setfill(' ')` memulihkan *state* stream agar tidak memengaruhi cetakan berikutnya.
- **Java & Kotlin (`java.util.Scanner`):** Karena `in` adalah kata kunci operator di Kotlin, akses ke aliran input Java harus ditulis dengan *backtick*: ``Scanner(System.`in`)``. Kotlin menggunakan `kotlin.system.exitProcess(1)` sebagai padanan `System.exit(1)` di Java dan `return 1` di `main()` C++.
- **C# 5 (`csc.exe` & `System.Collections.Generic.Queue<string>`):** Kode C# menjaga kompatibilitas penuh dengan compiler **C# 5** (.NET Framework 4.8) sehingga memakai `string.Format()` dan mendeklarasikan `int hasilParse;` sebelum `int.TryParse(token, out hasilParse)` (tanpa interpolasi string `$"..."` atau *inline `out`* C# 6/7+). `Queue<string>` dipakai untuk meniru perilaku pembacaan token ala `cin >>` C++.
- **Dart 3 (`dart:io` & Null Safety):** `stdin.readLineSync()` mengembalikan `String?` (`null` saat EOF) dan `int.tryParse()` mengembalikan `int?` (`null` jika teks bukan angka bulat), sehingga input huruf tidak memicu *exception*.
- **TypeScript & JavaScript (`node:readline` Async Iterator):** Karena Node.js bersifat asinkron non-blocking, `main()` dibuat `async` dan memakai satu `rl[Symbol.asyncIterator]()` tunggal agar masukan baris yang dikirim lewat *pipe* tidak hilang antar-pertanyaan. Blok `finally` dan `main().catch(...)` memastikan `rl.close()` selalu dipanggil sehingga proses Node.js tidak menggantung.
- **Python 3 (`sys` & `re`):** `sys.stdin.readline()` membedakan baris kosong (`"\n"`) dengan kondisi EOF (`""`). Validasi pola `re.fullmatch(r"[+-]?\d+", teks)` mencegah literal Python seperti `1_000` lolos sebagai input integer biasa, dan `1 <= pilihan <= jumlah_master` memanfaatkan *chained comparison* khas Python.
- **PHP 8 (`declare(strict_types=1);` & `fgets(STDIN)`):** Mode ketat `strict_types=1` mencegah konversi tipe otomatis diam-diam pada argumen maupun return `bool`. Pengecekan `preg_match('/^[+-]?\d+$/', $teks) === 1` mencegah `(int)"abc"` berubah menjadi `0`, dan `"\n"` dipakai eksplisit agar akhir baris konsisten lintas OS.

---

## 6. Poin Penting Transisi PBO

Menjelang peralihan dari Pemrograman Terstruktur (Seri 2) menuju Pemrograman Berorientasi Objek Murni (Seri 3), perhatikan 4 poin konseptual berikut:

1. **Variabel vs Atribut (*Field / Property*):**
   Pada Versi 2a21, data produk (`kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`) masih berupa **variabel** array paralel di dalam `main()` yang harus dikirim satu per satu sebagai argumen fungsi. Di Versi 3a nanti, data-data tersebut akan disatukan menjadi **Atribut (*Field/Property*)** milik sebuah `class Barang`.
2. **Prosedur / Fungsi Independen vs *Method*:**
   Subprogram seperti `isPilihanValid()`, `hitungSubtotal()`, dan `cetakStrukTransaksi()` di versi ini adalah **prosedur/fungsi independen**. Ketika memasuki paradigma PBO, fungsi-fungsi tersebut akan melekat sebagai **Method** (*behavior*) di dalam objek terkait (misalnya `transaksi.isUangKurang(bayar)` atau `barang.isStokMencukupi(qty)`).
3. **Klarifikasi Struktur Bahasa vs Paradigma PBO Murni:**
   - Pada **Java** (`public class Program_Kasir_2a21`) dan **C#** (`class Program_Kasir_2a21`), penulisan `class` merupakan syarat sintaks bahasa agar program dapat dikompilasi. Seluruh subprogramnya sengaja diberi kata kunci `static` dan **belum** membuat objek data apa pun (`new Barang(...)`), sehingga paradigmanya tetap **prosedural terstruktur**.
   - Sebaliknya, **C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP** memungkinkan penulisan fungsi prosedural langsung di tingkat file/modul tanpa pembungkus `class`.
4. **Fungsi Predikat sebagai Jembatan Enkapsulasi:**
   Memindahkan aturan validasi ke fungsi predikat (`is...`) mengajarkan prinsip *Single Source of Truth* dan pemisahan tanggung jawab (*separation of concerns*)—fondasi utama sebelum membungkus data dan aturan validasi bersama-sama ke dalam *Class* pada materi PBO murni.
