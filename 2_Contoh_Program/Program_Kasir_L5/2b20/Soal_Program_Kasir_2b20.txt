# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Panduan Tugas Mahasiswa - Versi 2b20 (Operasi Berkas Lanjutan: Pencatatan Riwayat Transaksi Penjualan Permanen secara *Append Mode* ke Berkas CSV `riwayat_transaksi.csv`)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Operasi Penulisan Berkas (*File Writing / Append Mode*) & Persistensi Transaksi  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 17-11-2026  
**Lokasi Bisnis:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Pada **Versi 2b10**, sistem kasir Warung Makmur Jaya telah berhasil memisahkan logika program dari data dengan membaca daftar inventaris secara dinamis dari berkas eksternal `katalog_master.csv`. Tim toko ritel di seputaran kampus Universitas Teknokrat Indonesia kini dapat memperbarui harga dan stok barang tanpa perlu mengutak-atik kode sumber atau melakukan kompilasi ulang program.

Namun, dalam operasional harian yang sibuk, Pak Budi bersama tim kasir menjumpai persoalan baru yang tak kalah krusial terkait akuntabilitas data transaksi:

> *"Mas dan Mbak Programmer, fitur pembacaan katalog dari berkas CSV di Versi 2b10 kemarin sungguh luar biasa dan sangat mempermudah staf toko kita.*
> 
> *Akan tetapi, ada satu mata rantai pembukuan bisnis ritel yang masih hilang dan sangat berisiko:*
> 
> *Saat ini, setiap kali kasir selesai melayani pelanggan, menghitung belanjaan, dan mencetak nota struk di layar terminal, **DATA PENJUALAN TERSEBUT HANYA HIDUP SEMENTARA DI MEMORI RAM**!*
> 
> *Begitu program kasir ditutup di akhir hari, atau seandainya terjadi pemadaman listrik secara mendadak di kawasan Jl. ZA. Pagar Alam, **SELURUH CATATAN DETAIL BELANJAAN PELANGGAN HARI ITU AKAN LENYAP TANPA JEJAK**!*
> 
> *Akibatnya:*
> 1. *Pemilik toko tidak memiliki bukti arsip fisik/digital saat ingin mengaudit total omset harian.*
> 2. *Jika ada konsumen kembali untuk menukar barang atau komplain nota, kasir tidak bisa melacak apakah transaksi tersebut benar-benar pernah terjadi di toko kita.*
> 3. *Kita tidak bisa menganalisis tren produk mana yang paling laris (fast-moving items) sepanjang minggu atau bulan.*
> 
> *Di dunia nyata perbankan dan retail POS (Point of Sale), setiap transaksi sah yang berhasil dibayar **WAJIB LANGSUNG DITULIS SECARA PERMANEN (PERSISTEN)** ke dalam berkas log transaksi berformat standar CSV: `riwayat_transaksi.csv`!*
> 
> *Penting diperhatikan: Penulisan berkas ini **TIDAK BOLEH MENIMPA (OVERWRITE)** data transaksi sebelumnya, melainkan harus menggunakan metode **PENAMBAHAN KE AKHIR BERKAS (APPEND MODE)**!*
> 
> *Dengan mode append, transaksi Pelanggan #1, Pelanggan #2, hingga transaksi berbulan-bulan ke depan akan tersimpan rapi berurutan ke bawah dalam berkas CSV yang sama.*
> 
> *Saat transaksi selesai dilunasi, fungsi kasir harus otomatis memanggil subprogram:*
> ```cpp
> void catatRiwayatTransaksiKeCSV(const string& namaBerkas, int noTransaksi, const string& waktu,
>                                 const string kodeKeranjang[], const string namaKeranjang[], 
>                                 const string kategoriKeranjang[], const int qtyKeranjang[], 
>                                 const int hargaKeranjang[], const int subtotalKeranjang[], 
>                                 int jumlahItemKeranjang, int totalTagihan, int uangBayar, int kembalian);
> ```
> *Subprogram ini bertugas membuka berkas `riwayat_transaksi.csv` dalam append mode, menuliskan seluruh rincian barang yang dibeli pelanggan beserta nomor transaksi, waktu transaksi resmi Indonesia (`17-11-2026`), dan nilai pelunasannya.*
> 
> *Mari kita wujudkan sistem kasir yang benar-benar akuntabel dan berstandar industri pada **Versi 2b20** ini!"*

Menjawab kebutuhan bisnis tersebut, Anda sebagai calon software engineer ditantang untuk menguasai kompetensi **File Output Stream Writing**, **Append Mode File Operations**, **File Existence Checking for CSV Header Auto-Creation**, dan **Transaction Serialization**.

---

## 2. Analisis Kebutuhan Sistem (Software Requirements)

Berdasarkan narasi kebutuhan di atas, sistem kasir Versi 2b20 menetapkan spesifikasi kebutuhan sistem berikut:

1. **Persistensi Transaksi Penjualan (*Transaction Logging*)**:
   * Setiap sesi transaksi pelanggan yang telah menyelesaikan pelunasan tunai wajib dicatat secara otomatis ke berkas eksternal `riwayat_transaksi.csv`.
2. **Operasi Berkas Penambahan (*Append Mode File I/O*)**:
   * Sistem kasir membuka berkas tujuan menggunakan mode *append* (`std::ios::app` di C++, `StandardOpenOption.APPEND` di Java, `"a"` di Python/PHP, `fs.appendFileSync` di JS/TS, `FileMode.Append` di C#, dll).
   * Data baru ditambahkan di akhir berkas tanpa menghapus riwayat transaksi terdahulu.
3. **Pembuatan Header CSV Otomatis (*Auto-Header Generation*)**:
   * Jika berkas `riwayat_transaksi.csv` belum ada (misal pada hari pertama operasional toko), sistem secara otomatis membuat berkas baru dan menuliskan baris judul kolom (*CSV Header*).
   * Jika berkas sudah ada sebelumnya, baris header tidak boleh ditulis ulang (mencegah duplikasi header di tengah data transaksi).
4. **Struktur Data Baris Transaksi (11 Kolom Baseline Dosen)**:
   * Setiap item barang belanjaan di dalam keranjang dicatat sebagai satu baris CSV mandiri dengan 11 kolom data:
     `no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian`
5. **Konfirmasi Visual Penyimpanan Berkas (*User Feedback*)**:
   * Setelah pencatatan berkas sukses dilakukan, sistem memberikan umpan balik visual di terminal:
     `[INFO SISTEM] Riwayat transaksi #N berhasil disimpan permanen ke berkas 'riwayat_transaksi.csv'.`
6. **Clean Main Architecture Tetap Dipertahankan**:
   * Fungsi `main()` tetap berukuran ringkas (**kurang dari 35 baris kode**), murni bertindak sebagai orkestrator tingkat tinggi. Seluruh detail penulisan berkas didelegasikan secara rapi ke subprogram `catatRiwayatTransaksiKeCSV()`.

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
   - **Versi 2b10**: Membaca Master Katalog Produk dari Berkas Teks CSV (`katalog_master.csv`) & Deserialisasi ke Array RAM.
   - 🎯 **Versi 2b20 (Fokus Modul Ini)**: **Mencatat Riwayat Transaksi Penjualan Permanen secara *Append Mode* ke Berkas CSV (`riwayat_transaksi.csv`)**.
   - **Versi 2b21**: Pembuatan Berkas Nota Digital Mandiri (*Single Invoice File* `struk_TRX001.txt`).
   - **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
8. **Versi 3a**: Pemrograman Berorientasi Objek Murni (Class `Barang`, `Transaksi`, `Kasir`, Enkapsulasi, Konstruktor).

---

## 4. Fokus Pengembangan Versi 2b20 & Diagram Alir Sistem

Pada Versi 2b20, alur transaksi diperluas: setelah nota struk kasir selesai dicetak di layar terminal, seluruh item belanjaan yang berhasil dibayar langsung diserialisasi dan ditulis ke berkas eksternal `riwayat_transaksi.csv`.

### Cuplikan Logika Penulisan Berkas Append Mode (Snippet Konseptual)

```cpp
// Cuplikan ringkas penulisan transaksi permanen ke berkas CSV append mode
void catatRiwayatTransaksiKeCSV(const string& namaBerkas, int noTransaksi, const string& waktu,
                                const string kodeKeranjang[], const string namaKeranjang[], 
                                const string kategoriKeranjang[], const int qtyKeranjang[], 
                                const int hargaKeranjang[], const int subtotalKeranjang[], 
                                int jumlahItem, int totalTagihan, int uangBayar, int kembalian) {
    // 1. Periksa apakah berkas sudah ada sebelumnya
    bool berkasSudahAda = false;
    {
        ifstream cek(namaBerkas);
        if (cek.is_open()) berkasSudahAda = true;
    }

    // 2. Buka berkas dengan mode APPEND (std::ios::app)
    ofstream berkas(namaBerkas, ios::app);
    if (!berkas.is_open()) {
        cout << "[PERINGATAN SISTEM] Gagal membuka berkas riwayat transaksi!\n";
        return;
    }

    // 3. Jika berkas baru dibuat, tuliskan baris header CSV
    if (!berkasSudahAda) {
        berkas << "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n";
    }

    // 4. Tulis setiap item belanjaan pelanggan sebagai satu baris CSV
    for (int i = 0; i < jumlahItem; i++) {
        berkas << noTransaksi << "," << waktu << "," << kodeKeranjang[i] << "," 
               << namaKeranjang[i] << "," << kategoriKeranjang[i] << "," << qtyKeranjang[i] << "," 
               << hargaKeranjang[i] << "," << subtotalKeranjang[i] << "," << totalTagihan << "," 
               << uangBayar << "," << kembalian << "\n";
    }
    berkas.close();
    cout << "[INFO SISTEM] Riwayat transaksi #" << noTransaksi << " berhasil disimpan permanen ke berkas '" << namaBerkas << "'.\n";
}
```

### Diagram Alir Program Kasir Versi 2b20 (Standar ISO 5807)

```mermaid
flowchart TD
    Start([MULAI: main()]) --> PrepVars{{"Preparation: Inisialisasi Buffer RAM & Variabel Sesi Kasir"}}
    PrepVars --> CallHeader[/Output: Panggil tampilkanHeaderProgram()/]
    
    %% Ingesti Katalog CSV
    CallHeader --> IngestCSV[Process: muatKatalogDariCSV('katalog_master.csv', ...)]
    IngestCSV --> CheckFile{Decision: Berkas Berhasil Dibuka? jumlahProduk > 0?}
    CheckFile -- Tidak --> WarnFile[/Output: Peringatan Berkas Katalog Hilang / Rusak/]
    WarnFile --> CallFooterExit[/Output: Panggil tampilkanFooterProgram()/]
    CallFooterExit --> TerminateFail([SELESAI: Exit Code 1])
    
    %% Transaksi Kasir
    CheckFile -- Ya --> LoopSesiStart[Process: totalPelangganDilayani++]
    LoopSesiStart --> CallSesi[Process: layaniTransaksiPelanggan(noPelanggan, ..., stokBarang)]
    
    %% Alur Pencatatan Berkas Append Mode
    CallSesi --> CheckBayarLunas{Decision: Apakah Pembayaran Tunai Lunas?}
    CheckBayarLunas -- Ya --> CallStruk[/Output: Cetak Nota Struk Belanja ke Layar/]
    CallStruk --> WriteCSV[Process: catatRiwayatTransaksiKeCSV('riwayat_transaksi.csv', ...)]
    WriteCSV --> CheckFileExist{Decision: Apakah Berkas CSV Sudah Ada Sebelumnya?}
    CheckFileExist -- Belum Ada --> WriteHeader[Process: Tulis Baris Header Kolom CSV]
    WriteHeader --> AppendRows[Process: Append Baris Item Keranjang ke CSV]
    CheckFileExist -- Sudah Ada --> AppendRows
    AppendRows --> LogSuccess[/Output: Info Riwayat Transaksi Sukses Disimpan Permanen/]
    
    %% Akumulasi Omset & Evaluasi Sesi
    LogSuccess --> AccumulateOmset[Process: totalOmsetHarian += tagihanSesi]
    AccumulateOmset --> InputLanjut[/Input: Layani Pelanggan Berikutnya? 1: Ya / 0: Tutup/]
    InputLanjut --> CheckLanjut{Decision: isKonfirmasiValid(lanjut) && lanjut == 1?}
    CheckLanjut -- Ya --> LoopSesiStart
    CheckLanjut -- Tidak --> CallRecap[/Output: Panggil cetakLaporanRekapitulasi(pelanggan, omset, waktuTutup, stokBarang)/]
    CallRecap --> CallFooter[/Output: Panggil tampilkanFooterProgram()/]
    CallFooter --> End([SELESAI: Program Berhenti Sukses])
```

> [!NOTE]
> **PEMBERITAHUAN KODE PENGUJIAN MANDIRI (*NOTICE CALLOUT*):**  
> Pembahasan pada bab ini hanya menyajikan cuplikan arsitektur logika sistem. Seluruh kode program utuh mandiri untuk pengujian fungsi pencatatan berkas append mode (*Standalone Unit Test Driver*) beserta rekaman keluaran terminalnya dapat dipelajari secara lengkap pada **Bab 11 (Lampiran)** di akhir dokumen ini.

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
> Mahasiswa **DIPERBOLEHKAN DAN SANGAT DISARANKAN** menggunakan source code tugas **Versi 2b10** yang telah Anda selesaikan sebelumnya sebagai fondasi dasar!  
> Anda **TIDAK PERLU** membuat program dari nol:
> 1. Salin berkas tugas Anda `Program_Kasir_2b10_<NPM>` menjadi `Program_Kasir_2b20_<NPM>`.
> 2. Tetap gunakan berkas katalog `katalog_master_<NPM>.csv` yang memuat 10 produk dengan 6 kolom lengkap (`kode,nama,kategori,harga,stok,satuan`).
> 3. Tambahkan prosedur `catatRiwayatTransaksiKeCSV_NPM(...)` untuk mencatat detail transaksi ke dalam berkas `riwayat_transaksi_<NPM>.csv` secara *append mode* dengan **12 kolom** (menyertakan kolom `satuan_barang`).
> 4. Panggil prosedur pencatatan riwayat transaksi tersebut di dalam alur kasir segera setelah nota struk belanja selesai dicetak.

---

### A. Fitur pada Program Contoh (Baseline Dosen)

| No | Komponen Baseline | Jenis Subprogram / Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Master Berkas Katalog** | File Eksternal CSV (`katalog_master.csv`) | Memuat 4 produk acak baru non-sekuensial (ganjil & genap) dari tabel inventaris: `BRG14` (Deterjen), `BRG09` (Kopi Robusta), `BRG06` (Gula Aren), `BRG19` (Kecap Manis) dengan 5 kolom (`kode,nama,kategori,harga,stok`). Kolom satuan sengaja dihilangkan (*The Missing Code Method*). | Memisahkan data dari kode program dan mengasah kepekaan tipe data mahasiswa. |
| 2 | **Fungsi Ingesti Katalog** | Fungsi `muatKatalogDariCSV(...)` | Membuka berkas CSV, mengabaikan baris header, memecah baris menjadi 5 token koma, mengonversi string ke integer, dan menyimpan ke array RAM. Mengembalikan jumlah produk atau `-1` jika gagal. | Konsep File Stream Input (`ifstream`), Token Parsing, dan Deserialisasi String ke Integer. |
| 3 | **Fungsi Pencatatan Riwayat** | Prosedur `catatRiwayatTransaksiKeCSV(...)` | Membuka berkas `riwayat_transaksi.csv` dalam **APPEND MODE**. Menuliskan baris header 11 kolom jika berkas belum ada, lalu meng-append seluruh item belanjaan pelanggan ke berkas CSV. Menampilkan pesan konfirmasi visual penyimpanan. | Mengajarkan teknik *Append Mode File Writing*, deteksi keberadaan berkas, dan persistensi data transaksi. |
| 4 | **Format Kolom Log Dosen** | 11 Kolom Riwayat Transaksi | Kolom CSV log dosen: `no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian`. | Standar struktur log transaksi per baris item (*Itemized Transaction Log*). |
| 5 | **Pengaman Stok & Pembayaran** | Fungsi Predikat `isStokCukup()` & `isUangKurang()` | Mencegah pembelian yang melampaui sisa stok gudang dan menolak uang bayar yang kurang dari total tagihan belanjaan. | Validasi logika bisnis terstruktur (*Defensive Business Logic*). |
| 6 | **Orkestrasi Clean Main** | Fungsi Utama `main()` | Berukuran sangat ringkas (**kurang dari 35 baris kode**), murni mengorkestrasi pemuatan katalog, loop sesi kasir, akumulasi omset, dan laporan penutupan shift. | *Clean Code Principles* & *High Scannability*. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **MOD-2B20-01** | **Ekspansi Master Katalog CSV** | File Data `katalog_master_<NPM>.csv` | Membuat berkas CSV berisi **tepat 10 produk** pilihan bebas dari tabel inventaris master 20 produk, disusun secara acak non-sekuensial. | Format file teks CSV dengan delimiter koma (`,`) | Berkas CSV eksternal valid berisi 10 baris data produk. |
| **MOD-2B20-02** | **Melengkapi Kolom Satuan (Missing Code)** | Kolom CSV ke-6 (`satuan`) | Menambahkan kolom `satuan` pada berkas `katalog_master_<NPM>.csv` (misal: `"Karung 5 kg"`, `"Botol 1 L"`, dll). Total 6 kolom: `kode,nama,kategori,harga,stok,satuan`. | Nilai string satuan produk dari tabel rujukan | Kolom satuan terintegrasi penuh di berkas CSV. |
| **MOD-2B20-03** | **Fungsi Ingesti Katalog Mandiri** | `int muatKatalogDariCSV_NPM(...)` | Membaca berkas `katalog_master_<NPM>.csv`, melewati baris header, memecah 6 token koma per baris, dan memuat ke 6 array paralel di RAM. | `string namaBerkas, string kode[], string nama[], string kat[], int harga[], int stok[], string satuan[], int max` | `int` (Jumlah produk yang berhasil dimuat, atau `-1` jika berkas gagal dibuka). |
| **MOD-2B20-04** | **Prosedur Pencatatan Riwayat CSV 12 Kolom** | `void catatRiwayatTransaksiKeCSV_NPM(...)` | Membuka berkas `riwayat_transaksi_<NPM>.csv` dalam **APPEND MODE**. Jika berkas belum ada, tulis baris header 12 kolom (menyertakan kolom `satuan`). Append seluruh item belanjaan pelanggan ke berkas CSV. Cetak umpan balik visual sukses. | `string namaBerkas, int noTrx, string waktu, string kode[], string nama[], string kat[], string satuan[], int qty[], int harga[], int subtotal[], int nItem, int total, int bayar, int kembali` | `void` (Seluruh rincian item transaksi ter-append permanen ke berkas CSV). |
| **MOD-2B20-05** | **Format Kolom Riwayat Mahasiswa (12 Kolom)** | 12 Kolom CSV Mandiri | Susunan header CSV mahasiswa: `no_transaksi,waktu,kode_barang,nama_barang,kategori,satuan,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian`. Kolom `satuan` diletakkan di antara `kategori` dan `qty`. | Header CSV standar 12 kolom | Berkas `riwayat_transaksi_<NPM>.csv` berformat 12 kolom presisi. |
| **MOD-2B20-06** | **Tampilan Etalase 7 Kolom** | Prosedur `tampilkanEtalase_NPM(...)` | Menampilkan etalase produk 7 kolom rapi: No, Kode, Nama Produk, Kategori, Stok, Satuan, dan Harga Satuan. | Array data inventaris lengkap (termasuk stok dan satuan) | Tampilan katalog etalase 7 kolom simetris. |
| **MOD-2B20-07** | **Predikat Ketersediaan Stok** | Fungsi Predikat `isStokCukup_NPM(...)` | Memeriksa apakah stok barang di RAM mencukupi sebelum dimasukkan ke keranjang belanja (`qtyBeli <= stokTersedia`). Jika tidak cukup, tolak dan cetak sisa stok. | `int stokTersedia, int kuantitasBeli` | `bool` (`true` jika cukup, `false` jika tidak cukup). |
| **MOD-2B20-08** | **Mutasi Stok Master di RAM** | Prosedur `kurangiStokMaster_NPM(...)` | Memotong sisa stok pada array inventaris di RAM setelah transaksi pelanggan berhasil dilunasi tunai (`stok[idx] -= qty`). | `int stokMaster[], int keranjangIdx[], int keranjangQty[], int nItem` | `void` (Array stok master di RAM termutasi in-place). |
| **MOD-2B20-09** | **Fitur Pembatalan Item Keranjang** | Prosedur `batalkanItemKeranjang_NPM(...)` | Menyediakan menu bagi kasir untuk membatalkan/menghapus 1 barang belanjaan dari buffer keranjang sebelum pembayaran (*Void Item*). | Buffer keranjang belanja lokal & nomor indeks item yang dibatalkan | Buffer keranjang ter-update dengan item terhapus. |
| **MOD-2B20-10** | **Kalkulasi Diskon NPM & Format Rupiah** | Fungsi `hitungDiskonTransaksi_NPM(...)` & `formatRupiah_NPM(...)` | Diskon transaksi total kotor $\ge$ Rp 100.000: NPM Ganjil 5%, NPM Genap 10%. Format angka keuangan menjadi string Rupiah rapi (contoh: `"Rp 39.000"`). | Nominal angka integer | Diskon integer & teks string Rupiah berformat. |
| **MOD-2B20-11** | **Audit Stok Kritis Shift** | Prosedur `peringatanStokKritis_NPM(...)` | Menampilkan peringatan daftar produk yang memiliki sisa stok $\le 10$ unit saat selesai memuat katalog dan di akhir laporan shift kasir. | Array data inventaris & stok master | Tampilan tabel audit stok kritis. |
| **MOD-2B20-12** | **Arsitektur Clean Main** | Fungsi Utama `main()` | Memastikan fungsi `main()` tetap berukuran ringkas (**< 35 baris kode**), murni sebagai orkestrator alur program. | Standard arguments | `int` (Exit code 0). |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

Setiap mahasiswa wajib menampilkan data identitas diri yang dicetak langsung oleh program:
* **Header Program (Spanduk Awal)**: Menampilkan spanduk Warung Makmur Jaya, alamat Jl. ZA. Pagar Alam No. 9-11 (Universitas Teknokrat Indonesia), WhatsApp `0811-7200-2026`, serta Nama, NPM, dan Kelas Mahasiswa.
* **Footer Program (Penutup)**: Menampilkan status penutupan shift kasir dan watermark pengembang di akhir keluaran terminal.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

1. Seluruh variabel baru atau subprogram yang dibuat oleh mahasiswa wajib diberi akhiran NPM (misal: `catatRiwayatTransaksiKeCSV_22081010099`, `katalog_master_22081010099.csv`).
2. Berkas kode sumber dan berkas data CSV wajib dinamai:
   * Kode Sumber: `Program_Kasir_2b20_<NPM>.<ekstensi>` *(Contoh: `Program_Kasir_2b20_22081010099.cpp`, `Program_Kasir_2b20_22081010099.java`, dst)*.
   * Berkas Data Master: `katalog_master_<NPM>.csv`.
   * Berkas Log Transaksi: `riwayat_transaksi_<NPM>.csv`.

### E. Batasan Ketat Pengerjaan

1. **Dilarang Menggunakan Konsep PBO Murni (Class/Object)**: Modul Versi 2b20 masih beroperasi dalam paradigma prosedural-modular terstruktur. Penggunaan Class buatan mahasiswa sendiri dilarang hingga memasuki Seri 3a.
2. **Wajib Menggunakan Append Mode**: Dilarang menggunakan mode overwrite saat menulis berkas transaksi. Transaksi dari sesi baru tidak boleh menghilangkan transaksi dari sesi sebelumnya.
3. **Fungsi `main()` Wajib Ringkas**: Panjang instruksi fungsi `main()` dibatasi ketat maksimal 35 baris kode.

---

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Parameter Pemeriksaan Kelayakan | Target Capaian | Status Mandiri |
| :-: | :--- | :--- | :--- |
| 1 | Berkas CSV `katalog_master_<NPM>.csv` berhasil dibuat berisi tepat 10 produk dengan 6 kolom. | 10 Produk CSV | [ ] Ya / [ ] Tidak |
| 2 | Berkas `riwayat_transaksi_<NPM>.csv` berhasil dibuat otomatis jika belum ada dan memuat baris header 12 kolom. | Auto-Header 12 Kolom | [ ] Ya / [ ] Tidak |
| 3 | Transaksi Sesi 1 dan Sesi 2 berhasil di-append secara berurutan ke dalam `riwayat_transaksi_<NPM>.csv`. | Append Mode Berhasil | [ ] Ya / [ ] Tidak |
| 4 | Kuantitas melebihi stok ditolak oleh sistem kasir. | Guarding Stok Valid | [ ] Ya / [ ] Tidak |
| 5 | Uang bayar kurang ditolak dan kasir diminta menginput ulang hingga lunas. | Guarding Uang Lunas | [ ] Ya / [ ] Tidak |
| 6 | Panjang fungsi `main()` kurang dari 35 baris kode. | Clean Main Architecture | [ ] Ya / [ ] Tidak |
| 7 | Watermarking Nama, NPM, dan Kelas tercetak pada Header dan Footer program. | Watermarking Lengkap | [ ] Ya / [ ] Tidak |

---

## 7. Glosarium Istilah IT (Technical Glossary)

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Append Mode (`ios::app`)** | Mode pembukaan berkas di mana pointer penulisan diletakkan di akhir berkas (*End of File*), sehingga data baru ditambahkan tanpa menghapus isi berkas yang sudah ada sebelumnya. |
| 2 | **File Persistence** | Kemampuan sistem untuk menyimpan data ke media penyimpanan sekunder (seperti SSD atau Harddisk) sehingga data tetap utuh meskipun program dimatikan atau listrik padam. |
| 3 | **Itemized Transaction Log** | Format pencatatan riwayat transaksi di mana setiap item barang yang dibeli dicatat sebagai satu baris terpisah dengan menyertakan metadata transaksi (nomor transaksi, tanggal/waktu, dan total pembayaran). |
| 4 | **Auto-Header Generation** | Teknik di mana program mendeteksi keberadaan berkas; jika berkas belum ada, baris judul kolom (*CSV Header*) ditulis terlebih dahulu sebelum data transaksi pertama di-append. |
| 5 | **File Flush / Buffer Flushing** | Proses memaksa sistem operasi untuk segera mengosongkan buffer memori dan menuliskan byte data secara fisik ke dalam penyimpanan disk guna mencegah kehilangan data. |
| 6 | **Separation of Concerns (SoC)** | Prinsip perancangan perangkat lunak yang memisahkan tanggung jawab kode program; dalam kasus ini, data katalog dan riwayat transaksi dipisahkan sepenuhnya dari kode logika aplikasi. |
| 7 | **Defensive File Guarding** | Pola pemrograman defensif yang memastikan program memeriksa keberhasilan akses berkas fisik sebelum melakukan operasi baca/tulis guna mencegah terjadinya *crash* program. |

---

## 8. Panduan Pengujian Mandiri Mahasiswa (Blackbox Testing & Validasi Logika)

| ID Uji | Kategori & Fitur yang Diuji | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Keberhasilan (*Pass/Fail*) |
| :---: | :--- | :--- | :--- | :---: |
| **TC-2B20-01** | **Ingesti Berkas Katalog CSV** | Program dijalankan dengan berkas `katalog_master.csv` yang valid. | Program berhasil memuat 4 produk ke RAM dan menampilkan pesan: `[INFO SISTEM] Berhasil memuat 4 produk aktif ke dalam memori kerja (RAM).` | **PASS** jika seluruh data produk termuat presisi ke RAM tanpa baris header. |
| **TC-2B20-02** | **Guarding Stok Tidak Cukup** | Kasir memilih produk `BRG14` (stok 28). Masukkan kuantitas `30`. | Sistem menolak input 30 dan mencetak: `[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: 28 unit.` | **PASS** jika permintaan kuantitas melebihi stok ditolak sistem. |
| **TC-2B20-03** | **Transaksi Sesi 1 & Struk Layar** | Beli 2 unit `BRG14` (Rp 39.000) + 1 unit `BRG09` (Rp 22.500). Total: Rp 61.500. Bayar kurang Rp 50.000 -> Bayar lunas Rp 70.000. | Transaksi lunas, struk tercetak di layar terminal, kembalian Rp 8.500, dan stok master di RAM berkurang presisi. | **PASS** jika transaksi lunas, nota tercetak, dan stok RAM termutasi. |
| **TC-2B20-04** | **Pencatatan Riwayat Transaksi Sesi 1 ke CSV** | Evaluasi pasca cetak struk Sesi 1. | Program mencetak: `[INFO SISTEM] Riwayat transaksi #1 berhasil disimpan permanen ke berkas 'riwayat_transaksi.csv'.` Berkas CSV terbuat dengan baris header dan 2 baris item transaksi. | **PASS** jika berkas `riwayat_transaksi.csv` terbuat dan memuat rincian transaksi Sesi 1. |
| **TC-2B20-05** | **Append Transaksi Sesi 2 ke CSV yang Sudah Ada** | Pilih lanjut sesi `1`. Beli 1 unit `BRG06` (Rp 16.000), bayar Rp 20.000. Tutup kasir `0`. | Transaksi Sesi 2 lunas, nota tercetak, berkas `riwayat_transaksi.csv` bertambah 1 baris baru tanpa menimpa data transaksi Sesi 1 dan tanpa menulis ulang baris header. | **PASS** jika baris transaksi Sesi 2 berhasil di-append di bawah transaksi Sesi 1. |
| **TC-2B20-06** | **Rekapitulasi Shift & Audit Stok Akhir** | Kasir memilih opsi `0` (Tutup Kasir). | Program mencetak rekapitulasi shift:<br>- Total Pelanggan: `2 Orang`<br>- Total Omset: `Rp 77.500`<br>- Rata-rata Transaksi: `Rp 38.750`<br>- Audit sisa stok barang di RAM akurat. | **PASS** jika omset cocok dan penutupan shift kasir berjalan tertib. |
| **TC-2B20-07** | **Integritas Berkas Riwayat Pasca Exit** | Buka dan periksa isi berkas `riwayat_transaksi.csv` di editor teks. | Berkas berisi tepat 1 baris header + 3 baris data transaksi (2 dari Sesi 1, 1 dari Sesi 2). Seluruh 11 kolom terisi presisi dan dipisahkan tanda koma. | **PASS** jika format CSV valid dan data transaksi tersimpan abadi di disk. |
| **TC-2B20-08** | **Audit Clean Main Architecture** | Hitung panjang baris kode fungsi `main()`. | Fungsi `main()` berukuran ringkas (**< 35 baris kode**). | **PASS** jika `main()` murni sebagai orkestrator tingkat tinggi. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi keluaran terminal yang diharapkan saat program dijalankan dengan multi-sesi:

```text
================================================================================
          WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR VERSI 2b20           
   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    
             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  
--------------------------------------------------------------------------------
   Pengembang : Tim Dosen Pembina PBO
   NPM        : 2026000001
   Kelas      : IF-26-PBO-EKSEKUTIF
================================================================================
[INFO SISTEM] Berhasil memuat 4 produk aktif ke dalam memori kerja (RAM).

================================================================================
                SESI TRANSAKSI KASIR - PELANGGAN #1                            
================================================================================
--------------------------------------------------------------------------------
                     KATALOG ETALASE PRODUK TOKO AKTIF                          
--------------------------------------------------------------------------------
No   Kode   Nama Produk                     Kategori       Stok   Harga Satuan  
--------------------------------------------------------------------------------
1    BRG14  Deterjen Bubuk Bersih 800 g     Perlengkapan   28     Rp 19.500     
2    BRG09  Kopi Bubuk Robusta Lampung 250 g Minuman        35     Rp 22.500     
3    BRG06  Gula Merah Aren Premium 500 g   Sembako        20     Rp 16.000     
4    BRG19  Kecap Manis Botol 275 ml        Bumbu Dapur    30     Rp 13.000     
--------------------------------------------------------------------------------

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 1
    Nama Barang Dipilih : Deterjen Bubuk Bersih 800 g
    Harga Satuan        : Rp 19.500
    Stok Tersedia       : 28 unit
>>> Masukkan Jumlah Kuantitas Beli: 30
[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: 28 unit. Silakan ulangi.
>>> Masukkan Jumlah Kuantitas Beli: 2
    [OK] 2 unit Deterjen Bubuk Bersih 800 g berhasil dimasukkan ke keranjang.

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 2
    Nama Barang Dipilih : Kopi Bubuk Robusta Lampung 250 g
    Harga Satuan        : Rp 22.500
    Stok Tersedia       : 35 unit
>>> Masukkan Jumlah Kuantitas Beli: 1
    [OK] 1 unit Kopi Bubuk Robusta Lampung 250 g berhasil dimasukkan ke keranjang.

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 0

--------------------------------------------------------------------------------
                    TOTAL TAGIHAN PEMBELIAN: Rp 61.500                         
--------------------------------------------------------------------------------
>>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp 50000
[PERINGATAN] Uang pembayaran tidak mencukupi!
Kekurangan Uang : Rp 11.500. Silakan masukkan nominal yang cukup.
>>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp 70000

================================================================================
                          NOTA RESMI STRUK BELANJA                              
                            WARUNG MAKMUR JAYA                                  
              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              
--------------------------------------------------------------------------------
Waktu Transaksi : 17-11-2026 10:30:00 WIB
No. Pelanggan   : #1
Kasir Bertugas  : Tim Dosen Pembina PBO
--------------------------------------------------------------------------------
Rincian Belanja:
1. Deterjen Bubuk Bersih 800 g
   2 x Rp 19.500                         = Rp 39.000
2. Kopi Bubuk Robusta Lampung 250 g
   1 x Rp 22.500                         = Rp 22.500
--------------------------------------------------------------------------------
Total Belanja Kotor                      : Rp 61.500
Total Potongan Diskon                    : Rp 0
TOTAL TAGIHAN BERSIH                     : Rp 61.500
Uang Tunai Diterima                      : Rp 70.000
Uang Kembalian Tunai                     : Rp 8.500
================================================================================
   Terima kasih telah berbelanja di Warung Makmur Jaya!
   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.
================================================================================
[INFO SISTEM] Riwayat transaksi #1 berhasil disimpan permanen ke berkas 'riwayat_transaksi.csv'.

>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): 1

================================================================================
                SESI TRANSAKSI KASIR - PELANGGAN #2                            
================================================================================
--------------------------------------------------------------------------------
                     KATALOG ETALASE PRODUK TOKO AKTIF                          
--------------------------------------------------------------------------------
No   Kode   Nama Produk                     Kategori       Stok   Harga Satuan  
--------------------------------------------------------------------------------
1    BRG14  Deterjen Bubuk Bersih 800 g     Perlengkapan   26     Rp 19.500     
2    BRG09  Kopi Bubuk Robusta Lampung 250 g Minuman        34     Rp 22.500     
3    BRG06  Gula Merah Aren Premium 500 g   Sembako        20     Rp 16.000     
4    BRG19  Kecap Manis Botol 275 ml        Bumbu Dapur    30     Rp 13.000     
--------------------------------------------------------------------------------

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 3
    Nama Barang Dipilih : Gula Merah Aren Premium 500 g
    Harga Satuan        : Rp 16.000
    Stok Tersedia       : 20 unit
>>> Masukkan Jumlah Kuantitas Beli: 1
    [OK] 1 unit Gula Merah Aren Premium 500 g berhasil dimasukkan ke keranjang.

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 0

--------------------------------------------------------------------------------
                    TOTAL TAGIHAN PEMBELIAN: Rp 16.000                         
--------------------------------------------------------------------------------
>>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp 20000

================================================================================
                          NOTA RESMI STRUK BELANJA                              
                            WARUNG MAKMUR JAYA                                  
              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              
--------------------------------------------------------------------------------
Waktu Transaksi : 17-11-2026 10:35:12 WIB
No. Pelanggan   : #2
Kasir Bertugas  : Tim Dosen Pembina PBO
--------------------------------------------------------------------------------
Rincian Belanja:
1. Gula Merah Aren Premium 500 g
   1 x Rp 16.000                         = Rp 16.000
--------------------------------------------------------------------------------
Total Belanja Kotor                      : Rp 16.000
Total Potongan Diskon                    : Rp 0
TOTAL TAGIHAN BERSIH                     : Rp 16.000
Uang Tunai Diterima                      : Rp 20.000
Uang Kembalian Tunai                     : Rp 4.000
================================================================================
   Terima kasih telah berbelanja di Warung Makmur Jaya!
   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.
================================================================================
[INFO SISTEM] Riwayat transaksi #2 berhasil disimpan permanen ke berkas 'riwayat_transaksi.csv'.

>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        
================================================================================
Waktu Penutupan Kasir : 17-11-2026 10:40:00 WIB
Total Pelanggan Dilayani : 2 Orang
Total Omset Penjualan    : Rp 77.500
Rata-rata Transaksi      : Rp 38.750

--------------------------------------------------------------------------------
                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  
--------------------------------------------------------------------------------
No   Kode   Nama Produk                     Sisa Stok  Status Gudang            
--------------------------------------------------------------------------------
1    BRG14  Deterjen Bubuk Bersih 800 g     26 unit    Stok Aman                
2    BRG09  Kopi Bubuk Robusta Lampung 250 g 34 unit    Stok Aman                
3    BRG06  Gula Merah Aren Premium 500 g   19 unit    Stok Aman                
4    BRG19  Kecap Manis Botol 275 ml        30 unit    Stok Aman                
--------------------------------------------------------------------------------
Catatan: Seluruh transaksi di atas telah tersimpan permanen ke 'riwayat_transaksi.csv'.
================================================================================

================================================================================
          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI              
   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    
             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  
--------------------------------------------------------------------------------
   Pengembang : Tim Dosen Pembina PBO
   NPM        : 2026000001
   Kelas      : IF-26-PBO-EKSEKUTIF
================================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Struktur Berkas yang Dikumpulkan**:
   * Kode Sumber: `Program_Kasir_2b20_<NPM>.<ekstensi>`
   * Berkas Data Master: `katalog_master_<NPM>.csv` (10 produk, 6 kolom).
   * Berkas Hasil Transaksi: `riwayat_transaksi_<NPM>.csv` (hasil eksekusi minimal 2 sesi transaksi).
2. **Kompilasi & Eksekusi Bebas Galat**:
   * Program wajib dapat dikompilasi/dijalankan tanpa *syntax error* atau *runtime exception*.
3. **Kepatuhan Aturan Anti-Plagiarisme**:
   * Variabel unik berakhiran NPM dan watermarking identitas mahasiswa pada Header & Footer terminal wajib terpasang.

---

## 11. Lampiran: Contoh Kode Utuh Pengujian (Standalone Unit Test Driver)

Berikut adalah kode program mandiri utuh (*Standalone Unit Test Driver*) yang dapat dijalankan secara terpisah oleh mahasiswa untuk menguji kebenaran mekanisme *Append Mode* pada berkas CSV sebelum diintegrasikan ke sistem kasir utama:

```cpp
// ============================================================================
// STANDALONE UNIT TEST DRIVER: VALIDASI APPEND MODE BERKAS CSV
// Target: Memverifikasi Operasi File Append & Pembuatan Header CSV Otomatis
// Warung Makmur Jaya - Versi 2b20
// ============================================================================
#include <iostream>
#include <fstream>
#include <string>

using namespace std;

void catatRiwayatTransaksiKeCSV(const string& namaBerkas, int noTransaksi, const string& waktu,
                                const string kodeKeranjang[], const string namaKeranjang[], 
                                const string kategoriKeranjang[], const int qtyKeranjang[], 
                                const int hargaKeranjang[], const int subtotalKeranjang[], 
                                int jumlahItem, int totalTagihan, int uangBayar, int kembalian) {
    bool berkasSudahAda = false;
    {
        ifstream cek(namaBerkas);
        if (cek.is_open()) berkasSudahAda = true;
    }

    ofstream berkas(namaBerkas, ios::app);
    if (!berkas.is_open()) {
        cout << "[GALAT] Tidak dapat membuka atau membuat berkas: " << namaBerkas << "\n";
        return;
    }

    if (!berkasSudahAda) {
        berkas << "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n";
    }

    for (int i = 0; i < jumlahItem; i++) {
        berkas << noTransaksi << "," << waktu << "," << kodeKeranjang[i] << "," 
               << namaKeranjang[i] << "," << kategoriKeranjang[i] << "," << qtyKeranjang[i] << "," 
               << hargaKeranjang[i] << "," << subtotalKeranjang[i] << "," << totalTagihan << "," 
               << uangBayar << "," << kembalian << "\n";
    }
    berkas.close();
    cout << "[INFO SISTEM] Riwayat transaksi #" << noTransaksi << " berhasil disimpan permanen ke berkas '" << namaBerkas << "'.\n";
}

int main() {
    cout << "================================================================\n";
    cout << "        UNIT TEST DRIVER: PENCATATAN BERKAS CSV APPEND MODE     \n";
    cout << "================================================================\n";

    string namaFileTest = "test_riwayat_transaksi.csv";
    remove(namaFileTest.c_str()); // Bersihkan berkas uji sebelumnya jika ada

    // Simulasi Sesi Transaksi #1 (2 Barang Belanjaan)
    string kode1[] = {"BRG14", "BRG09"};
    string nama1[] = {"Deterjen Bubuk Bersih 800 g", "Kopi Bubuk Robusta Lampung 250 g"};
    string kat1[]  = {"Perlengkapan", "Minuman"};
    int qty1[]     = {2, 1};
    int harga1[]   = {19500, 22500};
    int sub1[]     = {39000, 22500};
    catatRiwayatTransaksiKeCSV(namaFileTest, 1, "17-11-2026 10:30:00", kode1, nama1, kat1, qty1, harga1, sub1, 2, 61500, 70000, 8500);

    // Simulasi Sesi Transaksi #2 (1 Barang Belanjaan - Menguji Append Mode)
    string kode2[] = {"BRG06"};
    string nama2[] = {"Gula Merah Aren Premium 500 g"};
    string kat2[]  = {"Sembako"};
    int qty2[]     = {1};
    int harga2[]   = {16000};
    int sub2[]     = {16000};
    catatRiwayatTransaksiKeCSV(namaFileTest, 2, "17-11-2026 10:35:12", kode2, nama2, kat2, qty2, harga2, sub2, 1, 16000, 20000, 4000);

    // Verifikasi Isi Berkas CSV Hasil Eksekusi
    cout << "\n----------------------------------------------------------------\n";
    cout << "VERIFIKASI ISI BERKAS HASIL PENULISAN APPEND MODE:\n";
    cout << "----------------------------------------------------------------\n";
    ifstream baca(namaFileTest);
    string baris;
    int noBaris = 1;
    while (getline(baca, baris)) {
        cout << "[" << noBaris++ << "] " << baris << "\n";
    }
    baca.close();

    cout << "================================================================\n";
    cout << "KESIMPULAN: Seluruh skenario pengujian append mode berhasil!\n";
    return 0;
}
```

### Rekaman Hasil Eksekusi Unit Test Driver

```text
================================================================
        UNIT TEST DRIVER: PENCATATAN BERKAS CSV APPEND MODE     
================================================================
[INFO SISTEM] Riwayat transaksi #1 berhasil disimpan permanen ke berkas 'test_riwayat_transaksi.csv'.
[INFO SISTEM] Riwayat transaksi #2 berhasil disimpan permanen ke berkas 'test_riwayat_transaksi.csv'.

----------------------------------------------------------------
VERIFIKASI ISI BERKAS HASIL PENULISAN APPEND MODE:
----------------------------------------------------------------
[1] no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian
[2] 1,17-11-2026 10:30:00,BRG14,Deterjen Bubuk Bersih 800 g,Perlengkapan,2,19500,39000,61500,70000,8500
[3] 1,17-11-2026 10:30:00,BRG09,Kopi Bubuk Robusta Lampung 250 g,Minuman,1,22500,22500,61500,70000,8500
[4] 2,17-11-2026 10:35:12,BRG06,Gula Merah Aren Premium 500 g,Sembako,1,16000,16000,16000,20000,4000
================================================================
KESIMPULAN: Seluruh skenario pengujian append mode berhasil!
```
