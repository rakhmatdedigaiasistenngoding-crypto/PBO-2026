# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1b (Array / List 1-Dimensi Paralel Tanpa Perulangan)
**Tingkat Pembelajaran:** Tingkat Dasar (Pemrograman Prosedural - Array 1-Dimensi)

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Setelah melihat program Versi 1a, Pak Budi senang karena data barangnya kini tersimpan di komputer. Namun, saat Pak Budi mengintip *source code* yang Anda buat, Pak Budi heran:
> *"Mas/Mbak, kok variabelnya banyak banget ya? Ada `nama1`, `nama2`, `nama3`... Kalau barang saya nanti bertambah jadi 100 jenis, apa tidak pusing bikin variabel berjejer kayak gerbong kereta begitu?"*

Pertanyaan kritis Pak Budi sangat tepat! Sebagai calon Software Engineer, Anda menjelaskan konsep **Array (Larik)**:
*"Tenang Pak Budi, sekarang kita upgrade sistemnya ke Versi 1b. Kita akan satukan variabel-variabel yang sejenis ke dalam satu 'wadah/lemari bersekat' yang disebut **Array**. Setiap barang cukup kita panggil dengan nomor petaknya yang disebut **Indeks**!"*

Namun, karena Pak Budi ingin memahami cara kerja indeks secara perlahan, pada versi ini kita **belum menggunakan perulangan (looping)**. Kita akan mengisi dan memanggil data dari dalam Array satu per satu berdasarkan indeksnya.

---

## 2. Analisis Kebutuhan Sistem
1. **Penyimpanan Terstruktur (Array 1-Dimensi)**: Mengelompokkan data sejenis ke dalam 5 buah struktur Array paralel (*Parallel Arrays*):
   - Array Kode SKU (`kode`)
   - Array Nama Barang (`nama`)
   - Array Merk (`merk`)
   - Array Kategori (`kategori`)
   - Array Harga (`harga`)
   - *(Array Satuan, Stok, dan Ukuran sengaja dikosongkan pada baseline dosen untuk tugas mahasiswa)*
2. **Pengaksesan Melalui Indeks**: Mengisi dan menampilkan nilai elemen array secara berurutan menggunakan nomor indeks `[0]`, `[1]`, `[2]`.
3. **Persiapan Transisi ke Looping**: Menunjukkan pola kode yang seragam sehingga mahasiswa menyadari betapa pentingnya fungsi *Looping* di versi berikutnya.

---

## 3. Roadmap Pengembangan Program Kasir
*(Catatan: **Roadmap** adalah peta jalan rencana jangka panjang pengembangan sistem)*

- **Versi 1a**: Prototype Variabel Dasar Tunggal Sekuensial. *(Selesai)*
- **Versi 1b**: **Penyimpanan Terstruktur menggunakan Array / List 1-Dimensi Paralel (Tanpa Looping).** *(Fokus Saat Ini)*
- **Versi 1b1**: Array 2-Dimensi Homogen (Matriks Teks & Angka) Tanpa Looping.
- **Versi 1c**: Percabangan (if / switch) Pemilihan Barang dengan Kode SKU, Keranjang Belanja, dan Diskon.
- **Versi 1d**: Perulangan (looping: for/while) untuk Otomatisasi Etalase & Struk Belanja.
- **Versi 2a**: Modularisasi Fungsi & Prosedur.
- **Versi 2b**: Persistensi Berkas (File I/O).
- **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni (Class & Object).
- **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1b
* **Status**: Sedang Dikerjakan Saat Ini.
* **Fitur yang Dikerjakan**: Mengubah kumpulan variabel terpisah (`nama1`, `nama2`, dst) menjadi struktur **Array / List** dengan alokasi ukuran tetap.
* **Fitur yang Sengaja BELUM Dikerjakan**:
  - 🚫 **Belum ada Perulangan (*Looping*)**: Menampilkan data masih dilakukan manual baris per baris menggunakan indeks `[0]`, `[1]`, `[2]`.
  - 🚫 **Belum ada Class / Object (PBO)**: Data antar atribut masih dihubungkan secara konseptual lewat indeks yang sama (*Parallel Arrays*).

**Tujuan & Manfaat Versi 1b:**
- **Analitik**: Memahami cara kerja pengalamatan memori berurutan (*contiguous memory*) dan nomor indeks yang selalu dimulai dari `0` (Zero-based Indexing).
- **Sistematik**: Merasakan sensasi *"repetitif/pegal"* saat mengetik pemanggilan array manual `[0], [1], [2]`, sehingga mahasiswa benar-benar menghargai fungsi *Looping* saat nanti diajarkan di Versi 1d.

### Diagram Alir (*Flowchart*) Array 1D Paralel Versi 1b
```mermaid
flowchart TD
    Start([Mulai Program Kasir 1b]) --> PrepData{{"Deklarasi Template Identitas & Array 1D Paralel (JUMLAH_BARANG = 3):<br/>kode[3], nama[3], merk[3], kategori[3]: String<br/>harga[3]: Int"}}
    PrepData --> PrintHeader[/"Cetak Header Program & Biodata Mahasiswa"/]
    
    PrintHeader --> InitIdx0["Inisialisasi Elemen Indeks [0]:<br/>kode[0]='BRG01', nama[0]='Beras Ramos', merk[0]='Maknyuss'<br/>kategori[0]='Sembako', harga[0]=75000"]
    InitIdx0 --> InitIdx1["Inisialisasi Elemen Indeks [1]:<br/>kode[1]='BRG02', nama[1]='Gula Pasir Putih', merk[1]='Gulaku'<br/>kategori[1]='Sembako', harga[1]=18000"]
    InitIdx1 --> InitIdx2["Inisialisasi Elemen Indeks [2]:<br/>kode[2]='BRG06', nama[2]='Mie Instan', merk[2]='Indomie'<br/>kategori[2]='Makanan', harga[2]=3000"]
    
    InitIdx2 --> PrintIdx0[/"Cetak Manual Elemen Indeks [0]:<br/>kode[0], nama[0], merk[0], kategori[0], harga[0]"/]
    PrintIdx0 --> PrintIdx1[/"Cetak Manual Elemen Indeks [1]:<br/>kode[1], nama[1], merk[1], kategori[1], harga[1]"/]
    PrintIdx1 --> PrintIdx2[/"Cetak Manual Elemen Indeks [2]:<br/>kode[2], nama[2], merk[2], kategori[2], harga[2]"/]
    
    PrintIdx2 --> PrintFooter[/"Cetak Footer Penutup & Biodata Mahasiswa"/]
    PrintFooter --> End([Selesai])
```

### Pseudocode Algoritma Formal Versi 1b:
```text
ALGORITMA Program_Kasir_1b
{ Pengelompokan data inventaris menggunakan struktur Array 1-Dimensi Paralel secara sekuensial }

DEKLARASI:
    KONSTANTA JUMLAH_BARANG = 3 : integer
    namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram : string
    kode     : array [0..JUMLAH_BARANG-1] of string
    nama     : array [0..JUMLAH_BARANG-1] of string
    merk     : array [0..JUMLAH_BARANG-1] of string
    kategori : array [0..JUMLAH_BARANG-1] of string
    harga    : array [0..JUMLAH_BARANG-1] of integer

DESKRIPSI:
    // 0. Inisialisasi Template Identitas (Aturan 12)
    namaPengembang <- "Rakhmat Dedi G"
    namaMahasiswa  <- "Budi Santoso"
    npmMahasiswa   <- "22081010099"
    kelasMahasiswa <- "IF-26-PBO"
    versiProgram   <- "Versi 1b"

    // 1. Inisialisasi Elemen Array Indeks 0 (Beras Ramos)
    kode[0]     <- "BRG01"
    nama[0]     <- "Beras Ramos"
    merk[0]     <- "Maknyuss"
    kategori[0] <- "Sembako"
    harga[0]    <- 75000

    // 2. Inisialisasi Elemen Array Indeks 1 (Gula Pasir Putih)
    kode[1]     <- "BRG02"
    nama[1]     <- "Gula Pasir Putih"
    merk[1]     <- "Gulaku"
    kategori[1] <- "Sembako"
    harga[1]    <- 18000

    // 3. Inisialisasi Elemen Array Indeks 2 (Mie Instan)
    kode[2]     <- "BRG06"
    nama[2]     <- "Mie Instan"
    merk[2]     <- "Indomie"
    kategori[2] <- "Makanan"
    harga[2]    <- 3000

    // 4. Cetak Judul Header
    OUTPUT("=== DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===")

    // 5. Cetak Manual Indeks 0
    OUTPUT("1. [", kode[0], "] ", nama[0], " (", merk[0], ")")
    OUTPUT("   Kategori : ", kategori[0])
    OUTPUT("   Harga    : Rp ", harga[0])

    // 6. Cetak Manual Indeks 1
    OUTPUT("2. [", kode[1], "] ", nama[1], " (", merk[1], ")")
    OUTPUT("   Kategori : ", kategori[1])
    OUTPUT("   Harga    : Rp ", harga[1])

    // 7. Cetak Manual Indeks 2
    OUTPUT("3. [", kode[2], "] ", nama[2], " (", merk[2], ")")
    OUTPUT("   Kategori : ", kategori[2])
    OUTPUT("   Harga    : Rp ", harga[2])

    // 8. Cetak Footer Penutup
    OUTPUT("==================================================")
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
Pada berkas contoh program `Program_Kasir_1b` yang disediakan oleh dosen:

| No | Komponen Baseline | Jenis Subprogram/Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
|:---:|:---|:---|:---|:---|
| 1 | **5 Array 1D Paralel** | Array/List `String` & `Int` | Menyiapkan 5 array paralel (`kode`, `nama`, `merk`, `kategori`, `harga`) berkapasitas `JUMLAH_BARANG = 3` (atau `jumlahBarang = 3` di Dart). | Mengenalkan pengelompokan data sejenis dan pengalamatan indeks paralel `[0]..[2]`. |
| 2 | **3 Produk Awal** | Data Hardcoded Indeks `[0]..[2]` | `[0]` `BRG01` `Beras Ramos` (`Maknyuss`, `Sembako`, `75000`); `[1]` `BRG02` `Gula Pasir Putih` (`Gulaku`, `Sembako`, `18000`); `[2]` `BRG06` `Mie Instan` (`Indomie`, `Makanan`, `3000`). | Membatasi kapasitas menjadi 3 produk agar anatomi indeks `0..2` mudah dipahami. |
| 3 | **Atribut yang Di-omit** | *The Missing Code Method* | 3 atribut inventaris yaitu **`satuan`**, **`stok`**, dan **`ukuran`** sengaja **dihilangkan / dikosongkan** pada contoh dosen. | Melatih analisis tipe data untuk membuat array paralel baru secara mandiri. |
| 4 | **Template Identitas (Aturan 12)** | 5 Konstanta/Variabel Identitas | Menyediakan template identitas: `namaPengembang` (`"Rakhmat Dedi G"`), `namaMahasiswa` (`"Budi Santoso"`), `npmMahasiswa` (`"22081010099"`), `kelasMahasiswa` (`"IF-26-PBO"`), dan `versiProgram` (`"Versi 1b"`) pada Header & Footer. | Memudahkan mahasiswa langsung mengisi biodata resmi masing-masing. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Kapasitas Array Menjadi 7 Elemen**:
   - Ubah nilai konstanta `JUMLAH_BARANG` (atau ukuran alokasi array) dari `3` menjadi **kapasitas 7 elemen** (indeks `[0]` s/d `[6]`).
2. **Tambahkan 4 Data Barang Baru dari Tabel Master**:
   - Tambahkan 4 data barang baru bebas dari tabel inventaris master No. 4 s/d No. 20 (selain `BRG06` yang sudah ada di indeks `[2]`) untuk mengisi indeks `[3]`, `[4]`, `[5]`, dan `[6]`.
   - Pemilihan 4 produk bebas ini berfungsi sebagai bukti orisinalitas pengerjaan mandiri.
3. **Deklarasikan 3 Array Baru untuk Satuan, Stok, dan Ukuran (*The Missing Code Method*)**:
   - Buat dan inisialisasi array paralel baru berkapasitas 7 elemen untuk menampung data **Satuan** (tipe string), **Stok** (tipe integer), dan **Ukuran** (tipe string).
4. **Uji Tampilan Output**:
   - Tampilkan rincian data ke-7 barang tersebut secara manual menggunakan nomor indeks masing-masing (`[0]` s/d `[6]`).
   - Variabel `Stok` dan `Ukuran` HARUS dicetak berdampingan langsung dengan `Satuan` (Contoh: `Stok : 10 Karung (Ukuran: 5 kg)`).

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mengganti nilai template identitas (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) dan mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B
   Modul Praktikum: Struktur Data Array 1-Dimensi Paralel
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
   Array baru yang Anda buat untuk Satuan, Stok, dan Ukuran **WAJIB diberi akhiran `_NPM` Anda**.  
   *Contoh untuk NPM 2026001235:*  
   - `satuan_2026001235[7]`, `stok_2026001235[7]`, `ukuran_2026001235[7]`.
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1b_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1b_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1b_2026001235.java` *(nama `public class` wajib sama persis dengan nama file)*

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING*)**: Jangan gunakan `for`, `while`, `do-while`, `forEach`, atau `map`. Tampilkan murni satu per satu secara manual.
2. 🚫 **Dilarang menggunakan Input User (`cin` / `Scanner` / `input()`)**: Seluruh nilai data di-hardcode ke dalam elemen array.
3. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Kapasitas seluruh array telah diperbesar menjadi 7 elemen (`[0]` s/d `[6]`)? | [ ] Ya |
| 2 | Array baru untuk Satuan, Stok, dan Ukuran telah dibuat dengan akhiran `_NPM`? | [ ] Ya |
| 3 | Menampilkan 7 barang lengkap secara manual via indeks tanpa looping? | [ ] Ya |
| 4 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 5 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 6 | Tidak menggunakan Looping maupun Class/Object? | [ ] Ya |
| 7 | File disimpan dengan format `Program_Kasir_1b_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
|:--:|:---|:---|
| 1 | **Array (Larik)** | Struktur data linear yang menyimpan sekumpulan elemen bertipe data sama pada lokasi memori yang berurutan. |
| 2 | **Indeks** | Bilangan bulat yang menunjukkan posisi urutan elemen di dalam array, dimulai dari angka `0` (*Zero-based Indexing*). |
| 3 | **Parallel Arrays** | Pendekatan menghubungkan data satu kesatuan entitas dengan menempatkannya pada nomor indeks yang sama di beberapa array yang berbeda. |
| 4 | **Contiguous Memory** | Alokasi ruang memori fisik RAM yang tersusun berdampingan tanpa jeda untuk elemen-elemen array. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebelum mengumpulkan berkas tugas, mahasiswa **wajib** menjalankan pengujian mandiri (*Blackbox Testing*) pada programnya untuk memastikan seluruh spesifikasi terpenuhi tanpa kesalahan sintaks maupun logika:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Kondisi | Hasil yang Diharapkan | Indikator Keberhasilan |
|:---:|:---|:---|:---|:---|:---|
| **UJI-01** | **Positive / Happy Path** | Kompilasi & Akses Indeks Manual `[0]..[6]` | Jalankan program hasil modifikasi tanpa input interaktif | Program berjalan lancar dan mencetak tepat **7 produk** beserta `kode`, `nama`, `merk`, `kategori`, `harga`, `satuan`, `stok`, dan `ukuran` secara manual per indeks. | **PASS** jika exit code `0` dan tidak terjadi *Index Out of Bounds / RangeError*. |
| **UJI-02** | **Positive / Happy Path** | Format Output Terarah (`Stok`, `Satuan`, `Ukuran`) | Amati baris `Stok` pada tiap produk di terminal | Nilai `Stok` tampil berdampingan dengan `Satuan` dan `Ukuran`, contoh: `Stok : 10 Karung (Ukuran: 5 kg)`. | **PASS** jika seluruh 7 produk menampilkan format berdampingan secara konsisten. |
| **UJI-03** | **Negative / Static Check** | Kepatuhan Batasan Paradigma & Anti-Copas | Inspeksi kode sumber (`*.cpp`/`*.java`/dll.) | Tidak ada perulangan (`for`/`while`/`do-while`/`forEach`), tidak ada input interaktif, tidak ada `class` model OOP; array baru `satuan_NPM`, `stok_NPM`, `ukuran_NPM` memakai akhiran NPM. | **PASS** jika 0 pelanggaran batasan dan seluruh array baru berakhiran `_NPM`. |
| **UJI-04** | **Boundary / Data Check** | Konsistensi Indeks Paralel & Kapasitas 7 | Periksa kesesuaian indeks `[0]` s/d `[6]` antar seluruh array | `JUMLAH_BARANG = 7`; indeks `[0]..[2]` sesuai 3 barang baseline dosen (`BRG01`, `BRG02`, `BRG06`) dan `[3]..[6]` terisi 4 barang tambahan yang sinkron antar-array. | **PASS** jika tidak ada data antar-indeks yang tertukar dan tipe `harga`/`stok` adalah bilangan bulat. |
| **UJI-05** | **Integrity / Watermarking Test** | Identitas Mahasiswa pada Header & Footer | Periksa bagian paling awal dan paling akhir output terminal | Template `Budi Santoso`, `22081010099`, dan `IF-26-PBO` telah diganti dengan **Nama Lengkap**, **NPM**, dan **Kelas** mahasiswa sendiri, tercetak utuh di Header dan Footer. | **PASS** jika identitas resmi mahasiswa tampil identik di Header dan Footer serta nama berkas sesuai format `Program_Kasir_1b_[NPM].[ext]`. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B
Modul Praktikum: Struktur Data Array 1-Dimensi Paralel
======================================================================
[IDENTITAS MAHASISWA]
Kelas : TI-2A
NPM   : 2026001235
Nama  : ACHMAD MAULANA
======================================================================

=== DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===

1. [BRG01] Beras Ramos (Maknyuss)
   Kategori : Sembako
   Harga    : Rp 75000 / Karung
   Stok     : 10 Karung (Ukuran: 5 kg)

2. [BRG02] Gula Pasir Putih (Gulaku)
   Kategori : Sembako
   Harga    : Rp 18000 / Bungkus
   Stok     : 20 Bungkus (Ukuran: 1 kg)

3. [BRG06] Mie Instan (Indomie)
   Kategori : Makanan
   Harga    : Rp 3000 / Bungkus
   Stok     : 50 Bungkus (Ukuran: 85 gram)

4. [BRG04] Telur Ayam Kiloan (Tanpa Merk)
   Kategori : Sembako
   Harga    : Rp 28000 / Tray
   Stok     : 15 Tray (Ukuran: 1 kg)

5. [BRG03] Minyak Goreng Sawit (Bimoli)
   Kategori : Sembako
   Harga    : Rp 35000 / Pouch
   Stok     : 12 Pouch (Ukuran: 2 Liter)

6. [BRG09] Biskuit Kelapa (Roma)
   Kategori : Makanan
   Harga    : Rp 12000 / Bungkus
   Stok     : 15 Bungkus (Ukuran: 300 gram)

7. [BRG12] Kopi Hitam Bubuk (Kapal Api)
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
   `Program_Kasir_1b_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1b_2026001235.cpp` atau `Program_Kasir_1b_2026001235.java`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp` atau `.java`), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
