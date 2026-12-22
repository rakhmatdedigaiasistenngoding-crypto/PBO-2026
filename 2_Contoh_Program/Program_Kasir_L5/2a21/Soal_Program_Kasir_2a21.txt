# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Panduan Tugas Mahasiswa - Versi 2a21 (Fungsi Validasi Predikat / *Boolean Functions* & *Modular Defensive Guarding*)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Modularisasi Fungsi Lanjutan  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 16-11-2026  
**Lokasi Bisnis:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Pada Versi 2a20, Warung "Makmur Jaya" telah sukses memisahkan rumus perhitungan keuangan dari fungsi utama (`main`) ke dalam subprogram fungsi berpenilai kembali (*functions with return value*), yaitu `hitungSubtotal()` dan `hitungKembalian()`, serta menyematkan format jejak waktu sistem transaksi standar Indonesia `dd-mm-yyyy HH:mm:ss`. Pengenalan fungsi berpenilai kembali ini membuat logika matematika toko menjadi sangat rapi dan akurat.

Namun, saat meninjau kode fungsi utama (`main`), Pak Budi bersama konsultan IT-nya menyampaikan catatan penting:

> *"Mas dan Mbak Programmer, perhitungan subtotal dan kembalian kita sekarang sudah sangat rapi karena dibungkus dalam fungsi. Tapi kalau kita perhatikan di fungsi utama (`main`), kode kita masih dipenuhi oleh ekspresi logika percabangan dan perulangan yang panjang untuk memeriksa validasi input.*
> 
> *Contohnya saat kasir memeriksa nomor barang: kodenya menuliskan ekspresi `if (pilihan >= 1 && pilihan <= JUMLAH_MASTER)`. Lalu saat memeriksa kuantitas: `if (kuantitas > 0)`. Dan yang paling krusial, saat validasi pembayaran tunai konsumen: `if (uangBayar < totalTagihanBersih)`.*
> 
> *Bagi programmer pemula atau orang yang membaca kode ini, ekspresi matematis bersarang di dalam perulangan `while` tersebut terasa rumit dan membingungkan. Bisakah kondisi-kondisi pengecekan itu kita bungkus ke dalam **FUNGSI TANYA-JAWAB (PREDIKAT)** yang hanya mengembalikan jawaban **BENAR atau SALAH (`true` atau `false`)**?*
> 
> *Alangkah indahnya jika kode di fungsi `main` bisa dibaca senatural bahasa manusia, misalnya:*
> ```cpp
> while (isUangKurang(totalTagihanBersih, uangPembayaran)) {
>     cout << "Uang pembayaran kurang! Silakan bayar ulang." << endl;
> }
> ```
> *Dengan begitu, fungsi `main` akan benar-benar bersih, elegan, dan jika aturan pengecekan di masa depan berubah (misal kuantitas maksimal dibatasi 100 unit), kita cukup mengubah satu fungsi validasi predikat tersebut tanpa menyentuh alur `main` sama sekali!"*

Sebagai calon Software Engineer profesional, Anda menyambut baik tantangan tersebut. Inilah kompetensi inti pada **Versi 2a21**: memperkenalkan **Fungsi Predikat / Validasi Bertipe Logika (*Boolean Functions*)**. Fungsi ini tidak mengembalikan teks atau nominal uang, melainkan mengembalikan status kebenaran boolean (`bool`/`boolean`) untuk mengontrol alur percabangan (*decision*) dan perulangan (*loop guarding*) secara modular.

---

## 2. Analisis Kebutuhan Sistem (Software Requirements)

Berdasarkan narasi masalah di atas, sistem kasir Versi 2a21 memerlukan spesifikasi teknis berikut:

1. **Pengenalan Tipe Data Logika (*Boolean Return Type*)**:
   * Setiap bahasa pemrograman yang didukung memiliki tipe data boolean baku: `bool` di C++, C#, dan Dart; `boolean` di Java dan TypeScript; `bool` di Python dan PHP; serta `Boolean` di Kotlin.
   * Fungsi predikat bertugas mengevaluasi kondisi logika dan mengembalikan nilai kebenaran: `true` (benar) atau `false` (salah).
2. **Standar Penamaan Predikat Internasional (*Naming Conventions*)**:
   * Sesuai standar industri perangkat lunak global, fungsi boolean wajib diawali kata kerja tanya/status (*auxiliary verb*), seperti `is...`, `has...`, `can...`, atau `check...` (contoh: `isUangKurang()`, `isPilihanValid()`, `isKuantitasValid()`).
3. **Modular Defensive Input Guarding**:
   * Mengganti penulisan kondisi logika mentah (*raw conditions*) di dalam perulangan `while` dan percabangan `if` fungsi `main` dengan pemanggilan fungsi predikat.
4. **Pemberdayaan Kode Tugas Sebelumnya (*Cumulative Scaffolding*)**:
   * Mahasiswa **TIDAK PERLU** membuat program dari nol. Mahasiswa diinstruksikan untuk menyalin (*copy*) berkas tugas Versi 2a20 mereka, mempertahankan 10 inventaris yang sudah dipilih, lalu melakukan *refactoring* dengan menambahkan fungsi validasi predikat.
5. **Kebijakan Ritel & Identitas Bisnis Nyata**:
   * Tetap mencetak struk nota belanja fisik yang memuat alamat toko di seputaran kampus Universitas Teknokrat Indonesia, waktu sistem `dd-mm-yyyy`, klausul kebijakan retur barang 1x24 jam, dan nomor kontak resmi layanan konsumen.
6. **Multi-Session POS & Shift Recap**:
   * Mendukung sesi transaksi berulang multi-pelanggan, pembersihan buffer keranjang (*state reset*), dan laporan rekapitulasi shift kasir harian.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

Berikut adalah peta jalan pengembangan bertahap dari pemrograman prosedural sekuensial hingga arsitektur PBO murni:

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & matriks numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop validasi underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a (Modularisasi Fungsi & Prosedur di RAM)**:
   - **Versi 2a10**: Prosedur Murni Dekorasi (`void` tanpa parameter: header, footer, garis, jejak waktu transaksi).
   - **Versi 2a11**: Prosedur Berparameter Data (`void` dengan parameter array etalase & struk belanja berparameter).
   - **Versi 2a20**: Fungsi Berpenilai Kembali (*Function with Return Value*: kalkulasi subtotal, diskon item/transaksi, format Rupiah, dan waktu sistem `dd-mm-yyyy`).
   - 🎯 **Versi 2a21 (Fokus Modul Ini)**: **Fungsi Validasi Predikat (*Boolean Functions*: `isUangKurang()`, `isPilihanValid()`, `isKuantitasValid()`) & *Modular Defensive Guarding***.
   - **Versi 2a30**: Orkestrasi Kasir Modular Terpadu (*Clean Main Architecture* terintegrasi multi-sesi).
   - **Versi 2a40**: Manajemen Stok Dinamis & Pembatalan Item Keranjang di RAM (*In-Memory Dynamic Inventory*).
7. **Versi 2b (Operasi Berkas / File I/O & Persistensi Data)**:
   - **Versi 2b10**: Membaca Master Katalog Produk dari Berkas CSV (`katalog.csv`).
   - **Versi 2b20**: Mencatat Riwayat Transaksi Permanen (*Append Mode* `riwayat_transaksi.csv`).
   - **Versi 2b21**: Pembuatan Berkas Nota Digital Mandiri (`struk_TRX001.txt`).
   - **Versi 2b25**: Konfigurasi Pengaturan Kasir dari Berkas (`config.txt`).
   - **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
   - **Versi 2b40**: Sinkronisasi Pembaruan Stok Permanen ke Berkas.
8. **Versi 3a**: Pemrograman Berorientasi Objek Murni (Core OOP: Enkapsulasi, `Class Barang`, `Class Transaksi`, `Class Kasir`, Constructor, Getter/Setter).
9. **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO / SQLite).
10. **Versi 3c**: Pilar PBO Lanjutan (Pewarisan / *Inheritance*, Polimorfisme, Kelas Abstrak, *Interface*).
11. **Versi 3d**: Penanganan Eksepsi Terstruktur (*Robust Error & Exception Handling* dalam Objek Kasir).
12. **Versi 4a**: Antarmuka Grafis (GUI) Berbasis Pola Model-View-Controller (MVC) dipasangkan dengan Framework Resmi Bahasa.

---

## 4. Pembahasan Konseptual & Diagram Alir Sistem

### 4.1 Teori Dasar: Fungsi Validasi Predikat (*Boolean / Predicate Functions*)

Dalam rekayasa perangkat lunak, **Fungsi Predikat (*Predicate Function*)** adalah fungsi matematika yang menerima satu atau lebih parameter dan selalu mengembalikan sebuah nilai kebenaran boolean: **`true`** atau **`false`**.

#### Perbandingan Refactoring: Sebelum vs Sesudah Fungsi Predikat
Perhatikan bagaimana keterbacaan kode meningkat drastis:

* **Pendekatan Lama (Sebelum Refactoring - Raw Logic di dalam `main`)**:
```cpp
// Kode sulit dibaca sekilas karena mencampurkan operator perbandingan dan logika AND
if (pilihanNomor >= 1 && pilihanNomor <= JUMLAH_MASTER) {
    // Pilihan valid
}
if (uangBayar < totalTagihanBersih) {
    // Uang kurang
}
```

* **Pendekatan Modern Versi 2a21 (Modular Predicate Function)**:
```cpp
// Deklarasi Fungsi Predikat yang terisolasi dan mudah diuji mandiri
bool isPilihanValid(int pilihan, int jumlahMaster) {
    return (pilihan >= 1 && pilihan <= jumlahMaster);
}

bool isUangKurang(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

// Di dalam fungsi main(): Kode terbaca sangat manusiawi dan bersih!
if (isPilihanValid(pilihanNomor, JUMLAH_MASTER)) {
    // Pilihan valid
}
if (isUangKurang(totalTagihanBersih, uangBayar)) {
    // Uang kurang
}
```

> [!NOTE]
> **PEMBERITAHUAN KODE PENGUJIAN LENGKAP:**  
> Untuk menjaga alur pembahasan konseptual tetap fokus dan nyaman dibaca, modul ini hanya menampilkan cuplikan kode (*snippet*) esensial. Seluruh kode program utuh mandiri pengujian (*Standalone Unit Test Driver*) beserta rekaman keluaran terminalnya dapat Anda pelajari di **Bab 11 (Lampiran)** di akhir dokumen ini.

---

### 4.2 Diagram Alir Sistem (*Program Flowchart* Standar ISO 5807)

Diagram alir berikut menggunakan notasi baku ISO 5807 yang merefleksikan integrasi fungsi validasi predikat dalam mengendalikan percabangan dan perulangan kasir:

```mermaid
flowchart TD
    Start([MULAI: main]) --> Prep{{Inisialisasi Master Data & Akumulator Shift}}
    Prep --> CallHeader[Panggil: tampilkanHeaderProgram]
    
    CallHeader --> LoopSessionStart[Awal Perulangan Sesi: do-while]
    LoopSessionStart --> ResetBuf[Reset Buffer Keranjang & Ambil Waktu Sistem]
    ResetBuf --> CallEtalase[Panggil: tampilkanEtalase]
    
    CallEtalase --> LoopItemStart[Awal Input Item Belanja: while]
    LoopItemStart --> InpNo[/Input: pilihanNomor/]
    InpNo --> DecNo{Panggil: isPilihanValid?}
    DecNo -- FALSE --> WarnNo[/Peringatan: Pilihan Tidak Valid/] --> InpNo
    DecNo -- TRUE --> InpQty[/Input: kuantitasBeli/]
    
    InpQty --> DecQty{Panggil: isKuantitasValid?}
    DecQty -- FALSE --> WarnQty[/Peringatan: Kuantitas Minimal 1 Unit/] --> InpQty
    DecQty -- TRUE --> CalcSub[Panggil: hitungSubtotal]
    
    CalcSub --> PushCart[Simpan Item ke Buffer Keranjang Belanja]
    PushCart --> InpAdd[/Input: Tambah Barang Lain 1/0/]
    InpAdd --> DecAdd{tambahBarangLagi == 1?}
    DecAdd -- YA --> LoopItemStart
    DecAdd -- TIDAK --> CalcTotal[Hitung Total Belanja Kotor & Tagihan Bersih]
    
    CalcTotal --> InpPay[/Input: uangPembayaran/]
    InpPay --> DecPay{Panggil: isUangKurang?}
    DecPay -- TRUE: Uang Kurang --> WarnPay[/Peringatan: Uang Kurang! Hitung Selisih/] --> InpPay
    DecPay -- FALSE: Lunas --> CalcChange[Panggil: hitungKembalian]
    
    CalcChange --> PrintReceipt[/Panggil: Cetak Struk Nota Belanja Fisik/]
    PrintReceipt --> AccOmset[Akumulasi: totalOmsetHarian += tagihanBersih]
    
    AccOmset --> InpNextSession[/Input: Ada Pelanggan Berikutnya 1/0/]
    InpNextSession --> DecSession{lanjutSesiKasir == 1?}
    DecSession -- YA --> LoopSessionStart
    DecSession -- TIDAK --> PrintRecap[/Cetak Laporan Rekapitulasi Shift Kasir/]
    
    PrintRecap --> CallFooter[Panggil: tampilkanFooterProgram]
    CallFooter --> EndSession([SELESAI])
```

---

## 5. Daftar Data Inventaris Master Toko (Tabel 20 Produk Rujukan)

Berikut adalah tabel inventaris 20 produk resmi Warung Makmur Jaya:

| No | Kode Barang | Nama Produk | Kategori | Stok Gudang | Satuan / Ukuran | Harga Satuan (Rp) |
| :-: | :---: | :--- | :--- | :-: | :---: | :-: |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | 25 | Karung 5 kg | 72.500 |
| 2 | `BRG02` | Beras RojoLele Super 5 kg | Sembako | 18 | Karung 5 kg | 68.000 |
| 3 | `BRG03` | Minyak Goreng Sawit 2 L | Sembako | 40 | Pouch 2 L | 35.000 |
| 4 | `BRG04` | Minyak Goreng Kelapa 1 L | Sembako | 15 | Botol 1 L | 28.500 |
| 5 | `BRG05` | Gula Pasir Kristal Putih 1 kg | Sembako | 50 | Bungkus 1 kg | 17.500 |
| 6 | `BRG06` | Gula Merah Aren Premium 500 g | Sembako | 20 | Bungkus 500 g | 16.000 |
| 7 | `BRG07` | Teh Celup Melati Kotak | Minuman | 60 | Kotak 25 sachet | 8.000 |
| 8 | `BRG08` | Susu UHT Cokelat 1 L | Minuman | 30 | Kotak TetraPak 1 L | 18.000 |
| 9 | `BRG09` | Kopi Bubuk Robusta Lampung 250 g | Minuman | 35 | Pouch 250 g | 22.500 |
| 10 | `BRG10` | Biskuit Gandum Kaleng | Makanan Ringan | 12 | Kaleng 400 g | 27.000 |
| 11 | `BRG11` | Mie Instan Kuah Kari Ayam | Makanan Cepat Saji | 120 | Bungkus 75 g | 3.500 |
| 12 | `BRG12` | Mie Instan Goreng Spesial | Makanan Cepat Saji | 150 | Bungkus 85 g | 3.500 |
| 13 | `BRG13` | Sabun Mandi Batang Herbal | Perlengkapan Rumah | 45 | Batang 85 g | 5.500 |
| 14 | `BRG14` | Deterjen Bubuk Bersih Cemerlang 1 kg | Perlengkapan Rumah | 25 | Kantong 1 kg | 19.500 |
| 15 | `BRG15` | Cairan Pencuci Piring Jeruk Nipis 800 ml | Perlengkapan Rumah | 30 | Pouch 800 ml | 14.000 |
| 16 | `BRG16` | Pasta Gigi Perlindungan Total 150 g | Perlengkapan Rumah | 40 | Tube 150 g | 12.500 |
| 17 | `BRG17` | Sabun Mandi Cair Antibakteri 450 ml | Perlengkapan Rumah | 22 | Pouch Refill 450 ml | 22.000 |
| 18 | `BRG18` | Sampo Rambut Lembut 170 ml | Perlengkapan Rumah | 18 | Botol 170 ml | 21.000 |
| 19 | `BRG19` | Kecap Manis Botol 550 ml | Sembako | 28 | Botol 550 ml | 19.000 |
| 20 | `BRG20` | Air Mineral Galon 19 L | Minuman | 50 | Galon 19 L | 20.000 |

---

## 6. PUSAT INSTRUKSI & SPESIFIKASI TUGAS MAHASISWA (CENTRALIZED SPECIFICATION)

> [!IMPORTANT]
> **KLAUSUL PEMBERDAYAAN KODE SEBELUMNYA (*CUMULATIVE REFACTORING*):**  
> Mahasiswa **DIPERBOLEHKAN DAN SANGAT DISARANKAN** menggunakan source code tugas **Versi 2a20** yang telah Anda selesaikan sebelumnya sebagai fondasi dasar!  
> Anda **TIDAK PERLU** membuat program dari nol:
> 1. Salin berkas tugas Anda `Program_Kasir_2a20_<NPM>` menjadi `Program_Kasir_2a21_<NPM>`.
> 2. Tetap pertahankan 10 produk pilihan etalase Anda beserta array stok dan satuannya.
> 3. Lakukan *refactoring*: gantikan kondisi pengecekan mentah pada perulangan/percabangan di `main()` dengan memanggil fungsi-fungsi validasi predikat boolean yang telah ditentukan di bawah ini.

---

### A. Fitur pada Program Contoh (Baseline Dosen)

Program acuan dosen pada Versi 2a21 mengimplementasikan baseline berikut:

| No | Komponen Baseline | Jenis Subprogram / Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Master Produk Baseline** | Array Data Paralel | Memuat 4 barang acak baru (No. Urut Ganjil-Genap):<br>1. `BRG05`: Gula Pasir 1 kg (Rp 17.500)<br>2. `BRG08`: Susu UHT Cokelat 1 L (Rp 18.000)<br>3. `BRG17`: Sabun Mandi Cair 450 ml (Rp 22.000)<br>4. `BRG02`: Beras RojoLele 5 kg (Rp 68.000) | Menunjukkan susunan non-sekuensial baru yang berbeda dari versi sebelumnya. |
| 2 | **The Missing Code** | Penghilangan Atribut | Atribut Stok Gudang (`int`) dan Satuan Ukuran (`string`) sengaja dihilangkan. | Melatih mahasiswa melengkapi struktur array mandiri. |
| 3 | **Prosedur Dekoratif** | Prosedur (`void`) | 1. `cetakGarisPemisah(char, int)`<br>2. `tampilkanHeaderProgram()`<br>3. `tampilkanFooterProgram()`<br>4. `tampilkanEtalase(kode, nama, kategori, harga, n)` | Standar antarmuka konsol dan modularitas etalase 5 kolom. |
| 4 | **Fungsi Nilai Kembali** | Fungsi Matematis & Waktu | 1. `hitungSubtotal(harga, qty) -> int`<br>2. `hitungKembalian(tagihan, bayar) -> int`<br>3. `dapatkanWaktuSistem() -> string` (`dd-mm-yyyy HH:mm:ss`) | Kalkulasi belanja presisi dan jejak audit waktu transaksi Indonesia. |
| 5 | **Fungsi Predikat Baru** | Fungsi Logika (`bool`) | 1. `isUangKurang(int totalTagihan, int uangBayar) -> bool`: Mengembalikan `true` jika `uangBayar < totalTagihan`.<br>2. `isPilihanValid(int pilihan, int jumlahMaster) -> bool`: Mengembalikan `true` jika `pilihan >= 1 && pilihan <= jumlahMaster`.<br>3. `isKuantitasValid(int kuantitas) -> bool`: Mengembalikan `true` jika `kuantitas > 0`. | Modular Defensive Input Guarding; menggantikan ekspresi logika mentah di `main`. |
| 6 | **Arsitektur Multi-Session** | Loop `do-while` | Menangani transaksi berulang multi-pelanggan, pembersihan buffer keranjang, dan akumulasi omset shift. | Simulasi aplikasi kasir POS dunia nyata. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

Mahasiswa wajib memodifikasi program acuan di atas sesuai tabel matriks tugas spesifik berikut:

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TSK-2A21-01** | **Master Etalase 10 Produk** | Data Array Mandiri | Menambahkan 6 produk baru bebas dari tabel 20 master produk sehingga etalase mahasiswa memiliki **tepat 10 produk acak**. (Bisa langsung memakai 10 produk dari Versi 2a20). | - | Array master produk terisi 10 item lengkap. |
| **TSK-2A21-02** | **Atribut yang Hilang** | Data Array `_NPM` | Menambahkan array `stokGudang_NPM[]` bertipe `int` dan `satuanBarang_NPM[]` bertipe `string` berakhiran NPM. | - | Data stok dan satuan terintegrasi di inventaris. |
| **TSK-2A21-03** | **Modifikasi Prosedur Etalase** | Prosedur `void` | Memodifikasi `tampilkanEtalase_NPM(...)` untuk mencetak tabel katalog produk menjadi **7 kolom rapi**: `No | Kode | Nama Barang | Kategori | Stok | Satuan | Harga Satuan`. | Array kode, nama, kategori, stok, satuan, harga, dan jumlahMaster. | Mencetak tabel 7 kolom simetris ke terminal. |
| **TSK-2A21-04** | **Fungsi Predikat Mandiri 1: `isStokMencukupi_NPM`** | Fungsi Boolean (`bool`) | Mengevaluasi apakah stok gudang mencukupi kuantitas pembelian. Mengembalikan `true` jika `stokTersedia >= kuantitasBeli`, dan `false` jika stok habis/kurang. Fungsi ini wajib dipanggil sebelum item dimasukkan ke keranjang belanja! | `int stokTersedia, int kuantitasBeli` | `bool`: `true` jika stok cukup, `false` jika tidak cukup. |
| **TSK-2A21-05** | **Fungsi Predikat Mandiri 2: `isDiskonTersedia_NPM`** | Fungsi Boolean (`bool`) | Mengevaluasi apakah total belanja kotor berhak mendapatkan diskon. Mengembalikan `true` jika `totalBelanjaKotor >= 100000`, dan `false` jika `< 100000`. | `int totalBelanjaKotor` | `bool`: `true` jika berhak diskon, `false` jika tidak. |
| **TSK-2A21-06** | **Fungsi Predikat Mandiri 3: `isKonfirmasiValid_NPM`** | Fungsi Boolean (`bool`) | Mengevaluasi validitas input konfirmasi kasir (angka `1` atau `0`). Mengembalikan `true` jika input bernilai `1` atau `0`, dan `false` jika selain itu. Wajib dipakai pada konfirmasi tambah belanja dan sesi kasir berikutnya. | `int inputKonfirmasi` | `bool`: `true` jika input bernilai 1 atau 0. |
| **TSK-2A21-07** | **Fungsi Diskon Transaksi NPM** | Fungsi Matematis (`int`) | Menghitung potongan diskon jika `isDiskonTersedia_NPM` bernilai `true`: Diskon 5% untuk NPM Ganjil, Diskon 10% untuk NPM Genap. Jika `false`, diskon bernilai 0. | `int totalBelanjaKotor, string npmMahasiswa` | `int`: Nilai rupiah potongan diskon. |
| **TSK-2A21-08** | **Fungsi Format Rupiah** | Fungsi Teks (`string`) | Mengubah nominal integer menjadi format string Rupiah dengan pemisah titik ribuan (contoh: `75000` menjadi `"Rp 75.000"`). | `int nominal` | `string`: Representasi mata uang Rupiah. |
| **TSK-2A21-09** | **Prosedur Cetak Struk Belanja** | Prosedur Struk (`void`) | Mencetak nota belanja fisik konsumen yang rapi. Seluruh nominal wajib diformat via `formatRupiah_NPM`. Bagian bawah struk wajib memuat kebijakan retur toko 1x24 jam dan kontak WhatsApp resmi. | Data keranjang, waktu transaksi, kasir, tagihan, bayar, kembali. | Mencetak nota struk belanja konsumen ke konsol. |
| **TSK-2A21-10** | **Prosedur Reset Keranjang** | Prosedur Utilitas (`void`) | Membersihkan buffer keranjang belanja dan mereset indeks item menjadi `0` di awal setiap sesi transaksi. | Buffer array keranjang, pointer/referensi jumlahItem. | State keranjang kembali kosong dan bersih. |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
* **Header Program**: Menampilkan nama program Versi 2a21, watermark Nama Pengembang, NPM, dan Kelas Mahasiswa.
* **Footer Program**: Menampilkan status penutupan shift kasir, Nama Lengkap Mahasiswa, NPM, dan Kelas Mahasiswa.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas Jawaban
* Setiap variabel mandiri baru dan subprogram modifikasi wajib diberi akhiran NPM (contoh: `isStokMencukupi_1234567()`, `stokGudang_1234567[]`).
* Berkas source code yang dikumpulkan wajib dinamai dengan format: `Program_Kasir_2a21_<NPM>.<ext>` (contoh: `Program_Kasir_2a21_22081010099.cpp`).

### E. Batasan Ketat Pengerjaan (*Strict Constraints*)
* ❌ **DILARANG** menggunakan konsep PBO / Class buatan sendiri (seperti `class Barang` atau `class Kasir`). Seluruh kode wajib diselesaikan dalam paradigma prosedural terstruktur modular.
* ❌ **DILARANG** menuliskan kondisi perulangan validasi mentah secara berulang di dalam `main()`; wajib mendelegasikannya ke fungsi-fungsi predikat boolean.
* ❌ **DILARANG** menggunakan library eksternal yang tidak standar.

---

### F. Checklist Evaluasi Mandiri Mahasiswa

Sebelum mengumpulkan tugas, pastikan Anda memeriksa kelengkapan kode menggunakan tabel ceklis berikut:

| No | Kriteria Evaluasi Mandiri | Status Pengerjaan |
| :-: | :--- | :---: |
| 1 | File program dinamai sesuai format: `Program_Kasir_2a21_<NPM>.<ext>`. | [ ] Selesai |
| 2 | Header dan Footer program memuat Kelas, NPM, dan Nama Lengkap mahasiswa. | [ ] Selesai |
| 3 | Katalog etalase memuat tepat 10 barang acak bebas dari tabel 20 master produk. | [ ] Selesai |
| 4 | Array `stokGudang_NPM[]` dan `satuanBarang_NPM[]` terdefinisi dan tercetak rapi di etalase 7 kolom. | [ ] Selesai |
| 5 | Fungsi predikat `isPilihanValid`, `isKuantitasValid`, dan `isUangKurang` terimplementasi dan dipanggil di `main`. | [ ] Selesai |
| 6 | Fungsi predikat mandiri `isStokMencukupi_NPM`, `isDiskonTersedia_NPM`, dan `isKonfirmasiValid_NPM` berfungsi akurat. | [ ] Selesai |
| 7 | Fungsi `hitungDiskonTransaksi_NPM` bekerja sesuai paritas digit terakhir NPM (5% Ganjil / 10% Genap). | [ ] Selesai |
| 8 | Fungsi `formatRupiah_NPM` digunakan pada seluruh pencetakan nilai nominal mata uang. | [ ] Selesai |
| 9 | Struk belanja fisik mencetak alamat seputaran kampus Teknokrat, kebijakan retur 1x24 jam, dan nomor WhatsApp. | [ ] Selesai |
| 10 | Seluruh skenario pengujian mandiri pada Bab 8 telah diuji dan menghasilkan status **PASS**. | [ ] Selesai |

---

## 7. Glosarium Istilah IT & Pemrograman

Berikut adalah tabel istilah teknis yang digunakan di dalam modul Versi 2a21:

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Fungsi Predikat (*Predicate Function*)** | Fungsi khusus yang mengevaluasi suatu kondisi logika dan mengembalikan nilai kebenaran boolean (`true` atau `false`). |
| 2 | **Tipe Data Boolean (`bool`)** | Tipe data primitif logika yang hanya memiliki dua kemungkinan nilai: benar (`true` / 1) atau salah (`false` / 0). |
| 3 | **Pemberdayaan Kode (*Cumulative Scaffolding*)** | Metode pembelajaran berkesinambungan di mana kode versi sebelumnya dijadikan fondasi untuk dikembangkan lebih lanjut tanpa harus mengetik ulang dari nol. |
| 4 | **Perbaikan Struktur Kode (*Refactoring*)** | Proses restrukturisasi source code internal perangkat lunak untuk meningkatkan keterbacaan (*readability*) dan modularitas tanpa mengubah perilaku eksternal sistem. |
| 5 | **Pengamanan Menu (*Menu Guarding*)** | Teknik pemrograman defensif yang mengunci perulangan input hingga pengguna memasukkan pilihan data yang valid sesuai batasan sistem. |
| 6 | **Pelewatan Parameter (*Parameter Passing*)** | Mekanisme pengiriman data dari baris pemanggil (*caller*) ke dalam fungsi/prosedur penerima melalui parameter formal. |
| 7 | **Audit Jejak Rekam (*Audit Trail*)** | Kronologi pencatatan data dan waktu sistem transaksi yang dapat dilacak secara akurat untuk keperluan verifikasi akuntansi dan kepatuhan hukum ritel. |
| 8 | **Pengujian Kotak Hitam (*Black Box Testing*)** | Metode pengujian perangkat lunak yang berfokus pada evaluasi input dan output tanpa perlu menganalisis struktur internal algoritma kode secara langsung. |

---

## 8. Panduan Pengujian Mandiri Mahasiswa (*Black Box Testing Suite*)

Mahasiswa wajib menguji kebenaran programnya menggunakan tabel skenario pengujian berikut sebelum mengumpulkan tugas:

| ID Uji | Kategori Uji | Fitur yang Diuji | Skenario Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Kelulusan |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC-2A21-01** | **Predikat Pilihan Menu** | Evaluasi `isPilihanValid(...)`. | Input Pilihan: `0`, lalu `15`, lalu `2`. | Input `0` dan `15` tertolak dengan pesan: `>> [PERINGATAN]: Pilihan tidak valid!`. Input `2` diterima dan lanjut ke kuantitas. | **PASS** jika hanya angka 1-10 yang lolos. |
| **TC-2A21-02** | **Predikat Kuantitas Beli** | Evaluasi `isKuantitasValid(...)`. | Input Kuantitas: `-5`, lalu `0`, lalu `2`. | Input `-5` dan `0` tertolak dengan pesan: `>> [PERINGATAN]: Kuantitas minimal 1 unit!`. Input `2` diterima. | **PASS** jika hanya kuantitas > 0 yang lolos. |
| **TC-2A21-03** | **Predikat Stok Gudang** | Evaluasi `isStokMencukupi_NPM(...)`. | Beli barang dengan stok tersisa 18 unit, masukkan kuantitas: `20`. | Sistem menolak dengan pesan peringatan: Stok tidak mencukupi (Tersedia: 18 unit). Item tidak masuk ke keranjang. | **PASS** jika transaksi melebihi stok ditolak. |
| **TC-2A21-04** | **Predikat Hak Diskon** | Evaluasi `isDiskonTersedia_NPM(...)` & hitung diskon NPM. | Total kotor: Rp 136.000 (>= Rp 100.000). | `isDiskonTersedia` bernilai `true`. Diskon terhitung tepat: 5% untuk NPM Ganjil (Rp 6.800) atau 10% untuk NPM Genap (Rp 13.600). | **PASS** jika persentase diskon cocok dengan NPM. |
| **TC-2A21-05** | **Predikat Validasi Uang** | Evaluasi `isUangKurang(...)`. | Tagihan Bersih: Rp 122.400.<br>Input 1: `100000` (Kurang).<br>Input 2: `150000` (Lunas). | Input `100000` tertolak: `Uang pembayaran kurang Rp 22.400!`. Input `150000` diterima, kembalian terhitung: Rp 27.600. | **PASS** jika uang kurang tertolak dan uang cukup lolos. |
| **TC-2A21-06** | **Predikat Fast-Key Menu** | Evaluasi `isKonfirmasiValid_NPM(...)`. | Konfirmasi belanja: input `5`, lalu `1`. | Input `5` tertolak: `Ketik 1 untuk tambah, atau 0 jika selesai`. Input `1` meloloskan perulangan belanja. | **PASS** jika hanya angka 1 atau 0 yang diterima. |
| **TC-2A21-07** | **Multi-Session Continuity** | Reset keranjang belanja & kontinuitas kasir. | Selesai Sesi 1, pilih `1` (Sesi 2). Belanja 1 barang, lalu bayar dan pilih `0` (Tutup Kasir). | Keranjang belanja pada Sesi 2 terbukti bersih (*zero leakage*) dari transaksi Sesi 1. | **PASS** jika sesi berjalan mulus dan keranjang bersih. |
| **TC-2A21-08** | **Rekapitulasi Shift Kasir** | Akumulasi omset dan footer identitas. | Kasir ditutup (`0`). | Laporan rekapitulasi mencetak total omset gabungan Sesi 1 + Sesi 2 secara presisi, diikuti oleh banner footer pengembang. | **PASS** jika akumulasi omset akurat dan footer tercetak. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi visual keluaran terminal program mahasiswa yang telah dimodifikasi secara lengkap:

```text
=================================================================
             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)
  Modul Fungsi Validasi Predikat (Boolean) & Modular Defensive Guarding
=================================================================
Pengembang : BUDI SANTOSO (NPM: 22081010099)
Kelas      : PBO - Kelas A
Status     : Tugas Mahasiswa Versi 2a21 (Modular Prosedural Menuju PBO)
-----------------------------------------------------------------

>>> MEMULAI TRANSAKSI PELANGGAN KE-1 <<<
Waktu Sistem : 16-11-2026 10:30:00
-----------------------------------------------------------------
DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:
-------------------------------------------------------------------------------------------------
No  Kode      Nama Barang               Kategori            Stok  Satuan            Harga Satuan
-------------------------------------------------------------------------------------------------
1   BRG01     Beras Ramos Pandan 5 kg   Sembako             25    Karung 5 kg       Rp 72.500
2   BRG02     Beras RojoLele Super 5 kg Sembako             18    Karung 5 kg       Rp 68.000
3   BRG03     Minyak Goreng Sawit 2 L   Sembako             40    Pouch 2 L         Rp 35.000
4   BRG05     Gula Pasir Kristal 1 kg   Sembako             50    Bungkus 1 kg      Rp 17.500
5   BRG07     Teh Celup Melati Kotak    Minuman             60    Kotak 25 sachet   Rp 8.000
6   BRG08     Susu UHT Cokelat 1 L      Minuman             30    TetraPak 1 L      Rp 18.000
7   BRG11     Mie Instan Kuah Kari Ayam Cepat Saji          120   Bungkus 75 g      Rp 3.500
8   BRG14     Deterjen Bubuk Bersih 1kg Perlengkapan        25    Kantong 1 kg      Rp 19.500
9   BRG17     Sabun Mandi Cair 450 ml   Perlengkapan        22    Refill 450 ml     Rp 22.000
10  BRG20     Air Mineral Galon 19 L    Minuman             50    Galon 19 L        Rp 20.000
-------------------------------------------------------------------------------------------------

Pilih Nomor Barang (1 - 10) : 2
Masukkan Jumlah Kuantitas Beli : 2
>> Item berhasil ditambahkan: 2 x Rp 68.000 = Rp 136.000

Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): 0

Total Belanja Kotor                             : Rp 136.000
Diskon Transaksi Mahasiswa (10% - NPM Genap)    : Rp 13.600
TOTAL TAGIHAN BERSIH                            : Rp 122.400
-----------------------------------------------------------------
Masukkan Uang Tunai Pembayaran (Rp) : 100000
>> [PERINGATAN]: Uang pembayaran kurang Rp 22.400! Silakan bayar ulang.
Masukkan Uang Tunai Pembayaran (Rp) : 150000

-----------------------------------------------------------------
                            WARUNG MAKMUR JAYA
      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
                   (Seputaran Kampus Teknokrat Indonesia)
-----------------------------------------------------------------
Waktu Transaksi : 16-11-2026 10:30:00
Kasir Bertugas  : BUDI SANTOSO (22081010099)
-----------------------------------------------------------------
No. Nama Barang                    Harga Satuan   Qty       Subtotal
-----------------------------------------------------------------
1.  Beras RojoLele Super 5 kg         Rp 68.000     2     Rp 136.000
-----------------------------------------------------------------
Total Belanja Kotor                             : Rp 136.000
Diskon Transaksi (10% - NPM Genap)              : Rp 13.600
TOTAL TAGIHAN BERSIH                            : Rp 122.400
-----------------------------------------------------------------
Uang Tunai Diterima                             : Rp 150.000
Uang Kembalian                                  : Rp 27.600
=================================================================
              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA
      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)
-----------------------------------------------------------------
INFORMASI & KEBIJAKAN TOKO:
1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).
2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.
=================================================================

[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

=================================================================
               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR
=================================================================
Waktu Penutupan Shift       : 16-11-2026 10:30:00
Kasir Bertugas              : BUDI SANTOSO (NPM: 22081010099)
Jumlah Pelanggan Dilayani   : 1 Transaksi
Total Omset Penjualan Bersih: Rp 122.400
=================================================================

=================================================================
                  STATUS SESI KASIR TELAH DITUTUP
=================================================================
Pengembang : BUDI SANTOSO
NPM        : 22081010099
Kelas      : PBO - Kelas A
Status     : Sesi Shift Kasir Berakhir dengan Aman (Versi 2a21)
=================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Format Nama Berkas**:
   `Program_Kasir_2a21_<NPM>.<ekstensi>`  
   *(Contoh: `Program_Kasir_2a21_22081010099.cpp`, `Program_Kasir_2a21_22081010099.java`, dst)*.
2. **Media Pengumpulan**:
   Unggah berkas kode sumber ke Google Classroom / LMS resmi universitas pada slot penugasan **Versi 2a21**.
3. **Batas Akhir (*Deadline*)**:
   Sesuai kesepakatan kontrak perkuliahan dan instruksi dosen pengampu.

---

## 11. LAMPIRAN: Kode Program Utuh Mandiri Pengujian (*Standalone Unit Test Driver*)

Berikut adalah kode mandiri yang dapat digunakan mahasiswa untuk menguji keakuratan seluruh fungsi validasi predikat boolean secara independen sebelum dihubungkan ke sistem utama kasir:

```cpp
/**
 * ============================================================================
 * STANDALONE UNIT TEST DRIVER: PENGUJIAN FUNGSI PREDIKAT (VERSI 2a21)
 * ============================================================================
 */
#include <iostream>
#include <string>
#include <cassert>

using namespace std;

// 1. Fungsi Predikat Baseline Dosen
bool isPilihanValid(int pilihan, int jumlahMaster) {
    return (pilihan >= 1 && pilihan <= jumlahMaster);
}

bool isKuantitasValid(int kuantitas) {
    return (kuantitas > 0);
}

bool isUangKurang(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

// 2. Fungsi Predikat Tugas Mahasiswa
bool isStokMencukupi_Demo(int stokTersedia, int kuantitasBeli) {
    return (stokTersedia >= kuantitasBeli);
}

bool isDiskonTersedia_Demo(int totalBelanjaKotor) {
    return (totalBelanjaKotor >= 100000);
}

bool isKonfirmasiValid_Demo(int inputKonfirmasi) {
    return (inputKonfirmasi == 1 || inputKonfirmasi == 0);
}

int main() {
    cout << "=================================================" << endl;
    cout << "  UNIT TESTING MANDIRI FUNGSI PREDIKAT V2a21     " << endl;
    cout << "=================================================" << endl;

    // Test 1: isPilihanValid
    assert(isPilihanValid(1, 10) == true);
    assert(isPilihanValid(10, 10) == true);
    assert(isPilihanValid(0, 10) == false);
    assert(isPilihanValid(11, 10) == false);
    cout << "[TEST 1] isPilihanValid .................... [PASS]" << endl;

    // Test 2: isKuantitasValid
    assert(isKuantitasValid(1) == true);
    assert(isKuantitasValid(10) == true);
    assert(isKuantitasValid(0) == false);
    assert(isKuantitasValid(-5) == false);
    cout << "[TEST 2] isKuantitasValid .................. [PASS]" << endl;

    // Test 3: isUangKurang
    assert(isUangKurang(50000, 40000) == true);
    assert(isUangKurang(50000, 50000) == false);
    assert(isUangKurang(50000, 60000) == false);
    cout << "[TEST 3] isUangKurang ...................... [PASS]" << endl;

    // Test 4: isStokMencukupi
    assert(isStokMencukupi_Demo(18, 5) == true);
    assert(isStokMencukupi_Demo(18, 18) == true);
    assert(isStokMencukupi_Demo(18, 20) == false);
    cout << "[TEST 4] isStokMencukupi ................... [PASS]" << endl;

    // Test 5: isDiskonTersedia
    assert(isDiskonTersedia_Demo(100000) == true);
    assert(isDiskonTersedia_Demo(150000) == true);
    assert(isDiskonTersedia_Demo(99999) == false);
    cout << "[TEST 5] isDiskonTersedia .................. [PASS]" << endl;

    // Test 6: isKonfirmasiValid
    assert(isKonfirmasiValid_Demo(1) == true);
    assert(isKonfirmasiValid_Demo(0) == true);
    assert(isKonfirmasiValid_Demo(2) == false);
    assert(isKonfirmasiValid_Demo(-1) == false);
    cout << "[TEST 6] isKonfirmasiValid ................. [PASS]" << endl;

    cout << "=================================================" << endl;
    cout << "  SELURUH UNIT TEST FUNGSI PREDIKAT 100% SUKSES! " << endl;
    cout << "=================================================" << endl;
    return 0;
}
```

**Hasil Keluaran Terminal Pengujian Unit Mandiri:**
```text
=================================================
  UNIT TESTING MANDIRI FUNGSI PREDIKAT V2a21     
=================================================
[TEST 1] isPilihanValid .................... [PASS]
[TEST 2] isKuantitasValid .................. [PASS]
[TEST 3] isUangKurang ...................... [PASS]
[TEST 4] isStokMencukupi ................... [PASS]
[TEST 5] isDiskonTersedia .................. [PASS]
[TEST 6] isKonfirmasiValid ................. [PASS]
=================================================
  SELURUH UNIT TEST FUNGSI PREDIKAT 100% SUKSES! 
=================================================
```
