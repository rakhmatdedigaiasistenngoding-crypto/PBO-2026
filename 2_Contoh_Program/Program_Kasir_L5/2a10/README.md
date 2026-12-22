# Modul Pembelajaran Praktikum: Program Kasir Warung Makmur Jaya

**Kode Versi:** `Versi 2a10`  
**Topik Utama:** Modularisasi Awal dengan Prosedur Murni (`void` / `Unit` / `-> None` Tanpa Nilai Kembali) & Pengenalan Waktu Transaksi (*Timestamp* ISO-8601)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur / Prosedural Menuju PBO — Dekomposisi Subprogram Tingkat 1  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## DAFTAR ISI MODUL

1. [Identitas & Fokus Utama Versi 2a10](#1-identitas--fokus-utama-versi-2a10)
2. [Karakteristik Data yang Disimpan (*The Missing Code Method*)](#2-karakteristik-data-yang-disimpan-the-missing-code-method)
3. [Pusat Rangkuman Tugas Modifikasi Mahasiswa](#3-pusat-rangkuman-tugas-modifikasi-mahasiswa)
4. [Konteks Roadmap & Gambaran Fitur Masa Depan](#4-konteks-roadmap--gambaran-fitur-masa-depan)
5. [Komparasi Sintaks & Pustaka Lintas 9 Bahasa (Aturan 21.3)](#5-komparasi-sintaks--pustaka-lintas-9-bahasa-aturan-213)
6. [Daftar Berkas & Panduan Eksekusi (*How to Run*)](#6-daftar-berkas--panduan-eksekusi-how-to-run)
7. [Poin Penting Transisi PBO & Standar Penamaan](#7-poin-penting-transisi-pbo--standar-penamaan)

---

## 1. Identitas & Fokus Utama Versi 2a10

Pada seri sebelumnya (`Versi 1a` sampai `Versi 1d30`), seluruh instruksi—mulai dari pencetakan banner toko, garis pembatas, etalase, transaksi multi-sesi, hingga penutup aplikasi—masih ditulis berulang dan menumpuk di dalam fungsi utama (`main`). Memasuki **Versi 2a10**, mahasiswa mulai memecah kode monolitik tersebut ke dalam **subprogram prosedur murni** (*procedure without return value*).

### Konsep Pemrograman yang Dipelajari
1. **Dekomposisi Prosedur Murni (`void` / `Unit` / `-> None`):**
   - Memisahkan blok perintah berulang yang menghasilkan efek samping (*side-effect* berupa cetakan terminal) ke dalam 3 prosedur baseline dosen:
     - `cetakGarisPemisah()` (C#: `CetakGarisPemisah()`, Python: `cetak_garis_pemisah()`) — mencetak tepat 65 karakter `'-'`.
     - `tampilkanHeaderProgram()` (C#: `TampilkanHeaderProgram()`, Python: `tampilkan_header_program()`) — mencetak banner pembuka toko dan watermark identitas awal.
     - `tampilkanFooterProgram()` (C#: `TampilkanFooterProgram()`, Python: `tampilkan_footer_program()`) — mencetak aturan garansi toko 1x24 jam dan watermark identitas penutup.
   - Prosedur pada versi ini **belum menggunakan parameter formal** dan **belum mengembalikan nilai (`return value`)**; logika transaksi inti masih berada di dalam `main()`.
2. **Atribut Waktu Transaksi (*Timestamp* ISO-8601):**
   - Memperkenalkan variabel string `waktuTransaksi` (`waktu_transaksi` di Python) bernilai `"2026-11-09 10:30:00"` yang dicetak pada struk pembelian konsumen sebagai jejak audit kasir (*audit trail*) dan dasar kebijakan garansi/retur 1x24 jam.
3. **Pondasi Seri 1d yang Dipertahankan:**
   - **Array/List Paralel Statis** untuk menyimpan data master produk.
   - **Perulangan Multi-Sesi POS (`do-while`)** (pada Python diemulasikan dengan `while True: ... if lanjut_sesi != 1: break`) agar kasir dapat melayani banyak pelanggan berturut-turut dan mencetak rekapitulasi total pelanggan serta total omset harian.
   - **Kapasitas Keranjang Terbatas (`MAX_KERANJANG = 20`)** dengan reset buffer di awal setiap sesi pelanggan.
   - **Penjagaan Masukan Defensif (*Defensive Input*):** Validasi nomor menu (`1..JUMLAH_BARANG`), validasi kuantitas minimal `1`, pengaman pilihan menu `1/0`, penolakan input non-angka serta kondisi EOF, validasi pembayaran kurang dari total akhir, dan evaluasi diskon 10% untuk belanja kotor $\ge$ Rp 100.000.

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

Sesuai pendekatan **The Missing Code Method**, program contoh dosen sengaja hanya mengimplementasikan sebagian data dan atribut agar mahasiswa berlatih menganalisis tipe data serta melengkapinya secara mandiri.

### 2.1 Komposisi Data Contoh Dosen (4 Produk Acak Non-Sekuensial)
Program contoh memuat **tepat 4 produk** yang dipilih secara acak (gabungan nomor urut ganjil dan genap dari tabel 20 master inventaris Warung Makmur Jaya, disusun tidak berurutan):

| Indeks Array/List | Kode SKU | Nama Produk (`namaBarang`) | Kategori (`kategoriBarang`) | Harga (`hargaBarang`) | Nomor Urut Master |
| :---: | :---: | :--- | :--- | ---: | :---: |
| `0` | `BRG05` | Tepung Terigu Segitiga | Sembako | Rp 13.000 | No. 5 (Ganjil) |
| `1` | `BRG14` | Deterjen Bubuk Bersih | Perlengkapan Rumah | Rp 19.500 | No. 14 (Genap) |
| `2` | `BRG03` | Minyak Goreng Sawit 1L | Sembako | Rp 35.000 | No. 3 (Ganjil) |
| `3` | `BRG20` | Air Mineral Galon 19L | Minuman | Rp 20.000 | No. 20 (Genap) |

### 2.2 Struktur Penyimpanan & Atribut yang Sengaja Dihilangkan
- **4 Array/List Paralel:** Data produk disimpan terpisah per atribut pada indeks yang saling berpasangan (`kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`, atau `kode_barang`, `nama_barang`, `kategori_barang`, `harga_barang` di Python).
- **2 Atribut Sengaja Dihilangkan (*Missing Code*):**
  1. **Stok Gudang** (bertipe bilangan bulat `int`).
  2. **Satuan Ukuran** (bertipe teks `string`).
- **Tujuan Pembatasan:** Membiasakan mahasiswa menyelaraskan panjang seluruh array paralel saat menambah item baru, menentukan tipe data yang tepat untuk atribut yang hilang, serta mengabstraksi logika berulang ke dalam prosedur tersendiri.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Berikut adalah rangkuman terpusat tugas mandiri mahasiswa pada **Versi 2a10** (spesifikasi lengkap dan tabel uji Blackbox tersedia pada dokumen soal `Soal_Program_Kasir_2a10.md`):

| No | Komponen Modifikasi | Ketentuan Wajib Pengerjaan |
| :---: | :--- | :--- |
| 1 | **Perluasan Etalase (10 Barang)** | Tambahkan **6 produk baru** dari tabel 20 inventaris master sehingga total produk di etalase menjadi **tepat 10 barang** dengan urutan acak (tidak boleh urut 1–10). |
| 2 | **Lengkapi 2 Atribut Hilang** | Tambahkan array paralel **Stok Gudang** (`int`) dan **Satuan Ukuran** (`string`) berakhiran `_NPM`, lalu tampilkan berdampingan pada tabel etalase terminal. |
| 3 | **Prosedur Mandiri 1 (Dasar): `cetakHeaderStruk_NPM()`** | Isolasi pencetakan banner nota pembelian, pemanggilan `cetakGarisPemisah()`, info kasir bertugas, serta atribut `waktuTransaksi` ke dalam prosedur khusus yang dipanggil tepat sebelum rincian item struk dicetak. |
| 4 | **Prosedur Mandiri 2 (Menengah): `resetKeranjang_NPM()`** | Bungkus logika pengosongan buffer keranjang (mengembalikan slot array pilihan barang, kuantitas, subtotal ke `0` dan mereset `jumlahItem = 0`) ke prosedur tersendiri sebelum transaksi dimulai. |
| 5 | **Prosedur Mandiri 3 (Mahir): `peringatanStokKritis_NPM()`** | Telusuri seluruh array stok gudang di awal program tepat setelah `tampilkanHeaderProgram()`; cetak peringatan restock apabila ada barang dengan stok $\le 10$ unit. |
| 6 | **Waktu Transaksi (*Timestamp*)** | Pastikan nilai `waktuTransaksi` (format ISO-8601 `"YYYY-MM-DD HH:mm:ss"`) mencerminkan waktu pengerjaan tugas dan tampil jelas di struk via `cetakHeaderStruk_NPM()`. |
| 7 | **Watermarking Identitas** | Isi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan data asli; pastikan tercetak di Header (`tampilkanHeaderProgram`) dan Footer (`tampilkanFooterProgram`) serta pada struk belanja. |
| 8 | **Anti-Kecurangan (`_NPM`) & Nama Berkas** | Seluruh variabel/array/prosedur baru wajib memakai akhiran `_NPM` (contoh: `stokGudang_22081010099`, `cetakHeaderStruk_22081010099()`). Nama berkas dikumpulkan sebagai `Program_Kasir_2a10_<NPM>.<ekstensi>`. |
| 9 | **Batasan Ketat Paradigma** | **Dilarang** memakai `class` domain / OOP murni, **dilarang** membuat fungsi dengan nilai kembali (`return value`), dan **dilarang** memakai File I/O atau DBMS. |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Versi 2a10 merupakan pintu gerbang **Seri 2 (Modularisasi & Persistensi Berkas)**. Beberapa fitur lanjutan sengaja **belum** diterapkan di versi ini dan akan dipelajari bertahap pada versi berikutnya:

- **Versi 2a11:** Prosedur dengan parameter formal masukan (mengirimkan array dan variabel sebagai argumen ke prosedur tanpa bergantung pada ruang lingkup lokal `main`).
- **Versi 2a20:** Fungsi bernilai kembali (*return value*) untuk kalkulasi finansial, diskon, pemformatan angka Rupiah bertitik ribuan, serta pembacaan waktu sistem nyata (*real-time clock*).
- **Versi 2a21 – 2a40:** Fungsi predikat boolean (`isUangKurang()`, `isStokCukup()`), arsitektur *Clean Main Orchestrator*, serta manajemen pengurangan stok dan pembatalan item di RAM.
- **Versi 2b10 – 2b40:** Persistensi berkas (*File I/O*) menggunakan `katalog.csv`, log transaksi permanen (`append` CSV dengan *timestamp*), ekspor struk `.txt`, konfigurasi `config.txt`, dan pembaruan stok permanen.
- **Versi 3a – 3b:** Transisi ke **PBO Murni** (`Class Barang`, `Class Transaksi`, `Class Kasir`) dan pola *Repository / DAO* (termasuk SQLite).
- **Versi 4a:** Antarmuka Grafis (GUI) dengan arsitektur **Model-View-Controller (MVC)**.

---

## 5. Komparasi Sintaks & Pustaka Lintas 9 Bahasa (Aturan 21.3)

Tabel berikut membandingkan pustaka, deklarasi prosedur, manipulasi output tabel, pembacaan input defensif, serta konversi angka yang **benar-benar digunakan** pada kesembilan implementasi `Program_Kasir_2a10`:

### 5.1 Struktur Modul, Konstanta, Prosedur, dan Entry Point

| Bahasa | Pustaka / Modul yang Diimpor | Deklarasi Konstanta Global | Deklarasi Prosedur Murni | Entry Point & Penanganan EOF |
| :--- | :--- | :--- | :--- | :--- |
| **C++** | `<iomanip>`, `<iostream>`, `<limits>`, `<string>` | `const std::string NAMA_TOKO = ...;` | `void cetakGarisPemisah()` | `int main()` / `return 1;` |
| **Java** | `java.util.Scanner` | `private static final String NAMA_TOKO = ...;` | `private static void cetakGarisPemisah()` | `public static void main(String[] args)` / `System.exit(1);` |
| **Kotlin** | `java.util.Scanner`, `kotlin.system.exitProcess` | `const val NAMA_TOKO: String = ...` | `fun cetakGarisPemisah()` (return `Unit` implisit) | `fun main()` / `exitProcess(1)` |
| **C#** *(C# 5)* | `System`, `System.Collections.Generic`, `System.Text` | `private const string NAMA_TOKO = ...;` | `private static void CetakGarisPemisah()` *(PascalCase)* | `static void Main()` / `Environment.Exit(1);` |
| **Dart** | `'dart:io'` | `const String namaToko = ...;` *(lowerCamelCase)* | `void cetakGarisPemisah()` | `void main()` / `exit(1);` |
| **TypeScript** | `* as readline from "node:readline"` | `const NAMA_TOKO: string = ...;` | `function cetakGarisPemisah(): void` | `async function main(): Promise<void>` / `process.exitCode = 1; return;` |
| **JavaScript** | `require("node:readline")` *(mode `"use strict";`)* | `const NAMA_TOKO = ...;` | `function cetakGarisPemisah()` | `async function main()` / `process.exitCode = 1; return;` |
| **Python** | `sys` | `NAMA_TOKO = ...` *(konvensi PEP 8)* | `def cetak_garis_pemisah() -> None:` *(snake_case)* | `def main() -> None:` (`if __name__ == "__main__":`) / `sys.exit(1)` |
| **PHP** | Built-in CLI (`STDIN`, `STDOUT`, `<?php`) | `const NAMA_TOKO = ...;` *(tanpa `$`)* | `function cetakGarisPemisah(): void` | `function main(): void` + `main();` / `exit(1);` |

### 5.2 Output Terformat, Pengulangan Garis, Input Terminal & Validasi Angka

| Bahasa | Cetak Garis `'-'` (65x) | Perataan Kolom Tabel (Kiri / Kanan) | Pembacaan Input & Validasi Angka | Konversi Diskon (`long`/`int`) |
| :--- | :--- | :--- | :--- | :--- |
| **C++** | `std::setfill('-') << std::setw(LEBAR_GARIS) << ""` *(lalu reset `setfill(' ')`)* | `std::left << std::setw(25)` / `std::right << std::setw(7)` | `std::cin >> x` + `cin.clear()` & `cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n')` | `static_cast<long long>(totalKotor * PERSEN_DISKON)` |
| **Java** | `"-".repeat(LEBAR_GARIS)` | `System.out.printf("%-25s%7s%n", ...)` | `Scanner(System.in)` (`hasNext()`, `hasNextInt()`, `hasNextLong()`, `next()` + `nextLine()`) | `(long) (totalKotor * PERSEN_DISKON)` |
| **Kotlin** | `"-".repeat(LEBAR_GARIS)` | `String.format("%-25s%7s", ...)` | `Scanner(System.\`in\`)` (`hasNext()`, `hasNextInt()`, `hasNextLong()`, `next()` + `nextLine()`) | `(totalKotor * PERSEN_DISKON).toLong()` |
| **C#** *(C# 5)* | `new string('-', LEBAR_GARIS)` | `string.Format("{0,-25}{1,7}", ...)` *(tanpa `$"..."`)* | `Console.ReadLine()` $\rightarrow$ `Queue<string>` + `int.TryParse` / `long.TryParse` | `(long)(totalKotor * PERSEN_DISKON)` |
| **Dart** | `'-' * lebarGaris` | `teks.padRight(25)` / `angka.toString().padLeft(6)` | `stdin.readLineSync()` + `int.tryParse(raw.trim())` | `(totalKotor * persenDiskon).toInt()` |
| **TypeScript** | `"-".repeat(LEBAR_GARIS)` | `teks.padEnd(25)` / `String(angka).padStart(6)` | `rl[Symbol.asyncIterator]()` (`await`) + regex `/^[+-]?\d+$/` + `Number.parseInt` & `Number.isSafeInteger` | `Math.trunc(totalKotor * PERSEN_DISKON)` |
| **JavaScript** | `"-".repeat(LEBAR_GARIS)` | `teks.padEnd(25)` / `String(angka).padStart(6)` | `rl[Symbol.asyncIterator]()` (`await`) + regex `/^[+-]?\d+$/` + `Number.parseInt` & `Number.isSafeInteger` | `Math.trunc(totalKotor * PERSEN_DISKON)` |
| **Python** | `"-" * LEBAR_GARIS` | `f"{teks:<25}"` / `f"{angka:>6}"` | `sys.stdin.readline()` + `try: int(baris.strip()) except ValueError:` | `int(total_kotor * PERSEN_DISKON)` |
| **PHP** | `str_repeat("-", LEBAR_GARIS)` | `printf("%-25sRp %6d\n", ...)` | `fgets(STDIN)` + `preg_match('/^[+-]?\d+$/', ...)` + `(int)` | `(int) ($totalKotor * PERSEN_DISKON)` |

### 5.3 Panduan Praktis Penggunaan Fitur Utama di Versi 2a10
1. **Kebersihan Stream & Penanganan EOF:** Seluruh bahasa diuji agar tidak masuk ke *infinite loop* ketika masukan berakhir tiba-tiba (`EOF` saat input dipipa) maupun ketika pengguna mengetikkan huruf pada input numerik.
2. **Kompatibilitas C# 5 (`csc.exe` .NET Framework 4.8):** Kode C# sengaja menghindari *string interpolation* `$"..."` (C# 6) dan deklarasi `out int x` sebaris (C# 7), serta mengonfigurasi `new UTF8Encoding(false)` agar keluaran bebas 3-byte UTF-8 BOM.
3. **Pembersihan Handle Asinkron di Node.js (JS/TS):** Antarmuka `readline` ditutup di dalam blok `finally` maupun `main().catch(...)` agar proses Node.js langsung keluar bersih tanpa handle menggantung.
4. **Kejelasan Array Paralel Imutabel:** Data katalog dosen menggunakan `const` (C++/Dart), `final` (Java), `arrayOf`/`longArrayOf` (Kotlin), `readonly string[]` (TS), dan `Object.freeze([...])` (JS) untuk menjaga integritas katalog selama runtime.

---

## 6. Daftar Berkas & Panduan Eksekusi (*How to Run*)

Pastikan terminal aktif berada di dalam direktori yang memuat ke-9 berkas program berikut, lalu jalankan perintah sesuai bahasa yang digunakan:

| Bahasa | Berkas Source Code | Versi / Target Runtime | Perintah Kompilasi & Eksekusi Terminal |
| :--- | :--- | :--- | :--- |
| **C++** | [`Program_Kasir_2a10.cpp`](Program_Kasir_2a10.cpp) | C++17 Compatible (`g++`) | `g++ -std=c++17 -o Program_Kasir_2a10 Program_Kasir_2a10.cpp && ./Program_Kasir_2a10` *(Windows PowerShell: `.\Program_Kasir_2a10.exe`)* |
| **Java** | [`Program_Kasir_2a10.java`](Program_Kasir_2a10.java) | OpenJDK 21 LTS | `javac Program_Kasir_2a10.java && java Program_Kasir_2a10` |
| **Kotlin** | [`Program_Kasir_2a10.kt`](Program_Kasir_2a10.kt) | `kotlinc-jvm 2.1.0` | `kotlinc Program_Kasir_2a10.kt -include-runtime -d Program_Kasir_2a10.jar && java -jar Program_Kasir_2a10.jar` |
| **C#** | [`Program_Kasir_2a10.cs`](Program_Kasir_2a10.cs) | C# 5 / .NET Framework 4.8 (`csc.exe`) | `csc /nologo Program_Kasir_2a10.cs && .\Program_Kasir_2a10.exe` |
| **Dart** | [`Program_Kasir_2a10.dart`](Program_Kasir_2a10.dart) | Dart SDK 3.13+ | `dart run Program_Kasir_2a10.dart` |
| **TypeScript** | [`Program_Kasir_2a10.ts`](Program_Kasir_2a10.ts) | Node.js v24 + `tsx` v4 | `npx tsx Program_Kasir_2a10.ts` |
| **JavaScript** | [`Program_Kasir_2a10.js`](Program_Kasir_2a10.js) | Node.js v24+ | `node Program_Kasir_2a10.js` |
| **Python** | [`Program_Kasir_2a10.py`](Program_Kasir_2a10.py) | Python 3.12 | `python Program_Kasir_2a10.py` |
| **PHP** | [`Program_Kasir_2a10.php`](Program_Kasir_2a10.php) | PHP 8.4 CLI | `php Program_Kasir_2a10.php` |

---

## 7. Poin Penting Transisi PBO & Standar Penamaan

1. **Variabel vs Atribut (*Field / Property*):**
   - Pada Versi 2a10, `kodeBarang`, `namaBarang`, `kategoriBarang`, dan `hargaBarang` masih berupa **variabel** array paralel yang berdiri sendiri di dalam `main()`.
   - Kelak pada **Versi 3a (PBO Murni)**, variabel-variabel terpisah ini akan disatukan menjadi **atribut** milik sebuah cetakan objek (`class Barang`).
2. **Prosedur / Fungsi vs *Method*:**
   - Subprogram seperti `cetakGarisPemisah()`, `tampilkanHeaderProgram()`, dan tugas mandiri `peringatanStokKritis_NPM()` pada tahap ini disebut **prosedur** (fungsi tanpa nilai kembali).
   - Pada Versi 3a, logika seperti pemeriksaan `stok <= 10` tidak lagi menelusuri array paralel secara prosedural, melainkan berubah menjadi **method** perilaku objek, misalnya `barang.isStokKritis()`.
3. **Struktur Sintaks Bahasa vs Paradigma Murni (Java & C#):**
   - Di Java (`public class Program_Kasir_2a10`) dan C# (`class Program_Kasir_2a10`), compiler **mewajibkan** seluruh fungsi dan variabel dibungkus dalam sebuah `class` dengan penanda `static`.
   - Meskipun terdapat kata kunci `class`, **paradigma Versi 2a10 tetap terstruktur/prosedural**, bukan PBO/OOP, karena belum ada pemodelan entitas domain maupun instansiasi objek (`new`). Sebaliknya, C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP dapat langsung menulis prosedur top-level di luar class.
4. **Standar Penamaan Internasional (Aturan 4.3 & Kompromi Aturan 12):**
   - **C++, Java, Kotlin, JS, TS, PHP:** `camelCase` untuk prosedur & variabel lokal (`tampilkanHeaderProgram`, `totalKotor`), serta `UPPER_SNAKE_CASE` untuk konstanta konfigurasi (`NAMA_TOKO`, `MAX_KERANJANG`).
   - **C# (.NET Guidelines):** `PascalCase` untuk nama class dan method/prosedur (`CetakGarisPemisah`, `Main`), `camelCase` untuk variabel lokal.
   - **Dart (Effective Dart):** `lowerCamelCase` untuk seluruh variabel, prosedur, **dan konstanta** (`namaToko`, `lebarGaris`).
   - **Python (PEP 8):** `snake_case` untuk prosedur dan variabel lokal (`cetak_garis_pemisah`, `waktu_transaksi`), `UPPER_SNAKE_CASE` untuk konstanta konvensional (`NAMA_TOKO`).
   - **Kompromi Template Identitas (Aturan 12):** Lima konstanta identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) diseragamkan dalam `camelCase` di seluruh 9 bahasa agar template watermark konsisten dan mudah diisi mahasiswa.
