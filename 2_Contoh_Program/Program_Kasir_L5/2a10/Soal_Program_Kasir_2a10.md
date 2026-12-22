# Seri Studi Kasus: Digitalisasi Warung "Makmur Jaya"
**Dokumen:** Spesifikasi Kebutuhan & Tugas Versi 2a10 (Modularisasi Prosedur Murni / `void` Tanpa Nilai Kembali & Pengenalan Waktu Transaksi)  
**Tingkat Pembelajaran:** Pemrograman Terstruktur Menuju PBO - Dekomposisi Fungsi & Prosedur Tingkat 1  
**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO)

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita
Setelah berhasil mengimplementasikan sistem multi-sesi kasir dan perulangan dinamis pada Seri 1d, operasional Warung "Makmur Jaya" berjalan jauh lebih tertata. Namun, seiring bertambahnya fitur, muncul kendala baru dalam pemeliharaan perangkat lunak (*software maintenance*).

Pak Budi menemui tim pengembang sambil mengamati layar monitor kasir:
> *"Mas/Mbak Programmer, alhamdulillah kasir kita sekarang sudah bisa melayani pembeli bergantian tanpa macet. Tapi kemarin saya minta tolong staf kasir untuk mengganti hiasan banner toko dan tulisan penutup di struk. Ternyata dia kebingungan mencari baris kodenya di dalam file yang panjangnya ratusan baris! Perintah cetak garis pembatas, header, dan penutup toko ditulis berulang-ulang di mana-mana.*
>
> *Bisa tidak kode untuk mencetak judul warung, garis pembatas, kepala struk, dan pembersihan memori dipisahkan ke dalam blok tersendiri yang punya nama khusus, jadi kalau mau dipakai tinggal dipanggil namanya saja tanpa mengetik ulang berkali-kali?*
>
> *Satu lagi yang sangat mendesak: kemarin ada pembeli yang komplain mau menukar barang yang katanya rusak, tapi dia datang membawa struk tanpa tanggal dan jam! Kasir kita bingung apakah transaksi itu terjadi tadi pagi, kemarin, atau minggu lalu. Di dunia perdagangan nyata, **kenapa sebuah struk kasir mutlak wajib mencantumkan waktu transaksi (tanggal dan jam)?** Bisakah mulai versi ini struk belanja kita mencantumkan waktu transaksi?"*

Sebagai calon insinyur perangkat lunak (*Software Engineer*), Anda menyambut baik masukan Pak Budi. Ini adalah saat yang tepat untuk memasuki **Seri Versi 2 (Modularisasi & Persistensi Berkas)** dengan memperkenalkan konsep **Subprogram / Prosedur Murni (`void`)** serta mengintegrasikan **Atribut Waktu Transaksi (*Timestamp*)**.

---

## 2. Analisis Kebutuhan Sistem & Dekomposisi Modular

### 2.1 Mengapa Waktu Transaksi (*Timestamp*) Mutlak Wajib di Dunia Kasir Nyata?
Sebelum menulis kode, mahasiswa wajib memahami alasan bisnis dan legalitas di balik pencatatan waktu transaksi:
1. **Jejak Rekam Audit Finansial (*Audit Trail*):** Mengetahui secara pasti kapan uang masuk ke laci kasir dan kasir shift mana yang bertugas pada jam tersebut jika terjadi selisih kas fisik (*cash discrepancy*).
2. **Kebijakan Pengembalian / Garansi Konsumen (*Return & Warranty Policy*):** Ritel modern memberlakukan batas penukaran barang rusak maksimal $1 \times 24$ jam sejak waktu yang tertera pada struk. Tanpa waktu transaksi, toko rentan dimanipulasi oleh pembeli curang.
3. **Pencegahan Penipuan Struk Ganda (*Fraud Prevention*):** Menghindari pembeli nakal menggunakan struk lama dari tong sampah untuk mengklaim barang yang baru saja mereka ambil dari rak tanpa membayar.
4. **Jembatan Menuju Persistensi Berkas (Versi 2b):** Kolom waktu akan menjadi atribut pengenal utama saat rekaman penjualan disimpan ke file log audit (`riwayat_transaksi.csv`).

Pada **Versi 2a10** ini, waktu transaksi mulai diperkenalkan sebagai representasi string format standar internasional ISO-8601 (`YYYY-MM-DD HH:mm:ss`, contoh: `"2026-11-09 10:30:00"`) yang dicetak secara konsisten di setiap struk belanja.

### 2.2 Arsitektur Dekomposisi Prosedur Sistem Kasir Versi 2a10
Untuk mengatasi kode monolitik yang menumpuk di fungsi utama (`main`), sistem didekomposisi menjadi modul-modul prosedur dengan tanggung jawab tunggal (*Single Responsibility Principle*):

| No | Nama Prosedur | Kategori Peran | Alasan Kebutuhan Rekayasa (*Engineering Rationale*) | Pelaksana Pengerjaan |
| :-: | :--- | :--- | :--- | :---: |
| 1 | `tampilkanHeaderProgram()` | Visual / UI | Menampilkan identitas resmi toko, banner selamat datang, dan watermark pengembang. Menghilangkan belasan baris cetak dari `main()`. | **Contoh Dosen (Baseline)** |
| 2 | `cetakGarisPemisah()` | Utilitas Visual | Mencetak garis pembatas konsisten sepanjang 65 karakter (`"="` atau `"-"`) untuk mencegah pengetikan garis berulang secara manual. | **Contoh Dosen (Baseline)** |
| 3 | `tampilkanFooterProgram()` | Visual / UI | Menutup aplikasi, mencetak ringkasan aturan garansi toko $1 \times 24$ jam, dan watermark biodata penutup. | **Contoh Dosen (Baseline)** |
| 4 | `cetakHeaderStruk_NPM()` | Visual Transaksi | **Kepala Struk Pembelian:** Mengisolasi pencetakan judul nota, nama kasir, garis pembatas nota, serta variabel `waktuTransaksi` tepat saat konsumen selesai berbelanja. | **TUGAS MANDIRI 1 (Tingkat Dasar)** |
| 5 | `resetKeranjang_NPM()` | Manajemen Memori (*State Reset*) | **Pembersih Memori Buffer:** Mengembalikan seluruh nilai array pilihan barang, kuantitas, subtotal ke nol, dan mereset `jumlahItem = 0` sebelum transaksi baru dimulai agar tidak tercampur data lama. | **TUGAS MANDIRI 2 (Tingkat Menengah)** |
| 6 | `peringatanStokKritis_NPM()` | Logika Bisnis (*Inventory Audit*) | **Pemeriksaan Stok Kritis:** Menelusuri seluruh data gudang sebelum kasir melayani pembeli; jika ada barang yang stoknya menipis ($\le 10$), prosedur ini otomatis mencetak peringatan ke layar. | **TUGAS MANDIRI 3 (Tingkat Mahir)** |

---

## 3. Roadmap Pengembangan Program Kasir

* **Versi 1a - 1d30**: Fondasi Logika Sekuensial, Matriks Data, Percabangan, & Perulangan Monolitik. *(Selesai)*
* **Versi 2a10**: **Modularisasi Prosedur Murni (`void` Tanpa Return), Reset Buffer Keranjang, Audit Stok Kritis, & Waktu Transaksi.** *(Fokus Dokumen Ini)*
* **Versi 2a11**: Prosedur dengan Parameter Formal Data Masukan (Melempar Array & Variabel ke Prosedur).
* **Versi 2a20**: Fungsi Berpenilai Kembali (*Return Value* Komputasi Finansial, Diskon Item vs Total, Format Rupiah Titik Ribuan, & Waktu Sistem).
* **Versi 2a21**: Fungsi Validasi Logika & Predikat Boolean (`isUangKurang()`, `isStokCukup()`).
* **Versi 2a30**: Arsitektur Kasir Terpadu Berbasis Modularisasi Fungsi Penuh (*Clean Main Orchestrator*).
* **Versi 2a40**: Manajemen Stok Dinamis & Pembatalan Item Keranjang di RAM (Fitur Baru: Kurangi Stok, Batalkan Belanja, Hitung Ulang).
* **Versi 2b10**: Membaca Katalog Produk dari Berkas Teks (`katalog.csv` / `katalog.txt`).
* **Versi 2b20**: Mencatat Riwayat Transaksi Permanen (*Append Mode* Berkas CSV Lengkap dengan Timestamp).
* **Versi 2b21**: Pembuatan Berkas Fisik Struk Digital Mandiri (`struk_TRX001.txt`).
* **Versi 2b25**: Pengaturan Sistem Terbaca dari Berkas (`config.txt`: Format Tanggal ID/EN & Format Uang Titik/Koma).
* **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
* **Versi 2b40**: Sinkronisasi Pembaruan Stok Permanen ke Berkas (Update / Overwrite Stok Baru ke `katalog.csv`).
* **Versi 3a**: Pemrograman Berorientasi Objek Murni (`Class Barang`, `Class Transaksi`, `Class Kasir`).
* **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO / SQLite).
* **Versi 4a**: Antarmuka Grafis (GUI) Berbasis Pola Model-View-Controller (MVC).

---

## 4. Fokus Pengembangan Versi 2a10 & Diagram Alir

### 4.1 Anatomi Prosedur Murni (`void`)
Prosedur adalah sebuah subprogram yang mengelompokkan sekumpulan baris instruksi untuk melakukan suatu tugas tertentu **tanpa mengembalikan nilai komputasi (*no return value*)**.
- Pada bahasa turunan C (C++, Java, C#, PHP, Dart), kata kunci `void` digunakan sebagai penanda tipe kembalian kosong.
- Pada Python, fungsi tanpa pernyataan `return` secara implisit mengembalikan nilai `None` (berperilaku sebagai prosedur).
- Pada Kotlin, prosedur menggunakan tipe kembalian `Unit` (dapat diabaikan/tanpa tanda titik dua).

```text
SINTAKS DASAR PROSEDUR (Contoh C++/Java/C#/Dart):
void namaProsedur() {
    // Blok instruksi yang dijalankan saat prosedur dipanggil
}

PEMANGGILAN DI MAIN:
main() {
    namaProsedur(); // Memanggil prosedur cukup dengan menyebut namanya diikuti tanda kurung ()
}
```

### 4.2 Alur Logika Tugas Mandiri: Prosedur `peringatanStokKritis_NPM()`
Agar mahasiswa memahami cara kerja prosedur yang berinteraksi dengan array, berikut adalah penjelasan rinci alur logika (*algorithm trace*) untuk prosedur `peringatanStokKritis_NPM()`:

```text
ALGORITMA PROSEDUR peringatanStokKritis_NPM
DEKLARASI:
    adaKritis : BOOLEAN
    i         : INTEGER
DESKRIPSI:
    adaKritis <- FALSE
    cetakGarisPemisah()
    OUTPUT("[AUDIT INVENTARIS GUDANG]: Memeriksa ketersediaan produk...")
    
    // Perulangan menelusuri seluruh data stok produk
    FOR i <- 0 TO (jumlahBarang - 1) DO
        IF (stokGudang[i] <= 10) THEN
            OUTPUT("  >> [PERINGATAN]: Stok ", namaBarang[i], " sisa ", stokGudang[i], " ", satuanBarang[i], "! Segera restock.")
            adaKritis <- TRUE
        ENDIF
    ENDFOR
    
    // Evaluasi status akhir inventaris
    IF (adaKritis == FALSE) THEN
        OUTPUT("  >> [INFO]: Seluruh stok barang dalam kondisi aman di atas batas minimum.")
    ENDIF
    cetakGarisPemisah()
AKHIR PROSEDUR
```

*Penjelasan Transisi ke PBO (Versi 3a):*  
Pemeriksaan kondisi `stokGudang[i] <= 10` ini kelak di Versi 3a akan langsung bermutasi menjadi method perilaku objek pada Class `Barang`: `public boolean isStokKritis() { return this.stok <= 10; }`. Logika ini adalah standar baku dalam perancangan perangkat lunak industri.

### 4.3 Diagram Alir (*Program Flowchart* - Standar Baku ISO 5807)

Diagram alir berikut mendemonstrasikan bagaimana fungsi utama (`main`) mendelegasikan tugas ke subprogram prosedur mandiri (simbol *Predefined Process* `[[ ... ]]`):

```mermaid
flowchart TD
    Start([Mulai Program Kasir 2a10]) --> PrepData{{"Deklarasi & Inisialisasi Variabel Global/Lokal:<br/>katalogBarang[4][3]: String<br/>hargaBarang[4]: Int<br/>waktuTransaksi: String = '2026-11-09 10:30:00'<br/>keranjangPilihan[20], keranjangQty[20], subtotalItem[20]: Int<br/>lanjutBelanja, nomorPilihan, qtyInput: Int<br/>totalKotor, diskon, totalAkhir, uangBayar, kembalian: Int"}}
    
    PrepData --> CallHeader[["Panggil Prosedur: tampilkanHeaderProgram()"]]
    CallHeader --> CallAudit[["Panggil Prosedur: peringatanStokKritis_NPM()"]]
    CallAudit --> CallReset[["Panggil Prosedur: resetKeranjang_NPM()"]]
    
    CallReset --> ShowEtalase[/"Tampilkan Etalase Produk Acak via 'for'"/]
    ShowEtalase --> LoopKeranjang{"lanjutBelanja == 1 &<br/>jmlItem < MAX_KERANJANG?"}
    
    LoopKeranjang -- Ya --> InputNo[/"Input Nomor Barang di Etalase"/]
    InputNo --> CheckNo{"Nomor Valid?"}
    CheckNo -- Tidak --> WarnNo[/"Peringatan: Nomor Tidak Valid!"/] --> LoopKeranjang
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
    LoopBayar -- Tidak --> HitungKembalian["Hitung Kembalian = uangBayar - totalAkhir"]
    
    HitungKembalian --> CallHeaderStruk[["Panggil Prosedur: cetakHeaderStruk_NPM()"]]
    CallHeaderStruk --> PrintRincian[/"Cetak Rincian Belanjaan Konsumen via 'for'"/]
    PrintRincian --> PrintRingkasan[/"Cetak Ringkasan Total, Diskon, Bayar, Kembalian"/]
    
    PrintRingkasan --> CallFooter[["Panggil Prosedur: tampilkanFooterProgram()"]]
    CallFooter --> End([Selesai])
```

---

## 5. Daftar Inventaris Master Warung Makmur Jaya (20 Produk Lengkap)

Tabel berikut adalah acuan resmi basis data produk Warung Makmur Jaya:

| No | Kode SKU | Nama Produk Barang | Kategori Produk | Stok Gudang* | Satuan Ukuran* | Harga Satuan (Rp) |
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

*\*Catatan: Kolom bertanda bintang (Stok dan Satuan) sengaja dihilangkan pada contoh program dosen untuk dianalisis dan dilengkapi oleh mahasiswa.*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

Seluruh instruksi pengerjaan tugas, batasan, dan kriteria penilaian terpusat pada bagian ini:

### A. Fitur pada Program Contoh (Baseline Dosen)
Pada kode program acuan yang disediakan dosen untuk Versi 2a10:
1. Master data inventaris memuat **tepat 4 produk acak gabungan ganjil dan genap** dari tabel 20 master produk dengan susunan non-sekuensial:
   - `BRG05` Tepung Terigu Segitiga (No. 5 - Ganjil) - Rp 13.000
   - `BRG14` Deterjen Bubuk Bersih (No. 14 - Genap) - Rp 19.500
   - `BRG03` Minyak Goreng Sawit (No. 3 - Ganjil) - Rp 35.000
   - `BRG20` Air Mineral Galon (No. 20 - Genap) - Rp 20.000
2. Dua atribut sengaja dihilangkan: **Stok Gudang** dan **Satuan Ukuran** (*The Missing Code Method*).
3. Mendemonstrasikan 3 prosedur murni (`void`):
   - `tampilkanHeaderProgram()`: Mencetak judul aplikasi, dekorasi pembatas, dan biodata pengembang.
   - `cetakGarisPemisah()`: Mencetak garis pembatas konsisten sepanjang 65 karakter (`"="` atau `"-"`).
   - `tampilkanFooterProgram()`: Mencetak ucapan terima kasih dan biodata pengembang penutup.
4. Memperkenalkan variabel string `waktuTransaksi` (format: `"YYYY-MM-DD HH:mm:ss"`).

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa
Mahasiswa **wajib** melakukan modifikasi mandiri berikut:
1. **Memperluas Master Data Menjadi Tepat 10 Produk Acak Bebas:**
   - Tambahkan **6 produk baru** dari Tabel Master Data (Bab 5) sehingga total inventaris etalase mahasiswa menjadi **tepat 10 produk**.
   - Susunan produk bebas/acak, tidak boleh urut 1 sampai 10.
2. **Melengkapi 2 Atribut yang Dihilangkan (*Missing Code*):**
   - Tambahkan atribut **Stok Gudang** bertipe `int` (atau array integer).
   - Tambahkan atribut **Satuan Ukuran** bertipe `string` (atau matriks string).
   - Tampilkan informasi Stok dan Satuan secara berdampingan pada etalase terminal.
3. **Membuat Prosedur Mandiri 1: `cetakHeaderStruk_NPM()` (Tingkat Dasar):**
   - Meniru pola `tampilkanHeaderProgram()` milik dosen, namun difokuskan untuk nota transaksi.
   - Mencetak banner nota pembelian, memanggil `cetakGarisPemisah()`, serta menampilkan variabel `waktuTransaksi` dan info kasir bertugas.
   - Dipanggil di dalam fungsi `main()` tepat sebelum baris rincian belanjaan konsumen dicetak.
4. **Membuat Prosedur Mandiri 2: `resetKeranjang_NPM()` (Tingkat Menengah):**
   - Mahasiswa wajib membungkus logika pembersihan memori buffer keranjang belanja ke dalam prosedur tersendiri: `void resetKeranjang_NPM()`.
   - Prosedur ini mengosongkan seluruh slot array pilihan barang, kuantitas, dan subtotal ke angka nol, serta mengembalikan `jumlahItem = 0`.
   - Wajib dipanggil di dalam fungsi `main()` sebelum konsumen mulai memilih barang.
5. **Membuat Prosedur Mandiri 3: `peringatanStokKritis_NPM()` (Tingkat Mahir):**
   - Mahasiswa wajib membuat prosedur `void peringatanStokKritis_NPM()` sesuai algoritma pada Sub-bab 4.2.
   - Prosedur ini menelusuri seluruh data stok gudang; jika ada produk yang stoknya $\le 10$, cetak peringatan bahwa stok barang tersebut kritis dan perlu segera restock.
   - Wajib dipanggil di awal fungsi `main()` tepat setelah `tampilkanHeaderProgram()`.
6. **Watermarking Identitas Mahasiswa:**
   - Mengisi variabel identitas mahasiswa dengan data asli: Nama Lengkap, NPM, dan Kelas.
   - Identitas mahasiswa wajib dicetak oleh prosedur `tampilkanHeaderProgram()` dan `tampilkanFooterProgram()`.
7. **Pencetakan Atribut Waktu Transaksi:**
   - Nilai variabel `waktuTransaksi` wajib mencerminkan waktu pengerjaan tugas (contoh: `"2026-11-09 10:30:00"`) dan tercetak jelas pada struk belanja via `cetakHeaderStruk_NPM()`.

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Sesuai Aturan 12, program wajib menampilkan biodata mahasiswa pada dua lokasi:
1. **Header Awal**: Ditampilkan oleh prosedur `tampilkanHeaderProgram()`.
2. **Footer Akhir**: Ditampilkan oleh prosedur `tampilkanFooterProgram()`.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas
1. Semua variabel/prosedur baru yang ditambahkan mahasiswa wajib diberi akhiran NPM (contoh: `stokGudang_1234567`, `void cetakHeaderStruk_1234567()`, `void resetKeranjang_1234567()`, `void peringatanStokKritis_1234567()`).
2. Berkas kode yang dikumpulkan wajib dinamai: `Program_Kasir_2a10_<NPM>.<ekstensi>`  
   *(Contoh: `Program_Kasir_2a10_1234567.cpp`, `Program_Kasir_2a10_1234567.java`, `Program_Kasir_2a10_1234567.py`, dst).*

### E. Batasan Ketat Pengerjaan
1. 🚫 **DILARANG MENGGUNAKAN CLASS / PBO MURNI:** Program ini masih berada pada fase pemrograman terstruktur/prosedural. Seluruh prosedur dibuat sebagai subprogram mandiri (atau `public static void` di dalam class utama untuk Java/C#).
2. 🚫 **DILARANG MENGGUNAKAN FUNGSI RETURN VALUE DI VERSI INI:** Materi fungsi berpenilai kembali (`return int`, `return double`) baru diajarkan di Versi 2a20. Di Versi 2a10, seluruh subprogram wajib bertipe `void`.
3. 🚫 **DILARANG MENGGUNAKAN DBMS / FILE I/O:** Persistensi berkas baru diajarkan di Versi 2b.

### F. Checklist Evaluasi Mandiri Mahasiswa
| No | Kriteria Evaluasi | Status Mandiri |
| :-: | :--- | :-: |
| 1 | Master etalase memuat tepat 10 produk acak bebas dari tabel master 20 barang | [ ] Selesai |
| 2 | Dua atribut yang hilang (Stok `int` & Satuan `string`) telah dilengkapi | [ ] Selesai |
| 3 | Terdapat 3 prosedur baseline dosen (`tampilkanHeaderProgram`, `cetakGarisPemisah`, `tampilkanFooterProgram`) | [ ] Selesai |
| 4 | Prosedur `cetakHeaderStruk_NPM()` berhasil dibuat dan mencetak waktu transaksi | [ ] Selesai |
| 5 | Prosedur `resetKeranjang_NPM()` berhasil dibuat dan berfungsi membersihkan memori | [ ] Selesai |
| 6 | Prosedur `peringatanStokKritis_NPM()` berhasil menelusuri array dan mencetak barang $\le 10$ | [ ] Selesai |
| 7 | Biodata mahasiswa (Kelas, NPM, Nama) tercetak di Header & Footer output | [ ] Selesai |
| 8 | Telah diuji menggunakan seluruh skenario Blackbox Testing (Bab 8) | [ ] Selesai |

---

## 7. Glosarium Istilah IT

1. **Modularisasi (*Modularization*)**: Praktik rekayasa perangkat lunak untuk memecah sistem program yang besar dan monolitik menjadi modul-modul subprogram kecil yang terisolasi dan mudah dikelola.
2. **Prosedur (*Procedure*)**: Subprogram yang menjalankan serangkaian aksi atau efek samping (*side-effects*) tanpa mengembalikan nilai data (*no return value*) kepada fungsi pemanggilnya.
3. **`void`**: Kata kunci (*keyword*) dalam rumpun bahasa C/Java/C#/Dart yang menandakan bahwa suatu subprogram tidak mengembalikan nilai apa pun.
4. **Efek Samping (*Side-Effect*)**: Perubahan status atau output yang dihasilkan subprogram selain nilai kembalian, seperti mencetak teks ke layar terminal, mengubah nilai variabel memori, atau mereset array.
5. **Jejak Rekam Audit (*Audit Trail*)**: Catatan kronologis yang mencatat urutan aktivitas dan waktu suatu peristiwa (seperti transaksi kasir) sebagai bukti kepatuhan hukum dan verifikasi operasional.
6. **Waktu Transaksi (*Timestamp*)**: Deretan karakter atau data digital yang menunjukkan tanggal dan waktu terjadinya suatu kejadian secara akurat.
7. **Pembersihan Buffer (*Buffer Clearance / State Reset*)**: Proses mengembalikan memori penampung sementara ke kondisi awal yang bersih untuk mencegah galat data hantu (*dirty/garbage data*).

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING SUITE)

Mahasiswa wajib menguji programnya menggunakan tabel pengujian berikut sebelum pengumpulan tugas:

| ID Uji | Kategori Pengujian | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Kelulusan |
| :---: | :--- | :--- | :--- | :---: |
| **TC-2A10-01** | **Positive Test (Happy Path)** | 1. Jalankan program.<br>2. Amati audit stok.<br>3. Pilih No. 1, Qty 2.<br>4. Ketik `0` (Selesai).<br>5. Masukkan uang pas. | Header tampil via prosedur; prosedur audit mencetak peringatan stok menipis; prosedur reset membersihkan buffer; etalase 10 barang tampil rapi; prosedur header struk mencetak waktu transaksi; footer tampil via prosedur. | **PASS / FAIL** |
| **TC-2A10-02** | **Audit Stok Kritis Test** | Periksa output terminal tepat setelah header program. | Prosedur `peringatanStokKritis_NPM()` mencantumkan nama dan sisa stok untuk semua barang yang memiliki stok $\le 10$ unit. | **PASS / FAIL** |
| **TC-2A10-03** | **Buffer Reset Verification** | Periksa apakah ada sisa data pada transaksi pertama. | Variabel `jumlahItem` bernilai 0 dan seluruh array keranjang bersih sebelum barang dimasukkan oleh konsumen via `resetKeranjang_NPM()`. | **PASS / FAIL** |
| **TC-2A10-04** | **Header Struk Modular Test** | Periksa bagian nota pembelian konsumen. | Nota tercetak rapi melalui pemanggilan `cetakHeaderStruk_NPM()` lengkap dengan waktu transaksi dan nama kasir. | **PASS / FAIL** |
| **TC-2A10-05** | **Defensive Guard (Menu)** | Pada konfirmasi lanjut belanja, ketik `5` lalu `abc`. | Program menolak masukan, menampilkan peringatan, dan meminta input ulang `1` atau `0`. | **PASS / FAIL** |
| **TC-2A10-06** | **Boundary Test (Diskon)** | Transaksi belanja tepat Rp 100.000 vs Rp 99.000. | Total $\ge$ Rp 100.000 mendapat potongan diskon 10%; total $<$ Rp 100.000 diskon bernilai Rp 0. | **PASS / FAIL** |
| **TC-2A10-07** | **Defensive Input (Uang)** | Uang bayar lebih kecil dari tagihan akhir. | Program menolak pelunasan, menampilkan kekurangan bayar, dan mengulang loop pembayaran. | **PASS / FAIL** |
| **TC-2A10-08** | **Integrity & Watermark** | Periksa bagian Header, Struk, dan Footer. | Nama Mahasiswa, NPM, Kelas, serta teks `waktuTransaksi` tercetak dengan jelas dan konsisten. | **PASS / FAIL** |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi tampilan terminal yang diharapkan dari program modifikasi mahasiswa:

```text
=================================================================
             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a10)
   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi
=================================================================
Pengembang : RAKHMAT DEDI G (NPM: 2026888999) - Kelas: 2A-TI
-----------------------------------------------------------------

-----------------------------------------------------------------
[AUDIT INVENTARIS GUDANG]: Memeriksa ketersediaan produk...
  >> [PERINGATAN]: Stok Biskuit Kelapa Gurih sisa 8 Pack 300g! Segera restock.
  >> [PERINGATAN]: Stok Kopi Bubuk Mantap sisa 5 Sachet 100g! Segera restock.
-----------------------------------------------------------------
[SISTEM]: Memori keranjang belanja berhasil dibersihkan (Buffer Ready).

=== ETALASE PRODUK WARUNG MAKMUR JAYA ===
-----------------------------------------------------------------
No.  Kode   Nama Produk              Kategori        Stok   Satuan       Harga
-----------------------------------------------------------------
1.   BRG05  Tepung Terigu Segitiga   Sembako          25    Bungkus 1kg  Rp 13.000
2.   BRG14  Deterjen Bubuk Bersih    Perlengkapan     35    Bag 800g     Rp 19.500
3.   BRG03  Minyak Goreng Sawit      Sembako          30    Pouch 2L     Rp 35.000
4.   BRG20  Air Mineral Galon        Minuman          40    Galon 19L    Rp 20.000
5.   BRG01  Beras Ramos              Sembako          50    Karung 5kg   Rp 75.000
6.   BRG02  Gula Pasir Putih         Sembako          40    Bungkus 1kg  Rp 18.000
7.   BRG06  Kopi Bubuk Mantap        Minuman           5    Sachet 100g  Rp 11.000
8.   BRG09  Mie Instan Kari Ayam     Makanan         120    Bungkus 85g  Rp  3.500
9.   BRG10  Biskuit Kelapa Gurih     Makanan           8    Pack 300g    Rp  9.000
10.  BRG16  Saus Sambal Pedas        Bumbu Dapur      60    Botol 275ml  Rp  8.500
-----------------------------------------------------------------

--- Input Belanjaan Kasir ---
Pilih Nomor Barang (1-10) : 3
Masukkan Kuantitas        : 2
[Berhasil]: 2x Minyak Goreng Sawit masuk ke keranjang!

Tambah barang lagi? (1 = Ya, 0 = Selesai) : 1

Pilih Nomor Barang (1-10) : 5
Masukkan Kuantitas        : 1
[Berhasil]: 1x Beras Ramos masuk ke keranjang!

Tambah barang lagi? (1 = Ya, 0 = Selesai) : 0

=================================================================
                     STRUK PEMBELIAN KONSUMEN
                       WARUNG MAKMUR JAYA
=================================================================
Waktu Transaksi : 2026-11-09 10:30:00
Kasir Bertugas  : RAKHMAT DEDI G (NPM: 2026888999)
-----------------------------------------------------------------
1. Minyak Goreng Sawit       2 Pouch 2L  x Rp 35.000 = Rp  70.000
2. Beras Ramos               1 Karung    x Rp 75.000 = Rp  75.000
-----------------------------------------------------------------
Total Belanja Kotor                                  : Rp 145.000
Diskon Belanja (10% - Belanja >= Rp 100.000)         : Rp  14.500
-----------------------------------------------------------------
Total Tagihan Akhir                                  : Rp 130.500
Uang Pembayaran                                      : Rp 150.000
Uang Kembalian                                       : Rp  19.500
=================================================================

=================================================================
        TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA
      Struk ini merupakan bukti sah transaksi belanja Anda.
       Barang rusak dapat ditukar maksimal 1x24 jam sejak waktu
                        yang tertera di atas.
=================================================================
Dicetak oleh Sistem Kasir PBO 2026 | Mahasiswa: RAKHMAT DEDI G (2026888999)
=================================================================
```

---

## 10. Petunjuk & Format Pengumpulan Tugas

1. Kerjakan tugas pada bahasa pemrograman yang ditentukan (C++, Java, Python, JavaScript, TypeScript, PHP, C#, Kotlin, atau Dart).
2. Pastikan file kode program dinamai: `Program_Kasir_2a10_<NPM>.<ekstensi>`  
   *(Contoh: `Program_Kasir_2a10_2026888999.java`).*
3. Pastikan program dapat dikompilasi dan dijalankan tanpa galat (*error*), serta lolos seluruh pengujian mandiri (*Blackbox Testing Suite*).
4. Kumpulkan berkas tugas ke portal praktikum sesuai batas waktu yang ditetapkan.
