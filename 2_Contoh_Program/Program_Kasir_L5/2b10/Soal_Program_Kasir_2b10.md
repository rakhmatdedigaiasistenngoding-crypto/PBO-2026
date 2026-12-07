# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Panduan Tugas Mahasiswa - Versi 2b10 (Operasi Berkas Teks CSV: Ingesti Master Katalog `katalog_master.csv` & Deserialisasi ke Memori RAM)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Operasi Berkas (File I/O) & Persistensi Data Eksternal  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 16-11-2026  
**Lokasi Bisnis:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Setelah sukses menyelesaikan seluruh modul **Seri 2a** hingga Versi 2a40 (*Manajemen Stok Dinamis di RAM & Clean Main Architecture*), sistem kasir Warung Makmur Jaya telah memiliki arsitektur modular yang solid. Seluruh fungsi transaksi kasir bekerja dengan presisi di memori kerja komputer (RAM).

Namun, saat Pak Budi bersama tim pengelola toko ritel di seputaran kampus Universitas Teknokrat Indonesia mulai mengoperasikan sistem ini setiap hari, mereka menemukan kendala operasional yang sangat mendasar:

> *"Mas dan Mbak Programmer, arsitektur modular kita di Seri 2a kemarin sudah sangat rapi dan fungsional. Tapi ada satu kelemahan besar yang merepotkan operasional harian toko kita:*
> 
> *Setiap kali ada barang baru datang dari distributor, harga sembako naik-turun, atau stok fisik di gudang diisi ulang (*restock*), saya harus memanggil programmer untuk **MENGUBAH SOURCE CODE DAN MENGOMPILASI ULANG PROGRAM**!*
> 
> *Data barang di toko kita masih **DI-HARDCODE** (ditanam mati) di dalam kode program array memori utama. Akibatnya:*
> 1. *Staf kasir atau staf gudang biasa tidak bisa memperbarui daftar barang secara mandiri.*
> 2. *Jika listrik padam atau program ditutup, seluruh histori data tidak memiliki jejak penyimpanan berkas.*
> 3. *Program aplikasi (*Application Logic*) tercampur aduk dengan data inventaris (*Business Data Store*).*
> 
> *Di industri perangkat lunak modern, data barang harus dipisahkan sepenuhnya dari kode program ke dalam **BERKAS PENYIMPANAN EKSTERNAL (FILE I/O)** berformat standar industri: **CSV (Comma-Separated Values)** bernama `katalog_master.csv`!*
> 
> *Saat program kasir pertama kali dinyalakan di pagi hari, fungsi utama kasir harus memanggil subprogram:*
> ```cpp
> int muatKatalogDariCSV(const string& namaBerkas, string kode[], string nama[], string kategori[], int harga[], int stok[], int kapasitasMaksimal);
> ```
> *Fungsi ini membuka berkas fisik `katalog_master.csv`, membaca baris demi baris, memecah teks berdasarkan pemisah koma, mengubah teks harga dan stok menjadi angka bulat, lalu menyimpannya ke dalam array memori utama (RAM) untuk melayani transaksi kasir harian.*
> 
> *Jika berkas CSV tersebut tidak sengaja hilang atau salah letak, sistem kasir harus memiliki mekanisme pengamanan (*Defensive File Guarding*) yang ramah pengguna, bukan langsung error atau mogok (*crash*)!*
> 
> *Inilah langkah awal kita memasuki **Seri 2b: Operasi Berkas & Persistensi Data**!"*

Sebagai Software Engineer profesional, Anda memahami bahwa kebutuhan Pak Budi menuntut implementasi teknik **File Stream Ingestion**, **Text Deserialization**, **Token Parsing**, dan **Defensive Exception Handling**. Inilah fondasi kompetensi pada **Versi 2b10**, gerbang pembuka dari materi penyimpanan berkas permanen sebelum mahasiswa melangkah ke pencatatan riwayat transaksi penjualan permanen pada Versi 2b20 dan paradigma PBO Murni pada Seri 3a.

---

## 2. Analisis Kebutuhan Sistem (Software Requirements)

Berdasarkan narasi kebutuhan di atas, sistem kasir Versi 2b10 menetapkan spesifikasi fungsional berikut:

1. **Pemisahan Logika dan Data (*Separation of Concerns*)**:
   * Kode program kasir tidak lagi memuat data master barang yang di-hardcode di dalam sintaks array.
   * Seluruh master katalog produk disimpan dalam berkas fisik eksternal `katalog_master.csv`.
2. **Defensive File Guarding & Graceful Termination**:
   * Sistem kasir memeriksa apakah berkas `katalog_master.csv` dapat dibuka dengan aman.
   * Jika berkas tidak ditemukan atau rusak, program mencetak pesan kesalahan yang jelas dan berhenti secara elegan (*graceful exit*) tanpa mengalami kegagalan fatal (*crash*).
3. **Mekanisme Parsing & Deserialisasi Baris CSV**:
   * Sistem mengabaikan baris pertama (*Header Line*: `kode,nama,kategori,harga,stok`).
   * Membaca baris data produk demi baris hingga akhir berkas (*End-of-File / EOF*).
   * Memecah setiap baris menjadi token-token data menggunakan pembatas tanda koma (`,`).
   * Melakukan pembersihan karakter tak kasat mata (*whitespace trimming*).
   * Mengonversi token string numerik (harga dan stok) menjadi bilangan bulat bertipe integer (`int`).
4. **Integrasi Penuh Transaksi Multi-Sesi Seri 2a**:
   * Seluruh fungsionalitas transaksi kasir dari Versi 2a40 (stok dinamis di RAM, keranjang belanja, pembatalan item belanja, guarding uang kurang, cetak struk nota, dan audit shift) tetap berjalan 100% menggunakan data yang telah dimuat dari berkas CSV.
5. **Clean Main Architecture Tetap Dipertahankan**:
   * Fungsi `main()` tetap berukuran sangat ringkas (**kurang dari 35 baris kode**), murni bertindak sebagai orkestrator tingkat tinggi.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

Berikut adalah peta jalan lengkap evolusi kode dari dasar sekuensial hingga arsitektur PBO modern:

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a**: Modularisasi Fungsi & Prosedur di RAM (`2a10` - `2a40`: modular etalase, return value, predikat boolean, clean main, hingga in-memory stock mutation).
7. 🎯 **Versi 2b (Operasi Berkas / File I/O & Persistensi Data Permanen)**:
   - 🎯 **Versi 2b10 (Fokus Modul Ini)**: **Membaca Master Katalog Produk dari Berkas Teks CSV (`katalog_master.csv`) & Deserialisasi ke Array RAM**.
   - **Versi 2b20**: Mencatat Riwayat Transaksi Penjualan Permanen (*Append Mode* `riwayat_transaksi.csv`).
   - **Versi 2b21**: Pembuatan Berkas Nota Digital Mandiri (*Single Invoice File* `struk_TRX001.txt`).
   - **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
8. **Versi 3a**: Pemrograman Berorientasi Objek Murni (Class `Barang`, `Transaksi`, `Kasir`, Enkapsulasi, Konstruktor).

---

## 4. Fokus Pengembangan Versi 2b10 & Diagram Alir Sistem

Pada Versi 2b10, sistem kasir beralih dari inisialisasi data hardcode ke pembacaan data fisik berkas CSV.

### Cuplikan Logika Ingesti Berkas CSV (Snippet Konseptual)

```cpp
// Cuplikan ringkas pembacaan berkas teks CSV ke array RAM
int muatKatalogDariCSV(const string& namaBerkas, string kode[], string nama[], 
                       string kategori[], int harga[], int stok[], int kapasitasMaks) {
    ifstream berkas(namaBerkas);
    if (!berkas.is_open()) return -1; // Berkas tidak ditemukan (Defensive Guarding)

    string baris;
    getline(berkas, baris); // Lewati baris header CSV
    int jumlah = 0;
    while (getline(berkas, baris) && jumlah < kapasitasMaks) {
        // Parsing token koma dan deserialisasi tipe data string -> int
        // Simpan ke kode[jumlah], nama[jumlah], kategori[jumlah], harga[jumlah], stok[jumlah]
        jumlah++;
    }
    berkas.close();
    return jumlah;
}
```

### Diagram Alir Program Kasir Versi 2b10 (Standar ISO 5807)

```mermaid
flowchart TD
    Start([MULAI: main()]) --> PrepVars{{"Preparation: Inisialisasi Buffer Array RAM & Variabel Sesi Kasir"}}
    PrepVars --> CallHeader[/Output: Panggil tampilkanHeaderProgram()/]
    
    %% Operasi Berkas Eksternal
    CallHeader --> IngestCSV[Process: Panggil muatKatalogDariCSV('katalog_master.csv', ...)]
    IngestCSV --> CheckFile{Decision: Apakah Berkas Berhasil Dibuka? jumlahProduk > 0?}
    CheckFile -- Tidak (Error) --> WarnFile[/Output: Peringatan Berkas Tidak Ditemukan / Rusak/]
    WarnFile --> CallFooterExit[/Output: Panggil tampilkanFooterProgram()/]
    CallFooterExit --> TerminateFail([SELESAI: Exit Code 1 / Berhenti])
    
    %% Alur Transaksi Normal Jika Berkas Berhasil Dimuat
    CheckFile -- Ya (Sukses) --> InfoLoad[/Output: Informasi Sukses Memuat N Produk dari CSV/]
    InfoLoad --> LoopSesiStart[Process: totalPelangganDilayani++]
    
    %% Sesi Transaksi Pelanggan Mandiri
    LoopSesiStart --> CallSesi[Process: layaniTransaksiPelanggan(noPelanggan, ..., stokBarang)]
    CallSesi --> ReturnTagihan[Process: Return totalTagihan dari Sesi Kasir]
    ReturnTagihan --> AccumulateOmset[Process: totalOmsetHarian += tagihanSesi]
    
    %% Evaluasi Loop Sesi di Main
    AccumulateOmset --> InputLanjut[/Input: Layani Pelanggan Berikutnya? 1: Ya / 0: Tutup/]
    InputLanjut --> CheckLanjut{Decision: isKonfirmasiValid(lanjut) && lanjut == 1?}
    CheckLanjut -- Ya --> LoopSesiStart
    CheckLanjut -- Tidak --> CallRecap[/Output: Panggil cetakLaporanRekapitulasi(pelanggan, omset, waktuTutup, stokBarang)/]
    CallRecap --> CallFooter[/Output: Panggil tampilkanFooterProgram()/]
    CallFooter --> End([SELESAI: Program Berhenti Sukses])
```

> [!NOTE]
> **PEMBERITAHUAN KODE PENGUJIAN MANDIRI (*NOTICE CALLOUT*):**  
> Pembahasan pada bab ini hanya menyajikan cuplikan arsitektur logika sistem. Seluruh kode program utuh mandiri untuk pengujian fungsi pembacaan berkas CSV (*Standalone Unit Test Driver*) beserta rekaman keluaran terminalnya dapat dipelajari secara lengkap pada **Bab 11 (Lampiran)** di akhir dokumen ini.

---

## 5. Daftar Data Inventaris Master Toko (Tabel 20 Produk Rujukan)

Berikut adalah tabel inventaris 20 produk resmi Warung Makmur Jaya yang menjadi rujukan pembuatan berkas CSV:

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
> Mahasiswa **DIPERBOLEHKAN DAN SANGAT DISARANKAN** menggunakan source code tugas **Versi 2a40** yang telah Anda selesaikan sebelumnya sebagai fondasi dasar!  
> Anda **TIDAK PERLU** membuat program dari nol:
> 1. Salin berkas tugas Anda `Program_Kasir_2a40_<NPM>` menjadi `Program_Kasir_2b10_<NPM>`.
> 2. Hapus seluruh blok inisialisasi hardcode array produk dari dalam fungsi `main()`.
> 3. Buat berkas data eksternal `katalog_master_<NPM>.csv` yang berisi tepat 10 produk pilihan bebas Anda dari tabel 20 inventaris master dengan 6 kolom lengkap (`kode,nama,kategori,harga,stok,satuan`).
> 4. Tambahkan fungsi `muatKatalogDariCSV_NPM(...)` untuk membaca dan mem-parse berkas CSV Anda.
> 5. Hubungkan hasil pembacaan berkas tersebut ke alur transaksi kasir yang sudah ada.
> 6. Pastikan fungsi `main()` Anda tetap sangat ringkas (**kurang dari 35 baris kode**).

---

### A. Fitur pada Program Contoh (Baseline Dosen)

Program acuan dosen pada Versi 2b10 mengimplementasikan baseline berikut:

| No | Komponen Baseline | Jenis Subprogram / Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Sumber Data Eksternal** | Berkas Fisik `katalog_master.csv` | Memuat 4 barang acak baru ganjil-genap non-sekuensial dengan 5 kolom:<br>`kode,nama,kategori,harga,stok`<br>1. `BRG02`: Beras RojoLele Super 5 kg (Rp 68.000 \| Stok: 18)<br>2. `BRG07`: Teh Celup Melati Kotak (Rp 8.000 \| Stok: 60)<br>3. `BRG18`: Sampo Anti Ketombe 170 ml (Rp 21.000 \| Stok: 24)<br>4. `BRG05`: Gula Pasir Kristal Putih 1 kg (Rp 17.500 \| Stok: 50) | Memperkenalkan pemisahan permanen antara kode program (*logic*) dan berkas data (*data store*). |
| 2 | **Atribut Hilang (*The Missing Code*)** | Kolom CSV Omitted | Kolom **Satuan / Ukuran Produk** sengaja dihilangkan dari berkas `katalog_master.csv` acuan dosen. | Melatih mahasiswa memodifikasi parser CSV untuk menangani kolom tambahan secara mandiri. |
| 3 | **Fungsi Ingesti Berkas CSV** | `int muatKatalogDariCSV(namaBerkas, kode[], nama[], kategori[], harga[], stok[], kapasitas)` | Membuka stream berkas, melewati baris header, memecah token koma, melakukan konversi string ke integer, dan mengembalikan jumlah produk yang berhasil dimuat. | Menanamkan konsep dasar operasi berkas teks (*File Stream*), tokenizing, dan deserialisasi data. |
| 4 | **Defensive File Guarding** | Validasi `is_open()` / File Check | Memeriksa apakah berkas berhasil dibuka. Jika gagal, mencetak pesan galat informatif dan mengembalikan nilai `-1` sebagai sinyal terminasi program. | Mencegah program mengalami kegagalan fatal (*crash*) saat berkas fisik tidak ditemukan. |
| 5 | **Buffer Dinamis di RAM** | Array Paralel Penampung | Data dari berkas CSV disalin ke array paralel di memori utama (RAM) agar operasi kasir cepat tanpa pembacaan disk berulang. | Mengajarkan pola caching data eksternal ke memori kerja untuk efisiensi komputasi. |
| 6 | **Orkestrator Sesi Kasir** | `int layaniTransaksiPelanggan(...)` | Menerima array stok master hasil pembacaan berkas CSV, memvalidasi stok, memutasi stok pasca bayar, mencetak nota, dan me-return tagihan bersih. | Mempertahankan arsitektur *Clean Main* dengan panjang fungsi `main()` < 35 baris. |
| 7 | **Rekapitulasi Shift Kasir** | `void cetakLaporanRekapitulasi(...)` | Mencetak rekapitulasi shift, total omset harian, jumlah transaksi, dan ringkasan sisa stok akhir master produk. | Menyajikan laporan audit penutupan operasional kasir secara terisolasi. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

Mahasiswa wajib melengkapi dan memodifikasi program acuan dosen dengan ketentuan matriks berikut:

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **MOD-2B10-01** | **Berkas CSV Mandiri** | Berkas Teks `katalog_master_<NPM>.csv` | Membuat berkas CSV mandiri yang memuat tepat 10 barang acak bebas dari tabel master 20 produk (pertahankan 4 produk dosen dan tambahkan 6 produk baru). Format baris: 6 kolom lengkap (`kode,nama,kategori,harga,stok,satuan`). | Berkas teks eksternal | Berkas fisik `katalog_master_<NPM>.csv`. |
| **MOD-2B10-02** | **Kolom Satuan Ukuran** | Array 1D `string satuanBarang_NPM[]` | Melengkapi atribut satuan ukuran (misal: "Karung 5 kg", "Pouch 2 L", "Kotak 25 sachet") pada baris CSV dan menampungnya ke array string (*The Missing Code Method*). | Data baris berkas CSV | Array string satuan produk master di RAM. |
| **MOD-2B10-03** | **Fungsi Ingesti CSV Mandiri** | `int muatKatalogDariCSV_NPM(...)` | Membaca berkas `katalog_master_<NPM>.csv`, melewati header, memecah 6 token koma per baris, mengonversi harga dan stok ke integer, dan menyimpan ke 6 array paralel. | `string namaBerkas, string kode[], string nama[], string kat[], int harga[], int stok[], string satuan[], int max` | `int` (Jumlah produk yang berhasil dimuat, atau `-1` jika gagal). |
| **MOD-2B10-04** | **Tampilan Etalase 7 Kolom** | Prosedur `tampilkanEtalase_NPM(...)` | Memodifikasi pencetakan etalase menjadi 7 kolom simetris: No, Kode, Nama Produk, Kategori, Stok, Satuan, dan Harga Satuan berdasarkan data yang dimuat dari CSV. | Array data inventaris lengkap (termasuk stok dan satuan) | Tampilan katalog etalase 7 kolom presisi. |
| **MOD-2B10-05** | **Predikat Ketersediaan Stok** | Fungsi Predikat `isStokCukup_NPM(...)` | Mengevaluasi apakah stok mencukupi untuk kuantitas yang diminta konsumen (`kuantitasBeli <= stokTersedia`). Jika tidak, cetak pesan sisa stok yang tersedia. | `int stokTersedia, int kuantitasBeli` | `bool` (`true` jika cukup, `false` jika tidak cukup). |
| **MOD-2B10-06** | **Mutasi Stok Master di RAM** | Prosedur `kurangiStokMaster_NPM(...)` | Mengurangi stok pada array master toko di RAM setelah pembayaran lunas (`stok[idx] -= qty`). | `int stokMaster[], int keranjangIdx[], int keranjangQty[], int nItem` | `void` (Array stok master termutasi secara in-place di RAM). |
| **MOD-2B10-07** | **Fitur Pembatalan Item Keranjang** | Prosedur `batalkanItemKeranjang_NPM(...)` | Menyediakan opsi bagi kasir untuk membatalkan/menghapus 1 barang belanjaan dari buffer keranjang sebelum proses bayar (*Void Cart Item*). | Buffer keranjang belanja lokal & nomor indeks item yang dibatalkan | Buffer keranjang ter-update dengan item terhapus. |
| **MOD-2B10-08** | **Kalkulasi Diskon NPM & Format Rupiah** | Fungsi `hitungDiskonTransaksi_NPM(...)` & `formatRupiah_NPM(...)` | Diskon belanja $\ge$ Rp 100.000: NPM Ganjil 5%, NPM Genap 10%. Format angka uang menjadi string rapi dengan pemisah ribuan titik (contoh: `"Rp 68.000"`). | Nominal angka integer | Diskon integer & teks string Rupiah berformat. |
| **MOD-2B10-09** | **Audit Stok Kritis Shift** | Prosedur `peringatanStokKritis_NPM(...)` | Menampilkan daftar produk yang memiliki sisa stok $\le 10$ unit saat pertama kali selesai membaca berkas CSV dan di akhir rekapitulasi shift kasir. | Array data inventaris & stok master | Tampilan tabel audit produk dengan stok kritis. |
| **MOD-2B10-10** | **Arsitektur Clean Main** | Fungsi Utama `main()` | Memastikan fungsi `main()` tetap berukuran ringkas (**< 35 baris kode**), murni sebagai orkestrator alur program. | Standard arguments | `int` (Exit code 0). |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

Setiap mahasiswa wajib menampilkan data identitas diri yang dicetak langsung oleh program:
* **Header Program (Spanduk Awal)**: Menampilkan spanduk Warung Makmur Jaya, alamat Jl. ZA. Pagar Alam No. 9-11 (Universitas Teknokrat Indonesia), WhatsApp `0811-7200-2026`, serta Nama, NPM, dan Kelas Mahasiswa.
* **Footer Program (Penutup)**: Menampilkan status penutupan shift kasir dan watermark pengembang di akhir keluaran terminal.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

1. Seluruh variabel baru atau subprogram yang dibuat oleh mahasiswa wajib diberi akhiran NPM (misal: `satuanBarang_22081010099`, `muatKatalogDariCSV_22081010099`).
2. Berkas kode sumber dan berkas data CSV wajib dinamai:
   * Kode Sumber: `Program_Kasir_2b10_<NPM>.<ekstensi>` *(Contoh: `Program_Kasir_2b10_22081010099.cpp`, `Program_Kasir_2b10_22081010099.java`, dst)*.
   * Berkas Data CSV: `katalog_master_<NPM>.csv`.

### E. Batasan Ketat Pengerjaan

1. **Dilarang Menggunakan Konsep PBO Murni (Class/Object)**: Modul Versi 2b10 masih beroperasi dalam paradigma prosedural-modular terstruktur. Penggunaan Class buatan mahasiswa sendiri dilarang hingga memasuki Seri 3a.
2. **Wajib Membaca Data Melalui Berkas CSV**: Dilarang keras menanamkan data 10 produk secara hardcode di dalam kode program. Seluruh data produk wajib dibaca dinamis dari berkas `katalog_master_<NPM>.csv`.
3. **Fungsi `main()` Wajib Ringkas**: Panjang instruksi fungsi `main()` dibatasi ketat maksimal 35 baris kode.

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Parameter Pemeriksaan Kelayakan | Target Capaian | Status Mandiri |
| :-: | :--- | :--- | :-: |
| 1 | Berkas CSV `katalog_master_<NPM>.csv` berhasil dibuat berisi tepat 10 produk dengan 6 kolom. | 10 Produk CSV | [ ] Ya / [ ] Tidak |
| 2 | Fungsi `muatKatalogDariCSV_NPM(...)` berhasil membaca berkas dan mengabaikan baris header CSV. | Berhasil Parsing | [ ] Ya / [ ] Tidak |
| 3 | Defensive File Guarding berjalan: program memberikan pesan ramah jika berkas CSV tidak ditemukan. | Terlindungi | [ ] Ya / [ ] Tidak |
| 4 | Kolom Satuan Ukuran (`satuanBarang_NPM[]`) berhasil dimuat dan tampil di etalase 7 kolom. | Terpasang | [ ] Ya / [ ] Tidak |
| 5 | Fungsi predikat `isStokCukup_NPM()` aktif menolak pembelian yang melebihi sisa stok fisik. | Terverifikasi | [ ] Ya / [ ] Tidak |
| 6 | Prosedur `kurangiStokMaster_NPM()` memutasi stok master di RAM setelah pembayaran lunas. | Mutasi Berhasil | [ ] Ya / [ ] Tidak |
| 7 | Sisa stok barang pada transaksi Sesi 2 berkurang secara akurat mengikuti hasil transaksi Sesi 1. | Konsisten | [ ] Ya / [ ] Tidak |
| 8 | Fitur pembatalan item keranjang (`batalkanItemKeranjang_NPM()`) berfungsi dengan benar. | Teruji | [ ] Ya / [ ] Tidak |
| 9 | Fungsi diskon paritas NPM dan format mata uang Rupiah terpasang pada struk nota belanja. | Akurat | [ ] Ya / [ ] Tidak |
| 10 | Panjang fungsi `main()` sangat ringkas (< 35 baris kode) dan bebas dari logika detail keranjang. | < 35 Baris | [ ] Ya / [ ] Tidak |

---

## 7. Glosarium Istilah IT & Pemrograman

Berikut adalah tabel istilah teknis yang digunakan di dalam modul Versi 2b10:

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **File Input/Output (File I/O)** | Mekanisme pembacaan data dari perangkat penyimpanan sekunder (seperti SSD/Harddisk) atau penulisan data ke berkas fisik secara terprogram. |
| 2 | **CSV (Comma-Separated Values)** | Format berkas teks terbuka standar industri yang menyimpan data tabular dalam bentuk baris teks polos, di mana tiap kolom dipisahkan oleh tanda baca koma. |
| 3 | **Data Deserialization** | Proses rekonstruksi atau pengubahan data mentah dari format teks serial (seperti baris teks CSV) menjadi struktur data aktif di memori komputer (seperti variabel array). |
| 4 | **Delimiter / Separator** | Karakter khusus (dalam hal ini tanda koma `,`) yang digunakan sebagai tanda pembatas antar-kolom data di dalam satu baris berkas teks. |
| 5 | **Header Row** | Baris paling pertama di dalam berkas data tabular yang berisi nama-nama atribut/kolom, bukan data transaksi sebenarnya, sehingga wajib dilewati (*skipped*) saat parsing. |
| 6 | **Whitespace Trimming** | Proses penghapusan karakter spasi, tabulasi, atau karakter baris baru (*newline* `\r`, `\n`) yang tidak sengaja terbawa di awal atau akhir string data. |
| 7 | **Defensive File Guarding** | Pendekatan penulisan kode yang secara preventif memeriksa eksistensi dan izin akses berkas fisik sebelum mencoba membacanya, mencegah kegagalan fatal (*program crash*). |
| 8 | **Graceful Termination** | Kemampuan suatu aplikasi untuk berhenti beroperasi secara tertib dan terkendali dengan mencetak pesan galat yang ramah, bukan mati mendadak dengan kode kerusakan (*exception dump*). |

---

## 8. Panduan Pengujian Mandiri Mahasiswa (*Black Box Testing Suite*)

Mahasiswa wajib menguji kebenaran programnya menggunakan tabel skenario pengujian berikut sebelum mengumpulkan tugas:

| ID Uji | Kategori Uji | Fitur yang Diuji | Skenario Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Kelulusan |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC-2B10-01** | **Defensive File Guarding** | Deteksi ketiadaan berkas CSV. | Ubah sementara nama berkas CSV menjadi `salah_nama.csv`, lalu jalankan program. | Program menampilkan: `[GALAT] Berkas katalog_master.csv tidak ditemukan!` dan berhenti secara elegan (*exit code 1*). | **PASS** jika program berhenti ramah tanpa crash. |
| **TC-2B10-02** | **Ingesti Berkas & Skip Header** | Pembacaan berkas `katalog_master.csv`. | Jalankan program dengan berkas CSV yang valid. | Program mencetak: `[INFO] Berhasil memuat 4 produk dari katalog_master.csv` (atau 10 produk pada mahasiswa) tanpa memasukkan baris header ke etalase. | **PASS** jika seluruh produk termuat presisi tanpa baris header. |
| **TC-2B10-03** | **Guarding Stok Tidak Cukup** | Evaluasi `isStokCukup_NPM(...)`. | Pilih Beras RojoLele (stok CSV: 18). Input kuantitas: `20`. | Sistem menolak kuantitas 20 dan mencetak: `[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: 18 unit.` | **PASS** jika pemesanan melebihi stok ditolak. |
| **TC-2B10-04** | **Orkestrasi Sesi 1 & Mutasi Stok** | Pembelian sah Sesi 1 & eksekusi `kurangiStokMaster_NPM(...)`. | Beli Beras RojoLele (Rp 68.000) x 2 + Teh Celup (Rp 8.000) x 1. Total: Rp 144.000. Bayar Rp 150.000. | Transaksi Sesi 1 lunas, struk nota tercetak, dan stok master di RAM berkurang: Beras (18 -> 16), Teh (60 -> 59). | **PASS** jika transaksi lunas dan stok berkurang presisi. |
| **TC-2B10-05** | **Kontinuitas Sisa Stok Sesi 2** | Verifikasi sisa stok pada etalase Sesi 2. | Pilih lanjut sesi `1`. Masuk ke etalase transaksi Sesi 2. | Etalase Sesi 2 secara otomatis menampilkan sisa stok terbaru: Beras tampil `16` (bukan 18), Teh tampil `59` (bukan 60). | **PASS** jika etalase Sesi 2 merefleksikan sisa stok riil. |
| **TC-2B10-06** | **Diskon Transaksi Berbasis NPM** | Evaluasi diskon pada tugas mahasiswa. | Total belanja kotor $\ge$ Rp 100.000 (Rp 144.000). | Diskon terpotong presisi sesuai paritas NPM (5% Ganjil = Rp 7.200, 10% Genap = Rp 14.400). | **PASS** jika potongan diskon sesuai paritas NPM. |
| **TC-2B10-07** | **Audit Stok Akhir Shift Kasir** | Rekapitulasi penutupan operasional shift. | Kasir memilih opsi tutup shift `0`. | Prosedur rekapitulasi mencetak total omset harian, jumlah transaksi, dan ringkasan sisa stok akhir master produk. | **PASS** jika rekapitulasi omset dan audit sisa stok akurat. |
| **TC-2B10-08** | **Integritas Clean Main Routine** | Audit panjang fungsi `main()`. | Menghitung baris kode fungsi `main()`. | Fungsi `main()` berukuran < 35 baris kode, bebas dari perulangan pengisian keranjang atau pembacaan berkas manual. | **PASS** jika `main()` ringkas dan bersih. |

---

## 9. Contoh Target Output Terminal (Program Acuan Dosen)

Berikut adalah simulasi keluaran terminal dari program acuan dosen Versi 2b10:

```text
================================================================================
           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA
   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026
================================================================================
MODUL PEMBELAJARAN : Versi 2b10 (Ingesti Master Katalog CSV & Clean Main)
OPERATOR KASIR     : Tim Dosen Pembina PBO 2026
NPM OPERATOR       : 20260000000000
KELAS PARALEL      : IF-PBO-2026
================================================================================
[INFO SISTEM] Membuka berkas master: katalog_master.csv ...
[INFO SISTEM] Berhasil memuat 4 produk aktif ke dalam memori kerja (RAM).

================================================================================
                    TRANSAKSI KASIR - PELANGGAN KE-1
================================================================================
Waktu Sesi: 16-11-2026 10:30:00

DAFTAR KATALOG ETALASE TOKO (WARUNG MAKMUR JAYA):
--------------------------------------------------------------------------------
No   Kode   Nama Produk                      Kategori       Stok   Harga Satuan 
--------------------------------------------------------------------------------
1    BRG02  Beras RojoLele Super 5 kg        Sembako        18     Rp 68.000    
2    BRG07  Teh Celup Melati Kotak           Minuman        60     Rp 8.000     
3    BRG18  Sampo Anti Ketombe 170 ml        Perlengkapan   24     Rp 21.000    
4    BRG05  Gula Pasir Kristal Putih 1 kg    Sembako        50     Rp 17.500    
--------------------------------------------------------------------------------

Pilih Nomor Barang (1-4) : 1
Masukkan Jumlah Beli     : 2
[BERHASIL] 2 unit Beras RojoLele Super 5 kg masuk ke keranjang belanja.

Tambah barang lain? (1: Ya / 0: Selesai): 1

Pilih Nomor Barang (1-4) : 2
Masukkan Jumlah Beli     : 1
[BERHASIL] 1 unit Teh Celup Melati Kotak masuk ke keranjang belanja.

Tambah barang lain? (1: Ya / 0: Selesai): 0

--------------------------------------------------------------------------------
                       RINGKASAN KERANJANG BELANJA
--------------------------------------------------------------------------------
1. Beras RojoLele Super 5 kg x 2 = Rp 136.000
2. Teh Celup Melati Kotak x 1 = Rp 8.000
--------------------------------------------------------------------------------
Total Belanja Kotor : Rp 144.000
Diskon Toko (0%)    : Rp 0
--------------------------------------------------------------------------------
TOTAL TAGIHAN BERSIH: Rp 144.000
--------------------------------------------------------------------------------

Masukkan Uang Pembayaran : Rp 100000
[PERINGATAN] Pembayaran Kurang! Uang Anda kurang Rp 44.000. Silakan input ulang!
Masukkan Uang Pembayaran : Rp 150000
Uang Pembayaran Sah. Kembalian: Rp 6.000.

[INFO MUTASI] Stok master di RAM telah diperbarui secara otomatis.

================================================================================
                    STRUK NOTA TRANSAKSI PEMBELIAN
                         WARUNG MAKMUR JAYA
      Jl. ZA. Pagar Alam No. 9-11 (Seputaran Univ. Teknokrat Indonesia)
================================================================================
Waktu Transaksi : 16-11-2026 10:30:00
Kasir Bertugas  : Tim Dosen Pembina PBO 2026 (NPM: 20260000000000)
--------------------------------------------------------------------------------
1. Beras RojoLele Super 5 kg        x 2 @ Rp 68.000     = Rp 136.000
2. Teh Celup Melati Kotak           x 1 @ Rp 8.000      = Rp 8.000
--------------------------------------------------------------------------------
Total Tagihan       : Rp 144.000
Tunai Dibayarkan    : Rp 150.000
Uang Kembalian      : Rp 6.000
================================================================================
* Terima kasih telah berbelanja di Warung Makmur Jaya!
* Barang yang sudah dibeli dapat ditukar 1x24 jam dengan struk resmi.
* Layanan Konsumen: 0811-7200-2026
================================================================================

Apakah ada pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 1

================================================================================
                    TRANSAKSI KASIR - PELANGGAN KE-2
================================================================================
Waktu Sesi: 16-11-2026 10:30:00

DAFTAR KATALOG ETALASE TOKO (WARUNG MAKMUR JAYA):
--------------------------------------------------------------------------------
No   Kode   Nama Produk                      Kategori       Stok   Harga Satuan 
--------------------------------------------------------------------------------
1    BRG02  Beras RojoLele Super 5 kg        Sembako        16     Rp 68.000    
2    BRG07  Teh Celup Melati Kotak           Minuman        59     Rp 8.000     
3    BRG18  Sampo Anti Ketombe 170 ml        Perlengkapan   24     Rp 21.000    
4    BRG05  Gula Pasir Kristal Putih 1 kg    Sembako        50     Rp 17.500    
--------------------------------------------------------------------------------

Pilih Nomor Barang (1-4) : 4
Masukkan Jumlah Beli     : 2
[BERHASIL] 2 unit Gula Pasir Kristal Putih 1 kg masuk ke keranjang belanja.

Tambah barang lain? (1: Ya / 0: Selesai): 0

--------------------------------------------------------------------------------
                       RINGKASAN KERANJANG BELANJA
--------------------------------------------------------------------------------
1. Gula Pasir Kristal Putih 1 kg x 2 = Rp 35.000
--------------------------------------------------------------------------------
Total Belanja Kotor : Rp 35.000
Diskon Toko (0%)    : Rp 0
--------------------------------------------------------------------------------
TOTAL TAGIHAN BERSIH: Rp 35.000
--------------------------------------------------------------------------------

Masukkan Uang Pembayaran : Rp 40000
Uang Pembayaran Sah. Kembalian: Rp 5.000.

[INFO MUTASI] Stok master di RAM telah diperbarui secara otomatis.

================================================================================
                    STRUK NOTA TRANSAKSI PEMBELIAN
                         WARUNG MAKMUR JAYA
      Jl. ZA. Pagar Alam No. 9-11 (Seputaran Univ. Teknokrat Indonesia)
================================================================================
Waktu Transaksi : 16-11-2026 10:30:00
Kasir Bertugas  : Tim Dosen Pembina PBO 2026 (NPM: 20260000000000)
--------------------------------------------------------------------------------
1. Gula Pasir Kristal Putih 1 kg    x 2 @ Rp 17.500     = Rp 35.000
--------------------------------------------------------------------------------
Total Tagihan       : Rp 35.000
Tunai Dibayarkan    : Rp 40.000
Uang Kembalian      : Rp 5.000
================================================================================
* Terima kasih telah berbelanja di Warung Makmur Jaya!
* Barang yang sudah dibeli dapat ditukar 1x24 jam dengan struk resmi.
* Layanan Konsumen: 0811-7200-2026
================================================================================

Apakah ada pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
                 LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR
================================================================================
Waktu Penutupan Shift : 16-11-2026 10:30:00
Total Konsumen Dilayani : 2 Transaksi
Total Omset Harian      : Rp 179.000
Rata-rata Transaksi     : Rp 89.500

AUDIT SISA STOK MASTER PRODUK (IN-MEMORY CACHE):
--------------------------------------------------------------------------------
No   Kode   Nama Produk                      Kategori       Sisa   Status Stok  
--------------------------------------------------------------------------------
1    BRG02  Beras RojoLele Super 5 kg        Sembako        16     AMAN         
2    BRG07  Teh Celup Melati Kotak           Minuman        59     AMAN         
3    BRG18  Sampo Anti Ketombe 170 ml        Perlengkapan   24     AMAN         
4    BRG05  Gula Pasir Kristal Putih 1 kg    Sembako        50     AMAN         
--------------------------------------------------------------------------------
Shift kasir resmi ditutup. Seluruh data transaksi siap diarsipkan ke berkas.
================================================================================
STATUS PROGRAM     : Sesi Operasional Selesai & Berhasil Ditutup
DEVELOPER WATERMARK: Tim Dosen Pembina PBO 2026 (NPM: 20260000000000)
KELAS MAHASISWA    : IF-PBO-2026 | Semester Ganjil 2026/2027
================================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Format Nama Berkas Jawaban**:
   * Kode Sumber: `Program_Kasir_2b10_<NPM>.<ekstensi>` *(Contoh: `Program_Kasir_2b10_22081010099.cpp`, `Program_Kasir_2b10_22081010099.java`, dst)*.
   * Berkas Data CSV: `katalog_master_<NPM>.csv`.
2. **Media Pengumpulan**:
   Unggah kedua berkas tersebut (kode sumber dan berkas CSV) ke Google Classroom / LMS resmi universitas pada slot penugasan **Versi 2b10**.
3. **Batas Akhir (*Deadline*)**:
   Sesuai kesepakatan kontrak perkuliahan dan instruksi dosen pengampu.

---

## 11. LAMPIRAN: Kode Program Utuh Mandiri Pengujian (*Standalone Unit Test Driver*)

Berikut adalah kode mandiri yang dapat digunakan mahasiswa untuk menguji keakuratan pembacaan berkas CSV secara terisolasi sebelum dihubungkan ke program utama kasir:

```cpp
/**
 * ============================================================================
 * STANDALONE UNIT TEST DRIVER: PENGUJIAN INGESTI BERKAS CSV (VERSI 2b10)
 * ============================================================================
 */
#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <cassert>

using namespace std;

// Fungsi mandiri pembacaan berkas CSV untuk pengujian unit
int muatKatalogDariCSV_Demo(const string& namaBerkas, string kode[], string nama[], 
                           string kategori[], int harga[], int stok[], int kapasitasMaks) {
    ifstream berkas(namaBerkas.c_str());
    if (!berkas.is_open()) {
        return -1; // Berkas tidak ditemukan
    }

    string baris;
    // 1. Lewati baris header CSV
    if (!getline(berkas, baris)) {
        berkas.close();
        return 0; // Berkas kosong
    }

    int jumlah = 0;
    // 2. Baca baris demi baris
    while (getline(berkas, baris) && jumlah < kapasitasMaks) {
        if (baris.empty()) continue;

        stringstream ss(baris);
        string strKode, strNama, strKategori, strHarga, strStok;

        if (getline(ss, strKode, ',') &&
            getline(ss, strNama, ',') &&
            getline(ss, strKategori, ',') &&
            getline(ss, strHarga, ',') &&
            getline(ss, strStok, ',')) {
            
            kode[jumlah] = strKode;
            nama[jumlah] = strNama;
            kategori[jumlah] = strKategori;
            harga[jumlah] = stoi(strHarga);
            stok[jumlah] = stoi(strStok);
            jumlah++;
        }
    }

    berkas.close();
    return jumlah;
}

int main() {
    cout << "=================================================" << endl;
    cout << "  UNIT TESTING MANDIRI INGESTI BERKAS CSV V2b10  " << endl;
    cout << "=================================================" << endl;

    // Persiapan Buffer Array
    const int MAX_ITEMS = 10;
    string kode[MAX_ITEMS];
    string nama[MAX_ITEMS];
    string kategori[MAX_ITEMS];
    int harga[MAX_ITEMS];
    int stok[MAX_ITEMS];

    // Test 1: Defensive Guarding Saat Berkas Tidak Ditemukan
    int hasilGagal = muatKatalogDariCSV_Demo("berkas_fiktif_tidak_ada.csv", kode, nama, kategori, harga, stok, MAX_ITEMS);
    assert(hasilGagal == -1);
    cout << "[TEST 1] Defensive Guarding Berkas Hilang ..... [PASS]" << endl;

    // Test 2: Ingesti Berkas Valid 'katalog_master.csv'
    int hasilSukses = muatKatalogDariCSV_Demo("katalog_master.csv", kode, nama, kategori, harga, stok, MAX_ITEMS);
    assert(hasilSukses == 4);
    cout << "[TEST 2] Ingesti 4 Produk dari CSV ............ [PASS]" << endl;

    // Test 3: Verifikasi Integritas Header Skipping & Data Item Pertama
    assert(kode[0] == "BRG02");
    assert(nama[0] == "Beras RojoLele Super 5 kg");
    assert(harga[0] == 68000);
    assert(stok[0] == 18);
    cout << "[TEST 3] Verifikasi Parsing Item 1 (BRG02) .... [PASS]" << endl;

    // Test 4: Verifikasi Integritas Data Item Terakhir (Item ke-4)
    assert(kode[3] == "BRG05");
    assert(nama[3] == "Gula Pasir Kristal Putih 1 kg");
    assert(harga[3] == 17500);
    assert(stok[3] == 50);
    cout << "[TEST 4] Verifikasi Parsing Item 4 (BRG05) .... [PASS]" << endl;

    cout << "=================================================" << endl;
    cout << "  SELURUH UNIT TEST INGESTI CSV 100% SUKSES!    " << endl;
    cout << "=================================================" << endl;
    return 0;
}
```

**Hasil Keluaran Terminal Pengujian Unit Mandiri:**
```text
=================================================
  UNIT TESTING MANDIRI INGESTI BERKAS CSV V2b10  
=================================================
[TEST 1] Defensive Guarding Berkas Hilang ..... [PASS]
[TEST 2] Ingesti 4 Produk dari CSV ............ [PASS]
[TEST 3] Verifikasi Parsing Item 1 (BRG02) .... [PASS]
[TEST 4] Verifikasi Parsing Item 4 (BRG05) .... [PASS]
=================================================
  SELURUH UNIT TEST INGESTI CSV 100% SUKSES!    
=================================================
```
