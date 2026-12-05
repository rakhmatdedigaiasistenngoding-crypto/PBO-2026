"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 2a21 (Fungsi Validasi Predikat / Boolean & Modular Guarding) - Edisi Python
Bahasa       : Python 3.12 (Dynamic Typing & Scripting / Automation)
Target UI    : CustomTkinter / PyQt / Flet (Desktop POS Modern)
============================================================================

DESKRIPSI VERSI 2a21:
Melanjutkan Versi 2a20 (Fungsi Berpenilai Kembali), Versi 2a21 berfokus pada
pengenalan FUNGSI VALIDASI PREDIKAT (Boolean / Predicate Functions) untuk
menggantikan ekspresi logika mentah yang panjang di dalam fungsi `main()`:
1. Pengenalan Fungsi Predikat (`bool`):
   Fungsi yang mengevaluasi kondisi tertentu dan hanya mengembalikan nilai
   kebenaran logika: `True` (benar) atau `False` (salah).
2. Tiga Fungsi Predikat Baseline Dosen:
   a. is_pilihan_valid(pilihan, jumlah_master) -> bool:
      Memastikan nomor produk berada di rentang etalase yang tersedia.
   b. is_kuantitas_valid(kuantitas) -> bool:
      Memastikan jumlah pembelian minimal 1 unit.
   c. is_uang_kurang(total_tagihan, uang_bayar) -> bool:
      Memeriksa apakah uang tunai pembayaran masih kurang dari total tagihan.
3. Subprogram Terstruktur dari Versi Sebelumnya (Tetap Dipertahankan):
   - Prosedur dekoratif: cetak_garis_pemisah, tampilkan_header_program,
     tampilkan_footer_program, tampilkan_etalase (5 kolom).
   - Fungsi kalkulasi & waktu: hitung_subtotal, hitung_kembalian,
     dapatkan_waktu_sistem ("16-11-2026 10:30:00").
4. Arsitektur Multi-Session POS: Tetap menggunakan perulangan `while True`
   dengan kondisi keluar di akhir (pengganti `do-while` di C++) untuk
   melayani transaksi multi-pelanggan, reset keranjang, dan rekap shift.

JEMBATAN PEMAHAMAN C++ KE PYTHON (ATURAN 13):
- Tipe Data Logika (Boolean): Di C++ ditulis `bool` dengan nilai `true`/`false`
  (huruf kecil), sedangkan di Python bertipe `bool` dengan huruf kapital di awal:
  `True` dan `False`.
- Output & Input Konsol: `print()` dan `sys.stdout.write()` di Python adalah
  padanan `cout <<` di C++. Sementara `sys.stdin.readline()` memadani
  `std::cin >>` sekaligus mampu mendeteksi EOF (End-Of-File) lewat string kosong `""`
  (padanan `cin.eof()` di C++).
- Tipe Data Dinamis vs Statis: Di C++ setiap variabel & parameter harus
  dideklarasikan tipe datanya secara eksplisit (`int`, `string`, `bool`). Di Python
  (dynamically typed), tipe data tidak wajib ditulis, namun kita memakai Type Hints
  (`pilihan: int -> bool`) agar kode tetap sejelas C++ dan mudah dipelajari.
- Blok Kurung Kurawal vs Indentasi: C++ memakai `{ ... }` untuk batas fungsi/loop,
  sedangkan Python memakai tanda titik dua `:` dan spasi indentasi (4 spasi).
- Paradigma Prosedural vs OOP: Pada versi ini program BELUM memakai konsep
  Class OOP. Seluruh subprogram di sini adalah Prosedur/Fungsi independen di
  tingkat modul (bukan Method milik objek).

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Contoh acuan dosen ini hanya menampilkan:
- Tepat 4 produk master acak (BRG05, BRG08, BRG17, BRG02) dengan urutan
  non-sekuensial baru.
- Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar dilengkapi
  mahasiswa pada tugas mandiri (total 10 produk acak + fitur predikat lanjutan).

============================================================================
EDUKASI STANDAR PENAMAAN INTERNASIONAL (PYTHON PEP 8 GUIDELINES)
============================================================================
Berdasarkan PEP 8 (Style Guide for Python Code - Python Software Foundation):
1. Fungsi, prosedur, variabel lokal, dan parameter formal wajib menggunakan
   `snake_case` (huruf kecil dipisah garis bawah), contoh: `is_pilihan_valid`,
   `total_belanja_kotor`. Khusus predikat diawali `is_...`, `has_...`, atau `can_...`.
2. Konstanta tingkat modul/fungsi menggunakan `UPPER_SNAKE_CASE`, contoh:
   `JUMLAH_MASTER`, `MAX_KERANJANG`.
3. Catatan Kompromi Aturan 12 vs 4.3: Variabel template identitas wajib
   (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`,
   `versiProgram`) sengaja dipertahankan dalam `camelCase` agar konsisten
   dengan kontrak template lintas-bahasa (Aturan 12).
============================================================================
"""

import re   # Modul Regular Expression untuk memvalidasi pola angka integer bulat secara ketat
import sys  # Modul sistem untuk akses langsung stdin, stdout, stderr, dan sys.exit()


# ============================================================================
# DEKLARASI FUNGSI VALIDASI PREDIKAT BASELINE DOSEN (FITUR BARU VERSI 2a21)
# ============================================================================

def is_pilihan_valid(pilihan: int, jumlah_master: int) -> bool:
    """
    Predikat 1: is_pilihan_valid (padanan isPilihanValid di C++).
    Mengecek apakah nomor menu produk masuk rentang 1..jumlah_master.
    Return: True jika valid, False jika di luar jangkauan etalase.
    """
    # Python mendukung chained comparison (1 <= pilihan <= jumlah_master) yang sangat ekspresif!
    return 1 <= pilihan <= jumlah_master


def is_kuantitas_valid(kuantitas: int) -> bool:
    """
    Predikat 2: is_kuantitas_valid (padanan isKuantitasValid di C++).
    Mengecek apakah jumlah beli bernilai positif (minimal 1 unit).
    Return: True jika kuantitas > 0, False jika 0 atau negatif.
    """
    return kuantitas > 0


def is_uang_kurang(total_tagihan: int, uang_bayar: int) -> bool:
    """
    Predikat 3: is_uang_kurang (padanan isUangKurang di C++).
    Memeriksa apakah nominal uang tunai pelanggan masih di bawah total tagihan.
    Return: True jika uang_bayar < total_tagihan (belum lunas), False jika cukup/lebih.
    """
    return uang_bayar < total_tagihan


# ============================================================================
# DEKLARASI SUBPROGRAM PROSEDUR BASELINE DOSEN (PADANAN 'void' DI C++)
# ============================================================================

def cetak_garis_pemisah(karakter: str = "=", panjang: int = 65) -> None:
    """
    Prosedur 1: cetak_garis_pemisah.
    Mencetak garis pembatas visual konsol. Di Python, `karakter * panjang`
    langsung menggandakan karakter tanpa perlu loop `for` manual seperti di C++.
    """
    # Return annotation `-> None` menandakan subprogram ini prosedur (tidak mengembalikan nilai)
    print(karakter * panjang)


def tampilkan_header_program(
    nama_pengembang: str,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
    kelas_mahasiswa: str,
    versi_program: str,
) -> None:
    """
    Prosedur 2: tampilkan_header_program.
    Mencetak spanduk pembuka sistem kasir beserta identitas wajib Aturan 12.
    """
    cetak_garis_pemisah("=", 65)
    print("             SISTEM KASIR WARUNG MAKMUR JAYA (VERSI 2a21)")
    print("  Modul Fungsi Validasi Predikat (Boolean) & Modular Guarding")
    cetak_garis_pemisah("=", 65)
    print(f"Pengembang : {nama_pengembang}")
    print(f"Mahasiswa  : {nama_mahasiswa} (NPM: {npm_mahasiswa})")
    print(f"Kelas      : {kelas_mahasiswa}")
    print(f"Versi      : {versi_program} (Baseline Prosedural Menuju PBO)")
    cetak_garis_pemisah("-", 65)
    print()


def tampilkan_footer_program(
    nama_pengembang: str,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
    kelas_mahasiswa: str,
    versi_program: str,
) -> None:
    """
    Prosedur 3: tampilkan_footer_program.
    Mencetak spanduk penutup shift kasir beserta watermark identitas lengkap.
    """
    print()
    cetak_garis_pemisah("=", 65)
    print("                  STATUS SESI KASIR TELAH DITUTUP")
    cetak_garis_pemisah("=", 65)
    print(f"Pengembang : {nama_pengembang}")
    print(f"Mahasiswa  : {nama_mahasiswa}")
    print(f"NPM        : {npm_mahasiswa}")
    print(f"Kelas      : {kelas_mahasiswa}")
    print(f"Status     : Sesi Shift Kasir Berakhir dengan Aman ({versi_program})")
    cetak_garis_pemisah("=", 65)


def tampilkan_etalase(
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    jumlah_master: int,
) -> None:
    """
    Prosedur 4: tampilkan_etalase (Katalog Produk 5 Kolom Baseline).
    Mencetak daftar barang etalase tanpa stok/satuan (bagian Missing Code).
    """
    print("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    cetak_garis_pemisah("-", 83)
    # F-string format specifier `<` (rata kiri) dan `>` (rata kanan) menggantikan setw() C++
    print(f"{'No':<4}{'Kode':<10}{'Nama Barang':<26}{'Kategori':<20}{'Harga Satuan':>23}")
    cetak_garis_pemisah("-", 83)

    for i in range(jumlah_master):
        print(
            f"{i + 1:<4}"
            f"{kode[i]:<10}"
            f"{nama[i]:<26}"
            f"{kategori[i]:<20}"
            f"{'Rp ':>17}{harga[i]:>6}"
        )

    cetak_garis_pemisah("-", 83)
    print()


# ============================================================================
# DEKLARASI SUBPROGRAM FUNGSI KALKULASI & WAKTU BASELINE DOSEN
# ============================================================================

def hitung_subtotal(harga: int, kuantitas: int) -> int:
    """Fungsi 1: hitung_subtotal. Mengalikan harga satuan dengan kuantitas beli."""
    return harga * kuantitas


def hitung_kembalian(total_tagihan: int, uang_bayar: int) -> int:
    """Fungsi 2: hitung_kembalian. Menghitung selisih uang bayar dan total tagihan."""
    return uang_bayar - total_tagihan


def dapatkan_waktu_sistem() -> str:
    """Fungsi 3: dapatkan_waktu_sistem. Mengembalikan jejak waktu transaksi statis."""
    return "16-11-2026 10:30:00"


# ============================================================================
# PROSEDUR PEMBANTU INPUT AMAN & TAMPILAN STRUK (MODULARITAS 2a21)
# ============================================================================

def baca_integer_stdin(prompt: str, pesan_eof: str) -> tuple[bool, int]:
    """
    Fungsi Utilitas: baca_integer_stdin.
    Padanan aman untuk `cin >> int` + `bersihkanBufferInput()` di C++.
    Jika aliran input berakhir (EOF), langsung mencetak pesan ke stderr dan exit(1).
    Return: (True, nilai_int) jika valid angka bulat; (False, 0) jika non-numerik.
    """
    # Tulis prompt tanpa newline dan flush agar langsung tampil sebelum menunggu input
    sys.stdout.write(prompt)
    sys.stdout.flush()

    while True:
        baris = sys.stdin.readline()
        if baris == "":
            # String kosong menandakan EOF (berbeda dengan baris kosong yang bernilai "\n")
            print(f"\n>> [ERROR]: {pesan_eof}", file=sys.stderr)
            sys.exit(1)

        teks = baris.strip()
        if teks == "":
            # Lewati baris kosong agar perilaku identik dengan operator `cin >>` di C++
            continue

        # Pastikan string murni integer (menolak huruf, desimal, atau underscore Python seperti '1_000')
        if re.fullmatch(r"[+-]?\d+", teks):
            return True, int(teks)
        return False, 0


def baca_konfirmasi_biner(
    prompt: str,
    pesan_peringatan: str,
    pesan_eof: str,
) -> int:
    """
    Fungsi Pembantu: baca_konfirmasi_biner.
    Mengulang input sampai pengguna mengetik tepat 1 (Ya) atau 0 (Tidak/Selesai).
    """
    while True:
        sukses, nilai = baca_integer_stdin(prompt, pesan_eof)
        if sukses and (nilai == 1 or nilai == 0):
            print()
            return nilai
        print(f">> [PERINGATAN]: {pesan_peringatan}")


def cetak_struk_transaksi(
    waktu_transaksi: str,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
    nama_barang: list[str],
    harga_barang: list[int],
    keranjang_index_master: list[int],
    keranjang_kuantitas: list[int],
    keranjang_subtotal: list[int],
    total_belanja_kotor: int,
    total_tagihan_bersih: int,
    uang_pembayaran: int,
    uang_kembalian: int,
) -> None:
    """
    Prosedur Pencetak Struk Nota Belanja Fisik Konsumen.
    Memisahkan detail tampilan struk agar fungsi main() tetap ringkas dan fokus.
    """
    print()
    cetak_garis_pemisah("-", 65)
    print("                            WARUNG MAKMUR JAYA")
    print("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    print("                   (Seputaran Kampus Teknokrat Indonesia)")
    cetak_garis_pemisah("-", 65)
    print(f"Waktu Transaksi : {waktu_transaksi}")
    print(f"Kasir Bertugas  : {nama_mahasiswa} ({npm_mahasiswa})")
    cetak_garis_pemisah("-", 65)
    print(f"{'No.':<4}{'Nama Barang':<26}{'Harga Satuan':>14}{'Qty':>6}{'Subtotal':>15}")
    cetak_garis_pemisah("-", 65)

    for i in range(len(keranjang_index_master)):
        idx = keranjang_index_master[i]
        nomor_urut = f"{i + 1}."
        print(
            f"{nomor_urut:<4}"
            f"{nama_barang[idx]:<26}"
            f"{'Rp ':>8}{harga_barang[idx]:>6}"
            f"{keranjang_kuantitas[i]:>6}"
            f"{'Rp ':>9}{keranjang_subtotal[i]:>6}"
        )

    cetak_garis_pemisah("-", 65)
    print(f"{'Total Belanja Kotor':<48}: Rp {total_belanja_kotor}")
    print(f"{'TOTAL TAGIHAN BERSIH':<48}: Rp {total_tagihan_bersih}")
    cetak_garis_pemisah("-", 65)
    print(f"{'Uang Tunai Diterima':<48}: Rp {uang_pembayaran}")
    print(f"{'Uang Kembalian':<48}: Rp {uang_kembalian}")
    cetak_garis_pemisah("=", 65)
    print("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA")
    print("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)")
    cetak_garis_pemisah("-", 65)
    print("INFORMASI & KEBIJAKAN TOKO:")
    print("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).")
    print("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.")
    cetak_garis_pemisah("=", 65)
    print()


def jalankan_satu_sesi_pelanggan(
    nomor_pelanggan: int,
    kode_barang: list[str],
    nama_barang: list[str],
    kategori_barang: list[str],
    harga_barang: list[int],
    jumlah_master: int,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
) -> int:
    """
    Fungsi Modular Sesi Pelanggan: menjalankan 1 transaksi utuh dan mengembalikan
    total tagihan bersih untuk diakumulasikan ke omset harian.
    """
    MAX_KERANJANG = 50
    # Buffer keranjang dibuat lokal sehingga otomatis ter-reset bersih tiap sesi baru
    keranjang_index_master: list[int] = []
    keranjang_kuantitas: list[int] = []
    keranjang_subtotal: list[int] = []

    waktu_transaksi = dapatkan_waktu_sistem()

    print(f">>> MEMULAI TRANSAKSI PELANGGAN KE-{nomor_pelanggan} <<<")
    print(f"Waktu Sistem : {waktu_transaksi}")
    cetak_garis_pemisah("-", 65)

    tampilkan_etalase(kode_barang, nama_barang, kategori_barang, harga_barang, jumlah_master)

    # Input item belanja pelanggan dengan fungsi predikat guarding
    tambah_barang_lagi = 1
    while tambah_barang_lagi == 1:
        if len(keranjang_index_master) >= MAX_KERANJANG:
            print(f">> [INFO]: Kapasitas keranjang sesi ini sudah penuh ({MAX_KERANJANG} item).")
            break

        # Guarding nomor barang menggunakan predikat is_pilihan_valid()
        while True:
            sukses, pilihan_nomor = baca_integer_stdin(
                f"Pilih Nomor Barang (1 - {jumlah_master}) : ",
                "Aliran input berakhir (EOF) saat memilih barang.",
            )
            if sukses and is_pilihan_valid(pilihan_nomor, jumlah_master):
                break
            print(f">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai {jumlah_master}.")

        # Guarding kuantitas menggunakan predikat is_kuantitas_valid()
        while True:
            sukses, kuantitas_beli = baca_integer_stdin(
                "Masukkan Jumlah Kuantitas Beli : ",
                "Aliran input berakhir (EOF) saat mengisi kuantitas.",
            )
            if sukses and is_kuantitas_valid(kuantitas_beli):
                break
            print(">> [PERINGATAN]: Kuantitas minimal 1 unit!")

        # Hitung subtotal lewat fungsi hitung_subtotal() lalu catat ke buffer keranjang
        index_terpilih = pilihan_nomor - 1
        subtotal_item = hitung_subtotal(harga_barang[index_terpilih], kuantitas_beli)

        keranjang_index_master.append(index_terpilih)
        keranjang_kuantitas.append(kuantitas_beli)
        keranjang_subtotal.append(subtotal_item)

        print(
            f">> Item berhasil ditambahkan: {kuantitas_beli} x Rp "
            f"{harga_barang[index_terpilih]} = Rp {subtotal_item}\n"
        )

        tambah_barang_lagi = baca_konfirmasi_biner(
            "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
            "Ketik 1 untuk tambah, atau 0 jika selesai.",
            "Aliran input berakhir (EOF) pada konfirmasi belanja.",
        )

    # Kalkulasi total tagihan sesi (baseline dosen tanpa diskon)
    total_belanja_kotor = sum(keranjang_subtotal)
    total_tagihan_bersih = total_belanja_kotor

    print(f"Total Belanja Kotor                             : Rp {total_belanja_kotor}")
    print(f"TOTAL TAGIHAN BERSIH                            : Rp {total_tagihan_bersih}")
    cetak_garis_pemisah("-", 65)

    # Pembayaran tunai & guarding uang kurang via is_uang_kurang()
    while True:
        sukses, uang_pembayaran = baca_integer_stdin(
            "Masukkan Uang Tunai Pembayaran (Rp) : ",
            "Aliran input berakhir (EOF) saat memasukkan pembayaran.",
        )
        if not sukses:
            print(">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!")
            continue
        if not is_uang_kurang(total_tagihan_bersih, uang_pembayaran):
            break
        selisih_kurang = total_tagihan_bersih - uang_pembayaran
        print(f">> [PERINGATAN]: Uang pembayaran kurang Rp {selisih_kurang}! Silakan bayar ulang.")

    uang_kembalian = hitung_kembalian(total_tagihan_bersih, uang_pembayaran)

    cetak_struk_transaksi(
        waktu_transaksi,
        nama_mahasiswa,
        npm_mahasiswa,
        nama_barang,
        harga_barang,
        keranjang_index_master,
        keranjang_kuantitas,
        keranjang_subtotal,
        total_belanja_kotor,
        total_tagihan_bersih,
        uang_pembayaran,
        uang_kembalian,
    )

    return total_tagihan_bersih


# ============================================================================
# FUNGSI UTAMA (MAIN ROUTINE - ORKESTRASI KASIR MODULAR VERSI 2a21)
# ============================================================================

def main() -> None:
    # ------------------------------------------------------------------------
    # 1. Template Identitas Wajib Aturan 12 (Header & Footer Watermarking)
    # ------------------------------------------------------------------------
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa = "Budi Santoso"
    npmMahasiswa = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram = "Versi 2a21"

    # ------------------------------------------------------------------------
    # 2. Inisialisasi Master Data Inventaris (4 Barang Acak Baseline 2a21)
    # ------------------------------------------------------------------------
    JUMLAH_MASTER = 4
    kode_barang = ["BRG05", "BRG08", "BRG17", "BRG02"]
    nama_barang = [
        "Gula Pasir Kristal 1 kg",
        "Susu UHT Cokelat 1 L",
        "Sabun Mandi Cair 450 ml",
        "Beras RojoLele Super 5 kg",
    ]
    kategori_barang = ["Sembako", "Minuman", "Perlengkapan", "Sembako"]
    harga_barang = [17500, 18000, 22000, 68000]

    # ------------------------------------------------------------------------
    # 3. Variabel Akumulator Sesi Kasir Harian
    # ------------------------------------------------------------------------
    total_pelanggan_dilayani = 0
    total_omset_harian = 0

    tampilkan_header_program(
        namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram
    )

    # ------------------------------------------------------------------------
    # 4. Perulangan Multi-Session Kasir (Emulasi do-while C++ di Python)
    # ------------------------------------------------------------------------
    while True:
        total_pelanggan_dilayani += 1
        total_omset_harian += jalankan_satu_sesi_pelanggan(
            total_pelanggan_dilayani,
            kode_barang,
            nama_barang,
            kategori_barang,
            harga_barang,
            JUMLAH_MASTER,
            namaMahasiswa,
            npmMahasiswa,
        )

        lanjut_sesi_kasir = baca_konfirmasi_biner(
            "[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ",
            "Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.",
            "Aliran input berakhir (EOF) pada konfirmasi sesi kasir.",
        )
        if lanjut_sesi_kasir == 0:
            break

    # ------------------------------------------------------------------------
    # 5. Laporan Rekapitulasi Shift Kasir & Footer Program
    # ------------------------------------------------------------------------
    cetak_garis_pemisah("=", 65)
    print("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR")
    cetak_garis_pemisah("=", 65)
    print(f"Waktu Penutupan Shift       : {dapatkan_waktu_sistem()}")
    print(f"Kasir Bertugas              : {namaMahasiswa} (NPM: {npmMahasiswa})")
    print(f"Jumlah Pelanggan Dilayani   : {total_pelanggan_dilayani} Transaksi")
    print(f"Total Omset Penjualan Bersih: Rp {total_omset_harian}")
    cetak_garis_pemisah("=", 65)

    tampilkan_footer_program(
        namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram
    )


# Entry point standar Python: memastikan main() hanya jalan saat file dieksekusi langsung
if __name__ == "__main__":
    main()


# ============================================================================
# FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
# ============================================================================
"""
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - Entry point `if __name__ == "__main__": main()` memanggil fungsi `main()`.
   - `main()` menginisialisasi template identitas Aturan 12 dan 4 item master
     baseline ('BRG05', 'BRG08', 'BRG17', 'BRG02').
   - `tampilkan_header_program()` mencetak identitas pengembang dan mahasiswa.
   - Loop `while True` (emulasi `do-while` C++) memanggil `jalankan_satu_sesi_pelanggan()`:
     * Keranjang di-reset lokal di tiap sesi agar bebas kebocoran data antar pelanggan.
     * `tampilkan_etalase()` mencetak katalog 5 kolom dengan f-string alignment.
     * Input nomor barang, kuantitas, dan pembayaran divalidasi secara terpusat oleh
       fungsi predikat `is_pilihan_valid()`, `is_kuantitas_valid()`, dan `is_uang_kurang()`.
     * `hitung_subtotal()` dan `hitung_kembalian()` menghitung nilai transaksi.
     * `cetak_struk_transaksi()` mencetak nota ritel lengkap; omset ditambahkan.
   - Saat kasir memilih `0`, laporan rekapitulasi shift dan footer dicetak.

2. CATATAN TEKNIS & DEEP-DIVE PUSTAKA / FITUR BARU:
   - Fungsi Predikat (`bool`) & Chained Comparison:
     Di Python, `bool` adalah subkelas dari `int` (`True == 1`, `False == 0`), namun
     untuk kejelasan logika bisnis wajib selalu mengembalikan literal `True`/`False`.
     Python mendukung ekspresi berantai `1 <= pilihan <= jumlah_master` yang lebih
     ringkas daripada `(pilihan >= 1 && pilihan <= jumlahMaster)` di C++.
   - `sys.stdin.readline()` vs `input()`:
     Fungsi `input()` bawaan melempar `EOFError` dan menyembunyikan detail karakter
     baris baru, sedangkan `sys.stdin.readline()` mengembalikan string kosong `""`
     saat EOF dan `"\n"` untuk baris kosong. Hal ini memudahkan emulasi `cin.eof()` C++
     sekaligus keluar aman dengan `sys.exit(1)` dan pesan ke `sys.stderr`.
   - Modul `re` (`re.fullmatch(r"[+-]?\\d+", teks)`):
     Di Python, `int("1_000")` valid karena underscore diizinkan sebagai pemisah digit.
     Dengan `re.fullmatch`, kita memastikan hanya digit integer murni (opsional +/-)
     yang diterima agar perilaku validasinya identik dengan `cin >> int` di C++.
   - F-String Alignment (`:<4`, `:>23`) vs `<iomanip>`:
     Berbeda dengan C++ yang menyimpan state `left`/`right` pada objek `cout`, format
     f-string Python bersifat lokal per ekspresi sehingga tidak mungkin "bocor" ke
     baris cetak berikutnya.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Menulis `true`/`false` huruf kecil (sintaks C++/Java): Di Python akan memicu
     `NameError`, karena yang benar adalah `True` dan `False` (PascalCase).
   - Memakai `int(teks)` tanpa `try-except` atau validasi regex: Jika pengguna
     mengetik huruf, Python langsung crash dengan `ValueError` alih-alih memberi
     peringatan dan meminta input ulang.
   - Menggunakan `print(f"... {x}")` tanpa `flush` saat prompt input manual atau
     meninggalkan `while True` tanpa cek EOF (`baris == ""`): Saat diuji lewat pipe/file
     yang terpotong, program bisa terjebak infinite loop tanpa keluar dengan `sys.exit(1)`.
"""
