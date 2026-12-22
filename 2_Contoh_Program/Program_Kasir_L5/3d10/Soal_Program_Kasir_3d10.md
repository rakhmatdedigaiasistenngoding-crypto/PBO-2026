# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3d10 (Abstraksi Murni: `abstract class Barang` & `abstract class Pelanggan`)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: PILAR KEEMPAT PBO — ABSTRAKSI MURNI (`abstract class`)!**  
> Pada [Soal_Program_Kasir_3c30.md](../3c30/Soal_Program_Kasir_3c30.md), Anda telah mempraktikkan *polymorphism* dengan `instanceof` dan *safe downcasting*. Namun, masih ada satu celah desain: di kode versi `3c30`, siapa pun masih bisa menulis `new Barang(...)` atau `new Pelanggan(...)` secara langsung — padahal di toko nyata tidak pernah ada "barang generik tanpa jenis" atau "pelanggan tanpa status".  
> Pada **Versi 3d10**, kita menutup celah tersebut dengan **Abstraksi Murni (`abstract class` & `abstract method`)**:  
> 1. Mengubah **`Barang`** dan **`Pelanggan`** menjadi **`abstract class`** sehingga mustahil diinstansiasi langsung menjadi objek (*compile-time protection*).  
> 2. Mendefinisikan **`abstract method`** wajib kontrak (`isLayakJual()`, `hitungHargaJual()`, `getJenisSubclass()`, `getInfoKhusus()`) yang **dipaksa oleh compiler** untuk diimplementasikan oleh setiap subclass (`BarangKonsumsi` & `BarangRumahTangga`).  
> 3. Menyederhanakan pencetakan info subclass di struk belanja menggunakan *abstract method* **`getInfoKhusus()`**, sehingga tidak perlu lagi `instanceof` untuk sekadar mencetak `[Info Konsumsi | ...]` atau `[Info Rumah Tangga | ...]`.
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Empat Pilar PBO & Abstraksi, **Bagian 3 baris 163–258** untuk membaca UML Class Diagram & visibilitas, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3c30.md](../3c30/Soal_Program_Kasir_3c30.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3d10` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3d10_<NPM>.java`) ke branch GitHub **`versi-3d10`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3d10](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3c30](../3c30/README.md).

---

## 1. Latar Belakang Cerita

Saat jumlah anggota tim pengembang Warung Makmur Jaya bertambah, manajer teknis mendapati seorang programmer baru tidak sengaja menulis kode berikut saat menambah etalase:

```java
Barang b = new Barang("BRG99", "Produk Misteri", "Umum", 10000, 5);
```

Akibatnya, barang tersebut masuk ke etalase tanpa memiliki tanggal kedaluwarsa (`BarangKonsumsi`) maupun kondisi kemasan (`BarangRumahTangga`), sehingga laporan audit produk toko menjadi tidak akurat. Hal serupa juga berisiko terjadi jika ada yang menulis `new Pelanggan("PLG-99", "Anonim")` tanpa memilih apakah ia `PelangganReguler` atau `PelangganMember`.

Untuk mencegah kesalahan desain semacam ini **sejak tahap kompilasi (*compile-time*)**, arsitek sistem mewajibkan agar kelas induk **`Barang`** dan **`Pelanggan`** dijadikan **Kelas Abstrak (`abstract class`)**: bertindak sebagai cetak biru konseptual murni yang tidak boleh dibuat objeknya secara langsung, sekaligus **memaksa** setiap kelas anak mengimplementasikan aturan bisnis pentingnya.

---

## 2. Analisis Kebutuhan Sistem

1. **Mengubah `Barang` menjadi `abstract class Barang`**:
   - Tetap mempertahankan seluruh atribut `protected` (`kode`, `nama`, `kategori`, `harga`, `stok`) dan method konkret bersama (`getKode()`, `isStokCukup()`, `kurangiStok()`, `tampilkanBaris()`, `formatRupiah()`).
   - Menetapkan 5 *abstract method* kontrak yang wajib diisi oleh seluruh subclass:
     * `public abstract boolean isLayakJual();`
     * `public abstract int hitungHargaJual();`
     * `public abstract String getLabelStatusJual();`
     * `public abstract String getJenisSubclass();`
     * `public abstract String getInfoKhusus();`
2. **Implementasi Kontrak Abstrak pada Subclass `Barang`**:
   - `BarangKonsumsi`: mengimplementasikan `getInfoKhusus()` $\rightarrow$ `"[Info Konsumsi | Exp: " + this.tanggalKadaluarsa + "]"`.
   - `BarangRumahTangga`: mengimplementasikan `getInfoKhusus()` $\rightarrow$ `"[Info Rumah Tangga | Kemasan: " + this.kondisiKemasan + "]"`.
   - Pada `Transaksi.cetakStruk()` dan `eksporNotaBerkas()`, pemanggilan cukup memakai `b.getInfoKhusus()` (polimorfik murni via kontrak abstrak, lebih ringkas dan bersih!). *Safe downcasting* `instanceof PelangganMember` tetap dipertahankan khusus untuk `redeemPoin()`.
3. **Mengubah `Pelanggan` menjadi `abstract class Pelanggan`**:
   - Menetapkan *abstract method* kontrak:
     * `public abstract String getJenisPelanggan();`
     * `public abstract int hitungPoinBaru(int totalBelanja);`
     * `public abstract int prosesPoinBelanja(int totalBelanja);`
     * `public abstract void tampilkanInfo();`
   - Diimplementasikan konkret oleh `PelangganReguler` dan `PelangganMember`.
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `protected String satuan_<NPM>` pada `abstract class Barang` serta memperluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
   - Menambahkan *abstract method* **`public abstract String getRekomendasiPenanganan_<NPM>();`** pada `abstract class Barang` dan mengimplementasikannya pada `BarangKonsumsi` serta `BarangRumahTangga` (lalu menampilkannya pada `tampilkanDetail()`).
   - Menambahkan *abstract method* **`public abstract int hitungMaksimalRedeem_<NPM>(int totalBelanja);`** pada `abstract class Pelanggan` (`0` pada `PelangganReguler`, `Math.min(this.poin, Math.max(0, totalBelanja))` pada `PelangganMember`).

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a (Core OOP — Selesai)**: `3a10`, `3a20`, `3a30`.
4. **Versi 3b (Pewarisan — Selesai)**: `3b10`, `3b20`.
5. **Versi 3c (Polimorfisme — Selesai)**: `3c10`, `3c20`, `3c30`.
6. 🎯 **Versi 3d (Abstraksi Murni)**:
   - 🎯 **Versi 3d10 (Fokus Modul Ini)**: **`abstract class Barang` & `abstract class Pelanggan` (kontrak method abstrak)**.
   - `3d20`: Interface `StrategiPromo` (`PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling`).
   - `3d30`: Multiple Interfaces (`implements Diskonable, Cetakable`).
7. **Versi 3e (Persistence DAO)** (`3e10`, `3e20`), **Versi 3f (Exception Handling)** (`3f10`, `3f20`), & **Versi 4a (Antarmuka Grafis / GUI berbasis MVC)**.

---

## 4. Fokus Pengembangan Versi 3d10 & Diagram UML

### A. Kenapa Butuh `abstract class`? (Analogi Sehari-hari) & Bedanya dengan `3c30`

Sebelum langsung masuk ke kode, bayangkan konsep **Abstraksi Murni** lewat analogi yang akrab di kehidupan kuliah:

- **`abstract class` = Formulir KTP / KTM Kosong:** Kamu tidak bisa membawa lembar formulir kosong ke loket kampus lalu mengaku itu kartu identitasmu. Formulir kosong hanya ada sebagai **template dasar** yang harus diisi dulu menjadi bentuk konkret (misalnya `BarangKonsumsi` atau `BarangRumahTangga`).
- **`abstract method` = Kolom Wajib Bertanda Bintang Merah (`*`):** Saat mengisi formulir online, tombol *Submit* akan ditolak kalau kolom wajib belum diisi. Begitu pula di Java: jika `Barang` punya *abstract method* `getInfoKhusus()`, maka setiap subclass **wajib** mengisinya—kalau lupa, compiler langsung memberi tanda error sebelum program sempat dijalankan (*compile-time*).
- **Rujukan Teori Lengkap:** Baca ulang konsep Pilar Abstraksi di [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)** dan cara membaca simbol `+`/`-`/`#` UML di **Bagian 3 (baris 163–258)**.

**Bedanya dengan Versi Sebelumnya (`3c30` → `3d10`):**

| Aspek | Versi `3c30` (Polimorfisme `instanceof`) | Versi `3d10` (Abstraksi Murni) |
| :--- | :--- | :--- |
| **Instansiasi kelas induk** | Masih bisa iseng menulis `new Barang(...)` atau `new Pelanggan(...)`. | **Ditolak compiler!** Hanya subclass konkret (`BarangKonsumsi`, `BarangRumahTangga`, `PelangganReguler`, `PelangganMember`) yang boleh di-`new`. |
| **Cetak info khusus di struk** | Harus cek satu-satu pakai `if (b instanceof BarangKonsumsi)` lalu *casting*. | Cukup panggil `b.getInfoKhusus()` secara polimorfik — kode struk jauh lebih pendek dan rapi. |
| **Pengecekan `redeemPoin()`** | Memakai `instanceof PelangganMember`. | Tetap memakai `instanceof PelangganMember` karena fitur tukar poin memang hanya dimiliki Member. |

### B. Diagram Alir Pemenuhan Kontrak Abstrak (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI Kompilasi & Instansiasi"]) --> Prep{{"Deklarasi abstract class Barang & Pelanggan"}}
    Prep --> CekNew{"Coba new Barang() / new Pelanggan()?"}
    CekNew -- Ya --> ErrComp["Kompilasi Gagal: Abstract class cannot be instantiated"]
    CekNew -- Tidak --> CekImpl{"Subclass sudah override semua abstract method?"}
    CekImpl -- Tidak --> ErrImpl["Kompilasi Gagal: Subclass wajib implementasi kontrak"]
    CekImpl -- Ya --> BuatObjek["Instansiasi BarangKonsumsi / BarangRumahTangga / Member / Reguler"]
    BuatObjek --> PanggilKontrak[/"Kasir & Transaksi panggil getInfoKhusus(), isLayakJual(), hitungHargaJual()"/]
    PanggilKontrak --> Selesai(["SELESAI: Eksekusi Polimorfik Aman"])
    ErrComp --> Selesai
    ErrImpl --> Selesai
```

### C. Diagram Kelas (*Class Diagram* Versi 3d10)

```mermaid
classDiagram
    class Barang {
        <<abstract>>
        # kode : String
        # nama : String
        # kategori : String
        # harga : int
        # stok : int
        # satuan_NPM : String
        + isLayakJual()* boolean
        + hitungHargaJual()* int
        + getLabelStatusJual()* String
        + getJenisSubclass()* String
        + getInfoKhusus()* String
        + getRekomendasiPenanganan_NPM()* String
    }
    class BarangKonsumsi {
        - tanggalKadaluarsa : String
        + isLayakJual() boolean
        + hitungHargaJual() int
        + getInfoKhusus() String
        + getRekomendasiPenanganan_NPM() String
    }
    class BarangRumahTangga {
        - kondisiKemasan : String
        + isLayakJual() boolean
        + hitungHargaJual() int
        + getInfoKhusus() String
        + getRekomendasiPenanganan_NPM() String
    }
    class Pelanggan {
        <<abstract>>
        # idPelanggan : String
        # namaPelanggan : String
        + getJenisPelanggan()* String
        + hitungPoinBaru(totalBelanja: int)* int
        + prosesPoinBelanja(totalBelanja: int)* int
        + hitungMaksimalRedeem_NPM(totalBelanja: int)* int
        + tampilkanInfo()* void
    }
    class PelangganReguler
    class PelangganMember {
        - noMember : String
        - poin : int
        + redeemPoin(jumlahPoin: int) int
    }
    Barang <|-- BarangKonsumsi
    Barang <|-- BarangRumahTangga
    Pelanggan <|-- PelangganReguler
    Pelanggan <|-- PelangganMember
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3d10

Keempat produk berikut dipilih acak non-sekuensial (campuran nomor ganjil & genap dari Master `BRG01–BRG20`, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Subclass Konkret | Harga Normal | Info Khusus Subclass | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG11` | Biskuit Kelapa Kaleng 450 g | `BarangKonsumsi` | Rp 25.000 | `tgl`: `09-12-2026` (8 hari) | `Rp 20.000` (**DISKON 20%**) |
| 2 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | `BarangRumahTangga` | Rp 13.000 | `kondisi`: `RUSAK_RINGAN` | `Rp 11.050` (**DISKON 15%**) |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | `BarangKonsumsi` | Rp 16.500 | `tgl`: `18-11-2027` | `Rp 16.500` (`LAYAK`) |
| 4 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | `BarangRumahTangga` | Rp 24.000 | `kondisi`: `RUSAK_BERAT` | `Rp 24.000` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3d10** (`Program_Kasir_3d10.java`) sebagai titik awal. Amati bagaimana `abstract class Barang` dan `abstract class Pelanggan` melarang instansiasi objek generik sekaligus mewajibkan kontrak method abstrak pada seluruh kelas anak, lalu lengkapi bagian yang sengaja dihilangkan sesuai tabel di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **`abstract class Barang` & 5 Abstract Method** | **DISEDIAKAN DOSEN** | Kelas induk abstrak dengan `isLayakJual()`, `hitungHargaJual()`, `getLabelStatusJual()`, `getJenisSubclass()`, dan `getInfoKhusus()`. | Memahami pemisahan kontrak abstrak dengan logika konkret bersama. |
| 2 | **`abstract class Pelanggan` & 4 Abstract Method** | **DISEDIAKAN DOSEN** | Kelas induk abstrak dengan `getJenisPelanggan()`, `hitungPoinBaru()`, `prosesPoinBelanja()`, dan `tampilkanInfo()`. | Mencegah penciptaan objek `Pelanggan` tanpa kategori reguler/member. |
| 3 | **Integrasi `getInfoKhusus()` di Struk** | **DISEDIAKAN DOSEN** | `Transaksi.cetakStruk()` dan `eksporNotaBerkas()` memanggil `item.getBarang().getInfoKhusus()` secara polimorfik. | Menyederhanakan kode dan menggantikan percabangan tipe yang tidak perlu. |
| 4 | **4 Produk Baseline Lintas Subclass** | **DISEDIAKAN DOSEN** | `BRG11` (diskon 20%), `BRG20` (diskon 15%), `BRG03` (layak), dan `BRG16` (`RUSAK_BERAT` tidak layak). | Menguji kontrak abstrak pada kedua hierarki di satu sesi kasir. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3D10-01`** | Atribut `satuan_<NPM>` & Ekspansi 10 Barang | Atribut `protected` (`String`) & Katalog | Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (buat konstruktor lengkap berparameter `satuan_<NPM>` dan pertahankan overload tanpa `satuan_<NPM>` dengan default `"unit"` via `this(...)`), tambahkan getter & kolom satuan di etalase, lalu perluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`. | `satuan_<NPM>: String` | `getSatuan_<NPM>(): String` + 10 item etalase |
| **`TGS-3D10-02`** | Abstract Method `getRekomendasiPenanganan_<NPM>()` | `abstract method` (`String`) | Deklarasikan `public abstract String getRekomendasiPenanganan_<NPM>();` di `abstract class Barang`, lalu implementasikan di `BarangKonsumsi` (mis. `"Tarik dari rak"` jika kedaluwarsa, `"Obral cepat 20%"` jika $\le 14$ hari, `"Pajang normal"` jika aman) dan `BarangRumahTangga` (`"Musnahkan/retur"` jika `RUSAK_BERAT`, `"Tempel label diskon 15%"` jika `RUSAK_RINGAN`, `"Pajang normal"` jika `BAIK`), serta cetak di `tampilkanDetail()`. | *(membaca state objek)* | Rekomendasi penanganan barang di konsol |
| **`TGS-3D10-03`** | Abstract Method `hitungMaksimalRedeem_<NPM>(int)` | `abstract method` (`int`) | Deklarasikan `public abstract int hitungMaksimalRedeem_<NPM>(int totalBelanja);` pada `abstract class Pelanggan`, kembalikan `0` pada `PelangganReguler`, dan `Math.min(this.poin, Math.max(0, totalBelanja))` pada `PelangganMember`. | `totalBelanja: int` | Batas maksimum poin yang dapat ditukar (`int`) |
| **`TGS-3D10-04`** | Watermarking Biodata & Verifikasi | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan biodata asli pada Header & Footer, uji seluruh skenario kontrak abstrak, dan push ke GitHub. | Input interaktif kasir | Header, Footer, & Struk resmi `.txt` |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada class `Transaksi` dan `Kasir` dengan biodata asli mahasiswa.
- Wajib tampil pada **Header Program** (awal shift), **Detail Identitas Nota**, dan **Footer Program** (penutup shift).

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut satuan wajib bernama `satuan_<NPM>` (contoh: `satuan_22081010099`).
- Kedua *abstract method* tambahan wajib diberi akhiran `_<NPM>`: `getRekomendasiPenanganan_<NPM>()` dan `hitungMaksimalRedeem_<NPM>(int)`.
- Nama file pengumpulan wajib: `Program_Kasir_3d10_<NPM>.java` (struktur *single-file* Java).

### E. Batasan Ketat Pengerjaan
- **`Barang` dan `Pelanggan` WAJIB tetap bertipe `abstract class`**.
- **Dilarang** memakai `interface` (materi `3d20` & `3d30`) maupun *custom exception* (materi `3f20`).
- **Dilarang** menghapus 4 barang baseline dosen (`BRG11`, `BRG20`, `BRG03`, `BRG16`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | `Barang` dan `Pelanggan` dideklarasikan sebagai `abstract class` dan gagal dikompilasi bila dicoba `new Barang(...)`? | [ ] |
| 2 | Seluruh method abstrak (`getInfoKhusus()`, `getRekomendasiPenanganan_<NPM>()`, `hitungMaksimalRedeem_<NPM>()`) terimplementasi di semua subclass? | [ ] |
| 3 | Atribut `satuan_<NPM>` tampil di tabel etalase dan total produk mencapai **10 barang**? | [ ] |
| 4 | Transaksi normal, diskon 20%/15%, penolakan `RUSAK_BERAT`, & redeem poin member bekerja presisi? | [ ] |
| 5 | Biodata asli tercetak di Header/Footer/Nota dan file dinamai `Program_Kasir_3d10_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Abstract Class*** | Kelas dasar yang tidak dapat diinstansiasi menjadi objek langsung (`new`), berfungsi sebagai templat konseptual sekaligus tempat menaruh atribut dan method bersama bagi subclass. |
| 2 | ***Abstract Method*** | Deklarasi method pada kelas abstrak yang hanya memiliki tanda tangan (*signature*) tanpa isi kode (`{ ... }`), sehingga memaksa subclass menulis implementasinya sendiri. |
| 3 | ***Concrete Subclass*** | Kelas turunan yang mengimplementasikan seluruh *abstract method* dari induknya sehingga sah dibuat objeknya dengan `new`. |
| 4 | ***Compile-Time Contract*** | Perjanjian desain yang ditegakkan oleh compiler sebelum program dijalankan; jika subclass lupa mengisi method wajib, program langsung gagal kompilasi. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3D10-01`** | Positive — Kontrak Abstrak & Diskon | Pilih `Pak Andi` (`Member 1.200 poin`), beli `1x BRG11` (`Rp 20.000`), mode `[9]` `BRG20` (`Rp 11.050`), mode `[8]` `"brg03"` `1x` (`Rp 16.500`), tukar `1000` poin, bayar `Rp 50.000`. | Total belanja `Rp 47.550`, redeem `-Rp 1.000`, akhir `Rp 46.550`, kembalian `Rp 3.450`, poin baru `+465`, saldo akhir `665 poin`; info `[Info Konsumsi \| Exp: ...]` & `[Info Rumah Tangga \| Kemasan: ...]` tercetak di struk. | [ ] |
| **`TC-3D10-02`** | Negative — Penolakan `RUSAK_BERAT` & Redeem `< 1000` | Pilih `Ibu Sari` (`Reguler`), coba pilih `BRG16` (`RUSAK_BERAT`), lalu beli `1x BRG11` + `1x BRG20` (`Rp 31.050`), bayar `Rp 35.000`. | `BRG16` ditolak (`tidak layak jual`); kembalian `Rp 3.950`; total omset shift `Rp 77.600`. | [ ] |
| **`TC-3D10-03`** | Negative — Uji Kontrak Kompilasi | Uji komentar terpisah: mencoba menulis `new Barang(...)`. | Compiler menolak dengan error `"Barang is abstract; cannot be instantiated"`. | [ ] |
| **`TC-3D10-04`** | Unit — Method Abstrak Tugas (`_NPM`) | Periksa tampilan `tampilkanDetail()` dan panggil `hitungMaksimalRedeem_<NPM>(40000)`. | `getRekomendasiPenanganan_<NPM>()` tampil di detail katalog; `hitungMaksimalRedeem_<NPM>` mengembalikan `0` untuk Reguler dan `min(poin, 40000)` untuk Member. | [ ] |
| **`TC-3D10-05`** | Integrity — Watermarking & Nota | Jalankan program hingga tutup kasir (`0`). | Header, Footer, dan nota `struk_TRX261201-*.txt` memuat biodata mahasiswa secara konsisten. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
----------------------------------------------------------------------------------
INSPEKSI DETAIL SUBCLASS (KONTRAK ABSTRAK BARANG):
[Konsumsi] BRG11 - Biskuit Kelapa Kaleng 450 g
Harga Normal    : Rp 25.000 | Harga Jual: Rp 20.000 | Stok: 20
Tgl. Kadaluarsa : 09-12-2026 | Status Jual: DISKON 20%
...
Total Belanja         : Rp 47.550
Redeem Poin (1000 pt) : -Rp 1.000
Total Tagihan Akhir   : Rp 46.550
Uang Dibayar          : Rp 50.000
Uang Kembalian        : Rp 3.450
Poin Transaksi Ini    : +465 poin
Status Pelanggan      : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 665 poin]
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3d10` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3d10_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3d10_<NPM>.java`) dan berjalan tanpa error.
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke repositori GitHub pribadi `PBO-2026-<NPM>` pada branch **`versi-3d10`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`):** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3d10` + **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

> [!NOTE]
> Mahasiswa dapat menyalin driver uji ringkas berikut untuk menguji kontrak *abstract class* dan method abstrak `getInfoKhusus()` secara mandiri.

```java
public class UjiAbstraksi3d10 {
    public static void main(String[] args) {
        // new Barang("X", "Test", "Umum", 1000, 1); // WAJIB ERROR kompilasi karena Barang abstract!
        Barang bk = new BarangKonsumsi("BRG11", "Biskuit Kelapa", "Makanan Ringan", 25000, 20, "09-12-2026");
        Barang brt = new BarangRumahTangga("BRG20", "Karbol Wangi", "Perlengkapan Rumah", 13000, 30, "RUSAK_RINGAN");
        System.out.println(bk.getInfoKhusus() + " -> Jual: " + bk.hitungHargaJual());
        System.out.println(brt.getInfoKhusus() + " -> Jual: " + brt.hitungHargaJual());
    }
}
```
