# Modul Pembelajaran Praktikum: Program Kasir Warung Makmur Jaya
**Kode Versi:** `Versi 1d21`  
**Topik Utama:** Optimasi *Numpad Fast-Key Shortcut* (`1`/`0`) & Pengaman Menu (*Menu Guarding*) via `while` Loop  
**Tingkat Pembelajaran:** Tingkat Dasar (Pemrograman Prosedural — *Numeric Sentinel* & *Input Guarding*)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## DAFTAR ISI MODUL
1. [Identitas & Fokus Utama Versi 1d21](#1-identitas--fokus-utama-versi-1d21)
2. [Karakteristik Data yang Disimpan (*The Missing Code Method*)](#2-karakteristik-data-yang-disimpan-the-missing-code-method)
3. [Bedah Pustaka, Sintaks, & Perbandingan Lintas 9 Bahasa](#3-bedah-pustaka-sintaks--perbandingan-lintas-9-bahasa)
4. [Panduan Praktis & Potensi Kesalahan Pemula (*Common Pitfalls*)](#4-panduan-praktis--potensi-kesalahan-pemula-common-pitfalls)
5. [Pusat Rangkuman Tugas Modifikasi Mahasiswa](#5-pusat-rangkuman-tugas-modifikasi-mahasiswa)
6. [Konteks Roadmap & Gambaran Fitur Masa Depan](#6-konteks-roadmap--gambaran-fitur-masa-depan)
7. [Daftar Berkas & Panduan Eksekusi (*How to Run*) Lintas 9 Bahasa](#7-daftar-berkas--panduan-eksekusi-how-to-run-lintas-9-bahasa)
8. [Poin Penting Transisi PBO](#8-poin-penting-transisi-pbo)

---

## 1. Identitas & Fokus Utama Versi 1d21

### 1.1 Masalah Ergonomis dari Versi Sebelumnya
Pada **Versi 1d20**, sistem kasir Warung Makmur Jaya sudah mampu menampung item keranjang secara dinamis, menolak kuantitas $\le 0$, dan menolak uang bayar kurang melalui `while` loop. Namun pada jam sibuk (*rush hour*), dialog konfirmasi `Tambah barang belanjaan lagi? (Y/T)` memaksa kasir memindahkan tangan kanan dari blok angka (*numpad*) ke tombol huruf `Y`/`T` berulang kali.

**Versi 1d21** mengoptimalkan alur kerja kasir satu tangan (*100% Numpad Mode*) sekaligus memperketat validasi aliran input (*input sanitization*):

1. **Penggunaan *Numeric Sentinel* Biner (`1` / `0`)**:
   - Pertanyaan konfirmasi diubah menjadi: `Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : `.
   - Variabel `lanjutBelanja` bertipe bilangan bulat (`int` / `number`), dengan `1` sebagai status lanjut dan `0` sebagai *sentinel* berhenti.
   - Menghilangkan masalah sensitivitas huruf besar/kecil (`'Y'`/`'y'`/`'T'`/`'t'`) dan *Caps Lock*.
2. **Pengaman Menu (*Menu Guarding*) via `while` Loop**:
   - Menahan alur program apabila kasir salah menekan angka tetangga di numpad (selain `1` dan `0`) atau memasukkan teks non-numerik:
     ```cpp
     while (lanjutBelanja != 1 && lanjutBelanja != 0) {
         // Tampilkan peringatan dan minta input ulang hingga bernilai 1 atau 0
     }
     ```
3. **Validasi Kuantitas Positif & Perlindungan Kurang Bayar (*Underpayment Protection*)**:
   - Mempertahankan `while (qtyInput <= 0)` agar kuantitas minimal `1`.
   - Mempertahankan `while (uangBayar < totalTagihanAkhir)` agar transaksi tidak selesai sebelum pembayaran mencukupi.
4. **Pengamanan Stream Input Non-Numerik & EOF**:
   - Seluruh 9 implementasi bahasa menggunakan fungsi prosedural pembantu `bacaAngka` (`baca_angka` di Python) untuk mencegah *infinite loop* saat pengguna mengetik huruf/simbol dan keluar secara terkontrol (exit code `1`) jika aliran input berakhir mendadak (*End-Of-File* / EOF).

### 1.2 Alur Logika Inti Versi 1d21
```text
[Header Identitas] -> [Cetak Etalase via 'for']
  -> while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG)
       |-> Input Nomor Barang (1..JUMLAH_MASTER) + Cek Numerik/EOF
       |-> while (qtyInput <= 0)                       // Validasi Kuantitas
       |-> Simpan ke keranjangPilihan & keranjangQty
       |-> Jika belum penuh: Input Fast-Key 1/0
       |-> while (lanjutBelanja != 1 && lanjutBelanja != 0) // Menu Guarding
  -> Hitung Subtotal, Total Kotor, & Diskon 5% (jika Total Kotor >= 100.000)
  -> while (uangBayar < totalTagihanAkhir)             // Validasi Kurang Bayar
  -> [Cetak Struk Belanja via 'for'] -> [Footer Identitas]
```

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

Program contoh dosen masih mempertahankan metode evaluasi ***The Missing Code Method*** dengan struktur data prosedural berbasis array/list paralel:

1. **Komposisi 4 Barang Master Acak (Non-Sekuensial, Gabungan Ganjil & Genap)**:
   Berbeda dengan komposisi versi sebelumnya, `JUMLAH_MASTER = 4` pada contoh dosen Versi 1d21 memuat:

   | No Urut Etalase | Kode SKU | Nama Produk | Kategori | Asal No. Master | Harga Satuan |
   | :---: | :---: | :--- | :--- | :---: | ---: |
   | `1` | `BRG06` | Kopi Bubuk Mantap | Minuman | No. 6 (Genap) | Rp 11000 |
   | `2` | `BRG17` | Kecap Manis Kental | Bumbu Dapur | No. 17 (Ganjil) | Rp 11500 |
   | `3` | `BRG04` | Telur Ayam Negeri | Sembako | No. 4 (Genap) | Rp 28000 |
   | `4` | `BRG09` | Mie Instan Kari Ayam | Makanan | No. 9 (Ganjil) | Rp 3500 |

2. **Struktur Penyimpanan Data pada Contoh Dosen**:
   - `katalogBarang`: Matriks 2D berukuran `4 x 3` menyimpan atribut `[Kode SKU, Nama Produk, Kategori]`.
   - `hargaBarang`: Array/List 1D berukuran `4` menyimpan harga satuan bertipe bilangan bulat (`int` / `number`).
   - Buffer keranjang statis (`MAX_KERANJANG = 10` pada contoh dosen): `keranjangPilihan`, `keranjangQty`, dan `subtotalItem` dialokasikan dengan kapasitas tetap sebelum koleksi dinamis diperkenalkan pada Versi 3a.
   - Konfigurasi diskon contoh dosen: `BATAS_DISKON = 100000` dan `PERSEN_DISKON = 5` (diskon 5% jika total belanja kotor $\ge$ Rp 100.000).
   - Slot identitas template: `namaPengembang` (`"Rakhmat Dedi G"`), `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, dan `versiProgram` (`"Versi 1d21"`).
3. **Atribut yang Sengaja Dihilangkan (*Missing Code*)**:
   - Atribut **Stok Gudang** (bilangan bulat) dan **Satuan Ukuran** (teks) **sengaja dihilangkan** dari kode contoh dosen.
   - Tujuannya agar mahasiswa menganalisis struktur array paralel yang sudah ada, menentukan tipe data yang tepat, serta melengkapinya untuk **10 barang** dengan akhiran `_NPM` pada tugas mandiri.

---

## 3. Bedah Pustaka, Sintaks, & Perbandingan Lintas 9 Bahasa

Seluruh 9 implementasi menyelesaikan studi kasus yang persis sama dengan memanfaatkan pustaka standar dan karakteristik masing-masing runtime.

### 3.1 Tabel Komparasi Sintaks, Pustaka I/O, & Pemformatan 9 Bahasa

| Bahasa | Pustaka / Deklarasi Inti | Pembacaan Input Aman & Deteksi EOF (`bacaAngka`) | Cetak & Perataan Kolom Rata Kiri | Pembagian Integer (Diskon 5%) | Penanganan EOF Fatal | Struktur Array/List Statis Keranjang |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `#include <iomanip>`, `<iostream>`, `<limits>`, `<string>` | `cin >> targetNilai`, cek `cin.eof()`, reset dengan `cin.clear()` + `cin.ignore(numeric_limits<streamsize>::max(), '\n')` | `cout << left << setfill(' ') << setw(24) << teks;` lalu reset `right << setfill(' ')` | `(totalBelanjaKotor * PERSEN_DISKON) / 100` | `return 1;` dari `int main()` | `int keranjangPilihan[MAX_KERANJANG];` |
| **Java** | `import java.util.Scanner;` | `inputScanner.hasNext()`, `hasNextInt()`, `nextInt()`, bersihkan token salah dengan `next()` + `nextLine()` | `System.out.printf("%-24s", teks);` | `(totalBelanjaKotor * PERSEN_DISKON) / 100` | `inputScanner.close(); System.exit(1);` | `int[] keranjangPilihan = new int[MAX_KERANJANG];` |
| **Kotlin** | `import java.util.Scanner`, `import kotlin.system.exitProcess` | `Scanner(System.`in`)` + `IntArray(1)` sebagai wadah nilai (tanpa `int&`) | `String.format("%-24s", teks)` di dalam `println(...)` | `(totalBelanjaKotor * PERSEN_DISKON) / 100` | `inputScanner.close(); exitProcess(1)` | `val keranjangPilihan = IntArray(MAX_KERANJANG)` |
| **C# (C# 5)** | `using System;`, `using System.Text;` (`new UTF8Encoding(false)`) | `Console.ReadLine()` (EOF jika `null`) + `int.TryParse(baris.Trim(), out targetNilai)` | `string.Format("{0,-24}", teks)` via `Console.WriteLine(...)` | `(totalBelanjaKotor * PERSEN_DISKON) / 100` | `Environment.Exit(1);` | `int[] keranjangPilihan = new int[MAX_KERANJANG];` |
| **Dart** | `import 'dart:io';` | `stdin.readLineSync()` (EOF jika `null`) + `int.tryParse(...)`, kembalikan Record `({bool ok, bool eof, int value})` | `teks.padRight(24)` di dalam `stdout.writeln(...)` | `(totalBelanjaKotor * persenDiskon) ~/ 100` | `exit(1);` | `List<int>.filled(maxKeranjang, 0)` |
| **TypeScript** | `import * as readline from "node:readline";` | `rl[Symbol.asyncIterator]()` (`await lineIterator.next()`), regex `/^[+-]?\d+$/`, `Number.parseInt`, `Number.isSafeInteger` | `teks.padEnd(24)` via `console.log(...)` | `Math.trunc((totalBelanjaKotor * PERSEN_DISKON) / 100)` | `process.exitCode = 1; return;` (tutup `rl` di `finally`) | `new Array<number>(MAX_KERANJANG).fill(0)` |
| **JavaScript** | `import * as readline from "node:readline";` | `rl[Symbol.asyncIterator]()` (`await lineIterator.next()`), regex `/^[+-]?\d+$/`, `Number.parseInt`, `Number.isSafeInteger` | `teks.padEnd(24)` via `console.log(...)` | `Math.trunc((totalBelanjaKotor * PERSEN_DISKON) / 100)` | `process.exitCode = 1; return;` (tutup `rl` di `finally`) | `new Array(MAX_KERANJANG).fill(0)` |
| **Python** | `import sys` | `sys.stdin.readline()` (EOF jika `""`), cek `.isascii()`, `int(teks)` dalam `try ... except ValueError` | `f"{teks:<24}"` via `print(..., flush=True)` | `(total_belanja_kotor * PERSEN_DISKON) // 100` | `sys.exit(1)` | `[0] * MAX_KERANJANG` |
| **PHP** | `declare(strict_types=1);` | `fgets(STDIN)` (EOF jika `=== false`), `trim()`, `preg_match('/^[+-]?[0-9]+$/', $teks)`, `(int)$teks` via `&$targetNilai` | `sprintf("%-24s", $teks)` via `echo` | `intdiv($totalBelanjaKotor * PERSEN_DISKON, 100)` | `exit(1);` | `array_fill(0, MAX_KERANJANG, 0)` |

### 3.2 Sorotan Fitur Bahasa & Pustaka Baru yang Diperkenalkan
1. **C++ (`<limits>` & `<iomanip>`)**:
   - `numeric_limits<streamsize>::max()` dipakai bersama `cin.ignore(..., '\n')` setelah `cin.clear()` untuk membuang seluruh sisa baris input yang salah (misalnya saat user mengetik huruf pada prompt angka).
   - `left` dan `setfill(' ')` bersifat *sticky* (menempel di `cout`), sehingga di akhir cetak tabel wajib direset dengan `cout << right << setfill(' ');`.
2. **Java & Kotlin (`java.util.Scanner` & `IntArray`/`int[]` Wrapper)**:
   - Karena Java dan Kotlin tidak mendukung *pass-by-reference* variabel primitif seperti `int&` di C++, `bacaAngka` menerima array 1 elemen (`int[]` di Java, `IntArray` di Kotlin) untuk menuliskan angka hasil pembacaan.
   - Di Kotlin, kata `in` merupakan *keyword* bahasa (dipakai di `for (i in 0 until JUMLAH_MASTER)`), sehingga `System.in` dari Java wajib ditulis dengan backtick: `Scanner(System.`in`)`.
3. **C# 5 (`csc` / .NET Framework 4.8)**:
   - Menetapkan `Console.OutputEncoding = new UTF8Encoding(false);` agar keluaran UTF-8 bersih tanpa 3-byte *Byte Order Mark* (BOM).
   - Karena target kompatibilitas **C# 5** (`csc.exe` v4.8), kode menggunakan `string.Format("{0,-24}", ...)` dan operator `+` (belum memakai *string interpolation* `$"..."` C# 6), serta mendeklarasikan variabel penerima sebelum dipassing ke `out` (belum memakai *inline* `out int x` C# 7).
   - Matriks etalase memakai array 2D rektangular sejati `string[,] katalogBarang` dengan akses `katalogBarang[i, j]`.
4. **Dart (`dart:io` & Dart 3 Record)**:
   - `bacaAngka()` mengembalikan tipe nilai ringan Dart 3 Record `({bool ok, bool eof, int value})` tanpa perlu membuat `class` pembungkus.
   - Pembagian bilangan bulat wajib memakai operator `~/` karena `/` di Dart selalu menghasilkan `double`.
5. **JavaScript (Node.js v24) & TypeScript (`tsx` v4) (`node:readline`)**:
   - Menggunakan `const lineIterator = rl[Symbol.asyncIterator]()` agar antrean baris dari `stdin` (termasuk saat input di-pipe) terbaca habis secara berurutan sebelum status `hasil.done` (EOF) terpicu.
   - Menutup `rl.close()` di dalam blok `try { ... } finally { rl.close(); }` dan `main().catch(...)` agar *Event Loop* Node.js selalu berhenti bersih tanpa *handle* menggantung.
   - TypeScript mendefinisikan `type HasilBacaAngka` sebagai kontrak tipe struktural (bukan `class` OOP).
6. **Python (`sys.stdin.readline()` & `.isascii()`)**:
   - Memakai `sys.stdin.readline()` alih-alih `input()` karena string kosong `""` secara deterministik menandakan EOF (sedangkan baris kosong tetap mengandung `"\n"`).
   - Pengecekan `.isascii()` sebelum `int(teks)` memastikan digit non-ASCII Unicode ditolak seperti perilaku `cin` C++.
   - `print(..., end="", flush=True)` memaksa prompt segera tampil ke terminal sebelum program menunggu input.
7. **PHP 8.4 CLI (`declare(strict_types=1);` & `intdiv()`)**:
   - `fgets(STDIN)` + `preg_match('/^[+-]?[0-9]+$/', $teks)` mencegah *silent bug* PHP `(int)"huruf" === 0` yang bisa salah terbaca sebagai pilihan `0 = Selesai`.
   - Operator perbandingan ketat `!==` dan `===` dipakai pada `while ($lanjutBelanja !== 1 && $lanjutBelanja !== 0)` untuk menghindari *type juggling*.

---

## 4. Panduan Praktis & Potensi Kesalahan Pemula (*Common Pitfalls*)

1. **Jebakan Logika De Morgan pada *Menu Guarding***:
   - ❌ **Salah:** `while (lanjutBelanja != 1 || lanjutBelanja != 0)` (memakai operator OR `||`). Kondisi ini **selalu bernilai benar** karena `1 != 0` dan `0 != 1`, menyebabkan *infinite loop* selamanya.
   - **Benar:** `while (lanjutBelanja != 1 && lanjutBelanja != 0)` (wajib operator AND `&&` / `and` di Python).
2. **Pembagian Desimal vs Pembagian Bulat saat Menghitung Diskon**:
   - Di Python (`/`), Dart (`/`), JS/TS (`/`), dan PHP (`/`), membagi dengan `100` dapat menghasilkan pecahan desimal (`float`/`double`). Gunakan `//` (Python), `~/` (Dart), `Math.trunc(...)` (JS/TS), dan `intdiv(..., 100)` (PHP) agar diskon identik dengan pembagian integer C++/Java/Kotlin/C#.
3. **Silent Conversion String Kosong / Teks Non-Numerik Menjadi `0`**:
   - Di PHP, `(int)"abc"` bernilai `0`; di JavaScript, `Number("")` bernilai `0` dan `parseInt("12abc", 10)` bernilai `12`. Jika tidak divalidasi dengan regex terlebih dahulu, input huruf bisa lolos sebagai pilihan `0 = Selesai`!
4. **Lupa Membersihkan Buffer / Token Input Salah**:
   - Di C++, lupa memanggil `cin.clear()` dan `cin.ignore(...)` saat user mengetik huruf akan membuat `while` terus membaca token rusak yang sama.
   - Di Java/Kotlin, lupa memanggil `inputScanner.next()` saat `hasNextInt()` bernilai `false` memicu masalah yang sama.
5. **Lupa Menutup `readline.Interface` di Node.js (JS/TS)**:
   - Jika `rl.close()` tidak dipanggil pada akhir eksekusi (`finally`) maupun saat terjadi galat (`main().catch(...)`), proses Node.js akan tetap menggantung di terminal.
6. **Batas Inklusif vs Eksklusif Loop di Kotlin**:
   - `for (i in 0..JUMLAH_MASTER)` bersifat inklusif (`0..4` = 5 iterasi, memicu *IndexOutOfBounds*). Gunakan `0 until JUMLAH_MASTER` untuk rentang `0..3`.
7. **Penulisan Tag Penutup `?>` di PHP CLI**:
   - File PHP murni tanpa HTML sebaiknya tidak menutup file dengan `?>` (sesuai standar PSR-12) agar spasi/newline liar tidak ikut tercetak.

---

## 5. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mengacu pada dokumen soal resmi (`Soal_Program_Kasir_1d21`), mahasiswa wajib memodifikasi program contoh dosen dengan spesifikasi berikut:

1. **Penambahan 6 Barang Baru Bebas (Total Tepat 10 Barang di Etalase)**:
   - Pilih bebas **6 barang tambahan** dari Tabel Master 20 Produk pada dokumen soal, digabungkan dengan 4 barang contoh dosen sehingga total produk etalase berjumlah **10 barang acak/bebas**.
2. **Melengkapi *Missing Code* (Stok & Satuan Ukuran Berakhiran `_NPM`)**:
   - Tambahkan array/list penampung **Stok Gudang** (bilangan bulat) dan **Satuan Ukuran** (string/teks) untuk seluruh **10 barang**, dan tampilkan keduanya berdampingan di tabel etalase (contoh nama variabel: `katalogStok_1234567`, `katalogSatuan_1234567`).
3. **Kenaikan Kapasitas Keranjang (`MAX_KERANJANG = 20`)**:
   - Ubah batas kapasitas buffer keranjang statis dari `10` (contoh dosen) menjadi **`20` item**.
4. **Implementasi *Fast-Key* Numpad `1/0` & *Menu Guarding***:
   - Terapkan dialog `Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ` dengan variabel integer berakhiran `_NPM` (misal `lanjutBelanja_1234567`) dan validasi `while (lanjutBelanja_NPM != 1 && lanjutBelanja_NPM != 0)`.
   - Pertahankan `while (qtyInput <= 0)` dan `while (uangBayar < totalTagihanAkhir)`.
5. **Skema Diskon Berdasarkan Digit Terakhir NPM ($\ge$ Rp 100.000)**:
   - **Digit terakhir NPM Ganjil (`1, 3, 5, 7, 9`)**: Diskon **5%** (`0.05`).
   - **Digit terakhir NPM Genap / Nol (`0, 2, 4, 6, 8`)**: Diskon **10%** (`0.10`).
6. **Watermarking Identitas & Nama Kasir**:
   - Ganti nama kasir pada struk menjadi **Nama Lengkap mahasiswa sendiri** (`Kasir : [NAMA LENGKAP MAHASISWA]`).
   - Cetak **Header Terminal** dan **Footer Terminal** yang memuat **Kelas, NPM, dan Nama Lengkap** mahasiswa.
7. **Batasan Ketat Pengerjaan & Penamaan Berkas**:
   - ❌ **Dilarang** membuat `class` entitas objek OOP (`class Barang`, `class Transaksi`).
   - ❌ **Dilarang** memakai koleksi dinamis terbuka (`ArrayList`, `Vector`, `LinkedList`) untuk keranjang belanja; tetap gunakan array statis kapasitas `20`.
   - ❌ **Dilarang** memakai `break` atau `exit()` liar untuk keluar dari perulangan transaksi (loop harus berhenti alami lewat kondisi boolean `while`).
   - Seluruh variabel/array baru wajib berakhiran `_NPM`, dan berkas dikumpulkan dalam format murni tanpa kompresi ZIP/RAR (`Program_Kasir_1d21_[NPM].cpp` / `Program_Kasir_1d21_[NPM].java`).
8. **Pengujian Mandiri (*Blackbox Testing*)**:
   - Lakukan uji mandiri minimal 7 skenario: *Happy Path Numpad*, *Menu Guarding Input Salah*, *Kuantitas Non-Positif*, *Underpayment Bertahap*, *Diskon Digit NPM*, *Boundary Rp 99.000 vs Rp 100.000*, dan *Watermarking Identitas*.

---

## 6. Konteks Roadmap & Gambaran Fitur Masa Depan

Posisi **Versi 1d21** dalam peta jalan (*roadmap*) pengembangan Program Kasir Warung Makmur Jaya:

- **Versi Sebelumnya (`1a` $\rightarrow$ `1d20`)**:
  - `1a`–`1b1`: Variabel primitif tunggal, array 1D paralel, matriks 2D homogen.
  - `1c11`–`1c40`: Percabangan SKU (`if`/`switch`), keranjang multi-slot statis, metode bayar, dan diskon.
  - `1d10`–`1d20`: Perulangan `for` (etalase & struk) dan perulangan `while` (validasi kurang bayar, kuantitas positif, serta konfirmasi `Y`/`T`).
- **Versi Saat Ini (`1d21`)**:
  - Optimasi *Numpad Fast-Key Shortcut* `1/0` dan *Menu Guarding* via `while` loop.
- **Fitur yang Sengaja BELUM Ada & Hadir pada Versi Mendatang**:
  - **Versi 1d30 (*Multi-Session POS*)**: Perulangan kondisi akhir (`do-while`) untuk melayani banyak pelanggan beruntun dalam 1 sesi kasir (*"Layani Pelanggan Baru? [1/0]"*) beserta rekapitulasi omzet harian.
  - **Versi 2a (Modularisasi Subprogram)**: Pemecahan blok logika besar menjadi prosedur dan fungsi terstruktur secara menyeluruh.
  - **Versi 2b (File I/O & Persistensi Data)**: Membaca katalog master dari `katalog.csv` dan mencatat riwayat transaksi ke `transaksi.csv`.
  - **Versi 3a (PBO Murni)**: Membungkus data & perilaku ke dalam `Class Barang`, `Class Transaksi`, dan `Class Kasir`, sekaligus beralih ke keranjang dinamis murni (`std::vector` / `ArrayList`).
  - **Versi 3b (PBO Data Persistence)**: Menerapkan pola *Repository / DAO*.
  - **Versi 4a (GUI Berbasis MVC)**: Antarmuka grafis menggunakan framework resmi masing-masing bahasa (Qt, JavaFX, WPF/.NET MAUI/Blazor, CustomTkinter/PyQt/Flet, Laravel/MVC Native, React/Electron, Jetpack Compose, Flutter).

---

## 7. Daftar Berkas & Panduan Eksekusi (*How to Run*) Lintas 9 Bahasa

Berikut adalah daftar berkas kode sumber resmi di folder ini beserta target UI industri dan perintah terminal aktual untuk mengompilasi/menjalankannya:

| No | Bahasa | Berkas Source Code | Target UI (Versi 4a) | Perintah Kompilasi & Eksekusi Terminal |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **C++** *(Baseline)* | `Program_Kasir_1d21.cpp` | Qt Framework | `g++ -o Program_Kasir_1d21 Program_Kasir_1d21.cpp && ./Program_Kasir_1d21` *(Windows PowerShell: `.\Program_Kasir_1d21.exe`)* |
| 2 | **Java** *(OpenJDK 21)* | `Program_Kasir_1d21.java` | JavaFX | `javac Program_Kasir_1d21.java && java Program_Kasir_1d21` |
| 3 | **Kotlin** *(`kotlinc` 2.1.0)* | `Program_Kasir_1d21.kt` | Jetpack Compose | `kotlinc Program_Kasir_1d21.kt -include-runtime -d Program_Kasir_1d21.jar && java -jar Program_Kasir_1d21.jar` |
| 4 | **C#** *(C# 5 / .NET 4.8)* | `Program_Kasir_1d21.cs` | WPF / .NET MAUI / Blazor | `csc Program_Kasir_1d21.cs && .\Program_Kasir_1d21.exe` |
| 5 | **Dart** *(SDK 3.13)* | `Program_Kasir_1d21.dart` | Flutter | `dart run Program_Kasir_1d21.dart` |
| 6 | **TypeScript** *(Node.js + `tsx` v4)* | `Program_Kasir_1d21.ts` | React / React Native / Electron | `npx tsx Program_Kasir_1d21.ts` |
| 7 | **JavaScript** *(Node.js v24)* | `Program_Kasir_1d21.js` | React / React Native / Electron | `node Program_Kasir_1d21.js` |
| 8 | **Python** *(Python 3.12)* | `Program_Kasir_1d21.py` | CustomTkinter / PyQt / Flet | `python Program_Kasir_1d21.py` |
| 9 | **PHP** *(PHP 8.4 CLI)* | `Program_Kasir_1d21.php` | Laravel / MVC Native | `php Program_Kasir_1d21.php` |

---

## 8. Poin Penting Transisi PBO

1. **Struktur Bahasa vs Paradigma Murni**:
   - **Java** (`public class Program_Kasir_1d21`) dan **C#** (`class Program_Kasir_1d21`) mewajibkan titik masuk program dibungkus di dalam sebuah `class` secara sintaktis. Meskipun demikian, di **Versi 1d21** keduanya **BELUM menerapkan konsep PBO/OOP** karena seluruh logika masih berjalan prosedural melalui `static main` / `static Main` dan belum ada instansiasi objek (`Barang`, `Kasir`, `Transaksi`).
   - Sebaliknya, **C++**, **Python**, **PHP**, **JavaScript**, **TypeScript**, **Kotlin**, dan **Dart** mengizinkan penulisan fungsi di tingkat modul (*top-level functions*) tanpa pembungkus `class`.
2. **Transisi Terminologi Prosedural $\rightarrow$ PBO (Mulai Versi 3a)**:
   - **Variabel Lokal/Paralel $\rightarrow$ *Atribut / Field / Property***: Saat ini `katalogBarang` dan `hargaBarang` masih disimpan dalam array paralel yang terpisah. Pada Versi 3a, data milik satu entitas produk akan disatukan menjadi atribut di dalam `class Barang`.
   - **Fungsi / Prosedur Independen $\rightarrow$ *Method***: Fungsi seperti `bacaAngka`, `cetakEtalaseProduk`, dan `cetakStrukBelanja` saat ini berdiri bebas di luar objek. Saat masuk PBO murni, perilaku yang melekat pada entitas akan menjadi *method* di dalam `class` terkait.
3. **Standar Penamaan Internasional (*Naming Conventions*) Antar-Bahasa**:
   - **Variabel Lokal & Fungsi**: `camelCase` di C++, Java, Kotlin, C#, Dart, JS, TS, dan PHP; `snake_case` di Python (PEP 8, misal `lanjut_belanja`, `baca_angka`).
   - **Konstanta Konfigurasi**: `UPPER_SNAKE_CASE` (`JUMLAH_MASTER`, `MAX_KERANJANG`, `BATAS_DISKON`) pada sebagian besar bahasa; khusus **Dart** mengikuti *Effective Dart* Google yang menggunakan `lowerCamelCase` (`jumlahMaster`, `maxKeranjang`, `batasDiskon`).
   - **Slot Biodata Template**: Kelima variabel identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) konsisten memakai `camelCase` di seluruh 9 bahasa agar seragam sebagai template tugas.
