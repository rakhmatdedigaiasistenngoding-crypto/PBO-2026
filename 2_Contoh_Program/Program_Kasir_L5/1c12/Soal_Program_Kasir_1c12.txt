# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c12 (Normalisasi Huruf / Case-Insensitive Normalization via Fungsi Upper)
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO - Modul Percabangan Tingkat 2

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Setelah Versi 1c11 diuji coba di Warung "Makmur Jaya", sistem kasir ternyata menimbulkan keluhan baru dari kasir penjaga warung:
> *"Mas/Mbak, kasir saya sering lupa mengaktifkan tombol Caps Lock di keyboard! Pas lagi antre ramai, kasir mengetik kode dengan cepat pakai huruf kecil 'b002'. Tiba-tiba di layar muncul 'Barang Tidak Ditemukan'! Kasir panik mengira barangnya habis, padahal stok gula pasir masih menumpuk di rak. Masa gara-gara huruf kecil saja transaksi jadi batal? Bisa nggak aplikasinya dibuat lebih ramah pengguna (user-friendly), jadi kasir mau ngetik huruf kecil, besar, atau campuran, komputer tetap otomatis mengenalinya?"*

Sebagai Software Engineer, Anda memahami prinsip penting industri:
**"Perangkat lunak yang baik harus mempermudah manusia, bukan mempersulit atau menuntut manusia berperilaku kaku layaknya mesin."**

Solusinya adalah menerapkan **Normalisasi Teks (*String Case Normalization*)**:
Sebelum kode dicocokkan ke rantai percabangan `if - else if - else`, program secara otomatis mengubah seluruh huruf pada kode masukan kasir menjadi **Huruf Kapital (Uppercase)**. Dengan demikian, input `"b002"`, `"B002"`, maupun `"b002"` akan diseragamkan menjadi `"B002"` dan pencarian barang selalu berhasil!

---

## 2. Refleksi Struktur Data: Fondasi Matriks 2D (Versi 1b1)
Program tetap mengandalkan arsitektur Array 2-Dimensi:
* `barangString[baris][kolom]`: Menyimpan data tekstual (`Kode`, `Nama`, `Merk`, `Kategori`; serta `Satuan` & `Ukuran` pada versi lengkap mahasiswa).
* `barangInt[baris][kolom]`: Menyimpan data numerik (`Harga`; serta `Stok` pada versi lengkap mahasiswa).
Struktur matriks ini memungkinkan program mengambil seluruh atribut barang terpilih hanya berdasarkan koordinat barisnya begitu kode SKU berhasil dicocokkan.

---

## 3. Roadmap Pengembangan Program Kasir
* **Versi 1a**: Variabel Dasar Tunggal Sekuensial. *(Selesai)*
* **Versi 1b**: Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11**: Percabangan Kaku (*Strict Case-Sensitive*) Kode SKU. *(Selesai)*
* **Versi 1c12**: **Normalisasi Huruf (*Case-Insensitive Normalization*) via Fungsi Upper.** *(Fokus Dokumen Ini)*
* **Versi 1c13**: Validasi Format Panjang Karakter (*Pre-Condition Validation* tepat 4 digit).
* **Versi 1c2**: Pemilihan Cepat via Nomor Urut ID Angka (`switch - case - break - default`).
* **Versi 1c3**: Keranjang Belanja Multi-Item Statis & Subtotal.
* **Versi 1c4**: Metode Pembayaran (`switch`), Biaya Admin, & Diskon Produk.
* **Versi 1d**: Perulangan (*Looping*) untuk Cetak Nota Otomatis.
* **Versi 2a**: Modularisasi Fungsi & Prosedur.
* **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni.
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c12

```mermaid
flowchart TD
    Start([Mulai Program Kasir 1c12]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>barangTeks[3][4]: String<br/>barangAngka[3][1]: Int<br/>inputKasir, kodeNormal: String<br/>namaDipilih: String<br/>hargaDipilih: Int"}}
    PrepData --> PrintHeader[/"Cetak Header & Biodata Mahasiswa"/]
    
    PrintHeader --> ShowKatalog[/"Tampilkan Katalog 3 Produk Manual"/]
    ShowKatalog --> InputKode[/"Input Kode SKU Barang (inputKasir)"/]
    
    InputKode --> Normalize["Normalisasi Huruf Besar:<br/>kodeNormal = toUpperCase(inputKasir)"]
    Normalize --> CheckB001{"kodeNormal == 'B001'?"}
    
    CheckB001 -- Ya --> SetBarang1["Ambil Data Baris 0: Beras Ramos<br/>hargaDipilih = 75000"] --> PrintStruk[/"Cetak Detail Barang Terpilih<br/>& Footer Biodata Mahasiswa"/]
    CheckB001 -- Tidak --> CheckB002{"kodeNormal == 'B002'?"}
    
    CheckB002 -- Ya --> SetBarang2["Ambil Data Baris 1: Gula Pasir<br/>hargaDipilih = 18000"] --> PrintStruk
    CheckB002 -- Tidak --> CheckB003{"kodeNormal == 'B003'?"}
    
    CheckB003 -- Ya --> SetBarang3["Ambil Data Baris 2: Telur Ayam<br/>hargaDipilih = 28000"] --> PrintStruk
    CheckB003 -- Tidak --> ElseBlock[/"Peringatan: Barang Tidak Ditemukan!"/]
    
    ElseBlock --> End([Selesai])
    PrintStruk --> End
```

* **Fitur yang Dikerjakan**:
  - Mengintegrasikan fungsi manipulasi string bawaan bahasa masing-masing:
    - **C++:** `std::transform` dan `::toupper` dari `<algorithm>` dan `<cctype>`.
    - **Java:** `inputKasir.toUpperCase()`.
    - **Python:** `input_kasir.upper()`.
    - **JavaScript & TypeScript:** `inputKasir.toUpperCase()`.
    - **PHP:** `strtoupper($inputKasir)`.
    - **C#:** `inputKasir.ToUpper()`.
    - **Kotlin:** `inputKasir.uppercase()`.
    - **Dart:** `inputKasir.toUpperCase()`.
  - Menguji pencocokan percabangan menggunakan variabel hasil normalisasi.
* **Fitur yang Belum Dikerjakan**:
  - Belum ada validasi panjang format digit (baru hadir di 1c13).
  - Belum ada perulangan keranjang (baru hadir di 1d).
* **Tujuan Edukasi**:
  - **Analitik**: Mahasiswa memahami konsep *String Transformation* dan sifat *Immutability* (pada bahasa tertentu seperti Java/Python, fungsi upper tidak mengubah variabel asli melainkan menghasilkan string baru).
  - **Sistematik**: Mengajarkan kebiasaan menata alur data: data mentah $\rightarrow$ disaring/dinormalisasi $\rightarrow$ dievaluasi dalam logika bisnis.

### Pseudocode Algoritma Formal Versi 1c12:
```text
ALGORITMA Program_Kasir_1c12
{ Pencarian produk dengan normalisasi huruf otomatis (case-insensitive normalization via fungsi uppercase) tanpa looping }

DEKLARASI:
    KONSTANTA JUMLAH_BARANG = 3 : integer
    barangTeks  : array [0..JUMLAH_BARANG-1][0..3] of string
    barangAngka : array [0..JUMLAH_BARANG-1][0..0] of integer
    inputKasir  : string
    kodeNormal  : string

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
    INPUT(inputKasir)

    // 5. Tahap Normalisasi String (Konversi ke Huruf Kapital)
    kodeNormal <- TO_UPPERCASE(inputKasir)
    OUTPUT("Hasil Normalisasi: ", kodeNormal)

    // 6. Percabangan dengan Kode yang Telah Dinormalisasi
    JIKA kodeNormal = barangTeks[0][0] MAKA
        OUTPUT("STATUS: Barang Ditemukan!")
        OUTPUT("- Kode     : ", barangTeks[0][0])
        OUTPUT("- Nama     : ", barangTeks[0][1], " (", barangTeks[0][2], ")")
        OUTPUT("- Kategori : ", barangTeks[0][3])
        OUTPUT("- Harga    : Rp ", barangAngka[0][0])
    LAIN JIKA kodeNormal = barangTeks[1][0] MAKA
        OUTPUT("STATUS: Barang Ditemukan!")
        OUTPUT("- Kode     : ", barangTeks[1][0])
        OUTPUT("- Nama     : ", barangTeks[1][1], " (", barangTeks[1][2], ")")
        OUTPUT("- Kategori : ", barangTeks[1][3])
        OUTPUT("- Harga    : Rp ", barangAngka[1][0])
    LAIN JIKA kodeNormal = barangTeks[2][0] MAKA
        OUTPUT("STATUS: Barang Ditemukan!")
        OUTPUT("- Kode     : ", barangTeks[2][0])
        OUTPUT("- Nama     : ", barangTeks[2][1], " (", barangTeks[2][2], ")")
        OUTPUT("- Kategori : ", barangTeks[2][3])
        OUTPUT("- Harga    : Rp ", barangAngka[2][0])
    LAIN
        OUTPUT("STATUS: [GAGAL] Barang TIDAK Ditemukan!")
        OUTPUT("Pesan : Kode '", kodeNormal, "' tidak terdaftar di sistem warung!")
    AKHIR JIKA
```

---

## 5. Daftar Inventaris Data (Master Katalog 20 Item Warung Makmur Jaya)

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
Pada file program contoh `Program_Kasir_1c12` yang disediakan oleh dosen:
1. Program mendemonstrasikan matriks inventaris untuk **3 barang pertama** (`B001`, `B002`, `B003`).
2. Terdapat fungsi normalisasi huruf ke kapital (*Uppercase*) sebelum percabangan pencocokan kode dieksekusi.
3. Atribut **Satuan**, **Ukuran**, dan **Stok** sengaja belum dimasukkan ke dalam matriks *(The Missing Code Method)* — matriks teks baseline dosen berukuran `3 x 4` (`Kode`, `Nama`, `Merk`, `Kategori`) dan matriks angka `3 x 1` (`Harga`).
4. **Program contoh dosen menggunakan template identitas netral** (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) pada Header dan Footer terminal agar mahasiswa dapat langsung menggantinya dengan biodata asli.

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Matriks Menampung Data Tambahan**:
   - Perbesar matriks teks dan matriks angka untuk menampung minimal **7 produk** (atau seluruh 20 produk master inventaris sesuai arahan dosen).
2. **Lengkapi Atribut Satuan, Ukuran, dan Stok (*The Missing Code Method*)**:
   - Tambahkan data **Satuan** dan **Ukuran** pada matriks teks serta **Stok** pada matriks angka, lalu tampilkan pada katalog & rincian produk.
3. **Terapkan Fungsi Normalisasi Huruf Kapital**:
   - Pastikan kode masukan kasir selalu dinormalisasi menjadi huruf kapital sebelum dicocokkan ke percabangan.
4. **Perluas Percabangan (`if - else if - else`)**:
   - Evaluasi kode menggunakan variabel hasil normalisasi untuk seluruh barang yang ditambahkan.
5. **Uji Coba Tampilan**:
   - Uji program dengan mengetik kode dalam huruf kecil (misal: `"b005"` atau `"b010"`). Tunjukkan bahwa program mencetak hasil normalisasi (`"B005"`) dan sukses menemukan barang.

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C12
   Modul Praktikum: Normalisasi Huruf (Case-Insensitive Normalization)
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
   Beri akhiran `_NPM` Anda pada variabel input dan normalisasi (Contoh: `inputKasir_2026001235`, `kodeNormal_2026001235`).
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1c12_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1c12_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1c12_2026001235.java`

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING: for/while*)**.
2. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Matriks diperbesar menampung minimal 7 produk master? | [ ] Ya |
| 2 | Kolom Satuan, Ukuran, dan Stok berhasil ditambahkan ke matriks? | [ ] Ya |
| 3 | Fungsi normalisasi uppercase diterapkan sebelum percabangan? | [ ] Ya |
| 4 | Percabangan mencakup kode barang tambahan? | [ ] Ya |
| 5 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 6 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 7 | File disimpan dengan format `Program_Kasir_1c12_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
| :---: | :--- | :--- |
| 1 | **Normalization (*Normalisasi Teks*)** | Proses penyeragaman bentuk teks (seperti mengubah semua huruf menjadi huruf besar) sebelum data diproses lebih lanjut. |
| 2 | **User-Friendly** | Karakteristik sistem komputer yang dirancang agar nyaman, intuitif, dan toleran terhadap kesalahan manusiawi pengguna. |
| 3 | **String Immutability** | Karakteristik pada bahasa pemrograman tertentu di mana objek string yang telah dibuat tidak dapat dimodifikasi secara langsung; operasi seperti `toUpperCase()` selalu menghasilkan objek string baru di memori. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebelum mengumpulkan tugas, mahasiswa **wajib** menjalankan skenario pengujian kotak hitam (*Blackbox Testing*) berikut untuk memastikan program bebas dari kesalahan logika:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Simulasi | Hasil yang Diharapkan | Indikator Keberhasilan |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | *Positive Test* | Normalisasi huruf kecil ke kapital | `"b002"` | Input dinormalisasi menjadi `"B002"`, barang ditemukan (`Gula Pasir`), rincian lengkap tercetak. | `HASIL NORMALISASI : B002` tampil dan status `Barang Ditemukan!` muncul. |
| **TC-02** | *Positive Test* | Normalisasi huruf campuran (*mixed case*) | `"b005"` atau `"B005"` | Input dinormalisasi menjadi `"B005"`, barang (`Minyak Goreng`) berhasil ditemukan. | Program toleran terhadap variasi huruf besar/kecil dan mencetak detail produk. |
| **TC-03** | *Negative Test* | Penolakan kode tidak terdaftar setelah normalisasi | `"b099"` | Input dinormalisasi menjadi `"B099"`, tidak cocok dengan cabang mana pun, jatuh ke blok `else`. | Muncul pesan `[GAGAL] Barang TIDAK Ditemukan!` tanpa crash. |
| **TC-04** | *Boundary Test* | Batas indeks pertama & terakhir matriks mahasiswa | `"b001"` dan `"b007"` (atau `"b020"`) | Produk di baris pertama dan baris terakhir matriks berhasil ditemukan setelah normalisasi. | Seluruh cabang `if`/`else if` mengevaluasi `kodeNormal` dengan tepat. |
| **TC-05** | *Integrity / Watermarking Test* | Identitas mahasiswa & kelengkapan *Missing Code* | Eksekusi penuh | Header & Footer menampilkan Kelas, NPM, dan Nama mahasiswa; Satuan, Ukuran, dan Stok tampil pada rincian produk. | Biodata identik di Header & Footer serta variabel input/normalisasi memakai akhiran `_NPM`. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C12
Modul Praktikum: Normalisasi Huruf (Case-Insensitive Normalization)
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

INPUT KODE BARANG : b002
HASIL NORMALISASI : B002 (Otomatis dikonversi ke Uppercase)
----------------------------------------------------------------------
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
   `Program_Kasir_1c12_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1c12_2026001235.cpp` atau `Program_Kasir_1c12_2026001235.java`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp` atau `.java`), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
