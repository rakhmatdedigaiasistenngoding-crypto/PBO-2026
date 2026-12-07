# Program Kasir Warung Makmur Jaya — Versi 3b10
## Pewarisan (*Inheritance*): Single & Multi-Subclass (`Barang` $\rightarrow$ `BarangKonsumsi` & `BarangRumahTangga`)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (`Program_Kasir_3b10_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3b10`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3b10.md](./Soal_Program_Kasir_3b10.md) | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3b10`

- **Topik Utama:** Pilar Kedua PBO — **Pewarisan (*Inheritance*)**.
- **Konsep yang Dipelajari:**
  1. Mendefinisikan *subclass* yang mewarisi *superclass* (`extends Barang`).
  2. *Constructor Chaining* via `super(...)` sebagai baris pertama konstruktor *subclass*.
  3. Penambahan atribut privat khusus di tiap *subclass* sambil mempertahankan atribut *superclass* tetap `private` (modifier `protected` akan dipelajari pada Versi `3b20`).
  4. Meng-`@Override` method `tampilkanDetail()` dan `getJenisSubclass()`.
  5. **Upcasting & Polimorfisme Implisit:** Variabel bertipe `Barang` dapat menampung `BarangKonsumsi` maupun `BarangRumahTangga`, sehingga `ItemBelanja` dan `Transaksi` dari `3a30` **tetap bekerja tanpa perubahan kode**.

---

## 2. Karakteristik Data yang Disimpan

Program contoh baseline dosen menyediakan **4 produk acak non-sekuensial** (campuran ganjil & genap, berbeda dari `3a30`):

| No | Kode | Nama Produk | Subclass | Atribut Khusus | Harga |
| :-: | :---: | :--- | :--- | :--- | :---: |
| 1 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | `BarangRumahTangga` | `kondisiKemasan = "BAIK"` | Rp 14.000 |
| 2 | `BRG07` | Teh Celup Melati Kotak 25s | `BarangKonsumsi` | `tanggalKadaluarsa = "15-06-2027"` | Rp 7.500 |
| 3 | `BRG15` | Sabun Mandi Batang 85 g | `BarangRumahTangga` | `kondisiKemasan = "RUSAK_RINGAN"` | Rp 4.500 |
| 4 | `BRG12` | Mie Instan Goreng Spesial 85 g | `BarangKonsumsi` | `tanggalKadaluarsa = "05-12-2026"` | Rp 3.500 |

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **Lengkapi atribut `satuan_<NPM>` (`String`)** pada superclass `Barang_<NPM>` dan konstruktor berantai `super(...)` pada kedua subclass.
2. **Perluas `inisialisasiKatalog()`** dari 4 barang dosen menjadi **tepat 10 barang** (tambah 6 barang bebas dari `BRG01`–`BRG20`) dengan deklarasi *upcasting* ke `Barang_<NPM>`.
3. **Perbarui tabel etalase menjadi 8 kolom** (menambahkan `Satuan`) dan pastikan `tampilkanDetail()` menampilkan info khusus masing-masing subclass.
4. **Watermarking & GitHub:** Isi identitas asli pada Header/Footer, beri akhiran `_NPM` pada class/atribut baru, namai file `Program_Kasir_3b10_<NPM>.java`, jaga `main()` $\le 15$ baris, dan push ke branch `versi-3b10`.

---

## 4. Konteks Roadmap & Fitur Masa Depan

- **Belum Ada di `3b10`:**
  - Modifier `protected` (`#`) dan hierarki `Pelanggan` $\rightarrow$ `PelangganMember` (sistem poin) $\rightarrow$ **Versi `3b20`**.
  - Penolakan jual otomatis (`isLayakJual()`) untuk barang kadaluarsa / `RUSAK_BERAT` dan diskon dinamis $\rightarrow$ **Versi `3c20`**.
  - `abstract class Barang` dan `interface StrategiPromo` $\rightarrow$ **Seri `3d`**.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3b10.java](./Program_Kasir_3b10.java) | `javac Program_Kasir_3b10.java && java Program_Kasir_3b10` |
| **C++** *(Baseline)* | [Program_Kasir_3b10.cpp](./Program_Kasir_3b10.cpp) | `g++ -std=c++17 Program_Kasir_3b10.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3b10.py](./Program_Kasir_3b10.py) | `python Program_Kasir_3b10.py` |
| **JavaScript** | [Program_Kasir_3b10.js](./Program_Kasir_3b10.js) | `node Program_Kasir_3b10.js` |
| **TypeScript** | [Program_Kasir_3b10.ts](./Program_Kasir_3b10.ts) | `npx ts-node Program_Kasir_3b10.ts` |
| **PHP** | [Program_Kasir_3b10.php](./Program_Kasir_3b10.php) | `php Program_Kasir_3b10.php` |
| **C#** | [Program_Kasir_3b10.cs](./Program_Kasir_3b10.cs) | `csc Program_Kasir_3b10.cs && Program_Kasir_3b10.exe` |
| **Kotlin** | [Program_Kasir_3b10.kt](./Program_Kasir_3b10.kt) | `kotlinc Program_Kasir_3b10.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3b10.dart](./Program_Kasir_3b10.dart) | `dart run Program_Kasir_3b10.dart` |

---

## 6. Perbandingan Sintaks Pewarisan Lintas 9 Bahasa

| Bahasa | Deklarasi Subclass | Panggil Konstruktor Induk | Penanda Override | Catatan Penting |
| :--- | :--- | :--- | :--- | :--- |
| **Java** | `class Anak extends Induk` | `super(...)` | `@Override` | `super(...)` wajib di baris pertama konstruktor |
| **C++** | `class Anak : public Induk` | `: Induk(...)` | `override` | Method di induk wajib `virtual` |
| **Python** | `class Anak(Induk):` | `super().__init__(...)` | *(opsional)* | Atribut `__nama` di-mangle per class |
| **JS / TS** | `class Anak extends Induk` | `super(...)` | `override` *(TS)* | `super()` wajib sebelum `this` |
| **PHP** | `class Anak extends Induk` | `parent::__construct(...)` | *(opsional)* | Panggil `parent::tampilkanDetail()` |
| **C#** | `class Anak : Induk` | `: base(...)` | `override` | Method induk wajib `virtual` |
| **Kotlin** | `class Anak : Induk(...)` | Langsung di header | `override fun` | Class & method induk wajib `open` |
| **Dart** | `class Anak extends Induk` | `super.param` / `: super(...)` | `@override` | Dart 3 mendukung *super-parameters* |
