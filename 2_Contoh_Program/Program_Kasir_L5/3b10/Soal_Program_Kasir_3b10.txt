# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3b10 (Pewarisan / Inheritance: Single & Multi-Subclass `BarangKonsumsi` & `BarangRumahTangga`)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: MEMASUKI PILAR PBO KEDUA — PEWARISAN (*INHERITANCE*)!**  
> Setelah pada [Soal_Program_Kasir_3a30.md](../3a30/Soal_Program_Kasir_3a30.md) Anda membangun arsitektur *Pure OOP Orchestration* dengan 4 class (`Barang`, `ItemBelanja`, `Transaksi`, `Kasir`), pada **Versi 3b10** ini Anda mulai menerapkan **Pewarisan (*Inheritance*)** melalui keyword **`extends`** dan pemanggilan konstruktor induk **`super(...)`**.  
> Class `Barang` kini menjadi **Superclass (Induk)** yang diwarisi oleh dua **Subclass (Anak)**: `BarangKonsumsi` (memiliki `tanggalKadaluarsa`) dan `BarangRumahTangga` (memiliki `kondisiKemasan`). Menariknya, berkat mekanisme **Upcasting**, class `ItemBelanja` dan `Transaksi` dari versi `3a30` **tetap bekerja tanpa diubah sama sekali**!  
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pilar Pewarisan/Inheritance, **Bagian 3 baris 163–258** untuk panah pewarisan & simbol visibilitas UML, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3a30.md](../3a30/Soal_Program_Kasir_3a30.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3b10` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3b10_<NPM>.java`) ke branch GitHub **`versi-3b10`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3b10](./README.md); sementara rujukan arsitektur versi sebelumnya dapat dilihat pada [README.md modul 3a30](../3a30/README.md).

---

## 1. Latar Belakang Cerita

Warung Makmur Jaya yang berlokasi di Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung, kini telah memiliki sistem kasir berbasis *Pure OOP* (`Kasir`, `Transaksi`, `ItemBelanja`, `Barang`). Namun, seiring bertambahnya variasi barang dagangan di rak toko, pengelola warung menghadapi masalah pencatatan karakteristik produk yang berbeda-beda:

1. **Produk Konsumsi Memiliki Tanggal Kedaluwarsa (*Expired Date*)**:  
   Barang-barang seperti teh celup, mie instan, susu, sirup, dan sembako memiliki batas tanggal kedaluwarsa (`tanggalKadaluarsa`). Kasir perlu mencatat tanggal tersebut dan mendapat peringatan dini apabila suatu produk sudah mendekati kedaluwarsa (misalnya sisa $\le 30$ hari).
2. **Produk Rumah Tangga Memiliki Kondisi Kemasan**:  
   Barang perlengkapan mandi dan cuci (sabun, sampo, pasta gigi, deterjen, cairan pencuci piring) tidak mengutamakan tanggal kedaluwarsa, melainkan **kondisi fisik kemasan** (`BAIK`, `RUSAK_RINGAN`, atau `RUSAK_BERAT`).
3. **Menghindari Duplikasi Kode & Mengurangi Kerumitan Class Tunggal**:  
   Jika atribut `tanggalKadaluarsa` dan `kondisiKemasan` dipaksakan masuk ke satu class `Barang` saja, objek sabun mandi akan menyimpan atribut kedaluwarsa yang tidak relevan, sedangkan mie instan akan menyimpan kondisi kemasan yang membingungkan. Solusi PBO yang tepat adalah **Pewarisan (*Inheritance*)**: menaruh atribut umum (`kode`, `nama`, `kategori`, `harga`, `stok`, `satuan`) di superclass `Barang`, lalu membuat subclass `BarangKonsumsi` dan `BarangRumahTangga`.
4. **Batasan Tahap Pembelajaran `3b10`**:  
   Pada tahap awal pewarisan ini, atribut di superclass `Barang` **tetap bervisibilitas `private`** (akses dari subclass menggunakan getter seperti `super.getHarga()`); penggunaan modifier `protected` akan dipelajari pada Versi `3b20` bersama hierarki `Pelanggan`. Demikian pula, logika penolakan jual (`isLayakJual()`) dan diskon otomatis barang rusak ringan/mendekati kedaluwarsa akan hadir di Seri `3c` (Polimorfisme `@Override`).

---

## 2. Analisis Kebutuhan Sistem

Berdasarkan kebutuhan operasional di atas, spesifikasi teknis sistem kasir Versi `3b10` dirumuskan sebagai berikut:

1. **Superclass `Barang` Tetap Enkapsulasi Ketat (`private`)**:  
   Menyimpan 6 atribut privat (`kode`, `nama`, `kategori`, `harga`, `stok`, `satuan`), konstruktor 6 parameter, getter/setter, `isStokCukup()`, `kurangiStok()`, `tampilkanBaris()`, serta `tampilkanDetail()`.
2. **Subclass 1 — `BarangKonsumsi extends Barang`**:  
   - Menambahkan atribut privat `tanggalKadaluarsa : String` (format `"dd-mm-yyyy"`).
   - Konstruktor memanggil `super(kode, nama, kategori, harga, stok, satuan)` pada baris pertama.
   - Menyediakan `getTanggalKadaluarsa()` dan `isMendekatiKadaluarsa(int sisaHariAmbang)` menggunakan `java.time.LocalDate`.
   - Meng-`@Override` method `tampilkanDetail()` untuk menampilkan informasi dasar barang ditambah tanggal kedaluwarsa dan peringatan jika mendekati kedaluwarsa.
3. **Subclass 2 — `BarangRumahTangga extends Barang`**:  
   - Menambahkan atribut privat `kondisiKemasan : String` dengan nilai valid `"BAIK"`, `"RUSAK_RINGAN"`, atau `"RUSAK_BERAT"`.
   - Konstruktor memanggil `super(kode, nama, kategori, harga, stok, satuan)` pada baris pertama.
   - Menyediakan `getKondisiKemasan()` dan `setKondisiKemasan(String kondisi)` yang menolak nilai di luar domain valid.
   - Meng-`@Override` method `tampilkanDetail()` untuk menampilkan informasi dasar barang ditambah status kondisi kemasan.
4. **Upcasting & Reuse Penuh `ItemBelanja` dan `Transaksi`**:  
   `Kasir.inisialisasiKatalog()` mendeklarasikan objek dengan tipe referensi induk (`Barang b1 = new BarangRumahTangga(...)`, `Barang b2 = new BarangKonsumsi(...)`), sehingga `ItemBelanja` dan `Transaksi` dari Versi `3a30` tetap bekerja tanpa modifikasi.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel.
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks.
4. **Versi 1c**: Percabangan Bersarang & Fleksibel (`1c11`–`1c40`).
5. **Versi 1d**: Perulangan Lengkap (`1d10`–`1d30`).
6. **Versi 2a**: Modularisasi Fungsi & Prosedur di RAM (`2a10`–`2a40`).
7. **Versi 2b**: Operasi Berkas Eksternal & Persistensi CSV/TXT (`2b10`–`2b21`).
8. **Versi 3a (Core OOP — Selesai)**:
   - `3a10`: Enkapsulasi `Class Barang` & Koleksi Objek.
   - `3a20`: Dekomposisi `ItemBelanja` & `Transaksi` (Asosiasi & Agregasi).
   - `3a30`: Manajemen Layanan POS Penuh (`Class Kasir` / *Pure OOP Orchestration*).
9. 🎯 **Versi 3b (Pewarisan / *Inheritance*)**:
   - 🎯 **Versi 3b10 (Fokus Modul Ini)**: **Single & Multi-Subclass Perdana — `Barang` $\rightarrow$ `BarangKonsumsi` & `BarangRumahTangga` (`extends`, `super`, upcasting)**.
   - **Versi 3b20**: Modifier `protected` (`#`) & Hierarki Kedua — `Pelanggan` $\rightarrow$ `PelangganReguler` & `PelangganMember` (sistem poin: Rp 100 = 1 poin, min. redeem 1.000 poin, 1 poin = Rp 1).
10. **Versi 3c (Polimorfisme)**:
    - `3c10`: Method & Constructor Overloading (`tambahItem(kode, qty)` vs `tambahItem(Barang, qty)`).
    - `3c20`: `@Override` & Dynamic Dispatch (`isLayakJual()` & `hitungHargaJual()`).
    - `3c30`: `instanceof` & Downcasting (cetak info kadaluarsa/kemasan & redeem poin Member di struk).
11. **Versi 3d (Abstraksi Murni)**:
    - `3d10`: `abstract class Barang` (mencegah instansiasi langsung `new Barang()`).
    - `3d20`: Interface `StrategiPromo` (`PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling`).
    - `3d30`: Multiple Interfaces (`implements Diskonable, Cetakable`).
12. **Versi 3e (Persistence — DAO & Repository Polimorfis)**: `3e10` (Repository `BarangKonsumsi` & `BarangRumahTangga` + poin Member ke CSV/SQLite), `3e20` (DAO Riwayat Transaksi).
13. **Versi 3f (Robust Exception Handling)**: `3f10` (Try-Catch-Finally standar), `3f20` (Custom Exception Hierarchy).
14. **Versi 4a**: Antarmuka Grafis (GUI) berbasis pola arsitektur MVC.

---

## 4. Fokus Pengembangan Versi 3b10 & Diagram UML Class Hierarchy

### Pengantar Praktis: Kenapa Butuh Pewarisan (`extends` & `super`)? (Analogi Sehari-hari) & Bedanya dengan `3a30`

Bayangkan pembuatan kartu identitas di kampus supaya konsep **Inheritance (`extends` & `super`)** langsung masuk akal:

- **`Barang` (Superclass) = Identitas Dasar Semua Barang:** Semua produk di toko pasti punya `kode`, `nama`, `kategori`, `harga`, `stok`, dan `satuan`. Tidak masuk akal mengetik ulang 6 atribut ini berkali-kali di kelas lain.
- **`BarangKonsumsi` & `BarangRumahTangga` (Subclass) = Spesialisasi Tambahan:** Seperti formulir mahasiswa yang mewarisi data KTP dasar lalu menambahkan `NPM` & `Prodi`, **`BarangKonsumsi extends Barang`** tinggal mewarisi 6 atribut induk lewat `super(...)` dan hanya menambah `tanggalKadaluarsa`, sedangkan **`BarangRumahTangga`** menambah `kondisiKemasan`.
- **Upcasting (`Barang b = new BarangKonsumsi(...)`):** Karena kedua anak tetap berstatus "sejenis `Barang`", keranjang `ItemBelanja` dan `Transaksi` dari `3a30` langsung bisa menampungnya tanpa perlu ditulis ulang.

| Aspek | Versi `3a30` (Satu Class `Barang` Seragam) | Versi `3b10` (Hierarki Pewarisan `Barang`) |
| :--- | :--- | :--- |
| **Atribut khusus produk** | Belum dibedakan antara makanan dan sabun/deterjen. | Dipisah bersih ke `BarangKonsumsi` (`tanggalKadaluarsa`) & `BarangRumahTangga` (`kondisiKemasan`). |
| **Cara inisialisasi anak** | Konstruktor tunggal. | Konstruktor anak wajib memanggil `super(...)` di baris pertama. |
| **Hak akses atribut induk** | Tetap `private` (`getHarga()`, `getNama()`). | Masih `private` (akses dari anak via getter `super`); `protected` dipelajari di `3b20`. |

### A. Cross-Reference Pointer Lintas Versi

Untuk meninjau implementasi `ItemBelanja`, `Transaksi`, dan alur `Kasir` yang diwarisi utuh dari versi sebelumnya tanpa pengulangan teori:
- **Orkestrasi `Class Kasir`**: Lihat [Program_Kasir_3a30.java](../3a30/Program_Kasir_3a30.java) dan [README.md modul 3a30](../3a30/README.md).
- **Materi Transisi PBO**: Lihat [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)** & **Bagian 3 (baris 163–258)**.

### B. UML Class Diagram: Hierarki Pewarisan (`Barang` $\rightarrow$ Subclass)

```mermaid
classDiagram
    direction TB

    class Barang {
        - kode : String
        - nama : String
        - kategori : String
        - harga : int
        - stok : int
        - satuan : String
        + Barang(kode: String, nama: String, kategori: String, harga: int, stok: int, satuan: String)
        + getKode() String
        + getNama() String
        + getKategori() String
        + getHarga() int
        + getStok() int
        + getSatuan() String
        + setStok(stokBaru: int) void
        + isStokCukup(kuantitas: int) boolean
        + kurangiStok(kuantitas: int) void
        + tampilkanBaris(noUrut: int) void
        + tampilkanDetail() void
    }

    class BarangKonsumsi {
        - tanggalKadaluarsa : String
        + BarangKonsumsi(kode: String, nama: String, kategori: String, harga: int, stok: int, satuan: String, tanggalKadaluarsa: String)
        + getTanggalKadaluarsa() String
        + isMendekatiKadaluarsa(sisaHariAmbang: int) boolean
        + tampilkanDetail() void
    }

    class BarangRumahTangga {
        - kondisiKemasan : String
        + BarangRumahTangga(kode: String, nama: String, kategori: String, harga: int, stok: int, satuan: String, kondisiKemasan: String)
        + getKondisiKemasan() String
        + setKondisiKemasan(kondisi: String) void
        + tampilkanDetail() void
    }

    class ItemBelanja {
        - barang : Barang
        - kuantitas : int
        + ItemBelanja(barang: Barang, kuantitas: int)
        + hitungSubtotal() int
        + tampilkanBarisItem(noUrut: int) void
    }

    class Transaksi {
        - noTransaksi : String
        - daftarItem : List~ItemBelanja~
        - uangBayar : int
        + tambahItem(barang: Barang, kuantitas: int) boolean
        + hitungTotalTagihan() int
        + prosesPelunasan() void
        + cetakStruk() void
    }

    class Kasir {
        - prefixTransaksi : String
        - etalase : List~Barang~
        + jalankanShift() void
        - inisialisasiKatalog() void
    }

    Barang <|-- BarangKonsumsi : extends
    Barang <|-- BarangRumahTangga : extends
    Kasir "1" o-- "*" Barang : mengelola etalase (upcasting)
    Kasir "1" ..> "*" Transaksi : membuat & memproses
    Transaksi "1" o-- "*" ItemBelanja : mengagregasi
    ItemBelanja "*" --> "1" Barang : mereferensi
```

---

## 5. Daftar Data / Inventaris Master (BRG01–BRG20)

Berikut adalah 20 produk resmi Toko Kelontong "Warung Makmur Jaya" beserta pemetaan **Jenis Subclass** yang wajib digunakan pada Versi `3b10`:

| No | Kode | Nama Produk | Kategori | Jenis Subclass | Satuan | Harga (Rp) | Stok Master | Info Tambahan Subclass |
| :-: | :---: | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | `BarangKonsumsi` | Karung | 68.000 | 25 | `tanggalKadaluarsa` |
| 2 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | `BarangKonsumsi` | Pouch | 34.000 | 30 | `tanggalKadaluarsa` |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | Sembako | `BarangKonsumsi` | Bungkus | 16.500 | 40 | `tanggalKadaluarsa` |
| 4 | `BRG04` | Tepung Terigu Serbaguna 1 kg | Sembako | `BarangKonsumsi` | Bungkus | 12.000 | 35 | `tanggalKadaluarsa` |
| 5 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | Sembako | `BarangKonsumsi` | Karpet | 28.000 | 50 | `tanggalKadaluarsa` |
| 6 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | `BarangKonsumsi` | Bungkus | 18.000 | 30 | `tanggalKadaluarsa` |
| 7 | `BRG07` | Teh Celup Melati Kotak 25s | Minuman | `BarangKonsumsi` | Kotak | 7.500 | 50 | `tanggalKadaluarsa` |
| 8 | `BRG08` | Susu Kental Manis Putih 370 g | Minuman | `BarangKonsumsi` | Kaleng | 12.500 | 45 | `tanggalKadaluarsa` |
| 9 | `BRG09` | Air Mineral Galon 19 L | Minuman | `BarangKonsumsi` | Galon | 20.000 | 20 | `tanggalKadaluarsa` |
| 10 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | Minuman | `BarangKonsumsi` | Botol | 22.000 | 25 | `tanggalKadaluarsa` |
| 11 | `BRG11` | Biskuit Kelapa Kaleng 450 g | Makanan Ringan | `BarangKonsumsi` | Kaleng | 25.000 | 20 | `tanggalKadaluarsa` |
| 12 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | `BarangKonsumsi` | Bungkus | 3.500 | 100 | `tanggalKadaluarsa` |
| 13 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | `BarangKonsumsi` | Botol | 21.000 | 30 | `tanggalKadaluarsa` |
| 14 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | Bumbu Dapur | `BarangKonsumsi` | Botol | 15.000 | 35 | `tanggalKadaluarsa` |
| 15 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | `BarangRumahTangga` | Batang | 4.500 | 70 | `kondisiKemasan` |
| 16 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | Perlengkapan Mandi | `BarangRumahTangga` | Botol | 24.000 | 25 | `kondisiKemasan` |
| 17 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | `BarangRumahTangga` | Tube | 13.500 | 40 | `kondisiKemasan` |
| 18 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | Perlengkapan Rumah | `BarangRumahTangga` | Bungkus | 19.500 | 35 | `kondisiKemasan` |
| 19 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah | `BarangRumahTangga` | Pouch | 14.000 | 45 | `kondisiKemasan` |
| 20 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | Perlengkapan Rumah | `BarangRumahTangga` | Pouch | 13.000 | 30 | `kondisiKemasan` |

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Mahasiswa tidak menulis program dari nol. Gunakan berkas contoh baseline dosen Versi `3b10` yang sudah mendemonstrasikan hierarki pewarisan `Barang`, `BarangKonsumsi`, dan `BarangRumahTangga`, lalu lengkapi bagian yang sengaja dihilangkan (`stok` dan `satuan_NPM`) serta ekspansi katalog menjadi 10 barang sesuai matriks tugas di bawah ini.

### A. Fitur pada Program Contoh (Baseline Dosen)

| No | Komponen Baseline | Jenis / Status | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Superclass `Barang`** | **DISEDIAKAN DOSEN** | 4 atribut privat awal (`kode`, `nama`, `kategori`, `harga`), konstruktor 4 parameter, getter/setter dasar, `tampilkanBaris()`, `tampilkanDetail()`. Atribut `stok` dan `satuan` sengaja dihilangkan (*Missing Code*). | Menjaga enkapsulasi `private` di induk sebelum mengenal `protected` di `3b20`. |
| 2 | **Subclass `BarangKonsumsi`** | **DISEDIAKAN DOSEN** | `extends Barang`, atribut privat `tanggalKadaluarsa`, konstruktor memanggil `super(...)`, `getTanggalKadaluarsa()`, `isMendekatiKadaluarsa(int sisaHariAmbang)`, dan `@Override tampilkanDetail()`. | Demonstrasi `extends`, `super()`, dan `@Override`. |
| 3 | **Subclass `BarangRumahTangga`** | **DISEDIAKAN DOSEN** | `extends Barang`, atribut privat `kondisiKemasan` (`BAIK` / `RUSAK_RINGAN` / `RUSAK_BERAT`), konstruktor `super(...)`, getter/setter tervalidasi, dan `@Override tampilkanDetail()`. | Demonstrasi multi-subclass dari satu induk yang sama. |
| 4 | **`ItemBelanja` & `Transaksi`** | **DISEDIAKAN DOSEN** | Tetap menerima referensi `Barang` tanpa modifikasi kode dari versi `3a30`. | Membuktikan *upcasting* bekerja otomatis dan polimorfik. |
| 5 | **Etalase 4 Barang Acak Dosen** | **DISEDIAKAN DOSEN** | Campuran ganjil & genap non-sekuensial (berbeda dari `3a30`): `BRG19` (Cairan Pencuci Piring, #19 Ganjil, `BarangRumahTangga`, `BAIK`), `BRG07` (Teh Celup, #7 Ganjil, `BarangKonsumsi`, `15-06-2027`), `BRG15` (Sabun Mandi, #15 Ganjil, `BarangRumahTangga`, `RUSAK_RINGAN`), `BRG12` (Mie Instan, #12 Genap, `BarangKonsumsi`, `05-12-2026`). | Variasi dua subclass sekaligus untuk *The Missing Code* (4 vs 10). |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

> **Catatan Bahasa Tugas:** Seluruh tugas `TGS-3B10-01` s.d. `TGS-3B10-05` dikerjakan dan dikumpulkan dalam bahasa **Java** (lihat perbandingan 9 bahasa pada [README.md modul 3b10](./README.md)).

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan (Signature Java) | Parameter Input Formal | Output / Nilai Kembalian |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TGS-3B10-01** | **Lengkapi `stok` & `satuan_<NPM>` pada `Barang_<NPM>`** | **WAJIB DITAMBAHKAN** (`private int`, `private String`) | Tambahkan atribut `private int stok;` dan `private String satuan_<NPM>;` pada superclass `Barang_<NPM>`, perbarui konstruktor menjadi **6 parameter** (`kode, nama, kategori, harga, stok, satuan`), tambahkan `getStok()`, `setStok(int)`, `isStokCukup(int)`, `kurangiStok(int)`, serta `getSatuan_<NPM>()`. | `int stok`, `String satuan` | Nilai `stok` & `satuan_<NPM>` tersimpan dan tervalidasi ($\ge 0$). |
| **TGS-3B10-02** | **Perbarui `super(...)` di `BarangKonsumsi_<NPM>` & `BarangRumahTangga_<NPM>`** | **WAJIB DIMODIFIKASI** (Constructor Chain) | Perbarui konstruktor kedua subclass menjadi **7 parameter** (menerima `stok` & `satuan_<NPM>`), dan teruskan ke superclass melalui baris pertama `super(kode, nama, kategori, harga, stok, satuan);`. | 7 parameter (6 atribut induk + 1 atribut khusus anak) | Objek subclass terinisialisasi lengkap lewat *constructor chaining*. |
| **TGS-3B10-03** | **Ekspansi Katalog `inisialisasiKatalog()` Menjadi 10 Produk** | **WAJIB DIMODIFIKASI** (`private void`) | Pertahankan 4 barang baseline dosen (`BRG19`, `BRG07`, `BRG15`, `BRG12`) dan tambahkan **6 barang baru bebas** dari Tabel Master (Bab 5) sehingga total etalase tepat **10 produk** (campuran `BarangKonsumsi` dan `BarangRumahTangga`). Deklarasikan setiap objek menggunakan **upcasting** (`Barang_<NPM> b5 = new BarangKonsumsi_<NPM>(...);`). | Tanpa parameter | `etalase` berisi 10 objek subclass bertipe referensi `Barang_<NPM>`. |
| **TGS-3B10-04** | **Tampilan Tabel Etalase 8 Kolom & Info `tampilkanDetail()`** | **WAJIB DIMODIFIKASI** (`void`) | Perbarui `tampilkanTabelEtalase()` / `tampilkanBaris()` agar menampilkan **8 kolom**: `No \| Kode \| Nama Produk \| Kategori \| Jenis Subclass \| Harga \| Satuan \| Stok`. Sediakan pula opsi/tampilan yang memanggil `tampilkanDetail()` untuk memperlihatkan tanggal kedaluwarsa (`⚠ Mendekati Kadaluarsa!` jika `isMendekatiKadaluarsa(30)`) atau kondisi kemasan. | `int noUrut` | Tabel 8 kolom rapi + detail khusus subclass tampil di terminal. |
| **TGS-3B10-05** | **Watermarking, Penamaan `_NPM`, & GitHub `versi-3b10`** | **WAJIB DITERAPKAN** (Naming & GitHub) | Isi `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa` pada Header & Footer; beri akhiran `_NPM` pada seluruh nama class (`Barang_<NPM>`, `BarangKonsumsi_<NPM>`, `BarangRumahTangga_<NPM>`, `ItemBelanja_<NPM>`, `Transaksi_<NPM>`, `Kasir_<NPM>`) serta atribut `satuan_<NPM>`; namai file **`Program_Kasir_3b10_<NPM>.java`**; unggah ke repo `Private` GitHub (`PBO-2026-<NPM>`) branch **`versi-3b10`**. | Identitas mahasiswa & repo GitHub | File Java unik, Header/Footer ber-watermark, terunggah di `versi-3b10`. |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

- **Header Awal Program**: Menampilkan nama toko `WARUNG MAKMUR JAYA`, label `Versi 3b10`, pengembang `Rakhmat Dedi G`, serta **Nama Lengkap, NPM, dan Kelas** mahasiswa.
- **Footer Akhir Program**: Menampilkan ucapan penutup beserta pengembang `Rakhmat Dedi G` dan **Nama Lengkap, NPM, dan Kelas** mahasiswa.

### D. Standar Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

- Contoh penamaan class & atribut unik: `Barang_22081010099`, `BarangKonsumsi_22081010099`, `BarangRumahTangga_22081010099`, `satuan_22081010099`.
- Nama berkas wajib: **`Program_Kasir_3b10_<NPM>.java`**.
- Push ke repo `Private` **`PBO-2026-<NPM>`** pada branch **`versi-3b10`** (lihat [Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)).

### E. Batasan Ketat Pengerjaan

1. **Atribut Superclass `Barang` Tetap `private`**: Dilarang mengubah `private` menjadi `protected` di versi `3b10` (materi `protected` akan dibahas pada Versi `3b20`). Subclass mengakses data induk melalui getter (`super.getHarga()`, `super.getNama()`, dll.).
2. **Dilarang Menulis Fungsi Prosedural di Luar Class**: Pertahankan arsitektur *Pure OOP Orchestration* dengan `main()` $\le 15$ baris.
3. **Fitur yang Belum Masuk di `3b10`**: Jangan menambahkan `isLayakJual()` / penolakan jual otomatis (hadir di `3c20`), sistem poin member (`3b20`), ataupun metode pembayaran QRIS.
4. **Wajib Mempertahankan 4 Barang Dosen + 6 Barang Tambahan**: Total tepat 10 barang dari daftar resmi `BRG01`–`BRG20` (tanpa barang elektronik).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Kriteria Evaluasi Mandiri | Status | Catatan Verifikasi |
| :-: | :--- | :---: | :--- |
| 1 | `Barang_<NPM>` memiliki `stok` (`int`) & `satuan_<NPM>` (`String`), konstruktor 6 argumen, dan seluruh atribut tetap `private`. | [ ] | Pastikan tidak memakai `protected`. |
| 2 | `BarangKonsumsi_<NPM>` & `BarangRumahTangga_<NPM>` mewarisi `Barang_<NPM>` (`extends`) dan memanggil `super(...)` di baris pertama konstruktor. | [ ] | Baris 1 konstruktor wajib `super(...)`. |
| 3 | `isMendekatiKadaluarsa(30)` berjalan aman tanpa *crash* jika format tanggal tidak valid. | [ ] | Tangani exception parsing tanggal. |
| 4 | `setKondisiKemasan()` hanya menerima `"BAIK"`, `"RUSAK_RINGAN"`, atau `"RUSAK_BERAT"`. | [ ] | Nilai invalid diabaikan. |
| 5 | `ItemBelanja_<NPM>` dan `Transaksi_<NPM>` tetap bekerja menerima objek subclass melalui *upcasting*. | [ ] | Tanpa mengubah logika `Transaksi`. |
| 6 | `inisialisasiKatalog()` memuat tepat **10 barang** (4 dosen + 6 tambahan mahasiswa) dideklarasikan sebagai `Barang_<NPM>`. | [ ] | Campuran `BarangKonsumsi` & `BarangRumahTangga`. |
| 7 | Tabel etalase menampilkan **8 kolom** termasuk `Jenis Subclass`, `Satuan`, dan `Stok`. | [ ] | Cek kerapian perataan kolom. |
| 8 | Header & Footer mencantumkan `Rakhmat Dedi G` serta Nama, NPM, dan Kelas mahasiswa. | [ ] | Watermark tampil di awal & akhir. |
| 9 | Berkas `Program_Kasir_3b10_<NPM>.java` terunggah ke repo `Private` branch **`versi-3b10`**. | [ ] | Cek nama branch di GitHub. |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Inheritance* (Pewarisan)** | Mekanisme PBO di mana sebuah class baru (*subclass*) mewarisi atribut dan method dari class yang sudah ada (*superclass*) sehingga kode dapat digunakan ulang tanpa duplikasi. |
| 2 | ***Superclass* (Parent Class)** | Class induk yang menampung sifat dan perilaku umum (contoh: `Barang`). |
| 3 | ***Subclass* (Child Class)** | Class turunan yang mewarisi superclass dan menambahkan spesifikasi khusus (contoh: `BarangKonsumsi`, `BarangRumahTangga`). |
| 4 | **Keyword `extends`** | Kata kunci Java untuk menyatakan hubungan pewarisan (*is-a relationship*) antara subclass dan superclass. |
| 5 | **Keyword `super(...)`** | Perintah khusus di baris pertama konstruktor subclass untuk memanggil konstruktor milik superclass guna menginisialisasi atribut warisan. |
| 6 | ***Upcasting*** | Teknik menyimpan objek bertipe subclass ke dalam variabel bertipe referensi superclass (misal `Barang b = new BarangKonsumsi(...)`) secara otomatis tanpa *cast* eksplisit. |
| 7 | **Anotasi `@Override`** | Penanda bahwa sebuah method di subclass menimpa/mengganti perilaku method dengan signature yang sama di superclass (contoh: `tampilkanDetail()`). |
| 8 | ***Constructor Chaining*** | Rangkaian pemanggilan konstruktor dari subclass naik ke superclass melalui `super(...)` agar seluruh bagian objek terbentuk utuh di memori. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING SUITE)

Mahasiswa **wajib** menguji program Java terhadap skenario pengujian berikut sebelum melakukan `git push`:

| ID Uji | Kategori & Fitur Diuji | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Keberhasilan (*Pass/Fail*) |
| :---: | :--- | :--- | :--- | :--- |
| **TC-3B10-01** | **Happy Path: Constructor Chain `super()`** | Instansiasi `BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "Kotak", "15-06-2027")`. | Seluruh getter (`getKode()`, `getNama()`, `getHarga()`, `getStok()`, `getSatuan()`, `getTanggalKadaluarsa()`) mengembalikan nilai yang tepat. | **PASS** jika seluruh data warisan dan khusus tersimpan utuh. |
| **TC-3B10-02** | **Happy Path: `@Override tampilkanDetail()`** | Panggil `tampilkanDetail()` pada `BRG15` (`BarangRumahTangga`, `RUSAK_RINGAN`) dan `BRG12` (`BarangKonsumsi`, `05-12-2026`). | Output `BRG15` menampilkan `Kondisi Kemasan : RUSAK_RINGAN`; output `BRG12` menampilkan `Tgl. Kadaluarsa : 05-12-2026`. | **PASS** jika kedua detail subclass tercetak sesuai tipe objeknya. |
| **TC-3B10-03** | **Happy Path: Upcasting & `ItemBelanja`** | Simpan `BarangKonsumsi` ke variabel bertipe `Barang`, lalu buat `new ItemBelanja(b, 3)`. | `b instanceof Barang` dan `b instanceof BarangKonsumsi` bernilai `true`; `hitungSubtotal()` menghasilkan `10500` (`3500 × 3`). | **PASS** jika upcasting berjalan tanpa error kompilasi maupun runtime. |
| **TC-3B10-04** | **Boundary: `isMendekatiKadaluarsa()`** | Uji objek dengan tanggal kedaluwarsa `hari ini + 30 hari` vs `hari ini + 31 hari` menggunakan ambang `30`. | `hari ini + 30 hari` mengembalikan `true`; `hari ini + 31 hari` mengembalikan `false`. | **PASS** jika batas ambang `<= 30` akurat. |
| **TC-3B10-05** | **Negative: `setKondisiKemasan()` Invalid** | Panggil `setKondisiKemasan("HANCUR_TOTAL")` pada objek `BarangRumahTangga` yang semula `"BAIK"`. | Nilai `getKondisiKemasan()` tetap `"BAIK"` (perubahan tidak valid ditolak). | **PASS** jika domain kondisi kemasan terjaga ketat. |
| **TC-3B10-06** | **Negative: Format Tanggal Salah** | Uji `isMendekatiKadaluarsa(30)` dengan `tanggalKadaluarsa = "2027/13/40"`. | Mengembalikan `false` secara aman tanpa melempar exception / *crash*. | **PASS** jika program tetap stabil menghadapi format salah. |
| **TC-3B10-07** | **Control Flow: Transaksi Campuran & Mutasi Stok** | Beli `2` `BRG07` (`BarangKonsumsi`, stok 50) dan `1` `BRG19` (`BarangRumahTangga`, stok 45), bayar `30000`. | Total tagihan `Rp 29.000`, kembalian `Rp 1.000`, sisa stok `BRG07` menjadi `48` dan `BRG19` menjadi `44`. | **PASS** jika `Transaksi` memproses campuran kedua subclass dengan benar. |
| **TC-3B10-08** | **Negative & Integrity: Overstok + Watermark + 10 Item** | Beli `100` unit untuk barang berstok `5`; cek Header, Footer, dan jumlah baris etalase. | Pembelian `100` unit ditolak (`Stok tidak mencukupi`); etalase menampilkan tepat **10 baris**; Header & Footer mencantumkan biodata mahasiswa. | **PASS** jika proteksi stok, 10 item, dan watermark lengkap. |

---

## 9. Contoh Target Output Terminal

```text
================================================================================
             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)
        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)
        Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
================================================================================
Identitas Pengembang : Rakhmat Dedi G
--------------------------------------------------------------------------------
Identitas Mahasiswa  :
Nama          : Budi Santoso
NPM           : 22081010099
Kelas         : IF-26-PBO
Versi Program : Versi 3b10
--------------------------------------------------------------------------------

>>> MEMULAI TRANSAKSI KONSUMEN #1 <<<

DAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):
--------------------------------------------------------------------------------------------------------------
| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga     | Satuan  | Stok |
--------------------------------------------------------------------------------------------------------------
|  1 | BRG19  | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah | BarangRumahTangga | Rp 14.000 | Pouch   |   45 |
|  2 | BRG07  | Teh Celup Melati Kotak 25s               | Minuman            | BarangKonsumsi    | Rp  7.500 | Kotak   |   50 |
|  3 | BRG15  | Sabun Mandi Batang 85 g                  | Perlengkapan Mandi | BarangRumahTangga | Rp  4.500 | Batang  |   70 |
|  4 | BRG12  | Mie Instan Goreng Spesial 85 g           | Makanan Cepat Saji | BarangKonsumsi    | Rp  3.500 | Bungkus |  100 |
... (total 10 baris produk mahasiswa) ...
--------------------------------------------------------------------------------------------------------------
[INFO DETAIL PRODUK #2 - BRG07]
Kode            : BRG07
Nama            : Teh Celup Melati Kotak 25s
Kategori        : Minuman
Harga           : Rp 7.500 / Kotak (Stok: 50)
Tgl. Kadaluarsa : 15-06-2027

[INFO DETAIL PRODUK #3 - BRG15]
Kode            : BRG15
Nama            : Sabun Mandi Batang 85 g
Kategori        : Perlengkapan Mandi
Harga           : Rp 4.500 / Batang (Stok: 70)
Kondisi Kemasan : RUSAK_RINGAN
--------------------------------------------------------------------------------------------------------------
Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 2
Masukkan Kuantitas Beli untuk [Teh Celup Melati Kotak 25s]: 2
[OK] 2 Kotak [Teh Celup Melati Kotak 25s] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 1
Masukkan Kuantitas Beli untuk [Cairan Pencuci Piring Jeruk Nipis 750 ml]: 1
[OK] 1 Pouch [Cairan Pencuci Piring Jeruk Nipis 750 ml] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 0

TOTAL TAGIHAN BELANJA : Rp 29.000
Masukkan Uang Tunai Pembayaran (Rp): 30000
Uang Kembalian        : Rp 1.000
[INFO] Nota resmi berhasil diekspor ke 'struk_TRX261130-001.txt'

Apakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA
         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.
Pengembang : Rakhmat Dedi G
Mahasiswa  : Budi Santoso | NPM: 22081010099 | Kelas: IF-26-PBO
Versi Program : Versi 3b10
================================================================================
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3b10` + Classroom)

1. **Bahasa & Nama Berkas**: Kerjakan dalam **Java** dan namai berkas **`Program_Kasir_3b10_<NPM>.java`** *(Contoh: `Program_Kasir_3b10_22081010099.java`)*. Rujukan perbandingan 9 bahasa tersedia di [README.md modul 3b10](./README.md).
2. **Push ke GitHub & Lapor Form**:
   - Jika belum pernah mendaftarkan repo utama, isi 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke branch **`versi-3b10`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)), lalu lapor di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`)**: Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3b10` + **File (`File`)** berkas nota **`struk_*.txt`** hasil ekspor program *(tanpa screenshot/PDF)*.
4. **Standar Kualitas**: Gunakan komentar edukatif, patuhi konvensi penamaan Java, pertahankan atribut induk `private`, dan jaga `main()` $\le 15$ baris.

---

## 11. Lampiran: Standalone Unit Test Driver (Java)

Berikut contoh pengujian unit mandiri untuk memverifikasi pewarisan `BarangKonsumsi`, `BarangRumahTangga`, dan *upcasting* tanpa input keyboard interaktif:

```java
public class UnitTest_Kasir_3b10 {
    public static void main(String[] args) {
        System.out.println("=== PENGUJIAN UNIT MANDIRI: PEWARISAN 3B10 ===");

        // 1. Uji Constructor Chain via super() & Upcasting ke tipe Barang
        Barang b1 = new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "Kotak", "15-06-2027");
        Barang b2 = new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "Batang", "RUSAK_RINGAN");

        System.out.println("b1 instanceof Barang           : " + (b1 instanceof Barang));
        System.out.println("b1 instanceof BarangKonsumsi   : " + (b1 instanceof BarangKonsumsi));
        System.out.println("b2 instanceof BarangRumahTangga: " + (b2 instanceof BarangRumahTangga));

        // 2. Uji Dynamic Dispatch pada method @Override tampilkanDetail()
        b1.tampilkanDetail();
        b2.tampilkanDetail();

        // 3. Uji Validasi Kondisi Kemasan (Negative Test)
        BarangRumahTangga brt = (BarangRumahTangga) b2;
        brt.setKondisiKemasan("HANCUR_TOTAL"); // Harus ditolak
        System.out.println("Kondisi setelah input invalid  : " + brt.getKondisiKemasan() + " (Ekspektasi: RUSAK_RINGAN)");

        // 4. Uji Kolaborasi Upcasting di ItemBelanja
        ItemBelanja item = new ItemBelanja(b1, 2);
        System.out.println("Subtotal 2x BRG07              : Rp " + item.hitungSubtotal() + " (Ekspektasi: 15000)");
        System.out.println("=== PENGUJIAN UNIT SELESAI: PASS ===");
    }
}
```
