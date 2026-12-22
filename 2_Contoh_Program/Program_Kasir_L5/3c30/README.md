# Program Kasir Warung Makmur Jaya — Versi 3c30
## Polimorfisme Lanjut: `instanceof` & *Safe Downcasting* (`formatInfoKhususSubclass()` & `redeemPoin()`)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (`Program_Kasir_3c30_<NPM>.java`) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3c30`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3c30.md](./Soal_Program_Kasir_3c30.md) | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3c30`

- **Topik Utama:** Polimorfisme Lanjut — Pemeriksaan Tipe Runtime (`instanceof`) & *Safe Downcasting*.
- **Konsep yang Dipelajari:**
  1. **Safe Downcasting Produk di Struk (`Transaksi.formatInfoKhususSubclass(Barang b)`):**
     - Memeriksa tipe aktual objek dengan `instanceof` sebelum melakukan *casting* agar bebas `ClassCastException`.
     - `BarangKonsumsi` $\rightarrow$ `"[Info Konsumsi | Exp: <tanggalKadaluarsa>]"`.
     - `BarangRumahTangga` $\rightarrow$ `"[Info Rumah Tangga | Kemasan: <kondisiKemasan>]"`.
  2. **Safe Downcasting Pelanggan & Redeem Poin (`PelangganMember.redeemPoin()`):**
     - Jika `pelanggan instanceof PelangganMember` dan saldo $\ge 1.000$ poin (`MIN_REDEEM_POIN`), `Kasir` dan `Transaksi` menawarkan penukaran poin langsung saat checkout (`1 poin = Rp 1`).
     - Potongan poin mengurangi tagihan bersih (`hitungTotalAkhir() = max(0, hitungTotalTagihan() - potonganPoin)`), dan poin transaksi baru dihitung dari `hitungTotalAkhir()`.
  3. **Sinergi dengan `3c10` & `3c20`:** Seluruh *overloading* `tambahItem` (`3c10`) dan `@Override` *dynamic dispatch* `isLayakJual()` / `hitungHargaJual()` (`3c20`) tetap dipertahankan secara penuh.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen menguji **4 skenario produk acak** lintas subclass (`tanggal referensi: 01-12-2026`):

| No | Kode | Nama Produk | Subclass | Kondisi / Kadaluarsa | Harga Normal | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| 1 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | `BarangKonsumsi` | `12-12-2026` (11 hari) | Rp 22.000 | **Rp 17.600** | `DISKON 20%` |
| 2 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | `BarangRumahTangga` | `RUSAK_RINGAN` | Rp 14.000 | **Rp 11.900** | `DISKON 15%` |
| 3 | `BRG04` | Tepung Terigu Serbaguna 1 kg | `BarangKonsumsi` | `20-09-2027` | Rp 12.000 | Rp 12.000 | `LAYAK` |
| 4 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | `BarangRumahTangga` | `RUSAK_BERAT` | Rp 19.500 | Rp 19.500 | `TIDAK LAYAK` |

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **Tambahkan atribut `satuan_<NPM>` (`protected`)** pada `Barang` serta perluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **Buat method `tampilkanRingkasanAudit_<NPM>()`** di `Kasir` menggunakan `instanceof` + *downcasting* pada etalase dan daftar pelanggan (jumlah tiap subclass, jumlah produk diskon/tidak layak, serta total saldo poin seluruh `PelangganMember`).
3. **Panggil `tampilkanRingkasanAudit_<NPM>()`** di dalam `tampilkanRekapitulasiShift()`.
4. **Pasang biodata asli** pada Header/Footer dan kumpulkan `Program_Kasir_3c30_<NPM>.java` ke branch `versi-3c30`.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Menutup Seri `3c` (`3c10`–`3c30`):** Seluruh topik polimorfisme (statis *overloading*, dinamis `@Override`, serta `instanceof` + *safe downcasting*) telah lengkap dalam format *single-file* Java.
- **Berlanjut ke Seri `3d` (`3d10`–`3d30`):** Abstraksi Murni (`abstract class` & `interface`), tetap memakai struktur *single-file* Java per versi agar selaras dengan alur pengumpulan GitHub Branch mahasiswa dan sistem pemeriksaan otomatis.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3c30.java](./Program_Kasir_3c30.java) | `javac Program_Kasir_3c30.java && java Program_Kasir_3c30` |
| **C++** *(Baseline)* | [Program_Kasir_3c30.cpp](./Program_Kasir_3c30.cpp) | `g++ -std=c++17 Program_Kasir_3c30.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3c30.py](./Program_Kasir_3c30.py) | `python Program_Kasir_3c30.py` |
| **JavaScript** | [Program_Kasir_3c30.js](./Program_Kasir_3c30.js) | `node Program_Kasir_3c30.js` |
| **TypeScript** | [Program_Kasir_3c30.ts](./Program_Kasir_3c30.ts) | `npx tsx Program_Kasir_3c30.ts` |
| **PHP** | [Program_Kasir_3c30.php](./Program_Kasir_3c30.php) | `php Program_Kasir_3c30.php` |
| **C#** | [Program_Kasir_3c30.cs](./Program_Kasir_3c30.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3c30.kt](./Program_Kasir_3c30.kt) | `kotlinc Program_Kasir_3c30.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3c30.dart](./Program_Kasir_3c30.dart) | `dart run Program_Kasir_3c30.dart` |

---

## 6. Perbandingan Mekanisme *Runtime Type Check & Safe Downcasting* Lintas 9 Bahasa

| Bahasa | Operator Pemeriksaan Tipe | Bentuk Downcasting Aman | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `b instanceof BarangKonsumsi` | `(BarangKonsumsi) b` | Wajib periksa `instanceof` sebelum cast agar bebas `ClassCastException` |
| **C++** | `dynamic_cast<const BarangKonsumsi*>(b)` | Mengembalikan pointer non-`nullptr` bila cocok | Memerlukan RTTI dan minimal 1 method `virtual` (`virtual ~Barang()`) di induk |
| **C#** | `b is BarangKonsumsi bk` | *Pattern matching* langsung ke variabel `bk` | Lebih aman dan ringkas daripada cast manual `(BarangKonsumsi) b` |
| **Kotlin** | `b is BarangKonsumsi` | *Smart cast* otomatis di dalam cabang `if` | Compiler otomatis menyempurnakan tipe tanpa operator `as` manual |
| **Dart** | `b is BarangKonsumsi` | *Type promotion* otomatis ke subclass | Untuk field class (`_pelanggan`), salin ke variabel lokal `final` agar terpromosi |
| **TypeScript** | `b instanceof BarangKonsumsi` | *Type narrowing* otomatis | Compiler mempersempit tipe di blok `if` tanpa `as` paksa |
| **JavaScript** | `b instanceof BarangKonsumsi` | Langsung akses properti/method subclass | Memeriksa rantai prototipe (`prototype chain`) saat *runtime* |
| **Python** | `isinstance(b, BarangKonsumsi)` | Langsung panggil method subclass | Menghormati pewarisan, lebih direkomendasikan daripada `type(b) is ...` |
| **PHP** | `$b instanceof BarangKonsumsi` | Langsung panggil method subclass | Diperiksa saat *runtime* terhadap hierarki class & interface |
