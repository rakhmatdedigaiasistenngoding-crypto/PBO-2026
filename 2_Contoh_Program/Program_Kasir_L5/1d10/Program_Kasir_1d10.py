"""
============================================================================
NAMA PROGRAM   : Program Kasir Warung Makmur Jaya
VERSI PROGRAM  : Versi 1d10 (Otomatisasi Etalase & Struk via for-loop)
BAHASA         : Python 3.12 (Varian Prosedural Terstruktur)
PARADIGMA      : Prosedural / Modular (BELUM menggunakan Class OOP)
============================================================================

DESKRIPSI VERSI & EVOLUSI DARI VERSI SEBELUMNYA (1c40 -> 1d10):
----------------------------------------------------------------------------
Pada versi sebelumnya (1c40), kita sudah belajar percabangan untuk memilih
barang, menghitung diskon, dan memproses metode pembayaran. Namun, proses
mencetak daftar etalase dan merinci isi keranjang masih ditulis manual baris
demi baris per nomor indeks ([0], [1], [2], dst). Bayangkan kalau ada 20
barang—kode kita bakal penuh copy-paste yang bikin capek saat maintenance!

Di Versi 1d10 ini, kita naik level dengan menerapkan prinsip DRY
(Don't Repeat Yourself) memakai perulangan terhitung (Counted Loop: for):
  1. Otomatisasi cetak etalase 4 barang master acak via for-loop.
  2. Otomatisasi input keranjang tetap (KAPASITAS_KERANJANG = 2) via for-loop.
  3. Otomatisasi kalkulasi subtotal & akumulasi total kotor via for-loop.
  4. Otomatisasi pencetakan baris rincian struk belanja via for-loop.
  5. Kalkulasi diskon belanja 5% jika total belanja kotor >= Rp 100.000.

CATATAN ATURAN 9 (THE MISSING CODE METHOD):
----------------------------------------------------------------------------
Contoh program dosen ini sengaja hanya memuat 4 barang master acak
(BRG02, BRG05, BRG20, BRG07) serta sengaja mengosongkan atribut stok gudang
dan ukuran kemasan agar mahasiswa menganalisis tipe data serta melengkapinya
pada tugas modifikasi (menjadi 10 barang & 4 item keranjang).

STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
----------------------------------------------------------------------------
Mengacu pada PEP 8 (Python Enhancement Proposal 8) di proyek PBO 2026:
  - UPPER_SNAKE_CASE : Konstanta level modul / batas konfigurasi sistem
                       (contoh: JUMLAH_BARANG, KAPASITAS_KERANJANG).
  - snake_case       : Variabel lokal, parameter, list data, & nama fungsi
                       (contoh: katalog_barang, harga_barang,
                       hitung_total_keranjang) agar sesuai standar PEP 8.
  - PascalCase       : Disiapkan khusus untuk nama Class saat masuk ke materi
                       OOP murni pada Versi 3a mendatang.

Catatan Penyesuaian Identitas Template Aturan 12:
  Slot biodata Aturan 12 (nama_pengembang, nama_mahasiswa, npm_mahasiswa,
  kelas_mahasiswa, versi_program) ditulis dengan snake_case mengikuti PEP 8
  Python (setara dengan camelCase pada C++/Java/PHP) dan tetap berfungsi
  sebagai penanda identitas praktikum mahasiswa pada Header & Footer.

KOMPARASI C++ BASELINE & TRANSISI TERMINOLOGI PBO (ATURAN 13):
----------------------------------------------------------------------------
  - C++ sebagai tolok ukur (baseline):
    * Output terminal: `print(...)` di Python adalah padanan `cout << ...` di
      C++, sedangkan `sys.stderr.write(...)` setara dengan `cerr << ...`.
    * Tipe data: C++ bersifat statically typed (`const int`, `long long`,
      `string`), sedangkan Python bersifat dynamically typed (tipe nilai
      dideteksi otomatis saat runtime, ditambah type hint `: int` sebagai
      dokumentasi agar tetap mudah dipetakan ke C++ maupun C# 5).
    * Struktur Bahasa vs Paradigma: Sama seperti C++, Python dapat langsung
      menulis fungsi `main()` dan fungsi pembantu secara prosedural tanpa
      pembungkus class (berbeda dengan Java atau C# yang mewajibkan class).
    * Transisi Istilah PBO: Variabel/list yang berdiri bebas di sini nantinya
      berubah menjadi Atribut/Field di dalam Class, sedangkan fungsi prosedural
      seperti `tampilkan_etalase()` akan berubah menjadi Method milik objek.
============================================================================
"""

import re   # Modul Regular Expression untuk memvalidasi input angka bulat murni
import sys  # Modul sistem untuk akses stdin, stderr, serta sys.exit() saat error fatal

# ============================================================================
# KONSTANTA KONFIGURASI SISTEM (UPPER_SNAKE_CASE - PEP 8)
# ============================================================================
JUMLAH_BARANG = 4         # Jumlah barang master acak pada baseline dosen
KAPASITAS_KERANJANG = 2   # Kapasitas tetap item belanja yang diproses for-loop
BATAS_MIN_DISKON = 100000 # Ambang minimum total kotor agar berhak mendapat diskon
PERSEN_DISKON = 5         # Besaran diskon standar 5% sesuai spesifikasi 1d10


# ============================================================================
# IMPLEMENTASI SUBPROGRAM PEMBANTU (PROSEDURAL MODULAR)
# ============================================================================
def format_rupiah(nominal: int) -> str:
    """Memformat bilangan bulat menjadi format Rupiah, misal 116000 -> 'Rp 116.000'."""
    negatif = nominal < 0
    nilai_abs = -nominal if negatif else nominal
    angka_str = str(nilai_abs)  # Padanan to_string() di C++ untuk ubah angka jadi teks
    terformat = ""
    panjang = len(angka_str)

    # Loop dari digit paling kiri ke kanan; sisipkan titik jika sisa digit kelipatan 3
    for i in range(panjang):  # range(panjang) menghasilkan 0..(panjang-1), setara for (int i = 0; i < panjang; i++) di C++
        terformat += angka_str[i]
        sisa_digit = panjang - 1 - i
        if sisa_digit > 0 and sisa_digit % 3 == 0:
            terformat += "."

    awalan = "Rp -" if negatif else "Rp "
    return awalan + terformat


def baca_angka_aman(prompt: str) -> tuple[bool, int]:
    """Membaca masukan int dengan pengaman non-numerik dan EOF agar program tidak hang."""
    print(prompt, end="", flush=True)  # flush=True memastikan prompt tampil sebelum menunggu stdin

    while True:
        baris = sys.stdin.readline()  # Mengembalikan "" hanya saat EOF; "\n" untuk baris kosong
        if baris == "":
            sys.stderr.write(
                "\n[Error]: Akhir stream input (EOF) tercapai sebelum data selesai dibaca.\n"
            )
            return False, 0

        potongan = baris.strip()
        if potongan != "":
            break

    # Validasi ketat integer ASCII agar input seperti "1.5", "abc", atau "1_000" ditolak
    if not re.fullmatch(r"[+-]?[0-9]+", potongan):
        sys.stderr.write("[Error]: Input tidak valid! Harap masukkan angka bulat.\n")
        return False, 0

    return True, int(potongan)


def baca_nominal_aman(prompt: str) -> tuple[bool, int]:
    """Membaca masukan nominal uang (int) secara aman terhadap non-numerik dan EOF."""
    print(prompt, end="", flush=True)

    while True:
        baris = sys.stdin.readline()
        if baris == "":
            sys.stderr.write(
                "\n[Error]: Akhir stream input (EOF) tercapai sebelum nominal pembayaran dibaca.\n"
            )
            return False, 0

        potongan = baris.strip()
        if potongan != "":
            break

    if not re.fullmatch(r"[+-]?[0-9]+", potongan):
        sys.stderr.write("[Error]: Nominal pembayaran tidak valid! Harap masukkan angka.\n")
        return False, 0

    return True, int(potongan)


def tampilkan_header(
    nama_pengembang: str,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
    kelas_mahasiswa: str,
    versi_program: str,
) -> None:
    """Mencetak Header awal program lengkap dengan identitas Aturan 12."""
    garis_ganda = "=" * 70  # Operator '*' pada string mengulang karakter '=' 70x (padanan setfill('=') << setw(70) di C++)
    print(garis_ganda)
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR {versi_program}")
    print(f"Pengembang : {nama_pengembang}")
    print(f"Programmer : {nama_mahasiswa}")
    print(f"NPM        : {npm_mahasiswa}")
    print(f"Kelas      : {kelas_mahasiswa}")
    print(garis_ganda)


def tampilkan_etalase(
    katalog_barang: list[list[str]],
    harga_barang: list[int],
    jumlah_barang: int,
) -> None:
    """Menelusuri matriks katalog_barang menggunakan for-loop (konsep DRY)."""
    garis_tipis = "-" * 70
    print("\n--- KATALOG ETALASE PRODUK WARUNG (OTOMATISASI FOR-LOOP) ---")
    print(garis_tipis)
    # Format f-string `:<N` meratakan teks ke kiri selebar N kolom, padanan `left << setw(N)` di C++
    print(
        f"{'No':<4}{'Kode':<8}{'Nama Produk':<26}{'Kategori':<14}{'Harga':<18}"
    )
    print(garis_tipis)

    # Counted loop: berjalan dari indeks 0 sampai (jumlah_barang - 1) agar bebas Off-By-One Error
    for i in range(jumlah_barang):
        print(
            f"{i + 1:<4}"
            f"{katalog_barang[i][0]:<8}"
            f"{katalog_barang[i][1]:<26}"
            f"{katalog_barang[i][2]:<14}"
            f"{format_rupiah(harga_barang[i]):<18}"
        )

    print(garis_tipis)
    print(
        f"[Info]: {jumlah_barang} produk berhasil dimuat ke etalase secara otomatis via for-loop."
    )


def proses_input_keranjang(
    katalog_barang: list[list[str]],
    jumlah_barang: int,
    kapasitas_keranjang: int,
    keranjang_pilihan: list[int],
    keranjang_qty: list[int],
) -> bool:
    """Mengumpulkan pilihan barang & kuantitas sebanyak kapasitas_keranjang via for-loop."""
    print(
        f"\n--- INPUT TRANSAKSI PEMBELIAN (KAPASITAS: {kapasitas_keranjang} ITEM BELANJA) ---"
    )

    for j in range(kapasitas_keranjang):
        prompt_pilih = f"Pilih Nomor Barang ke-{j + 1} (1-{jumlah_barang}) : "
        ok_pilih, nomor_pilihan = baca_angka_aman(prompt_pilih)
        if not ok_pilih:
            return False

        if nomor_pilihan < 1 or nomor_pilihan > jumlah_barang:
            sys.stderr.write(
                f"[Error]: Nomor barang {nomor_pilihan} di luar rentang menu (1-{jumlah_barang}).\n"
            )
            return False

        idx = nomor_pilihan - 1  # Konversi nomor menu (mulai 1) ke indeks list Python (mulai 0)
        keranjang_pilihan[j] = idx

        prompt_qty = f"Jumlah Beli {katalog_barang[idx][1]} : "
        ok_qty, qty = baca_angka_aman(prompt_qty)
        if not ok_qty:
            return False

        if qty <= 0:
            sys.stderr.write("[Error]: Jumlah beli harus lebih besar dari 0.\n")
            return False

        keranjang_qty[j] = qty

    return True


def hitung_total_keranjang(
    harga_barang: list[int],
    keranjang_pilihan: list[int],
    keranjang_qty: list[int],
    subtotal_item: list[int],
    kapasitas_keranjang: int,
) -> int:
    """Menghitung subtotal tiap item sekaligus mengakumulasi total_belanja_kotor via for-loop."""
    total_belanja_kotor = 0  # Accumulator variable: wajib diinisialisasi 0 sebelum loop!

    for j in range(kapasitas_keranjang):
        idx = keranjang_pilihan[j]
        subtotal_item[j] = keranjang_qty[j] * harga_barang[idx]
        total_belanja_kotor += subtotal_item[j]  # Operator += menambah nilai accumulator per iterasi

    return total_belanja_kotor


def tampilkan_struk(
    katalog_barang: list[list[str]],
    harga_barang: list[int],
    keranjang_pilihan: list[int],
    keranjang_qty: list[int],
    subtotal_item: list[int],
    kapasitas_keranjang: int,
    nama_kasir: str,
    total_belanja_kotor: int,
    diskon_belanja: int,
    total_tagihan_akhir: int,
    uang_bayar: int,
    uang_kembalian: int,
) -> None:
    """Mencetak struk belanja lengkap dengan perulangan for untuk setiap item di keranjang."""
    garis_ganda = "=" * 70
    garis_tipis = "-" * 70

    print(f"\n{garis_ganda}")
    print("                     STRUK PEMBELIAN KONSUMEN")
    print("                       WARUNG MAKMUR JAYA")
    print(f"                    Kasir : {nama_kasir}")
    print(garis_ganda)
    print(
        f"{'No':<4}{'Nama Produk':<26}{'Harga':<16}{'Qty':<6}{'Subtotal':<18}"
    )
    print(garis_tipis)

    for j in range(kapasitas_keranjang):
        idx = keranjang_pilihan[j]
        print(
            f"{j + 1:<4}"
            f"{katalog_barang[idx][1]:<26}"
            f"{format_rupiah(harga_barang[idx]):<16}"
            f"{keranjang_qty[j]:<6}"
            f"{format_rupiah(subtotal_item[j]):<18}"
        )

    print(garis_tipis)
    print(f"Total Belanja Kotor       : {format_rupiah(total_belanja_kotor)}")
    print(f"Diskon Belanja ({PERSEN_DISKON}%)       : {format_rupiah(diskon_belanja)}")
    print(f"Total Tagihan Akhir       : {format_rupiah(total_tagihan_akhir)}")
    print(garis_tipis)
    print(f"Uang Tunai Diserahkan     : {format_rupiah(uang_bayar)}")
    print(f"Uang Kembalian            : {format_rupiah(uang_kembalian)}")
    print(garis_ganda)


def tampilkan_footer(
    nama_pengembang: str,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
    kelas_mahasiswa: str,
    versi_program: str,
) -> None:
    """Mencetak Footer penutup program dengan seluruh identitas Aturan 12."""
    garis_ganda = "=" * 70
    print(f"\n{garis_ganda}")
    print(f"PROGRAM TRANSAKSI SELESAI ({versi_program})")
    print("Terima kasih atas kunjungan Anda di Warung Makmur Jaya!")
    print(f"Pengembang      : {nama_pengembang}")
    print(
        f"Dikerjakan oleh : {nama_mahasiswa} ({npm_mahasiswa}) - Kelas: {kelas_mahasiswa}"
    )
    print(garis_ganda)


# ============================================================================
# FUNGSI UTAMA (ENTRY POINT PROGRAM)
# ============================================================================
def main() -> None:
    """Titik masuk utama program kasir prosedural Versi 1d10."""
    # ------------------------------------------------------------------------
    # 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    #    Variabel template ini wajib tampil di Header & Footer terminal.
    # ------------------------------------------------------------------------
    nama_pengembang = "Rakhmat Dedi G"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"
    versi_program = "Versi 1d10"

    # ------------------------------------------------------------------------
    # 2. DATA MASTER ETALASE (4 BARANG ACAK DOSEN - LIST 2D & 1D)
    #    Kolom matriks katalog_barang: [0] Kode SKU, [1] Nama Produk, [2] Kategori
    # ------------------------------------------------------------------------
    katalog_barang: list[list[str]] = [
        ["BRG02", "Gula Pasir Putih", "Sembako"],
        ["BRG05", "Tepung Terigu Segitiga", "Sembako"],
        ["BRG20", "Air Mineral Galon", "Minuman"],
        ["BRG07", "Teh Celup Melati", "Minuman"],
    ]
    harga_barang: list[int] = [
        18000,  # BRG02
        13000,  # BRG05
        20000,  # BRG20
        8000,   # BRG07
    ]

    # List paralel untuk menyimpan pilihan indeks barang, kuantitas, dan subtotal tiap slot keranjang
    keranjang_pilihan: list[int] = [0] * KAPASITAS_KERANJANG
    keranjang_qty: list[int] = [0] * KAPASITAS_KERANJANG
    subtotal_item: list[int] = [0] * KAPASITAS_KERANJANG

    # ------------------------------------------------------------------------
    # 3. TAMPILKAN HEADER PROGRAM & ETALASE OTOMATIS (FOR-LOOP)
    # ------------------------------------------------------------------------
    tampilkan_header(
        nama_pengembang, nama_mahasiswa, npm_mahasiswa, kelas_mahasiswa, versi_program
    )
    tampilkan_etalase(katalog_barang, harga_barang, JUMLAH_BARANG)

    # ------------------------------------------------------------------------
    # 4. INPUT TRANSAKSI KERANJANG TETAP VIA FOR-LOOP
    # ------------------------------------------------------------------------
    if not proses_input_keranjang(
        katalog_barang,
        JUMLAH_BARANG,
        KAPASITAS_KERANJANG,
        keranjang_pilihan,
        keranjang_qty,
    ):
        sys.exit(1)  # Keluar dengan exit code 1 (padanan return 1 di main C++)

    # ------------------------------------------------------------------------
    # 5. KALKULASI SUBTOTAL, TOTAL BELANJA KOTOR, & DISKON 5%
    # ------------------------------------------------------------------------
    total_belanja_kotor = hitung_total_keranjang(
        harga_barang,
        keranjang_pilihan,
        keranjang_qty,
        subtotal_item,
        KAPASITAS_KERANJANG,
    )

    # Evaluasi diskon: operator `//` melakukan pembagian integer (padanan `/` antar int di C++)
    diskon_belanja = 0
    if total_belanja_kotor >= BATAS_MIN_DISKON:
        diskon_belanja = (total_belanja_kotor * PERSEN_DISKON) // 100
    total_tagihan_akhir = total_belanja_kotor - diskon_belanja

    # ------------------------------------------------------------------------
    # 6. INPUT PEMBAYARAN TUNAI & HITUNG KEMBALIAN
    # ------------------------------------------------------------------------
    print("\n--- PROSES PEMBAYARAN TUNAI ---")
    print(f"Total Belanja Kotor       : {format_rupiah(total_belanja_kotor)}")
    print(f"Diskon Belanja ({PERSEN_DISKON}%)       : {format_rupiah(diskon_belanja)}")
    print(f"Total Tagihan Akhir       : {format_rupiah(total_tagihan_akhir)}")

    ok_bayar, uang_bayar = baca_nominal_aman("Masukkan Uang Tunai (Rp)  : ")
    if not ok_bayar:
        sys.exit(1)

    if uang_bayar < 0:
        sys.stderr.write("[Error]: Uang tunai tidak boleh bernilai negatif.\n")
        sys.exit(1)

    if uang_bayar < total_tagihan_akhir:
        print(
            f"[Info]: Uang tunai kurang sebesar {format_rupiah(total_tagihan_akhir - uang_bayar)}."
        )

    uang_kembalian = uang_bayar - total_tagihan_akhir

    # ------------------------------------------------------------------------
    # 7. CETAK STRUK PEMBELIAN (FOR-LOOP) & FOOTER WATERMARKING
    # ------------------------------------------------------------------------
    tampilkan_struk(
        katalog_barang,
        harga_barang,
        keranjang_pilihan,
        keranjang_qty,
        subtotal_item,
        KAPASITAS_KERANJANG,
        nama_pengembang,
        total_belanja_kotor,
        diskon_belanja,
        total_tagihan_akhir,
        uang_bayar,
        uang_kembalian,
    )
    tampilkan_footer(
        nama_pengembang, nama_mahasiswa, npm_mahasiswa, kelas_mahasiswa, versi_program
    )


if __name__ == "__main__":
    main()


"""
============================================================================
LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM (EXECUTION FLOW)
   [Mulai]
      |--> Inisialisasi konstanta, identitas Aturan 12, & list katalog 4 barang
      |--> tampilkan_header()  : Cetak identitas pengembang, mahasiswa, NPM, kelas, versi
      |--> tampilkan_etalase() : for i in range(4) cetak 4 barang acak otomatis
      |--> proses_input_keranjang() : for j in range(2) input pilihan & qty + validasi EOF/range
      |--> hitung_total_keranjang() : for j in range(2) hitung subtotal_item[j] & akumulasi total
      |--> Evaluasi Diskon    : total_belanja_kotor >= 100.000 ? diskon 5% : 0
      |--> Input Uang Bayar   : baca_nominal_aman() + hitung uang_kembalian
      |--> tampilkan_struk()   : for j in range(2) cetak item struk + ringkasan bayar
      |--> tampilkan_footer()  : Cetak penutup & watermark identitas lengkap
   [Selesai (exit code 0)]

2. DEEP-DIVE PUSTAKA & FITUR PERDANA (ATURAN 21) & PEMBEDA BAHASA (ATURAN 13)
   a) `sys.stdin.readline()` vs `input()` & `cin >>` C++:
      - Di Python, `input()` memicu `EOFError` saat stream berakhir, sedangkan
        `sys.stdin.readline()` mengembalikan string kosong `""` pada EOF
        (tetapi `"\n"` untuk baris kosong). Pola ini memudahkan kita
        membedakan baris kosong dengan kondisi EOF layaknya `cin.eof()` di C++.
      - Error dicetak ke `sys.stderr.write(...)` (padanan `std::cerr` di C++)
        agar pesan error terpisah dari alur output utama (`stdout`).
   b) `re.fullmatch(r"[+-]?[0-9]+", ...)` untuk Validasi Input:
      - Fungsi bawaan `int("1_000")` di Python menerima tanda garis bawah
        sebagai pemisah angka. Dengan `re.fullmatch`, kita memastikan hanya
        digit ASCII murni (plus opsional tanda `+`/`-`) yang lolos, persis
        seperti perilaku parser `cin >> int` di C++.
   c) `range(N)` & Pemformatan f-string (`:<26`) vs `<iomanip>` C++:
      - `for i in range(N)` di Python menghasilkan deret `0, 1, ..., N-1`
        secara otomatis (setara `for (int i = 0; i < N; i++)` di C++).
      - Alignment tabel di C++ memakai manipulator persisten `left << setw(26)`
        yang berisiko "bocor" jika lupa di-reset. Di Python, `f"{teks:<26}"`
        bersifat lokal untuk satu ekspresi saja sehingga jauh lebih aman.
   d) List Python vs Array Statis C++ & C# 5:
      - `list` di Python ukurannya dinamis di heap memory dan dapat menyimpan
        integer berukuran besar (arbitrary precision), tidak dibatasi 64-bit
        seperti `long long` di C++ atau `long` di C# 5.
      - Untuk perbandingan lintas bahasa, inisialisasi `[0] * N` di Python
        meniru alokasi ukuran tetap `int arr[N] = {0};` pada C++ dan
        `int[] arr = new int[N];` pada C# 5.
   e) Pembagian Integer `//` vs `/`:
      - Di C++ (dan C# 5), membagi dua bilangan bulat memakai `/` langsung
        menghasilkan pembagian bulat (integer division). Di Python 3, `/`
        selalu menghasilkan `float`, sehingga untuk diskon `(total * 5) // 100`
        kita wajib memakai `//` agar bebas galat presisi floating-point.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS)
   a) Off-By-One Error pada `range()`:
      Menulis `range(1, JUMLAH_BARANG)` akan berhenti di 3 (karena batas atas
      `range` bersifat eksklusif), sedangkan `range(JUMLAH_BARANG + 1)` akan
      memicu `IndexError: list index out of range` saat mengakses indeks ke-4.
   b) Terkecoh Operator `/` di Python 3:
      Menulis `(total * 5) / 100` menghasilkan `5800.0` (bertipe `float`),
      bukan `5800` (`int`). Pada angka sangat besar, `float` kehilangan presisi
      digit satuan. Selalu gunakan `//` untuk aritmetika Rupiah bulat.
   c) Lupa `flush=True` saat Mencetak Prompt Tanpa Newline:
      Saat `print(prompt, end="")` dijalankan dalam mode piped/non-interaktif,
      output dapat tertahan di buffer sebelum `readline()` dijalankan.
      Tambahkan `flush=True` agar urutan prompt dan hasil input selalu sinkron.
   d) Lupa Offset Indeks Menu (`nomor_pilihan - 1`):
      Menu di layar bernomor `1..4`, sedangkan indeks `list` Python dimulai
      dari `0..3`. Lupa mengurangi 1 membuat user membeli barang yang salah
      atau memicu `IndexError`.
============================================================================
"""
