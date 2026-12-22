# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Matriks Angka Tanpa Perulangan)
**Tingkat Pembelajaran:** Tingkat Dasar (Pemrograman Prosedural - Array 2-Dimensi / Matriks)

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Pada Versi 1b, Pak Budi sudah melihat kemudahan penggunaan Array 1-Dimensi. Namun, saat mengamati kode program, Pak Budi kembali menyampaikan pemikiran kritisnya:
> *"Mas/Mbak, kemarin kan kita punya 5 array yang berbeda: `nama[]`, `merk[]`, `kategori[]`, `harga[]`, dan `satuan[]`. Walaupun sudah pakai nomor indeks, kok deklarasi variabel array-nya masih terpisah-pisah sampai 5 baris begitu ya? Apa tidak bisa disatukan lagi biar lebih ringkas?"*

Sebagai calon Software Engineer, Anda tersenyum dan menjelaskan konsep **Array 2-Dimensi (Matriks / Tabel Berbaris dan Berkolom)**:
*"Bisa sekali, Pak Budi! Kita bisa menyatukan array-array tersebut ke dalam bentuk matriks tabel yang memiliki **Baris** (menunjukkan nomor barang) dan **Kolom** (menunjukkan jenis atribut barang). Namun, karena komputer (terutama di bahasa C++ dan Java) mewajibkan isi satu wadah array harus bertipe data sama (**homogen**), kita tidak boleh mencampuradukkan data teks (String) dengan data angka (Integer) ke dalam satu wadah yang sama."*

Oleh karena itu, di **Versi 1b1** ini, kita memperkenalkan arsitektur **2 Buah Array 2-Dimensi**:
1. **Array 2D String (`barangString`)**: Matriks khusus untuk semua data teks (Nama, Merk, Kategori).
2. **Array 2D Integer (`barangInt`)**: Matriks khusus untuk semua data angka (Harga).

Program pada versi ini tetap **belum menggunakan perulangan (looping)** untuk melatih pemahaman mahasiswa mengenai koordinat indeks baris dan kolom `[baris][kolom]`, serta mulai memecah pencetakan ke dalam prosedur modular (`cetakHeaderIdentitas`, `cetakBarisBarang`, `cetakFooterIdentitas`).

---

## 2. Analisis Kebutuhan Sistem
1. **Penyimpanan Matriks Homogen (Array 2D)**:
   - **Matriks Teks (`barangString[baris][kolom]`)**:
     - Kolom 0: Nama Barang
     - Kolom 1: Merk
     - Kolom 2: Kategori
     - *(Kolom 3: Satuan & Kolom 4: Ukuran — sengaja dihilangkan di contoh program untuk tugas mahasiswa)*
   - **Matriks Angka (`barangInt[baris][kolom]`)**:
     - Kolom 0: Harga Barang
     - *(Kolom 1: Stok — sengaja dihilangkan di contoh program untuk tugas mahasiswa)*
2. **Pengaksesan Melalui Koordinat Ganda**: Memanggil data dengan dua nomor indeks `[indeks_baris][indeks_kolom]`.
3. **Pemahaman Sifat Homogenitas Array**: Menyadari bahwa array primitif tidak bisa mencampur tipe data, yang kelak menjadi alasan utama mengapa kita butuh konsep PBO (*Class & Object*).

---

## 3. Roadmap Pengembangan Program Kasir
- **Versi 1a**: Prototype Variabel Dasar Tunggal Sekuensial. *(Selesai)*
- **Versi 1b**: Array 1-Dimensi Paralel Tanpa Looping. *(Selesai)*
- **Versi 1b1**: **Array 2-Dimensi Homogen (Matriks Teks & Angka) Tanpa Looping.** *(Fokus Saat Ini)*
- **Versi 1c**: Percabangan (`if` / `switch`) Pemilihan Barang dengan Kode SKU, Keranjang Belanja, dan Diskon.
- **Versi 1d**: Perulangan (`looping`) & Cetak Nota Belanja Otomatis.
- **Versi 2a**: Modularisasi Fungsi & Prosedur.
- **Versi 3a**: Pemrograman Berorientasi Objek (PBO) Murni (*Class* & *Object*).
- **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1b1
* **Status**: Sedang Dikerjakan Saat Ini.
* **Fitur yang Dikerjakan**: Mengonversi 5 array 1D paralel menjadi **2 array 2D** yang dikelompokkan berdasarkan tipe datanya.
* **Fitur yang Sengaja BELUM Dikerjakan**:
  - 🚫 **Belum ada Perulangan (*Looping*)**: Menampilkan data masih dilakukan manual baris per baris menggunakan koordinat indeks `[baris][kolom]`.
  - 🚫 **Belum ada Class / Object (PBO)**: Pemisahan data teks dan angka masih dilakukan manual per matriks tipe data.

**Tujuan & Manfaat Versi 1b1:**
- **Analitik**: Mampu memetakan atribut dunia nyata ke dalam koordinat baris dan kolom dua dimensi (`[i][j]`).
- **Sistematik**: Memahami batasan *static typing* dan *homogeneity* pada array, sehingga mahasiswa paham bahwa data satu entitas (barang) terpaksa terbelah ke dalam dua matriks yang berbeda.

### Diagram Alir (*Flowchart*) Matriks 2D Versi 1b1
```mermaid
flowchart TD
    Start([Mulai Program Kasir 1b1]) --> PrepData{{"Deklarasi Template Identitas & Matriks 2D:<br/>JUMLAH_BARANG=3, KOLOM_TEKS=3, KOLOM_ANGKA=1<br/>barangString[3][3]: String (Nama, Merk, Kategori)<br/>barangInt[3][1]: Int (Harga Satuan)"}}
    PrepData --> PrintHeader[/"Panggil cetakHeaderIdentitas():<br/>Cetak Header Program & Biodata Mahasiswa"/]
    
    PrintHeader --> InitRow0["Inisialisasi Matriks Baris 0:<br/>barangString[0] = {'Beras Ramos', 'Maknyuss', 'Sembako'}<br/>barangInt[0][0] = 75000"]
    InitRow0 --> InitRow1["Inisialisasi Matriks Baris 1:<br/>barangString[1] = {'Gula Pasir Putih', 'Gulaku', 'Sembako'}<br/>barangInt[1][0] = 18000"]
    InitRow1 --> InitRow2["Inisialisasi Matriks Baris 2:<br/>barangString[2] = {'Mie Goreng Spesial', 'Indomie', 'Makanan'}<br/>barangInt[2][0] = 3000"]
    
    InitRow2 --> PrintRow0[/"Panggil cetakBarisBarang(0):<br/>barangString[0][0..2], barangInt[0][0]"/]
    PrintRow0 --> PrintRow1[/"Panggil cetakBarisBarang(1):<br/>barangString[1][0..2], barangInt[1][0]"/]
    PrintRow1 --> PrintRow2[/"Panggil cetakBarisBarang(2):<br/>barangString[2][0..2], barangInt[2][0]"/]
    
    PrintRow2 --> PrintFooter[/"Panggil cetakFooterIdentitas():<br/>Cetak Footer Penutup & Biodata Mahasiswa"/]
    PrintFooter --> End([Selesai])
```

### Pseudocode Algoritma Formal Versi 1b1:
```text
ALGORITMA Program_Kasir_1b1
{ Pengelompokan data inventaris menggunakan struktur Array 2-Dimensi Homogen (Matriks Teks & Angka) tanpa looping }

DEKLARASI:
    KONSTANTA JUMLAH_BARANG = 3 : integer
    KONSTANTA KOLOM_TEKS    = 3 : integer
    KONSTANTA KOLOM_ANGKA   = 1 : integer
    namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram : string
    barangString : array [0..JUMLAH_BARANG-1][0..KOLOM_TEKS-1] of string
    barangInt    : array [0..JUMLAH_BARANG-1][0..KOLOM_ANGKA-1] of integer

DESKRIPSI:
    // 0. Inisialisasi Template Identitas (Aturan 12)
    namaPengembang <- "Rakhmat Dedi G"
    namaMahasiswa  <- "Budi Santoso"
    npmMahasiswa   <- "22081010099"
    kelasMahasiswa <- "IF-26-PBO"
    versiProgram   <- "Versi 1b1"

    // 1. Inisialisasi Matriks Teks [Nama, Merk, Kategori]
    barangString[0] <- {"Beras Ramos", "Maknyuss", "Sembako"}
    barangString[1] <- {"Gula Pasir Putih", "Gulaku", "Sembako"}
    barangString[2] <- {"Mie Goreng Spesial", "Indomie", "Makanan"}

    // 2. Inisialisasi Matriks Angka [Harga]
    barangInt[0][0] <- 75000
    barangInt[1][0] <- 18000
    barangInt[2][0] <- 3000

    // 3. Cetak Judul Header via Prosedur Modular
    cetakHeaderIdentitas(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)

    // 4. Cetak Manual Baris 0, 1, 2 via Prosedur Modular
    cetakBarisBarang(0, barangString, barangInt)
    cetakBarisBarang(1, barangString, barangInt)
    cetakBarisBarang(2, barangString, barangInt)

    // 5. Cetak Footer Penutup via Prosedur Modular
    cetakFooterIdentitas(namaMahasiswa, npmMahasiswa, kelasMahasiswa)
```

---

## 5. Daftar Inventaris Master Warung Makmur Jaya (20 Produk Lengkap)

Berikut adalah daftar lengkap 20 master produk Warung Makmur Jaya yang menjadi acuan standar dan konsisten di seluruh modul praktikum:

| No | Kode SKU | Nama Barang | Merk | Kategori | Satuan | Ukuran* | Harga Satuan (Rp) | Stok Gudang* |
|:---:|:---:|:---|:---|:---|:---|:---|:---:|:---:|
| 1 | `BRG01` | Beras Ramos | Maknyuss | Sembako | Karung | 5 kg | 75.000 | 10 |
| 2 | `BRG02` | Gula Pasir Putih | Gulaku | Sembako | Bungkus | 1 kg | 18.000 | 20 |
| 3 | `BRG03` | Minyak Goreng Sawit | Bimoli | Sembako | Pouch | 2 Liter | 35.000 | 12 |
| 4 | `BRG04` | Telur Ayam Kiloan | Tanpa Merk | Sembako | Tray | 1 kg | 28.000 | 15 |
| 5 | `BRG05` | Telur Ayam Eceran | Tanpa Merk | Sembako | Butir | 1 Butir | 2.000 | 200 |
| 6 | `BRG06` | Mie Goreng Spesial | Indomie | Makanan | Bungkus | 85 gram | 3.500 | 50 |
| 7 | `BRG07` | Mie Kuah Ayam Bawang | Indomie | Makanan | Bungkus | 75 gram | 3.500 | 40 |
| 8 | `BRG08` | Snack BBQ | Taro | Makanan | Pcs | 36 gram | 5.000 | 25 |
| 9 | `BRG09` | Biskuit Kelapa | Roma | Makanan | Bungkus | 300 gram | 12.000 | 15 |
| 10 | `BRG10` | Roti Tawar Gandum | Sari Roti | Makanan | Bungkus | 350 gram | 18.000 | 10 |
| 11 | `BRG11` | Teh Botol Melati | Teh Pucuk Harum | Minuman | Botol | 350 ml | 3.500 | 30 |
| 12 | `BRG12` | Kopi Hitam Bubuk | Kapal Api | Minuman | Sachet | 25 gram | 1.500 | 50 |
| 13 | `BRG13` | Susu UHT Cokelat | Ultra Milk | Minuman | Kotak | 250 ml | 6.500 | 40 |
| 14 | `BRG14` | Air Mineral | Aqua | Minuman | Botol | 600 ml | 4.000 | 48 |
| 15 | `BRG15` | Teh Celup Melati | Sariwangi | Minuman | Kotak | Isi 25 | 8.000 | 20 |
| 16 | `BRG16` | Sabun Mandi Batang | Lifebuoy | Mandi | Batang | 75 gram | 4.500 | 30 |
| 17 | `BRG17` | Sabun Mandi Cair | Biore | Mandi | Pouch | 450 ml | 24.000 | 15 |
| 18 | `BRG18` | Sampo Anti Ketombe | Clear | Mandi | Botol | 160 ml | 14.000 | 20 |
| 19 | `BRG19` | Pasta Gigi Herbal | Pepsodent | Mandi | Tube | 190 gram | 15.000 | 25 |
| 20 | `BRG20` | Deterjen Bubuk | Rinso | Cuci | Bungkus | 770 gram | 19.500 | 15 |

*\* Catatan: Kolom Ukuran dan Stok sengaja dihilangkan pada program contoh dosen dan wajib Anda lengkapi pada penugasan mandiri (The Missing Code Method).*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

> [!IMPORTANT]
> Seluruh panduan pengerjaan, rincian modifikasi, batasan teknis, dan instrumen penilaian tugas mahasiswa terpusat secara mutlak pada bab ini. Baca dan pahami setiap poin sebelum menyunting kode!

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada berkas contoh program `Program_Kasir_1b1` yang disediakan oleh dosen:

| No | Komponen Baseline | Jenis Subprogram/Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
|:---:|:---|:---|:---|:---|
| 1 | **Matriks Teks (`barangString`)** | Array 2D `String` (`3 × 3`) | Menyimpan 3 baris barang $\times$ 3 kolom (`[0]` Nama, `[1]` Merk, `[2]` Kategori) dengan konstanta `JUMLAH_BARANG = 3` dan `KOLOM_TEKS = 3`. | Mengenalkan matriks homogen tipe teks dan koordinat `[baris][kolom]`. |
| 2 | **Matriks Angka (`barangInt`)** | Array 2D `Int` (`3 × 1`) | Menyimpan 3 baris barang $\times$ 1 kolom (`[0]` Harga) dengan konstanta `KOLOM_ANGKA = 1`. | Menunjukkan pemisahan tipe numerik dari teks pada bahasa bertipe statis. |
| 3 | **3 Produk Awal** | Data Hardcoded Baris `0..2` | Baris `0`: `Beras Ramos` (`Maknyuss`, `Sembako`, `75000`); Baris `1`: `Gula Pasir Putih` (`Gulaku`, `Sembako`, `18000`); Baris `2`: `Mie Goreng Spesial` (`Indomie`, `Makanan`, `3000`). | Membatasi 3 baris agar mahasiswa fokus memahami indeks ganda tanpa kode panjang. |
| 4 | **3 Prosedur Modular** | Subprogram Cetak | Memecah pencetakan ke prosedur `cetakHeaderIdentitas`, `cetakBarisBarang`, dan `cetakFooterIdentitas` (dipanggil manual untuk baris `0`, `1`, `2` tanpa loop). | Melatih modularisasi cetak berbasis parameter matriks 2D. |
| 5 | **Atribut yang Di-omit** | *The Missing Code Method* | Atribut **`satuan`** dan **`ukuran`** pada matriks teks serta **`stok`** pada matriks angka sengaja **dihilangkan / dikosongkan** pada contoh dosen. | Melatih analisis tipe data matriks untuk memperluas dimensi kolom secara mandiri. |
| 6 | **Template Identitas (Aturan 12)** | 5 Konstanta/Variabel Identitas | Menyediakan template identitas: `namaPengembang` (`"Rakhmat Dedi G"`), `namaMahasiswa` (`"Budi Santoso"`), `npmMahasiswa` (`"22081010099"`), `kelasMahasiswa` (`"IF-26-PBO"`), dan `versiProgram` (`"Versi 1b1"`) pada Header & Footer. | Memudahkan mahasiswa langsung mengisi biodata resmi masing-masing. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Sebagai mahasiswa, Anda diwajibkan melakukan modifikasi dan menyempurnakan program contoh tersebut dengan ketentuan:
1. **Perbesar Kapasitas Matriks Menjadi 7 Baris Barang**:
   - Ubah konstanta jumlah baris (`JUMLAH_BARANG` / `JumlahBarang` / `jumlahBarang`) dari `3` menjadi **7 baris** (indeks `[0]` s/d `[6]`).
2. **Perluas Kolom Matriks untuk Atribut yang Hilang (*The Missing Code Method*)**:
   - Perluas matriks teks menjadi `[7][5]` (`KOLOM_TEKS = 5`) untuk menambahkan kolom ke-3 (**Satuan**) dan kolom ke-4 (**Ukuran**).
   - Perluas matriks angka menjadi `[7][2]` (`KOLOM_ANGKA = 2`) untuk menambahkan kolom ke-1 (**Stok**).
3. **Tambahkan 4 Data Barang Baru dari Tabel Master**:
   - Tambahkan 4 data barang baru bebas dari tabel master No. 4 s/d No. 20 (selain `BRG06` Mie Goreng Spesial yang sudah ada di baris `2`) untuk mengisi baris indeks `[3]` sampai `[6]`.
4. **Uji Tampilan Output**:
   - Tampilkan rincian data ke-7 barang tersebut secara manual menggunakan pemanggilan prosedur `cetakBarisBarang` dan koordinat indeks ganda `[baris][kolom]`.
   - Data `Stok` (kolom 1 matriks angka), `Satuan` (kolom 3 matriks teks), dan `Ukuran` (kolom 4 matriks teks) HARUS dicetak berdampingan (Contoh: `Stok : 10 Karung (Ukuran: 5 kg)`).

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai standar kurikulum, program hasil modifikasi mahasiswa **wajib** mengganti nilai template identitas (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) dan mencetak identitas resmi mahasiswa pada dua lokasi keluaran terminal:
1. **Header Terminal (Awal Eksekusi):**
   ```text
   ======================================================================
   WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1
   Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)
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
   Jika Anda mendeklarasikan variabel pembantu tambahan, wajib menyertakan akhiran `_NPM` masing-masing.
2. **Aturan Penamaan File:**
   File kode sumber yang dikumpulkan wajib dinamai:
   - `Program_Kasir_1b1_[NPM].[ekstensi]`  
   - *Contoh C++:* `Program_Kasir_1b1_2026001235.cpp`  
   - *Contoh Java:* `Program_Kasir_1b1_2026001235.java` *(nama `public class` wajib sama persis dengan nama file)*

---

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGUNAKAN PERULANGAN (*LOOPING*)**: Jangan gunakan `for`, `while`, `do-while`. Akses seluruh data secara manual dengan koordinat `[baris][kolom]`.
2. 🚫 **Dilarang menggunakan Input User (`cin` / `Scanner` / `input()`)**: Data di-hardcode ke dalam elemen matriks.
3. 🚫 **Dilarang menggunakan Class / Object (PBO murni)**.

---

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Komponen Pemeriksaan Mandiri | Status |
|:--:|:---|:--:|
| 1 | Matriks teks telah diperluas menjadi `[7][5]` (memuat kolom Satuan dan Ukuran)? | [ ] Ya |
| 2 | Matriks angka telah diperluas menjadi `[7][2]` (memuat kolom Stok)? | [ ] Ya |
| 3 | Menampilkan 7 barang lengkap secara manual via koordinat `[baris][kolom]`? | [ ] Ya |
| 4 | Terminal mencetak Header Biodata (Kelas, NPM, Nama) di awal program? | [ ] Ya |
| 5 | Terminal mencetak Footer Biodata di akhir program? | [ ] Ya |
| 6 | Tidak menggunakan Looping maupun Class/Object? | [ ] Ya |
| 7 | File disimpan dengan format `Program_Kasir_1b1_[NPM]`? | [ ] Ya |

---

## 7. Glosarium Istilah IT

| No | Istilah/Jargon IT | Definisi & Penjelasan Praktis |
|:--:|:---|:---|
| 1 | **Array 2-Dimensi (Matriks)** | Struktur data berdimensi dua yang memiliki baris dan kolom seperti tabel, diakses melalui dua indeks `[baris][kolom]` (atau `[baris, kolom]` di C#). |
| 2 | **Homogenitas** | Karakteristik struktur data array pada bahasa bertipe statis (*statically typed*) yang mewajibkan semua elemennya memiliki tipe data yang sama. |
| 3 | **Baris (Row)** | Indeks dimensi pertama yang pada kasus ini mewakili nomor urut entitas barang. |
| 4 | **Kolom (Column)** | Indeks dimensi kedua yang mewakili jenis atribut spesifik dari barang tersebut. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebelum mengumpulkan berkas tugas, mahasiswa **wajib** menjalankan pengujian mandiri (*Blackbox Testing*) pada programnya untuk memastikan seluruh spesifikasi terpenuhi tanpa kesalahan sintaks maupun logika:

| ID Uji | Kategori | Fitur yang Diuji | Nilai Input / Kondisi | Hasil yang Diharapkan | Indikator Keberhasilan |
|:---:|:---|:---|:---|:---|:---|
| **UJI-01** | **Positive / Happy Path** | Kompilasi & Cetak Manual Matriks `[7][5]` & `[7][2]` | Jalankan program hasil modifikasi tanpa input interaktif | Program berjalan lancar dan mencetak tepat **7 baris produk** lengkap (`Nama`, `Merk`, `Kategori`, `Harga`, `Satuan`, `Stok`, `Ukuran`) via pemanggilan manual `cetakBarisBarang`. | **PASS** jika exit code `0` dan tidak terjadi *Index Out of Bounds / RangeError*. |
| **UJI-02** | **Positive / Happy Path** | Format Output Terarah (`Stok`, `Satuan`, `Ukuran`) | Amati baris `Stok` pada tiap produk di terminal | Nilai `Stok` (`barangInt[i][1]`) tampil berdampingan dengan `Satuan` (`barangString[i][3]`) dan `Ukuran` (`barangString[i][4]`), contoh: `Stok : 10 Karung (Ukuran: 5 kg)`. | **PASS** jika seluruh 7 produk menampilkan format berdampingan tanpa tertukar koordinat kolom. |
| **UJI-03** | **Negative / Static Check** | Kepatuhan Batasan Paradigma & Anti-Copas | Inspeksi kode sumber (`*.cpp`/`*.java`/dll.) | Tidak ada perulangan (`for`/`while`/`do-while`), tidak ada input interaktif, tidak ada `class` model OOP; variabel tambahan memakai akhiran `_NPM`. | **PASS** jika 0 pelanggaran batasan dan seluruh variabel pembantu baru berakhiran `_NPM`. |
| **UJI-04** | **Boundary / Data Check** | Dimensi Matriks & Inisialisasi Independen | Periksa konstanta dimensi (`7`, `5`, `2`) dan baris `0..6` | `JUMLAH_BARANG = 7`, `KOLOM_TEKS = 5`, `KOLOM_ANGKA = 2`; baris `0..2` sesuai 3 barang baseline (`Beras Ramos`, `Gula Pasir Putih`, `Mie Goreng Spesial`) dan `3..6` terisi 4 barang tambahan independen (tanpa *shared reference*). | **PASS** jika tiap baris memiliki data unik yang sinkron antara matriks teks dan angka. |
| **UJI-05** | **Integrity / Watermarking Test** | Identitas Mahasiswa pada Header & Footer | Periksa bagian paling awal dan paling akhir output terminal | Template `Budi Santoso`, `22081010099`, dan `IF-26-PBO` telah diganti dengan **Nama Lengkap**, **NPM**, dan **Kelas** mahasiswa sendiri, tercetak utuh di Header dan Footer. | **PASS** jika identitas resmi mahasiswa tampil identik di Header dan Footer serta nama berkas sesuai format `Program_Kasir_1b1_[NPM].[ext]`. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal hasil eksekusi program mahasiswa yang telah dimodifikasi secara lengkap sesuai seluruh instruksi di atas:

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1
Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)
======================================================================
[IDENTITAS MAHASISWA]
Kelas : TI-2A
NPM   : 2026001235
Nama  : ACHMAD MAULANA
======================================================================

=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===

1. Beras Ramos (Maknyuss)
   Kategori : Sembako
   Harga    : Rp 75000 / Karung
   Stok     : 10 Karung (Ukuran: 5 kg)

2. Gula Pasir Putih (Gulaku)
   Kategori : Sembako
   Harga    : Rp 18000 / Bungkus
   Stok     : 20 Bungkus (Ukuran: 1 kg)

3. Mie Goreng Spesial (Indomie)
   Kategori : Makanan
   Harga    : Rp 3000 / Bungkus
   Stok     : 50 Bungkus (Ukuran: 85 gram)

4. Telur Ayam Kiloan (Tanpa Merk)
   Kategori : Sembako
   Harga    : Rp 28000 / Tray
   Stok     : 15 Tray (Ukuran: 1 kg)

5. Minyak Goreng Sawit (Bimoli)
   Kategori : Sembako
   Harga    : Rp 35000 / Pouch
   Stok     : 12 Pouch (Ukuran: 2 Liter)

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
   `Program_Kasir_1b1_[NPM].[ekstensi]`  
   *(Contoh: `Program_Kasir_1b1_2026001235.cpp` atau `Program_Kasir_1b1_2026001235.java`)*
2. File yang dikumpulkan berupa file mentah kode sumber (`.cpp` atau `.java`), tidak perlu dikompresi (.zip / .rar).
3. Unggah file tersebut ke sistem pengumpulan tugas praktikum sesuai tenggat waktu yang ditentukan dosen pengampu.
