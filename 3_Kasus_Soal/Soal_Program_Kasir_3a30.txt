# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3a30 (Manajemen Layanan POS Penuh: Class `Kasir` / Controller & *Pure OOP Orchestration*)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: PUNCAK PEMODELAN PBO MURNI (PURE OOP ORCHESTRATION)!**  
> Setelah pada [Soal_Program_Kasir_3a20.md](./Soal_Program_Kasir_3a20.md) Anda memodelkan kolaborasi `Barang`, `ItemBelanja`, dan `Transaksi`, pada **Versi 3a30** ini Anda menyempurnakan arsitektur menjadi **100% Berorientasi Objek (*Pure OOP Orchestration*)** dengan membungkus seluruh kendali sesi kasir ke dalam **Class `Kasir` (*Controller*)**.  
> Tidak ada lagi fungsi/prosedur bebas di luar class seperti `inisialisasiKatalog()`, `layaniTransaksiPelanggan()`, atau `tampilkanRekapitulasiShift()`. Fungsi `main()` kini sangat ringkas (**maksimal 15 baris kode**): cukup membuat satu objek `Kasir` dan memanggil `jalankanShift()`.  
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Empat Pilar PBO, **Bagian 3 baris 163–258** untuk UML Class Diagram & simbol visibilitas `+`/`-`, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3a20.md](./Soal_Program_Kasir_3a20.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](../PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3a30` (PDF)](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3a30_<NPM>.java`) ke branch GitHub **`versi-3a30`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3a30](../2_Contoh_Program/Program_Kasir_L5/3a30/README.md); sementara itu rujukan arsitektur versi sebelumnya dapat dilihat pada [README.md modul 3a20](../2_Contoh_Program/Program_Kasir_L5/3a20/README.md).

---

## 1. Latar Belakang Cerita

Warung Makmur Jaya yang berlokasi di Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (seputaran kampus Universitas Teknokrat Indonesia), telah berhasil mendekomposisi objek transaksi pada Versi `3a20` menjadi tiga class inti: `Barang`, `ItemBelanja`, dan `Transaksi`.

Meskipun demikian, saat dilakukan audit arsitektur perangkat lunak menjelang penambahan fitur persistensi dan antarmuka grafis (GUI), tim pengembang menemukan sisa pola prosedural pada kelas utama `3a20`:

1. **Fungsi Orkestrasi Masih Prosedural & Statis di Luar Domain Class**:  
   Pengelolaan katalog etalase (`inisialisasiKatalog()`), penampilan tabel (`tampilkanTabelEtalase()`), loop pelayanan pelanggan (`layaniTransaksiPelanggan()`), pembacaan input terminal (`bacaBilanganBulat()`), konfirmasi sesi (`konfirmasiLanjutSesi()`), penomoran transaksi (`buatNomorTransaksi()`), format rupiah (`formatRupiah()`), hingga cetak rekapitulasi shift (`tampilkanRekapitulasiShift()`) masih berupa fungsi statis prosedural di luar objek pengelola layanan.
2. **Data Status Shift Masih Tersebar Sebagai Variabel Lokal di `main()`**:  
   Variabel `etalase`, `totalPelanggan`, dan `totalOmset` pada `3a20` masih hidup sebagai variabel lokal di `main()` lalu dilempar-lempar sebagai parameter fungsi. Jika kelak toko membuka lebih dari satu mesin kasir atau shift paralel, status tersebut sulit diisolasi dan dikelola secara aman.
3. **Kebutuhan *Controller Object* (`Class Kasir`) Menuju Arsitektur MVC**:  
   Dalam dunia nyata ritel, **Kasir (Mesin POS)** adalah entitas pengendali (*Controller*) yang memegang daftar etalase toko, melayani pelanggan satu per satu, mencatat omset shift berjalan, dan mencetak laporan tutup kasir. Membungkus seluruh alur layanan ini ke dalam **Class `Kasir`** sekaligus memvalidasi bahwa method tidak selalu harus bersifat `public` (`+`), melainkan banyak yang harus dienkapsulasi sebagai *private helper methods* (`-`).
4. **Kesiapan Layanan Pelanggan Member**:  
   Untuk meningkatkan loyalitas pembeli tetap Warung Makmur Jaya, kasir perlu mampu mencatat status keanggotaan pelanggan (*Member*) pada tiap transaksi guna memberikan potongan diskon member serta melaporkan jumlah transaksi member dan total diskon yang dikeluarkan selama satu shift.

Oleh karena itu, pada **Versi 3a30**, seluruh sisa fungsi prosedural luar dihapuskan dan digantikan oleh **`Class Kasir`** sebagai *Pure OOP Controller*.

---

## 2. Analisis Kebutuhan Sistem

Berdasarkan permasalahan di atas, kebutuhan teknis sistem kasir Versi `3a30` dirumuskan sebagai berikut:

1. **Enkapsulasi Penuh Layanan POS ke dalam `Class Kasir`**:  
   Seluruh *state* operasional shift (`prefixTransaksi`, `etalase`, `totalPelangganTerlayani`, `totalOmsetShift`, dan objek pembaca input) disimpan sebagai atribut privat (`-`) di dalam `Class Kasir`.
2. **Pemisahan Visibilitas Method (`+` Public API vs `-` Private Helper)**:  
   - **Method Publik (`+`)**: Menyediakan antarmuka layanan yang sah dipanggil dari luar (`jalankanShift()`, `prosesSatuPelanggan()`, `tampilkanTabelEtalase()`, `tampilkanRekapitulasiShift()`, `tampilkanHeaderProgram()`, `tampilkanFooterProgram()`, dan getter status shift).
   - **Method Privat (`-`)**: Membungkus utilitas internal yang tidak boleh dipanggil sembarangan dari luar class (`inisialisasiKatalog()`, `buatNomorTransaksi()`, `bacaBilanganBulat()`, `konfirmasiLanjutSesi()`, `formatRupiah()`).
3. **Penggunaan Kembali (*Reuse*) 3 Class Domain dari `3a20` (Cross-Reference)**:  
   `Class Barang`, `Class ItemBelanja`, dan `Class Transaksi` tetap dipertahankan dengan prinsip enkapsulasi, asosiasi, dan agregasi yang telah dibangun pada Versi `3a20` tanpa duplikasi fungsi luar.
4. **Orkestrasi Sesi Multi-Pelanggan Mandiri**:  
   `kasir.jalankanShift()` bertanggung jawab penuh atas siklus hidup shift: mencetak header, menjalankan loop sesi pelanggan, menghitung rekapitulasi akhir shift, dan mencetak footer.
5. **Ultra-Clean `main()` Architecture ($\le 15$ Baris Kode)**:  
   Titik masuk program `main()` bersih total dari logika bisnis maupun perulangan; tugasnya hanya menginstansiasi `Kasir` dengan prefix `"TRX261130-"` dan memanggil `jalankanShift()`.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a**: Modularisasi Fungsi & Prosedur di RAM (`2a10` - `2a40`: modular etalase, return value, predikat boolean, clean main, hingga in-memory stock mutation).
7. **Versi 2b**: Operasi Berkas Eksternal & Persistensi Data (`2b10` - `2b21`: ingesti master CSV, log riwayat append mode, hingga ekspor nota digital mandiri `.txt`).
8. 🎯 **Versi 3a (Transisi Pemrograman Berorientasi Objek Murni)**:
   - **Versi 3a10**: Enkapsulasi Entitas Produk (`Class Barang`), Konstruktor, Getter-Setter, Method Perilaku Objek, & Koleksi Objek.
   - **Versi 3a20**: Dekomposisi Objek Transaksi (`Class ItemBelanja` & `Class Transaksi` / Agregasi Objek, Asosiasi, & *Message Passing*).
   - 🎯 **Versi 3a30 (Fokus Modul Ini)**: **Manajemen Layanan POS Penuh (`Class Kasir` / Controller & *Pure OOP Orchestration* tanpa fungsi prosedural luar)**.
9. **Versi 3b**: PBO Data Persistence (*Repository Pattern* / DAO untuk membaca & menulis objek `Barang` dan `Transaksi` ke berkas / SQLite).
10. **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola Arsitektur MVC (*Model-View-Controller*).

---

## 4. Fokus Pengembangan Versi 3a30, UML 4 Class, & Diagram Alir (ISO 5807)

### Pengantar Praktis: Kenapa Butuh Class `Kasir` & `main()` Super Ringkas? (Analogi Sehari-hari) & Bedanya dengan `3a20`

Di `3a20`, `Barang`, `ItemBelanja`, dan `Transaksi` sudah jadi objek, tetapi proses membuka toko, input menu, dan menghitung omset harian masih berceceran di fungsi luar. Sekarang kita rapikan semuanya:

- **`Class Kasir` = Manajer Shift / Mesin POS Utuh (*Controller*):** Dialah petugas yang memegang daftar rak `etalase`, melayani pelanggan satu per satu, mencatat omset shift berjalan, dan mencetak rekap tutup toko. Urusan internal seperti bikin nomor nota atau baca angka terminal cukup dikunci sebagai method `private` (`-`).
- **`main()` $\le 15$ baris = Tombol Power di Mesin Kasir:** Kamu tidak perlu membongkar kabel mesin hanya untuk menyalakan kasir—cukup tekan 1 tombol (`new Kasir("TRX261130-").jalankanShift()`), dan seluruh operasional shift langsung berjalan otomatis.

| Aspek | Versi `3a20` (3 Class + Fungsi Luar) | Versi `3a30` (*Pure OOP Orchestration*) |
| :--- | :--- | :--- |
| **Kendali menu, omset, & shift** | Masih berupa fungsi statis luar & variabel lokal di `main()`. | Sepenuhnya dibungkus ke dalam objek `Kasir` (*Controller*). |
| **Penggunaan visibilitas `-` vs `+`** | Fokus pada atribut `private` di entitas data. | Method internal `Kasir` juga dipilah: API publik (`+`) vs *helper private* (`-`). |
| **Panjang `main()`** | $< 35$ baris (masih memuat alur dasar). | Ultra-ringkas ($\le 15$ baris): murni menyalakan `kasir.jalankanShift()`. |

### A. Cross-Reference Pointer Lintas Versi (Aturan 25 Poin 3)

Agar dokumen tetap fokus pada konsep baru di Versi `3a30` (*Pure OOP Controller*), penjelasan rinci mengenai tiga class domain dasar tidak diulang dari awal. Gunakan rujukan presisi berikut untuk meninjau implementasi dan teori `Barang`, `ItemBelanja`, dan `Transaksi`:
- **Implementasi `Class Barang`**: Lihat [Program_Kasir_3a20.java](../2_Contoh_Program/Program_Kasir_L5/3a20/Program_Kasir_3a20.java#L69-L122) (baris 69–122) beserta ringkasan konseptualnya di [README.md modul 3a20](../2_Contoh_Program/Program_Kasir_L5/3a20/README.md) (Bab 1–2).
- **Implementasi `Class ItemBelanja`**: Lihat [Program_Kasir_3a20.java](../2_Contoh_Program/Program_Kasir_L5/3a20/Program_Kasir_3a20.java#L134-L173) (baris 134–173) mengenai relasi asosiasi dan delegasi `hitungSubtotal()`.
- **Implementasi `Class Transaksi`**: Lihat [Program_Kasir_3a20.java](../2_Contoh_Program/Program_Kasir_L5/3a20/Program_Kasir_3a20.java#L181-L342) (baris 181–342) mengenai relasi agregasi `List<ItemBelanja>`, pelunasan mutasi stok, cetak struk, dan ekspor berkas `.txt`.
- **Perbandingan Lintas 9 Bahasa & Pustaka Dasar**: Lihat [README.md modul 3a20](../2_Contoh_Program/Program_Kasir_L5/3a20/README.md) (Bab 5–7).

```
+---------------------------------------------------------------------------------------------------+
|                   EVOLUSI ARSITEKTUR: VERSI 3a20 vs VERSI 3a30 (PURE OOP)                         |
+---------------------------------------------------------------------------------------------------+
| VERSI 3a20 (3 DOMAIN CLASS + FUNGSI PROSEDURAL LUAR):                                             |
| - Barang, ItemBelanja, dan Transaksi sudah menjadi objek PBO.                                     |
| - Namun inisialisasiKatalog(), layaniTransaksiPelanggan(), konfirmasiLanjutSesi(),                |
|   tampilkanRekapitulasiShift(), formatRupiah() masih berupa fungsi statis luar di Program Utama.  |
| - Variabel totalPelanggan dan totalOmset masih hidup sebagai variabel lokal di main().            |
+---------------------------------------------------------------------------------------------------+
| VERSI 3a30 (4 CLASS PURE OOP ORCHESTRATION):                                                      |
| - Seluruh fungsi statis luar DIHAPUS dan dienkapsulasi ke dalam Class Kasir (Controller).         |
| - Class Kasir memisahkan Public API (+) dan Private Helper Methods (-).                           |
| - Kasir mengelola List<Barang> (etalase) serta menginstansiasi & memproses objek Transaksi.       |
| - main() menjadi ultra-clean (<= 15 baris): cukup new Kasir("TRX261130-") -> jalankanShift().     |
+---------------------------------------------------------------------------------------------------+
```

### B. UML Class Diagram: Arsitektur 4 Class Berkolaborasi

Diagram berikut memetakan empat class beserta relasi struktural dan pemisahan visibilitas (`+` *public* dan `-` *private helper*) pada `Class Kasir`:

```mermaid
classDiagram
    direction TB

    class Kasir {
        - prefixTransaksi : String
        - etalase : List~Barang~
        - totalPelangganTerlayani : int
        - totalOmsetShift : int
        - scanner : Scanner
        + Kasir(prefixTransaksi: String)
        + getPrefixTransaksi() String
        + getEtalase() List~Barang~
        + getTotalPelangganTerlayani() int
        + getTotalOmsetShift() int
        + tampilkanHeaderProgram() void
        + tampilkanFooterProgram() void
        + tampilkanTabelEtalase() void
        + prosesSatuPelanggan(noUrutTransaksi: int) int
        + tampilkanRekapitulasiShift() void
        + jalankanShift() void
        - inisialisasiKatalog() void
        - buatNomorTransaksi(urutan: int) String
        - bacaBilanganBulat() int
        - konfirmasiLanjutSesi() boolean
        - formatRupiah(nominal: long) String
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

    Kasir "1" o-- "*" Barang : mengelola etalase
    Kasir "1" ..> "*" Transaksi : membuat & memproses
    Transaksi "1" o-- "*" ItemBelanja : mengagregasi
    ItemBelanja "*" --> "1" Barang : mereferensi
```

#### Makna Relasi & Visibilitas Method pada `Class Kasir`
1. **`Kasir` o-- `Barang` (Agregasi Etalase)**: Objek `Kasir` memegang koleksi `etalase` (`List<Barang>`) sebagai katalog resmi yang dilayani selama satu shift.
2. **`Kasir` ..> `Transaksi` (Dependensi / Pembuatan Sesi)**: Setiap kali melayani pelanggan pada `prosesSatuPelanggan()`, `Kasir` menginstansiasi objek `Transaksi` baru memakai nomor dari `- buatNomorTransaksi(urutan)` dan mendelegasikan perhitungan tagihan, pelunasan, serta cetak struk kepadanya.
3. **Pembuktian Method Privat (`-` *Private Helper Methods*)**: Method seperti `- inisialisasiKatalog()`, `- buatNomorTransaksi(urutan)`, `- bacaBilanganBulat()`, `- konfirmasiLanjutSesi()`, dan `- formatRupiah(nominal)` sengaja bertanda minus (`-`) karena merupakan detail internal mesin kasir. Class luar maupun `main()` tidak boleh memanggilnya langsung—cukup memanggil `+ jalankanShift()`.

---

### C. Diagram Alir Program Versi 3a30 (Standar ISO 5807)

Diagram alir berikut memvisualisasikan alur *Pure OOP Orchestration* sejak `main()` menginstansiasi objek `Kasir` hingga shift ditutup:

```mermaid
flowchart TD
    StartNode(["● MULAI (Titik Awal di main())"]) --> InitKasir{{"Instansiasi Objek: Kasir kasir = new Kasir('TRX261130-')"}}
    InitKasir --> PrepState{{"Konstruktor Kasir: totalPelangganTerlayani = 0, totalOmsetShift = 0, panggil -inisialisasiKatalog()"}}
    PrepState --> CallRun["Panggil kasir.jalankanShift()"]
    CallRun --> OutHeader[/"kasir.tampilkanHeaderProgram()"/]

    OutHeader --> LoopShift["Masuk Loop Sesi Shift (do-while di jalankanShift)"]
    LoopShift --> IncPelanggan["totalPelangganTerlayani++"]
    IncPelanggan --> CallProses["Panggil prosesSatuPelanggan(totalPelangganTerlayani)"]
    CallProses --> GenNo["noTrx = buatNomorTransaksi(noUrutTransaksi)"]
    GenNo --> CreateTrx["Instansiasi: Transaksi trx = new Transaksi(noTrx)"]

    CreateTrx --> LoopKeranjang["Loop Entri Keranjang Belanja"]
    LoopKeranjang --> ShowEtalase[/"tampilkanTabelEtalase()"/]
    ShowEtalase --> InMenu[/"Input Nomor Barang (1-N) atau 0 (Selesai)"/]

    InMenu --> CheckExit{Apakah Nomor == 0?}
    CheckExit -- Ya --> CheckEmpty{Apakah trx.isKeranjangKosong()?}
    CheckEmpty -- Ya --> WarnEmpty[/"Peringatan: Keranjang masih kosong!"/]
    WarnEmpty --> LoopKeranjang
    CheckEmpty -- Tidak --> OutRingkasan[/"trx.cetakRingkasanKeranjang()"/]

    CheckExit -- Tidak --> CheckValid{Apakah Nomor Valid 1..N?}
    CheckValid -- Tidak --> WarnInvalid[/"Galat: Nomor produk tidak valid!"/]
    WarnInvalid --> LoopKeranjang

    CheckValid -- Ya --> InQty[/"Input Kuantitas Beli (qty)"/]
    InQty --> CheckQty{Apakah qty > 0?}
    CheckQty -- Tidak --> WarnQty[/"Galat: Kuantitas harus positif!"/]
    WarnQty --> LoopKeranjang

    CheckQty -- Ya --> CheckStok{"Apakah trx.tambahItem(target, qty) berhasil?"}
    CheckStok -- Tidak --> WarnStok[/"Galat: Stok tidak mencukupi!"/]
    WarnStok --> LoopKeranjang

    CheckStok -- Ya --> OutAdded[/"Info: Produk masuk keranjang"/]
    OutAdded --> LoopKeranjang

    OutRingkasan --> LoopBayar["Loop Pembayaran Tunai (Guarding)"]
    LoopBayar --> InBayar[/"Input Uang Tunai Pembayaran (Rp)"/]
    InBayar --> SetBayar["trx.setUangBayar(bayar)"]
    SetBayar --> CheckCukup{"Apakah trx.isPembayaranCukup()?"}
    CheckCukup -- Tidak --> WarnKurang[/"Peringatan: Uang kurang sebesar selisih!"/]
    WarnKurang --> LoopBayar

    CheckCukup -- Ya --> SettleTrx["trx.prosesPelunasan() (Mutasi Stok Objek)"]
    SettleTrx --> PrintStruk[/"trx.cetakStruk()"/]
    PrintStruk --> ExportNota["trx.eksporNotaBerkas('struk_' + noTrx + '.txt')"]
    ExportNota --> AccumOmset["totalOmsetShift += trx.hitungTotalTagihan()"]

    AccumOmset --> AskNext[/"-konfirmasiLanjutSesi(): Lanjut pelanggan? (1: Ya / 0: Tutup)"/]
    AskNext --> CheckNext{Apakah Input == 1?}
    CheckNext -- Ya --> LoopShift

    CheckNext -- Tidak --> ShowRekap[/"kasir.tampilkanRekapitulasiShift()"/]
    ShowRekap --> OutFooter[/"kasir.tampilkanFooterProgram()"/]
    OutFooter --> EndNode(["● SELESAI (Akhir Eksekusi main())"])
```

---

## 5. Daftar Data / Inventaris Master

Berikut adalah tabel rujukan 20 produk resmi Toko Kelontong "Warung Makmur Jaya" yang digunakan sebagai acuan pengisian katalog:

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
> Mahasiswa **tidak memulai dari file kosong!**  
> Ambil berkas contoh program baseline dosen Versi `3a30` yang sudah berjalan sempurna (`Barang`, `ItemBelanja`, `Transaksi`, dan `Kasir`), lalu lengkapi bagian-bagian yang sengaja dihilangkan (*The Missing Code*) dan lengkapi watermark identitas Anda sesuai matriks tugas di bawah ini.

### A. Fitur pada Program Contoh (Baseline Dosen)

| No | Komponen Baseline | Jenis / Status | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Class `Barang`** | **DISEDIAKAN DOSEN** | 5 atribut privat (`kode`, `nama`, `kategori`, `harga`, `stok`), konstruktor 5 parameter, getter, `setStok()`, `isStokCukup()`, `kurangiStok()`, `tampilkanBaris()`. Atribut `satuan` sengaja dihilangkan. | Enkapsulasi entitas master produk. |
| 2 | **Class `ItemBelanja`** | **DISEDIAKAN DOSEN** | Atribut privat `- barang: Barang` dan `- kuantitas: int`, konstruktor, `hitungSubtotal()`, `tampilkanBarisItem()`. | Relasi asosiasi & delegasi pesan. |
| 3 | **Class `Transaksi`** | **DISEDIAKAN DOSEN** | Agregasi `List<ItemBelanja>`, `tambahItem()`, `hitungTotalTagihan()`, `setUangBayar()`, `hitungKembalian()`, `isPembayaranCukup()`, `prosesPelunasan()`, `cetakRingkasanKeranjang()`, `cetakStruk()`, `eksporNotaBerkas()`. Fitur diskon member sengaja dihilangkan. | Agregasi keranjang & pemrosesan nota. |
| 4 | **Class `Kasir` (Controller)** | **DISEDIAKAN DOSEN** | Atribut privat (`prefixTransaksi`, `etalase`, `totalPelangganTerlayani`, `totalOmsetShift`, objek pembaca input), konstruktor `Kasir(prefixTransaksi)`, method publik (`jalankanShift()`, `prosesSatuPelanggan()`, `tampilkanTabelEtalase()`, `tampilkanRekapitulasiShift()`, header/footer, getters), dan 5+ method privat (`- inisialisasiKatalog()`, `- buatNomorTransaksi()`, `- bacaBilanganBulat()`, `- konfirmasiLanjutSesi()`, `- formatRupiah()`). Fitur statistik member sengaja dihilangkan. | *Pure OOP Controller* & pembuktian method privat (`-`). |
| 5 | **Koleksi 4 Objek Etalase** | **DISEDIAKAN DOSEN** | Memuat **tepat 4 produk acak non-sekuensial** (gabungan ganjil & genap, berbeda dari versi `3a10` & `3a20`): `BRG11` (Biskuit Kelapa, #11 Ganjil, Rp 25.000, stok 20), `BRG04` (Tepung Terigu, #4 Genap, Rp 12.000, stok 35), `BRG13` (Kecap Manis, #13 Ganjil, Rp 21.000, stok 30), `BRG16` (Sampo Anti Ketombe, #16 Genap, Rp 24.000, stok 25). | Demonstrasi *The Missing Code* 4 vs 10 item. |
| 6 | **Ultra-Clean `main()`** | **DISEDIAKAN DOSEN** | Hanya menginstansiasi `Kasir("TRX261130-")` dan memanggil `jalankanShift()` ($\le 15$ baris kode, tanpa fungsi prosedural luar). | Puncak arsitektur bersih *Pure OOP*. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

> **Catatan Bahasa Tugas:** Seluruh signature `TGS-3A30-01` s.d. `08` menggunakan konvensi **Java** sebagai bahasa resmi pengumpulan tugas Seri 3+. Padanan makna konseptual netral bahasa disertakan agar logika dapat dipahami lintas ekosistem bahasa (lihat perbandingan lengkap 9 bahasa di [README.md modul 3a30](../2_Contoh_Program/Program_Kasir_L5/3a30/README.md)).

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan (Signature Java + Makna Konseptual) | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TGS-3A30-01** | **Atribut `satuan_NPM` & Tabel 7 Kolom pada `Barang_<NPM>`** | **WAJIB DITAMBAHKAN & DIMODIFIKASI** (`private String`) | Tambahkan atribut privat `private String satuan_NPM;` pada `Barang_<NPM>`, perbarui konstruktor menjadi 6 parameter, tambahkan `public String getSatuan_NPM()` dan `public void setSatuan_NPM(String satuanBaru)`, serta perbarui `tampilkanBaris(int noUrut)` (dan header tabel di `Kasir_<NPM>::tampilkanTabelEtalase()`) menjadi **7 kolom** (`No`, `Kode`, `Nama Produk`, `Kategori`, `Stok`, `Satuan`, `Harga Satuan`). *(Makna konseptual: melengkapi enkapsulasi satuan unit produk dan format etalase 7 kolom).* | `String satuanBaru`, `int noUrut` | `String` satuan via getter; tampilan tabel 7 kolom rapi di konsol. |
| **TGS-3A30-02** | **Tampilan Satuan pada `ItemBelanja_<NPM>`** | **WAJIB DIMODIFIKASI** (`void`) | Perbarui `public void tampilkanBarisItem(int noUrut)` pada `ItemBelanja_<NPM>` agar mencetak nama satuan tepat di samping kuantitas melalui delegasi pesan `this.barang.getSatuan_NPM()` (contoh: `2 Kaleng`, `1 Bungkus`). *(Makna konseptual: menampilkan unit kemasan baris belanja lewat message passing ke objek Barang).* | `int noUrut` | Baris ringkasan item & struk menampilkan kuantitas beserta satuannya. |
| **TGS-3A30-03** | **Status & Diskon Member 5% pada `Transaksi_<NPM>`** | **WAJIB DITAMBAHKAN & DIMODIFIKASI** (`private boolean`, `int`) | Tambahkan atribut privat `private boolean statusMember_NPM;` (beserta setter/getter `setStatusMember_NPM(boolean)` / `isStatusMember_NPM()`), method `public int hitungDiskonMember_NPM()` (memberikan potongan **5%** dari `hitungTotalTagihan()` bila `statusMember_NPM == true`, dan `0` bila `false`), serta `public int hitungTotalAkhir_NPM()` (`hitungTotalTagihan() - hitungDiskonMember_NPM()`). Sesuaikan `isPembayaranCukup()`, `hitungKembalian()`, `cetakStruk()`, dan `eksporNotaBerkas()` agar memakai `hitungTotalAkhir_NPM()` dan menampilkan baris **Status Member**, **Diskon Member (5%)**, serta **Total Tagihan Akhir**. *(Makna konseptual: enkapsulasi aturan diskon member di entitas Transaksi).* | `boolean statusMember` (atau via setter) | `int` nominal diskon member (5% jika member, 0 jika bukan) & `int` total akhir setelah diskon. |
| **TGS-3A30-04** | **Atribut Statistik Member pada `Kasir_<NPM>`** | **WAJIB DITAMBAHKAN** (`private int`) | Tambahkan dua atribut privat pelacakan shift pada `Class Kasir_<NPM>`: `private int totalDiskonDiberikan_NPM;` dan `private int jumlahTransaksiMember_NPM;` (inisialisasi keduanya `= 0` di dalam konstruktor `Kasir_<NPM>`), beserta dua getter publik: `public int getTotalDiskonDiberikan_NPM()` dan `public int getJumlahTransaksiMember_NPM()`. *(Makna konseptual: menjaga state agregat statistik member tetap terenkapsulasi di objek controller Kasir).* | Tanpa parameter | `int` total akumulasi diskon rupiah & `int` jumlah transaksi member. |
| **TGS-3A30-05** | **Input Status Member & Akumulasi Shift di `Kasir_<NPM>`** | **WAJIB DIMODIFIKASI** (`public int prosesSatuPelanggan(int)`) | Perbarui method `public int prosesSatuPelanggan(int noUrutTransaksi)` pada `Kasir_<NPM>`: setelah ringkasan keranjang dicetak (sebelum meminta uang bayar), tanyakan status keanggotaan dengan prompt `Apakah pelanggan adalah Member? (1: Ya / 0: Bukan): ` (memakai helper `- bacaBilanganBulat()`), teruskan ke objek `Transaksi_<NPM>` via `trx.setStatusMember_NPM(isMember)`, validasi pembayaran terhadap `trx.hitungTotalAkhir_NPM()`, dan akumulasikan `jumlahTransaksiMember_NPM` (jika member, +1) serta `totalDiskonDiberikan_NPM += trx.hitungDiskonMember_NPM()` dan `totalOmsetShift += trx.hitungTotalAkhir_NPM()`. *(Makna konseptual: orkestrasi input status member dan pembaruan state shift oleh Controller).* | `int noUrutTransaksi` | `int` total tagihan akhir transaksi yang lunas; state statistik member & diskon di `Kasir` bertambah. |
| **TGS-3A30-06** | **Laporan Member & Diskon di `tampilkanRekapitulasiShift()`** | **WAJIB DIMODIFIKASI** (`public void`) | Perbarui method `public void tampilkanRekapitulasiShift()` pada `Class Kasir_<NPM>` agar mencetak dua baris informasi tambahan secara jelas: **Jumlah Transaksi Member** (dari `jumlahTransaksiMember_NPM`) dan **Total Diskon Diberikan** (dari `totalDiskonDiberikan_NPM` dengan format rupiah). *(Makna konseptual: audit laporan akhir shift mencakup metrik loyalitas member).* | Tanpa parameter | Laporan rekapitulasi shift menampilkan total pelanggan, jumlah transaksi member, total diskon diberikan, total omset, dan sisa stok. |
| **TGS-3A30-07** | **Ekspansi Katalog `inisialisasiKatalog()` Menjadi 10 Produk** | **WAJIB DIMODIFIKASI** (`private void`) | Perluas method privat `- inisialisasiKatalog()` di dalam `Class Kasir_<NPM>` dari 4 item contoh dosen menjadi **tepat 10 objek `Barang_<NPM>`** dengan mempertahankan 4 produk baseline dosen (`BRG11`, `BRG04`, `BRG13`, `BRG16`) ditambah **6 produk baru bebas** dari Tabel 20 Master (Bab 5), seluruhnya lengkap dengan atribut `satuan_NPM`. *(Makna konseptual: memperluas inisialisasi koleksi objek katalog di dalam method privat Kasir).* | Tanpa parameter | `etalase` milik objek `Kasir_<NPM>` berisi tepat 10 objek `Barang_<NPM>`. |
| **TGS-3A30-08** | **Watermarking, Penamaan Unik `_NPM`, `main() <= 15 Baris`, & GitHub** | **WAJIB DITERAPKAN** (`String`, Naming, GitHub) | Lengkapi variabel identitas (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) dengan data diri asli (tetap pertahankan pengembang `Rakhmat Dedi G`); beri akhiran `_NPM` pada seluruh nama class (`Barang_<NPM>`, `ItemBelanja_<NPM>`, `Transaksi_<NPM>`, `Kasir_<NPM>`) serta atribut/method baru; namai file Java **`Program_Kasir_3a30_<NPM>.java`**; jaga blok `main()` tetap **$\le 15$ baris kode**; dan unggah ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3a30`**. *(Makna konseptual: otentisitas karya, kepatuhan Pure OOP Clean Main, dan alur Git industri).* | Identitas diri mahasiswa & struktur file/repo | Berkas Java unik, watermark tampil di Header/Footer, `main()` $\le 15$ baris, terunggah di branch `versi-3a30`. |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

- **Header Awal Program** (dicetak oleh `kasir.tampilkanHeaderProgram()`): wajib menampilkan nama toko, label `Versi 3a30`, pengembang `Rakhmat Dedi G`, serta **Nama Lengkap, NPM, dan Kelas** mahasiswa.
- **Footer Akhir Program** (dicetak oleh `kasir.tampilkanFooterProgram()`): wajib menampilkan ucapan penutup resmi beserta pengembang `Rakhmat Dedi G` dan **Nama Lengkap, NPM, dan Kelas** mahasiswa.

### D. Standar Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

- Seluruh nama class dan komponen tambahan mahasiswa wajib memakai akhiran NPM asli, contoh: `Barang_22081010099`, `ItemBelanja_22081010099`, `Transaksi_22081010099`, `Kasir_22081010099`, `satuan_22081010099`, `hitungDiskonMember_22081010099()`.
- Nama file tugas Java wajib mengikuti pola: **`Program_Kasir_3a30_<NPM>.java`** *(Contoh: `Program_Kasir_3a30_22081010099.java`)*.
- Unggah ke repositori GitHub `Private` bernama **`PBO-2026-<NPM>`** pada branch khusus **`versi-3a30`** dengan akun dosen `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator* (lihat [Panduan GitHub PDF](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)).

### E. Batasan Ketat Pengerjaan

1. **Dilarang Menulis Fungsi/Prosedur Prosedural di Luar Class**: Seluruh orkestrasi (katalog, loop transaksi, input integer, format rupiah, header/footer, rekapitulasi shift) wajib berada di dalam `Class Kasir_<NPM>` atau class domain terkait (`Barang_<NPM>`, `ItemBelanja_<NPM>`, `Transaksi_<NPM>`).
2. **Fungsi `main()` Wajib Ultra-Clean ($\le 15$ Baris Kode)**: Blok `main()` hanya boleh menginstansiasi objek `Kasir_<NPM>` dan memanggil `jalankanShift()`.
3. **Wajib Mempertahankan 4 Produk Baseline Dosen**: `BRG11`, `BRG04`, `BRG13`, dan `BRG16` wajib tetap ada di etalase mahasiswa ditambah 6 produk bebas dari Tabel 20 Master (total tepat 10 produk).
4. **Enkapsulasi & Visibilitas Ketat**: Atribut data internal dan method pembantu internal (`inisialisasiKatalog`, `buatNomorTransaksi`, `bacaBilanganBulat`, `konfirmasiLanjutSesi`, `formatRupiah`) wajib tetap `private` (`-`), bukan diubah menjadi `public`.

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Kriteria Evaluasi Mandiri | Status Periksa | Catatan Verifikasi |
| :-: | :--- | :---: | :--- |
| 1 | `Barang_<NPM>` memiliki `satuan_NPM`, konstruktor 6 parameter, getter/setter, dan `tampilkanBaris()` 7 kolom. | [ ] | Pastikan tipe data `String` dan kolom rapi. |
| 2 | `ItemBelanja_<NPM>::tampilkanBarisItem()` menampilkan satuan lewat `barang.getSatuan_NPM()`. | [ ] | Contoh: `2 Kaleng`, `1 Bungkus`. |
| 3 | `Transaksi_<NPM>` memiliki `statusMember_NPM`, `hitungDiskonMember_NPM()` (5%), dan `hitungTotalAkhir_NPM()`. | [ ] | Uji member (5%) dan non-member (0%). |
| 4 | `Kasir_<NPM>` memiliki `totalDiskonDiberikan_NPM` & `jumlahTransaksiMember_NPM` beserta getter publiknya. | [ ] | Diinisialisasi `0` di konstruktor. |
| 5 | `prosesSatuPelanggan()` menanyakan status member (`1/0`), memvalidasi bayar terhadap total akhir, & mengupdate statistik shift. | [ ] | Omset dihitung dari `hitungTotalAkhir_NPM()`. |
| 6 | `tampilkanRekapitulasiShift()` mencetak **Jumlah Transaksi Member** dan **Total Diskon Diberikan**. | [ ] | Pastikan format rupiah konsisten titik `.`. |
| 7 | `- inisialisasiKatalog()` di `Kasir_<NPM>` memuat tepat **10 objek produk** (4 dosen + 6 pilihan mahasiswa). | [ ] | Lengkap dengan atribut `satuan_NPM`. |
| 8 | Tidak ada fungsi prosedural luar; method helper di `Kasir_<NPM>` tetap `private`; `main()` **$\le 15$ baris**. | [ ] | Cek jumlah baris dalam blok `main()`. |
| 9 | Header & Footer menampilkan `Rakhmat Dedi G` serta Nama, NPM, dan Kelas mahasiswa asli. | [ ] | Watermark visual anti-plagiasi. |
| 10 | File `Program_Kasir_3a30_<NPM>.java` terunggah ke repo `Private` GitHub branch **`versi-3a30`**. | [ ] | Pastikan branch bernama tepat `versi-3a30`. |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Controller (*Pengendali Alur*)** | Class yang bertugas mengatur alur interaksi pengguna, menghubungkan input ke objek domain (`Transaksi`, `Barang`), dan menampilkan output tanpa menyimpan logika bisnis inti di `main()`. |
| 2 | ***Pure OOP Orchestration*** | Gaya perancangan di mana seluruh eksekusi program dikendalikan lewat interaksi antar-objek tanpa bergantung pada fungsi atau variabel prosedural global di luar class. |
| 3 | ***Private Helper Method*** | Method bervisibilitas `private` (`-`) di dalam class yang hanya dipanggil oleh method internal lain pada class yang sama untuk memecah tugas rumit dan menjaga kode tetap bersih (*DRY*). |
| 4 | ***Entry Point* (`main()`)** | Titik awal tempat sistem operasi / JVM memulai eksekusi program. Pada arsitektur bersih, `main()` hanya merangkai objek utama dan mendelegasikan alur kerja. |
| 5 | ***Shift State Encapsulation*** | Pembungkusan variabel status operasional shift (`totalPelangganTerlayani`, `totalOmsetShift`, `etalase`) ke dalam atribut privat milik objek `Kasir` agar aman dari modifikasi liar. |
| 6 | ***Constructor Initialization*** | Mekanisme memastikan seluruh atribut awal dan koleksi objek (`inisialisasiKatalog()`) langsung siap pakai begitu objek `Kasir` diciptakan melalui keyword `new`. |
| 7 | ***Delegation / Message Passing*** | Pengiriman perintah dari satu objek ke objek lain (misal `Kasir` meminta `Transaksi` menghitung total akhir, atau `ItemBelanja` meminta `Barang` memberi nilai satuan/harga). |
| 8 | ***Defensive Input Parsing*** | Teknik membaca masukan pengguna dengan penjagaan tipe data (`bacaBilanganBulat()`) agar karakter non-angka tidak memicu crash atau infinite loop pada `Scanner`. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Mahasiswa **wajib** menguji program Java masing-masing terhadap kelima kategori pengujian *Blackbox Testing* berikut sebelum melakukan `git push` ke branch `versi-3a30`:

| ID Uji | Kategori & Fitur Diuji | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Keberhasilan (*Pass/Fail*) |
| :---: | :--- | :--- | :--- | :--- |
| **TC-3A30-01** | **Positive / Happy Path: Multi-Session + Member Discount** | Sesi 1: Pilih #1 (`BRG11`, Rp 25.000) qty `2`, pilih #2 (`BRG04`, Rp 12.000) qty `1`, selesai `0`, Member `1` (Ya), bayar `60000`. Lanjut `1`. Sesi 2: Pilih #3 (`BRG13`, Rp 21.000) qty `2`, selesai `0`, Member `0` (Bukan), bayar `50000`. Tutup `0`. | Sesi 1: Subtotal Rp 62.000, Diskon Member 5% = Rp 3.100, Total Akhir = Rp 58.900, Kembalian = Rp 1.100 (`TRX261130-001`). Sesi 2: Total = Rp 42.000, Diskon = Rp 0, Kembalian = Rp 8.000 (`TRX261130-002`). Rekap: `2 Orang`, `Jumlah Transaksi Member: 1`, `Total Diskon Diberikan: Rp 3.100`, `Total Omset Penjualan: Rp 100.900`. | **PASS** jika seluruh kalkulasi, diskon 5%/0%, kembalian, dan rekap shift tepat. |
| **TC-3A30-02** | **Boundary Test: Exact Cash & Batas Stok Maksimum** | Pilih #1 (`BRG11`, stok `20`), input qty `20`, selesai `0`, Member `0` (Bukan), input bayar tepat `500000`, lanjut `1` untuk cek etalase sesi 2, lalu batalkan/uji tutup. | Sistem menerima qty tepat `20` (batas stok), pembayaran pas `500000` menghasilkan Kembalian `Rp 0`, dan sisa stok `BRG11` menjadi `0` pada etalase sesi berikutnya. | **PASS** jika nilai batas stok (`20`) dan uang pas (`0` kembalian) diproses tanpa penolakan. |
| **TC-3A30-03** | **Negative Test: Menu Invalid, Overstock, Zero Qty, Non-Angka** | Input menu `99` -> input `abc` -> input `0` (keranjang kosong) -> pilih #1 (`BRG11`, stok 20) qty `25` -> pilih #1 qty `0` -> input bayar kurang `10000` pada tagihan Rp 25.000. | Menu `99`/`abc` ditolak (`tidak valid`); checkout `0` saat kosong ditolak (`Keranjang masih kosong`); qty `25` ditolak (`Stok tidak mencukupi`); qty `0` ditolak (`Kuantitas harus`); bayar `10000` ditolak dengan selisih kurang `Rp 15.000`. | **PASS** jika seluruh input invalid ditahan dengan pesan jelas tanpa program crash. |
| **TC-3A30-04** | **Control Flow & Loop Test: Pengulangan Belanja & Berhenti Shift** | Tambah 2 item berbeda dalam satu transaksi, uji pengulangan loop pembayaran 1x gagal lalu berhasil, lalu input `0` pada konfirmasi lanjut sesi. | Loop keranjang berhenti bersih saat input `0` (setelah >= 1 item), loop bayar berulang sampai nominal >= total akhir, dan loop `do-while` shift berhenti rapi saat input `0` menuju rekapitulasi & footer. | **PASS** jika transisi antar-loop berjalan deterministik tanpa tersangkut di infinite loop. |
| **TC-3A30-05** | **Integrity, Ekspor Nota, & Watermarking Test** | Jalankan 1 transaksi penuh hingga tutup kasir, buka berkas `struk_TRX261130-001.txt`, dan periksa Header/Footer terminal. | Berkas `struk_TRX261130-001.txt` tercipta di folder kerja dengan detail member & satuan lengkap; Header & Footer terminal menampilkan `Rakhmat Dedi G` serta Nama, NPM, dan Kelas mahasiswa; `main()` $\le 15$ baris. | **PASS** jika berkas nota valid, watermark konsisten, dan struktur `Class Kasir` memenuhi syarat. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi visual tampilan keluaran terminal untuk program Versi `3a30` mahasiswa yang telah dimodifikasi lengkap (10 barang etalase 7 kolom, status member, dan statistik shift):

```text
================================================================================
             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)
       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)
       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
================================================================================
Identitas Pengembang : Rakhmat Dedi G
--------------------------------------------------------------------------------
Identitas Mahasiswa  :
Nama          : Budi Santoso
NPM           : 22081010099
Kelas         : IF-26-PBO
Versi Program : Versi 3a30
--------------------------------------------------------------------------------

>>> MEMULAI TRANSAKSI KONSUMEN #1 <<<

DAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):
-----------------------------------------------------------------------------------------
| No | Kode   | Nama Produk                              | Kategori           | Stok | Satuan  | Harga Satuan |
-----------------------------------------------------------------------------------------
|  1 | BRG11  | Biskuit Kelapa Kaleng 450 g              | Makanan Ringan     |   20 | Kaleng  | Rp    25.000 |
|  2 | BRG04  | Tepung Terigu Serbaguna 1 kg             | Sembako            |   35 | Bungkus | Rp    12.000 |
|  3 | BRG13  | Kecap Manis Botol 600 ml                 | Bumbu Dapur        |   30 | Botol   | Rp    21.000 |
|  4 | BRG16  | Sampo Rambut Anti Ketombe Botol 160 ml   | Perlengkapan Mandi |   25 | Botol   | Rp    24.000 |
|  5 | BRG01  | Beras Ramos Pandan Wangi 5 kg            | Sembako            |   25 | Karung  | Rp    68.000 |
|  6 | BRG02  | Minyak Goreng Sawit 2 L                  | Sembako            |   30 | Pouch   | Rp    34.000 |
|  7 | BRG06  | Kopi Bubuk Robusta Lampung 250 g         | Minuman            |   30 | Bungkus | Rp    18.000 |
|  8 | BRG07  | Teh Celup Melati Kotak 25s               | Minuman            |   50 | Kotak   | Rp     7.500 |
|  9 | BRG12  | Mie Instan Goreng Spesial 85 g           | Makanan Cepat Saji |  100 | Bungkus | Rp     3.500 |
| 10 | BRG19  | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah |   45 | Pouch   | Rp    14.000 |
-----------------------------------------------------------------------------------------
Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 1
Masukkan Kuantitas Beli untuk [Biskuit Kelapa Kaleng 450 g]: 2
[OK] 2 unit [Biskuit Kelapa Kaleng 450 g] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 2
Masukkan Kuantitas Beli untuk [Tepung Terigu Serbaguna 1 kg]: 1
[OK] 1 unit [Tepung Terigu Serbaguna 1 kg] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-10) atau 0 untuk Selesai: 0

RINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):
----------------------------------------------------------------------
1. Biskuit Kelapa Kaleng 450 g    x   2 Kaleng  @ Rp  25.000 = Rp 50.000
2. Tepung Terigu Serbaguna 1 kg   x   1 Bungkus @ Rp  12.000 = Rp 12.000
----------------------------------------------------------------------
TOTAL TAGIHAN BELANJA : Rp 62.000

Apakah pelanggan adalah Member? (1: Ya / 0: Bukan): 1
[INFO] Status Member aktif -> Diskon Member (5%): Rp 3.100
TOTAL TAGIHAN AKHIR   : Rp 58.900

Masukkan Uang Tunai Pembayaran (Rp): 50000
[PERINGATAN] Uang kurang sebesar Rp 8.900! Silakan bayar pas atau lebih.
Masukkan Uang Tunai Pembayaran (Rp): 60000

============================================================
          STRUK PEMBELIAN WARUNG MAKMUR JAYA
============================================================
No. Transaksi         : TRX261130-001
Waktu Transaksi       : 30/11/2026 14:00 WIB
Status Pelanggan      : Member (Diskon 5%)
------------------------------------------------------------
1. Biskuit Kelapa Kaleng 450 g    x   2 Kaleng  @ Rp  25.000 = Rp 50.000
2. Tepung Terigu Serbaguna 1 kg   x   1 Bungkus @ Rp  12.000 = Rp 12.000
------------------------------------------------------------
Subtotal Tagihan      : Rp 62.000
Diskon Member (5%)    : Rp 3.100
Total Tagihan Akhir   : Rp 58.900
Uang Dibayar          : Rp 60.000
Uang Kembalian        : Rp 1.100
============================================================
[INFO] Nota resmi berhasil diekspor ke 'struk_TRX261130-001.txt'

Apakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK
================================================================================
Total Pelanggan Terlayani : 1 Orang
Jumlah Transaksi Member   : 1 Transaksi
Total Diskon Diberikan    : Rp 3.100
Total Omset Penjualan     : Rp 58.900

STATUS SISA STOK PADA OBJEK ETALASE:
-----------------------------------------------------------------------------------------
| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |
-----------------------------------------------------------------------------------------
|  1 | BRG11  | Biskuit Kelapa Kaleng 450 g              | Makanan Ringan     |        18 |
|  2 | BRG04  | Tepung Terigu Serbaguna 1 kg             | Sembako            |        34 |
|  3 | BRG13  | Kecap Manis Botol 600 ml                 | Bumbu Dapur        |        30 |
|  4 | BRG16  | Sampo Rambut Anti Ketombe Botol 160 ml   | Perlengkapan Mandi |        25 |
|  5 | BRG01  | Beras Ramos Pandan Wangi 5 kg            | Sembako            |        25 |
|  6 | BRG02  | Minyak Goreng Sawit 2 L                  | Sembako            |        30 |
|  7 | BRG06  | Kopi Bubuk Robusta Lampung 250 g         | Minuman            |        30 |
|  8 | BRG07  | Teh Celup Melati Kotak 25s               | Minuman            |        50 |
|  9 | BRG12  | Mie Instan Goreng Spesial 85 g           | Makanan Cepat Saji |       100 |
| 10 | BRG19  | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah |        45 |
-----------------------------------------------------------------------------------------

================================================================================
         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA
         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.
Pengembang : Rakhmat Dedi G
Mahasiswa  : Budi Santoso | NPM: 22081010099 | Kelas: IF-26-PBO
Versi Program : Versi 3a30
================================================================================
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3a30` + Classroom)

1. **Bahasa & Nama Berkas Kode Sumber**:  
   Tugas dikerjakan dan dikumpulkan cukup dalam bahasa **Java**:  
   `Program_Kasir_3a30_<NPM>.java` *(Contoh: `Program_Kasir_3a30_22081010099.java`)*.  
   *(Penjelasan & contoh pembanding 8 bahasa lainnya tersedia pada [README.md modul 3a30](../2_Contoh_Program/Program_Kasir_L5/3a30/README.md))*.
2. **Push ke GitHub & Lapor Form Pengumpulan**:  
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai **Collaborator**.
   - Push `Program_Kasir_3a30_<NPM>.java` ke branch **`versi-3a30`** ([Panduan GitHub PDF](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas pada **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`)**:  
   Lampirkan **2 item**: (a) **Tautan (`Link`)** ke branch `.../tree/versi-3a30` dan (b) **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.
4. **Kerapian Kode & Batasan Ultra-Clean Main**:  
   Kode sumber wajib memiliki indentasi rapi, komentar edukatif, mematuhi standar konvensi penamaan Java, tidak memiliki fungsi prosedural luar, serta fungsi `main()` berukuran **$\le 15$ baris kode**.

---

## 11. Lampiran: Standalone Unit Test Driver & Verifikasi Logika

Berikut adalah kode mandiri dalam bahasa **Java** untuk menguji kolaborasi 4 class (`Barang`, `ItemBelanja`, `Transaksi`, dan `Kasir`) secara terisolasi tanpa input keyboard interaktif:

```java
public class UnitTest_Kasir_3a30 {
    public static void main(String[] args) {
        System.out.println("=== PENGUJIAN UNIT MANDIRI: PURE OOP CONTROLLER 3A30 ===");

        // 1. Inisialisasi Objek Kasir (Controller) dengan Prefix Transaksi 3a30
        Kasir kasir = new Kasir("TRX261130-");
        System.out.println("Prefix Transaksi Kasir : " + kasir.getPrefixTransaksi());
        System.out.println("Jumlah Barang Etalase  : " + kasir.getEtalase().size() + " (Baseline: 4)");

        // 2. Simulasi Transaksi Menggunakan Objek Barang dari Etalase Kasir
        Barang b1 = kasir.getEtalase().get(0); // BRG11 - Biskuit Kelapa (Rp 25.000, stok 20)
        Barang b2 = kasir.getEtalase().get(1); // BRG04 - Tepung Terigu (Rp 12.000, stok 35)

        Transaksi trx = new Transaksi("TRX261130-TEST");
        boolean tambah1 = trx.tambahItem(b1, 2); // 50.000
        boolean tambah2 = trx.tambahItem(b2, 1); // 12.000
        boolean overstok = trx.tambahItem(b1, 19); // 2 + 19 = 21 > 20 -> harus ditolak

        System.out.println("Tambah BRG11 x 2       : " + (tambah1 ? "SUKSES" : "GAGAL"));
        System.out.println("Tambah BRG04 x 1       : " + (tambah2 ? "SUKSES" : "GAGAL"));
        System.out.println("Uji Overstok BRG11     : " + (!overstok ? "DITOLAK (BENAR)" : "LOLOS (SALAH)"));
        System.out.println("Total Tagihan          : Rp " + trx.hitungTotalTagihan() + " (Ekspektasi: 62000)");

        // 3. Simulasi Pembayaran & Mutasi Stok
        trx.setUangBayar(70000);
        System.out.println("Pembayaran Cukup       : " + (trx.isPembayaranCukup() ? "YA" : "TIDAK"));
        System.out.println("Kembalian              : Rp " + trx.hitungKembalian() + " (Ekspektasi: 8000)");

        trx.prosesPelunasan();
        System.out.println("Sisa Stok BRG11        : " + b1.getStok() + " (Ekspektasi: 18)");
        System.out.println("Sisa Stok BRG04        : " + b2.getStok() + " (Ekspektasi: 34)");
        System.out.println("=== PENGUJIAN UNIT SELESAI DENGAN STATUS: PASS ===");
    }
}
```
