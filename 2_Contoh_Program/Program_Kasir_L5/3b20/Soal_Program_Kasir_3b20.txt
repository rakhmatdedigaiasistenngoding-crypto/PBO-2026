# DOKUMEN SPESIFIKASI KASUS & MODIFIKASI PROGRAM KASIR
## Kasus: Sistem Kasir Retail Toko Kelontong "Warung Makmur Jaya"
### Versi: 3b20 (Pewarisan Lanjut: Modifier `protected`, Hierarki `Pelanggan` & Sistem Poin Member)

---

> [!IMPORTANT]
> **PERINGATAN KHUSUS MAHASISWA: PEWARISAN LANJUT (`protected`) & HIERARKI PELANGGAN!**  
> Pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md), Anda telah membangun hierarki pewarisan `Barang` (`BarangKonsumsi` & `BarangRumahTangga`) dengan seluruh atribut induk berstatus `private`. Pada **Versi 3b20** ini, Anda memperdalam dua hal sekaligus:  
> 1. Mengubah visibilitas atribut dasar `Barang` menjadi **`protected` (`#`)** agar subclass dapat mengakses langsung atribut induknya tanpa harus selalu memanggil getter.  
> 2. Membangun **hierarki pewarisan kedua**: `Pelanggan` $\rightarrow$ `PelangganReguler` & `PelangganMember` untuk mengelola akumulasi **poin belanja member** (`Rp 100 = 1 poin`, minimal penukaran `1.000 poin`, `1 poin = Rp 1`).  
>
> Dokumen ini merupakan kelanjutan resmi dari:  
> 📄 [PANDUAN_TRANSISI_MENUJU_PBO.md](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(rujuk **Bagian 2.B baris 122–162** untuk Pewarisan, **Bagian 3.B–C baris 224–258** untuk arti simbol visibilitas `+`/`-`/`#` `protected`, serta **Bagian 8 baris 555–akhir** untuk kamus istilah PBO)*  
> 📄 [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md)  
> 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | [Panduan GitHub `Private` & Branch `versi-3b20` (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) ([Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md))
>
> **Ketentuan Bahasa (Seri 3+):** Tugas yang dikumpulkan mahasiswa cukup **Java** (`Program_Kasir_3b20_<NPM>.java`) ke branch GitHub **`versi-3b20`**. Modul pembanding 9 bahasa (`C++`, `Java`, `Python`, `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) tersedia pada [README.md modul 3b20](./README.md); sementara rujukan versi sebelumnya dapat dilihat pada [README.md modul 3b10](../3b10/README.md).

---

## 1. Latar Belakang Cerita

Setelah sistem kasir Warung Makmur Jaya mampu membedakan `BarangKonsumsi` dan `BarangRumahTangga`, pemilik warung ingin meningkatkan loyalitas pembeli tetap melalui program **Member Warung**. Selama ini, pelanggan umum dan pelanggan member diperlakukan sama sehingga kasir tidak dapat mencatat atau memberikan poin belanja kepada pelanggan setia.

Pemilik warung menetapkan aturan program Member yang sederhana dan mudah dihafal:
1. **Dua Jenis Pelanggan**:
   - **Pelanggan Reguler**: Pembeli umum tanpa kartu member; tidak mendapatkan poin belanja.
   - **Pelanggan Member**: Pembeli terdaftar dengan nomor member (`noMember`) dan saldo poin (`poin`).
2. **Aturan Perolehan Poin**:
   - Setiap total belanja **Rp 100** menghasilkan **1 poin** (pembagian bilangan bulat, misal belanja Rp 46.000 menghasilkan `460` poin).
3. **Aturan Penukaran (*Redeem*) Poin**:
   - Poin dapat ditukar menjadi potongan belanja jika saldo poin telah mencapai **minimal 1.000 poin**.
   - Nilai tukar **1 poin = Rp 1** potongan belanja (sehingga jumlah poin yang ditukar sama persis dengan nominal potongan Rupiah).
4. **Efisiensi Pewarisan dengan `protected`**:
   - Selain menambah hierarki `Pelanggan`, developer warung juga mengevaluasi class `Barang` dari Versi `3b10`: pemanggilan `super.getNama()` dan `super.getHarga()` berulang-ulang di subclass dapat disederhanakan dengan mengubah modifier atribut dasar `Barang` menjadi `protected` (`#`).

---

## 2. Analisis Kebutuhan Sistem

1. **Upgrade Visibilitas `Barang` ke `protected`**:
   Atribut `kode`, `nama`, `kategori`, dan `harga` di superclass `Barang` diubah dari `private` menjadi `protected` sehingga `BarangKonsumsi` dan `BarangRumahTangga` dapat mengakses `this.kode`, `this.nama`, `this.harga` secara langsung di dalam `@Override tampilkanDetail()`.
2. **Hierarki Kedua: `Pelanggan` $\rightarrow$ `PelangganReguler` & `PelangganMember`**:
   - Superclass `Pelanggan` menyimpan atribut `protected` `idPelanggan` dan `namaPelanggan`, serta method `getJenisPelanggan()`, `hitungPoinBaru(int totalBelanja)`, `prosesPoinBelanja(int totalBelanja)`, dan `tampilkanInfo()`.
   - `PelangganReguler` mewarisi `Pelanggan` dan mengembalikan `0` poin.
   - `PelangganMember` mewarisi `Pelanggan`, menambah atribut `noMember` dan `poin`, serta meng-`@Override` perhitungan poin (`totalBelanja / 100`) dan penambahan saldo poin otomatis saat transaksi lunas.
3. **Integrasi Polimorfik di `Transaksi` & `Kasir`**:
   - `Transaksi` kini menerima parameter `Pelanggan` pada konstruktornya (`Transaksi(String noTransaksi, Pelanggan pelanggan)`).
   - Saat pelunasan berhasil, `Transaksi` memanggil `pelanggan.prosesPoinBelanja(totalTagihan)` tanpa perlu membedakan secara manual apakah pembeli itu Reguler atau Member.
   - `Kasir.jalankanShift()` mensimulasikan **2 transaksi**: Transaksi 1 untuk `PelangganReguler` dan Transaksi 2 untuk `PelangganMember`.
4. **Fitur *The Missing Code* (Tugas Mahasiswa)**:
   - Menambahkan atribut `stok` (`int`) dan `satuan_<NPM>` (`String`) pada `Barang` serta melengkapi etalase dari 4 barang menjadi **10 barang acak** dari tabel master.
   - Menambahkan method penukaran poin **`redeemPoin_<NPM>(int jumlahPoin)`** pada `PelangganMember` (validasi minimal `1000` poin, saldo mencukupi, dan `1 poin = Rp 1` potongan) serta menerapkannya pada transaksi Member.

---

## 3. Roadmap Pengembangan: Seri Program Kasir Warung Makmur Jaya

1. **Versi 1a – 1d**: Dasar Sekuensial, Array 1D/2D, Percabangan, Perulangan.
2. **Versi 2a – 2b**: Modularisasi Fungsi/Prosedur & Persistensi Berkas CSV/TXT.
3. **Versi 3a (Core OOP — Selesai)**: `3a10` (`Barang`), `3a20` (`ItemBelanja` & `Transaksi`), `3a30` (`Kasir`).
4. 🎯 **Versi 3b (Pewarisan / *Inheritance*)**:
   - `3b10`: Single & Multi-Subclass Perdana (`Barang` $\rightarrow$ `BarangKonsumsi` & `BarangRumahTangga`).
   - 🎯 **Versi 3b20 (Fokus Modul Ini)**: **Modifier `protected` (`#`) & Hierarki Kedua (`Pelanggan` $\rightarrow$ `PelangganReguler` & `PelangganMember` + Sistem Poin)**.
5. **Versi 3c (Polimorfisme)**: `3c10` (Overloading), `3c20` (`@Override` `isLayakJual()` & `hitungHargaJual()`), `3c30` (`instanceof` & Downcasting).
6. **Versi 3d (Abstraksi Murni)**: `3d10` (`abstract class Barang`), `3d20` (Interface `StrategiPromo`), `3d30` (Multiple Interfaces).
7. **Versi 3e (Persistence DAO)** & **Versi 3f (Exception Handling)** & **Versi 4a (GUI MVC)**.

---

## 4. Fokus Pengembangan Versi 3b20 & Diagram Alir / Class

### Pengantar Praktis: Kenapa Butuh `protected` (`#`) & Hierarki `Pelanggan`? (Analogi Sehari-hari) & Bedanya dengan `3b10`

Biar perbedaan hak akses `private` vs `protected` dan sistem poin pelanggan langsung nempel di kepala:

- **Tiga Hak Akses = Ruangan Rumah:** **`private` (`-`)** itu kamar pribadi (hanya pemiliknya yang boleh masuk); **`protected` (`#`)** itu ruang keluarga (orang luar tetap dilarang masuk, tapi **anak/subclass** boleh langsung mengakses `this.nama`, `this.harga` tanpa izin getter berulang-ulang); sedangkan **`public` (`+`)** itu teras depan yang terbuka untuk siapa saja.
- **Hierarki `Pelanggan` = Pembeli Umum vs Member Minimarket:** Pembeli biasa (`PelangganReguler`) datang bayar langsung pulang (`0` poin), sedangkan pemilik kartu member (`PelangganMember`) otomatis mengumpulkan poin tiap Rp 100 belanja dan bisa menukarnya saat saldo minimal 1.000 poin.

| Aspek | Versi `3b10` (`private` & 1 Hierarki) | Versi `3b20` (`protected` & 2 Hierarki) |
| :--- | :--- | :--- |
| **Visibilitas atribut induk `Barang`** | `private` (anak wajib memanggil `getNama()`, `getHarga()`). | Di-upgrade ke **`protected` (`#`)** agar subclass lebih ringkas membaca data warisan. |
| **Hierarki kelas pelanggan** | Belum ada pemodelan pelanggan. | Ditambahkan `Pelanggan` $\rightarrow$ `PelangganReguler` & `PelangganMember` (+ sistem poin). |
| **Fokus tugas `PelangganMember`** | Belum tersedia. | Menambahkan `redeemPoin_<NPM>(...)` minimal `1.000` poin (`1 poin = Rp 1`). |

### A. Diagram Alir Proses Transaksi & Poin (ISO 5807)

```mermaid
flowchart TD
    Start(["MULAI"]) --> Init["[Inisialisasi Etalase Barang & Data Pelanggan]"]
    Init --> Tampil[/Cetak Etalase & Detail Barang/]
    Tampil --> BuatTrx["{{Buat Objek Transaksi(noTrx, pelanggan)}}"]
    BuatTrx --> Tambah["[Tambah ItemBelanja ke Keranjang]"]
    Tambah --> Hitung["[Hitung Total Tagihan]"]
    Hitung --> CekBayar{"uangBayar >= totalTagihan?"}
    CekBayar -- Tidak --> Gagal[/Cetak Status Kurang Bayar/]
    CekBayar -- Ya --> Lunas["[Set Lunas & panggil pelanggan.prosesPoinBelanja(totalTagihan)]"]
    Lunas --> CekMember{"Apakah PelangganMember?"}
    CekMember -- Ya --> TambahPoin["[poin += totalTagihan / 100]"]
    CekMember -- Tidak --> NolPoin["[poinDidapat = 0]"]
    TambahPoin --> Cetak[/Cetak Struk & Ekspor File TXT/]
    NolPoin --> Cetak
    Cetak --> Selesai(["SELESAI"])
    Gagal --> Selesai
```

### B. Diagram Kelas (*Class Diagram* Versi 3b20)

```mermaid
classDiagram
    class Barang {
        # kode : String
        # nama : String
        # kategori : String
        # harga : int
        # stok : int
        # satuan_NPM : String
        # formatRupiah(nominal: int)$ String
        + tampilkanDetail() void
    }
    class BarangKonsumsi {
        - tanggalKadaluarsa : String
        + isMendekatiKadaluarsa(sisaHariAmbang: int) boolean
        + tampilkanDetail() void
    }
    class BarangRumahTangga {
        - kondisiKemasan : String
        + tampilkanDetail() void
    }
    class Pelanggan {
        # idPelanggan : String
        # namaPelanggan : String
        + Pelanggan(idPelanggan: String, namaPelanggan: String)
        + getJenisPelanggan() String
        + hitungPoinBaru(totalBelanja: int) int
        + prosesPoinBelanja(totalBelanja: int) int
        + tampilkanInfo() void
    }
    class PelangganReguler {
        + PelangganReguler(idPelanggan: String, namaPelanggan: String)
        + getJenisPelanggan() String
        + hitungPoinBaru(totalBelanja: int) int
        + tampilkanInfo() void
    }
    class PelangganMember {
        - noMember : String
        - poin : int
        + PelangganMember(idPelanggan: String, namaPelanggan: String, noMember: String, poinAwal: int)
        + getJenisPelanggan() String
        + hitungPoinBaru(totalBelanja: int) int
        + prosesPoinBelanja(totalBelanja: int) int
        + redeemPoin_NPM(jumlahPoin: int) int
        + tampilkanInfo() void
    }
    class Transaksi {
        - noTransaksi : String
        - pelanggan : Pelanggan
        - daftarItem : List~ItemBelanja~
        - poinDidapat : int
        + Transaksi(noTransaksi: String, pelanggan: Pelanggan)
        + prosesPelunasan() void
        + cetakStruk() void
    }

    Barang <|-- BarangKonsumsi : extends
    Barang <|-- BarangRumahTangga : extends
    Pelanggan <|-- PelangganReguler : extends
    Pelanggan <|-- PelangganMember : extends
    Transaksi "*" --> "1" Pelanggan : melayani (upcasting)
```

---

## 5. Daftar Data / Inventaris Master (BRG01–BRG20)

Gunakan tabel inventaris master resmi Warung Makmur Jaya (`BRG01`–`BRG20`) sebagaimana tercantum pada [Soal_Program_Kasir_3b10.md](../3b10/Soal_Program_Kasir_3b10.md) (Bab 5). Pada contoh baseline dosen Versi `3b20`, digunakan **4 barang acak non-sekuensial** (berbeda dari `3a30` dan `3b10`):
1. `BRG18` — Deterjen Bubuk Konsentrat 800 g (`BarangRumahTangga`, Rp 19.500, kemasan `BAIK`)
2. `BRG03` — Gula Pasir Kristal Putih 1 kg (`BarangKonsumsi`, Rp 16.500, kedaluwarsa `20-08-2027`)
3. `BRG20` — Pembersih Lantai Karbol Wangi Pouch 780 ml (`BarangRumahTangga`, Rp 13.000, kemasan `RUSAK_RINGAN`)
4. `BRG06` — Kopi Bubuk Robusta Lampung 250 g (`BarangKonsumsi`, Rp 18.000, kedaluwarsa `15-12-2026`)

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA

### A. Fitur pada Program Contoh (Baseline Dosen)

| No | Komponen Baseline | Jenis / Status | Rincian Implementasi Dosen | Keterangan Pedagogis |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Superclass `Barang` (`protected`)** | **DISEDIAKAN DOSEN** | Atribut `kode`, `nama`, `kategori`, `harga` bermodifier **`protected`** (`#`). Subclass mengakses langsung atribut induknya di `tampilkanDetail()`. | Membedakan `private` (`3b10`) vs `protected` (`3b20`). |
| 2 | **Superclass `Pelanggan`** | **DISEDIAKAN DOSEN** | Atribut `protected`: `idPelanggan`, `namaPelanggan`; method `getJenisPelanggan()`, `hitungPoinBaru(int)`, `prosesPoinBelanja(int)`, `tampilkanInfo()`. | Membangun hierarki kedua selain `Barang`. |
| 3 | **`PelangganReguler` & `PelangganMember`** | **DISEDIAKAN DOSEN** | `PelangganReguler` mengembalikan `0` poin. `PelangganMember` menyimpan `noMember` & `poin`, menghitung `totalBelanja / 100` poin dan menambah saldo otomatis saat lunas. | Demonstrasi `@Override` logika bisnis & *upcasting* di `Transaksi`. |
| 4 | **Simulasi 2 Transaksi Shift** | **DISEDIAKAN DOSEN** | `TRX261130-001` (`PelangganReguler` Ibu Sari: `2x BRG18 + 1x BRG06` = Rp 57.000) dan `TRX261130-002` (`PelangganMember` Pak Andi `MBR-2026-01` poin awal `1200`: `2x BRG03 + 1x BRG20` = Rp 46.000 $\rightarrow$ +460 poin, total 1.660 poin). | Menguji perbedaan perilaku dua subclass pelanggan pada `Transaksi`. |

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa

| Kode Tugas | Komponen / Subprogram | Kategori & Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input Formal | Output / Return Value |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TGS-3B20-01`** | Atribut `stok` & `satuan_<NPM>` di `Barang` | Atribut `protected` (`int` & `String`) | Tambahkan atribut `protected int stok` dan `protected String satuan_<NPM>` pada superclass `Barang`, lengkapi konstruktor menjadi 6 parameter, serta tambahkan getter/setter dan validasi `isStokCukup()` / `kurangiStok()`. | `stok: int`, `satuan_<NPM>: String` | `getStok(): int`, `getSatuan_<NPM>(): String` |
| **`TGS-3B20-02`** | Ekspansi 10 Barang Acak di `Kasir` | Data Katalog (`List<Barang>`) | Pertahankan 4 barang dosen (`BRG18`, `BRG03`, `BRG20`, `BRG06`), lalu tambahkan **6 barang bebas** dari tabel master `BRG01`–`BRG20` (total **10 barang acak**), lengkap dengan nilai `stok` dan `satuan_<NPM>`. | Data dari tabel `BRG01`–`BRG20` | Etalase berisi 10 objek `Barang` |
| **`TGS-3B20-03`** | Method `redeemPoin_<NPM>(int jumlahPoin)` di `PelangganMember` | Method Publik (`int`) | Implementasikan penukaran poin member: (1) jika `jumlahPoin < 1000` atau `jumlahPoin > poin`, tolak dan return `0`; (2) jika valid, kurangi `this.poin -= jumlahPoin` dan return `jumlahPoin` (karena `1 poin = Rp 1`). | `jumlahPoin: int` | Nominal potongan Rupiah (`int`) |
| **`TGS-3B20-04`** | Potongan Poin pada `Transaksi` & Uji Tampilan | Integrasi Bisnis & Output | Terapkan pemanggilan `redeemPoin_<NPM>` pada simulasi transaksi Member (misal Pak Andi menukar `1000` poin $\rightarrow$ potongan `Rp 1.000`), cetak info potongan poin & sisa poin di struk, serta tampilkan `stok` berdampingan dengan `satuan_<NPM>` di baris etalase. | `jumlahPoinTukar: int` | Tagihan terpotong + struk & etalase lengkap |

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
- Wajib mengisi variabel `namaMahasiswa`, `npmMahasiswa`, dan `kelasMahasiswa` pada class `Kasir` dengan biodata asli mahasiswa.
- Wajib tampil pada **Header Program** (awal shift) dan **Footer Program** (penutup shift).

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan File
- Atribut satuan pada `Barang` wajib bernama `satuan_<NPM>` (contoh: `satuan_22081010099`).
- Method penukaran poin wajib bernama `redeemPoin_<NPM>` (contoh: `redeemPoin_22081010099`).
- Nama file pengumpulan wajib: `Program_Kasir_3b20_<NPM>.java`.

### E. Batasan Ketat Pengerjaan
- **Dilarang** mengubah `Barang` menjadi `abstract` (materi `3d10`) atau memakai `instanceof` (materi `3c30`).
- **Dilarang** menghapus atau mengganti 4 barang baseline dosen (`BRG18`, `BRG03`, `BRG20`, `BRG06`).
- `main()` tetap ringkas ($\le 15$ baris).

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Poin Pemeriksaan | Status |
| :-: | :--- | :---: |
| 1 | Atribut dasar `Barang` memakai modifier `protected` dan diakses langsung oleh subclass? | [ ] |
| 2 | Atribut `stok` dan `satuan_<NPM>` sudah lengkap dan tampil berdampingan? | [ ] |
| 3 | Etalase berisi tepat **10 barang** (4 barang dosen + 6 barang master tambahan)? | [ ] |
| 4 | Hierarki `Pelanggan` (`PelangganReguler` & `PelangganMember`) berjalan dengan `extends` & `super()`? | [ ] |
| 5 | Method `redeemPoin_<NPM>(int)` menolak `< 1000` poin dan memotong tagihan `1 poin = Rp 1`? | [ ] |
| 6 | Biodata asli tercetak di Header & Footer, dan file dinamai `Program_Kasir_3b20_<NPM>.java`? | [ ] |

---

## 7. Glosarium Istilah IT

| No | Istilah / Jargon IT | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **`protected` (`#`)** | Hak akses (*access modifier*) yang mengizinkan atribut/method diakses oleh class itu sendiri, package yang sama, serta seluruh **subclass**-nya. |
| 2 | **Hierarki Kelas** | Struktur pewarisan bertingkat dari kelas induk (*superclass*) ke kelas-kelas anak (*subclass*). |
| 3 | ***Redeem* Poin** | Proses penukaran poin loyalitas pelanggan menjadi potongan harga belanja sesuai syarat minimum. |
| 4 | ***Upcasting*** | Menyimpan objek subclass (misal `PelangganMember`) ke dalam variabel bertipe superclass (`Pelanggan`). |
| 5 | ***Method Overriding*** | Mendefinisikan ulang implementasi method milik superclass di dalam subclass dengan signature yang sama. |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING)

| ID Uji | Kategori & Fitur | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Lulus |
| :---: | :--- | :--- | :--- | :---: |
| **`TC-3B20-01`** | Positive — Pelanggan Reguler | `TRX261130-001`: `PelangganReguler` beli `2x BRG18` + `1x BRG06`, bayar `Rp 60.000`. | Total `Rp 57.000`, kembalian `Rp 3.000`, poin didapat `0`. | [ ] |
| **`TC-3B20-02`** | Positive — Pelanggan Member (Perolehan Poin) | `TRX261130-002`: `PelangganMember` (poin awal `1200`) beli `2x BRG03` + `1x BRG20`, bayar `Rp 50.000`. | Total `Rp 46.000`, poin didapat `460`, saldo poin akhir menjadi `1660` (jika tanpa redeem). | [ ] |
| **`TC-3B20-03`** | Boundary — Redeem Poin Minimum | Panggil `redeemPoin_<NPM>(999)` lalu `redeemPoin_<NPM>(1000)` pada saldo `1200`. | Input `999` ditolak (`return 0`); input `1000` diterima (`return 1000`, saldo tersisa `200`). | [ ] |
| **`TC-3B20-04`** | Negative — Redeem Melebihi Saldo | Panggil `redeemPoin_<NPM>(5000)` pada saldo `1200`. | Penukaran ditolak (`return 0`), saldo poin tidak berubah. | [ ] |
| **`TC-3B20-05`** | Integrity — Watermarking & Nota | Jalankan program hingga selesai. | Header & Footer memuat biodata mahasiswa; file `struk_TRX261130-001.txt` dan `struk_TRX261130-002.txt` terbuat. | [ ] |

---

## 9. Contoh Target Output Terminal (Baseline Dosen)

```text
========================================================================
                  WARUNG MAKMUR JAYA - SHIFT KASIR 3b20
         Pewarisan Lanjut (protected) & Hierarki Pelanggan (Poin)
========================================================================
Operator/Mhs : Budi Santoso (NPM: 22081010099 | Kelas: IF-26-PBO)
Alamat       : Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Bandar Lampung
------------------------------------------------------------------------
ETALASE BARANG (4 BARANG BASELINE DOSEN)
No | Kode  | Nama Barang                                    | Jenis Subclass    | Harga
-----------------------------------------------------------------------------------------
1  | BRG18 | Deterjen Bubuk Konsentrat 800 g                | BarangRumahTangga | Rp 19.500
2  | BRG03 | Gula Pasir Kristal Putih 1 kg                  | BarangKonsumsi    | Rp 16.500
3  | BRG20 | Pembersih Lantai Karbol Wangi Pouch 780 ml     | BarangRumahTangga | Rp 13.000
4  | BRG06 | Kopi Bubuk Robusta Lampung 250 g               | BarangKonsumsi    | Rp 18.000
-----------------------------------------------------------------------------------------
...
[TRANSAKSI 1] TRX261130-001 | Ibu Sari [Reguler]
Total Tagihan : Rp 57.000 | Tunai : Rp 60.000 | Kembalian : Rp 3.000
Poin Didapat  : 0 poin (Pelanggan Reguler)
Nota resmi berhasil diekspor ke: struk_TRX261130-001.txt

[TRANSAKSI 2] TRX261130-002 | Pak Andi [Member: MBR-2026-01]
Total Tagihan : Rp 46.000 | Tunai : Rp 50.000 | Kembalian : Rp 4.000
Poin Didapat  : +460 poin | Saldo Poin Akhir : 1.660 poin
Nota resmi berhasil diekspor ke: struk_TRX261130-002.txt

========================================================================
REKAPITULASI SHIFT KASIR
Total Transaksi Lunas : 2
Total Omset Penjualan : Rp 103.000
========================================================================
```

---

## 10. Format Pengumpulan Tugas (Java + GitHub Branch `versi-3b20` + Classroom)

1. **Simpan & Uji Java:** Simpan berkas hasil modifikasi dengan nama `Program_Kasir_3b20_<NPM>.java`, pastikan terkompilasi bersih (`javac Program_Kasir_3b20_<NPM>.java`) dan berjalan tanpa error.
2. **Push ke GitHub & Lapor Form:**
   - Jika belum pernah mendaftarkan repo utama, isi dulu 1× **[Form Registrasi Repo Utama](https://docs.google.com/forms/d/e/1FAIpQLScboJyDyg8rN9Ig03a52PkoU5A-QrgZKACXTYwK4sJEhwpiBA/viewform)** & undang `rakhmatdedigaiasistenngoding-crypto` sebagai *Collaborator*.
   - Push ke repositori GitHub pribadi `PBO-2026-<NPM>` pada branch **`versi-3b20`** ([Panduan GitHub PDF](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf) / [Versi MD](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.md)).
   - Laporkan branch tugas di **[Form Pengumpulan Link Branch](https://docs.google.com/forms/d/e/1FAIpQLSfy0BiEpSOHRzYL2niP_FZRfwA9fxDktQ7cpe9yOrNAJC2Sjw/viewform)**.
3. **Serahkan di Google Classroom (`+ Tambah atau buat`):** Lampirkan **Tautan (`Link`)** branch `.../tree/versi-3b20` + **File (`File`)** berkas nota **`struk_*.txt`** hasil run program *(tanpa screenshot/PDF)*.

---

## 11. Lampiran: Contoh Standalone Unit Test Driver (Java)

> [!NOTE]
> Mahasiswa dapat menyalin driver uji ringkas berikut untuk menguji logika `PelangganMember` & `redeemPoin_<NPM>` secara mandiri sebelum mengumpulkan tugas.

```java
// Simpan sementara sebagai UjiPoin3b20.java (atau jalankan di method uji terpisah)
public class UjiPoin3b20 {
    public static void main(String[] args) {
        PelangganMember m = new PelangganMember("PLG-99", "Tester", "MBR-TEST", 1200);
        System.out.println("Hitung poin Rp 46.000 = " + m.hitungPoinBaru(46000)); // Harus 460
        m.prosesPoinBelanja(46000);
        System.out.println("Saldo setelah belanja = " + m.getPoin()); // Harus 1660
    }
}
```
