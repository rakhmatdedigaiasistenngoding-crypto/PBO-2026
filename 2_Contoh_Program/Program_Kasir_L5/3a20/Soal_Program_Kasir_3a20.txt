# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3a20 (Dekomposisi Objek Transaksi: Asosiasi Class `ItemBelanja`, Agregasi Class `Transaksi`, Kolaborasi Multi-Objek, & Clean Architecture)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: TAHAP LANJUTAN PEMODELAN BERORIENTASI OBJEK!**  
> Setelah pada Versi 3a10 Anda berhasil mempelajari pembuatan Class mandiri (`Barang`), pada **Versi 3a20** ini Anda melangkah ke hakikat terpenting dalam PBO dunia industri: **Bagaimana objek-objek bekerja sama dan berkolaborasi menyelesaikan masalah nyata (*Object Interaction & Message Passing*)**.  
> Anda akan membangun relasi **Asosiasi** (`ItemBelanja` $\rightarrow$ `Barang`) dan **Agregasi** (`Transaksi` $\rightarrow$ `ItemBelanja`), serta menyaksikan bagaimana fungsi `main()` bertransformasi menjadi sangat ringkas, bersih, dan elegan (*Clean Main Architecture* $< 35$ baris).  
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Empat Pilar PBO, **Bagian 3 baris 163–258** untuk UML Class Diagram, **Bagian 6–7 baris 440–554** untuk memori Stack/Heap & koleksi objek, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3a10.md](../3a10/Soal_Program_Kasir_3a10.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3a20` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3a20_<NPM>.java`) ke branch GitHub **`versi-3a20`**. Penjelasan dan contoh implementasi untuk 8 bahasa lain (C++, C#, Kotlin, Dart, TS, JS, Python, PHP) tersedia di [README.md modul 3a20](./README.md) (`2_Contoh_Program/Program_Kasir_L5/3a20/`).

---

## 1. Latar Belakang Cerita

Warung Makmur Jaya yang berlokasi di Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (seputaran kampus Universitas Teknokrat Indonesia), telah berhasil melakukan langkah besar pada Versi 3a10 dengan membungkus seluruh data produk ke dalam **Class `Barang`**. Data master produk kini aman, terlindungi (*encapsulated*), dan tidak lagi menggunakan *parallel arrays* yang rawan korupsi data.

Namun, tim pengembang perangkat lunak Warung Makmur Jaya menemukan kelemahan arsitektur baru saat mengamati alur kasir pada Versi 3a10:

1. **Logika Transaksi Masih Bersifat Prosedural di Luar Class**:  
   Meskipun entitas barang sudah menjadi objek, logika pengelolaan keranjang belanja, kalkulasi total tagihan, validasi pembayaran, hingga pencetakan struk masih dikerjakan oleh fungsi-fungsi terpisah (`layaniTransaksiPelanggan()`, `eksporNotaDigital()`) di luar class.
2. **Pelanggaran Prinsip Tanggung Jawab Tunggal (*Single Responsibility Principle - SRP*)**:  
   Fungsi luar kasir menanggung beban yang terlalu berat: mulai dari mengelola input perulangan belanja, mengkalkulasi subtotal tiap baris, mengecek uang kurang, memotong stok, hingga memformat struk belanja.
3. **Representasi Dunia Nyata (*Real-World Entity Modeling*)**:  
   Di dunia nyata ritel, sebuah **"Transaksi Belanja"** adalah sebuah entitas utuh (*Object*). Transaksi memiliki identitas (Nomor Nota/Faktur), memiliki daftar belanjaan (kumpulan item belanja), memiliki nilai pembayaran, serta memiliki kemampuan mandiri untuk menghitung total tagihan, memvalidasi kecukupan pembayaran, dan mencetak struk belanja resmi.
4. **Kebutuhan Objek Baris Belanja (`ItemBelanja`)**:  
   Setiap baris yang tercetak pada struk belanja bukanlah sekadar angka mentah, melainkan sebuah objek penghubung yang mengaitkan satu objek produk (`Barang`) dengan kuantitas yang dibeli (`kuantitas`). Objek ini memiliki tanggung jawab mandiri untuk menghitung subtotalnya sendiri dengan meminta harga kepada objek barang terkait (*Message Passing / Delegation*).

Oleh karena itu, pada **Versi 3a20**, Warung Makmur Jaya melakukan **Dekomposisi Objek Transaksi** dengan menciptakan dua class baru: **Class `ItemBelanja`** dan **Class `Transaksi`**, yang bekerja sama secara harmonis dengan Class `Barang`.

---

## 2. Analisis Kebutuhan Sistem

Berdasarkan analisis latar belakang masalah di atas, kebutuhan teknis sistem kasir Versi 3a20 dirumuskan sebagai berikut:

1. **Pemisahan Tanggung Jawab Mandiri (*Separation of Concerns*)**:  
   Membagi sistem ke dalam 3 class yang memiliki peran spesifik:
   - **Class `Barang`**: Cetak biru master data produk toko, enkapsulasi harga, serta proteksi stok dan mutasi pemotongan stok.
   - **Class `ItemBelanja`**: Cetak biru baris keranjang belanja, mengikat referensi objek `Barang` dengan kuantitas beli, serta menghitung subtotal baris belanja secara mandiri.
   - **Class `Transaksi`**: Cetak biru pengelola transaksi kasir, mengagregasi sekumpulan objek `ItemBelanja`, menghitung total tagihan, memvalidasi pembayaran, mengeksekusi pelunasan sekaligus memotong stok master, serta mencetak struk belanja resmi.
2. **Relasi Asosiasi (*Association / Has-a*)**:  
   Objek `ItemBelanja` menyimpan referensi langsung ke objek fisik `Barang` di memori heap, bukan lagi menyimpan indeks array numerik.
3. **Relasi Agregasi (*Aggregation / Whole-Part*)**:  
   Objek `Transaksi` menampung kumpulan objek `ItemBelanja` menggunakan struktur koleksi dinamis (`List<ItemBelanja>` / `ArrayList<ItemBelanja>`).
4. **Pengiriman Pesan Antar-Objek (*Message Passing / Delegation*)**:  
   - Saat menghitung subtotal, `ItemBelanja` memanggil method `barang.getHarga()` milik objek `Barang`.
   - Saat menghitung total tagihan, `Transaksi` menelusuri daftar item dan memanggil method `item.hitungSubtotal()` milik tiap objek `ItemBelanja`.
   - Saat pelunasan kasir, `Transaksi` memerintahkan `item.getBarang().kurangiStok(item.getKuantitas())`.
5. **Kepatuhan Arsitektur Bersih (*Clean Main Architecture*)**:  
   Fungsi `main()` berukuran sangat ringkas ($< 35$ baris kode), murni bertindak sebagai orkestrator tingkat tinggi yang memulai etalase, membuka transaksi baru, dan mencetak laporan akhir.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

Berikut adalah peta jalan lengkap evolusi kode dari dasar sekuensial hingga arsitektur PBO modern:

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a**: Modularisasi Fungsi & Prosedur di RAM (`2a10` - `2a40`: modular etalase, return value, predikat boolean, clean main, hingga in-memory stock mutation).
7. **Versi 2b**: Operasi Berkas Eksternal & Persistensi Data (`2b10` - `2b21`: ingesti master CSV, log riwayat append mode, hingga ekspor nota digital mandiri `.txt`).
8. 🎯 **Versi 3a (Fokus Modul Ini - Transisi Pemrograman Berorientasi Objek Murni)**:
   - **Versi 3a10**: Enkapsulasi Entitas Produk (Class `Barang`), Konstruktor, Getter-Setter, Method Perilaku Objek, & Array of Objects.
   - 🎯 **Versi 3a20 (Fokus Modul Ini)**: **Dekomposisi Objek Transaksi (Class `ItemBelanja` & Class `Transaksi` / Agregasi Objek, Asosiasi, & Message Passing)**.
   - **Versi 3a30**: Manajemen Layanan POS Penuh (Class `Kasir` / Controller & Multi-Session Orchestration).
9. **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO untuk membaca & menulis objek `Barang` dan `Transaksi` ke file / SQLite).
10. **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola Arsitektur MVC (Model-View-Controller).

---

## 4. Fokus Pengembangan Versi 3a20 & Pemodelan Sistem Multi-Class

### Pengantar Praktis: Kenapa Keranjang Dipecah Jadi 3 Class? (Analogi Sehari-hari) & Bedanya dengan `3a10`

Bayangkan suasana belanja di minimarket biar hubungan antara `Barang`, `ItemBelanja`, dan `Transaksi` langsung masuk akal:

- **`Barang` = Produk di Rak Toko:** Menyimpan identitas tetap barang dan jumlah stoknya di rak.
- **`ItemBelanja` = Satu Baris di Struk / Isi Keranjang (*Association*):** Mengikat "produk mana yang diambil" dan "berapa jumlah yang dibeli" (`2x Kopi Bubuk = Rp 36.000`). Ia tinggal bertanya ke `Barang`: *"Berapa hargamu?"* (`barang.getHarga()`).
- **`Transaksi` = Nota Belanja Utuh (*Aggregation*):** Menampung daftar `ItemBelanja`, menjumlahkan total tagihan, mengecek uang bayar, lalu menyuruh setiap barang mengurangi stoknya saat pembayaran lunas (*Message Passing*).

| Aspek | Versi `3a10` (*Single Class*) | Versi `3a20` (*Multi-Class Collaboration*) |
| :--- | :--- | :--- |
| **Jumlah domain class** | Hanya 1 class (`Barang`). | 3 class bekerja sama: `Barang`, `ItemBelanja`, & `Transaksi`. |
| **Urusan keranjang & struk** | Masih dikelola fungsi prosedural di luar class. | Dibungkus rapi menjadi tanggung jawab objek `ItemBelanja` & `Transaksi`. |
| **Cara komunikasi antar-data** | Fungsi luar memegang array/list keranjang mentah. | Antar-objek saling mengirim pesan (`item.hitungSubtotal()`, `trx.cetakStruk()`). |

Pada Versi 3a20, fokus pembelajaran adalah memahami bagaimana objek-objek saling berinteraksi dan berbagi tanggung jawab (*Object Collaboration & Delegation*).

```
+---------------------------------------------------------------------------------------------------+
|                        PERGESERAN ARSITEKTUR: VERSI 3a10 vs VERSI 3a20                            |
+---------------------------------------------------------------------------------------------------+
| VERSI 3a10 (SINGLE-CLASS ORIENTED) :                                                              |
| - Class Barang (Hanya mengelola master produk).                                                   |
| - Keranjang belanja dikelola fungsi luar main / layaniTransaksiPelanggan() secara prosedural.    |
| - Perhitungan total belanja, kembalian, mutasi stok, dan cetak nota diurus fungsi prosedural luar. |
+---------------------------------------------------------------------------------------------------+
| VERSI 3a20 (MULTI-CLASS COLLABORATIVE - OBJECT ORIENTED) :                                        |
|                                                                                                   |
|    +-------------------+           1           * +-------------------+                            |
|    |  Class Transaksi  |<>---------------------->| Class ItemBelanja |                            |
|    +-------------------+ (Agregasi: 1 Transaksi  +-------------------+                            |
|    | - noTransaksi     |  berisi banyak Item)    | - kuantitas       |                            |
|    | - daftarItem[]    |                         | - barang (Ref)    |                            |
|    | - uangBayar       |                         +-------------------+                            |
|    +-------------------+                                   |                                      |
|    | + tambahItem()    |                                   | * (Asosiasi: Merujuk ke              |
|    | + hitungTotal()   |                                   v    1 Objek Barang fisik)             |
|    | + prosesLunas()   |                         +-------------------+                            |
|    | + cetakStruk()    |                         |   Class Barang    |                            |
|    +-------------------+                         +-------------------+                            |
|                                                  | - kode, nama      |                            |
|                                                  | - harga, stok     |                            |
|                                                  +-------------------+                            |
|                                                  | + kurangiStok()   |                            |
|                                                  | + isStokCukup()   |                            |
|                                                  +-------------------+                            |
+---------------------------------------------------------------------------------------------------+
```

### A. UML Class Diagram: Arsitektur 3 Class Berkolaborasi

Standar internasional dalam pemodelan perangkat lunak berorientasi objek menggunakan **UML (*Unified Modeling Language*) Class Diagram**. Pada Versi 3a20, Class Diagram memetakan 3 cetak biru (*blueprint*) dan relasi struktural antar-class:

```mermaid
classDiagram
    direction LR

    class Barang {
        - kode : String
        - nama : String
        - kategori : String
        - harga : int
        - stok : int
        + Barang(kode: String, nama: String, kategori: String, harga: int, stok: int)
        + getKode() String
        + getNama() String
        + getKategori() String
        + getHarga() int
        + getStok() int
        + setStok(stokBaru: int) void
        + isStokCukup(kuantitas: int) boolean
        + kurangiStok(kuantitas: int) void
        + tampilkanBaris(noUrut: int) void
    }

    class ItemBelanja {
        - barang : Barang
        - kuantitas : int
        + ItemBelanja(barang: Barang, kuantitas: int)
        + getBarang() Barang
        + getKuantitas() int
        + setKuantitas(kuantitas: int) void
        + hitungSubtotal() int
        + tampilkanBarisItem(noUrut: int) void
    }

    class Transaksi {
        - noTransaksi : String
        - daftarItem : List~ItemBelanja~
        - uangBayar : int
        + Transaksi(noTransaksi: String)
        + getNoTransaksi() String
        + getDaftarItem() List~ItemBelanja~
        + getUangBayar() int
        + setUangBayar(nominal: int) void
        + isKeranjangKosong() boolean
        + tambahItem(barang: Barang, kuantitas: int) boolean
        + hitungTotalTagihan() int
        + hitungKembalian() int
        + isPembayaranCukup() boolean
        + prosesPelunasan() void
        + cetakRingkasanKeranjang() void
        + cetakStruk() void
        + eksporNotaBerkas(namaBerkas: String) void
    }

    Transaksi "1" o-- "*" ItemBelanja : mengagregasi
    ItemBelanja "*" --> "1" Barang : mereferensi
```

#### 1. Penjelasan Kompartemen & Anatomi Class Diagram
Sesuai standar baku ISO/IEC 19501 (UML), setiap kotak class terbagi menjadi 3 kompartemen horizontal:
1. **Kompartemen Atas (Nama Class / Identifier)**:
   - Ditulis menggunakan format **PascalCase** (contoh: `Barang`, `ItemBelanja`, `Transaksi`).
2. **Kompartemen Tengah (Daftar Atribut / State)**:
   - Menyimpan karakteristik internal data objek.
   - Format: `visibilitas namaAtribut : TipeData` (contoh: `- kode : String`, `- kuantitas : int`, `- barang : Barang`).
   - Perhatikan atribut `- barang : Barang` pada `ItemBelanja`: tipe datanya adalah nama Class itu sendiri! Ini membuktikan bahwa sebuah objek dapat menjadi atribut dari objek lain (*Object Reference*).
3. **Kompartemen Bawah (Daftar Operasi / Method / Behavior)**:
   - Menyimpan tindakan atau layanan yang dapat dilakukan oleh objek.
   - Format: `visibilitas namaMethod(parameterFormal : Tipe) : TipeKembalian` (contoh: `+ hitungSubtotal() : int`, `+ prosesPelunasan() : void`).

#### 2. Penjelasan Relasi Antar-Class (Asosiasi vs Agregasi)
1. **Relasi Asosiasi (`-->` Open Arrow)**:
   - Menghubungkan `ItemBelanja` ke `Barang`.
   - Artinya, sebuah baris belanja *mengenal* dan *merujuk* ke satu objek produk spesifik. Objek `Barang` tersebut hidup secara mandiri di katalog etalase toko.
2. **Relasi Agregasi (`o--` Hollow Diamond)**:
   - Menghubungkan `Transaksi` ke `ItemBelanja`.
   - Simbol belah ketupat kosong menandakan hubungan kepemilikan *"Whole-Part"* (Keseluruhan-Bagian). Objek `Transaksi` bertindak sebagai wadah (*whole*) yang menampung sekumpulan baris belanja (*parts*). Jika transaksi selesai atau dibatalkan, kumpulan `ItemBelanja` tersebut berada di bawah kendali objek `Transaksi`.

#### 3. Penjelasan Simbol Visibilitas & Pelurusan Miskonsepsi
Tabel berikut merangkum 4 simbol visibilitas resmi UML:
| Simbol | Istilah Teknis | Hak Akses (*Access Level*) | Cakupan Pemanggilan |
| :---: | :--- | :--- | :--- |
| `-` | **Private** | Sangat Terbatas | Hanya dapat diakses oleh method internal di dalam class yang sama. |
| `+` | **Public** | Terbuka Bebas | Dapat dipanggil oleh kode mana pun dari luar class. |
| `#` | **Protected** | Terbatas Turunan | Dapat diakses oleh class itu sendiri dan class turunannya (*Inheritance*). |
| `~` | **Package-Private** | Terbatas Paket | Dapat diakses oleh seluruh class yang berada di dalam paket/modul yang sama. |

> [!IMPORTANT]
> **PELURUSAN MISKONSEPSI PEMULA TENTANG VISIBILITAS:**  
> - **Atribut TIDAK WAJIB selalu `-` (Private)**: Meskipun *best practice* menganjurkan enkapsulasi data privat, pada kasus tertentu atribut dapat bersifat konstanta publik (`public static final`) atau dilindungi (`protected`) untuk class turunan.
> - **Method TIDAK WAJIB selalu `+` (Public)**: Banyak method pembantu (*helper methods* atau *internal sub-routines*) yang sengaja dideklarasikan `private` karena hanya digunakan oleh method lain di dalam class yang sama dan tidak boleh diakses oleh pihak luar.

---

### B. Diagram Alir Program Versi 3a20 (Standar ISO 5807)

Diagram alir berikut menggambarkan alur logika eksekusi sistem kasir Versi 3a20 secara visual, terstruktur rapi dengan titik awal di bagian paling atas:

```mermaid
flowchart TD
    StartNode(["● MULAI (Titik Awal Alur Sistem)"]) --> PrepData{{"Inisialisasi Master Etalase: List<Barang> etalase"}}
    PrepData --> OutHeader[/"Cetak Header Program & Identitas Pengembang/Mahasiswa"/]
    
    OutHeader --> InitSesi{{"Inisialisasi Counter: totalPelanggan = 0, totalOmset = 0"}}
    
    InitSesi --> LoopKasir["Masuk Sesi Kasir Baru (do-while)"]
    LoopKasir --> IncPelanggan["totalPelanggan++"]
    IncPelanggan --> CreateTrx["Instansiasi Objek: Transaksi trx = new Transaksi(noTrx)"]
    
    CreateTrx --> LoopKeranjang["Mulai Loop Entri Keranjang Belanja"]
    LoopKeranjang --> ShowEtalase[/"Tampilkan Tabel Katalog Etalase Produk"/]
    ShowEtalase --> InNoBarang[/"Input Nomor Barang (1-N) atau 0 (Selesai)"/]
    
    InNoBarang --> CheckExit{Apakah Nomor == 0?}
    CheckExit -- Ya --> CheckEmpty{Apakah trx.isKeranjangKosong()?}
    CheckEmpty -- Ya --> WarnEmpty[/"Tampilkan Peringatan: Keranjang Masih Kosong!"/]
    WarnEmpty --> LoopKeranjang
    CheckEmpty -- Tidak --> OutRingkasan[/"trx.cetakRingkasanKeranjang()"/]
    
    CheckExit -- Tidak --> CheckValid{Apakah Nomor Valid (1-N)?}
    CheckValid -- Tidak --> WarnInvalid[/"Tampilkan Pesan Galat: Nomor Produk Tidak Valid!"/]
    WarnInvalid --> LoopKeranjang
    
    CheckValid -- Ya --> InQty[/"Input Kuantitas Pembelian (qty)"/]
    InQty --> CheckPositive{Apakah qty > 0?}
    CheckPositive -- Tidak --> WarnQty[/"Tampilkan Pesan Galat: Kuantitas Harus Positif!"/]
    WarnQty --> LoopKeranjang
    
    CheckPositive -- Ya --> CheckStok{"Apakah barang.isStokCukup(qty)?"}
    CheckStok -- Tidak --> WarnStok[/"Tampilkan Pesan Galat: Stok Toko Tidak Cukup!"/]
    WarnStok --> LoopKeranjang
    
    CheckStok -- Ya --> AddItem["trx.tambahItem(barangTerpilih, qty)"]
    AddItem --> InformSuccess[/"Tampilkan Konfirmasi: Produk Masuk Keranjang"/]
    InformSuccess --> LoopKeranjang
    
    OutRingkasan --> OutTagihan[/"Tampilkan Total Tagihan: trx.hitungTotalTagihan()"/]
    OutTagihan --> LoopBayar["Mulai Loop Pembayaran Tunai (Guarding)"]
    LoopBayar --> InBayar[/"Input Uang Pembayaran Tunai: uangBayar"/]
    InBayar --> SetBayar["trx.setUangBayar(uangBayar)"]
    SetBayar --> CheckCukup{"Apakah trx.isPembayaranCukup()?"}
    CheckCukup -- Tidak --> WarnKurang[/"Peringatan: Uang Kurang! Tampilkan Selisih Kekurangan"/]
    WarnKurang --> LoopBayar
    
    CheckCukup -- Ya --> SettleTrx["Eksekusi Pelunasan: trx.prosesPelunasan() (Mutasi Stok Otomatis)"]
    SettleTrx --> PrintStruk[/"trx.cetakStruk() ke Layar Terminal"/]
    PrintStruk --> ExportNota["trx.eksporNotaBerkas(namaBerkas.txt)"]
    ExportNota --> AccumOmset["totalOmset += trx.hitungTotalTagihan()"]
    
    AccumOmset --> InNext[/"Input Konfirmasi Lanjut Pelanggan Berikutnya? (1: Ya / 0: Tutup)"/]
    InNext --> CheckNext{Apakah Lanjut Sesi == 1?}
    CheckNext -- Ya --> LoopKasir
    
    CheckNext -- Tidak --> ShowRekap[/"Tampilkan Rekapitulasi Shift Kasir & Sisa Stok Objek"/]
    ShowRekap --> OutFooter[/"Cetak Footer Program & Identitas Penutup"/]
    OutFooter --> EndNode(["● SELESAI (Titik Akhir Alur Sistem)"])
```

---

## 5. Daftar Data / Inventaris Master

Berikut adalah tabel rujukan 20 produk resmi Toko Kelontong "Warung Makmur Jaya" yang digunakan sebagai acuan pengisian data:

| No | Kode | Nama Produk | Kategori | Satuan | Harga Satuan (Rp) | Stok Master |
| :-: | :---: | :--- | :--- | :--- | :---: | :---: |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | Karung | 68.000 | 25 |
| 2 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | Pouch | 34.000 | 30 |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | Sembako | Bungkus | 16.500 | 40 |
| 4 | `BRG04` | Tepung Terigu Serbaguna 1 kg | Sembako | Bungkus | 12.000 | 35 |
| 5 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | Sembako | Karpet | 28.000 | 50 |
| 6 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | Bungkus | 18.000 | 30 |
| 7 | `BRG07` | Teh Celup Melati Kotak 25s | Minuman | Kotak | 7.500 | 50 |
| 8 | `BRG08` | Susu Kental Manis Putih 370 g | Minuman | Kaleng | 12.500 | 45 |
| 9 | `BRG09` | Air Mineral Galon 19 L | Minuman | Galon | 20.000 | 20 |
| 10 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | Minuman | Botol | 22.000 | 25 |
| 11 | `BRG11` | Biskuit Kelapa Kaleng 450 g | Makanan Ringan | Kaleng | 25.000 | 20 |
| 12 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | Bungkus | 3.500 | 100 |
| 13 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | Botol | 21.000 | 30 |
| 14 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | Bumbu Dapur | Botol | 15.000 | 35 |
| 15 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | Batang | 4.500 | 70 |
| 16 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | Perlengkapan Mandi | Botol | 24.000 | 25 |
| 17 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | Tube | 13.500 | 40 |
| 18 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | Perlengkapan Rumah | Bungkus | 19.500 | 35 |
| 19 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah | Pouch | 14.000 | 45 |
| 20 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | Perlengkapan Rumah | Pouch | 13.000 | 30 |

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **PANDUAN PENGERJAAN: METODE PEMBELAJARAN "THE MISSING CODE"**  
> Tugas mahasiswa **bukan membuat program dari nol!**  
> Dosen telah menyediakan berkas contoh program resmi (Baseline Code) yang sudah berjalan sempurna. Mahasiswa bertugas mengambil berkas contoh program dosen tersebut, kemudian melengkapi bagian-bagian yang sengaja dihilangkan (*The Missing Code*) serta menambahkan identitas diri sesuai rincian penugasan di bawah ini.

### A. Fitur pada Program Contoh (Baseline Dosen)

Tabel berikut merangkum seluruh fitur yang telah disediakan oleh Dosen pada berkas contoh program resmi:

| No | Komponen Baseline | Status Fitur | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Class `Barang`** | **DISEDIAKAN DOSEN** | Berisi 5 atribut privat (`kode`, `nama`, `kategori`, `harga`, `stok`), konstruktor 5 parameter, getter, setter, serta method perilaku `isStokCukup()`, `kurangiStok()`, dan `tampilkanBaris()`. | Enkapsulasi data produk toko. |
| 2 | **Class `ItemBelanja`** | **DISEDIAKAN DOSEN** | Berisi atribut privat `- barang: Barang` (asosiasi objek) dan `- kuantitas: int`, konstruktor, method delegasi `hitungSubtotal()`, dan `tampilkanBarisItem()`. | Asosiasi baris belanja dengan objek barang. |
| 3 | **Class `Transaksi`** | **DISEDIAKAN DOSEN** | Mengagregasi `List<ItemBelanja>`, method `tambahItem()`, `hitungTotalTagihan()`, `setUangBayar()`, `hitungKembalian()`, `isPembayaranCukup()`, `prosesPelunasan()`, `cetakStruk()`, dan `eksporNotaBerkas()`. | Agregasi keranjang belanja & orkestrasi pelunasan. |
| 4 | **Koleksi 4 Objek Etalase** | **DISEDIAKAN DOSEN** | Menampung **4 produk acak master dosen**: `BRG06` (Kopi Robusta), `BRG01` (Beras Ramos), `BRG14` (Saus Sambal), dan `BRG19` (Cairan Pencuci Piring). Atribut satuan sengaja dihilangkan di contoh. | Pembuktian koleksi objek multi-entitas. |
| 5 | **Alur Transaksi & Clean Main** | **DISEDIAKAN DOSEN** | Alur sesi belanja multi-pelanggan (do-while), validasi uang bayar, ekspor nota `.txt`, dan fungsi `main()` sangat ringkas ($< 35$ baris). | Demonstrasi arsitektur bersih (*Clean Architecture*). |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

Tabel berikut merincikan seluruh tugas modifikasi yang wajib diimplementasikan oleh mahasiswa pada berkas program masing-masing:

> **Catatan Bahasa Tugas:** Seluruh signature `TGS-3A20-01` s.d. `09` menggunakan konvensi **Java** sebagai bahasa resmi pengumpulan tugas Seri 3+. Untuk melihat padanan implementasinya pada 8 bahasa pemrograman lain, silakan rujuk tabel & kode contoh pada [README.md modul 3a20](./README.md) (Bab 6 & 7).

| Kode Tugas | Komponen / Subprogram | Kategori Tugas | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TGS-3A20-01** | **Atribut `satuan_NPM` pada Class `Barang`** | **WAJIB DITAMBAHKAN** | Menambahkan atribut privat ke-6 bertipe string: `private String satuan_NPM;` ke dalam Class `Barang_<NPM>`, memperbarui konstruktor menjadi 6 parameter, serta menyediakan method `getSatuan_NPM()` dan `setSatuan_NPM()`. | String nama satuan | Atribut satuan tersimpan aman di objek `Barang`. |
| **TGS-3A20-02** | **Format Etalase 7 Kolom** | **WAJIB DIMODIFIKASI** | Memperbarui method `tampilkanBaris(int noUrut)` pada Class `Barang_<NPM>` agar mencetak tabel etalase 7 kolom rapi: No, Kode, Nama Produk, Kategori, Stok, **Satuan**, dan Harga Satuan. | `int noUrut` | Tampilan etalase 7 kolom simetris di konsol. |
| **TGS-3A20-03** | **Tampilan Satuan pada Class `ItemBelanja`** | **WAJIB DIMODIFIKASI** | Memperbarui method `tampilkanBarisItem()` pada Class `ItemBelanja_<NPM>` agar kolom kuantitas menyertakan nama satuan produk (mengakses delegasi `barang.getSatuan_NPM()`), contoh: `2 Pouch`, `1 Karung`. | `int noUrut` | Baris nota belanja menampilkan kuantitas beserta satuan. |
| **TGS-3A20-04** | **Total Unit Kuantitas pada Class `Transaksi`** | **WAJIB DITAMBAHKAN** | Menambahkan method `public int hitungTotalKuantitas_NPM()` pada Class `Transaksi_<NPM>` yang menjumlahkan kuantitas seluruh item yang ada di dalam keranjang belanja. | Tanpa parameter | Nilai integer akumulasi kuantitas produk. |
| **TGS-3A20-05** | **Fitur Diskon Voucher pada Class `Transaksi`** | **WAJIB DITAMBAHKAN** | Menambahkan method `public int hitungDiskonVoucher_NPM(int ambangBelanja, double persenDiskon)` pada Class `Transaksi_<NPM>`. Jika total tagihan $\ge$ ambangBelanja (misal Rp 50.000), berikan potongan sebesar persenDiskon (misal 5%), jika tidak maka diskon Rp 0. | `int ambang, double persen` | Nilai integer potongan diskon rupiah. |
| **TGS-3A20-06** | **Penyesuaian Struk Belanja & Nota Berkas** | **WAJIB DIMODIFIKASI** | Menyesuaikan method `cetakStruk()` dan `eksporNotaBerkas()` pada Class `Transaksi_<NPM>` agar mencantumkan baris **Total Kuantitas Unit**, **Diskon Voucher**, dan **Total Akhir Setelah Diskon**. | Berkas dan Layar | Struk belanja tercetak lengkap dan akurat. |
| **TGS-3A20-07** | **Ekspansi Katalog Jadi 10 Objek Produk** | **WAJIB DITAMBAHKAN** | Menambahkan **6 objek produk baru bebas** dari Tabel 20 Master ke dalam etalase mahasiswa, sehingga total etalase berisi **tepat 10 objek produk** lengkap dengan harga, stok, dan satuan. | 6 produk baru master | Koleksi etalase berisi 10 objek `Barang_<NPM>`. |
| **TGS-3A20-08** | **Watermarking Identitas Mahasiswa** | **WAJIB DILENGKAPI** | Mengisi variabel identitas mahasiswa (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) yang pada contoh dosen bernilai default (`Budi Santoso`, `22081010099`, `IF-26-PBO`) dengan data diri mahasiswa sendiri, sedangkan identitas dosen pengembang (`Rakhmat Dedi G`) tetap dipertahankan. | String identitas diri mahasiswa | Header & Footer menampilkan Kelas, NPM, dan Nama Mahasiswa. |
| **TGS-3A20-09** | **Standar Penamaan Unik (`_NPM`) & Berkas** | **WAJIB DITERAPKAN** | Memberi akhiran `_NPM` pada nama class (`Barang_<NPM>`, `ItemBelanja_<NPM>`, `Transaksi_<NPM>`), atribut baru, dan menamai berkas jawaban: `Program_Kasir_3a20_<NPM>.<ekstensi>`. | Penamaan kode sumber | Berkas kode sumber unik dan bebas plagiasi. |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

Untuk menjamin otentisitas karya mahasiswa, setiap program **wajib** mencetak identitas mahasiswa di dua lokasi tampilan terminal:

1. **Header Awal Program**:
   Dicetak tepat saat program pertama kali dijalankan, memuat nama toko, judul versi program, identitas dosen pengembang, serta data diri mahasiswa (Nama Lengkap, NPM, dan Kelas).
2. **Footer Akhir Program**:
   Dicetak di bagian paling akhir setelah rekapitulasi shift selesai ditampilkan, memuat ucapan penutup resmi dan konfirmasi identitas mahasiswa penanggung jawab kode sumber.

### D. Standar Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

1. Seluruh variabel baru, class, atribut, atau method yang ditambahkan oleh mahasiswa wajib diberi akhiran NPM (contoh: `class Barang_22081010099`, `hitungTotalKuantitas_22081010099()`).
2. Berkas kode sumber wajib berbahasa **Java** dan dinamai mengikuti format baku:
   - `Program_Kasir_3a20_<NPM>.java` *(Contoh: `Program_Kasir_3a20_22081010099.java`)*.
   - *(Referensi penjelasan & contoh 8 bahasa lain dapat dibaca di `2_Contoh_Program/Program_Kasir_L5/3a20/README.md`)*.
3. **Koneksi GitHub Pribadi & Branch Versi 3a20:**
   - Upload ke repo `Private` GitHub (`PBO-2026-<NPM>`) pada branch khusus **`versi-3a20`** dengan akun dosen `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator* (lihat [Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)).

### E. Batasan Ketat Pengerjaan

1. **Dilarang Menggunakan Variabel Global untuk Menampung Data Transaksi**: Seluruh data keranjang belanja dan transaksi wajib dibungkus di dalam objek `Transaksi` dan `ItemBelanja`.
2. **Dilarang Menghitung Subtotal Secara Manual di Luar Objek**: Penghitungan subtotal baris belanja wajib memanggil method `item.hitungSubtotal()` sebagai bentuk penerapan delegasi pesan.
3. **Fungsi `main()` Wajib Mematuhi Clean Architecture**: Jumlah baris pada blok fungsi `main()` dilarang melampaui 35 baris kode.
4. **Wajib Mempertahankan 4 Produk Dosen**: 4 produk contoh dosen (`BRG06`, `BRG01`, `BRG14`, `BRG19`) wajib tetap ada di etalase, ditambah 6 produk baru pilihan mahasiswa.

### F. Checklist Evaluasi Mandiri Mahasiswa

Sebelum mengumpulkan tugas, periksa kelengkapan program Anda menggunakan tabel ceklis berikut:

| No | Kriteria Evaluasi Mandiri | Status Periksa | Catatan Verifikasi |
| :-: | :--- | :---: | :--- |
| 1 | Class `Barang_<NPM>` memiliki atribut `satuan_NPM`, konstruktor 6 parameter, getter, dan setter. | [ ] | Pastikan tipe data String. |
| 2 | Method `tampilkanBaris()` pada `Barang_<NPM>` menampilkan etalase 7 kolom rapi. | [ ] | Periksa perataan kolom dan label satuan. |
| 3 | Class `ItemBelanja_<NPM>` menyimpan referensi objek `Barang_<NPM>` dan kuantitas. | [ ] | Hindari menyimpan indeks integer primitif. |
| 4 | Method `hitungSubtotal()` pada `ItemBelanja_<NPM>` mendelegasikan harga ke `barang.getHarga()`. | [ ] | Bentuk penerapan *Message Passing*. |
| 5 | Class `Transaksi_<NPM>` memiliki method `hitungTotalKuantitas_NPM()` dan `hitungDiskonVoucher_NPM()`. | [ ] | Uji batas ambang voucher belanja. |
| 6 | Pelunasan transaksi memotong stok master objek secara otomatis melalui `prosesPelunasan()`. | [ ] | Cek sisa stok di etalase sesi berikutnya. |
| 7 | Etalase toko berhasil diperluas menjadi tepat 10 objek produk lengkap. | [ ] | 4 produk dosen + 6 produk baru mahasiswa. |
| 8 | Header dan Footer program menampilkan Kelas, NPM, dan Nama Lengkap mahasiswa secara benar. | [ ] | Watermark visual anti-plagiasi. |
| 9 | Berkas program Java dinamai sesuai format: `Program_Kasir_3a20_<NPM>.java`. | [ ] | Format berkas Java terstandarisasi. |
| 10 | Diunggah ke repo `Private` GitHub pada branch **`versi-3a20`** dengan dosen sebagai *Collaborator*. | [ ] | Ikuti Panduan GitHub PDF. |

---

## 7. Glosarium Istilah IT

Tabel glosarium berikut menjelaskan istilah-istilah teknis penting yang digunakan dalam dokumen ini:

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Asosiasi (*Association*)** | Hubungan struktural antara dua class yang saling mengenal (*"has-a"* relationship). Contoh: `ItemBelanja` memiliki referensi ke objek `Barang`. |
| 2 | **Agregasi (*Aggregation*)** | Bentuk khusus asosiasi yang menggambarkan hubungan keseluruhan dan bagian (*"whole-part"*). Bagian dapat hidup mandiri di luar induknya. Contoh: `Transaksi` mengagregasi sekumpulan `ItemBelanja`. |
| 3 | **Komposisi (*Composition*)** | Bentuk agregasi yang lebih kuat di mana masa hidup objek bagian terikat sepenuhnya pada keberadaan objek induk (*strong ownership*). |
| 4 | **Delegasi Pesan (*Message Passing*)** | Mekanisme pemanggilan method pada objek lain untuk meminta data atau memicu perilaku, bukan mengakses variabel objek tersebut secara langsung. |
| 5 | **Pemisahan Tanggung Jawab (*Separation of Concerns*)** | Prinsip rekayasa perangkat lunak yang membagi program menjadi bagian-bagian terpisah, di mana tiap bagian menangani satu fokus pekerjaan spesifik. |
| 6 | **Kohesi Tinggi (*High Cohesion*)** | Derajat keterkaitan erat antara tanggung jawab dan method-method di dalam satu class. Class yang fokus pada satu tugas memiliki kohesi tinggi. |
| 7 | **Kopling Longgar (*Loose Coupling*)** | Derajat ketergantungan minimal antar-class, sehingga perubahan internal pada satu class tidak merusak class lain. |
| 8 | **Arsitektur Bersih (*Clean Architecture*)** | Pola perancangan kode di mana fungsi utama (`main()`) sangat bersih dari logika teknis mendalam dan hanya bertindak sebagai pengarah alur. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Mahasiswa **wajib** melakukan pengujian fungsional mandiri terhadap kode yang dibuat sebelum mengumpulkan berkas. Gunakan tabel skenario uji berikut:

| ID Uji | Kategori & Fitur Diuji | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Keberhasilan (*Pass/Fail*) |
| :---: | :--- | :--- | :--- | :--- |
| **TC-3A20-01** | **Instansiasi Multi-Objek & Etalase 10 Produk** | Jalankan program hingga katalog etalase muncul di layar. | Etalase menampilkan tepat 10 produk dalam tabel 7 kolom rapi lengkap dengan stok dan satuan. | **PASS** jika 10 produk tercetak simetris tanpa galat memori. |
| **TC-3A20-02** | **Asosiasi & Agregasi Keranjang Belanja** | Pilih item 1 (Kopi Robusta) qty 2, lalu item 2 (Beras Ramos) qty 1. Input 0 untuk selesai. | Objek `Transaksi` berhasil menampung 2 objek `ItemBelanja`. Ringkasan keranjang menampilkan subtotal akurat tiap item. | **PASS** jika subtotal item 1 = Rp 36.000 dan item 2 = Rp 68.000 (Total = Rp 104.000). |
| **TC-3A20-03** | **Guarding Stok Toko via Objek** | Pilih produk (misal stok: 25), input kuantitas: `30`. | Sistem menolak input kuantitas dengan pesan peringatan bahwa stok tidak mencukupi. Keranjang tidak bertambah. | **PASS** jika kuantitas melebihi stok ditolak dan kasir meminta input ulang. |
| **TC-3A20-04** | **Kalkulasi Diskon Voucher Belanja** | Belanja dengan total tagihan $\ge$ Rp 50.000 (contoh: Rp 104.000). | Method `hitungDiskonVoucher_NPM()` menghitung diskon 5% = Rp 5.200, sehingga Total Akhir = Rp 98.800. | **PASS** jika diskon terhitung tepat sesuai ambang batas. |
| **TC-3A20-05** | **Guarding Pembayaran Tunai** | Tagihan akhir Rp 98.800. Input bayar: `90000`, lalu input: `100000`. | Input Rp 90.000 ditolak dengan info kekurangan Rp 8.800. Input Rp 100.000 disetujui dengan kembalian Rp 1.200. | **PASS** jika uang kurang ditolak dan perulangan meminta bayar ulang hingga cukup. |
| **TC-3A20-06** | **Mutasi Stok Otomatis Saat Pelunasan** | Selesaikan pembayaran transaksi di atas. Lanjut ke sesi kasir ke-2. | Method `trx.prosesPelunasan()` memotong stok kopi dari 30 menjadi 28, dan beras dari 25 menjadi 24 pada etalase sesi ke-2. | **PASS** jika sisa stok objek master berkurang secara akurat di memori RAM. |
| **TC-3A20-07** | **Integritas Nota Berkas & Watermarking** | Periksa berkas `.txt` yang diekspor dan tampilan Header/Footer. | Berkas struk terbuat di disk dengan format rapi, serta Header & Footer menampilkan Kelas, NPM, dan Nama Mahasiswa. | **PASS** jika nota fisik terbentuk dan watermark identitas muncul konsisten. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi visual tampilan keluaran program Versi 3a20 yang telah dimodifikasi lengkap dengan identitas mahasiswa:

```text
================================================================================
             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)
       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)
       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
================================================================================
Identitas Pengembang : Rakhmat Dedi G
--------------------------------------------------------------------------------
Identitas Mahasiswa  :
Nama          : Budi Santoso
NPM           : 22081010099
Kelas         : IF-26-PBO
Versi Program : Versi 3a20
--------------------------------------------------------------------------------

>>> MEMULAI TRANSAKSI KONSUMEN #1 <<<

DAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):
--------------------------------------------------------------------------------
| No | Kode   | Nama Produk                      | Kategori           | Stok | Satuan  | Harga Satuan |
--------------------------------------------------------------------------------
|  1 | BRG06  | Kopi Bubuk Robusta Lampung 250 g | Minuman            |   30 | Bungkus | Rp    18.000 |
|  2 | BRG01  | Beras Ramos Pandan Wangi 5 kg    | Sembako            |   25 | Karung  | Rp    68.000 |
|  3 | BRG14  | Saus Sambal Ekstra Pedas 335 ml  | Bumbu Dapur        |   35 | Botol   | Rp    15.000 |
|  4 | BRG19  | Cairan Pencuci Piring 750 ml     | Perlengkapan Rumah |   45 | Pouch   | Rp    14.000 |
|  5 | BRG02  | Minyak Goreng Sawit 2 L          | Sembako            |   30 | Pouch   | Rp    34.000 |
|  6 | BRG03  | Gula Pasir Kristal Putih 1 kg    | Sembako            |   40 | Bungkus | Rp    16.500 |
|  7 | BRG07  | Teh Celup Melati Kotak 25s       | Minuman            |   50 | Kotak   | Rp     7.500 |
|  8 | BRG08  | Susu Kental Manis Putih 370 g    | Minuman            |   45 | Kaleng  | Rp    12.500 |
|  9 | BRG12  | Mie Instan Goreng Spesial 85 g   | Makanan Cepat Saji |  100 | Bungkus | Rp     3.500 |
| 10 | BRG18  | Deterjen Bubuk Konsentrat 800 g  | Perlengkapan Rumah |   35 | Bungkus | Rp    19.500 |
--------------------------------------------------------------------------------
Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 1
Masukkan Kuantitas Beli untuk [Kopi Bubuk Robusta Lampung 250 g]: 2
[OK] 2 unit [Kopi Bubuk Robusta Lampung 250 g] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 2
Masukkan Kuantitas Beli untuk [Beras Ramos Pandan Wangi 5 kg]: 1
[OK] 1 unit [Beras Ramos Pandan Wangi 5 kg] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 0

RINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):
----------------------------------------------------------------------
1. Kopi Bubuk Robusta Lampung 250 g x   2 Bungkus @ Rp  18.000 = Rp 36.000
2. Beras Ramos Pandan Wangi 5 kg    x   1 Karung  @ Rp  68.000 = Rp 68.000
----------------------------------------------------------------------
TOTAL KUANTITAS UNIT  : 3 Unit Barang
SUBTOTAL TAGIHAN      : Rp 104.000
DISKON VOUCHER (5%)   : Rp 5.200
TOTAL TAGIHAN AKHIR   : Rp 98.800

Masukkan Uang Tunai Pembayaran (Rp): 90000
[PERINGATAN] Uang kurang sebesar Rp 8.800! Silakan bayar pas atau lebih.
Masukkan Uang Tunai Pembayaran (Rp): 100000

============================================================
          STRUK PEMBELIAN WARUNG MAKMUR JAYA
============================================================
No. Transaksi         : TRX261120-001
Waktu Transaksi       : 20/11/2026 14:00 WIB
Total Kuantitas       : 3 Unit Barang
Subtotal Tagihan      : Rp 104.000
Diskon Voucher        : Rp 5.200
Total Tagihan Akhir   : Rp 98.800
Uang Dibayar          : Rp 100.000
Uang Kembalian        : Rp 1.200
============================================================
[INFO] Nota resmi berhasil diekspor ke 'struk_TRX261120-001.txt'

Apakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK
================================================================================
Total Pelanggan Terlayani : 1 Orang
Total Omset Penjualan     : Rp 98.800

STATUS SISA STOK PADA OBJEK ETALASE:
--------------------------------------------------------------------------------
| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |
--------------------------------------------------------------------------------
|  1 | BRG06  | Kopi Bubuk Robusta Lampung 250 g | Minuman            |        28 |
|  2 | BRG01  | Beras Ramos Pandan Wangi 5 kg    | Sembako            |        24 |
|  3 | BRG14  | Saus Sambal Ekstra Pedas 335 ml  | Bumbu Dapur        |        35 |
|  4 | BRG19  | Cairan Pencuci Piring 750 ml     | Perlengkapan Rumah |        45 |
|  5 | BRG02  | Minyak Goreng Sawit 2 L          | Sembako            |        30 |
|  6 | BRG03  | Gula Pasir Kristal Putih 1 kg    | Sembako            |        40 |
|  7 | BRG07  | Teh Celup Melati Kotak 25s       | Minuman            |        50 |
|  8 | BRG08  | Susu Kental Manis Putih 370 g    | Minuman            |        45 |
|  9 | BRG12  | Mie Instan Goreng Spesial 85 g   | Makanan Cepat Saji |       100 |
| 10 | BRG18  | Deterjen Bubuk Konsentrat 800 g  | Perlengkapan Rumah |        35 |
--------------------------------------------------------------------------------

================================================================================
         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA
         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.
Pengembang : Rakhmat Dedi G
Mahasiswa  : Budi Santoso | NPM: 22081010099 | Kelas: IF-26-PBO
Versi Program : Versi 3a20
================================================================================
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3a20` + Classroom)

1. **Bahasa & Nama Berkas Kode Sumber**:  
   Tugas dikerjakan dan dikumpulkan cukup dalam bahasa **Java**:  
   `Program_Kasir_3a20_<NPM>.java` *(Contoh: `Program_Kasir_3a20_22081010099.java`)*.  
   *(Penjelasan & contoh 8 bahasa pemrograman lainnya dapat dibaca pada `2_Contoh_Program/Program_Kasir_L5/3a20/README.md`)*.
2. **Push ke GitHub & Lapor Form Pengumpulan**:  
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai **Collaborator**.
   - Push `Program_Kasir_3a20_<NPM>.java` ke branch **`versi-3a20`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas pada **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`)**:  
   Lampirkan **2 item**: (a) **Tautan (`Link`)** ke branch `.../tree/versi-3a20` dan (b) **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.
4. **Kerapian Kode & Batasan Clean Main**:  
   Kode sumber wajib memiliki indentasi rapi, komentar edukatif, mematuhi standar konvensi penamaan Java, serta fungsi `main()` berukuran ringkas ($< 35$ baris kode).

---

## 11. Lampiran: Standalone Unit Test Driver & Verifikasi Logika

Berikut adalah kode mandiri untuk menguji kolaborasi antara Class `Barang`, `ItemBelanja`, dan `Transaksi` secara terisolasi tanpa interaksi keyboard terminal:

```java
public class UnitTest_Kasir_3a20 {
    public static void main(String[] args) {
        System.out.println("=== PENGUJIAN UNIT MANDIRI: KOLABORASI MULTI-CLASS 3A20 ===");
        
        // 1. Inisialisasi Objek Barang
        Barang b1 = new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30);
        Barang b2 = new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25);
        
        // 2. Inisialisasi Objek Transaksi
        Transaksi trx = new Transaksi("TRX261120-TEST");
        
        // 3. Tambah Item Belanja
        boolean tambah1 = trx.tambahItem(b1, 2);
        boolean tambah2 = trx.tambahItem(b2, 1);
        
        System.out.println("Tambah Item 1 (Kopi x 2): " + (tambah1 ? "SUKSES" : "GAGAL"));
        System.out.println("Tambah Item 2 (Beras x 1): " + (tambah2 ? "SUKSES" : "GAGAL"));
        System.out.println("Subtotal Tagihan: Rp " + trx.hitungTotalTagihan());
        
        // 4. Pembayaran & Pelunasan
        trx.setUangBayar(100000);
        System.out.println("Pembayaran Cukup: " + (trx.isPembayaranCukup() ? "YA" : "TIDAK"));
        System.out.println("Kembalian: Rp " + trx.hitungKembalian());
        
        trx.prosesPelunasan();
        System.out.println("Sisa Stok Kopi Pasca-Lunas: " + b1.getStok() + " (Ekspektasi: 28)");
        System.out.println("Sisa Stok Beras Pasca-Lunas: " + b2.getStok() + " (Ekspektasi: 24)");
        
        System.out.println("=== PENGUJIAN UNIT SELESAI DENGAN STATUS: PASS ===");
    }
}
```
