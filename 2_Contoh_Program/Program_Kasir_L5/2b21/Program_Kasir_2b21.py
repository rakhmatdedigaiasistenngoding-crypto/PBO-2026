"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 2b21 (PYTHON 3.12)
============================================================================
Deskripsi Program:
Program Kasir Retail Modular dengan Arsitektur Persistensi Ganda (Dual
Persistence Architecture) berbasis Paradigma Prosedural Modular + List
Paralel (BELUM menggunakan Class OOP).

Pembaruan Utama dari Versi 2b20 ke Versi 2b21:
1. Ekspor Nota Digital Mandiri (.txt) / Single Digital Invoice File:
   Selain melakukan append log transaksi ke 'riwayat_transaksi.csv', setiap
   transaksi lunas kini otomatis diekspor menjadi berkas nota resmi tunggal
   bernama 'struk_TRX261117-00N.txt' (zero-padding 3 digit).
2. Penamaan Berkas Dinamis (Dynamic Filename Generation):
   Menggunakan Python f-string format specifier ':03d' yang ringkas dan aman
   (sebagai padanan std::ostringstream + std::setfill('0') + std::setw(3)
   pada C++), tanpa risiko kebocoran manipulator stream global.
3. Mode Truncate ("w") & EOL Konsisten (newline="\\n"):
   Memastikan berkas struk baru selalu bersih (menimpa file lama jika ada)
   dan selalu memakai akhiran baris LF ('\\n') murni lintas OS, identik
   byte-for-byte dengan C++ (ios::trunc | ios::binary).
4. Missing Code Method (Aturan 9):
   Contoh baseline dosen hanya memuat 4 produk acak dari katalog_master.csv
   (BRG08, BRG17, BRG01, BRG20) tanpa atribut satuan.
5. Arsitektur Clean Main (<= 35 baris non-komentar):
   Fungsi main() tetap ringkas dan hanya mengorkestrasi alur tingkat tinggi.

Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
- File Name : Program_Kasir_2b21.py (sesuai konvensi penamaan modul kasus proyek)
- Functions : snake_case (contoh: ekspor_struk_ke_berkas, buat_nama_berkas_struk)
- Constants : UPPER_SNAKE_CASE (contoh: KAPASITAS_MAX, MAX_KERANJANG)
- Variables : snake_case (contoh: total_pelanggan, total_omset, nama_berkas)
Standar ini merujuk pada pedoman resmi Python PEP 8 (Style Guide for Python Code).

Kompromi Penamaan Konstanta Identitas Template (Aturan 12 vs Aturan 4.3):
Secara murni menurut PEP 8, konstanta global menggunakan UPPER_SNAKE_CASE.
Namun khusus 5 variabel template identitas Aturan 12 (namaPengembang,
namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram), penamaan camelCase
dipertahankan agar seragam lintas bahasa dan langsung dikenali mahasiswa.

Komparasi Paradigma dengan C++ (Aturan 13):
Di Python kita memakai fungsi prosedural biasa (`def ...`) dan `list` dinamis
sebagai padanan array statis `string[]`/`int[]` di C++. Python bertipe
dinamis (*dynamically typed*), sedangkan C++ mewajibkan deklarasi tipe data
eksplisit di awal (*statically typed*). Untuk output ke layar, `print()`
adalah padanan langsung dari `cout <<` di C++.
============================================================================
"""

import os   # Pustaka standar OS untuk mengecek keberadaan berkas secara aman (os.path.exists)
import sys  # Pustaka sistem untuk membaca stdin baris demi baris & keluar dengan exit code (sys.exit)

# ============================================================================
# IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
# ============================================================================
namaPengembang = "Rakhmat Dedi G"
namaMahasiswa = "Budi Santoso"
npmMahasiswa = "22081010099"
kelasMahasiswa = "IF-26-PBO"
versiProgram = "Versi 2b21"

# Buffer token stdin agar perilaku pembacaan angka identik dengan `cin >>` di C++
_BUFFER_TOKEN_STDIN = []


# ============================================================================
# BAGIAN 1: PROSEDUR TAMPILAN ANTARMUKA & UTILITAS (USER INTERFACE HELPERS)
# ============================================================================

def cetak_garis_pemisah(karakter, panjang):
    # Di Python string bisa langsung dikalikan angka; di C++ harus loop cout karakter
    print(karakter * panjang)


def tampilkan_header_program():
    cetak_garis_pemisah("=", 80)
    # print() di Python adalah padanan `cout <<` di C++ dan otomatis menambah '\n'
    print(f"     WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ({versiProgram})      ")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    ")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  ")
    cetak_garis_pemisah("-", 80)
    print(f"   Pengembang : {namaPengembang}")
    print(f"   Mahasiswa  : {namaMahasiswa}")
    print(f"   NPM        : {npmMahasiswa}")
    print(f"   Kelas      : {kelasMahasiswa}")
    print(f"   Versi      : {versiProgram}")
    cetak_garis_pemisah("=", 80)


def tampilkan_footer_program():
    print()
    cetak_garis_pemisah("=", 80)
    print(f"    SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI ({versiProgram})     ")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)    ")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026                  ")
    cetak_garis_pemisah("-", 80)
    print(f"   Pengembang : {namaPengembang}")
    print(f"   Mahasiswa  : {namaMahasiswa}")
    print(f"   NPM        : {npmMahasiswa}")
    print(f"   Kelas      : {kelasMahasiswa}")
    print(f"   Versi      : {versiProgram}")
    cetak_garis_pemisah("=", 80)


def dapatkan_waktu_sistem():
    # Waktu sistem deterministik agar hasil pengujian lintas bahasa identik 100%
    return "17-11-2026 10:30:00"


def format_rupiah(nominal):
    # Mengubah angka bulat menjadi format mata uang Indonesia bertitik (50000 -> "Rp 50.000")
    str_nominal = str(nominal)
    panjang = len(str_nominal)
    hasil = ""
    hitung = 0

    for i in range(panjang - 1, -1, -1):
        hasil = str_nominal[i] + hasil
        hitung += 1
        if hitung % 3 == 0 and i > 0:
            hasil = "." + hasil
    return f"Rp {hasil}"


def format_kode_transaksi(no_transaksi):
    # Specifier ':03d' memberi zero-padding 3 digit (1 -> 001), setara setfill('0') + setw(3) C++
    return f"TRX261117-{no_transaksi:03d}"


def buat_nama_berkas_struk(no_transaksi):
    # Merakit nama berkas nota digital dinamis sesuai pola: struk_TRX261117-00N.txt
    return f"struk_{format_kode_transaksi(no_transaksi)}.txt"


def baca_token_int_stdin():
    # Meniru perilaku `cin >> int` di C++: lewati spasi/baris kosong, kembalikan None saat EOF
    while not _BUFFER_TOKEN_STDIN:
        baris = sys.stdin.readline()
        if baris == "":
            return None, True
        potongan = baris.strip().split()
        if potongan:
            _BUFFER_TOKEN_STDIN.extend(potongan)

    token = _BUFFER_TOKEN_STDIN.pop(0)
    try:
        return int(token), False
    except ValueError:
        # Jika gagal parse angka (misal huruf), buang sisa token baris ini seperti getline(cin, junk)
        _BUFFER_TOKEN_STDIN.clear()
        return None, False


# ============================================================================
# BAGIAN 2: SUBPROGRAM OPERASI BERKAS CSV MASUKAN (FILE INPUT STREAM - INGESTI)
# ============================================================================

def muat_katalog_dari_csv(nama_berkas, kode, nama, kategori, harga, stok, kapasitas_maksimal):
    print(f"[INFO SISTEM] Membuka berkas master: {nama_berkas} ...")

    if not os.path.exists(nama_berkas):
        print(f"[GALAT FATAL] Berkas '{nama_berkas}' tidak ditemukan atau tidak dapat dibuka!")
        return -1

    try:
        # Blok `with open(...)` otomatis menutup berkas (setara berkas.close() di C++)
        with open(nama_berkas, "r", encoding="utf-8") as berkas:
            baris_header = berkas.readline()
            if not baris_header:
                print("[PERINGATAN] Berkas master kosong tanpa konten!")
                return 0

            jumlah = 0
            for baris in berkas:
                if jumlah >= kapasitas_maksimal:
                    break
                baris_bersih = baris.strip()
                if not baris_bersih:
                    continue

                kolom = baris_bersih.split(",")
                if len(kolom) >= 5:
                    kode.append(kolom[0].strip())
                    nama.append(kolom[1].strip())
                    kategori.append(kolom[2].strip())
                    harga.append(int(kolom[3].strip()))
                    stok.append(int(kolom[4].strip()))
                    jumlah += 1
    except OSError:
        print(f"[GALAT FATAL] Berkas '{nama_berkas}' tidak ditemukan atau tidak dapat dibuka!")
        return -1

    print(f"[INFO SISTEM] Berhasil memuat {jumlah} produk aktif ke dalam memori kerja (RAM).")
    return jumlah


# ============================================================================
# BAGIAN 3: SUBPROGRAM PERSISTENSI GANDA (APPEND CSV LOG & EKSPOR NOTA .TXT)
# ============================================================================

def catat_riwayat_transaksi_ke_csv(
    nama_berkas, no_transaksi, waktu, kode, nama, kategori, harga,
    keranjang_indeks, keranjang_qty, keranjang_subtotal,
    jumlah_item, total_tagihan, uang_bayar, kembalian
):
    # Cek dulu apakah berkas log sudah ada agar header CSV tidak tertulis dua kali
    berkas_sudah_ada = os.path.exists(nama_berkas)

    try:
        # Mode "a" = append (setara ios::app C++); newline="\n" mengunci EOL LF murni di Windows
        with open(nama_berkas, "a", encoding="utf-8", newline="\n") as berkas:
            if not berkas_sudah_ada:
                berkas.write(
                    "no_transaksi,waktu,kode_barang,nama_barang,kategori,"
                    "qty,harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n"
                )

            for i in range(jumlah_item):
                idx = keranjang_indeks[i]
                berkas.write(
                    f"{no_transaksi},{waktu},{kode[idx]},{nama[idx]},{kategori[idx]},"
                    f"{keranjang_qty[i]},{harga[idx]},{keranjang_subtotal[i]},"
                    f"{total_tagihan},{uang_bayar},{kembalian}\n"
                )
            berkas.flush()
    except OSError:
        print(f"[PERINGATAN SISTEM] Gagal membuka berkas log transaksi '{nama_berkas}' untuk penulisan!")
        return

    print(f"[INFO SISTEM] Riwayat transaksi #{no_transaksi} berhasil disimpan permanen ke berkas '{nama_berkas}'.")


def ekspor_struk_ke_berkas(
    nama_berkas_struk, no_transaksi, waktu_transaksi, nama, harga,
    keranjang_indeks, keranjang_qty, keranjang_subtotal, jumlah_item_keranjang,
    total_kotor, diskon, total_bersih, uang_bayar, kembalian
):
    kode_transaksi = format_kode_transaksi(no_transaksi)

    try:
        # Mode "w" menimpa isi lama (setara ios::trunc C++), newline="\n" menjaga LF murni
        with open(nama_berkas_struk, "w", encoding="utf-8", newline="\n") as berkas:
            berkas.write("================================================================================\n")
            berkas.write("                          NOTA RESMI STRUK BELANJA                              \n")
            berkas.write("                            WARUNG MAKMUR JAYA                                  \n")
            berkas.write("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              \n")
            berkas.write("--------------------------------------------------------------------------------\n")
            # Operator ':<20' meratakan teks ke kiri selebar 20 karakter (setara left + setw(20) C++)
            berkas.write(f"{'Waktu Transaksi':<20}: {waktu_transaksi} WIB\n")
            berkas.write(f"{'No. Transaksi':<20}: {kode_transaksi}\n")
            berkas.write(f"{'Kasir Bertugas':<20}: {namaMahasiswa} ({kelasMahasiswa})\n")
            berkas.write("--------------------------------------------------------------------------------\n")
            berkas.write("Rincian Belanja:\n")

            for i in range(jumlah_item_keranjang):
                idx = keranjang_indeks[i]
                detail_qty_harga = f"   {keranjang_qty[i]} x {format_rupiah(harga[idx])}"
                berkas.write(f"{i + 1}. {nama[idx]}\n")
                berkas.write(f"{detail_qty_harga:<41}= {format_rupiah(keranjang_subtotal[i])}\n")

            berkas.write("--------------------------------------------------------------------------------\n")
            berkas.write(f"{'Total Belanja Kotor':<41}: {format_rupiah(total_kotor)}\n")
            berkas.write(f"{'Total Potongan Diskon':<41}: {format_rupiah(diskon)}\n")
            berkas.write(f"{'TOTAL TAGIHAN BERSIH':<41}: {format_rupiah(total_bersih)}\n")
            berkas.write(f"{'Uang Tunai Diterima':<41}: {format_rupiah(uang_bayar)}\n")
            berkas.write(f"{'Uang Kembalian Tunai':<41}: {format_rupiah(kembalian)}\n")
            berkas.write("================================================================================\n")
            berkas.write("   Terima kasih telah berbelanja di Warung Makmur Jaya!\n")
            berkas.write("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.\n")
            berkas.write("   Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n")
            berkas.write("================================================================================\n")
            berkas.flush()
    except OSError:
        print(f"[PERINGATAN SISTEM] Gagal mengekspor nota digital ke berkas '{nama_berkas_struk}'!")
        return

    print(f"[INFO SISTEM] Nota digital resmi berhasil diekspor ke berkas '{nama_berkas_struk}'.")


# ============================================================================
# BAGIAN 4: SUBPROGRAM LOGIKA BISNIS, PREDICATES, & ETALASE
# ============================================================================

def tampilkan_etalase(kode, nama, kategori, harga, stok, jumlah_produk):
    print()
    cetak_garis_pemisah("-", 80)
    print("                     KATALOG ETALASE PRODUK TOKO AKTIF                          ")
    cetak_garis_pemisah("-", 80)
    # Alignment '<' (rata kiri) dan '>' (rata kanan) di f-string adalah padanan left/right + setw di C++
    print(f"{'No':<5}{'Kode':<7}{'Nama Produk':<32}{'Kategori':<15}{'Stok':<7}{'Harga Satuan':>14}")
    cetak_garis_pemisah("-", 80)

    for i in range(jumlah_produk):
        print(
            f"{i + 1:<5}{kode[i]:<7}{nama[i]:<32}{kategori[i]:<15}"
            f"{stok[i]:<7}{format_rupiah(harga[i]):>14}"
        )
    cetak_garis_pemisah("-", 80)


def is_nomor_produk_valid(nomor_pilihan, jumlah_produk):
    return 0 <= nomor_pilihan <= jumlah_produk


def is_stok_cukup(stok_tersedia, kuantitas_beli):
    return kuantitas_beli <= stok_tersedia


def is_uang_kurang(total_tagihan, uang_bayar):
    return uang_bayar < total_tagihan


def is_konfirmasi_valid(input_pilihan):
    return input_pilihan == 0 or input_pilihan == 1


def hitung_subtotal(harga_satuan, kuantitas):
    return harga_satuan * kuantitas


def hitung_kembalian(total_tagihan, uang_bayar):
    return uang_bayar - total_tagihan


def kurangi_stok_master(stok, keranjang_indeks, keranjang_qty, jumlah_item_keranjang):
    for i in range(jumlah_item_keranjang):
        idx = keranjang_indeks[i]
        stok[idx] -= keranjang_qty[i]


def konfirmasi_lanjut_sesi():
    while True:
        print("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ", end="", flush=True)
        input_lanjut, is_eof = baca_token_int_stdin()
        if is_eof:
            return False
        if input_lanjut is None:
            print("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.")
            continue
        if is_konfirmasi_valid(input_lanjut):
            return input_lanjut == 1
        print("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).")


# ============================================================================
# BAGIAN 5: SUBPROGRAM LAPORAN REKAPITULASI PENUTUPAN SHIFT
# ============================================================================

def cetak_laporan_rekapitulasi(total_pelanggan, total_omset, waktu_penutupan, kode, nama, stok, jumlah_produk):
    print()
    cetak_garis_pemisah("=", 80)
    print("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT                        ")
    cetak_garis_pemisah("=", 80)
    print(f"{'Waktu Penutupan Kasir':<35}: {waktu_penutupan} WIB")
    print(f"{'Total Pelanggan Dilayani':<35}: {total_pelanggan} Orang")
    print(f"{'Total Omset Penjualan':<35}: {format_rupiah(total_omset)}")

    # Pembagian bulat '//' di Python setara pembagian int/int di C++
    rata_rata = (total_omset // total_pelanggan) if total_pelanggan > 0 else 0
    print(f"{'Rata-rata Transaksi':<35}: {format_rupiah(rata_rata)}")

    print()
    cetak_garis_pemisah("-", 80)
    print("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)                  ")
    cetak_garis_pemisah("-", 80)
    print(f"{'No':<5}{'Kode':<7}{'Nama Produk':<35}{'Sisa Stok':<13}{'Status Gudang':<20}")
    cetak_garis_pemisah("-", 80)

    for i in range(jumlah_produk):
        status = "STOK KRITIS!" if stok[i] <= 10 else "Stok Aman"
        sisa_unit = f"{stok[i]} unit"
        print(f"{i + 1:<5}{kode[i]:<7}{nama[i]:<35}{sisa_unit:<13}{status:<20}")
    cetak_garis_pemisah("-", 80)
    print("Catatan: Seluruh riwayat transaksi telah disimpan permanen ke 'riwayat_transaksi.csv' dan berkas nota digital mandiri.")
    cetak_garis_pemisah("=", 80)


# ============================================================================
# BAGIAN 6: ORKESTRATOR SESI TRANSAKSI KASIR MANDIRI (SINGLE CUSTOMER SESSION)
# ============================================================================

def cetak_struk_ke_terminal(
    no_pelanggan, waktu_transaksi, nama, harga, keranjang_indeks, keranjang_qty,
    keranjang_subtotal, jumlah_item_keranjang, total_tagihan_kotor, nilai_diskon,
    total_tagihan_bersih, uang_bayar, uang_kembalian
):
    print()
    cetak_garis_pemisah("=", 80)
    print("                          NOTA RESMI STRUK BELANJA                              ")
    print("                            WARUNG MAKMUR JAYA                                  ")
    print("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung              ")
    cetak_garis_pemisah("-", 80)
    print(f"{'Waktu Transaksi':<20}: {waktu_transaksi} WIB")
    print(f"{'No. Pelanggan':<20}: #{no_pelanggan}")
    print(f"{'No. Transaksi':<20}: {format_kode_transaksi(no_pelanggan)}")
    print(f"{'Kasir Bertugas':<20}: {namaMahasiswa}")
    cetak_garis_pemisah("-", 80)
    print("Rincian Belanja:")

    for i in range(jumlah_item_keranjang):
        idx = keranjang_indeks[i]
        detail_qty_harga = f"   {keranjang_qty[i]} x {format_rupiah(harga[idx])}"
        print(f"{i + 1}. {nama[idx]}")
        print(f"{detail_qty_harga:<41}= {format_rupiah(keranjang_subtotal[i])}")

    cetak_garis_pemisah("-", 80)
    print(f"{'Total Belanja Kotor':<41}: {format_rupiah(total_tagihan_kotor)}")
    print(f"{'Total Potongan Diskon':<41}: {format_rupiah(nilai_diskon)}")
    print(f"{'TOTAL TAGIHAN BERSIH':<41}: {format_rupiah(total_tagihan_bersih)}")
    print(f"{'Uang Tunai Diterima':<41}: {format_rupiah(uang_bayar)}")
    print(f"{'Uang Kembalian Tunai':<41}: {format_rupiah(uang_kembalian)}")
    cetak_garis_pemisah("=", 80)
    print("   Terima kasih telah berbelanja di Warung Makmur Jaya!")
    print("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.")
    cetak_garis_pemisah("=", 80)


def layani_transaksi_pelanggan(no_pelanggan, kode, nama, kategori, harga, stok, jumlah_master):
    print()
    cetak_garis_pemisah("=", 80)
    print(f"                SESI TRANSAKSI KASIR - PELANGGAN #{no_pelanggan}")
    cetak_garis_pemisah("=", 80)

    keranjang_indeks = []
    keranjang_qty = []
    keranjang_subtotal = []

    while True:
        tampilkan_etalase(kode, nama, kategori, harga, stok, jumlah_master)

        print(f"\n>>> Masukkan Nomor Produk Pilihan (1-{jumlah_master}, atau 0 untuk Selesai Belanja): ", end="", flush=True)
        pilihan_nomor, is_eof = baca_token_int_stdin()
        if is_eof:
            return 0
        if pilihan_nomor is None:
            print("[PERINGATAN] Masukan harus berupa angka numerik!")
            continue

        if not is_nomor_produk_valid(pilihan_nomor, jumlah_master):
            print("[PERINGATAN] Nomor produk tidak valid! Silakan pilih nomor etalase yang benar.")
            continue

        if pilihan_nomor == 0:
            if len(keranjang_indeks) == 0:
                print("[INFO] Keranjang belanja masih kosong. Konsumen belum memilih barang.")
                continue
            break  # Konsumen selesai memilih barang, lanjut ke tahap pembayaran

        idx_barang = pilihan_nomor - 1
        print(f"    Nama Barang Dipilih : {nama[idx_barang]}")
        print(f"    Harga Satuan        : {format_rupiah(harga[idx_barang])}")
        print(f"    Stok Tersedia       : {stok[idx_barang]} unit")

        if stok[idx_barang] <= 0:
            print("[PERINGATAN] Maaf, stok produk ini habis! Silakan pilih produk lain.")
            continue

        while True:
            print(">>> Masukkan Jumlah Kuantitas Beli: ", end="", flush=True)
            qty_beli, is_eof = baca_token_int_stdin()
            if is_eof:
                return 0
            if qty_beli is None:
                print("[PERINGATAN] Kuantitas harus berupa angka numerik positif!")
                continue
            if qty_beli <= 0:
                print("[PERINGATAN] Kuantitas beli minimal 1 unit! Silakan ulangi.")
                continue
            if not is_stok_cukup(stok[idx_barang], qty_beli):
                print(f"[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: {stok[idx_barang]} unit. Silakan ulangi.")
                continue
            break

        keranjang_indeks.append(idx_barang)
        keranjang_qty.append(qty_beli)
        keranjang_subtotal.append(hitung_subtotal(harga[idx_barang], qty_beli))

        print(f"    [OK] {qty_beli} unit {nama[idx_barang]} berhasil dimasukkan ke keranjang.")

    jumlah_item_keranjang = len(keranjang_indeks)
    total_tagihan_kotor = sum(keranjang_subtotal)
    nilai_diskon = 0
    total_tagihan_bersih = total_tagihan_kotor - nilai_diskon

    print()
    cetak_garis_pemisah("-", 80)
    print(f"                    TOTAL TAGIHAN PEMBELIAN: {format_rupiah(total_tagihan_bersih)}")
    cetak_garis_pemisah("-", 80)

    while True:
        print(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ", end="", flush=True)
        uang_bayar, is_eof = baca_token_int_stdin()
        if is_eof:
            return 0
        if uang_bayar is None:
            print("[PERINGATAN] Masukan nominal pembayaran harus berupa angka!")
            continue
        if is_uang_kurang(total_tagihan_bersih, uang_bayar):
            selisih_kurang = total_tagihan_bersih - uang_bayar
            print("[PERINGATAN] Uang pembayaran tidak mencukupi!")
            print(f"Kekurangan Uang : {format_rupiah(selisih_kurang)}. Silakan masukkan nominal yang cukup.")
            continue
        break

    uang_kembalian = hitung_kembalian(total_tagihan_bersih, uang_bayar)
    kurangi_stok_master(stok, keranjang_indeks, keranjang_qty, jumlah_item_keranjang)

    waktu_transaksi = dapatkan_waktu_sistem()
    cetak_struk_ke_terminal(
        no_pelanggan, waktu_transaksi, nama, harga, keranjang_indeks, keranjang_qty,
        keranjang_subtotal, jumlah_item_keranjang, total_tagihan_kotor, nilai_diskon,
        total_tagihan_bersih, uang_bayar, uang_kembalian
    )

    # Persistensi Ganda (Dual Persistence): 1) Append ke CSV, 2) Ekspor berkas nota .txt mandiri
    catat_riwayat_transaksi_ke_csv(
        "riwayat_transaksi.csv", no_pelanggan, waktu_transaksi, kode, nama, kategori, harga,
        keranjang_indeks, keranjang_qty, keranjang_subtotal, jumlah_item_keranjang,
        total_tagihan_bersih, uang_bayar, uang_kembalian
    )

    nama_berkas_struk = buat_nama_berkas_struk(no_pelanggan)
    ekspor_struk_ke_berkas(
        nama_berkas_struk, no_pelanggan, waktu_transaksi, nama, harga, keranjang_indeks,
        keranjang_qty, keranjang_subtotal, jumlah_item_keranjang, total_tagihan_kotor,
        nilai_diskon, total_tagihan_bersih, uang_bayar, uang_kembalian
    )
    return total_tagihan_bersih


# ============================================================================
# BAGIAN 7: FUNGSI UTAMA (CLEAN MAIN ROUTINE - ARSITEKTUR ORKESTRATOR TINGKAT TINGGI)
# ============================================================================

def main():
    KAPASITAS_MAX = 50
    kode, nama, kategori, harga, stok = [], [], [], [], []

    tampilkan_header_program()

    jumlah_master = muat_katalog_dari_csv("katalog_master.csv", kode, nama, kategori, harga, stok, KAPASITAS_MAX)
    if jumlah_master <= 0:
        print("[GALAT FATAL] Tidak dapat melanjutkan operasional kasir tanpa data katalog!")
        tampilkan_footer_program()
        sys.exit(1)  # Keluar dengan kode error 1 (padanan `return 1;` di main() C++)

    total_pelanggan = 0
    total_omset = 0
    while True:
        total_pelanggan += 1
        total_omset += layani_transaksi_pelanggan(total_pelanggan, kode, nama, kategori, harga, stok, jumlah_master)
        if not konfirmasi_lanjut_sesi():
            break

    cetak_laporan_rekapitulasi(total_pelanggan, total_omset, dapatkan_waktu_sistem(), kode, nama, stok, jumlah_master)
    tampilkan_footer_program()


if __name__ == "__main__":
    main()

"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
============================================================================
1. Rangkuman Alur Eksekusi Program:
   - main() menginisialisasi 5 list paralel kosong (kode, nama, kategori,
     harga, stok) dan mencetak spanduk identitas melalui tampilkan_header_program().
   - muat_katalog_dari_csv("katalog_master.csv", ...) membaca 4 produk contoh
     dosen (BRG08, BRG17, BRG01, BRG20). Jika berkas tidak ada atau kosong,
     program mencetak footer lalu keluar via sys.exit(1).
   - Loop sesi kasir (emulasi do-while dengan `while True ... break`) memanggil
     layani_transaksi_pelanggan():
     * Menampilkan etalase, memvalidasi pilihan menu, stok, dan kuantitas.
     * Menjaga pembayaran tunai hingga nominal >= total tagihan.
     * Mengurangi stok di RAM, mencetak nota ke terminal, lalu menjalankan Dual
       Persistence: append ke 'riwayat_transaksi.csv' dan ekspor nota tunggal
       ke 'struk_TRX261117-00N.txt'.
   - Saat kasir memilih tutup shift (0), cetak_laporan_rekapitulasi() dan
     tampilkan_footer_program() dicetak lalu program berakhir dengan kode 0.

2. Catatan Teknis & Kupas Tuntas Fitur Perdana (Aturan 21):
   - f-string Zero-Padding (`f"TRX261117-{no_transaksi:03d}"`):
     Format specifier `:03d` langsung memformat integer menjadi minimal 3 digit
     dengan pengisi nol di depan (1 -> "001") di dalam string baru, sehingga
     jauh lebih aman daripada stream manipulator global karena tidak pernah
     memengaruhi format output selanjutnya.
   - `open(..., newline="\\n")` vs `std::ios::binary` pada C++:
     Secara default di Windows, Python mode teks menerjemahkan '\\n' menjadi
     '\\r\\n' (CRLF). Dengan menambahkan argumen `newline="\\n"`, penulisan
     file dipaksa memakai LF ('\\n') murni tanpa BOM sehingga isi berkas CSV
     dan TXT identik byte-for-byte dengan baseline C++ (`ios::binary`).
   - Context Manager `with open(...)`:
     Otomatis memanggil `close()` meskipun terjadi exception di dalam blok,
     mencegah file handle menggantung dan memastikan data flush ke disk.
   - `sys.exit(1)` vs `return 1` pada C++:
     Fungsi `main()` di Python tidak otomatis mengonversi nilai return integer
     menjadi exit code OS seperti C++; oleh karena itu dipakai `sys.exit(1)`.

3. Potensi Kesalahan Pemula (Common Pitfalls):
   - Lupa `newline="\\n"` saat menulis CSV/TXT di Windows sehingga file berubah
     menjadi CRLF dan gagal uji parity byte-for-byte lintas platform.
   - Menggunakan pembagian `/` biasa (menghasilkan float `30750.0`) alih-alih
     `//` (integer floor division) saat menghitung rata-rata transaksi.
   - Tertukar mode `"w"` (truncate, menghapus isi lama) dengan `"a"` (append,
     menambah di akhir) antara berkas struk tunggal dan log CSV gabungan.
   - Tidak menangani `baris == ""` saat memanggil `sys.stdin.readline()`, yang
     bisa menyebabkan infinite loop ketika stream stdin berakhir (EOF).
============================================================================
"""
