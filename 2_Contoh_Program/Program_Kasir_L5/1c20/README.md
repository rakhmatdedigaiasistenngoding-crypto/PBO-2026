# Program Kasir Warung "Makmur Jaya" — Versi 1c20

> **Seri Pembelajaran:** Pemrograman Prosedural Menuju PBO (Modul Percabangan Tingkat 4)  
> **Fokus Utama:** Percabangan Menu Pilihan Cepat via ID Angka (`switch - case - break - default` dan padanan lintas 9 bahasa)

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi Ini

* **Nama Program:** Program Kasir Warung "Makmur Jaya"
* **Versi Program:** `1c20`
* **Paradigma:** Pemrograman Prosedural (tanpa perulangan `for`/`while`/`do-while` dan tanpa Class/Object PBO murni).
* **Fokus Konsep yang Dipelajari:**
  1. **Percabangan Multi-Arah Diskrit (`switch - case - break - default`)**: Memilih produk menggunakan **Nomor Urut Menu** bertipe bilangan bulat (*integer*: `1`, `2`, `3`, ...), menggantikan pencocokan kode SKU teks (`"B002"`) via `if-else` dari seri `1c1`.
  2. **Alasan Teknis Penggunaan `switch` di Versi 1c20**: Pada seri `1c1`, `switch` tidak dipakai karena C++ menolak `std::string` di dalam ekspresi `switch`. Di versi `1c20`, masukan kasir berupa bilangan bulat sehingga seluruh 9 bahasa mendukung percabangan diskrit secara native (dan bahasa terkompilasi seperti C++, Java, Kotlin, dan C# dapat mengoptimalkannya menjadi *Jump Table* $O(1)$ / `tableswitch`).
  3. **Pemetaan Koordinat Nomor Menu ke Indeks Matriks**: Menghubungkan nomor urut menu (`1`-based) ke indeks baris matriks (`0`-based) dengan rumus:
     $$\text{indeksBaris} = \text{nomorMenu} - 1$$
     *(Contoh: Menu `1` memetakan ke baris indeks `0`, Menu `2` ke baris indeks `1`, dan Menu `3` ke baris indeks `2`.)*
  4. **Pencegahan *Fall-Through Bug* & Penanganan Defensif (`default`)**: Memastikan setiap cabang `case` pada bahasa berbasis `switch` ditutup dengan `break;` agar eksekusi tidak bocor ke cabang berikutnya, serta menyediakan blok `default:` (`else ->` di Kotlin, `case _:` di Python) untuk nomor menu di luar daftar.
  5. **Dua Simulasi Non-Interaktif Bawaan**:
     * **Simulasi 1 (Valid):** Kasir memilih nomor menu `2` (`Gula Pasir`, Rp 18.000) dan program menampilkan rincian produk.
     * **Simulasi 2 (Tidak Terdaftar):** Kasir memilih nomor menu `99` sehingga alur otomatis masuk ke jalur pengaman `default` / `else` / `case _:`.

---

## 2. Karakteristik Data yang Disimpan

Program contoh dosen tetap mempertahankan struktur **Matriks 2-Dimensi Homogen** dari Versi `1b1` dan hanya memuat **3 produk awal** (*The Missing Code Method*):

### A. Struktur Matriks pada Kode Contoh

| Matriks | Dimensi | Kolom yang Disimpan | Contoh Implementasi (C++ / JS / Python) |
| :--- | :---: | :--- | :--- |
| `barangString` / `barang_string` | `3 x 4` | `[0]` Kode SKU, `[1]` Nama Barang, `[2]` Merk, `[3]` Kategori | `{"B001", "Beras Maknyuss", "Maknyuss", "Sembako"}` |
| `barangInt` / `barang_int` | `3 x 1` | `[0]` Harga Satuan (Rp) | `{75000}`, `{18000}`, `{28000}` |

### B. Data 3 Produk Contoh Dosen

| No / Case | Indeks Baris | Kode SKU | Nama Barang | Merk | Kategori | Harga (Rp) |
| :---: | :---: | :---: | :--- | :--- | :--- | :---: |
| **1** | `0` | `B001` | Beras Maknyuss | Maknyuss | Sembako | 75000 |
| **2** | `1` | `B002` | Gula Pasir | Gulaku | Sembako | 18000 |
| **3** | `2` | `B003` | Telur Ayam (Kiloan) | (Tanpa Merk) | Sembako | 28000 |

### C. Tujuan Pembatasan (*The Missing Code Method*)

* Atribut **Ukuran** (teks, misal `"5kg"`, `"1kg"`) dan **Stok** (bilangan bulat, misal `10`, `20`, `15`) serta **Satuan** produk **sengaja dihilangkan** dari program contoh dosen.
* Tujuannya agar mahasiswa berlatih menganalisis struktur matriks 2D berdasarkan tipe data (teks vs angka), memperluas dimensi matriks secara mandiri, serta menambah cabang `case` tanpa menyalin mentah kode contoh.
* Identitas template bawaan pada seluruh berkas contoh (`namaPengembang = "Rakhmat Dedi G"`, `namaMahasiswa = "Budi Santoso"`, `npmMahasiswa = "22081010099"`, `kelasMahasiswa = "IF-26-PBO"`, `versiProgram = "Versi 1c20"`) disediakan sebagai templat watermarking yang wajib disesuaikan oleh mahasiswa saat mengerjakan tugas.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mahasiswa wajib memodifikasi program contoh sesuai spesifikasi pada `Soal_Program_Kasir_1c20.md` dengan rincian berikut:

1. **Perbesar Matriks Data Produk**:
   * Perluas `barangString` / `barang_string` dan `barangInt` / `barang_int` agar menampung minimal **7 produk** (atau hingga seluruh **20 produk** dari tabel master katalog Warung Makmur Jaya).
2. **Lengkapi Atribut yang Dihilangkan (*The Missing Code Method*)**:
   * Tambahkan atribut **Ukuran** (dan **Satuan** sesuai format rincian output soal) pada matriks teks, serta atribut **Stok** bertipe bilangan bulat pada matriks angka.
3. **Perluas Percabangan `switch - case` (atau Padanannya)**:
   * Tambahkan cabang untuk seluruh nomor menu baru (`case 4:` s.d. `case 7:` atau lebih) dengan pemetaan indeks `nomorMenu - 1`.
   * Pastikan setiap blok `case` pada C++, Java, C#, Dart, TypeScript, JavaScript, dan PHP ditutup dengan pernyataan `break;`.
4. **Pertahankan Jalur Pengaman `default`**:
   * Blok `default:` (atau `else ->` di Kotlin / `case _:` di Python) wajib mencetak pesan kesalahan yang informatif saat nomor menu di luar jangkauan.
5. **Jalankan 2 Simulasi Uji Coba**:
   * **Simulasi 1 (Berhasil):** Pilih nomor menu valid (misal `2` atau `5`) dan tampilkan rincian lengkap termasuk **Ukuran** dan **Stok**.
   * **Simulasi 2 (Gagal / Default):** Pilih nomor menu tidak terdaftar (misal `99`) untuk membuktikan jalur `default` berjalan.
6. **Watermarking Identitas & Anti-Kecurangan**:
   * Ubah variabel identitas (`kelasMahasiswa`, `npmMahasiswa`, `namaMahasiswa`) dengan data asli mahasiswa dan pastikan tercetak pada **Header** (awal eksekusi) serta **Footer** (akhir eksekusi).
   * Tambahkan akhiran `_NPM` pada variabel pilihan nomor menu yang Anda buat (contoh: `pilihanNomor_2026001235`).
   * Simpan berkas tugas dengan format `Program_Kasir_1c20_[NPM].[ekstensi]` (contoh: `Program_Kasir_1c20_2026001235.cpp`).
7. **Batasan Ketat Pengerjaan**:
   * **DILARANG** mengganti struktur `switch` (atau `when` di Kotlin / `match-case` di Python) menjadi `if-else`.
   * **DILARANG** menggunakan perulangan (*looping*: `for`, `while`, `do-while`).
   * **DILARANG** menggunakan konsep Class / Object (PBO murni).

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

### Posisi Versi `1c20` dalam Roadmap Program Kasir

* **Versi 1a:** Variabel dasar tunggal sekuensial *(Selesai)*
* **Versi 1b:** Array 1-Dimensi paralel *(Selesai)*
* **Versi 1b1:** Array 2-Dimensi homogen — matriks teks & angka *(Selesai)*
* **Versi 1c11 – 1c13:** Percabangan kode SKU berbasis `if-else`, normalisasi huruf, & validasi panjang karakter *(Selesai)*
* **Versi 1c20:** **Percabangan menu pilihan cepat via ID angka (`switch-case-break-default`)** *(Versi Saat Ini)*
* **Versi 1c3 / 1c30:** Keranjang belanja multi-item statis & perhitungan subtotal *(Mendatang)*
* **Versi 1c4 / 1c40:** Pilihan metode pembayaran via `switch`, biaya admin, & diskon produk *(Mendatang)*
* **Seri 1d (`1d10`–`1d30`):** Perulangan `for`, `while`, dan `do-while` untuk otomatisasi cetak nota, validasi input interaktif, dan sesi kasir multi-pelanggan *(Mendatang)*
* **Versi 2a – 2b:** Modularisasi fungsi/prosedur & persistensi berkas (*File I/O*) *(Mendatang)*
* **Versi 3a – 3b:** PBO murni dengan Class `Barang`, `Transaksi`, `Kasir`, serta Repository/DAO *(Mendatang)*
* **Versi 4a:** Antarmuka Grafis (GUI) berbasis pola arsitektur MVC *(Mendatang)*

### Fitur yang Sengaja Belum Ada di Versi `1c20`

* Belum ada perulangan untuk menampilkan menu atau mengulang input kasir secara dinamis.
* Belum ada keranjang belanja multi-item, perhitungan total/diskon/kembalian, maupun pemecahan fungsi pembantu (*helper functions*) selain titik masuk utama program.
* Belum ada penyimpanan data ke file eksternal atau basis data serta belum menggunakan antarmuka grafis (GUI).

---

## 5. Daftar Berkas & Panduan Eksekusi (How to Run)

Seluruh 9 implementasi bahasa di folder ini telah diselaraskan dengan standar compiler/runtime masing-masing:

| No | Bahasa | Nama Berkas | Target Ekosistem UI | Perintah Kompilasi & Eksekusi Terminal |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **C++** | [`Program_Kasir_1c20.cpp`](Program_Kasir_1c20.cpp) | Qt Framework | `g++ -std=c++17 Program_Kasir_1c20.cpp -o Program_Kasir_1c20` lalu `./Program_Kasir_1c20` *(Linux/macOS)* atau `Program_Kasir_1c20.exe` *(Windows)* |
| 2 | **Java** | [`Program_Kasir_1c20.java`](Program_Kasir_1c20.java) | JavaFX | `javac Program_Kasir_1c20.java` lalu `java Program_Kasir_1c20` |
| 3 | **Kotlin** | [`Program_Kasir_1c20.kt`](Program_Kasir_1c20.kt) | Jetpack Compose | `kotlinc Program_Kasir_1c20.kt -include-runtime -d Program_Kasir_1c20.jar` lalu `java -jar Program_Kasir_1c20.jar` |
| 4 | **C# (v5 / .NET 4.8)** | [`Program_Kasir_1c20.cs`](Program_Kasir_1c20.cs) | WPF / .NET MAUI / Blazor | `csc Program_Kasir_1c20.cs` lalu `.\Program_Kasir_1c20.exe` *(Windows Developer Prompt / .NET Framework 4.8; atau `mcs Program_Kasir_1c20.cs && mono Program_Kasir_1c20.exe`)* |
| 5 | **Dart (SDK 3.13+)** | [`Program_Kasir_1c20.dart`](Program_Kasir_1c20.dart) | Flutter | `dart run Program_Kasir_1c20.dart` |
| 6 | **TypeScript** | [`Program_Kasir_1c20.ts`](Program_Kasir_1c20.ts) | React / React Native / Electron | `npx tsx Program_Kasir_1c20.ts` |
| 7 | **JavaScript (Node v24+)** | [`Program_Kasir_1c20.js`](Program_Kasir_1c20.js) | React / React Native / Electron | `node Program_Kasir_1c20.js` |
| 8 | **Python (3.10+ / 3.12)** | [`Program_Kasir_1c20.py`](Program_Kasir_1c20.py) | CustomTkinter / PyQt / Flet | `python Program_Kasir_1c20.py` *(atau `python3 Program_Kasir_1c20.py`; wajib Python >= 3.10 untuk `match-case`)* |
| 9 | **PHP (8.4 CLI)** | [`Program_Kasir_1c20.php`](Program_Kasir_1c20.php) | Laravel / MVC Native | `php Program_Kasir_1c20.php` |

> **Catatan Kompatibilitas Aktual Kode:**
> * **C# (`Program_Kasir_1c20.cs`):** Memakai `string.Format(...)` dan operator `+` (bukan interpolasi `$"..."` C# 6+) serta `string[][]` (*Jagged Array*) agar dapat dikompilasi bersih oleh `csc.exe` C# 5 (.NET Framework 4.8).
> * **TypeScript (`Program_Kasir_1c20.ts`) & JavaScript (`Program_Kasir_1c20.js`):** Membungkus alur prosedural di `async function main()` serta menangani galat via `main().catch(...)` (`process.exitCode = 1`) karena versi `1c20` bersifat non-interaktif.
> * **Python (`Program_Kasir_1c20.py`):** Menggunakan *Structural Pattern Matching* `match - case` dengan wildcard `case _:` yang baru tersedia mulai Python 3.10+.

---

### Perbandingan Sintaks & Pustaka Lintas 9 Bahasa

Tabel berikut merangkum fitur, pustaka, dan sintaks aktual yang digunakan di seluruh 9 berkas sumber Versi `1c20`:

| Aspek Sintaks / Fitur | C++ | Java | Kotlin | C# (v5) | Dart | TypeScript | JavaScript | Python | PHP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Pustaka / Impor I/O & Sistem** | `#include <iostream>`, `#include <string>`, `using namespace std;` | Otomatis (`java.lang.*`) | Otomatis (`kotlin.io.*`) | `using System;` | `import 'dart:io';` (`stderr`, `exit`); `print` otomatis via `dart:core` | Bawaan Node.js (`console.log`, `process`) | Bawaan Node.js (`console.log`, `process`) | `import sys` | Bawaan Zend Engine (tanpa `include`) |
| **Titik Masuk (*Entry Point*)** | `int main() { ... return 0; }` | `public class Program_Kasir_1c20 { public static void main(String[] args) }` | `fun main()` *(top-level)* | `class Program_Kasir_1c20 { static void Main() }` | `void main()` *(top-level)* | `async function main(): Promise<void>` + `main().catch(...)` | `async function main()` + `main().catch(...)` | `def main():` + `if __name__ == "__main__":` | `function main(): void` + `try { main(); } catch (...)` |
| **Variabel Konstanta / Tetap** | `const string` | `final String` | `val` | `const string` | `const String` / `const int` | `const ...: string` / `: number` | `const` | Konvensi penamaan (tanpa keyword `const`) | Variabel `$nama` (tanpa `const` lokal di dalam fungsi) |
| **Deklarasi Matriks 2D** | `string barangString[3][4]`, `int barangInt[3][1]` | `String[][]`, `int[][]` | `Array<Array<String>>` via `arrayOf(...)` | Jagged Array: `new string[][] { new string[] {...} }` | `List<List<String>>`, `List<List<int>>` | `string[][]`, `number[][]` | Nested Array `[[...]]` | Nested `list` `[[...]]` | Nested Array `[[...]]` |
| **Cetak Layar & Gabung Teks** | `cout << ... << endl;` | `System.out.println("..." + var);` | `println("... $var ${arr[0][1]}")` | `Console.WriteLine(string.Format("{0}", ...));` | `print('... $var ${arr[0][1]}');` | ``console.log(`... ${var}`);`` | ``console.log(`... ${var}`);`` | `print(f"... {var}")` | `echo "..." . $var . "\n";` |
| **Percabangan Multi-Arah** | `switch (x) { case 1: ... break; default: ... break; }` | `switch (x) { case 1: ... break; default: ... break; }` | `when (x) { 1 -> { ... } else -> { ... } }` | `switch (x) { case 1: ... break; default: ... break; }` | `switch (x) { case 1: ... break; default: ... break; }` | `switch (x) { case 1: ... break; default: ... break; }` | `switch (x) { case 1: ... break; default: ... break; }` | `match x: case 1: ... case _: ...` | `switch ($x) { case 1: ... break; default: ... break; }` |
| **Perilaku *Fall-Through*** | Bocor jika lupa `break;` | Bocor jika lupa `break;` | **Tidak ada** (otomatis berhenti, tanpa `break`) | Dilarang compiler (`CS0163` jika lupa `break;`) | Dart 3 otomatis berhenti (`break;` ditulis demi konsistensi) | Bocor jika lupa `break;` (`===`) | Bocor jika lupa `break;` (`===`) | **Tidak ada** (otomatis berhenti, tanpa `break`) | Bocor jika lupa `break;` (`==`) |
| **Penanganan Error Fatal** | `return 0;` (sukses) | `System.exit(1);` | `kotlin.system.exitProcess(1)` | `Environment.Exit(1);` | `stderr.writeln(...)` + `exit(1);` | `console.error(...)` + `process.exitCode = 1;` | `console.error(...)` + `process.exitCode = 1;` | `print(..., file=sys.stderr)` + `sys.exit(1)` | `fwrite(STDERR, ...)` + `exit(1);` |
| **Konvensi Variabel Lokal** | `camelCase` (`pilihanNomor1`) | `camelCase` (`pilihanNomor1`) | `camelCase` (`pilihanNomor1`) | `camelCase` (`pilihanNomor1`) | `lowerCamelCase` (`pilihanNomor1`) | `camelCase` (`pilihanNomor1`) | `camelCase` (`pilihanNomor1`) | `snake_case` (`pilihan_nomor1`) *(PEP 8)* | `camelCase` (`$pilihanNomor1`) |

---

## 6. Poin Penting Transisi PBO

1. **Struktur Pembungkus Bahasa vs Paradigma OOP Murni**:
   * **Java** (`public class Program_Kasir_1c20`) dan **C#** (`class Program_Kasir_1c20`) mewajibkan setiap kode berada di dalam definisi `class` sejak awal karena aturan sintaks compiler masing-masing.
   * Meskipun memakai kata kunci `class`, versi `1c20` di Java dan C# **belum menerapkan PBO murni** — belum ada instansiasi objek (`new Barang()`), enkapsulasi atribut instans, maupun pewarisan. Fungsinya murni sebagai pembungkus titik masuk prosedural (`main` / `Main`), setara dengan `int main()` di C++, `fun main()` di Kotlin, `void main()` di Dart, `def main()` di Python, atau `function main()` di PHP/JS/TS.
2. **Transisi Terminologi Menuju PBO (Versi `3a`)**:
   * **Variabel Prosedural $\rightarrow$ Atribut / Field / Property:** Data produk yang saat ini terpencar ke dalam dua matriks paralel (`barangString` untuk teks dan `barangInt` untuk angka) nantinya akan dibungkus menjadi atribut di dalam satu `class Barang` (misal: `kode`, `nama`, `merk`, `kategori`, `harga`, `stok`, `ukuran`).
   * **Fungsi Prosedural $\rightarrow$ Method:** Blok instruksi di dalam `main()` dan percabangan pemilihan produk nantinya akan dipecah menjadi fungsi modular di Versi `2a`, lalu menjadi *method* (perilaku objek) di dalam `class Kasir` atau `class Transaksi` pada Versi `3a`.
3. **Mengapa Pemetaan Manual `nomorMenu - 1` Masih Dipakai Sekarang?**
   * Karena pada paradigma prosedural berbasis matriks 2D, satu barang direpresentasikan oleh nomor baris yang sama di dua matriks terpisah. Begitu masuk ke PBO (Versi `3a`), sebuah objek `Barang` menyimpan seluruh atributnya secara utuh sehingga risiko kesalahan sinkronisasi indeks (*off-by-one* atau salah kolom) dapat ditekan secara drastis.
