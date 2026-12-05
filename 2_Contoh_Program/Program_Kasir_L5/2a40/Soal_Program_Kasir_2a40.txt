# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Panduan Tugas Mahasiswa - Versi 2a40 (Manajemen Stok Dinamis di RAM & *In-Memory Inventory Mutex*)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Mutasi Data State di Memori Utama & Modul Penutup Seri 2a  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 16-11-2026  
**Lokasi Bisnis:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Setelah sukses menerapkan *Clean Main Architecture* pada Versi 2a30, sistem kasir Warung Makmur Jaya berjalan dengan fungsi utama (`main`) yang sangat ringkas dan rapi. Seluruh siklus transaksi satu konsumen didelegasikan secara elegan ke fungsi orkestrasi `layaniTransaksiPelanggan()`.

Namun, dalam operasional toko ritel yang ramai di seputaran kampus Universitas Teknokrat Indonesia, Pak Budi bersama kepala gudang menemukan satu celah kritis dalam manajemen stok barang dagangan:

> *"Mas dan Mbak Programmer, arsitektur kode kita di Versi 2a30 sudah sangat profesional dan bersih. Tapi ada satu hal fundamental yang belum kita tangani:*
> 
> *Saat ini, sistem kasir kita menganggap stok barang di toko seolah-olah **TIDAK TERBATAS DAN ABADI**. Konsumen bisa memesan 50 kaleng Biskuit Gandum, padahal stok fisik di etalase toko kita saat ini hanya tersisa 12 kaleng!*
> 
> *Lebih gawatnya lagi: setelah transaksi konsumen pertama selesai dan lunas, saat konsumen kedua datang berbelanja, jumlah stok barang di etalase layar kasir sama sekali **TIDAK BERKURANG**. Angka stok masih utuh seperti toko baru buka di pagi hari!*
> 
> *Di dunia nyata bisnis ritel, stok barang di etalase harus **BERSIFAT DINAMIS (*STATE MUTATION*)**:*
> 1. *Sebelum barang dimasukkan ke keranjang belanja, kasir harus memeriksa ketersediaan stok fisik melalui fungsi predikat:*
>    ```cpp
>    bool isStokCukup(int stokTersedia, int kuantitasBeli);
>    ```
>    *Jika pembeli memesan melebihi stok yang ada, sistem wajib menolak dan menampilkan peringatan sisa stok yang tersedia.*
> 2. *Setelah nota transaksi berhasil dilunasi tunai oleh konsumen, sistem kasir wajib **MENGURANGI STOK MASTER TOKO DI MEMORI RAM** secara otomatis:*
>    ```cpp
>    void kurangiStokMaster(int stokMaster[], const int keranjangIndeks[], const int keranjangQty[], int jumlahItem);
>    ```
> 3. *Dengan demikian, saat kasir melayani konsumen berikutnya (Sesi 2), katalog etalase toko akan secara akurat menampilkan sisa stok terbaru yang riil.*
> 4. *Selain itu, bagaimana jika konsumen tiba-tiba membatalkan satu barang belanjaannya sebelum membayar (*Void Cart Item*)? Kasir harus dapat membatalkan item dari keranjang belanja tanpa merusak sisa stok gudang.*
> 
> *Jika modul ini selesai, sistem modular kita di memori RAM sudah sempurna (*100% Complete*) dan kita siap melangkah ke operasi berkas permanen (Seri 2b)!"*

Sebagai Software Engineer profesional, Anda memahami bahwa tantangan Pak Budi menyangkut **In-Memory State Mutability**, **Inventory Consistency**, dan **Cart Voiding Operations**. Inilah kompetensi puncak pada **Versi 2a40**, sekaligus gerbang penutup dari modul **Seri 2a (Modularisasi Fungsi & Prosedur di RAM)** sebelum mahasiswa memasuki materi penyimpanan berkas permanen (*File I/O*) pada Seri 2b dan paradigma PBO Murni (*Object-Oriented Programming*) pada Seri 3a.

---

## 2. Analisis Kebutuhan Sistem (Software Requirements)

Berdasarkan narasi kebutuhan di atas, sistem kasir Versi 2a40 menetapkan spesifikasi fungsional berikut:

1. **Defensive Stock Guarding via Predikat `isStokCukup(...)`**:
   * Sistem kasir memeriksa ketersediaan stok fisik sebelum mengizinkan barang masuk ke keranjang belanja.
   * Jika kuantitas belanja melebihi stok gudang yang tersedia, sistem menolak input dan meminta kuantitas baru yang valid.
2. **Mutasi Pengurangan Stok Master Toko di RAM**:
   * Master array stok di memori utama dimutasi secara permanen selama program berjalan (*in-memory persistence*) setelah transaksi dinyatakan sah dan lunas.
   * Prosedur `kurangiStokMaster(...)` memotong stok produk master sesuai dengan kuantitas yang dibeli pada buffer keranjang.
3. **Kontinuitas Multi-Sesi Real-Time**:
   * Sisa stok produk dari transaksi Sesi 1 akan langsung tercermin pada katalog etalase saat transaksi Sesi 2 dimulai.
4. **Fitur Pembatalan Item Keranjang (*Void Cart Item*) pada Tugas Mahasiswa**:
   * Konsumen memiliki hak untuk menghapus atau membatalkan satu item dari keranjang belanja sebelum melangkah ke proses pembayaran tunai melalui prosedur `batalkanItemKeranjang_NPM(...)`.
5. **Audit Stok Kritis Akhir Shift**:
   * Saat kasir menutup shift operasional (`0`), prosedur rekapitulasi menampilkan daftar produk dengan sisa stok kritis ($\le 10$ unit) agar tim inventaris dapat segera memesan barang baru (*restock*).
6. **Clean Main Architecture Tetap Dipertahankan**:
   * Fungsi `main()` tetap berukuran ringkas (**< 35 baris kode**), murni bertindak sebagai konduktor orkestrasi tingkat tinggi.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

Berikut adalah peta jalan lengkap evolusi kode dari dasar sekuensial hingga arsitektur PBO modern:

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a (Modularisasi Fungsi & Prosedur di RAM)**:
   - **Versi 2a10**: Prosedur Murni Dekorasi (`void` tanpa parameter: header, footer, garis pembatas).
   - **Versi 2a11**: Prosedur Berparameter Data (`void` dengan parameter array etalase & cetak nota berparameter).
   - **Versi 2a20**: Fungsi Berpenilai Kembali (*Functions with Return Value*: kalkulasi subtotal, diskon item/transaksi, format Rupiah, waktu sistem `dd-mm-yyyy`).
   - **Versi 2a21**: Fungsi Validasi Predikat (*Boolean Functions*: `isUangKurang()`, `isPilihanValid()`, `isKuantitasValid()`, defensive guarding).
   - **Versi 2a30**: Orkestrasi Kasir Modular Terpadu (*Clean Main Architecture* < 35 baris & Dekomposisi Sesi Transaksi Mandiri).
   - 🎯 **Versi 2a40 (Fokus Modul Ini - Modul Puncak Seri 2a)**: **Manajemen Stok Dinamis di RAM (*In-Memory Dynamic Inventory*), Mutasi State Stok, & Pembatalan Item Keranjang (*Void Item*)**.
7. **Versi 2b (Operasi Berkas / File I/O & Persistensi Data Permanen)**:
   - **Versi 2b10**: Membaca Master Katalog Produk dari Berkas CSV (`katalog.csv`).
   - **Versi 2b20**: Mencatat Riwayat Transaksi Permanen (*Append Mode* `riwayat_transaksi.csv`).
   - **Versi 2b21**: Pembuatan Berkas Nota Digital Mandiri (`struk_TRX001.txt`).
   - **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
8. **Versi 3a**: Pemrograman Berorientasi Objek Murni (Class `Barang`, `Transaksi`, `Kasir`, Enkapsulasi, Konstruktor).

---

## 4. Fokus Pengembangan Versi 2a40 & Diagram Alir Sistem

Pada Versi 2a40, sistem kasir menambahkan mekanisme mutasi data stok secara dinamis di memori utama (RAM).

### Diagram Alir Program Kasir Versi 2a40 (Standar ISO 5807)

```mermaid
flowchart TD
    Start([MULAI: main()]) --> PrepMaster{{"Preparation: Inisialisasi Master Data 4 Produk (Kode, Nama, Kategori, Harga, Stok) & Akumulator Sesi"}}
    PrepMaster --> CallHeader[/Output: Panggil tampilkanHeaderProgram()/]
    CallHeader --> LoopSesiStart[Process: totalPelangganDilayani++]

    %% Sesi Transaksi Pelanggan Mandiri
    LoopSesiStart --> CallSesi[Process: layaniTransaksiPelanggan(noPelanggan, ..., stokBarang)]
    CallSesi --> TampilEtalase[/Output: Panggil tampilkanEtalase() - Menampilkan Sisa Stok Terkini/]
    TampilEtalase --> InputPilihan[/Input: Pilih Nomor Barang 1..jumlahMaster/]
    InputPilihan --> CheckPilihan{Decision: isPilihanValid(pilihan)?}
    CheckPilihan -- Tidak --> WarnPilihan[/Output: Peringatan Pilihan Tidak Sah/] --> InputPilihan
    CheckPilihan -- Ya --> InputQty[/Input: Masukkan Kuantitas Beli unit > 0/]
    
    InputQty --> CheckQty{Decision: isKuantitasValid(kuantitas)?}
    CheckQty -- Tidak --> WarnQty[/Output: Peringatan Kuantitas Positif/] --> InputQty
    CheckQty -- Ya --> CheckStok{Decision: isStokCukup(stokTersedia, kuantitas)?}
    CheckStok -- Tidak --> WarnStok[/Output: Peringatan Stok Tidak Cukup & Tampilkan Sisa/] --> InputQty

    CheckStok -- Ya --> AddCart[Process: Masukkan Item ke Buffer Keranjang Belanja]
    AddCart --> ConfirmAdd[/Input: Tambah Barang Lain? 1: Ya / 0: Selesai/]
    ConfirmAdd --> CheckConfirm{Decision: isKonfirmasiValid(opsi) && opsi == 1?}
    CheckConfirm -- Ya --> TampilEtalase
    CheckConfirm -- Tidak --> CalcTotal[Process: Hitung Total Tagihan Belanja Bersih]

    %% Pembayaran Tunai & Mutasi Stok
    CalcTotal --> InputBayar[/Input: Masukkan Uang Bayar Tunai/]
    InputBayar --> CheckBayar{Decision: isUangKurang(totalTagihan, uangBayar)?}
    CheckBayar -- Ya --> WarnBayar[/Output: Peringatan Uang Kurang/] --> InputBayar
    CheckBayar -- Tidak --> MutasiStok[Process: Panggil kurangiStokMaster() -> Mutasi stokBarang di RAM]
    
    MutasiStok --> CetakStruk[/Output: Cetak Nota Struk Belanja & Kebijakan Toko/]
    CetakStruk --> ReturnTagihan[Process: Return totalTagihan ke main()]

    %% Evaluasi Loop Sesi di Main
    ReturnTagihan --> AccumulateOmset[Process: totalOmsetHarian += tagihanSesi]
    AccumulateOmset --> InputLanjut[/Input: Layani Pelanggan Berikutnya? 1: Ya / 0: Tutup/]
    InputLanjut --> CheckLanjut{Decision: isKonfirmasiValid(lanjut) && lanjut == 1?}
    CheckLanjut -- Ya --> LoopSesiStart
    CheckLanjut -- Tidak --> CallRecap[/Output: Panggil cetakLaporanRekapitulasi(pelanggan, omset, waktuTutup, stokBarang)/]
    CallRecap --> CallFooter[/Output: Panggil tampilkanFooterProgram()/]
    CallFooter --> End([SELESAI: Program Berhenti])
```

> [!NOTE]
> **PEMBERITAHUAN KODE PENGUJIAN MANDIRI (*NOTICE CALLOUT*):**  
> Pembahasan pada bab ini hanya menyajikan cuplikan arsitektur logika sistem. Seluruh kode program utuh mandiri untuk pengujian fungsi mutasi stok (*Standalone Unit Test Driver*) beserta rekaman keluaran terminalnya dapat dipelajari secara lengkap pada **Bab 11 (Lampiran)** di akhir dokumen ini.

---

## 5. Daftar Data Inventaris Master Toko (Tabel 20 Produk Rujukan)

Berikut adalah tabel inventaris 20 produk resmi Warung Makmur Jaya:

| No | Kode Barang | Nama Produk | Kategori | Stok Gudang | Satuan / Ukuran | Harga Satuan (Rp) |
| :-: | :---: | :--- | :--- | :-: | :---: | :-: |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | 25 | Karung 5 kg | 72.500 |
| 2 | `BRG02` | Beras RojoLele Super 5 kg | Sembako | 18 | Karung 5 kg | 68.000 |
| 3 | `BRG03` | Minyak Goreng Sawit 2 L | Sembako | 40 | Pouch 2 L | 35.000 |
| 4 | `BRG04` | Minyak Goreng Kelapa 1 L | Sembako | 15 | Botol 1 L | 28.500 |
| 5 | `BRG05` | Gula Pasir Kristal Putih 1 kg | Sembako | 50 | Bungkus 1 kg | 17.500 |
| 6 | `BRG06` | Gula Merah Aren Premium 500 g | Sembako | 20 | Bungkus 500 g | 16.000 |
| 7 | `BRG07` | Teh Celup Melati Kotak | Minuman | 60 | Kotak 25 sachet | 8.000 |
| 8 | `BRG08` | Susu UHT Cokelat 1 L | Minuman | 30 | Kotak TetraPak 1 L | 18.000 |
| 9 | `BRG09` | Kopi Bubuk Robusta Lampung 250 g | Minuman | 35 | Pouch 250 g | 22.500 |
| 10 | `BRG10` | Biskuit Gandum Kaleng | Makanan Ringan | 12 | Kaleng 400 g | 27.000 |
| 11 | `BRG11` | Wafer Cokelat Renyah 300 g | Makanan Ringan | 22 | Bungkus 300 g | 15.000 |
| 12 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | 100 | Bungkus 85 g | 3.500 |
| 13 | `BRG13` | Mie Instan Kuah Soto 80 g | Makanan Cepat Saji | 85 | Bungkus 80 g | 3.500 |
| 14 | `BRG14` | Deterjen Bubuk Bersih 800 g | Perlengkapan | 28 | Kantong 800 g | 19.500 |
| 15 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan | 70 | Batang 85 g | 4.500 |
| 16 | `BRG16` | Pasta Gigi Perlindungan Total 150 g | Perlengkapan | 32 | Tube 150 g | 12.500 |
| 17 | `BRG17` | Sabun Cuci Piring Jeruk Nipis 750 ml | Perlengkapan | 45 | Pouch 750 ml | 14.000 |
| 18 | `BRG18` | Sampo Anti Ketombe 170 ml | Perlengkapan | 24 | Botol 170 ml | 21.000 |
| 19 | `BRG19` | Kecap Manis Botol 275 ml | Bumbu Dapur | 30 | Botol 275 ml | 13.000 |
| 20 | `BRG20` | Saus Sambal Pedas 275 ml | Bumbu Dapur | 26 | Botol 275 ml | 11.500 |

---

## 6. PUSAT INSTRUKSI & SPESIFIKASI TUGAS MAHASISWA (CENTRALIZED SPECIFICATION)

> [!IMPORTANT]
> **KLAUSUL PEMBERDAYAAN KODE SEBELUMNYA (*CUMULATIVE REFACTORING*):**  
> Mahasiswa **DIPERBOLEHKAN DAN SANGAT DISARANKAN** menggunakan source code tugas **Versi 2a30** yang telah Anda selesaikan sebelumnya sebagai fondasi dasar!  
> Anda **TIDAK PERLU** membuat program dari nol:
> 1. Salin berkas tugas Anda `Program_Kasir_2a30_<NPM>` menjadi `Program_Kasir_2a40_<NPM>`.
> 2. Tetap pertahankan 10 produk pilihan etalase Anda beserta array stok dan satuannya.
> 3. Tambahkan fungsi validasi predikat `isStokCukup_NPM()` sebelum memasukkan barang ke keranjang.
> 4. Tambahkan prosedur mutasi `kurangiStokMaster_NPM()` setelah pembayaran lunas.
> 5. Tambahkan fitur pembatalan item keranjang belanja (*Void Cart Item*) melalui `batalkanItemKeranjang_NPM()`.
> 6. Pastikan fungsi `main()` Anda tetap sangat ringkas (**kurang dari 35 baris kode**).

---

### A. Fitur pada Program Contoh (Baseline Dosen)

Program acuan dosen pada Versi 2a40 mengimplementasikan baseline berikut:

| No | Komponen Baseline | Jenis Subprogram / Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Master Data Inventaris** | Variabel Array Paralel 4 Produk | Memuat 4 barang acak baru ganjil-genap non-sekuensial:<br>1. `BRG04`: Minyak Goreng Kelapa (Rp 28.500 \| Stok: 15)<br>2. `BRG19`: Kecap Manis Botol (Rp 13.000 \| Stok: 30)<br>3. `BRG10`: Biskuit Gandum Kaleng (Rp 27.000 \| Stok: 12)<br>4. `BRG13`: Mie Instan Kuah Soto (Rp 3.500 \| Stok: 85) | Mendemonstrasikan variasi komposisi inventaris toko lintas sesi. |
| 2 | **Atribut Hilang (*The Missing Code*)** | Data Omitted | Atribut **Satuan / Ukuran Produk** sengaja dihilangkan pada contoh acuan dosen. | Melatih mahasiswa melengkapi tipe data teks (`string`) mandiri. |
| 3 | **Predikat Ketersediaan Stok** | `bool isStokCukup(int stokTersedia, int kuantitasBeli)` | Mengembalikan `true` jika `kuantitasBeli <= stokTersedia`. Mengembalikan `false` jika melebihi stok fisik. | Defensive guarding terhadap bahaya pemesanan melebihi stok riil toko (*overselling*). |
| 4 | **Mutasi Stok Master di RAM** | `void kurangiStokMaster(int stok[], const int keranjangIdx[], const int keranjangQty[], int nItem)` | Mengurangi nilai stok pada array master toko secara in-place di RAM setelah pembayaran lunas. | Menanamkan konsep *State Mutation* dan *In-Memory Data Persistence*. |
| 5 | **Etalase Berkolom Stok** | `void tampilkanEtalase(...)` | Menampilkan etalase 6 kolom: No, Kode, Nama Produk, Kategori, Stok Sisa, dan Harga Satuan. | Memberikan transparansi sisa stok yang terus berkurang secara real-time. |
| 6 | **Orkestrator Sesi Kasir** | `int layaniTransaksiPelanggan(...)` | Menerima array stok master sebagai parameter referensi, memvalidasi stok, memutasi stok pasca bayar, mencetak nota, dan me-return tagihan bersih. | Mempertahankan arsitektur *Clean Main* dengan panjang fungsi `main()` < 35 baris. |
| 7 | **Rekapitulasi Shift Kasir** | `void cetakLaporanRekapitulasi(...)` | Mencetak rekapitulasi shift, total omset harian, jumlah transaksi, dan ringkasan sisa stok akhir master produk. | Menyajikan laporan audit penutupan operasional kasir secara terisolasi. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

Mahasiswa wajib melengkapi dan memodifikasi program acuan dosen dengan ketentuan matriks berikut:

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **MOD-2A40-01** | **Ekspansi Master Etalase** | Array 1D Paralel (10 Produk) | Memperluas katalog produk menjadi tepat 10 barang acak bebas dari tabel master 20 produk. Pertahankan 4 produk dosen dan tambahkan 6 produk baru bebas. | Inisialisasi data | 10 produk etalase aktif di RAM. |
| **MOD-2A40-02** | **Satuan Ukuran Produk** | Array 1D `string satuanBarang_NPM[]` | Melengkapi atribut satuan ukuran (misal: "Botol 1 L", "Pouch 250 g", "Karung 5 kg") yang sengaja dihilangkan dosen (*The Missing Code Method*). | Inisialisasi data | Array string satuan produk master. |
| **MOD-2A40-03** | **Tampilan Etalase 7 Kolom** | Prosedur `tampilkanEtalase_NPM(...)` | Memodifikasi pencetakan etalase menjadi 7 kolom simetris: No, Kode, Nama Produk, Kategori, Stok, Satuan, dan Harga Satuan. | Array data inventaris lengkap (termasuk stok dan satuan) | Tampilan katalog etalase 7 kolom presisi. |
| **MOD-2A40-04** | **Predikat Ketersediaan Stok** | Fungsi Predikat `isStokCukup_NPM(...)` | Mengevaluasi apakah stok mencukupi untuk kuantitas yang diminta konsumen (`kuantitasBeli <= stokTersedia`). Jika tidak, cetak pesan sisa stok yang tersedia. | `int stokTersedia, int kuantitasBeli` | `bool` (`true` jika cukup, `false` jika tidak cukup). |
| **MOD-2A40-05** | **Fitur Pembatalan Item Keranjang** | Prosedur `batalkanItemKeranjang_NPM(...)` | Menyediakan opsi bagi kasir untuk membatalkan/menghapus 1 barang belanjaan dari buffer keranjang sebelum proses bayar (*Void Cart Item*). | Buffer keranjang belanja lokal & nomor indeks item yang dibatalkan | Buffer keranjang ter-update dengan item terhapus. |
| **MOD-2A40-06** | **Mutasi Stok Master di RAM** | Prosedur `kurangiStokMaster_NPM(...)` | Mengurangi stok pada array master toko di RAM setelah pembayaran lunas (`stok[idx] -= qty`). | `int stokMaster[], int keranjangIdx[], int keranjangQty[], int nItem` | `void` (Array stok master termutasi secara in-place di RAM). |
| **MOD-2A40-07** | **Kalkulasi Diskon NPM** | Fungsi `hitungDiskonTransaksi_NPM(...)` | Memberikan diskon jika belanja kotor $\ge$ Rp 100.000: NPM Ganjil diskon 5%, NPM Genap diskon 10%. Belanja < Rp 100.000 diskon Rp 0. | `int totalKotor, string npmMahasiswa` | `int` (Nominal potongan diskon Rupiah). |
| **MOD-2A40-08** | **Format Mata Uang Rupiah** | Fungsi `formatRupiah_NPM(...)` | Mengubah integer angka uang menjadi format string Rupiah rapi dengan pemisah ribuan titik (contoh: `28500` -> `"Rp 28.500"`). | `int nominal` | `string` (Representasi teks mata uang Rupiah). |
| **MOD-2A40-09** | **Audit Stok Kritis Shift** | Prosedur `peringatanStokKritis_NPM(...)` | Menampilkan daftar produk yang memiliki sisa stok $\le 10$ unit pada awal program dan di akhir rekapitulasi shift kasir. | Array data inventaris & stok master | Tampilan tabel audit produk dengan stok kritis. |
| **MOD-2A40-10** | **Arsitektur Clean Main** | Fungsi Utama `main()` | Memastikan fungsi `main()` tetap berukuran ringkas (**< 35 baris kode**), murni sebagai orkestrator alur program. | Standard arguments | `int` (Exit code 0). |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

Setiap mahasiswa wajib menampilkan data identitas diri yang dicetak langsung oleh program:
* **Header Program (Spanduk Awal)**: Menampilkan spanduk Warung Makmur Jaya, alamat Jl. ZA. Pagar Alam No. 9-11 (Universitas Teknokrat Indonesia), WhatsApp `0811-7200-2026`, serta Nama, NPM, dan Kelas Mahasiswa.
* **Footer Program (Penutup)**: Menampilkan status penutupan shift kasir dan watermark pengembang di akhir keluaran terminal.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

1. Seluruh variabel baru atau subprogram yang dibuat oleh mahasiswa wajib diberi akhiran NPM (misal: `stokBarang_22081010099`, `isStokCukup_22081010099`).
2. Berkas kode sumber wajib dinamai: `Program_Kasir_2a40_<NPM>.<ekstensi>`  
   *(Contoh: `Program_Kasir_2a40_22081010099.cpp`, `Program_Kasir_2a40_22081010099.java`, dst)*.

### E. Batasan Ketat Pengerjaan

1. **Dilarang Menggunakan Konsep PBO Murni (Class/Object)**: Modul Versi 2a40 adalah modul penutup paradigma prosedural modular di RAM. Penggunaan Class buatan mahasiswa sendiri dilarang hingga memasuki Seri 3a.
2. **Dilarang Menggunakan Operasi Berkas Permanen (File I/O)**: Manajemen stok pada versi ini murni beroperasi di memori utama (RAM). Penyimpanan berkas disk (`.csv`/`.txt`) adalah fokus materi Seri 2b.
3. **Fungsi `main()` Wajib Ringkas**: Panjang instruksi fungsi `main()` dibatasi ketat maksimal 35 baris kode.

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Parameter Pemeriksaan Kelayakan | Target Capaian | Status Mandiri |
| :-: | :--- | :--- | :-: |
| 1 | Master etalase diperluas menjadi tepat 10 produk acak bebas dari tabel 20 inventaris toko. | 10 Produk | [ ] Ya / [ ] Tidak |
| 2 | Atribut Satuan Ukuran (`satuanBarang_NPM[]`) telah ditambahkan dan tampil di etalase 7 kolom. | Terpasang | [ ] Ya / [ ] Tidak |
| 3 | Fungsi predikat `isStokCukup_NPM()` aktif menolak pembelian yang melebihi sisa stok fisik. | Terverifikasi | [ ] Ya / [ ] Tidak |
| 4 | Prosedur `kurangiStokMaster_NPM()` memutasi stok master di RAM setelah pembayaran lunas. | Mutasi Berhasil | [ ] Ya / [ ] Tidak |
| 5 | Sisa stok barang pada transaksi Sesi 2 berkurang secara akurat mengikuti hasil transaksi Sesi 1. | Konsisten | [ ] Ya / [ ] Tidak |
| 6 | Fitur pembatalan item keranjang (`batalkanItemKeranjang_NPM()`) berfungsi dengan benar. | Teruji | [ ] Ya / [ ] Tidak |
| 7 | Fungsi diskon paritas NPM dan format mata uang Rupiah terpasang pada struk nota belanja. | Akurat | [ ] Ya / [ ] Tidak |
| 8 | Prosedur audit stok kritis (`peringatanStokKritis_NPM()`) mendeteksi stok $\le 10$ unit. | Terdeteksi | [ ] Ya / [ ] Tidak |
| 9 | Panjang fungsi `main()` sangat ringkas (< 35 baris kode) dan bebas dari logika detail keranjang. | < 35 Baris | [ ] Ya / [ ] Tidak |
| 10 | Watermark Nama, NPM, dan Kelas tercetak pada Header dan Footer keluaran terminal. | Lengkap | [ ] Ya / [ ] Tidak |

---

## 7. Glosarium Istilah IT & Pemrograman

Berikut adalah tabel istilah teknis yang digunakan di dalam modul Versi 2a40:

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **In-Memory State Mutation** | Proses pengubahan nilai variabel atau struktur data yang disimpan langsung di memori kerja komputer (RAM) selama program berjalan aktif. |
| 2 | **Inventory Consistency** | Kondisi di mana pencatatan data stok barang di sistem komputasi kasir selalu selaras dan cocok dengan kuantitas fisik barang yang tersedia di rak toko. |
| 3 | **Overselling Prevention** | Mekanisme validasi sistem kasir untuk mencegah penjualan barang melebihi kuantitas stok riil yang tersedia di gudang atau etalase toko. |
| 4 | **Void Cart Item** | Pembatalan atau penghapusan satu item barang yang sebelumnya telah dimasukkan ke dalam keranjang belanja sebelum konsumen menyelesaikan pembayaran. |
| 5 | **Pass-by-Reference Mutex** | Teknik pemanggilan subprogram di mana alamat memori variabel diteruskan ke parameter fungsi, sehingga perubahan nilai di dalam fungsi langsung memodifikasi variabel pemanggil aslinya. |
| 6 | **Two-Phase Commit in RAM** | Pola transaksi di mana stok barang diperiksa ketersediaannya terlebih dahulu (*check phase*), dan pengurangan stok baru dieksekusi secara permanen setelah pembayaran tunai dinyatakan sah (*commit phase*). |
| 7 | **Reorder Point / Safety Stock** | Batas ambang minimum kuantitas stok barang (dalam kasus ini: $\le 10$ unit) yang menjadi indikator bahwa kasir atau manajemen toko harus segera memesan kembali barang tersebut ke distributor. |

---

## 8. Panduan Pengujian Mandiri Mahasiswa (*Black Box Testing Suite*)

Mahasiswa wajib menguji kebenaran programnya menggunakan tabel skenario pengujian berikut sebelum mengumpulkan tugas:

| ID Uji | Kategori Uji | Fitur yang Diuji | Skenario Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Kelulusan |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC-2A40-01** | **Audit Stok Awal** | Prosedur `peringatanStokKritis_NPM(...)`. | Program pertama kali dijalankan. | Sistem menampilkan spanduk toko dan mendeteksi produk yang memiliki stok awal kritis ($\le 10$ unit). | **PASS** jika stok kritis terdeteksi tepat di awal. |
| **TC-2A40-02** | **Guarding Stok Tidak Cukup** | Evaluasi `isStokCukup_NPM(...)`. | Pilih Biskuit Gandum (stok: 12). Input kuantitas: `15`. | Sistem menolak kuantitas 15 dan mencetak: `[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: 12 unit.` | **PASS** jika kuantitas melebihi stok ditolak sistem. |
| **TC-2A40-03** | **Orkestrasi Sesi 1 & Mutasi Stok** | Pembelian sah Sesi 1 & eksekusi `kurangiStokMaster_NPM(...)`. | Beli Minyak Kelapa (Rp 28.500) x 2 unit + Biskuit Gandum (Rp 27.000) x 2 unit. Total: Rp 111.000. Bayar Rp 150.000. | Transaksi Sesi 1 lunas, struk nota belanja tercetak, dan stok master di RAM berkurang: Minyak Kelapa (15 -> 13), Biskuit (12 -> 10). | **PASS** jika transaksi lunas dan stok berkurang presisi. |
| **TC-2A40-04** | **Kontinuitas Sisa Stok Sesi 2** | Verifikasi sisa stok pada etalase Sesi 2. | Pilih lanjut sesi `1`. Masuk ke etalase transaksi Sesi 2. | Etalase Sesi 2 secara otomatis menampilkan sisa stok terbaru: Minyak Kelapa tampil `13` (bukan 15), Biskuit tampil `10` (bukan 12). | **PASS** jika etalase Sesi 2 merefleksikan sisa stok riil. |
| **TC-2A40-05** | **Fitur Pembatalan Item Keranjang** | Prosedur `batalkanItemKeranjang_NPM(...)`. | Sesi 2: Masukkan 3 item belanja, lalu pilih opsi batalkan item ke-2. | Item ke-2 terhapus dari keranjang belanja lokal, total tagihan terhitung ulang hanya untuk 2 item tersisa. | **PASS** jika pembatalan item keranjang berhasil. |
| **TC-2A40-06** | **Diskon Transaksi Berbasis NPM** | Evaluasi diskon pada tugas mahasiswa. | Total belanja kotor $\ge$ Rp 100.000 (Rp 111.000). | Diskon terpotong presisi sesuai paritas NPM (5% Ganjil = Rp 5.550, 10% Genap = Rp 11.100). | **PASS** jika potongan diskon sesuai paritas NPM. |
| **TC-2A40-07** | **Audit Stok Akhir Shift Kasir** | Rekapitulasi penutupan operasional shift. | Kasir memilih opsi tutup shift `0`. | Prosedur rekapitulasi mencetak total omset harian, dan menampilkan daftar produk yang mencapai batas stok kritis pasca transaksi hari ini. | **PASS** jika rekapitulasi omset dan audit sisa stok akurat. |
| **TC-2A40-08** | **Integritas Clean Main Routine** | Audit panjang fungsi `main()`. | Menghitung baris kode fungsi `main()`. | Fungsi `main()` berukuran < 35 baris kode, bebas dari perulangan pengisian keranjang atau mutasi stok manual. | **PASS** jika `main()` ringkas dan bersih. |

---

## 9. Contoh Target Output Terminal (Program Acuan Dosen)

Berikut adalah simulasi keluaran terminal dari program acuan dosen Versi 2a40:

```text
================================================================================
           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA
   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026
================================================================================
MODUL PEMBELAJARAN : Versi 2a40 (Manajemen Stok Dinamis di RAM & Clean Main)
IDENTITAS PROGRAM  : Dosen Pengampu PBO 2026 / 2027 (Baseline Reference)
STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM
--------------------------------------------------------------------------------

================================================================================
                   PELAYANAN TRANSAKSI KONSUMEN #1
================================================================================

--------------------------------------------------------------------------------
                      KATALOG ETALASE PRODUK TOKO AKTIF
--------------------------------------------------------------------------------
No   Kode       Nama Produk                            Kategori         Stok   Harga (Rp)
--------------------------------------------------------------------------------
1    BRG04      Minyak Goreng Kelapa 1 L               Sembako            15        28500
2    BRG19      Kecap Manis Botol 275 ml               Bumbu Dapur        30        13000
3    BRG10      Biskuit Gandum Kaleng                  Makanan Ringan     12        27000
4    BRG13      Mie Instan Kuah Soto 80 g              Makanan Cepat      85         3500
--------------------------------------------------------------------------------
Pilih Nomor Barang (1 - 4): 3
Masukkan Kuantitas Pembelian (unit > 0): 15
[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: 12 unit. Silakan ulangi.
Masukkan Kuantitas Pembelian (unit > 0): 2
>> Biskuit Gandum Kaleng (2 unit) berhasil ditambahkan ke keranjang.

Tambah barang lain ke keranjang? (1: Ya / 0: Selesai): 1

--------------------------------------------------------------------------------
                      KATALOG ETALASE PRODUK TOKO AKTIF
--------------------------------------------------------------------------------
No   Kode       Nama Produk                            Kategori         Stok   Harga (Rp)
--------------------------------------------------------------------------------
1    BRG04      Minyak Goreng Kelapa 1 L               Sembako            15        28500
2    BRG19      Kecap Manis Botol 275 ml               Bumbu Dapur        30        13000
3    BRG10      Biskuit Gandum Kaleng                  Makanan Ringan     12        27000
4    BRG13      Mie Instan Kuah Soto 80 g              Makanan Cepat      85         3500
--------------------------------------------------------------------------------
Pilih Nomor Barang (1 - 4): 1
Masukkan Kuantitas Pembelian (unit > 0): 2
>> Minyak Goreng Kelapa 1 L (2 unit) berhasil ditambahkan ke keranjang.

Tambah barang lain ke keranjang? (1: Ya / 0: Selesai): 0

--------------------------------------------------------------------------------
TOTAL TAGIHAN BELANJA PELANGGAN #1 : Rp 111000
--------------------------------------------------------------------------------
Masukkan Nominal Uang Bayar Tunai (Rp): 100000
[PERINGATAN] Uang pembayaran kurang sebesar Rp 11000! Transaksi belum dapat diselesaikan.
Masukkan Nominal Uang Bayar Tunai (Rp): 150000

================================================================================
                    STRUK BELANJA WARUNG MAKMUR JAYA
   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026
--------------------------------------------------------------------------------
No. Transaksi       : TRX-1611-001
Waktu Transaksi     : 16-11-2026 10:30:00 WIB
Kasir Melayani      : Budi Santoso (Shift Pagi)
--------------------------------------------------------------------------------
No   Nama Barang                            Qty      Harga (Rp)     Subtotal (Rp)
--------------------------------------------------------------------------------
1    Biskuit Gandum Kaleng                  2             27000             54000
2    Minyak Goreng Kelapa 1 L               2             28500             57000
--------------------------------------------------------------------------------
TOTAL TAGIHAN BERSIH                                                       111000
UANG BAYAR TUNAI                                                           150000
UANG KEMBALIAN                                                              39000
================================================================================
INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:
1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).
2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.
3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.
================================================================================

Layani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 1

================================================================================
                   PELAYANAN TRANSAKSI KONSUMEN #2
================================================================================

--------------------------------------------------------------------------------
                      KATALOG ETALASE PRODUK TOKO AKTIF
--------------------------------------------------------------------------------
No   Kode       Nama Produk                            Kategori         Stok   Harga (Rp)
--------------------------------------------------------------------------------
1    BRG04      Minyak Goreng Kelapa 1 L               Sembako            13        28500
2    BRG19      Kecap Manis Botol 275 ml               Bumbu Dapur        30        13000
3    BRG10      Biskuit Gandum Kaleng                  Makanan Ringan     10        27000
4    BRG13      Mie Instan Kuah Soto 80 g              Makanan Cepat      85         3500
--------------------------------------------------------------------------------
Pilih Nomor Barang (1 - 4): 4
Masukkan Kuantitas Pembelian (unit > 0): 4
>> Mie Instan Kuah Soto 80 g (4 unit) berhasil ditambahkan ke keranjang.

Tambah barang lain ke keranjang? (1: Ya / 0: Selesai): 0

--------------------------------------------------------------------------------
TOTAL TAGIHAN BELANJA PELANGGAN #2 : Rp 14000
--------------------------------------------------------------------------------
Masukkan Nominal Uang Bayar Tunai (Rp): 20000

================================================================================
                    STRUK BELANJA WARUNG MAKMUR JAYA
   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026
--------------------------------------------------------------------------------
No. Transaksi       : TRX-1611-002
Waktu Transaksi     : 16-11-2026 10:30:00 WIB
Kasir Melayani      : Budi Santoso (Shift Pagi)
--------------------------------------------------------------------------------
No   Nama Barang                            Qty      Harga (Rp)     Subtotal (Rp)
--------------------------------------------------------------------------------
1    Mie Instan Kuah Soto 80 g              4              3500             14000
--------------------------------------------------------------------------------
TOTAL TAGIHAN BERSIH                                                        14000
UANG BAYAR TUNAI                                                            20000
UANG KEMBALIAN                                                               6000
================================================================================
INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:
1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).
2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.
3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.
================================================================================

Layani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR
       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT
================================================================================
Waktu Penutupan Kasir              : 16-11-2026 10:30:00 WIB
Operator Kasir Bertugas            : Budi Santoso (Kasir Shift Pagi)
Total Pelanggan Dilayani           : 2 Orang
Total Omset Penjualan Bersih       : Rp 125000
--------------------------------------------------------------------------------
Rata-rata Transaksi / Pelanggan    : Rp 62500
Status Kas Laci Transaksi          : BALANCE / COCOK SESUAI SISTEM
--------------------------------------------------------------------------------
AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:
- BRG04: Minyak Goreng Kelapa 1 L  : Sisa 13 unit
- BRG19: Kecap Manis Botol 275 ml  : Sisa 30 unit
- BRG10: Biskuit Gandum Kaleng     : Sisa 10 unit [STATUS: STOK KRITIS!]
- BRG13: Mie Instan Kuah Soto 80 g : Sisa 81 unit
================================================================================
           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP
      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!
================================================================================
Pengembang : TIM DOSEN PBO 2026 / 2027
Status     : Shift Kasir Selesai & Database Buffer Dikosongkan
================================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Format Nama Berkas Jawaban**:
   `Program_Kasir_2a40_<NPM>.<ekstensi>`  
   *(Contoh: `Program_Kasir_2a40_22081010099.cpp`, `Program_Kasir_2a40_22081010099.java`, dst)*.
2. **Media Pengumpulan**:
   Unggah berkas kode sumber ke Google Classroom / LMS resmi universitas pada slot penugasan **Versi 2a40**.
3. **Batas Akhir (*Deadline*)**:
   Sesuai kesepakatan kontrak perkuliahan dan instruksi dosen pengampu.

---

## 11. LAMPIRAN: Kode Program Utuh Mandiri Pengujian (*Standalone Unit Test Driver*)

Berikut adalah kode mandiri yang dapat digunakan mahasiswa untuk menguji keakuratan mutasi stok di RAM secara terisolasi sebelum dihubungkan ke program utama:

```cpp
/**
 * ============================================================================
 * STANDALONE UNIT TEST DRIVER: PENGUJIAN MUTASI STOK DINAMIS DI RAM (VERSI 2a40)
 * ============================================================================
 */
#include <iostream>
#include <string>
#include <cassert>

using namespace std;

// 1. Fungsi Predikat Ketersediaan Stok
bool isStokCukup_Demo(int stokTersedia, int kuantitasBeli) {
    return (kuantitasBeli <= stokTersedia);
}

// 2. Prosedur Mutasi Stok Master di RAM
void kurangiStokMaster_Demo(int stokMaster[], int indeksBarang, int kuantitasBeli) {
    stokMaster[indeksBarang] -= kuantitasBeli;
}

// 3. Prosedur Pembatalan Item Keranjang (Restorasi Stok Simulative)
void batalkanItem_Demo(int stokMaster[], int indeksBarang, int kuantitasBeli) {
    stokMaster[indeksBarang] += kuantitasBeli;
}

int main() {
    cout << "=================================================" << endl;
    cout << "  UNIT TESTING MANDIRI MUTASI STOK RAM V2a40     " << endl;
    cout << "=================================================" << endl;

    // Inisialisasi Stok Master RAM: Biskuit Gandum = 12 unit, Minyak Kelapa = 15 unit
    int stokBiskuit = 12;
    int stokMinyak = 15;

    // Test 1: Evaluasi Pembelian Melebihi Stok
    // Minta 15 kaleng biskuit padahal hanya ada 12 -> Harus false (tertutup)
    bool cekStokGagal = isStokCukup_Demo(stokBiskuit, 15);
    assert(cekStokGagal == false);
    cout << "[TEST 1] Guarding Stok Tidak Cukup (15 > 12) .. [PASS]" << endl;

    // Test 2: Evaluasi Pembelian Sesuai Stok
    // Minta 2 kaleng biskuit dari 12 -> Harus true (lolos)
    bool cekStokLolos = isStokCukup_Demo(stokBiskuit, 2);
    assert(cekStokLolos == true);
    cout << "[TEST 2] Guarding Stok Cukup (2 <= 12) ........ [PASS]" << endl;

    // Test 3: Mutasi Pengurangan Stok di RAM Pasca Transaksi
    // Biskuit dibeli 2 -> Sisa 10. Minyak dibeli 2 -> Sisa 13.
    kurangiStokMaster_Demo(&stokBiskuit, 0, 2);
    kurangiStokMaster_Demo(&stokMinyak, 0, 2);
    assert(stokBiskuit == 10);
    assert(stokMinyak == 13);
    cout << "[TEST 3] Mutasi Pengurangan Stok di RAM ....... [PASS]" << endl;

    // Test 4: Simulasi Pembatalan Item (Void Item)
    // Konsumen membatalkan 1 kaleng biskuit -> Stok kembali 10 + 1 = 11
    batalkanItem_Demo(&stokBiskuit, 0, 1);
    assert(stokBiskuit == 11);
    cout << "[TEST 4] Pembatalan Item Keranjang (Void Item)  [PASS]" << endl;

    cout << "=================================================" << endl;
    cout << "  SELURUH UNIT TEST MUTASI STOK 100% SUKSES!    " << endl;
    cout << "=================================================" << endl;
    return 0;
}
```

**Hasil Keluaran Terminal Pengujian Unit Mandiri:**
```text
=================================================
  UNIT TESTING MANDIRI MUTASI STOK RAM V2a40     
=================================================
[TEST 1] Guarding Stok Tidak Cukup (15 > 12) .. [PASS]
[TEST 2] Guarding Stok Cukup (2 <= 12) ........ [PASS]
[TEST 3] Mutasi Pengurangan Stok di RAM ....... [PASS]
[TEST 4] Pembatalan Item Keranjang (Void Item)  [PASS]
=================================================
  SELURUH UNIT TEST MUTASI STOK 100% SUKSES!    
=================================================
```
