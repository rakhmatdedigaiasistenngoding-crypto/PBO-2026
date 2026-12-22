# DOKUMENTASI MODUL PROGRAM KASIR WARUNG MAKMUR JAYA - VERSI 2b20
**Tema Pembelajaran:** Operasi Berkas Penulisan *Append Mode* (`riwayat_transaksi.csv`), *Auto-Header CSV Generation*, & Persistensi Transaksi  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 17-11-2026  
**Lokasi Studi Kasus:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Universitas Teknokrat Indonesia)

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi 2b20

* **Nama Modul**        : `Program_Kasir_2b20`
* **Paradigma**         : Prosedural Modular + Array/List Paralel (**BELUM** menggunakan Class/Object OOP)
* **Cakupan Bahasa**    : C++, Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, PHP (9 Bahasa)
* **Target Ekosistem UI**: Qt (C++), JavaFX (Java), Jetpack Compose (Kotlin), WPF/.NET MAUI/Blazor (C#), Flutter (Dart), React/Electron (TS/JS), CustomTkinter/PyQt/Flet (Python), Laravel/MVC Native (PHP)

### Fokus Pembelajaran & Evolusi dari Versi 2b10
Jika pada **Versi 2b10** sistem kasir baru mampu **membaca** daftar produk dari `katalog_master.csv` ke RAM, maka pada **Versi 2b20** sistem berevolusi menjadi aplikasi pembukuan persisten yang mampu **menulis** riwayat penjualan ke penyimpanan disk secara permanen:

1. **Persistensi Transaksi (*Append Mode File I/O*)**:
   - Setiap transaksi pelanggan yang telah lunas otomatis ditulis ke akhir berkas `riwayat_transaksi.csv` oleh subprogram `catatRiwayatTransaksiKeCSV(...)` (`CatatRiwayatTransaksiKeCSV` di C#, `catat_riwayat_transaksi_ke_csv` di Python).
   - Penulisan dilakukan dalam **append mode** sehingga data transaksi Pelanggan #1, #2, dan seterusnya tersambung berurutan tanpa menimpa catatan sebelumnya.
2. **Pembuatan Header CSV Otomatis (*Auto-Header Generation*)**:
   - Sebelum menulis baris transaksi, program memeriksa apakah `riwayat_transaksi.csv` sudah ada dan berukuran lebih dari `0` byte.
   - Baris judul 11 kolom (*CSV header*) hanya ditulis apabila berkas belum ada atau masih kosong; pada transaksi berikutnya, baris item langsung di-*append* di bawah data lama.
3. **Log Transaksi Per Item (*Itemized Transaction Log*)**:
   - Setiap item belanja di dalam keranjang dicatat sebagai satu baris CSV mandiri lengkap dengan nomor transaksi, waktu sistem deterministik (`17-11-2026 10:30:00`), rincian barang, dan total pelunasan.
4. **Defensive Input & File Guarding**:
   - Menangani berkas katalog hilang/kosong dengan penghentian tertib (*exit code* `1`), menolak nomor menu di luar rentang, menolak *checkout* keranjang kosong, memvalidasi kuantitas minimal `1` unit serta kecukupan stok di RAM, dan mengulang input uang bayar jika kurang.
5. **Clean Main Architecture**:
   - Fungsi utama `main()` (`Main()` di C#) dijaga tetap ringkas (**<= 35 baris kode**), berperan murni sebagai orkestrator alur tingkat tinggi.

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

### A. Berkas Masukan Master (`katalog_master.csv`)
Program contoh dosen memuat **tepat 4 produk acak non-sekuensial** (gabungan nomor urut ganjil dan genap dari tabel 20 inventaris master) dengan **5 kolom** (`kode,nama,kategori,harga,stok`):

| No | Kode | Nama Produk | Kategori | Harga Satuan (Rp) | Stok Awal |
| :-: | :---: | :--- | :--- | :---: | :---: |
| 1 | `BRG14` | Deterjen Bubuk Bersih 800 g | Perlengkapan | 19.500 | 28 |
| 2 | `BRG09` | Kopi Bubuk Robusta Lampung 250 g | Minuman | 22.500 | 35 |
| 3 | `BRG06` | Gula Merah Aren Premium 500 g | Sembako | 16.000 | 20 |
| 4 | `BRG19` | Kecap Manis Botol 275 ml | Bumbu Dapur | 13.000 | 30 |

* **Tujuan Pembatasan (*The Missing Code Method*)**: Atribut **satuan/ukuran** (`satuan`) sengaja dihilangkan pada program contoh dosen agar mahasiswa berlatih memperluas struktur CSV, menambah array paralel baru di RAM, dan menyesuaikan parser serta format log transaksi secara mandiri.

### B. Berkas Keluaran Riwayat (`riwayat_transaksi.csv`)
Setiap transaksi lunas diserialisasi menjadi baris CSV berformat UTF-8 murni tanpa BOM dengan akhiran baris LF (`\n`) dan **11 kolom baseline dosen**:

```text
no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian
```

* Nilai waktu sistem pada modul ini dibuat deterministik (`17-11-2026 10:30:00`) guna memudahkan verifikasi hasil eksekusi dan kesetaraan (*parity*) isi berkas lintas 9 bahasa.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mahasiswa **diperbolehkan melanjutkan** berkas tugas **Versi 2b10** yang sudah dikerjakan sebelumnya (*Cumulative Refactoring*) menjadi berkas **Versi 2b20**.

### A. Matriks Rangkuman Tugas Modifikasi Wajib
| Kode Tugas | Komponen / Subprogram | Rincian Tugas Modifikasi Mahasiswa |
| :---: | :--- | :--- |
| **MOD-2B20-01** | `katalog_master_<NPM>.csv` | Ekspansi berkas CSV menjadi **tepat 10 produk** acak non-sekuensial dari tabel 20 inventaris master. |
| **MOD-2B20-02** | Kolom ke-6 CSV (`satuan`) | Lengkapi kolom `satuan` pada `katalog_master_<NPM>.csv` sehingga menjadi 6 kolom: `kode,nama,kategori,harga,stok,satuan`. |
| **MOD-2B20-03** | `muatKatalogDariCSV_NPM(...)` | Modifikasi parser agar membaca 6 token koma per baris dan memuatnya ke 6 array paralel di RAM (termasuk `satuan_NPM`). |
| **MOD-2B20-04** | `catatRiwayatTransaksiKeCSV_NPM(...)` | Buat prosedur penulisan berkas **append mode** ke `riwayat_transaksi_<NPM>.csv` dengan *auto-header* dan pesan konfirmasi visual. |
| **MOD-2B20-05** | Format Log CSV 12 Kolom | Susun header log mahasiswa menjadi 12 kolom dengan menyisipkan `satuan` di antara `kategori` dan `qty`. |
| **MOD-2B20-06** | `tampilkanEtalase_NPM(...)` | Perluas tabel etalase dari 6 kolom menjadi **7 kolom** (No, Kode, Nama Produk, Kategori, Stok, Satuan, Harga Satuan). |
| **MOD-2B20-07** | `isStokCukup_NPM(...)` | Validasi kecukupan stok RAM sebelum item masuk ke keranjang belanja. |
| **MOD-2B20-08** | `kurangiStokMaster_NPM(...)` | Potong sisa stok pada array master di RAM setelah pembayaran transaksi dinyatakan lunas. |
| **MOD-2B20-09** | `batalkanItemKeranjang_NPM(...)` | Sediakan menu pembatalan/hapus item dari buffer keranjang belanja sebelum pelunasan (*void item*). |
| **MOD-2B20-10** | `hitungDiskonTransaksi_NPM(...)` & `formatRupiah_NPM(...)` | Terapkan diskon total kotor $\ge$ Rp 100.000 (NPM Ganjil 5%, NPM Genap 10%) dan format Rupiah rapi. |
| **MOD-2B20-11** | `peringatanStokKritis_NPM(...)` | Tampilkan peringatan daftar barang dengan sisa stok $\le 10$ unit setelah muat katalog dan di akhir laporan shift. |
| **MOD-2B20-12** | Fungsi Utama `main()` | Jaga panjang fungsi `main()` tetap ringkas (**< 35 baris kode**) sebagai orkestrator alur. |

### B. Ketentuan Penamaan, Watermarking, & Batasan Ketat
1. **Penamaan Berkas & Simbol Unik (`_NPM`)**:
   - Kode sumber: `Program_Kasir_2b20_<NPM>.<ekstensi>`
   - Master data: `katalog_master_<NPM>.csv`
   - Log transaksi: `riwayat_transaksi_<NPM>.csv`
   - Seluruh variabel baru dan subprogram buatan mahasiswa wajib diberi akhiran `_<NPM>`.
2. **Watermarking Identitas Output Terminal**:
   - Ubah nilai variabel identitas (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) dengan data diri mahasiswa agar tercetak otomatis pada **Header** (awal program) dan **Footer** (penutup program).
3. **Batasan Ketat**:
   - **Dilarang** membuat `class` / objek OOP sendiri (paradigma masih prosedural modular hingga Seri 3a).
   - **Wajib** memakai *append mode* (dilarang *overwrite* isi `riwayat_transaksi_<NPM>.csv` antar-sesi).
   - Panjang `main()` **wajib < 35 baris kode**.

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Posisi **Versi 2b20** dalam evolusi seri studi kasus Warung Makmur Jaya:

1. **Seri 1 (`1a` – `1d30`)**: Variabel primitif sekuensial $\rightarrow$ Array 1D/2D $\rightarrow$ Percabangan (`if`/`switch`) $\rightarrow$ Perulangan (`for`/`while`/`do-while`) dan *Multi-Session POS*.
2. **Versi 2a (`2a10` – `2a40`)**: Modularisasi prosedur/fungsi di RAM, predikat boolean, *Clean Main*, dan mutasi stok in-memory.
3. **Versi 2b (Operasi Berkas & Persistensi Data)**:
   - `2b10`: Membaca katalog master dari `katalog_master.csv`.
   - 🎯 **`2b20` (Fokus Versi Ini)**: Menulis riwayat transaksi permanen secara *append mode* ke `riwayat_transaksi.csv`.
   - `2b21` *(Berikutnya)*: Pencetakan berkas nota struk digital mandiri per transaksi (`struk_TRX001.txt`).
   - `2b30` *(Berikutnya)*: Rekapitulasi dan audit laporan keuangan otomatis dengan membaca balik data historis dari berkas CSV.
4. **Versi 3a & 3b (PBO Murni & Persistensi OOP)**: Membungkus data dan perilaku ke dalam `Class` (`Barang`, `Transaksi`, `Kasir`) serta menerapkan *Repository Pattern / DAO* ke file maupun SQLite.
5. **Versi 4a (GUI MVC)**: Memisahkan Model, View, dan Controller dengan framework UI resmi masing-masing bahasa.

**Fitur yang Sengaja Belum Ada di Versi 2b20:**
- Pembuatan file struk satuan per pelanggan (`struk_TRXxxx.txt`).
- Pembacaan balik `riwayat_transaksi.csv` untuk audit omset lintas-hari serta sinkronisasi permanen pemotongan stok ke berkas `katalog_master.csv`.
- Pembungkusan entitas ke dalam `Class` OOP, *constructor*, dan *encapsulation*.

---

## 5. Komparasi Sintaks & Pustaka Fitur Perdana Lintas 9 Bahasa

Tabel berikut merangkum mekanisme aktual yang digunakan di seluruh 9 berkas kode sumber `Program_Kasir_2b20`:

| Bahasa | Pustaka / Header I/O | Cek Berkas Ada & Tidak Kosong (*Auto-Header*) | Mode Penulisan *Append* & Kontrol Encoding/EOL | Sinkronisasi Buffer, Pembagian Bulat, & Exit Galat |
| :--- | :--- | :--- | :--- | :--- |
| **C++** | `<iostream>`, `<iomanip>`, `<fstream>`, `<sstream>`, `<string>` | `ifstream cekBerkas(...)`; `cekBerkas.is_open() && cekBerkas.peek() != ifstream::traits_type::eof()` lalu `cekBerkas.close()` | `ofstream berkas(namaBerkas.c_str(), ios::app);` menulis EOL `"\n"` | `berkas.flush(); berkas.close();` \| `totalOmset / totalPelanggan` \| `return 1;` |
| **Java** | `java.io.*` (`BufferedReader`, `BufferedWriter`, `File`, `FileInputStream`, `FileOutputStream`, `InputStreamReader`, `OutputStreamWriter`, `IOException`), `java.nio.charset.StandardCharsets`, `java.util.Scanner` | `File fileCek = new File(namaBerkas);` `fileCek.exists() && fileCek.isFile() && fileCek.length() > 0` | `new BufferedWriter(new OutputStreamWriter(new FileOutputStream(namaBerkas, true), StandardCharsets.UTF_8))` + `"\n"` | `penulis.flush()` + auto-close `try-with-resources` \| `totalOmset / totalPelanggan` \| `System.exit(1);` |
| **Kotlin** | `java.io.File`, `java.io.FileOutputStream`, `java.io.IOException`, `java.util.Scanner`, `kotlin.system.exitProcess` | `val fileCek = File(namaBerkas)` `fileCek.exists() && fileCek.isFile() && fileCek.length() > 0L` | `FileOutputStream(namaBerkas, true).bufferedWriter(Charsets.UTF_8).use { ... }` + `"\n"` | `penulis.flush()` + auto-close `.use { ... }` \| `totalOmset / totalPelanggan` \| `exitProcess(1)` |
| **C# (C# 5)** | `System`, `System.Globalization`, `System.IO`, `System.Text` | `FileInfo infoBerkas = new FileInfo(namaBerkas);` `infoBerkas.Exists && infoBerkas.Length > 0` | `new UTF8Encoding(false)` (tanpa BOM) + `new FileStream(namaBerkas, FileMode.Append, FileAccess.Write, FileShare.Read)` + `StreamWriter` (`NewLine = "\n"`) | `penulis.Flush()` + auto-close `using (...)` \| `totalOmset / totalPelanggan` \| `Environment.Exit(1);` |
| **Dart** | `dart:io` (`File`, `FileMode`, `stdin`, `stdout`, `exit`) | `final File berkas = File(namaBerkas);` `berkas.existsSync() && berkas.lengthSync() > 0` | `berkas.writeAsStringSync(isiAppend.toString(), mode: FileMode.append)` + `'\n'` | Sinkron (otomatis *flush* & *close*) \| `totalOmset ~/ totalPelanggan` \| `exit(1);` |
| **TypeScript** | `node:fs`, `node:readline` | `fs.existsSync(namaBerkas) && fs.statSync(namaBerkas).size > 0` | `fs.appendFileSync(namaBerkas, isiAppend, { encoding: 'utf8' })` + `'\n'` | Sinkron (*appendFileSync*) + `rl.close()` di `main()` & `main().catch(...)` \| `Math.trunc(totalOmset / totalPelanggan)` \| `process.exitCode = 1;` |
| **JavaScript** | `node:fs`, `node:readline` (`'use strict'`) | `fs.existsSync(namaBerkas) && fs.statSync(namaBerkas).size > 0` | `fs.appendFileSync(namaBerkas, isiAppend, { encoding: 'utf8' })` + `'\n'` | Sinkron (*appendFileSync*) + `rl.close()` di `main()` & `main().catch(...)` \| `Math.trunc(totalOmset / totalPelanggan)` \| `process.exitCode = 1;` |
| **Python** | `os`, `sys` | `os.path.isfile(nama_berkas) and os.path.getsize(nama_berkas) > 0` | `with open(nama_berkas, "a", encoding="utf-8", newline="\n") as berkas:` | `berkas.flush()` + auto-close blok `with` \| `total_omset // total_pelanggan` \| `sys.exit(1)` |
| **PHP** | Bawaan inti PHP CLI (`declare(strict_types=1);`) | `clearstatcache(true, $namaBerkas);` + `is_file($namaBerkas) && (filesize($namaBerkas) > 0)` | `@fopen($namaBerkas, "ab")` + `fwrite($berkas, ...)` dengan EOL `"\n"` | `fflush($berkas); fclose($berkas);` \| `intdiv($totalOmset, $totalPelanggan)` \| `exit(1);` |

### Panduan Praktis Fitur Baru Versi 2b20
1. **Menghindari Duplikasi Header CSV**: Jangan pernah menulis header secara langsung setiap kali `catatRiwayatTransaksiKeCSV` dipanggil. Pastikan pengecekan menguji **dua kondisi sekaligus**: berkas sudah ada **dan** ukurannya `> 0` byte (pada PHP, panggil `clearstatcache(true, $namaBerkas)` terlebih dahulu agar ukuran file di sesi #2 terbaca aktual dari disk).
2. **Konsistensi Byte UTF-8 & EOL LF (`\n`) di Windows**:
   - Di **C# 5**, gunakan `new UTF8Encoding(false)` dan bukan `Encoding.UTF8`, karena `Encoding.UTF8` bawaan .NET menyisipkan 3 byte BOM (`0xEF 0xBB 0xBF`) di awal berkas baru.
   - Di **Python**, wajib sertakan `newline="\n"` pada `open(..., "a", ...)` agar `\n` tidak otomatis diubah menjadi `\r\n` di Windows.
   - Di **PHP**, gunakan mode `"ab"` (*append binary*) agar baris tetap memakai `\n`.
   - Di **Java/C#/Kotlin**, cetak terminal dan tulis CSV dengan `"\n"` eksplisit (hindari `println()`/`WriteLine()` saat menyamakan format LF).
3. **Menutup Stream & Resource Handle dengan Aman**:
   - Di **C++**, tutup `ifstream cekBerkas` sebelum membuka `ofstream berkas` pada berkas yang sama agar tidak terjadi penguncian berkas (*file lock*) di Windows.
   - Di **TypeScript / JavaScript**, `readline.createInterface` menahan *event loop* Node.js tetap hidup; selalu tutup melalui `rl.close()` di akhir `main()` maupun di dalam `main().catch(...)`.

---

## 6. Daftar Berkas & Panduan Eksekusi (*How to Run*)

### A. Daftar Berkas di Folder Modul
| Nama Berkas | Bahasa / Jenis | Peran dalam Modul |
| :--- | :--- | :--- |
| `Program_Kasir_2b20.cpp` | C++ (Baseline) | Kode sumber acuan utama berbasis `std::ofstream` (`ios::app`) |
| `Program_Kasir_2b20.java` | Java | Implementasi JVM menggunakan `FileOutputStream(..., true)` |
| `Program_Kasir_2b20.kt` | Kotlin | Implementasi Kotlin/JVM dengan fungsi top-level & `.use` |
| `Program_Kasir_2b20.cs` | C# (C# 5 / .NET 4.8) | Implementasi .NET menggunakan `FileMode.Append` & `UTF8Encoding(false)` |
| `Program_Kasir_2b20.dart` | Dart | Implementasi Dart SDK menggunakan `dart:io` (`FileMode.append`) |
| `Program_Kasir_2b20.ts` | TypeScript | Implementasi Node.js + `tsx` bertipe statis dengan `fs.appendFileSync` |
| `Program_Kasir_2b20.js` | JavaScript | Implementasi Node.js (`'use strict'`) dengan `fs.appendFileSync` |
| `Program_Kasir_2b20.py` | Python 3 | Implementasi Python PEP 8 dengan `open(..., "a", newline="\n")` |
| `Program_Kasir_2b20.php` | PHP 8 CLI | Implementasi PHP `strict_types=1` dengan `fopen(..., "ab")` |
| `katalog_master.csv` | Data Masukan (CSV) | Berkas inventaris master 4 produk (5 kolom) yang wajib ada saat runtime |
| `riwayat_transaksi.csv` | Data Keluaran (CSV) | Berkas log transaksi persisten (otomatis dibuat/di-*append* saat transaksi lunas) |

### B. Perintah Kompilasi & Eksekusi Terminal
Pastikan posisi direktori kerja terminal berada di folder tempat `katalog_master.csv` dan berkas kode sumber disimpan:

```bash
# 1. C++ (GCC / MinGW)
g++ -std=c++17 -O2 Program_Kasir_2b20.cpp -o Program_Kasir_2b20.exe
./Program_Kasir_2b20.exe

# 2. Java (OpenJDK)
javac Program_Kasir_2b20.java
java Program_Kasir_2b20

# 3. Kotlin (Kotlin/JVM)
kotlinc Program_Kasir_2b20.kt -include-runtime -d Program_Kasir_2b20.jar
java -jar Program_Kasir_2b20.jar

# 4. C# (C# 5 / .NET Framework csc.exe)
csc /out:Program_Kasir_2b20_cs.exe Program_Kasir_2b20.cs
./Program_Kasir_2b20_cs.exe

# 5. Dart (Dart SDK)
dart run Program_Kasir_2b20.dart

# 6. TypeScript (Node.js + tsx)
npx tsx Program_Kasir_2b20.ts

# 7. JavaScript (Node.js)
node Program_Kasir_2b20.js

# 8. Python (Python 3)
python Program_Kasir_2b20.py

# 9. PHP (PHP CLI)
php Program_Kasir_2b20.php
```

---

## 7. Poin Penting Transisi PBO

### A. Evolusi Terminologi (Prosedural Modular $\rightarrow$ PBO Murni Seri 3a)
| Konsep di Versi 2b20 (Prosedural Modular) | Implementasi Aktual di Kode | Evolusi di Versi 3a (PBO Murni) |
| :--- | :--- | :--- |
| **Array / List Paralel Master** | `kode[]`, `nama[]`, `kategori[]`, `harga[]`, `stok[]` terpisah | Dibungkus menjadi **Atribut / Field** di dalam `class Barang` |
| **Array Keranjang & Variabel Sesi** | `keranjangKode[]`, `totalPelanggan`, `totalOmset` | Dibungkus menjadi **Atribut** di dalam `class Transaksi` dan `class Kasir` |
| **Fungsi & Prosedur Independen** | `muatKatalogDariCSV()`, `kurangiStokMaster()`, `catatRiwayatTransaksiKeCSV()` | Berubah menjadi **Method** (perilaku) milik Class atau Repository (`DAO`) terkait |
| **Validasi Bisnis** | `isStokCukup()`, `isUangKurang()` menerima parameter primitif | Berubah menjadi **Method Validasi** yang memeriksa state internal objek (`this`) |

### B. Struktur Sintaks Bahasa vs Paradigma Pemrograman
1. **Wajib Pembungkus `class` Secara Sintaksis (Java & C#)**:
   - Pada `Program_Kasir_2b20.java` (`public class Program_Kasir_2b20`) dan `Program_Kasir_2b20.cs` (`class Program_Kasir_2b20`), aturan sintaks bahasa mengharuskan seluruh kode berada di dalam blok `class`.
   - Meskipun demikian, **paradigma program ini tetap Prosedural Modular**, karena seluruh subprogram berstatus `static`, tidak ada instansiasi objek bisnis (`new Barang()`), dan data masih disimpan dalam array paralel yang terpisah.
2. **Fungsi *Top-Level* Tanpa Pembungkus `class` (C++, Kotlin, Dart, TS, JS, Python, PHP)**:
   - Ketujuh bahasa ini mengizinkan penulisan fungsi prosedural dan titik masuk `main()` secara langsung di level modul/berkas.
3. **Semantik Referensi Array Antar-Bahasa**:
   - Di **Java, Kotlin, C#, Dart, JS, TS, dan Python**, array/list dilewatkan sebagai referensi sehingga `kurangiStokMaster(...)` langsung memutasi isi array `stok` milik pemanggil.
   - Di **PHP**, array bersifat *copy-on-write*, sehingga fungsi yang memodifikasi array (`muatKatalogDariCSV` dan `kurangiStokMaster`) wajib memakai operator referensi **`&`** (`array &$stokMaster`), setara dengan pointer/referensi array di **C++**.
