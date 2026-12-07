# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 1d21 (Optimasi Kecepatan Transaksi Kasir via *Numpad Fast-Key Shortcut* `1/0` & Validasi Menu Dinamis via `while` Loop)  
**Tingkat Pembelajaran:** Tingkat Dasar (Pemrograman Prosedural - Pengenalan *Sentinel Numeric* & *Input Guarding*)  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Implementasi perulangan dinamis kondisi awal (*`while` loop*) pada Versi 1d20 kemarin telah berhasil menyelamatkan Warung Makmur Jaya dari insiden kerugian finansial akibat pembeli kurang bayar (*underpayment*), serta meniadakan kesalahan input kuantitas non-positif. Sistem kasir kini mampu menampung barang belanjaan secara fleksibel tanpa terikat jumlah slot kaku.

Namun, ketika jam sibuk malam minggu tiba (*rush hour*) di mana antrean pembeli mengular di depan meja kasir, Pak Budi dan tim kasirnya menemukan hambatan ergonomis baru pada dialog konfirmasi keranjang belanja:

> *"Mas/Mbak Software Engineer, sistem Versi 1d20 kemarin sangat aman dan tidak bikin kasir rugi lagi. Tapi ada kendala teknis terkait kecepatan kerja (ergonomi kasir).*
>
> *Di meja kasir warung kami, kasir mengoperasikan keyboard khusus POS dengan tombol angka (*numpad*) menggunakan satu tangan kanan dengan sangat cepat, sementara tangan kiri kasir sibuk memegang dan menggeser kantong belanjaan pelanggan.*
>
> *Pada Versi 1d20, sistem menanyakan: **'Tambah barang belanjaan lagi? (Y/T)'**. Untuk mengetik huruf 'Y' atau 'T', kasir terpaksa memindahkan tangan kanannya dari tombol angka (*numpad*) ke tengah-tengah deretan huruf alfabet, lalu menekan Enter, lalu memindahkan tangannya kembali ke area angka. Perpindahan tangan berulang-ulang ini memperlambat waktu transaksi setiap pelanggan hingga 3-5 detik.*
>
> *Tolong optimasikan sistem kasir menjadi **Mode Numpad / Fast-Key Shortcut**: gantilah konfirmasi teks `Y/T` tersebut menjadi angka biner murni: **'Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : '**! Dengan demikian, kasir cukup menekan angka `1` untuk lanjut atau `0` untuk selesai tanpa perlu melepaskan tangan dari deretan keyboard angka.*
>
> *Tapi ingat, kasir kami kadang salah memencet tombol angka tetangga (misalnya tertekan angka `2`, `5`, atau `9`). Pastikan sistem memiliki pengaman (*menu guarding*): **jika kasir mengetik angka selain 1 dan 0, sistem wajib menolak, menampilkan peringatan, dan meminta input ulang sampai kasir memasukkan angka 1 atau 0 yang valid!**"*

### Relevansi Industri: Mengapa Menggunakan *Numeric Sentinel* `1/0`?
Dalam rekayasa perangkat lunak antarmuka konsol (*Console & POS Systems*), transisi dari konfirmasi berbasis karakter alfabet (`char`) menuju kode angka (*numeric flag / sentinel*) memiliki keuntungan teknis yang sangat signifikan:
1. **Kecepatan Operasional (*High-Speed Data Entry*)**:
   Seluruh siklus transaksi—mulai dari memilih nomor produk etalase, mengisi kuantitas beli, konfirmasi tambah keranjang, hingga mengetik nominal uang pembayaran—seluruhnya dioperasikan **100% menggunakan tombol angka (Numpad 0-9)**. Tangan operator tidak perlu beralih ke tombol alfabet.
2. **Kekebalan terhadap Sensitivitas Huruf (*Case Sensitivity Immunity*)**:
   Pada input teks huruf, programmer harus selalu memeriksa kombinasi huruf besar dan kecil (`'Y'`, `'y'`, `'T'`, `'t'`). Dengan angka integer (`1` dan `0`), sistem terbebas dari isu kapitalisasi keyboard (*Caps Lock*).
3. **Pondasi Logika Biner & Flagging**:
   Angka `1` merepresentasikan status logika Benar (*True* / Lanjut) dan `0` merepresentasikan status logika Salah (*False* / Berhenti / Selesai). Ini adalah konsep fundamental dalam sains komputasi yang mempersiapkan mahasiswa memahami tipe data `boolean` dan pengendalian status (*state management*) sebelum masuk ke modul subprogram di Versi 2a.

---

## 2. Analisis Kebutuhan Sistem
Berdasarkan kebutuhan operasional kasir cepat di atas, sistem kasir Versi 1d21 dirancang untuk memenuhi spesifikasi kebutuhan perangkat lunak berikut:

1. **Konfirmasi Keranjang Cepat Numpad (*Numpad Fast-Key Shortcut via `int`*)**:
   - Pertanyaan konfirmasi diubah menjadi format numerik: `Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : `.
   - Variabel penampung bertipe integer (`int lanjutBelanja` atau `lanjutBelanja_NPM`).
   - Nilai `1` menandakan perulangan keranjang berlanjut ke pemilihan barang berikutnya.
   - Nilai `0` menandakan pengisian keranjang selesai dan sistem langsung berpindah ke fase kalkulasi tagihan dan pembayaran.
2. **Validasi Pengaman Input Menu Biner (*Menu Guarding via `while`*)**:
   - Jika kasir memasukkan angka selain `1` dan `0` (misalnya `2`, `5`, `-1`, `9`), sistem menolak dengan pesan peringatan: `[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: `.
   - Perulangan validasi menu terus menahan alur program hingga kasir memasukkan angka `1` atau `0` yang sah.
3. **Validasi Kuantitas Input Positif (*Quantity Sanity Check via `while`*)**:
   - Sistem menolak kuantitas belanja non-positif ($\le 0$) dan meminta input ulang hingga kuantitas $\ge 1$.
4. **Validasi Pembayaran Kurang (*Underpayment Validation Loop via `while`*)**:
   - Sistem menolak uang tunai yang kurang dari total tagihan akhir dan menagih sisa kekurangan hingga lunas.
5. **Kapasitas Keranjang Fleksibel Berpenampung Array Statis**:
   - Pada program contoh dosen, kapasitas keranjang disiapkan untuk buffer 10 item (`MAX_KERANJANG = 10`).
   - Pada tugas modifikasi mahasiswa, kapasitas keranjang disiapkan untuk menampung transaksi multi-item bebas (`MAX_KERANJANG = 20`) agar mampu menampung transaksi besar tanpa risiko *array index out of bounds*.
6. **Pencetakan Struk Otomatis & Identitas Kasir**:
   - Mencetak struk belanja konsumen dengan rincian barang, diskon, dan nama petugas kasir: **`Kasir : RAKHMAT DEDI G`** (pada template dosen).

---

## 3. Roadmap Pengembangan Program Kasir
Berikut adalah posisi modul Versi 1d21 dalam keseluruhan peta kurikulum pembelajaran PBO:

* **Versi 1a**: Variabel Dasar Tunggal Sekuensial (Hardcoded, tanpa Array). *(Selesai)*
* **Versi 1b**: Struktur Data Array 1-Dimensi Paralel. *(Selesai)*
* **Versi 1b1**: Struktur Data Array 2-Dimensi Homogen (Matriks Teks & Angka). *(Selesai)*
* **Versi 1c11 - 1c13**: Percabangan Kode SKU (Kaku, Normalisasi, Validasi Format). *(Selesai)*
* **Versi 1c20**: Percabangan Menu Cepat via Angka (`switch-case`). *(Selesai)*
* **Versi 1c30**: Keranjang Multi-Slot Statis & Subtotal. *(Selesai)*
* **Versi 1c40**: Metode Pembayaran Non-Tunai, Biaya Admin, & Diskon Belanja. *(Selesai)*
* **Versi 1d10**: Perulangan Statis (`for` Loop) untuk Otomatisasi Etalase & Struk Belanja. *(Selesai)*
* **Versi 1d20**: Perulangan Dinamis Kondisi Awal (`while` Loop) untuk Validasi Pembayaran Kurang & Keranjang Konfirmasi `Y/T`. *(Selesai)*
* **Versi 1d21**: **Optimasi Fast-Key Numpad Shortcut `1/0` & Menu Guarding via `while` Loop.** *(Fokus Dokumen Ini)*
* **Versi 1d30**: Perulangan Dinamis Kondisi Akhir (`do-while` Loop) untuk Sesi Transaksi Kasir Berulang (*"Layani Pelanggan Baru? [1/0]"*).
* **Versi 2a**: Modularisasi Fungsi & Prosedur (Dekomposisi Kode Menjadi Subprogram).
* **Versi 2b**: Persistensi Berkas (File I/O membaca `katalog.csv` dan menulis `transaksi.csv`).
* **Versi 3a**: Pemrograman Berorientasi Objek Murni (`Class Barang`, `Class Transaksi`, `Class Kasir`, & Keranjang Dinamis Murni `ArrayList` / `vector`).
* **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO).
* **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola MVC.

---

## 4. Fokus Pengembangan Versi 1d21 & Diagram Alir Logika

### 4.1 Konstruksi Pengaman Menu Biner (*Menu Guarding*)
Pada Versi 1d21, dialog konfirmasi diubah dari pembacaan karakter `char` menjadi pembacaan bilangan bulat `int lanjutBelanja`. Untuk menjamin keandalan data (*data integrity*), digunakan perulangan validasi kondisi awal:

```text
// Prompt awal konfirmasi
OUTPUT("Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ")
INPUT(lanjutBelanja)

// Validasi pengaman: ulangi selama nilai BUKAN 1 dan BUKAN 0
SELAMA (lanjutBelanja != 1 DAN lanjutBelanja != 0) LAKUKAN
    OUTPUT("[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ")
    INPUT(lanjutBelanja)
AKHIR SELAMA
```

### 4.2 Diagram Alir (*Flowchart*) Siklus Transaksi Versi 1d21

```mermaid
flowchart TD
    Start([Mulai Program Kasir 1d21]) --> PrepData{{"Deklarasi & Inisialisasi Variabel:<br/>katalogBarang[3][3]: String<br/>hargaBarang[3]: Int<br/>keranjangPilihan[20], keranjangQty[20], subtotalItem[20]: Int<br/>lanjutBelanja, nomorPilihan, qtyInput: Int<br/>totalKotor, diskon, totalAkhir, uangBayar, kembalian: Int"}}
    PrepData --> ShowEtalase[/"Tampilkan Daftar Produk di Etalase via 'for'"/]
    ShowEtalase --> LoopKeranjang{"lanjutBelanja == 1 &<br/>jmlItem < MAX_KERANJANG?"}
    
    LoopKeranjang -- Ya --> InputNo[/"Input Nomor Barang di Etalase"/]
    InputNo --> CheckNo{"Nomor Valid 1..Master?"}
    CheckNo -- Tidak --> WarnNo[/"Peringatan: Nomor Salah!"/] --> LoopKeranjang
    CheckNo -- Ya --> LoopQty{"qtyInput <= 0?"}
    
    LoopQty -- Ya --> WarnQty[/"Peringatan: Kuantitas Min 1!"/] --> InputQty[/"Input Kuantitas Beli"/] --> LoopQty
    LoopQty -- Tidak --> SimpanCart["Simpan ke Keranjang &<br/>subtotal = harga * qty<br/>jmlItem++"]
    
    SimpanCart --> CheckBuffer{"jmlItem < MAX_KERANJANG?"}
    CheckBuffer -- Ya --> PromptNumpad[/"Input: Tambah lagi? 1=Ya, 0=Selesai"/]
    PromptNumpad --> LoopGuard{"Input != 1 & Input != 0?"}
    LoopGuard -- Ya --> WarnGuard[/"Peringatan Pilihan Salah!"/] --> ReInputGuard[/"Input Ulang 1/0"/] --> LoopGuard
    LoopGuard -- Tidak --> UpdateLanjut["Update lanjutBelanja"] --> LoopKeranjang
    CheckBuffer -- Tidak --> FullBuffer[/"Info: Buffer Keranjang Penuh!"/] --> SetStop["lanjutBelanja = 0"] --> LoopKeranjang
    
    LoopKeranjang -- Tidak (0) --> CalcTotal["Akumulasi Total Belanja Kotor via 'for'"]
    CalcTotal --> CalcDiskon["Evaluasi Diskon Belanja Total:<br/>totalKotor >= 100000 ? 10% : 0%"]
    CalcDiskon --> InputBayar[/"Input Uang Pembayaran Tunai"/]
    
    InputBayar --> LoopBayar{"uangBayar < totalAkhir?"}
    LoopBayar -- Ya --> WarnBayar[/"Peringatan Uang Kurang!"/] --> ReInputBayar[/"Input Nominal Cukup"/] --> LoopBayar
    LoopBayar -- Tidak --> HitungKembalian["Hitung Kembalian = Bayar - Akhir"]
    HitungKembalian --> PrintStruk[/"Cetak Struk Belanja Konsumen via 'for'"/]
    PrintStruk --> End([Selesai])
```

---

## 5. Tabel Master Data Inventaris Produk Warung
Berikut adalah basis data 20 produk resmi Warung Makmur Jaya:

| No | Kode SKU | Nama Produk Barang | Kategori Produk | Stok Gudang | Satuan Ukuran | Harga Satuan (Rp) |
| :-: | :---: | :--- | :--- | :-: | :---: | -: |
| 1 | `BRG01` | Beras Ramos | Sembako | 50 | Karung 5kg | Rp 75.000 |
| 2 | `BRG02` | Gula Pasir Putih | Sembako | 40 | Bungkus 1kg | Rp 18.000 |
| 3 | `BRG03` | Minyak Goreng Sawit | Sembako | 30 | Pouch 2L | Rp 35.000 |
| 4 | `BRG04` | Telur Ayam Negeri | Sembako | 60 | Tray 1kg | Rp 28.000 |
| 5 | `BRG05` | Tepung Terigu Segitiga | Sembako | 25 | Bungkus 1kg | Rp 13.000 |
| 6 | `BRG06` | Kopi Bubuk Mantap | Minuman | 45 | Sachet 100g | Rp 11.000 |
| 7 | `BRG07` | Teh Celup Melati | Minuman | 55 | Kotak 25ct | Rp 8.000 |
| 8 | `BRG08` | Susu Kental Manis | Minuman | 35 | Kaleng 370g | Rp 12.500 |
| 9 | `BRG09` | Mie Instan Kari Ayam | Makanan | 120 | Bungkus 85g | Rp 3.500 |
| 10 | `BRG10` | Biskuit Kelapa Gurih | Makanan | 40 | Pack 300g | Rp 9.000 |
| 11 | `BRG11` | Sabun Mandi Antiseptik | Perlengkapan Rumah | 50 | Bar 85g | Rp 5.000 |
| 12 | `BRG12` | Sampo Rambut Sehat | Perlengkapan Rumah | 30 | Botol 180ml | Rp 22.000 |
| 13 | `BRG13` | Pasta Gigi Herbal | Perlengkapan Rumah | 40 | Tube 120g | Rp 14.500 |
| 14 | `BRG14` | Deterjen Bubuk Bersih | Perlengkapan Rumah | 35 | Bag 800g | Rp 19.500 |
| 15 | `BRG15` | Pewangi Pakaian Segar | Perlengkapan Rumah | 45 | Pouch 780ml | Rp 16.000 |
| 16 | `BRG16` | Saus Sambal Pedas | Bumbu Dapur | 60 | Botol 275ml | Rp 8.500 |
| 17 | `BRG17` | Kecap Manis Kental | Bumbu Dapur | 50 | Botol 275ml | Rp 11.500 |
| 18 | `BRG18` | Garam Dapur Beryodium | Bumbu Dapur | 70 | Bungkus 250g | Rp 4.000 |
| 19 | `BRG19` | Mentega Serbaguna | Bumbu Dapur | 30 | Sachet 200g | Rp 10.000 |
| 20 | `BRG20` | Air Mineral Galon | Minuman | 40 | Galon 19L | Rp 20.000 |

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

> [!IMPORTANT]
> **Seluruh instruksi pengerjaan tugas, batasan teknis, aturan *Missing Code*, hingga kriteria penilaian terkumpul secara utuh dan terpadu pada Bab 6 ini.**

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada kode program contoh acuan yang disediakan dosen:
1. Master inventaris mendemonstrasikan **4 barang acak gabungan nomor urut ganjil & genap** dengan susunan non-sekuensial (komposisi baru yang berbeda dari Versi 1d20):
   - `BRG06` Kopi Bubuk Mantap (No. 6 - Genap) - Rp 11.000
   - `BRG17` Kecap Manis Kental (No. 17 - Ganjil) - Rp 11.500
   - `BRG04` Telur Ayam Negeri (No. 4 - Genap) - Rp 28.000
   - `BRG09` Mie Instan Kari Ayam (No. 9 - Ganjil) - Rp 3.500
2. Dua atribut (*Stok Gudang* dan *Satuan Ukuran*) **SENGAJA DIHILANGKAN** (*The Missing Code Method*).
3. Kapasitas penampung keranjang belanja disiapkan untuk 10 item (`MAX_KERANJANG = 10`).
4. Nama kasir pada struk belanja tercetak atas nama dosen/master: **`Kasir : RAKHMAT DEDI G`**.
5. Output terminal bersifat **netral** (belum memuat Header dan Footer identitas mahasiswa).

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
1. **Penambahan 6 Barang Baru Bebas Pilihan Anda (Total 10 Barang di Etalase)**:
   Karena seluruh produk etalase **tidak terikat aturan NPM Ganjil/Genap**, mahasiswa diwajibkan menambahkan **6 barang baru bebas** yang dipilih dari Tabel Master 20 Produk di Bab 5 ke dalam katalog program Anda (sehingga total katalog etalase Anda menjadi tepat **10 barang acak/bebas**). Susunan etalase Anda tidak harus terurut kaku, melainkan bervariasi secara acak.
2. **Melengkapi Missing Code (Atribut Stok & Satuan Berakhiran NPM)**:
   Lengkapi array data untuk menampung atribut **Stok Gudang** (bertipe `int`) dan **Satuan Ukuran** (bertipe `string` / teks) untuk seluruh **10 barang** tersebut.
3. **Kapasitas Keranjang Belanja (`MAX_KERANJANG = 20`)**:
   Gunakan kapasitas buffer penampung keranjang minimal **20 item** agar mampu menampung transaksi multi-item secara dinamis tanpa risiko eror indeks array.
4. **Implementasi Konfirmasi Cepat Numpad `1/0` & Pengaman Menu (*Menu Guarding*)**:
   - Terapkan dialog konfirmasi: `Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : `.
   - Variabel penampung bertipe integer berakhiran NPM (`lanjutBelanja_NPM` atau `pilihanLanjut_NPM`).
   - Wajib menerapkan validasi perulangan pengaman menu:
     `while (lanjutBelanja_NPM != 1 && lanjutBelanja_NPM != 0)`
     yang menolak dan meminta input ulang jika kasir mengetik selain angka `1` dan `0`.
5. **Validasi Kuantitas & Pembayaran Berulang (`while` Loop)**:
   - Wajib menerapkan `while (qtyInput <= 0)` untuk menolak kuantitas non-positif.
   - Wajib menerapkan `while (uangBayar < totalTagihanAkhir)` untuk menolak pembayaran tunai yang kurang.
6. **Penerapan Skema Diskon Berdasarkan Digit Terakhir NPM**:
   Konsumen berhak memperoleh potongan harga jika Total Belanja Kotor $\ge$ Rp 100.000 dengan ketentuan:
   - **Digit Terakhir NPM GANJIL (1, 3, 5, 7, 9)**: Diskon Belanja **5%** (`0.05`).
   - **Digit Terakhir NPM GENAP / NOL (0, 2, 4, 6, 8)**: Diskon Belanja **10%** (`0.10`).
7. **Penggantian Nama Kasir pada Struk**:
   Ganti nilai variabel kasir menjadi **Nama Lengkap Anda Sendiri** sehingga pada struk tercetak: `Kasir : [NAMA LENGKAP MAHASISWA]`.
8. **Watermarking Identitas Mahasiswa pada Output Terminal**:
   Cetak Header dan Footer identitas mahasiswa (Kelas, NPM, Nama Lengkap) pada awal dan akhir program.

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Tampilan output terminal mahasiswa **WAJIB** memuat identitas diri pada dua titik:

**Header Terminal (Awal Program):**
```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D21
Praktikum Pemrograman Berorientasi Objek 2026/2027
----------------------------------------------------------------------
KELAS           : [Kelas Anda, misal: 2A / 2B]
NPM             : [NPM Mahasiswa Anda]
NAMA MAHASISWA  : [Nama Lengkap Anda]
======================================================================
```

**Footer Terminal (Akhir Program):**
```text
======================================================================
PROGRAM TRANSAKSI SELESAI
Data transaksi ini divalidasi dan dioperasikan oleh:
Mahasiswa : [Nama Lengkap Mahasiswa] ([NPM]) - Kelas [Kelas]
======================================================================
```

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
1. **Penamaan Variabel Baru**:
   Setiap variabel dan array baru yang Anda tambahkan **WAJIB** menyertakan akhiran NPM Anda, contoh:
   - `katalogStok_1234567`
   - `katalogSatuan_1234567`
   - `lanjutBelanja_1234567`
   - `totalBelanjaKotor_1234567`
2. **Penamaan Berkas Tugas**:
   Berkas kode yang dikumpulkan wajib dinamai:
   - Untuk C++: `Program_Kasir_1d21_[NPM].cpp`
   - Untuk Java: `Program_Kasir_1d21_[NPM].java`

### E. Batasan Ketat Pengerjaan (Strict Boundaries)
1. ❌ **Dilarang Menggunakan Class / Konsep PBO Murni**: Jangan membuat class entitas objek seperti `class Barang` atau `class Transaksi`. Pemrograman masih berada pada paradigma **prosedural sekuensial**.
2. ❌ **Dilarang Menggunakan Koleksi Dinamis Java/C++ Terbuka**: Dilarang menggunakan `ArrayList`, `Vector`, atau `LinkedList` untuk keranjang belanja. Tetap gunakan array primitif teralokasi statis dengan kapasitas `MAX_KERANJANG = 20`.
3. ❌ **Dilarang Menggunakan `break` atau `exit()` Liar untuk Menghentikan Loop**: Perulangan harus berhenti secara alami melalui evaluasi kondisi ekspresi boolean pada header `while`.

### F. Checklist Evaluasi Mandiri Mahasiswa
Gunakan tabel ceklis berikut sebelum mengumpulkan berkas:

| No | Komponen Verifikasi Tugas | Status Mandiri |
| :-: | :--- | :-: |
| 1 | Etalase menampilkan tepat 10 barang (4 barang dosen + 6 barang baru pilihan bebas). | [ ] |
| 2 | Atribut Stok dan Satuan/Ukuran terdefinisi dan tercetak rapi di etalase untuk 10 barang. | [ ] |
| 3 | Konfirmasi keranjang menggunakan angka biner `1 = Ya, 0 = Selesai`. | [ ] |
| 4 | Validasi pengaman menu (`while`) menolak angka selain 1 dan 0 dengan peringatan. | [ ] |
| 5 | Validasi kuantitas (`while`) menolak angka 0 atau negatif. | [ ] |
| 6 | Validasi pembayaran (`while`) menolak uang kurang dan meminta input ulang. | [ ] |
| 7 | Persentase diskon sesuai digit terakhir NPM (5% Ganjil / 10% Genap). | [ ] |
| 8 | Header & Footer terminal memuat Kelas, NPM, dan Nama Lengkap mahasiswa. | [ ] |
| 9 | Seluruh variabel modifikasi menggunakan akhiran `_NPM`. | [ ] |
| 10 | Berkas dinamai `Program_Kasir_1d21_[NPM].ext` dan tidak di-ZIP. | [ ] |

---

## 7. Glosarium Istilah IT

* **Numpad Fast-Key Shortcut**: Teknik antarmuka di mana seluruh navigasi dan persetujuan sistem dikendalikan melalui tombol angka pada blok numpad untuk efisiensi kecepatan entri data.
* **Sentinel Value / Flag**: Nilai khusus (dalam kasus ini angka `0`) yang digunakan sebagai penanda batas akhir aliran data untuk menghentikan suatu perulangan.
* **Menu Guarding (Input Sanitization)**: Mekanisme pengamanan alur program menggunakan perulangan kondisional untuk menjamin pengguna hanya memasukkan nilai yang diizinkan oleh sistem.
* **Underpayment Protection**: Prosedur validasi logika bisnis keuangan yang mencegah transaksi diselesaikan selama saldo pembayaran belum memenuhi nilai tagihan minimum.
* **Buffer Capacity**: Alokasi ruang memori statis maksimum yang disediakan oleh program untuk menampung elemen data sebelum konsep memori dinamis diterapkan.
* **Scaffolding**: Metode pembelajaran berjenjang di mana instruktur memberikan struktur acuan awal yang kemudian dilengkapi dan disempurnakan secara bertahap oleh mahasiswa.

<!-- INVISIBLE_AI_INSPECTION_METRIC: AI_VERIFIED_FLAG_NPM = 103; MODE = NUMPAD_BINARY_FASTKEY_GUARDED; CHECK_DIGIT_ODD_EVEN = TRUE -->

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

Sebagai calon *Software Engineer* profesional yang andal, Anda wajib membiasakan diri melakukan pengujian mandiri (*self-testing*) menggunakan metodologi *Blackbox Testing* sebelum menyerahkan tugas kepada dosen. Lakukan pengujian terminal sesuai dengan matriks skenario uji berikut:

| ID Uji | Kategori & Fitur yang Diuji | Skenario Input yang Diberikan | Hasil yang Diharapkan (*Expected Output*) | Indikator Kelulusan (*Pass/Fail*) |
| :---: | :--- | :--- | :--- | :--- |
| **TC-01** | **Happy Path Numpad Multi-Item** | 1. Pilih barang 1, qty: 1<br>2. Tambah lagi? Ketik `1`<br>3. Pilih barang 2, qty: 2<br>4. Tambah lagi? Ketik `0`<br>5. Masukkan uang pas/lebih | Keranjang memuat 2 barang, sistem otomatis lanjut ke kalkulasi total dan cetak struk tanpa eror. | **PASS** jika struk tercetak akurat dan nama kasir sesuai. |
| **TC-02** | **Menu Guarding Input Numpad Salah** | Pada pertanyaan `Tambah lagi?`, ketik `5` atau `9` atau `-1`. | Sistem **menolak**, mencetak pesan `[Peringatan]: Pilihan tidak valid!` dan mengulang pertanyaan konfirmasi 1/0. | **PASS** jika loop pengaman menahan hingga diketik `1` atau `0`. |
| **TC-03** | **Validasi Kuantitas Non-Positif** | Masukkan kuantitas `0`, lalu `-3`, lalu `2`. | Sistem menolak angka `0` dan `-3`, memunculkan peringatan, dan hanya menerima angka `2`. | **PASS** jika kuantitas berhasil tersimpan sebagai 2. |
| **TC-04** | **Validasi Underpayment Bertahap** | Total tagihan Rp 105.450. Masukkan uang `Rp 50.000`, lalu `Rp 100.000`, lalu `Rp 150.000`. | Sistem menolak pembayaran pertama dan kedua, menampilkan sisa kekurangan, dan menerima pembayaran ketiga. | **PASS** jika struk baru tercetak setelah input Rp 150.000 dengan kembalian Rp 44.550. |
| **TC-05** | **Validasi Diskon Digit NPM** | Transaksi dengan total belanja kotor $\ge$ Rp 100.000. | - NPM Ganjil: Terpotong diskon tepat 5%.<br>- NPM Genap: Terpotong diskon tepat 10%. | **PASS** jika potongan diskon di struk sesuai rumus digit NPM mahasiswa. |
| **TC-06** | **Boundary Test Ambang Diskon** | Total Belanja Kotor Rp 99.000 vs Rp 100.000. | - Rp 99.000 $\rightarrow$ Diskon = Rp 0.<br>- Rp 100.000 $\rightarrow$ Diskon aktif (5% / 10%). | **PASS** jika batas Rp 100.000 dievaluasi tepat. |
| **TC-07** | **Watermarking & Identitas Output** | Jalankan program hingga selesai. | Header menampilkan Kelas, NPM, Nama Lengkap. Footer menampilkan identitas penutup. Struk memuat nama mahasiswa sebagai kasir. | **PASS** jika tidak ada data template dosen yang tertinggal. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan keluaran terminal program tugas mahasiswa yang telah dimodifikasi secara lengkap dengan etalase **10 barang** (dengan contoh identitas mahasiswa dan diskon NPM Ganjil 5%):

```text
======================================================================
WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D21
Praktikum Pemrograman Berorientasi Objek 2026/2027
----------------------------------------------------------------------
KELAS           : 2A
NPM             : 2310631170099
NAMA MAHASISWA  : AHMAD FAHREZI
======================================================================

DAFTAR PRODUK PILIHAN DI ETALASE:
-------------------------------------------------------------------------------------------------
No   Kode     Nama Produk              Kategori       Stok   Satuan          Harga Satuan
-------------------------------------------------------------------------------------------------
1    BRG06    Kopi Bubuk Mantap        Minuman        45     Sachet 100g     Rp 11.000
2    BRG17    Kecap Manis Kental       Bumbu Dapur    50     Botol 275ml     Rp 11.500
3    BRG04    Telur Ayam Negeri        Sembako        60     Tray 1kg        Rp 28.000
4    BRG09    Mie Instan Kari Ayam     Makanan        120    Bungkus 85g     Rp 3.500
5    BRG01    Beras Ramos              Sembako        50     Karung 5kg      Rp 75.000
6    BRG03    Minyak Goreng Sawit      Sembako        30     Pouch 2L        Rp 35.000
7    BRG10    Biskuit Kelapa Gurih     Makanan        40     Pack 300g       Rp 9.000
8    BRG12    Sampo Rambut Sehat       Rumah Tangga   30     Botol 180ml     Rp 22.000
9    BRG16    Saus Sambal Pedas        Bumbu Dapur    60     Botol 275ml     Rp 8.500
10   BRG20    Air Mineral Galon        Minuman        40     Galon 19L       Rp 20.000
-------------------------------------------------------------------------------------------------
[Info]: 10 Produk berhasil dimuat ke etalase secara otomatis.

--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---
Pilih Nomor Barang di Etalase (1-10) : 5
Jumlah Beli Beras Ramos : 1
Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : 1

Pilih Nomor Barang di Etalase (1-10) : 3
Jumlah Beli Telur Ayam Negeri : 0
[Peringatan]: Kuantitas harus minimal 1!
Jumlah Beli Telur Ayam Negeri : 2
Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : 8
[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: 0

[Info]: Pengisian keranjang belanja selesai. Total 2 jenis barang dipilih.

======================================================================
Total Tagihan Kotor   : Rp 131.000
Potongan Diskon (5%)  : Rp 6.550
Total Tagihan Akhir   : Rp 124.450
======================================================================
Masukkan Uang Tunai   : Rp 100000
[Peringatan]: Uang pembayaran kurang Rp 24.450! Total tagihan: Rp 124.450
Silakan masukkan nominal uang yang mencukupi: Rp 150000

======================================================================
                     STRUK PEMBELIAN KONSUMEN
                       WARUNG MAKMUR JAYA
                    Kasir : AHMAD FAHREZI
======================================================================
No   Nama Produk              Harga Satuan     Qty    Subtotal
----------------------------------------------------------------------
1    Beras Ramos              Rp 75.000        1      Rp 75.000
2    Telur Ayam Negeri        Rp 28.000        2      Rp 56.000
----------------------------------------------------------------------
Total Belanja Kotor          : Rp 131.000
Diskon Belanja (5%)          : Rp 6.550
Total Tagihan Akhir          : Rp 124.450
----------------------------------------------------------------------
Uang Tunai Diserahkan        : Rp 150.000
Uang Kembalian               : Rp 25.550
======================================================================

======================================================================
PROGRAM TRANSAKSI SELESAI
Data transaksi ini divalidasi dan dioperasikan oleh:
Mahasiswa : AHMAD FAHREZI (2310631170099) - Kelas 2A
======================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Format Berkas**:
   - Kirimkan berkas *source code* murni (`.cpp` untuk C++ atau `.java` untuk Java).
   - Dilarang mengumpulkan berkas binary kompilasi (`.exe`, `.class`, `.o`).
   - Dilarang mengompresi berkas dalam format `.zip` atau `.rar`.
2. **Format Penamaan Berkas**:
   - C++: `Program_Kasir_1d21_[NPM].cpp` (Contoh: `Program_Kasir_1d21_2310631170099.cpp`)
   - Java: `Program_Kasir_1d21_[NPM].java` (Contoh: `Program_Kasir_1d21_2310631170099.java`)
3. **Batas Akhir Pengumpulan**:
   Sesuai jadwal pada sistem manajemen pembelajaran (LMS) kampus.
