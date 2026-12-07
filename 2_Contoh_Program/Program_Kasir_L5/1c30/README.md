# Program Kasir Warung Makmur Jaya - Versi 1c30

**Topik Utama:** Keranjang Belanja Multi-Item Statis (`Slot 1` & `Slot 2`), Pencocokan Kode SKU String (`if - else if - else`), dan Perhitungan Subtotal  
**Paradigma:** Pemrograman Prosedural Sekuensial (Tanpa Perulangan & Tanpa Class/OOP)  
**Target Pembaca:** Mahasiswa & Asisten Praktikum Pemrograman Berorientasi Objek (PBO)

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi 1c30

Versi **1c30** menaikkan kemampuan sistem kasir *Warung Makmur Jaya* dari transaksi barang tunggal menjadi **transaksi jamak (*Multi-Item Shopping Cart*)** dalam satu struk belanja.

Fokus konsep pembelajaran yang dipelajari pada versi ini:
1. **Alokasi Slot Statis (*Static Cart Slots*):**  
   Karena materi perulangan (`for`, `while`, `do-while`) baru diperkenalkan pada **Seri 1d**, penampungan lebih dari satu barang dilakukan dengan menyiapkan wadah variabel terpisah secara berurutan untuk **Slot Belanja 1** (`pilihanKode1`, `qty1`, `subtotal1`) dan **Slot Belanja 2** (`pilihanKode2`, `qty2`, `subtotal2`).
2. **Pencocokan Kode SKU Bertipe String (`if - else if - else`):**  
   Pada Versi `1c20`, produk dipilih menggunakan nomor menu integer lewat `switch-case`. Pada Versi `1c30`, pemilihan kembali memakai kode produk teks (`"B001"`, `"B002"`, `"B003"`), sehingga pencocokan dilakukan menggunakan rantai `if - else if - else` (karena C++ acuan dasar tidak mendukung `std::string` di dalam `switch`).
3. **Formula Bisnis Subtotal & Grand Total:**
   - $\text{Subtotal Slot} = \text{Jumlah Beli (qty)} \times \text{Harga Satuan (harga)}$ *(dihitung jika `qty > 0`)*
   - $\text{Total Tagihan} = \text{subtotal1} + \text{subtotal2}$
4. **Penanganan Defensif (*Defensive Fallback*):**  
   Jika kode produk tidak ditemukan pada katalog, cabang `else` otomatis mengisi nama menjadi `"Barang Tidak Ditemukan"`, merk `"-"`, dan harga `0` agar perhitungan tidak rusak.
5. **Pengenalan Standar Penamaan Internasional (*Naming Conventions*):**  
   Setiap berkas kode sumber menyertakan panduan konvensi penamaan resmi ekosistem bahasanya (C++ Core Guidelines, Oracle Java Conventions, Kotlin Coding Conventions, Microsoft .NET Guidelines, Effective Dart, Airbnb/TS Handbook, Airbnb/MDN Style, PEP 8 Python, dan PHP-FIG PSR-1/PSR-12).

> **Mengapa Sengaja Tanpa Perulangan?**  
> Menulis dan menyalin blok percabangan Slot 1 dan Slot 2 secara manual bertujuan memberi pengalaman langsung (*cognitive scaffolding*) mengenai betapa rawannya duplikasi kode (*cross-slot bug*), sehingga mahasiswa memahami urgensi perulangan di **Seri 1d** dan prinsip *DRY (Don't Repeat Yourself)* di **Seri 2a**.

---

## 2. Karakteristik Data yang Disimpan & Alur Transaksi

### A. Struktur Matriks 2-Dimensi Contoh Program Dosen
Program contoh mempertahankan struktur matriks 2D homogen dari Versi `1b1` yang memuat **3 produk contoh**:
- **Matriks Teks** (`barangString` / `barang_string` / `$barangString`): berukuran **3 baris × 4 kolom** berisi `[Kode, Nama, Merk, Kategori]`.
- **Matriks Angka** (`barangInt` / `barang_int` / `$barangInt`): berukuran **3 baris × 1 kolom** berisi `[Harga]`.

| Indeks Baris | Kode `[0]` | Nama Barang `[1]` | Merk `[2]` | Kategori `[3]` | Harga `[0]` (Rp) |
| :---: | :---: | :--- | :--- | :--- | :---: |
| **0** | `B001` | Beras Maknyuss | Maknyuss | Sembako | `75000` |
| **1** | `B002` | Gula Pasir | Gulaku | Sembako | `18000` |
| **2** | `B003` | Telur Ayam (Kiloan) | (Tanpa Merk) | Sembako | `28000` |

> **Catatan *The Missing Code Method*:**  
> Pada ke-9 berkas kode sumber contoh dosen, atribut tambahan seperti **Ukuran**, **Stok**, dan **Satuan** produk sengaja dihilangkan dari matriks, dan keranjang belanja baru menyediakan **2 slot statis** (Slot 1 & Slot 2) agar dilengkapi oleh mahasiswa sesuai dokumen soal.

### B. Skenario Simulasi Transaksi pada Contoh Program
Seluruh 9 bahasa mengeksekusi skenario transaksi identik berikut secara deterministik:
1. **Header & Identitas Template:** Mencetak `Pengembang : Rakhmat Dedi G`, `Kelas : IF-26-PBO`, `NPM : 22081010099`, `Nama : Budi Santoso`, dan `Versi 1c30`.
2. **Etalase Produk:** Menampilkan 3 produk contoh beserta kode, nama, merk, dan harga.
3. **Slot Belanja 1:** Memilih `"B001"` (`Beras Maknyuss`) dengan `qty1 = 2` $\rightarrow$ `subtotal1 = 2 * 75000 = 150000`.
4. **Slot Belanja 2:** Memilih `"B002"` (`Gula Pasir`) dengan `qty2 = 3` $\rightarrow$ `subtotal2 = 3 * 18000 = 54000`.
5. **Grand Total & Struk:** `totalTagihan = 150000 + 54000 = 204000`, dicetak bersama `Kasir : Rakhmat Dedi G` dan ditutup dengan **Footer Verifikasi Tugas & Identitas**.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mengacu pada dokumen soal resmi [`Soal_Program_Kasir_1c30.md`](Soal_Program_Kasir_1c30.md), berikut ringkasan modifikasi yang wajib dikerjakan mahasiswa dari kode contoh dosen:

| No | Komponen Modifikasi | Ketentuan Wajib Pengerjaan Mahasiswa |
| :---: | :--- | :--- |
| **1** | **Perbesar Matriks Inventaris** | Perluas matriks inventaris untuk menampung minimal **7 produk** (atau seluruh 20 produk dari tabel master katalog di soal). |
| **2** | **Lengkapi Atribut yang Hilang** | Tambahkan kolom **Ukuran** (`string`), **Stok** (`int`), serta **Satuan** (`string`) ke struktur data inventaris (*The Missing Code Method*). |
| **3** | **Perluas Keranjang Statis** | Tambahkan **Slot Belanja 3** (serta Slot 4 bila diinstruksikan) dengan variabel kode pilihan (`pilihanKode3`), kuantitas (`qty3`), penampung detail barang, dan `subtotal3`. |
| **4** | **Kalkulasi Subtotal & Total** | Hitung `subtotal3 = qty3 * harga3` lalu akumulasikan `totalTagihan = subtotal1 + subtotal2 + subtotal3`. |
| **5** | **Struk Lengkap & Nama Kasir** | Cetak struk yang memuat Nama Produk, Merk, Ukuran, Qty, Satuan, Harga Satuan, dan Subtotal tiap slot, serta ubah nama kasir (`Kasir : ...`) menjadi **Nama Lengkap Mahasiswa Sendiri**. |
| **6** | **Watermarking Biodata Terminal** | Ganti nilai variabel template identitas (`kelasMahasiswa`, `npmMahasiswa`, `namaMahasiswa`) dengan data diri mahasiswa agar tercetak pada **Header** (awal) dan **Footer** (akhir) terminal. |
| **7** | **Variabel Unik (`_NPM`) & Nama Berkas** | Tambahkan akhiran `_NPM` pada variabel-variabel baru yang dibuat (contoh: `qty3_2026001235`, `subtotal3_2026001235`), lalu simpan berkas dengan format `Program_Kasir_1c30_[NPM].[ekstensi]` tanpa kompresi ZIP/RAR. |
| **8** | **Batasan Teknis Ketat** | **DILARANG** memakai perulangan (`for`, `while`, `do-while`) dan **DILARANG** memakai `class`/objek OOP murni. |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Posisi **Versi 1c30** dalam alur evolusi *Program Kasir Warung Makmur Jaya*:

| Versi | Fokus Materi & Fitur | Status |
| :--- | :--- | :---: |
| **1a** | Variabel dasar tunggal sekuensial | Selesai |
| **1b & 1b1** | Array 1D paralel dan Matriks 2D homogen (teks & angka) | Selesai |
| **1c11 – 1c13** | Percabangan Kode SKU String (`if-else`), normalisasi huruf, validasi panjang | Selesai |
| **1c20** | Pemilihan cepat via Nomor Menu ID integer (`switch-case-break-default`) | Selesai |
| **1c30** | **Keranjang belanja multi-item statis (Slot 1 & 2), perhitungan subtotal & total** | **Versi Saat Ini** |
| **1c40** | Diskon belanja (`if-else`), metode pembayaran & biaya admin (`switch-case`), kembalian | Berikutnya |
| **1d (1d10–1d30)** | Perulangan (`for`, `while`, `do-while`) untuk etalase otomatis, validasi input, dan multi-sesi | Akan Datang |
| **2a & 2b** | Modularisasi subprogram (prosedur/fungsi) dan File I/O (persistensi katalog & log transaksi) | Akan Datang |
| **3a & 3b** | Pemrograman Berorientasi Objek (PBO) murni (`Class Barang`, `Transaksi`, `Kasir`) & Repository Pattern | Akan Datang |
| **4a** | Antarmuka Grafis (GUI) berbasis arsitektur **MVC (Model-View-Controller)** | Akan Datang |

**Fitur yang Sengaja Belum Ada di Versi 1c30:**
- Perulangan otomatis untuk menampilkan katalog maupun menambah item belanja tanpa batas slot (baru hadir di Seri `1d`).
- Perhitungan diskon persentase, metode pembayaran (Tunai/QRIS/Transfer/Debit), dan uang kembalian (baru hadir di Seri `1c40`).
- Pemecahan logika pencocokan slot ke dalam fungsi/prosedur terpisah agar tidak berulang (baru hadir di Seri `2a`).
- Penyimpanan data persisten ke berkas CSV/teks (baru hadir di Seri `2b`) dan pembungkusan entitas ke dalam `Class` PBO (baru hadir di Seri `3a`).

---

## 5. Daftar Berkas, Panduan Eksekusi, & Komparasi Sintaks 9 Bahasa

### A. Daftar Berkas & Panduan Eksekusi (*How to Run*)
Seluruh perintah dijalankan dari direktori tempat berkas kode sumber berada:

| Bahasa | Berkas Kode Sumber | Target Framework UI | Perintah Kompilasi & Eksekusi Aktual |
| :--- | :--- | :--- | :--- |
| **C++** *(Baseline)* | [`Program_Kasir_1c30.cpp`](Program_Kasir_1c30.cpp) | Qt Framework | `g++ Program_Kasir_1c30.cpp -o Program_Kasir_1c30.exe && ./Program_Kasir_1c30.exe` |
| **Java** | [`Program_Kasir_1c30.java`](Program_Kasir_1c30.java) | JavaFX | `javac Program_Kasir_1c30.java && java Program_Kasir_1c30` |
| **Kotlin** | [`Program_Kasir_1c30.kt`](Program_Kasir_1c30.kt) | Jetpack Compose | `kotlinc Program_Kasir_1c30.kt -include-runtime -d Program_Kasir_1c30.jar && java -jar Program_Kasir_1c30.jar` |
| **C#** *(C# 5 / .NET 4.8)* | [`Program_Kasir_1c30.cs`](Program_Kasir_1c30.cs) | WPF / .NET MAUI / Blazor | `csc Program_Kasir_1c30.cs && ./Program_Kasir_1c30.exe` |
| **Dart** | [`Program_Kasir_1c30.dart`](Program_Kasir_1c30.dart) | Flutter | `dart run Program_Kasir_1c30.dart` |
| **TypeScript** | [`Program_Kasir_1c30.ts`](Program_Kasir_1c30.ts) | React / React Native / Electron | `npx tsx Program_Kasir_1c30.ts` |
| **JavaScript** | [`Program_Kasir_1c30.js`](Program_Kasir_1c30.js) | React / React Native / Electron | `node Program_Kasir_1c30.js` |
| **Python** | [`Program_Kasir_1c30.py`](Program_Kasir_1c30.py) | CustomTkinter / PyQt / Flet | `python Program_Kasir_1c30.py` |
| **PHP** | [`Program_Kasir_1c30.php`](Program_Kasir_1c30.php) | Laravel / MVC Native | `php Program_Kasir_1c30.php` |

### B. Tabel Perbandingan Sintaks, Pustaka, & Fitur Antar-9 Bahasa

Tabel berikut merangkum elemen aktual yang dipakai pada ke-9 berkas kode sumber `Program_Kasir_1c30`:

| Bahasa | Pustaka / Modul yang Dipakai | *Entry Point* & Status Pembungkus `class` | Deklarasi Matriks 2D & Akses Elemen | Pencocokan Kode String (`if`) | Output Terminal & Format String | Konvensi Penamaan Variabel Lokal |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `#include <iostream>`, `#include <string>`, `using namespace std;` | `int main()` bebas top-level (tanpa `class`), `return 0;` | `string barangString[3][4]`, `int barangInt[3][1]`; akses `[i][j]` | `if (pilihanKode1 == barangString[0][0])` ... `else if` ... `else` | `cout << ... << endl;` | `camelCase` (`C++ Core Guidelines`) |
| **Java** | Paket implisit `java.lang.*` (`System`, `String`) | Wajib `public class Program_Kasir_1c30` + `public static void main(String[] args)` | `String[][] barangString`, `int[][] barangInt`; akses `[i][j]` | `if (pilihanKode1.equals(barangString[0][0]))` ... `else if` ... `else` | `System.out.println("..." + var);` | `camelCase` (`Oracle Java Conventions`) |
| **Kotlin** | Paket implisit `kotlin.*` & `kotlin.io.*` | `fun main()` bebas top-level (tanpa `class`) | `Array<Array<String>>` via `arrayOf(...)` & `Array<IntArray>` via `intArrayOf(...)`; akses `[i][j]` | `if (pilihanKode1 == barangString[0][0])` ... `else if` ... `else` | `println("... $var ... ${arr[0][0]}")` | `camelCase` (`Kotlin Coding Conventions`) |
| **C#** | `using System;` (`Console`, `string.Format`) | Wajib `class Program_Kasir_1c30` + `static void Main()` (PascalCase) | `string[,] barangString = new string[3, 4]`, `int[,] barangInt = new int[3, 1]`; akses `[i, j]` | `if (pilihanKode1 == barangString[0, 0])` ... `else if` ... `else` | `Console.WriteLine(string.Format("{0}", ...))` & `+` *(kompatibel C# 5)* | `camelCase` (`Microsoft .NET Guidelines`) |
| **Dart** | `import 'dart:io';` (`stderr.writeln`, `exit(1)`) + `dart:core` implisit | `void main()` top-level dengan blok `try { ... } catch (err) { exit(1); }` | `List<List<String>>` & `List<List<int>>`; akses `[i][j]` | `if (pilihanKode1 == barangString[0][0])` ... `else if` ... `else` | `print('... $var ... ${arr[0][0]}')` | `lowerCamelCase` (`Effective Dart`) |
| **TypeScript** | Bawaan Node.js (`console.log`, `process`) | `async function main(): Promise<void>` + `main().catch(...)` (`process.exitCode = 1`) | `const barangString: string[][]`, `const barangInt: number[][]`; akses `[i][j]` | `if (pilihanKode1 === barangString[0][0])` ... `else if` ... `else` | ``console.log(`... ${var} ...`)`` | `camelCase` (`Airbnb / TS Handbook`) |
| **JavaScript** | Bawaan Node.js (`console.log`, `process`) | `async function main()` + `main().catch(...)` (`process.exitCode = 1`) | `const barangString = [...]`, `const barangInt = [...]`; akses `[i][j]` | `if (pilihanKode1 === barangString[0][0])` ... `else if` ... `else` | ``console.log(`... ${var} ...`)`` | `camelCase` (`Airbnb / MDN Style`) |
| **Python** | Built-in (`print`, `list`, `f-string`) tanpa impor eksternal | `def main():` dipanggil lewat `if __name__ == "__main__": main()` | `barang_string = [...]`, `barang_int = [...]`; akses `[i][j]` | `if pilihan_kode_1 == barang_string[0][0]:` ... `elif` ... `else:` | `print(f"... {var} ...")` | `snake_case` (`PEP 8`) |
| **PHP** | Built-in CLI (`echo`, short array `[...]`, diawali `<?php`) | `function main(): void` + pemanggilan `main();` top-level | `$barangString = [...]`, `$barangInt = [...]`; akses `[i][j]` | `if ($pilihanKode1 === $barangString[0][0])` ... `elseif` ... `else` | `echo "... {$var}\n";` & operator titik (`.`) | `$camelCase` (`PHP-FIG PSR-1 / PSR-12`) |

### C. Panduan Praktis & Kesalahan Umum Pemula (*Common Pitfalls*)
Berdasarkan catatan teknis pada ke-9 berkas kode sumber, perhatikan hal-hal berikut saat memodifikasi atau menguji program:
1. **Cross-Slot Bug (Tertukar Variabel Antar Slot):** Saat menyalin logika Slot 1 ke Slot 2 atau Slot 3, lupa mengganti satu variabel (misalnya menulis `subtotal2 = qty2 * harga1;` atau `subtotal3 = qty3 * harga2;`) tidak memicu error kompilator namun menghasilkan total tagihan yang keliru.
2. **Perbandingan String di Java vs Bahasa Lain:** Di Java, `==` membandingkan alamat objek di memori, bukan isi teks; wajib gunakan `.equals()`. Di TypeScript, JavaScript, dan PHP, gunakan `===` (*strict equality*) agar tidak terkena konversi tipe otomatis (*type coercion* / *type juggling*).
3. **Akses Matriks 2D & Kompatibilitas C# 5:** C# memakai array persegi panjang `[,]` sehingga elemen wajib diakses dengan koma `[0, 0]`, bukan `[0][0]`. Selain itu, `csc.exe` (.NET Framework 4.8 / C# 5) tidak mendukung interpolasi string `$"..."` (fitur C# 6+), sehingga wajib memakai `+` atau `string.Format(...)`.
4. **Penanganan Error Fatal di Node.js (JS & TS):** Pada `Program_Kasir_1c30.js` dan `.ts`, `main().catch(...)` memastikan galat tak terduga dicetak ke `stderr` dan `process.exitCode = 1` disetel (padanan `return 1;` di C++).
5. **Sintaks Khas Bahasa Lain:**
   - **C++:** Variabel lokal tanpa inisialisasi (`int harga1;`) berisi nilai sampah memori; selalu beri nilai awal `= 0`.
   - **Kotlin & Dart:** Menyisipkan elemen array di dalam string template wajib memakai kurung kurawal `${barangString[0][0]}`, bukan `$barangString[0][0]`.
   - **Python:** Jangan mencampur Tab dan Spasi (`IndentationError`), dan gunakan `elif` (bukan `else if`).
   - **PHP:** Setiap variabel wajib diawali `$`, dan penggabungan teks wajib memakai titik (`.`), bukan `+`.

---

## 6. Poin Penting Transisi PBO

1. **Struktur Pembungkus `class` vs Paradigma Prosedural Murni:**  
   Pada **Java** (`public class Program_Kasir_1c30`) dan **C#** (`class Program_Kasir_1c30`), kode terpaksa dibungkus `class` karena aturan sintaks wajib kompilator. Namun secara paradigma, seluruh 9 program di Versi `1c30` masih **prosedural murni** (belum ada pembuatan objek/instansiasi *class*)—sejajar dengan fungsi `main` top-level di C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP.
2. **Evolusi Terminologi (Variabel $\rightarrow$ Atribut, Blok Slot $\rightarrow$ Method/Objek):**  
   - Saat ini data slot (`nama1`, `merk1`, `harga1`, `qty1`, `subtotal1`) masih berupa **variabel lokal** yang terpisah-pisah per slot (`nama1`, `nama2`, dst.). Ketika memasuki **Seri 3a (PBO Murni)**, data-data tersebut akan disatukan menjadi **Atribut / Field / Property** di dalam `Class Barang` dan `Class ItemTransaksi`.
   - Fungsi `main()` maupun blok kalkulasi subtotal yang berulang antar-slot nantinya akan dipecah menjadi **Fungsi/Prosedur** pada Seri `2a`, lalu berevolusi menjadi **Method** (perilaku yang menempel pada sebuah `Class`).
3. **Alasan Kembalinya `if - else if` dari `switch` (`1c20` ke `1c30`):**  
   Pemilihan struktur kendali bergantung pada tipe data kunci pencarian. Untuk pilihan nomor bulat (`int`), `switch-case` optimal; namun untuk pencocokan kode SKU bertipe teks (`"B001"`), rantai `if - else if - else` diperlukan agar logika tetap kompatibel dengan C++ acuan dasar.
