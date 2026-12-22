"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 1c11 (Percabangan Kaku / Strict Case-Sensitive Kode SKU)
Bahasa       : Python 3.12 (Prosedural Modular Tanpa Class OOP)
Target UI    : CustomTkinter / PyQt / Flet (Desktop & Otomatisasi Cepat)
============================================================================

DESKRIPSI VERSI 1c11:
Program ini merupakan kelanjutan dari Versi 1b1 (Array/List 2-Dimensi Homogen).
Pada Versi 1b1, kita sudah menyusun data inventaris ke dalam dua matriks
terpisah: matriks teks (barang_string) dan matriks angka (barang_int).
Pada Versi 1c11 ini, kasir mulai bisa mencari produk berdasarkan Kode SKU
(Stock Keeping Unit) 4 karakter menggunakan percabangan:
  if - elif - else

MENGAPA PERCABANGAN DI VERSI INI BERSIFAT "KAKU" (STRICT CASE-SENSITIVE)?
Komputer membandingkan teks huruf demi huruf berdasarkan nilai kode ASCII/Unicode:
  - Huruf kapital 'B' bernilai ASCII 66
  - Huruf kecil   'b' bernilai ASCII 98
Karena 66 != 98, masukan "b002" akan DITOLAK meskipun terbaca sama oleh
manusia. Konsep strict equality ini sengaja didemonstrasikan sebelum
mahasiswa mempelajari normalisasi huruf otomatis di Versi 1c12.

BATASAN PEDAGOGI VERSI 1c11:
1. BELUM menggunakan perulangan (for / while).
2. BELUM menggunakan fungsi pengubah huruf besar/kecil (seperti .upper() / .lower()).
3. BELUM menggunakan Class / Object (PBO murni baru dimulai di Versi 3a).

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Contoh dosen ini sengaja hanya menyediakan 3 data barang master (B001, B002,
B003) dengan 4 kolom teks (Kode, Nama, Merk, Kategori) dan 1 kolom angka
(Harga). Atribut satuan (serta atribut pengembangan seperti ukuran & stok)
sengaja dihilangkan agar mahasiswa melengkapinya sesuai instruksi soal.

STANDAR PENAMAAN INTERNASIONAL PYTHON (NAMING CONVENTIONS - ATURAN 4.3 / PEP 8):
- snake_case       : standar resmi PEP 8 untuk nama fungsi dan variabel lokal
                     (contoh: kode_uji_gagal, tampilkan_header, barang_string).
- UPPER_SNAKE_CASE : digunakan untuk konstanta konfigurasi di tingkat modul
                     (contoh: JUMLAH_BARANG, KOLOM_TEKS, KOLOM_ANGKA).
- PascalCase       : disiapkan khusus untuk nama Class saat masuk PBO (Versi 3a).

CATATAN KOMPROMI PENAMAAN TEMPLATE (ATURAN 12 vs ATURAN 4.3):
Sesuai PEP 8 (Aturan 4.3), variabel/konstanta Python idealnya memakai snake_case
atau UPPER_SNAKE_CASE. Namun, demi konsistensi template watermark identitas
lintas 9 bahasa (Aturan 12), lima variabel identitas (namaPengembang,
namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram) sengaja memakai gaya
camelCase agar seragam dengan panduan tugas mahasiswa di semua bahasa.

KOMPARASI BASELINE C++ (ATURAN 13):
- Berbeda dengan C++ yang bertipe statis (harus menulis `const std::string` atau
  `int`), Python bertipe dinamis (dynamically typed) sehingga tipe data otomatis
  dikenali saat runtime dari nilai yang diberikan.
- Fungsi `print()` di Python adalah padanan langsung dari `std::cout << ... << std::endl;`
  di C++, dan secara default otomatis menambahkan baris baru (`\n`) di akhir.
- Python tidak memakai kurung kurawal `{ }` atau titik koma `;` seperti C++,
  melainkan mengandalkan indentasi (4 spasi) untuk menentukan blok `if/elif/else`
  dan tubuh fungsi `def`.
- Keyword `elif` di Python adalah singkatan resmi dari `else if` di C++.
============================================================================
"""

import sys  # Pustaka sistem Python untuk menangani stderr dan sys.exit(1) jika terjadi galat fatal

# ============================================================================
# KONSTANTA KONFIGURASI MATRIKS & TEMPLATE IDENTITAS (ATURAN 12)
# ============================================================================
JUMLAH_BARANG = 3  # Contoh dosen dibatasi 3 produk awal (Missing Code)
KOLOM_TEKS = 4     # Kolom: 0=Kode, 1=Nama, 2=Merk, 3=Kategori (tanpa satuan)
KOLOM_ANGKA = 1    # Kolom: 0=Harga

# Variabel template identitas resmi (Aturan 12) - tampil di Header & Footer
namaPengembang = "Rakhmat Dedi G"
namaMahasiswa = "Budi Santoso"
npmMahasiswa = "22081010099"
kelasMahasiswa = "IF-26-PBO"
versiProgram = "Versi 1c11"

# ============================================================================
# SUBPROGRAM PROSEDURAL (TANPA CLASS OOP)
# ============================================================================


def tampilkan_header() -> None:
    """
    Menampilkan Header program beserta identitas mahasiswa (Aturan 12).
    Di paradigma prosedural, fungsi independen seperti ini disebut prosedur/fungsi,
    berbeda dengan Method yang menempel di dalam Class pada PBO nanti.
    """
    # `print(f"...")` memakai f-string (Python 3.6+) sebagai padanan modern `std::cout <<` di C++
    print("======================================================================")
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR ({versiProgram})")
    print("Modul Praktikum : Percabangan Kaku Berbasis Kode SKU (Case-Sensitive)")
    print(f"Pengembang      : {namaPengembang}")
    print("======================================================================")
    print("[IDENTITAS MAHASISWA]")
    print(f"Kelas : {kelasMahasiswa}")
    print(f"NPM   : {npmMahasiswa}")
    print(f"Nama  : {namaMahasiswa}")
    print("======================================================================")


def tampilkan_katalog(barang_string: list[list[str]], barang_int: list[list[int]]) -> None:
    """
    Menampilkan katalog 3 produk awal secara manual tanpa perulangan (loop).
    Di Python, matriks 2D direpresentasikan sebagai list bersarang (list of lists)
    yang ukurannya fleksibel, berbeda dengan array 2D C++ yang ukurannya statis.
    """
    print("\n=== [Python] DATA BARANG WARUNG MAKMUR JAYA ===")

    # Akses manual baris 0, 1, dan 2 (belum memakai for-loop sesuai batasan 1c11)
    print(f"1. [{barang_string[0][0]}] {barang_string[0][1]} ({barang_string[0][2]}) - Rp {barang_int[0][0]}")
    print(f"2. [{barang_string[1][0]}] {barang_string[1][1]} ({barang_string[1][2]}) - Rp {barang_int[1][0]}")
    print(f"3. [{barang_string[2][0]}] {barang_string[2][1]} ({barang_string[2][2]}) - Rp {barang_int[2][0]}")

    print("======================================================================")


def cari_barang_dengan_kode_kaku(
    kode_input: str,
    barang_string: list[list[str]],
    barang_int: list[list[int]],
) -> None:
    """
    Mencari barang berdasarkan kode_input memakai percabangan kaku if - elif - else.
    Pencocokan dilakukan apa adanya (strict case-sensitive) tanpa normalisasi huruf.
    """
    print(f"KODE INPUT : {kode_input}")

    # Operator `==` pada str di Python membandingkan isi teks secara strict (sama seperti std::string == di C++)
    if kode_input == barang_string[0][0]:
        print("STATUS: Barang Ditemukan!")
        print("RINCIAN PRODUK:")
        print(f"- Kode     : {barang_string[0][0]}")
        print(f"- Nama     : {barang_string[0][1]} ({barang_string[0][2]})")
        print(f"- Kategori : {barang_string[0][3]}")
        print(f"- Harga    : Rp {barang_int[0][0]}")
    elif kode_input == barang_string[1][0]:
        print("STATUS: Barang Ditemukan!")
        print("RINCIAN PRODUK:")
        print(f"- Kode     : {barang_string[1][0]}")
        print(f"- Nama     : {barang_string[1][1]} ({barang_string[1][2]})")
        print(f"- Kategori : {barang_string[1][3]}")
        print(f"- Harga    : Rp {barang_int[1][0]}")
    elif kode_input == barang_string[2][0]:
        print("STATUS: Barang Ditemukan!")
        print("RINCIAN PRODUK:")
        print(f"- Kode     : {barang_string[2][0]}")
        print(f"- Nama     : {barang_string[2][1]} ({barang_string[2][2]})")
        print(f"- Kategori : {barang_string[2][3]}")
        print(f"- Harga    : Rp {barang_int[2][0]}")
    else:
        # Jaring pengaman saat kode tidak cocok sama sekali atau beda huruf besar/kecil
        print("STATUS: [GAGAL] Barang TIDAK Ditemukan!")
        print(
            f"ALASAN: Kode '{kode_input}' tidak cocok karena komputer membedakan "
            "huruf besar & kecil (Case-Sensitive)!"
        )


def tampilkan_footer() -> None:
    """
    Menampilkan Footer penutup beserta verifikasi identitas (Aturan 12).
    """
    print("\n======================================================================")
    print("[VERIFIKASI TUGAS MAHASISWA]")
    print(f"Versi Program             : {versiProgram}")
    print(f"Pengembang Template       : {namaPengembang}")
    print(f"Program diselesaikan oleh : {namaMahasiswa}")
    print(f"NPM                       : {npmMahasiswa}")
    print(f"Kelas                     : {kelasMahasiswa}")
    print("======================================================================")


# ============================================================================
# ENTRY POINT UTAMA PROGRAM (MAIN)
# ============================================================================
def main() -> None:
    """Titik masuk utama program prosedural (padanan `int main()` di C++)."""
    # 1. Deklarasi & inisialisasi Matriks Teks [Kode, Nama, Merk, Kategori]
    # Catatan Missing Code: atribut satuan sengaja belum dimasukkan di contoh dosen.
    barang_string: list[list[str]] = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ]

    # 2. Deklarasi & inisialisasi Matriks Angka [Harga]
    barang_int: list[list[int]] = [
        [75000],  # Harga B001
        [18000],  # Harga B002
        [28000],  # Harga B003
    ]

    # 3. Cetak Header & Identitas Mahasiswa
    tampilkan_header()

    # 4. Tampilkan Katalog 3 Barang Master
    tampilkan_katalog(barang_string, barang_int)

    # 5. Simulasi 1 (Non-Interaktif): Input huruf kecil "b002" -> wajib GAGAL
    print("\n[SIMULASI 1: Kasir Menginput Huruf Kecil]")
    kode_uji_gagal = "b002"
    cari_barang_dengan_kode_kaku(kode_uji_gagal, barang_string, barang_int)

    # 6. Simulasi 2 (Non-Interaktif): Input huruf kapital "B002" -> wajib BERHASIL
    print("\n[SIMULASI 2: Kasir Menginput Huruf Kapital Sesuai Data]")
    kode_uji_berhasil = "B002"
    cari_barang_dengan_kode_kaku(kode_uji_berhasil, barang_string, barang_int)

    # 7. Cetak Footer & Identitas Penutup
    tampilkan_footer()


# Penjaga eksekusi (Entry Guard): memastikan main() hanya jalan jika file dieksekusi langsung
if __name__ == "__main__":
    try:
        main()
    except Exception as err:
        print(f"[ERROR FATAL] Kegagalan runtime tak terduga: {err}", file=sys.stderr)
        sys.exit(1)

"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM (FLOWCHART TEKS):
   [Mulai]
     └──> if __name__ == "__main__" ──> main()
           ├──> Inisialisasi list 2D barang_string[3][4] & barang_int[3][1]
           ├──> tampilkan_header() ──> Cetak judul & biodata (Aturan 12)
           ├──> tampilkan_katalog() ─> Cetak 3 produk master secara manual
           ├──> Simulasi 1: kode_uji_gagal = "b002"
           │      └──> cari_barang_dengan_kode_kaku()
           │            ├── "b002" == "B001" ? (False)
           │            ├── "b002" == "B002" ? (False, karena 'b' != 'B')
           │            ├── "b002" == "B003" ? (False)
           │            └── Masuk blok else ──> Cetak [GAGAL] Case-Sensitive
           ├──> Simulasi 2: kode_uji_berhasil = "B002"
           │      └──> cari_barang_dengan_kode_kaku()
           │            ├── "B002" == "B001" ? (False)
           │            └── "B002" == "B002" ? (True!) ──> Cetak Rincian B002
           ├──> tampilkan_footer() ──> Cetak verifikasi identitas penutup
           └──> Exit code 0 ──> [Selesai]

2. CATATAN TEKNIS PUSTAKA & PEMBEDA LINTAS BAHASA (ATURAN 13 & 21):
   - `import sys` & `sys.exit(1)`:
     Modul `sys` menyediakan akses langsung ke parameter dan aliran I/O milik
     interpreter Python (CPython). Bila terjadi galat fatal di runtime,
     `sys.exit(1)` mengembalikan exit status 1 ke OS, setara `return 1;` di C++.
   - `print()` & f-string (`f"..."`):
     Padanan `std::cout` di C++. Di Python, f-string mengevaluasi ekspresi di dalam
     `{...}` secara langsung saat runtime dan jauh lebih cepat serta rapi dibanding
     menggabungkan string dengan tanda `+` dan `str()`.
   - Type Hints (`-> None`, `list[list[str]]`):
     Sejak Python 3.9+, kita bisa menulis anotasi tipe bawaan seperti `list[list[str]]`
     untuk membantu readability dan pengecekan statis IDE, meski saat runtime Python
     tetap bersifat dynamically typed (tidak seketat compiler C++).
   - `if __name__ == "__main__":`:
     C++ selalu memulai eksekusi dari `int main()`. Di Python, file dibaca dari atas
     ke bawah; penjaga `__name__ == "__main__"` memastikan `main()` berjalan saat
     skrip dijalankan langsung, bukan saat di-import oleh modul lain.
   - Pemetaan Perbandingan String Lintas Bahasa:
     * C++       : `kodeInput == barangString[0][0]` (statically typed)
     * Python    : `kode_input == barang_string[0][0]` (dynamically typed, strict nilai & tipe)
     * PHP/JS/TS : `$kodeInput === $barangString[0][0]` (strict equality tanpa type juggling)

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menulis `else if` seperti di C++/PHP/Java:
     Di Python, sintaks yang valid adalah `elif`. Menulis `else if` akan memicu
     `SyntaxError` langsung sebelum program dijalankan.
   - Indentasi tidak konsisten (campur Tab dan Spasi):
     Python menggunakan indentasi sebagai pengganti `{ }` di C++. Campuran Tab
     dan spasi memicu `TabError` atau `IndentationError`. Selalu gunakan 4 spasi.
   - Salah memakai `=` di dalam kondisi `if`:
     Menulis `if kode_input = "B001":` di Python langsung ditolak dengan `SyntaxError`
     (berbeda dengan C++ yang bisa diam-diam menganggapnya assignment jika tidak
     mengaktifkan warning compiler).
   - Memakai operator `is` untuk membandingkan string:
     `==` membandingkan isi nilai teks, sedangkan `is` membandingkan identitas alamat
     objek di memori RAM. Untuk perbandingan string SKU, selalu gunakan `==`!
============================================================================
"""
