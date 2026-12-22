# Katalog Contoh Program Kasir Warung "Makmur Jaya" (PBO 2026)

Direktori ini berisi seluruh implementasi **Baseline Code Dosen (`Program_Kasir_L5/`)** yang dirancang secara bertahap dari pemrograman prosedural hingga Pemrograman Berorientasi Objek (PBO) murni lintas **9 bahasa pemrograman** (**37 versi konsol**), ditambah **Seri 4** sebagai contoh referensi visual utuh (**tanpa tugas wajib mahasiswa**).

---

## Panduan Sebelum Memulai
- Siapkan editor & runtime bahasa Anda: **[Panduan Instalasi & Setup VS Code 9 Bahasa](../PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md)**
- Khusus Seri 3 (`3a10`–`3f20`): **[Panduan Pengumpulan via GitHub & Branch per Versi (PDF)](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)** ([Versi MD](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
- Khusus Seri 4 (Kolaborasi Tim Web & GitHub Pages): **[Panduan Kolaborasi GitHub & Deploy GitHub Pages](../PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)**
- Baca spesifikasi studi kasus: **[Folder Kasus & Soal (`../3_Kasus_Soal/`)](../3_Kasus_Soal/)**

---

## Struktur Direktori Publik

```text
2_Contoh_Program/
├── Program_Kasir_L5/     # Rilis Standar Program Contoh Dosen
│   ├── 1a/ s.d. 1d30/    # Seri 1: Pemrograman Prosedural Dasar (13 Versi × 9 Bahasa)
│   ├── 2a10/ s.d. 2b21/  # Seri 2: Modularisasi Fungsi & File I/O CSV (9 Versi × 9 Bahasa)
│   ├── 3a10/ s.d. 3f20/  # Seri 3: PBO Murni s.d. Exception Handling (15 Versi × 9 Bahasa)
│   ├── index.html        # Portal sederhana pemilih website Seri 4 (offline & GitHub Pages)
│   ├── 4a/               # Seri 4a1: Native / Vanilla CSS (folder tetap 4a/ agar URL utuh)
│   ├── 4a2/              # Seri 4a2: Bootstrap 5.3.3 Lokal (offline vendor)
│   └── 4a3/              # Seri 4a3: Tailwind CSS Statis (offline utility bundle)
└── README.md             # Dokumen indeks katalog (berkas ini)
```

---

## Peta Jalan & Daftar 38 Versi Rilis Program Kasir

| Seri | Kode Versi | Topik & Fokus Pembelajaran |
| :--- | :---: | :--- |
| **Seri 1** | `1a` | Variabel Dasar Tunggal Sekuensial (Tanpa Loop, Array, atau Class) |
| | `1b`, `1b1` | Array 1-Dimensi Paralel & Array 2-Dimensi Homogen |
| | `1c11`–`1c13` | Percabangan Kode SKU (Strict Case-Sensitive, Normalisasi, Validasi 4-Digit) |
| | `1c20`–`1c40` | Switch-Case, Keranjang Multi-Item Statis, Diskon & Metode Bayar |
| | `1d10`–`1d30` | Perulangan (`for`, `while` Y/T, Fast-Key 1/0, `do-while` Multi-Sesi) |
| **Seri 2** | `2a10`–`2a40` | Modularisasi Fungsi/Prosedur, Validasi Defensif, & Arsitektur Clean Main |
| | `2b10`–`2b21` | File I/O CSV (Katalog Master, Append Riwayat, Update Stok, Ekspor Nota `.txt`) |
| **Seri 3** | `3a10` | PBO Murni: Enkapsulasi Class `Barang`, Konstruktor, Getter/Setter, & Koleksi Objek |
| | `3a20` | Kolaborasi Multi-Class: `Barang`, `ItemBelanja`, & `Transaksi` (Asosiasi & Agregasi) |
| | `3a30` | Pure OOP Orchestration: `Class Kasir` (*Controller*), Visibilitas `+`/`-`, & `main()` $\le 15$ Baris |
| | `3b10` | Pewarisan: Single & Multi-Subclass (`Barang` $\rightarrow$ `BarangKonsumsi` & `BarangRumahTangga`) |
| | `3b20` | Pewarisan Lanjut: Modifier `protected` (`#`), Hierarki `Pelanggan` & Sistem Poin |
| | `3c10` | Polimorfisme Statis: *Method Overloading* `tambahItem` & *Constructor Overloading* `this(...)` |
| | `3c20` | Polimorfisme Dinamis: `@Override` & *Dynamic Dispatch* (`isLayakJual()` & `hitungHargaJual()`) |
| | `3c30` | Polimorfisme Lanjut: `instanceof` & *Safe Downcasting* (Detail Struk Subclass & Redeem Poin) |
| | `3d10` | Abstraksi Murni (`abstract class Barang` & `abstract class Pelanggan`) |
| | `3d20` | Interface & Strategy Pattern (`StrategiPromo`: `Normal`, `JumatBerkah`, `HariRaya`, `Bundling`) |
| | `3d30` | Multiple Interfaces (`implements Diskonable, Cetakable` + `StrategiPromo`) |
| | `3e10` | Persistence — Repository Pattern Polimorfis (CSV 9 Bahasa + `sqlite3` Python) |
| | `3e20` | Persistence — `TransaksiDao` Header–Detail (CSV + `sqlite3` Python) |
| | `3f10` | Robust Exception Handling — Standard `try-catch-finally` & CSV Recovery |
| | `3f20` | Robust Exception Handling — Custom Exception Hierarchy (`KasirException` + 4 Subclass) |
| **Seri 4** | **`4a1`** *(folder `4a/`, Rilis)* | **Web Frontend Murni — Native CSS** (`HTML5 + CSS3 + ES6+ JS`), *Client-Side MVC*, **OOP + FP**, `penjelasan.html` (`32` kartu), GitHub Pages — buka lewat **[Portal Seri 4](./Program_Kasir_L5/index.html)**. *(Label `4a1` agar urut dengan `4a2`/`4a3`; folder & URL tetap `4a/`.)* |
| *(Cabang UI)* | **`4a2`** *(Rilis)* | **Web Frontend — Bootstrap 5.3.3 Lokal** (offline vendor), *engine* `app.js` identik, `penjelasan.html` mandiri (`36` kartu + perbandingan *side-by-side* vs `4a1`) |
| *(Cabang UI)* | **`4a3`** *(Rilis)* | **Web Frontend — Tailwind CSS Statis** (*utility-first* offline), *engine* `app.js` identik, `penjelasan.html` mandiri (`36` kartu + perbandingan *side-by-side* vs `4a1`) |
| *(Full Demo)* | `4b1`–`4b3` *(Rencana)* | Web Fullstack + SQLite (*Split MVC* & 1 kontrak REST API): `4b1` PHP, `4b2` Python Flask, `4b3` Node.js |
| | `4c` *(Rencana)* | Mobile / Cross-Platform *(Desktop GUI di-skip)* |

> **Catatan Tugas:** Mulai Seri 3 (`3a10`–`3f20`), pengumpulan tugas mahasiswa difokuskan pada bahasa **Java** saja. Seluruh **Seri 4 (`4a`, `4b1`–`4b3`, `4c`)** adalah **contoh referensi utuh tanpa tugas wajib mahasiswa** (opsional eksplorasi/kolaborasi tim).
