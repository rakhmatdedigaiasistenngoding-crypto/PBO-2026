# DOKUMEN PANDUAN STUDI & REFERENSI LENGKAP PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: `4a` (`4a1` — Native CSS, Folder `4a/` | Cabang: `4a2` Bootstrap 5 Lokal & `4a3` Tailwind CSS Statis)

---

> [!IMPORTANT]
> **SERI `4a` (`4a1`, `4a2`, `4a3`) DAN SELURUH SERI 4 ADALAH CONTOH REFERENSI UTUH — TIDAK ADA TUGAS WAJIB MAHASISWA!**  
> Seluruh fitur pada Versi `4a1` (folder `4a/`: `index.html`, `styles.css`, `app.js`), termasuk **20 produk Master (`BRG01–BRG20`)**, pencarian *real-time*, filter kategori/status, statistik dashboard FP, keranjang, 4 strategi promo, redeem poin Member, toast error, `localStorage`, dan ekspor nota `.txt` telah **dibangun 100% penuh** oleh pengembang sebagai bonus referensi visual.
>
> **Catatan Penamaan Label (`4a1` = Folder `4a/`):**  
> Agar urutan penomoran tidak membingungkan mahasiswa, versi **Native CSS** diberi label **`4a1`** sejajar dengan **`4a2` (Bootstrap 5 Lokal)** dan **`4a3` (Tailwind CSS Statis)**. Nama folder dan URL tetap dipertahankan **`4a/`** supaya tautan lama & GitHub Pages tidak rusak.
>
> **Cara memanfaatkan modul ini:**
> - **Tidak ada** instruksi *The Missing Code*, tidak ada kode tugas wajib `TGS-*`, tidak ada kewajiban akhiran variabel `_<NPM>`, dan tidak ada kewajiban pengumpulan branch `versi-4a`.
> - Jika Anda ingin berlatih lebih jauh, **bedah arsitektur OOP + FP + MVC di bawah ini**, lalu coba **membuat ulang versi Anda sendiri** (mandiri atau berkelompok dengan GitHub + GitHub Pages)!
>
> **Navigasi Dokumen & 3 Cabang Seri `4a`:**
> - Portal Pemilih Website Seri 4: **[`Program_Kasir_L5/index.html`](../2_Contoh_Program/Program_Kasir_L5/index.html)**
> - **`4a1` — Native CSS (folder `4a/`):** [`index.html`](../2_Contoh_Program/Program_Kasir_L5/4a/index.html) | [`styles.css`](../2_Contoh_Program/Program_Kasir_L5/4a/styles.css) | [`app.js`](../2_Contoh_Program/Program_Kasir_L5/4a/app.js) | [`penjelasan.html` (32 kartu)](../2_Contoh_Program/Program_Kasir_L5/4a/penjelasan.html) | [`README.md`](../2_Contoh_Program/Program_Kasir_L5/4a/README.md)
> - **`4a2` — Bootstrap 5.3.3 Lokal (folder `4a2/`):** [`index.html`](../2_Contoh_Program/Program_Kasir_L5/4a2/index.html) | [`penjelasan.html` (36 kartu)](../2_Contoh_Program/Program_Kasir_L5/4a2/penjelasan.html) | [`README.md`](../2_Contoh_Program/Program_Kasir_L5/4a2/README.md)
> - **`4a3` — Tailwind CSS Statis (folder `4a3/`):** [`index.html`](../2_Contoh_Program/Program_Kasir_L5/4a3/index.html) | [`penjelasan.html` (36 kartu)](../2_Contoh_Program/Program_Kasir_L5/4a3/penjelasan.html) | [`README.md`](../2_Contoh_Program/Program_Kasir_L5/4a3/README.md)
> - Kolaborasi Tim & Deploy Gratis: **[PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md](../PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)**
> - Dasar Teori PBO: [PANDUAN_TRANSISI_MENUJU_PBO.md](./PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Empat Pilar PBO, **Bagian 3 baris 163–258** untuk UML Class Diagram, & **Bagian 8 baris 555–akhir** untuk kamus istilah)*
> - Panduan Setup & GitHub Dasar: [Setup VS Code 9 Bahasa](../PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [GitHub & Branch Seri 3 (PDF)](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
> - Versi Konsol Sebelumnya: [Soal_Program_Kasir_3f20.md](./Soal_Program_Kasir_3f20.md)

---

## 1. Latar Belakang & Tujuan Pembelajaran Versi `4a1`

Setelah sistem kasir konsol Warung Makmur Jaya tuntas di 37 versi (`1a` s.d. `3f20`), banyak mahasiswa bertanya: *"Bagaimana cara menghubungkan kelas-kelas PBO di terminal ke tampilan website HTML/CSS yang sedang saya pelajari?"*

Versi **`4a1`** *(folder `4a/`)* menjawab pertanyaan tersebut dengan cara paling ringan dan ramah pemula: **cukup 3 berkas murni (`index.html`, `styles.css`, `app.js`) yang langsung jalan saat diklik ganda di browser**, tanpa server, tanpa framework rumit, dan tanpa internet. Bahkan lebih keren lagi, Versi `4a1` menggabungkan **tiga konsep industri sekaligus**: **OOP**, ***Functional Programming (FP)***, dan ***Client-Side MVC***.

---

## 2. Arsitektur & Fitur Lengkap yang Sudah Dibangun

1. **Tampilan Web Responsif (`index.html` + `styles.css`) — Lapisan *View*:**
   - Header identitas + tombol **Peta OOP vs FP** + tombol **Reset Data Demo** (dengan konfirmasi bar inline, bebas `alert()`/`confirm()`).
   - **4 Kartu Dashboard Statistik** (jumlah produk & stok, rincian layak/diskon/tidak layak, **Potensi Hemat Promo `Rp 20.700`** yaitu total hemat bila membeli 1 unit dari tiap 7 produk diskon: `BRG04` `2.400`, `BRG05` `5.600`, `BRG06` `3.600`, `BRG08` `2.500`, `BRG14` `3.000`, `BRG15` `675`, `BRG18` `2.925`, & omset shift `localStorage`) — masing-masing dilengkapi **ikon hint `?` hover/tap** dengan rincian dinamis!
   - **Sakelar `Mode Belajar: ON / OFF` & Halaman [`penjelasan.html`](../2_Contoh_Program/Program_Kasir_L5/4a/penjelasan.html)** *(opsional tambahan, BUKAN bagian wajib aplikasi kasir asli!)* — saat `ON`, chip nama fungsi (dengan hint hover/tap) dan panel **`Peta Paradigma Kode`** (default *minimized* + **bilah pencarian melayang *sticky*** + highlight `<mark>` + navigasi `Sebelumnya`/`Berikutnya` + tautan ke `penjelasan.html#<id>`) membantu mahasiswa memahami arsitektur; saat `OFF`, layar kasir tampil bersih seperti aplikasi toko sungguhan.
   - **Panel Pencarian & Filter *Real-Time*** (cari kode/nama/kategori + dropdown **7 kategori** + dropdown **status jual** + tombol **Reset Filter**).
   - **Etalase 20 Kartu Produk (`BRG01–BRG20`) dengan Scroll Mandiri** — dilengkapi **gambar vektor offline tiap produk (`assets/products/BRG01.svg`–`BRG20.svg`)**, badge subclass (`BarangKonsumsi`/`BarangRumahTangga`), badge status (`LAYAK`/`DISKON 20%`/`DISKON 15%`/`TIDAK LAYAK`), harga coret diskon, `satuan`, `stok`, & info tanggal kedaluwarsa/kemasan. Area produk memiliki **scroll vertikal sendiri yang otomatis aktif saat di-hover (tanpa perlu klik)** dan **tingginya selalu mengikuti panel `Kasir & Keranjang`** di kanannya (`> 1080px`, `.product-grid:empty` mencegah overlay pada pesan pencarian kosong).
   - **Panel Kasir & Keranjang Sticky** (`PLG-05` **`Umum (Tanpa Nama)`** `Reguler` **di urutan teratas & terpilih default**, `PLG-01` s.d. `PLG-04` **Bu Dewi `12.500 poin`**, auto-migrasi `localStorage` tanpa menghapus saldo lama; **nomor urut item `1, 2, 3`** di daftar belanja; kontrol `-`/`+`/hapus; 4 `StrategiPromo`; `#redeemInput` mulai kosong ber-placeholder `0 (min. 1.000)` + tombol **Pakai Maks** ber-toast spesifik; `#bayarInput` berformat pemisah ribuan `101.000` + nominal cepat `Uang Pas` / `50 rb` / `75 rb` / `100 rb`; **`Estimasi Kembalian` / `Uang Tunai Kurang` *live*** di kotak ringkasan; tombol **Bayar & Simpan Transaksi**).
   - **Tema Identitas Universitas Teknokrat Indonesia** (Merah Crimson `#A6192E` & Emas `#EAB308`), **`Pratinjau Nota Resmi` kosong di awal** (tampil setelah bayar atau klik **`Lihat`** di riwayat; teks kosong 3 baris bebas scroll horizontal, tombol **Unduh Nota `.txt`** & **Cetak Struk** nonaktif saat kosong, `@media print` khusus nota saja), **`Riwayat Transaksi` `localStorage` 7 kolom** (`No. | No. Nota | Waktu | Pelanggan | Promo | Total Akhir | Aksi` — **hanya tombol `Lihat`**, unduh `.txt` terpusat di panel nota) lengkap **Filter Waktu (`Semua Waktu`, `Hari Ini`, `Minggu Ini`, `Bulan Ini`, `Periode` tanggal awal–akhir + timestamp *real-time* `WIB` pada checkout UI)**, hover wheel scroll otomatis di seluruh area panel, **Toast Notification**, dan tombol melayang **`#btnBackToTop`** (`.no-print`).
2. **Mesin OOP + FP + Repository (`app.js`) — Lapisan *Model* & *Controller*:**
   - Seluruh pilar PBO Seri 3 (abstraksi `new.target`, enkapsulasi `#private`, pewarisan `extends`/`super`, polimorfisme `@override`, *Strategy Pattern* `StrategiPromo`, *Custom Error* `KasirError` + 4 subclass, *Repository Pattern* `StorageRepository`).
   - Seluruh operasi baca/filter/statistik memakai ***pure functions* FP** (`.map()`, `.filter()`, `.reduce()`, `.reduceRight()`, `[...copy]`) tanpa memodifikasi array katalog asli.
   - Keamanan dasar UI: seluruh teks dinamis di-escape dengan `escapeHtml()` sebelum dirender ke DOM.

---

## 3. Peta Jalan Seri 4 & Keterkaitan `4a` ↔ `4b1` / `4b2` / `4b3` ↔ `4c`

Seluruh huruf Seri 4 berstatus **contoh referensi utuh (*full working demo*) tanpa tugas wajib mahasiswa** (Desktop GUI di-skip sesuai arahan dosen):

| Versi | Fokus & Arsitektur | Bahasa / Stack | Penyimpanan & Hosting | Keterkaitan |
| :---: | :--- | :--- | :--- | :--- |
| 🎯 **`4a1`** *(folder `4a/`, Modul Ini)* | Web Frontend Murni — **Native / Vanilla CSS** (*Client-Side MVC*: **OOP + FP**) | `HTML5 + CSS3 + ES6+ JS` | `localStorage` (`wmj_v4a_*`) • **GitHub Pages gratis** / Offline | Fondasi UI & model domain sebelum dipindah ke framework/server |
| **`4a2`** *(folder `4a2/`)* | Web Frontend — **Bootstrap 5.3.3 Lokal** (*Component-Based*) | `HTML5 + Bootstrap 5 + ES6+ JS` | `localStorage` (`wmj_v4a2_*`) • **GitHub Pages gratis** / Offline | *Engine* `app.js` identik dengan `4a1`; hanya lapisan *View* yang berganti |
| **`4a3`** *(folder `4a3/`)* | Web Frontend — **Tailwind CSS Statis** (*Utility-First*) | `HTML5 + Tailwind Statis + ES6+ JS` | `localStorage` (`wmj_v4a3_*`) • **GitHub Pages gratis** / Offline | *Engine* `app.js` identik dengan `4a1`; hanya lapisan *View* yang berganti |
| **`4b1`** | Web Fullstack (*Split MVC*: REST API Server) | **PHP Native** + PDO | **SQLite** • `localhost` / hosting PHP | Memakai **kontrak API & Frontend yang sama** dengan `4b2` & `4b3` |
| **`4b2`** | Web Fullstack (*Split MVC*: REST API Server) | **Python (Flask)** + `sqlite3` | **SQLite** • `localhost` / server Python | Memakai **kontrak API & Frontend yang sama** dengan `4b1` & `4b3` |
| **`4b3`** | Web Fullstack (*Split MVC*: REST API Server) | **JavaScript (Node.js)** | **SQLite** • `localhost` / server Node | Memakai **kontrak API & Frontend yang sama** dengan `4b1` & `4b2` |
| **`4c`** | Mobile / Cross-Platform *(Desktop GUI di-skip)* | Sedang dipilih (Kotlin Compose / Flutter / React Native / PWA) | Penyimpanan lokal / REST API | Penutup ekosistem aplikasi visual |

**Mengapa `4b` dipecah menjadi `4b1`, `4b2`, dan `4b3` yang saling berkaitan?**  
Agar mahasiswa melihat **konsep penting industri**: 1 antarmuka web (*Frontend*) tidak terikat pada 1 bahasa server! Selama kontrak JSON API (`GET /api/barang`, `GET /api/pelanggan`, `POST /api/transaksi`, `GET /api/riwayat`, `POST /api/reset`) dan skema tabel SQLite sama, frontend yang sama persis dapat dilayani oleh backend **PHP (`4b1`)**, **Python Flask (`4b2`)**, maupun **Node.js (`4b3`)**.

---

## 4. Bedah Tegas & Detail: Bagian Mana OOP, Mana *Functional Programming*, Mana MVC (Beserta Nomor Baris Aktual!)

> Seluruh nomor baris di bawah ini **dipindai otomatis secara deterministik** langsung dari berkas `2_Contoh_Program/Program_Kasir_L5/4a/app.js` (`2709` baris), `index.html` (`506` baris), dan `styles.css` (`1940` baris).

### A. Mengapa Harus Menggabungkan OOP + *Functional Programming*? (Analogi Sederhana)

- **OOP = Benda & Pegawai Toko yang Keadaannya Berubah:** `Barang` punya stok yang berkurang setelah dibeli; `PelangganMember` punya saldo poin yang bertambah/berkurang; `Transaksi` punya daftar belanja yang terkunci setelah lunas. Semua hal yang punya *identitas & state berubah* paling aman dikawal **OOP (enkapsulasi + validasi + custom error)**.
- ***Functional Programming* (FP) = Mesin Saring & Kalkulator Bersih:** Saat kamu mengetik `"galon"` di kotak cari, memfilter kategori `"Sembako"`, atau menghitung total potensi hemat di dashboard, kamu **tidak boleh merusak data rak asli**. Fungsi murni (`.filter()`, `.map()`, `.reduce()`, `[...copy]`) bekerja seperti mesin fotokopi: menerima data, mengeluarkan hasil baru, dan membiarkan array asli tetap utuh (*immutability*).

### B. Tabel Pemetaan Teori → Implementasi & Nomor Baris

### Tabel 1 — Implementasi **OOP (*Object-Oriented Programming*)** di `../2_Contoh_Program/Program_Kasir_L5/4a/app.js`

| Pilar / Konsep Teori | Lokasi Kode (`../2_Contoh_Program/Program_Kasir_L5/4a/app.js`) | Implementasi Nyata di Versi `4a1` | **Kenapa** Memakai OOP di Bagian Ini? |
| :--- | :--- | :--- | :--- |
| **Abstraksi & Guard Kelas Abstrak** | Baris `515–545`, `617–684`, `803–822` | `Diskonable` (*duck-typed* di `Barang` karena JS tanpa *multiple inheritance*), `Cetakable`, `StrategiPromo`, `Barang`, `Pelanggan` memakai `if (new.target === ...)` | Mencegah objek setengah jadi (`new Barang()`) dan memaksa setiap subclass memenuhi kontrak bisnis yang sama. |
| **Enkapsulasi (*Private / Protected Field* & Validasi)** | Baris `617–789`, `834–896`, `939–1205` | Field privat ES2022 `#tanggalKadaluarsa`, `#kondisiKemasan`, `#poin`, `#daftarItem`; konvensi protected `_stok` + `setStok()`/`setKondisiKemasan()`/`redeemPoin()` | Melindungi data penting agar stok atau poin tidak pernah menjadi minus atau diubah sembarangan dari UI. |
| **Pewarisan (*Inheritance* & `super`)** | Baris `686–789`, `824–896`, `444–502` | `BarangKonsumsi`/`BarangRumahTangga extends Barang`; `PelangganReguler`/`PelangganMember extends Pelanggan`; 4 error `extends KasirError` | Menghindari duplikasi atribut/method umum (kode, nama, harga, stok) sambil memisahkan aturan spesifik tiap jenis. |
| **Polimorfisme & *Dynamic Dispatch*** | Baris `686–789` & `547–597` | Override `isLayakJual()`, `hitungHargaJual()`, `getLabelStatusJual()`, `hitungPotonganPromo()`, `hitungPoinBaru()` | Controller cukup memanggil `b.hitungHargaJual()` atau `promo.hitungPotonganPromo()` tanpa rantai `if-else` panjang. |
| ***Strategy Pattern* (Promo)** | Baris `535–597` | `PromoNormal`, `PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling` | Menambah promo baru cukup membuat 1 subclass `StrategiPromo` baru tanpa membongkar logika `Transaksi`. |
| ***Custom Exception Hierarchy*** | Baris `437–502` | `KasirError` → `StokTidakCukupError`, `BarangTidakLayakJualError`, `PoinTidakCukupError`, `PembayaranKurangError` | Membawa konteks angka domain (sisa stok, saldo poin, kekurangan bayar) agar toast UI informatif & tidak crash. |
| **Agregasi & Transaksi Atomik** | Baris `909–1264` | `Transaksi` mengagregasi `ItemBelanja[]`; `prosesPelunasan()` memvalidasi semua syarat dulu sebelum mutasi stok/poin | Mencegah *bug* fatal di mana stok telanjur terpotong padahal pembayaran masih kurang. |
| ***Repository Pattern* (`localStorage`)** | Baris `1303–1421` | `StorageRepository` (`muatState`, `simpanState`, `resetState`, `try-catch-finally`, fallback in-memory) | Menutup detail penyimpanan browser di 1 tempat — inilah lapisan yang kelak diganti SQLite di `4b1`–`4b3`. |

### Tabel 2 — Implementasi ***Functional Programming (FP)*** di `../2_Contoh_Program/Program_Kasir_L5/4a/app.js`

| Konsep Teori FP | Lokasi Kode (`../2_Contoh_Program/Program_Kasir_L5/4a/app.js`) | Fungsi & Operator Utama | **Kenapa** Memakai FP (Bukan Loop Imperatif)? |
| :--- | :--- | :--- | :--- |
| **Pure Formatter & Parser (Tanpa Efek Samping)** | Baris `212–240` | `formatAngkaRibuan` (`.reduceRight()`), `formatRupiah`, `parseAngkaBulatFP` | Input/teks angka sama selalu menghasilkan keluaran sama (`"101.000"` ↔ `101000`) tanpa menyentuh state global. |
| **Transformasi & Deduplikasi (`.map()` + `Set`)** | Baris `243`, `320–326` | `daftarKategoriUnikFP`, `buatDaftarLabelPromoFP` | Menghasilkan daftar 7 kategori dropdown & opsi promo otomatis dari data tanpa *hardcode* manual. |
| **Penyaringan Tanpa Mutasi (`.filter()`)** | Baris `247–278` | `filterBerdasarkanKategoriFP`, `filterBarangTersediaFP` (pipeline cari + kategori + status) | Saat pengguna mengetik `"galon"` lalu mengosongkannya, seluruh 20 barang asli tetap utuh tidak terhapus. |
| **Agregasi `.filter()` + `.reduce()`** | Baris `280–306` | `hitungTotalPotensiHematFP`, `hitungRingkasanKatalogFP`, `hitungTotalBelanjaFP` | Menghitung statistik dashboard & total keranjang dalam ekspresi ringkas tanpa variabel akumulator global. |
| **Akumulator *Immutable* (`.reduce()` + spread)** | Baris `308–318` | `agregasiQtyPerSkuFP` (`{ ...acc, [kode]: ... }`) | Menggabungkan kuantitas SKU lintas baris untuk `PromoBundling` tanpa memodifikasi objek sebelumnya. |
| **Pengurutan Non-Mutatif (`[...arr].sort()`)** | Baris `329–422` | `urutkanRiwayatTerbaruFP`, `hitungOmsetShiftFP` | `.sort()` bawaan JS memutasi array asli; menyalin dulu dengan `[...riwayat]` menjaga riwayat sumber tetap aman. |
| **Hibrida OOP + FP dalam Method** | Baris `554–570`, `582–597` | `PromoJumatBerkah.hitungPotonganPromo()` & `PromoBundling.hitungPotonganPromo()` | Pembungkus strateginya **OOP** (*Strategy Pattern*), kalkulasi internalnya **FP** (`.filter().reduce()`). |

### Tabel 3 — Implementasi **Arsitektur *Client-Side MVC*** Lintas 3 Berkas

| Lapisan MVC | Berkas & Baris Presisi | Komponen Utama | Peran & Transisi ke Versi `4b1`–`4b3` |
| :--- | :--- | :--- | :--- |
| **Model** *(Data, OOP, FP, Storage)* | `../2_Contoh_Program/Program_Kasir_L5/4a/app.js` baris `66–1423` | `KATALOG_MASTER_20_DATA`, Pure FP, `KasirError`, `StrategiPromo`, `Barang`, `Pelanggan`, `Transaksi`, `StorageRepository` | Seluruh aturan bisnis & data. Di `4b1`–`4b3`, lapisan ini pindah ke server (PHP / Python Flask / Node.js) + SQLite. |
| **View** *(Tampilan Semantik & CSS)* | `../2_Contoh_Program/Program_Kasir_L5/4a/index.html` baris `15–501`; `../2_Contoh_Program/Program_Kasir_L5/4a/styles.css` baris `7–54`, `1809–1839`, `1842–1940` | Header identitas, 4 kartu statistik, bar filter/cari, grid 20 barang, panel kasir, struk, riwayat, peta teori, `@media print`, & `#btnBackToTop` | Murni struktur & tampilan responsif tanpa logika perhitungan harga. |
| **Controller** *(Event DOM & Orkestrasi)* | `../2_Contoh_Program/Program_Kasir_L5/4a/app.js` baris `1431–2609` (termasuk `downloadReceiptTxt` baris `2587–2599`, toast baris `2601–2608`, back-to-top baris `1795–1806`) | `KasirWebController`, `escapeHtml()` anti-XSS, delegasi klik etalase/keranjang, toast, unduh `.txt`, cetak struk | Menghubungkan aksi klik pengguna ke **Model**, lalu memperbarui **View**. Di `4b1`–`4b3`, menjadi router REST API + `fetch()`. |

### C. Diagram Alir Interaksi Web *Client-Side MVC + OOP + FP* (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI: Klik ganda index.html / Buka GitHub Pages"]) --> Prep{{"StorageRepository.muatState() dari localStorage (Auto-Seed 20 Barang)"}}
    Prep --> Render[/"Render Dashboard, Dropdown 7 Kategori, & Etalase via Pure FP"/]
    Render --> Aksi{"Aksi Pengguna?"}
    Aksi -- "Cari / Filter Kategori / Status" --> FilterFP["filterBarangTersediaFP() (.filter berantai, tanpa mutasi)"]
    FilterFP --> Render
    Aksi -- "Klik + Tambah / Uji Tolak" --> TryAdd{"try: trx.tambahItem(barang, qty)"}
    TryAdd -- "BarangTidakLayakJualError / StokTidakCukupError" --> Toast["Toast Error Ramah (tanpa alert / crash)"]
    Toast --> Render
    TryAdd -- "Valid" --> CalcFP["hitungTotalBelanjaFP() (.map + .reduce)"]
    CalcFP --> Render
    Aksi -- "Klik Bayar & Simpan" --> TryPay{"try: prosesPelunasan(bayar, redeem)"}
    TryPay -- "PoinTidakCukupError / PembayaranKurangError" --> Toast
    TryPay -- "Lunas (Validasi Lulus -> Mutasi Stok & Poin)" --> SaveLS["Simpan ke localStorage & Tampilkan Struk"]
    SaveLS --> Unduh[/"Opsional: Unduh struk_TRX261201-XXX.txt atau Cetak"/]
    Unduh --> Selesai(["SELESAI: Data Aman Saat Refresh (F5)"])
```

### D. Diagram Kelas *Model OOP* Versi `4a1`

```mermaid
classDiagram
    class KasirError { +name; +message }
    class StokTidakCukupError { -kodeBarang; -diminta; -stokTersedia }
    class BarangTidakLayakJualError { -kodeBarang; -statusKelayakan }
    class PoinTidakCukupError { -poinDiminta; -saldoTersedia }
    class PembayaranKurangError { -tagihanAkhir; -uangDibayar; +getKekurangan() }
    KasirError <|-- StokTidakCukupError
    KasirError <|-- BarangTidakLayakJualError
    KasirError <|-- PoinTidakCukupError
    KasirError <|-- PembayaranKurangError

    class Barang { <<abstract>> #kode; #nama; #kategori; #harga; #stok; #satuan; +isLayakJual()*; +hitungHargaJual()* }
    class BarangKonsumsi { -tanggalKadaluarsa; +hitungSisaHari(); +isLayakJual(); +hitungHargaJual() }
    class BarangRumahTangga { -kondisiKemasan; +isLayakJual(); +hitungHargaJual() }
    Barang <|-- BarangKonsumsi
    Barang <|-- BarangRumahTangga

    class Pelanggan { <<abstract>> #idPelanggan; #namaPelanggan; +hitungPoinBaru()*; +prosesPoinBelanja()* }
    class PelangganReguler
    class PelangganMember { -noMember; -poin; +redeemPoin() }
    Pelanggan <|-- PelangganReguler
    Pelanggan <|-- PelangganMember

    class StrategiPromo { <<abstract>> +hitungPotonganPromo()* }
    StrategiPromo <|-- PromoNormal
    StrategiPromo <|-- PromoJumatBerkah
    StrategiPromo <|-- PromoHariRaya
    StrategiPromo <|-- PromoBundling

    class Transaksi { -daftarItem; -strategiPromo; +tambahItem(); +prosesPelunasan(); +buildStrukTeks() }
    class StorageRepository { +muatState(); +simpanState(); +resetState() }
    class KasirWebController { +showToast() }
    KasirWebController --> StorageRepository
    KasirWebController --> Transaksi
    Transaksi o-- ItemBelanja
    Transaksi --> Pelanggan
    Transaksi --> StrategiPromo
    ItemBelanja --> Barang
```

---

## 5. Daftar Lengkap 20 Produk Master (`BRG01–BRG20`) — Tanggal Shift `01-12-2026`

Sebaran: **`20` produk** | **`7` kategori** | **`780` total stok** | **`11` `LAYAK`** | **`7` `DISKON`** | **`2` `TIDAK LAYAK`** | Total potensi hemat (1 unit/produk layak): **`Rp 20.700`**.

| No | Kode | Nama Produk | Kategori | Subclass | Satuan | Stok | Harga Normal | Harga Jual | Status | Info Khusus |
| :-: | :---: | :--- | :--- | :--- | :--- | :-: | :---: | :---: | :---: | :--- |
| 1 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | `BarangKonsumsi` | Karung | 25 | Rp 68.000 | Rp 68.000 | `LAYAK` | Exp: 20-08-2027 |
| 2 | `BRG02` | Minyak Goreng Sawit 2 L | Sembako | `BarangKonsumsi` | Pouch | 30 | Rp 34.000 | Rp 34.000 | `LAYAK` | Exp: 15-09-2027 |
| 3 | `BRG03` | Gula Pasir Kristal Putih 1 kg | Sembako | `BarangKonsumsi` | Bungkus | 40 | Rp 16.500 | Rp 16.500 | `LAYAK` | Exp: 30-11-2027 |
| 4 | `BRG04` | Tepung Terigu Serbaguna 1 kg | Sembako | `BarangKonsumsi` | Bungkus | 35 | Rp 12.000 | Rp 9.600 | `DISKON 20%` | Exp: 12-12-2026 (11 hr) |
| 5 | `BRG05` | Telur Ayam Broiler Negeri 1 kg | Sembako | `BarangKonsumsi` | Karpet | 50 | Rp 28.000 | Rp 22.400 | `DISKON 20%` | Exp: 10-12-2026 (9 hr) |
| 6 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | `BarangKonsumsi` | Bungkus | 30 | Rp 18.000 | Rp 14.400 | `DISKON 20%` | Exp: 08-12-2026 (7 hr) |
| 7 | `BRG07` | Teh Celup Melati Kotak 25s | Minuman | `BarangKonsumsi` | Kotak | 50 | Rp 7.500 | Rp 7.500 | `LAYAK` | Exp: 15-06-2027 |
| 8 | `BRG08` | Susu Kental Manis Putih 370 g | Minuman | `BarangKonsumsi` | Kaleng | 45 | Rp 12.500 | Rp 10.000 | `DISKON 20%` | Exp: 14-12-2026 (13 hr) |
| 9 | `BRG09` | Air Mineral Galon 19 L | Minuman | `BarangKonsumsi` | Galon | 20 | Rp 20.000 | Rp 20.000 | `LAYAK` | Exp: 15-10-2027 |
| 10 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | Minuman | `BarangKonsumsi` | Botol | 25 | Rp 22.000 | Rp 22.000 | `LAYAK` | Exp: 20-05-2027 |
| 11 | `BRG11` | Biskuit Kelapa Kaleng 450 g | Makanan Ringan | `BarangKonsumsi` | Kaleng | 20 | Rp 25.000 | Rp 25.000 | `LAYAK` | Exp: 01-03-2027 |
| 12 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | `BarangKonsumsi` | Bungkus | 100 | Rp 3.500 | Rp 3.500 | `TIDAK LAYAK` | Exp: 20-11-2026 (Lewat!) |
| 13 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | `BarangKonsumsi` | Botol | 30 | Rp 21.000 | Rp 21.000 | `LAYAK` | Exp: 10-04-2027 |
| 14 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | Bumbu Dapur | `BarangKonsumsi` | Botol | 35 | Rp 15.000 | Rp 12.000 | `DISKON 20%` | Exp: 11-12-2026 (10 hr) |
| 15 | `BRG15` | Sabun Mandi Batang 85 g | Perlengkapan Mandi | `BarangRumahTangga` | Batang | 70 | Rp 4.500 | Rp 3.825 | `DISKON 15%` | Kemasan: RUSAK_RINGAN |
| 16 | `BRG16` | Sampo Rambut Anti Ketombe Botol 160 ml | Perlengkapan Mandi | `BarangRumahTangga` | Botol | 25 | Rp 24.000 | Rp 24.000 | `TIDAK LAYAK` | Kemasan: RUSAK_BERAT |
| 17 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | `BarangRumahTangga` | Tube | 40 | Rp 13.500 | Rp 13.500 | `LAYAK` | Kemasan: BAIK |
| 18 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | Perlengkapan Rumah | `BarangRumahTangga` | Bungkus | 35 | Rp 19.500 | Rp 16.575 | `DISKON 15%` | Kemasan: RUSAK_RINGAN |
| 19 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah | `BarangRumahTangga` | Pouch | 45 | Rp 14.000 | Rp 14.000 | `LAYAK` | Kemasan: BAIK |
| 20 | `BRG20` | Pembersih Lantai Karbol Wangi Pouch 780 ml | Perlengkapan Rumah | `BarangRumahTangga` | Pouch | 30 | Rp 13.000 | Rp 13.000 | `LAYAK` | Kemasan: BAIK |

> *Pelanggan seed:* `PLG-05` **Umum (Tanpa Nama)** (`Reguler`, *walk-in*, **default teratas**), `PLG-01` **Ibu Sari** (`Reguler`), `PLG-02` **Pak Andi** (`Member`, `MBR-2026-01`, saldo awal `1.200 poin`), `PLG-03` **Mba Rina** (`Member`, `MBR-2026-02`, saldo awal `0 poin`), `PLG-04` **Bu Dewi** (`Member`, `MBR-2026-03`, saldo awal `12.500 poin`).

---

## 6. Panduan Eksplorasi Opsional & Kolaborasi GitHub + GitHub Pages

Bagian ini bersifat **opsional** (pengganti *The Missing Code* — tidak ada kewajiban pengumpulan tugas untuk Seri 4):

| No | Aktivitas Eksplorasi Mandiri / Tim | Detail Singkat |
| :-: | :--- | :--- |
| 1 | **Bedah Kode per Paradigma** | Buka `app.js` di VS Code, lipat semua `// region`, lalu buka satu per satu mulai `region 2` (FP) vs `region 5` (OOP). |
| 2 | **Uji Mutasi vs *Immutability*** | Di DevTools Console (`F12`), panggil `filterBarangTersediaFP` dan pastikan array katalog tetap 20 item. |
| 3 | **Buat Repo Tim & Undang Dosen** | Buat repo **`Public`** di GitHub, undang teman satu tim **dan dosen `rakhmatdedigaiasistenngoding-crypto`** sebagai Collaborator. |
| 4 | **Bagi Tugas & Hindari Konflik** | Bagi kerja berdasarkan lapisan MVC/region, selalu `git pull origin main` sebelum ngoding, kerjakan di branch `fitur/...`, lalu **Pull Request** sebelum merge. |
| 5 | **Tayangkan Gratis di GitHub Pages** | Karena `4a` tanpa backend, aktifkan **Settings → Pages → `main` / `(root)`** untuk mendapatkan tautan live HTTPS `https://<username>.github.io/<repo>/`. |

👉 **Ikuti panduan lengkap langkah demi langkah di [PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md](../PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)** *(mencakup pembuatan repo, pembagian tim 3–5 orang, anti-bentrok, cara mengatasi merge conflict, troubleshooting GitHub Pages, dan cheat sheet perintah Git).*

---

## 7. Glosarium Istilah IT Baru di Versi `4a1`

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Functional Programming (FP)*** | Gaya pemrograman yang mengolah data lewat fungsi murni (`.map()`, `.filter()`, `.reduce()`) tanpa mengubah data sumber aslinya. |
| 2 | ***Pure Function & Immutability*** | Fungsi yang selalu mengembalikan hasil sama untuk input sama tanpa efek samping; data asli tidak diubah (*immutable*). |
| 3 | ***Client-Side MVC*** | Pola pemisahan **Model** (OOP/FP/Storage), **View** (`index.html`/`styles.css`), dan **Controller** (event DOM) yang seluruhnya berjalan di browser. |
| 4 | **`localStorage`** | Penyimpanan permanen kunci–nilai bawaan browser (bertahan saat halaman di-*refresh* atau browser ditutup) dalam format teks JSON. |
| 5 | ***XSS Escaping* (`escapeHtml`)** | Menetralkan karakter HTML berbahaya (`<`, `>`, `&`, `"`) agar teks dinamis tidak bisa menyisipkan skrip jahat saat ditampilkan via `innerHTML`. |
| 6 | ***GitHub Pages*** | Layanan hosting gratis dari GitHub untuk website statis (HTML/CSS/JS tanpa backend server) langsung dari branch repository. |
| 7 | ***Merge Conflict*** | Kondisi saat dua anggota tim mengubah baris yang sama di Git sehingga Anda perlu memilih/menggabungkan perubahan mana yang dipertahankan. |
| 8 | ***Sticky Control Bar & Hover Wheel Scroll*** | Panel navigasi/pencarian yang tetap menempel di layar saat menggulir (`position: sticky`), serta gulir roda mouse yang langsung aktif begitu kursor berada di atas panel tanpa perlu diklik dulu. |
| 9 | ***Date Range Filter* (`PERIODE`)** | Penyaringan riwayat berdasarkan rentang tanggal inklusif (`Tanggal Awal` s.d. `Tanggal Akhir`) memakai fungsi murni FP tanpa memodifikasi data asli di `localStorage`. |

---

## 8. Skenario Uji Coba Mandiri (Blackbox Testing Suite)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Cek |
| :---: | :--- | :--- | :--- | :-: |
| **`TC-4A-01`** | Positive — `PromoHariRaya` & Redeem Poin | Pilih `Pak Andi` (`1.200` poin). Tambah `2x BRG05` (`44.800`) + `1x BRG09` (`20.000`) + `1x BRG18` (`16.575`) = `Rp 81.375`. Pilih `Promo Hari Raya` (`-Rp 10.000`). Isi redeem `1000`. Bayar `Rp 75.000` → **Bayar & Simpan**. | Tagihan akhir **`Rp 70.375`**, kembalian **`Rp 4.625`**, poin **`+703`** (saldo Pak Andi **`903 poin`**), stok `BRG05=48`, `BRG09=19`, `BRG18=34`; nota `TRX261201-001` tampil & bisa diunduh `.txt`. | [ ] |
| **`TC-4A-02`** | Positive & Error — `BRG16` & `PromoBundling` | Pilih `Mba Rina` (`0` poin). Klik **Uji Tolak** pada `BRG16` (`RUSAK_BERAT`), lalu tambah `3x BRG18` (`Rp 49.725`), pilih `Promo Bundling` (`-Rp 2.500`), bayar `Rp 50.000`. | Muncul toast **`BarangTidakLayakJualError`** (tidak crash). Sesi 2 akhir **`Rp 47.225`**, kembalian **`Rp 2.775`**, saldo Mba Rina **`472 poin`**; total omset **`Rp 117.600`**. | [ ] |
| **`TC-4A-03`** | Functional — Pencarian, Kategori, & *Immutability* | Ketik `"galon"` → lalu ganti kategori `"Perlengkapan Rumah"` → lalu klik **Reset Filter**. | Saat cari `"galon"` tampil `1 / 20` (`BRG09`); saat filter `"Perlengkapan Rumah"` tampil `3 / 20` (`BRG18`, `BRG19`, `BRG20`); setelah reset kembali **`20 / 20` utuh**. | [ ] |
| **`TC-4A-04`** | Error Handling & Persistence `localStorage` | Coba tolak `BRG12` (kedaluwarsa), beli `99x BRG09`, redeem `500` poin, bayar `Rp 10.000`, lalu **refresh halaman (`F5`)**. | Muncul toast `BarangTidakLayakJualError`, `StokTidakCukupError`, `PoinTidakCukupError`, `PembayaranKurangError`. Setelah `F5`, stok (`BRG05=48`, `BRG18=31`, `BRG09=19`), poin member, dan `2` transaksi tetap tersimpan. | [ ] |
| **`TC-4A-05`** | UI — Tombol `#btnBackToTop`, Cetak, & Reset Demo | Gulir halaman ke bawah `> 160px`, klik tombol panah `↑` di kanan bawah, klik **Cetak Struk** (lihat *Print Preview*), lalu uji **Reset Data Demo**. | Tombol `↑` muncul & menggulir halus ke atas; di *Print Preview* hanya nota yang tampil (tombol `↑` ikut tersembunyi); setelah **Ya, Reset Sekarang**, seluruh 20 stok, poin, & riwayat kembali awal (`Pratinjau Nota Resmi` kosong). | [ ] |
| **`TC-4A-06`** | UX Final — Default `Umum`, Kembalian *Live*, Scroll, & Filter Waktu | Buka/refresh halaman (`F5`); cek dropdown pelanggan, tambah `BRG02` & ketik bayar `30.000` lalu `20.000`; arahkan kursor ke etalase & gulir roda mouse tanpa klik; buka filter **`Periode (Tanggal)`** pada Riwayat Transaksi; klik **`Lihat`** lalu cek bilah cari *sticky* di `penjelasan.html`. | `Umum (Tanpa Nama) [Reguler]` terpilih default di atas; nota awal kosong & tombol `.txt`/Cetak nonaktif; item keranjang bernomor `1`; **`Estimasi Kembalian`** hijau / **`Uang Tunai Kurang`** merah langsung berubah; etalase menggulir sendiri (tinggi sejajar panel kasir); riwayat 7 kolom (tanpa tombol `.txt` per baris) terfilter akurat sesuai rentang tanggal; pencarian di `penjelasan.html` tetap melayang saat lompat kecocokan. | [ ] |

---

## 9. Contoh Target Output Nota `.txt` (`TRX261201-001`)

```text
==================================================================================
                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN
       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
==================================================================================
No. Transaksi         : TRX261201-001
Waktu Transaksi       : 01/12/2026 11:00 WIB
Kasir / Engine        : Web Versi 4a (OOP ES6+ Class + Functional Programming)
Pengembang Referensi  : Rakhmat Dedi G
Pelanggan             : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 903 poin]
----------------------------------------------------------------------------------
Nama Barang                                 | Qty | Harga        | Subtotal
----------------------------------------------------------------------------------
Telur Ayam Broiler Negeri 1 kg              |   2 | Rp    22.400 | Rp     44.800
   [Info Konsumsi | Exp: 10-12-2026] | Satuan: Karpet
Air Mineral Galon 19 L                      |   1 | Rp    20.000 | Rp     20.000
   [Info Konsumsi | Exp: 15-10-2027] | Satuan: Galon
Deterjen Bubuk Konsentrat 800 g             |   1 | Rp    16.575 | Rp     16.575
   [Info Rumah Tangga | Kemasan: RUSAK_RINGAN] | Satuan: Bungkus
----------------------------------------------------------------------------------
Total Sebelum Promo   :        Rp 81.375
Strategi Promo        : Promo Hari Raya
Potongan Promo        :       -Rp 10.000
Redeem Poin (1.000)   :        -Rp 1.000
Total Diskon Trx      :       -Rp 11.000
TOTAL TAGIHAN AKHIR   :        Rp 70.375
Uang Tunai Dibayar    :        Rp 75.000
Kembalian             :         Rp 4.625
Poin Didapat / Saldo  : +703 poin / 903 poin
==================================================================================
         Terima kasih telah berbelanja di Warung Makmur Jaya!
    (Referensi PBO 2026 Versi 4a — OOP Class + Functional Programming)
==================================================================================
```

---

## 10. Ringkasan Publikasi & Eksplorasi Tim

- Tidak ada tenggat/kewajiban unggah tugas untuk Versi `4a1`.
- Untuk latihan proyek tim & portofolio: ikuti **[PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md](../PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)**, undang dosen **`rakhmatdedigaiasistenngoding-crypto`** sebagai Collaborator jika ingin review, dan aktifkan **GitHub Pages** agar web kasir dapat dibuka langsung dari HP.

---

## 11. Lampiran: Catatan Pengujian Otomatis Internal Dosen

Seluruh logika OOP (`Barang`, `Pelanggan`, `StrategiPromo`, `KasirError`, `Transaksi`, `StorageRepository`) dan *pure functions* FP (`filter*`, `hitung*`, `agregasi*`, `urutkan*`, `parseTanggalTrxFP`, `filterRiwayatByWaktuFP`) pada `app.js` lulus **`18/18` pengujian otomatis deterministik** (termasuk `Object.freeze` *immutability*, `PromoBundling` multi-baris SKU sama, migrasi otomatis `PLG-04`/`PLG-05`, filter waktu `Hari Ini`/`Minggu Ini`/`Bulan Ini`/`Periode`, validasi scroll mandiri & nota awal kosong, serta pemulihan `localStorage` korup) pada skrip QA internal dosen (tidak dipublikasikan ke repositori mahasiswa).
