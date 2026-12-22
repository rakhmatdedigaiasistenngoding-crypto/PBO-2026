# Program Kasir Warung "Makmur Jaya" — Versi `4a1` (Folder `4a/` — Native CSS)
## Aplikasi Web Sederhana (*Client-Side MVC*: **OOP Class** + ***Functional Programming*** + `localStorage` & Ekspor `.txt`)

> [!IMPORTANT]
> **STATUS SERI 4 (`4a1`, `4a2`, `4a3`, `4b1`–`4b3`, `4c`): 100% CONTOH REFERENSI UTUH (*FULL WORKING DEMO*)**  
> Mulai Seri 4, seluruh program dibangun penuh sebagai **referensi belajar tambahan**. **Tidak ada** bagian *The Missing Code*, tidak ada tugas wajib `TGS-*`, tidak ada akhiran `_<NPM>`, dan tidak ada kewajiban pengumpulan branch `versi-4a`. Jika ingin berlatih, silakan bedah kode ini lalu coba bangun ulang sendiri (atau secara tim menggunakan GitHub + GitHub Pages!).
>
> **Catatan Penamaan Label (`4a1` = Folder `4a/`):**  
> Label versi Native CSS ditulis **`4a1`** agar urut dengan **`4a2`** (Bootstrap 5 Lokal) dan **`4a3`** (Tailwind CSS Statis), sedangkan nama folder & URL tetap dipertahankan **`4a/`** supaya tautan lama & GitHub Pages tidak rusak.
>
> **Penting mengenai Label Belajar di UI (`Mode Belajar: ON / OFF`):**  
> Sakelar **`Mode Belajar: ON / OFF`**, chip nama fungsi bergaris putus-putus, ikon hint `?`, panel **`Peta Paradigma Kode`** (default *minimized*), serta halaman tambahan **[`penjelasan.html`](./penjelasan.html)** **hanyalah alat bantu mengajar** agar mahasiswa mudah menelusuri kode. **Bagian-bagian tersebut TIDAK wajib dibuat/ditampilkan** saat Anda mengembangkan website kasir sungguhan (klik **`Mode Belajar: OFF`** untuk melihat tampilan bersih layaknya aplikasi toko asli).

---

## 1. Cara Menjalankan (0 Install, 0 Server, 100% Offline)

1. Buka folder ini (`2_Contoh_Program/Program_Kasir_L5/4a/`).
2. **Klik ganda berkas [`index.html`](./index.html)** — aplikasi langsung terbuka di Chrome, Edge, atau Firefox!
3. Tidak butuh XAMPP, Node.js, Python, database server, maupun internet/CDN eksternal.
4. Untuk mengembalikan 20 barang, saldo poin member, dan riwayat ke kondisi awal, klik tombol **Reset Data Demo** di kanan atas halaman.

---

## 2. Berkas di Dalam Folder Ini

| Berkas | Lapisan MVC | Ukuran | Peran Utama |
| :--- | :--- | :---: | :--- |
| [`index.html`](./index.html) | **View** | `506` baris | Struktur semantik HTML5, 4 kartu statistik, bar filter/cari, etalase 20 barang (scroll mandiri), panel kasir (`Estimasi Kembalian` *live* & no. urut item), struk kosong awal, riwayat 7 kolom + filter waktu, peta teori, & `#btnBackToTop`. |
| [`styles.css`](./styles.css) | **View** | `1940` baris | Tema ikonik Universitas Teknokrat Indonesia (Merah Crimson & Emas), tinggi etalase otomatis mengikuti panel kasir (`align-items: stretch` + `.product-grid:empty`), scrollbar hover halus, bilah pencarian *sticky*, responsif, `#btnBackToTop`, & `@media print` khusus nota. |
| [`penjelasan.html`](./penjelasan.html) | **Suplemen Belajar (Opsional)** | `32` kartu kode | Halaman web khusus penjelasan kode OOP/FP/MVC (`29` kartu kode penuh tanpa dipotong) + **tab `CSS Native & Framework` (`3` kartu)**: pengantar framework & kapan Native lebih baik, perbandingan `4a1` vs `4a2` vs `4a3`, serta tabel 6 framework CSS lain. **Hanya alat bantu belajar** (tidak wajib dibuat pada web kasir sungguhan). |
| [`assets/products/`](./assets/products/BRG01.svg) | **View (Aset)** | `20` berkas SVG | Ilustrasi produk vektor offline `BRG01.svg` s.d. `BRG20.svg` (±34 KB total, 0 CDN eksternal). |
| [`app.js`](./app.js) | **Model + Controller** | `2709` baris | Seluruh aturan OOP, *pure functions* FP (termasuk `formatWaktuSekarangWIB`, `parseTanggalTrxFP`, `filterRiwayatByWaktuFP`), `StorageRepository` (`localStorage` + auto-migrasi `PLG-04`/`PLG-05`), hover wheel scroll otomatis, dan `KasirWebController` (DOM, anti-XSS, unduh `.txt`). |
| [`Soal_Program_Kasir_4a.md`](./Soal_Program_Kasir_4a.md) | Panduan Studi | — | Panduan lengkap studi kasus, tabel 20 barang, skenario uji mandiri, & contoh nota `.txt`. |

**Tautan Panduan & Portal Seri 4:**
- 🌐 [Portal Pemilih Website Seri 4 (`Program_Kasir_L5/index.html`)](../index.html)
- 👉 [Panduan Kolaborasi GitHub Tim, Undang Dosen, & Deploy GitHub Pages](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)
- 👉 [Panduan Instalasi & Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md)
- 👉 [Panduan GitHub Dasar (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
- 👉 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md)

*(Catatan teknis penting: `index.html` sengaja memuat `<script src="./app.js"></script>` di baris `504` **tanpa** `type="module"` supaya tidak diblokir aturan keamanan CORS saat dibuka langsung via `file://`.)*

---

## 3. Peta Lengkap Implementasi Teori → Nomor Baris Aktual (`app.js`, `index.html`, `styles.css`)

Bagian ini menjawab secara tegas **mana OOP, mana *Functional Programming*, mana MVC, mengapa dipilih demikian, dan di baris keberapa kodenya berada**:

### Tabel 1 — Implementasi **OOP (*Object-Oriented Programming*)** di `./app.js`

| Pilar / Konsep Teori | Lokasi Kode (`./app.js`) | Implementasi Nyata di Versi `4a1` | **Kenapa** Memakai OOP di Bagian Ini? |
| :--- | :--- | :--- | :--- |
| **Abstraksi & Guard Kelas Abstrak** | Baris `515–545`, `617–684`, `803–822` | `Diskonable` (*duck-typed* di `Barang` karena JS tanpa *multiple inheritance*), `Cetakable`, `StrategiPromo`, `Barang`, `Pelanggan` memakai `if (new.target === ...)` | Mencegah objek setengah jadi (`new Barang()`) dan memaksa setiap subclass memenuhi kontrak bisnis yang sama. |
| **Enkapsulasi (*Private / Protected Field* & Validasi)** | Baris `617–789`, `834–896`, `939–1205` | Field privat ES2022 `#tanggalKadaluarsa`, `#kondisiKemasan`, `#poin`, `#daftarItem`; konvensi protected `_stok` + `setStok()`/`setKondisiKemasan()`/`redeemPoin()` | Melindungi data penting agar stok atau poin tidak pernah menjadi minus atau diubah sembarangan dari UI. |
| **Pewarisan (*Inheritance* & `super`)** | Baris `686–789`, `824–896`, `444–502` | `BarangKonsumsi`/`BarangRumahTangga extends Barang`; `PelangganReguler`/`PelangganMember extends Pelanggan`; 4 error `extends KasirError` | Menghindari duplikasi atribut/method umum (kode, nama, harga, stok) sambil memisahkan aturan spesifik tiap jenis. |
| **Polimorfisme & *Dynamic Dispatch*** | Baris `686–789` & `547–597` | Override `isLayakJual()`, `hitungHargaJual()`, `getLabelStatusJual()`, `hitungPotonganPromo()`, `hitungPoinBaru()` | Controller cukup memanggil `b.hitungHargaJual()` atau `promo.hitungPotonganPromo()` tanpa rantai `if-else` panjang. |
| ***Strategy Pattern* (Promo)** | Baris `535–597` | `PromoNormal`, `PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling` | Menambah promo baru cukup membuat 1 subclass `StrategiPromo` baru tanpa membongkar logika `Transaksi`. |
| ***Custom Exception Hierarchy*** | Baris `437–502` | `KasirError` → `StokTidakCukupError`, `BarangTidakLayakJualError`, `PoinTidakCukupError`, `PembayaranKurangError` | Membawa konteks angka domain (sisa stok, saldo poin, kekurangan bayar) agar toast UI informatif & tidak crash. |
| **Agregasi & Transaksi Atomik** | Baris `909–1264` | `Transaksi` mengagregasi `ItemBelanja[]`; `prosesPelunasan()` memvalidasi semua syarat dulu sebelum mutasi stok/poin | Mencegah *bug* fatal di mana stok telanjur terpotong padahal pembayaran masih kurang. |
| ***Repository Pattern* (`localStorage`)** | Baris `1303–1421` | `StorageRepository` (`muatState`, `simpanState`, `resetState`, `try-catch-finally`, fallback in-memory) | Menutup detail penyimpanan browser di 1 tempat — inilah lapisan yang kelak diganti SQLite di `4b1`–`4b3`. |

### Tabel 2 — Implementasi ***Functional Programming (FP)*** di `./app.js`

| Konsep Teori FP | Lokasi Kode (`./app.js`) | Fungsi & Operator Utama | **Kenapa** Memakai FP (Bukan Loop Imperatif)? |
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
| **Model** *(Data, OOP, FP, Storage)* | `./app.js` baris `66–1423` | `KATALOG_MASTER_20_DATA`, Pure FP, `KasirError`, `StrategiPromo`, `Barang`, `Pelanggan`, `Transaksi`, `StorageRepository` | Seluruh aturan bisnis & data. Di `4b1`–`4b3`, lapisan ini pindah ke server (PHP / Python Flask / Node.js) + SQLite. |
| **View** *(Tampilan Semantik & CSS)* | `./index.html` baris `15–501`; `./styles.css` baris `7–54`, `1809–1839`, `1842–1940` | Header identitas, 4 kartu statistik, bar filter/cari, grid 20 barang, panel kasir, struk, riwayat, peta teori, `@media print`, & `#btnBackToTop` | Murni struktur & tampilan responsif tanpa logika perhitungan harga. |
| **Controller** *(Event DOM & Orkestrasi)* | `./app.js` baris `1431–2609` (termasuk `downloadReceiptTxt` baris `2587–2599`, toast baris `2601–2608`, back-to-top baris `1795–1806`) | `KasirWebController`, `escapeHtml()` anti-XSS, delegasi klik etalase/keranjang, toast, unduh `.txt`, cetak struk | Menghubungkan aksi klik pengguna ke **Model**, lalu memperbarui **View**. Di `4b1`–`4b3`, menjadi router REST API + `fetch()`. |

---

## 4. Ringkasan Data 20 Barang Master (`BRG01–BRG20`)

- **Total Produk:** `20` item lintas **7 kategori** (`Sembako, Minuman, Makanan Ringan, Makanan Cepat Saji, Bumbu Dapur, Perlengkapan Mandi, Perlengkapan Rumah`)
- **Total Stok Awal:** `780` unit
- **Sebaran Status (Tanggal Shift `01-12-2026`):** `11 LAYAK` • `7 DISKON (15% / 20%)` • `2 TIDAK LAYAK`
- **Total Potensi Hemat 1 Unit/Produk Layak (FP `.filter().reduce()`):** **`Rp 20.700`**
- **Pelanggan Seed (5 Entri + Auto-Migrasi `localStorage`):** `PLG-05` **Umum (Tanpa Nama)** (`Reguler`, *default terpilih di urutan teratas*), `PLG-01` **Ibu Sari** (`Reguler`), `PLG-02` **Pak Andi** (`Member`, `MBR-2026-01`, `1.200 poin`), `PLG-03` **Mba Rina** (`Member`, `MBR-2026-02`, `0 poin`), `PLG-04` **Bu Dewi** (`Member`, `MBR-2026-03`, `12.500 poin`).
- **Acuan Uji Utama (`TS-PRIMARY`):** Sesi 1 `Pak Andi` (`Rp 70.375`, saldo akhir `903 poin`) + Sesi 2 `Mba Rina` (`BRG16` ditolak `BarangTidakLayakJualError`, akhir `Rp 47.225`, saldo akhir `472 poin`) = **Omset `Rp 117.600`** • QA Otomatis: **`18/18 PASS`** + Chrome E2E.

### Ringkasan Fitur UX Utama (Versi `4a1` Final *(folder `4a/`)*)
- **Etalase Scroll Mandiri & Sejajar:** tinggi panel `Etalase Produk` selalu mengikuti tinggi `Kasir & Keranjang` (`0px` selisih di desktop `> 1080px`, responsif di mobile), sementara area produk menggulir sendiri (`.product-grid:empty` menyembunyikan grid kosong agar pesan *"Produk tidak ditemukan"* bersih).
- **Hover Wheel Scroll Otomatis:** menggulir roda mouse di atas etalase, keranjang, nota, tabel riwayat, atau kotak kode `penjelasan.html` langsung aktif tanpa perlu klik lebih dulu.
- **Panel Kasir Informatif:** pelanggan `Umum (Tanpa Nama)` terpilih default di atas, nomor urut barang (`1, 2, 3, ...`) di daftar belanja, `#redeemInput` mulai kosong ber-placeholder + toast spesifik `Pakai Maks`, pemisah ribuan otomatis (`101.000`), serta **`Estimasi Kembalian` / `Uang Tunai Kurang` *live***.
- **Nota Awal Kosong & Riwayat 7 Kolom + Filter Waktu:** `Pratinjau Nota Resmi` kosong saat baru dibuka (tampil setelah bayar atau klik **`Lihat`** di riwayat; tombol `.txt` per baris dihapus agar unduh terpusat di panel nota). Riwayat menampilkan **`No. | No. Nota | Waktu | Pelanggan | Promo | Total Akhir | Aksi`** lengkap filter **`Semua Waktu` / `Hari Ini` / `Minggu Ini` / `Bulan Ini` / `Periode`** (tanggal awal–akhir + timestamp *real-time* `DD/MM/YYYY HH:mm:ss WIB` pada checkout UI).
- **Pencarian Melayang (`position: sticky`):** panel pencarian di `#peta-paradigma` maupun `penjelasan.html` tetap melayang mengikuti layar dengan highlight `<mark>`, navigasi `Sebelumnya`/`Berikutnya`, dan lencana jumlah cocok per kartu.

---

## 5. Posisi Versi `4a1` (Folder `4a/`) di Dalam Seri 4 & 3 Cabang UI

| Versi | Arsitektur & Teknologi | Penyimpanan | Hosting | Status |
| :---: | :--- | :--- | :--- | :---: |
| **`4a1`** *(folder `4a/`, ini)* | Web Frontend Murni: **Native / Vanilla CSS** (`HTML5 + CSS3 + ES6+ JS`), *Client-Side MVC*, OOP + FP | `localStorage` (`wmj_v4a_*`) | **GitHub Pages (Gratis)** / Offline | **Rilis Penuh** |
| **[`4a2`](../4a2/index.html)** *(folder `4a2/`)* | Web Frontend: **Bootstrap 5.3.3 Lokal** + *engine* `app.js` identik ([Penjelasan](../4a2/penjelasan.html)) | `localStorage` (`wmj_v4a2_*`) | **GitHub Pages (Gratis)** / Offline | **Rilis Penuh** |
| **[`4a3`](../4a3/index.html)** *(folder `4a3/`)* | Web Frontend: **Tailwind CSS Statis** + *engine* `app.js` identik ([Penjelasan](../4a3/penjelasan.html)) | `localStorage` (`wmj_v4a3_*`) | **GitHub Pages (Gratis)** / Offline | **Rilis Penuh** |
| **`4b1`** | Web Fullstack: **PHP Native** + REST API JSON (*Split MVC*) | **SQLite** (PDO) | `localhost` / hosting PHP | Direncanakan |
| **`4b2`** | Web Fullstack: **Python (Flask)** + REST API JSON (*Split MVC*) | **SQLite** (`sqlite3`) | `localhost` / server Python | Direncanakan |
| **`4b3`** | Web Fullstack: **Node.js** + REST API JSON (*Split MVC*) | **SQLite** | `localhost` / server Node | Direncanakan |
| **`4c`** | Mobile / Cross-Platform *(Desktop GUI di-skip)* | Lokal / API | APK / PWA | Menunggu pilihan bahasa |

Ketiga varian **`4b1`**, **`4b2`**, dan **`4b3`** dirancang **saling berkaitan**: semuanya memakai **1 kontrak REST API JSON, 1 skema SQLite, dan 1 antarmuka Frontend HTML/CSS/JS yang sama persis** agar mahasiswa dapat membandingkan backend PHP, Python, dan Node.js secara *apple-to-apple*.

---

## 6. Kolaborasi GitHub Tim & Deploy GitHub Pages (Ringkas)

1. Buat repositori **`Public`** baru di GitHub (mis. `kasir-warung-makmur-jaya-4a`) agar bisa memakai GitHub Pages gratis.
2. Undang seluruh teman anggota tim **dan undang dosen `rakhmatdedigaiasistenngoding-crypto`** di **Settings → Collaborators → Add people**.
3. Gunakan alur aman anti-bentrok: selalu `git pull origin main` → buat branch fitur → commit kecil → `push` → **Pull Request** → review ringan → merge.
4. Aktifkan **Settings → Pages → Deploy from a branch → `main` / `(root)`** — tunggu 1–2 menit hingga tautan `https://<username>.github.io/<repo>/` aktif!
5. Panduan lengkap langkah demi langkah (termasuk pembagian tugas & cara mengatasi *merge conflict*) ada di **[PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)**.
