# DOKUMENTASI MODUL PROGRAM KASIR WARUNG MAKMUR JAYA - VERSI 2b10

**Tema Pembelajaran:** Operasi Berkas Teks CSV (*File I/O*), Ingesti Master Katalog `katalog_master.csv`, & Deserialisasi ke Memori RAM  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 16-11-2026  
**Lokasi Studi Kasus:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: `0811-7200-2026`

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi 2b10

* **Nama Modul:** `Program_Kasir_2b10`
* **Paradigma Saat Ini:** Pemrograman Prosedural Modular + Array/List Paralel di RAM (*belum menggunakan Class/Object PBO murni*)
* **Cakupan Bahasa (9 Bahasa):** C++, Java, Kotlin, C#, Dart, TypeScript, JavaScript, Python, dan PHP
* **Kompiler / Runtime Acuan:** GCC (`g++`), OpenJDK 21 LTS (`javac`/`java`), Kotlin JVM 2.1.0 (`kotlinc`), C# 5 / .NET Framework 4.8 (`csc`), Dart SDK 3.13 (`dart`), Node.js + `tsx` v4 (`npx tsx`), Node.js v24 (`node`), Python 3.12 (`python`), dan PHP 8.4 CLI (`php`).

### Fokus Evolusi dari Versi 2a40 ke Versi 2b10

Pada **Versi 2a40**, data barang masih di-*hardcode* di dalam kode program sehingga setiap perubahan harga, penambahan barang, atau isi ulang stok (*restock*) mengharuskan programmer menyunting kode sumber dan mengompilasi ulang aplikasi. **Versi 2b10** membuka **Seri 2b (*File I/O* & Persistensi Data)** dengan memindahkan katalog master ke berkas fisik eksternal:

1. **Pemisahan Logika dan Data (*Separation of Concerns*):**  
   Fungsi `main()` tidak lagi menanamkan data produk secara statis. Seluruh katalog dimuat secara dinamis dari berkas teks standar industri **`katalog_master.csv`** ke dalam array/list paralel di memori kerja (RAM) melalui fungsi `muatKatalogDariCSV(...)` (`muat_katalog_dari_csv(...)` di Python).
2. **Ingesti & Deserialisasi Berkas CSV:**  
   Program membuka aliran berkas teks (*file stream*), melewati baris pertama (*Header Row*: `kode,nama,kategori,harga,stok`), membaca baris produk demi baris hingga *End-of-File* (EOF) atau batas kapasitas (`KAPASITAS_MAKSIMAL = 20`), memecah kolom dengan pemisah koma (`,`), membersihkan spasi/`\r\n` (*whitespace trimming*) dan UTF-8 BOM, lalu mengonversi teks `harga` dan `stok` menjadi bilangan bulat integer.
3. ***Defensive File Guarding* & *Graceful Termination*:**  
   Jika berkas `katalog_master.csv` tidak ditemukan, tidak dapat dibaca, atau kosong (`jumlahMaster <= 0`), program mencetak pesan `[GALAT FATAL]` yang ramah, tetap menampilkan `tampilkanFooterProgram()`, lalu berhenti secara tertib dengan **exit code `1`** (non-zero) tanpa mengalami *crash* atau *unhandled exception*.
4. **Integrasi Penuh Transaksi Multi-Sesi & *Clean Main Architecture*:**  
   Seluruh alur transaksi kasir dari Versi 2a40 (etalase, validasi pilihan & kuantitas, penjagaan stok `isStokCukup`, penjagaan uang kurang `isUangKurang`, mutasi stok di RAM `kurangiStokMaster`, struk nota `TRX-DDMM-XXX`, dan laporan audit shift `cetakLaporanRekapitulasi`) tetap berjalan utuh dengan panjang fungsi `main()` maksimal **35 baris**.

---

## 2. Karakteristik Data yang Disimpan (*The Missing Code Method*)

Sesuai metode pembelajaran *The Missing Code Method*, program acuan dosen hanya menampilkan **4 produk contoh** hasil pembacaan berkas fisik `katalog_master.csv` dengan komposisi acak gabungan nomor urut ganjil dan genap (non-sekuensial) dari Tabel 20 Inventaris Master Warung Makmur Jaya:

| Urutan CSV | Nomor Master | Paritas | Kode | Nama Produk | Kategori | Harga (Rp) | Stok Awal |
| :-: | :-: | :---: | :---: | :--- | :--- | --: | --: |
| 1 | No. 2 | Genap | `BRG02` | Beras RojoLele Super 5 kg | Sembako | 68000 | 18 |
| 2 | No. 7 | Ganjil | `BRG07` | Teh Celup Melati Kotak | Minuman | 8000 | 60 |
| 3 | No. 18 | Genap | `BRG18` | Sampo Anti Ketombe 170 ml | Perlengkapan | 21000 | 24 |
| 4 | No. 5 | Ganjil | `BRG05` | Gula Pasir Kristal Putih 1 kg | Sembako | 17500 | 50 |

### Struktur Kolom `katalog_master.csv` & Tujuan Pembatasan

Isi aktual berkas `katalog_master.csv` pada program acuan adalah sebagai berikut:

```csv
kode,nama,kategori,harga,stok
BRG02,Beras RojoLele Super 5 kg,Sembako,68000,18
BRG07,Teh Celup Melati Kotak,Minuman,8000,60
BRG18,Sampo Anti Ketombe 170 ml,Perlengkapan,21000,24
BRG05,Gula Pasir Kristal Putih 1 kg,Sembako,17500,50
```

* **Mengapa Hanya 4 Produk & 5 Kolom?**  
  Program acuan menyimpan 5 atribut (`kode`, `nama`, `kategori`, `harga`, `stok`) ke dalam 5 array/list paralel dengan batas kapasitas `20` slot, dan **sengaja menghilangkan atribut ke-6 (`satuan`)** pada berkas CSV maupun tampilan etalase 6 kolom.
* **Tujuan Pedagogis:**  
  Mahasiswa tidak cukup hanya menyalin berkas CSV, melainkan harus memahami cara kerja parser koma, menambah jumlah token yang dipecah dari 5 menjadi 6 kolom, memetakan atribut baru `satuanBarang_NPM[]` bertipe string ke RAM, serta memperluas dataset menjadi 10 produk acak secara mandiri.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa

Mahasiswa disarankan melanjutkan berkas tugas **Versi 2a40** (*Cumulative Refactoring*) dengan mengganti inisialisasi data *hardcode* menjadi pembacaan berkas CSV eksternal sesuai `Soal_Program_Kasir_2b10.md`:

| Kode Tugas | Komponen / Subprogram | Ringkasan Spesifikasi Modifikasi Mahasiswa |
| :---: | :--- | :--- |
| **MOD-2B10-01** | **Berkas CSV Mandiri** | Membuat berkas `katalog_master_<NPM>.csv` berisi **tepat 10 produk** dari tabel master 20 produk (pertahankan 4 produk dosen + tambah 6 produk pilihan bebas) dengan **6 kolom lengkap**: `kode,nama,kategori,harga,stok,satuan`. |
| **MOD-2B10-02** | **Atribut Satuan Ukuran** | Menampung kolom ke-6 CSV ke array/list string `satuanBarang_NPM[]` (*The Missing Code Method*). |
| **MOD-2B10-03** | **Parser CSV Mandiri** | Membuat `muatKatalogDariCSV_NPM(...)` untuk membaca `katalog_master_<NPM>.csv`, melewati baris header, memecah 6 token koma per baris, konversi aman `harga` & `stok` ke integer, serta mengembalikan `-1` jika berkas hilang. |
| **MOD-2B10-04** | **Etalase 7 Kolom** | Memodifikasi `tampilkanEtalase_NPM(...)` menjadi 7 kolom simetris: No, Kode, Nama Produk, Kategori, Stok, Satuan, dan Harga Satuan. |
| **MOD-2B10-05** | **Predikat Stok** | Memastikan `isStokCukup_NPM(...)` menolak kuantitas pembelian melebihi sisa stok dan menampilkan sisa stok riil. |
| **MOD-2B10-06** | **Mutasi Stok Master** | Memastikan `kurangiStokMaster_NPM(...)` mengurangi stok master di RAM secara *in-place* setelah pembayaran lunas dan konsisten saat masuk Sesi 2. |
| **MOD-2B10-07** | **Pembatalan Item Keranjang** | Menambahkan prosedur `batalkanItemKeranjang_NPM(...)` (*Void Cart Item*) untuk menghapus 1 item dari buffer keranjang sebelum pembayaran. |
| **MOD-2B10-08** | **Diskon Paritas NPM & Rupiah** | Menambahkan `hitungDiskonTransaksi_NPM(...)` (belanja $\ge$ Rp 100.000: NPM Ganjil 5%, NPM Genap 10%) serta `formatRupiah_NPM(...)` (contoh: `Rp 68.000`). |
| **MOD-2B10-09** | **Audit Stok Kritis Shift** | Menambahkan `peringatanStokKritis_NPM(...)` untuk menyorot produk dengan sisa stok $\le 10$ unit setelah ingesti CSV dan saat penutupan shift. |
| **MOD-2B10-10** | **Clean Main & Watermarking** | Menjaga fungsi `main()` tetap **< 35 baris**, mencetak identitas (`Nama`, `NPM`, `Kelas`) pada Header & Footer, memberi akhiran `_NPM` pada seluruh variabel/subprogram baru, **tanpa menggunakan Class OOP**, serta menamai berkas jawaban `Program_Kasir_2b10_<NPM>.<ext>`. |

### Ringkasan Target Pengujian Mandiri Mahasiswa (*Black Box Testing*)

Sebelum mengumpulkan berkas (`Program_Kasir_2b10_<NPM>.<ext>` dan `katalog_master_<NPM>.csv`), mahasiswa wajib memverifikasi 8 skenario utama dari dokumen soal:
1. **`TC-2B10-01` (Defensive File Guarding):** Menguji saat berkas CSV tidak ada/salah nama $\rightarrow$ mencetak galat fatal yang ramah dan berhenti tertib (`exit code 1`) tanpa *crash*.
2. **`TC-2B10-02` (Ingesti & Skip Header):** Berkas CSV valid dimuat tepat 10 produk tanpa memasukkan baris header ke etalase.
3. **`TC-2B10-03` (Guarding Stok):** Input kuantitas melebihi stok ditolak dengan informasi sisa stok tersedia.
4. **`TC-2B10-04` & `TC-2B10-05` (Mutasi & Kontinuitas Multi-Sesi):** Stok berkurang presisi setelah transaksi Sesi 1 lunas dan tampil akurat pada etalase Sesi 2.
5. **`TC-2B10-06` (Diskon NPM):** Potongan 5% (NPM Ganjil) atau 10% (NPM Genap) aktif untuk total belanja kotor $\ge$ Rp 100.000.
6. **`TC-2B10-07` & `TC-2B10-08` (Rekapitulasi Shift & Clean Main):** Omset harian, audit stok akhir shift akurat, dan fungsi `main()` tetap ringkas (< 35 baris).

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

### Posisi Versi 2b10 dalam Peta Jalan Pembelajaran

1. **Seri 1 (`1a` $\rightarrow$ `1b` $\rightarrow$ `1b1` $\rightarrow$ `1c` $\rightarrow$ `1d`):** Variabel primitif sekuensial, Array 1D & 2D, percabangan bertingkat & tipe `double`, serta perulangan `for`/`while`/`do-while` untuk transaksi multi-sesi.
2. **Seri 2a (`2a10` $\rightarrow$ `2a40`):** Pemecahan subprogram (fungsi & prosedur), *Clean Main Architecture*, validasi predikat, dan mutasi stok dinamis di RAM.
3. **Seri 2b (Operasi Berkas & Persistensi Data):**
   * **Versi 2b10 (Modul Ini):** Membaca master katalog produk dari berkas eksternal `katalog_master.csv` dan mendeserialisasinya ke array paralel di RAM.
   * **Versi 2b20 (Berikutnya):** Mencatat riwayat transaksi penjualan secara permanen ke berkas `riwayat_transaksi.csv` (*Append Mode*).
   * **Versi 2b21:** Menyimpan berkas nota digital per transaksi (`struk_TRX001.txt`).
   * **Versi 2b30:** Membaca ulang berkas CSV riwayat transaksi untuk rekapitulasi dan audit laporan keuangan otomatis.
4. **Seri 3 (`3a` & `3b`):** Transisi penuh ke **PBO Murni** (membungkus data dan perilaku ke Class `Barang`, `Transaksi`, `Kasir`) serta pola *Repository / DAO* dengan berkas atau SQLite.
5. **Seri 4 (`4a`):** Antarmuka Grafis (GUI) berbasis arsitektur **MVC (*Model-View-Controller*)** sesuai framework industri masing-masing bahasa.

### Fitur yang Sengaja BELUM Ada pada Versi 2b10

* **Penulisan Balik ke Disk (*Write/Append CSV*):** Mutasi pengurangan stok masih terjadi di RAM (`stokBarang[]`); saat program ditutup dan dibuka ulang, stok kembali membaca nilai awal dari `katalog_master.csv`.
* **Penyimpanan Log Penjualan & Struk Fisik:** Riwayat transaksi dan struk belanja baru dicetak ke terminal, belum ditulis ke `riwayat_transaksi.csv` atau berkas `.txt`.
* **Enkapsulasi Class & Objek PBO:** Seluruh data barang masih dikelola menggunakan 5 array paralel terpisah, bukan objek dari `class Barang`.

---

## 5. Daftar Berkas & Panduan Eksekusi (*How to Run* Lintas 9 Bahasa)

### Daftar Berkas di Dalam Folder `Program_Kasir_2b10`

| Nama Berkas | Peran / Keterangan | Target UI Industri (Roadmap Seri 4) |
| :--- | :--- | :--- |
| `katalog_master.csv` | Berkas data eksternal master katalog (4 produk acuan, 5 kolom) | *Data Store Eksternal* |
| `Program_Kasir_2b10.cpp` | Implementasi baseline C++ (acuan pembanding lintas bahasa) | Qt Framework |
| `Program_Kasir_2b10.java` | Implementasi Java (OpenJDK 21 LTS, metode `static` prosedural) | JavaFX |
| `Program_Kasir_2b10.kt` | Implementasi Kotlin (JVM 2.1.0, fungsi top-level) | Jetpack Compose |
| `Program_Kasir_2b10.cs` | Implementasi C# (kompatibel C# 5 / `csc.exe` .NET Framework 4.8) | WPF / .NET MAUI / Blazor |
| `Program_Kasir_2b10.dart` | Implementasi Dart (Dart SDK 3.13, *sound null-safety*) | Flutter |
| `Program_Kasir_2b10.ts` | Implementasi TypeScript (Node.js + `tsx` v4, *strict typing*) | React / React Native / Electron |
| `Program_Kasir_2b10.js` | Implementasi JavaScript (Node.js v24, CommonJS + `async/await`) | React / React Native / Electron |
| `Program_Kasir_2b10.py` | Implementasi Python 3.12 (gaya PEP 8 `snake_case` + type hints) | CustomTkinter / PyQt / Flet |
| `Program_Kasir_2b10.php` | Implementasi PHP 8.4 CLI (`declare(strict_types=1)`) | Laravel / MVC Native |
| `Soal_Program_Kasir_2b10.md` | Dokumen spesifikasi & panduan tugas mahasiswa (format Markdown) | — |
| `Soal_Program_Kasir_2b10.txt` | Salinan dokumen soal format teks polos | — |
| `README.md` | Dokumentasi ringkasan modul versi 2b10 (berkas ini) | — |

### Perintah Kompilasi & Eksekusi Terminal

> [!IMPORTANT]
> Pastikan direktori kerja terminal (*Current Working Directory*) berada di folder yang berisi berkas **`katalog_master.csv`** sebelum menjalankan program, karena fungsi `muatKatalogDariCSV` membaca jalur relatif `"katalog_master.csv"`.

```bash
# 1. C++ (GCC / MinGW)
g++ -std=c++11 -O2 Program_Kasir_2b10.cpp -o Program_Kasir_2b10.exe
./Program_Kasir_2b10.exe

# 2. Java (OpenJDK 21 LTS)
javac Program_Kasir_2b10.java
java Program_Kasir_2b10

# 3. Kotlin (Kotlin Compiler 2.1.0)
kotlinc Program_Kasir_2b10.kt -include-runtime -d Program_Kasir_2b10.jar
java -jar Program_Kasir_2b10.jar

# 4. C# (C# 5 / .NET Framework 4.8 csc.exe)
# Catatan: gunakan /out:Program_Kasir_2b10_cs.exe agar tidak menimpa binary C++
csc /out:Program_Kasir_2b10_cs.exe Program_Kasir_2b10.cs
./Program_Kasir_2b10_cs.exe

# 5. Dart (Dart SDK 3.13)
dart run Program_Kasir_2b10.dart

# 6. TypeScript (Node.js + tsx v4)
npx tsx Program_Kasir_2b10.ts

# 7. JavaScript (Node.js v24)
node Program_Kasir_2b10.js

# 8. Python (Python 3.12)
python Program_Kasir_2b10.py

# 9. PHP (PHP 8.4 CLI)
php Program_Kasir_2b10.php
```

**Tip Pengujian *Defensive File Guarding*:** Ubah sementara nama `katalog_master.csv` menjadi `katalog_master_backup.csv` lalu jalankan program di atas. Setiap bahasa harus mencetak pesan `[GALAT FATAL]` dan keluar dengan exit code `1` (periksa lewat `echo $LASTEXITCODE` di PowerShell atau `echo $?` di Bash), lalu kembalikan nama berkasnya ke `katalog_master.csv`.

---

## 6. Poin Penting Transisi Menuju PBO

1. **Variabel / Array Paralel vs Atribut (*Field* / *Property*):**  
   Di Versi 2b10, satu produk masih tersebar di 5 array terpisah (`kodeBarang[]`, `namaBarang[]`, `kategoriBarang[]`, `hargaBarang[]`, `stokBarang[]`) yang diikat oleh indeks `i`. Pada **Seri 3a (PBO Murni)**, kelima variabel tersebut akan dibungkus menjadi **atribut** di dalam satu cetak biru `class Barang`, sehingga katalog cukup disimpan dalam satu array/list objek `Barang[]`.
2. **Subprogram (Prosedur / Fungsi) vs *Method*:**  
   Subprogram seperti `muatKatalogDariCSV(...)`, `tampilkanEtalase(...)`, dan `kurangiStokMaster(...)` saat ini masih berdiri sebagai fungsi/prosedur prosedural yang menerima array dari luar. Saat masuk ke PBO, perilaku yang menempel pada data tersebut akan berubah menjadi **method** milik objek (misalnya `barang.kurangiStok(qty)` atau `katalogRepository.muatDariCSV(...)`).
3. **Klarifikasi Pembungkus `class` di Java & C#:**  
   Pada berkas `Program_Kasir_2b10.java` dan `Program_Kasir_2b10.cs`, mahasiswa melihat deklarasi `public class Program_Kasir_2b10` atau `class Program_Kasir_2b10`. Hal tersebut semata-mata **kewajiban aturan sintaks bahasa** Java dan C# (yang tidak mengizinkan fungsi bebas di luar `class`), sehingga seluruh subprogram diberi kata kunci `static` agar bekerja secara prosedural. Kita **belum** membuat objek (*instance*) dengan `new Barang(...)`. Sebaliknya, C++, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP mengizinkan penulisan fungsi `main()` langsung di tingkat berkas (*top-level*).
4. **Cikal Bakal *Separation of Concerns* & MVC:**  
   Memisahkan data ke `katalog_master.csv` dan memisahkan fungsi ingesti data (`muatKatalogDariCSV`) dari orkestrator (`main()`) melatih mahasiswa berpikir modular sebelum nanti memisahkan **Model** (data + logika bisnis), **View** (antarmuka UI), dan **Controller** (penghubung aksi pengguna).

---

## 7. Perbandingan Sintaks File I/O CSV & Panduan Praktis Lintas 9 Bahasa (Aturan 21.3)

Tabel berikut merangkum pustaka, API pembacaan berkas CSV, teknik parsing aman, serta mekanisme *graceful exit* yang benar-benar digunakan pada ke-9 berkas kode sumber Versi 2b10:

| Bahasa | Pustaka / Modul File I/O | Buka, Cek, & Tutup Berkas | Lewati Header & Pecah Koma | Parsing Integer Aman & Trim CRLF/BOM | Guarding Error & Exit Code `1` | Catatan Khas Bahasa (Pembagian Bulat / Referensi) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `<fstream>`, `<sstream>`, `<stdexcept>` | `ifstream berkas(nama.c_str())`, cek `berkas.is_open()`, tutup manual `berkas.close()` | `getline(berkas, baris)` lalu `stringstream` + `getline(ss, token, ',')` | `trimTeks()` (`find_first_not_of` `" \t\r\n"`) + `stoi()` dalam `try-catch (const exception&)` | Return `-1` $\rightarrow$ `return 1;` di `int main()` | `totalOmset / totalPelanggan` otomatis integer; array parameter *decay* ke pointer (`int stok[]`) |
| **Java** | `java.io.BufferedReader`, `IOException`, `java.nio.file.{Files, Paths}`, `StandardCharsets` | `try (BufferedReader berkas = Files.newBufferedReader(Paths.get(nama), StandardCharsets.UTF_8))` (auto-close *try-with-resources*) | `berkas.readLine()` pertama untuk header, lalu `barisBersih.split(",", -1)` | `teks.trim()` + `Integer.parseInt()` dalam `try-catch (NumberFormatException)` | `catch (IOException)` $\rightarrow$ `-1`; terminasi `System.exit(1)` | `Scanner(System.in)` membaca via `nextLine().trim()` agar buffer newline tidak bocor |
| **Kotlin** | `java.io.File`, `FileNotFoundException`, `kotlin.system.exitProcess` | `File(nama).exists() && isFile`, lalu `.bufferedReader(Charsets.UTF_8).use { ... }` (auto-close) | `pembaca.readLine() ?: return 0` untuk header, lalu `barisBersih.split(",")` | `teks.trim()` + `toIntOrNull()` (null-safe tanpa try-catch berat) | `catch (_: FileNotFoundException / Exception)` $\rightarrow$ `-1`; terminasi `exitProcess(1)` | Pakai `IntArray` (primitif JVM `int[]`) alih-alih `Array<Int>`; `readlnOrNull()` untuk stdin |
| **C#** | `System`, `System.IO`, `System.Text` | `File.Exists(nama)`, lalu `using (StreamReader berkas = new StreamReader(nama, new UTF8Encoding(false)))` | `berkas.ReadLine()` pertama untuk header, lalu `barisBersih.Split(',')` | `teks.Trim()` + deklarasi `int nilai;` sebelum `int.TryParse(..., out nilai)` (gaya C# 5) | `catch (IOException)` $\rightarrow$ `-1`; terminasi `Environment.Exit(1)` | Kompatibel C# 5 (`csc.exe` v4.8): pakai `string.Format(...)`, tanpa `$"..."`; `UTF8Encoding(false)` cegah BOM |
| **Dart** | `dart:io` (`File`, `FileSystemException`, `exit`) | `File(nama).existsSync()` lalu `berkas.readAsLinesSync()` | Mulai loop `for (int i = 1; ...)` melewati indeks `0` (header), lalu `barisBersih.split(',')` | `teks.trim()` + `int.tryParse()` mengembalikan `int?` (*nullable*) | `on FileSystemException` $\rightarrow$ `-1`; terminasi `exit(1)` | Wajib pakai operator `~/` (`totalOmset ~/ totalPelanggan`) untuk pembagian integer |
| **TypeScript** | `node:fs`, `node:readline/promises`, `node:process` | `fs.existsSync(nama)` + `fs.readFileSync(nama, 'utf8')` (sinkron ke string) | `isiBerkas.split(/\r?\n/)`, loop mulai `i = 1` (skip header), lalu `barisBersih.split(',')` | `teks.trim()` + `parseIntegerKetat()` (regex `/^[+-]?\d+$/` + `Number.parseInt` + `Number.isSafeInteger`) | `try-catch` baca file $\rightarrow$ `-1`; set `process.exitCode = 1; return;` agar `finally { rl.close(); }` tuntas | Wajib `Math.trunc(...)` untuk pembagian bulat; `main().catch(...)` menutup `rl` saat error |
| **JavaScript** | `node:fs`, `node:readline/promises`, `node:process` (`require`) | `fs.existsSync(nama)` + `fs.readFileSync(nama, 'utf8')` | `isiBerkas.split(/\r?\n/)`, loop mulai `i = 1` (skip header), lalu `barisBersih.split(',')` | `teks.trim()` + `parseIntegerKetat()` (regex `/^[+-]?\d+$/` + `Number.parseInt` + `Number.isSafeInteger`) | `try-catch` baca file $\rightarrow$ `-1`; set `process.exitCode = 1; return;` + `finally { rl.close(); }` | Wajib `Math.trunc(...)` untuk pembagian bulat; `await lineIterator.next()` membaca stdin berurutan |
| **Python** | `csv`, `sys` | `with open(nama, mode="r", encoding="utf-8-sig", newline="") as berkas:` (context manager) | `pembaca_csv = csv.reader(berkas)` + `next(pembaca_csv, None)` untuk header | `.strip()` + `int(...)` dalam `try-except ValueError`; `utf-8-sig` buang BOM otomatis | `except OSError` $\rightarrow$ `-1`; terminasi `sys.exit(1)` | Wajib floor division `//` (`total_omset // total_pelanggan`); `sys.stdin.readline()` aman terhadap EOF |
| **PHP** | Fungsi bawaan (`is_file`, `is_readable`, `fopen`, `fgets`, `explode`, `fclose`) | Cek `is_file()` & `is_readable()`, buka `fopen($nama, "rb")`, tutup `fclose($berkas)` | `fgets($berkas)` pertama untuk header, lalu `explode(",", $barisBersih)` | `trim(str_replace("\xEF\xBB\xBF", "", $baris))` + `preg_match('/^[+-]?\d+$/', ...)` + `(int)` | Cek `is_file()` mencegah PHP Warning; terminasi `exit(1)` | **Wajib** `&` pada parameter `array &$stok` (*pass-by-reference*) agar mutasi stok menembus `main()`; pakai `intdiv()` |

### Panduan Praktis & Jebakan Pemula (*Common Pitfalls*) File I/O CSV

1. **Selalu Lewati Baris Header CSV:** Baris pertama (`kode,nama,kategori,harga,stok`) berisi label kolom, bukan produk. Jika tidak dilewati (`readLine` / `getline` / `next` / `fgets` / indeks `i = 1`), parser angka akan gagal saat membaca kata `"harga"`.
2. **Bersihkan Karakter `\r` (Windows CRLF) dan UTF-8 BOM:** Berkas CSV dari Windows/Excel sering memakai akhir baris `\r\n` dan awalan BOM `0xEF 0xBB 0xBF`. Gunakan `trim`/`strip` serta pembersihan BOM (`utf-8-sig` di Python, `UTF8Encoding(false)` di C#, `str_replace("\xEF\xBB\xBF", ...)` di PHP) agar token kolom terakhir (`stok`) bersih saat dikonversi ke integer.
3. **Gunakan Parsing Angka Ketat:** Di JavaScript/TypeScript, `Number.parseInt('12abc', 10)` tetap mengembalikan `12` jika tidak dijaga regex `/^[+-]?\d+$/`. Gunakan guard regex atau `tryParse`/`toIntOrNull`/`try-catch` agar baris CSV rusak terdeteksi tanpa menjatuhkan aplikasi.
4. **Pastikan Pembagian Bulat untuk Rata-Rata Transaksi:** Berbeda dari `int / int` di C++/Java/C#/Kotlin, operator `/` pada Dart, JS/TS, Python, dan PHP menghasilkan pecahan desimal (`double`/`float`). Gunakan `~/` (Dart), `Math.trunc()` (JS/TS), `//` (Python), dan `intdiv()` (PHP).
5. **Tutup *Resource* & Handle Terminal:** Selalu tutup stream berkas (RAII/`close`/`try-with-resources`/`.use`/`using`/`with`/`fclose`) dan pada Node.js (JS/TS) pastikan `rl.close()` dipanggil di blok `finally` serta `.catch()` agar proses CLI tidak menggantung.
