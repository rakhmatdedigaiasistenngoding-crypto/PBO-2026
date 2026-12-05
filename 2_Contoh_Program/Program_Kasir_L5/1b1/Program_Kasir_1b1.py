"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : Versi 1b1 (Array 2-Dimensi Homogen: Matriks Teks & Angka)
Bahasa       : Python 3.12 (Pembanding Dinamis terhadap Baseline C++)
Target UI    : CustomTkinter / PyQt / Flet (Desktop Cepat & Otomatisasi)
============================================================================

DESKRIPSI PERUBAHAN DARI VERSI 1b KE VERSI 1b1:
Pada Versi 1b sebelumnya, data barang disimpan menggunakan beberapa List
1-Dimensi yang terpisah (Parallel Lists: nama[], merk[], kategori[], harga[]).
Pada Versi 1b1 ini, wadah-wadah sejenis tersebut digabungkan menjadi DUA buah
List 2-Dimensi (Matriks / Tabel Baris-dan-Kolom) yang dijaga tetap homogen:
  1. barang_string[3][3] -> Matriks teks [Baris Barang][Kolom Atribut Teks]
  2. barang_int[3][1]    -> Matriks angka [Baris Barang][Kolom Atribut Angka]

BATASAN KETAT PEDAGOGI (VERSI 1b1):
- Program ini MASIH prosedural/modular dan BELUM memakai Class/Object (PBO)
  maupun perulangan (looping, termasuk list comprehension). Akses elemen
  dilakukan manual melalui koordinat ganda [baris][kolom] agar mahasiswa
  paham mekanisme matriks secara eksplisit.

STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
- Mengacu pada PEP 8 (Style Guide for Python Code):
  1. snake_case       : Standar resmi Python untuk nama variabel lokal dan
                        nama fungsi/prosedur (contoh: barang_string,
                        barang_int, cetak_header_identitas).
  2. UPPER_SNAKE_CASE : Standar resmi untuk konstanta tingkat modul
                        (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
  3. PascalCase       : Standar CapWords yang disiapkan untuk nama Class
                        saat memasuki versi PBO nanti.
- Catatan Kompromi Penamaan (Aturan 12 vs Aturan 4.3):
  Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
  kelasMahasiswa, versiProgram) tetap memakai gaya camelCase demi mematuhi
  kontrak persis template Aturan 12 sekaligus menjaga keseragaman lintas
  bahasa pemrograman dibandingkan acuan C++.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
- Contoh dosen dibatasi tepat 3 barang dengan 3 kolom teks (Nama, Merk,
  Kategori) dan 1 kolom angka (Harga). Atribut satuan, ukuran, dan stok
  sengaja belum disertakan agar mahasiswa melengkapinya secara mandiri.
============================================================================
"""

import sys  # Aturan 21: Pustaka standar sistem Python (dipakai untuk sys.exit jika terjadi error fatal)

# Konstanta ukuran matriks (UPPER_SNAKE_CASE sesuai PEP 8; di C++ memakai `const int`)
JUMLAH_BARANG: int = 3  # Jumlah baris barang pada contoh baseline dosen
KOLOM_TEKS: int = 3     # Kolom teks: [0]=Nama, [1]=Merk, [2]=Kategori
KOLOM_ANGKA: int = 1    # Kolom angka: [0]=Harga (atribut stok sengaja disisakan)


def cetak_header_identitas(  # Aturan 21: `def` mendefinisikan fungsi/prosedur (padanan `void` di C++)
    versi_program: str,
    nama_pengembang: str,
    kelas_mahasiswa: str,
    npm_mahasiswa: str,
    nama_mahasiswa: str,
) -> None:
    """Prosedur untuk mencetak Header Terminal & Identitas Template (Aturan 12).

    Catatan Transisi PBO (Aturan 13): Di paradigma prosedural, fungsi bebas
    seperti ini disebut "Prosedur/Subprogram"; pada PBO nanti akan menjadi "Method".
    Perbandingan C++: `print(...)` di Python adalah padanan `cout << ... << endl;` di C++.
    """
    print("======================================================================")
    print("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1B1")
    print("Modul Praktikum: Array 2-Dimensi Homogen (Matriks Teks & Matriks Angka)")
    print("======================================================================")
    print("[IDENTITAS MAHASISWA & TEMPLATE PENGEMBANG]")
    print(f"Pengembang : {nama_pengembang}")  # Aturan 21: f-string menyisipkan nilai variabel ke teks (lebih ringkas dari `cout <<`)
    print(f"Versi      : {versi_program}")
    print(f"Kelas      : {kelas_mahasiswa}")
    print(f"NPM        : {npm_mahasiswa}")
    print(f"Nama       : {nama_mahasiswa}")
    print("======================================================================")


def cetak_baris_barang(
    nomor_urut: int,
    barang_string: list[list[str]],  # Aturan 21: Type hint `list[list[str]]` setara matriks `const string[][]` di C++
    barang_int: list[list[int]],     # Type hint `list[list[int]]` setara matriks `const int[][]` di C++
    indeks_baris: int,
) -> None:
    """Prosedur untuk mencetak satu baris data barang via koordinat [baris][kolom].

    Perbandingan C++: Python tidak wajib mencantumkan ukuran kolom di parameter
    karena list Python bersifat dinamis, berbeda dengan C++ yang mewajibkan [KOLOM_TEKS].
    """
    # Akses koordinat ganda: [indeks_baris][0] = Nama, [indeks_baris][1] = Merk
    print(f"\n{nomor_urut}. {barang_string[indeks_baris][0]} ({barang_string[indeks_baris][1]})")
    # [indeks_baris][2] = Kategori
    print(f"   Kategori : {barang_string[indeks_baris][2]}")
    # [indeks_baris][0] pada matriks angka = Harga Barang
    print(f"   Harga    : Rp {barang_int[indeks_baris][0]}")


def cetak_footer_identitas(
    versi_program: str,
    nama_pengembang: str,
    kelas_mahasiswa: str,
    npm_mahasiswa: str,
    nama_mahasiswa: str,
) -> None:
    """Prosedur untuk mencetak Footer Verifikasi & Identitas Template (Aturan 12)."""
    print("\n======================================================================")
    print("[VERIFIKASI TUGAS MAHASISWA]")
    print(f"Program diselesaikan oleh : {nama_mahasiswa}")
    print(f"NPM                       : {npm_mahasiswa}")
    print(f"Kelas                     : {kelas_mahasiswa}")
    print(f"Pengembang Modul          : {nama_pengembang}")
    print(f"Versi Program             : {versi_program}")
    print("======================================================================")


def main() -> None:
    """Fungsi utama (entry point) sebagai padanan `int main()` pada C++."""
    # ========================================================================
    # 1. DEKLARASI IDENTITAS TEMPLATE (ATURAN 12)
    # ========================================================================
    # Di Python, variabel tidak memakai kata kunci `const` seperti di C++;
    # nilai teks langsung diikat ke nama variabel (dynamic typing).
    namaPengembang: str = "Rakhmat Dedi G"
    namaMahasiswa: str = "Budi Santoso"
    npmMahasiswa: str = "22081010099"
    kelasMahasiswa: str = "IF-26-PBO"
    versiProgram: str = "Versi 1b1"

    # ========================================================================
    # 2. DEKLARASI MATRIKS 2-DIMENSI HOMOGEN (ATURAN 13: TRANSISI KE PBO)
    # ========================================================================
    # Analogi Gen-Z: Bayangkan rak Excel/Spreadsheet. Walau Python sebenarnya
    # membolehkan isi list campur aduk (dynamically typed), di Versi 1b1 kita
    # SENGAJA memisahkan "kotak bekal teks" dan "kotak bekal angka" agar setara
    # dengan arsitektur C++ yang statically-typed. Kelak di Versi 3a (PBO),
    # dua kotak terpisah ini disatukan ke satu cetak biru Object agar utuh.
    # Catatan: Diinisialisasi manual 3 baris tanpa perulangan/comprehension.
    barang_string: list[list[str]] = [  # Aturan 21: Nested list 2D untuk menampung matriks teks 3x3
        ["", "", ""],
        ["", "", ""],
        ["", "", ""],
    ]
    barang_int: list[list[int]] = [     # Aturan 21: Nested list 2D untuk menampung matriks angka 3x1
        [0],
        [0],
        [0],
    ]

    # ========================================================================
    # 3. INISIALISASI MANUAL ELEMEN MATRIKS (KOORDINAT [BARIS][KOLOM])
    # ========================================================================
    # --- Baris 0: Beras Ramos ---
    barang_string[0][0] = "Beras Ramos"
    barang_string[0][1] = "Maknyuss"
    barang_string[0][2] = "Sembako"
    barang_int[0][0] = 75000

    # --- Baris 1: Gula Pasir Putih ---
    barang_string[1][0] = "Gula Pasir Putih"
    barang_string[1][1] = "Gulaku"
    barang_string[1][2] = "Sembako"
    barang_int[1][0] = 18000

    # --- Baris 2: Mie Goreng Spesial ---
    barang_string[2][0] = "Mie Goreng Spesial"
    barang_string[2][1] = "Indomie"
    barang_string[2][2] = "Makanan"
    barang_int[2][0] = 3000

    # ========================================================================
    # 4. EKSEKUSI OUTPUT SECARA MODULAR & SEKUENSIAL (TANPA PERULANGAN)
    # ========================================================================
    cetak_header_identitas(
        versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa
    )

    print("\n=== DATA BARANG WARUNG MAKMUR JAYA (MATRIKS 2D) ===")

    # Pemanggilan manual satu per satu untuk indeks baris 0, 1, dan 2 (tanpa loop)
    cetak_baris_barang(1, barang_string, barang_int, 0)
    cetak_baris_barang(2, barang_string, barang_int, 1)
    cetak_baris_barang(3, barang_string, barang_int, 2)

    cetak_footer_identitas(
        versiProgram, namaPengembang, kelasMahasiswa, npmMahasiswa, namaMahasiswa
    )


if __name__ == "__main__":  # Aturan 21: Penjaga entry point agar main() hanya jalan saat file dieksekusi langsung
    try:
        main()
    except Exception as exc:  # Menangkap error tak terduga agar keluar dengan status gagal fatal (exit code 1)
        print(f"[FATAL ERROR] {exc}", file=sys.stderr)
        sys.exit(1)

"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
   [Mulai]
     └──> Guard `if __name__ == "__main__":` memanggil main()
           ├──> Inisialisasi 5 variabel identitas template (Aturan 12)
           ├──> Alokasi 2 matriks 2D homogen: barang_string (3x3) & barang_int (3x1)
           ├──> Pengisian nilai manual baris [0], [1], dan [2] via koordinat [baris][kolom]
           ├──> Panggil cetak_header_identitas() -> cetak judul & biodata awal
           ├──> Panggil cetak_baris_barang() manual untuk indeks 0, 1, dan 2 (tanpa loop)
           ├──> Panggil cetak_footer_identitas() -> cetak blok verifikasi penutup
           └──> Keluar bersih (exit code 0) / sys.exit(1) jika fatal ───> [Selesai]

2. CATATAN TEKNIS, ARSITEKTUR MEMORI PYTHON & KOMPARASI C++:
   - Perbedaan List 2D Python vs Array 2D C++:
     * Di C++, `string barangString[3][3]` mengalokasikan blok memori kontinu
       (Row-Major Order) dan ukurannya mati saat kompilasi (fixed-size).
     * Di Python, `list[list[str]]` sebenarnya adalah "List berisi referensi
       (pointer) ke List baris lain" di heap memori (PyObject). Meski tetap
       diakses via sintaks `[baris][kolom]`, ukurannya fleksibel secara dinamis.
   - Mengapa tetap memisahkan `barang_string` dan `barang_int` di Python?
     * Secara teknis Python yang bertipe dinamis (dynamically typed) bisa saja
       mencampur teks dan angka dalam satu list. Namun, demi konsistensi desain
       lintas bahasa (Aturan 16) dan menjaga disiplin tipe data sebelum masuk ke
       konsep Object/Class di PBO (Versi 3a), kita memisahkannya agar mahasiswa
       melihat langsung masalah fragmentasi data antar-matriks.
   - Perbandingan Sintaks Kunci (Python vs C++):
     * `print(f"...")` menggantikan `cout << ... << endl;`. Python otomatis
       menambahkan baris baru `\n` di setiap akhir `print()`.
     * `def nama_fungsi(...) -> None:` menggantikan `void namaFungsi(...)`.
     * Python tidak memakai tanda titik koma (`;`) maupun kurung kurawal (`{}`),
       melainkan mengandalkan indentasi 4 spasi sebagai batas blok kode.
     * Prosedur bebas hari ini akan berevolusi menjadi Method di dalam Class
       saat berlanjut ke Versi 3a dan antarmuka CustomTkinter/PyQt/Flet.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Jebakan `[["", "", ""]] * 3` (Shallow Copy Reference Bug):
     Pemula sering menginisialisasi matriks 2D dengan operator `*` seperti
     `[["", "", ""]] * 3`. Di Python, cara itu TIDAK membuat 3 baris independen,
     melainkan 3 salinan referensi ke SATU list baris yang sama! Akibatnya
     mengubah `barang_string[0][0]` akan ikut menimpa baris `[1][0]` dan `[2][0]`.
     Penulisan eksplisit 3 baris terpisah seperti pada kode ini aman dari bug itu.
   - Tertukar Koordinat `[kolom][baris]`:
     Mengakses `barang_string[2][0]` padahal maksudnya `barang_string[0][2]`
     akan membaca baris yang keliru atau memicu `IndexError: list index out of range`.
   - IndentationError & Pencampuran Tab/Spasi:
     Karena Python memakai indentasi sebagai blok (pengganti `{}` di C++),
     mencampur Tab dan Spasi atau salah menjorokkan 1 baris akan memicu error.
   - Type Hint Bukan Penolak Runtime:
     Anotasi `: str` atau `: list[list[int]]` hanya membantu pembaca & IDE/linter;
     Python tetap mengizinkan runtime berjalan jika salah isi, sehingga disiplin
     pemrogram tetap wajib dijaga saat menambahkan kolom stok/satuan nanti.
============================================================================
"""
