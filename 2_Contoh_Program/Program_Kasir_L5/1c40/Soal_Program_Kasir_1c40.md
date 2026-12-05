# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja)  
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO - Modul Percabangan Tingkat 6  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Warung "Makmur Jaya" kini semakin ramai dikunjungi warga dan mahasiswa kampus sekitar. Setelah sukses menerapkan sistem keranjang belanja multi-item (*multi-slot*) pada Versi 1c30, Pak Budi kembali mengundang Anda untuk berdiskusi santai sambil menikmati kopi di teras warung. Beliau menceritakan beberapa dinamika baru di meja kasir:

> *"Mas/Mbak, sekarang pelanggan kita belanjaannya makin banyak. Ada ibu-ibu arisan yang belanja sembako sampai ratusan ribu rupiah. Sebagai apresiasi pelanggan setia, saya ingin memberikan **Diskon Belanja 5%** untuk siapa saja yang total belanjanya mencapai **Rp 100.000 atau lebih**.*
>
> *Selain itu, zaman sekarang banyak anak muda yang tidak bawa uang tunai dompet. Mereka bayar pakai **QRIS** lewat dompet digital, atau pakai **Transfer Bank**. Tapi pihak penyedia layanan mengenakan biaya administrasi (misal QRIS kena biaya layanan Rp 1.000, Transfer Bank kena biaya admin Rp 2.500). Kalau kasir harus menghitung diskon dan biaya admin ini pakai kalkulator manual, kasirnya sering salah pencet dan antrean jadi panjang!*
>
> *Bisa tidak sistem kasir kita mengotomatiskan: hitung diskon belanja, beri pilihan menu metode pembayaran (Tunai / QRIS / Transfer), tambahkan biaya admin jika non-tunai, dan hitung uang kembalian pembeli?"*

Sebagai Software Engineer, Anda menyanggupi tantangan ini dengan merancang **Versi 1c40**: sebuah sistem kasir lengkap yang memadukan **Percabangan Kondisi Diskon (`if-else`)**, **Percabangan Metode Pembayaran Multi-Arah (`switch-case`)**, **Aritmetika Finansial (Diskon, Biaya Admin, Grand Total, Uang Kembalian)**, serta **Watermarking Identitas Mahasiswa**.

---

## 2. Analisis Kebutuhan Sistem
Berdasarkan kebutuhan bisnis Warung Makmur Jaya, sistem Versi 1c40 harus memiliki kemampuan:
1. **Menghitung Total Belanja Kotor (*Subtotal Aggregation*)**:
   $$\text{Total Belanja} = \text{Subtotal Slot 1} + \text{Subtotal Slot 2} + \dots + \text{Subtotal Slot } n$$
2. **Kalkulasi Diskon Belanja Otomatis**:
   - Jika $\text{Total Belanja} \ge 100.000$, maka dapat Diskon 5%:
     $$\text{Diskon} = 0.05 \times \text{Total Belanja}$$
   - Jika di bawah ambang batas, $\text{Diskon} = 0$.
   - $\text{Total Setelah Diskon} = \text{Total Belanja} - \text{Diskon}$.
3. **Pemilihan Metode Pembayaran (`switch-case`)**:
   - Kasir memilih kode angka metode pembayaran:
     * `1` : **Tunai (Cash)** $\rightarrow$ Biaya Layanan = Rp 0.
     * `2` : **QRIS (Dompet Digital)** $\rightarrow$ Biaya Layanan = Rp 1.000.
     * `3` : **Transfer Bank** $\rightarrow$ Biaya Layanan = Rp 2.500.
     * `4` : **Kartu Debit** $\rightarrow$ Biaya Layanan = Rp 3.500.
     * `default`: Metode pembayaran tidak valid / ditolak.
4. **Kalkulasi Total Akhir Tagihan (*Grand Total*)**:
   $$\text{Total Bayar Akhir} = \text{Total Setelah Diskon} + \text{Biaya Layanan}$$
5. **Kalkulasi Uang Kembalian**:
   $$\text{Kembalian} = \text{Uang Diterima} - \text{Total Bayar Akhir}$$
   *(Jika Uang Diterima < Total Bayar Akhir, sistem mencetak peringatan: Uang Pembayaran Kurang!)*
6. **Watermarking Identitas Mahasiswa**:
   Menampilkan Nama Lengkap, NPM, dan Kelas pada Header (awal) dan Footer (akhir) output terminal.

---

## 3. Roadmap Pengembangan Program Kasir
* **Versi 1a**: Variabel Dasar Tunggal Sekuensial. *(Selesai)*
* **Versi 1b**: Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11**: Percabangan Kaku (*Strict Case-Sensitive*) Kode SKU. *(Selesai)*
* **Versi 1c12**: Normalisasi Huruf (*Case-Insensitive Normalization*). *(Selesai)*
* **Versi 1c13**: Validasi Format Panjang Karakter (*Pre-Condition Validation*). *(Selesai)*
* **Versi 1c20**: Pemilihan Cepat via Nomor Menu Angka (`switch - case - break - default`). *(Selesai)*
* **Versi 1c30**: Keranjang Belanja Multi-Item Statis & Perhitungan Subtotal. *(Selesai)*
* **Versi 1c40**: **Metode Pembayaran (`switch`), Biaya Admin, & Diskon Belanja.** *(Fokus Dokumen Ini)*
* **Versi 1d**: Perulangan (*Looping: for/while*) untuk Otomatisasi Keranjang Dinamis & Struk.
* **Versi 2a**: Modularisasi Fungsi & Prosedur.
* **Versi 2b**: Operasi Berkas (File I/O) & Persistensi Data (File-Based Database membaca `barang.csv` dan log `transaksi.csv`).
* **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni (`Class Barang`, `Class Transaksi`, `Class Kasir`).
* **Versi 3b**: PBO Data Persistence (Repository Pattern).
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c40

```mermaid
flowchart TD
    Start([Mulai Program Kasir 1c40]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>barangTeks[3][5]: String<br/>barangAngka[3][1]: Int<br/>pilihanKode1, pilihanKode2: String<br/>qty1, qty2, subtotal1, subtotal2: Int<br/>totalKotor, nominalDiskon, totalSetelahDiskon: Int<br/>persenDiskon: Double<br/>metodePembayaran, biayaAdmin, grandTotal, uangBayar, kembalian: Int"}}
    PrepData --> PrintHeader[/"Cetak Header & Biodata Mahasiswa"/]
    
    PrintHeader --> ShowKatalog[/"Tampilkan Katalog 3 Produk Manual"/]
    ShowKatalog --> InputSlot1[/"Input Slot 1: Kode Barang & Qty"/]
    InputSlot1 --> LookupSlot1["Pencocokan Data & Hitung subtotal1 = harga1 * qty1"]
    
    LookupSlot1 --> InputSlot2[/"Input Slot 2: Kode Barang & Qty"/]
    InputSlot2 --> LookupSlot2["Pencocokan Data & Hitung subtotal2 = harga2 * qty2"]
    
    LookupSlot2 --> CalcTotalKotor["totalKotor = subtotal1 + subtotal2"]
    CalcTotalKotor --> CheckDiskon{"totalKotor >= 100000?"}
    CheckDiskon -- Ya --> SetDiskon5["persenDiskon = 0.05<br/>nominalDiskon = totalKotor * 0.05"]
    CheckDiskon -- Tidak --> SetDiskon0["persenDiskon = 0.0<br/>nominalDiskon = 0"]
    
    SetDiskon5 --> CalcSetelahDiskon["totalSetelahDiskon = totalKotor - nominalDiskon"]
    SetDiskon0 --> CalcSetelahDiskon
    
    CalcSetelahDiskon --> InputMetode[/"Input Pilihan Metode Pembayaran:<br/>1. Tunai, 2. QRIS, 3. Transfer"/]
    InputMetode --> SwitchMetode{"Pilihan Metode?"}
    SwitchMetode -- "1 (Tunai)" --> SetTunai["namaMetode = 'Tunai'<br/>biayaAdmin = 0"]
    SwitchMetode -- "2 (QRIS)" --> SetQRIS["namaMetode = 'QRIS'<br/>biayaAdmin = 1000"]
    SwitchMetode -- "3 (Transfer)" --> SetTransfer["namaMetode = 'Transfer Bank'<br/>biayaAdmin = 2500"]
    SwitchMetode -- Lainnya --> SetDefault["namaMetode = 'Tunai (Default)'<br/>biayaAdmin = 0"]
    
    SetTunai --> CalcGrandTotal["grandTotal = totalSetelahDiskon + biayaAdmin"]
    SetQRIS --> CalcGrandTotal
    SetTransfer --> CalcGrandTotal
    SetDefault --> CalcGrandTotal
    
    CalcGrandTotal --> InputBayar[/"Input Uang Pembayaran Tunai/Nominal"/]
    InputBayar --> CheckBayar{"uangBayar >= grandTotal?"}
    CheckBayar -- Ya --> CalcKembalian["kembalian = uangBayar - grandTotal"]
    CheckBayar -- Tidak --> WarnKurang[/"Peringatan: Uang Kurang!"/] --> CalcKembalian
    
    CalcKembalian --> PrintStruk[/"Cetak Struk Transaksi Lengkap<br/>Rincian Item, Diskon, Biaya Admin, Kembalian<br/>& Footer Biodata Mahasiswa"/]
    PrintStruk --> End([Selesai])
```

* **Fitur yang Dikerjakan**:
  - Alokasi slot statis multi-item.
  - Percabangan kondisional `if-else` untuk diskon bertingkat.
  - Percabangan multi-arah `switch-case` untuk opsi metode pembayaran dan penentuan biaya admin.
  - Perhitungan aritmetika persentase `double` dan konversi ke integer rupiah.
  - Perhitungan uang kembalian dan validasi uang kurang.
  - Identitas mahasiswa (Kelas, NPM, Nama) di awal dan akhir output.
* **Fitur yang Belum Dikerjakan**:
  - Belum ada perulangan otomatis keranjang belanja (baru hadir di Versi 1d).
  - Belum ada modularisasi fungsi/prosedur (baru hadir di Versi 2a).
* **Tujuan Edukasi**:
  - Mahasiswa memahami perpaduan struktur kendali: kapan menggunakan `if-else` (untuk evaluasi rentang nilai berkelanjutan/range) dan kapan menggunakan `switch-case` (untuk opsi diskrit bernomor).
  - Mahasiswa memahami penanganan tipe data numerik campuran (`int` dan `double`) dalam transaksi finansial.

### Pseudocode Algoritma Formal Versi 1c40:
```text
ALGORITMA Program_Kasir_1c40
{ Pengelolaan transaksi belanja multi-item statis, diskon belanja (if-else), metode pembayaran & biaya admin (switch-case), serta perhitungan kembalian tanpa looping }

DEKLARASI:
    KONSTANTA JUMLAH_BARANG = 3 : integer
    barangTeks   : array [0..JUMLAH_BARANG-1][0..4] of string
    barangAngka  : array [0..JUMLAH_BARANG-1][0..0] of integer

    // Variabel Transaksi Slot 1 & 2
    pilihanKode1, pilihanKode2 : string
    qty1, qty2                 : integer
    nama1, merk1, satuan1      : string
    nama2, merk2, satuan2      : string
    harga1, harga2             : integer
    subtotal1, subtotal2       : integer

    // Variabel Finansial & Pembayaran
    totalBelanjaKotor  : integer
    persenDiskon       : real
    nominalDiskon      : integer
    totalSetelahDiskon : integer
    metodePembayaran   : integer
    namaMetode         : string
    biayaAdmin         : integer
    totalTagihanAkhir  : integer
    uangBayar          : integer
    uangKembalian      : integer

DESKRIPSI:
    // 1. Inisialisasi Matriks Inventaris
    barangTeks[0] <- {"B001", "Beras Maknyuss", "Maknyuss", "Sembako", "Karung"}
    barangTeks[1] <- {"B002", "Gula Pasir", "Gulaku", "Sembako", "Bungkus"}
    barangTeks[2] <- {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako", "Kg"}

    barangAngka[0][0] <- 75000
    barangAngka[1][0] <- 18000
    barangAngka[2][0] <- 28000

    // 2. Input & Kalkulasi Slot Belanja 1 & 2
    pilihanKode1 <- "B001"; qty1 <- 2
    nama1 <- barangTeks[0][1]; merk1 <- barangTeks[0][2]; satuan1 <- barangTeks[0][4]; harga1 <- barangAngka[0][0]
    subtotal1 <- qty1 * harga1

    pilihanKode2 <- "B002"; qty2 <- 3
    nama2 <- barangTeks[1][1]; merk2 <- barangTeks[1][2]; satuan2 <- barangTeks[1][4]; harga2 <- barangAngka[1][0]
    subtotal2 <- qty2 * harga2

    totalBelanjaKotor <- subtotal1 + subtotal2

    // 3. Evaluasi Diskon Belanja (if-else)
    JIKA totalBelanjaKotor >= 100000 MAKA
        persenDiskon <- 0.05
    LAIN
        persenDiskon <- 0.0
    AKHIR JIKA
    nominalDiskon <- BULATKAN(totalBelanjaKotor * persenDiskon)
    totalSetelahDiskon <- totalBelanjaKotor - nominalDiskon

    // 4. Pemilihan Metode Pembayaran & Biaya Admin (switch-case)
    INPUT(metodePembayaran)
    PILIH (metodePembayaran)
        KASUS 1:
            namaMetode <- "Tunai (Cash)"
            biayaAdmin <- 0
            BERHENTI
        KASUS 2:
            namaMetode <- "QRIS (Dompet Digital)"
            biayaAdmin <- 1000
            BERHENTI
        KASUS 3:
            namaMetode <- "Transfer Bank"
            biayaAdmin <- 2500
            BERHENTI
        KASUS 4:
            namaMetode <- "Kartu Debit"
            biayaAdmin <- 3500
            BERHENTI
        LAINNYA:
            namaMetode <- "Metode Tidak Valid"
            biayaAdmin <- 0
            BERHENTI
    AKHIR PILIH

    // 5. Akumulasi Grand Total & Kembalian
    totalTagihanAkhir <- totalSetelahDiskon + biayaAdmin
    INPUT(uangBayar)
    uangKembalian <- uangBayar - totalTagihanAkhir

    // 6. Cetak Struk Transaksi Lengkap
    OUTPUT("=== STRUK TRANSAKSI WARUNG MAKMUR JAYA ===")
    OUTPUT("1. ", nama1, " x ", qty1, " = Rp ", subtotal1)
    OUTPUT("2. ", nama2, " x ", qty2, " = Rp ", subtotal2)
    OUTPUT("TOTAL BELANJA KOTOR  : Rp ", totalBelanjaKotor)
    OUTPUT("DISKON               : -Rp ", nominalDiskon)
    OUTPUT("TOTAL SETELAH DISKON : Rp ", totalSetelahDiskon)
    OUTPUT("METODE PEMBAYARAN    : ", namaMetode, " (+Rp ", biayaAdmin, ")")
    OUTPUT("TOTAL TAGIHAN AKHIR  : Rp ", totalTagihanAkhir)
    OUTPUT("UANG DITERIMA        : Rp ", uangBayar)
    OUTPUT("UANG KEMBALIAN       : Rp ", uangKembalian)
    OUTPUT("==========================================")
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

*\* Catatan: Kolom Satuan/Kemasan, Ukuran, dan Stok sengaja dihilangkan pada program contoh dosen dan wajib dilengkapi oleh mahasiswa sesuai aturan Missing Code Method.*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

> [!IMPORTANT]
> Seluruh panduan pengerjaan, rincian modifikasi, batasan teknis, dan instrumen penilaian tugas mahasiswa terpusat secara mutlak pada bab ini. Baca dan pahami setiap poin sebelum menyunting kode!

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada file program contoh `Program_Kasir_1c40` yang disediakan oleh dosen:
1. Program memuat **3 produk master** (`B001`–`B003`) dalam matriks `barangString` (`3 x 4`: `[Kode, Nama, Merk, Kategori]`) dan `barangInt` (`3 x 1`: `[Harga]`), serta mendemonstrasikan keranjang belanja statis **2 slot barang** (`Slot 1` dan `Slot 2`). Atribut **Satuan/Kemasan**, **Ukuran**, dan **Stok** sengaja dihilangkan *(The Missing Code Method)*.
2. Diskon tunggal: jika Total Belanja $\ge$ Rp 100.000, diskon 5%.
3. Metode pembayaran: `1` (Tunai, biaya Rp 0) dan `2` (QRIS, biaya Rp 1.000).
4. Perhitungan kembalian standar (`uangBayar - totalTagihanAkhir`).
5. Pada struk kasir contoh dosen, tercantum nama resmi kasir bertugas: **`Kasir : Rakhmat Dedi G`**.
6. Program contoh dosen masih menggunakan identitas template/placeholder (`namaMahasiswa = "Budi Santoso"`, `npmMahasiswa = "22081010099"`, `kelasMahasiswa = "IF-26-PBO"`) yang wajib diganti oleh mahasiswa dengan identitas asli masing-masing.

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Matriks Inventaris**:
   - Perbesar matriks data inventaris untuk menampung minimal **7 produk** (atau seluruh 20 produk master inventaris).
   - Tambahkan kolom **Satuan/Kemasan** (`string`), **Ukuran** (`string`), dan **Stok** (`integer`).
2. **Perluas Keranjang Belanja Menjadi Minimal 3 Slot Barang**:
   - Tambahkan **Slot Belanja 3** (dan Slot 4 jika diinstruksikan) dengan variabel unik berakhiran `_NPM`.
3. **Tingkatkan Logika Diskon Bertingkat (*Tiered Discount*)**:
   - Modifikasi percabangan diskon menjadi 3 tingkatan:
     * Jika Total Belanja $\ge$ Rp 200.000 $\rightarrow$ Diskon **10%**.
     * Jika Total Belanja $\ge$ Rp 100.000 $\rightarrow$ Diskon **5%**.
     * Di bawah Rp 100.000 $\rightarrow$ Diskon **0%**.
4. **Lengkapi Pilihan Metode Pembayaran (`switch-case`)**:
   - Tambahkan pilihan metode pembayaran berikut:
     * `case 3`: **Transfer Bank** $\rightarrow$ Biaya Layanan = **Rp 2.500**.
     * `case 4`: **Kartu Debit** $\rightarrow$ Biaya Layanan = **Rp 3.500**.
     * `default`: Cetak pesan bahwa metode pembayaran tidak valid, transaksi dibatalkan!
5. **Validasi Uang Pembayaran Kurang**:
   - Berikan percabangan: jika `uangBayar < totalTagihanAkhir`, tampilkan pesan peringatan bahwa uang tidak cukup dan tampilkan kekurangan uangnya!
6. **Ganti Nama Kasir pada Struk**:
   - Modifikasi nama kasir yang tercetak pada struk belanja menjadi **Nama Lengkap Anda Sendiri**.

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C40
   Modul Praktikum: Metode Pembayaran, Biaya Admin, & Diskon Belanja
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
   Beri akhiran `_NPM` Anda pada variabel-variabel baru yang Anda buat (Contoh: `subtotal3_2026001235`, `metodeBayar_2026001235`, `biayaAdmin_2026001235`, `kembalian_2026001235`).
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1c40_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1c40_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1c40_2026001235.java`

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING: for/while*)**.
2. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Matriks inventaris diperbesar menampung minimal 7 produk master? | [ ] Ya |
| 2 | Kolom Satuan, Ukuran, dan Stok berhasil ditambahkan ke matriks? | [ ] Ya |
| 3 | Logika diskon bertingkat (10%, 5%, 0%) berjalan tepat? | [ ] Ya |
| 4 | Seluruh metode pembayaran (Tunai, QRIS, Transfer, Debit) berjalan dengan biaya admin masing-masing? | [ ] Ya |
| 5 | Terdapat validasi peringatan jika uang pembayaran kurang? | [ ] Ya |
| 6 | Nama kasir pada struk telah diganti menjadi nama mahasiswa sendiri? | [ ] Ya |
| 7 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 8 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 9 | File disimpan dengan format `Program_Kasir_1c40_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| **1** | **Tiered Discount** | Skema diskon bertingkat yang besarannya bergantung pada rentang akumulasi total belanja konsumen (misalnya 0%, 5%, dan 10%). |
| **2** | **Service Fee / Admin Fee** | Biaya layanan tambahan yang dikenakan oleh penyedia gerbang pembayaran (*Payment Gateway*) pada transaksi nontunai (QRIS, Transfer Bank, Kartu Debit). |
| **3** | **Floating Point Precision** | Ketelitian representasi angka pecahan (seperti `double` atau `float`) berbasis IEEE 754 dalam operasi perhitungan diskon persentase. |
| **4** | **Type Casting & Rounding** | Pengonversian tipe data dari desimal (`double`) menjadi bilangan bulat (`int`) untuk rupiah setelah dilakukan pembulatan (`round`) agar bebas selisih presisi. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebagai calon *Software Engineer* yang andal, Anda wajib melakukan pengujian mandiri (*self-testing*) menggunakan metodologi *Blackbox Testing* sebelum mengumpulkan tugas kepada dosen. Jalankan seluruh skenario pengujian berikut pada terminal Anda:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Simulasi | Hasil yang Diharapkan | Indikator Keberhasilan |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | **Positive Test** | Transaksi lengkap diskon 10% + QRIS (*Happy Path*) | `totalBelanjaKotor = 204000`, `metodePembayaran = 2` (QRIS, admin Rp 1.000), `uangBayar = 200000`. | Diskon 10% = `Rp 20400`, `totalSetelahDiskon = Rp 183600`, `totalTagihanAkhir = Rp 184600`, `uangKembalian = Rp 15400`. | **PASS** jika seluruh kalkulasi diskon, biaya admin, tagihan akhir, dan kembalian akurat. |
| **TC-02** | **Boundary Test** | Ambang batas diskon bertingkat (`0%`, `5%`, `10%`) | Skenario A: `totalKotor = 99000`<br>Skenario B: `totalKotor = 100000`<br>Skenario C: `totalKotor = 200000` | Skenario A: Diskon `0%` (`Rp 0`)<br>Skenario B: Diskon `5%` (`Rp 5000`)<br>Skenario C: Diskon `10%` (`Rp 20000`) | **PASS** jika setiap batas ambang memicu persentase diskon yang tepat tanpa salah rentang. |
| **TC-03** | **Negative Test** | Metode pembayaran tidak valid (`default` case) | Masukkan `metodePembayaran = 9` (di luar pilihan `1`–`4`). | Alur masuk ke blok `default`, mencetak pesan metode pembayaran tidak valid, dan membatalkan transaksi. | **PASS** jika program tidak memproses pembayaran dengan kode metode ilegal. |
| **TC-04** | **Negative Test** | Validasi uang pembayaran kurang | Masukkan `uangBayar = 150000` saat `totalTagihanAkhir = 184600`. | Percabangan `if (uangBayar < totalTagihanAkhir)` aktif, mencetak peringatan uang tidak cukup beserta kekurangannya (`Rp 34600`). | **PASS** jika program tidak menampilkan kembalian negatif sebagai transaksi sukses. |
| **TC-05** | **Integrity Test** | Watermarking biodata, nama kasir, & variabel `_NPM` | Jalankan program hingga selesai dan periksa kode sumber. | Header & Footer mencetak Kelas, NPM, dan Nama Lengkap mahasiswa; baris `Kasir Bertugas` memuat nama mahasiswa; variabel baru berakhiran `_NPM`. | **PASS** jika identitas asli mahasiswa tampil lengkap di terminal dan aturan `_NPM` terpenuhi. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C40
Modul Praktikum: Metode Pembayaran, Biaya Admin, & Diskon Belanja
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
7. [B007] Snack BBQ (Taro) - Rp 5000 / Pcs
======================================================================

[MEMULAI PENGISIAN KERANJANG BELANJA]
--- Slot Belanja 1 Ditambahkan ---
Item     : [B001] Beras Maknyuss (Maknyuss)
Harga    : Rp 75000 / Karung
Kuantitas: 2 Karung (5 kg)
Subtotal : Rp 150000

--- Slot Belanja 2 Ditambahkan ---
Item     : [B002] Gula Pasir (Gulaku)
Harga    : Rp 18000 / Bungkus
Kuantitas: 3 Bungkus (1 kg)
Subtotal : Rp 54000

======================================================================
            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA          
======================================================================
1. Beras Maknyuss (Maknyuss)
   2 Karung x Rp 75000 	= Rp 150000
2. Gula Pasir (Gulaku)
   3 Bungkus x Rp 18000 	= Rp 54000
----------------------------------------------------------------------
TOTAL BELANJA KOTOR       : Rp 204000
POTONGAN DISKON (10%)     : -Rp 20400 [Diskon Belanja >= Rp 200.000]
TOTAL SETELAH DISKON      : Rp 183600
METODE PEMBAYARAN         : QRIS (Dompet Digital)
BIAYA LAYANAN / ADMIN     : +Rp 1000
----------------------------------------------------------------------
TOTAL TAGIHAN AKHIR       : Rp 184600
UANG DITERIMA             : Rp 200000
UANG KEMBALIAN            : Rp 15400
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
   `Program_Kasir_1c40_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1c40_2026001235.cpp` atau `Program_Kasir_1c40_2026001235.java`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp` atau `.java`), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
