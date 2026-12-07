"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a10
============================================================================
Nama Program  : Program_Kasir_3a10.py
Versi Program : Versi 3a10 (Adaptasi Python 3.12 dari Baseline C++)

Deskripsi Perubahan dari Versi Sebelumnya (2b21 -> 3a10):
Versi 3a10 menandai transisi paradigma terbesar (Paradigm Shift) dari
pendekatan Prosedural-Modular (Seri 1a-2b) menuju Pemrograman Berorientasi
Objek (PBO / OOP) murni. Pada versi sebelumnya, data produk tercerai-berai
dalam 5 list paralel terpisah (kode, nama, kategori, harga, stok). Kini
seluruh karakteristik dan perilaku produk dibungkus ke dalam satu entitas
mandiri: Class `Barang`.

Pembaruan Utama pada Versi 3a10:
1. Enkapsulasi & Data Hiding via Class `Barang`:
   Membungkus 5 atribut privat (__kode, __nama, __kategori, __harga, __stok)
   menggunakan konvensi Name Mangling Python agar tidak diubah sembarangan
   dari luar class.
2. Konstruktor Berparameter (__init__):
   Menjamin objek `Barang` lahir dalam kondisi valid sejak awal inisialisasi.
3. Protokol Akses & Mutasi Terkendali (Getters & Guarded Setter):
   Membaca data lewat get_kode(), get_nama(), get_kategori(), get_harga(),
   get_stok(), serta menjaga nilai stok via set_stok() agar anti-negatif.
4. Perilaku Bisnis Melekat pada Objek (Instance Behavior Methods):
   Validasi & pemotongan stok menjadi tanggung jawab objek sendiri melalui
   is_stok_cukup(), kurangi_stok(), dan tampilkan_baris().
5. Koleksi Objek Berbasis `list[Barang]` & Reference Semantics:
   Menggantikan 5 list paralel dengan satu koleksi objek. Berbeda dengan
   C++ yang harus menulis `Barang& target` agar tidak menyalin objek, variabel
   di Python otomatis memegang referensi menuju objek asli di memori Heap.
   (Catatan Missing Code Dosen: hanya 4 produk master non-sekuensial tanpa
   atribut satuan, sedangkan keranjang masih memakai list pembantu prosedural
   di luar class sebelum dekomposisi transaksi pada Versi 3a20).
6. Ekspor Nota Digital Mandiri (.txt) & Clean Main (<= 35 Baris):
   Setiap transaksi lunas otomatis menghasilkan berkas struk_TRX261117-00N.txt
   dengan fungsi main() yang ringkas sebagai orkestrator tingkat tinggi.

Komparasi Edukatif Sintaks Python vs C++ (Aturan 13 - Baseline Learning):
- Output Terminal (`print()` vs `cout <<`):
  Di C++, tampilan berkolom memakai `cout << left << setw(32) << nama`.
  Di Python, fungsi `print()` dipadukan dengan f-string alignment (`f"{nama:<32}"`)
  yang jauh lebih ringkas dengan hasil kolom 100% identik.
- Value vs Reference Semantics (`target = etalase[i]` vs `Barang& target`):
  Di C++, `Barang target = etalase[i];` akan MENYALIN objek sehingga stok
  asli tidak berkurang tanpa tanda `&`. Di Python, assignment variabel selalu
  meneruskan referensi objek di Heap, sehingga `target.kurangi_stok()` langsung
  memodifikasi objek `Barang` asli di dalam list `etalase`.
- Akses Privat (`__stok` vs `private:`):
  C++ mengunci atribut lewat blok `private:` saat kompilasi. Python memakai
  awalan double underscore (`self.__stok`) yang memicu Name Mangling menjadi
  `_Barang__stok` untuk melindungi atribut dari manipulasi liar luar class.
- Struktur File vs Paradigma:
  Seperti C++, Python tidak memaksa fungsi `main()` dibungkus class (berbeda
  dengan Java/C#), sehingga class PBO dan fungsi prosedural pembantu bisa
  hidup berdampingan secara bersih di dalam satu modul.
- Pemetaan Nama Method UML/C++ ke PEP 8 Python:
  `getKode()` -> `get_kode()`, `getNama()` -> `get_nama()`,
  `getKategori()` -> `get_kategori()`, `getHarga()` -> `get_harga()`,
  `getStok()` -> `get_stok()`, `setStok()` -> `set_stok()`,
  `isStokCukup()` -> `is_stok_cukup()`, `kurangiStok()` -> `kurangi_stok()`,
  `tampilkanBaris()` -> `tampilkan_baris()`.

Catatan Edukasi Standar Penamaan Internasional (Naming Conventions):
- File Name    : Program_Kasir_3a10.py (PascalCase dengan pemisah underscore)
- Class Name   : PascalCase (Barang) - membedakan cetak biru objek dari fungsi
- Methods/Func : snake_case (is_stok_cukup, kurangi_stok, jalankan_sesi_transaksi)
- Constants    : UPPER_SNAKE_CASE (LEBAR_GARIS_UTAMA, BATAS_STOK_KRITIS)
- Variables    : snake_case (total_pelanggan, total_omset, nama_berkas_struk)
Standar ini mengacu pada Python PEP 8 (Style Guide for Python Code).

Catatan Kompromi Penamaan Konstanta Template (Aturan 12 vs Aturan 4.3):
Sesuai Aturan 4.3 (PEP 8), konstanta sistem/bisnis di Python memakai
UPPER_SNAKE_CASE dan variabel biasa memakai snake_case. Namun khusus
identitas template mahasiswa di main() (namaMahasiswa, npmMahasiswa,
kelasMahasiswa), penamaannya sengaja memakai camelCase agar 100% patuh
terhadap kontrak nama variabel template pada Aturan 12 lintas bahasa
sehingga mahasiswa tinggal mengganti isinya tanpa bingung perbedaan gaya.
============================================================================
"""

import sys  # [Baru 3a10] Menyediakan objek stream standar sys.stdout (padanan std::cout di C++)
from typing import TextIO  # [Baru 3a10] Type hint stream teks (padanan std::ostream di C++)

# Konstanta tata letak dan aturan bisnis (UPPER_SNAKE_CASE - Aturan 4.3)
LEBAR_GARIS_UTAMA = 80
LEBAR_TABEL_ETALASE = 93
LEBAR_TABEL_REKAP = 97
LEBAR_STRUK = 60
BATAS_STOK_KRITIS = 10


# ============================================================================
# UTILITAS PEMFORMATAN ANGKA & ANTARMUKA KONSOL
# ============================================================================

def format_angka_ribuan(nominal: int) -> str:
    negatif = nominal < 0
    nilai_absolut = -nominal if negatif else nominal
    str_nominal = str(nilai_absolut)
    hasil = ""
    hitung = 0

    for i in range(len(str_nominal) - 1, -1, -1):
        hasil = str_nominal[i] + hasil
        hitung += 1
        if hitung % 3 == 0 and i > 0:
            hasil = "." + hasil
    return f"-{hasil}" if negatif else hasil


def format_rupiah(nominal: int) -> str:
    return f"Rp {format_angka_ribuan(nominal)}"


def cetak_garis_pemisah(karakter: str, panjang: int) -> None:
    # Di Python, string bisa langsung dikalikan int (padanan string(panjang, karakter) di C++)
    print(karakter * panjang)


# ============================================================================
# BAGIAN 1: DEKLARASI ENTITAS PBO UTAMA (CLASS BARANG)
# ============================================================================

# [Baru 3a10] Kata kunci 'class' mendefinisikan blueprint objek Barang secara utuh (seperti class Barang di C++)
class Barang:
    """Blueprint entitas produk toko yang membungkus atribut privat dan perilaku stok."""

    # [Baru 3a10] Konstruktor '__init__' otomatis jalan saat objek Barang(...) diciptakan di Heap
    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int) -> None:
        # [Baru 3a10] Parameter 'self' adalah referensi ke objek aktif (padanan pointer 'this->' di C++)
        # Awalan '__' mengaktifkan Name Mangling Python untuk Data Hiding (padanan blok 'private:' di C++)
        self.__kode: str = kode
        self.__nama: str = nama
        self.__kategori: str = kategori
        self.__harga: int = max(0, harga)  # Guarding: harga barang tidak mungkin minus
        self.__stok: int = max(0, stok)    # Guarding: stok awal minimal 0 unit

    # Accessor Methods (Getters): jalur resmi membaca data privat (padanan getter 'const' di C++)
    def get_kode(self) -> str:
        return self.__kode

    def get_nama(self) -> str:
        return self.__nama

    def get_kategori(self) -> str:
        return self.__kategori

    def get_harga(self) -> int:
        return self.__harga

    def get_stok(self) -> int:
        return self.__stok

    # Mutator Method (Setter Terproteksi): pintu resmi mengubah stok dengan validasi aman
    def set_stok(self, stok_baru: int) -> None:
        if stok_baru >= 0:
            self.__stok = stok_baru
        else:
            print("[GALAT KEAMANAN] Nilai stok tidak boleh bernilai negatif!")

    # Instance Behavior Methods: objek mengecek dan memotong stok miliknya sendiri
    def is_stok_cukup(self, kuantitas: int) -> bool:
        return kuantitas > 0 and kuantitas <= self.__stok

    def kurangi_stok(self, kuantitas: int) -> None:
        if self.is_stok_cukup(kuantitas):
            self.__stok -= kuantitas  # Mutasi langsung pada state internal objek ini

    # Delegasi cetak baris tabel: objek tahu cara merapikan tampilannya sendiri (f-string padanan setw C++)
    def tampilkan_baris(self, no_urut: int) -> None:
        print(
            f"| {no_urut:>2} | {self.__kode:<6} | {self.__nama:<32} "
            f"| {self.__kategori:<18} | Rp {format_angka_ribuan(self.__harga):>9} | {self.__stok:>4} |"
        )


# ============================================================================
# BAGIAN 2: PROSEDUR HEADER, FOOTER, & INISIALISASI KOLEKSI OBJEK
# ============================================================================

def tampilkan_header_program(
    nama_pengembang: str,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
    kelas_mahasiswa: str,
    versi_program: str,
) -> None:
    cetak_garis_pemisah("=", LEBAR_GARIS_UTAMA)
    print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)")
    print("          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS")
    print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    print("                  Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026")
    cetak_garis_pemisah("=", LEBAR_GARIS_UTAMA)
    print(f"Identitas Pengembang : {nama_pengembang}")
    cetak_garis_pemisah("-", LEBAR_GARIS_UTAMA)
    print("Identitas Mahasiswa  :")
    print(f"Nama          : {nama_mahasiswa}")
    print(f"NPM           : {npm_mahasiswa}")
    print(f"Kelas         : {kelas_mahasiswa}")
    print(f"Versi Program : {versi_program}")
    cetak_garis_pemisah("-", LEBAR_GARIS_UTAMA)


def tampilkan_footer_program(
    nama_pengembang: str,
    nama_mahasiswa: str,
    npm_mahasiswa: str,
    kelas_mahasiswa: str,
    versi_program: str,
) -> None:
    print()
    cetak_garis_pemisah("=", LEBAR_GARIS_UTAMA)
    print("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
    print("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.")
    print(f"Pengembang    : {nama_pengembang}")
    print(f"Mahasiswa     : {nama_mahasiswa} | NPM: {npm_mahasiswa} | Kelas: {kelas_mahasiswa}")
    print(f"Versi Program : {versi_program}")
    cetak_garis_pemisah("=", LEBAR_GARIS_UTAMA)


def inisialisasi_etalase_toko() -> list[Barang]:
    # [Baru 3a10] Satu wadah list[Barang] menggantikan 5 list paralel lama (padanan vector<Barang> C++)
    # 4 produk acak non-sekuensial acuan dosen (Aturan 9: The Missing Code Method)
    etalase: list[Barang] = [
        Barang("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50),
        Barang("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30),
        Barang("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan", 4500, 70),
        Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100),
    ]
    return etalase


def tampilkan_etalase(etalase: list[Barang]) -> None:
    print("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):")
    cetak_garis_pemisah("-", LEBAR_TABEL_ETALASE)
    print("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |")
    cetak_garis_pemisah("-", LEBAR_TABEL_ETALASE)

    for i, item in enumerate(etalase):
        # Delegasi: setiap objek Barang mencetak baris tabelnya sendiri
        item.tampilkan_baris(i + 1)
    cetak_garis_pemisah("-", LEBAR_TABEL_ETALASE)


# ============================================================================
# BAGIAN 3: FUNGSI PEMBANTU KERANJANG, VALIDASI INPUT, & STRUK DIGITAL
# ============================================================================

def hitung_qty_di_keranjang(keranjang_indeks: list[int], keranjang_qty: list[int], idx_barang: int) -> int:
    total = 0
    for i, idx_item in enumerate(keranjang_indeks):
        if idx_item == idx_barang:
            total += keranjang_qty[i]
    return total


def buat_nomor_transaksi(no_pelanggan: int) -> str:
    # Format ':03d' menyisipkan zero-padding 3 digit (padanan setfill('0') + setw(3) di C++)
    return f"TRX261117-{no_pelanggan:03d}"


def cetak_ringkasan_keranjang(
    etalase: list[Barang],
    keranjang_indeks: list[int],
    keranjang_qty: list[int],
    keranjang_subtotal: list[int],
    total_tagihan: int,
) -> None:
    print("\nRINGKASAN KERANJANG BELANJA:")
    cetak_garis_pemisah("-", 74)
    for i, idx_barang in enumerate(keranjang_indeks):
        item = etalase[idx_barang]
        print(
            f"{i + 1}. {item.get_nama():<32} "
            f"x {keranjang_qty[i]:>3} "
            f"@ {format_rupiah(item.get_harga()):<10} "
            f"= {format_rupiah(keranjang_subtotal[i])}"
        )
    cetak_garis_pemisah("-", 74)
    print(f"TOTAL TAGIHAN BELANJA : {format_rupiah(total_tagihan)}")


def tulis_isi_struk(
    out: TextIO,
    nomor_transaksi: str,
    kasir_bertugas: str,
    etalase: list[Barang],
    keranjang_indeks: list[int],
    keranjang_qty: list[int],
    keranjang_subtotal: list[int],
    total_tagihan: int,
    uang_bayar: int,
    uang_kembalian: int,
) -> None:
    out.write(("=" * LEBAR_STRUK) + "\n")
    out.write("          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n")
    out.write("     Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton\n")
    out.write(("=" * LEBAR_STRUK) + "\n")
    out.write(f"No. Transaksi : {nomor_transaksi}\n")
    out.write(f"Kasir         : {kasir_bertugas}\n")
    out.write(("-" * LEBAR_STRUK) + "\n")
    out.write("Rincian Belanja:\n")

    for i, idx_barang in enumerate(keranjang_indeks):
        item = etalase[idx_barang]
        out.write(f"{i + 1}. {item.get_nama()}\n")
        out.write(
            f"   {keranjang_qty[i]} x {format_rupiah(item.get_harga()):<11} "
            f"= {format_rupiah(keranjang_subtotal[i])}\n"
        )

    out.write(("-" * LEBAR_STRUK) + "\n")
    out.write(f"Total Tagihan : {format_rupiah(total_tagihan)}\n")
    out.write(f"Uang Dibayar  : {format_rupiah(uang_bayar)}\n")
    out.write(f"Uang Kembalian: {format_rupiah(uang_kembalian)}\n")
    out.write(("=" * LEBAR_STRUK) + "\n")
    out.write("Terima kasih telah berbelanja di Warung Makmur Jaya!\n")
    out.write("Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026\n")
    out.write(("=" * LEBAR_STRUK) + "\n")
    out.flush()


def ekspor_struk_ke_berkas(
    nama_berkas_struk: str,
    nomor_transaksi: str,
    kasir_bertugas: str,
    etalase: list[Barang],
    keranjang_indeks: list[int],
    keranjang_qty: list[int],
    keranjang_subtotal: list[int],
    total_tagihan: int,
    uang_bayar: int,
    uang_kembalian: int,
) -> None:
    try:
        # [Baru 3a10] Context manager 'with open(..., newline="\n")' menjamin EOL LF (\n) & auto-close aman
        with open(nama_berkas_struk, "w", encoding="utf-8", newline="\n") as berkas:
            tulis_isi_struk(
                berkas,
                nomor_transaksi,
                kasir_bertugas,
                etalase,
                keranjang_indeks,
                keranjang_qty,
                keranjang_subtotal,
                total_tagihan,
                uang_bayar,
                uang_kembalian,
            )
        print(f"[INFO] Nota resmi berhasil diekspor ke '{nama_berkas_struk}'")
    except OSError:
        print(f"[PERINGATAN] Gagal membuat berkas struk '{nama_berkas_struk}'.")


def proses_pembayaran_tunai(total_tagihan: int) -> int:
    while True:
        try:
            raw_bayar = input("Masukkan Uang Tunai Pembayaran (Rp): ")
        except EOFError:
            return total_tagihan

        try:
            uang_bayar = int(raw_bayar.strip())
        except ValueError:
            print("[PERINGATAN] Nominal pembayaran harus berupa angka!")
            continue

        if uang_bayar < total_tagihan:
            selisih_kurang = total_tagihan - uang_bayar
            print(
                f"[PERINGATAN] Uang kurang sebesar {format_rupiah(selisih_kurang)}"
                "! Silakan bayar pas atau lebih."
            )
            continue
        return uang_bayar


# ============================================================================
# BAGIAN 4: ORKESTRATOR SESI TRANSAKSI & REKAPITULASI SHIFT
# ============================================================================

def jalankan_sesi_transaksi(no_pelanggan: int, etalase: list[Barang], kasir_bertugas: str) -> int:
    print(f"\n>>> MEMULAI TRANSAKSI KONSUMEN #{no_pelanggan} <<<")

    # Struktur pembantu prosedural di luar Class (belum dipecah jadi objek transaksi di 3a10)
    keranjang_indeks: list[int] = []
    keranjang_qty: list[int] = []
    keranjang_subtotal: list[int] = []
    jumlah_produk = len(etalase)

    while True:
        tampilkan_etalase(etalase)
        try:
            raw_pilihan = input(f"Pilih Nomor Barang (1-{jumlah_produk}) atau 0 untuk Selesai: ")
        except EOFError:
            break

        try:
            pilihan = int(raw_pilihan.strip())
        except ValueError:
            print(f"[PERINGATAN] Pilihan produk tidak valid! Masukkan angka 0-{jumlah_produk}.")
            continue

        if pilihan == 0:
            if not keranjang_indeks:
                print("[PERINGATAN] Keranjang masih kosong! Silakan pilih barang terlebih dahulu.")
                continue
            break

        if pilihan < 1 or pilihan > jumlah_produk:
            print(f"[PERINGATAN] Nomor barang tidak valid! Silakan pilih angka 1-{jumlah_produk}.")
            continue

        idx_barang = pilihan - 1
        # [Baru 3a10] Python otomatis mengikat referensi objek asli di Heap tanpa perlu simbol '&' seperti C++
        target = etalase[idx_barang]

        try:
            raw_qty = input(f"Masukkan Kuantitas Beli untuk [{target.get_nama()}]: ")
        except EOFError:
            break

        try:
            qty_beli = int(raw_qty.strip())
        except ValueError:
            print("[PERINGATAN] Kuantitas harus berupa angka bulat positif!")
            continue

        if qty_beli <= 0:
            print("[PERINGATAN] Kuantitas harus lebih dari 0! Silakan pilih ulang barang.")
            continue

        qty_sudah_di_keranjang = hitung_qty_di_keranjang(keranjang_indeks, keranjang_qty, idx_barang)
        if not target.is_stok_cukup(qty_sudah_di_keranjang + qty_beli):
            sisa_efektif = target.get_stok() - qty_sudah_di_keranjang
            print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {sisa_efektif}.")
            continue

        keranjang_indeks.append(idx_barang)
        keranjang_qty.append(qty_beli)
        keranjang_subtotal.append(target.get_harga() * qty_beli)
        print(f"[OK] {qty_beli} unit [{target.get_nama()}] berhasil dimasukkan ke keranjang belanja.")

    if not keranjang_indeks:
        return 0

    total_tagihan = sum(keranjang_subtotal)
    cetak_ringkasan_keranjang(etalase, keranjang_indeks, keranjang_qty, keranjang_subtotal, total_tagihan)
    uang_bayar = proses_pembayaran_tunai(total_tagihan)
    uang_kembalian = uang_bayar - total_tagihan

    # Mutasi stok in-place langsung pada objek Barang asli via referensi list
    for i, idx_barang in enumerate(keranjang_indeks):
        target = etalase[idx_barang]
        target.kurangi_stok(keranjang_qty[i])

    nomor_transaksi = buat_nomor_transaksi(no_pelanggan)
    nama_berkas_struk = f"struk_{nomor_transaksi}.txt"

    print()
    tulis_isi_struk(
        sys.stdout,
        nomor_transaksi,
        kasir_bertugas,
        etalase,
        keranjang_indeks,
        keranjang_qty,
        keranjang_subtotal,
        total_tagihan,
        uang_bayar,
        uang_kembalian,
    )
    ekspor_struk_ke_berkas(
        nama_berkas_struk,
        nomor_transaksi,
        kasir_bertugas,
        etalase,
        keranjang_indeks,
        keranjang_qty,
        keranjang_subtotal,
        total_tagihan,
        uang_bayar,
        uang_kembalian,
    )
    return total_tagihan


def konfirmasi_pelanggan_berikutnya() -> int:
    while True:
        try:
            raw_pilihan = input("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
        except EOFError:
            return 0

        try:
            pilihan = int(raw_pilihan.strip())
        except ValueError:
            print("[PERINGATAN] Masukan tidak valid! Masukkan angka 1 atau 0.")
            continue

        if pilihan in (0, 1):
            return pilihan
        print("[PERINGATAN] Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir).")


def cetak_laporan_rekapitulasi_shift(total_pelanggan: int, total_omset: int, etalase: list[Barang]) -> None:
    print()
    cetak_garis_pemisah("=", LEBAR_GARIS_UTAMA)
    print("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
    cetak_garis_pemisah("=", LEBAR_GARIS_UTAMA)
    print(f"Total Pelanggan Terlayani : {total_pelanggan} Orang")
    print(f"Total Omset Penjualan     : {format_rupiah(total_omset)}")
    print("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
    cetak_garis_pemisah("-", LEBAR_TABEL_REKAP)
    print("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok | Status      |")
    cetak_garis_pemisah("-", LEBAR_TABEL_REKAP)

    for i, item in enumerate(etalase):
        status_stok = "STOK KRITIS" if item.get_stok() <= BATAS_STOK_KRITIS else "Aman"
        print(
            f"| {i + 1:>2} | {item.get_kode():<6} | {item.get_nama():<32} "
            f"| {item.get_kategori():<18} | {item.get_stok():>9} | {status_stok:<11} |"
        )
    cetak_garis_pemisah("-", LEBAR_TABEL_REKAP)


# ============================================================================
# BAGIAN 5: CLEAN MAIN ARCHITECTURE (ORKESTRATOR TINGKAT TINGGI <= 35 BARIS)
# ============================================================================

def main() -> None:
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa  = "Budi Santoso"
    npmMahasiswa   = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram   = "Versi 3a10"

    tampilkan_header_program(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
    etalase = inisialisasi_etalase_toko()

    total_pelanggan = 0
    total_omset = 0
    lanjut_sesi = 1

    # Idiom while menggantikan 'do-while' C++ karena kondisi lanjut_sesi = 1 di awal
    while lanjut_sesi == 1:
        total_pelanggan += 1
        total_omset += jalankan_sesi_transaksi(total_pelanggan, etalase, namaPengembang)
        lanjut_sesi = konfirmasi_pelanggan_berikutnya()

    cetak_laporan_rekapitulasi_shift(total_pelanggan, total_omset, etalase)
    tampilkan_footer_program(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)


if __name__ == "__main__":
    main()

"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & ATURAN 21)
============================================================================
1. Rangkuman Alur Eksekusi Program:
   - main() menyiapkan identitas developer & template identitas mahasiswa,
     mencetak Header Program, lalu memanggil inisialisasi_etalase_toko()
     untuk menginstansiasi 4 objek `Barang` ke dalam `list[Barang] etalase`.
   - Loop `while lanjut_sesi == 1:` melayani sesi kasir multi-pelanggan via
     jalankan_sesi_transaksi():
     * Menampilkan etalase melalui delegasi `item.tampilkan_baris(i + 1)`.
     * Memvalidasi pilihan menu, keranjang kosong, kuantitas > 0, dan
       kecukupan stok langsung pada objek lewat `target.is_stok_cukup(...)`.
     * Mengawal pembayaran tunai agar tidak kurang dari tagihan.
     * Memotong stok objek secara langsung di memori Heap lewat
       `target.kurangi_stok(qty)`.
     * Mencetak struk ke terminal (`sys.stdout`) dan mengekspornya ke berkas
       `struk_TRX261117-00N.txt` berakhiran baris `\n` (LF).
   - Setelah kasir memilih 0 (Tutup Kasir), cetak_laporan_rekapitulasi_shift()
     mengaudit sisa stok tiap objek (<= 10 ditandai STOK KRITIS) dan
     tampilkan_footer_program() menutup eksekusi program dengan tertib.

2. Deep-Dive Fitur & Pustaka Baru yang Diperkenalkan (Aturan 21 & Aturan 13):
   - `class Barang` & Konstruktor `__init__(self, ...)`:
     Berbeda dengan C++ yang memakai nama class (`Barang(...)`) sebagai
     konstruktor dan pointer `this->`, Python memisahkan pembuatan objek
     dengan method dunder `__init__` dan meneruskan referensi objek aktif
     secara eksplisit sebagai parameter pertama bernama `self`.
   - Data Hiding via Name Mangling (`self.__stok`):
     Python menganut filosofi *"We are all consenting adults"*, sehingga tidak
     ada keyword `private` seketat C++. Namun memberi dua garis bawah di depan
     nama atribut (`__stok`) membuat interpreter Python otomatis mengubah nama
     internalnya menjadi `_Barang__stok`, sehingga akses langsung `b.__stok`
     dari luar class akan memicu `AttributeError`.
   - Reference Semantics Bawaan (`target = etalase[idx_barang]`):
     Di C++, `Barang target = etalase[i]` menyalin nilai objek (Value Semantics)
     sehingga butuh `Barang& target` untuk mutasi in-place. Di Python, seluruh
     nilai objek berada di Heap dan variabel hanyalah label/referensi menuju
     objek tersebut. Maka `target.kurangi_stok()` otomatis memodifikasi objek
     asli di dalam `etalase` tanpa operator `&`.
   - `import sys` & `from typing import TextIO`:
     Memungkinkan `tulis_isi_struk(out: TextIO, ...)` bersifat polimorfik
     sederhana: menerima `sys.stdout` (terminal) maupun objek file hasil
     `open(..., newline="\n")` layaknya `std::ostream&` di C++.
   - `try ... except ValueError / EOFError` pada `input()`:
     Menggantikan `!(cin >> angka)` dan `cin.ignore()` di C++. Karena `input()`
     membaca satu baris penuh sebagai `str`, kegagalan konversi `int(...)`
     langsung ditangani `except ValueError` tanpa meninggalkan token sisa di
     buffer stdin.

3. Potensi Kesalahan Pemula (Common Pitfalls):
   - Lupa Parameter `self` pada Method Class:
     Menulis `def get_stok():` tanpa `self` di dalam `class Barang` akan memicu
     `TypeError: Barang.get_stok() takes 0 positional arguments but 1 was given`
     saat dipanggil lewat `item.get_stok()`.
   - Mengakses `self.__stok` dari Luar Class atau Lupa Mengisi via `set_stok()`:
     Mencoba `target.__stok = 10` dari luar class di Python TIDAK mengubah
     atribut privat `_Barang__stok`, melainkan diam-diam menciptakan atribut
     publik baru bernama `__stok` pada instance tersebut! Gunakan `set_stok()`.
   - Menyalin List/Objek Tidak Sengaja (`copy.deepcopy`) atau Salah Urutan Guard:
     Validasi `qty_beli <= 0` harus dievaluasi sebelum `target.is_stok_cukup()`
     agar input `0` menampilkan pesan validasi kuantitas, bukan pesan stok habis.
   - Lupa `newline="\n"` pada `open()` di Windows:
     Tanpa `newline="\n"`, Python di Windows mengubah `\n` menjadi `\r\n`
     (CRLF) sehingga isi berkas struk `.txt` berbeda secara byte-for-byte
     dengan standar EOL `\n` (LF).
============================================================================
"""
