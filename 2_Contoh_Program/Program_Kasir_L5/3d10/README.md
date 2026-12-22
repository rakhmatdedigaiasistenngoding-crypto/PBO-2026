# Program Kasir Warung Makmur Jaya — Versi 3d10
## Abstraksi Murni: `abstract class Barang` & `abstract class Pelanggan` (Kontrak *Abstract Method*)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (*single-file*: `Program_Kasir_3d10_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3d10`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3d10.md](./Soal_Program_Kasir_3d10.md) | 📄 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(Bagian 2.B baris 122–162 & Bagian 3 baris 163–258)* | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3d10`

- **Topik Utama:** Abstraksi Murni — `abstract class Barang` & `abstract class Pelanggan` beserta kontrak *abstract method* (pada tahap ini belum memakai *interface* `StrategiPromo`, `Diskonable`, maupun `Cetakable` yang akan dibahas di `3d20`–`3d30`).
- **Konsep yang Dipelajari:**
  1. **Proteksi *Compile-Time* dengan `abstract class` (`Barang` & `Pelanggan`):**
     - Mengubah `Barang` dan `Pelanggan` menjadi `abstract class` sehingga mustahil diinstansiasi langsung menjadi objek generik (`new Barang(...)` atau `new Pelanggan(...)`).
     - Tetap mempertahankan seluruh atribut `protected` serta method konkret bersama (`getKode()`, `isStokCukup()`, `kurangiStok()`, `tampilkanBaris()`, `formatRupiah()`, dll.).
  2. **Kontrak *Abstract Method* Wajib pada Subclass:**
     - `abstract class Barang` mewajibkan 5 kontrak: `isLayakJual()`, `hitungHargaJual()`, `getLabelStatusJual()`, `getJenisSubclass()`, dan `getInfoKhusus()`.
     - `abstract class Pelanggan` mewajibkan 4 kontrak: `getJenisPelanggan()`, `hitungPoinBaru(int)`, `prosesPoinBelanja(int)`, dan `tampilkanInfo()`.
     - Setiap subclass konkret (`BarangKonsumsi`, `BarangRumahTangga`, `PelangganReguler`, `PelangganMember`) dipaksa oleh compiler untuk mengimplementasikan seluruh kontrak tersebut.
  3. **Penyederhanaan Struk dengan `getInfoKhusus()` & Pertahanan `redeemPoin()`:**
     - `Transaksi.cetakStruk()` dan `eksporNotaBerkas()` cukup memanggil `b.getInfoKhusus()` secara polimorfik tanpa perlu pemeriksaan `instanceof` untuk mencetak `[Info Konsumsi | Exp: ...]` maupun `[Info Rumah Tangga | Kemasan: ...]`.
     - *Safe downcasting* `instanceof PelangganMember` tetap dipertahankan khusus untuk fitur `redeemPoin()`, bersamaan dengan seluruh *overloading* (`3c10`) dan aturan diskon `@Override` (`3c20`: 20% konsumsi $\le 14$ hari, 15% `RUSAK_RINGAN`).

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen menguji **4 skenario produk acak** lintas subclass (`tanggal referensi: 01-12-2026`):

| No | Kode | Nama Produk | Subclass Konkret | Kondisi / Kadaluarsa | Harga Normal | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| 1 | `BRG11` | Biskuit Kelapa Kaleng 450 g | `BarangKonsumsi` | `09-12-2026` (8 hari) | Rp 25.000 | **Rp 20.000** | `DISKON 20%` |
| 2 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | `BarangRumahTangga` | `RUSAK_RINGAN` | Rp 13.000 | **Rp 11.050** | `DISKON 15%` |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | `BarangKonsumsi` | `18-11-2027` | Rp 16.500 | Rp 16.500 | `LAYAK` |
| 4 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | `BarangRumahTangga` | `RUSAK_BERAT` | Rp 24.000 | Rp 24.000 | `TIDAK LAYAK` |

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **`TGS-3D10-01` — Atribut `satuan_<NPM>` (`protected`) & Ekspansi 10 Barang:** Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (pertahankan overload konstruktor tanpa `satuan_<NPM>` dengan nilai default `"unit"`), tampilkan kolom satuan di etalase, dan perluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **`TGS-3D10-02` — *Abstract Method* `getRekomendasiPenanganan_<NPM>()`:** Deklarasikan pada `abstract class Barang`, implementasikan pada `BarangKonsumsi` dan `BarangRumahTangga`, lalu tampilkan pada `tampilkanDetail()`.
3. **`TGS-3D10-03` — *Abstract Method* `hitungMaksimalRedeem_<NPM>(int totalBelanja)`:** Deklarasikan pada `abstract class Pelanggan`, kembalikan `0` pada `PelangganReguler`, dan `Math.min(this.poin, Math.max(0, totalBelanja))` pada `PelangganMember`.
4. **`TGS-3D10-04` — Watermarking Biodata & Pengumpulan:** Pasang biodata asli (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) pada Header, Footer, dan Nota, verifikasi seluruh skenario kontrak abstrak, lalu kumpulkan `Program_Kasir_3d10_<NPM>.java` (*single-file*) ke branch **`versi-3d10`**.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Dari `3c30` ke `3d10`:** Menutup celah desain kelas induk konkret dengan mengubah `Barang` dan `Pelanggan` menjadi `abstract class` berkontrak penuh, serta menyederhanakan pencetakan detail produk di struk lewat `getInfoKhusus()`.
- **Berlanjut ke `3d20` & `3d30`:** Pengenalan *Interface* Murni (`StrategiPromo`: `PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling`) pada `3d20` dan *Multiple Interfaces* (`implements Diskonable, Cetakable`) pada `3d30` — fitur interface tersebut **belum digunakan** pada `3d10` agar fokus pembelajaran tertuju pada penguasaan `abstract class`.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3d10.java](./Program_Kasir_3d10.java) | `javac Program_Kasir_3d10.java && java Program_Kasir_3d10` |
| **C++** *(Baseline)* | [Program_Kasir_3d10.cpp](./Program_Kasir_3d10.cpp) | `g++ -std=c++17 Program_Kasir_3d10.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3d10.py](./Program_Kasir_3d10.py) | `python Program_Kasir_3d10.py` |
| **JavaScript** | [Program_Kasir_3d10.js](./Program_Kasir_3d10.js) | `node Program_Kasir_3d10.js` |
| **TypeScript** | [Program_Kasir_3d10.ts](./Program_Kasir_3d10.ts) | `npx tsx Program_Kasir_3d10.ts` |
| **PHP** | [Program_Kasir_3d10.php](./Program_Kasir_3d10.php) | `php Program_Kasir_3d10.php` |
| **C#** | [Program_Kasir_3d10.cs](./Program_Kasir_3d10.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3d10.kt](./Program_Kasir_3d10.kt) | `kotlinc Program_Kasir_3d10.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3d10.dart](./Program_Kasir_3d10.dart) | `dart run Program_Kasir_3d10.dart` |

---

## 6. Perbandingan Mekanisme *Abstract Class & Abstract Method* Lintas 9 Bahasa

| Bahasa | Deklarasi *Abstract Class* | Deklarasi *Abstract Method* | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `public abstract class Barang` | `public abstract String getInfoKhusus();` | Compiler menolak `new Barang(...)` maupun subclass yang lupa `@Override` method abstrak |
| **C++** | Class dengan minimal 1 *pure virtual function* | `virtual std::string getInfoKhusus() const = 0;` | Penanda `= 0` membuat class otomatis abstrak; wajib sediakan `virtual ~Barang() = default;` |
| **C#** | `public abstract class Barang` | `public abstract string GetInfoKhusus();` | Subclass wajib menuliskan kata kunci `override` pada implementasi method abstrak |
| **Kotlin** | `abstract class Barang` | `abstract fun getInfoKhusus(): String` | Subclass memakai `override fun`; di Kotlin class non-abstrak bersifat `final` secara default |
| **Dart** | `abstract class Barang` | `String getInfoKhusus();` | Tidak memakai keyword `abstract` di depan method; cukup deklarasi tanpa tubuh `{ ... }` |
| **TypeScript** | `abstract class Barang` | `abstract getInfoKhusus(): string;` | Diverifikasi saat kompilasi (`tsc`) dan mencegah instansiasi langsung `new Barang()` |
| **JavaScript** | Guard di constructor (`if (new.target === Barang)`) | Melempar `Error` pada method induk | JS belum memiliki keyword `abstract` bawaan, sehingga kontrak dijaga saat *runtime* |
| **Python** | `class Barang(ABC):` *(modul `abc`)* | `@abstractmethod def get_info_khusus(self) -> str:` | Mengangkat `TypeError` saat instansiasi jika masih ada `@abstractmethod` belum di-override |
| **PHP** | `abstract class Barang` | `abstract public function getInfoKhusus(): string;` | Ditegakkan *engine* PHP; instansiasi langsung atau subclass tak lengkap memicu *Fatal Error* |
