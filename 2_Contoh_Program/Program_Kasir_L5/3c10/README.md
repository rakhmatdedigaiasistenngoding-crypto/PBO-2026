# Program Kasir Warung Makmur Jaya — Versi 3c10
## Polimorfisme Statis: *Method Overloading* & *Constructor Overloading*

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (`Program_Kasir_3c10_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3c10`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3c10.md](./Soal_Program_Kasir_3c10.md) | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3c10`

- **Topik Utama:** Polimorfisme Statis (*Compile-Time Polymorphism* — *Overloading*).
- **Konsep yang Dipelajari:**
  1. ***Constructor Overloading* (`this(...)` / Constructor Delegation):**
     - `BarangRumahTangga` menyediakan konstruktor lengkap (6 parameter) dan konstruktor ringkas (5 parameter dengan default `kondisiKemasan = "BAIK"`).
     - `PelangganMember` menyediakan konstruktor lengkap (4 parameter) dan konstruktor member baru (3 parameter dengan default `poin = 0`).
  2. ***Method Overloading* (`Transaksi.tambahItem(...)`):**
     - `tambahItem(Barang barang, int kuantitas)` — menambah produk sesuai kuantitas eksplisit.
     - `tambahItem(Barang barang)` — mode cepat 1 unit (mendelegasikan `kuantitas = 1`).
     - `tambahItem(String kodeBarang, int kuantitas, List<Barang> etalase)` — scan SKU *case-insensitive* lalu mendelegasikan ke versi utama.
  3. **Integrasi Menu POS `Kasir`:** Mode `[1-4]` (normal), `[9]` (overload cepat 1 unit), dan `[8]` (overload scan kode SKU).

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen menyediakan **4 produk acak baru non-sekuensial** (berbeda dari `3a30`, `3b10`, & `3b20`) serta **3 profil pelanggan**:

| No | Kode | Nama Produk | Subclass | Atribut Khusus | Harga | Stok |
| :-: | :---: | :--- | :--- | :--- | :---: | :---: |
| 1 | `BRG02` | Minyak Goreng Sawit 2 L | `BarangKonsumsi` | `tanggalKadaluarsa = "10-09-2027"` | Rp 34.000 | 30 |
| 2 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | `BarangRumahTangga` | `kondisiKemasan = "BAIK"` *(overload 5 arg)* | Rp 13.500 | 40 |
| 3 | `BRG08` | Susu Kental Manis Putih 370 g | `BarangKonsumsi` | `tanggalKadaluarsa = "22-11-2026"` | Rp 12.500 | 45 |
| 4 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | `BarangKonsumsi` | `tanggalKadaluarsa = "05-06-2027"` | Rp 15.000 | 35 |

- **Pelanggan 1:** `PLG-01` — Ibu Sari (`PelangganReguler`).
- **Pelanggan 2:** `PLG-02` — Pak Andi (`PelangganMember`, `MBR-2026-01`, poin awal `1200` — konstruktor 4 arg).
- **Pelanggan 3:** `PLG-03` — Mba Rina (`PelangganMember`, `MBR-2026-02`, poin awal `0` — konstruktor **overload** 3 arg).

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **Lengkapi atribut `satuan_<NPM>` (`protected`)** pada `Barang`, seluruh konstruktor anak, dan tampilkan pada etalase, lalu perluas katalog dari 4 barang menjadi **10 barang acak** (`BRG01–BRG20`).
2. **Tambahkan Constructor Overload pada `BarangKonsumsi`** tanpa `tanggalKadaluarsa` yang mengisi nilai default `"31-12-2027"` melalui `this(...)`.
3. **Implementasikan Method Overload `tambahItem_<NPM>(String kodeBarang, List<Barang> etalase)`** di `Transaksi` untuk menambah tepat **1 unit** berdasarkan pencarian kode SKU.
4. **Uji fitur & pasang watermarking biodata** pada Header/Footer dan kumpulkan `Program_Kasir_3c10_<NPM>.java` ke branch `versi-3c10`.

---

## 4. Konteks Roadmap & Fitur Masa Depan

- **Sudah Selesai hingga `3c10`:** Enkapsulasi, komposisi POS, pewarisan ganda (`Barang` + `Pelanggan`), modifier `protected`, serta polimorfisme statis (*overloading*).
- **Akan Hadir di Versi Berikutnya:**
  - `3c20`: Polimorfisme Dinamis (`@Override` `isLayakJual()` & `hitungHargaJual()` — diskon barang rusak ringan / mendekati kadaluarsa).
  - `3c30`: `instanceof` & *Downcasting* Spesifik Subclass untuk laporan kadaluarsa/kemasan & redeem poin di struk.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3c10.java](./Program_Kasir_3c10.java) | `javac Program_Kasir_3c10.java && java Program_Kasir_3c10` |
| **C++** *(Baseline)* | [Program_Kasir_3c10.cpp](./Program_Kasir_3c10.cpp) | `g++ -std=c++17 Program_Kasir_3c10.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3c10.py](./Program_Kasir_3c10.py) | `python Program_Kasir_3c10.py` |
| **JavaScript** | [Program_Kasir_3c10.js](./Program_Kasir_3c10.js) | `node Program_Kasir_3c10.js` |
| **TypeScript** | [Program_Kasir_3c10.ts](./Program_Kasir_3c10.ts) | `npx tsx Program_Kasir_3c10.ts` |
| **PHP** | [Program_Kasir_3c10.php](./Program_Kasir_3c10.php) | `php Program_Kasir_3c10.php` |
| **C#** | [Program_Kasir_3c10.cs](./Program_Kasir_3c10.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3c10.kt](./Program_Kasir_3c10.kt) | `kotlinc Program_Kasir_3c10.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3c10.dart](./Program_Kasir_3c10.dart) | `dart run Program_Kasir_3c10.dart` |

---

## 6. Perbandingan Mekanisme *Overloading* Lintas 9 Bahasa

| Bahasa | Dukungan Native Overloading? | Cara Implementasi di Modul `3c10` | Catatan Teknis Penting |
| :--- | :---: | :--- | :--- |
| **Java** | Ya (Static) | Multi-konstruktor `this(...)` & 3 method `tambahItem(...)` | Resolusi terjadi saat *compile-time* berdasarkan tipe & jumlah argumen |
| **C++** | Ya (Static) | Constructor delegation `: Class(...)` & 3 overload `tambahItem` | Hati-hati dengan konversi implisit pointer/string literal |
| **C#** | Ya (Static) | Constructor `: this(...)` & 3 overload `TambahItem(...)` | Juga mendukung *optional arguments*, namun overload eksplisit lebih jelas |
| **Kotlin** | Ya (Static) | `constructor(...) : this(...)` & 3 `fun tambahItem(...)` | Kotlin juga mendukung *default parameter* & `@JvmOverloads` |
| **TypeScript** | Ya (Compile-time) | Overload signatures di atas 1 implementation body | Tipe dicek `tsc`; pada JS hasil transpilasi menjadi type dispatch |
| **Python** | Tidak Native | Default argumen (`= 0`, `= "BAIK"`) + `isinstance()` dispatch | Method bernama sama di Python akan menimpa (*overwrite*) definisi sebelumnya |
| **JavaScript** | Tidak Native | Default parameter + `typeof` / `instanceof` dispatch | Fungsi dengan nama sama pada satu class akan menimpa definisi lama |
| **PHP** | Tidak Native | Default parameter + union type `Barang\|string` | PHP `8.x` memakai union types & default parameter alih-alih multi-signature |
| **Dart** | Tidak Native | Optional positional `[int kuantitas = 1]` + `is String` check | Dart sengaja tidak mendukung method overloading agar sintaks ringkas |
