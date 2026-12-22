# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3d20 (Interface & Strategy Pattern: `StrategiPromo` — `PromoJumatBerkah`, `PromoHariRaya`, & `PromoBundling`)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: KEKUATAN `interface` & *STRATEGY PATTERN*!**  
> Pada [Soal_Program_Kasir_3d10.md](../3d10/Soal_Program_Kasir_3d10.md), Anda telah mempelajari **`abstract class`** untuk membangun fondasi hierarki kelas (`Barang` dan `Pelanggan`). Namun, aturan promo di toko nyata sering berubah-ubah mengikuti acara harian (Jumat Berkah, Hari Raya, Bundling Kuantitas), tidak peduli apakah barang tersebut makanan atau perlengkapan rumah! Jika aturan promo ditanam mati di dalam `Barang` atau `Transaksi` dengan `if-else` panjang, kode akan menjadi kaku (*tight coupling*).  
> Pada **Versi 3d20**, kita memisahkan kemampuan promo ke dalam **`interface StrategiPromo`** (*Behavioral Contract* & *Strategy Pattern*):  
> 1. Mendefinisikan kontrak **`interface StrategiPromo`** dengan method `getNamaPromo()`, `getDeskripsiPromo()`, dan `hitungPotonganPromo(List<ItemBelanja>, int)`.  
> 2. Membangun 4 kelas strategi independen yang **`implements StrategiPromo`**: `PromoNormal` (Rp 0), `PromoJumatBerkah` (10% kategori `"Sembako"` / `"Minuman"`, min. total Rp 30.000), `PromoHariRaya` (potongan Rp 10.000, min. total Rp 75.000), dan `PromoBundling` (Rp 2.500 per kelipatan 3 unit produk yang sama).  
> 3. `Transaksi` cukup memegang satu referensi **`StrategiPromo`** yang dapat ditukar-tukar secara dinamis saat checkout!
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pilar Abstraksi & Polimorfisme, **Bagian 3 baris 163–258** untuk UML Class Diagram & visibilitas, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3d10.md](../3d10/Soal_Program_Kasir_3d10.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3d20` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3d20_<NPM>.java`) ke branch GitHub **`versi-3d20`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3d20](./README.md), dan rujukan versi sebelumnya pada [README.md modul 3d10](../3d10/README.md).

---

## 1. Latar Belakang Cerita

Pemilik Warung Makmur Jaya ingin meningkatkan omset untuk beberapa barang yang perputarannya lambat (*slow-moving items* seperti kecap, bumbu, serta kopi dan pasta gigi) dengan tiga jenis program promosi berbeda tergantung hari dan keranjang pembeli:

1. **Promo Jumat Berkah**: Memberikan potongan ekstra **10%** khusus produk kebutuhan pokok (`Sembako` dan `Minuman`) asalkan total belanja mencapai minimal **Rp 30.000**.
2. **Promo Hari Raya**: Memberikan potongan belanja langsung **Rp 10.000** jika total belanja minimal **Rp 75.000**.
3. **Promo Bundling Kuantitas**: Memberikan potongan **Rp 2.500** setiap kali pelanggan membeli kelipatan **3 unit** untuk barang yang sama (misal beli 3 botol kecap hemat Rp 2.500; beli 6 botol hemat Rp 5.000).

Menaruh semua rumus promo ini di dalam `Transaksi` menggunakan `if-else` berisiko merusak kode `Transaksi` yang sudah stabil setiap kali ada event promo baru. Solusi standar industri PBO adalah memodelkan promo sebagai **`interface StrategiPromo`** (*Open-Closed Principle*: terbuka untuk promo baru, tertutup dari modifikasi inti `Transaksi`).

---

## 2. Analisis Kebutuhan Sistem

1. **Kontrak `interface StrategiPromo`**:
   - `String getNamaPromo();`
   - `String getDeskripsiPromo();`
   - `int hitungPotonganPromo(List<ItemBelanja> daftarItem, int totalTagihan);`
2. **Empat Kelas Strategi Konkret (`implements StrategiPromo`)**:
   - **`PromoNormal`**: Nama `"Tanpa Promo"`, potongan `0`.
   - **`PromoJumatBerkah`**: Jika `totalTagihan >= 30000`, hitung total subtotal item yang kategorinya `"Sembako"` atau `"Minuman"` (abaikan huruf besar/kecil), lalu kembalikan `(subtotalSembakoMinuman * 10) / 100`. Jika syarat total tidak terpenuhi, kembalikan `0`.
   - **`PromoHariRaya`**: Jika `totalTagihan >= 75000`, kembalikan `10000`; jika kurang, kembalikan `0`.
   - **`PromoBundling`**: Iterasi seluruh `daftarItem`; untuk setiap item dengan `kuantitas >= 3`, tambahkan `(kuantitas / 3) * 2500`. Batasi agar potongan tidak melebihi `totalTagihan`.
3. **Integrasi ke `Transaksi` & `Kasir`**:
   - `Transaksi` menyimpan field `private StrategiPromo strategiPromo` (default `new PromoNormal()`), `private int potonganPromo`, dan method `terapkanStrategiPromo(StrategiPromo strategi)`.
   - `hitungTotalSetelahPromo() = Math.max(0, hitungTotalTagihan() - this.potonganPromo)`.
   - Urutan checkout di `Kasir`: Pilih Pelanggan $\rightarrow$ Tambah Item $\rightarrow$ Pilih Strategi Promo (`[1]–[4]`) $\rightarrow$ Redeem Poin Member (`<= hitungTotalSetelahPromo()`) $\rightarrow$ Pembayaran Tunai (`>= hitungTotalAkhir()`) $\rightarrow$ Struk & Nota `.txt`.
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `satuan_<NPM>` pada `abstract class Barang` dan memperluas etalase menjadi **10 barang acak** dari Master `BRG01–BRG20`.
   - Membuat kelas strategi promo baru **`PromoAkhirBulan_<NPM> implements StrategiPromo`**: memberikan potongan tetap **Rp 5.000** jika keranjang memuat minimal **2 jenis SKU barang berbeda** (`Set<String> kodeUnik` berukuran $\ge 2$) dan `totalTagihan >= 40000`.
   - Mengintegrasikan `PromoAkhirBulan_<NPM>` sebagai pilihan strategi promo ke-5 di `Kasir`.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a – 3c**: Core OOP, Pewarisan, & Polimorfisme Lengkap.
4. 🎯 **Versi 3d (Abstraksi Murni)**:
   - `3d10`: `abstract class Barang` & `abstract class Pelanggan`.
   - 🎯 **Versi 3d20 (Fokus Modul Ini)**: **`interface StrategiPromo` (`PromoNormal`, `PromoJumatBerkah`, `PromoHariRaya`, `PromoBundling`)**.
   - `3d30`: Multiple Interfaces (`implements Diskonable, Cetakable`).
5. **Versi 3e (Persistence DAO)** (`3e10`, `3e20`), **Versi 3f (Exception Handling)** (`3f10`, `3f20`), & **Versi 4a (Antarmuka Grafis / GUI berbasis MVC)**.

---

## 4. Fokus Pengembangan Versi 3d20 & Diagram UML

### A. Kenapa Butuh `interface` & *Strategy Pattern*? (Analogi Sehari-hari) & Bedanya dengan `3d10`

Istilah *interface*, *Strategy Pattern*, *Open-Closed Principle*, dan *Loose Coupling* terdengar berat, padahal polanya kamu pakai tiap hari di HP:

- **`interface` = SOP / Kontrak Mitra Ojol:** Aplikasi ojol tidak peduli drivernya pakai motor bebek, motor matic, atau sepeda listrik. Yang penting semua driver menandatangani kontrak yang sama (`implements`): wajib bisa `terimaOrder()` dan `antarPesanan()`. Di program kita, **`interface StrategiPromo`** adalah kontrak: promo apa pun wajib bisa memberi nama, deskripsi, dan menghitung besaran potongan.
- ***Strategy Pattern* = Pilih Voucher di Aplikasi E-Commerce:** Saat checkout di toko online, kamu tinggal klik pilih voucher ("Voucher Jumat Berkah", "Voucher Hari Raya", atau "Voucher Beli 3 Hemat"). Aplikasi tidak perlu dibongkar ulang tiap ada promo baru—cukup tukar objek strateginya saat transaksi berjalan.
- ***Open-Closed Principle* (OCP) & *Loose Coupling*:** Karena `Transaksi` hanya bergantung pada kontrak `StrategiPromo` (*loose coupling* = tidak saling terikat kaku), saat kamu menambahkan `PromoAkhirBulan_<NPM>`, kode `Transaksi` **tidak perlu diubah sama sekali** (terbuka untuk promo baru, tertutup dari ubah-ubah kode lama).
- **Rujukan Teori Lengkap:** Baca kembali Pilar Abstraksi & Polimorfisme di [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) **Bagian 2.B (baris 122–162)** serta notasi panah putus-putus UML (`<|..`) di **Bagian 3 (baris 163–258)**.

**Bedanya dengan Versi Sebelumnya (`3d10` → `3d20`):**

| Aspek | Versi `3d10` (`abstract class`) | Versi `3d20` (`interface` & *Strategy Pattern*) |
| :--- | :--- | :--- |
| **Fokus abstraksi** | Hierarki "adalah sejenis" (*is-a*): `BarangKonsumsi` adalah `Barang`. | Kontrak "mampu melakukan" (*can-do*): kelas promo apa pun bisa menghitung diskon transaksi. |
| **Potongan saat checkout** | Hanya diskon kondisi produk + redeem poin Member. | Ditambah **Strategi Promo Transaksi** (`[1]–[4]`) yang dipilih kasir sebelum redeem poin. |
| **Cara menambah promo baru** | Harus menulis `if-else` panjang di dalam `Transaksi`. | Cukup buat 1 class baru `implements StrategiPromo` tanpa menyentuh rumus di `Transaksi`. |

### B. Diagram Alir Penerapan `StrategiPromo` Saat Checkout (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI Checkout Setelah Keranjang Terisi"]) --> Prep{{"Siapkan daftar StrategiPromo 1-4"}}
    Prep --> MenuPromo[/"Tampilkan Pilihan StrategiPromo 1-4"/]
    MenuPromo --> PilihPromo[/"Input Nomor Strategi Promo"/]
    PilihPromo --> CekValid{"Pilihan 1-4?"}
    CekValid -- Tidak --> GalatPromo[/"Cetak Galat Pilihan Promo"/]
    GalatPromo --> PilihPromo
    CekValid -- Ya --> SetPromo["trx.terapkanStrategiPromo(strategiDipilih)"]
    SetPromo --> HitungPromo["potonganPromo = strategi.hitungPotonganPromo(daftarItem, total)"]
    HitungPromo --> TotalPromo["totalSetelahPromo = max(0, total - potonganPromo)"]
    TotalPromo --> RedeemPoin{"Member & Poin >= 1000?"}
    RedeemPoin -- Ya --> InputRedeem[/"Input Poin <= totalSetelahPromo"/]
    RedeemPoin -- Tidak --> Bayar[/"Input Tunai & Pelunasan"/]
    InputRedeem --> Bayar
    Bayar --> Selesai(["SELESAI: Cetak Struk + Potongan Promo"])
```

### C. Diagram Kelas (*Class Diagram* Versi 3d20 — Fokus Interface & Strategy Pattern)

```mermaid
classDiagram
    class StrategiPromo {
        <<interface>>
        + getNamaPromo() String
        + getDeskripsiPromo() String
        + hitungPotonganPromo(daftarItem: List~ItemBelanja~, totalTagihan: int) int
    }
    class PromoNormal
    class PromoJumatBerkah
    class PromoHariRaya
    class PromoBundling
    class PromoAkhirBulan_NPM
    class Transaksi {
        - strategiPromo : StrategiPromo
        - potonganPromo : int
        + terapkanStrategiPromo(strategi: StrategiPromo) int
        + hitungTotalSetelahPromo() int
        + hitungTotalAkhir() int
    }
    StrategiPromo <|.. PromoNormal : implements
    StrategiPromo <|.. PromoJumatBerkah : implements
    StrategiPromo <|.. PromoHariRaya : implements
    StrategiPromo <|.. PromoBundling : implements
    StrategiPromo <|.. PromoAkhirBulan_NPM : implements
    Transaksi o--> StrategiPromo : uses strategy
```

---

## 5. Daftar Data Baseline 4 Produk Versi 3d20

Keempat produk berikut dipilih acak non-sekuensial (2 nomor ganjil & 2 nomor genap dari Master `BRG01–BRG20`, dengan tanggal referensi shift `01-12-2026`):

| No | Kode | Nama Produk | Kategori | Subclass | Harga Normal | Info Khusus | Harga Jual & Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `BRG13` | Kecap Manis Botol 600 ml | Bumbu Dapur | `BarangKonsumsi` | Rp 21.000 | `20-10-2027` | `Rp 21.000` (`LAYAK`) |
| 2 | `BRG06` | Kopi Bubuk Robusta Lampung 250 g | Minuman | `BarangKonsumsi` | Rp 18.000 | `10-12-2026` (9 hari) | `Rp 14.400` (**DISKON 20%**) |
| 3 | `BRG17` | Pasta Gigi Perlindungan Enamel 120 g | Perlengkapan Mandi | `BarangRumahTangga` | Rp 13.500 | `RUSAK_RINGAN` | `Rp 11.475` (**DISKON 15%**) |
| 4 | `BRG12` | Mie Instan Goreng Spesial 85 g | Makanan Cepat Saji | `BarangKonsumsi` | Rp 3.500 | `01-11-2026` (lewat) | `Rp 3.500` (**TIDAK LAYAK**) |

> Untuk tabel lengkap 20 produk master (`BRG01–BRG20`), silakan merujuk pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md).

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

> [!TIP]
> **METODE PEMBELAJARAN "THE MISSING CODE"**  
> Gunakan berkas baseline dosen **Versi 3d20** (`Program_Kasir_3d20.java`) sebagai titik awal. Amati bagaimana `Transaksi` bekerja dengan interface `StrategiPromo` secara polimorfik tanpa perlu mengetahui kelas konkret promonya, lalu lengkapi bagian yang dihilangkan sesuai matriks tugas di bawah ini.

### A. Komponen yang Sudah Disediakan Dosen (Baseline)

| No | Komponen Baseline | Status | Penjelasan Ringkas | Tujuan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **`interface StrategiPromo`** | **DISEDIAKAN DOSEN** | Mendefinisikan kontrak 3 method (`getNamaPromo()`, `getDeskripsiPromo()`, `hitungPotonganPromo()`). | Memahami pemisahan kontrak perilaku (*interface*) dari hierarki pewarisan produk. |
| 2 | **4 Kelas Promo (`PromoNormal`, `JumatBerkah`, `HariRaya`, `Bundling`)** | **DISEDIAKAN DOSEN** | Mengimplementasikan aturan potongan 0, 10% Sembako/Minuman, Rp 10.000, dan Rp 2.500/3 unit. | Mempraktikkan *Strategy Pattern* & *Open-Closed Principle*. |
| 3 | **Integrasi Checkout di `Transaksi` & `Kasir`** | **DISEDIAKAN DOSEN** | Menu pemilihan strategi promo sebelum redeem poin, serta cetak baris promo di struk & nota `.txt`. | Memahami kolaborasi dinamis antara objek `Transaksi` dan `StrategiPromo`. |
| 4 | **4 Produk Baseline Uji Promo** | **DISEDIAKAN DOSEN** | `BRG13` (`LAYAK`), `BRG06` (`Minuman` diskon 20%), `BRG17` (`RUSAK_RINGAN` 15%), & `BRG12` (`TIDAK LAYAK`). | Menguji langsung promo kategori Minuman, Hari Raya, & Bundling. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3D20-01`** | Atribut `satuan_<NPM>` & Ekspansi 10 Barang | Atribut `protected` (`String`) & Katalog | Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (buat konstruktor berparameter `satuan_<NPM>` + pertahankan overload tanpa `satuan_<NPM>` ber-default `"unit"` via `this(...)`), tampilkan di etalase, serta tambahkan 6 barang acak dari Master `BRG01–BRG20` (total **10 barang**). | `satuan_<NPM>: String` | `getSatuan_<NPM>(): String` + 10 item etalase |
| **`TGS-3D20-02`** | Class `PromoAkhirBulan_<NPM>` | `class ... implements StrategiPromo` | Buat class strategi baru yang mengimplementasikan `StrategiPromo`: nama `"Promo Akhir Bulan"`, potongan **Rp 5.000** jika jumlah kode SKU unik (`Set<String>`) $\ge 2$ dan `totalTagihan >= 40000`, selain itu `0`. | `daftarItem: List<ItemBelanja>`, `totalTagihan: int` | Potongan `5000` atau `0` (`int`) |
| **`TGS-3D20-03`** | Daftarkan Pilihan Promo Ke-5 di `Kasir` | Integrasi Menu (`Kasir`) | Tambahkan `PromoAkhirBulan_<NPM>` ke daftar strategi promo pada `Kasir` agar kasir bisa memilih `[5] Promo Akhir Bulan` saat checkout. | Pilihan menu `5` | Promo diterapkan ke `Transaksi` & muncul di struk |
| **`TGS-3D20-04`** | Watermarking Biodata & Verifikasi | Identitas & Pengujian | Ubah `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` ke biodata asli di Header/Footer/Nota serta uji seluruh strategi promo. | Input interaktif kasir | Header, Footer, & Struk resmi `.txt` |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada class `Transaksi` dan `Kasir` dengan biodata asli mahasiswa.
- Wajib tampil pada **Header Program**, **Nota `.txt`**, dan **Footer Program**.

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut satuan wajib bernama `satuan_<NPM>`.
- Class promo baru wajib bernama `PromoAkhirBulan_<NPM>` (contoh: `PromoAkhirBulan_22081010099`).
- Nama file pengumpulan wajib: `Program_Kasir_3d20_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Wajib** tetap mempertahankan `abstract class Barang` & `abstract class Pelanggan`.
- **Dilarang** menghitung potongan `PromoAkhirBulan_<NPM>` dengan `if-else` di dalam class `Transaksi`; logika wajib berada di class implementasi `StrategiPromo`.
- **Dilarang** memakai *multiple interfaces* (`3d30`) maupun *custom exception* (`3f20`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | `interface StrategiPromo` dan 4 implementasi dosen berjalan normal tanpa error? | [ ] |
| 2 | `PromoAkhirBulan_<NPM> implements StrategiPromo` mengembalikan `5000` hanya jika jenis item $\ge 2$ dan total $\ge 40.000$? | [ ] |
| 3 | Opsi `[5]` dapat dipilih di menu strategi promo `Kasir` dan tercetak di struk + nota `.txt`? | [ ] |
| 4 | Atribut `satuan_<NPM>` tampil dan katalog etalase berisi **10 barang**? | [ ] |
| 5 | Biodata asli tercetak lengkap dan file dinamai `Program_Kasir_3d20_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | ***Interface*** | Kontrak murni berisi daftar signature method tanpa isi implementasi logika; kelas mana pun yang menandatanganinya (`implements`) wajib menyediakan perilaku tersebut. |
| 2 | ***Strategy Pattern*** | Pola desain (*Design Pattern*) yang membungkus keluarga algoritma/aturan bisnis ke dalam kelas terpisah ber-interface sama agar dapat ditukar saat *runtime*. |
| 3 | ***Open-Closed Principle (OCP)*** | Prinsip desain SOLID: kode harus terbuka untuk penambahan fitur baru (tambah class promo baru) tetapi tertutup terhadap perubahan kode inti (`Transaksi` tetap utuh). |
| 4 | ***Loose Coupling*** | Kondisi di mana satu class tidak bergantung pada detail implementasi konkret class lain, melainkan cukup bergantung pada *interface*-nya. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3D20-01`** | Positive — `PromoHariRaya` & Redeem Poin | Pilih `Pak Andi` (`Member 1.200 poin`), beli `3x BRG13` (`63.000`) + `1x BRG06` (`14.400`), pilih Promo `[3]` (`PromoHariRaya`), redeem `1000` poin, bayar `70000`. | Total belanja `Rp 77.400`, promo `-Rp 10.000` (`67.400`), redeem `-Rp 1.000`, akhir `Rp 66.400`, kembalian `Rp 3.600`, poin `+664` (saldo `864 poin`). | [ ] |
| **`TC-3D20-02`** | Positive — `PromoJumatBerkah` (`Minuman`) | Pilih `Mba Rina` (`0 poin`), beli `2x BRG06` (`28.800`) + `1x BRG17` (`11.475`), pilih Promo `[2]` (`PromoJumatBerkah`), bayar `40000`. | Total belanja `Rp 40.275` ($\ge 30.000$), potongan 10% dari `Minuman` `28.800` = `-Rp 2.880`, akhir `Rp 37.395`, kembalian `Rp 2.605`. | [ ] |
| **`TC-3D20-03`** | Positive — `PromoBundling` | Beli `3x BRG17` (`34.425`), pilih Promo `[4]` (`PromoBundling`). | Potongan `(3 / 3) * 2.500 = -Rp 2.500`, total setelah promo `Rp 31.925`. | [ ] |
| **`TC-3D20-04`** | Unit — `PromoAkhirBulan_<NPM>` | Uji 1 jenis item `Rp 50.000` vs 2 jenis item `Rp 45.000` dengan `PromoAkhirBulan_<NPM>`. | 1 jenis item $\rightarrow$ potongan `0`; 2 jenis item & $\ge 40.000$ $\rightarrow$ potongan `Rp 5.000`. | [ ] |
| **`TC-3D20-05`** | Negative & Integrity | Coba pilih `BRG12` (`TIDAK LAYAK`), pilih promo `99`, bayar kurang, tutup kasir `0`. | `BRG12` ditolak, menu promo invalid ditahan, biodata & nota `.txt` konsisten. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
----------------------------------------------------------------------------------
PILIH STRATEGI PROMO TRANSAKSI:
  1. Tanpa Promo        - Harga normal setelah diskon kondisi produk
  2. Promo Jumat Berkah - Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)
  3. Promo Hari Raya    - Potongan langsung Rp 10.000 (min belanja Rp 75.000)
  4. Promo Bundling     - Potongan Rp 2.500 per kelipatan 3 unit produk yang sama
Pilih Strategi Promo (1-4): 3
[PROMO] Promo Hari Raya diterapkan: -Rp 10.000. Total setelah promo: Rp 67.400
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3d20` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3d20_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3d20_<NPM>.java`).
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke repositori pribadi `PBO-2026-<NPM>` pada branch **`versi-3d20`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom:** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3d20` + **File (`File`)** nota **`struk_*.txt`** *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

```java
public class UjiPromo3d20 {
    public static void main(String[] args) {
        Barang b1 = new BarangKonsumsi("BRG13", "Kecap Manis", "Bumbu Dapur", 21000, 30, "20-10-2027");
        Barang b2 = new BarangKonsumsi("BRG06", "Kopi Robusta", "Minuman", 18000, 30, "10-12-2026");
        Transaksi trx = new Transaksi("TRX-TEST-01", new PelangganMember("PLG-02", "Pak Andi", "MBR-01", 1200));
        trx.tambahItem(b1, 3);
        trx.tambahItem(b2, 1);
        System.out.println("Potongan Hari Raya = Rp " + trx.terapkanStrategiPromo(new PromoHariRaya()));
        System.out.println("Total Setelah Promo = Rp " + trx.hitungTotalSetelahPromo());
    }
}
```
