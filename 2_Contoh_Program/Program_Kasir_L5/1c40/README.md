# Program Kasir Warung Makmur Jaya - Versi 1c40

## 1. Identitas & Fokus Utama Versi 1c40
* **Nama Program:** Program Kasir Warung Makmur Jaya
* **Versi:** 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja Berbasis Percabangan)
* **Paradigma:** Sekuensial & Prosedural Bertahap (Menuju PBO, tanpa *looping* dan tanpa Class OOP)
* **Tingkat Pembelajaran:** Modul Percabangan & Aritmetika Finansial Lanjutan (Modul 1c Tingkat 6)
* **Fokus Utama:**
  Memadukan dua jenis percabangan untuk menyelesaikan logika bisnis finansial kasir secara menyeluruh:
  1. **Percabangan Rentang (`if-else`)**: Mengevaluasi apakah total belanja kotor memenuhi ambang batas minimum diskon (`>= Rp 100.000` untuk potongan 5%).
  2. **Percabangan Multi-Arah Diskrit (`switch-case` / `when` / `match-case`)**: Memilih metode pembayaran (`1` = Tunai, `2` = QRIS) dan menetapkan biaya layanan/admin.
  3. **Aritmetika Tipe Campuran & Pembulatan Presisi**: Mengolah perkalian bilangan bulat (`int`) dengan tarif pecahan desimal (`double`/`float`), lalu membulatkannya ke rupiah terdekat sebelum dikonversi menjadi integer agar bebas selisih presisi biner IEEE 754.
  4. **Kalkulasi Tagihan Akhir & Kembalian**: Menghitung `totalSetelahDiskon`, menambahkan `biayaAdmin` menjadi `totalTagihanAkhir`, dan menghitung `uangKembalian`.

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 2. Karakteristik Data yang Disimpan
1. **Master Inventaris (Matriks 2-Dimensi Homogen):**
   * `barangString` (3 baris $\times$ 4 kolom teks): `[0]` Kode Barang, `[1]` Nama Barang, `[2]` Merk, `[3]` Kategori.
   * `barangInt` (3 baris $\times$ 1 kolom angka): `[0]` Harga Satuan (Rupiah).
   * Atribut **Satuan/Kemasan, Ukuran, dan Stok** sengaja dihilangkan pada program contoh dosen untuk dianalisis dan dilengkapi mahasiswa (*The Missing Code Method*).
   * Produk yang dicontohkan pada program baseline dosen:
     1. `B001` — **Beras Maknyuss** (Maknyuss) `[Sembako]` — Rp 75.000
     2. `B002` — **Gula Pasir** (Gulaku) `[Sembako]` — Rp 18.000
     3. `B003` — **Telur Ayam (Kiloan)** ((Tanpa Merk)) `[Sembako]` — Rp 28.000
2. **Keranjang Belanja Statis (2 Slot Sekuensial Non-Interaktif):**
   * **Slot Belanja 1**: `pilihanKode1 = "B001"`, `qty1 = 2` $\rightarrow$ `subtotal1 = 2 * 75000 = 150000`
   * **Slot Belanja 2**: `pilihanKode2 = "B002"`, `qty2 = 3` $\rightarrow$ `subtotal2 = 3 * 18000 = 54000`
3. **Konstanta & Variabel Perhitungan Finansial Baseline:**
   * `BATAS_MIN_DISKON = 100000`, `TARIF_DISKON_5 = 0.05`
   * `BIAYA_ADMIN_TUNAI = 0`, `BIAYA_ADMIN_QRIS = 1000`
   * `totalBelanjaKotor = 204000` $\rightarrow$ memenuhi `>= 100000` $\rightarrow$ `persenDiskon = 0.05` $\rightarrow$ `nominalDiskon = 10200` $\rightarrow$ `totalSetelahDiskon = 193800`
   * `metodePembayaran = 2` (QRIS) $\rightarrow$ `biayaAdmin = 1000` $\rightarrow$ `totalTagihanAkhir = 194800`
   * `uangBayar = 200000` $\rightarrow$ `uangKembalian = 5200`
4. **Template Identitas Terminal (Header & Footer):**
   * Setiap bahasa mencetak identitas pengembang/kasir baseline (`namaPengembang = "Rakhmat Dedi G"`) dan placeholder identitas mahasiswa (`namaMahasiswa = "Budi Santoso"`, `npmMahasiswa = "22081010099"`, `kelasMahasiswa = "IF-26-PBO"`, `versiProgram = "Versi 1c40"`).

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa
Mengacu pada dokumen soal `Soal_Program_Kasir_1c40.md`, berikut ringkasan modifikasi wajib yang harus dikerjakan mahasiswa dari program contoh dosen ini:

| No | Aspek Modifikasi | Kondisi Baseline Dosen | Kewajiban Modifikasi Mahasiswa |
| :---: | :--- | :--- | :--- |
| **1** | **Matriks Inventaris & Atribut Hilang** | 3 produk master (`B001`–`B003`), 4 kolom teks + 1 kolom harga (tanpa ukuran & stok). | Perbesar matriks minimal menjadi **7 produk** (atau seluruh 20 item katalog master) dan tambahkan kolom **Ukuran** (`string`) serta **Stok** (`int`). |
| **2** | **Kapasitas Keranjang Statis** | 2 slot belanja (`Slot 1` & `Slot 2`). | Perluas menjadi minimal **3 slot barang** (atau 4 slot sesuai instruksi) menggunakan variabel baru berakhiran `_NPM`. |
| **3** | **Diskon Bertingkat (*Tiered Discount*)** | Diskon tunggal 5% jika `>= Rp 100.000`, selain itu 0%. | Ubah percabangan `if-else` menjadi 3 tingkatan: `>= Rp 200.000` (**10%**), `>= Rp 100.000` (**5%**), di bawah Rp 100.000 (**0%**). |
| **4** | **Opsi Metode Pembayaran** | Hanya `case 1` (Tunai, Rp 0) dan `case 2` (QRIS, Rp 1.000). | Tambahkan `case 3` (**Transfer Bank**, biaya admin **Rp 2.500**), `case 4` (**Kartu Debit**, biaya admin **Rp 3.500**), serta cabang `default` yang mencetak pesan metode tidak valid dan membatalkan transaksi. |
| **5** | **Validasi Uang Bayar Kurang** | Langsung menghitung selisih `uangBayar - totalTagihanAkhir`. | Tambahkan percabangan `if (uangBayar < totalTagihanAkhir)` untuk mencetak peringatan uang tidak cukup beserta nominal kekurangannya. |
| **6** | **Identitas, Penamaan Variabel, & File** | Berisi data template dosen & kasir `Rakhmat Dedi G`. | Ganti nama kasir di struk serta identitas Header/Footer dengan **Kelas, NPM, dan Nama Lengkap** sendiri; beri akhiran `_NPM` pada variabel baru; simpan sebagai `Program_Kasir_1c40_[NPM].[ekstensi]`. |
| **7** | **Batasan Teknis Ketat** | Sekuensial & prosedural murni. | **Dilarang** memakai perulangan (`for` / `while` / `do-while`) dan **dilarang** membuat `Class` / `Object` (PBO murni). |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan
* **Versi 1a – 1b1**: Variabel primitif sekuensial, Array 1D paralel, hingga Array 2D homogen. *(Selesai)*
* **Versi 1c11 – 1c30**: Percabangan SKU, normalisasi huruf, validasi panjang kode, menu angka (`switch-case`), dan keranjang multi-slot statis. *(Selesai)*
* **Versi 1c40**: **Metode Pembayaran, Biaya Admin, Diskon Belanja, & Kembalian.** *(Versi Saat Ini — Penutup Seri Percabangan 1c)*
* **Versi 1d (1d10, 1d20, 1d21, 1d30)**: Perulangan (`for`, `while`, `do-while`) untuk otomatisasi penelusuran katalog, entri keranjang dinamis, validasi uang kurang berulang, dan sesi multi-pelanggan (*Multi-Session POS*).
* **Versi 2a**: Modularisasi subprogram (Fungsi & Prosedur) untuk menghilangkan duplikasi kode pencocokan slot keranjang.
* **Versi 2b**: Operasi berkas (*File I/O*) membaca katalog master dan menyimpan log riwayat transaksi ke file CSV/teks.
* **Versi 3a – 3b**: Pemrograman Berorientasi Objek (PBO) murni (`Class Barang`, `Class Transaksi`, `Class Kasir`) serta pola *Repository / DAO*.
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis arsitektur **MVC (Model-View-Controller)**.

---

## 5. Daftar Berkas & Panduan Eksekusi (*How to Run*)
Seluruh 9 implementasi berada pada direktori yang sama, menghasilkan alur bisnis dan hasil kalkulasi finansial yang identik (`nominalDiskon = 10200`, `biayaAdmin = 1000`, `totalTagihanAkhir = 194800`, `uangKembalian = 5200`), dan dapat dijalankan secara non-interaktif melalui perintah terminal berikut:

| Bahasa | Berkas Source Code | Spesifikasi Versi / Runtime | Perintah Kompilasi & Eksekusi |
| :--- | :--- | :--- | :--- |
| **C++** | `Program_Kasir_1c40.cpp` | C++ Baseline (`<iostream>`, `<string>`, `<cmath>`) | `g++ Program_Kasir_1c40.cpp -o Program_Kasir_1c40.exe && ./Program_Kasir_1c40.exe` |
| **Java** | `Program_Kasir_1c40.java` | OpenJDK 21 (`public class Program_Kasir_1c40`) | `javac Program_Kasir_1c40.java && java Program_Kasir_1c40` |
| **Kotlin** | `Program_Kasir_1c40.kt` | Kotlin JVM 2.1.0 (`kotlin.math.roundToInt`) | `kotlinc Program_Kasir_1c40.kt -include-runtime -d Program_Kasir_1c40.jar && java -jar Program_Kasir_1c40.jar` |
| **C#** | `Program_Kasir_1c40.cs` | C# 5 / .NET Framework 4.8 (`csc.exe` klasik) | `csc Program_Kasir_1c40.cs && ./Program_Kasir_1c40.exe` |
| **Dart** | `Program_Kasir_1c40.dart` | Dart SDK 3.13 (`dart:io` untuk `stderr`/`exit`) | `dart run Program_Kasir_1c40.dart` |
| **TypeScript** | `Program_Kasir_1c40.ts` | Node.js + `tsx` v4 (tanpa modul eksternal) | `npx tsx Program_Kasir_1c40.ts` |
| **JavaScript** | `Program_Kasir_1c40.js` | Node.js v24 CommonJS (tanpa modul eksternal) | `node Program_Kasir_1c40.js` |
| **Python** | `Program_Kasir_1c40.py` | Python 3.12 (minimal 3.10+ untuk `match-case`) | `python Program_Kasir_1c40.py` |
| **PHP** | `Program_Kasir_1c40.php` | PHP 8.4 CLI (`declare(strict_types=1);`) | `php Program_Kasir_1c40.php` |

> **Catatan Lingkungan Eksekusi:**
> * Pada Linux/macOS untuk C++, jalankan `./Program_Kasir_1c40` (tanpa `.exe`) atau sesuaikan nama berkas output kompilasi.
> * Pada **C#**, kode sengaja memakai `string.Format(...)` dan penggabungan `+` agar kompatibel 100% dengan compiler klasik `csc` (C# 5 / .NET 4.8) tanpa error sintaks C# 6+.
> * Pada **Python**, perintah `match metode_pembayaran:` membutuhkan interpreter **Python 3.10 ke atas**.

---

## 6. Poin Penting Transisi PBO & Tabel Perbandingan Sintaks 9 Bahasa

### A. Jembatan Menuju Pemrograman Berorientasi Objek (PBO)
1. **Variabel Independen $\rightarrow$ Atribut Objek:**
   Data transaksi dan barang (`barangString`, `barangInt`, `nama1`, `harga1`, `nominalDiskon`, `biayaAdmin`) saat ini masih berdiri sendiri sebagai **variabel lokal** di dalam `main()` / `Main()`. Pada Versi 3a, data produk akan disatukan sebagai **atribut/properti** di dalam `Class Barang` dan `Class Transaksi`.
2. **Blok Sekuensial $\rightarrow$ Fungsi/Prosedur $\rightarrow$ Method:**
   Pengulangan logika pencocokan barang pada Slot 1 dan Slot 2 memperlihatkan keterbatasan kode sekuensial tanpa fungsi dan tanpa *loop*. Di Versi 1d kode diringkas dengan perulangan, di Versi 2a dipecah menjadi **fungsi/prosedur** independen, dan di Versi 3a menjadi **method** yang melekat pada class.
3. **Pembungkus Class Struktural vs Paradigma PBO:**
   * **Java** (`public class Program_Kasir_1c40`) dan **C#** (`class Program_Kasir_1c40`) mewajibkan titik masuk program dibungkus dalam `class` karena aturan tata bahasa compiler. Meski demikian, Versi 1c40 tetap murni prosedural karena seluruh alur berjalan sekuensial di dalam `main` tanpa instansiasi objek bisnis.
   * **C++** (`int main()`), **Kotlin** (`fun main()`), **Dart** (`void main()`), **TypeScript/JavaScript** (`async function main()`), **Python** (`def main()`), dan **PHP** (`function main()`) menjalankan entry point secara top-level tanpa pembungkus class.
4. **Peta Ekosistem UI Framework (Menuju Versi 4a MVC):**
   * **C++** $\rightarrow$ Qt Framework | **Java** $\rightarrow$ JavaFX | **Kotlin** $\rightarrow$ Jetpack Compose | **C#** $\rightarrow$ WPF / .NET MAUI | **Dart** $\rightarrow$ Flutter | **TypeScript / JavaScript** $\rightarrow$ React / React Native / Electron | **Python** $\rightarrow$ CustomTkinter / PyQt / Flet | **PHP** $\rightarrow$ Laravel / MVC Native.

### B. Tabel Perbandingan Pustaka, Fitur Pembulatan, & Percabangan 9 Bahasa
Tabel berikut membandingkan secara langsung (*apple-to-apple*) pustaka, fungsi pembulatan rupiah, percabangan multi-arah, pencocokan string, serta mekanisme output dan siklus hidup `main` yang benar-benar digunakan pada ke-9 berkas sumber Versi 1c40:

| Bahasa | Pustaka / Modul yang Dipakai | Pembulatan & Konversi ke Bulat | Percabangan Multi-Arah | Perbandingan Kode SKU | Output Terminal | Entry Point & Penanganan Akhir |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **C++** | `#include <iostream>`, `<string>`, `<cmath>` | `static_cast<int>(round(x))` (`round()` dari `<cmath>`) | `switch (...) { case 1: ... break; default: ... break; }` | `==` (`std::string`) | `cout << ... << endl;` | `int main()` mengembalikan `return 0;` |
| **Java** | Bawaan `java.lang` (`Math`, `System`, `String`) | `(int) Math.round(x)` (`Math.round` kembalikan `long`) | `switch (...) { case 1: ... break; default: ... break; }` | `.equals(...)` (wajib, bukan `==`) | `System.out.println(...)` | `public static void main(String[] args)` di `public class Program_Kasir_1c40` |
| **Kotlin** | `import kotlin.math.roundToInt` | `(x).roundToInt()` (langsung hasilkan `Int`) | `when (...) { 1 -> { ... } else -> { ... } }` (tanpa `break`) | `==` (structural equality) | `println("... $var")` | Top-level `fun main()` |
| **C#** | `using System;` (`Console`, `Math`, `Convert`) | `Convert.ToInt32(Math.Round(x, MidpointRounding.AwayFromZero))` | `switch (...) { case 1: ... break; default: ... break; }` | `==` (value equality) | `Console.WriteLine(string.Format(...))` | `static void Main()` di `class Program_Kasir_1c40` |
| **Dart** | `import 'dart:io';` (`stderr`, `exit`) | `(x).round()` (langsung hasilkan `int`) | `switch (...) { case 1: ... break; default: ... break; }` | `==` (value equality) | `print('... $var')` | `void main()` dengan `try ... catch (err) { stderr.writeln(...); exit(1); }` |
| **TypeScript** | Bawaan Node.js (`Math.round`, `console`, `process`) | `Math.round(x)` (tipe `number` IEEE 754) | `switch (...) { case 1: ... break; default: ... break; }` | `===` (strict equality) | ``console.log(`... ${var}`)`` | `async function main(): Promise<void>`, `main().catch(...)` (`process.exitCode = 1`) |
| **JavaScript** | Bawaan Node.js (`Math.round`, `console`, `process`) | `Math.round(x)` (tipe `Number` IEEE 754) | `switch (...) { case 1: ... break; default: ... break; }` | `===` (strict equality) | ``console.log(`... ${var}`)`` | `async function main()`, `main().catch(...)` (`process.exitCode = 1`) |
| **Python** | Built-in (`round`, `int`, `print`) | `int(round(x))` *(catatan: Python `round()` memakai Round Half to Even)* | `match ...: case 1: ... case _: ...` (Python 3.10+) | `==` (`str`) | `print(f"... {var}")` | `def main() -> None:` lewat guard `if __name__ == "__main__":` |
| **PHP** | `declare(strict_types=1);` & fungsi core `round()` | `(int) round($x)` (`PHP_ROUND_HALF_UP` default) | `switch ($...) { case 1: ... break; default: ... break; }` | `===` (strict equality) | `echo "..." . "\n";` | `function main(): void` dipanggil via `main();` |

### C. Catatan Kritis Perbedaan Pembulatan & `switch-case` Lintas Bahasa
1. **Mengapa Tidak Langsung Memotong Desimal (`(int)`, `int()`, `.toInt()`, `Math.floor()`)?**
   Representasi biner IEEE 754 untuk pecahan desimal seperti `0.05` sering menyisakan ketidakpresisian sangat kecil (misal hasil perkalian tersimpan sebagai `10199.999999999998`). Pemotongan langsung (*truncation*) akan membuang angka di belakang koma menjadi `10199` (selisih Rp 1), sedangkan fungsi pembulatan (`round`, `Math.round`, `.roundToInt()`, `.round()`) membulatkan ke bilangan bulat terdekat `10200`.
2. **Perbedaan Aturan Titik Tengah (`.5`) di C# dan Python:**
   * Di **C#**, `Math.Round()` secara default memakai *Banker's Rounding* (`MidpointRounding.ToEven`). Oleh karena itu, kode C# secara eksplisit menyertakan `MidpointRounding.AwayFromZero` agar perilakunya seragam dengan `std::round()` di C++ dan `round()` di PHP.
   * Di **Python 3**, fungsi bawaan `round()` menggunakan *Round Half to Even* (`round(2.5) == 2`).
3. **Perilaku *Fall-Through* pada Percabangan Multi-Arah:**
   * **C++**, **Java**, **TypeScript**, **JavaScript**, dan **PHP** wajib menulis `break;` pada tiap cabang `case` agar eksekusi tidak bocor ke cabang di bawahnya.
   * **C#** melarang *implicit fall-through* pada blok `case` yang berisi pernyataan (langsung ditolak compiler dengan error `CS0163`).
   * **Kotlin (`when`)**, **Python (`match-case`)**, dan **Dart 3 (`switch`)** otomatis menghentikan eksekusi setelah cabang yang cocok selesai dijalankan (pada Dart, `break;` tetap ditulis untuk konsistensi belajar dari C++).
