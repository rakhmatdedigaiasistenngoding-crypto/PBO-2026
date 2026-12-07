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
   - **Seri 3+ (PBO Murni — `3a10`, `3a20`, dst.):** Tugas dikerjakan & dikumpulkan dalam **bahasa Java saja** (`Program_Kasir_<versi>_<NPM>.java`), dan wajib dihubungkan ke **repositori GitHub pribadi (`Private`)** dengan **1 branch tersendiri per versi** sesuai **[Panduan GitHub & Branch Mahasiswa (PDF)](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)** *(atau versi teks [Markdown](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))*. Contoh dalam 8 bahasa pemrograman lain tetap disediakan di `Program_Kasir_L5/` sebagai pembanding belajar.

> [!TIP]
> **Alur & Tautan Cepat Pengumpulan Tugas Seri 3+ (Quick Links):**
> 1. **Registrasi Awal *(1× saja di awal semester)*:** Buat repo `Private` `PBO-2026-<NPM>`, undang akun GitHub dosen **`rakhmatdedigaiasistenngoding-crypto`** sebagai *Collaborator*, lalu daftarkan URL Repo + screenshot undangan via **[Form 1 — Registrasi Repo Utama GitHub](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)**.
> 2. **Setiap Versi Tugas (`versi-3a10`, `versi-3b20`, `versi-3c20`, dst.):**
>    - Push berkas `Program_Kasir_<versi>_<NPM>.java` ke branch `versi-<kode>` di GitHub.
>    - Laporkan link branch *(bisa 1 atau banyak versi sekaligus)* via **[Form 2 — Pengumpulan Link Branch GitHub](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
>    - Di **Google Classroom (`+ Tambah atau buat`)**, lampirkan **Tautan (`Link`)** branch GitHub + **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.

---

## 📁 Peta Navigasi Repositori Materi

| Direktori / Berkas | Isi & Fungsi Utama | Tautan |
| :--- | :--- | :--- |
| **Panduan Setup VS Code & 9 Bahasa** | Tutorial instalasi *Quick Start*, 9 bahasa, tips *code folding*, & solusi error umum | [PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md](./PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) |
| **Panduan GitHub & Branch Seri 3+** | Tutorial PDF + Screenshot nyata buat repo `Private`, invite dosen, & branch per versi | [PDF Tutorial GitHub](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md) |
| **`Dasar Java/`** | Latihan dasar Java pengantar (Tipe Data, Operator, Percabangan, Perulangan) | [Buka `Dasar Java/`](./Dasar%20Java/) |
| **`3_Kasus_Soal/`** | Master dokumen spesifikasi tugas mahasiswa (`Soal_Program_Kasir_<versi>.md` & `.txt`) | [Panduan Transisi PBO](./3_Kasus_Soal/PANDUAN_TRANSISI_MENUJU_PBO.md) |
| **`2_Contoh_Program/`** | Katalog contoh kode baseline dosen 30 versi × 9 bahasa (*Level 5 Verified*) | [Katalog Contoh Program](./2_Contoh_Program/README.md) |

---

## 🗺️ Kurikulum Bertingkat Studi Kasus (34 Versi Direncanakan — 30 Tersedia)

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

---

> [!NOTE]
> **Cara Terbaik Membaca Materi:**  
> Buka berkas **`.md`** langsung di halaman web GitHub ini, atau buka folder proyek di **Visual Studio Code** lalu tekan `Ctrl + Shift + V` *(dengan ekstensi Markdown Preview Mermaid Support aktif)* agar seluruh tabel, kode, dan diagram Flowchart/UML tampil dengan rapi.
