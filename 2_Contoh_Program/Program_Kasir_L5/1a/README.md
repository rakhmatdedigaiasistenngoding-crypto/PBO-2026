# Program Kasir Warung Makmur Jaya — Versi 1a

Dokumentasi modul praktikum **Pemrograman Berorientasi Objek (PBO 2026)** untuk **Program Kasir Versi 1a** lintas 9 bahasa pemrograman (*Unified Domain Problem*): **C++ (Baseline), Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, dan PHP**.

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi Ini

* **Nama Program:** Program Kasir Warung Makmur Jaya
* **Versi:** `Versi 1a` (*Prototype Variabel Tunggal Sekuensial*)
* **Paradigma Saat Ini:** Prosedural Sekuensial Primitif (Level 0 menuju PBO)
* **Fokus Pembelajaran Utama:**
  * Memahami bagaimana program menyimpan data ke memori RAM menggunakan **variabel tunggal terpisah** secara berurutan dari atas ke bawah (*top-down*).
  * Melatih pemetaan data dunia nyata menjadi tipe data yang tepat (teks/`string` dan bilangan bulat/`int` atau `number`).
  * Memahami inisialisasi nilai secara langsung di dalam kode (*hardcode*) serta mencetak informasi terstruktur ke layar terminal.
* **Konsep yang Sengaja Belum Digunakan:**
  * Belum menggunakan **Array / List / Map** (seluruh data ditampung pada variabel mandiri seperti `nama1`, `nama2`, `nama3`).
  * Belum menggunakan **Percabangan** (`if`, `switch`, `when`, `match`) maupun **Input Interaktif**.
  * Belum menggunakan **Perulangan** (`for`, `while`, `do-while`, `foreach`).
  * Belum menggunakan **Fungsi/Method tambahan**, **File I/O**, maupun **Class & Object OOP** (penghimpunan data masih bersifat sekuensial di dalam `main`).

---

## 2. Karakteristik Data yang Disimpan

Seluruh 9 berkas kode sumber mengimplementasikan skenario data yang identik (*Apple-to-Apple*):

1. **Template Identitas Header & Footer (5 Variabel/Konstanta):**
   * `namaPengembang` (`"Rakhmat Dedi G"`)
   * `namaMahasiswa` (`"Budi Santoso"` — template untuk diganti mahasiswa)
   * `npmMahasiswa` (`"22081010099"` — template NPM untuk diganti mahasiswa)
   * `kelasMahasiswa` (`"IF-26-PBO"` — template kelas untuk diganti mahasiswa)
   * `versiProgram` (`"Versi 1a"`)
2. **Data Barang Contoh Dosen (3 Produk × 4 Atribut Inti):**

   | No | Nama Variabel | `nama` | `merk` | `kategori` | `harga` |
   |:---:|:---|:---|:---|:---|:---:|
   | 1 | `*1` (`nama1`..`harga1`) | Beras Ramos | Maknyuss | Sembako | `75000` |
   | 2 | `*2` (`nama2`..`harga2`) | Minyak Goreng | Bimoli | Sembako | `18000` |
   | 3 | `*3` (`nama3`..`harga3`) | Mie Instan | Indomie | Makanan | `3000` |

3. **Tujuan Pembatasan & *The Missing Code Method*:**
   * Program contoh dosen sengaja dibatasi hanya memuat **3 barang** dan **4 atribut inti** (`nama`, `merk`, `kategori`, `harga`).
   * Atribut pelengkap inventaris seperti **`satuan`**, **`stok`**, dan **`ukuran`** sengaja **dihilangkan** dari kode contoh dosen.
   * Pembatasan ini bertujuan agar mahasiswa melihat langsung betapa tidak efisiennya menduplikasi variabel satu per satu secara manual (yang menjadi alasan kuat mengapa di versi berikutnya dibutuhkan Array/List dan Class PBO), sekaligus melatih analisis tipe data sebelum mengerjakan tugas modifikasi.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Rincian lengkap tugas, tabel 20 inventaris master Warung Makmur Jaya, diagram alir ISO 5807, serta contoh target output tersedia di dokumen [`Soal_Program_Kasir_1a.md`](./Soal_Program_Kasir_1a.md) dan [`Soal_Program_Kasir_1a.txt`](./Soal_Program_Kasir_1a.txt). Berikut ringkasan poin wajibnya:

1. **Lengkapi Data Produk & Atribut yang Hilang (*Missing Code*):**
   * Tambahkan produk baru dari tabel 20 inventaris master pada dokumen soal sesuai ketentuan praktikum.
   * Lengkapi atribut yang belum ada pada contoh dosen (`satuan`, `stok`, dan `ukuran`) dengan tipe data yang tepat (`int` / `number` untuk `stok`, dan `string` / `str` untuk `satuan` serta `ukuran`).
   * Format tampilan stok wajib menampilkan angka stok berdampingan dengan satuan dan ukuran (contoh: `Stok : 10 Karung (Ukuran: 5 kg)`).
2. **Isi Biodata Identitas Mahasiswa (Header & Footer Output):**
   * Ganti nilai template `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan identitas resmi Anda sehingga tercetak jelas pada bagian **Header** (awal terminal) dan **Footer** (akhir terminal).
3. **Aturan Anti-Copas (`_NPM` & Penamaan Berkas):**
   * Setiap variabel baru yang Anda tambahkan wajib diberi akhiran `_NPM` Anda (contoh: `stok1_22081010099`, `satuan1_22081010099`, `ukuran1_22081010099`, `nama4_22081010099`).
   * Simpan berkas tugas Anda dengan format `Program_Kasir_1a_[NPM].[ekstensi]` (khusus Java, sesuaikan pula nama `public class`-nya agar sama persis dengan nama berkas `.java`).
4. **Batasan Ketat Pengerjaan:**
   * Dilarang memakai input interaktif (`cin`, `Scanner`, `input()`, `readline`, dll.).
   * Dilarang memakai Array / List / Dictionary / Map.
   * Dilarang memakai perulangan (`for`, `while`, `do-while`) maupun Class model custom (PBO murni).

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Versi 1a adalah fondasi paling awal dari seri pengembangan iteratif Program Kasir Warung Makmur Jaya:

| Tahap / Versi | Fokus Pengembangan | Fitur yang Belum Ada di Versi 1a |
|:---:|:---|:---|
| **1a *(Saat Ini)*** | Variabel Tunggal Sekuensial | Hanya menyimpan & mencetak data statis secara berurutan |
| **1b** | Array / List 1-Dimensi Paralel | Mengelompokkan data sejenis ke dalam indeks array (akses manual tanpa loop) |
| **1b1** | Array / List 2-Dimensi | Matriks data homogen (teks terpisah dari angka) |
| **1c** | Percabangan (`if` / `switch` / `when`) | Memilih barang via Kode SKU, keranjang bertingkat, diskon, dan tipe desimal `double` |
| **1d** (`1d10`–`1d30`) | Perulangan (`for`, `while`, `do-while`) | Otomatisasi cetak etalase/struk, validasi input & uang kurang, serta sesi kasir multi-pelanggan |
| **2a** | Modularisasi Prosedur & Fungsi | Memecah logika cetak, hitung, dan validasi menjadi subprogram terstruktur |
| **2b** | File I/O & Persistensi Berkas | Membaca katalog master & menyimpan log transaksi ke berkas teks/CSV |
| **3a – 3b** | **PBO Murni & DAO / SQLite** | Membungkus data & perilaku menjadi Class (`Barang`, `Transaksi`, `Kasir`) serta persistensi Repository/DAO |
| **4a** | **GUI Berbasis Pola MVC** | Antarmuka grafis modern sesuai ekosistem bahasa (Qt, JavaFX, WPF/.NET MAUI/Blazor, CustomTkinter/PyQt/Flet, Laravel/MVC, React/Electron, Jetpack Compose, Flutter) |

---

## 5. Daftar Berkas, Panduan Eksekusi & Perbandingan 9 Bahasa

### A. Daftar Berkas di Folder Ini

| Berkas | Bahasa / Jenis | Target UI Industri (Tahap 4a) |
|:---|:---|:---|
| `Program_Kasir_1a.cpp` | C++ (Baseline Utama) | Qt Framework |
| `Program_Kasir_1a.java` | Java (OpenJDK) | JavaFX |
| `Program_Kasir_1a.kt` | Kotlin (`kotlinc-jvm`) | Jetpack Compose |
| `Program_Kasir_1a.cs` | C# (Kompatibel C# 5 / .NET Framework 4.8) | WPF / .NET MAUI / Blazor |
| `Program_Kasir_1a.dart` | Dart (Dart SDK) | Flutter |
| `Program_Kasir_1a.ts` | TypeScript (Node.js + `tsx`) | React / React Native / Electron |
| `Program_Kasir_1a.js` | JavaScript (Node.js) | React / React Native / Electron |
| `Program_Kasir_1a.py` | Python 3 | CustomTkinter / PyQt / Flet |
| `Program_Kasir_1a.php` | PHP CLI | Laravel / MVC Native |
| `Soal_Program_Kasir_1a.md` & `.txt` | Dokumen Spesifikasi Soal & Tugas | — |
| `README.md` | Dokumentasi Ringkasan Versi 1a | — |

### B. Panduan Eksekusi Terminal (*How to Run*)

Pastikan terminal berada di dalam direktori folder ini sebelum menjalankan perintah berikut:

| Bahasa | Perintah Kompilasi / Persiapan | Perintah Eksekusi Terminal |
|:---|:---|:---|
| **C++** | `g++ -std=c++17 Program_Kasir_1a.cpp -o Program_Kasir_1a.exe` *(Windows)*<br>`g++ -std=c++17 Program_Kasir_1a.cpp -o Program_Kasir_1a` *(Linux/macOS)* | `.\Program_Kasir_1a.exe` *(Windows)*<br>`./Program_Kasir_1a` *(Linux/macOS)* |
| **Java** | `javac Program_Kasir_1a.java` | `java Program_Kasir_1a` |
| **Kotlin** | `kotlinc Program_Kasir_1a.kt -include-runtime -d Program_Kasir_1a.jar` | `java -jar Program_Kasir_1a.jar` |
| **C#** | `csc Program_Kasir_1a.cs` *(Compiler `csc.exe` C# 5 / .NET Framework 4.8)* | `.\Program_Kasir_1a.exe` |
| **Dart** | *(Langsung dijalankan oleh Dart VM)* | `dart run Program_Kasir_1a.dart` |
| **TypeScript** | *(Langsung dijalankan oleh runner `tsx`)* | `npx tsx Program_Kasir_1a.ts` |
| **JavaScript** | *(Langsung dijalankan oleh Node.js)* | `node Program_Kasir_1a.js` |
| **Python** | *(Langsung dijalankan oleh Interpreter Python)* | `python Program_Kasir_1a.py` *(atau `python3 Program_Kasir_1a.py`)* |
| **PHP** | *(Langsung dijalankan oleh PHP CLI)* | `php Program_Kasir_1a.php` |

### C. Tabel Perbandingan Sintaks & Fitur Perdana Antar-9 Bahasa

Tabel berikut merangkum pustaka, titik masuk, deklarasi variabel/konstanta, perintah output, dan mekanisme penanganan keluar (*exit status*) yang **benar-benar digunakan** pada ke-9 berkas kode sumber Versi 1a:

| Aspek Sintaks | C++ | Java | Kotlin | C# (C# 5) | Dart | TypeScript | JavaScript | Python | PHP |
|:---|:---|:---|:---|:---|:---|:---|:---|:---|:---|
| **Pustaka / Impor Perdana** | `#include <iostream>`<br>`#include <string>`<br>`using namespace std;` | Otomatis `java.lang` (tanpa baris `import`) | Otomatis `kotlin.io` (tanpa baris `import`) | `using System;` | `import 'dart:io';` | Bawaan Node.js (tanpa `import`) | Bawaan Node.js (tanpa `require`/`import`) | Bawaan (*built-in*, tanpa `import`) | Tag `<?php` (tanpa `require`/`use`) |
| **Wadah & Entry Point** | `int main()` | `public class Program_Kasir_1a` + `public static void main(String[] args)` | `fun main()` (top-level) | `class Program_Kasir_1a` + `static void Main()` | `void main()` + `try { ... } catch (error)` | `async function main(): Promise<void>` + `main().catch(...)` | `async function main()` + `main().catch(...)` | `def main():` + `if __name__ == "__main__":` | `function main()` + pemanggilan eksplisit `main();` |
| **Sistem Tipe Data** | Statis (`string`, `int`) | Statis (`String`, `int`) | Statis (`String`, `Int`) | Statis (`string`, `int`) | Statis (`String`, `int`) | Statis (`string`, `number`) | Dinamis (tanpa anotasi tipe) | Dinamis (`str`, `int` implisit) | Dinamis (`string`, `int` implisit, prefiks `$`) |
| **Konstanta / Read-Only Identitas** | `const string` | `final String` | `val ...: String` | `const string` | `const String` | `const ...: string` | `const` | Assignment variabel biasa | Assignment variabel `$` |
| **Cetak Layar (`stdout`)** | `cout << ... << "\n";` & `endl;` | `System.out.println(...)` | `println(...)` | `Console.WriteLine(...)` | `print(...)` | `console.log(...)` | `console.log(...)` | `print(...)` | `echo "...\n";` |
| **Format Sisip Variabel** | Operator `<<` berantai | Operator `+` | String Template `"$var"` | `string.Format("{0}", var)` | String Interpolation `'$var'` | Template Literal `` `${var}` `` | Template Literal `` `${var}` `` | f-string `f"{var}"` | Interpolasi kutip ganda `"{$var}"` |
| **Status Keluar & Error Handling** | `return 0;` | Keluar `void` normal *(catatan: `System.exit(1);`)* | Keluar `Unit` normal *(catatan: `exitProcess(1)`)* | Keluar `void` normal *(catatan: `Environment.Exit(1);`)* | `stderr.writeln(...)` + `exit(1);` di `catch` | `console.error(...)` + `process.exitCode = 1;` di `.catch()` | `console.error(...)` + `process.exitCode = 1;` di `.catch()` | Selesai normal (exit code 0) | Selesai normal (exit code 0) |
| **Standar Penamaan Resmi** | C++ Core / Google Style | Oracle / Google Java Style | JetBrains Kotlin Conventions | Microsoft .NET Guidelines | Effective Dart | TS Handbook / Google TS Style | Airbnb / MDN Style | PEP 8 | PHP-FIG PSR-1 / PSR-12 |

#### Panduan Praktis Fitur Perdana di Versi 1a:
* **C++ (`endl` vs `"\n"`):** Pada baris item digunakan `"\n"` agar penulisan ke buffer konsol cepat, sedangkan `endl` di akhir footer memindahkan baris sekaligus memanggil *flush* buffer.
* **C# 5 (`string.Format`):** Kode C# menggunakan `string.Format("{0}", ...)` dan menghindari interpolasi `$"..."` agar 100% kompatibel dengan compiler `csc.exe` (.NET Framework 4.8).
* **Dart (`dart:io` & `try-catch`):** Meskipun belum ada input keyboard, `dart:io` sudah dikenalkan untuk menangani jalur error standar (`stderr.writeln`) dan mengembalikan exit code `1` lewat `exit(1)` apabila terjadi galat runtime.
* **TypeScript & JavaScript (`main().catch` & `process.exitCode = 1`):** Karena Versi 1a masih non-interaktif (belum membaca input terminal), kedua berkas tidak mengimpor `node:readline`. Eksekusi dibungkus ke dalam `async function main()` dengan `main().catch(...)` yang menulis galat ke `stderr` (`console.error`) dan menetapkan `process.exitCode = 1` apabila terjadi galat runtime.
* **PHP (`<?php` tanpa `?>` & `{$var}`):** Sesuai PSR-12, berkas PHP murni tidak memakai tag penutup `?>` agar tidak menyisakan spasi liar di output, dan interpolasi wajib menggunakan kutip ganda `"..."` (bukan kutip tunggal `'...'`).

---

## 6. Poin Penting Transisi PBO

Agar mahasiswa tidak bingung saat membandingkan struktur kode antar-bahasa sebelum masuk ke materi OOP (Versi 3a):

1. **Sintaks Pembungkus `class` vs Paradigma Murni:**
   * Pada **Java** (`public class Program_Kasir_1a`) dan **C#** (`class Program_Kasir_1a`), aturan tata bahasa memaksa setiap kode berada di dalam wadah `class` sejak baris pertama.
   * Meskipun ada kata kunci `class`, **Versi 1a di Java dan C# BELUM menerapkan PBO murni**—class tersebut hanya berfungsi sebagai pembungkus titik masuk `main()`/`Main()` untuk alur sekuensial, setara dengan `int main()` di **C++**, `fun main()` di **Kotlin**, `void main()` di **Dart**, `def main():` di **Python**, atau `function main()` di **PHP**.
2. **Transisi Istilah *Variabel* $\rightarrow$ *Atribut* (*Field / Property*):**
   * Saat ini `nama1`, `merk1`, `kategori1`, dan `harga1` berstatus **variabel lokal** yang berdiri sendiri di dalam `main`.
   * Nanti pada **Versi 3a (PBO)**, variabel-variabel tersebut akan dibungkus ke dalam cetakan `class Barang` sehingga statusnya berubah menjadi **Atribut** (*Field / Property*) milik objek.
3. **Transisi Istilah *Fungsi / Prosedur* $\rightarrow$ *Method*:**
   * `main()` pada C++, Kotlin, Dart, Python, PHP, JS, dan TS saat ini adalah **fungsi** prosedural independen.
   * Saat fungsi-fungsi tersebut nantinya diletakkan di dalam sebuah `class` untuk merepresentasikan perilaku objek (misal `tampilkanInfo()` di dalam `class Barang`), istilahnya berubah menjadi **Method** (sebagaimana `main` di Java dan `Main` di C# secara teknis sudah berstatus *static method* milik class pembungkus).
4. **Kompromi Penamaan Identitas Lintas Bahasa:**
   * Secara teori murni, konstanta statis di C++, Java, Kotlin, Python, dan PHP lazim memakai `UPPER_SNAKE_CASE`, dan di C# memakai `PascalCase`. Pada template identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`), seluruh 9 bahasa seragam memakai `camelCase` agar pemetaan template antar-bahasa tetap konsisten.
