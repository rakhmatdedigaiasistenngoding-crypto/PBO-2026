# Katalog Contoh Program Kasir Warung "Makmur Jaya" (PBO 2026)

Direktori ini berisi seluruh implementasi **Baseline Code Dosen (`Program_Kasir_L5/`)** yang dirancang secara bertahap dari pemrograman prosedural hingga Pemrograman Berorientasi Objek (PBO) murni lintas **9 bahasa pemrograman**.

---

## Panduan Sebelum Memulai
- Siapkan editor & runtime bahasa Anda: **[Panduan Instalasi & Setup VS Code 9 Bahasa](../PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md)**
- Khusus Seri 3+ (PBO Murni): **[Panduan Pengumpulan via GitHub & Branch per Versi (PDF)](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)** ([Versi MD](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
- Baca spesifikasi tugas lengkap (*The Missing Code Method*): **[Folder Kasus & Soal (`../3_Kasus_Soal/`)](../3_Kasus_Soal/)**

---

## Struktur Direktori Publik

```text
2_Contoh_Program/
├── Program_Kasir_L5/     # Rilis Standar Program Contoh Dosen (9 Bahasa)
│   ├── 1a/ s.d. 1d30/    # Seri 1: Pemrograman Prosedural Dasar (13 Versi)
│   ├── 2a10/ s.d. 2b21/  # Seri 2: Modularisasi Fungsi & File I/O CSV (9 Versi)
│   └── 3a10/ s.d. 3c30/  # Seri 3: PBO Murni, Pewarisan, & Polimorfisme (8 Versi)
└── README.md             # Dokumen indeks katalog (berkas ini)
```

---

## Peta Jalan & Daftar 30 Versi Program Kasir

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

> **Catatan Tugas Seri 3+:** Mulai Seri 3 ke atas, pengerjaan dan pengumpulan tugas mahasiswa difokuskan pada bahasa **Java** saja, sementara ke-8 bahasa pemrograman lainnya di folder masing-masing tetap disediakan sebagai bahan studi perbandingan.
