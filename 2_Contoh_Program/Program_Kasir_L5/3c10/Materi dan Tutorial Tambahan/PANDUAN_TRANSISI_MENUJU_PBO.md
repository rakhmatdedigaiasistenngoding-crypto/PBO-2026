# PANDUAN TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO)
## Dari Pola Pikir Prosedural-Modular Menuju Pemodelan Objek Nyata (*Object-Oriented Paradigm*)
### Studi Kasus Komprehensif: Sistem Kasir Retail "Warung Makmur Jaya"

---

## 1. Pengantar Filosofis & Paradigma: Mengapa Harus PBO?

Selamat datang di babak baru perjalanan rekayasa perangkat lunak Anda.

Hingga Seri 2b, Anda telah berhasil membangun program kasir yang modular: memecah kode ke dalam subprogram (fungsi dan prosedur), membaca berkas katalog master CSV, mencatat log transaksi harian secara persisten, hingga mengekspor nota digital `.txt`. Seluruh pencapaian tersebut dibangun menggunakan pendekatan **Pemrograman Prosedural-Modular**.

Namun, seiring dengan bertambahnya kompleksitas sistem, pendekatan prosedural mulai memperlihatkan keterbatasan struktural yang signifikan.

### A. Definisi Resmi PBO Menurut Tokoh dan Pakar Dunia

Untuk memahami PBO secara kokoh, mari merujuk pada definisi formal dari para pelopor rekayasa perangkat lunak dunia:

1. **Grady Booch (Bapak UML dan Perancangan Berorientasi Objek)**:
   > *"Pemrograman Berorientasi Objek adalah suatu metode implementasi di mana program diorganisasikan sebagai kumpulan objek-objek yang saling bekerja sama, yang masing-masing merupakan instansiasi dari suatu class, dan yang seluruh class-nya merupakan anggota dari suatu hierarki class yang disatukan melalui hubungan pewarisan."*  
   > *(Object-Oriented Analysis and Design with Applications, 3rd Edition)*.

2. **Bertrand Meyer (Pencipta Bahasa Eiffel & Konsep Design by Contract)**:
   > *"Metode berorientasi objek adalah upaya membangun perangkat lunak berdasarkan deskripsi tipe-tipe data abstrak (data abstractions) yang memadukan struktur data dengan operasi-operasi yang sah atas struktur data tersebut."*  
   > *(Object-Oriented Software Construction)*.

3. **Robert C. Martin / "Uncle Bob" (Penulis *Clean Code* & Penggagas Prinsip SOLID)**:
   > *"PBO bukanlah sekadar membungkus data dan fungsi bersama-sama. Esensi sejati PBO adalah kemampuan untuk mengendalikan ketergantungan kode (dependency inversion) melalui batas-batas arsitektur yang aman, sehingga data terlindungi dari manipulasi liar."*  
   > *(Clean Architecture: A Craftsman's Guide to Software Structure and Design)*.

4. **Dokumentasi Resmi Oracle Java**:
   > *"Objek adalah kunci untuk memahami teknologi berorientasi objek. Di dunia nyata, objek memiliki dua karakteristik utama: keadaan (state) dan perilaku (behavior). Dalam pemrograman, objek menyimpan keadaannya dalam field (atribut) dan mengekspos perilakunya melalui method."*  
   > *(The Java™ Tutorials - Object-Oriented Programming Concepts)*.

---

### B. Kerapuhan Pemrograman Prosedural pada Sistem Skala Besar

Bayangkan Warung Makmur Jaya berkembang pesat dari warung kecil dengan 4 barang menjadi jaringan minimarket modern dengan **10.000 jenis barang**, memiliki sistem keanggotaan (*membership*), multi-level diskon, keranjang belanja dinamis, dan sistem multi-kasir.

Jika kita memaksakan pendekatan prosedural murni pada skala tersebut, kita akan menghadapi tiga hambatan besar:

1. **Bencana *Parallel Arrays* (Array Paralel yang Terpecah-Belah)**:  
   Pada pendekatan prosedural, data satu barang dipecah ke dalam beberapa array yang terpisah:
   ```text
   String kode[10000];
   String nama[10000];
   String kategori[10000];
   int harga[10000];
   int stok[10000];
   String satuan[10000];
   ```
   Keenam array ini hanya dihubungkan oleh "asumsi rentan" bahwa indeks `[i]` pada array `kode` berpasangan dengan indeks `[i]` pada array `harga` dan `stok`.  
   **Risiko Fatal**: Jika ada fungsi yang mengurutkan (*sorting*) array `nama` tanpa mengurutkan 5 array lainnya secara bersamaan, data toko akan rusak total (*desynchronized*)—misalnya harga Minyak Goreng tertukar dengan harga Sabun Mandi.

2. **Ketiadaan Perlindungan Data (*No Information Hiding / Uncontrolled Mutation*)**:  
   Pada pemrograman prosedural, variabel array dapat diakses dan diubah secara bebas oleh fungsi mana pun. Tidak ada mekanisme penjagaan data (*data encapsulation*):
   ```text
   // Fungsi mana pun pada baris ke-500 dapat melakukan kesalahan logika ini:
   stok[target] = -50;  // Komputer menerima nilai ini, padahal di dunia nyata stok tidak boleh negatif!
   harga[target] = 0;   // Barang secara tidak sengaja ter-reset menjadi gratis!
   ```

3. **Pembengkakan Parameter Fungsi (*Parameter Bloat*)**:  
   Setiap kali Anda membuat fungsi baru (misalnya menghitung subtotal, memproses nota, mengecek ketersediaan), fungsi tersebut terpaksa menerima belasan array sekaligus:
   ```text
   void layaniTransaksi(int noTrx, string kode[], string nama[], string kat[], int harga[], int stok[], string satuan[], int n);
   ```
   Jika urutan argumen tertukar saat pemanggilan fungsi, kompiler sering kali tidak mendeteksinya sebagai kesalahan jika tipe datanya serupa, sehingga menimbulkan *bug* logika yang sulit dilacak.

> [!IMPORTANT]
> **Inti Pergeseran Paradigma**: Dunia nyata **TIDAK TERDIRI DARI ARRAY-ARRAY YANG TERPISAH**.  
> Di dunia nyata, Anda tidak melihat "kumpulan harga" yang melayang terpisah dari "kumpulan nama barang". Yang Anda lihat di rak toko adalah sebuah kesatuan fisik bernama **BARANG**. Benda tersebut memiliki karakteristik (identitas) dan memiliki perilaku (bisa berkurang saat dibeli).  
> **Pemrograman Berorientasi Objek (PBO)** diciptakan agar struktur kode program kita memetakan realitas dunia nyata secara alamiah, kokoh, dan mudah dipelihara.

---

## 2. Fondasi Analisis & Perancangan Berorientasi Objek (OOA&D)

Sebelum seorang insinyur perangkat lunak mengetik sebaris kode pun atau menggambar diagram arsitektur, ada tahapan penting yang wajib dilakukan: **Object-Oriented Analysis & Design (OOA&D)**.

Bagaimana cara kita mengubah studi kasus naratif (cerita dunia nyata) menjadi struktur Class, Atribut, dan Method?

```
+-----------------------------------------------------------------------------------+
|               PROSES ANALISIS & PERANCANGAN BERORIENTASI OBJEK                    |
+-----------------------------------------------------------------------------------+
|  1. Narasi Kasus Nyata   --> Analisis Tekstual (Teknik Abbott: Noun vs Verb)      |
|  2. Hasil Analisis       --> Pemetaan Kandidat Class, Atribut, dan Method         |
|  3. Desain Arsitektur    --> UML Class Diagram (Struktur Statis & Tipe Data)       |
|  4. Pemodelan Perilaku   --> UML Activity Diagram (Alur Dinamis Sistem)           |
|  5. Implementasi Kode    --> Deklarasi Class, Atribut Privat, Method, Instansiasi |
+-----------------------------------------------------------------------------------+
```

### A. Teknik Ekstraksi Linguistik (Abbott's Textual Analysis Technique)

Teknik yang diperkenalkan oleh Russell J. Abbott (1983) dan dipopulerkan oleh Grady Booch menyatakan bahwa bagian-bagian program berorientasi objek dapat diekstraksi langsung dari deskripsi bahasa alami dengan aturan berikut:

1. **Kata Benda (*Proper Noun* / *Common Noun*) $\rightarrow$ Kandidat Class dan Atribut**:
   - Jika kata benda tersebut merepresentasikan entitas yang memiliki identitas mandiri dan perilaku, jadikan **Class** (contoh: *Barang*, *Kasir*, *Transaksi*, *Pelanggan*).
   - Jika kata benda tersebut hanyalah karakteristik atau sifat yang menempel pada suatu entitas, jadikan **Atribut** (contoh: *kode*, *nama produk*, *harga satuan*, *stok barang*).

2. **Kata Kerja (*Verb Phrase*) $\rightarrow$ Kandidat Method / Perilaku (*Operations*)**:
   - Kata kerja yang menunjukkan aksi yang dilakukan oleh atau terhadap suatu entitas menjadi **Method** (contoh: *mengurangi stok*, *mengecek kecukupan stok*, *menampilkan data baris*, *menghitung subtotal*).

3. **Kata Sifat (*Adjective*) $\rightarrow$ Nilai dari Suatu Atribut (*State*)**:
   - Contoh: barang *tersedia* atau *habis* merepresentasikan kondisi logika atribut `stok > 0` atau `stok == 0`.

### Contoh Penerapan Nyata pada Kasus "Warung Makmur Jaya":

Perhatikan kalimat deskripsi sistem berikut:
> *"Toko Warung Makmur Jaya menjual berbagai **barang**. Setiap **barang** memiliki **kode**, **nama**, **kategori**, **harga**, dan **stok**. Kasir dapat **mengecek apakah stok barang mencukupi** dan **mengurangi stok barang** saat terjadi pembelian."*

Dari deskripsi di atas, kita melakukan ekstraksi:
* **Entitas Utama (Class)**: `Barang`
* **Karakteristik Data (Atribut)**: `kode` (String), `nama` (String), `kategori` (String), `harga` (int), `stok` (int).
* **Aksi/Tindakan (Method)**: `isStokCukup(kuantitas)` (boolean), `kurangiStok(kuantitas)` (void).

---

### B. Empat Pilar Utama Pemrograman Berorientasi Objek

Setiap sistem PBO modern bertumpu pada empat pilar fundamental:

```
                      +---------------------------------------+
                      |       4 PILAR UTAMA PARADIGMA PBO     |
                      +---------------------------------------+
                      |                                       |
       +--------------+--------------+---------+--------------+--------------+
       |                             |         |                             |
       v                             v         v                             v
+--------------+              +--------------+ +--------------+       +--------------+
| 1. ABSTRAKSI |              |2. ENKAPSULASI| | 3. PEWARISAN |       | 4. POLIMORFIS|
| (Abstraction)|              |(Encapsulation)||(Inheritance) |       | (Polymorphism|
+--------------+              +--------------+ +--------------+       +--------------+
| Menyaring hal|              | Membungkus   | | Menurunkan   |       | Banyak bentuk|
| penting &    |              | data internal| | sifat & aksi |       | pemanggilan  |
| membuang     |              | & membatasi  | | dari class   |       | satu method  |
| detail rumit.|              | akses luar.  | | induk.       |       | respons beda.|
+--------------+              +--------------+ +--------------+       +--------------+
```

1. **Abstraksi (*Abstraction*)**:
   - **Konsep**: Menyaring dan memodelkan hanya karakteristik serta perilaku yang relevan dengan tujuan sistem, sembari mengabaikan detail fisik yang tidak dibutuhkan.
   - **Contoh Kasus**: Untuk sistem kasir, kita hanya membutuhkan data `harga`, `stok`, dan `kode`. Kita tidak perlu menyimpan data warna kemasan produk, pabrik pembuat kardus, atau tanggal perpanjangan izin edar distributor karena tidak relevan dengan transaksi kasir.

2. **Enkapsulasi (*Encapsulation & Information Hiding*)**:
   - **Konsep**: Menyatukan data (atribut) dan operasi (method) yang memanipulasinya ke dalam satu wadah terlindung (Class), serta menyembunyikan detail implementasi internal dari akses langsung pihak luar.
   - **Penerapan**: Atribut diberi visibilitas `private`, sedangkan akses pembacaan dilayani oleh method `getter`, dan pengubahan dilayani oleh method `setter` yang dilengkapi validasi.

3. **Pewarisan (*Inheritance*)**:
   - **Konsep**: Mekanisme di mana suatu class baru (*subclass / derived class*) dapat mewarisi seluruh atribut dan method dari class yang sudah ada (*superclass / base class*), sehingga mencegah duplikasi kode (*DRY - Don't Repeat Yourself*).
   - *(Dikenalkan secara mendalam pada Seri 3b / 3c, misalnya Class `BarangKonsumsi` dan Class `BarangElektronik` yang mewarisi Class `Barang`)*.

4. **Polimorfisme (*Polymorphism*)**:
   - **Konsep**: Kemampuan suatu antarmuka atau method untuk mengeksekusi perilaku yang berbeda-beda tergantung pada objek konkret yang sedang merespons pemanggilan tersebut (*banyak bentuk*).
   - *(Dikenalkan pada tingkat lanjut saat mengimplementasikan antarmuka transaksi dan diskon dinamis)*.

---

## 3. Standar Visualisasi UML Class Diagram

Dalam rekayasa perangkat lunak internasional, cetak biru rancangan suatu class disajikan menggunakan diagram standar bernama **UML (*Unified Modeling Language*) Class Diagram**.

Berikut adalah UML Class Diagram resmi untuk Class `Barang` pada Versi 3a10:

```
+-----------------------------------------------------------------------------------+
|                                   Barang                                          | <-- 1. Nama Class
+-----------------------------------------------------------------------------------+
| - kode : String                                                                   |
| - nama : String                                                                   | <-- 2. Daftar Atribut
| - kategori : String                                                               |    (Attributes / State)
| - harga : int                                                                     |
| - stok : int                                                                      |
+-----------------------------------------------------------------------------------+
| + Barang(kode: String, nama: String, kategori: String, harga: int, stok: int)     |
| + getKode() : String                                                              |
| + getNama() : String                                                              |
| + getKategori() : String                                                          | <-- 3. Daftar Method
| + getHarga() : int                                                                |    (Operations / Behavior)
| + getStok() : int                                                                 |
| + setStok(stokBaru: int) : void                                                   |
| + isStokCukup(kuantitas: int) : boolean                                           |
| + kurangiStok(kuantitas: int) : void                                              |
| + tampilkanBaris(noUrut: int) : void                                              |
+-----------------------------------------------------------------------------------+
```

### A. Anatomi Tiga Kompartemen Class Diagram

Sebuah kotak UML Class Diagram selalu terbagi secara vertikal menjadi **tiga kompartemen (ruang kotak)** yang memiliki fungsi spesifik:

1. **Kompartemen Atas: Nama Class (*Class Name*)**:
   - Berisi nama entitas cetak biru perangkat lunak, yaitu `Barang`.
   - **Standar Penamaan**: Wajib menggunakan gaya **PascalCase** (diawali huruf kapital pada setiap kata, tanpa spasi, contoh: `Barang`, `TransaksiKasir`, `ItemBelanja`).
   - Merupakan identitas tipe data baru yang dideklarasikan oleh programmer.

2. **Kompartemen Tengah: Daftar Atribut (*Attributes / Fields / State*)**:
   - Berisi daftar variabel internal yang merepresentasikan data, status, atau karakteristik yang disimpan oleh setiap objek.
   - **Format Standar Penulisan**:
     ```text
     [visibilitas] [namaAtribut] : [TipeData]
     ```
     Contoh: `- kode : String`, `- harga : int`, `- stok : int`.
   - **Standar Penamaan**: Menggunakan gaya **camelCase** pada mayoritas bahasa (Java, C++, C#, JS, TS, Kotlin, Dart) seperti `stokBaru`, atau **snake_case** pada Python seperti `stok_baru`.

3. **Kompartemen Bawah: Daftar Method (*Operations / Methods / Behavior*)**:
   - Berisi fungsi konstruktor, operasi, dan perilaku bisnis yang dapat dieksekusi oleh objek.
   - **Format Standar Penulisan**:
     ```text
     [visibilitas] [namaMethod]([namaParameter] : [TipeParameter]) : [TipeKembalian]
     ```
     Contoh: `+ isStokCukup(kuantitas : int) : boolean`, `+ kurangiStok(kuantitas : int) : void`.
   - **Dua Ragam Method Berdasarkan Nilai Kembalian**:
     * **Fungsi (*Function Method*)**: Method yang mengembalikan suatu nilai data setelah selesai bekerja (memiliki *return value* selain `void`). Contoh: `getHarga() : int`, `isStokCukup(...) : boolean`.
     * **Prosedur (*Procedure Method*)**: Method yang hanya melakukan tindakan tanpa mengembalikan nilai data apapun (bertipe `void`). Contoh: `setStok(...) : void`, `kurangiStok(...) : void`, `tampilkanBaris(...) : void`.
   - **Konstruktor (*Constructor*)**: Method istimewa yang memiliki nama yang sama persis dengan nama Class, tidak memiliki tipe kembalian (bahkan tidak menuliskan `void`), dan berfungsi menginisialisasi objek saat dilahirkan di memori via perintah `new`.

---

### B. Makna Simbol Visibilitas (*Access Modifiers*) UML

Tanda simbol di depan nama atribut atau method mengatur batasan aksesibilitas kode:

| Simbol UML | Padanan Kata Kunci | Tingkat Hak Akses | Keterangan & Tujuan Penggunaan |
| :---: | :--- | :--- | :--- |
| **`-`** | `private` | **Hanya di dalam Class sendiri** | Digunakan pada **seluruh atribut data** (`-kode`, `-nama`, `-harga`, `-stok`). Kode di luar class dilarang menyentuh atribut ini secara langsung demi mencegah korupsi data (**Enkapsulasi**). |
| **`+`** | `public` | **Dapat diakses dari mana saja** | Digunakan pada **konstruktor, getter, setter, dan method perilaku**. Merupakan pintu antarmuka resmi bagi kode luar (seperti fungsi `main`) untuk berinteraksi dengan objek. |
| **`#`** | `protected` | **Class sendiri & class keturunannya** | Digunakan saat menerapkan konsep Pewarisan (*Inheritance*). Hanya class induk dan class anak/turunannya yang diizinkan mengakses. *(Digunakan pada Seri 3b ke atas)*. |
| **`~`** | `package / default` | **Dalam package / berkas yang sama** | Hak akses tingkat paket/folder. Berlaku otomatis jika programmer tidak menuliskan kata kunci visibilitas sama sekali. |

---

### C. Miskonsepsi Pemula: Apakah Atribut Selalu Private (-) dan Method Selalu Public (+)?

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

---

## 4. Jembatan Komparasi: Dari Modular Menuju Berorientasi Objek

Untuk memahami bagaimana kode program Anda bertransformasi, mari bandingkan implementasi kasus kasir pada **Pendekatan Prosedural (Seri 1a–1d, Seri 2a, Seri 2b)** dengan **Pendekatan Berorientasi Objek (Seri 3a10–3a30, Seri 3b, Seri 4a)**:

### A. Perbandingan Deklarasi Data Katalog di Memori

```java
// ============================================================================
// CARA LAMA: PENDEKATAN PROSEDURAL MODULAR (SERI 1a–1d, SERI 2a, SERI 2b)
// Data tercerai-berai dalam array-array terpisah di fungsi main()
// ============================================================================
String[] kode = new String[4];
String[] nama = new String[4];
String[] kategori = new String[4];
int[] harga = new int[4];
int[] stok = new int[4];

// Pengisian data manual satu per satu:
kode[0] = "BRG07"; nama[0] = "Teh Celup"; kategori[0] = "Minuman"; harga[0] = 7500; stok[0] = 50;
kode[1] = "BRG02"; nama[1] = "Minyak Goreng"; kategori[1] = "Sembako"; harga[1] = 34000; stok[1] = 30;
```

```java
// ============================================================================
// CARA BARU: PENDEKATAN BERORIENTASI OBJEK MURNI (SERI 3a10–3a30, SERI 3b, SERI 4a)
// Data dibungkus ke dalam Class Barang, dikelola dalam satu wadah List Objek
// ============================================================================
ArrayList<Barang> etalase = new ArrayList<>();

// Pengisian data langsung melahirkan objek utuh lewat konstruktor:
etalase.add(new Barang("BRG07", "Teh Celup", "Minuman", 7500, 50));
etalase.add(new Barang("BRG02", "Minyak Goreng", "Sembako", 34000, 30));
```

> **Keunggulan PBO**: Tidak ada lagi risiko data tertukar! Objek `Barang` mengikat atribut kode, nama, kategori, harga, dan stok menjadi satu unit terpadu yang tidak dapat dipisahkan.

---

### B. Perbandingan Logika Pemotongan Stok Barang

```java
// ============================================================================
// CARA LAMA: PENDEKATAN PROSEDURAL MODULAR (SERI 1a–1d, SERI 2a, SERI 2b)
// Prosedur luar harus menerima array stok[], indeks barang, dan jumlah beli
// ============================================================================
public static void kurangiStok(int[] stok, int indeks, int kuantitas) {
    if (kuantitas > 0 && kuantitas <= stok[indeks]) {
        stok[indeks] -= kuantitas;
    }
}

// Pemanggilan dari fungsi kasir:
kurangiStok(stok, pilihan - 1, qty);
```

```java
// ============================================================================
// CARA BARU: PENDEKATAN BERORIENTASI OBJEK MURNI (SERI 3a10–3a30, SERI 3b, SERI 4a)
// Objek Barang memiliki perilaku (method) mandiri untuk memotong stoknya sendiri
// ============================================================================
public class Barang {
    private int stok; // Terlindungi di dalam objek

    public void kurangiStok(int kuantitas) {
        if (this.isStokCukup(kuantitas)) {
            this.stok -= kuantitas; // Objek memotong stok internal miliknya sendiri
        }
    }
}

// Pemanggilan dari fungsi kasir:
Barang target = etalase.get(pilihan - 1);
target.kurangiStok(qty); // Sangat elegan, ekspresif, dan berorientasi objek!
```

---

### C. Tabel Perbandingan Menyeluruh Antar-Paradigma

| Aspek Penilaian | Pendekatan Prosedural (Seri 1a–1d, Seri 2a, Seri 2b) | Pendekatan Berorientasi Objek (Seri 3a10–3a30, Seri 3b, Seri 4a) | Manfaat Teknis Rekayasa |
| :--- | :--- | :--- | :--- |
| **Pusat Perhatian Desain** | Berfokus pada **Urutan Algoritma** (*"Langkah komputasi apa berikutnya?"*). | Berfokus pada **Tanggung Jawab Entitas** (*"Objek mana yang memiliki data dan wewenang ini?"*). | Struktur kode merefleksikan model mental manusia dan dunia nyata. |
| **Struktur Penyimpanan Data** | Array-array primitif terpisah (*parallel arrays*) di fungsi pemanggil. | Terpadu di dalam **Class** sebagai variabel atribut milik objek. | Menghilangkan total risiko desinkronisasi data antar-array. |
| **Proteksi Keamanan Data** | Terbuka bebas (*public*), siapa pun dapat mengubah nilai variabel tanpa filter. | Terkunci privat (**Enkapsulasi**), modifikasi dijaga method *Setter*. | Menjamin integritas data (*data integrity*) dan mencegah nilai ilegal (misal: stok negatif). |
| **Penerusan Argumen Fungsi** | Mengirimkan 5 hingga 8 array sekaligus ke dalam fungsi. | Cukup mengirimkan **1 Objek `Barang`** atau **List Objek**. | Parameter fungsi menjadi ringkas, bersih, dan bebas kesalahan urutan tipe data. |
| **Keterbacaan Kode (*Expressiveness*)** | `stok[idx] -= qty;` (Sintaks matematis berorientasi mesin). | `target.kurangiStok(qty);` (Ekspresif menyerupai bahasa manusia). | Sangat mudah dibaca, dipahami, dan dipelihara (*high maintainability*). |
| **Modularitas & Skalabilitas** | Menambah 1 atribut baru mengharuskan perubahan signature seluruh fungsi. | Cukup menambah atribut dan getter/setter di dalam Class terkait. | *Open-Closed Principle*: mempermudah ekspansi fitur sistem di masa depan. |

---

## 5. Anatomi Lengkap Class `Barang`: Membedah Kode PBO dari Dalam

Mari kita bedah anatomi struktur Class `Barang` secara mendalam agar Anda memahami peran setiap bagian kodenya:

```java
public class Barang {
    // ========================================================================
    // 1. ATRIBUT DATA PRIVAT (STATE / DATA HIDING)
    // ========================================================================
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

    // ========================================================================
    // 2. KONSTRUKTOR BERPARAMETER (GUARANTEED INITIALIZATION)
    // ========================================================================
    public Barang(String kode, String nama, String kategori, int harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = Math.max(0, stok); // Guarding: stok awal tidak boleh negatif
    }

    // ========================================================================
    // 3. ACCESSOR METHODS (GETTERS - PROTOKOL BACA AMAN)
    // ========================================================================
    public String getKode() { return this.kode; }
    public String getNama() { return this.nama; }
    public String getKategori() { return this.kategori; }
    public int getHarga() { return this.harga; }
    public int getStok() { return this.stok; }

    // ========================================================================
    // 4. MUTATOR METHOD (SETTER TERPROTEKSI - GUARDED STATE MUTATION)
    // ========================================================================
    public void setStok(int stokBaru) {
        if (stokBaru >= 0) {
            this.stok = stokBaru;
        } else {
            System.out.println("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!");
        }
    }

    // ========================================================================
    // 5. INSTANCE BEHAVIOR METHODS (PERILAKU LOGIKA BISNIS MANDIRI)
    // ========================================================================
    public boolean isStokCukup(int kuantitas) {
        return kuantitas > 0 && kuantitas <= this.stok;
    }

    public void kurangiStok(int kuantitas) {
        if (this.isStokCukup(kuantitas)) {
            this.stok -= kuantitas;
        }
    }

    public void tampilkanBaris(int noUrut) {
        System.out.printf("| %2d | %-6s | %-32s | %-18s | Rp %,7d | %4d |\n",
            noUrut, this.kode, this.nama, this.kategori, this.harga, this.stok);
    }
}
```

### Penjelasan Bagian-Bagian Kunci:

1. **Atribut Privat (`private` fields)**:
   - Kata kunci `private` memastikan atribut **hanya dapat diakses secara langsung oleh kode di dalam Class `Barang` itu sendiri**.
   - Fungsi dari luar (termasuk fungsi `main`) dilarang mengetik `b.stok = -10;`. Jika dicoba, kompiler akan menolak dan memunculkan kesalahan sintaks (*compilation error*).

2. **Konstruktor Berparameter (*Parameterized Constructor*)**:
   - Konstruktor adalah subprogram istimewa yang **dijalankan secara otomatis tepat pada saat objek baru dilahirkan di memori melalui perintah `new`**.
   - Ciri khas konstruktor: **Namanya sama persis dengan nama Class** dan **tidak memiliki tipe kembalian (*return type*) apapun**, bahkan tidak menggunakan `void`.
   - Menjamin bahwa setiap objek `Barang` yang diciptakan langsung memiliki keadaan awal (*initial state*) yang valid dan lengkap.

3. **Kata Kunci Penunjuk Diri (`this` / `self`)**:
   - Perhatikan baris: `this.kode = kode;`
   - Parameter formal fungsi bernama `kode`, dan atribut milik objek juga bernama `kode`.
   - Kata kunci `this` mempertegas: *"Isi variabel `kode` milik objek ini (`this.kode`) dengan nilai argumen `kode` yang diterima dari luar!"*. Tanpa kata kunci `this`, terjadi fenomena *variable shadowing* di mana komputer menetapkan nilai variabel lokal ke dirinya sendiri.

4. **Metode Pembaca dan Pengubah (*Getters & Setters*)**:
   - **Getter (*Accessor*)**: Berfungsi sebagai protokol resmi untuk membaca atribut privat. Karena atribut bertanda `private`, fungsi luar yang ingin mengetahui harga produk harus meminta izin melalui method `getHarga()`.
   - **Setter (*Mutator*)**: Berfungsi sebagai pintu gerbang resmi untuk memperbarui atribut privat. Di dalam setter, kita menyematkan logika validasi (*guarding logic*) untuk memastikan nilai baru tidak melanggar batasan bisnis (misalnya: menolak nilai stok negatif).

5. **Metode Perilaku Mandiri (*Instance Behavior Methods*)**:
   - Method seperti `isStokCukup()` dan `kurangiStok()` membuktikan bahwa objek bukan sekadar struktur data pasif. Objek memiliki kecerdasan dan perilaku aktif untuk mengaudit kondisinya sendiri dan memutasi keadaannya secara mandiri.

---

## 6. Deep-Dive Arsitektur Memori Komputer: Stack vs Heap

Salah satu lompatan pemahaman terbesar bagi mahasiswa saat mempelajari PBO adalah memahami: **"Di mana objek sebenarnya berada di dalam memori komputer (RAM)?"**

Saat sebuah program dieksekusi oleh sistem operasi (atau *runtime engine* seperti JVM/.NET CLR), RAM dibagi menjadi beberapa segmen utama, di antaranya dua segmen terpenting: **Memori Stack** dan **Memori Heap**.

```
+---------------------------------------------------------------------------------------------------+
|                            ARSITEKTUR MEMORI PROGRAM SAAT EKSEKUSI                                |
+---------------------------------------------------------------------------------------------------+
|                                                                                                   |
|  MEMORI STACK (LIFO: Last-In First-Out)                 MEMORI HEAP (Dynamic Storage)             |
|  - Sangat cepat, ukuran terstruktur per frame.         - Sangat luas, alokasi memori dinamis.     |
|  - Menyimpan variabel lokal primitif (nilai nyata).    - Tempat tinggal objek fisik hasil `new`.  |
|  - Menyimpan variabel referensi (alamat memori).       - Dikelola oleh Garbage Collector / Heap.  |
|                                                                                                   |
|  [Frame Fungsi main()]                                                                            |
|  +-----------------------------+                        +---------------------------------------+ |
|  | Variabel: pilihan = 1       |                        | Objek Fisik Barang @0x88FFAA          | |
|  | Variabel: qty = 2           |                        | - kode     : "BRG07"                  | |
|  |                             |                        | - nama     : "Teh Celup Melati"       | |
|  | Variabel Referensi: target  |                        | - kategori : "Minuman"                | |
|  | Nilai: Alamat @0x88FFAA ----+----------------------->| - harga    : 7500                     | |
|  +-----------------------------+                        | - stok     : 50                       | |
|  | Variabel Referensi: etalase |                        +---------------------------------------+ |
|  | (Objek ArrayList @0x1100AA) |                                           ^                      |
|  | - Slot [0]: Alamat @0x88FFAA+-------------------------------------------+                      |
|  | - Slot [1]: Alamat @0x88FFCC+------------+                                                     |
|  +-----------------------------+            |           +---------------------------------------+ |
|                                             |           | Objek Fisik Barang @0x88FFCC          | |
|                                             +---------->| - kode     : "BRG02"                  | |
|                                                         | - nama     : "Minyak Goreng 2L"       | |
|                                                         | - kategori : "Sembako"                | |
|                                                         | - harga    : 34000                    | |
|                                                         | - stok     : 30                       | |
|                                                         +---------------------------------------+ |
+---------------------------------------------------------------------------------------------------+
```

### A. Karakteristik Memori Stack vs Heap

| Fitur Karakteristik | Memori Stack | Memori Heap |
| :--- | :--- | :--- |
| **Peruntukan Utama** | Menyimpan pemanggilan fungsi (*stack frame*), variabel lokal primitif (`int`, `double`, `boolean`), dan pointer/referensi objek. | Menyimpan seluruh **objek fisik nyata** hasil instansiasi (`new Barang(...)`) dan array. |
| **Kecepatan Akses** | Sangat cepat (pengalamatan memori langsung via CPU Stack Pointer). | Sedikit lebih lambat (memerlukan *pointer dereferencing* untuk membaca isi objek). |
| **Manajemen Memori** | Otomatis dialokasikan saat fungsi dipanggil, dan otomatis dihapus saat fungsi selesai dieksekusi (*scope-based*). | Dinamis; objek tetap hidup selama masih ada referensi yang menunjuk padanya. Objek mati dibersihkan oleh *Garbage Collector*. |
| **Ukuran Ruang** | Terbatas (bisa mengalami *StackOverflowError* jika terjadi rekursi tak terbatas). | Jauh lebih besar (dibatasi oleh kapasitas RAM fisik komputer, memicu *OutOfMemoryError* jika penuh). |

---

### B. Siklus Hidup Objek (*The Object Lifecycle*)

Bagaimana sebuah objek lahir, hidup, dan mati di dalam memori komputer?

1. **Deklarasi Variabel Referensi**:
   ```java
   Barang item;
   ```
   Pada tahap ini, baru tercipta sebuah kotak variabel di **Stack** bernama `item`. Kotak ini masih kosong (*null* atau berisi alamat sembarang), belum ada objek fisik apapun yang dibuat di Heap.

2. **Instansiasi Objek Fisik (`new`)**:
   ```java
   item = new Barang("BRG07", "Teh Celup Melati", "Minuman", 7500, 50);
   ```
   Tiga peristiwa krusial terjadi secara berurutan:
   - Komputer mengalokasikan blok memori baru di **Heap** berukuran cukup untuk menampung seluruh atribut `Barang`.
   - Konstruktor dieksekusi untuk mengisi atribut objek tersebut dengan data awal.
   - Alamat memori objek di Heap (misalnya `@0x88FFAA`) dikembalikan dan disimpan ke dalam variabel referensi `item` di Stack.

3. **Manipulasi Melalui Semantik Referensi (*Reference Semantics*)**:
   Perhatikan potongan kode krusial berikut:
   ```java
   Barang target = etalase.get(0);
   target.kurangiStok(2);
   ```
   Variabel `target` **bukanlah duplikasi atau salinan (*copy*)** dari barang di etalase. Variabel `target` hanyalah "remote control" kedua yang memegang alamat memori yang sama persis (`@0x88FFAA`).  
   Sehingga, ketika Anda memanggil `target.kurangiStok(2)`, stok barang yang berada di dalam koleksi `etalase` **secara otomatis ikut berkurang menjadi 48**!

4. **Pembersihan Memori (*Garbage Collection / Destruction*)**:
   Ketika tidak ada lagi variabel referensi di Stack yang menunjuk ke alamat objek di Heap (misalnya saat variabel lokal keluar dari *scope* atau di-set menjadi `null`), objek tersebut menjadi *unreachable* (terisolasi).  
   Sistem runtime modern (seperti JVM pada Java/Kotlin, V8 pada JavaScript/TypeScript, .NET CLR pada C#, Zend Engine pada PHP, dan Dart VM) menjalankan prosesor latar belakang bernama **Garbage Collector (GC)** untuk secara otomatis membebaskan memori Heap tersebut. Pada C++, pembersihan memori dinamis dikelola secara presisi melalui destruktor dan *smart pointer* (`std::unique_ptr` / `std::shared_ptr`).

---

## 7. Pengelolaan Koleksi Kumpulan Objek (*Array / List of Objects*)

Setelah Class `Barang` tercipta, bagaimana cara sistem kasir mengelola katalog toko yang terdiri dari banyak produk?

Pada paradigma berorientasi objek, kita tidak lagi mengelola 5 array terpisah, melainkan mengelola **Satu Wadah Koleksi Objek**:

```java
// Mendeklarasikan daftar penampung sekumpulan objek Barang
ArrayList<Barang> etalase = new ArrayList<>();

// Mengisi etalase toko dengan objek-objek nyata:
etalase.add(new Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50));
etalase.add(new Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30));
etalase.add(new Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70));
etalase.add(new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100));
```

### Delegasi Tanggung Jawab Melalui Penelusuran (*Object Traversal*):

Untuk mencetak seluruh etalase ke layar terminal, kita cukup menelusuri koleksi dan **mendelegasikan tugas mencetak kepada setiap objek**:

```java
for (int i = 0; i < etalase.size(); i++) {
    // Objek Barang bertanggung jawab mencetak dirinya sendiri secara rapi:
    etalase.get(i).tampilkanBaris(i + 1);
}
```
Kode ini sangat bersih, modular, dan tidak mengekspos detail format atribut keluar dari class pemiliknya.

---

## 8. Kamus Lengkap Istilah Fundamental PBO (Glosarium Bebas Bingung)

Gunakan tabel istilah berikut sebagai referensi baku Anda dalam memahami literatur dan istilah teknis industri berorientasi objek:

| No | Istilah Teknis IT | Padanan Kata | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- | :--- |
| 1 | **Class** | Cetak Biru / *Blueprint* | Tipe data bentukan yang mendefinisikan himpunan atribut data dan method perilaku yang akan dimiliki oleh objek hasil cetakannya. |
| 2 | **Object / Instance** | Objek Nyata / Wujud Fisik | Entitas konkret yang nyata dialokasikan di memori Heap komputer berdasarkan cetak biru Class tertentu. |
| 3 | **Instantiation** | Instansiasi / Pencetakan | Proses melahirkan objek baru ke dalam memori runtime menggunakan operator `new`. |
| 4 | **Attribute / Field** | Ciri / Properti / *State* | Variabel data yang menempel di dalam objek untuk menyimpan karakteristik internal objek tersebut. |
| 5 | **Method** | Perilaku / Operasi (*Behavior*) | Blok instruksi atau subprogram yang melekat pada suatu Class untuk mengeksekusi komputasi atau tindakan objek. |
| 6 | **Constructor** | Pembangun Awal | Method khusus yang otomatis dieksekusi saat objek diciptakan untuk mengisi nilai awal atribut objek secara konsisten. |
| 7 | **Encapsulation** | Enkapsulasi / Pembungkusan | Prinsip menyatukan data dan metode ke dalam satu kesatuan Class serta mengunci akses langsung dari luar demi integritas data. |
| 8 | **Information Hiding** | Penyembunyian Informasi | Praktik menetapkan visibilitas atribut menjadi `private` sehingga rincian penyimpanan data tidak dapat dimanipulasi seenaknya. |
| 9 | **Access Modifier** | Penentu Hak Akses | Kata kunci (`private`, `public`, `protected`) yang menentukan batas jangkauan akses suatu atribut atau method. |
| 10 | **Accessor (Getter)** | Metode Pembaca Data | Method publik yang berfungsi membaca dan mengembalikan nilai suatu atribut privat secara aman. |
| 11 | **Mutator (Setter)** | Metode Pengubah Data | Method publik yang berfungsi memperbarui nilai atribut privat dengan menyertakan aturan validasi (*guarding logic*). |
| 12 | **Keyword `this` / `self`** | Penunjuk Objek Aktif | Kata kunci yang mereferensikan objek instansi saat ini yang sedang menjalankan blok kode tersebut di memori. |
| 13 | **Reference / Pointer** | Penunjuk Alamat Memori | Variabel pada memori Stack yang menyimpan alamat lokasi objek fisik yang berada di memori Heap. |
| 14 | **Stack Memory** | Memori Tumpukan | Area memori berkecepatan tinggi yang menyimpan variabel lokal, parameter fungsi, dan alamat referensi pointer. |
| 15 | **Heap Memory** | Memori Dinamis | Area memori dinamis yang digunakan untuk menampung seluruh objek fisik dan array selama program berjalan. |
| 16 | **Garbage Collection** | Pembersih Memori Otomatis | Proses latar belakang pada runtime sistem yang secara otomatis mendaur ulang memori Heap milik objek yang sudah tidak lagi digunakan. |
| 17 | **Array / List of Objects** | Koleksi Objek | Struktur data penampung dinamis yang elemen-elemennya berupa kumpulan objek instansi dari suatu Class. |
| 18 | **OOA&D** | Analisis & Desain Berorientasi Objek | Metodologi rekayasa untuk menganalisis masalah dunia nyata dan merancang arsitektur sistem berbasis objek sebelum implementasi kode. |

---

> [!TIP]
> **Pesan Akademik untuk Mahasiswa**:  
> Pergeseran paradigma dari Prosedural menuju Berorientasi Objek adalah langkah penting dalam kedewasaan Anda sebagai insinyur perangkat lunak. Jangan terburu-buru menghafal seluruh sintaks. Kuasai filosofi dasarnya: **PBO adalah seni memodelkan entitas nyata menjadi objek yang mandiri, berkarakter, dan bertanggung jawab di dalam sistem**. Begitu Anda menguasai cara berpikir ini, Anda akan siap membangun perangkat lunak kelas industri yang kokoh dan berskala besar.
