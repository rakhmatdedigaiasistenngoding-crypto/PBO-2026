# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3c30 (Polimorfisme Lanjut: `instanceof` & *Safe Downcasting*)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: `instanceof` & *SAFE DOWNCASTING*!**  
> Pada [Soal_Program_Kasir_3c20.md](../3c20/Soal_Program_Kasir_3c20.md), Anda telah memanggil method umum (`isLayakJual()` & `hitungHargaJual()`) lewat referensi induk `Barang` (*upcasting*). Namun adakalanya sistem perlu mengakses **fitur spesifik milik subclass** (misalnya `getTanggalKadaluarsa()` milik `BarangKonsumsi`, `getKondisiKemasan()` milik `BarangRumahTangga`, atau `redeemPoin()` milik `PelangganMember`) yang tidak ada pada superclass. Di sinilah peran **`instanceof` + *Safe Downcasting*** pada **Versi 3c30**:  
> 1. Periksa tipe asli objek saat *runtime* menggunakan **`instanceof`** sebelum melakukan *casting* agar terhindar dari `ClassCastException`.  
> 2. *Downcast* `Barang` $\rightarrow$ `BarangKonsumsi` / `BarangRumahTangga` pada pencetakan detail struk & nota (`[Exp: ...]` vs `[Kemasan: ...]`).  
> 3. *Downcast* `Pelanggan` $\rightarrow$ `PelangganMember` saat checkout di `Transaksi` & `Kasir` untuk menawarkan **penukaran poin (`redeemPoin`)** secara langsung (`min 1.000 poin`, `1 poin = Rp 1`).  
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pilar Polimorfisme & Upcasting/Downcasting, **Bagian 3 baris 163–258** untuk UML Class Diagram, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3c20.md](../3c20/Soal_Program_Kasir_3c20.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3c30` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3c30_<NPM>.java`) ke branch GitHub **`versi-3c30`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3c30](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3c20](../3c20/README.md).

---

## 1. Latar Belakang Cerita

Pembeli Warung Makmur Jaya menyampaikan dua masukan penting pada struk belanja:
1. Untuk produk makanan/minuman yang mendapat diskon dekat kedaluwarsa, pembeli ingin melihat **tanggal kedaluwarsa** tercetak langsung di bawah nama barang pada struk, sedangkan untuk barang rumah tangga mereka ingin melihat **kondisi kemasannya**.
2. Pelanggan Member yang memiliki saldo minimal **1.000 poin** ingin bisa langsung **menukar poinnya menjadi potongan tagihan (`1 poin = Rp 1`)** saat membayar di kasir — bukan hanya menumpuk poin terus-menerus.

Masalahnya, keranjang `Transaksi` hanya menyimpan objek bertipe `Barang` (bukan `BarangKonsumsi`), dan kasir hanya memegang referensi `Pelanggan` (bukan `PelangganMember`). Untuk mengakses method spesifik subclass secara aman tanpa menyebabkan program *crash*, kita wajib memakai pemeriksaan **`instanceof`** sebelum melakukan ***downcasting***.

---

## 2. Analisis Kebutuhan Sistem

1. **Penambahan Method `redeemPoin(int jumlahPoin)` pada `PelangganMember`**:
   - Menukar poin dengan syarat: `jumlahPoin >= 1000` (`MIN_REDEEM_POIN`), `jumlahPoin <= this.poin`, dan `jumlahPoin > 0`.
   - Jika valid: mengurangi `this.poin -= jumlahPoin` dan mengembalikan nominal potongan Rupiah (`jumlahPoin`, karena `1 poin = Rp 1`); jika tidak valid, mengembalikan `0`.
2. **Downcasting Produk di `Transaksi` (Cetak Struk & Ekspor Nota)**:
   - Membuat helper `formatInfoKhususSubclass(Barang b)`:
     - Jika `b instanceof BarangKonsumsi` $\rightarrow$ *downcast* `(BarangKonsumsi) b` dan kembalikan `"[Info Konsumsi | Exp: " + bk.getTanggalKadaluarsa() + "]"`.
     - Jika `b instanceof BarangRumahTangga` $\rightarrow$ *downcast* `(BarangRumahTangga) b` dan kembalikan `"[Info Rumah Tangga | Kemasan: " + brt.getKondisiKemasan() + "]"`.
   - Tampilkan baris info khusus tersebut tepat di bawah setiap item pada `cetakStruk()` dan `eksporNotaBerkas()`.
3. **Downcasting Pelanggan di `Kasir` & `Transaksi` (Redeem Poin Langsung)**:
   - Sebelum meminta uang tunai pembayaran, jika `pelanggan instanceof PelangganMember`:
     - *Downcast* ke `(PelangganMember) pelanggan` untuk membaca `getPoin()`.
     - Jika `member.getPoin() >= PelangganMember.MIN_REDEEM_POIN`, tawarkan input penukaran poin (`0` jika tidak menukar, atau jumlah poin yang ingin ditukar).
     - Potongan poin mengurangi tagihan bersih (`hitungTotalAkhir() = Math.max(0, hitungTotalTagihan() - potonganPoin)`).
     - Perolehan poin baru (`prosesPoinBelanja`) dihitung dari **total akhir yang dibayar** (`totalAkhir / 100`).
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `satuan_<NPM>` pada `Barang` serta ekspansi katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
   - Menambahkan fitur **`tampilkanRingkasanAudit_<NPM>()`** di `Kasir` menggunakan `instanceof` + *downcasting* pada seluruh item etalase untuk menghitung dan mencetak ringkasan: jumlah item `BarangKonsumsi` vs `BarangRumahTangga`, jumlah barang diskon, jumlah barang `TIDAK LAYAK`, serta total saldo poin seluruh `PelangganMember`.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a (Core OOP — Selesai)**: `3a10`, `3a20`, `3a30`.
4. **Versi 3b (Pewarisan — Selesai)**: `3b10`, `3b20`.
5. 🎯 **Versi 3c (Polimorfisme)**:
   - `3c10`: Polimorfisme Statis (*Overloading*).
   - `3c20`: Polimorfisme Dinamis (`@Override` & *Dynamic Dispatch*).
   - 🎯 **Versi 3c30 (Fokus Modul Ini)**: **`instanceof` & *Safe Downcasting* (Detail Struk Subclass & Redeem Poin Member)**.
6. **Versi 3d (Abstraksi Murni)**: `3d10` (`abstract class Barang`), `3d20` (`StrategiPromo`), `3d30` (Multiple Interfaces).
7. **Versi 3e (Persistence DAO)** & **Versi 3f (Exception Handling)** & **Versi 4a (GUI MVC)**.

---

## 4. Fokus Pengembangan Versi 3c30 & Diagram Alir / Class

### Pengantar Praktis: Kenapa Butuh `instanceof` & *Safe Downcasting*? (Analogi Sehari-hari) & Bedanya dengan `3c20`

Kadang perintah umum di kelas induk (`Barang` atau `Pelanggan`) saja tidak cukup saat kita butuh fitur yang hanya dimiliki anak tertentu:

- **`instanceof` + *Safe Downcasting* = Cek Kartu Member Dulu Sebelum Buka Menu Tukar Poin:** Kasir menyapa semua pembeli dengan tipe umum `Pelanggan` (*upcasting*). Namun tombol `redeemPoin()` hanya ada di `PelangganMember`—bukan di `PelangganReguler`! Kalau kasir asal memaksa konversi tanpa cek jenisnya, program langsung error (`ClassCastException`). Karena itu kita wajib cek dulu: *"Apakah dia `instanceof PelangganMember`?"* Baru setelah dipastikan aman, kita buka akses ke method khususnya (*safe downcasting*).
- **Info Khusus di Struk:** Hal yang sama dipakai untuk mencetak `[Info Konsumsi | Exp: ...]` vs `[Info Rumah Tangga | Kemasan: ...]` tepat di bawah nama barang pada struk belanja.

| Aspek | Versi `3c20` (*Upcasting* & `Dynamic Dispatch`) | Versi `3c30` (`instanceof` & *Safe Downcasting*) |
| :--- | :--- | :--- |
| **Akses method khusus subclass** | Hanya memanggil method bersama (`isLayakJual`, `hitungHargaJual`). | Memeriksa tipe runtime via `instanceof` untuk memanggil `getTanggalKadaluarsa()`, `getKondisiKemasan()`, & `redeemPoin()`. |
| **Interaksi penukaran poin Member** | Poin baru bertambah, belum ditukar langsung saat bayar. | Member berpoin $\ge 1.000$ bisa langsung menukar poin menjadi potongan tagihan di kasir. |
| **Detail baris struk `.txt`** | Hanya nama barang, qty, harga, & subtotal. | Ditambah sub-baris `[Info Konsumsi | Exp: ...]` atau `[Info Rumah Tangga | Kemasan: ...]`. |

### A. Diagram Alir *Safe Downcasting* `instanceof` saat Checkout & Struk (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI Checkout"]) --> CekMember{"pelanggan instanceof PelangganMember?"}
    CekMember -- Tidak --> Hitung["[Potongan Poin = 0]"]
    CekMember -- Ya --> DownM["[Downcast: member = (PelangganMember) pelanggan]"]
    DownM --> CekMin{"member.getPoin() >= 1000?"}
    CekMin -- Tidak --> Hitung
    CekMin -- Ya --> Tanya[/Input Jumlah Poin Ditukar/]
    Tanya --> Redeem["[potongan = member.redeemPoin(jml)]"]
    Redeem --> HitungAkhir["[Total Akhir = max(0, Tagihan - potongan)]"]
    Hitung --> HitungAkhir
    HitungAkhir --> Bayar[/Input Tunai & Pelunasan/]
    Bayar --> Struk["[Loop Item: instanceof BarangKonsumsi / BarangRumahTangga]"]
    Struk --> Selesai(["SELESAI: Cetak Struk + Ekspor TXT"])
```

### B. Diagram Kelas (*Class Diagram* Versi 3c30 — Fokus Downcasting)

```mermaid
classDiagram
    class PelangganMember {
        - noMember : String
        - poin : int
        + redeemPoin(jumlahPoin: int) int
    }
    class Transaksi {
        - potonganPoin : int
        - poinDitukar : int
        + terapkanRedeemPoin(jumlahPoin: int) int
        + hitungTotalAkhir() int
        + formatInfoKhususSubclass(b: Barang)$ String
    }
    class Kasir {
        + tampilkanRingkasanAudit_NPM() void
    }
    Transaksi ..> PelangganMember : instanceof & downcast
    Transaksi ..> BarangKonsumsi : instanceof & downcast
    Transaksi ..> BarangRumahTangga : instanceof & downcast
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3c30

Keempat produk di bawah dipilih acak non-sekuensial dari Master `BRG01–BRG20` (mencakup status `LAYAK`, `DISKON 20%`, `DISKON 15%`, dan `TIDAK LAYAK` di kedua subclass, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Subclass | Harga Normal | Info Khusus Subclass | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG10` | Sirup Marjan Boudoin Cocopandan 460 ml | `BarangKonsumsi` | Rp 22.000 | `tgl`: `12-12-2026` (11 hari) | `Rp 17.600` (**DISKON 20%**) |
| 2 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | `BarangRumahTangga` | Rp 14.000 | `kondisi`: `RUSAK_RINGAN` | `Rp 11.900` (**DISKON 15%**) |
| 3 | `BRG04` | Tepung Terigu Serbaguna 1 kg | `BarangKonsumsi` | Rp 12.000 | `tgl`: `20-09-2027` | `Rp 12.000` (`LAYAK`) |
| 4 | `BRG18` | Deterjen Bubuk Konsentrat 800 g | `BarangRumahTangga` | Rp 19.500 | `kondisi`: `RUSAK_BERAT` | `Rp 19.500` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan kode baseline dosen **Versi 3c30** sebagai titik awal. Amati bagaimana `Transaksi` memakai `instanceof` untuk mencetak detail `BarangKonsumsi` / `BarangRumahTangga` di struk serta bagaimana `PelangganMember.redeemPoin()` dipanggil melalui *safe downcasting*, lalu lengkapi bagian yang sengaja dihilangkan sesuai matriks di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **Safe Downcasting Produk di Struk** | **DISEDIAKAN DOSEN** | Helper `formatInfoKhususSubclass(Barang)` memakai `instanceof` untuk mencetak `[Exp: ...]` atau `[Kemasan: ...]`. | Mempraktikkan *downcasting* yang aman terhadap hierarki `Barang`. |
| 2 | **`PelangganMember.redeemPoin()` & Checkout Redeem** | **DISEDIAKAN DOSEN** | Penukaran poin langsung saat checkout (`min 1.000 poin`, `1 poin = Rp 1`) jika `pelanggan instanceof PelangganMember`. | Mempraktikkan *downcasting* pada hierarki `Pelanggan`. |
| 3 | **4 Produk Baseline Lintas Subclass** | **DISEDIAKAN DOSEN** | `BRG10` (diskon 20%), `BRG19` (diskon 15%), `BRG04` (layak), & `BRG18` (`RUSAK_BERAT` ditolak). | Menguji kedua cabang `instanceof` pada dua hierarki sekaligus. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3C30-01`** | Atribut `satuan_<NPM>` & Ekspansi 10 Barang | Atribut `protected` (`String`) & Katalog | Tambahkan `protected String satuan_<NPM>` pada `Barang` (lengkapi konstruktor & etalase), lalu perluas katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`. | `satuan_<NPM>: String` | `getSatuan_<NPM>(): String` + 10 item etalase |
| **`TGS-3C30-02`** | Method `tampilkanRingkasanAudit_<NPM>()` di `Kasir` | *Instanceof & Downcasting* (`void`) | Iterasi `this.etalase` dan `this.daftarPelanggan` menggunakan `instanceof`: hitung & cetak jumlah `BarangKonsumsi`, jumlah `BarangRumahTangga`, jumlah produk bertanda kedaluwarsa $\le 14$ hari / `RUSAK_RINGAN`, jumlah tidak layak, serta total saldo poin seluruh `PelangganMember`. | *(membaca state `Kasir`)* | Tabel/ringkasan audit inventaris & poin pada penutupan shift |
| **`TGS-3C30-03`** | Integrasi Panggilan Audit & Uji Redeem | Integrasi Alur (`Kasir`) | Panggil `tampilkanRingkasanAudit_<NPM>()` di dalam `tampilkanRekapitulasiShift()`. | - | Output audit tampil otomatis saat tutup kasir |
| **`TGS-3C30-04`** | Watermarking Biodata & Verifikasi | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` ke biodata asli di Header & Footer serta uji skenario *downcasting* & redeem poin. | Input interaktif | Header, Footer, & Struk resmi `.txt` |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada class `Kasir` dengan biodata asli mahasiswa.
- Wajib tampil pada **Header Program** (awal shift) dan **Footer Program** (penutup shift).

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut satuan pada `Barang` wajib bernama `satuan_<NPM>` (contoh: `satuan_22081010099`).
- Method audit wajib bernama `tampilkanRingkasanAudit_<NPM>` (contoh: `tampilkanRingkasanAudit_22081010099`).
- Nama file pengumpulan wajib: `Program_Kasir_3c30_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Dilarang** melakukan *downcasting* `(SubClass) obj` tanpa didahului pengecekan `instanceof` (`is` di C#/Kotlin/Dart, `isinstance` di Python).
- **Dilarang** mengubah `Barang` menjadi `abstract` (materi `3d10`) atau memakai `interface` (materi `3d20`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | Setiap *downcasting* di struk, checkout, & audit didahului pemeriksaan `instanceof`? | [ ] |
| 2 | Struk belanja menampilkan `[Info Konsumsi | Exp: ...]` & `[Info Rumah Tangga | Kemasan: ...]`? | [ ] |
| 3 | Member dengan saldo $\ge 1.000$ poin bisa menukar poin langsung saat checkout (`1 poin = Rp 1`)? | [ ] |
| 4 | `satuan_<NPM>`, **10 barang**, dan `tampilkanRingkasanAudit_<NPM>()` berfungsi lengkap? | [ ] |
| 5 | Biodata asli tercetak di Header & Footer, dan file dinamai `Program_Kasir_3c30_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **`instanceof`** | Operator di Java/JS/PHP untuk memeriksa apakah suatu referensi objek benar-benar merupakan instansi dari class/subclass tertentu saat *runtime*. |
| 2 | ***Downcasting*** | Mengubah tipe referensi dari kelas induk (*superclass*) menjadi tipe kelas anak (*subclass*), misal `(PelangganMember) pelanggan`, agar method khusus subclass dapat dipanggil. |
| 3 | **`ClassCastException`** | Kesalahan *runtime* akibat memaksa *downcasting* objek ke tipe subclass yang keliru tanpa pengecekan `instanceof`. |
| 4 | ***Pattern Matching / Smart Cast*** | Fitur modern bahasa (seperti Kotlin `is` atau TypeScript `instanceof`) yang otomatis mempersempit tipe objek di dalam blok `if`. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3C30-01`** | Positive — Struk *Downcasting* 2 Subclass | Pilih `Ibu Sari` (Reguler), beli `1x BRG10` (`Rp 17.600`) & `1x BRG19` (`Rp 11.900`), bayar `Rp 30.000`. | Struk menampilkan `Rp 29.500` beserta sub-baris `[Info Konsumsi | Exp: 12-12-2026]` dan `[Info Rumah Tangga | Kemasan: RUSAK_RINGAN]`. | [ ] |
| **`TC-3C30-02`** | Positive — Redeem Poin Member (*Downcasting*) | Pilih `Pak Andi` (Member `1.200` poin), beli `1x BRG10` (`Rp 17.600`), tukar `1000` poin, bayar `Rp 20.000`. | Potongan poin `Rp 1.000`, total akhir `Rp 16.600`, kembalian `Rp 3.400`, poin baru `+166 poin`, saldo akhir menjadi `366 poin`. | [ ] |
| **`TC-3C30-03`** | Negative — Penolakan Redeem `< 1000` & Rusak Berat | Coba beli `BRG18` (`RUSAK_BERAT`), lalu pada sesi Member coba tukar `500` poin. | `BRG18` ditolak (`tidak layak jual`); redeem `500` poin ditolak dengan pesan minimal `1.000 poin` dan saldo tetap utuh. | [ ] |
| **`TC-3C30-04`** | Unit — `tampilkanRingkasanAudit_<NPM>()` | Tutup kasir setelah 1 transaksi dengan katalog 10 barang mahasiswa. | Ringkasan audit mencetak jumlah masing-masing subclass, produk tidak layak, serta total poin member dengan benar. | [ ] |
| **`TC-3C30-05`** | Integrity — Watermarking & Nota | Jalankan program hingga selesai. | Header & Footer memuat biodata mahasiswa; nota `.txt` memuat info subclass & rincian potongan poin. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
----------------------------------------------------------------------------------
1. Sirup Marjan Boudoin Cocopandan 460 ml     x   1 @ Rp  17.600 = Rp    17.600
   [Info Konsumsi | Exp: 12-12-2026]
2. Cairan Pencuci Piring Jeruk Nipis 750 ml   x   1 @ Rp  11.900 = Rp    11.900
   [Info Rumah Tangga | Kemasan: RUSAK_RINGAN]
----------------------------------------------------------------------------------
Total Belanja         : Rp 29.500
Redeem Poin (1000 pt) : -Rp 1.000
Total Tagihan Akhir   : Rp 28.500
Uang Dibayar          : Rp 30.000
Uang Kembalian        : Rp 1.500
Poin Transaksi Ini    : +285 poin
Status Pelanggan      : Pak Andi [Member: MBR-2026-01 | Saldo Poin: 485 poin]
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3c30` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3c30_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3c30_<NPM>.java`) dan berjalan tanpa error.
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke repositori GitHub pribadi `PBO-2026-<NPM>` pada branch **`versi-3c30`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`):** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3c30` + **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

> [!NOTE]
> Mahasiswa dapat menyalin driver uji ringkas berikut untuk menguji `redeemPoin` dan `formatInfoKhususSubclass` (`instanceof` + *downcasting*) secara mandiri.

```java
public class UjiDowncast3c30 {
    public static void main(String[] args) {
        Barang bk  = new BarangKonsumsi("BRG10", "Sirup", "Minuman", 22000, 25, "12-12-2026");
        Barang brt = new BarangRumahTangga("BRG19", "Cuci Piring", "Rumah", 14000, 45, "RUSAK_RINGAN");
        System.out.println(Transaksi.formatInfoKhususSubclass(bk));
        System.out.println(Transaksi.formatInfoKhususSubclass(brt));

        PelangganMember pm = new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200);
        System.out.println("Redeem 500  = " + pm.redeemPoin(500));  // Harus 0
        System.out.println("Redeem 1000 = " + pm.redeemPoin(1000)); // Harus 1000 (sisa 200)
    }
}
```
