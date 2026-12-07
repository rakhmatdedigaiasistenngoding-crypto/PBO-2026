# DOKUMENTASI MODUL PROGRAM KASIR WARUNG MAKMUR JAYA - VERSI 2b21

**Tema Pembelajaran:** *Dual Persistence Architecture* (Append Log CSV + Ekspor Berkas Nota Digital Mandiri `struk_TRX261117-00N.txt`), *Dynamic Filename Generation*, & Pemformatan Teks Terstruktur  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Studi Kasus:** Digitalisasi Warung "Makmur Jaya" — Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)  
**Layanan Pelanggan WhatsApp Resmi:** `0811-7200-2026`

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi Ini

* **Nama Modul:** `Program_Kasir_2b21` (`Versi 2b21`)
* **Paradigma Pemrograman:** Pemrograman Prosedural Modular + Array / List Paralel (**BELUM** menerapkan Class OOP untuk entitas domain bisnis).
* **Cakupan Bahasa (9 Bahasa):** C++ (baseline), Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, dan PHP.
* **Fokus Perubahan Utama dari Versi `2b20` ke Versi `2b21`:**
  1. **Arsitektur Persistensi Ganda (*Dual Persistence Architecture*):** Setelah pembayaran tunai lunas dan struk tercetak ke terminal, setiap transaksi kini menulis ke **dua target berkas sekaligus**:
     - Meng-*append* baris transaksi ke berkas log gabungan `riwayat_transaksi.csv` (fitur Versi `2b20`).
     - Mengekspor satu berkas nota digital mandiri (*Single Digital Invoice File*) berformat rapi ke `struk_TRX261117-00N.txt` melalui subprogram `eksporStrukKeBerkas` (atau `ekspor_struk_ke_berkas` di Python).
  2. **Penamaan Berkas & Kode Transaksi Dinamis (*Dynamic Filename Generation*):**
     - Subprogram `formatKodeTransaksi` dan `buatNamaBerkasStruk` membentuk kode transaksi dan nama berkas dengan *zero-padding* 3 digit (`TRX261117-001` $\rightarrow$ `struk_TRX261117-001.txt`, `struk_TRX261117-002.txt`, dst.).
     - Pembentukan string dilakukan secara terisolasi (lokal di fungsi/variabel string) sehingga status pemformatan tidak bocor ke aliran I/O berikutnya.
  3. **Mode *Truncate / Overwrite* & Konsistensi Baris Baru LF (`\n`) Tanpa BOM:**
     - Berkas struk tunggal selalu dibuka dalam mode timpa bersih (*truncate/overwrite*), encoding UTF-8 tanpa BOM (*Byte Order Mark*), dan akhiran baris `\n` (LF) murni agar hasil berkas `.csv` maupun `.txt` seragam lintas bahasa dan sistem operasi.
  4. **Arsitektur *Clean Main* (`<= 35` Baris):**
     - Fungsi utama `main()` / `Main()` tetap dipertahankan ringkas sebagai orkestrator tingkat tinggi yang mendelegasikan alur ke subprogram khusus.

---

## 2. Karakteristik Data yang Disimpan

Sesuai metode pembelajaran **The Missing Code Method**, program contoh dosen hanya mengimplementasikan sebagian data dan atribut agar mahasiswa melatih analisis tipe data serta perluasan struktur data:

* **Kapasitas Buffer Memori:** `KAPASITAS_MAX = 50` produk master dan `MAX_KERANJANG = 50` item per sesi (menggunakan array statis/fixed di C++, Java, Kotlin, C# serta list/array dinamis di Dart, TypeScript, JavaScript, Python, PHP).
* **Data Produk pada Baseline Dosen (`katalog_master.csv`):**
  Memuat **tepat 4 produk acak non-sekuensial** (kombinasi nomor urut ganjil dan genap dari tabel 20 inventaris master di dokumen soal) dengan **5 kolom** (`kode,nama,kategori,harga,stok`):

| Urutan di CSV | Kode | Nama Produk | Kategori | Harga Satuan | Stok Awal | Keterangan Posisi Master |
| :---: | :---: | :--- | :--- | :---: | :---: | :--- |
| 1 | `BRG08` | Susu UHT Cokelat 1 L | Minuman | Rp 18.000 | 30 | Item #8 (Genap) |
| 2 | `BRG17` | Sabun Cuci Piring Jeruk Nipis 750 ml | Perlengkapan | Rp 14.000 | 45 | Item #17 (Ganjil) |
| 3 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | Rp 72.500 | 25 | Item #1 (Ganjil) |
| 4 | `BRG20` | Saus Sambal Pedas 275 ml | Bumbu Dapur | Rp 11.500 | 26 | Item #20 (Genap) |

* **Data Transaksi pada Log CSV (`riwayat_transaksi.csv`):**
  Baseline dosen menulis **11 kolom** per item belanja:
  `no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian`
* **Waktu Sistem Terkendali:** Fungsi `dapatkanWaktuSistem()` / `dapatkan_waktu_sistem()` mengembalikan string `"17-11-2026 10:30:00"` agar seluruh pengujian format nota dan CSV konsisten di semua bahasa.
* **Atribut & Logika yang Sengaja Dihilangkan (*Missing Code*):**
  1. Kolom ke-6 pada katalog master, yaitu **`satuan`** (bertipe teks/string, contoh: `"Kotak TetraPak 1 L"`, `"Karung 5 kg"`).
  2. Ekspansi etalase menjadi 7 kolom (dengan kolom Satuan) dan log CSV menjadi 12 kolom (dengan kolom Satuan).
  3. Pencantuman **satuan produk** serta **biodata mahasiswa lengkap (Nama, NPM, Kelas)** di footer berkas nota `.txt` mandiri.
  4. Diskon otomatis berbasis NPM (`>= Rp 100.000`: NPM Ganjil `5%`, NPM Genap `10%`), tampilan `formatRupiah_NPM`, serta audit `peringatanStokKritis_NPM` (`stok <= 10`) di awal dan akhir shift.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Rincian lengkap tugas terdapat pada **Bab 6** dokumen `Soal_Program_Kasir_2b21.md`. Mahasiswa diperbolehkan menyalin fondasi tugas **Versi `2b20`** yang sudah dikerjakan lalu melakukan modifikasi berikut:

| Kode Tugas | Target Modifikasi | Ringkasan Kewajiban Mahasiswa |
| :--- | :--- | :--- |
| **MOD-2B21-01 & 02** | `katalog_master_<NPM>.csv` | Isi dengan **tepat 10 produk bebas acak** (tidak berurutan) dari tabel 20 inventaris master dan lengkapi menjadi **6 kolom** (`kode,nama,kategori,harga,stok,satuan`). |
| **MOD-2B21-03** | `muatKatalogDariCSV_NPM(...)` | Baca 6 kolom CSV (termasuk kolom `satuan`) ke dalam 6 array/list paralel di RAM. |
| **MOD-2B21-04** | `catatRiwayatTransaksiKeCSV_NPM(...)` | Simpan log append transaksi ke `riwayat_transaksi_<NPM>.csv` dengan **12 kolom** (menyertakan `satuan`). |
| **MOD-2B21-05** | `eksporStrukKeBerkas_NPM(...)` | Ekspor setiap transaksi lunas ke berkas mandiri `struk_TRX261117-00N_<NPM>.txt` yang menampilkan **satuan produk** di samping kuantitas serta **watermark identitas mahasiswa** (Nama, NPM, Kelas) pada footer nota. |
| **MOD-2B21-06** | `tampilkanEtalase_NPM(...)` | Tampilkan tabel etalase **7 kolom** simetris (No, Kode, Nama Produk, Kategori, Stok, Satuan, Harga Satuan). |
| **MOD-2B21-07 & 08** | `isStokCukup_NPM(...)` & `kurangiStokMaster_NPM(...)` | Validasi kecukupan stok saat memilih barang dan kurangi stok master di RAM setelah pembayaran tunai lunas. |
| **MOD-2B21-09** | `hitungDiskonTransaksi_NPM(...)` & `formatRupiah_NPM(...)` | Terapkan diskon untuk total kotor `>= Rp 100.000` (NPM Ganjil `5%`, NPM Genap `10%`) dan format nominal menjadi `"Rp xx.xxx"`. |
| **MOD-2B21-10** | `peringatanStokKritis_NPM(...)` | Tampilkan peringatan daftar barang dengan sisa stok `<= 10` unit setelah katalog dimuat dan saat laporan penutupan shift. |
| **MOD-2B21-11** | `main()` / `Main()` | Jaga panjang fungsi utama tetap ringkas (**`< 35` baris kode**). |

**Ketentuan Anti-Plagiarisme & Batasan Ketat:**
* Setiap variabel/subprogram baru wajib berakhiran `_<NPM>` dan berkas jawaban dinamai `Program_Kasir_2b21_<NPM>.<ekstensi>`.
* Watermark **Nama, NPM, dan Kelas** wajib tercetak di Header terminal, Footer terminal, dan Footer berkas nota digital `.txt`.
* **Dilarang** membuat Class OOP buatan sendiri (`class Barang`, `class Transaksi`, dll.) pada Versi `2b21`.

---

## 4. Perbandingan Sintaks 9 Bahasa & Panduan Fitur Perdana

Pada Versi `2b21`, fitur perdana yang diperkenalkan adalah **Dynamic Filename Generation (*Zero-Padding*)**, **Single-File Export (*Truncate/Overwrite*) dengan EOL LF Murni Tanpa BOM**, dan **Fixed-Width Text Formatting**. Berikut matriks komparasi sintaks yang **benar-benar digunakan** pada ke-9 berkas kode sumber:

### A. Tabel Perbandingan Sintaks Operasi Berkas & Pemformatan Nota (9 Bahasa)

| Bahasa | Pustaka / Modul yang Dipakai | Zero-Padding Kode (`TRX261117-001`) | Padding Kolom Nota & Etalase | Ekspor Nota `.txt` (Mode Truncate & LF Murni) | Append Log `.csv` (Mode Append & LF Murni) | Keluar Saat CSV Gagal (`Exit Code 1`) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `<iostream>`, `<iomanip>`, `<string>`, `<fstream>`, `<sstream>` | `ostringstream oss; oss << "TRX261117-" << setfill('0') << setw(3) << noTransaksi;` | `left`, `right`, `setw(N)`, `setfill(' ')` | `ofstream berkas(nama, ios::out \| ios::trunc \| ios::binary)` | `ofstream berkas(nama, ios::app \| ios::binary)` | `return 1;` di `main()` |
| **Java** | `java.io.{BufferedReader, BufferedWriter, File, FileInputStream, FileOutputStream, InputStreamReader, OutputStreamWriter, IOException}`, `java.nio.charset.StandardCharsets` | `String.format("TRX261117-%03d", noTransaksi)` | Helper `formatKolomKiri()` & `formatKolomKanan()` (`StringBuilder`) | `new BufferedWriter(new OutputStreamWriter(new FileOutputStream(nama, false), StandardCharsets.UTF_8))` + `"\n"` | `new BufferedWriter(new OutputStreamWriter(new FileOutputStream(nama, true), StandardCharsets.UTF_8))` + `"\n"` | `System.exit(1);` |
| **Kotlin** | `java.io.{BufferedReader, BufferedWriter, File, FileInputStream, FileOutputStream, InputStreamReader, OutputStreamWriter}`, `kotlin.system.exitProcess` | `noTransaksi.toString().padStart(3, '0')` | `.padEnd(lebar, ' ')` (kiri) & `.padStart(lebar, ' ')` (kanan) | `BufferedWriter(OutputStreamWriter(FileOutputStream(nama, false), Charsets.UTF_8)).use { ... }` + `"\n"` | `BufferedWriter(OutputStreamWriter(FileOutputStream(nama, true), Charsets.UTF_8)).use { ... }` + `"\n"` | `exitProcess(1)` |
| **C#** | `System`, `System.IO`, `System.Text` (kompatibel **C# 5**) | `string.Format("TRX261117-{0:D3}", noTransaksi)` | `.PadRight(lebar, ' ')` (kiri) & `.PadLeft(lebar, ' ')` (kanan) | `using (StreamWriter berkas = new StreamWriter(nama, false, new UTF8Encoding(false)))` + `berkas.Write(... + "\n")` | `using (StreamWriter berkas = new StreamWriter(nama, true, new UTF8Encoding(false)))` + `berkas.Write(... + "\n")` | `Environment.Exit(1);` |
| **Dart** | `dart:io` | `noTransaksi.toString().padLeft(3, '0')` | `.padRight(lebar)` (kiri) & `.padLeft(lebar)` (kanan) | `File(nama).writeAsStringSync(sb.toString(), mode: FileMode.write, flush: true)` | `berkas.writeAsStringSync(buffer.toString(), mode: FileMode.append, flush: true)` | `exit(1);` |
| **TypeScript** | `fs`, `readline` (Node.js) | `` `TRX261117-${String(noTransaksi).padStart(3, '0')}` `` | `.padEnd(lebar)` (kiri) & `.padStart(lebar)` (kanan) | `fs.writeFileSync(nama, lines.join("\n") + "\n", { encoding: 'utf8' })` | `fs.appendFileSync(nama, barisOutput.join(""), { encoding: 'utf8' })` | `rl.close(); process.exitCode = 1; return;` |
| **JavaScript** | `require('fs')`, `require('readline')` (Node.js) | `` `TRX261117-${String(noTransaksi).padStart(3, '0')}` `` | `.padEnd(lebar)` (kiri) & `.padStart(lebar)` (kanan) | `fs.writeFileSync(nama, lines.join("\n") + "\n", { encoding: 'utf8' })` | `fs.appendFileSync(nama, barisOutput.join(""), { encoding: 'utf8' })` | `rl.close(); process.exitCode = 1; return;` |
| **Python** | `os`, `sys` | `f"TRX261117-{no_transaksi:03d}"` | F-string `f"{teks:<N}"` (kiri) & `f"{teks:>N}"` (kanan) | `with open(nama, "w", encoding="utf-8", newline="\n") as berkas:` | `with open(nama, "a", encoding="utf-8", newline="\n") as berkas:` | `sys.exit(1)` |
| **PHP** | Fungsi bawaan CLI (`fopen`, `fwrite`, `fgets`, `sprintf`, `explode`, `intdiv`) | `sprintf("TRX261117-%03d", $noTransaksi)` | `sprintf("%-Ns", ...)` (kiri) & `sprintf("%Ns", ...)` (kanan) | `@fopen($nama, "wb")` + `fwrite(...)` + `fflush(...)` + `fclose(...)` | `@fopen($nama, "ab")` + `fwrite(...)` + `fflush(...)` + `fclose(...)` | `exit(1);` |

### B. Panduan Praktis Fitur & Library Baru Versi `2b21`

1. **Isolasi Zero-Padding (`formatKodeTransaksi`):**
   - Di C++, `std::setfill('0')` bersifat *sticky* (menempel terus pada stream hingga di-reset). Oleh karena itu, perakitannya diisolasi dalam `std::ostringstream oss` lokal agar tidak merusak pemformatan kolom pada `cout` atau `ofstream` utama.
   - Pada 8 bahasa lainnya, metode pemformatan string (`String.format`, `padStart`, `padLeft`, `string.Format`, f-string `:03d`, `sprintf`) mengembalikan string baru yang *immutable* sehingga aman dari efek samping global.
2. **Mengapa Harus Mode Binary / Explicit `\n` + UTF-8 Tanpa BOM?**
   - Di Windows, penulisan teks biasa (`ofstream` tanpa `ios::binary`, `BufferedWriter.newLine()`, `StreamWriter.WriteLine()`, Python tanpa `newline="\n"`, atau PHP `PHP_EOL`) otomatis menulis `\r\n` (CRLF), bahkan `Encoding.UTF8` bawaan .NET C# menyisipkan 3 byte BOM (`0xEF 0xBB 0xBF`).
   - Kode sumber Versi `2b21` di seluruh bahasa secara eksplisit memakai `\n` dan mematikan BOM (seperti `new UTF8Encoding(false)` di C# dan `ios::binary` di C++) agar berkas `.csv` dan `.txt` selalu bersih dan identik byte-for-byte.
3. **Penutupan Resource Asinkron di JavaScript & TypeScript:**
   - Karena Node.js menggunakan `readline` asinkron (`rl[Symbol.asyncIterator]()`), `rl.close()` wajib dipanggil baik saat keluar normal, saat CSV master gagal dimuat, maupun di dalam blok `main().catch(...)` agar handle `stdin` tidak menggantung.

---

## 5. Konteks Roadmap & Gambaran Fitur Masa Depan

Posisi Versi **`2b21`** dalam peta jalan seri Program Kasir Warung Makmur Jaya:

`1a` $\rightarrow$ `1b` $\rightarrow$ `1b1` $\rightarrow$ `1c` $\rightarrow$ `1d` $\rightarrow$ `2a` $\rightarrow$ `2b10` $\rightarrow$ `2b20` $\rightarrow$ **[`2b21` (Saat Ini)]** $\rightarrow$ `2b30` $\rightarrow$ `3a` $\rightarrow$ `3b` $\rightarrow$ `4a`

**Fitur yang Sengaja BELUM Ada di Versi `2b21` (Hadir di Versi Berikutnya):**
* **Versi `2b30` (Audit & Rekapitulasi Keuangan dari Berkas CSV):** Membaca kembali seluruh rekaman historis dari `riwayat_transaksi.csv` untuk menghasilkan laporan omset lintas shift dan menyinkronkan mutasi stok kembali ke berkas master. Saat ini di `2b21`, `riwayat_transaksi.csv` hanya ditulis (*append-only*), belum dibaca ulang untuk audit.
* **Versi `3a` (PBO Murni — Class & Object):** Membungkus data dan fungsi ke dalam `class Barang`, `class Transaksi`, dan `class Kasir` dengan enkapsulasi serta konstruktor.
* **Versi `3b` (PBO Data Persistence):** Menerapkan pola *Repository / DAO* untuk membaca dan menyimpan objek ke berkas atau SQLite.
* **Versi `4a` (GUI Berbasis MVC):** Memisahkan *Model*, *View*, dan *Controller* pada framework antarmuka resmi masing-masing bahasa (Qt, JavaFX, WPF/.NET MAUI, CustomTkinter/PyQt/Flet, Laravel, React/Electron, Jetpack Compose, Flutter).

---

## 6. Daftar Berkas & Panduan Eksekusi (*How to Run*)

### A. Daftar Berkas di Dalam Folder Modul

| Nama Berkas | Fungsi / Keterangan |
| :--- | :--- |
| `Program_Kasir_2b21.cpp` | Implementasi baseline C++ (acuan utama) |
| `Program_Kasir_2b21.java` | Implementasi Java |
| `Program_Kasir_2b21.kt` | Implementasi Kotlin |
| `Program_Kasir_2b21.cs` | Implementasi C# (kompatibel C# 5 / `csc.exe` .NET Framework 4.8) |
| `Program_Kasir_2b21.dart` | Implementasi Dart |
| `Program_Kasir_2b21.ts` | Implementasi TypeScript (Node.js) |
| `Program_Kasir_2b21.js` | Implementasi JavaScript (Node.js) |
| `Program_Kasir_2b21.py` | Implementasi Python 3 |
| `Program_Kasir_2b21.php` | Implementasi PHP CLI |
| `katalog_master.csv` | Berkas data katalog masukan baseline dosen (4 produk, 5 kolom) |
| `Soal_Program_Kasir_2b21.md` | Dokumen master soal dan spesifikasi tugas mahasiswa (Markdown) |
| `Soal_Program_Kasir_2b21.txt` | Salinan teks polos dokumen soal mahasiswa |
| `README.md` | Dokumen ringkasan modul dan panduan eksekusi ini |

> **Catatan Penting Sebelum Menjalankan:** Pastikan berkas `katalog_master.csv` berada di *working directory* saat perintah dijalankan. Setiap transaksi yang lunas akan membuat/menambah `riwayat_transaksi.csv` dan mengekspor `struk_TRX261117-001.txt`, `struk_TRX261117-002.txt`, dst. di folder kerja yang sama.

### B. Perintah Kompilasi & Eksekusi Terminal

1. **C++**
   ```bash
   g++ -O2 -std=c++17 Program_Kasir_2b21.cpp -o Program_Kasir_2b21.exe
   ./Program_Kasir_2b21.exe
   ```
2. **Java**
   ```bash
   javac -encoding UTF-8 Program_Kasir_2b21.java
   java Program_Kasir_2b21
   ```
3. **Kotlin**
   ```bash
   kotlinc Program_Kasir_2b21.kt -include-runtime -d Program_Kasir_2b21.jar
   java -jar Program_Kasir_2b21.jar
   ```
4. **C# (C# 5 / .NET Framework `csc`)**
   ```bash
   csc /out:Program_Kasir_2b21_cs.exe Program_Kasir_2b21.cs
   ./Program_Kasir_2b21_cs.exe
   ```
5. **Dart**
   ```bash
   dart run Program_Kasir_2b21.dart
   ```
6. **TypeScript**
   ```bash
   npx tsx Program_Kasir_2b21.ts
   ```
   *(Di Windows PowerShell, jika diperlukan dapat memakai `npx.cmd tsx Program_Kasir_2b21.ts`)*
7. **JavaScript (Node.js)**
   ```bash
   node Program_Kasir_2b21.js
   ```
8. **Python**
   ```bash
   python Program_Kasir_2b21.py
   ```
9. **PHP (CLI)**
   ```bash
   php Program_Kasir_2b21.php
   ```

---

## 7. Poin Penting Transisi PBO (Menuju Versi `3a`)

* **Variabel / Array Paralel $\rightarrow$ Atribut (*Field / Property*):**
  Di Versi `2b21`, satu entitas barang masih dipecah menjadi 5 variabel array paralel (`kode[]`, `nama[]`, `kategori[]`, `harga[]`, `stok[]`) yang disinkronkan lewat indeks `i`. Pada paradigma PBO (Versi `3a`), kelima variabel tersebut akan disatukan menjadi **atribut** di dalam sebuah cetakan `class Barang`, sehingga mustahil terjadi ketidaksinkronan panjang array.
* **Subprogram Bebas $\rightarrow$ *Method*:**
  Fungsi dan prosedur independen seperti `isStokCukup()`, `kurangiStokMaster()`, `catatRiwayatTransaksiKeCSV()`, dan `eksporStrukKeBerkas()` di versi ini bekerja dengan menerima banyak parameter array dari luar. Saat masuk ke PBO, subprogram tersebut akan menjadi **method** (perilaku) yang melekat langsung pada objek `Barang`, `Keranjang`, atau `Transaksi`.
* **Klarifikasi Sintaks Class Pembungkus pada Java & C#:**
  Meskipun berkas `Program_Kasir_2b21.java` (`public class Program_Kasir_2b21`) dan `Program_Kasir_2b21.cs` (`class Program_Kasir_2b21`) sudah menggunakan kata kunci `class`, hal itu **hanya syarat struktur compiler** Java/C#. Karena seluruh fungsi di dalamnya bertanda `static` dan tidak ada instansiasi objek bisnis (`new Barang()`), keduanya tetap berjalan secara **prosedural** layaknya top-level function pada C++, Kotlin, Python, JS, TS, PHP, dan Dart.
