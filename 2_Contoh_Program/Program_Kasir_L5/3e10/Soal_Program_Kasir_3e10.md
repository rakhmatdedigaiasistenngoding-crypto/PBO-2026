# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3e10 (Persistence: *Repository Pattern* Polimorfis — `BarangRepository` & `PelangganRepository`)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: PERSISTENCE BERBASIS REPOSITORY POLIMORFIS!**  
> Hingga [Soal_Program_Kasir_3d30.md](../3d30/Soal_Program_Kasir_3d30.md), setiap kali program kasir ditutup, **stok barang yang berkurang dan saldo poin Member yang berubah langsung hilang dari RAM** (*in-memory only*) — saat program dijalankan lagi, data selalu kembali seperti awal!  
> Pada **Versi 3e10**, kita memisahkan urusan penyimpanan data permanen dari logika kasir menggunakan **Pola Desain *Repository* (`BarangRepository` & `PelangganRepository`)**:  
> 1. Mendefinisikan kontrak **`interface BarangRepository`** dan **`interface PelangganRepository`** agar `Kasir` tidak terikat pada satu jenis penyimpanan.  
> 2. Mengimplementasikan **`CsvBarangRepository`** (`katalog_3e10.csv`) dan **`CsvPelangganRepository`** (`pelanggan_3e10.csv`) untuk memuat & menyimpan objek polimorfis (`BarangKonsumsi` vs `BarangRumahTangga`, `PelangganReguler` vs `PelangganMember`).  
> 3. Menyertakan contoh bonus **`SqliteBarangRepository` & `SqlitePelangganRepository`** pada modul pembanding bahasa **Python (`sqlite3`)**, sementara seluruh 9 bahasa tetap memakai berkas CSV lokal agar mudah dikompilasi tanpa pustaka eksternal tambahan.
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pilar Abstraksi & Polimorfisme, **Bagian 3 baris 163–258** untuk UML Class Diagram, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3d30.md](../3d30/Soal_Program_Kasir_3d30.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3e10` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3e10_<NPM>.java`) menggunakan berkas CSV lokal ke branch GitHub **`versi-3e10`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python` [+ contoh `sqlite3`], `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3e10](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3d30](../3d30/README.md).

---

## 1. Latar Belakang Cerita

Pemilik Warung Makmur Jaya mengeluhkan masalah nyata setiap kali aplikasi kasir dimatikan saat ganti shift atau listrik padam: stok minyak goreng yang sudah terjual dan poin Member milik Pak Andi mendadak kembali ke angka semula saat program dinyalakan kembali! Padahal di Seri `2b` dahulu program sudah pernah membaca CSV, tetapi di Seri `3` seluruh objek masih di-*hardcode* di dalam RAM.

Di sisi lain, tim pengembang tidak mau menaruh kode baca-tulis file `FileReader`/`PrintWriter` langsung di dalam `Class Barang`, `Transaksi`, atau `Kasir` karena suatu saat toko ingin mengganti penyimpanan dari **berkas CSV** menjadi **database SQLite** tanpa merusak logika kasir. Solusi standar industri adalah ***Repository Pattern***: menyembunyikan cara baca-tulis penyimpanan di balik sebuah `interface`, lalu merekonstruksi objek subclass yang tepat (`BarangKonsumsi` vs `BarangRumahTangga`, `PelangganReguler` vs `PelangganMember`) secara polimorfis saat data dimuat dari disk!

---

## 2. Analisis Kebutuhan Sistem

1. **Kontrak `interface BarangRepository`**:
   - `List<Barang> muatSemua();` — membaca berkas master (`katalog_3e10.csv`), lalu membuat `BarangKonsumsi` atau `BarangRumahTangga` sesuai kolom `jenis_subclass`; jika berkas belum ada, otomatis membuat data *seed* awal 4 produk baseline lalu menyimpannya.
   - `void simpanSemua(List<Barang> daftarBarang);` — menulis ulang kondisi etalase terbaru (termasuk `stok` hasil mutasi transaksi) ke CSV dengan encoding UTF-8 tanpa BOM.
2. **Kontrak `interface PelangganRepository`**:
   - `List<Pelanggan> muatSemua();` — membaca berkas (`pelanggan_3e10.csv`) dan merekonstruksi `PelangganReguler` atau `PelangganMember` beserta saldo poin terakhir; otomatis *seed* 3 pelanggan awal jika berkas belum ada.
   - `void simpanSemua(List<Pelanggan> daftarPelanggan);` — menyimpan perubahan saldo poin setelah `redeemPoin` & `prosesPoinBelanja`.
3. **Implementasi Konkret CSV & Bonus SQLite (Python)**:
   - **`CsvBarangRepository implements BarangRepository`** (`katalog_3e10.csv`, pemisah titik koma `;`, kolom: `kode;nama;kategori;harga;stok;jenis_subclass;info_khusus`).
   - **`CsvPelangganRepository implements PelangganRepository`** (`pelanggan_3e10.csv`, pemisah `;`, kolom: `id;nama;tipe;no_member;poin`).
   - **Bonus Referensi Python (`Program_Kasir_3e10.py`):** Menyediakan `SqliteBarangRepository` dan `SqlitePelangganRepository` menggunakan modul standar `sqlite3` agar mahasiswa dapat melihat betapa mudahnya mengganti media penyimpanan dari CSV ke SQLite tanpa mengubah kode inti `Kasir`!
4. **Integrasi di `Kasir` (Dependency Injection via Constructor)**:
   - `Kasir` menerima objek `BarangRepository` dan `PelangganRepository` pada konstruktornya (*loose coupling*), memanggil `muatSemua()` saat shift dibuka, dan memanggil `simpanSemua(...)` tepat setelah setiap transaksi berhasil dibayar lunas.
5. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `protected String satuan_<NPM>` pada `abstract class Barang`, **ikut menyimpannya ke kolom CSV ke-8** (`;satuan`), dan memperluas *seed* etalase menjadi **10 barang acak** dari Master `BRG01–BRG20`.
   - Menambahkan method **`Barang cariByKode_<NPM>(String kode)`** pada `interface BarangRepository` & implementasinya di `CsvBarangRepository`.
   - Menambahkan method **`void eksporSnapshotCsv_<NPM>(String namaFile)`** pada `CsvBarangRepository` untuk mengekspor salinan laporan stok etalase siap audit.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a – 3d**: Core OOP, Pewarisan, Polimorfisme Lengkap, & Abstraksi Murni (`abstract class` + `interface`).
4. 🎯 **Versi 3e (Persistence — DAO & Repository Polimorfis)**:
   - 🎯 **Versi 3e10 (Fokus Modul Ini)**: **`BarangRepository` & `PelangganRepository` (CSV Polimorfis 9 Bahasa + Contoh `sqlite3` Python)**.
   - `3e20`: `TransaksiDao` (Persistensi Riwayat Nota & Detail Item Transaksi).
5. **Versi 3f (Robust Exception Handling)** (`3f10`, `3f20`) & **Versi 4a (Antarmuka Grafis / GUI berbasis MVC)**.

---

## 4. Fokus Pengembangan Versi 3e10 & Diagram UML

### A. Kenapa Butuh *Repository Pattern*? (Analogi Sehari-hari) & Bedanya dengan `3d30`

Biar konsep persistensi OOP ini langsung klik sebelum membuka kode:

- ***In-Memory* vs *Repository* = Main Game Tanpa *Save* vs Punya *Memory Card / Cloud Save*:** Selama ini (`3a10`–`3d30`), semua stok & poin hanya hidup di RAM seperti main game tanpa fitur *save*—begitu aplikasi ditutup, skor kembali ke nol. Dengan *Repository*, setiap kali transaksi selesai, program langsung menekan tombol *Save Game* ke berkas CSV (atau SQLite).
- ***Repository Interface* = Colokan Adaptor Universal:** `Kasir` cukup bilang `barangRepo.simpanSemua(etalase)` lewat interface `BarangRepository`. Ia tidak peduli di belakang layar data itu ditulis ke **CSV** (`CsvBarangRepository`) atau ke **SQLite** (`SqliteBarangRepository`)—persis seperti HP yang tetap bisa dicas lewat kabel USB tanpa peduli sumber listriknya dari stopkontak PLN atau powerbank.
- **Rekonstruksi Polimorfis (*Hydration*):** Saat membaca baris `KONSUMSI;10-12-2026` dari CSV, `CsvBarangRepository` otomatis membangkitkan objek `new BarangKonsumsi(...)`, bukan `Barang` biasa (yang memang `abstract`).
- **Rujukan Teori Lengkap:** Lihat kembali [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)** dan **Bagian 3 (baris 163–258)**.

**Bedanya dengan Versi Sebelumnya (`3d30` → `3e10`):**

| Aspek | Versi `3d30` (Abstraksi Murni / *In-Memory*) | Versi `3e10` (*Repository Pattern* Polimorfis) |
| :--- | :--- | :--- |
| **Sumber data etalase & pelanggan** | Di-*hardcode* langsung di dalam `Kasir`. | Dimuat dari berkas permanen (`katalog_3e10.csv` & `pelanggan_3e10.csv`) lewat `Repository`. |
| **Nasib stok & poin saat app ditutup** | Hilang / kembali reset ke angka awal. | **Tersimpan permanen (`simpanSemua`)** dan otomatis terbaca lagi saat shift berikutnya dibuka. |
| **Pemisahan tanggung jawab (*SoC*)** | `Kasir` menginisialisasi data sendiri. | `Kasir` menerima `BarangRepository` & `PelangganRepository` dari luar (*Dependency Injection*). |

### B. Diagram Alir Siklus *Load – Transact – Save* (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI: Buka Aplikasi Kasir 3e10"]) --> Prep{{"Siapkan CsvBarangRepository & CsvPelangganRepository"}}
    Prep --> CekCsv{"Berkas CSV Katalog & Pelanggan sudah ada?"}
    CekCsv -- Tidak --> Seed["Tulis Data Seed Awal (4 Barang + 3 Pelanggan) ke CSV"]
    CekCsv -- Ya --> Load["Muat & Rekonstruksi Objek Polimorfis dari CSV"]
    Seed --> Load
    Load --> Menu[/"Tampilkan Etalase, Pelanggan, & Layani Checkout"/]
    Menu --> Bayar{"Transaksi Lunas?"}
    Bayar -- Tidak --> Menu
    Bayar -- Ya --> Persist["Panggil repo.simpanSemua(etalase) & simpanSemua(pelanggan) ke CSV"]
    Persist --> Tanya{"Lanjut transaksi berikutnya?"}
    Tanya -- Ya --> Menu
    Tanya -- Tidak --> Rekap[/"Cetak Rekap Shift & Lokasi Berkas CSV Persisten"/]
    Rekap --> Selesai(["SELESAI: State Tersimpan Aman di Disk"])
```

### C. Diagram Kelas (*Class Diagram* Versi 3e10 — Fokus Repository Polimorfis)

```mermaid
classDiagram
    class BarangRepository {
        <<interface>>
        + muatSemua() List~Barang~
        + simpanSemua(daftar: List~Barang~) void
        + cariByKode_NPM(kode: String) Barang
    }
    class PelangganRepository {
        <<interface>>
        + muatSemua() List~Pelanggan~
        + simpanSemua(daftar: List~Pelanggan~) void
    }
    class CsvBarangRepository {
        - pathCsv : String
        + muatSemua() List~Barang~
        + simpanSemua(daftar: List~Barang~) void
        + cariByKode_NPM(kode: String) Barang
        + eksporSnapshotCsv_NPM(namaFile: String) void
    }
    class CsvPelangganRepository {
        - pathCsv : String
        + muatSemua() List~Pelanggan~
        + simpanSemua(daftar: List~Pelanggan~) void
    }
    class Kasir {
        - barangRepo : BarangRepository
        - pelangganRepo : PelangganRepository
    }
    BarangRepository <|.. CsvBarangRepository : implements
    PelangganRepository <|.. CsvPelangganRepository : implements
    Kasir --> BarangRepository : uses
    Kasir --> PelangganRepository : uses
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3e10

Keempat produk berikut dipilih acak non-sekuensial (2 nomor ganjil & 2 nomor genap dari Master `BRG01–BRG20`, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | `BarangKonsumsi` | Rp 34.000 | `10-12-2026` (9 hari) | `Rp 27.200` (**DISKON 20%**) |
| 2 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 4.500 | `BAIK` | `Rp 4.500` (`LAYAK`) |
| 3 | `BRG09` | Air Mineral Galon 19 L | Minuman | `BarangKonsumsi` | Rp 20.000 | `15-10-2027` | `Rp 20.000` (`LAYAK`) |
| 4 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | Perlengkapan Rumah | `BarangRumahTangga` | Rp 13.000 | `RUSAK_BERAT` | `Rp 13.000` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3e10** (`Program_Kasir_3e10.java`) sebagai titik awal. Perhatikan bagaimana `CsvBarangRepository` dan `CsvPelangganRepository` membaca teks CSV lalu menghidupkannya kembali menjadi objek `BarangKonsumsi`, `BarangRumahTangga`, `PelangganReguler`, dan `PelangganMember`, kemudian lengkapi modifikasi sesuai matriks tugas berikut.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **`interface BarangRepository` & `CsvBarangRepository`** | **DISEDIAKAN DOSEN** | Kontrak + implementasi baca/tulis `katalog_3e10.csv` dengan *auto-seed* 4 barang baseline jika file belum ada. | Memahami pemisahan akses disk dari logika bisnis domain `Barang`. |
| 2 | **`interface PelangganRepository` & `CsvPelangganRepository`** | **DISEDIAKAN DOSEN** | Kontrak + implementasi baca/tulis `pelanggan_3e10.csv` lengkap dengan saldo poin Member terbaru. | Mempraktikkan rekonstruksi polimorfis `PelangganReguler` vs `PelangganMember`. |
| 3 | **Auto-Persist di `Kasir` + 4 Strategi Promo (`3d20`) & Multi-Interface (`3d30`)** | **DISEDIAKAN DOSEN** | `Kasir` otomatis memanggil `simpanSemua(...)` tiap transaksi lunas sambil menjaga seluruh fitur `Diskonable`, `Cetakable`, & `StrategiPromo`. | Melihat cara kerja *Dependency Injection* di `Kasir` saat menjalankan transaksi nyata. |
| 4 | **Bonus Referensi `SqliteRepository` di Python** | **DISEDIAKAN DOSEN (`3e10.py`)** | Implementasi `SqliteBarangRepository` & `SqlitePelangganRepository` memakai modul bawaan `sqlite3` Python. | Membandingkan kesederhanaan pertukaran backend CSV vs SQLite di balik interface sama. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3E10-01`** | Atribut `satuan_<NPM>` + Persistensi Kolom CSV + 10 Barang | Atribut `protected` & Skema CSV (`8` kolom) | Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (lengkapi konstruktor overload `"unit"`), simpan sebagai kolom ke-8 pada `katalog_3e10.csv`, muat kembali saat `muatSemua()`, dan perluas *seed* menjadi **10 barang acak** dari `BRG01–BRG20`. | `satuan_<NPM>: String` | `getSatuan_<NPM>()` + 10 baris di CSV tersimpan & termuat ulang |
| **`TGS-3E10-02`** | Method `cariByKode_<NPM>(String kode)` pada `BarangRepository` | Method Interface & Implementasi | Deklarasikan `Barang cariByKode_<NPM>(String kode)` pada `interface BarangRepository` dan implementasikan di `CsvBarangRepository` (*case-insensitive* membaca data terbaru dari CSV, kembalikan `null` bila tak ada). | `kode: String` | Objek `Barang` yang cocok atau `null` |
| **`TGS-3E10-03`** | Method `eksporSnapshotCsv_<NPM>(String namaFile)` | Method `CsvBarangRepository` (`void`) | Tambahkan method yang mengekspor ringkasan stok terkini etalase (`kode;nama;stok;satuan_<NPM>;status_jual`) ke berkas snapshot baru, lalu panggil otomatis di akhir `tampilkanRekapitulasiShift()`. | `namaFile: String` | Berkas snapshot CSV tercipta di folder kerja |
| **`TGS-3E10-04`** | Watermarking Biodata & Uji Restart Persistensi | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa` ke biodata asli, jalankan 2 kali program secara berurutan untuk membuktikan stok & poin termuat dari CSV tanpa reset. | Input interaktif kasir | Header, Footer, Struk `.txt`, & CSV terupdate permanen |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan biodata asli mahasiswa pada Header Program, Nota `.txt`, dan Footer Program.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut & method baru wajib berakhiran `_<NPM>`: `satuan_<NPM>`, `cariByKode_<NPM>(...)`, `eksporSnapshotCsv_<NPM>(...)`.
- Nama file pengumpulan wajib: `Program_Kasir_3e10_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Wajib** mempertahankan seluruh konsep `abstract class` (`3d10`), `StrategiPromo` (`3d20`), dan `Diskonable`/`Cetakable` (`3d30`).
- **Dilarang** menaruh operasi `File` / `PrintWriter` CSV di dalam class `Barang` atau `Pelanggan`; seluruh I/O berkas wajib berada di kelas Repository.
- **Dilarang** memakai *custom exception* (`throws StokTidakCukupException`, materi `3f20`) dan tidak perlu driver JDBC eksternal (cukup CSV standar Java).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | Berkas `katalog_3e10.csv` (10 barang + kolom `satuan_<NPM>`) dan `pelanggan_3e10.csv` otomatis terbuat saat run pertama? | [ ] |
| 2 | Saat program dijalankan ulang (run ke-2), sisa stok barang & saldo poin Member langsung membaca kondisi terakhir dari CSV? | [ ] |
| 3 | `cariByKode_<NPM>()` dan `eksporSnapshotCsv_<NPM>()` berfungsi normal pada `CsvBarangRepository`? | [ ] |
| 4 | Biodata asli tercetak lengkap dan file dinamai `Program_Kasir_3e10_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Persistence* (Persistensi)** | Kemampuan data bertahan di media penyimpanan permanen (CSV/database) meskipun program ditutup atau komputer dimatikan. |
| 2 | ***Repository Pattern*** | Pola arsitektur PBO yang membungkus logika baca-tulis penyimpanan data di balik *interface* koleksi objek sehingga kode bisnis tetap bersih dari detail file/SQL. |
| 3 | ***Dependency Injection (DI)*** | Teknik menyuntikkan objek ketergantungan (mis. `BarangRepository`) melalui konstruktor `Kasir` daripada membuat objeknya secara kaku di dalam `Kasir`. |
| 4 | ***Polymorphic Hydration / Reconstitution*** | Proses mengubah baris teks mentah dari CSV/tabel database kembali menjadi objek subclass yang tepat (`BarangKonsumsi` vs `BarangRumahTangga`) saat dimuat ke memori. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3E10-01`** | Positive — Auto-Seed, Promo Hari Raya, & Persistensi CSV | Pastikan folder belum berisi `katalog_3e10.csv`. Pilih `Pak Andi` (`1.200 poin`), beli `2x BRG02` (`54.400`) + `[8]` `"brg09"` `1x` (`20.000`) + `[9]` `BRG15` (`4.500`), pilih Promo `[3]` (`PromoHariRaya`), redeem `1000` poin, bayar `70000`. | Total belanja `Rp 78.900`, `PromoHariRaya` `-Rp 10.000` (`68.900`), redeem `-Rp 1.000`, akhir `Rp 67.900`, kembalian `Rp 2.100`, poin `+679` (saldo `879 poin`); `katalog_3e10.csv` & `pelanggan_3e10.csv` langsung tersimpan. | [ ] |
| **`TC-3E10-02`** | Positive — `PromoBundling` & Multi-Sesi | Lanjut sesi 2 (`Mba Rina`), coba `4` (`BRG20`), beli `3x BRG15` (`13.500`) + `1x BRG02` (`27.200`), pilih Promo `[4]` (`PromoBundling`), bayar `40000`, tutup kasir `0`. | `BRG20` ditolak; total `Rp 40.700`, `PromoBundling` `-Rp 2.500`, akhir `Rp 38.200`, kembalian `Rp 1.800`, Mba Rina `382 poin`; omset `Rp 106.100`; stok CSV `BRG02=27`, `BRG15=66`, `BRG09=19`. | [ ] |
| **`TC-3E10-03`** | Persistence — Restart Program ke-2 | Jalankan program lagi tanpa menghapus CSV. Periksa tabel etalase & daftar pelanggan awal. | Stok tampil `BRG02=27`, `BRG15=66`, `BRG09=19` dan saldo `Pak Andi = 879 poin`, `Mba Rina = 382 poin`. | [ ] |
| **`TC-3E10-04`** | Unit — `cariByKode_<NPM>` & `eksporSnapshotCsv_<NPM>` | Panggil `repo.cariByKode_<NPM>("brg09")` dan `repo.eksporSnapshotCsv_<NPM>("snapshot_uji.csv")`. | Mengembalikan objek `BarangKonsumsi` `BRG09` dan menghasilkan berkas `snapshot_uji.csv`. | [ ] |
| **`TC-3E10-05`** | Negative & Integrity | Hapus CSV lalu coba input pelanggan invalid `99`, empty cart `0`, `BRG20` `RUSAK_BERAT`, overstock `99`, promo invalid `99`, bayar kurang. | Semua ditolak aman tanpa *crash*, biodata & struk `.txt` konsisten. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
==================================================================================
[REPOSITORY] Seed awal ditulis ke katalog_3e10.csv (4 produk) & pelanggan_3e10.csv (3 pelanggan).
...
Total Belanja         : Rp 78.900
Promo (Promo Hari Raya): -Rp 10.000
Redeem Poin (1000 pt) : -Rp 1.000
Total Diskon Faktur   : -Rp 11.000 [Promo Hari Raya + Redeem 1000 poin]
Total Tagihan Akhir   : Rp 67.900
Uang Dibayar          : Rp 70.000
Uang Kembalian        : Rp 2.100
Poin Transaksi Ini    : +679 poin
Status Pelanggan      : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 879 poin]
[PERSISTENCE] Katalog & saldo pelanggan berhasil disinkronkan ke disk (CSV).
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3e10` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3e10_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3e10_<NPM>.java`).
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push berkas `.java` ke repositori pribadi `PBO-2026-<NPM>` pada branch **`versi-3e10`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom:** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3e10` + **File (`File`)** nota **`struk_*.txt`** *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

```java
public class UjiRepository3e10 {
    public static void main(String[] args) {
        BarangRepository repo = new CsvBarangRepository("uji_katalog_3e10.csv");
        java.util.List<Barang> daftar = repo.muatSemua();
        System.out.println("Jumlah produk dimuat: " + daftar.size());
        System.out.println("Item #1: " + daftar.get(0).getNama() + " -> " + daftar.get(0).getJenisSubclass());
    }
}
```
