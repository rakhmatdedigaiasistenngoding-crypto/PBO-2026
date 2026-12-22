# Program Kasir Warung Makmur Jaya — Versi 3e20
## *Persistence DAO* Riwayat Transaksi (*Header–Detail*): `TransaksiDao` & `CsvTransaksiDao` (CSV 9 Bahasa + Bonus `sqlite3` Python)

> [!NOTE]
> **Ketentuan Bahasa Pengumpulan Tugas (Seri 3+):**  
> Mahasiswa mengerjakan dan mengumpulkan tugas dalam bahasa **Java saja** (*single-file*: `Program_Kasir_3e20_<NPM>.java` menggunakan berkas CSV lokal tanpa pustaka JDBC eksternal) ke repositori GitHub `Private` (`PBO-2026-<NPM>`) pada branch **`versi-3e20`**. Delapan bahasa pemrograman lainnya (`C++`, `Python` [+ contoh bonus `sqlite3`], `JS`, `TS`, `PHP`, `C#`, `Kotlin`, `Dart`) disediakan di folder ini sebagai pembanding sintaks lintas ekosistem.  
> 📄 [Soal_Program_Kasir_3e20.md](./Soal_Program_Kasir_3e20.md) | 📄 [Panduan Transisi Menuju PBO](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_TRANSISI_MENUJU_PBO.md) *(Bagian 2.B baris 122–162 & Bagian 3 baris 163–258)* | 👉 [Panduan Setup VS Code & 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md) | 👉 [Panduan GitHub & Branch (PDF)](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_GITHUB_DAN_BRANCH_MAHASISWA.pdf)

---

## 1. Identitas & Fokus Utama Versi `3e20`

- **Topik Utama:** *Persistence Layer* berbasis ***Data Access Object (DAO)* *Header–Detail*** — melengkapi `BarangRepository` & `PelangganRepository` (`3e10`) dengan kontrak `TransaksiDao` untuk mencatat histori faktur penjualan dan rincian item belanja secara permanen (*append-only*) ke disk.
- **Konsep yang Dipelajari:**
  1. **Kontrak Abstraksi `TransaksiDao` (`interface`):**
     - `simpanTransaksi(Transaksi trx)` — menyimpan 1 baris ringkasan faktur (*header*) serta $N$ baris item belanja (*detail*) tanpa menimpa riwayat sebelumnya.
     - `hitungJumlahTransaksiTersimpan()` — menghitung jumlah faktur yang sudah tersimpan di CSV agar penomoran nota (`TRX261201-001`, `-002`, `-003`, ...) terus berlanjut lintas *restart* aplikasi.
     - `muatRingkasanRiwayat()` — membaca kembali daftar ringkasan histori faktur dari disk untuk ditampilkan pada laporan rekapitulasi tutup shift.
  2. **Implementasi CSV *Header–Detail* Mode *Append* (`CsvTransaksiDao`):**
     - `riwayat_transaksi_3e20.csv` (*Header*): `no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat`.
     - `detail_item_3e20.csv` (*Detail*): `no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal`.
     - Kedua berkas ditulis dalam UTF-8 tanpa BOM dengan pemisah titik koma (`;`), dan baris *header* kolom hanya ditulis saat berkas baru dibuat atau masih kosong.
  3. **Kolaborasi *Repository* + *DAO* via *Dependency Injection* di `Kasir`:**
     - `Kasir` menerima `BarangRepository`, `PelangganRepository`, dan `TransaksiDao` lewat konstruktor, memuat stok serta pelanggan dari `katalog_3e20.csv` dan `pelanggan_3e20.csv`, lalu menyinkronkan stok, poin Member, serta faktur transaksi setelah pembayaran lunas.
  4. **Bonus Referensi Database SQLite pada Python:**
     - Berkas [Program_Kasir_3e20.py](./Program_Kasir_3e20.py) turut menyertakan `SqliteTransaksiDao` berbasis modul bawaan `sqlite3` (dengan relasi tabel `transaksi` dan `detail_transaksi` ber-*Foreign Key*, diaktifkan lewat flag `--sqlite`) sebagai bukti pertukaran backend penyimpanan tanpa mengubah alur inti `Kasir`.

---

## 2. Karakteristik Data Baseline Dosen

Program contoh baseline dosen melakukan *auto-seed* **4 produk acak non-sekuensial** lintas subclass (`tanggal referensi: 01-12-2026`) ke `katalog_3e20.csv`:

| No | Kode | Nama Produk | Kategori | Subclass Konkret | Harga Normal | Info Khusus (`info_khusus`) | Harga Jual | Status |
| :-: | :---: | :--- | :--- | :--- | :---: | :--- | :---: | :---: |
| 1 | `BRG08` | Susu Kental Manis Putih 370 g | Minuman | `BarangKonsumsi` | Rp 12.500 | `08-12-2026` (7 hari) | **Rp 10.000** | `DISKON 20%` |
| 2 | `BRG19` | Cairan Pencuci Piring Jeruk Nipis 750 ml | Perlengkapan Rumah | `BarangRumahTangga` | Rp 14.000 | `RUSAK_RINGAN` | **Rp 11.900** | `DISKON 15%` |
| 3 | `BRG01` | Beras Ramos Pandan Wangi 5 kg | Sembako | `BarangKonsumsi` | Rp 68.000 | `20-11-2027` | Rp 68.000 | `LAYAK` |
| 4 | `BRG14` | Saus Sambal Ekstra Pedas Botol 335 ml | Bumbu Dapur | `BarangKonsumsi` | Rp 15.000 | `01-11-2026` (lewat) | Rp 15.000 | `TIDAK LAYAK` |

Daftar pelanggan awal yang di-*seed* otomatis ke `pelanggan_3e20.csv`:
- `PLG-01` — **Ibu Sari** (`Reguler`, `0 poin`)
- `PLG-02` — **Pak Andi** (`Member`, `MBR-2026-01`, saldo awal `1.200 poin`)
- `PLG-03` — **Mba Rina** (`Member`, `MBR-2026-02`, saldo awal `0 poin`)

---

## 3. Rangkuman Tugas Modifikasi Mahasiswa (*The Missing Code*)

1. **`TGS-3E20-01` — Atribut `satuan_<NPM>` + Simpan di Katalog & Detail CSV + 10 Barang Acak:** Tambahkan `protected String satuan_<NPM>` pada `abstract class Barang` (lengkap dengan overload konstruktor ber-default `"unit"`), ikut simpan pada `katalog_3e20.csv` maupun `detail_item_3e20.csv`, serta perluas *seed* katalog menjadi **10 barang acak** dari Master `BRG01–BRG20`.
2. **`TGS-3E20-02` — Method `cariTransaksiByPelanggan_<NPM>(String idPelanggan)` pada `TransaksiDao`:** Deklarasikan pada `interface TransaksiDao` dan implementasikan di `CsvTransaksiDao` untuk menyaring riwayat faktur dari `riwayat_transaksi_3e20.csv` berdasarkan `id_pelanggan` (*case-insensitive*).
3. **`TGS-3E20-03` — Laporan Histori & Filter Pelanggan di `tampilkanRekapitulasiShift()`:** Tampilkan histori transaksi permanen lewat `muatRingkasanRiwayat()` serta demonstrasikan hasil filter `cariTransaksiByPelanggan_<NPM>("PLG-02")` saat tutup shift `Kasir`.
4. **`TGS-3E20-04` — Watermarking Biodata, Uji Kontinuitas Restart, & Pengumpulan:** Pasang biodata asli (`namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`) di Header, Footer, dan Nota `.txt`, lakukan 2 kali eksekusi beruntun untuk memverifikasi penomoran nota berlanjut (`TRX261201-001`, `-002`, lalu `-003`), lalu kumpulkan **`Program_Kasir_3e20_<NPM>.java`** (*single-file* Java berbasis CSV lokal) ke branch **`versi-3e20`** pada repositori pribadi `PBO-2026-<NPM>`.

---

## 4. Konteks Roadmap & Transisi Seri Berikutnya

- **Dari `3e10` ke `3e20`:** Melengkapi penyimpanan master (`BarangRepository` & `PelangganRepository`) dengan `TransaksiDao` (*Header–Detail* CSV mode *append*) agar histori faktur beserta detail item tersimpan permanen dan nomor transaksi berlanjut lintas *restart*.
- **Berlanjut ke `3f10` & `3f20` (*Robust Exception Handling*):** Menangani kesalahan I/O, input tidak valid, serta membangun hierarki *Custom Exception* (`StokTidakCukupException`, `BarangTidakLayakJualException`, `PoinTidakCukupException`, `PembayaranKurangException`) secara terstruktur.

---

## 5. Daftar Berkas & Panduan Eksekusi (9 Bahasa)

| Bahasa | Nama Berkas | Perintah Kompilasi / Eksekusi |
| :--- | :--- | :--- |
| **Java** *(Wajib Mahasiswa)* | [Program_Kasir_3e20.java](./Program_Kasir_3e20.java) | `javac Program_Kasir_3e20.java && java Program_Kasir_3e20` |
| **C++** *(Baseline)* | [Program_Kasir_3e20.cpp](./Program_Kasir_3e20.cpp) | `g++ -std=c++17 Program_Kasir_3e20.cpp -o kasir && ./kasir` |
| **Python** *(CSV & Bonus `sqlite3`)* | [Program_Kasir_3e20.py](./Program_Kasir_3e20.py) | `python Program_Kasir_3e20.py` *(CSV)* · `python Program_Kasir_3e20.py --sqlite` *(Bonus SQLite)* |
| **JavaScript** | [Program_Kasir_3e20.js](./Program_Kasir_3e20.js) | `node Program_Kasir_3e20.js` |
| **TypeScript** | [Program_Kasir_3e20.ts](./Program_Kasir_3e20.ts) | `npx tsx Program_Kasir_3e20.ts` |
| **PHP** | [Program_Kasir_3e20.php](./Program_Kasir_3e20.php) | `php Program_Kasir_3e20.php` |
| **C#** | [Program_Kasir_3e20.cs](./Program_Kasir_3e20.cs) | `dotnet run` *(pada proyek .NET 8)* |
| **Kotlin** | [Program_Kasir_3e20.kt](./Program_Kasir_3e20.kt) | `kotlinc Program_Kasir_3e20.kt -include-runtime -d kasir.jar && java -jar kasir.jar` |
| **Dart** | [Program_Kasir_3e20.dart](./Program_Kasir_3e20.dart) | `dart run Program_Kasir_3e20.dart` |

---

## 6. Perbandingan Mekanisme `TransaksiDao` & *Append* CSV Lintas 9 Bahasa

| Bahasa | Kontrak `TransaksiDao` | Mode *Append* Header–Detail UTF-8 Tanpa BOM | Catatan Teknis Penting |
| :--- | :--- | :--- | :--- |
| **Java** | `interface TransaksiDao` | `new FileOutputStream(path, true)` + `OutputStreamWriter(..., UTF_8)` | `try-with-resources` menutup stream otomatis; header ditulis hanya jika `!exists \|\| length() == 0` |
| **C++** | Pure virtual class (`virtual ... = 0;`) | `std::ofstream(path, std::ios::app)` (`<fstream>`) | Pengecekan ukuran file awal memastikan baris header CSV tidak ditulis berulang |
| **Python** | `class TransaksiDao(ABC):` + `@abstractmethod` | `open(..., "a", encoding="utf-8")` | Menyediakan `SqliteTransaksiDao` (`sqlite3`) dengan tabel `transaksi` & `detail_transaksi` via `--sqlite` |
| **JavaScript** | Kontrak kelas dasar / *duck typing* | `fs.appendFileSync(..., 'utf8')` | Penulisan UTF-8 di Node.js tidak menyisipkan BOM secara bawaan |
| **TypeScript** | `interface TransaksiDao` | `fs.appendFileSync(..., 'utf8')` | Tipe `Transaksi` & `string[]` pada signature DAO diperiksa saat kompilasi |
| **PHP** | `interface TransaksiDao` | `file_put_contents(..., FILE_APPEND)` / `fopen(..., 'ab')` | Penulisan berurutan ke `riwayat_transaksi_3e20.csv` dan `detail_item_3e20.csv` |
| **C#** | `interface TransaksiDao` | `new StreamWriter(path, true, new UTF8Encoding(false))` | Wajib `new UTF8Encoding(false)` agar tidak menulis BOM saat membuat berkas baru |
| **Kotlin** | `interface TransaksiDao` | `FileOutputStream(path, true)` + `OutputStreamWriter(..., UTF_8)` + `.use` | Parameter default di konstruktor `Kasir` & `CsvTransaksiDao` menjaga DI tetap ringkas |
| **Dart** | `abstract interface class TransaksiDao` | `File.writeAsStringSync(..., mode: FileMode.append, encoding: utf8)` | `FileMode.append` menambah baris akhir tanpa menimpa histori transaksi sebelumnya |
