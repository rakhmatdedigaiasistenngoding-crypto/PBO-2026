# Program Kasir Warung Makmur Jaya - Versi 1c11
**Fokus Utama:** Percabangan Kaku (*Strict Case-Sensitive*) Berbasis Kode SKU (`if - else if - else`) di Atas Matriks 2-Dimensi Homogen

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi Ini

Versi **1c11** merupakan kelanjutan langsung dari Versi **1b1** (Array/List 2-Dimensi Homogen). Setelah data inventaris disusun rapi ke dalam dua matriks terpisah (`barangString` untuk teks dan `barangInt` untuk angka), program kini memungkinkan kasir mencari produk berdasarkan **Kode SKU (*Stock Keeping Unit*)** 4 karakter menggunakan struktur percabangan:

```text
if  ->  else if  ->  else
```

### Mengapa Percabangan Ini Bersifat "Kaku" (*Strict Case-Sensitive*)?
Pada versi pengantar percabangan ini, pencocokan string dilakukan secara mentah apa adanya (*strict equality*). Komputer memeriksa deretan karakter berdasarkan nilai biner kode ASCII/UTF-16:
* Huruf kapital `'B'` bernilai desimal **66**.
* Huruf kecil `'b'` bernilai desimal **98**.

Karena `66 != 98`, program membedakan huruf besar dan huruf kecil secara ketat:
* **Simulasi 1 (Gagal — `kodeUjiGagal` = `"b002"`):** Tidak cocok dengan `"B001"`, `"B002"`, maupun `"B003"`, sehingga alur eksekusi jatuh ke blok pengaman `else` dan menampilkan pesan `[GAGAL] Barang TIDAK Ditemukan!`.
* **Simulasi 2 (Berhasil — `kodeUjiBerhasil` = `"B002"`):** Cocok persis pada cabang kedua (`B002`), sehingga rincian produk Gula Pasir dicetak ke terminal.

> **Catatan Template Identitas:** Seluruh contoh program dosen menggunakan konstanta/variabel template identitas standar (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) yang dicetak pada bagian Header dan Footer terminal agar mudah disesuaikan oleh mahasiswa.

---

## 2. Karakteristik Data yang Disimpan

Sesuai penerapan ***The Missing Code Method***, program contoh dosen sengaja hanya menampilkan sebagian data dari 20 item katalog master agar mahasiswa aktif menganalisis struktur data dan melengkapinya:

* **Jumlah Produk Contoh:** Tepat **3 barang master** (`JUMLAH_BARANG = 3` / `jumlahBarang = 3`):
  1. Baris `0`: `B001` — **Beras Maknyuss** (`Maknyuss`, kategori `Sembako`) — `Rp 75000`
  2. Baris `1`: `B002` — **Gula Pasir** (`Gulaku`, kategori `Sembako`) — `Rp 18000`
  3. Baris `2`: `B003` — **Telur Ayam (Kiloan)** (`(Tanpa Merk)`, kategori `Sembako`) — `Rp 28000`
* **Matriks Teks (`barangString`, ukuran `3 x 4`):** Menyimpan 4 kolom string yaitu `Kode` (kolom 0), `Nama` (kolom 1), `Merk` (kolom 2), dan `Kategori` (kolom 3).
* **Matriks Angka (`barangInt`, ukuran `3 x 1`):** Menyimpan 1 kolom bilangan bulat yaitu `Harga` (kolom 0).
* **Atribut yang Sengaja Dihilangkan (*Missing Code*):** Atribut **Satuan** (serta atribut pengembangan **Ukuran** pada matriks teks dan **Stok** pada matriks angka) sengaja tidak disertakan pada contoh program dosen agar dilengkapi oleh mahasiswa.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Rujukan lengkap tugas terdapat pada dokumen soal [Soal_Program_Kasir_1c11.md](Soal_Program_Kasir_1c11.md) (dan versi teks [Soal_Program_Kasir_1c11.txt](Soal_Program_Kasir_1c11.txt)). Ringkasan poin yang wajib dikerjakan mahasiswa adalah:

| No | Aspek Tugas | Rincian Kewajiban Modifikasi Mahasiswa |
| :-: | :--- | :--- |
| **1** | **Perbesar Matriks Data** | Perluas kapasitas matriks `barangString` dan `barangInt` untuk menampung minimal **7 produk** (atau seluruh **20 produk master** dari tabel inventaris Warung Makmur Jaya). |
| **2** | **Lengkapi Atribut (*Missing Code*)** | Tambahkan atribut **Satuan** & **Ukuran** ke dalam matriks teks, serta atribut **Stok** bertipe integer ke dalam matriks angka, lalu tampilkan pada rincian barang. |
| **3** | **Perluas Percabangan Kaku** | Tambahkan cabang `else if` (`elif` di Python, `elseif` di PHP) untuk setiap kode SKU baru (misal `B004` s/d `B007`) secara *strict case-sensitive* tanpa mengubah huruf kapital/kecilnya. |
| **4** | **Uji 2 Skenario Terminal** | Demonstrasikan **Skenario 1 (Gagal)** dengan kode huruf kecil (misal `"b002"`) yang ditolak di blok `else`, dan **Skenario 2 (Berhasil)** dengan kode huruf kapital (misal `"B002"`) yang menampilkan rincian lengkap termasuk Ukuran & Stok. |
| **5** | **Watermarking & Variabel `_NPM`** | Ubah nilai template identitas (`kelasMahasiswa`, `npmMahasiswa`, `namaMahasiswa`) di Header & Footer sesuai biodata asli Anda, serta beri akhiran `_NPM` pada variabel baru/input uji (contoh: `inputUji_2026001235`). |
| **6** | **Batasan Ketat Pengerjaan** | **Dilarang** menggunakan fungsi pengubah huruf besar/kecil (`toupper`/`.toUpperCase()`/`.upper()`/`strtoupper`), **dilarang** menggunakan perulangan (`for`/`while`/`do-while`), dan **dilarang** menggunakan `class`/objek PBO murni. |
| **7** | **Penamaan File Pengumpulan** | Simpan file jawaban mentah tanpa arsip `.zip`/`.rar` dengan format `Program_Kasir_1c11_[NPM].[ekstensi]` (contoh: `Program_Kasir_1c11_2026001235.cpp`). |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Berikut posisi Versi **1c11** dalam peta jalan (*roadmap*) pengembangan Program Kasir Warung Makmur Jaya:

* **Versi 1a:** Variabel dasar tunggal sekuensial *(Selesai)*
* **Versi 1b:** Array/List 1-dimensi paralel *(Selesai)*
* **Versi 1b1:** Array/List 2-dimensi homogen (matriks teks & matriks angka) *(Selesai)*
* **Versi 1c11:** **Percabangan kaku (*Strict Case-Sensitive*) berbasis Kode SKU** *(Versi Saat Ini)*
* **Fitur yang Belum Ada Saat Ini & Rencana Pengembangan:**
  * **Versi 1c12:** Normalisasi huruf otomatis (*Case-Insensitive*) agar input `"b002"` otomatis dikonversi menjadi `"B002"`.
  * **Versi 1c13:** Validasi panjang karakter masukan (*Pre-Condition Validation* tepat 4 digit SKU).
  * **Versi 1c20:** Pemilihan cepat via nomor urut angka (`switch - case - break - default`).
  * **Versi 1c30 & 1c40:** Keranjang belanja multi-item statis, metode pembayaran, biaya admin, dan diskon produk.
  * **Versi 1d (`1d10`–`1d30`):** Perulangan (`for`, `while`, `do-while`) untuk cetak katalog otomatis, validasi uang bayar, dan sesi kasir multi-pelanggan.
  * **Versi 2a & 2b:** Modularisasi subprogram lanjutan serta operasi berkas (*File I/O*).
  * **Versi 3a & 3b:** Penerapan Pemrograman Berorientasi Objek (PBO) murni (Class `Barang`, `Kasir`) serta persistensi DAO/SQLite.
  * **Versi 4a:** Antarmuka Grafis (GUI) berbasis arsitektur **MVC (*Model-View-Controller*)**.

---

## 5. Daftar Berkas, Panduan Eksekusi, & Perbandingan Sintaks 9 Bahasa

### A. Daftar Berkas & Panduan Eksekusi (*How to Run*)

Selain dokumen soal [Soal_Program_Kasir_1c11.md](Soal_Program_Kasir_1c11.md) dan [Soal_Program_Kasir_1c11.txt](Soal_Program_Kasir_1c11.txt), folder ini berisi 9 implementasi kode sumber non-interaktif lintas bahasa yang identik secara logika:

| Bahasa Pemrograman | Versi / Toolchain Acuan | Berkas Sumber | Perintah Kompilasi & Eksekusi Terminal |
| :--- | :--- | :--- | :--- |
| **C++ (Baseline)** | C++17 (`g++`) | [Program_Kasir_1c11.cpp](Program_Kasir_1c11.cpp) | `g++ -std=c++17 Program_Kasir_1c11.cpp -o Program_Kasir_1c11.exe && ./Program_Kasir_1c11.exe` |
| **Java** | OpenJDK 21 LTS (`javac` / `java`) | [Program_Kasir_1c11.java](Program_Kasir_1c11.java) | `javac Program_Kasir_1c11.java && java Program_Kasir_1c11` |
| **Kotlin** | Kotlin JVM 2.1.0 (`kotlinc`) | [Program_Kasir_1c11.kt](Program_Kasir_1c11.kt) | `kotlinc Program_Kasir_1c11.kt -include-runtime -d Program_Kasir_1c11.jar && java -jar Program_Kasir_1c11.jar` |
| **C#** | C# 5 / .NET Framework 4.8 (`csc.exe`) | [Program_Kasir_1c11.cs](Program_Kasir_1c11.cs) | `csc Program_Kasir_1c11.cs && ./Program_Kasir_1c11.exe` |
| **Dart** | Dart 3.13 | [Program_Kasir_1c11.dart](Program_Kasir_1c11.dart) | `dart run Program_Kasir_1c11.dart` |
| **TypeScript** | Node.js + `tsx` v4 | [Program_Kasir_1c11.ts](Program_Kasir_1c11.ts) | `npx tsx Program_Kasir_1c11.ts` |
| **JavaScript** | Node.js v24 (ES Module) | [Program_Kasir_1c11.js](Program_Kasir_1c11.js) | `node Program_Kasir_1c11.js` |
| **Python** | Python 3.12 | [Program_Kasir_1c11.py](Program_Kasir_1c11.py) | `python Program_Kasir_1c11.py` |
| **PHP** | PHP 8.4 CLI | [Program_Kasir_1c11.php](Program_Kasir_1c11.php) | `php Program_Kasir_1c11.php` |

> **Catatan Kompatibilitas Khusus:**
> * **C#:** Kode sengaja ditulis kompatibel dengan compiler **C# 5** (`csc.exe` pada .NET Framework 4.8) memakai `string.Format("{0}", ...)` dan blok `{ ... }` penuh, tanpa string interpolation `$"..."` (C# 6+).
> * **TypeScript & JavaScript:** Karena Versi 1c11 bersifat non-interaktif (simulasi kode uji langsung tanpa input terminal), keduanya berjalan sinkron di dalam `main()` tanpa mengimpor `node:readline`, serta dibungkus `try ... catch` dengan `process.exitCode = 1` agar error fatal tertangani bersih.

---

### B. Tabel Perbandingan Sintaks, Pustaka, & Fitur 9 Bahasa

Tabel berikut membandingkan pustaka, sintaks percabangan, operator kesamaan string (*strict equality*), struktur matriks 2D, format output, hingga mekanisme terminasi error yang benar-benar dipakai pada ke-9 kode sumber di atas:

| Bahasa | Pustaka / Header / Direktif | Pembungkus & Entry Point | Matriks 2D & Akses Elemen | Percabangan & *Strict Equality* String | Output & Format Teks | Terminasi Error & Target UI MVC |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `#include <iostream>`<br>`#include <string>` | Tanpa class;<br>`int main()` | `std::string[3][4]`, `int[3][1]`;<br>`barangString[0][0]` | `if / else if / else`;<br>`kodeInput == barangString[0][0]` | `std::cout << ... << std::endl;` | `return 0` (normal), non-zero di `main()`;<br>**UI:** Qt Framework |
| **Java** | `java.lang` otomatis (tanpa `import`) | Wajib `public class Program_Kasir_1c11`;<br>`public static void main(String[] args)` | `String[][]`, `int[][]`;<br>`barangString[0][0]` | `if / else if / else`;<br>`kodeInput.equals(barangString[0][0])` | `System.out.println(...)` + `+` | `System.exit(1);`;<br>**UI:** JavaFX |
| **Kotlin** | Bawaan stdlib; `kotlin.system.exitProcess` (catatan error) | Tanpa class (top-level);<br>`fun main()` | `Array<Array<String>>`, `Array<IntArray>`;<br>`barangString[0][0]` | `if / else if / else`;<br>`kodeInput == barangString[0][0]` | `println(...)` + `$var` / `${expr}` | `exitProcess(1)`;<br>**UI:** Jetpack Compose |
| **C#** | `using System;` | Wajib `class Program_Kasir_1c11`;<br>`static void Main()` | Array persegi `string[,]`, `int[,]`;<br>`barangString[0, 0]` | `if / else if / else`;<br>`kodeInput == barangString[0, 0]` | `Console.WriteLine(string.Format(...))` | `Environment.Exit(1);`;<br>**UI:** WPF / .NET MAUI / Blazor |
| **Dart** | `import 'dart:io';` | Tanpa class (top-level);<br>`void main()` | `List<List<String>>`, `List<List<int>>`;<br>`barangString[0][0]` | `if / else if / else`;<br>`kodeInput == barangString[0][0]` | `print(...)` + `$var` / `${expr}` | `stderr.writeln(...)` + `exit(1);`;<br>**UI:** Flutter |
| **TypeScript** | Built-in Node.js (tanpa `import` eksternal) | Tanpa class (top-level);<br>`function main(): void` | `string[][]`, `number[][]` (`readonly` di param);<br>`barangString[0][0]` | `if / else if / else`;<br>`kodeInput === barangString[0][0]` | `console.log(...)` + `` `${expr}` `` | `console.error(...)` + `process.exitCode = 1;`;<br>**UI:** React / RN / Electron |
| **JavaScript** | Built-in Node.js (tanpa `import` eksternal) | Tanpa class (top-level);<br>`function main()` | Array bersarang dinamis JS;<br>`barangString[0][0]` | `if / else if / else`;<br>`kodeInput === barangString[0][0]` | `console.log(...)` + `` `${expr}` `` | `console.error(...)` + `process.exitCode = 1;`;<br>**UI:** React / RN / Electron |
| **Python** | `import sys` | Tanpa class (top-level);<br>`def main() -> None:` + `if __name__ == "__main__":` | `list[list[str]]`, `list[list[int]]`;<br>`barang_string[0][0]` | `if / elif / else`;<br>`kode_input == barang_string[0][0]` | `print(f"...")` | `print(..., file=sys.stderr)` + `sys.exit(1)`;<br>**UI:** CustomTkinter / PyQt / Flet |
| **PHP** | `declare(strict_types=1);` | Tanpa class (top-level);<br>`function main(): void` | `array` bersarang 2D;<br>`$barangString[0][0]` | `if / elseif / else`;<br>`$kodeInput === $barangString[0][0]` | `echo "...\n";` + `{$expr}` | `fwrite(STDERR, ...)` + `exit(1);`;<br>**UI:** Laravel / MVC Native |

### C. Panduan Praktis Fitur Baru (Strict String Comparison)
1. **Mengapa Java Wajib `.equals()`?** Di Java, `==` hanya memeriksa kesamaan alamat referensi objek di memori (*reference equality*), sedangkan `.equals()` memeriksa isi karakter demi karakter secara *case-sensitive*.
2. **Mengapa JS, TS, dan PHP Wajib `===`?** Operator `==` di JavaScript/TypeScript dan PHP melakukan konversi tipe implisit (*type coercion* / *type juggling*), misalnya `"001" == "1"` di PHP dapat dievaluasi setara. Operator `===` memaksa kesamaan tipe sekaligus isi karakter secara presisi.
3. **Mengapa Kotlin Tetap Aman dengan `==`?** Compiler `kotlinc` otomatis menerjemahkan `==` menjadi pemanggilan `.equals()` yang aman terhadap `null` (*structural equality*), sedangkan pengecekan alamat memori di Kotlin justru memakai `===`.
4. **Mengapa C# Mengakses Matriks dengan Koma `[0, 0]`?** Berbeda dari array of arrays (`[][]`) pada Java/C++/Dart/JS/TS/Python/PHP, C# mendukung array multidimensi persegi sejati (`string[,]`, `int[,]`) yang diindeks dalam satu pasang kurung siku `barangString[baris, kolom]`.

---

## 6. Poin Penting Transisi PBO

* **Struktur Bahasa vs Paradigma Murni:**
  * Pada **Java** (`public class Program_Kasir_1c11`) dan **C#** (`class Program_Kasir_1c11`), aturan compiler mengharuskan seluruh kode berada di dalam sebuah `class`. Namun pada Versi 1c11 ini, kita **belum menerapkan PBO murni**: seluruh subprogram diberi kata kunci `static` sehingga berfungsi sebagai prosedur/fungsi biasa tanpa membuat objek (`new`).
  * Sebaliknya, pada **C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP**, seluruh subprogram ditulis langsung di level file (*top-level functions*) tanpa pembungkus `class`.
* **Evolusi Terminologi Menuju Versi 3a (PBO Murni):**
  * **Variabel / Matriks $\rightarrow$ Atribut (*Field* / *Property*):** Matriks data terpisah (`barangString`, `barangInt`) serta data identitas kelak akan digabungkan menjadi atribut milik sebuah objek `Barang` dan `Kasir`.
  * **Subprogram / Prosedur / Fungsi $\rightarrow$ *Method*:** Fungsi independen seperti `tampilkanHeader`, `tampilkanKatalog`, `cariBarangDenganKodeKaku`, dan `tampilkanFooter` (atau `TampilkanHeader`, `tampilkan_header` sesuai standar penamaan masing-masing bahasa) kelak akan berpindah menjadi perilaku (*method*) yang melekat pada sebuah Class.
