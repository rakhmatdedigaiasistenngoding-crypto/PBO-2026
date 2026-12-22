"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi Python
Bahasa       : Python 3.12 (Dynamic Typing & Interpreted)
Target UI    : CustomTkinter / PyQt / Flet (Desktop Modern & Otomatisasi)
============================================================================

DESKRIPSI VERSI 1c30:
Pada versi ini, sistem kasir Warung Makmur Jaya naik level untuk melayani
TRANSAKSI JAMAK (Multi-Item Shopping Cart) memakai ALOKASI SLOT STATIS
(Slot Belanja 1 dan Slot Belanja 2) tanpa perulangan (for/while).

MENGAPA MENGGUNAKAN SLOT STATIS TANPA LOOP?
Materi Perulangan (Looping: for/while) baru akan dipelajari di Seri 1d.
Tanpa looping, cara menampung lebih dari 1 barang dalam satu struk adalah
menyiapkan beberapa wadah variabel terpisah (Slot 1 & Slot 2), lalu
memproses pencocokan kode dan perkalian subtotalnya secara berurutan.
Pendekatan ini sengaja dibuat agar kamu merasakan langsung betapa repotnya
menyalin logika yang sama berkali-kali—supaya nanti di Seri 1d kamu makin
paham mengapa looping itu penyelamat hidup programmer!

FORMULA BISNIS VERSI 1c30:
1. Subtotal Slot = Jumlah Beli (qty) * Harga Satuan (harga)
2. Total Tagihan = subtotal_1 + subtotal_2

STRUKTUR DATA, PARADIGMA, & KOMPARASI C++ (ATURAN 13):
- Tetap memakai struktur matriks 2D dari Versi 1b1 menggunakan nested list:
  * barang_string : List 2D berisi teks [Kode, Nama, Merk, Kategori]
  * barang_int    : List 2D berisi angka [Harga]
- Komparasi I/O & Tipe Data dengan C++:
  * Fungsi `print()` di Python adalah padanan langsung dari `cout <<` di C++.
    Bedanya, `print()` otomatis pindah baris di akhir (seperti `endl`), dan
    f-string `f"..."` memudahkan penggabungan teks serta angka tanpa `<<`.
  * Python bersifat *dynamically typed* (tidak perlu menulis `string` atau
    `int` sebelum nama variabel seperti di C++ yang *statically typed*).
- Komparasi Struktur Bahasa (Prosedural Tanpa OOP):
  * Sama seperti `int main()` di C++, Python dapat menuliskan `def main():`
    secara prosedural di level modul tanpa membungkusnya ke dalam `class`.
  * Di C++, pencocokan string memakai `if - else if - else` karena `switch`
    tidak mendukung `std::string`; di Python kita memakai `if - elif - else`.
- Transisi Terminologi PBO (Aturan 13):
  * Variabel lokal (`nama_1`, `harga_1`) di sini berdiri bebas secara
    prosedural. Nanti di Seri 3a, variabel ini akan dibungkus menjadi
    *Atribut / Field* milik sebuah objek, sedangkan fungsi `main()` menjadi
    *Method* saat menempel di dalam class.

STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - PEP 8 Python):
1. Nama File      : PascalCase dengan pemisah underscore agar seragam lintas
                    bahasa di proyek praktikum (Program_Kasir_1c30.py).
2. Variabel Lokal : `snake_case` (huruf kecil dipisah garis bawah, contoh:
                    `barang_string`, `pilihan_kode_1`, `total_tagihan`) sesuai
                    rekomendasi resmi PEP 8 Python Software Foundation.
3. Konstanta      : Secara aturan PEP 8, konstanta memakai `UPPER_SNAKE_CASE`
                    (misal: `MAX_SLOT`). Namun khusus 5 variabel identitas
                    template Aturan 12 (`namaPengembang`, `namaMahasiswa`,
                    `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`),
                    penamaan sengaja memakai `camelCase` agar konsisten di
                    seluruh template tugas lintas bahasa.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
[Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
============================================================================
"""


def main():
    # ========================================================================
    # 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    # ========================================================================
    # Catatan: Python tidak punya kata kunci `const` seperti `const string`
    # di C++, jadi kesepakatan developer menjaga agar nilainya tidak diubah.
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa = "Budi Santoso"
    npmMahasiswa = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram = "Versi 1c30"

    # ========================================================================
    # 2. HEADER TERMINAL (AWAL EKSEKUSI)
    # ========================================================================
    # `print(...)` di Python menggantikan `cout << ... << endl;` di C++.
    print("======================================================================")
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR {versiProgram}")
    print("Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal")
    print("======================================================================")
    print("[IDENTITAS PENGEMBANG & MAHASISWA]")
    print(f"Pengembang : {namaPengembang}")
    print(f"Kelas      : {kelasMahasiswa}")
    print(f"NPM        : {npmMahasiswa}")
    print(f"Nama       : {namaMahasiswa}")
    print("======================================================================")

    # ========================================================================
    # 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
    # ========================================================================
    # Matriks Teks (list of lists): 3 baris produk x 4 kolom [Kode, Nama, Merk, Kategori]
    # Padanan array 2D C++ `string barangString[3][4]` tanpa perlu menentukan ukuran statis.
    barang_string = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ]

    # Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
    # Padanan array 2D C++ `int barangInt[3][1]`.
    barang_int = [
        [75000],
        [18000],
        [28000],
    ]

    # ========================================================================
    # 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
    # ========================================================================
    # Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
    print("\nDAFTAR PRODUK PILIHAN DI ETALASE:")
    print(
        f"1. [{barang_string[0][0]}] {barang_string[0][1]} "
        f"({barang_string[0][2]}) - Rp {barang_int[0][0]}"
    )
    print(
        f"2. [{barang_string[1][0]}] {barang_string[1][1]} "
        f"({barang_string[1][2]}) - Rp {barang_int[1][0]}"
    )
    print(
        f"3. [{barang_string[2][0]}] {barang_string[2][1]} "
        f"({barang_string[2][2]}) - Rp {barang_int[2][0]}"
    )
    print("======================================================================")

    # ========================================================================
    # 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
    # ========================================================================
    print("\n[MEMULAI PENGISIAN KERANJANG BELANJA]")

    # ------------------------------------------------------------------------
    # --- SLOT BELANJA 1 ---
    # ------------------------------------------------------------------------
    pilihan_kode_1 = "B001"  # Simulasi kasir memilih Kode B001 (Beras Maknyuss)
    qty_1 = 2                # Simulasi jumlah beli = 2

    # Variabel penampung data Slot 1 (diinisialisasi awal agar aman seperti di C++)
    nama_1 = "Barang Tidak Ditemukan"
    merk_1 = "-"
    harga_1 = 0
    subtotal_1 = 0

    # Pencocokan kode barang Slot 1 memakai rantai percabangan `if - elif - else`
    # (Padanan `if - else if - else` pada C++; di Python `else if` disingkat `elif`)
    if pilihan_kode_1 == barang_string[0][0]:
        nama_1 = barang_string[0][1]
        merk_1 = barang_string[0][2]
        harga_1 = barang_int[0][0]
    elif pilihan_kode_1 == barang_string[1][0]:
        nama_1 = barang_string[1][1]
        merk_1 = barang_string[1][2]
        harga_1 = barang_int[1][0]
    elif pilihan_kode_1 == barang_string[2][0]:
        nama_1 = barang_string[2][1]
        merk_1 = barang_string[2][2]
        harga_1 = barang_int[2][0]
    else:
        # Jalur pengaman defensif jika kode produk tidak terdaftar di katalog
        nama_1 = "Barang Tidak Ditemukan"
        merk_1 = "-"
        harga_1 = 0

    # Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
    if qty_1 > 0:
        subtotal_1 = qty_1 * harga_1

    print("--- Slot Belanja 1 Ditambahkan ---")
    print(f"Item      : [{pilihan_kode_1}] {nama_1} ({merk_1})")
    print(f"Harga     : Rp {harga_1}")
    print(f"Kuantitas : {qty_1}")
    print(f"Subtotal  : Rp {subtotal_1}")

    # ------------------------------------------------------------------------
    # --- SLOT BELANJA 2 ---
    # ------------------------------------------------------------------------
    pilihan_kode_2 = "B002"  # Simulasi kasir memilih Kode B002 (Gula Pasir)
    qty_2 = 3                # Simulasi jumlah beli = 3

    # Variabel penampung data Slot 2
    nama_2 = "Barang Tidak Ditemukan"
    merk_2 = "-"
    harga_2 = 0
    subtotal_2 = 0

    # Pencocokan kode barang Slot 2 (salinan logika yang sama untuk slot berbeda)
    if pilihan_kode_2 == barang_string[0][0]:
        nama_2 = barang_string[0][1]
        merk_2 = barang_string[0][2]
        harga_2 = barang_int[0][0]
    elif pilihan_kode_2 == barang_string[1][0]:
        nama_2 = barang_string[1][1]
        merk_2 = barang_string[1][2]
        harga_2 = barang_int[1][0]
    elif pilihan_kode_2 == barang_string[2][0]:
        nama_2 = barang_string[2][1]
        merk_2 = barang_string[2][2]
        harga_2 = barang_int[2][0]
    else:
        nama_2 = "Barang Tidak Ditemukan"
        merk_2 = "-"
        harga_2 = 0

    # Hitung subtotal Slot 2
    if qty_2 > 0:
        subtotal_2 = qty_2 * harga_2

    print("\n--- Slot Belanja 2 Ditambahkan ---")
    print(f"Item      : [{pilihan_kode_2}] {nama_2} ({merk_2})")
    print(f"Harga     : Rp {harga_2}")
    print(f"Kuantitas : {qty_2}")
    print(f"Subtotal  : Rp {subtotal_2}")

    # ========================================================================
    # 6. AKUMULASI GRAND TOTAL BELANJA
    # ========================================================================
    total_tagihan = subtotal_1 + subtotal_2

    # ========================================================================
    # 7. CETAK STRUK BELANJA KASIR TERPADU
    # ========================================================================
    print("\n======================================================================")
    print("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ")
    print("======================================================================")
    print(f"Kasir : {namaPengembang}")
    print("----------------------------------------------------------------------")
    print(f"1. {nama_1} ({merk_1})")
    print(f"   {qty_1} x Rp {harga_1} = Rp {subtotal_1}")
    print(f"2. {nama_2} ({merk_2})")
    print(f"   {qty_2} x Rp {harga_2} = Rp {subtotal_2}")
    print("----------------------------------------------------------------------")
    print(f"TOTAL TAGIHAN KESELURUHAN : Rp {total_tagihan}")
    print("======================================================================")
    print("Terima kasih telah berbelanja di Warung Makmur Jaya!")

    # ========================================================================
    # 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    # ========================================================================
    print("======================================================================")
    print("[VERIFIKASI TUGAS & IDENTITAS]")
    print(f"Versi Program             : {versiProgram}")
    print(f"Pengembang Template       : {namaPengembang}")
    print(f"Program diselesaikan oleh : {namaMahasiswa}")
    print(f"NPM                       : {npmMahasiswa}")
    print(f"Kelas                     : {kelasMahasiswa}")
    print("======================================================================")


# Penjaga eksekusi modul (entry point guard): memastikan `main()` hanya jalan
# saat file ini dieksekusi langsung, bukan saat di-import modul lain.
# Padanan dari `int main() { ... return 0; }` pada C++.
if __name__ == "__main__":
    main()

"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
   [Mulai main()]
     ├──> Inisialisasi identitas Aturan 12 & cetak Header Terminal via print()
     ├──> Inisialisasi matriks list 2D barang_string (3x4) & barang_int (3x1)
     ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
     ├──> [Slot 1] Cocokkan kode "B001" via if-elif-else -> subtotal_1 = 150000
     ├──> [Slot 2] Cocokkan kode "B002" via if-elif-else -> subtotal_2 = 54000
     ├──> [Total] Akumulasi Grand Total: total_tagihan = 150000 + 54000 = 204000
     ├──> Cetak Struk Transaksi Belanja Warung Makmur Jaya
     ├──> Cetak Footer Verifikasi Tugas & Identitas (Aturan 12)
     └──> Keluar dari main() dengan exit code 0 -> [Selesai]

2. BEDAH MENDALAM FITUR & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
   - `f-string` (Formatted String Literals - Python 3.6+):
     Penulisan `f"Rp {harga_1}"` dievaluasi langsung oleh runtime Python (CPython)
     sehingga jauh lebih cepat dan lebih mudah dibaca dibanding cara lama
     seperti `"Rp " + str(harga_1)` atau operator `%`. Di C++, hal ini mirip
     merangkai aliran `cout << "Rp " << harga1;`.
   - `if - elif - else` vs `match - case` (Python 3.10+):
     Python memang punya `match-case` sejak versi 3.10, namun pada Seri 1c30
     kita sengaja memakai `if - elif - else` agar logika pencocokan kode teks
     tetap sejajar dengan C++ yang tidak bisa memakai `switch` pada `std::string`.
   - Entry Point `if __name__ == "__main__": main()`:
     Di C++, kompilator otomatis mencari fungsi `main()`. Di Python, interpreter
     mengeksekusi kode dari baris paling atas ke bawah. Pola `if __name__ == "__main__":`
     membuat struktur kode tetap rapi seperti fungsi `main()` C++ sekaligus
     aman jika suatu saat file di-import sebagai pustaka.

3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
   - Output Terminal : `print(...)` di Python == `cout << ... << endl;` di C++.
   - Tipe Data       : Python *dynamic typing* (`harga_1 = 0`), C++ *static typing*
                       (`int harga1 = 0;`).
   - Blok Kode       : Python memakai indentasi (4 spasi) dan titik dua `:`,
                       sedangkan C++ memakai kurung kurawal `{ ... }`.
   - Perbandingan    : Operator `==` di Python dan C++ (`std::string`) sama-sama
                       membandingkan isi teks secara langsung.

4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - **Salah Indentasi (`IndentationError`)**:
     Mencampur Tab dan Spasi atau salah menjorokkan blok di bawah `if`/`elif`
     akan langsung menggagalkan eksekusi Python sebelum program jalan.
   - **Lupa Menulis `elif` Menjadi `else if`**:
     Python tidak mengenal `else if` (akan memicu `SyntaxError`); wajib
     disingkat menjadi `elif`.
   - **Salah Mengubah Isi Nilai Saat Menyalin Slot (Cross-Slot Bug)**:
     Jika menyalin blok Slot 1 ke Slot 2 lalu lupa mengganti `harga_1` menjadi
     `harga_2`, Python tidak akan komplain karena `harga_1` masih dikenal, namun
     total belanja bakal salah hitung secara diam-diam!
============================================================================
"""
