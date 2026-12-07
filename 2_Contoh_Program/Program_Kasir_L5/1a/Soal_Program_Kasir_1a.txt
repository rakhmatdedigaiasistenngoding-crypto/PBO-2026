# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1a
**Tingkat Pembelajaran:** Tingkat Dasar (Pemrograman Prosedural - Variabel Tunggal Sekuensial)

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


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

- **Versi 1a**: Prototype Variabel Dasar Tunggal Sekuensial (Hardcoded, tanpa Array, tanpa Looping).
- **Versi 1b**: Struktur Data Array 1-Dimensi Paralel.
- **Versi 1b1**: Struktur Data Array 2-Dimensi Homogen (Matriks Teks & Angka).
- **Versi 1c**: Percabangan (if / switch) Pemilihan Barang dengan Kode SKU, Keranjang Belanja, dan Diskon.
- **Versi 1d**: Perulangan (looping: for/while) untuk Otomatisasi Etalase & Struk Belanja.
- **Versi 2a**: Modularisasi Fungsi & Prosedur.
- **Versi 2b**: Persistensi Berkas (File I/O).
- **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni (Class & Object).
- **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan: Versi 1a (Prototype Variabel)
**Status**: Dikerjakan saat ini.  
*(Catatan: **Prototype** adalah purwarupa atau model awal sistem untuk menunjukkan konsep dasarnya sebelum dibangun utuh)*

**Tujuan dan Manfaat Versi 1a:**
- **Analitik**: Mampu memetakan informasi dunia nyata menjadi tipe data komputer (String, Int).
- **Sistematik**: Membuktikan memori komputer (variabel) dapat menyimpan data secara **persisten** (datanya tersimpan dan tidak hilang selama program berjalan).

### Diagram Alir (*Flowchart*) Variabel Primitif Sekuensial Versi 1a
```mermaid
flowchart TD
    Start([Mulai Program Kasir 1a]) --> PrepData{{"Deklarasi Variabel Identitas & Primitif Sekuensial:<br/>namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram: String<br/>nama1, merk1, kategori1: String; harga1: Int<br/>nama2, merk2, kategori2: String; harga2: Int<br/>nama3, merk3, kategori3: String; harga3: Int"}}
    PrepData --> PrintHeader[/"Cetak Header Program & Biodata Mahasiswa"/]
    
    PrintHeader --> InitBarang1["Inisialisasi Variabel Barang 1:<br/>nama1='Beras Ramos', merk1='Maknyuss'<br/>kategori1='Sembako', harga1=75000"]
    InitBarang1 --> InitBarang2["Inisialisasi Variabel Barang 2:<br/>nama2='Minyak Goreng', merk2='Bimoli'<br/>kategori2='Sembako', harga2=18000"]
    InitBarang2 --> InitBarang3["Inisialisasi Variabel Barang 3:<br/>nama3='Mie Instan', merk3='Indomie'<br/>kategori3='Makanan', harga3=3000"]
    
    InitBarang3 --> PrintBarang1[/"Cetak Data Barang 1:<br/>nama1, merk1, kategori1, harga1"/]
    PrintBarang1 --> PrintBarang2[/"Cetak Data Barang 2:<br/>nama2, merk2, kategori2, harga2"/]
    PrintBarang2 --> PrintBarang3[/"Cetak Data Barang 3:<br/>nama3, merk3, kategori3, harga3"/]
    
    PrintBarang3 --> PrintFooter[/"Cetak Footer Penutup & Biodata Mahasiswa"/]
    PrintFooter --> End([Selesai])
```

### Pseudocode Algoritma Formal Versi 1a:
```text
ALGORITMA Program_Kasir_1a
{ Prototype dasar penyimpanan & penayangan data barang menggunakan variabel sekuensial primitif }

DEKLARASI:
    namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram : string
    nama1, merk1, kategori1 : string
    harga1 : integer
    nama2, merk2, kategori2 : string
    harga2 : integer
    nama3, merk3, kategori3 : string
    harga3 : integer

DESKRIPSI:
    // Inisialisasi Template Identitas (Aturan 12)
    namaPengembang <- "Rakhmat Dedi G"
    namaMahasiswa  <- "Budi Santoso"
    npmMahasiswa   <- "22081010099"
    kelasMahasiswa <- "IF-26-PBO"
    versiProgram   <- "Versi 1a"

    // Inisialisasi Data Barang 1 (Beras Ramos)
    nama1     <- "Beras Ramos"
    merk1     <- "Maknyuss"
    kategori1 <- "Sembako"
    harga1    <- 75000

    // Inisialisasi Data Barang 2 (Minyak Goreng)
    nama2     <- "Minyak Goreng"
    merk2     <- "Bimoli"
    kategori2 <- "Sembako"
    harga2    <- 18000

    // Inisialisasi Data Barang 3 (Mie Instan)
    nama3     <- "Mie Instan"
    merk3     <- "Indomie"
    kategori3 <- "Makanan"
    harga3    <- 3000

    // Cetak Header, Data Barang, & Footer
    OUTPUT("=== DATA BARANG WARUNG MAKMUR JAYA ===")
    OUTPUT("1. ", nama1, " (", merk1, ") - Kategori: ", kategori1, " - Harga: Rp ", harga1)
    OUTPUT("2. ", nama2, " (", merk2, ") - Kategori: ", kategori2, " - Harga: Rp ", harga2)
    OUTPUT("3. ", nama3, " (", merk3, ") - Kategori: ", kategori3, " - Harga: Rp ", harga3)
    OUTPUT("======================================")
```

---

## 5. Daftar Inventaris Master Warung Makmur Jaya (20 Produk Lengkap)

Berikut adalah daftar lengkap 20 master produk Warung Makmur Jaya yang menjadi acuan standar dan konsisten di seluruh modul praktikum:

| No | Kode SKU | Nama Barang | Merk | Kategori | Harga Satuan | Stok Gudang* | Satuan / Ukuran* |
|:---:|:---:|:---|:---|:---|:---:|:---:|:---|
| 1 | `BRG01` | Beras Ramos | Maknyuss | Sembako | Rp 75.000 | 10 | 5 kg / Karung |
| 2 | `BRG02` | Gula Pasir Putih | Gulaku | Sembako | Rp 18.000 | 20 | 1 kg / Bungkus |
| 3 | `BRG03` | Minyak Goreng Sawit | Bimoli | Sembako | Rp 35.000 | 12 | 2 Liter / Pouch |
| 4 | `BRG04` | Telur Ayam Kiloan | Tanpa Merk | Sembako | Rp 28.000 | 15 | 1 kg / Tray |
| 5 | `BRG05` | Telur Ayam Eceran | Tanpa Merk | Sembako | Rp 2.000 | 200 | 1 Butir |
| 6 | `BRG06` | Mie Goreng Spesial | Indomie | Makanan | Rp 3.500 | 50 | 85 gram / Bungkus |
| 7 | `BRG07` | Mie Kuah Ayam Bawang | Indomie | Makanan | Rp 3.500 | 40 | 75 gram / Bungkus |
| 8 | `BRG08` | Snack BBQ | Taro | Makanan | Rp 5.000 | 25 | 36 gram / Bungkus |
| 9 | `BRG09` | Biskuit Kelapa | Roma | Makanan | Rp 12.000 | 15 | 300 gram / Bungkus |
| 10 | `BRG10` | Roti Tawar Gandum | Sari Roti | Makanan | Rp 18.000 | 10 | 350 gram / Bungkus |
| 11 | `BRG11` | Teh Botol Melati | Teh Pucuk Harum | Minuman | Rp 3.500 | 30 | 350 ml / Botol |
| 12 | `BRG12` | Kopi Hitam Bubuk | Kapal Api | Minuman | Rp 1.500 | 50 | 25 gram / Sachet |
| 13 | `BRG13` | Susu UHT Cokelat | Ultra Milk | Minuman | Rp 6.500 | 40 | 250 ml / Kotak |
| 14 | `BRG14` | Air Mineral | Aqua | Minuman | Rp 4.000 | 48 | 600 ml / Botol |
| 15 | `BRG15` | Teh Celup Melati | Sariwangi | Minuman | Rp 8.000 | 20 | Kotak (Isi 25) |
| 16 | `BRG16` | Sabun Mandi Batang | Lifebuoy | Mandi | Rp 4.500 | 30 | 75 gram / Batang |
| 17 | `BRG17` | Sabun Mandi Cair | Biore | Mandi | Rp 24.000 | 15 | 450 ml / Pouch |
| 18 | `BRG18` | Sampo Anti Ketombe | Clear | Mandi | Rp 14.000 | 20 | 160 ml / Botol |
| 19 | `BRG19` | Pasta Gigi Herbal | Pepsodent | Mandi | Rp 15.000 | 25 | 190 gram / Tube |
| 20 | `BRG20` | Deterjen Bubuk | Rinso | Cuci | Rp 19.500 | 15 | 770 gram / Bungkus |

*\* Catatan: Kolom Stok Gudang dan Satuan / Ukuran sengaja dihilangkan pada program contoh dosen dan wajib Anda lengkapi pada penugasan mandiri (The Missing Code Method).*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

> [!IMPORTANT]
> Seluruh panduan pengerjaan, rincian modifikasi, batasan teknis, dan instrumen penilaian tugas mahasiswa terpusat secara mutlak pada bab ini. Baca dan pahami setiap poin sebelum menyunting kode!

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada berkas program contoh `Program_Kasir_1a` yang disediakan oleh dosen:

| No | Komponen Baseline | Jenis Subprogram/Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
|:---:|:---|:---|:---|:---|
| 1 | **3 Produk Awal** | Variabel Primitif Sekuensial | Memuat **3 barang**: (1) `Beras Ramos` (`Maknyuss`, `Sembako`, `75000`), (2) `Minyak Goreng` (`Bimoli`, `Sembako`, `18000`), dan (3) `Mie Instan` (`Indomie`, `Makanan`, `3000`). | Menunjukkan batas kepraktisan variabel terpisah (`*1`..`*3`) sebelum beralih ke Array. |
| 2 | **4 Atribut Inti** | Variabel `String` & `Int` | Setiap produk hanya menyimpan 4 variabel terpisah (`nama`, `merk`, `kategori`, `harga`). | Melatih pemetaan tipe data teks dan bilangan bulat secara langsung (*hardcode*). |
| 3 | **Atribut yang Di-omit** | *The Missing Code Method* | Atribut **`satuan`**, **`stok`**, dan **`ukuran`** sengaja **dihilangkan / tidak disertakan** pada kode contoh dosen. | Melatih mahasiswa menganalisis tipe data yang tepat untuk atribut pelengkap. |
| 4 | **Template Identitas (Aturan 12)** | 5 Konstanta/Variabel Identitas | Kode contoh dosen sudah menyediakan template konstanta identitas: `namaPengembang` (`"Rakhmat Dedi G"`), `namaMahasiswa` (`"Budi Santoso"`), `npmMahasiswa` (`"22081010099"`), `kelasMahasiswa` (`"IF-26-PBO"`), dan `versiProgram` (`"Versi 1a"`) pada Header & Footer. | Memudahkan mahasiswa langsung mengganti nilai template dengan biodata resmi masing-masing. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Tambahkan 4 Produk Baru dari Tabel Master**:
   - Tambahkan 4 produk baru bebas dari tabel master inventaris No. 4 s/d No. 20 (sehingga total program Anda menampilkan **7 produk**).
   - Pemilihan 4 produk bebas ini juga berfungsi sebagai instrumen verifikasi keaslian karya (mencegah copas antarmahasiswa).
2. **Lengkapi 3 Atribut Variabel yang Hilang (*The Missing Code Method*)**:
   - Deklarasikan variabel untuk menampung **Satuan**, **Stok**, dan **Ukuran** pada ke-7 produk tersebut.
   - Pilihlah tipe data yang tepat (misal: `stok` berupa bilangan bulat `int`/`number`, sedangkan `satuan` dan `ukuran` berupa teks `string`/`str`).
3. **Uji Tampilan Output**:
   - Cetak rincian ke-7 barang tersebut secara sekuensial.
   - Variabel `Stok` dan `Ukuran` HARUS ditampilkan berdampingan langsung dengan `Satuan` (Contoh: `Stok : 10 Karung (Ukuran: 5 kg)`).

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mengganti nilai template identitas (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) dan mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1A
   Modul Praktikum: Variabel Tunggal Sekuensial Primitif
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
   Setiap variabel baru yang Anda deklarasikan (untuk produk ke-4 s/d ke-7 serta variabel Satuan, Stok, dan Ukuran pada ke-7 produk) **WAJIB diberi akhiran `_NPM` Anda**.  
   *Contoh untuk NPM 2026001235:*
   - `satuan1_2026001235`, `stok1_2026001235`, `ukuran1_2026001235`, `nama4_2026001235`, dst.
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1a_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1a_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1a_2026001235.java` *(nama `public class` wajib sama persis dengan nama file)*

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **Dilarang menggunakan Input Interaktif (`cin` / `Scanner` / `input()`)**: Seluruh nilai data di-hardcode di dalam kode program.
2. 🚫 **Dilarang menggunakan Array / List**: Seluruh data harus ditampung dalam variabel tunggal berdiri sendiri.
3. 🚫 **Dilarang menggunakan Perulangan (`for` / `while`)**: Data dicetak satu per satu secara sekuensial.
4. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**: Belum saatnya membuat class custom.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Program memuat total 7 barang (3 barang dosen + 4 barang baru dari tabel master)? | [ ] Ya |
| 2 | Variabel Satuan, Stok, dan Ukuran telah dideklarasikan dan diinisialisasi pada ke-7 barang? | [ ] Ya |
| 3 | Semua variabel baru memiliki akhiran `_NPM`? | [ ] Ya |
| 4 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 5 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 6 | Tidak menggunakan Array, Looping, maupun Class/Object? | [ ] Ya |
| 7 | File disimpan dengan format `Program_Kasir_1a_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
|:--:|:---|:---|
| 1 | **Hardcode** | Menuliskan nilai data secara permanen langsung di dalam kode sumber program, bukan membaca dari input pengguna atau basis data eksternal. |
| 2 | **Inisialisasi** | Proses pemberian nilai awal (*initial value*) pada suatu variabel sesaat setelah atau bersamaan dengan deklarasinya di memori. |
| 3 | **Persisten** | Sifat data yang tersimpan di dalam memori dan tetap terjaga nilainya selama siklus hidup program berjalan. |
| 4 | **Prototype** | Purwarupa perangkat lunak yang dibangun untuk mendemonstrasikan konsep dasar fungsionalitas sebelum sistem final dikembangkan. |
| 5 | **Sekuensial** | Eksekusi alur instruksi komputer yang berjalan lurus secara runtut baris demi baris dari atas ke bawah tanpa lompatan. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebelum mengumpulkan berkas tugas, mahasiswa **wajib** menjalankan pengujian mandiri (*Blackbox Testing*) pada programnya untuk memastikan seluruh spesifikasi terpenuhi tanpa kesalahan sintaks maupun logika:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Kondisi | Hasil yang Diharapkan | Indikator Keberhasilan |
|:---:|:---|:---|:---|:---|:---|
| **UJI-01** | **Positive / Happy Path** | Kompilasi & Eksekusi Sekuensial 7 Barang | Jalankan program hasil modifikasi tanpa input interaktif | Program berjalan lancar dari atas ke bawah (*top-down*) dan mencetak tepat **7 produk** beserta `Nama`, `Merk`, `Kategori`, `Harga`, `Satuan`, `Stok`, dan `Ukuran` tanpa error runtime. | **PASS** jika exit code `0` dan ke-7 produk tampil lengkap berurutan. |
| **UJI-02** | **Positive / Happy Path** | Format Output Terarah (`Stok`, `Satuan`, `Ukuran`) | Amati baris `Stok` pada tiap produk di terminal | Nilai `Stok` (angka `int`) tampil berdampingan dengan `Satuan` dan `Ukuran` (teks `string`), contoh: `Stok : 10 Karung (Ukuran: 5 kg)`. | **PASS** jika format tampilan `Stok`, `Satuan`, dan `Ukuran` selaras pada seluruh 7 produk. |
| **UJI-03** | **Negative / Static Check** | Kepatuhan Batasan Paradigma & Anti-Copas | Inspeksi kode sumber (`*.cpp`/`*.java`/dll.) | Tidak ditemukan `Array`/`List`, perulangan (`for`/`while`/`do-while`), input interaktif (`cin`/`Scanner`/`input`), maupun `class` model custom; seluruh variabel baru berakhiran `_NPM`. | **PASS** jika 0 pelanggaran batasan dan seluruh variabel baru memakai akhiran `_NPM`. |
| **UJI-04** | **Boundary / Data Check** | Validitas Tipe Data & Nilai Batas 7 Barang | Periksa tipe data `harga` & `stok` serta komposisi barang | `harga` dan `stok` bertipe numerik bulat (`int`/`number`) bernilai positif sesuai tabel master; terdiri atas 3 barang baseline dosen + 4 barang tambahan dari No. 4–20. | **PASS** jika tidak ada tipe data tertukar dan jumlah produk tepat 7 item. |
| **UJI-05** | **Integrity / Watermarking Test** | Identitas Mahasiswa pada Header & Footer | Periksa bagian paling awal dan paling akhir output terminal | Template `Budi Santoso`, `22081010099`, dan `IF-26-PBO` telah diganti dengan **Nama Lengkap**, **NPM**, dan **Kelas** mahasiswa sendiri, tercetak utuh di Header dan Footer. | **PASS** jika identitas resmi mahasiswa tampil identik di Header dan Footer serta nama berkas sesuai format `Program_Kasir_1a_[NPM].[ext]`. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1A
Modul Praktikum: Variabel Tunggal Sekuensial Primitif
======================================================================
[IDENTITAS MAHASISWA]
Kelas : TI-2A
NPM   : 2026001235
Nama  : ACHMAD MAULANA
======================================================================

=== DATA BARANG WARUNG MAKMUR JAYA ===

1. Beras Ramos (Maknyuss)
   Kategori : Sembako
   Harga    : Rp 75000 / Karung
   Stok     : 10 Karung (Ukuran: 5 kg)

2. Minyak Goreng (Bimoli)
   Kategori : Sembako
   Harga    : Rp 18000 / Pouch
   Stok     : 12 Pouch (Ukuran: 2 Liter)

3. Mie Instan (Indomie)
   Kategori : Makanan
   Harga    : Rp 3000 / Bungkus
   Stok     : 50 Bungkus (Ukuran: 85 gram)

4. Telur Ayam Kiloan (Tanpa Merk)
   Kategori : Sembako
   Harga    : Rp 28000 / Tray
   Stok     : 15 Tray (Ukuran: 1 kg)

5. Gula Pasir Putih (Gulaku)
   Kategori : Sembako
   Harga    : Rp 18000 / Bungkus
   Stok     : 20 Bungkus (Ukuran: 1 kg)

6. Biskuit Kelapa (Roma)
   Kategori : Makanan
   Harga    : Rp 12000 / Bungkus
   Stok     : 15 Bungkus (Ukuran: 300 gram)

7. Kopi Hitam Bubuk (Kapal Api)
   Kategori : Minuman
   Harga    : Rp 1500 / Sachet
   Stok     : 50 Sachet (Ukuran: 25 gram)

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
   `Program_Kasir_1a_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1a_2026001235.cpp` atau `Program_Kasir_1a_2026001235.java`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp` atau `.java`), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
