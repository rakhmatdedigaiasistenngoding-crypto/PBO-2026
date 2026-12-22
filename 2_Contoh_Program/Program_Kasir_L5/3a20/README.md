# DOKUMENTASI MODUL PROGRAM KASIR WARUNG MAKMUR JAYA - VERSI 3a20

**Tema Pembelajaran:** Dekomposisi Objek Transaksi & Kolaborasi Multi-Class (`Barang`, `ItemBelanja`, `Transaksi`), Relasi Asosiasi & Agregasi, *Message Passing / Delegation*, dan *Clean Main Architecture* ($< 35$ baris)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Lokasi Studi Kasus:** Warung Makmur Jaya — Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung

> [!NOTE]
> **Ketentuan Pengumpulan Mahasiswa (Java Saja) & Koneksi GitHub (Seri 3+):**  
> - **Bahasa Pengumpulan Wajib:** Tugas mahasiswa mulai Seri 3 dikumpulkan cukup dalam bahasa **Java** (`Program_Kasir_3a20_<NPM>.java`) ke branch **`versi-3a20`** di repositori GitHub `Private` (`PBO-2026-<NPM>`).  
> - **Referensi 8 Bahasa Lainnya:** Seluruh 8 file bahasa pemrograman lain (`C++`, `C#`, `Kotlin`, `Dart`, `TypeScript`, `JavaScript`, `Python`, `PHP`) di folder ini beserta **Bab 6** di dokumen `README.md` ini disediakan untuk bahan perbandingan lintas bahasa.  
> - **Panduan Praktis:** [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Tutorial GitHub & Branch per Versi (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)) | [Soal_Program_Kasir_3a20.md](./Soal_Program_Kasir_3a20.md)

---

## 1. Identitas & Fokus Utama Versi 3a20

| Komponen | Keterangan |
| :--- | :--- |
| **Nama Modul** | `Program_Kasir_3a20` |
| **Versi Program** | Versi `3a20` (Tahap ke-2 seri PBO murni setelah `3a10`) |
| **Paradigma Utama** | Pemrograman Berorientasi Objek Kolaboratif (*Multi-Class Object Collaboration*) |
| **Cakupan Bahasa** | 9 Bahasa: C++, Java, Python, JavaScript, TypeScript, PHP, C#, Kotlin, Dart |
| **Fokus Arsitektur** | Pemisahan tanggung jawab (*Separation of Concerns*) menjadi 3 class berkohesi tinggi (`Barang`, `ItemBelanja`, `Transaksi`) serta fungsi `main()` ramping ($< 35$ baris kode) |

### Evolusi Arsitektur dari Versi `3a10` ke `3a20`
1. **Dekomposisi Entitas Transaksi:** Pada `3a10`, baru `Barang` yang dibungkus menjadi class, sementara keranjang belanja dan nota masih ditangani oleh fungsi prosedural luar. Di `3a20`, logika tersebut dipecah ke **Class `ItemBelanja`** dan **Class `Transaksi`**.
2. **Relasi Asosiasi (*Has-a* / `ItemBelanja --> Barang`):** Setiap objek `ItemBelanja` menyimpan referensi langsung ke objek fisik `Barang` di memori heap (bukan sekadar indeks angka array). Ketika `Transaksi` melunasi pembayaran dan memotong stok melalui `ItemBelanja`, stok pada objek `Barang` di etalase ikut berkurang otomatis.
3. **Relasi Agregasi (*Whole-Part* / `Transaksi o-- * ItemBelanja`):** Objek `Transaksi` berperan sebagai wadah nota yang mengelola sekumpulan objek `ItemBelanja` secara dinamis di dalam koleksi internal privat (`daftarItem`).
4. **Pengiriman Pesan Antar-Objek (*Message Passing & Delegation*):**
   - `ItemBelanja.hitungSubtotal()` mendelegasikan pembacaan harga ke `barang.getHarga()`.
   - `Transaksi.hitungTotalTagihan()` mengakumulasi hasil `item.hitungSubtotal()` dari tiap baris belanja.
   - `Transaksi.prosesPelunasan()` memerintahkan setiap `barang` untuk menjalankan `kurangiStok(kuantitas)`.

---

## 2. Karakteristik Data pada Program Contoh Dosen

Mengacu pada metode evaluasi *The Missing Code* (Aturan 9), program contoh dosen sengaja hanya mendemonstrasikan **tepat 4 objek `Barang`** yang dipilih secara acak non-sekuensial (gabungan nomor urut ganjil & genap dari 20 inventaris master) dengan **5 atribut per objek** (`kode`, `nama`, `kategori`, `harga`, `stok`):

| No Etalase | Kode | Nama Produk | Kategori | Harga Satuan | Stok Awal | Asal Master |
| :---: | :---: | :--- | :--- | :---: | :---: | :---: |
| 1 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | Rp 18.000 | 30 | Master #6 (Genap) |
| 2 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | Rp 68.000 | 25 | Master #1 (Ganjil) |
| 3 | `BRG14` | Saus Sambal Ekstra Pedas 335 ml | Bumbu Dapur | Rp 15.000 | 35 | Master #14 (Genap) |
| 4 | `BRG19` | Cairan Pencuci Piring 750 ml | Perlengkapan Rumah | Rp 14.000 | 45 | Master #19 (Ganjil) |

**Tujuan Pembatasan:** Atribut `satuan` serta dua fitur agregat (`hitungTotalKuantitas` dan `hitungDiskonVoucher`) sengaja tidak disertakan pada baseline dosen agar mahasiswa membuktikan pemahaman pemodelan multi-class, enkapsulasi, dan delegasi pesan sebelum memperluas katalog.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

Detail lengkap tersedia di berkas `Soal_Program_Kasir_3a20.md` (dan `.txt`). Ringkasan tugas wajib mahasiswa (`TGS-3A20-01` s.d. `TGS-3A20-09`):

| Kode Tugas | Target Komponen | Ringkasan Modifikasi Wajib |
| :---: | :--- | :--- |
| **TGS-3A20-01** | Class `Barang_<NPM>` | Tambahkan atribut privat `satuan_NPM` bertipe string, perbarui konstruktor menjadi 6 parameter, serta tambahkan `getSatuan_NPM()` & `setSatuan_NPM()`. |
| **TGS-3A20-02** | `Barang_<NPM>::tampilkanBaris()` | Perbarui tampilan etalase menjadi **7 kolom** simetris: `No`, `Kode`, `Nama Produk`, `Kategori`, `Stok`, `Satuan`, `Harga Satuan`. |
| **TGS-3A20-03** | `ItemBelanja_<NPM>::tampilkanBarisItem()` | Tampilkan satuan di sebelah kuantitas melalui delegasi `barang.getSatuan_NPM()` (contoh: `2 Bungkus`, `1 Karung`). |
| **TGS-3A20-04** | Class `Transaksi_<NPM>` | Tambahkan method `hitungTotalKuantitas_NPM()` yang menjumlahkan seluruh unit kuantitas item di keranjang. |
| **TGS-3A20-05** | Class `Transaksi_<NPM>` | Tambahkan method `hitungDiskonVoucher_NPM(ambangBelanja, persenDiskon)` (mis. diskon 5% bila total tagihan $\ge$ Rp 50.000). |
| **TGS-3A20-06** | `cetakStruk()` & `eksporNotaBerkas()` | Cantumkan baris **Total Kuantitas Unit**, **Diskon Voucher**, dan **Total Tagihan Akhir**. |
| **TGS-3A20-07** | Katalog Etalase | Pertahankan 4 produk contoh dosen (`BRG06`, `BRG01`, `BRG14`, `BRG19`) dan tambahkan **6 produk baru bebas** dari Tabel 20 Master sehingga total etalase tepat **10 objek produk**. |
| **TGS-3A20-08** | Watermarking Identitas | Ganti nilai bawaan identitas mahasiswa (`Budi Santoso`, `22081010099`, `IF-26-PBO`) di Header & Footer dengan **Nama Lengkap, NPM, dan Kelas** sendiri (pertahankan pengembang `Rakhmat Dedi G`). |
| **TGS-3A20-09** | Penamaan Unik & Clean Main | Berikan akhiran `_NPM` pada class/atribut/method tambahan, namai berkas `Program_Kasir_3a20_<NPM>.<ekstensi>`, dan jaga blok `main()` tetap **$< 35$ baris kode**. |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Versi `3a20` berfokus pada kolaborasi objek domain transaksi. Fitur-fitur berikut **sengaja belum diterapkan** pada versi ini dan dijadwalkan untuk versi lanjutan:

1. **Versi `3a30` — Manajemen Layanan POS Penuh (Class `Kasir` / Controller):**
   - Memindahkan fungsi orkestrasi sesi multi-pelanggan, pembacaan input menu terminal, dan cetak rekapitulasi shift yang saat ini masih berupa fungsi prosedural di luar class ke dalam **Class `Kasir`**.
2. **Versi `3b` — PBO Data Persistence (*Repository Pattern* / DAO):**
   - Menambahkan lapisan penyimpanan persisten (*Repository / Data Access Object*) untuk memuat katalog `Barang` dan menyimpan riwayat `Transaksi` ke berkas CSV/JSON atau basis data SQLite.
3. **Versi `4a` & `4b` — Antarmuka Grafis (GUI Web & Mobile) Berbasis MVC:**
   - Memanfaatkan ulang tiga class inti (`Barang`, `ItemBelanja`, `Transaksi`) sebagai lapisan **Model** di balik **Controller** dan **View** grafis (Qt, JavaFX, WPF/Blazor, CustomTkinter/Flet, Laravel/PHP Web, React/Electron, Jetpack Compose, Flutter).

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

### Daftar Berkas dalam Modul `Program_Kasir_3a20`
- `README.md` — Dokumentasi eksekutif modul & panduan eksekusi lintas 9 bahasa.
- `Soal_Program_Kasir_3a20.md` & `Soal_Program_Kasir_3a20.txt` — Dokumen master spesifikasi tugas *The Missing Code* & skenario *Blackbox Testing*.
- `Program_Kasir_3a20.{cpp,java,py,js,ts,php,cs,kt,dart}` — Implementasi contoh baseline dosen identik di 9 bahasa.

### Tabel Perintah Kompilasi & Eksekusi 9 Bahasa

| Bahasa | Runtime / Kompiler Acuan | Perintah Kompilasi / Cek Sintaks & Eksekusi (Windows PowerShell) |
| :--- | :--- | :--- |
| **C++** | GCC `g++` (C++17) | `g++ -std=c++17 -Wall -Wextra Program_Kasir_3a20.cpp -o Program_Kasir_3a20.exe && .\Program_Kasir_3a20.exe` |
| **Java** | OpenJDK (`javac` / `java`) | `javac -encoding UTF-8 Program_Kasir_3a20.java && java -Dfile.encoding=UTF-8 Program_Kasir_3a20` |
| **Python** | Python 3.12 | `python -m py_compile Program_Kasir_3a20.py && python Program_Kasir_3a20.py` |
| **JavaScript** | Node.js v22/v24 | `node --check Program_Kasir_3a20.js && node Program_Kasir_3a20.js` |
| **TypeScript** | Node.js + `tsx` | `npx tsx Program_Kasir_3a20.ts` |
| **PHP** | PHP 8.4 CLI | `php -l Program_Kasir_3a20.php && php Program_Kasir_3a20.php` |
| **C#** | .NET Framework `csc` | `csc /nologo /utf8output /out:Program_Kasir_3a20.exe Program_Kasir_3a20.cs && .\Program_Kasir_3a20.exe` |
| **Kotlin** | Kotlinc + JVM | `kotlinc Program_Kasir_3a20.kt -include-runtime -d Program_Kasir_3a20.jar && java -Dfile.encoding=UTF-8 -jar Program_Kasir_3a20.jar` |
| **Dart** | Dart SDK 3.x | `dart analyze Program_Kasir_3a20.dart && dart run Program_Kasir_3a20.dart` |

---

## 6. Bedah Fitur & Pustaka Baru Lintas 9 Bahasa (Aturan 21)

Tabel berikut memetakan bagaimana konsep arsitektur `3a20` dan pustaka pendukungnya diwujudkan secara setara di 9 bahasa:

| Konsep / Fitur Teknis | C++ (Baseline) | Java / C# / Kotlin / Dart | Python / JS / TS / PHP |
| :--- | :--- | :--- | :--- |
| **Asosiasi `ItemBelanja -> Barang`** | `std::shared_ptr<Barang>` (`<memory>`) agar menunjuk objek heap tanpa salinan | Referensi objek bawaan (`Barang` / `Barang?`) | Referensi heap bawaan Python / JS / TS; *Object Handle* pada PHP 8 (`?Barang`) |
| **Agregasi `daftarItem`** | `std::vector<ItemBelanja>` (`<vector>`) | `List<ItemBelanja>` / `ArrayList<>` / `MutableList<>` | `list` (`List[ItemBelanja]`), `Array` (`ItemBelanja[]`), `array` PHP |
| **Format Kolom & Angka Ribuan** | `<iomanip>` (`setw`, `left`, `right`) + helper `formatRupiah` | `String.format` / `padLeft`/`padRight` + locale titik ribuan | Python `f"{val:<32}"` + `f"{n:,}".replace(",", ".")`; PHP `printf` + `number_format(..., 0, ',', '.')`; JS/TS `padEnd`/`padStart` |
| **Input Non-Numerik Defensif** | `<limits>` (`cin.clear()` + `cin.ignore(...)`) | `Scanner` (Java/Kotlin) / `int.TryParse` (C#) / `int.tryParse()` (Dart) | Python `try/except ValueError`; JS/TS validasi integer regex/Number; PHP `fgets(STDIN)` + `filter_var(..., FILTER_VALIDATE_INT)` |
| **Ekspor Nota `.txt`** | `std::ofstream` (`<fstream>`) | `PrintWriter` + `OutputStreamWriter` + `FileOutputStream` (Java) / `StreamWriter` + `UTF8Encoding(false)` (C#) / `File.printWriter(Charsets.UTF_8).use` (Kotlin) / `File.writeAsStringSync` (Dart) | Python `with open(..., "w", encoding="utf-8")`; Node `fs.writeFileSync`; PHP `file_put_contents()` |

---

## 7. Poin Penting Transisi Terminologi PBO & Konvensi Penamaan

### Transisi Istilah Prosedural menuju PBO
- **Variabel Lokal/Global $\rightarrow$ Atribut (*Field / Property*):** Data seperti `kode`, `stok`, `noTransaksi`, dan `uangBayar` kini melekat privat di dalam objek, bukan variabel bebas di luar.
- **Fungsi / Prosedur $\rightarrow$ Method (*Behavior*):** Fungsi manipulasi data (seperti `hitungSubtotal()`, `tambahItem()`, `prosesPelunasan()`) menjadi perilaku resmi milik class terkait.
- ***Parallel Arrays* $\rightarrow$ Koleksi Objek (`List<Barang>`):** Lima array terpisah di seri lama melebur menjadi satu daftar objek `Barang`.
- **Salinan Nilai (*Pass-by-Value*) $\rightarrow$ Referensi Objek (*Object Reference*):** `ItemBelanja` terhubung langsung ke objek `Barang` di memori heap sehingga mutasi stok saat pelunasan otomatis tersinkron ke seluruh etalase.

### Ringkasan Standar Penamaan Internasional (9 Bahasa)
- **Nama Class:** Selalu `PascalCase` di seluruh 9 bahasa (`Barang`, `ItemBelanja`, `Transaksi`).
- **Nama Method & Variabel:** `camelCase` di C++, Java, JavaScript, TypeScript, PHP, Kotlin, dan Dart; `snake_case` di Python (PEP 8); sedangkan C# memakai `PascalCase` untuk *method* publik dan `camelCase` untuk parameter/variabel lokal (.NET Guidelines).
- **Konstanta Global:** `UPPER_SNAKE_CASE` (`NAMA_PENGEMBANG`, `VERSI_PROGRAM`) di mayoritas bahasa (atau `PascalCase` konvensi C# / `lowerCamelCase` opsional di Dart).
