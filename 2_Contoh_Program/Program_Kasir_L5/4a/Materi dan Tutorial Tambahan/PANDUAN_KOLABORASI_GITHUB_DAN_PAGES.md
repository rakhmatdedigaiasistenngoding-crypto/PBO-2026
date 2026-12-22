# Panduan Kolaborasi Tim GitHub & Deploy GitHub Pages (Seri 4 — Web Tanpa Backend)

> [!TIP]
> **Untuk siapa panduan ini?**  
> Panduan ini disusun sebagai pelengkap **Seri `4a`** (**`4a1`** Native CSS di folder `4a/`, **`4a2`** Bootstrap 5.3.3 Lokal, dan **`4a3`** Tailwind CSS Statis — nama folder & URL Native tetap `4a/` agar tautan lama tidak rusak). Karena seluruh cabang Seri `4a` berjalan **100% di browser tanpa backend server**, Anda bisa:
> 1. **Membangun proyek web bersama teman satu tim** menggunakan GitHub tanpa saling menimpa file.
> 2. **Mengundang teman & dosen** sebagai *Collaborator* agar progres mudah dipantau dan direview.
> 3. **Memublikasikan website kasir secara gratis** lewat **GitHub Pages** agar bisa langsung dibuka dari HP/laptop lewat satu tautan HTTPS.
>
> *(Jika Anda baru pertama kali daftar akun GitHub dan memasang Git di laptop, baca dulu [PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md) atau [versi PDF](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf).)*

---

## Daftar Isi
1. [Membuat Repositori Proyek Web (`4a`) di GitHub](#1-membuat-repositori-proyek-web-4a-di-github)
2. [Mengundang Teman Tim & Dosen sebagai Collaborator](#2-mengundang-teman-tim--dosen-sebagai-collaborator)
3. [Cara Membagi Pengerjaan Proyek agar Tidak Saling Bentrok](#3-cara-membagi-pengerjaan-proyek-agar-tidak-saling-bentrok)
4. [Alur Kerja Harian & Trik Anti-Konflik (*Zero Merge Conflict*)](#4-alur-kerja-harian--trik-anti-konflik-zero-merge-conflict)
5. [Cara Cepat Menyelesaikan *Merge Conflict* Jika Telanjur Terjadi](#5-cara-cepat-menyelesaikan-merge-conflict-jika-telanjur-terjadi)
6. [Deploy Gratis ke GitHub Pages (Khusus Web Tanpa Backend seperti `4a`)](#6-deploy-gratis-ke-github-pages-khusus-web-tanpa-backend-seperti-4a)
7. [Catatan Perbedaan Hosting: `4a` vs `4b1` / `4b2` / `4b3`](#7-catatan-perbedaan-hosting-4a-vs-4b1--4b2--4b3)
8. [Cheat Sheet Perintah Git untuk Kerja Tim](#8-cheat-sheet-perintah-git-untuk-kerja-tim)

---

## 1. Membuat Repositori Proyek Web (`4a`) di GitHub

1. **Cukup 1 orang perwakilan tim (Project Lead)** yang membuat repositori baru di https://github.com/new.
2. Isi formulir repositori:
   - **Repository name:** misal `kasir-warung-makmur-jaya-4a` (huruf kecil & tanda hubung, tanpa spasi — agar URL GitHub Pages rapi!).
   - **Description:** `Proyek Kolaborasi Web Kasir OOP + Functional Programming (Referensi PBO 2026 Seri 4a: 4a1/4a2/4a3)`.
   - **Visibility (Penting untuk GitHub Pages gratis!):**
     - Pilih **`Public`** jika ingin mengaktifkan **GitHub Pages gratis** pada akun GitHub Free.
     - Pilih **`Private`** hanya bila belum ingin dipublikasikan ke web (catatan: di akun gratis, GitHub Pages hanya tersedia untuk repo `Public`; bisa dipakai `Private` bila Anda mengaktifkan *GitHub Student Developer Pack / Pro*).
   - Centang **Add a README file**, dan pilih **.gitignore** (atau buat manual file `.gitignore` berisi `Thumbs.db`, `Desktop.ini`, `.DS_Store`, `node_modules/`).
3. Klik **Create repository**.
4. Clone repositori ke laptop masing-masing anggota:
   ```bash
   git clone https://github.com/<username-ketua>/<nama-repo>.git
   cd <nama-repo>
   ```
5. Pastikan struktur berkas utama diletakkan **langsung di folder root** agar GitHub Pages otomatis menemukan `index.html`:
   ```text
   kasir-warung-makmur-jaya-4a/
   ├── index.html          # View: Struktur halaman semantik HTML5
   ├── styles.css          # View: Tata letak responsif, scroll mandiri, sticky bar, & @media print
   ├── app.js              # Model (OOP + FP + localStorage) & Controller (DOM)
   ├── penjelasan.html     # Opsional: Alat bantu belajar OOP/FP/MVC (26 kartu kode)
   ├── assets/
   │   └── products/       # 20 gambar vektor produk offline (BRG01.svg s.d. BRG20.svg)
   ├── .gitignore          # Mengabaikan file sampah OS
   └── README.md           # Info tim, fitur, & link live GitHub Pages
   ```

> [!WARNING]
> **Jangan pernah mengunggah file rahasia!**  
> Password, API key, token, atau data pribadi nyata (KTP/alamat rumah/data nasabah) **tidak boleh** dimasukkan ke repositori `Public`. Untuk proyek latihan `4a`, cukup gunakan data fiktif demo seperti `BRG01–BRG20` dan `Umum (Tanpa Nama) / Ibu Sari / Pak Andi / Mba Rina / Bu Dewi`.

---

## 2. Mengundang Teman Tim & Dosen sebagai Collaborator

Agar teman satu tim bisa ikut *push* kode dan dosen dapat meninjau riwayat *commit*, Pull Request, serta progres tim:

1. Buka repositori proyek di GitHub → klik tab **Settings** → menu kiri **Collaborators** *(di sebagian tampilan: **Collaborators and teams**)*.
2. Masukkan password/verifikasi 2FA jika diminta GitHub.
3. Klik tombol hijau **Add people**:
   - **Undang seluruh teman anggota tim:** ketik *username* atau email GitHub masing-masing teman → klik **Add `<username>` to this repository**.
   - **Undang Dosen sebagai Collaborator:** ketik username resmi dosen:
     > **`rakhmatdedigaiasistenngoding-crypto`**
     Lalu klik **Add `rakhmatdedigaiasistenngoding-crypto` to this repository**.
4. **Langkah wajib penerima undangan:**
   - Status awalnya bertuliskan *Pending Invite*. Teman tim dan dosen **harus menekan tombol `Accept invitation`** lewat email notifikasi GitHub atau langsung melalui tautan `https://github.com/<username-ketua>/<nama-repo>/invitations`.
   - Sebelum undangan diterima, perintah `git push` akan ditolak (`403 Permission denied`).

> [!NOTE]
> Jika Anda menggunakan **Seri `4a` (`4a1`, `4a2`, atau `4a3`)** hanya untuk **belajar mandiri / tim eksplorasi** (bukan tugas wajib), mengundang dosen tetap disarankan agar dosen bisa memberi umpan balik langsung bila Anda meminta review.

---

## 3. Cara Membagi Pengerjaan Proyek agar Tidak Saling Bentrok

Penyebab paling umum proyek tim bentrok (*merge conflict*) adalah **dua orang mengedit bagian/baris yang sama di saat bersamaan**. Solusinya: **bagi tugas berdasarkan batas tanggung jawab MVC dan wilayah `// region`** sebelum mulai mengetik kode!

### Contoh Pembagian Tim 3–5 Orang untuk Proyek `4a`

| Peran Tim | Fokus Pengerjaan | Berkas / Bagian yang Dipegang | Nama Branch Disarankan |
| :--- | :--- | :--- | :--- |
| **Lead & Arsitek Data** | Struktur awal repo, integrasi Pull Request, `README.md`, & deploy GitHub Pages | `README.md`, `.gitignore`, merge ke `main` | `main` (review saja) / `docs/readme-tim` |
| **Developer Model OOP** | Kelas `KasirError`, `StrategiPromo`, `Barang` (`BarangKonsumsi`, `BarangRumahTangga`), `Pelanggan`, `Transaksi` | `app.js` `region 3–7` *(atau modul terpisah jika memakai server)* | `fitur/model-oop` |
| **Developer Functional & Storage** | Pure functions `map`/`filter`/`reduce` (pencarian, filter kategori, potensi hemat, omset) & `StorageRepository` | `app.js` `region 2 & region 8` | `fitur/fp-dan-storage` |
| **UI/UX Designer (`View`)** | Tata letak HTML5, warna, grid kartu 20 barang, badge status, responsif HP, `@media print`, `#btnBackToTop` | `index.html`, `styles.css` | `fitur/ui-responsif` |
| **Controller & QA Tester** | Interaksi klik DOM, toast, unduh `.txt`, skenario uji `TC-4A-01` s.d. `TC-4A-06`, laporan bug (GitHub Issues) | `app.js` `region 9` & tab **Issues** GitHub | `fitur/controller-dan-qa` |

> [!TIP]
> **Aturan Emas Pembagian Tugas:**  
> 1. **Jangan** mengedit `index.html` bersama-sama sebelum kerangka `id="..."` dan `class="..."` disepakati di awal (buat "kontrak ID" terlebih dahulu, misalnya `#etalaseGrid`, `#searchInput`, `#kategoriSelect`, `#cartList`).
> 2. Untuk tugas kecil, tulis daftar tugas di tab **Issues** GitHub (1 issue = 1 fitur/bug) dan pasang *Assignee* supaya semua anggota tahu siapa sedang mengerjakan apa.
> 3. **Kalau sudah sangat rapi memakai banyak orang**, pertimbangkan memisah `model-oop.js`, `model-fp.js`, `storage.js`, dan `controller.js` lewat tag `<script>` berurutan di `index.html` *(tanpa `type="module"` agar tetap jalan offline via `file://`!)* sehingga tiap orang memegang file yang benar-benar terpisah.

---

## 4. Alur Kerja Harian & Trik Anti-Konflik (*Zero Merge Conflict*)

Biasakan seluruh anggota tim mengikuti **6 langkah siklus aman** berikut setiap kali mau bekerja:

```mermaid
flowchart LR
    A["1. Pindah ke main & git pull"] --> B["2. Buat branch fitur baru"]
    B --> C["3. Edit kecil & tes di browser"]
    C --> D["4. git add & git commit jelas"]
    D --> E["5. git push -u origin <branch>"]
    E --> F["6. Buat Pull Request -> Review -> Merge"]
    F --> A
```

### Langkah Praktik di Terminal (VS Code)

1. **Selalu tarik perubahan terbaru dulu sebelum mulai ngoding!**
   ```bash
   git checkout main
   git pull origin main
   ```
   *(Kebiasaan 10 detik ini mencegah 80% konflik proyek tim!)*

2. **Buat branch khusus untuk tugas Anda (jangan pernah langsung ngoding di `main`!):**
   ```bash
   git checkout -b fitur/filter-kategori
   ```

3. **Kerjakan 1 fitur fokus, lalu uji langsung di browser (`index.html`, tekan `F12` cek Console merah = 0).**

4. **Simpan *commit* kecil & deskriptif (hindari pesan `"update"` atau `"fix"`):**
   ```bash
   git status
   git add index.html styles.css app.js
   git commit -m "feat: tambah filter kategori dan reset filter produk"
   ```
   *Konvensi awalan pesan commit yang rapi:*
   - `feat:` fitur baru (mis. `feat: tambah unduh nota .txt`)
   - `fix:` perbaikan bug (mis. `fix: cegah stok minus saat klik cepat`)
   - `style:` perapian CSS/layout tanpa mengubah logika
   - `docs:` pembaruan `README.md` atau komentar kode
   - `refactor:` merapikan struktur kode tanpa mengubah hasil

5. **Sebelum membuat Pull Request, sinkronkan dulu branch Anda dengan `main` terbaru:**
   ```bash
   git fetch origin
   git merge origin/main
   git push -u origin fitur/filter-kategori
   ```
   *(Jika ada konflik kecil, selesaikan di laptop Anda sendiri lalu uji ulang sebelum PR — jauh lebih tenang!)*

6. **Buka Pull Request (PR) di GitHub:**
   - Buka halaman repo GitHub → klik tombol kuning **Compare & pull request**.
   - Tulis ringkasan singkat: *apa yang diubah* + *cara mengetesnya*.
   - Minta **1 teman tim** memeriksa tab **Files changed** (minimal cek tidak menghapus kode orang lain & sudah dites di browser).
   - Klik **Merge pull request** → klik **Delete branch** di GitHub agar daftar branch tetap bersih.
   - Beri tahu tim di grup chat: *"PR filter kategori sudah merge ke `main`, teman-teman silakan `git pull origin main` ya!"*

### 5 Trik Tambahan Tim Profesional
1. **Commit kecil & sering** — lebih baik 5 commit kecil @30 baris daripada 1 commit raksasa @600 baris.
2. **Jangan format ulang 1 file penuh secara sepihak** (mis. mengubah spasi 2 → 4 atau merapikan semua baris teman) dalam PR fitur; jika perlu merapikan format, buat PR `style:` tersendiri.
3. **Kunci *line ending* UTF-8 LF** di VS Code (pojok kanan bawah editor) agar Git tidak menganggap semua baris berubah gara-gara `CRLF` vs `LF` Windows/Mac.
4. **Cek `git diff` sebelum `git commit`** supaya perubahan nyasar atau `console.log` sementara tidak ikut terkirim.
5. **Lindungi branch `main`** (opsional di *Settings → Branches*): aktifkan *Require a pull request before merging* agar tidak ada yang sengaja atau tak sengaja `git push --force` ke `main`.

---

## 5. Cara Cepat Menyelesaikan *Merge Conflict* Jika Telanjur Terjadi

Jangan panik kalau Git menampilkan pesan `CONFLICT (content): Merge conflict in app.js`! Itu cuma tanda dua orang mengedit baris yang sama dan Git meminta Anda memilih mana yang dipakai.

1. Buka file yang konflik di **VS Code**. Anda akan melihat penanda seperti ini:
   ```javascript
   <<<<<<< HEAD
   const label = "Promo Akhir Pekan"; // versi Anda
   =======
   const label = "Promo Hari Raya";   // versi teman di main
   >>>>>>> origin/main
   ```
2. Di atas blok itu, VS Code menyediakan 4 tombol klik instan:
   - **Accept Current Change** → pakai kode Anda.
   - **Accept Incoming Change** → pakai kode teman.
   - **Accept Both Changes** → gabung keduanya (lalu rapikan manual).
   - **Compare Changes** → bandingkan berdampingan.
3. **Diskusikan dengan teman** bila ragu, hapus semua baris `<<<<<<<`, `=======`, `>>>>>>>`, lalu **uji ulang di browser**.
4. Tandai konflik selesai:
   ```bash
   git add app.js
   git commit -m "merge: selesaikan konflik label promo dengan main"
   git push
   ```
*(Kalau ingin membatalkan merge yang belum beres dan kembali aman ke kondisi sebelum merge, jalankan `git merge --abort`.)*

---

## 6. Deploy Gratis ke GitHub Pages (Khusus Web Tanpa Backend seperti `4a`)

Karena **Seri `4a` (`4a1` folder `4a/`, `4a2`, dan `4a3`)** murni menggunakan **HTML + CSS + JavaScript di sisi browser** (tanpa PHP/Python/Node.js/database server), Anda bisa menayangkannya menjadi website live gratis dengan alamat **`https://<username>.github.io/<nama-repo>/`**!

### Langkah Aktivasi GitHub Pages
1. Pastikan branch **`main`** sudah berisi `index.html`, `styles.css`, dan `app.js` **langsung di folder root** (atau bila `4a` diletakkan di subfolder, catat jalurnya).
2. Pastikan seluruh tautan di `index.html` memakai **path relatif**:
   - Benar: `<link rel="stylesheet" href="./styles.css">` dan `<script src="./app.js"></script>`
   - Salah: `href="/styles.css"` (bisa 404 di GitHub Pages karena URL punya `/<nama-repo>/`!) atau `href="C:/Users/..."`!
3. Buka repo GitHub Anda → klik tab **Settings** → menu kiri **Pages**.
4. Di bagian **Build and deployment**:
   - **Source:** pilih **`Deploy from a branch`**.
   - **Branch:** pilih **`main`** dan folder **`/ (root)`** *(atau `/docs` jika Anda menaruh file web di folder `docs/`)*.
   - Klik **Save**.
5. Tunggu **1–2 menit**, lalu refresh halaman **Settings → Pages** (atau pantau titik kuning → hijau di tab **Actions**).
6. Akan muncul tautan hidup:
   > **`https://<username-ketua>.github.io/<nama-repo>/`**
7. Cantumkan tautan live tersebut di bagian atas `README.md` proyek dan di kotak **About** (ikon roda gigi kanan atas halaman repo).

### Troubleshooting Cepat GitHub Pages
| Gejala | Penyebab Paling Sering | Solusi |
| :--- | :--- | :--- |
| Muncul **404 Not Found** | Tidak ada file `index.html` di folder root, atau nama file salah kapitalisasi (`Index.html`) | GitHub Pages (Linux) bersifat **case-sensitive**! Wajib huruf kecil persis: `index.html`, `styles.css`, `app.js`. |
| CSS/JS tidak termuat (tampilan polos) | Path memakai `/` di depan (`/styles.css`) bukan relatif (`./styles.css`) | Ganti ke `./styles.css` dan `./app.js`. |
| Perubahan baru belum terlihat | Cache browser atau workflow Pages masih berjalan | Cek tab **Actions** sampai hijau, lalu tekan **`Ctrl + Shift + R`** (*hard refresh*). |
| Data `localStorage` teman berbeda dengan laptop saya | Itu memang sifat **`localStorage`** — tersimpan lokal di browser masing-masing pengguna | Jelaskan di `README.md`: setiap perangkat menyimpan data demo sendiri; gunakan tombol **Reset Data Demo** untuk mengembalikan 20 barang awal. |
| Opsi GitHub Pages terkunci | Repo `Private` di akun GitHub Free | Ubah visibility ke `Public` *(pastikan tidak ada password/data rahasia!)* atau gunakan GitHub Student Developer Pack. |

---

## 7. Catatan Perbedaan Hosting: `4a` vs `4b1` / `4b2` / `4b3`

| Versi | Arsitektur | Bisa Jalan di GitHub Pages? | Penjelasan Singkat |
| :---: | :--- | :---: | :--- |
| **`4a`** | Frontend Murni (`HTML/CSS/JS` + `localStorage`) | **YA (100% Gratis)** | Seluruh logika OOP & FP dieksekusi di browser pengunjung, jadi cukup hosting file statis. |
| **`4b1`** | Fullstack **PHP Native + PDO SQLite** | **Tidak** | GitHub Pages tidak menjalankan PHP maupun menyimpan file SQLite server. Harus jalan di `localhost` (Herd/XAMPP/`php -S`) atau hosting PHP. |
| **`4b2`** | Fullstack **Python (Flask) + `sqlite3`** | **Tidak** | Membutuhkan server Python aktif (`flask run` / VPS / PaaS Python) untuk melayani REST API JSON & SQLite. |
| **`4b3`** | Fullstack **Node.js + SQLite** | **Tidak** | Membutuhkan server Node.js aktif (`node server.js` / VPS / PaaS Node) untuk melayani REST API JSON & SQLite. |

---

## 8. Cheat Sheet Perintah Git untuk Kerja Tim

| Tujuan | Perintah Terminal |
| :--- | :--- |
| Ambil repo tim ke laptop | `git clone https://github.com/<ketua>/<repo>.git` |
| Tarik update terbaru dari `main` | `git checkout main && git pull origin main` |
| Buat & pindah ke branch fitur | `git checkout -b fitur/<nama-fitur>` |
| Cek file yang berubah | `git status` dan `git diff` |
| Simpan titik perubahan (*commit*) | `git add <file>` lalu `git commit -m "feat: pesan jelas"` |
| Kirim branch ke GitHub | `git push -u origin fitur/<nama-fitur>` |
| Gabungkan update `main` ke branch aktif | `git fetch origin && git merge origin/main` |
| Batalkan merge yang sedang konflik | `git merge --abort` |
| Hapus branch lokal yang sudah di-merge | `git branch -d fitur/<nama-fitur>` |
| Lihat riwayat graf commit tim | `git log --oneline --graph --all -n 15` |

---

> *Pengembang Materi: Rakhmat Dedi G — Referensi Praktikum PBO 2026 (Warung Makmur Jaya).*
