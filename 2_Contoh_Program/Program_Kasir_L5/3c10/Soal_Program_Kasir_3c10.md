# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3c10 (Polimorfisme Statis: *Method Overloading* & *Constructor Overloading*)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: POLIMORFISME STATIS (*OVERLOADING*)!**  
> Pada [Soal_Program_Kasir_3b20.md](../3b20/Soal_Program_Kasir_3b20.md), Anda telah menguasai pewarisan bertingkat dengan hak akses `protected` dan hierarki `Pelanggan`. Pada **Versi 3c10** ini, Anda memasuki babak **Polimorfisme** dengan fokus **Compile-Time Polymorphism (Overloading)**:  
> 1. ***Constructor Overloading***: Menyediakan lebih dari satu konstruktor pada class (`PelangganMember` dan `BarangRumahTangga`) dengan jumlah parameter berbeda (memanfaatkan nilai *default* lewat `this(...)`).  
> 2. ***Method Overloading***: Menyediakan method **`tambahItem(...)`** pada `Transaksi` dengan beberapa variasi parameter: `tambahItem(Barang, int)`, `tambahItem(Barang)` (otomatis 1 unit), dan `tambahItem(String kode, int, List<Barang>)` (cari berdasarkan kode SKU).  
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pilar Polimorfisme, **Bagian 3 baris 163–258** untuk membaca UML Class Diagram, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3b20.md](../3b20/Soal_Program_Kasir_3b20.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3c10` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3c10_<NPM>.java`) ke branch GitHub **`versi-3c10`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3c10](./README.md); sementara rujukan versi sebelumnya dapat dilihat pada [README.md modul 3b20](../3b20/README.md).

---

## 1. Latar Belakang Cerita

Operasional kasir Warung Makmur Jaya semakin ramai. Saat melayani pembeli yang hanya membeli **1 unit** barang (misalnya 1 botol saus atau 1 tube pasta gigi), kasir merasa terlalu lambat jika harus selalu mengetik angka kuantitas `1` berulang kali. Di sisi lain, saat barang dipindai (*scan*) berdasarkan **kode SKU** (misal `"BRG02"`), kasir ingin sistem dapat langsung mencari barang di etalase dan menambahkannya ke keranjang tanpa harus mencari objeknya secara manual terlebih dahulu.

Selain itu, saat mendaftarkan **Member baru** di kasir atau menerima **stok baru barang rumah tangga** berkondisi normal, kasir tidak ingin repot mengisi poin awal (`0`) atau status kemasan (`"BAIK"`) secara eksplisit setiap saat. Oleh karena itu, sistem perlu mendukung **Overloading** (*satu nama, banyak variasi parameter*).

---

## 2. Analisis Kebutuhan Sistem

1. **Constructor Overloading (Pendaftaran Ringkas & Nilai Default)**:
   - `BarangRumahTangga` memiliki 2 konstruktor:
     1. Konstruktor lengkap `(kode, nama, kategori, harga, stok, kondisiKemasan)`.
     2. Konstruktor ringkas `(kode, nama, kategori, harga, stok)` yang memanggil `this(..., "BAIK")`.
   - `PelangganMember` memiliki 2 konstruktor:
     1. Konstruktor lengkap `(idPelanggan, namaPelanggan, noMember, poinAwal)`.
     2. Konstruktor member baru `(idPelanggan, namaPelanggan, noMember)` yang memanggil `this(..., 0)`.
2. **Method Overloading pada `Transaksi.tambahItem(...)`**:
   - **`tambahItem(Barang barang, int kuantitas)`**: Menambah barang sesuai kuantitas yang diminta (validasi stok & kuantitas positif).
   - **`tambahItem(Barang barang)`**: *Overload* cepat untuk pembelian **1 unit** (mendelegasikan ke `tambahItem(barang, 1)`).
   - **`tambahItem(String kodeBarang, int kuantitas, List<Barang> etalase)`**: *Overload* berbasis pencarian **kode SKU** (*case-insensitive*) di etalase, lalu mendelegasikan ke `tambahItem(barangDitemukan, kuantitas)`.
3. **Integrasi pada `Kasir`**:
   - `Kasir` tetap menggunakan 4 barang acak non-sekuensial baru (`BRG02`, `BRG17`, `BRG08`, `BRG14`) dan 3 profil pelanggan (`PelangganReguler`, `PelangganMember` baru via konstruktor 3 parameter, dan `PelangganMember` lama via konstruktor 4 parameter).
   - Menyediakan opsi input cepat (beli 1 unit via overload, beli multi-unit, atau scan kode SKU).
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `satuan_<NPM>` pada `Barang` serta melengkapi etalase dari 4 barang menjadi **10 barang acak** dari tabel master `BRG01–BRG20`.
   - Menambahkan overload **`tambahItem_<NPM>(String kodeBarang, List<Barang> etalase)`** (kombinasi pencarian kode SKU + default 1 unit) pada `Transaksi` serta menerapkannya dalam simulasi transaksi/uji.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a (Core OOP — Selesai)**: `3a10` (`Barang`), `3a20` (`ItemBelanja` & `Transaksi`), `3a30` (`Kasir`).
4. **Versi 3b (Pewarisan / *Inheritance* — Selesai)**: `3b10` (`BarangKonsumsi` & `BarangRumahTangga`), `3b20` (`protected` & Hierarki `Pelanggan`).
5. 🎯 **Versi 3c (Polimorfisme)**:
   - 🎯 **Versi 3c10 (Fokus Modul Ini)**: **Polimorfisme Statis (*Method & Constructor Overloading*)**.
   - `3c20`: Polimorfisme Dinamis (`@Override` `isLayakJual()` & `hitungHargaJual()`).
   - `3c30`: `instanceof` & *Downcasting* Spesifik Subclass.
6. **Versi 3d (Abstraksi Murni)**: `3d10` (`abstract class Barang`), `3d20` (Interface `StrategiPromo`), `3d30` (Multiple Interfaces).
7. **Versi 3e (Persistence DAO)** & **Versi 3f (Exception Handling)** & **Versi 4a (GUI MVC)**.

---

## 4. Fokus Pengembangan Versi 3c10 & Diagram Alir / Class

### Pengantar Praktis: Kenapa Butuh *Overloading*? (Analogi Sehari-hari) & Bedanya dengan `3b20`

Pernah lihat tombol tambah item di mesin kasir atau aplikasi kasir cepat? Di situlah *Overloading* bekerja:

- ***Method Overloading* = Satu Nama Aksi, Banyak Cara Input:** Kasir tetap melakukan satu hal yang sama ("masukkan item ke keranjang"), tetapi caranya bisa berbeda-beda: `tambahItem(barang, qty)` (pilih item & ketik jumlah), `tambahItem(barang)` (klik cepat langsung 1 unit), atau `tambahItem("BRG02", qty, etalase)` (scan kode barcode SKU). Namanya sama semua (`tambahItem`), cukup dibedakan daftar parameternya!
- ***Constructor Overloading* = Daftar Member Cepat:** Saat daftar member baru, kalau poin awalnya memang `0`, kasir cukup pakai konstruktor 3 parameter yang otomatis mengisi `0` via `this(..., 0)` — tidak usah mengetik `0` berkali-kali.

| Aspek | Versi `3b20` (Pewarisan + Poin) | Versi `3c10` (Polimorfisme Statis / *Overloading*) |
| :--- | :--- | :--- |
| **Cara menambah item di `Transaksi`** | Satu bentuk saja (`tambahItem(Barang, int)`). | 3 bentuk `tambahItem(...)` berbeda parameter + 1 overload tugas mahasiswa (`tambahItem_<NPM>`). |
| **Cara daftar `PelangganMember` / `BarangRumahTangga`** | Selalu wajib mengisi seluruh parameter lengkap. | Tersedia konstruktor ringkas dengan nilai default lewat `this(...)`. |
| **Kapan compiler memilih method?** | Tunggal. | Sejak kompilasi (*compile-time polymorphism*) melihat jumlah & tipe argumen. |

### A. Diagram Alir Resolusi *Overloading* `tambahItem(...)` (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI"]) --> PilihMode{"Pilih Cara Input Item"}
    PilihMode -- "Objek + Qty" --> M1["{{tambahItem(Barang, int)}}"]
    PilihMode -- "Objek Saja (1 Unit)" --> M2["{{tambahItem(Barang)}}"]
    PilihMode -- "Kode SKU + Qty" --> M3["{{tambahItem(String, int, List)}}"]
    M2 -->|"Delegasi qty = 1"| M1
    M3 -->|"Cari SKU di Etalase"| Ketemu{"Barang Ditemukan?"}
    Ketemu -- Tidak --> Gagal[/Cetak Galat: Kode SKU Tidak Ditemukan/]
    Ketemu -- Ya --> M1
    M1 --> CekStok{"Stok Cukup?"}
    CekStok -- Tidak --> GagalStok[/Cetak Galat: Stok Tidak Mencukupi/]
    CekStok -- Ya --> Masuk["[Kurangi Stok & Tambah ke Keranjang]"]
    Masuk --> Selesai(["SELESAI"])
    Gagal --> Selesai
    GagalStok --> Selesai
```

### B. Diagram Kelas (*Class Diagram* Versi 3c10 — Fokus Overloading)

```mermaid
classDiagram
    class Barang {
        # kode : String
        # nama : String
        # kategori : String
        # harga : int
        # stok : int
        # satuan_NPM : String
    }
    class BarangRumahTangga {
        - kondisiKemasan : String
        + BarangRumahTangga(kode, nama, kategori, harga, stok, kondisiKemasan)
        + BarangRumahTangga(kode, nama, kategori, harga, stok)
    }
    class PelangganMember {
        - noMember : String
        - poin : int
        + PelangganMember(id, nama, noMember, poinAwal)
        + PelangganMember(id, nama, noMember)
    }
    class Transaksi {
        - noTransaksi : String
        - pelanggan : Pelanggan
        - daftarItem : List~ItemBelanja~
        + tambahItem(barang: Barang, kuantitas: int) boolean
        + tambahItem(barang: Barang) boolean
        + tambahItem(kodeBarang: String, kuantitas: int, etalase: List~Barang~) boolean
        + tambahItem_NPM(kodeBarang: String, etalase: List~Barang~) boolean
    }
    Barang <|-- BarangRumahTangga
    Transaksi "1" ..> "*" Barang : overloading lookup
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3c10

Keempat produk di bawah dipilih acak non-sekuensial dari Master `BRG01–BRG20` (berbeda dari baseline `3a30`, `3b10`, dan `3b20`):

| No | Kode | Nama Produk | Kategori | Subclass | Harga (Rp) | Stok | Info Tambahan Subclass |
| :-: | :---: | :--- | :--- | :--- | :---: | :---: | :--- |
| 1 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | `BarangKonsumsi` | 34.000 | 30 | `tanggalKadaluarsa`: `10-09-2027` |
| 2 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | `BarangRumahTangga` | 13.500 | 40 | `kondisiKemasan`: default `"BAIK"` (via overload constructor 5 arg) |
| 3 | `BRG08` | Susu Kental Manis Putih 370 g | Minuman | `BarangKonsumsi` | 12.500 | 45 | `tanggalKadaluarsa`: `22-11-2026` (mendekati kedaluwarsa) |
| 4 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | Bumbu Dapur | `BarangKonsumsi` | 15.000 | 35 | `tanggalKadaluarsa`: `05-06-2027` |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan kode baseline dosen **Versi 3c10** sebagai titik awal. Perhatikan bagaimana *constructor overloading* dan *method overloading* bekerja di Java, lalu lengkapi bagian yang sengaja dihilangkan sesuai matriks tugas di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **`BarangRumahTangga` (2 Konstruktor)** | **DISEDIAKAN DOSEN** | Konstruktor 6 argumen & konstruktor 5 argumen (default `kondisiKemasan = "BAIK"`). | Demonstrasi *constructor overloading* menggunakan `this(...)`. |
| 2 | **`PelangganMember` (2 Konstruktor)** | **DISEDIAKAN DOSEN** | Konstruktor 4 argumen (`poinAwal`) & konstruktor 3 argumen (member baru, default `poin = 0`). | Menunjukkan inisialisasi member baru secara ringkas. |
| 3 | **`Transaksi.tambahItem(...)` (3 Overload)** | **DISEDIAKAN DOSEN** | `tambahItem(Barang, int)`, `tambahItem(Barang)` (1 unit), dan `tambahItem(String kode, int, List<Barang>)`. | Memahami *compile-time polymorphism* melalui perbedaan daftar parameter. |
| 4 | **4 Produk Acak & 3 Profil Pelanggan** | **DISEDIAKAN DOSEN** | `BRG02`, `BRG17`, `BRG08`, `BRG14` + `Ibu Sari` (Reguler), `Pak Andi` (Member lama `1200` poin), & `Mba Rina` (Member baru `0` poin). | Menguji konstruktor overload pada katalog dan daftar pelanggan. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3C10-01`** | Atribut `satuan_<NPM>` di `Barang` & Ekspansi 10 Barang | Atribut `protected` (`String`) & Katalog | Tambahkan atribut `protected String satuan_<NPM>` pada `Barang` (lengkapi seluruh konstruktor `Barang`, `BarangKonsumsi`, dan `BarangRumahTangga`), tampilkan di tabel etalase, dan tambahkan **6 barang bebas** dari master `BRG01–BRG20` sehingga total menjadi **10 barang**. | `satuan_<NPM>: String` | `getSatuan_<NPM>(): String` + 10 item etalase |
| **`TGS-3C10-02`** | Konstruktor Overload di `BarangKonsumsi` | *Constructor Overloading* | Tambahkan konstruktor ke-2 pada `BarangKonsumsi` tanpa parameter `tanggalKadaluarsa` yang mengisi default `"31-12-2027"` menggunakan `this(...)`. | `(kode, nama, kategori, harga, stok, satuan_<NPM>)` | Objek `BarangKonsumsi` valid |
| **`TGS-3C10-03`** | Method Overload `tambahItem_<NPM>(String kodeBarang, List<Barang> etalase)` | *Method Overloading* (`boolean`) | Tambahkan method overload di `Transaksi` yang menerima kode SKU saja (tanpa kuantitas), lalu mendelegasikan ke `tambahItem(kodeBarang, 1, etalase)` untuk menambah tepat **1 unit**. | `kodeBarang: String`, `etalase: List<Barang>` | `boolean` (`true` jika berhasil, `false` jika SKU tidak ditemukan / stok habis) |
| **`TGS-3C10-04`** | Uji Overload di `Kasir` & Biodata | Integrasi & Watermarking | Pastikan fitur input cepat 1 unit & scan kode SKU dapat digunakan pada transaksi, serta ubah `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan biodata asli mahasiswa. | Input interaktif kasir | Header, Footer, & Struk resmi `.txt` |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada class `Kasir` dengan biodata asli mahasiswa.
- Wajib tampil pada **Header Program** (awal shift) dan **Footer Program** (penutup shift).

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut satuan pada `Barang` wajib bernama `satuan_<NPM>` (contoh: `satuan_22081010099`).
- Method overload cepat wajib bernama `tambahItem_<NPM>` (contoh: `tambahItem_22081010099`).
- Nama file pengumpulan wajib: `Program_Kasir_3c10_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Dilarang** memakai `abstract` (materi `3d10`) atau `instanceof` (materi `3c30`).
- **Dilarang** menghapus atau mengganti 4 barang baseline dosen (`BRG02`, `BRG17`, `BRG08`, `BRG14`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | `BarangRumahTangga` & `PelangganMember` memiliki *constructor overloading* dengan `this(...)`? | [ ] |
| 2 | `Transaksi` memiliki *method overloading* `tambahItem` (3 versi dosen + `tambahItem_<NPM>`)? | [ ] |
| 3 | Atribut `satuan_<NPM>` tampil di tabel etalase dan etalase berisi **10 barang**? | [ ] |
| 4 | Scan kode SKU bekerja *case-insensitive* (misal `"brg02"` cocok dengan `"BRG02"`)? | [ ] |
| 5 | Biodata asli tercetak di Header & Footer, dan file dinamai `Program_Kasir_3c10_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Polimorfisme Statis*** | Kemampuan program menentukan method/konstruktor mana yang dipanggil pada saat **kompilasi** (*compile-time*) berdasarkan jumlah dan tipe parameternya. |
| 2 | ***Method Overloading*** | Mendefinisikan dua atau lebih method dengan **nama yang sama** dalam satu class, tetapi memiliki daftar parameter (*signature*) yang berbeda. |
| 3 | ***Constructor Overloading*** | Mendefinisikan lebih dari satu konstruktor dalam satu class untuk memberi fleksibilitas inisialisasi objek (lengkap vs ringkas/default). |
| 4 | ***Constructor Chaining (`this(...)`)*** | Memanggil konstruktor lain di dalam class yang sama untuk menghindari duplikasi kode inisialisasi. |
| 5 | ***Method Signature*** | Kombinasi nama method dan urutan tipe data parameternya (tidak termasuk tipe *return value*). |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3C10-01`** | Positive — Overload 1 Unit (`tambahItem(Barang)`) | Pilih pelanggan `Mba Rina` (Member baru, `0` poin), pilih mode cepat 1 unit untuk `BRG17`, bayar `Rp 15.000`. | Total `Rp 13.500`, kembalian `Rp 1.500`, poin didapat `+135 poin`, saldo poin `135 poin`. | [ ] |
| **`TC-3C10-02`** | Positive — Overload Kode SKU (`tambahItem(String, int, List)`) | Pilih pelanggan `Pak Andi` (Member `1200` poin), input kode `"brg02"` qty `1` dan `"BRG14"` qty `2`, bayar `Rp 70.000`. | Total `Rp 64.000` (`34.000 + 30.000`), kembalian `Rp 6.000`, poin didapat `+640 poin`, saldo akhir `1.840 poin`. | [ ] |
| **`TC-3C10-03`** | Negative — Kode SKU Tidak Ditemukan | Masukkan kode `"BRG99"` pada mode scan SKU. | Pesan `[GALAT] Kode barang 'BRG99' tidak ditemukan di etalase!` tampil tanpa *crash*. | [ ] |
| **`TC-3C10-04`** | Unit — `tambahItem_<NPM>(String, List)` | Panggil `trx.tambahItem_<NPM>("BRG08", etalase)` pada driver uji. | Menambah tepat `1` unit `BRG08` (`Rp 12.500`) dan mengurangi stok `BRG08` dari `45` menjadi `44`. | [ ] |
| **`TC-3C10-05`** | Integrity — Watermarking & Nota | Jalankan program hingga tutup kasir. | Header & Footer memuat biodata mahasiswa; berkas `struk_TRX261201-001.txt` terbuat bersih. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
==================================================================================
             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c10)
        PBO ENGINE: POLIMORFISME STATIS (METHOD & CONSTRUCTOR OVERLOADING)
       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
==================================================================================
Identitas Pengembang : Rakhmat Dedi G
----------------------------------------------------------------------------------
Identitas Mahasiswa  :
Nama          : Budi Santoso
NPM           : 22081010099
Kelas         : IF-26-PBO
Versi Program : Versi 3c10
----------------------------------------------------------------------------------
...
>>> MEMULAI TRANSAKSI KONSUMEN #1 <<<
[INFO] Melayani: Mba Rina [Member: MBR-2026-02 | Saldo Poin: 0 poin]
Pilih Nomor Barang (1-4), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai:
...
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3c10` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3c10_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3c10_<NPM>.java`) dan berjalan tanpa error.
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke repositori GitHub pribadi `PBO-2026-<NPM>` pada branch **`versi-3c10`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`):** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3c10` + **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

> [!NOTE]
> Mahasiswa dapat menyalin driver uji ringkas berikut untuk menguji *constructor overloading* dan *method overloading* secara mandiri sebelum mengumpulkan tugas.

```java
public class UjiOverload3c10 {
    public static void main(String[] args) {
        PelangganMember mBaru = new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02");
        System.out.println("Poin awal member baru = " + mBaru.getPoin()); // Harus 0
        BarangRumahTangga brt = new BarangRumahTangga("BRG17", "Pasta Gigi", "Perlengkapan Mandi", 13500, 40);
        System.out.println("Kondisi default = " + brt.getKondisiKemasan()); // Harus BAIK
    }
}
```
