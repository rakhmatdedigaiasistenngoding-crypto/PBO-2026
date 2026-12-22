# Program Kasir Warung Makmur Jaya — Versi 3e10
## *Persistence* (`Repository Pattern` Polimorfis): `BarangRepository` & `PelangganRepository` (CSV + Bonus `sqlite3` Python)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (*single-file*: `Program_Kasir_3e10_<NPM>.java` menggunakan berkas CSV lokal tanpa pustaka JDBC eksternal) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3e10`**. Delapan bahasa pemrograman lainnya (`C++`, `Python` [+ contoh bonus `sqlite3`], `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3e10.md](./Soal_Program_Kasir_3e10.md) | 📄 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(Bagian 2.B baris 122–162 & Bagian 3 baris 163–258)* | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3e10`

- **Topik Utama:** *Persistence Layer* berbasis ***Repository Pattern* Polimorfis** — memisahkan logika baca-tulis penyimpanan permanen dari entitas domain (`Barang`, `Pelanggan`) dan pengontrol alur (`Kasir`) melalui kontrak `BarangRepository` dan `PelangganRepository`, sambil mempertahankan seluruh pilar `3d10–3d30` (`abstract class`, `StrategiPromo`, `Diskonable`, `Cetakable`).
- **Konsep yang Dipelajari:**
  1. **Kontrak Abstraksi Repository (`interface`):**
     - `interface BarangRepository`: kontrak `muatSemua()` dan `simpanSemua(List<Barang>)`.
     - `interface PelangganRepository`: kontrak `muatSemua()` dan `simpanSemua(List<Pelanggan>)`.
  2. **Implementasi CSV Lokal & Rekonstruksi Polimorfis (*Hydration*):**
     - `CsvBarangRepository` mengelola berkas `katalog_3e10.csv` (`kode;nama;kategori;harga;stok;jenis_subclass;info_khusus`, UTF-8 tanpa BOM), otomatis melakukan *auto-seed* 4 produk baseline jika berkas belum ada, dan membangkitkan instance `BarangKonsumsi` atau `BarangRumahTangga` sesuai kolom `jenis_subclass`.
     - `CsvPelangganRepository` mengelola berkas `pelanggan_3e10.csv` (`id;nama;tipe;no_member;poin`), otomatis *auto-seed* 3 pelanggan awal jika belum ada, dan merekonstruksi `PelangganReguler` atau `PelangganMember` beserta saldo poin terakhirnya.
  3. ***Dependency Injection* (DI) & *Auto-Sync* di `Kasir`:**
     - `Kasir` menerima `BarangRepository` dan `PelangganRepository` lewat konstruktornya (*loose coupling*), memuat data awal saat `inisialisasi()`, dan langsung menyinkronkan perubahan stok serta saldo poin ke disk tepat setelah pembayaran lunas (`[PERSISTENCE]`).
  4. **Bonus Referensi Database SQLite pada Python:**
     - Berkas [Program_Kasir_3e10.py](./Program_Kasir_3e10.py) turut menyertakan `SqliteBarangRepository` dan `SqlitePelangganRepository` berbasis modul bawaan `sqlite3` (diaktifkan lewat flag `--sqlite`) sebagai bukti nyata bahwa backend penyimpanan dapat diganti tanpa mengubah logika inti `Kasir`.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen melakukan *auto-seed* **4 produk acak non-sekuensial** lintas subclass (`tanggal referensi: 01-12-2026`) ke `katalog_3e10.csv`:

| No | Kode | Nama Produk | Kategori | Subclass Konkret | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :---: | :---: |
| 1 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | `BarangKonsumsi` | Rp 34.000 | `10-12-2026` (9 hari) | **Rp 27.200** | `DISKON 20%` |
| 2 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 4.500 | `BAIK` | Rp 4.500 | `LAYAK` |
| 3 | `BRG09` | Air Mineral Galon 19 L | Minuman | `BarangKonsumsi` | Rp 20.000 | `15-10-2027` | Rp 20.000 | `LAYAK` |
| 4 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | Perlengkapan Rumah | `BarangRumahTangga` | Rp 13.000 | `RUSAK_BERAT` | Rp 13.000 | `TIDAK LAYAK` |

Daftar pelanggan awal yang di-*seed* otomatis ke `pelanggan_3e10.csv`:
- `PLG-01` — **Ibu Sari** (`Reguler`, `0 poin`)
- `PLG-02` — **Pak Andi** (`Member`, `MBR-2026-01`, saldo awal `1.200 poin`)
- `PLG-03` — **Mba Rina** (`Member`, `MBR-2026-02`, saldo awal `0 poin`)

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **`TGS-3E10-01` — Atribut `satuan_<NPM>` + Persistensi Kolom CSV ke-8 + 10 Barang Acak:** Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (lengkap dengan overload konstruktor ber-default `"unit"`), simpan dan muat kembali pada kolom ke-8 `katalog_3e10.csv`, serta perluas *seed* katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **`TGS-3E10-02` — Method `cariByKode_<NPM>(String kode)` pada `BarangRepository`:** Deklarasikan method `Barang cariByKode_<NPM>(String kode)` pada `interface BarangRepository` dan implementasikan di `CsvBarangRepository` (*case-insensitive*, mengembalikan `null` jika tidak ditemukan).
3. **`TGS-3E10-03` — Method `eksporSnapshotCsv_<NPM>(String namaFile)`:** Tambahkan method pada `CsvBarangRepository` untuk mengekspor ringkasan stok terkini (`kode;nama;stok;satuan_<NPM>;status_jual`) ke berkas snapshot baru dan panggil otomatis di akhir `tampilkanRekapitulasiShift()`.
4. **`TGS-3E10-04` — Watermarking Biodata, Uji Restart Persistensi, & Pengumpulan:** Pasang biodata asli (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) di Header, Footer, dan Nota `.txt`, lakukan 2 kali eksekusi beruntun untuk memverifikasi persistensi CSV tanpa reset, lalu kumpulkan **`Program_Kasir_3e10_<NPM>.java`** (*single-file* Java berbasis CSV lokal) ke branch **`versi-3e10`** pada repositori pribadi `PBO-2026-<NPM>`.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Dari `3d30` ke `3e10`:** Memisahkan urusan penyimpanan permanen ke lapisan *Repository* (`BarangRepository` & `PelangganRepository`) menggunakan *Dependency Injection* sehingga mutasi stok dan poin bertahan lintas sesi eksekusi program.
- **Berlanjut ke `3e20` (DAO Riwayat Transaksi — `TransaksiDao`):** Riwayat faktur transaksi dan rincian item belanja juga akan dipersistensikan secara terpisah agar penomoran faktur berlanjut otomatis (`TRX261201-003`, dst.) saat program dibuka kembali.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3e10.java](./Program_Kasir_3e10.java) | `javac Program_Kasir_3e10.java && java Program_Kasir_3e10` |
| **C++** *(Baseline)* | [Program_Kasir_3e10.cpp](./Program_Kasir_3e10.cpp) | `g++ -std=c++17 Program_Kasir_3e10.cpp -o kasir && ./kasir` |
| **Python** *(CSV & Bonus `sqlite3`)* | [Program_Kasir_3e10.py](./Program_Kasir_3e10.py) | `python Program_Kasir_3e10.py` *(CSV)* · `python Program_Kasir_3e10.py --sqlite` *(Bonus SQLite)* |
| **JavaScript** | [Program_Kasir_3e10.js](./Program_Kasir_3e10.js) | `node Program_Kasir_3e10.js` |
| **TypeScript** | [Program_Kasir_3e10.ts](./Program_Kasir_3e10.ts) | `npx tsx Program_Kasir_3e10.ts` |
| **PHP** | [Program_Kasir_3e10.php](./Program_Kasir_3e10.php) | `php Program_Kasir_3e10.php` |
| **C#** | [Program_Kasir_3e10.cs](./Program_Kasir_3e10.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3e10.kt](./Program_Kasir_3e10.kt) | `kotlinc Program_Kasir_3e10.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3e10.dart](./Program_Kasir_3e10.dart) | `dart run Program_Kasir_3e10.dart` |

---

## 6. Perbandingan Mekanisme *Repository Pattern* & I/O CSV Lintas 9 Bahasa

| Bahasa | Kontrak `Repository` | Baca/Tulis CSV UTF-8 Tanpa BOM | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `interface BarangRepository` | `BufferedReader` + `InputStreamReader` & `PrintWriter` (`StandardCharsets.UTF_8`) | Blok `try-with-resources` menutup stream otomatis dan `OutputStreamWriter` UTF-8 bebas BOM |
| **C++** | Pure virtual class (`virtual ... = 0;`) | `std::ifstream` & `std::ofstream` (`<fstream>`) | Parsing kolom memakai `std::getline(..., ';')` dan manajemen memori objek polimorfis |
| **Python** | `class BarangRepository(ABC):` + `@abstractmethod` | `open(..., encoding="utf-8-sig")` (baca) & `encoding="utf-8"` (tulis) | Mendukung pertukaran mulus `CsvBarangRepository` ke `SqliteBarangRepository` (`sqlite3` via `--sqlite`) |
| **JavaScript** | Kontrak kelas dasar / *duck typing* | `fs.readFileSync(..., 'utf8')` & `fs.writeFileSync(..., 'utf8')` | Penulisan UTF-8 di Node.js tidak menyisipkan BOM secara default |
| **TypeScript** | `interface BarangRepository` | `fs.readFileSync(..., 'utf8')` & `fs.writeFileSync(..., 'utf8')` | Tipe `Barang[]` & `Pelanggan[]` pada signature repository diperiksa saat kompilasi |
| **PHP** | `interface BarangRepository` | `fopen` / `file(..., FILE_IGNORE_NEW_LINES)` & `file_put_contents` | Rekonstruksi subclass mengembalikan objek `BarangKonsumsi` atau `BarangRumahTangga` secara dinamis |
| **C#** | `public interface IBarangRepository` / `BarangRepository` | `File.ReadAllLines(..., new UTF8Encoding(false))` & `File.WriteAllText(..., new UTF8Encoding(false))` | Wajib `new UTF8Encoding(false)` karena `Encoding.UTF8` di .NET secara default menulis BOM |
| **Kotlin** | `interface BarangRepository` | `BufferedReader` / `PrintWriter` + `.use { ... }` (`StandardCharsets.UTF_8`) | Konstruktor `Kasir` memanfaatkan *default parameter* untuk Dependency Injection yang ringkas |
| **Dart** | `abstract interface class BarangRepository` | `File.readAsLinesSync(encoding: utf8)` & `File.writeAsStringSync(..., encoding: utf8)` | `abstract interface class` memastikan repositori hanya boleh di-`implements` oleh kelas implementasi |
