# Program Kasir Warung "Makmur Jaya" - Versi 1c12
**Fokus Utama:** Normalisasi Huruf (*Case-Insensitive Normalization*) via Fungsi Uppercase pada Percabangan `if - else if - else` & Matriks 2D

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi Ini

* **Nama Modul:** `Program_Kasir_1c12` (Seri Digitalisasi Warung "Makmur Jaya")
* **Versi & Tingkat Pembelajaran:** Versi **1c12** — Pemrograman Prosedural / Modular Menuju PBO (Modul Percabangan Tingkat 2)
* **Paradigma:** Prosedural / Modular (**tanpa** perulangan `for`/`while`/`do-while` dan **tanpa** Class/Object PBO murni)
* **Evolusi dari Versi 1c11 ke 1c12:**
  * Pada **Versi 1c11**, pencocokan kode SKU bersifat kaku (*strict case-sensitive*), sehingga input huruf kecil seperti `"b002"` gagal mencocokkan kode master `"B002"`.
  * Pada **Versi 1c12**, program menerapkan **Normalisasi Teks (*String Case Normalization*)**: seluruh masukan kode dari kasir dikonversi menjadi **Huruf Kapital (Uppercase)** melalui fungsi pembantu `normalisasiUppercase` (atau `normalisasi_uppercase` di Python) sebelum dievaluasi pada rantai percabangan `if - else if - else` (`elif` di Python, `elseif` di PHP).
* **Tujuan Pembelajaran:**
  1. Memahami konsep *String Transformation* untuk membuat perangkat lunak lebih toleran terhadap kesalahan manusia (*user-friendly*).
  2. Memahami sifat *String Immutability* (pada bahasa seperti Java, Kotlin, C#, Dart, JS/TS, Python, PHP fungsi uppercase menghasilkan string baru yang wajib ditampung ke variabel hasil normalisasi `kodeNormal`) vs *mutability* `std::string` di C++.
  3. Menerapkan alur pemrosesan data terstruktur: membaca input secara aman terhadap EOF (*End-Of-File*) $\rightarrow$ menormalisasi input $\rightarrow$ mengevaluasi percabangan $\rightarrow$ menampilkan rincian hasil.

---

## 2. Karakteristik Data yang Disimpan

Program contoh dosen pada versi ini mempertahankan struktur **Matriks 2-Dimensi Homogen** (dari Versi 1b1) dengan batasan edukasi sebagai berikut:

* **Jumlah Data Contoh:** **3 produk awal** (`B001`, `B002`, `B003`).
  * `B001` — Beras Maknyuss (`Maknyuss`, `Sembako`) — `Rp 75000`
  * `B002` — Gula Pasir (`Gulaku`, `Sembako`) — `Rp 18000`
  * `B003` — Telur Ayam (Kiloan) (`(Tanpa Merk)`, `Sembako`) — `Rp 28000`
* **Struktur Matriks di Implementasi Contoh (9 Bahasa):**
  * **Matriks Teks (`3 x 4`)** (`barangTeks` / `barang_teks` / `$barangTeks`): menyimpan 4 kolom teks yaitu `[0] Kode`, `[1] Nama`, `[2] Merk`, dan `[3] Kategori`.
  * **Matriks Angka (`3 x 1`)** (`barangAngka` / `barang_angka` / `$barangAngka`): menyimpan 1 kolom angka yaitu `[0] Harga`.
* **Pembatasan Edukasi (*The Missing Code Method*):**
  * Program contoh dosen **sengaja membatasi** katalog hanya pada 3 barang dan **menghilangkan atribut satuan/ukuran serta jumlah stok** dari matriks contoh agar mahasiswa melatih analisis tipe data serta memperluas matriks dan percabangan secara mandiri.
  * Pada kode contoh sudah disediakan variabel identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) beserta prosedur `tampilkanHeader` dan `tampilkanFooter` sebagai pola *watermarking* resmi yang wajib diisi mahasiswa dengan biodatanya sendiri.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Rujukan spesifikasi lengkap terdapat pada [Soal_Program_Kasir_1c12.md](./Soal_Program_Kasir_1c12.md). Ringkasan kewajiban modifikasi mahasiswa dari program contoh adalah sebagai berikut:

| No | Komponen Tugas | Rincian Kewajiban Modifikasi |
| :---: | :--- | :--- |
| 1 | **Perbesar Matriks Data** | Perluas kapasitas `JUMLAH_BARANG` dan isi matriks teks & angka untuk menampung minimal **7 produk** (atau hingga 20 produk dari tabel Master Katalog Warung Makmur Jaya). |
| 2 | **Lengkapi Atribut (*Missing Code*)** | Tambahkan atribut **Satuan/Ukuran** bertipe string ke matriks teks dan atribut **Stok** bertipe integer ke matriks angka, lalu tampilkan pada katalog & rincian produk. |
| 3 | **Normalisasi & Perluas Percabangan** | Pertahankan tahap konversi uppercase sebelum percabangan, lalu perluas rantai `if - else if - else` (`elif` di Python, `elseif` di PHP) agar mengevaluasi seluruh kode barang tambahan menggunakan `kodeNormal`. |
| 4 | **Identitas & Anti-Copas (`_NPM`)** | Ganti nilai template `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada Header & Footer output dengan data asli Anda, dan tambahkan akhiran `_NPM` pada variabel input/normalisasi baru (mis. `inputKasir_2026001235`, `kodeNormal_2026001235`). |
| 5 | **Penamaan Berkas Tugas** | Simpan berkas jawaban dengan format `Program_Kasir_1c12_[NPM].[ekstensi]` (contoh: `Program_Kasir_1c12_2026001235.cpp`). |
| 6 | **Batasan Ketat** | **Dilarang** menggunakan perulangan (`for`, `while`, `do-while`, `foreach`) dan **dilarang** menggunakan Class/Object PBO domain (seperti `class Barang` / `class Kasir`). |
| 7 | **Uji Coba Tampilan** | Uji dengan input huruf kecil maupun campuran (mis. `b002` atau `b005`) dan pastikan terminal menampilkan `HASIL NORMALISASI` dalam huruf kapital beserta detail produknya. |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Posisi **Versi 1c12** dalam peta jalan (*roadmap*) pengembangan Program Kasir Warung "Makmur Jaya":

* **Versi 1a:** Variabel dasar tunggal sekuensial *(Selesai)*
* **Versi 1b:** Array 1-dimensi paralel *(Selesai)*
* **Versi 1b1:** Array 2-dimensi homogen (matriks teks & angka) *(Selesai)*
* **Versi 1c11:** Percabangan kaku (*strict case-sensitive*) berbasis kode SKU *(Selesai)*
* **Versi 1c12:** **Normalisasi huruf (*case-insensitive normalization*) via fungsi uppercase** *(Versi Saat Ini)*
* **Fitur yang Sengaja BELUM Ada Saat Ini (Hadir di Versi Berikutnya):**
  * **Versi 1c13:** Validasi format panjang karakter (*pre-condition validation* tepat 4 digit).
  * **Versi 1c20 (`1c2`):** Pemilihan barang cepat via nomor urut ID angka (`switch - case - break - default`).
  * **Versi 1c30 (`1c3`):** Keranjang belanja multi-item statis & perhitungan subtotal.
  * **Versi 1c40 (`1c4`):** Pemilihan metode pembayaran (`switch`), biaya admin, & diskon produk.
  * **Versi 1d (`1d10`–`1d30`):** Perulangan (`for`, `while`, `do-while`) untuk cetak katalog/struk otomatis, validasi pembayaran, & sesi transaksi multi-pelanggan.
  * **Versi 2a – 2b:** Modularisasi subprogram penuh serta pembacaan/penulisan berkas (File I/O).
  * **Versi 3a – 3b:** Penerapan **PBO Murni** (`class Barang`, `class Kasir`) dan persistensi data (*Repository/DAO*).
  * **Versi 4a:** Antarmuka Grafis (GUI) berbasis arsitektur **Model-View-Controller (MVC)**.

---

## 5. Daftar Berkas & Panduan Eksekusi (How to Run)

Seluruh berkas sumber di bawah ini berada pada direktori yang sama dan mengimplementasikan studi kasus identik lintas 9 bahasa pemrograman:

| Bahasa Pemrograman | Berkas Sumber | Perintah Kompilasi / Eksekusi Terminal |
| :--- | :--- | :--- |
| **C++ (Baseline)** | [Program_Kasir_1c12.cpp](./Program_Kasir_1c12.cpp) | `g++ Program_Kasir_1c12.cpp -o Program_Kasir_1c12.exe && ./Program_Kasir_1c12.exe` |
| **Java** | [Program_Kasir_1c12.java](./Program_Kasir_1c12.java) | `javac Program_Kasir_1c12.java && java Program_Kasir_1c12` |
| **Kotlin** | [Program_Kasir_1c12.kt](./Program_Kasir_1c12.kt) | `kotlinc Program_Kasir_1c12.kt -include-runtime -d Program_Kasir_1c12.jar && java -jar Program_Kasir_1c12.jar` |
| **C# (C# 5 / .NET 4.8)** | [Program_Kasir_1c12.cs](./Program_Kasir_1c12.cs) | `csc Program_Kasir_1c12.cs && ./Program_Kasir_1c12.exe` |
| **Dart** | [Program_Kasir_1c12.dart](./Program_Kasir_1c12.dart) | `dart run Program_Kasir_1c12.dart` |
| **TypeScript** | [Program_Kasir_1c12.ts](./Program_Kasir_1c12.ts) | `npx tsx Program_Kasir_1c12.ts` |
| **JavaScript (CommonJS)** | [Program_Kasir_1c12.js](./Program_Kasir_1c12.js) | `node Program_Kasir_1c12.js` |
| **Python** | [Program_Kasir_1c12.py](./Program_Kasir_1c12.py) | `python Program_Kasir_1c12.py` |
| **PHP (CLI)** | [Program_Kasir_1c12.php](./Program_Kasir_1c12.php) | `php Program_Kasir_1c12.php` |

**Berkas Dokumen Soal di Folder Ini:**
* [Soal_Program_Kasir_1c12.md](./Soal_Program_Kasir_1c12.md)
* [Soal_Program_Kasir_1c12.txt](./Soal_Program_Kasir_1c12.txt)

---

## 6. Poin Penting Transisi PBO & Komparasi Sintaks 9 Bahasa

### A. Poin Penting Transisi Menuju PBO
1. **Struktur Pembungkus Bahasa vs Paradigma Murni:**
   * Pada **Java** (`public class Program_Kasir_1c12`) dan **C#** (`class Program_Kasir_1c12`), aturan sintaks bahasa mewajibkan titik masuk program dibungkus di dalam sebuah `class`. Meskipun demikian, seluruh fungsi pembantu memakai kata kunci `static` dan alurnya masih **prosedural** (sama seperti `main()` dan fungsi bebas di C++, Kotlin, Dart, JS, TS, Python, maupun PHP).
   * Pemodelan PBO murni dengan pembuatan objek/instansiasi (`class Barang`, `class Kasir`) baru dimulai pada **Versi 3a**.
2. **Terminologi Prosedural $\rightarrow$ PBO:**
   * **Variabel** (`barangTeks`, `barangAngka`, `kodeNormal`, atau padanan `snake_case` Python: `barang_teks`, `barang_angka`, `kode_normal`) pada versi ini kelak menjadi **Atribut / Field / Property** ketika dibungkus ke dalam Class.
   * **Fungsi & Prosedur** (`normalisasiUppercase`, `tampilkanHeader`, `tampilkanKatalog`, `prosesPencarianBarang`, `tampilkanFooter`, atau padanan `snake_case` Python: `normalisasi_uppercase`, `tampilkan_header`, `tampilkan_katalog`, `proses_pencarian_barang`, `tampilkan_footer`) kelak menjadi **Method** yang melekat pada perilaku sebuah Class.
3. **Sifat *Immutability* String vs *Mutability* C++:**
   * Di C++, `std::string` bersifat *mutable*, sehingga `std::transform(...)` memodifikasi parameter salinan *by-value* `teksAsli` secara langsung di tempat.
   * Di Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, dan PHP, operasi uppercase mengembalikan **nilai string baru** tanpa mengubah variabel `inputKasir` aslinya. Oleh karena itu nilai kembalian fungsi normalisasi wajib disimpan ke variabel baru (`kodeNormal` / `kode_normal` / `$kodeNormal`) sebelum masuk ke blok `if`.
4. **Komparasi Kesamaan Teks & Akses Matriks 2D:**
   * **Java** wajib menggunakan `.equals()` untuk membandingkan isi teks `String` (karena operator `==` membandingkan alamat referensi objek).
   * **TypeScript, JavaScript, dan PHP** menggunakan *strict equality* (`===`) agar terhindar dari konversi tipe otomatis (*type coercion* / *type juggling*).
   * **C#** menggunakan *rectangular array* `string[,]` dan `int[,]` yang diakses dengan koma `[baris, kolom]`, berbeda dari sintaks kurung siku ganda `[baris][kolom]` pada 8 bahasa lainnya.

### B. Tabel Komparasi Sintaks Antar-9 Bahasa (Implementasi Aktual Versi 1c12)

| Bahasa | Pustaka / Import yang Dipakai | Fungsi / Method Normalisasi Uppercase | Input Terminal (Aman EOF) | Output Terminal | Deklarasi Matriks 2D | Percabangan & Perbandingan String |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `#include <algorithm>`, `<cctype>`, `<iostream>`, `<string>` | `std::transform(..., std::toupper)` *(memakai `static_cast<unsigned char>`)* | `std::getline(std::cin, inputKasir)` | `std::cout << ...` | `const std::string [3][4]` & `const int [3][1]` | `if / else if / else` dengan `==` |
| **Java** | `java.io.BufferedReader`, `IOException`, `InputStreamReader`, `java.util.Locale` | `teksAsli.toUpperCase(Locale.ROOT)` | `BufferedReader.readLine()` | `System.out.println(...)` / `System.out.print(...)` | `String[][]` & `int[][]` | `if / else if / else` dengan `.equals(...)` |
| **Kotlin** | `kotlin.system.exitProcess` | `teksAsli.uppercase()` | `readlnOrNull()` *(plus `.trimEnd('\r')`)* | `println(...)` / `print(...)` | `Array<Array<String>>` & `Array<IntArray>` | `if / else if / else` dengan `==` |
| **C#** | `using System;`, `using System.IO;` | `teksAsli.ToUpper()` | `Console.ReadLine()` *(plus `.TrimEnd('\r')`)* | `Console.WriteLine(...)`, `Console.Write(...)`, `string.Format(...)` | `string[,]` & `int[,]` *(akses `[i, j]`)* | `if / else if / else` dengan `==` |
| **Dart** | `import 'dart:io';` | `teksAsli.toUpperCase()` | `stdin.readLineSync()` *(menangani `StdinException`)* | `print(...)` / `stdout.write(...)` | `List<List<String>>` & `List<List<int>>` | `if / else if / else` dengan `==` |
| **TypeScript** | `import * as readline from "node:readline";` | `teksAsli.toUpperCase()` | `readline.createInterface` (`line`/`close` via `Promise`, ditutup `rl?.close()`) | `console.log(...)` / `process.stdout.write(...)` | `string[][]` & `number[][]` | `if / else if / else` dengan `===` |
| **JavaScript** | `const readline = require("node:readline");` | `String(teksAsli).toUpperCase()` | `readline.createInterface` (`line`/`close` via `Promise`, ditutup `rl.close()`) | `console.log(...)` / `process.stdout.write(...)` | Nested Array `const [...]` | `if / else if / else` dengan `===` |
| **Python** | `import sys` | `teks_asli.upper()` | `sys.stdin.readline()` *(cek `""` & hapus `\n`/`\r`)* | `print(f"...")` / `print(..., end="", flush=True)` | Nested `list` (`list[list[str]]`, `list[list[int]]`) | `if / elif / else` dengan `==` |
| **PHP** | Built-in CLI (`STDIN`, `STDERR`) | `strtoupper($teksAsli)` | `fgets(STDIN)` *(cek `=== false`, `str_ends_with()`, `substr()`)* | `echo ... . "\n";` | Nested Array `[...]` & `define()` | `if / elseif / else` dengan `===` |
