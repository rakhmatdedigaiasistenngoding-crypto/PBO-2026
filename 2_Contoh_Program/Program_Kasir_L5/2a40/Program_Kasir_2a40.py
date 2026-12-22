"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 2a40 (Manajemen Stok Dinamis di RAM, is_stok_cukup, & Clean Main) - Edisi Python
Bahasa       : Python 3.12 (Keterbacaan Tinggi, Rapid Prototyping, & Otomasi POS)
Target UI    : CustomTkinter / PyQt / Flet (Aplikasi Desktop POS Modern)
============================================================================

DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
Versi 2a40 melengkapi arsitektur Clean Main dari Versi 2a30 dengan mekanisme
manajemen stok dinamis di memori kerja (RAM) sebelum melangkah ke operasi
berkas permanen (Seri 2b) dan paradigma OOP murni (Seri 3a):
1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
   Menambahkan list paralel `stok_barang` di memori utama yang nilainya
   berkurang secara real-time setelah setiap transaksi dinyatakan lunas.
2. Defensive Stock Guarding via Predikat `is_stok_cukup(...)`:
   Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
   sebelum barang diizinkan masuk ke buffer keranjang belanja.
3. Two-Phase Commit via `kurangi_stok_master(...)`:
   Validasi stok dilakukan saat pilih barang (check phase), sedangkan mutasi
   pengurangan list stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
4. Audit Sisa Stok Akhir Shift:
   Prosedur `cetak_laporan_rekapitulasi(...)` kini menampilkan sisa stok seluruh
   produk master serta menandai item dengan stok kritis (<= 10 unit).
5. Clean Main Architecture (<= 35 Baris):
   Fungsi `main()` tetap ringkas sebagai konduktor orkestrasi tingkat tinggi,
   masih murni prosedural/modular (BELUM memakai OOP/Object).

NAMING CONVENTIONS (STANDAR PENAMAAN INTERNASIONAL - ATURAN 4.3 & 12):
- Mengacu pada PEP 8 (Python Enhancement Proposal 8), nama fungsi dan variabel
  lokal wajib menggunakan gaya `snake_case` (contoh: `is_stok_cukup`,
  `layani_transaksi_pelanggan`), sedangkan konstanta menggunakan `UPPER_SNAKE_CASE`
  (contoh: `BATAS_STOK_KRITIS`).
- Catatan Kompromi Aturan 12 vs PEP 8: Lima konstanta template identitas
  (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
  sengaja memakai gaya `camelCase` agar identik dengan template lintas bahasa pada
  Aturan 12 sehingga mahasiswa mudah mengenali dan mengisinya.

KOMPARASI SINTAKS PYTHON VS C++ (ATURAN 13):
- Output Terminal: `print()` + f-string di Python adalah padanan dari `cout <<`
  dan `<iomanip>` (`setw`, `left`, `right`) di C++.
- Tipe Data Dinamis vs Statis: Python bertipe dinamis (tidak wajib menulis `int`
  atau `string` saat deklarasi variabel), namun kita memakai Type Hints PEP 484
  (`-> int`, `-> bool`) agar kontrak fungsi sejelas C++.
- Mutasi Array/List di RAM: Berbeda dengan C++ yang mengirim pointer array
  (`int stok[]`), Python meneruskan referensi objek `list`, sehingga perubahan
  `stok_master[idx] -= ...` di dalam fungsi langsung memutasi list di `main()`.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Contoh program acuan dosen ini sengaja hanya memuat:
- 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
- Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
  tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
============================================================================
"""

import sys  # First-Intro: modul sistem untuk akses stderr & sys.exit(1) saat error fatal

# ============================================================================
# IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
# ============================================================================
namaPengembang = "Rakhmat Dedi G"
namaMahasiswa  = "Budi Santoso"
npmMahasiswa   = "22081010099"
kelasMahasiswa = "IF-26-PBO"
versiProgram   = "Versi 2a40"

# First-Intro: Konstanta batas ambang stok kritis untuk audit akhir shift (Safety Stock)
BATAS_STOK_KRITIS = 10

# ============================================================================
# BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (NONE PROCEDURES)
# ============================================================================


def cetak_garis_pemisah(karakter: str = "=", panjang: int = 80) -> None:
    """Mencetak garis pembatas horizontal sepanjang n kolom (padanan loop cout di C++)."""
    print(karakter * panjang)


def tampilkan_header_program() -> None:
    """Menampilkan spanduk toko dan identitas lengkap (Aturan 12) di awal sesi."""
    cetak_garis_pemisah("=", 80)
    print("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    print("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetak_garis_pemisah("=", 80)
    print(f"MODUL PEMBELAJARAN : {versiProgram} (Manajemen Stok Dinamis di RAM & Clean Main)")
    print(f"PENGEMBANG BASELINE: {namaPengembang}")
    print(f"IDENTITAS KASIR    : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}")
    print("STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM")
    cetak_garis_pemisah("-", 80)


def tampilkan_footer_program() -> None:
    """Menampilkan penutup shift operasional dan watermark identitas di akhir layar."""
    cetak_garis_pemisah("=", 80)
    print("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP")
    print("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!")
    cetak_garis_pemisah("=", 80)
    print(f"Pengembang : {namaPengembang} ({versiProgram})")
    print(f"Mahasiswa  : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}")
    print("Status     : Shift Kasir Selesai & Database Buffer Dikosongkan")
    cetak_garis_pemisah("=", 80)


def tampilkan_etalase(
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    stok: list[int],
    jumlah_master: int,
) -> None:
    """Menampilkan katalog master produk 6 kolom lengkap dengan sisa stok real-time di RAM."""
    print()
    cetak_garis_pemisah("-", 80)
    print("                      KATALOG ETALASE PRODUK TOKO AKTIF")
    cetak_garis_pemisah("-", 80)
    # Format f-string `<` dan `>` menggantikan `left << setw(...)` dan `right << setw(...)` di C++
    print(f"{'No':<4}{'Kode':<9}{'Nama Produk':<29}{'Kategori':<20}{'Stok':>6}{'Harga (Rp)':>12}")
    cetak_garis_pemisah("-", 80)

    for i in range(jumlah_master):
        print(f"{i + 1:<4}{kode[i]:<9}{nama[i]:<29}{kategori[i]:<20}{stok[i]:>6}{harga[i]:>12}")
    cetak_garis_pemisah("-", 80)


# ============================================================================
# BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
# ============================================================================


def hitung_subtotal(harga: int, kuantitas: int) -> int:
    """Mengembalikan hasil perkalian harga satuan dengan kuantitas beli."""
    return harga * kuantitas


def hitung_kembalian(total_tagihan: int, uang_bayar: int) -> int:
    """Mengembalikan selisih uang bayar tunai dengan total tagihan belanja."""
    return uang_bayar - total_tagihan


def dapatkan_waktu_sistem() -> str:
    """Mengembalikan stempel waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss)."""
    return "16-11-2026 10:30:00"


def kurangi_stok_master(
    stok_master: list[int],
    keranjang_indeks: list[int],
    keranjang_qty: list[int],
    jumlah_item: int,
) -> None:
    """
    First-Intro: Memutasi list stok master di RAM secara in-place setelah pembayaran lunas.
    Karena `list` di Python bersifat mutable object reference (mirip pointer array C++),
    perubahan elemen di dalam fungsi ini langsung memperbarui `stok_barang` di `main()`.
    """
    for i in range(jumlah_item):
        idx = keranjang_indeks[i]
        stok_master[idx] -= keranjang_qty[i]


# ============================================================================
# BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
# ============================================================================


def is_pilihan_valid(pilihan: int, jumlah_master: int) -> bool:
    """Mengecek apakah nomor pilihan produk berada pada rentang etalase (1..jumlah_master)."""
    return 1 <= pilihan <= jumlah_master


def is_kuantitas_valid(kuantitas: int) -> bool:
    """Mengecek apakah kuantitas beli bernilai bilangan bulat positif (> 0)."""
    return kuantitas > 0


def is_stok_cukup(stok_tersedia: int, kuantitas_beli: int) -> bool:
    """First-Intro: Predikat overselling guard agar jumlah beli tidak melampaui stok RAM."""
    return kuantitas_beli <= stok_tersedia


def is_uang_kurang(total_tagihan: int, uang_bayar: int) -> bool:
    """Mengecek apakah uang tunai pembayaran konsumen masih lebih kecil dari tagihan."""
    return uang_bayar < total_tagihan


def is_konfirmasi_valid(pilihan: int) -> bool:
    """Mengecek apakah masukan opsi biner bernilai 1 (Ya) atau 0 (Tidak / Tutup)."""
    return pilihan in (0, 1)


def baca_angka_aman(prompt: str) -> tuple[bool, int, bool]:
    """
    First-Intro: Penjaga input terminal kebal huruf & EOF (padanan `cin >>` + `numeric_limits` C++).
    Mengembalikan tuple `(berhasil, nilai_angka, is_eof)` agar loop tidak crash atau hang.
    """
    try:
        raw = input(prompt).strip()
    except EOFError:  # First-Intro: tangkap akhir stream input (EOF) saat pipa/berkas habis
        return False, 0, True

    try:
        return True, int(raw), False
    except ValueError:
        return False, -1, False


# ============================================================================
# BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
# ============================================================================


def cetak_laporan_rekapitulasi(
    total_pelanggan: int,
    total_omset: int,
    waktu_tutup: str,
    kode: list[str],
    nama: list[str],
    stok: list[int],
    jumlah_master: int,
) -> None:
    """Mencetak omset harian, rata-rata transaksi, dan audit sisa stok seluruh produk di RAM."""
    print()
    cetak_garis_pemisah("=", 80)
    print("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR")
    print("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT")
    cetak_garis_pemisah("=", 80)
    print(f"{'Waktu Penutupan Kasir':<35}: {waktu_tutup} WIB")
    print(f"{'Operator Kasir Bertugas':<35}: {namaMahasiswa} (Kasir Shift Pagi)")
    print(f"{'Total Pelanggan Dilayani':<35}: {total_pelanggan} Orang")
    print(f"{'Total Omset Penjualan Bersih':<35}: Rp {total_omset}")
    cetak_garis_pemisah("-", 80)
    if total_pelanggan > 0:
        rata_rata = total_omset // total_pelanggan  # Pembagian bulat (`//`) setara pembagian int di C++
        print(f"{'Rata-rata Transaksi / Pelanggan':<35}: Rp {rata_rata}")
    else:
        print(f"{'Rata-rata Transaksi / Pelanggan':<35}: Rp 0")
    print(f"{'Status Kas Laci Transaksi':<35}: BALANCE / COCOK SESUAI SISTEM")
    cetak_garis_pemisah("-", 80)
    print("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:")
    for i in range(jumlah_master):
        status_kritis = " [STATUS: STOK KRITIS!]" if stok[i] <= BATAS_STOK_KRITIS else ""
        print(f"- {kode[i]}: {nama[i]:<27}: Sisa {stok[i]} unit{status_kritis}")
    cetak_garis_pemisah("=", 80)


# ============================================================================
# BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
# ============================================================================


def layani_transaksi_pelanggan(
    no_pelanggan: int,
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    stok: list[int],
    jumlah_master: int,
) -> int:
    """
    Mengelola satu siklus transaksi konsumen dengan pola Two-Phase Commit di RAM:
    1. Menampilkan etalase real-time beserta sisa stok terkini.
    2. Memvalidasi nomor barang, kuantitas > 0, serta kecukupan stok via is_stok_cukup().
    3. Menyimpan item ke buffer keranjang lokal (otomatis ter-reset per sesi).
    4. Memvalidasi pembayaran tunai via is_uang_kurang().
    5. Memutasi list stok master secara in-place via kurangi_stok_master() setelah lunas.
    6. Mencetak struk belanja resmi dan mengembalikan total tagihan sesi ke main().
    """
    print()
    cetak_garis_pemisah("=", 80)
    print(f"                   PELAYANAN TRANSAKSI KONSUMEN #{no_pelanggan}")
    cetak_garis_pemisah("=", 80)

    # Buffer keranjang lokal: otomatis dialokasikan ulang & bersih untuk setiap pelanggan
    KAPASITAS_KERANJANG = 10
    keranjang_indeks: list[int] = []
    keranjang_qty: list[int] = []
    keranjang_subtotal: list[int] = []
    tambah_barang_lagi = 1

    while tambah_barang_lagi == 1:
        tampilkan_etalase(kode, nama, kategori, harga, stok, jumlah_master)

        pilihan_nomor = 0
        kuantitas_beli = 0
        idx = -1
        stok_tersedia = 0

        # Pilih barang dengan guarding nomor etalase & cek apakah stok tersedia masih ada
        while True:
            while True:
                ok, pilihan_nomor, is_eof = baca_angka_aman(f"Pilih Nomor Barang (1 - {jumlah_master}): ")
                if not ok and is_eof:
                    return 0
                if is_pilihan_valid(pilihan_nomor, jumlah_master):
                    break
                print("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.")

            idx = pilihan_nomor - 1
            # Hitung total unit barang yang sama yang sudah masuk di keranjang sesi ini
            qty_di_keranjang = sum(
                keranjang_qty[i] for i in range(len(keranjang_indeks)) if keranjang_indeks[i] == idx
            )
            stok_tersedia = stok[idx] - qty_di_keranjang
            if stok_tersedia <= 0:
                print("[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.")
                continue
            break

        # Input kuantitas dengan double guarding: harus > 0 DAN tidak melebihi stok tersedia
        while True:
            ok, kuantitas_beli, is_eof = baca_angka_aman("Masukkan Kuantitas Pembelian (unit > 0): ")
            if not ok and is_eof:
                return 0
            if not is_kuantitas_valid(kuantitas_beli):
                print("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.")
                continue
            if not is_stok_cukup(stok_tersedia, kuantitas_beli):
                print(
                    f"[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: "
                    f"{stok_tersedia} unit. Silakan ulangi."
                )
                continue
            break

        # Catat ke keranjang lokal (Check Phase selesai; stok master belum dikurangi sebelum lunas!)
        subtotal = hitung_subtotal(harga[idx], kuantitas_beli)
        keranjang_indeks.append(idx)
        keranjang_qty.append(kuantitas_beli)
        keranjang_subtotal.append(subtotal)

        print(f">> {nama[idx]} ({kuantitas_beli} unit) berhasil ditambahkan ke keranjang.")

        if len(keranjang_indeks) < KAPASITAS_KERANJANG:
            while True:
                ok, tambah_barang_lagi, is_eof = baca_angka_aman(
                    "\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): "
                )
                if not ok and is_eof:
                    tambah_barang_lagi = 0
                    break
                if is_konfirmasi_valid(tambah_barang_lagi):
                    break
                print("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).")
        else:
            print("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).")
            tambah_barang_lagi = 0

    total_tagihan_bersih = sum(keranjang_subtotal)

    print()
    cetak_garis_pemisah("-", 80)
    print(f"TOTAL TAGIHAN BELANJA PELANGGAN #{no_pelanggan} : Rp {total_tagihan_bersih}")
    cetak_garis_pemisah("-", 80)

    # Proses pembayaran tunai dengan guarding uang kurang
    uang_bayar = 0
    while True:
        ok, uang_bayar, is_eof = baca_angka_aman("Masukkan Nominal Uang Bayar Tunai (Rp): ")
        if not ok:
            if is_eof:
                return 0
            uang_bayar = 0
        if not is_uang_kurang(total_tagihan_bersih, uang_bayar):
            break
        selisih_kurang = total_tagihan_bersih - uang_bayar
        print(f"[PERINGATAN] Uang pembayaran kurang sebesar Rp {selisih_kurang}! Transaksi belum dapat diselesaikan.")

    # Commit Phase: pembayaran sah & lunas -> mutasi stok master toko di memori RAM!
    kurangi_stok_master(stok, keranjang_indeks, keranjang_qty, len(keranjang_indeks))

    uang_kembalian = hitung_kembalian(total_tagihan_bersih, uang_bayar)
    waktu_transaksi = dapatkan_waktu_sistem()

    # Cetak nota struk belanja (f-string `:03d` padanan `setw(3) << setfill('0')` di C++, tanpa bocor state!)
    print()
    cetak_garis_pemisah("=", 80)
    print("                    STRUK BELANJA WARUNG MAKMUR JAYA")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    print("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetak_garis_pemisah("-", 80)
    print(f"{'No. Transaksi':<20}: TRX-{waktu_transaksi[:2]}{waktu_transaksi[3:5]}-{no_pelanggan:03d}")
    print(f"{'Waktu Transaksi':<20}: {waktu_transaksi} WIB")
    print(f"{'Kasir Melayani':<20}: {namaMahasiswa} (Shift Pagi)")
    cetak_garis_pemisah("-", 80)
    print(f"{'No':<4}{'Nama Barang':<38}{'Qty':<8}{'Harga (Rp)':<14}{'Subtotal (Rp)':>14}")
    cetak_garis_pemisah("-", 80)

    for i in range(len(keranjang_indeks)):
        idx = keranjang_indeks[i]
        print(f"{i + 1:<4}{nama[idx]:<38}{keranjang_qty[i]:<8}{harga[idx]:<14}{keranjang_subtotal[i]:>14}")

    cetak_garis_pemisah("-", 80)
    print(f"{'TOTAL TAGIHAN BERSIH':<64}{total_tagihan_bersih:>14}")
    print(f"{'UANG BAYAR TUNAI':<64}{uang_bayar:>14}")
    print(f"{'UANG KEMBALIAN':<64}{uang_kembalian:>14}")
    cetak_garis_pemisah("=", 80)
    print("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:")
    print("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).")
    print("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.")
    print("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.")
    cetak_garis_pemisah("=", 80)

    return total_tagihan_bersih


# ============================================================================
# BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
# ============================================================================


def main() -> None:
    JUMLAH_MASTER = 4
    kode_barang = ["BRG04", "BRG19", "BRG10", "BRG13"]
    nama_barang = ["Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g"]
    kategori_barang = ["Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji"]
    harga_barang = [28500, 13000, 27000, 3500]
    stok_barang = [15, 30, 12, 85]  # First-Intro: array stok dinamis di RAM
    total_pelanggan_dilayani, total_omset_harian, lanjut_sesi_kasir = 0, 0, 1

    tampilkan_header_program()
    while lanjut_sesi_kasir == 1:
        total_pelanggan_dilayani += 1
        total_omset_harian += layani_transaksi_pelanggan(
            total_pelanggan_dilayani, kode_barang, nama_barang, kategori_barang, harga_barang, stok_barang, JUMLAH_MASTER
        )
        while True:
            ok, lanjut_sesi_kasir, is_eof = baca_angka_aman("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
            if not ok and is_eof:
                lanjut_sesi_kasir = 0
                break
            if is_konfirmasi_valid(lanjut_sesi_kasir):
                break
            print("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).")

    cetak_laporan_rekapitulasi(total_pelanggan_dilayani, total_omset_harian, dapatkan_waktu_sistem(), kode_barang, nama_barang, stok_barang, JUMLAH_MASTER)
    tampilkan_footer_program()


if __name__ == "__main__":
    try:
        main()
    except Exception as err:
        print(f"[FATAL ERROR] Kegagalan sistem tidak terduga: {err}", file=sys.stderr)
        sys.exit(1)

# ============================================================================
# FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
# ============================================================================
"""
1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
   [Titik Masuk: if __name__ == "__main__": main()]
         │
         ├──> Inisialisasi 4 Produk Master & stok_barang[] di Memori RAM
         ├──> tampilkan_header_program() (Cetak identitas Aturan 12)
         │
         └──> [PERULANGAN MULTI-SESI KASIR (while lanjut_sesi_kasir == 1)]:
                   │
                   ├──> total_pelanggan_dilayani += 1
                   ├──> layani_transaksi_pelanggan(..., stok_barang, JUMLAH_MASTER)
                   │         ├──> tampilkan_etalase() -> Tampilkan sisa stok real-time
                   │         ├──> Validasi pilihan + kuantitas > 0 + is_stok_cukup()
                   │         ├──> Simpan ke buffer keranjang lokal (Check Phase)
                   │         ├──> Validasi bayar tunai via is_uang_kurang()
                   │         ├──> kurangi_stok_master() -> Mutasi stok di RAM (Commit Phase)
                   │         ├──> Cetak struk dengan padding nomor :03d
                   │         └──> RETURN total_tagihan_bersih ke main()
                   │
                   ├──> total_omset_harian += tagihan_sesi
                   └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
         │
         ├──> cetak_laporan_rekapitulasi(..., stok_barang, ...) -> Audit stok akhir shift
         ├──> tampilkan_footer_program()
         └──> [Selesai: exit 0 / sys.exit(1) bila error fatal]

2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE):
   - Referensi Objek Mutable (`list[int]`) di Python vs Pointer Array di C++:
     Di C++, mengirim array `stokBarang` ke fungsi sebenarnya meneruskan alamat
     memori elemen pertama (pointer decay). Di Python, setiap variabel menyimpan
     referensi ke objek di heap. Karena `list` bersifat mutable, operasi
     `stok_master[idx] -= keranjang_qty[i]` di dalam `kurangi_stok_master()`
     langsung mengubah isi objek list `stok_barang` milik `main()` tanpa perlu
     kata kunci `global` atau `return`.
   - Two-Phase Commit in RAM:
     Stok tidak langsung dipotong saat barang masuk keranjang (Check Phase),
     melainkan dikurangi setelah pembayaran dinyatakan lunas (Commit Phase).
     Jika terjadi EOF atau pembatalan di tengah transaksi, stok fisik RAM aman.
   - Penanganan `EOFError` & `ValueError` pada `baca_angka_aman()`:
     Menggantikan kombinasi `cin.clear()` + `cin.ignore(numeric_limits<streamsize>::max(), '\n')`
     di C++. `int(raw)` mem-parsing bilangan bulat bertanda (termasuk negatif)
     sehingga input huruf/kosong tertangkap rapi oleh `except ValueError`, dan
     pipa input yang habis tertangkap oleh `except EOFError`.
   - Format Padding Lokal f-string (`:03d`) vs Stateful `setfill('0')` C++:
     Di C++, `setfill('0')` menempel permanen pada `cout` sehingga harus di-reset
     ke `setfill(' ')`. Di Python, spesifikasi `:03d` hanya berlaku lokal pada
     ekspresi f-string tersebut, jadi lebih aman dari kebocoran format antar sesi.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Mengganti `stok_master[idx] -= qty` dengan `stok_master = [...]` (Rebinding):
     Mengubah elemen per indeks memutasi list asli di RAM, sedangkan mengisi ulang
     variabel parameter (`stok_master = ...`) hanya memutus ikatan referensi lokal
     dan membuat stok di `main()` tidak pernah berkurang!
   - Mengurangi stok sebelum pembayaran lunas:
     Membuat data stok di RAM rusak apabila pelanggan gagal membayar atau terjadi EOF.
   - Menggunakan `.isdigit()` secara mentah untuk pembayaran:
     `"-5000".isdigit()` bernilai `False` di Python, padahal `int("-5000")` valid
     sebagai angka negatif yang seharusnya memicu peringatan uang kurang secara konsisten.
   - Lupa menangkap `EOFError` saat memanggil `input()`:
     Jika skrip diuji dengan pipa stdin terpotong, program akan crash dengan
     traceback `EOFError: EOF when reading a line`.
"""
