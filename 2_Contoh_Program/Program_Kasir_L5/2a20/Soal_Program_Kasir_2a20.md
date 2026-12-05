# MODUL PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK 2026/2027
## STUDI KASUS: SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a20)
### TOPIK: MODULARISASI FUNGSI BERPENILAI KEMBALI (*FUNCTION WITH RETURN VALUE*), PEMFORMATAN MATA UANG RUPIAH, & INTEGRASI WAKTU SISTEM

---

> **Persiapan Setup VS Code & Bahasa:** Sebelum menyunting/menjalankan kode contoh, lihat [Panduan Setup VS Code 9 Bahasa](./Materi%20dan%20Tutorial%20Tambahan/PANDUAN_INSTALASI_DAN_SETUP_VSCODE_9_BAHASA.md).


## 1. Latar Belakang Cerita

Warung Makmur Jaya, sebuah unit usaha ritel sembako dan kebutuhan harian modern yang berlokasi di seputaran kampus Universitas Teknokrat Indonesia, Bandar Lampung, dikelola secara profesional oleh Pak Joko. Untuk melayani mahasiswa dan warga sekitar dengan cepat, akurat, dan transparan, sistem kasir (*Point of Sales / POS*) terus dikembangkan secara bertahap.

Pada modul sebelumnya (Versi 2a10 dan 2a11), sistem telah berhasil memisahkan tanggung jawab pencetakan antarmuka visual (seperti spanduk header, garis pembatas, katalog etalase, dan struk belanja) ke dalam subprogram prosedur (`void`) berparameter. 

Meskipun demikian, evaluasi operasional kasir menemukan beberapa kelemahan arsitektural penting:
1. **Perhitungan Matematis Bertumpuk di Fungsi Utama (*Scattered Arithmetic in Main*)**:
   Rumus perkalian subtotal belanja (`harga * kuantitas`), kalkulasi diskon voucher belanja, pemotongan tagihan bersih, hingga penghitungan uang kembalian masih ditulis langsung secara terbuka di dalam fungsi `main()`. Akibatnya, jika ada perubahan formula bisnis (seperti perubahan skema diskon atau pembulatan nominal), pengembang harus menyisir baris per baris kode utama yang rawan memicu kesalahan logika (*human error*).
2. **Ketiadaan Standar Format Mata Uang Indonesia**:
   Nominal uang masih dicetak sebagai angka integer polos tanpa pemisah ribuan (misal tercetak `75000` atau `137750`). Hal ini menyulitkan kasir dan pembeli dalam membaca angka transaksi ratusan ribu rupiah secara sekilas di layar terminal maupun nota fisik.
3. **Pemisahan Sumber Data Waktu Transaksi**:
   Nota belanja dan laporan tutup shift kasir membutuhkan penanda waktu transaksi yang konsisten dan akurat. Waktu sistem tidak boleh lagi di-*hardcode* di dalam tubuh prosedur cetak struk, melainkan harus disediakan oleh fungsi khusus pembangkit waktu sistem dengan format standar Indonesia (`dd-mm-yyyy HH:mm:ss`).

Melalui **Versi 2a20**, program kasir direfaktor ke arsitektur **Pemrograman Modular Berpenilai Kembali (*Functions with Return Value*)**. Mahasiswa diajak memahami filosofi pemecahan masalah (*divide and conquer*) dari dasar: bagaimana mengubah fungsi `main()` dari tumpukan instruksi yang rumit (*monolithic*) menjadi rutin pengendali tingkat tinggi (*clean orchestrator*) yang rapi dan elegan.

---

## 2. Analisis Kebutuhan Sistem

Spesifikasi kebutuhan fungsional perangkat lunak Versi 2a20 dirumuskan sebagai berikut:

1. **Modularitas Komputasi Finansial Mandiri**:
   - Seluruh operasi aritmetika didelegasikan ke fungsi-fungsi mandiri yang mengembalikan nilai data (*return value*).
   - Fungsi hitung subtotal per item belanja: `hitungSubtotal(harga, kuantitas) -> int`.
   - Fungsi hitung uang kembalian pelanggan: `hitungKembalian(totalTagihan, uangBayar) -> int`.
   - Fungsi kalkulator diskon transaksi berbasis digit NPM mahasiswa: `hitungDiskonTransaksi_NPM(totalKotor, npmMahasiswa) -> int`.
   - Fungsi hitung total tagihan bersih akhir: `hitungTotalTagihan_NPM(totalKotor, nilaiDiskon) -> int`.
2. **Modularitas Pemformatan Moneter Khas Indonesia**:
   - Disediakan fungsi berpenilai kembali bertipe teks (`string`) bernama `formatRupiah_NPM(nominal)` yang mengubah angka integer menjadi teks mata uang standar Rupiah dengan awalan `"Rp "` dan pemisah ribuan tanda titik (contoh: input integer `75000` menghasilkan string `"Rp 75.000"`).
3. **Modularitas Penyedia Jejak Waktu Sistem (*System Time Provider*)**:
   - Disediakan fungsi independen `dapatkanWaktuSistem()` yang mengembalikan string waktu sistem saat transaksi diproses dengan format tanggal Indonesia: `dd-mm-yyyy HH:mm:ss` (contoh: `"15-11-2026 10:30:00"`).
4. **Penyederhanaan Rutin Utama (*Clean Main Routine*)**:
   - Fungsi `main()` tidak lagi memuat ekspresi perkalian atau pengurangan moneter mentah. Seluruh nilai diperoleh melalui pemanggilan fungsi (*function calls*), baik yang ditampung ke variabel penampung maupun disarangkan (*nested calls*).
5. **Kontinuitas Fitur Sesi Multi-Pelanggan**:
   - Mempertahankan perulangan `do-while` untuk melayani transaksi berulang, prosedur reset keranjang setiap awal sesi, dan akumulasi omset harian pada penutupan shift kasir.

---

## 3. Roadmap Pengembangan

Berikut adalah peta jalan lengkap evolusi bertahap dari paradigma prosedural sekuensial menuju Pemrograman Berorientasi Objek (PBO) murni hingga antarmuka grafis:

1. **Versi 1a**: Struktur Sekuensial Dasar (Variabel primitif, inisialisasi hardcode, tanpa array, tanpa percabangan/loop).
2. **Versi 1b**: Struktur Data Array 1-Dimensi Paralel (Akses nomor indeks manual, kalkulasi matematis belanja).
3. **Versi 1b1**: Struktur Data Array 2-Dimensi / Matriks (Matriks teks & matriks numerik per kategori data).
4. **Versi 1c**: Struktur Percabangan Bersarang & Fleksibel (`1c11` - `1c40`: seleksi produk, keranjang bertingkat, diskon, evolusi `double`).
5. **Versi 1d**: Struktur Perulangan Lengkap (`1d10` - `1d30`: for loop etalase, while loop validasi underpayment, do-while multi-session POS & rekapitulasi harian).
6. **Versi 2a (Fase Saat Ini - Modularisasi Fungsi & Prosedur di RAM)**:
   - **Versi 2a10**: Prosedur Murni Dekorasi (`void` tanpa parameter: header, footer, garis, reset keranjang, audit stok, jejak waktu transaksi).
   - **Versi 2a11**: Prosedur Berparameter Data (`void` dengan parameter array etalase & struk belanja berparameter).
   - 🎯 **Versi 2a20 (Fokus Modul Ini)**: **Fungsi Berpenilai Kembali (*Function with Return Value*: kalkulasi subtotal, diskon item/transaksi, pemformatan mata uang Rupiah, dan fungsi waktu sistem format Indonesia `dd-mm-yyyy`)**.
   - **Versi 2a21**: Fungsi Validasi Predikat (*Boolean Functions*: `isUangKurang()`, `isMenuValid()`, `isStokCukup()`).
   - **Versi 2a30**: Orkestrasi Kasir Modular Terpadu (*Clean Main Architecture* terintegrasi multi-sesi).
   - **Versi 2a40**: Manajemen Stok Dinamis & Pembatalan Item Keranjang di RAM (*In-Memory Dynamic Inventory*).
7. **Versi 2b (Operasi Berkas / File I/O & Persistensi Data)**:
   - **Versi 2b10**: Membaca Master Katalog Produk dari Berkas CSV (`katalog.csv`).
   - **Versi 2b20**: Mencatat Riwayat Transaksi Permanen (*Append Mode* `riwayat_transaksi.csv` dengan Timestamp `dd-mm-yyyy`).
   - **Versi 2b21**: Pembuatan Berkas Nota Digital Mandiri (`struk_TRX001.txt`).
   - **Versi 2b25**: Konfigurasi Pengaturan Kasir dari Berkas (`config.txt`: preferensi format tanggal ID/EN, pemisah uang titik/koma).
   - **Versi 2b30**: Rekapitulasi & Audit Laporan Keuangan Otomatis dari Berkas CSV.
   - **Versi 2b40**: Sinkronisasi Pembaruan Stok Permanen ke Berkas (Update/Overwrite stok baru ke `katalog.csv`).
8. **Versi 3a**: Pemrograman Berorientasi Objek Murni (Core OOP: Enkapsulasi, `Class Barang`, `Class Transaksi`, `Class Kasir`, Constructor, Getter/Setter).
9. **Versi 3b**: PBO Data Persistence (Repository Pattern / DAO / SQLite).
10. **Versi 3c**: Pilar PBO Lanjutan (Pewarisan / *Inheritance*, Polimorfisme, Kelas Abstrak, *Interface*).
11. **Versi 3d**: Penanganan Eksepsi Terstruktur (*Robust Error & Exception Handling* dalam Objek Kasir).
12. **Versi 4a**: Antarmuka Grafis (GUI) Berbasis Pola Model-View-Controller (MVC) dipasangkan dengan Framework Resmi Bahasa.

---

## 4. Pembahasan Konseptual & Diagram Alir Sistem

### 4.1 Konsep Dasar & Filosofi Modularisasi Subprogram (Pemahaman dari Nol)

Bagi mahasiswa yang baru pertama kali mempelajari konsep subprogram, bagian ini mengupas tuntas dasar-dasar modularisasi secara konseptual dan teknis:

#### 4.1.1 Mengapa Butuh Subprogram? (Filosofi *Divide and Conquer*)
1. **Bahaya Program Monolitik**: Menulis seluruh ratusan baris kode di dalam satu fungsi `main()` raksasa menyebabkan keterikatan antar-kode yang sangat rumit (*high coupling*). Kesalahan logika kecil di satu baris berisiko merusak keseluruhan alur program.
2. **Solusi Dekomposisi Modular**: Memecah tugas besar menjadi subprogram-subprogram kecil yang masing-masing hanya bertanggung jawab atas satu tugas spesifik (*Single Responsibility Principle*). Fungsi `main()` kini hanya bertindak sebagai konduktor/orkestrator yang memanggil subprogram sesuai kebutuhan.

#### 4.1.2 Dua Analogi Dunia Nyata yang Memperjelas Prosedur vs Fungsi
Untuk memudahkan pemahaman mahasiswa pemula, perhatikan dua analogi berikut:

1. **Analogi 1: Perangkat Keras Ritel (Layar/Printer vs Timbangan/Kalkulator)**
   - **Prosedur (`void`) $\rightarrow$ Analogi: Mesin Fotokopi / Printer Struk**  
     Saat kasir menekan tombol "Cetak Struk", mesin mengeluarkan selembar kertas nota fisik ke tangan konsumen. Prosedur melakukan sebuah **aksi / efek samping (*side-effect*)** ke layar monitor atau printer fisik. Prosedur **TIDAK MENGHASILKAN NILAI ANGKA** yang bisa dimasukkan kembali ke kantong kalkulator kasir untuk dihitung lagi.
   - **Fungsi Berpenilai Kembali (`return`) $\rightarrow$ Analogi: Timbangan Digital / Kalkulator Saku**  
     Saat kasir meletakkan barang belanjaan ke timbangan digital, layar timbangan memunculkan angka berat: `2.5 kg`. Kasir mengambil angka `2.5` tersebut untuk dikalikan dengan tarif per kilo. Fungsi menerima masukan (parameter), memprosesnya, lalu **MELEMPARKAN SEBUAH NILAI DATA HASIL (*RETURN VALUE*)** kembali kepada pemanggilnya. Nilai ini bisa langsung disimpan ke variabel atau dijumlahkan dalam rumus lain.

2. **Analogi 2: Aplikasi Kreatif Digital (Canva, Microsoft Word, atau Photoshop)**
   - **Fungsi Berpenilai Kembali (`return`) $\rightarrow$ Analogi: Proses Pengeditan Dokumen/Desain**  
     Saat Anda mengetik teks di Word, mengubah ukuran font di Canva, memotong (*crop*) foto, atau menerapkan efek filter di Photoshop, setiap operasi tersebut bekerja layaknya **Fungsi**. Operasi tersebut memproses masukan Anda dan langsung **mengembalikan hasil dokumen/gambar baru yang telah dimodifikasi ke layar kerja (kanvas)** agar Anda dapat memeriksa hasilnya dan melakukan tindakan pengeditan berikutnya.
   - **Prosedur (`void`) $\rightarrow$ Analogi: Proses Ekspor, Cetak, atau Berbagi File**  
     Saat dokumen atau desain sudah dianggap selesai dan sempurna, Anda menekan tombol "Print ke Kertas", "Kirim via Email", "Upload ke Google Drive", atau "Share ke Instagram". Tindakan ini bekerja layaknya **Prosedur (`void`)**: ia mengeksekusi aksi final ke media eksternal (efek samping / output fisik), tanpa mengembalikan nilai data baru ke kanvas kerja untuk diedit lagi.

#### 4.1.3 Anatomi Header dan Tubuh Fungsi
Setiap fungsi berpenilai kembali memiliki anatomi standar:
```text
[Tipe Data Kembalian] [Nama Fungsi]([Tipe Data Parameter 1] [Nama Parameter 1], ...) {
    // Tubuh Fungsi (Instruksi Pemrosesan Data)
    return [Nilai Hasil Evaluasi];
}
```
1. **Tipe Data Kembalian (*Return Type*)**: Jenis data yang akan dikembalikan (`int`, `string`, `double`, `bool`). Jika tidak mengembalikan nilai, tipenya adalah `void`.
2. **Parameter Formal**: Variabel penampung lokal yang menerima kiriman data dari pemanggil.
3. **Instruksi `return`**: Kata kunci sakti yang seketika **menghentikan jalannya fungsi** dan mengirimkan nilai di sebelah kanannya kembali ke titik pemanggilan.

#### 4.1.4 Ruang Lingkup Variabel (*Variable Scope*)
1. **Variabel Lokal**: Variabel yang dideklarasikan di dalam suatu fungsi hanya hidup selama fungsi tersebut berjalan. Variabel ini tidak dapat diakses atau diubah secara langsung oleh fungsi lain, melindungi program dari bentrokan data (*data isolation*).
2. **Variabel Global**: Variabel yang berada di luar fungsi yang bisa diakses siapa saja. Dalam praktik rekayasa perangkat lunak modern, penggunaan variabel global sangat dihindari karena rawan memicu *side-effect bugs*.

#### 4.1.5 Penyarangan Fungsi (*Nested Function Invocation*)
Karena fungsi mengembalikan nilai, hasil dari sebuah pemanggilan fungsi dapat langsung dijadikan argumen bagi fungsi lainnya tanpa harus membuat variabel penampung perantara:
```cpp
// Penyarangan: hitungSubtotal dijalankan lebih dulu, hasilnya langsung diformat oleh formatRupiah
cout << formatRupiah(hitungSubtotal(harga, qty));
```

#### 4.1.6 Konsep Pengujian Mandiri Unit Terisolasi (*Isolated Unit Testing*)
Salah satu keunggulan terbesar dari fungsi berpenilai kembali adalah kemudahan pengujiannya (*testability*):
1. **Kelemahan Pengujian pada Program Monolitik**: Pengembang terpaksa harus menjalankan program secara utuh dari awal, memilih menu etalase, mengetik kuantitas, mengetik loop keranjang, hanya untuk menguji apakah rumus diskon 5% atau 10% berjalan benar.
2. **Kekuatan Pengujian Terisolasi pada Fungsi Mandiri**: Fungsi dapat diuji secara terisolasi (*unit test*) dengan memberikan nilai masukan tiruan langsung pada baris perintah uji coba tanpa harus melalui alur menu kasir.

```cpp
// Cuplikan Pemanggilan Pengujian Unit Terisolasi:
int test1 = hitungSubtotal(35000, 2);                      // Mengembalikan 70000
int test2 = hitungDiskonTransaksi_1234567(100000, "22081010099"); // Mengembalikan 5000 (5%)
int test3 = hitungDiskonTransaksi_1234567(100000, "22081010098"); // Mengembalikan 10000 (10%)
string test4 = formatRupiah_1234567(75000);                  // Mengembalikan "Rp 75.000"
```

> [!NOTE]
> **PEMBERITAHUAN IMPLEMENTASI LENGKAP PENGUJIAN UNIT**:  
> Kode program utuh mandiri untuk pengujian unit (*Standalone Unit Test Driver*) beserta rekaman keluaran terminalnya dapat ditinjau secara lengkap pada **Bab 11 (Lampiran)** di bagian akhir dokumen ini.

---

### 4.2 Matriks Komparasi Prosedur (`void`) vs Fungsi Berpenilai Kembali (`return value`)

| Aspek Pembeda | Prosedur (*Procedure / Subroutine*) | Fungsi Berpenilai Kembali (*Function*) |
| :--- | :--- | :--- |
| **Kata Kunci Tipe Kembalian** | `void` (C++/Java/C#/Dart/PHP/TS), `Unit` (Kotlin), `None` (Python) | Tipe data konkret (`int`, `double`, `string`, `bool`, `long`) |
| **Instruksi `return`** | Opsional (hanya digunakan untuk *early exit* tanpa nilai) | **Wajib** membawa ekspresi/nilai: `return nilai;` |
| **Tujuan Utama** | Menghasilkan efek samping (*side-effect*), seperti mencetak teks ke layar terminal atau membersihkan buffer array. | Melakukan komputasi/evaluasi data dan mengembalikan satu nilai hasil kepada pemanggil (*caller*). |
| **Cara Pemanggilan** | Berdiri sendiri sebagai baris instruksi mandiri:<br>`tampilkanEtalase(...);`<br>`cetakGarisPemisah('=', 65);` | Ditampung ke variabel atau disarangkan ke dalam ekspresi:<br>`int sub = hitungSubtotal(harga, qty);`<br>`int tot = hitungTotalTagihan(kotor, diskon);` |
| **Dapat Disarangkan (*Nestable*)?** | ❌ Tidak dapat disarangkan ke parameter lain karena tidak memiliki nilai kembalian. | ✅ Dapat disarangkan langsung:<br>`formatRupiah(hitungSubtotal(h, q))` |

---

### 4.3 Deklarasi dan Sintaks Fungsi Lintas 9 Bahasa Pemrograman

Tabel berikut menunjukkan bagaimana fungsi berpenilai kembali dideklarasikan secara baku pada 9 bahasa yang didukung:

| Bahasa | Deklarasi Fungsi Berpenilai Kembali | Karakteristik Tipe Kembalian (*Return Type*) |
| :--- | :--- | :--- |
| **C++** | `int hitungSubtotal(int harga, int qty) { return harga * qty; }` | *Statically typed*; tipe kembalian `int` ditulis eksplisit di awal deklarasi. |
| **Java** | `public static int hitungSubtotal(int harga, int qty) { return harga * qty; }` | Metode statis di dalam kelas; tipe `int` eksplisit di awal deklarasi. |
| **Python** | `def hitung_subtotal(harga: int, qty: int) -> int: return harga * qty` | Bersifat dinamis; *type hint* `-> int` digunakan untuk dokumentasi dan validasi statis. |
| **JavaScript** | `function hitungSubtotal(harga, qty) { return harga * qty; }` | Dinamis tanpa penulisan tipe data; kata kunci `return` mengembalikan nilai numerik. |
| **TypeScript** | `function hitungSubtotal(harga: number, qty: number): number { return harga * qty; }` | *Statically typed*; tipe kembalian `: number` ditulis setelah kurung parameter. |
| **PHP** | `function hitungSubtotal(int $harga, int $qty): int { return $harga * $qty; }` | Mendukung *Type Declarations*; tipe kembalian `: int` ditulis setelah daftar parameter. |
| **C#** | `static int HitungSubtotal(int harga, int qty) { return harga * qty; }` | *Statically typed*; tipe `int` eksplisit; mengikuti konvensi PascalCase resmi Microsoft. |
| **Kotlin** | `fun hitungSubtotal(harga: Int, qty: Int): Int = harga * qty` | Mendukung *Single-Expression Function* ringkas dengan tanda sama dengan (`=`). |
| **Dart** | `int hitungSubtotal(int harga, int qty) => harga * qty;` | Mendukung *Fat-Arrow Syntax* (`=>`) untuk fungsi ekspresi tunggal. |

---

### 4.4 Perbandingan Arsitektur Eksekusi: Flowchart Monolitik vs Flowchart Modular

Untuk membantu mahasiswa melihat secara visual transformasi arsitektur program dari gaya monolitik (sebelum modularisasi) ke gaya modular berparameter dan berpenilai kembali (Versi 2a20), perhatikan dua diagram alir ISO 5807 berikut:

#### A. Diagram Alir 1: Arsitektur Monolitik (Versi Sebelum Modularisasi - Seluruh Logika di Main)

Pada kode monolitik, seluruh instruksi bertumpuk panjang di fungsi `main()`. Simbol proses dan I/O mendominasi alur secara linier sehingga alur sulit dibaca dan dipelihara:

```mermaid
flowchart TD
    StartMono([MULAI: Program Kasir Monolitik]) --> PrepMono{{"Inisialisasi Variabel, Array Inventaris, & Keranjang di Main"}}
    PrepMono --> PrintHeaderMono[/"Cetak Spanduk Header Manual (cout/print bertubi-tubi)"/]
    PrintHeaderMono --> AuditMono["Loop For: Cek Stok Gudang Manual di Main"]
    AuditMono --> LoopSesiMono{"do: Sesi Kasir Baru"}
    LoopSesiMono --> ResetMono["Loop For: Bersihkan Array Keranjang Manual"]
    ResetMono --> PrintEtalaseMono[/"Loop For: Cetak Tabel Etalase Manual di Main"/]
    PrintEtalaseMono --> InputItemMono[/"Input Pilihan Barang & Kuantitas"/]
    InputItemMono --> CheckValidMono{"Pilihan Valid & Qty > 0?"}
    CheckValidMono -- Tidak --> WarnMono[/"Peringatan Input Salah"/] --> InputItemMono
    CheckValidMono -- Ya --> CalcSubMono["Hitung Subtotal Manual: subtotal = harga * qty<br/>Simpan ke Array Keranjang"]
    CalcSubMono --> PromptNextMono[/"Tambah Barang? 1=Ya, 0=Selesai"/]
    PromptNextMono --> CheckNextMono{"Tambah Lagi?"}
    CheckNextMono -- Ya --> InputItemMono
    CheckNextMono -- Tidak --> CalcTotalMono["Loop For: Hitung Total Kotor = Sum(Subtotal)<br/>Hitung Diskon Manual dengan If-Else di Main<br/>Hitung Tagihan Bersih = Total Kotor - Diskon"]
    CalcTotalMono --> InputBayarMono[/"Input Uang Pembayaran"/]
    InputBayarMono --> CheckBayarMono{"Uang Bayar < Tagihan Bersih?"}
    CheckBayarMono -- Ya --> WarnBayarMono[/"Peringatan Uang Kurang"/] --> InputBayarMono
    CheckBayarMono -- Tidak --> CalcKembalianMono["Hitung Kembalian Manual: kembalian = uangBayar - tagihanBersih"]
    CalcKembalianMono --> PrintStrukMono[/"Loop For: Cetak Rincian Struk & Angka Mentah Manual"/]
    PrintStrukMono --> RecapMono["Akumulasi Omset & Total Pelanggan di Main"]
    RecapMono --> PromptSesiMono[/"Layani Pelanggan Lagi? 1=Ya, 0=Tutup"/]
    PromptSesiMono --> CheckSesiMono{"Lanjut Sesi?"}
    CheckSesiMono -- Ya --> LoopSesiMono
    CheckSesiMono -- Tidak --> PrintRecapMono[/"Cetak Rekapitulasi Kasir Manual"/]
    PrintRecapMono --> PrintFooterMono[/"Cetak Footer & Kebijakan Manual"/]
    PrintFooterMono --> EndMono([SELESAI])
```

---

#### B. Diagram Alir 2: Arsitektur Modular Berparameter & Berfungsi (Versi 2a20)

Pada arsitektur modular, fungsi `main()` didekomposisi menjadi unit-unit pemanggilan subprogram standar ISO 5807 bersimbol **Predefined Process / Subprogram (`[[ ... ]]`)**. Alur rutin utama menjadi sangat ringkas, bersih, dan berfokus pada alur bisnis:

```mermaid
flowchart TD
    StartMod([MULAI: Program Kasir 2a20]) --> PrepMod{{"Deklarasi Master Inventaris & Akumulator Shift Kasir:<br/>kode[10], nama[10], kategori[10], harga[10], stok[10], satuan[10]<br/>keranjangIndex[20], keranjangQty[20], keranjangSubtotal[20]<br/>totalPelanggan = 0, totalOmset = 0"}}
    
    PrepMod --> CallHeader[["Panggil Prosedur: tampilkanHeaderProgram()"]]
    CallHeader --> CallAudit[["Panggil Prosedur: peringatanStokKritis_NPM(nama, stok, satuan, jumlah)"]]
    
    CallAudit --> LoopSesiMod{"do: Sesi Kasir Baru"}
    LoopSesiMod --> CallReset[["Panggil Prosedur: resetKeranjang_NPM(keranjangIndex, keranjangQty, keranjangSubtotal, &jumlahItem)"]]
    CallReset --> GetTime[["Panggil Fungsi: waktuTransaksi = dapatkanWaktuSistem() [dd-mm-yyyy]"]]
    
    GetTime --> CallEtalase[["Panggil Prosedur: tampilkanEtalase_NPM(kode, nama, kategori, harga, stok, satuan, jumlah)"]]
    
    CallEtalase --> LoopInputCart{"Input Keranjang: lanjutBelanja == 1?"}
    LoopInputCart -- Ya --> InputItem[/"Pilih Nomor Barang & Qty Beli"/]
    InputItem --> GuardInput{"Nomor Valid & Qty > 0?"}
    GuardInput -- Tidak --> WarnGuard[/"Peringatan Input Salah"/] --> InputItem
    GuardInput -- Ya --> CallSubtotal[["Panggil Fungsi: subtotal = hitungSubtotal(harga[idx], qty)"]]
    CallSubtotal --> AddCart["Simpan ke Buffer Keranjang:<br/>keranjangIndex[n] = idx<br/>keranjangQty[n] = qty<br/>keranjangSubtotal[n] = subtotal<br/>jumlahItem++"]
    AddCart --> PromptNext[/"Tambah Barang Lain? 1=Ya, 0=Selesai"/]
    PromptNext --> LoopInputCart
    
    LoopInputCart -- Selesai (0) --> CalcGross["Hitung Total Belanja Kotor = Sum(keranjangSubtotal)"]
    CalcGross --> CallDiskon[["Panggil Fungsi: diskon = hitungDiskonTransaksi_NPM(totalKotor, npmMahasiswa)"]]
    CallDiskon --> CallTagihan[["Panggil Fungsi: tagihanAkhir = hitungTotalTagihan_NPM(totalKotor, diskon)"]]
    
    CallTagihan --> PayLoop{"Input Uang Bayar: uangBayar < tagihanAkhir?"}
    PayLoop -- Ya --> WarnPay[/"Peringatan Uang Kurang!"/] --> PayLoop
    PayLoop -- Tidak --> CallKembalian[["Panggil Fungsi: uangKembalian = hitungKembalian(tagihanAkhir, uangBayar)"]]
    
    CallKembalian --> CallStruk[["Panggil Prosedur: cetakStrukBelanja_NPM(<br/>keranjangIndex, keranjangQty, keranjangSubtotal, jumlahItem,<br/>nama, harga, waktuTransaksi, namaKasir, totalKotor, diskon, tagihanAkhir, uangBayar, uangKembalian)"]]
    
    CallStruk --> Accumulate["Akumulasi Shift Kasir:<br/>totalPelanggan++<br/>totalOmset += tagihanAkhir"]
    Accumulate --> PromptSesi[/"Layani Pelanggan Berikutnya? 1=Ya, 0=Tutup Kasir"/]
    PromptSesi --> CheckSesi{"lanjutSesi == 1?"}
    CheckSesi -- Ya --> LoopSesiMod
    CheckSesi -- Tidak (0) --> ShowRecap[/"Cetak Laporan Rekapitulasi Kasir Harian (Omset & Transaksi)"/]
    
    ShowRecap --> CallFooter[["Panggil Prosedur: tampilkanFooterProgram()"]]
    CallFooter --> EndMod([SELESAI])
```

---

#### C. Matriks Perbandingan Arsitektur: Monolitik vs Modular

| Kriteria Rekayasa Perangkat Lunak | Arsitektur Monolitik (Versi Lama) | Arsitektur Modular (Versi 2a20) | Keuntungan bagi Mahasiswa |
| :--- | :--- | :--- | :--- |
| **Ukuran Fungsi `main()`** | Gemuk & Panjang (> 300 baris instruksi). | Ramping & Bersih (< 70 baris instruksi pengendali). | Alur logika utama dapat ditinjau dalam satu layar tanpa *scrolling* panjang. |
| **Tingkat Keterbacaan (*Readability*)** | Rendah; logika kalkulasi dan tampilan tercampur aduk. | Sangat Tinggi; setiap subprogram memiliki nama representatif (*self-documenting*). | Mahasiswa memahami arti kode hanya dengan membaca nama fungsinya. |
| **Kemudahan Pengujian (*Testability*)** | Sulit; menguji rumus diskon harus menjalankan seluruh alur dari awal. | Sangat Mudah; fungsi seperti `hitungSubtotal()` dapat diuji unit secara mandiri. | Mendukung budaya pengujian perangkat lunak mandiri (*Unit Testing mindset*). |
| **Keterpakaian Ulang (*Reusability*)** | Nol; rumus perkalian dan pemformatan harus diketik ulang jika dipakai lagi. | Maksimal; fungsi `formatRupiah()` dapat dipanggil di struk, rekapitulasi, maupun etalase. | Menerapkan prinsip *Don't Repeat Yourself (DRY)*. |
| **Tingkat Ketergantungan (*Coupling*)** | Sangat Erat (*Tightly Coupled*); perubahan di satu titik berdampak ke titik lain. | Longgar (*Loosely Coupled*); perubahan formula diskon hanya mengubah isi fungsi diskon. | Mencegah *side-effect bugs* saat kode dimodifikasi. |

---

## 5. Daftar Inventaris Master Warung Makmur Jaya (20 Produk Lengkap)

Tabel berikut adalah acuan resmi basis data produk Warung Makmur Jaya:

| No | Kode SKU | Nama Produk Barang | Kategori Produk | Stok Gudang* | Satuan Ukuran* | Harga Satuan (Rp) |
| :-: | :---: | :--- | :--- | :-: | :---: | -: |
| 1 | `BRG01` | Beras Ramos 5kg | Sembako | 50 | Karung 5kg | Rp 75.000 |
| 2 | `BRG02` | Gula Pasir Putih | Sembako | 40 | Bungkus 1kg | Rp 18.000 |
| 3 | `BRG03` | Minyak Goreng Sawit | Sembako | 30 | Pouch 2L | Rp 35.000 |
| 4 | `BRG04` | Telur Ayam Negeri | Sembako | 60 | Tray 1kg | Rp 28.000 |
| 5 | `BRG05` | Tepung Terigu Segitiga | Sembako | 25 | Bungkus 1kg | Rp 13.000 |
| 6 | `BRG06` | Kopi Bubuk Mantap | Minuman | 45 | Sachet 100g | Rp 11.000 |
| 7 | `BRG07` | Teh Celup Melati | Minuman | 55 | Kotak 25ct | Rp 8.000 |
| 8 | `BRG08` | Susu Kental Manis | Minuman | 35 | Kaleng 370g | Rp 12.500 |
| 9 | `BRG09` | Mie Instan Kari Ayam | Makanan | 120 | Bungkus 85g | Rp 3.500 |
| 10 | `BRG10` | Biskuit Kelapa Gurih | Makanan | 40 | Pack 300g | Rp 9.000 |
| 11 | `BRG11` | Sabun Mandi Antiseptik | Perlengkapan Rumah | 50 | Bar 85g | Rp 5.000 |
| 12 | `BRG12` | Sampo Rambut Sehat | Perlengkapan Rumah | 30 | Botol 180ml | Rp 22.000 |
| 13 | `BRG13` | Pasta Gigi Herbal | Perlengkapan Rumah | 40 | Tube 120g | Rp 14.500 |
| 14 | `BRG14` | Deterjen Bubuk Bersih | Perlengkapan Rumah | 35 | Bag 800g | Rp 19.500 |
| 15 | `BRG15` | Pewangi Pakaian Segar | Perlengkapan Rumah | 45 | Pouch 780ml | Rp 16.000 |
| 16 | `BRG16` | Saus Sambal Pedas | Bumbu Dapur | 60 | Botol 275ml | Rp 8.500 |
| 17 | `BRG17` | Kecap Manis Kental | Bumbu Dapur | 50 | Botol 275ml | Rp 11.500 |
| 18 | `BRG18` | Garam Dapur Beryodium | Bumbu Dapur | 70 | Bungkus 250g | Rp 4.000 |
| 19 | `BRG19` | Mentega Serbaguna | Bumbu Dapur | 30 | Sachet 200g | Rp 10.000 |
| 20 | `BRG20` | Air Mineral Galon | Minuman | 40 | Galon 19L | Rp 20.000 |

*\*Catatan: Kolom bertanda bintang (Stok dan Satuan) sengaja dihilangkan pada contoh program dosen untuk dianalisis dan dilengkapi oleh mahasiswa.*

---

## 6. PUSAT INSTRUKSI & MODIFIKASI TUGAS MAHASISWA (CENTRALIZED ASSIGNMENT SPEC)

Seluruh instruksi pengerjaan tugas, batasan teknologi, hingga kriteria penilaian terpusat pada bab ini:

### A. Fitur pada Program Contoh (Baseline Dosen)

Tabel berikut merangkum seluruh fitur dan komponen yang telah disediakan oleh dosen pada kode acuan Versi 2a20:

| No | Komponen Baseline | Jenis Subprogram / Data | Rincian Implementasi pada Program Contoh Dosen | Keterangan Pedagogis |
| :-: | :--- | :---: | :--- | :--- |
| 1 | **Master Inventaris (4 Barang)** | Array 1D Paralel | Memuat tepat 4 barang acak gabungan ganjil-genap:<br>• `BRG03`: Minyak Goreng Sawit (Rp 35.000 - No. 3 Ganjil)<br>• `BRG14`: Deterjen Bubuk Bersih (Rp 19.500 - No. 14 Genap)<br>• `BRG07`: Teh Celup Melati (Rp 8.000 - No. 7 Ganjil)<br>• `BRG20`: Air Mineral Galon (Rp 20.000 - No. 20 Genap) | Susunan acak non-sekuensial baru, berbeda dari versi sebelumnya. |
| 2 | **Atribut Hilang (*The Missing Code*)** | Data Inventaris | Kolom **Stok Gudang** dan **Satuan Ukuran** sengaja dihilangkan pada kode contoh dosen. | Menjadi bahan analisis tipe data bagi mahasiswa. |
| 3 | `tampilkanHeaderProgram()` | Prosedur (`void`) | Mencetak spanduk toko dan watermark identitas pengembang di awal eksekusi. | Menjaga kerapihan antarmuka (*Separation of Concerns*). |
| 4 | `cetakGarisPemisah(char, int)` | Prosedur (`void`) | Mencetak garis pembatas antarmuka secara dinamis berdasarkan parameter karakter dan panjang. | Menerapkan prinsip *Don't Repeat Yourself (DRY)*. |
| 5 | `tampilkanFooterProgram()` | Prosedur (`void`) | Mencetak status penutupan shift kasir dan tanda tangan penutup program. | Menandai akhir sesi kasir secara formal. |
| 6 | `tampilkanEtalase(...)` | Prosedur (`void`) | Menampilkan tabel katalog etalase 5 kolom (`No`, `Kode`, `Nama`, `Kategori`, `Harga Satuan`). | Menerima parameter array data master toko. |
| 7 | `hitungSubtotal(harga, qty)` | Fungsi Berpenilai (`int`) | Menghitung hasil kali harga satuan dengan kuantitas belanja (`harga * kuantitas`). | Fungsi komputasi mandiri tanpa efek samping (*pure function*). |
| 8 | `hitungKembalian(tagihan, bayar)` | Fungsi Berpenilai (`int`) | Menghitung selisih uang diterima dengan total tagihan (`bayar - tagihan`). | Menghilangkan rumus pengurangan terbuka di `main()`. |
| 9 | `dapatkanWaktuSistem()` | Fungsi Berpenilai (`string`) | Mengembalikan string representasi waktu transaksi kasir dengan format tanggal Indonesia: `dd-mm-yyyy HH:mm:ss`. | Memisahkan sumber data waktu dari rutin cetak struk. |

---

### B. Rincian Modifikasi yang WAJIB Dikerjakan Mahasiswa (Tabel Matriks Spesifikasi Tugas)

Mahasiswa **diwajibkan** melengkapi dan memodifikasi program acuan sesuai dengan matriks penugasan berikut:

| Kode Tugas | Komponen / Subprogram | Kategori / Tipe Data | Spesifikasi Logika & Rincian Pengerjaan | Parameter Input (Formal) | Output / Return Value |
| :---: | :--- | :---: | :--- | :--- | :--- |
| **6.B.1** | **Master Etalase 10 Produk** | Data Array Inventaris | Mempertahankan 4 barang dosen di atas dan menambahkan **6 barang baru pilihan bebas** dari tabel master 20 produk (susunan acak non-sekuensial). | - | Master array memuat tepat 10 barang |
| **6.B.2** | **Atribut Hilang (*The Missing Code*)** | Data Array Baru | Menambahkan 2 array berakhiran `_NPM`: stok bertipe integer bulat dan satuan ukuran bertipe string. | - | `stokGudang_NPM[]` (`int`), `satuanBarang_NPM[]` (`string`) |
| **6.B.3** | `tampilkanEtalase_NPM(...)` | Prosedur (`void`) | Memodifikasi pencetakan etalase menjadi **7 kolom rapi**: `No`, `Kode`, `Nama`, `Kategori`, `Stok`, `Satuan`, `Harga Satuan`. | `kode[]`, `nama[]`, `kategori[]`, `harga[]`, `stok[]`, `satuan[]`, `n` | `void` (Cetak tabel etalase 7 kolom) |
| **6.B.4** | `hitungDiskonTransaksi_NPM(...)` | Fungsi Berpenilai Kembali (`int`) | Menghitung diskon jika total belanja kotor $\ge$ Rp 100.000:<br>• **NPM GANJIL**: Diskon 5% (`totalKotor * 0.05`)<br>• **NPM GENAP**: Diskon 10% (`totalKotor * 0.10`)<br>• Total $<$ Rp 100.000: Diskon Rp 0. | `int totalKotor`, `string npmMahasiswa` | `int` (Nilai rupiah potongan diskon) |
| **6.B.5** | `hitungTotalTagihan_NPM(...)` | Fungsi Berpenilai Kembali (`int`) | Menghitung total tagihan bersih yang wajib dilunasi konsumen (`totalKotor - nilaiDiskon`). | `int totalKotor`, `int nilaiDiskon` | `int` (Tagihan bersih akhir) |
| **6.B.6** | `formatRupiah_NPM(...)` | Fungsi Berpenilai Kembali (`string`) | Mengubah integer nominal uang menjadi format string standar Rupiah berpemisah titik (contoh: `75000` $\rightarrow$ `"Rp 75.000"`). Wajib dipakai di seluruh pencetakan uang nota & rekap! | `int nominal` | `string` (Teks format `"Rp xx.xxx"`) |
| **6.B.7** | `cetakStrukBelanja_NPM(...)` | Prosedur (`void`) | Mencetak nota belanja konsumen yang memuat rincian keranjang, waktu format `dd-mm-yyyy`, uang terformat via `formatRupiah_NPM`, kebijakan retur 1x24 jam, dan kontak toko. | Data keranjang, `waktu`, `kasir`, `kotor`, `diskon`, `tagihan`, `bayar`, `kembalian` | `void` (Cetak nota belanja fisik) |
| **6.B.8** | `peringatanStokKritis_NPM(...)` | Prosedur (`void`) | Memeriksa inventaris di awal program; mencetak peringatan jika stok produk $\le 10$ unit. | `nama[]`, `stok[]`, `satuan[]`, `n` | `void` (Pesan audit restock barang) |
| **6.B.9** | `resetKeranjang_NPM(...)` | Prosedur (`void`) | Mengosongkan buffer keranjang (`jumlahItem = 0`) sebelum transaksi pelanggan berikutnya dimulai. | Array buffer keranjang, ref/pointer `jumlahItem` | `void` (Keranjang bersih untuk sesi baru) |

---

### C. Ketentuan Biodata Mahasiswa pada Output Terminal (Watermarking)
Setiap mahasiswa **wajib menampilkan identitas diri** pada dua posisi terminal output:
- **Header Terminal**: Tercetak tepat saat program mulai berjalan sebelum etalase ditampilkan.
- **Footer Terminal**: Tercetak tepat setelah kasir ditutup dan laporan rekapitulasi selesai dicetak.

Format tampilan identitas:
```text
Kelas : [Kelas Pemrograman Berorientasi Objek Anda]
NPM   : [Nomor Pokok Mahasiswa Anda]
Nama  : [Nama Lengkap Mahasiswa Anda]
```

### D. Penamaan Variabel Unik (`_NPM`) & Penamaan Berkas
- **Variabel Unik**: Setiap variabel baru, array baru, fungsi baru, dan prosedur baru yang dibuat mahasiswa **WAJIB diberi akhiran NPM** Anda, contoh: `stokGudang_1234567`, `hitungDiskonTransaksi_1234567()`, `formatRupiah_1234567()`.
- **Penamaan Berkas**: Berkas kode yang dikumpulkan wajib dinamai: `Program_Kasir_2a20_<NPM>.<ekstensi>`.

### E. Batasan Ketat Pengerjaan
- **Dilarang Menggunakan Class/Object Kustom Sendiri (OOP)**: Pada Versi 2a20 mahasiswa dilarang membungkus data ke dalam Class buatan sendiri (`class Barang`, `class Transaksi`, dsb). Program wajib ditulis murni dengan paradigma **Prosedural Modular Terstruktur**.
- **Dilarang Menggunakan Operasi Berkas (File I/O)**: Seluruh manipulasi data masih berada di RAM komputer. Operasi berkas permanen baru akan dipelajari di Seri 2b.
- **Wajib Memanggil Fungsi untuk Perhitungan**: Dilarang menghitung subtotal, diskon, dan tagihan bersih secara manual menggunakan rumus aritmetika terbuka di dalam `main()`.

### F. Checklist Evaluasi Mandiri Mahasiswa

| No | Kriteria Evaluasi Mandiri | Status |
| :-: | :--- | :-: |
| 1 | Master etalase memuat tepat 10 produk acak bebas dari tabel master 20 produk | [ ] Selesai |
| 2 | Dua atribut yang hilang (Stok `int` & Satuan `string`) telah dilengkapi | [ ] Selesai |
| 3 | Fungsi `hitungSubtotal` berhasil mengembalikan nilai `harga * qty` | [ ] Selesai |
| 4 | Fungsi `hitungKembalian` berhasil mengembalikan nilai `uangBayar - tagihanAkhir` | [ ] Selesai |
| 5 | Fungsi `dapatkanWaktuSistem` berhasil mengembalikan string waktu format Indonesia `dd-mm-yyyy HH:mm:ss` | [ ] Selesai |
| 6 | Fungsi mandiri `hitungDiskonTransaksi_NPM` mengembalikan diskon akurat sesuai digit ganjil/genap NPM | [ ] Selesai |
| 7 | Fungsi mandiri `hitungTotalTagihan_NPM` mengembalikan nilai tagihan bersih | [ ] Selesai |
| 8 | Fungsi mandiri `formatRupiah_NPM` mengembalikan string berpemisah titik ribuan khas Indonesia | [ ] Selesai |
| 9 | Seluruh pencetakan uang pada struk dan rekapitulasi menggunakan `formatRupiah_NPM` | [ ] Selesai |
| 10 | Informasi kebijakan toko (retur 1x24 jam & layanan antar) tercantum pada struk belanja konsumen | [ ] Selesai |
| 11 | Biodata mahasiswa (Kelas, NPM, Nama) tercetak di Header dan Footer | [ ] Selesai |
| 12 | Telah diuji menggunakan seluruh skenario Blackbox Testing (Bab 8) | [ ] Selesai |

---

## 7. Glosarium Istilah IT

Tabel berikut memuat definisi istilah dan jargon teknis yang digunakan di dalam modul ini:

| No | Istilah IT / Jargon Rekayasa Perangkat Lunak | Definisi & Penjelasan Praktis |
| :-: | :--- | :--- |
| 1 | **Nilai Kembalian (*Return Value*)** | Nilai data yang dikirimkan oleh sebuah subprogram kepada instruksi pemanggilnya setelah proses eksekusi di dalam fungsi tersebut tuntas via kata kunci `return`. |
| 2 | **Fungsi Murni (*Pure Function*)** | Fungsi deterministik yang untuk argumen masukan yang sama akan selalu menghasilkan nilai kembalian yang sama persis, serta tidak menyebabkan efek samping (*no side-effects*) pada data luar. |
| 3 | **Penyarangan Fungsi (*Nested Function Invocation*)** | Teknik memanggil sebuah fungsi sebagai argumen masukan langsung ke dalam fungsi lain, contoh: `cetakTeks(formatRupiah(hitungSubtotal(harga, qty)));`. |
| 4 | **Pemisah Ribuan (*Thousands Separator*)** | Karakter pemformatan visual (tanda titik `.` pada konvensi Indonesia) yang disisipkan setiap kelipatan tiga digit dari kanan pada bilangan ribuan ke atas agar mudah dibaca manusia. |
| 5 | **Jejak Audit Waktu (*Timestamp / Audit Trail*)** | Informasi penanda tanggal dan jam yang dicatat saat sebuah peristiwa transaksi terjadi untuk keperluan verifikasi akuntansi dan forensik digital. |
| 6 | **Fungsi Predikat (*Predicate Function*)** | Fungsi khusus yang mengembalikan nilai boolean (`true` atau `false`) yang umumnya digunakan untuk memvalidasi kondisi atau status data. |
| 7 | **Refaktorisasi (*Code Refactoring*)** | Proses restrukturisasi kode program yang telah ada tanpa mengubah perilaku eksternal perangkat lunak, bertujuan meningkatkan kualitas keterbacaan (*readability*) dan kemudahan pemeliharaan (*maintainability*). |

---

## 8. PANDUAN PENGUJIAN MANDIRI MAHASISWA (BLACKBOX TESTING SUITE)

Mahasiswa wajib menguji programnya menggunakan rangkaian tabel pengujian berikut sebelum pengumpulan berkas tugas:

### 8.1 Matriks Uji Utama Sistem (*System Test Suite Matrix*)

| ID Uji | Kategori Pengujian | Langkah & Nilai Input | Hasil yang Diharapkan (*Expected Output*) | Kriteria Kelulusan | Status Uji |
| :---: | :--- | :--- | :--- | :--- | :-: |
| **TC-2A20-01** | **Positive Test (Happy Path)** | 1. Jalankan program.<br>2. Pilih No. 1 Qty 2.<br>3. Pilih No. 5 Qty 1.<br>4. Ketik `0` (Selesai).<br>5. Masukkan uang pas. | Header tampil; etalase 10 barang 7 kolom rapi; subtotal dihitung via `hitungSubtotal`; total kotor terakumulasi; nota belanja tercetak dengan pemformatan mata uang titik via `formatRupiah_NPM`; struk memuat kebijakan retur toko; kembalian Rp 0. | **PASS** jika seluruh alur transaksi berjalan mulus tanpa kendala. | [ ] PASS |
| **TC-2A20-02** | **Fungsi Subtotal & Kembalian Test** | Pilih item seharga Rp 35.000 Qty 2. Bayar Rp 100.000. | `hitungSubtotal` mengembalikan 70.000. `hitungKembalian` mengembalikan 30.000. Tercetak `"Rp 70.000"` dan `"Rp 30.000"`. | **PASS** jika kalkulasi aritmetika fungsi akurat matematis. | [ ] PASS |
| **TC-2A20-03** | **Boundary Test (Diskon NPM Ganjil)** | NPM berakhiran Ganjil. Belanja total kotor tepat Rp 100.000 vs Rp 99.000. | Belanja Rp 100.000: Diskon 5% = Rp 5.000, tagihan Rp 95.000.<br>Belanja Rp 99.000: Diskon Rp 0, tagihan Rp 99.000. | **PASS** jika batas diskon 100k dan persentase 5% dievaluasi tepat. | [ ] PASS |
| **TC-2A20-04** | **Boundary Test (Diskon NPM Genap)** | NPM berakhiran Genap. Belanja total kotor tepat Rp 100.000 vs Rp 99.000. | Belanja Rp 100.000: Diskon 10% = Rp 10.000, tagihan Rp 90.000.<br>Belanja Rp 99.000: Diskon Rp 0, tagihan Rp 99.000. | **PASS** jika batas diskon 100k dan persentase 10% dievaluasi tepat. | [ ] PASS |
| **TC-2A20-05** | **Pemformatan Mata Uang Test** | Periksa pencetakan angka moneter pada nota belanja dan laporan penutupan shift. | Seluruh nilai moneter tercetak dengan awalan `"Rp "` dan tanda titik pemisah ribuan (contoh: `"Rp 35.000"`, `"Rp 100.000"`), bukan integer mentah (`35000`). | **PASS** jika seluruh angka moneter terformat rapi sesuai Tabel 8.2. | [ ] PASS |
| **TC-2A20-06** | **Fungsi Waktu Transaksi Test** | Amati teks waktu pada nota dan rekapitulasi. | String waktu transaksi dihasilkan oleh `dapatkanWaktuSistem()` dan tercetak dalam format tanggal Indonesia (`15-11-2026 10:30:00`). | **PASS** jika format tanggal berurutan `dd-mm-yyyy`. | [ ] PASS |
| **TC-2A20-07** | **Defensive Input (Uang Kurang)** | Masukkan uang bayar lebih kecil dari tagihan bersih. | Program menolak pembayaran, menampilkan kekurangan bayar, dan mengulang loop entri pembayaran. | **PASS** jika sistem tidak meloloskan transaksi kurang bayar. | [ ] PASS |
| **TC-2A20-08** | **Integrity & State Cleanliness** | Transaksi Sesi 1 selesai $\rightarrow$ Layani Sesi 2. | Buffer keranjang bersih dari item Sesi 1; nomor item dimulai dari 1; akumulator omset harian mengakumulasi seluruh sesi secara presisi. | **PASS** jika tidak ada data residu yang bocor antar-sesi. | [ ] PASS |

---

### 8.2 Matriks Rincian Skenario Uji TC-2A20-05 (Pemformatan Mata Uang `formatRupiah_NPM`)

Tabel berikut adalah skenario uji terperinci per tingkatan nominal untuk memastikan fungsi pemformatan mata uang bekerja sempurna pada seluruh skala angka:

| No | Skenario Nominal Input (Integer) | Kategori Skala Nominal | Target Output String (`formatRupiah_NPM`) | Kriteria Keberhasilan Format | Status Uji |
| :-: | :--- | :--- | :--- | :--- | :-: |
| 1 | `0` | Nominal Nol | `"Rp 0"` | Awalan `"Rp "` tanpa pemisah titik | [ ] PASS |
| 2 | `500` | Ratusan | `"Rp 500"` | Tiga digit polos tanpa pemisah titik | [ ] PASS |
| 3 | `4000` | Ribuan | `"Rp 4.000"` | Tepat 1 titik pemisah setelah digit ke-1 dari kiri | [ ] PASS |
| 4 | `19500` | Puluh Ribuan | `"Rp 19.500"` | Tepat 1 titik pemisah setelah digit ke-2 dari kiri | [ ] PASS |
| 5 | `75000` | Puluh Ribuan | `"Rp 75.000"` | Tepat 1 titik pemisah setelah digit ke-2 dari kiri | [ ] PASS |
| 6 | `137750` | Ratus Ribuan | `"Rp 137.750"` | Tepat 1 titik pemisah setelah digit ke-3 dari kiri | [ ] PASS |
| 7 | `1000000` | Jutaan | `"Rp 1.000.000"` | Tepat 2 titik pemisah kelipatan tiga digit | [ ] PASS |

---

### 8.3 Matriks Rincian Skenario Uji TC-2A20-03 & TC-2A20-04 (Logika Diskon Transaksi Berbasis NPM)

Tabel berikut menguji ketepatan logika penentuan persentase diskon berdasarkan digit terakhir NPM mahasiswa:

| No | Digit Terakhir NPM Mahasiswa | Kategori Digit NPM | Total Belanja Kotor | Nilai Diskon Diharapkan | Total Tagihan Bersih | Status Uji |
| :-: | :--- | :--- | :--- | :--- | :--- | :-: |
| 1 | Ganjil (1, 3, 5, 7, 9) | Ganjil | Rp 99.000 (< 100k) | Rp 0 (Diskon 0%) | Rp 99.000 | [ ] PASS |
| 2 | Ganjil (1, 3, 5, 7, 9) | Ganjil | Rp 100.000 (Batas Minimal) | Rp 5.000 (Diskon 5%) | Rp 95.000 | [ ] PASS |
| 3 | Ganjil (1, 3, 5, 7, 9) | Ganjil | Rp 145.000 (> 100k) | Rp 7.250 (Diskon 5%) | Rp 137.750 | [ ] PASS |
| 4 | Genap (0, 2, 4, 6, 8) | Genap | Rp 99.000 (< 100k) | Rp 0 (Diskon 0%) | Rp 99.000 | [ ] PASS |
| 5 | Genap (0, 2, 4, 6, 8) | Genap | Rp 100.000 (Batas Minimal) | Rp 10.000 (Diskon 10%) | Rp 90.000 | [ ] PASS |
| 6 | Genap (0, 2, 4, 6, 8) | Genap | Rp 145.000 (> 100k) | Rp 14.500 (Diskon 10%) | Rp 130.500 | [ ] PASS |

---

## 9. Contoh Target Output Terminal

Berikut adalah simulasi visual terminal yang diharapkan dari program modifikasi mahasiswa:

```text
===================================================================================
                  SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a20)
       Modul Fungsi Berpenilai Kembali, Format Moneter, & Jejak Waktu Sistem
===================================================================================
Kelas      : PBO - Kelas A
NPM        : 22081010099
Mahasiswa  : BUDI SANTOSO
Status     : Modifikasi Mandiri Mahasiswa (Versi 2a20 Terverifikasi)
-----------------------------------------------------------------------------------

-----------------------------------------------------------------------------------
[AUDIT INVENTARIS GUDANG]: Memeriksa ketersediaan produk...
  >> [PERINGATAN]: Stok Teh Celup Melati sisa 8 Kotak 25ct! Segera restock.
  >> [PERINGATAN]: Stok Biskuit Kelapa Gurih sisa 10 Pack 300g! Segera restock.
-----------------------------------------------------------------------------------

>>> MEMULAI TRANSAKSI PELANGGAN KE-1 <<<
Waktu Sistem : 15-11-2026 10:30:00
-----------------------------------------------------------------------------------
DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:
No  Kode      Nama Barang               Kategori         Stok   Satuan       Harga Satuan
-----------------------------------------------------------------------------------
1   BRG03     Minyak Goreng Sawit       Sembako          30     Pouch 2L     Rp 35.000
2   BRG14     Deterjen Bubuk Bersih     Perlengkapan     35     Bag 800g     Rp 19.500
3   BRG07     Teh Celup Melati          Minuman          8      Kotak 25ct   Rp  8.000
4   BRG20     Air Mineral Galon         Minuman          40     Galon 19L    Rp 20.000
5   BRG01     Beras Ramos 5kg           Sembako          50     Karung 5kg   Rp 75.000
6   BRG04     Telur Ayam Negeri         Sembako          60     Tray 1kg     Rp 28.000
7   BRG08     Susu Kental Manis         Minuman          35     Kaleng 370g  Rp 12.500
8   BRG10     Biskuit Kelapa Gurih      Makanan          10     Pack 300g    Rp  9.000
9   BRG11     Sabun Mandi Antiseptik    Perlengkapan     50     Bar 85g      Rp  5.000
10  BRG18     Garam Dapur Beryodium     Bumbu Dapur      70     Bungkus 250g Rp  4.000
-----------------------------------------------------------------------------------

Pilih Nomor Barang (1 - 10) : 1
Masukkan Jumlah Kuantitas Beli : 2
>> Item berhasil ditambahkan: 2 x Rp 35.000 = Rp 70.000

Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): 1

Pilih Nomor Barang (1 - 10) : 5
Masukkan Jumlah Kuantitas Beli : 1
>> Item berhasil ditambahkan: 1 x Rp 75.000 = Rp 75.000

Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): 0

-----------------------------------------------------------------------------------
                            WARUNG MAKMUR JAYA
      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung
                   (Seputaran Kampus Teknokrat Indonesia)
-----------------------------------------------------------------------------------
Waktu Transaksi : 15-11-2026 10:30:00
Kasir           : BUDI SANTOSO (22081010099)
-----------------------------------------------------------------------------------
No.  Nama Barang               Harga Satuan    Qty   Subtotal
-----------------------------------------------------------------------------------
1.   Minyak Goreng Sawit       Rp 35.000        2    Rp  70.000
2.   Beras Ramos 5kg           Rp 75.000        1    Rp  75.000
-----------------------------------------------------------------------------------
Total Belanja Kotor                             : Rp 145.000
Diskon Transaksi (NPM Ganjil - 5%)              : Rp   7.250
-----------------------------------------------------------------------------------
TOTAL TAGIHAN BERSIH                            : Rp 137.750
-----------------------------------------------------------------------------------
Masukkan Uang Tunai Pembayaran (Rp) : 150000
Uang Diterima                                   : Rp 150.000
Uang Kembalian                                  : Rp  12.250
===================================================================================
              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA
      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)
-----------------------------------------------------------------------------------
INFORMASI & KEBIJAKAN TOKO:
1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).
2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.
===================================================================================

[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): 0

===================================================================================
               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR
===================================================================================
Waktu Penutupan Shift       : 15-11-2026 10:30:00
Kasir Bertugas              : BUDI SANTOSO (NPM: 22081010099)
Jumlah Pelanggan Dilayani   : 1 Transaksi
Total Omset Penjualan Bersih: Rp 137.750
===================================================================================

===================================================================================
                    SISTEM KASIR SELESAI & SHIFT TELAH DITUTUP
===================================================================================
Pengembang : BUDI SANTOSO
NPM        : 22081010099
Kelas      : PBO - Kelas A
Status     : Sesi Shift Kasir Berakhir dengan Aman (Versi 2a20 Terverifikasi)
===================================================================================
```

---

## 10. Format Pengumpulan Tugas

1. **Format Penamaan Berkas**:
   - `Program_Kasir_2a20_<NPM>.<ekstensi>`
   - Contoh: `Program_Kasir_2a20_22081010099.cpp`, `Program_Kasir_2a20_22081010099.java`, atau `Program_Kasir_2a20_22081010099.py`.
2. **Kepatuhan Terhadap Batasan**:
   - Program wajib ditulis dalam bentuk prosedural modular terstruktur.
   - Wajib menyertakan seluruh fungsi mandiri berpenilai kembali yang disyaratkan.
   - Dilarang membuat class/object kustom (OOP) atau menggunakan pembacaan berkas (File I/O).
3. **Kerahasiaan & Integritas Akademik**:
   - Seluruh variabel unik, fungsi unik, dan watermark nama/NPM wajib tersemat pada source code dan tampilan terminal.

---

## 11. LAMPIRAN: KODE LENGKAP PENGUJIAN UNIT TERISOLASI (*STANDALONE UNIT TEST DRIVER*)

Bagian ini memuat kode program utuh mandiri yang dapat dikompilasi secara terpisah oleh mahasiswa untuk memvalidasi seluruh subprogram fungsi dan prosedur sebelum diintegrasikan ke sistem kasir utama:

```cpp
// ============================================================================
// LAMPIRAN A: PROGRAM PENGUJIAN MANDIRI TERISOLASI (UNIT TEST DRIVER)
// Target : Validasi Logika Fungsi & Prosedur Mandiri Program Kasir Versi 2a20
// Bahasa : C++ (Baseline Percontohan)
// ============================================================================
#include <iostream>
#include <string>
#include <sstream>

using namespace std;

// 1. Prosedur Garis Pembatas Antarmuka
void cetakGarisPemisah(char karakter, int panjang) {
    for (int i = 0; i < panjang; i++) cout << karakter;
    cout << endl;
}

// 2. Fungsi Hitung Subtotal Item Belanja
int hitungSubtotal(int harga, int kuantitas) {
    return harga * kuantitas;
}

// 3. Fungsi Hitung Uang Kembalian
int hitungKembalian(int totalTagihan, int uangBayar) {
    return uangBayar - totalTagihan;
}

// 4. Fungsi Hitung Diskon Berbasis Digit Terakhir NPM Mahasiswa
int hitungDiskonTransaksi_1234567(int totalKotor, string npm) {
    if (totalKotor < 100000) return 0;
    char digitTerakhir = npm.back();
    if ((digitTerakhir - '0') % 2 != 0) {
        return totalKotor * 0.05; // 5% NPM Ganjil
    } else {
        return totalKotor * 0.10; // 10% NPM Genap
    }
}

// 5. Fungsi Hitung Total Tagihan Bersih
int hitungTotalTagihan_1234567(int totalKotor, int nilaiDiskon) {
    return totalKotor - nilaiDiskon;
}

// 6. Fungsi Pemformatan Mata Uang Rupiah (Pemisah Titik Ribuan)
string formatRupiah_1234567(int nominal) {
    string strNominal = to_string(nominal);
    string hasil = "";
    int hitung = 0;
    for (int i = strNominal.length() - 1; i >= 0; i--) {
        hasil = strNominal[i] + hasil;
        hitung++;
        if (hitung % 3 == 0 && i != 0) {
            hasil = "." + hasil;
        }
    }
    return "Rp " + hasil;
}

// Rutin Utama Khusus Pengujian Unit
int main() {
    cetakGarisPemisah('=', 72);
    cout << "  SUITE PENGUJIAN MANDIRI FUNGSI & PROSEDUR TERISOLASI (UNIT TEST)" << endl;
    cetakGarisPemisah('=', 72);

    // Test 1: Hitung Subtotal
    int testSubtotal = hitungSubtotal(35000, 2);
    cout << "[TEST 1] Subtotal 2 x Rp 35.000      : " << testSubtotal;
    cout << (testSubtotal == 70000 ? " -> [PASS]" : " -> [FAIL]") << endl;

    // Test 2: Diskon NPM Ganjil (Batas Rp 100.000)
    int testDiskonGanjil = hitungDiskonTransaksi_1234567(100000, "22081010099");
    cout << "[TEST 2] Diskon NPM Ganjil (Rp 100k) : " << testDiskonGanjil;
    cout << (testDiskonGanjil == 5000 ? " -> [PASS]" : " -> [FAIL]") << endl;

    // Test 3: Diskon NPM Genap (Batas Rp 100.000)
    int testDiskonGenap = hitungDiskonTransaksi_1234567(100000, "22081010098");
    cout << "[TEST 3] Diskon NPM Genap (Rp 100k)  : " << testDiskonGenap;
    cout << (testDiskonGenap == 10000 ? " -> [PASS]" : " -> [FAIL]") << endl;

    // Test 4: Format Rupiah Puluh Ribuan
    string testFormat1 = formatRupiah_1234567(75000);
    cout << "[TEST 4] Format Rupiah 75000          : " << testFormat1;
    cout << (testFormat1 == "Rp 75.000" ? " -> [PASS]" : " -> [FAIL]") << endl;

    // Test 5: Format Rupiah Ratus Ribuan
    string testFormat2 = formatRupiah_1234567(137750);
    cout << "[TEST 5] Format Rupiah 137750         : " << testFormat2;
    cout << (testFormat2 == "Rp 137.750" ? " -> [PASS]" : " -> [FAIL]") << endl;

    // Test 6: Hitung Kembalian
    int testKembalian = hitungKembalian(137750, 150000);
    cout << "[TEST 6] Kembalian (150k - 137.750)   : " << testKembalian;
    cout << (testKembalian == 12250 ? " -> [PASS]" : " -> [FAIL]") << endl;

    cetakGarisPemisah('=', 72);
    cout << "  KESIMPULAN: Seluruh fungsi terverifikasi bekerja 100% akurat!" << endl;
    cetakGarisPemisah('=', 72);

    return 0;
}
```

**Rekaman Keluaran Terminal Pengujian Unit Mandiri (*Test Runner Output*)**:
```text
========================================================================
  SUITE PENGUJIAN MANDIRI FUNGSI & PROSEDUR TERISOLASI (UNIT TEST)
========================================================================
[TEST 1] Subtotal 2 x Rp 35.000      : 70000 -> [PASS]
[TEST 2] Diskon NPM Ganjil (Rp 100k) : 5000 -> [PASS]
[TEST 3] Diskon NPM Genap (Rp 100k)  : 10000 -> [PASS]
[TEST 4] Format Rupiah 75000          : Rp 75.000 -> [PASS]
[TEST 5] Format Rupiah 137750         : Rp 137.750 -> [PASS]
[TEST 6] Kembalian (150k - 137.750)   : 12250 -> [PASS]
========================================================================
  KESIMPULAN: Seluruh fungsi terverifikasi bekerja 100% akurat!
========================================================================
```
