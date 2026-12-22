# TUGAS TAMBAHAN KELOMPOK — PROYEK MINI PBO 2026
## Penerapan Konsep Pemrograman Berorientasi Objek (Acuan Minimal Seri `3` • Opsional Web Seri `4a`)

> [!IMPORTANT]
> **RINGKASAN KETENTUAN UTAMA**
> - **Sifat Tugas:** Tugas tambahan berkelompok (**maksimal 3 orang per kelompok**, boleh 1–3 orang).
> - **Target Minimal (Acuan Seri `3`):** Program aplikasi sederhana berbasis konsol (bahasa **Java** direkomendasikan, atau bahasa lain dari 9 bahasa yang dikuasai kelompok) yang menerapkan **pilar-pilar PBO secara nyata**.
> - **Jalur Eksplorasi / Bonus (Tidak Dibatasi — Setara Seri `4a`):** Kelompok boleh mengembangkan proyek dalam bentuk **website sederhana** (*Client-Side MVC*: OOP + *Functional Programming* + `localStorage`, memakai Native CSS `4a1`, Bootstrap 5 `4a2`, atau Tailwind CSS `4a3`) dan memublikasikannya gratis ke **GitHub Pages**.
> - **Wajib GitHub & Kolaborator Dosen:** **Setiap kelompok** (baik jalur konsol maupun website) **WAJIB** membuat repositori GitHub proyek kelompok dan mengundang akun dosen **`rakhmatdedigaiasistenngoding-crypto`** sebagai ***Collaborator***.
> - **Jadwal Presentasi:** **Minggu depan** (pekan 27–31 Desember 2026, sesuai jadwal pertemuan masing-masing kelas: `TI25A`, `IF25Cx`, `TK25A`). Durasi **5–7 menit per kelompok** (demo langsung + tanya jawab).

---

## 1. Tujuan Pembelajaran
- Menerapkan konsep **Enkapsulasi, Pewarisan, Polimorfisme, Abstraksi, serta Error Handling / File I/O** ke dalam kasus nyata selain *Warung Makmur Jaya*.
- Melatih kerja sama tim kecil (maks. 3 orang) menggunakan alur **Git & GitHub** (*commit* merata, *branch*/PR, dan pengelolaan repositori).
- Melatih kemampuan menjelaskan desain kelas dan kode program secara runtut saat presentasi langsung di depan kelas.

---

## 2. Syarat Teknis Minimal (Acuan Seri `3`) & Opsi Bonus (Seri `4a`)

| Level | Target Teknis | Komponen Wajib yang Harus Terlihat |
| :--- | :--- | :--- |
| **Acuan Minimal — Konsol (Setara Seri `3`)** | Program aplikasi konsol interaktif sederhana (Java / C++ / Python / C# / JS / TS / PHP / Kotlin / Dart) | **1.** Minimal 1 hierarki **Pewarisan** (`extends`/`super`) dengan minimal 2 subclass.<br>**2.** **Enkapsulasi** (`private`/`protected` + getter/setter bervalidasi, cegah nilai minus/kosong).<br>**3.** **Polimorfisme** (`@Override` perhitungan/status atau *overloading*).<br>**4.** **Abstraksi** (`abstract class` dan/atau `interface`).<br>**5.** **Menu interaktif + validasi input (`try-catch`)**; *direkomendasikan* menyimpan/membaca data ke file teks/CSV (seperti `3e`). |
| **Jalur Bonus — Website (Setara Seri `4a`)** | Aplikasi web statis tanpa backend (`HTML5 + CSS3 + JS`, boleh `4a1` Native, `4a2` Bootstrap 5, atau `4a3` Tailwind CSS) | Seluruh syarat PBO di atas + pemisahan **MVC** (*Model*, *View*, *Controller*), fungsi **FP** (`.filter`/`.map`/`.reduce` non-mutatif), persistensi **`localStorage`**, alasan pemilihan CSS/Framework di `README.md`, serta tayang live di **GitHub Pages**. |

**Larangan Keras:**
- Dilarang sekadar mengganti nama produk dari contoh *Warung Makmur Jaya* (*copas* struktural).
- Dilarang menaruh seluruh kode di satu file raksasa prosedural tanpa struktur kelas PBO (untuk jalur konsol, pisahkan per class atau beri struktur modul yang bersih).
- Dilarang meminta AI mengerjakan seluruh proyek dari nol tanpa memahami kode yang dipresentasikan (semua anggota dapat ditanya langsung soal baris kode yang menjadi tanggung jawabnya).

---

## 3. Inspirasi Studi Kasus Domain Baru (Pilih 1 atau Ajukan Sendiri)

| No | Ide Domain | Contoh Hierarki Pewarisan (`Induk` → `Subclass`) | Contoh Polimorfisme (`@Override`) |
| :-: | :--- | :--- | :--- |
| 1 | **Kantin / Kafe Kampus** | `Menu` → `Makanan`, `Minuman` | `hitungHargaAkhir()` (topping/ukuran/jam diskon) |
| 2 | **Laundry Express** | `Layanan` → `LaundryKiloan`, `LaundrySatuan` | `hitungBiaya()` & `estimasiSelesai()` |
| 3 | **Rental Alat Outdoor / Kamera** | `AlatSewa` → `Tenda`, `Kamera` | `hitungTarifSewa(hari)` & `hitungDendaTelat()` |
| 4 | **Apotek Mini** | `Obat` → `ObatBebas`, `ObatResep` | `isLayakJual()` (cek kedaluwarsa & syarat resep) |
| 5 | **Bengkel Servis Motor** | `ItemServis` → `JasaServis`, `SukuCadang` | `hitungTotal()` & `getInfoGaransi()` |
| 6 | **Perpustakaan / Sewa Buku** | `Koleksi` → `BukuCetak`, `Majalah`/`Ebook` | `hitungDenda(hariTelat)` & `getBatasPinjam()` |
| 7 | **Barbershop / Salon** | `PaketLayanan` → `PotongRambut`, `Perawatan` | `hitungDurasi()` & `hitungTarifMember()` |
| 8 | **Fotokopi & Toko ATK** | `Produk` → `BarangATK`, `JasaCetak` | `hitungSubtotal()` (diskon grosir lembar) |
| 9 | **Pet Shop / Grooming** | `LayananPet` → `ProdukPakan`, `JasaGrooming` | `hitungBiaya()` (berat/ukuran hewan) |
| 10 | **Booking Lapangan Futsal/Badminton** | `Lapangan` → `LapanganIndoor`, `LapanganOutdoor` | `hitungTarif(jamMulai, durasi)` (jam sibuk/malam) |

*(Dua kelompok di kelas yang sama sebaiknya tidak memilih domain + fitur yang sama persis — silakan koordinasikan di grup kelas.)*

---

## 4. Pembagian Peran Tim (Maksimal 3 Orang)

| Peran | Tanggung Jawab Utama | Bukti Kontribusi di GitHub |
| :--- | :--- | :--- |
| **Anggota 1 — Lead & Arsitek OOP** | Membuat repositori GitHub, mengundang dosen & anggota, merancang *Class Diagram* sederhana, membangun kelas induk + subclass & kontrak abstrak. | Commit awal, struktur kelas inti, review/merge PR. |
| **Anggota 2 — Developer Logika & Data** | Mengimplementasikan kalkulasi bisnis, diskon/denda/validasi (`try-catch` / custom error), serta persistensi CSV / `localStorage` (atau fungsi FP bila jalur Web). | Commit logika transaksi/file I/O/validasi pada branch fitur. |
| **Anggota 3 — Antarmuka, QA & Dokumentasi** | Membangun menu konsol (atau antarmuka HTML/CSS bila jalur Web), menyusun `README.md` (biodata kelompok, cara jalan, contoh output/screenshot), dan menguji skenario normal + error. | Commit UI/CLI, `README.md`, bukti uji, & slide/bahan demo. |

*(Jika kelompok terdiri dari 1 atau 2 orang, tanggung jawab di atas digabung secara proporsional.)*

---

## 5. Kewajiban Repositori GitHub & Pengumpulan

1. **Buat 1 repositori GitHub** per kelompok dengan nama jelas, contoh: `pbo-kelompok-<kelas>-<nama-domain>` (mis. `pbo-kelompok-ti25a-laundry-express`).
   - Boleh **`Private`** atau **`Public`** untuk jalur konsol.
   - **Wajib `Public`** bila ingin mengaktifkan **GitHub Pages** gratis (jalur website).
2. **WAJIB Undang Dosen sebagai *Collaborator*:**
   - Buka **Settings → Collaborators → Add people**
   - Masukkan akun GitHub dosen: **`rakhmatdedigaiasistenngoding-crypto`**
   - Kirim undangan (dan pastikan nama, NPM, serta kelas **semua anggota** tertulis di bagian atas `README.md` repo).
3. **Wajib Ada Bukti Kolaborasi Nyata:**
   - Setiap anggota wajib memiliki riwayat *commit* dari akun GitHub masing-masing (tidak boleh hanya 1 orang yang meng-upload file ZIP jadi di menit terakhir).
4. **Isi Minimal `README.md` di Root Repositori:**
   - Judul aplikasi, deskripsi singkat kasus, & **tabel anggota kelompok (Nama, NPM, Kelas, Peran, Akun GitHub)**.
   - Bahasa / stack yang dipakai (dan alasan memilih Native/Bootstrap/Tailwind jika jalur Web).
   - Struktur kelas PBO (ringkasan *Class Diagram* Mermaid atau daftar kelas + relasinya).
   - Langkah cara menjalankan aplikasi (plus URL live GitHub Pages jika jalur Web).
   - Contoh tangkapan layar / cuplikan output terminal hasil uji.
5. **Pengumpulan Resmi (Google Form, Folder Drive Kelas, & Google Classroom):**
   - **Isi Google Form Pengumpulan Tugas Kelompok (1 perwakilan/kelompok):**  
     👉 [Form Pengumpulan Tugas Kelompok PBO 2026](https://docs.google.com/forms/d/e/1FAIpQLSdlznaOU8H-bj5moF1CzlX44yfBCoyp2F4MQHLVEy0sC5S2Hw/viewform?usp=header)
   - **Unggah berkas pendukung/presentasi & screenshot bukti undangan *Collaborator* dosen ke Folder Google Drive sesuai kelas:**
     - **TI25A:** [Folder Drive `PBO - TI25A`](https://drive.google.com/drive/folders/1O979t9QzuTAE_-xT0hbA_CRm8wBtjTCI)
     - **IF25Cx:** [Folder Drive `PBO - IF25Cx`](https://drive.google.com/drive/folders/1yBpYYyesj4dG27VrHaNXH7dMmia9hqlv)
     - **TK25A:** [Folder Drive `PBO - TK25A`](https://drive.google.com/drive/folders/130zu51Zr9K0vlziY5pv7xhrqgdu5Pmuk)
   - **Tandai selesai di Google Classroom:** Lampirkan **URL Repositori GitHub** (+ URL GitHub Pages jika jalur Web) dan **screenshot bukti undangan *Collaborator* dosen** (cukup 1 perwakilan per kelompok yang submit, tulis seluruh anggota di komentar pribadi Classroom & di `README.md`).

---

## 6. Format Presentasi Minggu Depan (5–7 Menit / Kelompok)

1. **Menit 1:** Perkenalan anggota, domain masalah, & alasan memilih kasus.
2. **Menit 2:** Penjelasan struktur PBO (*Class Diagram* sederhana: mana induk, subclass, enkapsulasi, polimorfisme, abstraksi).
3. **Menit 3–5:** **Demo langsung aplikasi** (1 alur sukses + 1 alur error/validasi, serta bukti riwayat *commit* di GitHub).
4. **Menit 6–7:** Tanya jawab singkat dengan dosen (pertanyaan bisa ditujukan ke anggota mana pun).

---

## 7. Rubrik Penilaian (Total 100% + Bonus Maks. +10 Poin)

| Komponen Penilaian | Bobot | Kriteria Utama |
| :--- | :---: | :--- |
| **Penerapan Pilar PBO** | **35%** | Enkapsulasi, pewarisan, polimorfisme, & abstraksi diterapkan secara nyata dan tepat sasaran (bukan tempelan kosong). |
| **Fungsionalitas & Validasi Error** | **20%** | Fitur inti berjalan mulus, input invalid/stok/saldo kurang tertangani rapi tanpa *crash*. |
| **Kolaborasi GitHub & Kolaborator Dosen** | **25%** | Repo rapi, akun `rakhmatdedigaiasistenngoding-crypto` sudah diundang, `commit history` menunjukkan kontribusi merata semua anggota. |
| **Dokumentasi `README.md` & Presentasi** | **20%** | `README.md` lengkap, demo lancar dalam 5–7 menit, & seluruh anggota memahami bagian kode masing-masing. |
| **Bonus Jalur Website & GitHub Pages** | **+ s.d. 10%** | Bonus apresiasi bila membangun UI Web MVC (OOP + FP + `localStorage`) dan tayang live di GitHub Pages (dengan justifikasi CSS/Framework). |

---

## 8. Panduan & Sumber Pendamping
- **Panduan Asisten AI PBO 2026 (NotebookLM Publik — 28 Sumber, Anti-Joki):** [PANDUAN_ASISTEN_AI_PBO_2026.md](./PANDUAN_ASISTEN_AI_PBO_2026.md) · [Buka NotebookLM Langsung](https://notebook.google.com/notebook/2c41fa5b-3937-4298-b9b4-40661971e7ed)
- **Panduan Kerja Tim GitHub & Deploy GitHub Pages:** [PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md](../PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)
- **Panduan GitHub Dasar & Branch (PDF):** [PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](../PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
- **Dasar Teori PBO & UML Class Diagram:** [PANDUAN_TRANSISI_MENUJU_PBO.md](./PANDUAN_TRANSISI_MENUJU_PBO.md)
- **Portal Referensi Web Seri 4a (`4a1`, `4a2`, `4a3`):** [Program_Kasir_L5/index.html](../2_Contoh_Program/Program_Kasir_L5/index.html)
- **Acuan Seri 3 (Contoh PBO Konsol):** [Soal_Program_Kasir_3f20.md](./Soal_Program_Kasir_3f20.md)
