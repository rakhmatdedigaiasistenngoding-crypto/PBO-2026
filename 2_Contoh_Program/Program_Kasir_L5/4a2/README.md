# Warung Makmur Jaya — Versi 4a2 (Bootstrap 5.3.3 Lokal)

Cabang UI dari **Versi 4a1** *(folder `4a/`)* yang menggunakan **Bootstrap 5.3.3** secara **100% offline** (`./vendor/bootstrap.min.css`, tanpa CDN eksternal dan tanpa build step).

> **Catatan Penamaan Label (`4a1` = Folder `4a/`):** Cabang Native CSS diberi label **`4a1`** agar urut dengan **`4a2`** dan **`4a3`**, sedangkan nama folder & URL tetap dipertahankan `4a/` supaya tautan lama & GitHub Pages tidak rusak.
>
> **Catatan Kebijakan Seri 4:** Contoh referensi utuh (*Full Working Demo*) **tanpa tugas wajib mahasiswa**, tanpa *The Missing Code*, dan tanpa akhiran `_<NPM>`.

## Perbandingan 3 Varian Seri 4a

| **Aspek** | **Versi `4a1` (folder `4a/`)** | **Versi `4a2` (Folder Ini)** | **Versi `4a3`** |
| :--- | :--- | :--- | :--- |
| **Pendekatan CSS** | Vanilla CSS (`styles.css`) | **Bootstrap 5.3.3 Lokal** + tema UTI | Tailwind CSS Statis (Utility-First) |
| **Engine JS (Model + Controller)** | `app.js` (2.709 baris, OOP + FP) | **Identik** (`wmj_v4a2_*`) | Identik (`wmj_v4a3_*`) |
| **Ketergantungan Internet / CDN** | 0% (Offline) | **0% (Offline)** | 0% (Offline) |
| **Kunci `localStorage`** | `wmj_v4a_*_v1` | `wmj_v4a2_*_v1` | `wmj_v4a3_*_v1` |
| **Penjelasan Kode Baris-per-Baris** | [penjelasan.html](../4a/penjelasan.html) | **[penjelasan.html](./penjelasan.html) (mandiri + Bootstrap 5 vs 4a1)** | [penjelasan.html](../4a3/penjelasan.html) |

## Materi Penjelasan Mandiri (`./penjelasan.html`)
Buka [`penjelasan.html`](./penjelasan.html) (khususnya tab **CSS & Bootstrap 5**) untuk mempelajari:
- Apa itu CSS Framework, filosofi *Component-Based* Bootstrap 5, alasan dipilih, kelebihan & kekurangan, serta **kapan Native `4a1` lebih baik**.
- Perbandingan lengkap **`4a1` (Native) vs `4a2` (Bootstrap 5) vs `4a3` (Tailwind CSS)**.
- Wawasan **6 framework CSS lainnya**: Bulma, Foundation, Pico CSS, Materialize/Material Web, Tabler/UIkit, dan DaisyUI/UnoCSS (karakter, kapan dipakai, dan bedanya vs 3 versi kita).
- Bedah kode *side-by-side* langsung terhadap `4a1` Native (Kenapa, Untuk Apa, Bagaimana, & Manfaat/Improvement) beserta batas framework yang tetap membutuhkan CSS kustom.

## Cara Menjalankan
- Buka langsung [`index.html`](./index.html) di browser (berjalan penuh melalui `file://`), atau buka melalui [Portal Seri 4](../index.html).
- Seluruh 20 produk (`BRG01`–`BRG20`), 5 pelanggan (default `PLG-05` Umum tanpa nama & `PLG-04` Bu Dewi 12.500 poin), scroll etalase mandiri sejajar kasir, hover wheel scroll, estimasi kembalian live, filter waktu riwayat 7 kolom, cetak nota saja, dan ekspor `.txt` berfungsi penuh.

Pengembang Materi: **Rakhmat Dedi G** · PBO 2026
