# Panduan Lengkap Pemula: Mengenal GitHub, Daftar Akun, & Pengumpulan Tugas Branch per Versi (PBO 2026)

> [!IMPORTANT]
> **Ketentuan Wajib Mulai Seri 3 (`3a10`, `3a20`, dst.):**  
> - **Berlaku Khusus Seri 3 ke atas (PBO Murni):** Mahasiswa pada Seri 1 & Seri 2 **tidak wajib** memakai GitHub. Mulai Versi `3a10` dan seterusnya, seluruh pengumpulan tugas **WAJIB** diunggah ke repositori GitHub pribadi Anda.  
> - **Bahasa Pengumpulan Java Saja:** Tugas yang Anda kerjakan dan kumpulkan ke GitHub cukup dalam **bahasa Java** (`Program_Kasir_<versi>_<NPM>.java`). Contoh dalam 8 bahasa pemrograman lain tetap tersedia di `2_Contoh_Program/Program_Kasir_L5/` untuk dipelajari sebagai pembanding.  
> - **Prinsip 1 Versi = 1 Branch Terpisah:** Setiap versi program (`versi-3a10`, `versi-3a20`, `versi-3a30`, `versi-3b`, dst.) **wajib** memiliki branch tersendiri di GitHub.

*(Versi cetak rapi berformat PDF tersedia pada berkas [`PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf`](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)).*

---

## Daftar Isi
1. [Apa Itu Git & GitHub? (Pengenalan Singkat dari Nol)](#1-apa-itu-git--github-pengenalan-singkat-dari-nol)
2. [Persiapan & Cara Daftar Akun GitHub di Website](#2-persiapan--cara-daftar-akun-github-di-website)
3. [Praktik di Website GitHub: Buat Repo `Private`, Undang Dosen, Registrasi Awal, & Upload Awal](#3-praktik-di-website-github-buat-repo-private-undang-dosen-registrasi-awal--upload-awal)
4. [Instalasi & Setting Git di Laptop (`clone`, `pull`, `add`, `commit`, `push`)](#4-instalasi--setting-git-di-laptop-clone-pull-add-commit-push)
5. [Membuat Branch per Versi (`versi-3a10`, `versi-3a20`), Lapor Form, & Upload Classroom](#5-membuat-branch-per-versi-versi-3a10-versi-3a20-lapor-form--upload-classroom)
6. [Melihat File, Berpindah Branch, & Memperbarui (*Update*) Revisi](#6-melihat-file-berpindah-branch--memperbarui-update-revisi)
7. [Cheat Sheet Perintah & Troubleshooting Masalah Umum](#7-cheat-sheet-perintah--troubleshooting-masalah-umum)

---

## 1. Apa Itu Git & GitHub? (Pengenalan Singkat dari Nol)

Jika Anda belum pernah menggunakan Git atau GitHub sama sekali, bayangkan seperti ini:
- **Git** adalah aplikasi pencatat riwayat perubahan file di **komputer/laptop Anda** (mirip fitur *Track Changes* di Microsoft Word atau *Save Slot* di game: setiap kali Anda mengubah kode, Anda bisa menyimpan "titik simpan" beserta catatannya, sehingga jika kode rusak Anda bisa kembali ke kondisi sebelumnya).
- **GitHub** (`https://github.com`) adalah **layanan penyimpanan online (cloud)** untuk menyimpan folder proyek Git Anda di internet. Dengan GitHub, Anda bisa menyimpan kode dengan aman, mengaksesnya dari mana saja, dan **mengumpulkan tugas langsung ke dosen tanpa kirim file ZIP berulang kali**.
- **Repository (Repo):** Folder proyek Anda di GitHub (kita atur menjadi **Private** agar hanya Anda dan dosen yang bisa melihatnya).
- **Branch (Cabang):** Salinan jalur kerja terpisah di dalam satu repo. Pada mata kuliah PBO ini, **setiap versi program dibuatkan 1 branch sendiri** (`versi-3a10`, `versi-3a20`, dst.) agar kode antar-versi tidak tercampur.

---

## 2. Persiapan & Cara Daftar Akun GitHub di Website

### 2.1 Apa yang Harus Disiapkan?
1. **Satu alamat email aktif** yang masih Anda pegang aksesnya (untuk verifikasi pendaftaran & notifikasi).  
   - *Saran Profesional:* Gunakan email pribadi yang permanen (misal Gmail) supaya akun GitHub Anda tetap bisa dipakai sebagai **portfolio karier setelah lulus kuliah**. *(Nanti setelah akun jadi, Anda dapat menambahkan email kampus `.ac.id` secara opsional di pengaturan untuk klaim fasilitas gratis mahasiswa/GitHub Education)*.
2. **Browser** (Chrome, Edge, atau Firefox) dan koneksi internet.

### 2.2 Langkah Pendaftaran Akun di Website GitHub (`github.com`)
1. Buka situs resmi **`https://github.com`** lalu klik tombol **Sign up** di pojok kanan atas (atau buka langsung **`https://github.com/signup`**).
2. Masukkan **alamat email aktif** Anda, lalu klik **Continue**.
3. Buat **Password** yang kuat (minimal 8 karakter dengan angka & huruf, atau 15+ karakter), lalu klik **Continue**.
4. Buat **Username** yang sopan dan profesional (disarankan mengandung nama & NPM Anda, contoh: `budi-santoso-22081010099`), lalu klik **Continue**.
5. Selesaikan teka-teki verifikasi keamanan (*Verify your account*), lalu klik **Create account**.
6. Buka kotak masuk email Anda, salin **8-digit kode verifikasi (OTP)** yang dikirim GitHub, lalu tempelkan di halaman pendaftaran.
7. Setelah selesai, Anda akan masuk ke **Dashboard GitHub** pribadi Anda!

---

## 3. Praktik di Website GitHub: Buat Repo `Private`, Undang Dosen, Registrasi Awal, & Upload Awal

Sebelum menyentuh pengaturan di laptop, mari buat tempat penyimpanannya terlebih dahulu langsung dari website GitHub:

### 3.1 Membuat Repository `Private` (`PBO-2026-<NPM>`)
1. Setelah login di GitHub, buka **`https://github.com/new`** (atau klik ikon **`+`** di pojok kanan atas → **New repository**).
2. Isi formulir berikut:
   - **Repository name:** `PBO-2026-<NPM>` *(contoh untuk NPM `22081010099`: `PBO-2026-22081010099`)*.
   - **Description:** `Tugas Praktikum PBO 2026 - <Nama Lengkap> (<NPM>)`.
   - **Choose visibility:** **WAJIB pilih `Private`!** *(Agar kode tugas dan data Nama/NPM Anda tidak bisa dilihat maupun disalin mahasiswa lain).*
3. Biarkan opsi *Add README*, *.gitignore*, dan *license* tetap **Off / No**, lalu klik tombol hijau **Create repository**.

![Formulir Pembuatan Repository Private di GitHub](./assets/github_tutorial/01_buat_repo_private.png)  
*Gambar 1: Pengisian formulir Create a new repository dengan visibilitas **Private**.*

4. Anda akan masuk ke halaman **Quick setup**. Di sini terlihat **URL HTTPS** repo Anda (berakhiran `.git`) dan opsi membuat/mengunggah file pertama langsung lewat web (`creating a new file` / `uploading an existing file`).

![Halaman Quick Setup Repository Kosong dan URL HTTPS](./assets/github_tutorial/02_url_repo_kosong.png)  
*Gambar 2: Halaman repository kosong menampilkan tombol **Invite collaborators**, link **creating a new file / uploading an existing file**, dan **URL HTTPS `.git`**.*

### 3.2 Mengundang Akun Dosen sebagai *Collaborator*
Karena repo Anda bersifat `Private`, dosen tidak bisa membukanya sebelum Anda memberi izin akses:
1. Klik tab **Settings** (ikon roda gigi di menu atas repo) → di panel kiri pilih **Collaborators**.
2. Klik tombol hijau **Add people**.
3. Ketik username GitHub dosen pengampu: **`rakhmatdedigaiasistenngoding-crypto`**, klik profil dosen yang muncul, lalu klik **Add to repository**.

![Modal Add people pada Menu Settings Collaborators](./assets/github_tutorial/03_undang_kolaborator.png)  
*Gambar 3: Jendela pencarian **Add people** di menu **Settings → Collaborators**. *(Catatan: pada simulasi ini dipakai dari akun pemilik repo sendiri sehingga kotak pencarian menampilkan status kepemilikan; dari akun mahasiswa Anda, profil dosen akan muncul untuk langsung diklik **Add to repository**)*.

### 3.3 Mengisi Profil `README.md` di Branch `main` (Cara Web Langsung)
Sebagai pemula, Anda bisa langsung membuat file pertama lewat website GitHub pada branch utama **`main`**:
1. Kembali ke tab **`<> Code`**, klik tautan **creating a new file** (atau tombol **Add file → Create new file**).
2. Ketik nama berkas **`README.md`**, lalu isi identitas Anda & daftar branch tugas:
   ```markdown
   # Tugas Praktikum PBO 2026 - Budi Santoso

   | Identitas | Data |
   | :--- | :--- |
   | **Nama Lengkap** | Budi Santoso |
   | **NPM** | 22081010099 |
   | **Kelas** | IF-26-PBO |

   ## Daftar Branch per Versi
   - `main` : Profil & daftar tugas mahasiswa
   - `versi-3a10` : Program Kasir Versi 3a10 (Class Barang)
   - `versi-3a20` : Program Kasir Versi 3a20 (Multi-Class Barang, ItemBelanja, Transaksi)
   ```
3. Klik tombol hijau **Commit changes...** → klik **Commit changes**.
4. *(Untuk upload file cepat lewat web juga tersedia tombol **Add file → Upload files**, tetapi untuk pengerjaan rutin & branch per versi kita akan memakai Git di laptop agar rapi).*

![Halaman Utama Branch main Menampilkan README Profil Mahasiswa](./assets/github_tutorial/04_halaman_utama_main_readme.png)  
*Gambar 4: Tampilan halaman utama branch `main` di web GitHub setelah `README.md` tersimpan.*

---

### 3.4 Registrasi Awal Repo Utama & Bukti Kolaborator (Wajib 1× di Awal Semester)
Setelah Anda membuat repository `Private` (`PBO-2026-<NPM>`) dan mengundang akun dosen `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*, segera daftarkan URL repo utama Anda **satu kali saja** melalui formulir berikut agar sistem penilaian dosen dapat mengenali repo Anda:
1. Ambil **screenshot** halaman GitHub **Settings → Collaborators** yang memperlihatkan bahwa akun dosen sudah terundang (*Pending* / *Active*).
2. Isi **Form Registrasi Repo Utama & Bukti Kolaborator**:  
   👉 **[Form Registrasi Awal Repo Utama GitHub — PBO 2026](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)**
3. Pilih **Kelas**, ketik **NPM** & **Nama Mahasiswa**, tempel **URL Repo Utama** (`https://github.com/<username>/PBO-2026-<NPM>`), dan unggah **Screenshot Bukti Undangan Kolaborator**.  
   *(Catatan: Karena undangan kolaborator berlaku untuk seluruh repo, proses ini **cukup dilakukan 1 kali saja** dan tidak perlu diulang pada versi berikutnya).*

---

## 4. Instalasi & Setting Git di Laptop (`clone`, `pull`, `add`, `commit`, `push`)

Setelah repo di web siap, sekarang kita pasang **Git** di laptop agar Anda bisa mengirim dan memperbarui kode langsung dari **Terminal VS Code**.

### 4.1 Instalasi & Pengaturan Identitas Git (Sekali Saja)
1. Unduh & pasang Git dari [git-scm.com](https://git-scm.com/downloads) (klik *Next* sampai selesai), atau jalankan di PowerShell:
   ```powershell
   winget install Git.Git
   ```
2. Tutup lalu buka ulang **Terminal VS Code** (`Ctrl + ` `), cek apakah Git sudah aktif, lalu atur nama dan email Anda *(samakan dengan email akun GitHub Anda)*:
   ```powershell
   git --version
   git config --global user.name "Budi Santoso"
   git config --global user.email "email_github_anda@contoh.com"
   ```

### 4.2 Mengunduh Repo ke Laptop (`git clone`) & Menyiapkan `.gitignore`
1. Buka folder induk tempat Anda menyimpan proyek kuliah di terminal (misal `D:\Kuliah\PBO\`), lalu jalankan **`git clone`** menggunakan URL HTTPS dari Gambar 2:
   ```powershell
   cd D:\Kuliah\PBO
   git clone https://github.com/<username_anda>/PBO-2026-22081010099.git
   ```
   *(Saat pertama kali terhubung di Windows, jendela **GitHub Sign In** akan muncul — klik **Sign in with your browser** lalu izinkan akses).*
2. Masuk ke folder repo hasil clone, lalu buka di VS Code (**File → Open Folder...** pilih `PBO-2026-22081010099`).
3. Buat file `.gitignore` di dalam folder tersebut agar hasil kompilasi `.class` tidak ikut ter-upload:
   ```text
   *.class
   *.jar
   *.exe
   .vscode/
   Thumbs.db
   ```
4. Simpan perubahan `.gitignore` ke GitHub dengan alur dasar **`add` → `commit` → `push`**:
   ```powershell
   git add .gitignore
   git commit -m "chore: tambah .gitignore untuk file binary Java"
   git push origin main
   ```
   *(Catatan: Jika suatu saat Anda mengedit file lewat web GitHub, jalankan **`git pull origin main`** di laptop sebelum mengedit lagi agar isi laptop dan web selalu sama).*

---

## 5. Membuat Branch per Versi (`versi-3a10`, `versi-3a20`), Lapor Form, & Upload Classroom

### 5.1 Membuat Branch & Push Kode Java ke GitHub

> [!WARNING]
> **Aturan Emas Branching:**  
> Setiap kali mulai mengerjakan versi baru (`3a10`, `3a20`, `3a30`, `3b`, ...), pastikan Anda **selalu kembali ke `main` (`git checkout main`)** terlebih dahulu sebelum membuat branch baru (`git checkout -b versi-3aXX`), agar tiap branch berdiri bersih dari titik awal yang sama!

1. Pastikan posisi Anda berada di `main`, lalu buat branch khusus versi yang sedang dikerjakan (contoh Versi `3a10`):
   ```powershell
   git checkout main
   git checkout -b versi-3a10
   ```
2. Letakkan berkas Java hasil pengerjaan Anda di folder tersebut dengan nama resmi:
   `Program_Kasir_3a10_22081010099.java`
3. Kompilasi dan jalankan dulu di terminal untuk memastikan bebas error:
   ```powershell
   javac -encoding UTF-8 Program_Kasir_3a10_22081010099.java
   java -Dfile.encoding=UTF-8 Program_Kasir_3a10_22081010099
   ```
4. Upload ke branch `versi-3a10` di GitHub:
   ```powershell
   git add Program_Kasir_3a10_22081010099.java
   git commit -m "feat: implementasi awal Program Kasir Versi 3a10 (Java)"
   git push -u origin versi-3a10
   ```
5. Saat mengerjakan versi selanjutnya (`3a20`), ulangi pola yang sama dari `main`:
   ```powershell
   git checkout main
   git checkout -b versi-3a20
   git add Program_Kasir_3a20_22081010099.java
   git commit -m "feat: implementasi Program Kasir Versi 3a20 Multi-Class (Java)"
   git push -u origin versi-3a20
   ```

### 5.2 Pelaporan Link Branch & Pengumpulan Resmi di Google Classroom
Setiap kali Anda menyelesaikan dan melakukan `git push` untuk suatu versi (`versi-3a10`, `versi-3b20`, `versi-3c20`, dst.), selesaikan dua langkah pelaporan berikut:

1. **Isi Form Pengumpulan Link Branch GitHub (untuk Rekap & Audit Kode Dosen):**  
   👉 **[Form Pengumpulan Link Repo & Branch GitHub — PBO 2026](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**  
   - Pilih **Kelas**, ketik **NPM** & **Nama Mahasiswa**.
   - Ketik **Versi Tugas** yang dikumpulkan (misal `versi-3a10`, atau pisah dengan koma bila mengumpulkan beberapa versi sekaligus: `versi-3a10, versi-3a20`).
   - Tempel **URL Branch** Anda (misal `https://github.com/<username>/PBO-2026-<NPM>/tree/versi-3a10`; jika lebih dari 1 versi, pisahkan per baris baru / Enter).
2. **Serahkan Tugas pada Google Classroom (`+ Tambah atau buat`):**  
   Pada halaman tugas Google Classroom versi terkait, klik tombol **`+ Tambah atau buat` (*Add or create*)** lalu lampirkan tepat **2 item**:
   - **Tautan (`Link`):** URL langsung menuju branch GitHub versi terkait (`https://github.com/<username>/PBO-2026-<NPM>/tree/versi-<kode>`).
   - **File (`File`):** Berkas nota **`struk_*.txt`** hasil ekspor nyata saat program Anda dijalankan *(tidak perlu mengunggah screenshot ataupun membuat PDF)*.
   - Klik **Serahkan (*Turn in*)**.

---

## 6. Melihat File, Berpindah Branch, & Memperbarui (*Update*) Revisi

### 6.1 Memeriksa Daftar Branch & File di Web GitHub
1. Buka halaman repo Anda di browser, klik tombol dropdown branch (`main ▼`) di sebelah kiri atas daftar file. Anda akan melihat branch `main`, `versi-3a10`, `versi-3a20`, dst.

![Dropdown Switch Branch di GitHub Menampilkan Daftar Branch per Versi](./assets/github_tutorial/05_daftar_branch_per_versi.png)  
*Gambar 5: Menu dropdown **Switch branches/tags** menampilkan branch terpisah per versi.*

2. Klik **`versi-3a10`** dari daftar tersebut untuk melihat berkas `Program_Kasir_3a10_22081010099.java`.

![Isi Branch versi-3a10 di Web GitHub](./assets/github_tutorial/06_isi_branch_versi_3a10.png)  
*Gambar 6: Halaman repository pada branch `versi-3a10` menampilkan file tugas Java yang sudah terunggah.*

### 6.2 Memperbarui (*Update*) File yang Sudah Terunggah
Jika Anda perlu memperbaiki kode pada versi tertentu, **jangan buat repository baru**. Edit saja di branch versi tersebut lalu kirim commit pembaruan:
```powershell
git checkout versi-3a10
# ... Edit & uji ulang Program_Kasir_3a10_22081010099.java di VS Code ...
git add Program_Kasir_3a10_22081010099.java
git commit -m "fix: perbarui catatan revisi & verifikasi Blackbox Versi 3a10"
git push origin versi-3a10
```
Pada web GitHub, klik **Commits** untuk melihat riwayat perubahan Commit #1 → Commit #2, dan klik nama file `.java` untuk memeriksa baris kode terbaru!

![Riwayat Commit Revisi di Branch versi-3a10](./assets/github_tutorial/07_riwayat_commit_revisi.png)  
*Gambar 7: Halaman **Commits** pada branch `versi-3a10` merekam riwayat perubahan bertahap.*

![Tampilan Kode Sumber Java Hasil Update di Web GitHub](./assets/github_tutorial/08_kode_hasil_update_github.png)  
*Gambar 8: Berkas `Program_Kasir_3a10_22081010099.java` versi terbaru langsung terbaca rapi di web GitHub.*

---

## 7. Cheat Sheet Perintah & Troubleshooting Masalah Umum

### 7.1 Cheat Sheet Harian Mahasiswa
| Tujuan Aktivitas | Perintah Terminal |
| :--- | :--- |
| Cek posisi branch & file yang berubah | `git status` dan `git branch` |
| Ambil perubahan terbaru dari GitHub ke laptop | `git pull` |
| Pindah ke branch `main` | `git checkout main` |
| Buat branch baru untuk versi baru (dari `main`) | `git checkout main` lalu `git checkout -b versi-3a20` |
| Pindah ke branch lama untuk revisi | `git checkout versi-3a10` |
| Simpan & upload perubahan ke GitHub | `git add <nama_file.java>` → `git commit -m "pesan"` → `git push` |

### 7.2 Solusi Masalah Umum Saat Upload ke GitHub
| Masalah / Error | Penyebab | Solusi Cepat |
| :--- | :--- | :--- |
| `Permission denied` / `Repository not found` saat `git push` | Salah login akun GitHub di Credential Manager Windows atau typo URL `.git`. | Buka **Windows Credential Manager → Windows Credentials**, hapus entri `git:https://github.com`, lalu `git push` lagi dan login ulang lewat browser. |
| File `.class` ikut terunggah ke GitHub | Lupa membuat `.gitignore` sebelum `git add .`. | Tambahkan `*.class` ke `.gitignore`, lalu jalankan `git rm --cached *.class` → commit → push. |
| Terlanjur mengedit file versi baru di dalam branch versi lama / `main` | Lupa menjalankan `git checkout main` sebelum `git checkout -b versi-baru`. | Jika belum commit: jalankan `git stash` → `git checkout main` → `git checkout -b versi-baru` → `git stash pop`. |
| `! [rejected] ... (fetch first)` saat push | Ada perubahan di web GitHub (misal edit lewat browser) yang belum ditarik ke laptop. | Jalankan `git pull --rebase origin <nama_branch>` lalu ulangi `git push`. |
