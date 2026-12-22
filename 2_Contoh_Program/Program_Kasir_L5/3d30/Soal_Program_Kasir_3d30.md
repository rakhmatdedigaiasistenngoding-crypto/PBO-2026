# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3d30 (Multiple Interfaces: `implements Diskonable, Cetakable`)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: *MULTIPLE INTERFACES* (`implements Diskonable, Cetakable`)!**  
> Pada [Soal_Program_Kasir_3d20.md](../3d20/Soal_Program_Kasir_3d20.md), Anda telah mengenal satu interface (`StrategiPromo`). Di Java (begitu juga C#, Kotlin, Dart, PHP, dan TypeScript), sebuah class **hanya boleh mewarisi 1 superclass (`extends`)**, tetapi **boleh mengimplementasikan BANYAK interface (`implements A, B, ...`) sekaligus**!  
> Pada **Versi 3d30**, kita memisahkan kemampuan entitas toko menjadi dua kontrak independen:  
> 1. **`interface Diskonable`**: Kontrak entitas yang memiliki besaran potongan dan harga akhir (`hitungNominalDiskon()`, `hitungHargaSetelahDiskon()`, `getLabelDiskon()`).  
> 2. **`interface Cetakable`**: Kontrak entitas yang mampu memformat ringkasan teks dirinya dan mencetaknya ke konsol (`formatTeksCetak()`, `cetakKeKonsol()`).  
> 3. Baik **`Barang`**, **`Transaksi`**, **`ItemBelanja`**, maupun **`Pelanggan`** mengimplementasikan kontrak interface yang relevan secara bersih (`Barang implements Diskonable, Cetakable`; `Transaksi implements Diskonable, Cetakable`), sehingga `Kasir` dapat mencetak berbagai jenis objek berbeda hanya melalui satu helper polimorfik **`cetakDokumenCetakable(Cetakable objek)`**!
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pilar Abstraksi & Polimorfisme, **Bagian 3 baris 163–258** untuk UML Class Diagram & visibilitas, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3d20.md](../3d20/Soal_Program_Kasir_3d20.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3d30` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3d30_<NPM>.java`) ke branch GitHub **`versi-3d30`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3d30](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3d20](../3d20/README.md).

---

## 1. Latar Belakang Cerita

Sistem kasir Warung Makmur Jaya kini memiliki beragam entitas: produk (`BarangKonsumsi`, `BarangRumahTangga`), pelanggan (`PelangganReguler`, `PelangganMember`), baris keranjang (`ItemBelanja`), serta faktur (`Transaksi`). Tim pengembang melihat dua pola kebutuhan yang muncul berulang kali di berbagai class yang sama sekali **tidak berada dalam satu pohon pewarisan (`extends`)**:

1. **Kebutuhan Pelaporan Seragam (*Printable Capability*)**:  
   `Barang`, `Pelanggan`, `ItemBelanja`, dan `Transaksi` masing-masing berasal dari pohon class yang terpisah, tetapi semuanya butuh kemampuan untuk "difoto sebagai teks ringkas dan dicetak ke layar / laporan".
2. **Kebutuhan Audit Diskon Seragam (*Discountable Capability*)**:  
   Baik suatu produk (`Barang`) maupun satu faktur utuh (`Transaksi`) sama-sama bisa memiliki potongan harga (*nominal diskon*, *harga bersih setelah diskon*, dan *label diskon*).

Karena Java tidak mengizinkan pewarisan ganda antar-class (`extends A, B`), solusi elegan dalam rekayasa PBO adalah mendefinisikan **Multiple Interfaces** (`Diskonable` dan `Cetakable`), lalu menggabungkannya dengan `StrategiPromo` dari `3d20`.

---

## 2. Analisis Kebutuhan Sistem

1. **Kontrak `interface Diskonable`**:
   - `int hitungNominalDiskon();`
   - `int hitungHargaSetelahDiskon();`
   - `String getLabelDiskon();`
2. **Kontrak `interface Cetakable`**:
   - `String formatTeksCetak();`
   - `void cetakKeKonsol();`
3. **Implementasi Multi-Interface di Entitas Inti**:
   - `abstract class Barang implements Diskonable, Cetakable`:
     * `hitungNominalDiskon()` $\rightarrow$ `Math.max(0, this.harga - hitungHargaJual())`
     * `hitungHargaSetelahDiskon()` $\rightarrow$ `hitungHargaJual()`
     * `getLabelDiskon()` $\rightarrow$ `getLabelStatusJual()`
     * `formatTeksCetak()` $\rightarrow$ format ringkas `[kode] nama | Harga Jual: Rp ... | Stok: ... | Status`
     * `cetakKeKonsol()` $\rightarrow$ memanggil `tampilkanDetail()`
   - `abstract class Pelanggan implements Cetakable`:
     * `formatTeksCetak()` $\rightarrow$ `getRingkasanStatus()`
     * `cetakKeKonsol()` $\rightarrow$ memanggil `tampilkanInfo()`
   - `class ItemBelanja implements Cetakable`:
     * `formatTeksCetak()` $\rightarrow$ ringkasan `nama x qty = Rp subtotal`
     * `cetakKeKonsol()` $\rightarrow$ mencetak `formatTeksCetak()`
   - `class Transaksi implements Diskonable, Cetakable`:
     * `hitungNominalDiskon()` $\rightarrow$ `this.potonganPromo + this.potonganPoin`
     * `hitungHargaSetelahDiskon()` $\rightarrow$ `hitungTotalAkhir()`
     * `getLabelDiskon()` $\rightarrow$ kombinasi nama promo & info redeem poin (atau `"NORMAL"` bila potongan 0)
     * `formatTeksCetak()` $\rightarrow$ ringkasan 1 baris transaksi `[noTransaksi] Pelanggan | Akhir: Rp ... | Diskon: Rp ...`
     * `cetakKeKonsol()` $\rightarrow$ memanggil `cetakStruk()`
4. **Polimorfisme Berbasis Interface pada `Kasir`**:
   - Helper `cetakDokumenCetakable(Cetakable objekCetak)` di `Kasir` digunakan saat inspeksi katalog (`cetakDokumenCetakable(b)`) dan dapat menerima `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi`.
   - Helper `hitungTotalPotensiDiskonEtalase()` menerima/mengiterasi entitas sebagai `Diskonable` untuk mengaudit jumlah unit penghematan pada etalase.
5. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `satuan_<NPM>` pada `abstract class Barang` dan memperluas etalase menjadi **10 barang acak** dari Master `BRG01–BRG20`.
   - Membuat interface ketiga bernama **`Auditable_<NPM>`** dengan method `String getRingkasanAudit_<NPM>();`, lalu mengimplementasikannya pada `Barang` dan `Transaksi` (sehingga `Transaksi implements Diskonable, Cetakable, Auditable_<NPM>` — **3 interface sekaligus!**).
   - Membuat method di `Kasir` bernama **`cetakLaporanInterface_<NPM>(List<Auditable_<NPM>> daftar)`** dan memanggilnya di dalam `tampilkanRekapitulasiShift()`.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a – 3c**: Core OOP, Pewarisan, & Polimorfisme Lengkap.
4. 🎯 **Versi 3d (Abstraksi Murni)**:
   - `3d10`: `abstract class Barang` & `abstract class Pelanggan`.
   - `3d20`: Interface `StrategiPromo`.
   - 🎯 **Versi 3d30 (Fokus Modul Ini)**: **Multiple Interfaces (`implements Diskonable, Cetakable`)**.
5. **Versi 3e (Persistence DAO)** (`3e10`, `3e20`), **Versi 3f (Exception Handling)** (`3f10`, `3f20`), & **Versi 4a (Antarmuka Grafis / GUI berbasis MVC)**.

---

## 4. Fokus Pengembangan Versi 3d30 & Diagram UML

### A. Kenapa Butuh *Multiple Interfaces*? (Analogi Sehari-hari) & Bedanya dengan `3d20`

Di Java, satu class hanya boleh punya **1 induk (`extends`)**, tetapi boleh punya **banyak kemampuan (`implements`)**. Biar langsung kebayang:

- ***Multiple Interfaces* = Satu Mahasiswa Punya SIM A, SIM C, dan Kartu Perpus Sekaligus:** Kamu tetap hanya berasal dari satu keluarga biologis (`extends`), tetapi kamu bebas memiliki berbagai sertifikat atau kemampuan berbeda secara bersamaan (`implements Diskonable, Cetakable`).
- ***Capability Interface* (akhiran `-able`):** Penamaan `Diskonable` ("bisa didiskon") dan `Cetakable` ("bisa dicetak") adalah kebiasaan industri agar programmer langsung paham kemampuan apa yang dimiliki sebuah objek hanya dari namanya.
- ***Interface Segregation Principle* (ISP):** Jangan gabungkan semua kontrak ke dalam satu interface raksasa! Bayangkan kalau formulir SIM A digabung dengan kartu perpustakaan—mahasiswa yang cuma mau pinjam buku jadi terpaksa ikut ujian menyetir. Karena itu `Pelanggan` cukup `implements Cetakable` (tidak dipaksa punya `Diskonable`), sedangkan `Barang` dan `Transaksi` mengimplementasikan keduanya (`Diskonable, Cetakable`).
- **Rujukan Teori Lengkap:** Baca kembali Pilar Abstraksi & Polimorfisme di [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)** serta cara membaca diagram kelas UML di **Bagian 3 (baris 163–258)**.

**Bedanya dengan Versi Sebelumnya (`3d20` → `3d30`):**

| Aspek | Versi `3d20` (Single Interface) | Versi `3d30` (Multiple Interfaces) |
| :--- | :--- | :--- |
| **Jumlah kontrak interface per class** | Hanya 1 interface (`StrategiPromo`) untuk keluarga promo. | Satu class bisa menandatangani 2+ interface sekaligus (`Barang` & `Transaksi` → `Diskonable, Cetakable`). |
| **Kerja sama lintas hierarki** | `Barang`, `Pelanggan`, `ItemBelanja`, dan `Transaksi` belum punya kontrak cetak bersama. | Keempatnya sama-sama `Cetakable`, sehingga `Kasir` cukup punya 1 method `cetakDokumenCetakable(Cetakable)`. |
| **Audit diskon terpadu** | Diskon produk dan diskon transaksi dihitung terpisah. | Keduanya memenuhi kontrak `Diskonable` sehingga mudah diaudit secara seragam. |

### B. Diagram Alir Polimorfisme Multi-Interface (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI: Buka Shift Kasir Versi 3d30"]) --> Prep{{"Inisialisasi Katalog Barang (Diskonable & Cetakable) + Pelanggan (Cetakable)"}}
    Prep --> MenuKasir[/"Cetak Etalase via cetakDokumenCetakable(Cetakable) & Pilih Pelanggan"/]
    MenuKasir --> CekKeluar{"Pilih 0 Keluar Shift?"}
    CekKeluar -- Ya --> Rekap[/"Cetak Rekap Shift & Audit Diskonable/Cetakable"/]
    Rekap --> Selesai(["SELESAI: Tutup Kasir"])
    CekKeluar -- Tidak --> Belanja["Buat Transaksi (Diskonable & Cetakable) & Tambah ItemBelanja (Cetakable)"]
    Belanja --> PilihPromo[/"Terapkan StrategiPromo & Opsional Redeem Poin"/]
    PilihPromo --> EvaluasiDiskon["Hitung Diskonable: nominal = potonganPromo + potonganPoin"]
    EvaluasiDiskon --> Bayar[/"Pelunasan Tunai, Cetak Struk (cetakKeKonsol), & Ekspor Nota .txt"/]
    Bayar --> MenuKasir
```

### C. Diagram Kelas (*Class Diagram* Versi 3d30)

```mermaid
classDiagram
    class Diskonable {
        <<interface>>
        + hitungNominalDiskon() int
        + hitungHargaSetelahDiskon() int
        + getLabelDiskon() String
    }
    class Cetakable {
        <<interface>>
        + formatTeksCetak() String
        + cetakKeKonsol() void
    }
    class Auditable_NPM {
        <<interface>>
        + getRingkasanAudit_NPM() String
    }
    class Barang {
        <<abstract>>
    }
    class Pelanggan {
        <<abstract>>
    }
    class ItemBelanja
    class Transaksi
    Diskonable <|.. Barang : implements
    Cetakable <|.. Barang : implements
    Auditable_NPM <|.. Barang : implements
    Cetakable <|.. Pelanggan : implements
    Cetakable <|.. ItemBelanja : implements
    Diskonable <|.. Transaksi : implements
    Cetakable <|.. Transaksi : implements
    Auditable_NPM <|.. Transaksi : implements
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3d30

Keempat produk berikut dipilih acak non-sekuensial (2 nomor ganjil & 2 nomor genap dari Master `BRG01–BRG20`, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass | Harga Normal | Info Khusus | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG07` | Teh Celup Melati Kotak 25s | Minuman | `BarangKonsumsi` | Rp 7.500 | `08-12-2026` (7 hari) | `Rp 6.000` (**DISKON 20%**) |
| 2 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | Perlengkapan Rumah | `BarangRumahTangga` | Rp 19.500 | `BAIK` | `Rp 19.500` (`LAYAK`) |
| 3 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | Sembako | `BarangKonsumsi` | Rp 28.000 | `15-08-2027` | `Rp 28.000` (`LAYAK`) |
| 4 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | Perlengkapan Mandi | `BarangRumahTangga` | Rp 24.000 | `RUSAK_BERAT` | `Rp 24.000` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3d30** (`Program_Kasir_3d30.java`) sebagai titik awal. Amati bagaimana satu class dapat menandatangani dua kontrak interface sekaligus (`implements Diskonable, Cetakable`), lalu tambahkan interface ketiga Anda sendiri sesuai matriks tugas di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **`interface Diskonable` & `interface Cetakable`** | **DISEDIAKAN DOSEN** | Kontrak terpisah untuk kemampuan diskon dan pencetakan lintas hierarki class. | Memahami perbedaan pewarisan tunggal (`extends`) vs kemampuan ganda (`implements A, B`). |
| 2 | **Multi-Interface di `Barang` & `Transaksi`** | **DISEDIAKAN DOSEN** | Keduanya mengimplementasikan `Diskonable, Cetakable`; sementara `Pelanggan` & `ItemBelanja` mengimplementasikan `Cetakable`. | Membuktikan kelas dari hierarki berbeda dapat dikelompokkan dalam tipe interface yang sama. |
| 3 | **Helper Polimorfik di `Kasir` + `StrategiPromo`** | **DISEDIAKAN DOSEN** | `cetakDokumenCetakable(Cetakable)` serta seluruh 4 `StrategiPromo` dari `3d20`. | Melihat interface dipakai sebagai parameter method yang fleksibel. |
| 4 | **4 Produk Baseline Lintas Subclass** | **DISEDIAKAN DOSEN** | `BRG07` (diskon 20%), `BRG18` (`BAIK`), `BRG05` (`LAYAK`), dan `BRG16` (`RUSAK_BERAT`). | Menguji `Diskonable` pada produk maupun transaksi bundling. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3D30-01`** | Atribut `satuan_<NPM>` & Ekspansi 10 Barang | Atribut `protected` (`String`) & Katalog | Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (buat konstruktor berparameter `satuan_<NPM>` + pertahankan overload tanpa `satuan_<NPM>` ber-default `"unit"` via `this(...)`), tampilkan di etalase, serta perluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`. | `satuan_<NPM>: String` | `getSatuan_<NPM>(): String` + 10 item etalase |
| **`TGS-3D30-02`** | Interface `Auditable_<NPM>` & Multi-Interface ke-3 | `interface` + `implements` | Deklarasikan `interface Auditable_<NPM>` dengan method `String getRingkasanAudit_<NPM>();`. Implementasikan pada `Barang` dan `Transaksi` (menjadi `implements Diskonable, Cetakable, Auditable_<NPM>`). | *(tanpa parameter)* | String ringkasan audit entitas |
| **`TGS-3D30-03`** | Helper Polimorfik `cetakLaporanInterface_<NPM>()` di `Kasir` | Method `Kasir` (`void`) | Buat method `cetakLaporanInterface_<NPM>(List<Auditable_<NPM>> daftar)` yang mengiterasi daftar dan mencetak `item.getRingkasanAudit_<NPM>()`, lalu panggil di `tampilkanRekapitulasiShift()` dengan mengisi daftar dari `etalase` dan `riwayatTransaksi`. | `daftar: List<Auditable_<NPM>>` | Laporan audit multi-interface tercetak di akhir shift |
| **`TGS-3D30-04`** | Watermarking Biodata & Verifikasi | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` ke biodata asli di Header/Footer/Nota serta uji seluruh kontrak interface. | Input interaktif kasir | Header, Footer, & Struk resmi `.txt` |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada class `Transaksi` dan `Kasir` dengan biodata asli mahasiswa.
- Wajib tampil pada **Header Program**, **Nota `.txt`**, dan **Footer Program**.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut satuan wajib bernama `satuan_<NPM>`.
- Interface & method tambahan wajib memakai akhiran `_<NPM>`: `Auditable_<NPM>`, `getRingkasanAudit_<NPM>()`, `cetakLaporanInterface_<NPM>()`.
- Nama file pengumpulan wajib: `Program_Kasir_3d30_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Wajib** mempertahankan `abstract class Barang`, `abstract class Pelanggan`, `StrategiPromo`, `Diskonable`, dan `Cetakable`.
- `Transaksi` wajib mengimplementasikan **3 interface sekaligus** (`Diskonable, Cetakable, Auditable_<NPM>`).
- **Dilarang** memakai DAO CSV/SQLite (`3e`) atau *custom exception* (`3f20`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | `Barang implements Diskonable, Cetakable` dan `Transaksi implements Diskonable, Cetakable, Auditable_<NPM>`? | [ ] |
| 2 | `cetakLaporanInterface_<NPM>(...)` menerima `List<Auditable_<NPM>>` tanpa memaksa tipe konkret? | [ ] |
| 3 | Atribut `satuan_<NPM>` tampil dan katalog berisi **10 barang** acak dari `BRG01–BRG20`? | [ ] |
| 4 | Diskon barang (`Diskonable`), `PromoBundling`, redeem poin, & `RUSAK_BERAT` berfungsi normal? | [ ] |
| 5 | Biodata asli tercetak lengkap dan file dinamai `Program_Kasir_3d30_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Multiple Interfaces*** | Kemampuan satu class mengimplementasikan lebih dari satu interface sekaligus (`implements A, B, C`) untuk menggabungkan banyak peran tanpa pewarisan ganda (*multiple inheritance*). |
| 2 | ***Interface Segregation Principle (ISP)*** | Prinsip SOLID agar kontrak dipecah menjadi interface kecil dan fokus (`Diskonable` terpisah dari `Cetakable`) sehingga class tidak dipaksa mengimplementasikan method yang tidak relevan. |
| 3 | ***Capability Interface*** | Interface yang menandai kemampuan atau sifat tertentu suatu objek (biasa berakhiran *-able*, seperti `Diskonable`, `Cetakable`, `Comparable`, `Serializable`). |
| 4 | ***Polymorphic Helper Method*** | Method yang menerima parameter bertipe interface (mis. `cetakDokumenCetakable(Cetakable obj)`), sehingga dapat memproses objek dari beragam class yang sama sekali tidak sekeluarga. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3D30-01`** | Positive — Multi-Interface & `PromoBundling` | Pilih `Pak Andi` (`Member 1.200 poin`), beli `3x BRG07` (`18.000`, hemat produk `4.500`), `1x BRG05` (`28.000`), mode `[8]` `"brg18"` `2x` (`39.000`), pilih Promo `[4]` (`PromoBundling`), redeem `1000` poin, bayar `90000`. | Total belanja `Rp 85.000`, `PromoBundling` `-Rp 2.500` (`82.500`), redeem `-Rp 1.000`, total akhir `Rp 81.500`, kembalian `Rp 8.500`, poin `+815` (saldo `1.015 poin`). | [ ] |
| **`TC-3D30-02`** | Positive — `PromoNormal` & Penolakan `RUSAK_BERAT` | Pilih `Ibu Sari` (`Reguler`), coba `4` (`BRG16`), lalu beli `1x BRG18` (`19.500`) + `[9]` `BRG07` (`6.000`), Promo `[1]`, bayar `30000`. | `BRG16` ditolak; total `Rp 25.500`, kembalian `Rp 4.500`; total omset shift `Rp 107.000`. | [ ] |
| **`TC-3D30-03`** | Unit — Kontrak `Diskonable` pada `Barang` & `Transaksi` | Uji `b.hitungNominalDiskon()` (`BRG07` = `1.500`) dan `trx.hitungNominalDiskon()` (`potonganPromo + potonganPoin` = `3.500`). | `trx.hitungTotalTagihan() - trx.hitungNominalDiskon() == trx.hitungHargaSetelahDiskon()`. | [ ] |
| **`TC-3D30-04`** | Unit — `Auditable_<NPM>` & `cetakLaporanInterface_<NPM>()` | Tutup kasir setelah transaksi dengan daftar `List<Auditable_<NPM>>` berisi barang & transaksi. | Laporan audit multi-interface tercetak seragam untuk semua objek auditable. | [ ] |
| **`TC-3D30-05`** | Integrity — Watermarking & Nota | Jalankan program hingga tutup kasir (`0`). | Header, Footer, dan nota `struk_TRX261201-*.txt` memuat biodata mahasiswa secara konsisten. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
----------------------------------------------------------------------------------
Total Belanja         : Rp 85.000
Promo (Promo Bundling): -Rp 2.500
Redeem Poin (1000 pt) : -Rp 1.000
Total Tagihan Akhir   : Rp 81.500
Uang Dibayar          : Rp 90.000
Uang Kembalian        : Rp 8.500
Poin Transaksi Ini    : +815 poin
Status Pelanggan      : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 1.015 poin]
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3d30` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3d30_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3d30_<NPM>.java`).
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke repositori pribadi `PBO-2026-<NPM>` pada branch **`versi-3d30`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom:** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3d30` + **File (`File`)** nota **`struk_*.txt`** *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

```java
public class UjiMultiInterface3d30 {
    public static void main(String[] args) {
        Barang teh = new BarangKonsumsi("BRG07", "Teh Celup Melati", "Minuman", 7500, 50, "08-12-2026");
        Diskonable d = teh;
        Cetakable c = teh;
        System.out.println("Label Diskonable : " + d.getLabelDiskon() + " | Potongan: Rp " + d.hitungNominalDiskon());
        System.out.println("Teks Cetakable   : " + c.formatTeksCetak());
    }
}
```
