"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : Versi 1b (Array / List 1-Dimensi Paralel Tanpa Perulangan)
Bahasa       : Python 3.12
Target UI    : CustomTkinter / PyQt / Flet (Aplikasi Desktop & Otomatisasi)
============================================================================

DESKRIPSI VERSI 1B:
Pada Versi 1a sebelumnya, kita menyimpan data setiap produk ke dalam variabel
tunggal terpisah (nama1, nama2, nama3, dst.). Cara itu bikin kode cepat
berantakan kalau jumlah barang bertambah jadi puluhan atau ratusan!
Di Versi 1b ini, kita naik level menggunakan struktur data List 1-Dimensi
Paralel (Parallel Lists/Arrays) agar data sejenis terkumpul rapi di satu wadah:
- Memakai List 1D paralel: kode[], nama[], merk[], kategori[], harga[].
- Pengisian dan pencetakan data masih dilakukan manual per indeks [0], [1],
  [2] (BELUM memakai perulangan / looping) agar konsep indeks nol benar-benar
  terasa sebelum masuk ke materi loop.
- Belum ada Percabangan (if / elif / else / match), Input User, File I/O,
  maupun Class OOP.

ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS PYTHON):
Mengacu pada standar resmi PEP 8 (Python Enhancement Proposal 8):
1. snake_case       : Standar wajib Python untuk nama variabel lokal, list,
                      parameter, dan fungsi (contoh: kode_barang, harga_satuan).
2. PascalCase       : Standar untuk nama tipe bentukan (Class) nanti saat
                      kita masuk ke materi PBO (Versi 3a).
3. UPPER_SNAKE_CASE : Standar untuk konstanta level modul/kapasitas yang
                      nilainya tetap (contoh: JUMLAH_BARANG, PAJAK_PPN).

CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
Secara murni menurut PEP 8, konstanta di Python lazim ditulis memakai
UPPER_SNAKE_CASE (seperti `JUMLAH_BARANG` di bawah). Namun, lima variabel
identitas template (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
`kelasMahasiswa`, `versiProgram`) sengaja memakai `camelCase` sebagai kompromi
agar penamaan identitas Aturan 12 tetap seragam lintas 9 bahasa proyek
(C++, Java, Python, JS, TS, PHP, C#, Kotlin, dan Dart).

ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
- List Dinamis vs Array Statis C++: Di C++, kita mendeklarasikan ukuran array
  secara kaku saat kompilasi (`string kode[JUMLAH_BARANG];`). Di Python, tidak
  ada array statis bawaan yang kaku seperti C++; sebagai gantinya kita memakai
  struktur data `list` (`[""] * JUMLAH_BARANG`) yang diakses dengan indeks `[0]`,
  `[1]`, `[2]` persis seperti C++.
- Dynamic Typing vs Static Typing: Di C++, tipe elemen wajib dikunci di depan
  (`int harga[...]`). Di Python, `list` bisa menampung tipe apa saja, namun
  kita menjaga agar `harga` tetap berisi `int` demi kerapian data paralel.
- Perintah Output: Fungsi bawaan `print(...)` di Python adalah padanan
  langsung dari `cout <<` di C++.
- Tanpa Pembungkus Class: Sama seperti C++, Python mengizinkan fungsi
  prosedural `def main():` berdiri langsung tanpa pembungkus class (berbeda
  dengan Java atau C# yang memaksa class sejak baris pertama).
- Variabel List vs Atribut: List paralel `kode`, `nama`, `harga` di sini masih
  berstatus variabel lokal prosedural di dalam `main()`. Nanti di Versi 3a
  (PBO), sifat tiap barang disatukan menjadi "Atribut" di dalam Class.
- Fungsi vs Method: `main()` di sini adalah fungsi prosedural bebas, bukan
  "Method" milik sebuah objek.

ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
Contoh dosen ini sengaja dibatasi hanya memuat 3 produk contoh (Beras Ramos,
Gula Pasir Putih, Mie Instan) dengan 5 list inti (`kode`, `nama`, `merk`,
`kategori`, `harga`). Atribut pelengkap seperti satuan, stok, dan ukuran
sengaja DIHILANGKAN agar mahasiswa melatih analisis tipe data serta membuat
list pelengkapnya secara mandiri pada tugas praktikum dengan akhiran NPM.
"""

# Konstanta kapasitas tetap ditulis dengan UPPER_SNAKE_CASE sesuai PEP 8 (Aturan 4.3).
JUMLAH_BARANG = 3  # Kapasitas slot paralel untuk indeks [0], [1], dan [2]


def main():
    # ========================================================================
    # 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
    # ========================================================================
    # Lima variabel identitas di bawah memakai camelCase sesuai kompromi Aturan 12.
    namaPengembang = "Rakhmat Dedi G"  # Nama pengembang baseline contoh dosen
    namaMahasiswa  = "Budi Santoso"    # Template nama mahasiswa (wajib diganti saat tugas)
    npmMahasiswa   = "22081010099"     # Template NPM mahasiswa sebagai watermark keaslian
    kelasMahasiswa = "IF-26-PBO"       # Template kelas praktikum mahasiswa
    versiProgram   = "Versi 1b"        # Label versi program yang sedang berjalan

    # ========================================================================
    # 2. DEKLARASI LIST 1-DIMENSI PARALEL (KONSEP LEMARI BERSEKAT)
    # ========================================================================
    # Bayangkan 5 lemari bersekat (masing-masing punya 3 laci bernomor 0, 1, 2).
    # Data dianggap satu produk jika berada pada nomor indeks laci yang sama!
    # First-Introduction: sintaks `[""] * JUMLAH_BARANG` membuat list berisi 3 slot string kosong (padanan `string kode[3];` di C++).
    kode     = [""] * JUMLAH_BARANG  # List 1D teks untuk menampung Kode SKU tiap barang
    nama     = [""] * JUMLAH_BARANG  # List 1D teks untuk menampung Nama produk
    merk     = [""] * JUMLAH_BARANG  # List 1D teks untuk menampung Merk dagang
    kategori = [""] * JUMLAH_BARANG  # List 1D teks untuk menampung Kategori produk
    harga    = [0] * JUMLAH_BARANG   # List 1D bilangan bulat (int) untuk Harga satuan rupiah

    # ========================================================================
    # 3. INISIALISASI ELEMEN LIST MANUAL PER INDEKS (ZERO-BASED INDEXING)
    # ========================================================================
    # Seperti di C++, nomor indeks di Python SELALU dimulai dari angka 0, bukan 1.
    # Jadi kapasitas 3 berarti indeks yang sah hanyalah [0], [1], dan [2].

    # --- Elemen Indeks [0]: Produk ke-1 (Beras Ramos) ---
    kode[0]     = "BRG01"        # Mengisi laci ke-0 pada list `kode`
    nama[0]     = "Beras Ramos"  # Mengisi laci ke-0 pada list `nama`
    merk[0]     = "Maknyuss"     # Mengisi laci ke-0 pada list `merk`
    kategori[0] = "Sembako"      # Mengisi laci ke-0 pada list `kategori`
    harga[0]    = 75000          # Mengisi laci ke-0 pada list `harga` (Rp 75.000)

    # --- Elemen Indeks [1]: Produk ke-2 (Gula Pasir Putih) ---
    kode[1]     = "BRG02"             # Mengisi laci ke-1 pada list `kode`
    nama[1]     = "Gula Pasir Putih"  # Mengisi laci ke-1 pada list `nama`
    merk[1]     = "Gulaku"            # Mengisi laci ke-1 pada list `merk`
    kategori[1] = "Sembako"           # Mengisi laci ke-1 pada list `kategori`
    harga[1]    = 18000               # Mengisi laci ke-1 pada list `harga` (Rp 18.000)

    # --- Elemen Indeks [2]: Produk ke-3 (Mie Instan) ---
    kode[2]     = "BRG06"       # Mengisi laci ke-2 pada list `kode`
    nama[2]     = "Mie Instan"  # Mengisi laci ke-2 pada list `nama`
    merk[2]     = "Indomie"     # Mengisi laci ke-2 pada list `merk`
    kategori[2] = "Makanan"     # Mengisi laci ke-2 pada list `kategori`
    harga[2]    = 3000          # Mengisi laci ke-2 pada list `harga` (Rp 3.000)

    # [Catatan Missing Code]: List pelengkap (seperti satuan, stok, dan
    # ukuran) sengaja belum dibuat agar menjadi latihan analisis mahasiswa.

    # ========================================================================
    # 4. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
    # ========================================================================
    # Di Python, `print()` adalah padanan `cout <<` di C++ dan otomatis menambah newline.
    print("======================================================================")
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR ({versiProgram})")
    print("Modul Praktikum : Array 1-Dimensi Paralel Tanpa Perulangan [Python]")
    print(f"Pengembang      : {namaPengembang}")
    print("----------------------------------------------------------------------")
    print("[IDENTITAS MAHASISWA]")
    print(f"Nama  : {namaMahasiswa}")
    print(f"NPM   : {npmMahasiswa}")
    print(f"Kelas : {kelasMahasiswa}")
    print("======================================================================\n")

    # ========================================================================
    # 5. CETAK DATA BARANG DARI LIST PARALEL (MANUAL TANPA LOOPING)
    # ========================================================================
    # Perhatikan pola berulang di bawah ini! Kita memanggil [0], [1], [2] satu
    # per satu agar terasa betapa repetitifnya jika belum memakai perulangan.
    print("=== [Python] DATA BARANG WARUNG MAKMUR JAYA (ARRAY 1D) ===\n")

    # Cetak Barang pada Indeks [0]
    print(f"1. [{kode[0]}] {nama[0]} ({merk[0]})")
    print(f"   Kategori : {kategori[0]}")
    print(f"   Harga    : Rp {harga[0]}\n")

    # Cetak Barang pada Indeks [1]
    print(f"2. [{kode[1]}] {nama[1]} ({merk[1]})")
    print(f"   Kategori : {kategori[1]}")
    print(f"   Harga    : Rp {harga[1]}\n")

    # Cetak Barang pada Indeks [2]
    print(f"3. [{kode[2]}] {nama[2]} ({merk[2]})")
    print(f"   Kategori : {kategori[2]}")
    print(f"   Harga    : Rp {harga[2]}\n")

    # ========================================================================
    # 6. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
    # ========================================================================
    print("======================================================================")
    print("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]")
    print(f"Versi Program             : {versiProgram}")
    print(f"Pengembang Template       : {namaPengembang}")
    print(f"Diselesaikan oleh (Mhs)   : {namaMahasiswa}")
    print(f"NPM                       : {npmMahasiswa}")
    print(f"Kelas                     : {kelasMahasiswa}")
    print("======================================================================")


if __name__ == "__main__":
    main()

"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
   ([MULAI])
      |
      v
   {{Tetapkan konstanta modul JUMLAH_BARANG = 3}}
      |
      v
   [Cek entry point: if __name__ == "__main__" -> panggil def main()]
      |
      v
   {{Siapkan 5 variabel identitas Aturan 12:
     namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
      |
      v
   {{Alokasi 5 List 1D paralel berkapasitas 3 elemen:
     kode, nama, merk, kategori ([""] * 3) dan harga ([0] * 3)}}
      |
      v
   [Isi elemen list secara manual & sekuensial untuk indeks [0], [1], dan [2]]
      |
      v
   [/Cetak Header Program & Identitas Mahasiswa ke terminal via print()/]
      |
      v
   [/Cetak manual data Barang indeks [0], [1], dan [2] tanpa perulangan/]
      |
      v
   [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
      |
      v
   [Fungsi main() selesai -> Interpreter Python kirim exit code 0 ke OS]
      |
      v
   ([SELESAI])

2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
   - Konsep Baru Perdana: Pre-alokasi List `[nilai_awal] * JUMLAH_BARANG`:
     Di C++, `string kode[3];` memesan 3 blok memori stack secara langsung.
     Di Python, `list` adalah struktur data dinamis di heap yang menyimpan
     array berisi pointer (referensi) menuju objek string/int. Menulis
     `[""] * JUMLAH_BARANG` membuat list dengan panjang awal 3 slot sehingga
     kita bisa langsung menulis `kode[0] = "BRG01"` tanpa memicu `IndexError`.
     Jika kita menulis `kode = []` lalu `kode[0] = "BRG01"`, Python akan crash
     karena slot ke-0 belum dialokasikan!
   - Perbedaan List Python vs Array Statis C++ (Aturan 13):
     * C++ (`string nama[3];`): Ukuran tetap saat kompilasi, elemen bertipe
       seragam (homogen) dan bersebelahan langsung di memori.
     * Python (`list`): Ukuran fleksibel, secara teknis bisa menampung tipe
       campuran (heterogen) karena setiap slot menyimpan referensi objek.
       Namun pada pola Parallel Lists ini, kita tetap menjaga satu list berisi
       satu tipe data agar bersih dan mudah dikonversi ke Class di Versi 3a.
   - `print()` dan f-string vs `std::cout`:
     `print()` di Python adalah fungsi bawaan yang otomatis menambahkan `\n`
     di akhir teks (sedangkan `cout <<` di C++ butuh `\n` atau `endl`).
     Pada baris seperti `print(f"   Harga    : Rp {harga[0]}\n")`, kita
     menambah satu `\n` ekstra agar tercipta 1 baris kosong pemisah antar-barang,
     sehingga tampilan identik dengan `\n\n` di baseline C++.
   - Kompromi Penamaan Konstanta (Aturan 12 vs Aturan 4.3):
     `JUMLAH_BARANG` ditulis `UPPER_SNAKE_CASE` sesuai PEP 8 untuk konstanta,
     sedangkan 5 variabel identitas template memakai `camelCase` agar konsisten
     lintas 9 bahasa sesuai kontrak Aturan 12.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - `IndexError: list assignment index out of range`:
     Terjadi jika pemula mendeklarasikan list kosong `kode = []` lalu langsung
     mengisi `kode[0] = "BRG01"`, atau mengakses `kode[3]` padahal panjang list
     hanya `3` (indeks sah hanya `0`, `1`, `2`). Berbeda dengan C++ yang bisa
     mengalami Undefined Behavior diam-diam, Python langsung menghentikan program
     dengan `IndexError` untuk melindungi memori.
   - Ketidaksinkronan Indeks Antar-List:
     Jika `nama[1]` diisi `"Gula Pasir Putih"`, namun salah ketik `harga[2] = 18000`,
     maka harga produk menjadi tertukar. Masalah inilah yang nanti diatasi
     dengan membungkus data ke dalam Class `Barang` di Versi 3a.
   - Jebakan Referensi List Bersarang (`[[]] * 3`):
     Untuk tipe immutable (`""` atau `0`), operator `*` aman dipakai untuk
     pre-alokasi 1D. Namun jangan gunakan `[[]] * 3` untuk list 2D nanti,
     karena ketiga slot akan menunjuk ke objek list yang sama persis!
   - Lupa Huruf `f` pada f-string:
     Menulis `print("1. [{kode[0]}]")` tanpa awalan `f` akan mencetak tulisan
     mentah `{kode[0]}` alih-alih `"BRG01"`.
============================================================================
"""
