# Program Kasir Warung Makmur Jaya — Versi 3f20
## *Robust Exception Handling*: *Custom Exception Hierarchy* (`KasirException` & 4 Subclass Domain) — 9 Bahasa

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (*single-file*: `Program_Kasir_3f20_<NPM>.java` menggunakan berkas CSV lokal tanpa pustaka eksternal) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3f20`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3f20.md](./Soal_Program_Kasir_3f20.md) | 📄 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(Bagian 2.B baris 122–162 & Bagian 3 baris 163–258)* | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3f20`

- **Topik Utama:** *Robust Exception Handling* berbasis **Hierarki *Custom Exception* Domain (`KasirException`)** — meningkatkan penanganan kesalahan bawaan bahasa (`3f10`) dan persistensi *Repository/DAO* CSV (`3e20`) menjadi exception khusus aturan bisnis toko ritel pembawa konteks angka yang terstruktur.
- **Konsep yang Dipelajari:**
  1. **Induk Hierarki `KasirException`:**
     - Pada Java mewarisi `Exception` (*Checked Exception*), sehingga *compiler* mewajibkan deklarasi `throws` pada lapisan domain dan blok `try-catch` pada *controller*.
  2. **4 Subclass Konkret Pembawa Konteks Domain:**
     - `StokTidakCukupException` (`kodeBarang`, `diminta`, `stokTersedia`) — dilempar saat kuantitas belanja melebihi stok.
     - `BarangTidakLayakJualException` (`kodeBarang`, `statusKelayakan`) — dilempar saat produk kedaluwarsa atau kemasan rusak berat.
     - `PoinTidakCukupException` (`poinDiminta`, `saldoTersedia`) — dilempar saat *redeem* poin di bawah `1.000` atau melebihi saldo Member.
     - `PembayaranKurangException` (`tagihanAkhir`, `uangDibayar`, `getKekurangan()`) — dilempar saat uang tunai kurang dari tagihan akhir.
  3. **Pemisahan Tugas (*Throw* di Model, *Multi-Catch* di Controller `Kasir`):**
     - `Transaksi.tambahItem(...)`, `PelangganMember.redeemPoin(...)`, dan `Transaksi.prosesPelunasan(int)` melempar exception bisnis tanpa mencetak langsung ke layar.
     - `Kasir` menangkap setiap subclass secara berurutan (spesifik ke umum) dan mencetak format seragam `[GALAT-<NamaException>] <pesan>`.
  4. **Fondasi `3e20` & `3f10` Tetap Terjaga:**
     - Persistensi CSV UTF-8 tanpa BOM pemisah `;` (`katalog_3f20.csv`, `pelanggan_3f20.csv`, `riwayat_transaksi_3f20.csv`, `detail_item_3f20.csv`), penomoran berkelanjutan `TRX261201-001`, `-002`, `-003`, serta blok `try-catch-finally` dengan pesan `[RECOVERY]`, `[CSV-WARN]`, dan `[FINALLY]`.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen melakukan *auto-seed* **4 produk acak non-sekuensial** lintas subclass (`tanggal referensi: 01-12-2026`) ke `katalog_3f20.csv`:

| No | Kode | Nama Produk | Kategori | Subclass Konkret | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :---: | :---: |
| 1 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | `BarangKonsumsi` | Rp 18.000 | `05-12-2026` (4 hari) | **Rp 14.400** | `DISKON 20%` |
| 2 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 4.500 | `RUSAK_RINGAN` | **Rp 3.825** | `DISKON 15%` |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | Sembako | `BarangKonsumsi` | Rp 16.500 | `18-11-2027` | Rp 16.500 | `LAYAK` |
| 4 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | `BarangKonsumsi` | Rp 3.500 | `01-11-2026` (lewat) | Rp 3.500 | `TIDAK LAYAK` |

Daftar pelanggan awal yang di-*seed* otomatis ke `pelanggan_3f20.csv`:
- `PLG-01` — **Ibu Sari** (`Reguler`, `0 poin`)
- `PLG-02` — **Pak Andi** (`Member`, `MBR-2026-01`, saldo awal `1.200 poin`)
- `PLG-03` — **Mba Rina** (`Member`, `MBR-2026-02`, saldo awal `0 poin`)

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **`TGS-3F20-01` — Atribut `satuan_<NPM>` + Ekspansi 10 Barang CSV:** Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (lengkap dengan overload ber-default `"unit"`), ikut simpan pada berkas CSV, dan perluas *seed* katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **`TGS-3F20-02` — Subclass `KodeSkuTidakValidException_<NPM>`:** Buat turunan kelima dari `KasirException` yang menyimpan `kodeInput`, lempar saat pencarian SKU (`[8]`) tidak menemukan produk di etalase, dan tangkap di `Kasir` dengan pesan `[GALAT-KodeSkuTidakValidException]`.
3. **`TGS-3F20-03` — Method `catatLogGalat_<NPM>(KasirException e)`:** Tulis jejak kronologis setiap pelanggaran aturan bisnis ke berkas `log_galat_<NPM>.txt` secara *append* menggunakan `try-catch-finally`, lalu panggil di setiap blok `catch` `KasirException` pada `Kasir`.
4. **`TGS-3F20-04` — Watermarking Biodata, Uji 5 Jenis Exception, & Pengumpulan:** Pasang biodata asli (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) pada Header, Footer, dan Nota `.txt`, uji kelima jenis `KasirException`, lalu kumpulkan **`Program_Kasir_3f20_<NPM>.java`** (*single-file* Java berbasis CSV lokal) ke branch **`versi-3f20`** pada repositori pribadi `PBO-2026-<NPM>`.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Dari `3f10` ke `3f20`:** Meningkatkan penanganan error standar (`NumberFormatException`, `IOException`) menjadi hierarki *Custom Exception* domain (`KasirException` + 4 subclass konkret) yang memisahkan aturan bisnis (Model) dari pelaporan galat ke pengguna (Controller).
- **Berlanjut ke `4a` (*GUI & Arsitektur MVC*):** Menghubungkan kelas Model, Repository/DAO, dan hierarki `KasirException` yang sama ke antarmuka grafis agar pesan galat tampil sebagai dialog UI tanpa mengubah logika bisnis.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3f20.java](./Program_Kasir_3f20.java) | `javac Program_Kasir_3f20.java && java Program_Kasir_3f20` |
| **C++** *(Baseline)* | [Program_Kasir_3f20.cpp](./Program_Kasir_3f20.cpp) | `g++ -std=c++17 Program_Kasir_3f20.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3f20.py](./Program_Kasir_3f20.py) | `python Program_Kasir_3f20.py` |
| **JavaScript** | [Program_Kasir_3f20.js](./Program_Kasir_3f20.js) | `node Program_Kasir_3f20.js` |
| **TypeScript** | [Program_Kasir_3f20.ts](./Program_Kasir_3f20.ts) | `npx tsx Program_Kasir_3f20.ts` |
| **PHP** | [Program_Kasir_3f20.php](./Program_Kasir_3f20.php) | `php Program_Kasir_3f20.php` |
| **C#** | [Program_Kasir_3f20.cs](./Program_Kasir_3f20.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3f20.kt](./Program_Kasir_3f20.kt) | `kotlinc Program_Kasir_3f20.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3f20.dart](./Program_Kasir_3f20.dart) | `dart run Program_Kasir_3f20.dart` |

---

## 6. Perbandingan Hierarki *Custom Exception* Lintas 9 Bahasa

| Bahasa | Deklarasi Induk `KasirException` | Pewarisan Subclass | Tipe (*Checked* / *Unchecked*) | Sintaks Penangkapan Spesifik |
| :--- | :--- | :--- | :---: | :--- |
| **Java** | `class KasirException extends Exception` | `extends KasirException` | *Checked* (`throws` wajib) | `catch (StokTidakCukupException e)` |
| **C++** | `class KasirException : public std::runtime_error` | `: public KasirException` | *Unchecked* | `catch (const StokTidakCukupException& e)` |
| **Python** | `class KasirException(Exception):` | `(KasirException)` | *Unchecked* | `except StokTidakCukupException as e:` |
| **JavaScript** | `class KasirException extends Error` | `extends KasirException` | *Unchecked* | `catch (e) { if (e instanceof ...) }` |
| **TypeScript** | `class KasirException extends Error` | `extends KasirException` | *Unchecked* | `catch (e) { if (e instanceof ...) }` |
| **PHP** | `class KasirException extends Exception` | `extends KasirException` | *Unchecked* | `catch (StokTidakCukupException $e)` |
| **C#** | `class KasirException : Exception` | `: KasirException` | *Unchecked* | `catch (StokTidakCukupException e)` |
| **Kotlin** | `open class KasirException(pesan: String) : Exception(pesan)` | `: KasirException(pesan)` | *Unchecked* (`@Throws` opsional) | `catch (e: StokTidakCukupException)` |
| **Dart** | `class KasirException implements Exception` | `extends KasirException` | *Unchecked* | `on StokTidakCukupException catch (e)` |
