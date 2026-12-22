# Panduan Lengkap Instalasi & Setup VS Code untuk 9 Bahasa Pemrograman (PBO 2026)

> [!IMPORTANT]
> **Prinsip Panduan Ini: Ramah Pemula, Mulai dari yang Anda Butuhkan!**  
> Visual Studio Code (VS Code) secara bawaan hanyalah editor teks pintar — ia **belum memiliki compiler atau mesin eksekusi kode** di dalamnya.  
> **Kabar baiknya:** Anda **TIDAK PERLU** menginstal ke-9 bahasa sekaligus di hari pertama!  
> - **Khusus Mahasiswa Seri 3+ (PBO Murni):** Anda hanya perlu menginstal **Java (OpenJDK 17+)** karena bahasa resmi tugas Anda adalah **Java**.  
> - **Mahasiswa Seri 1 & 2 (Prosedural):** Cukup instal **C++** atau **Python** sesuai bahasa yang Anda ikuti di kelas.  
> - Bahasa lainnya dapat Anda tambahkan kapan saja secara bertahap saat ingin membandingkan implementasi antar-bahasa.

*(Versi cetak rapi berformat PDF siap unduh tersedia pada berkas [`PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.pdf`](./PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.pdf)).*

---

## Daftar Isi
1. [Bab 1: Instalasi Visual Studio Code (Langkah Demi Langkah GUI Windows)](#bab-1-instalasi-visual-studio-code-langkah-demi-langkah-gui-windows)
2. [Bab 2: Mengenal Antarmuka VS Code & Cara Mencari Terminal Terintegrasi](#bab-2-mengenal-antarmuka-vs-code--cara-mencari-terminal-terintegrasi)
3. [Bab 3: Membuka Folder Proyek & Memahami Terminal Layar Hitam](#bab-3-membuka-folder-proyek--memahami-terminal-layar-hitam)
4. [Bab 4: Setup Bahasa Utama — Java (OpenJDK 17) [Wajib Seri 3+]](#bab-4-setup-bahasa-utama--java-openjdk-17-wajib-seri-3)
5. [Bab 5: Setup 8 Bahasa Pemrograman Lainnya (Lengkap dengan Tampilan Terminal)](#bab-5-setup-8-bahasa-pemrograman-lainnya-lengkap-dengan-tampilan-terminal)
6. [Bab 6: Pengaturan VS Code Agar Nyaman Membaca Materi (Mermaid & Lipat Kode)](#bab-6-pengaturan-vs-code-agar-nyaman-membaca-materi-mermaid--lipat-kode)
7. [Bab 7: Kamus Troubleshooting Masalah Umum Pemula](#bab-7-kamus-troubleshooting-masalah-umum-pemula)

---

## Bab 1: Instalasi Visual Studio Code (Langkah Demi Langkah GUI Windows)

Untuk mahasiswa pemula, ikuti jalur instalasi grafis (installer) resmi berikut:

### 1.1 Mengunduh Berkas Installer
1. Buka peramban web (Chrome / Edge / Firefox) dan kunjungi situs resmi: **`https://code.visualstudio.com/`**.
2. Klik tombol biru besar bertuliskan **Download for Windows (Stable Build)**.
3. Berkas installer bernama `VSCodeUserSetup-x64-<versi>.exe` akan otomatis terunduh ke folder `Downloads` komputer Anda.

### 1.2 Menjalankan Wizard Instalasi & Memilih Opsi Kritis
1. Buka folder `Downloads`, lalu klik dua kali berkas installer VS Code yang baru saja diunduh.
2. **Layar License Agreement:** Pilih bulatan **"I accept the agreement"**, lalu klik **Next**.
3. **Layar Select Destination Location:** Biarkan folder bawaan (default), klik **Next**.
4. **Layar Select Start Menu Folder:** Biarkan default, klik **Next**.
5. **Layar Select Additional Tasks (BAGIAN SANGAT PENTING!):**  
   Perhatikan baik-baik kotak centang pada layar ini:
   - [x] **Create a desktop icon** (Membuat ikon pintas di Desktop).
   - [x] **Add "Open with Code" action to Windows Explorer file context menu** (Klik kanan pada file langsung bisa dibuka di VS Code).
   - [x] **Add "Open with Code" action to Windows Explorer directory context menu** (Klik kanan pada folder langsung bisa dibuka di VS Code).
   - [x] **Register Code as an editor for supported file types**.
   - [x] **Add to PATH (requires shell restart) &mdash; [WAJIB CENTANG]**.

![Pilihan Kotak Centang Select Additional Tasks pada Installer VS Code](./assets/vscode_tutorial/01_vscode_installer_tasks.png)  
*Gambar 1: Pastikan kelima kotak centang, terutama **Add to PATH** dan **Open with Code**, dalam kondisi tercentang sebelum melanjutkan.*

> [!CAUTION]
> Jika opsi **"Add to PATH"** tidak tercentang, terminal di komputer Anda tidak akan mengenali perintah `code`, dan ekstensi compiler nantinya akan kesulitan mendeteksi direktori kerja!

6. Klik tombol **Install**, tunggu proses pemasangan hingga baris warna hijau penuh.
7. Pada layar terakhir, biarkan kotak **"Launch Visual Studio Code"** tercentang, lalu klik **Finish**. Jendela VS Code pertama kali akan menyala di layar Anda.

*(Alternatif Satu Baris bagi yang Sudah Terbiasa dengan PowerShell / Winget):*
```powershell
winget install Microsoft.VisualStudioCode
```

---

## Bab 2: Mengenal Antarmuka VS Code & Cara Mencari Terminal Terintegrasi

Bagi mahasiswa yang baru pertama kali menggunakan VS Code, antarmukanya mungkin tampak ramai dan membingungkan. Mari kenali 5 bagian utamanya:

![Peta Antarmuka Lengkap Visual Studio Code](./assets/vscode_tutorial/02_vscode_ui_overview.png)  
*Gambar 2: Bagian-bagian antarmuka VS Code: (1) Menu Bar atas, (2) Activity Bar kiri, (3) Sidebar Explorer, (4) Editor Kode tengah, dan (5) Terminal Terintegrasi bawah.*

1. **Menu Bar (Paling Atas):** Deretan menu utama Windows: `File`, `Edit`, `Selection`, `View`, `Go`, `Run`, **`Terminal`**, dan `Help`.
2. **Activity Bar (Bilah Samping Kiri):** Berisi ikon-ikon besar:
   - 📄 **Explorer (`Ctrl + Shift + E`):** Melihat pohon file dan folder proyek Anda.
   - 🔍 **Search (`Ctrl + Shift + F`):** Mencari teks di seluruh folder.
   - 🔀 **Source Control (`Ctrl + Shift + G`):** Integrasi Git & GitHub.
   - 🐞 **Run & Debug (`Ctrl + Shift + D`):** Pengujian langkah demi langkah.
   - 🧩 **Extensions (`Ctrl + Shift + X`):** Tempat memasang dukungan bahasa (Java, Python, C++, dll.).
3. **Sidebar / Explorer:** Menampilkan daftar berkas di dalam folder yang sedang Anda buka.
4. **Editor Area (Tengah):** Ruang utama tempat Anda membaca dan mengetik baris kode program.
5. **Panel Bawah (Integrated Terminal):** Tempat menjalankan perintah compiler dan melihat hasil eksekusi program.

---

### Cara Mencari & Membuka Terminal VS Code (Sangat Detail)

Banyak mahasiswa pemula kebingungan: *"Di mana saya harus mengetik perintah `javac` atau `python`?"*. Jawabannya adalah di **Terminal Terintegrasi (Integrated Terminal)** di bagian bawah VS Code.

Berikut **2 cara paling mudah dan cepat** untuk memunculkannya:

![2 Cara Membuka Terminal Terintegrasi di VS Code](./assets/vscode_tutorial/03_cara_buka_terminal.png)  
*Gambar 3: Membuka terminal melalui Menu Bar atas (Cara 1) atau Tombol Pintas Keyboard (Cara 2).*

#### Cara 1: Lewat Menu Bar Atas (Paling Mudah Diingat)
1. Arahkan kursor mouse ke deretan menu di pojok kiri atas jendela VS Code.
2. Cari dan klik menu **Terminal**.
3. Pada dropdown yang terbuka, klik menu paling atas: **New Terminal**.
4. Panel hitam terminal akan seketika muncul di bagian bawah layar VS Code Anda!

#### Cara 2: Lewat Tombol Pintas Keyboard (`Ctrl + ` `) (Paling Cepat)
Anda cukup menekan dua tombol di keyboard secara bersamaan:  
**Tahan tombol `Ctrl`, lalu ketuk tombol ` ` ` (Backtick) satu kali.**

---

### Di Mana Letak Tombol Backtick (` ` `) pada Keyboard Anda?

Banyak mahasiswa pemula keliru menekan tombol tanda kutip satu (`'`) di sebelah tombol Enter. Perhatikan denah fisik keyboard berikut:

![Letak Tombol Backtick pada Tata Letak Keyboard Komputer](./assets/vscode_tutorial/04_letak_tombol_backtick.png)  
*Gambar 4: Tombol Backtick (` ` `) dan Tilde (`~`) terletak persis di bawah tombol Esc dan di sebelah kiri angka 1.*

- **Patokan Tombol Backtick:**
  1. Cari tombol **`Esc`** di pojok paling kiri atas keyboard Anda.
  2. Turun **tepat satu baris di bawah tombol `Esc`** &mdash; di situlah letak tombol **Backtick (` ` `)**!
  3. Tombol ini berada persis di sebelah kiri tombol angka **`1`**, dan di atas tombol **`Tab`**.
  4. Tekan tombol **`Ctrl`** (di pojok kiri bawah keyboard) bersamaan dengan tombol **` ` `** tersebut. Setiap kali Anda menekannya, panel terminal bawah akan otomatis terbuka atau tertutup.

*(Metode Tambahan: Anda juga bisa menekan `Ctrl + Shift + P` untuk membuka Command Palette, lalu ketik `View: Toggle Terminal` dan tekan Enter).*

---

## Bab 3: Membuka Folder Proyek & Memahami Terminal Layar Hitam

> [!WARNING]
> **Kebiasaan Buruk Pemula: Hanya Membuka 1 File Saja!**  
> Jangan pernah membuka file kode dengan cara klik dua kali file `.java` dari desktop tanpa membuka foldernya. Jika Anda hanya membuka 1 file, terminal tidak akan tahu di mana folder proyek Anda berada, sehingga pembacaan database berkas (seperti `katalog_master.csv`) akan **pasti menghasilkan error file not found**!

### 3.1 Cara Benar Membuka Folder di VS Code
1. Pada menu atas VS Code, klik **File &rarr; Open Folder...** (atau tekan tombol pintas `Ctrl + K` lalu `Ctrl + O`).
2. Masuk ke folder modul yang ingin dipelajari, contoh:  
   `D:\OneDrive\Documents\Ngajar\Materi\PBO\Contoh-contoh Program\PBO 2026\2_Contoh_Program\Program_Kasir_L5\3a10\`
3. Klik tombol **Select Folder**.
4. Struktur file sekarang akan rapi tersaji pada panel **Explorer** di sebelah kiri.

---

### 3.2 Memahami Anatomi Terminal Layar Hitam (PowerShell)

Setelah folder dibuka dan Anda memunculkan terminal (`Ctrl + ` `), panel bawah akan menampilkan layar konsol bergaya gelap:

![Tampilan Layar Hitam Terminal Terintegrasi VS Code](./assets/vscode_tutorial/05_terminal_terbuka_powershell.png)  
*Gambar 5: Tampilan terminal terintegrasi VS Code dengan latar belakang hitam dan teks putih/biru muda.*

Berikut tampilan simulasi terminal sesungguhnya:

<div style="background:#0c0c0c; border:1.5px solid #27272a; border-radius:8px; padding:14px 18px; font-family:'Cascadia Code', Consolas, monospace; font-size:12px; color:#f4f4f5; line-height:1.5; margin:16px 0; box-shadow:0 8px 24px rgba(0,0,0,0.5);">
  <div style="color:#71717a; margin-bottom:10px;">
    Windows PowerShell<br>
    Copyright (C) Microsoft Corporation. All rights reserved.
  </div>
  <div>
    <span style="color:#38bdf8; font-weight:bold;">PS D:\Kuliah\PBO\Program_Kasir_L5\3a10&gt;</span> <span style="display:inline-block; width:8px; height:14px; background:#ffffff; vertical-align:middle;"></span>
  </div>
</div>

**Keterangan Elemen di Layar Terminal:**
1. **`PS`**: Singkatan dari **PowerShell**, yaitu lingkungan konsol bawaan Windows yang modern dan aman.
2. **`D:\Kuliah\PBO\Program_Kasir_L5\3a10>`**: Disebut sebagai **Prompt Direktori Kerja (Working Directory)**. Teks ini memberi tahu Anda lokasi folder komputer tempat perintah akan dijalankan.
3. **Kursor Persegi Putih Berkedip (`█`)**: Tanda bahwa terminal sedang siap dan menunggu Anda mengetikkan perintah.

---

## Bab 4: Setup Bahasa Utama — Java (OpenJDK 17) [Wajib Seri 3+]

> [!NOTE]
> Pada Mata Kuliah PBO (khususnya mulai Versi `3a10` ke atas), bahasa resmi yang digunakan untuk latihan dan pengumpulan tugas mandiri mahasiswa adalah **Java**.

### 4.1 Mengapa Kita Membutuhkan JDK?
- **JRE (Java Runtime Environment):** Hanya untuk *menjalankan* aplikasi Java yang sudah jadi (file `.jar`).
- **JDK (Java Development Kit):** Berisi compiler resmi (**`javac`**) untuk mengubah kode sumber `.java` menjadi bytecode `.class`, sekaligus mesin eksekusi (**`java`**). Pengembang software dan mahasiswa PBO **wajib menginstal JDK**.

### 4.2 Langkah Instalasi OpenJDK 17 (Eclipse Temurin)
1. Kunjungi situs resmi penyedia OpenJDK terpercaya: **`https://adoptium.net/`**.
2. Pilih versi **Temurin 17 (LTS)** &mdash; Versi Long Term Support yang stabil dan kompatibel penuh dengan materi perkuliahan.
3. Unduh berkas installer berekstensi **`.msi`** untuk Windows x64.
4. Klik dua kali berkas `.msi` hasil unduhan untuk memulai wizard instalasi:
   - Klik **Next**.
   - Pada layar **Custom Setup**, perhatikan pohon fitur berikut:
     - 🗹 **Set JAVA_HOME variable** &rarr; Pastikan dipilih *"Will be installed on local hard drive"*.
     - 🗹 **Add to PATH** &rarr; Pastikan dipilih *"Will be installed on local hard drive"*.
   - Klik **Next &rarr; Install &rarr; Finish**.

*(Jalur Cepat Alternatif via PowerShell):*
```powershell
winget install EclipseAdoptium.Temurin.17.JDK
```

> [!CAUTION]
> **LANGKAH WAJIB SETELAH INSTALASI COMPILER:**  
> **Tutup seluruh jendela VS Code Anda sepenuhnya (klik tanda X di pojok kanan atas), lalu buka kembali!**  
> Hal ini mutlak diperlukan agar Windows memperbarui daftar variabel lingkungan (`PATH`) ke dalam VS Code.

---

### 4.3 Memasang Ekstensi Java di VS Code
1. Di VS Code, klik ikon **Extensions** pada bilah kiri (atau tekan `Ctrl + Shift + X`).
2. Pada kotak pencarian di bagian atas, ketik: **`Extension Pack for Java`** (dibuat oleh *Microsoft*).
3. Klik tombol biru **Install**. Ekstensi ini otomatis memasang pengenal sintaksis Java, auto-completion, IntelliSense, dan tombol Run interaktif.

---

### 4.4 Verifikasi Instalasi Java di Terminal Layar Hitam
Buka Terminal VS Code (`Ctrl + ` `), lalu ketik dua perintah uji berikut satu per satu:

1. Perintah cek compiler:
   ```powershell
   javac -version
   ```
2. Perintah cek runtime mesin Java:
   ```powershell
   java -version
   ```

![Tampilan Layar Terminal Saat Memverifikasi Java OpenJDK 17](./assets/vscode_tutorial/06_terminal_cek_java.png)  
*Gambar 6: Bukti verifikasi instalasi Java berhasil. Layar hitam terminal memunculkan nomor versi compiler dan runtime.*

Simulasi tampilan layar terminal jika instalasi Anda berhasil 100%:

<div style="background:#0c0c0c; border:1.5px solid #27272a; border-radius:8px; padding:14px 18px; font-family:'Cascadia Code', Consolas, monospace; font-size:12px; color:#f4f4f5; line-height:1.5; margin:16px 0; box-shadow:0 8px 24px rgba(0,0,0,0.5);">
  <div><span style="color:#38bdf8; font-weight:bold;">PS D:\Kuliah\PBO&gt;</span> <span style="background:#27272a; padding:1px 6px; border-radius:3px;">javac -version</span></div>
  <div style="color:#4ade80; margin-bottom:12px;">javac 17.0.10</div>
  
  <div><span style="color:#38bdf8; font-weight:bold;">PS D:\Kuliah\PBO&gt;</span> <span style="background:#27272a; padding:1px 6px; border-radius:3px;">java -version</span></div>
  <div style="color:#e4e4e7;">openjdk version "17.0.10" 2024-01-16</div>
  <div style="color:#e4e4e7;">OpenJDK Runtime Environment Temurin-17.0.10+7 (build 17.0.10+7)</div>
  <div style="color:#e4e4e7;">OpenJDK 64-Bit Server VM Temurin-17.0.10+7 (build 17.0.10+7, mixed mode, sharing)</div>
  
  <div style="margin-top:10px;"><span style="color:#38bdf8; font-weight:bold;">PS D:\Kuliah\PBO&gt;</span> <span style="display:inline-block; width:8px; height:14px; background:#ffffff; vertical-align:middle;"></span></div>
</div>

---

### 4.5 Mengompilasi & Menjalankan Program Kasir Java di Terminal
Sekarang mari kita uji coba program kasir contoh (misal `Program_Kasir_3a10.java`):

1. Pastikan posisi terminal berada di folder tempat berkas tersebut berada (gunakan `cd` bila perlu).
2. **Kompilasi kode sumber:**
   ```powershell
   javac -encoding UTF-8 Program_Kasir_3a10.java
   ```
   *(Perintah ini menghasilkan berkas binary `Program_Kasir_3a10.class` dan `Barang.class` di folder yang sama).*
3. **Jalankan program kasir:**
   ```powershell
   java -Dfile.encoding=UTF-8 Program_Kasir_3a10
   ```

![Menjalankan Program Kasir PBO di Layar Hitam Terminal](./assets/vscode_tutorial/07_terminal_compile_run_java.png)  
*Gambar 7: Program kasir berbasis objek berhasil dieksekusi secara interaktif langsung di dalam terminal VS Code.*

Simulasi interaksi di layar terminal hitam:

<div style="background:#0c0c0c; border:1.5px solid #27272a; border-radius:8px; padding:14px 18px; font-family:'Cascadia Code', Consolas, monospace; font-size:12px; color:#f4f4f5; line-height:1.5; margin:16px 0; box-shadow:0 8px 24px rgba(0,0,0,0.5);">
  <div><span style="color:#38bdf8; font-weight:bold;">PS D:\Kuliah\PBO\Program_Kasir_L5\3a10&gt;</span> javac -encoding UTF-8 Program_Kasir_3a10.java</div>
  <div><span style="color:#38bdf8; font-weight:bold;">PS D:\Kuliah\PBO\Program_Kasir_L5\3a10&gt;</span> java -Dfile.encoding=UTF-8 Program_Kasir_3a10</div>
  <div style="background:#141416; border:1px solid #27272a; border-radius:6px; padding:10px 14px; margin:10px 0; color:#e4e4e7;">
============================================================<br>
         WARUNG MAKMUR JAYA - SISTEM KASIR PBO              <br>
                VERSI 3a10 (CLASS BARANG)                   <br>
============================================================<br>
Menu Pilihan:<br>
1. Lihat Katalog Barang<br>
2. Tambah Barang ke Keranjang<br>
3. Tampilkan Keranjang Belanja<br>
4. Hitung Total &amp; Cetak Struk Transaksi<br>
0. Keluar dari Program<br>
------------------------------------------------------------<br>
Pilih menu [0-4]: <span style="display:inline-block; width:8px; height:14px; background:#4ade80; vertical-align:middle;"></span>
  </div>
</div>

---

## Bab 5: Setup 8 Bahasa Pemrograman Lainnya (Lengkap dengan Tampilan Terminal)

Bagi asisten praktikum, dosen, atau mahasiswa yang ingin mengeksplorasi kode pembanding dalam bahasa pemrograman lain, berikut panduan instalasi dan verifikasi terminal untuk masing-masing bahasa:

![Tampilan Cek Terminal untuk Berbagai Bahasa Pemrograman](./assets/vscode_tutorial/08_terminal_cek_bahasa_lain.png)  
*Gambar 8: Baris perintah verifikasi kesiapan compiler untuk Python, C++, Node.js, dan C#.*

---

### 5.1 Python (Python 3.12+)
Python sangat ramah pemula dan populer untuk analisis data serta backend.
1. **Unduh Installer:** Kunjungi `https://www.python.org/downloads/` lalu unduh installer Windows.
2. **Langkah Kritis Instalasi:**  
   Pada layar installer pertama, **WAJIB CENTANG kotak "Add python.exe to PATH"** di bagian paling bawah sebelum mengklik *"Install Now"*.
3. **Ekstensi VS Code:** Pasang ekstensi **`Python`** oleh *Microsoft*.
4. **Verifikasi di Terminal:**
   ```powershell
   python --version
   ```
   *Output berhasil:* `Python 3.12.x`
5. **Cara Menjalankan Kode:**
   ```powershell
   python Program_Kasir_1a.py
   ```

---

### 5.2 C++ (GCC `g++` C++17 via MSYS2 / MinGW-w64)
C++ adalah bahasa acuan performa tinggi yang digunakan pada Seri 1–2 materi praktikum.
1. **Instalasi MSYS2:** Unduh dari `https://www.msys2.org/` lalu pasang ke `C:\msys64`.
2. Buka menu Start Windows, cari dan buka **MSYS2 UCRT64**, lalu jalankan perintah pembaruan dan instalasi compiler GCC:
   ```bash
   pacman -Syu --noconfirm
   pacman -S --needed --noconfirm mingw-w64-ucrt-x86_64-gcc
   ```
3. **Mendaftarkan ke PATH Windows:**  
   Buka Start Menu &rarr; ketik *"Environment Variables"* &rarr; klik *"Edit the system environment variables"* &rarr; klik tombol *"Environment Variables..."* &rarr; pada bagian *System variables*, pilih baris `Path` lalu klik *Edit* &rarr; klik *New* dan tambahkan path:  
   `C:\msys64\ucrt64\bin`  
   Klik OK pada semua jendela, lalu restart VS Code.
4. **Ekstensi VS Code:** Pasang ekstensi **`C/C++`** oleh *Microsoft*.
5. **Verifikasi di Terminal:**
   ```powershell
   g++ --version
   ```
   *Output berhasil:* `g++ (Rev2, Built by MSYS2 project) 13.x.x`
6. **Kompilasi & Eksekusi di Terminal:**
   ```powershell
   g++ -std=c++17 -Wall -Wextra Program_Kasir_1a.cpp -o Program_Kasir_1a.exe
   .\Program_Kasir_1a.exe
   ```

---

### 5.3 JavaScript & TypeScript (Node.js LTS + `tsx`)
1. **Instalasi Node.js:** Unduh installer `.msi` versi **LTS** dari `https://nodejs.org/` lalu pasang dengan opsi default.
2. **Verifikasi di Terminal:**
   ```powershell
   node -v
   npm -v
   ```
3. **Menjalankan Berkas JavaScript (`.js`):**
   ```powershell
   node Program_Kasir_1a.js
   ```
4. **Setup TypeScript Sekali Saja (Menjalankan `.ts` secara modern):**
   Di terminal VS Code, jalankan perintah instalasi runtime TypeScript modern (`tsx`):
   ```powershell
   npm install -g tsx typescript
   ```
5. **Menjalankan Berkas TypeScript (`.ts`):**
   ```powershell
   npx tsx Program_Kasir_1a.ts
   ```

---

### 5.4 C# (.NET Framework `csc.exe` Bawaan Windows vs .NET SDK)
- **Keistimewaan Luar Biasa di Windows:** Seluruh laptop Windows 10 & 11 sudah memiliki compiler resmi C# (**`csc.exe`**) tanpa perlu mengunduh apapun!  
  Lokasinya berada di:  
  `C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe`
- Seluruh kode contoh C# Seri L5 pada repositori ini dirancang khusus agar kompatibel penuh dengan **C# 5**, sehingga bisa dikompilasi langsung menggunakan compiler bawaan Windows tersebut:
  ```powershell
  C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe /nologo /utf8output /out:Program_Kasir_1a.exe Program_Kasir_1a.cs
  .\Program_Kasir_1a.exe
  ```
- *(Opsional):* Jika Anda ingin menggunakan tooling modern `.NET SDK 8+`, instal via:
  ```powershell
  winget install Microsoft.DotNet.SDK.8
  ```

---

### 5.5 PHP 8.x CLI
1. Anda bisa memanfaatkan instalasi PHP dari paket **Laragon**, **XAMPP**, atau via Winget:
   ```powershell
   winget install PHP.PHP.8.3
   ```
2. Pastikan folder yang berisi berkas `php.exe` sudah terdaftar di `PATH` Windows.
3. **Verifikasi & Eksekusi di Terminal:**
   ```powershell
   php -v
   php Program_Kasir_1a.php
   ```

---

### 5.6 Kotlin (`kotlinc`)
1. **Syarat Mutlak:** JDK (Java Development Kit) 17+ harus sudah terpasang di komputer Anda.
2. Unduh rilis compiler Kotlin (berkas `kotlin-compiler-<versi>.zip`) dari repositori resmi GitHub `JetBrains/kotlin/releases` atau via Winget:
   ```powershell
   winget install JetBrains.Kotlin.Compiler
   ```
3. Daftarkan folder `bin` Kotlin ke dalam `PATH` Windows.
4. **Verifikasi & Eksekusi di Terminal:**
   ```powershell
   kotlinc -version
   kotlinc Program_Kasir_1a.kt -include-runtime -d Program_Kasir_1a.jar
   java -Dfile.encoding=UTF-8 -jar Program_Kasir_1a.jar
   ```

---

### 5.7 Dart SDK 3.x
1. Unduh Dart SDK dari situs resmi `https://dart.dev/get-dart` atau via Winget:
   ```powershell
   winget install Google.DartSDK
   ```
2. **Verifikasi & Eksekusi di Terminal:**
   ```powershell
   dart --version
   dart run Program_Kasir_1a.dart
   ```

---

## Bab 6: Pengaturan VS Code Agar Nyaman Membaca Materi (Mermaid & Lipat Kode)

Seluruh berkas soal, modul teori, dan arsitektur PBO 2026 dilengkapi dengan diagram alur (Flowchart), diagram kelas (Class Diagram UML), dan tabel komparasi. Atur VS Code Anda agar nyaman membacanya:

### 6.1 Memasang Ekstensi Penampil Diagram Mermaid
1. Tekan `Ctrl + Shift + X` di VS Code.
2. Cari ekstensi bernama: **`Markdown Preview Mermaid Support`** (oleh *Matt Bierner*).
3. Klik **Install**.
4. Buka berkas Markdown apa saja (contoh: `Soal_Program_Kasir_3a10.md` atau `README.md`), lalu tekan:  
   **`Ctrl + Shift + V`** (membuka tampilan pratinjau penuh) atau tekan **`Ctrl + K` lalu `V`** (membuka pratinjau berdampingan di sebelah kanan kode).  
   Seluruh diagram kotak relasi dan alur logika akan otomatis tergambar rapi!

---

### 6.2 Melipat Blok Kode Komentar Panjang (*Code Folding*)
Kode contoh pada repositori ini dilengkapi dokumentasi akademik lengkap yang mencapai 300 hingga 750 baris. Anda dapat melipat bagian dokumentasi agar bisa fokus ke baris logika inti:
- **Melipat satu bagian:** Arahkan kursor mouse ke nomor baris di tepi kiri editor, lalu klik ikon panah kecil ke bawah (**`⌄`**).
- **Tombol Pintas Melipat Semua Blok:** Tekan **`Ctrl + K`** lalu tekan **`Ctrl + 0`** (angka nol).
- **Tombol Pintas Membuka Semua Lipatan:** Tekan **`Ctrl + K`** lalu tekan **`Ctrl + J`**.

---

### 6.3 Mengaktifkan Encoding UTF-8 di PowerShell Windows
Jika simbol garis kotak (`┌ ─ ┐ │`) atau panah (`→`) di terminal tampak aneh atau rusak (*mojibake*), jalankan perintah ini satu kali di awal sesi terminal Anda:
```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
```

---

## Bab 7: Kamus Troubleshooting Masalah Umum Pemula

Berikut rangkuman solusi praktis apabila Anda menjumpai kendala saat praktikum:

| No | Pesan Error yang Muncul di Layar | Penyebab Masalah | Solusi Langkah Demi Langkah |
| :-: | :--- | :--- | :--- |
| **1** | `'javac' is not recognized as an internal or external command...` | Windows belum memperbarui variabel lingkungan sistem, atau VS Code belum ditutup setelah instalasi JDK. | **1)** Tutup semua jendela VS Code & Terminal, lalu buka lagi.<br>**2)** Jika masih belum dikenali, buka *Environment Variables*, pastikan folder `bin` JDK (mis. `C:\Program Files\Eclipse Adoptium\jdk-17...\bin`) terdaftar di dalam baris `Path`. |
| **2** | `[ERROR] File 'katalog_master.csv' tidak ditemukan!` saat menjalankan program | Anda membuka berkas program secara individu (*single file*) sehingga posisi terminal berada di folder lain. | Jangan klik buka file satu per satu. Selalu gunakan menu **File &rarr; Open Folder...** pada folder versi terkait (misal folder `3a10`), lalu buka terminal baru. |
| **3** | Skrip `npx` atau PowerShell ditolak: `File ...ps1 cannot be loaded because running scripts is disabled...` | Kebijakan keamanan default sistem operasi Windows membatasi eksekusi skrip otomatis. | Buka terminal PowerShell lalu jalankan sekali saja perintah:<br>`Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser`<br>Ketik huruf `Y` lalu tekan Enter. |
| **4** | Tombol **▶ Run** (misal ekstensi *Code Runner*) membuat program macet dan tidak bisa menerima ketikan input keyboard | *Code Runner* secara default mengalirkan output ke panel *OUTPUT* yang bersifat hanya-baca (*read-only*). | Masuk ke menu **File &rarr; Preferences &rarr; Settings**, ketik `run in terminal`, lalu beri tanda centang pada opsi **`code-runner.runInTerminal`**, atau biasakan langsung mengompilasi dari terminal bawah (`Ctrl + ` `). |
| **5** | Teks Bahasa Indonesia atau simbol di Java menghasilkan error `unmappable character for encoding cp1252` | Terminal Windows secara bawaan menggunakan sistem kode lama ANSI / cp1252. | Selalu sertakan flag encoding resmi saat kompilasi & run:<br>`javac -encoding UTF-8 <nama_file>.java`<br>`java -Dfile.encoding=UTF-8 <nama_file>` |
| **6** | Diagram alur di berkas `.md` masih berupa blok teks kode ````mermaid | Ekstensi pratinjau diagram belum aktif, atau Anda membukanya di editor teks biasa tanpa mode preview. | Pastikan ekstensi *Markdown Preview Mermaid Support* sudah terpasang, lalu tekan tombol **`Ctrl + Shift + V`** untuk beralih ke mode pratinjau grafik. |

---

> [!TIP]
> **Rekomendasi Alur Belajar Anda:**  
> 1. Mulai dengan menguasai cara membuka terminal (**`Ctrl + ` `**) dan menguji perintah **`javac -version`**.  
> 2. Jalankan contoh program kasir Java versi yang sedang dipelajari (`javac` lalu `java`).  
> 3. Jika sudah berjalan lancar, pelajari panduan berikutnya mengenai pengumpulan tugas mandiri via GitHub pada berkas [`PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md`](./PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md).
