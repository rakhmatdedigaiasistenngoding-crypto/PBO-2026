# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c (Percabangan Pemilihan Barang, Keranjang Belanja Multi-Item, Diskon Produk, & Evolusi Tipe Data ke Double)

---

## 1. Latar Belakang Cerita
Sistem inventaris Warung "Makmur Jaya" kini sudah tersusun rapi di komputer. Namun, saat toko semakin ramai pembeli, Pak Budi kembali menghadapi kendala operasional yang nyata:
> *"Mas/Mbak, kalau pembeli datang, mereka kan belinya tidak cuma satu barang dan tidak cuma satu bungkus. Ada yang beli Beras 2 karung sekaligus beli Minyak Goreng 3 pouch. Terus, beberapa barang sedang ada promo diskon persenan dari distributor (misal diskon 5% atau 7.5%). Di program kasir sebelumnya, kita kan cuma bisa menampilkan daftar barang dan harganya masih bilangan bulat (integer). Bagaimana caranya kasir bisa memilih barang lewat kode, menampung beberapa belanjaan sekaligus di keranjang belanja, menghitung potongan diskonnya, dan menjumlahkan total yang harus dibayar pembeli?"*

Sebagai calon Software Engineer, Anda merancang pembaruan besar pada **Versi 1c**:
1. **Kode Barang (SKU / Primary Key)**: Mempermudah kasir memilih barang dengan kode singkat (`B01`, `B02`, dst).
2. **Percabangan Logika (`if-else` / `switch-case`)**: Komputer mencocokkan kode barang yang dimasukkan dengan data di inventaris.
3. **Keranjang Belanja (*Shopping Cart*) Multi-Item**: Wadah penampung belanjaan pembeli yang mampu menampung lebih dari 1 jenis barang (kapasitas bertingkat).
4. **Logika Aritmatika Transaksi & Diskon Produk**: Menghitung potongan diskon per barang, subtotal per item, dan total bayar.
5. **Evolusi Tipe Data ke `double` (Refactoring Bilangan Desimal)**: Karena diskon berupa persentase (misal $7.5\%$) menghasilkan nilai pecahan rupiah, maka tipe data harga, diskon, dan subtotal yang semula bertipe integer (`int`) **berevolusi dan dimodifikasi menjadi tipe desimal (`double`)**.

> ⚠️ **Catatan Penting Alur Belajar:**  
> Pada Versi 1c ini, program **SENGAJA BELUM MENGGUNAKAN PERULANGAN (*LOOPING*)**. Proses pengisian keranjang dan pencetakan nota rincian belanja masih dilakukan secara terstruktur baris per baris. Rasa pegal mengetik rincian keranjang secara manual inilah yang akan menjadi pengantar sempurna menuju **Versi 1d**, di mana fungsi *Looping* akan diperkenalkan untuk mengotomatisasi cetak nota keranjang belanja!

---

## 2. Analisis Kebutuhan Sistem
1. **Identitas Unik Produk**: Setiap barang memiliki kode unik (`kode[]`) untuk mencegah salah pilih nama barang.
2. **Mekanisme Seleksi & Percabangan (*Branching*)**:
   - Memeriksa kode barang yang dipilih kasir.
   - Jika kode cocok, sistem mengambil nama barang, harga satuan, dan persentase diskon dari inventaris.
   - Jika kode tidak cocok (*invalid*), sistem menampilkan pesan peringatan barang tidak terdaftar.
3. **Struktur Keranjang Belanja (*Shopping Cart*)**:
   - Array / wadah penampung barang belanjaan yang dipilih (misal: Keranjang Slot 1, Slot 2, Slot 3).
   - Menampung informasi transaksi: `kodeTerpilih`, `namaTerpilih`, `hargaSatuan`, `qtyBeli` (jumlah beli), `diskonPersen`, `potonganDiskon`, dan `subtotal`.
4. **Perhitungan Aritmatika Keuangan**:
   - $\text{Potongan Diskon} = \text{Harga Satuan} \times \left(\frac{\text{Persen Diskon}}{100.0}\right)$
   - $\text{Harga Bersih Satuan} = \text{Harga Satuan} - \text{Potongan Diskon}$
   - $\text{Subtotal per Item} = \text{Harga Bersih Satuan} \times \text{Qty Beli}$
   - $\text{Total Tagihan Belanja} = \text{Subtotal}_1 + \text{Subtotal}_2 + \dots$
5. **Presisi Tipe Data (*Type Evolution*)**:
   - Mengubah tipe data nominal uang dari integer (`int`) ke bilangan berkoma ganda (`double`) untuk mencegah bug pembulatan ke bawah (*integer division truncation*).

---

## 3. Roadmap Pengembangan Program Kasir
- **Versi 1a**: Prototype Variabel Dasar Tunggal Sekuensial. *(Selesai)*
- **Versi 1b**: Array 1-Dimensi Paralel Tanpa Looping. *(Selesai)*
- **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka) Tanpa Looping. *(Selesai)*
- **Versi 1c**: **Percabangan (`if`/`switch`), Keranjang Belanja Multi-Item, Diskon Produk, & Refactoring Tipe Data ke `double`.** *(Fokus Saat Ini)*
- **Versi 1d**: Perulangan (*Looping: for/while*) untuk Cetak Nota Otomatis, Diskon Total Belanja (Voucher), dan Kembalian.
- **Versi 2a**: Modularisasi Kode menggunakan Prosedur dan Fungsi.
- **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni (*Class Barang* & *Class Kasir*).
- **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c
* **Fitur yang Dikerjakan**:
  - Menambahkan array kode barang dan persentase diskon per produk.
  - Mengubah tipe data harga, diskon, dan subtotal dari `int` ke `double`.
  - Menggunakan percabangan (`if-else` / `switch`) untuk mencari data barang berdasarkan kode.
  - Mengisi keranjang belanja untuk menampung transaksi lebih dari 1 barang (kapasitas statis).
  - Menghitung potongan diskon per produk, subtotal per baris belanjaan, dan total tagihan.
  - Mencetak nota belanja terstruktur ke layar terminal.
* **Fitur yang Sengaja BELUM Dikerjakan**:
  - 🚫 **Belum ada Perulangan (*Looping: for/while*)**: Pengecekan keranjang belanja item ke-1, ke-2, dst masih ditulis manual.
  - 🚫 **Belum ada Diskon Total Nota (Voucher Belanja)**: Voucher global baru hadir di Versi 1d bersamaan dengan looping.
  - 🚫 **Belum ada Class / Object (PBO)**: Data keranjang dan barang masih menggunakan variabel/array prosedural.

**Tujuan & Manfaat Versi 1c:**
- **Analitik**: Mahasiswa mengalami langsung proses *Refactoring* (perubahan tipe data dari `int` ke `double`) akibat tuntutan kebutuhan bisnis dunia nyata (diskon persen).
- **Sistematik**: Memahami alur logika transaksi kasir: *Input/Pilih Kode $\rightarrow$ Validasi Percabangan $\rightarrow$ Kalkulasi Aritmatika $\rightarrow$ Akumulasi Total $\rightarrow$ Cetak Rincian*.

---

## 5. Daftar Inventaris Data & Skema Diskon Promo Warung

| Kode | Nama Barang | Merk | Kategori | Harga Satuan | Satuan | Stok | Ukuran | Diskon Promo (%) |
| :---: | :--- | :--- | :--- | :---: | :--- | :---: | :---: | :---: |
| **B01** | Beras | Maknyuss | Sembako | Rp 75.000 | Karung | 10 | 5kg | **5.0%** |
| **B02** | Gula Pasir | Gulaku | Sembako | Rp 18.000 | Bungkus | 20 | 1kg | **0.0%** *(Normal)* |
| **B03** | Telur Ayam (Kiloan) | (Tanpa Merk) | Sembako | Rp 28.000 | Kg | 15 | 1kg | **10.0%** |
| **B04** | Telur Ayam (Eceran) | (Tanpa Merk) | Sembako | Rp 2.000 | Butir | 200 | 1 Butir | **0.0%** *(Normal)* |
| **B05** | Minyak Goreng | Bimoli | Sembako | Rp 35.000 | Pouch | 12 | 2L | **7.5%** |
| **B06** | Mie Goreng | Indomie | Makanan | Rp 3.000 | Bungkus | 40 | Standar | **0.0%** *(Normal)* |
| **B07** | Snack BBQ | Taro | Makanan | Rp 5.000 | Pcs | 25 | 36g | **12.0%** |

---

## 6. Instruksi & Batasan Pengerjaan (TUGAS MAHASISWA)

### A. Contoh Program yang Disediakan Dosen/Asisten
Pada contoh program yang disediakan oleh dosen/asisten:
1. Inventaris contoh hanya memuat **3 barang pertama** (`B01`, `B02`, `B03`).
2. Keranjang belanja contoh hanya dirancang untuk menampung **2 item belanjaan**.
3. Atribut Stok dan Ukuran sengaja dihilangkan.

### B. Tugas Modifikasi Anda:
1. **Perbesar Inventaris Menjadi 7 Barang**:
   - Masukkan seluruh data `B01` sampai `B07` beserta harga desimal (`double`) dan persentase diskon masing-masing.
2. **Perbesar Kapasitas Keranjang Belanja Menjadi 3 Item Belanjaan**:
   - Siapkan wadah transaksi untuk **Barang Belanjaan ke-3** (Item 3).
   - Simulasikan pembeli membeli 3 jenis barang, contoh:
     - Item 1: `B01` (Beras Maknyuss), beli sebanyak **2 Karung** (Diskon 5.0%).
     - Item 2: `B05` (Minyak Goreng Bimoli), beli sebanyak **3 Pouch** (Diskon 7.5%).
     - Item 3: `B07` (Snack BBQ Taro), beli sebanyak **5 Pcs** (Diskon 12.0%).
3. **Lengkapi Percabangan**:
   - Perluas struktur `if-else` / `switch` agar mampu mencocokkan dan mengambil data untuk seluruh 7 kode barang (`B01` s.d `B07`).
4. **Lakukan Perhitungan Aritmatika**:
   - Hitung potongan diskon per item: $\text{Harga} \times (\text{Diskon} / 100.0)$.
   - Hitung subtotal per item: $(\text{Harga} - \text{Potongan}) \times \text{Qty}$.
   - Hitung grand total belanja: $\text{Subtotal}_1 + \text{Subtotal}_2 + \text{Subtotal}_3$.
5. **SYARAT ANTI-COPAS (WATERMARKING WAJIB)**:
   - Setiap variabel penampung baru yang Anda buat untuk keranjang belanja ke-3 (misal: `subtotal3`, `qty3`, `diskon3`) **WAJIB diberi akhiran `_NPM` masing-masing**!
   - Contoh untuk NPM `123456`: `subtotal3_123456`, `qty3_123456`.
6. **Uji Tampilan Nota**:
   - Cetak nota rincian belanja terstruktur sesuai contoh output target di bawah ini.

### C. Batasan Ketat:
1. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING: for/while/do-while*)**.
2. 🚫 **Dilarang menggunakan Input Keyboard interaktif** (Data keranjang disimulasikan secara statis/hardcoded terlebih dahulu).
3. 🚫 **Dilarang menggunakan Class / Object (PBO)**.

---

## 7. Glosarium Istilah IT
Untuk memperkaya kosakata teknis software engineering Anda:
- **SKU (*Stock Keeping Unit*)**: Kode pengenal alfanumerik unik untuk membedakan tiap varian produk secara presisi.
- **Branching (*Percabangan*)**: Struktur kendali logika program (`if`/`switch`) yang memilih satu blok kode untuk dieksekusi berdasarkan terpenuhinya suatu kondisi.
- **Shopping Cart (*Keranjang Belanja*)**: Struktur data penampung sementara untuk menyimpan daftar barang dan jumlah yang ingin dibeli pelanggan sebelum transaksi difinalisasi.
- **Refactoring**: Proses menulis ulang atau memperbaiki struktur kode program (misal: mengganti tipe data `int` menjadi `double`) tanpa mengubah perilaku fungsionalitas eksternal sistem.
- **Subtotal**: Jumlah biaya kotor untuk satu baris item belanjaan tertentu (Harga Bersih dikali Kuantitas) sebelum digabungkan ke total akhir faktur.
- **Floating-Point Truncation**: Kesalahan fatal pembulatan akibat pembagian bilangan bulat (misal di C++/Java: `5 / 100 = 0`, sehingga diskon bernilai 0 jika tidak memakai `double`).

---

## 8. Contoh Target Output Akhir (3 Item Belanjaan di Keranjang)
Berikut adalah simulasi tampilan konsol terminal yang harus dihasilkan oleh program hasil modifikasi Anda:

```text
=== [BAHASA] DATA BARANG WARUNG MAKMUR JAYA ===
1. [B01] Beras (Maknyuss)        - Rp 75000 / Karung  [Diskon Promo: 5%]
2. [B02] Gula Pasir (Gulaku)     - Rp 18000 / Bungkus [Diskon Promo: 0%]
3. [B03] Telur Ayam (Kiloan)     - Rp 28000 / Kg      [Diskon Promo: 10%]
4. [B04] Telur Ayam (Eceran)     - Rp 2000  / Butir   [Diskon Promo: 0%]
5. [B05] Minyak Goreng (Bimoli)  - Rp 35000 / Pouch   [Diskon Promo: 7.5%]
6. [B06] Mie Goreng (Indomie)    - Rp 3000  / Bungkus [Diskon Promo: 0%]
7. [B07] Snack BBQ (Taro)        - Rp 5000  / Pcs     [Diskon Promo: 12%]
======================================================================

======================================================================
                     NOTA TRANSAKSI PEMBELIAN
======================================================================
ITEM 1:
- Kode Barang    : B01
- Nama Barang    : Beras (Maknyuss)
- Harga Satuan   : Rp 75000.0 / Karung
- Diskon Promo   : 5.0% (Hemat Rp 3750.0 per Karung)
- Harga Bersih   : Rp 71250.0
- Jumlah Beli    : 2 Karung
- Subtotal       : Rp 142500.0
----------------------------------------------------------------------
ITEM 2:
- Kode Barang    : B05
- Nama Barang    : Minyak Goreng (Bimoli)
- Harga Satuan   : Rp 35000.0 / Pouch
- Diskon Promo   : 7.5% (Hemat Rp 2625.0 per Pouch)
- Harga Bersih   : Rp 32375.0
- Jumlah Beli    : 3 Pouch
- Subtotal       : Rp 97125.0
----------------------------------------------------------------------
ITEM 3:
- Kode Barang    : B07
- Nama Barang    : Snack BBQ (Taro)
- Harga Satuan   : Rp 5000.0 / Pcs
- Diskon Promo   : 12.0% (Hemat Rp 600.0 per Pcs)
- Harga Bersih   : Rp 4400.0
- Jumlah Beli    : 5 Pcs
- Subtotal       : Rp 22000.0
======================================================================
TOTAL TAGIHAN BELANJA : Rp 261625.0
======================================================================
*(Catatan: Perhatikan bagaimana perhitungan diskon desimal dan subtotal berjalan akurat)*
```

---

## 9. Format Pengumpulan Tugas
Simpan file *source code* hasil modifikasi akhir Anda dengan menambahkan `_NPM` di akhir nama program:
* **Format**: `Program_Kasir_1c_[NPM].[ekstensi]`
* **Contoh C++**: `Program_Kasir_1c_1234567.cpp`
* **Contoh Java**: `Program_Kasir_1c_1234567.java`
* **Contoh C#**: `Program_Kasir_1c_1234567.cs`
* **Contoh Python**: `Program_Kasir_1c_1234567.py`
* **Contoh PHP**: `Program_Kasir_1c_1234567.php`
* **Contoh TypeScript**: `Program_Kasir_1c_1234567.ts`
* **Contoh JavaScript**: `Program_Kasir_1c_1234567.js`
* **Contoh Kotlin**: `Program_Kasir_1c_1234567.kt`
* **Contoh Dart**: `Program_Kasir_1c_1234567.dart`
