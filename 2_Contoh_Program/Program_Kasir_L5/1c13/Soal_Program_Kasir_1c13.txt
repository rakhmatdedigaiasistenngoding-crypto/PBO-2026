# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c13 (Validasi Format Panjang Karakter / Pre-Condition Validation 4 Digit)
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO - Modul Percabangan Tingkat 3

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Pada Versi 1c12, kasir Warung "Makmur Jaya" sangat terbantu dengan adanya fitur normalisasi huruf besar. Namun setelah beberapa hari berjalan, Pak Budi menemukan jenis kesalahan baru yang dilakukan oleh kasir:
> *"Mas/Mbak, kasir saya sekarang sudah tidak masalah dengan huruf kecil. Tapi namanya manusia lagi capek atau terburu-buru, kadang jarinya kepeleset. Mau ngetik B002, yang tertekan cuma 'B2'. Atau malah kelamaan nekan angka nol jadi 'B00002'! Akibatnya sistem melakukan pencarian ke kode aneh itu dan baru memberi tahu di ujung bahwa barang tidak ditemukan. Padahal dari awal kita sudah sepakat bahwa seluruh kode barang di Warung Makmur Jaya PASTI terdiri dari tepat 4 karakter (1 huruf diikuti 3 angka). Bisa nggak kalau kasir mengetik kode yang panjangnya bukan 4 karakter, program langsung menolak di depan pintu dan memperingatkan kasir?"*

Keluhan ini mencerminkan konsep fundamental dalam rekayasa perangkat lunak:
**"Defensive Programming (Pemrograman Defensif)"** dan **"Pre-Condition Validation (Validasi Prasyarat)"**.

Sebelum membuang sumber daya komputasi untuk menormalisasi dan mencari data di dalam matriks inventaris, program harus memeriksa validitas formatnya terlebih dahulu (*Guard Clause*). Jika panjang string tidak sama dengan 4 digit (`length != 4`), program langsung menghentikan proses (*Early Exit*) dan menampilkan pesan kesalahan yang mendidik!

---

## 2. Refleksi Struktur Data: Fondasi Matriks 2D (Versi 1b1)
Program tetap mengandalkan matriks 2-Dimensi:
* `barangString[baris][kolom]`: Menyimpan data teks (`Kode`, `Nama`, `Merk`, `Kategori`; serta `Satuan` & `Ukuran` pada versi lengkap mahasiswa).
* `barangInt[baris][kolom]`: Menyimpan data numerik (`Harga`; serta `Stok` pada versi lengkap mahasiswa).
Validasi panjang karakter memastikan hanya kode yang sesuai standar matriks yang diperbolehkan masuk ke lapisan pencarian.

---

## 3. Roadmap Pengembangan Program Kasir
* **Versi 1a**: Variabel Dasar Tunggal Sekuensial. *(Selesai)*
* **Versi 1b**: Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11**: Percabangan Kaku (*Strict Case-Sensitive*) Kode SKU. *(Selesai)*
* **Versi 1c12**: Normalisasi Huruf (*Case-Insensitive Normalization*). *(Selesai)*
* **Versi 1c13**: **Validasi Format Panjang Karakter (*Pre-Condition Validation* tepat 4 digit).** *(Fokus Dokumen Ini)*
* **Versi 1c2**: Pemilihan Cepat via Nomor Urut ID Angka (`switch - case - break - default`).
* **Versi 1c3**: Keranjang Belanja Multi-Item Statis & Subtotal.
* **Versi 1c4**: Metode Pembayaran (`switch`), Biaya Admin, & Diskon Produk.
* **Versi 1d**: Perulangan (*Looping*) untuk Cetak Nota Otomatis.
* **Versi 2a**: Modularisasi Fungsi & Prosedur.
* **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni.
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c13

```mermaid
flowchart TD
    Start([Mulai Program Kasir 1c13]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>barangTeks[3][4]: String<br/>barangAngka[3][1]: Int<br/>inputKasir, kodeNormal: String<br/>namaDipilih: String<br/>hargaDipilih: Int"}}
    PrepData --> PrintHeader[/"Cetak Header & Biodata Mahasiswa"/]
    
    PrintHeader --> ShowKatalog[/"Tampilkan Katalog 3 Produk Manual"/]
    ShowKatalog --> InputKode[/"Input Kode SKU Barang (inputKasir)"/]
    
    InputKode --> GuardLength{"Panjang inputKasir == 4?"}
    GuardLength -- Tidak --> WarnLength[/"Peringatan: Format Kode Salah!<br/>(Panjang harus tepat 4 karakter)"/] --> End([Selesai])
    
    GuardLength -- Ya --> Normalize["Normalisasi Huruf Besar:<br/>kodeNormal = toUpperCase(inputKasir)"]
    Normalize --> CheckB001{"kodeNormal == 'B001'?"}
    
    CheckB001 -- Ya --> SetBarang1["Ambil Data Baris 0: Beras Ramos<br/>hargaDipilih = 75000"] --> PrintStruk[/"Cetak Detail Barang Terpilih<br/>& Footer Biodata Mahasiswa"/]
    CheckB001 -- Tidak --> CheckB002{"kodeNormal == 'B002'?"}
    
    CheckB002 -- Ya --> SetBarang2["Ambil Data Baris 1: Gula Pasir<br/>hargaDipilih = 18000"] --> PrintStruk
    CheckB002 -- Tidak --> CheckB003{"kodeNormal == 'B003'?"}
    
    CheckB003 -- Ya --> SetBarang3["Ambil Data Baris 2: Telur Ayam<br/>hargaDipilih = 28000"] --> PrintStruk
    CheckB003 -- Tidak --> ElseBlock[/"Peringatan: Barang Tidak Terdaftar!"/] --> End
    
    PrintStruk --> End
```

* **Fitur yang Dikerjakan**:
  - Pengecekan panjang string menggunakan properti/fungsi bawaan masing-masing bahasa:
    - **C++:** `inputKasir.length() == 4` (atau `.size() == 4`).
    - **Java:** `inputKasir.length() == 4`.
    - **Python:** `len(input_kasir) == 4`.
    - **JavaScript & TypeScript:** `inputKasir.length === 4`.
    - **PHP:** `strlen($inputKasir) === 4`.
    - **C#:** `inputKasir.Length == 4`.
    - **Kotlin:** `inputKasir.length == 4`.
    - **Dart:** `inputKasir.length == 4`.
  - Struktur percabangan bertingkat (*nested branching*) atau *guard clause* yang memisahkan antara validasi format dan pencarian data.
* **Fitur yang Belum Dikerjakan**:
  - Belum ada perulangan keranjang (baru hadir di 1d).
* **Tujuan Edukasi**:
  - **Analitik**: Memahami pentingnya *Defensive Programming* untuk menyaring data kotor (*dirty input*) sedini mungkin sebelum menyentuh logika inti aplikasi.
  - **Sistematik**: Mampu menyusun struktur percabangan bertingkat secara elegan tanpa menimbulkan *spaghetti code*.

### Pseudocode Algoritma Formal Versi 1c13:
```text
ALGORITMA Program_Kasir_1c13
{ Pencarian produk berbasis validasi panjang karakter (guard clause length == 4) dan normalisasi huruf tanpa looping }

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
    OUTPUT("Masukkan Kode Barang (4 Digit): ")
    INPUT(inputKasir)

    // 5. Tahap 1: Validasi Panjang Karakter (Guard Clause)
    JIKA PANJANG(inputKasir) != 4 MAKA
        OUTPUT("STATUS VALIDASI : [GAGAL!]")
        OUTPUT("PESAN ERROR     : Format Kode Barang Tidak Valid! Panjang karakter harus tepat 4 digit.")
    LAIN
        OUTPUT("STATUS VALIDASI : [LOLOS! Tepat 4 Karakter]")

        // Tahap 2: Normalisasi Huruf ke Uppercase
        kodeNormal <- TO_UPPERCASE(inputKasir)
        OUTPUT("Hasil Normalisasi: ", kodeNormal)

        // Tahap 3: Percabangan Pencarian Data di Matriks 2D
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
Pada file program contoh `Program_Kasir_1c13` yang disediakan oleh dosen:
1. Program mendemonstrasikan matriks inventaris untuk **3 barang pertama** (`B001`, `B002`, `B003`).
2. Terdapat validasi panjang format tepat 4 digit (*Guard Clause: Length == 4*) dan fungsi normalisasi upper.
3. Atribut **Satuan**, **Ukuran**, dan **Stok** sengaja belum dimasukkan ke dalam matriks *(The Missing Code Method)* — matriks teks baseline dosen berukuran `3 x 4` (`Kode`, `Nama`, `Merk`, `Kategori`) dan matriks angka `3 x 1` (`Harga`).
4. **Program contoh dosen menggunakan template identitas netral** (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) pada Header dan Footer terminal agar mahasiswa dapat langsung menggantinya dengan biodata asli.

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Matriks Menampung Data Tambahan**:
   - Perbesar matriks teks dan matriks angka untuk menampung minimal **7 produk** (atau seluruh 20 produk master inventaris sesuai arahan dosen).
2. **Lengkapi Atribut Satuan, Ukuran, dan Stok (*The Missing Code Method*)**:
   - Tambahkan data **Satuan** dan **Ukuran** pada matriks teks serta **Stok** pada matriks angka, lalu tampilkan pada rincian produk.
3. **Terapkan Validasi Panjang Karakter (Length == 4)**:
   - Pastikan program menolak input yang panjangnya bukan 4 karakter dengan menampilkan pesan error informatif yang menyebutkan jumlah karakter yang salah dimasukkan.
4. **Terapkan Normalisasi & Percabangan**:
   - Jika lolos validasi, lakukan normalisasi ke huruf kapital dan cari data barang pada matriks inventaris.
5. **Uji Coba Dua Simulasi**:
   - **Simulasi 1 (Format Salah)**: Masukkan kode dengan panjang tidak valid (misal: `"B5"` atau `"B00005"`). Tunjukkan bahwa program berhasil menolak di awal.
   - **Simulasi 2 (Format Valid)**: Masukkan kode valid huruf kecil (misal: `"b005"`). Tunjukkan bahwa program lolos validasi, dinormalisasi ke `"B005"`, dan sukses mencetak rincian produk.

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C13
   Modul Praktikum: Validasi Format Panjang Karakter & Normalisasi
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
   Beri akhiran `_NPM` Anda pada variabel input dan normalisasi (Contoh: `inputUji_2026001235`, `kodeNormal_2026001235`).
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1c13_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1c13_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1c13_2026001235.java`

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
| 3 | Validasi panjang karakter tepat 4 digit berjalan efektif? | [ ] Ya |
| 4 | Dua simulasi (gagal format & lolos normalisasi) berjalan tepat? | [ ] Ya |
| 5 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 6 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 7 | File disimpan dengan format `Program_Kasir_1c13_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
| :---: | :--- | :--- |
| 1 | **Defensive Programming** | Pola pikir penulisan kode yang mengantisipasi kesalahan atau kelalaian pengguna (*human error*) sedini mungkin agar sistem tidak mengalami crash atau memproses data sampah. |
| 2 | **Pre-Condition Validation** | Pengecekan prasyarat awal (seperti validitas format atau batasan panjang tepat 4 karakter) sebelum logika bisnis utama aplikasi dijalankan. |
| 3 | **Guard Clause / Early Exit** | Teknik percabangan di mana kondisi kesalahan langsung dihentikan/dikeluarkan di awal fungsi/blok kode (`return`) untuk menjaga keterbacaan kode utama. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebelum mengumpulkan tugas, mahasiswa **wajib** menjalankan skenario pengujian kotak hitam (*Blackbox Testing*) berikut untuk memastikan program bebas dari kesalahan logika:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Simulasi | Hasil yang Diharapkan | Indikator Keberhasilan |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | *Positive Test* | Lolos validasi 4 digit & normalisasi huruf kecil | `"b002"` | Lolos *Guard Clause* (4 karakter), dinormalisasi ke `"B002"`, barang ditemukan (`Gula Pasir`). | `STATUS VALIDASI : [LOLOS! Tepat 4 Karakter]`, `HASIL NORMALISASI : B002`, dan detail produk tercetak. |
| **TC-02** | *Negative Test* | Penolakan panjang < 4 digit (*Guard Clause*) | `"B2"` | Ditolak di awal sebelum normalisasi/pencarian; menampilkan jumlah karakter (`2 karakter`). | `STATUS VALIDASI : [GAGAL!]` muncul dengan pesan error panjang harus tepat 4 digit. |
| **TC-03** | *Negative Test* | Penolakan panjang > 4 digit (*Guard Clause*) | `"B00002"` | Ditolak di awal sebelum normalisasi/pencarian; menampilkan jumlah karakter (`6 karakter`). | `STATUS VALIDASI : [GAGAL!]` muncul dan proses pencarian tidak dieksekusi (*Early Exit*). |
| **TC-04** | *Negative Test* | Lolos 4 digit namun kode tidak terdaftar | `"b099"` | Lolos *Guard Clause*, dinormalisasi ke `"B099"`, lalu masuk blok `else` tidak terdaftar. | Muncul `[GAGAL] Barang TIDAK Ditemukan!` tanpa crash. |
| **TC-05** | *Boundary Test* | Batas panjang tepat 3, 4, dan 5 karakter serta batas indeks | `"B01"` (3), `"b001"` / `"b007"` (4), `"B0001"` (5) | Input 3 & 5 karakter ditolak *Guard Clause*; input 4 karakter di awal & akhir matriks ditemukan. | Validasi tepat pada kondisi `length == 4` / `!= 4` tanpa *off-by-one*. |
| **TC-06** | *Integrity / Watermarking Test* | Identitas mahasiswa & kelengkapan *Missing Code* | Eksekusi penuh | Header & Footer menampilkan Kelas, NPM, dan Nama mahasiswa; Satuan, Ukuran, dan Stok tampil pada rincian produk. | Biodata identik di Header & Footer serta variabel baru memakai akhiran `_NPM`. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C13
Modul Praktikum: Validasi Format Panjang Karakter & Normalisasi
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

[SIMULASI 1: Pengujian Validasi Format Salah]
INPUT KODE BARANG : B2
STATUS VALIDASI   : [GAGAL!]
PESAN ERROR       : Format Kode Barang Tidak Valid! Panjang karakter harus tepat 4 digit (Contoh: B001, B002).
                    Panjang yang Anda masukkan: 2 karakter.
----------------------------------------------------------------------

[SIMULASI 2: Pengujian Validasi Lolos & Normalisasi]
INPUT KODE BARANG : b002
STATUS VALIDASI   : [LOLOS! Tepat 4 Karakter]
HASIL NORMALISASI : B002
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
   `Program_Kasir_1c13_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1c13_2026001235.cpp`, `Program_Kasir_1c13_2026001235.java`, atau `Program_Kasir_1c13_2026001235.py`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp`, `.java`, `.py`, dll.), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
