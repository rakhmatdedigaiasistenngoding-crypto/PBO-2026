# PANDUAN PENGGUNAAN ASISTEN PENDAMPING BELAJAR AI — PBO 2026
## Berbasis **NotebookLM** (`Asisten Belajar PBO 2026 — Warung Makmur Jaya & Modul PBO`)

- **Tautan Akses Langsung (1-Klik, Publik untuk Pemilik Link):** https://notebook.google.com/notebook/2c41fa5b-3937-4298-b9b4-40661971e7ed
- **Cakupan Basis Pengetahuan:** **28 sumber resmi** (spesifikasi & soal `1a`–`3f20`, referensi `4a1`–`4a3`, panduan GitHub, & modul PDF PBO).
- **Peran AI Terpasang Otomatis:** Instruksi **Tutor Socratic Anti-Joki** sudah dipasang langsung pada fitur *Konfigurasi Chat → Kustom* di dalam NotebookLM agar setiap mahasiswa mendapat pengalaman bimbingan yang seragam tanpa memerlukan akun berbayar/Pro.

> [!NOTE]
> **Privasi & Kebersihan Riwayat Chat (Tidak Tercampur Antar Mahasiswa):**
> - Riwayat percakapan (*chat history*) di NotebookLM bersifat **100% privat dan terisolasi per akun Google**. Mahasiswa lain (maupun dosen) **tidak dapat melihat** pertanyaan atau riwayat obrolan Anda — yang dibagikan bersama hanyalah **28 sumber dokumen resmi** dan konfigurasi gaya tutornya.
> - **Opsional — Buat Salinan Pribadi:** Jika Anda ingin menambahkan catatan belajar pribadi, berkas proyek kelompok sendiri, atau menautkannya ke *Keahlian / Skill* Gemini pribadi, klik menu **`...` (titik tiga) → `Salin notebook`** (*Copy notebook*) ke akun Google masing-masing.
> - *(Catatan teknis: Google telah memigrasikan fitur Gemini Gems menjadi **Keahlian / Skills**, dan berbagi tautan publik untuk Skill yang melampirkan NotebookLM saat ini belum diaktifkan di antarmuka Google. Oleh karena itu, tautan publik **NotebookLM** ini menjadi jalur resmi paling praktis dan seragam bagi seluruh mahasiswa.)*

*(Tautan akses & panduan ini juga tersedia pada topik **Tugas Kelompok** di Google Classroom masing-masing kelas.)*

---

## 1. Cara Menggunakan & Mengoptimalkan NotebookLM Secara Maksimal

Agar hasil belajar jauh lebih tajam (bukan sekadar tanya jawab umum), manfaatkan 4 fitur utama NotebookLM berikut:

### A. Filter Sumber di Panel Kiri (`28 Sumber`) — Biar Jawaban Fokus
- Di panel kiri (**Sumber**), Anda bisa **mencentang / melepas centang** dokumen tertentu sebelum bertanya.
- **Contoh strategi cepat:**
  - Sedang belajar **Dasar PBO & UML** → centang sumber `02_PBO2026_Teori_Transisi...` + modul PDF terkait.
  - Sedang mengerjakan **Seri 3 (`3a10`–`3f20`)** → centang `03_PBO2026_Spesifikasi...` dan `04_PBO2026_Spesifikasi...` + PDF topik (Inheritance / Polymorphism / Abstraction / Exception).
  - Sedang mengeksplorasi **Website Seri `4a` (`4a1`–`4a3`)** → centang `05_PBO2026_Seri_4a...`.
  - Sedang menyusun **Tugas Kelompok** → centang `01_PBO2026_Kurikulum...` + modul PBO yang paling sesuai dengan studi kasus kelompok.
- Semakin spesifik sumber yang dicentang, semakin presisi jawaban dan rujukan AI-nya.

### B. Bertanya Efektif & Cek Sitasi Asli di Panel Tengah (**Obrolan**)
- **Gunakan konteks jelas:** sebutkan bahasa pemrograman, nomor versi (mis. `3c20`), atau topik spesifik.
- **Saat debugging error:** tempelkan **pesan error lengkap** + **10–20 baris kode terkait** (bukan satu file panjang penuh).
- **Selalu klik nomor sitasi** (ikon angka kecil di ujung kalimat jawaban) untuk memastikan AI mengutip aturan/modul resmi yang benar — jangan menelan mentah-mentah tanpa cek.

### C. Buat Salinan Pribadi (`Salin notebook`) untuk Proyek Kelompok
- Untuk menyimpan catatan pribadi, mengunggah draf kode/README proyek kelompok sendiri, atau membuka penuh fitur generator **Studio**, klik menu **`...` (titik tiga) di kanan atas → `Salin notebook` (*Copy notebook*)** ke akun Google masing-masing.
- **Tips kolaborasi kelompok:** cukup 1 salinan bersama per kelompok atau masing-masing anggota punya salinan sendiri agar bahan diskusi dan riwayat belajar tetap rapi. *(Jangan unggah password, token GitHub/PAT, atau data pribadi sensitif!)*

### D. Optimalkan Fitur Panel Kanan (**Studio**) untuk Belajar & Presentasi
*(Jika tombol generator Studio tampak terkunci pada tampilan berbagi, lakukan **`Salin notebook`** terlebih dahulu ke akun pribadi Anda.)*
- **Ringkasan Audio (*Audio Overview*):** dengarkan diskusi ringkas materi PBO seperti *podcast* saat perjalanan atau sebelum kelas.
- **Peta Pikiran (*Mind Map*):** lihat hubungan konsep besar (Class → Enkapsulasi → Inheritance → Polimorfisme → Abstraksi).
- **Kartu Tanya (*Flashcards*) & Kuis:** uji hafalan dan pemahaman konsep secara aktif sebelum ujian atau sesi tanya jawab dosen.
- **Laporan / Panduan Belajar:** buat rangkuman terstruktur 1 halaman untuk contekan belajar kelompok.
- **Slide Presentasi / Infografis / Ringkasan Video:** jadikan kerangka visual awal untuk membantu menyusun presentasi Tugas Kelompok minggu depan (**27–31 Desember 2026**).

---

## 2. Contoh Prompt yang Dianjurkan (Belajar Maksimal, Bukan Copas)

| Jenis Bantuan | Contoh Prompt yang Dianjurkan |
| :--- | :--- |
| **Pahami Konsep PBO** | *"Bantu jelaskan bedanya `abstract class` dan `interface` di versi `3d10`–`3d30` pakai analogi sehari-hari."* |
| **Baca Error Compiler / Runtime** | *"Ini potongan kode saya dan pesan error `cannot find symbol` di baris 42. Bagian mana yang harus saya cek dan kenapa?"* |
| **Rancang Tugas Kelompok** | *"Kelompok saya (3 orang) mau bikin aplikasi Laundry Express setara Seri 3. Bantu kami mengkritisi apakah rancangan kelas induk dan subclass kami sudah menerapkan polimorfisme dengan benar."* |
| **Bandingkan Pendekatan CSS (`4a`)** | *"Kapan kelompok kami sebaiknya pakai Native CSS (`4a1`), Bootstrap 5 (`4a2`), atau Tailwind CSS (`4a3`) untuk proyek web sederhana?"* |
| **Pembagian Kerja & GitHub Kelompok** | *"Kami bertiga mengerjakan sistem pemesanan kafe. Beri saran pembagian tugas class/modul dan urutan branch GitHub agar tidak mudah merge conflict."* |
| **Latihan Q&A Sebelum Presentasi** | *"Berikan 5 pertanyaan sulit yang mungkin ditanyakan dosen saat presentasi proyek PBO kelompok kami, lengkap dengan poin kunci yang harus kami siapkan."* |

---

## 3. Batasan Asisten (Aturan Anti-Joki)
- Asisten **sengaja diatur** untuk **tidak memberikan jawaban lengkap** bagian *The Missing Code*, tidak menuliskan variabel `_<NPM>` Anda, dan tidak membuatkan seluruh kode tugas kelompok dari nol.
- Jika Anda bertanya langsung *"Buatkan program Kasir `3c20` lengkap"*, asisten akan menolak sopan lalu memecahnya menjadi **langkah konsep, analogi, dan pertanyaan pemandu**.
- **Wajib verifikasi mandiri:** Selalu kompilasi, uji langsung di VS Code/browser, dan rujuk kembali dokumen resmi di repositori atau sumber di NotebookLM.

---

## 4. Tautan Materi Resmi Terkait
- **Tugas Tambahan Kelompok (Maks. 3 Orang):** [Tugas_Tambahan_Kelompok_PBO_2026.md](./Tugas_Tambahan_Kelompok_PBO_2026.md)
- **Dasar Teori PBO & UML:** [PANDUAN_TRANSISI_MENUJU_PBO.md](./PANDUAN_TRANSISI_MENUJU_PBO.md)
- **Panduan Kolaborasi GitHub & GitHub Pages:** [PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md](../PANDUAN_KOLABORASI_GITHUB_DAN_PAGES.md)
- **Portal Website Seri 4a (`4a1`, `4a2`, `4a3`):** [Program_Kasir_L5/index.html](../2_Contoh_Program/Program_Kasir_L5/index.html)
