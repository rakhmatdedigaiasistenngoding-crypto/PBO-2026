# Warung Makmur Jaya — Versi 4a3 (Tailwind CSS Statis)

Cabang UI dari **Versi 4a1** *(folder `4a/`)* yang menggunakan pendekatan **Utility-First ala Tailwind CSS v3.4** melalui stylesheet statis offline (`./vendor/tailwind-static.css`, tanpa Play CDN JavaScript dan tanpa Node build step).

> **Catatan Penamaan Label (`4a1` = Folder `4a/`):** Cabang Native CSS diberi label **`4a1`** agar urut dengan **`4a2`** dan **`4a3`**, sedangkan nama folder & URL tetap dipertahankan `4a/` supaya tautan lama & GitHub Pages tidak rusak.
>
> **Catatan Kebijakan Seri 4:** Contoh referensi utuh (*Full Working Demo*) **tanpa tugas wajib mahasiswa**, tanpa *The Missing Code*, dan tanpa akhiran `_<NPM>`.

## Perbandingan 3 Varian Seri 4a

| **Aspek** | **Versi `4a1` (folder `4a/`)** | **Versi `4a2`** | **Versi `4a3` (Folder Ini)** |
| :--- | :--- | :--- | :--- |
| **Pendekatan CSS** | Vanilla CSS (`styles.css`) | Bootstrap 5.3.3 Lokal | **Tailwind CSS Statis (Utility-First)** |
| **Engine JS (Model + Controller)** | `app.js` (2.709 baris, OOP + FP) | Identik (`wmj_v4a2_*`) | **Identik** (`wmj_v4a3_*`) |
| **Ketergantungan Internet / CDN** | 0% (Offline) | 0% (Offline) | **0% (Offline)** |
| **Kunci `localStorage`** | `wmj_v4a_*_v1` | `wmj_v4a2_*_v1` | `wmj_v4a3_*_v1` |
| **Penjelasan Kode Baris-per-Baris** | [penjelasan.html](../4a/penjelasan.html) | [penjelasan.html](../4a2/penjelasan.html) | **[penjelasan.html](./penjelasan.html) (mandiri + Tailwind vs 4a1)** |

## Catatan Edukatif Tailwind Offline
`vendor/tailwind-static.css` menyediakan Preflight + utility class statis yang kompatibel dengan penulisan class Tailwind CSS v3.4 (`grid`, `flex`, `sm:/md:/lg:/xl:`, `rounded-xl`, `p-4`, `gap-3`, dll.) sehingga aplikasi berjalan cepat dan aman melalui `file://` maupun **GitHub Pages** tanpa skrip kompilasi runtime di browser.

## Materi Penjelasan Mandiri (`./penjelasan.html`)
Buka [`penjelasan.html`](./penjelasan.html) (khususnya tab **CSS & Tailwind CSS**) untuk mempelajari:
- Apa itu CSS Framework, filosofi *Utility-First* Tailwind CSS, alasan dipilih, kelebihan & kekurangan, serta **kapan Native `4a1` lebih baik**.
- Perbandingan lengkap **`4a1` (Native) vs `4a2` (Bootstrap 5) vs `4a3` (Tailwind CSS)**.
- Wawasan **6 framework CSS lainnya**: Bulma, Foundation, Pico CSS, Materialize/Material Web, Tabler/UIkit, dan DaisyUI/UnoCSS (karakter, kapan dipakai, dan bedanya vs 3 versi kita).
- Bedah kode *side-by-side* langsung terhadap `4a1` Native (Kenapa, Untuk Apa, Bagaimana, & Manfaat/Improvement), catatan jujur bundle statis offline vs Tailwind CLI, serta batas utility-first.

## Cara Menjalankan
- Buka langsung [`index.html`](./index.html) di browser, atau buka melalui [Portal Seri 4](../index.html).
- Seluruh fitur kasir, OOP, FP, MVC, filter waktu riwayat, hover wheel scroll, dan cetak/unduh nota identik 100% dengan Versi `4a1`.

Pengembang Materi: **Rakhmat Dedi G** · PBO 2026
