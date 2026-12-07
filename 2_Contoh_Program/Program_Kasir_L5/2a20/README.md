# Modul Pembelajaran Praktikum: Program Kasir Warung Makmur Jaya
**Kode Versi:** `Versi 2a20`  
**Topik Utama:** Modularisasi Fungsi Berpenilai Kembali (*Function with Return Value*), Integrasi Waktu Sistem, & *Clean Main Orchestrator*  
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO — Dekomposisi Subprogram Tingkat 3  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## DAFTAR ISI MODUL
1. [Bagian 1: Identitas & Fokus Utama Versi 2a20](#bagian-1-identitas--fokus-utama-versi-2a20)
2. [Bagian 2: Karakteristik Data yang Disimpan & Metode *Missing Code*](#bagian-2-karakteristik-data-yang-disimpan--metode-missing-code)
3. [Bagian 3: Komparasi Sintaks & Pustaka Perdana Lintas 9 Bahasa](#bagian-3-komparasi-sintaks--pustaka-perdana-lintas-9-bahasa)
4. [Bagian 4: Pusat Rangkuman Tugas Modifikasi Mahasiswa](#bagian-4-pusat-rangkuman-tugas-modifikasi-mahasiswa)
5. [Bagian 5: Konteks Roadmap & Gambaran Fitur Masa Depan](#bagian-5-konteks-roadmap--gambaran-fitur-masa-depan)
6. [Bagian 6: Poin Penting Transisi PBO](#bagian-6-poin-penting-transisi-pbo)
7. [Bagian 7: Daftar Berkas & Panduan Eksekusi (*How to Run*)](#bagian-7-daftar-berkas--panduan-eksekusi-how-to-run)

---

## BAGIAN 1: IDENTITAS & FOKUS UTAMA VERSI 2a20

### 1.1 Konsep Pemrograman yang Dipelajari
Pada **Versi 2a10** dan **Versi 2a11**, kode kasir telah memecah bagian tampilan ke dalam prosedur (`void`) tanpa maupun dengan parameter. Namun, operasi aritmetika (`harga * kuantitas`, `uangBayar - totalTagihan`) masih ditulis mentah di dalam `main()` dan jejak waktu masih tercampur dengan alur utama.

**Versi 2a20** memperkenalkan **Fungsi Berpenilai Kembali (*Function with Return Value*)** dengan fokus pembelajaran berikut:
* **Pemisahan Prosedur vs Fungsi Berpenilai Kembali:**
  * **Prosedur (`void` / `Unit` / `None`):** Dipakai khusus untuk aksi efek samping ke terminal (*side-effect*), seperti `tampilkanHeaderProgram()`, `cetakGarisPemisah()`, `tampilkanEtalase()`, `cetakLaporanRekapitulasi()`, dan `tampilkanFooterProgram()`.
  * **Fungsi Berpenilai Kembali (`return`):** Dipakai untuk komputasi murni (*Pure Function*) dan penyedia data:
    * `hitungSubtotal(harga, kuantitas)` $\rightarrow$ mengembalikan hasil perkalian bertipe bilangan bulat (`int` / `number`).
    * `hitungKembalian(totalTagihan, uangBayar)` $\rightarrow$ mengembalikan selisih uang bayar terhadap total tagihan.
    * `dapatkanWaktuSistem()` $\rightarrow$ membaca jam sistem komputer dan mengembalikan teks berformat Indonesia `dd-mm-yyyy HH:mm:ss`.
* ***Clean Main Orchestrator*:** Fungsi `main()` tidak lagi menghitung perkalian subtotal atau pengurangan kembalian secara terbuka, melainkan mendelegasikannya ke fungsi modular dan berfokus mengatur siklus transaksi multi-pelanggan (`do-while` atau padanannya).
* **Penyarangan Fungsi (*Nested Function Invocation*):** Nilai kembalian sebuah fungsi dapat langsung dikirim menjadi argumen fungsi/prosedur lain, misalnya memanggil `dapatkanWaktuSistem()` langsung saat memanggil `cetakLaporanRekapitulasi(...)`.
* **Kemudahan Uji Unit Terisolasi (*Testability*):** Karena `hitungSubtotal()` dan `hitungKembalian()` bersifat deterministik dan bebas efek samping I/O, keduanya dapat diuji secara terpisah tanpa menjalankan seluruh menu kasir.

### 1.2 Perbandingan Ringkas Prosedur vs Fungsi Berpenilai Kembali
| Aspek Pembeda | Prosedur (*Procedure*) | Fungsi Berpenilai Kembali (*Function*) |
| :--- | :--- | :--- |
| **Tipe Kembalian** | `void` (C++, Java, C#, Dart, TS, PHP), `Unit` (Kotlin), `None` (Python), atau tanpa `return` (JS) | Tipe data konkret (`int`, `string`/`String`, `number`) |
| **Kata Kunci `return`** | Opsional (hanya untuk keluar lebih awal tanpa nilai) | **Wajib** mengembalikan nilai hasil melalui `return` |
| **Tujuan Utama** | Mencetak tampilan/laporan ke terminal (efek samping) | Mengolah parameter masukan dan mengembalikan satu nilai |
| **Dapat Disarangkan?** | Tidak dapat dijadikan argumen fungsi lain | Dapat langsung disarangkan ke pemanggilan fungsi/prosedur lain |

---

## BAGIAN 2: KARAKTERISTIK DATA YANG DISIMPAN & METODE *MISSING CODE*

### 2.1 Komposisi Data Contoh Dosen (4 Barang Acak)
Sesuai **Metode *Missing Code***, seluruh 9 implementasi contoh dosen menggunakan studi kasus yang sama persis (*Warung Makmur Jaya*) dengan **tepat 4 produk acak** (gabungan nomor urut ganjil dan genap, non-sekuensial) yang disimpan dalam **4 array/list 1-dimensi paralel** (`kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`):

| No Urut Tampil | Kode SKU | Nama Barang | Kategori | Harga Satuan | Asal Nomor Master (20 Item) |
| :-: | :---: | :--- | :--- | -: | :-: |
| 1 | `BRG03` | Minyak Goreng Sawit | Sembako | Rp 35.000 | No. 3 (Ganjil) |
| 2 | `BRG14` | Deterjen Bubuk Bersih | Perlengkapan | Rp 19.500 | No. 14 (Genap) |
| 3 | `BRG07` | Teh Celup Melati | Minuman | Rp 8.000 | No. 7 (Ganjil) |
| 4 | `BRG20` | Air Mineral Galon | Minuman | Rp 20.000 | No. 20 (Genap) |

*Catatan: Pada versi contoh dosen, `JUMLAH_MASTER` (atau `jumlahMaster` di Dart) bernilai `4` dan kapasitas keranjang sementara per sesi (`MAX_KERANJANG` / `maxKeranjang`) dibatasi `20` item.*

### 2.2 Tujuan Pembatasan Data & Atribut yang Sengaja Dihilangkan
1. **Pembatasan 4 Barang:** Contoh dosen hanya menampilkan 4 produk agar mahasiswa tidak sekadar menyalin kode, melainkan berlatih memperluas seluruh array paralel menjadi **tepat 10 produk acak** dari tabel inventaris master (4 produk dosen + 6 produk pilihan bebas).
2. **Penghilangan 2 Atribut Inventaris:** Atribut **Stok Gudang** (`int`) dan **Satuan Ukuran** (`string`) sengaja dihilangkan pada program contoh agar mahasiswa menganalisis sendiri tipe data yang tepat dan menambahkannya dengan akhiran `_NPM`.
3. **Subprogram Lanjutan untuk Tugas Mandiri:** Fitur diskon transaksi berbasis digit NPM, pemformatan titik ribuan `"Rp xx.xxx"`, audit stok kritis, prosedur reset keranjang, serta prosedur cetak struk belanja tersendiri sengaja diserahkan sebagai tugas modifikasi mahasiswa (lihat [Bagian 4](#bagian-4-pusat-rangkuman-tugas-modifikasi-mahasiswa)).

---

## BAGIAN 3: KOMPARASI SINTAKS & PUSTAKA PERDANA LINTAS 9 BAHASA

### 3.1 Perbandingan Deklarasi Fungsi, Prosedur, & Standar Penamaan (9 Bahasa)
Tabel berikut merangkum sintaks aktual yang digunakan di seluruh 9 berkas kode sumber `Program_Kasir_2a20`:

| Bahasa | Deklarasi Fungsi `hitungSubtotal` | Penanda Prosedur | Standar Penamaan Resmi (*Naming Convention*) |
| :--- | :--- | :--- | :--- |
| **C++** | `int hitungSubtotal(int harga, int kuantitas)` | `void` | **C++ Core Guidelines:** `camelCase` untuk fungsi/variabel, `UPPER_SNAKE_CASE` untuk konstanta. |
| **Java** | `public static int hitungSubtotal(int harga, int kuantitas)` | `public static void` | **Oracle Java Code Conventions:** `PascalCase` untuk `class`, `camelCase` untuk method/variabel, `UPPER_SNAKE_CASE` untuk `static final`. |
| **Kotlin** | `fun hitungSubtotal(harga: Int, kuantitas: Int): Int` | `Unit` *(implisit)* | **JetBrains Kotlin Conventions:** `camelCase` untuk fungsi/`val`/`var`, `UPPER_SNAKE_CASE` untuk konstanta batas. |
| **C#** | `static int HitungSubtotal(int harga, int kuantitas)` | `static void` | **Microsoft .NET Guidelines:** `PascalCase` untuk `class` & method (`HitungSubtotal`, `TampilkanEtalase`), `camelCase` untuk variabel lokal/parameter. |
| **Dart** | `int hitungSubtotal(int harga, int kuantitas)` | `void` | **Effective Dart:** `lowerCamelCase` untuk fungsi, variabel, parameter, dan konstanta (`jumlahMaster`, `maxKeranjang`). |
| **TypeScript** | `function hitungSubtotal(harga: number, kuantitas: number): number` | `: void` | **TypeScript Style Guide:** `camelCase` untuk fungsi/variabel, `UPPER_SNAKE_CASE` untuk konstanta tetap. |
| **JavaScript** | `function hitungSubtotal(harga, kuantitas)` | Tanpa `return` *(mengembalikan `undefined`)* | **Airbnb / MDN JS Style Guide:** `camelCase` untuk fungsi/variabel, `UPPER_SNAKE_CASE` untuk konstanta tetap. |
| **Python** | `def hitungSubtotal(harga: int, kuantitas: int) -> int:` | `-> None` | **PEP 8:** `snake_case` untuk variabel/helper lokal (`qty_beli`, `bacaInteger` / `jalankanSesiTransaksi` memakai kontrak `camelCase`), `UPPER_SNAKE_CASE` untuk konstanta modul. |
| **PHP** | `function hitungSubtotal(int $harga, int $kuantitas): int` | `: void` | **PHP-FIG PSR-1 / PSR-12:** `camelCase` untuk fungsi dan `$variabel`, `UPPER_SNAKE_CASE` untuk `const` global. |

*Catatan Kontrak Proyek: Pada seluruh bahasa, variabel konstanta identitas wajib (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) diseragamkan menggunakan `camelCase` (atau `$camelCase` di PHP) agar konsisten lintas 9 bahasa.*

### 3.2 Perbandingan Pustaka Waktu Sistem, Pemformatan Kolom, & Utilitas Input
Berikut adalah pustaka, fungsi bawaan, dan mekanisme I/O defensif yang **benar-benar digunakan** pada ke-9 implementasi `Program_Kasir_2a20`:

| Bahasa | Pustaka & Fungsi Waktu Sistem (`dapatkanWaktuSistem`) | Pemformatan Kolom Tabel & Pengulangan Garis | Utilitas Input Defensif & Penanganan EOF/Galat |
| :--- | :--- | :--- | :--- |
| **C++** | `<ctime>`: `time(nullptr)` + `localtime(&waktuSekarang)` (`tm_mon + 1`, `tm_year + 1900`), dirangkai ke `<sstream>` (`std::ostringstream`) agar `setfill('0')` tidak bocor. | `<iomanip>`: `left`/`right`, `setw(N)`, lalu reset `cout << left << setfill(' ');`; loop `for` di `cetakGarisPemisah`. | `std::cin >> ...` untuk input bilangan bulat + `while` *menu guarding*. |
| **Java** | `java.time.LocalDateTime.now()` + `java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")`. | `String.format(Locale.ROOT, "%-4s...", ...)` (stateless) & `String.valueOf(karakter).repeat(panjang)`. | `java.util.Scanner` lewat helper `bacaAngka(Scanner)` memakai `hasNextInt()`, `nextInt()`, `System.exit(1)`, dan `inputScanner.close()`. |
| **Kotlin** | `java.time.LocalDateTime.now()` + `java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")`. | `.padEnd(N)` (rata kiri), `.padStart(N)` (rata kanan), & `karakter.toString().repeat(panjang)`. | Helper `bacaAngka(ArrayDeque<String>)` memakai `readlnOrNull()`, `toIntOrNull()`, dan `kotlin.system.exitProcess(1)`. |
| **C#** | `System.DateTime.Now.ToString("dd-MM-yyyy HH:mm:ss", CultureInfo.InvariantCulture)` (kompatibel C# 5). | `string.Format(CultureInfo.InvariantCulture, "{0,-4}...", ...)` & `new string(karakter, panjang)`. | Helper `BacaAngka(Queue<string>)` memakai `Console.ReadLine()`, `int.TryParse(..., NumberStyles.Integer, CultureInfo.InvariantCulture, out nilai)`, dan `Environment.Exit(1)`. |
| **Dart** | `DateTime.now()` (`dart:core` bawaan), mengambil `.day`, `.month`, `.year`, `.hour`, `.minute`, `.second` lalu `.padLeft(2, '0')` / `.padLeft(4, '0')`. | `.padRight(N)`, `.padLeft(N)`, & `karakter * panjang`. | `dart:io`: helper `bacaInput()` memakai `stdout.write()`, `stdin.readLineSync()`, `stderr.writeln()`, `exit(1)`, serta `int.tryParse(...) ?? 0` / `-1` di dalam `try-catch`. |
| **TypeScript** | `new Date()` mengambil `getDate()`, `getMonth() + 1`, `getFullYear()`, `getHours()`, `getMinutes()`, `getSeconds()` dengan `String(...).padStart(2, "0")`. | `.padEnd(N)`, `.padStart(N)`, & `karakter.repeat(panjang)`. | `import * as readline from "node:readline";` + `rl[Symbol.asyncIterator]()` di `async function inputPrompt()`, `Number.parseInt(..., 10)`, `rl.close()`, dan `main().catch(...)` dengan `process.exitCode = 1`. |
| **JavaScript** | `new Date()` mengambil `getDate()`, `getMonth() + 1`, `getFullYear()`, `getHours()`, `getMinutes()`, `getSeconds()` dengan `String(...).padStart(2, "0")`. | `.padEnd(N)`, `.padStart(N)`, & `karakter.repeat(panjang)`. | `require("node:readline")` + `rl[Symbol.asyncIterator]()` di `async function inputPrompt()`, `Number.parseInt(..., 10)`, `rl.close()`, dan `main().catch(...)` dengan `process.exitCode = 1`. |
| **Python** | `from datetime import datetime`: `datetime.now().strftime("%d-%m-%Y %H:%M:%S")`. | `f-string` (`f"{teks:<26}"`, `f"{angka:>8}"`) & `karakter * panjang`. | `import sys`: helper `bacaInteger(token_buffer)` memakai `sys.stdin.readline()`, `int()`, `ValueError`, `EOFError`, `sys.stderr`, dan `sys.exit(1)`. Sesi diekstrak ke `jalankanSesiTransaksi()`. |
| **PHP** | `date_default_timezone_set('Asia/Jakarta');` lalu `date('d-m-Y H:i:s')` (`declare(strict_types=1);`). | `sprintf("%-4s...", ...)` & `str_repeat($karakter, $panjang)`. | Helper `bacaInteger(array &$tokenBuffer)` memakai `fgets(STDIN)`, `preg_split()`, `filter_var(..., FILTER_VALIDATE_INT)`, `fwrite(STDERR, ...)`, dan `exit(1)`. Sesi diekstrak ke `jalankanSesiTransaksi()`. |

### 3.3 Panduan Praktis & *Common Pitfalls* Fitur Baru
1. **Perbedaan Indeks Bulan (`0` vs `1`) dan Tahun (`1900` vs Penuh):**
   * Pada **C++** (`struct tm`), `tm_mon` bernilai `0..11` (wajib `+ 1`) dan `tm_year` dihitung sejak `1900` (wajib `+ 1900`).
   * Pada **JavaScript / TypeScript** (`Date`), `getMonth()` bernilai `0..11` (wajib `+ 1`), sedangkan `getFullYear()` sudah 4 digit penuh.
   * Pada **Java, Kotlin, C#, Dart, Python, PHP**, bulan dan tahun sudah memakai angka kalender riil (`1..12` dan `2026`).
2. **Kepekaan Huruf Kapital Pola Tanggal-Waktu:**
   * Di **Java, Kotlin, dan C#**, bulan wajib ditulis `MM` (`dd-MM-yyyy HH:mm:ss`), bukan `mm` (yang berarti menit).
   * Di **Python**, bulan ditulis `%m` dan menit ditulis `%M` (`"%d-%m-%Y %H:%M:%S"`).
   * Di **PHP**, formatnya adalah `'d-m-Y H:i:s'` (didahului `date_default_timezone_set('Asia/Jakarta')` agar tidak jatuh ke UTC bawaan `php.ini`).
3. **Isolasi State Pemformatan Teks:**
   * Di **C++**, `std::setfill('0')` menempel permanen pada stream jika dipakai di `std::cout`; gunakan `std::ostringstream` lokal di `dapatkanWaktuSistem()` dan kembalikan `cout << left << setfill(' ')` setelah mencetak tabel.
4. **Kompatibilitas Sintaks C# 5 (`csc`) & Penutupan Handle Node.js:**
   * Implementasi **C#** sengaja menghindari interpolasi `$"..."`, expression body `=>`, dan inline `out int` agar tetap dapat dikompilasi bersih oleh compiler klasik `csc` (.NET Framework 4.8).
   * Implementasi **TypeScript & JavaScript** memakai `rl.close()` baik di akhir `main()` maupun di dalam `main().catch(...)` agar proses Node.js tidak menggantung (*hang*) ketika terjadi EOF atau error.

---

## BAGIAN 4: PUSAT RANGKUMAN TUGAS MODIFIKASI MAHASISWA

Mahasiswa **wajib** melengkapi program contoh dosen menjadi versi penuh sesuai spesifikasi di dokumen soal (`Soal_Program_Kasir_2a20.md` Bab 6):

| Kode Tugas | Komponen / Subprogram | Ketentuan & Spesifikasi Implementasi Wajib |
| :---: | :--- | :--- |
| **6.B.1** | **Master Etalase 10 Produk** | Pertahankan 4 barang dosen (`BRG03`, `BRG14`, `BRG07`, `BRG20`) dan tambahkan **6 barang pilihan bebas** dari tabel master 20 produk (susunan acak non-sekuensial). |
| **6.B.2** | **Atribut Hilang (`_NPM`)** | Lengkapi 2 array paralel berakhiran `_NPM`: `stokGudang_NPM[]` (bertipe bilangan bulat `int`) dan `satuanBarang_NPM[]` (bertipe teks `string`). |
| **6.B.3** | `tampilkanEtalase_NPM(...)` | Ubah tampilan katalog menjadi **7 kolom rapi**: `No`, `Kode`, `Nama`, `Kategori`, `Stok`, `Satuan`, `Harga Satuan`. |
| **6.B.4** | `hitungDiskonTransaksi_NPM(totalKotor, npmMahasiswa)` | Fungsi berpenilai kembali (`int`) untuk diskon bila `totalKotor >= 100000`: **5%** jika digit terakhir NPM **GANJIL**, **10%** jika **GENAP**, dan `0` jika di bawah Rp 100.000. |
| **6.B.5** | `hitungTotalTagihan_NPM(totalKotor, nilaiDiskon)` | Fungsi berpenilai kembali (`int`) yang mengembalikan tagihan bersih (`totalKotor - nilaiDiskon`). |
| **6.B.6** | `formatRupiah_NPM(nominal)` | Fungsi berpenilai kembali (`string`) yang memformat angka bulat ke format mata uang Rupiah bertitik ribuan (contoh: `75000` $\rightarrow$ `"Rp 75.000"`). Wajib dipakai pada seluruh tampilan uang nota dan rekapitulasi. |
| **6.B.7** | `cetakStrukBelanja_NPM(...)` | Prosedur (`void`) khusus untuk mencetak nota belanja konsumen lengkap (memakai `formatRupiah_NPM`, waktu `dd-mm-yyyy HH:mm:ss`, kebijakan retur 1x24 jam, dan info layanan antar). |
| **6.B.8** | `peringatanStokKritis_NPM(...)` | Prosedur (`void`) audit stok di awal program yang memberi peringatan jika stok produk $\le 10$ unit. |
| **6.B.9** | `resetKeranjang_NPM(...)` | Prosedur (`void`) untuk mengosongkan buffer keranjang (`jumlahItem = 0`) sebelum sesi pelanggan berikutnya dimulai. |

**Ketentuan Tambahan & Batasan Ketat:**
* **Watermarking Identitas:** Ganti biodata contoh dengan **Kelas**, **NPM**, dan **Nama Lengkap** Anda sendiri pada **Header** dan **Footer** output terminal.
* **Suffix Anti-Copas (`_NPM`):** Seluruh variabel, array, fungsi, dan prosedur baru buatan mahasiswa **wajib** berakhiran `_NPM` masing-masing (contoh: `stokGudang_22081010099`, `formatRupiah_22081010099`).
* **Format Nama Berkas:** `Program_Kasir_2a20_<NPM>.<ekstensi>`.
* **Larangan Teknologi:** **Dilarang** membuat `class`/`object` kustom (OOP) atau operasi berkas (**File I/O**); seluruh perhitungan finansial di `main()` wajib memanggil fungsi modular (tidak boleh rumus mentah di `main()`).

---

## BAGIAN 5: KONTEKS ROADMAP & GAMBARAN FITUR MASA DEPAN

Posisi **Versi 2a20** berada pada fase pemantapan pemrograman prosedural modular sebelum memasuki abstraksi kelas PBO:

1. **Versi Sebelumnya (Fondasi yang Sudah Dilalui):**
   * `1a` – `1d30`: Variabel primitif sekuensial, array 1D/2D, percabangan `if`/`switch`, hingga perulangan `for`/`while`/`do-while` untuk sesi kasir multi-pelanggan.
   * `2a10` & `2a11`: Dekomposisi prosedur murni (`void`) tanpa parameter dan dengan pelewatan parameter array.
2. **Versi Saat Ini (`2a20`):**
   * Pengenalan **Fungsi Berpenilai Kembali** (`hitungSubtotal`, `hitungKembalian`, `dapatkanWaktuSistem`) untuk komputasi murni dan waktu sistem.
3. **Fitur yang Sengaja BELUM Ada di 2a20 (Hadir di Versi Berikutnya):**
   * **`2a21` (Fungsi Predikat Boolean):** Pemisahan logika validasi ke fungsi predikat bertipe boolean (`isUangKurang()`, `isMenuValid()`, `isStokCukup()`).
   * **`2a30` & `2a40`:** Orkestrasi kasir modular terpadu serta pengurangan/pembatalan stok dinamis di RAM.
   * **Seri `2b` (`2b10` – `2b40`):** Operasi Berkas (**File I/O**) untuk membaca katalog master `katalog.csv`, menyimpan riwayat transaksi ke CSV/TXT, membaca `config.txt`, dan memperbarui stok permanen.
   * **Seri `3a` – `3d` (PBO Murni):** Membungkus data ke dalam `Class Barang`, `Class Transaksi`, `Class Kasir`, pola Repository/DAO/SQLite (`3b`), Pewarisan/Polimorfisme/Interface (`3c`), serta *Exception Handling* terstruktur (`3d`).
   * **Seri `4a` (GUI Berbasis MVC):** Pemisahan *Model-View-Controller* dengan framework UI resmi masing-masing bahasa (Qt, JavaFX, WPF/.NET MAUI/Blazor, CustomTkinter/PyQt/Flet, Laravel/MVC Native, React/Electron, Jetpack Compose, Flutter).

---

## BAGIAN 6: POIN PENTING TRANSISI PBO

Agar pemahaman tidak rancu saat kelak masuk ke **Seri 3a (PBO Murni)**, perhatikan dua jembatan konseptual berikut:

### 6.1 Evolusi Terminologi: Prosedural $\rightarrow$ PBO
| Konsep di Versi 2a20 (Prosedural Modular) | Evolusi di Seri 3a+ (PBO Murni) | Penjelasan Singkat |
| :--- | :--- | :--- |
| **Variabel / Array Paralel** (`kodeBarang`, `namaBarang`, `hargaBarang`) | **Atribut / Field / Property** di dalam `Class Barang` | Data yang semula terpisah dalam banyak array paralel kelak dibungkus menjadi properti milik satu objek barang. |
| **Prosedur & Fungsi Bebas** (`tampilkanEtalase`, `hitungSubtotal`) | **Method** milik sebuah Class (`Barang`, `Transaksi`, `Kasir`) | Subprogram yang semula berdiri independen kelak menjadi perilaku (*behavior*) yang melekat pada objek. |
| **Pemanggilan Berbasis Parameter** | **Enkapsulasi & Interaksi Antar-Objek** | Objek mengelola datanya sendiri dan berinteraksi melalui method publik. |

### 6.2 Klarifikasi Struktur Sintaks vs Paradigma Murni
* **Java (`public class Program_Kasir_2a20`) & C# (`class Program_Kasir_2a20`):** Secara sintaks, Java dan C# **mewajibkan** seluruh kode berada di dalam `class`. Namun pada Versi 2a20, **kita BELUM menerapkan PBO** karena belum ada pembuatan objek/instansiasi (`new Program_Kasir_2a20()`). Seluruh subprogram memakai kata kunci `static`, sehingga cara kerjanya identik dengan prosedur/fungsi bebas pada paradigma prosedural.
* **C++, Kotlin, Dart, TypeScript, JavaScript, Python, & PHP:** Ketujuh bahasa ini mengizinkan penulisan fungsi dan prosedur langsung di tingkat teratas (*top-level functions*) tanpa pembungkus `class`.

---

## BAGIAN 7: DAFTAR BERKAS & PANDUAN EKSEKUSI (*HOW TO RUN*)

### 7.1 Daftar Berkas di Dalam Folder
* **Kode Sumber Contoh Dosen (9 Bahasa):**
  * `Program_Kasir_2a20.cpp` (C++)
  * `Program_Kasir_2a20.java` (Java)
  * `Program_Kasir_2a20.kt` (Kotlin)
  * `Program_Kasir_2a20.cs` (C#)
  * `Program_Kasir_2a20.dart` (Dart)
  * `Program_Kasir_2a20.ts` (TypeScript)
  * `Program_Kasir_2a20.js` (JavaScript)
  * `Program_Kasir_2a20.py` (Python)
  * `Program_Kasir_2a20.php` (PHP)
* **Dokumen Spesifikasi Soal:** `Soal_Program_Kasir_2a20.md` dan `Soal_Program_Kasir_2a20.txt`

### 7.2 Perintah Kompilasi & Eksekusi Terminal (9 Bahasa)
Jalankan perintah berikut dari dalam direktori tempat berkas kode sumber berada:

| Bahasa | Berkas | Perintah Terminal Kompilasi & Eksekusi |
| :--- | :--- | :--- |
| **C++** | `Program_Kasir_2a20.cpp` | `g++ -o Program_Kasir_2a20 Program_Kasir_2a20.cpp && ./Program_Kasir_2a20` |
| **Java** | `Program_Kasir_2a20.java` | `javac Program_Kasir_2a20.java && java Program_Kasir_2a20` |
| **Kotlin** | `Program_Kasir_2a20.kt` | `kotlinc Program_Kasir_2a20.kt -include-runtime -d Program_Kasir_2a20.jar && java -jar Program_Kasir_2a20.jar` |
| **C#** | `Program_Kasir_2a20.cs` | `csc Program_Kasir_2a20.cs && ./Program_Kasir_2a20.exe` |
| **Dart** | `Program_Kasir_2a20.dart` | `dart run Program_Kasir_2a20.dart` |
| **TypeScript** | `Program_Kasir_2a20.ts` | `npx tsx Program_Kasir_2a20.ts` |
| **JavaScript** | `Program_Kasir_2a20.js` | `node Program_Kasir_2a20.js` |
| **Python** | `Program_Kasir_2a20.py` | `python Program_Kasir_2a20.py` |
| **PHP** | `Program_Kasir_2a20.php` | `php Program_Kasir_2a20.php` |

---
*Dokumentasi Modul Praktikum PBO 2026/2027 — Program Kasir Warung Makmur Jaya (Versi 2a20)*
