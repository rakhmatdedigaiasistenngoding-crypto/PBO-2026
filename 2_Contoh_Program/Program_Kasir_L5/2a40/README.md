# DOKUMENTASI MODUL PROGRAM KASIR WARUNG MAKMUR JAYA - VERSI 2a40

**Tema Pembelajaran:** Manajemen Stok Dinamis di RAM (*In-Memory State Mutation*), *Defensive Stock Guarding* (`isStokCukup`), *Two-Phase Commit* (`kurangiStokMaster`), & *Clean Main Architecture* ($\le 35$ Baris)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Prosedural Modular (Penutup Seri 2a Menuju File I/O & PBO)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis:** 16-11-2026  
**Lokasi Studi Kasus:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi 2a40

* **Nama Modul**        : `Program_Kasir_2a40`
* **Paradigma**         : Pemrograman Prosedural Modular Lanjutan di Memori Utama / RAM (BELUM menerapkan Class/Object PBO murni dan BELUM menggunakan operasi berkas / File I/O)
* **Bahasa Tercover**   : C++, Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, dan PHP (9 Bahasa)
* **Identitas Template**: Pengembang `Rakhmat Dedi G` | Contoh Kasir/Mahasiswa `Budi Santoso` (`NPM: 22081010099`, `Kelas: IF-26-PBO`)

### Evolusi & Fokus Konsep Pemrograman dari Versi 2a30 ke Versi 2a40

Pada **Versi 2a30**, fungsi utama (`main`) telah dipangkas menjadi *Clean Main* dengan mendelegasikan satu siklus transaksi pelanggan ke `layaniTransaksiPelanggan()`. Namun, stok barang pada Versi 2a30 masih bersifat statis (tidak berkurang antar-sesi dan belum memiliki penjaga batas stok).

Pada **Versi 2a40**, fokus pembelajaran diarahkan pada **manajemen mutasi data (*state mutation*) di memori kerja (RAM)**:

1. **Manajemen Stok Dinamis di RAM (*In-Memory State Mutation*)**:
   - Menambahkan array/list paralel `stokBarang` (`stok_barang` di Python) yang menyimpan jumlah stok fisik produk di RAM dan berubah secara *real-time* antar-sesi pelanggan.
2. ***Defensive Stock Guarding* (*Overselling Prevention*)**:
   - Memperkenalkan fungsi predikat `isStokCukup(stokTersedia, kuantitasBeli)` (`is_stok_cukup` di Python) untuk menolak pesanan yang melebihi stok fisik di etalase.
   - Menghitung stok efektif yang tersedia dengan memperhitungkan unit barang yang sudah masuk ke buffer keranjang pada sesi aktif (`stok[idx] - qtyDiKeranjang`).
3. **Pola *Two-Phase Commit in RAM* via `kurangiStokMaster(...)`**:
   - ***Check Phase***: Saat konsumen memilih barang, stok master di RAM belum dikurangi; hanya ketersediaannya yang divalidasi lalu dicatat ke buffer keranjang lokal.
   - ***Commit Phase***: Pengurangan stok master secara *in-place* via `kurangiStokMaster(...)` (`kurangi_stok_master` di Python) hanya dieksekusi setelah pembayaran tunai dinyatakan lunas (`!isUangKurang(...)`).
4. **Audit Sisa Stok Akhir Shift (`BATAS_STOK_KRITIS = 10`)**:
   - Prosedur `cetakLaporanRekapitulasi(...)` (`cetak_laporan_rekapitulasi` di Python) menampilkan sisa stok seluruh produk master di akhir shift serta menandai produk dengan stok $\le 10$ unit sebagai `[STATUS: STOK KRITIS!]`.
5. **Arsitektur *Clean Main* ($\le 35$ Baris) & Input Guarding Anti-EOF/Non-Numerik**:
   - Titik masuk `main()` / `Main()` dijaga tetap ringkas ($\le 35$ baris) di seluruh 9 bahasa, dilengkapi pembantu `bacaAngkaAman(...)` (`baca_angka_aman` di Python) agar program kebal terhadap masukan huruf maupun kondisi stream *End-of-File* (EOF).

---

## 2. Karakteristik Data yang Disimpan & *The Missing Code Method*

### A. Data Inventaris Master Contoh (Baseline Dosen)

Program acuan dosen di dalam folder ini menyimpan **tepat 4 produk master** dengan komposisi acak non-sekuensial (gabungan nomor urut ganjil dan genap dari tabel 20 produk master), masing-masing direpresentasikan dengan **5 atribut array/list paralel**:

| No | Kode (`kodeBarang`) | Nama Produk (`namaBarang`) | Kategori (`kategoriBarang`) | Harga (`hargaBarang`) | Stok Awal (`stokBarang`) |
| :-: | :---: | :--- | :--- | :---: | :---: |
| 1 | `BRG04` | Minyak Goreng Kelapa 1 L | Sembako | `28500` (Rp 28.500) | `15` |
| 2 | `BRG19` | Kecap Manis Botol 275 ml | Bumbu Dapur | `13000` (Rp 13.000) | `30` |
| 3 | `BRG10` | Biskuit Gandum Kaleng | Makanan Ringan | `27000` (Rp 27.000) | `12` |
| 4 | `BRG13` | Mie Instan Kuah Soto 80 g | Makanan Cepat Saji | `3500` (Rp 3.500) | `85` |

> *(Catatan: Di Python, kelima variabel array/list di atas ditulis menggunakan gaya PEP 8 `snake_case`: `kode_barang`, `nama_barang`, `kategori_barang`, `harga_barang`, dan `stok_barang`.)*

### B. Struktur Buffer Keranjang Lokal & Konstanta Global

* **Buffer Keranjang Sesi (`KAPASITAS_KERANJANG = 10`)**: Setiap sesi transaksi di `layaniTransaksiPelanggan(...)` mendeklarasikan 3 buffer paralel lokal yang otomatis bersih untuk setiap pelanggan baru: `keranjangIndeks`, `keranjangQty`, dan `keranjangSubtotal` (versi `snake_case` di Python).
* **Konstanta Batas Kritis**: `BATAS_STOK_KRITIS = 10` digunakan sebagai ambang batas penanda `[STATUS: STOK KRITIS!]` saat audit akhir shift.

### C. Tujuan Pembatasan Data (*The Missing Code Method*)

Program contoh sengaja **tidak menjawab 100% soal**:
1. **Hanya memuat 4 dari 10 produk target**: Mahasiswa harus memperluas etalase menjadi **10 produk acak** dari tabel 20 inventaris master toko.
2. **Atribut `satuan` sengaja dihilangkan**: Pada tabel etalase baseline hanya tampil 6 kolom (`No`, `Kode`, `Nama Produk`, `Kategori`, `Stok`, `Harga (Rp)`). Atribut **Satuan / Ukuran Produk** (`satuanBarang_NPM`) sengaja dihilangkan agar mahasiswa menganalisis tipe data teks (`string` / `String` / `str`) yang tepat dan menampilkannya pada etalase 7 kolom.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mahasiswa **diperbolehkan dan disarankan** menyalin kode tugas **Versi 2a30** yang telah dibuat sebelumnya (`Program_Kasir_2a30_<NPM>`) lalu merefaktornya menjadi `Program_Kasir_2a40_<NPM>.<ekstensi>`.

### A. Matriks Rincian Modifikasi Wajib (`MOD-2A40-01` s.d. `MOD-2A40-10`)

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Rincian Spesifikasi Wajib Mahasiswa |
| :---: | :--- | :--- | :--- |
| **MOD-2A40-01** | **Ekspansi Master Etalase** | Array/List 1D Paralel (10 Produk) | Pertahankan 4 produk contoh dosen dan tambahkan 6 produk bebas dari tabel 20 inventaris master menjadi tepat **10 produk aktif** di RAM. |
| **MOD-2A40-02** | **Satuan Ukuran Produk** | Array/List `satuanBarang_NPM` (`string`/`str`) | Tambahkan atribut satuan/ukuran produk (misal `"Botol 1 L"`, `"Kaleng 400 g"`, `"Karung 5 kg"`) yang sengaja dihilangkan di kode contoh. |
| **MOD-2A40-03** | **Tampilan Etalase 7 Kolom** | Prosedur `tampilkanEtalase_NPM(...)` | Modifikasi tabel etalase menjadi **7 kolom simetris**: `No`, `Kode`, `Nama Produk`, `Kategori`, `Stok`, `Satuan`, dan `Harga (Rp)`. |
| **MOD-2A40-04** | **Predikat Ketersediaan Stok** | Fungsi `isStokCukup_NPM(...)` (`bool`/`boolean`) | Kembalikan `true`/`True` jika `kuantitasBeli <= stokTersedia`; jika tidak cukup, tampilkan peringatan sisa stok tersedia. |
| **MOD-2A40-05** | **Pembatalan Item Keranjang** | Prosedur `batalkanItemKeranjang_NPM(...)` | Sediakan opsi bagi kasir untuk menghapus/membatalkan 1 item dari buffer keranjang belanja sebelum pembayaran tunai (*Void Cart Item*). |
| **MOD-2A40-06** | **Mutasi Stok Master di RAM** | Prosedur `kurangiStokMaster_NPM(...)` | Kurangi array/list stok master secara *in-place* (`stok[idx] -= qty`) hanya setelah pembayaran tunai lunas. |
| **MOD-2A40-07** | **Kalkulasi Diskon NPM** | Fungsi `hitungDiskonTransaksi_NPM(...)` (`int`) | Jika belanja kotor $\ge$ Rp 100.000: digit akhir NPM Ganjil mendapat diskon **5%**, NPM Genap mendapat diskon **10%**. Di bawah Rp 100.000 diskon `0`. |
| **MOD-2A40-08** | **Format Mata Uang Rupiah** | Fungsi `formatRupiah_NPM(...)` (`string`/`str`) | Ubah angka nominal menjadi format Rupiah bertitik ribuan (contoh: `28500` $\rightarrow$ `"Rp 28.500"`). |
| **MOD-2A40-09** | **Audit Stok Kritis Shift** | Prosedur `peringatanStokKritis_NPM(...)` | Tampilkan daftar produk dengan sisa stok $\le 10$ unit di awal program berjalan dan pada laporan rekapitulasi akhir shift. |
| **MOD-2A40-10** | **Arsitektur *Clean Main*** | Fungsi `main()` / `Main()` | Jaga panjang fungsi utama tetap ringkas (**$< 35$ baris kode**) tanpa logika detail keranjang di dalamnya. |

### B. Ketentuan Anti-Kecurangan & Batasan Ketat Pengerjaan

1. **Watermarking Identitas Terminal**: Wajib mengisi `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` agar tercetak pada **Header** (spanduk awal) dan **Footer** (penutup shift) keluaran terminal.
2. **Penamaan Variabel & Subprogram Unik (`_NPM`)**: Seluruh variabel/array baru dan subprogram modifikasi mahasiswa wajib diberi akhiran NPM (contoh: `satuanBarang_22081010099`, `isStokCukup_22081010099`).
3. **Penamaan Berkas Tugas**: `Program_Kasir_2a40_<NPM>.<ekstensi>` (contoh: `Program_Kasir_2a40_22081010099.cpp`, `Program_Kasir_2a40_22081010099.py`).
4. **Larangan Ketat Versi 2a40**:
   - **Dilarang** membuat `class`/objek PBO sendiri untuk data barang/transaksi (kecuali wrapper class wajib bahasa pada Java & C#).
   - **Dilarang** menggunakan operasi File I/O (`.csv`/`.txt`/database); seluruh manajemen stok murni beroperasi di RAM.
   - **Wajib** mempertahankan panjang fungsi `main()`/`Main()` di bawah batas **35 baris kode**.

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Versi **2a40** adalah **modul penutup Seri 2a (Modularisasi Prosedural di RAM)** dalam peta jalan evolusi Program Kasir Warung Makmur Jaya:

1. **Sudah Dikuasai hingga Versi 2a40**:
   - Seri 1a–1d: Variabel primitif sekuensial, array 1D/2D paralel, percabangan `if`/`switch`, perulangan `for`/`while`/`do-while` multi-sesi.
   - Seri 2a (`2a10`–`2a40`): Prosedur dekoratif, prosedur berparameter, fungsi bernilai kembali, predikat validasi boolean, *Clean Main Architecture*, serta mutasi state stok dinamis di RAM.
2. **Fitur yang Sengaja BELUM Ada & Akan Hadir di Versi Berikutnya**:
   - **Seri 2b (Operasi Berkas / File I/O & Persistensi Permanen)**:
     - `2b10`: Membaca katalog produk dari berkas eksternal `katalog.csv` (data tidak lagi *hardcoded* di kode sumber dan stok tersimpan meski program ditutup).
     - `2b20`–`2b30`: Mencatat riwayat transaksi ke `riwayat_transaksi.csv` (*append mode*), menghasilkan struk digital `struk_TRX001.txt`, dan mengaudit laporan keuangan otomatis dari CSV.
   - **Seri 3a (Pemrograman Berorientasi Objek / PBO Murni)**:
     - Membungkus data paralel ke dalam cetakan objek nyata: `class Barang`, `class Transaksi`, dan `class Kasir` lengkap dengan enkapsulasi dan konstruktor.
   - **Seri 3b (PBO Data Persistence)**:
     - Menerapkan *Repository Pattern* / DAO untuk membaca dan menyimpan objek `Barang` dan `Transaksi` ke berkas atau SQLite.
   - **Seri 4a (Antarmuka Grafis / GUI Berbasis Arsitektur MVC)**:
     - Menghubungkan Model PBO ke framework UI industri masing-masing bahasa: **Qt** (C++), **JavaFX** (Java), **Jetpack Compose** (Kotlin), **WPF / .NET MAUI / Blazor** (C#), **Flutter** (Dart), **React / Electron** (TypeScript & JavaScript), **CustomTkinter / PyQt / Flet** (Python), dan **Laravel / MVC Native** (PHP).

---

## 5. Komparasi Sintaks & Pustaka Perdana Lintas 9 Bahasa

Bagian ini membandingkan sintaks aktual yang digunakan di seluruh 9 berkas kode sumber `Program_Kasir_2a40` agar mahasiswa dapat mempelajari perbedaan karakteristik tiap bahasa secara *apple-to-apple*.

### A. Tabel Komparasi Mekanisme Inti Versi 2a40 (9 Bahasa)

| Bahasa | Predikat `isStokCukup` | Mutasi Stok RAM (`kurangiStokMaster`) | Input Defensif (`bacaAngkaAman`) & EOF | Pembagian Bulat Rata-rata | Format Struk 3 Digit (`TRX-...-001`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `bool isStokCukup(int stokTersedia, int kuantitasBeli)` | `void kurangiStokMaster(int stokMaster[], ...)` *(pointer decay tanpa `const`)* | `cin >> hasil`, `cin.eof()`, `cin.clear()`, `cin.ignore(numeric_limits<streamsize>::max(), '\n')` via `int& hasil, bool& isEof` | `totalOmset / totalPelanggan` | `right << setw(3) << setfill('0') << noPelanggan << setfill(' ') << left` |
| **Java** | `static boolean isStokCukup(int stokTersedia, int kuantitasBeli)` | `static void kurangiStokMaster(int[] stokMaster, ...)` *(heap array reference)* | `Scanner` (`hasNext()`, `hasNextInt()`, `nextInt()`, `next()`, `nextLine()`) dengan out-array `int[] hasil, boolean[] isEof` | `totalOmset / totalPelanggan` | `System.out.printf("...-%03d%n", ..., noPelanggan)` |
| **Kotlin** | `fun isStokCukup(stokTersedia: Int, kuantitasBeli: Int): Boolean` | `fun kurangiStokMaster(stokMaster: IntArray, ...)` *(referensi `IntArray` primitif JVM)* | `Scanner(System.`in`)` (`hasNext()`, `hasNextInt()`, `nextInt()`, `next()`, `nextLine()`) + `IntArray(1)`, `BooleanArray(1)` | `totalOmset / totalPelanggan` | `"...-%03d".format(..., noPelanggan)` |
| **C#** | `static bool isStokCukup(int stokTersedia, int kuantitasBeli)` | `static void kurangiStokMaster(int[] stokMaster, ...)` *(managed heap array reference)* | `Console.ReadLine()`, `Queue<string> bufferInput`, `int.TryParse(token, out hasil)` dengan parameter `out int hasil, out bool isEof` | `totalOmset / totalPelanggan` | `string.Format("...-{3:D3}", ..., noPelanggan)` |
| **Dart** | `bool isStokCukup(int stokTersedia, int kuantitasBeli)` | `void kurangiStokMaster(List<int> stokMaster, ...)` *(referensi objek `List<int>`)* | `stdout.write(prompt)`, `stdin.readLineSync()`, `int.tryParse(raw.trim())` mengembalikan Dart Record `({bool ok, bool isEof, int nilai})` | `totalOmset ~/ totalPelanggan` | `"$noPelanggan".padLeft(3, '0')` |
| **TypeScript** | `function isStokCukup(stokTersedia: number, kuantitasBeli: number): boolean` | `function kurangiStokMaster(stokMaster: number[], ...)` *(array mutable vs `readonly`)* | `async function bacaAngkaAman(...)` memakai `readline` `Symbol.asyncIterator`, regex `/^-?\d+$/`, `Number.parseInt(raw, 10)` | `Math.trunc(totalOmset / totalPelanggan)` | `String(noPelanggan).padStart(3, "0")` |
| **JavaScript** | `function isStokCukup(stokTersedia, kuantitasBeli)` | `function kurangiStokMaster(stokMaster, ...)` *(object reference array)* | `async function bacaAngkaAman(...)` memakai `readline` `Symbol.asyncIterator`, regex `/^-?\d+$/`, `Number.parseInt(raw, 10)` | `Math.trunc(totalOmset / totalPelanggan)` | `String(noPelanggan).padStart(3, "0")` |
| **Python** | `def is_stok_cukup(stok_tersedia: int, kuantitas_beli: int) -> bool:` | `def kurangi_stok_master(stok_master: list[int], ...) -> None:` *(referensi objek `list`)* | `input(prompt).strip()`, tangkap `EOFError` dan `ValueError` pada `int(raw)`, return `tuple[bool, int, bool]` | `total_omset // total_pelanggan` | `f"...-{no_pelanggan:03d}"` |
| **PHP** | `function isStokCukup(int $stokTersedia, int $kuantitasBeli): bool` | `function kurangiStokMaster(array &$stokMaster, ...): void` *(wajib simbol `&` by-reference)* | `fgets(STDIN)` (`=== false` untuk EOF), `preg_match('/^-?\d+$/', $trimmed)`, parameter referensi `int &$hasil, bool &$isEof` | `intdiv($totalOmset, $totalPelanggan)` | `printf("...-%03d\n", ..., $noPelanggan)` |

### B. Panduan Praktis Pustaka & Fitur Perdana (*First-Introduction Guide*)

| Bahasa | Pustaka / Fitur yang Digunakan | Fungsi & Alasan Pemilihan dalam Versi 2a40 |
| :--- | :--- | :--- |
| **C++** | `#include <limits>` & `numeric_limits<streamsize>::max()` | Membersihkan seluruh sisa baris input salah di buffer `cin` secara aman tanpa menebak angka kapasitas buffer. |
| **C++** | `setfill('0')` lalu `setfill(' ')` (`<iomanip>`) | Manipulator `setfill` di C++ menempel permanen pada `cout`; wajib di-reset ke spasi `' '` agar kolom sesi berikutnya tidak ikut tercetak nol di depan. |
| **Java** | `import java.util.Scanner;` & array 1-elemen (`int[]`, `boolean[]`) | `Scanner` membaca token stdin lintas tipe; array 1-elemen menyimulasikan *out-parameter* `int&` C++ secara prosedural tanpa membuat class baru. |
| **Kotlin** | `import java.util.Scanner`, `System.`in``, & `IntArray` | Backtick `` `in` `` wajib dipakai karena `in` adalah kata kunci Kotlin; `IntArray` langsung dikompilasi ke `int[]` primitif JVM tanpa overhead boxing. |
| **C#** | `System.Collections.Generic` (`Queue<string>`), `System.Text` (`UTF8Encoding(false)`), `out` C# 5 | `Queue<string>` meniru pembacaan bertoken `cin >>`; `new UTF8Encoding(false)` mencegah 3-byte BOM; variabel `out` dideklarasikan sebelum pemanggilan agar kompatibel dengan `csc.exe` (C# 5). |
| **Dart** | `import 'dart:io';` (`stdin`, `stdout`, `stderr`, `exit(1)`), Record, & `~/` | `stdin.readLineSync()` mengembalikan `null` saat EOF; Record `({bool ok, bool isEof, int nilai})` mengembalikan multi-nilai tanpa Class OOP; `~/` membagi bulat ke `int`. |
| **TypeScript** | `import * as readline from "readline"`, `readonly`, `try/finally`, `process.exitCode = 1` | `readonly` mengunci array yang tidak boleh dimutasi; `rl.close()` di `finally` dan `.catch(...)` mencegah proses Node.js hang saat error/selesai. |
| **JavaScript** | `require("readline")`, `Symbol.asyncIterator`, `Math.trunc`, `rl.close()` | Async iterator membaca baris stdin secara berurutan dengan `await`; regex `/^-?\d+$/` menolak string campuran seperti `"12abc"` yang biasanya lolos di `parseInt`. |
| **Python** | `import sys` (`sys.stderr`, `sys.exit(1)`), `EOFError`/`ValueError`, `//`, PEP 484 | Menangkap `EOFError` mencegah crash pada pipa stdin terpotong; `int(raw)` + `ValueError` menerima angka negatif (untuk uji uang kurang) sambil menolak huruf. |
| **PHP** | `declare(strict_types=1);`, `array &$stokMaster`, `fgets(STDIN)`, `preg_match`, `intdiv()` | Array PHP bersifat *Copy-on-Write*, sehingga `&` wajib dipasang pada `$stok` / `$stokMaster` agar mutasi stok di fungsi menembus kembali ke `main()`. |

---

## 6. Daftar Berkas & Panduan Eksekusi (*How to Run*)

### A. Daftar Berkas Kode Sumber & Spesifikasi Entry Point

Seluruh 9 implementasi berada di folder yang sama dan mematuhi batas **Clean Main ($\le 35$ baris)**:

| No | Nama Berkas | Bahasa & Versi / Runtime | Target UI (Seri 4a) | Fungsi Utama & Panjang |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `Program_Kasir_2a40.cpp` | C++ (GCC / MinGW `g++`) | Qt Framework | `int main()` — 30 baris |
| 2 | `Program_Kasir_2a40.java` | Java (OpenJDK 21 `javac`) | JavaFX | `public static void main(String[] args)` — 33 baris |
| 3 | `Program_Kasir_2a40.kt` | Kotlin 2.1.0 (JVM `kotlinc`) | Jetpack Compose | `fun main()` — 35 baris |
| 4 | `Program_Kasir_2a40.cs` | C# 5 (.NET Framework 4.8 `csc`) | WPF / .NET MAUI / Blazor | `static void Main()` — 35 baris |
| 5 | `Program_Kasir_2a40.dart` | Dart SDK (`dart run`) | Flutter | `void main()` — 34 baris |
| 6 | `Program_Kasir_2a40.ts` | TypeScript (`npx tsx`) | React + TS / Electron + TS | `async function main(): Promise<void>` — 33 baris |
| 7 | `Program_Kasir_2a40.js` | JavaScript (Node.js `node`) | React / Electron | `async function main()` — 33 baris |
| 8 | `Program_Kasir_2a40.py` | Python 3.12 (`python`) | CustomTkinter / PyQt / Flet | `def main() -> None:` — 26 baris |
| 9 | `Program_Kasir_2a40.php` | PHP 8.4 CLI (`php`) | Laravel / MVC Native | `function main(): void` — 31 baris |

### B. Perintah Terminal Kompilasi & Eksekusi

Jalankan perintah berikut dari dalam direktori yang menyimpan ke-9 berkas program:

```bash
# 1. C++ (GCC / MinGW)
g++ -std=c++11 -O2 Program_Kasir_2a40.cpp -o Program_Kasir_2a40.exe
./Program_Kasir_2a40.exe

# 2. Java (OpenJDK 21)
javac Program_Kasir_2a40.java
java Program_Kasir_2a40

# 3. Kotlin (Kotlin CLI 2.1.0)
kotlinc Program_Kasir_2a40.kt -include-runtime -d Program_Kasir_2a40.jar
java -jar Program_Kasir_2a40.jar

# 4. C# 5 (.NET Framework 4.8 csc)
csc /out:Program_Kasir_2a40.exe Program_Kasir_2a40.cs
./Program_Kasir_2a40.exe

# 5. Dart (Dart SDK)
dart run Program_Kasir_2a40.dart

# 6. TypeScript (Node.js via tsx)
npx tsx Program_Kasir_2a40.ts

# 7. JavaScript (Node.js)
node Program_Kasir_2a40.js

# 8. Python (Python 3.12)
python Program_Kasir_2a40.py

# 9. PHP (PHP 8.4 CLI)
php Program_Kasir_2a40.php
```

---

## 7. Poin Penting Transisi Menuju Pemrograman Berorientasi Objek (PBO)

Sebagai gerbang penutup Seri 2a sebelum masuk ke File I/O (Seri 2b) dan PBO murni (Seri 3a), mahasiswa perlu memahami tiga jembatan konseptual berikut:

### A. Transisi Terminologi: Prosedural $\rightarrow$ PBO

| Elemen pada Versi 2a40 (Prosedural Modular) | Evolusi pada Seri 3a (PBO Murni) | Peran Konseptual |
| :--- | :--- | :--- |
| Array paralel `kodeBarang`, `namaBarang`, `kategoriBarang`, `hargaBarang`, `stokBarang` | **Atribut / Field / Property** di dalam `class Barang` | Membungkus seluruh data milik satu produk agar tidak tercecer di 5–6 array terpisah. |
| Fungsi/prosedur bebas (`isStokCukup`, `kurangiStokMaster`, `hitungSubtotal`) | **Method** yang menempel pada `class Barang`, `class Transaksi`, atau `class Kasir` | Perilaku (*behavior*) menempel langsung pada objek yang memiliki datanya. |
| Buffer lokal keranjang & akumulator `totalPelangganDilayani`, `totalOmsetHarian` | Objek **Transaksi** & **Kasir** dengan konstruktor dan enkapsulasi (`private`/`public`) | Memisahkan tanggung jawab manajemen katalog, sesi belanja, dan laporan shift ke dalam objek mandiri. |

### B. Klarifikasi Struktur Bahasa vs Paradigma Murni

1. **Wrapper `class` di Java dan C# Bukan Berarti Sudah PBO**:
   - Java (`public class Program_Kasir_2a40`) dan C# (`class Program_Kasir_2a40`) secara sintaks mewajibkan setiap fungsi berada di dalam sebuah `class`.
   - Namun pada Versi 2a40, seluruh subprogram menggunakan modifier `static` dan dipanggil langsung tanpa instansiasi objek (`new Barang()`), sehingga paradigmanya tetap **prosedural modular**.
   - Sebaliknya, C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP mengizinkan fungsi *top-level* berdiri langsung tanpa pembungkus `class`.
2. **Jembatan Memori: Referensi Array sebagai Cikal Bakal Referensi Objek**:
   - Pada Versi 2a40, mahasiswa melihat bahwa mengubah `stokMaster[idx]` di `kurangiStokMaster()` langsung memutasi `stokBarang` milik `main()` melalui *pointer decay* (C++), referensi array/list di heap (Java, Kotlin, C#, Dart, JS, TS, Python), atau operator `&` (PHP).
   - Mekanisme *pass-by-reference / object reference* inilah yang pada Seri 3a menjadi fondasi bagaimana method sebuah objek memodifikasi atribut internalnya (`this.stok` / `self.stok`) secara konsisten di memori RAM.
