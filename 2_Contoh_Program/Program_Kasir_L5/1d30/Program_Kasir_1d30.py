"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 1d30 (Sesi Kasir Berulang & Rekapitulasi Shift) - Edisi Python
Bahasa       : Python 3.12 (Dynamic Typing & Rapid Scripting)
Target UI    : CustomTkinter / PyQt / Flet (Aplikasi Desktop POS Cepat)
============================================================================

DESKRIPSI VERSI 1d30:
Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari transaksi
tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
   (pola 'while True: ... if lanjut_sesi != 1: break' sebagai padanan
   'do-while' C++) agar kasir minimal melayani 1 pelanggan sebelum ditanya
   apakah ingin lanjut ke pelanggan berikutnya.
2. Melakukan State Reset di awal setiap putaran sesi sehingga keranjang,
   subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
3. Menyediakan akumulator harian (total_pelanggan & total_pendapatan_kasir)
   di luar loop sesi untuk mencetak Laporan Rekapitulasi Tutup Shift.
4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
   tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.

STANDAR PENAMAAN INTERNASIONAL (PEP 8 STYLE GUIDE):
- Variabel lokal, parameter, dan fungsi pembantu : snake_case (mis. total_pelanggan)
- Konstanta tingkat modul / batas bisnis         : UPPER_SNAKE_CASE (mis. MAX_KERANJANG)
- Catatan penamaan template identitas Aturan 12:
  Variabel template identitas (nama_pengembang, nama_mahasiswa, npm_mahasiswa,
  kelas_mahasiswa, versi_program) mengikuti snake_case PEP 8 agar konsisten
  secara idiomatik di Python sambil tetap memenuhi kontrak identitas Aturan 12.

JEMBATAN PEMAHAMAN C++ KE PYTHON (ATURAN 13):
- Output terminal: print() di Python setara dengan cout << di C++ (dan
  sys.stdout.write() dipakai untuk prompt satu baris tanpa newline otomatis).
- Tipe data: Python bersifat dynamically typed sehingga variabel tidak perlu
  deklarasi tipe seperti int atau string di C++, cukup langsung diisi nilai.
- Simulasi do-while: C++ punya sintaks native 'do { ... } while (kondisi);',
  sedangkan Python TIDAK memiliki keyword do-while sehingga memakai pola
  'while True: ... if kondisi_berhenti: break'.
- Pembagian bulat: Di C++, 'total * 5 / 100' otomatis bulat (integer division).
  Di Python, operator '/' menghasilkan float, jadi wajib memakai '//'.
- Operator logika: '&&' dan '||' di C++ ditulis 'and' dan 'or' di Python.
- Paradigma Prosedural: Fungsi pembantu di file ini (mis. format_rupiah,
  cetak_struk) masih subprogram prosedural independen, bukan Method objek OOP.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
- Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
  (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang MAX_KERANJANG = 10.
- Atribut stok gudang dan ukuran/satuan kemasan sengaja dihilangkan agar
  dilengkapi mahasiswa menjadi 10 barang pilihan dengan akhiran NPM.
============================================================================
"""

import sys  # Pustaka sistem standar untuk akses langsung stdin/stdout & exit code (First-Intro 1d30)

# ============================================================================
# KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
# ============================================================================
JUMLAH_MASTER = 4
MAX_KERANJANG = 10

# Template identitas wajib Aturan 12 (silakan isi sesuai data mahasiswa)
nama_pengembang = "Rakhmat Dedi G"
nama_mahasiswa = "Budi Santoso"
npm_mahasiswa = "22081010099"
kelas_mahasiswa = "IF-26-PBO"
versi_program = "Versi 1d30"


# ============================================================================
# SUBPROGRAM PROSEDURAL PEMBANTU (NON-OOP)
# ============================================================================
def format_rupiah(nominal: int) -> str:
    """Memformat angka bulat menjadi string pemisah ribuan bertitik (mis. 97.850)."""
    # f-string '{nominal:,}' otomatis memberi koma ribuan ala US, lalu kita swap ke titik ala RI
    return f"{nominal:,}".replace(",", ".")


def baca_angka_aman(prompt: str) -> tuple[bool, int]:
    """
    Membaca bilangan bulat dari stdin secara defensif terhadap input non-angka dan EOF.
    Mengembalikan tuple (sukses, nilai) agar loop pemanggil bisa berhenti rapi saat EOF.
    """
    while True:
        # Pakai sys.stdout.write + flush agar prompt muncul persis sebelum input tanpa newline ekstra
        sys.stdout.write(prompt)
        sys.stdout.flush()

        # sys.stdin.readline() mengembalikan "" (string kosong) kalau aliran input sudah EOF
        baris = sys.stdin.readline()
        if baris == "":
            return False, 0

        teks = baris.strip()
        try:
            # Konversi string ke int; kalau user iseng ngetik huruf/desimal bakal lompat ke except
            return True, int(teks)
        except ValueError:
            print("[Peringatan]: Input harus berupa angka bulat yang valid!")


def konfirmasi_biner_aman(prompt: str, pesan_salah: str) -> tuple[bool, int]:
    """
    Meminta pilihan biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
    Mengembalikan (False, 0) apabila aliran input mencapai End-Of-File (EOF).
    """
    ok, hasil = baca_angka_aman(prompt)
    if not ok:
        return False, 0

    # Pengaman Menu (Menu Guarding) memakai hukum De Morgan: != 1 and != 0 (padanan != 1 && != 0 di C++)
    while hasil != 1 and hasil != 0:
        print(pesan_salah)
        ok, hasil = baca_angka_aman(prompt)
        if not ok:
            return False, 0

    return True, hasil


def tampilkan_header() -> None:
    """Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi."""
    print("======================================================================")
    print("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30")
    print(f"Versi Program : {versi_program}")
    print(f"Pengembang    : {nama_pengembang}")
    print(f"Programmer    : {nama_mahasiswa}")
    print(f"NPM           : {npm_mahasiswa}")
    print(f"Kelas         : {kelas_mahasiswa}")
    print("======================================================================")
    print()


def tampilkan_etalase(katalog: list[list[str]], harga: list[int], jumlah_item: int) -> None:
    """Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'."""
    print("DAFTAR PRODUK PILIHAN DI ETALASE:")
    print("----------------------------------------------------------------------")
    # Format specifier '<4', '<8', dst. di f-string adalah padanan dari left << setw(...) di C++
    print(f"{'No':<4}{'Kode':<8}{'Nama Produk':<24}{'Kategori':<20}Harga Satuan")
    print("----------------------------------------------------------------------")

    for i in range(jumlah_item):
        harga_fmt = f"Rp {format_rupiah(harga[i])}"
        print(
            f"{i + 1:<4}"
            f"{katalog[i][0]:<8}"
            f"{katalog[i][1]:<24}"
            f"{katalog[i][2]:<20}"
            f"{harga_fmt}"
        )

    print("----------------------------------------------------------------------")
    print(f"[Info]: {jumlah_item} Produk berhasil dimuat ke etalase.")
    print()


def cetak_struk(
    katalog: list[list[str]],
    harga: list[int],
    keranjang_pilihan: list[int],
    keranjang_qty: list[int],
    subtotal_item: list[int],
    jumlah_item_terpilih: int,
    total_kotor: int,
    diskon: int,
    total_akhir: int,
    uang_bayar: int,
    uang_kembalian: int,
    nomor_pelanggan: int,
) -> None:
    """Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian."""
    print("======================================================================")
    print("                     STRUK PEMBELIAN KONSUMEN")
    print("                       WARUNG MAKMUR JAYA")
    print(f"                    Kasir : {nama_pengembang}")
    print("======================================================================")
    print(f"{'No':<4}{'Nama Produk':<24}{'Harga Satuan':<16}{'Qty':<6}Subtotal")
    print("----------------------------------------------------------------------")

    for j in range(jumlah_item_terpilih):
        idx = keranjang_pilihan[j]
        harga_satuan_str = format_rupiah(harga[idx])
        subtotal_str = format_rupiah(subtotal_item[j])
        print(
            f"{j + 1:<4}"
            f"{katalog[idx][1]:<24}"
            f"Rp {harga_satuan_str:<13}"
            f"{keranjang_qty[j]:<6}"
            f"Rp {subtotal_str}"
        )

    print("----------------------------------------------------------------------")
    label_diskon = "Diskon Belanja (5%)" if diskon > 0 else "Diskon Belanja (0%)"
    print(f"{'Total Belanja Kotor':<28}: Rp {format_rupiah(total_kotor)}")
    print(f"{label_diskon:<28}: Rp {format_rupiah(diskon)}")
    print(f"{'Total Tagihan Akhir':<28}: Rp {format_rupiah(total_akhir)}")
    print("----------------------------------------------------------------------")
    print(f"{'Uang Tunai Diserahkan':<28}: Rp {format_rupiah(uang_bayar)}")
    print(f"{'Uang Kembalian':<28}: Rp {format_rupiah(uang_kembalian)}")
    print("======================================================================")
    print(f"[Info]: Transaksi Pelanggan ke-{nomor_pelanggan} berhasil diselesaikan.")
    print()


def tampilkan_rekap_dan_footer(total_pelanggan: int, total_pendapatan_kasir: int) -> None:
    """Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12."""
    print("======================================================================")
    print("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR")
    print("                         WARUNG MAKMUR JAYA")
    print(f"                    Penanggung Jawab : {nama_pengembang}")
    print("======================================================================")
    print(f"{'Jumlah Pelanggan Dilayani':<28}: {total_pelanggan} Transaksi")
    print(f"{'Total Omset / Pendapatan':<28}: Rp {format_rupiah(total_pendapatan_kasir)}")
    print(f"{'Status Operasional Kasir':<28}: SHIFT SELESAI (KASIR RESMI DITUTUP)")
    print("======================================================================")
    print()

    print("======================================================================")
    print("PROGRAM KASIR SELESAI DITUTUP")
    print("Rekapitulasi penjualan harian telah tersimpan dan diverifikasi.")
    print(f"Versi Program   : {versi_program}")
    print(f"Pengembang      : {nama_pengembang}")
    print(f"Dikerjakan oleh : {nama_mahasiswa} ({npm_mahasiswa}) - Kelas: {kelas_mahasiswa}")
    print("======================================================================")


# ============================================================================
# FUNGSI UTAMA (MAIN ENTRY POINT)
# ============================================================================
def main() -> None:
    # 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
    katalog_barang = [
        ["BRG11", "Sabun Mandi Antiseptik", "Perlengkapan Rumah"],
        ["BRG16", "Saus Sambal Pedas", "Bumbu Dapur"],
        ["BRG13", "Pasta Gigi Herbal", "Perlengkapan Rumah"],
        ["BRG10", "Biskuit Kelapa Gurih", "Makanan"],
    ]
    harga_barang = [5000, 8500, 14500, 9000]

    # 2. Akumulator Harian ditaruh DI LUAR loop sesi agar nilainya tidak ke-reset antar-pelanggan
    total_pelanggan = 0
    total_pendapatan_kasir = 0
    lanjut_sesi = 0
    eof_terdeteksi = False

    tampilkan_header()

    # 3. Siklus Sesi Multi-Pelanggan: Python tidak punya 'do-while', jadi pakai pola 'while True + break'
    while True:
        # State Reset: wajib bersihkan variabel transaksi di awal tiap sesi biar struk tidak bocor
        keranjang_pilihan = [0] * MAX_KERANJANG
        keranjang_qty = [0] * MAX_KERANJANG
        subtotal_item = [0] * MAX_KERANJANG
        jumlah_item_terpilih = 0
        lanjut_belanja = 1
        total_belanja_kotor = 0
        diskon_belanja = 0
        total_tagihan_akhir = 0
        uang_bayar = 0
        uang_kembalian = 0

        print("======================================================================")
        print(f"SESI TRANSAKSI KASIR - PELANGGAN KE-{total_pelanggan + 1}")
        print("======================================================================")

        tampilkan_etalase(katalog_barang, harga_barang, JUMLAH_MASTER)

        # Input keranjang dinamis dengan pengaman menu 1/0 & batas buffer list
        print("--- INPUT TRANSAKSI PEMBELIAN ---")
        while lanjut_belanja == 1 and jumlah_item_terpilih < MAX_KERANJANG:
            ok, pilihan_menu = baca_angka_aman("Pilih Nomor Barang (1-4) : ")
            if not ok:
                eof_terdeteksi = True
                break

            if pilihan_menu < 1 or pilihan_menu > JUMLAH_MASTER:
                print(f"[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai {JUMLAH_MASTER}.\n")
                continue

            idx = pilihan_menu - 1
            qty_input = 0
            while qty_input <= 0:
                ok, qty_input = baca_angka_aman(f"Jumlah Beli {katalog_barang[idx][1]} : ")
                if not ok:
                    eof_terdeteksi = True
                    break
                if qty_input <= 0:
                    print("[Peringatan]: Kuantitas harus minimal 1!")
            if eof_terdeteksi:
                break

            keranjang_pilihan[jumlah_item_terpilih] = idx
            keranjang_qty[jumlah_item_terpilih] = qty_input
            jumlah_item_terpilih += 1

            if jumlah_item_terpilih < MAX_KERANJANG:
                ok, lanjut_belanja = konfirmasi_biner_aman(
                    "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ",
                    "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai.",
                )
                if not ok:
                    eof_terdeteksi = True
                    break
                print()
            else:
                print(f"[Info]: Kapasitas maksimum keranjang ({MAX_KERANJANG} item) tercapai.\n")
                lanjut_belanja = 0

        if eof_terdeteksi or jumlah_item_terpilih == 0:
            break

        # Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
        for j in range(jumlah_item_terpilih):
            idx = keranjang_pilihan[j]
            subtotal_item[j] = harga_barang[idx] * keranjang_qty[j]
            total_belanja_kotor += subtotal_item[j]

        if total_belanja_kotor >= 100000:
            # Pakai '//' (integer division) agar tetap bulat persis seperti pembagian int di C++
            diskon_belanja = total_belanja_kotor * 5 // 100
        total_tagihan_akhir = total_belanja_kotor - diskon_belanja

        # Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
        print("======================================================================")
        label_potongan = "Potongan Diskon (5%)" if diskon_belanja > 0 else "Potongan Diskon (0%)"
        print(f"{'Total Tagihan Kotor':<22}: Rp {format_rupiah(total_belanja_kotor)}")
        print(f"{label_potongan:<22}: Rp {format_rupiah(diskon_belanja)}")
        print(f"{'Total Tagihan Akhir':<22}: Rp {format_rupiah(total_tagihan_akhir)}")
        print("======================================================================")

        ok, uang_bayar = baca_angka_aman("Masukkan Uang Tunai   : Rp ")
        if not ok:
            break

        while uang_bayar < total_tagihan_akhir:
            uang_kurang = total_tagihan_akhir - uang_bayar
            print(
                f"[Peringatan]: Uang pembayaran kurang Rp {format_rupiah(uang_kurang)}! "
                f"Total tagihan: Rp {format_rupiah(total_tagihan_akhir)}"
            )
            ok, uang_bayar = baca_angka_aman("Silakan masukkan nominal uang yang mencukupi: Rp ")
            if not ok:
                eof_terdeteksi = True
                break
        if eof_terdeteksi:
            break

        uang_kembalian = uang_bayar - total_tagihan_akhir
        print()

        # Cetak struk & akumulasikan ke laporan harian
        total_pelanggan += 1
        total_pendapatan_kasir += total_tagihan_akhir
        cetak_struk(
            katalog_barang,
            harga_barang,
            keranjang_pilihan,
            keranjang_qty,
            subtotal_item,
            jumlah_item_terpilih,
            total_belanja_kotor,
            diskon_belanja,
            total_tagihan_akhir,
            uang_bayar,
            uang_kembalian,
            total_pelanggan,
        )

        # Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
        print("----------------------------------------------------------------------")
        ok, lanjut_sesi = konfirmasi_biner_aman(
            "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
            "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!",
        )
        if not ok:
            break
        print()

        # Uji kondisi akhir (ekivalen baris '} while (lanjutSesi == 1);' di C++)
        if lanjut_sesi != 1:
            break

    tampilkan_rekap_dan_footer(total_pelanggan, total_pendapatan_kasir)


if __name__ == "__main__":
    main()

"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
     -> [Cetak Header Identitas Aturan 12]
     -> WHILE True (Simulasi DO-WHILE):
          [State Reset Variabel Sesi]
          -> [Tampilkan Etalase via 'for']
          -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
          -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
          -> [Validasi Pembayaran Kurang via 'while']
          -> [Cetak Struk & Akumulasi total_pelanggan / total_pendapatan_kasir]
          -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
          -> [IF lanjut_sesi != 1: break]
     -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
     -> [SELESAI]

2. CATATAN TEKNIS & PEMBEDA ANTAR BAHASA (ATURAN 13 & 21):
   - Mengapa Python Tidak Punya 'do-while'?:
     Guido van Rossum (pencipta Python) sengaja tidak menambahkan sintaks
     'do-while' karena konstruksi 'while True:' yang diakhiri 'if not kondisi: break'
     sudah cukup ekspresif, jelas terbaca, dan menghindari keyword tambahan.
     Ini berbeda dengan C++ / Java / C# / JS / TS / PHP / Kotlin / Dart yang
     memiliki blok 'do { ... } while (kondisi);' secara native.
   - Pustaka 'sys' (sys.stdin.readline() & sys.stdout.flush()):
     Berbeda dengan input(prompt) biasa yang melempar EOFError dan kadang
     mengalami buffering saat dijalankan via pipe otomatis, sys.stdin.readline()
     mengembalikan string kosong "" secara bersih saat EOF tercapai dan
     sys.stdout.flush() memastikan prompt langsung tampil di terminal.
   - Operator '//' vs '/' di Python 3:
     Di C++, membagi dua integer (total * 5 / 100) tetap menghasilkan integer.
     Di Python 3, '/' selalu menghasilkan float (mis. 5150.0). Memakai '//'
     menjaga hasil tetap integer murni tanpa '.0' di belakang angka.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Lupa menulis kondisi 'if lanjut_sesi != 1: break' di akhir loop
     'while True:', yang mengakibatkan aplikasi kasir terjebak infinite loop.
   - Menaruh 'total_pelanggan = 0' di dalam loop 'while True:', sehingga jumlah
     transaksi tidak pernah terakumulasi (selalu kembali ke 1 setiap sesi).
   - Memakai operator 'or' alih-alih 'and' pada pengaman menu:
     'while lanjut_sesi != 1 or lanjut_sesi != 0:' selalu bernilai True karena
     tidak ada angka yang bisa sekaligus sama dengan 1 dan 0 (Hukum De Morgan).
   - Menggunakan '/' untuk menghitung diskon 5%, sehingga format_rupiah()
     mencetak '5.150.0' atau gagal saat operasi integer lanjutan.
   - Tidak menangani EOF pada readline()/input(), sehingga skrip crash dengan
     EOFError ketika diuji memakai redirect stdin (< input.txt).
============================================================================
"""
