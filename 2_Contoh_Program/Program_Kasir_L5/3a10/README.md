# Program Kasir Warung Makmur Jaya — Versi 3a10
## Enkapsulasi Entitas Produk (`Class Barang`), Konstruktor, Getter-Setter, & Koleksi Objek

---

## 1. Identitas, Fokus Utama, & Karakteristik Data (Versi 3a10)

Versi **3a10** menandai pergeseran paradigma (*Paradigm Shift*) terbesar dalam seri **PBO 2026**: beralih dari pendekatan **Prosedural-Modular** (5 array paralel terpisah: `kode[]`, `nama[]`, `kategori[]`, `harga[]`, `stok[]`) menuju **Pemrograman Berorientasi Objek (PBO / OOP) murni**, di mana seluruh data dan perilaku produk dibungkus ke dalam satu entitas mandiri bernama **`Class Barang`**.

### Identitas Template & Konteks Toko

| Field | Nilai |
|---|---|
| **Pengembang / Dosen** | Rakhmat Dedi G |
| **Template Mahasiswa** | Budi Santoso (`NPM: 22081010099` \| `Kelas: IF-26-PBO`) |
| **Versi Program** | Versi 3a10 |
| **Prefix Nomor Transaksi** | `TRX261117-` |
| **Nama Toko** | Warung Makmur Jaya |
| **Alamat** | Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung |
| **Layanan Pelanggan (WA)** | `0811-7200-2026` |

### Komponen OOP yang Diterapkan pada `Class Barang`

| Konsep OOP | Implementasi pada Versi 3a10 |
|---|---|
| **Enkapsulasi & Data Hiding** | 5 atribut `private`: `kode`, `nama`, `kategori`, `harga`, `stok` |
| **Konstruktor Berparameter** | Menginisialisasi 5 atribut sejak objek dibuat serta menjaga `harga` & `stok` minimal `0` |
| **Accessor Methods (Getters)** | `getKode()`, `getNama()`, `getKategori()`, `getHarga()`, `getStok()` *(PascalCase di C#)* |
| **Guarded Mutator (Setter)** | `setStok(stokBaru)` dengan validasi penolakan nilai negatif |
| **Instance Behavior Methods** | `isStokCukup(kuantitas)`, `kurangiStok(kuantitas)`, `tampilkanBaris(noUrut)` |
| **Koleksi Objek Dinamis** | Satu koleksi objek `Barang` menggantikan 5 array paralel lama |
| **Clean Main Architecture** | Fungsi `main()` ringkas (`<= 35` baris kode) sebagai orkestrator alur aplikasi |

### Karakteristik Data Master Contoh Dosen (4 Produk Acak Non-Sekuensial)

Sesuai metode pembelajaran ***The Missing Code***, kode contoh dosen sengaja hanya memuat **4 objek produk acak non-sekuensial** dengan **5 atribut** (atribut `satuan` sengaja dihilangkan untuk dilengkapi oleh mahasiswa):

| No | Kode | Nama Produk | Kategori | Harga Satuan | Stok Awal |
| :-: | :---: | :--- | :--- | :---: | :---: |
| 1 | `BRG07` | Teh Celup Melati Kotak 25s | Minuman | Rp 7.500 | 50 |
| 2 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | Rp 34.000 | 30 |
| 3 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan | Rp 4.500 | 70 |
| 4 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | Rp 3.500 | 100 |

---

## 2. Pusat Rangkuman Tugas Modifikasi Mahasiswa (`TGS-3A10`)

Mahasiswa **tidak membuat program dari nol**, melainkan memodifikasi kode contoh resmi dosen di folder ini. Rincian lengkap mengacu pada [Soal_Program_Kasir_3a10.md](./Soal_Program_Kasir_3a10.md) *(salinan master di [3_Kasus_Soal](./Soal_Program_Kasir_3a10.md))*.

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan & GitHub (Seri 3+):**
> Mulai Versi `3a10`, tugas yang dikumpulkan mahasiswa cukup dalam bahasa **Java** (`Program_Kasir_3a10_<NPM>.java`) melalui repo GitHub `Private` (`PBO-2026-<NPM>`) pada branch `versi-3a10`. Kedelapan bahasa pemrograman lainnya di folder ini serta penjelasannya di dokumen `README.md` ini disediakan sebagai materi perbandingan lintas bahasa.  
> 👉 [Panduan Instalasi & Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub & Branch per Versi (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))

### Daftar Tugas Wajib Mahasiswa

| Kode Tugas | Komponen | Spesifikasi Modifikasi yang Wajib Dikerjakan Mahasiswa |
| :---: | :--- | :--- |
| **TGS-3A10-01** | **Atribut `satuan_NPM`** | Menambahkan atribut privat ke-6 bertipe string (`satuan_NPM`) ke dalam `Class Barang_<NPM>` *(atribut yang sengaja dihilangkan dosen)*. |
| **TGS-3A10-02** | **Konstruktor 6 Argumen** | Memperbarui konstruktor dari 5 parameter menjadi **6 parameter**: `Barang_<NPM>(kode, nama, kategori, harga, stok, satuan_NPM)`. |
| **TGS-3A10-03** | **Getter & Setter Satuan** | Menambahkan method accessor `getSatuan_NPM()` dan mutator `setSatuan_NPM(satuanBaru)` *(ikuti konvensi penamaan bahasa, misal `GetSatuan_NPM()` di C# atau `get_satuan_NPM()` di Python)*. |
| **TGS-3A10-04** | **Baris Etalase 7 Kolom** | Memperbarui `tampilkanBaris_NPM(noUrut)` agar mencetak **7 kolom rapi**: No, Kode, Nama Produk, Kategori, Stok, **Satuan/Ukuran**, dan Harga Satuan. |
| **TGS-3A10-05** | **Ekspansi Jadi 10 Item** | Menambahkan **6 objek barang baru bebas** dari daftar **20 inventaris master** pada soal sehingga etalase berisi **tepat 10 objek produk** acak lengkap dengan stok dan satuannya. |
| **TGS-3A10-06** | **Biodata Mahasiswa** | Mengganti nilai template `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` (`Budi Santoso`, `22081010099`, `IF-26-PBO`) dengan data diri sendiri agar tampil di Header & Footer, sementara `namaPengembang` (`Rakhmat Dedi G`) tetap dipertahankan. |
| **TGS-3A10-07** | **Penamaan Unik `<NPM>`** | Memberi akhiran `_<NPM>` pada nama class (`Barang_<NPM>`), atribut baru, dan method baru, serta menamai berkas jawaban menjadi `Program_Kasir_3a10_<NPM>.<ekstensi>`. |

### Batasan Ketat Pengerjaan
- Seluruh data produk wajib dibungkus dalam `Class Barang_<NPM>` (dilarang menggunakan array primitif paralel untuk data produk).
- Seluruh atribut di dalam `Class Barang_<NPM>` wajib bersifat privat (*Data Hiding*).
- Panjang isi fungsi `main()` dibatasi maksimal **35 baris kode**.

---

## 3. Konteks Roadmap & Gambaran Fitur Masa Depan

### Fitur yang Sengaja Belum Ada pada Versi 3a10
- **Atribut `satuan` pada `Barang`**: Sengaja dihilangkan sebagai *Missing Code* untuk dikerjakan pada tugas mahasiswa (`TGS-3A10-01` s.d. `04`).
- **Dekomposisi Objek Transaksi & Keranjang**: Pada Versi 3a10, keranjang belanja (`keranjangIndeks`, `keranjangQty`, `keranjangSubtotal`) dan pencatatan transaksi masih memakai struktur pembantu prosedural di luar class agar fokus mahasiswa tertuju penuh pada penguasaan 1 class pertama (`Barang`).

### Peta Jalan Pengembangan Berikutnya

| Versi | Fokus Pengembangan Arsitektur |
| :---: | :--- |
| **3a20** | **Dekomposisi `Class Transaksi` & `Class ItemTransaksi`**: Menggantikan array/list keranjang prosedural dengan objek transaksi penuh (*Object Aggregation*). |
| **3a30** | **Manajemen Layanan POS Penuh**: Pemisahan `Class Kasir` (*Controller*) untuk orkestrasi multi-sesi dan laporan shift. |
| **3b** | **PBO Data Persistence**: Penerapan pola *Repository / DAO (Data Access Object)* untuk membaca dan menyimpan objek `Barang` serta `Transaksi` ke berkas eksternal atau database **SQLite**. |
| **4a** | **Antarmuka Grafis (GUI) Berbasis MVC**: Memisahkan logika bisnis **Model** (class PBO dari terminal), **View** (antarmuka visual framework resmi: Qt C++, JavaFX, WPF/.NET MAUI/Blazor, CustomTkinter/PyQt/Flet, Laravel/MVC Native, React/React Native/Electron, Jetpack Compose, Flutter), dan **Controller**. |

---

## 4. Poin Penting Transisi PBO

Perubahan cara berpikir dari kode prosedural (Seri 1a–2b) menuju PBO murni (Seri 3a):

1. **Variabel Mandiri $\rightarrow$ Atribut / *Field* / *Property***:
   Variabel yang sebelumnya berdiri bebas atau tersebar di array paralel (`kode[]`, `stok[]`) kini menjadi data internal (`private`) yang menempel pada masing-masing objek `Barang`.
2. **Fungsi / Prosedur Independen $\rightarrow$ *Method* Milik Class**:
   - *Function Method* (mengembalikan nilai): `getKode()`, `getHarga()`, `isStokCukup(qty)`.
   - *Procedure Method* (`void` / tanpa nilai kembali): `setStok(stokBaru)`, `kurangiStok(qty)`, `tampilkanBaris(noUrut)`.
3. **Pembungkus `Class` vs *Top-Level Function***:
   - Pada **Java** dan **C#**, seluruh fungsi (termasuk `main`) wajib dibungkus di dalam class utama (`Program_Kasir_3a10`), berdampingan dengan `class Barang`.
   - Pada **C++, Python, JavaScript, TypeScript, PHP, Kotlin, dan Dart**, fungsi bebas (*top-level functions*) dapat berdiri langsung di luar `class Barang`.
4. **Value Semantics (C++) vs Reference Semantics (8 Bahasa Lainnya)**:
   - Di **C++**, mengambil elemen tanpa `&` (`Barang target = etalase[i]`) menyalin objek ke Stack, sehingga **wajib** memakai referensi `Barang& target = etalase[i]` agar `target.kurangiStok(qty)` memotong stok objek asli.
   - Di **Java, C#, Kotlin, Dart, Python, JS, TS, dan PHP**, variabel objek secara alami menyimpan referensi/handle menuju objek di Heap, sehingga mutasi melalui `target` langsung mengubah objek di dalam koleksi `etalase`.

---

## 5. Daftar Berkas & Panduan Eksekusi (*How to Run*)

| Berkas | Bahasa / Format | Perintah Kompilasi & Eksekusi |
|---|---|---|
| `Program_Kasir_3a10.cpp` | C++17 (Baseline Referensi) | `g++ -std=c++17 -o Program_Kasir_3a10 Program_Kasir_3a10.cpp && ./Program_Kasir_3a10` *(Windows: `Program_Kasir_3a10.exe`)* |
| `Program_Kasir_3a10.java` | Java (OpenJDK 21 / 17+) | `javac Program_Kasir_3a10.java && java Program_Kasir_3a10` |
| `Program_Kasir_3a10.py` | Python 3.12 (3.9+) | `python Program_Kasir_3a10.py` |
| `Program_Kasir_3a10.js` | JavaScript (Node.js 18+/24) | `node Program_Kasir_3a10.js` |
| `Program_Kasir_3a10.ts` | TypeScript (Node.js + `tsx` v4) | `npx tsx Program_Kasir_3a10.ts` |
| `Program_Kasir_3a10.php` | PHP 8.4 CLI (8.1+) | `php Program_Kasir_3a10.php` |
| `Program_Kasir_3a10.cs` | C# 5 (.NET Framework 4.x / 4.8) | `csc Program_Kasir_3a10.cs && Program_Kasir_3a10.exe` |
| `Program_Kasir_3a10.kt` | Kotlin 2.1.0 (JVM) | `kotlinc Program_Kasir_3a10.kt -include-runtime -d Program_Kasir_3a10.jar && java -jar Program_Kasir_3a10.jar` |
| `Program_Kasir_3a10.dart` | Dart SDK 3.13 (3.x) | `dart run Program_Kasir_3a10.dart` |
| `Soal_Program_Kasir_3a10.md` | Markdown | Dokumen spesifikasi soal & panduan pengujian mahasiswa |
| `Soal_Program_Kasir_3a10.txt` | Plain Text | Salinan teks polos spesifikasi soal |

---

## 6. Skenario Input & Verifikasi Pengujian

### Skenario 1: `TS-PRIMARY` (Multi-Sesi + Underpayment Guard + Ekspor Struk)

```text
1          <- Sesi 1: Pilih Barang #1 (BRG07 Teh Celup Melati Kotak 25s, Rp 7.500)
2          <- Kuantitas 2 (subtotal Rp 15.000)
2          <- Sesi 1: Pilih Barang #2 (BRG02 Minyak Goreng Sawit 2 L, Rp 34.000)
1          <- Kuantitas 1 (subtotal Rp 34.000)
0          <- Selesai belanja Sesi 1 (Total Tagihan Rp 49.000)
40000      <- Bayar tunai Rp 40.000 (kurang -> Uang kurang sebesar Rp 9.000!)
50000      <- Bayar ulang Rp 50.000 (Kembalian Rp 1.000 -> cetak struk_TRX261117-001.txt)
1          <- Konfirmasi pelanggan berikutnya: 1 (Ya, layani pelanggan #2)
4          <- Sesi 2: Pilih Barang #4 (BRG12 Mie Instan Goreng Spesial 85 g, Rp 3.500)
5          <- Kuantitas 5 (Total Tagihan 5 x Rp 3.500 = Rp 17.500)
0          <- Selesai belanja Sesi 2
20000      <- Bayar tunai Rp 20.000 (Kembalian Rp 2.500 -> cetak struk_TRX261117-002.txt)
0          <- Konfirmasi pelanggan berikutnya: 0 (Tutup Kasir)
```

**Hasil yang diharapkan:**
- **Sesi 1**: `TRX261117-001` | Peringatan `Uang kurang sebesar Rp 9.000!` | Total `Rp 49.000` | Kembalian `Rp 1.000`
- **Sesi 2**: `TRX261117-002` | Total `Rp 17.500` | Kembalian `Rp 2.500`
- **Rekap Shift**: Total Pelanggan Terlayani `2 Orang` | Total Omset `Rp 66.500`
- **Berkas Struk**: `struk_TRX261117-001.txt` dan `struk_TRX261117-002.txt`

### Skenario 2: `TS-DEFENSIVE` (Menu Tidak Valid, Keranjang Kosong, Overstock, Kuantitas 0, & Bayar Pas)

```text
99         <- Pilih menu 99 (di luar 1-4) -> Nomor barang tidak valid
0          <- Pilih 0 saat keranjang kosong -> Keranjang masih kosong
2          <- Pilih Barang #2 (BRG02 Minyak Goreng Sawit 2 L, stok 30)
35         <- Input kuantitas 35 (melebihi stok 30) -> Stok tidak mencukupi
1          <- Pilih Barang #1 (BRG07 Teh Celup Melati Kotak 25s, Rp 7.500)
0          <- Input kuantitas 0 -> Kuantitas harus lebih dari 0
1          <- Pilih ulang Barang #1 (BRG07 Teh Celup Melati Kotak 25s)
1          <- Input kuantitas 1 (valid -> masuk keranjang)
0          <- Selesai belanja (Total Tagihan Rp 7.500)
7500       <- Bayar pas Rp 7.500 (Kembalian Rp 0 -> cetak struk_TRX261117-001.txt)
0          <- Konfirmasi pelanggan berikutnya: 0 (Tutup Kasir)
```

**Hasil yang diharapkan:**
- Seluruh input tidak valid tertahan rapi tanpa *crash* (`tidak valid`, `Keranjang masih kosong`, `Stok tidak mencukupi`, `Kuantitas harus lebih dari 0`).
- **Rekap Shift**: Total Pelanggan Terlayani `1 Orang` | Total Omset `Rp 7.500` | Berkas `struk_TRX261117-001.txt`.

---

## 7. Format Aktual Berkas Struk Digital (`struk_TRX261117-001.txt`)

Setiap transaksi lunas mengekspor berkas `struk_TRX261117-00N.txt` (UTF-8) yang persis sama karakter-demi-karakter di seluruh 9 bahasa mengikuti keluaran fungsi `tulisIsiStruk` pada `Program_Kasir_3a10.cpp` (contoh untuk Sesi 1 `TS-PRIMARY`):

```text
============================================================
          STRUK PEMBELIAN WARUNG MAKMUR JAYA
     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton
============================================================
No. Transaksi : TRX261117-001
Kasir         : Rakhmat Dedi G
------------------------------------------------------------
Rincian Belanja:
1. Teh Celup Melati Kotak 25s
   2 x Rp 7.500    = Rp 15.000
2. Minyak Goreng Sawit 2 L
   1 x Rp 34.000   = Rp 34.000
------------------------------------------------------------
Total Tagihan : Rp 49.000
Uang Dibayar  : Rp 50.000
Uang Kembalian: Rp 1.000
============================================================
Terima kasih telah berbelanja di Warung Makmur Jaya!
Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026
============================================================
```

---

## 8. Tabel Perbandingan Sintaks 9 Bahasa

| Aspek Sintaks | C++ (C++17) | Java (JDK 21) | Kotlin (2.1 JVM) | C# 5 (.NET 4.8) | Dart (SDK 3.13) | TypeScript (`tsx`) | JavaScript (Node) | Python (3.12) | PHP (8.4 CLI) |
|---|---|---|---|---|---|---|---|---|---|
| **Deklarasi `class`** | `class Barang { ... };` *(wajib `;`)* | `class Barang { ... }` *(tanpa `;`)* | `class Barang(...) { ... }` *(tanpa `;`)* | `class Barang { ... }` *(tanpa `;`)* | `class Barang { ... }` *(tanpa `;`)* | `class Barang { ... }` *(tanpa `;`)* | `class Barang { ... }` *(tanpa `;`)* | `class Barang:` *(indentasi)* | `class Barang { ... }` *(tanpa `;`)* |
| **Privasi Atribut** | Blok `private:` | Modifier `private` per atribut | `private val` / `private var` | Modifier `private` per field | Prefiks `_` (`_kode`, `_stok`) | Modifier `private` (compile-time) | Field `#` ES2022 (`#kode`, `#stok`) | Name mangling `__` (`self.__stok`) | `private string $kode;` / `private int $stok;` |
| **Konstruktor** | `Barang(...)` | `public Barang(...)` | Primary constructor + blok `init { ... }` | `public Barang(...)` | `Barang(...) : _kode = kode, ...;` *(initializer list)* | `constructor(...)` | `constructor(...)` | `def __init__(self, ...):` | `public function __construct(...)` |
| **Referensi Diri** | `this->kode` | `this.kode` | `this.kode` | `this.kode` | Implisit (`_kode`) / `this._kode` | `this.kode` | `this.#kode` | `self.__kode` | `$this->kode` |
| **Koleksi Objek Dinamis** | `std::vector<Barang>` | `List<Barang>` (`ArrayList<Barang>`) | `MutableList<Barang>` (`mutableListOf()`) | `List<Barang>` | `List<Barang>` (`<Barang>[...]`) | Typed array `Barang[]` | `Array` (`[new Barang(...)]`) | `list[Barang]` | `array` (`[new Barang(...)]`) |
| **Guarding `max(0, ...)`** | `std::max(0, x)` (`<algorithm>`) | `Math.max(0, x)` | `maxOf(0, x)` | `Math.Max(0, x)` | `max(0, x)` (`dart:math`) | `Math.max(0, x)` | `Math.max(0, x)` | `max(0, x)` *(built-in)* | `max(0, x)` *(built-in)* |
| **Tulis Struk UTF-8** | `ofstream` + `flush()`/`close()` | `PrintWriter` + `OutputStreamWriter(..., UTF_8)` | `PrintWriter(OutputStreamWriter(..., UTF_8)).use` | `using (StreamWriter(..., false, new UTF8Encoding(false)))` | `File(...).writeAsStringSync(..., flush: true)` | `fs.writeFileSync(..., 'utf8')` | `fs.writeFileSync(..., 'utf8')` | `with open(..., encoding="utf-8", newline="\n")` | `fopen(..., 'wb')` + `fwrite()` + `fclose()` |

---

## 9. Catatan Teknis & Kesalahan Umum Pemula (*Common Pitfalls*)

- **C++**: Wajib memakai `&` pada `Barang& target = etalase[idx];` agar mutasi stok terjadi *in-place*; lupa `;` pada `};` akhir `class`; `setfill('0')` pada `stringstream` bersifat lengket (*sticky*).
- **Java**: `class Barang` pendamping di berkas `Program_Kasir_3a10.java` tidak boleh berstatus `public`; jangan menutup `PrintWriter(System.out)` dengan `try-with-resources` karena mematikan `System.out` untuk transaksi berikutnya; panggil `scanner.next()` sebelum `scanner.nextLine()` pada `bersihkanTokenSalah()` saat input bukan angka.
- **Kotlin**: Membaca masukan terminal memakai `Scanner(System.`in`)` dengan pemeriksaan `hasNext()` / `hasNextInt()` dan `bersihkanTokenSalah(scanner)`; jangan menaruh `val`/`var` tanpa `private` di primary constructor agar tidak bentrok (*Platform declaration clash*) dengan method `getKode()`; jangan membungkus `PrintWriter(System.out)` dengan `.use { ... }`.
- **C# 5 (.NET Framework 4.x)**: Dikompilasi dengan `csc Program_Kasir_3a10.cs && Program_Kasir_3a10.exe`. Kode menjaga kompatibilitas C# 5 sehingga **tidak** memakai fitur sintaks C# 6+ (interpolasi string maupun expression-bodied member), melainkan memakai `string.Format()` dan blok `{ return ...; }`; variabel `out` dideklarasikan sebelum `int.TryParse()`; serta ekspor berkas memakai `StreamWriter` dengan `new UTF8Encoding(false)` agar bebas 3-byte BOM (`EF BB BF`) dan identik dengan `std::ofstream` C++.
- **Dart**: Gunakan `int.tryParse()` (bukan `int.parse()`) dan selalu periksa `null` pada `stdin.readLineSync()` saat EOF; jangan mengakses `_stok` langsung dari luar `Class Barang` meski berada di satu file yang sama.
- **JavaScript (Node.js)**: Menggunakan private class fields ES2022 (`#kode`, `#nama`, `#kategori`, `#harga`, `#stok`) yang dikunci di runtime V8—di dalam method wajib menulis `this.#stok` (menulis `this.stok` hanya membuat properti publik baru); selalu `await` fungsi input asinkron dan tutup `rl.close()` pada `finally` serta `.catch()`.
- **TypeScript**: Dijalankan dengan `npx tsx Program_Kasir_3a10.ts`; semua angka bertipe `number`, sehingga `parseIntStrict()` memakai regex `/^-?\d+$/` untuk menolak masukan parsial seperti `"12abc"`; jaga penutupan `rl.close()` di `finally` dan `.catch()`.
- **Python**: Enkapsulasi memakai Name Mangling double underscore (`self.__kode`, `self.__nama`, `self.__kategori`, `self.__harga`, `self.__stok`); penulisan berkas menggunakan `with open(..., "w", encoding="utf-8", newline="\n")` agar EOL tetap `\n` (LF) di Windows.
- **PHP**: Akses properti/method objek wajib memakai panah `->` (`$this->stok`, `$target->kurangiStok()`), bukan titik `.` (operator penggabung string); gunakan `parseBilanganBulat()` sebelum casting `(int)` karena `(int)"abc"` bernilai `0`; penulisan struk memakai mode biner `'wb'` untuk menjamin EOL `\n` murni.
