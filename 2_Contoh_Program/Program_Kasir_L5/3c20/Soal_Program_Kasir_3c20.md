# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3c20 (Polimorfisme Dinamis: `@Override` & *Dynamic Dispatch* — `isLayakJual()` & `hitungHargaJual()`)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: POLIMORFISME DINAMIS (*DYNAMIC DISPATCH*)!**  
> Pada [Soal_Program_Kasir_3c10.md](../3c10/Soal_Program_Kasir_3c10.md), Anda telah mempelajari polimorfisme statis (*overloading* saat kompilasi). Pada **Versi 3c20** ini, Anda masuk ke inti PBO yaitu **Polimorfisme Dinamis (*Runtime Polymorphism / Dynamic Method Dispatch*)**:  
> 1. Superclass `Barang` mendefinisikan kontrak perilaku **`isLayakJual()`** (default `true` selama `stok > 0`) dan **`hitungHargaJual()`** (default mengembalikan `this.harga`).  
> 2. Subclass `BarangKonsumsi` dan `BarangRumahTangga` meng-**`@Override`** kedua method tersebut sesuai aturan bisnis masing-masing (tanggal kedaluwarsa vs kondisi kemasan).  
> 3. `ItemBelanja` dan `Transaksi` cukup memegang referensi **`Barang`** (*upcasting*), dan JVM secara otomatis mengeksekusi implementasi subclass yang tepat saat *runtime*!  
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pilar Polimorfisme & Override, **Bagian 3 baris 163–258** untuk membaca UML Class Diagram, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3c10.md](../3c10/Soal_Program_Kasir_3c10.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3c20` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3c20_<NPM>.java`) ke branch GitHub **`versi-3c20`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3c20](./README.md); sementara rujukan versi sebelumnya dapat dilihat pada [README.md modul 3c10](../3c10/README.md).

---

## 1. Latar Belakang Cerita

Pemilik Warung Makmur Jaya menemukan dua masalah nyata di rak toko:
1. Ada produk makanan/minuman yang sudah **melewati tanggal kedaluwarsa** hampir saja terbawa pembeli ke kasir, sementara produk yang masih sisa beberapa hari lagi (`<= 14 hari`) sebaiknya langsung diberi **diskon obral cepat 20%** agar cepat habis sebelum basi.
2. Di sisi perlengkapan rumah tangga, barang berkemasan **`RUSAK_BERAT`** tidak boleh dijual lagi kepada konsumen, sedangkan barang berkemasan **`RUSAK_RINGAN`** masih boleh dijual dengan **diskon kemasan 15%**.

Kasir tidak ingin `Transaksi` dipenuhi percabangan `if-else` yang menanyakan tipe barang satu per satu. Setiap objek di etalase sudah tahu cara menilai dirinya sendiri melalui **`isLayakJual()`** dan **`hitungHargaJual()`** menggunakan mekanisme **Dynamic Dispatch**!

---

## 2. Analisis Kebutuhan Sistem

1. **Kontrak Polimorfisme pada Superclass `Barang`**:
   - **`public boolean isLayakJual()`**: Mengembalikan `true` jika `this.stok > 0`.
   - **`public int hitungHargaJual()`**: Mengembalikan `this.harga` (harga dasar tanpa potongan).
   - Pada `tampilkanBaris(int noUrut)`, tampilkan harga jual aktual sekaligus keterangan status layak jual / diskon.
2. **Override Dinamis pada `BarangKonsumsi`** *(tanggal referensi shift: `01-12-2026`)*:
   - **`@Override public boolean isLayakJual()`**: Mengembalikan `false` jika `stok <= 0` **atau** produk sudah melewati tanggal kedaluwarsa (`sisaHari < 0`).
   - **`@Override public int hitungHargaJual()`**: Jika mendekati kedaluwarsa (`0 <= sisaHari <= 14`), berikan **diskon 20%** (`harga * 80 / 100`); selain itu kembalikan `this.harga`.
3. **Override Dinamis pada `BarangRumahTangga`**:
   - **`@Override public boolean isLayakJual()`**: Mengembalikan `false` jika `stok <= 0` **atau** `kondisiKemasan` bernilai `"RUSAK_BERAT"`.
   - **`@Override public int hitungHargaJual()`**: Jika `kondisiKemasan` bernilai `"RUSAK_RINGAN"`, berikan **diskon 15%** (`harga * 85 / 100`); selain itu kembalikan `this.harga`.
4. **Integrasi Dynamic Dispatch di `ItemBelanja` & `Transaksi`**:
   - `ItemBelanja.hitungSubtotal()` kini memanggil **`this.barang.hitungHargaJual() * this.kuantitas`** (bukan lagi `getHarga()`!).
   - `Transaksi.tambahItem(Barang, int)` wajib memeriksa **`barang.isLayakJual()`** sebelum stok. Jika tidak layak jual, penambahan ditolak.
5. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `satuan_<NPM>` pada `Barang` dan ekspansi katalog menjadi **10 barang acak** dari Master `BRG01–BRG20` (mencakup variasi aman, diskon dekat kadaluarsa, expired, rusak ringan, dan rusak berat).
   - Menambahkan method polimorfik **`getAlasanDiskon_<NPM>()`** (`String`) pada `Barang` beserta `@Override`-nya di `BarangKonsumsi` & `BarangRumahTangga`, lalu mencetak label diskon tersebut pada struk belanja / ringkasan keranjang apabila `hitungHargaJual() < getHarga()`.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a (Core OOP — Selesai)**: `3a10`, `3a20`, `3a30`.
4. **Versi 3b (Pewarisan — Selesai)**: `3b10`, `3b20`.
5. 🎯 **Versi 3c (Polimorfisme)**:
   - `3c10`: Polimorfisme Statis (*Method & Constructor Overloading*).
   - 🎯 **Versi 3c20 (Fokus Modul Ini)**: **Polimorfisme Dinamis (`@Override` & *Dynamic Dispatch*: `isLayakJual()` & `hitungHargaJual()`)**.
   - `3c30`: `instanceof` & *Downcasting* Spesifik Subclass.
6. **Versi 3d (Abstraksi Murni)**: `3d10` (`abstract class Barang`), `3d20` (`StrategiPromo`), `3d30` (Multiple Interfaces).
7. **Versi 3e (Persistence DAO)** & **Versi 3f (Exception Handling)** & **Versi 4a (GUI MVC)**.

---

## 4. Fokus Pengembangan Versi 3c20 & Diagram Alir / Class

### Pengantar Praktis: Kenapa Butuh `@Override` & *Dynamic Dispatch*? (Analogi Sehari-hari) & Bedanya dengan `3c10`

Biar perbedaan *Overloading* (`3c10`) dengan *Dynamic Dispatch* (`3c20`) langsung jelas:

- **`@Override` & *Dynamic Dispatch* = Satu Tombol *Play* di HP, Beda Aplikasi yang Jalan:** Kamu hanya menekan satu tombol perintah yang sama (`barang.hitungHargaJual()` atau `barang.isLayakJual()`). Kalau objek aslinya ternyata `BarangKonsumsi`, sistem otomatis mengecek tanggal kedaluwarsa (dan memberi diskon **20%** jika sisa $\le 14$ hari); kalau ternyata `BarangRumahTangga`, sistem otomatis mengecek kondisi kemasan (`RUSAK_BERAT` ditolak, `RUSAK_RINGAN` diskon **15%**).
- **Tanpa `if-else` Ribet di `Transaksi`:** Keranjang belanja tidak perlu kepo menanyakan jenis barang satu per satu — setiap objek sudah pintar menghitung harganya sendiri saat program berjalan (*runtime*).

| Aspek | Versi `3c10` (*Overloading* / Statis) | Versi `3c20` (`@Override` & *Dynamic Dispatch*) |
| :--- | :--- | :--- |
| **Fokus polimorfisme** | Nama method sama dengan **parameter berbeda** (dipilih saat kompilasi). | Signature method **sama persis** di induk & anak, isi logika berbeda (dipilih saat *runtime*). |
| **Aturan layak jual & harga jual** | Semua produk dianggap layak dan pakai harga normal. | Dicek dinamis via `isLayakJual()` & `hitungHargaJual()` (kedaluwarsa / rusak berat ditolak). |
| **Perhitungan subtotal keranjang** | Memakai `barang.getHarga() * qty`. | Memakai `barang.hitungHargaJual() * qty` agar diskon otomatis ikut terhitung. |

### A. Diagram Alir Validasi Layak Jual & Hitung Harga Dinamis (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI: tambahItem(barang, qty)"]) --> CekLayak{"barang.isLayakJual()?"}
    CekLayak -- Tidak --> Tolak["[/Cetak Galat: Produk Tidak Layak Jual/]"]
    CekLayak -- Ya --> CekStok{"Stok Mencukupi?"}
    CekStok -- Tidak --> TolakStok["[/Cetak Galat: Stok Tidak Mencukupi/]"]
    CekStok -- Ya --> Tambah["[Tambah ItemBelanja]"]
    Tambah --> Hitung["[ItemBelanja panggil barang.hitungHargaJual() * qty]"]
    Hitung --> Selesai(["SELESAI"])
    Tolak --> Selesai
    TolakStok --> Selesai
```

### B. Diagram Kelas (*Class Diagram* Versi 3c20 — Fokus Dynamic Dispatch)

```mermaid
classDiagram
    class Barang {
        # kode : String
        # nama : String
        # harga : int
        # stok : int
        # satuan_NPM : String
        + isLayakJual() boolean
        + hitungHargaJual() int
        + getAlasanDiskon_NPM() String
    }
    class BarangKonsumsi {
        - tanggalKadaluarsa : String
        + isLayakJual() boolean
        + hitungHargaJual() int
        + getAlasanDiskon_NPM() String
    }
    class BarangRumahTangga {
        - kondisiKemasan : String
        + isLayakJual() boolean
        + hitungHargaJual() int
        + getAlasanDiskon_NPM() String
    }
    class ItemBelanja {
        - barang : Barang
        - kuantitas : int
        + hitungSubtotal() int
    }
    Barang <|-- BarangKonsumsi : override
    Barang <|-- BarangRumahTangga : override
    ItemBelanja "*" --> "1" Barang : dynamic dispatch
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3c20

Keempat produk di bawah mewakili **4 skenario bisnis berbeda** dari Master `BRG01–BRG20` (dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Subclass | Harga Normal | Status / Atribut Khusus | Perilaku `isLayakJual()` & `hitungHargaJual()` |
| :-: | :---: | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | `BarangKonsumsi` | Rp 68.000 | `tgl`: `15-10-2027` | Layak jual $\rightarrow$ Harga normal `Rp 68.000` |
| 2 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | `BarangKonsumsi` | Rp 28.000 | `tgl`: `10-12-2026` (sisa 9 hari) | Layak jual $\rightarrow$ **Diskon 20%** = `Rp 22.400` |
| 3 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | `BarangRumahTangga` | Rp 24.000 | `kondisi`: `RUSAK_RINGAN` | Layak jual $\rightarrow$ **Diskon 15%** = `Rp 20.400` |
| 4 | `BRG09` | Air Mineral Galon 19 L | `BarangKonsumsi` | Rp 20.000 | `tgl`: `01-11-2026` (kedaluwarsa) | **Tidak Layak Jual (`false`)** $\rightarrow$ ditolak kasir! |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3c20** sebagai titik awal. Perhatikan bagaimana `ItemBelanja` dan `Transaksi` memanggil `isLayakJual()` serta `hitungHargaJual()` tanpa percabangan tipe subclass, lalu lengkapi bagian yang sengaja dihilangkan sesuai tabel di bawah.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **Kontrak Polimorfik di `Barang`** | **DISEDIAKAN DOSEN** | Method `isLayakJual()` (`stok > 0`) dan `hitungHargaJual()` (`this.harga`) pada superclass. | Menyediakan kontrak umum untuk seluruh produk. |
| 2 | **`@Override` di `BarangKonsumsi` & `BarangRumahTangga`** | **DISEDIAKAN DOSEN** | Tolak produk kedaluwarsa / `RUSAK_BERAT`, serta hitung diskon 20% ($\le 14$ hari) & diskon 15% (`RUSAK_RINGAN`). | Mengamati *dynamic dispatch* bekerja otomatis saat *runtime*. |
| 3 | **Integrasi `ItemBelanja` & `Transaksi`** | **DISEDIAKAN DOSEN** | `ItemBelanja` memakai `hitungHargaJual()`, `Transaksi` menolak barang jika `!isLayakJual()`. | Bukti bahwa pemanggil cukup mengenal tipe induk `Barang`. |
| 4 | **4 Produk Baseline Uji Skenario** | **DISEDIAKAN DOSEN** | `BRG01` (normal), `BRG05` (diskon 20%), `BRG16` (diskon 15%), & `BRG09` (expired). | Menguji seluruh 4 cabang perilaku polimorfik di satu etalase. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3C20-01`** | Atribut `satuan_<NPM>` & Ekspansi 10 Barang | Atribut `protected` (`String`) & Katalog | Tambahkan `protected String satuan_<NPM>` pada `Barang` (lengkapi seluruh konstruktor & tampilan etalase), lalu perluas etalase menjadi **10 barang acak** (sertakan minimal 1 barang `RUSAK_BERAT` seperti `BRG15` untuk menguji `isLayakJual() == false` di `BarangRumahTangga`). | `satuan_<NPM>: String` | `getSatuan_<NPM>(): String` + 10 item etalase |
| **`TGS-3C20-02`** | Method Polimorfik `getAlasanDiskon_<NPM>()` | `@Override` (`String`) | Definisikan `public String getAlasanDiskon_<NPM>()` di `Barang` (return `""`), lalu `@Override` di `BarangKonsumsi` (`"Diskon Dekat Kadaluarsa 20%"` jika diskon aktif) dan `BarangRumahTangga` (`"Diskon Kemasan 15%"` jika `RUSAK_RINGAN`). | *(tanpa parameter)* | Label teks alasan diskon (`String`) |
| **`TGS-3C20-03`** | Tampilkan Info Hemat pada Struk | Integrasi Output (`Transaksi`) | Tampilkan label `getAlasanDiskon_<NPM>()` di bawah baris item pada `cetakStruk()` / `cetakRingkasanKeranjang()` apabila `hitungHargaJual() < getHarga()`. | Item pada keranjang | Teks rincian hemat per item di struk |
| **`TGS-3C20-04`** | Watermarking Biodata & Uji Lengkap | Integrasi & Identitas | Isi `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa` dengan biodata asli pada Header & Footer serta pastikan seluruh skenario uji lulus. | Input interaktif kasir | Header, Footer, & nota `.txt` akurat |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada class `Kasir` dengan biodata asli mahasiswa.
- Wajib tampil pada **Header Program** (awal shift) dan **Footer Program** (penutup shift).

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut satuan pada `Barang` wajib bernama `satuan_<NPM>` (contoh: `satuan_22081010099`).
- Method alasan diskon wajib bernama `getAlasanDiskon_<NPM>` (contoh: `getAlasanDiskon_22081010099`).
- Nama file pengumpulan wajib: `Program_Kasir_3c20_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Dilarang** memakai `instanceof` untuk menentukan harga/kelayakan jual (materi `3c30`), maupun mengubah `Barang` menjadi `abstract` (materi `3d10`).
- **Dilarang** menghapus atau mengganti 4 barang baseline dosen (`BRG01`, `BRG05`, `BRG16`, `BRG09`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | `BarangKonsumsi` & `BarangRumahTangga` meng-`@Override` `isLayakJual()` dan `hitungHargaJual()`? | [ ] |
| 2 | `ItemBelanja.hitungSubtotal()` memanggil `hitungHargaJual()`, bukan `getHarga()`? | [ ] |
| 3 | Produk kedaluwarsa & `RUSAK_BERAT` otomatis ditolak tanpa memakai `instanceof`? | [ ] |
| 4 | Atribut `satuan_<NPM>`, `getAlasanDiskon_<NPM>()`, dan **10 barang** berjalan lengkap? | [ ] |
| 5 | Biodata asli tercetak di Header & Footer, dan file dinamai `Program_Kasir_3c20_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Polimorfisme Dinamis*** | Kemampuan program memilih implementasi method yang tepat pada saat **eksekusi (*runtime*)** berdasarkan tipe objek nyata (*actual object*), bukan tipe variabel referensinya. |
| 2 | ***Dynamic Method Dispatch*** | Mekanisme JVM menentukan method subclass mana yang dipanggil saat memanggil method lewat referensi superclass (`Barang b = new BarangKonsumsi(...)`). |
| 3 | ***`@Override`*** | Anotasi di Java yang menandakan sebuah method di subclass menimpa implementasi method milik superclass dengan signature identik. |
| 4 | ***Business Rule Encapsulation*** | Menempatkan aturan bisnis (kelayakan jual, perhitungan diskon) langsung di dalam class pemilik data daripada menyebarnya ke controller. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3C20-01`** | Positive — Harga Normal (`BRG01`) | Beli `1x BRG01` (`Rp 68.000`), bayar `Rp 70.000`. | Harga jual tetap `Rp 68.000`, kembalian `Rp 2.000`. | [ ] |
| **`TC-3C20-02`** | Positive — Diskon Dinamis (`BRG05` & `BRG16`) | Beli `1x BRG05` (diskon 20% = `Rp 22.400`) + `1x BRG16` (diskon 15% = `Rp 20.400`), bayar `Rp 50.000`. | Total tagihan `Rp 42.800` (`22.400 + 20.400`), kembalian `Rp 7.200`. | [ ] |
| **`TC-3C20-03`** | Negative — Produk Tidak Layak Jual (`BRG09`) | Coba pilih barang nomor `4` (`BRG09` — kedaluwarsa `01-11-2026`). | Sistem menolak dengan pesan `[GALAT] Produk ... tidak layak jual (kedaluwarsa / rusak berat)!`. | [ ] |
| **`TC-3C20-04`** | Negative — Kemasan `RUSAK_BERAT` (Mahasiswa) | Pilih barang `RUSAK_BERAT` pada katalog 10 barang mahasiswa. | Sistem menolak transaksi karena `isLayakJual()` mengembalikan `false`. | [ ] |
| **`TC-3C20-05`** | Integrity — Watermarking & Nota | Jalankan program hingga tutup kasir. | Header & Footer memuat biodata mahasiswa; berkas `struk_TRX261201-001.txt` terbuat bersih. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
==================================================================================
             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c20)
     PBO ENGINE: POLIMORFISME DINAMIS (@OVERRIDE & DYNAMIC METHOD DISPATCH)
       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
==================================================================================
...
DAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):
| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status       |
|  1 | BRG01  | Beras Ramos Pandan Wangi 5 kg                | BarangKonsumsi    | Rp    68.000 |   25 | LAYAK        |
|  2 | BRG05  | Telur Ayam Broiler Negeri 1 kg               | BarangKonsumsi    | Rp    22.400 |   50 | DISKON 20%   |
|  3 | BRG16  | Sampo Rambut Anti Ketombe Botol 160 ml       | BarangRumahTangga | Rp    20.400 |   25 | DISKON 15%   |
|  4 | BRG09  | Air Mineral Galon 19 L                       | BarangKonsumsi    | Rp    20.000 |   20 | TIDAK LAYAK  |
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3c20` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3c20_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3c20_<NPM>.java`) dan berjalan tanpa error.
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke repositori GitHub pribadi `PBO-2026-<NPM>` pada branch **`versi-3c20`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`):** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3c20` + **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

> [!NOTE]
> Mahasiswa dapat menyalin driver uji ringkas berikut untuk menguji *dynamic dispatch* `isLayakJual()` dan `hitungHargaJual()` secara mandiri.

```java
public class UjiPolimorfisme3c20 {
    public static void main(String[] args) {
        Barang brgPromo = new BarangKonsumsi("BRG05", "Telur 1 kg", "Sembako", 28000, 50, "10-12-2026");
        Barang brgExp   = new BarangKonsumsi("BRG09", "Galon 19 L", "Minuman", 20000, 20, "01-11-2026");
        Barang brgRusak = new BarangRumahTangga("BRG16", "Sampo 160 ml", "Mandi", 24000, 25, "RUSAK_RINGAN");
        System.out.println("Harga jual BRG05 = " + brgPromo.hitungHargaJual()); // Harus 22400
        System.out.println("Layak jual BRG09 = " + brgExp.isLayakJual());      // Harus false
        System.out.println("Harga jual BRG16 = " + brgRusak.hitungHargaJual()); // Harus 20400
    }
}
```
