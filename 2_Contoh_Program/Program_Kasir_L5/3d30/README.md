# Program Kasir Warung Makmur Jaya — Versi 3d30
## *Multiple Interfaces*: `implements Diskonable, Cetakable` (+ `StrategiPromo`)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (*single-file*: `Program_Kasir_3d30_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3d30`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3d30.md](./Soal_Program_Kasir_3d30.md) | 📄 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(Bagian 2.B baris 122–162 & Bagian 3 baris 163–258)* | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3d30`

- **Topik Utama:** *Multiple Interfaces* — menggabungkan beberapa kontrak perilaku pada satu kelas melalui **`implements Diskonable, Cetakable`**, sambil tetap mempertahankan fondasi `abstract class Barang`, `abstract class Pelanggan` (`3d10`), dan `interface StrategiPromo` beserta 4 strategi promo konkret (`3d20`).
- **Konsep yang Dipelajari:**
  1. **Pemisahan Kontrak Kemampuan (*Interface Segregation Principle* / ISP):**
     - `interface Diskonable`: kontrak bagi entitas yang memiliki besaran potongan dan harga akhir (`hitungNominalDiskon()`, `hitungHargaSetelahDiskon()`, `getLabelDiskon()`).
     - `interface Cetakable`: kontrak bagi entitas lintas hierarki yang mampu memformat ringkasan teks dirinya dan mencetaknya ke konsol (`formatTeksCetak()`, `cetakKeKonsol()`).
  2. **Implementasi *Multiple Interfaces* di Entitas Inti:**
     - `abstract class Barang implements Diskonable, Cetakable`: menghitung diskon per unit (`harga - hitungHargaJual()`) sekaligus dapat diformat dan dicetak ke konsol.
     - `abstract class Pelanggan implements Cetakable` dan `class ItemBelanja implements Cetakable`: hanya mengimplementasikan `Cetakable` tanpa dipaksa memiliki kontrak diskon.
     - `class Transaksi implements Diskonable, Cetakable`: total diskon faktur merupakan gabungan `potonganPromo + potonganPoin`, dan `cetakKeKonsol()` memanggil `cetakStruk()`.
  3. **Polimorfisme Lintas Hierarki di `Kasir`:**
     - Helper `cetakDokumenCetakable(Cetakable objekCetak)` dapat mencetak `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi` secara seragam meskipun berasal dari pohon kelas yang berbeda.
     - Helper `hitungTotalPotensiDiskonEtalase()` mengiterasi etalase melalui tipe `Diskonable`, sedangkan `riwayatTransaksi` menyimpan daftar faktur sepanjang shift untuk rekapitulasi akhir.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen menguji **4 produk acak non-sekuensial** lintas subclass (`tanggal referensi: 01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass Konkret | Harga Normal | Info Khusus | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :---: | :---: |
| 1 | `BRG07` | Teh Celup Melati Kotak 25s | Minuman | `BarangKonsumsi` | Rp 7.500 | `08-12-2026` (7 hari) | **Rp 6.000** | `DISKON 20%` |
| 2 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | Perlengkapan Rumah | `BarangRumahTangga` | Rp 19.500 | `BAIK` | Rp 19.500 | `LAYAK` |
| 3 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | Sembako | `BarangKonsumsi` | Rp 28.000 | `15-08-2027` | Rp 28.000 | `LAYAK` |
| 4 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | Perlengkapan Mandi | `BarangRumahTangga` | Rp 24.000 | `RUSAK_BERAT` | Rp 24.000 | `TIDAK LAYAK` |

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **`TGS-3D30-01` — Atribut `satuan_<NPM>` (`protected`) & Ekspansi 10 Barang:** Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (buat konstruktor berparameter `satuan_<NPM>` dan pertahankan overload konstruktor tanpa `satuan_<NPM>` ber-default `"unit"`), tampilkan kolom satuan di etalase, dan perluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **`TGS-3D30-02` — Interface `Auditable_<NPM>` & Multi-Interface Ke-3:** Deklarasikan `interface Auditable_<NPM>` dengan kontrak `String getRingkasanAudit_<NPM>();`, lalu implementasikan pada `Barang` dan `Transaksi` sehingga `Transaksi` menandatangani **3 interface sekaligus** (`implements Diskonable, Cetakable, Auditable_<NPM>`).
3. **`TGS-3D30-03` — Helper Polimorfik `cetakLaporanInterface_<NPM>()` di `Kasir`:** Buat method `cetakLaporanInterface_<NPM>(List<Auditable_<NPM>> daftar)` yang mencetak ringkasan audit seluruh entitas, lalu panggil di dalam `tampilkanRekapitulasiShift()` dengan mengisi daftar dari katalog barang dan `riwayatTransaksi`.
4. **`TGS-3D30-04` — Watermarking Biodata & Pengumpulan:** Pasang biodata asli (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) pada Header, Footer, dan Nota `.txt`, uji seluruh kontrak interface, lalu kumpulkan **`Program_Kasir_3d30_<NPM>.java`** (*single-file* Java) ke branch **`versi-3d30`** pada repositori pribadi `PBO-2026-<NPM>`.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Dari `3d20` ke `3d30`:** Memperluas penggunaan *single interface* (`StrategiPromo`) menjadi ***Multiple Interfaces*** (`Diskonable` dan `Cetakable`) sehingga satu kelas dapat memiliki lebih dari satu kontrak kemampuan lintas hierarki tanpa pewarisan ganda kelas.
- **Berlanjut ke `3e10` (Persistence — DAO & Repository Polimorfis):** Data katalog barang, saldo poin member, dan riwayat transaksi akan dipisahkan ke lapisan akses data (*Data Access Object*) agar tersimpan persisten di berkas eksternal.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3d30.java](./Program_Kasir_3d30.java) | `javac Program_Kasir_3d30.java && java Program_Kasir_3d30` |
| **C++** *(Baseline)* | [Program_Kasir_3d30.cpp](./Program_Kasir_3d30.cpp) | `g++ -std=c++17 Program_Kasir_3d30.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3d30.py](./Program_Kasir_3d30.py) | `python Program_Kasir_3d30.py` |
| **JavaScript** | [Program_Kasir_3d30.js](./Program_Kasir_3d30.js) | `node Program_Kasir_3d30.js` |
| **TypeScript** | [Program_Kasir_3d30.ts](./Program_Kasir_3d30.ts) | `npx tsx Program_Kasir_3d30.ts` |
| **PHP** | [Program_Kasir_3d30.php](./Program_Kasir_3d30.php) | `php Program_Kasir_3d30.php` |
| **C#** | [Program_Kasir_3d30.cs](./Program_Kasir_3d30.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3d30.kt](./Program_Kasir_3d30.kt) | `kotlinc Program_Kasir_3d30.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3d30.dart](./Program_Kasir_3d30.dart) | `dart run Program_Kasir_3d30.dart` |

---

## 6. Perbandingan Mekanisme *Multiple Interfaces* Lintas 9 Bahasa

| Bahasa | Deklarasi *Interface* | Implementasi Jamak (*Multiple Interfaces*) | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `interface Diskonable` / `interface Cetakable` | `class Transaksi implements Diskonable, Cetakable` | `extends` dibatasi tunggal, tetapi `implements` boleh banyak interface sekaligus |
| **C++** | Pure virtual class (`virtual ... = 0;`) | `class Transaksi : public Diskonable, public Cetakable` | C++ memakai pewarisan jamak dari kelas abstrak murni tanpa data member untuk menghindari konflik state |
| **C#** | `public interface Diskonable` / `Cetakable` | `public class Transaksi : Diskonable, Cetakable` | Pemisah superclass dan interface memakai tanda titik dua (`:`) diikuti daftar interface dipisahkan koma |
| **Kotlin** | `interface Diskonable` / `interface Cetakable` | `class Transaksi(...) : Diskonable, Cetakable` | Interface ditulis tanpa tanda kurung `()` setelah titik dua karena interface tidak memiliki konstruktor |
| **Dart** | `abstract interface class Diskonable` / `Cetakable` | `class Transaksi implements Diskonable, Cetakable` | Di Dart 3+, `abstract interface class` memastikan kontrak murni yang hanya boleh di-`implements` |
| **TypeScript** | `interface Diskonable` / `interface Cetakable` | `class Transaksi implements Diskonable, Cetakable` | Kepatuhan seluruh kontrak dicek pada tahap *compile-time* lalu dihapus saat dikompilasi ke JavaScript |
| **JavaScript** | Kelas dasar kontrak / *duck typing* | Validasi kontrak method secara eksplisit | JS tidak memiliki keyword `interface` bawaan; polimorfisme lintas objek bekerja melalui kecocokan nama method |
| **Python** | `class Diskonable(ABC):` / `Cetakable(ABC):` | `class Transaksi(Diskonable, Cetakable):` | Python mendukung pewarisan jamak berbasis `ABC` + `@abstractmethod` dengan urutan resolusi *MRO* |
| **PHP** | `interface Diskonable` / `interface Cetakable` | `class Transaksi implements Diskonable, Cetakable` | PHP memverifikasi seluruh *method signature* dari semua interface yang didaftarkan saat skrip dijalankan |
