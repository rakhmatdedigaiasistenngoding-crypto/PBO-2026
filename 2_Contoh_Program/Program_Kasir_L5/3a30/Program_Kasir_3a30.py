# -*- coding: utf-8 -*-
# region HEADER DOKUMENTASI & KONTEKS VERSI 3a30
"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3a30 (PYTHON)
============================================================================
Nama Program  : Program_Kasir_3a30.py
Versi Program : Versi 3a30 (Pure OOP Orchestration - Class Kasir / Controller)

Deskripsi & Evolusi dari Versi 3a20 ke Versi 3a30:
Pada Versi 3a20, kita sudah memodelkan domain produk dan keranjang lewat
3 class ('Barang', 'ItemBelanja', 'Transaksi'), tetapi seluruh alur sesi
kasir (menu, katalog, validasi input, penomoran nota, hingga rekapitulasi
shift) masih dijalankan oleh fungsi prosedural bebas di luar class.
Pada Versi 3a30 ini, program mencapai PBO Murni (*Pure OOP Orchestration*):

1. Penambahan Class ke-4 ('Kasir' sebagai Controller / Orchestrator):
   Seluruh fungsi prosedural luar pada 3a20 (`tampilkan_header_program`,
   `tampilkan_footer_program`, `inisialisasi_katalog`, `tampilkan_tabel_etalase`,
   `buat_nomor_transaksi`, `layani_transaksi_pelanggan`, `konfirmasi_lanjut_sesi`,
   `tampilkan_rekapitulasi_shift`, `format_rupiah`, `cetak_garis_pemisah`)
   dipindahkan ke dalam `class Kasir`. Tidak ada satupun fungsi top-level
   bebas di luar 4 class selain `def main() -> None:`.
2. Enkapsulasi Alur & State Shift di dalam Objek 'Kasir':
   - Atribut `_prefix_transaksi`, `_etalase`, `_total_pelanggan_terlayani`,
     dan `_total_omset_shift` dijaga sebagai state internal objek `Kasir`.
   - Helper teknis (`_inisialisasi_katalog`, `_buat_nomor_transaksi`,
     `_baca_bilangan_bulat`, `_konfirmasi_lanjut_sesi`, `_format_rupiah`,
     `_cetak_garis_pemisah`) disembunyikan sebagai method privat berawalan `_`.
3. Komparasi C++ (Baseline Learning):
   - Di C++, relasi `ItemBelanja -> Barang` dan `Kasir -> Barang` wajib
     memakai `std::shared_ptr<Barang>` agar tidak tersalin by-value. Di Python,
     semua objek otomatis dialokasikan di heap dan direferensikan lewat pointer
     pintar internal (Reference Counting).
   - `std::vector<ItemBelanja>` / `std::vector<std::shared_ptr<Barang>>`
     dipadankan dengan `List[ItemBelanja]` dan `List[Barang]`.
   - `std::cin` / `std::cout` dipadankan dengan `input()` dan `print()`.
4. Katalog Master Dosen (4 Produk Acak - Missing Code Baseline):
   - BRG11 : Biskuit Kelapa Kaleng 450 g               (Makanan Ringan)     - Rp 25.000 | Stok: 20
   - BRG04 : Tepung Terigu Serbaguna 1 kg              (Sembako)            - Rp 12.000 | Stok: 35
   - BRG13 : Kecap Manis Botol 600 ml                  (Bumbu Dapur)        - Rp 21.000 | Stok: 30
   - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml    (Perlengkapan Mandi) - Rp 24.000 | Stok: 25
5. Ultra-Clean Main Architecture (<= 15 Baris Kode):
   Fungsi `main()` cukup menginstansiasi `Kasir("TRX261130-")` lalu memanggil
   `kasir.jalankan_shift()`.

Catatan Edukasi Standar Penamaan Internasional (Naming Conventions - PEP 8):
Mengacu pada panduan resmi komunitas Python (PEP 8 - Style Guide for Python Code):
- Nama Berkas     : PascalCase_Versi -> Program_Kasir_3a30.py
- Nama Class      : PascalCase       -> Barang, ItemBelanja, Transaksi, Kasir
  (Alasan: membedakan cetak biru tipe/class dari variabel instansinya secara jelas)
- Method Publik   : snake_case       -> jalankan_shift, proses_satu_pelanggan
  (Alasan: standar resmi PEP 8 agar seragam dengan pustaka standar Python)
- Helper/Atribut Privat: _snake_case -> _inisialisasi_katalog, _etalase, _format_rupiah
  (Alasan: awalan '_' memberi sinyal konvensi internal/privat kepada developer lain)
- Konstanta       : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
  (Alasan: penanda visual bahwa nilai bersifat tetap/baca-saja)
============================================================================
"""
# endregion

import sys  # Menyediakan objek aliran teks 'sys.stdout' (padanan std::cout / std::ostream di C++).
from typing import List, Optional, TextIO, Tuple  # Fitur Baru 3a30: 'Tuple' memberi tipe ketat pada pasangan status EOF & nilai input.


# ============================================================================
# KONFIGURASI IDENTITAS PROGRAM (KONSTANTA TAMPILAN HEADER & FOOTER)
# ============================================================================
NAMA_PENGEMBANG = "Rakhmat Dedi G"
VERSI_PROGRAM   = "Versi 3a30"
NAMA_MAHASISWA  = "Budi Santoso"
NPM_MAHASISWA   = "22081010099"
KELAS_MAHASISWA = "IF-26-PBO"


# ============================================================================
# === MULAI LOGIKA PROGRAM UTAMA (4 CLASS PURE OOP + ULTRA-CLEAN MAIN) ===
# ============================================================================

# ============================================================================
# CLASS 1: BARANG (ENTITAS MASTER PRODUK TOKO)
# ============================================================================
class Barang:
    """Cetak biru entitas master produk Warung Makmur Jaya."""

    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int) -> None:
        self._kode: str = kode
        self._nama: str = nama
        self._kategori: str = kategori
        self._harga: int = max(0, harga)
        self._stok: int = max(0, stok)

    # Helper privat kecil di domain class agar pemformatan Rupiah tidak butuh fungsi global
    @staticmethod
    def _format_rupiah(nominal: int) -> str:
        return f"{nominal:,}".replace(",", ".")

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

    def set_stok(self, stok_baru: int) -> None:
        if stok_baru >= 0:
            self._stok = stok_baru

    def is_stok_cukup(self, kuantitas: int) -> bool:
        return kuantitas > 0 and kuantitas <= self._stok

    def kurangi_stok(self, kuantitas: int) -> None:
        if self.is_stok_cukup(kuantitas):
            self._stok -= kuantitas

    # Lebar kolom nama produk = 40 karakter agar muat "Sampo Rambut Anti Ketombe Botol 160 ml" (38 char)
    def tampilkan_baris(self, no_urut: int) -> None:
        print(
            f"| {no_urut:>2} "
            f"| {self._kode:<6} "
            f"| {self._nama:<40} "
            f"| {self._kategori:<18} "
            f"| Rp {self._format_rupiah(self._harga):>9} "
            f"| {self._stok:>4} |"
        )


# ============================================================================
# CLASS 2: ITEMBELANJA (RELASI ASOSIASI: ITEMBELANJA -> BARANG)
# ============================================================================
class ItemBelanja:
    """Mewakili satu baris item belanja yang terasosiasi ke satu objek Barang."""

    def __init__(self, barang: Optional[Barang], kuantitas: int) -> None:
        # Di Python, self._barang otomatis menunjuk objek Barang asli di heap (padanan std::shared_ptr<Barang> C++)
        self._barang: Optional[Barang] = barang
        self._kuantitas: int = max(0, kuantitas)

    @staticmethod
    def _format_rupiah(nominal: int) -> str:
        return f"{nominal:,}".replace(",", ".")

    def get_barang(self) -> Optional[Barang]:
        return self._barang

    def get_kuantitas(self) -> int:
        return self._kuantitas

    def set_kuantitas(self, kuantitas_baru: int) -> None:
        if kuantitas_baru > 0:
            self._kuantitas = kuantitas_baru

    def hitung_subtotal(self) -> int:
        if self._barang is None:
            return 0
        return self._barang.get_harga() * self._kuantitas

    def tampilkan_baris_item(self, no_urut: int) -> None:
        if self._barang is None:
            return
        print(
            f"{no_urut}. {self._barang.get_nama():<40} "
            f"x {self._kuantitas:>3} "
            f"@ Rp {self._format_rupiah(self._barang.get_harga()):>7} "
            f"= Rp {self._format_rupiah(self.hitung_subtotal()):>9}"
        )


# ============================================================================
# CLASS 3: TRANSAKSI (RELASI AGREGASI: TRANSAKSI o-- * ITEMBELANJA)
# ============================================================================
class Transaksi:
    """Pengelola siklus transaksi kasir yang mengagregasi daftar ItemBelanja."""

    def __init__(self, no_transaksi: str) -> None:
        self._no_transaksi: str = no_transaksi
        self._daftar_item: List[ItemBelanja] = []  # Padanan std::vector<ItemBelanja> di C++
        self._uang_bayar: int = 0

    @staticmethod
    def _format_rupiah(nominal: int) -> str:
        return f"{nominal:,}".replace(",", ".")

    # Helper privat agar format ringkasan pembayaran di layar dan berkas selalu konsisten (DRY)
    def _tulis_ringkasan_pembayaran(self, aliran: TextIO) -> None:
        aliran.write(f"Total Tagihan         : Rp {self._format_rupiah(self.hitung_total_tagihan())}\n")
        aliran.write(f"Uang Dibayar          : Rp {self._format_rupiah(self._uang_bayar)}\n")
        aliran.write(f"Uang Kembalian        : Rp {self._format_rupiah(self.hitung_kembalian())}\n")

    def get_no_transaksi(self) -> str:
        return self._no_transaksi

    def get_daftar_item(self) -> List[ItemBelanja]:
        # Mengembalikan shallow copy agar pemanggil luar tidak memutasi list internal secara langsung
        return list(self._daftar_item)

    def get_uang_bayar(self) -> int:
        return self._uang_bayar

    def set_uang_bayar(self, nominal: int) -> None:
        self._uang_bayar = nominal if nominal >= 0 else 0

    def is_keranjang_kosong(self) -> bool:
        return len(self._daftar_item) == 0

    def tambah_item(self, barang: Optional[Barang], kuantitas: int) -> bool:
        if barang is None or kuantitas <= 0:
            return False
        total_qty_barang_ini = kuantitas
        for item in self._daftar_item:
            if item.get_barang() is barang:
                total_qty_barang_ini += item.get_kuantitas()
        if not barang.is_stok_cukup(total_qty_barang_ini):
            return False
        self._daftar_item.append(ItemBelanja(barang, kuantitas))
        return True

    def hitung_total_tagihan(self) -> int:
        return sum(item.hitung_subtotal() for item in self._daftar_item)

    def is_pembayaran_cukup(self) -> bool:
        return (not self.is_keranjang_kosong()) and self._uang_bayar >= self.hitung_total_tagihan()

    def hitung_kembalian(self) -> int:
        total = self.hitung_total_tagihan()
        return (self._uang_bayar - total) if self._uang_bayar >= total else 0

    def proses_pelunasan(self) -> None:
        if not self.is_pembayaran_cukup():
            return
        for item in self._daftar_item:
            barang = item.get_barang()
            if barang is not None:
                barang.kurangi_stok(item.get_kuantitas())

    def cetak_ringkasan_keranjang(self) -> None:
        print("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):")
        print("-" * 78)
        for i, item in enumerate(self._daftar_item):
            item.tampilkan_baris_item(i + 1)
        print("-" * 78)
        print(f"TOTAL TAGIHAN BELANJA : Rp {self._format_rupiah(self.hitung_total_tagihan())}")

    def cetak_struk(self) -> None:
        print("\n" + ("=" * 78))
        print("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        print("=" * 78)
        print(f"No. Transaksi         : {self._no_transaksi}")
        print("Waktu Transaksi       : 30/11/2026 14:00 WIB")
        print("-" * 78)
        for i, item in enumerate(self._daftar_item):
            item.tampilkan_baris_item(i + 1)
        print("-" * 78)
        self._tulis_ringkasan_pembayaran(sys.stdout)
        print("=" * 78)

    def ekspor_nota_berkas(self, nama_berkas: str) -> None:
        # Parameter newline="\n" memastikan EOL LF konsisten di Windows/Linux agar identik byte-per-byte antar bahasa
        try:
            with open(nama_berkas, "w", encoding="utf-8", newline="\n") as berkas:
                berkas.write("==============================================================================\n")
                berkas.write("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
                berkas.write("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
                berkas.write("==============================================================================\n")
                berkas.write(f"No. Transaksi         : {self._no_transaksi}\n")
                berkas.write("Waktu Transaksi       : 30/11/2026 14:00 WIB\n")
                berkas.write(f"Kasir / Engine        : PBO {VERSI_PROGRAM} (Barang, ItemBelanja, Transaksi, Kasir)\n")
                berkas.write(
                    f"Identitas             : {NAMA_PENGEMBANG} | {NAMA_MAHASISWA} "
                    f"({NPM_MAHASISWA} / {KELAS_MAHASISWA})\n"
                )
                berkas.write("------------------------------------------------------------------------------\n")
                berkas.write(
                    f"{'Nama Barang':<40}| "
                    f"{'Qty':>3} | "
                    f"{'Harga':<12} | "
                    f"{'Subtotal':<13}\n"
                )
                berkas.write("------------------------------------------------------------------------------\n")
                for item in self._daftar_item:
                    b = item.get_barang()
                    if b is None:
                        continue
                    berkas.write(
                        f"{b.get_nama():<40}| "
                        f"{item.get_kuantitas():>3} | "
                        f"Rp {self._format_rupiah(b.get_harga()):>9} | "
                        f"Rp {self._format_rupiah(item.hitung_subtotal()):>10}\n"
                    )
                berkas.write("------------------------------------------------------------------------------\n")
                self._tulis_ringkasan_pembayaran(berkas)
                berkas.write("==============================================================================\n")
                berkas.write("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
                berkas.write("                      Terima Kasih Atas Kunjungan Anda!\n")
            print(f"[INFO] Nota resmi berhasil diekspor ke '{nama_berkas}'")
        except OSError:
            print(f"[PERINGATAN] Gagal menulis nota ke berkas '{nama_berkas}'.")


# ============================================================================
# CLASS 4: KASIR (CONTROLLER & PURE OOP ORCHESTRATOR SESI SHIFT)
# ============================================================================
# Fitur Baru 3a30: Class 'Kasir' bertugas sebagai orkestrator tunggal (Controller)
# yang mengelola etalase barang, siklus layanan pelanggan, dan rekapitulasi shift.
class Kasir:
    """Controller PBO murni yang mengorkestrasi seluruh sesi shift kasir."""

    def __init__(self, prefix_transaksi: str = "TRX261130-") -> None:
        self._prefix_transaksi: str = prefix_transaksi
        self._etalase: List[Barang] = self._inisialisasi_katalog()
        self._total_pelanggan_terlayani: int = 0
        self._total_omset_shift: int = 0

    def get_prefix_transaksi(self) -> str:
        return self._prefix_transaksi

    def get_etalase(self) -> List[Barang]:
        return list(self._etalase)

    def get_total_pelanggan_terlayani(self) -> int:
        return self._total_pelanggan_terlayani

    def get_total_omset_shift(self) -> int:
        return self._total_omset_shift

    # --- Helper Privat Internal Class Kasir (awalan '_') ---

    def _inisialisasi_katalog(self) -> List[Barang]:
        return [
            Barang("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20),
            Barang("BRG04", "Tepung Terigu Serbaguna 1 kg", "Sembako", 12000, 35),
            Barang("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30),
            Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25),
        ]

    def _buat_nomor_transaksi(self, urutan: int) -> str:
        return f"{self._prefix_transaksi}{urutan:03d}"

    def _format_rupiah(self, nominal: int) -> str:
        return f"{nominal:,}".replace(",", ".")

    def _cetak_garis_pemisah(self, karakter: str, panjang: int) -> None:
        print(karakter * panjang)

    def _baca_bilangan_bulat(self, prompt: str) -> Tuple[bool, Optional[int]]:
        """Membaca input integer defensif; mengembalikan (apakah_eof, nilai_int_atau_none)."""
        try:
            teks = input(prompt).strip()
        except EOFError:
            return (True, None)
        if not teks:
            return (False, None)
        # Validasi ketat format +/- digit saja agar selaras dengan parser lintas bahasa
        if teks[0] in ("+", "-"):
            valid = len(teks) > 1 and teks[1:].isdigit()
        else:
            valid = teks.isdigit()
        if not valid:
            return (False, None)
        return (False, int(teks))

    def _konfirmasi_lanjut_sesi(self) -> bool:
        eof, jawab = self._baca_bilangan_bulat(
            "\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): "
        )
        if eof:
            return False
        return jawab == 1

    # --- Method Orkestrasi Publik Class Kasir ---

    def tampilkan_header_program(self) -> None:
        self._cetak_garis_pemisah("=", 80)
        print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)")
        print("       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)")
        print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
        self._cetak_garis_pemisah("=", 80)
        print(f"Identitas Pengembang : {NAMA_PENGEMBANG}")
        self._cetak_garis_pemisah("-", 80)
        print("Identitas Mahasiswa  :")
        print(f"Nama          : {NAMA_MAHASISWA}")
        print(f"NPM           : {NPM_MAHASISWA}")
        print(f"Kelas         : {KELAS_MAHASISWA}")
        print(f"Versi Program : {VERSI_PROGRAM}")
        self._cetak_garis_pemisah("-", 80)

    def tampilkan_footer_program(self) -> None:
        self._cetak_garis_pemisah("=", 80)
        print("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        print("         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.")
        print(f"Pengembang : {NAMA_PENGEMBANG}")
        print(f"Mahasiswa  : {NAMA_MAHASISWA} | NPM: {NPM_MAHASISWA} | Kelas: {KELAS_MAHASISWA}")
        print(f"Versi Program : {VERSI_PROGRAM}")
        self._cetak_garis_pemisah("=", 80)

    def tampilkan_tabel_etalase(self) -> None:
        print("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):")
        self._cetak_garis_pemisah("-", 101)
        print("| No | Kode   | Nama Produk                              | Kategori           | Harga Satuan | Stok |")
        self._cetak_garis_pemisah("-", 101)
        for i, barang in enumerate(self._etalase):
            barang.tampilkan_baris(i + 1)
        self._cetak_garis_pemisah("-", 101)

    def proses_satu_pelanggan(self) -> bool:
        no_urut_transaksi = self._total_pelanggan_terlayani + 1
        print(f"\n>>> MEMULAI TRANSAKSI KONSUMEN #{no_urut_transaksi} <<<")
        trx = Transaksi(self._buat_nomor_transaksi(no_urut_transaksi))

        # Loop entri produk ke keranjang belanja milik objek Transaksi
        while True:
            self.tampilkan_tabel_etalase()
            eof, pilihan = self._baca_bilangan_bulat(
                f"Pilih Nomor Barang (1-{len(self._etalase)}) atau 0 untuk Selesai: "
            )
            if eof:
                return False
            if pilihan is None:
                print("[GALAT] Nomor produk tidak valid! Masukkan angka bulat.")
                continue

            if pilihan == 0:
                if trx.is_keranjang_kosong():
                    print("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.")
                    continue
                break

            if pilihan < 1 or pilihan > len(self._etalase):
                print(f"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {len(self._etalase)}.")
                continue

            target = self._etalase[pilihan - 1]
            eof, qty = self._baca_bilangan_bulat(
                f"Masukkan Kuantitas Beli untuk [{target.get_nama()}]: "
            )
            if eof:
                return False
            if qty is None or qty <= 0:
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
            eof, bayar = self._baca_bilangan_bulat("\nMasukkan Uang Tunai Pembayaran (Rp): ")
            if eof:
                return False
            if bayar is None:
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
                f"[PERINGATAN] Uang kurang sebesar Rp {self._format_rupiah(kekurangan)}! "
                f"Silakan bayar pas atau lebih."
            )

        # Pelunasan memicu mutasi stok, cetak struk terminal, ekspor nota .txt, & catat rekap shift
        trx.proses_pelunasan()
        trx.cetak_struk()
        trx.ekspor_nota_berkas(f"struk_{trx.get_no_transaksi()}.txt")

        self._total_pelanggan_terlayani += 1
        self._total_omset_shift += trx.hitung_total_tagihan()
        return True

    def tampilkan_rekapitulasi_shift(self) -> None:
        print("\n" + ("=" * 80))
        print("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
        print("=" * 80)
        print(f"Total Pelanggan Terlayani : {self._total_pelanggan_terlayani} Orang")
        print(f"Total Omset Penjualan     : Rp {self._format_rupiah(self._total_omset_shift)}")
        print("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
        self._cetak_garis_pemisah("-", 91)
        print("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |")
        self._cetak_garis_pemisah("-", 91)
        for i, b in enumerate(self._etalase):
            print(
                f"| {i + 1:>2} "
                f"| {b.get_kode():<6} "
                f"| {b.get_nama():<40} "
                f"| {b.get_kategori():<18} "
                f"| {b.get_stok():>9} |"
            )
        self._cetak_garis_pemisah("-", 91)

    def jalankan_shift(self) -> None:
        self.tampilkan_header_program()
        while True:
            if not self.proses_satu_pelanggan():
                break
            if not self._konfirmasi_lanjut_sesi():
                break
        self.tampilkan_rekapitulasi_shift()
        self.tampilkan_footer_program()


# ============================================================================
# FUNGSI UTAMA: ULTRA-CLEAN MAIN ARCHITECTURE (<= 15 BARIS KODE)
# ============================================================================
def main() -> None:
    kasir = Kasir("TRX261130-")
    kasir.jalankan_shift()


if __name__ == "__main__":
    main()


# region LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
============================================================================
1. Rangkuman Alur Eksekusi Program:
   main() -> Kasir("TRX261130-") [instansiasi Kasir + _inisialisasi_katalog()]
          -> kasir.jalankan_shift():
             a. tampilkan_header_program()
             b. Loop Shift (while True + break):
                - proses_satu_pelanggan():
                  1) Instansiasi Transaksi("TRX261130-00N")
                  2) tampilkan_tabel_etalase() & input item -> trx.tambah_item()
                  3) trx.cetak_ringkasan_keranjang()
                  4) Validasi bayar >= total -> trx.proses_pelunasan()
                  5) trx.cetak_struk() & trx.ekspor_nota_berkas("struk_TRX...txt")
                  6) Perbarui _total_pelanggan_terlayani & _total_omset_shift
                - _konfirmasi_lanjut_sesi() -> lanjut jika input == 1
             c. tampilkan_rekapitulasi_shift()
             d. tampilkan_footer_program() -> Selesai.

2. Catatan Teknis, Komparasi C++, & Deep-Dive Fitur Baru (Versi 3a30):
   - Pure OOP Orchestration (Class Kasir sebagai Controller):
     * Di Versi 3a20, file masih memakai 10+ fungsi prosedural di top-level.
       Pada Versi 3a30, seluruh perilaku tersebut dikemas ke dalam `class Kasir`.
       Di C++, pembungkusan ini mirip memindahkan fungsi bebas ke dalam class
       `Kasir` dengan anggota `private:` dan `public:`.
     * Di Python, tidak ada keyword `private` seketat C++; awalan underscore `_`
       pada `_inisialisasi_katalog`, `_buat_nomor_transaksi`, `_baca_bilangan_bulat`,
       `_konfirmasi_lanjut_sesi`, `_format_rupiah`, dan `_cetak_garis_pemisah`
       adalah kesepakatan PEP 8 bahwa method tersebut khusus pemakaian internal.
   - Penyelarasan Nota Multi-Bahasa (EOL LF via newline="\\n"):
     * Di Windows, `open(..., "w")` secara bawaan menerjemahkan `\\n` menjadi
       `\\r\\n` (CRLF), berbeda dari Node.js `fs.writeFileSync` yang menulis `\\n`
       (LF) apa adanya. Menambahkan `newline="\\n"` menjamin berkas struk `.txt`
       memiliki checksum SHA-256 identik byte-per-byte dengan bahasa lain.
   - Referensi Materi Dasar Sebelumnya (Cross-Reference Pointer):
     * Detail konsep `std::shared_ptr` vs heap reference Python, `TextIO` vs
       `std::ostream&`, dan shallow copy list dapat ditinjau ulang pada
       `Program_Kasir_3a20.py` bagian "LAMPIRAN FOOTER CATATAN TEKNIS".

3. Potensi Kesalahan Pemula (Common Pitfalls):
   - Menulis fungsi prosedural di luar class (seperti `def format_rupiah(...)` di
     top-level): Melanggar arsitektur Pure OOP Orchestration Versi 3a30.
   - Lupa menambahkan `self` sebagai parameter pertama pada method di dalam `Kasir`:
     Menyebabkan `TypeError` saat dipanggil lewat `self._nama_method()`.
   - Mengandalkan `open(..., "w")` tanpa `newline="\\n"` di Windows saat ekspor
     nota yang diuji kesamaan byte-nya dengan Node.js/Java/C++.
   - Memakai `isdigit()` tanpa menangani awalan `+`/`-` atau memakai `int("1_0")`
     mentah: Bisa meloloskan angka dengan garis bawah (`1_0`) sebagai valid.
   - Menumpuk logika loop transaksi di dalam `main()`: Melanggar batas
     Ultra-Clean Main Architecture (<= 15 baris kode).
============================================================================
"""
# endregion
