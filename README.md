# Materi Praktikum Pemrograman Berorientasi Objek (PBO 2026)
## Studi Kasus Terintegrasi: Digitalisasi Kasir Toko Retail "Warung Makmur Jaya"

Selamat datang di repositori resmi materi pembelajaran **Pemrograman Berorientasi Objek (PBO)** tahun ajaran **2026 / 2027**. Repositori ini dirancang secara bertahap untuk membawa mahasiswa dari logika pemrograman dasar (*variabel tunggal*) hingga perancangan perangkat lunak berorientasi objek modern (*Multi-Class Collaboration & Architecture*) lintas **9 bahasa pemrograman**.

---

## 🚀 Langkah Awal (Wajib Baca Sebelum Mengoding!)

1. **Siapkan Editor & Bahasa Pemrograman Anda:**  
   Ikuti panduan langkah demi langkah mulai dari jalur tercepat *(1 bahasa saja dalam 4 langkah)* hingga setup lengkap 9 bahasa di VS Code:  
   👉 **[Panduan Instalasi & Setup VS Code (Quick Start hingga 9 Bahasa)](./PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md)**
2. **Pahami Aturan Pengerjaan Tugas (*The Missing Code Method*):**  
   - Mahasiswa **tidak membuat program dari nol**, melainkan melengkapi dan memodifikasi program contoh (*Baseline Code Dosen*) yang tersedia di `2_Contoh_Program/Program_Kasir_L5/` sesuai spesifikasi masing-masing dokumen di `3_Kasus_Soal/`.
   - **Seri 1 & 2 (Prosedural):** Pengenalan prosedural dengan acuan dasar C++ (dan dapat dipelajari lintas 9 bahasa).
   - **Seri 3 (`3a10`–`3f20`, PBO Murni):** Tugas dikerjakan & dikumpulkan dalam **bahasa Java saja** (`Program_Kasir_<versi>_<NPM>.java`), dan wajib dihubungkan ke **repositori GitHub pribadi (`Private`)** dengan **1 branch tersendiri per versi** sesuai **[Panduan GitHub & Branch Mahasiswa (PDF)](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)** *(atau versi teks [Markdown](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))*. Contoh dalam 8 bahasa pemrograman lain tetap disediakan di `Program_Kasir_L5/` sebagai pembanding belajar.
   - **Seri 4 (`4a`, `4b1`–`4b3`, `4c` — Contoh Referensi Utuh):** Seluruh huruf Seri 4 dibangun **100% penuh tanpa tugas wajib mahasiswa** (tidak ada *The Missing Code* / branch wajib `versi-4*`). Untuk latihan kolaborasi proyek tim & deploy web statis gratis, ikuti **[Panduan Kolaborasi GitHub & Deploy GitHub Pages](./PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)**.

> [!TIP]
> **Alur & Tautan Cepat Pengumpulan Tugas Seri 3+ (Quick Links):**
> 1. **Registrasi Awal *(1× saja di awal semester)*:** Buat repo `Private` `PBO-2026-<NPM>`, undang akun GitHub dosen **`rakhmatdedigaiasistenngoding-crypto`** sebagai *Collaborator*, lalu daftarkan URL Repo + screenshot undangan via **[Form 1 — Registrasi Repo Utama GitHub](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)**.
> 2. **Setiap Versi Tugas (`versi-3a10`, `versi-3b20`, `versi-3c20`, dst.):**
>    - Push berkas `Program_Kasir_<versi>_<NPM>.java` ke branch `versi-<kode>` di GitHub.
>    - Laporkan link branch *(bisa 1 atau banyak versi sekaligus)* via **[Form 2 — Pengumpulan Link Branch GitHub](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
>    - Di **Google Classroom (`+ Tambah atau buat`)**, lampirkan **Tautan (`Link`)** branch GitHub + **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.
> 3. **Tugas Tambahan Kelompok (Maks. 3 Orang • Presentasi 27–31 Des 2026) & Asisten AI:**
>    - Spesifikasi & Rubrik: **[Tugas_Tambahan_Kelompok_PBO_2026.md](./3_Kasus_Soal/Tugas_Tambahan_Kelompok_PBO_2026.md)** | Panduan Mentor AI: **[PANDUAN_ASISTEN_AI_PBO_2026.md](./3_Kasus_Soal/PANDUAN_ASISTEN_AI_PBO_2026.md)** | **[NotebookLM Publik (28 Sumber, Chat Privat)](https://notebook.google.com/notebook/2c41fa5b-3937-4298-b9b4-40661971e7ed)**.
>    - Pengumpulan Kelompok: **[Form Pengumpulan Tugas Kelompok PBO 2026](https://docs.google.com/forms/d/e/1FAIpQLSdlznaOU8H-bj5moF1CzlX44yfBCoyp2F4MQHLVEy0sC5S2Hw/viewform?usp=header)** • Folder Drive Kelas: **[TI25A](https://drive.google.com/drive/folders/1O979t9QzuTAE_-xT0hbA_CRm8wBtjTCI)** · **[IF25Cx](https://drive.google.com/drive/folders/1yBpYYyesj4dG27VrHaNXH7dMmia9hqlv)** · **[TK25A](https://drive.google.com/drive/folders/130zu51Zr9K0vlziY5pv7xhrqgdu5Pmuk)**.

---

## 📁 Peta Navigasi Repositori Materi

| Direktori / Berkas | Isi & Fungsi Utama | Tautan |
| :--- | :--- | :--- |
| **Panduan Setup VS Code & 9 Bahasa** | Tutorial instalasi *Quick Start*, 9 bahasa, tips *code folding*, & solusi error umum | [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) |
| **Panduan GitHub & Branch Seri 3** | Tutorial PDF + Screenshot nyata buat repo `Private`, invite dosen, & branch per versi | [PDF Tutorial GitHub](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md) |
| **Panduan Kolaborasi & GitHub Pages (Seri 4)** | Kerja tim anti-bentrok, undang dosen, & deploy gratis web tanpa backend (`4a`) | [PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md](./PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md) |
| **Tugas Tambahan Kelompok (Maks. 3 Orang)** | Spesifikasi proyek mini PBO, pembagian peran, rubrik, & link Form/Drive per kelas | [Tugas_Tambahan_Kelompok_PBO_2026.md](./3_Kasus_Soal/Tugas_Tambahan_Kelompok_PBO_2026.md) |
| **Asisten Belajar AI (NotebookLM & Skill)** | Panduan lengkap + SS nyata NotebookLM Publik & Gemini Skills (chat privat, anti-joki) | [PDF Panduan AI](./PANDUAN_PENGGUNAAN_SKILL_DAN_NOTEBOOKLM_MAHASISWA.pdf) / [Versi MD](./PANDUAN_PENGGUNAAN_SKILL_DAN_NOTEBOOKLM_MAHASISWA.md) · [Buka NotebookLM](https://notebook.google.com/notebook/2c41fa5b-3937-4298-b9b4-40661971e7ed) |
| **`Dasar Java/`** | Latihan dasar Java pengantar (Tipe Data, Operator, Percabangan, Perulangan) | [Buka `Dasar Java/`](./Dasar%20Java/) |
| **`3_Kasus_Soal/`** | Master dokumen spesifikasi tugas & panduan studi (`Soal_Program_Kasir_<versi>.md` & `.txt`) | [Panduan Transisi PBO](./3_Kasus_Soal/PANDUAN_TRANSISI_MENUJU_PBO.md) |
| **`2_Contoh_Program/`** | Katalog contoh kode baseline dosen **38 versi** (37 konsol × 9 bahasa + `4a` Web OOP+FP) | [Katalog Contoh Program](./2_Contoh_Program/README.md) |

---

## 🗺️ Kurikulum Bertingkat Studi Kasus (38 Versi Rilis Tersedia)

1. **Seri 1 — Pemrograman Prosedural Dasar (`1a` s.d. `1d30`):**  
   Variabel sekuensial (`1a`) → Array 1D/2D (`1b`, `1b1`) → Percabangan `if/switch` & Validasi SKU (`1c11`–`1c40`) → Perulangan `for`, `while`, & `do-while` (`1d10`–`1d30`).
2. **Seri 2 — Modularisasi & Operasi Berkas CSV (`2a10` s.d. `2b21`):**  
   Fungsi/prosedur murni, validasi input defensif, & *Clean Main* (`2a10`–`2a40`) → Baca katalog CSV, simpan riwayat CSV, & ekspor nota `.txt` (`2b10`–`2b21`).
3. **Seri 3a — PBO Murni: Class, Enkapsulasi & Multi-Class (`3a10` s.d. `3a30`):**  
   Enkapsulasi `Class Barang` & Koleksi Objek (`3a10`) → Kolaborasi Multi-Class `Barang`, `ItemBelanja`, & `Transaksi` (`3a20`) → Orkestrasi POS penuh dengan Class `Kasir` (`3a30`).

4. **Seri 3b — Pewarisan / Inheritance (`3b10`, `3b20`):**  
   Single & Multi-Subclass: `Barang` → `BarangKonsumsi` (kadaluarsa) & `BarangRumahTangga` (kondisi kemasan) (`3b10`) → Modifier `protected` & hierarki `Pelanggan` → `PelangganMember` dengan sistem poin (`3b20`).

5. **Seri 3c — Polimorfisme (`3c10` s.d. `3c30`):**  
   Method & Constructor Overloading (`3c10`) → `@Override` & Dynamic Dispatch: `isLayakJual()` / `hitungHargaJual()` (`3c20`) → `instanceof` & Downcasting: cetak info kadaluarsa/kemasan + redeem poin di struk (`3c30`).

6. **Seri 3d — Abstraksi Murni (`3d10` s.d. `3d30`):**  
   `abstract class Barang` mencegah instansiasi langsung (`3d10`) → Interface `StrategiPromo`: `PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling` (`3d20`) → Multiple Interface: `implements Diskonable, Cetakable` (`3d30`).

7. **Seri 3e — Persistence: DAO & Repository Polimorfis (`3e10`, `3e20`):**  
   Baca/tulis `BarangKonsumsi` & `BarangRumahTangga` ke CSV/SQLite + poin Member (`3e10`) → DAO riwayat transaksi & nota lengkap (`3e20`).

8. **Seri 3f — Robust Exception Handling (`3f10`, `3f20`):**  
   Standard Try-Catch-Finally untuk input & berkas (`3f10`) → Custom Exception Hierarchy: `StokTidakCukupException`, `BarangTidakLayakJualException`, `PoinTidakCukupException`, `PembayaranKurangException` (`3f20`).

9. **Seri 4 — Aplikasi Visual Utuh (*Full Working Demo*, Tanpa Tugas Wajib Mahasiswa):**  
   - **✅ Seri `4a` — Web Frontend Murni (`3` cabang UI, *engine* `app.js` OOP + FP identik, `localStorage` terpisah, + GitHub Pages):**
     - **`4a1` *(folder `4a/` — Native CSS, `18/18 PASS`)*:** `HTML5 + CSS3 Native + ES6+ JS`, 20 produk `BRG01–BRG20` (+SVG), scroll mandiri etalase sejajar kasir, hover wheel scroll otomatis, `Umum (Tanpa Nama)` default + `Bu Dewi 12.500 poin`, kembalian *live*, nota awal kosong, riwayat 7 kolom + filter waktu, ekspor `.txt`, `penjelasan.html` (`32` kartu). *(Label ditulis `4a1` agar urut dengan `4a2` & `4a3`; nama folder & URL tetap `4a/` agar tautan lama utuh.)* ([App `4a1`](./2_Contoh_Program/Program_Kasir_L5/4a/README.md) · [Penjelasan](./2_Contoh_Program/Program_Kasir_L5/4a/penjelasan.html))
     - **`4a2` *(folder `4a2/` — Bootstrap 5.3.3 Lokal)*:** *Component-Based* offline vendor + tema UTI, `penjelasan.html` mandiri (`36` kartu + perbandingan *side-by-side* vs `4a1`). ([App `4a2`](./2_Contoh_Program/Program_Kasir_L5/4a2/README.md) · [Penjelasan](./2_Contoh_Program/Program_Kasir_L5/4a2/penjelasan.html))
     - **`4a3` *(folder `4a3/` — Tailwind CSS Statis)*:** *Utility-First* zero-build offline + tema UTI, `penjelasan.html` mandiri (`36` kartu + perbandingan *side-by-side* vs `4a1`). ([App `4a3`](./2_Contoh_Program/Program_Kasir_L5/4a3/README.md) · [Penjelasan](./2_Contoh_Program/Program_Kasir_L5/4a3/penjelasan.html))
     - 🌐 **[Portal Pemilih Website Seri 4](./2_Contoh_Program/Program_Kasir_L5/index.html)**
   - **⏳ Versi `4b1`–`4b3` (Direncanakan):** Web Fullstack + SQLite (*Split MVC* & 1 kontrak REST API JSON bersama): `4b1` PHP Native, `4b2` Python (Flask), `4b3` Node.js.
   - **⏳ Versi `4c` (Direncanakan):** Mobile / Cross-Platform *(Desktop GUI di-skip)*.

---

> [!NOTE]
> **Cara Terbaik Membaca Materi:**  
> Buka berkas **`.md`** langsung di halaman web GitHub ini, atau buka folder proyek di **Visual Studio Code** lalu tekan `Ctrl + Shift + V` *(dengan ekstensi Markdown Preview Mermaid Support aktif)* agar seluruh tabel, kode, dan diagram Flowchart/UML tampil dengan rapi.
