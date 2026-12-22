# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3f10 (Robust Exception Handling: *Standard `try-catch-finally`* & Pemulihan I/O Berkas)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: PENGAMANAN ERROR DENGAN `try-catch-finally`!**  
> Pada [Soal_Program_Kasir_3e20.md](../3e20/Soal_Program_Kasir_3e20.md), Anda telah menghubungkan kasir dengan berkas CSV permanen. Namun di dunia nyata, pengguna bisa mengetik huruf `"abc"` saat diminta angka, atau berkas `katalog_3f10.csv` bisa rusak/hilang secara tak terduga! Jika tidak ditangani dengan blok **`try-catch-finally`**, program langsung berhenti mendadak (*crash*) dan transaksi kasir terputus.  
> Pada **Versi 3f10**, kita memperkuat seluruh titik rawan dengan **Standard Exception Handling (`try-catch-finally`)**:  
> 1. **`bacaBilanganBulat()` dengan `try { Integer.parseInt(...) } catch (NumberFormatException e)`**: Memvalidasi input angka pengguna secara aman tanpa *crash*.  
> 2. **`CsvBarangRepository.muatSemua()` dengan `try-catch-finally`**: Menangani `FileNotFoundException`/`IOException` (otomatis *recovery* via seed + pesan `[RECOVERY]`), melewati baris CSV rusak akibat `NumberFormatException`/`ArrayIndexOutOfBoundsException` (`[CSV-WARN] baris N dilewati`), dan menutup *reader* pada blok `finally` (`[FINALLY]`) — dilengkapi catatan pengenalan pola modern ***try-with-resources*** (`try (...)`).  
> 3. Tetap mempertahankan seluruh fondasi `3e20` (`abstract class`, `StrategiPromo`, `Diskonable`/`Cetakable`, `BarangRepository`, `PelangganRepository`, `TransaksiDao`).
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Abstraksi & Polimorfisme, **Bagian 3 baris 163–258** untuk UML Class Diagram, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3e20.md](../3e20/Soal_Program_Kasir_3e20.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3f10` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3f10_<NPM>.java`) berbasis CSV ke branch GitHub **`versi-3f10`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3f10](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3e20](../3e20/README.md).

---

## 1. Latar Belakang Cerita

Warung Makmur Jaya mulai menggunakan sistem kasir persisten setiap hari. Namun kasir baru melaporkan dua insiden operasional di jam sibuk:
1. Saat terburu-buru, kasir tidak sengaja mengetik huruf `"abc"` atau menekan tombol salah pada kolom jumlah uang/menu sehingga memicu galat konversi angka.
2. Pada pagi hari, ada berkas `katalog_3f10.csv` yang sempat terhapus sebagian atau salah satu baris harganya rusak diedit manual memakai Excel (`"BRG98;Kopi;Minuman;abc;10;KONSUMSI;01-12-2027"`), yang bisa memicu `NumberFormatException` atau `ArrayIndexOutOfBoundsException` saat program mulai berjalan.

Agar warung tidak pernah tutup gara-gara kesalahan ketik atau satu baris CSV rusak, tim pengembang menerapkan **`try-catch-finally`** di lapisan I/O dan input parser: galat ditangkap dengan tenang, baris rusak dilewati dengan peringatan jelas, dan *resource* berkas selalu ditutup bersih di blok `finally`!

---

## 2. Analisis Kebutuhan Sistem

1. **Parsing Input Defensif di `Kasir.bacaBilanganBulat()`**:
   - Membaca baris input teks, lalu mengonversinya memakai `try { int nilai = Integer.parseInt(teks); ... } catch (NumberFormatException e)`.
   - Jika gagal konversi, mengembalikan kode `INPUT_INVALID` dan mencetak pesan ramah tanpa melempar error ke `main()`.
2. **Pemulihan Berkas & Guard Parsing Baris di `CsvBarangRepository.muatSemua()`**:
   - Membuka berkas dengan `BufferedReader` di dalam blok `try`.
   - **`catch (FileNotFoundException e)` / `catch (IOException e)`**: Memicu mekanisme *fallback* auto-seed 4 barang baseline, menulis ulang berkas CSV yang bersih, dan mencetak `[RECOVERY] ...`.
   - **Inner `try-catch` per baris CSV**: Menangkap `NumberFormatException` atau `ArrayIndexOutOfBoundsException` jika ada baris yang jumlah kolomnya kurang atau kolom harga/stok bukan angka; mencetak `[CSV-WARN] Baris ke-N dilewati: ...` dan lanjut ke baris berikutnya.
   - **`finally`**: Memastikan `reader.close()` selalu dipanggil saat `reader != null` (dibungkus `try-catch` mini) serta mencetak `[FINALLY] Pembaca katalog selesai ditutup rapi.` *(catatan: pada Java 7+, pola singkatnya adalah `try-with-resources` `try (BufferedReader r = ...) {}`)*.
3. **Pelindungan `CsvPelangganRepository` & `CsvTransaksiDao`**:
   - Menjaga berkas `pelanggan_3f10.csv`, `riwayat_transaksi_3f10.csv`, dan `detail_item_3f10.csv` agar tetap aman dari baris rusak maupun kegagalan baca/tulis disk.
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (+ persistensi CSV + ekspansi *seed* menjadi **10 barang acak** dari Master `BRG01–BRG20`).
   - Membuat method **`validasiUangBayar_<NPM>(String input)`** (`int`) pada `Kasir` menggunakan `try-catch (NumberFormatException)` + blok `finally` yang menghitung/mencatat jumlah total percobaan input bayar pelanggan.
   - Membuat method **`muatPelangganAman_<NPM>()`** (`List<Pelanggan>`) pada `CsvPelangganRepository` menggunakan `try-catch-finally` untuk menangani `pelanggan_3f10.csv` yang hilang atau berisi baris poin bukan angka (`NumberFormatException`).

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a – 3e**: Core OOP, Pewarisan, Polimorfisme, Abstraksi Murni, & Persistence Repository/DAO.
4. 🎯 **Versi 3f (*Robust Exception Handling*)**:
   - 🎯 **Versi 3f10 (Fokus Modul Ini)**: **Standard `try-catch-finally` & *try-with-resources***.
   - `3f20`: *Custom Exception Hierarchy* (`KasirException`, `StokTidakCukupException`, `BarangTidakLayakJualException`, `PoinTidakCukupException`, `PembayaranKurangException`).
5. **Versi 4a**: Antarmuka Grafis (GUI) berbasis pola arsitektur MVC.

---

## 4. Fokus Pengembangan Versi 3f10 & Diagram UML

### A. Kenapa Butuh `try-catch-finally`? (Analogi Sehari-hari) & Bedanya dengan `3e20`

Pernah salah ketik saat isi formulir atau mendapati file korup di laptop? Di sinilah blok `try-catch-finally` berperan penting:

- **`try` = Zona Uji Coba Berisiko:** Tempat kita menaruh perintah yang mungkin gagal—seperti mengubah teks `"abc"` menjadi angka (`Integer.parseInt`) atau membuka berkas `katalog_3f10.csv` dari harddisk.
- **`catch` = Airbag & Sabuk Pengaman Mobil / Tombol Undo:** Jika terjadi kesalahan di dalam `try`, alih-alih program meledak (*crash*), eksekusi langsung belok ke `catch`. Baris CSV rusak dilewati (`[CSV-WARN]`) atau input salah diminta ulang tanpa menghilangkan keranjang belanja yang sudah diinput!
- **`finally` = Petugas Kebersihan Penutup Pintu:** Apapun yang terjadi—sukses normal maupun jatuh ke `catch`—kode di dalam `finally` **pasti selalu dijalankan**, sehingga pembaca berkas (`BufferedReader`) selalu ditutup bersih dan tidak bocor memori (*resource leak*). Java modern juga punya **`try-with-resources`** sebagai versi otomatisnya.
- **Rujukan Teori Lengkap:** Lihat kembali [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)**, **Bagian 3 (baris 163–258)**, serta **Bagian 8 (baris 555–akhir)**.

**Bedanya dengan Versi Sebelumnya (`3e20` → `3f10`):**

| Aspek | Versi `3e20` (Persistence DAO) | Versi `3f10` (*Standard `try-catch-finally`*) |
| :--- | :--- | :--- |
| **Saat satu baris CSV rusak (kolom huruf/kurang)** | Berpotensi berhenti atau menghentikan proses muat katalog. | Ditangkap inner `try-catch`, dilewati dengan `[CSV-WARN] baris N dilewati`, barang lain tetap dimuat! |
| **Saat berkas CSV hilang / gagal I/O** | Fallback dasar tanpa penjaminan penutupan `finally`. | Ditangani `catch (IOException)` $\rightarrow$ `[RECOVERY]` auto-seed ulang, dan reader ditutup di **`finally`** (`[FINALLY]`). |
| **Saat kasir salah ketik `"abc"` di input** | Validasi dasar. | Ditegaskan lewat `try { Integer.parseInt } catch (NumberFormatException)` agar bebas *crash*. |

### B. Diagram Alir Penanganan Error `try-catch-finally` pada Repository CSV (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI: muatSemua() Katalog CSV"]) --> TryOpen{{"try: Buka BufferedReader katalog_3f10.csv"}}
    TryOpen --> CekAda{"File bisa dibuka & dibaca?"}
    CekAda -- Tidak --> CatchIO["catch FileNotFound/IOException: [RECOVERY] Auto-Seed & Simpan Ulang"]
    CekAda -- Ya --> LoopRow{"Masih ada baris data CSV?"}
    LoopRow -- Ya --> TryParse{{"Inner try: Parse kolom harga & stok"}}
    TryParse --> CekParse{"Format kolom valid?"}
    CekParse -- Tidak --> CatchRow["catch NumberFormat/IndexOutOfBounds: Cetak [CSV-WARN] baris dilewati"]
    CatchRow --> LoopRow
    CekParse -- Ya --> AddObj["Rekonstruksi BarangKonsumsi/RumahTangga & Tambah ke List"]
    AddObj --> LoopRow
    LoopRow -- Tidak --> FinallyBlock
    CatchIO --> FinallyBlock["finally: Tutup reader jika != null & Cetak [FINALLY]"]
    FinallyBlock --> Selesai(["SELESAI: Kembalikan List<Barang> Aman"])
```

### C. Diagram Kelas (*Class Diagram* Versi 3f10 — Fokus Guarding I/O & Input)

```mermaid
classDiagram
    class CsvBarangRepository {
        - pathCsv : String
        + muatSemua() List~Barang~
        + simpanSemua(daftar: List~Barang~) void
    }
    class CsvPelangganRepository {
        - pathCsv : String
        + muatSemua() List~Pelanggan~
        + muatPelangganAman_NPM() List~Pelanggan~
        + simpanSemua(daftar: List~Pelanggan~) void
    }
    class Kasir {
        - barangRepo : BarangRepository
        - pelangganRepo : PelangganRepository
        - transaksiDao : TransaksiDao
        - percobaanBayar_NPM : int
        - bacaBilanganBulat(hasil: int[]) int
        + validasiUangBayar_NPM(input: String) int
    }
    Kasir --> CsvBarangRepository : safe try-catch-finally
    Kasir --> CsvPelangganRepository : safe load
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3f10

Keempat produk berikut dipilih acak non-sekuensial (2 nomor ganjil & 2 nomor genap dari Master `BRG01–BRG20`, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | Minuman | `BarangKonsumsi` | Rp 22.000 | `12-12-2026` (11 hari) | `Rp 17.600` (**DISKON 20%**) |
| 2 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 13.500 | `BAIK` | `Rp 13.500` (`LAYAK`) |
| 3 | `BRG04` | Tepung Terigu Serbaguna 1 kg | Sembako | `BarangKonsumsi` | Rp 12.000 | `10-09-2027` | `Rp 12.000` (`LAYAK`) |
| 4 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | `BarangKonsumsi` | Rp 21.000 | `25-11-2026` (lewat) | `Rp 21.000` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3f10** (`Program_Kasir_3f10.java`) sebagai titik awal. Amati bagaimana blok `try-catch-finally` menjaga parsing angka dan pembacaan CSV dari kerusakan data, lalu lengkapi bagian yang sengaja dihilangkan sesuai matriks tugas di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **Safe Parser `bacaBilanganBulat()` (`try-catch NumberFormatException`)** | **DISEDIAKAN DOSEN** | Menangkap input non-angka pengguna agar tidak pernah menghentikan program. | Memahami penanganan exception runtime bawaan Java pada input terminal. |
| 2 | **Pemulihan CSV di `CsvBarangRepository.muatSemua()` (`try-catch-finally`)** | **DISEDIAKAN DOSEN** | Menangani `FileNotFoundException`/`IOException` (`[RECOVERY]`), melewati baris rusak (`[CSV-WARN]`), & menutup *reader* pada `finally` (`[FINALLY]`). | Mempraktikkan urutan eksekusi `try`, multi-`catch`, dan jaminan pembersihan `finally`. |
| 3 | **Fondasi Lengkap `3e20` (4 Strategi Promo, Multi-Interface, & DAO CSV)** | **DISEDIAKAN DOSEN** | Seluruh kontrak repository, DAO transaksi, redeem poin, & 4 produk uji (`BRG10`, `BRG17`, `BRG04`, `BRG13`) tetap berjalan penuh. | Menunjukkan bahwa *exception handling* melapisi sistem tanpa merusak arsitektur PBO. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3F10-01`** | Atribut `satuan_<NPM>` + Ekspansi 10 Barang CSV | Atribut `protected` & Skema CSV | Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (lengkapi overload `"unit"`), simpan di CSV katalog & detail, lalu perluas *seed* menjadi **10 barang acak** dari Master `BRG01–BRG20`. | `satuan_<NPM>: String` | `getSatuan_<NPM>()` + 10 baris barang di CSV |
| **`TGS-3F10-02`** | Method `validasiUangBayar_<NPM>(String input)` | Method `Kasir` (`int`) dengan `try-catch-finally` | Konversi `input` dengan `Integer.parseInt` di dalam `try`; tangkap `NumberFormatException` (cetak galat & kembalikan `-1`); di blok **`finally`**, naikkan penghitung percobaan (`percobaanBayar_<NPM>++`) dan cetak jumlah percobaan ke layar. | `input: String` | Nilai `int` uang bayar valid atau `-1` bila gagal parse |
| **`TGS-3F10-03`** | Method `muatPelangganAman_<NPM>()` | Method `CsvPelangganRepository` (`List<Pelanggan>`) | Terapkan `try-catch-finally` saat membaca `pelanggan_3f10.csv`: lewati baris dengan kolom kurang/`NumberFormatException` dengan pesan `[CSV-WARN]`, *recovery* jika file hilang, dan tutup reader di **`finally`**. | *(tanpa parameter)* | `List<Pelanggan>` bersih tanpa crash akibat baris rusak |
| **`TGS-3F10-04`** | Watermarking Biodata & Uji Berkas CSV Rusak | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa` ke biodata asli, lalu uji menyelipkan 1 baris rusak di CSV untuk memastikan `[CSV-WARN]` & `[FINALLY]` bekerja. | Input interaktif & CSV | Header, Footer, Struk `.txt`, & pemulihan aman tanpa crash |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan biodata asli pada Header Program, Nota `.txt`, dan Footer Program.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Simbol wajib berakhiran `_<NPM>`: `satuan_<NPM>`, `validasiUangBayar_<NPM>(...)`, `muatPelangganAman_<NPM>()`, `percobaanBayar_<NPM>`.
- Nama file pengumpulan wajib: `Program_Kasir_3f10_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Wajib** menggunakan `try-catch-finally` standar Java (`3f10`), **BELUM** membuat *custom exception class* sendiri (`KasirException`/`StokTidakCukupException` adalah materi `3f20`).
- **Dilarang** mengosongkan blok `catch` (*empty catch / silent swallow*); setiap `catch` wajib mencetak pesan log/peringatan atau melakukan langkah *recovery* yang jelas.
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | Input huruf `"abc"` saat pilih pelanggan atau jumlah bayar ditangani `try-catch` tanpa *crash*? | [ ] |
| 2 | Menyelipkan 1 baris korup pada CSV tetap memuat baris valid lainnya dan memicu `[CSV-WARN]` + `[FINALLY]`? | [ ] |
| 3 | `validasiUangBayar_<NPM>()` dan `muatPelangganAman_<NPM>()` menjalankan blok `finally` dalam skenario sukses maupun gagal? | [ ] |
| 4 | Etalase berisi **10 barang** dengan `satuan_<NPM>`, biodata asli tercetak, dan file dinamai `Program_Kasir_3f10_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Exception*** | Kejadian tidak normal saat program berjalan (*runtime*) — seperti input bukan angka atau berkas hilang — yang dapat ditangkap agar aplikasi tidak mati mendadak. |
| 2 | ***`try-catch-finally`*** | Blok pengaman standar: `try` mencoba kode berisiko, `catch` menangani galat yang muncul, dan `finally` selalu dieksekusi di akhir untuk membersihkan *resource* (seperti menutup file). |
| 3 | ***Checked vs Unchecked Exception*** | *Checked* (`IOException`, `FileNotFoundException`) wajib ditangani atau dideklarasikan sejak kompilasi; *Unchecked* (`NumberFormatException`, `ArrayIndexOutOfBoundsException`) muncul dari kesalahan logika/data saat runtime. |
| 4 | ***try-with-resources*** | Sintaks ringkas Java (`try (BufferedReader br = ...)`) yang otomatis menutup objek `AutoCloseable` setelah blok selesai tanpa perlu menulis `finally { br.close(); }` manual. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3F10-01`** | Positive — `PromoJumatBerkah` & Persistensi Aman | Folder bersih dari CSV. Pilih `Pak Andi` (`1.200` poin), beli `2x BRG10` (`35.200`) + `1x BRG17` (`13.500`) + `1x BRG04` (`12.000`) = `60.700`, Promo `[2]` (`PromoJumatBerkah`), redeem `1000`, bayar `60000`. | `PromoJumatBerkah` 10% (`Minuman` + `Sembako` `47.200`) = `-Rp 4.720` (`55.980`), redeem `-Rp 1.000`, akhir `Rp 54.980`, kembalian `Rp 5.020`, saldo Pak Andi `749 poin`. | [ ] |
| **`TC-3F10-02`** | Positive — Penolakan Expired & Sesi ke-2 | Lanjut sesi 2 (`Ibu Sari`), coba `4` (`BRG13`), beli `1x BRG10` (`17.600`) + `[9]` `BRG17` (`13.500`), Promo `[1]`, bayar `35000`, tutup `0`. | `BRG13` ditolak; total `Rp 31.100`, kembalian `Rp 3.900`; omset `Rp 86.080`; stok `BRG10=22`, `BRG17=38`, `BRG04=34`, `BRG13=30`. | [ ] |
| **`TC-3F10-03`** | Exception — Input Non-Angka & Baris CSV Rusak | Uji `TS-DEFENSIVE` (`abc\n99\n3\n0\n4\n8\nBRG99\n2\n99\n2\n3\n0\nabc\n4\n-100\n10000\n40000\n0\n`) + tambahkan 1 baris rusak `BRGXX;Rusak;X;huruf;5;KONSUMSI;01-01-2027` ke `katalog_3f10.csv`. | Input `"abc"` tertangkap aman; baris rusak memicu `[CSV-WARN]` & tetap memuat 4 produk valid; `[FINALLY]` tercetak; Mba Rina akhir `Rp 38.000` (`380 poin`). | [ ] |
| **`TC-3F10-04`** | Unit — `validasiUangBayar_<NPM>` & `muatPelangganAman_<NPM>` | Kirim `"lima ribu"` lalu `"40000"` ke `validasiUangBayar_<NPM>`, dan rusakkan 1 baris poin di `pelanggan_3f10.csv`. | Panggilan pertama mengembalikan `-1` (`finally` mencatat percobaan #1), kedua mengembalikan `40000`; `muatPelangganAman_<NPM>()` melewati baris rusak tanpa crash. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
==================================================================================
[FINALLY] Pembaca katalog_3f10.csv selesai ditutup rapi.
...
[GALAT] Input harus berupa bilangan bulat yang valid (tertangkap NumberFormatException)!
...
Total Belanja         : Rp 60.700
Promo (Promo Jumat Berkah): -Rp 4.720
Redeem Poin (1000 pt) : -Rp 1.000
Total Diskon Faktur   : -Rp 5.720 [Promo Jumat Berkah + Redeem 1000 poin]
Total Tagihan Akhir   : Rp 54.980
Uang Dibayar          : Rp 60.000
Uang Kembalian        : Rp 5.020
Poin Transaksi Ini    : +549 poin
Status Pelanggan      : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 749 poin]
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3f10` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3f10_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3f10_<NPM>.java`).
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push berkas `.java` ke repositori pribadi `PBO-2026-<NPM>` pada branch **`versi-3f10`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom:** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3f10` + **File (`File`)** nota **`struk_*.txt`** *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

```java
public class UjiExceptionStandar3f10 {
    public static void main(String[] args) {
        try {
            int angka = Integer.parseInt("bukan_angka");
            System.out.println(angka);
        } catch (NumberFormatException e) {
            System.out.println("[TEST-OK] Tertangkap aman: " + e.getMessage());
        } finally {
            System.out.println("[FINALLY-OK] Blok pembersihan selalu dieksekusi.");
        }
    }
}
```
