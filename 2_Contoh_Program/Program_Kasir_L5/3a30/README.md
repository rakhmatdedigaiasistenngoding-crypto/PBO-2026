# DOKUMENTASI MODUL PROGRAM KASIR WARUNG MAKMUR JAYA - VERSI 3a30

**Tema Pembelajaran:** Manajemen Layanan POS Penuh (`Class Kasir` / Controller & *Pure OOP Orchestration*), Pemisahan Visibilitas Method (`+` Public API vs `-` Private Helper), dan *Ultra-Clean Main Architecture* ($\le 15$ baris)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Lokasi Studi Kasus:** Warung Makmur Jaya — Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung

> [!NOTE]
> **Ketentuan Pengumpulan Mahasiswa (Java Saja) & Koneksi GitHub (Seri 3+):**  
> - **Bahasa Pengumpulan Wajib:** Tugas mahasiswa mulai Seri 3 dikumpulkan cukup dalam bahasa **Java** (`Program_Kasir_3a30_<NPM>.java`) ke branch **`versi-3a30`** di repositori GitHub `Private` (`PBO-2026-<NPM>`).  
> - **Referensi 8 Bahasa Lainnya:** Seluruh 8 file bahasa pemrograman lain (`C++`, `C#`, `Kotlin`, `Dart`, `TypeScript`, `JavaScript`, `Python`, `PHP`) di folder ini beserta **Bab 6** di dokumen `README.md` ini disediakan untuk bahan perbandingan lintas bahasa.  
> - **Panduan Praktis:** [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Tutorial GitHub & Branch per Versi (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)) | [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) | [Soal_Program_Kasir_3a30.md](./Soal_Program_Kasir_3a30.md)

---

## 1. Identitas & Fokus Utama Versi 3a30

| Komponen | Keterangan |
| :--- | :--- |
| **Nama Modul** | `Program_Kasir_3a30` |
| **Versi Program** | Versi `3a30` (Tahap ke-3 sekaligus puncak seri PBO murni setelah `3a10` & `3a20`) |
| **Paradigma Utama** | *Pure OOP Orchestration* (`Controller Object` tanpa fungsi prosedural statis luar) |
| **Cakupan Bahasa** | 9 Bahasa: C++, Java, Python, JavaScript, TypeScript, PHP, C#, Kotlin, Dart |
| **Fokus Arsitektur** | Membungkus orkestrasi sesi kasir ke **`Class Kasir`** (4 class: `Barang`, `ItemBelanja`, `Transaksi`, `Kasir`), memisahkan Public API (`+`) vs Private Helper (`-`), serta menyusutkan `main()` menjadi $\le 15$ baris kode |

### Evolusi Arsitektur dari Versi `3a20` ke `3a30`
1. **Penghapusan Seluruh Fungsi Prosedural Luar:** Pada `3a20`, `Barang`, `ItemBelanja`, dan `Transaksi` sudah berbentuk class, namun `inisialisasiKatalog()`, `tampilkanTabelEtalase()`, `buatNomorTransaksi()`, `bacaBilanganBulat()`, `layaniTransaksiPelanggan()`, `konfirmasiLanjutSesi()`, `tampilkanRekapitulasiShift()`, dan `formatRupiah()` masih berupa fungsi statis prosedural di luar domain class. Di `3a30`, seluruh fungsi tersebut dipindahkan ke dalam **`Class Kasir`**.
2. **Enkapsulasi *State* Operasional Shift:** Variabel lokal `etalase`, `totalPelanggan`, dan `totalOmset` yang sebelumnya hidup di `main()` kini menjadi atribut privat (`-`) di dalam objek `Kasir` (`prefixTransaksi`, `etalase`, `totalPelangganTerlayani`, `totalOmsetShift`, dan pembaca input terminal).
3. **Pembuktian Visibilitas Method (`+` Public vs `-` Private Helper):**
   - **Public API (`+`):** `jalankanShift()`, `prosesSatuPelanggan()`, `tampilkanTabelEtalase()`, `tampilkanRekapitulasiShift()`, `tampilkanHeaderProgram()`, `tampilkanFooterProgram()`, serta accessor getters.
   - **Private Helpers (`-`):** `inisialisasiKatalog()`, `buatNomorTransaksi()`, `bacaBilanganBulat()`, `konfirmasiLanjutSesi()`, dan `formatRupiah()` dikunci sebagai method privat internal yang hanya dipanggil oleh logika internal `Kasir`.
4. **Ultra-Clean `main()` ($\le 15$ Baris Kode):** Fungsi `main()` cukup menginstansiasi `Kasir("TRX261130-")` lalu memanggil `jalankanShift()`.

---

## 2. Karakteristik Data pada Program Contoh Dosen

Mengacu pada metode evaluasi *The Missing Code* (Aturan 9), program contoh dosen sengaja hanya mendemonstrasikan **tepat 4 objek `Barang`** yang dipilih secara acak non-sekuensial (gabungan nomor urut ganjil & genap dari 20 inventaris master, berbeda dari `3a10` & `3a20`) dengan **5 atribut per objek** (`kode`, `nama`, `kategori`, `harga`, `stok`):

| No Etalase | Kode | Nama Produk | Kategori | Harga Satuan | Stok Awal | Asal Master |
| :---: | :---: | :--- | :--- | :---: | :---: | :---: |
| 1 | `BRG11` | Biskuit Kelapa Kaleng 450 g | Makanan Ringan | Rp 25.000 | 20 | Master #11 (Ganjil) |
| 2 | `BRG04` | Tepung Terigu Serbaguna 1 kg | Sembako | Rp 12.000 | 35 | Master #4 (Genap) |
| 3 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | Rp 21.000 | 30 | Master #13 (Ganjil) |
| 4 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | Perlengkapan Mandi | Rp 24.000 | 25 | Master #16 (Genap) |

**Tujuan Pembatasan:** Atribut `satuan`, fitur keanggotaan member pada `Transaksi` (`statusMember`, `hitungDiskonMember`, `hitungTotalAkhir`), serta statistik member shift pada `Kasir` (`totalDiskonDiberikan`, `jumlahTransaksiMember`) sengaja tidak disertakan pada baseline dosen agar mahasiswa melengkapinya sendiri sebagai tugas *The Missing Code*.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

Detail lengkap tersedia di berkas [Soal_Program_Kasir_3a30.md](./Soal_Program_Kasir_3a30.md) (dan `.txt`). Ringkasan tugas wajib mahasiswa (`TGS-3A30-01` s.d. `TGS-3A30-08`):

| Kode Tugas | Target Komponen | Ringkasan Modifikasi Wajib |
| :---: | :--- | :--- |
| **TGS-3A30-01** | Class `Barang_<NPM>` & `Kasir_<NPM>` | Tambahkan atribut privat `satuan_NPM`, perbarui konstruktor 6 parameter, tambah getter/setter satuan, serta perbarui tampilan etalase menjadi **7 kolom** simetris. |
| **TGS-3A30-02** | `ItemBelanja_<NPM>::tampilkanBarisItem()` | Tampilkan satuan di samping kuantitas melalui delegasi `barang.getSatuan_NPM()` (contoh: `2 Kaleng`, `1 Bungkus`). |
| **TGS-3A30-03** | Class `Transaksi_<NPM>` | Tambahkan `statusMember_NPM`, `hitungDiskonMember_NPM()` (diskon **5%** jika member), dan `hitungTotalAkhir_NPM()`, serta sesuaikan pelunasan dan ekspor struk. |
| **TGS-3A30-04** | Class `Kasir_<NPM>` | Tambahkan dua atribut statistik privat `totalDiskonDiberikan_NPM` dan `jumlahTransaksiMember_NPM` (`= 0` di konstruktor) beserta getter publiknya. |
| **TGS-3A30-05** | `Kasir_<NPM>::prosesSatuPelanggan()` | Minta input status member (`1: Ya / 0: Bukan`), validasi pembayaran terhadap `hitungTotalAkhir_NPM()`, dan perbarui `totalDiskonDiberikan_NPM`, `jumlahTransaksiMember_NPM`, serta `totalOmsetShift`. |
| **TGS-3A30-06** | `Kasir_<NPM>::tampilkanRekapitulasiShift()` | Cetak dua baris statistik tambahan: **Jumlah Transaksi Member** dan **Total Diskon Diberikan**. |
| **TGS-3A30-07** | `Kasir_<NPM>::inisialisasiKatalog()` | Pertahankan 4 produk contoh dosen (`BRG11`, `BRG04`, `BRG13`, `BRG16`) dan tambahkan **6 produk baru bebas** dari Tabel 20 Master sehingga etalase berisi tepat **10 objek produk** lengkap dengan `satuan_NPM`. |
| **TGS-3A30-08** | Watermarking, `main() <= 15`, & GitHub | Lengkapi identitas mahasiswa asli, pakai akhiran `_NPM` pada class/komponen baru, namai file `Program_Kasir_3a30_<NPM>.java`, jaga `main()` $\le 15$ baris, dan push ke branch **`versi-3a30`**. |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan

Versi `3a30` menutup rangkaian fondasi **Pure OOP** di memori RAM. Langkah evolusi berikutnya setelah `3a30` adalah:

1. **Versi `3b` — PBO Data Persistence (*Repository Pattern* / DAO):**
   - Menambahkan lapisan penyimpanan persisten (*Repository / Data Access Object*) di belakang `Kasir` untuk memuat katalog `Barang` dan menyimpan riwayat `Transaksi` ke berkas CSV/JSON atau basis data SQLite.
2. **Versi `4a` & `4b` — Antarmuka Grafis (GUI Desktop/Web & Mobile) Berbasis MVC:**
   - Memanfaatkan ulang `Barang`, `ItemBelanja`, dan `Transaksi` sebagai **Model**, berevolusi dari `Kasir` konsol menjadi **Controller** antarmuka grafis, serta menghubungkannya ke **View** modern (JavaFX, Qt, WPF/Blazor, CustomTkinter/Flet, Laravel/PHP Web, React/Electron, Jetpack Compose, Flutter).

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

### Daftar Berkas dalam Modul `Program_Kasir_3a30`
- `README.md` — Dokumentasi eksekutif modul & panduan eksekusi lintas 9 bahasa.
- `Soal_Program_Kasir_3a30.md` & `Soal_Program_Kasir_3a30.txt` — Dokumen master spesifikasi tugas *The Missing Code* & skenario *Blackbox Testing*.
- `Materi dan Tutorial Tambahan/` — Sub-folder berisi panduan setup VS Code 9 bahasa, tutorial GitHub (`PDF` + `MD` + `assets/`), dan panduan transisi menuju PBO.
- `Program_Kasir_3a30.{cpp,java,py,js,ts,php,cs,kt,dart}` — Implementasi contoh baseline dosen identik di 9 bahasa.

### Tabel Perintah Kompilasi & Eksekusi 9 Bahasa

| Bahasa | Runtime / Kompiler Acuan | Perintah Kompilasi / Cek Sintaks & Eksekusi (Windows PowerShell) |
| :--- | :--- | :--- |
| **C++** | GCC `g++` (C++17) | `g++ -std=c++17 -Wall -Wextra Program_Kasir_3a30.cpp -o Program_Kasir_3a30.exe && .\Program_Kasir_3a30.exe` |
| **Java** | OpenJDK (`javac` / `java`) | `javac -encoding UTF-8 Program_Kasir_3a30.java && java -Dfile.encoding=UTF-8 Program_Kasir_3a30` |
| **Python** | Python 3.12 | `python -m py_compile Program_Kasir_3a30.py && python Program_Kasir_3a30.py` |
| **JavaScript** | Node.js v22/v24 | `node --check Program_Kasir_3a30.js && node Program_Kasir_3a30.js` |
| **TypeScript** | Node.js + `tsx` | `npx tsx Program_Kasir_3a30.ts` |
| **PHP** | PHP 8.4 CLI | `php -l Program_Kasir_3a30.php && php Program_Kasir_3a30.php` |
| **C#** | .NET Framework `csc` | `csc /nologo /utf8output /out:Program_Kasir_3a30.exe Program_Kasir_3a30.cs && .\Program_Kasir_3a30.exe` |
| **Kotlin** | Kotlinc + JVM | `kotlinc Program_Kasir_3a30.kt -include-runtime -d Program_Kasir_3a30.jar && java -Dfile.encoding=UTF-8 -jar Program_Kasir_3a30.jar` |
| **Dart** | Dart SDK 3.x | `dart analyze Program_Kasir_3a30.dart && dart run Program_Kasir_3a30.dart` |

---

## 6. Bedah Fitur & Pustaka Baru Lintas 9 Bahasa (Aturan 21)

Tabel berikut memetakan cara mewujudkan **`Class Kasir` (*Pure OOP Controller*)**, enkapsulasi *private helpers*, dan kepemilikan stream input di dalam objek pada 9 bahasa:

| Konsep / Fitur Teknis | C++ (Baseline) | Java / C# / Kotlin / Dart | Python / JS / TS / PHP |
| :--- | :--- | :--- | :--- |
| **Enkapsulasi *Controller* (`Kasir`)** | `class Kasir` dengan blok `private:` (`etalase`, `inisialisasiKatalog`, dll) & `public:` (`jalankanShift`) | Modifier `private` (Java/C#/Kotlin); awalan `_` (*library-private*) di Dart | Python: awalan `_` (`_inisialisasi_katalog`); JS: ES2022 `#privateMethod()`; TS: `private`; PHP: `private function` |
| **Kepemilikan Pembaca Input (`stdin`)** | `Kasir` memakai `std::cin` dengan helper privat `bacaBilanganBulat()` & `bersihkanInputRusak()` | Java/Kotlin: field privat `Scanner(System.in)`; C#: `Console.ReadLine()` + `int.TryParse`; Dart: `stdin.readLineSync()` | Python: `input()` dalam `try/except`; JS/TS: field privat `#rl` / `private rl` (`readline`) ditutup pada akhir `jalankanShift()`; PHP: `fgets(STDIN)` |
| **Ekspose Etalase Secara Aman (`getEtalase`)** | `const vector<shared_ptr<Barang>>&` (*const reference*) | `Collections.unmodifiableList(...)` (Java), `IList<Barang>` via `AsReadOnly()` (C#), `List<Barang>` (Kotlin/Dart) | Python `tuple(...)` / salinan `list`; JS/TS `[...this.#etalase]`; PHP array salinan |
| **Ultra-Clean `main()` ($\le 15$ baris)** | `int main()` instansiasi `Kasir kasir("TRX261130-");` -> `kasir.jalankanShift();` | Class utama Java/C# hanya berisi `main`/`Main`; Kotlin/Dart `main()` cukup 2–3 baris | `def main()`, `async function main()`, `function main()` hanya membuat objek `Kasir` dan memanggil `jalankanShift()` / `jalankan_shift()` |

---

## 7. Poin Penting Transisi Terminologi PBO & Konvensi Penamaan

### Transisi dari Orkestrasi Prosedural menuju *Pure OOP Controller*
- **Fungsi Orkestrasi Global $\rightarrow$ Method Controller (`Kasir`):** Fungsi `layaniTransaksiPelanggan()` dan `tampilkanRekapitulasiShift()` kini menjadi perilaku milik objek `Kasir` (`prosesSatuPelanggan()`, `tampilkanRekapitulasiShift()`).
- **Variabel Lokal Shift di `main()` $\rightarrow$ Atribut Privat Objek:** `totalPelangganTerlayani` dan `totalOmsetShift` tersimpan aman di dalam instansi `Kasir`, sehingga program dapat menampung lebih dari satu sesi kasir secara independen bila kelak diperluas.
- **Helper Bebas $\rightarrow$ *Private Helper Method* (`-`):** Fungsi internal seperti `formatRupiah()`, `buatNomorTransaksi()`, dan `bacaBilanganBulat()` dienkapsulasi sebagai `private` di dalam `Kasir`, tidak lagi tercecer di ruang lingkup global.

### Ringkasan Standar Penamaan Internasional (9 Bahasa)
- **Nama Class:** Selalu `PascalCase` di seluruh 9 bahasa (`Barang`, `ItemBelanja`, `Transaksi`, `Kasir`).
- **Nama Method & Variabel:** `camelCase` di C++, Java, JavaScript, TypeScript, PHP, Kotlin, dan Dart; `snake_case` di Python (PEP 8); sedangkan C# memakai `PascalCase` untuk method publik/privat tertentu sesuai konvensi `.NET` atau `camelCase` untuk field privat/parameter.
- **Konstanta Identitas:** `UPPER_SNAKE_CASE` di mayoritas bahasa (atau `lowerCamelCase` di Dart sesuai *Effective Dart*).
