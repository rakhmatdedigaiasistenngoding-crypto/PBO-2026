"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 1c20 (Menu Pilihan Cepat via ID Angka: match-case) - Edisi Python
Bahasa       : Python 3.12 (Prosedural Modular tanpa OOP & tanpa Loop)
Target UI    : CustomTkinter / PyQt / Flet (Desktop Cepat & Otomatisasi)
============================================================================

DESKRIPSI VERSI 1c20:
Pada versi ini, kita belajar struktur PERCABANGAN MULTI-ARAH yang super ngebut
dan bersih: `match - case` (padanan resmi `switch - case` C++ mulai Python 3.10+)
berbasis Nomor Urut Menu (Integer: 1, 2, 3...).

💡 KOMPARASI SINTAKS DENGAN C++ (ATURAN 13 - BASELINE LEARNING):
1. Output Terminal : `print(...)` di Python adalah padanan dari `cout << ... << endl;`
   di C++. Kita juga memakai f-string `f"..."` agar sisipan variabel jauh lebih ringkas
   dibanding menyambung operator `<<` berulang kali di C++.
2. Tipe Data       : C++ bersifat *statically typed* (`string`, `int` wajib ditulis),
   sedangkan Python bersifat *dynamically typed* (tipe ditentukan otomatis saat runtime).
3. Percabangan     : Di C++ dipakai `switch - case - break - default`. Di Python 3.10+,
   padanan resminya adalah `match - case` dengan wildcard `case _:` sebagai pengganti
   `default:`. Kerennya, Python TIDAK butuh `break;` sehingga anti *fall-through bug*!
4. Struktur Blok   : C++ memakai kurung kurawal `{ ... }` dan titik koma `;`, sedangkan
   Python memakai indentasi (4 spasi) serta tidak membungkus kode dalam `class`
   pada versi prosedural ini (sama seperti C++ yang langsung memakai `main()`).

💡 STRUKTUR DATA (PROSEDURAL TANPA OOP & TANPA LOOP):
Tetap memakai matriks 2D homogen dari Versi 1b1 (menggunakan `list` bersarang):
- barang_string (3x4) : Matriks teks [Kode, Nama, Merk, Kategori]
- barang_int    (3x1) : Matriks angka [Harga]
Rumus pemetaan koordinat: indeks_baris = nomor_menu - 1 (Menu 1 -> Baris 0).

💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - PEP 8 PYTHON):
1. Nama File      : PascalCase dengan pemisah underscore (Program_Kasir_1c20.py)
                    sesuai standar sistem kasus proyek PBO 2026.
2. Variabel/Fungsi: `snake_case` (contoh: `barang_string`, `pilihan_nomor1`, `def main()`).
3. Konstanta      : Menurut PEP 8, konstanta lazimnya memakai `UPPER_SNAKE_CASE`
                    (misal: `MAX_BARANG`). Namun khusus variabel identitas template
                    Aturan 12 (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`,
                    `kelasMahasiswa`, `versiProgram`), penamaan sengaja dikompromikan
                    ke `camelCase` agar seragam di seluruh template tugas lintas bahasa.

💡 BATASAN KETAT PEDAGOGI:
Program ini SENGAJA BELUM MENGGUNAKAN LOOPING (`for`/`while`) dan BELUM
MENGGUNAKAN OOP (`class`/`object`).

⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Contoh program dosen hanya memuat 3 produk awal (`case 1` s.d. `case 3`) tanpa
atribut tambahan seperti ukuran, stok, maupun satuan produk. Mahasiswa bertugas
memperluas matriks, melengkapi atribut yang dihilangkan, dan menambah cabang `case`.
"""

import sys  # Pustaka sistem bawaan Python untuk keluar dengan kode status error (sys.exit)


def main():
    # ========================================================================
    # 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
    # ========================================================================
    # Variabel identitas memakai camelCase sesuai kompromi Aturan 12 agar identik
    # dengan C++ dan 7 bahasa lain. Di Python tidak ada keyword `const` bawaan,
    # sehingga nilainya dijaga secara konvensi agar tidak diubah saat runtime.
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa = "Budi Santoso"
    npmMahasiswa = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram = "Versi 1c20"

    # ========================================================================
    # 2. HEADER TERMINAL (AWAL EKSEKUSI)
    # ========================================================================
    # print() otomatis menambah baris baru (\n), mirip `cout << ... << endl;` di C++.
    print("======================================================================")
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR {versiProgram}")
    print("Modul Praktikum: Menu Pilihan Cepat via ID Angka (Switch-Case)")
    print("======================================================================")
    print("[IDENTITAS PENGEMBANG & MAHASISWA]")
    print(f"Pengembang : {namaPengembang}")
    print(f"Kelas      : {kelasMahasiswa}")
    print(f"NPM        : {npmMahasiswa}")
    print(f"Nama       : {namaMahasiswa}")
    print("======================================================================")

    # ========================================================================
    # 3. DEKLARASI & INISIALISASI MATRIKS 2-DIMENSI (3 PRODUK CONTOH DOSEN)
    # ========================================================================
    # Matriks Teks (list 2D): 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
    # Catatan PEP 8: variabel lokal memakai snake_case (`barang_string`), bukan camelCase.
    barang_string = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ]

    # Matriks Angka (list 2D): 3 baris produk x 1 kolom angka [Harga]
    barang_int = [
        [75000],
        [18000],
        [28000],
    ]

    # ========================================================================
    # 4. PAPAN MENU PILIHAN CEPAT BERBASIS NOMOR URUT ANGKA
    # ========================================================================
    # Ditulis sekuensial tanpa loop karena materi looping baru masuk di Seri 1d.
    print("\n=== [Python] MENU PILIHAN CEPAT WARUNG MAKMUR JAYA ===")
    print(f"1. {barang_string[0][1]} ({barang_string[0][2]}) - Rp {barang_int[0][0]}")
    print(f"2. {barang_string[1][1]} ({barang_string[1][2]}) - Rp {barang_int[1][0]}")
    print(f"3. {barang_string[2][1]} ({barang_string[2][2]}) - Rp {barang_int[2][0]}")
    print("===================================================")

    # ========================================================================
    # 5. SIMULASI 1: KASIR MEMILIH NOMOR MENU VALID (NOMOR 2)
    # ========================================================================
    pilihan_nomor1 = 2  # Simulasi kasir menekan angka 2 (Gula Pasir)
    print("\n[SIMULASI 1: Kasir Memilih Nomor Menu Valid]")
    print(f"NOMOR MENU DIPILIH : {pilihan_nomor1}")

    # `match-case` (Python 3.10+) adalah padanan `switch-case` C++; tidak perlu `break`!
    match pilihan_nomor1:
        case 1:
            # Menu 1 dipetakan ke baris indeks 0 (1 - 1 = 0)
            print("STATUS: Barang Ditemukan via Switch-Case!")
            print("RINCIAN PRODUK:")
            print("- Nomor Urut : 1")
            print(f"- Kode SKU   : {barang_string[0][0]}")
            print(f"- Nama       : {barang_string[0][1]} ({barang_string[0][2]})")
            print(f"- Kategori   : {barang_string[0][3]}")
            print(f"- Harga      : Rp {barang_int[0][0]}")
            # Di C++ wajib ada `break;`, di Python otomatis berhenti setelah 1 case cocok!

        case 2:
            # Menu 2 dipetakan ke baris indeks 1 (2 - 1 = 1)
            print("STATUS: Barang Ditemukan via Switch-Case!")
            print("RINCIAN PRODUK:")
            print("- Nomor Urut : 2")
            print(f"- Kode SKU   : {barang_string[1][0]}")
            print(f"- Nama       : {barang_string[1][1]} ({barang_string[1][2]})")
            print(f"- Kategori   : {barang_string[1][3]}")
            print(f"- Harga      : Rp {barang_int[1][0]}")

        case 3:
            # Menu 3 dipetakan ke baris indeks 2 (3 - 1 = 2)
            print("STATUS: Barang Ditemukan via Switch-Case!")
            print("RINCIAN PRODUK:")
            print("- Nomor Urut : 3")
            print(f"- Kode SKU   : {barang_string[2][0]}")
            print(f"- Nama       : {barang_string[2][1]} ({barang_string[2][2]})")
            print(f"- Kategori   : {barang_string[2][3]}")
            print(f"- Harga      : Rp {barang_int[2][0]}")

        case _:
            # Wildcard `case _:` adalah padanan langsung dari blok `default:` di C++
            print("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!")
            print("PESAN : Silakan pilih nomor menu yang tersedia pada daftar (1 s.d. 3).")

    print("---------------------------------------------------")

    # ========================================================================
    # 6. SIMULASI 2: KASIR MEMILIH NOMOR MENU SALAH (NOMOR 99 -> DEFAULT)
    # ========================================================================
    pilihan_nomor2 = 99  # Simulasi salah input angka 99 yang tidak ada di papan menu
    print("\n[SIMULASI 2: Kasir Memilih Nomor Menu Salah]")
    print(f"NOMOR MENU DIPILIH : {pilihan_nomor2}")

    match pilihan_nomor2:
        case 1:
            print(f"STATUS: Barang Ditemukan ({barang_string[0][1]})!")
        case 2:
            print(f"STATUS: Barang Ditemukan ({barang_string[1][1]})!")
        case 3:
            print(f"STATUS: Barang Ditemukan ({barang_string[2][1]})!")
        case _:
            # Karena 99 tidak cocok dengan case 1, 2, maupun 3, eksekusi langsung masuk sini
            print("STATUS: [GAGAL] Nomor Menu Tidak Terdaftar!")
            print(f"PESAN : Nomor {pilihan_nomor2} di luar jangkauan menu warung (1 s.d. 3)!")

    # ========================================================================
    # 7. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
    # ========================================================================
    print("\n======================================================================")
    print("[VERIFIKASI TUGAS & IDENTITAS]")
    print(f"Versi Program             : {versiProgram}")
    print(f"Pengembang Template       : {namaPengembang}")
    print(f"Program diselesaikan oleh : {namaMahasiswa}")
    print(f"NPM                       : {npmMahasiswa}")
    print(f"Kelas                     : {kelasMahasiswa}")
    print("======================================================================")


# Penjaga eksekusi modul: `main()` hanya dijalankan jika file dieksekusi langsung
if __name__ == "__main__":
    try:
        main()
    except Exception as error_fatal:
        # Tangkap kegagalan fatal tak terduga dan keluar dengan exit code 1 (seperti return 1 di C++)
        print(f"[FATAL ERROR] Terjadi kegagalan sistem: {error_fatal}", file=sys.stderr)
        sys.exit(1)

"""
============================================================================
📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
   [Mulai if __name__ == "__main__" -> main()]
     ├──> Inisialisasi variabel identitas Aturan 12 & cetak Header Terminal
     ├──> Inisialisasi matriks 2D `barang_string` (3x4) dan `barang_int` (3x1)
     ├──> Cetak papan menu pilihan cepat bernomor urut 1, 2, 3
     ├──> [Simulasi 1] Evaluasi `match pilihan_nomor1` (nilai = 2) ──► Cocok `case 2:`
     │     ├──> Akses baris indeks (2 - 1 = 1): Gula Pasir (Rp 18000)
     │     └──> Otomatis keluar blok `match` (tanpa perlu `break`)
     ├──> [Simulasi 2] Evaluasi `match pilihan_nomor2` (nilai = 99) ──► Tidak cocok 1..3
     │     └──> Masuk ke wildcard `case _:` ──► Cetak pesan error defensif
     ├──> Cetak Footer Verifikasi Identitas (Aturan 12)
     └──> [Selesai dengan exit code 0; atau sys.exit(1) bila gagal fatal]

2. BEDAH MENDALAM PUSTAKA & FITUR PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
   - `print()` dan f-string (`f"..."`):
     Berbeda dengan C++ yang memakai aliran (`cout <<`), `print()` adalah fungsi
     bawaan (*built-in function*) Python yang menulis teks ke `sys.stdout` dan
     otomatis menutup baris dengan `\n`. F-string (Formatted String Literal, mulai
     Python 3.6) mengevaluasi ekspresi di dalam `{...}` langsung saat runtime dengan
     performa paling cepat di ekosistem Python.
   - `match - case` (Structural Pattern Matching, PEP 634 - Python 3.10+):
     Python sengaja tidak pernah memiliki kata kunci `switch` selama 30 tahun pertama,
     lalu memperkenalkan `match - case` pada Python 3.10. Di level bytecode CPython,
     `match` membandingkan pola secara berurutan dari atas ke bawah lalu langsung
     keluar begitu satu `case` cocok (tidak ada mekanisme *fall-through* seperti C++).
   - `import sys` & `sys.exit(1)`:
     Modul `sys` menghubungkan skrip dengan interpreter CPython dan Sistem Operasi.
     Memanggil `sys.exit(1)` melempar pengecualian `SystemExit(1)` agar OS atau
     skrip penguji tahu proses gagal fatal (padanan `return 1;` di `main()` C++).
   - `if __name__ == "__main__":`:
     Menjaga agar fungsi `main()` hanya berjalan saat file dijalankan langsung
     (`python Program_Kasir_1c20.py`), bukan saat file di-`import` sebagai modul.

3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++):
   - C++, Java, C#, PHP, JS, TS, Dart : Memakai `switch`, `case`, `break`, `default`.
   - Python (3.10+)                   : Memakai `match`, `case`, dan `case _:` (tanpa `break`).
   - Kotlin                           : Memakai ekspresi `when (pilihan) { 1 -> ... else -> ... }`.

4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - **Menggunakan Python versi lama (< 3.10)**:
     Sintaks `match-case` akan memicu `SyntaxError` di Python 3.9 ke bawah. Pastikan
     menjalankan dengan Python 3.10+ (proyek ini memakai Python 3.12).
   - **Menulis `default:` atau `else:` di dalam `match`**:
     Python tidak memakai `default:` pada `match`. Gunakan `case _:` (garis bawah).
   - **Salah Indentasi (`IndentationError`)**:
     Di C++ batas blok ditentukan oleh `{ ... }`, sedangkan di Python spasi/indentasi
     yang tidak konsisten langsung menggagalkan eksekusi program.
   - **Salah Pemetaan Indeks List (Off-by-One Error)**:
     Nomor menu dimulai dari `1`, sedangkan indeks list Python dimulai dari `0`.
     Gunakan rumus `indeks_baris = nomor_menu - 1` agar `case 1:` membaca indeks `0`.
============================================================================
"""
