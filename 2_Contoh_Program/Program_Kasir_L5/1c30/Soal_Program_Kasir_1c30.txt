# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c30 (Keranjang Belanja Multi-Item Statis & Perhitungan Subtotal)
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO - Modul Percabangan Tingkat 5

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Sistem kasir pada Versi 1c1 (Kode SKU) dan Versi 1c2 (Nomor Menu ID) telah mempermudah kasir Warung "Makmur Jaya" dalam mencari produk. Namun, ketika toko mulai ramai di sore hari, Pak Budi kembali mendatangi Anda dengan keluhan yang sangat masuk akal:
> *"Mas/Mbak, masa sistem kasir kita cuma bisa melayani pembeli yang beli 1 barang saja? Di dunia nyata, hampir tidak ada mahasiswa yang datang ke warung cuma beli satu bungkus mie! Mereka biasanya beli 2 bungkus Mie Goreng DAN beli 1 botol Teh Pucuk, kadang ditambah lagi 1 bungkus snack Taro. Kalau kasir harus membuat transaksi baru satu per satu untuk tiap barang, struk belanjanya jadi terpisah-pisah dan pembeli bingung bayarnya! Bagaimana caranya sistem kasir kita bisa menampung lebih dari satu macam barang belanjaan sekaligus, menghitung perkalian Jumlah Beli (Qty) dikali Harga Satuan (Subtotal), lalu menjumlahkan semuanya menjadi Total Tagihan Belanja?"*

Sebagai calon Software Engineer, Anda merancang solusi penampung belanjaan: **Konsep Keranjang Belanja (*Shopping Cart*)**.

Namun, terdapat tantangan pedagogis yang sengaja dipertahankan:
**Mahasiswa belum mempelajari Perulangan (*Looping: for/while*) yang baru akan diajarkan pada Versi 1d.**

Bagaimana menampung banyak barang tanpa looping?
Solusinya adalah **Alokasi Slot Statis (*Static Cart Slots*)**:
Program menyiapkan wadah belanjaan berkapasitas tetap (misal: Slot Belanja 1, Slot Belanja 2, dan Slot Belanja 3). Setiap slot menampung barang yang dipilih, jumlah beli (*Quantity*), dan menghitung subtotalnya masing-masing secara sekuensial.

Pendekatan ini sengaja dirancang agar mahasiswa merasakan langsung betapa repotnya mengelola transaksi jamak secara manual tanpa looping. Saat memasuki **Versi 1d** nanti, mahasiswa akan benar-benar menghargai kekuatan otomatisasi struktur perulangan (*Cognitive Scaffolding*)!

---

## 2. Analisis Kebutuhan Sistem
Berdasarkan keluhan Pak Budi, fitur teknis yang harus ada pada Versi 1c30 adalah:
1. **Kapasitas Keranjang Jamak (*Multi-Item Cart*)**: Sistem mampu mencatat lebih dari 1 transaksi barang dalam satu sesi belanja (Slot 1, Slot 2, dst).
2. **Input Kuantitas (*Quantity / Qty*)**: Kasir dapat menentukan berapa banyak jumlah unit barang yang dibeli untuk tiap slot.
3. **Perhitungan Subtotal Matematis**:
   $$\text{Subtotal} = \text{Jumlah Beli (Qty)} \times \text{Harga Satuan}$$
4. **Akumulasi Total Tagihan Belanja (*Grand Total*)**:
   $$\text{Total Tagihan} = \text{Subtotal Slot 1} + \text{Subtotal Slot 2} + \dots + \text{Subtotal Slot } n$$
5. **Cetak Rincian Struk Belanja Terpadu**: Menampilkan rincian daftar barang yang dibeli beserta subtotal dan total akhirnya.

---

## 3. Roadmap Pengembangan Program Kasir
* **Versi 1a**: Variabel Dasar Tunggal Sekuensial. *(Selesai)*
* **Versi 1b**: Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11**: Percabangan Kaku (*Strict Case-Sensitive*) Kode SKU. *(Selesai)*
* **Versi 1c12**: Normalisasi Huruf (*Case-Insensitive Normalization*). *(Selesai)*
* **Versi 1c13**: Validasi Format Panjang Karakter (*Pre-Condition Validation*). *(Selesai)*
* **Versi 1c2**: Pemilihan Cepat via Nomor Urut ID Angka (`switch - case - break - default`). *(Selesai)*
* **Versi 1c30**: **Keranjang Belanja Multi-Item Statis & Perhitungan Subtotal.** *(Fokus Dokumen Ini)*
* **Versi 1c4**: Metode Pembayaran (`switch`), Biaya Admin, & Diskon Produk.
* **Versi 1d**: Perulangan (*Looping: for/while*) untuk Cetak Nota Otomatis & Keranjang Dinamis.
* **Versi 2a**: Modularisasi Fungsi & Prosedur.
* **Versi 2b**: Operasi Berkas (File I/O) & Persistensi Data (File-Based Database).
* **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni.
* **Versi 3b**: PBO Data Persistence (Repository Pattern).
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c30

```mermaid
flowchart TD
    Start([Mulai Program Kasir 1c30]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>barangTeks[3][5]: String<br/>barangAngka[3][1]: Int<br/>pilihanKode1, pilihanKode2: String<br/>qty1, qty2, harga1, harga2: Int<br/>subtotal1, subtotal2, totalTagihan: Int"}}
    PrepData --> PrintHeader[/"Cetak Header & Biodata Mahasiswa"/]
    
    PrintHeader --> ShowKatalog[/"Tampilkan Katalog 3 Produk Manual"/]
    ShowKatalog --> InputSlot1[/"Input Slot 1: Kode Barang & Qty"/]
    InputSlot1 --> MatchSlot1["Pencocokan Kode Barang 1 via Percabangan<br/>Ambil harga1 & Hitung subtotal1 = harga1 * qty1"]
    
    MatchSlot1 --> InputSlot2[/"Input Slot 2: Kode Barang & Qty"/]
    InputSlot2 --> MatchSlot2["Pencocokan Kode Barang 2 via Percabangan<br/>Ambil harga2 & Hitung subtotal2 = harga2 * qty2"]
    
    MatchSlot2 --> CalcTotal["Hitung Total Tagihan = subtotal1 + subtotal2"]
    CalcTotal --> PrintStruk[/"Cetak Struk Belanja Konsumen Multi-Slot:<br/>Rincian Item 1 (Nama, Satuan, Qty, Harga, Subtotal)<br/>Rincian Item 2 (Nama, Satuan, Qty, Harga, Subtotal)<br/>Grand Total Tagihan<br/>& Footer Biodata Mahasiswa"/]
    PrintStruk --> End([Selesai])
```

* **Fitur yang Dikerjakan**:
  - Mengelola data inventaris menggunakan matriks 2D dari versi sebelumnya.
  - Alokasi variabel slot belanja (Slot 1, Slot 2).
  - Percabangan pemilihan produk untuk masing-masing slot.
  - Operasi aritmetika: perkalian subtotal dan penjumlahan total tagihan.
* **Fitur yang Belum Dikerjakan**:
  - Belum ada perulangan otomatis keranjang belanja (baru hadir di 1d).
  - Belum ada perhitungan diskon voucher & metode pembayaran nontunai (baru hadir di 1c4).
* **Tujuan Edukasi**:
  - **Analitik**: Mahasiswa memahami aliran data (*data flow*) transaksi penjualan bertahap: pemilihan entitas $\rightarrow$ penentuan kuantitas $\rightarrow$ agregasi aritmetika.
  - **Sistematik**: Mengajarkan perlunya struktur data dinamis di masa depan dengan memberikan pengalaman manual mengelola slot belanja statis.

### Pseudocode Algoritma Formal Versi 1c30:
```text
ALGORITMA Program_Kasir_1c30
{ Pengelolaan transaksi belanja multi-item statis (2 slot belanja), perhitungan subtotal dan akumulasi total tagihan tanpa looping }

DEKLARASI:
    KONSTANTA JUMLAH_BARANG = 3 : integer
    barangTeks   : array [0..JUMLAH_BARANG-1][0..4] of string
    barangAngka  : array [0..JUMLAH_BARANG-1][0..0] of integer

    // Variabel Transaksi Slot 1
    pilihanKode1 : string
    qty1         : integer
    nama1, merk1, satuan1 : string
    harga1       : integer
    subtotal1    : integer

    // Variabel Transaksi Slot 2
    pilihanKode2 : string
    qty2         : integer
    nama2, merk2, satuan2 : string
    harga2       : integer
    subtotal2    : integer

    totalTagihan : integer

DESKRIPSI:
    // 1. Inisialisasi Matriks Teks & Angka
    barangTeks[0] <- {"B001", "Beras Maknyuss", "Maknyuss", "Sembako", "Karung"}
    barangTeks[1] <- {"B002", "Gula Pasir", "Gulaku", "Sembako", "Bungkus"}
    barangTeks[2] <- {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako", "Kg"}

    barangAngka[0][0] <- 75000
    barangAngka[1][0] <- 18000
    barangAngka[2][0] <- 28000

    // 2. Tampilkan Katalog Etalase
    OUTPUT("=== DAFTAR PRODUK WARUNG MAKMUR JAYA ===")
    OUTPUT("1. [", barangTeks[0][0], "] ", barangTeks[0][1], " - Rp ", barangAngka[0][0], " / ", barangTeks[0][4])
    OUTPUT("2. [", barangTeks[1][0], "] ", barangTeks[1][1], " - Rp ", barangAngka[1][0], " / ", barangTeks[1][4])
    OUTPUT("3. [", barangTeks[2][0], "] ", barangTeks[2][1], " - Rp ", barangAngka[2][0], " / ", barangTeks[2][4])

    // 3. Pengisian Slot Belanja 1
    OUTPUT("Masukkan Kode Barang 1: ")
    INPUT(pilihanKode1)
    OUTPUT("Masukkan Jumlah Beli 1: ")
    INPUT(qty1)

    JIKA pilihanKode1 = barangTeks[0][0] MAKA
        nama1 <- barangTeks[0][1]; merk1 <- barangTeks[0][2]; satuan1 <- barangTeks[0][4]; harga1 <- barangAngka[0][0]
    LAIN JIKA pilihanKode1 = barangTeks[1][0] MAKA
        nama1 <- barangTeks[1][1]; merk1 <- barangTeks[1][2]; satuan1 <- barangTeks[1][4]; harga1 <- barangAngka[1][0]
    LAIN JIKA pilihanKode1 = barangTeks[2][0] MAKA
        nama1 <- barangTeks[2][1]; merk1 <- barangTeks[2][2]; satuan1 <- barangTeks[2][4]; harga1 <- barangAngka[2][0]
    LAIN
        nama1 <- "Barang Tidak Ditemukan"; harga1 <- 0
    AKHIR JIKA
    subtotal1 <- qty1 * harga1

    // 4. Pengisian Slot Belanja 2
    OUTPUT("Masukkan Kode Barang 2: ")
    INPUT(pilihanKode2)
    OUTPUT("Masukkan Jumlah Beli 2: ")
    INPUT(qty2)

    JIKA pilihanKode2 = barangTeks[0][0] MAKA
        nama2 <- barangTeks[0][1]; merk2 <- barangTeks[0][2]; satuan2 <- barangTeks[0][4]; harga2 <- barangAngka[0][0]
    LAIN JIKA pilihanKode2 = barangTeks[1][0] MAKA
        nama2 <- barangTeks[1][1]; merk2 <- barangTeks[1][2]; satuan2 <- barangTeks[1][4]; harga2 <- barangAngka[1][0]
    LAIN JIKA pilihanKode2 = barangTeks[2][0] MAKA
        nama2 <- barangTeks[2][1]; merk2 <- barangTeks[2][2]; satuan2 <- barangTeks[2][4]; harga2 <- barangAngka[2][0]
    LAIN
        nama2 <- "Barang Tidak Ditemukan"; harga2 <- 0
    AKHIR JIKA
    subtotal2 <- qty2 * harga2

    // 5. Perhitungan Grand Total
    totalTagihan <- subtotal1 + subtotal2

    // 6. Cetak Struk Belanja Terpadu
    OUTPUT("=== STRUK BELANJA WARUNG MAKMUR JAYA ===")
    OUTPUT("1. ", nama1, " x ", qty1, " = Rp ", subtotal1)
    OUTPUT("2. ", nama2, " x ", qty2, " = Rp ", subtotal2)
    OUTPUT("----------------------------------------")
    OUTPUT("TOTAL TAGIHAN : Rp ", totalTagihan)
    OUTPUT("========================================")
```

---

## 5. Daftar Inventaris Data (Master Katalog 20 Item Warung Makmur Jaya)

| No | Kode | Nama Barang | Merk | Kategori | Satuan* | Ukuran* | Harga (Rp) | Stok* |
| :---: | :---: | :--- | :--- | :--- | :--- | :--- | :---: | :---: |
| **1** | B001 | Beras Maknyuss | Maknyuss | Sembako | Karung | 5kg | 75000 | 10 |
| **2** | B002 | Gula Pasir | Gulaku | Sembako | Bungkus | 1kg | 18000 | 20 |
| **3** | B003 | Telur Ayam (Kiloan) | (Tanpa Merk) | Sembako | Kg | 1kg | 28000 | 15 |
| **4** | B004 | Telur Ayam (Eceran) | (Tanpa Merk) | Sembako | Butir | 1 Butir | 2000 | 200 |
| **5** | B005 | Minyak Goreng | Bimoli | Sembako | Pouch | 2L | 35000 | 12 |
| **6** | B006 | Mie Goreng | Indomie | Makanan | Bungkus | Standar | 3000 | 40 |
| **7** | B007 | Snack BBQ | Taro | Makanan | Pcs | 36g | 5000 | 25 |
| **8** | B008 | Biskuit Roma Kelapa | Roma | Makanan | Bungkus | 300g | 12000 | 15 |
| **9** | B009 | Teh Pucuk Harum | Teh Pucuk | Minuman | Botol | 350ml | 3500 | 30 |
| **10** | B010 | Kopi Kapal Api | Kapal Api | Minuman | Sachet | 25g | 1500 | 50 |
| **11** | B011 | Teh Celup Sosro | Sosro | Minuman | Kotak | 25 Bags | 6000 | 20 |
| **12** | B012 | Susu Kental Manis | Frisian Flag | Minuman | Kaleng | 370g | 11000 | 18 |
| **13** | B013 | Garam Dapur | Dolphin | Bumbu | Bungkus | 250g | 2500 | 40 |
| **14** | B014 | Kecap Manis Bango | Bango | Bumbu | Pouch | 520ml | 24000 | 10 |
| **15** | B015 | Tepung Terigu | Segitiga Biru | Bumbu | Bungkus | 1kg | 13000 | 15 |
| **16** | B016 | Sabun Mandi | Lifebuoy | Kebersihan | Pcs | 85g | 4000 | 20 |
| **17** | B017 | Sampo Clear | Clear | Kebersihan | Sachet | 10ml | 1000 | 60 |
| **18** | B018 | Pasta Gigi Pepsodent | Pepsodent | Kebersihan | Tube | 190g | 15000 | 15 |
| **19** | B019 | Sabun Cuci Piring | Sunlight | Kebersihan | Pouch | 400ml | 10000 | 25 |
| **20** | B020 | Tolak Angin | Sido Muncul | Obat | Sachet | 15ml | 4000 | 24 |

*\* Catatan: Kolom Satuan, Ukuran, dan Stok sengaja dihilangkan pada program contoh dosen dan wajib dilengkapi oleh mahasiswa sesuai aturan Missing Code Method.*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

> [!IMPORTANT]
> Seluruh panduan pengerjaan, rincian modifikasi, batasan teknis, dan instrumen penilaian tugas mahasiswa terpusat secara mutlak pada bab ini. Baca dan pahami setiap poin sebelum menyunting kode!

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada file program contoh `Program_Kasir_1c30` yang disediakan oleh dosen:
1. Program memuat **3 produk contoh** (`B001`–`B003`) dalam matriks `barangString` (`3 x 4`: `[Kode, Nama, Merk, Kategori]`) dan `barangInt` (`3 x 1`: `[Harga]`), serta mendemonstrasikan keranjang belanja statis berkapasitas **2 slot barang** (`Slot 1` dan `Slot 2`) menggunakan alokasi variabel sekuensial.
2. Menghitung subtotal untuk masing-masing slot (`qty * harga`) dan mengakumulasikan total belanja.
3. Atribut **Satuan**, **Ukuran**, dan **Stok** sengaja belum dimasukkan ke dalam matriks inventaris *(The Missing Code Method)*.
4. Pada struk kasir contoh dosen, tercantum nama resmi kasir bertugas: **`Kasir : Rakhmat Dedi G`**.
5. Program contoh dosen masih menggunakan identitas template/placeholder (`namaMahasiswa = "Budi Santoso"`, `npmMahasiswa = "22081010099"`, `kelasMahasiswa = "IF-26-PBO"`) yang wajib diganti oleh mahasiswa dengan identitas asli masing-masing.

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Matriks Inventaris**:
   - Perbesar matriks data inventaris untuk menampung minimal **7 produk** (atau seluruh 20 produk master inventaris).
2. **Lengkapi Atribut Satuan, Ukuran, dan Stok (*The Missing Code Method*)**:
   - Tambahkan kolom Satuan (`string`), Ukuran (`string`), dan Stok (`integer`) pada inventaris.
3. **Perluas Keranjang Menjadi Minimal 3 Slot Barang**:
   - Tambahkan **Slot Belanja 3** (dan Slot 4 jika diinstruksikan) pada transaksi.
   - Sediakan variabel pemilihan produk (`pilihanKode3`), kuantitas beli (`qty3`), dan subtotal (`subtotal3`).
4. **Hitung Subtotal dan Total Tagihan**:
   - Hitung `subtotal3 = qty3 * harga3`.
   - Hitung akumulasi `totalTagihan = subtotal1 + subtotal2 + subtotal3`.
5. **Cetak Struk Belanja Lengkap & Ganti Nama Kasir**:
   - Tampilkan rincian struk belanja yang memuat Nama Produk, Merk, Ukuran, Qty Beli, Satuan, Harga Satuan, dan Subtotal untuk seluruh slot belanja.
   - Ganti nama kasir pada struk menjadi **Nama Lengkap Anda Sendiri**.

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C30
   Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal
   ======================================================================
   [IDENTITAS MAHASISWA]
   Kelas : [Isi Kelas Anda, misal: TI-2A]
   NPM   : [Isi NPM Anda, misal: 2026001235]
   Nama  : [Isi Nama Lengkap Anda]
   ======================================================================
   ```
2. **Footer Terminal (Akhir Eksekusi):**
   ```text
   ======================================================================
   [VERIFIKASI TUGAS MAHASISWA]
   Program diselesaikan oleh : [Nama Lengkap Anda]
   NPM                       : [NPM Anda]
   Kelas                     : [Kelas Anda]
   ======================================================================
   ```

---

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
1. **Aturan Variabel Anti-Copas:**
   Beri akhiran `_NPM` Anda pada variabel-variabel slot baru yang Anda tambahkan (Contoh: `qty3_2026001235`, `subtotal3_2026001235`, `totalTagihan_2026001235`).
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1c30_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1c30_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1c30_2026001235.java`

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING: for/while*)**. Seluruh slot dikelola secara sekuensial statis.
2. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Matriks inventaris diperbesar menampung minimal 7 produk master? | [ ] Ya |
| 2 | Kolom Satuan, Ukuran, dan Stok berhasil ditambahkan ke matriks? | [ ] Ya |
| 3 | Keranjang belanja diperluas memproses minimal 3 slot belanja? | [ ] Ya |
| 4 | Nama kasir pada struk telah diganti menjadi nama mahasiswa sendiri? | [ ] Ya |
| 5 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 6 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 7 | Tidak menggunakan Looping maupun Class/Object? | [ ] Ya |
| 8 | File disimpan dengan format `Program_Kasir_1c30_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| **1** | **Quantity (Qty)** | Jumlah unit atau kuantitas barang yang dibeli dalam satu transaksi pada slot keranjang. |
| **2** | **Subtotal** | Nilai pembayaran untuk satu jenis barang tertentu yang diperoleh dari perkalian kuantitas dengan harga satuan (`qty * harga`). |
| **3** | **Grand Total (*Total Tagihan*)** | Jumlah akhir keseluruhan uang yang wajib dibayar pelanggan setelah seluruh subtotal antar-slot dijumlahkan. |
| **4** | **Static Slot Allocation** | Pengalokasian ruang penyimpanan keranjang dengan kapasitas tetap yang sudah ditentukan sejak awal kode ditulis (misalnya `Slot 1`, `Slot 2`, `Slot 3`). |
| **5** | **Cognitive Scaffolding** | Metode pembelajaran berjenjang di mana mahasiswa diberikan pengalaman mengelola proses manual terlebih dahulu sebelum diberikan alat otomatisasi (*looping*/PBO). |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebagai calon *Software Engineer* yang andal, Anda wajib melakukan pengujian mandiri (*self-testing*) menggunakan metodologi *Blackbox Testing* sebelum mengumpulkan tugas kepada dosen. Jalankan seluruh skenario pengujian berikut pada terminal Anda:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Simulasi | Hasil yang Diharapkan | Indikator Keberhasilan |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | **Positive Test** | Transaksi keranjang statis 3 slot (*Happy Path*) | `Slot 1`: `B001`, `qty1 = 2` (Rp 150.000)<br>`Slot 2`: `B006`, `qty2 = 5` (Rp 17.500)<br>`Slot 3`: `B002`, `qty3 = 1` (Rp 18.000) | Ketiga slot tercetak lengkap dengan Nama, Satuan, Qty, Harga, dan Subtotal masing-masing; `totalTagihan = Rp 185500`. | **PASS** jika seluruh subtotal tiap slot dan grand total terhitung akurat secara matematis. |
| **TC-02** | **Negative Test** | Penanganan kode SKU tidak terdaftar pada salah satu slot | Isi salah satu slot dengan kode salah, misal `pilihanKode3 = "B999"`, `qty3 = 2`. | Cabang `else` aktif: nama barang diisi `"Barang Tidak Ditemukan"`, harga `0`, dan `subtotal3 = 0` tanpa merusak perhitungan slot 1 & 2. | **PASS** jika program tidak *crash* dan slot yang salah tidak menambah nilai tagihan. |
| **TC-03** | **Boundary Test** | Batas kuantitas nol (`qty = 0`) pada slot belanja | Isi salah satu slot dengan kode valid (misal `"B003"`), namun `qty = 0`. | `subtotal` slot tersebut bernilai `Rp 0` dan total tagihan hanya menjumlahkan slot lain yang `qty > 0`. | **PASS** jika perkalian `0 * harga` menghasilkan `0` dengan aman. |
| **TC-04** | **Logic Isolation Test** | Pencegahan *Cross-Slot Bug* antar slot belanja | Ubah barang dan kuantitas pada Slot 3 saja, lalu periksa hasil Slot 1, Slot 2, dan Slot 3. | Variabel `nama1/harga1/subtotal1`, `nama2/harga2/subtotal2`, dan `nama3/harga3/subtotal3` tidak saling tertukar atau menimpa. | **PASS** jika setiap slot memproses dan mencetak data itemnya sendiri secara independen. |
| **TC-05** | **Integrity Test** | Watermarking biodata, nama kasir, & variabel `_NPM` | Jalankan program hingga selesai dan periksa kode sumber. | Header & Footer mencetak Kelas, NPM, dan Nama Lengkap mahasiswa; baris `Kasir Bertugas` memuat nama mahasiswa; variabel baru berakhiran `_NPM`. | **PASS** jika identitas asli mahasiswa tampil lengkap dan tidak ada lagi nama kasir dosen. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C30
Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal
======================================================================
[IDENTITAS MAHASISWA]
Kelas : TI-2A
NPM   : 2026001235
Nama  : ACHMAD MAULANA
======================================================================

DAFTAR PRODUK PILIHAN DI ETALASE:
1. [B001] Beras Maknyuss (Maknyuss) - Rp 75000 / Karung
2. [B002] Gula Pasir (Gulaku) - Rp 18000 / Bungkus
3. [B003] Telur Ayam (Kiloan) ((Tanpa Merk)) - Rp 28000 / Kg
4. [B004] Telur Ayam (Eceran) ((Tanpa Merk)) - Rp 2000 / Butir
5. [B005] Minyak Goreng (Bimoli) - Rp 35000 / Pouch
6. [B006] Mie Goreng (Indomie) - Rp 3500 / Bungkus
7. [B007] Mie Kuah (Indomie) - Rp 3500 / Bungkus
======================================================================

TRANSAKSI BELANJA KONSUMEN:
- Slot 1 : Memilih [B001] Beras Maknyuss | Qty: 2 Karung  | Subtotal: Rp 150000
- Slot 2 : Memilih [B006] Mie Goreng     | Qty: 5 Bungkus | Subtotal: Rp 17500
- Slot 3 : Memilih [B002] Gula Pasir     | Qty: 1 Bungkus | Subtotal: Rp 18000
----------------------------------------------------------------------
TOTAL TAGIHAN BELANJA : Rp 185500
======================================================================
Kasir Bertugas : ACHMAD MAULANA
Terima kasih telah berbelanja di Warung Makmur Jaya!
======================================================================
[VERIFIKASI TUGAS MAHASISWA]
Program diselesaikan oleh : ACHMAD MAULANA
NPM                       : 2026001235
Kelas                     : TI-2A
======================================================================
```

---

## 10. Format Pengumpulan Tugas
1. Simpan file pekerjaan Anda dengan format penamaan resmi:  
   `Program_Kasir_1c30_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1c30_2026001235.cpp` atau `Program_Kasir_1c30_2026001235.java`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp` atau `.java`), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
