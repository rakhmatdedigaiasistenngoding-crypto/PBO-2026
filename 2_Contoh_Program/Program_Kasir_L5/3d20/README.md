# Program Kasir Warung Makmur Jaya — Versi 3d20
## Interface & *Strategy Pattern*: `interface StrategiPromo` (`PromoNormal`, `PromoJumatBerkah`, `PromoHariRaya`, & `PromoBundling`)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (*single-file*: `Program_Kasir_3d20_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3d20`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3d20.md](./Soal_Program_Kasir_3d20.md) | 📄 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(Bagian 2.B baris 122–162 & Bagian 3 baris 163–258)* | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3d20`

- **Topik Utama:** *Interface* & *Strategy Pattern* — `interface StrategiPromo` beserta **4 kelas strategi konkret** (`PromoNormal`, `PromoJumatBerkah`, `PromoHariRaya`, dan `PromoBundling`), tetap mempertahankan `abstract class Barang` dan `abstract class Pelanggan` dari `3d10` (pada tahap ini **belum** menggunakan *multiple interfaces* `Diskonable` maupun `Cetakable` yang akan dibahas di `3d30`).
- **Konsep yang Dipelajari:**
  1. **Kontrak Perilaku dengan `interface StrategiPromo`:**
     - Memisahkan aturan promo dari hierarki produk (`Barang`) dan inti transaksi (`Transaksi`) melalui 3 kontrak method: `getNamaPromo()`, `getDeskripsiPromo()`, dan `hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan)`.
     - Menerapkan *Open-Closed Principle* (OCP) & *Loose Coupling*: penambahan event promo baru cukup membuat kelas baru yang mengimplementasikan `StrategiPromo` tanpa membongkar logika inti `Transaksi`.
  2. **Empat Kelas Strategi Konkret (`implements StrategiPromo`):**
     - `PromoNormal`: `"Tanpa Promo"`, potongan `Rp 0`.
     - `PromoJumatBerkah`: jika `totalTagihan >= 30000`, beri diskon **10%** dari total subtotal item berkategori `"Sembako"` atau `"Minuman"` *(case-insensitive)*.
     - `PromoHariRaya`: jika `totalTagihan >= 75000`, beri potongan langsung **Rp 10.000**.
     - `PromoBundling`: beri potongan **Rp 2.500** per kelipatan `3` unit barang yang sama (`kuantitas / 3 * 2500`), dibatasi maksimal `totalTagihan`.
  3. **Integrasi Checkout Dinamis di `Transaksi` & `Kasir`:**
     - `Transaksi` menyimpan field `StrategiPromo` (default `new PromoNormal()`) dan method `terapkanStrategiPromo(StrategiPromo)` untuk menukar strategi secara dinamis saat *runtime*.
     - Urutan checkout: Pilih Pelanggan $\rightarrow$ Tambah Item $\rightarrow$ Pilih Strategi Promo (`[1]–[4]`) $\rightarrow$ `hitungTotalSetelahPromo()` $\rightarrow$ Redeem Poin `PelangganMember` ($\le$ total setelah promo) $\rightarrow$ Pembayaran Tunai $\rightarrow$ Struk & Nota `.txt`.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen menguji **4 skenario produk acak** lintas subclass (`tanggal referensi: 01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass Konkret | Harga Normal | Info Khusus | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :---: | :---: |
| 1 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | `BarangKonsumsi` | Rp 21.000 | `20-10-2027` | Rp 21.000 | `LAYAK` |
| 2 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | `BarangKonsumsi` | Rp 18.000 | `10-12-2026` (9 hari) | **Rp 14.400** | `DISKON 20%` |
| 3 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 13.500 | `RUSAK_RINGAN` | **Rp 11.475** | `DISKON 15%` |
| 4 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | `BarangKonsumsi` | Rp 3.500 | `01-11-2026` (lewat) | Rp 3.500 | `TIDAK LAYAK` |

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **`TGS-3D20-01` — Atribut `satuan_<NPM>` (`protected`) & Ekspansi 10 Barang:** Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (buat konstruktor berparameter `satuan_<NPM>` + pertahankan overload konstruktor tanpa `satuan_<NPM>` dengan default `"unit"`), tampilkan kolom satuan di etalase, dan perluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **`TGS-3D20-02` — Class `PromoAkhirBulan_<NPM> implements StrategiPromo`:** Buat kelas strategi promo baru bernama `"Promo Akhir Bulan"` yang mengembalikan potongan **Rp 5.000** hanya jika keranjang memuat minimal **2 jenis SKU barang berbeda** (`Set<String>`) dan `totalTagihan >= 40000`, selain itu `0`.
3. **`TGS-3D20-03` — Integrasi Pilihan Promo Ke-5 di `Kasir`:** Daftarkan `PromoAkhirBulan_<NPM>` pada menu pilihan strategi promo saat checkout (`[5] Promo Akhir Bulan`) agar dapat diterapkan ke `Transaksi` serta tercetak di struk dan nota `.txt`.
4. **`TGS-3D20-04` — Watermarking Biodata & Pengumpulan:** Pasang biodata asli (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) pada Header, Footer, dan Nota, uji seluruh strategi promo, lalu kumpulkan **`Program_Kasir_3d20_<NPM>.java`** (*single-file* Java) ke branch **`versi-3d20`** pada repositori pribadi `PBO-2026-<NPM>`.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Dari `3d10` ke `3d20`:** Melengkapi `abstract class` (`Barang` & `Pelanggan`) dengan kontrak perilaku murni berbasis **`interface StrategiPromo`** dan **4 strategi konkret** (*Strategy Pattern*) tanpa menanam `if-else` promo di dalam `Transaksi`.
- **Berlanjut ke `3d30`:** Pengenalan **Multiple Interfaces** (`implements Diskonable, Cetakable`) untuk menggabungkan beberapa kontrak perilaku sekaligus pada satu kelas — fitur `Diskonable` dan `Cetakable` tersebut **belum digunakan** pada `3d20` agar mahasiswa fokus menguasai *single interface* & *Strategy Pattern*.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3d20.java](./Program_Kasir_3d20.java) | `javac Program_Kasir_3d20.java && java Program_Kasir_3d20` |
| **C++** *(Baseline)* | [Program_Kasir_3d20.cpp](./Program_Kasir_3d20.cpp) | `g++ -std=c++17 Program_Kasir_3d20.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3d20.py](./Program_Kasir_3d20.py) | `python Program_Kasir_3d20.py` |
| **JavaScript** | [Program_Kasir_3d20.js](./Program_Kasir_3d20.js) | `node Program_Kasir_3d20.js` |
| **TypeScript** | [Program_Kasir_3d20.ts](./Program_Kasir_3d20.ts) | `npx tsx Program_Kasir_3d20.ts` |
| **PHP** | [Program_Kasir_3d20.php](./Program_Kasir_3d20.php) | `php Program_Kasir_3d20.php` |
| **C#** | [Program_Kasir_3d20.cs](./Program_Kasir_3d20.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3d20.kt](./Program_Kasir_3d20.kt) | `kotlinc Program_Kasir_3d20.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3d20.dart](./Program_Kasir_3d20.dart) | `dart run Program_Kasir_3d20.dart` |

---

## 6. Perbandingan Mekanisme *Interface & Strategy Pattern* Lintas 9 Bahasa

| Bahasa | Deklarasi *Interface* | Implementasi oleh Kelas Strategi | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `interface StrategiPromo` | `class PromoHariRaya implements StrategiPromo` | Seluruh method interface otomatis `public abstract`; mendukung banyak strategi tanpa pewarisan ganda |
| **C++** | Class abstrak murni (`virtual ... = 0;`) | `class PromoHariRaya : public StrategiPromo` | C++ tidak memiliki keyword `interface`; kontrak dicapai via *pure virtual class* + `virtual ~StrategiPromo() = default;` |
| **C#** | `public interface IStrategiPromo` / `StrategiPromo` | `public class PromoHariRaya : StrategiPromo` | Secara konvensi .NET sering memakai awalan `I`, namun tetap kompatibel dengan kontrak method identik |
| **Kotlin** | `interface StrategiPromo` | `class PromoHariRaya : StrategiPromo` | Method interface tidak memakai tanda kurung `()` saat deklarasi pewarisan (`: StrategiPromo`), berbeda dengan superclass |
| **Dart** | `abstract interface class StrategiPromo` | `class PromoHariRaya implements StrategiPromo` | Di Dart 3+, `abstract interface class` memastikan kelas kontrak tidak dapat diinstansiasi maupun di-`extends` langsung di luar library |
| **TypeScript** | `interface StrategiPromo` | `class PromoHariRaya implements StrategiPromo` | Kontrak dicek secara *compile-time* (*structural typing*), lalu terhapus (*erased*) saat dikompilasi ke JS |
| **JavaScript** | Kelas dasar kontrak / *duck typing* | `class PromoHariRaya extends StrategiPromo` | JS tidak memiliki keyword `interface` bawaan; kelas dasar melempar `Error` jika method wajib belum dioverride |
| **Python** | `class StrategiPromo(ABC):` / `Protocol` | `class PromoHariRaya(StrategiPromo):` | Dengan `ABC` + `@abstractmethod` kontrak dicek saat instansiasi; `typing.Protocol` mendukung *structural subtyping* |
| **PHP** | `interface StrategiPromo` | `class PromoHariRaya implements StrategiPromo` | PHP menegakkan seluruh *method signature* (termasuk tipe parameter & return) saat file dimuat |
