# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3a10 (Transisi Paradigma Menuju Pemrograman Berorientasi Objek Murni: Enkapsulasi Entitas Produk Class `Barang`, Konstruktor, Getter-Setter, & Array of Objects)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: WAJIB BACA PANDUAN KONSEP TRANSISI PBO TERLEBIH DAHULU!**  
> Versi 3a10 adalah gerbang pergeseran paradigma (*Paradigm Shift*) terbesar dalam perkuliahan: beralih dari Prosedural-Modular ke **Pemrograman Berorientasi Objek (PBO)** murni.  
> Jangan langsung terjun ke pengerjaan kode jika Anda belum memahami mengapa kita membuat Class dan Objek! Sebelum membaca instruksi soal ini lebih jauh, Anda **WAJIB membaca dokumen panduan konseptual**:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md)  
> *Rujukan Cepat untuk Membantu Pengerjaan Tugas Ini:*  
> - **Latar Belakang Filosofis & Definisi Pakar Dunia**: Lihat Bab 1, [Baris 7–76](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L7-L76).  
> - **Analisis Studi Kasus Menjadi Class/Method (OOA&D)**: Lihat Bab 2, [Baris 78–161](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L78-L161).  
> - **Panduan Lengkap UML Class Diagram & Simbol Visibilitas**: Lihat Bab 3, [Baris 163–257](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L163-L257).  
> - **Komparasi Kode Versi 2b vs Versi 3a10**: Lihat Bab 4, [Baris 259–347](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L259-L347).  
> - **Bedah Anatomi Kode Class `Barang`**: Lihat Bab 5, [Baris 349–438](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L349-L438).  
> - **Visualisasi Memori Stack vs Heap & Pointer Referensi**: Lihat Bab 6, [Baris 440–522](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L440-L522).  
> - **Koleksi Kumpulan Objek (*Array / List of Objects*)**: Lihat Bab 7, [Baris 524–553](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L524-L553).  
> - **Kamus Lengkap Istilah Fundamental PBO**: Lihat Bab 8, [Baris 555–582](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L555-L582).

> [!NOTE]
> **KETENTUAN BAHASA (JAVA SAJA), PANDUAN SETUP, & PENGUMPULAN GITHUB (SERI 3+):**
> - **Bahasa Wajib Pengumpulan Mahasiswa:** Mulai **Seri 3 (PBO Murni)** ke atas, tugas yang Anda kerjakan dan kumpulkan cukup dalam bahasa **Java** (`Program_Kasir_3a10_<NPM>.java`), tidak perlu mengumpulkan C++ dan bahasa lain lagi.
> - **Ingin Belajar Penjelasan & Contoh di 8 Bahasa Lain?** Contoh kode untuk C++, C#, Kotlin, Dart, TypeScript, JavaScript, Python, dan PHP tetap tersedia bersama penjelasan komparasi lengkapnya pada [README.md modul 3a10](./README.md) serta file di folder [Program_Kasir_L5/3a10/](./).
> - **Panduan Setup & Pengumpulan GitHub:** [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3a10` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).

---

## 1. Latar Belakang Cerita

Warung Makmur Jaya yang berlokasi strategis di Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (seputaran kampus Universitas Teknokrat Indonesia), telah sukses mengoperasikan sistem kasir modular hingga Seri 2b dengan persistensi data berkas ganda (*Dual Persistence*: log transaksi CSV dan berkas nota digital `.txt`).

Namun, seiring dengan pesatnya pertumbuhan operasional toko dan rencana integrasi fitur lanjutan (seperti manajemen multi-diskon, keanggotaan pelanggan, dan migrasi antarmuka grafis GUI), arsitektur kode prosedural berbasis *parallel arrays* (`kode[]`, `nama[]`, `kategori[]`, `harga[]`, `stok[]`) mulai menemui kendala skalabilitas (*scalability bottleneck*):

1. **Kerapuhan Keterikatan Data (*Loose Coupling Fragility*)**:  
   Atribut barang yang tercerai-berai dalam banyak array primitif paralel sangat rentan mengalami ketidaksinkronan (*desynchronization*). Jika salah satu array mengalami pergeseran indeks, seluruh identitas barang akan rusak.
2. **Ketiadaan Perlindungan Akses Data (*Lack of Data Hiding*)**:  
   Pada fungsi prosedural, nilai stok dan harga dapat diubah secara bebas oleh fungsi apa pun tanpa validasi logika bisnis (*uncontrolled direct mutation*).
3. **Kebutuhan Model Entitas Nyata (*Real-World Entity Modeling*)**:  
   Dunia ritel nyata memandang "Barang" sebagai sebuah kesatuan utuh yang memiliki karakteristik (kode, nama, harga, stok) dan perilaku (memotong stok, memeriksa ketersediaan).

Oleh karena itu, pada **Versi 3a10**, Pengembang Warung Makmur Jaya melakukan perombakan arsitektur fundamental (*Paradigm Shift*) dari pendekatan **Prosedural-Modular** menuju **Pemrograman Berorientasi Objek Murni (PBO / OOP)** dengan menciptakan entitas pertama: **Class `Barang`**.

> [!NOTE]
> **Fokus Pembelajaran Versi 3a10: Konsol Terminal & Dasar PBO Murni**  
> Pada versi ini, pembelajaran difokuskan 100% pada pemahaman dasar PBO murni (*Class*, *Object*, *Constructor*, *Encapsulation*, dan *Getter-Setter*) melalui antarmuka konsol/terminal. Pemodelan objek yang kokoh di terminal ini kelak akan menjadi fondasi utama ketika kita melangkah ke materi antarmuka grafis (GUI) pada Seri 4a.

---

## 2. Analisis Kebutuhan Sistem

Berdasarkan latar belakang tersebut, kebutuhan sistem kasir pada Versi 3a10 disimpulkan sebagai berikut:

1. **Pembungkusan Entitas ke Dalam Class `Barang` (*Encapsulation*)**:
   - Seluruh karakteristik barang dibungkus ke dalam sebuah class mandiri bernama `Barang`.
   - Menggunakan hak akses privat (`private`) untuk melindungi atribut internal dari modifikasi ilegal di luar class (*Information Hiding*).
2. **Inisialisasi Objek Melalui Konstruktor (*Parameterized Constructor*)**:
   - Menyediakan konstruktor berparameter untuk menjamin setiap instansiasi objek `Barang` memiliki data awal yang valid dan lengkap sejak awal keberadaannya di memori.
3. **Mekanisme Akses & Mutasi Data Terkontrol (*Getters & Setters*)**:
   - Menyediakan method *accessor* (`getKode()`, `getNama()`, `getKategori()`, `getHarga()`, `getStok()`) untuk membaca data.
   - Menyediakan method *mutator* (`setStok()`) yang dilengkapi validasi protektif (nilai stok tidak boleh negatif).
4. **Perilaku Bisnis Melekat pada Objek (*Instance Methods*)**:
   - Memindahkan logika bisnis stok ke dalam class itu sendiri melalui method `kurangiStok(int jumlah)`, `tambahStok(int jumlah)`, dan `isStokCukup(int kuantitas)`.
5. **Koleksi Etalase Berbasis Kumpulan Objek (*Array / List of Objects*)**:
   - Menggantikan seluruh array primitif paralel dengan satu kumpulan objek: `Barang[]` atau `List<Barang>`.
6. **Kepatuhan Clean Main Architecture (< 35 Baris Kode)**:
   - Fungsi `main()` tetap berukuran ringkas, murni bertindak sebagai orkestrator tingkat tinggi alur aplikasi.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

Berikut adalah peta jalan lengkap evolusi kode dari dasar sekuensial hingga arsitektur PBO modern:

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a**: Modularisasi Fungsi & Prosedur di RAM (`2a10` - `2a40`: modular etalase, return value, predikat boolean, clean main, hingga in-memory stock mutation).
7. **Versi 2b**: Operasi Berkas Eksternal & Persistensi Data (`2b10` - `2b21`: ingesti master CSV, log riwayat append mode, hingga ekspor nota digital mandiri `.txt`).
8. 🎯 **Versi 3a (Fokus Modul Ini - Transisi Pemrograman Berorientasi Objek Murni)**:
   - 🎯 **Versi 3a10 (Fokus Modul Ini)**: **Enkapsulasi Entitas Produk (Class `Barang`), Konstruktor, Getter-Setter, Method Perilaku Objek, & Array of Objects**.
   - **Versi 3a20**: Dekomposisi Objek Transaksi (Class `ItemTransaksi` & Class `Transaksi` / Agregasi Objek).
   - **Versi 3a30**: Manajemen Layanan POS Penuh (Class `Kasir` / Controller & Multi-Session Orchestration).
9. **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO untuk membaca & menulis objek `Barang` dan `Transaksi` ke file / SQLite).
10. **Versi 4a**: Antarmuka Grafis (GUI) berbasis Pola Arsitektur MVC (Model-View-Controller).

---

## 4. Fokus Pengembangan Versi 3a10 & Pemodelan Sistem Berorientasi Objek

### Pengantar Praktis: Kenapa Butuh `Class` & Enkapsulasi? (Analogi Sehari-hari) & Bedanya dengan `2b21`

Biar konsep perdana PBO ini langsung kebayang sebelum kamu mengedit kode:

- **Class = Cetakan Kue / Template Kartu Produk:** Selama ini di `2b21`, data 1 barang tercecer di 5 array berbeda (`kode[]`, `nama[]`, `harga[]`, dll.)—ibarat menaruh KTP di dompet kiri, KTM di tas, dan SIM di saku kanan; kalau satu geser indeksnya, semua ikut kacau. Dengan `class Barang`, seluruh data itu disatukan menjadi satu paket kartu objek yang utuh.
- **Enkapsulasi (`private`) + `Getter`/`Setter` = Brankas dengan Loket Teller:** Data stok dikunci `private` di dalam brankas supaya tidak bisa seenaknya diubah jadi `-99` dari luar. Kalau kode lain mau membaca atau mengubah stok, ia wajib lewat loket resmi `getStok()` / `setStok()` yang memeriksa validitasnya lebih dulu.

| Aspek | Versi `2b21` (Prosedural + CSV) | Versi `3a10` (PBO Murni Perdana) |
| :--- | :--- | :--- |
| **Penyimpanan data produk** | Array paralel terpisah (`kode[]`, `nama[]`, `harga[]`, `stok[]`). | Dibungkus jadi satu objek utuh `Barang` dalam `List<Barang>`. |
| **Keamanan stok & harga** | Bisa diubah langsung di mana saja tanpa pagar pengaman. | Terkunci `private`; wajib lewat konstruktor & `setStok()` yang tervalidasi. |
| **Fokus aksi (`kurangiStok`)** | Fungsi luar menerima array mentah sebagai parameter. | Method langsung menempel pada objek (`barang.kurangiStok(qty)`). |

Pada Versi 3a10, fokus pembelajaran adalah memahami pergeseran cara berpikir (*Mindset Shift*) dari fungsional/prosedural menuju pemodelan objek murni.

```
+-----------------------------------------------------------------------------------+
|                           PERGESERAN PARADIGMA (PBO)                             |
+-----------------------------------------------------------------------------------+
| PARADIGMA LAMA (PROSEDURAL - SERI 2b) :                                           |
| Array Kode[] ----\                                                                |
| Array Nama[] -----\                                                               |
| Array Kat[]   -----> Diikat manual oleh indeks [i] -> Prosedur kurangiStok(stok[]) |
| Array Harga[] ----/                                                               |
| Array Stok[]  ---/                                                                |
+-----------------------------------------------------------------------------------+
| PARADIGMA BARU (OBJECT-ORIENTED - VERSI 3a10) :                                   |
| +-------------------------------------------------------------------------------+ |
| | CLASS BARANG                                                                  | |
| | - kode, nama, kategori, harga, stok (Private Data Attributes)                 | |
| | + Barang(k, n, kat, h, s)          (Constructor)                              | |
| | + getKode(), getNama(), getHarga()..(Accessors)                               | |
| | + setStok(nilaiBaru)                (Mutator with Guarding)                   | |
| | + kurangiStok(qty), isStokCukup(qty)(Instance Behavior Methods)              | |
| +-------------------------------------------------------------------------------+ |
|       |                                                                           |
|       v diinstansiasi menjadi                                                     |
| List<Barang> etalase = [ Objek1, Objek2, Objek3, Objek4 ]                         |
+-----------------------------------------------------------------------------------+
```

### A. UML Class Diagram: Entitas Class `Barang` & Penjelasan Komprehensif

Standar internasional dalam pemodelan perangkat lunak berorientasi objek menggunakan **UML (*Unified Modeling Language*) Class Diagram**. Class Diagram berfungsi sebagai representasi visual cetak biru (*blueprint*) class: memetakan data apa saja yang disimpan dan tindakan apa saja yang dapat dilakukan oleh objek tersebut.

Berikut adalah representasi visual diagram class beserta 3 kompartemen pembentuknya:

```
+-----------------------------------------------------------------------------------+
|                                     Barang                                        | <=== [1. NAMA CLASS]
+-----------------------------------------------------------------------------------+
| - kode : String                                                                   |
| - nama : String                                                                   | <=== [2. DAFTAR ATRIBUT]
| - kategori : String                                                               |      (Attributes / State)
| - harga : int                                                                     |
| - stok : int                                                                      |
+-----------------------------------------------------------------------------------+
| + Barang(kode: String, nama: String, kategori: String, harga: int, stok: int)     |
| + getKode() : String                                                              |
| + getNama() : String                                                              |
| + getKategori() : String                                                          | <=== [3. DAFTAR METHOD]
| + getHarga() : int                                                                |      (Operations / Behavior)
| + getStok() : int                                                                 |
| + setStok(stokBaru: int) : void                                                   |
| + isStokCukup(kuantitas: int) : boolean                                           |
| + kurangiStok(kuantitas: int) : void                                              |
| + tampilkanBaris(noUrut: int) : void                                              |
+-----------------------------------------------------------------------------------+
```

```mermaid
classDiagram
    class Barang {
        -String kode
        -String nama
        -String kategori
        -int harga
        -int stok
        +Barang(String kode, String nama, String kategori, int harga, int stok)
        +getKode() String
        +getNama() String
        +getKategori() String
        +getHarga() int
        +getStok() int
        +setStok(int stokBaru) void
        +isStokCukup(int kuantitas) boolean
        +kurangiStok(int kuantitas) void
        +tampilkanBaris(int noUrut) void
    }
```

#### 1. Anatomi Tiga Kompartemen (Kotak) Class Diagram

Sebuah kotak Class Diagram selalu terbagi secara horizontal menjadi **3 kompartemen** utama:

1. **Kompartemen Atas (Nama Class)**:  
   Menuliskan nama cetak biru entitas, yaitu `Barang`.  
   - **Standar Penamaan**: Wajib menggunakan format **PascalCase** (diawali huruf kapital pada setiap kata, tanpa spasi, contoh: `Barang`, `Barang_NPM`, `TransaksiKasir`).
2. **Kompartemen Tengah (Daftar Atribut / *Attributes / State*)**:  
   Menampung seluruh variabel internal yang melekat pada objek untuk menyimpan data karakteristik barang (`kode`, `nama`, `kategori`, `harga`, `stok`).  
   - **Format Penulisan**: `visibilitas namaAtribut : TipeData` (contoh: `- kode : String`, `- harga : int`).  
   - **Standar Penamaan**: Menggunakan **camelCase** (Java, C++, C#, JS, TS, Kotlin, Dart) seperti `stokBaru`, atau **snake_case** (Python) seperti `stok_baru`.
3. **Kompartemen Bawah (Daftar Method / *Operations / Behavior*)**:  
   Menampung konstruktor dan seluruh operasi/perilaku yang dapat dijalankan oleh objek.  
   - **Format Penulisan**: `visibilitas namaMethod(namaParameter : TipeParameter) : TipeKembalian`  
   - **Dua Ragam Method Berdasarkan Nilai Kembalian**:  
     * **Fungsi (*Function Method*)**: Method yang mengembalikan suatu nilai data setelah selesai bekerja (memiliki *return type* selain `void`). Contoh: `getKode() : String`, `getHarga() : int`, `isStokCukup(kuantitas : int) : boolean`.  
     * **Prosedur (*Procedure Method*)**: Method yang hanya melakukan aksi tanpa mengembalikan nilai data apapun (bertipe `void`). Contoh: `setStok(stokBaru : int) : void`, `kurangiStok(kuantitas : int) : void`, `tampilkanBaris(noUrut : int) : void`.  
   - **Konstruktor (*Constructor*)**: Method istimewa yang bernama sama persis dengan nama Class, tanpa tipe kembalian (bahkan tanpa `void`), dan otomatis dijalankan saat objek diciptakan via operator `new`.

#### 2. Makna Simbol Visibilitas (*Access Modifiers*) UML

Tanda simbol di depan nama atribut atau method menunjukkan hak akses (*visibility*) yang diterapkan pada kode program:

| Simbol UML | Padanan Kata Kunci | Tingkat Hak Akses | Keterangan & Tujuan Penggunaan |
| :---: | :--- | :--- | :--- |
| **`-`** | `private` | **Hanya di dalam Class sendiri** | Digunakan pada **seluruh atribut data** (`-kode`, `-nama`, `-harga`, `-stok`). Kode di luar class dilarang menyentuh atribut ini secara langsung demi mencegah manipulasi ilegal (**Enkapsulasi**). |
| **`+`** | `public` | **Bisa diakses dari mana saja** | Digunakan pada **konstruktor, getter, setter, dan method perilaku**. Merupakan jalur protokol resmi bagi fungsi luar (seperti fungsi `main`) untuk berinteraksi dengan objek. |
| **`#`** | `protected` | **Class sendiri & class turunannya** | Digunakan saat menerapkan konsep Pewarisan (*Inheritance*). Hanya class pemilik dan class anak/turunannya yang boleh mengakses. *(Belum digunakan pada Versi 3a10)*. |
| **`~`** | `package / default` | **Dalam package / berkas yang sama** | Hak akses tingkat paket/folder. Berlaku jika programmer tidak menuliskan kata kunci visibilitas sama sekali. |

#### 3. PENTING: Miskonsepsi Pemula – Apakah Atribut PASTI Minus (`-`) dan Method PASTI Plus (`+`)?

Sebagai calon insinyur perangkat lunak, **JANGAN PERNAH berasumsi bahwa dalam PBO atribut itu PASTI bertanda `-` (private) dan method PASTI bertanda `+` (public)**! 

Penentuan simbol visibilitas adalah **keputusan perancangan (*Design Decision*) arsitek perangkat lunak**, bukan aturan sintaks kaku:

1. **Kapan Atribut BUKAN `-` (Bukan Private)?**
   - **Atribut Bertanda `+` (Public)**: Digunakan secara sah jika atribut tersebut berupa konstanta publik yang nilainya tidak pernah berubah (*read-only*), misalnya: `+ PPN : double = 0.11` atau `+ KAPASITAS_MAKSIMAL : int = 100`. Nilainya aman dibuka untuk umum karena tidak bisa dirusak (*immutable*).
   - **Atribut Bertanda `#` (Protected)**: Digunakan saat kita membangun hubungan Pewarisan (*Inheritance*). Atribut sengaja dibuka untuk class anak/turunannya agar dapat diakses langsung tanpa harus memanggil method getter, namun tetap tertutup dari dunia luar.
   - **Alasan Pemilihan `-` pada Class `Barang`**: Atribut `harga` dan `stok` pada Versi 3a10 diberi tanda `-` bukan karena aturan mati, melainkan karena data tersebut sangat sensitif dan wajib dilindungi dari pengubahan liar tanpa validasi logika bisnis (*Guarded State / Encapsulation*).

2. **Kapan Method BUKAN `+` (Bukan Public)?**
   - **Method Bertanda `-` (Private)**: Sangat sering digunakan di industri! Method privat adalah **Metode Pembantu Internal (*Private Helper Methods*)** yang sengaja disembunyikan dari luar. Fungsinya memecah logika komputasi rumit di dalam class agar kode lebih rapi dan modular. Pihak luar (seperti fungsi `main`) dilarang memanggil method ini karena hanya digunakan oleh internal objek itu sendiri.
     * *Contoh*: method `- validasiKarakterKode(kode: String) : boolean` atau `- catatLogInternal() : void`.
   - **Method Bertanda `#` (Protected)**: Method operasi khusus yang hanya boleh dipanggil atau di-*override* oleh class anak/turunannya (*Inheritance hook*).

> [!CAUTION]
> **Prinsip Dasar Rekayasa (Principle of Least Privilege)**:  
> Selalu terapkan **hak akses terendah yang memungkinkan**. Kunci seluruh atribut dan method pembantu internal menjadi `private` (`-`) secara default. Buka menjadi `protected` (`#`) atau `public` (`+`) **HANYA JIKA ADA KEBUTUHAN SAH** bahwa komponen luar memang wajib berinteraksi dengannya!

> [!TIP]
> **Pelajari Lebih Mendalam di Dokumen Panduan**:  
> Pembahasan komprehensif mengenai latar belakang UML Class Diagram, aturan sintaks, serta analisis perancangan berorientasi objek (OOA&D) dapat dibaca selengkapnya pada:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md Bab 3, Baris 163–257](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L163-L257).

---

### B. Cuplikan Deklarasi Class `Barang` (Snippet Konseptual)

```java
// Snippet Konseptual Class Barang (Java Baseline)
public class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

    public Barang(String kode, String nama, String kategori, int harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = Math.max(0, stok);
    }

    public String getKode() { return this.kode; }
    public String getNama() { return this.nama; }
    public String getKategori() { return this.kategori; }
    public int getHarga() { return this.harga; }
    public int getStok() { return this.stok; }

    public void setStok(int stokBaru) {
        if (stokBaru >= 0) this.stok = stokBaru;
    }

    public boolean isStokCukup(int kuantitas) {
        return kuantitas <= this.stok;
    }

    public void kurangiStok(int kuantitas) {
        if (isStokCukup(kuantitas)) {
            this.stok -= kuantitas;
        }
    }
}
```

> [!TIP]
> **Pelajari Bedah Kode Baris per Baris**:  
> Penjelasan rinci mengenai peran kata kunci `this`, cara kerja konstruktor, logika guarding pada setter, serta semantik referensi dapat dibaca pada:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md Bab 5, Baris 349–438](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md#L349-L438).

---

### C. UML Activity Diagram: Alur Transaksi Berorientasi Objek

Berikut adalah alur aktivitas sistem kasir berorientasi objek yang menggambarkan proses instansiasi objek, penampilan etalase, interaksi pemilihan barang, validasi stok pada objek, hingga mutasi stok internal menggunakan notasi standar **UML Activity Diagram**:

```mermaid
flowchart TD
    StartNode(["● MULAI (Titik Awal Alur Sistem)"]) --> ActInit["Inisialisasi etalase List&lt;Barang&gt; (Instansiasi 4 Objek)"]
    ActInit --> ActHeader["Tampilkan Header Program &amp; Identitas Dosen/Mahasiswa"]
    ActHeader --> DecisionSession{"Layani Pelanggan Baru?"}
    
    DecisionSession -- "[Ya]" --> ActCatalog["Tampilkan Etalase via objek.tampilkanBaris()"]
    ActCatalog --> ActInputItem["Input Nomor Pilihan Barang (1..N) atau 0 Selesai"]
    
    ActInputItem --> DecisionZero{"Pilihan == 0?"}
    
    DecisionZero -- "[Ya]" --> DecisionCart{"Keranjang Belanja Kosong?"}
    DecisionCart -- "[Ya - Kosong]" --> ActWarnEmpty["Peringatan: Keranjang Masih Kosong!"]
    ActWarnEmpty --> ActCatalog
    DecisionCart -- "[Tidak - Ada Item]" --> ActCheckout["Hitung Total Tagihan Keranjang"]
    
    DecisionZero -- "[Tidak]" --> DecisionValid{"Nomor Valid (1..N)?"}
    DecisionValid -- "[Tidak Valid]" --> ActWarnInvalid["Peringatan: Nomor Produk Tidak Valid!"]
    ActWarnInvalid --> ActCatalog
    
    DecisionValid -- "[Valid]" --> ActGetTarget["Ambil Referensi Objek: target = etalase.get(idx)"]
    ActGetTarget --> ActInputQty["Input Kuantitas Pembelian (qty)"]
    ActInputQty --> DecisionStock{"target.isStokCukup(qty)?"}
    
    DecisionStock -- "[Tidak Cukup]" --> ActWarnStock["Peringatan: Stok Objek Tidak Mencukupi!"]
    ActWarnStock --> ActCatalog
    DecisionStock -- "[Cukup]" --> ActAddToCart["Tambahkan Item ke Keranjang Belanja"]
    ActAddToCart --> ActCatalog
    
    ActCheckout --> ActInputCash["Input Uang Tunai Pembayaran Konsumen"]
    ActInputCash --> DecisionCash{"Uang Bayar >= Tagihan?"}
    DecisionCash -- "[Kurang]" --> ActWarnCash["Peringatan: Uang Pembayaran Kurang!"]
    ActWarnCash --> ActInputCash
    
    DecisionCash -- "[Cukup / Pas]" --> ActMutate["Mutasi Stok Objek: target.kurangiStok(qty)"]
    ActMutate --> ActReceipt["Cetak Struk Pembelian &amp; Ekspor Berkas .txt"]
    
    ActReceipt --> ActAskNext["Konfirmasi: Layani Pelanggan Baru? (1: Ya / 0: Tutup)"]
    ActAskNext --> DecisionSession
    
    DecisionSession -- "[Tutup Kasir (0)]" --> ActRecap["Cetak Rekapitulasi Shift &amp; Audit Sisa Stok Objek"]
    ActRecap --> ActFooter["Tampilkan Footer Identitas Dosen &amp; Mahasiswa"]
    ActFooter --> EndNode(["◎ SELESAI (Final Node)"])
```

---

## 5. Daftar Data / Inventaris Master

Tabel master 20 produk kelontong Warung Makmur Jaya sebagai rujukan data:

| No | Kode Barang | Nama Produk | Kategori | Satuan / Ukuran | Harga Satuan (Rp) | Stok Awal |
| :-: | :---: | :--- | :--- | :--- | :---: | :---: |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | Karung | 68.000 | 25 |
| 2 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | Pouch | 34.000 | 30 |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | Sembako | Bungkus | 16.500 | 40 |
| 4 | `BRG04` | Tepung Terigu Serbaguna 1 kg | Sembako | Bungkus | 12.000 | 35 |
| 5 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | Sembako | Karpet | 28.000 | 50 |
| 6 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | Bungkus | 18.000 | 30 |
| 7 | `BRG07` | Teh Celup Melati Kotak 25s | Minuman | Kotak | 7.500 | 50 |
| 8 | `BRG08` | Susu Kental Manis Putih 370 g | Minuman | Kaleng | 12.500 | 45 |
| 9 | `BRG09` | Air Mineral Galon 19 L | Minuman | Galon | 20.000 | 20 |
| 10 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | Minuman | Botol | 22.000 | 25 |
| 11 | `BRG11` | Biskuit Kelapa Kaleng 450 g | Makanan Ringan | Kaleng | 25.000 | 20 |
| 12 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | Bungkus | 3.500 | 100 |
| 13 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | Botol | 21.000 | 30 |
| 14 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | Bumbu Dapur | Botol | 15.000 | 35 |
| 15 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | Batang | 4.500 | 70 |
| 16 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | Perlengkapan Mandi | Botol | 24.000 | 25 |
| 17 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | Tube | 13.500 | 40 |
| 18 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | Perlengkapan Rumah | Bungkus | 19.500 | 35 |
| 19 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah | Pouch | 14.000 | 45 |
| 20 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | Perlengkapan Rumah | Pouch | 13.000 | 30 |

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

> [!IMPORTANT]
> **PANDUAN PENGERJAAN: METODE PEMBELAJARAN "THE MISSING CODE"**  
> **TUGAS MAHASISWA BUKAN MEMBUAT PROGRAM DARI NOL!**  
> Dosen telah menyediakan berkas contoh program resmi (*Baseline Code*) yang sudah berjalan sempurna. Mahasiswa bertugas mengambil berkas contoh program dosen tersebut, kemudian melengkapi bagian-bagian yang sengaja dihilangkan (*The Missing Code*) serta menambahkan identitas diri sesuai rincian penugasan di bawah ini.

---

### A. Fitur pada Program Contoh (Baseline Dosen)

Tabel berikut merinci fitur yang **TELAH DISEDIAKAN LENGKAP OLEH DOSEN** pada program contoh sebagai bahan rujukan:

| No | Komponen Baseline | Status Implementasi | Rincian Implementasi yang SUDAH DIBUAT Dosen | Keterangan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **Deklarasi Class `Barang`** | **DISEDIAKAN DOSEN** | Mendeklarasikan class `Barang` dengan 5 atribut privat: `kode`, `nama`, `kategori`, `harga`, dan `stok`. *(Atribut `satuan` sengaja dihilangkan dosen)*. | Menerapkan konsep Enkapsulasi data (*Information Hiding*). |
| 2 | **Konstruktor Berparameter** | **DISEDIAKAN DOSEN** | `Barang(kode, nama, kat, harga, stok)` yang menginisialisasi nilai awal 5 atribut objek saat dibuat di memori via operator `new`. | Menjamin integritas data objek sejak detik pertama lahir. |
| 3 | **Accessor Methods (Getters)** | **DISEDIAKAN DOSEN** | `getKode()`, `getNama()`, `getKategori()`, `getHarga()`, `getStok()` untuk membaca nilai atribut privat secara aman. | Protokol resmi membaca atribut internal objek. |
| 4 | **Mutator Method (Setter)** | **DISEDIAKAN DOSEN** | `setStok(int stokBaru)` dengan validasi penjaga (*guarding*: nilai stok baru tidak boleh bernilai negatif). | Proteksi mutasi state internal objek dari nilai ilegal. |
| 5 | **Metode Perilaku Mandiri** | **DISEDIAKAN DOSEN** | `isStokCukup(int kuantitas)` dan `kurangiStok(int kuantitas)` yang beroperasi langsung memotong stok internal milik objek. | Konsep *Object Behavior* (objek bertindak mandiri). |
| 6 | **Format Cetak Baris Etalase** | **DISEDIAKAN DOSEN** | `tampilkanBaris(int noUrut)` mencetak 6 kolom tabel: No, Kode, Nama Produk, Kategori, Harga Satuan, dan Stok. | Delegasi tanggung jawab cetak data ke objek terkait. |
| 7 | **Koleksi 4 Objek Etalase** | **DISEDIAKAN DOSEN** | Menampung 4 produk acak master dosen: `BRG07` (Teh Celup), `BRG02` (Minyak Goreng), `BRG15` (Sabun Mandi), `BRG12` (Mie Instan Goreng). | Menggantikan 5 array paralel menjadi 1 koleksi objek. |
| 8 | **Alur Transaksi & Clean Main** | **DISEDIAKAN DOSEN** | Alur belanja multi-sesi, validasi stok objek, kalkulasi tagihan, pelunasan tunai, ekspor nota digital, dan fungsi `main()` ringkas (< 35 baris). | *Clean Architecture* & orkestrasi tingkat tinggi. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

Tabel berikut merinci modifikasi spesifik yang **WAJIB DILENGKAPI / DITAMBAHKAN OLEH MAHASISWA** pada kode contoh dosen:

| Kode Tugas | Komponen yang Dimodifikasi | Status Pengerjaan | Spesifikasi Rincian Pengerjaan Mahasiswa | Data / Parameter Input | Output / Hasil yang Diharapkan |
| :---: | :--- | :---: | :--- | :--- | :--- |
| **TGS-3A10-01** | **Atribut `satuan_NPM`** | **WAJIB DITAMBAHKAN** | Menambahkan atribut privat ke-6 bertipe string: `private String satuan_NPM;` ke dalam Class `Barang_<NPM>`. *(Atribut yang sengaja dihilangkan dosen)*. | Deklarasi atribut Class | Atribut `satuan_NPM` terlindungi di dalam class. |
| **TGS-3A10-02** | **Konstruktor 6 Parameter** | **WAJIB DITAMBAHKAN** | Memperbarui konstruktor dari 5 parameter (dosen) menjadi 6 parameter: `Barang_<NPM>(kode, nama, kat, harga, stok, satuan_NPM)` untuk menginisialisasi atribut satuan. | 6 argumen data produk | Objek baru lahir lengkap dengan satuan di memori Heap. |
| **TGS-3A10-03** | **Accessor & Mutator Satuan** | **WAJIB DITAMBAHKAN** | Menambahkan method `public String getSatuan_NPM()` untuk membaca satuan dan `public void setSatuan_NPM(String satuanBaru)` untuk memperbarui satuan. | Parameter string satuan baru | Getter mengembalikan string, setter bertipe `void`. |
| **TGS-3A10-04** | **Pembaruan Format Baris Etalase** | **WAJIB DIMODIFIKASI** | Menyesuaikan method `tampilkanBaris_NPM(int noUrut)` agar mencetak **7 kolom rapi**: No, Kode, Nama Produk, Kategori, Stok, **Satuan/Ukuran**, dan Harga Satuan. | `int noUrut` | Baris tabel etalase 7 kolom tercetak rapi di terminal. |
| **TGS-3A10-05** | **Ekspansi Etalase Jadi 10 Objek** | **WAJIB DITAMBAHKAN** | Menambahkan **6 objek barang baru bebas** dari Tabel Master 20 Produk ke dalam etalase mahasiswa, sehingga total etalase berisi **tepat 10 objek produk** lengkap dengan stok dan satuan. | 6 produk baru dari tabel master | Koleksi etalase berisi tepat 10 objek `Barang_<NPM>`. |
| **TGS-3A10-06** | **Watermarking Identitas Mahasiswa** | **WAJIB DILENGKAPI** | Mengisi variabel identitas mahasiswa (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) yang pada contoh dosen bernilai default (`Budi Santoso`, `22081010099`, `IF-26-PBO`) dengan data diri mahasiswa sendiri, sedangkan identitas dosen pengembang (`Rakhmat Dedi G`) tetap dipertahankan. | String identitas diri mahasiswa | Header & Footer menampilkan Kelas, NPM, dan Nama Mahasiswa. |
| **TGS-3A10-07** | **Standar Penamaan Unik (`_NPM`)** | **WAJIB DITERAPKAN** | Memberi akhiran `_NPM` pada nama class (`Barang_<NPM>`), atribut baru, dan menamai berkas jawaban: `Program_Kasir_3a10_<NPM>.<ekstensi>`. | Penamaan kode sumber | Berkas kode sumber unik dan bebas plagiasi. |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)

Setiap mahasiswa wajib menampilkan data identitas diri yang dicetak langsung oleh program:
* **Header Program (Spanduk Awal)**: Menampilkan spanduk Warung Makmur Jaya, alamat Jl. ZA. Pagar Alam No. 9-11 (Universitas Teknokrat Indonesia), WhatsApp `0811-7200-2026`, baris `Identitas Pengembang : Rakhmat Dedi G`, serta `Identitas Mahasiswa` yang memuat Nama, NPM, dan Kelas Mahasiswa.
* **Footer Program (Penutup)**: Menampilkan status penutupan shift kasir, nama pengembang (`Rakhmat Dedi G`), serta identitas mahasiswa di akhir keluaran terminal.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas

1. Seluruh variabel baru, class, atribut, atau method yang dibuat oleh mahasiswa wajib diberi akhiran NPM (misal: `class Barang_22081010099`, `getSatuan_22081010099()`).
2. Berkas kode sumber wajib berbahasa **Java** dan dinamai:
   * Kode Sumber Java: `Program_Kasir_3a10_<NPM>.java` *(Contoh: `Program_Kasir_3a10_22081010099.java`)*.
   * *(Catatan: Penjelasan dan contoh implementasi untuk 8 bahasa lain seperti C++, Python, C#, Kotlin, Dart, PHP, JS, dan TS dapat dibaca sebagai referensi pada [`README.md` modul 3a10](./README.md) di `2_Contoh_Program/Program_Kasir_L5/3a10/`)*.
3. **Koneksi GitHub Pribadi & Branch Versi 3a10:**
   * Unggah ke repositori `Private` GitHub (`PBO-2026-<NPM>`), undang akun dosen `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*, dan simpan khusus pada branch **`versi-3a10`** (lihat [Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)).

### E. Batasan Ketat Pengerjaan

1. **Wajib Menerapkan Konsep Class & Objek Murni**: Seluruh data produk toko wajib dibungkus ke dalam Class `Barang_<NPM>`. Penggunaan array primitif terpisah untuk menyimpan atribut produk dilarang keras.
2. **Atribut Wajib Private (Encapsulation)**: Seluruh atribut data dalam Class `Barang_<NPM>` wajib bersifat `private`. Akses dari luar class wajib melalui getter/setter atau method perilaku.
3. **Fungsi `main()` Wajib Ringkas**: Panjang instruksi fungsi `main()` dibatasi ketat maksimal 35 baris kode.

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Kriteria Evaluasi Mandiri | Status |
| :-: | :--- | :---: |
| 1 | Class `Barang_<NPM>` telah terdefinisi dengan seluruh atribut privat (termasuk `satuan_NPM`). | [ ] |
| 2 | Konstruktor berparameter 6 argumen terimplementasi dengan benar. | [ ] |
| 3 | Seluruh method getter dan setter telah terpasang dengan validasi protektif. | [ ] |
| 4 | Method `isStokCukup_NPM()` dan `kurangiStok_NPM()` bekerja langsung pada atribut internal objek. | [ ] |
| 5 | Etalase toko menampung tepat 10 objek produk acak dari tabel inventaris master. | [ ] |
| 6 | Transaksi kasir berhasil memotong sisa stok objek di memori secara presisi. | [ ] |
| 7 | Watermarking identitas diri (Nama, NPM, Kelas) tercetak di Header & Footer program. | [ ] |
| 8 | Fungsi `main()` berukuran ringkas kurang dari 35 baris kode. | [ ] |
| 9 | Berkas Java `Program_Kasir_3a10_<NPM>.java` sudah diunggah ke repo `Private` GitHub pada branch **`versi-3a10`** dan dosen sudah diundang sebagai *Collaborator*. | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Class (Kelas)** | Cetak biru (*blueprint*) atau kerangka konseptual yang mendefinisikan atribut (data) dan method (perilaku) dari suatu entitas. |
| 2 | **Object (Objek / Instans)** | Perwujudan nyata (*instance*) dari suatu Class yang menempati ruang memori tertentu pada saat program dieksekusi. |
| 3 | **Encapsulation (Enkapsulasi)** | Prinsip pembungkusan data dan method ke dalam satu kesatuan class serta membatasi akses langsung dari luar demi keamanan data. |
| 4 | **Data Hiding (Penyembunyian Data)** | Praktik menyembunyikan rincian internal objek menggunakan pengubah akses `private` sehingga tidak dapat diubah sembarangan. |
| 5 | **Constructor (Konstruktor)** | Method khusus yang secara otomatis dieksekusi saat suatu objek pertama kali dibuat (*instantiated*) untuk menginisialisasi nilainya. |
| 6 | **Getter (Accessor)** | Method publik yang bertugas membaca atau mengambil nilai dari atribut privat tanpa memberi izin pengubahan data. |
| 7 | **Setter (Mutator)** | Method publik yang bertugas memperbarui nilai dari atribut privat dengan menyertakan aturan validasi data. |
| 8 | **Instance Method** | Method yang menempel pada objek tertentu dan memiliki akses langsung ke state internal objek tersebut (`this` / `self`). |
| 9 | **Array of Objects / Collection** | Struktur data penampung yang menyimpan sekumpulan referensi objek dari tipe Class yang sama. |
| 10 | **Paradigm Shift** | Perubahan mendasar dalam cara menyusun arsitektur dan pola pikir logika kode (dari prosedur sekuensial menjadi pemodelan objek). |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING & VALIDASI LOGIKA)

| ID Uji | Kategori & Fitur Diuji | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Keberhasilan (*Pass/Fail*) |
| :---: | :--- | :--- | :--- | :--- |
| **TC-3A10-01** | **Instansiasi & Inisialisasi Objek** | Eksekusi inisialisasi etalase toko. | Seluruh objek `Barang` berhasil diinstansiasi dengan atribut kode, nama, kategori, harga, stok, dan satuan terisi presisi di heap memori. | **PASS** jika seluruh data produk etalase tercetak utuh tanpa nilai `null` atau `undefined`. |
| **TC-3A10-02** | **Akses Terproteksi via Getter** | Pemanggilan etalase toko di awal sesi. | Data produk ditampilkan rapi ke layar terminal melalui perantara method `get*()` atau `tampilkanBarisEtalase()`. | **PASS** jika etalase 7 kolom tampil simetris dan rapi. |
| **TC-3A10-03** | **Guarding Stok via Method Objek** | Pilih produk (misal stok: 30), input kuantitas beli: `35`. | Method `target.isStokCukup(35)` mengembalikan `false`. Sistem menolak dan mencetak peringatan bahwa stok tidak mencukupi. | **PASS** jika transaksi dengan kuantitas melampaui stok internal objek ditolak. |
| **TC-3A10-04** | **Mutasi Stok via Method Objek** | Beli 2 unit produk (stok awal: 30). Lakukan pelunasan tunai. | Method `target.kurangiStok(2)` memotong stok internal objek menjadi 28 unit. Sisa stok di etalase pada sesi berikutnya mencatat 28 unit. | **PASS** jika pemotongan stok objek berhasil dan termutasi in-place di memori. |
| **TC-3A10-05** | **Guarding Pembayaran Tunai** | Tagihan belanja: Rp 50.000. Input bayar: `40000`, lalu `60000`. | Nominal Rp 40.000 ditolak dengan info kekurangan Rp 10.000. Nominal Rp 60.000 disetujui dengan kembalian Rp 10.000. | **PASS** jika guarding uang kurang bekerja sempurna. |
| **TC-3A10-06** | **Audit Stok Kritis Akhir Shift** | Tutup kasir (input opsi `0`). | Sistem menelusuri seluruh objek di koleksi, mendeteksi objek dengan stok $\le 10$, dan mencetak tabel audit status stok kritis. | **PASS** jika objek dengan stok kritis teridentifikasi akurat. |
| **TC-3A10-07** | **Integritas Watermark Biodata** | Periksa awal dan akhir keluaran program. | Header dan Footer terminal menampilkan Kelas, NPM, dan Nama Lengkap mahasiswa secara konsisten. | **PASS** jika identitas mahasiswa tampil di Header dan Footer. |

---

## 9. Contoh Target Output Terminal

```text
================================================================================
             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)
          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS
       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
================================================================================
Identitas Pengembang : Rakhmat Dedi G
--------------------------------------------------------------------------------
Identitas Mahasiswa  :
Nama          : Budi Santoso
NPM           : 22081010099
Kelas         : IF-26-PBO
Versi Program : Versi 3a10
--------------------------------------------------------------------------------

>>> MEMULAI TRANSAKSI KONSUMEN #1 <<<

DAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):
--------------------------------------------------------------------------------
| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |
--------------------------------------------------------------------------------
|  1 | BRG07  | Teh Celup Melati Kotak 25s       | Minuman            | Rp   7.500 |   50 |
|  2 | BRG02  | Minyak Goreng Sawit 2 L          | Sembako            | Rp  34.000 |   30 |
|  3 | BRG15  | Sabun Mandi Batang 85 g          | Perlengkapan       | Rp   4.500 |   70 |
|  4 | BRG12  | Mie Instan Goreng Spesial 85 g   | Makanan Cepat Saji | Rp   3.500 |  100 |
--------------------------------------------------------------------------------
Pilih Nomor Barang (1-4) atau 0 untuk Selesai: 2
Masukkan Kuantitas Beli untuk [Minyak Goreng Sawit 2 L]: 35
[GALAT] Stok tidak mencukupi! Sisa stok [Minyak Goreng Sawit 2 L] adalah 30.

Pilih Nomor Barang (1-4) atau 0 untuk Selesai: 2
Masukkan Kuantitas Beli untuk [Minyak Goreng Sawit 2 L]: 1
[OK] 1 unit [Minyak Goreng Sawit 2 L] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-4) atau 0 untuk Selesai: 1
Masukkan Kuantitas Beli untuk [Teh Celup Melati Kotak 25s]: 2
[OK] 2 unit [Teh Celup Melati Kotak 25s] berhasil dimasukkan ke keranjang belanja.

Pilih Nomor Barang (1-4) atau 0 untuk Selesai: 0

RINGKASAN KERANJANG BELANJA:
----------------------------------------------------------------------
1. Minyak Goreng Sawit 2 L          x   1 @ Rp  34.000 = Rp 34.000
2. Teh Celup Melati Kotak 25s       x   2 @ Rp   7.500 = Rp 15.000
----------------------------------------------------------------------
TOTAL TAGIHAN BELANJA : Rp 49.000
Masukkan Uang Tunai Pembayaran (Rp): 40000
[PERINGATAN] Uang kurang sebesar Rp 9.000! Silakan bayar pas atau lebih.
Masukkan Uang Tunai Pembayaran (Rp): 50000

============================================================
          STRUK PEMBELIAN WARUNG MAKMUR JAYA
============================================================
No. Transaksi : TRX261117-001
Total Tagihan : Rp 49.000
Uang Dibayar  : Rp 50.000
Uang Kembalian: Rp 1.000
============================================================
[INFO] Nota resmi berhasil diekspor ke 'struk_TRX261117-001.txt'

Apakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

================================================================================
           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK
================================================================================
Total Pelanggan Terlayani : 1 Orang
Total Omset Penjualan     : Rp 49.000

STATUS SISA STOK PADA OBJEK ETALASE:
--------------------------------------------------------------------------------
| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |
--------------------------------------------------------------------------------
|  1 | BRG07  | Teh Celup Melati Kotak 25s       | Minuman            |        48 |
|  2 | BRG02  | Minyak Goreng Sawit 2 L          | Sembako            |        29 |
|  3 | BRG15  | Sabun Mandi Batang 85 g          | Perlengkapan       |        70 |
|  4 | BRG12  | Mie Instan Goreng Spesial 85 g   | Makanan Cepat Saji |       100 |
--------------------------------------------------------------------------------
================================================================================
         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA
         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.
Pengembang : Rakhmat Dedi G
Mahasiswa  : Budi Santoso | NPM: 22081010099 | Kelas: IF-26-PBO
Versi Program : Versi 3a10
================================================================================
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3a10` + Classroom)

1. **Bahasa & Nama Berkas Kode Sumber**:  
   Tugas dikerjakan dan dikumpulkan cukup dalam bahasa **Java**:  
   `Program_Kasir_3a10_<NPM>.java` *(Contoh: `Program_Kasir_3a10_22081010099.java`)*.  
   *(Contoh pembanding & penjelasan untuk 8 bahasa lain dapat dipelajari pada `2_Contoh_Program/Program_Kasir_L5/3a10/README.md`)*.
2. **Registrasi Repo Utama (Cukup 1× di Awal Semester)**:  
   Buat repositori `Private` `PBO-2026-<NPM>`, undang akun dosen `rakhmatdedigaiasistenngoding-crypto` sebagai **Collaborator**, lalu laporkan URL repo utama + screenshot undangan via **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)**.
3. **Push ke Branch & Lapor Form Pengumpulan**:  
   - Push `Program_Kasir_3a10_<NPM>.java` ke branch **`versi-3a10`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas pada **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
4. **Serahkan di Google Classroom (`+ Tambah atau buat`)**:  
   Lampirkan **2 item**: (a) **Tautan (`Link`)** ke branch `.../tree/versi-3a10` dan (b) **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.
5. **Kerapian Kode**:  
   Kode sumber wajib memiliki indentasi rapi, komentar edukatif, dan mematuhi standar konvensi penamaan Java (*Oracle Java Code Conventions*).
