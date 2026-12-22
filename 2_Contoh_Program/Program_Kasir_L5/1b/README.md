# Program Kasir Warung Makmur Jaya — Versi 1b

**Topik Pembelajaran:** Struktur Data Array / List 1-Dimensi Paralel (*Parallel Arrays*) Tanpa Perulangan  
**Tingkat Pembelajaran:** Pemrograman Prosedural Dasar (Pra-OOP)  
**Dokumen Acuan Tugas:** `Soal_Program_Kasir_1b.md`

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi Ini

* **Nama Program:** Program Kasir Warung Makmur Jaya
* **Versi:** `Versi 1b` (`Program_Kasir_1b`)
* **Paradigma:** Pemrograman Prosedural Dasar (belum menggunakan Class/Object PBO murni)
* **Fokus Konsep Utama:**
  * Mengubah penyimpanan data dari variabel tunggal terpisah pada Versi 1a (`nama1`, `nama2`, `nama3`) menjadi wadah terstruktur berupa **Array / List 1-Dimensi Paralel**.
  * Memahami pengalamatan elemen melalui nomor indeks yang selalu dimulai dari nol (**Zero-Based Indexing**: `[0]`, `[1]`, `[2]`).
  * Mengisi dan mencetak data array secara manual satu per satu **tanpa perulangan (*looping*)**, sehingga mahasiswa merasakan langsung mengapa pola repetitif pada indeks manual kelak membutuhkan struktur kontrol perulangan.
* **Fitur yang Sengaja Belum Ada di Versi 1b:**
  * Belum ada Perulangan (`for`, `while`, `do-while`, `forEach`, `map`).
  * Belum ada Percabangan (`if`, `else`, `switch`, `when`, `match`).
  * Belum ada Masukan Interaktif Pengguna (`cin`, `Scanner`, `Console.ReadLine`, `input()`, dll.) — seluruh data masih di-*hardcode* di dalam kode.
  * Belum ada Pemecahan Fungsi/Prosedur (modularisasi), File I/O, maupun Class/Object OOP.

---

## 2. Karakteristik Data yang Disimpan

Program contoh dosen pada folder ini mendemonstrasikan **3 produk contoh** dengan **5 Array / List 1-Dimensi paralel** berkapasitas tetap **3 elemen** (indeks `[0]`, `[1]`, dan `[2]`):

| No | Indeks | `kode` | `nama` | `merk` | `kategori` | `harga` (Rp) |
|:--:|:--:|:---|:---|:---|:---|---:|
| 1 | `[0]` | `BRG01` | Beras Ramos | Maknyuss | Sembako | 75000 |
| 2 | `[1]` | `BRG02` | Gula Pasir Putih | Gulaku | Sembako | 18000 |
| 3 | `[2]` | `BRG06` | Mie Instan | Indomie | Makanan | 3000 |

### Rincian Struktur & Pembatasan Data
* **5 Array / List Inti Paralel:** `kode`, `nama`, `merk`, `kategori` (teks/string) dan `harga` (bilangan bulat/integer). Data pada indeks yang sama merepresentasikan satu kesatuan entitas barang.
* **Konstanta Kapasitas:** Dikunci sebanyak `3` elemen melalui konstanta `JUMLAH_BARANG` (C++, Java, Kotlin, C#, JS, TS, Python, PHP) atau `jumlahBarang` (Dart sesuai konvensi *Effective Dart*).
* **Template Identitas (*Watermarking*):** Setiap berkas sumber menyediakan 5 variabel/konstanta identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) yang dicetak pada bagian **Header** dan **Footer** terminal.
* **Tujuan Pembatasan & *The Missing Code Method*:**
  * Kapasitas dibatasi 3 produk agar mahasiswa memahami anatomi indeks `0..2` tanpa terdistraksi kode yang terlalu panjang.
  * Atribut pelengkap inventaris (seperti `satuan`, `stok`, dan `ukuran`) **sengaja tidak disertakan** pada contoh dosen agar mahasiswa melatih analisis tipe data dan melengkapinya sendiri saat mengerjakan tugas praktikum.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Berikut ringkasan kewajiban modifikasi yang harus dikerjakan mahasiswa berdasarkan `Soal_Program_Kasir_1b.md`:

| No | Aspek Tugas | Rincian Kewajiban Mahasiswa |
|:--:|:---|:---|
| 1 | **Perbesar Kapasitas Array** | Ubah kapasitas seluruh array/list dari `3` elemen menjadi **7 elemen** (indeks `[0]` s/d `[6]`). |
| 2 | **Tambah 4 Produk Baru** | Isi indeks `[3]`, `[4]`, `[5]`, dan `[6]` dengan 4 barang bebas pilihan sendiri dari **Tabel Inventaris Master (No. 4 s/d No. 20)** pada dokumen soal. |
| 3 | **Lengkapi *Missing Code*** | Deklarasikan dan inisialisasikan array baru berkapasitas 7 elemen dengan akhiran `_NPM` untuk **Stok** (bertipe `int`/numerik, misal `stok_2026001235`) dan **Ukuran** (bertipe `string`, misal `ukuran_2026001235`), serta lengkapi atribut `satuan` sesuai format tampilan soal. |
| 4 | **Uji Tampilan Output** | Tampilkan seluruh 7 barang secara manual per indeks (`[0]` s/d `[6]`). Nilai `Stok` dan `Ukuran` wajib tampil berdampingan dengan `Satuan` (contoh: `Stok : 10 Karung (Ukuran: 5 kg)`). |
| 5 | **Watermarking Biodata** | Isi variabel identitas (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) dengan data asli Anda sehingga tercetak jelas di **Header** (awal eksekusi) dan **Footer** (akhir eksekusi). |
| 6 | **Penamaan File Kumpul** | Simpan hasil modifikasi dengan format `Program_Kasir_1b_[NPM].[ekstensi]` (khusus **Java**, sesuaikan pula nama `public class` agar identik dengan nama berkas). |

### Batasan Ketat Pengerjaan
* **Dilarang menggunakan perulangan (*looping*):** Jangan memakai `for`, `while`, `do-while`, `forEach`, atau `map`. Seluruh pencetakan indeks `[0]` s/d `[6]` harus ditulis manual.
* **Dilarang menggunakan input pengguna interaktif:** Jangan memakai `cin`, `Scanner`, `Console.ReadLine`, `stdin.readLineSync`, `rl.question`, `input()`, atau `fgets(STDIN)`. Semua data di-*hardcode*.
* **Dilarang menggunakan Class / Object OOP:** Dilarang membuat `class Barang` atau membungkus data ke dalam objek.

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Versi 1b adalah fondasi struktur data terindeks sebelum program berkembang menjadi sistem kasir interaktif dan berorientasi objek:

* **Versi 1a (Sebelumnya):** Variabel tunggal sekuensial (`nama1`, `nama2`, `nama3`) tanpa array dan tanpa perulangan.
* **Versi 1b (Saat Ini):** **Array / List 1-Dimensi Paralel** diakses manual per indeks `[0]..[2]` tanpa perulangan.
* **Versi 1b1 (Berikutnya):** Array / List 2-Dimensi Homogen (matriks teks & angka) tanpa perulangan.
* **Versi 1c:** Percabangan (`if` / `switch` / `when` / `match`) untuk pemilihan produk lewat Kode SKU, keranjang belanja, diskon, dan penggunaan tipe data desimal (`double`/`float`).
* **Versi 1d (`1d10`–`1d30`):** Perulangan (`for`, `while`, `do-while`) untuk otomatisasi etalase, validasi input/pembayaran, dan transaksi kasir multi-pelanggan.
* **Versi 2a & 2b:** Modularisasi Prosedur/Fungsi (`2a`) serta Persistensi Data Berkas / File I/O (`2b`).
* **Versi 3a & 3b:** **Pemrograman Berorientasi Objek (PBO) Murni** (`3a`: membungkus data paralel menjadi atribut di dalam Class `Barang` dan `Kasir`) serta pola Repository/DAO (`3b`).
* **Versi 4a:** Antarmuka Grafis (GUI) berbasis arsitektur **MVC (Model-View-Controller)**.

---

## 5. Daftar Berkas & Panduan Eksekusi (*How to Run*)

Seluruh 9 implementasi bahasa berada di direktori ini dan menggunakan studi kasus serta data produk yang identik:

| Bahasa | Berkas Sumber | Pustaka / Modul yang Dipakai | Target UI Industri | Perintah Kompilasi & Eksekusi Terminal |
|:---|:---|:---|:---|:---|
| **C++** (C++17) | `Program_Kasir_1b.cpp` | `#include <iostream>`, `#include <string>` | Qt Framework | `g++ -std=c++17 Program_Kasir_1b.cpp -o Program_Kasir_1b && ./Program_Kasir_1b` *(Windows PowerShell: `g++ -std=c++17 Program_Kasir_1b.cpp -o Program_Kasir_1b.exe; .\Program_Kasir_1b.exe`)* |
| **Java** (OpenJDK 21) | `Program_Kasir_1b.java` | Bawaan `java.lang.*` (tanpa `import`) | JavaFX | `javac Program_Kasir_1b.java && java Program_Kasir_1b` |
| **Kotlin** (JVM 2.1.0) | `Program_Kasir_1b.kt` | Bawaan `kotlin.*` (tanpa `import`) | Jetpack Compose | `kotlinc Program_Kasir_1b.kt -include-runtime -d Program_Kasir_1b.jar && java -jar Program_Kasir_1b.jar` |
| **C#** (C# 5 / .NET Framework 4.8) | `Program_Kasir_1b.cs` | `using System;` | WPF / .NET MAUI / Blazor | `csc Program_Kasir_1b.cs && .\Program_Kasir_1b.exe` *(Mono Linux/macOS: `mcs Program_Kasir_1b.cs && mono Program_Kasir_1b.exe`)* |
| **Dart** (SDK 3.13) | `Program_Kasir_1b.dart` | `import 'dart:io';` (`stderr`, `exit`) | Flutter | `dart run Program_Kasir_1b.dart` |
| **TypeScript** (Node.js + `tsx` v4) | `Program_Kasir_1b.ts` | Bawaan Node.js (tanpa `import`) | React / React Native / Electron | `npx tsx Program_Kasir_1b.ts` |
| **JavaScript** (Node.js v24) | `Program_Kasir_1b.js` | Bawaan Node.js (tanpa `require`/`import`) | React / React Native / Electron | `node Program_Kasir_1b.js` *(Cek sintaks: `node --check Program_Kasir_1b.js`)* |
| **Python** (Python 3.12) | `Program_Kasir_1b.py` | Bawaan Python (tanpa `import`) | CustomTkinter / PyQt / Flet | `python Program_Kasir_1b.py` *(Linux/macOS: `python3 Program_Kasir_1b.py`)* |
| **PHP** (PHP 8.4 CLI) | `Program_Kasir_1b.php` | Bawaan PHP CLI (tanpa `import`/`require`) | Laravel / MVC Native | `php Program_Kasir_1b.php` |

> **Catatan Lingkungan Eksekusi:**
> * Pada **C#**, kode sengaja ditulis kompatibel dengan **C# 5 (`csc.exe` .NET Framework 4.8)** memakai `string.Format("...{0}...", arg)` (belum memakai *string interpolation* `$"..."` yang baru hadir di C# 6).
> * Pada **TypeScript** dan **JavaScript**, eksekusi dibungkus dalam `async function main()` dan `main().catch(...)` dengan `console.error(...)` serta `process.exitCode = 1` jika terjadi error fatal (tanpa mengimpor `node:readline` karena Versi 1b masih non-interaktif).

---

## 6. Poin Penting Transisi PBO & Komparasi Sintaks 9 Bahasa

### A. Transisi Istilah Menuju Pemrograman Berorientasi Objek (PBO)
1. **Variabel Array Paralel vs Atribut (*Field/Property*):**  
   Di Versi 1b, `kode`, `nama`, `merk`, `kategori`, dan `harga` masih berupa **variabel array lokal** yang berdiri sendiri di dalam `main()`. Hubungan antar-data hanya dijaga secara manual oleh nomor indeks yang sama (jika `nama[1]` dan `harga[2]` tertukar, program tidak sadar). Nanti pada **Versi 3a (PBO)**, seluruh sifat barang disatukan menjadi **Atribut/Field/Property** di dalam satu cetakan `class Barang`.
2. **Fungsi Prosedural vs *Method*:**  
   Pada C++ (`int main()`), Kotlin (`fun main()`), Dart (`void main()`), Python (`def main():`), PHP (`function main()`), JavaScript (`async function main()`), dan TypeScript (`async function main(): Promise<void>`), titik masuk masih berupa **fungsi prosedural** di luar class. Nanti saat masuk ke PBO, fungsi yang menempel di dalam class dan mengakses data objek disebut **Method**.
3. **Wadah `class` Struktural vs Paradigma PBO Murni:**  
   Pada **Java** (`public class Program_Kasir_1b`) dan **C#** (`class Program_Kasir_1b`), aturan sintaks compiler (`javac` dan `csc`) memaksa `main`/`Main` berada di dalam sebuah `class` sejak baris pertama. Meski memakai kata kunci `class`, **paradigma Versi 1b tetap prosedural murni** karena kita belum membuat rancangan objek data ataupun instansiasi objek produk.

### B. Tabel Perbandingan Sintaks 9 Bahasa (Fitur Perdana Versi 1b)

| Fitur / Aspek Sintaks | C++ | Java | Kotlin | C# (C# 5) | Dart | TypeScript | JavaScript | Python | PHP |
|:---|:---|:---|:---|:---|:---|:---|:---|:---|:---|
| **Pustaka / Impor** | `#include <iostream>`<br>`#include <string>` | Otomatis `java.lang.*` | Otomatis `kotlin.*` | `using System;` | `import 'dart:io';` | Bawaan Node.js (tanpa `import`) | Bawaan Node.js (tanpa `require`/`import`) | Tidak perlu `import` | Tidak perlu `import` |
| **Entry Point** | `int main()` | `public static void main(String[] args)` | `fun main()` | `static void Main()` | `void main()` | `async function main(): Promise<void>` + `main().catch(...)` | `async function main()` + `main().catch(...)` | `def main():` + `if __name__ == "__main__":` | `function main()` + `main();` |
| **Konstanta Kapasitas** | `const int JUMLAH_BARANG = 3;` | `final int JUMLAH_BARANG = 3;` | `val JUMLAH_BARANG = 3` | `const int JUMLAH_BARANG = 3;` | `const int jumlahBarang = 3;` | `const JUMLAH_BARANG: number = 3;` | `const JUMLAH_BARANG = 3;` | `JUMLAH_BARANG = 3` | `const JUMLAH_BARANG = 3;` |
| **Deklarasi Array / List Teks** | `string kode[JUMLAH_BARANG];` | `String[] kode = new String[JUMLAH_BARANG];` | `val kode = Array(JUMLAH_BARANG) { "" }` | `string[] kode = new string[JUMLAH_BARANG];` | `final List<String> kode = List<String>.filled(jumlahBarang, '');` | `const kode: string[] = new Array<string>(JUMLAH_BARANG).fill("");` | `const kode = new Array(JUMLAH_BARANG).fill("");` | `kode = [""] * JUMLAH_BARANG` | `$kode = array_fill(0, JUMLAH_BARANG, "");` |
| **Deklarasi Array / List Angka** | `int harga[JUMLAH_BARANG];` | `int[] harga = new int[JUMLAH_BARANG];` | `val harga = IntArray(JUMLAH_BARANG)` | `int[] harga = new int[JUMLAH_BARANG];` | `final List<int> harga = List<int>.filled(jumlahBarang, 0);` | `const harga: number[] = new Array<number>(JUMLAH_BARANG).fill(0);` | `const harga = new Array(JUMLAH_BARANG).fill(0);` | `harga = [0] * JUMLAH_BARANG` | `$harga = array_fill(0, JUMLAH_BARANG, 0);` |
| **Akses Elemen Indeks ke-0** | `kode[0] = "BRG01";` | `kode[0] = "BRG01";` | `kode[0] = "BRG01"` | `kode[0] = "BRG01";` | `kode[0] = 'BRG01';` | `kode[0] = "BRG01";` | `kode[0] = "BRG01";` | `kode[0] = "BRG01"` | `$kode[0] = "BRG01";` |
| **Cetak Output + Sisip Elemen** | `cout << kode[0] << "\n";` | `System.out.println(kode[0]);` | `println("${kode[0]}")` | `Console.WriteLine(string.Format("{0}", kode[0]));` | `print('${kode[0]}');` | ``console.log(`${kode[0]}`);`` | ``console.log(`${kode[0]}`);`` | `print(f"{kode[0]}")` | `echo "{$kode[0]}\n";` |
| **Jika Indeks Lewat Batas (`[3]`)** | *Undefined Behavior* (tanpa cek otomatis) | `ArrayIndexOutOfBoundsException` | `ArrayIndexOutOfBoundsException` | `IndexOutOfRangeException` | `RangeError` (ditangkap `catch` -> `exit(1)`) | Mengembalikan `undefined` (tanpa crash) | Mengembalikan `undefined` (tanpa crash) | `IndexError` | `Warning: Undefined array key 3` (`null`) |

### C. Panduan Praktis Penggunaan Fitur Baru pada Versi 1b
1. **Selalu Pre-alokasi Slot Sebelum Mengisi Indeks:**  
   Pada bahasa berstruktur dinamis seperti Python (`[""] * JUMLAH_BARANG`), JS/TS (`new Array(JUMLAH_BARANG).fill("")`), Dart (`List<String>.filled(jumlahBarang, '')`), maupun PHP (`array_fill(0, JUMLAH_BARANG, "")`), slot indeks `0..2` harus disiapkan terlebih dahulu agar pengisian langsung seperti `kode[0] = "BRG01"` valid dan tidak memicu galat *out of range* atau *sparse array*.
2. **Waspadai Interpolasi Ekspresi Indeks di String:**  
   Pada Kotlin, Dart, JS/TS, dan PHP, menyisipkan elemen array ke dalam string membutuhkan kurung kurawal: `${kode[0]}` (Kotlin/Dart/JS/TS) atau `{$kode[0]}` (PHP). Tanpa kurung kurawal pada Kotlin atau Dart, ekspresi `$kode[0]` hanya mencetak referensi objek array diikuti teks literal `"[0]"`.
3. **Perhatikan Kompromi Penamaan Konstanta Identitas:**  
   Konstanta kapasitas memakai konvensi khas masing-masing bahasa (`JUMLAH_BARANG` berformat `UPPER_SNAKE_CASE`, kecuali Dart yang memakai `jumlahBarang` berformat `lowerCamelCase` sesuai *Effective Dart*). Sementara itu, 5 identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) diseragamkan memakai `camelCase` di seluruh 9 bahasa agar konsisten.
