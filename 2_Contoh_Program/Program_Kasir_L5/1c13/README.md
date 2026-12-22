# Program Kasir Warung Makmur Jaya - Versi 1c13
**Fokus Utama:** Validasi Format Panjang Karakter (*Pre-Condition Validation* 4 Digit) & *Guard Clause* pada Matriks 2D

---

> [!TIP]
> **Persiapan Setup VS Code & 9 Bahasa:** Jika compiler/runtime belum terpasang di VS Code Anda, ikuti panduan praktis (mulai 1 bahasa tercepat hingga 9 bahasa) di [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Identitas & Fokus Utama Versi 1c13
Versi **1c13** adalah evolusi langsung dari Versi **1c12** (*Case-Insensitive Normalization*). Pada Versi 1c12, program sudah mampu menormalisasi huruf kecil seperti `"b002"` menjadi `"B002"`. Namun, dalam operasional harian kasir tetap bisa mengalami *human error* berupa pengetikan kode terlalu pendek (misalnya `"B2"`) atau terlalu panjang (misalnya `"B00002"`).

Tujuan utama pembelajaran pada versi ini:
* **Defensive Programming & Pre-Condition Validation:** Program memvalidasi syarat format input di awal—tepatnya memastikan panjang kode barang tepat **4 karakter**—sebelum melakukan normalisasi huruf kapital dan pencarian ke matriks inventaris.
* **Guard Clause / Early Exit:** Jika panjang input bukan 4 karakter (`!= 4` atau `!== 4`), prosedur langsung mencetak pesan kesalahan informatif (termasuk jumlah karakter yang salah dimasukkan) dan menghentikan proses lebih awal dengan `return`.
* **Struktur Kode Prosedural:** Program dikemas dalam prosedur/fungsi pembantu (`cetakHeader`, `cetakKatalog`, `prosesValidasiDanCariProduk`, `cetakFooter`) tanpa perulangan (`for`/`while`/`do-while`) dan tanpa *Class/Object* OOP murni.
* **Dua Skenario Simulasi Bawaan:**
  1. **Simulasi 1 (*Negative Test*):** Input `"B2"` (panjang 2 karakter) $\rightarrow$ ditolak *Guard Clause* (`[GAGAL!]`).
  2. **Simulasi 2 (*Positive Test*):** Input `"b002"` (panjang 4 karakter) $\rightarrow$ lolos validasi $\rightarrow$ dinormalisasi ke `"B002"` $\rightarrow$ cocok dengan data indeks baris `1` (`Gula Pasir`, `Gulaku`, `Sembako`, `Rp 18000`).

---

## 2. Karakteristik Data yang Disimpan
* **Matriks Teks 2D (`barangString` / `barang_string` / `$barangString`):** Menyimpan **3 baris x 4 kolom** (`[Kode, Nama, Merk, Kategori]`) untuk 3 produk master pertama:
  1. `B001` — Beras Maknyuss (`Maknyuss`, `Sembako`)
  2. `B002` — Gula Pasir (`Gulaku`, `Sembako`)
  3. `B003` — Telur Ayam (Kiloan) (`(Tanpa Merk)`, `Sembako`)
* **Matriks Angka 2D (`barangInt` / `barang_int` / `$barangInt`):** Menyimpan **3 baris x 1 kolom** (`[Harga]`): `75000`, `18000`, `28000`.
* **The Missing Code Method:** Contoh program dosen sengaja membatasi data hanya pada 3 barang pertama dan meniadakan atribut pelengkap **Satuan**, **Ukuran**, serta **Stok** agar mahasiswa berlatih memperluas ukuran matriks dan menganalisis tipe data atribut yang hilang secara mandiri.
* **Template Identitas (Watermarking):** Seluruh file contoh menyertakan lima konstanta identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) yang dicetak pada *Header* dan *Footer* terminal.

---

## 3. Pusat Rangkuman Tugas Modifikasi Mahasiswa
Seluruh instruksi tugas mahasiswa mengacu pada [Soal_Program_Kasir_1c13.md](./Soal_Program_Kasir_1c13.md):

| Komponen Tugas | Rincian Kewajiban Mahasiswa |
| :--- | :--- |
| **Perluasan Matriks Data** | Perbesar matriks teks dan matriks angka dari 3 barang menjadi minimal **7 produk** (atau seluruh 20 produk dari tabel master inventaris Warung Makmur Jaya). |
| **Melengkapi *Missing Code*** | Tambahkan atribut **Satuan** dan **Ukuran** pada matriks teks serta **Stok** (bertipe bilangan bulat) pada matriks angka, lalu tampilkan berdampingan pada rincian produk. |
| **Validasi Panjang 4 Digit** | Terapkan *Guard Clause* tepat 4 karakter di awal proses sebelum normalisasi dan pencarian SKU, dengan pesan error yang menyebutkan panjang karakter salah yang dimasukkan. |
| **Normalisasi & Pencabangan** | Lakukan konversi huruf kapital dan pencarian SKU pada matriks 2D menggunakan percabangan `if / else if / else` (atau `elif`/`elseif`) tanpa perulangan. |
| **Dua Simulasi Uji** | Jalankan **Simulasi 1** dengan kode berpanjang salah (misal `"B5"` atau `"B00005"`) untuk membuktikan penolakan awal, dan **Simulasi 2** dengan kode huruf kecil valid (misal `"b005"`) hingga rincian produk tercetak. |
| **Identitas & Anti-Copas** | Isi variabel identitas (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) untuk Header & Footer, beri akhiran `_NPM` pada variabel baru (contoh: `inputUji_2026001235`, `kodeNormal_2026001235`), dan simpan file dengan nama `Program_Kasir_1c13_[NPM].[ekstensi]`. |
| **Batasan Ketat Pengerjaan** | **Dilarang** menggunakan perulangan (`for`, `while`, `do-while`) dan **dilarang** menggunakan Class/Object PBO murni. |

---

## 4. Konteks Roadmap & Gambaran Fitur Masa Depan
Posisi Versi **1c13** dalam peta jalan (*roadmap*) pengembangan Program Kasir Warung Makmur Jaya:

* **Versi 1a:** Variabel dasar tunggal sekuensial. *(Selesai)*
* **Versi 1b:** Array / List 1-dimensi paralel. *(Selesai)*
* **Versi 1b1:** Array / List 2-dimensi homogen (Matriks Teks & Matriks Angka). *(Selesai)*
* **Versi 1c11:** Percabangan kaku (*Strict Case-Sensitive*) kode SKU. *(Selesai)*
* **Versi 1c12:** Normalisasi huruf (*Case-Insensitive Normalization*). *(Selesai)*
* **Versi 1c13:** **Validasi format panjang karakter (*Pre-Condition Validation* tepat 4 digit).** *(Versi Saat Ini)*
* **Fitur yang Sengaja Belum Ada di Versi 1c13 (Hadir di Versi Berikutnya):**
  * **Versi 1c20:** Pemilihan cepat berbasis nomor urut ID angka menggunakan `switch - case - break - default`.
  * **Versi 1c30:** Keranjang belanja multi-item statis & kalkulasi subtotal.
  * **Versi 1c40:** Metode pembayaran, biaya admin, dan perhitungan diskon produk.
  * **Versi 1d (1d10–1d30):** Perulangan (`for`, `while`, `do-while`) untuk otomatisasi penelusuran etalase, validasi uang bayar, dan sesi kasir berulang.
  * **Versi 2a & 2b:** Modularisasi subprogram penuh dan operasi berkas (*File I/O* / persistensi CSV).
  * **Versi 3a & 3b:** PBO murni (membungkus data dan perilaku ke Class `Barang`, `Transaksi`, `Kasir`) serta pola *Repository / DAO*.
  * **Versi 4a:** Antarmuka Grafis (*GUI*) berbasis arsitektur **MVC** (*Model-View-Controller*).

---

## 5. Daftar Berkas & Panduan Eksekusi (How to Run)

Seluruh 9 implementasi di folder ini menggunakan studi kasus, skenario harga, dan alur simulasi yang identik:

| Bahasa Pemrograman | Berkas Sumber | Pustaka / Header yang Digunakan | Perintah Eksekusi Terminal | Target UI (Versi 4a) |
| :--- | :--- | :--- | :--- | :--- |
| **C++ (Baseline)** | [`Program_Kasir_1c13.cpp`](./Program_Kasir_1c13.cpp) | `<algorithm>`, `<cctype>`, `<iostream>`, `<string>` | `g++ -std=c++17 Program_Kasir_1c13.cpp -o Program_Kasir_1c13.exe && ./Program_Kasir_1c13.exe` | Qt Framework |
| **Java (OpenJDK 21)** | [`Program_Kasir_1c13.java`](./Program_Kasir_1c13.java) | `java.util.Locale` | `javac Program_Kasir_1c13.java && java Program_Kasir_1c13` | JavaFX |
| **Kotlin (2.1.0 / JVM)** | [`Program_Kasir_1c13.kt`](./Program_Kasir_1c13.kt) | `java.util.Locale` | `kotlinc Program_Kasir_1c13.kt -include-runtime -d Program_Kasir_1c13.jar && java -jar Program_Kasir_1c13.jar` | Jetpack Compose |
| **C# (Kompatibel C# 5 / .NET 4.8)** | [`Program_Kasir_1c13.cs`](./Program_Kasir_1c13.cs) | `System`, `System.Globalization` | `csc Program_Kasir_1c13.cs && ./Program_Kasir_1c13.exe` | WPF / .NET MAUI / Blazor |
| **Dart (SDK 3.13)** | [`Program_Kasir_1c13.dart`](./Program_Kasir_1c13.dart) | `dart:io` | `dart run Program_Kasir_1c13.dart` | Flutter |
| **TypeScript (Node.js + tsx v4)** | [`Program_Kasir_1c13.ts`](./Program_Kasir_1c13.ts) | Built-in Node.js (`console`, `process.exitCode`) | `npx tsx Program_Kasir_1c13.ts` | React Enterprise / Next.js / Electron |
| **JavaScript (Node.js v24)** | [`Program_Kasir_1c13.js`](./Program_Kasir_1c13.js) | Built-in Node.js (`console`, `process.exitCode`) | `node Program_Kasir_1c13.js` | React / Electron / React Native |
| **Python (3.12)** | [`Program_Kasir_1c13.py`](./Program_Kasir_1c13.py) | `sys` | `python Program_Kasir_1c13.py` | CustomTkinter / PyQt / Flet |
| **PHP (8.4 CLI)** | [`Program_Kasir_1c13.php`](./Program_Kasir_1c13.php) | Fungsi inti CLI (`strlen`, `strtoupper`, `PHP_EOL`, `STDERR`) | `php Program_Kasir_1c13.php` | Laravel / MVC Native |

> **Catatan Kompatibilitas C# 5 (`csc.exe`):** Berkas `Program_Kasir_1c13.cs` sengaja menghindari fitur C# 6+ (seperti interpolasi `$"..."` atau *expression-bodied member* `=>`) dan memakai `string.Format(...)` serta konkatenasi `+` agar dapat dikompilasi langsung dengan `csc.exe` (.NET Framework 4.8).

### Tabel Perbandingan Sintaks 9 Bahasa (Pustaka & Fitur Utama Versi 1c13)

| Aspek Sintaks | C++ (Baseline) | Java | Kotlin | C# | Dart | TypeScript | JavaScript | Python | PHP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Cek Panjang String** | `s.length()` *(method, `size_t`)* | `s.length()` *(method)* | `s.length` *(property)* | `s.Length` *(property)* | `s.length` *(getter)* | `s.length` *(property)* | `s.length` *(property)* | `len(s)` *(built-in)* | `strlen($s)` *(built-in)* |
| **Operator Ketidaksamaan Panjang** | `!=` | `!=` | `!=` | `!=` | `!=` | `!==` *(strict)* | `!==` *(strict)* | `!=` | `!==` *(strict)* |
| **Normalisasi Uppercase** | `std::transform` + `toupper` *(in-place)* | `.toUpperCase(Locale.ROOT)` | `.uppercase(Locale.ROOT)` | `.ToUpper(CultureInfo.InvariantCulture)` | `.toUpperCase()` | `.toUpperCase()` | `.toUpperCase()` | `.upper()` | `strtoupper($s)` |
| **Perbandingan Isi String SKU** | `==` | `.equals(...)` | `==` | `==` | `==` | `===` | `===` | `==` | `===` |
| **Matriks 2D Teks & Akses** | `const string[3][4]` / `a[i][j]` | `String[][]` / `a[i][j]` | `Array<Array<String>>` / `a[i][j]` | `string[,]` / `a[i, j]` | `List<List<String>>` / `a[i][j]` | `string[][]` / `a[i][j]` | Array 2D / `a[i][j]` | `list` 2D / `a[i][j]` | `array` 2D / `$a[$i][$j]` |
| **Matriks 2D Harga** | `const int[3][1]` | `int[][]` | `Array<IntArray>` | `int[,]` | `List<List<int>>` | `number[][]` | Array 2D | `list` 2D | `array` 2D |
| **Cetak ke Terminal** | `cout << ... << endl;` | `System.out.println(...)` | `println(...)` | `Console.WriteLine(...)` | `print(...)` | `console.log(...)` | `console.log(...)` | `print(...)` | `echo ... . PHP_EOL;` |
| **Early Exit (*Guard Clause*)** | `return;` | `return;` | `return` | `return;` | `return;` | `return;` | `return;` | `return` | `return;` |
| **Pengaman Error / Resource** | Return `0` di `main()` | Exit code `0` di `main()` | Exit code `0` di `main()` | Exit code `0` di `Main()` | `try-catch`, `stderr.writeln`, `exit(1)` | `try-catch`, `console.error`, `process.exitCode = 1` | `try-catch`, `console.error`, `process.exitCode = 1` | `try-except`, `sys.stderr`, `sys.exit(1)` | `try-catch`, `fwrite(STDERR, ...)`, `exit(1)` |
| **Konvensi Penamaan Fungsi/Variabel** | `camelCase` | `camelCase` | `camelCase` | Method `PascalCase`, var `camelCase` | `lowerCamelCase` *(termasuk konstanta)* | `camelCase` | `camelCase` | `snake_case` *(PEP 8)* | `camelCase` *(PSR-1/12)* |

---

## 6. Poin Penting Transisi PBO
1. **Struktur Pembungkus Bahasa vs Paradigma Prosedural:**
   * Bahasa seperti **Java** (`public class Program_Kasir_1c13`) dan **C#** (`class Program_Kasir_1c13`) secara sintaks mewajibkan seluruh kode berada di dalam blok `class`. Namun, pada Versi 1c13 hal tersebut hanyalah pembungkus struktural—eksekusi tetap berjalan secara **prosedural** melalui fungsi `static` (`main` / `Main`) tanpa instansiasi objek.
   * Sebaliknya, **C++**, **Kotlin**, **Dart**, **TypeScript**, **JavaScript**, **Python**, dan **PHP** mengizinkan penulisan fungsi top-level `main()` secara langsung tanpa pembungkus `class`.
2. **Pembeda Terminologi Menuju PBO (Versi 3a):**
   * **Variabel $\rightarrow$ Atribut / Field / Property:** Matriks independen (`barangString` dan `barangInt`) pada versi prosedural kelak dibungkus ke dalam Class `Barang` sebagai *Atribut / Field / Property* milik sebuah objek.
   * **Prosedur / Fungsi $\rightarrow$ Method:** Prosedur berdiri sendiri seperti `cetakHeader`, `cetakKatalog`, dan `prosesValidasiDanCariProduk` kelak menempel di dalam Class (`Barang` atau `Kasir`) dan disebut sebagai *Method*.
3. **Immutability String & Akurasi Perbandingan:**
   * Di C++, `std::transform` memodifikasi salinan `std::string` secara langsung per karakter (`unsigned char` + `std::toupper`). Di 8 bahasa lainnya, tipe string bersifat *immutable*, sehingga `.toUpperCase()` / `.upper()` / `.uppercase()` / `.ToUpper()` / `strtoupper()` menghasilkan string baru yang harus disimpan ke variabel `kodeNormal`.
   * Untuk pencocokan SKU, **Java** wajib memakai `.equals()` (karena `==` membandingkan referensi memori objek `String`), sedangkan **JavaScript**, **TypeScript**, dan **PHP** memakai operator identik ketat (`===` dan `!==`) untuk mencegah *type coercion* / *type juggling*.
4. **Kesiapan Menuju Arsitektur MVC (Versi 4a):**
   * Logika validasi prasyarat (*Guard Clause*) yang dipelajari pada Versi 1c13 kelak menjadi bagian dari lapisan validasi bisnis di **Controller** atau **Model** saat program bertransformasi ke antarmuka grafis (Qt, JavaFX, Jetpack Compose, WPF/.NET MAUI, Flutter, React/Electron, CustomTkinter/PyQt/Flet, Laravel).
