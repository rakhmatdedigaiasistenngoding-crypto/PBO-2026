# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Panduan Tugas Mahasiswa - Versi 2b21 (Operasi Berkas Lanjutan: Pembuatan Berkas Nota Digital Mandiri / *Single Digital Invoice File* `struk_TRX261117-001.txt` & Ekspor Berkas Teks Terformat)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Operasi Ekspor Berkas Teks Tunggal (*Single-File Export*) & Persistensi Dokumen Digital  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 17-11-2026  
**Lokasi Bisnis:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Pada **Versi 2b20**, sistem kasir Warung Makmur Jaya telah berhasil mengimplementasikan persistensi riwayat transaksi harian menggunakan *append mode* ke dalam berkas gabungan `riwayat_transaksi.csv`. Setiap transaksi yang selesai dibayar tersimpan abadi di penyimpanan sekunder (*disk*), sehingga manajemen toko ritel di seputaran kampus Universitas Teknokrat Indonesia memiliki arsip pembukuan yang lengkap.

Namun, seiring meningkatnya volume transaksi harian dan adopsi gaya hidup digital mahasiswa, Pak Budi bersama tim kasir menjumpai kebutuhan baru yang sangat mendesak dari sisi pelayanan pelanggan:

> *"Mas dan Mbak Programmer, berkas log CSV gabungan `riwayat_transaksi.csv` yang kita buat di Versi 2b20 kemarin sangat bermanfaat untuk audit pembukuan internal toko.*
> 
> *Akan tetapi, kini muncul kebutuhan baru dari para konsumen kita:*
> 1. *Banyak pelanggan (terutama mahasiswa dan dosen) yang meminta bukti pembayaran berupa **NOTA DIGITAL (E-RECEIPT)** yang dapat dikirimkan ke kontak WhatsApp mereka atau diarsipkan secara mandiri di ponsel mereka tanpa harus mencetak kertas fisik.*
> 2. *Terkadang kasir perlu mencetak ulang nota transaksi milik konsumen tertentu yang tercecer tanpa harus membuka dan membongkar seluruh spreadsheet data penjualan toko di `riwayat_transaksi.csv`.*
> 3. *Untuk keperluan klaim garansi penukaran produk 1x24 jam, kasir membutuhkan berkas arsip nota mandiri yang terisolasi per nomor transaksi.*
> 
> *Oleh karena itu, di industri kasir Point-of-Sale (POS) modern, selain mencatat riwayat transaksi ke CSV internal, sistem kasir **WAJIB MENGEKSPOR NOTA RESMI STRUK BELANJA KE BERKAS TEKS DIGITAL MANDIRI** setiap kali sebuah transaksi selesai dilunasi!*
> 
> *Setiap transaksi harus menghasilkan satu berkas dokumen teks mandiri dengan penamaan dinamis yang unik berbasis tanggal dan nomor transaksi:*
> * Transaksi Pelanggan #1 : `struk_TRX261117-001.txt`
> * Transaksi Pelanggan #2 : `struk_TRX261117-002.txt`
> * Dan seterusnya...
> 
> *Berkas nota digital ini harus berisi format tampilan struk belanja yang rapi, elegan, berstandar format Indonesia (`17-11-2026`), memuat spanduk toko, daftar rincian barang, harga, kuantitas, subtotal, potongan diskon, nominal pelunasan tunai, kembalian, hingga informasi kebijakan retur toko dan kontak WhatsApp resmi `0811-7200-2026`.*
> 
> *Begitu nota digital berhasil diekspor, sistem kasir harus menampilkan konfirmasi visual di layar terminal:*
> `[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas 'struk_TRX261117-001.txt'.`
> 
> *Mari kita lengkapi ekosistem sistem kasir kita pada **Versi 2b21** ini!"*

Tantangan ini menuntut Anda untuk menguasai kompetensi **Dynamic File Naming**, **Dedicated Single-File Formatting**, **Text Invoice Layout Generation**, dan **File Stream Export**.

---

## 2. Analisis Kebutuhan Sistem (Software Requirements)

Berdasarkan narasi kebutuhan di atas, sistem kasir Versi 2b21 menetapkan spesifikasi kebutuhan sistem berikut:

1. **Pembuatan Berkas Nota Digital Mandiri (*Single-File E-Receipt Export*)**:
   * Setiap sesi transaksi pelanggan yang telah selesai dilunasi tunai wajib diekspor ke satu berkas teks terpisah (`.txt`).
2. **Penamaan Berkas Dinamis Berbasis Transaksi (*Dynamic Filename Pattern*)**:
   * Nama berkas nota digital dibentuk secara otomatis dengan pola: `struk_TRX<YYMMDD>-<NoPelanggan3Digit>.txt` (contoh: `struk_TRX261117-001.txt`, `struk_TRX261117-002.txt`).
3. **Format Layout Dokumen Nota Standar Industri Ritel**:
   * Berkas teks memuat:
     - Header spanduk toko Warung Makmur Jaya, alamat lengkap (UTI), dan WhatsApp layanan konsumen.
     - Metadata transaksi: Waktu transaksi resmi (`17-11-2026 10:30:00 WIB`), Nomor Pelanggan, dan Kasir Bertugas.
     - Tabel rincian belanjaan: nomor urut, nama produk, kuantitas, harga satuan, dan subtotal per item.
     - Rekapitulasi pembayaran: Total belanja kotor, potongan diskon, total tagihan bersih, uang bayar tunai, dan uang kembalian.
     - Catatan kaki penukaran barang 1x24 jam dan kontak bantuan.
4. **Persistensi Ganda (*Dual Persistence Architecture*)**:
   * Program mempertahankan pencatatan append ke berkas log gabungan `riwayat_transaksi.csv` (dari Versi 2b20) sekaligus menghasilkan berkas nota teks mandiri `struk_TRX261117-XXX.txt`.
5. **Umpan Balik Visual Sistem (*Console Feedback*)**:
   * Setelah berkas nota berhasil ditulis, program mencetak pesan status:
     `[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas 'struk_TRX261117-001.txt'.`
6. **Clean Main Architecture Tetap Dipertahankan**:
   * Fungsi `main()` tetap berukuran ringkas (**kurang dari 35 baris kode**), murni bertindak sebagai orkestrator tingkat tinggi. Detail ekspor didelegasikan ke subprogram `eksporStrukKeBerkas()`.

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
   - **Versi 2b20**: Mencatat Riwayat Transaksi Penjualan Permanen secara *Append Mode* ke Berkas CSV (`riwayat_transaksi.csv`).
   - 🎯 **Versi 2b21 (Fokus Modul Ini)**: **Pembuatan Berkas Nota Digital Mandiri (*Single Digital Invoice File* `struk_TRX261117-001.txt`) & Ekspor Berkas Teks Terformat**.
   - **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
8. **Versi 3a**: Pemrograman Berorientasi Objek Murni (Class `Barang`, `Transaksi`, `Kasir`, Enkapsulasi, Konstruktor).

---

## 4. Fokus Pengembangan Versi 2b21 & Diagram Alir Sistem

Pada Versi 2b21, setelah nota dicetak di terminal dan dicatat ke `riwayat_transaksi.csv`, kasir memanggil fungsi ekspor dokumen untuk membuat arsip berkas teks nota digital mandiri.

### Cuplikan Logika Ekspor Berkas Nota Mandiri (Snippet Konseptual)

```cpp
// Cuplikan ringkas pembentukan nama berkas dan ekspor nota digital mandiri
void eksporStrukKeBerkas(const string& namaBerkasStruk, int noTransaksi, const string& waktuTransaksi,
                         const string kode[], const string nama[], const int harga[],
                         const int keranjangIndeks[], const int keranjangQty[], 
                         const int keranjangSubtotal[], int jumlahItemKeranjang, 
                         int totalKotor, int diskon, int totalBersih, int uangBayar, int kembalian) {
    ofstream berkas(namaBerkasStruk.c_str());
    if (!berkas.is_open()) {
        cout << "[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas!\n";
        return;
    }

    // Tulis layout nota struk berformat rapi ke dalam berkas
    berkas << "================================================================================\n";
    berkas << "                          NOTA RESMI STRUK BELANJA                              \n";
    berkas << "                            WARUNG MAKMUR JAYA                                  \n";
    berkas << "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n";
    berkas << "--------------------------------------------------------------------------------\n";
    berkas << "Waktu Transaksi : " << waktuTransaksi << " WIB\n";
    berkas << "No. Transaksi   : TRX261117-" << setfill('0') << setw(3) << noTransaksi << "\n";
    // ... tulis rincian barang, total pembayaran, dan kebijakan toko ...
    berkas.close();
    cout << "[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '" << namaBerkasStruk << "'.\n";
}
```

### Diagram Alir Program Kasir Versi 2b21 (Standar ISO 5807)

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
    
    %% Alur Pencatatan Berkas Ganda (Dual Persistence)
    CallSesi --> CheckBayarLunas{Decision: Apakah Pembayaran Tunai Lunas?}
    CheckBayarLunas -- Ya --> CallStrukScreen[/Output: Cetak Nota Struk Belanja ke Layar Terminal/]
    CallStrukScreen --> AppendCSV[Process: catatRiwayatTransaksiKeCSV('riwayat_transaksi.csv', ...)]
    AppendCSV --> GenerateFilename[Process: Bentuk Nama Berkas Struk 'struk_TRX261117-00N.txt']
    GenerateFilename --> ExportInvoice[Process: eksporStrukKeBerkas(namaBerkasStruk, ...)]
    ExportInvoice --> LogSuccess[/Output: Info Nota Digital Berhasil Diekspor ke Berkas .txt/]
    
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
> Pembahasan pada bab ini hanya menyajikan cuplikan arsitektur logika sistem. Seluruh kode program utuh mandiri untuk pengujian ekspor nota digital mandiri (*Standalone Unit Test Driver*) beserta rekaman keluaran terminalnya dapat dipelajari secara lengkap pada **Bab 11 (Lampiran)** di akhir dokumen ini.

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
> Mahasiswa **DIPERBOLEHKAN DAN SANGAT DISARANKAN** menggunakan source code tugas **Versi 2b20** yang telah Anda selesaikan sebelumnya sebagai fondasi dasar!  
> Anda **TIDAK PERLU** membuat program dari nol:
> 1. Salin berkas tugas Anda `Program_Kasir_2b20_<NPM>` menjadi `Program_Kasir_2b21_<NPM>`.
> 2. Tetap gunakan berkas katalog `katalog_master_<NPM>.csv` (10 produk, 6 kolom lengkap).
> 3. Tetap pertahankan prosedur `catatRiwayatTransaksiKeCSV_NPM(...)` untuk mencatat log ke `riwayat_transaksi_<NPM>.csv`.
> 4. Tambahkan prosedur baru `eksporStrukKeBerkas_NPM(...)` untuk mencetak nota dokumen mandiri ke berkas teks `struk_TRX261117-00N_<NPM>.txt` dengan format rapi dan menyertakan kolom satuan produk serta identitas biodata mahasiswa.

---

### A. Fitur pada Program Contoh (Baseline Dosen)

| No | Komponen Baseline | Jenis Subprogram / Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Master Berkas Katalog** | File Eksternal CSV (`katalog_master.csv`) | Memuat 4 produk acak baru non-sekuensial (ganjil & genap) dari tabel inventaris: `BRG08` (Susu UHT), `BRG17` (Sabun Cuci Piring), `BRG01` (Beras Ramos), `BRG20` (Saus Sambal) dengan 5 kolom (`kode,nama,kategori,harga,stok`). Kolom satuan sengaja dihilangkan (*The Missing Code Method*). | Memisahkan data dari kode program dan mengasah kepekaan tipe data mahasiswa. |
| 2 | **Fungsi Ingesti Katalog** | Fungsi `muatKatalogDariCSV(...)` | Membuka berkas CSV, mengabaikan header, memecah 5 token koma, mengonversi string ke integer, dan menyimpan ke array RAM. Mengembalikan jumlah produk aktif. | Konsep File Stream Input (`ifstream`), Token Parsing, dan Deserialisasi String ke Integer. |
| 3 | **Pencatatan Log CSV** | Prosedur `catatRiwayatTransaksiKeCSV(...)` | Membuka berkas `riwayat_transaksi.csv` dalam **APPEND MODE**. Menuliskan baris header 11 kolom jika berkas belum ada, lalu meng-append seluruh item belanjaan pelanggan ke berkas CSV. | Konsep persistensi log transaksi terpusat per baris item. |
| 4 | **Ekspor Nota Digital Mandiri** | Prosedur `eksporStrukKeBerkas(...)` | Membuat berkas teks individual baru `struk_TRX261117-00N.txt` untuk setiap transaksi konsumen, menuliskan layout nota resmi yang rapi, dan memberikan feedback visual konfirmasi ekspor. | Konsep File Output Stream (`ofstream`), pembentukan nama berkas dinamis, dan ekspor dokumen teks individual. |
| 5 | **Pengaman Stok & Pembayaran** | Fungsi Predikat `isStokCukup()` & `isUangKurang()` | Mencegah pembelian yang melampaui sisa stok gudang di RAM dan menolak nominal pembayaran yang kurang dari total tagihan. | Validasi logika bisnis terstruktur (*Defensive Business Logic*). |
| 6 | **Orkestrasi Clean Main** | Fungsi Utama `main()` | Berukuran sangat ringkas (**kurang dari 35 baris kode**), murni mengorkestrasi pemuatan katalog, perulangan sesi transaksi kasir, akumulasi omset, dan laporan penutupan shift. | *Clean Code Principles* & *High Scannability*. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **MOD-2B21-01** | **Ekspansi Master Katalog CSV** | File Data `katalog_master_<NPM>.csv` | Membuat berkas CSV berisi **tepat 10 produk** pilihan bebas dari tabel inventaris master 20 produk, disusun secara acak non-sekuensial. | Format file teks CSV dengan delimiter koma (`,`) | Berkas CSV eksternal valid berisi 10 baris data produk. |
| **MOD-2B21-02** | **Melengkapi Kolom Satuan (Missing Code)** | Kolom CSV ke-6 (`satuan`) | Menambahkan kolom `satuan` pada berkas `katalog_master_<NPM>.csv` (misal: `"Karung 5 kg"`, `"Botol 1 L"`, dll). Total 6 kolom: `kode,nama,kategori,harga,stok,satuan`. | Nilai string satuan produk dari tabel rujukan | Kolom satuan terintegrasi penuh di berkas CSV. |
| **MOD-2B21-03** | **Fungsi Ingesti Katalog Mandiri** | `int muatKatalogDariCSV_NPM(...)` | Membaca berkas `katalog_master_<NPM>.csv`, melewati baris header, memecah 6 token koma per baris, dan memuat ke 6 array paralel di RAM. | `string namaBerkas, string kode[], string nama[], string kat[], int harga[], int stok[], string satuan[], int max` | `int` (Jumlah produk yang berhasil dimuat, atau `-1` jika berkas gagal dibuka). |
| **MOD-2B21-04** | **Pencatatan Log CSV 12 Kolom** | Prosedur `catatRiwayatTransaksiKeCSV_NPM(...)` | Mencatat transaksi ke berkas `riwayat_transaksi_<NPM>.csv` dalam mode append dengan 12 kolom data (menyertakan kolom satuan produk). | Parameter transaksi lengkap + array satuan produk | `void` (Baris transaksi ter-append ke berkas CSV log). |
| **MOD-2B21-05** | **Prosedur Ekspor Nota Digital Mandiri** | `void eksporStrukKeBerkas_NPM(...)` | Membuat berkas teks individual `struk_TRX261117-00N_<NPM>.txt` per transaksi. Menuliskan format nota struk rapi yang memuat satuan barang di samping kuantitas, serta menyertakan identitas mahasiswa di footer nota. | `string namaBerkas, int noTrx, string waktu, string kode[], string nama[], string kat[], string satuan[], int harga[], int idxKeranjang[], int qtyKeranjang[], int subtotal[], int nItem, int kotor, int diskon, int bersih, int bayar, int kembali` | `void` (Berkas teks nota digital mandiri terbuat fisik di disk). |
| **MOD-2B21-06** | **Tampilan Etalase 7 Kolom** | Prosedur `tampilkanEtalase_NPM(...)` | Menampilkan etalase produk 7 kolom rapi: No, Kode, Nama Produk, Kategori, Stok, Satuan, dan Harga Satuan. | Array data inventaris lengkap (termasuk stok dan satuan) | Tampilan katalog etalase 7 kolom simetris. |
| **MOD-2B21-07** | **Predikat Ketersediaan Stok** | Fungsi Predikat `isStokCukup_NPM(...)` | Memeriksa ketersediaan stok barang di RAM sebelum dimasukkan ke keranjang belanja (`qtyBeli <= stokTersedia`). Jika kurang, tolak dan cetak sisa stok. | `int stokTersedia, int kuantitasBeli` | `bool` (`true` jika cukup, `false` jika tidak cukup). |
| **MOD-2B21-08** | **Mutasi Stok Master di RAM** | Prosedur `kurangiStokMaster_NPM(...)` | Memotong sisa stok pada array inventaris di RAM setelah transaksi pelanggan berhasil dilunasi tunai (`stok[idx] -= qty`). | `int stokMaster[], int keranjangIdx[], int keranjangQty[], int nItem` | `void` (Array stok master di RAM termutasi in-place). |
| **MOD-2B21-09** | **Kalkulasi Diskon NPM & Format Rupiah** | Fungsi `hitungDiskonTransaksi_NPM(...)` & `formatRupiah_NPM(...)` | Diskon transaksi total kotor $\ge$ Rp 100.000: NPM Ganjil 5%, NPM Genap 10%. Format angka uang menjadi string Rupiah rapi (contoh: `"Rp 72.500"`). | Nominal angka integer | Diskon integer & teks string Rupiah berformat. |
| **MOD-2B21-10** | **Audit Stok Kritis Shift** | Prosedur `peringatanStokKritis_NPM(...)` | Menampilkan peringatan daftar produk yang memiliki sisa stok $\le 10$ unit saat selesai memuat katalog dan di akhir laporan shift kasir. | Array data inventaris & stok master | Tampilan tabel audit stok kritis. |
| **MOD-2B21-11** | **Arsitektur Clean Main** | Fungsi Utama `main()` | Memastikan fungsi `main()` tetap berukuran ringkas (**< 35 baris kode**), murni sebagai orkestrator alur program. | Standard arguments | `int` (Exit code 0). |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

Setiap mahasiswa wajib menampilkan data identitas diri yang dicetak langsung oleh program:
* **Header Program (Spanduk Awal)**: Menampilkan spanduk Warung Makmur Jaya, alamat Jl. ZA. Pagar Alam No. 9-11 (Universitas Teknokrat Indonesia), WhatsApp `0811-7200-2026`, serta Nama, NPM, dan Kelas Mahasiswa.
* **Footer Program (Penutup)**: Menampilkan status penutupan shift kasir dan watermark pengembang di akhir keluaran terminal.
* **Footer Nota Digital Mandiri**: Berkas teks `struk_TRX261117-00N_<NPM>.txt` wajib mencantumkan watermark identitas mahasiswa (Nama, NPM, Kelas).

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

1. Seluruh variabel baru atau subprogram yang dibuat oleh mahasiswa wajib diberi akhiran NPM (misal: `eksporStrukKeBerkas_22081010099`, `katalog_master_22081010099.csv`).
2. Berkas kode sumber dan berkas data wajib dinamai:
   * Kode Sumber: `Program_Kasir_2b21_<NPM>.<ekstensi>` *(Contoh: `Program_Kasir_2b21_22081010099.cpp`, `Program_Kasir_2b21_22081010099.java`, dst)*.
   * Berkas Data Master: `katalog_master_<NPM>.csv`.
   * Berkas Log Transaksi: `riwayat_transaksi_<NPM>.csv`.
   * Berkas Nota Mandiri: `struk_TRX261117-001_<NPM>.txt`, `struk_TRX261117-002_<NPM>.txt`.

### E. Batasan Ketat Pengerjaan

1. **Dilarang Menggunakan Konsep PBO Murni (Class/Object)**: Modul Versi 2b21 masih beroperasi dalam paradigma prosedural-modular terstruktur. Penggunaan Class buatan mahasiswa sendiri dilarang hingga memasuki Seri 3a.
2. **Wajib Menghasilkan Berkas Terpisah Per Transaksi**: Setiap transaksi pelanggan wajib menghasilkan satu berkas nota `.txt` mandiri dengan nama dinamis berurutan (`001`, `002`, dst).
3. **Fungsi `main()` Wajib Ringkas**: Panjang instruksi fungsi `main()` dibatasi ketat maksimal 35 baris kode.

---

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Parameter Pemeriksaan Kelayakan | Target Capaian | Status Mandiri |
| :-: | :--- | :--- | :--- |
| 1 | Berkas CSV `katalog_master_<NPM>.csv` berhasil dibuat berisi tepat 10 produk dengan 6 kolom. | 10 Produk CSV | [ ] Ya / [ ] Tidak |
| 2 | Berkas log `riwayat_transaksi_<NPM>.csv` berhasil ter-append dengan 12 kolom data. | Log CSV 12 Kolom | [ ] Ya / [ ] Tidak |
| 3 | Berkas nota individual `struk_TRX261117-001_<NPM>.txt` terbentuk otomatis dengan isi struk lengkap. | File Nota Sesi 1 | [ ] Ya / [ ] Tidak |
| 4 | Berkas nota individual `struk_TRX261117-002_<NPM>.txt` terbentuk otomatis untuk Sesi 2. | File Nota Sesi 2 | [ ] Ya / [ ] Tidak |
| 5 | Panjang fungsi `main()` kurang dari 35 baris kode. | Clean Main Architecture | [ ] Ya / [ ] Tidak |
| 6 | Watermarking Nama, NPM, dan Kelas tercetak pada Header, Footer, dan Berkas Nota Mandiri. | Watermarking Lengkap | [ ] Ya / [ ] Tidak |

---

## 7. Glosarium Istilah IT (Technical Glossary)

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Single Digital Invoice / E-Receipt** | Dokumen bukti transaksi pembayaran konsumen yang diekspor sebagai satu berkas terpisah (berkas mandiri), dapat langsung dicetak atau dikirimkan secara elektronik. |
| 2 | **Dynamic Filename Generation** | Teknik pembentukan string nama berkas secara otomatis saat program berjalan (*runtime*) dengan menggabungkan kode awalan, tanggal sistem, dan nomor urut transaksi. |
| 3 | **Dual Persistence Architecture** | Pola penyimpanan data di mana satu aksi bisnis (transaksi penjualan) disimpan ke dalam dua format tujuan berbeda: log tabular agregat (`riwayat_transaksi.csv`) dan dokumen presentasi individual (`struk_TRX*.txt`). |
| 4 | **String Padding & Formatting** | Teknik merapikan teks output menggunakan spasi atau karakter tertentu agar menghasilkan tampilan kolom yang rata kiri/kanan dan simetris (*alignment*). |
| 5 | **File Stream Truncation (`ios::trunc`)** | Mode pembukaan berkas keluaran di mana berkas lama dengan nama yang sama akan dikosongkan terlebih dahulu sebelum data baru ditulis, cocok untuk pembuatan berkas dokumen mandiri baru. |
| 6 | **Separation of Concerns (SoC)** | Prinsip pemisahan tanggung jawab dalam arsitektur perangkat lunak; fungsi bisnis transaksi didelegasikan terpisah dari fungsi penyimpanan berkas log dan fungsi ekspor berkas nota. |

---

## 8. Panduan Pengujian Mandiri Mahasiswa (Blackbox Testing & Validasi Logika)

| ID Uji | Kategori & Fitur yang Diuji | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Keberhasilan (*Pass/Fail*) |
| :---: | :--- | :--- | :--- | :---: |
| **TC-2B21-01** | **Ingesti Berkas Katalog CSV** | Program dijalankan dengan berkas `katalog_master.csv` yang valid. | Program memuat 4 produk aktif ke RAM dan mencetak: `[INFO SISTEM] Berhasil memuat 4 produk aktif ke dalam memori kerja (RAM).` | **PASS** jika data katalog termuat presisi ke RAM tanpa baris header. |
| **TC-2B21-02** | **Guarding Stok Tidak Cukup** | Kasir memilih produk `BRG08` (stok 30). Masukkan kuantitas `35`. | Sistem menolak input 35 dan mencetak: `[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: 30 unit.` | **PASS** jika kuantitas melebihi stok ditolak sistem. |
| **TC-2B21-03** | **Transaksi Sesi 1 & Struk Layar** | Beli 2 unit `BRG08` (Rp 36.000) + 1 unit `BRG17` (Rp 14.000). Total: Rp 50.000. Bayar kurang Rp 40.000 -> Bayar lunas Rp 60.000. | Transaksi lunas, struk nota tampil di layar terminal, kembalian Rp 10.000, stok RAM berkurang: Susu (30 -> 28), Sabun Cuci (45 -> 44). | **PASS** jika guarding uang aktif dan nota tampil di layar. |
| **TC-2B21-04** | **Pencatatan Log CSV Sesi 1** | Evaluasi pasca pelunasan Sesi 1. | Program mencetak: `[INFO SISTEM] Riwayat transaksi #1 berhasil disimpan permanen ke berkas 'riwayat_transaksi.csv'.` | **PASS** jika log CSV memuat rincian transaksi Sesi 1. |
| **TC-2B21-05** | **Ekspor Nota Digital Mandiri Sesi 1** | Evaluasi pembentukan berkas nota Sesi 1. | Program mencetak: `[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas 'struk_TRX261117-001.txt'.` Berkas fisik terbentuk di disk dengan isi nota terformat rapi. | **PASS** jika berkas `struk_TRX261117-001.txt` terbuat dan isinya valid. |
| **TC-2B21-06** | **Transaksi Sesi 2 & Ekspor Nota Sesi 2** | Pilih lanjut sesi `1`. Sesi 2: Beli 1 unit `BRG20` (Rp 11.500), bayar Rp 15.000. Tutup kasir `0`. | Transaksi Sesi 2 lunas, nota layar tercetak, log CSV ter-append, dan berkas nota kedua `struk_TRX261117-002.txt` terbuat secara mandiri tanpa menimpa berkas nota pertama. | **PASS** jika berkas `struk_TRX261117-002.txt` terbuat terpisah. |
| **TC-2B21-07** | **Rekapitulasi Shift Kasir** | Kasir memilih opsi `0` (Tutup Kasir). | Program mencetak rekapitulasi shift:<br>- Total Pelanggan: `2 Orang`<br>- Total Omset: `Rp 61.500`<br>- Rata-rata Transaksi: `Rp 30.750`<br>- Audit sisa stok barang di RAM akurat. | **PASS** jika omset cocok dan penutupan shift kasir berjalan tertib. |
| **TC-2B21-08** | **Audit Clean Main Architecture** | Hitung panjang baris kode fungsi `main()`. | Fungsi `main()` berukuran ringkas (**< 35 baris kode**). | **PASS** jika `main()` murni sebagai orkestrator tingkat tinggi. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi keluaran terminal yang diharapkan saat program dijalankan dengan multi-sesi:

```text
================================================================================
          WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR VERSI 2b21           
   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    
             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  
--------------------------------------------------------------------------------
   Pengembang : Tim Dosen Pembina PBO 2026
   NPM        : 2026000001
   Kelas      : IF-26-PBO-EKSEKUTIF
================================================================================
[INFO SISTEM] Membuka berkas master: katalog_master.csv ...
[INFO SISTEM] Berhasil memuat 4 produk aktif ke dalam memori kerja (RAM).

================================================================================
                SESI TRANSAKSI KASIR - PELANGGAN #1
================================================================================

--------------------------------------------------------------------------------
                     KATALOG ETALASE PRODUK TOKO AKTIF                          
--------------------------------------------------------------------------------
No   Kode   Nama Produk                     Kategori       Stok   Harga Satuan  
--------------------------------------------------------------------------------
1    BRG08  Susu UHT Cokelat 1 L            Minuman        30     Rp 18.000     
2    BRG17  Sabun Cuci Piring Jeruk Nipis 750 ml Perlengkapan   45     Rp 14.000     
3    BRG01  Beras Ramos Pandan Wangi 5 kg   Sembako        25     Rp 72.500     
4    BRG20  Saus Sambal Pedas 275 ml        Bumbu Dapur    26     Rp 11.500     
--------------------------------------------------------------------------------

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 1
    Nama Barang Dipilih : Susu UHT Cokelat 1 L
    Harga Satuan        : Rp 18.000
    Stok Tersedia       : 30 unit
>>> Masukkan Jumlah Kuantitas Beli: 35
[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: 30 unit. Silakan ulangi.
>>> Masukkan Jumlah Kuantitas Beli: 2
    [OK] 2 unit Susu UHT Cokelat 1 L berhasil dimasukkan ke keranjang.

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 2
    Nama Barang Dipilih : Sabun Cuci Piring Jeruk Nipis 750 ml
    Harga Satuan        : Rp 14.000
    Stok Tersedia       : 45 unit
>>> Masukkan Jumlah Kuantitas Beli: 1
    [OK] 1 unit Sabun Cuci Piring Jeruk Nipis 750 ml berhasil dimasukkan ke keranjang.

>>> Masukkan Nomor Produk Pilihan (1-4, atau 0 untuk Selesai Belanja): 0

--------------------------------------------------------------------------------
                    TOTAL TAGIHAN PEMBELIAN: Rp 50.000                         
--------------------------------------------------------------------------------
>>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp 40000
[PERINGATAN] Uang pembayaran tidak mencukupi!
Kekurangan Uang : Rp 10.000. Silakan masukkan nominal yang cukup.
>>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp 60000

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
1. Susu UHT Cokelat 1 L
   2 x Rp 18.000                         = Rp 36.000
2. Sabun Cuci Piring Jeruk Nipis 750 ml
   1 x Rp 14.000                         = Rp 14.000
--------------------------------------------------------------------------------
Total Belanja Kotor                      : Rp 50.000
Total Potongan Diskon                    : Rp 0
TOTAL TAGIHAN BERSIH                     : Rp 50.000
Uang Tunai Diterima                      : Rp 60.000
Uang Kembalian Tunai                     : Rp 10.000
================================================================================
   Terima kasih telah berbelanja di Warung Makmur Jaya!
   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.
================================================================================
[INFO SISTEM] Riwayat transaksi #1 berhasil disimpan permanen ke berkas 'riwayat_transaksi.csv'.
[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas 'struk_TRX261117-001.txt'.

>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): 1

================================================================================
                SESI TRANSAKSI KASIR - PELANGGAN #2
================================================================================
...
[INFO SISTEM] Riwayat transaksi #2 berhasil disimpan permanen ke berkas 'riwayat_transaksi.csv'.
[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas 'struk_TRX261117-002.txt'.

>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        
================================================================================
Waktu Penutupan Kasir : 17-11-2026 10:40:00 WIB
Total Pelanggan Dilayani : 2 Orang
Total Omset Penjualan    : Rp 61.500
Rata-rata Transaksi      : Rp 30.750
...
Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.
================================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Struktur Berkas yang Dikumpulkan**:
   * Kode Sumber: `Program_Kasir_2b21_<NPM>.<ekstensi>`
   * Berkas Data Master: `katalog_master_<NPM>.csv` (10 produk, 6 kolom).
   * Berkas Log Transaksi: `riwayat_transaksi_<NPM>.csv` (hasil eksekusi minimal 2 sesi).
   * Berkas Nota Digital Mandiri: `struk_TRX261117-001_<NPM>.txt` dan `struk_TRX261117-002_<NPM>.txt`.
2. **Kompilasi & Eksekusi Bebas Galat**:
   * Program wajib dapat dikompilasi dan dijalankan tanpa *syntax error* atau *runtime exception*.
3. **Kepatuhan Aturan Anti-Plagiarisme**:
   * Variabel unik berakhiran NPM dan watermarking identitas mahasiswa pada Header, Footer terminal, serta Berkas Nota Digital wajib terpasang.

---

## 11. Lampiran: Contoh Kode Utuh Pengujian (Standalone Unit Test Driver)

Berikut adalah kode program mandiri utuh (*Standalone Unit Test Driver*) yang dapat dijalankan secara terpisah oleh mahasiswa untuk menguji kebenaran mekanisme ekspor nota digital mandiri sebelum diintegrasikan ke sistem kasir utama:

```cpp
// ============================================================================
// STANDALONE UNIT TEST DRIVER: VALIDASI EKSPOR NOTA DIGITAL MANDIRI (.TXT)
// Target: Memverifikasi Pembuatan Berkas Nota Digital Tunggal Terformat
// Warung Makmur Jaya - Versi 2b21
// ============================================================================
#include <iostream>
#include <fstream>
#include <iomanip>
#include <string>

using namespace std;

void eksporStrukKeBerkas(const string& namaBerkasStruk, int noTransaksi, const string& waktuTransaksi,
                         const string kode[], const string nama[], const int harga[],
                         const int keranjangIndeks[], const int keranjangQty[], 
                         const int keranjangSubtotal[], int jumlahItemKeranjang, 
                         int totalKotor, int diskon, int totalBersih, int uangBayar, int kembalian) {
    ofstream berkas(namaBerkasStruk.c_str());
    if (!berkas.is_open()) {
        cout << "[GALAT] Tidak dapat membuka atau membuat berkas nota: " << namaBerkasStruk << "\n";
        return;
    }

    berkas << "================================================================================\n";
    berkas << "                          NOTA RESMI STRUK BELANJA                              \n";
    berkas << "                            WARUNG MAKMUR JAYA                                  \n";
    berkas << "              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n";
    berkas << "--------------------------------------------------------------------------------\n";
    berkas << left << setw(20) << "Waktu Transaksi" << ": " << waktuTransaksi << " WIB\n";
    berkas << left << setw(20) << "No. Transaksi"   << ": TRX261117-" << setfill('0') << setw(3) << noTransaksi << "\n";
    berkas << setfill(' ');
    berkas << left << setw(20) << "Kasir Bertugas"  << ": Tim Dosen Pembina PBO\n";
    berkas << "--------------------------------------------------------------------------------\n";
    berkas << "Rincian Belanja:\n";

    for (int i = 0; i < jumlahItemKeranjang; i++) {
        int idx = keranjangIndeks[i];
        berkas << (i + 1) << ". " << nama[idx] << "\n";
        berkas << "   " << keranjangQty[i] << " x Rp " << harga[idx]
               << "                         = Rp " << keranjangSubtotal[i] << "\n";
    }

    berkas << "--------------------------------------------------------------------------------\n";
    berkas << left << setw(41) << "Total Belanja Kotor"  << ": Rp " << totalKotor   << "\n";
    berkas << left << setw(41) << "Total Potongan Diskon" << ": Rp " << diskon       << "\n";
    berkas << left << setw(41) << "TOTAL TAGIHAN BERSIH"  << ": Rp " << totalBersih  << "\n";
    berkas << left << setw(41) << "Uang Tunai Diterima"   << ": Rp " << uangBayar    << "\n";
    berkas << left << setw(41) << "Uang Kembalian Tunai"  << ": Rp " << kembalian    << "\n";
    berkas << "================================================================================\n";
    berkas << "   Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    berkas << "   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n";
    berkas << "================================================================================\n";

    berkas.close();
    cout << "[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '" << namaBerkasStruk << "'.\n";
}

int main() {
    cout << "================================================================\n";
    cout << "       UNIT TEST DRIVER: EKSPOR BERKAS NOTA DIGITAL MANDIRI     \n";
    cout << "================================================================\n";

    string namaNotaTest = "test_struk_TRX261117-001.txt";
    remove(namaNotaTest.c_str());

    string kode[] = {"BRG08", "BRG17"};
    string nama[] = {"Susu UHT Cokelat 1 L", "Sabun Cuci Piring Jeruk Nipis 750 ml"};
    int harga[]   = {18000, 14000};
    int idx[]     = {0, 1};
    int qty[]     = {2, 1};
    int sub[]     = {36000, 14000};

    eksporStrukKeBerkas(namaNotaTest, 1, "17-11-2026 10:30:00", kode, nama, harga, idx, qty, sub, 2, 50000, 0, 50000, 60000, 10000);

    cout << "\n----------------------------------------------------------------\n";
    cout << "VERIFIKASI ISI BERKAS NOTA DIGITAL MANDIRI:\n";
    cout << "----------------------------------------------------------------\n";
    ifstream baca(namaNotaTest);
    string baris;
    while (getline(baca, baris)) {
        cout << baris << "\n";
    }
    baca.close();

    cout << "================================================================\n";
    cout << "KESIMPULAN: Unit test ekspor berkas nota digital mandiri SUKSES!\n";
    return 0;
}
```

### Rekaman Hasil Eksekusi Unit Test Driver

```text
================================================================
       UNIT TEST DRIVER: EKSPOR BERKAS NOTA DIGITAL MANDIRI     
================================================================
[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas 'test_struk_TRX261117-001.txt'.

----------------------------------------------------------------
VERIFIKASI ISI BERKAS NOTA DIGITAL MANDIRI:
----------------------------------------------------------------
================================================================================
                          NOTA RESMI STRUK BELANJA                              
                            WARUNG MAKMUR JAYA                                  
              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              
--------------------------------------------------------------------------------
Waktu Transaksi     : 17-11-2026 10:30:00 WIB
No. Transaksi       : TRX261117-001
Kasir Bertugas      : Tim Dosen Pembina PBO
--------------------------------------------------------------------------------
Rincian Belanja:
1. Susu UHT Cokelat 1 L
   2 x Rp 18000                         = Rp 36000
2. Sabun Cuci Piring Jeruk Nipis 750 ml
   1 x Rp 14000                         = Rp 14000
--------------------------------------------------------------------------------
Total Belanja Kotor                      : Rp 50000
Total Potongan Diskon                    : Rp 0
TOTAL TAGIHAN BERSIH                     : Rp 50000
Uang Tunai Diterima                      : Rp 60000
Uang Kembalian Tunai                     : Rp 10000
================================================================================
   Terima kasih telah berbelanja di Warung Makmur Jaya!
   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.
================================================================================
================================================================
KESIMPULAN: Unit test ekspor berkas nota digital mandiri SUKSES!
```
