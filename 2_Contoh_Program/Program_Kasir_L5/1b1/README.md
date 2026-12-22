# 🛒 Program Kasir Warung Makmur Jaya - Versi 1b1

> **Fokus Utama:** Pengenalan Struktur Data Array / List 2-Dimensi Homogen (Matriks Teks & Matriks Angka) Secara Modular dan Sekuensial (Tanpa Perulangan & Tanpa Class OOP)

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 📌 1. Identitas & Fokus Utama Versi 1b1

Selamat datang di modul contoh program **Versi 1b1**!

Pada **Versi 1b** sebelumnya, data setiap barang disimpan dalam beberapa *Parallel Arrays* (Array 1-Dimensi yang terpisah per atribut seperti `nama[]`, `merk[]`, `kategori[]`, `harga[]`, dan `satuan[]`). Semakin banyak atribut yang dimiliki sebuah produk, semakin banyak pula baris deklarasi array terpisah yang harus dibuat dan dijaga kesinkronan indeksnya.

Pada **Versi 1b1** ini, kita melangkah satu tingkat lebih terstruktur dengan memperkenalkan **Array 2-Dimensi (Matriks / Tabel Baris-dan-Kolom)**:
- Data disusun dalam koordinat dua dimensi **`[baris][kolom]`** (atau **`[baris, kolom]`** pada *Rectangular Array* C#).
- **Baris (`row`)** merepresentasikan indeks entitas barang (`0`, `1`, `2`), sedangkan **Kolom (`column`)** merepresentasikan atribut barang.
- Karena array pada bahasa bertipe statis (*statically typed*) seperti C++, Java, C#, Kotlin, Dart, dan TypeScript bersifat **homogen** (satu wadah array hanya boleh menampung satu tipe data yang sama), data teks dan data angka dipisahkan menjadi **dua buah matriks berbeda**:
  1. **Matriks Teks (`barangString` / `barang_string` / `$barangString`)** untuk seluruh atribut bertipe teks (`String` / `string` / `str`).
  2. **Matriks Angka (`barangInt` / `barang_int` / `$barangInt`)** untuk seluruh atribut bertipe bilangan bulat (`int` / `number`).
- Fungsi tampilan dipecah secara modular menjadi tiga prosedur pembantu: `cetakHeaderIdentitas`, `cetakBarisBarang`, dan `cetakFooterIdentitas` (mengikuti gaya penamaan masing-masing bahasa).

### 🎯 Batasan Ketat Pedagogi di Versi Ini
- **Belum Menggunakan Perulangan (*Looping*):** Tidak memakai `for`, `while`, maupun `do-while` (termasuk *list comprehension*). Pemanggilan `cetakBarisBarang` tetap dilakukan secara manual untuk baris indeks `0`, `1`, dan `2` agar mahasiswa benar-benar memahami mekanisme akses koordinat `[baris][kolom]`.
- **Belum Menggunakan Input Pengguna:** Data barang di-*hardcode* langsung ke dalam elemen matriks (belum memakai `cin`, `Scanner`, `input()`, atau `readline` interaktif).
- **Belum Menggunakan Class / Object (PBO Murni):** Seluruh kode masih berparadigma prosedural/modular. Pemisahan matriks teks dan angka pada versi ini justru menjadi pijakan penting untuk memahami *mengapa* pemrograman berorientasi objek dibutuhkan kelak.

---

## 📦 2. Karakteristik Data yang Disimpan

Pada contoh program baseline dosen untuk **Versi 1b1** di seluruh 9 bahasa:

1. **Kapasitas Matriks Dibatasi 3 Barang (Indeks `[0]`, `[1]`, `[2]`):**
   - Konstanta dimensi diinisialisasi sebagai `JUMLAH_BARANG = 3`, `KOLOM_TEKS = 3`, dan `KOLOM_ANGKA = 1` (atau `JumlahBarang`, `KolomTeks`, `KolomAngka` di C#; `jumlahBarang`, `kolomTeks`, `kolomAngka` di Dart).
2. **Struktur Kolom Matriks Teks (`3 × 3`) & Matriks Angka (`3 × 1`):**
   - **Matriks Teks** menyimpan 3 kolom:
     - Kolom `[0]`: **Nama Barang**
     - Kolom `[1]`: **Merk**
     - Kolom `[2]`: **Kategori**
   - **Matriks Angka** menyimpan 1 kolom:
     - Kolom `[0]`: **Harga Satuan (Rp)**
3. **Isi Data Contoh Baseline (3 Produk):**

   | Indeks Baris | `[0]` Nama Barang | `[1]` Merk | `[2]` Kategori | `[0]` Harga (Matriks Angka) |
   | :---: | :--- | :--- | :--- | :---: |
   | **`0`** | Beras Ramos | Maknyuss | Sembako | `75000` |
   | **`1`** | Gula Pasir Putih | Gulaku | Sembako | `18000` |
   | **`2`** | Mie Goreng Spesial | Indomie | Makanan | `3000` |

4. **Atribut yang Sengaja Dihilangkan (*The Missing Code Method*):**
   - Atribut **`satuan`**, **`ukuran`**, dan **`stok`** sengaja belum disertakan pada contoh program baseline agar mahasiswa berlatih menganalisis tipe data matriks yang tepat dan memperluas dimensi kolom sendiri.
5. **Template Variabel Identitas:**
   - Disediakan 5 variabel template identitas di dalam `main`: `namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, dan `versiProgram`, yang otomatis dicetak pada Header dan Footer terminal.

---

## 🛠️ 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Rincian lengkap tugas praktikum tercantum pada berkas `Soal_Program_Kasir_1b1.md` / `Soal_Program_Kasir_1b1.txt`. Berikut ringkasan poin modifikasi yang wajib dikerjakan oleh mahasiswa dari program contoh ini:

1. **Perbesar Kapasitas Baris Matriks Menjadi 7 Barang:**
   - Ubah konstanta jumlah baris dari `3` menjadi **`7`** (indeks `[0]` s/d `[6]`).
   - Tambahkan **4 data barang baru** secara bebas dari **Tabel Inventaris Master (No. 4 s/d No. 20)** pada dokumen soal untuk mengisi baris indeks `[3]` hingga `[6]`.
2. **Perluas Kolom Matriks (*The Missing Code Method*):**
   - Lengkapi atribut yang sengaja dihilangkan dengan memperluas konstanta dan alokasi kolom matriks:
     - **Matriks Teks:** Perluas agar menampung **Satuan** dan **Ukuran** (selain Nama, Merk, Kategori).
     - **Matriks Angka:** Perluas agar menampung **Stok** (selain Harga).
3. **Cetak Semua 7 Barang Secara Manual & Uji Tampilan Terarah:**
   - Panggil prosedur cetak baris untuk seluruh indeks `0` s/d `6` secara manual (tanpa perulangan).
   - Tampilkan nilai **Stok**, **Satuan**, dan **Ukuran** secara berdampingan pada keluaran terminal (contoh format: `Stok     : 10 Karung (Ukuran: 5 kg)`).
4. **Isi Biodata Mahasiswa pada Template Identitas (Header & Footer):**
   - Ganti nilai placeholder pada variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` sesuai data diri masing-masing agar tercetak di bagian Header (awal program) dan Footer (akhir program).
5. **Terapkan Penamaan Unik (`_NPM`) & Penamaan Berkas Resmi:**
   - Jika mendeklarasikan variabel pembantu tambahan, sertakan akhiran `_NPM` masing-masing.
   - Simpan berkas hasil modifikasi dengan format nama `Program_Kasir_1b1_[NPM].[ekstensi]` (contoh: `Program_Kasir_1b1_22081010099.cpp`).
6. **Patuhi Batasan Ketat Versi 1b1:**
   - 🚫 **Dilarang** menggunakan perulangan (`for`, `while`, `do-while`, atau *comprehension*).
   - 🚫 **Dilarang** menggunakan input interaktif pengguna (`cin`, `Scanner`, `input()`, dll.).
   - 🚫 **Dilarang** menggunakan Class / Object (PBO murni).

---

## 🗺️ 4. Konteks Roadmap & Gambaran Fitur Masa Depan

| Versi | Status | Fokus Fitur & Paradigma |
| :--- | :---: | :--- |
| **Versi 1a** | ✅ *Selesai* | Variabel primitif tunggal sekuensial (tanpa array, tanpa loop). |
| **Versi 1b** | ✅ *Selesai* | *Parallel Arrays* 1-Dimensi terpisah per atribut (tanpa loop). |
| **Versi 1b1** | 📍 **Saat Ini** | **Array 2-Dimensi Homogen (Matriks Teks & Angka)** dengan prosedur cetak modular, tanpa loop & tanpa Class OOP. |
| **Versi 1c** | ⏳ *Berikutnya* | **Percabangan (`if` / `switch`)**, pemilihan produk via kode SKU, keranjang belanja, diskon, dan evolusi tipe data ke `double`. |
| **Versi 1d** | ⏳ *Mendatang* | **Perulangan (`for` / `while` / `do-while`)**, cetak struk belanja otomatis, validasi pembayaran, dan transaksi multi-pelanggan. |
| **Versi 2a** | ⏳ *Mendatang* | **Modularisasi Subprogram**, pemecahan logika bisnis ke prosedur dan fungsi dengan parameter dan *return value*. |
| **Versi 2b** | ⏳ *Mendatang* | **Operasi Berkas (File I/O)**, membaca katalog master dan menyimpan log transaksi secara persisten. |
| **Versi 3a - 3b** | ⏳ *Mendatang* | **PBO Murni & Persistensi OOP**, menyatukan data ke dalam `class Barang` / `class Kasir` serta pola *Repository / DAO*. |
| **Versi 4a** | ⏳ *Mendatang* | **Antarmuka Grafis (GUI)** berbasis arsitektur **MVC** pada framework resmi tiap bahasa. |

### Fitur yang Sengaja BELUM Ada di Versi 1b1
- Pencarian barang dengan kode SKU, pilihan menu kasir, dan perhitungan total/diskon (baru hadir mulai **Versi 1c**).
- Otomatisasi iterasi seluruh isi matriks memakai `for`/`while` (baru hadir di **Versi 1d**).
- Penggabungan atribut teks dan angka ke dalam satu objek `Barang` yang utuh (baru hadir di **Versi 3a**).

---

## 📂 5. Daftar Berkas & Panduan Eksekusi (*How to Run*)

Seluruh 9 berkas kode sumber di folder ini mengimplementasikan studi kasus, data 3 barang, prosedur modular, dan struktur keluaran yang seragam (*Apple-to-Apple*):

| Bahasa | Nama Berkas | Target Framework UI (Versi GUI) | Perintah Kompilasi & Eksekusi Terminal |
| :--- | :--- | :--- | :--- |
| **C++** *(Baseline)* | `Program_Kasir_1b1.cpp` | **Qt Framework** | `g++ Program_Kasir_1b1.cpp -o Program_Kasir_1b1.exe` lalu `.\Program_Kasir_1b1.exe` |
| **Java** *(OpenJDK 21)* | `Program_Kasir_1b1.java` | **JavaFX** | `javac Program_Kasir_1b1.java` lalu `java Program_Kasir_1b1` |
| **Kotlin** *(kotlinc 2.1.0)* | `Program_Kasir_1b1.kt` | **Jetpack Compose** | `kotlinc Program_Kasir_1b1.kt -include-runtime -d Program_Kasir_1b1.jar` lalu `java -jar Program_Kasir_1b1.jar` |
| **C#** *(C# 5 / .NET 4.8)* | `Program_Kasir_1b1.cs` | **WPF / .NET MAUI / Blazor** | `csc Program_Kasir_1b1.cs` lalu `.\Program_Kasir_1b1.exe` |
| **Dart** | `Program_Kasir_1b1.dart` | **Flutter** | `dart run Program_Kasir_1b1.dart` |
| **TypeScript** | `Program_Kasir_1b1.ts` | **React / React Native / Electron** | `npx tsx Program_Kasir_1b1.ts` |
| **JavaScript** *(Node.js)* | `Program_Kasir_1b1.js` | **React / React Native / Electron** | `node Program_Kasir_1b1.js` |
| **Python** *(3.12)* | `Program_Kasir_1b1.py` | **CustomTkinter / PyQt / Flet** | `python Program_Kasir_1b1.py` |
| **PHP** *(8.4 CLI)* | `Program_Kasir_1b1.php` | **Laravel / MVC Native** | `php Program_Kasir_1b1.php` |

**Berkas Pendukung Soal di Folder Ini:**
- `Soal_Program_Kasir_1b1.md` — Dokumen spesifikasi tugas mahasiswa (format Markdown).
- `Soal_Program_Kasir_1b1.txt` — Salinan dokumen spesifikasi tugas mahasiswa (format Plain Text).

---

## 🔍 6. Perbandingan Sintaks & Panduan Praktis Lintas 9 Bahasa

Tabel berikut merangkum pustaka, direktif, deklarasi matriks 2-Dimensi, parameter prosedur, dan sintaks I/O aktual yang digunakan pada ke-9 berkas kode sumber **Versi 1b1**:

| Bahasa | Pustaka / Direktif Awal | Konstanta Dimensi & Gaya Nama | Deklarasi Matriks 2D (Teks & Angka) | Akses Elemen & Parameter Matriks | Output & Pemformatan Teks | Entry Point & Penanganan Error |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `#include <iostream>`, `#include <string>`, `using namespace std;` | `const int JUMLAH_BARANG = 3;` (`UPPER_SNAKE_CASE`) | `string barangString[JUMLAH_BARANG][KOLOM_TEKS];`<br>`int barangInt[JUMLAH_BARANG][KOLOM_ANGKA];` | `barangString[i][j]`<br>Param: `const string barangString[][KOLOM_TEKS]` | `cout << ... << endl;` | `int main()` mengembalikan `return 0;` |
| **Java** | `java.lang` otomatis (tanpa `import`), pembungkus `public class Program_Kasir_1b1` | `private static final int JUMLAH_BARANG = 3;` (`UPPER_SNAKE_CASE`) | `String[][] barangString = new String[JUMLAH_BARANG][KOLOM_TEKS];`<br>`int[][] barangInt = new int[JUMLAH_BARANG][KOLOM_ANGKA];` | `barangString[i][j]`<br>Param: `String[][] barangString` | `System.out.println("..." + var);` | `public static void main(String[] args)` |
| **Kotlin** | Tanpa `import` eksternal; fungsi *top-level* di luar class | `const val JUMLAH_BARANG = 3` (`UPPER_SNAKE_CASE`) | `Array(JUMLAH_BARANG) { Array(KOLOM_TEKS) { "" } }`<br>`Array(JUMLAH_BARANG) { IntArray(KOLOM_ANGKA) }` | `barangString[i][j]`<br>Param: `Array<Array<String>>` & `Array<IntArray>` | `println("... ${arr[i][j]}")` | `fun main()` |
| **C#** *(C# 5)* | `using System;`, pembungkus `class Program_Kasir_1b1` | `private const int JumlahBarang = 3;` (`PascalCase`) | `string[,] barangString = new string[JumlahBarang, KolomTeks];`<br>`int[,] barangInt = new int[JumlahBarang, KolomAngka];` | `barangString[i, j]` *(koma!)*<br>Param: `string[,] barangString` | `Console.WriteLine(string.Format("{0}...", arg));` | `static void Main()` |
| **Dart** | `import 'dart:io';` (untuk `stderr` & `exit`) | `const int jumlahBarang = 3;` (`lowerCamelCase`) | `final List<List<String>> barangString = <List<String>>[...];`<br>`final List<List<int>> barangInt = <List<int>>[...];` | `barangString[i][j]`<br>Param: `List<List<String>>` | `print('... ${arr[i][j]}');` | `void main()` dengan `try/catch`, `stderr.writeln(...)`, `exit(1)` |
| **TypeScript** | Bawaan Node.js (tanpa `import`) | `const JUMLAH_BARANG: number = 3;` (`UPPER_SNAKE_CASE`) | `const barangString: string[][] = [...];`<br>`const barangInt: number[][] = [...];` | `barangString[i][j]`<br>Param: `readonly (readonly string[])[]` | ``console.log(`... ${arr[i][j]}`);`` | `async function main(): Promise<void>`, `main().catch(...)`, `console.error(...)`, `process.exitCode = 1` |
| **JavaScript** | `"use strict";` (tanpa `require`/`import`) | `const JUMLAH_BARANG = 3;` (`UPPER_SNAKE_CASE`) | `const barangString = [["", "", ""], ...];`<br>`const barangInt = [[0], ...];` | `barangString[i][j]`<br>Param: `barangString` *(dinamis)* | ``console.log(`... ${arr[i][j]}`);`` | `async function main()`, `main().catch(...)`, `console.error(...)`, `process.exitCode = 1` |
| **Python** | `import sys` (untuk `sys.stderr` & `sys.exit`) | `JUMLAH_BARANG: int = 3` (`UPPER_SNAKE_CASE`, variabel lokal `snake_case`) | `barang_string: list[list[str]] = [["", "", ""], ...]`<br>`barang_int: list[list[int]] = [[0], ...]` | `barang_string[i][j]`<br>Param: `list[list[str]]` | `print(f"... {arr[i][j]}")` | `if __name__ == "__main__":` + `try/except`, `sys.stderr`, `sys.exit(1)` |
| **PHP** | `<?php`, `declare(strict_types=1);` (tanpa tag penutup `?>`) | `const JUMLAH_BARANG = 3;` (`UPPER_SNAKE_CASE`) | `$barangString = [["", "", ""], ...];`<br>`$barangInt = [[0], ...];` | `$barangString[$i][$j]`<br>Param: `array $barangString` | `echo "... {$arr[$i][$j]}\n";` | `try { main(); } catch (Throwable $e)` + `fwrite(STDERR, ...)` + `exit(1)` |

### Panduan Praktis & Catatan Jebakan Umum (*Common Pitfalls*)
1. **Tertukar Koordinat `[kolom][baris]`:** Indeks pertama selalu **baris (produk ke-*n*)** dan indeks kedua selalu **kolom (atribut)**. Tertukar urutan akan membaca produk yang salah atau memicu *Index Out of Bounds / RangeError*.
2. **Notasi Koma pada *Rectangular Array* C# (`[,]`):** C# memakai `string[,]` dan akses `barangString[0, 0]`, bukan `barangString[0][0]`. Selain itu, kode C# pada versi ini sengaja memakai `string.Format()` dan operator `+` (bukan `$"..."`) agar 100% kompatibel dengan compiler `csc.exe` C# 5 (.NET Framework 4.8).
3. **Jebakan *Shared Reference* Saat Inisialisasi Matriks di Python, JS/TS, dan Dart:**
   - Hindari `[["", "", ""]] * 3` (Python), `new Array(3).fill(new Array(3).fill(""))` (JS/TS), atau `List.filled(3, List.filled(3, ''))` (Dart), karena semua baris akan menunjuk ke **satu objek baris yang sama di memori**. Inisialisasikan setiap baris secara terpisah seperti pada contoh program.
4. **Kewajiban Menulis Lebar Kolom di Parameter C++:** Saat mengirim matriks 2D ke prosedur `cetakBarisBarang` di C++, lebar kolom wajib ditulis (`const string barangString[][KOLOM_TEKS]`). Bila konstanta `KOLOM_TEKS` atau `KOLOM_ANGKA` diperluas saat mengerjakan tugas, pastikan deklarasi dan inisialisasi matriks ikut disesuaikan.
5. **Penanganan Error Asinkron di Node.js (JS/TS):** Karena Versi 1b1 masih bersifat non-interaktif, `Program_Kasir_1b1.ts` dan `Program_Kasir_1b1.js` tidak mengimpor `node:readline`, cukup membungkus eksekusi dengan `async function main()` dan `main().catch(...)` untuk mencatat galat ke `stderr` serta menetapkan `process.exitCode = 1`.

---

## 🧠 7. Poin Penting Transisi Menuju PBO

1. **Mengapa Matriks Terpisah Belum Ideal untuk Skala Besar?**
   Pada Versi 1b1, satu entitas barang (misalnya *Beras Ramos*) masih terbelah di dua wadah memori yang berbeda: data teksnya berada di `barangString[0][...]` sedangkan harganya berada di `barangInt[0][0]`. Jika salah satu baris tertukar atau terhapus tidak sinkron, data barang menjadi rusak (*data inconsistency*). Kelak di **Versi 3a (PBO)**, masalah ini diselesaikan dengan membungkus seluruh atribut teks dan angka ke dalam satu cetak biru **`class Barang`**.
2. **Evolusi Terminologi (Prosedural $\rightarrow$ PBO):**
   - **Variabel / Elemen Matriks** (`barangString`, `barangInt`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) $\rightarrow$ berevolusi menjadi **Atribut / Field / Property** milik sebuah Objek.
   - **Prosedur / Fungsi Independen** (`cetakHeaderIdentitas`, `cetakBarisBarang`, `cetakFooterIdentitas`) $\rightarrow$ berevolusi menjadi **Method** (perilaku yang menempel langsung pada `class`).
3. **Pembungkus `class` Struktural vs Paradigma PBO Murni:**
   - Pada **Java** (`public class Program_Kasir_1b1`) dan **C#** (`class Program_Kasir_1b1`), kode wajib dibungkus di dalam `class` karena aturan sintaks compiler. Namun, selama seluruh prosedur masih memakai modifier **`static`** dan belum ada instansiasi objek (`new Barang(...)`), program tersebut **tetap berparadigma prosedural**—sama seperti C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP yang bisa menulis fungsi langsung di level berkas/modul.
