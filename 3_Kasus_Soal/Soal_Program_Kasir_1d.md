# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1d (Otomatisasi Keranjang Belanja Dinamis & Validasi Kasir Berbasis Perulangan / Looping)  
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO - Modul Perulangan Tingkat 1  

---

## 1. Latar Belakang Cerita
Digitalisasi Warung "Makmur Jaya" telah membawa kemudahan besar bagi Pak Budi. Fitur percabangan kode barang, keranjang multi-item statis, hingga pilihan metode pembayaran pada seri Versi 1c telah berhasil menggantikan pencatatan buku kas manual. Namun, seiring bertambahnya popularitas warung di kalangan warga perumahan dan mahasiswa kampus, sebuah masalah operasional baru yang jauh lebih mendasar muncul di meja kasir.

Sore itu, antrean pelanggan mengular hingga ke luar pintu warung. Beberapa pembeli berbelanja dalam jumlah banyak: ada yang memborong 4 macam makanan instan, 3 macam minuman, ditambah berbagai bumbu dapur. Pak Budi menarik napas panjang dan berbisik kepada Anda di sela-sela melayani pembeli:

> *"Mas/Mbak Software Engineer, sistem kasir kita di Versi 1c kemarin kan masih pakai 'Slot Belanja Manual' ya? Kalau pembeli cuma belanja 2 barang (Slot 1 dan Slot 2), kasir masih bisa menanganinya. Tapi coba lihat antrean sekarang! Ada ibu-ibu yang beli 5 jenis barang, bahkan ada mahasiswa kos yang beli 8 jenis barang sekaligus untuk stok mingguan.*
>
> *Masa kita harus bikin variabel baru `slot3`, `slot4`, `slot5` sampai `slot10` di dalam kode program dengan ribuan baris copy-paste logika pencarian yang sama? Selain capek ngetiknya, kalau ada pelanggan yang belanja 11 barang, sistem kita langsung macet tidak muat!*
>
> *Ditambah lagi saat pembayaran tunai: kemarin ada anak kos yang total belanjanya Rp 45.000, tapi uang di dompetnya cuma ada Rp 20.000. Kasir kita harus menunggu dia merogoh kantong atau transfer kekurangannya. Bisa tidak kasir kita punya mekanisme cerdas: **program otomatis mengulang meminta pembayaran selama uang yang diserahkan masih kurang**, dan **seluruh keranjang belanja dicetak otomatis secara rapi tanpa batasan slot manual**?"*

Sebagai calon insinyur perangkat lunak (*Software Engineer*), Anda tersenyum karena Anda tahu bahwa ini adalah saat yang paling tepat untuk memperkenalkan salah satu pilar fundamental logika komputasi: **Struktur Perulangan (*Looping: for & while*)**.

---

## 2. Analisis Kebutuhan Sistem
Berdasarkan kendala operasional Pak Budi, sistem kasir Versi 1d dirancang untuk memenuhi kebutuhan sistem berikut:
1. **Otomatisasi Pencetakan Etalase Master Produk (`for` loop)**:
   - Sistem mencetak seluruh daftar barang yang tersedia di etalase secara dinamis dari baris pertama hingga baris terakhir matriks inventaris tanpa menulis perintah cetak satu per satu.
2. **Keranjang Belanja Dinamis Jamak (`for` loop / array transaksi)**:
   - Menggantikan alokasi slot variabel manual (`slot1`, `slot2`) dengan struktur array/list transaksi yang diproses secara otomatis melalui iterasi perulangan.
   - Program menghitung Subtotal tiap item: $\text{Subtotal}_i = \text{Qty}_i \times \text{Harga Satuan}_i$.
   - Akumulasi total belanja kotor: $\text{Total Belanja Kotor} = \sum_{i=1}^{n} \text{Subtotal}_i$.
3. **Otomatisasi Pencetakan Struk Belanja (`for` loop)**:
   - Rincian belanjaan konsumen dicetak baris demi baris secara otomatis melalui mekanisme perulangan indeks.
4. **Skema Diskon Total Belanja / Voucher Hemat**:
   - Jika $\text{Total Belanja Kotor} \ge \text{Rp } 100.000$, konsumen mendapatkan Diskon Belanja 5% (atau voucher khusus).
5. **Validasi Pelunasan Pembayaran Kasir (`while` loop)**:
   - Selama uang pembayaran yang diserahkan konsumen masih kurang ($\text{uangBayar} < \text{totalTagihan}$), program akan terus melakukan perulangan peringatan dan meminta tambahan pembayaran hingga uang mencukupi.
6. **Perhitungan Uang Kembalian**:
   $$\text{Uang Kembalian} = \text{Total Uang Bayar} - \text{Total Tagihan Akhir}$$
7. **Watermarking Identitas Mahasiswa (Anti-Kecurangan)**:
   - Menampilkan Kelas, NPM, dan Nama Lengkap pada Header (awal) dan Footer (akhir) output program.

---

## 3. Roadmap Pengembangan Program Kasir
* **Versi 1a**: Variabel Dasar Tunggal Sekuensial. *(Selesai)*
* **Versi 1b**: Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11 - 1c13**: Percabangan Kode SKU (Kaku, Normalisasi, Validasi Format). *(Selesai)*
* **Versi 1c20**: Pemilihan Cepat via Nomor Menu Angka (`switch-case`). *(Selesai)*
* **Versi 1c30**: Keranjang Belanja Multi-Item Statis & Subtotal. *(Selesai)*
* **Versi 1c40**: Metode Pembayaran (`switch`), Biaya Admin, & Diskon Belanja. *(Selesai)*
* **Versi 1d**: **Otomatisasi Keranjang Dinamis & Validasi Kasir Berbasis Perulangan (`for` & `while`).** *(Fokus Dokumen Ini)*
* **Versi 2a**: Modularisasi Fungsi & Prosedur (Menghilangkan Duplikasi Kode Transaksi).
* **Versi 2b**: Operasi Berkas (File I/O) & Persistensi Data (File-Based Database membaca `barang.csv` dan menulis log `transaksi.csv`).
* **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni (`Class Barang`, `Class Transaksi`, `Class Kasir`).
* **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO).
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus & Esensi Materi Versi 1d

```mermaid
flowchart TD
    Start([Mulai Program Kasir Seri 1d]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>katalogBarang: Matriks Master<br/>keranjangBelanja: Array Transaksi Dinamis<br/>totalKotor, diskon, totalAkhir, uangBayar, kembalian: Int"}}
    PrepData --> PrintHeader[/"Cetak Header & Biodata Mahasiswa"/]
    
    PrintHeader --> LoopEtalase[/"FOR LOOP: Telusuri & Cetak Seluruh Katalog Produk"/]
    LoopEtalase --> LoopInputCart[/"FOR / WHILE LOOP: Input Barang Belanja Dinamis & Hitung Subtotal"/]
    LoopInputCart --> CalcDiskon["Evaluasi Diskon Belanja Total (if-else)"]
    
    CalcDiskon --> InputBayar[/"Input Uang Pembayaran Tunai"/]
    InputBayar --> LoopBayar{"WHILE LOOP: Apakah Uang Bayar Kurang?<br>(uangBayar < totalAkhir)"}
    LoopBayar -- "Ya (Kurang)" --> WarnBayar[/"Peringatan: Uang Kurang & Minta Tambahan"/] --> LoopBayar
    
    LoopBayar -- "Tidak (Cukup)" --> HitungKembalian["Hitung Kembalian = uangBayar - totalAkhir"]
    HitungKembalian --> LoopStruk[/"FOR LOOP: Cetak Struk Belanja Baris demi Baris"/]
    LoopStruk --> PrintFooter[/"Cetak Ringkasan Finansial & Footer Biodata Mahasiswa"/]
    PrintFooter --> End([Selesai])
```

### Mengapa Menggunakan Kombinasi `for` dan `while`?
1. **Perulangan `for` (*Counted Loop*)**: Digunakan saat jumlah perulangan sudah diketahui secara pasti sejak awal. Contoh: mencetak 3 (atau 7) baris master barang, dan memproses array daftar belanjaan yang memiliki panjang tertentu.
2. **Perulangan `while` (*Uncounted / Conditional Loop*)**: Digunakan saat kita tidak bisa memastikan berapa kali perulangan akan terjadi, karena perulangan bergantung pada terpenuhinya suatu kondisi logika saat runtime. Contoh: meminta tambahan uang dari konsumen selama uang yang diserahkan belum mencukupi tagihan belanja.

---

## 5. Master Data Inventaris (20 Item Warung Makmur Jaya)

| No | Kode | Nama Barang | Merk | Kategori | Satuan | Ukuran* | Harga (Rp) | Stok* |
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

*\* Catatan: Kolom Ukuran dan Stok sengaja dihilangkan pada program contoh dosen dan wajib dilengkapi oleh mahasiswa pada lembar penugasan di bawah.*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)
> [!IMPORTANT]
> **Seluruh instruksi pengerjaan latihan, modifikasi kode, dan ketentuan penilaian terpusat 100% pada bagian ini.** Mahasiswa tidak perlu mencari instruksi tambahan di bagian dokumen lain.

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada kode percontohan yang disediakan dosen/asisten, sistem telah mengimplementasikan:
1. Master inventaris dasar berisi **3 produk** etalase (`B001`, `B002`, `B003`).
2. Perulangan `for` sederhana untuk mencetak etalase produk.
3. Keranjang belanja dinamis dasar menampung **2 transaksi barang** yang diproses menggunakan perulangan `for`.
4. Perhitungan diskon standar 5% jika total belanja $\ge$ Rp 100.000.
5. Struktur simulasi validasi `while` loop untuk mendemonstrasikan kasus ketika uang bayar pertama kurang, lalu dilakukan penambahan uang pembayaran hingga lunas.
6. Template variabel identitas diri mahasiswa pada output Header dan Footer.

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa (*The Missing Code Method*)
Mahasiswa **WAJIB** melakukan modifikasi dan melengkapi program contoh dengan ketentuan berikut:

1. **Perbesar Matriks Master Inventaris (Minimal 7 Produk)**:
   - Perluas kapasitas baris matriks inventaris dari 3 produk menjadi **minimal 7 produk** (disarankan memasukkan seluruh 20 produk dari tabel master inventaris pada Bab 5).
2. **Lengkapi Kolom Ukuran dan Stok (Missing Attributes)**:
   - Tambahkan kolom **Ukuran** (bertipe String) dan kolom **Stok** (bertipe Integer) ke dalam data inventaris.
   - Mengapa atribut ini dihilangkan pada contoh? Agar mahasiswa berlatih mengelola matriks multi-kolom dan memetakan indeks kolom secara mandiri!
3. **Perluas Transaksi Keranjang Belanja Menjadi Minimal 4 Macam Barang**:
   - Ubah array daftar belanja konsumen agar menampung **minimal 4 jenis barang yang berbeda** (misal: Beras, Mie Goreng, Minyak Goreng, dan Teh Pucuk).
   - Pastikan seluruh 4 barang tersebut diproses secara otomatis melalui **perulangan `for`**, BUKAN dengan menambah variabel slot manual!
4. **Implementasikan Validasi Pembayaran Interaktif / Simulatif (`while` loop)**:
   - Terapkan perulangan `while (uangBayar < totalTagihanAkhir)`:
     * Jika uang bayar kurang, cetak: `"Peringatan: Uang Pembayaran Kurang sebesar Rp [kekurangan]!"`.
     * Lakukan iterasi simulasi penambahan uang bayar hingga total uang yang diserahkan memenuhi atau melebihi tagihan belanja.
5. **Implementasikan Skema Diskon Bertingkat (*Tiered Discount*)**:
   - Jika Total Belanja $\ge$ Rp 200.000 $\rightarrow$ Diskon **10%**.
   - Jika Total Belanja $\ge$ Rp 100.000 $\rightarrow$ Diskon **5%**.
   - Jika Total Belanja $<$ Rp 100.000 $\rightarrow$ Diskon **0% (Tidak Ada Diskon)**.
6. **Cetak Kolom Ukuran dan Stok pada Rincian Struk Belanja**:
   - Saat struk belanja dicetak menggunakan `for` loop, tampilkan atribut Ukuran produk berdampingan dengan Nama Produk, dan tampilkan Sisa Stok barang.

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking Wajib - Aturan 12)
Setiap mahasiswa **WAJIB** menampilkan data dirinya pada tampilan terminal output:
1. **Bagian Awal (Header Program)**:
   Ditampilkan paling awal sebelum etalase atau transaksi dimulai:
   ```text
   ==================================================================
   === [BAHASA] SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 1D - LOOP) ===
   ==================================================================
   IDENTITAS KASIR / PENGEMBANG:
   - Nama  : [Nama Lengkap Mahasiswa]
   - NPM   : [Nomor Pokok Mahasiswa]
   - Kelas : [Kelas Mahasiswa, contoh: PBO - IF 3A]
   ==================================================================
   ```
2. **Bagian Akhir (Footer Program)**:
   Ditampilkan di baris penutup setelah struk belanja selesai dicetak:
   ```text
   ==================================================================
   Terima kasih telah berbelanja di Warung Makmur Jaya!
   Program selesai dieksekusi oleh: [Nama Lengkap] ([NPM]) - Kelas: [Kelas]
   ==================================================================
   ```

---

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File Jawaban
Untuk mencegah plagiarisme dan mempermudah verifikasi:
1. **Variabel Baru Wajib Diberi Akhiran `_NPM` Anda**:
   Setiap variabel baru yang Anda deklarasikan (seperti penampung transaksi tambahan, variabel loop counter baru, variabel akumulator) wajib memiliki suffix NPM Anda (Contoh: `jumlahItem_123456`, `uangTambahan_123456`, `sisaStok_123456`).
2. **Format Penamaan File Jawaban**:
   File kode program yang dikumpulkan harus dinamai sesuai format:  
   `Program_Kasir_1d_[NPM].[ekstensi]`  
   *Contoh:* `Program_Kasir_1d_1234567.cpp`, `Program_Kasir_1d_1234567.java`, `Program_Kasir_1d_1234567.py`.

---

### E. Batasan Ketat Pengerjaan (Design Constraints)
1. 🚫 **DILARANG MENGGUNAKAN CLASS / OBJECT (PBO MURNI)**:
   Program ini berada pada tahap pemrograman prosedural transisi. Konsep Class `Barang` dan Object baru diajarkan pada **Versi 3a**. Jangan melompat materi!
2. 🚫 **DILARANG MENGGUNAKAN FUNGSI / PROSEDUR KUSTOM (MODULARISASI)**:
   Modularisasi fungsi baru akan dipelajari pada **Versi 2a**. Seluruh kode perulangan ditulis di dalam fungsi utama (`main`).
3. 🚫 **DILARANG MENGGUNAKAN COPY-PASTE SLOT MANUAL**:
   Seluruh pemrosesan keranjang belanja wajib menggunakan struktur perulangan (`for` loop).

---

### F. Checklist Evaluasi Mandiri Mahasiswa
Gunakan tabel ceklis berikut sebelum mengumpulkan tugas Anda:

| No | Kriteria Evaluasi Mandiri | Status |
| :---: | :--- | :---: |
| 1 | Matriks inventaris diperbesar menjadi minimal 7 produk master etalase | [ ] Selesai |
| 2 | Kolom Ukuran (String) dan Stok (Int) telah ditambahkan pada data barang | [ ] Selesai |
| 3 | Keranjang belanja menampung minimal 4 transaksi barang yang berbeda | [ ] Selesai |
| 4 | Pemrosesan keranjang dan cetak struk menggunakan `for` loop otomatis | [ ] Selesai |
| 5 | Terdapat validasi perulangan `while` loop jika uang bayar kurang | [ ] Selesai |
| 6 | Diskon bertingkat (Tiered Discount: 10% dan 5%) terkalkulasi benar | [ ] Selesai |
| 7 | Biodata (Nama, NPM, Kelas) muncul di Header dan Footer terminal | [ ] Selesai |
| 8 | Variabel modifikasi memiliki akhiran `_NPM` | [ ] Selesai |
| 9 | Berkas program dinamai `Program_Kasir_1d_[NPM].[ekstensi]` | [ ] Selesai |

---

## 7. Glosarium Istilah IT
* **Counted Loop (`for`)**: Struktur perulangan yang jumlah iterasinya sudah ditentukan secara pasti melalui inisialisasi counter, batas kondisi, dan langkah penambahan (*step/increment*).
* **Uncounted Loop (`while`)**: Struktur perulangan yang terus berjalan selama suatu kondisi logika bernilai `true`, dan baru berhenti ketika kondisi bernilai `false`.
* **Loop Counter**: Variabel pencatat putaran yang mengontrol berapa kali perulangan telah dieksekusi (biasanya dinamai `i`, `j`, atau `idx`).
* **Accumulator**: Variabel penampung akumulasi nilai yang terus bertambah di setiap putaran perulangan (seperti variabel `totalBelanjaKotor += subtotal`).
* **Infinite Loop (Perulangan Tak Hingga)**: Kondisi bug berbahaya di mana perulangan berjalan selamanya tanpa henti karena kondisi penghenti tidak pernah tercapai.
* **The Missing Code Method**: Metode pembelajaran di mana pengajar sengaja menghilangkan sebagian fitur penting dari contoh program agar mahasiswa berpikir kritis dan menulis kodenya sendiri.

---

## 8. Contoh Target Output Terminal

```text
==================================================================
=== [BAHASA] SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 1D - LOOP) ===
==================================================================
IDENTITAS KASIR / PENGEMBANG:
- Nama  : Budi Santoso
- NPM   : 2026001234
- Kelas : PBO - IF 3A
==================================================================

DAFTAR PRODUK PILIHAN DI ETALASE (OTOMASISASI FOR LOOP):
1. [B001] Beras Maknyuss (Maknyuss) - Ukuran: 5kg - Rp 75000 / Karung (Stok: 10)
2. [B002] Gula Pasir (Gulaku) - Ukuran: 1kg - Rp 18000 / Bungkus (Stok: 20)
3. [B003] Telur Ayam (Kiloan) ((Tanpa Merk)) - Ukuran: 1kg - Rp 28000 / Kg (Stok: 15)
4. [B004] Telur Ayam (Eceran) ((Tanpa Merk)) - Ukuran: 1 Butir - Rp 2000 / Butir (Stok: 200)
5. [B005] Minyak Goreng (Bimoli) - Ukuran: 2L - Rp 35000 / Pouch (Stok: 12)
6. [B006] Mie Goreng (Indomie) - Ukuran: Standar - Rp 3000 / Bungkus (Stok: 40)
7. [B007] Snack BBQ (Taro) - Ukuran: 36g - Rp 5000 / Pcs (Stok: 25)
==================================================================

[MEMULAI TRANSAKSI KERANJANG BELANJA DINAMIS]
Memproses 4 item belanjaan konsumen menggunakan for loop...
-> Item 1: [B001] Beras Maknyuss | Qty: 2 Karung | Subtotal: Rp 150000
-> Item 2: [B006] Mie Goreng     | Qty: 5 Bungkus | Subtotal: Rp 15000
-> Item 3: [B002] Gula Pasir     | Qty: 2 Bungkus | Subtotal: Rp 36000
-> Item 4: [B005] Minyak Goreng  | Qty: 1 Pouch   | Subtotal: Rp 35000
------------------------------------------------------------------
TOTAL BELANJA KOTOR           : Rp 236000
POTONGAN DISKON TIER 1 (10%)  : -Rp 23600 [Total >= Rp 200.000]
TOTAL SETELAH DISKON          : Rp 212400
BIAYA LAYANAN / ADMIN         : +Rp 0 [Metode: Tunai]
TOTAL TAGIHAN AKHIR           : Rp 212400
==================================================================

[SIMULASI VALIDASI PEMBAYARAN KASIR BERBASIS WHILE LOOP]
Konsumen menyerahkan uang pembayaran pertama: Rp 200000
[PERINGATAN KASIR]: Uang pembayaran kurang sebesar Rp 12400!
Kasir meminta tambahan uang dari konsumen...
Konsumen menyerahkan uang tambahan: Rp 50000
Total uang yang telah diserahkan: Rp 250000
STATUS PEMBAYARAN: LUNAS! Uang pembayaran telah mencukupi tagihan.
==================================================================

==================================================================
            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA          
==================================================================
NO  NAMA BARANG          UKURAN    QTY  SATUAN   HARGA     SUBTOTAL
------------------------------------------------------------------
1.  Beras Maknyuss       5kg       2    Karung   75000     150000
2.  Mie Goreng           Standar   5    Bungkus  3000      15000
3.  Gula Pasir           1kg       2    Bungkus  18000     36000
4.  Minyak Goreng        2L        1    Pouch    35000     35000
------------------------------------------------------------------
TOTAL BELANJA KOTOR           : Rp 236000
POTONGAN DISKON (10%)         : -Rp 23600
TOTAL SETELAH DISKON          : Rp 212400
TOTAL TAGIHAN AKHIR           : Rp 212400
TOTAL UANG DITERIMA           : Rp 250000
UANG KEMBALIAN                : Rp 37600
==================================================================
Terima kasih telah berbelanja di Warung Makmur Jaya!
Program selesai dieksekusi oleh: Budi Santoso (2026001234) - Kelas: PBO - IF 3A
==================================================================
```

---

## 9. Format Pengumpulan Tugas
Simpan berkas hasil pekerjaan Anda dengan format penamaan resmi:
* `Program_Kasir_1d_[NPM].[ekstensi]`  
  *(Contoh: `Program_Kasir_1d_1234567.cpp`, `Program_Kasir_1d_1234567.java`, `Program_Kasir_1d_1234567.py`, `Program_Kasir_1d_1234567.cs`).*
