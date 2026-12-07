# Program Kasir Warung Makmur Jaya — Versi 3b20
## Pewarisan Lanjut: Modifier `protected`, Hierarki `Pelanggan` & Sistem Poin

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (`Program_Kasir_3b20_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3b20`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3b20.md](./Soal_Program_Kasir_3b20.md) | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3b20`

- **Topik Utama:** Pewarisan Lanjut (*Protected Visibility* & *Multi-Hierarchy Inheritance*).
- **Konsep yang Dipelajari:**
  1. **Modifier `protected` (`#`) pada `Barang`:** Atribut dasar `kode`, `nama`, `kategori`, `harga`, dan `stok` diubah dari `private` menjadi `protected` agar `BarangKonsumsi` & `BarangRumahTangga` dapat mengakses langsung atribut induk (`this.nama`, `this.harga`).
  2. **Hierarki Pewarisan Kedua (`Pelanggan`):**
     - `Pelanggan` (*superclass*): menyimpan `protected idPelanggan` dan `protected namaPelanggan`.
     - `PelangganReguler`: non-member, `hitungPoinBaru()` mengembalikan `0`.
     - `PelangganMember`: memiliki `noMember` dan `poin`; setiap total belanja **Rp 100 = 1 poin** (`totalBelanja / 100`), minimal redeem **1.000 poin** (`1 poin = Rp 1`).
  3. **Upcasting Ganda pada `Transaksi`:** `Transaksi` melayani referensi `Pelanggan` (baik Reguler maupun Member) dan memanggil `prosesPoinBelanja(totalTagihan)` secara polimorfik.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen menyediakan **4 produk acak non-sekuensial** (berbeda dari `3a30` & `3b10`) serta **2 pelanggan preset**:

| No | Kode | Nama Produk | Subclass | Atribut Khusus | Harga |
| :-: | :---: | :--- | :--- | :--- | :---: |
| 1 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | `BarangRumahTangga` | `kondisiKemasan = "BAIK"` | Rp 19.500 |
| 2 | `BRG03` | Gula Pasir Kristal Putih 1 kg | `BarangKonsumsi` | `tanggalKadaluarsa = "20-08-2027"` | Rp 16.500 |
| 3 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | `BarangRumahTangga` | `kondisiKemasan = "RUSAK_RINGAN"` | Rp 13.000 |
| 4 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | `BarangKonsumsi` | `tanggalKadaluarsa = "15-12-2026"` | Rp 18.000 |

- **Pelanggan 1:** `PLG-01` — Ibu Sari (`PelangganReguler`).
- **Pelanggan 2:** `PLG-02` — Pak Andi (`PelangganMember`, `MBR-2026-01`, poin awal `1200`).

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **Lengkapi atribut `stok` & `satuan_<NPM>` (`protected`)** pada superclass `Barang` dan konstruktor berantai `super(...)` serta tampilkan berdampingan di etalase.
2. **Perluas etalase dari 4 barang dosen menjadi tepat 10 barang acak** dari tabel master `BRG01`–`BRG20`.
3. **Implementasikan `redeemPoin_<NPM>(int jumlahPoin)`** di `PelangganMember` (tolak jika `< 1000` atau melebihi saldo `poin`; nilai tukar `1 poin = Rp 1` potongan).
4. **Integrasikan pemotongan poin** pada simulasi transaksi Member, isi biodata asli di Header/Footer, dan kumpulkan `Program_Kasir_3b20_<NPM>.java` ke branch `versi-3b20`.

---

## 4. Konteks Roadmap & Fitur Masa Depan

- **Sudah Selesai hingga `3b20`:** Enkapsulasi penuh, komposisi `Transaksi` & `Kasir`, pewarisan ganda `Barang` + `Pelanggan`, dan visibilitas `protected`.
- **Akan Hadir di Seri `3c` (Polimorfisme):**
  - `3c10`: *Method & Constructor Overloading* (`tambahItem(kode, qty)` vs `tambahItem(Barang, qty)`).
  - `3c20`: `@Override` & *Dynamic Dispatch* (`isLayakJual()` & `hitungHargaJual()`).
  - `3c30`: `instanceof` & *Downcasting* untuk mencetak detail khusus & redeem poin langsung di struk.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3b20.java](./Program_Kasir_3b20.java) | `javac Program_Kasir_3b20.java && java Program_Kasir_3b20` |
| **C++** *(Baseline)* | [Program_Kasir_3b20.cpp](./Program_Kasir_3b20.cpp) | `g++ -std=c++17 Program_Kasir_3b20.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3b20.py](./Program_Kasir_3b20.py) | `python Program_Kasir_3b20.py` |
| **JavaScript** | [Program_Kasir_3b20.js](./Program_Kasir_3b20.js) | `node Program_Kasir_3b20.js` |
| **TypeScript** | [Program_Kasir_3b20.ts](./Program_Kasir_3b20.ts) | `npx ts-node Program_Kasir_3b20.ts` |
| **PHP** | [Program_Kasir_3b20.php](./Program_Kasir_3b20.php) | `php Program_Kasir_3b20.php` |
| **C#** | [Program_Kasir_3b20.cs](./Program_Kasir_3b20.cs) | `csc Program_Kasir_3b20.cs && Program_Kasir_3b20.exe` |
| **Kotlin** | [Program_Kasir_3b20.kt](./Program_Kasir_3b20.kt) | `kotlinc Program_Kasir_3b20.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3b20.dart](./Program_Kasir_3b20.dart) | `dart run Program_Kasir_3b20.dart` |

---

## 6. Perbandingan Sintaks `protected` Lintas 9 Bahasa

| Bahasa | Cara Deklarasi `protected` | Akses di Subclass | Catatan Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `protected String nama;` | `this.nama` | Juga dapat diakses class se-package |
| **C++** | `protected: string nama;` | `nama` / `this->nama` | Blok `protected:` berlaku hingga label akses berikutnya |
| **C#** | `protected string nama;` | `this.nama` | Kombinasi `protected internal` membuka akses assembly yang sama |
| **TypeScript** | `protected nama: string;` | `this.nama` | Dicek saat compile (`tsc`), hilang saat menjadi JS |
| **PHP** | `protected string $nama;` | `$this->nama` | Subclass membaca dan mengubah properti induk langsung |
| **Kotlin** | `protected var nama: String` | `nama` | `protected` hanya untuk subclass (bukan se-package) |
| **Python** | `self._nama` *(konvensi PEP 8)* | `self._nama` | `__nama` mengalami *name mangling*, gunakan `_nama` untuk subclass |
| **JavaScript** | `this._nama` *(konvensi)* | `this._nama` | `#nama` bersifat *hard-private* (tidak diwariskan ke subclass) |
| **Dart** | `String nama;` *(library-visible)* | `nama` | Privasi Dart berbasis file/library (`_`), tidak ada keyword `protected` |
