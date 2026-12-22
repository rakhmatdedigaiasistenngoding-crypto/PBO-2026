# DOKUMENTASI MODUL PROGRAM KASIR WARUNG MAKMUR JAYA - VERSI 2a30

**Tema Pembelajaran:** Orkestrasi Kasir Modular Terpadu (*Clean Main Architecture* & *Separation of Concerns*)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 16-11-2026  
**Lokasi Bisnis:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi 2a30

* **Nama Modul** : `Program_Kasir_2a30`
* **Paradigma** : Pemrograman Terstruktur Prosedural Modular Lanjutan di RAM (Transisi Menuju PBO — **BELUM** menggunakan Class OOP dan **BELUM** menggunakan File I/O)
* **Bahasa Tercakup** : C++ (Baseline), Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, PHP (9 Bahasa)

Pada **Versi 2a21**, logika pengecekan input sudah dipisahkan menjadi fungsi predikat boolean (`isPilihanValid`, `isKuantitasValid`, `isUangKurang`, `isKonfirmasiValid`). Namun pada versi tersebut, fungsi utama `main()` masih terlalu gemuk (*bloated main*) karena menampung inisialisasi keranjang belanja, perulangan entri item, validasi pembayaran, pencetakan struk, dan laporan akhir shift secara langsung.

Pada **Versi 2a30**, fokus pembelajaran diarahkan pada penerapan **Clean Main Architecture** dan **Separation of Concerns (SoC)**:
1. **Dekomposisi Sesi Transaksi ke Fungsi Orkestrasi (`layaniTransaksiPelanggan`)**:
   - Membungkus keseluruhan siklus belanja satu pelanggan (inisialisasi buffer keranjang lokal yang selalu bersih, cetak etalase, loop entri barang dengan validasi predikat, loop pembayaran tunai, hingga pencetakan struk belanja) lalu mengembalikan (`return`) nominal tagihan bersih ke `main()`.
2. **Isolasi Prosedur Penutupan Shift (`cetakLaporanRekapitulasi`)**:
   - Memisahkan pencetakan laporan jumlah pelanggan dilayani dan total omset harian dari tubuh `main()`.
3. **Clean Main Routine ($\le 35$ Baris Kode Non-Komentar)**:
   - Fungsi `main()` berperan murni sebagai konduktor tingkat tinggi: inisialisasi 4 data master & akumulator shift, memanggil `tampilkanHeaderProgram()`, menjalankan perulangan sesi multi-pelanggan lewat `layaniTransaksiPelanggan()` dan `bacaKonfirmasi()`, memanggil `cetakLaporanRekapitulasi()`, lalu menutup dengan `tampilkanFooterProgram()`.
4. **Pengamanan Input Defensif & EOF-Safe**:
   - Seluruh 9 bahasa dibekali helper pembacaan input defensif (seperti `bacaKonfirmasi`, serta `bacaBilanganBulat` / `bacaBarisTerminal` / `inputPrompt`) agar aman terhadap masukan huruf/non-numerik dan tidak menggantung saat aliran input (`stdin`) berakhir (*End-Of-File* / EOF).

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

Sesuai metode evaluasi **The Missing Code Method**, program contoh dosen hanya mendemonstrasikan **tepat 4 produk acak non-sekuensial** (gabungan nomor urut ganjil dan genap dari tabel 20 inventaris master Warung Makmur Jaya) dengan **4 atribut paralel** (`kode`, `nama`, `kategori`, `harga`):

| No | Kode Barang | Nama Barang | Kategori | Harga Satuan |
| :-: | :---: | :--- | :--- | :---: |
| 1 | `BRG09` | Kopi Bubuk Robusta Lampung 250 g | Minuman | Rp 22.500 |
| 2 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | Rp 3.500 |
| 3 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | Rp 72.500 |
| 4 | `BRG16` | Pasta Gigi Herbal | Perlengkapan Rumah | Rp 12.500 |

**Tujuan Pembatasan Data:**
* Atribut **stok gudang (`int`)** dan **satuan/ukuran kemasan (`string`)** sengaja dihilangkan dari contoh dosen.
* Pada implementasi baseline ini, tidak ada pengecekan stok berkurang maupun perhitungan diskon otomatis. Keduanya disisakan agar mahasiswa melatih analisis tipe data, memperluas kapasitas struktur data menjadi 10 produk acak, serta mengintegrasikan validasi bisnis ke dalam fungsi orkestrasi sesi secara mandiri.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mahasiswa **tidak perlu** menulis ulang dari nol; mahasiswa diperbolehkan menyalin berkas tugas **Versi 2a21** miliknya lalu melakukan *refactoring* ke arsitektur **Versi 2a30**. Berikut rangkuman modifikasi wajib sesuai dokumen soal `Soal_Program_Kasir_2a30.md`:

| Kode Tugas | Komponen / Subprogram | Ringkasan Spesifikasi Wajib Mahasiswa |
| :---: | :--- | :--- |
| **TSK-2A30-01** | **Master Etalase 10 Produk** | Menambahkan 6 produk bebas dari tabel 20 inventaris master sehingga etalase memuat **tepat 10 produk acak**. |
| **TSK-2A30-02** | **Atribut yang Hilang (`_NPM`)** | Menambahkan array `stokGudang_NPM[]` (`int`) dan `satuanBarang_NPM[]` (`string`) berakhiran NPM sehingga etalase menampilkan 7 kolom rapi. |
| **TSK-2A30-03** | **Prosedur Audit Stok Kritis** | Membuat prosedur `peringatanStokKritis_NPM(...)` untuk menelusuri produk dengan stok $\le 10$ unit dan dipanggil sebelum sesi transaksi ke-1 dimulai. |
| **TSK-2A30-04** | **Fungsi Orkestrasi Sesi Mandiri** | Membuat `layaniTransaksiPelanggan_NPM(...)` yang mengelola 1 sesi belanja lengkap (etalase 7 kolom, validasi stok `isStokMencukupi_NPM`, diskon NPM via `isDiskonTersedia_NPM`, pembayaran via `isUangKurang`, dan format struk via `formatRupiah_NPM`), lalu me-return total tagihan bersih. |
| **TSK-2A30-05** | **Prosedur Rekapitulasi Shift** | Membuat `cetakLaporanRekapitulasi_NPM(...)` yang mencetak waktu penutupan, identitas kasir bertugas, jumlah transaksi, dan total omset bersih berformat Rupiah. |
| **TSK-2A30-06** | **Fungsi Predikat Terintegrasi** | Mengaktifkan seluruh fungsi predikat (`isPilihanValid`, `isKuantitasValid`, `isUangKurang`, `isStokMencukupi_NPM`, `isDiskonTersedia_NPM`, `isKonfirmasiValid_NPM`) di dalam orkestrasi sesi, termasuk aturan diskon NPM (5% NPM Ganjil / 10% NPM Genap). |
| **TSK-2A30-07** | **Clean Main Architecture** | Menjaga panjang fungsi `main()` tetap ringkas (**$\le 35$ baris kode**), bebas dari loop input barang maupun kalkulasi transaksi langsung. |

**Ketentuan Watermarking, Penamaan, & Batasan Ketat:**
* **Watermarking Output**: Wajib mengisi identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) dan menampilkannya pada **Header** serta **Footer** terminal, termasuk kebijakan toko (alamat seputaran Kampus Teknokrat Indonesia, retur 1x24 jam, dan nomor WhatsApp `0811-7200-2026`).
* **Penamaan Variabel & Berkas**: Variabel/subprogram baru wajib berakhiran `_NPM` dan berkas jawaban dinamai `Program_Kasir_2a30_<NPM>.<ekstensi>` (contoh: `Program_Kasir_2a30_22081010099.cpp`).
* **Batasan Larangan**: Dilarang menggunakan konsep OOP/Class buatan sendiri (`class Barang` / `class Kasir`), dilarang membuat `main()` lebih dari 35 baris, dan dilarang memakai pustaka eksternal di luar standar bahasa.

---

## 4. Komparasi Sintaks & Pustaka Lintas 9 Bahasa

Bagian ini membandingkan implementasi aktual antar-9 bahasa pada berkas `Program_Kasir_2a30.*` agar mahasiswa dapat mempelajari padanan pustaka, manajemen input/EOF, pemformatan tabel, dan sintaks fungsi orkestrasi secara *apple-to-apple*.

### 4.1 Pustaka, Wadah Program, Input Defensif, & Penanganan EOF

| Bahasa | Pustaka / Import yang Dipakai | Wadah Program | Input Numerik Defensif & Pembuang Buffer | Deteksi EOF & Penutupan Resource |
| :--- | :--- | :--- | :--- | :--- |
| **C++** | `#include <iostream>`, `<string>`, `<iomanip>`, `<limits>` | Fungsi bebas top-level (`int main()`) | `cin >> var` + `cin.clear()` + `cin.ignore(numeric_limits<streamsize>::max(), '\n')` | `!cin.eof()` (di dalam `bacaKonfirmasi` & loop `do-while`) |
| **Java** | `import java.util.Scanner;` | `public class Program_Kasir_2a30` (wajib class, semua `static`) | `input.hasNextInt()` + `input.nextInt()`, buang token salah via `input.next()` + `input.nextLine()` | `!input.hasNext()`, ditutup dengan `input.close()` di akhir `main()` |
| **Kotlin** | `import java.util.Scanner` | Fungsi top-level (`fun main()`) | `Scanner(System.\`in\`)`, `input.hasNextInt()` + `input.nextInt()`, buang via `input.next()` + `input.nextLine()` | `!input.hasNext()`, ditutup dengan `input.close()` di akhir `main()` |
| **C#** | `using System;` | `class Program_Kasir_2a30` (wajib class, kompatibel C# 5 `csc`, semua `static`) | `bacaBilanganBulat(out int nilai, out bool isEof)` memakai `Console.ReadLine()` + `int.TryParse(baris.Trim(), out nilai)` | `baris == null` mengisi `isEof = true` |
| **Dart** | `import 'dart:io';` | Fungsi top-level (`void main()`) | `bacaBarisTerminal()` memakai `stdout.write()` + `stdin.readLineSync()`, konversi `int.tryParse(raw)` | `baris == null` menyetel `eofTercapai = true`; `try-catch` dengan `stderr.writeln()` & `exit(1)` |
| **TypeScript** | `import * as readline from "readline";` | Fungsi top-level (`async function main(): Promise<void>`) | `inputPrompt()` via `inputIterator.next()` + `parseBilanganBulat()` dengan regex `/^-?\d+$/.test(teks)` & `parseInt(teks, 10)` | `hasil.done \|\| hasil.value === undefined` menyetel `eofTercapai = true`; `rl.close()` di `main()` & `.catch()` |
| **JavaScript** | `const readline = require("readline");` (`"use strict";`) | Fungsi top-level (`async function main()`) | `inputPrompt()` via `inputIterator.next()` + `parseBilanganBulat()` dengan regex `/^-?\d+$/.test(teks)` & `parseInt(teks, 10)` | `hasil.done \|\| hasil.value === undefined` menyetel `eofTercapai = true`; `rl.close()` di `main()` & `.catch()` |
| **Python** | `import sys` | Fungsi top-level (`def main() -> None:`) | `bacaBilanganBulat()` memakai `print(prompt, end="", flush=True)` + `sys.stdin.readline()` + `try: int(teks) except ValueError` | `baris == ""` mengembalikan `None`; `sys.stdout.reconfigure(...)` & `sys.exit(1)` saat exception fatal |
| **PHP** | `declare(strict_types=1);` (tanpa library eksternal) | Fungsi top-level (`function main(): void`) | `bacaBilanganBulat()` memakai `fgets(STDIN)` + `filter_var($teks, FILTER_VALIDATE_INT)` | `$baris === false` mengembalikan `null`, loop memakai `!feof(STDIN)`; `fwrite(STDERR, ...)` & `exit(1)` |

### 4.2 Deklarasi Orkestrasi Sesi, Konstanta, Format Tabel, & Loop `main()`

| Bahasa | Signature `layaniTransaksiPelanggan` | Tipe Boolean & Konstanta Identitas | Pemformatan Garis & Kolom Tabel | Loop Sesi Multi-Pelanggan di `main()` |
| :--- | :--- | :--- | :--- | :--- |
| **C++** | `int layaniTransaksiPelanggan(int nomorPelanggan, const string kode[], ...)` | `bool` / `const string` | `setfill(karakter) << setw(panjang)` lalu pulihkan `left << setfill(' ')` | `do { ... } while (!cin.eof() && isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);` |
| **Java** | `static int layaniTransaksiPelanggan(Scanner input, int nomorPelanggan, String[] kode, ...)` | `boolean` / `private static final String` | `String.valueOf(karakter).repeat(panjang)` & `String.format("%-4s...", ...)` | `do { ... } while (isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);` |
| **Kotlin** | `fun layaniTransaksiPelanggan(input: Scanner, nomorPelanggan: Int, kode: Array<String>, ...): Int` | `Boolean` / `const val` | `karakter.toString().repeat(panjang)` & `String.format("%-4s...", ...)` | `do { ... } while (isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1)` |
| **C#** | `static int layaniTransaksiPelanggan(int nomorPelanggan, string[] kode, ...)` | `bool` / `private const string` | `new string(karakter, panjang)` & `string.Format("{0,-4}...", ...)` | `do { ... } while (isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);` |
| **Dart** | `int layaniTransaksiPelanggan(int nomorPelanggan, List<String> kode, ...)` | `bool` / `const String` | `karakter * panjang`, `.padRight()`, dan `.padLeft()` | `do { ... } while (!eofTercapai && isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);` |
| **TypeScript** | `async function layaniTransaksiPelanggan(nomorPelanggan: number, kode: readonly string[], ...): Promise<number>` | `boolean` / `const ...: string` | `karakter.repeat(panjang)`, `.padEnd()`, dan `.padStart()` | `do { ... } while (!eofTercapai && isKonfirmasiValid(lanjutKasir) && lanjutKasir === 1);` |
| **JavaScript** | `async function layaniTransaksiPelanggan(nomorPelanggan, kode, ...)` | `boolean` (`===`) / `const` | `karakter.repeat(panjang)`, `.padEnd()`, dan `.padStart()` | `do { ... } while (!eofTercapai && isKonfirmasiValid(lanjutKasir) && lanjutKasir === 1);` |
| **Python** | `def layaniTransaksiPelanggan(nomorPelanggan: int, kode: list[str], ...) -> int:` | `bool` (`True`/`False`) / variabel modul | `karakter * panjang` & f-string alignment (`f"{'No':<4}..."`) | `while True: ... if lanjutKasir != 1: break` (emulasi `do-while`) |
| **PHP** | `function layaniTransaksiPelanggan(int $nomorPelanggan, array $kode, ...): int` | `bool` (`===`) / `const` | `str_repeat($karakter, $panjang)` & `sprintf("%-4s...", ...)` | `do { ... } while (!feof(STDIN) && isKonfirmasiValid($lanjutKasir) && $lanjutKasir === 1);` |

### 4.3 Panduan Praktis Penggunaan Fitur Kunci Versi 2a30

* **Isolasi State Keranjang Lokal**: Variabel keranjang (`keranjangIndex`, `keranjangQty`, `keranjangSubtotal`) dideklarasikan di dalam `layaniTransaksiPelanggan()` — bukan sebagai variabel global — sehingga setiap transaksi pelanggan baru otomatis memperoleh buffer keranjang yang bersih.
* **Parameter Array Read-Only**: Pada C++ digunakan `const string[]` / `const int[]` dan pada TypeScript digunakan `readonly string[]` / `readonly number[]` agar subprogram tampilan (`tampilkanEtalase`) maupun sesi (`layaniTransaksiPelanggan`) tidak mengubah data master.
* **Penanganan Async & Penutupan Handle (JS & TS)**: Karena `readline` Node.js bersifat asinkron, `inputIterator = rl[Symbol.asyncIterator]()` dipakai bersama `async/await`. Pemanggilan `rl.close()` wajib ada di akhir `main()` maupun di blok `main().catch(...)` agar proses Node.js langsung berhenti tanpa handle menggantung.
* **Kompatibilitas C# 5 (`csc`)**: Kode C# disusun kompatibel dengan compiler `.NET Framework 4.8` (`csc.exe`), yakni memakai `string.Format("{0,-48}", ...)` (belum memakai string interpolation `$"..."`) dan mendeklarasikan variabel `out` sebelum memanggil `bacaBilanganBulat(out konfirmasi, out isEof)`.
* **Strict Equality & Null Checking**: Python membedakan angka `0` dari EOF (`None`) dengan `if nilai is None:`, sedangkan PHP memakai `===` / `!==` agar hasil `filter_var("0", FILTER_VALIDATE_INT)` (`0`) tidak dianggap `false`.

---

## 5. Konteks Roadmap & Gambaran Fitur Masa Depan

### Fitur yang Sengaja Belum Ada di Program Contoh Versi 2a30
* **Dalam Lingkup Tugas Mahasiswa 2a30**: Manajemen array `stokGudang_NPM`, `satuanBarang_NPM`, prosedur `peringatanStokKritis_NPM`, fungsi predikat `isStokMencukupi_NPM` / `isDiskonTersedia_NPM`, serta diskon NPM (5% / 10%) sengaja tidak ditulis di baseline dosen karena menjadi bagian tugas mahasiswa.
* **Fitur Versi Mendatang (Roadmap Pengembangan)**:
  1. **Versi 2a40**: Manajemen stok dinamis (pengurangan stok saat dibeli) dan fitur pembatalan item keranjang di RAM.
  2. **Seri 2b (`2b10` – `2b40`)**: Operasi Berkas (*File I/O*) & Persistensi Data — membaca katalog master dari `katalog.csv`, mencatat riwayat transaksi ke `riwayat_transaksi.csv`, membuat nota digital `struk_TRX001.txt`, membaca `config.txt`, audit laporan, dan pembaruan stok permanen.
  3. **Versi 3a**: **PBO Murni (Core OOP)** — membungkus data dan perilaku ke dalam `Class Barang`, `Class Transaksi`, dan `Class Kasir` beserta *Constructor*, *Getter/Setter*, dan enkapsulasi.
  4. **Versi 3b – 3d**: Persistensi OOP (Repository Pattern / DAO / SQLite), Pilar PBO Lanjutan (*Inheritance*, *Polymorphism*, *Abstract Class*, *Interface*), dan *Exception Handling* terstruktur.
  5. **Versi 4a**: Antarmuka Grafis (**GUI**) berbasis pola arsitektur **MVC (Model-View-Controller)** dengan framework resmi tiap bahasa.

---

## 6. Daftar Berkas & Panduan Eksekusi (*How to Run*)

### 6.1 Daftar Berkas di Folder Modul

| No | Nama Berkas | Bahasa / Jenis | Target Framework UI (Masa Depan) | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `Program_Kasir_2a30.cpp` | C++ | Qt Framework | Kode acuan baseline (*procedural modular*) |
| 2 | `Program_Kasir_2a30.java` | Java | JavaFX | Memakai `java.util.Scanner` & `static` methods |
| 3 | `Program_Kasir_2a30.kt` | Kotlin | Jetpack Compose | Top-level functions + `Scanner(System.\`in\`)` |
| 4 | `Program_Kasir_2a30.cs` | C# (C# 5 / `csc`) | WPF / .NET MAUI / Blazor | Memakai `Console.ReadLine()` & `int.TryParse()` |
| 5 | `Program_Kasir_2a30.dart` | Dart | Flutter | Memakai `dart:io` (`stdin.readLineSync()`) & Sound Null Safety |
| 6 | `Program_Kasir_2a30.ts` | TypeScript | React + TS / Electron + TS | Async `readline` + `readonly` arrays (`npx tsx`) |
| 7 | `Program_Kasir_2a30.js` | JavaScript (Node.js) | React / Electron | `"use strict"` + async `readline` |
| 8 | `Program_Kasir_2a30.py` | Python 3 | CustomTkinter / PyQt / Flet | `sys.stdin.readline()` + type hints + `while True` |
| 9 | `Program_Kasir_2a30.php` | PHP 8 CLI | Laravel / MVC Native | `declare(strict_types=1)` + `fgets(STDIN)` + `filter_var()` |
| 10 | `Soal_Program_Kasir_2a30.md` / `.txt` | Dokumen Soal | — | Spesifikasi lengkap tugas & pengujian mandiri |

### 6.2 Perintah Kompilasi & Eksekusi Terminal

Pastikan terminal berada pada folder modul ini sebelum menjalankan perintah berikut:

```bash
# 1. C++ (GCC g++)
g++ -O2 Program_Kasir_2a30.cpp -o Program_Kasir_2a30.exe
./Program_Kasir_2a30.exe

# 2. Java (OpenJDK)
javac Program_Kasir_2a30.java
java Program_Kasir_2a30

# 3. Kotlin (kotlinc + JVM)
kotlinc Program_Kasir_2a30.kt -include-runtime -d Program_Kasir_2a30.jar
java -jar Program_Kasir_2a30.jar

# 4. C# (.NET Framework csc)
csc /out:Program_Kasir_2a30_cs.exe Program_Kasir_2a30.cs
./Program_Kasir_2a30_cs.exe

# 5. Dart (Dart SDK)
dart Program_Kasir_2a30.dart

# 6. TypeScript (Node.js + tsx)
npx tsx Program_Kasir_2a30.ts

# 7. JavaScript (Node.js)
node Program_Kasir_2a30.js

# 8. Python 3
python Program_Kasir_2a30.py

# 9. PHP CLI
php Program_Kasir_2a30.php
```

---

## 7. Poin Penting Transisi PBO

Sebelum melangkah dari arsitektur prosedural modular (**Seri 2a/2b**) menuju **Seri 3a (PBO Murni)**, perhatikan dua jembatan konsep berikut:

1. **Perbedaan Terminologi Prosedural vs PBO**:

| Konsep di Versi 2a30 (Prosedural Modular) | Padanan di Versi 3a (PBO / OOP Murni) | Penjelasan Transisi |
| :--- | :--- | :--- |
| **Variabel Paralel** (`kodeBarang[]`, `namaBarang[]`, `hargaBarang[]`) | **Atribut / Field / Property** di dalam `class Barang` | Data yang sebelumnya terpencar di beberapa array digabung menjadi satu kesatuan objek `Barang`. |
| **Fungsi & Prosedur Bebas** (`hitungSubtotal`, `layaniTransaksiPelanggan`, `cetakStrukBelanja`) | **Method** yang menempel pada `class Barang`, `class Transaksi`, dan `class Kasir` | Subprogram tidak lagi menerima banyak array terpisah sebagai parameter karena sudah mengakses atribut objeknya sendiri (`this` / `self`). |
| **Clean `main()` Orkestrator** | **Entry Point / Bootstrapper Aplikasi** | Kebiasaan menjaga `main()` tetap ramping ($\le 35$ baris) langsung terbawa ke OOP/MVC: `main()` hanya menginstansiasi objek utama (misal `Kasir`) lalu memanggil method pemicu alur bisnis. |

2. **Klarifikasi Struktur Sintaks Bahasa vs Paradigma Murni**:
   * **Bahasa dengan Wadah Class Wajib (`Java` dan `C#`)**: File `Program_Kasir_2a30.java` (`public class Program_Kasir_2a30`) dan `Program_Kasir_2a30.cs` (`class Program_Kasir_2a30`) tetap harus menuliskan blok `class` karena aturan sintaks compiler Java/C#. Namun secara paradigma, keduanya **belum menerapkan PBO murni** karena seluruh variabel identitas dan subprogramnya memakai modifier `static` serta tidak membuat objek entitas bisnis (`new Barang()`, `new Kasir()`).
   * **Bahasa dengan Top-Level Functions (`C++`, `Kotlin`, `Dart`, `TypeScript`, `JavaScript`, `Python`, `PHP`)**: Ketujuh bahasa ini mengizinkan penulisan fungsi bebas dan `main()` langsung di tingkat berkas/modul tanpa pembungkus `class`, sehingga struktur prosedural modular terlihat langsung secara eksplisit.
   * **Kompromi Penamaan Lintas Bahasa**: Lima konstanta identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) dan nama fungsi inti (`isPilihanValid`, `hitungSubtotal`, `layaniTransaksiPelanggan`, `cetakLaporanRekapitulasi`) diseragamkan memakai `camelCase` di seluruh 9 bahasa (termasuk Python dan C# yang konvensi resminya lazim memakai `snake_case` atau `PascalCase` untuk method) agar kontrak antarmuka konsisten selama proses pembelajaran lintas bahasa.
