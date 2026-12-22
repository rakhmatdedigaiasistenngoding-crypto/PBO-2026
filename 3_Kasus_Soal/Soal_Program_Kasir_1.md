# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1a

## 1. Latar Belakang Cerita
Pak Budi adalah seorang pemilik warung kelontong bernama "Makmur Jaya". Karena semakin banyaknya jenis barang, Pak Budi sering kewalahan mencatat di buku lusuhnya. Anda sebagai mahasiswa IT menawarkan bantuan membangun "Aplikasi Kasir". Namun, agar Pak Budi tidak kaget, aplikasi ini dibangun secara bertahap atau **iteratif** (dibuat sedikit demi sedikit secara berulang dari versi sederhana hingga kompleks), hingga menjadi sistem OOP (Object-Oriented Programming) yang utuh.

---

## 2. Analisis Kebutuhan Sistem
1. **Manajemen Data Barang**: Menyimpan data inventaris detail (nama, merk, kategori, harga, stok, satuan, ukuran).
2. **Pencarian Barang**: Mencari barang dengan cepat.
3. **Pembaruan Data (Update)**: Mengubah harga dan stok.
4. **Transaksi Pembelian**: Menjumlahkan total belanja.
5. **Cetak Nota**: Menampilkan rincian pembelian.

---

## 3. Roadmap Pengembangan Program Kasir
*(Catatan: **Roadmap** adalah peta jalan atau panduan rencana jangka panjang mengenai arah pengembangan suatu perangkat lunak)*

- **Versi 1 (Pengenalan Data)**: Menyimpan dan menampilkan data secara langsung.
- **Versi 2 (Interaksi & Logika)**: Menambahkan pencarian, update stok, & percabangan.
- **Versi 3 (Transaksi Dasar)**: Menambahkan keranjang belanja (Looping).
- **Versi 4 (Modular)**: Memecah fitur menjadi fungsi/prosedur (Functional).
- **Versi 5 (Sistem Kasir OOP)**: Membungkus entitas menjadi Object dan Class.

---

## 4. Fokus Pengembangan: Versi 1a (Prototype Variabel)
**Status**: Dikerjakan saat ini.
*(Catatan: **Prototype** adalah purwarupa atau model awal sistem untuk menunjukkan konsep dasarnya sebelum dibangun utuh)*

**Tujuan dan Manfaat Versi 1a:**
- **Analitik**: Mampu memetakan informasi dunia nyata menjadi tipe data komputer (String, Int, Double).
- **Sistematik**: Membuktikan memori komputer (variabel) dapat menyimpan data secara **persisten** (datanya tersimpan dan tidak hilang selama program berjalan).

### Pseudocode Algoritma Formal Versi 1a:
```text
ALGORITMA Program_Kasir_1a
{ Prototype dasar penyimpanan & penayangan data barang menggunakan variabel sekuensial primitif }

DEKLARASI:
    nama1, merk1, kategori1, satuan1 : string
    harga1 : integer
    nama2, merk2, kategori2, satuan2 : string
    harga2 : integer
    nama3, merk3, kategori3, satuan3 : string
    harga3 : integer

DESKRIPSI:
    // Inisialisasi Data Barang 1 (Beras)
    nama1     <- "Beras Ramos"
    merk1     <- "Maknyuss"
    kategori1 <- "Sembako"
    harga1    <- 75000
    satuan1   <- "Karung"

    // Inisialisasi Data Barang 2 (Gula Pasir)
    nama2     <- "Gula Pasir Putih"
    merk2     <- "Gulaku"
    kategori2 <- "Sembako"
    harga2    <- 18000
    satuan2   <- "Bungkus"

    // Inisialisasi Data Barang 3 (Minyak Goreng)
    nama3     <- "Minyak Goreng Sawit"
    merk3     <- "Bimoli"
    kategori3 <- "Sembako"
    harga3    <- 35000
    satuan3   <- "Pouch"

    // Cetak Header & Data Barang
    OUTPUT("=== DATA BARANG WARUNG MAKMUR JAYA ===")
    OUTPUT("1. ", nama1, " (", merk1, ") - Kategori: ", kategori1, " - Harga: Rp ", harga1, " / ", satuan1)
    OUTPUT("2. ", nama2, " (", merk2, ") - Kategori: ", kategori2, " - Harga: Rp ", harga2, " / ", satuan2)
    OUTPUT("3. ", nama3, " (", merk3, ") - Kategori: ", kategori3, " - Harga: Rp ", harga3, " / ", satuan3)
    OUTPUT("======================================")
```

---

## 5. Daftar Inventaris Warung Makmur Jaya (Data Sampel)
1. **Nama**: Beras - **Merk**: Maknyuss - **Kategori**: Sembako - **Harga**: Rp 75.000 - **Stok**: 10 - **Satuan**: Karung - **Ukuran**: 5kg
2. **Nama**: Gula Pasir - **Merk**: Gulaku - **Kategori**: Sembako - **Harga**: Rp 18.000 - **Stok**: 20 - **Satuan**: Bungkus - **Ukuran**: 1kg
3. **Nama**: Telur Ayam (Kiloan) - **Merk**: (Tanpa Merk) - **Kategori**: Sembako - **Harga**: Rp 28.000 - **Stok**: 15 - **Satuan**: Kg - **Ukuran**: 1kg
4. **Nama**: Telur Ayam (Eceran) - **Merk**: (Tanpa Merk) - **Kategori**: Sembako - **Harga**: Rp 2.000 - **Stok**: 200 - **Satuan**: Butir - **Ukuran**: 1 Butir
5. **Nama**: Minyak Goreng - **Merk**: Bimoli - **Kategori**: Sembako - **Harga**: Rp 35.000 - **Stok**: 12 - **Satuan**: Pouch - **Ukuran**: 2L
6. **Nama**: Mie Goreng - **Merk**: Indomie - **Kategori**: Makanan - **Harga**: Rp 3.000 - **Stok**: 40 - **Satuan**: Bungkus - **Ukuran**: Standar
7. **Nama**: Snack BBQ - **Merk**: Taro - **Kategori**: Makanan - **Harga**: Rp 5.000 - **Stok**: 25 - **Satuan**: Pcs - **Ukuran**: 36g
8. **Nama**: Biskuit Kelapa - **Merk**: Roma - **Kategori**: Makanan - **Harga**: Rp 12.000 - **Stok**: 15 - **Satuan**: Bungkus - **Ukuran**: 300g
9. **Nama**: Teh Manis - **Merk**: Teh Pucuk Harum - **Kategori**: Minuman - **Harga**: Rp 3.500 - **Stok**: 30 - **Satuan**: Botol - **Ukuran**: 350ml
10. **Nama**: Kopi - **Merk**: Kapal Api - **Kategori**: Minuman - **Harga**: Rp 1.500 - **Stok**: 50 - **Satuan**: Sachet - **Ukuran**: 25g
*(...dan 10 produk lainnya disesuaikan dengan daftar asli)*

---

## 6. Instruksi & Batasan Pengerjaan (TUGAS MAHASISWA)

### A. Contoh Program yang Tersedia
Contoh program hanya mendemonstrasikan **3 buah produk**. Selain itu, contoh program sengaja HANYA menggunakan **5 variabel data** (Nama, Merk, Kategori, Harga, Satuan). Dua variabel yaitu Stok dan Ukuran sengaja dikosongkan.

### B. Tugas Modifikasi (Yang Harus Anda Kerjakan)
1. **Tambahkan 4 Produk Baru**: Tambahkan 4 produk lagi (sehingga total menjadi 7 produk).
2. **Lengkapi 2 Variabel yang Hilang**: Lakukan inisialisasi untuk variabel Stok dan Ukuran pada ke-7 produk tersebut.
3. **Syarat Anti-Copas (PENTING)**: Untuk setiap variabel baru yang Anda buat (Stok dan Ukuran), Anda **wajib** menambahkan `_NPM` masing-masing di akhir nama variabelnya. (Contoh: Jika NPM Anda 123456, maka variabelnya harus bernama `stok1_123456`, `ukuran1_123456`, dst). Jika tidak menggunakan NPM sendiri, tugas tidak akan dinilai!
4. **Uji Tampilan**: Saat menampilkan output ke layar, variabel Stok HARUS ditampilkan berdampingan langsung dengan Satuan (Misal: "Stok Tersedia: 10 Karung").

### C. Batasan (Yang TIDAK BOLEH Dilakukan)
1. 🚫 **Dilarang menggunakan Input User**: Semua data wajib di-**hardcode**.
2. 🚫 **Dilarang menggunakan Array/List**: Variabel harus berdiri sendiri.
3. 🚫 **Dilarang menggunakan Class/Object (PBO)**.

### D. Contoh Output Akhir yang Diharapkan
Berikut adalah contoh *output* jika Anda telah berhasil menambahkan 4 barang lagi beserta variabel stoknya. Layar terminal Anda harus menampilkan daftar 7 barang/produk secara penuh seperti di bawah ini (Ini membuktikan bahwa output ini BUKAN dari contoh program yang hanya berisi 3 barang):

```text
=== DATA BARANG WARUNG MAKMUR JAYA ===

1. Beras (Maknyuss)
   Kategori : Sembako
   Harga    : Rp 75000 / Karung
   Stok     : 10 Karung

2. Gula Pasir (Gulaku)
   Kategori : Sembako
   Harga    : Rp 18000 / Bungkus
   Stok     : 20 Bungkus

3. Telur Ayam (Kiloan) (Tanpa Merk)
   Kategori : Sembako
   Harga    : Rp 28000 / Kg
   Stok     : 15 Kg

4. Telur Ayam (Eceran) (Tanpa Merk)
   Kategori : Sembako
   Harga    : Rp 2000 / Butir
   Stok     : 200 Butir

5. Minyak Goreng (Bimoli)
   Kategori : Sembako
   Harga    : Rp 35000 / Pouch
   Stok     : 12 Pouch

6. Mie Goreng (Indomie)
   Kategori : Makanan
   Harga    : Rp 3000 / Bungkus
   Stok     : 40 Bungkus

7. Snack BBQ (Taro)
   Kategori : Makanan
   Harga    : Rp 5000 / Pcs
   Stok     : 25 Pcs

======================================
```

---

## 8. Format Pengumpulan Tugas
Untuk membuktikan bahwa Anda telah mempraktikkan materi pada pertemuan ini, Anda diwajibkan untuk mengumpulkan *source code* hasil modifikasi akhir Anda (yang sudah memuat 7 barang dan variabel ber-NPM).

**Aturan Penamaan File:**
File yang dikumpulkan harus disimpan ulang (Save As) dengan menambahkan **`_NPM`** di akhir nama program.
*   **Format**: `Program_Kasir_1a_[NPM].[ekstensi]`
*   **Contoh C++**: `Program_Kasir_1a_1234567.cpp`
*   **Contoh Java**: `Program_Kasir_1a_1234567.java`
*   **Contoh Python**: `Program_Kasir_1a_1234567.py`

*(File yang tidak sesuai dengan format penamaan tidak akan diperiksa oleh sistem asisten pengoreksi otomatis).*
