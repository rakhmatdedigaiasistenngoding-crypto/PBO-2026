# Program Kasir Warung Makmur Jaya — Versi 3c20
## Polimorfisme Dinamis: `@Override` & *Dynamic Dispatch* (`isLayakJual()` & `hitungHargaJual()`)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (`Program_Kasir_3c20_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3c20`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3c20.md](./Soal_Program_Kasir_3c20.md) | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3c20`

- **Topik Utama:** Polimorfisme Dinamis (*Runtime Polymorphism / Dynamic Method Dispatch*).
- **Konsep yang Dipelajari:**
  1. **Kontrak Polimorfik pada Superclass `Barang`:** Mendefinisikan `isLayakJual()` (default `stok > 0`), `hitungHargaJual()` (default `this.harga`), dan `getLabelStatusJual()`.
  2. **Override Bisnis di `BarangKonsumsi`** *(tanggal referensi shift `01-12-2026`)*:
     - Menolak transaksi jika kedaluwarsa (`sisaHari < 0` $\rightarrow$ `isLayakJual() == false`).
     - Memberi **diskon obral cepat 20%** jika sisa hari $0 \dots 14$ (`hitungHargaJual() = harga * 80 / 100`).
  3. **Override Bisnis di `BarangRumahTangga`:**
     - Menolak transaksi jika kemasan **`RUSAK_BERAT`** (`isLayakJual() == false`).
     - Memberi **diskon kemasan 15%** jika **`RUSAK_RINGAN`** (`hitungHargaJual() = harga * 85 / 100`).
  4. **Pemanggilan Tanpa `instanceof`:** `ItemBelanja.hitungSubtotal()` memanggil `barang.hitungHargaJual()`, dan `Transaksi.tambahItem()` memeriksa `barang.isLayakJual()` melalui referensi induk `Barang`.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen menguji **4 skenario bisnis berbeda** dalam satu etalase (`tanggal referensi: 01-12-2026`):

| No | Kode | Nama Produk | Subclass | Kondisi / Kadaluarsa | Harga Normal | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | `BarangKonsumsi` | `15-10-2027` | Rp 68.000 | Rp 68.000 | `LAYAK` |
| 2 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | `BarangKonsumsi` | `10-12-2026` (9 hari) | Rp 28.000 | **Rp 22.400** | `DISKON 20%` |
| 3 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | `BarangRumahTangga` | `RUSAK_RINGAN` | Rp 24.000 | **Rp 20.400** | `DISKON 15%` |
| 4 | `BRG09` | Air Mineral Galon 19 L | `BarangKonsumsi` | `01-11-2026` (lewat) | Rp 20.000 | Rp 20.000 | `TIDAK LAYAK` |

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **Tambahkan atribut `satuan_<NPM>` (`protected`)** dan perluas etalase menjadi **10 barang acak** (sertakan minimal 1 produk `RUSAK_BERAT` seperti `BRG15` untuk menguji penolakan `BarangRumahTangga`).
2. **Buat method polimorfik `getAlasanDiskon_<NPM>()`** pada `Barang` beserta `@Override` di `BarangKonsumsi` & `BarangRumahTangga`.
3. **Tampilkan keterangan hemat** pada struk / ringkasan belanja apabila `hitungHargaJual() < getHarga()`.
4. **Pasang biodata asli** pada Header/Footer dan kumpulkan `Program_Kasir_3c20_<NPM>.java` ke branch `versi-3c20`.

---

## 4. Konteks Roadmap & Fitur Masa Depan

- **Sudah Selesai hingga `3c20`:** Polimorfisme statis (*overloading*) & polimorfisme dinamis (`@Override` + *dynamic dispatch*).
- **Akan Hadir di Versi Berikutnya:**
  - `3c30`: `instanceof` & *Downcasting* untuk mencetak detail spesifik subclass (tanggal kedaluwarsa / kondisi kemasan) serta penukaran poin member langsung pada struk kasir.
  - `3d10`: Abstraksi murni (`abstract class Barang`).

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3c20.java](./Program_Kasir_3c20.java) | `javac Program_Kasir_3c20.java && java Program_Kasir_3c20` |
| **C++** *(Baseline)* | [Program_Kasir_3c20.cpp](./Program_Kasir_3c20.cpp) | `g++ -std=c++17 Program_Kasir_3c20.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3c20.py](./Program_Kasir_3c20.py) | `python Program_Kasir_3c20.py` |
| **JavaScript** | [Program_Kasir_3c20.js](./Program_Kasir_3c20.js) | `node Program_Kasir_3c20.js` |
| **TypeScript** | [Program_Kasir_3c20.ts](./Program_Kasir_3c20.ts) | `npx tsx Program_Kasir_3c20.ts` |
| **PHP** | [Program_Kasir_3c20.php](./Program_Kasir_3c20.php) | `php Program_Kasir_3c20.php` |
| **C#** | [Program_Kasir_3c20.cs](./Program_Kasir_3c20.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3c20.kt](./Program_Kasir_3c20.kt) | `kotlinc Program_Kasir_3c20.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3c20.dart](./Program_Kasir_3c20.dart) | `dart run Program_Kasir_3c20.dart` |

---

## 6. Perbandingan Mekanisme *Dynamic Dispatch* Lintas 9 Bahasa

| Bahasa | Keyword pada Induk | Keyword pada Subclass | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `public int hitungHargaJual()` *(virtual by default)* | `@Override` *(opsional tapi sangat dianjurkan)* | Seluruh non-static, non-final, non-private method bersifat virtual |
| **C++** | `virtual int hitungHargaJual() const` | `int hitungHargaJual() const override` | Wajib ada `virtual` di induk agar pointer/referensi memakai vtable |
| **C#** | `public virtual int HitungHargaJual()` | `public override int HitungHargaJual()` | Method tidak virtual secara default di C# (seperti C++) |
| **Kotlin** | `open fun hitungHargaJual(): Int` | `override fun hitungHargaJual(): Int` | Class & method bersifat `final` by default, wajib `open` agar bisa di-override |
| **TypeScript** | `public hitungHargaJual(): number` | `public override hitungHargaJual(): number` | Modifier `override` dicek saat kompilasi oleh TypeScript |
| **Python** | `def hitung_harga_jual(self)` | `def hitung_harga_jual(self)` | Semua method selalu dynamic lookup lewat MRO |
| **JavaScript** | `hitungHargaJual()` | `hitungHargaJual()` | Dynamic dispatch via rantai prototipe (`prototype chain`) |
| **PHP** | `public function hitungHargaJual(): int` | `public function hitungHargaJual(): int` | Semua non-final public/protected method selalu dynamic |
| **Dart** | `int hitungHargaJual()` | `@override int hitungHargaJual()` | Anotasi `@override` dicek oleh `dart analyze` |
