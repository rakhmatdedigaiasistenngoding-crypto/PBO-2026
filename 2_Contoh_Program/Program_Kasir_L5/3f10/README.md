# Program Kasir Warung Makmur Jaya — Versi 3f10
## *Robust Exception Handling*: *Standard `try-catch-finally`* & Pemulihan I/O Berkas CSV (9 Bahasa)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (*single-file*: `Program_Kasir_3f10_<NPM>.java` berbasis berkas CSV lokal tanpa pustaka eksternal) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3f10`**. Delapan bahasa pemrograman lainnya (`C++`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3f10.md](./Soal_Program_Kasir_3f10.md) | 📄 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(Bagian 2.B baris 122–162 & Bagian 3 baris 163–258)* | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3f10`

- **Topik Utama:** *Robust Exception Handling* menggunakan blok standar **`try-catch-finally`** untuk menjaga parsing input pengguna dan pembacaan/pemulihan berkas CSV tanpa membuat aplikasi *crash*.
- **Konsep yang Dipelajari:**
  1. **Input Guard di `Kasir.bacaBilanganBulat()` (`try-catch`):**
     - Membaca token teks lalu mengonversinya menjadi bilangan bulat di dalam blok `try-catch` (misalnya `NumberFormatException` di Java/Kotlin, `FormatException` di Dart).
     - Jika kasir mengetik `"abc"`, program mencetak pesan `[GALAT] Input harus berupa bilangan bulat yang valid ...` dan meminta ulang tanpa menghentikan transaksi.
  2. **Pemulihan Berkas & Guard Baris di `CsvBarangRepository.muatSemua()` (`try-catch-finally`):**
     - **`catch` I/O / File Hilang:** Memicu pemulihan otomatis (`[RECOVERY]`) dengan membuat ulang *seed* 4 produk baseline lalu menyimpannya ke `katalog_3f10.csv`.
     - **Inner `try-catch` per baris CSV:** Baris rusak (harga/stok bukan angka atau kolom `< 7`) dilewati dengan peringatan `[CSV-WARN] Baris ke-N dilewati ...` sehingga produk valid lainnya tetap dimuat.
     - **Blok `finally` eksplisit:** Selalu menutup pembaca berkas ketika masih terbuka dan mencetak `[FINALLY] Pembaca katalog_3f10.csv selesai ditutup rapi.`
     - **Catatan Modernisasi:** Pada Java 7+ / Kotlin / Python, tersedia pola penutupan *resource* otomatis (`try-with-resources`, `.use { ... }`, atau `with open(...)`).
  3. **Fondasi Lengkap `3e20` Tetap Utuh:**
     - Seluruh kontrak `abstract class Barang` & `Pelanggan`, `StrategiPromo` (`PromoNormal`, `PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling` agregasi per SKU), multi-interface `Diskonable` & `Cetakable`, `BarangRepository`, `PelangganRepository`, serta `TransaksiDao` (`riwayat_transaksi_3f10.csv` & `detail_item_3f10.csv`) tetap berjalan penuh dengan penomoran nota berkelanjutan (`TRX261201-001`, `-002`, `-003`, ...).

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen melakukan *auto-seed* **4 produk acak non-sekuensial** lintas subclass (`tanggal referensi: 01-12-2026`) ke `katalog_3f10.csv`:

| No | Kode | Nama Produk | Kategori | Subclass Konkret | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :---: | :---: |
| 1 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | Minuman | `BarangKonsumsi` | Rp 22.000 | `12-12-2026` (11 hari) | **Rp 17.600** | `DISKON 20%` |
| 2 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 13.500 | `BAIK` | Rp 13.500 | `LAYAK` |
| 3 | `BRG04` | Tepung Terigu Serbaguna 1 kg | Sembako | `BarangKonsumsi` | Rp 12.000 | `10-09-2027` | Rp 12.000 | `LAYAK` |
| 4 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | `BarangKonsumsi` | Rp 21.000 | `25-11-2026` (lewat) | Rp 21.000 | `TIDAK LAYAK` |

Daftar pelanggan awal yang di-*seed* otomatis ke `pelanggan_3f10.csv`:
- `PLG-01` — **Ibu Sari** (`Reguler`, `0 poin`)
- `PLG-02` — **Pak Andi** (`Member`, `MBR-2026-01`, saldo awal `1.200 poin`)
- `PLG-03` — **Mba Rina** (`Member`, `MBR-2026-02`, saldo awal `0 poin`)

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **`TGS-3F10-01` — Atribut `satuan_<NPM>` + Ekspansi 10 Barang CSV:** Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (beserta overload konstruktor ber-default `"unit"`), simpan di CSV katalog & detail, dan perluas *seed* menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **`TGS-3F10-02` — Method `validasiUangBayar_<NPM>(String input)`:** Buat method pada `Kasir` yang mengonversi `input` menggunakan `try-catch (NumberFormatException)` (mengembalikan `-1` saat gagal parse) dan menaikkan penghitung `percobaanBayar_<NPM>` di dalam blok **`finally`**.
3. **`TGS-3F10-03` — Method `muatPelangganAman_<NPM>()`:** Terapkan `try-catch-finally` pada `CsvPelangganRepository` untuk menangani `pelanggan_3f10.csv` yang hilang atau berisi baris kolom kurang / poin bukan angka (`[CSV-WARN]`), serta menutup pembaca di **`finally`**.
4. **`TGS-3F10-04` — Watermarking Biodata, Uji CSV Rusak, & Pengumpulan:** Pasang biodata asli (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) di Header, Footer, dan Nota `.txt`, uji penyelipan baris rusak pada CSV, lalu kumpulkan **`Program_Kasir_3f10_<NPM>.java`** (*single-file* Java) ke branch **`versi-3f10`** pada repositori pribadi `PBO-2026-<NPM>`.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Dari `3e20` ke `3f10`:** Melapisi seluruh lapisan input terminal dan persistensi CSV (`Repository` + `DAO`) dengan **`try-catch-finally`** standar tanpa mengubah arsitektur PBO yang sudah mapan.
- **Berlanjut ke `3f20` (*Custom Exception Hierarchy*):** Mengganti validasi status boolean generik dengan hierarki *exception* domain khusus (`KasirException`, `StokTidakCukupException`, `BarangTidakLayakJualException`, `PoinTidakCukupException`, `PembayaranKurangException`).

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3f10.java](./Program_Kasir_3f10.java) | `javac Program_Kasir_3f10.java && java Program_Kasir_3f10` |
| **C++** *(Baseline)* | [Program_Kasir_3f10.cpp](./Program_Kasir_3f10.cpp) | `g++ -std=c++17 Program_Kasir_3f10.cpp -o kasir && ./kasir` |
| **Python** | [Program_Kasir_3f10.py](./Program_Kasir_3f10.py) | `python Program_Kasir_3f10.py` |
| **JavaScript** | [Program_Kasir_3f10.js](./Program_Kasir_3f10.js) | `node Program_Kasir_3f10.js` |
| **TypeScript** | [Program_Kasir_3f10.ts](./Program_Kasir_3f10.ts) | `npx tsx Program_Kasir_3f10.ts` |
| **PHP** | [Program_Kasir_3f10.php](./Program_Kasir_3f10.php) | `php Program_Kasir_3f10.php` |
| **C#** | [Program_Kasir_3f10.cs](./Program_Kasir_3f10.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3f10.kt](./Program_Kasir_3f10.kt) | `kotlinc Program_Kasir_3f10.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3f10.dart](./Program_Kasir_3f10.dart) | `dart run Program_Kasir_3f10.dart` |

---

## 6. Perbandingan Mekanisme `try-catch-finally` Lintas 9 Bahasa

| Bahasa | Sintaks Penanganan Error | Penangkapan Parse Angka | Pembersihan Resource (`finally` / Otomatis) | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- | :--- |
| **Java** | `try { ... } catch (E e) { ... } finally { ... }` | `Integer.parseInt()` → `NumberFormatException` | `finally` manual (`if (pembaca != null) close()`) & `try-with-resources` | *Checked exception* (`FileNotFoundException`, `IOException`) wajib ditangani sejak kompilasi; *catch* spesifik harus sebelum yang umum |
| **C++** | `try { ... } catch (const std::exception& e) { ... }` | `std::stoi()` → `std::invalid_argument` / `std::out_of_range` | Tidak ada keyword `finally`; memakai RAII / destructor / *scope guard* | Stream `std::ifstream` otomatis tertutup saat keluar *scope*; pesan `[FINALLY]` dicetak deterministik di blok akhir |
| **Python** | `try: ... except E as e: ... finally:` | `int()` → `ValueError` | `finally:` eksplisit & *context manager* `with open(...) as f:` | `FileNotFoundError` ditangani sebelum `OSError`; `IndexError` menangkap baris kolom kurang |
| **JavaScript** | `try { ... } catch (e) { ... } finally { ... }` | Validasi token / `Number()` + `throw` `Error` / `RangeError` | `finally { if (fd !== null) fs.closeSync(fd); }` | Node.js `fs.openSync` + `fs.closeSync` menjamin descriptor OS tertutup di `finally` |
| **TypeScript** | `try { ... } catch (e: unknown) { ... } finally { ... }` | Narrowing tipe error (`e instanceof Error`) + parse ketat | `finally { if (fd !== null) fs.closeSync(fd); }` | `catch (e: unknown)` mencegah akses properti tak aman pada objek error |
| **PHP** | `try { ... } catch (\Throwable $e) { ... } finally { ... }` | Validasi `ctype_digit` / `filter_var` + `throw new \InvalidArgumentException` | `finally { if (is_resource($fp)) fclose($fp); }` | `fopen()` / `fclose()` eksplisit di `finally` menjaga handle berkas tertutup rapi |
| **C#** | `try { ... } catch (E e) { ... } finally { ... }` | `int.Parse()` → `FormatException` / `OverflowException` | `finally` manual (`reader?.Close()`) & `using` statement | `FileNotFoundException` ditangkap sebelum `IOException`; UTF-8 tanpa BOM memakai `new UTF8Encoding(false)` |
| **Kotlin** | `try { ... } catch (e: E) { ... } finally { ... }` | `String.toInt()` → `NumberFormatException` | `finally` manual & extension function `.use { ... }` | Tidak ada *checked exception* di Kotlin; `try-catch` juga bisa dipakai sebagai *expression* bernilai balik |
| **Dart** | `try { ... } on E catch (e) { ... } finally { ... }` | `int.parse()` → `FormatException` | `finally` manual (`pembaca?.closeSync()`) | Klausa `on PathNotFoundException` harus ditempatkan sebelum `on FileSystemException`; baris pendek memakai `RangeError` |
