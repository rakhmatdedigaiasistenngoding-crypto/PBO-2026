# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3e20 (Persistence: *Data Access Object / DAO* Riwayat Transaksi Lengkap)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: *TRANSAKSIDAO* UNTUK AUDIT RIWAYAT PENJUALAN PERMANEN!**  
> Pada [Soal_Program_Kasir_3e10.md](../3e10/Soal_Program_Kasir_3e10.md), Anda sudah membuat stok produk dan saldo poin Member bertahan di disk lewat `BarangRepository` & `PelangganRepository`. Namun masih ada satu data penting yang hilang begitu kasir ditutup: **catatan histori transaksi dan rincian item setiap nota untuk pembukuan pemilik toko!**  
> Pada **Versi 3e20**, kita melengkapi arsitektur persistensi dengan **`interface TransaksiDao`**:  
> 1. **`CsvTransaksiDao implements TransaksiDao`**: Menyimpan catatan *header* transaksi ke `riwayat_transaksi_3e20.csv` serta seluruh baris rincian barangnya ke `detail_item_3e20.csv` (*Header–Detail Persistence*).  
> 2. **Penomoran Nota Berkelanjutan Lintas Sesi/Restart:** Nomor nota otomatis membaca jumlah histori terakhir pada CSV sehingga tidak bentrok menimpa `TRX261201-001` saat aplikasi dibuka ulang.  
> 3. **Bonus Referensi SQLite (`sqlite3`) pada Python (`Program_Kasir_3e20.py`):** Mendemonstrasikan `SqliteTransaksiDao` dengan relasi tabel `transaksi` dan `detail_transaksi` lengkap dengan *Foreign Key*.
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Abstraksi & Polimorfisme, **Bagian 3 baris 163–258** untuk UML Class Diagram, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3e10.md](../3e10/Soal_Program_Kasir_3e10.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3e20` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3e20_<NPM>.java`) berbasis CSV ke branch GitHub **`versi-3e20`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python` [+ contoh `sqlite3`], `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3e20](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3e10](../3e10/README.md).

---

## 1. Latar Belakang Cerita

Setelah sistem `3e10` berjalan seminggu, pemilik Warung Makmur Jaya senang karena sisa stok dan saldo poin pelanggan sudah tersimpan aman. Namun saat melakukan tutup buku bulanan, pemilik toko bertanya: *"Kapan Pak Andi menukar poinnya? Dan di transaksi `TRX261201-001`, barang apa saja yang dibeli serta promo apa yang dipakai?"*

Meskipun nota `.txt` untuk pembeli dicetak per transaksi, sistem kasir belum memiliki **basis data riwayat transaksi terstruktur** yang mudah diolah oleh program untuk laporan omset kumulatif maupun penelusuran riwayat per pelanggan. Oleh karena itu, pada **Versi 3e20**, kita membangun **`TransaksiDao`** yang menyimpan relasi *Master-Detail* (`Header Transaksi` $\rightarrow$ `Banyak Detail ItemBelanja`) secara terpisah dan terstruktur!

---

## 2. Analisis Kebutuhan Sistem

1. **Kontrak `interface TransaksiDao`**:
   - `void simpanTransaksi(Transaksi trx);` — menyimpan 1 baris *header* transaksi + seluruh baris *detail item* keranjangnya secara persisten.
   - `int hitungJumlahTransaksiTersimpan();` — membaca jumlah faktur yang sudah ada agar generator nomor nota `TRX261201-XXX` berlanjut aman tanpa duplikasi meski program ditutup-buka.
   - `List<String> muatRingkasanRiwayat();` — mengembalikan daftar ringkasan teks seluruh transaksi tersimpan untuk ditampilkan saat rekapitulasi tutup kasir.
2. **Implementasi `CsvTransaksiDao implements TransaksiDao`**:
   - Berkas *header*: `riwayat_transaksi_3e20.csv` (`no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat`).
   - Berkas *detail*: `detail_item_3e20.csv` (`no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal`).
   - Mode tulis *append* (menambah di baris akhir tanpa menghapus riwayat transaksi sebelumnya).
3. **Kolaborasi `BarangRepository` + `PelangganRepository` + `TransaksiDao` di `Kasir`**:
   - Setiap transaksi lunas otomatis memicu 3 penyimpanan terpadu: update stok di `katalog_3e20.csv`, update poin di `pelanggan_3e20.csv`, serta simpan catatan lengkap di `riwayat_transaksi_3e20.csv` & `detail_item_3e20.csv`.
   - Bonus `SqliteTransaksiDao` tersedia di Python (`Program_Kasir_3e20.py`) menggunakan tabel `transaksi` dan `detail_transaksi`.
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `satuan_<NPM>` pada `abstract class Barang`, ikut menyimpannya ke `katalog_3e20.csv` serta `detail_item_3e20.csv`, dan memperluas *seed* etalase menjadi **10 barang acak** dari Master `BRG01–BRG20`.
   - Menambahkan method **`List<String> cariTransaksiByPelanggan_<NPM>(String idPelanggan)`** pada `interface TransaksiDao` & implementasinya di `CsvTransaksiDao` untuk menyaring histori transaksi milik pelanggan tertentu (mis. `"PLG-02"`).
   - Menambahkan fitur pada `Kasir.tampilkanRekapitulasiShift()` untuk menampilkan ringkasan histori transaksi historis dari `TransaksiDao` beserta uji filter `cariTransaksiByPelanggan_<NPM>(...)`.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a – 3d**: Core OOP, Pewarisan, Polimorfisme Lengkap, & Abstraksi Murni.
4. 🎯 **Versi 3e (Persistence — DAO & Repository Polimorfis)**:
   - `3e10`: `BarangRepository` & `PelangganRepository` (CSV + contoh `sqlite3` Python).
   - 🎯 **Versi 3e20 (Fokus Modul Ini)**: **`TransaksiDao` (Persistensi Riwayat Transaksi *Header–Detail* + Contoh `sqlite3` Python)**.
5. **Versi 3f (Robust Exception Handling)** (`3f10`, `3f20`) & **Versi 4a (Antarmuka Grafis / GUI berbasis MVC)**.

---

## 4. Fokus Pengembangan Versi 3e20 & Diagram UML

### A. Kenapa Butuh `TransaksiDao` (*Header–Detail*)? (Analogi Sehari-hari) & Bedanya dengan `3e10`

Istilah *DAO (Data Access Object)* dan struktur *Header–Detail* sangat mirip dengan aplikasi transaksi yang kamu pakai setiap hari:

- **`TransaksiDao` = Riwayat Pesanan & Mutasi Rekening di Aplikasi E-Commerce / M-Banking:** Menyimpan data toko dan saldo poin (`3e10`) saja baru seperti menyimpan daftar barang di gudang dan saldo dompet. Kamu tetap butuh tab **"Riwayat Transaksi"** agar bisa mengecek bukti kapan beli apa, berapa totalnya, dan promo apa yang dipakai.
- **Struktur *Header–Detail* (`riwayat_transaksi` + `detail_item`):** Kalau dalam 1 kali belanja kamu beli 5 barang berbeda, masa nama pelanggan dan nomor nota harus diulang 5 kali di setiap baris tabel utama? Lebih rapi bila dipisah dua berkas yang terhubung lewat `no_transaksi`:
  1. `riwayat_transaksi_3e20.csv` (*Header*): menyimpan ringkasan 1 baris per nota (nomor nota, pembeli, promo, total akhir).
  2. `detail_item_3e20.csv` (*Detail*): menyimpan rincian tiap barang yang dibeli pada `no_transaksi` tersebut.
- **Repository vs DAO:** Secara praktis di aplikasi modern, keduanya sama-sama memisahkan kode disk/database dari logika PBO; *Repository* berfokus mengelola kumpulan entitas domain utuh (`Barang`, `Pelanggan`), sedangkan *DAO* memetakan operasi simpan & kueri catatan transaksi/tabel (`simpanTransaksi`, `cariTransaksiByPelanggan`).
- **Rujukan Teori Lengkap:** Lihat kembali [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)** dan **Bagian 3 (baris 163–258)**.

**Bedanya dengan Versi Sebelumnya (`3e10` → `3e20`):**

| Aspek | Versi `3e10` (*Repository* Master) | Versi `3e20` (`TransaksiDao` *Header–Detail*) |
| :--- | :--- | :--- |
| **Yang disimpan ke CSV** | Katalog barang (`katalog`) & data pelanggan (`pelanggan`). | Ditambah riwayat faktur (`riwayat_transaksi`) & rincian item (`detail_item`). |
| **Nomor nota saat program direstart** | Selalu mulai lagi dari `TRX261201-001`. | Membaca `hitungJumlahTransaksiTersimpan()` sehingga nomor nota otomatis berlanjut (`003`, `004`, ...). |
| **Kemampuan audit & kueri riwayat** | Hanya melihat omset shift yang sedang aktif di RAM. | Bisa memuat ulang seluruh histori transaksi tersimpan kapan saja dari disk. |

### B. Diagram Alir Persistensi *Header–Detail* di `TransaksiDao` (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI Checkout Lunas di Kasir 3e20"]) --> SyncMaster["Update Stok ke katalog_3e20.csv & Poin ke pelanggan_3e20.csv"]
    SyncMaster --> CallDao["Panggil transaksiDao.simpanTransaksi(trx)"]
    CallDao --> WriteHdr["Append 1 Baris Header ke riwayat_transaksi_3e20.csv"]
    WriteHdr --> LoopItem{"Masih ada ItemBelanja di trx?"}
    LoopItem -- Ya --> WriteDet["Append 1 Baris Detail ke detail_item_3e20.csv"]
    WriteDet --> LoopItem
    LoopItem -- Tidak --> Tanya{"Lanjut transaksi berikutnya?"}
    Tanya -- Ya --> NextNum["Ambil noUrut berikutnya dari hitungJumlahTransaksiTersimpan() + 1"]
    NextNum --> Start
    Tanya -- Tidak --> Rekap[/"Panggil muatRingkasanRiwayat() di Rekap Shift"/]
    Rekap --> Selesai(["SELESAI: Riwayat & Detail Transaksi Aman"])
```

### C. Diagram Kelas (*Class Diagram* Versi 3e20 — Fokus DAO Transaksi)

```mermaid
classDiagram
    class TransaksiDao {
        <<interface>>
        + simpanTransaksi(trx: Transaksi) void
        + hitungJumlahTransaksiTersimpan() int
        + muatRingkasanRiwayat() List~String~
        + cariTransaksiByPelanggan_NPM(idPelanggan: String) List~String~
    }
    class CsvTransaksiDao {
        - pathHeaderCsv : String
        - pathDetailCsv : String
        + simpanTransaksi(trx: Transaksi) void
        + hitungJumlahTransaksiTersimpan() int
        + muatRingkasanRiwayat() List~String~
        + cariTransaksiByPelanggan_NPM(idPelanggan: String) List~String~
    }
    class Kasir {
        - barangRepo : BarangRepository
        - pelangganRepo : PelangganRepository
        - transaksiDao : TransaksiDao
    }
    TransaksiDao <|.. CsvTransaksiDao : implements
    Kasir --> TransaksiDao : persists via
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3e20

Keempat produk berikut dipilih acak non-sekuensial (2 nomor ganjil & 2 nomor genap dari Master `BRG01–BRG20`, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG08` | Susu Kental Manis Putih 370 g | Minuman | `BarangKonsumsi` | Rp 12.500 | `08-12-2026` (7 hari) | `Rp 10.000` (**DISKON 20%**) |
| 2 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah | `BarangRumahTangga` | Rp 14.000 | `RUSAK_RINGAN` | `Rp 11.900` (**DISKON 15%**) |
| 3 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | `BarangKonsumsi` | Rp 68.000 | `20-11-2027` | `Rp 68.000` (`LAYAK`) |
| 4 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | Bumbu Dapur | `BarangKonsumsi` | Rp 15.000 | `01-11-2026` (lewat) | `Rp 15.000` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3e20** (`Program_Kasir_3e20.java`) sebagai titik awal. Amati kolaborasi 3 objek persistensi (`BarangRepository`, `PelangganRepository`, dan `TransaksiDao`) di `Kasir`, lalu lengkapi bagian yang sengaja dihilangkan sesuai matriks tugas di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **`interface TransaksiDao` & `CsvTransaksiDao`** | **DISEDIAKAN DOSEN** | Kontrak + implementasi append ke `riwayat_transaksi_3e20.csv` (header) & `detail_item_3e20.csv` (detail) beserta penomoran lanjutan lintas restart. | Memahami arsitektur DAO untuk data relasional *Header–Detail*. |
| 2 | **Repository Master dari `3e10` (`katalog_3e20.csv` & `pelanggan_3e20.csv`)** | **DISEDIAKAN DOSEN** | Tetap mempertahankan sinkronisasi stok & poin Member persisten setiap transaksi selesai. | Menggabungkan pengelolaan data master dan data transaksi dalam satu sistem utuh. |
| 3 | **Integrasi `Kasir` + Bonus `SqliteTransaksiDao` (Python)** | **DISEDIAKAN DOSEN** | `Kasir` menyimpan histori lengkap ke DAO setiap transaksi lunas; contoh Python menunjukkan skema 2 tabel `sqlite3` dengan Foreign Key. | Memahami keseragaman lapisan DAO terlepas dari media penyimpanannya (CSV vs SQLite). |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3E20-01`** | Atribut `satuan_<NPM>` + Simpan di Katalog & Detail CSV + 10 Barang | Atribut `protected` & Skema CSV | Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (beserta overload konstruktor `"unit"`), simpan di `katalog_3e20.csv` maupun `detail_item_3e20.csv`, dan perluas *seed* menjadi **10 barang acak** dari `BRG01–BRG20`. | `satuan_<NPM>: String` | `getSatuan_<NPM>()` + 10 barang & kolom satuan di detail CSV |
| **`TGS-3E20-02`** | Method `cariTransaksiByPelanggan_<NPM>(String idPelanggan)` | Method `TransaksiDao` & `CsvTransaksiDao` | Deklarasikan pada `interface TransaksiDao`, lalu baca `riwayat_transaksi_3e20.csv` dan kumpulkan seluruh ringkasan faktur yang kolom `id_pelanggan`-nya cocok (*case-insensitive*). | `idPelanggan: String` | `List<String>` daftar transaksi milik pelanggan tersebut |
| **`TGS-3E20-03`** | Laporan Histori Pelanggan di `tampilkanRekapitulasiShift()` | Integrasi `Kasir` (`void`) | Panggil `transaksiDao.muatRingkasanRiwayat()` dan demonstrasikan filter `cariTransaksiByPelanggan_<NPM>("PLG-02")` pada bagian rekapitulasi tutup shift `Kasir`. | *(tanpa parameter)* | Ringkasan histori seluruh shift & filter khusus `PLG-02` tercetak rapi |
| **`TGS-3E20-04`** | Watermarking Biodata & Uji Lintas Restart | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa` ke biodata asli, jalankan 2 sesi eksekusi berurutan agar nomor nota berlanjut (`001`, `002`, lalu `003`). | Input interaktif kasir | Header, Footer, Struk `.txt`, & 2 berkas CSV riwayat terappend |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan biodata asli pada Header Program, Nota `.txt`, dan Footer Program.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Simbol wajib berakhiran `_<NPM>`: `satuan_<NPM>`, `cariTransaksiByPelanggan_<NPM>(...)`.
- Nama file pengumpulan wajib: `Program_Kasir_3e20_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Wajib** mempertahankan `abstract class` (`3d10`), `StrategiPromo` (`3d20`), `Diskonable`/`Cetakable` (`3d30`), serta `BarangRepository`/`PelangganRepository` (`3e10`).
- **Dilarang** memakai *custom exception* (`throws StokTidakCukupException`, materi `3f20`) maupun mengimpor driver JDBC eksternal.
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | `riwayat_transaksi_3e20.csv` & `detail_item_3e20.csv` ter-append lengkap tiap transaksi lunas? | [ ] |
| 2 | Ketika program ditutup dan dijalankan ulang, nomor nota berlanjut (tidak mengulang dari `001`)? | [ ] |
| 3 | `cariTransaksiByPelanggan_<NPM>("PLG-02")` dan histori keseluruhan tampil di `tampilkanRekapitulasiShift()`? | [ ] |
| 4 | Atribut `satuan_<NPM>` ikut tersimpan, etalase berjumlah **10 barang**, dan biodata asli tercetak? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Data Access Object (DAO)*** | Objek khusus yang membungkus seluruh operasi CRUD (buat, baca, ubah, cari) terhadap catatan data persisten (CSV atau tabel database). |
| 2 | ***Header–Detail Persistence*** | Pola pemisahan penyimpanan antara data induk faktur (*header*, 1 baris per nota) dan rincian item belanja (*detail*, N baris per nota) yang diikat oleh `no_transaksi`. |
| 3 | ***Append Mode*** | Mode penulisan berkas yang menambahkan baris baru di bagian paling akhir tanpa menghapus catatan transaksi lama yang sudah tersimpan. |
| 4 | ***Referential Continuity*** | Konsistensi keterkaitan antar-berkas (misalnya `id_pelanggan` dan `no_transaksi` pada riwayat tetap cocok dengan data di `pelanggan` & `detail_item`). |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3E20-01`** | Positive — `PromoJumatBerkah` & DAO Header–Detail | Pastikan folder bersih dari CSV lama. Pilih `Pak Andi` (`1.200 poin`), beli `1x BRG01` (`68.000`) + `2x BRG08` (`20.000`), pilih Promo `[2]` (`PromoJumatBerkah`), redeem `1000` poin, bayar `80000`. | Total belanja `Rp 88.000`, `PromoJumatBerkah` 10% (`Sembako` & `Minuman`) `-Rp 8.800` (`79.200`), redeem `-Rp 1.000`, akhir `Rp 78.200`, kembalian `Rp 1.800`, saldo Pak Andi `982 poin`; `riwayat_transaksi_3e20.csv` & `detail_item_3e20.csv` mencatat `TRX261201-001` (`2` baris detail). | [ ] |
| **`TC-3E20-02`** | Positive — Penolakan Expired & Sesi ke-2 | Lanjut sesi 2 (`Ibu Sari`), coba `4` (`BRG14`), beli `1x BRG19` (`11.900`) + `[9]` `BRG08` (`10.000`), Promo `[1]`, bayar `25000`, tutup `0`. | `BRG14` ditolak; total `Rp 21.900`, kembalian `Rp 3.100`; omset `Rp 100.100`; stok CSV `BRG08=42`, `BRG19=44`, `BRG01=24`. | [ ] |
| **`TC-3E20-03`** | Persistence — Kontinuitas Nomor Nota | Jalankan ulang program tanpa menghapus `riwayat_transaksi_3e20.csv`, lakukan 1 transaksi baru. | Nomor nota otomatis bernomor `TRX261201-003` (tidak menimpa `001`), dan histori 3 transaksi tampil di rekap shift. | [ ] |
| **`TC-3E20-04`** | Unit — `cariTransaksiByPelanggan_<NPM>` | Panggil `transaksiDao.cariTransaksiByPelanggan_<NPM>("PLG-02")` setelah `TC-3E20-01`. | Mengembalikan daftar transaksi milik `Pak Andi` (`TRX261201-001`, akhir `Rp 78.200`). | [ ] |
| **`TC-3E20-05`** | Negative & Boundary | Hapus CSV lalu coba pelanggan invalid `99`, `Mba Rina`, empty cart `0`, `BRG14` expired, `BRG99`, overstock `99`, beli `3x BRG19` (`35.700`), promo invalid `99`, pilih `4` (`PromoBundling` `-2.500`), bayar kurang. | Semua branch invalid ditolak bersih; Mba Rina akhir `Rp 33.200`, saldo `332 poin`, exit code `0`. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
----------------------------------------------------------------------------------
Total Belanja         : Rp 88.000
Promo (Promo Jumat Berkah): -Rp 8.800
Redeem Poin (1000 pt) : -Rp 1.000
Total Diskon Faktur   : -Rp 9.800 [Promo Jumat Berkah + Redeem 1000 poin]
Total Tagihan Akhir   : Rp 78.200
Uang Dibayar          : Rp 80.000
Uang Kembalian        : Rp 1.800
Poin Transaksi Ini    : +782 poin
Status Pelanggan      : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 982 poin]
[DAO] Transaksi TRX261201-001 (2 baris detail) disimpan ke riwayat_transaksi_3e20.csv & detail_item_3e20.csv.
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3e20` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3e20_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3e20_<NPM>.java`).
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push berkas `.java` ke repositori pribadi `PBO-2026-<NPM>` pada branch **`versi-3e20`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom:** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3e20` + **File (`File`)** nota **`struk_*.txt`** *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

```java
public class UjiTransaksiDao3e20 {
    public static void main(String[] args) {
        TransaksiDao dao = new CsvTransaksiDao("uji_riwayat_3e20.csv", "uji_detail_3e20.csv");
        System.out.println("Jumlah histori awal: " + dao.hitungJumlahTransaksiTersimpan());
        System.out.println("Ringkasan histori : " + dao.muatRingkasanRiwayat().size() + " baris");
    }
}
```
