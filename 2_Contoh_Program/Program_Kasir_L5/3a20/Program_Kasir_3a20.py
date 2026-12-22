# -*- coding: utf-8 -*-
"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a20 (PYTHON)
============================================================================
Nama Program  : Program_Kasir_3a20.py
Versi Program : Versi 3a20 (Dekomposisi Objek Transaksi & Kolaborasi Multi-Class)

Deskripsi & Evolusi dari Versi 3a10 ke Versi 3a20:
Pada Versi 3a10, kita baru membungkus data produk ke dalam satu class mandiri
('Barang'), sementara keranjang belanja dan pelunasan masih dikerjakan oleh
fungsi prosedural biasa di luar class. Pada Versi 3a20 ini, arsitektur sistem
berevolusi menjadi PBO kolaboratif penuh (Multi-Class Object Collaboration):

1. Dekomposisi Entitas Transaksi (Separation of Concerns):
   Sistem dibagi menjadi 3 class berkohesi tinggi:
   - Class 'Barang'      : Mengelola data master produk, harga, dan mutasi stok.
   - Class 'ItemBelanja' : Mewakili satu baris belanja di keranjang.
   - Class 'Transaksi'   : Mengelola seluruh siklus nota, pembayaran, & cetak struk.
2. Relasi Asosiasi (ItemBelanja -> Barang) via Referensi Objek Heap:
   Berbeda dengan C++ yang membutuhkan 'std::shared_ptr<Barang>' agar tidak
   terjadi penyalinan nilai (copy by value), di Python setiap variabel dan atribut
   objek OTOMATIS menyimpan referensi ke objek fisik 'Barang' di memori heap.
3. Relasi Agregasi (Transaksi o-- * ItemBelanja):
   'Transaksi' menampung kumpulan objek 'ItemBelanja' secara dinamis memakai
   wadah list Python ('List[ItemBelanja]') sebagai atribut non-publik (_daftar_item).
4. Delegasi Pesan Antar-Objek (Message Passing):
   - 'ItemBelanja.hitung_subtotal()' meminta harga dari 'self._barang.get_harga()'.
   - 'Transaksi.hitung_total_tagihan()' menjumlahkan 'item.hitung_subtotal()'.
   - 'Transaksi.proses_pelunasan()' memerintahkan 'barang.kurangi_stok()'.
5. Katalog Master Dosen (4 Produk Acak Non-Sekuensial - Missing Code Baseline):
   - BRG06 : Kopi Bubuk Robusta Lampung 250 g (Minuman)            - Rp 18.000 | Stok: 30
   - BRG01 : Beras Ramos Pandan Wangi 5 kg    (Sembako)            - Rp 68.000 | Stok: 25
   - BRG14 : Saus Sambal Ekstra Pedas 335 ml  (Bumbu Dapur)        - Rp 15.000 | Stok: 35
   - BRG19 : Cairan Pencuci Piring 750 ml     (Perlengkapan Rumah) - Rp 14.000 | Stok: 45
6. Kepatuhan Clean Main Architecture (< 35 Baris Kode):
   Fungsi main() tetap super ramping karena logika bisnis didelegasikan ke objek.

Catatan Edukasi Standar Penamaan Internasional (Naming Conventions - PEP 8):
Mengacu pada panduan gaya resmi komunitas Python (PEP 8 - Style Guide for Python Code):
- Nama Berkas    : PascalCase_Versi -> Program_Kasir_3a20.py (kesepakatan seri modul PBO)
- Nama Class     : PascalCase       -> Barang, ItemBelanja, Transaksi
  (Alasan: membedakan cetak biru tipe/class dari nama objek instansinya secara visual)
- Method & Fungsi: snake_case       -> get_kode, hitung_subtotal, tambah_item
  (Alasan: standar wajib PEP 8 agar konsisten dengan pustaka bawaan Python)
- Atribut/Variabel: snake_case      -> _no_transaksi, _daftar_item, total_omset
  (Alasan: huruf kecil bergaris bawah mudah dibaca; awalan '_' menandai atribut privat)
- Konstanta      : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
  (Alasan: sinyal visual kuat bagi developer bahwa nilai bersifat tetap/baca-saja)
============================================================================
"""

# Pustaka 'sys' menyediakan akses ke objek sistem runtime seperti 'sys.stdout'
# (padanan std::cout / std::ostream di C++ untuk aliran keluaran teks standar).
import sys

# Pustaka 'typing' (First-Introduction Deep-Dive di Footer): Python bertipe dinamis,
# namun type hints 'List', 'Optional', dan 'TextIO' membantu memetakan tipe seperti
# di C++ (std::vector, pointer nullable, dan std::ostream&) agar kode mudah diaudit.
from typing import List, Optional, TextIO


# ============================================================================
# KONFIGURASI IDENTITAS & UTILITAS FORMAT (Bukan State Transaksi)
# ============================================================================
# Catatan: Identitas ini hanya konstanta tampilan untuk Header & Footer.
# Di Python, konstanta ditulis UPPER_SNAKE_CASE (PEP 8) — setara dengan
# namaMahasiswa, npmMahasiswa, dan kelasMahasiswa pada baseline C++.
# Mahasiswa wajib mengganti template identitas mahasiswa dengan data diri asli.
NAMA_PENGEMBANG = "Rakhmat Dedi G"
VERSI_PROGRAM   = "Versi 3a20"
NAMA_MAHASISWA  = "Budi Santoso"
NPM_MAHASISWA   = "22081010099"
KELAS_MAHASISWA = "IF-26-PBO"


def format_rupiah(nominal: int) -> str:
    """Memformat bilangan bulat menjadi pemisah ribuan titik ala Rupiah (104000 -> '104.000')."""
    # Format f-string '{nominal:,}' memberi koma ribuan ala US (104,000),
    # lalu .replace(',', '.') menukarnya menjadi titik agar identik dengan C++.
    return f"{nominal:,}".replace(",", ".")


def cetak_garis_pemisah(karakter: str, panjang: int) -> None:
    """Mencetak garis pemisah horizontal; di Python string dapat dikalikan integer (str * int)."""
    # Di C++ kita menulis std::string(panjang, karakter); di Python cukup karakter * panjang!
    print(karakter * panjang)


# ============================================================================
# CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
# ============================================================================
# Catatan PBO (Aturan 13): Variabel di dalam class disebut 'Atribut' (state),
# sedangkan fungsi yang melekat pada objek class disebut 'Method' (behavior).
# Di Python, print() adalah padanan std::cout << pada C++, dan Python tidak
# memakai deklarasi tipe wajib (dynamic typing), hanya anotasi opsional (type hints).

class Barang:
    """Cetak biru entitas master produk Warung Makmur Jaya."""

    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int) -> None:
        # Di Python, konstruktor bernama __init__ dan wajib menerima 'self' (padanan 'this' di C++).
        # Awalan '_' (single underscore) adalah konvensi PEP 8 untuk atribut non-publik (private).
        self._kode: str = kode
        self._nama: str = nama
        self._kategori: str = kategori
        self._harga: int = max(0, harga)
        self._stok: int = max(0, stok)

    # Accessor Methods (Getters): membaca atribut non-publik secara aman
    def get_kode(self) -> str:
        return self._kode

    def get_nama(self) -> str:
        return self._nama

    def get_kategori(self) -> str:
        return self._kategori

    def get_harga(self) -> int:
        return self._harga

    def get_stok(self) -> int:
        return self._stok

    # Mutator Method (Setter) dengan penjaga agar stok tidak bisa diisi angka minus
    def set_stok(self, stok_baru: int) -> None:
        if stok_baru >= 0:
            self._stok = stok_baru

    # Validasi ketersediaan stok sebelum barang masuk keranjang atau dipotong
    def is_stok_cukup(self, kuantitas: int) -> bool:
        return kuantitas > 0 and kuantitas <= self._stok

    # Mutasi pemotongan stok langsung di dalam objek master saat transaksi lunas
    def kurangi_stok(self, kuantitas: int) -> None:
        if self.is_stok_cukup(kuantitas):
            self._stok -= kuantitas

    # Mencetak satu baris info produk pada tabel etalase
    def tampilkan_baris(self, no_urut: int) -> None:
        # Cara baca f-string alignment (padanan setw/left/right di C++ <iomanip>):
        # :>2  = rata kanan (right) lebar 2 karakter
        # :<32 = rata kiri (left) lebar 32 karakter
        # :>9  = rata kanan lebar 9 karakter untuk string nominal Rupiah
        print(
            f"| {no_urut:>2} "
            f"| {self._kode:<6} "
            f"| {self._nama:<32} "
            f"| {self._kategori:<18} "
            f"| Rp {format_rupiah(self._harga):>9} "
            f"| {self._stok:>4} |"
        )


# ============================================================================
# CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
# ============================================================================
# Komparasi C++ (Aturan 13): Di C++, kita wajib membungkus Barang dengan
# std::shared_ptr<Barang> agar tidak tercetak salinan objek baru saat masuk
# keranjang. Di Python, SEMUA objek hidup di heap dan variabel 'self._barang'
# otomatis menyimpan referensi (pointer pintar) ke objek Barang yang asli!
# Jadi saat stok dipotong lewat referensi ini, stok di etalase ikut berkurang.

class ItemBelanja:
    """Mewakili satu baris item belanja yang terasosiasi ke satu objek Barang."""

    def __init__(self, barang: Optional[Barang], kuantitas: int) -> None:
        self._barang: Optional[Barang] = barang
        self._kuantitas: int = max(0, kuantitas)

    def get_barang(self) -> Optional[Barang]:
        return self._barang

    def get_kuantitas(self) -> int:
        return self._kuantitas

    def set_kuantitas(self, kuantitas_baru: int) -> None:
        if kuantitas_baru > 0:
            self._kuantitas = kuantitas_baru

    # Message Passing / Delegation: ItemBelanja bertanya harga ke objek Barang
    def hitung_subtotal(self) -> int:
        if self._barang is None:
            return 0
        return self._barang.get_harga() * self._kuantitas

    # Mencetak 1 baris ringkasan item keranjang belanja
    def tampilkan_baris_item(self, no_urut: int) -> None:
        if self._barang is None:
            return
        print(
            f"{no_urut}. {self._barang.get_nama():<32} "
            f"x {self._kuantitas:>3} "
            f"@ Rp {format_rupiah(self._barang.get_harga()):>7} "
            f"= Rp {format_rupiah(self.hitung_subtotal()):>9}"
        )


# ============================================================================
# CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
# ============================================================================
# Class Transaksi adalah "wadah nota" yang mengelola sekumpulan ItemBelanja,
# menghitung total, memvalidasi uang tunai, melunasi & memotong stok, lalu cetak struk.

class Transaksi:
    """Pengelola siklus transaksi kasir yang mengagregasi daftar ItemBelanja."""

    def __init__(self, no_transaksi: str) -> None:
        self._no_transaksi: str = no_transaksi
        self._daftar_item: List[ItemBelanja] = []  # Padanan std::vector<ItemBelanja> di C++
        self._uang_bayar: int = 0

    # Helper privat (awalan '_') agar logika ringkasan pembayaran layar & file tetap DRY.
    # Parameter 'aliran: TextIO' bisa diisi sys.stdout (layar) atau handle file (padanan ostream& C++).
    def _tulis_ringkasan_pembayaran(self, aliran: TextIO) -> None:
        aliran.write(f"Total Tagihan         : Rp {format_rupiah(self.hitung_total_tagihan())}\n")
        aliran.write(f"Uang Dibayar          : Rp {format_rupiah(self._uang_bayar)}\n")
        aliran.write(f"Uang Kembalian        : Rp {format_rupiah(self.hitung_kembalian())}\n")

    def get_no_transaksi(self) -> str:
        return self._no_transaksi

    def get_daftar_item(self) -> List[ItemBelanja]:
        # Mengembalikan salinan daftar (shallow copy) agar pemanggil luar tidak memutasi list internal
        return list(self._daftar_item)

    def get_uang_bayar(self) -> int:
        return self._uang_bayar

    # Menjaga nominal uang bayar agar selalu >= 0
    def set_uang_bayar(self, nominal: int) -> None:
        self._uang_bayar = nominal if nominal >= 0 else 0

    def is_keranjang_kosong(self) -> bool:
        return len(self._daftar_item) == 0

    # Memasukkan item ke keranjang dengan pengecekan kumulatif stok barang yang sama
    def tambah_item(self, barang: Optional[Barang], kuantitas: int) -> bool:
        if barang is None or kuantitas <= 0:
            return False
        total_qty_barang_ini = kuantitas
        for item in self._daftar_item:
            # Operator 'is' membandingkan identitas alamat memori objek (seperti shared_ptr == di C++)
            if item.get_barang() is barang:
                total_qty_barang_ini += item.get_kuantitas()
        if not barang.is_stok_cukup(total_qty_barang_ini):
            return False
        self._daftar_item.append(ItemBelanja(barang, kuantitas))
        return True

    # Delegasi berantai: Transaksi meminta setiap ItemBelanja menghitung subtotalnya
    def hitung_total_tagihan(self) -> int:
        return sum(item.hitung_subtotal() for item in self._daftar_item)

    def is_pembayaran_cukup(self) -> bool:
        return (not self.is_keranjang_kosong()) and self._uang_bayar >= self.hitung_total_tagihan()

    def hitung_kembalian(self) -> int:
        total = self.hitung_total_tagihan()
        return (self._uang_bayar - total) if self._uang_bayar >= total else 0

    # Eksekusi pelunasan: memerintahkan setiap objek Barang memotong stoknya
    def proses_pelunasan(self) -> None:
        if not self.is_pembayaran_cukup():
            return
        for item in self._daftar_item:
            barang = item.get_barang()
            if barang is not None:
                barang.kurangi_stok(item.get_kuantitas())

    def cetak_ringkasan_keranjang(self) -> None:
        print("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):")
        cetak_garis_pemisah("-", 70)
        for i, item in enumerate(self._daftar_item):
            item.tampilkan_baris_item(i + 1)
        cetak_garis_pemisah("-", 70)
        print(f"TOTAL TAGIHAN BELANJA : Rp {format_rupiah(self.hitung_total_tagihan())}")

    def cetak_struk(self) -> None:
        print("\n" + ("=" * 60))
        print("          STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        print("=" * 60)
        print(f"No. Transaksi         : {self._no_transaksi}")
        print("Waktu Transaksi       : 20/11/2026 14:00 WIB")
        cetak_garis_pemisah("-", 60)
        for i, item in enumerate(self._daftar_item):
            item.tampilkan_baris_item(i + 1)
        cetak_garis_pemisah("-", 60)
        self._tulis_ringkasan_pembayaran(sys.stdout)
        print("=" * 60)

    def ekspor_nota_berkas(self, nama_berkas: str) -> None:
        # Blok 'with open(...) as berkas:' adalah Context Manager (padanan RAII ofstream di C++)
        # yang menjamin file otomatis ditutup rapi walau terjadi error penulisan.
        try:
            with open(nama_berkas, "w", encoding="utf-8") as berkas:
                berkas.write("========================================================================\n")
                berkas.write("             WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
                berkas.write("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
                berkas.write("========================================================================\n")
                berkas.write(f"No. Transaksi         : {self._no_transaksi}\n")
                berkas.write("Waktu Transaksi       : 20/11/2026 14:00 WIB\n")
                berkas.write(f"Kasir / Engine        : PBO {VERSI_PROGRAM} (Barang, ItemBelanja, Transaksi)\n")
                berkas.write(
                    f"Identitas             : {NAMA_PENGEMBANG} | {NAMA_MAHASISWA} "
                    f"({NPM_MAHASISWA} / {KELAS_MAHASISWA})\n"
                )
                berkas.write("------------------------------------------------------------------------\n")
                berkas.write(
                    f"{'Nama Barang':<33}| "
                    f"{'Qty':>3} | "
                    f"{'Harga':<12} | "
                    f"{'Subtotal':<13}\n"
                )
                berkas.write("------------------------------------------------------------------------\n")
                for item in self._daftar_item:
                    b = item.get_barang()
                    if b is None:
                        continue
                    berkas.write(
                        f"{b.get_nama():<33}| "
                        f"{item.get_kuantitas():>3} | "
                        f"Rp {format_rupiah(b.get_harga()):>9} | "
                        f"Rp {format_rupiah(item.hitung_subtotal()):>10}\n"
                    )
                berkas.write("------------------------------------------------------------------------\n")
                self._tulis_ringkasan_pembayaran(berkas)
                berkas.write("========================================================================\n")
                berkas.write("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
                berkas.write("                    Terima Kasih Atas Kunjungan Anda!\n")
            print(f"[INFO] Nota resmi berhasil diekspor ke '{nama_berkas}'")
        except OSError:
            print(f"[PERINGATAN] Gagal menulis nota ke berkas '{nama_berkas}'.")


# ============================================================================
# MODUL ANTARMUKA KONSOL & ORKESTRADOR SESI KASIR
# ============================================================================

def tampilkan_header_program() -> None:
    cetak_garis_pemisah("=", 80)
    print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)")
    print("       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)")
    print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    cetak_garis_pemisah("=", 80)
    print(f"Identitas Pengembang : {NAMA_PENGEMBANG}")
    cetak_garis_pemisah("-", 80)
    print("Identitas Mahasiswa  :")
    print(f"Nama          : {NAMA_MAHASISWA}")
    print(f"NPM           : {NPM_MAHASISWA}")
    print(f"Kelas         : {KELAS_MAHASISWA}")
    print(f"Versi Program : {VERSI_PROGRAM}")
    cetak_garis_pemisah("-", 80)


def tampilkan_footer_program() -> None:
    cetak_garis_pemisah("=", 80)
    print("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
    print("         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.")
    print(f"Pengembang : {NAMA_PENGEMBANG}")
    print(f"Mahasiswa  : {NAMA_MAHASISWA} | NPM: {NPM_MAHASISWA} | Kelas: {KELAS_MAHASISWA}")
    print(f"Versi Program : {VERSI_PROGRAM}")
    cetak_garis_pemisah("=", 80)


# Inisialisasi tepat 4 barang acak master dosen ke memori heap sebagai List[Barang]
def inisialisasi_katalog() -> List[Barang]:
    return [
        Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30),
        Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25),
        Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml", "Bumbu Dapur", 15000, 35),
        Barang("BRG19", "Cairan Pencuci Piring 750 ml", "Perlengkapan Rumah", 14000, 45),
    ]


def tampilkan_tabel_etalase(etalase: List[Barang]) -> None:
    print("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):")
    cetak_garis_pemisah("-", 93)
    print("| No | Kode   | Nama Produk                      | Kategori           | Harga Satuan | Stok |")
    cetak_garis_pemisah("-", 93)
    for i, barang in enumerate(etalase):
        barang.tampilkan_baris(i + 1)
    cetak_garis_pemisah("-", 93)


def buat_nomor_transaksi(urutan: int) -> str:
    # Specifier ':03d' mengisi nol di depan hingga 3 digit (padanan setfill('0') << setw(3) di C++)
    return f"TRX261120-{urutan:03d}"


def layani_transaksi_pelanggan(no_urut_transaksi: int, etalase: List[Barang]) -> int:
    print(f"\n>>> MEMULAI TRANSAKSI KONSUMEN #{no_urut_transaksi} <<<")
    trx = Transaksi(buat_nomor_transaksi(no_urut_transaksi))

    # Loop entri produk ke keranjang belanja milik objek Transaksi
    while True:
        tampilkan_tabel_etalase(etalase)
        # Di Python, input() melempar ValueError jika user salah ketik teks non-angka
        # (pengganti mekanisme cin.clear() + cin.ignore() pada <limits> C++).
        try:
            pilihan = int(input(f"Pilih Nomor Barang (1-{len(etalase)}) atau 0 untuk Selesai: ").strip())
        except EOFError:
            return 0
        except ValueError:
            print("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.")
            continue

        if pilihan == 0:
            if trx.is_keranjang_kosong():
                print("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.")
                continue
            break

        if pilihan < 1 or pilihan > len(etalase):
            print(f"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {len(etalase)}.")
            continue

        target = etalase[pilihan - 1]
        try:
            qty = int(input(f"Masukkan Kuantitas Beli untuk [{target.get_nama()}]: ").strip())
        except EOFError:
            return 0
        except ValueError:
            print("[GALAT] Kuantitas harus bilangan bulat positif!")
            continue

        if qty <= 0:
            print("[GALAT] Kuantitas harus bilangan bulat positif!")
            continue

        if not trx.tambah_item(target, qty):
            print(
                f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] "
                f"adalah {target.get_stok()}."
            )
            continue

        print(f"[OK] {qty} unit [{target.get_nama()}] berhasil dimasukkan ke keranjang belanja.")

    trx.cetak_ringkasan_keranjang()

    # Loop guarding pembayaran tunai hingga nominal uang cukup
    while True:
        try:
            bayar = int(input("\nMasukkan Uang Tunai Pembayaran (Rp): ").strip())
        except EOFError:
            return 0
        except ValueError:
            print("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.")
            continue

        if bayar < 0:
            print("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.")
            continue

        trx.set_uang_bayar(bayar)
        if trx.is_pembayaran_cukup():
            break

        kekurangan = trx.hitung_total_tagihan() - trx.get_uang_bayar()
        print(
            f"[PERINGATAN] Uang kurang sebesar Rp {format_rupiah(kekurangan)}! "
            f"Silakan bayar pas atau lebih."
        )

    # Pelunasan memicu mutasi stok barang, cetak struk terminal, dan ekspor berkas .txt
    trx.proses_pelunasan()
    trx.cetak_struk()
    trx.ekspor_nota_berkas(f"struk_{trx.get_no_transaksi()}.txt")

    return trx.hitung_total_tagihan()


def konfirmasi_lanjut_sesi() -> bool:
    try:
        jawab = input("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ").strip()
        return int(jawab) == 1
    except (EOFError, ValueError):
        return False


def tampilkan_rekapitulasi_shift(total_pelanggan: int, total_omset: int, etalase: List[Barang]) -> None:
    print("\n" + ("=" * 80))
    print("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
    print("=" * 80)
    print(f"Total Pelanggan Terlayani : {total_pelanggan} Orang")
    print(f"Total Omset Penjualan     : Rp {format_rupiah(total_omset)}")
    print("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
    cetak_garis_pemisah("-", 83)
    print("| No | Kode   | Nama Produk                      | Kategori           | Sisa Stok |")
    cetak_garis_pemisah("-", 83)
    for i, b in enumerate(etalase):
        print(
            f"| {i + 1:>2} "
            f"| {b.get_kode():<6} "
            f"| {b.get_nama():<32} "
            f"| {b.get_kategori():<18} "
            f"| {b.get_stok():>9} |"
        )
    cetak_garis_pemisah("-", 83)


# ============================================================================
# FUNGSI UTAMA: CLEAN MAIN ARCHITECTURE (< 35 BARIS KODE)
# ============================================================================

def main() -> None:
    tampilkan_header_program()
    etalase = inisialisasi_katalog()

    total_pelanggan = 0
    total_omset = 0

    # Python tidak memiliki sintaks 'do-while' seperti C++; padanannya adalah 'while True' + 'break'
    while True:
        total_pelanggan += 1
        total_omset += layani_transaksi_pelanggan(total_pelanggan, etalase)
        if not konfirmasi_lanjut_sesi():
            break

    tampilkan_rekapitulasi_shift(total_pelanggan, total_omset, etalase)
    tampilkan_footer_program()


if __name__ == "__main__":
    main()


"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
============================================================================
1. Rangkuman Alur Eksekusi Program:
   main() -> tampilkan_header_program()
          -> inisialisasi_katalog() [instansiasi 4 objek Barang di heap]
          -> Loop Sesi Kasir (while True + break):
             a. Instansiasi Transaksi("TRX261120-00N")
             b. Loop Keranjang: pilih produk (1-4) & qty -> validasi stok
                -> trx.tambah_item(barang, qty)
             c. trx.cetak_ringkasan_keranjang() [delegasi ItemBelanja.hitung_subtotal()]
             d. Loop Pembayaran: validasi _uang_bayar >= hitung_total_tagihan()
             e. trx.proses_pelunasan() [memotong stok objek Barang asli di heap]
             f. trx.cetak_struk() & trx.ekspor_nota_berkas("struk_TRX...txt")
          -> tampilkan_rekapitulasi_shift() [audit omset & sisa stok etalase]
          -> tampilkan_footer_program() -> Selesai.

2. Catatan Teknis, Komparasi C++, & Deep-Dive Pustaka Baru ('sys' & 'typing'):
   - Referensi Objek Python vs std::shared_ptr<Barang> C++:
     * Di C++, variabel class secara default bertipe nilai (value semantics),
       sehingga harus dibungkus std::shared_ptr<Barang> agar objek tidak disalin.
     * Di Python, SEMUA objek dialokasikan di memori heap dan dikelola otomatis
       oleh mekanisme Reference Counting milik CPython (mirip cara kerja internal
       std::shared_ptr!). Atribut 'self._barang' otomatis menunjuk objek asli
       yang sama di etalase; operator 'is' memeriksa kesamaan alamat memori itu.
   - Dynamic Typing vs Static Typing & Pustaka 'typing' (List, Optional, TextIO):
     * C++ wajib menentukan tipe variabel saat kompilasi (statically typed).
     * Python bertipe dinamis (dynamically typed), artinya tipe dicek saat runtime.
     * Modul 'typing' menyediakan type hints seperti List[Barang], Optional[Barang]
       (boleh bernilai None, padanan null pointer), dan TextIO (aliran teks seperti
       std::ostream& pada C++ agar sys.stdout dan file open() bisa berbagi helper).
   - Penanganan Input Salah Ketik (try/except ValueError vs cin.clear/ignore):
     * Fungsi input() selalu mengembalikan str; konversi int(...) memicu ValueError
       bila user mengetik huruf tanpa membuat buffer stdin macet seperti cin C++.
   - Pengaman Daftar Internal (Defensive Shallow Copy):
     * Method get_daftar_item() mengembalikan list(self._daftar_item) sebagai
       padanan 'const vector<ItemBelanja>&' di C++, sehingga kode luar tidak bisa
       diam-diam melakukan .append() langsung tanpa lewat tambah_item().

3. Potensi Kesalahan Pemula (Common Pitfalls):
   - Lupa menulis parameter 'self' pada definisi method di dalam class:
     Berbeda dengan C++ yang menyembunyikan 'this', Python mewajibkan 'self'
     sebagai argumen pertama setiap instance method (jika lupa -> TypeError).
   - Mengira f"{nominal:,}" langsung memakai titik seperti format Rupiah Indonesia:
     Python standar memakai koma (18,000), sehingga wajib .replace(",", ".")
     agar identik dengan keluaran formatRupiah() C++.
   - Menyalin list dengan 'daftar_item = []' sebagai default argumen fungsi/class:
     Selalu inisialisasi list kosong di dalam __init__ (self._daftar_item = []),
     bukan sebagai default parameter, agar antar objek Transaksi tidak berbagi list.
   - Menggunakan '==' alih-alih 'is' untuk membandingkan None atau identitas objek:
     Di Python, pengecekan 'if barang is None' dan 'item.get_barang() is barang'
     lebih akurat dan sesuai standar PEP 8.
   - Mengakses atribut privat langsung (mis. b._stok = -5) atau menumpuk logika
     transaksi di dalam main(): Melanggar enkapsulasi dan Clean Main (< 35 baris).
============================================================================
"""
