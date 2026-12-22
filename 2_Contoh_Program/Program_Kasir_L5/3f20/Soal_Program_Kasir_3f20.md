# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3f20 (Robust Exception Handling: *Custom Exception Hierarchy* — `KasirException`)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: MEMBANGUN HIERARKI *CUSTOM EXCEPTION* DOMAIN TOKO!**  
> Pada [Soal_Program_Kasir_3f10.md](../3f10/Soal_Program_Kasir_3f10.md), Anda telah melindungi program dengan *exception* bawaan Java (`NumberFormatException`, `IOException`). Namun pesan error bawaan Java tidak mengenal aturan bisnis toko—ketika stok kurang, barang kedaluwarsa, poin kurang, atau pembayaran tidak cukup, metode bisnis selama ini hanya mengembalikan `boolean false` atau `0` tanpa memberi detail penyebab terstruktur!  
> Pada **Versi 3f20**, kita merancang **Hierarki *Custom Exception* (`KasirException extends Exception`)**:  
> 1. **`class KasirException extends Exception`** (*Checked Exception* induk) dengan 4 kelas turunan spesifik:  
>    - **`StokTidakCukupException`** (menyimpan `kodeBarang`, `diminta`, `stokTersedia`).  
>    - **`BarangTidakLayakJualException`** (menyimpan `kodeBarang`, `statusKelayakan`).  
>    - **`PoinTidakCukupException`** (menyimpan `poinDiminta`, `saldoTersedia`).  
>    - **`PembayaranKurangException`** (menyimpan `tagihanAkhir`, `uangDibayar`, `getKekurangan()`).  
> 2. **Kontrak `throws` pada Domain & Tangkap Terpusat (*Multi-Catch*) di `Kasir`**:  
>    - `Transaksi.tambahItem(...) throws StokTidakCukupException, BarangTidakLayakJualException`  
>    - `PelangganMember.redeemPoin(...) throws PoinTidakCukupException`  
>    - `Transaksi.prosesPelunasan(...) throws PembayaranKurangException`  
>    - `Kasir` menangkap masing-masing exception secara spesifik dan mencetak `[GALAT-<NamaException>] <pesan>`.
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pewarisan & Abstraksi, **Bagian 3 baris 163–258** untuk UML Class Diagram, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3f10.md](../3f10/Soal_Program_Kasir_3f10.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3f20` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3f20_<NPM>.java`) berbasis CSV ke branch GitHub **`versi-3f20`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3f20](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3f10](../3f10/README.md).

---

## 1. Latar Belakang Cerita

Saat jumlah transaksi harian Warung Makmur Jaya melonjak, logika lama yang hanya mengembalikan `false` dari `Transaksi.tambahItem()` atau `0` dari `redeemPoin()` mulai menyulitkan kasir dan tim audit. Ketika sebuah barang gagal masuk keranjang, sistem hanya tahu itu gagal—tanpa konteks angka yang rapi seperti *"sisa stok tinggal 30 unit, tidak bisa beli 99"* atau *"pembayaran masih kurang Rp 15.200 lagi"*.

Selain itu, di arsitektur PBO bersih, lapisan transaksi (`Transaksi` & `PelangganMember`) **tidak seharusnya mencetak teks langsung dengan `System.out.println`** tiap kali aturan bisnis dilanggar. Tugas `Transaksi` adalah **melempar (`throw`) Custom Exception** yang membawa informasi lengkap kesalahan bisnis, lalu biarlah **Controller (`Kasir`)** yang menangkap (`catch`) dan menampilkannya ke antarmuka terminal secara konsisten!

---

## 2. Analisis Kebutuhan Sistem

1. **Hierarki `KasirException` (`extends Exception`)**:
   - `class KasirException extends Exception` — menerima `pesan` (`super(pesan)`).
   - `class StokTidakCukupException extends KasirException` — atribut `kodeBarang`, `diminta`, `stokTersedia` (+ getter).
   - `class BarangTidakLayakJualException extends KasirException` — atribut `kodeBarang`, `statusKelayakan` (+ getter).
   - `class PoinTidakCukupException extends KasirException` — atribut `poinDiminta`, `saldoTersedia` (+ getter).
   - `class PembayaranKurangException extends KasirException` — atribut `tagihanAkhir`, `uangDibayar`, method `getKekurangan()` (`tagihanAkhir - uangDibayar`).
2. **Deklarasi `throws` pada Domain Class (`Transaksi` & `PelangganMember`)**:
   - `Transaksi.tambahItem(Barang barang, int kuantitas) throws StokTidakCukupException, BarangTidakLayakJualException` (dan overload `tambahItem(String, int, List<Barang>)` meneruskan deklarasi `throws` ini).
   - `PelangganMember.redeemPoin(int jumlahPoin) throws PoinTidakCukupException` (melempar jika `jumlahPoin < MIN_REDEEM_POIN` atau `jumlahPoin > this.poin`).
   - `Transaksi.prosesPelunasan(int uangDibayar) throws PembayaranKurangException` (melempar jika `uangDibayar < hitungTotalAkhir()`).
3. **Penangkapan *Multi-Catch* Terpusat di `Kasir`**:
   - Setiap pemanggilan di `Kasir` dibungkus `try { ... } catch (BarangTidakLayakJualException e) { ... } catch (StokTidakCukupException e) { ... }` (juga untuk `PoinTidakCukupException` dan `PembayaranKurangException`), lalu mencetak format `[GALAT-BarangTidakLayakJualException] ...`, `[GALAT-StokTidakCukupException] ...`, `[GALAT-PoinTidakCukupException] ...`, dan `[GALAT-PembayaranKurangException] ...`.
   - Blok `try-catch-finally` standar pada `bacaBilanganBulat()` dan `Csv*Repository` dari `3f10` tetap dipertahankan penuh.
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (+ persistensi CSV + ekspansi *seed* menjadi **10 barang acak** dari Master `BRG01–BRG20`).
   - Membuat subclass exception kelima **`KodeSkuTidakValidException_<NPM> extends KasirException`** (menyimpan `kodeInput` yang salah) lalu melemparnya (`throw`) saat pencarian SKU `[8]` tidak menemukan produk di etalase dan menangkapnya di `Kasir`.
   - Membuat method **`catatLogGalat_<NPM>(KasirException e)`** (`void`) pada `Kasir` yang menulis jejak setiap exception bisnis ke berkas **`log_galat_<NPM>.txt`** secara *append* (`[waktu] NamaException: pesan`) setiap kali blok `catch (KasirException)` di `Kasir` terpanggil.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a – 3e**: Core OOP, Pewarisan, Polimorfisme, Abstraksi Murni, & Persistence Repository/DAO.
4. 🎯 **Versi 3f (*Robust Exception Handling*)**:
   - `3f10`: Standard `try-catch-finally` & *try-with-resources*.
   - 🎯 **Versi 3f20 (Fokus Modul Ini)**: ***Custom Exception Hierarchy* (`KasirException` & 4 Subclass Domain)**.
5. **Versi 4a**: Antarmuka Grafis (GUI) berbasis pola arsitektur MVC.

---

## 4. Fokus Pengembangan Versi 3f20 & Diagram UML

### A. Kenapa Butuh *Custom Exception Hierarchy*? (Analogi Sehari-hari) & Bedanya dengan `3f10`

Bayangkan kamu sedang top-up atau bayar QRIS di aplikasi *m-banking* atau pesan ojol:

- **Exception Bawaan (`3f10`) vs *Custom Exception* (`3f20`) = Pesan "Terjadi Kesalahan Sistem" vs Kode Error Spesifik:** Kalau aplikasi hanya menampilkan *"Error: nilai tidak valid"*, kamu bingung apa masalahnya. Sebaliknya, dengan **Custom Exception** buatan kita sendiri, aplikasi memunculkan error yang bermakna khusus dunia ritel: `PoinTidakCukupException` (tahu persis kurang berapa poinnya) atau `PembayaranKurangException` (bisa langsung memanggil `e.getKekurangan()` untuk memberi tahu kekurangan bayar!).
- **Pemisahan Tugas (*Throw* di Model, *Catch* di Controller):** `Transaksi` bertugas menjaga aturan bisnis dengan `throw new ...`, sedangkan `Kasir` bertugas menentukan bagaimana galat itu ditampilkan kepada pengguna (dan dicatat ke `log_galat_<NPM>.txt`).
- **Rujukan Teori Lengkap:** Baca kembali konsep Pewarisan (`extends` & `super`) pada [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)**, cara membaca diagram hierarki UML pada **Bagian 3 (baris 163–258)**, serta kamus istilah di **Bagian 8 (baris 555–akhir)**.

**Bedanya dengan Versi Sebelumnya (`3f10` → `3f20`):**

| Aspek | Versi `3f10` (Standard `try-catch-finally`) | Versi `3f20` (*Custom Exception Hierarchy*) |
| :--- | :--- | :--- |
| **Jenis exception yang ditangani** | Hanya exception bawaan bahasa (`NumberFormatException`, `IOException`). | Ditambah **hierarki `KasirException`** buatan sendiri untuk aturan bisnis kasir. |
| **Cara `Transaksi` melaporkan kegagalan** | Mengembalikan `boolean false` / mencetak teks langsung. | Melempar (`throw`) objek exception berisi data konteks (stok tersedia, kekurangan bayar, dll.). |
| **Keuntungan bagi `Kasir` (Controller)** | Harus menebak penyebab kegagalan dari return `false`. | Cukup pakai *multi-catch* spesifik dan membaca method data dari objek exception (`e.getKekurangan()`). |

### B. Diagram Alir Pelemparan & Penangkapan `KasirException` (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI: Operasi Checkout di Kasir 3f20"]) --> CallDom{{"try: Panggil Transaksi.tambahItem() / redeemPoin() / prosesPelunasan()"}}
    CallDom --> CekBiz{"Semua aturan bisnis lolos?"}
    CekBiz -- "Tidak (Stok kurang)" --> ThrowStok["throw new StokTidakCukupException(...)"]
    CekBiz -- "Tidak (Kadaluarsa/Rusak Berat)" --> ThrowLayak["throw new BarangTidakLayakJualException(...)"]
    CekBiz -- "Tidak (Poin < 1000 / < saldo)" --> ThrowPoin["throw new PoinTidakCukupException(...)"]
    CekBiz -- "Tidak (Uang < tagihan)" --> ThrowBayar["throw new PembayaranKurangException(...)"]
    ThrowStok --> CatchKasir[/"catch di Kasir: Cetak [GALAT-NamaException] & catatLogGalat_NPM(e)"/]
    ThrowLayak --> CatchKasir
    ThrowPoin --> CatchKasir
    ThrowBayar --> CatchKasir
    CatchKasir --> LoopRetry["Minta Input Ulang yang Valid dari Kasir"]
    LoopRetry --> Start
    CekBiz -- Ya --> Lunas["Simpan ke Repository CSV, DAO Riwayat, & Cetak Struk"]
    Lunas --> Selesai(["SELESAI"])
```

### C. Diagram Kelas (*Class Diagram* Hierarki `KasirException` Versi 3f20)

```mermaid
classDiagram
    class Exception {
        <<Java Standard>>
    }
    class KasirException {
        + KasirException(pesan: String)
    }
    class StokTidakCukupException {
        - kodeBarang : String
        - diminta : int
        - stokTersedia : int
        + getStokTersedia() int
    }
    class BarangTidakLayakJualException {
        - kodeBarang : String
        - statusKelayakan : String
        + getStatusKelayakan() String
    }
    class PoinTidakCukupException {
        - poinDiminta : int
        - saldoTersedia : int
        + getSaldoTersedia() int
    }
    class PembayaranKurangException {
        - tagihanAkhir : int
        - uangDibayar : int
        + getKekurangan() int
    }
    class KodeSkuTidakValidException_NPM {
        - kodeInput : String
    }
    Exception <|-- KasirException
    KasirException <|-- StokTidakCukupException
    KasirException <|-- BarangTidakLayakJualException
    KasirException <|-- PoinTidakCukupException
    KasirException <|-- PembayaranKurangException
    KasirException <|-- KodeSkuTidakValidException_NPM
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3f20

Keempat produk berikut dipilih acak non-sekuensial (2 nomor ganjil & 2 nomor genap dari Master `BRG01–BRG20`, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | `BarangKonsumsi` | Rp 18.000 | `05-12-2026` (4 hari) | `Rp 14.400` (**DISKON 20%**) |
| 2 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 4.500 | `RUSAK_RINGAN` | `Rp 3.825` (**DISKON 15%**) |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | Sembako | `BarangKonsumsi` | Rp 16.500 | `18-11-2027` | `Rp 16.500` (`LAYAK`) |
| 4 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | `BarangKonsumsi` | Rp 3.500 | `01-11-2026` (lewat) | `Rp 3.500` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3f20** (`Program_Kasir_3f20.java`) sebagai titik awal. Perhatikan bagaimana `Transaksi` dan `PelangganMember` melempar (`throw`) empat subclass `KasirException` sementara `Kasir` menangkapnya di blok *multi-catch*, lalu lengkapi bagian yang sengaja dihilangkan sesuai tabel di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **Hierarki `KasirException` + 4 Subclass Konkret** | **DISEDIAKAN DOSEN** | `StokTidakCukupException`, `BarangTidakLayakJualException`, `PoinTidakCukupException`, & `PembayaranKurangException` lengkap dengan atribut & getter konteks. | Memahami perancangan hierarki *Checked Custom Exception* pembawa data domain. |
| 2 | **Deklarasi `throws` pada `Transaksi` & `PelangganMember`** | **DISEDIAKAN DOSEN** | `tambahItem(...)`, `redeemPoin(...)`, & `prosesPelunasan(...)` melempar exception bisnis alih-alih mengembalikan `false`/`0` diam-diam. | Mempraktikkan pemisahan antara deteksi aturan bisnis (Model) dan penanganan UI (Controller). |
| 3 | **Multi-Catch di `Kasir` + Fondasi `3f10` & `3e20`** | **DISEDIAKAN DOSEN** | `Kasir` menangkap setiap exception secara spesifik sekaligus mempertahankan `try-catch-finally` CSV & DAO `riwayat_transaksi`. | Melihat kolaborasi harmonis *checked exception* dan *unchecked exception* dalam aplikasi utuh. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3F20-01`** | Atribut `satuan_<NPM>` + Ekspansi 10 Barang CSV | Atribut `protected` & Skema CSV | Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (lengkapi overload `"unit"`), simpan ke CSV, lalu perluas *seed* menjadi **10 barang acak** dari Master `BRG01–BRG20`. | `satuan_<NPM>: String` | `getSatuan_<NPM>()` + 10 item di CSV & etalase |
| **`TGS-3F20-02`** | Class `KodeSkuTidakValidException_<NPM>` | `class ... extends KasirException` | Buat subclass exception kelima yang menyimpan `kodeInput`. Lempar exception ini saat scan kode SKU (`[8]`) tidak menemukan kecocokan di etalase, lalu tangkap di `Kasir`. | `kodeInput: String`, `pesan: String` | `getKodeInput()` + pesan `[GALAT-KodeSkuTidakValidException]` |
| **`TGS-3F20-03`** | Method `catatLogGalat_<NPM>(KasirException e)` | Method `Kasir` (`void`) | Tulis jejak error bisnis ke berkas `log_galat_<NPM>.txt` secara *append* (`[01/12/2026 11:00 WIB] NamaKelasException: pesan`) menggunakan `try-catch-finally`, lalu panggil di **setiap blok `catch` `KasirException`** di `Kasir`. | `e: KasirException` | Berkas `log_galat_<NPM>.txt` terisi catatan galat |
| **`TGS-3F20-04`** | Watermarking Biodata & Uji 5 Jenis Exception | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa` ke biodata asli dan buktikan kelima jenis `KasirException` tercetak dan terekam di `log_galat_<NPM>.txt`. | Input pemicu 5 galat | Header, Footer, Struk `.txt`, & `log_galat_<NPM>.txt` |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` dengan biodata asli pada Header Program, Nota `.txt`, dan Footer Program.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Simbol wajib berakhiran `_<NPM>`: `satuan_<NPM>`, `KodeSkuTidakValidException_<NPM>`, `catatLogGalat_<NPM>(...)`, `log_galat_<NPM>.txt`.
- Nama file pengumpulan wajib: `Program_Kasir_3f20_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Wajib** mewariskan `KodeSkuTidakValidException_<NPM>` dari **`KasirException`** (bukan `RuntimeException`).
- **Wajib** menggunakan `throws` pada method domain yang berpotensi melanggar aturan bisnis, dan menangkapnya di `Kasir` (*bukan* menelannya di dalam `Transaksi`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | Keempat subclass `KasirException` dosen (`StokTidakCukup`, `BarangTidakLayakJual`, `PoinTidakCukup`, `PembayaranKurang`) dilempar dan ditangkap bersih? | [ ] |
| 2 | `KodeSkuTidakValidException_<NPM> extends KasirException` terpanggil saat menginput SKU `"BRG99"`? | [ ] |
| 3 | Setiap pelanggaran bisnis terekam otomatis di berkas `log_galat_<NPM>.txt` lewat `catatLogGalat_<NPM>()`? | [ ] |
| 4 | Etalase memuat **10 barang** dengan `satuan_<NPM>`, biodata asli tercetak, dan berkas dinamai `Program_Kasir_3f20_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Custom Exception*** | Kelas exception rancangan pengembang sendiri (`extends Exception`) untuk mewakili pelanggaran aturan bisnis spesifik aplikasi, lengkap dengan atribut konteksnya. |
| 2 | **`throw` vs `throws`** | `throw` adalah kata kerja untuk melempar objek exception di dalam method (`throw new StokTidakCukupException(...)`); `throws` adalah tanda peringatan di kepala method agar pemanggilnya wajib menangani exception tersebut. |
| 3 | ***Multi-Catch / Hierarchical Catch*** | Urutan penangkapan beberapa jenis exception berbeda setelah satu blok `try`, dimulai dari kelas turunan yang paling spesifik menuju kelas induk yang lebih umum. |
| 4 | ***Audit Error Log*** | Berkas catatan kronologis (`log_galat_*.txt`) yang merekam setiap kegagalan bisnis untuk keperluan penelusuran masalah (*troubleshooting*) tanpa mengganggu tampilan struk pembeli. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3F20-01`** | Positive & Exception — `PoinTidakCukup` & `PembayaranKurang` | Pilih `Pak Andi` (`1.200` poin), beli `3x BRG06` (`43.200`) + `2x BRG03` (`33.000`) = `76.200`, Promo `[3]` (`PromoHariRaya` `-10.000` $\rightarrow$ `66.200`), coba redeem `500` lalu `1000`, coba bayar `50000` lalu `70000`. | `500` memicu `PoinTidakCukupException` lalu `1000` diterima (`65.200`); `50000` memicu `PembayaranKurangException` (`kurang Rp 15.200`) lalu `70000` lunas (kembalian `Rp 4.800`, saldo `852 poin`). | [ ] |
| **`TC-3F20-02`** | Positive & Exception — `BarangTidakLayakJual` & `PromoBundling` | Lanjut sesi 2 (`Mba Rina`), coba `4` (`BRG12`), beli `3x BRG15` (`11.475`) + `[8]` `"brg06"` `1x` (`14.400`), Promo `[4]` (`PromoBundling`), bayar `25000`, tutup `0`. | `BRG12` memicu `BarangTidakLayakJualException`; total `Rp 25.875`, `PromoBundling` `-Rp 2.500`, akhir `Rp 23.375`, kembalian `Rp 1.625`, Mba Rina `233 poin`; omset `Rp 88.575`. | [ ] |
| **`TC-3F20-03`** | Negative — `StokTidakCukup` & `KodeSkuTidakValidException_<NPM>` | Uji `TS-DEFENSIVE`: input `abc`, `99`, `Ibu Sari`, `0`, `4`, `8` `"BRG99"`, `1` qty `99`, `1` qty `1` (`14.400`), promo `abc`, `99`, `1`, bayar `-100`, `10000`, `14400`, tutup `0`. | `"BRG99"` memicu `KodeSkuTidakValidException_<NPM>`; qty `99` memicu `StokTidakCukupException` (`stokTersedia = 30`); `10000` memicu `PembayaranKurangException`; omset `Rp 14.400`. | [ ] |
| **`TC-3F20-04`** | Persistence & Error Log | Periksa berkas `log_galat_<NPM>.txt` serta `riwayat_transaksi_3f20.csv` pasca `TC-3F20-01` s.d. `03`. | Seluruh exception bisnis terekam kronologis di `log_galat_<NPM>.txt` sementara transaksi sah tetap tercatat rapi di CSV. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
[GALAT-PoinTidakCukupException] Penukaran minimal 1.000 poin (diminta: 500 poin, saldo Anda: 1.200 poin).
...
[GALAT-PembayaranKurangException] Uang dibayar Rp 50.000 kurang Rp 15.200 dari tagihan Rp 65.200!
...
Total Belanja         : Rp 76.200
Promo (Promo Hari Raya): -Rp 10.000
Redeem Poin (1000 pt) : -Rp 1.000
Total Diskon Faktur   : -Rp 11.000 [Promo Hari Raya + Redeem 1000 poin]
Total Tagihan Akhir   : Rp 65.200
Uang Dibayar          : Rp 70.000
Uang Kembalian        : Rp 4.800
Poin Transaksi Ini    : +652 poin
Status Pelanggan      : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 852 poin]
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3f20` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3f20_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3f20_<NPM>.java`).
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push berkas `.java` ke repositori pribadi `PBO-2026-<NPM>` pada branch **`versi-3f20`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom:** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3f20` + **File (`File`)** nota **`struk_*.txt`** *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

```java
public class UjiCustomException3f20 {
    static class UjiStokKurang extends Exception {
        UjiStokKurang(String msg) { super(msg); }
    }
    static void cekStok(int stok, int beli) throws UjiStokKurang {
        if (beli > stok) throw new UjiStokKurang("Stok hanya " + stok + ", diminta " + beli);
    }
    public static void main(String[] args) {
        try {
            cekStok(5, 10);
        } catch (UjiStokKurang e) {
            System.out.println("[TEST-OK] " + e.getMessage());
        }
    }
}
```
