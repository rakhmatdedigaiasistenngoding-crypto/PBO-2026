# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1c20 (Percabangan Menu Pilihan Cepat via ID Angka Menggunakan `switch - case - break - default`)
**Tingkat Pembelajaran:** Pemrograman Prosedural Menuju PBO - Modul Percabangan Tingkat 4

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Setelah sistem pemilihan barang via kode SKU 4 digit (Versi 1c1) berjalan stabil di Warung "Makmur Jaya", Pak Budi dan para kasirnya mengadakan evaluasi mingguan. Pak Budi menyampaikan sebuah ide inovatif untuk mempercepat antrean pembeli:
> *"Mas/Mbak, kalau pembeli lagi antre panjang di jam istirahat kuliah, kasir merasa masih butuh waktu beberapa detik untuk mengetik 4 karakter kode B001, B002, dan seterusnya. Padahal di meja kasir kita punya papan akrilik besar yang memajang daftar produk lengkap dengan NOMOR URUT ANGKA (1, 2, 3, sampai 20). Pembeli biasanya tinggal menunjuk: 'Pak, beli nomor 2 satu bungkus!'. Kalau kasir cukup menekan 1 tombol angka (misal angka 2) lalu Enter, transaksinya pasti jauh lebih ngebut! Bisa nggak kita buatkan mode pilihan cepat berbasis nomor menu angka menggunakan percabangan yang paling efisien?"*

Sebagai Software Engineer, Anda langsung mengenali struktur kendali logika yang paling tepat untuk kebutuhan ini:
**Struktur Percabangan `switch - case - break - default`**.

Mengapa struktur `switch` sangat ideal di versi ini?
1. **Nilai Diskrit & Pasti (*Discrete Constant Value*)**: Input kasir berupa bilangan bulat tunggal (Integer: 1, 2, 3, dst.), bukan rentang nilai (*range*) atau kondisi logika majemuk.
2. **Kesesuaian dengan Bahasa C++ Baseline**:
   Pada Versi 1c1, kita tidak bisa menggunakan `switch` karena C++ melarang penggunaan tipe data `std::string` di dalam `switch`. Namun untuk **tipe data bilangan bulat (Integer)**, seluruh 9 bahasa pemrograman—termasuk C++—mendukung `switch` secara native dengan performa eksekusi tabel lompatan (*jump table*) yang sangat cepat di level mesin!

---

## 2. Refleksi Struktur Data: Pemetaan ID Nomor Urut ke Matriks 2D
Di Versi 1c20 ini, kita menghubungkan nomor pilihan kasir (angka `1..20`) dengan indeks baris matriks inventaris (`0..19`):
* Jika kasir memilih **Nomor 1**, data diambil dari baris indeks **0** (`barangString[0]` & `barangInt[0]`).
* Jika kasir memilih **Nomor 2**, data diambil dari baris indeks **1** (`barangString[1]` & `barangInt[1]`).
* Rumus pemetaan koordinat: $\text{indeks baris} = \text{nomor menu} - 1$.

---

## 3. Roadmap Pengembangan Program Kasir
* **Versi 1a**: Variabel Dasar Tunggal Sekuensial. *(Selesai)*
* **Versi 1b**: Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11**: Percabangan Kaku (*Strict Case-Sensitive*) Kode SKU. *(Selesai)*
* **Versi 1c12**: Normalisasi Huruf (*Case-Insensitive Normalization*). *(Selesai)*
* **Versi 1c13**: Validasi Format Panjang Karakter (*Pre-Condition Validation*). *(Selesai)*
* **Versi 1c20**: **Percabangan Menu Pilihan Cepat via ID Angka (`switch - case - break - default`).** *(Fokus Dokumen Ini)*
* **Versi 1c3**: Keranjang Belanja Multi-Item Statis & Subtotal.
* **Versi 1c4**: Metode Pembayaran (`switch`), Biaya Admin, & Diskon Produk.
* **Versi 1d**: Perulangan (*Looping*) untuk Cetak Nota Otomatis.
* **Versi 2a**: Modularisasi Fungsi & Prosedur.
* **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni.
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1c20

```mermaid
flowchart TD
    Start([Mulai Program Kasir 1c20]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>barangTeks[3][5]: String<br/>barangAngka[3][1]: Int<br/>pilihanNomor: Int<br/>namaDipilih, kategoriDipilih: String<br/>hargaDipilih: Int"}}
    PrepData --> PrintHeader[/"Cetak Header & Biodata Mahasiswa"/]
    
    PrintHeader --> ShowMenu[/"Tampilkan Daftar Menu Bernomor:<br/>1. Beras Maknyuss, 2. Gula Pasir, 3. Telur Ayam (Kiloan)"/]
    ShowMenu --> InputNomor[/"Input Nomor Pilihan Produk (pilihanNomor)"/]
    
    InputNomor --> SwitchNomor{"Evaluasi Nilai pilihanNomor<br>(switch-case)"}
    SwitchNomor -- "case 1" --> SetBarang1["Ambil Baris 0: Beras Maknyuss<br/>hargaDipilih = 75000"] --> BreakSwitch["break (Lompat Keluar)"]
    SwitchNomor -- "case 2" --> SetBarang2["Ambil Baris 1: Gula Pasir<br/>hargaDipilih = 18000"] --> BreakSwitch
    SwitchNomor -- "case 3" --> SetBarang3["Ambil Baris 2: Telur Ayam (Kiloan)<br/>hargaDipilih = 28000"] --> BreakSwitch
    SwitchNomor -- default --> SetDefault[/"Peringatan: Nomor Menu Tidak Terdaftar!"/] --> End([Selesai])
    
    BreakSwitch --> PrintStruk[/"Cetak Rincian Produk Terpilih:<br/>Nama, Kategori, Harga Satuan<br/>& Footer Biodata Mahasiswa"/]
    PrintStruk --> End
```

* **Fitur yang Dikerjakan**:
  - Menampilkan daftar menu bernomor urut integer `1` sampai `20`.
  - Menerapkan struktur kendali `switch (pilihanNomor)` dengan empat komponen wajib:
    1. **`switch (ekspresi)`**: Menguji nilai variabel bertipe bilangan bulat.
    2. **`case konstanta:`**: Label pencocokan nilai spesifik.
    3. **`break;`**: Perintah mutlak untuk menghentikan eksekusi dan melompat keluar dari blok `switch`. Tanpa `break`, akan terjadi gejala kebocoran eksekusi (*Fall-Through*)!
    4. **`default:`**: Jalur pengaman otomatis yang dieksekusi jika kasir memasukkan nomor yang tidak ada di daftar menu (misal: mengetik nomor 99).
  - Pembeda sintaks di bahasa non-C++:
    - **C++, Java, C#, PHP, JS, TS, Dart:** Memakai kata kunci `switch`, `case`, `break`, `default`.
    - **Kotlin:** Menggunakan sintaks modern `when (pilihan) { 1 -> ... else -> ... }`.
    - **Python:** Menggunakan struktur `match-case` (Python 3.10+) atau rantai `if-elif-else`.
* **Fitur yang Belum Dikerjakan**:
  - Belum ada perulangan keranjang belanja (baru hadir di 1d).
* **Tujuan Edukasi**:
  - **Analitik**: Mahasiswa mampu membedakan secara kritis:
    * Kapan menggunakan `if-else`: Kondisi boolean kompleks, rentang nilai (misal: `nilai >= 80`), atau komparasi string di C++.
    * Kapan menggunakan `switch-case`: Pilihan menu bernilai konstan diskrit (angka integer / kode menu tetap).
  - **Sistematik**: Memahami bahaya *Fall-Through Bug* jika melupakan pernyataan `break;`.

### Pseudocode Algoritma Formal Versi 1c20:
```text
ALGORITMA Program_Kasir_1c20
{ Pemilihan produk menggunakan nomor urut menu ID integer berbasis struktur switch-case-break-default tanpa looping }

DEKLARASI:
    KONSTANTA JUMLAH_BARANG = 3 : integer
    barangTeks   : array [0..JUMLAH_BARANG-1][0..4] of string
    barangAngka  : array [0..JUMLAH_BARANG-1][0..0] of integer
    pilihanNomor : integer

DESKRIPSI:
    // 1. Inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori, Satuan]
    barangTeks[0] <- {"B001", "Beras Maknyuss", "Maknyuss", "Sembako", "Karung"}
    barangTeks[1] <- {"B002", "Gula Pasir", "Gulaku", "Sembako", "Bungkus"}
    barangTeks[2] <- {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako", "Kg"}

    // 2. Inisialisasi Matriks Angka [Harga]
    barangAngka[0][0] <- 75000
    barangAngka[1][0] <- 18000
    barangAngka[2][0] <- 28000

    // 3. Tampilkan Papan Menu Pilihan Cepat (Nomor 1..3)
    OUTPUT("=== MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===")
    OUTPUT("1. ", barangTeks[0][1], " (", barangTeks[0][2], ") - Rp ", barangAngka[0][0], " / ", barangTeks[0][4])
    OUTPUT("2. ", barangTeks[1][1], " (", barangTeks[1][2], ") - Rp ", barangAngka[1][0], " / ", barangTeks[1][4])
    OUTPUT("3. ", barangTeks[2][1], " (", barangTeks[2][2], ") - Rp ", barangAngka[2][0], " / ", barangTeks[2][4])
    OUTPUT("==============================================")

    // 4. Input Nomor Menu oleh Kasir
    OUTPUT("Pilih Nomor Menu (1-3): ")
    INPUT(pilihanNomor)

    // 5. Struktur Percabangan Switch-Case
    PILIH (pilihanNomor)
        KASUS 1:
            OUTPUT("STATUS: Barang Ditemukan via Switch-Case!")
            OUTPUT("- Nomor Urut : 1")
            OUTPUT("- Kode SKU   : ", barangTeks[0][0])
            OUTPUT("- Nama       : ", barangTeks[0][1], " (", barangTeks[0][2], ")")
            OUTPUT("- Kategori   : ", barangTeks[0][3])
            OUTPUT("- Harga      : Rp ", barangAngka[0][0], " / ", barangTeks[0][4])
            BERHENTI
        KASUS 2:
            OUTPUT("STATUS: Barang Ditemukan via Switch-Case!")
            OUTPUT("- Nomor Urut : 2")
            OUTPUT("- Kode SKU   : ", barangTeks[1][0])
            OUTPUT("- Nama       : ", barangTeks[1][1], " (", barangTeks[1][2], ")")
            OUTPUT("- Kategori   : ", barangTeks[1][3])
            OUTPUT("- Harga      : Rp ", barangAngka[1][0], " / ", barangTeks[1][4])
            BERHENTI
        KASUS 3:
            OUTPUT("STATUS: Barang Ditemukan via Switch-Case!")
            OUTPUT("- Nomor Urut : 3")
            OUTPUT("- Kode SKU   : ", barangTeks[2][0])
            OUTPUT("- Nama       : ", barangTeks[2][1], " (", barangTeks[2][2], ")")
            OUTPUT("- Kategori   : ", barangTeks[2][3])
            OUTPUT("- Harga      : Rp ", barangAngka[2][0], " / ", barangTeks[2][4])
            BERHENTI
        LAINNYA:
            OUTPUT("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!")
            OUTPUT("PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d 3).")
            BERHENTI
    AKHIR PILIH
```

---

## 5. Daftar Inventaris Data (Master Katalog 20 Item Warung Makmur Jaya)

| No / Case | Kode | Nama Barang | Merk | Kategori | Satuan* | Ukuran* | Harga (Rp) | Stok* |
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
Pada file program contoh `Program_Kasir_1c20` yang disediakan oleh dosen:
1. Program mendemonstrasikan matriks inventaris untuk **3 produk pertama** (`B001`–`B003`: `barangString` berukuran `3 x 4` berisi `[Kode, Nama, Merk, Kategori]` dan `barangInt` berukuran `3 x 1` berisi `[Harga]`) pada cabang `case 1`, `case 2`, `case 3` beserta blok `default`.
2. Struktur kendali menggunakan `switch (pilihanNomor)` (atau `when` di Kotlin / `match-case` di Python) dengan `case`, `break`, dan `default`.
3. Atribut **Satuan**, **Ukuran**, dan **Stok** sengaja belum dimasukkan ke dalam matriks *(The Missing Code Method)*.
4. Program contoh dosen masih menggunakan identitas template/placeholder (`namaPengembang = "Rakhmat Dedi G"`, `namaMahasiswa = "Budi Santoso"`, `npmMahasiswa = "22081010099"`, `kelasMahasiswa = "IF-26-PBO"`) yang wajib diganti oleh mahasiswa dengan identitas asli masing-masing.

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Matriks Menampung Data Tambahan**:
   - Perbesar matriks teks dan matriks angka untuk menampung minimal **7 produk** (atau seluruh 20 produk sesuai arahan dosen).
2. **Lengkapi Atribut Satuan, Ukuran, dan Stok (*The Missing Code Method*)**:
   - Tambahkan data Satuan dan Ukuran pada kolom string serta Stok pada kolom integer.
3. **Perluas Blok `switch - case`**:
   - Tambahkan cabang `case` untuk setiap nomor menu baru yang ditambahkan (misal `case 4:` sampai `case 7:`).
   - Pastikan setiap `case` diakhiri dengan pernyataan `break;` untuk mencegah *fall-through bug*.
4. **Wajib Menyediakan Blok `default`**:
   - Blok `default` harus mencetak pesan kesalahan jika kasir memasukkan nomor di luar menu yang terdaftar.
5. **Uji Coba Dua Simulasi**:
   - **Simulasi 1 (Berhasil)**: Masukkan nomor menu valid (misal: nomor `2` atau `5`). Tunjukkan bahwa program mencetak rincian produk yang dipilih beserta Stok dan Ukuran.
   - **Simulasi 2 (Default / Nomor Tidak Terdaftar)**: Masukkan nomor yang salah (misal: nomor `99`). Tunjukkan bahwa blok `default` berjalan dengan benar.

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C20
   Modul Praktikum: Menu Pilihan Cepat via Angka (Switch-Case)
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
   Beri akhiran `_NPM` Anda pada variabel input nomor menu pilihan (Contoh: `pilihanNomor_2026001235`, `noMenu_2026001235`).
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1c20_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1c20_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1c20_2026001235.java`

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGANTI STRUKTUR `switch` MENJADI `if-else`**. Tujuan versi ini adalah menguasai sintaks `switch-case`.
2. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING: for/while*)**.
3. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Matriks diperbesar menampung minimal 7 produk master? | [ ] Ya |
| 2 | Kolom Satuan, Ukuran, dan Stok berhasil ditambahkan ke matriks? | [ ] Ya |
| 3 | Struktur `switch-case` mencakup cabang menu tambahan (`case 4` s/d `7`)? | [ ] Ya |
| 4 | Setiap cabang `case` diakhiri pernyataan `break;`? | [ ] Ya |
| 5 | Blok `default` menangani input di luar jangkauan menu? | [ ] Ya |
| 6 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 7 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 8 | File disimpan dengan format `Program_Kasir_1c20_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| **1** | **Switch-Case** | Struktur kendali percabangan multi-arah yang mengevaluasi nilai suatu variabel diskrit (seperti integer) terhadap daftar konstanta kecocokan (*cases*). |
| **2** | **Break Statement** | Instruksi penghenti yang memaksa alur eksekusi langsung keluar dari blok `switch` atau perulangan terdekat. |
| **3** | **Fall-Through** | Perilaku pada `switch-case` di mana eksekusi kode terus merembes mengeksekusi `case` di bawahnya karena tidak adanya pernyataan `break;`. |
| **4** | **Default Case** | Cabang cadangan pada `switch` (`else ->` di Kotlin / `case _:` di Python) yang otomatis dijalankan apabila tidak ada satu pun nilai `case` yang cocok dengan nilai masukan. |
| **5** | **Jump Table** | Optimasi tingkat rendah pada kompilator di mana pernyataan `switch` integer diterjemahkan menjadi tabel alamat lompatan memori langsung berkecepatan tinggi $O(1)$. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebagai calon *Software Engineer* yang andal, Anda wajib melakukan pengujian mandiri (*self-testing*) menggunakan metodologi *Blackbox Testing* sebelum mengumpulkan tugas kepada dosen. Jalankan seluruh skenario pengujian berikut pada terminal Anda:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Simulasi | Hasil yang Diharapkan | Indikator Keberhasilan |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | **Positive Test** | Pemilihan menu produk baseline (`case 1`–`3`) | Masukkan nomor menu valid dari data awal, misal `pilihanNomor = 2` (`B002` Gula Pasir). | Program masuk ke `case 2`, mencetak Kode SKU `B002`, Nama `Gula Pasir (Gulaku)`, Kategori `Sembako`, Harga `Rp 18000 / Bungkus`, Ukuran `1kg`, dan Stok `20 Bungkus`. | **PASS** jika seluruh rincian produk (termasuk Satuan, Ukuran, dan Stok) tampil akurat dan eksekusi berhenti di `break`. |
| **TC-02** | **Positive Test** | Pemilihan menu produk tambahan (`case 4`–`7+`) | Masukkan nomor menu tambahan, misal `pilihanNomor = 5` (`B005` Minyak Goreng). | Program masuk ke `case 5` (memetakan ke indeks baris `4`), mencetak rincian `B005` Minyak Goreng beserta Satuan, Ukuran, dan Stok dengan tepat. | **PASS** jika indeks baris `nomorMenu - 1` terpeta akurat tanpa *off-by-one error*. |
| **TC-03** | **Negative Test** | Penanganan defensif jalur `default` | Masukkan nomor menu di luar daftar (misal `pilihanNomor = 99`, `0`, atau `-1`). | Program otomatis masuk ke blok `default:` (`else ->` / `case _:`) dan mencetak pesan `[GAGAL] Nomor Menu Tidak Terdaftar!` yang informatif. | **PASS** jika program tidak *crash* dan mencetak pesan kesalahan `default` secara rapi. |
| **TC-04** | **Control Flow Test** | Pencegahan *Fall-Through Bug* (`break;`) | Jalankan simulasi memilih `case 1` atau `case 2`. | Hanya rincian produk yang dipilih yang tercetak; rincian produk pada `case` di bawahnya maupun pesan `default` tidak ikut tercetak. | **PASS** jika tidak ada kebocoran eksekusi ke cabang `case` berikutnya. |
| **TC-05** | **Integrity Test** | Watermarking biodata & variabel `_NPM` | Jalankan program dari awal hingga akhir dan periksa kode sumber. | Header (awal) dan Footer (akhir) terminal mencetak Kelas, NPM, dan Nama Lengkap mahasiswa; variabel pilihan menu memakai akhiran `_NPM`. | **PASS** jika identitas asli mahasiswa tampil lengkap di Header & Footer serta aturan `_NPM` terpenuhi. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1C20
Modul Praktikum: Menu Pilihan Cepat via Angka (Switch-Case)
======================================================================
[IDENTITAS MAHASISWA]
Kelas : TI-2A
NPM   : 2026001235
Nama  : ACHMAD MAULANA
======================================================================

=== [BAHASA] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===
1. Beras Maknyuss (Maknyuss) - Rp 75000 / Karung
2. Gula Pasir (Gulaku) - Rp 18000 / Bungkus
3. Telur Ayam (Kiloan) ((Tanpa Merk)) - Rp 28000 / Kg
4. Telur Ayam (Eceran) ((Tanpa Merk)) - Rp 2000 / Butir
5. Minyak Goreng (Bimoli) - Rp 35000 / Pouch
6. Mie Goreng (Indomie) - Rp 3500 / Bungkus
7. Mie Kuah (Indomie) - Rp 3500 / Bungkus
======================================================================

[SIMULASI 1: Kasir Memilih Nomor Menu 2]
NOMOR MENU DIPILIH : 2
STATUS: Barang Ditemukan via Switch-Case!
RINCIAN PRODUK:
- Nomor Urut : 2
- Kode SKU   : B002
- Nama       : Gula Pasir (Gulaku)
- Kategori   : Sembako
- Harga      : Rp 18000 / Bungkus
- Ukuran     : 1 kg
- Stok       : 20 Bungkus
----------------------------------------------------------------------

[SIMULASI 2: Kasir Memilih Nomor Menu Salah]
NOMOR MENU DIPILIH : 99
STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!
PESAN : Silakan pilih nomor menu yang tersedia pada daftar di atas (1 s.d 7).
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
   `Program_Kasir_1c20_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1c20_2026001235.cpp` atau `Program_Kasir_1c20_2026001235.java`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp`, `.java`, atau bahasa yang ditugaskan), tidak perlu dikompresi (`.zip` / `.rar`).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
