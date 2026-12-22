# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c1 (Percabangan Pemilihan Barang & Sanitasi Input Kode Barang)
**Sub-Varian:** 1c11 *(Strict Case)*, 1c12 *(Case Normalization)*, dan 1c13 *(Validation Length 4 Karakter)*

---

## 1. Latar Belakang Cerita
Pada Versi 1b1, sistem inventaris Warung "Makmur Jaya" telah berhasil disatukan ke dalam bentuk Array 2-Dimensi (Matriks). Namun, ketika sistem mulai diuji coba untuk melayani transaksi nyata di depan pembeli, Pak Budi dan kasirnya menemui kendala baru:
> *"Mas/Mbak, kalau pembeli mau membeli barang, masa kasir harus membaca dan mencari nama barangnya satu-satu di layar? Kadang pembeli bilangnya cuma 'Beras', padahal di warung ada banyak merk. Kalau kasir salah pilih nama atau salah ketik, transaksi jadi berantakan! Bagaimana kalau setiap produk kita beri kode pendek saja, lalu komputer yang otomatis mencari data barangnya berdasarkan kode itu?"*

Sebagai calon Software Engineer, Anda merancang solusi cerdas:
1. **Pemberian Kode Barang Unik (SKU / Primary Key)**: Setiap produk diberi kode alfanumerik 4 karakter yang unik (misal: `B001`, `B002`, `B003`).
2. **Logika Percabangan (*Branching Decision*)**: Komputer menggunakan struktur keputusan `if - else if - else` untuk memeriksa kode yang dimasukkan dan secara otomatis mengambil data rincian barang dari matriks inventaris.

Namun, di dunia nyata, manusia sering ceroboh saat mengetik kode barang di kasir (kadang mengetik huruf kecil `b001`, atau tidak sengaja mengetik cuma 2 karakter `B1`). Oleh karena itu, di **Versi 1c1** ini kita membedah evolusi logika percabangan melalui **3 sub-varian bertingkat: 1c11, 1c12, dan 1c13**.

---

## 2. Refleksi Struktur Data: Mengapa Menggunakan Array 2D (Versi 1b1)?
Di dalam Versi 1c1 ini, struktur inventaris **wajib menggunakan fondasi Array 2-Dimensi dari Versi 1b1**. Mengapa demikian?

1. **Mengapa Lebih Unggul dari Variabel Lepas (Versi 1a)?**  
   Pada Versi 1a, variabel dibuat berjejer terpisah (`nama1`, `nama2`, `harga1`, `harga2`). Akibatnya, komputer tidak memiliki cara sistematis untuk mengambil atribut barang berdasarkan indeks. Jika ada 100 barang, kita harus membuat ratusan variabel terpisah!
2. **Mengapa Matriks 2D (Versi 1b1) Lebih Unggul dari Array 1D Paralel (Versi 1b)?**  
   Pada Versi 1b, kita memiliki 5 baris deklarasi array 1D yang tercecer (`nama[]`, `merk[]`, `kategori[]`, `harga[]`, `satuan[]`). Pada Versi 1b1, seluruh atribut sejenis disatukan ke dalam **dua matriks rapi**:
   - **`barangString[baris][kolom]`**: Matriks khusus semua teks (Nama, Merk, Kategori, Satuan).
   - **`barangInt[baris][kolom]`**: Matriks khusus semua angka (Harga).  
   Ini menciptakan tata kelola memori yang bersih layaknya tabel database: indeks baris mewakili nomor barang, dan indeks kolom mewakili atributnya.

---

## 3. Roadmap Pengembangan Program Kasir
- **Versi 1a**: Prototype Variabel Dasar Tunggal Sekuensial. *(Selesai)*
- **Versi 1b**: Array 1-Dimensi Paralel Tanpa Looping. *(Selesai)*
- **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka) Tanpa Looping. *(Selesai)*
- **Versi 1c1**: **Percabangan Pemilihan 1 Barang via Kode String (`if-else`) & Sanitasi Input (1c11, 1c12, 1c13).** *(Fokus Saat Ini)*
- **Versi 1c2**: Pemilihan Produk via Nomor Urut ID (`switch - case - break - default`).
- **Versi 1c3**: Keranjang Belanja Multi-Item Statis (Kapasitas > 1 Barang & Hitung Subtotal).
- **Versi 1c4**: Metode Pembayaran (`switch`), Biaya Admin, Diskon Promo, & Refactoring Tipe Data ke `double`.
- **Versi 1d**: Perulangan (*Looping: for/while*) untuk Otomatisasi Cetak Nota Keranjang & Voucher Total.
- **Versi 2a**: Modularisasi Fungsi dan Prosedur.
- **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni (*Class Barang* & *Class Kasir*).
- **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c1 (Tiga Sub-Varian Bertingkat)

Untuk melatih kepekaan rekayasa perangkat lunak (*Defensive Programming*), Versi 1c1 dibagi menjadi 3 tahapan pemikiran:

```
[Versi 1c11: Strict Case] ──► [Versi 1c12: Case Normalization] ──► [Versi 1c13: Format Length Validation]
(Kaku, huruf harus persis)     (Fleksibel, huruf kecil diterima)     (Aman, format wajib 4 karakter)
```

### A. Versi 1c11 — Percabangan Kaku (*Strict Case-Sensitive*)
- **Konsep**: Kode barang dicocokkan secara apa adanya (*raw string matching*).
- **Karakteristik**: Jika kasir memasukkan `"B001"` (kapital), barang ditemukan. Namun jika kasir mengetik `"b001"` (huruf kecil), program menganggap barang **TIDAK DITEMUKAN** (masuk ke blok `else`).
- **Tujuan Edukasi**: Memahami bahwa bagi komputer, karakter `'B'` (ASCII 66) tidak sama dengan `'b'` (ASCII 98). Komputer bersifat kaku (*case-sensitive*).

### B. Versi 1c12 — Normalisasi Huruf (*Case-Insensitive Normalization*)
- **Konsep**: Program menerapkan prinsip *User-Friendly*. Komputer harus mempermudah manusia, bukan mempersulit.
- **Teknologi**: Menggunakan fungsi manipulasi string bawaan bahasa pemrogramannya masing-masing (misal: `toUpperCase()` di Java/JS/TS/Dart, `toupper()` di C++, `.upper()` di Python, `strtoupper()` di PHP, `.uppercase()` di Kotlin).
- **Karakteristik**: Apapun yang diketik kasir (baik `"b001"`, `"B001"`, atau campur `"b001"`), program secara otomatis mengubahnya menjadi huruf kapital sebelum dicocokkan ke percabangan. Hasilnya: pencarian selalu berhasil!

### C. Versi 1c13 — Validasi Panjang Format (*Pre-Condition Format Validation*)
- **Konsep**: Menerapkan prinsip *Defensive Programming* (pencegahan galat sedini mungkin).
- **Logika**: Standar kode SKU Warung Makmur Jaya adalah **wajib tepat 4 karakter** (1 Huruf + 3 Angka, misal `B001`). 
- **Validasi**: Sebelum kode dimasukkan ke pencocokan barang, program mengecek panjang karakter terlebih dahulu (`length == 4`).
- **Karakteristik**: Jika kasir mengetik `"B1"` (kurang dari 4 huruf) atau `"B00001"` (kelebihan huruf), program langsung menolak di awal dengan pesan error:
  `[VALIDASI GAGAL]: Format Kode Barang Harus Tepat 4 Karakter (Contoh: B001)!`

---

## 5. Daftar Inventaris Data (Master Katalog 20 Item Warung Makmur Jaya)

Seluruh barang dagangan di Warung Makmur Jaya telah didata ke dalam **20 item lengkap** dari berbagai macam jenis/kategori (Sembako, Makanan, Minuman, Bumbu Dapur, Kebersihan, dan Obat-obatan) dengan format kode SKU 4 digit standar (`B001` s/d `B020`):

### Struktur Matriks Teks (`barangString[20][5]`):
- Kolom 0: Kode Barang (SKU 4 Digit)
- Kolom 1: Nama Barang
- Kolom 2: Merk
- Kolom 3: Kategori
- Kolom 4: Satuan
- *(Kolom 5: Ukuran — untuk tugas mahasiswa)*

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
| **17** | **B018** | Pasta Gigi | Pepsodent | Kebersihan | Tube | 190g | 15000 | 15 |
| **18** | **B019** | Sabun Cuci Piring | Sunlight | Kebersihan | Pouch | 400ml | 10000 | 25 |
| **19** | **B020** | Tolak Angin | Sido Muncul | Obat | Sachet | 15ml | 4000 | 24 |

*\* Catatan: Atribut Ukuran dan Stok sengaja dihilangkan pada contoh program dosen, dan menjadi bagian dari tugas mahasiswa untuk melengkapinya.*

---

## 6. Instruksi & Batasan Pengerjaan (TUGAS MAHASISWA)

### A. Contoh Program yang Disediakan Dosen/Asisten
Contoh program mendemonstrasikan matriks inventaris untuk **3 barang pertama** (`B001`, `B002`, `B003`). Percabangan contoh program hanya mencakup 3 kode tersebut. Atribut Stok dan Ukuran sengaja belum dimasukkan.

### B. Tugas Modifikasi Anda:
1. **Perbesar Matriks Menampung Data Barang Tambahan**:
   - Perbesar matriks teks dan matriks angka untuk menampung data barang baru dari tabel 20 master inventaris di atas (misal menambahkan hingga 7, 10, atau seluruh 20 barang sesuai instruksi penugasan kelas).
2. **Lengkapi Atribut Stok dan Ukuran**:
   - Tambahkan data Ukuran pada kolom string dan Stok pada kolom integer.
3. **Lengkapi Percabangan**:
   - Perluas rantai percabangan (`if - else if - else`) agar mampu mendeteksi dan menampilkan seluruh barang yang Anda tambahkan ke matriks.
4. **Terapkan Fitur Sesuai Sub-Varian yang Sedang Dikerjakan**:
   - Jika mengerjakan **1c11**: Terapkan percabangan *Strict Equality*.
   - Jika mengerjakan **1c12**: Tambahkan fungsi pengubah huruf besar sebelum percabangan dieksekusi.
   - Jika mengerjakan **1c13**: Tambahkan struktur `if` validasi panjang karakter (`length == 4`) sebelum masuk ke pemilihan barang.
5. **SYARAT ANTI-COPAS (WATERMARKING WAJIB)**:
   - Variabel penampung pilihan atau kode input yang Anda modifikasi wajib diberi akhiran `_NPM` masing-masing (Contoh: `kodeInput_123456`, `pilihan_123456`).
6. **Uji Kasus Pilihan**:
   - Uji program dengan memilih barang dengan kode lain (misal: `B005`, `B010`, atau `B020`), serta uji dengan kode yang salah (misal: `"KODE_PALSU"`) untuk membuktikan blok `else` berjalan benar.

### C. Batasan Ketat:
1. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING: for/while*)**.
2. 🚫 **Dilarang menggunakan Class / Object (PBO)**.

---

## 7. Glosarium Istilah IT
- **SKU (*Stock Keeping Unit*)**: Kode pengenal alfanumerik unik untuk membedakan tiap varian produk secara presisi.
- **Case-Sensitive**: Sifat program komputer yang membedakan makna huruf besar (kapital) dan huruf kecil.
- **Normalization (*Normalisasi Teks*)**: Proses penyeragaman format teks (misal: mengubah semua huruf kecil menjadi kapital) sebelum data diproses lebih lanjut.
- **Defensive Programming**: Pola pikir penulisan kode yang mengantisipasi kesalahan atau kelalaian pengguna (*user error*) sedini mungkin agar sistem tidak mengalami *crash*.
- **Pre-Condition Validation**: Pengecekan prasyarat awal (seperti validasi panjang digit) sebelum logika utama program dijalankan.
- **Fall-Through**: Gejala pada percabangan di mana eksekusi kode "bocor" ke baris berikutnya jika tidak ada pembatas kondisi yang tepat.

---

## 8. Contoh Target Output Akhir

### Simulasi 1: Percabangan Berhasil (Memilih `B002` atau huruf kecil `b002` pada 1c12)
```text
=== [BAHASA] DATA BARANG WARUNG MAKMUR JAYA ===
1. [B001] Beras (Maknyuss) - Rp 75000 / Karung
2. [B002] Gula Pasir (Gulaku) - Rp 18000 / Bungkus
3. [B003] Telur Ayam (Kiloan) ((Tanpa Merk)) - Rp 28000 / Kg
4. [B004] Telur Ayam (Eceran) ((Tanpa Merk)) - Rp 2000 / Butir
5. [B005] Minyak Goreng (Bimoli) - Rp 35000 / Pouch
6. [B006] Mie Goreng (Indomie) - Rp 3000 / Bungkus
7. [B007] Snack BBQ (Taro) - Rp 5000 / Pcs
================================================

INPUT KODE BARANG : b002
HASIL NORMALISASI : B002

STATUS: Barang Ditemukan!
RINCIAN BARANG DIPILIH:
- Kode     : B002
- Nama     : Gula Pasir (Gulaku)
- Kategori : Sembako
- Harga    : Rp 18000 / Bungkus
- Stok     : 20 Bungkus
================================================
```

### Simulasi 2: Validasi Format Gagal pada 1c13 (Kasir Mengetik Kurang dari 4 Digit)
```text
INPUT KODE BARANG : B2
STATUS VALIDASI   : GAGAL!
PESAN ERROR       : Format Kode Barang Tidak Valid! Wajib 4 Karakter (Contoh: B001).
================================================
```

---

## 9. Format Pengumpulan Tugas
Simpan file *source code* hasil modifikasi akhir Anda dengan menambahkan `_NPM` di akhir nama file:
* **Format**: `Program_Kasir_[Versi]_[NPM].[ekstensi]`
* **Contoh 1c11**: `Program_Kasir_1c11_1234567.cpp`
* **Contoh 1c12**: `Program_Kasir_1c12_1234567.java`
* **Contoh 1c13**: `Program_Kasir_1c13_1234567.py`
