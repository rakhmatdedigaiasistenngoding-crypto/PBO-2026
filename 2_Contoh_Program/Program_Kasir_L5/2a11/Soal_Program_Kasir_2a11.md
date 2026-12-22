# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 2a11 (Modularisasi Prosedur Berparameter Data & Pemisahan Logika Tampilan)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Dekomposisi Fungsi & Prosedur Tingkat 2  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Pada Versi 2a10, tim pengembang Warung "Makmur Jaya" telah sukses mengimplementasikan prosedur murni (`void`) tanpa nilai kembali untuk dekorasi antarmuka (banner toko, garis pemisah, dan penutup nota) serta memperkenalkan variabel waktu transaksi (*timestamp*). Langkah awal modularisasi tersebut mendapat apresiasi tinggi dari Pak Budi, pemilik toko.

Namun, beberapa hari kemudian Pak Budi kembali berdiskusi dengan tim pengembang:
> *"Mas/Mbak Programmer, banner dan penutup struk kita sekarang sudah sangat rapi dan mudah diubah. Tapi kemarin kasir kita mengeluh lagi.*
> 
> *Saat kami ingin menampilkan daftar katalog etalase barang di layar, atau saat mencetak rincian struk belanjaan konsumen, kodenya ternyata masih menumpuk ratusan baris di dalam fungsi utama (`main`). Akibatnya, kalau kami ingin mencetak etalase produk di awal pembukaan kasir DAN ingin mencetaknya kembali sebelum konsumen memilih barang, kodenya harus di-copy-paste lagi!*
>
> *Bisa tidak prosedur kita sekarang dibuat **LEBIH PINTAR**? Yaitu prosedur yang bisa **menerima data** dari luar? Jadi, fungsi utama cukup mengirimkan daftar barang yang mau ditampilkan, dan prosedur itulah yang bertugas mencetak tabelnya secara rapi.*
>
> *Begitu juga dengan struk belanja: fungsi utama cukup melemparkan data keranjang belanja konsumen, lalu biarkan prosedur khusus struk yang mencetak nota tersebut lengkap dengan waktu transaksi dan nama kasir yang bertugas.*
>
> *Satu hal lagi: kemarin staf gudang kita sangat terbantu dengan audit stok kritis di awal buka toko. Kalau prosedur audit stok itu juga dibuat bisa menerima data inventaris dari luar, sistem kita akan jauh lebih luwes!"*

Sebagai Software Engineer, Anda memahami bahwa kebutuhan Pak Budi adalah **Parameter Passing (Pelewatan Parameter)** ke dalam subprogram. Inilah materi inti dari **Versi 2a11**: mengajarkan bagaimana data array dan variabel dilewatkan ke dalam prosedur (`void`) sebagai **Parameter Formal**, sehingga fungsi utama (`main`) menjadi semakin bersih, ramping (*clean code*), dan memiliki kohesi yang tinggi (*high cohesion*).

---

## 2. Analisis Kebutuhan Sistem (Software Requirements)

Dari narasi studi kasus di atas, sistem kasir Versi 2a11 membutuhkan spesifikasi teknis berikut:

1. **Parameter Passing pada Prosedur Dekoratif**:
   * Prosedur `cetakGarisPemisah` ditingkatkan kemampuannya: tidak lagi hanya mencetak garis statis 65 karakter, melainkan menerima parameter karakter (`char karakter`) dan panjang garis (`int panjang`).
2. **Prosedur Berparameter Data Etalase**:
   * Memindahkan blok perulangan pencetakan tabel etalase dari `main()` ke dalam prosedur mandiri berparameter: `tampilkanEtalase(...)`.
   * Prosedur ini menerima array kode, nama, kategori, harga, dan jumlah barang dari pemanggil.
3. **Prosedur Berparameter Cetak Struk Belanja**:
   * Memindahkan seluruh blok perulangan pencetakan nota dari `main()` ke dalam prosedur mandiri berparameter: `cetakStrukBelanja(...)`.
   * Prosedur menerima array keranjang (`index[]`, `qty[]`, `subtotal[]`), jumlah item keranjang, waktu transaksi, nama kasir, total tagihan, uang bayar, dan uang kembalian.
4. **Prosedur Berparameter Audit Stok Kritis**:
   * Prosedur `peringatanStokKritis(...)` dimodifikasi agar menerima data array nama produk, array stok gudang, array satuan ukuran, dan jumlah produk sebagai parameter formal.
5. **Prosedur Pembersihan Memori (*State Reset*)**:
   * Prosedur `resetKeranjang(...)` tetap dipertahankan untuk mengosongkan status transaksi sebelum sesi belanja baru dimulai.
6. **Arsitektur Fungsi Utama Bersih (*Clean Main Routine*)**:
   * Fungsi `main()` tidak lagi dipenuhi logika teknis pencetakan tabel yang panjang. Fungsi `main()` kini murni bertindak sebagai pengatur alur (*flow orchestrator*).

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

Berikut adalah peta jalan lengkap pengembangan bertahap dari prosedural menuju PBO murni:

* **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
* **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi matematis belanja).
* **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & matriks numerik per kategori data).
* **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
* **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop validasi underpayment, do-while multi-session POS & rekapitulasi harian).
* **Versi 2a (Fase Saat Ini - Modularisasi Fungsi & Prosedur di RAM)**:
  * **Versi 2a10**: Prosedur Murni Dekorasi (`void` tanpa parameter: header, footer, garis, reset keranjang, audit stok, jejak waktu transaksi).
  * 🎯 **Versi 2a11 (Fokus Modul Ini)**: **Prosedur Berparameter Data (`void` dengan parameter array etalase & struk belanja berparameter)**.
  * **Versi 2a20**: Fungsi Berpenilai Kembali (*Function with Return Value*: kalkulasi subtotal, diskon item/transaksi, pemformatan mata uang Rupiah, dan fungsi waktu sistem).
  * **Versi 2a21**: Fungsi Validasi Predikat (*Boolean Functions*: `isUangKurang()`, `isMenuValid()`, `isStokCukup()`).
  * **Versi 2a30**: Orkestrasi Kasir Modular Terpadu (*Clean Main Architecture* terintegrasi multi-sesi).
  * **Versi 2a40**: Manajemen Stok Dinamis & Pembatalan Item Keranjang di RAM (*In-Memory Dynamic Inventory*).
* **Versi 2b (Operasi Berkas / File I/O & Persistensi Data)**:
  * **Versi 2b10**: Membaca Master Katalog Produk dari Berkas CSV (`katalog.csv`).
  * **Versi 2b20**: Mencatat Riwayat Transaksi Permanen (*Append Mode* `riwayat_transaksi.csv` dengan Timestamp).
  * **Versi 2b21**: Pembuatan Berkas Nota Digital Mandiri (`struk_TRX001.txt`).
  * **Versi 2b25**: Konfigurasi Pengaturan Kasir dari Berkas (`config.txt`: format tanggal ID/EN, pemisah uang titik/koma).
  * **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
  * **Versi 2b40**: Sinkronisasi Pembaruan Stok Permanen ke Berkas (Update/Overwrite stok baru ke `katalog.csv`).
* **Versi 3a**: Pemrograman Berorientasi Objek Murni (`Class Barang`, `Class Transaksi`, `Class Kasir`).
* **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO / SQLite).
* **Versi 4a**: Antarmuka Grafis (GUI) Berbasis Pola Model-View-Controller (MVC).

---

## 4. Fokus Pengembangan Versi 2a11 & Diagram Alir

### 4.1 Parameter Formal vs Argumen Aktual
Dalam rekayasa perangkat lunak, parameter memungkinkan subprogram digunakan secara fleksibel untuk memproses data yang berbeda-beda tanpa mengubah isi instruksi subprogram tersebut:

1. **Parameter Formal (*Formal Parameter*)**:
   Variabel penampung yang didefinisikan pada deklarasi header prosedur. Bertindak sebagai variabel lokal di dalam prosedur.
   ```cpp
   // 'panjang' dan 'karakter' adalah PARAMETER FORMAL
   void cetakGarisPemisah(char karakter, int panjang) {
       for (int i = 0; i < panjang; i++) {
           cout << karakter;
       }
       cout << endl;
   }
   ```
2. **Argumen Aktual (*Actual Argument / Value*)**:
   Nilai riil atau variabel konkret yang dikirimkan oleh pemanggil (*caller*) saat prosedur dipanggil.
   ```cpp
   cetakGarisPemisah('=', 65); // '=' dan 65 adalah ARGUMEN AKTUAL
   cetakGarisPemisah('-', 40); // '-' dan 40 adalah ARGUMEN AKTUAL
   ```

### 4.2 Pelewatan Array ke Prosedur Lintas 9 Bahasa (*Array Parameter Passing*)
Salah satu tantangan terpenting mahasiswa pada Versi 2a11 adalah memahami bagaimana array dilewatkan ke dalam prosedur:

| Bahasa | Deklarasi Parameter Array | Pemanggilan di Main | Karakteristik Memori |
| :--- | :--- | :--- | :--- |
| **C++** | `void cetak(string nama[], int n)` | `cetak(namaBarang, 10);` | Array didegradasi menjadi pointer ke elemen pertama; ukuran array wajib dikirim terpisah. |
| **Java** | `public static void cetak(String[] nama)` | `cetak(namaBarang);` | Array dilewatkan sebagai referensi objek (`reference type`); ukuran dapat dibaca via `.length`. |
| **Python** | `def cetak(nama_list):` | `cetak(nama_barang)` | List dilewatkan via *pass-by-object-reference*; ukuran dibaca via `len(nama_list)`. |
| **JavaScript** | `function cetak(namaArr)` | `cetak(namaBarang);` | Array dilewatkan via referensi objek; ukuran dibaca via `namaArr.length`. |
| **TypeScript** | `function cetak(namaArr: string[]): void` | `cetak(namaBarang);` | Tipe data array dideklarasikan secara ketat `string[]`; ukuran dibaca via `.length`. |
| **PHP** | `function cetak(array $nama): void` | `cetak($namaBarang);` | Array dilewatkan secara *copy-on-write*; ukuran dibaca via `count($nama)`. |
| **C#** | `static void Cetak(string[] nama)` | `Cetak(namaBarang);` | Array adalah referensi objek; ukuran dibaca via `.Length`. |
| **Kotlin** | `fun cetak(nama: Array<String>): Unit` | `cetak(namaBarang)` | Array objek Kotlin; ukuran dibaca via `.size`. |
| **Dart** | `void cetak(List<String> nama)` | `cetak(namaBarang);` | Menggunakan tipe data `List<String>`; ukuran dibaca via `.length`. |

### 4.3 Diagram Alir (*Program Flowchart* - Standar Baku ISO 5807)

Diagram alir berikut mendemonstrasikan bagaimana fungsi utama (`main`) mendelegasikan tugas ke subprogram prosedur berparameter:

```mermaid
flowchart TD
    Start([MULAI: Program Kasir 2a11]) --> PrepData{{"Deklarasi Master Inventaris & Sesi Kasir:<br/>kode[10], nama[10], kategori[10], harga[10], stok[10], satuan[10]<br/>keranjangIndex[20], keranjangQty[20], keranjangSubtotal[20]<br/>totalPelanggan = 0, totalOmset = 0<br/>waktuTransaksi = '2026-11-09 10:30:00'"}}
    
    PrepData --> CallHeader[["Panggil Prosedur: tampilkanHeaderProgram()"]]
    CallHeader --> CallAudit[["Panggil Prosedur: peringatanStokKritis_NPM(nama, stok, satuan, jumlah)"]]
    
    CallAudit --> LoopSesi{"do: Sesi Kasir Baru"}
    LoopSesi --> CallReset[["Panggil Prosedur: resetKeranjang_NPM(keranjangIndex, keranjangQty, keranjangSubtotal, &jumlahItem)"]]
    
    CallReset --> CallEtalase[["Panggil Prosedur: tampilkanEtalase_NPM(kode, nama, kategori, harga, stok, satuan, jumlah)"]]
    
    CallEtalase --> LoopInputCart{"Input Keranjang: lanjutBelanja == 1?"}
    LoopInputCart -- Ya --> InputItem[/"Pilih Nomor Barang & Qty Beli"/]
    InputItem --> GuardInput{"Nomor Valid & Qty > 0?"}
    GuardInput -- Tidak --> WarnGuard[/"Peringatan Input Salah"/] --> InputItem
    GuardInput -- Ya --> AddCart["Tambahkan ke Buffer Keranjang & subtotal = harga * qty<br/>jumlahItem++"]
    AddCart --> PromptNext[/"Tambah Barang Lain? 1=Ya, 0=Selesai"/]
    PromptNext --> LoopInputCart
    
    LoopInputCart -- Selesai (0) --> CalcTotal["Hitung Total Belanja Kotor & Diskon Transaksi NPM"]
    CalcTotal --> PayLoop{"Input Uang Pembayaran: uangBayar < totalTagihan?"}
    PayLoop -- Ya --> WarnPay[/"Peringatan Uang Kurang!"/] --> PayLoop
    PayLoop -- Tidak --> CalcKembalian["Hitung Uang Kembalian = uangBayar - totalTagihan"]
    
    CalcKembalian --> CallStruk[["Panggil Prosedur: cetakStrukBelanja_NPM(<br/>keranjangIndex, keranjangQty, keranjangSubtotal, jumlahItem,<br/>nama, harga, waktuTransaksi, namaKasir, totalTagihan, uangBayar, kembalian)"]]
    
    CallStruk --> Accumulate["Akumulasi Shift Kasir:<br/>totalPelanggan++<br/>totalOmset += totalTagihan"]
    Accumulate --> PromptSesi[/"Layani Pelanggan Berikutnya? 1=Ya, 0=Tutup Kasir"/]
    PromptSesi --> CheckSesi{"lanjutSesi == 1?"}
    CheckSesi -- Ya --> LoopSesi
    CheckSesi -- Tidak (0) --> ShowRecap[/"Cetak Laporan Rekapitulasi Kasir Harian (Omset & Transaksi)"/]
    
    ShowRecap --> CallFooter[["Panggil Prosedur: tampilkanFooterProgram()"]]
    CallFooter --> End([SELESAI])
```

---

## 5. Daftar Inventaris Master Warung Makmur Jaya (20 Produk Lengkap)

Tabel berikut adalah acuan resmi basis data produk Warung Makmur Jaya:

| No | Kode SKU | Nama Produk Barang | Kategori Produk | Stok Gudang* | Satuan Ukuran* | Harga Satuan (Rp) |
| :-: | :---: | :--- | :--- | :-: | :---: | -: |
| 1 | `BRG01` | Beras Ramos 5kg | Sembako | 50 | Karung 5kg | Rp 75.000 |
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

*\*Catatan: Kolom bertanda bintang (Stok dan Satuan) sengaja dihilangkan pada contoh program dosen untuk dianalisis dan dilengkapi oleh mahasiswa.*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

Seluruh instruksi pengerjaan tugas, batasan, dan kriteria penilaian terpusat pada bagian ini:

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada kode program acuan yang disediakan dosen untuk Versi 2a11:
1. Master data inventaris memuat **tepat 4 produk acak gabungan ganjil dan genap** dari tabel 20 master produk dengan susunan non-sekuensial:
   - `BRG08` Susu Kental Manis (No. 8 - Genap) - Rp 12.500
   - `BRG01` Beras Ramos 5kg (No. 1 - Ganjil) - Rp 75.000
   - `BRG18` Garam Dapur Beryodium (No. 18 - Genap) - Rp 4.000
   - `BRG15` Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
2. Dua atribut sengaja dihilangkan: **Stok Gudang** dan **Satuan Ukuran** (*The Missing Code Method*).
3. Prosedur Berparameter Dosen:
   - `cetakGarisPemisah(char karakter, int panjang)`: Menerima karakter dan panjang garis (default 65).
   - `tampilkanEtalase(string kode[], string nama[], string kategori[], int harga[], int jumlahMaster)`: Mencetak etalase produk 5 kolom via parameter.
   - `tampilkanHeaderProgram()` & `tampilkanFooterProgram()`: Prosedur dekorasi.
4. Kode pencetakan nota struk pada program dosen masih diletakkan di dalam `main()` sebagai baseline pembanding bagi mahasiswa.

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Mahasiswa wajib memodifikasi program contoh dengan ketentuan berikut:

1. **Memperluas Master Data Etalase Menjadi Tepat 10 Produk**:
   - Mempertahankan 4 produk contoh dosen di atas.
   - Menambahkan **6 produk baru pilihan bebas** dari tabel master 20 produk.
   - Susunan produk bebas/acak (tidak terikat nomor urut sekuensial dan tidak terikat NPM).
2. **Melengkapi Atribut yang Hilang (*The Missing Code*)**:
   - Menambahkan array untuk **Stok Gudang** bertipe numerik bulat (`int`) berakhiran `_NPM`.
   - Menambahkan array untuk **Satuan Ukuran Produk** bertipe teks (`string`) berakhiran `_NPM`.
3. **Memodifikasi Prosedur `tampilkanEtalase_NPM(...)`**:
   - Tambahkan parameter array `stokGudang_NPM[]` dan `satuanBarang_NPM[]`.
   - Cetak tabel etalase produk menjadi **7 kolom rapi**:  
     `No | Kode | Nama Barang | Kategori | Stok | Satuan | Harga Satuan`
4. **Membuat Prosedur Berparameter Mandiri: `cetakStrukBelanja_NPM(...)`**:
   - Pindahkan seluruh logika pencetakan nota dari `main()` ke prosedur ini.
   - Parameter formal yang wajib diterima:
     * Array indeks keranjang: `keranjangIndex[]`
     * Array kuantitas beli: `keranjangQty[]`
     * Array subtotal item: `keranjangSubtotal[]`
     * Jumlah item belanja: `int jumlahItem`
     * Array nama master: `namaBarang[]`
     * Array harga master: `hargaBarang[]`
     * Waktu transaksi: `string waktuTransaksi`
     * Nama kasir: `string namaKasir_NPM`
     * Nilai moneter: `int totalTagihan`, `int uangBayar`, `int uangKembalian`
5. **Membuat Prosedur Berparameter Mandiri: `peringatanStokKritis_NPM(...)`**:
   - Mengubah prosedur audit stok agar menerima parameter data: `namaBarang[]`, `stokGudang_NPM[]`, `satuanBarang_NPM[]`, dan `jumlahBarang`.
   - Menelusuri seluruh barang; jika ada stok $\le 10$, cetak peringatan peringatan stok menipis.
6. **Menerapkan Prosedur `resetKeranjang_NPM(...)`**:
   - Membersihkan buffer keranjang belanja dan mereset `jumlahItem = 0` sebelum sesi transaksi pelanggan baru dimulai.
7. **Skema Diskon Transaksi Kasir (NPM)**:
   - Jika Total Belanja Kotor $\ge$ Rp 100.000:
     * **NPM Berakhiran GANJIL**: Diskon sebesar **5%**.
     * **NPM Berakhiran GENAP**: Diskon sebesar **10%**.
   - Jika Total Belanja $<$ Rp 100.000: Diskon Rp 0.

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Setiap mahasiswa **wajib menampilkan identitas diri** pada dua posisi terminal output:
1. **Header Terminal**: Tercetak tepat saat program mulai berjalan sebelum etalase ditampilkan.
2. **Footer Terminal**: Tercetak tepat setelah kasir ditutup dan laporan rekapitulasi selesai dicetak.
Format tampilan identitas:
```text
Kelas : [Kelas Pemrograman Berorientasi Objek Anda]
NPM   : [Nomor Pokok Mahasiswa Anda]
Nama  : [Nama Lengkap Mahasiswa Anda]
```

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas
1. Setiap variabel baru, array baru, dan prosedur baru yang dibuat mahasiswa **WAJIB diberi akhiran NPM** Anda, contoh: `stokGudang_1234567`, `tampilkanEtalase_1234567()`, `cetakStrukBelanja_1234567()`.
2. Berkas kode yang dikumpulkan wajib dinamai: `Program_Kasir_2a11_<NPM>.<ekstensi>`.

### E. Batasan Ketat Pengerjaan
1. **Dilarang Menggunakan Class/Object (OOP)**: Pada Versi 2a11 mahasiswa dilarang membuat Class kustom sendiri (`class Barang`, `class Kasir`, dsb). Program wajib ditulis dengan paradigma **Prosedural Modular**.
2. **Dilarang Menggunakan File I/O**: Seluruh data masih disimpan di memori kerja (RAM). Operasi berkas baru akan dipelajari di Seri 2b.
3. **Wajib Menggunakan Prosedur Berparameter**: Dilarang meletakkan pencetakan tabel etalase dan struk di dalam fungsi `main()`.

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Kriteria Evaluasi Mandiri | Status |
| :-: | :--- | :-: |
| 1 | Master etalase memuat tepat 10 produk acak bebas dari tabel master 20 produk | [ ] Selesai |
| 2 | Dua atribut yang hilang (Stok `int` & Satuan `string`) telah dilengkapi | [ ] Selesai |
| 3 | Prosedur `cetakGarisPemisah` menerima parameter karakter dan panjang | [ ] Selesai |
| 4 | Prosedur `tampilkanEtalase_NPM` menerima parameter array dan mencetak 7 kolom | [ ] Selesai |
| 5 | Prosedur `cetakStrukBelanja_NPM` menerima parameter data keranjang belanja | [ ] Selesai |
| 6 | Prosedur `peringatanStokKritis_NPM` menerima parameter array inventaris | [ ] Selesai |
| 7 | Prosedur `resetKeranjang_NPM` berhasil membersihkan buffer sebelum sesi baru | [ ] Selesai |
| 8 | Diskon transaksi dihitung akurat berdasarkan digit ganjil/genap NPM | [ ] Selesai |
| 9 | Biodata mahasiswa (Kelas, NPM, Nama) tercetak di Header dan Footer | [ ] Selesai |
| 10 | Telah diuji menggunakan seluruh skenario Blackbox Testing (Bab 8) | [ ] Selesai |

---

## 7. Glosarium Istilah IT

1. **Parameter Passing (Pelewatan Parameter)**: Mekanisme pengiriman nilai data atau referensi alamat memori dari fungsi pemanggil (*caller*) ke subprogram yang dipanggil (*callee*).
2. **Parameter Formal (*Formal Parameter*)**: Variabel yang didefinisikan pada deklarasi header fungsi/prosedur untuk menerima argumen dari pemanggil.
3. **Argumen Aktual (*Actual Argument*)**: Nilai riil, konstanta, atau variabel yang dikirimkan kepada subprogram pada saat instruksi pemanggilan dieksekusi.
4. **Pelewatan Melalui Nilai (*Pass-by-Value*)**: Mekanisme pengiriman parameter di mana nilai variabel disalin (*copy*) ke memori baru subprogram, sehingga perubahan nilai di dalam subprogram tidak memengaruhi variabel asli di pemanggil.
5. **Pelewatan Melalui Referensi (*Pass-by-Reference*)**: Mekanisme pengiriman parameter di mana subprogram menerima alamat memori atau referensi langsung dari objek asli, sehingga perubahan di dalam subprogram berdampak langsung pada data pemanggil.
6. **Kohesi (*Cohesion*)**: Derajat keterkaitan dan fokus tugas dari elemen-elemen di dalam sebuah modul perangkat lunak. Modul dengan *High Cohesion* hanya memiliki satu tanggung jawab yang jelas.
7. **Fungsi Utama Bersih (*Clean Main Routine*)**: Desain arsitektur di mana fungsi `main()` hanya berisi orkestrasi pemanggilan subprogram tingkat tinggi tanpa rincian algoritma I/O yang berbelit-belit.

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING SUITE)

Mahasiswa wajib menguji programnya menggunakan tabel pengujian berikut sebelum pengumpulan tugas:

| ID Uji | Kategori Pengujian | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Kelulusan |
| :---: | :--- | :--- | :--- | :---: |
| **TC-2A11-01** | **Positive Test (Happy Path)** | 1. Jalankan program.<br>2. Amati peringatan stok.<br>3. Pilih No. 1, Qty 2.<br>4. Ketik `0` (Selesai).<br>5. Masukkan uang pas. | Header tampil via prosedur; prosedur audit mencetak stok menipis; prosedur reset membersihkan buffer; etalase 10 barang 7 kolom tampil rapi via prosedur berparameter; nota belanja tercetak via prosedur berparameter; footer tampil via prosedur. | **PASS / FAIL** |
| **TC-2A11-02** | **Parameter Passing Etalase Test** | Periksa output tabel etalase barang. | Tabel mencakup 7 kolom lengkap (`No`, `Kode`, `Nama`, `Kategori`, `Stok`, `Satuan`, `Harga`) yang berhasil diterima dan dicetak oleh prosedur `tampilkanEtalase_NPM`. | **PASS / FAIL** |
| **TC-2A11-03** | **Parameter Passing Struk Test** | Periksa nota belanja setelah pelunasan pembayaran. | Seluruh rincian barang, harga, qty, subtotal, total tagihan, diskon, bayar, kembalian, waktu transaksi, dan kasir tercetak sempurna via `cetakStrukBelanja_NPM`. | **PASS / FAIL** |
| **TC-2A11-04** | **Parameter Passing Stok Kritis** | Periksa output audit di awal program. | Prosedur `peringatanStokKritis_NPM` menerima array stok dan mencetak peringatan jika stok $\le 10$ unit. | **PASS / FAIL** |
| **TC-2A11-05** | **Defensive Guard (Menu Etalase)** | Pada pemilihan nomor barang, ketik `15` atau `-1`. | Program menolak masukan, menampilkan peringatan, dan meminta input ulang angka 1 sampai 10. | **PASS / FAIL** |
| **TC-2A11-06** | **Boundary Test (Diskon Transaksi)** | Transaksi belanja tepat Rp 100.000 vs Rp 99.000. | Total $\ge$ Rp 100.000 mendapat diskon sesuai NPM (5% ganjil / 10% genap); total $<$ Rp 100.000 diskon bernilai Rp 0. | **PASS / FAIL** |
| **TC-2A11-07** | **Defensive Input (Uang Kurang)** | Uang bayar lebih kecil dari tagihan akhir. | Program menolak pelunasan, menampilkan kekurangan bayar, dan mengulang loop pembayaran. | **PASS / FAIL** |
| **TC-2A11-08** | **Integrity & Watermark** | Periksa bagian Header, Struk, dan Footer. | Nama Mahasiswa, NPM, Kelas, serta teks `waktuTransaksi` tercetak dengan jelas dan konsisten. | **PASS / FAIL** |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal yang diharapkan dari program modifikasi mahasiswa:

```text
===================================================================================
                  SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a11)
      Modul Modularisasi Prosedur Berparameter Data & Pemisahan Logika Tampilan
===================================================================================
Kelas      : PBO - Kelas A
NPM        : 22081010099
Mahasiswa  : BUDI SANTOSO
Status     : Modifikasi Mandiri Mahasiswa (Versi 2a11 Terverifikasi)
-----------------------------------------------------------------------------------

-----------------------------------------------------------------------------------
[AUDIT INVENTARIS GUDANG]: Memeriksa ketersediaan produk...
  >> [PERINGATAN]: Stok Garam Dapur Beryodium sisa 8 Bungkus 250g! Segera restock.
  >> [PERINGATAN]: Stok Biskuit Kelapa Gurih sisa 10 Pack 300g! Segera restock.
-----------------------------------------------------------------------------------

>>> MEMULAI TRANSAKSI PELANGGAN KE-1 <<<
Waktu Sistem : 2026-11-09 10:30:00
-----------------------------------------------------------------------------------
DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:
No  Kode      Nama Barang               Kategori         Stok   Satuan       Harga Satuan
-----------------------------------------------------------------------------------
1   BRG08     Susu Kental Manis         Minuman          35     Kaleng 370g  Rp 12.500
2   BRG01     Beras Ramos 5kg           Sembako          50     Karung 5kg   Rp 75.000
3   BRG18     Garam Dapur Beryodium     Bumbu Dapur      8      Bungkus 250g Rp  4.000
4   BRG15     Pewangi Pakaian Segar     Perlengkapan     45     Pouch 780ml  Rp 16.000
5   BRG03     Minyak Goreng Sawit       Sembako          30     Pouch 2L     Rp 35.000
6   BRG05     Tepung Terigu Segitiga    Sembako          25     Bungkus 1kg  Rp 13.000
7   BRG10     Biskuit Kelapa Gurih      Makanan          10     Pack 300g    Rp  9.000
8   BRG11     Sabun Mandi Antiseptik    Perlengkapan     50     Bar 85g      Rp  5.000
9   BRG16     Saus Sambal Pedas         Bumbu Dapur      60     Botol 275ml  Rp  8.500
10  BRG20     Air Mineral Galon         Minuman          40     Galon 19L    Rp 20.000
-----------------------------------------------------------------------------------

Pilih Nomor Barang (1 - 10) : 2
Masukkan Jumlah Kuantitas Beli : 1
-> Berhasil ditambahkan: Beras Ramos 5kg (1 unit) = Rp 75.000
Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : 1

Pilih Nomor Barang (1 - 10) : 5
Masukkan Jumlah Kuantitas Beli : 1
-> Berhasil ditambahkan: Minyak Goreng Sawit (1 unit) = Rp 35.000
Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : 0

===================================================================================
RINGKASAN PEMBAYARAN KONSUMEN
-----------------------------------------------------------------------------------
Total Belanja Kotor         : Rp 110.000
Diskon Belanja (5% Ganjil)  : Rp 5.500
Total Tagihan Akhir         : Rp 104.500
-----------------------------------------------------------------------------------
Masukkan Uang Pembayaran Tunai : Rp 110000
Uang Kembalian Konsumen          : Rp 5.500

===================================================================================
                              WARUNG MAKMUR JAYA
                         NOTA RESMI PENJUALAN RITEL
Waktu Transaksi : 2026-11-09 10:30:00
Kasir Bertugas  : BUDI SANTOSO (NPM: 22081010099)
-----------------------------------------------------------------------------------
No  Nama Barang               Qty     Harga Satuan         Subtotal
-----------------------------------------------------------------------------------
1   Beras Ramos 5kg           1       Rp 75.000            Rp 75.000
2   Minyak Goreng Sawit       1       Rp 35.000            Rp 35.000
-----------------------------------------------------------------------------------
Total Belanja Kotor                   : Rp 110.000
Potongan Diskon (5%)                  : Rp 5.500
Total Tagihan Akhir                   : Rp 104.500
Uang Pembayaran Tunai                 : Rp 110.000
Uang Kembalian                        : Rp 5.500
===================================================================================

Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : 0

===================================================================================
                     LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR
                                 WARUNG MAKMUR JAYA
                            Penanggung Jawab : BUDI SANTOSO
                            Waktu Penutupan  : 2026-11-09 10:30:00
===================================================================================
Jumlah Pelanggan Dilayani   : 1 Transaksi
Total Omset Penjualan       : Rp 104.500
Status Operasional Kasir    : SHIFT SELESAI (KASIR RESMI DITUTUP)
===================================================================================

===================================================================================
                       TERIMA KASIH ATAS KUNJUNGAN ANDA
                  Barang yang sudah dibeli tidak dapat ditukar
                 kecuali ada perjanjian retur maksimal 1x24 jam
                     dengan menyertakan struk transaksi sah.
===================================================================================
Pengembang : BUDI SANTOSO (NPM: 22081010099) - Kelas PBO A
Status     : Modifikasi Mandiri Berhasil Diverifikasi
===================================================================================
```

---

## 10. Format Pengumpulan Tugas

1. Mahasiswa mengumpulkan satu berkas source code hasil modifikasi sesuai bahasa yang diambil.
2. Nama berkas wajib mengikuti format:  
   `Program_Kasir_2a11_<NPM>.<cpp/java/py/js/ts/php/cs/kt/dart>`
3. Batas waktu dan portal pengumpulan disesuaikan dengan instruksi dosen pengampu.
