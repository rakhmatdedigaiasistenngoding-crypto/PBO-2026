# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c11 (Percabangan Kaku / Strict Case-Sensitive Berbasis Kode SKU)
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO - Modul Percabangan Tingkat 1

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Pada Versi 1b1, sistem inventaris Warung "Makmur Jaya" telah sukses dirapikan ke dalam bentuk Array 2-Dimensi (Matriks Homogen). Namun, ketika sistem mulai diuji coba untuk melayani pembeli di meja kasir, Pak Budi menyampaikan kendala praktis:
> *"Mas/Mbak, kalau pembeli mau beli barang, kasir jangan disuruh membaca dan mencari nama barang yang panjang satu-satu di layar. Kadang pembeli bilangnya cuma 'Beras', padahal di warung ada banyak merk. Kalau kasir salah pilih nama atau salah ketik hurufnya, transaksi jadi kacau! Bagaimana kalau setiap produk kita beri kode pendek (SKU) saja, lalu komputer yang otomatis mencari data barangnya berdasarkan kode itu?"*

Sebagai calon Software Engineer, Anda merancang solusi:
1. **Pemberian Kode Barang Unik (SKU 4 Digit)**: Setiap produk diberi kode pengenal unik 4 karakter (misal: `B001`, `B002`, `B003`).
2. **Logika Percabangan Kaku (*Strict Branching*)**: Menggunakan struktur `if - else if - else` untuk mencocokkan kode barang yang dimasukkan dengan data di matriks inventaris.

Namun di versi awal ini (**Versi 1c11**), percabangan dibuat sangat kaku (*Strict Equality*). Komputer akan mencocokkan kode string apa adanya secara mentah (*raw string matching*). Kasir yang mengetik huruf kecil `b001` akan mengalami penolakan karena komputer membaca karakter berdasarkan kode ASCII biner secara presisi!

---

## 2. Refleksi Struktur Data: Mengapa Memakai Array 2D (Versi 1b1)?
Di Versi 1c11 ini, inventaris barang wajib mengadopsi fondasi Array 2-Dimensi dari Versi 1b1:
1. **Keunggulan vs Variabel Lepas (Versi 1a)**:  
   Pada Versi 1a, data disimpan dalam variabel independen (`nama1`, `nama2`, `harga1`). Variabel lepas tidak memiliki nomor indeks, sehingga komputer tidak bisa melakukan pencarian terstruktur di memori.
2. **Keunggulan vs Array 1D Paralel (Versi 1b)**:  
   Pada Versi 1b, deklarasi array tercecer terpisah-pisah (`nama[]`, `merk[]`, `harga[]`). Pada Versi 1b1, seluruh data dikelompokkan ke dalam 2 matriks terpusat:
   - `barangString[baris][kolom]`: Menyimpan semua teks (`Kode`, `Nama`, `Merk`, `Kategori`; serta `Satuan` & `Ukuran` pada versi lengkap mahasiswa).
   - `barangInt[baris][kolom]`: Menyimpan semua angka (`Harga`; serta `Stok` pada versi lengkap mahasiswa).  
   Ini menciptakan tata kelola memori yang teratur menyerupai tabel relasional database.

---

## 3. Roadmap Pengembangan Program Kasir
* **Versi 1a**: Variabel Dasar Tunggal Sekuensial. *(Selesai)*
* **Versi 1b**: Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11**: **Percabangan Kaku (*Strict Case-Sensitive*) Kode SKU (`if - else if - else`).** *(Fokus Dokumen Ini)*
* **Versi 1c12**: Normalisasi Huruf (*Case-Insensitive Normalization* via fungsi `upper`).
* **Versi 1c13**: Validasi Format Panjang Karakter (*Pre-Condition Validation* tepat 4 digit).
* **Versi 1c2**: Pemilihan Cepat via Nomor Urut ID Angka (`switch - case - break - default`).
* **Versi 1c3**: Keranjang Belanja Multi-Item Statis & Subtotal.
* **Versi 1c4**: Metode Pembayaran (`switch`), Biaya Admin, & Diskon Produk.
* **Versi 1d**: Perulangan (*Looping*) untuk Cetak Nota Otomatis.
* **Versi 2a**: Modularisasi Fungsi & Prosedur.
* **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni.
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c11

```mermaid
flowchart TD
    Start([Mulai Program Kasir 1c11]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>barangTeks[3][4]: String<br/>barangAngka[3][1]: Int<br/>kodeInput: String<br/>namaDipilih: String<br/>hargaDipilih: Int"}}
    PrepData --> PrintHeader[/"Cetak Header & Biodata Mahasiswa"/]
    
    PrintHeader --> ShowKatalog[/"Tampilkan Katalog 3 Produk Manual"/]
    ShowKatalog --> InputKode[/"Input Kode SKU Barang (kodeInput)"/]
    
    InputKode --> CheckB001{"kodeInput == 'B001'?"}
    CheckB001 -- Ya --> SetBarang1["Ambil Data Baris 0: Beras Ramos<br/>hargaDipilih = 75000"] --> PrintStruk[/"Cetak Detail Barang Terpilih<br/>& Footer Biodata Mahasiswa"/]
    CheckB001 -- Tidak --> CheckB002{"kodeInput == 'B002'?"}
    
    CheckB002 -- Ya --> SetBarang2["Ambil Data Baris 1: Gula Pasir<br/>hargaDipilih = 18000"] --> PrintStruk
    CheckB002 -- Tidak --> CheckB003{"kodeInput == 'B003'?"}
    
    CheckB003 -- Ya --> SetBarang3["Ambil Data Baris 2: Telur Ayam<br/>hargaDipilih = 28000"] --> PrintStruk
    CheckB003 -- Tidak --> ElseBlock[/"Peringatan: Barang TIDAK Ditemukan!<br/>(Case-sensitive: huruf kecil 'b001' ditolak)"/]
    
    ElseBlock --> End([Selesai])
    PrintStruk --> End
```

* **Fitur yang Dikerjakan**:
  - Menyematkan kode SKU 4 karakter pada kolom ke-0 matriks teks `barangString[baris][0]`.
  - Logika percabangan `if - else if - else` untuk membandingkan kode masukan secara langsung.
  - Membuktikan sifat *case-sensitive* komputer: jika kasir menginput `"b002"` (huruf kecil), komputer menolaknya dan masuk ke blok `else`.
* **Fitur yang Belum Dikerjakan**:
  - Belum ada fungsi pengubah huruf besar otomatis (baru hadir di 1c12).
  - Belum ada validasi panjang digit (baru hadir di 1c13).
  - Belum ada perulangan keranjang (baru hadir di 1d).
* **Tujuan Edukasi**:
  - **Analitik**: Mahasiswa memahami bahwa string di dalam memori komputer tersusun dari deretan byte ASCII. Karakter `'B'` (desimal 66) secara logika TIDAK SAMA dengan `'b'` (desimal 98).
  - **Sistematik**: Membiasakan mahasiswa menggunakan blok penanganan terakhir (`else`) sebagai jaring pengaman saat kondisi pencarian tidak terpenuhi.

### Pseudocode Algoritma Formal Versi 1c11:
```text
ALGORITMA Program_Kasir_1c11
{ Pencarian dan pemilihan produk berbasis kode SKU dengan percabangan kaku (strict case-sensitive) tanpa looping }

DEKLARASI:
    KONSTANTA JUMLAH_BARANG = 3 : integer
    barangTeks  : array [0..JUMLAH_BARANG-1][0..3] of string
    barangAngka : array [0..JUMLAH_BARANG-1][0..0] of integer
    kodeInput   : string

DESKRIPSI:
    // 1. Inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori] (Satuan & Ukuran di-omit sebagai Missing Code)
    barangTeks[0] <- {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"}
    barangTeks[1] <- {"B002", "Gula Pasir", "Gulaku", "Sembako"}
    barangTeks[2] <- {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}

    // 2. Inisialisasi Matriks Angka [Harga] (Stok di-omit sebagai Missing Code)
    barangAngka[0][0] <- 75000
    barangAngka[1][0] <- 18000
    barangAngka[2][0] <- 28000

    // 3. Tampilkan Katalog Produk
    OUTPUT("=== DATA BARANG WARUNG MAKMUR JAYA ===")
    OUTPUT("1. [", barangTeks[0][0], "] ", barangTeks[0][1], " - Rp ", barangAngka[0][0])
    OUTPUT("2. [", barangTeks[1][0], "] ", barangTeks[1][1], " - Rp ", barangAngka[1][0])
    OUTPUT("3. [", barangTeks[2][0], "] ", barangTeks[2][1], " - Rp ", barangAngka[2][0])
    OUTPUT("=======================================")

    // 4. Input Kode SKU oleh Kasir
    OUTPUT("Masukkan Kode Barang: ")
    INPUT(kodeInput)

    // 5. Percabangan Kaku (Strict Equality)
    JIKA kodeInput = barangTeks[0][0] MAKA
        OUTPUT("STATUS: Barang Ditemukan!")
        OUTPUT("- Kode     : ", barangTeks[0][0])
        OUTPUT("- Nama     : ", barangTeks[0][1], " (", barangTeks[0][2], ")")
        OUTPUT("- Kategori : ", barangTeks[0][3])
        OUTPUT("- Harga    : Rp ", barangAngka[0][0])
    LAIN JIKA kodeInput = barangTeks[1][0] MAKA
        OUTPUT("STATUS: Barang Ditemukan!")
        OUTPUT("- Kode     : ", barangTeks[1][0])
        OUTPUT("- Nama     : ", barangTeks[1][1], " (", barangTeks[1][2], ")")
        OUTPUT("- Kategori : ", barangTeks[1][3])
        OUTPUT("- Harga    : Rp ", barangAngka[1][0])
    LAIN JIKA kodeInput = barangTeks[2][0] MAKA
        OUTPUT("STATUS: Barang Ditemukan!")
        OUTPUT("- Kode     : ", barangTeks[2][0])
        OUTPUT("- Nama     : ", barangTeks[2][1], " (", barangTeks[2][2], ")")
        OUTPUT("- Kategori : ", barangTeks[2][3])
        OUTPUT("- Harga    : Rp ", barangAngka[2][0])
    LAIN
        OUTPUT("STATUS: [GAGAL] Barang TIDAK Ditemukan!")
        OUTPUT("ALASAN: Kode '", kodeInput, "' tidak cocok karena perbedaan huruf besar/kecil (Case-Sensitive)!")
    AKHIR JIKA
```

---

## 5. Daftar Inventaris Data (Master Katalog 20 Item Warung Makmur Jaya)

Berikut adalah daftar inventaris master 20 item Warung Makmur Jaya dengan kode SKU 4 karakter standar (`B001` s/d `B020`):

### Struktur Matriks Teks (`barangString[20][6]` pada versi lengkap mahasiswa; `3 x 4` pada baseline dosen):
- Kolom 0: Kode Barang (SKU 4 Karakter)
- Kolom 1: Nama Barang
- Kolom 2: Merk
- Kolom 3: Kategori
- *(Kolom 4: Satuan — tugas mahasiswa)*
- *(Kolom 5: Ukuran — tugas mahasiswa)*

### Struktur Matriks Angka (`barangInt[20][2]`):
- Kolom 0: Harga Barang
- *(Kolom 1: Stok — untuk tugas mahasiswa)*

| Baris | Kode (Kol 0) | Nama (Kol 1) | Merk (Kol 2) | Kategori (Kol 3) | Satuan (Kol 4) | Ukuran (Kol 5)* | Harga (Kol 0) | Stok (Kol 1)* |
| :---: | :---: | :--- | :--- | :--- | :--- | :--- | :---: | :---: |
| **0** | **B001** | Beras Maknyuss | Maknyuss | Sembako | Karung | 5kg | 75000 | 10 |
| **1** | **B002** | Gula Pasir | Gulaku | Sembako | Bungkus | 1kg | 18000 | 20 |
| **2** | **B003** | Telur Ayam (Kiloan) | (Tanpa Merk) | Sembako | Kg | 1kg | 28000 | 15 |
| **3** | **B004** | Telur Ayam (Eceran) | (Tanpa Merk) | Sembako | Butir | 1 Butir | 2000 | 200 |
| **4** | **B005** | Minyak Goreng | Bimoli | Sembako | Pouch | 2L | 35000 | 12 |
| **5** | **B006** | Mie Goreng | Indomie | Makanan | Bungkus | Standar | 3000 | 40 |
| **6** | **B007** | Snack BBQ | Taro | Makanan | Pcs | 36g | 5000 | 25 |
| **7** | **B008** | Biskuit Roma Kelapa | Roma | Makanan | Bungkus | 300g | 12000 | 15 |
| **8** | **B009** | Teh Pucuk Harum | Teh Pucuk | Minuman | Botol | 350ml | 3500 | 30 |
| **9** | **B010** | Kopi Kapal Api | Kapal Api | Minuman | Sachet | 25g | 1500 | 50 |
| **10** | **B011** | Teh Celup Sosro | Sosro | Minuman | Kotak | 25 Bags | 6000 | 20 |
| **11** | **B012** | Susu Kental Manis | Frisian Flag | Minuman | Kaleng | 370g | 11000 | 18 |
| **12** | **B013** | Garam Dapur | Dolphin | Bumbu | Bungkus | 250g | 2500 | 40 |
| **13** | **B014** | Kecap Manis Bango | Bango | Bumbu | Pouch | 520ml | 24000 | 10 |
| **14** | **B015** | Tepung Terigu | Segitiga Biru | Bumbu | Bungkus | 1kg | 13000 | 15 |
| **15** | **B016** | Sabun Mandi | Lifebuoy | Kebersihan | Pcs | 85g | 4000 | 20 |
| **16** | **B017** | Sampo Clear | Clear | Kebersihan | Sachet | 10ml | 1000 | 60 |
| **17** | **B018** | Pasta Gigi Pepsodent | Pepsodent | Kebersihan | Tube | 190g | 15000 | 15 |
| **18** | **B019** | Sabun Cuci Piring | Sunlight | Kebersihan | Pouch | 400ml | 10000 | 25 |
| **19** | **B020** | Tolak Angin | Sido Muncul | Obat | Sachet | 15ml | 4000 | 24 |

*\* Catatan: Kolom Satuan, Ukuran, dan Stok sengaja dihilangkan di contoh program dosen dan wajib dilengkapi oleh mahasiswa sesuai aturan Missing Code Method.*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

> [!IMPORTANT]
> Seluruh panduan pengerjaan, rincian modifikasi, batasan teknis, dan instrumen penilaian tugas mahasiswa terpusat secara mutlak pada bab ini. Baca dan pahami setiap poin sebelum menyunting kode!

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada file program contoh `Program_Kasir_1c11` yang disediakan oleh dosen:
1. Program mendemonstrasikan matriks inventaris untuk **3 barang pertama** (`B001`, `B002`, `B003`).
2. Percabangan kaku (`if - else if - else`) hanya mencakup 3 kode barang tersebut.
3. Atribut **Satuan**, **Ukuran**, dan **Stok** sengaja belum dimasukkan ke dalam matriks *(The Missing Code Method)* — matriks teks baseline dosen berukuran `3 x 4` (`Kode`, `Nama`, `Merk`, `Kategori`) dan matriks angka `3 x 1` (`Harga`).
4. **Program contoh dosen menggunakan template identitas netral** (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) pada Header dan Footer terminal agar mahasiswa dapat langsung menggantinya dengan biodata asli.

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Matriks Menampung Data Tambahan**:
   - Perbesar matriks teks dan matriks angka untuk menampung minimal **7 produk** (atau seluruh 20 produk master Warung Makmur Jaya).
2. **Lengkapi Atribut Satuan, Ukuran, dan Stok (*The Missing Code Method*)**:
   - Tambahkan data **Satuan** dan **Ukuran** pada matriks teks serta **Stok** pada matriks angka, lalu tampilkan pada rincian produk.
3. **Perluas Rantai Percabangan Kaku (*Strict Branching*)**:
   - Tambahkan blok `else if` untuk mencocokkan setiap kode baru yang ditambahkan (misal `B004` s/d `B007`).
   - Jangan gunakan fungsi pengubah huruf besar terlebih dahulu. Biarkan pencocokan bersifat kaku.
4. **Demonstrasikan Dua Skenario Pengujian di Terminal**:
   - **Skenario 1 (Gagal)**: Jalankan simulasi dengan kode huruf kecil (misal `"b002"`). Tunjukkan bahwa program berhasil menangkap kegagalan dan masuk ke blok `else` dengan pesan edukatif.
   - **Skenario 2 (Berhasil)**: Jalankan simulasi dengan kode huruf kapital yang tepat (misal `"B002"`). Tunjukkan bahwa program sukses menemukan barang dan mencetak rinciannya beserta Stok & Ukuran.

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C11
   Modul Praktikum: Percabangan Kaku Berbasis Kode SKU (Strict Case-Sensitive)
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
   Beri akhiran `_NPM` Anda pada variabel input/pilihan (Contoh: `inputUji_2026001235`, `pilihan_2026001235`).
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1c11_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1c11_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1c11_2026001235.java`

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGUNAKAN FUNGSI MANIPULASI STRING (SEPERTI UPPERCASE/LOWERCASE)** pada versi ini.
2. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING: for/while*)**.
3. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Matriks diperbesar menampung minimal 7 produk master? | [ ] Ya |
| 2 | Kolom Satuan, Ukuran, dan Stok berhasil ditambahkan ke matriks? | [ ] Ya |
| 3 | Percabangan diperluas mencakup kode barang tambahan? | [ ] Ya |
| 4 | Mendemonstrasikan 2 skenario (Gagal huruf kecil & Berhasil huruf kapital)? | [ ] Ya |
| 5 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 6 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 7 | File disimpan dengan format `Program_Kasir_1c11_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
| :---: | :--- | :--- |
| 1 | **SKU (*Stock Keeping Unit*)** | Kode alfanumerik unik untuk membedakan tiap varian barang di inventaris. |
| 2 | **Case-Sensitive** | Sifat program komputer yang membedakan makna huruf besar (kapital) dan huruf kecil berdasarkan nilai kode biner ASCII (`'B'` = 66, `'b'` = 98). |
| 3 | **Strict Equality** | Operator perbandingan yang memeriksa kesamaan karakter secara presisi apa adanya (`==` pada C++/C#/Python/Dart/Kotlin, `===` pada JS/TS/PHP, `.equals()` pada Java). |
| 4 | **Branching (*Percabangan*)** | Struktur kendali logika (`if - else if - else`) yang memungkinkan komputer memilih jalur instruksi berbeda berdasarkan terpenuhinya suatu kondisi. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebelum mengumpulkan tugas, mahasiswa **wajib** menjalankan skenario pengujian kotak hitam (*Blackbox Testing*) berikut untuk memastikan program bebas dari kesalahan logika:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Simulasi | Hasil yang Diharapkan | Indikator Keberhasilan |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | *Positive Test* | Pencarian SKU huruf kapital valid | `"B002"` | Barang ditemukan (`Gula Pasir`), rincian kode, nama, kategori, harga/satuan, ukuran, dan stok tercetak. | Status `Barang Ditemukan!` muncul dan seluruh atribut tampil akurat. |
| **TC-02** | *Negative Test* | Penolakan huruf kecil (*Strict Case-Sensitive*) | `"b002"` | Pencocokan gagal, program masuk ke blok `else` dan menolak huruf kecil. | Muncul pesan `[GAGAL] Barang TIDAK Ditemukan!` dengan alasan *case-sensitive*. |
| **TC-03** | *Negative Test* | Penolakan kode SKU tidak terdaftar | `"B099"` | Pencocokan gagal karena kode tidak ada di matriks inventaris. | Program masuk ke blok `else` tanpa error/crash. |
| **TC-04** | *Boundary Test* | Batas indeks pertama & terakhir matriks mahasiswa | `"B001"` dan `"B007"` (atau `"B020"`) | Kedua produk di batas awal dan batas akhir matriks berhasil ditemukan dan dicetak. | Tidak ada indeks terlewat (*off-by-one*) pada cabang `if`/`else if`. |
| **TC-05** | *Integrity / Watermarking Test* | Identitas mahasiswa & kelengkapan *Missing Code* | Eksekusi penuh | Header & Footer menampilkan Kelas, NPM, dan Nama mahasiswa; Satuan, Ukuran, dan Stok tampil pada rincian produk. | Biodata identik di Header & Footer serta variabel input memakai akhiran `_NPM`. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C11
Modul Praktikum: Percabangan Kaku Berbasis Kode SKU (Strict Case-Sensitive)
======================================================================
[IDENTITAS MAHASISWA]
Kelas : TI-2A
NPM   : 2026001235
Nama  : ACHMAD MAULANA
======================================================================

=== [BAHASA] DATA BARANG WARUNG MAKMUR JAYA ===
1. [B001] Beras Maknyuss (Maknyuss) - Rp 75000 / Karung
2. [B002] Gula Pasir (Gulaku) - Rp 18000 / Bungkus
3. [B003] Telur Ayam (Kiloan) ((Tanpa Merk)) - Rp 28000 / Kg
4. [B004] Telur Ayam (Eceran) ((Tanpa Merk)) - Rp 2000 / Butir
5. [B005] Minyak Goreng (Bimoli) - Rp 35000 / Pouch
6. [B006] Mie Goreng (Indomie) - Rp 3500 / Bungkus
7. [B007] Mie Kuah (Indomie) - Rp 3500 / Bungkus
======================================================================

[SIMULASI 1: Kasir Menginput Huruf Kecil]
KODE INPUT : b002
STATUS: [GAGAL] Barang TIDAK Ditemukan!
ALASAN: Kode 'b002' tidak cocok karena komputer membedakan huruf besar & kecil (Case-Sensitive)!

[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]
KODE INPUT : B002
STATUS: Barang Ditemukan!
RINCIAN PRODUK:
- Kode     : B002
- Nama     : Gula Pasir (Gulaku)
- Kategori : Sembako
- Harga    : Rp 18000 / Bungkus
- Ukuran   : 1 kg
- Stok     : 20 Bungkus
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
   `Program_Kasir_1c11_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1c11_2026001235.cpp`, `Program_Kasir_1c11_2026001235.java`, atau `Program_Kasir_1c11_2026001235.py`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp`, `.java`, `.py`, dll.), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
