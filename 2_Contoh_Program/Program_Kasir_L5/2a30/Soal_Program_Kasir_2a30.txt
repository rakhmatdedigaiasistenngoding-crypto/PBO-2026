# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Panduan Tugas Mahasiswa - Versi 2a30 (Orkestrasi Kasir Modular Terpadu & *Clean Main Architecture*)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Dekomposisi Fungsi & Prosedur Tingkat Lanjut  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) 2026 / 2027  
**Tanggal Rilis Modul:** 16-11-2026  
**Lokasi Bisnis:** Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (Seputaran Kampus Universitas Teknokrat Indonesia)  

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Pada Versi 2a21, Warung "Makmur Jaya" telah berhasil menerapkan fungsi validasi predikat (*boolean functions*) seperti `isPilihanValid()`, `isKuantitasValid()`, dan `isUangKurang()`. Pemisahan logika pengecekan kondisi tersebut membuat kode menjadi jauh lebih aman dari kesalahan input.

Namun, saat Pak Budi bersama tim arsitek software meninjau file kode program secara menyeluruh, mereka menemukan satu permasalahan fundamental dalam struktur kode:

> *"Mas dan Mbak Programmer, fungsi kalkulasi dan fungsi validasi kita sudah sangat lengkap dan rapi di atas. Tapi coba kita lihat fungsi utama (`main`):*
> 
> *Di dalam fungsi `main()`, ternyata perulangan `do-while` sesi kasir masih memuat lebih dari 80 baris kode! Di sana masih bertumpuk logika deklarasi buffer keranjang, pemanggilan etalase, loop input barang belanjaan, konfirmasi belanja, kalkulasi kotor-bersih, perulangan pembayaran tunai, hingga pencetakan nota fisik dan rekapitulasi shift.*
> 
> *Akibatnya, fungsi `main()` kita menjadi gemuk (*bloated main*) dan mencampuradukkan alur kerja tingkat tinggi (*high-level workflow*) dengan detail teknis operasional transaksi tingkat rendah.*
> 
> *Di standar industri perangkat lunak modern, fungsi `main()` seharusnya bertindak murni sebagai **KONDUKTOR / ORKESTRATOR TINGKAT TINGGI**. Fungsi `main()` tidak boleh tahu bagaimana detail keranjang diisi atau bagaimana uang bayar divalidasi.*
> 
> *Bisakah seluruh alur pelayanan satu orang pelanggan—mulai dari menampilkan etalase, input keranjang belanja, validasi pembayaran, hingga cetak struk—kita bungkus ke dalam satu subprogram mandiri, misalnya:*
> ```cpp
> int layaniTransaksiPelanggan(int nomorPelanggan, ...);
> ```
> *Fungsi ini menjalankan seluruh proses transaksi untuk pelanggan tersebut, lalu di akhir proses **MELEMPARKAN KEMBALI (RETURN)** nilai nominal tagihan belanja bersih yang berhasil dilunasi konsumen.*
> 
> *Dengan begitu, perulangan sesi di `main()` hanya bertugas sederhana:*
> ```cpp
> do {
>     totalPelangganDilayani++;
>     int tagihanSesi = layaniTransaksiPelanggan(totalPelangganDilayani, ...);
>     totalOmsetHarian += tagihanSesi;
> } while (isKonfirmasiValid(lanjutSesiKasir) && lanjutSesiKasir == 1);
> ```
> *Begitu juga dengan laporan penutupan kasir, cukup didelegasikan ke prosedur terpisah: `cetakLaporanRekapitulasi(...)`.*
> 
> *Hasilnya: fungsi `main()` kita akan menjadi luar biasa bersih, elegan, dan panjangnya **kurang dari 30 baris kode**!"*

Sebagai Software Engineer profesional, Anda menyadari bahwa permintaan Pak Budi adalah penerapan prinsip rekayasa perangkat lunak tingkat lanjut: **Clean Main Architecture**, **High-Level Flow Orchestration**, dan **Separation of Concerns (SoC)**. Inilah kompetensi puncak pada **Versi 2a30**: menyatukan seluruh komponen modular (prosedur dekoratif, fungsi kalkulasi, dan fungsi predikat) ke dalam arsitektur program yang terorkestrasi rapi sebelum mahasiswa melangkah ke manajemen inventaris dinamis di RAM (Versi 2a40) dan operasi berkas permanen (Seri 2b).

---

## 2. Analisis Kebutuhan Sistem (Software Requirements)

Berdasarkan narasi masalah di atas, sistem kasir Versi 2a30 memerlukan spesifikasi teknis berikut:

1. **Subprogram Orkestrasi Sesi Transaksi Pelanggan**:
   * Seluruh siklus pelayanan belanja untuk satu orang konsumen didekomposisi dari `main()` ke dalam satu fungsi mandiri:
     `layaniTransaksiPelanggan(...) -> int`.
   * Fungsi ini menerima nomor urut pelanggan, data inventaris toko, serta parameter terkait. Di dalamnya mengelola buffer keranjang, input barang, validasi predikat, pembayaran, dan cetak nota.
   * Di akhir transaksi, fungsi mengembalikan nilai integer nominal tagihan bersih (*return value*) ke fungsi pemanggil (`main()`) untuk diakumulasikan ke omset harian.
2. **Prosedur Rekapitulasi Penutupan Shift Kasir**:
   * Blok pencetakan laporan akhir shift kasir dipindahkan dari `main()` ke prosedur tersendiri:
     `cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuTutup) -> void`.
3. **Arsitektur Fungsi Utama Bersih (*Clean Main Routine*)**:
   * Fungsi `main()` tidak lagi memuat perulangan input barang atau detail kalkulasi teknis. Panjang fungsi `main()` dibatasi secara ketat (**maksimal 35 baris kode**).
   * Fungsi `main()` murni memanggil `tampilkanHeaderProgram()`, menjalankan loop orkestrasi `layaniTransaksiPelanggan()`, mengakumulasi omset harian, memanggil `cetakLaporanRekapitulasi()`, dan menutup via `tampilkanFooterProgram()`.
4. **Pemberdayaan Kode Tugas Sebelumnya (*Cumulative Scaffolding*)**:
   * Mahasiswa **TIDAK PERLU** membuat program dari nol. Mahasiswa menyalin berkas tugas Versi 2a21 mereka, mempertahankan 10 inventaris yang sudah dipilih beserta array stok dan satuannya, lalu melakukan *refactoring* modularisasi sesi transaksi.
5. **Kebijakan Perlindungan Konsumen & Identitas Ritel Nyata**:
   * Struk belanja fisik tetap mencantumkan alamat toko di seputaran kampus Universitas Teknokrat Indonesia, waktu transaksi format Indonesia `dd-mm-yyyy`, garansi penukaran barang 1x24 jam, dan nomor kontak resmi WhatsApp.
6. **Multi-Session Continuity**:
   * Sistem kasir mendukung pelayanan berkesinambungan multi-pelanggan dengan kebersihan buffer transaksi (*zero data leakage*) antar-sesi.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

Berikut adalah peta jalan lengkap pengembangan bertahap dari prosedural sekuensial hingga arsitektur PBO murni:

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & matriks numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop validasi underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a (Modularisasi Fungsi & Prosedur di RAM)**:
   - **Versi 2a10**: Prosedur Murni Dekorasi (`void` tanpa parameter: header, footer, garis, jejak waktu transaksi).
   - **Versi 2a11**: Prosedur Berparameter Data (`void` dengan parameter array etalase & struk belanja berparameter).
   - **Versi 2a20**: Fungsi Berpenilai Kembali (*Function with Return Value*: kalkulasi subtotal, diskon item/transaksi, format Rupiah, dan waktu sistem `dd-mm-yyyy`).
   - **Versi 2a21**: Fungsi Validasi Predikat (*Boolean Functions*: `isUangKurang()`, `isPilihanValid()`, `isKuantitasValid()`) & *Modular Defensive Guarding*.
   - 🎯 **Versi 2a30 (Fokus Modul Ini)**: **Orkestrasi Kasir Modular Terpadu (*Clean Main Architecture* & Dekomposisi Sesi Transaksi Mandiri)**.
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

### 4.1 Teori Dasar: Arsitektur Fungsi Utama Bersih (*Clean Main Architecture*)

Dalam rekayasa perangkat lunak profesional, **Clean Main Architecture** adalah prinsip di mana fungsi utama (`main`) bertindak sebagai manajer eksekutif (*High-Level Coordinator*). Fungsi `main` hanya mengetahui **urutan langkah besar (alur bisnis)** tanpa perlu mengetahui implementasi baris per baris.

#### Perbandingan Refactoring: Sebelum vs Sesudah Versi 2a30

* **Sebelum Versi 2a30 (Monolitik `main` ~ 150 Baris)**:
  Fungsi `main` memuat:
  - Inisialisasi inventaris
  - Banner header
  - Perulangan sesi kasir `do-while`:
    * Alokasi buffer keranjang
    * Perulangan input barang `while`
    * Pengecekan predikat
    * Perulangan pembayaran `while`
    * Pencetakan nota struk belanja
    * Akumulasi omset
    * Pengecekan lanjut sesi kasir
  - Rekapitulasi tutup shift kasir
  - Banner footer

* **Setelah Versi 2a30 (Clean Main < 30 Baris)**:
  Fungsi `main` hanya memuat:
```cpp
int main() {
    // 1. Inisialisasi Master Data & Akumulator
    const int JUMLAH_MASTER = 4;
    // ... deklarasi array inventaris ...
    int totalPelanggan = 0, totalOmset = 0, lanjutKasir = 1;

    // 2. Banner Pembuka
    tampilkanHeaderProgram();

    // 3. Orkestrasi Sesi Kasir Multi-Pelanggan
    do {
        totalPelanggan++;
        int tagihanSesi = layaniTransaksiPelanggan(totalPelanggan, kode, nama, kategori, harga, JUMLAH_MASTER);
        totalOmset += tagihanSesi;

        // Validasi Lanjut Sesi Kasir
        cout << "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ";
        cin >> lanjutKasir;
    } while (isKonfirmasiValid(lanjutKasir) && lanjutKasir == 1);

    // 4. Rekapitulasi & Penutup Shift
    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem());
    tampilkanFooterProgram();
    return 0;
}
```

> [!NOTE]
> **PEMBERITAHUAN KODE PENGUJIAN LENGKAP:**  
> Untuk menjaga alur pembahasan konseptual tetap fokus dan nyaman dibaca, modul ini hanya menampilkan cuplikan kode (*snippet*) esensial. Seluruh kode program utuh mandiri pengujian (*Standalone Unit Test Driver*) beserta rekaman keluaran terminalnya dapat Anda pelajari di **Bab 11 (Lampiran)** di akhir dokumen ini.

---

### 4.2 Diagram Alir Sistem (*Program Flowchart* Standar ISO 5807)

Diagram alir berikut menggunakan simbol baku ISO 5807 yang memperlihatkan dekomposisi fungsi tingkat tinggi:

```mermaid
flowchart TD
    Start([MULAI: main]) --> Prep{{Inisialisasi Master Data & Akumulator Shift}}
    Prep --> CallHeader[Panggil: tampilkanHeaderProgram]
    
    CallHeader --> LoopSessionStart[Awal Perulangan Sesi: do-while]
    LoopSessionStart --> IncCust[totalPelanggan++]
    
    IncCust --> CallSession[Panggil FUNGSI: layaniTransaksiPelanggan]
    
    subgraph Subprogram Sesi [Fungsi: layaniTransaksiPelanggan]
        ResetBuf[Reset Buffer Keranjang & Ambil Waktu Transaksi] --> CallEtalase[Panggil: tampilkanEtalase]
        CallEtalase --> LoopItem[Loop Input Barang Belanja via Predikat Guarding]
        LoopItem --> CalcBill[Kalkulasi Total Belanja & Diskon]
        CalcBill --> PayLoop[Loop Pembayaran Tunai via isUangKurang]
        PayLoop --> PrintBill[Cetak Nota Struk Belanja Konsumen]
        PrintBill --> RetVal[Return: totalTagihanBersih]
    end
    
    CallSession --> RetVal
    RetVal --> AccOmset[Akumulasi: totalOmsetHarian += tagihanSesi]
    
    AccOmset --> InpNext[/Input: Ada Pelanggan Berikutnya 1/0/]
    InpNext --> DecNext{isKonfirmasiValid & lanjut == 1?}
    DecNext -- YA --> LoopSessionStart
    DecNext -- TIDAK --> CallRecap[Panggil: cetakLaporanRekapitulasi]
    
    CallRecap --> CallFooter[Panggil: tampilkanFooterProgram]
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
> Mahasiswa **DIPERBOLEHKAN DAN SANGAT DISARANKAN** menggunakan source code tugas **Versi 2a21** yang telah Anda selesaikan sebelumnya sebagai fondasi dasar!  
> Anda **TIDAK PERLU** membuat program dari nol:
> 1. Salin berkas tugas Anda `Program_Kasir_2a21_<NPM>` menjadi `Program_Kasir_2a30_<NPM>`.
> 2. Tetap pertahankan 10 produk pilihan etalase Anda beserta array stok dan satuannya.
> 3. Lakukan *refactoring arsitektural*: pindahkan seluruh blok perulangan belanja 1 sesi dari `main()` ke dalam fungsi `layaniTransaksiPelanggan_NPM()`, dan pindahkan blok rekapitulasi ke prosedur `cetakLaporanRekapitulasi_NPM()`.
> 4. Pastikan fungsi `main()` Anda menjadi sangat ringkas (**kurang dari 35 baris kode**).

---

### A. Fitur pada Program Contoh (Baseline Dosen)

Program acuan dosen pada Versi 2a30 mengimplementasikan baseline berikut:

| No | Komponen Baseline | Jenis Subprogram / Data | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Master Produk Baseline** | Array Data Paralel | Memuat 4 barang acak baru (No. Urut Ganjil-Genap):<br>1. `BRG09`: Kopi Robusta Lampung 250 g (Rp 22.500)<br>2. `BRG12`: Mie Instan Goreng Spesial 85 g (Rp 3.500)<br>3. `BRG01`: Beras Ramos Pandan 5 kg (Rp 72.500)<br>4. `BRG16`: Pasta Gigi Total 150 g (Rp 12.500) | Menunjukkan susunan non-sekuensial baru yang berbeda dari versi sebelumnya. |
| 2 | **The Missing Code** | Penghilangan Atribut | Atribut Stok Gudang (`int`) dan Satuan Ukuran (`string`) sengaja dihilangkan. | Melatih mahasiswa melengkapi struktur array mandiri. |
| 3 | **Fungsi Orkestrasi Sesi** | Fungsi Transaksi (`int`) | `layaniTransaksiPelanggan(int noPelanggan, kode[], nama[], kategori[], harga[], n) -> int`: Mengelola 1 sesi belanja penuh dan mengembalikan nilai tagihan bersih. | Inti materi Versi 2a30: memisahkan logika sesi transaksi dari `main()`. |
| 4 | **Prosedur Rekapitulasi** | Prosedur Shift (`void`) | `cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, string waktuTutup)`: Mencetak laporan penutupan shift kasir secara terisolasi. | Dekomposisi pelaporan dari fungsi `main`. |
| 5 | **Subprogram Pendukung** | Fungsi & Prosedur | 1. Prosedur: `cetakGarisPemisah`, `tampilkanHeaderProgram`, `tampilkanFooterProgram`, `tampilkanEtalase`.<br>2. Fungsi Hitung: `hitungSubtotal`, `hitungKembalian`, `dapatkanWaktuSistem`.<br>3. Fungsi Predikat: `isPilihanValid`, `isKuantitasValid`, `isUangKurang`, `isKonfirmasiValid`. | Modul terintegrasi yang dipanggil oleh fungsi orkestrasi sesi. |
| 6 | **Clean Main Routine** | Fungsi Utama (`main`) | Berisi kurang dari 30 baris kode. Murni mengatur inisialisasi, loop pemanggilan `layaniTransaksiPelanggan()`, akumulasi omset harian, dan penutupan shift. | Membangun wawasan arsitektur perangkat lunak bersih (*Clean Code*). |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

Mahasiswa wajib memodifikasi program acuan di atas sesuai tabel matriks tugas spesifik berikut:

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Nilai Kembalian (*Return Value*) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **TSK-2A30-01** | **Master Etalase 10 Produk** | Data Array Mandiri | Menambahkan 6 produk baru bebas dari tabel 20 master produk sehingga etalase mahasiswa memiliki **tepat 10 produk acak**. (Bisa langsung memakai 10 produk dari Versi 2a21). | - | Array master produk terisi 10 item lengkap. |
| **TSK-2A30-02** | **Atribut yang Hilang** | Data Array `_NPM` | Menambahkan array `stokGudang_NPM[]` bertipe `int` dan `satuanBarang_NPM[]` bertipe `string` berakhiran NPM. | - | Data stok dan satuan terintegrasi di inventaris. |
| **TSK-2A30-03** | **Prosedur Audit Stok Kritis** | Prosedur Audit (`void`) | Membuat prosedur `peringatanStokKritis_NPM(...)` yang menelusuri seluruh stok etalase dan mencetak peringatan jika ada produk dengan stok $\le 10$ unit. Dipanggil tepat sebelum perulangan sesi transaksi dimulai! | Array nama, stok, satuan, jumlahMaster. | Mencetak daftar produk dengan stok menipis ke konsol. |
| **TSK-2A30-04** | **Fungsi Orkestrasi Sesi Mandiri** | Fungsi Transaksi (`int`) | Membuat `layaniTransaksiPelanggan_NPM(...)`: Mengelola 1 sesi belanja lengkap dengan etalase 7 kolom, validasi stok via `isStokMencukupi_NPM`, diskon NPM via `isDiskonTersedia_NPM`, pembayaran via `isUangKurang`, dan cetak struk via `formatRupiah_NPM`. | No. pelanggan, array master (kode, nama, kategori, stok, satuan, harga, n), npmMahasiswa. | `int`: Mengembalikan total tagihan bersih sesi tersebut ke `main()`. |
| **TSK-2A30-05** | **Prosedur Rekapitulasi Mandiri** | Prosedur Shift (`void`) | Membuat `cetakLaporanRekapitulasi_NPM(...)`: Mencetak laporan shift harian memuat waktu penutupan, identitas kasir bertugas (Kelas, NPM, Nama), jumlah transaksi, dan total omset penjualan bersih yang diformat Rupiah. | `int totalPelanggan, int totalOmset, string waktuTutup, string namaKasir, string npmKasir`. | Mencetak banner rekapitulasi shift kasir formal. |
| **TSK-2A30-06** | **Fungsi Predikat Terintegrasi** | Fungsi Boolean (`bool`) | Memastikan seluruh fungsi predikat (`isPilihanValid`, `isKuantitasValid`, `isUangKurang`, `isStokMencukupi_NPM`, `isDiskonTersedia_NPM`, `isKonfirmasiValid_NPM`) aktif digunakan di dalam `layaniTransaksiPelanggan_NPM`. | Parameter relevan masing-masing fungsi. | `bool`: Status kebenaran logika validasi. |
| **TSK-2A30-07** | **Penerapan Clean Main Architecture** | Fungsi Utama (`main`) | Membersihkan fungsi `main()` hingga menjadi **kurang dari 35 baris kode**. Fungsi `main()` dilarang memuat perulangan belanja atau kode kalkulasi langsung! | `int argc, char* argv[]` (atau parameter main standar bahasa). | `int`: Status terminasi program (`0`). |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
* **Header Program**: Menampilkan nama program Versi 2a30, watermark Nama Pengembang, NPM, dan Kelas Mahasiswa.
* **Footer Program**: Menampilkan status penutupan shift kasir, Nama Lengkap Mahasiswa, NPM, dan Kelas Mahasiswa.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas Jawaban
* Setiap variabel mandiri baru dan subprogram modifikasi wajib diberi akhiran NPM (contoh: `layaniTransaksiPelanggan_1234567()`, `cetakLaporanRekapitulasi_1234567()`).
* Berkas source code yang dikumpulkan wajib dinamai dengan format: `Program_Kasir_2a30_<NPM>.<ext>` (contoh: `Program_Kasir_2a30_22081010099.cpp`).

### E. Batasan Ketat Pengerjaan (*Strict Constraints*)
* ❌ **DILARANG** menggunakan konsep PBO / Class buatan sendiri (seperti `class Barang` atau `class Kasir`). Seluruh kode wajib diselesaikan dalam paradigma prosedural modular.
* ❌ **DILARANG** menuliskan fungsi `main()` yang panjang dan bertele-tele (maksimal 35 baris kode).
* ❌ **DILARANG** menggunakan library eksternal yang tidak standar.

---

### F. Checklist Evaluasi Mandiri Mahasiswa

Sebelum mengumpulkan tugas, pastikan Anda memeriksa kelengkapan kode menggunakan tabel ceklis berikut:

| No | Kriteria Evaluasi Mandiri | Status Pengerjaan |
| :-: | :--- | :---: |
| 1 | File program dinamai sesuai format: `Program_Kasir_2a30_<NPM>.<ext>`. | [ ] Selesai |
| 2 | Fungsi `main()` bersih dan ringkas (**kurang dari 35 baris kode**). | [ ] Selesai |
| 3 | Fungsi `layaniTransaksiPelanggan_NPM` mengelola 1 sesi belanja penuh dan mengembalikan nilai tagihan bersih. | [ ] Selesai |
| 4 | Prosedur `cetakLaporanRekapitulasi_NPM` mencetak rekapitulasi shift terisolasi secara rapi. | [ ] Selesai |
| 5 | Prosedur `peringatanStokKritis_NPM` berjalan sebelum sesi transaksi pertama dimulai. | [ ] Selesai |
| 6 | Katalog etalase 10 produk memuat 7 kolom rapi termasuk stok dan satuan berakhiran `_NPM`. | [ ] Selesai |
| 7 | Seluruh fungsi predikat boolean (`isPilihanValid`, `isKuantitasValid`, `isUangKurang`, `isStokMencukupi_NPM`, `isKonfirmasiValid_NPM`) aktif digunakan. | [ ] Selesai |
| 8 | Diskon transaksi NPM (5% Ganjil / 10% Genap) dan pemformatan Rupiah berjalan akurat. | [ ] Selesai |
| 9 | Struk belanja fisik mencetak alamat seputaran kampus Teknokrat, kebijakan retur 1x24 jam, dan nomor WhatsApp. | [ ] Selesai |
| 10 | Seluruh skenario pengujian mandiri pada Bab 8 telah diuji dan menghasilkan status **PASS**. | [ ] Selesai |

---

## 7. Glosarium Istilah IT & Pemrograman

Berikut adalah tabel istilah teknis yang digunakan di dalam modul Versi 2a30:

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Clean Main Architecture** | Pola perancangan perangkat lunak di mana fungsi utama (`main`) dibuat sangat ringkas dan bersih, hanya berfungsi sebagai pengatur alur eksekusi tingkat tinggi. |
| 2 | **Orkestrasi Alur (*Flow Orchestration*)** | Pengaturan dan koordinasi pemanggilan berbagai subprogram independen agar bekerja bersama secara harmonis membentuk satu alur proses bisnis yang utuh. |
| 3 | **Pemisahan Perhatian (*Separation of Concerns - SoC*)** | Prinsip desain rekayasa perangkat lunak yang memisahkan program ke dalam bagian-bagian berbeda, di mana setiap bagian hanya menangani satu urusan spesifik. |
| 4 | **Fungsi Sesi (*Session Function*)** | Subprogram yang membungkus keseluruhan siklus hidup satu interaksi pengguna (dalam kasus ini: satu sesi belanja pelanggan dari awal hingga nota tercetak). |
| 5 | **Kohesi Tinggi (*High Cohesion*)** | Karakteristik modul perangkat lunak yang baik, di mana seluruh instruksi di dalam satu modul atau fungsi memiliki keterkaitan tugas yang sangat erat dan terfokus. |
| 6 | **Kopling Rendah (*Low Coupling*)** | Tingkat ketergantungan yang minimal antar-modul, sehingga modifikasi pada satu modul tidak merusak modul lainnya. |
| 7 | **Pengujian Kotak Hitam (*Black Box Testing*)** | Metode pengujian mutu sistem yang mengevaluasi fungsionalitas aplikasi berdasarkan masukan (*input*) dan keluaran (*output*) tanpa menganalisis kode internalnya. |

---

## 8. Panduan Pengujian Mandiri Mahasiswa (*Black Box Testing Suite*)

Mahasiswa wajib menguji kebenaran programnya menggunakan tabel skenario pengujian berikut sebelum mengumpulkan tugas:

| ID Uji | Kategori Uji | Fitur yang Diuji | Skenario Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Kelulusan |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC-2A30-01** | **Audit Stok Kritis** | Prosedur `peringatanStokKritis_NPM(...)`. | Program baru dijalankan. | Sebelum sesi transaksi pelanggan ke-1 dimulai, sistem menampilkan daftar produk dengan stok $\le 10$ unit jika ada. | **PASS** jika stok kritis terdeteksi akurat di awal. |
| **TC-2A30-02** | **Orkestrasi Sesi Tunggal** | Pemanggilan `layaniTransaksiPelanggan_NPM(...)`. | Sesi 1: Beli 2 unit Kopi Robusta (Rp 45.000) + 1 unit Beras Ramos (Rp 72.500). Total: Rp 117.500. Bayar Rp 150.000. | Fungsi orkestrasi sesi memproses keranjang, menghitung diskon NPM, memvalidasi uang bayar, mencetak nota, dan me-return nominal tagihan bersih ke `main`. | **PASS** jika siklus transaksi 1 sesi berjalan mulus dan return value akurat. |
| **TC-2A30-03** | **Predikat Guarding Sesi** | Seluruh validasi predikat di dalam sesi. | Masukkan pilihan nomor salah (`0`), kuantitas salah (`-1`), dan uang kurang (`50000`). | Seluruh kesalahan masukan tertolak oleh fungsi predikat terkait dan memicu peringatan yang ramah pengguna. | **PASS** jika seluruh guarding aktif di dalam fungsi sesi. |
| **TC-2A30-04** | **Diskon Transaksi NPM** | Evaluasi hak diskon di dalam sesi. | Belanja $\ge$ Rp 100.000 (Rp 117.500). | Diskon terpotong akurat sesuai NPM (5% Ganjil = Rp 5.875, 10% Genap = Rp 11.750). | **PASS** jika potongan diskon sesuai paritas NPM. |
| **TC-2A30-05** | **Multi-Session Continuity** | Kontinuitas kasir multi-pelanggan. | Selesai Sesi 1, ketik `1`. Sesi 2: Beli 2 unit Mie Instan (Rp 7.000), bayar Rp 10.000. Tutup kasir `0`. | Sesi 2 berjalan mandiri dengan nomor pelanggan ke-2 dan buffer keranjang belanja bersih dari sesi 1. | **PASS** jika sesi multi-pelanggan berjalan bersih. |
| **TC-2A30-06** | **Rekapitulasi Shift Terisolasi** | Prosedur `cetakLaporanRekapitulasi_NPM(...)`. | Opsi tutup kasir `0` dipilih. | Prosedur rekapitulasi mencetak waktu penutupan, nama kasir, jumlah pelanggan (2 transaksi), dan total omset bersih yang merupakan gabungan presisi Sesi 1 + Sesi 2. | **PASS** jika omset cocok matematis dan rekapitulasi rapi. |
| **TC-2A30-07** | **Ringkasan Fungsi Main** | Verifikasi Clean Main Architecture. | Menghitung jumlah baris instruksi di dalam fungsi `main()`. | Fungsi `main()` hanya berisi instruksi inisialisasi, pemanggilan header, perulangan pemanggilan `layaniTransaksiPelanggan`, rekapitulasi, dan footer (< 35 baris). | **PASS** jika fungsi main ringkas dan bebas detail teknis. |
| **TC-2A30-08** | **Struk Ritel & Kebijakan Toko** | Kelengkapan nota struk konsumen. | Mengamati nota belanja yang dicetak di setiap akhir sesi. | Nota belanja memuat identitas Warung Makmur Jaya Teknokrat, waktu transaksi `dd-mm-yyyy`, kebijakan retur 1x24 jam, dan nomor WhatsApp. | **PASS** jika nota belanja fisik tercetak lengkap. |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi visual keluaran terminal program mahasiswa yang telah dimodifikasi secara lengkap:

```text
=================================================================
             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a30)
  Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture
=================================================================
Pengembang : BUDI SANTOSO (NPM: 22081010099)
Kelas      : PBO - Kelas A
Status     : Tugas Mahasiswa Versi 2a30 (Clean Main Architecture)
-----------------------------------------------------------------

[AUDIT GUDANG]: Memeriksa persediaan etalase toko...
>> Semua stok barang dalam kondisi aman di atas 10 unit.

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
7   BRG09     Kopi Robusta Lampung 250g Minuman             35    Pouch 250 g       Rp 22.500
8   BRG12     Mie Instan Goreng 85 g    Cepat Saji          150   Bungkus 85 g      Rp 3.500
9   BRG14     Deterjen Bubuk Bersih 1kg Perlengkapan        25    Kantong 1 kg      Rp 19.500
10  BRG16     Pasta Gigi Total 150 g    Perlengkapan        40    Tube 150 g        Rp 12.500
-------------------------------------------------------------------------------------------------

Pilih Nomor Barang (1 - 10) : 7
Masukkan Jumlah Kuantitas Beli : 2
>> Item berhasil ditambahkan: 2 x Rp 22.500 = Rp 45.000

Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): 1

Pilih Nomor Barang (1 - 10) : 1
Masukkan Jumlah Kuantitas Beli : 1
>> Item berhasil ditambahkan: 1 x Rp 72.500 = Rp 72.500

Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): 0

Total Belanja Kotor                             : Rp 117.500
Diskon Transaksi Mahasiswa (10% - NPM Genap)    : Rp 11.750
TOTAL TAGIHAN BERSIH                            : Rp 105.750
-----------------------------------------------------------------
Masukkan Uang Tunai Pembayaran (Rp) : 100000
>> [PERINGATAN]: Uang pembayaran kurang Rp 5.750! Silakan bayar ulang.
Masukkan Uang Tunai Pembayaran (Rp) : 120000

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
1.  Kopi Robusta Lampung 250g         Rp 22.500     2      Rp 45.000
2.  Beras Ramos Pandan 5 kg           Rp 72.500     1      Rp 72.500
-----------------------------------------------------------------
Total Belanja Kotor                             : Rp 117.500
Diskon Transaksi (10% - NPM Genap)              : Rp 11.750
TOTAL TAGIHAN BERSIH                            : Rp 105.750
-----------------------------------------------------------------
Uang Tunai Diterima                             : Rp 120.000
Uang Kembalian                                  : Rp 14.250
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
Total Omset Penjualan Bersih: Rp 105.750
=================================================================

=================================================================
                  STATUS SESI KASIR TELAH DITUTUP
=================================================================
Pengembang : BUDI SANTOSO
NPM        : 22081010099
Kelas      : PBO - Kelas A
Status     : Sesi Shift Kasir Berakhir dengan Aman (Versi 2a30)
=================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Format Nama Berkas**:
   `Program_Kasir_2a30_<NPM>.<ekstensi>`  
   *(Contoh: `Program_Kasir_2a30_22081010099.cpp`, `Program_Kasir_2a30_22081010099.java`, dst)*.
2. **Media Pengumpulan**:
   Unggah berkas kode sumber ke Google Classroom / LMS resmi universitas pada slot penugasan **Versi 2a30**.
3. **Batas Akhir (*Deadline*)**:
   Sesuai kesepakatan kontrak perkuliahan dan instruksi dosen pengampu.

---

## 11. LAMPIRAN: Kode Program Utuh Mandiri Pengujian (*Standalone Unit Test Driver*)

Berikut adalah kode mandiri yang dapat digunakan mahasiswa untuk menguji keakuratan orkestrasi fungsi sesi transaksi secara terisolasi sebelum dihubungkan ke program utama:

```cpp
/**
 * ============================================================================
 * STANDALONE UNIT TEST DRIVER: PENGUJIAN FUNGSI SESI TRANSAKSI (VERSI 2a30)
 * ============================================================================
 */
#include <iostream>
#include <string>
#include <cassert>

using namespace std;

// 1. Fungsi Kalkulasi Baseline
int hitungSubtotal_Demo(int harga, int kuantitas) {
    return harga * kuantitas;
}

int hitungKembalian_Demo(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

// 2. Fungsi Predikat Baseline
bool isUangKurang_Demo(int totalTagihan, int uangBayar) {
    return (uangBayar < totalTagihan);
}

// 3. Simulasi Fungsi Orkestrasi Sesi Transaksi (Mock Session)
int simulasiSesiTransaksi(int hargaItem1, int qty1, int hargaItem2, int qty2, int uangBayar) {
    int sub1 = hitungSubtotal_Demo(hargaItem1, qty1);
    int sub2 = hitungSubtotal_Demo(hargaItem2, qty2);
    int totalKotor = sub1 + sub2;
    int diskon = 0; // Contoh netral
    int totalBersih = totalKotor - diskon;

    if (isUangKurang_Demo(totalBersih, uangBayar)) {
        return -1; // Status gagal bayar
    }
    return totalBersih; // Berhasil me-return omset sesi
}

int main() {
    cout << "=================================================" << endl;
    cout << "  UNIT TESTING MANDIRI ORKESTRASI SESI V2a30     " << endl;
    cout << "=================================================" << endl;

    // Test 1: Simulasi Sesi Transaksi Berhasil (Lunas)
    // Kopi (22.500 x 2 = 45.000) + Beras (72.500 x 1 = 72.500) = 117.500. Bayar: 150.000
    int hasilSesi1 = simulasiSesiTransaksi(22500, 2, 72500, 1, 150000);
    assert(hasilSesi1 == 117500);
    cout << "[TEST 1] Orkestrasi Sesi Transaksi Lunas ..... [PASS]" << endl;

    // Test 2: Simulasi Sesi Transaksi Uang Kurang
    // Belanja 117.500, Bayar 100.000 -> Harus return -1 (ditolak)
    int hasilSesiGagal = simulasiSesiTransaksi(22500, 2, 72500, 1, 100000);
    assert(hasilSesiGagal == -1);
    cout << "[TEST 2] Evaluasi Uang Kurang Sesi ......... [PASS]" << endl;

    // Test 3: Akumulasi Omset Multi-Sesi di Main
    int omsetTotal = 0;
    omsetTotal += hasilSesi1;
    // Sesi 2: Mie Instan (3.500 x 2 = 7.000). Bayar: 10.000
    int hasilSesi2 = simulasiSesiTransaksi(3500, 2, 0, 0, 10000);
    assert(hasilSesi2 == 7000);
    omsetTotal += hasilSesi2;

    assert(omsetTotal == 124500);
    cout << "[TEST 3] Akumulasi Omset Multi-Sesi ......... [PASS]" << endl;

    cout << "=================================================" << endl;
    cout << "  SELURUH UNIT TEST ORKESTRASI SESI 100% SUKSES! " << endl;
    cout << "=================================================" << endl;
    return 0;
}
```

**Hasil Keluaran Terminal Pengujian Unit Mandiri:**
```text
=================================================
  UNIT TESTING MANDIRI ORKESTRASI SESI V2a30     
=================================================
[TEST 1] Orkestrasi Sesi Transaksi Lunas ..... [PASS]
[TEST 2] Evaluasi Uang Kurang Sesi ......... [PASS]
[TEST 3] Akumulasi Omset Multi-Sesi ......... [PASS]
=================================================
  SELURUH UNIT TEST ORKESTRASI SESI 100% SUKSES! 
=================================================
```
